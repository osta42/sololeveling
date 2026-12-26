package com.sololeveling;

/**
 * The frozen sea of gate s2 in plain numbers: how high it stands, where its ways and areas are, what each block is made of
 * and where its creatures wait. Nothing of the game is used here, so the whole place can be laid and walked outside it.
 */
final class GateS2Ground {
   static final int CLEAR = 1, PALE = 2, SNOW = 3, BLUE = 4, PACKED = 5, BLACK = 6, DEEP = 7, OAK = 8, SPRUCE = 9, WALL = 10, LIGHT = 11, LOG = 12, BARK = 13, BEAM = 14, FENCE = 15, FALLEN = 16;
   /** The Lee's middle and its half width. */
   static final double LEE_Z = -34, LEE = 30;
   static final int STILLHAND = 0, SPINDRIFT = 1, LEADSMAN = 2, BULKHEAD = 3, PROW = 4, TRAWL = 5;

   /** Where blocks go: one of the kinds above. */
   interface Lay {
      void set(int x, int y, int z, int kind);

      boolean empty(int x, int y, int z);
   }

   private GateS2Ground() {
   }

   // ---------------------------------------------------------------- ways and areas

   private static final double[][][] WAY = {
      // through the hold
      {{0, 88, 6}, {-5, 79, 6}, {-20, 65, 0}, {-36, 60, 1}, {-44, 56, 1}}, {{-44, 56, 1}, {-52, 38, 1}, {-59, 20, 1}},
      {{-59, 20, 1}, {-46, 13, 2}, {-22, 11, 3}, {0, 12, 3}, {16, 20, 2}, {26, 28, 1}}, {{54, 14, 1}, {56, 4, 0}}, {{42, -20, 0}, {26, -25, 0}}, {{-48, 13, 2}, {-53, 6, 1}, {-56, 2, 1}},
      // over the crests
      {{0, 88, 6}, {5, 77, 6}, {12, 67, 7}, {18, 58, 7}, {20, 52, 7}, {19, 36, 6}, {24, 20, 4}, {38, 7, 1}, {48, 0, 0}},
      {{44, -2, 0}, {22, 6, 2}, {0, 12, 3}, {-22, 8, 2}, {-42, -2, 1}}, {{-42, -20, 1}, {-26, -25, 0}}, {{25, 19, 4}, {36, 16, 2}, {44, 14, 1}}};
   private static final int[] ARR = {0, 0, 0, 0, 0, 0, 1, 1, 1, 1};
   private static final double[] HALF = {7, 5, 6, 6, 5, 5, 5, 6, 5, 4};
   private static final boolean[] CREST = {false, false, false, false, false, false, true, false, false, true};
   /** Round areas: x, z, half width, ground. Slack Water, the Field of Masts, the Hanging Rain, the Saddle. */
   private static final double[][] ROUND = {{0, 88, 11, 6}, {56, -12, 19, 0}, {-56, -12, 19, 1}, {0, 12, 13, 3}};
   static final int WHIRL_X = 50, WHIRL_Z = 38, WHIRL = 26;
   static final int RAIN_X = -56, RAIN_Z = -12;
   /** Seven masts of the fleet that lies under the ice. */
   static final int[][] MASTS = {{48, -22}, {62, -24}, {53, -16}, {44, -9}, {69, -11}, {58, -2}, {66, 0}};
   /** The ice teeth in the Lee: a corner of each, 2 x 2 and 4 high. */
   static final int[][] TEETH = {{-14, -19}, {13, -19}, {-14, -50}, {13, -50}};

   static double hash(int a, int b, int c) {
      long h = a * 374761393L + b * 668265263L + c * 2147483647L * 31;
      h = (h ^ (h >>> 13)) * 1274126177L;
      h ^= h >>> 16;
      return (h & 0xffffff) / (double)0x1000000;
   }

   /** Smooth noise from 0 to 1. */
   static double noise(double x, double z, double size, int seed) {
      x /= size;
      z /= size;
      int i = (int)Math.floor(x), j = (int)Math.floor(z);
      double u = x - i, v = z - j;
      u = u * u * (3 - 2 * u);
      v = v * v * (3 - 2 * v);
      double a = hash(i, j, seed), b = hash(i + 1, j, seed), c = hash(i, j + 1, seed), d = hash(i + 1, j + 1, seed);
      return (a + (b - a) * u) * (1 - v) + (c + (d - c) * u) * v;
   }

