package com.sololeveling;

/**
 * The figures of gate s6: Thole and those he beat. All stand on the bones of {@link GateS6Rig}, arms hanging, and are 41
 * units high before their scale; what they hold points up out of the hand. The Beaten are clothes with nobody in them, and
 * each has one cut across the body that shines.
 */
final class GateS6Bodies {
   static final Sculpt.Mat INK = cloth(0x23252f, 0x1c1e27, 0x2c2f3a), INKD = cloth(0x15161d, 0x101116, 0x1b1d26), IVORY = cloth(0xd8cdb6, 0xcbbfa7, 0xe4dac5), WRAP = cloth(0xb9ab92, 0xa99b82, 0xc8bba3),
      FACE = cloth(0xb88f72, 0xab8367, 0xc49b7e), WHITE = cloth(0xe2e0dc, 0xd2d0cc, 0xf0eeea), VOID = cloth(0x08080c, 0x0b0b10, 0x060608), GRIP = cloth(0x2b2422, 0x231d1b, 0x332b28), STRAW = cloth(0xb8a273, 0xa89264, 0xc7b284),
      LEATHER = Sculpt.LEATHER, GREY = cloth(0x5d5f66, 0x52545b, 0x696b73), TEAL = cloth(0x2f625a, 0x28554e, 0x386f66), PLUM = cloth(0x5a2f4b, 0x4d2740, 0x673857), BONE = cloth(0xcfc3a8, 0xbfb398, 0xddd2ba), RUSSET = cloth(0x7a4630, 0x6b3c28, 0x885238),
      PALE = Sculpt.mat(Sculpt.METAL, 0, 1, 0xc4c8cc, 0xb4b9be, 0xd6d9dc), DARK = Sculpt.mat(Sculpt.METAL, 0, .9, 0x6f747e, 0x626771, 0x7e838d), RUST = Sculpt.mat(Sculpt.METAL, 0, .4, 0x7d5a45, 0x6b4c3a, 0x8f6a52),
      BRASS = Sculpt.mat(Sculpt.METAL, 0, .8, 0xa88448, 0x98763e, 0xbb9656), NIGHT = Sculpt.mat(Sculpt.METAL, 0, 1, 0x1a1c26, 0x12131b, 0x242735), EDGE = Sculpt.mat(Sculpt.GLOW, 3, 0, 0xfff6e0), WOUND = Sculpt.mat(Sculpt.GLOW, 6, 0, 0xffe9b0),
      LOOK = Sculpt.mat(Sculpt.GLOW, 2, 0, 0xe8dcc0), STRAWHAT = Sculpt.mat(Sculpt.PLANK, 0, .1, 0xc2a868, 0xb29858, 0xd0b878);
   /** One cloth for each land. */
   static final Sculpt.Mat[] KNOT = {cloth(0xc23a2a, 0xac3022, 0xd24a38), cloth(0x34507a, 0x2b4468, 0x40608e), cloth(0xd09a3a, 0xbd8a30, 0xe0ac4c), cloth(0x3e7a70, 0x346a61, 0x4a8c80), cloth(0x6e3a5c, 0x5e304e, 0x80486c), cloth(0xd6c8ac, 0xc6b89c, 0xe2d6bc)};
   static final double[] X = {1, 0, 0}, Y = {0, 1, 0}, Z = {0, 0, 1};

   private GateS6Bodies() {
   }

   private static Sculpt.Mat cloth(int... hex) {
      return Sculpt.mat(Sculpt.CLOTH, 0, .08, hex);
   }

   static double[] v(double x, double y, double z) {
      return new double[] {x, y, z};
   }

   static double h(int a, int b, int c) {
      return Sculpt.hash(a, b, c);
   }

   /** The skeleton, without anything on it. */
   private static void bones(Sculpt s) {
      s.bone("body", "root", v(0, 20, 0));
      s.bone("chest", "body", v(0, 23, 0));
      s.bone("head", "chest", v(0, 33, 0));
      for (int q = -1; q <= 1; q += 2) {
         String l = q > 0 ? "L" : "R";
         s.bone("arm" + l, "chest", v(q * 6, 32, 0));
         s.bone("fore" + l, "arm" + l, v(q * 6, 24.4, 0));
         s.bone("hand" + l, "fore" + l, v(q * 6, 17.2, 0));
         s.bone("leg" + l, "body", v(q * 2, 20, 0));
         s.bone("shin" + l, "leg" + l, v(q * 2, 10.7, 0));
         s.bone("foot" + l, "shin" + l, v(q * 2, 1.6, 0));
      }
   }

