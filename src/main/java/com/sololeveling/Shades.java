package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The shade army (phase 4, Summoner only). A creature the summoner kills leaves a remnant for thirty seconds; binding
 * it (three tries) adds its shade to a roster that is saved with the player. Called shades fight beside their owner;
 * a shade that falls needs five minutes before it can be called again.
 */
public final class Shades {
   public static final int REMNANT_TICKS = 600;
   public static final int ATTEMPTS = 3;
   public static final double BIND_RANGE = 12.0;
   public static final int REST_TICKS = 6000;
   public static final int MANA_PER_SHADE = 10;
   private static final String OWNER_TAG = "sl_shade_owner";

   /** What a kill left behind, waiting to be bound. */
   private static final class Remnant {
      final ResourceLocation type;
      final float health;
      final Events.Category category;
      final Vec3 pos;
      final long expires;
      int attempts = ATTEMPTS;

      Remnant(ResourceLocation type, float health, Events.Category category, Vec3 pos, long expires) {
         this.type = type;
         this.health = health;
         this.category = category;
         this.pos = pos;
         this.expires = expires;
      }
   }

   /** One roster entry as the window shows it. */
   public record Entry(ResourceLocation type, float health, boolean boss, long restUntil) {
   }

   private static final Map<UUID, Remnant> REMNANTS = new HashMap<>();
   /** Called shades: entity -> owner. */
   private static final Map<UUID, UUID> OWNERS = new HashMap<>();
   /** Called shades: entity -> its place in the owner's roster. */
   private static final Map<UUID, Integer> INDEX = new HashMap<>();

   private Shades() {
   }

   // ---------------------------------------------------------------- roster

   public static List<Entry> roster(PlayerData data) {
      ListTag list = data.extra.getList("shades", 10);
      List<Entry> entries = new ArrayList<>();
      for (int i = 0; i < list.size(); i++) {
         CompoundTag tag = list.getCompound(i);
         ResourceLocation type = ResourceLocation.tryParse(tag.getString("type"));
         if (type != null) {
            entries.add(new Entry(type, (tag.contains("health") ? tag.getFloat("health") : 20.0F), tag.getBoolean("boss"), tag.getLong("rest")));
         }
      }
      return entries;
   }

   /** Shades the hunter can hold: two, and one more for every twelve ranks of Intelligence. */
   public static int capacity(PlayerData data) {
      return Jobs.of(data) == Jobs.Job.SUMMONER ? 2 + data.rank(Stat.INTELLIGENCE) / 12 : 0;
   }

   /** The odds of one binding attempt, 0 to 1. */
   public static float chance(PlayerData data, Events.Category category) {
      float base = switch (category) {
         case BOSS -> 0.10F;
         case ELITE -> 0.30F;
         default -> 0.55F;
      };
      return Math.clamp(base + 0.01F * data.rank(Stat.INTELLIGENCE), 0.05F, 0.95F);
   }

   public static boolean isShade(Entity entity) {
      return OWNERS.containsKey(entity.getUUID()) || entity.getPersistentData().contains(OWNER_TAG);
   }

   public static boolean isShadeOf(Entity entity, Player owner) {
      return owner.getUUID().equals(OWNERS.get(entity.getUUID()));
   }

   /** The online player a called shade belongs to, or null. */
   public static ServerPlayer owner(MinecraftServer server, Entity entity) {
      UUID owner = entity == null ? null : OWNERS.get(entity.getUUID());
      return owner == null ? null : server.getPlayerList().getPlayer(owner);
   }

   /** Keeps the count of called shades where the owner's client can read it. */
   private static void syncOut(ServerPlayer player) {
      Sys.data(player).num("shades.out", active(player));
      player.syncData(SoloLeveling.DATA);
   }

   /** How many of the player's shades are out. */
   public static int active(Player player) {
      int count = 0;
      for (UUID owner : OWNERS.values()) {
         if (owner.equals(player.getUUID())) {
            count++;
         }
      }
      return count;
   }

   // ---------------------------------------------------------------- binding

