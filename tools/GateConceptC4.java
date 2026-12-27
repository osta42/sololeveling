import java.io.File;

/**
 * Concept art for gate c4, the Thunder Herd, and its Lord, the Drover (docs/gates/c4-thunder-herd.md). The bodies are those of GateC4Bodies.
 * Build and run: javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptC4.java
 * java -cp <tmp> GateConceptC4 docs/shots/gates/worlds/c4-thunder-herd.png <scale> <samples>
 */
public class GateConceptC4 extends GateConcept {
   static final Mat GOLDG = mat(ROCK, 0, .02, 0xb08a3e, 0xa27e36, 0xc09a4a, 0x96753a), GOLDD = mat(ROCK, 0, .02, 0x8a6c34, 0x7c602e, 0x98783c), ROAD = mat(ROCK, 0, .08, 0x5c4632, 0x503c2b, 0x69513a), BLADE1 = mat(CLOTH, .02, 0, 0xd0aa58, 0xc09a4a), BLADE2 = mat(CLOTH, .01, 0, 0xa6843e, 0x94743a), FELTW = mat(CLOTH, 0, .05, 0xc9bfa9, 0xb9af9a, 0xd6ccb8),
      STAND = mat(ROCK, 0, .1, 0x6d6a6c, 0x605d60, 0x7b777a), PRINT = mat(GLOW, 2.6, 0, 0xb45cff), PRINTW = mat(GLOW, 3, 0, 0xf0e0ff), RAG = mat(CLOTH, .02, 0, 0x3f6f9c, 0x35608a), RAGR = mat(CLOTH, .02, 0, 0xa03a2c, 0x8c3024), DUST = mat(CLOTH, .05, 0, 0x8c7a62, 0x7c6c58);

   void bone(String n, String p, double[] at) {
   }

   static final Mat CLOUD = mat(CLOTH, .03, .1, 0x565a72, 0x4c5067, 0x62667e), CLOUDL = mat(CLOTH, .07, .1, 0x8b8fa4, 0x7d8197, 0x9a9eb1), CLOUDD = mat(CLOTH, .02, .1, 0x34364a, 0x2c2e40, 0x3d3f55), LITUP = mat(CLOTH, .16, .1, 0xc79a64, 0xb58a58, 0xd6aa74),
      SPARK = mat(GLOW, 4, 0, 0xe4ecff), VEIN = mat(GLOW, 1.5, 0, 0xb9c8ff, 0xaabcf8), RAIN = mat(CLOTH, .10, .4, 0x98a6bd, 0x8898b0, 0xa8b6cb),
      FELT = mat(CLOTH, 0, .05, 0x3a302c, 0x322925, 0x443935), FELTD = mat(CLOTH, 0, .05, 0x241e1d, 0x1d1817, 0x2c2524), TRIM = mat(CLOTH, .04, .2, 0xc98a34, 0xb87c2c, 0xd99a42), PALE = mat(CLOTH, 0, .1, 0xb9aa8c, 0xa99a7d, 0xc8ba9c), WOOL = mat(CLOTH, .02, .1, 0x4b4746, 0x403c3c, 0x575352), WOOLL = mat(CLOTH, .03, .1, 0x77706a, 0x6a635e, 0x857d76),
      HIDE = mat(CLOTH, 0, .2, 0x6a4a32, 0x5c402b, 0x78553a), VOID = mat(CLOTH, 0, 0, 0x100f16, 0x0c0b11), POLE = mat(PLANK, 0, .2, 0x9a7a4c, 0x8a6c42, 0xaa8a58), ROPE = mat(CLOTH, 0, .1, 0xcdbb92, 0xbdab83), BRASS = mat(METAL, .05, .9, 0xc89a48, 0xb68a3e, 0xdaac58), IRON = mat(METAL, 0, .8, 0x565a62, 0x4a4e56, 0x64686f), COPPER = mat(METAL, .04, .9, 0xb8683c, 0xa65c34, 0xc87848), EYE = mat(GLOW, 5, 0, 0xffd27a), RIB = mat(PLANK, 0, .2, 0x8a7c66, 0x7a6d59, 0x9a8c74);

   String side(int d) {
      return d < 0 ? "R" : "L";
   }

   // ---------------------------------------------------------------- cloud

   /** A heap of cloud: three boxes through each other, none of them straight. */
   void lump(double x, double y, double z, double r, int seed, Mat m) {
      double a = hash(seed, 1, 3) * 1.4 - .7, b = hash(seed, 2, 3) * .9 - .45, c = Math.cos(a), w = Math.sin(a);
      bar(v(x - w * r * .3, y - r * .72, z - c * r * .2), v(x + w * r * .3, y + r * .72, z + c * r * .2), v(c, 0, -w), r * 1.75, r * 1.5, m);
      bar(v(x - c * r, y - b * r * .5, z + w * r), v(x + c * r, y + b * r * .5, z - w * r), v(0, 1, 0), r * 1.2, r * 1.35, m);
      bar(v(x - w * r, y + b * r * .4, z - c * r), v(x + w * r, y - b * r * .4, z + c * r), v(0, 1, 0), r * 1.3, r * 1.2, m);
   }

   /** A crooked line of lightning. */
   void crack(double[] a, double[] b, double bend, double wd, int parts, int seed, Mat m) {
      double[] last = a;
      for (int i = 1; i <= parts; i++) {
         double[] p = mix(a, b, i / (double)parts);
         if (i < parts) {
            p[0] += (hash(i, seed, 11) - .5) * bend * 2;
            p[1] += (hash(i, seed, 12) - .5) * bend * 2;
            p[2] += (hash(i, seed, 13) - .5) * bend * 2;
         }
         limb(last, p, wd * (1 - .35 * i / parts), m);
         last = p;
      }
   }

