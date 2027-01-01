package com.huntercampaign.scenes;

import net.minecraft.server.level.ServerLevel;

/**
 * Time and weather for scenes. The sky only ever goes forwards, and glides there; the world's own day goes on afterwards from
 * where it has come to. In tests on bare fields, which share one world, it keeps a time of its own and the world feels nothing.
 */
public final class Sky {
   private static final boolean APART = !System.getProperty("huntercampaign.field", "").isEmpty();
   private static long apart = -1L;
   private static long goal = -1L, step;
   private static boolean wet;

   private Sky() {
   }

   /** The hour, 0 to 23999. */
   public static long hour(ServerLevel level) {
      return Math.floorMod(APART && apart >= 0L ? apart : level.getDayTime(), 24000L);
   }

   public static boolean night(ServerLevel level) {
      long hour = hour(level);
      return hour > 13000L && hour < 23000L;
   }

   public static boolean raining(ServerLevel level) {
      return APART ? wet : level.isRaining();
   }

   static void to(ServerLevel level, long time, int ticks, long from, long until) {
      long hour = hour(level);
      boolean there = from <= until ? hour >= from && hour <= until : hour >= from || hour <= until;
      if (there) {
         goal = -1L;
         return;
      }
      long now = APART && apart >= 0L ? apart : level.getDayTime(), way = Math.floorMod(time - hour, 24000L);
      goal = now + way;
      step = Math.max(1L, way / Math.max(1, ticks));
   }

   static boolean moving() {
      return goal >= 0L;
   }

   static void tick(ServerLevel level) {
      if (APART) {
         apart = apart < 0L ? 1000L : apart + 1L;
      }
      if (goal < 0L) {
         return;
      }
      long now = APART ? apart : level.getDayTime();
      long next = Math.min(goal, now + step);
      if (next >= goal) {
         goal = -1L;
      }
      if (APART) {
         apart = next;
      } else if (next > now) {
         level.setDayTime(next);
         // four times a second, so that the sun glides instead of jumping
         if (level.getServer().getTickCount() % 2 == 0) {
            level.getServer().getPlayerList().broadcastAll(new net.minecraft.network.protocol.game.ClientboundSetTimePacket(level.getGameTime(), level.getDayTime(),
               level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DAYLIGHT)), level.dimension());
         }
      }
   }

   static void rain(ServerLevel level, boolean rain) {
      wet = rain;
      if (!APART) {
         level.setWeatherParameters(rain ? 0 : 24000, rain ? 24000 : 0, rain, false);
      }
   }

   static void clear() {
      goal = -1L;
      apart = -1L;
      wet = false;
   }
}
