package com.sololeveling;

import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/** Those who play on the Long Odds, and the one who deals: carved in sixteenths of a block, facing south (docs/gates/b7-long-odds.md, 7 and 8). */
final class GateB7Bodies {
   static final Mat BLACK = mat(Sculpt.CLOTH, 0, .1, 0x1d1b22, 0x17151b, 0x25222b), SATIN = mat(Sculpt.METAL, 0, .8, 0x26232c, 0x1f1c24, 0x2e2a35), SHIRT = mat(Sculpt.CLOTH, .02, .1, 0xe6dfd0, 0xd8d1c0, 0xf0eadd),
      FELT = mat(Sculpt.CLOTH, 0, .05, 0x1f7350, 0x1a6546, 0x26825b), FELTD = mat(Sculpt.CLOTH, 0, .05, 0x15503a, 0x124632, 0x195b43), WINE = mat(Sculpt.CLOTH, 0, .05, 0x7a1f34, 0x6b1a2d, 0x8a263d), GILT = mat(Sculpt.METAL, .05, 1, 0xd8a63c, 0xc49430, 0xeabb54),
      WOOD = mat(Sculpt.PLANK, 0, .3, 0x4a2620, 0x3f1f1a, 0x562d26), RED = mat(Sculpt.METAL, .05, .8, 0xb82a34, 0xa8242d, 0xc6343e), INK = mat(Sculpt.METAL, 0, .8, 0x1a181f, 0x141218, 0x221f28), IVORY = mat(Sculpt.METAL, .1, 1, 0xf4eedd, 0xe9e2ce, 0xfcf8ec),
      CARD = mat(Sculpt.CLOTH, .06, .3, 0xf2ead8, 0xe8dfcb), NIGHT = mat(Sculpt.CLOTH, 0, .3, 0x12141c, 0x0f1118), STEEL = mat(Sculpt.METAL, 0, 1, 0x9aa0aa, 0x8b919b, 0xacb2bc), IRON = mat(Sculpt.METAL, 0, .6, 0x3a3c44, 0x32343b, 0x44474f),
      LAMP = mat(Sculpt.GLOW, 5, 0, 0xffd894), WHITE = mat(Sculpt.GLOW, 1.6, 0, 0xf6f2ea), BLUE = mat(Sculpt.GLOW, 1.9, 0, 0x58b4ff), FIRE = mat(Sculpt.GLOW, 2.4, 0, 0xffb02e), HOT = mat(Sculpt.GLOW, 2.2, 0, 0xff4a38), VIOLET = mat(Sculpt.GLOW, 2.4, 0, 0xc890ff),
      GREY = mat(Sculpt.CLOTH, 0, .06, 0x4a4a58, 0x41414e, 0x545463), PLUM = mat(Sculpt.CLOTH, 0, .06, 0x4c2c4e, 0x422644, 0x573459);
   private static final Mat[] CHIP = {RED, FELT, INK, mat(Sculpt.METAL, 0, .8, 0x2c5a9c, 0x264e8a, 0x3468ae), GILT};

   /** The four cards, as they are numbered everywhere. */
   static final String[] SIGNS = {"boot", "wheel", "eye", "coin"};

   private GateB7Bodies() {
   }

   private static String side(int s) {
      return s < 0 ? "L" : "R";
   }

   // ---------------------------------------------------------------- signs