   /** Horns that go out, then up, then forward, and end in a fork. */
   void horns(double y, double z, double k) {
      for (int d = -1; d <= 1; d += 2) {
         double[] a = v(d * 3 * k, y, z), b = v(d * 11 * k, y + 1.5 * k, z - 1.5 * k), c = v(d * 15 * k, y + 9 * k, z + .5 * k), e = v(d * 12.4 * k, y + 15 * k, z + 6 * k), f = v(d * 14 * k, y + 21 * k, z + 8 * k), g = v(d * 9 * k, y + 18.6 * k, z + 12 * k);
         limb(a, b, 3.4 * k, CLOUDD);
         limb(b, c, 2.5 * k, VEIN);
         limb(c, e, 1.8 * k, SPARK);
         limb(e, f, 1.1 * k, SPARK);
         limb(e, g, 1.1 * k, SPARK);
      }
   }

   /** One of the herd: 52 high at the hump. Bones named after {@code n}: trunk, head, four legs. */
   void beast(String n, int seed) {
      bone("trunk" + n, "root", v(0, 26, 0));
      lump(0, 37, 9, 11, seed, CLOUD);
      lump(1, 43.5, 5, 7.6, seed + 1, CLOUDL);
      lump(0, 31, -5, 9.6, seed + 2, CLOUD);
      lump(0, 28, -17, 8.6, seed + 3, CLOUDD);
      lump(0, 25, 14, 8, seed + 4, CLOUDD);
      lump(-1, 36, -11, 5.4, seed + 5, CLOUDL);
      // lit from below by the last light under the storm
      box(-6, 17.4, -15, 6, 19, 12, LITUP);
      for (int d = -1; d <= 1; d += 2) {
         crack(v(d * 10.2, 42, 8), v(d * 9.4, 22, -16), 3, 1, 5, seed + d, VEIN);
         // rain runs down out of the mane
         for (int i = 0; i < 4; i++) {
            double z = 18 - i * 6, h = hash(i, seed, d + 5);
            limb(v(d * (8.4 + h), 30, z), v(d * (9.6 + h), 13 + 5 * h, z - 7), 1.1, RAIN);
         }
      }
      // what it leaves behind it
      for (int i = 0; i < 4; i++) {
         double h = hash(i, seed, 9);
         bar(v((i - 1.5) * 4, 27 + 4 * h, -22), v((i - 1.5) * 6, 28 + 9 * h, -36 - 9 * h), v(1, 0, 0), 5.4 - 2 * h, 3.6, i % 2 == 0 ? CLOUDD : CLOUD);
      }
      bone("head" + n, "trunk" + n, v(0, 32, 18));
      limb(v(0, 34, 15), v(0, 27, 27), 11, CLOUD);
      bar(v(0, 30, 24), v(0, 17, 34), v(1, 0, 0), 8.4, 8, CLOUDD);
      bar(v(0, 21, 32), v(0, 15, 36.4), v(1, 0, 0), 6, 5.4, CLOUD);
      lump(0, 35, 22, 5.6, seed + 7, CLOUDL);
      for (int d = -1; d <= 1; d += 2) {
         box(d * 4.4 - .8, 24, 28, d * 4.4 + .8, 25.8, 30.4, SPARK);
      }
      limb(v(0, 17, 31), v(0, 8, 29), 2.4, RAIN);
      horns(31, 27, 1);
      for (int k = 0; k < 4; k++) {
         int d = k % 2 * 2 - 1;
         boolean fore = k < 2;
         double z = fore ? 11 : -16, x = d * (fore ? 6 : 5.4);
         bone((fore ? "fore" : "hind") + side(d) + n, "trunk" + n, v(x, 24, z));
         limb(v(x, 26, z), v(x, 12, z + (fore ? -1 : -3.4)), 5.2, CLOUDD);
         limb(v(x, 13, z + (fore ? -1 : -3.4)), v(x, 2, z + 1), 3.2, CLOUDD);
         box(x - 2.2, 0, z - 1, x + 2.2, 2.4, z + 3.6, VEIN);
      }
   }

   /** One of them come down among hunters: heavier, and its legs have knees. 48 high. */
   void thunderhead() {
      bone("trunk", "root", v(0, 24, 0));
      lump(0, 34, 8, 12, 41, CLOUD);
      lump(-2, 42, 5, 7.6, 42, CLOUDL);
      lump(3, 40, 11, 6.4, 43, CLOUDL);
      lump(0, 29, -6, 10.4, 44, CLOUD);
      lump(0, 26, -18, 9, 45, CLOUDD);
      lump(0, 23, 13, 8.6, 46, CLOUDD);
      lump(3, 35, -13, 6, 47, CLOUDL);
      lump(-4, 36, -7, 5.4, 48, CLOUDL);
      box(-7, 14.6, -16, 7, 16.4, 12, LITUP);
      bone("veins", "trunk", v(0, 28, 0));
      for (int d = -1; d <= 1; d += 2) {
         crack(v(d * 11, 41, 10), v(d * 10.6, 20, -14), 3, 1.3, 6, 50 + d, VEIN);
         crack(v(d * 10.6, 31, -2), v(d * 10, 27, -22), 2.4, 1, 4, 54 + d, VEIN);
         crack(v(d * 11.4, 34, 4), v(d * 9.4, 17, 14), 2.4, .9, 4, 58 + d, VEIN);
      }
      bone("mane", "trunk", v(0, 34, 10));
      for (int d = -1; d <= 1; d += 2) {
         for (int i = 0; i < 9; i++) {
            double z = 20 - i * 3, h = hash(i, 3, d + 5);
            limb(v(d * (8 + 2 * h), 32, z), v(d * (10.4 + h), 8 + 8 * h, z - 4), i % 3 == 0 ? 1.8 : 1.1, i % 3 == 0 ? CLOUDD : RAIN);
         }
      }
      bone("head", "trunk", v(0, 30, 17));
      limb(v(0, 32, 14), v(0, 24, 27), 12.4, CLOUD);
      bar(v(0, 28, 23), v(0, 14, 34), v(1, 0, 0), 9.4, 9, CLOUDD);
      bar(v(0, 18, 32), v(0, 12, 36.6), v(1, 0, 0), 7, 6, CLOUD);
      lump(0, 33, 22, 6.4, 61, CLOUDL);
      for (int d = -1; d <= 1; d += 2) {
         box(d * 4.9 - .8, 22, 27.6, d * 4.9 + .8, 24, 30.4, SPARK);
         box(d * 2 - .7, 12.6, 36, d * 2 + .7, 14, 38, VOID);
         bar(v(d * 6, 30, 22), v(d * 12, 27, 18), v(0, .3, 1), 4, 1.4, CLOUDD);
         for (int i = 0; i < 2; i++) {
            limb(v(d * (1 + i * 1.6), 14, 32), v(d * (1.4 + i * 1.8), 3 + i * 2, 29), 1.3, RAIN);
         }
      }
      horns(30, 26, 1.2);
      bone("tail", "trunk", v(0, 30, -25));
      for (int i = 0; i < 5; i++) {
         double h = hash(i, 6, 9);
         bar(v((i - 2) * 1.6, 31, -24), v((i - 2) * 3.4, 22 - 7 * h, -34 - 7 * h), v(1, 0, 0), 3.4, 2.4, i % 2 == 0 ? CLOUDD : CLOUD);
      }
      for (int k = 0; k < 4; k++) {
         int d = k % 2 * 2 - 1;
         boolean fore = k < 2;
         double z = fore ? 11 : -17, x = d * (fore ? 7 : 6), back = fore ? 0 : -3;
         String q = (fore ? "fore" : "hind") + side(d);
         bone(q, "trunk", v(x, 22, z));
         limb(v(x, 25, z), v(x, 11, z + back), 7, CLOUD);
         bone("shin" + q, q, v(x, 12, z + back));
         limb(v(x, 13, z + back), v(x, 2, z + 1), 4.2, CLOUDD);
         box(x - 3, 0, z - 1.6, x + 3, 3, z + 4.4, VEIN);
         box(x - 3.3, 2.6, z - 1.8, x + 3.3, 4.2, z + 3.4, CLOUDD);
      }
   }

