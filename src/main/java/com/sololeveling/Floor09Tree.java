package com.sololeveling;

import java.util.ArrayList;
import java.util.List;

/**
 * The Root Chapel (docs/floors/09-root-chapel.md) as places and materials: one tree made of strands, and the wooden chapel
 * it has grown through. A strand is a smooth curve with a width that changes along it; trunk, boughs and roots are all
 * strands, so bark runs from a bough down the trunk and out along the nave without a seam. The blocks ({@link Floor09})
 * and the carved bark ({@link Floor09Shapes}) are both made from the same list. Plain Java: nothing of the game in here.
 */
final class Floor09Tree {
   static final int X = 45, LOW = -20, HIGH = 58, Z = 75;
   /** The tree's middle. */
   static final double TZ = -54;
   static final byte NONE = 0, BOARDS = 1, RUNNER = 2, LATTICE = 3, CHANCEL = 4, PORCH = 5, PORCHWALL = 6, STAVE = 7, FOOT = 8, ROOF = 9, RIB = 10, POST = 11, CAVE = 12, MUD = 13, CRYPT = 14,
      BARK = 15, FOLD = 16, STRIPPED = 17, SLAB = 18, NORTH = 19, SOUTH = 20, EAST = 21, FENCE = 22, WALL = 23, TIE = 24, PURLIN = 25, COPPER = 26, HANGING = 27, TILE = 28, LIGHT = 64;

   /** A curve through points (x, y, z, radius), as many small steps. */
   static final class Strand {
      final String name;
      final double[][] at;

      Strand(String name, double[]... p) {
         this.name = name;
         List<double[]> all = new ArrayList<>();
         for (int i = 0; i + 1 < p.length; i++) {
            double[] a = p[Math.max(0, i - 1)], b = p[i], c = p[i + 1], d = p[Math.min(p.length - 1, i + 2)];
            double far = Math.sqrt((c[0] - b[0]) * (c[0] - b[0]) + (c[1] - b[1]) * (c[1] - b[1]) + (c[2] - b[2]) * (c[2] - b[2]));
            int n = Math.max(2, (int)Math.ceil(far / 0.5));
            for (int k = 0; k < n; k++) {
               double t = k / (double)n, tt = t * t, ttt = tt * t;
               double[] q = new double[4];
               for (int j = 0; j < 4; j++) {
                  q[j] = 0.5 * (2 * b[j] + (c[j] - a[j]) * t + (2 * a[j] - 5 * b[j] + 4 * c[j] - d[j]) * tt + (3 * b[j] - a[j] - 3 * c[j] + d[j]) * ttt);
               }
               all.add(q);
            }
         }
         all.add(p[p.length - 1]);
         this.at = all.toArray(double[][]::new);
      }

      /** The curve at t from 0 to 1. */
      double[] at(double t) {
         double f = Math.clamp(t, 0.0, 1.0) * (this.at.length - 1);
         int i = Math.min(this.at.length - 2, (int)f);
         double k = f - i;
         double[] a = this.at[i], b = this.at[i + 1];
         return new double[] {a[0] + (b[0] - a[0]) * k, a[1] + (b[1] - a[1]) * k, a[2] + (b[2] - a[2]) * k, a[3] + (b[3] - a[3]) * k};
      }

      double length() {
         return this.at.length * 0.5;
      }
   }

   static double[] p(double x, double y, double z, double r) {
      return new double[] {x, y, z, r};
   }

   static final int TRUNKS = 11;
   static final List<Strand> TRUNK = new ArrayList<>(), BOUGHS = new ArrayList<>(), ROOTS = new ArrayList<>(), ARCH = new ArrayList<>(), BELOW = new ArrayList<>();

   /** How far from the tree's middle its strands stand at a height, and how thick they are. */
   static double ring(double y) {
      return 5.5 + 6.2 * Math.exp(-Math.max(0, y - 2) / 5.0);
   }

   static double thick(double y) {
      return 2.85 + 0.85 * Math.exp(-Math.max(0, y - 2) / 7.0);
   }

   static double angle(int strand, double y) {
      return Math.PI * 2 * strand / TRUNKS + 0.31 + (y - 2) / 26.0 * 1.9 + 0.12 * Math.sin(strand * 2.1 + y * 0.22);
   }

