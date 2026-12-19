package com.sololeveling;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * The link to the Jobs+ mod, when it is installed: progress in any of its jobs also pays System XP. Jobs+ has no events
 * to listen to, so once a second this reads each player's job levels (by reflection, so nothing here needs Jobs+ to
 * compile or load) and pays for what was gained since the last look.
 */
public final class JobsPlus {
   public static final String MODID = "jobsplus";
   /** A whole job level is worth this share of the hunter's reward basis, plus {@link #SHARE_PER_LEVEL} per job level. */
   public static final double SHARE_BASE = 0.02;
   public static final double SHARE_PER_LEVEL = 0.002;
   public static final double SHARE_MAX = 0.10;
   private static final int PERIOD = 20;
   /** Per player: each job (its Jobs+ instance) and the level and experience it had at the last look. */
   private static final Map<UUID, Map<Object, double[]>> SEEN = new HashMap<>();
   private static Method getJobs;
   private static Method getInstance;
   private static Method getLevel;
   private static Method getExperience;
   private static Method toLevelUp;
   private static boolean broken;

   private JobsPlus() {
   }

   public static boolean loaded() {
      return !broken && ModList.get().isLoaded(MODID);
   }

   /** Job levels gained between two looks at a job, as a number with a fraction; need[i] is the experience level (from + i) takes. */
   public static double progress(int fromLevel, double fromExp, int toLevel, double toExp, double[] need) {
      if (toLevel < fromLevel || need.length < toLevel - fromLevel + 1) {
         return 0.0;
      }
      double before = need[0] > 0.0 ? Math.clamp(fromExp / need[0], 0.0, 1.0) : 0.0;
      double last = need[toLevel - fromLevel];
      double after = last > 0.0 ? Math.clamp(toExp / last, 0.0, 1.0) : 0.0;
      return Math.max(0.0, toLevel - fromLevel + after - before);
   }

   /** System XP for that much job progress: a share of what the hunter's own level costs, larger for a higher job level. */
   public static long xp(double progress, int jobLevel, int hunterLevel) {
      double share = Math.min(SHARE_MAX, SHARE_BASE + SHARE_PER_LEVEL * jobLevel);
      return Math.round(progress * share * Sys.rewardBasis(hunterLevel));
   }

   private static void bind(Object jobsPlayer) throws ReflectiveOperationException {
      if (getJobs == null) {
         getJobs = Class.forName("com.daqem.jobsplus.player.JobsPlayer").getMethod("jobsplus$getJobs");
         Class<?> job = Class.forName("com.daqem.jobsplus.player.job.Job");
         getInstance = job.getMethod("getJobInstance");
         getLevel = job.getMethod("getLevel");
         getExperience = job.getMethod("getExperience");
         toLevelUp = job.getMethod("getExperienceToLevelUp", int.class);
      }
   }

   /** Looks at the player's jobs and pays for what they gained since the last look. Returns the XP paid. */
   public static long poll(ServerPlayer player) {
      if (!loaded()) {
         return 0L;
      }
      long paid = 0L;
      // inside a sealed gate the gains are still noted, so they are not paid out later, but nothing is paid
      boolean paused = SealedGates.inside(player);
      try {
         bind(player);
         Map<Object, double[]> seen = SEEN.computeIfAbsent(player.getUUID(), id -> new HashMap<>());
         for (Object job : (List<?>)getJobs.invoke(player)) {
            Object key = getInstance.invoke(job);
            if (key == null) {
               continue;
            }
            int level = ((Number)getLevel.invoke(job)).intValue();
            double exp = ((Number)getExperience.invoke(job)).doubleValue();
            double[] was = seen.put(key, new double[]{level, exp});
            if (was == null || level < (int)was[0] || level - (int)was[0] > 200) {
               continue;
            }
            int from = (int)was[0];
            double[] need = new double[level - from + 1];
            for (int i = 0; i < need.length; i++) {
               need[i] = ((Number)toLevelUp.invoke(null, from + i)).doubleValue();
            }
            long xp = xp(progress(from, was[1], level, exp, need), level, Sys.data(player).level);
            if (xp > 0L && !paused) {
               Sys.addXp(player, xp);
               paid += xp;
            }
         }
      } catch (ReflectiveOperationException | RuntimeException e) {
         // a Jobs+ version this was not written for: stop looking rather than fail every second
         broken = true;
         com.mojang.logging.LogUtils.getLogger().warn("Jobs+ link turned off: {}", e.toString());
      }
      if (paid > 0L) {
         player.syncData(SoloLeveling.DATA);
      }
      return paid;
   }

   @SubscribeEvent
   public static void onTick(PlayerTickEvent.Post event) {
      if (event.getEntity() instanceof ServerPlayer player && player.tickCount % PERIOD == 0) {
         poll(player);
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      SEEN.remove(event.getEntity().getUUID());
   }
}
