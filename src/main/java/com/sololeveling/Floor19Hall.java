package com.sololeveling;

import static com.sololeveling.Sculpt.*;

/**
 * All that stands, hangs and drifts on floor 19 the whole time, as one shape whose bones {@code client.Floor19Art} moves:
 * the 22 cubicles ({@link Floor19Ward}), lamps and the edge of their light, tubes, cords, the wire, the desk, the red
 * curtain, the lift's car a second time, and everything the other floors have lost.
 */
final class Floor19Hall {
   private static final Mat ASPHALT = Sculpt.ROCKM, LEAFRED = mat(CLOTH, .1, 0, 0x8E3B22, 0x7D321C, 0xA2482B), EARTH = mat(ROCK, 0, 0, 0x32261C, 0x2A1F17, 0x3B2D22), ICE = mat(CRYSTAL, .2, 1, 0x9CC3DC, 0x86B0CC, 0xB4D5EA),
      SURGICAL = mat(GLOW, 5, 0, 0xF2F7FF), NURSE = mat(GLOW, 4, 0, 0xFFE2A0), TAGGREEN = mat(CLOTH, .2, 0, 0x4F9E72, 0x448C64), NAME = mat(GLOW, .8, 0, 0xB9B4C8), WHITEFLOWER = mat(CLOTH, .3, 0, 0xF6F2EA, 0xEAE5DA),
      CURTAIN = mat(CLOTH, .2, 0, 0x96202F, 0x841A28, 0xA82838), CURTAIN2 = mat(CLOTH, .2, 0, 0x6E1722, 0x60121C, 0x7C1C29), FOOT = mat(GLOW, 4, 0, 0xFFD9A0), EDGE = mat(GLOW, 1.6, 0, 0xFFC46A), WIRE = mat(METAL, .2, .9, 0xE0B050, 0xD0A040, 0xEFC468);
   /** Folds of the great curtain on either side. */
   static final int FOLDS = 9;
   /** Where the wire's posts stand. */
   static final double[] POSTS = {-50.9, -58.5, -66.5, -74.5, -82.5, -91.2};
   /** Things of the other floors: their floor, x, y, z. */
   static final double[][] ADRIFT = {{1, 22, 3, 66}, {3, 32, 6, 49}, {4, 24, 2, 32}, {5, -31, 5, 40}, {6, -32, 1, 18}, {7, 27, 7, 0}, {8, 32, 3, 9}, {9, 28, 5, -9}, {10, -30, 12, -5}, {11, 31, 4, -25}, {12, 29, 1, -43}, {13, -30, 6, -23}, {14, 28, 8, -52},
      {15, -27, 4, -47}, {16, 25, 6, -73}, {17, -24, 3, -76}, {18, 24, 8, -92}};
   /** Beds adrift, and how they lie: x, y, z, turn. All of them north of here have found their direction. */
   static final double[][] LOST = {{-26, 9, 60, 35}, {25, -4, 44, -28}, {-30, 13, 27, 20}, {29, 14, 20, -14}, {-28, -5, 4, 12}, {-34, 9, -14, 6}, {33, -3, -34, -5}, {-29, 11, -58, 3}, {27, 13, -62, -2}, {-31, -2, -82, 0}};

   private Floor19Hall() {
   }

   static void hall(SculptProps s) {
      for (int n = 0; n < Floor19Map.BEDS.length; n++) {
         Floor19Ward.cubicle(s, n);
      }
      for (int i = 0; i < Floor19Map.LAMPS.length; i++) {
         double[] l = Floor19Map.LAMPS[i];
         if (i != Floor19Map.BELL_LAMP) {
            Floor19Ward.wardLamp(s, "lamp" + i, l[0], l[1], l[2], i < 2 ? 14 : 7.5, i < 2);
         }
         edge(s, i);
      }
      seats(s);
      ribbons(s);
      dots(s);
      tubes(s);
      station(s, -1);
      station(s, 1);
      desk(s);
      wire(s);
      front(s);
      lobby(s, 1);
      lobby(s, -1);
      car(s);
      for (int i = 0; i < ADRIFT.length; i++) {
         double[] a = ADRIFT[i];
         s.at(a[1], a[2], a[3], a[1] > 0 ? -24 : 24, 1.5);
         s.bone("a" + i, "root", v(0, 8, 0));
         thing(s, (int)a[0], "a" + i);
      }
      for (int i = 0; i < LOST.length; i++) {
         double[] b = LOST[i];
         s.at(b[0], b[1], b[2], b[3], 1);
         s.bone("b" + i, "root", v(0, 8, 0));
         s.bed(b[0], b[1], b[2], b[3], i % 2 == 0);
         s.at(b[0], b[1], b[2], b[3], 1);
         // the sheet slides off towards the north; a tube follows it
         s.bar(v(-4, 13, -2), v(-9.6, 5 - 4 * hash(i, 1, 3), -10), v(0, 0, 1), 12, .8, LINEN);
         s.tube(v(6, 13, -10), v(10, 2, -34 - 8 * hash(i, 2, 3)), 5, .8, TUBE);
         s.box(-3, 16, -17.6, 3, 20, -17, OLDBRASS);
         s.box(-.3, 16.8, -17, .3, 19.2, -16.7, INKY);
      }
      far(s);
   }

   private static final Mat INKY = mat(CLOTH, 0, 0, 0x1B120A, 0x150E08);

   // ---------------------------------------------------------------- light on the floor

   /** The line one crosses to have weight again. */
   private static void edge(SculptProps s, int lamp) {
      double[] l = Floor19Map.LAMPS[lamp];
      if ((Floor19Map.DEAD & 1 << lamp) != 0) {
         return;
      }
      s.blocksAt(0, 0, 0, 0);
      s.bone("edge" + lamp, "root", v(l[0], l[1], l[2]));
      int parts = 64;
      for (int i = 0; i < parts; i++) {
         double a = Math.PI * 2 * i / parts, b = Math.PI * 2 * (i + .8) / parts, m = (a + b) / 2, r = l[3];
         double x = l[0] + Math.cos(m) * r, z = l[2] + Math.sin(m) * r, y = Floor19Map.under(x, z);
         if (y == Floor19Map.NONE || z > 93 || Floor19Map.filled((int)Math.floor(x + .5), (int)Math.floor(z + .5)) || Math.abs(x) > 13.4 && z > 70) {
            continue;
         }
         // the first two lamps burn together for ever: no line where the other's light lies
         if (lamp < 2 && Math.hypot(x, z - Floor19Map.LAMPS[1 - lamp][2]) < Floor19Map.LAMPS[1 - lamp][3]) {
            continue;
         }
         s.bar(v(l[0] + Math.cos(a) * r, y + .035, l[2] + Math.sin(a) * r), v(l[0] + Math.cos(b) * r, y + .035, l[2] + Math.sin(b) * r), v(0, 1, 0), .02, .055, EDGE);
         if (i % 4 == 0) {
            s.bar(v(l[0] + Math.cos(a) * (r - .35), y + .03, l[2] + Math.sin(a) * (r - .35)), v(l[0] + Math.cos(a) * (r - .05), y + .03, l[2] + Math.sin(a) * (r - .05)), v(0, 1, 0), .02, .04, EDGE);
         }
      }
   }

   /** The bone everything small at this place of the runner belongs to, so that it is lit and left out by itself. */
   private static void stretch(SculptProps s, String kind, double z) {
      int n = (int)Math.clamp((92 - z) / 23, 0, 7);
      s.bone(kind + n, "root", v(0, 0, 80 - n * 23));
   }