   /** A small one, all legs and head. 17 high. */
   void calf() {
      bone("trunk", "root", v(0, 9, 0));
      lump(0, 11.4, 2.4, 4.4, 71, CLOUDL);
      lump(0, 10.8, -4, 3.8, 72, CLOUD);
      lump(0, 14, 0, 2.8, 73, CLOUDL);
      box(-2.6, 7, -4, 2.6, 7.8, 3.4, LITUP);
      bone("tail", "trunk", v(0, 12, -7));
      limb(v(0, 12, -7), v(0, 9, -11), 1.3, CLOUD);
      lump(0, 8, -11.6, 1.5, 74, CLOUDL);
      bone("head", "trunk", v(0, 14, 5));
      limb(v(0, 14, 4), v(0, 15, 8.4), 5.6, CLOUD);
      bar(v(0, 15.4, 7), v(0, 11.6, 13), v(1, 0, 0), 4.6, 4.2, CLOUDL);
      box(-1.9, 10.6, 11.8, 1.9, 12.6, 13.8, CLOUDD);
      lump(0, 18.2, 7.4, 2.2, 75, CLOUDL);
      for (int d = -1; d <= 1; d += 2) {
         box(d * 2.4 - .5, 14, 9.6, d * 2.4 + .5, 15.7, 11.2, VOID);
         box(d * 2.8 - .3, 14.9, 10, d * 2.8 + .3, 15.5, 10.6, SPARK);
         bar(v(d * 2.4, 16.6, 7), v(d * 6.4, 15.4, 5.6), v(0, .3, 1), 2.6, .8, CLOUD);
         limb(v(d * 1.6, 18, 7), v(d * 2.4, 20.4, 7.6), 1, VEIN);
      }
      for (int k = 0; k < 4; k++) {
         int d = k % 2 * 2 - 1;
         double z = k < 2 ? 3.6 : -4.6, x = d * 2.7;
         bone((k < 2 ? "fore" : "hind") + side(d), "trunk", v(x, 8.4, z));
         limb(v(x, 9, z), v(x, 1, z + .3), 2, CLOUDD);
         box(x - 1.3, 0, z - 1, x + 1.3, 1.3, z + 1.7, VEIN);
      }
   }

   // ---------------------------------------------------------------- the first of the herd

   /** A great heap: small ones over the face of a large one, pale above, dark below, and the last light on its belly. */
   void heap(double x, double y, double z, double rx, double ry, int n, int seed) {
      lump(x, y, z - 2, Math.min(rx, ry) * .8, seed, CLOUD);
      n = n * 9 / 4;
      for (int i = 0; i < n; i++) {
         double u = 1 - 2 * (i + .5) / n, q = i * 2.39996 + seed, r = Math.sqrt(1 - u * u), h = hash(i, seed, 21), cz = Math.cos(q) * r;
         if (cz < -.35) {
            continue; // nobody sees it from behind
         }
         Mat m = u > .35 ? CLOUDL : u > -.2 ? CLOUD : u > -.62 ? CLOUDD : LITUP;
         lump(x + Math.sin(q) * r * rx * .9, y + u * ry * .88, z + cz * ry * .66, Math.min(rx, ry) * (.24 + .17 * h), seed * 31 + i, m);
      }
   }