   /** Legs in one cloth and shins in another, bound with cords. */
   private static void legs(Sculpt s, Sculpt.Mat thigh, Sculpt.Mat shin, Sculpt.Mat cord, double fat) {
      for (int q = -1; q <= 1; q += 2) {
         String l = q > 0 ? "L" : "R";
         s.bone("leg" + l, null, null);
         s.bar(v(q * 2.1, 21, 0), v(q * 2.1, 10.2, 0), X, 3.7 * fat, 4.1 * fat, thigh);
         s.bone("shin" + l, null, null);
         s.bar(v(q * 2, 11.2, 0), v(q * 2, 1.6, 0), X, 2.8 * fat, 3 * fat, shin);
         s.box(q * 2 - 1.7 * fat, 9.8, -1.9 * fat, q * 2 + 1.7 * fat, 11.4, 1.9 * fat, thigh);
         for (int k = 0; k < 3; k++) {
            s.box(q * 2 - 1.55 * fat, 7.8 - k * 2.4, -1.65 * fat, q * 2 + 1.55 * fat, 8.5 - k * 2.4, 1.65 * fat, cord);
         }
         s.bone("foot" + l, null, null);
         s.box(q * 2 - 1.5, 0, -1.9, q * 2 + 1.5, 2.3, 3.4, GRIP);
         s.box(q * 2 - 1.2, 0, 3.2, q * 2 + 1.2, 1.4, 4.4, GRIP);
      }
   }

   private static void arms(Sculpt s, Sculpt.Mat sleeve, Sculpt.Mat cuff, Sculpt.Mat hand, double fat) {
      for (int q = -1; q <= 1; q += 2) {
         String l = q > 0 ? "L" : "R";
         arm(s, l, q, sleeve, cuff, hand, fat);
      }
   }

   private static void arm(Sculpt s, String l, int q, Sculpt.Mat sleeve, Sculpt.Mat cuff, Sculpt.Mat hand, double fat) {
      s.bone("arm" + l, null, null);
      s.box(q * 6 - 1.7 * fat, 30, -1.9 * fat, q * 6 + 1.7 * fat, 33.6, 1.9 * fat, sleeve);
      s.bar(v(q * 6, 32, 0), v(q * 6, 23.6, 0), X, 2.9 * fat, 3.1 * fat, sleeve);
      s.bone("fore" + l, null, null);
      s.bar(v(q * 6, 24.8, 0), v(q * 6, 18.6, 0), X, 2.6 * fat, 2.8 * fat, sleeve);
      s.bar(v(q * 6, 20.4, 0), v(q * 6, 18.4, 0), X, 3.1 * fat, 3.3 * fat, cuff);
      s.bone("hand" + l, null, null);
      s.box(q * 6 - 1.2, 15.8, -1.4, q * 6 + 1.2, 18.6, 1.4, hand);
   }

   /** The blow that beat them: a thin light, and the broad one it becomes while they stand open. */
   private static void wound(Sculpt s, double x0, double y0, double x1, double y1, double z) {
      s.bone("wound", "chest", v(0, 28, z));
      s.bar(v(x0, y0, z), v(x1, y1, z), X, .7, .5, WOUND);
      s.bone("flare", "chest", v(0, 28, z));
      double[] a = v(x0, y0, z + .15), b = v(x1, y1, z + .15);
      s.bar(Sculpt.mix(a, b, -.06), Sculpt.mix(a, b, 1.06), X, 1.7, .6, WOUND);
      for (int i = 0; i < 5; i++) {
         double[] p = Sculpt.mix(a, b, .12 + i * .19);
         s.bar(p, v(p[0] + (i % 2 == 0 ? 1.8 : -1.8), p[1] + 1 + h(i, 3, 8) * 1.6, p[2] + .1), X, .5, .4, WOUND);
      }
   }

   /** A skirt of strips round the hips, a bone each, so that they can be blown about. */
   private static void skirt(Sculpt s, int many, double from, double to, double y, double wide, double deep, double strip, double flare, double from0, double to0, Sculpt.Mat a, Sculpt.Mat b, Sculpt.Mat hem) {
      for (int i = 0; i < many; i++) {
         double t = Math.toRadians(from0 + (to0 - from0) * i / Math.max(1, many - 1)), x = Math.sin(t), z = Math.cos(t), l = from - to - 2.2 * h(i, 1, many);
         double[] p = v(x * wide, y, z * deep), q = v(x * wide * flare, y - l, z * deep * flare), side = v(z, 0, -x);
         s.bone("tail" + i, "body", p);
         s.bar(p, q, side, strip, .7, i % 3 == 1 ? b : a);
         if (hem != null) {
            s.bar(Sculpt.mix(p, q, .9), Sculpt.mix(p, q, 1.01), side, strip + .1, .85, hem);
         }
      }
   }

   // ---------------------------------------------------------------- what they hold, blade up out of the hand

