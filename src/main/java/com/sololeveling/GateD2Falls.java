package com.sololeveling;

/** The numbers of The Chained Falls (docs/gates/d2-chained-falls.md) that blocks, creatures and art share: the three tiers, the stairs, how the river hangs, and how high the water stands. */
public final class GateD2Falls {
   /** The colour of whatever is about to happen: neither the river's nor the rust's. */
   public static final int WARNS = 0xFFE27A;
   /** Moods: the Lord is up; one chain gone; two; and the end, {@code ENDS} and the tier it was reached on. */
   public static final int LORD = 1, ONE = 2, TWO = 3, ENDS = 4;
   /** How high each tier lies. */
   public static final int[] TIER = {0, 6, 12};
   /** Where a tier ends and the next begins, and the back of the last. */
   public static final int EDGE1 = 6, EDGE2 = -12, BACK = -31, CLIFF = -38, GATES = 40;
   /** The river's lip, and the three chains it is hung over: z, y. The first is the lowest and nearest. */
   public static final double LIP = 52.0, HALF = 15.0;
   public static final double[][] CHAINS = {{19, 26}, {0, 30}, {-17, 36}};
   /** How deep the river hangs between them. */
   static final double[] SAGS = {6.0, 8.0, 7.0};
   /** Where the water stands once a tier is given up. */
   public static final double[] FULL = {-1.0, 4.6, 10.6};
   /** Ticks: a broken chain comes down, the river is on the ground, it has risen. */
   public static final int DROPS = 14, LANDS = 26, RISES = 230;
   /** The end: he lets go, the last chain runs out, the head of the river comes over the lip and lands, the gates open, the water has run off, the end. */
   public static final int LETS = 40, COMES = 60, CRASH = 96, OPENS = 190, RUNS = 340, ENDING = 390;
   /** The bollards the chains are made fast to, by arrangement and tier: x, z. */
   public static final double[][][][] POSTS = {{{{-14, 19}, {13, 22}}, {{-15, -1}, {14, -2}}, {{-12, -22}, {11, -19}}}, {{{14, 19}, {-13, 22}}, {{15, -1}, {-14, -2}}, {{12, -22}, {-11, -19}}}};

   private GateD2Falls() {
   }

   public static double smooth(double t) {
      t = Math.clamp(t, 0.0, 1.0);
      return t * t * (3.0 - 2.0 * t);
   }

   /** The side the broad stair to the second tier is on: east in arrangement 0, west in 1. */
   public static int side(int arrangement) {
      return arrangement == 0 ? 1 : -1;
   }

   /** Stairs up from a tier: x, half their width. The first of each two is the broad one. */
   static double[][] stairs(int arrangement, int from) {
      int s = side(arrangement);
      return from == 0 ? new double[][]{{s * 8, 3}, {-s * 19, 1}} : new double[][]{{-s * 7, 3}, {s * 15, 1}};
   }

   /** Half the width of the gorge at the ground, here. */
   public static double wide(double z) {
      double[][] at = {{41, 9.6}, {35, 15}, {29, 25}, {20, 27}, {6, 26}, {-6, 25}, {-14, 22}, {-26, 20.5}, {-34, 18}, {-40, 17}};
      double w = z >= 41 ? 9.6 : 17;
      for (int i = 0; i + 1 < at.length; i++) {
         if (z <= at[i][0] && z >= at[i + 1][0]) {
            double t = smooth((at[i][0] - z) / (at[i][0] - at[i + 1][0]));
            w = at[i][1] + (at[i + 1][1] - at[i][1]) * t;
         }
      }
      return w;
   }

   /** The first row, seen from the south, that belongs to the higher tier. */
   static int edge(int arrangement, int from, double x) {
      for (double[] s : stairs(arrangement, from)) {
         if (Math.abs(x - s[0]) <= s[1] + 1.5) {
            return from == 0 ? EDGE1 : EDGE2;
         }
      }
      return (from == 0 ? EDGE1 : EDGE2) + (int)Math.round(1.7 * Math.sin(x * 0.21 + from * 2.0 + arrangement));
   }

   /** Which tier this is, 0 to 2: stairs belong to the lower one. */
   public static int tier(int arrangement, double x, double z) {
      return z > edge(arrangement, 0, x) ? 0 : z > edge(arrangement, 1, x) ? 1 : 2;
   }

   /** Which tier somebody at this height is on. */
   public static int tierOf(double y) {
      return y < 3.5 ? 0 : y < 9.5 ? 1 : 2;
   }

   /** How high one stands here. */
   public static double ground(int arrangement, double x, double z) {
      int tier = tier(arrangement, x, z);
      if (tier < 2) {
         for (double[] s : stairs(arrangement, tier)) {
            double down = z - (tier == 0 ? EDGE1 : EDGE2);
            if (Math.abs(x - s[0]) <= s[1] && down <= 6) {
               return TIER[tier + 1] + 1 - down;
            }
         }
      }
      return z < BACK ? TIER[2] - Math.min(2.0, Math.floor((BACK - z) / 1.5)) : TIER[tier];
   }

   /** Where the river hangs, over the middle: {@code part} 0 to 2 as the chains are counted, {@code t} from its upper end to its lower. z and y. */
   public static double[] hangs(int part, double t) {
      double z0 = part == 2 ? CLIFF + 0.6 : CHAINS[part + 1][0], y0 = part == 2 ? LIP : CHAINS[part + 1][1], z1 = CHAINS[part][0], y1 = CHAINS[part][1];
      return new double[]{z0 + (z1 - z0) * t, y0 + (y1 - y0) * t - 4.0 * SAGS[part] * t * (1.0 - t)};
   }

   /** How much higher a chain hangs so far from the middle. */
   public static double lifts(double x) {
      return 6.0 * x * x / 900.0;
   }

   /** Where the water stands, below the ground if there is none. */
   public static double water(int mood, double since) {
      if (mood == ONE) {
         return -0.4 + (FULL[1] + 0.4) * smooth((since - LANDS) / RISES);
      }
      if (mood == TWO) {
         return FULL[1] + (FULL[2] - FULL[1]) * smooth((since - LANDS) / RISES);
      }
      if (mood < ENDS) {
         return -1.0;
      }
      double from = FULL[Math.min(2, mood - ENDS)];
      if (since < OPENS) {
         return from + (11.4 - from) * smooth((since - CRASH) / 60.0);
      }
      return 11.4 - 10.9 * smooth((since - OPENS - 14) / (RUNS - OPENS - 14.0));
   }

   /** How many chains are gone. */
   public static int gone(int mood) {
      return mood == ONE ? 1 : mood == TWO ? 2 : mood >= ENDS ? 3 : 0;
   }
}
