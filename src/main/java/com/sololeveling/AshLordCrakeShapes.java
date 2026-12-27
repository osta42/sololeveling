package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.v;

/** What Tobit Crake, his helpers and the things of his fight are made of. Units of 1/16 block, faces to the south. */
final class AshLordCrakeShapes {
   private static final Sculpt.Mat COATG = mat(Sculpt.CLOTH, 0, .05, 0x3a3228, 0x322b22, 0x443b2f), COATD = mat(Sculpt.CLOTH, 0, .04, 0x26211b, 0x1f1b16, 0x2e2821),
      SACK = mat(Sculpt.STAINED, 0, .04, 0x7a6a4c, 0x6b5c41, 0x887757), PATCH = mat(Sculpt.STAINED, 0, .04, 0x59503f, 0x4e4637, 0x655b48), ROPE = mat(Sculpt.PLANK, 0, .05, 0x8c7850, 0x7a6845),
      FLESH = mat(Sculpt.CLOTH, 0, .1, 0x9c8874, 0x8d7a67, 0xaa9681), NAIL = mat(Sculpt.CLOTH, 0, .2, 0x4a4138, 0x40382f), WISP = mat(Sculpt.CLOTH, 0, .15, 0xb9b3a4, 0xa8a293, 0xc7c1b3),
      ASHWOOD = mat(Sculpt.PLANK, 0, .1, 0x7d6748, 0x6f5b3f, 0x8b7352), BLADE = mat(Sculpt.METAL, 0, .7, 0x5b5a58, 0x4f4e4d, 0x686765), EDGE = mat(Sculpt.METAL, 0, 1, 0xa9a7a2, 0x9a9893, 0xb9b7b1),
      WAX = mat(Sculpt.CLOTH, .08, .2, 0xe2d6b8, 0xd4c7a7, 0xeee3c8), FIRE = mat(Sculpt.GLOW, 4.5, 0, 0xffc060), PUPIL = mat(Sculpt.GLOW, 3.5, 0, 0xffd89a),
      SLATE = mat(Sculpt.ROCK, 0, .1, 0x55565c, 0x4a4b51, 0x606168), SLATED = mat(Sculpt.ROCK, 0, .1, 0x3c3d43, 0x34353a, 0x46474d), LOAM = mat(Sculpt.ROCK, 0, .02, 0x4b3a2a, 0x403123, 0x574432),
      PIT = mat(Sculpt.CLOTH, 0, 0, 0x0b0908, 0x080706), SHROUD = mat(Sculpt.STAINED, 0, .03, 0x9b9282, 0x8a8272, 0xaaa191), BONES = mat(Sculpt.CLOTH, 0, .15, 0xb5a88e, 0xa4987f, 0xc4b79c);

   private AshLordCrakeShapes() {
   }

   static void make(String name, SculptProps s) {
      switch (name) {
         case "lord" -> crake(s);
         case "buried" -> buried(s);
         case "grave" -> grave(s);
         case "stone" -> stone(s);
         case "candle" -> candle(s);
         default -> {
         }
      }
   }

