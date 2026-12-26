package com.sololeveling;

import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;
import java.util.List;

/** Everything carved in the Unreaped Field (docs/gates/e2-unreaped-field.md, section 6): its scarecrows, its Lord, the mill's sails, the land, and the wheat that falls. */
final class GateE2Shapes {
   static final List<String> NAMES = List.of("hall", "fall0", "fall1", "mawkin", "stook", "straw", "hurdle", "doll", "coat");

   static final Mat STRAW = mat(Sculpt.CLOTH, 0, .1, 0xc79a48, 0xb48838, 0xd8ac5a), DULL = mat(Sculpt.CLOTH, 0, .05, 0x8a6830, 0x785a28, 0x9a763a), EAR = mat(Sculpt.CLOTH, .04, .2, 0xe0b04c, 0xd09c3c, 0xeec468), STALK = mat(Sculpt.CLOTH, 0, .1, 0xb98a3a, 0xa87a30, 0xc99a48),
      COAT = mat(Sculpt.CLOTH, 0, .05, 0x3c3a40, 0x333136, 0x47444c), DARK = mat(Sculpt.CLOTH, 0, .05, 0x2a282e, 0x232126, 0x332f38), RED = mat(Sculpt.CLOTH, 0, .05, 0x7a4638, 0x6b3c30, 0x8a5142), BLUE = mat(Sculpt.CLOTH, 0, .05, 0x4c5a6e, 0x424f61, 0x57677d),
      CORD = mat(Sculpt.CLOTH, 0, .05, 0x5c4a30, 0x4e3e28), POLE = mat(Sculpt.PLANK, 0, .1, 0x5a4630, 0x4c3b28, 0x68523a), WICKER = mat(Sculpt.PLANK, 0, .1, 0x7a5a30, 0x684c28, 0x8c6a3a), SACK = mat(Sculpt.STAINED, 0, .05, 0xb8a486, 0xa8957a, 0xc6b496),
      BLADE = mat(Sculpt.METAL, 0, 1, 0xa8a49a, 0x98948a, 0xbab6aa), RUST = mat(Sculpt.METAL, 0, .5, 0x7a4c30, 0x6a4028, 0x8a5838), CROW = mat(Sculpt.CLOTH, 0, .5, 0x1c1b22, 0x141318, 0x26252e), BEAK = mat(Sculpt.CLOTH, 0, .3, 0x3a3630), INK = mat(Sculpt.CLOTH, 0, 0, 0x120e0a, 0x0c0906),
      EYE = mat(Sculpt.GLOW, 4, 0, 0xffc864), WINDOW = mat(Sculpt.GLOW, 3, 0, 0xffb850, 0xffd078), CANVAS = mat(Sculpt.STAINED, 0, .05, 0xc6b496, 0xb4a284, 0xd4c4a8), NEARH = mat(Sculpt.ROCK, 0, 0, 0xb08434, 0xa0762c, 0xbe923e), MIDH = mat(Sculpt.ROCK, 0, 0, 0xb8883a, 0xaa7c30, 0xc49446),
      FARH = mat(Sculpt.ROCK, 0, 0, 0xc09448, 0xb4883e, 0xcc9e52), TREES = mat(Sculpt.ROCK, 0, 0, 0x5c4a2c, 0x4e3e26, 0x6a5634), ROOF = mat(Sculpt.PLANK, 0, 0, 0x5a4034, 0x4c362c, 0x684a3c), LIME = mat(Sculpt.CLOTH, 0, 0, 0xb8a084, 0xac9478);

   private GateE2Shapes() {
   }

   static void carve(String name, SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      switch (name) {
         case "hall" -> hall(s);
         case "fall0" -> fall(s, 0);
         case "fall1" -> fall(s, 1);
         case "mawkin" -> {
            mawkin(s, "", BLUE, RED, 3);
            hat(s, "bucket", "head", 0);
            hat(s, "brim", "head", 1);
            hat(s, "hood", "head", 2);
         }
         case "stook" -> stook(s);
         case "straw" -> straw(s);
         case "hurdle" -> hurdle(s);
         case "doll" -> doll(s);
         case "coat" -> coat(s);
         default -> {
         }
      }
   }

   private static String side(int k) {
      return k < 0 ? "L" : "R";
   }

   private static double r(int a, int b, int c) {
      return Sculpt.hash(a, b, c);
   }

   // ---------------------------------------------------------------- the mawkin

