package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/** The Drummer and those who keep time with him. Sixteenths of a block, feet at 0, faces to the south. */
final class GateC6Bodies {
   static final Mat LACQ = mat(Sculpt.PLANK, .02, .35, 0xa62a20, 0x942319, 0xb8342a), LACQD = mat(Sculpt.PLANK, 0, .3, 0x561712, 0x48120e, 0x641c16), HIDE = mat(Sculpt.CLOTH, .03, .15, 0xe2d0a6, 0xd6c398, 0xecdcb6), HIDED = mat(Sculpt.CLOTH, 0, .1, 0xb89c6c, 0xa98e60, 0xc6aa7a), INK = mat(Sculpt.CLOTH, 0, .1, 0x2a2024, 0x22191d), WOOD = mat(Sculpt.PLANK, 0, .15, 0x5a3f2c, 0x4e3626, 0x684a34), WOODD = mat(Sculpt.PLANK, 0, .1, 0x33241b, 0x2a1d16, 0x3e2d22), PALEW = mat(Sculpt.PLANK, 0, .2, 0xb48a56, 0xa57c4a, 0xc49a64),
      ROPE = mat(Sculpt.CLOTH, 0, .1, 0xd6c79c, 0xc6b68a, 0xe2d5ae), BRASS = mat(Sculpt.METAL, .06, .9, 0xc99a44, 0xb6893a, 0xdcae56), DULL = mat(Sculpt.METAL, 0, .5, 0x6e5230, 0x614728, 0x7c5e38), IRON = mat(Sculpt.METAL, 0, .7, 0x4a4a50, 0x3e3e44, 0x585860), INDIGO = mat(Sculpt.CLOTH, 0, .05, 0x2c3c64, 0x243254, 0x364874), INDIGOD = mat(Sculpt.CLOTH, 0, .05, 0x1a2340, 0x151c34, 0x212b4c), LINEN = mat(Sculpt.CLOTH, .02, .05, 0xe8e2d2, 0xd8d1c0, 0xf2eee2), PAPER = mat(Sculpt.CLOTH, .05, 0, 0xf4eedc, 0xe6dfcb), PAPERR = mat(Sculpt.CLOTH, .03, 0, 0xc23a2c, 0xaf3024),
      FLESH = mat(Sculpt.CLOTH, 0, .2, 0x8c5a3e, 0x7e4f36, 0x9a6648), FLESHD = mat(Sculpt.CLOTH, 0, .1, 0x643e2c, 0x583626, 0x704834), HAIR = mat(Sculpt.CLOTH, 0, .4, 0x1d1a1e, 0x161317, 0x28242a), STRAW = mat(Sculpt.CLOTH, 0, .1, 0xc6a45e, 0xb59452, 0xd6b46e), STRAWD = mat(Sculpt.CLOTH, 0, .1, 0x8e7240, 0x806636, 0x9c804c), VOID = mat(Sculpt.CLOTH, 0, 0, 0x0e0c10, 0x0a080c), GOLD = mat(Sculpt.GLOW, 3.4, 0, 0xffcc66, 0xffc050), EYE = mat(Sculpt.GLOW, 4, 0, 0xffd98a);

