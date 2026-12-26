package com.sololeveling;

import static com.sololeveling.Sculpt.cross;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;
import java.util.ArrayList;
import java.util.List;

/** What is carved on Kite Hill: the kites and the country under them, the long grass, the mill's sails, the wind itself, its beasts and the Kitemaker. */
public final class GateE6Shapes {
   static final Mat RED = mat(Sculpt.CLOTH, .05, .05, 0xd8402f, 0xc93728, 0xe44c39), YEL = mat(Sculpt.CLOTH, .06, .05, 0xf4bc2e, 0xe8ae22, 0xfbca45), BLU = mat(Sculpt.CLOTH, .05, .05, 0x2f7fd0, 0x276fbd, 0x3c8fe0),
      WHI = mat(Sculpt.CLOTH, .07, .05, 0xf4ecd8, 0xe8dfc8, 0xfdf7e8), TUR = mat(Sculpt.CLOTH, .05, .05, 0x24a79a, 0x1e968a, 0x30b9ab), ORA = mat(Sculpt.CLOTH, .06, .05, 0xf08030, 0xe27224, 0xf99044), NAVY = mat(Sculpt.CLOTH, .02, .05, 0x243a70, 0x1e3160, 0x2c4580),
      BAMB = mat(Sculpt.PLANK, .02, .3, 0xd8b45c, 0xc8a44e, 0xe4c26e), BAMK = mat(Sculpt.PLANK, 0, .2, 0x9a7a34, 0x8a6c2c), LINE = mat(Sculpt.CLOTH, .25, 0, 0xf4f0e4), STRAW = mat(Sculpt.PLANK, .02, .05, 0xe2c273, 0xd2b160, 0xeed088),
      SKIN = mat(Sculpt.CLOTH, .02, .1, 0xb87850, 0xa96c46, 0xc6865e), BEARD = mat(Sculpt.CLOTH, .08, .1, 0xf6f4ee, 0xe6e4de), LEATH = mat(Sculpt.CLOTH, 0, .15, 0x7a4a2a, 0x6c4024, 0x885634), BRASS = mat(Sculpt.METAL, .06, .9, 0xe0ac44, 0xcc9a38),
      LENS = mat(Sculpt.CRYSTAL, .3, 1, 0x8fd8f4, 0xa8e4fa), DARK = mat(Sculpt.CLOTH, 0, .1, 0x33281f, 0x2a2019), KNIFE = mat(Sculpt.METAL, .1, 1, 0xc4ccd6, 0xb4bcc8, 0xd6dee6), INK = mat(Sculpt.CLOTH, 0, .1, 0x1c1a22, 0x16141a),
      TIMBER = mat(Sculpt.PLANK, 0, .1, 0x7a5232, 0x6c472a, 0x885e3c), SHING = mat(Sculpt.PLANK, 0, .1, 0xb84e36, 0xa8442e, 0xc65a40), SHIND = mat(Sculpt.PLANK, 0, .1, 0x9c3e2a, 0x8e3624, 0xa84832),
      TURF = mat(Sculpt.ROCK, 0, .03, 0x678f4e, 0x5e8446, 0x719a57), BLADE = mat(Sculpt.CLOTH, 0, .03, 0x74b048, 0x68a23e, 0x82be54), SILV = mat(Sculpt.CLOTH, .04, .05, 0xd4e8a8, 0xc6dc98, 0xe2f2bc), WIND = mat(Sculpt.GLOW, .9, 0, 0xffffff, 0xf0faff), CLOUD = mat(Sculpt.CLOTH, .8, 0, 0xffffff, 0xf2f7fc),
      MEAD = mat(Sculpt.ROCK, 0, .02, 0x74b356, 0x6ba84e, 0x7fbe60), MEADL = mat(Sculpt.ROCK, 0, .02, 0x9ccc66, 0x92c25c, 0xa8d672), CORN = mat(Sculpt.ROCK, 0, .02, 0xe6cc5e, 0xdac050, 0xf0d86c), HEDGE = mat(Sculpt.ROCK, 0, .02, 0x3f7e40, 0x387438, 0x4a8a48), RIVER = mat(Sculpt.CRYSTAL, .2, .8, 0x5fb4e4, 0x6fc0ec), CHALK = mat(Sculpt.BRICK, 0, .05, 0xf0e8d8, 0xe4dbc8),
      FUR = mat(Sculpt.CLOTH, 0, .05, 0xc89a64, 0xba8c58, 0xd6a872), FURL = mat(Sculpt.CLOTH, .02, .05, 0xf2e4c8, 0xe6d6b8, 0xfaf0d8), FURD = mat(Sculpt.CLOTH, 0, .05, 0x7c5a3a, 0x6e4e32), BADG = mat(Sculpt.CLOTH, 0, .05, 0x5a6258, 0x4e564c, 0x687064), BADD = mat(Sculpt.CLOTH, 0, .05, 0x2c302e, 0x262a28),
      STALK = mat(Sculpt.CLOTH, 0, .05, 0x5c8a4a, 0x527e42), THIS = mat(Sculpt.CLOTH, .08, .1, 0xe0588c, 0xcc4478, 0xf07aa4), CLOCK = mat(Sculpt.CLOTH, .25, .05, 0xffffff, 0xf2f2ee), CLAW = mat(Sculpt.CLOTH, 0, .3, 0xe0d4b8, 0xd2c4a6), STONE = mat(Sculpt.ROCK, 0, .08, 0xb4b6b2, 0xa6a8a4, 0xc4c6c0);
   private static final Mat[] GAY = {RED, YEL, BLU, WHI, TUR, ORA};
   /** Kites on lines, flocks behind them and kites in each, clumps of grass, streaks, pieces of the front, clouds, tails of the coat, ribbons on a stone. */
   public static final int KITES = 34, FLOCKS = 32, IN_FLOCK = 6, GRASS = 260, STREAKS = 48, FRONT = 24, CLOUDS = 14, TAILS = 9, RIBBONS = 4;
   static final List<String> NAMES = List.of("hall", "tatter", "sailhare", "thistleback", "maker", "dart", "down", "unflown");

   private GateE6Shapes() {
   }

   static void make(String name, SculptProps s) {
      switch (name) {
         case "hall" -> hall(s);
         case "tatter" -> tatter(s);
         case "sailhare" -> sailhare(s);
         case "thistleback" -> thistleback(s);
         case "maker" -> maker(s);
         case "dart" -> dart(s);
         case "down" -> down(s);
         case "unflown" -> unflown(s);
         default -> {
         }
      }
   }

   private static double[] add(double[] a, double[] b, double k) {
      return v(a[0] + b[0] * k, a[1] + b[1] * k, a[2] + b[2] * k);
   }

   private static Mat gay(int n) {
      return GAY[Math.floorMod(n, GAY.length)];
   }

   // ================================================================ where things of the hall are: the art needs it too

   /** A kite on a line: where its peg is (x, y, z), how long the line, how steep it stands (degrees), its size, its kind. */
   public static double[] kite(int i) {
      double a = i * 2.39996 + 0.5, r = i < 10 ? 16.5 + 8.5 * hash(i, 1, 201) : 27 + 26 * hash(i, 1, 201), x = Math.cos(a) * r, z = GateE6Place.MIDDLE + Math.sin(a) * r;
      if (Math.abs(x) < 7 && z > 8 && z < 34) {
         x += x < 0 ? -9 : 9;
      }
      double y = Math.max(GateE6Place.rise(x, z), country(x, z));
      return new double[]{x, y, z, (i < 10 ? 19 : 30) + 16 * hash(i, 2, 201) - Math.min(0, y), 40 + 26 * hash(i, 3, 201), 1.5 + (i < 10 ? .5 : 1.3) * hash(i, 4, 201), new int[]{0, 2, 0, 3, 4, 0, 1}[i % 7]};
   }

