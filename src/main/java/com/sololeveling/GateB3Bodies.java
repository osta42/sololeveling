package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/** Those of the Mirror Lake. Sixteenths of a block, feet at 0, faces to the south. */
final class GateB3Bodies {
   static final Mat WHITE = mat(Sculpt.CLOTH, .14, .5, 0xeef4f0, 0xe2ebe6, 0xf8fcf9), SILVER = mat(Sculpt.CLOTH, .08, .6, 0xb4c8c3, 0xa5bbb6, 0xc4d5d0), SLATE = mat(Sculpt.CLOTH, .03, .5, 0x7d918c, 0x70847f, 0x8b9f9a), LEG = mat(Sculpt.CLOTH, 0, .5, 0x5d6d66, 0x52615b, 0x6a7b73), BILL = mat(Sculpt.METAL, .06, 1, 0xd8d6ba, 0xc9c7ab, 0xe8e6cc),
      DEEP = mat(Sculpt.CLOTH, .03, .7, 0x1c3338, 0x162a2f, 0x244046), DEEPL = mat(Sculpt.CLOTH, .06, .7, 0x376163, 0x2f5557, 0x437174), DEEPS = mat(Sculpt.CLOTH, .10, .7, 0x6fa39a, 0x62958c, 0x7eb2a9), LEGD = mat(Sculpt.CLOTH, .04, .5, 0x86a89c, 0x7a9c90), BILLD = mat(Sculpt.METAL, .04, 1, 0x52625e, 0x465450, 0x60716c),
      RIM = mat(Sculpt.GLOW, 1.1, 1, 0xd6eee4, 0xc8e4d8, 0xe6faf2), EYE = mat(Sculpt.GLOW, 5, 0, 0xb8ffd8), PUPIL = mat(Sculpt.CLOTH, 0, 0, 0x0a1414),
      SKIN = mat(Sculpt.CRYSTAL, .06, .9, 0x7fa79a, 0x72998c, 0x8fb7aa), BELLY = mat(Sculpt.CRYSTAL, .16, .9, 0xd4e8de, 0xc6dcd1, 0xe2f3ea), FIN = mat(Sculpt.CRYSTAL, .22, 1, 0xa9d8c9, 0x9accbc, 0xbce6d8),
      STRAW = mat(Sculpt.CLOTH, .02, .1, 0xa6a88a, 0x96987b, 0xb6b89a), STRAWD = mat(Sculpt.CLOTH, 0, .1, 0x777a62, 0x6a6d56, 0x85886f), VOID = mat(Sculpt.CLOTH, 0, 0, 0x101a1a, 0x0c1515), CANE = mat(Sculpt.PLANK, 0, .2, 0x8b8a66, 0x7c7b5a, 0x9a9974), HOOK = mat(Sculpt.METAL, .2, 1, 0xdfe8e2, 0xcfdad3), LINE = mat(Sculpt.GLOW, .6, 0, 0xe4f4ec),
      GLASS = mat(Sculpt.CRYSTAL, .34, 1, 0xd2f0e6, 0xc0e4d8, 0xe4fbf3), VEIN = mat(Sculpt.METAL, .05, .8, 0x4b6a64, 0x415e58), SHELL = mat(Sculpt.METAL, .08, 1, 0x3f6f66, 0x36625a, 0x4a7e74), SHELLP = mat(Sculpt.METAL, .1, 1, 0xa6cabd, 0x98beb0, 0xb6d8cc),
      CLOAK = mat(Sculpt.CLOTH, .10, .3, 0xdfe9e3, 0xd1ddd6, 0xecf4ef), CLOAKS = mat(Sculpt.CLOTH, .05, .3, 0x9fb4ae, 0x91a7a0, 0xafc2bc), NIGHT = mat(Sculpt.CLOTH, .02, .3, 0x20363b, 0x1a2d32, 0x284248), NIGHTS = mat(Sculpt.CLOTH, .04, .3, 0x44686a, 0x3b5d5f, 0x4f7678), FACE = mat(Sculpt.ROCK, .2, .6, 0xeaf0ea, 0xdde5de), FACED = mat(Sculpt.ROCK, .06, .6, 0x5d8480, 0x527773),
      CROWN = mat(Sculpt.METAL, .1, 1, 0xc9d4ce, 0xb8c4bd, 0xdae4de), BLADE = mat(Sculpt.METAL, .25, 1, 0xe6f2ec, 0xd6e4dd), DIAMOND = mat(Sculpt.CLOTH, .05, .2, 0x6f9c90, 0x628e82);
   /** Feathers in an open wing. */
   static final int QUILLS = 9;

