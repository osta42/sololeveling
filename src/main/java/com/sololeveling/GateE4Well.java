package com.sololeveling;

/** The numbers of The Wishing Well (docs/gates/e4-wishing-well.md) that blocks, creatures and art share: how wide the well is, how the coins lie, how the water rises. */
public final class GateE4Well {
   /** The colour of whatever is about to happen. */
   public static final int WARNS = 0x5FF2FF;
   /** Moods: the Lord is up; it has fallen. */
   public static final int LORD = 1, FILLS = 2;
   /** The rim; the belly of the well, straight to here and closed to a shaft here. */
   public static final int TOP = 72, STRAIGHT = 6, NECK = 30;
   public static final double WIDE = 26.0, SHAFT = 9.6, MOUTH = 8.0;
   /** The heap it sleeps under: its middle, how wide, how high. */
   public static final double HEAPZ = -8.0, HEAP = 4.8, HIGH = 3.0;
   /** Ticks of the ending: the wishes fly, the sky goes grey, it rains, water, it lifts, it is full, the end. */
   public static final int WISHES = 20, GREY = 70, RAIN = 92, WETS = 120, LIFTS = 160, FULL = 430, ENDING = 480;
   /** Great coins: how wide, and where, for each arrangement. */
   public static final double GREAT = 2.6;
   public static final double[][][] GREATS = {{{-9, 4}, {9, 2}, {-8, -14}, {8, -14}}, {{0, 5}, {-12, -3}, {12, -5}, {0, -16}}};
   /** What has fallen in: the winch, the roof. */
   static final double[][] WRECK = {{15.5, -13}, {-15.5, -12.5}};
   /** The drain's row. */
   static final int DRAIN = -2;

   private GateE4Well() {
   }

   public static double smooth(double t) {
      t = Math.clamp(t, 0.0, 1.0);
      return t * t * (3.0 - 2.0 * t);
   }

   /** How far the wall is from the middle at this height. */
   public static double wide(double y) {
      if (y <= STRAIGHT) {
         return WIDE;
      }
      if (y < NECK) {
         double t = (y - STRAIGHT) / (NECK - STRAIGHT);
         // a bell: slowly at first, then quickly, then up into the shaft
         return SHAFT + (WIDE - SHAFT) * (0.45 * Math.sqrt(Math.max(0.0, 1.0 - t * t)) + 0.55 * (1.0 - smooth(t)));
      }
      return SHAFT + (MOUTH - SHAFT) * Math.min(1.0, (y - NECK) / (TOP - NECK));
   }

   /** The side the drain is on: west in arrangement 0, east in 1. */
   public static int side(int arrangement) {
      return arrangement == 0 ? -1 : 1;
   }

   /** How high the coins lie here, in half steps, without the heap it sleeps under. */
   public static double ground(int arrangement, double x, double z) {
      double r = Math.hypot(x, z), a = Math.atan2(x, z), n = 0.5 + 0.3 * Math.sin(a * 3 + 1.3 + arrangement * 2.1) + 0.2 * Math.sin(a * 7 + arrangement * 1.7);
      double h = smooth((r - 16.2) / 9.0) * (1.4 + 2.8 * n) + 0.35 * Math.sin(x * 0.9 + z * 0.35) * smooth((r - 17.0) / 4.0);
      double[] wreck = WRECK[arrangement];
      h = Math.min(h, 0.4 + 0.3 * Math.max(0.0, Math.hypot(x - wreck[0], z - wreck[1]) - 6.0));
      if (x * side(arrangement) > 8) {
         h = Math.min(h, Math.max(0.0, Math.abs(z - DRAIN) - 2.4) * 0.55);
      }
      // the landing, and three broad steps before it
      double d = z > 20 ? Math.abs(x) : Math.hypot(x, z - 20);
      if (d < 7.7) {
         h = d < 4.7 ? 2.0 : d < 5.7 ? 1.5 : d < 6.7 ? 1.0 : 0.5;
      } else if (d < 11.0) {
         h = Math.min(h, (d - 7.7) * 0.6 + 0.5);
      }
      return Math.max(0.0, Math.round(h * 2.0) / 2.0);
   }

   public static boolean landing(double x, double z) {
      return (z > 20 ? Math.abs(x) : Math.hypot(x, z - 20)) < 7.7;
   }

   /** The heap it sleeps under. */
   public static double heap(double x, double z) {
      double d = Math.hypot(x, z - HEAPZ) / HEAP;
      return d >= 1.0 ? 0.0 : Math.round((HIGH + 0.4) * (1.0 - d * d) * 2.0) / 2.0;
   }

   /** Where the water stands, so many ticks into the ending. */
   public static double water(double t) {
      if (t < WETS) {
         return -1.0;
      }
      if (t < LIFTS) {
         return -0.2 + 1.6 * smooth((t - WETS) / (LIFTS - WETS));
      }
      double f = Math.min(1.0, (t - LIFTS) / (FULL - LIFTS));
      return 1.4 + (TOP - 0.11 - 1.4) * (0.4 * f + 0.6 * smooth(f));
   }

   /** The grass round the rim. */
   public static double grass(double x, double z) {
      double r = Math.hypot(x, z), a = Math.atan2(x, z);
      return TOP + Math.round(smooth((r - 17.0) / 15.0) * (4.6 + 1.8 * Math.sin(a * 3 + 0.7) + 1.2 * Math.sin(a * 5 + 2)));
   }
}
