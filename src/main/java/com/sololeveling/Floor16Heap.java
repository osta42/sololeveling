package com.sololeveling;

import com.sololeveling.Sculpt.Mat;
import java.util.ArrayList;
import java.util.List;

/**
 * The heaps of refused crowns of floor 16: slumped mounds, thousands deep. One smooth surface says how high they lie; a dark
 * core of blocks stays hidden under it, and on it lie the crowns, dear ones by the walkways, cheap ones further up. Plain
 * numbers only, for both sides.
 */
public final class Floor16Heap {
   /** x, z, radius, height. */
   static final double[][] HEAPS = {{44, -31, 17, 17}, {-52, 8, 9, 9}, {48, 40, 12, 11}};
   /** What each is made of: mounds run into one another. Aside, aside, how wide, how high, as shares of the whole. */
   private static final double[][][] MOUNDS = {{{.04, .02, .92, 1}, {-.42, .3, .46, .46}, {-.38, -.42, .4, .3}, {.3, .5, .4, .42}}, {{.08, -.1, .86, 1}, {-.2, .48, .46, .52}, {.5, .2, .42, .4}},
      {{.1, .08, .84, 1}, {-.46, -.1, .48, .56}, {.05, -.52, .44, .38}}};
   private static final double[] UP = {0, 1, 0};
   private static final Mat COPPER = Sculpt.mat(Sculpt.METAL, 0, .6, 0xa4603c, 0x935433, 0xb87048), VIOLET = Sculpt.mat(Sculpt.METAL, 0, .6, 0x6c4a86, 0x5e4076, 0x80599c), DULL = Sculpt.mat(Sculpt.METAL, 0, .4, 0xa98434, 0x97752c, 0xb8923e),
      BED = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x3b2a14, 0x35250f, 0x443117), BEDV = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x32231a, 0x2c1f18, 0x3d2c17),
      BEDUP = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x6b5022, 0x5a421b, 0x7c5e2b, 0x4a3616);
   private static final Mat[] METALS = {Sculpt.GOLD, DULL, Floor16Shapes.HOOPG, Sculpt.BRASS, Sculpt.OLDBRASS, COPPER, VIOLET};
   private static final double[] SHARE = {.27, .49, .69, .81, .89, .96, 1};
   private static final int FAR = 0, BAND = 6, HALF = 7, FLAT = 8, RIM = 9, BROKEN = 10, SCRAP = 11, SPIKE = 12, FORMS = 13;

   private Floor16Heap() {
   }

   private static double hash(int x, int y, int z) {
      return Sculpt.hash(x, y, z);
   }

   /** Soft lumps, from -1 to 1, some blocks across. */
   private static double lumps(double x, double z, double wide, int seed) {
      double u = x / wide, w = z / wide;
      int a = (int)Math.floor(u), b = (int)Math.floor(w);
      double p = u - a, q = w - b;
      p = p * p * (3 - 2 * p);
      q = q * q * (3 - 2 * q);
      double n = (hash(a, seed, b) * (1 - p) + hash(a + 1, seed, b) * p) * (1 - q) + (hash(a, seed, b + 1) * (1 - p) + hash(a + 1, seed, b + 1) * p) * q;
      return n * 2 - 1;
   }

   /** How high heap {@code n} lies over a place, in blocks; 0 beside it. */
   public static double mound(int n, double x, double z) {
      double[] h = HEAPS[n];
      double sum = 0, px = (x - h[0]) / h[2], pz = (z - h[1]) / h[2];
      for (double[] m : MOUNDS[n]) {
         double d = Math.hypot(px - m[0], pz - m[1]) / m[2];
         if (d < 1) {
            // steep above, running out below, no point on top
            double f = Math.pow(1 - Math.sqrt(d * d + .012), 1.28) * m[3];
            sum += f > 0 ? f * f * f : 0;
         }
      }
      double y = Math.cbrt(sum) * h[3];
      return Math.max(0, y + Math.min(1, y / 3) * (lumps(x, z, 3.7, 20 + n) * .6 + lumps(x, z, 1.7, 30 + n) * .22));
   }

   /** The heap whose ground this is, as wide as its unseen fence; -1 for none. */
   static int foot(int x, int z) {
      for (int n = 0; n < HEAPS.length; n++) {
         double[] h = HEAPS[n];
         if (Math.hypot(x - h[0], z - h[1]) <= h[2] + hash((int)Math.round(Math.atan2(z - h[1], x - h[0]) * 4), 3, 9) * 1.6 - 1.2) {
            return n;
         }
      }
      return -1;
   }

   /** How many blocks of dark core stand here: well under the surface at every corner. */
   static int core(int n, int x, int z) {
      double low = 1e9;
      for (int i = -1; i <= 1; i++) {
         for (int j = -1; j <= 1; j++) {
            low = Math.min(low, mound(n, x + i * .62, z + j * .62));
         }
      }
      return Math.max(0, (int)Math.floor(low - .62));
   }

   private static double[] normal(int n, double x, double z) {
      double e = 1;
      return Sculpt.norm(Sculpt.v((mound(n, x - e, z) - mound(n, x + e, z)) / (2 * e), 1, (mound(n, x, z - e) - mound(n, x, z + e)) / (2 * e)));
   }

   // ---------------------------------------------------------------- the forms

   /** A side of the band, {@code a} and {@code b} degrees round it; squeezed across by {@code thin}. */
   private static void side(SculptProps s, double a, double b, double thin, double low, Mat m) {
      s.bar(at(a, 1, thin, low), at(b, 1, thin, low), UP, 3.5, 1.5, m);
   }

   private static double[] at(double degrees, double out, double thin, double up) {
      double a = Math.toRadians(degrees), r = Floor16Crown.RADIUS;
      return Sculpt.v(Math.sin(a) * r * out * (thin < 1 ? 1.2 : 1), up, Math.cos(a) * r * out * thin);
   }

   private static void point(SculptProps s, double a, double thin, double high, double bent, Mat m) {
      double q = Math.toRadians(a);
      s.bar(at(a, 1, thin, 2.4), at(a + bent * 14, 1.1 + .2 * Math.abs(bent), thin, high), Sculpt.v(Math.cos(q), 0, -Math.sin(q)), 2.3, 1, m);
   }

   private static SculptProps form(int form, Mat m) {
      SculptProps s = new SculptProps();
      switch (form) {
         case BAND -> {
            for (int i = 0; i < 6; i++) {
               side(s, i * 60 - 2, i * 60 + 62, 1, 1.7 + (i & 1) * .05, m);
            }
            for (int i = 0; i < 3; i++) {
               point(s, i * 120 + 30, 1, i < 2 ? 10.4 : 7.6, 0, m);
            }
         }
         case HALF -> {
            for (int i = 0; i < 3; i++) {
               side(s, i * 60 - 92, i * 60 - 28, 1, 1.7 + (i & 1) * .05, m);
            }
            for (int i = 0; i < 2; i++) {
               point(s, i * 60 - 30, 1, i == 1 ? 7.6 : 10.2, 0, m);
            }
         }
         case FLAT -> {
            // somebody's weight has been on it
            for (int i = 0; i < 6; i++) {
               side(s, i * 60 + 28, i * 60 + 92, .55, 1.7 + (i & 1) * .05, m);
            }
            for (int i = 0; i < 3; i++) {
               point(s, i * 120 + 10, .55, 9 - i, i - 1, m);
            }
         }
         case RIM -> {
            for (int i = 0; i < 3; i++) {
               side(s, i * 45 - 69, i * 45 - 21, 1, 1.7 + (i & 1) * .05, m);
            }
         }
         case BROKEN -> {
            for (int i = 0; i < 3; i++) {
               side(s, i * 60 - 92, i * 60 - 30, i == 2 ? 1.3 : 1, 1.7 + i * .3, m);
            }
            point(s, -60, 1, 10, -1, m);
            point(s, 0, 1, 7.4, 1, m);
         }
         case SCRAP -> s.bar(Sculpt.v(-4.6, .6, 0), Sculpt.v(4.6, 1.2, .8), UP, 3.4, 1.4, m);
         case SPIKE -> s.bar(Sculpt.v(0, -2, 0), Sculpt.v(.8, 7, 1.4), Sculpt.v(1, 0, 0), 2.3, 1.1, m);
         default -> Floor16Crown.drawFar(s, Sculpt.v(0, 0, 0), Floor16Crown.RADIUS, 1 + form, m);
      }
      return s;
   }

   // ---------------------------------------------------------------- drawing

   /** Draws all three, in the units of the hall, each part in a bone of its own; gives those bones and where the air is that lights them. */
   static List<Object[]> draw(SculptProps s) {
      SculptProps[][] forms = new SculptProps[FORMS][METALS.length];
      for (int f = 0; f < FORMS; f++) {
         for (int m = 0; m < METALS.length; m++) {
            forms[f][m] = form(f, METALS[m]);
         }
      }
      List<Object[]> lit = new ArrayList<>();
      for (int n = 0; n < HEAPS.length; n++) {
         one(s, n, forms, lit);
      }
      return lit;
   }

   private static void one(SculptProps s, int n, SculptProps[][] forms, List<Object[]> lit) {
      double[] h = HEAPS[n];
      double away = Math.hypot(h[0], h[1]);
      int parts = n == 0 ? 12 : 7, reach = (int)h[2] + 1;
      // the bed the crowns lie in: dark, leaning with the slope
      for (int i = -reach; i <= reach; i++) {
         for (int j = -reach; j <= reach; j++) {
            double x = h[0] + i * 1.7 + (j & 1) * .85, z = h[1] + j * 1.6, y = mound(n, x, z);
            if (y < .3 || !Floor16Room.inside((int)Math.round(x), (int)Math.round(z), 2)) {
               continue;
            }
            bone(s, n, parts, x, z, y);
            double[] up = normal(n, x, z), ax = Sculpt.norm(up[1] > .999 ? Sculpt.v(1, 0, 0) : Sculpt.cross(up, UP)), az = Sculpt.cross(ax, up);
            double deep = y > h[3] * .78 ? .6 : Math.min(.36, y * .4 + .1);
            s.raw(Sculpt.v(x - up[0] * deep, y - up[1] * deep, z - up[2] * deep), ax, up, az, y > h[3] * .78 || y < .8 ? .85 : 1.2, .13, Math.min(y > h[3] * .78 || y < .8 ? 1 : 1.9, 1.2 / up[1]), hash(i, n + 9, j) * 2.4 + 2 < y || y > .8 && ((x - h[0]) * h[0] + (z - h[1]) * h[1]) / away / h[2] > .3 ? BEDUP : hash(i, n + 8, j) < .6 ? BED : BEDV);
         }
      }
      // the crowns, evenly spread in a spiral, denser where they are seen
      int many = new int[] {1840, 740, 830}[n], dear = new int[] {9, 4, 5}[n];
      for (int i = 0; i < many; i++) {
         double d = Math.sqrt((i + .5) / many) * (h[2] + .1), a = i * 2.399963, x = h[0] + Math.cos(a) * d + (hash(i, n, 50) - .5) * .5, z = h[1] + Math.sin(a) * d + (hash(i, n, 51) - .5) * .5;
         if (foot((int)Math.round(x), (int)Math.round(z)) != n || !Floor16Room.inside((int)Math.round(x), (int)Math.round(z), 3)) {
            continue;
         }
         double y = mound(n, x, z), back = (Math.cos(a) * h[0] + Math.sin(a) * h[1]) / away * d / h[2], pick = hash(i, n, 52);
         // nobody comes behind it, and what lies high is seen from far off
         if (hash(i, n, 60) > seen(back, y, .3) * .55 / normal(n, x, z)[1]) {
            continue;
         }
         if (y < .12 && pick > .3) {
            continue;
         }
         int form = y < 2.4 ? pick < .1 ? FAR + (int)(hash(i, n, 54) * 6) : pick < .28 ? BAND : pick < .38 ? FLAT : pick < .58 ? BROKEN : pick < .78 ? HALF : RIM
            : pick < .02 ? FAR + (int)(hash(i, n, 54) * 6) : pick < .08 ? BAND : pick < .2 ? HALF : pick < .24 ? FLAT : pick < .9 ? RIM : BROKEN;
         int metal = metal(hash(i, n, 55));
         put(s, n, parts, forms[form][metal], i, x, y, z, y < .12 ? .12 : form == RIM || form == HALF ? .9 : .6, y < .12 ? .02 : -.2 + .22 * hash(i, n, 56));
      }
      // scraps and single points in the gaps
      int scraps = many * 5 / 3;
      for (int i = 0; i < scraps; i++) {
         double d = Math.sqrt((i + .5) / scraps) * h[2] * .97, a = i * 2.399963 + 1.1, x = h[0] + Math.cos(a) * d, z = h[1] + Math.sin(a) * d, y = mound(n, x, z);
         double back = (Math.cos(a) * h[0] + Math.sin(a) * h[1]) / away * d / h[2];
         if (y < .2 || hash(i, n, 63) > seen(back, y, .85) * .6 / normal(n, x, z)[1] || foot((int)Math.round(x), (int)Math.round(z)) != n || !Floor16Room.inside((int)Math.round(x), (int)Math.round(z), 3)) {
            continue;
         }
         put(s, n, parts, forms[hash(i, n, 61) < .7 ? SCRAP : SPIKE][metal(hash(i, n, 62))], i + 5000, x, y, z, .9, -.12);
      }
      // whole ones, as the king's own was made, on the side people pass
      for (int i = 0; i < dear; i++) {
         double a = Math.atan2(-h[1], -h[0]) + (i - (dear - 1) / 2.0) * 2.5 / dear, d = h[2] * 1.02;
         double want = .25 + 1.5 * hash(i, n, 71);
         while (d > 1 && mound(n, h[0] + Math.cos(a) * d, h[1] + Math.sin(a) * d) < want) {
            d -= .1;
         }
         double x = h[0] + Math.cos(a) * d, z = h[1] + Math.sin(a) * d;
         SculptProps whole = new SculptProps();
         Floor16Crown.draw(whole, Sculpt.v(0, 0, 0), Floor16Crown.RADIUS, 1 + i % Floor16Crown.KINDS, true, i % 5 == 3 ? Floor16Shapes.HOOPG : Sculpt.GOLD, Sculpt.OLDBRASS);
         put(s, n, parts, whole, i + 9000, x, mound(n, x, z), z, .55, .06);
      }
      for (int part = 0; part < parts * 2; part++) {
         String name = "heap" + n + "p" + part;
         if (s.index(name) >= 0) {
            double a = (part % parts + .5) / parts * Math.PI * 2, d = h[2] * (part < parts ? .8 : .36), x = h[0] + Math.cos(a) * d, z = h[1] + Math.sin(a) * d;
            lit.add(new Object[] {name, Sculpt.v(x, mound(n, x, z) + 2.5, z)});
         }
      }
      s.bone("root", "", null);
   }

   /** How much of what lies here anybody sees: least behind, most by the walkways. */
   private static double seen(double back, double y, double least) {
      return (back > .25 ? .13 : 1) * (y < 3 ? 1 : Math.max(least, 1 - (y - 3) * .1));
   }

   private static int metal(double at) {
      int m = 0;
      while (m < SHARE.length - 1 && at > SHARE[m]) {
         m++;
      }
      return m;
   }

   private static void bone(SculptProps s, int n, int parts, double x, double z, double y) {
      double[] h = HEAPS[n];
      double a = Math.atan2(z - h[1], x - h[0]) / (Math.PI * 2);
      int part = Math.min(parts - 1, (int)((a - Math.floor(a)) * parts));
      s.bone("heap" + n + "p" + (part + (Math.hypot(x - h[0], z - h[1]) < h[2] * .58 ? parts : 0)), "root", Sculpt.v(h[0], 0, h[1]));
   }

   /** Lays one on the slope: leaning off it by up to {@code lean}, its foot {@code over} the surface. */
   private static void put(SculptProps s, int n, int parts, SculptProps what, int i, double x, double y, double z, double lean, double over) {
      bone(s, n, parts, x, z, y);
      double[] up = normal(n, x, z);
      double a = hash(i, n, 57) * Math.PI * 2, q = lean * (.25 + hash(i, n, 58));
      double[] way = Sculpt.v(up[0] + Math.cos(a) * q, up[1], up[2] + Math.sin(a) * q);
      Floor16Crown.stamp(s, what, Sculpt.v(x + up[0] * over, y + up[1] * over, z + up[2] * over), way, hash(i, n, 59) * 6.283, 1);
   }
}