   private static void crake(SculptProps s) {
      for (int d = -1; d <= 1; d += 2) {
         String w = d < 0 ? "R" : "L";
         s.bone("leg" + w, "root", v(d * 6, 27, 0));
         s.limb(v(d * 6, 28, 0), v(d * 9, 14, 4), 7.6, COATD);
         s.bone("shin" + w, "leg" + w, v(d * 9, 14, 4));
         s.limb(v(d * 9, 15, 4), v(d * 9.6, 3, 0), 6.4, COATG);
         s.box(d * 9.6 - 4, 0, -4, d * 9.6 + 4, 4, 8.4, NAIL);
         s.ring(v(d * 9.4, 9, 2), v(0, 1, 0), 4.4, 1.1, 1.6, 8, ROPE, 0);
      }
      // the skirts of his coat, each tail for itself, clotted with earth at the hem
      s.bone("body", "root", v(0, 27, 0));
      s.box(-9, 25, -7, 9, 33, 7, COATD);
      for (int i = 0; i < 13; i++) {
         double a = Math.PI * 2 * (i + .5) / 13, c = Math.cos(a), t = Math.sin(a);
         if (t > .86) {
            continue;
         }
         double low = 7 + 7 * hash(i, 3, 5);
         s.bone("k" + i, "body", v(c * 9.4, 31, t * 7.4));
         s.bar(v(c * 9.4, 32, t * 7.4), v(c * 14.6, low + 3, t * 12.4), v(-t, 0, c), 5.8, 1.4, i % 3 == 1 ? COATD : COATG);
         s.bar(v(c * 14.4, low + 4, t * 12.2), v(c * 14.9, low, t * 12.7), v(-t, 0, c), 6, 1.8, LOAM);
      }
      s.bone("body", "root", null);
      s.ring(v(0, 32, 0), v(0, 1, 0), 10.4, 1.6, 3, 14, ROPE, 0);
      // small tools at his belt: a line on two pegs, a mallet
      s.limb(v(9, 31, 6), v(10.4, 20, 8), 1.6, ASHWOOD);
      s.limb(v(11, 31, 4), v(12.4, 21, 6), 1.6, ASHWOOD);
      s.ring(v(10.8, 26, 7), v(1, .2, 0), 2.6, 1, 2.4, 8, WISP, 0);
      // bent forward for as long as anybody remembers
      s.bone("torso", "body", v(0, 32, 0));
      s.limb(v(0, 31, -1), v(0, 47, 4), 19, COATG);
      s.limb(v(0, 44, 3), v(0, 57, 11), 21, COATG);
      s.bar(v(0, 32, 9.6), v(0, 50, 16), v(1, 0, 0), 3, 1.2, COATD);
      for (int i = 0; i < 4; i++) {
         s.disc(v(-2.6, 34 + i * 4.6, 10.6 + i * 1.7), norm(v(0, -.3, 1)), 1.2, 1, 5, BLADE);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 5, 58, 12), v(d * 15, 53, 8), v(0, 0, 1), 12, 5, COATD);
         s.bar(v(d * 6.5, 60, 9), v(d * 4, 33, 10), v(1, 0, 0), 2.2, 1.2, ROPE);
      }
      // the sack: everything anybody left behind
      s.bone("sack", "torso", v(0, 52, -4));
      s.box(-12, 34, -22, 12, 56, -5, SACK);
      s.box(-9.6, 30, -20, 9.6, 36, -6, PATCH);
      s.box(-9, 55, -19, 9, 61, -6, SACK);
      s.box(-13.4, 40, -19, -11.4, 50, -9, PATCH);
      s.box(3, 42, -23, 10, 50, -21, PATCH);
      s.ring(v(0, 61, -12), v(0, 1, 0), 7, 1.4, 2, 10, ROPE, 0);
      s.bar(v(-5, 58, -12), v(-9, 74, -14), v(1, 0, 0), 7, 2, SLATE);
      s.limb(v(3, 58, -10), v(7, 78, -9), 1.8, ASHWOOD);
      s.limb(v(1.4, 72, -9.6), v(11.6, 69.8, -9), 1.8, ASHWOOD);
      s.limb(v(1, 58, -15), v(1, 70, -20), 1.6, BLADE);
      s.ring(v(1, 71, -20.6), v(1, 0, 0), 2, .8, .8, 8, BLADE, 0);
      for (int i = 0; i < 3; i++) {
         s.tube(v(-10 + i * 9, 36, -22), v(-8 + i * 9, 24 + i * 2, -21), 1, 1.1, ROPE);
      }
      // his head hangs before his shoulders
      s.bone("head", "torso", v(0, 57, 14));
      s.limb(v(0, 56, 11), v(0, 58, 18), 6.4, FLESH);
      s.box(-5, 53, 15, 5, 64, 25, FLESH);
      s.box(-4, 50, 18, 4, 54, 25.4, FLESH);
      s.bar(v(0, 60, 25), v(0, 54.6, 31), v(1, 0, 0), 2.6, 2.6, FLESH);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 2.8 - 1.4, 58.4, 24.8, d * 2.8 + 1.4, 60.6, 25.5, PIT);
         s.box(d * 2.8 - .6, 59, 25.2, d * 2.8 + .6, 60.1, 25.9, PUPIL);
         s.bar(v(d * 1.2, 61, 25.6), v(d * 5, 62, 25.2), v(0, 1, 0), 1.4, 1.2, WISP);
         s.box(d * 5.6 - .9, 56, 18, d * 5.6 + .9, 61, 22, FLESH);
         for (int i = 0; i < 4; i++) {
            s.tube(v(d * 4.8, 63 - i * .5, 21 - i * 2), v(d * (6.4 + i * .3), 49 - i * 1.4, 21 - i * 2.8), -.5, 1.4, WISP);
         }
      }
      s.box(-2.8, 52, 25.2, 2.8, 52.8, 26, PIT);
      for (int i = 0; i < 7; i++) {
         double x = -3.6 + i * 1.2;
         s.tube(v(x, 51, 25), v(x * 1.2, 44 - 2 * hash(i, 1, 1), 25 + hash(i, 2, 2)), .3, 1.1, WISP);
      }
      s.bone("hat", "head", v(0, 63, 20));
      s.disc(v(0, 64, 20), norm(v(0, 1, .12)), 13.6, 1.5, 9, COATD);
      s.disc(v(0, 67, 19.6), norm(v(0, 1, .10)), 6.8, 6, 8, COATG);
      s.disc(v(.8, 71, 19), norm(v(.14, 1, 0)), 5.8, 4, 8, COATG);
      s.ring(v(0, 65.6, 19.8), v(0, 1, .1), 7.2, 1, 1.8, 12, ROPE, 0);
      for (int i = 0; i < 7; i++) {
         double a = Math.PI * 2 * i / 7 + .4, c = Math.cos(a) * 10.4, t = Math.sin(a) * 10.4, high = 4 + 5 * hash(i, 8, 8), foot = 64.8 - t * .12;
         s.bone("hat", "head", null);
         s.limb(v(c, foot, 20 + t), v(c, foot + high, 20 + t), 2.2, WAX);
         s.disc(v(c, foot + .5, 20 + t), v(0, 1, 0), 2.1, 1, 5, WAX);
         s.limb(v(c * 1.14, foot + .4, 20 + t * 1.14), v(c * 1.2, foot - 2.6, 20 + t * 1.2), 1, WAX);
         s.bone("f" + i, "hat", v(c, foot + high, 20 + t));
         s.shard(v(c, foot + high - .2, 20 + t), v(c, foot + high + 3.6, 20 + t), 1.5, FIRE);
      }
      // arms made for reaching the bottom
      for (int d = -1; d <= 1; d += 2) {
         String w = d < 0 ? "R" : "L";
         s.bone("arm" + w, "torso", v(d * 14, 54, 8));
         s.limb(v(d * 13, 55, 8), v(d * 19, 36, 4), 7.4, COATG);
         s.ring(v(d * 18.4, 38, 4.4), norm(v(d * -.3, 1, .2)), 4.8, 1.2, 3, 8, PATCH, 0);
         s.bone("fore" + w, "arm" + w, v(d * 19, 36, 4));
         s.limb(v(d * 19, 37, 4), v(d * 19, 18, 13), 5.6, COATD);
         s.limb(v(d * 19, 20, 12), v(d * 19, 15, 14.6), 4.4, FLESH);
         s.bone("hand" + w, "fore" + w, v(d * 19, 15, 14.6));
         s.box(d * 19 - 3.4, 9.6, 12, d * 19 + 3.4, 16, 18, FLESH);
         for (int i = 0; i < 4; i++) {
            double x = d * 19 - 2.6 + i * 1.75;
            s.limb(v(x, 10.4, 17.4), v(x, 5.6, 18.6 - (d < 0 ? 3.4 : 0)), 1.5, FLESH);
            s.limb(v(x, 6, 18.4 - (d < 0 ? 3.4 : 0)), v(x, 3.4, 17.2 - (d < 0 ? 3.4 : 0)), 1.3, NAIL);
         }
      }
      // the spade: a door on a pole, worn bright along the edge
      s.bone("spade", "handR", v(-19, 12, 15));
      s.limb(v(-19, 20, 17), v(-19, 84, 13), 2.6, ASHWOOD);
      s.limb(v(-24, 85, 13), v(-14, 85, 13), 2.8, ASHWOOD);
      s.ring(v(-19, 52, 15), v(0, 1, 0), 2, 1, 5, 7, ROPE, 0);
      s.limb(v(-19, 14, 17.4), v(-19, 30, 16.4), 4, BLADE);
      s.box(-28, -4, 16.4, -10, 20, 18, BLADE);
      s.box(-28.4, 18.6, 15.8, -9.6, 20.8, 18.6, BLADE);
      s.box(-27.4, -6, 16.8, -10.6, -4, 17.6, EDGE);
      s.box(-28.8, -4, 16.8, -27.8, 14, 17.6, EDGE);
      s.box(-10.2, -4, 16.8, -9.2, 14, 17.6, EDGE);
      s.box(-24, -3, 17.8, -15, 6, 18.4, LOAM);
      s.bone("clod", "spade", v(-19, 4, 20));
      s.box(-26, -2, 18, -12, 10, 23, LOAM);
      s.box(-23, 1, 22, -15, 8, 26, LOAM);
   }

   /** One who lent a hand: thin, wound in cloth, earth in it still. */
   private static void buried(SculptProps s) {
      s.bone("body", "root", v(0, 13, 0));
      s.box(-3.6, 12, -2, 3.6, 16, 2, SHROUD);
      s.limb(v(0, 15, 0), v(0, 25, 1.6), 6.6, SHROUD);
      for (int i = 0; i < 4; i++) {
         s.ring(v(0, 15.5 + i * 2.8, .3 + i * .4), norm(v(.2 * (i % 2 * 2 - 1), 1, 0)), 4, 1, 1.5, 9, i % 2 == 0 ? PATCH : SHROUD, 0);
      }
      for (int i = 0; i < 5; i++) {
         s.bar(v(-3.4 + i * 1.7, 14, -1.8), v(-4 + i * 2, 4 + 4 * hash(i, 7, 1), -3.4), v(1, 0, 0), 2, .8, SHROUD);
      }
      s.bone("head", "body", v(0, 25, 2));
      s.box(-3.2, 24.6, -.8, 3.2, 31.6, 5.6, BONES);
      s.box(-3.6, 28.6, -1.2, 3.6, 32.4, 5, SHROUD);
      for (int d = -1; d <= 1; d += 2) {
         String w = d < 0 ? "R" : "L";
         s.box(d * 1.6 - .8, 27, 5.4, d * 1.6 + .8, 28.4, 6, PIT);
         s.bone("arm" + w, "body", v(d * 4.6, 24, 1));
         s.limb(v(d * 4.4, 24, 1), v(d * 6, 17, 2), 2.2, SHROUD);
         s.limb(v(d * 6, 17, 2), v(d * 6, 10, 5), 1.8, BONES);
         for (int i = -1; i <= 1; i++) {
            s.limb(v(d * 6 + i, 10, 5), v(d * 6 + i * 1.4, 7, 6.4), .7, BONES);
         }
         s.bone("leg" + w, "root", v(d * 2, 13, 0));
         s.limb(v(d * 2, 13, 0), v(d * 2.4, 6, 1), 2.6, SHROUD);
         s.limb(v(d * 2.4, 6, 1), v(d * 2.4, 0, 0), 1.9, BONES);
         s.box(d * 2.4 - 1.2, 0, -1, d * 2.4 + 1.2, 1.2, 3.4, BONES);
      }
      s.box(-2, 31.8, 0, 1.6, 33.4, 3.4, LOAM);
   }

   /** A grave opening: its dark mouth, and the earth that comes up round it. */
   private static void grave(SculptProps s) {
      s.bone("mouth", "root", v(0, .4, 0));
      s.box(-13, .3, -25, 13, .9, 25, PIT);
      for (int i = 0; i < 26; i++) {
         double a = Math.PI * 2 * i / 26, x = Math.cos(a) * 15.5, z = Math.sin(a) * 28, r = 3.2 + 2.6 * hash(i, 4, 2);
         s.bone("e" + i % 4, "root", v(0, 0, 0));
         s.box(x - r, -1, z - r, x + r, r * .9, z + r, LOAM);
      }
   }

   /** The hunter's own headstone; the name is written on it in the game. */
   private static void stone(SculptProps s) {
      s.bone("slab", "root", v(0, 0, 0));
      s.box(-10, -4, -2.6, 10, 24, 2.6, SLATE);
      s.box(-8, 24, -2.4, 8, 27, 2.4, SLATE);
      s.box(-5, 27, -2.2, 5, 29, 2.2, SLATE);
      s.box(-8, 8, 2.6, 8, 21, 2.9, SLATED);
      s.box(-12, -1, -4.4, 12, 3, 4.4, SLATED);
   }

   /** The light over a tomb's door: three candles on a bracket. */
   private static void candle(SculptProps s) {
      s.box(-9, 0, -2, 9, 2, 3, BLADE);
      for (int i = -1; i <= 1; i++) {
         s.bone("wax", "root", v(0, 0, 0));
         s.limb(v(i * 6, 2, .5), v(i * 6, 8 + (i == 0 ? 3 : 0), .5), 2.6, WAX);
         s.bone("f" + (i + 1), "root", v(i * 6, 8 + (i == 0 ? 3 : 0), .5));
         s.shard(v(i * 6, 8 + (i == 0 ? 3 : 0), .5), v(i * 6, 14 + (i == 0 ? 3 : 0), .5), 2.4, FIRE);
      }
   }
}