   /** A summoner's kill leaves a remnant. A newer kill replaces an older remnant. */
   static void onKill(ServerPlayer player, LivingEntity dead, Events.Category category) {
      PlayerData data = Sys.data(player);
      if (Jobs.of(data) != Jobs.Job.SUMMONER || !(dead instanceof Mob) || isShade(dead) || !bindable(dead.getType())) {
         return;
      }
      long now = player.level().getGameTime();
      Remnant old = REMNANTS.get(player.getUUID());
      // a boss's remnant is not thrown away for the next zombie
      if (old != null && now < old.expires && old.category.ordinal() > category.ordinal()) {
         return;
      }
      REMNANTS.put(player.getUUID(), new Remnant(BuiltInRegistries.ENTITY_TYPE.getKey(dead.getType()), dead.getMaxHealth(), category, dead.position(),
         now + REMNANT_TICKS));
      PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.SHADE_REMNANT, Math.round(chance(data, category) * 100.0F), 0));
   }

   /** Some creatures can't be led: they level the land around them whoever they answer to. */
   public static boolean bindable(EntityType<?> type) {
      return type != net.minecraft.world.entity.EntityType.WITHER && type != net.minecraft.world.entity.EntityType.ENDER_DRAGON && type != net.minecraft.world.entity.EntityType.CREEPER;
   }

   public static boolean hasRemnant(Player player) {
      Remnant remnant = REMNANTS.get(player.getUUID());
      return remnant != null && player.level().getGameTime() < remnant.expires;
   }

   /** One attempt at binding the remnant. {@code roll} is 0 to 1; below the chance it succeeds. */
   public static boolean bind(ServerPlayer player, float roll) {
      PlayerData data = Sys.data(player);
      Remnant remnant = REMNANTS.get(player.getUUID());
      long now = player.level().getGameTime();
      if (remnant == null || now >= remnant.expires || player.position().distanceTo(remnant.pos) > BIND_RANGE) {
         return false;
      }
      ListTag list = data.extra.getList("shades", 10);
      if (list.size() >= capacity(data)) {
         PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.SHADE_FULL, list.size(), capacity(data)));
         return false;
      }
      ServerLevel level = (net.minecraft.server.level.ServerLevel) player.level();
      if (roll >= chance(data, remnant.category)) {
         remnant.attempts--;
         if (remnant.attempts <= 0) {
            REMNANTS.remove(player.getUUID());
         }
         level.sendParticles(ParticleTypes.SMOKE, remnant.pos.x, remnant.pos.y + 0.8, remnant.pos.z, 20, 0.3, 0.5, 0.3, 0.02);
         level.playSound(null, remnant.pos.x, remnant.pos.y, remnant.pos.z, SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 1.5F, 0.7F);
         PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.SHADE_FAILED, Math.max(0, remnant.attempts), 0));
         return false;
      }
      REMNANTS.remove(player.getUUID());
      CompoundTag tag = new CompoundTag();
      tag.putString("type", remnant.type.toString());
      tag.putFloat("health", remnant.health);
      tag.putBoolean("boss", remnant.category == Events.Category.BOSS);
      list.add(tag);
      data.extra.put("shades", list);
      player.syncData(SoloLeveling.DATA);
      level.sendParticles(ParticleTypes.SCULK_SOUL, remnant.pos.x, remnant.pos.y + 0.5, remnant.pos.z, 40, 0.4, 0.9, 0.4, 0.04);
      level.playSound(null, remnant.pos.x, remnant.pos.y, remnant.pos.z, SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.35F, 1.6F);
      PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.SHADE_BOUND, list.size(), capacity(data)));
      return true;
   }

   /** Lets a shade go for good. */
   public static void release(ServerPlayer player, int index) {
      PlayerData data = Sys.data(player);
      ListTag list = data.extra.getList("shades", 10);
      if (index < 0 || index >= list.size()) {
         return;
      }
      dismiss(player);
      list.remove(index);
      data.extra.put("shades", list);
      player.syncData(SoloLeveling.DATA);
   }

   // ---------------------------------------------------------------- calling

   /** Calls every rested shade to the owner's side, or sends them away if any are out. */
   public static int toggle(ServerPlayer player) {
      if (active(player) > 0) {
         dismiss(player);
         return 0;
      }
      return call(player);
   }

   public static int call(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      ServerLevel level = (net.minecraft.server.level.ServerLevel) player.level();
      ListTag list = data.extra.getList("shades", 10);
      long now = level.getGameTime();
      int limit = Math.min(list.size(), capacity(data));
      int called = 0;
      for (int i = 0; i < limit; i++) {
         CompoundTag tag = list.getCompound(i);
         if (tag.getLong("rest") > now || data.mana < MANA_PER_SHADE) {
            continue;
         }
         ResourceLocation id = ResourceLocation.tryParse(tag.getString("type"));
         EntityType<?> type = id == null ? null : BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
         Entity entity = type == null ? null : type.create(level);
         if (!(entity instanceof Mob mob)) {
            if (entity != null) {
               entity.discard();
            }
            continue;
         }
         double angle = Math.PI * 2.0 * i / Math.max(1, limit);
         mob.moveTo(player.getX() + Math.cos(angle) * 2.2, player.getY(), player.getZ() + Math.sin(angle) * 2.2, player.getYRot(), 0.0F);
         prepare(mob, player, data, (tag.contains("health") ? tag.getFloat("health") : 20.0F), tag.getBoolean("boss"));
         OWNERS.put(mob.getUUID(), player.getUUID());
         INDEX.put(mob.getUUID(), i);
         level.addFreshEntity(mob);
         level.sendParticles(ParticleTypes.LARGE_SMOKE, mob.getX(), mob.getY() + 0.6, mob.getZ(), 18, 0.3, 0.6, 0.3, 0.01);
         data.mana -= MANA_PER_SHADE;
         called++;
      }
      if (called > 0) {
         level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.PLAYERS, 0.8F, 0.7F);
         syncOut(player);
      }
      return called;
   }

   /** Turns a fresh mob into the owner's shade: named, scaled by Intelligence, with no will of its own. */
   private static void prepare(Mob mob, ServerPlayer owner, PlayerData data, float health, boolean boss) {
      int intelligence = data.rank(Stat.INTELLIGENCE);
      mob.getPersistentData().putString(OWNER_TAG, owner.getUUID().toString());
      mob.setCustomName(Component.translatable("entity.solo_leveling.shade", mob.getType().getDescription()).withColor(0x9A7BFF));
      mob.setPersistenceRequired();
      mob.targetSelector.removeAllGoals(goal -> true);
      AttributeInstance max = mob.getAttribute(Attributes.MAX_HEALTH);
      if (max != null) {
         max.setBaseValue(Math.max(8.0, health * (boss ? 0.35 : 1.0) * (1.0 + 0.015 * intelligence)));
         mob.setHealth(mob.getMaxHealth());
      }
      AttributeInstance damage = mob.getAttribute(Attributes.ATTACK_DAMAGE);
      if (damage != null) {
         damage.setBaseValue(damage.getBaseValue() * (1.0 + 0.01 * intelligence));
      }
      // undead shades don't burn at dawn
      mob.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, MobEffectInstance.INFINITE_DURATION, 0, false, false));
   }

   /** Sends every called shade of the player away. */
   public static void dismiss(ServerPlayer player) {
      for (Iterator<Map.Entry<UUID, UUID>> it = OWNERS.entrySet().iterator(); it.hasNext();) {
         Map.Entry<UUID, UUID> entry = it.next();
         if (entry.getValue().equals(player.getUUID())) {
            Entity entity = find(player.level().getServer(), entry.getKey());
            if (entity != null) {
               if (entity.level() instanceof ServerLevel level) {
                  level.sendParticles(ParticleTypes.LARGE_SMOKE, entity.getX(), entity.getY() + 0.6, entity.getZ(), 12, 0.3, 0.6, 0.3, 0.01);
               }
               entity.discard();
            }
            INDEX.remove(entry.getKey());
            it.remove();
         }
      }
      syncOut(player);
   }

   private static Entity find(MinecraftServer server, UUID id) {
      for (ServerLevel level : server.getAllLevels()) {
         Entity entity = level.getEntity(id);
         if (entity != null) {
            return entity;
         }
      }
      return null;
   }

   // ---------------------------------------------------------------- events

   /** Shades follow, guard and attack on their owner's behalf. */
   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      MinecraftServer server = event.getServer();
      if (server.getTickCount() % 10 != 0) {
         return;
      }
      if (!REMNANTS.isEmpty()) {
         for (Iterator<Map.Entry<UUID, Remnant>> it = REMNANTS.entrySet().iterator(); it.hasNext();) {
            Map.Entry<UUID, Remnant> entry = it.next();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            Remnant remnant = entry.getValue();
            if (player == null || player.level().getGameTime() >= remnant.expires) {
               it.remove();
            } else {
               ((net.minecraft.server.level.ServerLevel) player.level()).sendParticles(ParticleTypes.SOUL, remnant.pos.x, remnant.pos.y + 0.6, remnant.pos.z, 3, 0.25, 0.4, 0.25, 0.01);
            }
         }
      }
      if (OWNERS.isEmpty()) {
         return;
      }
      for (Iterator<Map.Entry<UUID, UUID>> it = OWNERS.entrySet().iterator(); it.hasNext();) {
         Map.Entry<UUID, UUID> entry = it.next();
         ServerPlayer owner = server.getPlayerList().getPlayer(entry.getValue());
         Entity entity = find(server, entry.getKey());
         if (!(entity instanceof Mob shade) || !shade.isAlive() || owner == null || !owner.isAlive() || owner.level() != shade.level()) {
            if (entity != null) {
               entity.discard();
            }
            INDEX.remove(entry.getKey());
            it.remove();
            continue;
         }
         ServerLevel level = (net.minecraft.server.level.ServerLevel) owner.level();
         level.sendParticles(ParticleTypes.SMOKE, shade.getX(), shade.getY() + shade.getBbHeight() * 0.6, shade.getZ(), 2, 0.25, 0.3, 0.25, 0.0);
         double distance = shade.distanceTo(owner);
         if (distance > 32.0) {
            shade.teleportTo(owner.getX() + 1.5, owner.getY(), owner.getZ() + 1.5);
            command(shade, null);
            continue;
         }
         LivingEntity target = shade.getTarget();
         if (target == null || !target.isAlive() || target.distanceTo(owner) > 28.0) {
            target = pickTarget(owner, shade);
            command(shade, target);
         }
         if (target == null && distance > 6.0) {
            shade.getNavigation().moveTo(owner, 1.25);
         }
      }
   }

   /** What the owner is fighting: their last victim, their last attacker, or whatever hostile is closing in on them. */
   private static LivingEntity pickTarget(ServerPlayer owner, Mob shade) {
      LivingEntity victim = owner.getLastHurtMob();
      if (valid(owner, victim) && owner.tickCount - owner.getLastHurtMobTimestamp() < 200) {
         return victim;
      }
      LivingEntity attacker = owner.getLastHurtByMob();
      if (valid(owner, attacker)) {
         return attacker;
      }
      List<Mob> hostile = owner.level().getEntitiesOfClass(Mob.class, owner.getBoundingBox().inflate(12.0),
         m -> m instanceof Enemy && m.getTarget() == owner && valid(owner, m));
      return hostile.isEmpty() ? null : hostile.getFirst();
   }

   private static boolean valid(ServerPlayer owner, LivingEntity target) {
      return target != null && target.isAlive() && target != owner && !isShadeOf(target, owner) && !(target instanceof Player) && target.distanceTo(owner) < 28.0;
   }

   /** True only while this class hands a shade its target. */
   private static boolean commanding;

   /** Points a shade at a target, whichever kind of mind it has. */
   private static void command(Mob shade, LivingEntity target) {
      commanding = true;
      try {
         shade.setTarget(target);
         if (shade.getBrain().checkMemory(MemoryModuleType.ATTACK_TARGET, MemoryStatus.REGISTERED)) {
            if (target == null) {
               shade.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
            } else {
               shade.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, target);
            }
         }
      } finally {
         commanding = false;
      }
   }

   /** A shade attacks only what its owner is fighting: never a target of its own choosing, never a player. */
   @SubscribeEvent
   public static void onTarget(LivingChangeTargetEvent event) {
      UUID owner = OWNERS.get(event.getEntity().getUUID());
      LivingEntity target = event.getNewAboutToBeSetTarget();
      if (owner != null && target != null && (!commanding || target instanceof Player || owner.equals(OWNERS.get(target.getUUID())))) {
         event.setCanceled(true);
      }
   }

   /** No harm between an owner and their shades, in either direction, or among the shades. */
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onDamage(LivingIncomingDamageEvent event) {
      Entity attacker = event.getSource().getEntity();
      if (attacker == null) {
         return;
      }
      UUID victimOwner = OWNERS.get(event.getEntity().getUUID());
      UUID attackerOwner = OWNERS.get(attacker.getUUID());
      if (victimOwner != null && (attacker.getUUID().equals(victimOwner) || victimOwner.equals(attackerOwner))
         || attackerOwner != null && event.getEntity().getUUID().equals(attackerOwner)) {
         event.setCanceled(true);
      }
   }

   /** A fallen shade rests before it can be called again. */
   @SubscribeEvent
   public static void onDeath(LivingDeathEvent event) {
      UUID id = event.getEntity().getUUID();
      UUID ownerId = OWNERS.remove(id);
      Integer index = INDEX.remove(id);
      if (ownerId == null || index == null || !(event.getEntity().level() instanceof ServerLevel level)) {
         return;
      }
      ServerPlayer owner = level.getServer().getPlayerList().getPlayer(ownerId);
      if (owner != null) {
         fallen(owner, index);
      }
   }

   /** Marks the owner's shade at {@code index} as resting. */
   static void fallen(ServerPlayer owner, int index) {
      PlayerData data = Sys.data(owner);
      ListTag list = data.extra.getList("shades", 10);
      if (index >= 0 && index < list.size()) {
         list.getCompound(index).putLong("rest", owner.level().getGameTime() + REST_TICKS);
         data.extra.put("shades", list);
      }
      syncOut(owner);
   }

   @SubscribeEvent
   public static void onDrops(LivingDropsEvent event) {
      if (isShade(event.getEntity())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onExperience(LivingExperienceDropEvent event) {
      if (isShade(event.getEntity())) {
         event.setCanceled(true);
      }
   }

   /** A shade saved with the world by a crash or a shutdown has no owner to answer to: it does not come back. */
   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent event) {
      if (!event.getLevel().isClientSide() && !OWNERS.containsKey(event.getEntity().getUUID()) && event.getEntity().getPersistentData().contains(OWNER_TAG)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         dismiss(player);
         REMNANTS.remove(player.getUUID());
      }
   }

   @SubscribeEvent
   public static void onOwnerDeath(LivingDeathEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         dismiss(player);
      }
   }
}
