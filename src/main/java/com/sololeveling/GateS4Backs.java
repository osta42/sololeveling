package com.sololeveling;

/**
 * The ground of gate s4 (docs/gates/s4-eclipse-wyrm.md, section 3), in plain numbers: the backs of the two dragons, their wings and
 * the dark one's tail, and the wyrm's own back, which is only there in his last phase. No block of it ever moves. Everything
 * that must know where one can stand asks {@link #top}; heights are those of feet, in half blocks.
 */
public final class GateS4Backs {
   public static final int PALE = 0, DARK = 1, WYRM = 2;
   /** What is there now, besides the two bodies: the pale one's east wing laid over, the dark one's tail laid over, the wyrm. */
   public static final int WING = 1, TAIL = 2, HIM = 4;
   public static final double NONE = -99;
   /** Half as wide as a back is, from tail to neck. */
   private static final double[][][] WIDE = {{{118, 3}, {108, 7}, {98, 9.5}, {84, 12.5}, {70, 15}, {56, 16}, {40, 15.5}, {26, 17}, {14, 14}, {6, 10}, {0, 7.5}},
      {{104, 1.5}, {80, 3.6}, {62, 6}, {50, 9}, {40, 12.5}, {28, 14.5}, {14, 15.5}, {2, 17}, {-20, 18}, {-36, 18}, {-46, 14}, {-54, 9.5}, {-58, 7.5}},
      {{50, 2.5}, {40, 6}, {28, 9.5}, {10, 12.5}, {-10, 14}, {-34, 15}, {-44, 12.5}, {-52, 9}, {-56, 7}}};
   private static final double[][][] SWELL = {{{118, -2}, {104, 0}, {90, 0}, {62, 1.5}, {42, .5}, {26, 2}, {12, 1}, {0, 1.5}}, {{104, 4}, {70, 1.5}, {52, .5}, {24, 1}, {6, 0}, {-46, 0}, {-58, 1.5}}, {{50, 3}, {30, .5}, {10, 0}, {-44, 0}, {-56, 2}}};

   /** A wing from above: its rim, its bones, and its height at the root, the wrist and the tip, with their x. */
   public static final class Wing {
      public final int of;
      public final double[][] rim, bones;
      final double[] xs, ys;

      Wing(int of, double[] xs, double[] ys, double[][] rim, double[][] bones) {
         this.of = of;
         this.xs = xs;
         this.ys = ys;
         this.rim = rim;
         this.bones = bones;
      }

      public boolean over(double x, double z) {
         boolean in = false;
         for (int i = 0, j = this.rim.length - 1; i < this.rim.length; j = i++) {
            double[] a = this.rim[i], b = this.rim[j];
            if (a[1] > z != b[1] > z && x < (b[0] - a[0]) * (z - a[1]) / (b[1] - a[1]) + a[0]) {
               in = !in;
            }
         }
         return in;
      }

      public double height(double x) {
         double t = Math.clamp((x - this.xs[0]) / (this.xs[1] - this.xs[0]), 0.0, 1.0), h;
         if (t < 1) {
            h = this.ys[0] + (this.ys[1] - this.ys[0]) * t * (2 - t);
         } else {
            double q = Math.clamp((x - this.xs[1]) / (this.xs[2] - this.xs[1]), 0.0, 1.0);
            h = this.ys[1] + (this.ys[2] - this.ys[1]) * q * q;
         }
         return h;
      }

      /** How far from its nearest bone. */
      public double bone(double x, double z) {
         double least = 99;
         for (double[] b : this.bones) {
            least = Math.min(least, segment(x, z, b[0], b[1], b[2], b[3]));
         }
         return least;
      }

      /** How far from the bone at its front, which stands up a little like a rail. */
      public double front(double x, double z) {
         return Math.min(segment(x, z, this.bones[0][0], this.bones[0][1], this.bones[0][2], this.bones[0][3]), segment(x, z, this.bones[1][0], this.bones[1][1], this.bones[1][2], this.bones[1][3]));
      }
   }

