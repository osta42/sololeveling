package com.sololeveling;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Active skills (phase 3). Five skills unlock as the hunter levels, sit in four slots, and cost mana with a cooldown.
 * Casting a skill trains it up to level 5; levels 6 to 10 each take a Skill Rune, which bosses drop.
 */
public final class Skills {
   public static final int SLOTS = 4;
   public static final int MAX_LEVEL = 10;
   /** The level a skill can reach from use alone. */
   public static final int USE_CAP = 5;

   public enum Skill {
      /** A burst of speed along the look direction; nothing can hurt the hunter for a moment. */
      QUICKSTEP(5, 15, 80, 0xFF7FE8FF),
      /** Drags the creature in the crosshair to the hunter and hurts it; scales with Intelligence. */
      GRASP(10, 20, 160, 0xFFB48CFF),
      /** A leap that ends in a shockwave; scales with attack damage. */
      REND(15, 25, 200, 0xFFFF8C5A),
      /** Nearby creatures lose their nerve: they flee, weakened. */
      DREAD(20, 35, 500, 0xFFFF5C7A),
      /** Unseen for a while; the first strike from hiding hits much harder. */
      VEIL(25, 30, 600, 0xFF9FB4D8),
      /** A weapon in each hand: a burst of cuts, the hands taking turns, each with its own weapon's damage. */
      TEMPEST(30, 30, 400, 0xFFFFD166);

      public final int unlockLevel;
      public final int mana;
      public final int cooldown;
      public final int color;

      Skill(int unlockLevel, int mana, int cooldown, int color) {
         this.unlockLevel = unlockLevel;
         this.mana = mana;
         this.cooldown = cooldown;
         this.color = color;
      }

      public String id() {
         return this.name().toLowerCase(Locale.ROOT);
      }

      public String key() {
         return "skill.solo_leveling." + this.id();
      }
   }

   /** Players nothing can hurt until the given game tick (Quickstep, the dodge roll). */
   static final Map<UUID, Long> IFRAMES = new HashMap<>();
   /** Players in a Rending Leap: {skill level, tick it began}. */
   private static final Map<UUID, long[]> LEAPS = new HashMap<>();
   /** Veiled players: {tick it ends, skill level}. */
   private static final Map<UUID, long[]> VEILS = new HashMap<>();
   /** Twin Tempest bursts under way: {skill level, tick of the last cut, cuts left, cuts made}. */
   private static final Map<UUID, long[]> BURSTS = new HashMap<>();
   /** Frightened mobs: who scared them and until when. */
   private static final Map<UUID, Fear> FEARED = new HashMap<>();

   private record Fear(UUID source, long until) {
   }

   private Skills() {
   }

   // ---------------------------------------------------------------- data

   /** The skill in a slot, or null. */
   public static Skill slot(PlayerData data, int slot) {
      int stored = data.num("slot." + slot) - 1;
      Skill[] skills = Skill.values();
      return stored >= 0 && stored < skills.length ? skills[stored] : null;
   }

   public static boolean unlocked(PlayerData data, Skill skill) {
      return data.level >= skill.unlockLevel;
   }

   /** 0 while locked, otherwise 1 to 10. */
   public static int level(PlayerData data, Skill skill) {
      return unlocked(data, skill) ? Math.min(MAX_LEVEL, 1 + data.num("skill." + skill.id() + ".lvl")) : 0;
   }

   public static int uses(PlayerData data, Skill skill) {
      return data.num("skill." + skill.id() + ".uses");
   }

   /** Casts that take a skill from {@code level} to the next. */
   public static int usesFor(int level) {
      return 15 * level;
   }

   public static int runes(PlayerData data) {
      return data.num("runes");
   }

   /** Ticks until the skill is ready again. */
   public static long cooldownLeft(PlayerData data, Skill skill, long gameTime) {
      return Math.max(0L, data.time("cd." + skill.id()) - gameTime);
   }

   public static int manaCost(PlayerData data, Skill skill) {
      return Math.round(skill.mana * Jobs.manaCostFactor(data));
   }

