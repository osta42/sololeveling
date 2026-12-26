package com.sololeveling;

import static com.sololeveling.Sculpt.v;

/** The carved things of the Root Chapel ({@link Floor09}): its four creatures of root, and what the fight puts on the floor. The fittings are {@link Floor09Hall}. */
final class Floor09Shapes {
   static final Sculpt.Mat BARK = Sculpt.mat(Sculpt.CLOTH, 0, .05, 0x6a3327, 0x5a2a20, 0x783c2e, 0x4f261d), FOLD = Sculpt.mat(Sculpt.CLOTH, 0, .03, 0x33231a, 0x2a1c14, 0x3c2a1f), PEEL = Sculpt.mat(Sculpt.CLOTH, 0, .1, 0x9a5340, 0x8a4838, 0xab6350),
      ROOT = Sculpt.mat(Sculpt.CLOTH, 0, .05, 0x54392a, 0x473023, 0x614433), PALEROOT = Sculpt.mat(Sculpt.CLOTH, 0, .05, 0x8a6a4e, 0x7a5c43, 0x9b7a5b), BIRCH = Sculpt.mat(Sculpt.CLOTH, 0, .1, 0xc4bba9, 0xb5ab98, 0xd2cabb),
      BIRCHB = Sculpt.mat(Sculpt.CLOTH, 0, .1, 0xd6cfc1, 0xc6beaf, 0xe0dacd), BLACKOAK = Sculpt.mat(Sculpt.CLOTH, 0, .1, 0x231d1b, 0x1c1715, 0x2e2623), RINGS = Sculpt.mat(Sculpt.PLANK, 0, .1, 0xc79a68, 0xb88b5a, 0xd4aa78),
      GALL = Sculpt.mat(Sculpt.ROCK, 0, .2, 0xa9702f, 0x945f26, 0xba8240, 0x855220), LEAF = Sculpt.mat(Sculpt.CLOTH, 0, .1, 0xa8431f, 0xbe5a2c, 0x86301a, 0xc9743a), GREY = Sculpt.mat(Sculpt.CLOTH, 0, .05, 0x77736e, 0x6a6662, 0x85817b),
      SAP = Sculpt.mat(Sculpt.GLOW, 1.5, 0, 0x40d08c), SAPLOW = Sculpt.mat(Sculpt.GLOW, .3, 0, 0x2a8a5e), SAPEYE = Sculpt.mat(Sculpt.GLOW, 4, 0, 0x9affcf), SAPPOOL = Sculpt.mat(Sculpt.GLOW, .7, 0, 0x2f9c69),
      WAX = Sculpt.mat(Sculpt.CLOTH, .1, .2, 0xd8cdb0, 0xc9bd9e, 0xe5dcc3), FLAME = Sculpt.mat(Sculpt.GLOW, 6, 0, 0xffc060), FLAMEIN = Sculpt.mat(Sculpt.GLOW, 6, 0, 0xfff0c0), BLUE = Sculpt.mat(Sculpt.GLOW, 4, 0, 0x5a78ff),
      HOLLOW = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x0b0a08, 0x0e0c0a), WHITE = Sculpt.mat(Sculpt.GLOW, 8, 0, 0xf4f8ff), WARN = Sculpt.mat(Sculpt.GLOW, 4, 0, 0xffb040), EMBER = Sculpt.mat(Sculpt.GLOW, 4, 0, 0xff6a20);

   private Floor09Shapes() {
   }

   static void draw(String name, SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      switch (name) {
         case "kneeler" -> kneeler(s);
         case "censer" -> censer(s);
         case "verger" -> verger(s);
         case "graft" -> graft(s);
         case "burl" -> burl(s, false);
         case "knot" -> burl(s, true);
         case "drop" -> drop(s);
         case "splash" -> pool(s, 24, 5);
         case "fence" -> fence(s);
         case "spike" -> spike(s);
         case "coal" -> coal(s);
         case "pew" -> {
            s.bone("all", "root", v(0, 0, 0));
            pew(s, "a", "b", "all", 0, 0, 0);
         }
         case "altar" -> Floor09Hall.altar(s);
         case "glow" -> Floor09Hall.glow(s);
         case "hall" -> Floor09Hall.hall(s);
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- how wood is carved

   static double h(int a, int b) {
      return Sculpt.hash(a, b, 91);
   }

   /** A root: a bent line of tapering pieces through points, from width a to width b. */
   static void root(SculptProps s, double a, double b, Sculpt.Mat m, double[]... p) {
      for (int i = 0; i + 1 < p.length; i++) {
         double w = a + (b - a) * i / (p.length - 1), n = a + (b - a) * (i + 1) / (p.length - 1);
         double[] d = Sculpt.norm(Sculpt.sub(p[i + 1], p[i]));
         // each piece reaches a little into the next, so no joint gapes
         double[] end = v(p[i + 1][0] + d[0] * n * .4, p[i + 1][1] + d[1] * n * .4, p[i + 1][2] + d[2] * n * .4);
         double[] mid = Sculpt.mix(p[i], end, .52), side = Math.abs(d[1]) > .8 ? v(1, 0, .3) : v(.2, 1, 0);
         s.bar(p[i], mid, side, w, w * .86, m);
         s.bar(mid, end, side, (w + n) / 2 * .93, (w + n) / 2 * .8, m);
      }
   }

   /** A long plate of bark, thicker in its middle, with a lifted edge. */
   static void plate(SculptProps s, double[] a, double[] b, double[] side, double w, double t, Sculpt.Mat m) {
      s.bar(a, b, side, w, t, m);
      double[] n = Sculpt.norm(Sculpt.cross(side, Sculpt.norm(Sculpt.sub(b, a))));
      double k = t * .55;
      s.bar(v(a[0] + n[0] * k, a[1] + n[1] * k, a[2] + n[2] * k), Sculpt.mix(v(a[0] + n[0] * k, a[1] + n[1] * k, a[2] + n[2] * k), v(b[0] + n[0] * k, b[1] + n[1] * k, b[2] + n[2] * k), .82), side, w * .55, t * .8, m);
   }

   static void candle(SculptProps s, double x, double y, double z, double high, double w, boolean lit) {
      s.limb(v(x, y, z), v(x, y + high, z), w, WAX);
      s.box(x - w * .72, y, z - w * .62, x + w * .62, y + high * .22, z + w * .7, WAX);
      if (lit) {
         flame(s, x, y + high, z, w, FLAME);
      }
   }

   /** It leans to the north, as every flame here does. */
   static void flame(SculptProps s, double x, double y, double z, double w, Sculpt.Mat m) {
      s.bar(v(x, y + w * .1, z), v(x, y + w * 1.5, z - w * .3), v(1, 0, .4), w * .62, w * .62, m);
      s.bar(v(x, y + w * 1.2, z - w * .22), v(x, y + w * 2.5, z - w * .62), v(1, 0, -.6), w * .34, w * .34, m == FLAME ? FLAMEIN : m);
   }

   // ---------------------------------------------------------------- the Kneeler

   private static void kneeler(SculptProps s) {
      s.bone("hips", "root", v(0, 8, -2));
      for (int q = -1; q <= 1; q += 2) {
         root(s, 5.2, 4.4, BARK, v(q * 2.6, 9.5, -2), v(q * 4.4, 6, 3.6), v(q * 4.8, 2.4, 6.6));
         root(s, 4.6, 2.2, BARK, v(q * 4.8, 2.3, 6.8), v(q * 5, 1.9, 0), v(q * 5.5, 1.4, -7), v(q * 7.4, 1, -12.4));
         plate(s, v(q * 4.7, 3.6, 7.8), v(q * 4.4, 6.8, 4.6), v(1, 0, 0), 4.6, 1.2, PEEL);
         for (int i = 0; i < 4; i++) {
            double x = q * (5.4 + i * .5), z = 5 - i * 4.4;
            root(s, 1.5, .5, ROOT, v(x, 2, z), v(x + q * (2.4 + h(i, q + 3)), 1.1, z - 1.6), v(x + q * (4 + 2 * h(i, q + 5)), .4, z - 4.6));
         }
      }
      s.disc(v(0, 8.6, -2.4), v(0, 1, .15), 5.1, 4.6, 5, FOLD);
      // what trails behind
      for (int i = 0; i < 7; i++) {
         double x = (i - 3) * 1.7;
         root(s, 2, .5, i % 2 == 0 ? BARK : ROOT, v(x, 6.4, -4.8), v(x * 1.4, 2.6, -9), v(x * 1.8 + h(i, 1) * 2 - 1, .7, -14 - 4 * h(i, 2)), v(x * 2 + h(i, 4) * 3 - 1.5, .4, -18.5 - 4 * h(i, 3)));
      }
      s.bone("torso", "hips", v(0, 9.5, -2));
      // five strands wound up the back, a seam left open in front
      double[][] foot = {{-3.6, 1}, {3.6, 1}, {-3.8, -3.4}, {3.8, -3.4}, {0, -5}};
      for (int i = 0; i < 5; i++) {
         double x = foot[i][0], z = foot[i][1], t = i < 2 ? 1.2 : -1.3;
         root(s, 4.6, 3.8, i == 4 ? FOLD : BARK, v(x, 9, z - 1), v(x * 1.18 + t, 14, z - 1.6), v(x * 1.3 - t * .4, 19.4, z - 1), v(x * .92, 24.2, z + 1.4));
      }
      s.box(-2.3, 10, -2.4, 2.3, 23, .5, HOLLOW);
      for (int i = 0; i < 4; i++) {
         s.bar(v((i % 2 - .5) * .9, 10.6 + i * 3, .8), v((i % 2 - .5) * -.8, 13.8 + i * 3, .9), v(1, 0, 0), 1.5 - i * .15, .7, SAP);
      }
      for (int i = 0; i < 5; i++) {
         plate(s, v((i - 2) * 1.1, 12 + i * 2.4, -6.6 + i * .5), v((i - 2) * -.7, 17.2 + i * 2.1, -5.6 + i * .7), v(1, 0, 0), 6.8 - i * .5, 1.1, i % 2 == 0 ? PEEL : BARK);
      }
      for (int q = -1; q <= 1; q += 2) {
         plate(s, v(q * 5, 21, 1), v(q * 7.4, 25.4, -1), v(0, .2, 1), 6.2, 1.8, PEEL);
         root(s, 1.4, .4, ROOT, v(q * 4.6, 24, -2), v(q * 6.6, 27.4, -4), v(q * 6.3, 30, -6.4));
      }
      s.bone("hood", "torso", v(0, 25, .6));
      s.limb(v(0, 23, 0), v(0, 27, 1), 4.4, FOLD);
      s.box(-2.7, 26, -1.4, 2.7, 32, 3.4, HOLLOW);
      s.box(-1.9, 28.1, 3.2, -.7, 29.2, 3.9, SAPEYE);
      s.box(.7, 28.1, 3.2, 1.9, 29.2, 3.9, SAPEYE);
      s.box(-1.7, 26.6, 2.6, 1.7, 27.3, 3.5, SAPLOW);
      for (int q = -1; q <= 1; q += 2) {
         s.bar(v(q * 3.4, 25, 1), v(q * 3.2, 33, 1.2), v(0, 0, 1), 6.4, 1.6, BARK);
         s.bar(v(q * 3.1, 26, 4.4), v(q * 1.4, 34.2, 4.8), v(1, 0, .5), 2.3, 1.7, PEEL);
         root(s, 1.2, .3, ROOT, v(q * 3.6, 27, 3), v(q * 4.8, 24.4, 4.4), v(q * 4.4, 21.4, 5.4));
      }
      s.bar(v(0, 25, -2.6), v(0, 33.6, -2.2), v(1, 0, 0), 6.4, 1.8, BARK);
      s.bar(v(0, 32.4, -3), v(0, 35.4, 5.6), v(1, 0, 0), 5.6, 1.7, PEEL);
      s.bar(v(0, 33, -2), v(0, 37.4, -6.4), v(1, 0, 0), 3.2, 1.6, BARK);
      s.bar(v(0, 37, -6), v(0, 38.6, -9.6), v(1, 0, 0), 1.5, 1, ROOT);
      // both arms end in one pair of joined hands
      s.bone("arms", "torso", v(0, 23.4, .4));
      for (int q = -1; q <= 1; q += 2) {
         root(s, 3.8, 3, BARK, v(q * 6, 23.6, .2), v(q * 8.2, 18.6, 3), v(q * 7, 14.8, 6.8));
         root(s, 3.2, 2.7, BARK, v(q * 7, 14.8, 6.8), v(q * 4.6, 16, 10), v(q * 1.9, 18, 12.4));
         s.bar(v(q * 1.5, 16, 12.2), v(q * 1.1, 23, 14), v(0, 0, 1), 5.2, 2.2, PEEL);
         for (int i = 0; i < 4; i++) {
            s.shard(v(q * 1, 22, 12.4 + i * 1.2), v(q * (.3 + .3 * h(i, q + 9)), 28 - Math.abs(i - 1.4) * 1.2, 13 + i * 1.3), 1.3, i % 2 == 0 ? PEEL : BARK);
         }
         root(s, 1.1, .4, ROOT, v(q * 2, 17, 11.4), v(q * 3.6, 18.6, 13.6), v(q * 2.4, 20.6, 15.4));
         root(s, 1.3, .3, ROOT, v(q * 7.2, 15, 6.4), v(q * 8.4, 12, 5), v(q * 8, 9, 6));
      }
      s.box(-.35, 17, 12, .35, 24, 14.6, SAPLOW);
   }

   // ---------------------------------------------------------------- the Censer

   private static void censer(SculptProps s) {
      s.bone("all", "root", v(0, 20, 0));
      s.bone("cord", "all", v(0, 29, 0));
      double[] last = v(0, 28, 0);
      for (int i = 0; i < 18; i++) {
         double[] to = v(Math.sin(i * 1.3) * 1.5, 40 + i * 13, Math.cos(i * 1.7) * 1.4);
         s.limb(last, to, 2.6 - i * .11, i % 3 == 0 ? BARK : ROOT);
         if (i % 2 == 0) {
            root(s, .9, .3, ROOT, Sculpt.mix(last, to, .5), v(last[0] + 2.4 * (h(i, 3) - .5) * 2, last[1] + 3, 2.6), v(last[0] + 3 * (h(i, 4) - .5) * 2, last[1] - 2, 3.4));
         }
         last = to;
      }
      s.bone("gall", "all", v(0, 20, 0));
      double[] rad = {5.4, 8.6, 10.3, 10.8, 10.1, 8.2, 5};
      for (int i = 0; i < 7; i++) {
         s.disc(v(h(i, 1) * .7 - .35, 11.4 + i * 2.9, h(i, 2) * .7 - .35), v(.05 * (h(i, 5) - .5), 1, .05), rad[i], 3.05, 5, GALL);
      }
      s.disc(v(0, 20, 0), v(0, 1, 0), 8, 14, 4, SAPLOW);
      for (int i = 0; i < 17; i++) {
         double a = i * 2.4 + .3, y = 13.4 + 12.6 * h(i, 7), r = 10.9 - Math.pow(Math.abs(y - 20) / 9, 2) * 4.4, c = Math.cos(a), q = Math.sin(a);
         double w = .55 + 1.15 * Math.pow(h(i, 8), 2);
         double[] n = v(c, (y - 20) * .07, q);
         s.disc(v(c * r, y, q * r), n, w + .85, 1.5, 4, i % 2 == 0 ? FOLD : PALEROOT);
         s.disc(v(c * (r + .1), y, q * (r + .1)), n, w + .2, 1.9, 4, HOLLOW);
         s.disc(v(c * (r + .15), y - w * .2, q * (r + .15)), n, w * .7, 2.1, 3, i % 3 == 0 ? SAP : SAPPOOL);
      }
      // warts and a split, so that it is no ball
      for (int i = 0; i < 9; i++) {
         double a = i * 1.7 + 1, y = 13 + 13 * h(i, 27), r = 10.2 - Math.pow(Math.abs(y - 20) / 9, 2) * 4, c = Math.cos(a), q = Math.sin(a);
         s.shard(v(c * r, y, q * r), v(c * (r + 1.7 + 1.6 * h(i, 28)), y + 1.4, q * (r + 1.7 + 1.6 * h(i, 28))), 2.9, GALL);
      }
      // the cup it hangs in, and a crust of bark
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6, c = Math.cos(a), q = Math.sin(a);
         root(s, 2.4, .8, BARK, v(c * .8, 31, q * .8), v(c * 5, 29.8, q * 5), v(c * 8.6, 25.6, q * 8.6), v(c * 10.6, 20.4, q * 10.6));
         plate(s, v(c * 9.3, 15.4, q * 9.3), v(c * 10.4, 19.4, q * 10.4), v(-q, 0, c), 5, 1.1, i % 2 == 0 ? GALL : PALEROOT);
      }
      s.disc(v(0, 30, 0), v(0, 1, 0), 2.6, 2.6, 4, FOLD);
      for (int i = 0; i < 5; i++) {
         double a = Math.PI * 2 * i / 5 + .5, c = Math.cos(a), q = Math.sin(a);
         s.bone("f" + i, "gall", v(c * 6.4, 13, q * 6.4));
         root(s, 2.8, 2, BARK, v(c * 5.4, 14, q * 5.4), v(c * 9.4, 10, q * 9.4), v(c * 9.8, 6.4, q * 9.8));
         s.bone("g" + i, "f" + i, v(c * 9.8, 6.4, q * 9.8));
         root(s, 2, .5, PEEL, v(c * 9.8, 6.8, q * 9.8), v(c * 8.6, 3, q * 8.6), v(c * 5.6, .4, q * 5.6));
      }
      // when it breaks: two halves lie open, and one stub still burns
      s.bone("husk", "root", v(0, 0, 0));
      for (int q = -1; q <= 1; q += 2) {
         for (int i = 0; i < 4; i++) {
            double r = 9.6 - i * i * .7;
            for (int k = 0; k < 5; k++) {
               double a = Math.PI * (k + .5) / 5 - Math.PI / 2;
               s.bar(v(q * (3 + i * 2.2), 1.4 + i * .8 + r * .42 * (1 - Math.cos(a)), Math.sin(a) * r), v(q * (5.4 + i * 2.2), 1 + i * 2 + r * .42 * (1 - Math.cos(a)), Math.sin(a) * r * .92), v(0, .3, 1), r * .66, 1, k % 2 == 0 ? GALL : FOLD);
            }
         }
      }
      candle(s, 0, .4, 0, 3.4, 2, true);
   }

   // ---------------------------------------------------------------- the Verger

   private static void verger(SculptProps s) {
      s.bone("body", "root", v(0, 0, 0));
      s.bone("core", "body", v(0, 0, 0));
      s.limb(v(0, 2, 0), v(0, 36, 0), 7, HOLLOW);
      for (int i = 0; i < 5; i++) {
         s.box(-.5 + (i % 2) * .4, 6 + i * 5.4, 3.2, .7 + (i % 2) * .4, 10.4 + i * 5.4, 4, SAPLOW);
      }
      // a robe of plates in eight parts, each falling open by itself
      for (int k = 0; k < 8; k++) {
         double a = Math.PI * 2 * (k + .5) / 8, c = Math.cos(a), q = Math.sin(a), side = 1.7 * h(k, 1);
         s.bone("s" + k, "body", v(c * 8, 1, q * 8));
         double[] t = v(-q, 0, c);
         for (int row = 0; row < 4; row++) {
            double y0 = Math.max(.4, row * 9.6 - 1.4), y1 = row * 9.6 + 10.6, r0 = 14.4 - row * 2.15, r1 = 12.6 - row * 2.1;
            double o = (h(k, row + 3) - .5) * 1.4;
            plate(s, v(c * (r0 + o) + t[0] * side * .5, y0, q * (r0 + o) + t[2] * side * .5), v(c * r1, y1, q * r1), t, 11.4 - row * 1.5, 1.5, (k + row) % 3 == 0 ? PEEL : row == 0 ? FOLD : BARK);
            s.bar(v(c * (r0 + .6) + t[0] * 4, y0 + 1, q * (r0 + .6) + t[2] * 4), v(c * (r1 + .4) + t[0] * 3, y1 - 2, q * (r1 + .4) + t[2] * 3), t, 2.4, 1.6, FOLD);
         }
         // the hem frays into roots
         for (int i = 0; i < 2; i++) {
            double b = a + (i - .5) * .5, x = Math.cos(b), z = Math.sin(b);
            root(s, 1.8, .4, ROOT, v(x * 13, 3, z * 13), v(x * 16.4, 1, z * 16.4), v(x * 19.6 + h(k, i + 11) * 2, .4, z * 19.6 - 1.6));
         }
      }
      // the train
      s.bone("train", "body", v(0, 4, -10));
      for (int i = 0; i < 5; i++) {
         double x = (i - 2) * 4.4;
         plate(s, v(x, 6, -11), v(x * 1.3, 1.1, -22 + Math.abs(i - 2) * 1.4), v(1, 0, 0), 5, 1.2, i % 2 == 0 ? BARK : FOLD);
         root(s, 1.5, .4, ROOT, v(x * 1.3, 1.2, -20), v(x * 1.45, .6, -25), v(x * 1.5 + h(i, 21) * 2, .4, -29));
      }
      s.bone("chest", "body", v(0, 36, 0));
      s.limb(v(0, 30, 0), v(0, 47, -1), 9, FOLD);
      for (int q = -1; q <= 1; q += 2) {
         for (int i = 0; i < 4; i++) {
            plate(s, v(q * (1.8 + i * 1.7), 34 + i * .9, 5.6 - i * .8), v(q * (2.6 + i * 1.9), 46.6 - i * 1.1, 3.6 - i * 1.6), v(1, 0, -q * (.2 + i * .25)), 3.6, 1.3, i % 2 == 0 ? PEEL : BARK);
            plate(s, v(q * (1.5 + i * 1.8), 35, -5.6 + i * .5), v(q * (2 + i * 2), 47 - i * .8, -4.6 + i * .9), v(1, 0, q * .2 * i), 4, 1.3, i % 2 == 0 ? BARK : FOLD);
         }
         // mantle over the shoulder
         for (int i = 0; i < 3; i++) {
            plate(s, v(q * 4.5, 48.6 - i * .6, 2.4 - i * 2.6), v(q * (11.6 - i * .3), 42.2 - i * .5, 3.2 - i * 3.2), v(0, .2, 1), 4.6, 1.5, i == 1 ? PEEL : BARK);
         }
      }
      s.ring(v(0, 47.6, -.6), v(0, 1, .1), 5.6, 1.6, 1.6, 10, Sculpt.OLDBRASS, 0);
      s.bone("head", "chest", v(0, 48, 0));
      // the finial of a pew, hollow, with one upright slit
      s.disc(v(0, 49, 0), v(0, 1, 0), 4, 1.6, 5, FOLD);
      s.disc(v(0, 50.6, 0), v(0, 1, 0), 2.8, 2.2, 5, BARK);
      double[] r = {3.8, 5.2, 5.4, 4.7, 3.4, 2};
      for (int i = 0; i < 6; i++) {
         s.disc(v(0, 52.6 + i * 1.9, 0), v(0, 1, 0), r[i], 2, 5, i % 2 == 0 ? BARK : PEEL);
      }
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * (i + .5) / 6 + Math.PI / 2, c = Math.cos(a), q = Math.sin(a);
         root(s, 1.9, .9, BARK, v(c * 3.4, 51.4, q * 3.4), v(c * 6.4, 55.6, q * 6.4), v(c * 4.6, 60.4, q * 4.6), v(c * 1.4, 64.4, q * 1.4));
      }
      s.shard(v(0, 62, 0), v(0, 70, -.6), 2.4, PEEL);
      s.box(-1.1, 52.6, 4.6, 1.1, 61.4, 5.7, HOLLOW);
      s.box(-.45, 53.2, 5.2, .45, 60.8, 6, SAPEYE);
      s.bone("armL", "chest", v(-9.4, 44.4, 0));
      root(s, 4.6, 3.6, BARK, v(-9.2, 44.6, 0), v(-12.2, 37.6, 1), v(-11.6, 30.4, 4.6));
      for (int i = 0; i < 4; i++) {
         plate(s, v(-13.8 + i * 1.5, 34.4 - i * .4, 1.4 + i * 1.4), v(-13.6 + i * 1.6, 22.4 + i * 1.5, 2 + i * 1.7), v(1, 0, -.8), 3.6, 1, i % 2 == 0 ? BARK : FOLD);
      }
      for (int i = 0; i < 4; i++) {
         s.shard(v(-12.6 + i * .9, 30, 5 + i * .4), v(-13 + i * 1.3, 23.6 - (i % 2), 7.2 + i * .5), 1.3, PEEL);
      }
      // the pew it pulls out of the floor: "grip" keeps it level, whatever the arm does
      s.bone("grip", "armL", v(-12, 25, 7));
      pew(s, "pew", "pew", "grip", -12, 23, 9);
      s.bone("armR", "chest", v(9.4, 44.4, 0));
      root(s, 4.6, 3.8, BARK, v(9.2, 44.6, 0), v(12.8, 38.4, .6), v(13, 33, 3.6));
      s.bone("foreR", "armR", v(13, 33, 3.6));
      root(s, 3.8, 3, PEEL, v(13, 33.4, 3.4), v(13.2, 31.4, 7), v(13, 31, 10.6));
      for (int i = 0; i < 4; i++) {
         plate(s, v(10.8 + i * 1.5, 34, 4), v(11 + i * 1.5, 25 + (i % 2) * 2, 5.4), v(1, 0, .2), 2.6, 1, i % 2 == 0 ? BARK : FOLD);
      }
      s.bone("rod", "foreR", v(13, 31, 10.6));
      double[] p = v(13, .6, 10.6);
      for (int i = 1; i <= 8; i++) {
         double[] n = v(13 + Math.sin(i * 1.4) * .5, .6 + i * 8.4, 10.6 + Math.cos(i * 1.9) * .5);
         s.limb(p, n, 2.5 - i * .1, i % 2 == 0 ? BARK : PEEL);
         if (i % 2 == 1) {
            s.disc(v(p[0], p[1] + 5, p[2]), v(0, 1, 0), 1.9, 1.2, 4, FOLD);
         }
         p = n;
      }
      // roots of the hand grown round it
      for (int i = 0; i < 4; i++) {
         s.disc(v(13, 28.8 + i * 1.7, 10.6), v(.2 - i * .1, 1, .2), 2.4, 1.1, 4, i % 2 == 0 ? PEEL : BARK);
      }
      s.ring(v(13, 70.6, 10.6), v(0, 1, 0), 5.4, 1.1, 1.4, 14, Sculpt.BRASS, 0);
      s.disc(v(13, 67.6, 10.6), v(0, 1, 0), 2.4, 2.4, 5, Sculpt.OLDBRASS);
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * 2 * i / 3 + .5, x = 13 + Math.cos(a) * 5.4, z = 10.6 + Math.sin(a) * 5.4;
         s.limb(v(13, 68, 10.6), v(x, 70.4, z), 1, Sculpt.BRASS);
         s.disc(v(x, 71.6, z), v(0, 1, 0), 1.9, .7, 4, Sculpt.BRASS);
         candle(s, x, 71.8, z, 4.4 + i * .8, 1.7, false);
         s.bone("flame" + i, "rod", v(x, 76.2 + i * .8, z));
         flame(s, x, 76.2 + i * .8, z, 2, FLAME);
         s.bone("rod", "foreR", null);
      }
   }

   // ---------------------------------------------------------------- the Graft

   private static void graft(SculptProps s) {
      for (int q = -1; q <= 1; q += 2) {
         s.bone(q < 0 ? "legL" : "legR", "root", v(q * 6.4, 23, -1));
         root(s, 10.4, 7.6, BARK, v(q * 6, 24, -1), v(q * 8.4, 14.6, 1), v(q * 8.2, 5.2, 0));
         plate(s, v(q * 9.4, 6, 4.6), v(q * 8.6, 18, 5), v(1, 0, 0), 6.4, 1.6, PEEL);
         for (int i = 0; i < 5; i++) {
            double a = Math.PI * (.05 + i * .24) * (q < 0 ? 1 : 1), c = Math.cos(a) * 1.0, z = Math.sin(a);
            root(s, 3.6, 1, i % 2 == 0 ? BARK : ROOT, v(q * 8.2, 5, 0), v(q * 8.2 + c * 6, 2.6, z * 6.4 - 1), v(q * 8.2 + c * 10.4, .7, z * 11 - 1.6));
         }
         // a hoop of brass and a strap, where it was fitted to the leg
         s.ring(v(q * 8.4, 12.4, .8), v(0, 1, 0), 5.7, 1.1, 1.8, 9, Sculpt.OLDBRASS, 0);
      }
      s.bone("body", "root", v(0, 22, 0));
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9 + .2, c = Math.cos(a), q = Math.sin(a), tw = .35;
         double c1 = Math.cos(a + tw), q1 = Math.sin(a + tw), c2 = Math.cos(a + tw * 2), q2 = Math.sin(a + tw * 2);
         root(s, 8, 7, i % 4 == 3 ? FOLD : i % 4 == 1 ? PEEL : BARK, v(c * 8.4, 18, q * 7), v(c1 * 9.4, 30, q1 * 7.8), v(c2 * 10.6, 42, q2 * 8.4), v(c2 * 8.4, 54, q2 * 6.8));
      }
      s.limb(v(0, 18, 0), v(0, 55, 0), 13, FOLD);
      // bandage wound crooked round it
      double[][] band = {{25.4, 11.4, .1}, {28.4, 12, -.08}, {41.6, 13.6, .13}, {44.8, 13.8, .02}, {48, 13.2, -.12}};
      for (int i = 0; i < band.length; i++) {
         s.ring(v(0, band[i][0], 0), v(band[i][2], 1, band[i][2] * .7), band[i][1], 1.1, 3.9, 14, Sculpt.BANDAGE, 0);
      }
      s.bar(v(-9, 26, 9.6), v(8, 46, 12.2), v(1, -.6, 0), 3.6, 1.2, Sculpt.BANDAGE);
      s.bar(v(9.6, 27, 9.4), v(11, 13, 8.2), v(1, 0, 0), 2.8, .6, Sculpt.BANDAGE);
      // a wet seam, and the staples that hold it
      s.box(-1.2, 24, 10.4, 1.2, 50, 12.4, SAPLOW);
      for (int i = 0; i < 6; i++) {
         double y = 26 + i * 4.4, t = (h(i, 2) - .5) * 1.6;
         s.bar(v(-4.4, y - t, 13.4), v(4.4, y + t, 13.4), v(0, 1, 0), 1.3, 1.1, Sculpt.BRASS);
         s.limb(v(-4.2, y - t, 13.4), v(-3.8, y - t, 10), 1, Sculpt.BRASS);
         s.limb(v(4.2, y + t, 13.4), v(3.8, y + t, 10), 1, Sculpt.BRASS);
      }
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6 + .8;
         s.shard(v(Math.cos(a) * 8, 53, Math.sin(a) * 6.4), v(Math.cos(a) * 10.4, 59 + 3 * h(i, 6), Math.sin(a) * 8.4), 3, i % 2 == 0 ? BARK : FOLD);
      }
      s.bone("head", "body", v(0, 54, 0));
      root(s, 8.6, 9.4, BARK, v(0, 52, -1.4), v(0, 58, .4), v(0, 62, 4.4));
      double[] n = v(0, .22, 1);
      s.disc(v(0, 62.4, 6.4), n, 7.4, 3, 7, FOLD);
      s.disc(v(0, 62.6, 7.4), n, 6.5, 2.6, 7, RINGS);
      for (int i = 1; i < 4; i++) {
         s.ring(v(.3 * i, 62.9 - i * .1, 8.9), n, 1.4 * i, .45, .5, 8 + i * 2, FOLD, 0);
      }
      s.disc(v(.3, 62.9, 8.8), n, .8, .9, 4, SAPLOW);
      s.bar(v(-3.6, 67, 7.6), v(2.4, 58, 9.6), v(1, .5, 0), .5, .5, HOLLOW);
      for (int i = 0; i < 5; i++) {
         double a = Math.PI * (.1 + i * .2);
         s.shard(v(Math.cos(a) * 6, 62 + Math.sin(a) * 5, 4.4), v(Math.cos(a) * 9.4, 62 + Math.sin(a) * 9.6, 1.4 - i), 2.2, BARK);
      }
      // the pale arm: birch, long and thin
      s.bone("pale", "body", v(-11.6, 50, 1));
      s.disc(v(-11.4, 50, 1), v(1, .2, 0), 5, 3, 5, Sculpt.BANDAGE);
      root(s, 5, 4, BIRCH, v(-11, 50, 1), v(-17.6, 44, 1.6), v(-20.4, 34, 3));
      for (int i = 0; i < 5; i++) {
         s.box(-16.4 - i * .8, 45.4 - i * 2.4, 3.4, -13.4 - i, 45.9 - i * 2.4, 4.6 + i * .1, HOLLOW);
      }
      s.bone("pale2", "pale", v(-20.4, 34, 3));
      root(s, 4, 3, BIRCHB, v(-20.4, 34.6, 3), v(-21, 25, 5.6), v(-19.4, 16.6, 8.4));
      s.disc(v(-20.4, 34, 3), v(0, 1, .2), 2.9, 2.2, 4, BIRCH);
      s.bone("pale3", "pale2", v(-19.4, 16.6, 8.4));
      for (int i = 0; i < 4; i++) {
         root(s, 1.9, .5, i % 2 == 0 ? BIRCHB : BIRCH, v(-19.4 + (i - 1.5) * .8, 17, 8.4), v(-19.4 + (i - 1.5) * 1.8, 10, 10.4 + h(i, 31) * 2), v(-19 + (i - 1.5) * 1.5, 4.4, 9.8 + h(i, 32) * 2), v(-18.6 + (i - 1.5) * 2.2, 1.4, 13 + h(i, 33) * 3));
      }
      // the black arm: oak, short, an axe of itself
      s.bone("black", "body", v(12.4, 51, 0));
      s.disc(v(12, 51, 0), v(1, .1, 0), 6.4, 3.4, 5, Sculpt.BANDAGE);
      root(s, 9.6, 9, BLACKOAK, v(11.6, 51, 0), v(18.4, 45.4, 1), v(19.6, 37, 3));
      s.ring(v(18.6, 44, 1.2), v(.4, 1, 0), 5.8, 1.2, 2, 9, Sculpt.BRASS, 0);
      s.bone("black2", "black", v(19.6, 37, 3));
      root(s, 9, 11, BLACKOAK, v(19.6, 38, 3), v(19.6, 29, 5), v(19, 21, 7));
      s.bar(v(19, 27, 6), v(19, 13.4, 8), v(1, 0, 0), 9.6, 8.6, BLACKOAK);
      s.bar(v(19, 19, 12.4), v(19, 12, 13), v(1, 0, 0), 5.4, 5, BLACKOAK);
      for (int i = 0; i < 5; i++) {
         s.shard(v(16 + i * 1.5, 16, 7 + (i % 2) * 5), v(14.6 + i * 2.1, 8.4 + (i % 3), 8.6 + (i % 2) * 6), 2.6, BLACKOAK);
      }
      s.disc(v(19, 25, 10.4), v(0, .2, 1), 2.6, 1.4, 5, RINGS);
      // the red arm: mangrove, low at the ribs, a root like a claw
      s.bone("red", "body", v(9.6, 37, 6));
      s.disc(v(9.4, 37, 6), v(1, 0, .6), 4.6, 2.6, 5, Sculpt.BANDAGE);
      root(s, 5.4, 4.6, PEEL, v(9, 37, 6), v(13.4, 31.4, 12), v(11.4, 25, 16.4));
      s.bone("red2", "red", v(11.4, 25, 16.4));
      root(s, 4.6, 4, PEEL, v(11.4, 25.6, 16.2), v(10, 18, 18.4), v(8.6, 12.4, 19));
      for (int i = 0; i < 5; i++) {
         double a = Math.PI * 2 * i / 5, c = Math.cos(a), q = Math.sin(a);
         root(s, 2.4, .6, i % 2 == 0 ? BARK : PEEL, v(8.6 + c, 13, 19 + q), v(8.6 + c * 5.4, 8.6, 19 + q * 5.4), v(8.4 + c * 5.8, 4, 19.4 + q * 5.8), v(8.2 + c * 3, .8, 20 + q * 3));
      }
      // what is left where an arm was
      stump(s, "paleOff", v(-11, 50, 1), v(-1, .1, .1));
      stump(s, "blackOff", v(12, 51, 0), v(1, .1, 0));
      stump(s, "redOff", v(9.2, 37, 6.6), v(.8, -.1, .7));
   }

   private static void stump(SculptProps s, String bone, double[] at, double[] to) {
      s.bone(bone, "body", at);
      double[] n = Sculpt.norm(to), u = Sculpt.norm(Sculpt.cross(v(0, 1, 0), n)), w = Sculpt.cross(n, u);
      s.disc(at, n, 3.4, 3.4, 5, FOLD);
      s.disc(v(at[0] + n[0] * 1.7, at[1] + n[1] * 1.7, at[2] + n[2] * 1.7), n, 2.4, .9, 5, SAP);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6, c = Math.cos(a) * 3, q = Math.sin(a) * 3, l = 3 + 3.4 * h(i, 41);
         double[] b = v(at[0] + u[0] * c + w[0] * q, at[1] + u[1] * c + w[1] * q, at[2] + u[2] * c + w[2] * q);
         s.shard(b, v(b[0] + n[0] * l, b[1] + n[1] * l, b[2] + n[2] * l), 1.5, i % 2 == 0 ? PEEL : BARK);
      }
      s.limb(v(at[0] + n[0] * 2, at[1] - 1, at[2] + n[2] * 2), v(at[0] + n[0] * 3, at[1] - 7, at[2] + n[2] * 3), .8, SAP);
   }

   // ---------------------------------------------------------------- what the fight puts down

   /** Green on the ground: a ragged flat pool with a brighter heart. */
   private static void pool(SculptProps s, double r, int turns) {
      s.bone("pool", "root", v(0, 0, 0));
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9, l = r * (.62 + .3 * h(i, 51)), x = Math.cos(a) * l * .55, z = Math.sin(a) * l * .55;
         s.disc(v(x, .3 + i * .03, z), v(0, 1, 0), r * (.34 + .16 * h(i, 52)), .5, 4, SAPPOOL);
      }
      s.disc(v(0, .7, 0), v(0, 1, 0), r * .52, .5, turns, SAPPOOL);
      s.disc(v(r * .06, .95, -r * .05), v(0, 1, 0), r * .3, .4, turns, SAP);
      for (int i = 0; i < 7; i++) {
         double a = i * 2.4, l = r * (.2 + .6 * h(i, 53));
         s.disc(v(Math.cos(a) * l, 1.1, Math.sin(a) * l), v(0, 1, 0), .8 + 1.1 * h(i, 54), .8, 3, SAP);
      }
   }

   private static void burl(SculptProps s, boolean knot) {
      pool(s, knot ? 26 : 62, 7);
      s.bone("whole", "root", v(0, 14, 0));
      double[] r = {15, 18.6, 18.8, 16, 11};
      for (int i = 0; i < 5; i++) {
         s.disc(v(h(i, 1) * 2 - 1, 3 + i * 6, h(i, 2) * 2 - 1), v(.1 * (h(i, 3) - .5), 1, .1 * (h(i, 4) - .5)), r[i] * .8, 6.4, 5, i % 2 == 0 ? FOLD : BARK);
      }
      // swirls of bark round it, split where the green shows
      for (int i = 0; i < 11; i++) {
         double a = Math.PI * 2 * i / 11;
         if (i == 3 || i == 8) {
            continue;
         }
         double[][] p = new double[5][];
         for (int k = 0; k < 5; k++) {
            double b = a + k * .28, y = 1 + k * 7.6, q = new double[] {17.4, 18.4, 17.2, 13.4, 6}[k];
            p[k] = v(Math.cos(b) * q, y, Math.sin(b) * q);
         }
         root(s, 7.4, 4, i % 3 == 0 ? PEEL : BARK, p);
      }
      s.disc(v(0, 14, 0), v(0, 1, 0), 15, 20, 6, SAP);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6 + .4, y = 7 + 17 * h(i, 61);
         s.disc(v(Math.cos(a) * 17, y, Math.sin(a) * 17), v(Math.cos(a), .2, Math.sin(a)), 3.4 + 1.6 * h(i, 62), 3, 5, FOLD);
         s.disc(v(Math.cos(a) * 18, y, Math.sin(a) * 18), v(Math.cos(a), .2, Math.sin(a)), 2 + h(i, 62), 2.4, 4, SAP);
      }
      if (knot) {
         // brass bands: somebody uses it
         for (int i = 0; i < 2; i++) {
            s.ring(v(0, 8 + i * 13, 0), v(0, 1, .06), 20.4 - i * 1.6, 1.6, 2.6, 18, Sculpt.BRASS, 0);
         }
         for (int q = -1; q <= 1; q += 2) {
            root(s, 6, 4, BARK, v(q * 10, 24, -4), v(q * 14, 44, -8), v(q * 20, 66, -10), v(q * 24, 90, -10));
            s.box(q * 14 - .8, 40, -3.6, q * 14 + .8, 56, -2.4, SAP);
         }
      } else {
         // a brass lip under the split, for the gutter
         s.bar(v(0, 4, -20), v(0, 1.6, -30), v(1, 0, 0), 9, 1, Sculpt.OLDBRASS);
         for (int q = -1; q <= 1; q += 2) {
            s.bar(v(q * 4.6, 5, -20), v(q * 4.6, 2.6, -30), v(1, 0, 0), .8, 3, Sculpt.BRASS);
         }
      }
      s.bone("roots", "root", v(0, 0, 0));
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9 + .2, c = Math.cos(a), q = Math.sin(a), l = 26 + 12 * h(i, 63);
         root(s, 6, 1.2, i % 2 == 0 ? BARK : ROOT, v(c * 14, 4, q * 14), v(c * 21, 3, q * 21), v(c * l, 1, q * l + 3), v(c * (l + 7), .4, q * (l + 7) + 3));
      }
      s.bone("broken", "root", v(0, 0, 0));
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9, c = Math.cos(a), q = Math.sin(a);
         s.shard(v(c * 13, 0, q * 13), v(c * 21, 9 + 9 * h(i, 64), q * 21), 6.4, i % 2 == 0 ? BARK : FOLD);
      }
      s.disc(v(0, 1.4, 0), v(0, 1, 0), 13, 2, 6, HOLLOW);
   }

   private static void drop(SculptProps s) {
      s.bone("bead", "root", v(0, 0, 0));
      s.disc(v(0, 3, 0), v(0, 1, 0), 2.7, 2.4, 5, SAP);
      s.disc(v(0, 1.4, 0), v(0, 1, 0), 1.9, 1.4, 4, SAP);
      s.disc(v(0, 5, 0), v(0, 1, 0), 2, 1.8, 4, SAP);
      s.shard(v(0, 5, 0), v(0, 12, 0), 2, SAP);
      s.box(-.7, 3, 1.9, .5, 4.6, 2.9, SAPEYE);
      s.bone("line", "root", v(0, 0, 0));
      s.limb(v(0, 10, 0), v(0, 46, 0), .5, SAPLOW);
      s.bone("ring", "root", v(0, 0, 0));
      s.ring(v(0, 1.2, 0), v(0, 1, 0), 24, .9, .9, 28, WARN, 0);
      s.disc(v(0, 1, 0), v(0, 1, 0), 9, .5, 6, SAP);
   }

   /** Roots standing up in a ring, open to the south: turn it so the gap looks at the Verger. */
   private static void fence(SculptProps s) {
      s.bone("ring", "root", v(0, 0, 0));
      for (int i = 0; i < 20; i++) {
         double a = Math.PI * 2 * (i + .5) / 20 + Math.PI / 2;
         if (i < 2 || i > 17) {
            continue;
         }
         double c = Math.cos(a), q = Math.sin(a), l = 26 + 12 * h(i, 71);
         s.bone("p" + i, "ring", v(c * 56, 0, q * 56));
         root(s, 5.6, 1.4, i % 3 == 0 ? PEEL : BARK, v(c * 57, -3, q * 57), v(c * 60, l * .4, q * 60), v(c * 55, l * .8, q * 55), v(c * 46, l * 1.1, q * 46));
         root(s, 2.4, .6, ROOT, v(c * 58, 4, q * 58), v(c * 60 - q * 7, l * .45, q * 60 + c * 7), v(c * 57 - q * 13, l * .6, q * 57 + c * 13));
         s.shard(v(c * 55, 0, q * 55), v(c * 47, 13, q * 47), 3, FOLD);
      }
   }

   /** A short pew, as the nave's are: seat, rails and curled ends all of one root. In two halves, since it breaks. */
   private static void pew(SculptProps s, String left, String right, String parent, double x, double y, double z) {
      for (int half = 0; half < 2; half++) {
         int q = half == 0 ? -1 : 1;
         s.bone(half == 0 ? left : right, parent, half == 1 && left.equals(right) ? null : v(x, y, z));
         for (int i = 0; i < 2; i++) {
            double a = x + q * i * 12.4, b = x + q * (i * 12.4 + 13), j = 1.2 * (h(i, half + 95) - .5);
            s.bar(v(a, y + j, z - 1), v(b, y, z - 1), v(0, 0, 1), 14, 2.4, i % 2 == 0 ? BARK : PEEL);
            s.limb(v(a, y - .6, z - 8.2), v(b, y - .6 + j, z - 8.2), 3.6, PEEL);
            s.limb(v(a, y + 13.4 + j, z + 7.4), v(b, y + 13, z + 7.4), 4, i % 2 == 0 ? PEEL : BARK);
            s.limb(v(a, y + 7, z + 6.8), v(b, y + 7.4 + j, z + 6.8), 2.6, BARK);
            root(s, 3.6, 2, ROOT, v(a + q * 6, y - 7, z + 5.4), v(a + q * 8, y + 2, z + 6), v(a + q * 11, y + 13, z + 7.4));
            root(s, 4, 2.4, FOLD, v(a + q * 7, y, z - 5), v(a + q * 6, y - 4, z - 7), v(a + q * 8, y - 8, z - 8.6));
            // torn out: what held it still hangs from it
            root(s, 1.8, .4, ROOT, v(a + q * 4, y - 2, z), v(a + q * (6 + 3 * h(i, half + 97)), y - 8, z + 2), v(a + q * (3 + 5 * h(i, half + 98)), y - 12, z - 1));
         }
         double[][] c = new double[7][];
         for (int k = 0; k < 7; k++) {
            double a = -1.9 + k * .86, r = 11.6 - k * 1.3;
            c[k] = v(x + q * (25.6 + .3 * k), y + 7.6 - Math.cos(a) * r, z - .4 + Math.sin(a) * r);
         }
         root(s, 5.6, 2.4, PEEL, c);
         // the break shows pale
         s.shard(v(x, y + 1, z - 4), v(x - q * 4, y + 2, z - 2), 3, RINGS);
         s.shard(v(x, y, z + 2), v(x - q * 3, y + .6, z + 4), 2.6, RINGS);
      }
   }

   /** Embers out of a Censer: a few dark lumps with fire in their cracks. */
   private static void coal(SculptProps s) {
      s.bone("coal", "root", v(0, 0, 0));
      for (int i = 0; i < 6; i++) {
         double a = i * 2.4, l = i == 0 ? 0 : 3 + 6.4 * h(i, 101), x = Math.cos(a) * l, z = Math.sin(a) * l, w = 2.2 + 1.8 * h(i, 102);
         s.disc(v(x, w * .5, z), v(.3 * (h(i, 103) - .5), 1, .3 * (h(i, 104) - .5)), w, w * .9, 5, EMBER);
         s.shard(v(x - w * .8, w * .3, z - w * .4), v(x + w * .7, w * 1.25, z + w * .5), w * 1.1, HOLLOW);
         s.shard(v(x + w * .6, w * .2, z - w * .8), v(x - w * .3, w * 1.1, z + w * .9), w * .7, FOLD);
         if (i % 2 == 0) {
            s.bone("lick" + i / 2, "coal", v(x, w, z));
            flame(s, x, w, z, 1.9 + h(i, 105), FLAME);
            s.bone("coal", "root", null);
         }
      }
   }

   private static void spike(SculptProps s) {
      s.bone("up", "root", v(0, 0, 0));
      for (int i = 0; i < 7; i++) {
         double a = Math.PI * 2 * i / 7, c = Math.cos(a), q = Math.sin(a), l = 20 + 13 * h(i, 81);
         s.shard(v(c * 4, -3, q * 4), v(c * 11, l * .72, q * 11 - 3), 4.4, i % 2 == 0 ? BARK : PEEL);
      }
      s.shard(v(0, -4, 0), v(1, 34, -5), 6.4, PEEL);
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8 + .2;
         s.bar(v(Math.cos(a) * 7, .4, Math.sin(a) * 7), v(Math.cos(a) * 15, 3.6 + 2 * h(i, 82), Math.sin(a) * 15), v(-Math.sin(a), 0, Math.cos(a)), 4, 1, Sculpt.OAK);
      }
   }
}
