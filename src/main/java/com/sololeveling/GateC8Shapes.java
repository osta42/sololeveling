package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/**
 * What is carved for the Night Train: the night itself, in stretches of sixty blocks that the art pushes past the train
 * ({@code client.GateC8Art}), wheels and rods, people asleep, and the station. Counted from the middle block's middle.
 */
final class GateC8Shapes {
   /** How long a stretch of land is, how many there are, and where the first begins. */
   static final int LONG = 60, SLOTS = 7;
   /** Top of the rails. */
   private static final double RAIL = -5;
   static final int PUFFS = 26, SPARKS = 12, FLAKES = 14, WALKERS = 12;

   private static final Mat SNOW = mat(Sculpt.ROCK, 0, .15, 0xb9c6dc, 0xaebbd2, 0xc6d2e6), SNOWD = mat(Sculpt.ROCK, 0, .1, 0x8d9cb8, 0x8290ad, 0x9aa8c4), PINE = mat(Sculpt.CLOTH, 0, .03, 0x1f3640, 0x1a2e38, 0x263f4a), ROCK = mat(Sculpt.ROCK, 0, .08, 0x4a5064, 0x414759, 0x555c72), ROCKD = mat(Sculpt.ROCK, 0, .05, 0x343949, 0x2d3241, 0x3d4354),
      BARK = mat(Sculpt.PLANK, 0, .04, 0x3b3029, 0x332a24, 0x453931), STONE = mat(Sculpt.BRICK, 0, .08, 0x5f6678, 0x565d6e, 0x6a7184), LAKE = mat(Sculpt.TILE, .05, .9, 0x1c2c4a, 0x182642, 0x213354), ICE = mat(Sculpt.CRYSTAL, .15, .9, 0x9fc0dd, 0x8fb2d2, 0xb4d0e8),
      BALLAST = mat(Sculpt.ROCK, 0, .04, 0x3a3e4a, 0x323641, 0x444856), TIE = mat(Sculpt.PLANK, 0, .03, 0x2f2824, 0x28221e, 0x37302b), STEEL = mat(Sculpt.METAL, .06, 1, 0x9aa4b4, 0x8c96a6, 0xacb5c4), IRON = mat(Sculpt.METAL, 0, .4, 0x2c2f38, 0x25282f, 0x353943), WIRE = mat(Sculpt.CLOTH, 0, .2, 0x14161c, 0x101218),
      BRICKD = mat(Sculpt.BRICK, 0, .05, 0x2a2a33, 0x23232b, 0x32323d), LAMP = mat(Sculpt.GLOW, 6, 0, 0xffbe5c), RED = mat(Sculpt.GLOW, 6, 0, 0xff3428), GREEN = mat(Sculpt.GLOW, 5, 0, 0x54e08a), WHITE = mat(Sculpt.GLOW, 3, 0, 0xfff0d0),
      COPPER = mat(Sculpt.METAL, .05, .7, 0xb5643f, 0xa45838, 0xc67350), BRASS = mat(Sculpt.METAL, .1, .9, 0xc99a45, 0xb68a3b, 0xdcae58), TEAL = mat(Sculpt.PLANK, 0, .12, 0x2b6b6a, 0x255e5e, 0x327878), DARK = mat(Sculpt.PLANK, 0, .1, 0x432b17, 0x3a2513, 0x4d331c), TILE = mat(Sculpt.TILE, 0, .3, 0x373740, 0x303038, 0x40404a), GLASS = mat(Sculpt.GLOW, 2.4, 0, 0xffb84e),
      STEAM = mat(Sculpt.CLOTH, .32, 0, 0xaab4c9, 0xa4aec4, 0xb1bbd0), STEAMW = mat(Sculpt.CLOTH, .62, 0, 0xe2b98f, 0xdbb087, 0xe9c39b), SPARK = mat(Sculpt.GLOW, 10, 0, 0xff9a3c), FLAKE = mat(Sculpt.CLOTH, .25, .1, 0xdfe8f6, 0xd0dcee),
      FIELD = mat(Sculpt.CLOTH, 0, .03, 0x9aa285, 0x8d9579, 0xa8b093), HEDGE = mat(Sculpt.CLOTH, 0, .03, 0x4a5a44, 0x40503b, 0x55664e), PLASTER = mat(Sculpt.CLOTH, 0, .05, 0xd8cdb8, 0xcbc0ab, 0xe4dac6), THATCH = mat(Sculpt.PLANK, 0, .04, 0x7a4a38, 0x6c4131, 0x885440),
      FLAG = mat(Sculpt.TILE, 0, .2, 0xa8a6a0, 0x9b9993, 0xb6b4ae), EDGE = mat(Sculpt.TILE, .05, .3, 0xe6e2d8, 0xdad6cc), RIB = mat(Sculpt.METAL, 0, .5, 0x3f5a5c, 0x365052, 0x4a6668), PANEL = mat(Sculpt.GLOW, .7, .4, 0xf3d9b4, 0xe8cca6), BOARD = mat(Sculpt.TILE, .16, .7, 0xe9e6dc, 0xe2dfd4), INK = mat(Sculpt.CLOTH, 0, .5, 0x111118, 0x0c0c12), SUN = mat(Sculpt.GLOW, 3, 0, 0xffb648),
      NET = mat(Sculpt.CLOTH, 0, .03, 0x8d7a55, 0x7e6c4a, 0x9c8962), SKIN = mat(Sculpt.CLOTH, 0, .05, 0xc9a98a, 0xbb9b7d, 0xd6b798), CASE = mat(Sculpt.CLOTH, 0, .15, 0x7a2f2c, 0x6b2826, 0x893834), CASE2 = mat(Sculpt.CLOTH, 0, .15, 0x5b4630, 0x4e3c29, 0x695239), CORD = mat(Sculpt.CLOTH, .12, .1, 0xd8362c, 0xc52f26, 0xe84338), FUR = mat(Sculpt.CLOTH, 0, .05, 0xb98a58, 0xaa7d4d, 0xc89a68), FURD = mat(Sculpt.CLOTH, 0, .05, 0x5e4229, 0x523923), WICKER = mat(Sculpt.PLANK, 0, .05, 0xa6854f, 0x947645, 0xb7955c), BLANKET = mat(Sculpt.CLOTH, 0, .03, 0x7a3b3b, 0x6c3333, 0x884545);
   private static final Mat[] COATS = {mat(Sculpt.CLOTH, 0, .04, 0x4a5568, 0x414b5d, 0x546076), mat(Sculpt.CLOTH, 0, .04, 0x6b4a3a, 0x5e4032, 0x785444), mat(Sculpt.CLOTH, 0, .04, 0x44584a, 0x3b4d40, 0x4e6454), mat(Sculpt.CLOTH, 0, .04, 0x5d4560, 0x513c54, 0x694f6d), mat(Sculpt.CLOTH, 0, .04, 0x8a7a5c, 0x7b6c51, 0x998868)};

   private GateC8Shapes() {
   }

