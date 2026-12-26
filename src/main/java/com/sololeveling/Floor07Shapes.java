package com.sololeveling;

import static com.sololeveling.Sculpt.v;

/** What stands, floats and swims on floor 7 ({@link Floor07}). Creatures in sixteenths of a block, fittings in blocks. */
public final class Floor07Shapes {
   /** Only ripples and drowned lamps have the first; the second is only danger. */
   static final Sculpt.Mat PALE = Sculpt.mat(Sculpt.GLOW, 1.6, 0, 0xcdeedd), PALER = Sculpt.mat(Sculpt.GLOW, 1.2, 0, 0x8fb8a4), HOT = Sculpt.mat(Sculpt.GLOW, 3, 0, 0xff9a3c), HOTTER = Sculpt.mat(Sculpt.GLOW, 4, 0, 0xffc873),
      FLAME = Sculpt.mat(Sculpt.GLOW, 4, 0, 0xffb04e), WATER = Sculpt.mat(Sculpt.CRYSTAL, .2, .9, 0x9fbdb0, 0x86a698, 0xb9d2c6), FOAM = Sculpt.mat(Sculpt.CLOTH, .3, .2, 0xc4d6cc, 0xb2c6bb, 0xd5e3da);
   private static final Sculpt.Mat SEAL = Sculpt.mat(Sculpt.CLOTH, 0, .6, 0x1b2024, 0x171b1f, 0x20262b), SEALUP = Sculpt.mat(Sculpt.CLOTH, 0, .7, 0x2b3338, 0x262d32, 0x323b41), MANE = Sculpt.mat(Sculpt.CLOTH, .05, .3, 0x3e4c4c, 0x354242, 0x495958),
      MANETIP = Sculpt.mat(Sculpt.CLOTH, .1, .3, 0x6c8179, 0x5e736b, 0x7a9087), GILT = Sculpt.mat(Sculpt.METAL, 0, .8, 0xa9a58a, 0x97947a, 0xbbb89d), GREENED = Sculpt.mat(Sculpt.METAL, 0, .5, 0x66785a, 0x596a4e, 0x748668),
      STRAP = Sculpt.mat(Sculpt.CLOTH, 0, .3, 0x33241b, 0x2a1d16, 0x3d2c21), STRAPUP = Sculpt.mat(Sculpt.CLOTH, 0, .3, 0x4d382a, 0x443125, 0x584131), GILL = Sculpt.mat(Sculpt.CLOTH, .2, .2, 0xb9c8bd, 0xaabab0, 0xc6d3ca),
      HOOF = Sculpt.mat(Sculpt.CLOTH, 0, .5, 0x4f5049, 0x44453f, 0x5b5c54), SIGHT = Sculpt.mat(Sculpt.GLOW, 1.2, 0, 0xe4e2c8), LACQUER = Sculpt.mat(Sculpt.PLANK, 0, .6, 0x17161c, 0x131218, 0x1d1c23), LACQUERUP = Sculpt.mat(Sculpt.PLANK, 0, .6, 0x2a2530, 0x25202a, 0x302b37),
      CAPE = Sculpt.mat(Sculpt.CLOTH, 0, .3, 0x35352a, 0x2c2c23, 0x3f3f32), CAPEUP = Sculpt.mat(Sculpt.CLOTH, 0, .3, 0x4b4a3a, 0x424133, 0x555443), STICK = Sculpt.mat(Sculpt.CLOTH, 0, .4, 0x23211f, 0x1d1b1a, 0x2b2826), BEAK = Sculpt.mat(Sculpt.CLOTH, 0, .5, 0x8a7c5f, 0x7b6e54, 0x998a6b),
      GLASSY = Sculpt.mat(Sculpt.CRYSTAL, .15, .9, 0x7c948c, 0x6b837b, 0x8ea69d), THREAD = Sculpt.mat(Sculpt.GLOW, 1.1, 0, 0x8fd0b4), HAY = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x8d7a3f, 0x7c6b36, 0x9d8948), SHADE = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x07090a), PRINT = Sculpt.mat(Sculpt.GLOW, .7, 0, 0xa9cbb9),
      ROCKY = Sculpt.mat(Sculpt.ROCK, 0, .1, 0x5f625f, 0x545754, 0x6b6e6a);

   private Floor07Shapes() {
   }

   static void make(String name, SculptProps s) {
      switch (name) {
         case "coacher" -> {
            horse(s, "", 0, 1.0, 1);
            ripple(s, 36, 24, 1);
         }
         case "wheeler" -> wheeler(s);
         case "halter" -> halter(s);
         case "stilt" -> stilt(s);
         case "carriage" -> carriage(s);
         case "chains" -> chains(s);
         case "six" -> six(s);
         case "prints" -> prints(s);
         case "oil" -> oil(s);
         case "hall" -> Floor07Hall.make(s);
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- tools

   /** A rounded body along a line of sections {x, y, z, wide, high}: three layers, so that its outline is no box. */
   static void loft(Sculpt s, double[][] at, Sculpt.Mat m, Sculpt.Mat top) {
      for (int i = 0; i + 1 < at.length; i++) {
         double[] p = at[i], q = at[i + 1], a = v(p[0], p[1], p[2]), b = v(q[0], q[1], q[2]), side = v(1, 0, 0);
         double w = (p[3] + q[3]) / 2, h = (p[4] + q[4]) / 2;
         double[] l = Sculpt.sub(b, a);
         double k = 0.06 + 0.02 * (i % 2);
         a = v(a[0] - l[0] * k, a[1] - l[1] * k, a[2] - l[2] * k);
         b = v(b[0] + l[0] * k, b[1] + l[1] * k, b[2] + l[2] * k);
         s.bar(a, b, side, w * 0.62, h, m);
         s.bar(a, b, side, w * 0.86, h * 0.84, m);
         s.bar(a, b, side, w, h * 0.56, i % 2 == 0 ? m : top);
      }
   }

   static void taper(Sculpt s, double[] a, double[] b, double from, double to, int parts, Sculpt.Mat m) {
      for (int i = 0; i < parts; i++) {
         double w = from + (to - from) * (i + 0.5) / parts;
         s.limb(Sculpt.mix(a, b, i / (double)parts), Sculpt.mix(a, b, (i + 1.12) / parts), w, m);
      }
   }

   static void wheel(Sculpt s, double[] c, double[] n, double r, int spokes, double broken, Sculpt.Mat wood) {
      s.ring(c, n, r, r * .09, r * .11, 16, Sculpt.IRON, broken);
      s.ring(c, n, r * .92, r * .11, r * .08, 16, wood, broken * .8);
      n = Sculpt.norm(n);
      double[] u = Sculpt.norm(Sculpt.cross(Math.abs(n[1]) > .9 ? v(1, 0, 0) : v(0, 1, 0), n)), q = Sculpt.cross(n, u);
      for (int i = 0; i < spokes; i++) {
         if (broken > 0 && Sculpt.hash(i, spokes, 3) < broken) {
            continue;
         }
         double a = Math.PI * 2 * i / spokes, x = Math.cos(a), y = Math.sin(a);
         double[] d = v(u[0] * x + q[0] * y, u[1] * x + q[1] * y, u[2] * x + q[2] * y);
         s.limb(v(c[0] + d[0] * r * .14, c[1] + d[1] * r * .14, c[2] + d[2] * r * .14), v(c[0] + d[0] * r * .5, c[1] + d[1] * r * .5, c[2] + d[2] * r * .5), r * .075, wood);
         s.limb(v(c[0] + d[0] * r * .45, c[1] + d[1] * r * .45, c[2] + d[2] * r * .45), v(c[0] + d[0] * r * .9, c[1] + d[1] * r * .9, c[2] + d[2] * r * .9), r * .055, wood);
      }
      s.disc(c, n, r * .16, r * .22, 5, wood);
      s.disc(c, n, r * .1, r * .3, 4, GILT);
   }

   /** The ripple: pieces its art lays on the ring, a crest that draws it, a wake, a shadow, and the crown of water it comes up in. */
   private static void ripple(Sculpt s, int pale, int hot, int crests) {
      s.at(0, 0, 0, 0, 16);
      s.bone("ripple", "root", v(0, 0, 0));
      for (int i = 0; i < pale; i++) {
         s.bone("r" + i, "ripple", v(0, 0, 0));
         s.box(-.43, -.03, -.125, .43, .03, .125, PALE);
         s.box(-.38, -.05, -.06, .38, .08, .06, PALE);
      }
      for (int i = 0; i < hot; i++) {
         s.bone("o" + i, "ripple", v(0, 0, 0));
         s.box(-.62, -.03, -.25, .62, .05, .25, HOT);
         s.box(-.56, -.02, -.12, .56, .13, .12, HOTTER);
         s.bar(v(-.3, .02, .1), v(-.1, .06, .55), v(1, 0, 0), .16, .06, HOT);
         s.bar(v(.35, .02, .1), v(.2, .06, .48), v(1, 0, 0), .12, .06, HOT);
      }
      for (int k = 0; k < crests; k++) {
         // moving along its own x
         String b = "crest" + k;
         s.bone(b, "ripple", v(0, 0, 0));
         for (int i = 0; i < 7; i++) {
            double t = i / 6.0, h = .34 * Math.sin(Math.PI * (0.12 + 0.8 * t)), w = .34 * Math.sin(Math.PI * (0.1 + 0.75 * t)) + .06;
            s.box(-.6 + i * .17, -.05, -w, -.42 + i * .17, h, w, i % 2 == 0 ? PALE : WATER);
         }
         for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 4; i++) {
               s.bone(b + (side < 0 ? "l" : "r"), b, v(.3, 0, 0));
               s.bar(v(.3 - i * .5, 0, side * (.3 + i * .22)), v(-.25 - i * .5, 0, side * (.52 + i * .24)), v(0, 0, 1), .16 - i * .025, .09 - i * .015, i < 2 ? PALE : PALER);
            }
         }
         // a little of the mane, no more
         for (int i = 0; i < 5; i++) {
            s.bone(b + "m" + i, b, v(-.35 + i * .13, .15, 0));
            taper(s, v(-.35 + i * .13, .1, (i % 2 - .5) * .1), v(-.75 + i * .12, .55 + .1 * (i % 3), (i % 2 - .5) * .24), .09, .025, 3, MANE);
         }
      }
      s.bone("shade", "ripple", v(0, 0, 0));
      for (int i = 0; i < 7; i++) {
         double w = .75 * Math.sin(Math.PI * (i + .8) / 8);
         s.box(-1.9 + i * .52, 0, -w, -1.36 + i * .52, .012 + (i % 2) * .004, w, SHADE);
      }
      for (int i = 0; i < 14; i++) {
         double a = Math.PI * 2 * i / 14, x = Math.cos(a), z = Math.sin(a), h = .75 + .5 * Sculpt.hash(i, 2, 9);
         s.bone("crown" + i, "ripple", v(x * .8, 0, z * .8));
         double[] side = v(-z, 0, x);
         s.bar(v(x * .8, -.1, z * .8), v(x * 1.05, h, z * 1.05), side, .5, .16, WATER);
         s.bar(v(x * 1.02, h * .8, z * 1.02), v(x * 1.45, h * 1.7, z * 1.45), side, .32, .12, WATER);
         s.bar(v(x * 1.4, h * 1.6, z * 1.4), v(x * 1.85, h * 1.95, z * 1.85), side, .18, .1, FOAM);
         s.limb(v(x * 1.9, h * 2.05, z * 1.9), v(x * 2.02, h * 2.1, z * 2.02), .12, FOAM);
      }
   }

   // ---------------------------------------------------------------- horses

   /** A coach horse, long as a boat. {@code p} goes before its bones' names; {@code out} is the side that looks outward in a pair. */
   private static void horse(Sculpt s, String p, double x, double scale, int out) {
      s.at(x, 0, 0, 0, scale);
      s.bone(p + "all", "root", v(0, 0, 0));
      s.bone(p + "body", p + "all", v(0, 24, -14));
      loft(s, new double[][] {{0, 25, -21, 5, 6}, {0, 26, -17, 9, 11}, {0, 25.4, -10, 11, 12.5}, {0, 24.2, -2, 10.4, 12}, {0, 24.6, 6, 11.2, 13.4}, {0, 26, 12, 9.6, 13}, {0, 28.4, 17, 6.4, 9}}, SEAL, SEALUP);
      // muscle, and the ridge of its back
      for (int side = -1; side <= 1; side += 2) {
         s.bar(v(side * 4.4, 29, -16), v(side * 5.2, 19, -12), v(0, 0, 1), 8, 3, SEALUP);
         s.bar(v(side * 4.2, 31, 9), v(side * 5.1, 19, 11.5), v(0, 0, 1), 6.5, 3, SEALUP);
         s.bar(v(side * 3.6, 20, -6), v(side * 3.8, 19.6, 5), v(0, 1, 0), 4, 2.4, SEAL);
      }
      for (int i = 0; i < 9; i++) {
         s.box(-.8, 30.6 - Math.abs(i - 4) * .12, -17 + i * 3.6, .8, 32.6 - Math.abs(i - 3) * .3, -14.4 + i * 3.6, i % 2 == 0 ? SEAL : SEALUP);
      }
      // harness: girth, back strap, traces, breeching
      s.ring(v(0, 24.4, 4), v(0, 0, 1), 7.1, 1, 2.2, 10, STRAP, 0);
      s.ring(v(0, 24.4, 4.1), v(0, 0, 1), 7.5, .5, .8, 10, GILT, .3);
      s.ring(v(0, 25, -15.4), v(0, .15, 1), 6.9, .9, 1.6, 10, STRAP, 0);
      s.bar(v(0, 32.8, 4), v(0, 32.4, -15), v(1, 0, 0), 2, .7, STRAP);
      for (int side = -1; side <= 1; side += 2) {
         s.bar(v(side * 6.4, 27, 15), v(side * 6.6, 24, 4), v(0, 1, 0), 2, .7, STRAP);
         s.bar(v(side * 6.6, 24, 4.4), v(side * 6.2, 22.6, -18), v(0, 1, 0), 1.8, .7, STRAPUP);
         s.disc(v(side * 7.3, 24.2, 4), v(1, 0, 0), 1.5, .8, 5, GILT);
         s.disc(v(side * 6.8, 23, -15), v(1, 0, 0), 1.2, .8, 5, GREENED);
         s.limb(v(side * 1.6, 33, 4), v(side * 2.2, 35.4, 4), .7, GILT);
         s.ring(v(side * 2.3, 36.4, 4), v(0, 0, 1), 1.1, .45, .5, 6, GILT, 0);
         // loose ends, afloat
         String e = p + "strap" + (side < 0 ? 0 : 1);
         s.bone(e, p + "body", v(side * 6.6, 24, -8));
         s.bar(v(side * 6.8, 24, -8), v(side * 8.6, 29, -12), v(0, 0, 1), 1.5, .5, STRAPUP);
         s.bone(e + "b", e, v(side * 8.6, 29, -12));
         s.bar(v(side * 8.6, 29, -12), v(side * 8.2, 35, -16), v(0, 0, 1), 1.4, .5, STRAPUP);
         s.box(side * 8.2 - .8, 34.6, -17, side * 8.2 + .8, 36, -15.6, GILT);
      }
      // the neck in three
      double[][] neck = {{0, 28.4, 14, 7.6, 11}, {0, 33, 20, 6.4, 9.4}, {0, 37.6, 26, 5.4, 7.8}, {0, 41.6, 32, 4.8, 6.6}};
      for (int i = 0; i < 3; i++) {
         s.bone(p + "n" + i, i == 0 ? p + "body" : p + "n" + (i - 1), v(neck[i][0], neck[i][1], neck[i][2]));
         loft(s, new double[][] {neck[i], {0, (neck[i][1] + neck[i + 1][1]) / 2 + .3, (neck[i][2] + neck[i + 1][2]) / 2, (neck[i][3] + neck[i + 1][3]) / 2, (neck[i][4] + neck[i + 1][4]) / 2}, neck[i + 1]}, SEAL, SEALUP);
         if (i == 0) {
            // the collar with its dumb bell
            double[] n = v(0, .66, .75);
            s.ring(v(0, 29.6, 15.6), n, 7.2, 2, 3, 12, STRAP, 0);
            s.ring(v(0, 30.2, 16.3), n, 7.7, .9, 1.4, 12, GILT, 0);
            s.ring(v(0, 28.7, 14.6), n, 7.6, .8, 1, 12, GREENED, .2);
            for (int side = -1; side <= 1; side += 2) {
               s.limb(v(side * 4.4, 36, 11.4), v(side * 5.4, 39.8, 9.6), 1, GILT);
               s.disc(v(side * 5.5, 40.2, 9.4), v(0, 1, 0), 1, 1.4, 4, GILT);
            }
            s.bone(p + "bell", p + "n0", v(0, 23.4, 21));
            s.limb(v(0, 23.6, 21), v(0, 22, 21.2), .6, GILT);
            s.disc(v(0, 21.4, 21.2), v(0, 1, 0), 1.2, 1.2, 5, GILT);
            s.disc(v(0, 20.2, 21.2), v(0, 1, 0), 1.8, 1.6, 5, GILT);
            s.disc(v(0, 19.2, 21.2), v(0, 1, 0), 2.3, .7, 5, GREENED);
         }
         if (i == 2) {
            for (int side = -1; side <= 1; side += 2) {
               for (int g = 0; g < 4; g++) {
                  s.bar(v(side * 2.75, 40.8 - g * .7, 27.2 + g * 1.15), v(side * 2.9, 37.4 - g * .4, 28.6 + g * 1.1), v(0, 0, 1), .55, .5, GILL);
               }
            }
         }
      }
      head(s, p);
      // mane and tail stand up as if still under
      for (int i = 0; i < 11; i++) {
         double t = i / 10.0, k = t * 3;
         int n = Math.min(2, (int)k);
         double f = k - n, y = neck[n][1] + (neck[n + 1][1] - neck[n][1]) * f + 3.6 - t * .9, z = neck[n][2] + (neck[n + 1][2] - neck[n][2]) * f - 3 + t * .8, sx = (i % 3 - 1) * .9, l = 1 - Math.abs(t - .5) * .5;
         String b = p + "m" + i;
         s.bone(b, p + "n" + n, v(sx, y, z));
         taper(s, v(sx, y - 1, z), v(sx * 2, y + 5.4 * l, z - 3.6 * l), 1.9, 1.3, 2, MANE);
         s.bar(v(sx - .8, y, z), v(sx * 2 - 1.2, y + 4 * l, z - 4 * l), v(1, 0, 0), .9, .6, SEALUP);
         s.bone(b + "b", b, v(sx * 2, y + 5.2 * l, z - 3.5 * l));
         taper(s, v(sx * 2, y + 5 * l, z - 3.4 * l), v(sx * 3.4, y + 11.5 * l, z - 6.6 * l), 1.2, .35, 3, i % 2 == 0 ? MANETIP : MANE);
      }
      for (int i = 0; i < 6; i++) {
         double y = 28 + i * 2.6 + i * i * .16, z = -21.4 - i * 2.4, y2 = 28 + (i + 1) * 2.6 + (i + 1) * (i + 1) * .16;
         s.bone(p + "t" + i, i == 0 ? p + "body" : p + "t" + (i - 1), v(0, y, z));
         for (int k = -1; k <= 1; k++) {
            double sp = k * (.8 + i * .55);
            s.limb(v(sp * .8, y - .3, z + .3), v(sp * 1.15, y2 + .3 - Math.abs(k) * .5, z - 2.6), 2 - i * .24, i > 3 ? MANETIP : k == 0 ? SEAL : MANE);
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         String l = p + (side < 0 ? "fl" : "fr");
         s.bone(l + "0", p + "body", v(side * 4.4, 24, 11));
         taper(s, v(side * 4.4, 25, 11), v(side * 4.7, 12.6, 12.4), 4.6, 2.8, 3, SEAL);
         s.bone(l + "1", l + "0", v(side * 4.7, 12.6, 12.4));
         s.limb(v(side * 4.7, 13.4, 12.6), v(side * 4.7, 11.4, 12.5), 3.3, SEALUP);
         taper(s, v(side * 4.7, 12, 12.4), v(side * 4.7, 3.6, 11), 2.3, 1.8, 2, SEAL);
         hoof(s, l + "2", l + "1", side * 4.7, 11);
         l = p + (side < 0 ? "hl" : "hr");
         s.bone(l + "0", p + "all", v(side * 4.6, 25, -15));
         taper(s, v(side * 4.6, 25, -15), v(side * 5, 15.4, -11.4), 6, 3.6, 2, SEAL);
         taper(s, v(side * 5, 15.8, -11.4), v(side * 5, 10.8, -19), 3.6, 2.4, 2, SEALUP);
         s.bone(l + "1", l + "0", v(side * 5, 10.8, -19));
         s.limb(v(side * 5, 12, -20), v(side * 5, 9.6, -18.8), 2.9, SEAL);
         taper(s, v(side * 5, 10.4, -19), v(side * 5, 3.6, -17), 2.3, 1.9, 2, SEAL);
         hoof(s, l + "2", l + "1", side * 5, -17);
      }
   }

   /** Two long toes, spread like oars. */
   private static void hoof(Sculpt s, String bone, String parent, double x, double z) {
      s.bone(bone, parent, v(x, 3.6, z));
      s.limb(v(x, 4.4, z), v(x, 2.4, z + .8), 2.7, SEALUP);
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(x + k * .7, 2.6, z + .4), v(x + k * 1.7, .5, z + 4.6), v(1, 0, 0), 1.5, 1.4, HOOF);
         s.bar(v(x + k * 1.6, .7, z + 4.2), v(x + k * 2.3, .25, z + 7), v(1, 0, 0), 1, .5, HOOF);
         s.bar(v(x + k * .6, 1.4, z - .2), v(x + k * .9, .3, z - 1.6), v(1, 0, 0), .9, .8, HOOF);
         // hair at the fetlock, drifting
         s.bar(v(x + k * 1.2, 4, z - .8), v(x + k * 2, 5.4, z - 3), v(1, 0, 0), .8, .4, MANE);
      }
   }

   private static void head(Sculpt s, String p) {
      s.bone(p + "head", p + "n2", v(0, 42, 32.6));
      loft(s, new double[][] {{0, 42.4, 31.6, 5, 6.2}, {0, 41.4, 35, 5.4, 6.8}, {0, 39.8, 39, 4.2, 5}, {0, 38, 43, 3.4, 3.8}, {0, 36.8, 46, 3.7, 3.5}}, SEAL, SEALUP);
      s.bar(v(0, 45.2, 33.4), v(0, 40.2, 43.4), v(1, 0, 0), 1.5, 1, SEALUP);
      for (int side = -1; side <= 1; side += 2) {
         // ears laid back, eyes forward, nostrils that shut
         s.shard(v(side * 1.7, 44.6, 32), v(side * 2.7, 48.6, 29), 1.4, SEAL);
         s.box(side * 2.35 - .5, 41.5, 36.1, side * 2.35 + .5, 42.5, 37.4, SIGHT);
         s.bar(v(side * 2.5, 43.3, 35), v(side * 2.7, 42.3, 38.2), v(1, 0, 0), 1.2, .6, SEAL);
         s.bar(v(side * 1.7, 38, 45.4), v(side * 1.9, 36.8, 46.8), v(0, 1, 0), 1, .6, GILL);
         // the blinkers: square plates, held off by stays
         s.bar(v(side * 3.6, 42.4, 33.4), v(side * 5, 41.2, 39.4), v(0, 1, 0), 6.2, .7, GREENED);
         s.bar(v(side * 3.95, 42.4, 34), v(side * 5.3, 41.3, 38.8), v(0, 1, 0), 4.4, .5, GILT);
         s.bar(v(side * 3.6, 45.6, 33.5), v(side * 5, 44.4, 39.5), v(0, 1, 0), .8, 1, GILT);
         s.bar(v(side * 3.6, 39.2, 33.3), v(side * 5, 38, 39.3), v(0, 1, 0), .8, 1, GILT);
         s.limb(v(side * 2.2, 45, 33.4), v(side * 4.4, 44, 36.4), .5, GILT);
         s.disc(v(side * 2.9, 37.6, 44.2), v(1, 0, 0), 1.3, .6, 5, GILT);
         s.bar(v(side * 2.9, 43, 33), v(side * 2.5, 38, 43.8), v(0, 1, 0), 1.1, .4, STRAP);
      }
      s.ring(v(0, 41.6, 35.2), v(0, -.38, .92), 3.7, .6, 1.2, 8, STRAP, 0);
      s.ring(v(0, 38.6, 42.2), v(0, -.38, .92), 2.7, .5, 1.1, 8, STRAP, 0);
      s.ring(v(0, 43, 31.4), v(0, .3, 1), 3.9, .6, 1, 8, STRAP, 0);
      // forelock
      for (int i = 0; i < 3; i++) {
         s.bar(v((i - 1) * .9, 45.4, 33.4), v((i - 1) * 1.6, 49.4 - i % 2, 35 + i % 2), v(1, 0, 0), .9, .5, MANE);
      }
      s.bone(p + "jaw", p + "head", v(0, 38.8, 36));
      loft(s, new double[][] {{0, 38, 35.6, 3.8, 3}, {0, 36.4, 40, 2.6, 1.8}, {0, 35, 45, 2.7, 1.5}}, SEAL, SEALUP);
      for (int i = 0; i < 5; i++) {
         for (int side = -1; side <= 1; side += 2) {
            s.box(side * 1.05 - .3, 35.7 + (4 - i) * .32, 41 + i * .85, side * 1.05 + .3, 36.7 + (4 - i) * .32, 41.5 + i * .85, Sculpt.BONE);
         }
      }
   }

   private static void wheeler(Sculpt s) {
      horse(s, "a", -.68, 1.14, -1);
      horse(s, "b", .68, 1.14, 1);
      s.at(0, 0, 0, 0, 1.14);
      s.bone("join", "root", v(0, 24, 0));
      // where they have grown together
      loft(s, new double[][] {{0, 25, -17, 9, 9}, {0, 24.4, -9, 13, 11}, {0, 23.4, -1, 14, 11.6}, {0, 24, 7, 13, 12}, {0, 25.4, 13, 9, 10}}, SEAL, SEALUP);
      for (int i = 0; i < 8; i++) {
         s.bar(v(-4.4, 30 - i % 2, -15 + i * 3.8), v(4.4, 30 + i % 2, -13 + i * 3.8), v(0, 0, 1), 1.4, 1.2, i % 2 == 0 ? SEALUP : GILL);
      }
      // one collar for both
      double[] n = v(0, .5, .86);
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 7; i++) {
            double a = Math.PI * i / 7 - Math.PI / 2, b = Math.PI * (i + 1) / 7 - Math.PI / 2;
            double[] p = v(side * (8 + 11 * Math.cos(a)), 27 + 10.4 * Math.sin(a), 19 - 5 * Math.sin(a)), q = v(side * (8 + 11 * Math.cos(b)), 27 + 10.4 * Math.sin(b), 19 - 5 * Math.sin(b));
            s.bar(p, q, n, 4, 2.6, STRAP);
            s.bar(v(p[0] * 1.02, p[1], p[2] + 1.2), v(q[0] * 1.02, q[1], q[2] + 1.2), n, 1.6, 3.4, GILT);
         }
      }
      s.bar(v(-8, 37.2, 14.4), v(8, 37.2, 14.4), n, 4, 2.4, STRAP);
      s.bar(v(-8, 37.4, 15.4), v(8, 37.4, 15.4), n, 1.6, 3.2, GILT);
      s.bar(v(-8, 16.8, 23.6), v(8, 16.8, 23.6), n, 4, 2.4, STRAP);
      s.bone("pole", "join", v(0, 22, 14));
      taper(s, v(0, 22, 2), v(0, 21, 48), 5, 3.8, 6, Sculpt.OAK);
      for (int i = 0; i < 4; i++) {
         s.ring(v(0, 21.9 - i * .25, 14 + i * 9), v(0, 0, 1), 3, .8, 2, 8, i % 2 == 0 ? Sculpt.IRON : GILT, 0);
      }
      for (int i = 0; i < 9; i++) {
         double a = i * 2.4, r = 1.5 * Sculpt.hash(i, 7, 7);
         s.shard(v(Math.cos(a) * r, 21 + Math.sin(a) * r, 46), v(Math.cos(a) * r * 1.7, 21 + Math.sin(a) * r * 1.7, 52 + 7 * Sculpt.hash(i, 3, 3)), 1.4, i % 3 == 0 ? Sculpt.SPRUCE : Sculpt.OAK);
      }
      // sinew over the wood
      for (int i = 0; i < 6; i++) {
         double a = i * Math.PI / 3;
         s.tube(v(Math.cos(a) * 4.6, 23 + Math.sin(a) * 4, 10), v(Math.cos(a + 1) * 2, 21.5 + Math.sin(a + 1) * 2, 30 + i % 3 * 3), .5, 1.1, SEAL);
      }
      for (int side = -1; side <= 1; side += 2) {
         s.ring(v(side * 3.4, 19.6, 40), v(0, 0, 1), 1.8, .6, .7, 7, Sculpt.IRON, 0);
      }
      ripple(s, 36, 24, 2);
      // the wave, nine wide, on its own way ahead of it
      s.at(0, 0, 0, 0, 16);
      s.bone("wave", "root", v(0, 0, 0));
      for (int i = 0; i < 9; i++) {
         double x = i - 4, h = 1 - Math.abs(x) * .09 + .12 * Sculpt.hash(i, 1, 1);
         s.bone("w" + i, "wave", v(x, 0, 0));
         s.bar(v(x, 0, -.8), v(x, h * .7, -.1), v(1, 0, 0), 1.06, .5, WATER);
         s.bar(v(x, h * .55, -.3), v(x, h * 1.12, .22), v(1, 0, 0), 1.02, .34, WATER);
         s.bar(v(x, h * 1.05, .1), v(x, h * .98, .62), v(1, 0, 0), .94, .2, FOAM);
         s.bar(v(x - .24, h, .55), v(x - .3, h * .74, .86), v(1, 0, 0), .3, .14, FOAM);
         s.bar(v(x + .26, h, .5), v(x + .24, h * .66, .8), v(1, 0, 0), .24, .12, FOAM);
         s.box(x - .52, .03, .75, x + .52, .1, 1.1, PALE);
      }
   }

   // ---------------------------------------------------------------- halter

   private static void halter(Sculpt s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("all", "root", v(0, 0, 0));
      double[][] up = {{0, 2.6, -8}, {0, 3.4, -3}, {0, 7, 1}, {0, 12, 1.6}, {0, 17, .2}, {0, 21.6, .4}};
      for (int i = 0; i < 5; i++) {
         s.bone("u" + i, i == 0 ? "all" : "u" + (i - 1), v(up[i][0], up[i][1], up[i][2]));
         link(s, up[i], up[i + 1], 5.4 - i * .35, i);
      }
      for (int i = 0; i < 8; i++) {
         double z = -8 - i * 4.4, w = 5.2 - i * .52;
         s.bone("d" + i, i == 0 ? "all" : "d" + (i - 1), v(0, 2.6 - i * .15, z));
         link(s, v(0, 2.6 - i * .15, z), v(0, 2.45 - i * .15, z - 4.6), w, i);
         if (i == 7) {
            for (int k = -1; k <= 1; k++) {
               s.bar(v(k * .6, 1.6, z - 4), v(k * 3, 2.2, z - 10 + Math.abs(k) * 2), v(1, 0, 0), 1.6, .3, GLASSY);
            }
         }
      }
      // straps in the shape of a head that is not there; its muzzle to the south
      s.bone("head", "u4", v(0, 21.6, .4));
      s.ring(v(0, 24.4, 1.4), v(0, .55, 1), 5.4, .7, 2, 10, STRAP, 0);
      s.bar(v(-4.4, 28, .4), v(4.4, 28, .4), v(0, 0, 1), 2.2, .8, STRAPUP);
      s.bar(v(-1.1, 28, 1), v(-.9, 24.6, 12), v(1, 0, 0), 1.2, .5, STRAP);
      s.bar(v(1.1, 28, 1), v(.9, 24.6, 12), v(1, 0, 0), 1.2, .5, STRAP);
      for (int side = -1; side <= 1; side += 2) {
         String b = side < 0 ? "cheekL" : "cheekR";
         s.bone(b, "head", v(side * 4.4, 25, 1));
         s.bar(v(side * 4.8, 27.6, .6), v(side * 3.5, 22.6, 12), v(0, 1, 0), 1.7, .7, STRAP);
         s.bar(v(side * 4.7, 21.4, 1), v(side * 3.4, 20.4, 11.6), v(0, 1, 0), 1.5, .6, STRAPUP);
         s.bar(v(side * 4.9, 28, .4), v(side * 4.7, 20.8, 1.4), v(0, 0, 1), 1.9, .7, STRAP);
         s.ring(v(side * 4, 23.4, 11.8), v(1, 0, 0), 1.5, .5, .6, 7, GILT, 0);
         s.ring(v(side * 5.3, 24.6, .8), v(1, 0, 0), 1.6, .5, .6, 6, GILT, 0);
         s.box(side * 5.1 - .5, 24.2, 4, side * 5.1 + .5, 26.6, 6, GILT);
         s.limb(v(side * 5.6, 25.4, 4), v(side * 5.6, 25.4, 6.2), .35, GREENED);
         s.bone(b + "e", b, v(side * 4.8, 21, 2));
         s.bar(v(side * 4.8, 21, 2), v(side * 7.4, 24, -3), v(0, 0, 1), 1.3, .4, STRAPUP);
         s.bar(v(side * 7.4, 23.6, -2.8), v(side * 8.4, 28.6, -6), v(0, 0, 1), 1.1, .4, STRAPUP);
      }
      s.bone("nose", "head", v(0, 23, 11.8));
      s.ring(v(0, 22.4, 12), v(0, -.2, 1), 3.4, .7, 1.8, 9, STRAP, 0);
      s.ring(v(0, 22.4, 12.6), v(0, -.2, 1), 2.6, .5, .6, 9, THREAD, 0);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9, x = Math.cos(a), y = Math.sin(a);
         s.bone("f" + i, "nose", v(x * 2.8, 22.4 + y * 2.8, 12.6));
         taper(s, v(x * 2.8, 22.4 + y * 2.8, 12.4), v(x * 4.2, 22.4 + y * 4.2 - .5, 16.6), .9, .6, 2, GILL);
         taper(s, v(x * 4.2, 22.4 + y * 4.2 - .5, 16.6), v(x * 3.2, 21.4 + y * 3.2, 20.4), .55, .25, 2, PALER);
      }
      ripple(s, 0, 0, 1);
      // the strap it throws, laid by its art between itself and whom it ties
      for (int i = 0; i < 14; i++) {
         s.bone("k" + i, "ripple", v(0, 0, 0));
         s.box(-.24, -.06, -.02, .24, .06, .02, i % 2 == 0 ? STRAP : STRAPUP);
         if (i % 3 == 1) {
            s.box(-.05, -.09, -.035, .07, .09, .035, GILT);
         }
      }
      s.bone("noose", "ripple", v(0, 0, 0));
      s.ring(v(0, 0, 0), v(0, 1, 0), .5, .05, .14, 12, STRAP, 0);
      s.ring(v(0, .12, 0), v(.15, 1, 0), .47, .04, .06, 12, THREAD, 0);
      s.box(-.12, -.1, .44, .12, .1, .56, GILT);
      // for two at once: a second noose, and the strap from itself to the middle of theirs
      s.bone("noose2", "ripple", v(0, 0, 0));
      s.ring(v(0, 0, 0), v(0, 1, 0), .5, .05, .14, 12, STRAP, 0);
      s.ring(v(0, .12, 0), v(.15, 1, 0), .47, .04, .06, 12, THREAD, 0);
      s.box(-.12, -.1, .44, .12, .1, .56, GILT);
      for (int i = 0; i < 14; i++) {
         s.bone("q" + i, "ripple", v(0, 0, 0));
         s.box(-.24, -.06, -.02, .24, .06, .02, i % 2 == 0 ? STRAPUP : STRAP);
         if (i % 3 == 1) {
            s.box(-.05, -.09, -.035, .07, .09, .035, GILT);
         }
      }
   }

   /** A length of glass rope: ribs of clear body round a thread of light. */
   private static void link(Sculpt s, double[] a, double[] b, double wide, int seed) {
      s.limb(a, b, wide * .28, THREAD);
      double[] d = Sculpt.norm(Sculpt.sub(b, a)), u = v(1, 0, 0), q = Sculpt.norm(Sculpt.cross(d, u));
      for (int i = 0; i < 6; i++) {
         double t = Math.PI * i / 3 + seed * .3, r = wide * .42, x = Math.cos(t) * r, y = Math.sin(t) * r;
         double[] o = v(u[0] * x + q[0] * y, u[1] * x + q[1] * y, u[2] * x + q[2] * y);
         s.bar(v(a[0] + o[0], a[1] + o[1], a[2] + o[2]), v(b[0] + o[0], b[1] + o[1], b[2] + o[2]), o, wide * .16, wide * .27, GLASSY);
      }
      s.ring(Sculpt.mix(a, b, .06), d, wide * .5, wide * .1, wide * .2, 7, GLASSY, 0);
   }

   // ---------------------------------------------------------------- stilt

   private static void stilt(Sculpt s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("all", "root", v(0, 0, 0));
      s.bone("trunk", "all", v(0, 48, 0));
      loft(s, new double[][] {{0, 50, -13, 4, 4}, {0, 51, -8, 8, 9}, {0, 52, -1, 10, 11.6}, {0, 53.6, 6, 8, 10}, {0, 56, 10, 5, 6}}, CAPE, CAPEUP);
      // the oilcloth, in layers, that grew on
      for (int layer = 0; layer < 2; layer++) {
         for (int i = 0; i < 11; i++) {
            double a = Math.PI * 2 * i / 11 + layer * .3, x = Math.cos(a), z = Math.sin(a), r = 4.6 + layer * .9, l = (layer == 0 ? 15 : 9) * (.75 + .5 * Sculpt.hash(i, layer, 12));
            if (z > .75) {
               continue;
            }
            String b = "c" + (layer * 11 + i);
            s.bone(b, "trunk", v(x * r, 55 - layer, z * r * 1.7 - 1));
            double[] side = v(-z, 0, x), top = v(x * r, 56 - layer * .4, z * r * 1.7 - 1), mid = v(x * (r + 1.8), 56 - l * .55, z * (r * 1.7 + 1.6) - 1), end = v(x * (r + 2.2), 56 - l, z * (r * 1.7 + 2.4) - 1);
            s.bar(top, mid, side, 5, .7, layer == 0 ? CAPE : CAPEUP);
            s.bar(mid, end, side, 4, .6, layer == 0 ? CAPE : CAPEUP);
            s.bar(end, v(end[0] * 1.03, end[1] - 2.6, end[2] * 1.03), side, 1.6, .5, CAPE);
         }
      }
      s.ring(v(0, 57.4, 5), v(0, .8, .5), 5.4, 1.4, 3, 11, CAPEUP, 0);
      for (int i = 0; i < 4; i++) {
         s.disc(v(0, 54 - i * 2.8, 10.2 - i * 1.4), v(0, .4, 1), .8, .6, 4, GILT);
      }
      double[][] neck = {{0, 57, 8}, {0, 63, 13}, {0, 68, 10}, {0, 73, 12}};
      for (int i = 0; i < 3; i++) {
         s.bone("n" + i, i == 0 ? "trunk" : "n" + (i - 1), v(neck[i][0], neck[i][1], neck[i][2]));
         taper(s, neck[i], neck[i + 1], 3.6 - i * .6, 3 - i * .55, 3, STICK);
         s.disc(neck[i + 1], v(1, 0, 0), 1.6, 2.6 - i * .4, 5, STICK);
      }
      s.bone("beak", "n2", v(0, 73, 12));
      loft(s, new double[][] {{0, 73.4, 10, 3, 3}, {0, 73.4, 13.4, 3.4, 3.8}, {0, 72.4, 17, 2.4, 2.6}}, STICK, SEALUP);
      taper(s, v(0, 73, 16), v(0, 69.6, 40), 2.3, .7, 6, BEAK);
      s.bar(v(0, 74, 16), v(0, 70.8, 34), v(1, 0, 0), .8, 1, STICK);
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 1.6 - .3, 73.8, 13.6, side * 1.6 + .3, 74.6, 14.6, SIGHT);
         s.shard(v(side * .8, 74.8, 10.6), v(side * 2, 77.6, 3.4), 1, STICK);
      }
      s.bone("lower", "beak", v(0, 72, 15.6));
      taper(s, v(0, 71.7, 15.6), v(0, 68.7, 36), 1.6, .5, 5, BEAK);
      s.bone("lamp", "beak", v(0, 70.8, 30));
      s.limb(v(0, 71, 30), v(0, 66, 30), .5, Sculpt.IRON);
      s.ring(v(0, 65.6, 30), v(1, 0, 0), 1.2, .4, .5, 7, GILT, 0);
      s.disc(v(0, 63.8, 30), v(0, 1, 0), 1.6, 1.2, 5, GILT);
      s.disc(v(0, 62.8, 30), v(0, 1, 0), 3, .8, 6, GILT);
      s.disc(v(0, 55.2, 30), v(0, 1, 0), 2.7, .9, 6, GILT);
      s.disc(v(0, 54.2, 30), v(0, 1, 0), 1.5, 1.1, 5, GREENED);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * i / 3;
         s.limb(v(Math.cos(a) * 2.5, 55.4, 30 + Math.sin(a) * 2.5), v(Math.cos(a) * 2.7, 62.8, 30 + Math.sin(a) * 2.7), .4, GILT);
      }
      s.bone("flame", "lamp", v(0, 57, 30));
      s.disc(v(0, 57.6, 30), v(0, 1, 0), 1.3, 2.4, 5, FLAME);
      s.shard(v(0, 57.4, 30), v(.2, 62.6, 30), 1.6, HOTTER);
      for (int side = -1; side <= 1; side += 2) {
         String l = side < 0 ? "legL" : "legR";
         s.bone(l + "0", "all", v(side * 3, 48, -1));
         taper(s, v(side * 3, 50, -1), v(side * 3.8, 27, -6), 2.9, 1.9, 4, STICK);
         s.bone(l + "1", l + "0", v(side * 3.8, 27, -6));
         s.disc(v(side * 3.8, 27, -6), v(1, 0, 0), 1.9, 2.6, 5, SEALUP);
         taper(s, v(side * 3.8, 27, -6), v(side * 3.8, 3, 0), 1.7, 1.4, 4, STICK);
         s.ring(v(side * 3.8, 14, -2.8), v(0, 1, -.25), 1.3, .5, 1.6, 6, GREENED, 0);
         s.bone(l + "2", l + "1", v(side * 3.8, 3, 0));
         for (int k = -1; k <= 2; k++) {
            double a = k == 2 ? Math.PI : k * .5, x = Math.sin(a), z = Math.cos(a);
            s.limb(v(side * 3.8, 2.6, 0), v(side * 3.8 + x * 4, 1.4, z * 4), 1.1, STICK);
            s.limb(v(side * 3.8 + x * 3.8, 1.5, z * 3.8), v(side * 3.8 + x * 7.4, .3, z * 7.4), .7, HOOF);
         }
      }
   }

   // ---------------------------------------------------------------- the king's carriage

   /** Half its width at a place along it: a boat's lines. */
   private static double beam(double z) {
      return 2.25 * Math.sqrt(Math.max(.05, 1 - Math.pow(Math.abs(z) / 4.5, 2.6)));
   }

   private static double keel(double z) {
      return 1.95 + 1.15 * Math.pow(Math.abs(z) / 3.7, 2.4);
   }

   private static void carriage(SculptProps s) {
      s.at(0, 0, 0, 0, 16);
      s.bone("frame", "root", v(0, 0, 0));
      for (int side = -1; side <= 1; side += 2) {
         s.limb(v(side * .35, 1.9, -5), v(side * .3, 1.55, 5), .26, LACQUER);
         s.limb(v(side * .35, 2.04, -5), v(side * .3, 1.7, 5), .1, GILT);
         // C springs that carry the straps
         for (int end = -1; end <= 1; end += 2) {
            double[] last = v(side * 1.35, 2.2, end * 4.3);
            for (int i = 1; i <= 6; i++) {
               double a = i / 6.0 * 2.5;
               double[] next = v(side * (1.35 + i * .05), 2.2 + 1.9 * Math.sin(a * .72), end * (4.3 + 1.15 * Math.sin(a)));
               s.bar(last, next, v(1, 0, 0), .34, .12, GREENED);
               s.bar(v(last[0], last[1] + .1, last[2]), v(next[0], next[1] + .1, next[2]), v(1, 0, 0), .2, .1, GILT);
               last = next;
            }
            s.bar(last, v(side * 1.5, keel(3.2) + .1, end * 3.1), v(1, 0, 0), .32, .1, STRAP);
            s.bar(v(side * 1.5, keel(3.2) + .1, end * 3.1), v(side * 1.4, keel(1), end), v(1, 0, 0), .32, .1, STRAP);
         }
      }
      s.limb(v(-2.5, 2.1, -4.3), v(2.5, 2.1, -4.3), .34, LACQUER);
      s.limb(v(-2.4, 1.6, 4.4), v(2.4, 1.6, 4.4), .3, LACQUER);
      s.disc(v(0, 1.85, 4.4), v(0, 1, 0), 1, .16, 7, Sculpt.IRON);
      s.limb(v(0, 1.6, 4.4), v(0, 1.5, 6.6), .24, LACQUER);
      s.limb(v(-1.7, 1.5, 6.3), v(1.7, 1.5, 6.3), .2, LACQUER);
      for (int side = -1; side <= 1; side += 2) {
         s.limb(v(side * 1.2, 1.5, 6.1), v(side * 1.2, 1.5, 6.6), .16, Sculpt.IRON);
         s.bone(side < 0 ? "wheelBL" : "wheelBR", "root", v(side * 2.6, 2.1, -4.3));
         wheel(s, v(side * 2.6, 2.1, -4.3), v(1, 0, 0), 2.08, 14, 0, LACQUERUP);
         s.ring(v(side * 2.66, 2.1, -4.3), v(1, 0, 0), 1.2, .07, .1, 14, GILT, .1);
         s.bone(side < 0 ? "wheelFL" : "wheelFR", "root", v(side * 2.5, 1.6, 4.4));
         wheel(s, v(side * 2.5, 1.6, 4.4), v(1, 0, 0), 1.58, 12, 0, LACQUERUP);
         s.ring(v(side * 2.56, 1.6, 4.4), v(1, 0, 0), .9, .06, .1, 12, GILT, .1);
      }
      s.bone("body", "root", v(0, 3.4, 0));
      // the hull: strakes, each laid over the one below
      int n = 12;
      for (int i = 0; i < n; i++) {
         double z0 = -3.7 + 7.4 * i / n, z1 = -3.7 + 7.4 * (i + 1) / n;
         for (int side = -1; side <= 1; side += 2) {
            for (int k = 0; k < 5; k++) {
               double t = (k + .5) / 5, bulge = Math.pow(t, .55);
               double y0 = keel(z0) + (4.3 - keel(z0)) * t, y1 = keel(z1) + (4.3 - keel(z1)) * t;
               boolean door = Math.abs((z0 + z1) / 2) < .95;
               if (door && k > 0) {
                  continue;
               }
               s.bar(v(side * beam(z0) * bulge, y0, z0 - .02), v(side * beam(z1) * bulge, y1, z1 + .02), v(0, 1, 0), .56 - k * .02, .14 + (k % 2) * .03, k % 2 == 0 ? LACQUER : LACQUERUP);
            }
            s.bar(v(side * (beam(z0) + .08), 4.36, z0), v(side * (beam(z1) + .08), 4.36, z1), v(0, 1, 0), .16, .22, GILT);
            s.bar(v(side * (beam(z0) * .98 + .06), 3.72 + .05 * Math.abs(z0), z0), v(side * (beam(z1) * .98 + .06), 3.72 + .05 * Math.abs(z1), z1), v(0, 1, 0), .07, .14, GREENED);
         }
         s.bar(v(0, keel(z0), z0), v(0, keel(z1), z1), v(1, 0, 0), beam((z0 + z1) / 2) * 1.35, .18, LACQUER);
         s.box(-beam(z0) * .9, 3.05, z0, beam(z0) * .9, 3.15, z1, Sculpt.OAK);
      }
      // gilt scrolls on its flanks, and at bow and stern
      for (int side = -1; side <= 1; side += 2) {
         for (int end = -1; end <= 1; end += 2) {
            double cz = end * 2.3, x = beam(cz) + .1;
            double[] last = v(side * x, 3.1, cz);
            for (int i = 1; i <= 9; i++) {
               double a = i * .7, r = .09 * i;
               double[] next = v(side * (x + .02), 3.25 + Math.sin(a) * r * .75, cz + end * Math.cos(a) * r);
               s.limb(last, next, .1 - i * .004, i % 3 == 0 ? GREENED : GILT);
               last = next;
            }
            double[] p = v(side * .3, 4.3, end * 3.85);
            for (int i = 1; i <= 6; i++) {
               double a = i * .75;
               double[] q = v(side * (.3 + .12 * i), 4.3 + .55 * Math.sin(a), end * (3.85 + .35 * Math.sin(a * .7)));
               s.limb(p, q, .15 - i * .012, GILT);
               p = q;
            }
         }
      }
      // corner posts: herons that hold the roof
      for (int side = -1; side <= 1; side += 2) {
         for (int end = -1; end <= 1; end += 2) {
            heron(s, side * 1.75, end * 2.75, side, end);
         }
         // window posts by the doors
         for (int end = -1; end <= 1; end += 2) {
            s.box(side * 2.14 - .08, 4.3, end * 1.05 - .08, side * 2.14 + .08, 6.5, end * 1.05 + .08, GILT);
            s.box(side * 2.14 - .12, 2.6, end * 1.05 - .1, side * 2.14 + .12, 4.4, end * 1.05 + .1, LACQUERUP);
         }
         // side curtains, half drawn
         for (int end = -1; end <= 1; end += 2) {
            for (int i = 0; i < 5; i++) {
               double z = end * (1.3 + i * .3), x = 2.02 - i * .05;
               s.bar(v(side * x, 6.45, z), v(side * (x + .06 * (i % 2)), 4.4 + .1 * (i % 2), z + end * .05), v(0, 0, 1), .32, .08 + .05 * (i % 2), Sculpt.ROYAL);
            }
         }
      }
      // the roof: a low vault with a fringe, and the crown
      for (int i = 0; i < 9; i++) {
         double t = (i - 4) / 4.5, y = 6.62 + .75 * (1 - t * t), x = t * 2.35;
         s.box(x - .3, y - .1, -3.3 + Math.abs(t) * .4, x + .3, y + .08, 3.3 - Math.abs(t) * .4, i % 2 == 0 ? LACQUER : LACQUERUP);
      }
      for (int end = -1; end <= 1; end += 2) {
         s.bar(v(-2.35, 6.6, end * 3.05), v(2.35, 6.6, end * 3.05), v(0, 1, 0), .3, .26, GILT);
         s.bar(v(-1.7, 6.95, end * 3.1), v(0, 7.36, end * 3.28), v(0, 1, 0), .2, .16, GILT);
         s.bar(v(1.7, 6.95, end * 3.1), v(0, 7.36, end * 3.28), v(0, 1, 0), .2, .16, GILT);
         s.bar(v(end * 2.32, 6.6, -3.05), v(end * 2.32, 6.6, 3.05), v(0, 1, 0), .3, .22, GILT);
         for (int i = 0; i < 15; i++) {
            double l = .28 + .16 * Sculpt.hash(i, end, 8);
            s.box(-2.2 + i * .31 - .1, 6.45 - l, end * 3.08 - .04, -2.2 + i * .31 + .1, 6.46, end * 3.08 + .04, Sculpt.ROYAL);
            s.box(end * 2.36 - .04, 6.45 - l, -2.9 + i * .41 - .13, end * 2.36 + .04, 6.46, -2.9 + i * .41 + .13, Sculpt.ROYAL);
         }
      }
      s.disc(v(0, 7.42, 0), v(0, 1, 0), 1.15, .22, 8, Sculpt.ROYAL);
      s.disc(v(0, 7.52, 0), v(0, 1, 0), .8, .2, 8, GILT);
      s.at(0, 7.55, 0, 22.5, 2.4);
      s.crown(1, 0, 5.4, Sculpt.PALECRY);
      s.ring(v(0, 3, 0), v(0, 1, 0), 5.2, .6, .6, 10, GILT, 0);
      s.at(0, 0, 0, 0, 16);
      // the coachman's box, empty
      s.bar(v(0, 3.4, 3.7), v(0, 4.1, 5.3), v(1, 0, 0), 1.7, .16, LACQUER);
      s.box(-.95, 4.1, 4.7, .95, 4.32, 5.5, STRAPUP);
      s.box(-1, 4.3, 4.62, 1, 4.95, 4.78, LACQUERUP);
      s.bar(v(0, 3.3, 5.4), v(0, 3.05, 6.2), v(1, 0, 0), 1.6, .1, LACQUER);
      s.limb(v(1.05, 4.2, 4.9), v(1.5, 6.6, 5.4), .07, STICK);
      s.limb(v(1.5, 6.6, 5.4), v(1.3, 6.4, 6.6), .035, STICK);
      // inside there are no seats: a bed with straps, a stand, and one dry tube
      s.box(-1.05, 3.15, -2.7, 1.05, 3.5, 2.2, Sculpt.IRON);
      s.box(-1, 3.5, -2.6, 1, 3.85, 2.1, Sculpt.LINEN);
      s.box(-.75, 3.83, -2.5, .75, 4.12, -1.6, Sculpt.LINEN);
      s.bar(v(0, 3.92, -1), v(0, 3.9, 2.12), v(1, 0, 0), 2.1, .1, Sculpt.RED);
      s.bar(v(-1.08, 3.85, .4), v(-1.2, 3.2, .5), v(0, 0, 1), 1.9, .08, Sculpt.RED);
      for (int i = 0; i < 3; i++) {
         s.box(-1.08, 3.9, -1.3 + i * 1.2, 1.08, 4, -1.08 + i * 1.2, STRAP);
         s.box(-.15, 3.95, -1.34 + i * 1.2, .15, 4.05, -1.04 + i * 1.2, GILT);
         for (int side = -1; side <= 1; side += 2) {
            s.bar(v(side * 1.08, 3.95, -1.2 + i * 1.2), v(side * 1.24, 3.3, -1.15 + i * 1.2), v(0, 0, 1), .2, .06, STRAP);
         }
      }
      s.limb(v(1.4, 3.1, -2), v(1.4, 6.1, -2), .07, Sculpt.STEEL);
      s.limb(v(1.1, 6.05, -2), v(1.7, 6.05, -2), .06, Sculpt.STEEL);
      s.box(1, 5.4, -2.1, 1.25, 5.95, -1.9, Sculpt.GLASS);
      s.tube(v(1.12, 5.4, -2), v(.7, 4.05, -1.3), .3, .06, Sculpt.TUBE);
      s.limb(v(.7, 4.05, -1.3), v(.62, 3.98, -1), .06, Sculpt.TUBE);
      for (int side = -1; side <= 1; side += 2) {
         // doors hung at their front edge, so that open they are seen from the hall
         s.bone(side < 0 ? "doorL" : "doorR", "body", v(side * 2.22, 4, .95));
         s.bar(v(side * 2.22, 3.1, -.92), v(side * 2.22, 3.1, .92), v(0, 1, 0), 1.1, .13, LACQUERUP);
         s.bar(v(side * 2.2, 4, -.92), v(side * 2.2, 4, .92), v(0, 1, 0), .76, .12, LACQUER);
         s.bar(v(side * 2.26, 4.4, -.92), v(side * 2.26, 4.4, .92), v(0, 1, 0), .14, .16, GILT);
         for (int end = -1; end <= 1; end += 2) {
            s.box(side * 2.22 - .07, 4.4, end * .86 - .07, side * 2.22 + .07, 6.3, end * .86 + .07, GILT);
         }
         s.box(side * 2.22 - .08, 6.24, -.93, side * 2.22 + .08, 6.42, .93, GILT);
         s.ring(v(side * 2.32, 3.4, 0), v(1, 0, 0), .34, .07, .08, 10, GILT, 0);
         s.disc(v(side * 2.3, 3.4, 0), v(1, 0, 0), .2, .08, 5, GREENED);
         s.box(side * 2.36 - .06, 4.12, -.74, side * 2.36 + .06, 4.22, -.46, GILT);
         for (int i = 0; i < 5; i++) {
            s.bar(v(side * 2.12, 6.2, -.66 + i * .33), v(side * (2.1 - .05 * (i % 2)), 4.45, -.64 + i * .33), v(0, 0, 1), .36, .08, Sculpt.ROYAL);
         }
         // front curtains
         s.bone(side < 0 ? "curtainL" : "curtainR", "body", v(side * 1.7, 6.5, 2.9));
         for (int i = 0; i < 6; i++) {
            double x = side * (.15 + i * .28);
            s.bar(v(x, 6.5, 2.92), v(x + side * .03, 4.4 + .08 * (i % 2), 2.96 + .07 * (i % 2)), v(1, 0, 0), .32, .08 + .05 * (i % 2), Sculpt.ROYAL);
         }
         // the lamps
         s.bone(side < 0 ? "lampL" : "lampR", "body", v(side * 2.35, 5.4, 3.5));
         s.bar(v(side * 1.75, 4.5, 3.05), v(side * 2.35, 5, 3.5), v(0, 1, 0), .16, .12, GILT);
         s.bar(v(side * 2.35, 4.95, 3.5), v(side * 2.35, 5.5, 3.5), v(1, 0, 0), .1, .1, GILT);
         s.disc(v(side * 2.35, 5.5, 3.5), v(0, 1, 0), .34, .12, 6, GILT);
         s.disc(v(side * 2.35, 6.42, 3.5), v(0, 1, 0), .4, .12, 6, GILT);
         s.disc(v(side * 2.35, 6.55, 3.5), v(0, 1, 0), .26, .2, 6, GREENED);
         s.shard(v(side * 2.35, 6.6, 3.5), v(side * 2.35, 7.05, 3.5), .16, GILT);
         for (int i = 0; i < 6; i++) {
            double a = Math.PI * i / 3;
            s.limb(v(side * 2.35 + Math.cos(a) * .33, 5.5, 3.5 + Math.sin(a) * .33), v(side * 2.35 + Math.cos(a) * .37, 6.42, 3.5 + Math.sin(a) * .37), .05, GILT);
         }
         s.bone(side < 0 ? "flameL" : "flameR", side < 0 ? "lampL" : "lampR", v(side * 2.35, 5.6, 3.5));
         s.disc(v(side * 2.35, 5.76, 3.5), v(0, 1, 0), .16, .3, 5, Sculpt.AMBER);
         s.shard(v(side * 2.35, 5.7, 3.5), v(side * 2.35, 6.36, 3.5), .24, Sculpt.AMBER);
      }
   }

   private static void heron(Sculpt s, double x, double z, int side, int end) {
      s.limb(v(x, 4.3, z), v(x + side * .06, 5, z), .07, GILT);
      s.limb(v(x, 4.3, z - end * .14), v(x - side * .02, 5, z - end * .05), .07, GILT);
      s.disc(v(x, 4.34, z), v(0, 1, 0), .26, .16, 6, GREENED);
      loft(s, new double[][] {{x - side * .2, 4.85, z - end * .2, .2, .2}, {x, 5.1, z, .36, .42}, {x + side * .04, 5.42, z + end * .06, .26, .34}}, GILT, GREENED);
      double[] p = v(x + side * .05, 5.5, z + end * .08);
      double[][] neck = {{.18, 5.72, .16}, {.1, 5.96, .3}, {.02, 6.16, .22}, {.1, 6.34, .28}};
      for (double[] q : neck) {
         double[] w = v(x + side * q[0], q[1], z + end * q[2]);
         s.limb(p, w, .12, GILT);
         p = w;
      }
      s.shard(p, v(p[0] + side * .3, p[1] - .16, p[2] + end * .42), .1, GILT);
      for (int k = -1; k <= 1; k += 2) {
         for (int i = 0; i < 4; i++) {
            s.bar(v(x - side * .05 + k * end * .14, 5.3 - i * .05, z + k * .1), v(x + k * end * (.3 + i * .05) - side * i * .06, 6.5 - i * .24, z + k * side * (.25 + i * .07)), v(1, 0, 0), .16, .06, i % 2 == 0 ? GILT : GREENED);
         }
      }
   }

   // ---------------------------------------------------------------- chains, lines, prints, oil

   /** How the six lines run: x, height and z at the carriage, then at the collar; the number of links. */
   public static final double[][] LINES = {{-.9, 3.2, -39.8, -2, 1.2, -21.8, 26}, {.9, 3.2, -39.8, 2, 1.2, -21.8, 26}, {-.6, 3.1, -39.8, -2, 1.2, -27.8, 17}, {.6, 3.1, -39.8, 2, 1.2, -27.8, 17}, {-1.2, 3, -39.8, -.8, 1.4, -33.9, 9}, {1.2, 3, -39.8, .8, 1.4, -33.9, 9}};

   private static void chains(Sculpt s) {
      s.at(0, 0, 0, 0, 16);
      for (int l = 0; l < LINES.length; l++) {
         double[] a = LINES[l];
         double len = Math.hypot(a[5] - a[2], a[4] - a[1]) / a[6];
         for (int i = 0; i < a[6]; i++) {
            // each made lying along z, about its own middle
            s.bone("c" + l + "_" + i, "root", v(0, 0, 0));
            double h = len * .62, w = .15, t = .085;
            boolean flat = i % 2 == 0;
            for (int k = -1; k <= 1; k += 2) {
               double[] o = flat ? v(k * w, 0, 0) : v(0, k * w, 0);
               s.limb(v(o[0], o[1], -h * .7), v(o[0], o[1], h * .7), t, i % 7 == 3 ? GREENED : GILT);
               double[] e = flat ? v(w, 0, 0) : v(0, w, 0);
               s.limb(v(-e[0], -e[1], k * h * .74), v(e[0], e[1], k * h * .74), t * 1.05, GILT);
            }
         }
      }
   }

   private static void six(Sculpt s) {
      s.at(0, 0, 0, 0, 16);
      for (int l = 0; l < 6; l++) {
         s.bone("line" + l, "root", v(0, 0, 0));
         for (int i = 0; i < 14; i++) {
            s.bone("p" + l + "_" + i, "root", v(0, 0, 0));
            double w = .14 - i * .004;
            s.box(-.32, -.03, -w, .32, .03, w, i % 5 == 4 ? PALER : PALE);
            s.box(-.28, -.04, -w * .45, .28, .08, w * .45, PALE);
         }
         for (int i = 0; i < 7; i++) {
            double t = i / 6.0, h = .36 * Math.sin(Math.PI * (0.12 + 0.8 * t)), w = .34 * Math.sin(Math.PI * (0.1 + 0.75 * t)) + .06;
            s.bone("line" + l, "root", v(0, 0, 0));
            s.box(-.6 + i * .17, -.05, -w, -.42 + i * .17, h, w, i % 2 == 0 ? PALE : WATER);
         }
         for (int i = 0; i < 4; i++) {
            taper(s, v(-.35 + i * .16, .1, (i % 2 - .5) * .12), v(-.8 + i * .14, .6 + .12 * (i % 3), (i % 2 - .5) * .28), .1, .03, 3, MANE);
         }
      }
      // where they have met: one ring that lies there
      for (int i = 0; i < 44; i++) {
         s.bone("m" + i, "root", v(0, 0, 0));
         s.box(-.52, -.03, -.12, .52, .03, .12, PALE);
         s.box(-.46, -.04, -.05, .46, .07, .05, PALE);
      }
   }

   /** Round and round the hall, all beginning and ending at the carriage. */
   private static void prints(Sculpt s) {
      s.at(0, 0, 0, 0, 16);
      for (int r = 0; r < 14; r++) {
         s.bone("round" + r, "root", v(0, -.5, 0));
         double far = 10.6 + r * .93;
         int n = (int)(far * Math.PI * 2 / 2.1);
         for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n + r * .4 + .02 * Sculpt.hash(i, r, 5), d = far + .8 * (Sculpt.hash(i, r, 6) - .5) + (i % 2) * .5, x = Math.sin(a) * d, z = Floor07Water.CIRCLE + Math.cos(a) * d;
            if (!Floor07Water.wet((int)Math.round(x), (int)Math.round(z)) || Floor07Water.kind((int)Math.round(x), (int)Math.round(z)) == Floor07Water.LAMP) {
               continue;
            }
            double c = Math.cos(a), q = -Math.sin(a);
            for (int k = -1; k <= 1; k += 2) {
               double ox = Math.sin(a) * k * .11, oz = Math.cos(a) * k * .11;
               s.bar(v(x + ox, -.485, z + oz), v(x + ox * 1.9 + c * .42, -.485, z + oz * 1.9 + q * .42), v(0, 1, 0), .03, .13, PRINT);
            }
         }
      }
      for (int i = 0; i < 48; i++) {
         s.bone("wave" + i, "root", v(0, 0, 0));
         s.box(-1.2, -.02, -.09, 1.2, .03, .09, PALE);
      }
   }

   private static void oil(Sculpt s) {
      s.at(0, 0, 0, 0, 16);
      s.bone("pool", "root", v(0, 0, 0));
      for (int i = 0; i < 22; i++) {
         double a = i * 2.4, r = 2.2 * Math.sqrt((i + .5) / 22), x = Math.cos(a) * r, z = Math.sin(a) * r, w = .3 + .35 * Sculpt.hash(i, 1, 4);
         s.bar(v(x - w, .02 + i * .0015, z), v(x + w, .02 + i * .0015, z + w * .4), v(0, 0, 1), w * 1.5, .03, i % 3 == 0 ? HOT : Sculpt.HOOD);
      }
      for (int i = 0; i < 18; i++) {
         double a = i * 2.4 + .5, r = 2.3 * Math.sqrt((i + .5) / 18), x = Math.cos(a) * r, z = Math.sin(a) * r, h = .55 + .7 * Sculpt.hash(i, 5, 2);
         s.bone("fire" + i, "root", v(x, 0, z));
         s.shard(v(x, 0, z), v(x + .1, h, z), .3, HOT);
         s.shard(v(x + .08, 0, z + .06), v(x - .05, h * .66, z), .2, HOTTER);
         s.shard(v(x - .14, 0, z), v(x - .26, h * .55, z + .1), .16, HOT);
      }
   }
}
