package com.sololeveling;

import static com.sololeveling.Sculpt.cross;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.sub;
import static com.sololeveling.Sculpt.v;

/**
 * What blocks cannot show in gate a4: everything that goes up past the tower, the storeys that hang over it, cloth that
 * hangs towards heaven, the land at the end, and his drawing lines. In blocks; the creatures are in {@link GateA4Bodies}.
 */
final class GateA4Shapes {
   static final Sculpt.Mat RBRICK = mat(Sculpt.BRICK, 0, .06, 0x96604c, 0x8a5545, 0xa26c56, 0x7e4c3e), TRIM = mat(Sculpt.BRICK, 0, .1, 0x9a968e, 0x8d8981, 0xa8a49b), FLOORW = mat(Sculpt.PLANK, 0, .15, 0x6b4a30, 0x5e4029, 0x785538),
      LATH = mat(Sculpt.PLANK, 0, .1, 0xb08a58, 0xa37e4d, 0xbd9765), VERDI = mat(Sculpt.METAL, 0, .5, 0x5aa58c, 0x4e967f, 0x68b39a), VERDID = mat(Sculpt.METAL, 0, .4, 0x3f7f6c, 0x38735f), LINE = mat(Sculpt.CLOTH, .1, .1, 0x3f69a8, 0x3a619c),
      CLOUD = mat(Sculpt.CLOTH, .34, 0, 0xf6f8fc, 0xf0f4fa, 0xfcfcff), STREAK = mat(Sculpt.GLOW, .95, 0, 0xeef6ff), DRAWN = mat(Sculpt.GLOW, 2.6, 0, 0x6fd0ff), LITW = mat(Sculpt.GLOW, 3.2, 0, 0xffd48a), HOT = mat(Sculpt.GLOW, 6, 0, 0xfff0c8),
      BLUEP = mat(Sculpt.CLOTH, .06, .05, 0x2c5c9e, 0x275391, 0x3366ac), BLUED = mat(Sculpt.CLOTH, .03, .05, 0x1f4680, 0x1a3d72), WHITEL = mat(Sculpt.CLOTH, .3, 0, 0xdcebfa), PAPERW = mat(Sculpt.CLOTH, .12, .05, 0xf2efe4, 0xe7e3d6, 0xf8f6ee),
      INKC = mat(Sculpt.CLOTH, 0, .1, 0x1b2233, 0x161c2b, 0x222a3e), BRASSB = mat(Sculpt.METAL, 0, .9, 0xc49a48, 0xb28a3e, 0xd6ad5a), NIB = mat(Sculpt.METAL, 0, 1, 0xd8dce4, 0xc6cbd4), RULER = mat(Sculpt.PLANK, 0, .3, 0xc89a5c, 0xbb8d50, 0xd4a86a),
      MODEL = mat(Sculpt.BRICK, .18, .2, 0xf4efe4, 0xeae4d6, 0xfbf8f0), REDC = mat(Sculpt.CLOTH, 0, .04, 0x9a2f33, 0x8a282d, 0xaa383b), REDD = mat(Sculpt.CLOTH, 0, .04, 0x6f1f26, 0x621a21), DARKW = mat(Sculpt.PLANK, 0, .1, 0x3f2a1a, 0x352314, 0x4a3220),
      ROPE = mat(Sculpt.CLOTH, 0, .02, 0xa08a62, 0x8f7a54), IRONB = mat(Sculpt.METAL, 0, .5, 0x4c4f57, 0x43464d, 0x585b64), WATER = mat(Sculpt.CRYSTAL, .3, .6, 0x9fdcf0, 0xc4ecf8, 0x7cc8e6), STONEC = mat(Sculpt.ROCK, 0, .1, 0x8f8d88, 0x827f7a, 0x9c9a95);
   private static final Sculpt.Mat MEAD = mat(Sculpt.CLOTH, 0, 0, 0x6f9c45, 0x659140, 0x7aa84d, 0x5f8a3b), MEADL = mat(Sculpt.CLOTH, 0, 0, 0x8cb255, 0x83a94e, 0x98bd60), WHEAT = mat(Sculpt.PLANK, 0, 0, 0xc9ab58, 0xbc9e4e, 0xd4b765), EARTH = mat(Sculpt.PLANK, 0, 0, 0x85653f, 0x795b38, 0x917048),
      WOOD = mat(Sculpt.ROCK, 0, 0, 0x3b6632, 0x345b2c, 0x44723a, 0x2e5226), RIVER = mat(Sculpt.CLOTH, .2, .6, 0x79b4d8, 0x8cc2e2, 0x6aa8cf), ROADM = mat(Sculpt.CLOTH, 0, 0, 0xcabb95, 0xbfb08a), TRUNK = mat(Sculpt.PLANK, 0, 0, 0x5b4128, 0x4f3822);