   static double ease(double t) {
      t = Math.max(0, Math.min(1, t));
      return t * t * (3 - 2 * t);
   }

   /** Where the great wave stands on the sea: nothing is laid north of it. */
   static double foot(double x) {
      double t = x / 100;
      return -112 + 26 * t * t;
   }

   static boolean land(int x, int z) {
      return Math.abs(x) <= 100 && z <= 100 && z >= foot(x) - 1;
   }

   static double swell(double x, double z) {
      double w = 5 * Math.sin(x * .07 + z * .05 + 2 * noise(x, z, 30, 7)) + 3.4 * Math.sin(z * .13 - x * .03) + 3 * noise(x, z, 11, 8), d = Math.hypot(x, z - LEE_Z);
      double rim = Math.min(1, Math.max(0, d - 30) / 3.5), s = 1 + w * (1 + Math.max(0, -z - 54) * .012);
      if (d < 50) {
         s = Math.max(s, 7 + 3 * noise(x, z, 9, 3));
      }
      return s * rim;
   }

   /** How high hunters' feet are here. */
   static int height(int x, int z, int arrangement) {
      if (Math.hypot(x, z - LEE_Z) <= LEE) {
         return 0;
      }
      double s = swell(x, z), best = s, most = 0, wy = 0, md = Math.hypot(x - WHIRL_X, z - WHIRL_Z);
      boolean crest = false;
      for (double[] q : ROUND) {
         boolean top = q[1] == 88;
         double t = 1 - ease((Math.hypot(x - q[0], z - q[1]) - q[2]) / (top ? 7 : 3.5));
         if (t > most) {
            most = t;
            wy = q[3];
            crest = top;
         }
      }
      for (int i = 0; i < WAY.length; i++) {
         if (ARR[i] != arrangement) {
            continue;
         }
         for (int k = 0; k + 1 < WAY[i].length; k++) {
            double[] a = WAY[i][k], b = WAY[i][k + 1];
            double vx = b[0] - a[0], vz = b[1] - a[1], t = Math.max(0, Math.min(1, ((x - a[0]) * vx + (z - a[1]) * vz) / (vx * vx + vz * vz)));
            double g = 1 - ease((Math.hypot(x - a[0] - t * vx, z - a[1] - t * vz) - HALF[i]) / (CREST[i] ? 7 : 3.5));
            if (g > most + 1e-9) {
               most = g;
               wy = a[2] + t * (b[2] - a[2]);
               crest = CREST[i];
            }
         }
      }
      if (most > 0) {
         double side = crest ? Math.min(s, wy - 1) : Math.max(s, Math.max(wy + 3, Math.min(wy + 7, 7)));
         best = side + (wy - side) * most;
         if (most < 1 && !crest) {
            best = Math.max(best, wy);
         }
      }
      if (md <= WHIRL) {
         best = md <= 5 ? -14 : 1 - .62 * (WHIRL - md) - 1.4 * arm(x, z) * Math.min(1, (WHIRL - md) / 6);
      } else if (md < 30 && most < .5) {
         best = Math.max(best, 1);
      }
      return (int)Math.round(best);
   }

   /** How far round between two arms of the Whirl this is, from 0 to 1. */
   private static double arm(int x, int z) {
      double a = Math.atan2(z - WHIRL_Z, x - WHIRL_X) / Math.PI + Math.hypot(x - WHIRL_X, z - WHIRL_Z) / 9;
      return a - Math.floor(a);
   }

   /** How far this is from the nearest way or area, 0 inside one. */
   static double off(double x, double z, int arrangement) {
      double best = Math.min(Math.hypot(x, z - LEE_Z) - LEE, Math.hypot(x - WHIRL_X, z - WHIRL_Z) - WHIRL);
      for (double[] q : ROUND) {
         best = Math.min(best, Math.hypot(x - q[0], z - q[1]) - q[2]);
      }
      for (int i = 0; i < WAY.length; i++) {
         if (ARR[i] == arrangement) {
            for (int k = 0; k + 1 < WAY[i].length; k++) {
               double[] p = on(x, z, WAY[i][k], WAY[i][k + 1]);
               best = Math.min(best, Math.hypot(x - p[0], z - p[1]) - HALF[i]);
            }
         }
      }
      return Math.max(0, best);
   }