   /**
    * A scarecrow of the field, arms out on its stick. Bones: legL/R, body, tail, armL/R, foreL/R, head; {@code pre} goes before their
    * names, so that those that are only straw can stand in the hall.
    */
   private static void mawkin(SculptProps s, String pre, Mat coat, Mat patch, int seed) {
      s.bone(pre + "body", "root", v(0, 10, 0));
      // the pole it was set up on goes with it wherever it goes
      s.limb(v(.4, 0, -3), v(0, 27, -3.4), 1.8, POLE);
      s.bar(v(0, 11.4, 0), v(0, 18, .2), v(1, 0, 0), 9.4, 6, coat);
      s.bar(v(0, 17, .1), v(0, 25.4, .3), v(1, 0, 0), 10.6, 6.6, coat);
      s.bar(v(-1.2, 25, 3.4), v(-.6, 12, 3.8), v(1, 0, 0), .8, .7, DARK);
      for (int i = 0; i < 3; i++) {
         s.box(-.2, 14.4 + i * 3.4, 3.4, .9, 15.4 + i * 3.4, 4.2, WICKER);
      }
      s.bar(v(3.2, 21.4, 3.5), v(3, 16.8, 3.7), v(1, 0, 0), 3.6, .7, patch);
      s.ring(v(0, 14.6, 0), v(.06, 1, 0), 5.8, 1, 1.4, 10, CORD, 0);
      s.limb(v(-2.4, 14.4, 4.4), v(-3.4, 9.6, 4.6), .7, CORD);
      // straw comes out where a button is gone
      for (int i = 0; i < 7; i++) {
         s.limb(v(-2.6 + r(i, seed, 1) * 2, 19 + r(i, seed, 2) * 2, 3), v(-4 + r(i, seed, 3) * 4, 17.4 + r(i, seed, 4) * 5, 5.4 + r(i, seed, 5)), .6, i % 3 == 0 ? DULL : STRAW);
      }
      s.bone(pre + "tail", pre + "body", v(0, 13, 0));
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9, x = Math.sin(a) * 4.6, z = Math.cos(a) * 2.8;
         s.bar(v(x, 13.4, z), v(x * 1.35, 4.2 + 3 * r(i, seed, 6), z * 1.5), v(Math.cos(a), 0, -Math.sin(a)), 3.5, .8, i % 4 == 1 ? DARK : coat);
      }
      for (int k = -1; k <= 1; k += 2) {
         s.bone(pre + "leg" + side(k), "root", v(k * 2.2, 11, 0));
         s.bar(v(k * 2.2, 11.6, 0), v(k * 2.6, 3.4, .2), v(1, 0, 0), 4, 4, DARK);
         s.ring(v(k * 2.6, 4, .2), v(0, 1, 0), 2.3, .7, .9, 7, CORD, 0);
         for (int i = 0; i < 8; i++) {
            double a = Math.PI * 2 * i / 8;
            s.limb(v(k * 2.6 + Math.cos(a) * 1.2, 4, .2 + Math.sin(a) * 1.2), v(k * 2.7 + Math.cos(a) * (1.8 + r(i, seed, 7)), 0, .4 + Math.sin(a) * (1.8 + r(i, seed, 8))), .9, i % 3 == 0 ? DULL : STRAW);
         }
         s.bone(pre + "arm" + side(k), pre + "body", v(k * 4.6, 24, 0));
         s.limb(v(k * 3.8, 24.2, 0), v(k * 11, 24.2, 0), 4.6, coat);
         s.limb(v(k * 4, 24.6, -.4), v(k * 7.4, 24.9, -.4), 5, k > 0 ? patch : coat);
         s.bar(v(k * 7.4, 22.6, 0), v(k * 7.8, 18.4 + r(k, seed, 9), .3), v(1, 0, 0), 5.4, .7, coat);
         s.bone(pre + "fore" + side(k), pre + "arm" + side(k), v(k * 10.6, 24.2, 0));
         s.limb(v(k * 10, 24.2, 0), v(k * 15.6, 24, .1), 4, coat);
         s.bar(v(k * 12.8, 22.6, 0), v(k * 13.4, 16.6 + 2 * r(k, seed, 10), .4), v(1, 0, 0), 5.2, .7, DARK);
         s.ring(v(k * 15.4, 24, .1), v(1, 0, 0), 2.2, .8, .9, 7, CORD, 0);
         // no hand: five long wisps, and the end of the stick
         s.limb(v(k * 14, 24, 0), v(k * 18.6, 24.2, 0), 1.3, POLE);
         for (int i = 0; i < 9; i++) {
            double a = Math.PI * 2 * i / 9, c = Math.cos(a), q = Math.sin(a), far = i % 2 == 0 ? 21.4 + r(i, k, seed) * 1.6 : 18.6;
            s.limb(v(k * 15, 24 + c * 1.1, q * 1.1), v(k * far, 23.4 + c * 2.6, .8 + q * 2.6), i % 2 == 0 ? .9 : .7, i % 3 == 0 ? DULL : STRAW);
         }
      }
      s.bone(pre + "head", pre + "body", v(0, 25.4, .2));
      s.limb(v(0, 24.6, .1), v(0, 28, .3), 3, STRAW);
      s.box(-3.5, 27, -3.3, 3.5, 34.4, 3.5, SACK);
      s.box(-4, 28.4, -2.8, 4, 32.8, 2.8, SACK);
      s.box(-2.9, 33.8, -2.6, 2.9, 35.4, 2.6, SACK);
      s.ring(v(0, 27.2, .2), v(0, 1, .05), 3.2, 1, 1.2, 9, CORD, 0);
      // a face somebody drew with a burnt stick
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * 1.7 - .9, 30.6, 3.3, k * 1.7 + .9, 32.2, 3.8, INK);
         s.limb(v(k * 1.7 - .9, 29.9, 3.75), v(k * 1.7 + .9, 32.8, 3.75), .3, INK);
      }
      for (int i = 0; i < 5; i++) {
         s.box(-2.3 + i * 1, 28.4 + (i & 1) * .35, 3.35, -1.7 + i * 1, 29.4 + (i & 1) * .35, 3.8, INK);
      }
      s.limb(v(-2.5, 28.9, 3.6), v(2.4, 29.1, 3.6), .3, INK);
      for (int i = 0; i < 9; i++) {
         double a = i * .7;
         s.limb(v(Math.cos(a) * 2.6, 27.4, Math.sin(a) * 2.6), v(Math.cos(a) * 5.2, 24.8 + r(i, seed, 11), Math.sin(a) * 4.8 + .4), .7, i % 3 == 0 ? DULL : STRAW);
      }
   }

   /** What somebody put on its head: 0 a bucket, 1 a straw hat, 2 a hood of sacking. */
   private static void hat(SculptProps s, String bone, String head, int kind) {
      s.bone(bone, head, v(0, 34, 0));
      if (kind == 0) {
         GateE2Shapes.staves(s, new double[][] {{5.2, 32.4}, {4.9, 34}, {4.2, 40.4}}, 11, .7, RUST, RUST);
         s.disc(v(0, 40.2, 0), v(0, 1, 0), 4.1, .7, 6, RUST);
         s.ring(v(0, 32.8, 0), v(0, 1, 0), 5.3, .7, .8, 11, BLADE, 0);
         s.tube(v(-5, 34, 0), v(5, 34, 0), 0, .4, BLADE);
         s.limb(v(-5.2, 33.6, 0), v(-3, 30.6, 5), .5, BLADE);
         s.limb(v(5.2, 33.6, 0), v(3, 30.6, 5), .5, BLADE);
      } else if (kind == 1) {
         s.disc(v(0, 34.4, 0), v(.12, 1, .06), 8.4, .9, 8, DULL);
         s.ring(v(0, 34.4, 0), v(.12, 1, .06), 7.8, 1.3, 1, 16, STRAW, .15);
         s.disc(v(.2, 36.6, .1), v(.12, 1, .06), 4.5, 4, 7, STRAW);
         s.disc(v(.4, 39, .2), v(.12, 1, .06), 3.2, 1.2, 6, DULL);
         s.ring(v(.1, 35.6, 0), v(.12, 1, .06), 4.7, .6, 1.1, 12, RED, 0);
         for (int i = 0; i < 7; i++) {
            double a = i * .9;
            s.limb(v(Math.cos(a) * 7.4, 34.4, Math.sin(a) * 7.4), v(Math.cos(a) * (9.4 + r(i, 1, 21)), 33.6 + r(i, 2, 21), Math.sin(a) * 9.4), .5, STRAW);
         }
      } else {
         s.box(-4.4, 32.6, -4, 4.4, 36.2, 3.2, DARK);
         s.bar(v(0, 36, -3), v(0, 25, -5.4), v(1, 0, 0), 8.6, 1, DARK);
         for (int k = -1; k <= 1; k += 2) {
            s.bar(v(k * 4.4, 35.4, .4), v(k * 4.8, 25.4, 1), v(0, 0, 1), 6, .9, DARK);
         }
         s.bar(v(-4.2, 35.4, 3.6), v(4.2, 35, 3.6), v(0, 1, 0), 2, 1, DARK);
         s.shard(v(0, 35.6, -2), v(1.6, 41.4, -5), 4, DARK);
      }
   }

   private static void staves(SculptProps s, double[][] p, int many, double thick, Mat a, Mat b) {
      for (int i = 0; i + 1 < p.length; i++) {
         for (int k = 0; k < many; k++) {
            double q = Math.PI * 2 * (k + (i & 1) * .5) / many, c = Math.cos(q), e = Math.sin(q), wide = Math.max(p[i][0], p[i + 1][0]);
            s.bar(v(c * p[i][0], p[i][1], e * p[i][0]), v(c * p[i + 1][0], p[i + 1][1], e * p[i + 1][0]), v(-e, 0, c), 2 * Math.PI * wide / many * 1.07, thick, (k + i) % 3 == 0 ? b : a);
         }
      }
   }

   /** A crow; wings {@code pre + "L"} and {@code "R"} for one that flies. Its feet at 0, looking to +z. */
   private static void crow(SculptProps s, String pre, boolean flies) {
      s.bar(v(0, 4.4, -3.6), v(0, 6.4, 3.4), v(1, 0, 0), 3.6, 3.6, CROW);
      s.bar(v(0, 5.6, 1), v(0, 7.8, 4), v(1, 0, 0), 3, 3, CROW);
      s.box(-1.4, 7, 2.6, 1.4, 9.6, 5.6, CROW);
      s.shard(v(0, 8.2, 5.2), v(0, 7.6, 8.8), 1.1, BEAK);
      s.bar(v(0, 4.8, -2.8), v(0, 3.2, -8.6), v(1, 0, 0), 2.8, .7, CROW);
      if (!flies) {
         for (int k = -1; k <= 1; k += 2) {
            s.bar(v(k * 1.9, 6.8, 2), v(k * 2.3, 4.2, -6.4), v(0, 1, 0), 3, .7, CROW);
            s.limb(v(k * .9, 3.4, 0), v(k * .9, 0, .5), .45, BEAK);
         }
         return;
      }
      String body = pre;
      for (int k = -1; k <= 1; k += 2) {
         s.bone(pre + side(k), body, v(k * 1.6, 6.6, 0));
         s.bar(v(k * 1.4, 6.6, .4), v(k * 8, 7.2, .2), v(0, 0, 1), 5.6, .6, CROW);
         s.bar(v(k * 7.6, 7.2, .2), v(k * 14, 6.8, -1.6), v(0, 0, 1), 4, .5, CROW);
         for (int i = 0; i < 3; i++) {
            s.bar(v(k * (12 + i * .6), 6.9, -.6 - i * 1.3), v(k * (16.4 - i), 6.6, -2.4 - i * 1.8), v(0, 0, 1), 1.2, .4, CROW);
         }
      }
   }

   // ---------------------------------------------------------------- the stook

   /** A sheaf that got up. Bones: legL/R, body, top (its ears), armL/R, eyes. */
   private static void stook(SculptProps s) {
      for (int k = -1; k <= 1; k += 2) {
         s.bone("leg" + side(k), "root", v(k * 2.6, 6, 0));
         for (int i = 0; i < 7; i++) {
            double a = Math.PI * 2 * i / 7;
            s.limb(v(k * 2.4 + Math.cos(a) * 1.2, 7, Math.sin(a) * 1.2), v(k * 3 + Math.cos(a) * 2.2, 0, .6 + Math.sin(a) * 2.2), 1.2, i % 3 == 0 ? DULL : STALK);
         }
         s.ring(v(k * 2.7, 3.4, .3), v(0, 1, 0), 1.9, .7, .8, 7, CORD, 0);
      }
      s.bone("body", "root", v(0, 6, 0));
      for (int i = 0; i < 26; i++) {
         double a = i * 2.39996, q = 4.4 * Math.sqrt((i + .5) / 26), c = Math.cos(a), e = Math.sin(a);
         s.limb(v(c * q * 1.25, 4.6 + 1.6 * r(i, 1, 31), e * q * 1.25), v(c * q * .8, 12.6, e * q * .8), 1.7, i % 4 == 0 ? DULL : i % 4 == 1 ? STALK : STRAW);
      }
      s.disc(v(0, 9, 0), v(0, 1, 0), 4, 7.6, 6, DULL);
      s.ring(v(0, 12, 0), v(.05, 1, 0), 4.4, 1.3, 1.6, 12, CORD, 0);
      s.limb(v(1, 12, 4.6), v(2.8, 8.8, 5.4), .8, CORD);
      s.limb(v(1, 12, 4.6), v(-.8, 9.2, 5.6), .8, CORD);
      s.bone("top", "body", v(0, 12, 0));
      for (int i = 0; i < 34; i++) {
         double a = i * 2.39996, q = 4.2 * Math.sqrt((i + .5) / 34), c = Math.cos(a), e = Math.sin(a);
         boolean face = e > .35 && Math.abs(c * q) < 2.6 && q > 2.4;
         double high = 19.6 + 2.2 * r(i, 2, 31);
         if (!face) {
            s.limb(v(c * q * .8, 12, e * q * .8), v(c * q * 1.5, high - 3, e * q * 1.5), 1.3, i % 4 == 0 ? DULL : STRAW);
         }
         s.limb(v(c * q * 1.5, (face ? high - 1 : high - 3.4), e * q * 1.5), v(c * q * 2.1, high + (face ? .4 : -.6), e * q * 2.1 + .3), 1.7, i % 5 == 0 ? STALK : EAR);
      }
      s.box(-2.8, 13.2, .4, 2.8, 18.4, 3.4, INK);
      s.disc(v(0, 15, -1), v(0, 1, 0), 3.4, 6, 5, DULL);
      s.bone("eyes", "top", v(0, 16, 3.4));
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * 1.4 - .65, 15.4, 3.2, k * 1.4 + .65, 16.7, 3.9, EYE);
      }
      for (int k = -1; k <= 1; k += 2) {
         s.bone("arm" + side(k), "body", v(k * 4, 12, 0));
         for (int i = 0; i < 6; i++) {
            double a = Math.PI * 2 * i / 6;
            s.limb(v(k * 3.6, 12 + Math.cos(a) * .8, Math.sin(a) * .8), v(k * 8.4, 8.6 + Math.cos(a) * .9, .8 + Math.sin(a) * .9), 1, i % 3 == 0 ? DULL : STALK);
            s.limb(v(k * 8.2, 8.8 + Math.cos(a) * .6, .8 + Math.sin(a) * .6), v(k * 10.6, 6.2 + Math.cos(a) * 1.7, 1.4 + Math.sin(a) * 1.9), 1, i % 2 == 0 ? EAR : STRAW);
         }
         s.ring(v(k * 8.2, 8.8, .8), v(k * 1, -.7, 0), 1.4, .6, .8, 6, CORD, 0);
      }
   }

   // ---------------------------------------------------------------- Old Straw

   /** On one post. Bones: post, body, coatL/R, tail, armL (the rake), handL, armR, handR, scythe, head, hat, eyes. */
   private static void straw(SculptProps s) {
      s.at(0, 0, 0, 0, .9);
      s.bone("post", "root", v(0, 0, 0));
      s.limb(v(1, 2, 0), v(0, 31, -1), 4.4, POLE);
      s.shard(v(1, 5, 0), v(1.2, 0, 0), 5, RUST);
      s.ring(v(1, 4.4, 0), v(0, 1, 0), 2.9, .9, 1.6, 8, RUST, 0);
      for (int i = 0; i < 4; i++) {
         s.ring(v(.7, 10 + i * 1.4, -.2), v(.04 * (i - 1), 1, 0), 2.7, .8, .9, 8, CORD, 0);
      }
      s.bone("body", "root", v(0, 24, 0));
      for (int i = 0; i < 28; i++) {
         double a = i * 2.39996, q = 6 * Math.sqrt((i + .5) / 28);
         s.limb(v(Math.cos(a) * q * .8, 48, Math.sin(a) * q * .5), v(Math.cos(a) * q * 1.3, 17 + 6 * r(i, 1, 1), Math.sin(a) * q), 2.2, i % 3 == 0 ? DULL : STRAW);
      }
      s.ring(v(0, 31, 0), v(0, 1, 0), 7, 1.4, 1.8, 14, CORD, 0);
      s.ring(v(0, 41, 0), v(0, 1, .1), 6.6, 1.2, 1.6, 14, CORD, 0);
      s.limb(v(2, 31, 6.6), v(4.4, 22, 8), 1, CORD);
      s.limb(v(2, 31, 6.6), v(.4, 23.4, 8.2), 1, CORD);
      for (int k = -1; k <= 1; k += 2) {
         s.bone("coat" + side(k), "body", v(k * 6, 49, 1));
         s.bar(v(k * 5.6, 50, 1), v(k * 8, 32, 3), v(.5, 0, k * -.9), 10, 1.4, COAT);
         s.bar(v(k * 8, 33, 3), v(k * 9.8, 14, 4.4), v(.5, 0, k * -.9), 11, 1.2, COAT);
         s.bar(v(k * 5.2, 49.4, 5), v(k * 7.6, 34, 7.8), v(1, 0, 0), 4.6, 1, DARK);
         s.box(k * 8.4 - 1.8, 24, 5.6, k * 8.4 + 1.8, 28.4, 6.9, k > 0 ? RED : BLUE);
         for (int i = 0; i < 4; i++) {
            s.bar(v(k * (4.6 + i * 2.4), 16.6 - i, 6.2 - i * 2.4), v(k * (5 + i * 2.8), 5.6 + 4 * r(i, k, 9), 7 - i * 2.6), v(1, 0, 0), 2.7, .8, i % 2 == 0 ? COAT : DARK);
         }
         for (int i = 0; i < 3; i++) {
            s.box(k * 5 - .7, 36 + i * 4, 6.8 - i * .5, k * 5 + .7, 37.4 + i * 4, 8.2 - i * .5, WICKER);
         }
      }
      s.bone("tail", "body", v(0, 46, -4));
      s.bar(v(0, 49, -4), v(0, 30, -6), v(1, 0, 0), 14, 1.4, DARK);
      s.bar(v(0, 31, -6), v(0, 13, -8), v(1, 0, 0), 17, 1.2, COAT);
      for (int i = -3; i <= 3; i++) {
         s.bar(v(i * 2.5, 14, -8), v(i * 2.8, 5 + 4 * r(i, 3, 9), -9.4), v(1, 0, 0), 2.7, .8, (i & 1) == 0 ? COAT : DARK);
      }
      // the beam of a hay cart goes through both sleeves
      s.bone("beam", "body", v(0, 48, -1));
      s.limb(v(-31, 47, -1), v(31, 49, -1), 3.4, POLE);
      for (int k = -1; k <= 1; k += 2) {
         double y = 48 + k;
         s.bone("arm" + side(k), "body", v(k * 6, 48.4, 0));
         s.limb(v(k * 4.6, 48.6, 0), v(k * 17, y, 0), 8.6, COAT);
         s.bar(v(k * 5, 53, 0), v(k * 13, 52.6 + k, 0), v(0, 0, 1), 7.6, 1, DARK);
         for (int i = 0; i < 3; i++) {
            s.bar(v(k * (7.4 + i * 3.6), y - 3.4, .5), v(k * (8 + i * 3.6), y - 10 - 6 * r(i, k, 4), 1.2), v(1, 0, 0), 3.9, .9, i % 2 == 0 ? COAT : DARK);
         }
         s.bone("fore" + side(k), "arm" + side(k), v(k * 16.6, y, 0));
         s.limb(v(k * 15.6, y - .3, 0), v(k * 27, y, 0), 9.4, DARK);
         for (int i = 0; i < 3; i++) {
            s.bar(v(k * (18 + i * 3.6), y - 3.8, .5), v(k * (18.6 + i * 3.6), y - 13 - 7 * r(i, k, 5), 1.2), v(1, 0, 0), 3.9, .9, i % 2 == 0 ? DARK : COAT);
         }
         s.disc(v(k * 27, y, 0), v(1, 0, 0), 5.6, 2, 6, DARK);
         s.ring(v(k * 28, y, 0), v(1, 0, 0), 3.6, 1.2, 1.4, 9, CORD, 0);
         s.bone("hand" + side(k), "fore" + side(k), v(k * 28, y, 0));
         if (k < 0) {
            // a hay rake's hand: nine long fingers of straw that bend at the end
            for (int i = 0; i < 9; i++) {
               double a = (i - 4) * .22;
               double[] p = v(-27.6, 47, 0), q = v(-36.6 - 2.6 * r(i, 1, 2), 47.6 - (i % 2), 11 * Math.sin(a)), t = v(q[0] - 3, q[1] - 6.4, q[2] * 1.15 + 1.4);
               s.limb(p, q, 1.6, STRAW);
               s.limb(q, t, 1.2, DULL);
            }
         } else {
            for (int i = 0; i < 7; i++) {
               s.limb(v(27.4, 49 + (i - 3) * .7, -1.4), v(33.4 + (i & 1), 46 + i * 1.1, 3.6), 1.6, i % 3 == 0 ? DULL : STRAW);
               s.limb(v(33.2 + (i & 1), 46 + i * 1.1, 3.6), v(31.6, 45.6 + i * 1.1, 6.2), 1.4, STRAW);
            }
         }
      }
      // the scythe, upright in his fist: its pivot is where he holds it
      s.bone("scythe", "handR", v(32, 49, 4));
      s.limb(v(33.4, 8, 5.4), v(31.6, 58, 3.6), 2.2, POLE);
      s.limb(v(31.6, 57, 3.6), v(30, 88, 1), 2.1, POLE);
      s.limb(v(33, 26, 5), v(33, 27, 11), 1.6, POLE);
      s.ring(v(30, 86, 1), v(0, 1, .1), 2.4, 1, 2.8, 8, CORD, 0);
      double[] last = v(30, 87, 1);
      for (int i = 1; i <= 11; i++) {
         double k = i / 11.0;
         double[] q = v(30 - 43 * k, 87 + 9 * Math.sin(k * 2.5) - 15 * k * k, 1 + 3 * k);
         s.bar(last, q, v(0, 1, 0), 6.6 * (1.1 - k), .8, BLADE);
         s.bar(v(last[0], last[1] + 2.9 * (1.1 - k), last[2]), v(q[0], q[1] + 2.9 * (1.1 - k), q[2]), v(0, 1, 0), 1.3, 1.5, RUST);
         last = q;
      }
      s.bone("head", "body", v(0, 50, 0));
      for (int i = 0; i < 40; i++) {
         double a = i * 2.39996, q = 5.4 * Math.sqrt((i + .5) / 40), fx = Math.cos(a) * q, fz = Math.sin(a) * q;
         boolean front = fz > 1.5 && Math.abs(fx) < 3.8;
         double[] b = v(fx * .5, 50, fz * .5), m = v(fx * 1.15, 62 + (front ? 4 : 0), fz * 1.15), e = v(fx * 1.75, (front ? 64 : 58) - 5 * r(i, 2, 2), fz * 1.8 + 1);
         if (!front) {
            s.limb(b, m, 1.7, i % 5 == 0 ? DULL : STRAW);
         }
         s.limb(m, e, 1.9, i % 4 == 0 ? STALK : EAR);
      }
      s.box(-4.2, 52.6, -2, 4.2, 64, 3.4, INK);
      s.ring(v(0, 51.6, 0), v(0, 1, 0), 4.4, 1.5, 2.2, 10, CORD, 0);
      s.bone("eyes", "head", v(0, 59.4, 3.6));
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * 1.95 - .7, 58.6, 3.2, k * 1.95 + .7, 60.2, 4.1, EYE);
      }
      s.bone("hat", "head", v(0, 63, -3));
      double[][] h = {{15.4, 62.8}, {13.6, 65.4}, {9.4, 67}, {8.6, 73}, {7, 76.4}};
      for (int i = 0; i + 1 < h.length; i++) {
         for (int k = 0; k < 18; k++) {
            double a = Math.PI * 2 * (k + (i & 1) * .5) / 18, c = Math.cos(a), q = Math.sin(a), tilt = 1.5 * c;
            if (i == 3 && k % 5 == 2 || i == 0 && (k == 4 || k == 11)) {
               continue;
            }
            s.bar(v(c * h[i][0], h[i][1] + tilt, q * h[i][0]), v(c * h[i + 1][0], h[i + 1][1] + tilt, q * h[i + 1][0]), v(-q, 0, c), 2 * Math.PI * h[i][0] / 18 * 1.08, 1, (k + i) % 3 == 0 ? DULL : WICKER);
         }
      }
      s.ring(v(0, 63, 0), v(.1, 1, 0), 15, 1.4, 1.2, 20, WICKER, .1);
      s.ring(v(0, 67.4, 0), v(.1, 1, 0), 9.6, .9, 1.6, 14, RED, 0);
      s.disc(v(0, 72.4, 0), v(0, 1, 0), 6.4, 1, 6, DULL);
      for (int i = 0; i < 11; i++) {
         s.limb(v(4 * Math.cos(i), 71, 4 * Math.sin(i)), v(7 * Math.cos(i * 1.3), 78 + 5 * r(i, 4, 4), 6.4 * Math.sin(i * 1.3)), .9, i % 3 == 0 ? EAR : STRAW);
      }
   }

   /** What is left on the post: his coat hung by the collar, his hat over it. Its feet are where he hung. */
   private static void coat(SculptProps s) {
      s.at(0, 0, 0, 0, .9);
      s.limb(v(-26, 47.6, 0), v(26, 48.4, 0), 2.4, POLE);
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(k * 5, 50, 2), v(k * 6.6, 12, 3), v(1, 0, k * -.2), 10, 1.2, COAT);
         s.bar(v(k * 4, 49, 4), v(k * 5, 30, 4.4), v(1, 0, 0), 4.6, 1, DARK);
         s.bar(v(k * 9, 47, 0), v(k * 25, 44, .6), v(0, 0, 1), 6, 5, COAT);
         for (int i = 0; i < 4; i++) {
            s.bar(v(k * (12 + i * 3.6), 43.6, .6), v(k * (12.4 + i * 3.6), 33 - 5 * r(i, k, 4), 1), v(1, 0, 0), 3.7, .9, i % 2 == 0 ? COAT : DARK);
         }
         for (int i = 0; i < 4; i++) {
            s.bar(v(k * (2.4 + i * 2.6), 14, 3 - i * .6), v(k * (2.6 + i * 2.8), 5 + 4 * r(i, k, 9), 3.2 - i * .6), v(1, 0, 0), 2.7, .8, i % 2 == 0 ? COAT : DARK);
         }
      }
      s.bar(v(0, 50, -2.4), v(0, 12, -3), v(1, 0, 0), 17, 1.2, DARK);
      double[][] h = {{15, 53}, {13.4, 55.4}, {9.4, 57}, {8.4, 63}, {7, 66}};
      for (int i = 0; i + 1 < h.length; i++) {
         for (int k = 0; k < 16; k++) {
            double a = Math.PI * 2 * (k + (i & 1) * .5) / 16, c = Math.cos(a), q = Math.sin(a), tilt = 2.4 * c;
            s.bar(v(c * h[i][0], h[i][1] + tilt, q * h[i][0]), v(c * h[i + 1][0], h[i + 1][1] + tilt, q * h[i + 1][0]), v(-q, 0, c), 2 * Math.PI * h[i][0] / 16 * 1.08, 1, (k + i) % 3 == 0 ? DULL : WICKER);
         }
      }
      s.ring(v(0, 57.4, 0), v(.16, 1, 0), 9.6, .9, 1.6, 14, RED, 0);
   }

   // ---------------------------------------------------------------- small things

   /** A hurdle of woven willow, five blocks wide. Bone: leaf. */
   private static void hurdle(SculptProps s) {
      s.bone("leaf", "root", v(0, 0, 0));
      for (int i = 0; i < 9; i++) {
         double x = -38 + i * 9.5;
         s.limb(v(x, 0, 0), v(x + (r(i, 1, 41) - .5), 34 + 4 * r(i, 2, 41), 0), 2.4, POLE);
      }
      for (int row = 0; row < 13; row++) {
         for (int i = 0; i < 8; i++) {
            double x = -38 + i * 9.5, y = 3 + row * 2.4, z = ((i + row) & 1) == 0 ? 1.7 : -1.7;
            s.bar(v(x, y, -z), v(x + 9.5, y + .3, z), v(0, 1, 0), 2.2, 1.1, (row * 3 + i) % 5 == 0 ? DULL : WICKER);
         }
      }
      s.limb(v(-39, 24, 2.6), v(39, 25, 2.6), 1.2, CORD);
   }

   /** The last sheaf, plaited: a small figure with a skirt of ears and a red ribbon. Bone: doll. */
   private static void doll(SculptProps s) {
      s.bone("doll", "root", v(0, 0, 0));
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * 2 * i / 16;
         s.limb(v(Math.cos(a) * 1.4, 7, Math.sin(a) * 1.4), v(Math.cos(a) * 4.2, 1.6, Math.sin(a) * 4.2), .8, STALK);
         s.limb(v(Math.cos(a) * 4, 2, Math.sin(a) * 4), v(Math.cos(a) * 5, .2, Math.sin(a) * 5), 1.2, EAR);
      }
      s.ring(v(0, 7.2, 0), v(0, 1, 0), 1.8, .8, 1.2, 9, RED, 0);
      for (int i = 0; i < 5; i++) {
         s.disc(v(0, 7.8 + i * .9, 0), v(.2 * ((i & 1) * 2 - 1), 1, 0), 1.7 + (i == 4 ? .5 : 0), .9, 5, i % 2 == 0 ? STRAW : EAR);
      }
      for (int k = -1; k <= 1; k += 2) {
         s.limb(v(k * 1.4, 11, 0), v(k * 4.6, 12.4, .4), 1, STRAW);
         s.limb(v(k * 4.4, 12.3, .4), v(k * 6, 11, .8), 1.3, EAR);
         s.limb(v(k * .4, 7.2, 1.9), v(k * 1.6, 4, 4.4), .7, RED);
      }
      s.disc(v(0, 13.6, 0), v(0, 1, 0), 1.9, 2.6, 5, STRAW);
      s.ring(v(0, 13.6, 0), v(0, 0, 1), 2.9, .7, .8, 10, EAR, 0);
      for (int i = 0; i < 7; i++) {
         s.limb(v((i - 3) * .5, 14.8, 0), v((i - 3) * 1.1, 17.4 - Math.abs(i - 3) * .3, 0), .9, EAR);
      }
   }

   // ---------------------------------------------------------------- the land

   /** Counted in blocks. Bones: sails, windows, for each arrangement a its straw figures a0d0.. with their crows and the crows that fly, a0c0... */
   private static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      far(s);
      double x = GateE2Place.MX, y = GateE2Place.MY + 9.5, z = GateE2Place.MZ + 5.4;
      s.bone("sails", "root", v(x, y, z));
      s.disc(v(x, y, z + .5), v(0, 0, 1), .9, .9, 6, POLE);
      for (int i = 0; i < 4; i++) {
         double a = .45 + i * Math.PI / 2, c = Math.cos(a), q = Math.sin(a);
         s.limb(v(x, y, z + .4), v(x + c * GateE2Place.SAILS, y + q * GateE2Place.SAILS, z + .5), .42, POLE);
         s.limb(v(x + c * 2.4 - q * 2.3, y + q * 2.4 + c * 2.3, z + .55), v(x + c * 12.6 - q * 2.1, y + q * 12.6 + c * 2.1, z + .55), .16, POLE);
         for (int k = 2; k < 13; k++) {
            s.limb(v(x + c * k, y + q * k, z + .5), v(x + c * k - q * 2.4, y + q * k + c * 2.4, z + .5), .13, POLE);
            if (k < 12 && r(i, k, 5) > .3) {
               // the cloth is old; some of it has gone
               s.bar(v(x + c * (k + .5) - q * .2, y + q * (k + .5) + c * .2, z + .66), v(x + c * (k + .5) - q * 2.2, y + q * (k + .5) + c * 2.2, z + .72), v(c, q, 0), .97, .07, CANVAS);
            }
         }
      }
      for (int a = 0; a < 2; a++) {
         GateE2Place place = GateE2Place.of(a);
         int i = 0;
         for (GateE2Place.Decoy d : place.decoys) {
            s.at(d.x(), 0, d.z(), -d.yaw(), 1);
            String pre = "a" + a + "d" + i;
            mawkin(s, pre, i % 3 == 0 ? COAT : i % 3 == 1 ? BLUE : RED, i % 2 == 0 ? RED : BLUE, 60 + i);
            hat(s, pre + "hat", pre + "head", (i + a) % 3);
            s.bone(pre + "crow", pre + ((i & 1) == 0 ? "foreL" : "head"), v(0, 26, 0));
            double w = d.yaw();
            if ((i & 1) == 0) {
               at(s, d.x(), d.z(), -w, -13, 26.2);
            } else {
               at(s, d.x(), d.z(), -w, 0, (i + a) % 3 == 1 ? 39.4 : (i + a) % 3 == 0 ? 40.4 : 36);
            }
            crow(s, "", false);
            i++;
         }
         // over the last sheaf: four of them, round and round
         for (int k = 0; k < 4; k++) {
            s.at(place.doll[0], 9 + k * 1.2, place.doll[1], 0, 1);
            String pre = "a" + a + "c" + k;
            s.bone(pre, "root", v(0, 0, 0));
            s.at(place.doll[0] + 3.4 + k * .7, 9 + k * 1.2, place.doll[1], 180, 1.15);
            crow(s, pre, true);
         }
      }
      s.at(0, 0, 0, 0, 1);
   }

   /** Moves the carver to a place on a figure that stands at x and z and looks along {@code turn}. */
   private static void at(SculptProps s, double x, double z, double turn, double side, double up) {
      double a = Math.toRadians(turn);
      s.at(x + Math.cos(a) * side / 16, up / 16, z - Math.sin(a) * side / 16, turn, .95);
   }

   /** Hills of wheat out to the sky, rows of trees between them, and one farm with its windows dark. */
   private static void far(SculptProps s) {
      Mat[] m = {NEARH, MIDH, FARH};
      double[] at = {47, 68, 96}, high = {5.4, 10, 17}, more = {2.4, 5, 9};
      for (int layer = 0; layer < 3; layer++) {
         int many = 52 + layer * 10;
         for (int i = 0; i < many; i++) {
            double a = Math.PI * 2 * i / many, wide = 2 * Math.PI * at[layer] / many * 1.4, h = high[layer] + more[layer] * (.62 * Math.sin(a * 3 + layer * 2) + .38 * Math.sin(a * 5 + layer));
            double c = Math.cos(a), q = Math.sin(a), dist = at[layer] + 3 * Math.sin(a * 5);
            // each hill slopes back: two slabs, the second behind and higher
            s.bar(v(c * dist, -4, q * dist), v(c * (dist + 5), h, q * (dist + 5)), v(-q, 0, c), wide, 4, m[layer]);
            s.bar(v(c * (dist + 4), h - 3, q * (dist + 4)), v(c * (dist + 16), h + 1.6, q * (dist + 16)), v(-q, 0, c), wide, 3, m[layer]);
            // furrows of ears along the brow
            s.bar(v(c * (dist + 4.6), h - .5, q * (dist + 4.6)), v(c * (dist + 7), h + .55, q * (dist + 7)), v(-q, 0, c), wide * .96, 1.1, layer < 2 ? EAR : m[layer]);
            if (r(i, layer, 51) < .3) {
               for (int t = 0; t < 4; t++) {
                  double b = a + (t - 1.5) * 1.7 / dist, d = dist + 9, foot = h - .6, tall = (3 + 3 * r(i, t, 52 + layer)) * (1 + layer * .4);
                  s.limb(v(Math.cos(b) * d, foot, Math.sin(b) * d), v(Math.cos(b) * d, foot + tall * .4, Math.sin(b) * d), .5, TREES);
                  s.shard(v(Math.cos(b) * d, foot + tall * .2, Math.sin(b) * d), v(Math.cos(b) * d, foot + tall * 1.3, Math.sin(b) * d), tall * .45, TREES);
               }
            }
         }
      }
      // the farm, east of the sun
      s.blocksAt(33, 10.4, -68, -28);
      s.box(-6, -4, -3, 6, 4, 3, LIME);
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(0, 7.4, k * .2), v(0, 3.4, k * 4), v(1, 0, 0), 13.4, .7, ROOF);
      }
      s.box(3, 5, -1, 4.6, 9.4, .6, ROOF);
      s.box(8, -4, -2.4, 14, 2.4, 2.4, ROOF);
      s.bone("windows", "root", v(0, 0, 0));
      for (int i = 0; i < 4; i++) {
         s.box(-4.9 + i * 2.6, 1, 2.9, -3.5 + i * 2.6, 2.8, 3.2, WINDOW);
      }
      s.bone("land", "root", v(0, 0, 0));
      s.blocksAt(0, 0, 0, 0);
   }

   /** The wheat of the ending: one bone to a patch, {@code f0} and on, in the order of {@link GateE2Place#patches}. It stands as the plants did. */
   private static void fall(SculptProps s, int arrangement) {
      s.blocksAt(0, 0, 0, 0);
      int n = 0;
      for (GateE2Place.Patch p : GateE2Place.of(arrangement).patches()) {
         s.bone("f" + n, "root", v(p.x(), p.y(), p.z()));
         double wide = .5 + .33 * Math.sqrt(p.plants());
         int many = p.plants() > 6 ? 6 : p.plants() > 3 ? 4 : 2;
         for (int i = 0; i < many; i++) {
            double a = i * 2.39996 + n, q = wide * Math.sqrt((i + .5) / many), x = p.x() + Math.cos(a) * q, z = p.z() + Math.sin(a) * q, h = p.tall() - .5 - .5 * r(n, i, 61), t = r(n, i, 62) * 3.14;
            double[] side = v(Math.cos(t), 0, Math.sin(t));
            s.bar(v(x, p.y(), z), v(x + .1, p.y() + h * .82, z + .06), side, .85, .16, i % 3 == 0 ? DULL : STALK);
            s.bar(v(x + .1, p.y() + h * .74, z + .06), v(x + .24, p.y() + h, z + .14), side, 1.05, .3, EAR);
         }
         n++;
      }
   }
}
