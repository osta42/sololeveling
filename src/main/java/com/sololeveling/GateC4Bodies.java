package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/** The herd, its dogs, its drovers and the Drover. Sixteenths of a block, feet at 0, faces to the south. */
final class GateC4Bodies {
   static final Mat CLOUD = mat(Sculpt.CLOTH, .03, .1, 0x565a72, 0x4c5067, 0x62667e), CLOUDL = mat(Sculpt.CLOTH, .07, .1, 0x8b8fa4, 0x7d8197, 0x9a9eb1), CLOUDD = mat(Sculpt.CLOTH, .02, .1, 0x34364a, 0x2c2e40, 0x3d3f55), LITUP = mat(Sculpt.CLOTH, .16, .1, 0xc79a64, 0xb58a58, 0xd6aa74),
      SPARK = mat(Sculpt.GLOW, 4, 0, 0xe4ecff), VEIN = mat(Sculpt.GLOW, 1.5, 0, 0xb9c8ff, 0xaabcf8), RAIN = mat(Sculpt.CLOTH, .10, .4, 0x98a6bd, 0x8898b0, 0xa8b6cb),
      FELT = mat(Sculpt.CLOTH, 0, .05, 0x3a302c, 0x322925, 0x443935), FELTD = mat(Sculpt.CLOTH, 0, .05, 0x241e1d, 0x1d1817, 0x2c2524), TRIM = mat(Sculpt.CLOTH, .04, .2, 0xc98a34, 0xb87c2c, 0xd99a42), PALE = mat(Sculpt.CLOTH, 0, .1, 0xb9aa8c, 0xa99a7d, 0xc8ba9c), WOOL = mat(Sculpt.CLOTH, .02, .1, 0x4b4746, 0x403c3c, 0x575352), WOOLL = mat(Sculpt.CLOTH, .03, .1, 0x77706a, 0x6a635e, 0x857d76),
      HIDE = mat(Sculpt.CLOTH, 0, .2, 0x6a4a32, 0x5c402b, 0x78553a), VOID = mat(Sculpt.CLOTH, 0, 0, 0x100f16, 0x0c0b11), POLE = mat(Sculpt.PLANK, 0, .2, 0x9a7a4c, 0x8a6c42, 0xaa8a58), ROPE = mat(Sculpt.CLOTH, 0, .1, 0xcdbb92, 0xbdab83), BRASS = mat(Sculpt.METAL, .05, .9, 0xc89a48, 0xb68a3e, 0xdaac58), IRON = mat(Sculpt.METAL, 0, .8, 0x565a62, 0x4a4e56, 0x64686f), COPPER = mat(Sculpt.METAL, .04, .9, 0xb8683c, 0xa65c34, 0xc87848), EYE = mat(Sculpt.GLOW, 5, 0, 0xffd27a), RIB = mat(Sculpt.PLANK, 0, .2, 0x8a7c66, 0x7a6d59, 0x9a8c74);