   /** One of the four signs, about a middle, in the plane that looks south; {@code k} is its size: 10 is ten units to each side. */
   static void sign(SculptProps s, int which, double x, double y, double z, double k) {
      double t = k * .16, d = k * .1;
      switch (which) {
         case 0 -> {
            // a boot, and three strokes behind it: it goes
            s.box(x - k * .1, y - k * .3, z, x + k * .42, y + k * .95, z + d, WHITE);
            s.box(x - k * .1, y - k * .78, z, x + k * .95, y - k * .22, z + d, WHITE);
            s.box(x - k * .16, y + k * .72, z, x + k * .5, y + k * .95, z + d * 1.6, FIRE);
            s.box(x - k * .16, y - k * .95, z, x + k * .3, y - k * .72, z + d, WHITE);
            s.box(x + k * .46, y - k * .95, z, x + k * .98, y - k * .8, z + d, WHITE);
            for (int i = 0; i < 3; i++) {
               s.box(x - k * (.95 - i * .1), y - k * .55 + i * k * .5, z, x - k * .3, y - k * .39 + i * k * .5, z + d, WHITE);
            }
         }
         case 1 -> {
            for (int i = 0; i < 12; i++) {
               double a = Math.PI * 2 * (i + .5) / 12, c = Math.cos(a), q = Math.sin(a);
               s.bar(v(x + c * k * .34, y + q * k * .34, z + d / 2), v(x + c * k * .86, y + q * k * .86, z + d / 2), v(-q, c, 0), k * .36, d, i % 2 == 0 ? HOT : NIGHT);
            }
            s.ring(v(x, y, z + d), v(0, 0, 1), k * .92, k * .1, d * 1.4, 24, WHITE, 0);
            s.disc(v(x, y, z + d), v(0, 0, 1), k * .26, d * 1.4, 6, WHITE);
         }
         case 2 -> {
            for (int i = 0; i < 9; i++) {
               double a = (i - 4) / 4.5, h = k * .62 * (1 - a * a), w = k / 4.5;
               s.box(x + a * k - w / 2, y + h, z, x + a * k + w / 2, y + h + t, z + d, BLUE);
               s.box(x + a * k - w / 2, y - h - t, z, x + a * k + w / 2, y - h, z + d, BLUE);
            }
            s.disc(v(x, y, z + d / 2), v(0, 0, 1), k * .42, d, 8, BLUE);
            s.disc(v(x, y, z + d), v(0, 0, 1), k * .2, d, 6, WHITE);
            for (int i = -1; i <= 1; i++) {
               s.limb(v(x + i * k * .5, y + k * (.95 - Math.abs(i) * .14), z + d / 2), v(x + i * k * .66, y + k * (1.18 - Math.abs(i) * .18), z + d / 2), t * .8, BLUE);
            }
         }
         default -> {
            s.disc(v(x, y - k * .28, z + d / 2), v(0, 0, 1), k * .64, d, 10, FIRE);
            s.ring(v(x, y - k * .28, z + d), v(0, 0, 1), k * .5, k * .08, d, 18, NIGHT, 0);
            s.box(x - k * .07, y - k * .58, z + d, x + k * .07, y + k * .02, z + d * 2, NIGHT);
            for (int i = 0; i < 5; i++) {
               double a = (i - 2) * .3, l = k * (.62 - Math.abs(i - 2) * .16);
               s.shard(v(x + a * k, y + k * .3, z + d / 2), v(x + a * k * .5 + (i % 2 - .5) * k * .1, y + k * .3 + l, z + d / 2), k * .26, i % 2 == 0 ? HOT : FIRE);
            }
         }
      }
   }

   /** A playing card between two points, its face towards n, a suit on it. */
   static void card(SculptProps s, double[] a, double[] b, double[] n, double wide, double thick, Mat suit) {
      double[] side = Sculpt.norm(Sculpt.cross(Sculpt.sub(b, a), n));
      s.bar(a, b, side, wide, thick, CARD);
      double o = thick * .62;
      double[] f = v(n[0] * o, n[1] * o, n[2] * o), p = mix(a, b, .36), q = mix(a, b, .68), u = mix(a, b, .1), w = mix(a, b, .9);
      s.bar(v(p[0] + f[0], p[1] + f[1], p[2] + f[2]), v(q[0] + f[0], q[1] + f[1], q[2] + f[2]), side, wide * .4, thick * .5, suit);
      for (double[] c : new double[][] {u, w}) {
         double e = c == u ? -1 : 1;
         double[] m = v(c[0] + f[0] + side[0] * wide * .34 * e, c[1] + f[1] + side[1] * wide * .34 * e, c[2] + f[2] + side[2] * wide * .34 * e);
         s.bar(m, v(m[0] + (b[0] - a[0]) * .07, m[1] + (b[1] - a[1]) * .07, m[2] + (b[2] - a[2]) * .07), side, wide * .12, thick * .5, suit);
      }
      s.bar(v(a[0] - f[0], a[1] - f[1], a[2] - f[2]), v(b[0] - f[0], b[1] - f[1], b[2] - f[2]), side, wide * .84, thick * .5, WINE);
   }

