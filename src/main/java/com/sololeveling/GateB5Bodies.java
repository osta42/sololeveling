package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/** Those who nurse the moon. Sixteenths of a block, feet at 0, faces to the south. */
final class GateB5Bodies {
   static final Mat WOOL = mat(Sculpt.CLOTH, .10, 0, 0xe6edf8, 0xd6e0f0, 0xf4f8ff), WOOLD = mat(Sculpt.CLOTH, .06, 0, 0xb4c2dc, 0xa6b4d0, 0xc2cfe6), HIDE = mat(Sculpt.CLOTH, 0, .1, 0x3a4264, 0x323a5a, 0x444e72), HIDED = mat(Sculpt.CLOTH, 0, .1, 0x262c46, 0x20263e), HORN = mat(Sculpt.METAL, .3, .8, 0xd8e2f4, 0xc4d0e8, 0xeaf2ff), LID = mat(Sculpt.GLOW, 1.4, 0, 0xdce8ff),
      LEAD = mat(Sculpt.METAL, 0, .4, 0x545a68, 0x484e5c, 0x626878), LEADD = mat(Sculpt.METAL, 0, .3, 0x343946, 0x2c303c), SACK = mat(Sculpt.CLOTH, 0, .05, 0x9c8c6e, 0x8e7e62, 0xaa9a7c), SACKD = mat(Sculpt.CLOTH, 0, .05, 0x6c604c, 0x60543f), TWINE = mat(Sculpt.CLOTH, 0, .1, 0xcabd9a, 0xbaac8a), INK = mat(Sculpt.CLOTH, 0, .1, 0x1c2034, 0x161a2c),
      WOOD = mat(Sculpt.PLANK, 0, .2, 0xc9b894, 0xb9a884, 0xd6c6a4), WOODD = mat(Sculpt.PLANK, 0, .15, 0x5a4c42, 0x4e4138, 0x66574c), BLUE = mat(Sculpt.CLOTH, .02, .05, 0x5a74a8, 0x4e6698, 0x6884b8), BLUED = mat(Sculpt.CLOTH, 0, .05, 0x2e3d66, 0x26345a, 0x384872), LILAC = mat(Sculpt.CLOTH, .02, .05, 0x8a86b8, 0x7c78aa, 0x9a96c6), MIST = mat(Sculpt.CLOTH, .03, .05, 0x9fb4c8, 0x90a6bc, 0xb0c4d6), LINEN = mat(Sculpt.CLOTH, .05, .05, 0xe8ecf4, 0xd8dee8, 0xf4f7fc), LINEND = mat(Sculpt.CLOTH, .02, .05, 0xb0bacc, 0xa2acc0),
      CHINA = mat(Sculpt.TILE, .06, .7, 0xf2eef0, 0xe8e2e6), BLUSH = mat(Sculpt.CLOTH, .04, .2, 0xe2b8c0), SILVER = mat(Sculpt.METAL, .1, .9, 0xb8c4da, 0xa6b2ca, 0xcad6ea), STAR = mat(Sculpt.GLOW, 2.6, 0, 0xe6f0ff, 0xd4e4ff), MOONL = mat(Sculpt.GLOW, 3, 0, 0xeef4ff), VOID = mat(Sculpt.CLOTH, 0, 0, 0x0c0e18, 0x090b13);