   /** How many there are of everything that goes past. */
   static final int CLOUDS = 16, SMALL = 110, AIR = 46, STOREYS = 9, DROPS = 12;
   /** The storeys: x, y, z, how it leans, which way, radius, height. The first three and the roof are the tower itself. */
   static final double[][] STOREY = {{6, 44, -60, 7, 1.0, 20, 15}, {-4, 74, -66, 9, 3.4, 17.5, 14}, {8, 101, -72, 12, 5.4, 15, 12}, {-108, 18, -58, 10, 2, 13, 11}, {112, 34, -44, 14, .6, 12, 12}, {-84, 66, -118, 24, 4, 14, 13},
      {86, 84, -124, 20, 2.2, 13, 12}, {-44, -72, -34, 12, 1, 16, 12}, {58, -64, -76, 9, 5, 15, 12}};
   static final double[] ROOF = {2, 124, -78};

   private GateA4Shapes() {
   }

   static void shape(String name, SculptProps s) {
      switch (name) {
         case "hall" -> hall(s);
         case "piece" -> {
            // its art draws the blocks themselves
            s.blocksAt(0, 0, 0, 0);
            s.bone("dot", "root", v(0, 0, 0));
            s.box(-.02, 0, -.02, .02, .04, .02, TRIM);
         }
         case "lines" -> lines(s);
         case "bob" -> {
            s.blocksAt(0, 0, 0, 0);
            s.bone("bob", "root", v(0, 0, 0));
            s.disc(v(0, 1.9, 0), v(0, 1, 0), .5, .4, 6, BRASSB);
            s.disc(v(0, 1.35, 0), v(0, 1, 0), .8, .9, 7, BRASSB);
            s.shard(v(0, 1.0, 0), v(0, -.7, 0), 1.0, BRASSB);
            s.limb(v(0, 2, 0), v(0, 46, 0), .09, WHITEL);
         }
         case "safe" -> safe(s);
         case "anchor" -> anchor(s);
         case "drawing" -> drawing(s);
         case "model" -> {
            s.at(0, -.2, 0, 0, 1.25);
            s.bone("model", "root", v(0, 0, 0));
            GateA4Bodies.tower(s, 0, false, "model");
         }
         default -> GateA4Bodies.carve(name, s);
      }
   }

   // ================================================================ the hall

