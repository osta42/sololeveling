package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Gates: a rift opens in the world near the hunter. Step into it and its dungeon pours out in waves, the last led by
 * the Gate Lord; clear it for a large reward. A gate has a rank of its own, sometimes above the hunter's, and now and
 * then it is a Red Gate: longer and worth double. A gate nobody enters breaks, and what was inside comes looking.
 */
public final class Gates {
   public static final int MIN_LEVEL = 10;
   public static final long INTERVAL = 20L * 60L * 30L;
   public static final long FIRST_DELAY = 20L * 60L * 12L;
   public static final long RETRY = 20L * 45L;
   /** How long a gate waits to be entered, and how long its dungeon may take. */
   public static final long WAIT = 20L * 60L * 8L;
   public static final long TIME_LIMIT = 20L * 60L * 6L;
   public static final int WAVES = 4;
   public static final int RED_WAVES = 6;
   public static final double ENTER_RADIUS = 2.5;
   public static final double LEASH = 48.0;
   public static final float HIGHER_RANK_CHANCE = 0.15F;
   public static final float RED_CHANCE = 0.06F;
   public static final int WAITING = 1;
   public static final int ACTIVE = 2;
   private static final String TAG = "sl_gate";

   private static final class Gate {
      final ServerPlayer player;
      final ServerLevel level;
      final Vec3 at;
      final Rank rank;
      final boolean red;
      final boolean outranks;
      final List<Mob> mobs = new ArrayList<>();
      int state = WAITING;
      int wave;
      long until;
      /** The highest level its creatures may have: the land's in the Fallows, no limit further in. */
      final int cap;

      Gate(ServerPlayer player, Vec3 at, Rank rank, boolean red, boolean outranks, long until) {
         this.player = player;
         this.level = player.serverLevel();
         this.at = at;
         this.rank = rank;
         this.red = red;
         this.outranks = outranks;
         this.until = until;
         this.cap = CalmRings.cap(this.level, at.x, at.z);
      }

      int hunterLevel() {
         return Math.min(Sys.data(this.player).level, this.cap);
      }

      int mobLevel(int wave, boolean lord) {
         return Math.min(Gates.mobLevel(this.hunterLevel(), this.rank, wave, lord), this.cap);
      }

      int waves() {
         return this.red ? RED_WAVES : WAVES;
      }
   }

   private static final Map<UUID, Gate> GATES = new HashMap<>();

   private Gates() {
   }

   /** The gate's rank: the hunter's own, or with a low enough roll the one above. */
   public static Rank rankFor(int hunterLevel, float roll) {
      Rank own = Rank.of(hunterLevel);
      Rank[] ranks = Rank.values();
      return roll < HIGHER_RANK_CHANCE && own.ordinal() < ranks.length - 1 ? ranks[own.ordinal() + 1] : own;
   }

   /** The level of the gate's creatures in a wave (from 1); its lord is six above the last wave. */
   public static int mobLevel(int hunterLevel, Rank rank, int wave, boolean lord) {
      return Math.clamp(Math.max(hunterLevel, rank.level) + wave + (lord ? 6 : 0), 1, Mobs.MAX_LEVEL);
   }

   public static int waveSize(Rank rank, int wave) {
      return 3 + rank.ordinal() / 2 + wave / 2;
   }

   /** XP for clearing it: 80% of a level, half again if it outranked the hunter, double if it was red. */
   public static long reward(int hunterLevel, boolean outranks, boolean red) {
      return Math.round(Sys.rewardBasis(hunterLevel) * 0.8 * (outranks ? 1.5 : 1.0) * (red ? 2.0 : 1.0));
   }

   public static int state(ServerPlayer player) {
      Gate gate = GATES.get(player.getUUID());
      return gate == null ? 0 : gate.state;
   }

   static List<EntityType<? extends Mob>> pool(Rank rank) {
      return switch (rank) {
         case E, D -> List.of(EntityType.ZOMBIE, EntityType.SKELETON, EntityType.SPIDER, EntityType.HUSK);
         case C -> List.of(EntityType.HUSK, EntityType.STRAY, EntityType.CAVE_SPIDER, EntityType.PILLAGER);
         case B -> List.of(EntityType.STRAY, EntityType.BOGGED, EntityType.VINDICATOR, EntityType.WITCH);
         case A -> List.of(EntityType.VINDICATOR, EntityType.WITHER_SKELETON, EntityType.BLAZE, EntityType.PIGLIN_BRUTE);
         case S -> List.of(EntityType.WITHER_SKELETON, EntityType.BLAZE, EntityType.PIGLIN_BRUTE, EntityType.EVOKER);
      };
   }

