package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/** Who works in the Cloud Moorings. Sixteenths of a block, feet at 0, faces to the south. */
final class GateD8Bodies {
   static final Mat CORD = mat(Sculpt.CLOTH, .04, .05, 0xc2a878, 0xb2986a, 0xd0b888), CORDD = mat(Sculpt.CLOTH, 0, .05, 0x7c6644, 0x6e5a3c, 0x8a7350), CORK = mat(Sculpt.ROCK, .03, .05, 0xb87c4e, 0xa66e44, 0xc68a5a), TAR = mat(Sculpt.CLOTH, 0, .2, 0x2c2620, 0x241f1a), WEED = mat(Sculpt.CLOTH, .03, .1, 0x5c8a5a, 0x4e7a4e, 0x6a9a66),
      OIL = mat(Sculpt.CLOTH, .08, .5, 0xe2ac34, 0xd29e2c, 0xeeba44), OILD = mat(Sculpt.CLOTH, .03, .4, 0xa87a20, 0x986e1c, 0xb68628), INSIDE = mat(Sculpt.CLOTH, 0, 0, 0x10141c, 0x0c1016), RUBBER = mat(Sculpt.CLOTH, 0, .4, 0x2e3a34, 0x28322d, 0x36443d), POLE = mat(Sculpt.PLANK, 0, .1, 0x8a6a48, 0x7c5e40, 0x987654), STEEL = mat(Sculpt.METAL, .06, .9, 0xc0c8d2, 0xb0b8c4, 0xd0d8e0), EYE = mat(Sculpt.GLOW, 3, 0, 0xbfe6ff), BUTTON = mat(Sculpt.METAL, .05, .8, 0xd8b058),
      FELT = mat(Sculpt.CLOTH, 0, .05, 0x3c4660, 0x343e56, 0x46506c), RAIN = mat(Sculpt.CRYSTAL, .3, .6, 0x9cc4e4, 0x86b0d4, 0xb4d6f0), RAIND = mat(Sculpt.CRYSTAL, .2, .6, 0x5a80a8, 0x4e7298), BOLT = mat(Sculpt.GLOW, 5, 0, 0xf0f6ff);