   /** The storm itself, running, with its flank to the hunters: 110 blocks long, 78 high. Whole blocks; its middle is over the origin. */
   void leader(double ox, double oy, double oz) {
      blocksAt(ox, oy, oz, 0);
      bone("trunk", "root", v(0, 38, 0));
      heap(14, 46, 0, 21, 17, 17, 1);
      heap(8, 58, -3, 14, 10, 12, 2);
      heap(-8, 42, 0, 18, 13, 14, 3);
      heap(-28, 40, 0, 15, 12, 13, 4);
      heap(26, 34, 2, 11, 10, 10, 5);
      heap(-20, 50, -3, 12, 7, 9, 6);
      bone("veins", "trunk", v(0, 42, 0));
      crack(v(16, 60, 13), v(-26, 38, 13), 5, 1, 9, 101, VEIN);
      crack(v(4, 50, 14), v(12, 30, 13), 4, .7, 5, 102, VEIN);
      crack(v(-14, 46, 13), v(-34, 33, 11), 4, .6, 5, 103, VEIN);
      bone("tail", "trunk", v(-40, 44, 0));
      for (int i = 0; i < 17; i++) {
         double h = hash(i, 3, 22), t = i / 16.0;
         lump(-40 - 26 * t, 42 + 7 * Math.sin(t * 5) - 4 * t + 5 * (h - .5), i % 3 - 1, 5.4 * (1 - t) + 1.3 + h, 300 + i, i % 3 == 0 ? CLOUDL : i % 3 == 1 ? CLOUD : CLOUDD);
      }
      bone("head", "trunk", v(30, 50, 0));
      heap(36, 49, 0, 10, 9, 11, 7);
      heap(45, 41, 1, 8, 7, 9, 8);
      heap(52, 34, 1, 6, 5, 8, 9);
      bar(v(56, 31, 3), v(50, 28, 3), v(0, 0, 1), 6, 2, CLOUDD);
      bone("eye", "head", v(44, 45, 6));
      box(42.6, 44, 6, 46, 45.8, 9, SPARK);
      bone("horns", "head", v(38, 57, 0));
      for (int d = -1; d <= 1; d += 2) {
         double z = d * 5;
         limb(v(38, 55, z), v(34, 62, z * 1.7), 3.6, CLOUDD);
         limb(v(34, 62, z * 1.7), v(37, 71, z * 2), 2.6, VEIN);
         limb(v(37, 71, z * 2), v(47, 75, z * 1.8), 1.8, SPARK);
         limb(v(47, 75, z * 1.8), v(55, 80, z * 1.6), 1, SPARK);
         limb(v(47, 75, z * 1.8), v(56, 73, z * 1.4), 1, SPARK);
      }
      // its legs are the rain it stands in
      double[][] legs = {{20, 32, 34, 20, 42, 6}, {12, 32, 16, 18, 8, 4}, {-24, 32, -16, 19, -22, 5}, {-32, 32, -42, 20, -54, 7}};
      for (int k = 0; k < 4; k++) {
         double[] l = legs[k];
         double z = k % 2 == 0 ? 3 : -4;
         bone("leg" + k, "trunk", v(l[0], l[1], z));
         for (int i = 0; i < 3; i++) {
            lump(l[0] + (l[2] - l[0]) * i / 3, l[1] + (l[3] - l[1]) * i / 3, z, 5.4 - i * .8, 120 + k * 9 + i, k % 2 == 0 ? CLOUD : CLOUDD);
            lump(l[2] + (l[4] - l[2]) * i / 3, l[3] + (l[5] - l[3]) * i / 3, z, 3.6 - i * .6, 124 + k * 9 + i, CLOUDD);
         }
         limb(v(l[4], l[5] + 2, z), v(l[4] + 3, l[5] - 2, z), 3.6, VEIN);
      }
      bone("rain", "root", v(0, 30, 0));
      for (int i = 0; i < 46; i++) {
         double x = -46 + i * 2.1, h = hash(i, 5, 23);
         bar(v(x, 34 - 5 * h, -5 + 4 * h), v(x - 9 - 6 * h, 2 + 8 * h, -5 + 4 * h), v(1, 0, 0), .5 + .5 * h, .3, RAIN);
      }
   }

   // ---------------------------------------------------------------- those who drive it

   /** A herding dog of wet wool with the wind in it. 17 high. */
   void heeler() {
      bone("mid", "root", v(0, 11, 0));
      limb(v(0, 11.4, 8), v(0, 11, -8), 7, WOOL);
      box(-3.4, 8.4, -7, 3.4, 11, 7, FELTD);
      for (int row = 0; row < 3; row++) {
         for (int i = 0; i < 7; i++) {
            for (int d = -1; d <= 1; d += 2) {
               double z = 8 - i * 2.7 - row * .8, h = hash(i, row, d + 4);
               bar(v(d * (1.2 + row), 15.4 - row * 1.3, z), v(d * (4.4 + row * .7), 9.4 - row * 2 + 2 * h, z - 4 - 2 * h), v(0, .4, 1), 3.2, 1, (i + row) % 3 == 0 ? WOOLL : WOOL);
            }
         }
      }
      bone("neck", "mid", v(0, 12, 7));
      limb(v(0, 12, 6), v(0, 15, 12), 5.6, WOOL);
      for (int i = 0; i < 10; i++) {
         double q = i * .628, c = Math.cos(q), w = Math.sin(q);
         bar(v(c * 2.4, 13.4 + w * 2.4, 8), v(c * 6.4, 13 + w * 6 - 1, 5 - hash(i, 2, 8) * 2), v(-w, c, 0), 3.4, 1, i % 3 == 0 ? WOOLL : WOOL);
      }
      bone("head", "neck", v(0, 15, 12));
      box(-2.7, 13, 10.6, 2.7, 18, 16, WOOL);
      box(-1.6, 13.2, 15.6, 1.6, 15.8, 21, WOOLL);
      box(-1, 14.8, 20.6, 1, 16.2, 21.7, VOID);
      bone("jaw", "head", v(0, 13.6, 15));
      box(-1.4, 12, 14.6, 1.4, 13.2, 20, WOOL);
      for (int i = 0; i < 4; i++) {
         shard(v(-1.1 + i * .73, 12.9, 19.4 - i % 3 * .6), v(-1.1 + i * .73, 14.3, 19.6 - i % 3 * .6), .5, PALE);
      }
      for (int d = -1; d <= 1; d += 2) {
         bone("neck", null, null);
         bone("head", null, null);
         box(d * 2.6 - .4, 15.6, 13.6, d * 2.6 + .4, 16.8, 15.4, EYE);
         bone("ear" + side(d), "head", v(d * 2, 17.4, 12));
         bar(v(d * 2, 17.6, 12.6), v(d * 4.4, 21, 7.6), v(0, .4, 1), 3.2, .9, WOOL);
         bar(v(d * 4.2, 21, 8), v(d * 6, 19.4, 3), v(0, .4, 1), 2.4, .8, WOOLL);
      }
      // a bell without a tongue
      bone("bell", "neck", v(0, 11, 12));
      box(-1.5, 8, 10.8, 1.5, 11, 13.6, BRASS);
      box(-2, 7.4, 10.4, 2, 8.4, 14, BRASS);
      for (int k = 0; k < 4; k++) {
         int d = k % 2 * 2 - 1;
         boolean fore = k < 2;
         double z = fore ? 6 : -7, x = d * 3;
         String q = (fore ? "fore" : "hind") + side(d);
         bone(q, "mid", v(x, 11, z));
         limb(v(x, 12, z), v(x + d * .3, 5.6, z + (fore ? -1.4 : -1.8)), fore ? 2.8 : 3.8, WOOL);
         bone("shin" + q, q, v(x + d * .3, 6, z + (fore ? -1.4 : -1.8)));
         limb(v(x + d * .3, 6.4, z + (fore ? -1.4 : -1.8)), v(x + d * .4, .8, z + .4), 1.8, WOOLL);
         box(x + d * .4 - 1.4, 0, z - .6, x + d * .4 + 1.4, 1.2, z + 2.8, WOOL);
      }
      // and its tail is weather
      bone("tail", "mid", v(0, 13, -8));
      for (int i = 0; i < 6; i++) {
         double h = hash(i, 7, 7);
         bar(v((i - 2.5) * .5, 13, -8), v((i - 2.5) * 2, 15 + 5 * h, -19 - 5 * h), v(1, 0, 0), 2.6, .9, i % 2 == 0 ? CLOUD : CLOUDL);
      }
   }

