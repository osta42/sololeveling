package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Rank-up trials (phase 5). A rank is no longer handed out with the level: once the level is high enough the hunter
 * starts a trial from the Status page and must clear three waves of enemies of the new rank within four minutes,
 * without dying or walking away. Hunters who already held a rank before trials existed keep it.
 */
public final class Trials {
   public static final int WAVES = 3;
   public static final int TIME_LIMIT = 20 * 60 * 4;
   public static final int RETRY_TICKS = 20 * 60;
   public static final double LEASH = 40.0;

   /** The stat points a trial passed gives: a whole level's (owner, 2026-12-24), 7 at level 10 and 30 at 100. */
   public static int rewardPoints(int level) {
      return Sys.pointsFor(level);
   }

   private static final String TAG = "sl_trial";

   private static final class Trial {
      final ServerPlayer player;
      final Rank rank;
      final Vec3 origin;
      final long deadline;
      final List<Mob> mobs = new ArrayList<>();
      int wave;

      Trial(ServerPlayer player, Rank rank, long deadline) {
         this.player = player;
         this.rank = rank;
         this.origin = player.position();
         this.deadline = deadline;
      }
   }

   private static final Map<UUID, Trial> ACTIVE = new HashMap<>();

   private Trials() {
   }

   /** What the rank's trial sends, from the weakest. The last entry is its champion. */
   private static List<EntityType<? extends Mob>> pool(Rank rank) {
      return switch (rank) {
         case E, D -> List.of(EntityType.ZOMBIE, EntityType.SKELETON, EntityType.SPIDER, EntityType.HUSK);
         case C -> List.of(EntityType.HUSK, EntityType.STRAY, EntityType.SPIDER, EntityType.VINDICATOR);
         case B -> List.of(EntityType.HUSK, EntityType.STRAY, EntityType.CAVE_SPIDER, EntityType.VINDICATOR, EntityType.WITHER_SKELETON);
         case A -> List.of(EntityType.STRAY, EntityType.VINDICATOR, EntityType.WITHER_SKELETON, EntityType.BLAZE, EntityType.RAVAGER);
         case S -> List.of(EntityType.VINDICATOR, EntityType.WITHER_SKELETON, EntityType.BLAZE, EntityType.EVOKER, EntityType.RAVAGER);
      };
   }

   /** Enemies in one wave of the rank's trial. */
   public static int waveSize(Rank rank) {
      return 3 + rank.ordinal();
   }

   /** The rank the hunter's level allows next, or null if they hold every rank it allows. */
   public static Rank next(PlayerData data) {
      Rank current = Sys.rank(data);
      if (current.ordinal() + 1 >= Rank.values().length) {
         return null;
      }
      Rank next = Rank.values()[current.ordinal() + 1];
      return data.level >= next.level ? next : null;
   }

   /** From rank B up a trial is open only to a hunter who has cleared a boss raid of that rank or higher. For rank C any boss raid will do: few of them are ranked that low. */
   public static boolean needsBossRaid(PlayerData data, Rank rank) {
      return rank.ordinal() >= Rank.C.ordinal() && !Raids.bossRaidCleared(data, rank == Rank.C ? Rank.E : rank);
   }

   public static boolean active(ServerPlayer player) {
      return ACTIVE.containsKey(player.getUUID());
   }

   public static boolean isTrialMob(Entity entity) {
      return entity.getPersistentData().contains(TAG);
   }