   static void carve(String name, SculptProps s) {
      if (GateC8Bodies.carve(name, s)) {
         return;
      }
      s.blocksAt(0, 0, 0, 0);
      switch (name) {
         case "hall" -> hall(s);
         case "track" -> track(s);
         case "woods" -> woods(s);
         case "bridge" -> bridge(s);
         case "pass" -> pass(s);
         case "heights" -> heights(s);
         case "fields" -> fields(s);
         case "tunnel" -> tunnel(s);
         case "station" -> station(s);
         case "gauge" -> gauge(s);
         case "smoke" -> smoke(s);
         case "flakes" -> flakes(s);
         case "lost" -> lost(s);
         case "third" -> sleepers(s, true);
         case "diners" -> sleepers(s, false);
         case "walkers" -> walkers(s);
         case "cord" -> cord(s);
         case "taillamp" -> tailLamp(s);
         case "case" -> thrown(s);
         case "caps" -> caps(s);
         case "dog" -> dog(s);
         case "wreck" -> wreck(s);
         case "lordsits" -> GateC8Bodies.conductor(s);
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- the land: a stretch goes from z 0 to 60

   private static void slot(SculptProps s, int i) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("s" + i, "root", v(0, 0, 0));
   }

   private static void track(SculptProps s) {
      for (int i = 0; i < SLOTS; i++) {
         slot(s, i);
         s.box(-6.4, -7, 0, 6.4, -5.9, LONG, BALLAST);
         s.box(-4.8, -5.95, 0, 4.8, -5.55, LONG, BALLAST);
         for (int k = 0; k < 24; k++) {
            double z = k * 2.5 + .6;
            s.box(-4.6, -5.6, z, 4.6, -5.22, z + .9, TIE);
         }
         for (int d = -1; d <= 1; d += 2) {
            s.box(d * 3.2 - .14, -5.25, 0, d * 3.2 + .14, RAIL, LONG, STEEL);
         }
      }
   }

   /** Ground that climbs away from the line, in steps, on both sides. {@code from} is how far off it begins. */
   private static double ground(int seed, int side, double x, double z, double slope) {
      double away = Math.max(0, Math.abs(x) - 9);
      return -6.2 + away * slope + 1.7 * (hash(seed, side + 3, (int)Math.floor(z / 10)) - .4) * Math.min(1, away / 12);
   }

   private static void slopes(SculptProps s, int seed, double slope, double far, Mat top, Mat under) {
      for (int d = -1; d <= 1; d += 2) {
         for (int k = 0; k < 6; k++) {
            double x = 6.2;
            for (int r = 0; x < far; r++) {
               double wide = 5 + r * 3.4, y = ground(seed, d, x + wide / 2, k * 10 + 5, slope) + .8 * (hash(seed + r, d + 2, k) - .5);
               s.box(Math.min(d * x, d * (x + wide)), y - 6 - r, k * 10, Math.max(d * x, d * (x + wide)), y, k * 10 + 10, hash(seed + r, d + 5, k) > .75 ? under : top);
               x += wide;
            }
         }
      }
   }

   private static void pine(SculptProps s, double x, double y, double z, double h) {
      s.limb(v(x, y - 2, z), v(x, y + h * .3, z), h * .06, BARK);
      for (int i = 0; i < 4; i++) {
         double r = h * (.25 - i * .058), q = y + h * (.15 + i * .2);
         s.box(x - r, q, z - r, x + r, q + h * .13, z + r, PINE);
         s.box(x - r * .84, q + h * .12, z - r * .84, x + r * .84, q + h * .17, z + r * .84, SNOW);
      }
      s.box(x - h * .03, y + h * .9, z - h * .03, x + h * .03, y + h * 1.04, z + h * .03, PINE);
   }

   private static void poles(SculptProps s, double x, double y) {
      for (int k = 0; k < 2; k++) {
         double z = 15 + k * 30;
         s.box(x - .2, y - 2, z - .2, x + .2, y + 13, z + .2, BARK);
         s.box(x - 1.5, y + 11.4, z - .12, x + 1.5, y + 11.7, z + .12, BARK);
         for (int w = -1; w <= 1; w += 2) {
            for (int p = 0; p < 4; p++) {
               double a = p / 4.0, b = (p + 1) / 4.0;
               s.limb(v(x + w * 1.3, y + 11.8 - 5.2 * a * (1 - a), z + 30 * a - 15 + 15), v(x + w * 1.3, y + 11.8 - 5.2 * b * (1 - b), z + 30 * b - 15 + 15), .08, WIRE);
            }
         }
      }
   }

   private static void woods(SculptProps s) {
      for (int i = 0; i < SLOTS; i++) {
         slot(s, i);
         slopes(s, i * 7 + 1, .24, 70, SNOW, SNOWD);
         poles(s, 11.5, -6);
         for (int k = 0; k < 26; k++) {
            int d = k % 2 == 0 ? 1 : -1;
            double z = 60 * (k / 2 + hash(i, k, 2)) / 13, far = 13.5 + 42 * Math.pow(hash(i, k, 3), 1.5), x = d * far;
            pine(s, x, ground(i * 7 + 1, d, x, z, .24) - .6, z, 11 + 10 * hash(i, k, 4));
         }
      }
   }

   private static void parapet(SculptProps s, double from, double to) {
      for (int d = -1; d <= 1; d += 2) {
         s.box(Math.min(d * 7.4, d * 8.6), -8, from, Math.max(d * 7.4, d * 8.6), -4.4, to, STONE);
         s.box(Math.min(d * 7.2, d * 8.8), -4.5, from, Math.max(d * 7.2, d * 8.8), -4.1, to, SNOW);
      }
      s.box(-7.6, -9, from, 7.6, -6.9, to, STONE);
   }

   private static void bridge(SculptProps s) {
      for (int i = 0; i < SLOTS; i++) {
         slot(s, i);
         parapet(s, 0, LONG);
         for (int p = 0; p < 2; p++) {
            double z = p * 30;
            s.box(-7, -52, z - 2.4, 7, -9, z + 2.4, STONE);
            s.box(-8.6, -12, z - 3, 8.6, -10.6, z + 3, STONE);
            for (int d = -1; d <= 1; d += 2) {
               s.box(d * 8.2 - .9, -52, z - 1.4, d * 8.2 + .9, -5.6, z + 1.4, STONE);
            }
            for (int a = 0; a < 6; a++) {
               double q = Math.PI * a / 6, r = Math.PI * (a + 1) / 6;
               s.bar(v(0, -21 + 11.4 * Math.sin(q), z + 15 + 13.4 * Math.cos(q)), v(0, -21 + 11.4 * Math.sin(r), z + 15 + 13.4 * Math.cos(r)), v(1, 0, 0), 14.6, 2.6, STONE);
            }
         }
         // the lake, and what the moon does on it
         s.box(-150, -52, 0, 150, -47, LONG, LAKE);
         for (int k = 0; k < 7; k++) {
            double x = -14 - 90 * hash(i, k, 21), z = 60 * hash(i, k, 22);
            s.box(x - 6 * hash(i, k, 23) - 2, -47.05, z, x + 5, -46.9, z + .8, ICE);
         }
         for (int d = -1; d <= 1; d += 2) {
            for (int k = 0; k < 4; k++) {
               double h = 14 + 24 * hash(i, k, d + 25);
               s.box(d * 104 - 16, -50, k * 15, d * 104 + 16, -44 + h * .4, k * 15 + 15, SNOWD);
               s.box(d * 128 - 18, -50, k * 15, d * 128 + 18, -40 + h, k * 15 + 15, hash(i, k, 29) > .5 ? ROCK : SNOW);
            }
            for (int k = 0; k < 5; k++) {
               pine(s, d * (92 + 9 * hash(i, k, 31)), -46, 6 + k * 12, 12 + 5 * hash(i, k, 32));
            }
         }
      }
   }

   private static void pass(SculptProps s) {
      for (int i = 0; i < SLOTS; i++) {
         slot(s, i);
         for (int d = -1; d <= 1; d += 2) {
            for (int k = 0; k < 8; k++) {
               double z = k * 7.5, x = 11 + 3.6 * hash(i, k, d + 41), h = 5 + 13 * hash(i, k, d + 43);
               s.box(Math.min(d * 6, d * 15), -9, z, Math.max(d * 6, d * 15), -5.9 + .8 * hash(i, k, d + 42), z + 7.5, SNOWD);
               for (int r = 0; r < 4; r++) {
                  double in = x + r * (4 + 3 * hash(i + r, k, d + 44)), top = h + r * (6 + 5 * hash(i, k + r, d + 45));
                  s.at(d * (in + 7), 0, z + 3.75, 10 * (hash(i + r, k, d + 46) - .5), 16);
                  s.box(-7, -10, -4.6, 7, top, 4.6, hash(i, k + r, d + 47) > .4 ? ROCK : ROCKD);
                  s.box(-7.2, top - .2, -4.8, 7.2, top + .7, 4.8, SNOW);
                  s.blocksAt(0, 0, 0, 0);
               }
               if (hash(i, k, d + 48) > .5) {
                  double y = h * .6;
                  for (int c = 0; c < 3; c++) {
                     s.shard(v(d * (x - .2), y + 1, z + 2 + c), v(d * (x - .3), y - 1.4 - 2.4 * hash(i, k + c, d + 49), z + 2 + c), .5, ICE);
                  }
               }
            }
         }
      }
   }

   /** Over the clouds: a dam of snow, a fence against drifts, and the tops of mountains a long way off. */
   private static void heights(SculptProps s) {
      for (int i = 0; i < SLOTS; i++) {
         slot(s, i);
         for (int d = -1; d <= 1; d += 2) {
            for (int k = 0; k < 4; k++) {
               double z = k * 15, w = 5 + 5 * hash(i, k, d + 61);
               s.box(Math.min(d * 6, d * (8 + w)), -16, z, Math.max(d * 6, d * (8 + w)), -6.1 + .5 * hash(i, k, d + 62), z + 15, SNOW);
               s.box(Math.min(d * 8, d * (15 + w * 2)), -26, z, Math.max(d * 8, d * (15 + w * 2)), -11 - 2 * hash(i, k, d + 63), z + 15, SNOWD);
            }
            for (int k = 0; k < 6; k++) {
               double z = 3 + k * 10;
               s.box(d * 11 - .15, -9, z - .15, d * 11 + .15, -3.4, z + .15, BARK);
               if (hash(i, k, d + 64) > .25) {
                  s.box(d * 11 - .1, -4.4, z, d * 11 + .1, -4.1, z + 10, BARK);
                  s.box(d * 11 - .1, -5.4, z, d * 11 + .1, -5.1, z + 10, BARK);
               }
            }
            // peaks: three steps and a cap
            double x = d * (70 + 50 * hash(i, 1, d + 65)), z = 12 + 36 * hash(i, 2, d + 66), h = 26 + 34 * hash(i, 3, d + 67);
            for (int r = 0; r < 4; r++) {
               double w = 24 - r * 5.6, y = -40 + h * r / 3.4;
               s.at(x, y, z, 24 * r + 40 * hash(i, r, d + 68), 16);
               s.box(-w, 0, -w * .8, w, h / 3, w * .8, r > 1 ? SNOW : r == 1 ? SNOWD : ROCK);
            }
            s.blocksAt(0, 0, 0, 0);
            // the sea of cloud
            for (int k = 0; k < 3; k++) {
               double q = d * (30 + 34 * k + 14 * hash(i, k, d + 69));
               s.box(q - 24, -36 - 3 * k, k * 13, q + 24, -29 - 3 * hash(i, k, d + 70), k * 13 + 34, SNOWD);
            }
         }
      }
   }

   private static void fields(SculptProps s) {
      for (int i = 0; i < SLOTS; i++) {
         slot(s, i);
         slopes(s, i * 5 + 90, .035, 120, i % 2 == 0 ? FIELD : SNOW, i % 2 == 0 ? SNOW : FIELD);
         poles(s, 13, -6);
         for (int d = -1; d <= 1; d += 2) {
            for (int k = 0; k < 4; k++) {
               double x = d * (24 + 17 * k), z = 60 * hash(i, k, d + 81);
               s.box(x - .8, -7, 0, x + .8, -3.8 + .06 * Math.abs(x), 30 + 30 * hash(i, k, d + 82), HEDGE);
               s.limb(v(x, -6, z), v(x, 2, z), .8, BARK);
               s.box(x - 2.6, 1, z - 2.6, x + 2.6, 5.4, z + 2.6, HEDGE);
               s.box(x - 1.7, 5, z - 1.7, x + 1.7, 7.4, z + 1.7, HEDGE);
            }
            if (hash(i, 3, d + 83) > .3) {
               double x = d * (33 + 24 * hash(i, 4, d + 84)), z = 14 + 30 * hash(i, 5, d + 85);
               s.at(x, -5.6, z, 40 * (hash(i, 6, d + 86) - .5), 16);
               s.box(-5, 0, -3.4, 5, 5, 3.4, PLASTER);
               for (int r = 0; r < 4; r++) {
                  s.box(-5.7, 5 + r, -4 + r, 5.7, 6.05 + r, 4 - r, THATCH);
               }
               s.box(2.6, 7, -.7, 4, 11, .7, BRICKD);
               for (int w = -1; w <= 1; w += 2) {
                  s.box(-d * 5 - .1, 1.6, w * 1.8 - .6, -d * 5 + .1, 3.2, w * 1.8 + .6, GLASS);
                  s.box(w * 2.6 - .6, 1.6, 3.35, w * 2.6 + .6, 3.2, 3.5, GLASS);
               }
               s.blocksAt(0, 0, 0, 0);
            }
         }
      }
   }

   /** Ninety blocks of dark. Its south mouth is at z 0, it goes north from there. */
   private static void tunnel(SculptProps s) {
      s.bone("bore", "root", v(0, 0, 0));
      for (int k = 0; k < 9; k++) {
         double z = -k * 10 - 10;
         for (int d = -1; d <= 1; d += 2) {
            s.box(Math.min(d * 9.4, d * 26), -9, z, Math.max(d * 9.4, d * 26), 17, z + 10, BRICKD);
            s.box(d * 9.3 - .5, -6, z + 4.4, d * 9.3 + .5, 17, z + 5.6, ROCKD);
            s.bar(v(d * 10, 16, z + 5), v(d * 5, 21.4, z + 5), v(0, 0, 1), 10, 1.4, BRICKD);
            s.box(d * 9.1 - .3, 4.4, z + 4.4, d * 9.1 + .3, 5.6, z + 5.6, LAMP);
         }
         s.box(-14, 21, z, 14, 27, z + 10, BRICKD);
      }
      // the mouth: dressed stone and snow over it; and the far one
      for (int e = 0; e < 2; e++) {
         double z = e == 0 ? -.6 : -90.6;
         for (int d = -1; d <= 1; d += 2) {
            for (int k = 0; k < 9; k++) {
               s.box(Math.min(d * 8.9, d * (11.6 + k % 2)), -7 + k * 2.7, z, Math.max(d * 8.9, d * (11.6 + k % 2)), -4.5 + k * 2.7, z + 1.4, STONE);
            }
         }
         for (int k = -4; k <= 4; k++) {
            s.box(k * 2.6 - 1.2, 21 - Math.abs(k) * .3, z, k * 2.6 + 1.2, 24.6, z + 1.5, STONE);
         }
         s.box(-30, 24.4, z - 3, 30, 27.6, z + 1.8, SNOW);
         s.box(-60, 26, z - 4, 60, 31, z + .6, ROCK);
         for (int d = -1; d <= 1; d += 2) {
            s.box(Math.min(d * 13, d * 64), -12, z - 1, Math.max(d * 13, d * 64), 27, z + .4, ROCK);
         }
      }
   }

   // ---------------------------------------------------------------- what stands over the line

   /** A loading gauge: a frame over the track, and a beam that hangs from it as high as the art says. */
   private static void gauge(SculptProps s) {
      s.bone("frame", "root", v(0, 0, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 10 - .4, -8, -.4, d * 10 + .4, 17, .4, BARK);
         s.bar(v(d * 10, 11.5, 0), v(d * 6.6, 16.4, 0), v(0, 0, 1), .5, .5, BARK);
         s.box(d * 10 - .7, 17, -.7, d * 10 + .7, 17.5, .7, SNOW);
      }
      s.box(-11.4, 16, -.5, 11.4, 17, .5, BARK);
      s.box(-11.5, 17, -.6, 11.5, 17.4, .6, SNOW);
      s.bone("beam", "root", v(0, 0, 0));
      s.box(-6.4, 0, -.35, 6.4, .55, .35, IRON);
      for (int k = 0; k < 9; k++) {
         s.box(-6.2 + k * 1.44, .02, .33, -5.5 + k * 1.44, .53, .42, k % 2 == 0 ? CORD : BOARD);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 5.4 - .35, .5, -.35, d * 5.4 + .35, 1.3, .35, IRON);
         s.box(d * 5.4 - .27, .6, -.45, d * 5.4 + .27, 1.2, .45, RED);
         s.limb(v(d * 2, .55, 0), v(d * 2, 1.2, 0), .3, BRASS);
         s.disc(v(d * 2, 1.4, 0), v(0, 1, 0), .5, .5, 5, BRASS);
      }
      s.bone("chains", "root", v(0, 0, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 5.4 - .09, 0, -.09, d * 5.4 + .09, 1, .09, IRON);
      }
   }

