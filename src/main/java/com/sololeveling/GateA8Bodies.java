package com.sololeveling;

import static com.sololeveling.GateA8Shapes.BRONZE;
import static com.sololeveling.GateA8Shapes.BRONZED;
import static com.sololeveling.GateA8Shapes.CLAYD;
import static com.sololeveling.GateA8Shapes.DARK;
import static com.sololeveling.GateA8Shapes.EMBER;
import static com.sololeveling.GateA8Shapes.GOLD;
import static com.sololeveling.GateA8Shapes.HAND;
import static com.sololeveling.GateA8Shapes.HANDD;
import static com.sololeveling.GateA8Shapes.LAPIS;
import static com.sololeveling.GateA8Shapes.LINEN;
import static com.sololeveling.GateA8Shapes.LINEND;
import static com.sololeveling.GateA8Shapes.SAND;
import static com.sololeveling.GateA8Shapes.SANDD;
import static com.sololeveling.GateA8Shapes.SUN;
import static com.sololeveling.GateA8Shapes.SUN2;
import static com.sololeveling.GateA8Shapes.SUN3;
import static com.sololeveling.GateA8Shapes.TEAL;
import static com.sololeveling.GateA8Shapes.WOOD;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/** Who works in the Sun's Tomb. Sixteenths of a block, feet at 0, faces to the south. */
final class GateA8Bodies {
   private static final Mat SKIN = mat(Sculpt.CLOTH, 0, .1, 0x7a4c34, 0x6c432e, 0x88573c), TEAR = mat(Sculpt.GLOW, 1.6, 0, 0xffc040), EYE = mat(Sculpt.GLOW, 3, 0, 0xffe6a0), SHELL = mat(Sculpt.METAL, .05, .9, 0x2c3e6e, 0x253460, 0x36497e), SHELLD = mat(Sculpt.METAL, 0, .6, 0x1c2440, 0x171e36, 0x242e50),
      GLASS = mat(Sculpt.GLOW, 1.2, 0, 0xfff0c0), STONE = mat(Sculpt.ROCK, 0, .1, 0x6a5648, 0x5d4b3f, 0x776252), STONED = mat(Sculpt.ROCK, 0, .1, 0x453830, 0x3c302a, 0x4f4138);

