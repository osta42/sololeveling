package com.sololeveling;

/**
 * Where the stone serpent of gate a5 lies, as numbers: place, fight, creatures and the plan's picture all read this. A turn
 * is counted in degrees from the south, going east (arrangement 1: west). The stair is its back, from {@link #FOOT} to {@link #TOP}; after
 * that it lies round the south of the summit and ends where its neck begins. Section 3 of docs/gates/a5-serpent-stair.md.
 */
public final class GateA5Path {
   /** Half of its body, and half of what one walks on. */
   public static final double HALF = 6.5, WALK = 4.6;
   /** Where the stair ends, where the body ends (its neck is carved), and where its tail begins. */
   public static final double FOOT = -62, TOP = 270, NECK = 432, TAIL = -104;
   /** The summit: how far its floor reaches, and how high the lowest ground is. */
   public static final double SUMMIT = 23;
   public static final int LOW = -40, DEEP = -54;
   /** The three landings, and half of how far one reaches, in degrees. */
   public static final double[] LANDING = {0, 90, 180};
   public static final double WIDE = 21;
   /** How far a landing goes out beyond the body. */
   public static final double PAD = 12;
   /** How far out the road goes that leads to the foot of the stair. */
   public static final double ROAD = 76;
   private static final double[][] RISE = {{-400, -40}, {-62, -40}, {-21, -32}, {21, -32}, {69, -24}, {111, -24}, {159, -16}, {201, -16}, {250, -9}, {286, -9}, {312, -4}, {350, 3}, {375, 5}, {1000, 5}};

   private GateA5Path() {
   }

   public static double side(int arrangement) {
      return arrangement == 0 ? 1 : -1;
   }

   /** How far from the axis its spine lies. */
   public static double far(double turn) {
      if (turn < FOOT) {
         return 56 - (turn - FOOT) * .1;
      }
      return turn <= 282 ? 56 - (turn - FOOT) * .055 : turn >= 325 ? 28 : 37.1 - (turn - 282) * 9.1 / 43;
   }

   /** How high its back is: where feet stand, not yet cut into steps. */
   public static double high(double turn) {
      for (int i = 1; i < RISE.length; i++) {
         if (turn <= RISE[i][0]) {
            double t = (turn - RISE[i - 1][0]) / (RISE[i][0] - RISE[i - 1][0]);
            return RISE[i - 1][1] + (RISE[i][1] - RISE[i - 1][1]) * t;
         }
      }
      return 5;
   }

   /** The same in half blocks, as it is built. */
   public static double step(double turn) {
      return Math.floor(high(turn) * 2 + .01) / 2;
   }

   /** Half its thickness here: the tail runs out. */
   public static double half(double turn) {
      return turn < FOOT ? HALF * Math.max(.12, 1 + (turn - FOOT) / 44) : turn > 285 ? HALF - 2 * Math.min(1, (turn - 285) / 35) : HALF;
   }

   public static double x(double turn, double out, int arrangement) {
      return side(arrangement) * (far(turn) + out) * Math.sin(Math.toRadians(turn));
   }

   public static double z(double turn, double out) {
      return (far(turn) + out) * Math.cos(Math.toRadians(turn));
   }

   /** The turn of a place, from 0 to 360. */
   public static double turn(double x, double z, int arrangement) {
      double a = Math.toDegrees(Math.atan2(side(arrangement) * x, z));
      return a < 0 ? a + 360 : a;
   }

   /** The yaw of one who stands here and looks up the stair. */
   public static float up(double turn, int arrangement) {
      double a = Math.toRadians(turn);
      return (float)Math.toDegrees(Math.atan2(-side(arrangement) * Math.cos(a), -Math.sin(a)));
   }

   /** 1 on a landing, 0 off it, soft at its ends. */
   public static double landing(double turn) {
      double best = 0;
      for (double at : LANDING) {
         best = Math.max(best, Math.clamp((WIDE - Math.abs(turn - at)) / 5, 0, 1));
      }
      return best;
   }

   /** How far a landing goes out beyond the body here, and how far in towards the mountain. The first one, over the forecourt, only goes in: from below one sees the serpent's flank. */
   public static double out(double turn) {
      return turn < 45 ? 0 : PAD * landing(turn);
   }

   public static double in(double turn) {
      return (turn < 45 ? PAD : 1.5) * landing(turn);
   }

   /** How high the bare mountain is here, without anything on it. */
   public static double rock(double x, double z, int arrangement) {
      double r = Math.hypot(x, z), a = turn(x, z, arrangement), out = 24.5, y = -1;
      if (r <= out) {
         return y;
      }
      double n = (soft(x, z, 9, 3) - .5) * 5 + (soft(x, z, 4, 5) - .5) * 3;
      for (double t = a + 360; t >= -110; t -= 360) {
         if (t > NECK) {
            continue;
         }
         double at = far(t), h = high(t), half = Math.max(2, half(t)), in = at - half - in(t), end = at + half + out(t);
         if (end < out + 1) {
            continue;
         }
         if (r < in) {
            // a cliff, steepest at its foot
            double q = Math.clamp((r - out) / Math.max(1, in - out), 0, 1), low = h - 1;
            double lift = Math.pow(1 - q, .72);
            return low + (y - low) * lift + n * Math.min(1, 5 * q * (1 - q)) * 1.2;
         }
         if (r <= end) {
            return r <= at + half - 1 || out(t) > 1 ? h - 1 : h - 1 - 5 * Math.clamp(r - at - half + 1, 0, 1);
         }
         out = end;
         y = h - 5;
      }
      double back = a > 180 ? a - 360 : a;
      if (back > -78 && back < 24 && r < ROAD) {
         // the road from the forecourt to the foot of the stair
         return LOW - 1;
      }
      if (back > -78 && back < 24) {
         out = Math.max(out, ROAD);
         y = LOW - 2;
      }
      double q = Math.clamp((r - out) / 15, 0, 1.4);
      return Math.max(DEEP, y + (DEEP - y) * Math.pow(q, .8) + n * Math.min(1, 4 * q) * 1.3);
   }

   static double hash(int a, int b, int seed) {
      int h = a * 374761393 + b * 668265263 + seed * 1274126177;
      h = (h ^ h >>> 13) * 1103515245;
      h ^= h >>> 16;
      return (h & 0xFFFFFF) / (double)0x1000000;
   }

   /** Soft noise from 0 to 1. */
   static double soft(double x, double z, double wide, int seed) {
      double a = x / wide, b = z / wide;
      int i = (int)Math.floor(a), k = (int)Math.floor(b);
      a -= i;
      b -= k;
      a = a * a * (3 - 2 * a);
      b = b * b * (3 - 2 * b);
      double n = hash(i, k, seed) * (1 - a) + hash(i + 1, k, seed) * a, s = hash(i, k + 1, seed) * (1 - a) + hash(i + 1, k + 1, seed) * a;
      return n * (1 - b) + s * b;
   }
}