   /** Puts every unlocked skill that has no slot into a free one. Called when levels are gained and at login. */
   public static void fillSlots(ServerPlayer player, int levelBefore) {
      PlayerData data = Sys.data(player);
      for (Skill skill : Skill.values()) {
         if (!unlocked(data, skill)) {
            continue;
         }
         if (skill.unlockLevel > levelBefore) {
            PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.SKILL_NEW, skill.ordinal(), 0));
         }
         boolean slotted = false;
         for (int i = 0; i < SLOTS; i++) {
            slotted |= slot(data, i) == skill;
         }
         if (!slotted && data.num("auto." + skill.id()) == 0) {
            for (int i = 0; i < SLOTS; i++) {
               if (slot(data, i) == null) {
                  data.num("slot." + i, skill.ordinal() + 1);
                  break;
               }
            }
         }
         // only once per skill, so a slot the player emptied stays empty
         data.num("auto." + skill.id(), 1);
      }
   }

   /** Puts a skill (or nothing, with -1) in a slot. A skill sits in one slot only. */
   public static void assign(ServerPlayer player, int slot, int skillOrdinal) {
      PlayerData data = Sys.data(player);
      Skill[] skills = Skill.values();
      if (slot < 0 || slot >= SLOTS) {
         return;
      }
      if (skillOrdinal < 0 || skillOrdinal >= skills.length) {
         data.num("slot." + slot, 0);
      } else if (unlocked(data, skills[skillOrdinal])) {
         Skill previous = slot(data, slot);
         for (int i = 0; i < SLOTS; i++) {
            if (slot(data, i) == skills[skillOrdinal]) {
               // swap: the skill that was here goes where the new one came from
               data.num("slot." + i, previous == null ? 0 : previous.ordinal() + 1);
            }
         }
         data.num("slot." + slot, skillOrdinal + 1);
      }
      player.syncData(SoloLeveling.DATA);
   }

   /** Spends a Skill Rune to raise a skill past level 5. */
   public static boolean upgrade(ServerPlayer player, Skill skill) {
      PlayerData data = Sys.data(player);
      int level = level(data, skill);
      if (level < USE_CAP || level >= MAX_LEVEL || runes(data) <= 0) {
         return false;
      }
      data.add("runes", -1);
      data.add("skill." + skill.id() + ".lvl", 1);
      player.syncData(SoloLeveling.DATA);
      PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.SKILL_UP, skill.ordinal(), level + 1));
      return true;
   }

   // ---------------------------------------------------------------- casting

   /** Casts the skill in a slot if it is ready and the mana is there. */
   public static boolean cast(ServerPlayer player, int slot) {
      PlayerData data = Sys.data(player);
      Skill skill = slot >= 0 && slot < SLOTS ? slot(data, slot) : null;
      if (skill == null || player.isSpectator() || !player.isAlive()) {
         return false;
      }
      return cast(player, skill);
   }

   public static boolean cast(ServerPlayer player, Skill skill) {
      PlayerData data = Sys.data(player);
      int level = level(data, skill);
      long now = player.level().getGameTime();
      int cost = manaCost(data, skill);
      if (level == 0 || cooldownLeft(data, skill, now) > 0L || data.mana < cost) {
         return false;
      }
      boolean done = switch (skill) {
         case QUICKSTEP -> quickstep(player, level);
         case GRASP -> grasp(player, data, level);
         case REND -> rend(player, level);
         case DREAD -> dread(player, level);
         case VEIL -> veil(player, level);
         case TEMPEST -> tempest(player, level);
      };
      if (!done) {
         return false;
      }
      data.mana -= cost;
      data.time("cd." + skill.id(), now + skill.cooldown);
      if (level < USE_CAP && data.add("skill." + skill.id() + ".uses", 1) >= usesFor(level)) {
         data.num("skill." + skill.id() + ".uses", 0);
         data.add("skill." + skill.id() + ".lvl", 1);
         PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.SKILL_UP, skill.ordinal(), level + 1));
      }
      player.syncData(SoloLeveling.DATA);
      return true;
   }

   private static void sound(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
      player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, volume, pitch);
   }

   /** Skill damage: credited to the player, but it neither trains a weapon nor builds a combo. */
   static void hurt(ServerPlayer player, LivingEntity target, float amount) {
      Mastery.skillDamage = true;
      try {
         target.hurt(player.damageSources().playerAttack(player), amount);
      } finally {
         Mastery.skillDamage = false;
      }
   }

   private static Vec3 flatLook(Player player) {
      Vec3 look = player.getLookAngle();
      Vec3 flat = new Vec3(look.x, 0.0, look.z);
      return flat.lengthSqr() < 1.0E-4 ? Vec3.directionFromRotation(0.0F, player.getYRot()) : flat.normalize();
   }

   private static boolean quickstep(ServerPlayer player, int level) {
      Vec3 dir = flatLook(player);
      double speed = 1.25 + 0.07 * level;
      launch(player, new Vec3(dir.x * speed, 0.18, dir.z * speed));
      IFRAMES.put(player.getUUID(), player.level().getGameTime() + 8L);
      ((net.minecraft.server.level.ServerLevel) player.level()).sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0, player.getZ(), 14, 0.3, 0.5, 0.3, 0.02);
      sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, 1.7F);
      return true;
   }

   static void launch(ServerPlayer player, Vec3 velocity) {
      player.setDeltaMovement(velocity);
      player.hurtMarked = true;
      player.fallDistance = 0.0F;
   }

   /** How far Grasp reaches, in blocks. */
   public static double graspRange(int level) {
      return 12.0 + level;
   }

   private static boolean grasp(ServerPlayer player, PlayerData data, int level) {
      double range = graspRange(level);
      Vec3 eye = player.getEyePosition();
      Vec3 end = eye.add(player.getLookAngle().scale(range));
      AABB box = player.getBoundingBox().expandTowards(player.getLookAngle().scale(range)).inflate(1.5);
      EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, eye, end, box, e -> e instanceof LivingEntity l && l.isAlive() && !e.isSpectator()
         && !Shades.isShadeOf(e, player), range * range);
      if (hit == null || !(hit.getEntity() instanceof LivingEntity target) || !player.hasLineOfSight(target)) {
         return false;
      }
      Vec3 pull = player.position().add(flatLook(player).scale(1.5)).subtract(target.position());
      double distance = pull.length();
      boolean heavy = Events.category(target) == Events.Category.BOSS;
      if (!heavy && distance > 0.5) {
         Vec3 v = pull.normalize().scale(Math.min(2.4, 0.35 + distance * 0.22));
         target.setDeltaMovement(v.x, Math.max(0.25, v.y + 0.3), v.z);
         target.hurtMarked = true;
      }
      hurt(player, target, 3.0F + 0.25F * data.rank(Stat.INTELLIGENCE) + 0.5F * level);
      ServerLevel world = (net.minecraft.server.level.ServerLevel) player.level();
      for (int i = 1; i <= 8; i++) {
         Vec3 p = target.getEyePosition().lerp(eye, i / 9.0);
         world.sendParticles(ParticleTypes.WITCH, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
      }
      sound(player, SoundEvents.FISHING_BOBBER_RETRIEVE, 1.0F, 0.6F);
      return true;
   }

   private static boolean rend(ServerPlayer player, int level) {
      Vec3 dir = flatLook(player);
      launch(player, new Vec3(dir.x * 0.95, 0.82, dir.z * 0.95));
      LEAPS.put(player.getUUID(), new long[]{level, player.level().getGameTime()});
      sound(player, SoundEvents.GOAT_LONG_JUMP, 1.0F, 0.9F);
      return true;
   }

   public static double rendRadius(int level) {
      return 3.5 + 0.15 * level;
   }

   /** The landing: everything close takes the blow and is thrown back. */
   static void slam(ServerPlayer player, int level) {
      ServerLevel world = (net.minecraft.server.level.ServerLevel) player.level();
      double radius = rendRadius(level);
      float damage = 4.0F + (float)player.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.6F + 0.6F * level;
      for (LivingEntity target : world.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius, 2.0, radius),
         e -> e != player && e.isAlive() && !Shades.isShadeOf(e, player) && !(e instanceof Player))) {
         hurt(player, target, damage);
         Vec3 away = target.position().subtract(player.position());
         target.knockback(0.9, -away.x, -away.z);
         Combat.addPosture(target, damage * 1.5F, player);
      }
      world.sendParticles(ParticleTypes.EXPLOSION, player.getX(), player.getY() + 0.2, player.getZ(), 6, radius * 0.4, 0.1, radius * 0.4, 0.0);
      world.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.1, player.getZ(), 30, radius * 0.5, 0.1, radius * 0.5, 0.05);
      sound(player, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.0F, 0.9F);
   }

   public static double dreadRadius(int level) {
      return 8.0 + 0.4 * level;
   }

   private static boolean dread(ServerPlayer player, int level) {
      ServerLevel world = (net.minecraft.server.level.ServerLevel) player.level();
      double radius = dreadRadius(level);
      int ticks = 100 + 10 * level;
      long until = world.getGameTime() + ticks;
      List<Mob> mobs = world.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(radius), m -> m.isAlive() && !Shades.isShadeOf(m, player));
      for (Mob mob : mobs) {
         boolean boss = Events.category(mob) == Events.Category.BOSS;
         mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, boss ? 60 : ticks, 0), player);
         if (!boss) {
            FEARED.put(mob.getUUID(), new Fear(player.getUUID(), until));
            mob.setTarget(null);
            world.sendParticles(ParticleTypes.SCULK_SOUL, mob.getX(), mob.getEyeY() + 0.3, mob.getZ(), 4, 0.2, 0.2, 0.2, 0.01);
         }
      }
      world.sendParticles(ParticleTypes.SOUL, player.getX(), player.getY() + 1.0, player.getZ(), 40, radius * 0.35, 0.6, radius * 0.35, 0.03);
      sound(player, SoundEvents.WARDEN_ROAR, 0.6F, 1.5F);
      return true;
   }

   public static int veilTicks(int level) {
      return 160 + 20 * level;
   }

   public static float veilStrike(int level) {
      return 1.5F + 0.1F * level;
   }

   private static boolean veil(ServerPlayer player, int level) {
      ServerLevel world = (net.minecraft.server.level.ServerLevel) player.level();
      int ticks = veilTicks(level);
      player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, ticks, 0, false, false, true));
      VEILS.put(player.getUUID(), new long[]{world.getGameTime() + ticks, level});
      for (Mob mob : world.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(32.0), m -> m.getTarget() == player)) {
         mob.setTarget(null);
      }
      world.sendParticles(ParticleTypes.LARGE_SMOKE, player.getX(), player.getY() + 1.0, player.getZ(), 25, 0.3, 0.6, 0.3, 0.02);
      sound(player, SoundEvents.ILLUSIONER_MIRROR_MOVE, 1.0F, 0.8F);
      return true;
   }

   public static boolean veiled(Player player) {
      long[] veil = VEILS.get(player.getUUID());
      return veil != null && player.level().getGameTime() < veil[0];
   }

   private static void endVeil(ServerPlayer player) {
      if (VEILS.remove(player.getUUID()) != null) {
         player.removeEffect(MobEffects.INVISIBILITY);
      }
   }

   // ---------------------------------------------------------------- events

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onDamage(LivingIncomingDamageEvent event) {
      long now = event.getEntity().level().getGameTime();
      // nothing lands during a Quickstep or a dodge roll
      if (event.getEntity() instanceof ServerPlayer victim && IFRAMES.getOrDefault(victim.getUUID(), 0L) > now
         && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         event.setCanceled(true);
         return;
      }
      // the strike out of the Veil
      if (!Mastery.skillDamage && event.getSource().getEntity() instanceof ServerPlayer attacker && event.getSource().getDirectEntity() == attacker
         && event.getEntity() != attacker) {
         long[] veil = VEILS.get(attacker.getUUID());
         if (veil != null && now < veil[0]) {
            event.setAmount(event.getAmount() * veilStrike((int)veil[1]));
            ((net.minecraft.server.level.ServerLevel) attacker.level()).sendParticles(ParticleTypes.CRIT, event.getEntity().getX(), event.getEntity().getEyeY(), event.getEntity().getZ(), 12, 0.3, 0.3, 0.3,
               0.2);
         }
         endVeil(attacker);
      }
   }

   /** Frightened mobs pick no fights, and nothing picks a fight with a veiled hunter. */
   @SubscribeEvent
   public static void onTarget(LivingChangeTargetEvent event) {
      LivingEntity target = event.getNewAboutToBeSetTarget();
      if (target == null) {
         return;
      }
      long now = event.getEntity().level().getGameTime();
      Fear fear = FEARED.get(event.getEntity().getUUID());
      if (fear != null && now < fear.until() || target instanceof Player p && veiled(p)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onFall(LivingFallEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && LEAPS.containsKey(player.getUUID())) {
         event.setDamageMultiplier(0.0F);
      }
   }

   // ---------------------------------------------------------------- Twin Tempest

   public static int tempestHits(int level) {
      return 6 + level;
   }

   /** Each cut's share of the striking hand's attack damage. */
   public static float tempestShare(int level) {
      return 0.35F + 0.015F * level;
   }

   public static final double TEMPEST_REACH = 3.5;
   /** Ticks between cuts. */
   public static final int TEMPEST_PACE = 3;

   /** Needs a weapon in each hand (or Twinblades); otherwise it does not start and costs nothing. */
   private static boolean tempest(ServerPlayer player, int level) {
      if (!Mastery.dualWielding(player)) {
         Sys.overlay(player, net.minecraft.network.chat.Component.translatable("skill.solo_leveling.tempest.need"));
         return false;
      }
      long[] burst = {level, player.level().getGameTime(), tempestHits(level), 0};
      BURSTS.put(player.getUUID(), burst);
      cut(player, burst);
      return true;
   }

   /** Attack damage with the weapon in that hand: the off hand swaps the main weapon's damage for its own. */
   public static float handDamage(Player player, net.minecraft.world.InteractionHand hand) {
      float main = (float)player.getAttributeValue(Attributes.ATTACK_DAMAGE);
      net.minecraft.world.item.ItemStack off = player.getOffhandItem();
      if (hand == net.minecraft.world.InteractionHand.MAIN_HAND || off.isEmpty()) {
         return main;
      }
      return Math.max(1.0F, main - weaponDamage(player.getMainHandItem()) + weaponDamage(off));
   }

   private static float weaponDamage(net.minecraft.world.item.ItemStack stack) {
      float[] sum = {0.0F};
      stack.forEachModifier(net.minecraft.world.entity.EquipmentSlot.MAINHAND, (attribute, modifier) -> {
         if (attribute.is(Attributes.ATTACK_DAMAGE) && modifier.operation() == net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE) {
            sum[0] += (float)modifier.amount();
         }
      });
      return sum[0];
   }

   /** One cut of the burst: the hands take turns, and everything in front within reach is hit. Returns how many it hit. */
   static int cut(ServerPlayer player, long[] burst) {
      ServerLevel world = (net.minecraft.server.level.ServerLevel) player.level();
      int level = (int)burst[0];
      net.minecraft.world.InteractionHand hand = burst[3] % 2L == 0L ? net.minecraft.world.InteractionHand.MAIN_HAND : net.minecraft.world.InteractionHand.OFF_HAND;
      burst[2]--;
      burst[3]++;
      float damage = handDamage(player, hand) * tempestShare(level);
      Vec3 dir = flatLook(player);
      int hit = 0;
      for (LivingEntity target : world.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(TEMPEST_REACH, 1.5, TEMPEST_REACH),
         e -> e != player && e.isAlive() && !Shades.isShadeOf(e, player) && !(e instanceof Player))) {
         Vec3 to = target.position().subtract(player.position());
         Vec3 flat = new Vec3(to.x, 0.0, to.z);
         if (flat.lengthSqr() > TEMPEST_REACH * TEMPEST_REACH || flat.lengthSqr() > 0.25 && flat.normalize().dot(dir) < 0.3) {
            continue;
         }
         // the cuts come faster than the usual pause between hits allows
         target.invulnerableTime = 0;
         hurt(player, target, damage);
         Combat.addPosture(target, damage, player);
         hit++;
      }
      player.swing(hand, true);
      Vec3 at = player.getEyePosition().add(dir.scale(1.4)).add(0.0, -0.45, 0.0);
      world.sendParticles(ParticleTypes.SWEEP_ATTACK, at.x, at.y, at.z, 1, 0.25, 0.2, 0.25, 0.0);
      sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, hand == net.minecraft.world.InteractionHand.MAIN_HAND ? 1.15F : 1.4F);
      if (burst[2] <= 0L) {
         world.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 14, 0.4, 0.3, 0.4, 0.3);
         sound(player, SoundEvents.PLAYER_ATTACK_CRIT, 1.0F, 0.9F);
      }
      return hit;
   }

   @SubscribeEvent
   public static void onPlayerTick(PlayerTickEvent.Post event) {
      if (!(event.getEntity() instanceof ServerPlayer player)) {
         return;
      }
      long[] leap = LEAPS.get(player.getUUID());
      if (leap != null) {
         long age = player.level().getGameTime() - leap[1];
         if (age >= 4L && (player.onGround() || player.isInWater())) {
            LEAPS.remove(player.getUUID());
            slam(player, (int)leap[0]);
         } else if (age > 100L) {
            LEAPS.remove(player.getUUID());
         }
      }
      long[] burst = BURSTS.get(player.getUUID());
      if (burst != null) {
         long now = player.level().getGameTime();
         if (burst[2] <= 0L || !player.isAlive() || !Mastery.dualWielding(player)) {
            BURSTS.remove(player.getUUID());
         } else if (now - burst[1] >= TEMPEST_PACE) {
            burst[1] = now;
            cut(player, burst);
         }
      }
      long[] veil = VEILS.get(player.getUUID());
      if (veil != null && player.level().getGameTime() >= veil[0]) {
         VEILS.remove(player.getUUID());
      }
   }

   /** Frightened mobs keep running from whoever scared them. */
   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      if (FEARED.isEmpty() || event.getServer().getTickCount() % 10 != 0) {
         return;
      }
      for (Iterator<Map.Entry<UUID, Fear>> it = FEARED.entrySet().iterator(); it.hasNext();) {
         Map.Entry<UUID, Fear> entry = it.next();
         ServerPlayer source = event.getServer().getPlayerList().getPlayer(entry.getValue().source());
         if (source == null || !(source.serverLevel().getEntity(entry.getKey()) instanceof Mob mob) || !mob.isAlive()
            || source.level().getGameTime() >= entry.getValue().until()) {
            it.remove();
            continue;
         }
         if (mob instanceof PathfinderMob runner) {
            Vec3 away = DefaultRandomPos.getPosAway(runner, 14, 6, source.position());
            if (away != null) {
               runner.getNavigation().moveTo(away.x, away.y, away.z, 1.35);
            }
         }
      }
   }

   @SubscribeEvent
   public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         // a hunter who was already past the unlock levels gets the skills without the fanfare
         fillSlots(player, Sys.MAX_LEVEL);
         player.syncData(SoloLeveling.DATA);
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      UUID id = event.getEntity().getUUID();
      IFRAMES.remove(id);
      LEAPS.remove(id);
      VEILS.remove(id);
      BURSTS.remove(id);
   }
}