   /** A drover's hand: a stiff wet cape, a hood, and iron rods on its back. 36 high without them. */
   void rodbearer() {
      bone("hips", "root", v(0, 14, 0));
      for (int d = -1; d <= 1; d += 2) {
         bone("leg" + side(d), "root", v(d * 3, 14, 0));
         limb(v(d * 3, 15, 0), v(d * 3.6, 3, 0), 4, FELTD);
         box(d * 3.6 - 2.4, 0, -2.4, d * 3.6 + 2.4, 5, 3.6, HIDE);
         box(d * 3.6 - 2, 0, 3, d * 3.6 + 2, 2.6, 5.4, HIDE);
         ring(v(d * 3.6, 5, .4), v(0, 1, 0), 2.9, .8, 1.2, 8, ROPE, 0);
      }
      bone("chest", "hips", v(0, 16, 0));
      box(-4.6, 13, -3, 4.6, 26, 3, FELTD);
      for (int i = 0; i < 16; i++) {
         double q = Math.PI * 2 * (i + .5) / 16, c = Math.cos(q), w = Math.sin(q);
         if (w > .84) {
            continue;
         }
         double lo = 7 + 3 * hash(i, 1, 5);
         bar(v(c * 7.4, 27.4, w * 4.6), v(c * 11, lo, w * 8), v(-w, 0, c), 4, 1.1, i % 3 == 0 ? FELTD : FELT);
         bar(v(c * 10.7, lo + 2, w * 7.8), v(c * 11.2, lo, w * 8.3), v(-w, 0, c), 4.1, 1.4, i % 2 == 0 ? TRIM : FELT);
      }
      // the shoulders are as square as a yoke
      box(-10.4, 26, -4.6, 10.4, 28.2, 4.6, FELT);
      box(-9, 28, -3.6, 9, 29.4, 3.6, FELT);
      for (int i = 0; i < 6; i++) {
         box(-10.8 + i * 3.6, 25.2, 4.2, -9 + i * 3.6, 26.8, 5.2, TRIM);
      }
      bone("head", "chest", v(0, 29, 0));
      box(-3, 28.6, -2.6, 3, 34.6, 2.8, VOID);
      for (int i = 0; i < 9; i++) {
         double q = Math.PI * (i / 8.0), c = Math.cos(q), w = Math.sin(q);
         bar(v(c * 4.2, 29 + w * 5.6, 4), v(c * 3.4, 29 + w * 6.4, -4.4), v(-w, c, 0), 2.6, 1.2, i % 3 == 0 ? WOOLL : WOOL);
      }
      shard(v(0, 34, -3), v(0, 39, -8), 3.4, WOOL);
      for (int d = -1; d <= 1; d += 2) {
         box(d * 1.5 - .6, 31.2, 2.5, d * 1.5 + .6, 32.2, 3.2, EYE);
      }
      for (int i = 0; i < 5; i++) {
         limb(v(-2 + i, 29.6, 3), v(-2.4 + i * 1.2, 23 + 2 * hash(i, 5, 5), 4.4), .8, RAIN);
      }
      // the bundle on its back
      bone("rods", "chest", v(0, 24, -5));
      for (int i = 0; i < 4; i++) {
         double x = -5 + i * 3.4;
         limb(v(x * .6, 10, -7), v(x * 1.4, 44 + 3 * hash(i, 8, 5), -10), 1.1, i % 2 == 0 ? IRON : COPPER);
         box(x * 1.4 - 1.3, 43 + 3 * hash(i, 8, 5), -11.4, x * 1.4 + 1.3, 45.4 + 3 * hash(i, 8, 5), -8.8, COPPER);
      }
      ring(v(0, 22, -7.6), v(0, 1, 0), 4.6, 1, 1.4, 10, ROPE, 0);
      for (int d = -1; d <= 1; d += 2) {
         bone("arm" + side(d), "chest", v(d * 8, 26, 1));
         limb(v(d * 8, 26.4, 1), v(d * 9.4, 18, 4), 4, FELT);
         limb(v(d * 9.2, 19, 3.6), v(d * 8.4, 16, 9.6), 2.8, FELTD);
         box(d * 8.4 - 1.6, 14.6, 8.6, d * 8.4 + 1.6, 17.6, 11.8, HIDE);
      }
      // a goad in its right hand: iron, a hook, a spark
      bone("goad", "armR", v(-8.4, 16, 10.2));
      limb(v(-8.4, 3, 6), v(-8.4, 40, 18), 1.5, POLE);
      shard(v(-8.4, 39, 17.6), v(-8.4, 49, 20.8), 2, COPPER);
      limb(v(-8.4, 41, 18.4), v(-8.4, 40, 23), 1, COPPER);
      box(-9.2, 48, 20, -7.6, 49.8, 21.8, SPARK);
      ring(v(-8.4, 37, 17), v(0, .95, .3), 1.7, .7, 2, 8, BRASS, 0);
   }