   private static void lump(SculptProps s, double r, int seed, Mat m) {
      for (int i = 0; i < 15; i++) {
         double a = Math.PI * 2 * hash(seed, i, 1), b = (i + .5) / 7.5 - 1, q = r * (.34 + .24 * hash(seed, i, 3)), d = r * .74 * Math.sqrt(1 - b * b);
         s.at(Math.cos(a) * d, b * r * .6, Math.sin(a) * d, 360 * hash(seed, i, 4), 16);
         s.box(-q * .8, -q * .6, -q * .8, q * .8, q * .6, q * .8, m);
      }
      s.blocksAt(0, 0, 0, 0);
   }

   /** Puffs of one block's size round nothing: the art blows them up and back. */
   private static void smoke(SculptProps s) {
      for (int i = 0; i < PUFFS; i++) {
         s.blocksAt(0, 0, 0, 0);
         s.bone("p" + i, "root", v(0, 0, 0));
         lump(s, 1, i, STEAM);
         s.bone("w" + i, "root", v(0, 0, 0));
         lump(s, 1, i, STEAMW);
      }
      for (int i = 0; i < SPARKS; i++) {
         s.blocksAt(0, 0, 0, 0);
         s.bone("k" + i, "root", v(0, 0, 0));
         s.box(-.08, -.08, -.35, .08, .08, .35, SPARK);
      }
   }

