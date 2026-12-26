package com.sololeveling;

import static com.sololeveling.GateC2Shapes.CRYSTAL;
import static com.sololeveling.GateC2Shapes.CRYSTALL;
import static com.sololeveling.GateC2Shapes.EYES;
import static com.sololeveling.GateC2Shapes.GLOW;
import static com.sololeveling.GateC2Shapes.HOT;
import static com.sololeveling.GateC2Shapes.LINE;
import static com.sololeveling.GateC2Shapes.RAW;
import static com.sololeveling.GateC2Shapes.SALT;
import static com.sololeveling.GateC2Shapes.SALTD;
import static com.sololeveling.GateC2Shapes.SALTR;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/** Those of the Salt Saints who get up, and the one who makes them. Sixteenths of a block, feet at 0, faces to the south. */
final class GateC2Bodies {
   static final Mat COAT = mat(Sculpt.CLOTH, 0, .1, 0x2b3a48, 0x24323e, 0x344656), COATD = mat(Sculpt.CLOTH, 0, .1, 0x1c2630, 0x18212a, 0x222d38), APRON = mat(Sculpt.CLOTH, 0, .2, 0x4a5a44, 0x40503c, 0x566850), STRAP = mat(Sculpt.CLOTH, 0, .2, 0x5a3c28, 0x4c3220, 0x6a4832),
      BOOT = mat(Sculpt.CLOTH, 0, .2, 0x2a2420, 0x221d1a, 0x342c28), SKIN = mat(Sculpt.ROCK, .1, .5, 0xe6d8d0, 0xdccdc4, 0xf0e4dc), IRON = mat(Sculpt.METAL, 0, .9, 0x8a929a, 0x78808a, 0x9ca4ac), EDGE = mat(Sculpt.METAL, .1, 1, 0xd0d8de, 0xc0c8d0),
      HAFT = mat(Sculpt.PLANK, 0, .2, 0x6a4a30, 0x5c3f28, 0x785638), BRASS = mat(Sculpt.METAL, .02, .9, 0xb0843c, 0x9c7434, 0xc0924a), LAMP = mat(Sculpt.GLOW, 5, 0, 0xffe2b0);