   /** A sword in a hand: guard at 1.6 above it, its edge across x. */
   private static void sword(Sculpt s, String bone, String hand, int q, double length, double wide, double guard, double hilt, Sculpt.Mat steel, Sculpt.Mat metal, Sculpt.Mat grip, Sculpt.Mat knot) {
      double x = q * 6, y = 17.2;
      s.bone(bone, hand, v(x, y, 0));
      s.bar(v(x, y - hilt, 0), v(x, y + 1.8, 0), X, 1.1, 1.2, grip);
      s.disc(v(x, y - hilt - .5, 0), Z, 1.05, 1.2, 3, metal);
      if (guard > 0) {
         s.bar(v(x - guard, y + 1.9, 0), v(x + guard, y + 1.9, 0), Z, 1.2, 1.1, metal);
      }
      s.bar(v(x, y + 2, 0), v(x, y + 2 + length * .9, 0), X, wide, .7, steel);
      s.bar(v(x, y + 2, 0), v(x, y + 2 + length * .7, 0), X, wide * .3, .95, DARK);
      s.bar(v(x, y + 2 + length * .88, 0), v(x, y + 2 + length, 0), X, wide * .55, .6, steel);
      if (knot != null) {
         double[] a = v(x, y - hilt, 0);
         for (int i = 0; i < 2; i++) {
            double[] b = v(a[0] + .7 * (i == 0 ? 1 : -1), a[1] - 2.6, a[2] - 1.1);
            s.bar(a, b, X, 1.2 - i * .3, .3, knot);
            a = Sculpt.mix(a, b, .92);
         }
      }
   }

   // ---------------------------------------------------------------- the Beaten

   static void novice(Sculpt s, double size) {
      s.at(0, 0, 0, 0, size);
      bones(s);
      legs(s, STRAW, WRAP, GRIP, 1.1);
      s.bone("body", null, null);
      s.bar(v(0, 18.6, 0), v(0, 25, 0), X, 7.4, 5, STRAW);
      s.box(-4.1, 21.4, -2.9, 4.1, 23.2, 2.9, GRIP);
      s.bar(v(-1.6, 22, 3), v(-2.4, 14.6, 3.8), X, 1.5, .5, GRIP);
      skirt(s, 6, 20, 13.6, 20.4, 3.6, 2.6, 4, 1.2, 30, 330, STRAW, WRAP, null);
      s.bone("chest", null, null);
      s.bar(v(0, 24, 0), v(0, 33.4, 0), X, 9, 5.4, STRAW);
      s.bar(v(-3.4, 33.4, 2.6), v(2, 23.6, 3), X, 2, .7, WRAP);
      s.bar(v(3.4, 33.4, 2.5), v(-1.6, 24, 2.9), X, 2, .6, IVORY);
      wound(s, 3.8, 32, -3.6, 25, 3.4);
      // a hood with nobody in it
      s.bone("head", null, null);
      s.box(-2.2, 33.4, -1.6, 2.2, 40, 2.1, VOID);
      s.bar(v(0, 32.6, -.6), v(0, 41, -1), X, 5.8, 4.8, STRAW);
      s.bar(v(-2.7, 33, 1.7), v(-2, 41, 1.3), Z, 2.2, 1.1, STRAW);
      s.bar(v(2.7, 33, 1.7), v(2, 41, 1.3), Z, 2.2, 1.1, STRAW);
      s.box(-2.4, 39.8, -2, 2.4, 41.6, 2.6, STRAW);
      s.bar(v(0, 41, -1.6), v(0, 38.6, -5), X, 3, 2, STRAW);
      s.box(-4, 32, -2.6, 4, 34, 2.9, WRAP);
      arms(s, STRAW, WRAP, WRAP, 1);
      sword(s, "w_long", "handR", -1, 19, 1.9, 3.4, 4, DARK, BRASS, GRIP, KNOT[5]);
   }