   /** Starts the trial for the next rank. */
   public static boolean begin(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      ServerLevel level = (net.minecraft.server.level.ServerLevel) player.level();
      Rank rank = next(data);
      long now = level.getGameTime();
      if (rank == null || active(player) || !player.isAlive()) {
         return false;
      }
      if (level.getDifficulty() == Difficulty.PEACEFUL || now < data.time("trial.retry") && data.time("trial.retry") - now <= RETRY_TICKS) {
         PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.TRIAL_REFUSED, level.getDifficulty() == Difficulty.PEACEFUL ? 0 : 1,
            (int)Math.max(0L, (data.time("trial.retry") - now) / 20L)));
         return false;
      }
      if (needsBossRaid(data, rank)) {
         PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.TRIAL_REFUSED, rank == Rank.C ? 3 : 2, rank.ordinal()));
         return false;
      }
      Trial trial = new Trial(player, rank, now + TIME_LIMIT);
      ACTIVE.put(player.getUUID(), trial);
      data.num("trial.rank", rank.ordinal());
      data.time("trial.end", trial.deadline);
      nextWave(trial);
      return true;
   }

   private static void nextWave(Trial trial) {
      ServerPlayer player = trial.player;
      ServerLevel level = (net.minecraft.server.level.ServerLevel) player.level();
      PlayerData data = Sys.data(player);
      trial.wave++;
      trial.mobs.clear();
      List<EntityType<? extends Mob>> pool = pool(trial.rank);
      int size = waveSize(trial.rank);
      boolean last = trial.wave == WAVES;
      for (int i = 0; i < size; i++) {
         boolean champion = last && i == 0;
         // the champion is the pool's strongest; the rest come from the others, harder kinds in later waves
         int pick = champion ? pool.size() - 1 : Math.min(pool.size() - 2, level.getRandom().nextInt(Math.min(pool.size() - 1, 1 + trial.wave)));
         Mob mob = pool.get(pick).create(level);
         if (mob == null) {
            continue;
         }
         double angle = Math.PI * 2.0 * i / size + level.getRandom().nextDouble() * 0.4;
         double radius = 6.0 + level.getRandom().nextDouble() * 3.0;
         Vec3 spot = ground(level, trial.origin.x + Math.cos(angle) * radius, trial.origin.y, trial.origin.z + Math.sin(angle) * radius, trial.origin);
         mob.moveTo(spot.x, spot.y, spot.z, level.getRandom().nextFloat() * 360.0F, 0.0F);
         mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
         mob.getPersistentData().putBoolean(TAG, true);
         mob.setPersistenceRequired();
         Mobs.setLevel(mob, trial.rank.level + (champion ? 5 : 0));
         if (champion) {
            AttributeInstance health = mob.getAttribute(Attributes.MAX_HEALTH);
            if (health != null) {
               health.setBaseValue(health.getBaseValue() * 2.0);
               mob.setHealth(mob.getMaxHealth());
            }
            mob.setCustomName(Component.translatable("entity.solo_leveling.champion", mob.getType().getDescription()).withColor(trial.rank.color & 0xFFFFFF));
            mob.setGlowingTag(true);
         }
         // the trial doesn't wait for nightfall
         mob.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, MobEffectInstance.INFINITE_DURATION, 0, false, false));
         level.addFreshEntity(mob);
         mob.setTarget(player);
         level.sendParticles(ParticleTypes.PORTAL, spot.x, spot.y + 1.0, spot.z, 30, 0.3, 0.8, 0.3, 0.4);
         trial.mobs.add(mob);
      }
      level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 24.0F, 1.0F + 0.15F * trial.wave);
      data.num("trial.wave", trial.wave);
      data.num("trial.left", trial.mobs.size());
      player.syncData(SoloLeveling.DATA);
      PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.TRIAL_WAVE, trial.wave, trial.rank.ordinal()));
   }

   /** Standing room near (x, z): the first floor found a few blocks up or down, or the fallback. */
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

   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      if (ACTIVE.isEmpty() || event.getServer().getTickCount() % 10 != 0) {
         return;
      }
      for (Iterator<Trial> it = ACTIVE.values().iterator(); it.hasNext();) {
         if (step(it.next())) {
            it.remove();
         }
      }
   }

   /** Moves one trial along. True when it is over. */
   static boolean step(Trial trial) {
      ServerPlayer player = trial.player;
      PlayerData data = Sys.data(player);
      long now = player.level().getGameTime();
      if (!player.isAlive() || player.isRemoved() || player.hasDisconnected() || now >= trial.deadline || player.position().distanceTo(trial.origin) > LEASH) {
         fail(trial);
         return true;
      }
      trial.mobs.removeIf(mob -> !mob.isAlive());
      for (Mob mob : trial.mobs) {
         if (mob.getTarget() == null) {
            mob.setTarget(player);
         }
      }
      if (data.num("trial.left") != trial.mobs.size()) {
         data.num("trial.left", trial.mobs.size());
         player.syncData(SoloLeveling.DATA);
      }
      if (!trial.mobs.isEmpty()) {
         return false;
      }
      if (trial.wave < WAVES) {
         nextWave(trial);
         return false;
      }
      pass(trial);
      return true;
   }

   /** Runs the player's trial one step right now (tests). */
   static void stepNow(ServerPlayer player) {
      Trial trial = ACTIVE.get(player.getUUID());
      if (trial != null && step(trial)) {
         ACTIVE.remove(player.getUUID());
      }
   }

   /** The creatures of the player's running wave (tests). */
   static List<Mob> wave(ServerPlayer player) {
      Trial trial = ACTIVE.get(player.getUUID());
      return trial == null ? List.of() : List.copyOf(trial.mobs);
   }

   private static void clear(Trial trial) {
      PlayerData data = Sys.data(trial.player);
      for (Mob mob : trial.mobs) {
         mob.discard();
      }
      trial.mobs.clear();
      data.num("trial.wave", 0);
      data.num("trial.left", 0);
   }

   private static void pass(Trial trial) {
      ServerPlayer player = trial.player;
      PlayerData data = Sys.data(player);
      clear(trial);
      data.num("rank", trial.rank.ordinal());
      data.num("rank.set", 1);
      int points = rewardPoints(data.level);
      data.points += points;
      player.setHealth(player.getMaxHealth());
      data.mana = Sys.maxMana(data);
      player.syncData(SoloLeveling.DATA);
      // others nearby hear the rank won; the hunter hears the System's own cue on their screen
      player.level().playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.4F);
      PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.RANK_UP, trial.rank.ordinal(), points));
      Fx.ascend(player, trial.rank.color & 0xFFFFFF, Fx.Rise.RANK);
   }

   private static void fail(Trial trial) {
      ServerPlayer player = trial.player;
      PlayerData data = Sys.data(player);
      clear(trial);
      data.time("trial.retry", player.level().getGameTime() + RETRY_TICKS);
      if (!player.hasDisconnected()) {
         player.syncData(SoloLeveling.DATA);
         PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.TRIAL_FAILED, trial.rank.ordinal(), RETRY_TICKS / 20));
      }
   }

   /** Fixes the rank a hunter holds the first time they are seen: the one their level had already earned them. */
   static void grandfather(PlayerData data) {
      if (data.num("rank.set") != 1) {
         data.num("rank", Rank.of(data.level).ordinal());
         data.num("rank.set", 1);
      }
   }

   @SubscribeEvent
   public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         PlayerData data = Sys.data(player);
         grandfather(data);
         // a trial doesn't survive a restart
         data.num("trial.wave", 0);
         data.num("trial.left", 0);
         player.syncData(SoloLeveling.DATA);
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      Trial trial = ACTIVE.remove(event.getEntity().getUUID());
      if (trial != null) {
         fail(trial);
      }
   }

   @SubscribeEvent
   public static void onDrops(LivingDropsEvent event) {
      if (isTrialMob(event.getEntity())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onExperience(LivingExperienceDropEvent event) {
      if (isTrialMob(event.getEntity())) {
         event.setCanceled(true);
      }
   }

   /** Trial creatures left in the world by a crash don't come back. */
   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent event) {
      if (event.loadedFromDisk() && isTrialMob(event.getEntity())) {
         event.setCanceled(true);
      }
   }
}