   /** The pale one's west wing, her east wing, the dark one's two. The first two bones are the arm and the longest finger. */
   public static final Wing[] WINGS = {
      new Wing(PALE, new double[]{-47, -78, -101}, new double[]{-.5, 6, 3.5}, new double[][]{{-46, 13}, {-62, 8}, {-80, 6}, {-94, 14}, {-102, 25}, {-101, 37}, {-91, 33}, {-85, 47}, {-74, 39}, {-65, 51}, {-56, 43}, {-46, 47}},
         new double[][]{{-46, 14, -80, 7}, {-80, 7, -102, 26}, {-80, 7, -100, 36}, {-80, 7, -85, 46}, {-80, 7, -65, 50}}),
      new Wing(PALE, new double[]{-24, 1, 28}, new double[]{-.5, 4, -.5}, new double[][]{{-25, 14}, {-10, 9}, {8, 8}, {22, 12}, {30, 19}, {29, 29}, {19, 27}, {11, 38}, {1, 31}, {-8, 43}, {-16, 37}, {-25, 46}},
         new double[][]{{-25, 15, 2, 8.5}, {2, 8.5, 29, 18.5}, {2, 8.5, 28, 28}, {2, 8.5, 11, 37}, {2, 8.5, -8, 42}}),
      new Wing(DARK, new double[]{23, 2, -21}, new double[]{-.5, 4, 2}, new double[][]{{28, -43}, {8, -48}, {-6, -47}, {-18, -38}, {-22, -28}, {-18, -21}, {-10, -27}, {-4, -13}, {5, -21}, {12, -9}, {28, -12}},
         new double[][]{{28, -42, 1, -48}, {1, -48, -21, -30}, {1, -48, -18, -22}, {1, -48, -4, -14}, {1, -48, 12, -10}}),
      new Wing(DARK, new double[]{49, 62, 79}, new double[]{-.5, 1.5, 0}, new double[][]{{44, -43}, {60, -47}, {72, -45}, {81, -38}, {81, -25}, {73, -28}, {67, -15}, {60, -21}, {44, -11}},
         new double[][]{{44, -42, 62, -47}, {62, -47, 81, -37}, {62, -47, 80, -26}, {62, -47, 67, -16}})};
   /** The dark one's tail when it lies over: its line, then half as wide as it is. */
   public static final double[][] LINE = line(new double[][]{{36, 56}, {33, 72}, {6, 76}, {-25, 62}}, 28);

   private GateS4Backs() {
   }

   private static double[][] line(double[][] p, int parts) {
      double[][] all = new double[parts + 1][];
      for (int i = 0; i <= parts; i++) {
         double t = i / (double)parts, u = 1 - t, a = u * u * u, b = 3 * u * u * t, c = 3 * u * t * t, d = t * t * t;
         all[i] = new double[]{a * p[0][0] + b * p[1][0] + c * p[2][0] + d * p[3][0], a * p[0][1] + b * p[1][1] + c * p[2][1] + d * p[3][1], 7.0 - 2.2 * t, 0.3 + 2.4 * Math.sin(Math.PI * t)};
      }
      return all;
   }

   static double segment(double x, double z, double ax, double az, double bx, double bz) {
      double dx = bx - ax, dz = bz - az, t = Math.clamp(((x - ax) * dx + (z - az) * dz) / (dx * dx + dz * dz), 0.0, 1.0);
      return Math.hypot(x - ax - dx * t, z - az - dz * t);
   }

   private static double along(double[][] all, double z, double none) {
      if (z > all[0][0] || z < all[all.length - 1][0]) {
         return none;
      }
      for (int i = 1; i < all.length; i++) {
         if (z >= all[i][0]) {
            double t = (all[i - 1][0] - z) / (all[i - 1][0] - all[i][0]);
            return all[i - 1][1] + (all[i][1] - all[i - 1][1]) * t;
         }
      }
      return none;
   }

   /** Where the middle of a back lies. */
   public static double axis(int of, double z) {
      return switch (of) {
         case PALE -> -36 + 2.5 * Math.sin((z - 20) / 28);
         case DARK -> 36 + (z > 44 ? 3 * Math.sin((z - 44) / 22) : 0);
         default -> 88 + 4.5 * Math.sin(z / 15.0);
      };
   }

   /** Half as wide as a back is here, 0 past its ends. In the second arrangement the dark one's tail bends away. */
   public static double half(int of, double z, int arrangement) {
      return of == DARK && arrangement == 1 && z > 58 ? 0 : along(WIDE[of], z, 0);
   }

   /** From 0 on the ridge to 1 at the flank, more beside it. */
   public static double out(int of, double x, double z, int arrangement) {
      double w = half(of, z, arrangement);
      return w <= 0 ? 9 : Math.abs(x - axis(of, z)) / w;
   }

   /** The height of a back before it is rounded, and its underside. */
   public static double back(int of, double x, double z, int arrangement) {
      double t = out(of, x, z, arrangement);
      return t > 1 ? NONE : along(SWELL[of], z, 0) - 7 * Math.pow(t, 3.5) * Math.min(1, half(of, z, arrangement) / 9);
   }

   public static double belly(int of, double x, double z, int arrangement) {
      double t = out(of, x, z, arrangement), w = half(of, z, arrangement);
      return along(SWELL[of], z, 0) - 7 * Math.min(1, w / 9) - w * .85 * Math.sqrt(Math.max(0, 1 - t * t));
   }

   private static double round(double h) {
      return Math.floor(h * 2 + .5) / 2;
   }

