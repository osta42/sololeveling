package com.sololeveling;

import static com.sololeveling.Sculpt.*;

/** What is carved for the Bleeding Pens, all but the drakes ({@link Floor15Drakes}). Measured in blocks. */
final class Floor15Shapes {
   static final Mat CANVAS = mat(CLOTH, 0, .05, 0xb59a6c, 0xa68c60, 0xc2a878), SEAM = mat(CLOTH, 0, 0, 0x7a643f, 0x6d5937), STRAW = mat(PLANK, 0, .1, 0xc0a04c, 0xb09142, 0xceb05c),
      CHALK = mat(ROCK, 0, .1, 0xd8dad4, 0xc9ccc6, 0xe4e6e0), PAINT = mat(CLOTH, 0, .05, 0x3f9fd0, 0x3895c8, 0x54afdb), LATH = mat(PLANK, 0, 0, 0x3a2614, 0x322010, 0x442d19),
      BIRD = mat(CLOTH, 0, 0, 0x26455e, 0x213d54, 0x2c4e69), WORN = mat(ROCK, 0, 0, 0x2f3030, 0x292a2a, 0x363737), SHELL = mat(CRYSTAL, .1, .5, 0x3a2c38, 0x46343f, 0x31252f, 0x52404a),
      GLOWING = mat(GLOW, 1.2, 0, 0xffcfa8), INSIDE = mat(GLOW, .62, 0, 0xd98a5c), DARKWOOD = mat(PLANK, 0, .1, 0x33241a, 0x2b1e16, 0x3c2b1f), SLATE = mat(ROCK, 0, .1, 0x30343a, 0x2a2e33, 0x373b42),
      DANGER = mat(GLOW, 2, 0, 0xff9a3c), FAIR = mat(GLOW, 2, 0, 0xffd36a), SHADE = mat(CLOTH, 0, 0, 0x07080b, 0x090a0e), WATER = mat(CRYSTAL, 0, 1, 0x3c4a55, 0x33414c);
   private static final double[] UP = v(0, 1, 0);

   private Floor15Shapes() {
   }

   static void make(String name, SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      switch (name) {
         case "hall" -> hall(s);
         case "bollard0" -> bollard(s, false);
         case "bollard1" -> bollard(s, true);
         case "tap" -> tap(s);
         case "chain" -> chain(s);
         case "post" -> post(s);
         case "cradles" -> cradles(s);
         case "canvas" -> canvasMother(s);
         case "bench" -> bench(s);
         case "slabs" -> slabs(s);
         case "crack" -> crack(s);
         case "north" -> bars(s, 11, 11);
         case "south" -> bars(s, 11, 6);
         case "shade" -> shade(s, "");
         case "ember" -> ember(s);
         default -> Floor15Drakes.make(name, s);
      }
   }

   // ---------------------------------------------------------------- the hall's fittings