   static {
      for (int i = 0; i < TRUNKS; i++) {
         double[][] q = new double[7][];
         double[] ys = {0.5, 4, 8, 13, 18, 23, 27.5};
         for (int k = 0; k < 7; k++) {
            double y = ys[k], a = angle(i, y), r = ring(y) + 0.5 * Math.sin(i * 1.7 + k);
            q[k] = p(Math.cos(a) * r, y, TZ + Math.sin(a) * r, thick(y) * (0.88 + 0.24 * Sculpt.hash(i, k, 5)));
         }
         TRUNK.add(new Strand("trunk" + i, q));
      }
      BOUGHS.add(new Strand("nw", p(-2, 21, -56, 3.3), p(-6, 32, -61, 2.7), p(-13, 39, -65, 1.8), p(-20, 44, -67, .6)));
      BOUGHS.add(new Strand("top", p(0, 21, -54, 3.5), p(-1.5, 35, -56, 2.8), p(3, 44, -54, 1.8), p(1, 51, -56, .6)));
      BOUGHS.add(new Strand("south", p(2, 21, -52, 3.5), p(4, 33, -47, 2.8), p(8, 41, -39, 2), p(12, 48, -32, .7)));
      BOUGHS.add(new Strand("long", p(-2, 21, -51, 3.3), p(-5, 30, -42, 2.7), p(-10, 36, -29, 2), p(-8, 41, -18, 1.3), p(-3, 44, -10, .5)));
      BOUGHS.add(new Strand("low", p(3, 19, -52, 2.9), p(10, 24, -43, 2.3), p(18, 26, -31, 1.7), p(16, 30, -20, 1.1), p(9, 29, -9, .5)));
      BOUGHS.add(new Strand("west", p(-4, 20, -53, 3), p(-15, 27, -50, 2.3), p(-26, 31, -42, 1.6), p(-33, 34, -31, 1), p(-36, 32, -22, .45)));
      BOUGHS.add(new Strand("east", p(4, 21, -55, 3), p(15, 29, -57, 2.3), p(24, 33, -52, 1.6), p(31, 37, -42, 1), p(33, 39, -34, .45)));
      BOUGHS.add(new Strand("ne", p(2, 20, -57, 2.5), p(11, 27, -64, 1.6), p(17, 32, -67, .7)));
      // the great roots: over the floor and under it again by turns
      ROOTS.add(new Strand("rootW", p(-6, 6, -47, 3), p(-10.5, 3.4, -41, 2.3), p(-14.5, 2.9, -35, 2), p(-15.5, .2, -29, 1.8), p(-15.5, -.1, -23, 1.6), p(-15, -2.8, -18, 1.4), p(-14.3, -.2, -11, 1.5), p(-14.4, 0, -3, 1.5), p(-15.2, .3, 5, 1.7),
         p(-14.6, -.2, 11, 1.4), p(-14, -2.6, 16, 1.1), p(-14.2, -.1, 22, 1.2), p(-14.8, -.3, 29, 1.1), p(-15.4, -2.2, 35, .7)));
      ROOTS.add(new Strand("rootE", p(6, 6, -47, 3), p(10.5, 3.3, -41, 2.3), p(14.5, 2.8, -34, 2), p(15.8, 0, -27, 1.8), p(15.3, -.2, -21, 1.6), p(14.6, -2.8, -15, 1.4), p(14.3, -.3, -7, 1.5), p(14.8, 0, 1, 1.5), p(15.2, .3, 7, 1.7),
         p(14.4, -2.6, 13, 1.2), p(14.2, -.2, 19, 1.3), p(14.6, -.2, 26, 1.2), p(16, -2.4, 34, .7)));
      ROOTS.add(new Strand("rootFarW", p(-9, 6, -50, 2.7), p(-16, 3.1, -43, 2), p(-26, 2.9, -38, 1.8), p(-35, 3, -35, 1.7), p(-40.5, .6, -29, 1.7), p(-41, .2, -19, 1.6), p(-37, -2.8, -9, 1.3), p(-31, -.1, 0, 1.4), p(-30.5, -.2, 10, 1.2), p(-30, -2, 20, .6)));
      ROOTS.add(new Strand("rootFarE", p(9, 6, -50, 2.7), p(17, 3, -42, 2), p(27, 2.8, -38, 1.7), p(35, 2.9, -36, 1.6), p(40.5, .5, -28, 1.7), p(40.6, 0, -17, 1.5), p(37, -2.6, -8, 1.2), p(31, 0, 1, 1.4), p(30.6, -.3, 13, 1.2), p(30, -2, 22, .6)));
      ROOTS.add(new Strand("rootNW", p(-8, 6, -59, 2.6), p(-15, 3, -63, 1.9), p(-24, 2.9, -62, 1.7), p(-32, 1.4, -56, 1.3), p(-36, 3.6, -48, .9)));
      ROOTS.add(new Strand("rootNE", p(8, 6, -60, 2.6), p(15, 3, -66, 1.9), p(23, 2.8, -66, 1.6), p(30, 1.3, -63, 1.2), p(34, 3.5, -58, .8)));
      ROOTS.add(new Strand("rootN", p(-3, 6, -63, 2.6), p(-7, 3, -68, 1.8), p(-13, 3, -71, 1.2)));
      // roots along the chancel's edge, where the boards broke
      ROOTS.add(new Strand("bankW", p(-13.5, 1.2, -33.6, 1.8), p(-20, 2.2, -33.2, 1.7), p(-28.5, 1, -33.8, 1.5)));
      ROOTS.add(new Strand("bankE", p(13.5, 1.4, -33.6, 1.8), p(21, 2, -33.4, 1.7), p(28.5, 1.1, -33.8, 1.5)));
      // two strands wound about each other, over the runner
      ARCH.add(new Strand("archA", p(-15.4, -.5, 8.4, 2), p(-14, 4.6, 7.6, 1.8), p(-8.5, 8.9, 7.2, 1.6), p(0, 10.2, 8.4, 1.6), p(8.5, 9.2, 8.6, 1.5), p(14, 4.8, 7.8, 1.7), p(15.3, -.5, 7.2, 1.9)));
      ARCH.add(new Strand("archB", p(-15.8, -.5, 6, 1.5), p(-14.8, 5, 8.6, 1.3), p(-9, 10.2, 9, 1.2), p(0, 11.2, 7.2, 1.2), p(9, 10.3, 7, 1.2), p(14.9, 5.2, 9, 1.3), p(15.7, -.5, 9.4, 1.5)));
      // under the floor
      BELOW.add(new Strand("tap", p(0, 4, -54, 4.6), p(.5, -3, -53.6, 3.6), p(-.4, -8, -54.3, 2.6), p(0, -14, -54, 1.5)));
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6 + .5, c = Math.cos(a), s = Math.sin(a);
         BELOW.add(new Strand("under" + i, p(c * 6, 2, TZ + s * 6, 2.3), p(c * 8, -3.5, TZ + s * 8, 1.6), p(c * 9.8, -8.5, TZ + s * 9.8, 1.1), p(c * 11.4, -14, TZ + s * 11.4, .8)));
      }
      for (int i = -1; i <= 1; i++) {
         BELOW.add(new Strand("drink" + i, p(i * 2, 2, -48, 1.9), p(i * 3, -3.2, -46, 1.5), p(i * 2.8, -6, -43.4, 1.1), p(i * 2.6, -7.3, -40.6, .75)));
      }
   }

   // ---------------------------------------------------------------- the ground

   /** Half the width of crossing and chancel at the floor. */
   static double wide(double z) {
      if (z > -12) {
         return 32.4;
      }
      if (z >= -34) {
         return 42 - Math.max(0, z + 17) * 0.5;
      }
      return z > -58 ? 38 : 38 - (-58 - z) * 1.3;
   }

   /** The nave's roof, from inside. */
   static double roof(double x) {
      return 40 - 20 * Math.pow(Math.min(1.0, Math.abs(x) / 33.0), 1.2);
   }

   /** Where feet stand on the steps to the chancel, or a number below 0 where there are none. */
   static double step(int x, int z) {
      boolean here = Math.abs(x) <= 12 || Math.abs(x) >= 29 && Math.abs(x) <= 37;
      return here && z <= -27 && z >= -33 ? (-26 - z) * 0.5 : -1;
   }

   private final byte[] at = new byte[(2 * X + 1) * (HIGH - LOW + 1) * (2 * Z + 1)];
   private final boolean[] air = new boolean[this.at.length];

   private static int key(int x, int y, int z) {
      return ((x + X) * (HIGH - LOW + 1) + y - LOW) * (2 * Z + 1) + z + Z;
   }

   private static boolean in(int x, int y, int z) {
      return Math.abs(x) <= X && y >= LOW && y <= HIGH && Math.abs(z) <= Z;
   }

   byte get(int x, int y, int z) {
      return in(x, y, z) ? this.at[key(x, y, z)] : NONE;
   }

   boolean open(int x, int y, int z) {
      return in(x, y, z) && this.air[key(x, y, z)] && this.at[key(x, y, z)] == NONE;
   }

   private void set(int x, int y, int z, int m) {
      if (in(x, y, z)) {
         this.at[key(x, y, z)] = (byte)m;
      }
   }

   private void put(int x, int y, int z, int m) {
      if (this.open(x, y, z)) {
         this.at[key(x, y, z)] = (byte)m;
      }
   }

   private boolean room(int x, int y, int z) {
      int ax = Math.abs(x);
      if (z >= 57 && z <= 72 && ax <= 8 && y >= 0 && y <= 8) {
         return true;
      }
      if (z == 56 && ax <= 5 && y >= 0 && y <= (ax == 5 ? 6 : 7)) {
         return true;
      }
      if (z >= 41 && z <= 55 && ax <= 24 && y >= 0 && y <= 11) {
         return true;
      }
      if (z == 40 && y >= 0 && (ax <= 7 && y <= 11 - Math.max(0, ax - 5) || ax >= 21 && ax <= 23 && y <= 3)) {
         return true;
      }
      if (z >= -12 && z <= 39 && ax <= 32 && y >= 0 && y < roof(x)) {
         return true;
      }
      if (z < -4 && z >= -73) {
         // the crossing, the chancel and the hollow in the rock over them
         double lump = (Sculpt.blob(x + 200, z + 200, 9) + Sculpt.blob(y * 2 + 90, x + z + 300, 4) - 1.0) * 5.0;
         double up = Math.max(0, y) / 57.0, half = wide(z) * (1 - 0.5 * Math.pow(up, 2.6)) + (y > 7 ? lump * Math.min(1, (y - 7) / 8.0) : 0);
         double top = 55 - Math.max(0, z + 30) * 0.42 - 13 * Math.pow(Math.min(1, ax / 44.0), 2.2) + lump * 0.7, back = -73.4 + 9 * up * up + (y > 9 ? lump * 0.5 : 0);
         double floor = z <= -34 ? 4 : Math.max(0, step(x, z));
         if (ax <= Math.min(half, 43.4) && y < Math.min(top, 56) && z >= back && y >= Math.floor(floor + 1e-6) && (z < -12 || y > 19 && y > roof(x) + 1.2)) {
            return true;
         }
      }
      if (z <= 26 && z >= -44 && ax <= 9 && y >= -12 && y <= -4 - ax * ax / 27.0) {
         return true;
      }
      double d = Math.hypot(x, z - TZ);
      if (d <= 13.4) {
         double floor = -14 + Math.clamp((z + 45) * 0.5, 0.0, 2.0);
         if (y >= Math.floor(floor + 1e-6) && y <= -2 - Math.pow(d / 13.4, 2.4) * 5) {
            return true;
         }
      }
      if (d <= 1.9 && y < -13 && y > LOW) {
         return true;
      }
      // the way down in the west aisle, and the way up on the chancel's east
      if (x >= -27 && x <= -24 && z >= 24 && z <= 35) {
         int b = z - 36;
         return y >= b && y <= b + 5;
      }
      if (x >= -27 && x <= -9 && z >= 20 && z <= 23 && y >= -12 && y <= -8) {
         return true;
      }
      if (z >= -56 && z <= -53 && x >= 12 && x <= 31) {
         int b = x - 28;
         return y >= Math.max(-14, b) && y <= b + 5 + (x == 12 ? 1 : 0);
      }
      // the floor's tears, down into the under-chapel
      return ax <= 1 && y < 0 && y >= -4 && tear(z);
   }

   static boolean tear(int z) {
      return z >= 24 && z <= 26 || z >= 15 && z <= 22 || z >= -7 && z <= 2 || z >= -22 && z <= -14;
   }

   private byte shell(int x, int y, int z) {
      int ax = Math.abs(x);
      boolean floor = in(x, y + 1, z) && this.air[key(x, y + 1, z)];
      if (y < -1 || Math.hypot(x, z - TZ) < 14 && y < 0) {
         return floor && y < -11 ? CRYPT : MUD;
      }
      if (z >= 56 && ax <= 9) {
         return floor && y < 0 ? PORCH : PORCHWALL;
      }
      if (floor && (y == -1 || z <= -27 && y < 4)) {
         return z <= -34 ? CHANCEL : ax <= 2 && z > -27 ? RUNNER : BOARDS;
      }
      if (z >= 40) {
         return y == 12 ? ROOF : y < 2 ? FOOT : STAVE;
      }
      if (z >= -12 && ax <= 34 && y <= roof(x) + 3) {
         return y >= roof(x) - 1 && y > 18 ? ROOF : y < 2 ? FOOT : STAVE;
      }
      return CAVE;
   }

   private static Floor09Tree made;

   /** The one place both the blocks and the carved things are made from. */
   static synchronized Floor09Tree get() {
      if (made == null) {
         made = make();
      }
      return made;
   }

   /** Where light was laid: x, y, z, level. */
   final List<int[]> lamps = new ArrayList<>();

   static Floor09Tree make() {
      Floor09Tree t = new Floor09Tree();
      t.chapel();
      t.tree();
      t.fittings();
      t.lights();
      return t;
   }

   private void chapel() {
      for (int x = -X; x <= X; x++) {
         for (int y = LOW; y <= HIGH; y++) {
            for (int z = -Z; z <= Z; z++) {
               this.air[key(x, y, z)] = this.room(x, y, z);
            }
         }
      }
      int[][] near = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
      for (int x = -X; x <= X; x++) {
         for (int y = LOW; y <= HIGH; y++) {
            for (int z = -Z; z <= Z; z++) {
               if (this.air[key(x, y, z)]) {
                  continue;
               }
               for (int[] n : near) {
                  if (in(x + n[0], y + n[1], z + n[2]) && this.air[key(x + n[0], y + n[1], z + n[2])]) {
                     this.set(x, y, z, this.shell(x, y, z));
                     break;
                  }
               }
            }
         }
      }
      // where the floor is torn, roots have closed it again
      for (int z = -22; z <= 26; z++) {
         for (int x = -1; x <= 1; x++) {
            if (tear(z)) {
               this.set(x, -1, z, LATTICE);
            }
         }
      }
      // steps
      for (int z = -33; z <= -27; z++) {
         for (int x = -X; x <= X; x++) {
            double s = step(x, z);
            if (s >= 0) {
               int y = (int)Math.floor(s + 1e-6);
               if (s - y > 0.25) {
                  this.set(x, y, z, SLAB);
               }
            }
         }
      }
      for (int z = -45; z <= -42; z++) {
         for (int x = -13; x <= 13; x++) {
            double s = Math.clamp((z + 45) * 0.5, 0.0, 2.0);
            if (s - Math.floor(s) > 0.25) {
               this.put(x, -14 + (int)Math.floor(s), z, SLAB);
            }
         }
      }
      for (int z = 24; z <= 35; z++) {
         for (int x = -27; x <= -24; x++) {
            this.set(x, z - 36, z, SOUTH);
         }
      }
      for (int x = 14; x <= 31; x++) {
         for (int z = -56; z <= -53; z++) {
            this.set(x, x - 28, z, EAST);
         }
      }
      // rails round the stairs
      for (int z = 29; z <= 35; z++) {
         this.put(-23, 0, z, FENCE);
         this.put(-28, 0, z, FENCE);
      }
      for (int x = -28; x <= -23; x++) {
         this.put(x, 0, 29, FENCE);
      }
      for (int x = 25; x <= 31; x++) {
         this.put(x, 4, -57, FENCE);
         this.put(x, 4, -52, FENCE);
      }
      for (int z = -57; z <= -52; z++) {
         this.put(25, 4, z, FENCE);
      }
      this.frame();
   }

   /** Posts, ties and rafters, straight in the south, pushed out of true toward the tree; and the torn end of the roof. */
   private void frame() {
      int[] rows = {36, 24, 12, 0, -11};
      for (int i = 0; i < 5; i++) {
         for (int side = -1; side <= 1; side += 2) {
            double lean = 0.028 * i;
            for (int y = 0; y < 34; y++) {
               int x = (int)Math.round(side * (18 + lean * y));
               boolean wide = y < 2 || y == 15 || y == 16;
               for (int dx = 0; dx <= 1; dx++) {
                  for (int dz = 0; dz <= 1; dz++) {
                     this.put(x + side * dx, y, rows[i] + dz, y == 15 ? COPPER : POST);
                  }
               }
               if (wide && y != 15) {
                  this.put(x - side, y, rows[i], RIB);
                  this.put(x + side * 2, y, rows[i] + 1, RIB);
                  this.put(x, y, rows[i] - 1, RIB);
                  this.put(x + side, y, rows[i] + 2, RIB);
               }
            }
            // a brace from the post to the tie, and one out to the wall
            for (int k = 0; k < 5; k++) {
               this.put(side * (17 - k), 19 + k, rows[i], RIB);
               this.put(side * (17 - k), 18 + k, rows[i], RIB);
               this.put(side * (20 + k), 17 + k, rows[i], RIB);
               this.put(side * (20 + k), 16 + k, rows[i], RIB);
            }
         }
         for (int x = -17; x <= 17; x++) {
            if (i < 3 || Math.abs(x) > 12 - i + (int)(3 * Sculpt.hash(x, i, 2))) {
               this.put(x, 24, rows[i], TIE);
            }
         }
      }
      for (int z = 39; z >= -4; z--) {
         for (int x = -32; x <= 32; x++) {
            int y = (int)Math.ceil(roof(x)) - 1;
            if (Math.floorMod(z, 6) == 0) {
               this.put(x, y, z, RIB);
               this.put(x, y - 1, z, RIB);
            } else if (Math.floorMod(x, 9) == 0) {
               this.put(x, y, z, PURLIN);
            }
         }
      }
      // every third stave stands proud of the wall
      for (int z = -12; z <= 39; z++) {
         for (int side = -1; side <= 1; side += 2) {
            if (Math.floorMod(z, 3) == 0) {
               for (int y = 0; y < 21; y++) {
                  this.put(side * 32, y, z, Math.floorMod(z, 6) == 0 ? POST : STAVE);
               }
            }
            this.put(side * 32, 9, z, PURLIN);
         }
      }
      for (int x = -32; x <= 32; x++) {
         if (Math.floorMod(x, 4) == 0 && Math.abs(x) > 8) {
            for (int y = Math.abs(x) >= 20 && Math.abs(x) <= 24 ? 5 : 0; y < roof(x); y++) {
               this.put(x, y, 39, POST);
            }
         }
         this.put(x, 13, 39, TIE);
      }
      // beams of the low coat room
      for (int z = 43; z <= 55; z += 4) {
         for (int x = -24; x <= 24; x++) {
            this.put(x, 11, z, TIE);
         }
         for (int side = -1; side <= 1; side += 2) {
            for (int y = 0; y < 11; y++) {
               this.put(side * 24, y, z, POST);
            }
            this.put(side * 23, 10, z, RIB);
            this.put(side * 22, 10, z, RIB);
         }
      }
      // ribs under the vault
      for (int z = 22; z >= -38; z -= 6) {
         for (int x = -9; x <= 9; x++) {
            int top = (int)Math.floor(-4 - x * x / 27.0);
            this.put(x, top, z, RIB);
            if (Math.abs(x) >= 8) {
               for (int y = -12; y < top; y++) {
                  this.put(x, y, z, Math.abs(x) == 9 ? RIB : NONE);
               }
            }
         }
      }
      // the roof's torn end: it hangs on in tongues, and lifts
      for (int z = -4; z >= -14; z--) {
         for (int x = -33; x <= 33; x++) {
            double hold = -4 - 9 * Math.pow(Sculpt.hash(Math.floorDiv(x, 3), 7, 3), 1.6);
            if (z > hold) {
               int lift = (int)Math.round(Math.pow((-4 - z) / 9.0, 2) * 4), y = (int)Math.ceil(roof(x)) + lift;
               this.put(x, y, z, Math.floorMod(x, 9) == 0 ? PURLIN : ROOF);
               this.put(x, y + 1, z, ROOF);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the tree

   private void tree() {
      int n = this.at.length;
      float[] best = new float[n], second = new float[n];
      java.util.Arrays.fill(best, 9);
      java.util.Arrays.fill(second, 9);
      byte[] owner = new byte[n];
      List<Strand> all = new ArrayList<>();
      all.addAll(TRUNK);
      all.addAll(BOUGHS);
      all.addAll(ROOTS);
      all.addAll(ARCH);
      all.addAll(BELOW);
      for (int s = 0; s < all.size(); s++) {
         for (double[] c : all.get(s).at) {
            double r = c[3];
            if (r < 0.8) {
               continue;
            }
            int reach = (int)Math.ceil(r + 1);
            int cx = (int)Math.round(c[0]), cy = (int)Math.floor(c[1]), cz = (int)Math.round(c[2]);
            for (int x = cx - reach; x <= cx + reach; x++) {
               for (int y = cy - reach; y <= cy + reach; y++) {
                  for (int z = cz - reach; z <= cz + reach; z++) {
                     if (!in(x, y, z)) {
                        continue;
                     }
                     double d = Math.sqrt((x - c[0]) * (x - c[0]) + (y + .5 - c[1]) * (y + .5 - c[1]) + (z - c[2]) * (z - c[2])) / r;
                     int k = key(x, y, z);
                     if (d < best[k]) {
                        if (owner[k] != s + 1) {
                           second[k] = best[k];
                        }
                        best[k] = (float)d;
                        owner[k] = (byte)(s + 1);
                     } else if (owner[k] != s + 1 && d < second[k]) {
                        second[k] = (float)d;
                     }
                  }
               }
            }
         }
      }
      boolean[] wood = new boolean[n];
      for (int i = 0; i < n; i++) {
         wood[i] = best[i] <= 1;
      }
      // the hollow with the altar: an arch cut into the south face, lined with dark wood
      boolean[] niche = new boolean[n];
      for (int x = -6; x <= 6; x++) {
         for (int y = 3; y <= 18; y++) {
            for (int z = -50; z <= -36; z++) {
               double w = 5.2 * Math.sqrt(Math.max(0, 1 - Math.pow((y - 4) / 12.5, 2))) * (1 - 0.05 * Math.max(0, -44 - z));
               niche[key(x, y, z)] = y >= 4 && y < 17 && z >= -49 && Math.abs(x) < w;
            }
         }
      }
      boolean[] once = inner(wood), twice = inner(once);
      for (int x = -X; x <= X; x++) {
         for (int y = LOW; y <= HIGH; y++) {
            for (int z = -Z; z <= Z; z++) {
               int k = key(x, y, z);
               if (niche[k]) {
                  if (wood[k]) {
                     this.at[k] = NONE;
                  }
                  this.air[k] = true;
                  continue;
               }
               boolean lined = false;
               if (wood[k] && twice[k]) {
                  for (int[] d : new int[][] {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, 0, 1}, {0, 0, -1}}) {
                     lined |= in(x + d[0], y + d[1], z + d[2]) && niche[key(x + d[0], y + d[1], z + d[2])];
                  }
               }
               if (lined) {
                  this.at[k] = FOLD;
               } else if (wood[k] && !twice[k] && !this.kept(x, y, z)) {
                  // seen only from a room; what lies in the rock is left out
                  if (!this.touches(x, y, z)) {
                     continue;
                  }
                  double grain = Sculpt.hash(owner[k], Math.floorDiv(y * 2 + z + x, 7), 31);
                  this.at[k] = second[k] < 1.18 || grain > .94 ? FOLD : grain < .09 && best[k] > .8 ? STRIPPED : BARK;
               } else if (wood[k] && twice[k] && this.at[k] != NONE && this.air[k]) {
                  this.at[k] = NONE;
               }
            }
         }
      }
      // the trunk is hollow and the hollow's back must be shut
      for (int x = -7; x <= 7; x++) {
         for (int y = 3; y <= 18; y++) {
            for (int z = -51; z <= -42; z++) {
               int k = key(x, y, z);
               if (!niche[k] && this.at[k] == NONE && Math.hypot(x, z - TZ) < ring(y) + 1) {
                  for (int[] d : new int[][] {{1, 0, 0}, {-1, 0, 0}, {0, -1, 0}, {0, 0, 1}}) {
                     if (niche[key(x + d[0], y + d[1], z + d[2])]) {
                        this.at[k] = FOLD;
                     }
                  }
               }
            }
         }
      }
      for (int x = -5; x <= 5; x++) {
         for (int z = -49; z <= -40; z++) {
            if (this.at[key(x, 3, z)] != NONE || niche[key(x, 4, z)]) {
               boolean by = Math.abs(x) <= 4 && z <= -42;
               this.at[key(x, 3, z)] = by ? BOARDS : CHANCEL;
            }
         }
      }
   }

   /** Ways that no root may close. */
   private boolean kept(int x, int y, int z) {
      if (Math.abs(x) <= 2 && y >= 0 && y < 8 && z > -34) {
         return true;
      }
      if (x >= -28 && x <= -23 && z >= 20 && z <= 40 || x >= 25 && x <= 34 && z >= -57 && z <= -52 && y > -14 || x >= 12 && x <= 31 && z >= -56 && z <= -53 && y < 5) {
         return true;
      }
      if (step(x, z) >= 0 && y >= 0 && y < 7 && Math.abs(x) < 12) {
         return true;
      }
      return tear(z) && Math.abs(x) <= 1 && y >= -4 && y < 0;
   }

   private boolean touches(int x, int y, int z) {
      for (int dx = -1; dx <= 1; dx++) {
         for (int dy = -1; dy <= 1; dy++) {
            for (int dz = -1; dz <= 1; dz++) {
               if (in(x + dx, y + dy, z + dz) && this.air[key(x + dx, y + dy, z + dz)]) {
                  return true;
               }
            }
         }
      }
      return false;
   }

   private static boolean[] inner(boolean[] of) {
      boolean[] in = new boolean[of.length];
      for (int x = -X + 1; x < X; x++) {
         for (int y = LOW + 1; y < HIGH; y++) {
            for (int z = -Z + 1; z < Z; z++) {
               in[key(x, y, z)] = of[key(x, y, z)] && of[key(x + 1, y, z)] && of[key(x - 1, y, z)] && of[key(x, y + 1, z)] && of[key(x, y - 1, z)] && of[key(x, y, z + 1)] && of[key(x, y, z - 1)];
            }
         }
      }
      return in;
   }

   // ---------------------------------------------------------------- what else stands there

   static final int[] PEWS = {32, 26, 20, 14, 0, -6};
   /** The wells of green: x, y, z. The first two are the nave's, the others the chancel's. */
   static final double[][] BURLS = {{-24, 0, 4}, {24, 0, 4}, {-24, 4, -46}, {24, 4, -46}};
   static final double[] KNOT = {0, -12, -37};
   /** Where the crown drips. */
   static final double[][] DRIPS = {{-34, 0, -20}, {-9, 0, -23}, {9, 0, -15}, {34, 0, -20}, {-24, 0, -27}, {23, 0, -26}, {-32, 4, -51}, {18, 4, -37}, {-18, 4, -37}, {20, 4, -61}};

   private void clearing(double cx, double y0, double cz, double r) {
      for (int x = (int)(cx - r); x <= cx + r; x++) {
         for (int z = (int)(cz - r); z <= cz + r; z++) {
            if (Math.hypot(x - cx, z - cz) <= r) {
               for (int y = 0; y < 4; y++) {
                  if (this.get(x, (int)y0 + y, z) >= BARK && this.get(x, (int)y0 + y, z) <= STRIPPED) {
                     this.set(x, (int)y0 + y, z, NONE);
                  }
               }
            }
         }
      }
   }

   private void fittings() {
      for (int z : PEWS) {
         for (int side = -1; side <= 1; side += 2) {
            for (int i = 4; i <= 11; i++) {
               this.put(side * i, 0, z - (i > 9 ? 1 : 0), WALL);
            }
         }
      }
      for (double[] b : BURLS) {
         this.clearing(b[0], b[1], b[2], 5);
         this.put((int)b[0], (int)b[1], (int)b[2], WALL);
         this.put((int)b[0], (int)b[1] + 1, (int)b[2], WALL);
      }
      for (double[] b : DRIPS) {
         this.clearing(b[0], b[1], b[2], 2);
      }
      // the altar's table
      for (int x = -2; x <= 2; x++) {
         this.put(x, 4, -45, WALL);
         this.put(x, 4, -46, WALL);
      }
      // small roots hanging in the crossing's walls and under the chapel
      for (int x = -X; x <= X; x++) {
         for (int z = -Z; z <= 30; z++) {
            for (int y = -6; y <= 40; y++) {
               if (this.open(x, y, z) && this.get(x, y + 1, z) >= CAVE && this.get(x, y + 1, z) <= FOLD && Sculpt.hash(x, y, z) < (y < 0 ? .1 : .05)) {
                  this.set(x, y, z, HANGING);
               }
            }
         }
      }
      // the Graft's place on the sewn side
      this.clearing(5, 4, -70, 3);
   }

   private void lamp(double x, double y, double z, int level) {
      int a = (int)Math.round(x), b = (int)Math.round(y), c = (int)Math.round(z);
      if (this.open(a, b, c)) {
         this.set(a, b, c, LIGHT + level);
         this.lamps.add(new int[] {a, b, c, level});
      }
   }

   private void lights() {
      for (double x : new double[] {-10, 10}) {
         for (int z : new int[] {36, 24, 12, 0}) {
            this.lamp(x, 14, z, 14);
         }
      }
      for (double[] b : BURLS) {
         this.lamp(b[0], b[1] + 3, b[2], 12);
      }
      this.lamp(KNOT[0], -9, KNOT[2], 12);
      this.lamp(-4, 7, -41, 14);
      this.lamp(4, 7, -41, 14);
      this.lamp(0, 9, -45, 13);
      for (int z = 24; z >= -40; z -= 8) {
         this.lamp(-5, -7, z, 9);
         this.lamp(5, -7, z, 9);
         this.lamp(0, -5, z, 8);
      }
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8;
         this.lamp(Math.cos(a) * 8, -11, TZ + Math.sin(a) * 8, 9);
         this.lamp(Math.cos(a + .2) * 12.6, 13, TZ + Math.sin(a + .2) * 12.6, 10);
         this.lamp(Math.cos(a) * 11, 22, TZ + Math.sin(a) * 11, 9);
      }
      for (int x = -40; x <= 40; x += 8) {
         for (int z = -70; z <= 52; z += 7) {
            this.lamp(x, z <= -34 ? 8 : 4, z, 10);
         }
      }
      for (int x = -30; x <= 30; x += 15) {
         for (int z = -66; z <= -10; z += 14) {
            this.lamp(x, 36, z, 9);
            this.lamp(x, 47, z, 8);
         }
         for (int z = 2; z <= 38; z += 12) {
            this.lamp(x * .8, 19, z, 9);
         }
      }
      for (int z = 2; z <= 38; z += 12) {
         this.lamp(0, 30, z, 8);
      }
      this.lamp(0, 6, 60, 12);
      this.lamp(-6, 5, 69, 11);
      this.lamp(6, 5, 69, 11);
      for (int x : new int[] {-16, 16}) {
         this.lamp(x, 7, 48, 13);
      }
      for (int z = 26; z <= 34; z += 4) {
         this.lamp(-25, z - 33, z, 10);
      }
      this.lamp(-18, -9, 22, 10);
      for (int x = 15; x <= 30; x += 5) {
         this.lamp(x, x - 25, -54, 10);
      }
   }

   int count() {
      int n = 0;
      for (byte b : this.at) {
         n += b == NONE ? 0 : 1;
      }
      return n;
   }
}