   static void magpie(Sculpt s, double size) {
      s.at(0, 0, 0, 0, size);
      bones(s);
      legs(s, INKD, INK, BONE, .9);
      s.bone("body", null, null);
      s.bar(v(0, 18.8, 0), v(0, 25, 0), X, 6.4, 4.4, INK);
      s.box(-3.5, 21.6, -2.6, 3.5, 22.8, 2.6, KNOT[0]);
      s.bone("chest", null, null);
      s.bar(v(0, 24, 0), v(0, 33, 0), X, 7.8, 4.8, INKD);
      for (int i = 0; i < 9; i++) {
         // buttons that were somebody else's
         s.box(-.7 + (i % 2) * 1.6, 24.4 + i * .95, 2.3, .1 + (i % 2) * 1.6, 25.1 + i * .95, 2.9, i % 3 == 0 ? BRASS : i % 3 == 1 ? PALE : KNOT[i % 6]);
      }
      wound(s, -3.6, 31.6, 3.4, 26, 3);
      // the cloak: feathers of black and white cloth in three rows
      for (int row = 0; row < 3; row++) {
         for (int i = 0; i < 7; i++) {
            double t = Math.toRadians(100 + 160 * i / 6.0), x = Math.sin(t), z = Math.cos(t);
            double y = 33 - row * 4.6, r = 1 + row * .16;
            if (row == 0) {
               s.bone("chest", null, null);
            } else {
               s.bone("tail" + ((row - 1) * 7 + i), "chest", v(x * 4.6 * r, y, z * 3.6 * r));
            }
            s.bar(v(x * 4.6 * r, y, z * 3.6 * r), v(x * 6.4 * r, y - (row == 2 ? 11 : 7), z * 5.4 * r), v(z, 0, -x), 2.9, .6, (i + row) % 3 == 1 ? BONE : INKD);
         }
      }
      s.bone("head", null, null);
      s.box(-2, 33.4, -1.6, 2, 39.4, 1.8, VOID);
      s.bar(v(0, 32.6, -.8), v(0, 40.2, -.8), X, 5.2, 4.4, INKD);
      s.bar(v(-2.4, 33, 1.4), v(-1.6, 40, 1.8), Z, 1.8, .9, INKD);
      s.bar(v(2.4, 33, 1.4), v(1.6, 40, 1.8), Z, 1.8, .9, INKD);
      // the point of the hood, like a beak
      s.bar(v(0, 40, 0), v(0, 38.4, 5.2), X, 3.2, 1.7, INKD);
      s.bar(v(0, 39.2, 3.6), v(0, 36.6, 7), X, 1.6, 1.3, GRIP);
      s.bar(v(0, 40.4, -1), v(-1.4, 43.6, -5.4), X, 1.1, .4, BONE);
      s.bar(v(.6, 40.4, -1), v(1.2, 42.6, -6), X, 1.1, .4, INKD);
      arms(s, INK, BONE, WRAP, .85);
      sword(s, "w_twinR", "handR", -1, 13, 1.8, 1.8, 3, PALE, BRASS, GRIP, KNOT[1]);
      sword(s, "w_twinL", "handL", 1, 13, 1.8, 1.8, 3, PALE, BRASS, GRIP, KNOT[0]);
   }

   static void lender(Sculpt s, double size) {
      s.at(0, 0, 0, 0, size);
      bones(s);
      legs(s, INKD, GREY, GRIP, 1);
      s.bone("body", null, null);
      s.bar(v(0, 18.6, 0), v(0, 25, 0), X, 7, 4.8, GREY);
      s.box(-3.9, 21.4, -2.8, 3.9, 22.8, 2.9, LEATHER);
      skirt(s, 9, 21, 5, 21, 3.7, 2.7, 3.4, 1.55, 24, 336, GREY, INK, LEATHER);
      s.bone("chest", null, null);
      s.bar(v(0, 24, 0), v(0, 33.4, 0), X, 9, 5.2, GREY);
      s.bar(v(-1.6, 33, 2.6), v(-.8, 23.6, 2.9), X, 2.4, .6, INK);
      wound(s, -3.8, 26, 3.8, 30, 3.2);
      // straps with loops for swords, all of them empty
      for (int q = -1; q <= 1; q += 2) {
         s.bar(v(q * 4.2, 33.4, 2.6), v(-q * 3.4, 23, 3), X, 1.3, .8, LEATHER);
         s.bar(v(q * 4.2, 33.4, -2.6), v(-q * 3.8, 23, -3), X, 1.3, .8, LEATHER);
         for (int i = 0; i < 4; i++) {
            double y = 31.6 - i * 2.5, x = q * (3.8 - i * 1.9);
            s.ring(v(x, y, -3.7), X, 1.1, .5, .8, 5, i % 2 == 0 ? BRASS : LEATHER, 0);
         }
      }
      s.box(-5.2, 32.4, -3.4, 5.2, 34, 3.2, LEATHER);
      s.bone("head", null, null);
      s.box(-2, 33.8, -1.8, 2, 38.6, 1.9, VOID);
      s.bar(v(0, 33, -1), v(0, 39, -1.2), X, 5, 3.6, GREY);
      s.bar(v(-2.6, 33, .8), v(-2.3, 38.4, .6), Z, 3, .9, GREY);
      s.bar(v(2.6, 33, .8), v(2.3, 38.4, .6), Z, 3, .9, GREY);
      s.box(-1.9, 33.6, 1.5, 1.9, 36, 2.6, LEATHER);
      // a flat cap, pulled down
      s.disc(v(0, 39, .2), v(0, 1, .12), 3.9, 1.6, 6, INK);
      s.bar(v(0, 38.8, 2.4), v(0, 38, 5), X, 4.6, .7, INK);
      arms(s, GREY, LEATHER, WRAP, 1);
      sword(s, "w_long", "handR", -1, 19, 2, 3.4, 4, RUST, DARK, GRIP, KNOT[2]);
   }