   private GateC6Bodies() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "clapper" -> clapper(s);
         case "thudder" -> thudder(s);
         case "cymbalist" -> cymbalist(s);
         case "drummer" -> drummer(s);
         default -> {
         }
      }
   }

   private static String side(int d) {
      return d < 0 ? "R" : "L";
   }

   // ---------------------------------------------------------------- drums

   /** A drum that lies along z, from z0 to z1: bulging staves, two hoops. No skins. */
   static void barrel(SculptProps s, double x, double y, double z0, double z1, double r, int staves, Mat a, Mat b, Mat hoop) {
      double mid = (z0 + z1) / 2, fat = r * 1.1;
      for (int i = 0; i < staves; i++) {
         double q = Math.PI * 2 * i / staves, c = Math.cos(q), w = Math.sin(q), wide = 2.25 * Math.PI * fat / staves;
         Mat m = i % 3 == 0 ? b : a;
         s.bar(v(x + c * r, y + w * r, z0), v(x + c * fat, y + w * fat, mid + .1), v(-w, c, 0), wide, r * .13, m);
         s.bar(v(x + c * fat, y + w * fat, mid - .1), v(x + c * r, y + w * r, z1), v(-w, c, 0), wide, r * .13, m);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.ring(v(x, y, mid + d * (z1 - z0) * .42), v(0, 0, 1), r * 1.09, r * .1, (z1 - z0) * .07, staves + 2, hoop, 0);
      }
   }

   /** A skin on it, looking along {@code d} (1 south): hide, nails, and what is painted there: a ring that does not close. */
   static void skin(SculptProps s, double x, double y, double z, int d, double r, int nails) {
      s.disc(v(x, y, z), v(0, 0, 1), r * .97, r * .07, 14, HIDE);
      s.ring(v(x, y, z + d * r * .03), v(0, 0, 1), r * .97, r * .1, r * .1, 22, HIDED, 0);
      s.ring(v(x, y, z + d * r * .045), v(0, 0, 1), r * .62, r * .11, r * .03, 20, INK, .2);
      s.disc(v(x, y, z + d * r * .045), v(0, 0, 1), r * .2, r * .03, 6, LACQ);
      for (int i = 0; i < nails; i++) {
         double q = Math.PI * 2 * i / nails;
         s.box(x + Math.cos(q) * r - r * .045, y + Math.sin(q) * r - r * .045, z - r * .07, x + Math.cos(q) * r + r * .045, y + Math.sin(q) * r + r * .045, z + r * .1, BRASS);
      }
   }

   /** Folded paper on a rope: zigzag, hanging. */
   static void paper(SculptProps s, double x, double y, double z, double l, double wd, Mat m) {
      for (int i = 0; i < 3; i++) {
         double k = i % 2 == 0 ? 1 : -1;
         s.bar(v(x - k * wd * .22 * i, y - i * l / 3, z), v(x + k * wd * .3, y - (i + 1.1) * l / 3, z + .2), v(1, 0, 0), wd, .3, m);
      }
   }

   // ---------------------------------------------------------------- the Clapper

   /** Two boards that hate each other, on bird's legs. 20 high. */
   private static void clapper(SculptProps s) {
      s.bone("body", "root", v(0, 9, -3));
      s.limb(v(0, 9, -5), v(0, 10.4, -1), 5, WOODD);
      for (int i = 0; i < 4; i++) {
         s.ring(v(0, 9.6 + .2 * i, -4 + i * 1.1), v(0, .3, 1), 2.9, .8, .9, 9, i % 2 == 0 ? ROPE : PAPERR, 0);
      }
      for (int t = 0; t < 2; t++) {
         boolean top = t == 0;
         double k = top ? 1 : -1, y = 9.8;
         s.bone(top ? "top" : "low", "body", v(0, 9.8, -2));
         for (int i = 0; i < 5; i++) {
            double z = -1.4 + i * 3.4, wide = 6.6 + 2.2 * Math.sin(Math.PI * (i + .8) / 6);
            s.box(-wide / 2, y + (top ? .25 : -2.5), z, wide / 2, y + (top ? 2.5 : -.25), z + 3.6, i % 2 == 0 ? PALEW : WOOD);
            s.box(-wide / 2 + .7, y + (top ? .02 : -.4), z + .2, wide / 2 - .7, y + (top ? .4 : -.02), z + 3.3, LACQ);
         }
         s.box(-2.6, y + (top ? .3 : -2.2), 15, 2.6, y + (top ? 2.2 : -.3), 17.6, WOODD);
         if (top) {
            // an eye painted on each side, and brows that were cut with a knife
            for (int d = -1; d <= 1; d += 2) {
               s.disc(v(d * 4.15, 11.2, 7.4), v(1, 0, 0), 1.5, .5, 6, LINEN);
               s.box(d * 4.4 - .3, 10.6, 7.2, d * 4.4 + .3, 11.8, 8.4, INK);
               s.bar(v(d * 3.6, 12.6, 4), v(d * 3.8, 13.4, 10), v(1, 0, 0), 1.6, .9, LACQD);
            }
            for (int i = 0; i < 5; i++) {
               s.shard(v(-2.4 + i * 1.2, 12, -1 + i % 2), v(-3.8 + i * 1.9, 17.4 + 1.6 * hash(i, 1, 61), -4 - 2 * hash(i, 2, 61)), 1.1, i % 2 == 0 ? PAPERR : HAIR);
            }
         }
         for (int d = -1; d <= 1; d += 2) {
            for (int i = 0; i < 4; i++) {
               s.box(d * 3.3 - .4, y + k * .1 - .35, 3 + i * 3.4, d * 3.3 + .4, y + k * .1 + .35, 4.2 + i * 3.4, BRASS);
            }
         }
      }
      s.bone("tail", "body", v(0, 10, -5));
      for (int i = 0; i < 5; i++) {
         s.bar(v((i - 2) * .8, 10, -5), v((i - 2) * 2.8, 13 - Math.abs(i - 2) * 1.6, -14 - 2 * hash(i, 3, 61)), v(1, 0, 0), 2, .4, i % 2 == 0 ? PAPER : PAPERR);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "body", v(d * 2.2, 8.4, -3));
         s.limb(v(d * 2.2, 8.8, -3), v(d * 3, 4.8, -5.4), 1.5, PALEW);
         s.bone("shin" + side(d), "leg" + side(d), v(d * 3, 4.8, -5.4));
         s.limb(v(d * 3, 5, -5.4), v(d * 3, .4, -2.6), 1.1, WOODD);
         for (int i = -1; i <= 1; i++) {
            s.limb(v(d * 3, .4, -2.8), v(d * 3 + i * 1.7, .3, .4), .8, WOODD);
         }
         s.limb(v(d * 3, .4, -2.8), v(d * 3, .3, -4.6), .8, WOODD);
      }
   }

   // ---------------------------------------------------------------- the Thudder

   /** A drum that got up. Its tail is the stick. 38 high without it. */
   private static void thudder(SculptProps s) {
      s.bone("trunk", "root", v(0, 20, 0));
      int n = 14;
      for (int i = 0; i < n; i++) {
         double q = Math.PI * 2 * i / n, c = Math.cos(q), w = Math.sin(q);
         Mat m = i % 3 == 0 ? LACQD : LACQ;
         s.bar(v(c * 12.4, 12, w * 12.4), v(c * 14.8, 23.1, w * 14.8), v(-w, 0, c), 7.2, 2, m);
         s.bar(v(c * 14.8, 22.9, w * 14.8), v(c * 13, 34, w * 13), v(-w, 0, c), 7.2, 2, m);
         // lacing, from hoop to hoop
         double q2 = Math.PI * 2 * (i + .5) / n;
         s.limb(v(c * 14.2, 33, w * 14.2), v(Math.cos(q2) * 15.8, 22.6, Math.sin(q2) * 15.8), .9, ROPE);
         s.limb(v(Math.cos(q2) * 15.8, 22.6, Math.sin(q2) * 15.8), v(c * 13.6, 13, w * 13.6), .9, ROPE);
      }
      s.disc(v(0, 12.4, 0), v(0, 1, 0), 12, 1.6, 7, WOODD);
      s.ring(v(0, 33.6, 0), v(0, 1, 0), 13.9, 1.8, 2, 18, HIDED, 0);
      s.ring(v(0, 14, 0), v(0, 1, 0), 13.6, 1.5, 1.6, 16, IRON, 0);
      s.bone("skin", "trunk", v(0, 34, 0));
      s.disc(v(0, 34.4, 0), v(0, 1, 0), 13, .9, 12, HIDE);
      s.ring(v(0, 34.95, 0), v(0, 1, 0), 8, 1.5, .3, 18, INK, .2);
      s.disc(v(0, 34.95, 0), v(0, 1, 0), 2.4, .3, 5, LACQ);
      s.bone("glow", "trunk", v(0, 23, 0));
      s.ring(v(0, 22.8, 0), v(0, 1, 0), 15.5, .5, 1.4, 20, GOLD, 0);
      // a carved face, hung from the front
      s.bone("head", "trunk", v(0, 24, 13));
      s.box(-6.4, 17, 13, 6.4, 27, 17.4, LACQD);
      s.box(-7.2, 25.4, 13.4, 7.2, 29, 18.6, LACQ);
      s.bar(v(-7, 26.8, 18.4), v(-1, 24.4, 19.4), v(0, 1, 0), 2.6, 2.2, HAIR);
      s.bar(v(7, 26.8, 18.4), v(1, 24.4, 19.4), v(0, 1, 0), 2.6, 2.2, HAIR);
      s.box(-1.9, 19.4, 17, 1.9, 24.4, 20.6, LACQ);
      s.box(-3, 18.6, 17, 3, 20.6, 20, LACQ);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 3.9 - 1.5, 21.4, 17.2, d * 3.9 + 1.5, 24, 18.2, LINEN);
         s.box(d * 3.7 - .6, 21.8, 18, d * 3.7 + .6, 23.2, 18.6, INK);
         s.limb(v(d * 7, 26, 15), v(d * 11, 29, 13), 2.2, BRASS);
         s.shard(v(d * 11, 28.8, 13), v(d * 12.6, 34.8, 14.6), 1.8, BRASS);
         s.shard(v(d * 4.6, 16.6, 18), v(d * 5.4, 21.4, 19), 1.4, LINEN);
         s.bar(v(d * 6.6, 24, 15), v(d * 8.8, 17, 15), v(0, 0, 1), 4, 1.2, HAIR);
      }
      s.bone("jaw", "head", v(0, 17.6, 14));
      s.box(-5.6, 13.6, 13.4, 5.6, 17, 18.6, LACQ);
      s.box(-4.4, 16.6, 14, 4.4, 17.5, 18, INK);
      for (int i = 0; i < 6; i++) {
         s.box(-4.4 + i * 1.5, 16.6, 17.6, -3.3 + i * 1.5, 18.4, 18.5, LINEN);
      }
      for (int i = 0; i < 7; i++) {
         s.bar(v(-4.5 + i * 1.5, 14, 17), v(-5.4 + i * 1.8, 7 + 2 * hash(i, 4, 62), 16.4), v(1, 0, 0), 1.7, 1, i % 2 == 0 ? HAIR : ROPE);
      }
      // the tail: three lengths, and a head bound in rope
      s.bone("tail", "trunk", v(0, 24, -14));
      s.limb(v(0, 24, -13), v(0, 34, -24), 4, WOOD);
      s.bone("tail2", "tail", v(0, 34, -24));
      s.limb(v(0, 33.4, -23.6), v(0, 50, -22), 3.2, WOOD);
      s.ring(v(0, 34, -24), v(1, 0, 0), 2.6, 1, 3.6, 8, BRASS, 0);
      s.bone("tail3", "tail2", v(0, 50, -22));
      s.limb(v(0, 49.6, -22.2), v(0, 55, -8), 2.6, WOOD);
      s.ring(v(0, 50, -22), v(1, 0, 0), 2.1, .9, 3, 8, BRASS, 0);
      mallet(s, v(0, 56.6, -8), v(0, 50.4, -5), 4.6);
      for (int k = 0; k < 4; k++) {
         int d = k % 2 * 2 - 1;
         boolean fore = k < 2;
         String q = (fore ? "fore" : "hind") + side(d);
         double x = d * 8.6, z = fore ? 8 : -8;
         s.bone(q, "trunk", v(x, 14, z));
         s.limb(v(x, 15.4, z), v(x + d * 1.4, 6.4, z * 1.1), 6.4, WOOD);
         s.limb(v(x + d * 1.4, 8, z * 1.1), v(x + d * 1.4, 1, z * 1.1 + .6), 5, WOODD);
         s.ring(v(x + d * 1.4, 5.6, z * 1.1), v(0, 1, 0), 3.4, 1, 1.4, 8, BRASS, 0);
         s.box(x + d * 1.4 - 3.4, 0, z * 1.1 - 2.6, x + d * 1.4 + 3.4, 2, z * 1.1 + 4, IRON);
      }
   }

   /** The head of a beater, from end to end: wood bound round and round with rope, red at both faces. */
   private static void mallet(SculptProps s, double[] a, double[] b, double r) {
      double[] m0 = mix(a, b, .12), m1 = mix(a, b, .88);
      s.limb(m0, m1, r * 1.62, ROPE);
      double[] n = v(b[0] - a[0], b[1] - a[1], b[2] - a[2]);
      s.disc(a, n, r * .92, r * .34, 6, LACQ);
      s.disc(b, n, r * .92, r * .34, 6, LACQ);
      for (int i = 0; i < 4; i++) {
         s.ring(mix(a, b, .2 + .2 * i), n, r * .92, r * .2, r * .3, 10, i % 2 == 0 ? ROPE : HIDED, 0);
      }
   }

   // ---------------------------------------------------------------- the Cymbalist

   /** Straw, paper and two bronze plates. 37 high. */
   private static void cymbalist(SculptProps s) {
      s.bone("hips", "root", v(0, 15, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "root", v(d * 2.4, 14, 0));
         s.limb(v(d * 2.4, 14.6, 0), v(d * 2.8, 2, 0), 2.6, WOODD);
         s.box(d * 2.8 - 1.9, 0, -2.4, d * 2.8 + 1.9, 1, 3.4, PALEW);
         s.box(d * 2.8 - 1.7, 1, -1.8, d * 2.8 + 1.7, 2.6, 2.4, LINEN);
      }
      s.bone("chest", "hips", v(0, 16, 0));
      s.limb(v(0, 14, 0), v(0, 28, 0), 6, INDIGOD);
      // the coat: paper over straw, strip upon strip
      for (int row = 0; row < 4; row++) {
         s.bone("coat" + row % 2, "chest", v(0, 26, 0));
         int n = 11 + row;
         for (int i = 0; i < n; i++) {
            double q = Math.PI * 2 * (i + .5 * (row & 1)) / n, c = Math.cos(q), w = Math.sin(q), h = hash(i, row, 63), top = 28.6 - row * 5, r = 3.4 + row * .8;
            s.bar(v(c * r, top, w * r * .8), v(c * (r + 2.4 + .8 * h), top - 8.6 - 2 * h, w * (r + 2.2 + .8 * h) * .85), v(-w, 0, c), 3.3, .5, (i + row) % 5 == 0 ? PAPERR : (i + row) % 3 == 0 ? STRAW : row == 3 ? STRAWD : PAPER);
         }
      }
      s.ring(v(0, 17.4, 0), v(0, 1, 0), 5.9, 1, 1.6, 12, ROPE, 0);
      s.bone("head", "chest", v(0, 29, 0));
      s.box(-2.7, 28.4, -2.6, 2.7, 34, 2.8, VOID);
      s.box(-1.9, 31, 2.7, -.8, 31.8, 3.1, EYE);
      s.box(.8, 31, 2.7, 1.9, 31.8, 3.1, EYE);
      // a hat as wide as he is broad
      for (int i = 0; i < 16; i++) {
         double q = Math.PI * i / 8, c = Math.cos(q), w = Math.sin(q);
         s.bar(v(c * .6, 38, w * .6), v(c * 9.6, 31.6, w * 9.6), v(-w, 0, c), 4, .7, i % 2 == 0 ? STRAW : STRAWD);
         if (i % 2 == 0 && w < .8) {
            paper(s, c * 9.2, 31.4, w * 9.2, 6.6 + 2 * hash(i, 5, 63), 1.7, i % 6 == 0 ? PAPERR : PAPER);
         }
      }
      s.shard(v(0, 37.4, 0), v(0, 41.4, 0), 1.8, LACQ);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("arm" + side(d), "chest", v(d * 4.6, 26.6, 0));
         s.limb(v(d * 4.4, 26.8, 0), v(d * 8.4, 20.4, 1), 3, INDIGO);
         s.bone("fore" + side(d), "arm" + side(d), v(d * 8.4, 20.4, 1));
         s.limb(v(d * 8.4, 20.6, 1), v(d * 8.8, 15, 7), 2.2, LINEN);
         s.bone("cym" + side(d), "fore" + side(d), v(d * 8.8, 14.6, 7.6));
         cymbal(s, v(d * 8.4, 14.2, 8), v(-d, .12, .2), 6.2);
      }
   }

   /** A bronze plate with a boss and a red cord. */
   static void cymbal(SculptProps s, double[] c, double[] n, double r) {
      double l = Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]), x = n[0] / l, y = n[1] / l, z = n[2] / l;
      s.disc(c, n, r, r * .08, 9, BRASS);
      s.ring(c, n, r * .98, r * .09, r * .13, 18, IRON, 0);
      s.ring(c, n, r * .66, r * .05, r * .13, 14, HIDED, 0);
      s.disc(v(c[0] - x * r * .1, c[1] - y * r * .1, c[2] - z * r * .1), n, r * .34, r * .2, 5, BRASS);
      s.limb(v(c[0] - x * r * .2, c[1] - y * r * .2, c[2] - z * r * .2), v(c[0] - x * r * .5, c[1] - y * r * .5 - r * .3, c[2] - z * r * .5), r * .16, LACQ);
   }

   // ---------------------------------------------------------------- the Drummer

   /** His chest is a drum, his arms reach the ground, and his ears are bound. 82 high, 72 across the shoulders. */
   private static void drummer(SculptProps s) {
      s.bone("hips", "root", v(0, 26, 0));
      s.box(-10, 21, -8, 10, 29, 8, INDIGOD);
      for (int i = 0; i < 4; i++) {
         s.ring(v(0, 25 + i * 1.7, 0), v(0, 1, 0), 11.4 - .2 * i, 1.8, 1.7, 14, i % 2 == 0 ? ROPE : LINEN, 0);
      }
      // the knot, its ends, and the apron
      s.bone("apron", "hips", v(0, 27, 10));
      for (int i = 0; i < 5; i++) {
         s.bar(v((i - 2) * 3, 26, 10.6), v((i - 2) * 3.6, 7 + Math.abs(i - 2) * 2, 13.4 - Math.abs(i - 2) * .5), v(1, 0, 0), 3.7, .9, i % 2 == 0 ? INDIGO : LINEN);
         s.box((i - 2) * 3.6 - 1.7, 6.2 + Math.abs(i - 2) * 2, 12.4 - Math.abs(i - 2) * .5, (i - 2) * 3.6 + 1.7, 7.8 + Math.abs(i - 2) * 2, 14 - Math.abs(i - 2) * .5, BRASS);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(d * 1.4, 28, 12), v(d * 5, 31, 14), 3.4, ROPE);
         s.limb(v(d * 1.2, 27.4, 12), v(d * 3.4, 17, 15.4), 2.2, ROPE);
         // short legs, bent outwards, in wide cloth
         s.bone("leg" + side(d), "root", v(d * 7.4, 25, 0));
         s.limb(v(d * 7, 26, 0), v(d * 12.6, 14.6, 3), 11.4, INDIGO);
         s.limb(v(d * 7.6, 25, -2.4), v(d * 13.4, 13.6, -1), 9.4, INDIGOD);
         s.bone("shin" + side(d), "leg" + side(d), v(d * 12.6, 14.4, 3));
         s.limb(v(d * 12.6, 16, 2.6), v(d * 12.4, 8, .8), 10.4, INDIGO);
         for (int i = 0; i < 4; i++) {
            s.ring(v(d * 12.2, 2.8 + i * 1.7, 0), v(0, 1, 0), 4.2, 1.4, 1.6, 10, i % 2 == 0 ? LINEN : ROPE, 0);
         }
         s.box(d * 12.2 - 3.4, 1.4, -3.6, d * 12.2 + 3.4, 9, 3.4, FLESHD);
         s.box(d * 12.2 - 4.4, 0, -4.4, d * 12.2 + 4.4, 2.6, 8.4, FLESH);
         for (int i = 0; i < 4; i++) {
            s.box(d * 12.2 - 4.2 + i * 2.2, 0, 8, d * 12.2 - 2.4 + i * 2.2, 2, 10, FLESHD);
         }
      }
      s.bone("chest", "hips", v(0, 30, 0));
      barrel(s, 0, 46, -12, 12, 17, 18, LACQ, LACQD, IRON);
      // lacing between the two skins
      for (int i = 0; i < 18; i++) {
         double a = Math.PI * 2 * i / 18, b = Math.PI * 2 * (i + .5) / 18;
         s.limb(v(Math.cos(a) * 18.4, 46 + Math.sin(a) * 18.4, 12), v(Math.cos(b) * 20.4, 46 + Math.sin(b) * 20.4, 0), .9, ROPE);
         s.limb(v(Math.cos(b) * 20.4, 46 + Math.sin(b) * 20.4, 0), v(Math.cos(a) * 18.4, 46 + Math.sin(a) * 18.4, -12), .9, ROPE);
      }
      skin(s, 0, 46, -12.6, -1, 17, 18);
      s.bone("skin", "chest", v(0, 46, 12));
      skin(s, 0, 46, 12.6, 1, 17, 22);
      s.bone("glow", "chest", v(0, 46, 12));
      s.ring(v(0, 46, 13.8), v(0, 0, 1), 13.6, 1.1, .7, 24, GOLD, 0);
      s.disc(v(0, 46, 13.8), v(0, 0, 1), 3.8, .7, 6, GOLD);
      // a crack runs over it later
      s.bone("tear", "chest", v(0, 46, 12));
      double[][] line = {{-11, 55}, {-6.4, 51.6}, {-3.2, 53}, {.6, 47.4}, {3.4, 48.6}, {6.4, 41}, {10.6, 37}};
      for (int i = 0; i + 1 < line.length; i++) {
         s.bar(v(line[i][0], line[i][1], 14), v(line[i + 1][0], line[i + 1][1], 14), v(0, 0, 1), .8, 2.2 - Math.abs(i - 2.5) * .4, VOID);
         s.bar(v(line[i][0], line[i][1], 14.2), v(line[i + 1][0], line[i + 1][1], 14.2), v(0, 0, 1), .7, .7, GOLD);
      }
      // the yoke: rope as thick as a leg over both shoulders, and paper on it
      s.bone("yoke", "chest", v(0, 62, 0));
      double[] last = null;
      for (int i = 0; i <= 12; i++) {
         double q = Math.PI * i / 12, x = Math.cos(q) * 22, y = 57 + Math.sin(q) * 9;
         double[] p = v(x, y, 1 + 2 * Math.sin(q));
         if (last != null) {
            s.limb(last, p, 6.2, i % 2 == 0 ? ROPE : HIDED);
         }
         if (i % 2 == 0 && i > 0 && i < 12 && i != 6) {
            paper(s, x, y - 2, 6.6 + 2 * Math.sin(q), 12, 3.6, i % 4 == 0 ? PAPERR : PAPER);
         }
         last = p;
      }
      // four bronze plates on a hoop behind him: they ring when he is answered
      s.bone("hoop", "chest", v(0, 60, -12));
      s.ring(v(0, 62, -14), v(0, 0, 1), 25, 1.3, 1.6, 26, WOODD, 0);
      s.limb(v(0, 40, -13), v(0, 88, -14), 2, WOODD);
      for (int i = 0; i < 4; i++) {
         double q = Math.PI * (.14 + .24 * i), x = Math.cos(q) * 25, y = 62 + Math.sin(q) * 25;
         s.bone("pip" + i, "hoop", v(x, y, -14));
         s.disc(v(x, y, -13), v(0, 0, 1), 5, .9, 6, DULL);
         s.ring(v(x, y, -12.8), v(0, 0, 1), 5, .7, 1.4, 14, IRON, 0);
         s.disc(v(x, y, -12.2), v(0, 0, 1), 1.7, 1.2, 4, DULL);
         s.bone("lit" + i, "pip" + i, v(x, y, -13));
         s.ring(v(x, y, -12.2), v(0, 0, 1), 5.4, 1.4, 1.8, 16, GOLD, 0);
         s.disc(v(x, y, -12.3), v(0, 0, 1), 4.4, 1.2, 6, EYE);
      }
      head(s);
      for (int d = -1; d <= 1; d += 2) {
         arm(s, d);
      }
   }

   private static void head(SculptProps s) {
      s.bone("head", "chest", v(0, 62, 5));
      s.limb(v(0, 60, 3), v(0, 66, 7), 9, FLESHD);
      s.box(-6.6, 63, 2, 6.6, 77, 14, FLESH);
      s.box(-5.4, 61.6, 6, 5.4, 65, 15.2, FLESH);
      // the cloth, round and round over both ears
      for (int i = 0; i < 5; i++) {
         s.ring(v(0, 68.6 + i * 1.9, 8), v(.12 * (i % 2 * 2 - 1), 1, .06), 8.3 - .15 * i, 1.4, 1.8, 14, i % 2 == 0 ? LINEN : HIDE, 0);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.disc(v(d * 8.4, 70.6, 7), v(1, 0, 0), 3.8, 2.4, 6, LINEN);
         s.bar(v(d * 8, 68.4, 3), v(d * 11, 55, -4), v(0, 0, 1), 3, .7, LINEN);
         s.box(d * 3.1 - 1.7, 67.4, 13.8, d * 3.1 + 1.7, 68.5, 15.8, EYE);
         s.bar(v(d * 1, 69.4, 15.6), v(d * 6, 70.8, 14.8), v(0, 0, 1), 2, 1.6, HAIR);
         // a moustache that hangs like two brushes
         s.limb(v(d * .8, 64.8, 15.6), v(d * 5.4, 63.4, 16), 2, HAIR);
         s.limb(v(d * 5.4, 63.4, 16), v(d * 7.6, 54.4, 16.6), 1.5, HAIR);
      }
      s.box(-1.5, 64.8, 14.4, 1.5, 68.4, 17, FLESH);
      s.box(-3.6, 62.6, 14.8, 3.6, 63.6, 15.6, VOID);
      s.bone("beard", "head", v(0, 62, 14));
      for (int i = 0; i < 5; i++) {
         s.limb(v((i - 2) * 1.9, 62.6, 14.4), v((i - 2) * 1.2, 52 + Math.abs(i - 2) * 2.4, 17), 2, HAIR);
      }
      s.box(-1.9, 54.4, 15.4, 1.9, 56, 18, LACQ);
      // hair, tied up, and as long as his back
      s.bone("knot", "head", v(0, 77, 5));
      s.limb(v(0, 76, 6), v(0, 81, 3), 6.4, HAIR);
      s.ring(v(0, 80, 3.6), v(0, 1, -.5), 3.7, 1.3, 1.8, 10, LACQ, 0);
      s.bone("mane", "knot", v(0, 82, 2));
      for (int i = 0; i < 9; i++) {
         double k = (i - 4) / 4.0, h = hash(i, 6, 64);
         s.limb(v(k * 1.6, 81, 2.6), v(k * 6, 85 - 3 * Math.abs(k) + h, -8), 2.4, HAIR);
         s.limb(v(k * 6, 85 - 3 * Math.abs(k) + h, -8), v(k * 9, 70 - 6 * h, -20 - 3 * h), 1.8, HAIR);
      }
   }

   private static void arm(SculptProps s, int d) {
      String q = side(d);
      s.bone("arm" + q, "chest", v(d * 21, 57, 1));
      s.limb(v(d * 19, 57, 1), v(d * 26, 55.6, 1), 13, FLESH);
      s.limb(v(d * 24, 57, 1), v(d * 30, 39, 2), 10.4, FLESH);
      s.limb(v(d * 26.4, 53, 3.4), v(d * 30.4, 42, 4), 7, FLESHD);
      s.ring(v(d * 28.4, 44, 1.8), v(d * .3, -1, 0), 6.6, 1.4, 2.4, 12, LACQ, 0);
      s.ring(v(d * 28.8, 42.4, 1.8), v(d * .3, -1, 0), 6.5, 1, 1, 12, BRASS, 0);
      s.bone("fore" + q, "arm" + q, v(d * 30, 38.6, 2));
      s.limb(v(d * 30, 40.6, 1.6), v(d * 29.6, 24, 8), 9.4, FLESH);
      for (int i = 0; i < 6; i++) {
         s.ring(mix(v(d * 29.9, 35, 3.8), v(d * 29.6, 25, 7.6), i / 5.0), v(0, -1, .4), 5.6 - .1 * i, 1.4, 1.9, 11, i % 2 == 0 ? LINEN : ROPE, 0);
      }
      s.box(d * 29.6 - 4.6, 16.4, 5, d * 29.6 + 4.6, 24.6, 13.4, FLESH);
      s.bone("stick" + q, "fore" + q, v(d * 29.6, 20, 10));
      // the hand is shut round the handle; the head is bound rope, as large as a barrel
      s.limb(v(d * 29.6, 20.6, -6), v(d * 29.6, 19.4, 37), 3.6, WOOD);
      s.ring(v(d * 29.6, 20.6, -5), v(0, 0, 1), 2.8, 1.4, 2.4, 8, BRASS, 0);
      for (int i = 0; i < 4; i++) {
         s.box(d * 29.6 - 5.2, 16.6, 5.4 + i * 2.1, d * 29.6 + 5.2, 23.4, 7.1 + i * 2.1, FLESHD);
      }
      mallet(s, v(d * 29.6, 29.6, 37), v(d * 29.6, 9, 37), 7.4);
      for (int i = 0; i < 3; i++) {
         s.bar(v(d * 29.6 + (i - 1) * 1.6, 19, 29), v(d * 29.6 + (i - 1) * 3, 8 + 2 * i % 3, 27), v(1, 0, 0), 2, .4, i % 2 == 0 ? PAPERR : PAPER);
      }
   }
}
