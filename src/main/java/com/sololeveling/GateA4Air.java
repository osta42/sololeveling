package com.sololeveling;

import net.minecraft.util.Mth;

/**
 * The fall of gate a4 as numbers: when a bank of cloud goes by, how the weather changes, how far off the ground is. The
 * server (sounds, wind) and the client (fog, sky) reckon with the same ones, so nothing of it has to be sent.
 */
public final class GateA4Air {
   /** The moods of the gate: the way in, and then one weather for each phase, and the end. */
   public static final int MORNING = 0, FIRST = 1, STORM = 2, LAND = 3, DOWN = 4;
   /** How fast all of it goes past. One number, should it make anybody dizzy. */
   public static final float SPEED = 1.0F;
   /** The turn to a phase, tick by tick: the gust, the cloud shut, what goes and comes behind it, the cloud open again. */
   public static final int GATHER = 8, SHUT = 32, SWAP = 60, OPEN = 100, TURN = 122;
   /** The end: the mist shut, the grass laid behind it, the bump, the mist gone. */
   public static final int MIST = 60, LAY = 64, BUMP = 200, CLEARS = 214, CLEAR = 300, END = 340;
   private static final int PERIOD = 1100, BANK = 130;

   private GateA4Air() {
   }

   private static float ramp(float t, float from, float to) {
      float x = Mth.clamp((t - from) / (to - from), 0.0F, 1.0F);
      return x * x * (3 - 2 * x);
   }

   /** Ticks into the bank of cloud that goes by now, or -1. */
   public static float bank(int mood, float time) {
      if (mood >= LAND) {
         return -1;
      }
      float at = time % PERIOD - (PERIOD - BANK - 260);
      return at >= 0 && at < BANK ? at : -1;
   }

   /** How thick the white is round everyone, 0 to 1. */
   public static float veil(int mood, float since, float time) {
      if (mood == DOWN) {
         return ramp(since, 24, MIST) * (1 - ramp(since, CLEARS, CLEAR));
      }
      float turn = mood == STORM || mood == LAND ? ramp(since, 10, SHUT) * (1 - ramp(since, OPEN, TURN + 16)) : 0;
      float at = bank(mood, time);
      return Math.max(turn, at < 0 ? 0 : 0.78F * ramp(at, 0, 22) * (1 - ramp(at, BANK - 26, BANK)));
   }

   /** How far one sees when the white is shut: nearer in a turn, which hides what is changed, and at the end. */
   public static float sight(int mood, float since) {
      return mood == DOWN ? 7.0F : (mood == STORM || mood == LAND) && since < TURN + 16 ? 7.5F : 30.0F;
   }

   /** The weather that is seen now: it changes behind the white. */
   public static int weather(int mood, float since) {
      return mood == DOWN ? since < 120 ? LAND : DOWN : (mood == STORM || mood == LAND) && since < SWAP ? mood - 1 : mood;
   }

   /** How fast everything rises past, 1 as usual: at the end it slows until it stands. */
   public static float rush(int mood, float since) {
      return SPEED * (mood == DOWN ? 1 - ramp(since, 40, BUMP - 10) : mood == STORM ? 1.25F : 1);
   }

   /** A wall that is slid across the floor: where it is on its way, in blocks from the middle, so many ticks after it came. */
   public static final int WALL_COMES = 40, WALL_GOES = 150;

   public static double wall(float t) {
      return t < WALL_COMES ? -26 - 40 * Math.pow(1 - t / WALL_COMES, 2) : t < WALL_GOES ? -26 + 52 * (t - WALL_COMES) / (WALL_GOES - WALL_COMES) : 26 + .02 * (t - WALL_GOES) * (t - WALL_GOES);
   }

   /** The ground: how many blocks below the floor, when so much (0 to 1) of the last fall is left. */
   public static float depth(float left) {
      return 90 + 260 * left;
   }
}