   /** The kind of creature that leads the gate: a hunt target, or from rank A a calamity when the pack has any. */
   static EntityType<?> lordType(ServerLevel level, Rank rank) {
      List<EntityType<?>> types = new ArrayList<>();
      var tag = rank.ordinal() >= Rank.A.ordinal() ? Hunts.CALAMITIES : Hunts.TARGETS;
      for (Holder<EntityType<?>> holder : level.registryAccess().registryOrThrow(Registries.ENTITY_TYPE).getTagOrEmpty(tag)) {
         types.add(holder.value());
      }
      if (types.isEmpty()) {
         for (Holder<EntityType<?>> holder : level.registryAccess().registryOrThrow(Registries.ENTITY_TYPE).getTagOrEmpty(Hunts.TARGETS)) {
            types.add(holder.value());
         }
      }
      return types.isEmpty() ? EntityType.RAVAGER : types.get(level.getRandom().nextInt(types.size()));
   }

   /** Opens a gate for the player somewhere near. Returns false if there was no place for one. */
   public static boolean open(ServerPlayer player, boolean forceRed) {
      BlockPos spot = Hunts.findSpot(player.serverLevel(), player);
      if (spot == null || CalmRings.at(player) == CalmRings.Calm.HOME) {
         return false;
      }
      CalmRings.Calm calm = CalmRings.at(player.serverLevel(), spot.getX(), spot.getZ());
      if (calm == CalmRings.Calm.HOME || calm == CalmRings.Calm.NONE && CalmRings.at(player) == CalmRings.Calm.MILD) {
         return false; // over the edge of the ring: another place next time
      }
      var random = player.getRandom();
      if (calm == CalmRings.Calm.MILD) {
         // the land's rank at most, never one above the hunter, never red
         int level = Math.min(Sys.data(player).level, CalmRings.cap(player.serverLevel(), spot.getX(), spot.getZ()));
         openAt(player, Vec3.atBottomCenterOf(spot), Rank.of(level), false, false);
         return true;
      }
      int hunterLevel = Sys.data(player).level;
      Rank rank = rankFor(hunterLevel, random.nextFloat());
      openAt(player, Vec3.atBottomCenterOf(spot), rank, forceRed || random.nextFloat() < RED_CHANCE, rank != Rank.of(hunterLevel));
      return true;
   }

   public static void openAt(ServerPlayer player, Vec3 at, Rank rank, boolean red, boolean outranks) {
      close(player);
      ServerLevel level = (net.minecraft.server.level.ServerLevel) player.level();
      Gate gate = new Gate(player, at, rank, red, outranks, level.getGameTime() + WAIT);
      GATES.put(player.getUUID(), gate);
      publish(gate);
      int blocks = (int)Math.round(Math.sqrt(player.distanceToSqr(at)));
      player.sendSystemMessage(Component.translatable(red ? "gate.solo_leveling.open.red" : "gate.solo_leveling.open", rank.name(), blocks,
         Component.translatable("hunt.solo_leveling.compass." + Hunts.compass(player.getX(), player.getZ(), at.x, at.z)), WAIT / 1200L)
         .withColor((red ? 0xFFFF4040 : rank.color) & 0xFFFFFF));
      level.playSound(null, at.x, at.y, at.z, SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 0.6F, red ? 0.6F : 1.0F);
   }

   private static void publish(Gate gate) {
      PlayerData data = Sys.data(gate.player);
      data.num("gate.state", gate.state);
      data.num("gate.rank", gate.rank.ordinal());
      data.num("gate.red", gate.red ? 1 : 0);
      data.num("gate.wave", gate.wave);
      data.num("gate.waves", gate.waves());
      data.num("gate.left", gate.mobs.size());
      data.num("gate.x", (int)Math.floor(gate.at.x));
      data.num("gate.z", (int)Math.floor(gate.at.z));
      data.time("gate.until", gate.until);
      gate.player.syncData(SoloLeveling.DATA);
   }

