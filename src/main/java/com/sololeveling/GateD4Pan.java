package com.sololeveling;

/** The numbers of The Glass Dunes (docs/gates/d4-glass-dunes.md) that blocks, creatures and art share: the two pans of glass, the dark panes, the dunes round them, and the moods. */
public final class GateD4Pan {
   /** The colour of whatever is about to happen: neither the glass's, the sand's nor the lightning's. */
   public static final int WARNS = 0xFF7048;
   /** Moods: the Lord is up; the storm has come back into it; it is over. */
   public static final int LORD = 1, STORM = 2, CLEARS = 3;
   /** The big pan and the small one. */
   public static final double MZ = -12, BIG = 25, SMALL = 13, SZ = 26;
   /** Dark panes, x and z, by arrangement: glass too thick to come up through. */
   public static final double PANE = 2.7;
   static final double[][][] PANES = {{{-12, -5}, {11, -19}, {-7, -27}, {13, -1}}, {{10, -4}, {-12, -13}, {8, -26}, {-13, 2}}};
   /** The last bolt of the storm, which is still standing: x (for arrangement 0), z. */
   public static final double[] BOLT = {-7, -47};
   /** The end, in ticks: it lies down; the lightning goes home; the sand comes, is over the glass, all is done. */
   public static final int HOME = 50, FLOWS = 90, COVERS = 230, ENDING = 300;

   private GateD4Pan() {
   }

   public static double smooth(double t) {
      t = Math.clamp(t, 0.0, 1.0);
      return t * t * (3.0 - 2.0 * t);
   }

   public static int side(int arrangement) {
      return arrangement == 0 ? 1 : -1;
   }

   private static double line(double x, double z, double ax, double az, double bx, double bz) {
      double dx = bx - ax, dz = bz - az, t = Math.clamp(((x - ax) * dx + (z - az) * dz) / (dx * dx + dz * dz), 0.0, 1.0);
      return Math.hypot(x - ax - dx * t, z - az - dz * t);
   }

   /** How far outside the glass this is; below 0 on it. */
   public static double out(int arrangement, double x, double z) {
      int s = side(arrangement);
      double a = Math.atan2(x, z - MZ), edge = 0.9 * Math.sin(a * 5 + arrangement * 2) + 0.7 * Math.sin(a * 9 + 1);
      double big = Math.hypot(x, z - MZ) - BIG - edge, small = Math.hypot(x - s * 3, z - SZ) - SMALL - 0.5 * Math.sin(x * 0.8), neck = line(x, z, s * 5, 20, 0, 6) - 6.5;
      return Math.min(big, Math.min(small, neck));
   }

   /** Which dark pane lies here, or -1. */
   static int pane(int arrangement, double x, double z) {
      for (int i = 0; i < PANES[arrangement].length; i++) {
         if (Math.hypot(x - PANES[arrangement][i][0], z - PANES[arrangement][i][1]) < PANE) {
            return i;
         }
      }
      return -1;
   }

   private static double rolls(double a, double b, int seed) {
      int ia = (int)Math.floor(a), ib = (int)Math.floor(b);
      double fa = smooth(a - ia), fb = smooth(b - ib);
      double low = Sculpt.hash(ia, ib, seed) * (1 - fa) + Sculpt.hash(ia + 1, ib, seed) * fa, high = Sculpt.hash(ia, ib + 1, seed) * (1 - fa) + Sculpt.hash(ia + 1, ib + 1, seed) * fa;
      return low * (1 - fb) + high * fb;
   }

   /** How high the dunes stand here: 0 on the glass and at its edge. */
   public static double dune(int arrangement, double x, double z) {
      double d = out(arrangement, x, z);
      if (d <= 0) {
         return 0;
      }
      double sx = x * side(arrangement), ridge = rolls((sx * 0.7 + z * 0.75) / 15, (z * 0.6 - sx * 0.35) / 30, 5), small = rolls(sx / 6, z / 6, 8);
      return Math.min(d * 0.82, 4.5 + 15 * ridge * ridge + 3 * small + Math.max(0, d - 20) * 0.12);
   }

   /** How near to a place under the glass one may go: as far as the pan is hollow. */
   static double[] under(int arrangement, double x, double z, double from) {
      for (int i = 0; i < 40 && out(arrangement, x, z) > -from; i++) {
         double tz = z > 14 ? 24 : MZ, d = Math.max(0.1, Math.hypot(x, z - tz));
         x -= x / d * 0.7;
         z -= (z - tz) / d * 0.7;
      }
      return new double[]{x, z};
   }
}