   private GateC2Bodies() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "baker", "washer", "porter" -> trade(s, name);
         case "chipling" -> chipling(s);
         case "hand" -> hand(s);
         case "likeness" -> likeness(s);
         case "carver" -> carver(s);
         default -> {
         }
      }
   }

   private static String side(int d) {
      return d < 0 ? "R" : "L";
   }

   // ---------------------------------------------------------------- neighbours, 33 high

   /** Bones: hips, chest, head, face, glow, armR/L, foreR/L, legR/L or skirt, tool (in the right hand; the porter's sack hangs on the chest). */
   static void trade(SculptProps s, String name) {
      int look = name.equals("baker") ? 1 : name.equals("washer") ? 0 : 2;
      Mat a = look == 1 ? SALT : look == 0 ? SALTR : SALT, b = look == 1 ? SALTR : look == 0 ? SALT : SALTD;
      double big = look == 2 ? 1.18 : 1;
      s.at(0, 0, 0, 0, 1);
      s.bone("hips", "root", v(0, 14, 0));
      s.box(-3.2 * big, 12, -2.2, 3.2 * big, 15.4, 2.4, a);
      if (look == 0) {
         s.bone("skirt", "hips", v(0, 14, 0));
         for (int i = 0; i < 12; i++) {
            double q = Math.PI * i / 6, c = Math.cos(q), w = Math.sin(q);
            s.bar(v(c * 3, 15, w * 2.3), v(c * 5.4, .1, w * 5), v(-w, 0, c), 3, .8, i % 3 == 0 ? b : a);
         }
      }
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "hips", v(d * 1.9 * big, 13, 0));
         s.limb(v(d * 1.9 * big, 14, 0), v(d * 2.1 * big, 1, 0), 3.2 * big, b);
         s.box(d * 2.1 * big - 1.6, 0, -1.8, d * 2.1 * big + 1.6, 1.8, 3.2, a);
      }
      s.bone("chest", "hips", v(0, 15, 0));
      s.box(-3.6 * big, 14.6, -2.4, 3.6 * big, 20, 2.4, a);
      s.box(-4.1 * big, 19, -2.6, 4.1 * big, 25, 2.6, a);
      s.box(-2.8, 9 + (look == 2 ? 4 : 0), 2.3, 2.8, 23.4, 3.2, b);
      s.box(-3.4, 24, -2, 3.4, 25.4, 2, b);
      if (look == 1) {
         for (int i = 0; i < 7; i++) {
            s.box(-2.6 + 5 * hash(i, 1, 3), 10 + 11 * hash(i, 2, 3), 3.1, -1.8 + 5 * hash(i, 1, 3), 10.8 + 11 * hash(i, 2, 3), 3.5, SALTD);
         }
      }
      s.bone("glow", "chest", v(0, 20.5, 3));
      for (int i = 0; i < 6; i++) {
         double q = i * 1.05, l = 1.5 + 1.4 * hash(i, 4, 3);
         s.limb(v(0, 20.5, 3.3), v(Math.cos(q) * l, 20.5 + Math.sin(q) * l, 3.3), .6, GLOW);
      }
      s.bone("head", "chest", v(0, 25.4, 0));
      s.box(-2.6, 26, -2.4, 2.6, 32, 2.5, SALT);
      s.box(-1.8, 24.8, -1.5, 1.8, 26.4, 1.7, SALT);
      GateC2Shapes.hair(s, look, 26, 0, a, b);
      if (look == 1) {
         // a tall soft cap
         s.box(-3, 32, -2.8, 3, 35.4, 2.8, SALT);
         s.box(-2.2, 35, -2.8, 3.4, 37, 2.2, SALTR);
      }
      s.bone("face", "head", v(0, 28, 2.5));
      s.box(-.5, 27.8, 2.4, .5, 29.6, 3.4, SALT);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 1.35 - .6, 29.2, 2.45, d * 1.35 + .6, 30, 2.75, EYES);
         s.bar(v(d * .7, 30.6, 2.7), v(d * 2.1, 30.4, 2.7), v(0, 0, 1), .4, .5, LINE);
      }
      s.box(-1.1, 26.8, 2.45, 1.1, 27.2, 2.7, LINE);
      for (int d = -1; d <= 1; d += 2) {
         double x = d * 5 * big;
         s.bone("arm" + side(d), "chest", v(x, 24, 0));
         s.box(x - 1.5, 17.6, -1.5, x + 1.5, 25, 1.5, a);
         s.box(x - 1.7, 17.4, -1.7, x + 1.7, 18.8, 1.7, b);
         s.bone("fore" + side(d), "arm" + side(d), v(x, 18.4, 0));
         s.box(x - 1.2, 12.6, -1.2, x + 1.2, 18, 1.2, SALT);
         s.box(x - 1.4, 11, -1.3, x + 1.4, 13, 1.5, SALT);
      }
      double x = -5 * big;
      if (look == 1) {
         // a peel, the long shovel for loaves
         s.bone("tool", "foreR", v(x, 12, 0));
         s.limb(v(x, 12, -10), v(x, 12, 26), 1, SALTD);
         s.box(x - 3, 11.6, 26, x + 3, 12.4, 36, SALTR);
         s.box(x - 2.2, 11.5, 36, x + 2.2, 12.3, 38, SALTR);
         s.box(x - 1.6, 12.4, 29, x + 1.6, 14, 33, SALT);
      } else if (look == 0) {
         // a sheet, wrung to a rope and heavy with salt
         s.bone("tool", "foreR", v(x, 12, 0));
         for (int i = 0; i < 8; i++) {
            s.box(x - 1.1 - .1 * i, 12 - i * 2.4 - 2.4, -.9 - .1 * i + (i % 2) * .3, x + 1.1 + .1 * i, 12 - i * 2.4, .9 + .1 * i + (i % 2) * .3, i % 2 == 0 ? SALT : SALTR);
         }
         s.shard(v(x, -4, 0), v(x, -12, 0), 4.4, SALT);
      } else {
         s.bone("tool", "chest", v(0, 25, -4));
         s.box(-5.4, 20, -10.4, 5.4, 31, -2.6, SALTD);
         s.box(-4.4, 18.6, -9.6, 4.4, 32, -3.4, SALTR);
         s.box(-1.6, 31.6, -8, 1.6, 34, -5, SALTD);
         for (int i = 0; i < 5; i++) {
            s.shard(v(-3 + i * 1.5, 31, -6.4), v(-4 + i * 2, 33 + 2 * hash(i, 1, 1), -6.6), 1.4, CRYSTALL);
         }
      }
   }

   // ---------------------------------------------------------------- what falls from the chisel, 14 high

   private static void chipling(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("body", "root", v(0, 7, 0));
      s.shard(v(0, 6.4, -7), v(0, 8.4, 7.4), 6, SALTR);
      s.shard(v(-1.6, 7, -4), v(-3.4, 14.6, -7.4), 2.8, CRYSTAL);
      s.shard(v(1.2, 7.4, -2), v(2.6, 15.6, -5), 3, SALT);
      s.shard(v(0, 7, 2), v(.4, 12.4, -.6), 2.4, CRYSTALL);
      s.bone("head", "body", v(0, 8.4, 5));
      s.shard(v(0, 8.8, 3.4), v(0, 7.4, 11.4), 4, SALT);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 1.3 - .5, 8.6, 6.9, d * 1.3 + .5, 9.5, 7.8, EYES);
      }
      s.bone("jaw", "head", v(0, 7, 4.6));
      s.shard(v(0, 6.4, 4), v(0, 5.6, 9.6), 2.6, SALTD);
      for (int i = 0; i < 4; i++) {
         int d = i % 2 * 2 - 1;
         double z = i < 2 ? 4 : -4;
         s.bone("leg" + i, "body", v(d * 2, 6.8, z));
         s.shard(v(d * 1.6, 6.6, z), v(d * 6.4, 8.4, z * 1.4), 1.9, SALTR);
         s.shard(v(d * 6, 8.8, z * 1.35), v(d * 7.4, 0, z * 1.7), 1.7, i == 1 ? CRYSTALL : SALT);
      }
   }

   // ---------------------------------------------------------------- a hand, 27 high: it walks on its fingers

   private static void hand(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("palm", "root", v(0, 14, 0));
      s.box(-6.4, 12, -6, 6.4, 17, 6, SALT);
      s.box(-5.4, 16.4, -5.4, 5.4, 18.4, 4.6, SALT);
      for (int i = 0; i < 4; i++) {
         s.box(-5.6 + i * 3, 17, 3.6, -3.4 + i * 3, 19, 6.4, SALTR);
      }
      // the wrist stands up behind, broken off
      s.bone("wrist", "palm", v(0, 16, -5));
      s.bar(v(0, 14, -5), v(0, 23, -9.4), v(1, 0, 0), 8.4, 6.6, SALT);
      for (int i = 0; i < 9; i++) {
         double q = i * .7;
         s.shard(v(Math.cos(q) * 2.6, 21, -8.6 + Math.sin(q) * 2), v(Math.cos(q) * 3.6, 24 + 4.4 * hash(i, 1, 8), -10.4 + Math.sin(q) * 2.6), 2.4, i % 3 == 0 ? CRYSTAL : i % 3 == 1 ? SALTR : RAW);
      }
      s.limb(v(-3, 18.4, -2), v(1, 18.7, 3), .5, GLOW);
      s.limb(v(1, 18.7, 3), v(3.6, 18.5, -1), .5, GLOW);
      // four fingers to walk on; the first holds the chisel with the thumb
      double[][] root = {{-5.4, 14, 4.6}, {-1.9, 14, 6}, {1.9, 14, 6}, {5.4, 14, 4}};
      for (int i = 0; i < 4; i++) {
         double[] r = root[i], k = v(r[0] * 1.5, 17.6, r[2] + 5.4), t = v(r[0] * 1.8, .4, r[2] + 7.4);
         s.bone("f" + i, "palm", r);
         s.limb(r, k, 3.2, SALT);
         s.box(k[0] - 1.8, k[1] - 1.8, k[2] - 1.8, k[0] + 1.8, k[1] + 1.6, k[2] + 1.8, SALTR);
         s.bone("t" + i, "f" + i, k);
         s.limb(k, mix(k, t, .55), 2.8, SALT);
         s.limb(mix(k, t, .5), t, 2.3, SALT);
         s.box(t[0] - 1, t[1] - .4, t[2] + .4, t[0] + 1, t[1] + 1.8, t[2] + 1.5, SALTR);
      }
      for (int d = -1; d <= 1; d += 2) {
         double[] r = v(d * 5.4, 13, -4), k = v(d * 9.4, 14.6, -7), t = v(d * 10.6, .4, -8);
         s.bone("p" + side(d), "palm", r);
         s.limb(r, k, 3.2, SALT);
         s.limb(k, t, 2.7, SALTR);
      }
      s.bone("chisel", "palm", v(0, 13, 6));
      s.limb(v(0, 15, -2), v(0, 12, 12), 1.8, HAFT);
      s.limb(v(0, 12.2, 11), v(0, 9.6, 22), 1.5, IRON);
      s.bar(v(0, 9.8, 21), v(0, 8.8, 25.6), v(1, 0, 0), 3.4, .7, EDGE);
   }

   // ---------------------------------------------------------------- the Likeness, 48 high

   private static void mask(SculptProps s, String name, double[] c, double turn, int kind) {
      s.bone(name, "head", v(0, 42, 0));
      double a = Math.toRadians(turn), dx = Math.sin(a), dz = Math.cos(a), sx = dz, sz = -dx;
      java.util.function.BiFunction<double[], Double, double[]> at = (p, out) -> v(c[0] + sx * p[0] + dx * out, c[1] + p[1], c[2] + sz * p[0] + dz * out);
      double[] side = v(sx, 0, sz);
      // a shell of five staves, brow, nose, lids, mouth
      for (int i = -2; i <= 2; i++) {
         double h = i == 0 ? 5.4 : Math.abs(i) == 1 ? 5 : 3.6;
         s.bar(at.apply(new double[] {i * 1.55, -h * .92}, -Math.abs(i) * .55), at.apply(new double[] {i * 1.55, h * .86}, -Math.abs(i) * .55), side, 1.7, .9, kind == 1 ? SALTR : SALT);
      }
      s.bar(at.apply(new double[] {0, -.8}, .9), at.apply(new double[] {0, 1.9}, .5), side, .9, 1.2, SALT);
      for (int d = -1; d <= 1; d += 2) {
         s.bar(at.apply(new double[] {d * 1.0, 1.2}, .3), at.apply(new double[] {d * 2.7, kind == 2 ? .7 : 1.4}, 0.0), v(0, 1, 0), .5, .9, kind == 0 ? EYES : LINE);
         s.bar(at.apply(new double[] {d * .8, 2.5}, .4), at.apply(new double[] {d * 2.9, 2.3 + (kind == 2 ? -.6 : .2)}, 0.0), v(0, 1, 0), .4, .9, SALTD);
      }
      s.bar(at.apply(new double[] {-1.1, kind == 2 ? -3.3 : -2.9}, .4), at.apply(new double[] {1.1, -2.9}, .4), v(0, 1, 0), .6, .9, LINE);
      if (kind == 2) {
         s.bar(at.apply(new double[] {-2, 4}, .5), at.apply(new double[] {.4, .4}, .6), side, .4, .5, HOT);
         s.bar(at.apply(new double[] {.4, .4}, .6), at.apply(new double[] {2.4, -3}, .4), side, .4, .5, HOT);
      }
   }

   private static void likeness(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("skirt", "root", v(0, 24, 0));
      for (int ring = 0; ring < 2; ring++) {
         for (int i = 0; i < 14; i++) {
            double q = Math.PI * 2 * (i + ring * .5) / 14, c = Math.cos(q), w = Math.sin(q), y1 = ring == 0 ? 25 : 14, r1 = ring == 0 ? 3.6 : 6.4, r0 = ring == 0 ? 7 : 9.6 + hash(i, 2, 1);
            s.bar(v(c * r1, y1, w * r1 * .85), v(c * r0, ring == 0 ? 11 : 0, w * r0 * .9), v(-w, 0, c), ring == 0 ? 2.8 : 4.4, .9, (i + ring) % 3 == 0 ? SALTR : SALT);
         }
      }
      s.bone("chest", "skirt", v(0, 25, 0));
      s.box(-3.6, 23, -2.6, 3.6, 31, 2.8, SALT);
      s.box(-4.6, 30, -2.8, 4.6, 36, 3, SALT);
      for (int i = 0; i < 5; i++) {
         s.box(-.5, 25 + i * 2, 2.7, .5, 26 + i * 2, 3.4, i % 2 == 0 ? GLOW : SALTD);
      }
      s.bone("shawl", "chest", v(0, 36, 0));
      for (int i = 0; i < 13; i++) {
         double q = Math.PI * (-.12 + 1.24 * i / 12), c = Math.cos(q), w = -Math.sin(q);
         s.bar(v(c * 4.4, 37, w * 3), v(c * 8, 24 - 3 * Math.sin(Math.PI * i / 12), w * 6.4), v(-w, 0, c), 2.9, .8, i % 2 == 0 ? SALTR : SALTD);
         s.shard(v(c * 8, 24.4 - 3 * Math.sin(Math.PI * i / 12), w * 6.4), v(c * 8.4, 19 - 3 * Math.sin(Math.PI * i / 12), w * 6.8), 1, SALT);
      }
      s.bone("head", "chest", v(0, 37, 0));
      s.box(-1.7, 35.6, -1.6, 1.7, 38.4, 1.6, SALT);
      // where a face should be there is only rough stone
      s.box(-3, 38, -3, 3, 45.6, 2.6, SALTD);
      s.box(-3.6, 40, -4, 3.6, 47, .6, SALTR);
      s.box(-2, 46, -4.6, 2, 49.6, -1, SALTR);
      for (int i = 0; i < 3; i++) {
         double q = Math.PI * 2 * i / 3;
         mask(s, "m" + i, v(Math.sin(q) * 7.4, 42, Math.cos(q) * 7.4), Math.toDegrees(q), i);
      }
      for (int d = -1; d <= 1; d += 2) {
         double x = d * 5.8;
         s.bone("arm" + side(d), "chest", v(x, 34.6, 0));
         s.box(x - 1.5, 25, -1.5, x + 1.5, 35.6, 1.5, SALT);
         s.bone("fore" + side(d), "arm" + side(d), v(x, 25.4, 0));
         s.box(x - 1.2, 16, -1.2, x + 1.2, 25.4, 1.2, SALT);
         for (int f = 0; f < 4; f++) {
            s.shard(v(x - 1.2 + f * .8, 16.4, 0), v(x - 1.9 + f * 1.25, 9.6 + Math.abs(f - 1.5), .6), .9, f % 2 == 0 ? SALT : SALTR);
         }
      }
   }

   // ---------------------------------------------------------------- the Carver, 80 high

   /** Bones: hips, legR/L, shinR/L, tails, apron, chest, head, beard, face (wood, only at the end), armR/L, foreR/L, mallet, chisel, plane, xR/xL and yR/yL the spare hands. */
   private static void carver(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("hips", "root", v(0, 32, 0));
      s.box(-9, 28, -6, 9, 36, 6.4, COATD);
      s.box(-10, 31, -7, 10, 35, 8, STRAP);
      s.disc(v(0, 33, 8.4), v(0, 0, 1), 2.4, 1, 8, BRASS);
      for (int i = 0; i < 5; i++) {
         double x = -8.6 + i * 1.5;
         s.limb(v(x, 35, 8.6), v(x - .4, 25 - i % 2 * 2, 9.4), .9, i % 2 == 0 ? IRON : HAFT);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "hips", v(d * 5, 31, 0));
         s.limb(v(d * 5, 32, 0), v(d * 6.8, 16, 1.4), 8, COATD);
         s.bone("shin" + side(d), "leg" + side(d), v(d * 6.8, 17, 1.4));
         s.limb(v(d * 6.8, 18, 1.4), v(d * 7.2, 3, 0), 6.6, COATD);
         s.box(d * 7.2 - 4, 0, -4, d * 7.2 + 4, 5, 8, BOOT);
         s.box(d * 7.2 - 4.2, 4.4, -4.2, d * 7.2 + 4.2, 6.2, 4.6, STRAP);
         s.box(d * 7.2 - 4.1, .6, 6, d * 7.2 + 4.1, 2.4, 8.3, IRON);
      }
      s.bone("tails", "hips", v(0, 33, -5));
      for (int i = 0; i < 9; i++) {
         double x = -8.8 + i * 2.2;
         s.bar(v(x, 34, -5.8), v(x * 1.3, 11 + 4 * hash(i, 1, 9), -9), v(1, 0, 0), 2.9, .9, i % 3 == 1 ? COATD : COAT);
      }
      s.bone("apron", "hips", v(0, 34, 7.6));
      for (int i = 0; i < 7; i++) {
         double x = -7.2 + i * 2.4;
         s.bar(v(x, 34, 8), v(x * 1.2, 9 + 2 * hash(i, 4, 9), 10.4), v(1, 0, 0), 2.8, .9, i % 3 == 1 ? STRAP : APRON);
      }
      for (int i = 0; i < 16; i++) {
         double x = -7 + 14 * hash(i, 1, 31), y = 11 + 20 * hash(i, 2, 31);
         s.box(x, y, 10.7 - y * .08, x + 1.2, y + 1.2, 11.3 - y * .08, SKIN);
      }
      s.bone("chest", "hips", v(0, 35, 0));
      s.bar(v(0, 33, -.6), v(0, 50, 1), v(1, 0, 0), 17, 11, COAT);
      s.bar(v(0, 45, 0), v(0, 60, 4), v(1, 0, 0), 22, 13, COAT);
      s.bar(v(0, 57, 10.6), v(0, 35, 7.4), v(1, 0, 0), 13, 1, APRON);
      for (int i = 0; i < 16; i++) {
         double y = 37 + 18 * hash(i, 2, 32), x = -5.6 + 10 * hash(i, 1, 32);
         s.box(x, y, 7.9 + (y - 35) * .145, x + 1.2, y + 1.2, 8.7 + (y - 35) * .145, SKIN);
      }
      s.bar(v(-9, 60, 8), v(7, 36, 8.9), v(0, 0, 1), 1.2, 2.2, STRAP);
      // salt has grown over his shoulders, like snow on a roof
      for (int i = 0; i < 40; i++) {
         double x = -13 + 26 * hash(i, 1, 40), z = -7 + 13 * hash(i, 2, 40), b = 59 - Math.abs(x) * .28;
         s.shard(v(x, b - 2, z), v(x * 1.15, b + 2 + 8 * Math.pow(hash(i, 3, 40), 2) * (1 - Math.abs(x) / 20), z - 3), 2.6 + hash(i, 4, 40), hash(i, 5, 40) > .7 ? SALTR : SKIN);
      }
      s.bone("head", "chest", v(0, 60, 5));
      s.box(-5, 60, 2, 5, 73, 12, SKIN);
      s.box(-4, 58, 4, 4, 61, 12.6, SKIN);
      s.box(-3.5, 61, 11.6, 3.5, 73, 12.8, SKIN);
      s.box(-5.8, 70, 1, 5.8, 75.4, 11.8, STRAP);
      s.box(-6.6, 69.4, 1, 6.6, 71, 15.4, STRAP);
      s.box(-4.6, 75, 2, 4.6, 77, 10, STRAP);
      s.box(-2.2, 71, 12.6, 2.2, 76, 14.8, BRASS);
      s.bone("lamp", "head", v(0, 73.6, 15));
      s.disc(v(0, 73.6, 15.2), v(0, 0, 1), 1.9, 1, 8, LAMP);
      s.bone("beard", "head", v(0, 63, 12));
      for (int i = 0; i < 15; i++) {
         double x = -4.6 + 9.2 * i / 14, l = 6 + 10 * Math.exp(-x * x / 9) * (.7 + .5 * hash(i, 1, 50));
         s.shard(v(x, 63, 11.6 + hash(i, 2, 50) * 1.6), v(x * .7, 62 - l, 14 + hash(i, 2, 50) * 2), 1.8, i % 3 == 0 ? SALTR : SKIN);
      }
      s.bone("face", "head", v(0, 66, 12.8));
      s.box(-1.7, 63.6, 12.6, 1.7, 66.4, 15.2, GateC2Shapes.WOOD);
      s.box(-3.6, 61.4, 12.5, 3.6, 69.4, 13, GateC2Shapes.WOODL);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 2.3 - .8, 66.6, 12.9, d * 2.3 + .8, 67.4, 13.5, GateC2Shapes.WOODD);
         s.box(d * 2.4 - 1.2, 68.2, 12.9, d * 2.4 + 1.2, 68.8, 13.8, GateC2Shapes.WOODD);
         s.bar(v(d * 2.9, 64, 13.2), v(d * .4, 62.3, 13.2), v(0, 0, 1), .7, .8, GateC2Shapes.WOODD);
      }
      for (int d = -1; d <= 1; d += 2) {
         double x = d * 13;
         s.bone("arm" + side(d), "chest", v(x, 56, 3));
         s.box(x - 4, 40, -1, x + 4, 59, 7, COAT);
         s.bone("fore" + side(d), "arm" + side(d), v(x, 42, 3));
         s.box(x - 3.2, 26, -.2, x + 3.2, 42.6, 6.2, COATD);
         s.box(x - 3.6, 26, -.6, x + 3.6, 29, 6.6, STRAP);
         s.box(x - 2.8, 20.6, .2, x + 2.8, 26.4, 5.8, SKIN);
      }
      // held across the hand: forwards along z, so that a bare arm carries it level
      s.bone("mallet", "foreR", v(-13, 23.4, 3));
      s.limb(v(-13, 23.4, -5), v(-13, 23.4, 26), 2.2, HAFT);
      s.limb(v(-13, 33, 25), v(-13, 13, 25), 9.6, HAFT);
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(-13, 23.4 + d * 6.6, 25), v(-13, 23.4 + d * 8.6, 25), 10.6, IRON);
      }
      s.bone("chisel", "foreL", v(13, 23.4, 3));
      s.limb(v(13, 23.4, -12), v(13, 23.4, 4), 3.2, HAFT);
      s.limb(v(13, 23.4, -14), v(13, 23.4, -11.6), 4.4, BRASS);
      s.limb(v(13, 23.4, 3), v(13, 23.4, 27), 2.4, IRON);
      s.bar(v(13, 23.4, 26), v(13, 23.4, 36), v(1, 0, 0), 5.6, 1, EDGE);
      // it falls from his hand, and lies there
      s.bone("fallen", "root", v(-20, 9, 12));
      s.limb(v(-20, 9.6, -14), v(-20, 9.6, 16), 2.2, HAFT);
      s.limb(v(-30, 9.6, 16), v(-10, 9.6, 16), 9.6, HAFT);
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(-20 + d * 6.6, 9.6, 16), v(-20 + d * 8.6, 9.6, 16), 10.6, IRON);
      }
      // two spare hands on a frame at his back
      s.bone("frame", "chest", v(0, 50, -7));
      for (int x = -6; x <= 6; x += 12) {
         s.box(x - 1, 42, -8.4, x + 1, 58, -6, HAFT);
      }
      s.box(-8, 50, -8.6, 8, 52, -7, HAFT);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("x" + side(d), "chest", v(d * 5, 48, -7));
         s.limb(v(d * 5, 46, -7), v(d * 10, 70, -12), 1.8, HAFT);
         s.disc(v(d * 10, 70, -12), v(0, 0, 1), 2, 2.6, 7, BRASS);
         s.bone("y" + side(d), "x" + side(d), v(d * 10, 70, -12));
         s.limb(v(d * 10, 70, -12), v(d * 21, 79, -8), 1.6, HAFT);
         double hx = d * 23, hy = 81, hz = -6;
         s.box(hx - 2.8, hy - 3, hz - 1.5, hx + 2.8, hy + 3, hz + 1.5, SALT);
         for (int f = 0; f < 4; f++) {
            double[] k = v(hx - 2.2 + f * 1.45, hy + 6 - Math.abs(f - 1.5) * .6, hz + 1.6);
            s.limb(v(hx - 2.2 + f * 1.45, hy + 2.6, hz), k, 1.3, SALT);
            s.limb(k, v(k[0], k[1] + .4, k[2] + 3.4), 1.1, SALTR);
         }
         s.limb(v(hx - d * 2.4, hy - 1, hz), v(hx - d * 4.6, hy + 1.4, hz + 2.6), 1.4, SALT);
         s.limb(v(hx + d * .4, hy + 2, hz + 3), v(hx - d * .2, hy - 3, hz + 13), 1.1, IRON);
      }
   }
}