   /** Snow that the train runs into, in sheets: beside it and over it, never inside. */
   private static void flakes(SculptProps s) {
      for (int i = 0; i < FLAKES; i++) {
         s.blocksAt(0, 0, 0, 0);
         s.bone("f" + i, "root", v(0, 0, 0));
         for (int k = 0; k < 16; k++) {
            boolean over = k % 4 == 0;
            double x = over ? 14 * (hash(i, k, 91) - .5) : (k % 2 == 0 ? 1 : -1) * (9 + 16 * hash(i, k, 92)), y = over ? 13 + 9 * hash(i, k, 93) : -4 + 22 * hash(i, k, 94), z = 26 * hash(i, k, 95), q = .035 + .035 * hash(i, k, 96);
            s.box(x - q, y - q, z - .5, x + q, y + q, z + .5, FLAKE);
         }
      }
   }

   // ---------------------------------------------------------------- the train's own

   private static void wheels(SculptProps s, String name, double y, double z, double x, double r, boolean spokes, Mat rim) {
      s.bone(name, "root", v(0, y, z));
      s.limb(v(-x, y, z), v(x, y, z), .3, IRON);
      for (int d = -1; d <= 1; d += 2) {
         if (spokes) {
            s.ring(v(d * x, y, z), v(1, 0, 0), r - .16, .36, .5, 14, rim, 0);
            for (int k = 0; k < 5; k++) {
               double a = Math.PI * k / 5;
               s.limb(v(d * x, y + Math.cos(a) * r * .94, z + Math.sin(a) * r * .94), v(d * x, y - Math.cos(a) * r * .94, z - Math.sin(a) * r * .94), .28, rim);
            }
            s.disc(v(d * x, y, z), v(1, 0, 0), .75, .7, 5, BRASS);
            // the weight against the rod
            s.bar(v(d * x, y - r * .5, z - r * .55), v(d * x, y - r * .5, z + r * .55), v(1, 0, 0), .42, r * .5, IRON);
         } else {
            s.disc(v(d * x, y, z), v(1, 0, 0), r, .4, 6, IRON);
            s.disc(v(d * (x + .24), y, z), v(1, 0, 0), .3, .2, 4, STEEL);
            s.box(d * (x + .22) - .06, y - r * .8, z - .12, d * (x + .22) + .06, y + r * .8, z + .12, STEEL);
         }
      }
   }

   /** First blocks of the four carriages, as the bones are numbered: van, first, second, saloon; and their last. */
   static final int[][] CARS = {{80, 106}, {52, 77}, {24, 49}, {-14, 21}, {-36, -17}};