   static void answerer(Sculpt s, double size) {
      s.at(0, 0, 0, 0, size);
      bones(s);
      legs(s, RUSSET, LEATHER, DARK, 1.05);
      s.bone("body", null, null);
      s.bar(v(0, 18.4, 0), v(0, 25, 0), X, 8, 5.4, TEAL);
      s.box(-4.4, 21.2, -3, 4.4, 22.8, 3.1, LEATHER);
      skirt(s, 8, 20.6, 12, 20.6, 4, 2.8, 3.7, 1.25, 0, 315, TEAL, BONE, LEATHER);
      s.bone("chest", null, null);
      s.bar(v(0, 23.6, 0), v(0, 33.6, 0), X, 9.8, 6, TEAL);
      for (int i = 0; i < 5; i++) {
         // quilted
         s.box(-4.4 + i * 1.9, 24, 2.8, -3.6 + i * 1.9, 33, 3.3, i % 2 == 0 ? BONE : TEAL);
      }
      wound(s, 4, 30.6, -4, 27.4, 3.6);
      s.box(-3.2, 32.8, -2.8, 3.2, 35, 3, TEAL);
      s.bone("head", null, null);
      s.box(-2.1, 33.8, -1.9, 2.1, 39, 1.9, VOID);
      s.bar(v(0, 33.4, -1.1), v(0, 39, -1.1), X, 5, 3.4, DARK);
      s.box(-2.6, 33.6, .2, -1.8, 38.6, 2, DARK);
      s.box(1.8, 33.6, .2, 2.6, 38.6, 2, DARK);
      // a kettle hat
      s.disc(v(0, 38.6, .2), v(0, 1, .06), 5, .8, 8, DARK);
      s.disc(v(0, 40, .1), v(0, 1, .06), 3, 2.6, 6, DARK);
      s.disc(v(0, 41.6, .1), v(0, 1, .06), 1.7, 1, 4, DARK);
      s.bar(v(0, 41.8, 2.6), v(0, 41.8, -2.6), X, .7, 1, BRASS);
      arms(s, TEAL, LEATHER, WRAP, 1.05);
      sword(s, "w_long", "handR", -1, 18, 2.2, 3.2, 4, PALE, BRASS, GRIP, KNOT[3]);
      s.bone("w_shield", "handL", v(6, 17.2, 0));
      // held before the fist: its face looks along +z when the fist is upright
      s.disc(v(6, 18, 2.4), Z, 5.2, .9, 8, LEATHER);
      s.ring(v(6, 18, 2.7), Z, 5, .9, 1, 14, BRASS, 0);
      s.disc(v(6, 18, 3.2), Z, 1.9, 1.4, 5, DARK);
      s.disc(v(6, 18, 4), Z, .9, 1, 4, BRASS);
      s.box(5.3, 16, 1, 6.7, 20, 2.2, LEATHER);
   }

   static void sunderer(Sculpt s, double size) {
      s.at(0, 0, 0, 0, size);
      bones(s);
      legs(s, INKD, DARK, LEATHER, 1.35);
      s.bone("body", null, null);
      s.bar(v(0, 18, 0), v(0, 25.4, 0), X, 9.6, 6.6, DARK);
      s.box(-5.2, 20.8, -3.7, 5.2, 23, 3.8, LEATHER);
      s.disc(v(0, 21.9, 4), Z, 1.8, .9, 5, BRASS);
      skirt(s, 9, 21, 9, 20.8, 4.8, 3.5, 3.6, 1.3, 20, 340, PLUM, INKD, BRASS);
      s.bone("chest", null, null);
      s.bar(v(0, 24, .2), v(0, 34, 0), X, 12.4, 7.6, DARK);
      s.bar(v(0, 33.6, 3.6), v(0, 25, 4.2), X, 8.4, .9, DARK);
      for (int row = 0; row < 4; row++) {
         for (int i = 0; i < 6; i++) {
            s.box(-4.6 + i * 1.55 + (row % 2) * .4, 25.4 + row * 1.9, 4.2 - row * .1, -3.3 + i * 1.55 + (row % 2) * .4, 27.6 + row * 1.9, 4.9 - row * .1, (i + row) % 4 == 0 ? RUST : DARK);
         }
      }
      wound(s, -5, 33, 5, 25, 5.2);
      for (int i = 0; i < 6; i++) {
         s.bone("tail" + (9 + i), "chest", v(-5 + i * 2, 33.6, -4));
         s.bar(v(-5 + i * 2, 34, -3.9), v(-7.6 + i * 3.1, 11 + 2.6 * h(i, 4, 4), -7.4 - 1.4 * (i & 1)), X, 2.9, .8, i % 3 == 1 ? INKD : PLUM);
      }
      s.bone("chest", null, null);
      for (int q = -1; q <= 1; q += 2) {
         s.disc(v(q * 7.2, 33.8, 0), v(q * .7, 1, 0), 3.8, 1.8, 6, PLUM);
         s.disc(v(q * 7.6, 32.8, 0), v(q * .9, 1, 0), 4, 1.2, 6, DARK);
      }
      s.bone("head", null, null);
      // a bucket with a slit, and behind the slit nothing
      s.box(-2.9, 33.6, -2.9, 2.9, 41, 2.9, DARK);
      s.box(-3.1, 40.2, -3.1, 3.1, 41.4, 3.1, RUST);
      s.box(-2.4, 37.6, 2.5, 2.4, 38.5, 3.2, VOID);
      s.box(-.5, 34, 2.7, .5, 41, 3.4, BRASS);
      for (int i = 0; i < 6; i++) {
         s.box(-2.2 + (i % 3) * .8, 34.6 + (i / 3) * 1.2, 2.8, -1.8 + (i % 3) * .8, 35.2 + (i / 3) * 1.2, 3.1, VOID);
      }
      s.bar(v(0, 41, -1), v(.6, 44.6, -4.4), X, 1.6, .7, PLUM);
      arms(s, DARK, BRASS, WRAP, 1.45);
      sword(s, "w_great", "handR", -1, 34, 3.6, 5.6, 8.6, RUST, DARK, GRIP, KNOT[4]);
   }

