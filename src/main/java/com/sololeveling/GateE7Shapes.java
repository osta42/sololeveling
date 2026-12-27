package com.sololeveling;

import static com.sololeveling.Sculpt.cross;
import static com.sololeveling.Sculpt.dot;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.sub;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;
import java.util.List;

/**
 * What is carved on the Blank Page: every pen line on it, the country round it (on paper and in colour), its beasts twice over
 * (wet: black and shining; dry: a finished drawing), the lines the Blot draws, and the Blot.
 */
public final class GateE7Shapes {
   /** The hills' paper, and how far they lean back: only what looks upward is lit white. */
   private static final Mat PAGE = mat(Sculpt.CLOTH, .22, 0, 0xffffff, 0xfdfbf6);
   private static final double LEANS = .85;
   static final Mat FILL = mat(Sculpt.CLOTH, .22, 0, 0xf4f0e6, 0xf1ede2, 0xf7f3ea), DRY = mat(Sculpt.CLOTH, 0, 0, 0x26242a, 0x201e24, 0x2c2a30), WET = mat(Sculpt.METAL, 0, 1, 0x0a0a0f, 0x07070b, 0x0f0f15), GLINT = mat(Sculpt.GLOW, 1.0, 0, 0xffffff),
      THIN = mat(Sculpt.CLOTH, .02, 0, 0xa09c9c, 0x989496), STEEL = mat(Sculpt.METAL, .05, 1, 0xc8c8cc, 0xb4b4ba, 0xd8d8dc), CHALK = mat(Sculpt.GLOW, .9, 0, 0xf8f6f0),
      SKY = mat(Sculpt.CLOTH, .3, .4, 0x5ab4f0, 0x6cc0f6, 0x4ca6e2), LAWN = mat(Sculpt.ROCK, .05, 0, 0x79b254, 0x6fa84c, 0x86be5e), HILL1 = mat(Sculpt.ROCK, .08, 0, 0x5f9e58, 0x569350, 0x6aa862), HILL2 = mat(Sculpt.ROCK, .1, 0, 0x5c9a86, 0x549080, 0x68a692), HILL3 = mat(Sculpt.ROCK, .12, 0, 0x7ba6c8, 0x729cc0, 0x86b0d0), SUN = mat(Sculpt.GLOW, 1.2, 0, 0xffee9a, 0xfff4b0);
   /** Rings of hills and pieces in each; birds; clouds; pieces of the Spill; flakes of a line; drips on the Blot. */
   public static final int RINGS = 3, PIECES = 12, BIRDS = 7, CLOUDS = 5, WAVE = 28, FLAKES = 7, DRIPS = 8;
   private static final int EACH = 6;
   static final List<String> NAMES = List.of("hall", "scrawl", "crosshatch", "nib", "blot", "line", "spill", "drop", "child", "stop");

   private GateE7Shapes() {
   }

   static void make(String name, SculptProps s) {
      switch (name) {
         case "hall" -> hall(s);
         case "scrawl" -> scrawl(s);
         case "crosshatch" -> crosshatch(s);
         case "nib" -> nib(s);
         case "blot" -> blot(s);
         case "line" -> line(s);
         case "spill" -> spill(s);
         case "drop" -> drop(s);
         case "child" -> child(s);
         case "stop" -> stop(s);
         default -> {
         }
      }
   }

   // ================================================================ drawing by hand

   private static double[] add(double[] a, double[] b, double k) {
      return v(a[0] + b[0] * k, a[1] + b[1] * k, a[2] + b[2] * k);
   }

   /** One stroke of a pen: it wavers, swells in its middle and goes a little past its end. */
   private static void stroke(SculptProps s, double[] a, double[] b, double w, int seed, Mat m) {
      double[] d = sub(b, a);
      double far = Math.sqrt(dot(d, d));
      if (far < 1e-6) {
         return;
      }
      double[] n = norm(cross(Math.abs(d[1]) > .8 * far ? v(1, 0, 0) : v(0, 1, 0), d)), u = norm(cross(d, n));
      int k = far < w * 14 ? 1 : far < w * 60 ? 2 : 4;
      double over = Math.min(w * 1.8, far * .06), wob = Math.min(w * .8, far * .025);
      double[] p = add(a, d, -over / far * hash(seed, 1, 5));
      for (int i = 1; i <= k; i++) {
         double t = i / (double)k;
         double[] q = i == k ? add(b, d, over / far * hash(seed, 2, 5)) : add(add(add(a, d, t), n, wob * (2 * hash(seed, i, 6) - 1)), u, wob * (2 * hash(seed, i, 7) - 1));
         s.limb(p, q, w * (k == 1 ? 1 : .72 + .5 * Math.sin(Math.PI * (t - .5 / k)) + .2 * hash(seed, i, 8)), m);
         p = q;
      }
   }

   private static void ink(SculptProps s, double x0, double y0, double z0, double x1, double y1, double z1, double w, int seed) {
      stroke(s, v(x0, y0, z0), v(x1, y1, z1), w, seed, DRY);
   }

   /** The twelve edges of a block of paper. */
   private static void edges(SculptProps s, double x0, double y0, double z0, double x1, double y1, double z1, double w, int seed) {
      double[] xs = {x0, x1}, ys = {y0, y1}, zs = {z0, z1};
      for (int i = 0; i < 2; i++) {
         for (int j = 0; j < 2; j++) {
            int q = seed * 13 + i * 2 + j;
            ink(s, x0, ys[i], zs[j], x1, ys[i], zs[j], w, q);
            ink(s, xs[i], y0, zs[j], xs[i], y1, zs[j], w, q + 4);
            ink(s, xs[i], ys[j], z0, xs[i], ys[j], z1, w, q + 8);
         }
      }
   }

   /** A solid of paper with its edges drawn round it. */
   private static void drawn(SculptProps s, double x0, double y0, double z0, double x1, double y1, double z1, double w, int seed) {
      double e = w * .35;
      s.box(x0 + e, y0 + e, z0 + e, x1 - e, y1 - e, z1 - e, FILL);
      edges(s, x0, y0, z0, x1, y1, z1, w, seed);
   }

   /** Shading: strokes side by side from a, each going along d, spread along e. */
   private static void hatch(SculptProps s, double[] a, double[] d, double[] e, int n, double w, int seed) {
      for (int i = 0; i < n; i++) {
         double[] p = add(add(a, e, (i + .5) / n), d, .12 * hash(seed, i, 9));
         stroke(s, p, add(p, d, .7 + .3 * hash(seed, i, 10)), w, seed + i, DRY);
      }
   }

   /** Bricks here and there on a wall that looks south: only some of them, as one draws a wall. */
   private static void bricks(SculptProps s, double x0, double x1, double y0, double y1, double z, int n, double w, int seed) {
      for (int i = 0; i < n; i++) {
         double y = y0 + Math.floor(hash(seed, i, 12) * (y1 - y0) / .5) * .5, x = x0 + hash(seed, i, 11) * (x1 - x0 - 1);
         if (z < GateE7Place.CASTLE + .6 && z > GateE7Place.CASTLE && x > -4.4 && x < 3.5 && y < 10.6) {
            continue;
         }
         ink(s, x, y, z, x + .9, y, z, w, i);
         ink(s, x, y, z, x, y + .5, z, w, i + 3);
         if (i % 2 == 0) {
            ink(s, x, y + .5, z, x + .9, y + .5, z, w, i + 5);
         }
      }
   }

   /** A round that does not quite close. */
   private static void round(SculptProps s, double[] c, double[] across, double[] up, double r, int n, double w, int seed, Mat m) {
      double[] p = null;
      for (int i = 0; i <= n; i++) {
         double a = Math.PI * 2 * i / n + seed, q = r * (.94 + .12 * hash(seed, i, 2)) + (i == n ? r * .1 : 0);
         double[] o = add(add(c, across, Math.cos(a) * q), up, Math.sin(a) * q);
         if (p != null) {
            s.limb(p, o, w * (.8 + .4 * hash(seed, i, 3)), m);
         }
         p = o;
      }
   }

   /** One restless line, looped round and round: the edge of a tree. */
   private static void scribble(SculptProps s, double[] c, double[] across, double[] up, double r, double w, int seed) {
      int n = (int)(r * 5.2);
      double[] p = null;
      for (int i = 0; i <= n; i++) {
         double a = Math.PI * 2 * i / n + seed * .7;
         double[] o = add(add(c, across, Math.cos(a) * r), up, Math.sin(a) * r);
         if (p != null) {
            double b = a - Math.PI / n, q = r * 1.16 + .1 * hash(seed, i, 4);
            double[] mid = add(add(c, across, Math.cos(b) * q), up, Math.sin(b) * q);
            s.limb(p, mid, w * (.8 + .4 * hash(seed, i, 5)), DRY);
            s.limb(mid, o, w, DRY);
         }
         p = o;
      }
   }

   // ================================================================ the page

   private static final double[] X = {1, 0, 0}, Y = {0, 1, 0}, Z = {0, 0, 1};