   private GateA8Bodies() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "mourner" -> mourner(s);
         case "mirrorman" -> mirrorman(s);
         case "scarab" -> scarab(s);
         case "canopist" -> canopist(s);
         case "undertaker" -> undertaker(s);
         default -> {
         }
      }
   }

   private static String side(int d) {
      return d < 0 ? "R" : "L";
   }

   /**
    * One of the household: bones legL/R with shinL/R, body, head, armL/R with foreL/R. {@code h} stretches it, {@code w} widens it.
    * Its gold lies in bones gilt (on the body) and giltH (on the head).
    */
   private static void person(SculptProps s, double h, double w, Mat cloth, Mat under) {
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "root", v(d * 2 * w, 14 * h, 0));
         s.limb(v(d * 2 * w, 14.4 * h, 0), v(d * 2.2 * w, 7 * h, .3), 3 * w, SKIN);
         s.bone("shin" + side(d), "leg" + side(d), v(d * 2.2 * w, 7.2 * h, .3));
         s.limb(v(d * 2.2 * w, 7.4 * h, .3), v(d * 2.3 * w, 1, 0), 2.5 * w, SKIN);
         s.box(d * 2.3 * w - 1.4 * w, 0, -1.6 * w, d * 2.3 * w + 1.4 * w, 1, 3.4 * w, BRONZED);
         for (int i = 0; i < 2; i++) {
            s.ring(v(d * 2.3 * w, (2.4 + i * 3) * h, .1), v(0, 1, 0), 1.5 * w, .4, .8, 8, GOLD, 0);
         }
      }
      s.bone("body", "root", v(0, 13.4 * h, 0));
      s.box(-3.2 * w, 13 * h, -1.9 * w, 3.2 * w, 17 * h, 1.9 * w, under);
      s.box(-3.7 * w, 16.6 * h, -2.2 * w, 3.7 * w, 23.8 * h, 2.2 * w, SKIN);
      // a kilt in pleats, longer in front
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * (i + .5) / 12, c = Math.cos(a), si = Math.sin(a), low = si > .5 ? 5.4 : 7.4 + .8 * hash(i, 1, 3);
         s.bar(v(c * 3.3 * w, 15.4 * h, si * 2.2 * w), v(c * 4.9 * w, low * h, si * 3.9 * w), v(-si, 0, c), 2.5 * w, .6, i % 2 == 0 ? cloth : under);
      }
      s.bar(v(0, 15.6 * h, 2.6 * w), v(0, 4.4 * h, 4.5 * w), v(1, 0, 0), 2.2 * w, .6, LAPIS);
      s.bone("gilt", "body", v(0, 20 * h, 0));
      // a collar as broad as the shoulders, and a girdle
      for (int ring = 0; ring < 3; ring++) {
         for (int i = 0; i < 9; i++) {
            double a = Math.PI * (i + .5) / 9, c = Math.cos(a), si = Math.sin(a), r0 = 1.8 + ring * 1.3;
            s.bar(v(c * r0 * w, (24.3 - ring * .9) * h, si * (r0 * .55 + .9) * w), v(c * (r0 + 1.4) * w, (23.3 - ring * 1.0) * h, si * (r0 * .55 + 1.7) * w), v(-si, 0, c), (1.4 + ring * .5) * w, .5, ring == 1 ? TEAL : GOLD);
         }
      }
      s.box(-3.6 * w, 14.6 * h, -2.4 * w, 3.6 * w, 16 * h, 2.5 * w, GOLD);
      s.disc(v(0, 15.3 * h, 2.6 * w), v(0, 0, 1), 1.3 * w, .6, 7, SUN3);
      s.bone("head", "body", v(0, 24 * h, 0));
      s.box(-1.2 * w, 23 * h, -1.2 * w, 1.2 * w, 25.4 * h, 1.2 * w, SKIN);
      s.box(-2.3, 25 * h, -2.5, 2.3, 25 * h + 5.6, 2.1, SKIN);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("arm" + side(d), "body", v(d * 4.3 * w, 22.8 * h, 0));
         s.limb(v(d * 4.3 * w, 23 * h, 0), v(d * 5.4 * w, 17.4 * h, .4), 2.4 * w, SKIN);
         s.ring(v(d * 4.9 * w, 20 * h, .2), Sculpt.norm(v(d * .2, 1, 0)), 1.6 * w, .4, 1.2, 8, GOLD, 0);
         s.bone("fore" + side(d), "arm" + side(d), v(d * 5.4 * w, 17.6 * h, .4));
         s.limb(v(d * 5.4 * w, 17.8 * h, .4), v(d * 4.8 * w, 15 * h, 5.4), 2.1 * w, SKIN);
         s.limb(v(d * 5.1 * w, 16.2 * h, 2.8), v(d * 4.9 * w, 15.4 * h, 4.6), 2.6 * w, GOLD);
         s.box(d * 4.8 * w - 1.1, 14 * h, 4.8, d * 4.8 * w + 1.1, 16 * h, 7, SKIN);
      }
   }

   /** A gold mask that weeps, a long veil, a sickle sword in each hand: bones veil0 to veil4, bladeL, bladeR, tears. */
   private static void mourner(SculptProps s) {
      person(s, 1.08, .92, LINEN, LINEND);
      s.bone("giltH", "head", v(0, 29, 0));
      s.box(-2.5, 26.6, 1.5, 2.5, 32.8, 2.9, GOLD);
      s.box(-.4, 28.4, 2.6, .4, 30.8, 3.6, GOLD);
      s.box(-1.1, 27.4, 2.6, 1.1, 27.9, 3.1, DARK);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 1.3 - .7, 30.2, 2.7, d * 1.3 + .7, 30.8, 3.1, DARK);
         s.box(d * 1.3 - .8, 31.0, 2.7, d * 1.3 + .8, 31.4, 3.2, LAPIS);
         s.bar(v(d * 2.4, 33.4, 1), v(d * 3.4, 25.4, 1.2), v(0, 0, 1), 3, .7, d < 0 ? LAPIS : LAPIS);
         s.bar(v(d * 2.6, 32.4, 1.1), v(d * 3.6, 26, 1.4), v(0, 0, 1), 1, .9, GOLD);
      }
      s.box(-2.8, 32.6, -2.8, 2.8, 34, 2.8, LAPIS);
      s.limb(v(-2.8, 33.2, 2.9), v(2.8, 33.2, 2.9), .8, GOLD);
      s.shard(v(0, 33, 3), v(0, 36.2, 3.6), 1, SUN3);
      s.bone("tears", "head", v(0, 30, 3));
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(d * 1.3, 30.2, 3.1), v(d * 1.5, 27, 3.1), .5, TEAR);
         s.box(d * 1.5 - .4, 26, 2.9, d * 1.5 + .4, 26.9, 3.4, TEAR);
      }
      for (int i = 0; i < 5; i++) {
         double x = -3.2 + i * 1.6;
         s.bone("veil" + i, "head", v(x * .7, 33.4, -2.6));
         s.bar(v(x * .7, 33.8, -2.6), v(x * 1.3, 14 - 3 * hash(i, 1, 4), -5.4), v(1, 0, 0), 1.9, .4, i % 2 == 0 ? LINEN : LINEND);
      }
      for (int d = -1; d <= 1; d += 2) {
         double x = d * 4.5;
         s.bone("blade" + side(d), "fore" + side(d), v(x, 16, 6));
         s.limb(v(x, 16, 4), v(x, 16, 9.4), 1, WOOD);
         s.box(x - .8, 15.4, 9, x + .8, 16.6, 9.8, GOLD);
         double[] p = v(x, 16, 9.6);
         for (int i = 0; i < 6; i++) {
            double a = -.5 + i * .5;
            double[] q = v(x, p[1] + Math.sin(a) * 2.3, p[2] + Math.cos(a) * 2.3);
            s.bar(p, q, v(0, Math.cos(a), -Math.sin(a)), 1.9 - .22 * i, .5, i < 2 ? BRONZED : BRONZE);
            p = q;
         }
      }
   }

   /** A bronze mirror as tall as his breast on both arms: bone mirror with face (shines), rays. Blindfolded. */
   private static void mirrorman(SculptProps s) {
      person(s, 1.02, 1.2, BRONZED, LINEND);
      s.bone("giltH", "head", v(0, 28, 0));
      s.box(-2.7, 30.2, -2.8, 2.7, 32, 2.5, GOLD);
      s.box(-2.9, 27.7, 1.6, 2.9, 29.6, 2.7, LINEN);
      s.bar(v(-2, 28.8, -2.8), v(-3, 23, -4.2), v(1, 0, 0), 1.3, .4, LINEN);
      s.bar(v(-.6, 28.8, -2.8), v(.4, 24, -4.6), v(1, 0, 0), 1.3, .4, LINEND);
      for (int i = 0; i < 7; i++) {
         double a = Math.PI * (i + .5) / 7;
         s.shard(v(Math.cos(a) * 2.6, 31.4 + Math.sin(a) * .6, -.4), v(Math.cos(a) * 5.4, 31.6 + Math.sin(a) * 4.6, -1), 1, i % 2 == 0 ? GOLD : BRONZE);
      }
      s.bone("mirror", "body", v(0, 17, 7.4));
      s.disc(v(0, 17.6, 8.6), v(0, 0, 1), 6.6, .9, 11, BRONZED);
      s.ring(v(0, 17.6, 9), v(0, 0, 1), 6.5, 1.3, 1.5, 20, GOLD, 0);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12;
         s.shard(v(Math.cos(a) * 6.9, 17.6 + Math.sin(a) * 6.9, 9), v(Math.cos(a) * (i % 3 == 0 ? 10 : 8.6), 17.6 + Math.sin(a) * (i % 3 == 0 ? 10 : 8.6), 8.6), 1.3, i % 3 == 0 ? GOLD : BRONZE);
      }
      s.limb(v(-5.6, 15.4, 6.6), v(5.6, 15.4, 6.6), 1, WOOD);
      s.limb(v(0, 11.6, 7.4), v(0, 23.6, 7.4), 1, WOOD);
      s.bone("face", "mirror", v(0, 17.6, 9.2));
      s.disc(v(0, 17.6, 9.3), v(0, 0, 1), 5.7, .5, 11, GLASS);
      s.bone("dull", "mirror", v(0, 17.6, 9.2));
      s.disc(v(0, 17.6, 9.25), v(0, 0, 1), 5.7, .45, 11, BRONZE);
      s.limb(v(-3, 20.6, 9.5), v(1.4, 15, 9.5), .4, BRONZED);
   }

   /** Bones body, shellL, shellR (open when it lies on its back), head with jawL/R, leg0 to leg5, ball (turns). */
   private static void scarab(SculptProps s) {
      s.bone("body", "root", v(0, 6, 0));
      s.box(-5.6, 3.4, -8, 5.6, 7, 5.4, SHELLD);
      s.box(-4.6, 2.6, -6.6, 4.6, 3.6, 4.4, BRONZED);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("shell" + side(d), "body", v(d * 1, 9.6, 2));
         for (int i = 0; i < 4; i++) {
            double z = 2.4 - i * 3, w = 6.8 - Math.abs(i - 1.3) * .9;
            s.bar(v(d * .3, 10.6 - .6 * Math.abs(i - 1.2), z - 1.4), v(d * w * .66, 9.4 - .5 * Math.abs(i - 1.2), z - 1.4), v(0, 0, 1), 3.2, 1.3, i % 2 == 0 ? SHELL : SHELLD);
            s.bar(v(d * w * .6, 9.6 - .5 * Math.abs(i - 1.2), z - 1.4), v(d * w, 5.6, z - 1.4), v(0, 0, 1), 3.2, 1.2, SHELL);
         }
         s.limb(v(d * .8, 11, 2.6), v(d * .8, 9.4, -8), .7, GOLD);
         s.limb(v(d * 4.4, 9.9, 2), v(d * 3.6, 8.6, -7), .6, GOLD);
      }
      s.bar(v(-5, 8.6, 4.2), v(5, 8.6, 4.2), v(0, 0, 1), 3.6, 3.2, SHELL);
      s.limb(v(-5.2, 10.3, 3), v(5.2, 10.3, 3), .7, GOLD);
      s.bone("gilt", "body", v(0, 10.6, 4));
      s.disc(v(0, 10.4, 4.2), v(0, 1, .1), 1.7, .7, 7, SUN3);
      s.bone("head", "body", v(0, 7, 6));
      s.box(-3, 5.4, 5.6, 3, 8.6, 9, SHELLD);
      for (int i = -2; i <= 2; i++) {
         s.shard(v(i * 1.3, 7.4, 8.4), v(i * 1.8, 8.6 - .3 * Math.abs(i), 11.6), 1.2, GOLD);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 2.6 - .6, 7, 7.4, d * 2.6 + .6, 8.2, 8.6, EYE);
         s.bone("jaw" + side(d), "head", v(d * 1.8, 5.8, 9));
         s.limb(v(d * 1.8, 5.8, 8.6), v(d * 3, 5.6, 11.6), 1.1, BRONZE);
         s.shard(v(d * 3, 5.6, 11.2), v(d * .8, 5.4, 14), 1.1, BRONZE);
      }
      for (int i = 0; i < 6; i++) {
         int d = i % 2 == 0 ? -1 : 1;
         double z = 3.6 - (i / 2) * 4;
         s.bone("leg" + i, "body", v(d * 5, 5, z));
         s.limb(v(d * 5, 5, z), v(d * 8.6, 6.6, z + (1 - i / 2) * 1.4), 1.3, SHELLD);
         s.limb(v(d * 8.6, 6.6, z + (1 - i / 2) * 1.4), v(d * 10.4, .4, z + (1 - i / 2) * 2.6), 1, BRONZED);
         s.shard(v(d * 9.4, 4, z + (1 - i / 2) * 2), v(d * 10.8, 3, z + (1 - i / 2) * 2.4), .8, GOLD);
      }
      s.bone("ball", "root", v(0, 7.4, 18.4));
      for (int i = 0; i < 26; i++) {
         double y = 1 - 2 * (i + .5) / 26, a = i * 2.39996, q = Math.sqrt(1 - y * y), r = 6.4;
         double[] n = v(Math.cos(a) * q, y, Math.sin(a) * q), sd = Sculpt.norm(Sculpt.cross(n, Math.abs(y) > .9 ? v(1, 0, 0) : v(0, 1, 0))), up = Sculpt.cross(sd, n), c = v(n[0] * r, 7.4 + n[1] * r, 18.4 + n[2] * r);
         s.bar(v(c[0] - up[0] * 1.7, c[1] - up[1] * 1.7, c[2] - up[2] * 1.7), v(c[0] + up[0] * 1.7, c[1] + up[1] * 1.7, c[2] + up[2] * 1.7), sd, 3.2, 1.1, i % 4 == 0 ? EMBER : i % 2 == 0 ? CLAYD : SANDD);
      }
      s.box(-4, 3.4, 14.4, 4, 11.4, 22.4, EMBER);
   }

   /** Two heads taller than the rest, veiled; bone pole with canopy: c0 to c11 are its ribs and cloths, folding at the crown. */
   private static void canopist(SculptProps s) {
      person(s, 1.5, 1.45, LAPIS, LINEND);
      s.bone("giltH", "head", v(0, 40, 0));
      s.box(-2.7, 37, 1.5, 2.7, 44, 2.9, GOLD);
      s.box(-2, 41, 2.8, 2, 41.8, 3.2, DARK);
      s.box(-1.7, 41.1, 3.0, -.7, 41.7, 3.4, EYE);
      s.box(.7, 41.1, 3.0, 1.7, 41.7, 3.4, EYE);
      s.box(-3, 43, -3, 3, 45, 3, GOLD);
      s.box(-2.4, 45, -2.4, 2.4, 47.6, 2.4, TEAL);
      s.box(-1.8, 47.4, -1.8, 1.8, 48.6, 1.8, GOLD);
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 3, 44, 0), v(d * 4.6, 32, .6), v(0, 0, 1), 5, .8, LINEN);
         for (int k = 0; k < 2; k++) {
            s.bar(v(d * (4 + k * 1.2), 36.4 - k * 1.4, 0), v(d * (9 + k * .6), 33.4 - k * 2, 0), v(0, 0, 1), 8 - k, 1.1, k == 0 ? GOLD : TEAL);
         }
      }
      double x = -7;
      s.bone("pole", "foreR", v(x, 22.6, 6));
      s.limb(v(x, -20, 6), v(x, 72, 6), 1.8, WOOD);
      for (int i = 0; i < 4; i++) {
         s.ring(v(x, 4 + i * 16, 6), v(0, 1, 0), 1.3, .5, 1.4, 8, GOLD, 0);
      }
      s.shard(v(x, 70, 6), v(x, 84, 6), 3.2, GOLD);
      s.disc(v(x, 72, 6), v(0, 1, 0), 3.4, 1.4, 8, BRONZE);
      s.shard(v(x, -18, 6), v(x, -25, 6), 2.6, BRONZED);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12, c = Math.cos(a), si = Math.sin(a);
         s.bone("c" + i, "pole", v(x + c * 2, 71, 6 + si * 2));
         double[] p = v(x + c * 2, 71.4, 6 + si * 2), q = v(x + c * 26, 65.4, 6 + si * 26), r = v(x + c * 46, 57.6, 6 + si * 46);
         s.limb(p, q, .9, GOLD);
         s.limb(q, r, .8, GOLD);
         double b = a + Math.PI / 12, cb = Math.cos(b), sb = Math.sin(b);
         s.bar(v(x + cb * 2, 71, 6 + sb * 2), v(x + cb * 25, 65.4, 6 + sb * 25), v(-sb, 0, cb), 8.6, .5, i % 2 == 0 ? LAPIS : LINEN);
         s.bar(v(x + cb * 24, 65.6, 6 + sb * 24), v(x + cb * 45, 57.4, 6 + sb * 45), v(-sb, 0, cb), 19, .5, i % 2 == 0 ? LAPIS : LINEN);
         s.bar(v(x + cb * 44.6, 57.8, 6 + sb * 44.6), v(x + cb * 45.6, 53.6 - (i % 2), 6 + sb * 45.6), v(-sb, 0, cb), 20, .4, i % 2 == 0 ? GOLD : TEAL);
         s.box(r[0] - .9, r[1] - 5, r[2] - .9, r[0] + .9, r[1] - 3, r[2] + .9, GOLD);
      }
   }

   /**
    * Seven blocks and a half of grave digger: a standing coffin of stone for a body, whose doors doorL and doorR open on what it kept
    * a place for (bone inside). Bones hips, legL/R, shinL/R, chest, head with halo and eyes, armL/R, foreL/R, spade, sash0 to sash5.
    */
   private static void undertaker(SculptProps s) {
      for (int d = -1; d <= 1; d += 2) {
         String n = side(d);
         s.bone("leg" + n, "root", v(d * 10, 44, 0));
         s.limb(v(d * 10, 46, 0), v(d * 12, 23, 1), 13, STONE);
         s.bar(v(d * 11, 43, 7), v(d * 12, 26, 7.6), v(1, 0, 0), 10, 2, BRONZE);
         s.bone("shin" + n, "leg" + n, v(d * 12, 23, 1));
         s.limb(v(d * 12, 24, 1), v(d * 12.6, 5, 0), 11, STONED);
         s.disc(v(d * 12, 24, 7.6), v(0, .1, 1), 5, 2.6, 7, GOLD);
         s.bar(v(d * 12, 20, 6.4), v(d * 12.6, 5, 6), v(1, 0, 0), 8, 2, BRONZE);
         for (int i = 0; i < 3; i++) {
            s.box(d * 12.4 - 6.4, 7 + i * 5, -6, d * 12.4 + 6.4, 8.4 + i * 5, 6.6, i == 1 ? TEAL : GOLD);
         }
         s.box(d * 12.6 - 7, 0, -8, d * 12.6 + 7, 6, 11, STONED);
         for (int k = -1; k <= 1; k++) {
            s.box(d * 12.6 + k * 4.4 - 1.8, 0, 10, d * 12.6 + k * 4.4 + 1.8, 4, 14.4, BRONZE);
         }
      }
      s.bone("hips", "root", v(0, 46, 0));
      s.box(-15, 41, -9, 15, 51, 9, STONED);
      s.box(-16, 48, -10, 16, 52, 10, GOLD);
      for (int i = 0; i < 6; i++) {
         double x = -12.5 + i * 5;
         s.bone("sash" + i, "hips", v(x, 48, 10));
         s.bar(v(x, 49, 10), v(x * 1.06, 18 + 6 * Math.abs(i - 2.5) - 2 * hash(i, 1, 1), 13), v(1, 0, 0), 5.2, .9, i % 2 == 0 ? LINEN : LAPIS);
         s.bar(v(x, 49, -10), v(x * 1.1, 14 + 4 * hash(i, 2, 1), -14), v(1, 0, 0), 5.2, .9, i % 2 == 0 ? LINEND : LINEN);
      }
      // the coffin: broad at the shoulders, its back and sides
      s.bone("chest", "hips", v(0, 51, 0));
      s.box(-14, 51, -11, 14, 62, -7, STONE);
      s.box(-18, 60, -12, 18, 95, -7, STONE);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d < 0 ? -15 : 11, 51, -8, d < 0 ? -11 : 15, 64, 8, STONE);
         s.box(d < 0 ? -20 : 15, 62, -9, d < 0 ? -15 : 20, 95, 9, STONE);
         s.box(d < 0 ? -20.6 : 14.6, 70, -9.6, d < 0 ? -14.6 : 20.6, 72.4, 9.6, GOLD);
         s.box(d < 0 ? -20.6 : 14.6, 84, -9.6, d < 0 ? -14.6 : 20.6, 86.4, 9.6, GOLD);
      }
      s.box(-20, 94, -11, 20, 99, 10, STONED);
      s.box(-21, 97.6, -12, 21, 100, 11, GOLD);
      s.box(-14, 51, -8, 14, 54, 8, STONED);
      // signs down its back
      for (int i = 0; i < 5; i++) {
         for (int k = -1; k <= 1; k++) {
            s.box(k * 9 - 2.6, 64 + i * 6, -12.8, k * 9 + 2.6, 67.6 + i * 6, -11.8, (i + k) % 2 == 0 ? TEAL : GOLD);
         }
      }
      s.bone("inside", "chest", v(0, 76, -4));
      s.box(-13, 56, -7.4, 13, 93, -6.6, DARK);
      s.ring(v(0, 77, -5), v(0, 0, 1), 9.4, 1.6, 2, 22, SUN3, 0);
      s.ring(v(0, 77, -4.4), v(0, 0, 1), 6.6, .8, 1.4, 18, SUN2, 0);
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10;
         s.shard(v(Math.cos(a) * 11, 77 + Math.sin(a) * 11, -5.4), v(Math.cos(a) * 15, 77 + Math.sin(a) * 15, -5.4), 1.6, SUN3);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.bone("door" + side(d), "chest", v(d * 15, 74, 9));
         for (int i = 0; i < 5; i++) {
            double y0 = 54 + i * 8, w = i == 0 ? 11 : i == 1 ? 14 : 15.4;
            s.box(d < 0 ? -w : .3, y0, 7.4, d < 0 ? -.3 : w, y0 + 7.6, 10.4, i % 2 == 0 ? BRONZE : BRONZED);
            s.box(d < 0 ? -w + .8 : 1.2, y0 + 3, 10.2, d < 0 ? -1.2 : w - .8, y0 + 4.4, 11.2, i % 2 == 0 ? LAPIS : GOLD);
         }
         // half a sun on each leaf
         for (int i = 0; i < 6; i++) {
            double a = Math.PI * (i + .5) / 6, si = Math.sin(a), c = Math.cos(a);
            s.bar(v(d * si * 3.4, 77 + c * 3.4, 11.4), v(d * si * 6.6, 77 + c * 6.6, 11.4), v(c, -d * si, 0), 3.4, 1.4, GOLD);
            s.shard(v(d * si * 7, 77 + c * 7, 11.2), v(d * si * 11.6, 77 + c * 11.6, 11.2), 1.6, SUN3);
         }
      }
      // a head that is a dark round thing with light at its rim: what the sun would look like, put out
      s.bone("head", "chest", v(0, 100, 0));
      s.limb(v(0, 98, 0), v(0, 104, 1), 8, STONED);
      s.disc(v(0, 111, 2), v(0, 0, 1), 9, 4, 14, STONED);
      s.disc(v(0, 111, 4), v(0, 0, 1), 7.6, 1.6, 12, DARK);
      s.ring(v(0, 111, 3), v(0, 0, 1), 9.4, 1.4, 4.6, 24, GOLD, 0);
      s.bone("eyes", "head", v(0, 111, 5));
      s.box(-4.4, 111, 4.6, -1.6, 112.2, 5.6, SUN);
      s.box(1.6, 111, 4.6, 4.4, 112.2, 5.6, SUN);
      s.bone("halo", "head", v(0, 111, 1));
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * 2 * i / 16;
         s.shard(v(Math.cos(a) * 10.6, 111 + Math.sin(a) * 10.6, 1), v(Math.cos(a) * (i % 2 == 0 ? 17 : 13.6), 111 + Math.sin(a) * (i % 2 == 0 ? 17 : 13.6), 0), 1.8, i % 2 == 0 ? SUN2 : SUN3);
      }
      for (int d = -1; d <= 1; d += 2) {
         String n = side(d);
         s.bone("arm" + n, "chest", v(d * 23, 91, 0));
         s.bar(v(d * 17, 99, 0), v(d * 30, 92, 0), v(0, 0, 1), 20, 3, GOLD);
         s.bar(v(d * 18, 95, 0), v(d * 31, 86, 0), v(0, 0, 1), 17, 3, TEAL);
         s.limb(v(d * 24, 92, 0), v(d * 28, 67, 2), 10, STONE);
         s.bone("fore" + n, "arm" + n, v(d * 28, 67, 2));
         s.disc(v(d * 28.6, 67, 1), v(d, 0, 0), 6, 4, 7, GOLD);
         s.limb(v(d * 28, 67, 2), v(d * 25, 55, 18), 10.4, HAND);
         s.limb(v(d * 27, 63, 7), v(d * 25.6, 57.6, 14.6), 12, BRONZE);
         s.box(d * 25 - 6, 48, 16, d * 25 + 6, 59, 25, HANDD);
         for (int k = 0; k < 4; k++) {
            s.box(d * 25 - 6 + k * 3.1, 47, 23, d * 25 - 3.4 + k * 3.1, 56, 27.4, HAND);
         }
      }
      // a spade longer than it is tall
      s.bone("spade", "foreR", v(-25, 53, 21));
      s.limb(v(-25, 118, 21), v(-25, 12, 21), 3.2, WOOD);
      s.limb(v(-31, 118, 21), v(-19, 118, 21), 3.2, BRONZED);
      for (double y : new double[] {112, 84, 40, 24}) {
         s.ring(v(-25, y, 21), v(0, 1, 0), 2.4, .9, 2.4, 9, GOLD, 0);
      }
      s.bar(v(-25, 22, 21), v(-25, 2, 21), v(1, 0, 0), 19, 2, BRONZE);
      s.bar(v(-25, 4, 21), v(-25, -7, 21), v(1, 0, 0), 13, 1.8, BRONZE);
      s.shard(v(-25, -5, 21), v(-25, -13, 21), 8, BRONZED);
      s.bar(v(-25, 18, 22.2), v(-25, 0, 22.2), v(1, 0, 0), 5, .8, GOLD);
      for (int i = 0; i < 6; i++) {
         s.box(-33 + i * 2.8, 5 + 3 * hash(i, 1, 9), 22, -31 + i * 2.8, 8 + 3 * hash(i, 1, 9), 23.2, i % 2 == 0 ? SAND : SANDD);
      }
   }
}