   static void quick(Sculpt s, double size) {
      s.at(0, 0, 0, 0, size);
      bones(s);
      legs(s, INK, WRAP, INKD, 1);
      s.bone("body", null, null);
      s.bar(v(0, 18.6, 0), v(0, 25, 0), X, 6.8, 4.6, BONE);
      s.box(-3.8, 21, -2.7, 3.8, 23.4, 2.8, INK);
      skirt(s, 9, 21, 5.4, 21, 3.7, 2.7, 3.6, 1.7, 26, 334, BONE, IVORY, INK);
      s.bone("chest", null, null);
      s.bar(v(0, 24, 0), v(0, 33.4, 0), X, 8.8, 5, BONE);
      s.bar(v(2.8, 33.4, 2.5), v(-1.4, 23.8, 2.8), X, 2.6, .6, INK);
      s.bar(v(-2.8, 33.4, 2.6), v(1.2, 23.8, 2.9), X, 2.4, .6, IVORY);
      wound(s, -4, 25.4, 4, 31.4, 3.2);
      s.bone("head", null, null);
      s.box(-1.9, 33.6, -1.8, 1.9, 38.6, 1.8, VOID);
      s.bar(v(0, 33, -.9), v(0, 38.8, -.9), X, 4.6, 3, INK);
      s.box(-2.3, 33, -1, 2.3, 35.2, 2.2, INK);
      // the hat: wider than he is
      for (int i = 0; i < 4; i++) {
         s.disc(v(0, 38.4 + i * 1.05, .2 + i * .04), v(0, 1, .1), 9.6 - i * 2.5, .85, 10, i % 2 == 0 ? STRAWHAT : STRAW);
      }
      s.disc(v(0, 42.6, .4), v(0, 1, .1), 1.2, .9, 4, INK);
      for (int q = -1; q <= 1; q += 2) {
         s.bar(v(q * 2.4, 38.2, .6), v(q * .5, 32.8, 2.8), Z, .4, .4, KNOT[0]);
      }
      s.bone("ribbon", "head", v(0, 38, -8.6));
      s.bar(v(-1, 38.2, -8.4), v(-1.6, 30, -10.4), X, 1, .3, KNOT[0]);
      s.bar(v(1, 38.2, -8.4), v(1.4, 31.6, -10.8), X, 1, .3, KNOT[0]);
      arms(s, BONE, INK, WRAP, 1.05);
      for (int q = -1; q <= 1; q += 2) {
         s.bone("fore" + (q > 0 ? "L" : "R"), null, null);
         s.bar(v(q * 6, 24, -.6), v(q * 6, 19.6, -1.8), X, 3.4, 4.4, BONE);
      }
      sword(s, "w_quick", "handR", -1, 22, 1.5, 1.7, 4.6, PALE, BRASS, INK, null);
      s.bone("w_sheath", "handL", v(6, 17.2, 0));
      // the sheath's mouth is in the fist; it is held along the blade
      s.bar(v(6, 15.4, 0), v(6, 40.6, 0), X, 2.2, 1.5, INKD);
      for (int i = 0; i < 3; i++) {
         s.bar(v(6, 18.6 + i * 8, 0), v(6, 19.6 + i * 8, 0), X, 2.6, 1.9, BRASS);
      }
   }

   // ---------------------------------------------------------------- Aurec Thole