   private static double[] on(double x, double z, double[] a, double[] b) {
      double vx = b[0] - a[0], vz = b[1] - a[1], t = Math.max(0, Math.min(1, ((x - a[0]) * vx + (z - a[1]) * vz) / (vx * vx + vz * vz)));
      return new double[]{a[0] + t * vx, a[1] + t * vz};
   }

   /** The nearest place in the middle of a way. */
   static double[] back(double x, double z, int arrangement) {
      double[] best = {0, 88};
      double least = 1e9;
      for (int i = 0; i < WAY.length; i++) {
         if (ARR[i] == arrangement) {
            for (int k = 0; k + 1 < WAY[i].length; k++) {
               double[] p = on(x, z, WAY[i][k], WAY[i][k + 1]);
               double d = Math.hypot(x - p[0], z - p[1]);
               if (d < least) {
                  least = d;
                  best = p;
               }
            }
         }
      }
      return best;
   }

   // ---------------------------------------------------------------- what the Lee has

   /** Six leads, by degrees south of east. The first three open first: north, south-east, south-west. */
   static final int[] LEADS = {270, 30, 150, 90, 210, 330};
   /** The ring lead's number. */
   static final int RING = 6;

   /** Which lead this block of the Lee belongs to, or -1. The Lamp's own floor is never one. */
   static int lead(int x, int z) {
      double dz = z - LEE_Z, r = Math.hypot(x, dz);
      if (r > 28.4 || r < 9.6 || Math.hypot(x, z + 14) < 3.6) {
         return -1;
      }
      if (r < 12.0) {
         return RING;
      }
      for (int i = 0; i < LEADS.length; i++) {
         double a = Math.toRadians(LEADS[i]), along = x * Math.cos(a) + dz * Math.sin(a), side = -x * Math.sin(a) + dz * Math.cos(a);
         if (along > 0 && Math.abs(side) <= 1.45) {
            return i;
         }
      }
      return -1;
   }

   /** Whether this block of air belongs to the wall that closes the mouth in use. */
   static boolean mouth(int x, int y, int z, int arrangement) {
      int side = arrangement == 0 ? 1 : -1;
      double l = Math.hypot(26, 9), ax = side * 26 / l, az = 9 / l, along = x * ax + (z - LEE_Z) * az, across = -x * az + (z - LEE_Z) * ax;
      return y >= 0 && y < 7 && along >= 28.2 && along <= 30.4 && Math.abs(across) <= 7.6;
   }

   /** Outside that mouth, where water carries whoever came in too early. */
   static double[] outside(int arrangement) {
      return new double[]{arrangement == 0 ? 36 : -36, -22};
   }

   // ---------------------------------------------------------------- laying it

   static final double HULK_X = -52, HULK_Z = 38, HULK_LONG = Math.hypot(15, 36), AX = -15 / HULK_LONG, AZ = -36 / HULK_LONG;

   private static int top(int x, int z, int y, int arrangement) {
      double md = Math.hypot(x - WHIRL_X, z - WHIRL_Z);
      if (Math.hypot(x, z - LEE_Z) <= LEE) {
         return lead(x, z) < 0 && noise(x + z * .4, z, 8, 21) > .66 ? SNOW : CLEAR;
      }
      if (md <= 5) {
         return BLACK;
      }
      if (md <= WHIRL) {
         return arm(x, z) < .16 ? SNOW : noise(x, z, 5, 22) > .7 ? PALE : CLEAR;
      }
      if (y > 5 + 3 * noise(x, z, 7, 2) || noise(x, z, 6, 5) > .72) {
         return SNOW;
      }
      return noise(x * .28 + z * .1, z * .9 - x * .22, 4, 23) > .66 ? PALE : CLEAR;
   }

