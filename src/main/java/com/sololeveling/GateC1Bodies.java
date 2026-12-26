package com.sololeveling;

import static com.sololeveling.GateC1Shapes.BRASS;
import static com.sololeveling.GateC1Shapes.COLD;
import static com.sololeveling.GateC1Shapes.FLAME;
import static com.sololeveling.GateC1Shapes.LENS;
import static com.sololeveling.GateC1Shapes.MOTH;
import static com.sololeveling.GateC1Shapes.MOTHD;
import static com.sololeveling.GateC1Shapes.OLD;
import static com.sololeveling.GateC1Shapes.SILK;
import static com.sololeveling.GateC1Shapes.SILKD;
import static com.sololeveling.GateC1Shapes.WOOD;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/** The people of the Moth Observatory. Sixteenths of a block, feet at 0, faces to the south. */
final class GateC1Bodies {
   static final Mat IVORY = mat(Sculpt.CLOTH, .03, .2, 0xd2ccc4, 0xc2bcb6, 0xe0dad2), ROBE = mat(Sculpt.CLOTH, 0, .1, 0x59607c, 0x4d546e, 0x666e8c), ROBED = mat(Sculpt.CLOTH, 0, .1, 0x2a2f48, 0x24283e, 0x323852),
      WINGP = mat(Sculpt.CLOTH, .14, .5, 0xe2dccc, 0xd6d0c2, 0xeee8da), WINGE = mat(Sculpt.CLOTH, .05, .3, 0xa99a86, 0x988a78, 0xb8a894), WINGB = mat(Sculpt.CLOTH, .02, .2, 0x4a4256, 0x40394c, 0x564e64), FUR = mat(Sculpt.CLOTH, .1, .1, 0xe8e2d6, 0xdcd6ca, 0xf4eee2),
      STEEL = mat(Sculpt.METAL, 0, 1, 0xaab0b8, 0x9ba1aa, 0xbcc2c9), LEG = mat(Sculpt.CLOTH, 0, .2, 0x3a3446, 0x322c3c, 0x443d50), WAX = mat(Sculpt.CLOTH, .1, .2, 0xe8dcc0, 0xdccfb0, 0xf0e6ce), PAPER = mat(Sculpt.CLOTH, .05, 0, 0xd8cdb0, 0xccc0a2, 0xe2d8be);
   /** Moths that sit on him: his veil. */
   static final int VEIL = 16;