   private static void hall(SculptProps s) {
      for (int c = 0; c < CARS.length; c++) {
         int a = CARS[c][0], b = CARS[c][1];
         for (int e = 0; e < 2; e++) {
            double z = e == 0 ? a + 2 : b - 7;
            wheels(s, "w" + c + (e * 2), -4, z + .2, 3.2, 1, false, IRON);
            wheels(s, "w" + c + (e * 2 + 1), -4, z + 4.8, 3.2, 1, false, IRON);
         }
         s.bone("car" + c, "root", v(0, 0, 0));
         for (int e = 0; e < 2; e++) {
            double z = e == 0 ? a - .5 : b + .5, d = e == 0 ? -1 : 1;
            // buffers and the hook
            for (int x = -1; x <= 1; x += 2) {
               s.limb(v(x * 4.4, -1.6, z), v(x * 4.4, -1.6, z + d * .55), .5, STEEL);
               s.disc(v(x * 4.4, -1.6, z + d * .6), v(0, 0, 1), .65, .2, 6, IRON);
            }
            s.limb(v(0, -2.3, z), v(0, -2.3, z + d), .4, IRON);
            // steps
            for (int x = -1; x <= 1; x += 2) {
               s.box(x * 7.1 - .7, -3.4, z - d * 2.6 - .8, x * 7.1 + .7, -3.2, z - d * 2.6 + .8, IRON);
               s.box(x * 7.1 - .7, -2.3, z - d * 2.6 - .8, x * 7.1 + .7, -2.1, z - d * 2.6 + .8, IRON);
            }
         }
         if (c < 4) {
            // gold lines along the sides, between the copper
            for (int x = -1; x <= 1; x += 2) {
               s.box(x * 7.52 - .03, .1, a, x * 7.52 + .03, .2, b, BRASS);
               s.box(x * 7.52 - .03, 1.2, a, x * 7.52 + .03, 1.3, b, BRASS);
               s.box(x * 7.52 - .03, 5.8, a, x * 7.52 + .03, 5.9, b, BRASS);
            }
         }
      }
      // third class: nets and what lies in them
      s.bone("third", "root", v(0, 0, 0));
      for (int z = 55; z <= 73; z += 6) {
         for (int d = -1; d <= 1; d += 2) {
            s.box(d * 5.4 - 1.1, 5.35, z - 1.2, d * 5.4 + 1.1, 5.5, z + 2.2, NET);
            s.limb(v(d * 4.3, 5.7, z - 1.2), v(d * 4.3, 5.7, z + 2.2), .12, BRASS);
            int k = z * 2 + d;
            s.box(d * 5.5 - .7, 5.5, z - .9, d * 5.5 + .5, 6.2 + .4 * hash(k, 1, 1), z + .3, hash(k, 2, 1) > .5 ? CASE : CASE2);
            s.box(d * 5.5 - .5, 5.5, z + .6, d * 5.5 + .6, 6.1, z + 1.8, hash(k, 3, 1) > .5 ? CASE2 : COATS[Math.abs(k) % 5]);
         }
      }
      // the dining car: little lamps on the tables, plates
      s.bone("dining", "root", v(0, 0, 0));
      for (int z : new int[] {27, 33, 39, 45}) {
         for (int d = -1; d <= 1; d += 2) {
            if (d < 0 && z == 33) {
               continue;
            }
            s.box(d * 6.2 - .09, 1.06, z - .09, d * 6.2 + .09, 1.5, z + .09, BRASS);
            s.box(d * 6.2 - .24, 1.45, z - .24, d * 6.2 + .24, 1.85, z + .24, SUN);
            for (int e = -1; e <= 1; e += 2) {
               s.disc(v(d * 5.2, 1.1, z + e * .26), v(0, 1, 0), .2, .05, 5, BOARD);
            }
         }
      }
      // the mail car's lettered panels and ropes over the load; the goods wagon's hoops
      s.bone("mail", "root", v(0, 0, 0));
      for (int d = -1; d <= 1; d += 2) {
         for (int z : new int[] {59, 70}) {
            s.box(d * 7.55 - .05, 3.4, z - .9, d * 7.55 + .05, 5.2, z + .9, BOARD);
            s.bar(v(d * 7.62, 5, z - .8), v(d * 7.62, 4.1, z), v(1, 0, 0), .06, .14, CORD);
            s.bar(v(d * 7.62, 5, z + .8), v(d * 7.62, 4.1, z), v(1, 0, 0), .06, .14, CORD);
         }
      }
      s.limb(v(2, 9.1, 72), v(5.9, 9.1, 72), .12, NET);
      s.limb(v(2.6, 9, 72), v(4, 11.1, 72), .12, NET);
      s.limb(v(4, 11.1, 72), v(6.2, 9, 72), .12, NET);
      s.bone("goods", "root", v(0, 0, 0));
      int[][] heap = {{5, 28, 3}, {-5, 36, 4}, {5, 41, 5}, {-5, 26, 2}, {4, 34, 2}, {-5, 43, 3}};
      for (int i = 0; i < heap.length; i++) {
         int[] h = heap[i];
         s.at(h[0] * .92, h[2], h[1] + .4, 50 * (hash(i, 1, 7) - .5), 16);
         s.box(-.9, 0, -.5, .9, .8, .5, i % 2 == 0 ? CASE : CASE2);
         s.box(-.25, .8, -.06, .25, .95, .06, IRON);
         s.box(-.5, .8, -.4, .6, 1.3, .3, COATS[i % 5]);
      }
      s.blocksAt(0, 0, 0, 0);
      // the saloon under its ceiling: goes with the roof
      s.bone("ceiling", "root", v(0, 0, 0));
      for (int z = -9; z <= 18; z += 9) {
         s.disc(v(0, 6.9, z), v(0, 1, 0), 1.1, .2, 8, BRASS);
         s.disc(v(0, 6.7, z), v(0, 1, 0), .5, .3, 6, SUN);
      }
      for (int d = -1; d <= 1; d += 2) {
         for (int z = -10; z <= 18; z += 4) {
            // curtains, tied back
            s.box(d * 6.35 - .1, 5.4, z - 1.6, d * 6.35 + .1, 6, z + 1.6, BLANKET);
            for (int e = -1; e <= 1; e += 2) {
               s.bar(v(d * 6.35, 5.5, z + e * 1.45), v(d * 6.35, 3, z + e * 1.7), v(0, 0, 1), .5, .16, BLANKET);
            }
         }
         s.box(d * 6.42 - .06, 6.05, -13, d * 6.42 + .06, 6.2, 20, BRASS);
      }
      // the engine: rods, cylinders, pipes, plate
      for (int k = 0; k < 4; k++) {
         wheels(s, "drive" + k, -1.6, -73 + k * 8, 4.6, 3.4, true, COPPER);
      }
      wheels(s, "pilot", -3.7, -80, 3.4, 1.3, true, IRON);
      for (int d = -1; d <= 1; d += 2) {
         String q = d > 0 ? "L" : "R";
         s.bone("rod" + q, "root", v(0, -1.6, -61));
         s.box(d * 5.3 - .16, -1.95, -73.6, d * 5.3 + .16, -1.25, -48.4, STEEL);
         for (int k = 0; k < 4; k++) {
            s.disc(v(d * 5.35, -1.6, -73 + k * 8), v(1, 0, 0), .55, .5, 6, BRASS);
         }
         s.bone("engine", "root", v(0, 0, 0));
         s.limb(v(d * 5.6, -1.4, -81), v(d * 5.6, -1.4, -77.4), 2.2, IRON);
         s.box(d * 5.6 - 1.2, -2.6, -81.4, d * 5.6 + 1.2, -.2, -81, COPPER);
         s.limb(v(d * 5.6, 0, -79), v(d * 4.6, 3, -77), .6, COPPER);
         s.limb(v(d * 6.2, 7, -78), v(d * 6.2, 7, -47), .22, BRASS);
         for (int z = -76; z < -47; z += 7) {
            s.limb(v(d * 5.2, 7, z), v(d * 6.2, 7, z), .2, BRASS);
         }
         s.disc(v(d * 5, -1.4, -82.7), v(0, 0, 1), .8, .3, 6, STEEL);
      }
      s.bone("engine", "root", null);
      // plough, lamp, hand wheel, whistle
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 6.4, -3.6, -83), v(0, -3.4, -87), v(0, 1, 0), 2.6, .4, CORD);
         s.bar(v(d * 6.4, -4.6, -83), v(0, -4.5, -88), v(0, 1, 0), 1, .4, IRON);
      }
      s.disc(v(0, 6, -80.8), v(0, 0, 1), 1.3, .3, 6, BRASS);
      s.disc(v(0, 13.6, -80.2), v(0, 0, 1), 1.1, 1.4, 7, BRASS);
      s.disc(v(0, 13.6, -81.1), v(0, 0, 1), .85, .4, 7, LAMP);
      s.limb(v(1.4, 12.4, -52), v(1.4, 14.6, -52), .3, BRASS);
      s.disc(v(0, 20.1, -76), v(0, 1, 0), 2.9, .4, 8, COPPER);
      // the cab: levers, dials, a shovel, a coat on a hook and nobody
      for (int k = 0; k < 4; k++) {
         s.limb(v(-3 + k * .5, 4.6, -45.3), v(-3.2 + k * .5, 3.4 - k * .2, -44.4), .14, STEEL);
         s.disc(v(1.8 + k * 1.1, 6 + k % 2 * .9, -45.35), v(0, 0, 1), .42, .16, 6, BRASS);
         s.disc(v(1.8 + k * 1.1, 6 + k % 2 * .9, -45.22), v(0, 0, 1), .33, .08, 6, BOARD);
      }
      s.limb(v(5.8, 0, -40), v(6.2, 3, -41), .16, BARK);
      s.box(5.3, 0, -40.3, 6.1, .2, -39.4, IRON);
      s.bar(v(-6.3, 5, -42), v(-6.2, 2.2, -42), v(0, 0, 1), 1.2, .4, COATS[0]);
   }

   /** A carriage as it is seen from outside when it is left behind. Bones: shut (mail, van), open (goods), lit. */
   private static void lost(SculptProps s) {
      s.bone("car", "root", v(0, 0, 0));
      s.box(-7.5, -2, -13, 7.5, -.5, 13, IRON);
      for (int e = -1; e <= 1; e += 2) {
         s.box(-5, -3.6, e * 8.6 - 3, 5, -2, e * 8.6 + 3, IRON);
         for (int k = -1; k <= 1; k += 2) {
            for (int d = -1; d <= 1; d += 2) {
               s.disc(v(d * 3.2, -4, e * 8.6 + k * 2.2), v(1, 0, 0), 1, .4, 6, IRON);
            }
         }
      }
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 7 - .5, -.5, -13, d * 7 + .5, 1.5, 13, TEAL);
         s.box(d * 7 - .52, 1.5, -13, d * 7 + .52, 2.5, 13, COPPER);
         s.box(-6.5, -.5, d * 12.5 - .5, 6.5, 1.5, d * 12.5 + .5, TEAL);
      }
      s.bone("house", "car", v(0, 0, 0));
      s.box(-7, 7.5, -13, 7, 8.5, 13, TILE);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 7 - .5, 5.5, -13, d * 7 + .5, 6.5, 13, TEAL);
         s.box(d * 7 - .52, 6.5, -13, d * 7 + .52, 8.5, 13, COPPER);
         for (int k = 0; k < 7; k++) {
            s.box(d * 7 - .48, 2.5, -13 + k * 4, d * 7 + .48, 5.5, -12 + k * 4, DARK);
         }
         s.box(Math.min(d * 2.5, d * 7), 1.5, -13, Math.max(d * 2.5, d * 7), 7.5, -12, DARK);
         s.box(Math.min(d * 2.5, d * 7), 1.5, 12, Math.max(d * 2.5, d * 7), 7.5, 13, DARK);
         for (int k = 0; k < 3; k++) {
            s.box(d * 5 - .5, 8.5, -8.5 + k * 8, d * 5 + .5, 10, -6.5 + k * 8, COPPER);
         }
      }
      s.box(-2.6, 5.5, -13, 2.6, 7.5, -12, DARK);
      s.box(-2.6, 5.5, 12, 2.6, 7.5, 13, DARK);
      s.bone("lit", "house", v(0, 0, 0));
      for (int d = -1; d <= 1; d += 2) {
         for (int k = 0; k < 6; k++) {
            s.box(d * 7 - .1, 2.5, -12 + k * 4, d * 7 + .1, 5.5, -9 + k * 4, GLASS);
         }
      }
      s.box(-2.5, 0, -12.4, 2.5, 5.5, -12.2, GLASS);
      s.box(-2.5, 0, 12.2, 2.5, 5.5, 12.4, GLASS);
      s.bone("shut", "house", v(0, 0, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 7 - .3, 2.5, -12, d * 7 + .3, 5.5, 12, DARK);
      }
      s.box(-2.5, 0, -12.6, 2.5, 5.5, -12.2, DARK);
      s.box(-2.5, 0, 12.2, 2.5, 5.5, 12.6, DARK);
      s.bone("open", "car", v(0, 0, 0));
      for (int i = 0; i < 9; i++) {
         double x = -4.4 + 4.4 * (i % 3), z = -8.4 + 8 * (i / 3), h = 1.5 + 3 * hash(i, 5, 5);
         s.box(x - 1.7, -.5, z - 1.7, x + 1.7, h, z + 1.7, i % 3 == 0 ? CASE2 : i % 3 == 1 ? DARK : CASE);
      }
      s.bone("tail", "car", v(0, 0, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 6 - .4, 1.7, 13, d * 6 + .4, 2.5, 13.5, RED);
      }
   }

   // ---------------------------------------------------------------- people

   /** Somebody asleep on a bench whose seat is at y 0 here, looking to +z. */
   private static void sleeper(SculptProps s, String bone, double x, double y, double z, double turn, int k) {
      Mat coat = COATS[k % 5], hat = COATS[(k + 2) % 5];
      s.at(x, y, z, turn, 1);
      s.bone(bone, "root", v(0, 2, 0));
      s.bar(v(0, 0, -2), v(0, 11, -3.4), v(1, 0, 0), 8, 4.4, coat);
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 2.1, 1.4, -1.4), v(d * 2.1, 1.4, 6.6), v(1, 0, 0), 3.4, 3.2, TIE);
         s.bar(v(d * 2.1, 1.6, 6), v(d * 2.1, -7, 6.6), v(1, 0, 0), 3, 3, TIE);
         s.bar(v(d * 4.6, 9.6, -2.8), v(d * 4.2, 4, .4), v(1, 0, 0), 2.6, 2.8, coat);
         s.bar(v(d * 4.2, 4.2, .2), v(d * .8, 3.6, 3), v(0, 1, 0), 2.4, 2.4, coat);
      }
      s.box(-1.2, 3, 2, 1.2, 4.8, 3.8, SKIN);
      s.bone(bone + "h", bone, v(0, 11, -3));
      s.box(-3.4, 10.6, -4.6, 3.4, 17, 1.8, SKIN);
      if (k % 3 == 2) {
         s.box(-3.8, 12, -5, 3.8, 18, -1, hat);
         s.box(-3.8, 9, -5, 3.8, 13, -2.8, hat);
      } else {
         // the hat is over the eyes
         s.bar(v(0, 16, -5), v(0, 13.6, 4), v(1, 0, 0), 10, .8, hat);
         s.box(-3.6, 15, -4.6, 3.6, 18.6, 2.2, hat);
      }
      s.box(-3.6, 9.4, -3.6, 3.6, 11.2, 1.2, COATS[(k + 3) % 5]);
   }

   private static void sleepers(SculptProps s, boolean third) {
      int n = 0;
      if (third) {
         for (int z = 55; z <= 73; z += 6) {
            for (int d = -1; d <= 1; d += 2) {
               for (int side = 0; side < 2; side++) {
                  int k = z + d * 3 + side * 7;
                  if (hash(k, 4, 8) < .35) {
                     continue;
                  }
                  // a bench at z looks north, the one behind it south
                  sleeper(s, "z" + n++, d * (hash(k, 5, 8) > .5 ? 6 : 5), .5, side == 0 ? z - .2 : z + 1.2, side == 0 ? 180 : 0, k);
               }
            }
         }
      } else {
         for (int z : new int[] {27, 33, 39, 45}) {
            for (int d = -1; d <= 1; d += 2) {
               int k = z * 3 + d;
               if (d < 0 && z == 33 || hash(k, 4, 9) < .2) {
                  continue;
               }
               boolean north = hash(k, 5, 9) > .5;
               sleeper(s, "z" + n++, d * 5.8, .5, north ? z - 1.1 : z + 1.1, north ? 0 : 180, k);
            }
         }
      }
   }

   static final int THIRDS = count(true), DINERS = count(false);

   private static int count(boolean third) {
      int n = 0;
      for (int z = third ? 55 : 27; z <= (third ? 73 : 45); z += 6) {
         for (int d = -1; d <= 1; d += 2) {
            for (int side = 0; side < (third ? 2 : 1); side++) {
               n += third ? hash(z + d * 3 + side * 7, 4, 8) < .35 ? 0 : 1 : d < 0 && z == 33 || hash(z * 3 + d, 4, 9) < .2 ? 0 : 1;
            }
         }
      }
      return n;
   }

   /** They have arrived. Each walks to +z of itself; the art sends them. */
   private static void walkers(SculptProps s) {
      for (int i = 0; i < WALKERS; i++) {
         Mat coat = COATS[i % 5], hat = COATS[(i + 2) % 5];
         String b = "m" + i;
         s.at(0, 0, 0, 0, i % 4 == 3 ? .74 : 1);
         s.bone(b, "root", v(0, 0, 0));
         s.box(-4, 11, -2.2, 4, 23, 2.2, coat);
         s.box(-4.4, 7, -2.6, 4.4, 13, 2.6, coat);
         s.box(-3.4, 23, -3.2, 3.4, 29.4, 3.2, SKIN);
         if (i % 3 == 2) {
            s.box(-3.8, 24, -3.7, 3.8, 30.2, .6, hat);
         } else {
            s.box(-5, 28, -4.8, 5, 28.8, 4.8, hat);
            s.box(-3.6, 28.6, -3.4, 3.6, 32, 3.4, hat);
         }
         for (int d = -1; d <= 1; d += 2) {
            String q = d > 0 ? "L" : "R";
            s.bone(b + "leg" + q, b, v(d * 2, 11, 0));
            s.box(d * 2 - 1.8, 0, -1.7, d * 2 + 1.8, 11.4, 1.7, TIE);
            s.bone(b + "arm" + q, b, v(d * 5.2, 22, 0));
            s.box(d * 5.2 - 1.4, 10.6, -1.7, d * 5.2 + 1.4, 22.6, 1.7, coat);
            if (d > 0 && i % 2 == 0) {
               s.box(d * 5.2 - 1.3, 3, -4.6, d * 5.2 + 1.3, 10, 4.6, i % 4 == 0 ? CASE : CASE2);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the station

   /** From z -76 to 110. The platform is on the east side; its top is where hunters' feet are. */
   private static void station(SculptProps s) {
      s.bone("platform", "root", v(0, 0, 0));
      s.box(8.5, -8, -20, 21.5, -.5, 110, STONE);
      s.bone("slabs", "root", v(0, 0, 0));
      s.box(8.5, -.52, -20, 21.5, 0, 110, FLAG);
      s.box(8.5, -.5, -20, 9.5, .02, 110, EDGE);
      s.bone("house", "root", v(0, 0, 0));
      s.box(-11.8, -8, -76, -9.4, 3, 110, STONE);
      s.box(-11.8, 3, -76, -9.2, 3.6, 110, EDGE);
      // the glass hall: ribs of iron, bands of morning between them
      for (int k = 0; k <= 15; k++) {
         double z = -76 + k * 12.4;
         for (int d = -1; d <= 1; d += 2) {
            double x = d > 0 ? 22 : -11;
            s.box(x - .5, d > 0 ? -.5 : 3, z - .5, x + .5, 12, z + .5, RIB);
            s.box(x - .8, d > 0 ? -.5 : 3, z - .8, x + .8, d > 0 ? 1 : 4.4, z + .8, STONE);
            if (d > 0 && z > -18) {
               s.limb(v(x - .5, 7.6, z), v(x - 2.8, 8.2, z), .2, RIB);
               s.limb(v(x - 2.8, 8.2, z), v(x - 2.8, 7, z), .12, RIB);
               s.box(x - 3.2, 6.1, z - .4, x - 2.4, 7, z + .4, LAMP);
            }
         }
         for (int a = 0; a < 10; a++) {
            double q = Math.PI * a / 10, r = Math.PI * (a + 1) / 10;
            double[] p = v(5.5 + 16.5 * Math.cos(q), 12 + 13 * Math.sin(q), z), t = v(5.5 + 16.5 * Math.cos(r), 12 + 13 * Math.sin(r), z);
            s.bar(p, t, v(0, 0, 1), .7, .5, RIB);
            if (k < 15 && a % 2 == 1) {
               double[] m = mix(p, t, .5);
               s.bar(v(m[0], m[1], z), v(m[0], m[1], z + 12.4), v(1, 0, 0), .3, .3, RIB);
               if (a != 5) {
                  s.bar(v(m[0], m[1] + .2, z + 1), v(m[0], m[1] + .2, z + 11.4), v(-Math.sin((q + r) / 2) * 1, Math.cos((q + r) / 2), 0), 2.6, .12, PANEL);
               }
            }
         }
      }
      // the clock, benches, trunks, and the board with the name
      s.disc(v(15, 9.2, 40), v(0, 0, 1), 1.7, .7, 9, INK);
      s.disc(v(15, 9.2, 40), v(0, 0, 1), 1.45, .8, 9, WHITE);
      s.limb(v(15, 9.2, 40.45), v(15, 10.4, 40.45), .12, INK);
      s.limb(v(15, 9.2, 40.45), v(15.8, 8.8, 40.45), .12, INK);
      s.limb(v(15, 9.2, 39.55), v(15, 10.4, 39.55), .12, INK);
      s.limb(v(15, 9.2, 39.55), v(14.2, 8.8, 39.55), .12, INK);
      s.limb(v(15, 10.9, 40), v(15, 24, 40), .16, RIB);
      for (int z = -8; z < 104; z += 28) {
         s.box(20, .8, z - 2, 21.2, 1, z + 2, DARK);
         s.box(21, 1, z - 2, 21.3, 2.4, z + 2, DARK);
         s.box(20.2, 0, z - 1.8, 21, .8, z - 1.5, IRON);
         s.box(20.2, 0, z + 1.5, 21, .8, z + 1.8, IRON);
         s.box(20, 0, z + 4, 21.4, 1.1, z + 6, CASE2);
         s.box(20.2, 1.1, z + 4.3, 21.2, 1.8, z + 5.7, CASE);
      }
      for (int z : new int[] {4, 62}) {
         s.box(21.2, 3, z - 4, 21.6, 6, z + 4, INK);
         s.box(21.1, 3.2, z - 3.8, 21.3, 5.8, z + 3.8, BOARD);
         sun(s, z);
      }
      // where they go: two doors with the day behind them
      for (int z : new int[] {24, 80}) {
         s.box(21.8, 0, z - 3, 22.6, 7, z + 3, WHITE);
         s.box(21.4, 7, z - 3.6, 22.6, 7.8, z + 3.6, STONE);
         for (int d = -1; d <= 1; d += 2) {
            s.box(21.4, 0, z + d * 3.3 - .4, 22.6, 7, z + d * 3.3 + .4, STONE);
         }
      }
      for (int z = -14; z < 108; z += 12) {
         s.box(22, 0, z - 2.6, 22.5, 7, z + 2.6, PLASTER);
      }
      // a signal, green
      s.box(-10.6, 3, -58.2, -10.2, 13, -57.8, IRON);
      s.box(-10.8, 11.4, -58, -7.6, 12, -57.8, BOARD);
      s.box(-10.7, 10, -57.8, -10.1, 10.8, -57.5, GREEN);
   }

   /** The station's name: a sun, half over a line, and no letters. */
   private static void sun(SculptProps s, double z) {
      s.disc(v(21.05, 4.3, z), v(1, 0, 0), .8, .12, 8, SUN);
      s.box(20.9, 3.4, z - 1.4, 21.12, 4.25, z + 1.4, BOARD);
      s.box(20.88, 4.18, z - 2.4, 21.1, 4.32, z + 2.4, INK);
      for (int k = 0; k < 5; k++) {
         double a = Math.PI * (k + .5) / 5;
         s.limb(v(21, 4.4 + Math.sin(a) * 1, z + Math.cos(a) * 1.05), v(21, 4.4 + Math.sin(a) * 1.35, z + Math.cos(a) * 1.5), .11, SUN);
      }
   }

   // ---------------------------------------------------------------- small things

   /** A brass post against the wall, and the red cord with its handle. Foot at y 0. */
   private static void cord(SculptProps s) {
      s.box(-.16, 0, -.16, .16, 4.4, .16, BRASS);
      s.box(-.4, 0, -.4, .4, .3, .4, BRASS);
      s.limb(v(0, 4.3, 0), v(0, 4.3, .8), .2, BRASS);
      s.box(-.5, 3.1, -.05, .5, 4, .24, BOARD);
      s.disc(v(0, 3.55, .28), v(0, 0, 1), .3, .1, 7, CORD);
      s.bone("pull", "root", v(0, 4.3, .8));
      s.box(-.07, 2.1, .73, .07, 4.3, .87, CORD);
      s.box(-.45, 1.85, .68, .45, 2.1, .92, CORD);
      s.bone("shine", "pull", v(0, 2, .8));
      s.box(-.2, 1.6, .7, .2, 1.85, .9, RED);
   }

   private static void tailLamp(SculptProps s) {
      s.box(-.7, 0, -.7, .7, .25, .7, BRASS);
      s.box(-.2, .2, -.2, .2, 1.1, .2, BRASS);
      s.box(-.55, 1.1, -.55, .55, 1.3, .55, BRASS);
      for (int d = -1; d <= 1; d += 2) {
         for (int e = -1; e <= 1; e += 2) {
            s.box(d * .48 - .07, 1.3, e * .48 - .07, d * .48 + .07, 2.4, e * .48 + .07, BRASS);
         }
      }
      s.box(-.6, 2.4, -.6, .6, 2.6, .6, BRASS);
      s.box(-.35, 2.6, -.35, .35, 2.9, .35, COPPER);
      s.ring(v(0, 3.2, 0), v(0, 0, 1), .35, .1, .1, 8, BRASS, 0);
      s.bone("flame", "root", v(0, 1.3, 0));
      s.box(-.42, 1.32, -.42, .42, 2.38, .42, RED);
      s.bone("dim", "root", v(0, 1.3, 0));
      s.box(-.42, 1.32, -.42, .42, 2.38, .42, INK);
   }

   private static void thrown(SculptProps s) {
      s.bone("whole", "root", v(0, .45, 0));
      s.box(-.8, 0, -.5, .8, .9, .5, CASE);
      s.box(-.82, .55, -.52, .82, .65, .52, BRASS);
      s.box(-.25, .9, -.06, .25, 1.05, .06, IRON);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * .5 - .08, -.02, -.52, d * .5 + .08, .92, .52, CASE2);
      }
      // burst: shirts
      for (int i = 0; i < 7; i++) {
         double a = i * .9;
         s.bone("b" + i, "root", v(0, .3, 0));
         s.box(-.3, .2, -.22, .3, .28, .22, i == 0 ? CASE : i == 1 ? CASE2 : i % 2 == 0 ? BOARD : COATS[(int)(a) % 5]);
      }
   }

   private static void caps(SculptProps s) {
      for (int i = 0; i < 3; i++) {
         s.bone("c" + i, "root", v(0, 0, 0));
         s.disc(v(0, .1, 0), v(0, 1, 0), .34, .2, 6, CORD);
         s.box(-.42, .06, -.07, .42, .14, .07, IRON);
         s.box(-.1, .2, -.1, .1, .26, .1, RED);
      }
   }

   /** The guard's dog in its basket; later without one. Faces +z. */
   private static void dog(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("basket", "root", v(0, 0, 0));
      s.ring(v(0, 2, 0), v(0, 1, 0), 10.5, 2.4, 4, 12, WICKER, 0);
      s.ring(v(0, 4.4, 0), v(0, 1, 0), 10.8, 1.4, 1.2, 12, WICKER, 0);
      s.disc(v(0, 1.4, 0), v(0, 1, 0), 9.6, 1.6, 6, BLANKET);
      s.bone("gift", "basket", v(0, 2, 8));
      s.box(-1.8, 2, 5.4, 1.8, 3.8, 8, BRASS);
      s.bone("lies", "root", v(0, 2.4, 0));
      s.bar(v(-4.4, 4.6, -3), v(4, 4.8, -2.4), v(0, 1, 0), 5.4, 6.4, FUR);
      s.box(-6.4, 2.6, -2.6, -2.6, 6.2, 2.4, FUR);
      s.bar(v(-5, 3, 2), v(1, 3, 4.6), v(0, 1, 0), 2, 2, FURD);
      s.bone("liestail", "lies", v(-6, 3.4, -2));
      s.bar(v(-6, 3.4, -2), v(-6.4, 3, 4.6), v(0, 1, 0), 1.6, 1.6, FUR);
      s.bone("lieshead", "lies", v(3.6, 5, -1));
      s.box(1.8, 3, -1.6, 6.8, 7.2, 3.2, FUR);
      s.box(3, 3, 3, 5.6, 5.2, 6, FURD);
      s.box(3.8, 4.6, 5.8, 4.8, 5.4, 6.4, INK);
      s.box(1.2, 3.4, -1.2, 2.2, 6.8, 1.4, FURD);
      s.box(6.4, 3.4, -1.2, 7.4, 6.8, 1.4, FURD);
      s.bone("eyes", "lieshead", v(4, 5.6, 3));
      s.box(2.9, 5.6, 3.1, 3.7, 6.3, 3.4, INK);
      s.box(4.9, 5.6, 3.1, 5.7, 6.3, 3.4, INK);
      s.bone("sits", "root", v(0, 0, 0));
      s.bar(v(0, 1.6, -4), v(0, 9.4, 1), v(1, 0, 0), 5.4, 5.6, FUR);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 1.7 - .9, 0, 1, d * 1.7 + .9, 6, 2.8, FUR);
         s.box(d * 3 - 1.2, 0, -4.6, d * 3 + 1.2, 3, 1, FURD);
      }
      s.bone("sitstail", "sits", v(0, 1.4, -5.6));
      s.bar(v(0, 1.4, -5.4), v(0, 4.4, -9.6), v(1, 0, 0), 1.6, 1.6, FUR);
      s.bone("sitshead", "sits", v(0, 10, 1));
      s.box(-2.6, 9, -.4, 2.6, 13.6, 4.6, FUR);
      s.box(-1.4, 9.2, 4.4, 1.4, 11.4, 7.4, FURD);
      s.box(-.6, 10.8, 7.2, .6, 11.6, 7.8, INK);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 3.1 - .5, 9.6, .4, d * 3.1 + .5, 13.4, 3, FURD);
         s.box(d * 1.3 - .4, 11.8, 4.5, d * 1.3 + .4, 12.6, 4.8, INK);
      }
   }

   /** The saloon's roof and walls as the tunnel takes them: twelve pieces, the art throws them south. */
   private static void wreck(SculptProps s) {
      for (int i = 0; i < 12; i++) {
         double z = -11 + (i / 2) * 5.8, x = i % 2 == 0 ? -3.6 : 3.6;
         s.blocksAt(0, 0, 0, 0);
         s.bone("k" + i, "root", v(x, 7, z));
         s.at(x, 7, z, 0, 16);
         s.box(-3.4, .4, -2.8, 3.4, 1.3, 2.8, TILE);
         double d = i % 2 == 0 ? -1 : 1;
         s.box(d * 3.4 - .5, -4, -2.8, d * 3.4 + .5, .6, -2, DARK);
         s.box(d * 3.4 - .5, -.8, -2.8, d * 3.4 + .5, .4, 2.8, COPPER);
         s.bar(v(-2, .2, -1), v(2.4, -1.4, 1.6), v(0, 1, 0), .5, .4, DARK);
      }
   }
}