   static void thole(Sculpt s, double size) {
      s.at(0, 0, 0, 0, size);
      bones(s);
      legs(s, INKD, WRAP, INKD, 1);
      s.bone("body", null, null);
      s.bar(v(0, 18.6, 0), v(0, 25, 0), X, 7, 4.6, INK);
      s.box(-4, 20.4, -2.9, 4, 23, 3.1, KNOT[0]);
      s.box(-4.2, 21.3, -3, 4.2, 22, 3.3, GRIP);
      s.bone("sash", "body", v(3, 21, 3));
      s.bar(v(2.6, 21.4, 3.2), v(3.8, 12.4, 3.9), X, 1.8, .5, KNOT[0]);
      s.bar(v(3.4, 21.4, 3.3), v(5.4, 14.6, 3.8), X, 1.5, .5, KNOT[0]);
      // the two long tails of the coat, split to the hip
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * (.6 + 1.8 * i / 8 - .5) + Math.PI * .5, x = Math.sin(a), z = Math.cos(a), l = 14.6 + 2.6 * h(i, 1, 1);
         double[] p = v(x * 3.9, 21.2, z * 2.8 - .2), q = v(x * 5.4, 21.2 - l * .55, z * 4.2 - .5), t = v(x * 6.6, 21.2 - l, z * 5.4 - .8), side = v(z, 0, -x);
         s.bone("tail" + i, "body", p);
         s.bar(p, q, side, 3.5, .8, i % 3 == 1 ? INKD : INK);
         s.bone("end" + i, "tail" + i, q);
         s.bar(Sculpt.mix(p, q, .94), t, side, 3.3, .7, i % 3 == 1 ? INKD : INK);
         s.bar(Sculpt.mix(q, t, .86), t, side, 3.4, .85, IVORY);
      }
      s.bone("chest", null, null);
      s.bar(v(0, 23.6, 0), v(0, 33.6, .2), X, 9.6, 5.2, INK);
      s.bar(v(-1.9, 33, 2.4), v(-.4, 22, 3), X, 2.4, .7, IVORY);
      s.bar(v(1.9, 33, 2.4), v(.5, 22, 3), X, 2.4, .8, INKD);
      for (int i = 0; i < 5; i++) {
         s.box(2.2, 24.4 + i * 1.7, 2.9, 2.9, 25.1 + i * 1.7, 3.4, BRASS);
      }
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * (.36 + 1.28 * i / 5), x = Math.sin(a), z = Math.cos(a);
         s.bar(v(x * 3, 32.6, z * 2.4), v(x * 4.4, 37.4 + (i == 2 || i == 3 ? 1 : 0), z * 3.8), v(z, 0, -x), 3, .7, i % 2 == 0 ? INK : INKD);
      }
      // the last cut of all: seen only at the end
      s.bone("wound", "chest", v(0, 28, 3.4));
      s.bar(v(-4.4, 25.4, 3.5), v(4.2, 32, 3.5), X, 1, .6, WOUND);
      s.bone("head", null, null);
      s.box(-1.4, 32.6, -1.2, 1.4, 35, 1.4, FACE);
      s.box(-2.5, 34.4, -2.4, 2.5, 40.4, 2.4, FACE);
      s.box(-2.1, 34, .6, 2.1, 36, 2.8, WHITE);
      s.box(-1.7, 33, 1.4, 1.7, 34.4, 2.6, WHITE);
      s.box(-.5, 36.6, 2.2, .5, 38.2, 3.1, FACE);
      for (int q = -1; q <= 1; q += 2) {
         s.box(q * 1.45 - .75, 38.4, 2.2, q * 1.45 + .75, 39, 2.75, WHITE);
         s.box(q * 1.45 - .55, 37.6, 2.3, q * 1.45 + .55, 38.1, 2.62, LOOK);
      }
      s.box(-2.8, 39.8, -2.8, 2.8, 41.6, 2.3, WHITE);
      s.box(-2.9, 35.6, -2.9, 2.9, 40.4, -.6, WHITE);
      s.bar(v(-2.7, 40.6, 1.6), v(-2.9, 35.4, 1.9), Z, 1.6, .6, WHITE);
      s.bar(v(1.6, 41.3, 2.2), v(3.2, 38.2, 2.7), Z, .7, 1.5, WHITE);
      s.limb(v(0, 40, -2.6), v(0, 40.4, -4.6), 2.2, GRIP);
      double[] p = v(0, 40.4, -4.4);
      for (int i = 0; i < 5; i++) {
         s.bone("hair" + i, i == 0 ? "head" : "hair" + (i - 1), p);
         double[] q = v(p[0] + (i & 1) * .5 - .2, p[1] - 3.3, p[2] - .9 + .3 * i);
         s.bar(p, q, X, 2.8 - .42 * i, 1.8 - .25 * i, WHITE);
         p = Sculpt.mix(p, q, .93);
      }
      // the mantle: a knot from the sword of everyone he beat, all on the left shoulder
      s.bone("mantle", "chest", v(5, 34, 0));
      s.box(3.2, 32.2, -3.4, 8, 34.6, 3.4, GRIP);
      s.disc(v(5.6, 34.8, 0), v(.25, 1, 0), 3.7, 1, 5, BRASS);
      for (int i = 0; i < 48; i++) {
         double a = -1.9 + 3.9 * h(i, 1, 5), lay = i % 3, r = 3.4 + .7 * lay, x = 5 + Math.cos(a) * r * .8, z = Math.sin(a) * r, l = 11 + 13 * h(i, 2, 5) - 2 * lay;
         double[] b = v(x, 34 - lay * .8, z), c = v(x + .9, 33.4 - l * .5, z * 1.25), d = v(x + 1.1, 33.4 - l, z * 1.36 + h(i, 4, 5) - .5), side = v(Math.sin(a), 0, -Math.cos(a));
         if (i < 4) {
            s.bone("knots" + i, "mantle", v(5.4, 33.6, (i - 1.5) * 2));
         } else {
            s.bone("knots" + (i % 4), null, null);
         }
         s.bar(b, c, side, 1.3, .4, KNOT[i * 7 % 6]);
         s.bar(c, d, side, 1.2, .4, KNOT[i * 7 % 6]);
         if (i % 4 == 0) {
            s.limb(d, v(d[0], d[1] - 1.2, d[2]), 1, BRASS);
         }
      }
      // the right arm is bound, the left is in its sleeve
      arm(s, "L", 1, INK, IVORY, FACE, 1);
      arm(s, "R", -1, WRAP, WRAP, FACE, .95);
      s.bone("armR", null, null);
      s.box(-7.9, 30.6, -2, -4.3, 34, 2, INK);
      for (int k = 0; k < 3; k++) {
         s.box(-7.6, 25.2 + k * 2, -1.65, -4.4, 26 + k * 2, 1.65, IVORY);
      }
      // his own, in its white sheath across the small of his back
      s.bone("sheath", "body", v(0, 21, -4));
      double[] a = v(10.4, 24, -3.8), b = v(-15, 14.4, -6.4);
      sheath(s, a, b);
      s.bone("ownhilt", "sheath", null);
      hilt(s, a, b);
      s.bone("w_sheathL", "handL", v(6, 17.2, 0));
      sheath(s, v(6, 15.6, 0), v(6, 43, 0));
      // what he may have in his hands
      sword(s, "w_long", "handR", -1, 23, 2.1, 3.8, 4.4, PALE, BRASS, GRIP, KNOT[1]);
      sword(s, "w_twinR", "handR", -1, 15, 1.9, 1.9, 3.2, PALE, BRASS, GRIP, KNOT[2]);
      sword(s, "w_twinL", "handL", 1, 15, 1.9, 1.9, 3.2, PALE, BRASS, GRIP, KNOT[2]);
      sword(s, "w_great", "handR", -1, 38, 3.6, 6.2, 9, DARK, BRASS, GRIP, KNOT[4]);
      sword(s, "w_needle", "handR", -1, 29, 1, 0, 3.8, PALE, BRASS, GRIP, KNOT[3]);
      s.disc(v(-6, 19.4, 0), Y, 2.4, 1.1, 6, BRASS);
      s.limb(v(-4, 19, 0), v(-4.6, 14.4, 0), .6, BRASS);
      s.bone("w_scab", "handR", v(-6, 17.2, 0));
      s.bar(v(-6, 14.4, 0), v(-6, 38, 0), X, 2.3, 1.6, LEATHER);
      s.bar(v(-6, 36.6, 0), v(-6, 38.6, 0), X, 2.7, 1.9, BRASS);
      s.bar(v(-6, 15, 0), v(-6, 16.2, 0), X, 2.7, 1.9, BRASS);
      own(s, "w_own", "handR", -6, 17.2);
   }

   /** From its mouth to its tip. */
   private static void sheath(Sculpt s, double[] a, double[] b) {
      double[] side = Math.abs(b[1] - a[1]) > Math.abs(b[0] - a[0]) ? X : Y;
      s.bar(a, b, side, 2.2, 1.3, IVORY);
      for (int k = 0; k < 3; k++) {
         s.bar(Sculpt.mix(a, b, .02 + k * .46), Sculpt.mix(a, b, .06 + k * .46), side, 2.6, 1.7, BRASS);
      }
   }

   private static void hilt(Sculpt s, double[] a, double[] b) {
      s.bar(Sculpt.mix(a, b, 0), Sculpt.mix(a, b, -.24), Y, 1.4, 1.3, INKD);
      s.disc(Sculpt.mix(a, b, -.02), Sculpt.sub(b, a), 2, .7, 5, BRASS);
      s.limb(Sculpt.mix(a, b, -.24), Sculpt.mix(a, b, -.28), 1.7, BRASS);
   }

   /** The black sword with the white edge: a touch curved, the edge on -x. */
   static void own(Sculpt s, String bone, String hand, double x, double y) {
      s.bone(bone, hand, v(x, y, 0));
      s.bar(v(x, y - 6, 0), v(x, y + 1.8, 0), X, 1.3, 1.3, INKD);
      for (int k = 0; k < 4; k++) {
         s.box(x - .8, y - 5 + k * 1.6, -.8, x + .8, y - 4.4 + k * 1.6, .8, IVORY);
      }
      s.disc(v(x, y + 2, 0), Y, 2, .7, 5, BRASS);
      double[] last = v(x, y + 2.2, 0);
      for (int i = 1; i <= 5; i++) {
         double t = i / 5.0;
         double[] next = v(x + 2.2 * t * t, y + 2.2 + 25 * t, 0);
         s.bar(last, next, X, i == 5 ? 1.2 : 1.8, .7, NIGHT);
         s.bar(v(last[0] - .95, last[1], 0), v(next[0] - (i == 5 ? .3 : .95), next[1], 0), X, .32, .5, EDGE);
         last = next;
      }
   }
}