   private GateC1Bodies() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "astronomer" -> astronomer(s);
         case "page" -> page(s, false);
         case "clerk" -> page(s, true);
         case "swaddler" -> swaddler(s);
         case "moth" -> moth(s);
         default -> {
         }
      }
   }

   private static String side(int d) {
      return d < 0 ? "R" : "L";
   }

   // ---------------------------------------------------------------- the Pale Astronomer

   /** One great wing, a fan of long scales from the shoulder: bone {@code name}. Angles from straight up, outwards. */
   private static void wing(SculptProps s, String name, int d, boolean fore, double[] root, double from, double to, double len, int n) {
      s.bone(name, "chest", root);
      double wd = Math.toRadians(Math.abs(to - from)) / n * len * 1.05;
      for (int i = 0; i < n; i++) {
         double t = i / (n - 1.0), a = Math.toRadians(from + (to - from) * t), l = len * (fore ? 1 - .34 * t + .03 * Math.sin(t * 25) : .86 + .16 * Math.sin(t * 3.1)), z = root[2] - 1 - t * 2.6 - (i & 1) * .35;
         double[] tip = v(root[0] + d * Math.sin(a) * l, root[1] + Math.cos(a) * l, z - 7 - 5 * Math.sin(t * 3));
         s.bar(mix(root, tip, .1), mix(root, tip, .48), v(1, 0, 0), wd * .7, .7, WINGE);
         s.bar(mix(root, tip, .42), mix(root, tip, .66), v(1, 0, 0), wd * .94, .8, WINGB);
         s.bar(mix(root, tip, .62), mix(root, tip, .93), v(1, 0, 0), wd * 1.1, .8, WINGP);
         s.bar(mix(root, tip, .92), tip, v(1, 0, 0), wd * 1.1, .7, i % 2 == 0 ? WINGB : WINGE);
      }
      double a = Math.toRadians(from + (to - from) * .42), l = len * .62;
      double[] c = v(root[0] + d * Math.sin(a) * l, root[1] + Math.cos(a) * l, root[2] - 5);
      double k = fore ? 1 : .78;
      for (int f = -1; f <= 1; f += 2) {
         double z = c[2] + (f < 0 ? -4.5 : 0);
         s.disc(v(c[0], c[1], z), v(0, 0, 1), 5.6 * k, .8, 7, WINGB);
         s.disc(v(c[0], c[1], z + f * .6), v(0, 0, 1), 4.4 * k, .8, 7, WINGP);
         s.disc(v(c[0], c[1], z + f * 1.2), v(0, 0, 1), 3 * k, .8, 6, ROBED);
         s.disc(v(c[0] + .5, c[1] + .5, z + f * 1.8), v(0, 0, 1), 1.5 * k, .8, 5, COLD);
      }
   }

   /**
    * As in the picture, 80 to the crown. Bones: hips; skirt (f, b) and hem; chest with ruff; head with eye, hornL/hornR; ringA, ringB,
    * ringC behind it; armR, foreR, div (the dividers, held at their upper leg) and leg (the other); armL, foreL; wingFL, wingFR, wingBL,
    * wingBR; v0 to v15 with their own wings, the veil.
    */
   private static void astronomer(SculptProps s) {
      s.bone("hips", "root", v(0, 45, 0));
      s.box(-7, 43.6, -5.6, 7, 47, 6.4, BRASS);
      s.bone("skirt", "hips", v(0, 45, 0));
      for (int i = 0; i < 18; i++) {
         double a = Math.PI * 2 * i / 18, c = Math.cos(a), si = Math.sin(a);
         s.bar(v(c * 6.4, 45, si * 5), v(c * 9, 22, si * 8), v(-si, 0, c), 3.6, 1, i % 3 == 0 ? IVORY : ROBE);
      }
      s.bar(v(0, 45, 6), v(0, 22, 9.6), v(1, 0, 0), 5.6, 1, IVORY);
      s.bone("hem", "skirt", v(0, 23, 0));
      for (int i = 0; i < 18; i++) {
         double a = Math.PI * 2 * i / 18, c = Math.cos(a), si = Math.sin(a), lo = 1.6 * hash(i, 1, 3);
         s.bar(v(c * 8.9, 23.5, si * 7.9), v(c * 13.4, lo, si * 13), v(-si, 0, c), 5, 1, i % 3 == 0 ? IVORY : i % 3 == 1 ? ROBE : ROBED);
         s.bar(v(c * 13, lo + 2.4, si * 12.6), v(c * 13.7, lo, si * 13.3), v(-si, 0, c), 5, 1.2, BRASS);
      }
      s.bar(v(0, 23, 9.4), v(0, 5, 13.2), v(1, 0, 0), 5.6, 1, IVORY);
      for (int i = 0; i < 6; i++) {
         s.bone(i < 3 ? "skirt" : "hem", i < 3 ? "hips" : "skirt", v(0, i < 3 ? 45 : 23, 0));
         s.disc(v(0, 41 - i * 6.4, 7.2 + i * 1.05), v(0, .1, 1), i % 2 == 0 ? 1.9 : 1.2, .9, 6, i % 2 == 0 ? BRASS : COLD);
      }
      s.bone("chest", "hips", v(0, 47, 0));
      s.box(-6.6, 46, -5, 6.6, 60, 5, ROBE);
      s.bar(v(0, 60, 5.4), v(0, 47, 6), v(1, 0, 0), 6, 1, IVORY);
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 6, 60, 0), v(d * 7.4, 46, 1), v(0, 0, 1), 9, 1, ROBED);
      }
      for (int r = 0; r < 3; r++) {
         for (int i = 0; i < 16; i++) {
            double a = Math.PI * 2 * (i + r * .5) / 16, c = Math.cos(a), si = Math.sin(a);
            s.bar(v(c * 3, 64 - r * .8, si * 3), v(c * (10.6 - r * .6), 61 - r * 3.2 + hash(i, r, 2), si * (8.4 - r * .4)), v(-si, 0, c), 3.2, 1.5, FUR);
         }
      }
      s.bone("head", "chest", v(0, 64, 0));
      s.box(-3.8, 65, -3.6, 3.8, 77, 3.6, SILK);
      s.box(-3, 63.4, -2, 3, 66, 4.2, SILK);
      s.box(-3, 76, -3, 3, 79.4, 2.6, SILK);
      s.bar(v(0, 78, 3.6), v(0, 65, 4.6), v(1, 0, 0), 4.4, 1, IVORY);
      s.disc(v(1.6, 72.4, 4.6), v(0, 0, 1), 2.9, 1.8, 8, BRASS);
      s.disc(v(-2.4, 73, 4.2), v(0, 0, 1), 1.2, 1, 6, BRASS);
      s.disc(v(-2.4, 73, 4.8), v(0, 0, 1), .7, .8, 5, LENS);
      s.box(-1.6, 67, 4.8, 1.6, 67.5, 5.4, ROBED);
      s.ring(v(0, 73.4, 0), v(0, 1, .06), 4.8, .7, 1, 14, BRASS, 0);
      s.bone("eye", "head", v(1.6, 72.4, 5.5));
      s.disc(v(1.6, 72.4, 5.5), v(0, 0, 1), 2.1, 1, 8, LENS);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("horn" + side(d), "head", v(d * 2, 78.6, 2));
         double[] p = v(d * 2, 78.6, 2);
         for (int i = 0; i < 9; i++) {
            double[] q = v(d * (2 + (i + 1) * 1.9), 79 + (i + 1) * 2.1 - i * i * .12, 3 + i * .5);
            double b = 3.6 * Math.sin((i + 1) / 10.0 * 3.1);
            s.limb(p, q, .7, FUR);
            s.limb(q, v(q[0] + d * b * .8, q[1] - b * .8, q[2] + .8), .5, FUR);
            s.limb(q, v(q[0] - d * b * .7, q[1] + b * .9, q[2] - .4), .5, FUR);
            p = q;
         }
      }
      double[] mid = v(0, 73, -4);
      s.bone("ringA", "chest", mid);
      s.ring(mid, v(.1, .1, 1), 15, .8, .8, 26, BRASS, 0);
      for (int i = 0; i < 5; i++) {
         double a = i * 1.27 + .4;
         s.disc(v(Math.cos(a) * 15, 73 + Math.sin(a) * 15, -4), v(0, 0, 1), i == 1 ? 1.9 : 1.2, 1.6, 5, i == 1 ? LENS : BRASS);
      }
      s.bone("ringB", "chest", mid);
      s.ring(mid, v(.75, .2, 1), 13, .6, .6, 24, BRASS, 0);
      s.bone("ringC", "chest", mid);
      s.ring(mid, v(-.6, .75, 1), 13.6, .5, .5, 24, OLD, 0);
      // the right arm and the great dividers
      s.bone("armR", "chest", v(-6.5, 59, 0));
      s.limb(v(-6.5, 59, 0), v(-14, 49, 5), 4.6, ROBE);
      s.bone("foreR", "armR", v(-14, 49, 5));
      s.limb(v(-14, 49, 5), v(-19, 47, 14), 6, ROBED);
      s.bar(v(-15, 47, 8), v(-17, 34, 11), v(0, 0, 1), 8, 1, IVORY);
      s.limb(v(-19, 47, 14), v(-21, 47, 17), 2.8, SILK);
      for (int f = 0; f < 4; f++) {
         s.limb(v(-21, 45.4 + f, 16.4), v(-23, 45.2 + f, 18.6), .8, SILK);
      }
      double[] top = v(-22, 84, 18);
      s.bone("div", "foreR", v(-21.4, 47, 18));
      s.limb(v(-20.6, 1, 18), v(-20.8, 22, 18), 1, STEEL);
      s.limb(v(-20.8, 20, 18), top, 2.2, BRASS);
      s.limb(v(-21.3, 44, 18), v(-21.5, 51, 18), 2.8, ROBED);
      s.disc(top, v(0, 0, 1), 3.6, 2.4, 8, BRASS);
      s.disc(v(top[0], top[1], 19.6), v(0, 0, 1), 2, 1, 6, COLD);
      s.limb(v(-22, 87, 18), v(-22.4, 94, 18), 1.3, BRASS);
      s.bone("leg", "div", top);
      s.limb(top, v(-35, 29, 18.8), 2, BRASS);
      s.limb(v(-34.8, 30, 18.8), v(-39.2, 10, 19), .9, STEEL);
      s.bone("arc", "div", top);
      double[] last = null;
      for (int i = 0; i <= 8; i++) {
         double a = Math.toRadians(-90 - i * 2.4), l = 31;
         double[] p = v(top[0] + Math.cos(a) * l, top[1] + Math.sin(a) * l, 18.4);
         if (last != null) {
            s.limb(last, p, 1.1, BRASS);
         }
         last = p;
      }
      // the left arm, a hand that is always raised a little
      s.bone("armL", "chest", v(6.5, 59, 0));
      s.limb(v(6.5, 59, 0), v(14, 50, 5), 4.6, ROBE);
      s.bone("foreL", "armL", v(14, 50, 5));
      s.limb(v(14, 50, 5), v(18, 57, 14), 5.6, ROBED);
      s.bar(v(15, 51, 8), v(17, 37, 11), v(0, 0, 1), 8, 1, IVORY);
      s.limb(v(18, 57, 14), v(18.6, 60, 16), 2.8, SILK);
      for (int f = 0; f < 4; f++) {
         s.limb(v(17 + f * 1.1, 60, 16), v(16.4 + f * 1.6, 63.6, 17.4), .8, SILK);
      }
      for (int d = -1; d <= 1; d += 2) {
         wing(s, "wingB" + side(d), d, false, v(d * 4, 52, -6), 100, 168, 47, 15);
         wing(s, "wingF" + side(d), d, true, v(d * 5, 60, -7), 30, 104, 60, 21);
      }
      for (int i = 0; i < VEIL; i++) {
         double a = Math.PI * 2 * i / VEIL * 3 + .3, y = i < 6 ? 60 - i : 54 - (i - 6) * 4.4, r = i < 6 ? 10.5 : 8 + (54 - y) * .16;
         GateC1Shapes.small(s, "v" + i, i < 9 ? "chest" : "skirt", v(Math.sin(a) * r, y, Math.cos(a) * r * .92), 4.6 + 2 * hash(i, 1, 5), MOTH, MOTHD);
      }
   }

   // ---------------------------------------------------------------- the Page, and the Clerk who was the first of them

   /** Bones: skirt; body; head with hornL/hornR, eyes; armR, pole (with cage, glow, door); armL; wings; and for the Clerk crown, flames, book. */
   private static void page(SculptProps s, boolean clerk) {
      Mat one = clerk ? ROBED : ROBE, two = clerk ? mat(Sculpt.CLOTH, 0, .1, 0x3c2f52, 0x342848, 0x463860) : ROBED;
      s.bone("skirt", "root", v(0, 17, 0));
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12, c = Math.cos(a), si = Math.sin(a), lo = .3 + 1.2 * hash(i, 1, 4);
         s.bar(v(c * 3, 18, si * 2.4), v(c * 5.6, lo, si * 5.2), v(-si, 0, c), 3, .8, i % 3 == 0 ? IVORY : i % 3 == 1 ? one : two);
         s.bar(v(c * 5.4, lo + 1, si * 5), v(c * 5.7, lo, si * 5.3), v(-si, 0, c), 3, .9, BRASS);
      }
      s.bone("body", "root", v(0, 17, 0));
      s.box(-3.4, 17, -2.4, 3.4, 26, 2.4, one);
      s.box(-3.6, 16.6, -2.6, 3.6, 18, 2.6, BRASS);
      s.bar(v(0, 26, 2.6), v(0, 17.6, 2.8), v(1, 0, 0), 2.6, .5, IVORY);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12, c = Math.cos(a), si = Math.sin(a);
         s.bar(v(c * 1.6, 27.6, si * 1.6), v(c * 4.6, 25 - hash(i, 2, 4), si * 3.8), v(-si, 0, c), 2.2, .9, FUR);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.bone("wing" + side(d), "body", v(d * 1.4, 25, -2.4));
         for (int i = 0; i < 6; i++) {
            double a = Math.toRadians(100 + i * 13), l = 15 - Math.abs(i - 3) * 1.1;
            double[] r = v(d * 1.4, 25, -2.6 - i * .15), t = v(d * (1.4 + Math.sin(a) * l * .8), 25 + Math.cos(a) * l, -4.2 - i * .3);
            s.bar(r, mix(r, t, .7), v(1, 0, 0), 2.6, .3, WINGE);
            s.bar(mix(r, t, .62), t, v(1, 0, 0), 3.2, .35, i % 2 == 0 ? WINGP : WINGB);
         }
      }
      s.bone("head", "body", v(0, 27, 0));
      s.box(-2.6, 27, -2.6, 2.6, 32.6, 2.4, FUR);
      s.box(-2, 26.8, 1.6, 2, 30, 3.2, SILK);
      s.box(-3.1, 28.4, -3.1, 3.1, 33.6, -.4, two);
      s.box(-3.1, 32.4, -3, 3.1, 33.8, 1.6, two);
      s.bone("eyes", "head", v(0, 30.6, 2.4));
      for (int d = -1; d <= 1; d += 2) {
         s.disc(v(d * 1.7, 30.8, 2.6), v(d * .5, .1, 1), 1.15, .8, 5, COLD);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.bone("horn" + side(d), "head", v(d * 1.3, 33.4, .8));
         double[] p = v(d * 1.3, 33.4, .8);
         for (int i = 0; i < 5; i++) {
            double[] q = v(d * (1.3 + (i + 1) * 1.1), 33.4 + (i + 1) * 1.2 - i * i * .08, 1 + i * .4);
            double b = 1.8 * Math.sin((i + 1) / 6.0 * 3.1);
            s.limb(p, q, .42, FUR);
            s.limb(q, v(q[0] + d * b * .8, q[1] - b * .8, q[2]), .34, FUR);
            s.limb(q, v(q[0] - d * b * .7, q[1] + b * .8, q[2]), .34, FUR);
            p = q;
         }
      }
      s.bone("armL", "body", v(3.4, 25, 0));
      s.limb(v(3.4, 25, 0), v(5.6, 18.4, 2), 2.6, one);
      s.bar(v(5.4, 19.6, 2), v(5.8, 14.4, 4), v(0, 0, 1), 4, .7, two);
      s.box(4.9, 16.2, 2.4, 6.3, 17.8, 3.8, SILK);
      s.bone("armR", "body", v(-3.4, 25, 0));
      s.limb(v(-3.4, 25, 0), v(-6, 20, 3.4), 2.6, one);
      s.limb(v(-6, 20, 3.4), v(-6.4, 20, 7), 2.2, two);
      s.bar(v(-6, 19.6, 3.6), v(-6.4, 15, 5), v(0, 0, 1), 4, .7, two);
      s.box(-7.2, 19.2, 6.4, -5.6, 21, 8, SILK);
      s.bone("pole", "armR", v(-6.4, 20, 7.2));
      s.limb(v(-6.4, 1, 7.2), v(-6.4, 37, 7.2), 1, WOOD);
      s.limb(v(-6.4, .2, 7.2), v(-6.4, 3, 7.2), 1.3, BRASS);
      s.limb(v(-6.4, 36, 7.2), v(-6.4, 38.6, 7.2), 1.5, BRASS);
      s.limb(v(-6.4, 37.6, 7.2), v(-6.4, 37.6, 11.4), .8, BRASS);
      // the lantern on its hook
      s.bone("cage", "pole", v(-6.4, 37.4, 11));
      s.limb(v(-6.4, 37.4, 11), v(-6.4, 36, 11), .4, BRASS);
      s.box(-8.6, 35, 8.8, -4.2, 36, 13.2, BRASS);
      s.box(-8.6, 29.4, 8.8, -4.2, 30.2, 13.2, BRASS);
      for (int a = -1; a <= 1; a += 2) {
         for (int b = -1; b <= 1; b += 2) {
            s.box(-6.4 + a * 1.9 - .3, 30, 11 + b * 1.9 - .3, -6.4 + a * 1.9 + .3, 35.2, 11 + b * 1.9 + .3, BRASS);
         }
      }
      s.bone("glow", "cage", v(-6.4, 32.4, 11));
      s.box(-7.5, 30.4, 9.9, -5.3, 34.4, 12.1, FLAME);
      s.bone("door", "cage", v(-8.4, 32.4, 13.2));
      s.box(-8.4, 30.2, 12.9, -4.4, 35, 13.3, OLD);
      if (clerk) {
         s.bone("crown", "head", v(0, 33.6, -.6));
         s.ring(v(0, 34, -.6), v(0, 1, 0), 3.2, .6, 1, 12, BRASS, 0);
         for (int i = 0; i < 7; i++) {
            double a = Math.PI * 2 * i / 7, x = Math.sin(a) * 3.1, z = -.6 + Math.cos(a) * 3.1, h = 2 + 1.6 * hash(i, 1, 6);
            s.box(x - .45, 34.2, z - .45, x + .45, 34.2 + h, z + .45, WAX);
         }
         s.bone("flames", "crown", v(0, 36, -.6));
         for (int i = 0; i < 7; i++) {
            double a = Math.PI * 2 * i / 7, x = Math.sin(a) * 3.1, z = -.6 + Math.cos(a) * 3.1, h = 2 + 1.6 * hash(i, 1, 6);
            s.box(x - .25, 34.3 + h, z - .25, x + .25, 35.4 + h, z + .25, FLAME);
         }
         s.bone("book", "body", v(5.8, 17, 3));
         s.box(5.2, 11.4, 1.6, 6.6, 18.6, 7.2, OLD);
         s.box(4.9, 12, 2, 6.9, 18, 6.8, PAPER);
      }
   }

   // ---------------------------------------------------------------- the Swaddler

   /** Bones: sac (all that is silk) with face, eyes, spin; legs {@code leg0..5}, each with {@code shin0..5}. */
   private static void swaddler(SculptProps s) {
      s.bone("sac", "root", v(0, 12, 0));
      double[][] prof = {{9, 4}, {12, 7.6}, {18, 9.6}, {25, 9}, {31, 6.6}, {36, 3.6}, {39, 1.4}};
      GateC1Shapes.tube(s, v(0, 0, -1), v(0, 1, 0), prof, 12, 1.6, SILK, SILKD, SILK, SILK, SILKD, SILK);
      for (int i = 0; i < 11; i++) {
         double y = 12 + i * 2.2, r = 9.9 - Math.pow((y - 20) / 9, 2) * 1.6;
         s.ring(v(0, y, -1), v(.28 * Math.sin(i * 2.3), 1, .28 * Math.cos(i * 1.7)), r, .9, 1.3, 14, i % 3 == 0 ? SILKD : SILK, 0);
      }
      for (int i = 0; i < 7; i++) {
         double a = hash(i, 1, 9) * 6.28, y = 14 + 16 * hash(i, 2, 9);
         s.tube(v(Math.sin(a) * 9.6, y, Math.cos(a) * 9.6 - 1), v(Math.sin(a + 1.1) * 9.8, y + 3, Math.cos(a + 1.1) * 9.8 - 1), 2.4, .4, IVORY);
      }
      // something that looks out between the bands
      s.bone("face", "sac", v(0, 27, 6));
      s.box(-3.4, 24, 5, 3.4, 30.6, 7.4, LEG);
      s.bar(v(-4.4, 31.4, 6.8), v(4.4, 30.4, 7.2), v(0, 0, 1), 2.4, 2.4, SILK);
      s.bar(v(-4.4, 23.4, 7.4), v(4.4, 24.6, 7.2), v(0, 0, 1), 2.4, 2.4, SILKD);
      s.bone("eyes", "face", v(0, 27.6, 7.4));
      for (int d = -1; d <= 1; d += 2) {
         s.disc(v(d * 1.7, 27.8, 7.6), v(0, 0, 1), 1.1, .7, 5, COLD);
         s.disc(v(d * .8, 26, 7.6), v(0, 0, 1), .5, .7, 4, COLD);
      }
      s.bone("spin", "sac", v(0, 18, 8.6));
      GateC1Shapes.tube(s, v(0, 17.4, 7.6), v(0, .1, 1), new double[][] {{0, 2.2}, {1.8, 1.7}, {3.2, .8}}, 8, .8, LEG, SILKD);
      for (int i = 0; i < 6; i++) {
         int d = i < 3 ? -1 : 1, k = i % 3;
         double z = 4 - k * 5, out = 15 + (k == 1 ? 3 : 0), fz = z * 1.9 + 1;
         s.bone("leg" + i, "root", v(d * 5.5, 13, z * .8));
         s.limb(v(d * 5.5, 13, z * .8), v(d * (out - 3), 21, fz * .8), 1.6, LEG);
         s.limb(v(d * (out - 6), 18.6, fz * .7), v(d * (out - 4.6), 19.8, fz * .75), 2.1, SILK);
         s.bone("shin" + i, "leg" + i, v(d * (out - 3), 21, fz * .8));
         s.limb(v(d * (out - 3), 21, fz * .8), v(d * out, 7, fz), 1.3, LEG);
         s.shard(v(d * out, 8, fz), v(d * (out + .8), 0, fz + .6), 1, WINGB);
      }
   }

   // ---------------------------------------------------------------- the Lampmoth

   /** Bones: body with abd, head; wingFL, wingFR, wingBL, wingBR. Its middle hangs 9 above its feet. */
   private static void moth(SculptProps s) {
      s.bone("body", "root", v(0, 9, 0));
      s.box(-2, 7.2, -2.4, 2, 11, 2.8, FUR);
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8;
         s.bar(v(Math.cos(a) * 1.4, 9 + Math.sin(a) * 1.4, 3), v(Math.cos(a) * 2.7, 9 + Math.sin(a) * 2.7, 1), v(-Math.sin(a), Math.cos(a), 0), 1.7, .5, FUR);
      }
      s.bone("abd", "body", v(0, 9, -2));
      for (int i = 0; i < 4; i++) {
         double w = 1.7 - i * .32;
         s.box(-w, 9 - w, -4.2 - i * 1.9, w, 9 + w, -2.2 - i * 1.9, i % 2 == 0 ? IVORY : WINGE);
      }
      s.bone("head", "body", v(0, 9.4, 3));
      s.box(-1.3, 8.3, 2.8, 1.3, 10.8, 5, FUR);
      for (int d = -1; d <= 1; d += 2) {
         s.disc(v(d * 1.2, 9.7, 4.4), v(d, .1, .7), .8, .5, 5, COLD);
         double[] p = v(d * .6, 10.7, 4.6);
         for (int i = 0; i < 4; i++) {
            double[] q = v(d * (.6 + (i + 1) * 1.1), 10.7 + (i + 1) * .7, 4.8 + (i + 1) * .7);
            double b = 1.3 * Math.sin((i + 1) / 5.0 * 3.1);
            s.limb(p, q, .3, FUR);
            s.limb(q, v(q[0] + d * b, q[1] - b * .6, q[2] - .3), .26, FUR);
            s.limb(q, v(q[0] - d * b * .5, q[1] + b, q[2] + .3), .26, FUR);
            p = q;
         }
         for (int i = 0; i < 3; i++) {
            s.limb(v(d * 1.2, 7.4, 2 - i * 1.6), v(d * 2.2, 5.4, 2.4 - i * 2), .35, LEG);
         }
         for (int f = 0; f < 2; f++) {
            boolean fore = f == 0;
            double[] r = v(d * 1.6, 10, fore ? 1.6 : -.8);
            s.bone((fore ? "wingF" : "wingB") + side(d), "body", r);
            int n = fore ? 6 : 5;
            double len = fore ? 11 : 8;
            for (int i = 0; i < n; i++) {
               double a = Math.toRadians(fore ? 62 + i * 11.5 : 108 + i * 13), l = len * (fore ? 1 - i * .055 : .86 + .1 * Math.sin(i * .9));
               double[] t = v(r[0] + d * Math.sin(a) * l, r[1] + .2 - i * .06, r[2] + Math.cos(a) * l);
               s.bar(mix(r, t, .06), mix(r, t, .56), v(d * Math.cos(a), 0, -Math.sin(a)), 1.9, .3, WINGE);
               s.bar(mix(r, t, .5), mix(r, t, .9), v(d * Math.cos(a), 0, -Math.sin(a)), 2.6, .32, WINGP);
               s.bar(mix(r, t, .88), t, v(d * Math.cos(a), 0, -Math.sin(a)), 2.7, .3, WINGB);
            }
            double a = Math.toRadians(fore ? 88 : 132);
            double[] c = v(r[0] + d * Math.sin(a) * len * .62, r[1] + .3, r[2] + Math.cos(a) * len * .62);
            s.disc(c, v(0, 1, 0), fore ? 1.5 : 1.1, .5, 5, WINGB);
            s.disc(v(c[0], c[1] + .1, c[2]), v(0, 1, 0), fore ? .8 : .6, .6, 4, COLD);
         }
      }
   }
}