   static void build(Lay to, int arrangement) {
      for (int x = -100; x <= 100; x++) {
         for (int z = -114; z <= 100; z++) {
            if (!land(x, z)) {
               continue;
            }
            int y = height(x, z, arrangement), low = y;
            for (int[] s : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
               if (land(x + s[0], z + s[1])) {
                  low = Math.min(low, height(x + s[0], z + s[1], arrangement));
               }
            }
            int deep = Math.max(3, y - low + 1);
            boolean lee = Math.hypot(x, z - LEE_Z) <= LEE, eye = Math.hypot(x - WHIRL_X, z - WHIRL_Z) <= 5;
            to.set(x, y - 1, z, top(x, z, y, arrangement));
            for (int i = 1; i < deep; i++) {
               to.set(x, y - 1 - i, z, lee || eye ? i == 1 ? BLACK : DEEP : hash(x, y - i, z) > .5 ? BLUE : PACKED);
            }
            if ((Math.abs(x) == 100 || z == 100) && y < 40) {
               // the drawn sea goes on; hunters do not
               for (int i = 0; i < 4; i++) {
                  to.set(x, y + i, z, WALL);
               }
            }
         }
      }
      // before the wave's foot
      for (int x = -100; x <= 100; x++) {
         int z = (int)Math.round(foot(x) + 7);
         for (int y = height(x, z, arrangement); y <= 24; y++) {
            to.set(x, y, z, WALL);
         }
      }
      for (int[] t : TEETH) {
         for (int i = 0; i < 16; i++) {
            if (i / 4 < 3 || (i & 3) == (t[0] > 0 ? 1 : 2)) {
               to.set(t[0] + (i & 1), i / 4, t[1] + (i >> 1 & 1), i / 4 == 3 ? SNOW : PALE);
            }
         }
      }
      for (int k = 0; k < MASTS.length; k++) {
         int[] m = MASTS[k];
         for (int y = 0; y < trunk(k); y++) {
            to.set(m[0], y, m[1], LOG);
         }
      }
      spout(to);
      root(to, arrangement);
      hulk(to, arrangement);
      lights(to, arrangement);
   }

   /** How high a mast stands in real logs; its top, its yard and its rags are carved. */
   static int trunk(int mast) {
      return 9 + mast % 3;
   }

   /** How high the ice at the great wave's foot stands here: the carved wave grows out of it. */
   private static int heap(int x, int z, int arrangement) {
      double d = z - foot(x);
      if (Math.abs(x) > 100 || d < -1.5 || d > 7.5) {
         return -99;
      }
      double t = Math.min(1, (8 - d) / 4.6), high = 32 - 12 * Math.pow(x / 100.0, 2) + 13 * (noise(x, 5, 7, 31) - .5) + 5 * (noise(x, z, 2.6, 32) - .5);
      // behind the ship it stays lower, so that her sides stand out
      if (x > -56 && x < -6) {
         high = Math.min(high, 23);
      }
      int ground = height(x, z, arrangement);
      return (int)Math.round(ground + Math.max(0, high - ground) * Math.pow(t, 1.25));
   }

   /** The foot and lower back of the great wave: real ice and snow, frozen in steps and pillars. */
   private static void root(Lay to, int arrangement) {
      for (int x = -100; x <= 100; x++) {
         int from = (int)Math.ceil(foot(x) - 1), to1 = (int)Math.floor(foot(x) + 7);
         for (int z = from; z <= to1; z++) {
            int y = heap(x, z, arrangement), low = Math.max(height(x, z, arrangement), Math.min(y - 2, Math.min(heap(x, z + 1, arrangement), Math.min(heap(x - 1, z, arrangement), heap(x + 1, z, arrangement)))));
            boolean vein = Math.floorMod(x, 10) == 4 || noise(x, 7, 1.7, 33) > .84;
            for (int i = low; i < y; i++) {
               if (to.empty(x, i, z) || i > height(x, z, arrangement)) {
                  boolean top = i == y - 1;
                  to.set(x, i, z, top && noise(x, z, 3, 34) > .4 ? SNOW : vein || top ? PALE : noise(x, i, 4, 35) > .5 + (i - 12) * .015 ? BLUE : PACKED);
               }
            }
         }
         if (Math.floorMod(x, 8) == 0) {
            int z = (int)Math.floor(foot(x) + 8);
            to.set(x, height(x, z, arrangement) + 8, z, LIGHT);
         }
      }
   }