   // ---------------------------------------------------------------- the Drover

   /** On the back of the first of them. */
   void rider() {
      at(0, 0, 0, 0, 1.55);
      beast("M", 401);
      at(0, 1.6, -.55, 0, 1);
      drover("trunkM");
      at(0, 0, 0, 0, 1);
   }

   /** 80 high to the crown of his hat, and nothing under his cloak but weather. */
   void drover(String on) {
      bone("hips", on, v(0, 32, 0));
      for (int d = -1; d <= 1; d += 2) {
         String q = side(d);
         bone("leg" + q, "hips", v(d * 5, 32, 0));
         limb(v(d * 4.6, 34, 0), v(d * 7, 17, 2), 6, FELTD);
         bone("shin" + q, "leg" + q, v(d * 7, 18, 2));
         limb(v(d * 7, 19, 2), v(d * 8, 4, -1), 5.4, HIDE);
         box(d * 8 - 3, 0, -4, d * 8 + 3, 5, 4, HIDE);
         box(d * 8 - 2.4, 0, 3.4, d * 8 + 2.4, 3.4, 8, HIDE);
         shard(v(d * 8, 2, 7), v(d * 8, 6.4, 11), 2.4, HIDE);
         for (int i = 0; i < 3; i++) {
            ring(v(d * (7.7 - i * .24), 6.6 + i * 3.6, -.6 + i * .7), v(0, 1, 0), 3.7, .8, 1, 8, ROPE, 0);
         }
      }
      bone("chest", "hips", v(0, 36, 0));
      // what he is under it: ribs of old wood, and a storm that wants out
      for (int i = 0; i < 6; i++) {
         double y = 38 + i * 4, r = 8.4 - Math.abs(i - 3) * .7;
         for (int d = -1; d <= 1; d += 2) {
            limb(v(0, y + 2, -5), v(d * r, y + 1, -1), 1.7, RIB);
            limb(v(d * r, y + 1, -1.4), v(d * r * .74, y - 1, 5.4), 1.6, RIB);
            limb(v(d * r * .74, y - 1, 5), v(d * 1.8, y - 2, 7.6), 1.3, RIB);
         }
      }
      limb(v(0, 34, -5), v(0, 64, -4), 3, RIB);
      bone("storm", "chest", v(0, 47, 0));
      lump(0, 42, 0, 5, 81, CLOUDD);
      lump(1, 49, 0, 5.8, 82, CLOUD);
      lump(-1, 56, 0, 4.8, 83, CLOUDL);
      bone("bolt", "storm", v(0, 47, 0));
      crack(v(3, 60, 5), v(-3, 36, 5.6), 3.4, 1.4, 6, 84, SPARK);
      crack(v(-3, 54, 5), v(5, 43, 6), 2.4, .9, 4, 85, SPARK);
      // the cloak hangs from a yoke wider than any man
      bone("yoke", "chest", v(0, 62, 0));
      for (int i = 0; i < 9; i++) {
         double x = -24 + i * 6;
         bar(v(x - 3.4, 63 - Math.abs(x) * .05, -1), v(x + 3.4, 63 - Math.abs(x + 1) * .05, -1), v(0, 0, 1), 15 - Math.abs(i - 4) * .8, 3.4, i % 2 == 0 ? FELT : FELTD);
      }
      box(-17, 64, -7, 17, 66.6, 5, FELT);
      for (int i = 0; i < 13; i++) {
         box(-26 + i * 4, 60.4, 5.6, -23.4 + i * 4, 62.6, 7, i % 2 == 0 ? TRIM : FELTD);
      }
      for (int d = -1; d <= 1; d += 2) {
         box(d * 27 - 1.8, 58, -6, d * 27 + 1.8, 64.4, 4.4, FELT);
         for (int i = 0; i < 4; i++) {
            limb(v(d * 27, 58.4, -5 + i * 3), v(d * 28, 51 + 2 * hash(i, d, 6), -5.4 + i * 3.2), 1, TRIM);
         }
      }
      bone("cloak", "chest", v(0, 62, -5));
      for (int i = 0; i < 15; i++) {
         double t = i / 14.0 * 2 - 1, x0 = t * 25, x1 = t * 28.5, z0 = -7 + 5 * t * t, z1 = -14 + 9 * t * t, lo = 5 + 7 * hash(i, 1, 6);
         double[] a = v(x0, 63, z0), b = v(x1, lo, z1);
         bar(a, mix(a, b, .55), v(1, 0, .2 * t), 4.6, 1.5, i % 3 == 0 ? FELTD : FELT);
         bar(mix(a, b, .5), b, v(1, 0, -.2 * t), 5, 1.3, i % 3 == 1 ? FELTD : FELT);
         bar(mix(a, b, .9), mix(a, b, .96), v(1, 0, 0), 5.1, 1.8, TRIM);
      }
      for (int d = -1; d <= 1; d += 2) {
         bone("flap" + side(d), "chest", v(d * 24, 62, 2));
         for (int i = 0; i < 6; i++) {
            double t = i / 5.0, x0 = d * (25 - 14.5 * t), x1 = d * (28 - 14 * t), z0 = 2 + 5 * t, z1 = 3 + 9 * t, lo = 8 + 6 * hash(i, d, 7);
            double[] a = v(x0, 62.4, z0), b = v(x1, lo, z1);
            bar(a, mix(a, b, .55), v(1, 0, 0), 4.6, 1.3, i % 3 == 0 ? FELTD : FELT);
            bar(mix(a, b, .5), b, v(1, 0, .2 * d), 4.8, 1.2, i % 3 == 1 ? FELTD : FELT);
            bar(mix(a, b, .9), mix(a, b, .96), v(1, 0, 0), 4.9, 1.7, TRIM);
            if (i == 5) {
               bar(v(a[0] - d * 1.6, a[1], a[2] + .7), v(b[0] - d * 1.6, b[1], b[2] + .7), v(1, 0, 0), 1.6, 1.4, TRIM);
            }
         }
      }
      // the bells of those that got away
      bone("bells", "chest", v(0, 60, 7));
      tube(v(-14, 60, 7.4), v(14, 60, 7.4), 8, 1, ROPE);
      for (int i = 0; i < 5; i++) {
         double x = -10 + i * 5, y = 52 + Math.abs(i - 2) * 1.9, r = i == 2 ? 2.6 : 1.9;
         box(x - r * .7, y - 1, 7, x + r * .7, y + r, 7 + r * 1.4, BRASS);
         box(x - r, y - r - 1, 6.6, x + r, y - .6, 7.4 + r * 1.6, BRASS);
      }
      // the head: a hat like a wet hill, two lights, a beard of rain
      bone("head", "chest", v(0, 65, 1));
      limb(v(0, 62, -1), v(0, 68, 1), 6, VOID);
      box(-4.4, 65.4, -3.4, 4.4, 73.4, 4.4, VOID);
      for (int d = -1; d <= 1; d += 2) {
         box(d * 2.1 - .8, 69.4, 4, d * 2.1 + .8, 70.6, 5, EYE);
      }
      box(-4.8, 71.6, -4, 4.8, 73.4, 5.4, WOOL);
      limb(v(0, 72, 0), v(0, 81, -1), 11, WOOL);
      for (int row = 0; row < 4; row++) {
         int n = 13 - row * 2;
         for (int i = 0; i < n; i++) {
            double q = Math.PI * 2 * (i + row * .5) / n, c = Math.cos(q), w = Math.sin(q), h = hash(i, row, 9);
            bar(v(c * (5.4 - row), 75 + row * 3, w * (5.4 - row)), v(c * (10 - row * 1.3 + h), 71.4 + row * 3.2 - 2 * h, w * (10 - row * 1.3 + h)), v(-w, 0, c), 4.2, 1.8, (i + row) % 3 == 0 ? WOOLL : WOOL);
         }
      }
      bone("beard", "head", v(0, 67, 4));
      for (int i = 0; i < 9; i++) {
         double x = -4 + i, h = hash(i, 2, 9);
         limb(v(x, 68, 4.4), v(x * 1.3, 52 + 7 * h + Math.abs(x), 7 + h), i % 2 == 0 ? 1.3 : .9, i % 3 == 0 ? CLOUDL : RAIN);
      }
      for (int d = -1; d <= 1; d += 2) {
         String q = side(d);
         bone("arm" + q, "chest", v(d * 19, 60, 2));
         limb(v(d * 18, 60, 2), v(d * 22, 45, 5), 6.6, FELTD);
         bone("fore" + q, "arm" + q, v(d * 22, 46, 5));
         limb(v(d * 22, 47, 5), v(d * 21, 39, 17), 5, FELTD);
         ring(v(d * 21.2, 40, 15), v(0, -.55, .83), 3.6, 1, 2.6, 9, TRIM, 0);
         box(d * 21 - 2.6, 36, 16, d * 21 + 2.6, 41, 21, HIDE);
      }
      // the catching pole: six blocks of it, and a loop of rope
      bone("pole", "foreR", v(-21, 38.6, 18.6));
      limb(v(-21, 2, 15), v(-21, 60, 20.8), 2.2, POLE);
      limb(v(-21, 59, 20.7), v(-21, 98, 24.6), 1.7, POLE);
      for (int i = 0; i < 4; i++) {
         ring(v(-21, 30 + i * 3, 17.7 + i * .3), v(0, 1, .1), 1.7, .7, 1.6, 7, i % 2 == 0 ? TRIM : HIDE, 0);
      }
      bone("loop", "pole", v(-21, 96, 24.4));
      limb(v(-21, 97, 24.5), v(-22, 91, 27), 1, ROPE);
      ring(v(-25, 83, 28), v(.3, .12, 1), 9, 1.1, 1.1, 16, ROPE, 0);
      bone("caught", "pole", v(-21, 90, 24));
      limb(v(-21, 97, 24.5), v(-21, 66, 21.4), .7, ROPE);
      // the whip, rolled up, and unrolled: five lengths of lightning
      bone("coil", "foreL", v(21, 38, 20));
      limb(v(21, 38, 15), v(21, 39, 26), 2, HIDE);
      ring(v(21, 34, 21), v(1, 0, .2), 5, 1, 1, 12, VEIN, 0);
      ring(v(22, 34, 21), v(1, 0, -.1), 4, .8, .8, 10, SPARK, 0);
      bone("whip", "foreL", v(21, 38.6, 18.6));
      limb(v(21, 38, 15), v(21, 39, 27), 2, HIDE);
      String last = "whip";
      double[] at = v(21, 39, 26);
      for (int i = 0; i < LASH; i++) {
         bone("lash" + i, last, at);
         double[] to = v(21, 39, 26 + (i + 1) * 22);
         crack(at, to, 1.7, 1.9 - i * .22, 5, 90 + i, i % 2 == 0 ? VEIN : SPARK);
         last = "lash" + i;
         at = to;
      }
   }