   private GateC4Bodies() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "heeler" -> heeler(s);
         case "rodbearer" -> rodbearer(s);
         case "thunderhead" -> thunderhead(s);
         case "drover" -> drover(s, "root");
         case "rider" -> rider(s);
         case "calf" -> calf(s);
         default -> {
         }
      }
   }

   private static String side(int d) {
      return d < 0 ? "R" : "L";
   }

   // ---------------------------------------------------------------- cloud

   /** A heap of cloud: three boxes through each other, none of them straight. */
   static void lump(SculptProps s, double x, double y, double z, double r, int seed, Mat m) {
      double a = hash(seed, 1, 3) * 1.4 - .7, b = hash(seed, 2, 3) * .9 - .45, c = Math.cos(a), w = Math.sin(a);
      s.bar(v(x - w * r * .3, y - r * .72, z - c * r * .2), v(x + w * r * .3, y + r * .72, z + c * r * .2), v(c, 0, -w), r * 1.75, r * 1.5, m);
      s.bar(v(x - c * r, y - b * r * .5, z + w * r), v(x + c * r, y + b * r * .5, z - w * r), v(0, 1, 0), r * 1.2, r * 1.35, m);
      s.bar(v(x - w * r, y + b * r * .4, z - c * r), v(x + w * r, y - b * r * .4, z + c * r), v(0, 1, 0), r * 1.3, r * 1.2, m);
   }

   /** A crooked line of lightning. */
   static void crack(SculptProps s, double[] a, double[] b, double bend, double wd, int parts, int seed, Mat m) {
      double[] last = a;
      for (int i = 1; i <= parts; i++) {
         double[] p = mix(a, b, i / (double)parts);
         if (i < parts) {
            p[0] += (hash(i, seed, 11) - .5) * bend * 2;
            p[1] += (hash(i, seed, 12) - .5) * bend * 2;
            p[2] += (hash(i, seed, 13) - .5) * bend * 2;
         }
         s.limb(last, p, wd * (1 - .35 * i / parts), m);
         last = p;
      }
   }

   /** Horns that go out, then up, then forward, and end in a fork. */
   private static void horns(SculptProps s, double y, double z, double k) {
      for (int d = -1; d <= 1; d += 2) {
         double[] a = v(d * 3 * k, y, z), b = v(d * 11 * k, y + 1.5 * k, z - 1.5 * k), c = v(d * 15 * k, y + 9 * k, z + .5 * k), e = v(d * 12.4 * k, y + 15 * k, z + 6 * k), f = v(d * 14 * k, y + 21 * k, z + 8 * k), g = v(d * 9 * k, y + 18.6 * k, z + 12 * k);
         s.limb(a, b, 3.4 * k, CLOUDD);
         s.limb(b, c, 2.5 * k, VEIN);
         s.limb(c, e, 1.8 * k, SPARK);
         s.limb(e, f, 1.1 * k, SPARK);
         s.limb(e, g, 1.1 * k, SPARK);
      }
   }

   /** One of the herd: 52 high at the hump. Bones named after {@code n}: trunk, head, four legs. */
   static void beast(SculptProps s, String n, int seed) {
      s.bone("trunk" + n, "root", v(0, 26, 0));
      lump(s, 0, 37, 9, 11, seed, CLOUD);
      lump(s, 1, 43.5, 5, 7.6, seed + 1, CLOUDL);
      lump(s, 0, 31, -5, 9.6, seed + 2, CLOUD);
      lump(s, 0, 28, -17, 8.6, seed + 3, CLOUDD);
      lump(s, 0, 25, 14, 8, seed + 4, CLOUDD);
      lump(s, -1, 36, -11, 5.4, seed + 5, CLOUDL);
      // lit from below by the last light under the storm
      s.box(-6, 17.4, -15, 6, 19, 12, LITUP);
      for (int d = -1; d <= 1; d += 2) {
         crack(s, v(d * 10.2, 42, 8), v(d * 9.4, 22, -16), 3, 1, 5, seed + d, VEIN);
         // rain runs down out of the mane
         for (int i = 0; i < 4; i++) {
            double z = 18 - i * 6, h = hash(i, seed, d + 5);
            s.limb(v(d * (8.4 + h), 30, z), v(d * (9.6 + h), 13 + 5 * h, z - 7), 1.1, RAIN);
         }
      }
      // what it leaves behind it
      for (int i = 0; i < 4; i++) {
         double h = hash(i, seed, 9);
         s.bar(v((i - 1.5) * 4, 27 + 4 * h, -22), v((i - 1.5) * 6, 28 + 9 * h, -36 - 9 * h), v(1, 0, 0), 5.4 - 2 * h, 3.6, i % 2 == 0 ? CLOUDD : CLOUD);
      }
      s.bone("head" + n, "trunk" + n, v(0, 32, 18));
      s.limb(v(0, 34, 15), v(0, 27, 27), 11, CLOUD);
      s.bar(v(0, 30, 24), v(0, 17, 34), v(1, 0, 0), 8.4, 8, CLOUDD);
      s.bar(v(0, 21, 32), v(0, 15, 36.4), v(1, 0, 0), 6, 5.4, CLOUD);
      lump(s, 0, 35, 22, 5.6, seed + 7, CLOUDL);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 4.4 - .8, 24, 28, d * 4.4 + .8, 25.8, 30.4, SPARK);
      }
      s.limb(v(0, 17, 31), v(0, 8, 29), 2.4, RAIN);
      horns(s, 31, 27, 1);
      for (int k = 0; k < 4; k++) {
         int d = k % 2 * 2 - 1;
         boolean fore = k < 2;
         double z = fore ? 11 : -16, x = d * (fore ? 6 : 5.4);
         s.bone((fore ? "fore" : "hind") + side(d) + n, "trunk" + n, v(x, 24, z));
         s.limb(v(x, 26, z), v(x, 12, z + (fore ? -1 : -3.4)), 5.2, CLOUDD);
         s.limb(v(x, 13, z + (fore ? -1 : -3.4)), v(x, 2, z + 1), 3.2, CLOUDD);
         s.box(x - 2.2, 0, z - 1, x + 2.2, 2.4, z + 3.6, VEIN);
      }
   }

   /** One of them come down among hunters: heavier, and its legs have knees. 48 high. */
   private static void thunderhead(SculptProps s) {
      s.bone("trunk", "root", v(0, 24, 0));
      lump(s, 0, 34, 8, 12, 41, CLOUD);
      lump(s, -2, 42, 5, 7.6, 42, CLOUDL);
      lump(s, 3, 40, 11, 6.4, 43, CLOUDL);
      lump(s, 0, 29, -6, 10.4, 44, CLOUD);
      lump(s, 0, 26, -18, 9, 45, CLOUDD);
      lump(s, 0, 23, 13, 8.6, 46, CLOUDD);
      lump(s, 3, 35, -13, 6, 47, CLOUDL);
      lump(s, -4, 36, -7, 5.4, 48, CLOUDL);
      s.box(-7, 14.6, -16, 7, 16.4, 12, LITUP);
      s.bone("veins", "trunk", v(0, 28, 0));
      for (int d = -1; d <= 1; d += 2) {
         crack(s, v(d * 11, 41, 10), v(d * 10.6, 20, -14), 3, 1.3, 6, 50 + d, VEIN);
         crack(s, v(d * 10.6, 31, -2), v(d * 10, 27, -22), 2.4, 1, 4, 54 + d, VEIN);
         crack(s, v(d * 11.4, 34, 4), v(d * 9.4, 17, 14), 2.4, .9, 4, 58 + d, VEIN);
      }
      s.bone("mane", "trunk", v(0, 34, 10));
      for (int d = -1; d <= 1; d += 2) {
         for (int i = 0; i < 9; i++) {
            double z = 20 - i * 3, h = hash(i, 3, d + 5);
            s.limb(v(d * (8 + 2 * h), 32, z), v(d * (10.4 + h), 8 + 8 * h, z - 4), i % 3 == 0 ? 1.8 : 1.1, i % 3 == 0 ? CLOUDD : RAIN);
         }
      }
      s.bone("head", "trunk", v(0, 30, 17));
      s.limb(v(0, 32, 14), v(0, 24, 27), 12.4, CLOUD);
      s.bar(v(0, 28, 23), v(0, 14, 34), v(1, 0, 0), 9.4, 9, CLOUDD);
      s.bar(v(0, 18, 32), v(0, 12, 36.6), v(1, 0, 0), 7, 6, CLOUD);
      lump(s, 0, 33, 22, 6.4, 61, CLOUDL);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 4.9 - .8, 22, 27.6, d * 4.9 + .8, 24, 30.4, SPARK);
         s.box(d * 2 - .7, 12.6, 36, d * 2 + .7, 14, 38, VOID);
         s.bar(v(d * 6, 30, 22), v(d * 12, 27, 18), v(0, .3, 1), 4, 1.4, CLOUDD);
         for (int i = 0; i < 2; i++) {
            s.limb(v(d * (1 + i * 1.6), 14, 32), v(d * (1.4 + i * 1.8), 3 + i * 2, 29), 1.3, RAIN);
         }
      }
      horns(s, 30, 26, 1.2);
      s.bone("tail", "trunk", v(0, 30, -25));
      for (int i = 0; i < 5; i++) {
         double h = hash(i, 6, 9);
         s.bar(v((i - 2) * 1.6, 31, -24), v((i - 2) * 3.4, 22 - 7 * h, -34 - 7 * h), v(1, 0, 0), 3.4, 2.4, i % 2 == 0 ? CLOUDD : CLOUD);
      }
      for (int k = 0; k < 4; k++) {
         int d = k % 2 * 2 - 1;
         boolean fore = k < 2;
         double z = fore ? 11 : -17, x = d * (fore ? 7 : 6), back = fore ? 0 : -3;
         String q = (fore ? "fore" : "hind") + side(d);
         s.bone(q, "trunk", v(x, 22, z));
         s.limb(v(x, 25, z), v(x, 11, z + back), 7, CLOUD);
         s.bone("shin" + q, q, v(x, 12, z + back));
         s.limb(v(x, 13, z + back), v(x, 2, z + 1), 4.2, CLOUDD);
         s.box(x - 3, 0, z - 1.6, x + 3, 3, z + 4.4, VEIN);
         s.box(x - 3.3, 2.6, z - 1.8, x + 3.3, 4.2, z + 3.4, CLOUDD);
      }
   }

   /** A small one, all legs and head. 17 high. */
   private static void calf(SculptProps s) {
      s.bone("trunk", "root", v(0, 9, 0));
      lump(s, 0, 11.4, 2.4, 4.4, 71, CLOUDL);
      lump(s, 0, 10.8, -4, 3.8, 72, CLOUD);
      lump(s, 0, 14, 0, 2.8, 73, CLOUDL);
      s.box(-2.6, 7, -4, 2.6, 7.8, 3.4, LITUP);
      s.bone("tail", "trunk", v(0, 12, -7));
      s.limb(v(0, 12, -7), v(0, 9, -11), 1.3, CLOUD);
      lump(s, 0, 8, -11.6, 1.5, 74, CLOUDL);
      s.bone("head", "trunk", v(0, 14, 5));
      s.limb(v(0, 14, 4), v(0, 15, 8.4), 5.6, CLOUD);
      s.bar(v(0, 15.4, 7), v(0, 11.6, 13), v(1, 0, 0), 4.6, 4.2, CLOUDL);
      s.box(-1.9, 10.6, 11.8, 1.9, 12.6, 13.8, CLOUDD);
      lump(s, 0, 18.2, 7.4, 2.2, 75, CLOUDL);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 2.4 - .5, 14, 9.6, d * 2.4 + .5, 15.7, 11.2, VOID);
         s.box(d * 2.8 - .3, 14.9, 10, d * 2.8 + .3, 15.5, 10.6, SPARK);
         s.bar(v(d * 2.4, 16.6, 7), v(d * 6.4, 15.4, 5.6), v(0, .3, 1), 2.6, .8, CLOUD);
         s.limb(v(d * 1.6, 18, 7), v(d * 2.4, 20.4, 7.6), 1, VEIN);
      }
      for (int k = 0; k < 4; k++) {
         int d = k % 2 * 2 - 1;
         double z = k < 2 ? 3.6 : -4.6, x = d * 2.7;
         s.bone((k < 2 ? "fore" : "hind") + side(d), "trunk", v(x, 8.4, z));
         s.limb(v(x, 9, z), v(x, 1, z + .3), 2, CLOUDD);
         s.box(x - 1.3, 0, z - 1, x + 1.3, 1.3, z + 1.7, VEIN);
      }
   }

   // ---------------------------------------------------------------- the first of the herd

   /** A great heap: small ones over the face of a large one, pale above, dark below, and the last light on its belly. */
   private static void heap(SculptProps s, double x, double y, double z, double rx, double ry, int n, int seed) {
      lump(s, x, y, z - 2, Math.min(rx, ry) * .8, seed, CLOUD);
      n = n * 9 / 4;
      for (int i = 0; i < n; i++) {
         double u = 1 - 2 * (i + .5) / n, q = i * 2.39996 + seed, r = Math.sqrt(1 - u * u), h = hash(i, seed, 21), cz = Math.cos(q) * r;
         if (cz < -.35) {
            continue; // nobody sees it from behind
         }
         Mat m = u > .35 ? CLOUDL : u > -.2 ? CLOUD : u > -.62 ? CLOUDD : LITUP;
         lump(s, x + Math.sin(q) * r * rx * .9, y + u * ry * .88, z + cz * ry * .66, Math.min(rx, ry) * (.24 + .17 * h), seed * 31 + i, m);
      }
   }

   /** The storm itself, running, with its flank to the hunters: 110 blocks long, 78 high. Whole blocks; its middle is over the origin. */
   static void leader(SculptProps s, double ox, double oy, double oz) {
      s.blocksAt(ox, oy, oz, 0);
      s.bone("trunk", "root", v(0, 38, 0));
      heap(s, 14, 46, 0, 21, 17, 17, 1);
      heap(s, 8, 58, -3, 14, 10, 12, 2);
      heap(s, -8, 42, 0, 18, 13, 14, 3);
      heap(s, -28, 40, 0, 15, 12, 13, 4);
      heap(s, 26, 34, 2, 11, 10, 10, 5);
      heap(s, -20, 50, -3, 12, 7, 9, 6);
      s.bone("veins", "trunk", v(0, 42, 0));
      crack(s, v(16, 60, 13), v(-26, 38, 13), 5, 1, 9, 101, VEIN);
      crack(s, v(4, 50, 14), v(12, 30, 13), 4, .7, 5, 102, VEIN);
      crack(s, v(-14, 46, 13), v(-34, 33, 11), 4, .6, 5, 103, VEIN);
      s.bone("tail", "trunk", v(-40, 44, 0));
      for (int i = 0; i < 17; i++) {
         double h = hash(i, 3, 22), t = i / 16.0;
         lump(s, -40 - 26 * t, 42 + 7 * Math.sin(t * 5) - 4 * t + 5 * (h - .5), i % 3 - 1, 5.4 * (1 - t) + 1.3 + h, 300 + i, i % 3 == 0 ? CLOUDL : i % 3 == 1 ? CLOUD : CLOUDD);
      }
      s.bone("head", "trunk", v(30, 50, 0));
      heap(s, 36, 49, 0, 10, 9, 11, 7);
      heap(s, 45, 41, 1, 8, 7, 9, 8);
      heap(s, 52, 34, 1, 6, 5, 8, 9);
      s.bar(v(56, 31, 3), v(50, 28, 3), v(0, 0, 1), 6, 2, CLOUDD);
      s.bone("eye", "head", v(44, 45, 6));
      s.box(42.6, 44, 6, 46, 45.8, 9, SPARK);
      s.bone("horns", "head", v(38, 57, 0));
      for (int d = -1; d <= 1; d += 2) {
         double z = d * 5;
         s.limb(v(38, 55, z), v(34, 62, z * 1.7), 3.6, CLOUDD);
         s.limb(v(34, 62, z * 1.7), v(37, 71, z * 2), 2.6, VEIN);
         s.limb(v(37, 71, z * 2), v(47, 75, z * 1.8), 1.8, SPARK);
         s.limb(v(47, 75, z * 1.8), v(55, 80, z * 1.6), 1, SPARK);
         s.limb(v(47, 75, z * 1.8), v(56, 73, z * 1.4), 1, SPARK);
      }
      // its legs are the rain it stands in
      double[][] legs = {{20, 32, 34, 20, 42, 6}, {12, 32, 16, 18, 8, 4}, {-24, 32, -16, 19, -22, 5}, {-32, 32, -42, 20, -54, 7}};
      for (int k = 0; k < 4; k++) {
         double[] l = legs[k];
         double z = k % 2 == 0 ? 3 : -4;
         s.bone("leg" + k, "trunk", v(l[0], l[1], z));
         for (int i = 0; i < 3; i++) {
            lump(s, l[0] + (l[2] - l[0]) * i / 3, l[1] + (l[3] - l[1]) * i / 3, z, 5.4 - i * .8, 120 + k * 9 + i, k % 2 == 0 ? CLOUD : CLOUDD);
            lump(s, l[2] + (l[4] - l[2]) * i / 3, l[3] + (l[5] - l[3]) * i / 3, z, 3.6 - i * .6, 124 + k * 9 + i, CLOUDD);
         }
         s.limb(v(l[4], l[5] + 2, z), v(l[4] + 3, l[5] - 2, z), 3.6, VEIN);
      }
      s.bone("rain", "root", v(0, 30, 0));
      for (int i = 0; i < 46; i++) {
         double x = -46 + i * 2.1, h = hash(i, 5, 23);
         s.bar(v(x, 34 - 5 * h, -5 + 4 * h), v(x - 9 - 6 * h, 2 + 8 * h, -5 + 4 * h), v(1, 0, 0), .5 + .5 * h, .3, RAIN);
      }
   }

   // ---------------------------------------------------------------- those who drive it

   /** A herding dog of wet wool with the wind in it. 17 high. */
   private static void heeler(SculptProps s) {
      s.bone("mid", "root", v(0, 11, 0));
      s.limb(v(0, 11.4, 8), v(0, 11, -8), 7, WOOL);
      s.box(-3.4, 8.4, -7, 3.4, 11, 7, FELTD);
      for (int row = 0; row < 3; row++) {
         for (int i = 0; i < 7; i++) {
            for (int d = -1; d <= 1; d += 2) {
               double z = 8 - i * 2.7 - row * .8, h = hash(i, row, d + 4);
               s.bar(v(d * (1.2 + row), 15.4 - row * 1.3, z), v(d * (4.4 + row * .7), 9.4 - row * 2 + 2 * h, z - 4 - 2 * h), v(0, .4, 1), 3.2, 1, (i + row) % 3 == 0 ? WOOLL : WOOL);
            }
         }
      }
      s.bone("neck", "mid", v(0, 12, 7));
      s.limb(v(0, 12, 6), v(0, 15, 12), 5.6, WOOL);
      for (int i = 0; i < 10; i++) {
         double q = i * .628, c = Math.cos(q), w = Math.sin(q);
         s.bar(v(c * 2.4, 13.4 + w * 2.4, 8), v(c * 6.4, 13 + w * 6 - 1, 5 - hash(i, 2, 8) * 2), v(-w, c, 0), 3.4, 1, i % 3 == 0 ? WOOLL : WOOL);
      }
      s.bone("head", "neck", v(0, 15, 12));
      s.box(-2.7, 13, 10.6, 2.7, 18, 16, WOOL);
      s.box(-1.6, 13.2, 15.6, 1.6, 15.8, 21, WOOLL);
      s.box(-1, 14.8, 20.6, 1, 16.2, 21.7, VOID);
      s.bone("jaw", "head", v(0, 13.6, 15));
      s.box(-1.4, 12, 14.6, 1.4, 13.2, 20, WOOL);
      for (int i = 0; i < 4; i++) {
         s.shard(v(-1.1 + i * .73, 12.9, 19.4 - i % 3 * .6), v(-1.1 + i * .73, 14.3, 19.6 - i % 3 * .6), .5, PALE);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.bone("neck", null, null);
         s.bone("head", null, null);
         s.box(d * 2.6 - .4, 15.6, 13.6, d * 2.6 + .4, 16.8, 15.4, EYE);
         s.bone("ear" + side(d), "head", v(d * 2, 17.4, 12));
         s.bar(v(d * 2, 17.6, 12.6), v(d * 4.4, 21, 7.6), v(0, .4, 1), 3.2, .9, WOOL);
         s.bar(v(d * 4.2, 21, 8), v(d * 6, 19.4, 3), v(0, .4, 1), 2.4, .8, WOOLL);
      }
      // a bell without a tongue
      s.bone("bell", "neck", v(0, 11, 12));
      s.box(-1.5, 8, 10.8, 1.5, 11, 13.6, BRASS);
      s.box(-2, 7.4, 10.4, 2, 8.4, 14, BRASS);
      for (int k = 0; k < 4; k++) {
         int d = k % 2 * 2 - 1;
         boolean fore = k < 2;
         double z = fore ? 6 : -7, x = d * 3;
         String q = (fore ? "fore" : "hind") + side(d);
         s.bone(q, "mid", v(x, 11, z));
         s.limb(v(x, 12, z), v(x + d * .3, 5.6, z + (fore ? -1.4 : -1.8)), fore ? 2.8 : 3.8, WOOL);
         s.bone("shin" + q, q, v(x + d * .3, 6, z + (fore ? -1.4 : -1.8)));
         s.limb(v(x + d * .3, 6.4, z + (fore ? -1.4 : -1.8)), v(x + d * .4, .8, z + .4), 1.8, WOOLL);
         s.box(x + d * .4 - 1.4, 0, z - .6, x + d * .4 + 1.4, 1.2, z + 2.8, WOOL);
      }
      // and its tail is weather
      s.bone("tail", "mid", v(0, 13, -8));
      for (int i = 0; i < 6; i++) {
         double h = hash(i, 7, 7);
         s.bar(v((i - 2.5) * .5, 13, -8), v((i - 2.5) * 2, 15 + 5 * h, -19 - 5 * h), v(1, 0, 0), 2.6, .9, i % 2 == 0 ? CLOUD : CLOUDL);
      }
   }

   /** A drover's hand: a stiff wet cape, a hood, and iron rods on its back. 36 high without them. */
   private static void rodbearer(SculptProps s) {
      s.bone("hips", "root", v(0, 14, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "root", v(d * 3, 14, 0));
         s.limb(v(d * 3, 15, 0), v(d * 3.6, 3, 0), 4, FELTD);
         s.box(d * 3.6 - 2.4, 0, -2.4, d * 3.6 + 2.4, 5, 3.6, HIDE);
         s.box(d * 3.6 - 2, 0, 3, d * 3.6 + 2, 2.6, 5.4, HIDE);
         s.ring(v(d * 3.6, 5, .4), v(0, 1, 0), 2.9, .8, 1.2, 8, ROPE, 0);
      }
      s.bone("chest", "hips", v(0, 16, 0));
      s.box(-4.6, 13, -3, 4.6, 26, 3, FELTD);
      for (int i = 0; i < 16; i++) {
         double q = Math.PI * 2 * (i + .5) / 16, c = Math.cos(q), w = Math.sin(q);
         if (w > .84) {
            continue;
         }
         double lo = 7 + 3 * hash(i, 1, 5);
         s.bar(v(c * 7.4, 27.4, w * 4.6), v(c * 11, lo, w * 8), v(-w, 0, c), 4, 1.1, i % 3 == 0 ? FELTD : FELT);
         s.bar(v(c * 10.7, lo + 2, w * 7.8), v(c * 11.2, lo, w * 8.3), v(-w, 0, c), 4.1, 1.4, i % 2 == 0 ? TRIM : FELT);
      }
      // the shoulders are as square as a yoke
      s.box(-10.4, 26, -4.6, 10.4, 28.2, 4.6, FELT);
      s.box(-9, 28, -3.6, 9, 29.4, 3.6, FELT);
      for (int i = 0; i < 6; i++) {
         s.box(-10.8 + i * 3.6, 25.2, 4.2, -9 + i * 3.6, 26.8, 5.2, TRIM);
      }
      s.bone("head", "chest", v(0, 29, 0));
      s.box(-3, 28.6, -2.6, 3, 34.6, 2.8, VOID);
      for (int i = 0; i < 9; i++) {
         double q = Math.PI * (i / 8.0), c = Math.cos(q), w = Math.sin(q);
         s.bar(v(c * 4.2, 29 + w * 5.6, 4), v(c * 3.4, 29 + w * 6.4, -4.4), v(-w, c, 0), 2.6, 1.2, i % 3 == 0 ? WOOLL : WOOL);
      }
      s.shard(v(0, 34, -3), v(0, 39, -8), 3.4, WOOL);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 1.5 - .6, 31.2, 2.5, d * 1.5 + .6, 32.2, 3.2, EYE);
      }
      for (int i = 0; i < 5; i++) {
         s.limb(v(-2 + i, 29.6, 3), v(-2.4 + i * 1.2, 23 + 2 * hash(i, 5, 5), 4.4), .8, RAIN);
      }
      // the bundle on its back
      s.bone("rods", "chest", v(0, 24, -5));
      for (int i = 0; i < 4; i++) {
         double x = -5 + i * 3.4;
         s.limb(v(x * .6, 10, -7), v(x * 1.4, 44 + 3 * hash(i, 8, 5), -10), 1.1, i % 2 == 0 ? IRON : COPPER);
         s.box(x * 1.4 - 1.3, 43 + 3 * hash(i, 8, 5), -11.4, x * 1.4 + 1.3, 45.4 + 3 * hash(i, 8, 5), -8.8, COPPER);
      }
      s.ring(v(0, 22, -7.6), v(0, 1, 0), 4.6, 1, 1.4, 10, ROPE, 0);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("arm" + side(d), "chest", v(d * 8, 26, 1));
         s.limb(v(d * 8, 26.4, 1), v(d * 9.4, 18, 4), 4, FELT);
         s.limb(v(d * 9.2, 19, 3.6), v(d * 8.4, 16, 9.6), 2.8, FELTD);
         s.box(d * 8.4 - 1.6, 14.6, 8.6, d * 8.4 + 1.6, 17.6, 11.8, HIDE);
      }
      // a goad in its right hand: iron, a hook, a spark
      s.bone("goad", "armR", v(-8.4, 16, 10.2));
      s.limb(v(-8.4, 3, 6), v(-8.4, 40, 18), 1.5, POLE);
      s.shard(v(-8.4, 39, 17.6), v(-8.4, 49, 20.8), 2, COPPER);
      s.limb(v(-8.4, 41, 18.4), v(-8.4, 40, 23), 1, COPPER);
      s.box(-9.2, 48, 20, -7.6, 49.8, 21.8, SPARK);
      s.ring(v(-8.4, 37, 17), v(0, .95, .3), 1.7, .7, 2, 8, BRASS, 0);
   }

   // ---------------------------------------------------------------- the Drover

   /** On the back of the first of them. */
   private static void rider(SculptProps s) {
      s.at(0, 0, 0, 0, 1.55);
      beast(s, "M", 401);
      s.at(0, 1.6, -.55, 0, 1);
      drover(s, "trunkM");
      s.at(0, 0, 0, 0, 1);
   }

   /** 80 high to the crown of his hat, and nothing under his cloak but weather. */
   private static void drover(SculptProps s, String on) {
      s.bone("hips", on, v(0, 32, 0));
      for (int d = -1; d <= 1; d += 2) {
         String q = side(d);
         s.bone("leg" + q, "hips", v(d * 5, 32, 0));
         s.limb(v(d * 4.6, 34, 0), v(d * 7, 17, 2), 6, FELTD);
         s.bone("shin" + q, "leg" + q, v(d * 7, 18, 2));
         s.limb(v(d * 7, 19, 2), v(d * 8, 4, -1), 5.4, HIDE);
         s.box(d * 8 - 3, 0, -4, d * 8 + 3, 5, 4, HIDE);
         s.box(d * 8 - 2.4, 0, 3.4, d * 8 + 2.4, 3.4, 8, HIDE);
         s.shard(v(d * 8, 2, 7), v(d * 8, 6.4, 11), 2.4, HIDE);
         for (int i = 0; i < 3; i++) {
            s.ring(v(d * (7.7 - i * .24), 6.6 + i * 3.6, -.6 + i * .7), v(0, 1, 0), 3.7, .8, 1, 8, ROPE, 0);
         }
      }
      s.bone("chest", "hips", v(0, 36, 0));
      // what he is under it: ribs of old wood, and a storm that wants out
      for (int i = 0; i < 6; i++) {
         double y = 38 + i * 4, r = 8.4 - Math.abs(i - 3) * .7;
         for (int d = -1; d <= 1; d += 2) {
            s.limb(v(0, y + 2, -5), v(d * r, y + 1, -1), 1.7, RIB);
            s.limb(v(d * r, y + 1, -1.4), v(d * r * .74, y - 1, 5.4), 1.6, RIB);
            s.limb(v(d * r * .74, y - 1, 5), v(d * 1.8, y - 2, 7.6), 1.3, RIB);
         }
      }
      s.limb(v(0, 34, -5), v(0, 64, -4), 3, RIB);
      s.bone("storm", "chest", v(0, 47, 0));
      lump(s, 0, 42, 0, 5, 81, CLOUDD);
      lump(s, 1, 49, 0, 5.8, 82, CLOUD);
      lump(s, -1, 56, 0, 4.8, 83, CLOUDL);
      s.bone("bolt", "storm", v(0, 47, 0));
      crack(s, v(3, 60, 5), v(-3, 36, 5.6), 3.4, 1.4, 6, 84, SPARK);
      crack(s, v(-3, 54, 5), v(5, 43, 6), 2.4, .9, 4, 85, SPARK);
      // the cloak hangs from a yoke wider than any man
      s.bone("yoke", "chest", v(0, 62, 0));
      for (int i = 0; i < 9; i++) {
         double x = -24 + i * 6;
         s.bar(v(x - 3.4, 63 - Math.abs(x) * .05, -1), v(x + 3.4, 63 - Math.abs(x + 1) * .05, -1), v(0, 0, 1), 15 - Math.abs(i - 4) * .8, 3.4, i % 2 == 0 ? FELT : FELTD);
      }
      s.box(-17, 64, -7, 17, 66.6, 5, FELT);
      for (int i = 0; i < 13; i++) {
         s.box(-26 + i * 4, 60.4, 5.6, -23.4 + i * 4, 62.6, 7, i % 2 == 0 ? TRIM : FELTD);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 27 - 1.8, 58, -6, d * 27 + 1.8, 64.4, 4.4, FELT);
         for (int i = 0; i < 4; i++) {
            s.limb(v(d * 27, 58.4, -5 + i * 3), v(d * 28, 51 + 2 * hash(i, d, 6), -5.4 + i * 3.2), 1, TRIM);
         }
      }
      s.bone("cloak", "chest", v(0, 62, -5));
      for (int i = 0; i < 15; i++) {
         double t = i / 14.0 * 2 - 1, x0 = t * 25, x1 = t * 28.5, z0 = -7 + 5 * t * t, z1 = -14 + 9 * t * t, lo = 5 + 7 * hash(i, 1, 6);
         double[] a = v(x0, 63, z0), b = v(x1, lo, z1);
         s.bar(a, mix(a, b, .55), v(1, 0, .2 * t), 4.6, 1.5, i % 3 == 0 ? FELTD : FELT);
         s.bar(mix(a, b, .5), b, v(1, 0, -.2 * t), 5, 1.3, i % 3 == 1 ? FELTD : FELT);
         s.bar(mix(a, b, .9), mix(a, b, .96), v(1, 0, 0), 5.1, 1.8, TRIM);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.bone("flap" + side(d), "chest", v(d * 24, 62, 2));
         for (int i = 0; i < 6; i++) {
            double t = i / 5.0, x0 = d * (25 - 14.5 * t), x1 = d * (28 - 14 * t), z0 = 2 + 5 * t, z1 = 3 + 9 * t, lo = 8 + 6 * hash(i, d, 7);
            double[] a = v(x0, 62.4, z0), b = v(x1, lo, z1);
            s.bar(a, mix(a, b, .55), v(1, 0, 0), 4.6, 1.3, i % 3 == 0 ? FELTD : FELT);
            s.bar(mix(a, b, .5), b, v(1, 0, .2 * d), 4.8, 1.2, i % 3 == 1 ? FELTD : FELT);
            s.bar(mix(a, b, .9), mix(a, b, .96), v(1, 0, 0), 4.9, 1.7, TRIM);
            if (i == 5) {
               s.bar(v(a[0] - d * 1.6, a[1], a[2] + .7), v(b[0] - d * 1.6, b[1], b[2] + .7), v(1, 0, 0), 1.6, 1.4, TRIM);
            }
         }
      }
      // the bells of those that got away
      s.bone("bells", "chest", v(0, 60, 7));
      s.tube(v(-14, 60, 7.4), v(14, 60, 7.4), 8, 1, ROPE);
      for (int i = 0; i < 5; i++) {
         double x = -10 + i * 5, y = 52 + Math.abs(i - 2) * 1.9, r = i == 2 ? 2.6 : 1.9;
         s.box(x - r * .7, y - 1, 7, x + r * .7, y + r, 7 + r * 1.4, BRASS);
         s.box(x - r, y - r - 1, 6.6, x + r, y - .6, 7.4 + r * 1.6, BRASS);
      }
      // the head: a hat like a wet hill, two lights, a beard of rain
      s.bone("head", "chest", v(0, 65, 1));
      s.limb(v(0, 62, -1), v(0, 68, 1), 6, VOID);
      s.box(-4.4, 65.4, -3.4, 4.4, 73.4, 4.4, VOID);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 2.1 - .8, 69.4, 4, d * 2.1 + .8, 70.6, 5, EYE);
      }
      s.box(-4.8, 71.6, -4, 4.8, 73.4, 5.4, WOOL);
      s.limb(v(0, 72, 0), v(0, 81, -1), 11, WOOL);
      for (int row = 0; row < 4; row++) {
         int n = 13 - row * 2;
         for (int i = 0; i < n; i++) {
            double q = Math.PI * 2 * (i + row * .5) / n, c = Math.cos(q), w = Math.sin(q), h = hash(i, row, 9);
            s.bar(v(c * (5.4 - row), 75 + row * 3, w * (5.4 - row)), v(c * (10 - row * 1.3 + h), 71.4 + row * 3.2 - 2 * h, w * (10 - row * 1.3 + h)), v(-w, 0, c), 4.2, 1.8, (i + row) % 3 == 0 ? WOOLL : WOOL);
         }
      }
      s.bone("beard", "head", v(0, 67, 4));
      for (int i = 0; i < 9; i++) {
         double x = -4 + i, h = hash(i, 2, 9);
         s.limb(v(x, 68, 4.4), v(x * 1.3, 52 + 7 * h + Math.abs(x), 7 + h), i % 2 == 0 ? 1.3 : .9, i % 3 == 0 ? CLOUDL : RAIN);
      }
      for (int d = -1; d <= 1; d += 2) {
         String q = side(d);
         s.bone("arm" + q, "chest", v(d * 19, 60, 2));
         s.limb(v(d * 18, 60, 2), v(d * 22, 45, 5), 6.6, FELTD);
         s.bone("fore" + q, "arm" + q, v(d * 22, 46, 5));
         s.limb(v(d * 22, 47, 5), v(d * 21, 39, 17), 5, FELTD);
         s.ring(v(d * 21.2, 40, 15), v(0, -.55, .83), 3.6, 1, 2.6, 9, TRIM, 0);
         s.box(d * 21 - 2.6, 36, 16, d * 21 + 2.6, 41, 21, HIDE);
      }
      // the catching pole: six blocks of it, and a loop of rope
      s.bone("pole", "foreR", v(-21, 38.6, 18.6));
      s.limb(v(-21, 2, 15), v(-21, 60, 20.8), 2.2, POLE);
      s.limb(v(-21, 59, 20.7), v(-21, 98, 24.6), 1.7, POLE);
      for (int i = 0; i < 4; i++) {
         s.ring(v(-21, 30 + i * 3, 17.7 + i * .3), v(0, 1, .1), 1.7, .7, 1.6, 7, i % 2 == 0 ? TRIM : HIDE, 0);
      }
      s.bone("loop", "pole", v(-21, 96, 24.4));
      s.limb(v(-21, 97, 24.5), v(-22, 91, 27), 1, ROPE);
      s.ring(v(-25, 83, 28), v(.3, .12, 1), 9, 1.1, 1.1, 16, ROPE, 0);
      s.bone("caught", "pole", v(-21, 90, 24));
      s.limb(v(-21, 97, 24.5), v(-21, 66, 21.4), .7, ROPE);
      // the whip, rolled up, and unrolled: five lengths of lightning
      s.bone("coil", "foreL", v(21, 38, 20));
      s.limb(v(21, 38, 15), v(21, 39, 26), 2, HIDE);
      s.ring(v(21, 34, 21), v(1, 0, .2), 5, 1, 1, 12, VEIN, 0);
      s.ring(v(22, 34, 21), v(1, 0, -.1), 4, .8, .8, 10, SPARK, 0);
      s.bone("whip", "foreL", v(21, 38.6, 18.6));
      s.limb(v(21, 38, 15), v(21, 39, 27), 2, HIDE);
      String last = "whip";
      double[] at = v(21, 39, 26);
      for (int i = 0; i < LASH; i++) {
         s.bone("lash" + i, last, at);
         double[] to = v(21, 39, 26 + (i + 1) * 22);
         crack(s, at, to, 1.7, 1.9 - i * .22, 5, 90 + i, i % 2 == 0 ? VEIN : SPARK);
         last = "lash" + i;
         at = to;
      }
   }

   /** Lengths of his whip. */
   static final int LASH = 5;
}