   private static void hall(SculptProps s) {
      own(s, "grooves");
      grooves(s);
      own(s, "arch");
      arch(s);
      own(s, "birds");
      birds(s);
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 5; i++) {
            own(s, "pen" + side + i);
            pen(s, side, i);
         }
         for (int i = 0; i < 10; i++) {
            own(s, "lamp" + side + i);
            lamp(s, side * 56.2, Floor15Hall.LAMPS[i], side, side < 0 || i % 2 == 0);
         }
         // the violet under the grates of the mews
         for (int k = 0; k < 4; k++) {
            own(s, "runnel" + side + k);
            Floor06Pipe.pipe(s, v(side * 47, -1.62, 35 - k * 22.6), v(side * 47, -1.62, 35 - k * 22.6 - 22.6), .8);
         }
         own(s, "rail" + side);
         rail(s, side);
         own(s, "brood" + side);
         brood(s, side);
      }
      for (int[] b : Floor15Hall.BOLLARDS) {
         int kx = b[0] > 0 ? 1 : -1, kz = b[1] > Floor15Hall.M ? 1 : -1;
         own(s, "drain" + kx + kz);
         Floor06Pipe.pipe(s, v(kx * 24, -1.62, Floor15Hall.M + kz * 23.6), v(kx * 2.6, -1.62, Floor15Hall.M + kz * 2.4), .7);
      }
      own(s, "down");
      // hers does not wait for the pumps: straight down
      Floor06Pipe.pipe(s, v(0, -1.6, Floor15Hall.M), v(0, -9.4, Floor15Hall.M), 2);
      s.ring(v(0, -.02, Floor15Hall.M), UP, 3.45, .5, .14, 28, OLDBRASS, 0);
      own(s, "casks");
      casks(s);
      own(s, "sling");
      emptySling(s, 0, 25.6, 45);
   }

   /** A part of the hall by itself: it is lit by the light where it stands. */
   private static void own(SculptProps s, String name) {
      s.bone(name, "root", v(0, 0, 0));
   }

   /** Forty sets of four grooves, all towards the glass; the left foot's third one half as long. */
   private static void grooves(SculptProps s) {
      for (int i = 0; i < 40; i++) {
         double a = (hash(i, 3, 1) - .5) * 1.5, r = 7 + 21 * Math.sqrt(hash(i, 5, 2)), long_ = 3 + 3.6 * hash(i, 7, 3);
         double dx = Math.sin(a), dz = -Math.cos(a), x = dx * r, z = Floor15Hall.M + dz * r;
         boolean left = i % 2 == 0;
         for (int k = 0; k < 4; k++) {
            double off = (k - 1.5) * 1.8 * .55, l = left && k == 2 ? long_ * .5 : long_ * (k == 0 || k == 3 ? .86 : 1);
            double x0 = x - dz * off, z0 = z + dx * off;
            if (Math.abs(x0) > 39 || z0 + dz * l < -50) {
               continue;
            }
            double bend = (hash(i, k, 9) - .5) * .5, w = .2 + .09 * hash(i, k, 4);
            s.bar(v(x0, .006, z0), v(x0 + dx * l * .55, .006, z0 + dz * l * .55), v(1, 0, 0), w, .03, WORN);
            s.bar(v(x0 + dx * l * .5, .004, z0 + dz * l * .5), v(x0 + dx * l - dz * bend, .004, z0 + dz * l + dx * bend), v(1, 0, 0), w * .6, .03, WORN);
         }
      }
      // the bowl her chin has worn
      s.disc(v(0, 0, -33), UP, 2.2, .024, 9, WORN);
      s.disc(v(0, .008, -33.2), UP, 1.5, .024, 8, SHADE);
      // blood of the lines round the drain
      for (int i = 0; i < 7; i++) {
         double a = i * .9 + .3;
         s.bar(v(Math.cos(a) * 3.6, .004, Floor15Hall.M + Math.sin(a) * 3.6), v(Math.cos(a + .1) * (5 + 2 * hash(i, 1, 1)), .004, Floor15Hall.M + Math.sin(a + .1) * 6), UP, .02, .35, mat(CLOTH, 0, .3, 0x33244a, 0x2c1f41));
      }
   }

   private static void arch(SculptProps s) {
      // the widest gap is in the middle, where she lies: who stands at the rail sees all of her
      for (int i = 0; i < 12; i++) {
         double x = (i % 2 == 0 ? 1 : -1) * (2.6 + (i / 2) * 3.05);
         double top = 20 + 9.6 * Math.sqrt(1 - x * x / 424.0) - .6;
         s.limb(v(x, 8, 33), v(x, top, 33), .26, IRON);
         s.shard(v(x, 9.2, 33.2), v(x, 10.4, 33.2), .34, OLDBRASS);
      }
      for (double y : new double[] {8.45, 20}) {
         s.box(-20.4, y - .16, 32.8, 20.4, y + .16, 33.2, OLDBRASS);
      }
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * (i + .5) / 16, b = Math.PI * i / 16, c = Math.PI * (i + 1) / 16;
         s.bar(v(Math.cos(b) * 20.8, 19.8 + Math.sin(b) * 9.9, 31.7), v(Math.cos(c) * 20.8, 19.8 + Math.sin(c) * 9.9, 31.7), v(0, 0, 1), .9, 1.1, i % 2 == 0 ? BLACK : DEEP);
         if (i % 4 == 1) {
            s.disc(v(Math.cos(a) * 20.8, 19.8 + Math.sin(a) * 9.9, 31.1), v(0, 0, 1), .5, .2, 6, BRASS);
         }
      }
   }

   /** Eleven, all flying one way, on the sky's north-east side. Flat, as painted things are. */
   private static void birds(SculptProps s) {
      for (int i = 0; i < 11; i++) {
         double x = -21 + i * 3.7 + 1.5 * hash(i, 1, 0), z = -30 + 7 * hash(i, 2, 0) + Math.abs(i - 4) * 1.7, r = Math.hypot(x, z - Floor15Hall.M);
         double y = 26 + 36 * Math.sqrt(1 - r * r / (46 * 46.0)) - .55, up = .5 + .4 * hash(i, 4, 0);
         double[] n = norm(v(x / 2116, (y - 26) / 1296, (z - Floor15Hall.M) / 2116)), f = norm(cross(v(0, 0, 1), n)), w = cross(n, f), c = v(x, y, z);
         s.bar(add(c, f, -.7), add(c, f, .8), w, .34, .1, BIRD);
         for (int side = -1; side <= 1; side += 2) {
            double[] el = add(add(c, w, side * .8), f, up * .6), tip = add(add(c, w, side * 1.7), f, -.5);
            s.bar(c, el, n, .1, .5, BIRD);
            s.bar(el, tip, n, .1, .3, BIRD);
         }
      }
   }

   static double[] add(double[] p, double[] d, double by) {
      return v(p[0] + d[0] * by, p[1] + d[1] * by, p[2] + d[2] * by);
   }

   private static void pen(SculptProps s, int side, int i) {
      double z = Floor15Hall.PENS[i], x = side * 57, half = i == 0 || i == 4 ? 7.4 : 7.6;
      boolean shut = Floor15Hall.HUNG[side < 0 ? 0 : 1][i];
      // the bars; an open pen's gate stands folded back against its post
      for (int k = 0; k <= 16; k++) {
         double at = z - half + 2 * half * k / 16;
         if (!shut && Math.abs(k - 8) < 6) {
            continue;
         }
         s.limb(v(x, 0, at), v(x, 9.2, at), .16, k % 4 == 0 ? OLDBRASS : IRON);
         s.shard(v(x, 9.1, at), v(x, 9.9, at), .22, OLDBRASS);
      }
      for (double y : new double[] {.35, 4.4, 8.9}) {
         if (shut) {
            s.box(x - .14, y - .12, z - half, x + .14, y + .12, z + half, OLDBRASS);
         } else {
            for (int e = -1; e <= 1; e += 2) {
               double a = z + e * half, b = z + e * half * .74;
               s.box(x - .14, y - .12, Math.min(a, b), x + .14, y + .12, Math.max(a, b), OLDBRASS);
            }
         }
      }
      // over it a hoist: a beam into the pen, a wheel, a chain
      s.box(x - 1.1, 10.2, z - .3, x + side * 9 + .5 * side, 10.75, z + .3, DARKWOOD);
      s.disc(v(x - side * .9, 9.7, z), v(0, 0, 1), .62, .24, 7, OLDBRASS);
      s.disc(v(x - side * .9, 9.7, z), v(0, 0, 1), .22, .4, 5, IRON);
      links(s, v(x - side * 1.5, 9.7, z), v(x - side * 1.5, 1.6, z), .36, 18);
      s.box(x - side * 1.5 - .3, 1.1, z - .12, x - side * 1.5 + .3, 1.6, z + .12, BRASS);
      // its number, on a plate
      s.box(x - side * .26 - .06, 5.4, z - half + .1, x - side * .26 + .06, 6.3, z - half + 1.3, BRASS);
      if (!shut) {
         emptySling(s, x + side * 7.5, 10.2, z);
         // straw, a trough, a drain of violet
         s.box(x + side * 15, 0, z - 3, x + side * 16.2, .9, z + 3, DARKWOOD);
         s.box(x + side * 15.2, .7, z - 2.8, x + side * 16, .82, z + 2.8, WATER);
      }
      for (int k = 0; k < 9; k++) {
         double px = x + side * (2 + 12 * hash(k, i, side + 3)), pz = z + (hash(k, i, side + 9) - .5) * 13, a = hash(k, i, 5) * 3;
         s.bar(v(px, .05 + k * .004, pz), v(px + Math.cos(a) * 1.1, .09 + k * .004, pz + Math.sin(a) * 1.1), UP, .05, .14, STRAW);
      }
   }

   /** Links of a chain that does not move: flat ones, each turned a quarter from the last. */
   static void links(Sculpt s, double[] a, double[] b, double wide, int n) {
      double[] d = norm(sub(b, a)), side = Math.abs(d[1]) > .9 ? v(1, 0, 0) : v(0, 1, 0), other = cross(d, side);
      for (int i = 0; i < n; i++) {
         s.bar(mix(a, b, (i - .1) / n), mix(a, b, (i + 1.1) / n), i % 2 == 0 ? side : other, wide, wide * .3, i % 2 == 0 ? IRON : STEEL);
      }
   }

   /** A canvas sling with nobody in it, on two chains, hanging from here. */
   private static void emptySling(SculptProps s, double x, double y, double z) {
      s.box(x - 2.2, y - .2, z - .2, x + 2.2, y + .15, z + .2, DARKWOOD);
      for (int k = -1; k <= 1; k += 2) {
         links(s, v(x + k * 1.9, y - .2, z), v(x + k * 1.7, y - 4.6, z), .26, 12);
         s.box(x + k * 1.7 - .12, y - 4.9, z - 1, x + k * 1.7 + .12, y - 4.5, z + 1, OLDBRASS);
      }
      for (int i = 0; i < 8; i++) {
         double a = i / 8.0, b = (i + 1) / 8.0;
         double[] p = v(x - 1.7 + 3.4 * a, y - 4.8 - 5.6 * a * (1 - a), z), q = v(x - 1.7 + 3.4 * b, y - 4.8 - 5.6 * b * (1 - b), z);
         s.bar(p, q, v(0, 0, 1), 1.9 - .1 * (i % 2), .1, CANVAS);
         s.bar(v(p[0], p[1] - .05, z + .8), v(q[0], q[1] - .05, z + .8), v(0, 0, 1), .12, .1, SEAM);
         s.bar(v(p[0], p[1] - .05, z - .8), v(q[0], q[1] - .05, z - .8), v(0, 0, 1), .12, .1, SEAM);
      }
   }

   private static void lamp(SculptProps s, double x, double z, int side, boolean lit) {
      s.box(Math.min(x, x + side * .7), 5.8, z - .12, Math.max(x, x + side * .7), 6.05, z + .12, OLDBRASS);
      s.limb(v(x, 6, z), v(x, 5.55, z), .08, IRON);
      s.disc(v(x, 5.5, z), UP, .34, .14, 6, BRASS);
      s.disc(v(x, 5.36, z), UP, .24, .16, 5, OLDBRASS);
      s.limb(v(x, 4.75, z), v(x, 5.3, z), .26, lit ? LAMP : SLATE);
      for (int k = 0; k < 4; k++) {
         double a = Math.PI * (k * .5 + .25);
         s.limb(v(x + Math.cos(a) * .24, 4.7, z + Math.sin(a) * .24), v(x + Math.cos(a) * .24, 5.34, z + Math.sin(a) * .24), .05, BRASS);
      }
      s.disc(v(x, 4.68, z), UP, .3, .12, 6, BRASS);
      s.limb(v(x, 4.4, z), v(x, 4.62, z), .1, BRASS);
   }

   /** The balcony's rail, one half, and the rails beside the stairs' heads. */
   private static void rail(SculptProps s, int side) {
      s.box(Math.min(0, side * 14.5), 9.1, 35.8, Math.max(0, side * 14.5), 9.32, 36.2, BRASS);
      s.box(Math.min(0, side * 14.5), 8.05, 35.88, Math.max(0, side * 14.5), 8.2, 36.12, OLDBRASS);
      for (int i = 0; i < 15; i++) {
         double x = side * (i + .5);
         s.limb(v(x, 8.1, 36), v(x, 9.15, 36), i % 5 == 4 ? .26 : .09, i % 5 == 4 ? BRASS : IRON);
         if (i % 5 == 4) {
            s.disc(v(x, 9.45, 36), UP, .2, .3, 5, BRASS);
         }
      }
      for (double z0 : new double[] {48.6, 60.6}) {
         s.box(side * 14 - .12, 9.25, z0, side * 14 + .12, 9.4, z0 + 2.9, BRASS);
      }
      // hand lamps down the stair and the walk
      double[][] hang = {{22, 13.2, 56}, {36, 8.7, 55}, {22, 13.7, 42}, {38, 13.7, 42}, {54, 13.7, 42}};
      for (double[] h : hang) {
         own(s, "hung" + side + h[0] + h[2]);
         double y = h[1] - 2.6, x = side * h[0];
         s.limb(v(x, h[1], h[2]), v(x, y + .7, h[2]), .07, IRON);
         s.disc(v(x, y + .62, h[2]), UP, .5, .16, 7, OLDBRASS);
         s.disc(v(x, y + .5, h[2]), UP, .3, .2, 6, BRASS);
         s.limb(v(x, y, h[2]), v(x, y + .45, h[2]), .3, LAMP);
      }
   }

   private static void brood(SculptProps s, int side) {
      // rolls of canvas, a copper boiler, swaddling on a line
      for (int k = 0; k < 6; k++) {
         double x = side * (45 + (k % 3) * 1.25 + (k / 3) * .6), y = .55 + (k / 3) * 1.05;
         s.disc(v(x, y, -70.4), v(0, 0, 1), .56, 2.6, 6, CANVAS);
         s.disc(v(x, y, -70.4), v(0, 0, 1), .18, 2.7, 5, SEAM);
      }
      double bx = side * 34;
      s.disc(v(bx, 1.7, -70), UP, 1.5, 3, 9, BRASS);
      s.disc(v(bx, 3.4, -70), UP, 1.1, .7, 8, OLDBRASS);
      s.disc(v(bx, 4, -70), UP, .5, .7, 6, BRASS);
      for (double y : new double[] {.5, 1.7, 2.9}) {
         s.ring(v(bx, y, -70), UP, 1.55, .12, .18, 12, OLDBRASS, 0);
      }
      s.limb(v(bx, 4, -70), v(bx, 14, -70), .34, OLDBRASS);
      s.box(bx - .5, .5, -68.55, bx + .5, 1.2, -68.4, IRON);
      s.box(bx - .38, .6, -68.42, bx + .38, 1.1, -68.36, CANDLE);
      s.limb(v(side * 12, 7, -70), v(side * 26, 7, -70), .06, SEAM);
      for (int k = 0; k < 6; k++) {
         double x = side * (13.4 + k * 2.2), l = 1.8 + .9 * hash(k, side, 1);
         s.bar(v(x, 7, -70), v(x + .1, 7 - l, -69.9), v(1, 0, 0), 1.2, .07, k % 2 == 0 ? LINEN : CANVAS);
      }
      // hanging lamps, peach
      for (int k = 0; k < 3; k++) {
         own(s, "peach" + side + k);
         double x = side * (6 + k * 18);
         s.limb(v(x, 15, -64.5), v(x, 9.4, -64.5), .07, IRON);
         s.disc(v(x, 9.3, -64.5), UP, .75, .2, 8, OLDBRASS);
         s.disc(v(x, 9.05, -64.5), UP, .42, .4, 6, GLOWING);
      }
   }

   private static void casks(SculptProps s) {
      for (int row = 0; row < 2; row++) {
         for (int k = 0; k < 4 - row; k++) {
            double x = 62.8 + k * 2.2 + row * 1.1, y = 1.05 + row * 1.85;
            s.disc(v(x, y, -52.6), v(0, 0, 1), 1, 2.9, 8, DARKWOOD);
            for (double z : new double[] {-53.7, -52.6, -51.5}) {
               s.ring(v(x, y, z), v(0, 0, 1), 1.04, .1, .22, 14, OLDBRASS, 0);
            }
            s.disc(v(x, y, -51.12), v(0, 0, 1), .3, .12, 6, Floor06Pipe.EMPTY);
         }
      }
      s.box(61.6, 0, -53.9, 70.6, .12, -51.2, DARKWOOD);
   }

   // ---------------------------------------------------------------- the four bollards, their chains and taps

   private static void bollard(SculptProps s, boolean strained) {
      double r = strained ? 1.85 : 1.6;
      Mat stone = strained ? DTILE : ROCKM, light = strained ? DEEP : DTILE;
      s.disc(v(0, .2, 0), UP, r + .28, .4, 9, BLACK);
      s.bone("drum", "root", v(0, .4, 0));
      s.disc(v(0, 1.5, 0), UP, r, 2.2, 9, stone);
      s.disc(v(0, 1.1, 0), UP, r + .1, .3, 9, OLDBRASS);
      s.disc(v(0, 2.9, 0), UP, r - .2, .9, 9, light);
      s.disc(v(0, 3.5, 0), UP, r + .12, .42, 9, stone);
      s.disc(v(0, 3.85, 0), UP, r - .35, .4, 8, OLDBRASS);
      // hot, for ten seconds, when her fire has broken on it
      s.bone("hot", "drum", v(0, 2, 0));
      for (int i = 0; i < 14; i++) {
         double a = Math.PI * 2 * i / 14 + hash(i, 1, 1) * .3, y = .7 + 2.2 * hash(i, 2, 2);
         s.shard(v(Math.cos(a) * (r + .02), y, Math.sin(a) * (r + .02)), v(Math.cos(a + .2) * (r + .04), y + .9 + hash(i, 3, 3), Math.sin(a + .2) * (r + .04)), .13, DANGER);
      }
      s.bone("ratchet", "drum", v(0, 2.6, 0));
      cog(s, 2.45, r + .22);
      s.bone("ring", "drum", v(0, 2, 0));
      s.disc(v(0, 1.9, 0), UP, r + .2, .34, 9, IRON);
      double[] eye = v(0, 1.9, r + .55);
      s.ring(eye, v(1, 0, 0), .48, .2, .24, 8, STEEL, 0);
      // worn bright where the links have run
      for (int i = 0; i < 5; i++) {
         s.box(-.5 + i * .22, 2.6, r - .24, -.4 + i * .22, 3.4, r - .1, STEEL);
      }
   }

   /** A flat toothed wheel lying about the drum. */
   private static void cog(SculptProps s, double y, double r) {
      s.disc(v(0, y, 0), UP, r, .2, 9, OLDBRASS);
      for (int i = 0; i < 18; i++) {
         double a = Math.PI * 2 * i / 18;
         s.bar(v(Math.cos(a) * (r - .1), y + .02, Math.sin(a) * (r - .1)), v(Math.cos(a + .06) * (r + .2), y + .02, Math.sin(a + .06) * (r + .2)), UP, .22, .3, BRASS);
      }
   }

   /** The tap at a bollard's side: the brass pillar, its wheel, and the glass that goes down to the runnel. */
   private static void tap(SculptProps s) {
      s.disc(v(0, .1, 0), UP, .5, .2, 7, OLDBRASS);
      s.limb(v(0, .1, 0), v(0, 1.3, 0), .3, BRASS);
      s.disc(v(0, .7, 0), UP, .26, .2, 6, OLDBRASS);
      s.disc(v(0, 1.35, 0), UP, .34, .4, 7, BRASS);
      s.limb(v(-.55, 1.35, 0), v(.55, 1.35, 0), .28, BRASS);
      s.bone("full", "root", v(0, 0, 0));
      Floor06Pipe.pipe(s, v(.55, 1.35, 0), v(.62, .05, 0), .3);
      s.bone("dry", "root", v(0, 0, 0));
      Floor06Pipe.pipe(s, v(.55, 1.35, 0), v(.62, .05, 0), .3, 0, false);
      s.bone("wheel", "root", v(0, 1.35, .3));
      s.limb(v(0, 1.35, .1), v(0, 1.35, .5), .14, STEEL);
      s.ring(v(0, 1.35, .5), v(0, 0, 1), .4, .1, .12, 10, BRASS, 0);
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * i / 3;
         s.limb(v(-Math.cos(a) * .4, 1.35 - Math.sin(a) * .4, .5), v(Math.cos(a) * .4, 1.35 + Math.sin(a) * .4, .5), .07, OLDBRASS);
      }
      s.disc(v(0, 1.35, .56), v(0, 0, 1), .11, .1, 5, FAIR);
   }

   /** How many links a chain is drawn with, and how long each is. */
   static final int LINKS = 28;

   /** Every link a bone of its own at the origin, along +z: the client lays them. */
   private static void chain(SculptProps s) {
      for (int i = 0; i < LINKS; i++) {
         s.bone("k" + i, "root", v(0, 0, 0));
         // drawn 1 long and stretched to need: two long links, one lying, one standing
         for (int half = 0; half < 2; half++) {
            double z = half * .5, w = .5, t = .15;
            double[] a = half == 0 ? v(1, 0, 0) : v(0, 1, 0), b = half == 0 ? v(0, 1, 0) : v(1, 0, 0);
            for (int k = -1; k <= 1; k += 2) {
               s.bar(add(v(0, 0, z - .1), a, k * (w - t) / 2), add(v(0, 0, z + .6), a, k * (w - t) / 2), b, t, t, half == 0 ? IRON : STEEL);
            }
            s.bar(add(v(0, 0, z - .06), a, -w / 2), add(v(0, 0, z - .06), a, w / 2), b, t, t, IRON);
         }
         s.bone("t" + i, "k" + i, v(0, 0, 0));
         s.bar(v(.24, .24, -.04), v(.24, .24, 1.04), v(1, 0, 0), .2, .12, Floor06Pipe.FLUID);
         s.bar(v(.24, .24, -.04), v(.24, .24, 1.04), v(0, 1, 0), .2, .12, Floor06Pipe.FLUID);
         s.bar(v(.2, .345, -.04), v(.2, .345, 1.04), v(1, 0, 0), .04, .02, Floor06Pipe.SHINE);
         s.box(.1, .1, .42, .38, .38, .58, i % 2 == 0 ? BRASS : SEAM);
         s.bone("d" + i, "k" + i, v(0, 0, 0));
         s.bar(v(.24, .24, -.04), v(.24, .24, 1.04), v(1, 0, 0), .18, .1, Floor06Pipe.EMPTY);
         s.bar(v(.24, .24, -.04), v(.24, .24, 1.04), v(0, 1, 0), .18, .1, Floor06Pipe.EMPTY);
      }
      s.bone("slug", "root", v(0, 0, 0));
      s.box(.13, .13, -.5, .35, .35, .5, Floor06Pipe.SLUG);
      s.bone("whip", "root", v(0, 0, 0));
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * 1.5 - .1, 0, 0, k * 1.5 + .1, .05, 1, DANGER);
      }
      for (int i = 0; i < 20; i++) {
         s.box(-1.4, .004, i * .05, 1.4, .02, i * .05 + .009, DANGER);
      }
   }

   // ---------------------------------------------------------------- the garrison's posts

   static final int LINE = 14;

   private static void post(SculptProps s) {
      s.disc(v(0, .12, 0), UP, .62, .24, 7, OLDBRASS);
      s.disc(v(0, .3, 0), UP, .42, .2, 7, IRON);
      s.limb(v(0, .2, 0), v(0, 1.7, 0), .34, BRASS);
      s.disc(v(0, .8, 0), UP, .3, .16, 6, OLDBRASS);
      s.disc(v(0, 1.72, 0), UP, .4, .3, 7, BRASS);
      s.disc(v(0, 1.95, 0), UP, .2, .3, 5, OLDBRASS);
      s.limb(v(-.6, 1.4, 0), v(.4, 1.4, 0), .24, BRASS);
      s.bone("wheel", "root", v(0, 1.4, .24));
      s.limb(v(0, 1.4, .1), v(0, 1.4, .42), .12, STEEL);
      s.ring(v(0, 1.4, .42), v(0, 0, 1), .34, .09, .1, 10, BRASS, 0);
      for (int i = 0; i < 2; i++) {
         double a = Math.PI * i / 2 + .4;
         s.limb(v(-Math.cos(a) * .34, 1.4 - Math.sin(a) * .34, .42), v(Math.cos(a) * .34, 1.4 + Math.sin(a) * .34, .42), .06, OLDBRASS);
      }
      s.disc(v(0, 1.4, .47), v(0, 0, 1), .1, .08, 5, FAIR);
      s.bone("full", "root", v(0, 0, 0));
      Floor06Pipe.pipe(s, v(-.6, 1.4, 0), v(-.64, .04, 0), .3);
      s.bone("dry", "root", v(0, 0, 0));
      Floor06Pipe.pipe(s, v(-.6, 1.4, 0), v(-.64, .04, 0), .3, 0, false);
      for (int i = 0; i < LINE; i++) {
         s.bone("l" + i, "root", v(0, 0, 0));
         s.bone("m" + i, "l" + i, v(0, 0, 0));
         s.bar(v(0, 0, -.03), v(0, 0, 1.03), v(1, 0, 0), .19, .11, Floor06Pipe.FLUID);
         s.bar(v(0, 0, -.03), v(0, 0, 1.03), v(0, 1, 0), .19, .11, Floor06Pipe.FLUID);
         s.bar(v(-.05, .096, 0), v(-.05, .096, 1), v(1, 0, 0), .04, .02, Floor06Pipe.SHINE);
         s.box(-.13, -.13, .44, .13, .13, .56, BRASS);
         s.bone("e" + i, "l" + i, v(0, 0, 0));
         s.bar(v(0, 0, -.03), v(0, 0, 1.03), v(1, 0, 0), .19, .11, Floor06Pipe.EMPTY);
         s.bar(v(0, 0, -.03), v(0, 0, 1.03), v(0, 1, 0), .19, .11, Floor06Pipe.EMPTY);
         s.box(-.13, -.13, .44, .13, .13, .56, OLDBRASS);
      }
      s.bone("slug", "root", v(0, 0, 0));
      s.box(-.11, -.11, -.4, .11, .11, .4, Floor06Pipe.SLUG);
   }

   // ---------------------------------------------------------------- the eggs

   /** Seven strokes of a figure: top, upper right, lower right, foot, lower left, upper left, middle. */
   private static final int[] FIGURES = {0x3F, 0x06, 0x5B, 0x4F, 0x66, 0x6D, 0x7D, 0x07, 0x7F, 0x6F};

   /** A number, its middle here, facing +z. */
   static void number(Sculpt s, double x, double y, double z, double high, int n, Mat m) {
      String t = Integer.toString(n);
      double w = high * .5, step = w * 1.5, th = high * .13;
      for (int i = 0; i < t.length(); i++) {
         double cx = x + (i - (t.length() - 1) / 2.0) * step;
         int f = FIGURES[t.charAt(i) - '0'];
         for (int k = 0; k < 7; k++) {
            if ((f >> k & 1) == 0) {
               continue;
            }
            if (k == 0 || k == 3 || k == 6) {
               double cy = y + (k == 0 ? high / 2 : k == 3 ? -high / 2 : 0);
               s.box(cx - w / 2, cy - th / 2, z, cx + w / 2, cy + th / 2, z + th * .4, m);
            } else {
               double px = cx + (k < 3 ? w / 2 : -w / 2), up = k == 1 || k == 5 ? 1 : 0;
               s.box(px - th / 2, y - high / 2 + up * high / 2 + th * .3, z + th * .05, px + th / 2, y + up * high / 2 - th * .3, z + th * .45, m);
            }
         }
      }
   }

   private static void cradles(SculptProps s) {
      s.box(-19.6, .0, -1.1, 19.6, .28, 1.1, DARKWOOD);
      for (int k = -1; k <= 1; k += 2) {
         s.box(-19.6, .28, k * 1.1 - .1, 19.6, .46, k * 1.1 + .1, BRASS);
         s.limb(v(-20, 7.4, k * .9), v(20, 7.4, k * .9), .16, OLDBRASS);
      }
      for (int i = 0; i < 10; i++) {
         double x = -18 + i * 4;
         // the lamp under it
         s.disc(v(x, .5, 0), UP, .62, .3, 7, OLDBRASS);
         s.bone("lamp" + i, "root", v(x, .8, 0));
         s.disc(v(x, .76, 0), UP, .36, .24, 6, i < 6 ? GLOWING : SLATE);
         s.bone("root", "", null);
         for (int k = 0; k < 4; k++) {
            double a = Math.PI * (k * .5 + .25);
            s.bar(v(x + Math.cos(a) * 1.15, .3, Math.sin(a) * 1.0), v(x + Math.cos(a) * .92, 1.7, Math.sin(a) * .86), UP, .14, .14, BRASS);
            s.shard(v(x + Math.cos(a) * .92, 1.6, Math.sin(a) * .86), v(x + Math.cos(a) * 1.05, 2.3, Math.sin(a) * .95), .16, OLDBRASS);
         }
         s.ring(v(x, 1.62, 0), UP, .98, .2, .16, 12, BRASS, 0);
         s.ring(v(x, 1.45, 0), UP, .86, .16, .12, 12, CANVAS, 0);
         // its number, on the arena's side and on the room's
         s.box(x - .42, .5, 1.12, x + .42, 1.02, 1.2, BRASS);
         number(s, x, .76, 1.2, .3, i + 1, SHADE);
         s.box(x - .42, .5, -1.2, x + .42, 1.02, -1.12, BRASS);
         // a tube from above
         s.limb(v(x, 7.4, .9), v(x, 7.4, -.9), .12, OLDBRASS);
         if (i < 6) {
            s.limb(v(x, 7.4, 0), v(x, 4.3, 0), .07, SEAM);
            s.disc(v(x, 4.2, 0), UP, .34, .12, 6, BRASS);
            egg(s, i, x);
         } else {
            // empty: the canvas nest is still pressed in
            s.disc(v(x, 1.5, 0), UP, .74, .14, 7, CANVAS);
            s.disc(v(x, 1.58, 0), UP, .46, .06, 6, SEAM);
            for (int k = 0; k < 3; k++) {
               s.shard(v(x - .3 + k * .3, 1.6, .2 - k * .2), v(x - .1 + k * .32, 1.85 + k * .06, .34 - k * .3), .16, SHELL);
            }
         }
      }
   }

   private static void egg(SculptProps s, int i, double x) {
      s.bone("egg" + i, "root", v(x, 1.5, 0));
      double[][] rounds = {{1.52, .5}, {1.8, .74}, {2.12, .85}, {2.46, .82}, {2.78, .7}, {3.06, .52}, {3.3, .3}};
      for (int k = 0; k < rounds.length; k++) {
         s.disc(v(x, rounds[k][0], 0), UP, rounds[k][1], .34, 7, SHELL);
      }
      // the light of the lamp comes through it, low down
      s.disc(v(x, 1.86, 0), UP, .77, .1, 7, INSIDE);
      s.disc(v(x, 2.2, 0), UP, .868, .05, 7, INSIDE);
      for (int k = 0; k < 7; k++) {
         double a = k * .9 + i, y = 1.7 + .24 * k;
         double r = .87 - Math.abs(y - 2.2) * .28;
         s.bar(v(x + Math.cos(a) * r, y, Math.sin(a) * r), v(x + Math.cos(a + .3) * r, y + .34, Math.sin(a + .3) * r), UP, .2, .06, Floor15Drakes.PLUM);
      }
      // who is in it, dark against the light, turning
      s.bone("child" + i, "egg" + i, v(x, 2.1, 0));
      for (int side = -1; side <= 1; side += 2) {
         s.box(x - .22, 1.84, side * .78, x + .2, 1.96, side * .8, SHADE);
         s.box(x + .1, 1.92, side * .8, x + .3, 2.24, side * .84, SHADE);
      }
   }

   // ---------------------------------------------------------------- the canvas mother

   private static void canvasMother(SculptProps s) {
      s.disc(v(0, .15, 0), UP, 1, .3, 8, OLDBRASS);
      s.disc(v(0, .4, 0), UP, .6, .3, 7, IRON);
      s.limb(v(0, .3, 0), v(0, 5.2, 0), .32, OLDBRASS);
      s.disc(v(0, 2.6, 0), UP, .28, .3, 6, BRASS);
      s.bone("arm", "root", v(0, 5.2, 0));
      s.limb(v(0, 5.2, -2.6), v(0, 5.2, 3.6), .24, DARKWOOD);
      s.disc(v(0, 5.2, 0), v(1, 0, 0), .42, .5, 7, BRASS);
      s.limb(v(0, 5.1, -2.3), v(0, 4, -2.3), .08, SEAM);
      s.disc(v(0, 3.6, -2.3), UP, .55, .9, 7, IRON);
      s.bone("neck", "arm", v(0, 5.2, 3.4));
      double[][] n = {{0, 5.6, 3.1}, {0, 4.9, 4.0}, {0, 4.0, 4.4}, {0, 3.3, 4.4}};
      for (int i = 0; i < 3; i++) {
         Floor06Pipe.round(s, n[i], n[i + 1], 1.05 - .1 * i, CANVAS);
         s.bar(add(n[i], v(0, 0, 1), .5), add(n[i + 1], v(0, 0, 1), .46), v(1, 0, 0), .1, .06, SEAM);
         // stitches across it
         double[] m = mix(n[i], n[i + 1], .5);
         s.box(m[0] - .2, m[1] - .04, m[2] + .46, m[0] + .2, m[1] + .04, m[2] + .56, SEAM);
      }
      s.bone("head", "neck", v(0, 3.3, 4.4));
      Floor06Pipe.round(s, v(0, 3.3, 4.1), v(0, 3.0, 5.1), 1.2, CANVAS);
      Floor06Pipe.round(s, v(0, 3.0, 5.0), v(0, 2.6, 6.0), .82, CANVAS);
      Floor06Pipe.round(s, v(0, 2.62, 5.9), v(0, 2.45, 6.4), .6, CANVAS);
      s.bar(v(0, 3.92, 4.2), v(0, 3.0, 6.1), v(1, 0, 0), .09, .1, SEAM);
      s.bar(v(0, 2.5, 5.2), v(0, 2.2, 6.4), v(1, 0, 0), .5, .16, SEAM);
      for (int side = -1; side <= 1; side += 2) {
         s.disc(v(side * .56, 3.3, 4.8), v(side, .2, .3), .2, .1, 6, SHADE);
         s.disc(v(side * .6, 3.31, 4.82), v(side, .2, .3), .08, .1, 4, LINEN);
         s.shard(v(side * .4, 3.7, 4.2), v(side * .75, 4.5, 3.5), .3, CANVAS);
         // one ear has come undone, and straw shows
         if (side > 0) {
            s.shard(v(.72, 4.4, 3.55), v(.95, 4.7, 3.2), .1, STRAW);
         }
      }
      Floor06Pipe.pipe(s, v(0, 2.55, 6.2), v(0, 1.7, 6.7), .3);
      Floor06Pipe.pipe(s, v(0, 4.4, 1.2), v(0, 2.7, 5.6), .3, .5, true);
      // patches of wear where they have nuzzled
      s.box(-.5, 2.86, 5.3, -.36, 3.1, 5.7, SEAM);
   }

   // ---------------------------------------------------------------- the keeper's bench

   private static void bench(SculptProps s) {
      s.box(-2, .92, -.8, 2, 1.1, .8, DARKWOOD);
      s.box(-1.9, .3, -.7, 1.9, .4, .7, OAK);
      for (int x = -1; x <= 1; x += 2) {
         for (int z = -1; z <= 1; z += 2) {
            s.limb(v(x * 1.8, 0, z * .62), v(x * 1.75, .95, z * .6), .18, DARKWOOD);
         }
      }
      // a bucket and its sponge
      s.disc(v(-1.4, 1.35, .1), UP, .34, .5, 7, SPRUCE);
      s.ring(v(-1.4, 1.5, .1), UP, .36, .05, .08, 10, IRON, 0);
      s.disc(v(-1.4, 1.58, .1), UP, .29, .04, 6, WATER);
      s.box(-1.05, 1.1, .3, -.72, 1.26, .58, STRAW);
      s.ring(v(-1.4, 1.75, .1), v(0, 0, 1), .32, .04, .05, 8, IRON, 0);
      // canvas, folded
      for (int i = 0; i < 4; i++) {
         s.box(-.45 + .03 * i, 1.1 + i * .1, -.55, .4 - .02 * i, 1.19 + i * .1, .2 - .03 * i, i % 2 == 0 ? CANVAS : SEAM);
      }
      // the slate: tallies in chalk, by fives
      double[] a = v(.95, 1.12, -.4), b = v(.95, 1.95, -.72);
      s.bar(a, b, v(1, 0, 0), .84, .08, DARKWOOD);
      s.bar(v(.95, 1.18, -.37), v(.95, 1.9, -.65), v(1, 0, 0), .7, .08, SLATE);
      for (int row = 0; row < 3; row++) {
         for (int k = 0; k < 8 - row * 2; k++) {
            double y = 1.75 - row * .2, z = -.55 + row * .078;
            s.box(.67 + k * .07, y - .06, z, .685 + k * .07, y + .06, z + .012, CHALK);
         }
      }
      // the needles, in their case, shut
      s.box(1.3, 1.1, .05, 1.85, 1.28, .5, LEATHER);
      s.box(1.54, 1.12, .48, 1.62, 1.24, .54, BRASS);
      s.box(.5, 1.1, .3, 1.1, 1.13, .7, LINEN);
      // a stool, pushed back
      s.disc(v(.4, .7, 1.6), UP, .42, .12, 7, OAK);
      for (int k = 0; k < 3; k++) {
         double t = k * 2.1;
         s.limb(v(.4 + Math.cos(t) * .2, .68, 1.6 + Math.sin(t) * .2), v(.4 + Math.cos(t) * .38, 0, 1.6 + Math.sin(t) * .38), .09, DARKWOOD);
      }
   }

   // ---------------------------------------------------------------- the sky, coming down

   static final int SLABS = 26, STAY = 5;

   /** Where a slab lands, and how large it is. The first five stay. */
   static double[] slab(int i) {
      double a = i * 2.4 + hash(i, 1, 5), r = i < STAY ? 4 + 2.1 * i : 2 + 13 * hash(i, 2, 5);
      return v(Math.cos(a) * r, i < STAY ? 2.4 - .16 * i : .7 + 1.1 * hash(i, 3, 5), Math.sin(a) * r);
   }

   /** Slabs of painted plaster, each at the origin and lying flat, sky side up; the client lets them fall from the hole. */
   private static void slabs(SculptProps s) {
      for (int i = 0; i < SLABS; i++) {
         double w = slab(i)[1];
         s.bone("s" + i, "root", v(0, 0, 0));
         for (int k = 0; k < 4; k++) {
            double a = i + k * .8, x = (hash(i, k, 1) - .5) * w * .5, z = (hash(i, k, 2) - .5) * w * .5, l = w * (.4 + .25 * hash(i, k, 3)), h = .006 * k;
            double[] p = v(x - Math.cos(a) * l, .1, z - Math.sin(a) * l), q = v(x + Math.cos(a) * l, .1, z + Math.sin(a) * l);
            s.bar(add(p, UP, .05 + h), add(q, UP, .05 + h), v(Math.sin(a), 0, -Math.cos(a)), w * (.7 - .1 * k), .06, k == 1 && i % 3 == 0 ? CHALK : PAINT);
            s.bar(add(p, UP, -.035 - h), add(q, UP, -.035 - h), v(Math.sin(a), 0, -Math.cos(a)), w * (.72 - .1 * k), .11, CHALK);
         }
         if (i < STAY || i % 4 == 0) {
            s.bar(v(-w * .4, .0, w * .2), v(w * .6, .02, w * .1), UP, .05, .12, LATH);
         }
      }
   }

   /** The cracks that run from the hole to the rim: flat dark bars just under the sky, about M at height 0. */
   private static void crack(SculptProps s) {
      for (int i = 0; i < 11; i++) {
         double a = Math.PI * 2 * i / 11 + .3 * hash(i, 1, 1);
         double[] last = null;
         int n = 6 + (int)(5 * hash(i, 2, 2));
         for (int k = 0; k <= n; k++) {
            double r = 6.5 + k * 3.4, turn = a + (hash(i, k, 3) - .5) * .34;
            r = Math.min(r, 44.5);
            double[] at = v(Math.cos(turn) * r, 26 + 36 * Math.sqrt(1 - r * r / 2116) - .75, Math.sin(turn) * r);
            if (last != null) {
               s.bone("c" + Math.min(5, k / 2), "root", v(0, 0, 0));
               s.bar(last, at, v(-Math.sin(turn), 0, Math.cos(turn)), .62 * (1 - k / (n + 2.0)) + .12, .3, SHADE);
               if (hash(i, k, 8) > .6) {
                  double b = turn + (hash(i, k, 9) > .5 ? .24 : -.24), r2 = Math.min(44.5, r + 3);
                  s.bar(at, v(Math.cos(b) * r2, 26 + 36 * Math.sqrt(1 - r2 * r2 / 2116) - .75, Math.sin(b) * r2), v(-Math.sin(b), 0, Math.cos(b)), .2, .3, SHADE);
               }
            }
            last = at;
         }
      }
   }

   // ---------------------------------------------------------------- gates, shadow, embers

   /** Bars that go up into the wall: across x, their foot at the origin. */
   private static void bars(SculptProps s, double wide, double high) {
      s.bone("gate", "root", v(0, 0, 0));
      int n = (int)Math.round(wide / 1.1);
      for (int i = 0; i <= n; i++) {
         double x = -wide / 2 + wide * i / n;
         s.limb(v(x, .5, 0), v(x, high, 0), .24, IRON);
         s.shard(v(x, .7, 0), v(x, 0, 0), .3, STEEL);
      }
      for (double y = 1.4; y < high; y += 2.9) {
         s.box(-wide / 2, y - .2, -.2, wide / 2, y + .2, .2, OLDBRASS);
         for (int i = 0; i <= n; i++) {
            s.disc(v(-wide / 2 + wide * i / n, y, .2), v(0, 0, 1), .14, .1, 4, BRASS);
         }
      }
      s.disc(v(0, high * .5, .26), v(0, 0, 1), 1, .2, 8, OLDBRASS);
      s.disc(v(0, high * .5, .34), v(0, 0, 1), .7, .2, 7, IRON);
      s.shard(v(-.3, high * .5 - .5, .5), v(.35, high * .5 + .6, .5), .2, BRASS);
   }

   /** Her shadow while she is up there, and the ring where she will come down. */
   static void shade(SculptProps s, String p) {
      s.bone(p + "dark", "root", v(0, 0, 0));
      s.disc(v(0, .03, 0), UP, 1, .012, 9, SHADE);
      s.box(-.22, .05, -2.0, .22, .062, 1.4, SHADE);
      for (int side = -1; side <= 1; side += 2) {
         s.bar(v(side * .3, .04, .3), v(side * 2.5, .04, .1), UP, .012, .8, SHADE);
         s.bar(v(side * .5, .046, -.2), v(side * 2.0, .046, -.9), UP, .012, .7, SHADE);
      }
      // the true one has a head
      s.bone(p + "face", p + "dark", v(0, 0, 1.4));
      s.box(-.14, .07, 1.3, .14, .082, 2.0, SHADE);
      s.box(-.24, .076, 1.9, .24, .088, 2.4, SHADE);
      s.bone(p + "round", "root", v(0, 0, 0));
      double r = Floor15Mother.STOOP_RING;
      s.ring(v(0, .1, 0), UP, r, .22, .06, 46, DANGER, 0);
      // inside this one it is the whole blow
      s.ring(v(0, .09, 0), UP, r * .5, .1, .05, 32, DANGER, .25);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * i / 6;
         s.bar(v(Math.cos(a) * (r - 1.2), .08, Math.sin(a) * (r - 1.2)), v(Math.cos(a) * (r - .1), .08, Math.sin(a) * (r - .1)), UP, .05, .3, DANGER);
      }
   }

   /** Ground that burns violet: low tongues in a ring of glowing cracks. */
   private static void ember(SculptProps s) {
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9 + .4 * hash(i, 1, 1), r = 1.1 + .7 * hash(i, 2, 1);
         s.bar(v(Math.cos(a) * .3, .03 + i * .002, Math.sin(a) * .3), v(Math.cos(a + .2) * r, .03 + i * .002, Math.sin(a + .2) * r), UP, .04, .16, Floor15Drakes.FLAME);
      }
      for (int i = 0; i < 7; i++) {
         double a = i * 2.4, r = .35 + .2 * i, x = Math.cos(a) * r, z = Math.sin(a) * r;
         s.bone("f" + i, "root", v(x, 0, z));
         s.shard(v(x, 0, z), v(x + .1, .7 + .7 * hash(i, 5, 5), z), .34, Floor15Drakes.FLAME);
         s.shard(v(x, 0, z), v(x, .5 + .3 * hash(i, 6, 5), z), .2, Floor06Pipe.SLUG);
      }
   }
}