   /** A chip lying flat, its rim in two colours. */
   static void chip(SculptProps s, double x, double y, double z, double r, double high, int colour) {
      Mat m = CHIP[Math.floorMod(colour, CHIP.length)];
      s.disc(v(x, y + high / 2, z), v(0, 1, 0), r, high * .92, 7, m);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * i / 3 + colour;
         s.bar(v(x + Math.cos(a) * r * .9, y + high * .04, z + Math.sin(a) * r * .9), v(x + Math.cos(a) * r * .9, y + high * .96, z + Math.sin(a) * r * .9), v(-Math.sin(a), 0, Math.cos(a)), r * .3, r * .26, CARD);
      }
   }

   // ---------------------------------------------------------------- the punter

   /** Evening clothes with nobody in them, and a die. Bones: legL/R, shinL/R, body, tailL/R, head (the die), hat, armL/R, foreL/R, cane. */
   static void punter(SculptProps s, boolean lady) {
      Mat coat = lady ? PLUM : BLACK, under = lady ? WINE : SHIRT;
      for (int k = -1; k <= 1; k += 2) {
         s.bone("leg" + side(k), "root", v(k * 2.2, 15, 0));
         s.limb(v(k * 2.2, 15.6, 0), v(k * 2.4, 8, .3), lady ? 3 : 3.6, lady ? PLUM : GREY);
         s.bone("shin" + side(k), "leg" + side(k), v(k * 2.4, 8, .3));
         s.limb(v(k * 2.4, 8.6, .3), v(k * 2.5, 1.6, 0), lady ? 2.4 : 3, lady ? SHIRT : GREY);
         s.box(k * 2.5 - 1.7, 0, -1.8, k * 2.5 + 1.7, 1.8, 3.8, SATIN);
         s.box(k * 2.5 - 1.8, 1.6, -1.8, k * 2.5 + 1.8, 3.2, 1.6, lady ? SATIN : SHIRT);
      }
      s.bone("body", "root", v(0, 15, 0));
      s.bar(v(0, 14.4, 0), v(0, 17.6, 0), v(1, 0, 0), 7.4, 5, WINE);
      s.bar(v(0, 17, 0), v(0, 25.4, .3), v(1, 0, 0), 9, 5.4, coat);
      s.bar(v(0, 17.4, 2.7), v(0, 25.4, 3), v(1, 0, 0), 3.6, .7, under);
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(k * 1.5, 17.6, 2.9), v(k * 3.2, 25.6, 3), v(1, 0, 0), 2, .8, SATIN);
         s.limb(v(k * 3.4, 25, 0), v(k * 5.6, 23.8, 0), 3.8, coat);
         s.box(k * 1.3 - .9, 24.2, 3, k * 1.3 + .9, 25.8, 3.9, lady ? GILT : WINE);
      }
      s.box(-.5, 24.6, 3.1, .5, 25.4, 4.2, lady ? GILT : WINE);
      for (int i = 0; i < 3; i++) {
         s.box(-.4, 18.6 + i * 1.8, 3.1, .4, 19.3 + i * 1.8, 3.6, GILT);
      }
      // the collar stands open round nothing
      s.ring(v(0, 26.4, .2), v(0, 1, 0), 2.7, .6, 2, 8, SHIRT, 0);
      s.disc(v(0, 25.9, .2), v(0, 1, 0), 2.2, .5, 5, INK);
      for (int k = -1; k <= 1; k += 2) {
         s.bone("tail" + side(k), "body", v(k * 2.4, 16.4, -2.4));
         if (lady) {
            for (int i = 0; i < 4; i++) {
               double a = k * (.3 + i * .72);
               s.bar(v(Math.sin(a) * 3.2, 16, -Math.cos(a) * 2.4), v(Math.sin(a) * (6.6 + i % 2), 4.4 + i % 2, -Math.cos(a) * 5.8), v(Math.cos(a), 0, Math.sin(a)), 5, .8, i % 2 == 0 ? PLUM : WINE);
            }
         } else {
            s.bar(v(k * 2.4, 17, -2.7), v(k * 3, 6, -4.4), v(1, 0, 0), 4.2, .8, coat);
            s.bar(v(k * 2.4, 16.4, -2.3), v(k * 3, 6.6, -3.9), v(1, 0, 0), 3.4, .4, WINE);
         }
      }
      s.bone("head", "body", v(0, 32.4, .4));
      die(s, 0, 32.4, .4, 4.4);
      if (lady) {
         // a small hat over the die: it keeps its place while the die rolls under it
         s.bone("hat", "body", v(0, 32.4, .4));
         s.disc(v(1, 37.6, .2), v(.24, 1, 0), 4.6, .7, 8, WINE);
         s.disc(v(1.2, 38.7, .2), v(.24, 1, 0), 2.8, 2, 7, PLUM);
         s.ring(v(1.1, 38.2, .2), v(.24, 1, 0), 2.9, .5, .7, 10, GILT, 0);
         double[] last = v(3.4, 38.2, -.6);
         for (int i = 1; i <= 5; i++) {
            // a plume that hangs over behind
            double[] to = v(3.4 + i * .55, 38.2 + 4.6 * Math.sin(i * .52), -.6 - i * 1.5);
            s.bar(last, to, v(1, 0, 0), 1 + 1.1 * Math.sin(i * .6), .5, i % 2 == 0 ? RED : WINE);
            last = to;
         }
      }
      for (int k = -1; k <= 1; k += 2) {
         s.bone("arm" + side(k), "body", v(k * 5.6, 24, 0));
         s.limb(v(k * 5.6, 24.4, 0), v(k * 6.6, 18.6, 0), 3.1, coat);
         s.bone("fore" + side(k), "arm" + side(k), v(k * 6.6, 18.6, 0));
         s.limb(v(k * 6.6, 19, 0), v(k * 6.8, 13.6, .8), 2.7, coat);
         s.limb(v(k * 6.8, 14, .7), v(k * 6.8, 12.8, .9), 3, SHIRT);
         s.box(k * 6.8 - 1.2, 10.4, -.2, k * 6.8 + 1.2, 13, 2.2, IVORY);
         for (int f = 0; f < 3; f++) {
            s.limb(v(k * 6.8 - .9 + f * .9, 10.8, 1.4), v(k * 6.8 - .9 + f * .9, 8.9, 1.9), .7, IVORY);
         }
      }
      s.bone("cane", "foreR", v(6.8, 11, 1.4));
      s.limb(v(6.8, 12.4, 1.4), v(6.8, -.2, 1.4), 1, INK);
      s.box(6, 12, .6, 7.6, 14, 2.2, GILT);
      s.box(6.3, -.4, .9, 7.3, 1, 1.9, GILT);
   }

   /** A die about its middle: 1 looks south, 6 north, 2 up, 5 down, 3 east, 4 west. */
   static void die(SculptProps s, double x, double y, double z, double h) {
      s.box(x - h, y - h * .92, z - h * .92, x + h, y + h * .92, z + h * .92, IVORY);
      s.box(x - h * .92, y - h, z - h * .92, x + h * .92, y + h, z + h * .92, IVORY);
      s.box(x - h * .92, y - h * .92, z - h, x + h * .92, y + h * .92, z + h, IVORY);
      double q = h * .5, r = h * .19, o = h + .14, i = h - .2;
      double[][][] pips = {{{0, 0}}, {{-1, -1}, {1, 1}}, {{-1, -1}, {0, 0}, {1, 1}}, {{-1, -1}, {1, 1}, {-1, 1}, {1, -1}}, {{-1, -1}, {1, 1}, {-1, 1}, {1, -1}, {0, 0}}, {{-1, -1}, {1, 1}, {-1, 1}, {1, -1}, {-1, 0}, {1, 0}}};
      for (int n = 0; n < 6; n++) {
         for (double[] p : pips[n]) {
            double a = p[0] * q, b = p[1] * q, big = n == 0 ? r * 1.7 : r;
            Mat m = n == 0 ? RED : INK;
            switch (n) {
               case 0 -> s.box(x + a - big, y + b - big, z + i, x + a + big, y + b + big, z + o, m);
               case 5 -> s.box(x + a - big, y + b - big, z - o, x + a + big, y + b + big, z - i, m);
               case 1 -> s.box(x + a - big, y + i, z + b - big, x + a + big, y + o, z + b + big, m);
               case 4 -> s.box(x + a - big, y - o, z + b - big, x + a + big, y - i, z + b + big, m);
               case 2 -> s.box(x + i, y + a - big, z + b - big, x + o, y + a + big, z + b + big, m);
               default -> s.box(x - o, y + a - big, z + b - big, x - i, y + a + big, z + b + big, m);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the stake

   static final int CHIPS = 10;

   /** A pile of chips that got up. Bones: legL/R, pile, c0 to c9, eyes, armL/R. */
   static void stake(SculptProps s) {
      for (int k = -1; k <= 1; k += 2) {
         s.bone("leg" + side(k), "root", v(k * 3, 5, 0));
         s.limb(v(k * 3, 5.4, 0), v(k * 3.4, 1, .3), 1.8, INK);
         s.box(k * 3.4 - 1.8, 0, -1.8, k * 3.4 + 1.8, 1.8, 3.8, SATIN);
         s.box(k * 3.4 - 1.9, 1.5, -1.6, k * 3.4 + 1.9, 2.8, 1.8, SHIRT);
      }
      s.bone("pile", "root", v(0, 5, 0));
      for (int i = 0; i < CHIPS; i++) {
         s.bone("c" + i, "pile", v(0, 5 + i * 2.2, 0));
         chip(s, (Sculpt.hash(i, 1, 7) - .5) * 1.4, 5 + i * 2.2, (Sculpt.hash(i, 2, 7) - .5) * 1.4, 6.6, 2.2, i * 2 + i / 3);
      }
      s.bone("eyes", "pile", v(0, 13.6, 6));
      s.box(-5, 11.6, 5.4, 5, 16.2, 6.6, INK);
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * 2.2 - 1, 13, 6.4, k * 2.2 + 1, 15.4, 7.1, LAMP);
      }
      for (int k = -1; k <= 1; k += 2) {
         s.bone("arm" + side(k), "pile", v(k * 7, 15, 0));
         s.limb(v(k * 6.4, 15, 0), v(k * 9.6, 10, 2), 1.6, INK);
         s.limb(v(k * 9.6, 10.4, 2), v(k * 9, 6.4, 5), 1.5, INK);
         s.box(k * 9 - 1.6, 4, 4, k * 9 + 1.6, 7, 7, IVORY);
      }
   }

   // ---------------------------------------------------------------- the sleight

   /** A pair of gloves and a pack of cards between them. Bones: gloveL/R, fingers fL0.., deck, k0 to k6. */
   static void sleight(SculptProps s) {
      for (int k = -1; k <= 1; k += 2) {
         String g = "glove" + side(k);
         s.bone(g, "root", v(k * 7, 7, 0));
         s.box(k * 7 - 2.4, 4.6, -1.3, k * 7 + 2.4, 9.8, 1.3, IVORY);
         s.box(k * 7 - 2.7, 2.8, -1.6, k * 7 + 2.7, 5, 1.6, SHIRT);
         s.ring(v(k * 7, 2.8, 0), v(0, 1, 0), 2.7, .6, 1, 8, GILT, 0);
         for (int i = -1; i <= 1; i++) {
            s.limb(v(k * 7 + i * 1.3, 6, 1.4), v(k * 7 + i * 1.3, 9, 1.4), .4, STEEL);
         }
         s.bar(v(k * 7, 2.6, 0), v(k * 7, 0, 0), v(1, 0, 0), 4.4, 2.4, BLACK);
         for (int f = 0; f < 4; f++) {
            s.bone("f" + side(k) + f, g, v(k * 7 - 1.8 + f * 1.2, 9.6, 0));
            s.limb(v(k * 7 - 1.8 + f * 1.2, 9.2, 0), v(k * 7 - 2 + f * 1.35, 13.4 - Math.abs(f - 1.5) * .8, .6), 1.15, IVORY);
         }
         s.bone("t" + side(k), g, v(k * 4.8, 6.6, 0));
         s.limb(v(k * 5, 6.4, 0), v(k * 2.6, 9.4, 1), 1.3, IVORY);
      }
      s.bone("deck", "root", v(0, 9, 1));
      for (int i = 0; i < 7; i++) {
         s.bone("k" + i, "deck", v(0, 5, 1));
         card(s, v(0, 6, 1 + i * .3), v(0, 13.4, 1 + i * .3), v(0, 0, 1), 5, .28, i % 3 == 0 ? VIOLET : i % 2 == 0 ? RED : INK);
      }
   }

   // ---------------------------------------------------------------- the Pit Boss

   /** A doorman with a machine for a chest. Bones: legL/R, body, head, armL/R, foreL/R, reel0 to 2, lampbar, flap, mouth. */
   static void pitboss(SculptProps s) {
      for (int k = -1; k <= 1; k += 2) {
         s.bone("leg" + side(k), "root", v(k * 5, 17, 0));
         s.limb(v(k * 5, 18, 0), v(k * 5.8, 9, .6), 7.4, BLACK);
         s.limb(v(k * 5.8, 10, .6), v(k * 6, 2.4, 0), 6, BLACK);
         s.bar(v(k * 9.2, 17, 0), v(k * 9.2, 3, 0), v(0, 0, 1), 1.2, .5, WINE);
         s.box(k * 6 - 3.8, 0, -4, k * 6 + 3.8, 3.4, 6.6, SATIN);
      }
      s.bone("body", "root", v(0, 17, 0));
      s.box(-9, 15.6, -6, 9, 20, 6, WINE);
      s.box(-10.4, 19, -7, 10.4, 40, 5.6, BLACK);
      s.box(-13, 33, -6, 13, 42.6, 5, BLACK);
      s.bar(v(0, 20, -7.4), v(0, 41, -6.8), v(1, 0, 0), 14, 1.6, SATIN);
      for (int k = -1; k <= 1; k += 2) {
         // the waistcoat, burst open
         s.bar(v(k * 9.4, 20, 6.4), v(k * 10.6, 40, 6), v(1, 0, 0), 3.4, 2, FELT);
         for (int i = 0; i < 4; i++) {
            s.box(k * 8.6 - .7, 22 + i * 4.6, 7, k * 8.6 + .7, 23.4 + i * 4.6, 8, GILT);
         }
         s.bar(v(k * 12, 42.4, 0), v(k * 16, 40, 0), v(0, 0, 1), 11, 4, BLACK);
         s.box(k * 15 - 3, 41.6, -4, k * 15 + 3, 43, 4, GILT);
      }
      // the machine: a brass case, three windows, a mouth for coins
      s.box(-8.4, 20.4, 4, 8.4, 39.4, 7.6, GILT);
      s.box(-7.4, 28, 7, 7.4, 36.4, 8, INK);
      for (int i = -1; i <= 1; i += 2) {
         s.box(i * 2.5 - .5, 28, 7.6, i * 2.5 + .5, 36.4, 9, GILT);
         s.box(i * 7.4 - .6, 28, 7.6, i * 7.4 + .6, 36.4, 9, GILT);
      }
      s.box(-8, 36, 7.4, 8, 37.4, 9.2, GILT);
      s.box(-8, 27, 7.4, 8, 28.4, 9.2, GILT);
      s.box(-6, 21.6, 7.4, 6, 25.6, 8.2, INK);
      for (int i = 0; i < 5; i++) {
         s.disc(v(-3.6 + i * 1.8, 22.6 + i % 2, 8.4), v(0, .2, 1), 1.2, .5, 5, GILT);
      }
      s.box(-6.6, 20.4, 7.4, 6.6, 21.8, 10, GILT);
      for (int r = 0; r < 3; r++) {
         double x = (r - 1) * 4.9;
         s.bone("reel" + r, "body", v(x, 32.2, 4.6));
         for (int f = 0; f < 6; f++) {
            double a = Math.PI * f / 3, c = Math.cos(a), q = Math.sin(a);
            double[] m = v(x, 32.2 + q * 4, 4.6 + c * 4);
            double[] u = v(0, c, -q);
            s.bar(v(m[0], m[1] - u[1] * 2.3, m[2] - u[2] * 2.3), v(m[0], m[1] + u[1] * 2.3, m[2] + u[2] * 2.3), v(1, 0, 0), 4.2, .8, CARD);
            symbol(s, f % 3, x, 32.2, 4.6, 4.5, c, q);
         }
      }
      s.bone("lampbar", "body", v(0, 38.4, 8));
      for (int i = 0; i < 5; i++) {
         s.box(-6.4 + i * 3.2 - .8, 37.6, 7.6, -6.4 + i * 3.2 + .8, 39.2, 9.2, i % 2 == 0 ? HOT : LAMP);
      }
      s.bone("head", "body", v(0, 42.6, 0));
      s.box(-4.6, 41.6, -4, 4.6, 44.4, 4, SHIRT);
      s.box(-4.4, 43.6, -4, 4.4, 50.4, 4.4, IRON);
      s.box(-3.6, 46.6, 4, 3.6, 48.2, 5, INK);
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * 2 - .9, 46.9, 4.5, k * 2 + .9, 47.9, 5.3, LAMP);
         s.bar(v(0, 45.4, 4.8), v(k * 3.6, 44.6, 4.6), v(0, 1, 0), 1.2, 1, INK);
      }
      s.disc(v(0, 50.6, 0), v(0, 1, 0), 7, 1, 8, BLACK);
      s.disc(v(0, 53, 0), v(0, 1, 0), 4.8, 4.6, 7, BLACK);
      s.ring(v(0, 51.6, 0), v(0, 1, 0), 4.9, .5, 1.4, 12, WINE, 0);
      for (int k = -1; k <= 1; k += 2) {
         s.bone("arm" + side(k), "body", v(k * 15, 38, 0));
         if (k > 0) {
            s.limb(v(15, 39, 0), v(18, 28, 1), 7, BLACK);
         } else {
            // this one is the machine's lever
            s.disc(v(-15, 38, 0), v(1, 0, 0), 4.6, 5, 7, GILT);
            s.limb(v(-15, 38, 0), v(-18, 28, 1), 3, STEEL);
         }
         s.bone("fore" + side(k), "arm" + side(k), v(k * 18, 28, 1));
         s.limb(v(k * 18, 29, 1), v(k * 18.6, 18, 4), k > 0 ? 6.4 : 2.8, k > 0 ? BLACK : STEEL);
         if (k > 0) {
            s.limb(v(18.4, 20, 3.4), v(18.6, 17.6, 4.2), 7, SHIRT);
         }
         s.box(k * 18.6 - 4, 10, .4, k * 18.6 + 4, 18, 8, k > 0 ? IVORY : HOT);
         for (int i = 0; i < 4; i++) {
            s.box(k * 18.6 - 3.8 + i * 2, 9.4, 5, k * 18.6 - 2.2 + i * 2, 13.4, 9, k > 0 ? IVORY : HOT);
         }
      }
   }

   /** What is painted on a reel: 0 a hammer, 1 a coin, 2 an arrow; at angle (c, q) round the axle. */
   private static void symbol(SculptProps s, int which, double x, double y, double z, double r, double c, double q) {
      java.util.function.BiFunction<Double, Double, double[]> at = (a, b) -> v(x + a, y + q * r + c * b, z + c * r - q * b);
      switch (which) {
         case 0 -> {
            s.bar(at.apply(0.0, -1.7), at.apply(0.0, .8), v(1, 0, 0), .7, .5, WOOD);
            s.bar(at.apply(-1.5, 1.1), at.apply(1.5, 1.1), v(0, c, -q), 1.5, .6, RED);
         }
         case 1 -> s.disc(at.apply(0.0, 0.0), v(0, q, c), 1.5, .6, 6, GILT);
         default -> {
            s.bar(at.apply(-1.6, 0.0), at.apply(.8, 0.0), v(0, c, -q), .7, .5, BLUE);
            s.bar(at.apply(.2, 1.3), at.apply(1.7, 0.0), v(0, c, -q), .7, .5, BLUE);
            s.bar(at.apply(.2, -1.3), at.apply(1.7, 0.0), v(0, c, -q), .7, .5, BLUE);
         }
      }
   }

   // ---------------------------------------------------------------- the Croupier

   /** How high over his feet the card hangs that says the rule. */
   static final double OVER = 118;

   /**
    * The Croupier. Bones: legL/R, shinL/R, body, tailL/R, ruff with r0 to r8, head, face (the wheel), ball, armL/R, foreL/R, handL/R, rake, deal with d0 to d6,
    * cardA and cardB over his head with a sign each (Aboot to Bcoin), coin.
    */
   static void croupier(SculptProps s) {
      for (int k = -1; k <= 1; k += 2) {
         s.bone("leg" + side(k), "root", v(k * 4.6, 46, 0));
         s.limb(v(k * 4.6, 47, 0), v(k * 5.4, 25, 1), 6, BLACK);
         s.bar(v(k * 7.8, 46, 0), v(k * 8.4, 26, 1), v(0, 0, 1), 1.1, .5, GILT);
         s.bone("shin" + side(k), "leg" + side(k), v(k * 5.4, 25.4, 1));
         s.limb(v(k * 5.4, 26.4, 1), v(k * 6, 5, -.4), 4.8, BLACK);
         s.bar(v(k * 7.9, 25, 1), v(k * 8.4, 8, 0), v(0, 0, 1), 1, .5, GILT);
         s.box(k * 6 - 2.8, 0, -4, k * 6 + 2.8, 3.8, 9.4, SATIN);
         s.box(k * 6 - 2.2, 1, 9, k * 6 + 2.2, 3, 11.4, SATIN);
         s.box(k * 6 - 3.1, 3.4, -3.8, k * 6 + 3.1, 8.4, 4, SHIRT);
         for (int i = 0; i < 3; i++) {
            s.box(k * 9 - .3, 4.2 + i * 1.4, i - 1, k * 9 + .3, 5 + i * 1.4, i - .2, INK);
         }
      }
      s.bone("body", "root", v(0, 46, 0));
      s.bar(v(0, 44, 0), v(0, 52, 0), v(1, 0, 0), 12.6, 9, WINE);
      s.bar(v(0, 50, 0), v(0, 62, .3), v(1, 0, 0), 14.4, 9.6, FELT);
      s.bar(v(0, 60, .2), v(0, 71, .6), v(1, 0, 0), 17.4, 10.4, FELT);
      s.bar(v(0, 50, -5), v(0, 71, -4.8), v(1, 0, 0), 13, .8, SATIN);
      s.bar(v(0, 52, 5.2), v(0, 71, 6), v(1, 0, 0), 5.6, .8, SHIRT);
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(k * 3, 52, 5.6), v(k * 6, 71, 5.8), v(1, 0, 0), 3.4, 1, FELTD);
         s.bar(v(k * 6, 71, 0), v(k * 12, 68.6, 0), v(0, 0, 1), 9, 4, FELT);
         s.box(k * 5 - 2, 55, 5.6, k * 5 + 2, 56, 6.4, FELTD);
      }
      for (int i = 0; i < 4; i++) {
         s.disc(v(0, 54 + i * 4, 6.6), v(0, 0, 1), .9, .6, 4, GILT);
      }
      s.tube(v(-5.4, 56, 6.2), v(5, 55.4, 6.4), 2.2, .5, GILT);
      s.disc(v(-5.6, 55.4, 6.4), v(0, 0, 1), 1.3, .6, 6, GILT);
      s.limb(v(0, 70, 0), v(0, 79, 1), 4.6, SHIRT);
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(k * .6, 73, 5), v(k * 5, 73 + 1, 4.6), v(0, 1, 0), 3.4, 1.4, WINE);
      }
      s.box(-1, 72, 4.8, 1, 74.4, 6.4, WINE);
      for (int k = -1; k <= 1; k += 2) {
         s.bone("tail" + side(k), "body", v(k * 4, 50, -4.6));
         s.bar(v(k * 4.2, 51, -5), v(k * 6.4, 30, -8), v(1, 0, 0), 8.4, 1.2, BLACK);
         s.bar(v(k * 6.4, 31, -7.8), v(k * 8.4, 11, -12), v(1, 0, 0), 7, 1.1, BLACK);
         s.bar(v(k * 4.2, 50, -4), v(k * 6.4, 30, -7), v(1, 0, 0), 7, .5, WINE);
         s.bar(v(k * 6.4, 30, -6.8), v(k * 8.2, 13, -10.8), v(1, 0, 0), 5.6, .5, WINE);
      }
      s.bone("ruff", "body", v(0, 72, -5));
      for (int i = 0; i < 9; i++) {
         double a = Math.toRadians(-88 + i * 22), l = 30 - Math.abs(i - 4) * .7, c = Math.cos(a), q = Math.sin(a), z = -5.4 - (i & 1) * 1.2;
         s.bone("r" + i, "ruff", v(0, 72, -5));
         card(s, v(q * 7, 72 + c * 6, z), v(q * l, 74 + c * l, z - 3), v(0, .1, 1), 11.4, .9, i % 2 == 0 ? RED : INK);
      }
      s.bone("head", "body", v(0, 78, 1));
      s.disc(v(0, 86, 1.6), v(0, 0, 1), 11.8, 4.6, 14, WOOD);
      s.ring(v(0, 86, 4.4), v(0, 0, 1), 11.4, 1.6, 2, 30, GILT, 0);
      s.disc(v(0, 86, -1.2), v(0, 0, 1), 8, 1.6, 10, GILT);
      s.bar(v(0, 97, 1), v(0, 94.2, 13), v(1, 0, 0), 18, .8, FELT);
      s.bar(v(0, 94.4, 12.6), v(0, 93.8, 14.2), v(1, 0, 0), 15, 1.1, FELTD);
      s.bar(v(-10.4, 95.4, 1.6), v(10.4, 95.4, 1.6), v(0, 0, 1), 6.4, 2, FELTD);
      s.bone("face", "head", v(0, 86, 4));
      for (int i = 0; i < 18; i++) {
         double a = Math.PI * 2 * i / 18, c = Math.cos(a), q = Math.sin(a);
         s.bar(v(c * 4.4, 86 + q * 4.4, 4.2), v(c * 10.2, 86 + q * 10.2, 4.8), v(-q, c, 0), 3.1, 1, i == 4 ? FELT : i % 2 == 0 ? RED : INK);
         s.bar(v(c * 5, 86 + q * 5, 5), v(c * 10.4, 86 + q * 10.4, 5.4), v(0, 0, 1), .4, .3, GILT);
      }
      s.disc(v(0, 86, 5), v(0, 0, 1), 4.6, 1.4, 8, GILT);
      s.disc(v(0, 86, 6.6), v(0, 0, 1), 1.9, 3.4, 6, GILT);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI / 4 + i * Math.PI / 2;
         s.limb(v(0, 86, 6.8), v(Math.cos(a) * 5.2, 86 + Math.sin(a) * 5.2, 7.2), 1, GILT);
         s.box(Math.cos(a) * 5.4 - .8, 86 + Math.sin(a) * 5.4 - .8, 6.4, Math.cos(a) * 5.4 + .8, 86 + Math.sin(a) * 5.4 + .8, 8, GILT);
      }
      s.bone("ball", "head", v(0, 86, 4));
      s.box(-1.1, 93.6, 4.8, 1.1, 95.8, 7, IVORY);
      s.box(-.8, 93.3, 5.1, .8, 96.1, 6.7, WHITE);
      for (int k = -1; k <= 1; k += 2) {
         s.bone("arm" + side(k), "body", v(k * 11.6, 68.6, 0));
         s.limb(v(k * 11.6, 69, 0), v(k * 14, 53, 0), 5.4, SHIRT);
         s.limb(v(k * 12.7, 62, 0), v(k * 13.1, 59.4, 0), 6.4, WINE);
         s.box(k * 16 - .6, 60, -.8, k * 16 + .6, 61.4, .8, GILT);
         s.bone("fore" + side(k), "arm" + side(k), v(k * 14, 53.4, 0));
         s.limb(v(k * 14, 54, 0), v(k * 14.4, 38, 0), 4.6, SHIRT);
         s.limb(v(k * 14.3, 42, 0), v(k * 14.4, 38, 0), 5.8, BLACK);
         s.box(k * 14.4 - 3, 37.4, -3, k * 14.4 + 3, 39, 3, GILT);
         s.bone("hand" + side(k), "fore" + side(k), v(k * 14.4, 37.6, 0));
         s.box(k * 14.4 - 2.6, 32.4, -1.8, k * 14.4 + 2.6, 37.8, 1.8, IVORY);
         for (int f = 0; f < 4; f++) {
            s.limb(v(k * 14.4 - 2 + f * 1.3, 33, .4), v(k * 14.4 - 2.2 + f * 1.45, 26.6 + Math.abs(f - 1.5), 1.4), 1.2, IVORY);
         }
         s.limb(v(k * 14.4 - k * 2, 36, 1), v(k * 14.4 - k * 3.6, 32, 2.6), 1.4, IVORY);
      }
      // the rake: its pole runs through the right hand, the head is up
      s.bone("rake", "handR", v(14.4, 34, 2.4));
      s.limb(v(14.4, 1, 2.4), v(14.4, 108, 2.4), 2, WOOD);
      for (int i = 0; i < 6; i++) {
         s.limb(v(14.4, 6 + i * 18, 2.4), v(14.4, 8 + i * 18, 2.4), 2.8, GILT);
      }
      s.bar(v(-3.6, 109, 2.4), v(32.4, 109, 2.4), v(0, 0, 1), 3.4, 6, WOOD);
      s.bar(v(-3.6, 113, 2.4), v(32.4, 113, 2.4), v(0, 0, 1), 1.4, 3, GILT);
      for (int i = 0; i < 2; i++) {
         s.limb(v(14.4, 98, 2.4), v(14.4 + (i * 2 - 1) * 11, 107, 2.4), 1.2, GILT);
      }
      s.bone("deal", "handL", v(-14.4, 30, 2));
      for (int i = 0; i < 7; i++) {
         s.bone("d" + i, "deal", v(-14.4, 26, 2));
         card(s, v(-14.4, 26, 2 + i * .4), v(-14.4, 36, 2 + i * .4), v(0, 0, 1), 6.6, .36, i % 3 == 0 ? VIOLET : i % 2 == 0 ? RED : INK);
      }
      for (int c = 0; c < 2; c++) {
         String n = c == 0 ? "A" : "B";
         s.bone("card" + n, "root", v(0, OVER, 0));
         s.box(-10, OVER - 13.6, -.7, 10, OVER + 13.6, .7, GILT);
         for (int f = -1; f <= 1; f += 2) {
            s.box(-9.2, OVER - 12.8, f > 0 ? .6 : -1.1, 9.2, OVER + 12.8, f > 0 ? 1.1 : -.6, NIGHT);
         }
         for (int i = 0; i < 4; i++) {
            s.bone(n + SIGNS[i], "card" + n, v(0, OVER, 0));
            sign(s, i, 0, OVER, 1.1, 7.6);
         }
      }
      s.bone("coin", "root", v(0, 101, 8));
      s.disc(v(0, 101, 8), v(0, 0, 1), 4, 1.4, 8, FIRE);
      s.ring(v(0, 101, 8.6), v(0, 0, 1), 3, .5, .8, 12, NIGHT, 0);
      for (int i = 0; i < 3; i++) {
         s.shard(v(-2 + i * 2, 104, 8), v(-1.4 + i * 1.4, 109 + i % 2 * 2, 8), 1.8, i == 1 ? FIRE : HOT);
      }
   }
}