   private GateD8Bodies() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "fender" -> fender(s);
         case "oilskin" -> oilskin(s);
         case "warning" -> warning(s);
         default -> {
         }
      }
   }

   private static String side(int d) {
      return d < 0 ? "R" : "L";
   }

   // ---------------------------------------------------------------- the Fender

   /** Wound of old rope round cork, 20 high, on two knots for feet; its loose end is its arm. */
   private static void fender(SculptProps s) {
      s.bone("ball", "root", v(0, 11, 0));
      for (int i = 0; i < 30; i++) {
         double q = 1 - 2 * (i + .5) / 30, a = i * 2.39996, w = Math.sqrt(1 - q * q), k = 2.4 + hash(i, 1, 396);
         double[] c = v(Math.cos(a) * w * 6, 11 + q * 6, Math.sin(a) * w * 6), n = v(Math.cos(a) * w, q, Math.sin(a) * w);
         s.bar(v(c[0] - n[0] * 2, c[1] - n[1] * 2, c[2] - n[2] * 2), v(c[0] + n[0] * 1.3, c[1] + n[1] * 1.3, c[2] + n[2] * 1.3), v(.3, .8, .2), k * 1.7, k * 1.5, hash(i, 2, 396) > .8 ? TAR : CORK);
      }
      // wound three ways, as the hand went
      double[][] ways = {{0, 1, .15}, {1, .12, .2}, {.35, .2, 1}};
      for (int w = 0; w < 3; w++) {
         double[] n = Sculpt.norm(v(ways[w][0], ways[w][1], ways[w][2]));
         for (int i = -1; i <= 1; i++) {
            double off = i * 2.5 + (w - 1) * .4, r = Math.sqrt(Math.max(1, 69 - off * off)) + .25 * w;
            s.ring(v(n[0] * off, 11 + n[1] * off, n[2] * off), n, r, 1.7, 2.1, 18, (i + w) % 2 == 0 ? CORD : CORDD, 0);
         }
      }
      for (int i = 0; i < 5; i++) {
         double a = i * 1.3 + 2.4;
         s.bar(v(Math.cos(a) * 7.4, 8 + i, Math.sin(a) * 7.4), v(Math.cos(a) * 9.4, 3.6 + i, Math.sin(a) * 9), v(0, 0, 1), .9, .3, WEED);
      }
      // two gaps between the turns, and something looks out
      s.bone("face", "ball", v(0, 12, 8));
      s.box(-5.6, 10.4, 7.3, 5.6, 14.6, 8.9, INSIDE);
      s.bar(v(-6, 15.2, 8.4), v(6, 14.4, 8.8), v(0, 0, 1), 1.8, 1.8, CORD);
      s.bar(v(-6, 9.8, 8.4), v(6, 10.2, 8.8), v(0, 0, 1), 1.8, 1.8, CORDD);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("eye" + side(d), "face", v(d * 2.6, 12.4, 9));
         s.disc(v(d * 2.6, 12.4, 8.9), v(0, 0, 1), 1.25, .6, 5, EYE);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.bone("foot" + side(d), "root", v(d * 4, 4, 0));
         s.limb(v(d * 3.4, 5, 0), v(d * 4.2, 2, .3), 2.4, CORDD);
         s.disc(v(d * 4.2, 1.5, .6), v(0, 1, 0), 2.6, 2.8, 5, CORD);
         s.ring(v(d * 4.2, 1.6, .6), v(1, .2, 0), 2.2, .9, .9, 8, CORDD, 0);
      }
      // the end nobody made fast, and the knot in it
      double[][] p = {v(-7, 14, -2), v(-12, 14.5, -1), v(-16.5, 11.5, 1), v(-20, 8, 3)};
      String under = "ball";
      for (int i = 0; i < 3; i++) {
         s.bone("lash" + i, under, p[i]);
         s.limb(p[i], p[i + 1], 1.9 - .2 * i, i % 2 == 0 ? CORD : CORDD);
         under = "lash" + i;
      }
      s.disc(v(-21, 7, 3.4), v(0, 1, 0), 2.6, 4, 5, CORD);
      s.ring(v(-21, 7, 3.4), v(1, 0, .2), 2.4, 1, 1.4, 9, CORDD, 0);
      s.ring(v(-21, 7, 3.4), v(.1, 0, 1), 2.4, 1, 1.4, 9, CORD, 0);
   }

   // ---------------------------------------------------------------- the Oilskin

   /** Yellow, dripping, and empty: 36 high with its hat. */
   private static void oilskin(SculptProps s) {
      for (int d = -1; d <= 1; d += 2) {
         s.bone("boot" + side(d), "root", v(d * 3, 9, 0));
         s.limb(v(d * 3, 2, -.4), v(d * 3, 10, -.4), 4, RUBBER);
         s.box(d * 3 - 2.2, 0, -2.6, d * 3 + 2.2, 3, 4.4, RUBBER);
         s.ring(v(d * 3, 10, -.4), v(0, 1, 0), 2.5, .9, 1.2, 9, mat(Sculpt.CLOTH, 0, .3, 0x1e2622), 0);
         s.disc(v(d * 3, 10.2, -.4), v(0, 1, 0), 2, .3, 5, INSIDE);
      }
      s.bone("coat", "root", v(0, 26, 0));
      // panels, wider to the hem; dark between them
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * (i + .5) / 12, x = Math.sin(a), z = Math.cos(a);
         double[] top = v(x * 4.4, 27, z * 3), hem = v(x * 7.2, 9.4 + 1.2 * hash(i, 1, 397), z * 5.6);
         s.bar(top, hem, v(z, 0, -x), 3.7, .8, i % 3 == 0 ? OILD : OIL);
      }
      s.box(-3.6, 12, -2.6, 3.6, 26, 2.6, INSIDE);
      s.bar(v(.6, 27, 3.7), v(.9, 9.6, 6.6), v(1, 0, 0), 1.6, .8, OILD);
      for (int i = 0; i < 4; i++) {
         s.disc(v(-1.3 - .06 * i, 24.6 - i * 4, 4.4 + i * .66), v(0, .1, 1), .75, .5, 5, BUTTON);
      }
      s.box(3, 14, 5, 6.6, 18, 6.4, OILD);
      s.box(2.8, 17.4, 5, 6.8, 18.6, 6.8, OIL);
      // shoulders, a cape over them, the collar up
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10, x = Math.sin(a), z = Math.cos(a);
         s.bar(v(x * 2.6, 28.8, z * 2.2), v(x * 7.4, 24.4, z * 5), v(z, 0, -x), 4.4, .7, i % 2 == 0 ? OIL : OILD);
      }
      for (int i = 0; i < 9; i++) {
         double a = Math.toRadians(40 + 280.0 * i / 8), x = Math.sin(a), z = Math.cos(a);
         s.bar(v(x * 2.9, 27.6, z * 2.9), v(x * 3.7, 31, z * 3.7), v(z, 0, -x), 2.4, .6, OILD);
      }
      s.disc(v(0, 28.6, 0), v(0, 1, 0), 2.7, .6, 6, INSIDE);
      s.bone("hat", "coat", v(0, 30, 0));
      s.disc(v(0, 32, -.4), v(-.0, 1, .12), 5.6, .7, 8, OILD);
      s.disc(v(0, 31.6, -4.4), v(0, 1, .5), 4.4, .7, 7, OILD);
      s.disc(v(0, 33.4, -.4), v(0, 1, .06), 3.9, 2.6, 7, OIL);
      s.disc(v(0, 35, -.5), v(0, 1, .06), 2.9, 1.6, 6, OIL);
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 3.2, 31.6, .4), v(d * 2.2, 27.6, 2.4), v(0, 0, 1), .8, .3, OILD);
         // only this under the brim
         s.box(d * 1.5 - .7, 29.6, 1.6, d * 1.5 + .7, 30.3, 2.2, EYE);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.bone("arm" + side(d), "coat", v(d * 6, 25.6, 0));
         s.limb(v(d * 5.6, 25.8, 0), v(d * 8.4, 19.4, .4), 3.8, OIL);
         s.bone("fore" + side(d), "arm" + side(d), v(d * 8.4, 19.4, .4));
         s.limb(v(d * 8.4, 20, .4), v(d * 8.2, 13.4, 2), 4.2, OIL);
         s.ring(v(d * 8.2, 13.6, 2), v(0, 1, -.2), 2.3, .8, 1.1, 9, OILD, 0);
         s.disc(v(d * 8.2, 13.2, 2), v(0, 1, -.2), 1.8, .4, 5, INSIDE);
      }
      // the boathook, held by nothing: it points where the arm does
      s.bone("hook", "foreR", v(-8.2, 12.6, 2.4));
      s.limb(v(-8.2, 12.6, -16), v(-8.2, 12.6, 26), 1.2, POLE);
      s.ring(v(-8.2, 12.6, 25), v(0, 0, 1), .9, .5, 1.6, 8, STEEL, 0);
      s.shard(v(-8.2, 12.6, 26), v(-8.2, 12.8, 33), 1.3, STEEL);
      s.limb(v(-8.2, 12.6, 27), v(-8.2, 9, 29.4), .9, STEEL);
      s.limb(v(-8.2, 9, 29.4), v(-8.2, 7.6, 27.4), .8, STEEL);
      s.shard(v(-8.2, 7.8, 27.8), v(-8.2, 8.6, 24.6), .8, STEEL);
      // and the line it is thrown on: a hundred long, drawn as long as needed
      s.bone("line", "hook", v(-8.2, 12.6, -16));
      s.limb(v(-8.2, 12.6, -116), v(-8.2, 12.6, -16), .7, GateD8Shapes.ROPE);
   }

   // ---------------------------------------------------------------- the Standing Warning

   /** Its parts of cloud, once white and once black: bones named so, one of the two is always hidden. */
   private static void heaps(SculptProps s, String part, String parent, double[] pivot, double[][] heaps, int seed) {
      s.bone(part, parent, pivot);
      for (int black = 0; black < 2; black++) {
         s.bone((black == 0 ? "w_" : "b_") + part, part, pivot);
         Mat low = black == 0 ? GateD8Shapes.GREY : GateD8Shapes.DARK, mid = black == 0 ? GateD8Shapes.PUFFD : GateD8Shapes.DARK, top = black == 0 ? GateD8Shapes.PUFF : GateD8Shapes.GREY;
         GateD8Shapes.cloud(s, heaps, part.startsWith("arm") || part.startsWith("fore") ? 1.9 : 2.5, seed, low, mid, top);
      }
   }

   private static void warning(SculptProps s) {
      // it stands on its own rain
      s.bone("rain", "root", v(0, 26, 0));
      for (int k = 0; k < 3; k++) {
         s.bone("rain" + k, "rain", v(0, 26, 0));
         for (int i = 0; i < 15; i++) {
            double a = Math.PI * 2 * (i + k / 3.0) / 15, r = 6 + 6.5 * hash(i, k, 398), low = 1 + 7 * hash(i, k, 399);
            s.limb(v(Math.cos(a) * r, 26, Math.sin(a) * r * .8), v(Math.cos(a) * (r + 2), low, Math.sin(a) * (r + 2) * .8), .8 + .7 * hash(i, k, 400), i % 3 == 0 ? RAIND : RAIN);
         }
      }
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * i / 5;
         s.disc(v(Math.cos(a) * 11, .5, Math.sin(a) * 9), v(0, 1, 0), 2.6, .8, 4, RAIND);
      }
      heaps(s, "belly", "root", v(0, 26, 0), new double[][] {{0, 23, 0, 13, 1}, {-6, 28, 3, 9, 1}, {7, 29, 1, 9, 1}, {0, 30, -6, 9, 1}}, 600);
      // light goes about in it
      s.bone("light", "belly", v(0, 30, 0));
      double[] last = v(-6, 34, 12.6);
      for (int i = 0; i < 5; i++) {
         double[] p = v(-6 + 3 * (i + 1) - 1.5 * (i % 2), 34 - 2.6 * (i + 1) + 2.2 * (i % 2), 13.4);
         s.limb(last, p, 1.1, BOLT);
         last = p;
      }
      heaps(s, "chest", "belly", v(0, 36, 0), new double[][] {{0, 37, 0, 11, 1}, {-9, 40, 0, 8, 1}, {9, 40, 0, 8, 1}, {0, 42, 2, 9, 1}}, 640);
      heaps(s, "head", "chest", v(0, 49, 1), new double[][] {{0, 50, 1, 7.6, 1.1}, {0, 58, 0, 14, .42}, {-9, 58.6, 1, 8, .5}, {11, 59, -1, 9, .45}}, 680);
      s.bone("brow", "head", v(0, 53, 8));
      // night under the brim: there it looks out
      s.disc(v(0, 53.2, 2.2), v(0, 1, 0), 7.2, 4.6, 5, INSIDE);
      for (int d = -1; d <= 1; d += 2) {
         // two short strokes of lightning under the anvil
         s.bar(v(d * 1.4, 52.4, 9.5), v(d * 4.6, 54.4, 8.6), v(0, 0, 1), 1, 1.3, BOLT);
         s.bar(v(d * 4.2, 53.2, 8.8), v(d * 5.8, 53.8, 7.8), v(0, 0, 1), .9, .9, BOLT);
      }
      for (int d = -1; d <= 1; d += 2) {
         heaps(s, "arm" + side(d), "chest", v(d * 13, 42, 0), new double[][] {{d * 15, 37, 0, 5.4, 1.2}, {d * 17, 31, 1, 5, 1.2}}, 700 + d);
         heaps(s, "fore" + side(d), "arm" + side(d), v(d * 17.5, 29, 1), new double[][] {{d * 18, 24, 2, 4.8, 1.1}, {d * 18, 18, 4, 6, 1}}, 720 + d);
      }
      // in its right hand the mast that called it
      s.bone("mast", "foreR", v(-18, 20, 6));
      s.limb(v(-18, 20, -14), v(-18, 20, 44), 2.2, GateD8Shapes.HULLD);
      s.ring(v(-18, 20, 40), v(0, 0, 1), 1.7, .9, 2, 8, GateD8Shapes.BRASS, 0);
      s.limb(v(-27, 20, 34), v(-9, 20, 34), 1.5, GateD8Shapes.HULLD);
      s.shard(v(-18, 20, 44), v(-18, 20, 53), 2.2, STEEL);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("cone" + side(d), "mast", v(-18 + d * 8, 19.4, 34));
         for (int i = 0; i < 7; i++) {
            s.disc(v(-18 + d * 8, 18.6 - i * 1.3, 34), v(0, 1, 0), .5 + .62 * i, 1.5, 5, GateD8Shapes.CANVAS);
         }
         s.ring(v(-18 + d * 8, 10, 34), v(0, 1, 0), 4.5, .5, .8, 12, GateD8Shapes.HULLD, 0);
      }
   }
}