   /** Where a flock hangs in the sky. */
   public static double[] flock(int i) {
      double a = i * 2.39996 + 1.1, r = 56 + 96 * Math.sqrt((i + .5) / FLOCKS);
      return new double[]{Math.cos(a) * r, 16 + r * (.12 + .5 * hash(i, 5, 201)), GateE6Place.MIDDLE + Math.sin(a) * r};
   }

   /** A clump of long grass: x, y, z. Some grow where only one arrangement leaves room; those that stand in a path or a stone are not shown. */
   public static double[] clump(int i) {
      double a = i * 2.39996, r = 3.0 + 23.0 * Math.sqrt((i + .5) / GRASS), x = Math.cos(a) * r + .6 * (hash(i, 1, 211) - .5), z = GateE6Place.MIDDLE + Math.sin(a) * r + .6 * (hash(i, 2, 211) - .5);
      return new double[]{x, GateE6Place.feet(x, z), z};
   }

   /** Whether this clump is there in an arrangement. */
   public static boolean grows(int i, int arrangement) {
      double[] c = clump(i);
      if (Math.hypot(c[0], c[2] - GateE6Place.MILL_Z) < 7.2 || GateE6Place.path(c[0], c[2], arrangement) < 2.0 || c[2] > 19 && Math.abs(c[0]) < 4.5 || Math.hypot(c[0], c[2] - GateE6Place.MIDDLE) < 2.5) {
         return false;
      }
      for (double[] stone : GateE6Place.STONES[arrangement]) {
         if (Math.hypot(c[0] - stone[0], c[2] - stone[1]) < 1.5) {
            return false;
         }
      }
      return true;
   }

   public static double[] cloud(int i) {
      double a = i * 2.39996 + .3, r = 60 + 130 * hash(i, 1, 221);
      return new double[]{Math.cos(a) * r, 62 + 34 * hash(i, 2, 221), GateE6Place.MIDDLE + Math.sin(a) * r};
   }

   /** The hill as the wind and everything carried by it goes over it. */
   public static double ground(double x, double z) {
      return Math.max(GateE6Place.rise(x, z), country(x, z));
   }

   public static double stoneTop(int arrangement, int i) {
      double[] stone = GateE6Place.STONES[arrangement][i];
      return GateE6Place.halves((int)stone[0], (int)stone[1]) / 2 + stone[2];
   }

   public static double[] stone(int arrangement, int i) {
      return GateE6Place.STONES[arrangement][i];
   }

   private static double noise(double x, double z, double size, int seed) {
      x /= size;
      z /= size;
      int i = (int)Math.floor(x), j = (int)Math.floor(z);
      double u = x - i, w = z - j;
      u = u * u * (3 - 2 * u);
      w = w * w * (3 - 2 * w);
      return (hash(i, j, seed) * (1 - u) + hash(i + 1, j, seed) * u) * (1 - w) + (hash(i, j + 1, seed) * (1 - u) + hash(i + 1, j + 1, seed) * u) * w;
   }

   private static double country(double x, double z) {
      double far = Math.hypot(x, z - GateE6Place.MIDDLE);
      return -25 + 11 * noise(x, z, 62, 8) + 3 * noise(x, z, 21, 9) + Math.max(0, far - 150) * .1;
   }

   // ================================================================ a kite: it looks towards +z, into the wind, and its tail streams to -z

   private static void kite(SculptProps s, int kind, double[] c, double r, int seed, boolean near) {
      double t = near ? .06 : .14;
      Mat a = gay(seed), b = gay(seed * 5 + 2 + seed / 6), d = gay(seed * 7 + 4);
      if (a == b) {
         b = a == WHI ? RED : WHI;
      }
      // it leans back on its line, so that its face is seen from below
      double[] n = norm(v(0, -.62, 1)), side = v(1, 0, 0), up = cross(n, side), away = v(0, 0, -1);
      if (up[1] < 0) {
         up = v(-up[0], -up[1], -up[2]);
      }
      double[] hang = c;
      if (kind == 0) {
         int k = near ? 9 : 4;
         for (int i = 0; i < k; i++) {
            for (int e = -1; e <= 1; e += 2) {
               double h0 = -1.5 + 2.5 * i / k, h1 = -1.5 + 2.5 * (i + 1) / k, m = (h0 + h1) / 2, w = m > .1 ? (1 - m) / .9 * .86 : (m + 1.5) / 1.6 * .86;
               s.bar(add(add(c, up, h0 * r), side, e * w * r * .5), add(add(c, up, h1 * r), side, e * w * r * .5), side, w * r, t, (m > .1) == (e > 0) ? a : b);
            }
         }
         if (near) {
            s.limb(add(add(c, up, -1.52 * r), n, .07), add(add(c, up, 1.04 * r), n, .07), .08, BAMB);
            s.limb(add(add(add(c, up, .1 * r), side, -.88 * r), n, .07), add(add(add(c, up, .1 * r), side, .88 * r), n, .07), .08, BAMB);
         }
         hang = add(c, up, -1.5 * r);
      } else if (kind == 1) {
         for (int e = -1; e <= 1; e += 2) {
            for (int q = 0; q < 4; q++) {
               double[] o = q < 2 ? side : n, o2 = q < 2 ? n : side;
               double g = (q & 1) == 0 ? .5 : -.5;
               s.bar(add(add(c, up, (e * .62 - .28) * r), o, g * r), add(add(c, up, (e * .62 + .28) * r), o, g * r), o2, r, t, q < 2 ? a : b);
            }
         }
         for (int i = 0; i < 4; i++) {
            s.limb(add(add(add(c, up, -r), side, ((i & 1) - .5) * r), n, ((i >> 1) - .5) * r), add(add(add(c, up, r), side, ((i & 1) - .5) * r), n, ((i >> 1) - .5) * r), near ? .08 : .14, BAMB);
         }
         hang = add(c, up, -r);
      } else if (kind == 2) {
         int k = near ? 5 : 3;
         for (int e = -1; e <= 1; e += 2) {
            for (int i = 0; i < k; i++) {
               double w = (i + .5) / k;
               s.bar(add(add(add(c, up, (.55 - w * w * .55 - (1 - w) * .5) * r), side, e * w * 1.7 * r), away, w * w * .4 * r), add(add(add(c, up, (.62 - w * w * .55) * r), side, e * w * 1.7 * r), away, w * w * .4 * r), side, 1.8 / k * r, t, i == k - 1 ? d : i % 2 == 0 ? a : b);
            }
            s.bar(add(c, up, -.8 * r), add(add(c, up, -1.6 * r), side, e * .5 * r), side, .22 * r, t, b);
         }
         s.bar(add(c, up, -.9 * r), add(c, up, .9 * r), side, .34 * r, .16 * r, a);
         hang = add(c, up, -1.2 * r);
      } else if (kind == 3) {
         s.disc(c, n, r, t, near ? 9 : 4, a);
         s.disc(add(c, n, .06), n, r * .68, t, near ? 8 : 4, b);
         s.disc(add(c, n, .12), n, r * .34, t, 5, d);
         hang = add(c, up, -r);
      } else {
         // the fish: a hoop for a mouth, and a long body that the wind fills
         for (int i = 0; i < 6; i++) {
            double w = (.62 - i * .07) * r;
            s.bar(add(add(c, away, i * .62 * r), v(0, 1, 0), .16 * r * Math.sin(i * 1.2 + seed)), add(add(c, away, (i + 1.05) * .62 * r), v(0, 1, 0), .16 * r * Math.sin((i + 1) * 1.2 + seed)), v(0, 1, 0), w, w * .8, i % 2 == 0 ? a : b);
         }
         double[] e = add(c, away, 6 * .62 * r);
         for (int k = -1; k <= 1; k += 2) {
            s.bar(e, add(add(e, away, .8 * r), v(0, 1, 0), k * .5 * r), v(0, 1, 0), .4 * r, t, d);
            s.disc(add(add(c, side, k * .32 * r), away, .3 * r), side, .12 * r, .06, 4, INK);
         }
         s.ring(c, away, .5 * r, .12 * r, .12 * r, 8, WHI, 0);
         return;
      }
      if (near) {
         s.bone("t" + seed, "k" + seed, hang);
      }
      double[] p = hang;
      int links = near ? 8 : 3;
      for (int i = 0; i < links; i++) {
         double[] q = add(add(p, away, .42 * r * (near ? 1 : 2)), v(0, 1, 0), (-.2 + .28 * Math.sin(i * 1.3 + seed)) * r);
         s.limb(p, q, near ? .06 : .12, LINE);
         s.bar(add(q, v(0, 1, 0), -.2 * r), add(q, v(0, 1, 0), .2 * r), away, .18 * r, t, gay(seed + i));
         p = q;
      }
   }