   /** The nearest point of the tail that lies over: {far from its line, half width, height of the line}. */
   public static double[] tail(double x, double z) {
      double[] best = {99, 1, 0};
      for (int i = 1; i < LINE.length; i++) {
         double d = segment(x, z, LINE[i - 1][0], LINE[i - 1][1], LINE[i][0], LINE[i][1]);
         if (d < best[0]) {
            best[0] = d;
            best[1] = LINE[i][2];
            best[2] = LINE[i][3];
         }
      }
      return best;
   }

   public static double tailTop(double x, double z) {
      double[] t = tail(x, z);
      return t[0] > t[1] ? NONE : round(t[2] - 3.5 * Math.pow(t[0] / t[1], 3.5));
   }

   public static double wingTop(int wing, double x, double z) {
      return WINGS[wing].over(x, z) ? round(WINGS[wing].height(x)) : NONE;
   }

   /** Where feet stand at this place, or {@link #NONE}. {@code there} is a sum of {@link #WING}, {@link #TAIL} and {@link #HIM}. */
   public static double top(double x, double z, int arrangement, int there) {
      double best = NONE;
      for (int of = 0; of < ((there & HIM) != 0 ? 3 : 2); of++) {
         double h = back(of, x, z, arrangement);
         if (h > NONE) {
            best = Math.max(best, round(h));
         }
      }
      for (int w = 0; w < WINGS.length; w++) {
         if (w != 1 || (there & WING) != 0) {
            best = Math.max(best, wingTop(w, x, z));
         }
      }
      return (there & TAIL) != 0 ? Math.max(best, tailTop(x, z)) : best;
   }

   /** 1 on the rim of a scale, 0 inside it: they lie like tiles, their free ends to the tail. */
   public static boolean rim(double u, double z) {
      int row = (int)Math.floor(z / 4);
      double off = (row & 1) == 0 ? 0 : 3, dx = u - off - 6 * Math.rint((u - off) / 6), dz = z - row * 4.0;
      return Math.abs(dz - (3.2 - dx * dx * .33)) < .75;
   }

   /** The plates of the pale one's crest: two rows with a road between; {half length, height} or null. */
   public static double[] plate(int k) {
      double z = 90 - k * 8;
      return z < 12 ? null : new double[]{z, 2.4 + (k % 3 == 1 ? .8 : 0), 4.4 + 2.6 * Math.sin(Math.PI * (k + 1) / 11.0)};
   }

   // ---------------------------------------------------------------- what it is made of

   private static double noise(double x, double z, int seed) {
      int ix = (int)Math.floor(x), iz = (int)Math.floor(z);
      double fx = x - ix, fz = z - iz;
      fx = fx * fx * (3 - 2 * fx);
      fz = fz * fz * (3 - 2 * fz);
      return (hash(ix, iz, seed) * (1 - fx) + hash(ix + 1, iz, seed) * fx) * (1 - fz) + (hash(ix, iz + 1, seed) * (1 - fx) + hash(ix + 1, iz + 1, seed) * fx) * fz;
   }

   public static double hash(int x, int y, int z) {
      int h = x * 374761393 + y * 668265263 + z * 1274126177;
      h = (h ^ h >>> 13) * 1274126177;
      return ((h ^ h >>> 16) & 0xFFFFFF) / (double)0x1000000;
   }

   /** Where something grows between the plates of a dragon: grass on the pale one, night moss on the dark one. */
   public static boolean meadow(int of, double x, double z, int arrangement) {
      double t = out(of, x, z, arrangement);
      return of != WYRM && t > .16 && t < .74 && noise(x / 7, z / 9, 5 + of) > (of == PALE ? .56 : z < 4 ? .8 : .6) && z < 92;
   }

   /** The skin on top of a back: a scale, b its rim, c its worn middle, g what grows, l a scale that shines, s bare skin. */
   public static char skin(int of, int x, int z, int arrangement) {
      double u = x - axis(of, z), t = out(of, x, z, arrangement);
      if (meadow(of, x, z, arrangement)) {
         return 'g';
      }
      if (rim(u, z)) {
         return 'b';
      }
      int row = Math.floorDiv(z, 4), col = (int)Math.rint((u - ((row & 1) == 0 ? 0 : 3)) / 6);
      double h = hash(row, col, 60 + of);
      return h > .955 && t < .9 && z < 88 ? 'l' : h < .07 ? 's' : hash(x, of, z) > .8 ? 'c' : 'a';
   }

   /** The skin of a wing: f a bone, m and n the membrane, o its ragged edge. */
   public static char skin(Wing w, int x, int z) {
      if (w.bone(x, z) < (w.front(x, z) < 1.3 ? 1.3 : .75)) {
         return 'f';
      }
      if (!w.over(x, z + 1.6) || !w.over(x + 1.2, z + 1) || !w.over(x - 1.2, z + 1)) {
         return 'o';
      }
      return noise(x / 3.0, z / 7.0, 31) > .55 ? 'n' : 'm';
   }
}