   /** Lengths of his whip. */
   static final int LASH = 5;
   static double high(int x, int z) {
      double d = Math.max(0, Math.hypot(x, z + 10) - 46), road = Math.min(1, Math.min(Math.abs(z + 14) / 7.0, Math.abs(x - 17) / 7.0));
      return .01 + Math.min(9, d * .16) * n2(x, z, 23, 4) * 1.5 * road;
   }

   static boolean road(double x, double z) {
      return Math.abs(z + 14) < 5.2 || Math.abs(x - 17) < 3.6;
   }

   void yurt(double x, double z, double r) {
      double y = high((int) x, (int) z);
      blocksAt(x, y, z, 20);
      for (int i = 0; i < 20; i++) { double a = Math.PI * i / 10, c = Math.cos(a), w = Math.sin(a); boolean door = i == 5; bar(v(c * r, 0, w * r), v(c * r, 3, w * r), v(-w, 0, c), r * .33, .3, door ? HIDE : FELTW); if (!door) bar(v(c * (r + .1), 2.1, w * (r + .1)), v(c * (r + .1), 2.6, w * (r + .1)), v(-w, 0, c), r * .33, .3, TRIM); bar(v(c * (r + .4), 2.8, w * (r + .4)), v(c * .8, 5.4, w * .8), v(-w, 0, c), r * .34, .3, i % 4 == 0 ? PALE : FELTW); }
      ring(v(0, 5.5, 0), v(0, 1, 0), 1, .4, .5, 12, HIDE, 0);
      box(-.7, .2, r - .1, .7, 2.2, r + .3, CANDLE);
   }