   private GateB5Bodies() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "woolgather" -> woolgather(s);
         case "leadfoot" -> leadfoot(s);
         case "hushabye" -> hushabye(s);
         case "nurse" -> nurse(s);
         default -> {
         }
      }
   }

   private static String side(int d) {
      return d < 0 ? "R" : "L";
   }

   /** A crescent in the plane across z, its back to the left as one looks at it from the south, tips to the right. */
   static void crescent(SculptProps s, double x, double y, double z, double r, double deep, Mat m) {
      double[] last = null;
      for (int i = 0; i <= 10; i++) {
         double q = Math.toRadians(-118 + 23.6 * i), fat = r * (.12 + .5 * Math.pow(Math.cos(q * .74), 2));
         double[] p = v(x - Math.cos(q) * (r - fat * .5), y + Math.sin(q) * (r - fat * .5), z);
         if (last != null) {
            s.bar(last, p, v(0, 0, 1), deep, fat, m);
         }
         last = p;
      }
   }

   /** Five points round a middle, facing south. */
   static void star(SculptProps s, double x, double y, double z, double r, Mat m) {
      for (int i = 0; i < 5; i++) {
         double q = Math.PI * (.5 + .4 * i), c = Math.cos(q), w = Math.sin(q);
         s.bar(v(x - c * r * .2, y - w * r * .2, z), v(x + c * r * .62, y + w * r * .62, z), v(-w, c, 0), r * .56, r * .34, m);
         s.bar(v(x + c * r * .5, y + w * r * .5, z), v(x + c * r, y + w * r, z), v(-w, c, 0), r * .26, r * .26, m);
      }
   }

   // ---------------------------------------------------------------- the Woolgather

   /** Out of somebody's counting: a cloud on four thin legs, asleep. 24 high. */
   private static void woolgather(SculptProps s) {
      s.bone("body", "root", v(0, 12, 0));
      s.limb(v(0, 12, -7), v(0, 12.4, 7), 9, WOOLD);
      for (int layer = 0; layer < 3; layer++) {
         s.bone("wool" + layer, "body", v(0, 13, 0));
         for (int i = layer; i < 48; i += 3) {
            double y = 1 - 2 * (i + .5) / 48, q = i * 2.39996, r = Math.sqrt(1 - y * y), h = hash(i, 1, 81), a = 2.1 + 1.5 * h;
            double px = Math.cos(q) * r * 7.4, py = 13.6 + y * 6.2, pz = Math.sin(q) * r * 9.6;
            s.box(px - a, py - a * .8, pz - a, px + a, py + a * .85, pz + a, y < -.45 ? WOOLD : h > .84 ? WOOLD : WOOL);
            s.box(px * 1.13 - a * .55, py + y * 1.2 - a * .5, pz * 1.13 - a * .55, px * 1.13 + a * .55, py + y * 1.2 + a * .6, pz * 1.13 + a * .55, WOOL);
         }
      }
      s.bone("head", "body", v(0, 16, 8.6));
      s.box(-2.8, 12.6, 8.6, 2.8, 19, 13.4, HIDE);
      s.box(-2.2, 11.4, 11, 2.2, 15.4, 16.4, HIDE);
      s.box(-1.6, 11, 12.4, 1.6, 12, 16, HIDED);
      s.box(-1.1, 13.6, 16.2, 1.1, 14.6, 16.8, HIDED);
      for (int i = 0; i < 5; i++) {
         double h = hash(i, 2, 81);
         s.box(-3.4 + i * 1.4 - .6, 18 + h, 8 + h, -1.8 + i * 1.4 + .6, 20.8 + h * 1.4, 12.2, WOOL);
      }
      for (int d = -1; d <= 1; d += 2) {
         // shut eyes: a lash of light
         s.bar(v(d * 2.95, 16.9, 11), v(d * 2.95, 16.2, 12), v(1, 0, 0), .5, .55, LID);
         s.bar(v(d * 2.95, 16.2, 11.9), v(d * 2.95, 16.9, 13), v(1, 0, 0), .5, .55, LID);
         // horns like two new moons
         double[] last = null;
         for (int i = 0; i <= 7; i++) {
            double q = Math.toRadians(100 - 38 * i), fat = 1.9 * Math.sin(Math.PI * (i + 1.4) / 9.4);
            double[] p = v(d * (3.7 + .28 * i), 18.2 + Math.sin(q) * 2.7, 9.6 - Math.cos(q) * 2.7);
            if (last != null) {
               s.limb(last, p, fat, HORN);
            }
            last = p;
         }
         s.bone("ear" + side(d), "head", v(d * 2.8, 16.4, 9.4));
         s.bar(v(d * 2.8, 16.4, 9.8), v(d * 6.4, 14.8, 9.4), v(0, 0, 1), 2.2, .9, HIDE);
         if (d > 0) {
            // counted: a tag in one ear
            s.box(5.2, 12.8, 9.2, 7, 14.8, 9.7, WOOD);
         }
      }
      s.bone("tail", "body", v(0, 14, -9));
      s.box(-1.7, 12, -12.4, 1.7, 15.4, -9, WOOL);
      for (int k = 0; k < 4; k++) {
         int d = k % 2 * 2 - 1;
         boolean fore = k < 2;
         String q = (fore ? "fore" : "hind") + side(d);
         double z = fore ? 5 : -5;
         s.bone(q, "body", v(d * 3.6, 9, z));
         s.limb(v(d * 3.6, 9.6, z), v(d * 3.8, 1.6, z), 1.8, HIDE);
         s.box(d * 3.8 - 1.1, 0, z - 1.1, d * 3.8 + 1.1, 1.8, z + 1.4, HORN);
      }
   }

   // ---------------------------------------------------------------- the Leadfoot

   /** Sewn from sacking, so that something should stay down. 39 high. */
   private static void leadfoot(SculptProps s) {
      s.bone("hips", "root", v(0, 16, 0));
      s.box(-4.4, 14, -3, 4.4, 18.6, 3, SACKD);
      s.ring(v(0, 18.2, 0), v(0, 1, 0), 5, 1.2, 1.6, 12, TWINE, 0);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "root", v(d * 3.6, 15, 0));
         s.limb(v(d * 3.2, 15.6, 0), v(d * 4.4, 8, 0), 3.4, SACK);
         for (int i = 0; i < 3; i++) {
            s.ring(v(d * (3.4 + .3 * i), 13.6 - 1.7 * i, 0), v(0, 1, 0), 2.1, .6, .6, 8, TWINE, 0);
         }
         // the boot: poured, not sewn
         s.bone("boot" + side(d), "leg" + side(d), v(d * 4.6, 7, 0));
         s.limb(v(d * 4.6, 4, -.4), v(d * 4.6, 10, -.4), 5.4, LEAD);
         s.ring(v(d * 4.6, 9.8, -.4), v(0, 1, 0), 3.3, 1.2, 1.5, 10, LEADD, 0);
         s.box(d * 4.6 - 3.8, 1.6, -4.4, d * 4.6 + 3.8, 5.6, 6.6, LEAD);
         s.box(d * 4.6 - 3.4, 3, 6, d * 4.6 + 3.4, 5, 8, LEAD);
         s.box(d * 4.6 - 4.4, 0, -5, d * 4.6 + 4.4, 2, 8.6, LEADD);
         for (int i = 0; i < 3; i++) {
            s.box(d * 4.6 + d * 3.6 - .5, 3, -3 + i * 3.4, d * 4.6 + d * 3.6 + .6, 4.1, -1.9 + i * 3.4, SILVER);
         }
      }
      s.bone("chest", "hips", v(0, 18, 0));
      for (int i = 0; i < 6; i++) {
         double w = 4.6 + 2.6 * Math.sin(Math.PI * (i + 1) / 7.6);
         s.box(-w, 18 + i * 2.2, -w * .66, w, 20.6 + i * 2.2, w * .7, i % 2 == 0 ? SACK : mat(Sculpt.CLOTH, 0, .05, 0x94836a, 0x86765c));
      }
      s.box(-3.4, 21, 4.4, 1, 26.4, 5.4, BLUED);
      for (int i = 0; i < 4; i++) {
         s.box(-3.9, 21.4 + i * 1.3, 5, -2.8, 21.9 + i * 1.3, 5.7, TWINE);
         s.box(.4, 21.4 + i * 1.3, 5, 1.5, 21.9 + i * 1.3, 5.7, TWINE);
      }
      // one long seam, closed in a hurry
      s.bar(v(2.6, 18.4, 5.2), v(3, 30.6, 4.4), v(1, 0, 0), .5, .8, INK);
      for (int i = 0; i < 6; i++) {
         s.bar(v(1.7, 19.4 + i * 1.9, 5.4), v(4, 20 + i * 1.9, 5.2), v(0, 1, 0), .45, .7, INK);
      }
      // weights on his shoulders, so that the rest of him stays too
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 3, 31.4, 0), v(d * 8.6, 28.4, 0), v(0, 0, 1), 6, 2.6, SACKD);
         s.limb(v(d * 8.4, 28, 2.4), v(d * 8.8, 23.6, 2.8), 2.2, LEAD);
         s.limb(v(d * 8.4, 28, -2.4), v(d * 8.8, 23.6, -2.8), 2.2, LEAD);
      }
      s.bone("head", "chest", v(0, 31, 0));
      s.box(-3.2, 31.6, -2.8, 3.2, 38, 3, SACK);
      s.box(-2.6, 37.4, -2.2, 2.6, 39.2, 2.4, SACK);
      s.ring(v(0, 31.8, 0), v(0, 1, 0), 3, 1.1, 1.3, 10, TWINE, 0);
      s.bar(v(0, 39, 0), v(1.6, 42, -1.4), v(1, 0, 0), 2.2, 1.2, SACKD);
      s.disc(v(1.5, 35.4, 3.2), v(0, 0, 1), 1.15, .7, 5, LID);
      s.box(1.2, 35.1, 3.4, 1.8, 35.7, 3.8, INK);
      s.bar(v(-2.4, 36.3, 3.2), v(-.8, 34.6, 3.2), v(0, 0, 1), .4, .5, INK);
      s.bar(v(-.8, 36.3, 3.2), v(-2.4, 34.6, 3.2), v(0, 0, 1), .4, .5, INK);
      for (int i = 0; i < 5; i++) {
         s.box(-1.8 + i * .85, 32.6 + (i % 2) * .3, 3, -1.4 + i * .85, 33.8, 3.4, INK);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.bone("arm" + side(d), "chest", v(d * 7, 28.6, 0));
         s.limb(v(d * 6.6, 28.8, 0), v(d * 9.6, 21.6, 0), 3.4, SACK);
         s.bone("fore" + side(d), "arm" + side(d), v(d * 9.6, 21.6, 0));
         s.limb(v(d * 9.6, 22, 0), v(d * 9.8, 15.4, 2), 3, SACK);
         s.ring(v(d * 9.8, 17, 1.4), v(0, 1, -.3), 1.9, .7, .8, 8, TWINE, 0);
         s.box(d * 9.8 - 2, 11.8, .6, d * 9.8 + 2, 15.8, 4.2, SACKD);
      }
      // a coil of line in one hand
      s.bone("coil", "foreL", v(9.8, 13, 2.6));
      for (int i = 0; i < 3; i++) {
         s.ring(v(9.8 + (i - 1) * 1.1, 10.4, 2.8), v(1, 0, .15 * (i - 1)), 3.2, .8, .8, 12, TWINE, 0);
      }
      // and the plummet that is on it in the other
      s.bone("line", "foreR", v(-9.8, 12.6, 2.6));
      s.limb(v(-9.8, 13, 2.6), v(-9.8, 7.4, 2.6), .6, TWINE);
      s.bone("plummet", "foreR", v(-9.8, 12.6, 2.6));
      s.ring(v(-9.8, 7.2, 2.6), v(0, 0, 1), .9, .5, .5, 7, SILVER, 0);
      for (int i = 0; i < 5; i++) {
         double w = new double[] {1.2, 2.3, 2.5, 1.7, .8}[i];
         s.box(-9.8 - w, 5.2 - i * 1.3, 2.6 - w, -9.8 + w, 6.6 - i * 1.3, 2.6 + w, i == 1 ? SILVER : LEAD);
      }
   }

   // ---------------------------------------------------------------- the Hushabye

   /** It hung over the crib, and turned, and sang. 30 high; it flies. */
   private static void hushabye(SculptProps s) {
      s.bone("canopy", "root", v(0, 20, 0));
      for (int i = 0; i < 4; i++) {
         double r = new double[] {9.6, 8.2, 5.8, 3}[i];
         s.disc(v(0, 20 + i * 1.7, 0), v(0, 1, 0), r, 1.9, 8, i % 2 == 0 ? BLUED : BLUE);
      }
      s.ring(v(0, 19.6, 0), v(0, 1, 0), 9.8, 1, 1.6, 22, WOOD, 0);
      for (int i = 0; i < 16; i++) {
         double q = Math.PI * i / 8, c = Math.cos(q), w = Math.sin(q);
         s.bar(v(c * 9.7, 19.4, w * 9.7), v(c * 10.3, 16.8 - .7 * (i % 2), w * 10.3), v(-w, 0, c), 3.7, .5, i % 2 == 0 ? LINEN : MIST);
         if (i % 2 == 0) {
            double r = i % 4 == 0 ? 6.2 : 7.6;
            s.box(c * r - .5, 22.4 - (r - 6) * .8, w * r - .5, c * r + .5, 23.5 - (r - 6) * .8, w * r + .5, STAR);
         }
      }
      // the key that winds it
      s.bone("key", "canopy", v(0, 26, 0));
      s.limb(v(0, 26, 0), v(0, 29, 0), 1.1, SILVER);
      for (int d = -1; d <= 1; d += 2) {
         s.ring(v(d * 1.9, 30.2, 0), v(0, 0, 1), 1.5, .8, .8, 8, SILVER, 0);
      }
      // the face: china, asleep, in the bend of a moon
      s.bone("face", "canopy", v(0, 19, 0));
      s.limb(v(0, 19.4, 0), v(0, 15.6, 0), .5, TWINE);
      s.disc(v(0, 10.4, 0), v(0, 0, 1), 5, 2.8, 9, CHINA);
      s.disc(v(0, 10.4, .9), v(0, 0, 1), 4.2, 2.2, 8, CHINA);
      crescent(s, -.4, 10.4, 0, 7.4, 2.6, MOONL);
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 1 + .4, 11.4, 2.2), v(d * 2 + .4, 10.7, 2.2), v(0, 0, 1), .5, .5, INK);
         s.bar(v(d * 2 + .4, 10.7, 2.2), v(d * 3 + .4, 11.4, 2), v(0, 0, 1), .5, .5, INK);
         s.disc(v(d * 2.7 + .4, 9, 2), v(0, 0, 1), .8, .4, 4, BLUSH);
      }
      s.box(-.1, 8, 2, .9, 8.7, 2.5, BLUSH);
      s.box(0, 9.4, 2, .8, 10.4, 2.8, CHINA);
      // three wooden stars on strings, and two lambs' bells
      for (int i = 0; i < 5; i++) {
         double q = Math.PI * 2 * (i + .5) / 5, x = Math.sin(q) * 8.4, z = Math.cos(q) * 8.4, l = 8 + 3 * hash(i, 3, 82);
         s.bone("star" + i, "canopy", v(x, 19, z));
         s.limb(v(x, 19.4, z), v(x, 19 - l, z), .35, TWINE);
         if (i < 3) {
            star(s, x, 16.6 - l, z, 3, STAR);
         } else {
            s.limb(v(x, 19 - l, z), v(x, 16.6 - l, z), 2, SILVER);
            s.disc(v(x, 16.4 - l, z), v(0, 1, 0), 1.7, .8, 5, SILVER);
         }
      }
   }

   // ---------------------------------------------------------------- the Night Nurse

   /** A bell of quilts, a bonnet, and what puts lights out. 62 high. */
   private static void nurse(SculptProps s) {
      Mat[] quilt = {BLUE, BLUED, LILAC, MIST, BLUED, LINEND, BLUE};
      s.bone("skirt", "root", v(0, 32, 0));
      s.limb(v(0, 3, 0), v(0, 32, 0), 11, VOID);
      for (int layer = 0; layer < 3; layer++) {
         s.bone("quilt" + layer, "skirt", v(0, 33 - layer * 3, 0));
         int n = 15 + layer * 2;
         double y0 = 33.6 - layer * 8.6, y1 = layer == 2 ? 1 : y0 - 11.6, r0 = 5 + layer * 4, r1 = r0 + 5.2;
         for (int i = 0; i < n; i++) {
            double q = Math.PI * 2 * (i + .5 * (layer & 1)) / n, c = Math.cos(q), w = Math.sin(q), wide = 2.3 * Math.PI * r1 / n;
            double[] a = v(c * r0, y0, w * r0 * .92), b = v(c * r1, y1 + (layer == 2 ? hash(i, 6, 83) : 0), w * r1 * .92), side = v(-w, 0, c);
            // each strip in two patches, a stitched hem under them
            double[] m = mix(a, b, .5);
            s.bar(a, mix(a, b, .53), side, wide * .92, 1.5, quilt[(i * 3 + layer * 2) % 7]);
            s.bar(m, b, side, wide, 1.7, quilt[(i * 5 + layer + 3) % 7]);
            s.bar(mix(a, b, .94), mix(a, b, 1.05), side, wide * 1.02, 2.3, LINEND);
            if ((i + layer) % 4 == 0) {
               double[] p = mix(a, b, .3);
               s.box(p[0] + c * .9 - .6, p[1] - .6, p[2] + w * .9 - .6, p[0] + c * .9 + .6, p[1] + .6, p[2] + w * .9 + .6, STAR);
            }
         }
      }
      // an apron, starched
      s.bone("apron", "skirt", v(0, 34, 5));
      s.bar(v(0, 34, 5.6), v(0, 21, 12.4), v(1, 0, 0), 9.4, .9, LINEN);
      s.bar(v(0, 21.6, 12.3), v(0, 9, 17.2), v(1, 0, 0), 11, .9, LINEN);
      s.bar(v(0, 10, 16.9), v(0, 7.4, 18), v(1, 0, 0), 12, 1.3, LINEND);
      s.bone("chest", "root", v(0, 33, 0));
      s.limb(v(0, 32, 0), v(0, 47, 0), 8.4, BLUED);
      s.box(-5.2, 40, -3.6, 5.2, 47, 3.8, BLUED);
      s.bar(v(0, 34, 4.6), v(0, 45.6, 4.4), v(1, 0, 0), 6.4, .8, LINEN);
      s.ring(v(0, 33.8, 0), v(0, 1, 0), 5, 1.4, 2.2, 14, LINEN, 0);
      s.ring(v(0, 47.2, 0), v(0, 1, 0), 3.6, 2, 1.6, 12, LINEN, 0);
      // keys to every nursery she had
      s.ring(v(5.4, 31.4, 3), v(1, 0, .4), 1.7, .5, .5, 9, SILVER, 0);
      for (int i = 0; i < 3; i++) {
         s.limb(v(5.7, 30, 2 + i), v(6.4 + .2 * i, 25.6 - i, 1.4 + i * 1.4), .7, SILVER);
      }
      s.bone("head", "chest", v(0, 48, 0));
      s.limb(v(0, 46.6, 0), v(0, 50, 0), 3, VOID);
      s.box(-4.4, 49, -3.6, 4.4, 58, 2.4, VOID);
      // the bonnet: a cap, a wide frill, ribbons
      for (int i = 0; i < 9; i++) {
         double q = Math.PI * (i + .5) / 9, c = Math.cos(q), w = Math.sin(q);
         s.bar(v(c * 5.6, 53 + w * 6, -5.6), v(c * 5.8, 53 + w * 6.2, 3), v(-w, c, 0), 2.7, 1.2, LINEN);
         s.bar(v(c * 3, 53 + w * 3.4, -7.4), v(c * 5.6, 53 + w * 6, -5.2), v(-w, c, 0), 2.4, 1.2, LINEN);
      }
      s.box(-3.4, 50, -7.8, 3.4, 56.6, -6.4, LINEND);
      for (int i = 0; i < 21; i++) {
         double q = Math.toRadians(-52 + 284.0 * i / 20), c = Math.cos(q), w = Math.sin(q);
         s.bar(v(c * 5.6, 53.4 + w * 5.8, 2.6), v(c * 9.2, 53.4 + w * 8.8, 4.6 + 1.6 * (i % 2)), v(-w, c, 0), 2.6, .6, i % 2 == 0 ? LINEN : LINEND);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 1, 47.4, 4.4), v(d * 5, 49, 4.8), v(0, 1, 0), 2.4, .8, BLUE);
         s.bar(v(d * 1, 47.4, 4.6), v(d * 2.6, 39.6, 5.2), v(1, 0, 0), 1.7, .6, BLUE);
      }
      // where a face would be: a thin moon, and nothing round it
      s.bone("moon", "head", v(0, 53.4, 2));
      crescent(s, .8, 53.4, 2.6, 4.3, 1, MOONL);
      s.box(.9, 54.4, 2.4, 2.4, 54.9, 3, STAR);
      s.box(1.3, 51.6, 2.4, 2.3, 52.1, 3, STAR);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("arm" + side(d), "chest", v(d * 6, 45, 0));
         for (int i = 0; i < 3; i++) {
            double[] a = v(d * (6.6 + i * 1.4), 45 - i * 2.6, 0);
            double r = new double[] {3.1, 3.4, 2.5}[i];
            s.box(a[0] - r, a[1] - r * .85, -r, a[0] + r, a[1] + r * .85, r, i % 2 == 0 ? BLUE : BLUED);
         }
         s.limb(v(d * 9.6, 40, 0), v(d * 11.2, 33.6, 0), 2.6, BLUED);
         s.bone("fore" + side(d), "arm" + side(d), v(d * 11.2, 33.6, 0));
         s.limb(v(d * 11.2, 34, 0), v(d * 11.4, 24.6, 3), 2.2, BLUED);
         s.ring(v(d * 11.4, 26, 2.6), v(0, 1, -.3), 1.9, .8, 1.6, 8, LINEN, 0);
         for (int i = 0; i < 4; i++) {
            s.limb(v(d * 11.4 + (i - 1.5) * .8, 24.6, 3.2), v(d * 11.4 + (i - 1.5) * .9, 20.8, 4.4), .8, VOID);
         }
      }
      // the snuffer: a pole as long as she is, a bell at its end
      s.bone("snuffer", "foreR", v(-11.4, 22.4, 4));
      s.limb(v(-11.4, 22.4, -22), v(-11.4, 22.4, 33), 1.3, SILVER);
      s.ring(v(-11.4, 22.4, -23.4), v(1, 0, 0), 1.6, .8, .8, 9, SILVER, 0);
      for (int i = 0; i < 4; i++) {
         s.ring(v(-11.4, 22.4, 5 + i * 1.2), v(0, 0, 1), .9, .6, .8, 7, i % 2 == 0 ? BLUE : LINEN, 0);
      }
      s.limb(v(-11.4, 23, 33), v(-11.4, 19.6, 34), 1.4, SILVER);
      for (int i = 0; i < 4; i++) {
         s.disc(v(-11.4, 19.4 - i * 1.7, 34), v(0, 1, 0), 1.8 + i * 1.1, 1.8, 7, i == 3 ? LEAD : SILVER);
      }
      s.disc(v(-11.4, 13.3, 34), v(0, 1, 0), 4, .5, 7, VOID);
      // the cradle on her other arm, with somebody's place in it
      s.bone("cradle", "foreL", v(11.4, 22, 4));
      s.ring(v(11.4, 17.4, 4), v(1, 0, 0), 5, .9, .9, 14, WOODD, 0);
      s.box(7.6, 9, -3.6, 15.2, 10.6, 11.6, WOOD);
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(11.4 + d * 3.8, 9.4, 4), v(11.4 + d * 5, 15.4, 4), v(0, 0, 1), 15.4, 1.1, WOOD);
         s.bar(v(11.4 + d * 4.6, 13.6, 4), v(11.4 + d * 5.1, 15.8, 4), v(0, 0, 1), 16, 1.6, WOODD);
         double z = 4 + d * 5.4;
         double[] last = null;
         for (int i = 0; i <= 6; i++) {
            double q = Math.toRadians(-60 + 20 * i);
            double[] p = v(11.4 + Math.sin(q) * 8, 16.4 - Math.cos(q) * 8.6, z);
            if (last != null) {
               s.limb(last, p, 1.2, WOODD);
            }
            last = p;
         }
      }
      s.box(7, 9.4, -4.6, 15.8, 17.6, -3.4, WOOD);
      s.box(7, 9.4, 11.4, 15.8, 14.6, 12.4, WOOD);
      s.box(8, 10.4, -3, 14.8, 13.4, 11.2, WOOL);
      s.box(7.8, 12.8, 1, 15, 14.2, 11.4, LILAC);
   }
}