   private GateB3Bodies() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "slip" -> slip(s);
         case "fisher" -> fisher(s);
         case "darter" -> darter(s);
         case "double" -> two(s);
         case "heron_pale" -> heron(s, WHITE, SILVER, SLATE, LEG, BILL);
         case "heron_dark" -> heron(s, DEEP, DEEPL, DEEPS, LEGD, BILLD);
         default -> {
         }
      }
   }

   private static String side(int d) {
      return d < 0 ? "R" : "L";
   }

   // ---------------------------------------------------------------- the Twins

   /** 96 high. {@code a} the plumage, {@code b} its second colour, {@code c} what is seen between. */
   private static void heron(SculptProps s, Mat a, Mat b, Mat c, Mat leg, Mat bill) {
      s.bone("body", "root", v(0, 50, 0));
      for (int i = 0; i < 10; i++) {
         double t = i / 9.0, w = 5 + 9.4 * Math.sin(Math.PI * (.10 + .76 * t));
         s.bar(v(0, 46.5 + 10 * t, -20 + 31 * t), v(0, 50 + 10.5 * t, -11 + 31 * t), v(1, 0, 0), w * 1.5, w * 1.15, i % 3 == 1 ? b : a);
      }
      // rows of small feathers down its sides
      for (int d = -1; d <= 1; d += 2) {
         for (int i = 0; i < 18; i++) {
            double t = (i % 6) / 5.0, row = i / 6;
            s.bar(v(d * (9.4 - row), 58 - row * 5 - 5 * (1 - t), 10 - 24 * t), v(d * (10.2 - row), 53 - row * 5 - 5 * (1 - t), 4 - 24 * t), v(0, .4, 1), 4.4, .8, i % 3 == 0 ? c : b);
         }
      }
      // its long breast feathers
      for (int i = 0; i < 13; i++) {
         double x = (i - 6) * 1.15;
         s.shard(v(x, 60, 18), v(x * 1.25, 41 + Math.abs(x) * 1.6, 20 + hash(i, 1, 3) * 2.4), 1.7, i % 3 == 0 ? c : i % 2 == 0 ? b : a);
      }
      s.bone("tail", "body", v(0, 50, -14));
      for (int i = 0; i < 9; i++) {
         double x = (i - 4) * 1.6;
         s.bar(v(x, 50.5, -15), v(x * 2, 40 - Math.abs(x) * .4, -36 + Math.abs(x)), v(1, 0, 0), 3, .8, i % 2 == 0 ? b : c);
      }
      for (int d = -1; d <= 1; d += 2) {
         String q = side(d);
         s.bone("leg" + q, "root", v(d * 5, 49, -1));
         s.limb(v(d * 5, 51, 0), v(d * 5.3, 40, -4), 6.4, b);
         s.limb(v(d * 5.2, 44, -2), v(d * 5.4, 34, -6), 4.4, a);
         s.limb(v(d * 5.2, 42, -3.4), v(d * 5.6, 27, -9), 2.5, leg);
         s.bone("shin" + q, "leg" + q, v(d * 5.6, 27, -9));
         s.box(d * 5.6 - 1.7, 25.2, -10.8, d * 5.6 + 1.7, 28.6, -7.4, leg);
         s.limb(v(d * 5.6, 27, -9), v(d * 6, 1, 1), 2, leg);
         s.bone("foot" + q, "shin" + q, v(d * 6, 1, 1));
         for (int t = -1; t <= 1; t++) {
            s.limb(v(d * 6, .8, 1), v(d * 6 + t * 5.4, .6, 11 - Math.abs(t) * 2), 1.3, leg);
            s.shard(v(d * 6 + t * 5.2, .7, 10.4 - Math.abs(t) * 2), v(d * 6 + t * 6.2, .2, 13.4 - Math.abs(t) * 2), 1.1, bill);
         }
         s.limb(v(d * 6, .8, 1), v(d * 6, .6, -6), 1.2, leg);
         // the wing as it lies closed
         s.bone("wing" + q, "body", v(d * 9, 61, 12));
         for (int r = 0; r < 3; r++) {
            for (int i = 0; i < 9; i++) {
               double t = i / 8.0;
               double[] p0 = v(d * (9.6 + r * .5), 62 - 2 * r - t * 2, 13 - t * 17), p1 = v(d * (11 - r * .5 + r * .9), 46 - 6 * t + r, -8 - t * 21);
               p1 = r == 1 ? mix(p0, p1, .7) : r == 2 ? mix(p0, p1, .42) : p1;
               s.bar(p0, p1, v(0, .4, 1), 4.2 + r * .3, .8, r == 0 ? c : r == 1 ? b : i % 2 == 0 ? a : b);
            }
         }
         // and open: the arm, the hand, and nine long quills
         s.bone("arm" + q, "body", v(d * 9, 61, 8));
         s.limb(v(d * 8, 61, 8), v(d * 30, 70, 5), 4.6, a);
         for (int i = 0; i < 7; i++) {
            double t = i / 6.0;
            s.bar(v(d * (10 + 20 * t), 61 + 8 * t, 7), v(d * (12 + 21 * t), 41 + 7 * t, 1), v(1, .3, 0), 4.6, .8, i % 2 == 0 ? c : b);
            s.bar(v(d * (10 + 20 * t), 62 + 8 * t, 7.8), v(d * (11 + 20 * t), 51 + 7 * t, 5), v(1, .3, 0), 4.4, .9, a);
         }
         s.bone("hand" + q, "arm" + q, v(d * 30, 70, 5));
         s.limb(v(d * 29, 70, 5), v(d * 47, 72, 3), 3.4, a);
         for (int i = 0; i < QUILLS; i++) {
            double t = i / (QUILLS - 1.0), ang = Math.toRadians(-84 + 92 * t);
            double[] p = v(d * (31 + 16 * t), 70 + 2 * t, 4), e = v(p[0] + d * Math.cos(ang) * (26 + 8 * t), p[1] + Math.sin(ang) * (26 + 8 * t), 0);
            s.bar(p, e, v(-Math.sin(ang) * d, Math.cos(ang), 0), 4.4, .7, i % 2 == 0 ? c : b);
            s.bar(p, mix(p, e, .46), v(-Math.sin(ang) * d, Math.cos(ang), 0), 4.6, 1.1, a);
         }
      }
      // the neck: three lengths of a bow
      double[][] n = {v(0, 57, 13), v(0, 62, 20), v(0, 68, 20), v(0, 75, 15.4), v(0, 81, 15), v(0, 87, 20)};
      String[] on = {"body", "neck1", "neck1", "neck2", "neck2"};
      s.bone("neck1", "body", n[0]);
      s.bone("neck2", "neck1", n[2]);
      s.bone("neck3", "neck2", n[4]);
      for (int i = 0; i < 5; i++) {
         bone(s, i < 2 ? "neck1" : i < 4 ? "neck2" : "neck3");
         double w = 8.6 - i * 1.05;
         s.limb(n[i], mix(n[i], n[i + 1], 1.14), w, a);
         s.bar(mix(n[i], n[i + 1], .08), n[i + 1], v(1, 0, 0), w * .46, w * 1.14, b);
         for (int k = -1; k <= 1; k += 2) {
            s.bar(mix(n[i], n[i + 1], .2), mix(n[i], n[i + 1], .9), v(0, 0, 1), w * .3, w * 1.1, k < 0 ? c : b);
         }
      }
      s.bone("head", "neck3", n[5]);
      double y = 87, z = 20;
      s.box(-3.2, y - 2, z - 3, 3.2, y + 4, z + 7, a);
      s.box(-2.6, y - 2.6, z, 2.6, y - 1, z + 8, b);
      s.bar(v(0, y + 3.8, z + 6), v(0, y + 4.4, z - 5), v(1, 0, 0), 4.8, 1.6, c);
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 3.3, y + 2.6, z + 8), v(d * 3.3, y + 2.2, z - 4), v(0, 1, 0), 1.2, .5, c);
         s.box(d * 3.2 - .5, y + .4, z + 2.4, d * 3.2 + .5, y + 2.3, z + 4.8, EYE);
         s.box(d * 3.5 - .4, y + .9, z + 3.3, d * 3.5 + .4, y + 1.8, z + 4.1, PUPIL);
      }
      s.bar(v(0, y + 1.2, z + 6), v(0, y - .2, z + 33), v(1, 0, 0), 2.6, 1.9, bill);
      s.shard(v(0, y + 1.4, z + 6), v(0, y - .5, z + 37), 3, bill);
      s.bone("jaw", "head", v(0, y - .8, z + 6));
      s.bar(v(0, y - 1, z + 6), v(0, y - 1.5, z + 32), v(1, 0, 0), 2, 1.1, bill);
      s.bone("crest", "head", v(0, y + 4, z - 3));
      for (int i = 0; i < 5; i++) {
         double x = (i - 2) * .9;
         s.limb(v(x, y + 4, z - 3), v(x * 2.2, y + 3 + i % 2 * 2.4, z - 27 - i % 3 * 5), 1, i % 2 == 0 ? c : a);
      }
      // half a ring
      s.bone("ring", "body", v(0, 60, -6));
      int parts = 18;
      for (int i = 0; i < parts; i++) {
         double q0 = Math.PI * i / parts, q1 = Math.PI * (i + 1.05) / parts, r = 27;
         s.bar(v(Math.cos(q0) * r, 60 + Math.sin(q0) * r, -7), v(Math.cos(q1) * r, 60 + Math.sin(q1) * r, -7), v(0, 0, 1), 1.8, 1.8, RIM);
         if (i % 3 == 0) {
            s.shard(v(Math.cos(q0) * (r + .6), 60 + Math.sin(q0) * (r + .6), -7), v(Math.cos(q0) * (r + 7), 60 + Math.sin(q0) * (r + 7), -7), 1.5, RIM);
         }
      }
   }

   /** Go on with a bone that is there already. */
   private static void bone(SculptProps s, String name) {
      s.bone(name, null, null);
   }

   // ---------------------------------------------------------------- small ones

   /** An otter with the back of a fish. */
   private static void slip(SculptProps s) {
      s.bone("mid", "root", v(0, 7, 0));
      for (int i = 0; i < 4; i++) {
         double z = -7 + i * 4.4, w = 7.6 + 1.4 * Math.sin(i * 1.05);
         s.box(-w / 2, 4.4, z, w / 2, 10.6, z + 4.8, SKIN);
         s.box(-w / 2 + .8, 3.6, z, w / 2 - .8, 5, z + 4.8, BELLY);
         s.shard(v(0, 10, z + 3.4), v(0, 15 - Math.abs(i - 1.5), z - 1.4), 2.2, FIN);
      }
      for (int d = -1; d <= 1; d += 2) {
         for (int i = 0; i < 9; i++) {
            s.box(d * 4.1 - .5, 6 + i % 2 * 2, -7 + i * 1.9, d * 4.1 + .5, 7.6 + i % 2 * 2, -5.6 + i * 1.9, i % 3 == 0 ? FIN : BELLY);
         }
      }
      s.bone("fore", "mid", v(0, 7.6, 9));
      s.box(-3.6, 4.6, 8, 3.6, 10.8, 14.5, SKIN);
      s.box(-2.8, 3.8, 8, 2.8, 5.4, 14, BELLY);
      s.bone("head", "fore", v(0, 8.6, 14));
      s.box(-3.5, 6, 13.4, 3.5, 11.6, 19.6, SKIN);
      s.box(-2.5, 5.8, 19, 2.5, 9.4, 23, BELLY);
      s.box(-1, 8.6, 22.6, 1, 9.8, 23.5, PUPIL);
      s.box(-3, 11.2, 14.4, 3, 12, 18.4, FIN);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 3.3 - .5, 8.6, 17, d * 3.3 + .5, 10.4, 19, EYE);
         s.bar(v(d * 3, 11, 14.6), v(d * 6, 13.6, 11.6), v(0, .4, 1), 3, .7, FIN);
         for (int i = 0; i < 3; i++) {
            s.limb(v(d * 2.2, 7.4 - i * .5, 21.6), v(d * 6.4, 8.6 - i * 1.6, 21), .35, BELLY);
         }
      }
      s.bone("jaw", "head", v(0, 6.6, 17));
      s.box(-2.2, 4.8, 17, 2.2, 6, 22, SKIN);
      for (int i = 0; i < 4; i++) {
         s.shard(v(-1.7 + i * 1.15, 5.8, 21.4), v(-1.7 + i * 1.15, 7.6, 21.6), .7, BILL);
      }
      for (int k = 0; k < 4; k++) {
         int d = k % 2 * 2 - 1;
         double z = k < 2 ? 11 : -5;
         s.bone((k < 2 ? "fore" : "hind") + side(d), k < 2 ? "fore" : "mid", v(d * 3, 6, z));
         s.limb(v(d * 3.4, 6.4, z), v(d * 4.4, 1.2, z + 1), 2.8, SKIN);
         s.box(d * 4.4 - 2, 0, z, d * 4.4 + 2, 1.2, z + 4.4, FIN);
      }
      s.bone("tail1", "mid", v(0, 7.4, -7));
      s.limb(v(0, 7.4, -6), v(0, 6, -16), 5, SKIN);
      s.bone("tail2", "tail1", v(0, 6, -16));
      s.limb(v(0, 6, -15), v(0, 5, -25), 3.2, SKIN);
      s.bar(v(0, 5.4, -20), v(0, 5, -33), v(0, 1, 0), 7, .8, FIN);
      s.shard(v(0, 7, -28), v(0, 13, -38), 2.4, FIN);
      s.shard(v(0, 3.6, -28), v(0, -1, -37), 2.4, FIN);
   }

   /** A cape of reed under a wide hat, on two short stilts. There is nobody in it. */
   private static void fisher(SculptProps s) {
      s.bone("hips", "root", v(0, 16, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "root", v(d * 3.6, 17, 0));
         s.limb(v(d * 3.4, 18, 0), v(d * 5, 0, .6), 1.8, CANE);
         s.box(d * 4.6 - 2.2, 7, -1.6, d * 4.6 + 2.2, 8.2, 3.4, STRAWD);
      }
      s.bone("cape", "hips", v(0, 24, 0));
      for (int row = 0; row < 3; row++) {
         int n = 13 - row;
         for (int i = 0; i < n; i++) {
            double q = Math.PI * 2 * (i + row * .5) / n, c = Math.cos(q), w = Math.sin(q), r0 = 3.2 + row * .2, r1 = 9.6 - row * 1.4;
            s.bar(v(c * r0, 27 + row * 1.4, w * r0), v(c * r1, 9 + row * 6.4 + 2 * hash(i, row, 7), w * r1 * .9), v(-w, 0, c), 4.6, .9, (i + row) % 3 == 0 ? STRAWD : STRAW);
         }
      }
      for (int i = 0; i < 12; i++) {
         double q = i * .524 + .2;
         s.limb(v(Math.cos(q) * 7, 13, Math.sin(q) * 6.6), v(Math.cos(q) * 10.6, 6 + 3 * hash(i, 2, 7), Math.sin(q) * 9.4), .7, i % 2 == 0 ? STRAW : GateB3Shapes.REED);
      }
      s.bone("head", "cape", v(0, 28.6, 0));
      s.box(-3.4, 27.6, -3, 3.4, 33.6, 3, VOID);
      s.box(-1.9, 30.2, 2.7, -.9, 31.1, 3.3, EYE);
      s.box(.9, 30.2, 2.7, 1.9, 31.1, 3.3, EYE);
      for (int i = 0; i < 16; i++) {
         double q = Math.PI * i / 8, c = Math.cos(q), w = Math.sin(q);
         s.bar(v(c * .6, 38.4, w * .6), v(c * 12.6, 31.6 + .8 * hash(i, 4, 7), w * 12.6), v(-w, 0, c), 5.2, .9, i % 3 == 0 ? STRAWD : STRAW);
      }
      s.box(-1.3, 37.4, -1.3, 1.3, 40, 1.3, STRAWD);
      s.ring(v(0, 34.6, 0), v(0, 1, 0), 7, 1, 1, 12, GateB3Shapes.REED, 0);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("arm" + side(d), "cape", v(d * 5, 26, 1));
         s.limb(v(d * 4.6, 26, 1), v(d * 7.6, 17.6, 5), 3.4, STRAWD);
         s.limb(v(d * 7.4, 18.4, 4.6), v(d * 7.2, 16.4, 10), 1.8, VOID);
         s.box(d * 7.2 - 1.3, 15, 9, d * 7.2 + 1.3, 17.6, 11.6, VOID);
      }
      // the rod is held in its right hand; at rest it points up and forward
      s.bone("rod", "armR", v(-7.2, 16.4, 10.4));
      s.limb(v(-7.2, 16.4, 2), v(-7.2, 16.4, 30), 1.4, CANE);
      s.limb(v(-7.2, 16.4, 29), v(-7.2, 17.2, 52), .9, CANE);
      for (int i = 0; i < 5; i++) {
         s.box(-8.1, 15.5, 6 + i * 8, -6.3, 17.3, 7 + i * 8, STRAWD);
      }
      s.disc(v(-7.2, 14.4, 14), v(1, 0, 0), 2.2, 1.4, 8, STRAWD);
      s.bone("hang", "rod", v(-7.2, 17.2, 52));
      s.limb(v(-7.2, 17.2, 52), v(-7.2, 1, 52), .4, LINE);
      hook(s, -7.2, -2, 52);
      // the line as it flies: ten blocks, its art draws it as long as it is
      s.bone("cast", "root", v(-5, 31, 48));
      s.limb(v(-5, 31, 48), v(-5, 31, 208), .7, LINE);
      s.bone("barb", "root", v(-5, 31, 48));
      hook(s, -5, 30.5, 48);
   }

   private static void hook(SculptProps s, double x, double y, double z) {
      s.limb(v(x, y + 3.4, z), v(x, y - 1, z), 1.1, HOOK);
      s.limb(v(x, y - 1, z), v(x, y - 2.6, z + 1.8), 1.1, HOOK);
      s.limb(v(x, y - 2.6, z + 1.8), v(x, y - 1, z + 3.6), 1, HOOK);
      s.shard(v(x, y - 1.2, z + 3.4), v(x, y + 1.8, z + 3.2), 1.2, HOOK);
   }

   private static void darter(SculptProps s) {
      s.bone("body", "root", v(0, 12, 0));
      s.box(-2.8, 9.6, -3.4, 2.8, 14.8, 4.6, SHELL);
      s.box(-2, 14.2, -2.6, 2, 15.4, 3.8, SHELLP);
      s.box(-2.2, 8.8, -2, 2.2, 10, 3.6, SHELLP);
      s.bone("head", "body", v(0, 12.4, 4.6));
      s.box(-2, 10.6, 4.4, 2, 13.8, 7.4, SHELL);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 2.2 - 1.6, 10.8, 5, d * 2.2 + 1.6, 14.4, 8.6, EYE);
         s.shard(v(d * 1.1, 10.8, 7), v(d * .5, 9, 11), 1, HOOK);
      }
      String on = "body";
      for (int i = 0; i < 4; i++) {
         double z = -3 - i * 6;
         s.bone("tail" + i, on, v(0, 12, z));
         on = "tail" + i;
         s.box(-1.5 + i * .2, 10.8 + i * .2, z - 6.2, 1.5 - i * .2, 13.4 - i * .2, z + .2, i % 2 == 0 ? SHELLP : SHELL);
      }
      s.shard(v(0, 12, -26), v(0, 11, -36), 2, HOOK);
      for (int k = 0; k < 4; k++) {
         int d = k % 2 * 2 - 1;
         double z = k < 2 ? 2.4 : -1.4, back = k < 2 ? 1.6 : -5;
         s.bone((k < 2 ? "wing" : "hind") + side(d), "body", v(d * 2, 14.4, z));
         s.bar(v(d * 2, 14.4, z), v(d * 15, 15, z + back * .6), v(0, 0, 1), 4.6, .5, GLASS);
         s.bar(v(d * 12, 14.9, z + back * .5), v(d * 26, 15.6, z + back), v(0, 0, 1), 6, .5, GLASS);
         s.limb(v(d * 2, 14.6, z + 1.8), v(d * 26, 15.8, z + back + 2.4), .8, VEIN);
         s.box(d * 23 - 1.4, 15.4, z + back + .6, d * 23 + 1.4, 16.2, z + back + 2.6, VEIN);
         for (int i = 0; i < 4; i++) {
            s.box(d * (6 + i * 5) - .25, 14.5 + i * .2, z + back * (.2 + i * .2) - 2.4, d * (6 + i * 5) + .25, 15.4 + i * .2, z + back * (.2 + i * .2) + 2.2, VEIN);
         }
      }
      for (int i = 0; i < 6; i++) {
         int d = i % 2 * 2 - 1;
         s.limb(v(d * 1.6, 9.4, 3 - i / 2 * 2), v(d * 3.4, 5.6, 5 - i / 2 * 2.4), .6, VEIN);
      }
   }

   // ---------------------------------------------------------------- the Double

   private static double[] p(boolean low, double x, double y, double z) {
      return low ? v(x, -y, -z) : v(x, y, z);
   }

   private static void block(SculptProps s, boolean low, double x0, double y0, double z0, double x1, double y1, double z1, Mat m) {
      if (low) {
         s.box(x0, -y1, -z1, x1, -y0, -z0, m);
      } else {
         s.box(x0, y0, z0, x1, y1, z1, m);
      }
   }

   /** A crowned figure down to the waist, and at the waist itself again: the lower half is the upper one, turned over about x. 51 high. */
   private static void two(SculptProps s) {
      s.bone("all", "root", v(0, 0, 0));
      s.disc(v(0, 0, 0), v(0, 1, 0), 11, 2.2, 12, CROWN);
      for (int half = 0; half < 2; half++) {
         boolean low = half == 1;
         String n = low ? "2" : "";
         Mat a = low ? NIGHT : CLOAK, b = low ? NIGHTS : CLOAKS, face = low ? FACED : FACE;
         s.bone("skirt" + n, "all", v(0, 0, 0));
         for (int i = 0; i < 14; i++) {
            double q = Math.PI * i / 7, c = Math.cos(q), w = Math.sin(q);
            s.bar(p(low, c * 10.6, .4, w * 9), p(low, c * 6, 20, w * 4.6), low ? v(-w, 0, -c) : v(-w, 0, c), 5.4, 1.2, i % 2 == 0 ? a : b);
         }
         s.bone("chest" + n, "skirt" + n, p(low, 0, 18, 0));
         s.bar(p(low, 0, 17, 0), p(low, 0, 37, 0), v(1, 0, 0), 12, 7.4, a);
         s.bar(p(low, 0, 30, 0), p(low, 0, 38, 0), v(1, 0, 0), 19, 8.4, b);
         // diamonds down its front, as on a card
         for (int i = 0; i < 4; i++) {
            s.bar(p(low, 0, 15 + i * 6, 4.2), p(low, 0, 19.2 + i * 6, 4.4), v(1, 0, 0), 3, 1, DIAMOND);
            s.bar(p(low, 0, 16.2 + i * 6, 4.2), p(low, 0, 18 + i * 6, 4.4), v(1, 0, 0), 4.6, 1, DIAMOND);
         }
         for (int d = -1; d <= 1; d += 2) {
            s.bar(p(low, d * 6, 37, 3.4), p(low, d * 2.4, 16, 5), v(1, 0, 0), 2.2, 1, CROWN);
            s.shard(p(low, d * 8, 37, 0), p(low, d * 15, 43, -2), 4, b);
         }
         s.bone("head" + n, "chest" + n, p(low, 0, 38, 0));
         block(s, low, -3.6, 38, -3.4, 3.6, 46.4, 3.4, face);
         block(s, low, -4.4, 38, -4.2, 4.4, 47, -1, b);
         for (int d = -1; d <= 1; d += 2) {
            block(s, low, d * 4.1 - .8, 34, -3.4, d * 4.1 + .8, 46.6, 1.4, b);
            block(s, low, d * 1.7 - .8, 42.2, 3.2, d * 1.7 + .8, 43, 3.8, EYE);
         }
         block(s, low, -.5, 40.6, 3.2, .5, 42.6, 4.1, face);
         block(s, low, -4.6, 46.2, -4.4, 4.6, 48, 4.2, CROWN);
         for (int i = 0; i < 9; i++) {
            double q = Math.PI * 2 * i / 9, c = Math.cos(q), w = Math.sin(q);
            s.shard(p(low, c * 4.2, 47.4, w * 4), p(low, c * 5.4, 52.6 + i % 2 * 1.6, w * 5.2), 1.7, CROWN);
         }
         for (int d = -1; d <= 1; d += 2) {
            String arm = side(d) + n;
            s.bone("arm" + arm, "chest" + n, p(low, d * 8.4, 35, 0));
            s.limb(p(low, d * 8.4, 35.6, 0), p(low, d * 11.4, 25, 1), 4.6, a);
            s.bone("fore" + arm, "arm" + arm, p(low, d * 11.4, 25.6, 1));
            s.limb(p(low, d * 11.4, 26, 1), p(low, d * 11, 15.6, 3), 3.8, b);
            s.bar(p(low, d * 11.4, 22, 1.4), p(low, d * 11.6, 13, -.6), v(1, 0, 0), 2.4, 5, a);
            block(s, low, d * 11 - 1.6, 13, 1.4, d * 11 + 1.6, 16.2, 4.6, face);
         }
         // the long blade, in its right hand; it lies level, forward
         s.bone("blade" + n, "foreR" + n, p(low, -11, 14.6, 3));
         s.limb(p(low, -11, 14.6, -6), p(low, -11, 14.6, 9), 1.5, b);
         s.bar(p(low, -14.4, 14.6, 9), p(low, -7.6, 14.6, 9), v(0, 0, 1), 1.6, 1.6, CROWN);
         s.bar(p(low, -11, 14.6, 9), p(low, -11, 14.6, 40), v(0, 1, 0), 3.2, .8, BLADE);
         s.shard(p(low, -11, 14.6, 38), p(low, -11, 14.6, 50), 2.8, BLADE);
      }
   }
}
