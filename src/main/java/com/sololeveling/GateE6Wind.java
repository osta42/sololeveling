package com.sololeveling;

import net.minecraft.util.Mth;

/**
 * The wind of Kite Hill as one sum that the server, every hunter's own game and the drawing all work out alike
 * (docs/gates/e6-kite-hill.md, section 4). A gust is told once, by the state of the hall: which way, and since when. All
 * places are the gate's own.
 */
public final class GateE6Wind {
   /** What the hall's state says besides the way: a breeze, a gust, or that the wind has dropped for good. */
   public static final int BREEZE = 0, GUST = 1, STILL = 2;
   /** The front starts on its way after this many ticks, this far out, and runs this fast; the wind blows this long behind it and dies away. */
   public static final float SETS_OUT = 26.0F, OUT = 34.0F, PACE = 1.5F, BLOWS = 44.0F, RISES = 8.0F, FADES = 14.0F;
   /** When the last of a gust has left the hill. */
   public static final int LASTS = (int)(SETS_OUT + 2.0F * OUT / PACE + BLOWS + FADES);
   /** How far one who stands still on the ground is carried in a tick, and the share of the game's own dragging that takes. */
   private static final double DRIFT = 0.135, GROUND = 0.454, AIR = 0.024;

   private GateE6Wind() {
   }

   public static int state(int way, int what, int arrangement) {
      return way & 7 | what << 3 | arrangement << 5;
   }

   public static int way(int state) {
      return state & 7;
   }

   public static int what(int state) {
      return state >> 3 & 3;
   }

   public static int arrangement(int state) {
      return state >> 5 & 1;
   }

   /** The way it blows to: 0 is east, 2 south, 4 west, 6 north. */
   public static double wx(int way) {
      return Math.cos(way * Math.PI / 4.0);
   }

   public static double wz(int way) {
      return Math.sin(way * Math.PI / 4.0);
   }

   /** The tick at which the front comes to this place. */
   public static double comes(int way, double x, double z) {
      return SETS_OUT + (OUT + x * wx(way) + (z - GateE6Place.MIDDLE) * wz(way)) / PACE;
   }

   private static double smooth(double x) {
      x = Mth.clamp(x, 0.0, 1.0);
      return x * x * (3.0 - 2.0 * x);
   }

   /** How hard a gust blows here, 0 to 1, so many ticks after it was told; before anything that stands in its way. */
   public static double blows(int way, double since, double x, double z) {
      double t = since - comes(way, x, z);
      return t <= 0.0 ? 0.0 : smooth(t / RISES) * (1.0 - smooth((t - BLOWS) / FADES));
   }

   /** How open this place is to a wind that way: 0 behind a stone or the mill, 1 in the open. */
   public static double open(int arrangement, int way, double x, double z) {
      double open = shade(way, x, z, 0.0, GateE6Place.MILL_Z, 4.6, 12.0);
      for (double[] stone : GateE6Place.STONES[arrangement]) {
         open = Math.min(open, shade(way, x, z, stone[0], stone[1], 1.35, 6.5));
      }
      return open;
   }

   private static double shade(int way, double x, double z, double sx, double sz, double wide, double far) {
      double dx = x - sx, dz = z - sz, along = dx * wx(way) + dz * wz(way), beside = Math.abs(-dx * wz(way) + dz * wx(way));
      if (along < 0.0 || along > far + 2.0 || beside > wide + 1.0) {
         return 1.0;
      }
      return Math.max(smooth(beside - wide), smooth((along - far) / 2.0));
   }

   /** What the wind is to somebody standing here: 0 to 1. None at the foot of the hill, and none that would press them to its edge. */
   public static double feels(int state, double since, double x, double z) {
      if (what(state) != GUST) {
         return 0.0;
      }
      int way = way(state);
      double power = blows(way, since, x, z);
      if (power <= 0.0) {
         return 0.0;
      }
      double rz = z - GateE6Place.MIDDLE, far = Math.hypot(x, rz), out = far < 0.1 ? 0.0 : (x * wx(way) + rz * wz(way)) / far;
      if (out > 0.0) {
         power *= 1.0 - out * smooth((far - 21.0) / 4.0);
      }
      return power * smooth((21.5 - z) / 3.0) * open(arrangement(state), way, x, z);
   }

   /** What to add to somebody's movement this tick, along the wind, for this much of it. */
   public static double push(double feels, boolean ground, double already) {
      double want = DRIFT * feels;
      // never faster than the wind itself
      return ground ? want * GROUND : Mth.clamp(want * 2.4 - already, 0.0, AIR * feels);
   }
}