   void scene() {
      land(-120, 120, -150, 30, GateConceptC4::high, (x, z, y) -> y > 0 ? ROAD : road(x + .5, z + .5) ? ROAD : n2(x, z, 6, 8) > .62 ? GOLDD : GOLDG);
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 26000; i++) {
         double t = hash(i, 2, 1), x = (hash(i, 1, 1) - .5) * (40 + 130 * t), z = 22 - 84 * t * t - 6 * hash(i, 9, 1);
         if (road(x, z) || Math.hypot(x + 1, z - 4) < 2) continue;
         double y = Math.floor(high((int) Math.floor(x), (int) Math.floor(z))), h = .28 + .6 * hash(i, 3, 1);
         bar(v(x, y - .1, z), v(x + .55 * h, y + h, z + .2 * (hash(i, 4, 1) - .5)), v(1, 0, .3), .055, .03, i % 3 == 0 ? BLADE2 : BLADE1);
      }
      // the road they will come along: prints that burn before the feet are there
      for (int i = 0; i < 42; i++) for (int k = 0; k < 4; k++) { double x = -44 + i * 2.1 + hash(i, k, 3), z = -10.4 - k * 2.4 + hash(k, i, 3); for (int q = -1; q <= 1; q += 2) box(x - .35, .02, z + q * .24 - .14, x + .35, .09, z + q * .24 + .14, k % 3 == 0 ? PRINTW : PRINT); }
      // the herd
      for (int i = 0; i < 17; i++) { double x = -3 - i * 4.4 + 3 * hash(i, 1, 4), z = -11.6 - i % 3 * 2.4; at(x, .1 + .5 * hash(i, 2, 4), z, 90, 1.12 + .2 * hash(i, 3, 4)); beast("" + i, 200 + i * 9); instance(0xb8c4ff, 14, x + 2, 1.4, z + 2.4); }
      for (int i = 0; i < 90; i++) { double x = -4 - 80 * hash(i, 1, 5), z = -14 - 5 * hash(i, 2, 5); blocksAt(0, 0, 0, 0); lump(x, .5 + 1.6 * hash(i, 3, 5), z - 2, .5 + .8 * hash(i, 4, 5), i, DUST); }
      // the camp on the left, stones on the right
      yurt(-25, -34, 4.2); yurt(-36, -42, 4.8); yurt(-15, -44, 3.6);
      for (int i = 0; i < 11; i++) { double x = 25 + (i * 7) % 24, z = -26 - (i * 13) % 34, y = high((int) x, (int) z), h = 3 + 4 * hash(i, 1, 6); blocksAt(x, y, z, 50 * hash(i, 2, 6)); bar(v(0, -.5, 0), v(.5 * (hash(i, 3, 6) - .5), h, .2), v(1, 0, 0), 1.7 + hash(i, 4, 6), 1.1, STAND); if (i % 3 == 0) crack(v(0, h * .95, .7), v(.2, .4, .8), .4, .1, 6, i, VEIN); }
      for (int s = -1; s <= 1; s += 2) { double x = 11.5, z = 6 + s * 4; blocksAt(x, 0, z, 0); limb(v(0, 0, 0), v(0, 4.4, 0), .28, POLE); for (int k = 0; k < 9; k++) bar(v(0, 4.2 - k * .34, 0), v(1.4 + .5 * hash(k, s + 3, 7), 4.1 - k * .36 + .3 * hash(k, 3, 7), .5 * (hash(k, 4, 7) - .5)), v(0, 1, 0), .3, .05, k % 3 == 0 ? RAGR : k % 3 == 1 ? RAG : PALE); lump(0, .3, 0, .9, 5, STAND); }
      at(-1.2, 0, 1.5, 22, 1.42); drover("root");
      at(6.6, 0, 1.4, -30, 1.3); heeler();
      hunterAt(4.6, 0, 9.6, -20);
      int from = boxes.size(); leader(0, 0, 0); for (int i = from; i < boxes.size(); i++) { Box b = boxes.get(i); b.cx += 14; b.cy += 4; b.cz -= 140; b.lo[0] += 14; b.hi[0] += 14; b.lo[1] += 4; b.hi[1] += 4; b.lo[2] -= 140; b.hi[2] -= 140; }
      double m = 190; sun(-.62 * m, .30 * m, -.42 * m, 0xffb060, 1.5); sun(.5 * m, .55 * m, .7 * m, 0x9aa2cc, .55);
      light(40, 20, -140, 0xc0ccff, 2600, 6);
   }

   static double[] heavenOf(double[] d) {
      double y = Math.max(0, d[1]), c = cloud(d, 1.3, 17);
      double[] glow = rgb(0xf0b058), mid = rgb(0x8a6a68), high = rgb(0x34344c), o = y < .10 ? mix(glow, mid, y / .10) : mix(mid, high, Math.min(1, (y - .10) / .28));
      double k = y < .1 ? 1.15 : .55 + .8 * c;
      return v(o[0] * k, o[1] * k, o[2] * k);
   }

   public static void main(String[] a) throws Exception {
      double k = Double.parseDouble(a[1]);
      GateConceptC4 c = new GateConceptC4();
      c.scene();
      c.heaven = GateConceptC4::heavenOf;
      c.eye = v(3.4, 5.4, 19.5); c.look = v(1.9, 6.9, 0); c.fov = 62;
      c.ambient = rgb(0x8a86a0); for (int i = 0; i < 3; i++) c.ambient[i] *= .5;
      c.fog = v(.34, .24, .19); c.fogDepth = 330; c.exposure = 1.2; c.gloss = .12;
      c.render(new File(a[0]), (int) (1600 * k), (int) (1000 * k), Integer.parseInt(a[2]));
   }
}