   private static void dots(SculptProps s) {
      for (int z = -90; z <= 93; z += 3) {
         for (int e = -1; e <= 1; e += 2) {
            boolean narrow = Floor19Map.height(3 * e, z) == Floor19Map.NONE;
            double x = e * (narrow ? 2.2 : 3), y = Floor19Map.height(narrow ? 2 * e : 3 * e, z);
            s.blocksAt(0, 0, 0, 0);
            stretch(s, "dots", z);
            s.at(x, y, z, 0, 1);
            double k = narrow ? .6 : 1;
            s.disc(v(0, .35, 0), v(0, 1, 0), 4.4 * k, .7, 3, OLDBRASS);
            s.disc(v(0, .9, 0), v(0, 1, 0), 3 * k, 1.2, 3, AMBER);
         }
      }
      for (double[] p : Floor19Map.STONES) {
         Floor19Ward.nightLightAt(s, p[0], p[1], p[2]);
      }
   }

   // ---------------------------------------------------------------- the runner where nothing is left but the runner

   private static void ribbons(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int z = -40; z < 70; z++) {
         if (Floor19Map.piece(0, z) != Floor19Map.RIBBON) {
            continue;
         }
         stretch(s, "cord", z);
         double y = Floor19Map.height(0, z), next = Floor19Map.height(0, z - 1);
         for (int e = -1; e <= 1; e += 2) {
            s.bar(v(e * 2.52, y + .06, z + .55), v(e * 2.52, y + .06, z - .55), v(0, 1, 0), .16, .16, (z & 1) == 0 ? BRASS : OLDBRASS);
            // threads hang where the floor was torn away from it
            double low = .5 + .9 * hash(z, e, 5);
            s.bar(v(e * 2.5, y - .4, z), v(e * 2.52, y - 1 - low, z - .3 - low * .4), v(0, 0, 1), .5, .05, hash(z, e, 6) < .5 ? RED : CURTAIN2);
            if (z % 3 == 0) {
               s.disc(v(e * 2.54, y + .06, z), v(1, 0, 0), .17, .16, 4, GOLD);
               s.limb(v(e * 2.54, y - .05, z), v(e * 2.6, y - .75, z - .1), .1, GOLD);
            }
         }
         if (y != Math.floor(y) || next != y) {
            // cloth over the half steps
            s.box(-2.46, y + .005, z - .5, 2.46, y + .05, z + .5, RED);
            if (next != y) {
               double a = Math.min(y, next), b = Math.max(y, next);
               s.box(-2.46, a, z - .55, 2.46, b + .05, z - .47, CURTAIN2);
               s.limb(v(-2.5, a + .08, z - .5 + (next > y ? .08 : -.08)), v(2.5, a + .08, z - .5 + (next > y ? .08 : -.08)), .07, BRASS);
            }
         }
      }
      // the steps' under side: a dark board, so that the runner is no plain slab from below
      for (int z = -40; z < 70; z += 2) {
         if (Floor19Map.piece(0, z) == Floor19Map.RIBBON && Floor19Map.piece(0, z + 1) == Floor19Map.RIBBON) {
            stretch(s, "cord", z);
            double y = Math.ceil(Math.min(Floor19Map.height(0, z), Floor19Map.height(0, z + 1))) - 1;
            s.box(-2.3, y - .22, z - .3, 2.3, y, z + .3, OAK);
         }
      }
   }

   /** What flows to him: one tube at the lift's end, six before the doors. */
   private static void tubes(SculptProps s) {
      for (int t = 0; t < 6; t++) {
         int e = t % 2 == 0 ? 1 : -1, j = t / 2;
         double from = t == 0 ? 93 : 93 - t * 29;
         double[] last = null;
         for (double z = from; z >= -90.5; z -= 3) {
            double[] at = tube(e, j, z);
            s.blocksAt(0, 0, 0, 0);
            if (last != null) {
               stretch(s, "tube", z + 1.5);
               s.limb(last, at, .22, TUBE);
               if ((int)Math.round((from - z) / 3) % 2 == j % 2) {
                  s.limb(mix(last, at, .4), mix(last, at, .56), .3, BRASS);
               }
            }
            last = at;
         }
      }
      // bands of light, that the art sends north
      for (int part = 0; part < 3; part++) {
         double hi = part == 0 ? 92 : part == 1 ? 28 : -9, lo = part == 0 ? 40 : part == 1 ? 4 : -88;
         s.blocksAt(0, 0, 0, 0);
         s.bone("flow" + part, "root", v(0, 0, (hi + lo) / 2));
         for (int t = 0; t < 6; t++) {
            for (double z = hi - t * 1.3; z > lo + 8; z -= 8) {
               if (z > 93 - t * 29 || z < -46 && z > -58) {
                  continue;
               }
               boolean gap = false;
               for (double q = z; q > z - 9; q--) {
                  gap |= Floor19Map.piece(3, (int)Math.round(q)) == 0;
               }
               if (gap) {
                  continue;
               }
               double[] at = tube(t % 2 == 0 ? 1 : -1, t / 2, z);
               s.box(at[0] - .13, at[1] - .13, z - .55, at[0] + .13, at[1] + .14, z + .55, VIAL);
            }
         }
      }
   }

   private static double[] tube(int e, int j, double z) {
      int bz = (int)Math.floor(z + .5);
      double feet = Floor19Map.height(3 * e, bz);
      if (feet == Floor19Map.NONE || Floor19Map.piece(3 * e, bz) == Floor19Map.RIBBON) {
         return v(e * (2.72 + .06 * j), Floor19Map.height(0, bz) - .2 - .26 * j, z);
      }
      return v(e * (3.5 + .3 * j), feet + .11, z);
   }

   // ---------------------------------------------------------------- chairs

   private static void seats(SculptProps s) {
      for (int i = 0; i < Floor19Map.SEATS.length; i++) {
         double[] c = Floor19Map.SEATS[i];
         s.at(0, 0, 0, 0, 1);
         s.bone("seat" + i, "root", v(c[0] * 16, 0, c[2] * 16));
         // whoever sits here looks at a bed
         Floor19Ward.chair(s, c[0], c[1], c[2], c[3]);
      }
      // the first beds had many visitors
      double[][] more = {{6.2, 89, -70}, {6.4, 85.6, -105}, {-6.4, 91, 100}, {-6.2, 86.8, 70}, {-6.6, 83.4, 95}, {6.8, 73.6, -80}, {6, 58.6, -60}, {-5.2, 55, 60}};
      for (int i = 0; i < more.length; i++) {
         s.at(0, 0, 0, 0, 1);
         stretch(s, "chairs", more[i][1]);
         Floor19Ward.chair(s, more[i][0], 0, more[i][1], more[i][2]);
      }
   }

   // ---------------------------------------------------------------- half of the nurses' desk

   private static void half(SculptProps s, int side, double y, double r, double thick, double deep, Mat m) {
      for (int i = 0; i < 20; i++) {
         double a = Math.PI * (i / 20.0) - Math.PI / 2, b = Math.PI * ((i + 1) / 20.0) - Math.PI / 2;
         s.bar(v(side * Math.cos(a) * r, y, Math.sin(a) * r), v(side * Math.cos(b) * r, y, Math.sin(b) * r), v(0, 1, 0), deep, thick, m);
      }
   }

   private static void station(SculptProps s, int side) {
      s.at(side * 10, -2, 16, 0, 1);
      String bone = side < 0 ? "stationW" : "stationE";
      s.bone(bone, "root", v(side * 50, 0, 0));
      half(s, side, 4, 92.5, 3, 7, OAK);
      half(s, side, 21, 92.8, 4, 3, BRASS);
      half(s, side, 21.8, 61, 3, 3, OLDBRASS);
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * (i + .5) / 10 - Math.PI / 2, c = side * Math.cos(a), q = Math.sin(a);
         s.bar(v(c * 92.6, 7, q * 92.6), v(c * 92.6, 19, q * 92.6), v(-q, 0, c), 3, 2.4, OLDBRASS);
      }
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * (i + .5) / 6 - Math.PI / 2, x = side * Math.cos(a) * 78, z = Math.sin(a) * 78;
         switch ((i + (side > 0 ? 1 : 0)) % 3) {
            case 0 -> {
               s.box(x - 5, 24.2, z - 4, x + 5, 25.8, z + 4, ROYAL);
               s.box(x - 4.4, 25.8, z - 3.5, x + 4.6, 26.8, z + 3.5, BONE);
               s.limb(v(x + 6, 24.4, z), v(x + 9, 31, z + 2), .5, HAIR);
            }
            case 1 -> {
               for (int k = 0; k < 3; k++) {
                  s.disc(v(x + k * 3.4 - 3, 26 + k * .8, z + (k & 1) * 3), v(0, 1, 0), 1.4, 4 + k * 1.4, 4, k == 1 ? GLASSB : STEEL);
                  s.disc(v(x + k * 3.4 - 3, 29 + k * 1.5, z + (k & 1) * 3), v(0, 1, 0), .8, 1.4, 3, OLDBRASS);
               }
            }
            default -> {
               s.disc(v(x, 24.8, z), v(0, 1, 0), 3, 1, 5, OLDBRASS);
               s.limb(v(x, 25, z), v(x + .3, 32 + (i & 1) * 2, z), 1.5, BONE);
               s.limb(v(x + .3, 32.4 + (i & 1) * 2, z), v(x + .4, 35.4 + (i & 1) * 2, z), .9, CANDLE);
            }
         }
      }
      // where it broke: splintered planks, and bells torn off their post, still on their springs
      for (int e = -1; e <= 1; e += 2) {
         for (int i = 0; i < 7; i++) {
            double z = e * (64 + i * 4.4), y = 3 + 18 * hash(i, e + 3, side + 3);
            s.bar(v(0, y, z), v(side * -(4 + 9 * hash(i, e + 5, side + 5)), y + 3 * hash(i, 2, 9) - 1, z + 1), v(0, 1, 0), 3, 1.2, i % 2 == 0 ? OAK : SPRUCE);
         }
         double x = side * 24, z = e * 70;
         s.limb(v(x, 23, z), v(x, 80, z), 1.8, OAK);
         s.disc(v(x, 25, z), v(0, 1, 0), 2.6, 2, 5, OLDBRASS);
         s.disc(v(x, 81, z), v(0, 1, 0), 1.6, 2, 4, BRASS);
         s.limb(v(x, 74, z), v(x, 90, z - 6), .9, OLDBRASS);
         s.limb(v(x, 90, z - 6), v(x, 86, z - 12), .9, OLDBRASS);
         s.disc(v(x, 83, z - 12), v(0, 1, 0), 2, 2, 5, BRASS);
         s.disc(v(x, 80.8, z - 12), v(0, 1, 0), 3.2, 2.8, 6, BRASS);
         s.disc(v(x, 78.8, z - 12), v(0, 1, 0), 3.8, 1.2, 6, GOLD);
      }
   }

   // ---------------------------------------------------------------- floor 1's desk

   private static void desk(SculptProps s) {
      // as on floor 1, moved from (0, -42.5) to (0, -50.5)
      s.blocksAt(0, 0, -8, 0);
      s.bone("desk", "root", v(0, 0, -42));
      s.box(-4.5, 0, -43.45, 4.5, .92, -41.62, OAK);
      s.box(-4.5, .92, -43.6, 4.5, 1.05, -41.4, SPRUCE);
      s.box(-4.5, .86, -43.55, 4.5, .93, -41.46, BRASS);
      s.box(-4.5, 0, -43.5, 4.5, .14, -41.5, BLACK);
      for (int i = 0; i < 6; i++) {
         double x = -3.75 + i * 1.5;
         s.box(x - .58, .24, -41.66, x + .58, .78, -41.54, SPRUCE);
         s.box(x - .46, .32, -41.6, x + .46, .7, -41.49, OAK);
         s.box(x - .78, .14, -41.64, x - .7, .86, -41.47, OLDBRASS);
      }
      Mat paper = Floor19Shapes.PAPER, old = Floor19Shapes.OLDPAPER;
      s.bar(v(-2.62, 1.09, -42.5), v(-2.02, 1.14, -42.44), v(0, 0, 1), .8, .06, paper);
      s.bar(v(-2.02, 1.14, -42.44), v(-1.42, 1.09, -42.38), v(0, 0, 1), .8, .06, paper);
      s.box(-2.72, 1.05, -42.92, -1.34, 1.08, -41.98, LEATHER);
      for (int i = 0; i < 6; i++) {
         s.bar(v(-2.55, 1.135, -42.8 + i * .11), v(-2.1, 1.17, -42.76 + i * .11), v(0, 0, 1), .02, .012, Floor19Shapes.INK);
      }
      s.bar(v(-1.1, 1.08, -42.5), v(-.8, 1.1, -42.1), v(0, 1, 0), .03, .03, SPRUCE);
      s.disc(v(2.2, 1.08, -42.5), v(0, 1, 0), .16, .06, 6, IRON);
      s.limb(v(2.2, 1.05, -42.5), v(2.2, 1.6, -42.5), .025, STEEL);
      for (int i = 0; i < 6; i++) {
         s.bar(v(2.02, 1.14 + i * .05, -42.6 + .03 * i), v(2.4, 1.15 + i * .05, -42.42 - .02 * i), v(0, 0, 1), .22, .015, i % 2 == 0 ? old : paper);
      }
      s.bone("tower", "root", v(-11, 3, -40));
      for (double x : new double[] {5, 11.5, 18}) {
         s.box(-x - .5, 0, -40.62, -x + .5, 6.4, -40.3, OAK);
         for (int k = -1; k <= 1; k++) {
            s.box(-x + k * .27 - .07, .9, -40.34, -x + k * .27 + .07, 5.5, -40.22, SPRUCE);
         }
         s.box(-x - .6, 0, -40.6, -x + .6, .7, -40.2, BLACK);
         s.box(-x - .62, 5.7, -40.6, -x + .62, 6.15, -40.16, BRASS);
         s.disc(v(-x, 7.95, -41), v(0, 1, 0), .34, .3, 7, OLDBRASS);
         s.disc(v(-x, 8.35, -41), v(0, 1, 0), .26, .7, 7, Floor19Shapes.MILK);
         s.disc(v(-x, 8.8, -41), v(0, 1, 0), .34, .16, 7, BRASS);
         s.limb(v(-x, 8.8, -41), v(-x, 9.2, -41), .09, GOLD);
      }
      s.box(-18.7, 6.35, -40.66, -4.3, 6.7, -40.05, SPRUCE);
      s.box(-18.8, 6.7, -40.7, -4.2, 6.92, -39.86, OLDBRASS);
      for (double x : new double[] {8.25, 14.75}) {
         s.box(-x - 2.3, 1.1, -40.56, -x + 2.3, 5.3, -40.44, SPRUCE);
         s.box(-x - 2, 1.4, -40.5, -x + 2, 5, -40.38, OAK);
         s.bar(v(-x - .5, 2.1, -40.36), v(-x + .1, 3.2, -40.36), v(1, 0, 0), .5, .14, OLDBRASS);
         for (int k = 0; k < 4; k++) {
            s.bar(v(-x - .15 + k * .2, 3 + .05 * k, -40.35), v(-x - .1 + k * .24, 3.75 - .08 * Math.abs(k - 1), -40.33), v(1, 0, 0), .16, .14, OLDBRASS);
         }
         s.bar(v(-x + .15, 3.4, -40.27), v(-x + .4, 4.6, -40.27), v(1, 0, 0), .75, .06, BRASS);
      }
      // the lamp over the bell hangs on its long arm; there is only one tower left to carry it
      s.bone("arm", "root", v(-4.6, 6.3, -42.6));
      s.bar(v(-4.6, 6.3, -42.6), v(-2.2, 6.6, -42.3), v(0, 1, 0), .14, .14, OLDBRASS);
      s.bar(v(-2.2, 6.6, -42.3), v(-.1, 5.1, -42), v(0, 1, 0), .11, .11, BRASS);
      s.disc(v(-2.2, 6.6, -42.3), v(0, 0, 1), .2, .24, 6, GOLD);
      s.bone("lamp" + Floor19Map.BELL_LAMP, "arm", v(0, 5.1, -42));
      s.limb(v(-.1, 5.15, -42), v(0, 4.55, -42), .1, BRASS);
      s.disc(v(0, 4.5, -42), v(0, 1, 0), .24, .18, 8, BRASS);
      s.disc(v(0, 4.3, -42), v(0, 1, 0), .46, .24, 9, Floor19Shapes.GREENSHADE);
      s.disc(v(0, 4.08, -42), v(0, 1, 0), .68, .22, 10, Floor19Shapes.GREENSHADE);
      s.ring(v(0, 3.94, -42), v(0, 1, 0), .7, .06, .08, 14, GOLD, 0);
      s.disc(v(0, 3.98, -42), v(0, 1, 0), .34, .16, 7, Floor19Shapes.MILK);
      s.limb(v(.42, 3.95, -42), v(.42, 3.4, -42), .02, GOLD);
      s.disc(v(.42, 3.38, -42), v(0, 1, 0), .05, .08, 4, GOLD);
   }

   // ---------------------------------------------------------------- the wire

   private static void wire(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 1; i < POSTS.length; i++) {
         double z = POSTS[i];
         boolean end = i == POSTS.length - 1;
         s.bone("gallows" + i, "root", v(3.1, 0, z));
         if (!end) {
            s.disc(v(3.1, .05, z), v(0, 1, 0), .24, .1, 5, OLDBRASS);
            s.limb(v(3.1, 0, z), v(3.1, 2.86, z), .09, BRASS);
            s.disc(v(3.1, 2.9, z), v(0, 1, 0), .11, .12, 4, GOLD);
            s.limb(v(3.1, 2.76, z), v(0, 2.76, z), .07, BRASS);
            s.bar(v(3.1, 2.2, z), v(2.5, 2.76, z), v(0, 0, 1), .05, .05, OLDBRASS);
            s.limb(v(0, 2.8, z), v(0, 2.52, z), .05, BRASS);
         }
         s.ring(v(0, 2.4, z), v(0, 0, 1), end ? .3 : .12, end ? .12 : .035, end ? .2 : .06, end ? 12 : 8, GOLD, 0);
      }
      // from the plinth of the bell up to where it can run straight
      s.bone("wireup", "root", v(0, 1.3, -50.6));
      s.limb(v(0, 1.25, -50.62), v(0, 1.8, -50.8), .1, WIRE);
      s.limb(v(0, 1.8, -50.8), v(0, 2.4, POSTS[0]), .1, WIRE);
      s.disc(v(0, 1.8, -50.8), v(1, 0, 0), .13, .1, 5, GOLD);
      for (int i = 0; i + 1 < POSTS.length; i++) {
         double a = POSTS[i], b = POSTS[i + 1], m = (a + b) / 2;
         s.bone("wireA" + i, "root", v(0, 2.4, a));
         s.limb(v(0, 2.4, a + .02), v(0, 2.4, m - .02), .075, WIRE);
         s.bone("wireB" + i, "root", v(0, 2.4, b));
         s.limb(v(0, 2.4, m + .02), v(0, 2.4, b - .02), .07, WIRE);
      }
      s.bone("spark", "root", v(0, 2.4, -91));
      s.disc(v(0, 2.4, -91), v(0, 0, 1), .16, .3, 4, Floor19Shapes.MILK);
      s.limb(v(0, 2.4, -91.9), v(0, 2.4, -90.4), .1, Floor19Shapes.MILK);
      s.limb(v(0, 2.4, -93), v(0, 2.4, -91.6), .09, FOOT);
   }

   // ---------------------------------------------------------------- the red curtain

   private static void front(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("foot", "root", v(0, 0, -91.7));
      s.box(-9.2, .02, -91.75, 9.2, .2, -91.6, FOOT);
      s.box(-8.6, .01, -91.4, 8.6, .03, -90.5, mat(GLOW, .8, 0, 0x8A5A34));
      for (int e = -1; e <= 1; e += 2) {
         for (int i = 0; i < FOLDS; i++) {
            // counted from the middle outwards
            double x = e * (.55 + i * 1.08), high = Math.abs(x) >= 9.4 ? 13.2 : 13 + Math.sqrt(Math.max(0, 9.5 * 9.5 - x * x)), z = -90.95 + (i & 1) * .26;
            s.bone("fold" + (e < 0 ? "W" : "E") + i, "root", v(x, high, z));
            s.bar(v(x, high + .2, z), v(x, .32, z), v(1, 0, 0), 1.16, .3, (i & 1) == 0 ? CURTAIN : CURTAIN2);
            s.bar(v(x - .3, high, z + .18), v(x - .26, .4, z + .22), v(1, 0, 0), .36, .2, (i & 1) == 0 ? CURTAIN2 : CURTAIN);
            s.bar(v(x + .34, high, z + .16), v(x + .36, .4, z + .16), v(1, 0, 0), .24, .16, CURTAIN);
            // hem and tassels in dull gold
            s.box(x - .58, .32, z - .2, x + .58, .62, z + .34, GOLD);
            s.box(x - .58, .9, z - .19, x + .58, 1, z + .3, OLDBRASS);
            for (int k = -1; k <= 1; k++) {
               s.limb(v(x + k * .36, .34, z + .1), v(x + k * .36, .12, z + .1), .1, GOLD);
            }
            s.ring(v(x, high + .25, z), v(1, 0, 0), .16, .05, .06, 6, BRASS, 0);
         }
      }
      // the rod is bent to the arch
      s.bone("rod", "root", v(0, 13, -90.7));
      for (int i = 0; i < 18; i++) {
         double a = Math.PI * i / 18, b = Math.PI * (i + 1) / 18;
         s.bar(v(Math.cos(a) * 9.75, 13 + Math.sin(a) * 9.75, -90.75), v(Math.cos(b) * 9.75, 13 + Math.sin(b) * 9.75, -90.75), v(0, 0, 1), .3, .3, i % 2 == 0 ? BRASS : OLDBRASS);
         if (i % 3 == 1) {
            s.disc(v(Math.cos(a) * 10.4, 13 + Math.sin(a) * 10.4, -90.6), v(0, 0, 1), .34, .4, 6, GOLD);
         }
      }
      for (int e = -1; e <= 1; e += 2) {
         s.limb(v(e * 9.75, .6, -90.7), v(e * 9.75, 13, -90.7), .3, BRASS);
         // fluted shafts on the towers' feet, with capitals of folded linen
         for (int k = -1; k <= 1; k++) {
            s.limb(v(e * 14 + k * .8, 1, -90.4), v(e * 14 + k * .8, 21, -90.4), .5, k == 0 ? PALE : BLACK);
         }
         s.box(e * 14 - 1.6, 0, -90.6, e * 14 + 1.6, 1.2, -89.9, PALE);
         s.box(e * 14 - 1.7, 21, -90.6, e * 14 + 1.7, 22.2, -89.8, PALE);
         for (int k = -2; k <= 2; k++) {
            s.bar(v(e * 14 + k * .55, 22.2, -90.2), v(e * 14 + k * .8, 24.4 - Math.abs(k) * .3, -90), v(1, 0, 0), .6, .5, k % 2 == 0 ? PALE : TUFF);
         }
      }
      // over it, where a church has its rose: a closed eye under a crown
      s.bone("eye", "root", v(0, 28, -91.2));
      s.ring(v(0, 28, -91.35), v(0, 0, 1), 3.6, .5, .5, 24, GOLD, 0);
      for (int i = 0; i < 10; i++) {
         double a = -2.6 + i * .52, b = a + .52;
         s.bar(v(a, 27.9 - .9 * Math.cos(a / 2.7 * 1.5), -91.2), v(b, 27.9 - .9 * Math.cos(b / 2.7 * 1.5), -91.2), v(0, 0, 1), .4, .34, GOLD);
         double m = (a + b) / 2, y = 27.8 - .9 * Math.cos(m / 2.7 * 1.5);
         s.bar(v(m, y, -91.2), v(m * 1.22, y - .8 + Math.abs(m) * .12, -91.1), v(1, 0, 0), .16, .16, BRASS);
         s.bar(v(a, 27.9 + 1.1 * Math.cos(a / 2.7 * 1.5), -91.25), v(b, 27.9 + 1.1 * Math.cos(b / 2.7 * 1.5), -91.25), v(0, 0, 1), .26, .24, OLDBRASS);
      }
      for (int i = 0; i < 5; i++) {
         double x = (i - 2) * .75;
         s.shard(v(x, 29.6, -91.2), v(x * 1.35, 31 - Math.abs(i - 2) * .3, -91.2), .34, GOLD);
      }
      s.box(-1.9, 29.3, -91.35, 1.9, 29.7, -91.05, GOLD);
   }

   // ---------------------------------------------------------------- the lobby's doors, twice, and the car

   private static void lobby(SculptProps s, int north) {
      // north is -1 for the copy: everything turned half round
      double turn = north < 0 ? 180 : 0;
      String bone = north < 0 ? "lobbyN" : "lobbyS";
      s.blocksAt(0, 0, 0, 0);
      s.bone(bone, "root", v(0, 4, north * 97));
      for (int e = -1; e <= 1; e += 2) {
         s.at(north * e * 4.6, 0, north * 94.8, turn + e * -80, 1);
         double a = e < 0 ? 0 : -70, b = e < 0 ? 70 : 0;
         s.box(a, .6, -2, b, 142, 2, OAK);
         for (int row = 0; row < 7; row++) {
            for (int col = 0; col < 3; col++) {
               double x = a + 6 + col * 20.4, y = 8 + row * 18.6;
               if (row == 4 && col == 1) {
                  s.ring(v(x + 9, y + 8, 0), v(0, 0, 1), 7.6, 1.6, 6, 14, BRASS, 0);
                  s.disc(v(x + 9, y + 8, 0), v(0, 0, 1), 6.4, 4.6, 7, GLASSB);
                  continue;
               }
               s.box(x, y, -3.4, x + 18, y + 16.4, 3.4, LEATHER);
               s.box(x + 1.6, y + 1.6, -4.4, x + 16.4, y + 14.8, 4.4, LEATHER);
               s.box(x + 8.4, y + 7.6, -5, x + 9.8, y + 9, 5, BRASS);
            }
         }
         s.box(a - .4, 4, -3, a + 1.6, 140, 3, OLDBRASS);
         s.box(b - 1.6, 4, -3, b + .4, 140, 3, OLDBRASS);
      }
      // the same red cloth, tied open
      s.at(0, 0, north * 93.2, turn, 1);
      for (int e = -1; e <= 1; e += 2) {
         for (int i = 0; i < 4; i++) {
            double x = e * (74 + i * 6), in = e * (66 - i * 5);
            s.bar(v(in, 156, i % 2), v(e * (76 + i * 2.6), 74, 2 + i % 2), v(1, 0, 0), 9, 3, i % 2 == 0 ? CURTAIN : CURTAIN2);
            s.bar(v(e * (76 + i * 2.6), 78, 2 + i % 2), v(x, 3, 1 + i % 2), v(1, 0, 0), 7, 3, i % 2 == 0 ? CURTAIN2 : CURTAIN);
            s.box(x - 3.6, 2, -.6, x + 3.6, 6, 4, GOLD);
         }
         s.limb(v(e * 72, 76, 4), v(e * 90, 80, 3), 3, GOLD);
         s.limb(v(e * 73, 74, 5), v(e * 72, 58, 5), 2.4, GOLD);
      }
      s.limb(v(-98, 158, 1), v(98, 158, 1), 3, BRASS);
      s.disc(v(-100, 158, 1), v(1, 0, 0), 3.4, 5, 6, GOLD);
      s.disc(v(100, 158, 1), v(1, 0, 0), 3.4, 5, 6, GOLD);
   }

   /** The lift's car a second time, copied from {@code SculptProps.car}: its gate open towards whoever comes through the curtain. */
   private static void car(SculptProps s) {
      s.blocksAt(0, 0, -102, 180);
      s.bone("car", "root", v(0, 2, 0));
      s.disc(v(0, .04, 0), v(0, 1, 0), 3.3, .1, 10, OLDBRASS);
      s.disc(v(0, .07, 0), v(0, 1, 0), 2.5, .1, 8, BRASS);
      s.ring(v(0, .12, 0), v(0, 1, 0), 3.2, .14, .24, 24, BRASS, 0);
      s.ring(v(0, 1.1, 0), v(0, 1, 0), 3.2, .1, .1, 24, BRASS, 0);
      s.ring(v(0, 3.3, 0), v(0, 1, 0), 3.2, .16, .3, 24, OLDBRASS, 0);
      for (int i = 0; i < 24; i++) {
         double a = Math.PI * 2 * (i + .5) / 24, x = Math.cos(a) * 3.2, z = Math.sin(a) * 3.2;
         if (z < -2.6) {
            continue;
         }
         s.limb(v(x, .1, z), v(x, 3.3, z), i % 6 == 2 ? .22 : .08, i % 6 == 2 ? BRASS : IRON);
      }
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8;
         s.limb(v(Math.cos(a) * 3.2, 3.35, Math.sin(a) * 3.2), v(0, 4.5, 0), .16, i % 2 == 0 ? BRASS : OLDBRASS);
      }
      s.disc(v(0, 4.5, 0), v(0, 1, 0), .7, .5, 6, BRASS);
      s.disc(v(0, 3.6, 0), v(0, 1, 0), .5, .5, 6, LAMP);
      s.limb(v(0, 3.8, 0), v(0, 4.4, 0), .1, IRON);
      for (int i = 0; i < 12; i++) {
         s.bar(v(0, 4.8 + i * .7, 0), v(0, 5.4 + i * .7, 0), (i & 1) == 0 ? v(1, 0, 0) : v(0, 0, 1), .3, .1, IRON);
      }
      // the dial on its stand, towards the gate as in the real one
      s.blocksAt(0, 0, -102 + 0, 180);
      s.disc(v(0, .15, 2.4), v(0, 1, 0), .5, .2, 6, OLDBRASS);
      s.limb(v(0, .2, 2.4), v(0, 1.15, 2.4), .22, BRASS);
      double[] n = norm(v(0, .55, -1));
      s.disc(v(0, 1.4, 2.4), n, .55, .14, 8, OLDBRASS);
      s.disc(v(0, 1.42, 2.34), n, .42, .14, 8, BLACK);
      s.disc(v(0, 1.44, 2.3), n, .13, .2, 5, CORE);
      for (int i = 0; i < 20; i++) {
         double a = Math.PI * 2 * i / 20;
         double[] c = v(Math.sin(a) * .47, 1.42 + Math.cos(a) * .41, 2.31 + Math.cos(a) * .23);
         s.box(c[0] - .025, c[1] - .025, c[2] - .05, c[0] + .025, c[1] + .025, c[2], GOLD);
      }
   }

   // ---------------------------------------------------------------- what the other floors have lost

   /** One thing, in sixteenths about its own place, its bone already begun. */
   private static void thing(SculptProps s, int floor, String bone) {
      switch (floor) {
         case 1 -> {
            s.box(-20, 8, -5, 20, 9.6, 5, OAK);
            for (int i = 0; i < 9; i++) {
               s.box(-18.6 + i * 4.5, 10, -6, -17.2 + i * 4.5, 22, -5, SPRUCE);
            }
            s.box(-20, 21.6, -6.4, 20, 23.6, -4.8, OAK);
            for (int e = -1; e <= 1; e += 2) {
               s.limb(v(e * 17, 0, 4), v(e * 17, 9, 4), 1.6, OLDBRASS);
               s.limb(v(e * 17, 0, -5), v(e * 17, 23, -5.4), 1.6, OLDBRASS);
            }
            // one still sits on it, fallen in on himself
            s.bar(v(6, 10, 0), v(6.6, 22, 1.6), v(1, 0, 0), 9, 6, COAT);
            s.bar(v(6.6, 20.6, 1), v(7.2, 24, 2.4), v(1, 0, 0), 11, 5.6, HOOD);
            s.box(5, 23, 2, 10, 28.4, 7, BONE);
            s.disc(v(7.4, 28.4, 4.4), v(.2, 1, .2), 5, 1, 6, HOOD);
            s.disc(v(7.6, 29.8, 4.4), v(.2, 1, .2), 3, 2.6, 5, HOOD);
            for (int e = -1; e <= 1; e += 2) {
               s.limb(v(6.4 + e * 2.4, 11, 2), v(6.4 + e * 2.8, 10.6, 9), 3.4, COAT);
               s.limb(v(6.4 + e * 2.8, 10.6, 8.4), v(6.4 + e * 3, 1, 9), 2.8, COAT);
               s.limb(v(6.6 + e * 5, 21, 2), v(6.6 + e * 3, 13, 7.4), 2.4, COAT);
            }
            s.limb(v(5, 22, 7), v(4.6, 18, 7.6), .3, BONE);
            s.box(2.8, 13.6, 7.2, 6, 18, 7.8, TAGGREEN);
         }
         case 3 -> {
            // an arm of steel laid in a cradle, no tool at its end
            s.box(-22, 0, -6, 22, 2.4, 6, OAK);
            for (int e = -1; e <= 1; e += 2) {
               s.bar(v(e * 14, 2, -5), v(e * 14, 9, -2), v(1, 0, 0), 3, 1.4, SPRUCE);
               s.bar(v(e * 14, 2, 5), v(e * 14, 9, 2), v(1, 0, 0), 3, 1.4, SPRUCE);
               s.bar(v(e * 14, 9.6, -4), v(e * 14, 9.6, 4), v(1, 0, 0), 3.4, .8, LEATHER);
            }
            s.limb(v(-24, 13, 0), v(-6, 12, 0), 5, STEEL);
            s.limb(v(-22, 15.6, 0), v(-8, 14.8, 0), 1.4, BRASS);
            s.disc(v(-5, 12, 0), v(0, 0, 1), 4.4, 6, 7, IRON);
            s.disc(v(-5, 12, 0), v(0, 0, 1), 2, 7.4, 5, BRASS);
            s.limb(v(-4, 12, 0), v(14, 13, 0), 3.8, STEEL);
            s.limb(v(-2, 9.6, 0), v(12, 10.8, 0), 1.2, IRON);
            s.disc(v(15, 13, 0), v(0, 0, 1), 3.2, 4.6, 6, IRON);
            s.limb(v(16, 13, 0), v(23, 12, 0), 2.6, STEEL);
            s.ring(v(23.6, 12, 0), v(1, 0, 0), 2.2, .9, 1.4, 9, BRASS, 0);
         }
         case 4 -> {
            // a bar of the great cage, bent like a leaf
            double[] last = v(-3, -26, 0);
            for (int e = -1; e <= 1; e += 2) {
               last = v(0, -22, 0);
               for (int i = 1; i <= 7; i++) {
                  double t = i / 7.0;
                  double[] to = v(e * 8 * Math.sin(Math.PI * t), -22 + 46 * t, 3 * Math.sin(Math.PI * t));
                  s.limb(last, to, 3 - t, i % 2 == 0 ? IRON : OLDBRASS);
                  last = to;
               }
            }
            s.limb(v(0, -44, 0), v(0, -21, 0), 3.4, IRON);
            s.disc(v(0, -22, 0), v(0, 1, 0), 3.4, 2.4, 6, BRASS);
            s.disc(v(0, -34, 0), v(0, 1, 0), 2.8, 2, 6, OLDBRASS);
            s.shard(v(0, 23, 0), v(0, 34, 0), 3, BRASS);
            s.limb(v(0, -20, 0), v(0, 20, 1.6), 1, OLDBRASS);
            s.disc(v(0, -45, 0), v(.4, 1, 0), 2.2, 1.6, 5, ROCKM);
         }
         case 5 -> {
            // a drawer of the mortuary, pulled out and empty
            s.box(-10, 0, -22, 10, 1.4, 20, STEEL);
            s.box(-10.6, 0, -22, -9.4, 6, 20, STEEL);
            s.box(9.4, 0, -22, 10.6, 6, 20, STEEL);
            s.box(-10.6, 0, -22.6, 10.6, 6, -21.4, STEEL);
            s.box(-13, -3, 20, 13, 14, 23, OAK);
            s.box(-11.6, -1.6, 23, 11.6, 12.6, 23.8, SPRUCE);
            s.ring(v(0, 4, 25.4), v(0, .4, 1), 3.4, .9, .9, 10, BRASS, 0);
            s.box(-4, 5.8, 23.6, 4, 8, 25, BRASS);
            s.box(-3, 9.6, 23.6, 3, 11.6, 24.4, BONE);
            s.bar(v(-6, 1.8, -10), v(5, 2, 12), v(1, 0, 0), 9, .8, LINEN);
            s.bar(v(6, 2, 10), v(12, -7, 14), v(0, 0, 1), 8, .8, LINEN);
         }
         case 6 -> {
            s.disc(v(0, -12, 0), v(0, 1, 0), 9, 3, 8, BRASS);
            s.disc(v(0, 20, 0), v(0, 1, 0), 9, 3, 8, BRASS);
            for (int i = 0; i < 8; i++) {
               double a = Math.PI * 2 * i / 8;
               s.limb(v(Math.cos(a) * 8, -11, Math.sin(a) * 8), v(Math.cos(a) * 8, 19, Math.sin(a) * 8), i % 2 == 0 ? 1.2 : .8, i % 2 == 0 ? OLDBRASS : BRASS);
            }
            s.disc(v(0, -4, 0), v(0, 1, 0), 6.8, 13, 8, FLUIDP);
            s.disc(v(0, 4, 0), v(0, 1, 0), 7, 2.4, 8, IRON);
            s.disc(v(0, 6, 0), v(0, 1, 0), 5, 1.6, 7, STEEL);
            s.limb(v(0, 6, 0), v(0, 33, 0), 2.6, STEEL);
            s.disc(v(0, 34, 0), v(0, 0, 1), 3.6, 2.6, 7, BRASS);
            s.tube(v(8, -10, 0), v(20, -16, 6), 4, 1.8, TUBE);
         }
         case 7 -> {
            s.ring(v(0, 8, 0), v(1, 0, .2), 20, 2.6, 2.6, 20, OAK, 0);
            s.ring(v(0, 8, 0), v(1, 0, .2), 21.6, .9, 3, 20, IRON, 0);
            double[] ax = norm(v(1, 0, .2)), u = norm(cross(v(0, 1, 0), ax));
            for (int i = 0; i < 10; i++) {
               double a = Math.PI * 2 * (i + .5) / 10;
               s.limb(v(u[0] * Math.cos(a) * 3, 8 + Math.sin(a) * 3, u[2] * Math.cos(a) * 3), v(u[0] * Math.cos(a) * 19, 8 + Math.sin(a) * 19, u[2] * Math.cos(a) * 19), 1.7, SPRUCE);
            }
            s.disc(v(0, 8, 0), ax, 4.4, 5, 8, OAK);
            s.disc(v(0, 8, 0), ax, 2.4, 8, 6, OLDBRASS);
            s.disc(v(0, 8, 0), ax, 1.2, 9.4, 4, GOLD);
         }
         case 8 -> {
            // a long bed of earth, one flower on it, and it looks where everything goes
            s.box(-9, 0, -24, 9, 6, 24, OAK);
            for (int e = -1; e <= 1; e += 2) {
               s.box(e * 9 - .9, -.6, -24.8, e * 9 + .9, 7.4, 24.8, SPRUCE);
               s.box(-9.8, -.6, e * 24 - .9, 9.8, 7.4, e * 24 + .9, SPRUCE);
            }
            for (int i = 0; i < 12; i++) {
               double x = (hash(i, 91, 1) - .5) * 14, z = -20 + i * 3.6;
               s.bar(v(x - 3, 6.6, z), v(x + 3, 7.4, z + 1), v(0, 1, 0), 2.4, 5, EARTH);
            }
            for (int i = 0; i < 4; i++) {
               s.limb(v(-6 + i * 4, -.4, -18 + i * 11), v(-7 + i * 4.6, -9 - 5 * hash(i, 92, 1), -20 + i * 11), .8, LEATHER);
            }
            s.limb(v(1, 7, -8), v(.4, 21, -10), .7, Floor19Ward.LEAF);
            s.bar(v(.8, 12, -8.6), v(4.6, 15, -7), v(0, 0, 1), 2, .4, Floor19Ward.LEAF);
            for (int i = 0; i < 7; i++) {
               double a = Math.PI * 2 * i / 7;
               s.bar(v(.4 + Math.cos(a) * .8, 21.6 + Math.sin(a) * .8, -10.6), v(.4 + Math.cos(a) * 4, 21.6 + Math.sin(a) * 4, -11.6), v(-Math.sin(a), Math.cos(a), 0), 2, .5, WHITEFLOWER);
            }
            s.disc(v(.4, 21.6, -11.2), v(0, 0, 1), 1.2, .9, 4, GOLD);
         }
         case 9 -> {
            s.box(-22, 8, -4, 22, 9.8, 5, OAK);
            s.bar(v(0, 9, -5), v(0, 24, -7), v(1, 0, 0), 43, 1.6, OAK);
            s.box(-22, 23.4, -8.4, 22, 25.4, -5.6, SPRUCE);
            for (int e = -1; e <= 1; e += 2) {
               s.box(e * 22 - 1.2, 0, -7.6, e * 22 + 1.2, 26, 6, SPRUCE);
               s.disc(v(e * 22, 26, -3), v(1, 0, 0), 3.4, 2.8, 6, SPRUCE);
            }
            // the root goes in from below and has come into leaf
            double[][] root = {{-8, -16, 6}, {-5, -4, 3}, {-2, 6, 0}, {1, 14, 2}, {-1, 24, 3}, {4, 34, 1}};
            for (int i = 1; i < root.length; i++) {
               s.limb(root[i - 1], root[i], 4.4 - i * .55, LEATHER);
            }
            s.limb(root[3], v(11, 21, 5), 1.6, LEATHER);
            s.limb(root[4], v(-9, 32, 5), 1.4, LEATHER);
            for (int i = 0; i < 12; i++) {
               double[] at = i < 5 ? v(4, 34, 1) : i < 9 ? v(11, 21, 5) : v(-9, 32, 5);
               double a = i * 2.4;
               s.bar(at, v(at[0] + Math.cos(a) * 5, at[1] + 1.5 * Math.sin(a * 1.7) + 1, at[2] + Math.sin(a) * 5), v(0, 1, .2), .5, 3, LEAFRED);
            }
         }
         case 10 -> {
            // the operating lamp hangs from nothing and is lit
            s.limb(v(0, 14, 0), v(0, 40, 0), 2.2, STEEL);
            s.disc(v(0, 41, 0), v(0, 1, 0), 5, 2, 7, IRON);
            s.disc(v(0, 14, 0), v(1, 0, 0), 3, 5, 6, IRON);
            s.disc(v(0, 8, 0), v(.1, 1, .2), 15, 3, 10, STEEL);
            s.disc(v(0, 10, 0), v(.1, 1, .2), 11, 3, 9, IRON);
            s.ring(v(0, 7, 0), v(.1, 1, .2), 15.4, 1.6, 2.4, 20, STEEL, 0);
            for (int i = 0; i < 7; i++) {
               double a = Math.PI * 2 * i / 6, r = i == 6 ? 0 : 9.4;
               double x = Math.cos(a) * r, z = Math.sin(a) * r;
               s.disc(v(x, 6 - x * .1 - z * .2, z), v(.1, 1, .2), 3.4, 1.4, 6, SURGICAL);
            }
            s.limb(v(14, 7, 0), v(22, 1, 0), 1.2, STEEL);
         }
         case 11 -> {
            // the hollow of a person in the ice, and nobody in it
            for (int e = -1; e <= 1; e += 2) {
               s.box(e * 10.6 - 3.6, -8, -7, e * 10.6 + 3.6, 34, 7, ICE);
               s.bar(v(e * 5, 17, 3), v(e * 8, 27, 3), v(1, 0, 0), 5.4, 8, ICE);
               s.bar(v(e * 14, 30, -2), v(e * 9, 38, 1), v(0, 0, 1), 9, 5, PALECRY);
            }
            s.box(-9, 28, -7, 9, 35, 7, ICE);
            s.box(-9, -9, -7, 9, -3, 7, ICE);
            s.box(-8, -4, -7, 8, 29, -4.6, ICE);
            Mat dark = mat(CLOTH, 0, 0, 0x1A3040, 0x162938);
            s.box(-2.6, 20.6, -4.8, 2.6, 27, -4, dark);
            s.box(-5, 7, -4.8, 5, 20, -4.1, dark);
            for (int e = -1; e <= 1; e += 2) {
               s.bar(v(e * 5.4, 19, -4.4), v(e * 6.4, 6, -4.4), v(1, 0, 0), 2.4, .7, dark);
               s.bar(v(e * 2.4, 8, -4.4), v(e * 2.6, -3, -4.4), v(1, 0, 0), 3.6, .7, dark);
            }
            for (int i = 0; i < 5; i++) {
               s.shard(v(-10 + i * 5, -8, 0), v(-11 + i * 5.4, -16 - 7 * hash(i, 93, 1), 1), 2.4, ICE);
            }
         }
         case 12 -> {
            s.disc(v(0, 1, 0), v(0, 1, 0), 6, 2, 8, BRASS);
            s.disc(v(0, 3, 0), v(0, 1, 0), 4.6, 2, 7, OLDBRASS);
            s.disc(v(0, 10, 0), v(0, 1, 0), 3.2, 10, 6, NURSE);
            for (int i = 0; i < 6; i++) {
               double a = Math.PI * 2 * i / 6;
               s.limb(v(Math.cos(a) * 4.8, 4, Math.sin(a) * 4.8), v(Math.cos(a) * 4.8, 17, Math.sin(a) * 4.8), .8, BRASS);
            }
            s.disc(v(0, 17.6, 0), v(0, 1, 0), 5.8, 1.6, 8, BRASS);
            s.disc(v(0, 19.6, 0), v(0, 1, 0), 4, 2.6, 7, OLDBRASS);
            s.disc(v(0, 22, 0), v(0, 1, 0), 1.8, 2.4, 5, GOLD);
            s.ring(v(0, 28, 0), v(0, 0, 1), 6, 1, 1, 14, BRASS, 0);
            s.bar(v(4, 24, 1), v(9, 12, 3), v(0, 0, 1), 3, .5, LINEN);
         }
         case 13 -> {
            // a rib as long as a boat, sawn off
            double[] last = v(-24, -14, 0);
            for (int i = 1; i <= 9; i++) {
               double a = Math.PI * (.06 + .1 * i);
               double[] to = v(-Math.cos(a) * 25, Math.sin(a) * 30 - 18, 0);
               s.bar(last, to, v(0, 0, 1), 7 - i * .2, 5 - i * .16, i % 3 == 0 ? BANDAGE : BONE);
               last = to;
            }
            double[] end = last;
            s.disc(end, v(.5, -1, 0), 3.6, 1.4, 6, mat(CLOTH, 0, 0, 0x8A6E58, 0x7B6250));
            s.disc(end, v(.5, -1, 0), 2, 1.8, 5, LEATHER);
            for (int i = 0; i < 4; i++) {
               s.bar(v(end[0] - 3.4, end[1] + 3 + i * 1.6, 2.6), v(end[0] + 3, end[1] + 4 + i * 1.6, 2.6), v(0, 1, 0), .4, .5, LEATHER);
            }
            s.limb(v(-24, -14, 0), v(-25, -20, 1), 6.4, BONE);
         }
         case 14 -> {
            for (int i = 0; i < 5; i++) {
               double x = (i % 3) * 11 - 11, y = i / 3 * 11 + 2 * hash(i, 94, 1), z = 3 * hash(i, 94, 2);
               s.box(x, y, z, x + 10, y + 10, z + 1.8, BLACK);
               s.box(x + .5, y + .5, z + 1.6, x + 9.5, y + 9.5, z + 2.1, HOLLOWED);
            }
            // a name, broken off in the middle
            for (int i = 0; i < 6; i++) {
               s.box(-9.6 + i * 1.5, 4.4, 4.4, -9 + i * 1.5, 6.4 + (i * 7 % 3) * .5, 4.9, NAME);
            }
            s.bar(v(-9.8, 3.6, 4.6), v(-1.2, 3.6, 4.6), v(0, 1, 0), .3, .4, NAME);
            s.shard(v(12, 14, 1), v(17, 19, 2), 3, BLACK);
            s.shard(v(-14, 12, 1), v(-18, 16, 0), 2.4, BLACK);
         }
         case 15 -> {
            s.ring(v(0, 14, 0), v(0, 0, 1), 9, 3.4, 5, 14, IRON, .12);
            s.box(-12, 12, -3, -8, 17, 3, OLDBRASS);
            s.bar(v(8.4, 18, 0), v(14, 25, 1), v(0, 0, 1), 4.6, 2.6, IRON);
            for (int k = 0; k < 3; k++) {
               double y = 1 - k * 9.6;
               double[] n = k % 2 == 0 ? v(1, 0, 0) : v(0, 0, 1);
               s.ring(v(0, y, 0), n, 5, 2.2, 2.4, 9, k == 1 ? OLDBRASS : IRON, 0);
            }
         }
         case 16 -> {
            // refused: a crown with one notch cut into it
            s.ring(v(0, 6, 0), v(0, 1, 0), 13, 2, 6, 20, GOLD, 0);
            s.ring(v(0, 3, 0), v(0, 1, 0), 13.6, 1.6, 1.4, 20, BRASS, 0);
            s.ring(v(0, 9, 0), v(0, 1, 0), 13.5, 1.4, 1, 20, BRASS, 0);
            for (int i = 0; i < 9; i++) {
               double a = Math.PI * 2 * i / 9 + .3, c = Math.cos(a) * 13, q = Math.sin(a) * 13;
               if (i == 1) {
                  s.box(c - 1.8, 5, q - 1.8, c + 1.8, 10.4, q + 1.8, HOLLOWED);
                  continue;
               }
               s.shard(v(c, 8, q), v(c * 1.18, 21 - (i & 1) * 4, q * 1.18), 3.4, GOLD);
               s.disc(v(c * 1.05, 6, q * 1.05), v(c, 0, q), 1.4, 1.4, 4, VIAL);
            }
            s.disc(v(0, 5, 0), v(0, 1, 0), 11.6, 3, 9, ROYAL);
         }
         case 17 -> {
            s.box(-13, -12, -13, 13, -8, 13, PALE);
            s.box(-11, -8, -11, 11, -5, 11, TUFF);
            s.box(-9, -5, -9, 9, 16, 9, PALE);
            s.box(-11, 16, -11, 11, 18, 11, TUFF);
            s.box(-12.4, 18, -12.4, 12.4, 21, 12.4, PALE);
            for (int e = -1; e <= 1; e += 2) {
               s.box(-7, -2, e * 9 - .5, 7, 13, e * 9 + .5, TUFF);
               s.box(-5, 3, e * 9.6 - .5, 5, 8, e * 9.6 + .5, OLDBRASS);
               // two worn places, where feet stood
               s.box(e * 4 - 2.2, 20.9, -4, e * 4 + 2.2, 21.2, 5, DEEP);
            }
            for (int i = 0; i < 6; i++) {
               double x = (hash(i, 95, 1) - .5) * 20, z = (hash(i, 95, 2) - .5) * 20;
               s.box(x - 3, -13 - 5 * hash(i, 95, 3), z - 3, x + 3, -11, z + 3, ROCKM);
            }
         }
         default -> {
            // a dome of glass with nothing under it
            s.disc(v(0, -4, 0), v(0, 1, 0), 15, 3, 10, OAK);
            s.disc(v(0, -1.6, 0), v(0, 1, 0), 13.6, 2, 10, OLDBRASS);
            for (int i = 0; i < 9; i++) {
               double a = Math.PI * 2 * i / 9, c = Math.cos(a), q = Math.sin(a);
               s.limb(v(c * 12.4, 0, q * 12.4), v(c * 12.4, 12, q * 12.4), .5, ICE);
               s.limb(v(c * 12.4, 12, q * 12.4), v(c * 9, 21, q * 9), .5, ICE);
               s.limb(v(c * 9, 21, q * 9), v(0, 26, 0), .5, ICE);
            }
            s.ring(v(0, 12, 0), v(0, 1, 0), 12.5, .5, .6, 16, ICE, 0);
            s.disc(v(0, 26.6, 0), v(0, 1, 0), 2, 1.6, 5, BRASS);
            s.disc(v(0, 28.6, 0), v(0, 1, 0), 1.2, 2.4, 4, GOLD);
            for (int i = 0; i < 5; i++) {
               double a = i * 2.4, r = 3 + 4 * hash(i, 96, 1);
               s.box(Math.cos(a) * r - 1, -.6, Math.sin(a) * r - 1, Math.cos(a) * r + 1, -.2, Math.sin(a) * r + 1, HOLLOWED);
            }
         }
      }
   }

   private static final Mat HOLLOWED = mat(CLOTH, 0, 0, 0x0E0C12, 0x0A080D);

   /** Stones so far off that they are only there: how else should one see that it goes on for ever. */
   private static void far(SculptProps s) {
      for (int i = 0; i < 90; i++) {
         double e = i % 2 == 0 ? 1 : -1, z = 120 - i * 2.9, x = e * (42 + 62 * hash(i, 97, 1)), y = -34 + 74 * hash(i, 97, 2), r = .6 + 1.7 * hash(i, 97, 3);
         s.blocksAt(0, 0, 0, 0);
         s.bone("far" + i / 30, "root", v(0, 0, 0));
         double[] up = norm(v(hash(i, 97, 4) - .5, 1, hash(i, 97, 5) - .5));
         double[] at = v(x, y, z);
         s.bar(v(x - up[0] * r, y - up[1] * r, z - up[2] * r), v(x + up[0] * r, y + up[1] * r, z + up[2] * r), v(1, 0, .3), r * 1.8, r * 1.5, ASPHALT);
         s.bar(v(x - r * 1.3, y + r * .2, z), v(x + r * 1.1, y - r * .1, z - r * .4), up, r * 1.1, r * 1.3, i % 3 == 0 ? TUFF : ASPHALT);
         if (i % 4 == 0) {
            // some still carry a piece of the ward
            s.box(at[0] - r, at[1] + r * .9, at[2] - r * .8, at[0] + r, at[1] + r * 1.05, at[2] + r * .8, i % 8 == 0 ? RED : DTILE);
         }
      }
   }
}