   private static void unpublish(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      if (data.num("gate.state") != 0) {
         data.num("gate.state", 0);
         player.syncData(SoloLeveling.DATA);
      }
   }

   /** Takes the player's gate away with everything that came out of it. */
   public static void close(ServerPlayer player) {
      Gate gate = GATES.remove(player.getUUID());
      if (gate != null) {
         for (Mob mob : gate.mobs) {
            mob.discard();
         }
      }
      unpublish(player);
   }

   private static Mob spawn(Gate gate, EntityType<?> type, int index, int size, int mobLevel) {
      ServerLevel level = gate.level;
      if (!(type.create(level) instanceof Mob mob)) {
         return null;
      }
      double angle = Math.PI * 2.0 * index / Math.max(1, size) + level.getRandom().nextDouble() * 0.5;
      double radius = 4.0 + level.getRandom().nextDouble() * 4.0;
      Vec3 spot = ground(level, gate.at.x + Math.cos(angle) * radius, gate.at.y, gate.at.z + Math.sin(angle) * radius, gate.at);
      mob.moveTo(spot.x, spot.y, spot.z, level.getRandom().nextFloat() * 360.0F, 0.0F);
      mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.EVENT, null);
      mob.getPersistentData().putBoolean(TAG, true);
      mob.setPersistenceRequired();
      mob.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, MobEffectInstance.INFINITE_DURATION, 0, false, false));
      level.addFreshEntity(mob);
      Mobs.setLevel(mob, mobLevel);
      mob.setTarget(gate.player.isCreative() || gate.player.isSpectator() ? null : gate.player);
      level.sendParticles(ParticleTypes.REVERSE_PORTAL, spot.x, spot.y + 1.0, spot.z, 30, 0.3, 0.8, 0.3, 0.05);
      return mob;
   }

   private static Vec3 ground(ServerLevel level, double x, double y, double z, Vec3 fallback) {
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      int bx = (int)Math.floor(x);
      int bz = (int)Math.floor(z);
      for (int dy = 4; dy >= -6; dy--) {
         int by = (int)Math.floor(y) + dy;
         if (level.getBlockState(pos.set(bx, by - 1, bz)).blocksMotion() && !level.getBlockState(pos.set(bx, by, bz)).blocksMotion()
            && !level.getBlockState(pos.set(bx, by + 1, bz)).blocksMotion()) {
            return new Vec3(bx + 0.5, by, bz + 0.5);
         }
      }
      return fallback;
   }

   private static void nextWave(Gate gate) {
      gate.wave++;
      gate.mobs.clear();
      List<EntityType<? extends Mob>> pool = pool(gate.rank);
      int size = waveSize(gate.rank, gate.wave);
      boolean last = gate.wave == gate.waves();
      for (int i = 0; i < size; i++) {
         Mob mob = spawn(gate, pool.get(gate.level.getRandom().nextInt(pool.size())), i, size, gate.mobLevel(gate.wave, false));
         if (mob != null) {
            gate.mobs.add(mob);
         }
      }
      if (last) {
         EntityType<?> type = lordType(gate.level, gate.rank);
         Mob lord = spawn(gate, type, 0, 1, gate.mobLevel(gate.wave, true));
         if (lord != null) {
            AttributeInstance health = lord.getAttribute(Attributes.MAX_HEALTH);
            if (health != null) {
               health.setBaseValue(health.getBaseValue() * 2.0);
               lord.setHealth(lord.getMaxHealth());
            }
            Affixes.apply(lord, Affixes.pick(gate.red ? 3 : 2, gate.level.getRandom()));
            lord.setCustomName(Component.translatable("gate.solo_leveling.lord", type.getDescription()).withColor((gate.red ? 0xFFFF4040 : gate.rank.color) & 0xFFFFFF));
            lord.setCustomNameVisible(true);
            lord.setGlowingTag(true);
            gate.mobs.add(lord);
         }
      }
      gate.level.playSound(null, gate.at.x, gate.at.y, gate.at.z, SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 24.0F, 0.8F + 0.1F * gate.wave);
      Sys.overlay(gate.player, Component.translatable(last ? "gate.solo_leveling.wave.last" : "gate.solo_leveling.wave", gate.wave, gate.waves()));
      publish(gate);
   }

   private static void enter(Gate gate) {
      gate.state = ACTIVE;
      gate.until = gate.level.getGameTime() + TIME_LIMIT;
      gate.player.sendSystemMessage(Component.translatable("gate.solo_leveling.entered", gate.rank.name()));
      nextWave(gate);
   }

   /** A gate nobody entered breaks: one wave comes out with no reward behind it, and the gate is gone. */
   private static void dungeonBreak(Gate gate) {
      gate.wave = 1;
      List<EntityType<? extends Mob>> pool = pool(gate.rank);
      int size = waveSize(gate.rank, 2);
      for (int i = 0; i < size; i++) {
         Mob mob = spawn(gate, pool.get(gate.level.getRandom().nextInt(pool.size())), i, size, gate.mobLevel(2, false));
         if (mob != null) {
            // these are loose in the world now: no longer the gate's to take back
            mob.getPersistentData().remove(TAG);
         }
      }
      gate.player.sendSystemMessage(Component.translatable("gate.solo_leveling.break", gate.rank.name()).withColor(0xFF5555));
      gate.level.playSound(null, gate.at.x, gate.at.y, gate.at.z, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.5F, 1.4F);
   }

   private static void clear(Gate gate) {
      ServerPlayer player = gate.player;
      PlayerData data = Sys.data(player);
      long xp = reward(gate.hunterLevel(), gate.outranks, gate.red);
      Sys.addXp(player, xp);
      data.add("gate.cleared", 1);
      GearGrades.bossDrop(player, gate.rank);
      int runes = gate.red ? 2 : gate.outranks ? 1 : 0;
      if (runes > 0) {
         ItemStack stack = new ItemStack(ModItems.SKILL_RUNE.get(), runes);
         if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
         }
      }
      player.sendSystemMessage(Component.translatable(runes > 0 ? "gate.solo_leveling.cleared.runes" : "gate.solo_leveling.cleared", gate.rank.name(), xp, runes)
         .withColor(gate.rank.color & 0xFFFFFF));
      gate.level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 0.9F);
      gate.level.sendParticles(ParticleTypes.END_ROD, gate.at.x, gate.at.y + 1.5, gate.at.z, 60, 0.6, 1.2, 0.6, 0.08);
   }

   /** Moves one gate along. True when it is over. */
   private static boolean step(Gate gate) {
      ServerPlayer player = gate.player;
      long now = gate.level.getGameTime();
      if (player.hasDisconnected() || player.level() != gate.level) {
         return true;
      }
      if (CalmRings.at(player) == CalmRings.Calm.HOME) {
         // home is calm: no rift goes on there, and none breaks
         player.sendSystemMessage(Component.translatable("gate.solo_leveling.calm"));
         return true;
      }
      if (gate.state == WAITING) {
         if (now >= gate.until) {
            if (player.distanceToSqr(gate.at) < 64.0 * 64.0) {
               dungeonBreak(gate);
            } else {
               player.sendSystemMessage(Component.translatable("gate.solo_leveling.closed"));
            }
            return true;
         }
         if (player.isAlive() && !player.isSpectator() && player.distanceToSqr(gate.at) < ENTER_RADIUS * ENTER_RADIUS) {
            enter(gate);
         }
         return false;
      }
      if (!player.isAlive() || now >= gate.until || player.distanceToSqr(gate.at) > LEASH * LEASH) {
         player.sendSystemMessage(Component.translatable("gate.solo_leveling.failed", gate.rank.name()).withColor(0xFF5555));
         return true;
      }
      gate.mobs.removeIf(mob -> !mob.isAlive());
      for (Mob mob : gate.mobs) {
         if (mob.getTarget() == null && !player.isCreative()) {
            mob.setTarget(player);
         }
      }
      PlayerData data = Sys.data(player);
      if (data.num("gate.left") != gate.mobs.size()) {
         data.num("gate.left", gate.mobs.size());
         player.syncData(SoloLeveling.DATA);
      }
      if (!gate.mobs.isEmpty()) {
         return false;
      }
      if (gate.wave < gate.waves()) {
         nextWave(gate);
         return false;
      }
      clear(gate);
      return true;
   }

   /** Runs the player's gate one step right now (tests). */
   static void stepNow(ServerPlayer player) {
      Gate gate = GATES.get(player.getUUID());
      if (gate != null && step(gate)) {
         close(player);
      }
   }

   /** The creatures out of the player's gate right now (tests). */
   static List<Mob> wave(ServerPlayer player) {
      Gate gate = GATES.get(player.getUUID());
      return gate == null ? List.of() : List.copyOf(gate.mobs);
   }

   /** The rift itself: a standing ring in the gate's colour with a core of dark light, and a thin beam so it can be found. */
   private static void draw(Gate gate, long now) {
      ServerLevel level = gate.level;
      int color = (gate.red ? 0xFFFF3030 : gate.rank.color) & 0xFFFFFF;
      DustParticleOptions dust = new DustParticleOptions(net.minecraft.world.phys.Vec3.fromRGB24(color).toVector3f(), 1.4F);
      double spin = now * 0.08;
      for (int i = 0; i < 14; i++) {
         double a = spin + Math.PI * 2.0 * i / 14.0;
         // an upright ring, turning slowly
         level.sendParticles(dust, gate.at.x + Math.cos(a) * 1.3 * Math.cos(spin * 0.25), gate.at.y + 1.7 + Math.sin(a) * 1.5,
            gate.at.z + Math.cos(a) * 1.3 * Math.sin(spin * 0.25), 1, 0.0, 0.0, 0.0, 0.0);
      }
      level.sendParticles(ParticleTypes.REVERSE_PORTAL, gate.at.x, gate.at.y + 1.7, gate.at.z, 10, 0.35, 0.7, 0.35, 0.01);
      if (gate.state == WAITING) {
         for (int i = 0; i < 6; i++) {
            level.sendParticles(dust, gate.at.x, gate.at.y + 4.0 + i * 3.0 + (now % 20L) * 0.15, gate.at.z, 1, 0.0, 0.0, 0.0, 0.0);
         }
         if (now % 80L == 0L) {
            level.playSound(null, gate.at.x, gate.at.y, gate.at.z, SoundEvents.PORTAL_AMBIENT, SoundSource.HOSTILE, 0.5F, gate.red ? 0.5F : 0.8F);
         }
      }
   }

   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      if (GATES.isEmpty()) {
         return;
      }
      int tick = event.getServer().getTickCount();
      List<ServerPlayer> over = new ArrayList<>();
      for (Gate gate : GATES.values()) {
         if (tick % 4 == 0) {
            draw(gate, gate.level.getGameTime());
         }
         if (tick % 10 == 0 && step(gate)) {
            over.add(gate.player);
         }
      }
      for (ServerPlayer player : over) {
         close(player);
      }
   }

   @SubscribeEvent
   public static void onPlayerTick(PlayerTickEvent.Post event) {
      if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 100 != 50 || player instanceof net.neoforged.neoforge.common.util.FakePlayer) {
         return;
      }
      if (GATES.containsKey(player.getUUID())) {
         return;
      }
      unpublish(player);
      ServerLevel level = (net.minecraft.server.level.ServerLevel) player.level();
      PlayerData data = Sys.data(player);
      if (data.level < MIN_LEVEL || level.getDifficulty() == Difficulty.PEACEFUL || player.isSpectator() || player.isCreative() || !player.isAlive()
         || Trials.active(player) || Floors.floor(player) != 0 || GateSpace.is(level)) {
         return;
      }
      long now = level.getGameTime();
      long next = data.time("gate.next");
      if (next == 0L || next > now + INTERVAL) {
         data.time("gate.next", now + FIRST_DELAY);
      } else if (now >= next) {
         data.time("gate.next", now + (open(player, false) ? INTERVAL : RETRY));
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         close(player);
      }
   }

   /** Gate creatures left in the world by a crash don't come back. */
   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent event) {
      Entity entity = event.getEntity();
      if (event.loadedFromDisk() && entity instanceof Mob && entity.getPersistentData().getBoolean(TAG)) {
         event.setCanceled(true);
      }
   }
}