   private static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < STOREYS; i++) {
         double[] q = STOREY[i];
         s.bone("st" + i, "root", v(q[0], q[1], q[2]));
         storey(s, q, 3 + i * 5);
      }
      roof(s);
      for (int i = 0; i < CLOUDS; i++) {
         s.bone("cl" + i, "root", v(0, 0, 0));
         puff(s, 14 + 14 * hash(i, 4, 71), i);
      }
      for (int i = 0; i < SMALL; i++) {
         s.bone("sm" + i, "root", v(0, 0, 0));
         small(s, i);
      }
      for (int i = 0; i < AIR; i++) {
         s.bone("air" + i, "root", v(0, 0, 0));
         double l = 1.6 + 3.4 * hash(i, 4, 61);
         s.box(-.02, -l, -.02, .02, l, .02, STREAK);
      }
      plan(s);
      for (int arr = 0; arr < 2; arr++) {
         cloth(s, arr);
      }
      land(s);
      hills(s);
      for (int i = 0; i < 14; i++) {
         // what went up comes down again, slowly
         s.bone("down" + i, "root", v(0, 0, 0));
         s.box(-.3, -.01, -.22, .3, .01, .22, i % 4 == 0 ? BLUEP : PAPERW);
      }
   }

   /** One storey of the tower torn out: a broken ring of wall with lit windows, a floor, beam ends. */
   private static void storey(SculptProps s, double[] q, int seed) {
      double r = q[5];
      int high = (int)q[6], n = (int)(r * 2.1) / 6 * 6;
      for (int k = 0; k < n; k++) {
         double a = Math.PI * 2 * k / n, c = Math.cos(a), z = Math.sin(a), wide = 2 * Math.PI * r / n * 1.04, torn = high * (.45 + .75 * noise(k / 4.0, seed)), foot = -2 - 5 * noise(k / 2.0, seed + 9);
         double[] side = v(-z, 0, c);
         boolean window = k % 6 == 3 || k % 6 == 4;
         for (double j = foot; j < torn; ) {
            double to = j < 0 ? 0 : j < 1 ? 1 : window && j < 9 ? 9 : j < high - 3 ? Math.min(torn, high - 3) : j < high - 2 ? high - 2 : torn;
            to = Math.min(Math.max(to, j + .4), Math.max(torn, 1));
            if (window && j >= 1 && j < 9) {
               if (hash(k, 4, seed) > .3) {
                  s.bar(at(q, c * (r - .5), j + .6, z * (r - .5)), at(q, c * (r - .5), to - .3, z * (r - .5)), side, wide * .82, .2, LITW);
                  s.bar(at(q, c * r, j + .3, z * r), at(q, c * r, to, z * r), side, .3, .6, TRIM);
                  s.bar(at(q, c * r, 4.6, z * r), at(q, c * r, 5, z * r), side, wide, .6, TRIM);
               }
            } else {
               boolean band = j >= 0 && j < 1 || j >= high - 3 && j < high - 2;
               s.bar(at(q, c * (r + (band ? .35 : 0)), j, z * (r + (band ? .35 : 0))), at(q, c * (r + (band ? .35 : 0)), to + .02, z * (r + (band ? .35 : 0))), side, wide, 1.6, band || k % 6 == 2 || k % 6 == 5 ? TRIM : RBRICK);
            }
            j = to;
         }
      }
      s.disc(at(q, 0, 0, 0), v(0, 1, 0), r - .5, 1.2, 12, FLOORW);
      s.disc(at(q, 0, -1.1, 0), v(0, 1, 0), r - 2, 1.1, 10, TRIM);
      for (int k = 0; k < 14; k++) {
         double a = hash(k, seed, 3) * 6.28, d = r * (.3 + .6 * hash(k, seed, 4));
         s.limb(at(q, Math.cos(a) * d, -1, Math.sin(a) * d), at(q, Math.cos(a) * d * 1.1, -4 - 8 * hash(k, seed, 5), Math.sin(a) * d * 1.1), .7 + .6 * hash(k, seed, 6), k % 3 == 0 ? TRIM : FLOORW);
      }
   }

   private static double[] at(double[] q, double x, double y, double z) {
      return v(q[0] + x, q[1] + y, q[2] + z);
   }

   private static double noise(double x, int seed) {
      int i = (int)Math.floor(x);
      double t = x - i;
      t = t * t * (3 - 2 * t);
      return hash(i, seed, 1) * (1 - t) + hash(i + 1, seed, 1) * t;
   }

   private static void roof(SculptProps s) {
      s.bone("roof", "root", v(ROOF[0], ROOF[1], ROOF[2]));
      for (int i = 0; i < 24; i++) {
         double t = i / 24.0, r = 14.5 * Math.pow(1 - t, 1.15) + .5;
         s.disc(at(ROOF, 0, i * 2.05, 0), v(0, 1, 0), r + (i % 5 == 0 ? .7 : 0), 2.1, i < 14 ? 9 : 6, i % 5 == 0 ? VERDID : VERDI);
      }
      s.limb(at(ROOF, 0, 48, 0), at(ROOF, 0, 57, 0), .5, BRASSB);
      s.disc(at(ROOF, 0, 52, 0), v(0, 1, 0), 1.2, 1.6, 6, BRASSB);
   }

   private static void puff(SculptProps s, double size, int seed) {
      for (int i = 0; i < 24; i++) {
         double a = hash(i, seed, 1) * 6.28, q = size * Math.sqrt(hash(i, seed, 2)), h = size * .34 * (1.15 - q / size) * (.5 + hash(i, seed, 3)), w = size * (.17 + .2 * hash(i, seed, 4)), x = Math.cos(a) * q * 1.5, z = Math.sin(a) * q;
         s.box(x - w, -h * .45, z - w, x + w, h, z + w, CLOUD);
      }
   }

   private static void small(SculptProps s, int i) {
      double f = 1 + .9 * hash(i, 4, 51);
      if (i == 7) {
         // a chair
         s.box(-.4, 0, -.4, .4, .1, .4, DARKW);
         s.box(-.4, .1, -.4, .4, 1, -.3, FLOORW);
         for (int k = 0; k < 4; k++) {
            s.box(k % 2 * .7 - .4, -.7, k / 2 * .7 - .4, k % 2 * .7 - .28, 0, k / 2 * .7 - .28, DARKW);
         }
      } else if (i == 19) {
         // a hat
         s.disc(v(0, 0, 0), v(0, 1, 0), .5, .06, 6, INKC);
         s.disc(v(0, .25, 0), v(0, 1, 0), .3, .5, 5, INKC);
         s.ring(v(0, .08, 0), v(0, 1, 0), .31, .04, .1, 8, REDC, 0);
      } else {
         switch (i % 8) {
            case 0, 1, 4 -> {
               // a sheet, a little curled
               s.bar(v(-.36 * f, 0, 0), v(0, .07 * f, 0), v(0, 0, 1), .5 * f, .02, PAPERW);
               s.bar(v(0, .07 * f, 0), v(.36 * f, 0, 0), v(0, 0, 1), .5 * f, .02, PAPERW);
            }
            case 2 -> {
               s.bar(v(-.5 * f, 0, 0), v(0, .1 * f, 0), v(0, 0, 1), .7 * f, .02, BLUEP);
               s.bar(v(0, .1 * f, 0), v(.5 * f, 0, 0), v(0, 0, 1), .7 * f, .02, BLUEP);
               s.bar(v(-.36 * f, .06 * f, 0), v(-.05, .12 * f, 0), v(0, 0, 1), .06, .03, WHITEL);
            }
            case 3 -> {
               // a book, open
               s.bar(v(0, 0, 0), v(.3 * f, .16 * f, 0), v(0, 0, 1), .42 * f, .07, PAPERW);
               s.bar(v(0, 0, 0), v(-.3 * f, .16 * f, 0), v(0, 0, 1), .42 * f, .07, PAPERW);
               s.bar(v(0, -.04, 0), v(.32 * f, .13 * f, 0), v(0, 0, 1), .46 * f, .03, i % 3 == 0 ? REDC : INKC);
               s.bar(v(0, -.04, 0), v(-.32 * f, .13 * f, 0), v(0, 0, 1), .46 * f, .03, i % 3 == 0 ? REDC : INKC);
            }
            case 5 -> s.box(-.25 * f, -.04, -.35 * f, .25 * f, .04, .35 * f, i % 3 == 0 ? VERDID : VERDI);
            case 6 -> s.box(-.05, -.05, -.9 * f, .05, .05, .9 * f, LATH);
            default -> s.box(-.25, -.12, -.12, .25, .12, .12, RBRICK);
         }
      }
   }

   /** The tower as he drew it, laid out flat on the core: ink, not light, since nothing will stand on it. */
   private static void plan(SculptProps s) {
      s.bone("plan", "root", v(0, 0, 0));
      double y = .015;
      double[][] walls = {{4.6, 9.5, 4.2, 5.2}, {4.0, 4.6, 3.7, .2}, {3.5, -.4, 3.2, -4.4}, {3.0, -5.0, 2.7, -8.0}};
      for (double[] w : walls) {
         for (int d = -1; d <= 1; d += 2) {
            s.limb(v(d * w[0], y, w[1]), v(d * w[2], y, w[3]), .13, LINE);
            for (int k = 0; k < 2; k++) {
               double x = d * w[2] * (.3 + .4 * k), z0 = w[1] + (w[3] - w[1]) * .3, z1 = w[1] + (w[3] - w[1]) * .72;
               s.limb(v(x - .3, y, z0), v(x - .3, y, z1), .08, LINE);
               s.limb(v(x + .3, y, z0), v(x + .3, y, z1), .08, LINE);
               s.limb(v(x - .3, y, z1), v(x + .3, y, z1), .08, LINE);
            }
         }
         s.limb(v(-w[0] - .5, y, w[1]), v(w[0] + .5, y, w[1]), .13, LINE);
         s.limb(v(-w[2] - .5, y, w[3]), v(w[2] + .5, y, w[3]), .13, LINE);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(d * 3.4, y, -8.2), v(0, y, -11.8), .13, LINE);
      }
      s.limb(v(0, y, 11.6), v(0, y, -12), .06, LINE);
      // its measures at the side, and a round for its ground plan
      s.limb(v(7.4, y, 9.5), v(7.4, y, -11.8), .07, LINE);
      for (double z : new double[]{9.5, 5.2, .2, -4.4, -8, -11.8}) {
         s.limb(v(6.9, y, z), v(7.9, y, z), .07, LINE);
         s.limb(v(7.1, y, z + .3), v(7.7, y, z - .3), .1, LINE);
      }
      s.ring(v(-8, y, -3), v(0, 1, 0), 2.4, .12, .04, 20, LINE, 0);
      s.ring(v(-8, y, -3), v(0, 1, 0), 1.7, .07, .04, 18, LINE, 0);
      s.limb(v(-10.8, y, -3), v(-5.2, y, -3), .06, LINE);
      s.limb(v(-8, y, -5.8), v(-8, y, -.2), .06, LINE);
   }

   // ---------------------------------------------------------------- cloth and water, for either arrangement

   private static void cloth(SculptProps s, int arr) {
      String p = arr == 0 ? "a" : "b";
      double m = arr == 0 ? 1 : -1;
      // curtains at the Reading Room's windows: tied at the sill, blown up along the panes
      double cx = arr == 0 ? -48 : -52, cz = arr == 0 ? 40 : -18, open = Math.atan2(-cz, -cx);
      int n = 0;
      for (int bay = 0; bay < 12; bay++) {
         double mid = Math.toRadians(bay * 30 + 15);
         if (Math.abs(Math.IEEEremainder(mid - open, Math.PI * 2)) < 1.12) {
            continue;
         }
         for (int d = -1; d <= 1; d += 2) {
            double a = mid + d * Math.toRadians(7.4), x = (cx + Math.cos(a) * 13.9) * m, z = cz + Math.sin(a) * 13.9;
            double[] side = v(-Math.sin(a) * m, 0, Math.cos(a));
            s.bone(p + "cu" + n, "root", v(x, 5, z));
            s.bar(v(x, 5, z), v(x, 8.4, z), side, .9, .12, REDC);
            s.bar(v(x, 5.1, z), v(x, 5.4, z), side, .5, .2, BRASSB);
            s.bone(p + "cv" + n, p + "cu" + n, v(x, 8.4, z));
            s.bar(v(x, 8.4, z), v(x, 12, z), side, 1.15, .1, n % 3 == 0 ? REDD : REDC);
            s.bar(v(x, 11.8, z), v(x, 12.2, z), side, 1.15, .14, BRASSB);
            n++;
         }
      }
      // the bell, its rope standing straight up
      double bx = (arr == 0 ? 50 : 48) * m, by = arr == 0 ? 10 : 4, bz = arr == 0 ? 38 : -38;
      s.bone(p + "bell", "root", v(bx, by + 10, bz));
      double[][] bell = {{.5, 9.4, .8}, {1.0, 8.6, .9}, {1.4, 7.7, 1.0}, {1.6, 6.7, 1.1}, {1.9, 5.9, .7}, {2.3, 5.35, .5}};
      for (double[] b : bell) {
         s.disc(v(bx, by + b[1], bz), v(0, 1, 0), b[0], b[2], 7, BRASSB);
      }
      s.ring(v(bx, by + 7.3, bz), v(0, 1, 0), 1.62, .16, .2, 14, VERDID, 0);
      s.limb(v(bx, by + 5.4, bz), v(bx, by + 4.7, bz), .5, IRONB);
      s.bone(p + "rope", "root", v(bx + 2.6 * m, by + 10.5, bz));
      s.limb(v(bx + 2.6 * m, by + 10.5, bz), v(bx + 2.6 * m, by + 17.5, bz), .14, ROPE);
      s.disc(v(bx + 2.6 * m, by + 17.4, bz), v(0, 1, 0), .24, .7, 5, REDC);
      // long pennants on the Belfry's pillars and at the garden gate
      double[][] flags = arr == 0 ? new double[][]{{43, 13, 33.8}, {43, 13, 46.2}, {57, 13, 46.2}, {-3, 11, 79}, {3, 11, 79}} : new double[][]{{41, 7, -42.2}, {41, 7, -29.8}, {55, 7, -29.8}, {-3, 11, 79}, {3, 11, 79}};
      for (int k = 0; k < flags.length; k++) {
         double x = flags[k][0] * m, y = flags[k][1], z = flags[k][2], w = k < 3 ? 1.2 : .45, l = k < 3 ? 2.4 : 1.1;
         String was = "root";
         for (int j = 0; j < 3; j++) {
            String bone = p + "fl" + k + "" + j;
            s.bone(bone, was, v(x, y + j * l, z));
            s.box(x - w / 2 * (1 - j * .16), y + j * l, z - .05, x + w / 2 * (1 - j * .16), y + (j + 1) * l, z + .05, (k + j) % 2 == 0 ? BLUEP : BLUED);
            if (j < 2 && k < 3) {
               s.box(x - w * .3, y + j * l + .3, z - .08, x + w * .3, y + j * l + .5, z + .08, WHITEL);
            }
            was = bone;
         }
      }
      // the fountain: its water never comes back
      double fx = arr == 0 ? 0 : 48, fy = arr == 0 ? 3 : 6, fz = arr == 0 ? -62 : 40;
      s.bone(p + "jet", "root", v(fx, fy, fz));
      s.limb(v(fx, fy, fz), v(fx, fy + 9, fz), .5, WATER);
      s.limb(v(fx, fy + 6, fz), v(fx, fy + 19, fz), .3, WATER);
      s.limb(v(fx, fy + 16, fz), v(fx, fy + 30, fz), .14, WATER);
      for (int i = 0; i < DROPS; i++) {
         s.bone(p + "dr" + i, "root", v(fx, fy, fz));
         double w = .06 + .12 * hash(i, 2, 91);
         s.box(fx - w, fy - w * 2, fz - w, fx + w, fy + w * 2, fz + w, WATER);
      }
      s.bone(p + "falls", "root", v(fx, fy, fz));
      s.limb(v(fx, fy, fz), v(fx, fy + 1.6, fz), .3, WATER);
      for (int k = 0; k < 8; k++) {
         double a = Math.PI / 4 * k, c = Math.cos(a), q = Math.sin(a);
         double[] last = v(fx, fy + 1.6, fz);
         for (int j = 1; j <= 5; j++) {
            double t = j / 5.0;
            double[] to = v(fx + c * 2.5 * t, fy + 1.6 + 1.0 * t - 4.6 * t * t, fz + q * 2.5 * t);
            s.limb(last, to, .13, WATER);
            last = to;
         }
      }
      // the vane at the tip of the Fallen Spire, still turning
      double vx = (arr == 0 ? 31.6 : 60) * m, vy = arr == 0 ? 0 : 2, vz = arr == 0 ? -58.4 : -13;
      s.bone(p + "tip", "root", v(vx, vy, vz));
      double[] way = arr == 0 ? norm(v(-.32, .1, -.95)) : norm(v(-.47, .1, -.88)), end = v(vx + way[0] * 4.6, vy + way[1] * 4.6, vz + way[2] * 4.6);
      s.limb(v(vx, vy, vz), end, .28, BRASSB);
      s.disc(mix(v(vx, vy, vz), end, .3), way, .6, .9, 6, BRASSB);
      s.bone(p + "vane", p + "tip", mix(v(vx, vy, vz), end, .8));
      double[] c = mix(v(vx, vy, vz), end, .8), u = norm(cross(way, v(0, 1, 0)));
      s.bar(v(c[0] - u[0] * 1.6, c[1] - u[1] * 1.6, c[2] - u[2] * 1.6), v(c[0] + u[0] * 1.6, c[1] + u[1] * 1.6, c[2] + u[2] * 1.6), way, .12, .12, BRASSB);
      s.bar(v(c[0] - u[0] * 1.7, c[1], c[2] - u[2] * 1.7), v(c[0] - u[0] * .9, c[1], c[2] - u[2] * .9), v(0, 1, 0), .9, .08, VERDI);
      s.shard(v(c[0] + u[0] * 1.3, c[1], c[2] + u[2] * 1.3), v(c[0] + u[0] * 2.3, c[1], c[2] + u[2] * 2.3), .3, BRASSB);
   }

   // ---------------------------------------------------------------- the ground

   /** The land as one sees it from high up: fields, a river, woods, a road. Its top is at y 0. */
   private static void land(SculptProps s) {
      s.bone("land", "root", v(0, 0, 0));
      int cell = 34, n = 12;
      for (int i = -n; i < n; i++) {
         for (int k = -n; k < n; k++) {
            if (Math.hypot(i + .5, k + .5) > n + .3) {
               continue;
            }
            double h = hash(i, 5, k);
            Sculpt.Mat m = h < .34 ? MEAD : h < .56 ? MEADL : h < .74 ? WHEAT : h < .84 ? EARTH : MEAD;
            // some fields are parted
            if (hash(i, 6, k) < .45) {
               Sculpt.Mat o = hash(i, 7, k) < .5 ? MEADL : hash(i, 8, k) < .5 ? WHEAT : EARTH;
               s.box(i * cell, -3, k * cell, i * cell + cell * .5, 0, k * cell + cell, m);
               s.box(i * cell + cell * .5, -3, k * cell, i * cell + cell, .1, k * cell + cell, o);
            } else {
               s.box(i * cell, -3, k * cell, i * cell + cell, 0, k * cell + cell, m);
            }
         }
      }
      double[] last = null, lastRoad = null;
      for (int i = 0; i <= 22; i++) {
         double x = -396 + i * 36, z = 70 * Math.sin(i * .55) + 40 * Math.sin(i * 1.3 + 1) - 60;
         double[] at = v(x, .4, z), road = v(60 + 90 * Math.sin(i * .4) + 20 * Math.sin(i * 1.1), .3, x);
         if (last != null) {
            s.bar(last, at, v(0, 0, 1), 15 + 5 * Math.sin(i * .9), .6, RIVER);
            s.bar(lastRoad, road, v(1, 0, 0), 4, .5, ROADM);
         }
         last = at;
         lastRoad = road;
      }
      for (int g = 0; g < 17; g++) {
         double gx = (hash(g, 1, 95) - .5) * 700, gz = (hash(g, 2, 95) - .5) * 700;
         for (int k = 0; k < 11; k++) {
            double x = gx + (hash(g, k, 96) - .5) * 80, z = gz + (hash(g, k, 97) - .5) * 80, w = 6 + 9 * hash(g, k, 98);
            s.box(x - w, 0, z - w, x + w, 5 + 5 * hash(g, k, 99), z + w, WOOD);
         }
      }
      for (int k = 0; k < 16; k++) {
         // a village by the bridge
         double x = 118 + (hash(k, 1, 93) - .5) * 70, z = 20 + (hash(k, 2, 93) - .5) * 70;
         s.box(x - 3, 0, z - 4, x + 3, 5, z + 4, PAPERW);
         s.box(x - 3.6, 5, z - 4.6, x + 3.6, 7, z + 4.6, RBRICK);
         s.box(x - 1.8, 7, z - 4.6, x + 1.8, 8.6, z + 4.6, RBRICK);
      }
   }

   /** How high the hills round the meadow are. */
   static double hill(double x, double z) {
      double r = Math.hypot(x, z), a = Math.atan2(z, x), out = Math.clamp((r - 74) / 190, 0, 1);
      return 1.2 + out * (9 + 11 * Math.sin(a * 3 + 1) + 8 * Math.sin(a * 5 + r * .02)) + 26 * out * out + 1.6 * Math.sin(x * .06) * Math.cos(z * .07) * Math.min(1, out * 6);
   }

   private static void hills(SculptProps s) {
      s.bone("hills", "root", v(0, 0, 0));
      double[] rings = {64, 72, 80, 88, 97, 108, 121, 137, 157, 182, 214, 254, 304, 366};
      int n = 52;
      for (int i = 0; i + 1 < rings.length; i++) {
         for (int k = 0; k < n; k++) {
            double a = Math.PI * 2 * (k + (i & 1) * .5) / n, r = (rings[i] + rings[i + 1]) / 2, c = Math.cos(a), z = Math.sin(a), h = hill(c * r, z * r);
            s.bar(v(c * rings[i] * .995, h - 6 - r * .06, z * rings[i] * .995), v(c * rings[i + 1], h - 6 - r * .06, z * rings[i + 1]), v(-z, 0, c), 2 * Math.PI * rings[i + 1] / n * 1.02, 12 + r * .12, hash(i, k, 94) < .68 ? MEAD : i > 6 && hash(i, k, 95) < .5 ? WOOD : MEADL);
         }
      }
      for (int k = 0; k < 90; k++) {
         double a = hash(k, 1, 97) * 6.28, r = 84 + 190 * Math.pow(hash(k, 2, 97), 1.4), x = Math.cos(a) * r, z = Math.sin(a) * r, y = hill(x, z) - .5, f = .8 + .8 * hash(k, 3, 97);
         s.box(x - .5, y, z - .5, x + .5, y + 4 * f, z + .5, TRUNK);
         s.box(x - 2.8 * f, y + 3 * f, z - 2.4 * f, x + 2.4 * f, y + 6.4 * f, z + 2.8 * f, WOOD);
         s.box(x - 1.6 * f, y + 6 * f, z - 1.8 * f, x + 1.8 * f, y + 8.2 * f, z + 1.6 * f, WOOD);
      }
   }

   // ================================================================ his lines

   /** Height of a kind's floor along a sector, a little over it. */
   private static double over(int kind, double r) {
      return (kind == GateA4Pieces.RAISED ? r >= 19 ? 3 : Math.max(0, Math.floor(r - 13) * .5) : 0) + .1;
   }

   private static double[] spot(int kind, double r, double deg) {
      double a = Math.toRadians(30 + deg);
      return v(Math.cos(a) * r, over(kind, r), Math.sin(a) * r);
   }

   /** All for sector 0; the art turns them to the others. hatK, outK: K is the kind; lanes: where a wall's doorways pass; run: a flight. */
   private static void lines(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int kind = 0; kind < 3; kind++) {
         double half = kind == 2 ? 17.5 : 28.6, out = kind == 2 ? 24.4 : 26.8;
         s.bone("out" + kind, "root", v(0, 0, 0));
         for (int k = 0; k < 10; k++) {
            double a = -half + k * half / 5, b = a + half / 5;
            s.limb(spot(kind, 14, a), spot(kind, 14, b), .16, DRAWN);
            s.limb(spot(kind, out, a), spot(kind, out, b), .16, DRAWN);
         }
         for (int d = -1; d <= 1; d += 2) {
            for (double r = 14; r < out - .01; r += (out - 14) / 8) {
               double q = r + (out - 14) / 8;
               s.limb(spot(kind, r, d * half), spot(kind, q, d * half), .16, DRAWN);
            }
            double[] c = spot(kind, out, d * half), e = spot(kind, 14, d * half);
            s.limb(c, v(c[0], c[1] + 5, c[2]), .1, DRAWN);
            s.limb(e, v(e[0], e[1] + 2.4, e[2]), .1, DRAWN);
         }
         for (int i = 0; i < 10; i++) {
            s.bone("hat" + kind + "" + i, "root", v(0, 0, 0));
            double r0 = 14.4 + i * (out - 15.6) / 10, r1 = Math.min(out - .3, r0 + 2.6);
            for (int k = 0; k < 6; k++) {
               double t = k / 6.0, u = (k + 1) / 6.0;
               s.limb(spot(kind, r0 + (r1 - r0) * t, -half + .8 + (half * 2 - 1.6) * t), spot(kind, r0 + (r1 - r0) * u, -half + .8 + (half * 2 - 1.6) * u), .13, DRAWN);
            }
         }
      }
      s.bone("lanes", "root", v(0, 0, 0));
      for (int d = -1; d <= 1; d += 2) {
         for (int e = -1; e <= 1; e += 2) {
            double x = d * GateA4Pieces.DOOR + e * 1.8;
            for (double z = -24; z < 24; z += 4) {
               if (Math.hypot(x, z + 2) < 27) {
                  s.box(x - .08, .06, z, x + .08, .18, z + 3.2, DRAWN);
               }
            }
         }
      }
      s.bone("run", "root", v(0, 0, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 2.6 - .08, .3, -3.4, d * 2.6 + .08, .46, 3.4, DRAWN);
         s.box(-2.6, .3, d * 3.4 - .08, 2.6, .46, d * 3.4 + .08, DRAWN);
         s.box(d * 2.6 - .05, .3, -.05, d * 2.6 + .05, 3, .05, DRAWN);
      }
   }

   private static void safe(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("safe", "root", v(0, 0, 0));
      s.ring(v(0, .1, 0), v(0, 1, 0), 2.6, .16, .1, 24, DRAWN, 0);
      s.ring(v(0, .08, 0), v(0, 1, 0), 1.9, .06, .06, 20, DRAWN, 0);
      s.limb(v(-2.6, .08, 0), v(2.6, .08, 0), .05, DRAWN);
      s.limb(v(0, .08, -2.6), v(0, .08, 2.6), .05, DRAWN);
      s.bone("posts", "safe", v(0, 0, 0));
      for (int k = 0; k < 12; k++) {
         double a = Math.PI * 2 * k / 12;
         s.limb(v(Math.cos(a) * 2.6, 0, Math.sin(a) * 2.6), v(Math.cos(a) * 2.6, k % 3 == 0 ? 7 : 3.4, Math.sin(a) * 2.6), .06, DRAWN);
      }
   }

   // ================================================================ things

   private static void anchor(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("anchor", "root", v(0, 0, 0));
      // two trestles, the stone's plate with its year, a garland that has dried
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 1.1 - .2, .84, -.7, d * 1.1 + .2, 1.02, .7, DARKW);
         s.limb(v(d * 1.1, .9, -.6), v(d * 1.1, 0, -.95), .16, FLOORW);
         s.limb(v(d * 1.1, .9, .6), v(d * 1.1, 0, .95), .16, FLOORW);
      }
      s.box(-.7, 1.22, .5, .7, 1.78, .56, BRASSB);
      int[][] digits = {{0, 1, 2, 3}, {1, 1, 1, 0}};
      for (int k = 0; k < 4; k++) {
         double x = -.5 + k * .33;
         s.box(x - .03, 1.32, .55, x + .03, 1.68, .59, INKC);
         if (digits[1][k] == 1) {
            s.box(x, 1.62, .55, x + .16, 1.68, .59, INKC);
            s.box(x, 1.32, .55, x + .16, 1.38, .59, INKC);
         }
      }
      for (int k = 0; k < 15; k++) {
         double t = k / 14.0, x = -1.45 + 2.9 * t, y = 2.02 - .75 * 4 * t * (1 - t) * .7;
         s.box(x - .13, y - .1, .56, x + .13, y + .12, .74, k % 4 == 1 ? REDD : k % 2 == 0 ? LATH : ROPE);
      }
      s.bone("under", "anchor", v(0, 0, 0));
      for (int k = 0; k < 4; k++) {
         s.ring(v(0, .08 + k * .2, 0), v(0, 1, 0), .8 - k * .12, .05, .05, 14, DRAWN, 0);
      }
      for (int k = 0; k < 6; k++) {
         // cracks, as it is hurt
         s.bone("crack" + k, "anchor", v(0, 1.5, 0));
         double x = -1.2 + k * .48, y = 1.1 + .2 * hash(k, 1, 7);
         s.limb(v(x, y, .515), v(x + .2, y + .4, .515), .05, INKC);
         s.limb(v(x + .2, y + .4, .515), v(x + .04, y + .8, .515), .04, INKC);
      }
   }

   private static void drawing(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("sheet", "root", v(0, .4, 0));
      s.box(-6, .2, -4.6, 6, .5, 4.6, PAPERW);
      // a house, a sun, a crooked tower with smoke
      Sculpt.Mat red = REDC, sun = mat(Sculpt.CLOTH, .1, 0, 0xf2b93a);
      s.box(-4.8, .5, 1, -4.5, .62, 3.6, red);
      s.box(-2.2, .5, 1, -1.9, .62, 3.6, red);
      s.box(-4.8, .5, 3.4, -1.9, .62, 3.7, red);
      s.bar(v(-5, .56, 1.1), v(-3.35, .56, -.6), v(0, 1, 0), .12, .3, red);
      s.bar(v(-1.7, .56, 1.1), v(-3.35, .56, -.6), v(0, 1, 0), .12, .3, red);
      s.ring(v(-4, .56, -3), v(0, 1, 0), .9, .3, .12, 9, sun, 0);
      s.bar(v(1, .56, 3.7), v(1.6, .56, -1.6), v(0, 1, 0), .12, .3, LINE);
      s.bar(v(3.4, .56, 3.7), v(3.2, .56, -1.4), v(0, 1, 0), .12, .3, LINE);
      s.bar(v(1.3, .56, -1.6), v(2.7, .56, -3.4), v(0, 1, 0), .12, .3, LINE);
      s.bar(v(3.5, .56, -1.4), v(2.7, .56, -3.4), v(0, 1, 0), .12, .3, LINE);
      s.box(2, .5, .4, 2.6, .62, 1.2, sun);
      s.box(3.6, .5, -2.6, 4.2, .62, -2.3, INKC);
      s.box(4.2, .5, -3.3, 4.9, .62, -3, INKC);
      s.bone("stone", "root", v(0, 2, 0));
      s.disc(v(0, 2.1, 0), v(0, 1, 0), 2.6, 2.2, 7, STONEC);
      s.disc(v(0, 3.0, 0), v(0, 1, 0), 1.9, 1.4, 6, STONEC);
   }
}