   /** The stair of ice round the spout, two and a half turns up to a ledge. */
   private static void spout(Lay to) {
      for (int dx = -9; dx <= 9; dx++) {
         for (int dz = -9; dz <= 9; dz++) {
            double r = Math.hypot(dx, dz);
            if (r >= 3.4 && r < 4.6) {
               // a stopped waterspout: its streaks wind up it like the stair
               double turn = Math.atan2(dz, dx) / Math.PI / 2;
               for (int y = 1; y <= 26; y++) {
                  double streak = turn * 5 - y * .14 + .5 * noise(dx + 20, y, 5, 36);
                  streak -= Math.floor(streak);
                  to.set(RAIN_X + dx, y, RAIN_Z + dz, streak < .2 ? SNOW : streak < .42 ? PALE : streak < .72 ? PACKED : BLUE);
               }
            }
            if (r < 4.6 || r > 8.2) {
               continue;
            }
            double a = Math.toDegrees(Math.atan2(dz, dx)) - 162;
            for (double s = (a % 360 + 360) % 360; s <= 900; s += 360) {
               int y = (int)Math.floor(s / 900 * 21.99);
               if (y > 0) {
                  to.set(RAIN_X + dx, y, RAIN_Z + dz, r > 7.4 && hash(dx, y, dz) > .4 ? SNOW : PALE);
               }
            }
         }
      }
      for (int dx = 4; dx <= 8; dx++) {
         for (int dz = -4; dz <= 0; dz++) {
            to.set(RAIN_X + dx, 21, RAIN_Z + dz, Math.max(Math.abs(dx - 6), Math.abs(dz + 2)) == 2 ? SNOW : PALE);
         }
      }
   }

   /** How wide the Patience is at this height above the ice, inside, to one side. */
   private static double beam(int y) {
      return 5.7 + .75 * Math.sin(Math.min(1, (y - 1) / 9.0) * Math.PI);
   }

   /** The Patience, plank by plank: hull, deck, beams, ribs, rails and the stumps of her masts. In the other arrangement the sea has her up to the deck. */
   private static void hulk(Lay to, int arrangement) {
      for (int x = -76; x <= -28; x++) {
         for (int z = 12; z <= 64; z++) {
            double dx = x - HULK_X, dz = z - HULK_Z, u = dx * AX + dz * AZ, v = -dx * AZ + dz * AX, end = Math.abs(u) / 18.5;
            if (Math.abs(u) > 20 || Math.abs(v) > 9) {
               continue;
            }
            int ground = height(x, z, arrangement), row = Math.floorMod((int)Math.floor(v + 40), 3), rib = Math.floorMod((int)Math.floor(u + 40), 4);
            if (arrangement == 0 && Math.abs(v) <= 5.2 && Math.abs(u) + 3 * hash(x, 3, z) < 20 && ground == 1) {
               to.set(x, 0, z, row == 0 ? SPRUCE : OAK);
            }
            if (end > 1) {
               continue;
            }
            for (int y = 1; y <= 10; y++) {
               double w = beam(y), off = Math.abs(v) - w;
               // torn open at both ends, and higher up a plank is missing here and there
               boolean torn = end > .78 && y > 3 && hash(x / 2 + y, 7, z / 2) < (end - .7) * 2.6 || y > 4 && y < 9 && hash(x, y, z) < .05;
               if (off > 0 && off <= 1.05 && !torn) {
                  put(to, x, y, z, ground, y == 4 || y == 8 ? SPRUCE : hash(x + y, 9, z) > .86 ? SPRUCE : OAK);
               } else if (off > 1.05 && off <= 1.95 && rib == 0 && y < 10 && !torn) {
                  put(to, x, y, z, ground, BARK);
               }
            }
            if (Math.abs(v) <= beam(10)) {
               if (end < .84 || hash(x, 11, z) > .5) {
                  if (hash(x, 12, z) > .04) {
                     put(to, x, 10, z, ground, row == 0 ? SPRUCE : OAK);
                  }
               }
               if (rib == 0 && end < .9) {
                  put(to, x, 9, z, ground, BEAM);
               }
               if (hash(x / 2, 13, z / 2) > .6 && end < .8) {
                  put(to, x, 11, z, ground, FALLEN);
               }
            } else if (Math.abs(v) <= beam(10) + 1.05 && end < .92 && hash(x / 3, 14, z / 3) > .25) {
               put(to, x, 11, z, ground, FENCE);
            }
         }
      }
      for (int k = -1; k <= 1; k += 2) {
         int x = (int)Math.round(HULK_X + AX * 8 * k), z = (int)Math.round(HULK_Z + AZ * 8 * k);
         for (int y = 1; y < 14 + k; y++) {
            put(to, x, y, z, height(x, z, arrangement), BARK);
         }
      }
   }