   private static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      contours(s);
      castle(s);
      bottle(s);
      far(s);
      sky(s);
      for (int a = 0; a < 2; a++) {
         s.bone("a" + a, "root", v(0, 0, 0));
         path(s, a);
         river(s, a);
         tufts(s, a);
         cottage(s, GateE7Place.COTTAGE[a][0], GateE7Place.COTTAGE[a][1], a == 0 ? 1 : -1);
         well(s, GateE7Place.WELL[a][0], GateE7Place.WELL[a][1]);
         bridge(s, GateE7Place.BRIDGE[a][0], GateE7Place.BRIDGE[a][1]);
         for (int[] t : GateE7Place.TREES[a]) {
            tree(s, t[0], t[1]);
         }
         for (int[] r : GateE7Place.ROCKS[a]) {
            rock(s, r[0], r[1]);
         }
         for (int i = 0; i < 4; i++) {
            double[] p = GateE7Place.POOLS[a][i];
            s.bone("pool" + a + "_" + i, "root", v(p[0], ground(p[0], p[1]), p[1]));
            pool(s, p, i + a * 4);
         }
      }
      s.bone("root", "", null);
   }

   private static double ground(double x, double z) {
      return GateE7Place.feet(x, z);
   }

   /** Every edge of the ground has its own line: without them white on white cannot be read. */
   private static void contours(SculptProps s) {
      for (int z = -33; z < 30; z++) {
         int from = -99, high = 0;
         for (int x = -31; x <= 32; x++) {
            int a = GateE7Place.halves(x, z), b = GateE7Place.halves(x, z + 1), top = x > 31 || a == b ? -1 : Math.max(a, b);
            if (from != -99 && (top != high || x - from >= 6)) {
               stroke(s, v(from - .5, high * .5 + .02, z + .5), v(x - .5, high * .5 + .02, z + .5), .075, from * 7 + z, DRY);
               from = -99;
            }
            if (top >= 0 && from == -99) {
               from = x;
               high = top;
               if (hash(x, z, 77) > .35) {
                  // the shade under the edge
                  for (int k = 0; k < 2; k++) {
                     ink(s, x - .3 + k * .4, high * .5 - .04, z + .53, x - .15 + k * .4, high * .5 - .42, z + .53, .035, x + k);
                  }
               }
            }
         }
      }
      for (int x = -31; x < 31; x++) {
         int from = -99, high = 0;
         for (int z = -33; z <= 31; z++) {
            int a = GateE7Place.halves(x, z), b = GateE7Place.halves(x + 1, z), top = z > 30 || a == b ? -1 : Math.max(a, b);
            if (from != -99 && (top != high || z - from >= 6)) {
               stroke(s, v(x + .5, high * .5 + .02, from - .5), v(x + .5, high * .5 + .02, z - .5), .07, from * 5 + x, DRY);
               from = -99;
            }
            if (top >= 0 && from == -99) {
               from = z;
               high = top;
            }
         }
      }
   }

   private static void path(SculptProps s, int a) {
      double[][] way = GateE7Place.way(a);
      double[] l = null, r = null;
      int n = 0;
      for (int i = 0; i + 1 < way.length; i++) {
         double dx = way[i + 1][0] - way[i][0], dz = way[i + 1][1] - way[i][1], far = Math.hypot(dx, dz);
         int parts = (int)Math.ceil(far / 1.6);
         for (int k = 0; k < parts; k++, n++) {
            double t = k / (double)parts, x = way[i][0] + dx * t, z = way[i][1] + dz * t, wide = 1.55 + .15 * Math.sin(n * 1.3);
            double[] p = v(x - wide * -dz / far, 0, z - wide * dx / far), q = v(x + wide * -dz / far, 0, z + wide * dx / far);
            p[1] = ground(p[0], p[2]) + .035;
            q[1] = ground(q[0], q[2]) + .035;
            boolean river = Math.abs(z - GateE7Place.BRIDGE[a][1]) < 4.6;
            if (l != null && !river) {
               // where the ground steps the line steps too
               run(s, l, p, .085, n);
               if (n % 7 != 3) {
                  run(s, r, q, .075, n + 50);
               }
               if (z > 2) {
                  for (int e = 0; e < 2; e++) {
                     double px = x - 1 + 2 * hash(n, e, 3), pz = z + 1.4 * hash(n, e, 4);
                     round(s, v(px, ground(px, pz) + .03, pz), X, v(0, 0, .8), .14 + .14 * hash(n, e, 5), 5, .04, n * 3 + e, DRY);
                  }
               }
            }
            l = river ? null : p;
            r = river ? null : q;
         }
      }
   }

   private static void run(SculptProps s, double[] a, double[] b, double w, int seed) {
      if (Math.abs(a[1] - b[1]) < .01) {
         stroke(s, a, b, w, seed, DRY);
         return;
      }
      double[] m = mix(a, b, .5);
      ink(s, a[0], a[1], a[2], m[0], a[1], m[2], w, seed);
      ink(s, m[0], b[1], m[2], b[0], b[1], b[2], w, seed + 1);
   }

   /** Three rows of waves, and that is a river. */
   private static void river(SculptProps s, int a) {
      for (int k = -1; k <= 1; k++) {
         double[] p = null;
         for (int i = 0; i <= 52; i++) {
            double x = -26 + i, z = GateE7Place.river(x, a) + k * 1.62 + (k == 0 ? .22 * Math.sin(i * 1.6) : .1 * Math.sin(i * 1.1 + k));
            double[] q = v(x, .035, z);
            if (p != null && Math.abs(x) < 26 && ground(x, z) < .1 && (k != 0 || i % 9 < 6)) {
               s.limb(p, q, k == 0 ? .05 : .1, DRY);
            }
            p = q;
         }
      }
      for (int i = 0; i < 34; i++) {
         double x = -24 + 48 * hash(i, 1, 311 + a), z = GateE7Place.river(x, a) + 2.2 * (hash(i, 2, 311) - .5);
         ink(s, x, .035, z, x + .3, .035, z - .12, .045, i);
         ink(s, x + .3, .035, z - .12, x + .7, .035, z + .04, .045, i + 1);
      }
   }

   /** Grass, wherever the page has got that far: the nearer the castle, the thicker. */
   private static void tufts(SculptProps s, int a) {
      for (int i = 0; i < 330; i++) {
         double x = (hash(i, 1, 331 + a) - .5) * 60, z = 26 - 57 * Math.pow(hash(i, 2, 331 + a), .85);
         if (GateE7Place.path(x, z, a) < 2.2 || Math.hypot(x, z - GateE7Place.MIDDLE) < 6 || GateE7Place.pool(x, z, a) > -.6 || Math.abs(z - GateE7Place.river(x, a)) < 2.1 || GateE7Place.tongue(x, z) || Math.abs(x) < 24 && !GateE7Place.free(x, z, a)) {
            continue;
         }
         double y = ground(x, z);
         for (int k = 0; k < 3; k++) {
            ink(s, x + k * .1, y, z, x + (k - 1) * .2 + .1, y + .28 + .22 * hash(i, k, 6), z + .06 * k, .035, i + k);
         }
      }
      // and a few flowers, still without a colour
      for (int i = 0; i < 26; i++) {
         double x = (hash(i, 1, 341 + a) - .5) * 44, z = 24 - 26 * hash(i, 2, 341 + a);
         if (GateE7Place.path(x, z, a) < 2.4 || GateE7Place.pool(x, z, a) > -.6 || Math.abs(z - GateE7Place.river(x, a)) < 2.3 || !GateE7Place.free(x, z, a)) {
            continue;
         }
         double y = ground(x, z);
         ink(s, x, y, z, x + .05, y + .55, z, .04, i);
         for (int k = 0; k < 5; k++) {
            double q = k * 1.2566 + i;
            round(s, v(x + .05 + .15 * Math.cos(q), y + .62 + .15 * Math.sin(q), z), v(.7, 0, .7), Y, .09, 4, .035, i + k, DRY);
         }
      }
   }

   /** The shine on a pool: ink that has not dried since the bottle fell. */
   private static void pool(SculptProps s, double[] p, int seed) {
      double y = ground(p[0], p[1]);
      s.disc(v(p[0], y + .03, p[1]), Y, p[2] * .93, .04, 9, WET);
      for (int i = 0; i < 9; i++) {
         double a = i * .698 + seed, r = p[2] * (.98 + .2 * hash(seed, i, 351));
         s.disc(v(p[0] + Math.cos(a) * r, y + .025, p[1] + Math.sin(a) * r), Y, .22 + .3 * hash(seed, i, 352), .04, 4, WET);
      }
      for (int i = 0; i < 5; i++) {
         double a = 2.2 + i * .24;
         s.limb(v(p[0] + Math.cos(a) * p[2] * .7, y + .065, p[1] - Math.sin(a) * p[2] * .7), v(p[0] + Math.cos(a + .2) * p[2] * .7, y + .065, p[1] - Math.sin(a + .2) * p[2] * .7), .1 + .02 * i, GLINT);
      }
      s.limb(v(p[0] + p[2] * .3, y + .065, p[1] + p[2] * .45), v(p[0] + p[2] * .5, y + .065, p[1] + p[2] * .28), .07, GLINT);
   }

   private static void cottage(SculptProps s, int cx, int cz, int side) {
      double x0 = cx - 4.53, x1 = cx + 3.53, z0 = cz - 3.53, z1 = cz + 3.53, w = .11;
      for (double[] c : new double[][]{{x0, z0}, {x0, z1}, {x1, z0}, {x1, z1}}) {
         ink(s, c[0], 0, c[1], c[0], 4, c[1], .14, (int)(c[0] * 3 + c[1]));
      }
      ink(s, x0, .03, z1, x1, .03, z1, w, 1);
      ink(s, x0, .03, z0, x0, .03, z1, w, 2);
      ink(s, x1, .03, z0, x1, .03, z1, w, 3);
      ink(s, x0, .03, z0, x1, .03, z0, w, 4);
      for (int k = 0; k < 4; k++) {
         for (int e = -1; e <= 1; e += 2) {
            double z = cz + e * (4.53 - k), in = cz + e * (4.03 - k);
            ink(s, cx - 5.55, 4 + k, z, cx + 4.55, 4 + k, z, .1, 10 + k + e);
            for (int q = 0; q < 11; q++) {
               double x = cx - 5.35 + q * .89 + (k % 2) * .4;
               ink(s, x, 4.02 + k, z, x, 4.46 + k, z, .05, q * 7 + k);
               ink(s, x + .45, 4.54 + k, in, x + .45, 4.98 + k, in, .05, q * 5 + k);
            }
            for (int g = -1; g <= 1; g += 2) {
               double x = g < 0 ? cx - 5.54 : cx + 4.54;
               ink(s, x, 4 + k, z, x, 4.5 + k, z, .11, k + g);
               ink(s, x, 4.5 + k, z, x, 4.5 + k, in, .11, k + g + 3);
               ink(s, x, 4.5 + k, in, x, 5 + k, in, .11, k + g + 6);
               ink(s, x, 5 + k, in, x, 5 + k, z - e, .11, k + g + 9);
            }
         }
      }
      ink(s, cx - 5.6, 8.53, cz, cx + 4.6, 8.53, cz, .16, 20);
      edges(s, cx + 1.47, 7.5, cz - 2.53, cx + 2.53, 11, cz - 1.47, .09, 21);
      bricks(s, cx + 1.5, cx + 2.8, 8, 10.6, cz - 1.45, 4, .04, 22);
      // smoke: one curl, up and away
      double[] p = v(cx + 2, 11.1, cz - 2);
      for (int i = 1; i < 22; i++) {
         double a = i * .78, r = .35 + i * .055;
         double[] q = v(cx + 2 + side * i * .2 + r * Math.cos(a) - .35, 11.1 + i * .4 + r * Math.sin(a), cz - 2);
         s.limb(p, q, .1 - .002 * i, DRY);
         p = q;
      }
      // door, windows, shade on the east side and a few bricks
      double f = z1 + .02;
      edges(s, cx + .48, 0, f - .06, cx + 1.52, 2.05, f, .09, 30);
      s.disc(v(cx + 1.3, 1.05, f + .02), Z, .07, .06, 4, DRY);
      window(s, cx - 2.52, cx - .48, 1, 3, f, 31);
      for (int e = -1; e <= 1; e += 2) {
         double x = e < 0 ? x0 - .02 : x1 + .02;
         edges(s, x - .03, 1, cz - 1.52, x + .03, 3, cz + .52, .08, 33 + e);
         ink(s, x, 1, cz - .5, x, 3, cz - .5, .06, 34);
         hatch(s, v(x, .15, cz + 3.3), v(0, 1.1, -.7), v(0, 0, -5.8), 15, .04, 35);
         hatch(s, v(x, 4.1, cz + 2.6), v(0, .7, -.45), v(0, 0, -4.6), 9, .04, 37);
      }
      bricks(s, x0 + .3, cx - 2.6, .2, 3.6, f, 3, .04, 38);
      bricks(s, cx + 1.7, x1, .2, 3.6, f, 4, .04, 39);
      // a fence that somebody took trouble over
      for (int i = 0; i < 6; i++) {
         double x = side > 0 ? cx + 4.6 + i * .95 : cx - 5.5 - i * .95, z = cz + 3.4, h = 1.05 + .1 * Math.sin(i * 2);
         drawn(s, x, 0, z, x + .38, h, z + .13, .055, 40 + i);
         ink(s, x, h, z + .06, x + .19, h + .26, z + .06, .055, i);
         ink(s, x + .38, h, z + .06, x + .19, h + .26, z + .06, .055, i + 1);
      }
      for (double h : new double[]{.36, .78}) {
         ink(s, side > 0 ? cx + 4.3 : cx - 10.6, h, cz + 3.58, side > 0 ? cx + 10 : cx - 4.9, h, cz + 3.58, .07, (int)(h * 9));
      }
   }

   private static void window(SculptProps s, double x0, double x1, double y0, double y1, double z, int seed) {
      edges(s, x0, y0, z - .04, x1, y1, z, .08, seed);
      ink(s, (x0 + x1) / 2, y0, z, (x0 + x1) / 2, y1, z, .055, seed);
      ink(s, x0, (y0 + y1) / 2, z, x1, (y0 + y1) / 2, z, .055, seed + 1);
      ink(s, x0 - .12, y0 - .06, z + .02, x1 + .12, y0 - .06, z + .02, .1, seed + 2);
   }

   private static void well(SculptProps s, int cx, int cz) {
      edges(s, cx - 1.53, 0, cz - 1.53, cx + 1.53, 1, cz + 1.53, .09, 51);
      edges(s, cx - 1.53, 3, cz - 1.53, cx + 1.53, 3.5, cz + 1.53, .08, 52);
      for (int e = -1; e <= 1; e += 2) {
         for (int g = -1; g <= 1; g += 2) {
            ink(s, cx + e * 1.02 + g * .5, 1, cz + .53, cx + e * 1.02 + g * .5, 3, cz + .53, .06, e + g);
         }
         bricks(s, cx - 1.4, cx + 1.4, .1, .9, cz + e * 1.55, 6, .045, 53 + e);
      }
      ink(s, cx - .5, 2.5, cz, cx + .5, 2.5, cz, .12, 54);
      ink(s, cx, 2.5, cz, cx + .03, 1.3, cz, .05, 55);
      hatch(s, v(cx + 1.55, .1, cz + 1.4), v(0, .8, -.4), v(0, 0, -2.4), 7, .04, 56);
   }

   private static void bridge(SculptProps s, int cx, int cz) {
      for (int z = -4; z <= 4; z++) {
         double y = Math.abs(z) > 3 ? .52 : 1.02;
         ink(s, cx - 1.5, y, cz + z + .5, cx + 1.5, y, cz + z + .5, .05, z + 60);
      }
      for (int e = -1; e <= 1; e += 2) {
         double x = cx + e * 1.54;
         ink(s, x, 1.02, cz - 3.5, x, 1.02, cz + 3.5, .09, e + 70);
         ink(s, x, .5, cz - 3.5, x, .5, cz + 3.5, .06, e + 72);
         double[] p = null;
         for (int i = 0; i <= 8; i++) {
            double t = i / 8.0 * 2 - 1;
            double[] q = v(x, 2.15 - .55 * t * t, cz + t * 4.3);
            if (p != null) {
               s.limb(p, q, .1, DRY);
            }
            if (i % 2 == 0) {
               drawn(s, x - .1, .55, q[2] - .1, x + .1, q[1] + .12, q[2] + .1, .05, 74 + i);
            }
            p = q;
         }
      }
   }

   private static void tree(SculptProps s, int cx, int cz) {
      double y = GateE7Place.halves(cx, cz) / 2;
      for (int e = 0; e < 4; e++) {
         double x = cx + ((e & 1) - .5) * 1.06, z = cz + ((e >> 1) - .5) * 1.06;
         ink(s, x, y, z, x, y + 4.4, z, .1, e + cx);
      }
      for (int e = -1; e <= 1; e += 2) {
         hatch(s, v(cx + e * .53, y + .4, cz + .4), v(0, .5, -.4), v(0, 3.4, 0), 7, .045, cx + e);
      }
      hatch(s, v(cx - .1, y + .3, cz + .53), v(.4, .4, 0), v(0, 3.6, 0), 7, .045, cx + 5);
      int q = 0;
      for (double[] c : GateE7Place.crown(cx)) {
         double[] m = v(cx + c[0], y + c[1] + .5, cz + c[2]);
         double r = c[3] + .14;
         scribble(s, m, X, Y, r, .09, cx + q);
         if (q % 2 == 0) {
            scribble(s, m, Z, Y, r, .09, cx + q + 3);
         }
         // two or three loops on the side one sees
         for (int i = 0; i < 3; i++) {
            double a = -.7 + .6 * i + q;
            for (int e = -1; e <= 1; e += 2) {
               double[] o = v(m[0] + r * .55 * Math.cos(a), m[1] + r * .55 * Math.sin(a), m[2] + e * r * .92);
               s.limb(o, v(o[0] - .22, o[1] + .24, o[2]), .06, DRY);
               s.limb(v(o[0] - .22, o[1] + .24, o[2]), v(o[0] + .06, o[1] + .42, o[2]), .06, DRY);
            }
         }
         q++;
      }
   }

   private static void rock(SculptProps s, int cx, int cz) {
      double y = GateE7Place.halves(cx, cz) / 2;
      edges(s, cx - 1.53, y, cz - 1.53, cx + 1.53, y + 1, cz + .53, .08, cx);
      edges(s, cx - .53, y + 1, cz - 1.53, cx + .53, y + 1.5, cz + .53, .07, cx + 1);
      hatch(s, v(cx + .3, y + .1, cz + .56), v(.3, .55, 0), v(1, 0, 0), 5, .045, cx + 2);
      hatch(s, v(cx + 1.56, y + .1, cz + .3), v(0, .7, -.3), v(0, 0, -1.4), 5, .045, cx + 3);
   }

   /** A piece of the bottle's round wall between two places on its axis: white, and black up to where the ink stands in it. */
   private static void tube(SculptProps s, double x0, double r0, double x1, double r1) {
      double big = Math.max(r0, r1), low = Math.asin(-.5 / big), step = Math.PI * 2 / 18;
      for (int i = 0; i < 18; i++) {
         double a = low + (i + .5) * step;
         boolean ink = Math.sin(a) * big < -.5;
         s.bar(v(x0, 5.5 + (r0 - .06) * Math.sin(a), -20 + (r0 - .06) * Math.cos(a)), v(x1, 5.5 + (r1 - .06) * Math.sin(a), -20 + (r1 - .06) * Math.cos(a)), v(0, Math.cos(a), -Math.sin(a)), 2 * big * Math.tan(step / 2) * 1.02, .12, ink ? WET : FILL);
      }
   }

   private static void hoop(SculptProps s, double x, double r, double w) {
      double[] p = null;
      for (int i = 0; i <= 18; i++) {
         double a = Math.PI * 2 * i / 18, q = r * (1 + .02 * hash((int)(x * 7), i, 2));
         double[] o = v(x + .06 * hash((int)(x * 7), i, 5), 5.5 + q * Math.sin(a), -20 + q * Math.cos(a));
         if (p != null) {
            s.limb(p, o, w * (.8 + .4 * hash((int)(x * 7), i, 3)), DRY);
         }
         p = o;
      }
   }

   private static void bottle(SculptProps s) {
      double y = 5.5, z = -20;
      // while it is paper it is round: white above, and the ink that is left in it below
      s.bone("bottle", "root", v(16, y, z));
      tube(s, 10.45, 2.95, 11.55, 2.95);
      tube(s, 11.55, 2.2, 13.45, 2.2);
      tube(s, 13.34, 2.3, 13.46, 3.72);
      tube(s, 13.44, 3.68, 14.55, 4.27);
      tube(s, 14.5, 4.25, 21.5, 4.25);
      tube(s, 21.4, 4.25, 22.6, 3.75);
      s.disc(v(10.46, y, z), X, 2.95, .1, 16, FILL);
      s.disc(v(10.41, y, z), X, 1.75, .1, 12, WET);
      s.disc(v(11.54, y, z), X, 2.95, .1, 16, FILL);
      s.disc(v(22.58, y, z), X, 3.75, .1, 16, FILL);
      for (int i = 0; i < 2; i++) {
         double a = -.32 - i * .16;
         s.limb(v(15.2 + i, y + 4.33 * Math.sin(a), z + 4.33 * Math.cos(a)), v(18.6 - i * .4, y + 4.33 * Math.sin(a), z + 4.33 * Math.cos(a)), .1, GLINT);
      }
      s.bone("root", "", null);
      for (double[] r : new double[][]{{10.4, 3.0, .12}, {11.6, 3.0, .1}, {13.35, 2.3, .09}, {14.55, 4.31, .11}, {21.45, 4.31, .11}, {22.62, 3.78, .12}}) {
         hoop(s, r[0], r[1], r[2]);
      }
      hoop(s, 10.36, 1.75, .09);
      // light on the glass, as one draws it: a few short strokes along it
      for (int i = 0; i < 5; i++) {
         double a = 1.0 + (i % 3) * .2, x = new double[]{15, 15.5, 15.2, 18.6, 19}[i];
         ink(s, x, y + 4.32 * Math.sin(a), z + 4.32 * Math.cos(a), x + 1.1 + .5 * (i % 2), y + 4.32 * Math.sin(a), z + 4.32 * Math.cos(a), .06, 80 + i);
      }
      // its label: a frame, and a line on which there is nothing yet
      s.box(15.5, 4, -16.5, 20.5, 7, -15.66, FILL);
      edges(s, 15.5, 4, -16.4, 20.5, 7, -15.64, .09, 85);
      ink(s, 16.2, 4.8, -15.63, 19.8, 4.8, -15.63, .06, 86);
      // what runs out of it, still
      s.bone("runs", "root", v(10.4, 5, z));
      double[] p = v(10.5, 4.7, z);
      for (int i = 1; i <= 6; i++) {
         double t = i / 6.0;
         double[] q = v(10.5 - 1.2 * t, 4.7 - 2.6 * t * t, z + .5 * t);
         s.bar(p, q, Z, 1.7 + .4 * t, .5, WET);
         p = q;
      }
      for (int i = 0; i < 3; i++) {
         s.limb(v(9.98 - i * .1, 4.4 - i * .5, z + .5 - i * .3), v(9.8 - i * .1, 3.7 - i * .4, z + .55 - i * .3), .07, GLINT);
      }
      for (int i = 0; i < 11; i++) {
         double x = 10.6 - i * .85, at = -15.6 - (x - 2) * .44;
         s.disc(v(x, 2.03, at), Y, .8 + .25 * hash(i, 3, 9), .04, 5, WET);
         if (i % 2 == 0) {
            s.limb(v(x, 2.07, at - .4), v(x - .7, 2.07, at - .15), .08, GLINT);
         }
      }
      s.bone("root", "", null);
   }

   // ---------------------------------------------------------------- the castle

   private static void castle(SculptProps s) {
      tower(s, -22, -13, true, 100);
      turret(s, -10, -4, 110);
      curtain(s, -13, 2, 14, 120);
      for (int i = 0; i < 4; i++) {
         double x = 2.5 + i * 2, h = 2 + 11 - i * 3, z = GateE7Place.CASTLE + .53;
         ink(s, x, h, z, x + 2, h, z, .12, 130 + i);
         ink(s, x + 2, h, z, x + 2, Math.max(2, h - 3), z, .12, 134 + i);
         ink(s, x + 2.02, h, z, x + 2.02, h, -38, .09, 138 + i);
      }
      bricks(s, 2.6, 8, 2.2, 7, GateE7Place.CASTLE + .54, 9, .055, 142);
      // the gate
      double z = GateE7Place.CASTLE + .54;
      for (int e = -1; e <= 1; e += 2) {
         ink(s, e * 2.55, 2, z, e * 2.55, 8, z, .14, 145 + e);
         for (int k = 0; k < 5; k++) {
            ink(s, e * 2.6, 2.6 + k * 1.1, z, e * 3.3, 2.6 + k * 1.1, z, .07, 147 + k);
         }
      }
      s.disc(v(0, 8, z - .1), Z, 2.5, .1, 10, DRY);
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * i / 8, b = Math.PI * (i + 1) / 8;
         s.limb(v(2.55 * Math.cos(a), 8 + 1.5 * Math.sin(a), z), v(2.55 * Math.cos(b), 8 + 1.5 * Math.sin(b), z), .14, DRY);
         ink(s, 2.7 * Math.cos(a), 8 + 1.6 * Math.sin(a), z, 3.4 * Math.cos(a), 8 + 2.3 * Math.sin(a), z, .08, 150 + i);
      }
      // the other half is only thought of: thin lines that run on too far, a round to find the middle by
      s.bone("guides", "root", v(0, 2, GateE7Place.CASTLE));
      double g = z - 1;
      for (double[] l : new double[][]{{9, 16, 27, 16}, {9, 2.1, 27, 2.1}, {11.5, 1.5, 11.5, 33}, {21.5, 1.5, 21.5, 34}, {4.5, 1.5, 4.5, 24}, {10.5, 1.5, 10.5, 25}, {2, 20, 14, 20}, {9, 26, 25, 26}, {11, 25, 16.6, 38.5}, {22, 25, 16.4, 38.5}, {11.5, 2, 21.5, 26}, {21.5, 2, 11.5, 26}, {-24, 26.2, 27, 26.2}, {16.5, 2, 16.5, 39}}) {
         stroke(s, v(l[0], l[1], g), v(l[2], l[3], g), .075, (int)(l[0] + l[3] * 3), THIN);
      }
      round(s, v(16.5, 14, g), X, Y, 3, 20, .07, 160, THIN);
      for (int i = 0; i < 5; i++) {
         stroke(s, v(11.5 + i * 2, 26, g), v(11.5 + i * 2, 27.4, g), .06, 161 + i, THIN);
      }
      // and what it comes to in the end
      s.bone("whole", "root", v(0, 2, GateE7Place.CASTLE));
      tower(s, 12, 21, false, 170);
      turret(s, 5, 10, 180);
      curtain(s, 3, 12, 14, 190);
      s.bone("root", "", null);
   }

   private static void tower(SculptProps s, int x0, int x1, boolean flag, int seed) {
      double a = x0 - .53, b = x1 + .53, f = -31.47, k = -41.5, top = 26, m = (x0 + x1) / 2.0;
      for (double x : new double[]{a, b}) {
         ink(s, x, 2, f, x, top, f, .2, seed + (int)x);
         ink(s, x, 2, k, x, top, k, .14, seed + (int)x + 1);
         ink(s, x, top, f, x, top, k, .14, seed + (int)x + 2);
         ink(s, x, 2, f, x, 2, k, .12, seed + (int)x + 3);
      }
      ink(s, a, top, f, b, top, f, .18, seed);
      ink(s, a, top - 1.2, f, b, top - 1.2, f, .1, seed + 1);
      ink(s, a, 2.05, f, b, 2.05, f, .14, seed + 2);
      teeth(s, x0, x1, -32, top, seed);
      bricks(s, a + .2, b - .2, 3, 24, f + .01, 40, .06, seed);
      hatch(s, v(b - 1.7, 2.6, f + .015), v(1.3, 1.5, 0), v(0, 20.5, 0), 40, .055, seed + 3);
      for (int[] w : new int[][]{{x0 + 2, 17}, {x1 - 2, 17}}) {
         arch(s, w[0], w[1], f + .01, seed + w[0]);
      }
      s.box(x0 + 3.5, 9, f - .06, x0 + 5.5, 11, f - .02, DRY);
      edges(s, x0 + 3.45, 8.95, f - .03, x0 + 5.55, 11.05, f + .01, .09, seed + 5);
      // the hat: slates, and two sure lines up to the point
      for (int i = 1; i < 11; i++) {
         int in = i / 2;
         double y = top + i, z = -31.46 - in;
         if (i % 2 == 0) {
            ink(s, a + in, y, z, b - in, y, z, .09, seed + i);
         }
         for (int q = 0; q < 10 - in * 2; q++) {
            double x = x0 + in + q + (i % 2) * .5 - .25;
            ink(s, x, y, z, x, y + .85, z, .05, seed + q * 3 + i);
         }
      }
      ink(s, a - .5, top + .8, f + .3, m, top + 13, -36.5, .17, seed + 30);
      ink(s, b + .5, top + .8, f + .3, m, top + 13, -36.5, .17, seed + 31);
      ink(s, a - .5, top + .8, k - .2, m, top + 13, -36.5, .12, seed + 32);
      ink(s, b + .5, top + .8, k - .2, m, top + 13, -36.5, .12, seed + 33);
      ink(s, m, top + 11, -36.5, m, top + 16.4, -36.5, .12, seed + 34);
      if (flag) {
         edges(s, m, top + 14.4, -36.55, m + 2.8, top + 16, -36.45, .08, seed + 35);
         hatch(s, v(m + .1, top + 14.5, -36.44), v(.5, 1.3, 0), v(2.2, 0, 0), 7, .05, seed + 36);
      }
   }

   private static void teeth(SculptProps s, int x0, int x1, int z, double top, int seed) {
      for (int x = x0; x <= x1; x++) {
         if (Math.floorMod(x + z, 2) == 0) {
            edges(s, x - .52, top, z - .52, x + .52, top + 1.02, z + .52, .075, seed + x);
         }
      }
   }

   private static void arch(SculptProps s, double x, double y, double z, int seed) {
      edges(s, x - .53, y, z - .04, x + .53, y + 2, z, .1, seed);
      ink(s, x - .8, y - .06, z + .03, x + .8, y - .06, z + .03, .13, seed + 1);
      ink(s, x - .6, y + 2.05, z, x, y + 2.6, z, .1, seed + 2);
      ink(s, x + .6, y + 2.05, z, x, y + 2.6, z, .1, seed + 3);
   }

   private static void turret(SculptProps s, int x0, int x1, int seed) {
      double a = x0 - .53, b = x1 + .53, f = GateE7Place.CASTLE + 1.53, top = 20;
      for (double x : new double[]{a, b}) {
         ink(s, x, 2, f, x, top, f, .16, seed + (int)x);
         ink(s, x, top, f, x, top, -40.5, .1, seed + (int)x + 1);
      }
      ink(s, a, top, f, b, top, f, .15, seed);
      ink(s, a, 2.05, f, b, 2.05, f, .12, seed + 1);
      teeth(s, x0, x1, GateE7Place.CASTLE + 1, top, seed);
      bricks(s, a + .1, b - .1, 3, 19, f + .01, 20, .055, seed);
      hatch(s, v(b - 1.3, 2.6, f + .015), v(1, 1.3, 0), v(0, 15, 0), 28, .05, seed + 2);
      arch(s, x0 + 3, 14, f + .01, seed + 3);
      arch(s, x0 + 3, 8, f + .01, seed + 4);
   }

   private static void curtain(SculptProps s, double x0, double x1, double high, int seed) {
      double f = GateE7Place.CASTLE + .53, top = 2 + high;
      ink(s, x0 - .5, top, f, x1 + .5, top, f, .14, seed);
      ink(s, x0 - .5, top - 1.4, f, x1 + .5, top - 1.4, f, .07, seed + 1);
      ink(s, x0 - .5, 2.05, f, x1 + .5, 2.05, f, .11, seed + 2);
      for (int x = (int)Math.ceil(x0); x <= x1; x++) {
         if (Math.floorMod(x, 2) == 0) {
            edges(s, x - .52, top, f - 1.05, x + .52, top + 1.02, f, .07, seed + x);
         }
      }
      bricks(s, x0, x1, 3, top - 2, f + .01, (int)((x1 - x0) * 2.4), .055, seed);
   }

   // ---------------------------------------------------------------- the country round it

   /** How high a ring of hills stands at this angle. */
   private static double hill(int ring, double a) {
      double n = GateE7Place.noise(Math.cos(a) * 9 + 40, Math.sin(a) * 9 + 40, 2.4 + ring * .5, 361 + ring), f = GateE7Place.noise(Math.cos(a) * 30 + 90, Math.sin(a) * 30 + 90, 3, 371 + ring);
      return new double[]{5, 13, 24}[ring] + new double[]{12, 21, 36}[ring] * n + new double[]{2, 5, 8}[ring] * f;
   }

   /** A place on a hill's slope, at this height; {@code out} blocks before it. */
   private static double[] slope(int ring, double a, double y, double out) {
      double r = new double[]{66, 92, 126}[ring] + (y + 3) * LEANS - out;
      return v(Math.cos(a) * r, y, Math.sin(a) * r);
   }

   private static void far(SculptProps s) {
      // the page goes on beyond what hunters can reach
      double[][] land = {{-31.5, -31.5, -72, 72, -80, 1}, {31.5, 31.5, -72, 72, 80, 1}};
      for (int i = 0; i < 4; i++) {
         for (int c = 0; c < 2; c++) {
            Mat m = c == 0 ? FILL : LAWN;
            double up = c * .06;
            s.bone((c == 0 ? "lp" : "lc") + i, "root", i < 2 ? v(i == 0 ? -80 : 80, 0, 0) : v(0, 0, i == 2 ? -80 : 80));
            if (i < 2) {
               int e = i == 0 ? -1 : 1;
               for (int k = 0; k < 9; k++) {
                  double z0 = -72 + k * 16, r = Math.max(4.6, 0) + 1.2 * hash(i, k, 381);
                  boolean near = z0 + 16 > -42 && z0 < 30;
                  s.bar(v(e * 31.4, (near ? 4.4 : 3.6) + up, z0 + 8), v(e * 82, r + 1 + up, z0 + 8), Z, 16.05, .4, m);
               }
            } else {
               s.box(-31.5, -.8 + up, i == 2 ? -80 : 30.5, 31.5, (i == 2 ? 2 : 0) + up, i == 2 ? -42.5 : 80, m);
            }
         }
      }
      s.bone("root", "", null);
      int seed = 0;
      for (int ring = 0; ring < RINGS; ring++) {
         double w = new double[]{.32, .34, .36}[ring];
         Mat line = ring < 2 ? DRY : THIN, tint = new Mat[]{HILL1, HILL2, HILL3}[ring];
         int n = PIECES * EACH;

         for (int i = 0; i < n; i++, seed++) {
            double a = Math.PI * 2 * i / n, b = Math.PI * 2 * (i + 1) / n, m = (a + b) / 2, h = (hill(ring, a) + hill(ring, b)) / 2, wide = 2 * Math.PI * Math.hypot(slope(ring, m, h, 0)[0], slope(ring, m, h, 0)[2]) / n * 1.03;
            double[] side = v(-Math.sin(m), 0, Math.cos(m));
            s.bone("hp" + ring + "_" + i / EACH, "root", v(0, -2, 0));
            s.bar(slope(ring, m, -3, 0), slope(ring, m, h - .15, 0), side, wide, .4, PAGE);
            s.bone("hc" + ring + "_" + i / EACH, "root", v(0, -2, 0));
            s.bar(slope(ring, m, -3, .3), slope(ring, m, h - .12, .3), side, wide, .4, tint);
            s.bone("root", "", null);
            s.limb(slope(ring, a, hill(ring, a), .9), slope(ring, b, hill(ring, b), .9), w, line);
            if (hash(i, ring, 4) > .3) {
               double y = hill(ring, a);
               stroke(s, slope(ring, a, y - .8, 1), slope(ring, a + .022, y - 4 - (3 + ring * 2) * hash(i, ring, 5), 1.1), w * .5, seed, line);
               if (hash(i, ring, 6) > .5) {
                  stroke(s, slope(ring, a + .022, y - 2.4, 1.1), slope(ring, a + .042, y - 6, 1.2), w * .4, seed + 9, line);
               }
            }
         }
      }
      // firs on the nearest hills: three strokes each
      for (int i = 0; i < 46; i++) {
         double a = i * 2.39996, r = 48 + 17 * hash(i, 1, 391), x = Math.cos(a) * r, z = Math.sin(a) * r, y = Math.abs(x) > 31.5 ? 4.4 : z < 0 ? 2 : 0, h = 3 + 2.4 * hash(i, 2, 391);
         double[] side = v(-Math.sin(a), 0, Math.cos(a));
         if (Math.abs(x) < 31.5 && z < 0 && z > -46) {
            continue;
         }
         stroke(s, v(x, y, z), v(x, y + h, z), .16, i, DRY);
         for (int k = 0; k < 3; k++) {
            double w = (1.5 - k * .4), t = y + h * (.35 + .22 * k);
            for (int e = -1; e <= 1; e += 2) {
               s.limb(v(x, t + .8, z), v(x + side[0] * e * w, t, z + side[2] * e * w), .13, DRY);
            }
         }
      }
   }

   private static void sky(SculptProps s) {
      // the sun, as a child draws it
      double[] c = v(38, 66, -112), across = norm(v(112, 0, 38)), up = norm(cross(norm(sub(v(0, 0, 0), c)), across));
      if (up[1] < 0) {
         up = v(-up[0], -up[1], -up[2]);
      }
      double[] p = null;
      s.bone("suns", "root", c);
      for (int i = 0; i < 60; i++) {
         double a = i * .42, r = 9 + .5 * Math.sin(i) - (i > 38 ? (i - 38) * .34 : 0);
         double[] q = add(add(c, across, r * Math.cos(a)), up, r * Math.sin(a));
         if (p != null) {
            s.limb(p, q, .42, DRY);
            s.limb(add(p, c, -.012), add(q, c, -.012), .16, GLINT);
         }
         p = q;
      }
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * 2 * i / 16, o = 15 + 3 * (i & 1);
         stroke(s, add(add(c, across, 11.5 * Math.cos(a)), up, 11.5 * Math.sin(a)), add(add(c, across, o * Math.cos(a)), up, o * Math.sin(a)), .5, i, DRY);
      }
      double[] back = add(c, norm(c), 2.6), leans = norm(v(0, .866, -.5));
      s.bone("sun", "suns", back);
      // slats, each turned up to the light: a round face turned to the hunter would look down, and be grey
      for (int i = 0; i < 14; i++) {
         double u = -8.4 + i * 1.29, half = Math.sqrt(9.1 * 9.1 - u * u), len = 1.29 / Math.abs(leans[0] * up[0] + leans[1] * up[1] + leans[2] * up[2]) * .53;
         double[] m = add(back, up, u);
         s.bar(add(m, leans, -len), add(m, leans, len), across, half * 2, .08, SUN);
      }
      s.bone("root", "", null);
      double[] bumps = {5, 7, 8, 6, 5};
      for (int i = 0; i < CLOUDS; i++) {
         double yaw = new double[]{-2.15, -1.62, -2.75, .5, 2.0}[i], r = 125, big = new double[]{1.5, 1.7, 1.2, 1.6, 1.4}[i], y = new double[]{52, 78, 40, 56, 60}[i];
         double[] m = v(Math.cos(yaw) * r, y, Math.sin(yaw) * r), side = v(-Math.sin(yaw), 0, Math.cos(yaw)), out = v(Math.cos(yaw), 0, Math.sin(yaw));
         s.bone("cloud" + i, "root", m);
         double x = -14 * big;
         double[] q0 = null;
         for (double bump : bumps) {
            double w = bump * big * .62;

            for (int k = 0; k <= 8; k++) {
               double a = Math.PI * (1 - k / 8.0);
               double[] q = add(add(m, side, x + w + w * Math.cos(a)), Y, w * .92 * Math.sin(a));
               if (q0 != null) {
                  s.limb(q0, q, .4, DRY);
                  // white beside the black: it is this one that shows when the sky has turned to ink
                  s.limb(add(q0, Y, -.5), add(q, Y, -.5), .26, GLINT);
               }
               q0 = q;
            }
            x += w * 1.75;
         }
         stroke(s, add(m, side, -14 * big), add(add(m, side, x), Y, -.4), .4, i, DRY);
         stroke(s, add(add(m, side, -9 * big), Y, -2.2), add(add(m, side, x - 8), Y, -2.5), .26, i + 4, THIN);
      }
      for (int i = 0; i < BIRDS; i++) {
         double[] b = bird(i);
         for (int e = -1; e <= 1; e += 2) {
            s.bone("bird" + i + (e < 0 ? "L" : "R"), "root", b);
            s.limb(b, v(b[0] + e * .9, b[1] + .5, b[2]), .16, DRY);
            s.limb(v(b[0] + e * .9, b[1] + .5, b[2]), v(b[0] + e * 2, b[1] + .2, b[2]), .13, DRY);
         }
      }
      s.bone("root", "", null);
   }

   public static double[] pool(int arrangement, int i) {
      return GateE7Place.POOLS[arrangement][i];
   }

   /** How high a flake of a line begins, in blocks. */
   public static float flake(int i) {
      return (4 + i * 4.8F) / 16.0F;
   }

   public static double[] bird(int i) {
      return v(-26 + 8 * i + 5 * hash(i, 1, 9), 30 + 9 * hash(i, 2, 9), -52 - 10 * hash(i, 3, 9));
   }

   // ================================================================ beasts, twice over: a bone called X carries XW, wet, and XD, dry

   private static void wet(SculptProps s, String bone, double[] pivot) {
      s.bone(bone + "W", bone, pivot);
   }

   private static void dry(SculptProps s, String bone, double[] pivot) {
      s.bone(bone + "D", bone, pivot);
   }

   /** The bones each beast has twice. */
   public static final String[] SCRAWL = {"body", "head", "jaw", "tail", "legFL", "legFR", "legHL", "legHR", "shinFL", "shinFR", "shinHL", "shinHR"}, CROSS = {"body", "head", "tail", "legFL", "legFR", "legHL", "legHR"},
      BIRD = {"body", "neck", "head", "wingL", "wingR", "tail", "legL", "legR", "shinL", "shinR"};

   private static void scrawl(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      double[] hub = v(0, 13, 0);
      s.bone("body", "root", hub);
      wet(s, "body", hub);
      for (int i = 0; i < 9; i++) {
         double z = -9 + i * 2.3, r = 3.7 + 1.3 * Math.sin(i * .55 + .4);
         s.disc(v(0, 14 + .4 * Math.sin(i), z), Z, r, 2.5, 6, WET);
      }
      for (int i = 0; i < 5; i++) {
         // loops of the hurried line that made it
         s.ring(v(0, 14, -7 + i * 3.6), norm(v(.3 * Math.sin(i), .25 * Math.cos(i), 1)), 5.6 + .5 * (i % 2), .5, .5, 12, WET, .25);
         s.limb(v(-3.6 + i * 1.8, 10.4, -6 + i * 2.8), v(-3.6 + i * 1.8, 6.6 + 1.6 * hash(i, 3, 3), -6 + i * 2.8), .8, WET);
      }
      for (int e = -1; e <= 1; e += 2) {
         s.limb(v(e * 3.6, 17.4, -7), v(e * 3.5, 18, 5), 1, GLINT);
         s.limb(v(e * 4.9, 14.4, -2), v(e * 5.1, 14.8, 4), .7, GLINT);
      }
      dry(s, "body", hub);
      drawn(s, -3.7, 9.6, -10, 3.7, 17.6, 10, .7, 3);
      for (int e = -1; e <= 1; e += 2) {
         hatch(s, v(e * 3.8, 10.4, -9), v(0, 5, 3), v(0, 0, 14), 12, .36, 6);
         hatch(s, v(e * 3.82, 12, -9), v(0, 4, -3), v(0, 0, 9), 6, .3, 16);
      }
      double[] nape = v(0, 16.4, 9.6);
      s.bone("head", "body", nape);
      wet(s, "head", nape);
      for (int i = 0; i < 4; i++) {
         s.disc(v(0, 18.6 + i * .3, 10.6 + i * 2.4), v(0, .1, 1), 3.7 - i * .5, 2.7, 6, WET);
      }
      s.limb(v(0, 18, 16.6), v(0, 17.4, 23), 2.7, WET);
      for (int e = -1; e <= 1; e += 2) {
         s.shard(v(e * 2.3, 20.6, 11.4), v(e * 4.4, 27.6, 8.4), 2.3, WET);
         s.disc(v(e * 1.8, 20.2, 18.2), v(e * .3, .2, 1), 1.05, .8, 5, CHALK);
         s.limb(v(e * 2.6, 21.6, 11.6), v(e * 2, 21, 16.6), .7, GLINT);
      }
      dry(s, "head", nape);
      drawn(s, -2.8, 15.6, 10, 2.8, 22.2, 17, .65, 5);
      drawn(s, -1.8, 16.6, 17, 1.8, 19.2, 23, .55, 6);
      for (int e = -1; e <= 1; e += 2) {
         ink(s, e * 1, 22, 11.4, e * 3.4, 28, 9.4, .65, 3);
         ink(s, e * 2.8, 22, 11.4, e * 3.4, 28, 9.4, .65, 4);
         s.disc(v(e * 1.5, 20.2, 17.2), Z, .8, .5, 5, DRY);
         hatch(s, v(e * 2.9, 16.4, 10.6), v(0, 3, 1.6), Z4, 5, .32, 26);
      }
      double[] chin = v(0, 16.6, 15);
      s.bone("jaw", "head", chin);
      wet(s, "jaw", chin);
      s.limb(v(0, 16, 14.4), v(0, 15.6, 21.6), 1.9, WET);
      for (int k = 0; k < 3; k++) {
         s.shard(v(k % 2 == 0 ? -.7 : .7, 16.2, 17 + k * 1.8), v(k % 2 == 0 ? -.8 : .8, 17.8, 17.2 + k * 1.8), .6, CHALK);
      }
      dry(s, "jaw", chin);
      drawn(s, -1.5, 14.8, 14.6, 1.5, 16.2, 21.4, .5, 7);
      double[] rump = v(0, 16, -9.6);
      s.bone("tail", "body", rump);
      wet(s, "tail", rump);
      double[] p = rump;
      for (int i = 0; i < 9; i++) {
         double a = i * 1.1;
         double[] q = v(2.2 * Math.sin(a), 16 + i * 1.3 + 1.8 * Math.cos(a), -11 - i * 1.3);
         s.limb(p, q, 1.2, WET);
         p = q;
      }
      dry(s, "tail", rump);
      p = rump;
      for (int i = 0; i < 6; i++) {
         double[] q = v(.5 * Math.sin(i), 17 + i * 1.7, -11 - i * 1.3 + i * i * .1);
         s.limb(p, q, .85, DRY);
         p = q;
      }
      for (int k = 0; k < 4; k++) {
         String at = (k < 2 ? "F" : "H") + (k % 2 == 0 ? "L" : "R");
         double e = k % 2 == 0 ? -1 : 1, z = k < 2 ? 7.6 : -7.6, knee = k < 2 ? 9 : -10;
         double[] hip = v(e * 3, 12.4, z), mid = v(e * 3.8, 6.4, knee), foot = v(e * 3.8, 0, z + .6);
         s.bone("leg" + at, "body", hip);
         wet(s, "leg" + at, hip);
         s.limb(hip, mid, 2.9, WET);
         s.limb(v(e * 4.7, 11, z), v(e * 5.2, 8, (z + knee) / 2), .6, GLINT);
         dry(s, "leg" + at, hip);
         drawn(s, e * 3.4 - 1.4, 6, Math.min(z, knee) - 1.2, e * 3.4 + 1.4, 12.4, Math.max(z, knee) + 1.2, .55, 8 + k);
         s.bone("shin" + at, "leg" + at, mid);
         wet(s, "shin" + at, mid);
         s.limb(mid, foot, 2, WET);
         s.disc(v(foot[0], .5, foot[2] + .7), Y, 2, .9, 5, WET);
         dry(s, "shin" + at, mid);
         drawn(s, e * 3.8 - 1.05, 0, foot[2] - 1.05, e * 3.8 + 1.05, 6, foot[2] + 1.05, .5, 12 + k);
         drawn(s, e * 3.8 - 1.2, 0, foot[2] - 1.1, e * 3.8 + 1.2, 1.4, foot[2] + 2.4, .45, 16 + k);
      }
      s.bone("root", "", null);
   }

   private static final double[] Z4 = {0, 0, 4.6};

   private static void crosshatch(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      double[] hub = v(0, 12, 0);
      s.bone("body", "root", hub);
      wet(s, "body", hub);
      for (int i = 0; i < 10; i++) {
         double z = -12 + i * 2.5, r = 7 + 2.6 * Math.sin(i * .33 + .2);
         s.disc(v(0, 13.6 + r * .1 + (i > 5 ? .8 : 0), z), Z, r, 2.7, 7, WET);
      }
      for (int i = 0; i < 9; i++) {
         s.shard(v(1.2 * Math.sin(i * 2), 22 - Math.abs(i - 5.5) * .5, -9 + i * 2.2), v(2 * Math.sin(i * 2), 27 - Math.abs(i - 5.5) * .6, -11.6 + i * 2.2), 1.7, WET);
         s.limb(v((i % 3 - 1) * 5, 7, -8 + i * 2), v((i % 3 - 1) * 5, 3.6 + hash(i, 1, 5), -8 + i * 2), 1, WET);
      }
      for (int e = -1; e <= 1; e += 2) {
         s.limb(v(e * 6.6, 20, -7), v(e * 7.2, 20.6, 6), 1.3, GLINT);
         s.limb(v(e * 9, 15.6, -2), v(e * 9.4, 16, 6), .9, GLINT);
      }
      dry(s, "body", hub);
      drawn(s, -7.6, 5.6, -13, 7.6, 20, 2, .8, 3);
      drawn(s, -8.8, 5, 1, 8.8, 22.4, 12, .85, 5);
      for (int e = -1; e <= 1; e += 2) {
         // the hide: strokes one way, and strokes across them
         hatch(s, v(e * 7.72, 7, -12.4), v(0, 9, 4), v(0, 0, 11), 7, .4, 7);
         hatch(s, v(e * 7.76, 16, -12.4), v(0, -8.4, 4), v(0, 0, 8), 5, .36, 27);
         hatch(s, v(e * 8.92, 7, 1.6), v(0, 12, 3), v(0, 0, 7.6), 6, .4, 47);
         hatch(s, v(e * 8.96, 18.6, 1.6), v(0, -11, 3), v(0, 0, 5), 4, .36, 67);
      }
      hatch(s, v(-6.8, 20.1, -12), v(4, 0, 6), v(9, 0, 0), 8, .4, 87);
      for (int i = 0; i < 9; i++) {
         ink(s, (i % 2 - .5) * 1.6, i < 5 ? 20 : 22.4, -11 + i * 2.6, (i % 2 - .5) * 2.4, (i < 5 ? 20 : 22.4) + 4.4, -12.6 + i * 2.6, .7, 90 + i);
      }
      double[] nape = v(0, 13.6, 11);
      s.bone("head", "body", nape);
      wet(s, "head", nape);
      for (int i = 0; i < 5; i++) {
         s.disc(v(0, 13 - i * .7, 12 + i * 2.3), v(0, -.15, 1), 6.2 - i * .75, 2.7, 6, WET);
      }
      s.disc(v(0, 9.6, 23), Z, 2.9, 1.6, 6, WET);
      dry(s, "head", nape);
      drawn(s, -5.4, 7.6, 11, 5.4, 18, 18.6, .75, 9);
      drawn(s, -2.9, 7, 18.6, 2.9, 12.4, 24, .6, 11);
      for (int e = -1; e <= 1; e += 2) {
         s.bone("headW", "head", nape);
         s.limb(v(e * 3, 8.6, 19), v(e * 5.4, 9.4, 21.4), 1.5, CHALK);
         s.shard(v(e * 5.2, 9, 21.2), v(e * 6.2, 14.4, 24.4), 1.5, CHALK);
         s.shard(v(e * 3.8, 17.6, 12.6), v(e * 6.6, 22, 10.8), 2.4, WET);
         s.disc(v(e * 3.2, 14.4, 18.6), v(e * .3, .1, 1), 1, .8, 5, CHALK);
         s.disc(v(e * 1.1, 9.9, 24), Z, .55, .5, 4, CHALK);
         s.limb(v(e * 3.6, 17, 12.4), v(e * 2.9, 15.8, 17), .9, GLINT);
         s.bone("headD", "head", nape);
         // two strokes for tusks
         ink(s, e * 2.9, 8.2, 20, e * 5.8, 8.8, 22, .9, 12);
         ink(s, e * 5.8, 8.8, 22, e * 6.4, 14.6, 24.6, .8, 13);
         ink(s, e * 5.2, 8.8, 21, e * 6.4, 14.6, 24.6, .5, 14);
         ink(s, e * 3, 18, 13, e * 6.6, 22, 11.4, .65, 15);
         ink(s, e * 5.4, 18, 13, e * 6.6, 22, 11.4, .65, 16);
         s.disc(v(e * 3, 14.6, 18.8), Z, .95, .5, 5, DRY);
         ink(s, e * 1.6, 15.7, 18.9, e * 4.6, 17, 18.9, .7, 17);
         s.disc(v(e * 1.2, 9.8, 24.2), Z, .6, .4, 4, DRY);
         hatch(s, v(e * 5.5, 8.6, 11.6), v(0, 5, 2.4), Z4, 6, .36, 18);
      }
      double[] rump = v(0, 17, -12.6);
      s.bone("tail", "body", rump);
      wet(s, "tail", rump);
      dry(s, "tail", rump);
      double[] p = rump;
      for (int i = 0; i < 6; i++) {
         double[] q = v(1.3 * Math.sin(i * 1.7), 17 - i * .5 + 1.2 * Math.cos(i * 1.7), -13.6 - i * .8);
         s.bone("tailW", "tail", rump);
         s.limb(p, q, 1.1, WET);
         s.bone("tailD", "tail", rump);
         s.limb(p, q, .65, DRY);
         p = q;
      }
      for (int k = 0; k < 4; k++) {
         String at = "leg" + (k < 2 ? "F" : "H") + (k % 2 == 0 ? "L" : "R");
         double e = k % 2 == 0 ? -1 : 1, z = k < 2 ? 7 : -8.6;
         double[] hip = v(e * 5.2, 8.4, z);
         s.bone(at, "body", hip);
         wet(s, at, hip);
         s.limb(v(e * 5.2, 9.4, z), v(e * 5.4, 0, z + .4), 4.4, WET);
         s.disc(v(e * 5.4, .6, z + .8), Y, 3, 1.1, 5, WET);
         dry(s, at, hip);
         drawn(s, e * 5.2 - 2.1, 1.8, z - 2.1, e * 5.2 + 2.1, 8.8, z + 2.1, .65, 20 + k);
         drawn(s, e * 5.2 - 2.4, 0, z - 2.2, e * 5.2 + 2.4, 1.9, z + 3, .55, 24 + k);
      }
      s.bone("root", "", null);
   }

   private static void nib(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      double[] hub = v(0, 17, 0);
      s.bone("body", "root", hub);
      wet(s, "body", hub);
      for (int i = 0; i < 6; i++) {
         s.disc(v(0, 18.6 + i * .5, -6 + i * 2.3), v(0, .25, 1), new double[]{2, 3.4, 4.2, 4.2, 3.3, 2.2}[i], 2.6, 6, WET);
      }
      s.limb(v(-2.6, 21.4, -3), v(-2.3, 23, 3), .9, GLINT);
      s.limb(v(2.6, 21.4, -3), v(2.3, 23, 3), .9, GLINT);
      for (int i = 0; i < 3; i++) {
         s.limb(v(-1.6 + i * 1.6, 15.6, -2 + i), v(-1.6 + i * 1.6, 12.6 - i * .6, -2 + i), .8, WET);
      }
      dry(s, "body", hub);
      drawn(s, -2.9, 15.6, -6, 2.9, 22.4, 5.4, .6, 3);
      hatch(s, v(-2, 22.5, -5), v(1.6, 0, 3), v(3, 0, 0), 4, .32, 5);
      double[] chest = v(0, 21, 4.6);
      s.bone("neck", "body", chest);
      wet(s, "neck", chest);
      double[][] n = {{0, 20.6, 4.4}, {0, 24.4, 7}, {0, 28.4, 6.6}, {0, 32, 5.6}};
      for (int i = 0; i < 3; i++) {
         s.limb(n[i], n[i + 1], 2.3 - i * .25, WET);
      }
      dry(s, "neck", chest);
      for (int i = 0; i < 3; i++) {
         s.limb(n[i], n[i + 1], 1.4, FILL);
         for (int e = -1; e <= 1; e += 2) {
            ink(s, e * .95, n[i][1], n[i][2] + .5, e * .95, n[i + 1][1], n[i + 1][2] + .5, .45, i + e);
         }
         ink(s, 0, n[i][1], n[i][2] - 1, 0, n[i + 1][1], n[i + 1][2] - 1, .45, i + 7);
      }
      double[] nape = v(0, 32, 5.6);
      s.bone("head", "neck", nape);
      wet(s, "head", nape);
      s.disc(v(0, 33.6, 6.4), Z, 2.4, 4.6, 6, WET);
      for (int k = 0; k < 3; k++) {
         s.shard(v(0, 34.6, 4.6), v((k - 1) * 1.6, 38.6 - Math.abs(k - 1), .6), 1, WET);
      }
      dry(s, "head", nape);
      drawn(s, -2, 31.6, 4, 2, 35.6, 8.8, .5, 9);
      for (int k = 0; k < 3; k++) {
         ink(s, 0, 35.4, 5, (k - 1) * 1.6, 39 - Math.abs(k - 1), 1.4, .5, k);
      }
      for (int c = 0; c < 2; c++) {
         s.bone(c == 0 ? "headW" : "headD", "head", nape);
         for (int e = -1; e <= 1; e += 2) {
            s.disc(v(e * 2.2, 34.4, 7), X, .75, .5, 5, c == 0 ? CHALK : DRY);
         }
         // the beak: a steel nib, slit and all
         double[] w = {1.9, 2.8, 3.1, 2.7, 1.9, 1};
         for (int i = 0; i < 6; i++) {
            s.bar(v(0, 33.4 - i * .36, 8.6 + i * 1.7), v(0, 33.4 - (i + 1.05) * .36, 8.6 + (i + 1.05) * 1.7), X, w[i], .8, c == 0 && i > 2 ? WET : c == 0 ? STEEL : FILL);
         }
         s.limb(v(0, 33, 12.4), v(0, 31.5, 18.6), .35, c == 0 ? STEEL : DRY);
         s.disc(v(0, 33.1, 12.2), v(0, 1, .2), .55, 1, 5, DRY);
         if (c == 1) {
            for (int e = -1; e <= 1; e += 2) {
               ink(s, e * .9, 33.4, 8.6, e * 1.6, 32.6, 12.6, .4, e);
               ink(s, e * 1.6, 32.6, 12.6, e * .2, 31.2, 19, .4, e + 4);
            }
         } else {
            s.limb(v(0, 31.4, 18.4), v(0, 29.4, 18.7), .7, WET);
         }
      }
      for (int e = -1; e <= 1; e += 2) {
         String side = e < 0 ? "L" : "R";
         double[] sh = v(e * 3, 21.4, 2.6);
         s.bone("wing" + side, "body", sh);
         wet(s, "wing" + side, sh);
         for (int k = 0; k < 4; k++) {
            s.shard(v(e * 3.4, 21.6 - k * 1.1, 2.6 - k), v(e * (4.4 + k * .2), 18.4 - k * .9, -8 - k * .6), 2, WET);
         }
         dry(s, "wing" + side, sh);
         s.box(e * 3.5 - .35, 17, -6, e * 3.5 + .35, 21.8, 2.6, FILL);
         for (int k = 0; k < 4; k++) {
            ink(s, e * 3.9, 21.8 - k * 1.4, 2.8, e * 4.1, 19.4 - k * 1.2, -8.6 + k, .5, k + e);
         }
         ink(s, e * 3.9, 21.9, 2.8, e * 3.9, 17, 1.4, .5, 9 + e);
         double[] hip = v(e * 1.7, 16.4, -.6), knee = v(e * 2, 9, -3.4), foot = v(e * 2.1, .4, -.4);
         s.bone("leg" + side, "body", hip);
         wet(s, "leg" + side, hip);
         s.limb(hip, knee, 1.3, WET);
         dry(s, "leg" + side, hip);
         ink(s, hip[0], hip[1], hip[2], knee[0], knee[1], knee[2], .75, 21);
         s.bone("shin" + side, "leg" + side, knee);
         for (int c = 0; c < 2; c++) {
            s.bone("shin" + side + (c == 0 ? "W" : "D"), "shin" + side, knee);
            Mat m = c == 0 ? WET : DRY;
            s.disc(knee, X, c == 0 ? 1.1 : .8, 1.2, 4, m);
            s.limb(knee, foot, c == 0 ? 1.1 : .65, m);
            for (int k = -1; k <= 1; k++) {
               s.limb(foot, v(foot[0] + k * 2, .3, foot[2] + 3.4 - Math.abs(k)), c == 0 ? .9 : .55, m);
            }
            s.limb(foot, v(foot[0], .3, foot[2] - 1.8), c == 0 ? .9 : .55, m);
         }
      }
      double[] rump = v(0, 19, -5.6);
      s.bone("tail", "body", rump);
      wet(s, "tail", rump);
      for (int k = -1; k <= 1; k++) {
         s.shard(rump, v(k * 2.4, 17.6, -14), 1.6, WET);
      }
      dry(s, "tail", rump);
      for (int k = -1; k <= 1; k++) {
         ink(s, 0, 19, -5.6, k * 2.4, 17.6, -13.6, .55, k + 3);
      }
      s.bone("root", "", null);
   }

   // ================================================================ what the Blot does to the page

   /** One piece of a line it draws: wet, and then a wall. */
   private static void line(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("wet", "root", v(0, 0, 0));
      for (int k = 0; k < 5; k++) {
         double x = -7 + k * 3.5, y = 36 + 5 * hash(k, 3, 3);
         s.bar(v(x, -.5, 0), v(x + .8, y, .6 * Math.sin(k)), X, 4.4, 5.6 + 1.6 * hash(k, 4, 4), WET);
         s.disc(v(x + .8, y, 0), Z, 2.4, 5.6, 5, WET);
         for (int f = -1; f <= 1; f += 2) {
            if (k % 2 == 0) {
               s.limb(v(x - .6, y * .84, f * 3.7), v(x - .6, y * (.4 + .2 * hash(k, 5, f + 2)), f * 3.8), .9, GLINT);
               s.limb(v(x + .6, y * .82, f * 3.7), v(x + .6, y * .7, f * 3.8), .6, GLINT);
            }
            s.bone("run" + k + (f < 0 ? "a" : "b"), "wet", v(x, y * .5, f * 3.4));
            s.limb(v(x, y * .5, f * 3.4), v(x, y * .22, f * 3.8), 1.4, WET);
            s.disc(v(x, y * .2, f * 3.8), Z, 1.25, 1.5, 4, WET);
            s.bone("wet", "root", v(0, 0, 0));
         }
      }
      s.disc(v(0, .4, 0), Y, 10.5, .7, 8, WET);
      s.bone("dry", "root", v(0, 0, 0));
      s.box(-8.5, 0, -2.3, 8.5, 37.6, 2.3, FILL);
      for (int k = 0; k < 6; k++) {
         double y = k * 6.4, o = k % 2 == 0 ? -1 : 4;
         for (int f = -1; f <= 1; f += 2) {
            ink(s, -8.6, y + .3, f * 2.45, 8.6, y + .3, f * 2.45, .75, 7 + k);
            ink(s, o, y, f * 2.45, o, y + 6.2, f * 2.45, .65, k * 3 + f);
            ink(s, o - 8, y, f * 2.45, o - 8, y + 6.2, f * 2.45, .6, k * 3 + f + 9);
            if (k % 3 == 1) {
               hatch(s, v(o + 1, y + 1.2, f * 2.5), v(1.8, 3.6, 0), v(3, 0, 0), 3, .35, k);
            }
         }
      }
      for (int f = -1; f <= 1; f += 2) {
         ink(s, -8.6, 37.8, f * 2.3, 8.6, 37.8, f * 2.3, 1.1, 50 + f);
      }
      // it goes as flakes
      for (int i = 0; i < FLAKES; i++) {
         double x = -6 + 12 * hash(i, 1, 401), y = 4 + i * 4.8;
         s.bone("flake" + i, "root", v(x, y, 0));
         s.box(x - 2.6, y - 2, -.5, x + 2.6, y + 2, .5, FILL);
         edges(s, x - 2.6, y - 2, -.5, x + 2.6, y + 2, .5, .4, 60 + i);
      }
      s.bone("root", "", null);
   }

   /** The Spill: a crest that the art sets round in a ring and drives outward, and the film it leaves behind. Pieces stand at the origin and look to +z. */
   private static void spill(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("film", "root", v(0, 0, 0));
      s.disc(v(0, .5, 0), Y, 16, .5, 14, WET);
      for (int i = 0; i < WAVE; i++) {
         s.bone("w" + i, "root", v(0, 0, 0));
         double h = 11 + 4 * hash(i, 1, 411);
         s.bar(v(0, 0, -5), v(0, h * .75, 1), X, 17, 5, WET);
         s.bar(v(0, h * .6, 0), v(0, h, 4.4), X, 17, 3.4, WET);
         s.limb(v(-7, h, 5), v(6.4, h - .5, 5), 2, WET);
         s.limb(v(-5, h * .8, 4), v(1.5, h * .84, 4.4), .8, GLINT);
         s.disc(v(4 * hash(i, 2, 411), h + 1.8, 5.6), Z, 1.2, 1.4, 4, WET);
         s.disc(v(-6 * hash(i, 3, 411), h + 3.2, 6), Z, .8, 1, 4, WET);
      }
      s.bone("root", "", null);
   }

   private static void drop(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("drop", "root", v(0, 0, 0));
      for (int k = 0; k < 7; k++) {
         s.disc(v(0, 1.5 + k * 1.7, 0), Y, new double[]{2.4, 3.6, 3.9, 3.3, 2.3, 1.4, .7}[k], 1.8, 5, WET);
      }
      s.limb(v(-2.4, 4, 2.6), v(-2, 7.4, 2.2), .9, GLINT);
      s.bone("splash", "root", v(0, 0, 0));
      s.disc(v(0, .4, 0), Y, 9, .5, 8, WET);
      for (int i = 0; i < 9; i++) {
         double a = i * .698, r = 13 + 6 * hash(i, 1, 421);
         s.disc(v(Math.cos(a) * r, .4, Math.sin(a) * r), Y, 1.6 + 1.6 * hash(i, 2, 421), .5, 4, WET);
         s.limb(v(Math.cos(a) * 7, .4, Math.sin(a) * 7), v(Math.cos(a) * r, .4, Math.sin(a) * r), 1.1, WET);
      }
      for (int i = 0; i < 4; i++) {
         s.limb(v(-6 + i * 1.6, .8, -3 - i), v(-4.8 + i * 1.6, .8, -4 - i), .8, GLINT);
      }
      s.bone("root", "", null);
   }

   /** A child in five lines. */
   private static void child(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("body", "root", v(0, 0, 0));
      ink(s, 0, 9, 0, 0, 17, 0, 1, 1);
      ink(s, 0, 9, 0, -3.2, 0, .3, 1, 2);
      ink(s, 0, 9, 0, 3.4, 0, -.3, 1, 3);
      ink(s, 0, 15, 0, -5, 11, .4, .9, 4);
      round(s, v(0, 21, 0), X, Y, 4, 12, .95, 5, DRY);
      s.disc(v(-1.4, 21.8, 0), Z, .6, .8, 4, DRY);
      s.disc(v(1.5, 21.8, 0), Z, .6, .8, 4, DRY);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI * (1.2 + .15 * i), b = Math.PI * (1.2 + .15 * (i + 1));
         s.limb(v(2.2 * Math.cos(a), 21 + 2.2 * Math.sin(a), 0), v(2.2 * Math.cos(b), 21 + 2.2 * Math.sin(b), 0), .6, DRY);
      }
      s.bone("arm", "body", v(0, 15, 0));
      ink(s, 0, 15, 0, 6, 20.6, 0, .9, 6);
      // what it never had
      s.bone("balloon", "arm", v(6, 20.6, 0));
      double[] p = v(6, 20.6, 0);
      for (int i = 1; i <= 7; i++) {
         double[] q = v(6 + .7 * Math.sin(i * .9), 20.6 + i * 2.6, 0);
         s.limb(p, q, .45, DRY);
         p = q;
      }
      for (int k = 0; k < 8; k++) {
         double t = (k + .5) / 8 * 2 - 1;
         s.disc(v(p[0], p[1] + 6.6 + t * 6.4, 0), Y, 5.6 * Math.sqrt(1 - t * t) + .4, 1.7, 6, SKY);
      }
      s.shard(v(p[0], p[1] + .8, 0), v(p[0], p[1] - .8, 0), 1.6, SKY);
      s.limb(v(p[0] - 2.8, p[1] + 9, 4), v(p[0] - 3, p[1] + 6.6, 4), .9, GLINT);
      round(s, v(p[0], p[1] + 6.6, 0), X, Y, 6.5, 14, .6, 7, DRY);
      s.bone("root", "", null);
   }

   // ================================================================ the Blot: sixty units to its tip

   private static final double[][] BODY = {{0, 13}, {2, 13.4}, {4, 11.6}, {7, 10.7}, {11, 11.2}, {16, 12}, {21, 12.1}, {26, 11.4}, {31, 10.2}, {36, 8.7}, {41, 7.1}, {46, 5.5}, {51, 4}, {56, 2.6}, {61, 1.4}};

   static double wide(double y) {
      for (int i = 0; i + 1 < BODY.length; i++) {
         if (y <= BODY[i + 1][0]) {
            double t = (y - BODY[i][0]) / (BODY[i + 1][0] - BODY[i][0]);
            return BODY[i][1] + (BODY[i + 1][1] - BODY[i][1]) * t;
         }
      }
      return 1;
   }

   private static double[] skin(double x, double y) {
      double r = wide(y) + .15;
      return v(x, y, Math.sqrt(Math.max(1, r * r - x * x)));
   }

   private static void blot(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      double[] base = v(0, 0, 0), mid = v(0, 18, 0), neck = v(0, 40, 0);
      s.bone("body", "root", base);
      s.bone("mid", "body", mid);
      s.bone("tip", "mid", neck);
      String[] of = {"body", "mid", "tip"};
      double[][] at = {base, mid, neck};
      double[] from = {0, 18, 40, 61};
      for (int b = 0; b < 3; b++) {
         s.bone(of[b] + "W", of[b], at[b]);
         for (double y = from[b]; y < from[b + 1]; y += 2.2) {
            double sw = y > 42 ? (y - 42) * (y - 42) * .012 : 0;
            s.disc(v(sw, y + 1.1, -sw * .2), v(sw * .05, 1, 0), wide(y + 1.1), 2.5, 8, WET);
         }
         // when it is empty: the line round it, and nothing in it
         s.bone(of[b] + "O", of[b], at[b]);
         for (int k = 0; k < 8; k++) {
            double a = k * Math.PI / 4 + .2;
            double[] p = null;
            for (double y = from[b]; y <= from[b + 1] + .1; y += (from[b + 1] - from[b]) / 5) {
               double r = wide(y) * .97, sw = y > 42 ? (y - 42) * (y - 42) * .012 : 0;
               double[] q = v(sw + Math.cos(a) * r, y, Math.sin(a) * r - sw * .2);
               if (p != null) {
                  s.limb(p, q, .6 + .25 * hash(k, (int)y, 5), DRY);
               }
               p = q;
            }
         }
         for (double y : b == 0 ? new double[]{1, 11} : b == 1 ? new double[]{22, 33} : new double[]{46}) {
            round(s, v(y > 42 ? .2 : 0, y, 0), X, Z, wide(y), 14, .55, (int)y, DRY);
         }
      }
      s.bone("tipW", "tip", neck);
      double[] p = v(4.2, 60, -1);
      for (int k = 0; k < 3; k++) {
         double[] q = v(p[0] + 1.7, p[1] + 1.6 - k * 1.3, p[2]);
         s.limb(p, q, 2.6 - k * .6, WET);
         p = q;
      }
      // the splash it stands in
      s.bone("splash", "root", base);
      for (int i = 0; i < 11; i++) {
         double a = i * .571 + .2, r = 13 + 5 * hash(i, 1, 81);
         s.disc(v(Math.cos(a) * r, .6, Math.sin(a) * r), Y, 2 + 2.2 * hash(i, 2, 81), 1.1, 5, WET);
      }
      s.disc(v(0, .5, 0), Y, 14.4, .9, 9, WET);
      s.limb(v(-9, 1.2, 12.6), v(-5.4, 1.2, 14), .8, GLINT);
      s.limb(v(-3.6, 1.2, 14.4), v(-2.4, 1.2, 14.5), .8, GLINT);
      for (int i = 0; i < DRIPS; i++) {
         double a = i * .785 + .3, y = 18 + 9 * hash(i, 3, 81), r = wide(y) + .2, far = 5 + 5 * hash(i, 4, 81);
         double[] top = v(Math.cos(a) * r, y, Math.sin(a) * r);
         s.bone("drip" + i, "midW", top);
         s.limb(top, v(Math.cos(a) * (r + .5), y - far, Math.sin(a) * (r + .5)), 1.5, WET);
         s.disc(v(Math.cos(a) * (r + .6), y - far - .6, Math.sin(a) * (r + .6)), v(Math.cos(a), 0, Math.sin(a)), 1.3, 1.8, 4, WET);
      }
      // the wet shine, down its right side and a little on its left and back
      for (int b = 0; b < 3; b++) {
         s.bone(of[b] + "W", of[b], at[b]);
         for (double y = from[b]; y < from[b + 1] - 1.5; y += 2.2) {
            for (double a : new double[]{2.45, .5, -2.0}) {
               // three long strokes of light, with a gap and a last short one, as one draws it
               if (a > 2 ? y < 9 || y > 40 && y < 45 || y > 55 : a > 0 ? y < 20 || y > 28 : y < 14 || y > 34) {
                  continue;
               }
               double r = wide(y) + .1, r2 = wide(y + 2.4) + .1, sw = y > 42 ? (y - 42) * (y - 42) * .012 : 0;
               s.limb(v(sw + Math.cos(a) * r, y, Math.sin(a) * r), v(sw + Math.cos(a) * r2, y + 2.4, Math.sin(a) * r2), a > 2 ? 1.1 : .7, GLINT);
            }
         }
      }
      // what it has gone over, scratched white on its skin
      double[][][] scratched = {{{-7, 5}, {-7, 9}, {-4.4, 12}, {-1.8, 9}, {-1.8, 5}, {-7, 5}}, {{2.6, 9}, {4.6, 11}, {7.4, 10}, {9, 11.4}, {9, 7.8}, {7.4, 9.2}, {4.6, 7.6}, {2.6, 9}}};
      s.bone("bodyW", "body", base);
      for (double[][] w : scratched) {
         for (int i = 0; i + 1 < w.length; i++) {
            s.limb(skin(w[i][0], w[i][1]), skin(w[i + 1][0], w[i + 1][1]), .55, CHALK);
         }
      }
      s.bone("face", "mid", v(0, 30, 6));
      for (int e = -1; e <= 1; e += 2) {
         String side = e < 0 ? "L" : "R";
         double r = e < 0 ? 2.7 : 2.1, y = e < 0 ? 33.6 : 32.8;
         double[] c = skin(e * 3.7, y);
         s.bone("eye" + side, "face", c);
         s.disc(c, v(e * .3, .16, 1), r, 1, 8, CHALK);
         s.bar(add(c, v(0, 1, -.3), -r * .5), add(c, v(0, 1, -.3), r * 1.1), X, r * 1.3, 1, CHALK);
         s.disc(add(c, v(-e * .5, -.4, .75), .9), v(e * .3, .16, 1), r * .36, .9, 5, WET);
         round(s, add(c, Z, .1), X, Y, r * 1.12, 12, .45, 9 + e, DRY);
      }
      s.bone("mouth", "face", v(0, 25, 11));
      double[][] m = {{-6.4, 26}, {-4.6, 23.4}, {-3, 25.4}, {-1.3, 22.4}, {.4, 24.8}, {2.2, 22.2}, {3.8, 24.8}, {5.6, 23.2}, {7, 26.4}};
      for (int i = 0; i + 1 < m.length; i++) {
         s.limb(skin(m[i][0], m[i][1]), skin(m[i + 1][0], m[i + 1][1]), 1, CHALK);
      }
      s.bone("maw", "face", v(0, 25, 11));
      s.disc(v(0, 25, 11.4), Z, 4.4, 1, 9, CHALK);
      for (int k = 0; k < 7; k++) {
         double a = k * .9;
         s.shard(v(4.6 * Math.cos(a), 25 + 4.6 * Math.sin(a), 11.9), v(2.4 * Math.cos(a), 25 + 2.4 * Math.sin(a), 12.2), 1.4, WET);
      }
      // arms of runs and drips; the pen is in the one on its right (-x)
      for (int e = -1; e <= 1; e += 2) {
         String side = e < 0 ? "L" : "R";
         double[] sh = v(e * 9.6, 29, 2), el = v(e * 12.4, 20, 2.6), wr = v(e * 12.8, 11, 3.4);
         s.bone("arm" + side, "mid", sh);
         s.disc(sh, X, 2.4, 3, 5, WET);
         s.limb(sh, el, 3.1, WET);
         s.limb(v(sh[0] + e * 1.4, 28, 2.8), v(el[0] + e * 1.4, 22, 3.4), .7, GLINT);
         s.limb(mix(sh, el, .5), v(e * 11, 20, 1), 1, WET);
         s.bone("fore" + side, "arm" + side, el);
         s.disc(el, X, 1.9, 2.8, 5, WET);
         s.limb(el, wr, 2.4, WET);
         s.limb(mix(el, wr, .4), v(e * 12.6, 11.6, 1.6), .9, WET);
         s.bone("hand" + side, "fore" + side, wr);
         s.disc(v(wr[0], wr[1] - 1, wr[2]), X, 2.6, 3.4, 6, WET);
         for (int k = 0; k < 4; k++) {
            s.limb(v(wr[0] + (k - 1.5) * .9, wr[1] - 2, wr[2] + .6), v(wr[0] + (k - 1.5) * 1.5, wr[1] - 5.6 + (k % 2), wr[2] + 1.8), 1.1, WET);
         }
      }
      pen(s, "handL", -12.8, 9.6, 4);
      s.bone("dot", "root", base);
      for (int k = 0; k < 4; k++) {
         s.disc(v(0, .5 + k * .8, 0), Y, 4.6 - k * k * .4, .9, 8, WET);
      }
      s.limb(v(-2.4, 3.2, 1.2), v(-1, 3.5, 2), .7, GLINT);
      s.bone("root", "", null);
   }

   /** What is left of it in the end: one full stop, and its pen. */
   private static void stop(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("dot", "root", v(0, 0, 0));
      for (int k = 0; k < 4; k++) {
         s.disc(v(0, .5 + k * .8, 0), Y, 4.6 - k * k * .4, .9, 8, WET);
      }
      s.limb(v(-2.4, 3.2, 1.2), v(-1, 3.5, 2), .7, GLINT);
      s.bone("lay", "root", v(0, 1, 0));
      pen(s, "lay", 0, 24, 0);
      s.bone("root", "", null);
   }

   /** The dip pen: held in its middle, the nib down. */
   private static void pen(SculptProps s, String hand, double x, double y, double z) {
      s.bone("pen", hand, v(x, y, z));
      for (int i = 0; i < 10; i++) {
         double a = y - 9 + i * 5, w = 1.5 + 1.5 * Math.sin(Math.PI * (.9 - .74 * (i + .5) / 10));
         s.limb(v(x, a, z), v(x, a + 5.05, z), w, i % 2 == 0 ? DRY : FILL);
         s.limb(v(x - w * .4, a + .6, z + w * .45), v(x - w * .4, a + 4.4, z + w * .45), .3, i % 2 == 0 ? GLINT : DRY);
      }
      s.disc(v(x, y - 9.6, z), Y, 1.9, 2.4, 7, STEEL);
      s.disc(v(x, y - 11.2, z), Y, 2.2, .7, 7, DRY);
      double[] w = {3, 4.4, 5.2, 5, 3.8, 2.4, 1.1};
      for (int i = 0; i < 7; i++) {
         s.bar(v(x, y - 11.2 - i * 1.7, z), v(x, y - 11.2 - (i + 1.05) * 1.7, z), X, w[i], 1.1, i < 4 ? STEEL : WET);
      }
      for (int f = -1; f <= 1; f += 2) {
         s.limb(v(x, y - 16, z + f * .5), v(x, y - 22.6, z + f * .4), .35, DRY);
         s.disc(v(x, y - 15.6, z + f * .45), Z, .9, .4, 5, DRY);
         s.limb(v(x - 1.6, y - 13, z + f * .62), v(x - 1.4, y - 16, z + f * .62), .5, GLINT);
      }
      s.bone("bead", "pen", v(x, y - 23, z));
      s.disc(v(x, y - 23.4, z), Z, 1.4, 1.8, 5, WET);
   }
}