   // ================================================================ the hall

   private static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("root", "", null);
      land(s);
      turf(s);
      for (int i = 0; i < KITES; i++) {
         double[] k = kite(i);
         // the line: one block of it at the peg, drawn out by the art; the kite is carved over its peg and carried from there
         s.bone("l" + i, "root", v(k[0], k[1], k[2]));
         s.box(k[0] - .02, k[1], k[2] - .02, k[0] + .02, k[1] + 1, k[2] + .02, LINE);
         s.bone("root", "", null);
         s.box(k[0] - .09, k[1] - .5, k[2] - .09, k[0] + .09, k[1] + .4, k[2] + .09, BAMK);
         s.bone("k" + i, "root", v(k[0], k[1], k[2]));
         kite(s, (int)k[6], v(k[0], k[1], k[2]), k[5], i, true);
      }
      for (int i = 0; i < FLOCKS; i++) {
         double[] f = flock(i);
         s.bone("f" + i, "root", v(f[0], f[1], f[2]));
         for (int k = 0; k < IN_FLOCK; k++) {
            int n = i * 7 + k;
            double a = k * 2.39996 + i, r = 4 + 11 * hash(n, 1, 231);
            kite(s, new int[]{0, 0, 3, 2, 0, 4, 1}[n % 7], v(f[0] + Math.cos(a) * r, f[1] + 12 * (hash(n, 2, 231) - .5), f[2] + Math.sin(a) * r), 1.7 + 1.9 * hash(n, 3, 231), n, false);
         }
      }
      for (int i = 0; i < GRASS; i++) {
         double[] c = clump(i);
         s.bone("g" + i, "root", v(c[0], c[1], c[2]));
         for (int k = 0; k < 7; k++) {
            double x = c[0] + (hash(i, k, 241) - .5) * 1.3, z = c[2] + (hash(i, k, 242) - .5) * 1.3, h = .5 + .65 * hash(i, k, 243), dx = (hash(i, k, 244) - .5) * .24, dz = (hash(i, k, 245) - .5) * .24;
            s.limb(v(x, c[1] - .06, z), v(x + dx, c[1] + h * .62, z + dz), .075, BLADE);
            s.limb(v(x + dx, c[1] + h * .6, z + dz), v(x + dx * 2.2, c[1] + h, z + dz * 2.2), .06, k % 3 == 0 ? SILV : BLADE);
            if (k % 3 == 0) {
               s.box(x + dx * 2.2 - .055, c[1] + h - .02, z + dz * 2.2 - .055, x + dx * 2.2 + .055, c[1] + h + .2, z + dz * 2.2 + .055, SILV);
            }
         }
      }
      cap(s);
      for (int a = 0; a < 2; a++) {
         s.bone("stones" + a, "root", v(0, 0, 0));
         for (int i = 0; i < GateE6Place.STONES[a].length; i++) {
            s.bone("stones" + a, "root", v(0, 0, 0));
            band(s, a, i);
         }
      }
      racks(s);
      wind(s);
   }

   /** Fields and hedges as far as one sees, by the same rule as the hill, so that it goes on where the blocks end. */
   private static void land(SculptProps s) {
      double[] xs = lines(-31.5, 31.5), zs = lines(-34.5, 30.5);
      for (int i = 0; i + 1 < xs.length; i++) {
         for (int j = 0; j + 1 < zs.length; j++) {
            double x0 = xs[i], x1 = xs[i + 1], z0 = zs[j], z1 = zs[j + 1], x = (x0 + x1) / 2, z = (z0 + z1) / 2;
            if (x > -31.5 && x < 31.5 && z > -34.5 && z < 30.5) {
               continue;
            }
            double hill = GateE6Place.rise(x, z), low = country(x, z), y = Math.max(hill, low), wind = Math.abs(x * .22 + 26 * Math.sin(z * .021) - z * .12 + 46);
            double fx = (x + 13 * noise(x, z, 50, 5)) / 30, fz = (z + 9 * noise(x, z, 40, 6)) / 23, kind = hash((int)Math.floor(fx), 5, (int)Math.floor(fz));
            boolean hedge = low >= hill && (fx - Math.floor(fx) < (x1 - x0) / 30 * .8 || fz - Math.floor(fz) < (z1 - z0) / 23 * .8) && hash(i, j, 251) > .3;
            boolean river = low >= hill && wind < 3.6;
            if (river) {
               y = Math.min(y, low - 1);
            }
            s.box(x0, y - 9, z0, x1, y + (hedge && !river ? 1.1 : 0), z1, river ? RIVER : hill > low ? hash(i, j, 252) > .5 ? MEAD : MEADL : hedge ? HEDGE : kind > .8 ? CORN : kind > .45 ? MEADL : MEAD);
         }
      }
      for (int i = 0; i < 150; i++) {
         double a = i * 2.39996, r = 62 + 150 * Math.sqrt((i + .5) / 150), x = Math.cos(a) * r, z = Math.sin(a) * r, y = country(x, z) - 1, h = 3 + 4 * hash(i, 1, 253);
         s.box(x - .4, y, z - .4, x + .4, y + h * .6, z + .4, TIMBER);
         s.box(x - h * .42, y + h * .4, z - h * .42, x + h * .42, y + h, z + h * .42, HEDGE);
         s.box(x - h * .26, y + h, z - h * .26, x + h * .26, y + h * 1.3, z + h * .26, HEDGE);
         if (i % 11 == 0) {
            // a farmhouse beside it
            double q = x + 7;
            s.box(q - 3, y - 1, z - 2, q + 3, y + 3.4, z + 2, CHALK);
            for (int k = 0; k < 4; k++) {
               s.box(q - 3.4, y + 3.4 + k * .7, z - 2.5 + k * .62, q + 3.4, y + 4.1 + k * .7, z + 2.5 - k * .62, SHING);
            }
         }
      }
   }

   private static double[] lines(double from, double to) {
      List<Double> all = new ArrayList<>();
      double at = from;
      for (int i = 0; i < 26; i++) {
         at -= i < 8 ? 3 : i < 16 ? 7 : 13;
         all.add(0, at);
      }
      for (int i = 0; i <= 14; i++) {
         all.add(from + (to - from) * i / 14);
      }
      at = to;
      for (int i = 0; i < 26; i++) {
         at += i < 8 ? 3 : i < 16 ? 7 : 13;
         all.add(at);
      }
      return all.stream().mapToDouble(Double::doubleValue).toArray();
   }

   /** The half steps of the slope are slabs of stone; turf is laid over them. */
   private static void turf(SculptProps s) {
      for (int z = -34; z <= 30; z++) {
         for (int x = -31; x <= 31; x++) {
            int h = GateE6Place.halves(x, z);
            if (Math.floorMod(h, 2) == 0) {
               continue;
            }
            int to = x;
            while (to < 31 && GateE6Place.halves(to + 1, z) == h && to - x < 5) {
               to++;
            }
            double y = h * .5;
            // over a path the slab itself is seen in one arrangement: there it is laid by the arrangement's own bone
            int from = x;
            for (int k = x; k <= to + 1; k++) {
               boolean way = k <= to && (GateE6Place.path(k, z, 0) < 2.0 || GateE6Place.path(k, z, 1) < 2.0);
               if (way || k > to) {
                  if (k > from) {
                     s.box(from - .502, y - .52, z - .502, k - .498, y + .012, z + .502, TURF);
                  }
                  from = k + 1;
               }
               if (way) {
                  for (int a = 0; a < 2; a++) {
                     if (GateE6Place.path(k, z, a) >= 2.0) {
                        s.bone("turf" + a, "root", v(0, 0, 0));
                        s.box(k - .502, y - .52, z - .502, k + .502, y + .012, z + .502, TURF);
                        s.bone("root", "", null);
                     }
                  }
               }
            }
            x = to;
         }
      }
   }

   /** The mill's cap: it turns its face, +z, into the wind. */
   private static void cap(SculptProps s) {
      double y = GateE6Place.CAP, z = GateE6Place.MILL_Z;
      s.bone("cap", "root", v(0, y, z));
      s.disc(v(0, y + .15, z), v(0, 1, 0), 4.7, .36, 10, TIMBER);
      for (int k = 0; k < 8; k++) {
         s.disc(v(0, y + .6 + k * .62, z), v(0, 1, 0), 4.5 - k * .52, .64, 9, k % 2 == 0 ? SHING : SHIND);
      }
      s.limb(v(0, y + 5.4, z), v(0, y + 7, z), .3, BRASS);
      s.disc(v(0, y + 7, z), v(0, 0, 1), .5, .3, 5, BRASS);
      // a dormer, and the great axle out of it
      s.box(-1.5, y + .4, z + 1.5, 1.5, y + 2.9, z + 4.4, TIMBER);
      s.box(-1.9, y + 2.9, z + 1.3, 1.9, y + 3.3, z + 4.7, SHIND);
      s.limb(v(0, y + 1.6, z + 3), v(0, y + 1.6, z + 7.2), .8, TIMBER);
      // the tail pole at the back, that he once turned it by
      s.limb(v(0, y + 1, z - 4), v(0, y - 5, z - 8.5), .3, TIMBER);
      double h = y + 1.6, f = z + 7;
      s.bone("sails", "cap", v(0, h, f));
      s.disc(v(0, h, f + .3), v(0, 0, 1), .95, .7, 6, BRASS);
      for (int q = 0; q < 4; q++) {
         double a = Math.PI / 2 * q + .4;
         double[] o = v(Math.cos(a), Math.sin(a), 0), e = v(-Math.sin(a), Math.cos(a), 0), hub = v(0, h, f);
         s.limb(hub, add(hub, o, 10.4), .32, TIMBER);
         for (int k = 0; k < 7; k++) {
            double[] m = add(hub, o, 2.4 + k * 1.18);
            s.bar(add(m, e, .12), add(m, e, 2.8), o, 1.14, .1, gay(q * 2 + k * 5 + k / 3));
            s.limb(add(m, o, .59), add(add(m, o, .59), e, 2.9), .12, BAMB);
         }
         s.limb(add(add(hub, o, 1.8), e, 2.8), add(add(hub, o, 10.4), e, 2.8), .15, BAMB);
      }
   }

   /** A stone's band of ribbons, and the ring cut into it. */
   private static void band(SculptProps s, int a, int i) {
      double[] st = GateE6Place.STONES[a][i];
      boolean south = st[3] == 0;
      double top = stoneTop(a, i), y = top - 1.25, x0 = st[0] - (south ? 1.56 : .56), x1 = st[0] + .56, z0 = st[1] - (south ? .56 : 1.56), z1 = st[1] + .56;
      s.box(x0, y, z0, x1, y + .16, z1, RED);
      s.box(x0 - .02, y + .18, z0 - .02, x1 + .02, y + .28, z1 + .02, YEL);
      double mx = (x0 + x1) / 2, mz = (z0 + z1) / 2;
      double[] face = south ? v(mx, y - .72, z1) : v(x1, y - .72, mz);
      s.ring(face, south ? v(0, 0, 1) : v(1, 0, 0), .42, .1, .08, 12, STONE, 0);
      s.disc(face, south ? v(0, 0, 1) : v(1, 0, 0), .16, .1, 4, STONE);
      for (int k = 0; k < RIBBONS; k++) {
         double x = (k & 1) == 0 ? x0 + .1 : x1 - .1, z = (k & 2) == 0 ? z0 + .1 : z1 - .1;
         String bone = "r" + a + "_" + i + "_" + k;
         s.bone(bone, "stones" + a, v(x, y + .1, z));
         strip(s, x, y + .1, z, 1.1, .2, gay(i + k * 2));
         s.bone(bone + "b", bone, v(x, y + .1, z + 1.1));
         strip(s, x, y + .1, z + 1.1, 1.1, .17, gay(i + k * 2));
      }
      s.bone("root", "", null);
   }

   private static void strip(SculptProps s, double x, double y, double z, double far, double wide, Mat m) {
      s.box(x - .025, y - wide / 2, z, x + .025, y + wide / 2, z + far + .04, m);
   }

   /** Kites that are not finished: spars without cloth, cloth without a face. */
   private static void racks(SculptProps s) {
      double z = GateE6Place.MILL_Z;
      s.bone("root", "", null);
      for (int i = 0; i < 3; i++) {
         double[] c = v(-2.6 + i * 2.6, GateE6Place.TOP + 1.7, z - 4.9 - .2 * (i & 1));
         double r = .95 + .15 * i;
         s.limb(add(c, v(0, 1, .22), -r * 1.4), add(c, v(0, 1, .22), r), .09, BAMB);
         s.limb(add(c, v(1, 0, 0), -r * .8), add(c, v(1, 0, 0), r * .8), .09, BAMB);
         if (i != 1) {
            for (int k = 0; k < 5; k++) {
               double h = .1 + k * .17, w = (1 - h) / .9 * .8 * r;
               s.bar(add(add(c, v(0, 1, .22), h * r), v(1, 0, 0), i == 0 ? -w * .5 : 0), add(add(c, v(0, 1, .22), (h + .18) * r), v(1, 0, 0), i == 0 ? -w * .5 : 0), v(1, 0, 0), i == 0 ? w : w * 2, .05, i == 0 ? TUR : ORA);
            }
         }
      }
      // two finished ones hang on the mill's wall by the door
      for (int side = -1; side <= 1; side += 2) {
         s.blocksAt(side * 2.9, GateE6Place.TOP + 2.7, z + 3.6, side * 38);
         for (int k = 0; k < 8; k++) {
            double h = -.95 + k * .2, w = h > .1 ? (.65 - h) / .55 * .6 : (h + .95) / 1.05 * .6;
            s.box(-w, h, 0, 0, h + .21, .06, side < 0 ? RED : BLU);
            s.box(0, h, 0, w, h + .21, .06, side < 0 ? YEL : WHI);
         }
         s.box(-.05, -.95, .05, .05, .66, .12, BAMB);
         s.box(-.6, .08, .05, .6, .18, .12, BAMB);
         s.blocksAt(0, 0, 0, 0);
      }
   }

   /** Streaks in the air, the line of the front, and clouds: along +z, for the art to send on their way. */
   private static void wind(SculptProps s) {
      s.bone("root", "", null);
      for (int i = 0; i < STREAKS; i++) {
         double l = 2.4 + 2.4 * hash(i, 1, 261), w = .035 + .03 * hash(i, 2, 261);
         s.bone("s" + i, "root", v(0, 0, 0));
         for (int k = 0; k < 4; k++) {
            double z = l * (k / 4.0 - .5), y0 = .14 * Math.sin(k * 1.4 + i), y1 = .14 * Math.sin((k + 1) * 1.4 + i), thin = w * (k == 0 || k == 3 ? .6 : 1);
            s.limb(v(0, y0, z), v(0, y1, z + l / 4 + .02), thin * 2, WIND);
         }
         if (i % 4 == 0) {
            // now and then it curls over at the end
            s.ring(v(0, .34 + .14 * Math.sin(4 * 1.4 + i), l * .5), v(1, 0, 0), .34, w * 1.4, w * 1.4, 9, WIND, 0);
         }
      }
      for (int i = 0; i < FRONT; i++) {
         s.bone("w" + i, "root", v(0, 0, 0));
         for (int k = 0; k < 5; k++) {
            double x = -1.1 + k * .55, h = .2 + .3 * hash(i, k, 262), z = .5 * hash(i, k, 263);
            s.limb(v(x, 0, z - .5), v(x + .12, h, z + .1), .08, SILV);
            s.limb(v(x + .12, h, z + .08), v(x + .16, h * .8, z + .9), .07, WIND);
         }
      }
      for (int i = 0; i < CLOUDS; i++) {
         double[] c = cloud(i);
         s.bone("c" + i, "root", v(c[0], c[1], c[2]));
         double big = 9 + 10 * hash(i, 3, 221);
         for (int k = 0; k < 7; k++) {
            double x = c[0] + (hash(i, k, 264) - .5) * big * 2.6, z = c[2] + (hash(i, k, 265) - .5) * big * 1.5, r = big * (.35 + .35 * hash(i, k, 266)), h = 2.4 + 3.4 * hash(i, k, 267), d = k * .013;
            s.box(x - r, c[1] - .6 + d, z - r * .7, x + r, c[1] + h * .55 + d, z + r * .7, CLOUD);
            s.box(x - r * .74, c[1] - 1.4 - d, z - r * .5, x + r * .78, c[1] + h + d, z + r * .48, CLOUD);
            s.box(x - r * .5, c[1] + d, z - r * .3, x + r * .44, c[1] + h * 1.5 + d, z + r * .3, CLOUD);
         }
      }
      s.bone("root", "", null);
   }

   // ================================================================ the beasts, in sixteenths of a block; they look towards +z

   private static void tatter(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("body", "root", v(0, 9, 0));
      // a diamond in patches
      for (int k = 0; k < 10; k++) {
         double y = 7 + k * 2.6, m = y + 1.3, w = m > 21 ? (33 - m) / 12 * 10.4 : (m - 7) / 14 * 10.4;
         for (int e = -1; e <= 1; e += 2) {
            Mat m0 = (m > 21) == (e > 0) ? ORA : TUR;
            s.box(e > 0 ? 0 : -w, y, -.5, e > 0 ? w : 0, y + 2.62, .5, k == 3 && e > 0 ? YEL : k == 7 && e < 0 ? WHI : m0);
            s.box(e > 0 ? w - 1.1 : -w, y, -.7, e > 0 ? w : -w + 1.1, y + 2.62, .7, NAVY);
         }
      }
      s.limb(v(0, 6, -.9), v(0, 34, -.9), 1.1, BAMB);
      s.limb(v(-11, 21, -.9), v(11, 21, -.9), 1.1, BAMB);
      // stitches round the patches
      for (int k = 0; k < 4; k++) {
         s.box(1 + k * 1.2, 14.6 + .5 * (k & 1), .4, 1.6 + k * 1.2, 15.8 + .5 * (k & 1), .8, INK);
         s.box(-2 - k * 1.2, 27.8 + .5 * (k & 1), .4, -1.4 - k * 1.2, 29 + .5 * (k & 1), .8, INK);
      }
      // two buttons and a crooked seam for a face
      s.disc(v(-3.4, 23.4, .8), v(0, 0, 1), 1.9, .9, 6, INK);
      s.disc(v(-3.4, 23.4, 1.2), v(0, 0, 1), 1.1, .7, 5, WHI);
      s.disc(v(3.6, 24, .8), v(0, 0, 1), 1.5, .9, 6, INK);
      s.disc(v(3.6, 24, 1.2), v(0, 0, 1), .8, .7, 5, RED);
      double[][] seam = {{-5, 17.6}, {-3, 19.2}, {-1, 17.4}, {1, 19}, {3, 17.2}, {5, 18.8}};
      for (int k = 0; k + 1 < seam.length; k++) {
         s.limb(v(seam[k][0], seam[k][1], .8), v(seam[k + 1][0], seam[k + 1][1], .8), .7, INK);
      }
      for (int e = -1; e <= 1; e += 2) {
         String side = e < 0 ? "L" : "R";
         s.bone("arm" + side, "body", v(e * 10, 21, 0));
         for (int k = 0; k < 4; k++) {
            s.box(e > 0 ? 10 + k * 2.7 : -12.8 - k * 2.7, 18 - k * 1.2, -.4 + k * .01, e > 0 ? 12.8 + k * 2.7 : -10 - k * 2.7, 23 - k * .4, .4 - k * .01, k % 2 == 0 ? RED : YEL);
         }
         s.limb(v(e * 9, 21.4, -.8), v(e * 21, 21, -.8), .9, BAMB);
         for (int k = 0; k < 3; k++) {
            s.shard(v(e * 20.6, 19.4 + k * 1.2, 0), v(e * 24.4, 17.6 + k * 1.8, 1), .8, BAMK);
         }
         // ribbons for legs
         s.bone("leg" + side, "body", v(e * 2.6, 10, 0));
         s.box(e * 2.6 - 1, 5, -.4, e * 2.6 + 1, 10.4, .4, e < 0 ? RED : BLU);
         s.bone("toe" + side, "leg" + side, v(e * 2.6, 5.2, 0));
         s.box(e * 2.6 - .9, .4, -.35, e * 2.6 + .9, 5.4, .35, e < 0 ? RED : BLU);
         s.bar(v(e * 2.6 - 1.6, 1, 0), v(e * 2.6 + 1.6, 1, 0), v(0, 1, 0), 1.6, .9, YEL);
      }
      s.bone("tail", "body", v(0, 7.4, -.6));
      ribbon(s, "tail", v(0, 7.4, -.6), 6, 3.4, new Mat[]{WHI, ORA, WHI, BLU, WHI, RED});
      s.bone("root", "", null);
   }

   /** A tail of bows, back and down. */
   private static void ribbon(SculptProps s, String bone, double[] from, int links, double far, Mat[] cloth) {
      double[] p = from;
      for (int i = 0; i < links; i++) {
         if (i == links / 2) {
            s.bone(bone + "2", bone, p);
         }
         double[] q = v(p[0] + .8 * Math.sin(i * 1.4), p[1] - .7 + .9 * Math.cos(i * 1.1), p[2] - far);
         s.limb(p, q, .5, LINE);
         s.bar(v(q[0] - 1.9, q[1], q[2]), v(q[0] + 1.9, q[1], q[2]), v(0, 1, 0), 1.7, .6, cloth[i % cloth.length]);
         p = q;
      }
   }

   private static void sailhare(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("body", "root", v(0, 11, -4));
      s.limb(v(0, 12, -9), v(0, 13.4, 5), 10, FUR);
      s.box(-5.6, 8, -10.6, 5.6, 17.6, -2, FUR);
      s.box(-4.4, 7.4, -3, 4.4, 10, 7, FURL);
      s.box(-3.8, 8.6, 4.4, 3.8, 16.6, 8.4, FURL);
      // a harness of sailcloth he has slipped
      s.box(-5.4, 7.2, .6, 5.4, 18.7, 2.4, RED);
      s.disc(v(0, 18.8, 1.5), v(0, 1, 0), 1.4, .8, 5, BRASS);
      s.bone("tail", "body", v(0, 15, -10));
      s.box(-2.4, 13.4, -13.6, 2.4, 18, -9.6, FURL);
      s.bone("head", "body", v(0, 16.4, 6.4));
      s.box(-3.8, 15.6, 5, 3.8, 23, 13, FUR);
      s.box(-2.5, 15.2, 11.6, 2.5, 19.4, 15.6, FURL);
      s.box(-.8, 18.6, 15.2, .8, 19.8, 16.2, DARK);
      s.box(-.9, 14.2, 14, .9, 15.8, 15.2, CLAW);
      for (int e = -1; e <= 1; e += 2) {
         s.bone("head", "body", v(0, 16.4, 6.4));
         s.box(e > 0 ? 3.4 : -4.1, 19, 9, e > 0 ? 4.1 : -3.4, 21.6, 11.4, INK);
         s.box(e > 0 ? 3.9 : -4.3, 20.4, 9.6, e > 0 ? 4.3 : -3.9, 21.2, 10.4, WHI);
         for (int k = 0; k < 3; k++) {
            s.limb(v(e * 2.2, 17 + k * .5, 14.6), v(e * 6.4, 16.2 + k * 1.3, 13.4), .3, FURL);
         }
         String side = e < 0 ? "L" : "R";
         // ears cut like sails, with a spar up the back of each
         s.bone("ear" + side, "head", v(e * 2.2, 22.6, 7));
         for (int k = 0; k < 9; k++) {
            double w = k < 5 ? 1.5 + k * .62 : 4 - (k - 4) * .82, y = 22.4 + k * 2.4;
            s.box(e * 2.4 - (e > 0 ? .9 : w), y, 6.5 - k * .1, e * 2.4 + (e > 0 ? w : .9), y + 2.44, 7.1 - k * .1, k % 3 == 2 ? WHI : BLU);
         }
         s.limb(v(e * 2.4, 22, 6.5), v(e * 2.4, 45, 5.4), .9, FUR);
         String hind = "hind" + side;
         s.bone(hind, "body", v(e * 4.6, 12, -6));
         s.box(e * 5.2 - 2, 5, -10.4, e * 5.2 + 2, 14.6, -2.6, FUR);
         s.bone("foot" + side, hind, v(e * 5.2, 5.4, -8.6));
         s.limb(v(e * 5.2, 6, -8.6), v(e * 5.2, 1.6, -7.6), 2.4, FURD);
         s.box(e * 5.2 - 1.6, 0, -9.4, e * 5.2 + 1.6, 2.2, .8, FURL);
         String fore = "fore" + side;
         s.bone(fore, "body", v(e * 3, 9.4, 5.6));
         s.limb(v(e * 3, 10, 5.6), v(e * 3, 1, 6.6), 2.5, FUR);
         s.box(e * 3 - 1.4, 0, 5.2, e * 3 + 1.4, 1.8, 8.8, FURL);
      }
      s.bone("root", "", null);
   }

   private static void thistleback(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("body", "root", v(0, 9, 0));
      s.box(-9, 5, -13, 9, 17, 9, BADG);
      s.box(-7.4, 3.6, -11, 7.4, 6, 8, BADD);
      s.box(-7.6, 16, -11.6, 7.6, 20, 6, BADG);
      s.box(-6.4, 8, -15.4, 6.4, 16, -12.4, BADG);
      for (int i = 0; i < 38; i++) {
         double a = -1.15 + 2.3 * hash(i, 1, 271), z = -12.5 + 19 * hash(i, 2, 271), r = 9 + 3.4 * hash(i, 3, 271), x = Math.sin(a) * 8.6, y = 11 + Math.cos(a) * 8.6;
         double[] foot = v(x, y, z), n = norm(v(Math.sin(a) + .3 * (hash(i, 4, 271) - .5), Math.cos(a) + .2, -.42 + .3 * hash(i, 5, 271))), top = add(foot, n, r * .62);
         s.limb(foot, top, .8, STALK);
         if (i % 6 == 5) {
            // a dandelion clock: what he shakes off
            s.bone("clock" + i / 6, "body", top);
            for (int k = 0; k < 5; k++) {
               double q = k * 1.2566;
               s.disc(add(top, n, 1.4), norm(v(Math.cos(q), .5, Math.sin(q))), 2.1, .3, 4, CLOCK);
            }
            s.bone("body", "root", v(0, 9, 0));
         } else {
            s.disc(add(top, n, .5), n, 1.5, 1.8, 3, STALK);
            s.disc(add(top, n, 1.8), n, 1.7, 1.2, 3, THIS);
            for (int k = 0; k < 3; k++) {
               double q = k * 2.094 + i;
               s.shard(add(top, n, 1.8), add(add(top, n, 4.2), v(Math.cos(q), 0, Math.sin(q)), 1.3), .8, THIS);
            }
            s.shard(foot, add(add(foot, n, 3), v(Math.cos(i), .2, Math.sin(i)), 2.6), 1.1, STALK);
         }
      }
      s.bone("head", "body", v(0, 11, 8));
      s.box(-5.4, 6, 7, 5.4, 15, 14, WHI);
      s.box(-3.2, 5.4, 13, 3.2, 10.6, 19, WHI);
      for (int e = -1; e <= 1; e += 2) {
         s.bone("head", "body", v(0, 11, 8));
         s.box(e > 0 ? 1.7 : -4.3, 10, 7.4, e > 0 ? 4.3 : -1.7, 15.3, 14.4, BADD);
         s.box(e > 0 ? 1.4 : -3.4, 9, 13, e > 0 ? 3.4 : -1.4, 10.9, 17, BADD);
         s.disc(v(e * 3.2, 12.4, 14.5), v(0, 0, 1), .9, .4, 4, ORA);
         s.box(e > 0 ? 4 : -7, 13, 7.6, e > 0 ? 7 : -4, 17, 10, BADG);
         s.shard(v(e * 2.4, 6.4, 18), v(e * 3.2, 9.8, 19.4), 1, CLAW);
         for (int k = 0; k < 2; k++) {
            String leg = (k == 0 ? "fore" : "hind") + (e < 0 ? "L" : "R");
            double z = k == 0 ? 5 : -9;
            s.bone(leg, "body", v(e * 6.4, 8, z));
            s.box(e * 6.4 - 2.6, .8, z - 2.8, e * 6.4 + 2.6, 8.6, z + 2.8, BADD);
            s.box(e * 6.4 - 2.8, 0, z - 2.6, e * 6.4 + 2.8, 2, z + 4, BADG);
            for (int c = -1; c <= 1; c++) {
               s.shard(v(e * 6.4 + c * 1.8, 1, z + 3.6), v(e * 6.4 + c * 1.9, .3, z + 6.4), .9, CLAW);
            }
         }
      }
      s.bone("head", "body", v(0, 11, 8));
      s.box(-1.5, 8.6, 18.4, 1.5, 10.9, 19.8, INK);
      s.bone("jaw", "head", v(0, 6.4, 11));
      s.box(-2.8, 3.8, 11, 2.8, 5.6, 18, BADG);
      s.bone("root", "", null);
   }

   // ================================================================ what flies and lands

   /** A sheet of paper folded to a dart: its nose is at the ground, and it has come from behind and above. */
   private static void dart(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("dart", "root", v(0, 0, 0));
      double[] nose = v(0, 0, 0), tail = v(0, 17, -15), d = norm(sub(tail, nose));
      for (int e = -1; e <= 1; e += 2) {
         for (int k = 0; k < 5; k++) {
            double w = 1 + k * 1.7;
            double[] a = add(nose, d, k * 4.4), b = add(nose, d, k * 4.4 + 4.6);
            s.bar(v(a[0] + e * w * .5, a[1] + w * .22, a[2] + w * .22), v(b[0] + e * w * .5, b[1] + w * .22, b[2] + w * .22), v(1, 0, 0), w, .5, k % 2 == 0 ? WHI : e > 0 ? RED : BLU);
         }
      }
      s.limb(v(0, -.6, .2), v(tail[0], tail[1] - 2, tail[2] - 1), 1.3, WHI);
      s.shard(add(nose, d, 1.5), v(0, -3, 2.4), 1.4, KNIFE);
      s.bone("root", "", null);
   }

   private static double[] sub(double[] a, double[] b) {
      return Sculpt.sub(a, b);
   }

   /** The seed heads a Thistleback shakes off: they float down together. */
   private static void down(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      for (int i = 0; i < 6; i++) {
         double a = i * 1.047, r = i == 0 ? 0 : 9 + 5 * hash(i, 1, 281), x = Math.cos(a) * r, z = Math.sin(a) * r, y = 1 + 5 * hash(i, 2, 281);
         s.bone("seed" + i, "root", v(x, y, z));
         s.limb(v(x, y, z), v(x, y + 6, z), .5, STALK);
         s.shard(v(x, y + 2, z), v(x, y - 1.6, z), 1.2, DARK);
         for (int k = 0; k < 6; k++) {
            double q = k * 1.047;
            s.limb(v(x, y + 6, z), v(x + Math.cos(q) * 3.6, y + 8.6, z + Math.sin(q) * 3.6), .5, CLOCK);
            s.box(x + Math.cos(q) * 3.6 - .6, y + 8.2, z + Math.sin(q) * 3.6 - .6, x + Math.cos(q) * 3.6 + .6, y + 9.2, z + Math.sin(q) * 3.6 + .6, CLOCK);
         }
      }
      s.bone("root", "", null);
   }

   /** The plain white kite that a child drew a face on. */
   private static void unflown(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("kite", "root", v(0, 0, 0));
      for (int k = 0; k < 9; k++) {
         double y = -9 + k * 2.4, m = y + 1.2, w = m > 3.4 ? (12.8 - m) / 9.4 * 8 : (m + 9) / 12.4 * 8;
         s.box(-w, y, -.4, w, y + 2.42, .4, WHI);
      }
      s.limb(v(0, -9.6, -.7), v(0, 13, -.7), .8, BAMB);
      s.limb(v(-8.4, 3.4, -.7), v(8.4, 3.4, -.7), .8, BAMB);
      for (int e = -1; e <= 1; e += 2) {
         s.box(e * 2.4 - .6, 4.6, .3, e * 2.4 + .6, 7, .7, INK);
         s.disc(v(e * 4.4, 2.6, .4), v(0, 0, 1), 1, .4, 5, ORA);
      }
      double[][] smile = {{-3, 2}, {-1.6, .4}, {0, -.2}, {1.6, .4}, {3, 2}};
      for (int k = 0; k + 1 < smile.length; k++) {
         s.limb(v(smile[k][0], smile[k][1], .5), v(smile[k + 1][0], smile[k + 1][1], .5), .7, INK);
      }
      s.bone("tail", "kite", v(0, -9, 0));
      double[] p = v(0, -9, 0);
      for (int i = 0; i < 7; i++) {
         double[] q = v(1.6 * Math.sin(i * 1.3), -9 - (i + 1) * 3.2, -i * .8);
         s.limb(p, q, .5, LINE);
         s.bar(v(q[0] - 1.7, q[1], q[2]), v(q[0] + 1.7, q[1], q[2]), v(0, 1, 0), 1.5, .6, i % 2 == 0 ? BLU : YEL);
         p = q;
      }
      s.bone("root", "", null);
   }

   // ================================================================ the Kitemaker: sixty units to the crown of his hat

   private static void maker(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("hips", "root", v(0, 26, 0));
      for (int e = -1; e <= 1; e += 2) {
         String side = e < 0 ? "L" : "R";
         s.bone("leg" + side, "hips", v(e * 2.6, 26, 0));
         double[] hip = v(e * 2.6, 26, 0), knee = v(e * 3.6, 14.4, .4), foot = v(e * 4, 2.4, 0);
         s.limb(hip, knee, 4.2, NAVY);
         s.box(e * 3.6 - 2.5, 13.4, -2, e * 3.6 + 2.5, 17, 2.8, NAVY);
         s.bone("shin" + side, "leg" + side, knee);
         s.disc(knee, v(1, 0, 0), 2.3, 3.4, 5, LEATH);
         s.limb(knee, foot, 2.5, WHI);
         for (int k = 0; k < 5; k++) {
            double[] p = Sculpt.mix(knee, foot, .16 + k * .19);
            s.disc(p, sub(foot, knee), 1.75, .7, 4, k % 2 == 0 ? RED : LEATH);
         }
         s.box(foot[0] - 2, 0, -2, foot[0] + 2, 3.4, 4.6, LEATH);
         s.box(foot[0] - 2.15, 0, -2.2, foot[0] + 2.15, .9, 4.9, DARK);
         s.box(foot[0] - 1.2, 1.4, 4.4, foot[0] + 1.2, 3.4, 6, LEATH);
      }
      // belt, reel, scissors
      s.bone("body", "hips", v(0, 26, 0));
      s.box(-5, 25, -3.4, 5, 27.6, 4, LEATH);
      s.box(-1.4, 24.8, 3.8, 1.4, 27.8, 4.9, BRASS);
      s.disc(v(-4, 23.4, 4), v(1, 0, .4), 2, 2, 6, YEL);
      s.disc(v(-4, 23.4, 4), v(1, 0, .4), 2.5, .6, 6, BAMB);
      s.limb(v(3.6, 25, 4), v(4, 19.6, 4.6), 1, BAMB);
      for (int e = -1; e <= 1; e += 2) {
         s.ring(v(1.6 + e * .8, 22.4, 4.8), v(0, 0, 1), .8, .4, .5, 6, BRASS, 0);
         s.limb(v(1.6 + e * .6, 21.8, 4.8), v(1.6 - e * .5, 18.4, 4.8), .6, KNIFE);
      }
      // the coat
      s.box(-4.6, 25, -3, 4.6, 43, 3, BLU);
      s.box(-3.4, 26, 2.8, 3.4, 42.6, 3.7, WHI);
      s.box(-5, 38, -3.4, 5, 43.6, 3.3, BLU);
      for (int e = -1; e <= 1; e += 2) {
         s.bar(v(e * 3.2, 43.4, 3.6), v(e * 2.6, 26, 4), v(1, 0, 0), 2.6, 1, RED);
         for (int k = 0; k < 3; k++) {
            s.box(e * 2.9 - .5, 30 + k * 4, 4, e * 2.9 + .5, 31 + k * 4, 4.9, BRASS);
         }
      }
      // its tails hang down; the art lets the wind have them
      for (int i = 0; i < TAILS; i++) {
         double a = Math.PI * (1.04 + .92 * i / (TAILS - 1)), x = Math.cos(a) * 4.9, z = Math.sin(a) * 3.5;
         double[] side = norm(v(-Math.sin(a) * 4.9, 0, Math.cos(a) * 3.5));
         s.bone("tail" + i, "body", v(x, 27, z));
         s.bar(v(x, 27.4, z), v(x * 1.12, 21.6, z * 1.12), side, 3, .7, gay(i * 5 + 2));
         s.bone("end" + i, "tail" + i, v(x * 1.12, 21.8, z * 1.12));
         s.bar(v(x * 1.12, 22, z * 1.12), v(x * 1.24, 16.4, z * 1.24), side, 2.7, .65, gay(i * 5 + 4));
         s.bar(v(x * 1.24, 16.6, z * 1.24), v(x * 1.32, 11.6 + 1.4 * (i & 1), z * 1.32), side, 2.3, .6, gay(i * 5 + 1));
      }
      // arms: they hang; rolled sleeves, big brown hands
      for (int e = -1; e <= 1; e += 2) {
         String side = e < 0 ? "L" : "R";
         double[] sh = v(e * 6.2, 41.6, 0), el = v(e * 7.2, 32, -.4), wr = v(e * 7.4, 23, .6);
         s.bone("arm" + side, "body", sh);
         s.disc(sh, v(1, 0, 0), 2.6, 3, 5, BLU);
         s.limb(sh, el, 4, BLU);
         s.bone("fore" + side, "arm" + side, el);
         s.disc(v(el[0], el[1] - .6, el[2]), v(0, 1, 0), 2.5, 2, 5, RED);
         s.limb(el, wr, 2.6, SKIN);
         s.bone("hand" + side, "fore" + side, wr);
         s.box(wr[0] - 1.6, wr[1] - 3.2, wr[2] - 1.5, wr[0] + 1.6, wr[1] + .4, wr[2] + 1.6, SKIN);
         for (int k = 0; k < 3; k++) {
            s.limb(v(wr[0] - 1.1 + k * 1.1, wr[1] - 3, wr[2] + .6), v(wr[0] - 1.1 + k * 1.1, wr[1] - 5, wr[2] + 1.4), .9, SKIN);
         }
         s.limb(v(wr[0] - e * 1.4, wr[1] - 1, wr[2] + 1), v(wr[0] - e * 2, wr[1] - 3.4, wr[2] + 2.2), .9, SKIN);
      }
      // the spar, through his left hand, straight up and down
      double hx = -7.4, hy = 20.6, hz = 1.4;
      s.bone("spar", "handL", v(hx, hy, hz));
      s.limb(v(hx, hy - 20, hz), v(hx, hy + 36, hz), 1.5, BAMB);
      for (int k = 0; k < 8; k++) {
         s.disc(v(hx, hy - 16 + k * 7, hz), v(0, 1, 0), 1.05, .5, 4, BAMK);
      }
      s.disc(v(hx, hy + 35, hz), v(0, 1, 0), 1.4, 2.4, 5, RED);
      s.box(hx - .5, hy + 36, hz - 1.4, hx + .5, hy + 43, hz + 1.6, KNIFE);
      s.shard(v(hx, hy + 42.6, hz + .2), v(hx, hy + 50, hz + 2.8), 1.8, KNIFE);
      s.bone("pennon", "spar", v(hx, hy + 34, hz));
      for (int r = 0; r < 3; r++) {
         double[] p = v(hx, hy + 34 - r * .9, hz);
         for (int k = 0; k < 6; k++) {
            double[] q = v(p[0] + .5 * Math.sin(k + r), p[1] - .3 + 1.1 * Math.sin(k * 1.2 + r * 2), p[2] + 2.6);
            s.bar(p, q, v(0, 1, 0), 1.2, .4, r == 0 ? RED : r == 1 ? YEL : WHI);
            p = q;
         }
      }
      // scarf and its end
      s.bone("scarf", "body", v(0, 44, 0));
      s.disc(v(0, 44, 0), v(0, 1, 0), 4.4, 2.4, 6, YEL);
      s.bone("scarfend", "body", v(0, 44.4, -2.6));
      double[] sc = v(0, 44.4, -1.6);
      for (int k = 0; k < 7; k++) {
         double[] q = v(sc[0] + .3 * Math.sin(k), sc[1] + .5 * Math.cos(k * .9), sc[2] + 2.8);
         s.bar(sc, q, v(0, 1, 0), 2.6, .7, k % 2 == 0 ? YEL : ORA);
         sc = q;
      }
      head(s);
      great(s);
      s.bone("root", "", null);
   }

   private static void head(SculptProps s) {
      s.bone("head", "body", v(0, 44.6, 0));
      s.box(-3.7, 45, -3.4, 3.7, 53, 3.4, SKIN);
      s.box(-4, 46.6, -3.8, 4, 52, 1, BEARD);
      s.box(-1, 47.8, 3.2, 1, 50, 5.4, SKIN);
      s.box(-1.3, 47.6, 3.6, 1.3, 48.6, 5.8, SKIN);
      s.box(-4, 49.8, -3.9, 4, 51.2, 3.6, LEATH);
      s.box(-1.7, 45.7, 3.3, 1.7, 46.4, 3.7, DARK);
      for (int e = -1; e <= 1; e += 2) {
         s.disc(v(e * 1.95, 50.6, 3.7), v(0, 0, 1), 1.75, 1, 6, BRASS);
         s.disc(v(e * 1.95, 50.6, 4.2), v(0, 0, 1), 1.25, .7, 6, LENS);
         s.box(e * 1.95 - 1.5, 52.4, 3.3, e * 1.95 + 1.5, 53.1, 4.2, BEARD);
         // a moustache the wind takes hold of
         s.bone("stache" + (e < 0 ? "L" : "R"), "head", v(e * .5, 47.3, 4.4));
         double[] m = v(e * .5, 47.3, 4.4);
         for (int k = 0; k < 5; k++) {
            double[] q = v(m[0] + e * 1.7, m[1] - .9 + .24 * k, m[2] - .1);
            s.limb(m, q, 1.8 - k * .24, BEARD);
            m = q;
         }
         s.bone("head", "body", v(0, 44.6, 0));
      }
      s.bone("beard", "head", v(0, 45.6, 2.6));
      for (int k = 0; k < 4; k++) {
         double x = -2 + k * 1.33;
         s.limb(v(x, 46.2, 2.8), v(x * .9, 42.4 - (k % 3 == 0 ? 0 : 1), 4), 1.7, BEARD);
         s.limb(v(x * .9, 42.6 - (k % 3 == 0 ? 0 : 1), 4), v(x * .5, 39.6 - (k % 3 == 0 ? 0 : 1.4), 4.4), 1.2, BEARD);
      }
      s.bone("hat", "head", v(0, 52.6, 0));
      double[] n = v(-.1, 1, -.06);
      s.disc(v(0, 53.4, 0), n, 9, .8, 11, STRAW);
      s.disc(v(0, 54.2, 0), n, 6.6, 1.1, 9, STRAW);
      s.disc(v(0, 55.4, 0), n, 4.3, 1.8, 8, STRAW);
      s.disc(v(-.2, 57.2, -.1), n, 2.4, 2, 6, STRAW);
      s.ring(v(0, 55.2, 0), n, 4.5, .5, 1.3, 14, RED, 0);
      s.ring(v(0, 53.4, 0), n, 8.9, .5, .9, 22, BAMK, 0);
   }

   /** What he is proudest of. Its two halves fold on the spine; its middle is where it is fastened to his back. */
   private static void great(SculptProps s) {
      double cy = 42, z = -5.4;
      s.bone("great", "body", v(0, cy, z));
      s.limb(v(0, cy - 40, z + .8), v(0, cy + 34, z + .8), 1.5, BAMB);
      s.disc(v(0, cy + 14, z + .6), v(0, 0, 1), 7.4, .7, 10, WHI);
      s.disc(v(0, cy + 14, z + 1), v(0, 0, 1), 5.4, .7, 9, ORA);
      s.disc(v(0, cy + 14, z - 1), v(0, 0, 1), 6.4, .7, 9, ORA);
      for (int k = 0; k < 14; k++) {
         double a = Math.PI * 2 * k / 14;
         s.limb(v(Math.cos(a) * 8.4, cy + 14 + Math.sin(a) * 8.4, z + .6), v(Math.cos(a) * 11.2, cy + 14 + Math.sin(a) * 11.2, z + .6), 1.2, WHI);
      }
      for (int e = -1; e <= 1; e += 2) {
         String side = e < 0 ? "L" : "R";
         s.bone("wing" + side, "great", v(0, cy, z));
         for (int i = 0; i < 24; i++) {
            double h0 = -39 + i * 3, m = h0 + 1.5, w = m > 7 ? (33 - m) / 26 * 36 : (m + 39) / 46 * 36, back = -.0016 * w * w;
            if (w <= .6) {
               continue;
            }
            Mat c = (m > 7) == (e > 0) ? RED : YEL;
            s.bar(v(e * w * .25, cy + h0, z), v(e * w * .25, cy + h0 + 3.05, z), v(1, 0, 0), w * .5, .6, c);
            s.bar(v(e * w * .74, cy + h0, z + back * .6), v(e * w * .74, cy + h0 + 3.05, z + back * .6), v(1, 0, e * .1), w * .5, .6, c);
            s.bar(v(e * (w - .8), cy + h0, z + back), v(e * (w - .8), cy + h0 + 3.05, z + back), v(1, 0, 0), 1.9, .9, NAVY);
         }
         s.limb(v(0, cy + 7, z + .9), v(e * 37, cy + 7, z - 1.4), 1.4, BAMB);
         s.bone("stream" + side, "wing" + side, v(e * 36, cy + 6, z - 1.6));
         double[] p = v(e * 36, cy + 6, z - 1.6);
         for (int k = 0; k < 8; k++) {
            double[] q = v(p[0], p[1] - .5 + 1.5 * Math.sin(k + e), p[2] + 3.4);
            s.bar(p, q, v(0, 1, 0), 2.4, .5, gay(k * 5 + e + 1));
            p = q;
         }
      }
   }
}