   private static void put(Lay to, int x, int y, int z, int ground, int kind) {
      if (y >= ground) {
         to.set(x, y, z, kind);
      }
   }

   private static void lights(Lay to, int arrangement) {
      for (int x = -98; x <= 98; x += 7) {
         for (int z = -98; z <= 98; z += 7) {
            if (land(x, z) && off(x, z, arrangement) <= 2) {
               boolean hold = arrangement == 0 && Math.hypot(x - HULK_X, z - HULK_Z) < 19;
               int y = height(x, z, arrangement) + (hold ? 4 : 5);
               if (to.empty(x, y, z)) {
                  to.set(x, y, z, LIGHT);
               }
            }
         }
      }
      for (int k = 0; k < 16; k++) {
         double a = Math.PI * k / 8;
         int x = (int)Math.round(Math.cos(a) * 27), z = (int)Math.round(LEE_Z + Math.sin(a) * 27);
         if (to.empty(x, 9, z)) {
            to.set(x, 9, z, LIGHT);
         }
      }
      // for the great drawn things, which take their light from where they are put
      for (int[] p : new int[][]{{0, 1, -60}, {-31, 17, -88}, {-31, 21, -88}, {-52, 5, 38}, {-52, 3, 38}, {-56, 25, -12}, {-50, 24, -14}}) {
         if (to.empty(p[0], p[1], p[2])) {
            to.set(p[0], p[1], p[2], LIGHT);
         }
      }
   }

   // ---------------------------------------------------------------- who waits where

   /** For each arrangement and group (1 to 5): kind, x, z. */
   private static final int[][][][] WAIT = {{
      {{0, -16, 64}, {0, -24, 67}, {0, -28, 60}, {1, -20, 69}, {1, -31, 63}},
      {{0, -51, 49}, {0, -47, 43}, {0, -53, 38}, {2, -57, 28}, {3, -55, 34}},
      {{5, 49, 38}, {2, 40, 26}, {2, 60, 50}, {1, 54, 30}, {1, 42, 46}},
      {{4, 60, -14}, {0, 52, -6}, {0, 64, -5}, {3, 49, -17}, {1, 58, -20}, {1, 46, -14}},
      {{3, -44, -8}, {2, -66, -4}, {2, -48, -24}, {1, -57, 2}, {1, -68, -16}}}, {
      {{0, 16, 60}, {0, 20, 53}, {1, 13, 66}, {1, 19, 48}, {1, 21, 57}},
      {{4, 60, -14}, {0, 52, -6}, {0, 64, -5}, {2, 50, -20}, {2, 67, -18}},
      {{3, 4, 10}, {3, -5, 11}, {2, -8, 15}, {2, 1, 18}, {0, 7, 15}},
      {{5, -44, -9}, {1, -57, 2}, {1, -66, -4}, {1, -48, -24}, {2, -68, -16}, {0, -46, -2}},
      {{3, 50, 36}, {0, 46, 41}, {0, 54, 41}, {1, 50, 28}, {1, 41, 36}}}};

   static int[][] waiting(int arrangement, int group) {
      return WAIT[arrangement][group - 1];
   }

   /** Where a second elite stands under the twist, by the group's place: the Whirl, the Masts, the Rain. */
   static int[] second(int kind, int arrangement) {
      return kind == PROW ? new int[]{47, -4} : arrangement == 0 ? new int[]{52, 39} : new int[]{-65, -20};
   }

   /** Where he comes up when he hunts. */
   static final int[][] RISES = {{0, 84}, {-20, 65}, {18, 58}, {0, 12}, {-56, 2}, {56, -4}, {50, 38}, {0, -34}};
}
