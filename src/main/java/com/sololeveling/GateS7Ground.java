package com.sololeveling;

import java.util.ArrayList;
import java.util.List;

/**
 * The city of gate s7 in numbers (docs/gates/s7-burning-minute.md): where one can walk, how high it is there, and block by block
 * what stands round it, each block a letter. It knows nothing of the game, so the concept pictures and the plan are drawn from it too.
 * x to the east, z to the south; a whole number is the middle of a block.
 */
public final class GateS7Ground {
   public static final double NONE = -99;
   /** The square before the Watch, where he comes down, and the Watch itself. */
   public static final int PZ = -36, PR = 26, TZ = -79, TW = 9, HIGH = 6;
   private static final int X0 = -70, X1 = 70, Z0 = -100, Z1 = 118, W = X1 - X0 + 1, D = Z1 - Z0 + 1;
   private static final byte[] OPEN = new byte[W * D], FAR = new byte[W * D];

   private GateS7Ground() {
   }

   /** Takes one block. */
   public interface Put {
      void at(int x, int y, int z, char what);
   }

   /** One flame on a roof or in a wall: its foot, how high it is, its own number. */
   public record Flame(double x, double y, double z, double size, int seed) {
   }

   static {
      for (int x = X0; x <= X1; x++) {
         for (int z = Z0; z <= Z1; z++) {
            OPEN[at(x, z)] = (byte)(way(x, z) ? 1 : 0);
            FAR[at(x, z)] = (byte)(way(x, z) ? 0 : 99);
         }
      }
      for (int i = 1; i <= 17; i++) {
         for (int x = X0 + 1; x < X1; x++) {
            for (int z = Z0 + 1; z < Z1; z++) {
               if (FAR[at(x, z)] == 99 && (FAR[at(x - 1, z)] == i - 1 || FAR[at(x + 1, z)] == i - 1 || FAR[at(x, z - 1)] == i - 1 || FAR[at(x, z + 1)] == i - 1)) {
                  FAR[at(x, z)] = (byte)i;
               }
            }
         }
      }
   }

   private static int at(int x, int z) {
      return (x - X0) * D + z - Z0;
   }

   public static double hash(int a, int b, int c) {
      int h = a * 374761393 + b * 668265263 + c * 1274126177;
      h = (h ^ h >>> 13) * 1103515245;
      h ^= h >>> 16;
      return (h & 0xFFFFFF) / 16777216.0;
   }

   /** The middle of the street: it leans a little to the west on its way up. */
   public static double axis(double z) {
      return z > 62 || z < -8 ? 0 : -3 * Math.sin((62 - z) / 70 * Math.PI);
   }

   private static boolean way(int x, int z) {
      if (z >= 62 && z <= 104) {
         return Math.abs(x) <= 22 - Math.max(0, z - 95) - Math.max(0, 66 - z);
      }
      if (x * x + (z - PZ) * (z - PZ) <= PR * PR) {
         return true;
      }
      int side = Math.abs(x);
      if (z >= 16 && z <= 44 && side >= 16 && side <= 52) {
         return !(side > 46 && (z < 20 || z > 40));
      }
      if (side >= 4 && side <= 16 && (z >= 36 && z <= 41 || z >= 16 && z <= 21)) {
         return true;
      }
      return z > -13 && z < 62 && Math.abs(x - axis(z)) <= 7.5;
   }

   /** Whether this is street, square or yard, whatever may lie on it. */
   public static boolean open(int x, int z) {
      return x >= X0 && x <= X1 && z >= Z0 && z <= Z1 && OPEN[at(x, z)] == 1;
   }

   /** How many blocks from the nearest open ground, 99 for far. */
   public static int far(int x, int z) {
      return x < X0 || x > X1 || z < Z0 || z > Z1 ? 99 : FAR[at(x, z)];
   }

   /** The hill: the same height all along one z. */
   public static double level(int z) {
      return z >= 60 ? 0 : z >= 44 ? 0.5 * ((59 - z) / 4 + 1) : z >= 14 ? 2 : z >= -2 ? 2 + 0.5 * ((13 - z) / 2 + 1) : HIGH;
   }

   /** The way goes round to this side: west in arrangement 0. */
   public static int side(int arrangement) {
      return arrangement == 0 ? -1 : 1;
   }

   /** How high rubble lies there, 0 for none: a house across the street, and one across the far lane of the side that leads nowhere. */
   public static double rubble(int x, int z, int arrangement) {
      double h = 0;
      if (z >= 23 && z <= 34 && Math.abs(x - axis(z)) <= 8) {
         h = 5.4 - Math.abs(z - 28.5) * 0.95 + 1.6 * hash(x, z, 3);
      }
      int s = -side(arrangement);
      if (x * s >= 6 && x * s <= 15 && z >= 16 && z <= 21) {
         h = Math.max(h, 4.4 - Math.abs(x * s - 11) * 0.8 + 1.4 * hash(x, z, 4));
      }
      return h < 0.9 ? 0 : Math.floor(h);
   }

   /** Where feet stand, or {@link #NONE}. What stands on the ground, a stall or a vat, is no ground. */
   public static double top(int x, int z, int arrangement) {
      return open(x, z) && rubble(x, z, arrangement) == 0 ? level(z) : NONE;
   }

   // ---------------------------------------------------------------- houses

   private static int row(int z) {
      return Math.floorDiv(z + 3, 9);
   }

   private static int shift(int row) {
      return (int)(9 * hash(row, 5, 1));
   }

   private static int lot(int x, int z) {
      return Math.floorDiv(x + shift(row(z)), 9);
   }

   /** Whether this house burns; the nearer to the Watch, the more of them. */
   public static boolean burns(int x, int z) {
      return hash(lot(x, z), row(z), 7) < 0.78 - 0.0045 * (z + 60);
   }

   private static double yard(int x, int z) {
      return Math.floor(level(Math.clamp(row(z) * 9 + 1, -60, 110)));
   }

   private static int eaves(int x, int z) {
      int storeys = hash(lot(x, z), row(z), 8) < 0.45 && (z < 34 || z > 70 || Math.abs(x) > 32) ? 3 : 2;
      return (int)yard(x, z) + storeys * 4 + 1;
   }

   /** Whether its gable looks north or south, so that it always looks at the way. */
   private static boolean gable(int x, int z) {
      int cx = x - Math.floorMod(x + shift(row(z)), 9) + 4, cz = z - Math.floorMod(z + 3, 9) + 4, best = 99;
      boolean along = false;
      for (int i = 0; i <= 9; i++) {
         for (int k = -1; k <= 1; k += 2) {
            if (i < best && open(cx, cz + i * k)) {
               best = i;
               along = true;
            }
            if (i < best && open(cx + i * k, cz)) {
               best = i;
               along = false;
            }
         }
      }
      return best == 99 ? hash(lot(x, z), row(z), 9) < 0.5 : along;
   }

   /** The highest block of the roof there. */
   public static int roof(int x, int z) {
      int u = Math.floorMod(x + shift(row(z)), 9), w = Math.floorMod(z + 3, 9), of = Math.abs((gable(x, z) ? u : w) - 4);
      return eaves(x, z) + (of == 0 ? 6 : 7 - 2 * of + (of == 4 ? 1 : 0));
   }

   /** Whether the upper floors of this house stand out over the street. */
   private static boolean juts(int x, int z) {
      return hash(lot(x, z), row(z), 11) < 0.55;
   }

   private static boolean lane(int x, int z) {
      int side = Math.abs(x);
      return side >= 4 && side <= 17 && z >= 14 && z <= 43;
   }

   private static boolean tower(int x, int z) {
      return Math.abs(x) <= TW + 4 && z <= PZ - PR + 2 && z >= TZ - TW - 4;
   }

   private static boolean house(int x, int z) {
      int far = far(x, z);
      return far > 0 && far <= (z > 104 ? 12 : 16) && !tower(x, z);
   }

   private static boolean gone(int x, int y, int z) {
      return burns(x, z) && hash(x, y, z) < 0.42 && Math.floorMod(x + z, 3) != 0;
   }

   /** All of it, for one arrangement. */
   public static void city(int arrangement, Put put) {
      for (int x = X0; x <= X1; x++) {
         for (int z = Z0; z <= Z1; z++) {
            if (open(x, z)) {
               ground(x, z, arrangement, put);
            } else if (house(x, z)) {
               column(x, z, put);
            }
         }
      }
      // two sills in the far corners, for something in a pot
      put.at(-51, 2, 24, 'x');
      put.at(51, 2, 24, 'x');
      watch(put);
      well(put);
      market(put);
      dyers(put);
   }

   private static void ground(int x, int z, int arrangement, Put put) {
      double h = level(z);
      int full = (int)Math.floor(h);
      double r = Math.hypot(x, z - PZ);
      char c = 'c';
      if (r <= PR + 0.5) {
         double a = Math.toDegrees(Math.atan2(z - PZ, x));
         c = r > PR - 1.5 || Math.abs(r - 17) < 0.6 || Math.abs(r - 7) < 0.6 ? 'Q' : r > 7 && r < 17 && Math.abs(Math.IEEEremainder(a, 30)) < 120 / (r * 3) ? 'Q' : 'P';
      } else if (far(x + 1, z) == 1 || far(x - 1, z) == 1 || far(x, z + 1) == 1 || far(x, z - 1) == 1) {
         c = 'C';
      }
      put.at(x, full - 2, z, 'f');
      put.at(x, full - 1, z, c);
      if (h > full) {
         put.at(x, full, z, 'h');
      }
      double heap = rubble(x, z, arrangement);
      for (int y = 0; y < heap; y++) {
         double k = hash(x, y, z + 50);
         put.at(x, full + y + (h > full ? 1 : 0), z, k < 0.14 ? 'm' : k < 0.34 ? 'K' : k < 0.5 ? 'p' : k < 0.62 ? 'R' : 'k');
      }
   }

   private static void column(int x, int z, Put put) {
      boolean burns = burns(x, z);
      int roof = roof(x, z), base = (int)yard(x, z), low = roof, front = 0;
      int[][] by = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
      double foot = 99;
      boolean alongX = false, alongZ = false;
      for (int[] d : by) {
         int nx = x + d[0], nz = z + d[1];
         if (open(nx, nz)) {
            front++;
            foot = Math.min(foot, Math.floor(level(nz)) - 1);
            alongX |= d[1] != 0;
            alongZ |= d[0] != 0;
         } else if (house(nx, nz)) {
            low = Math.min(low, roof(nx, nz));
         } else {
            low = Math.min(low, base + 1);
         }
      }
      boolean corner = alongX && alongZ;
      int from = front > 0 ? (int)foot : low + 1, run = alongX ? Math.floorMod(x + shift(row(z)), 9) : Math.floorMod(z + 3, 9);
      int paint = (int)(hash(lot(x, z), row(z), 10) * 4);
      for (int y = from; y < roof; y++) {
         int up = y - base;
         char c;
         if (front == 0) {
            c = burns && hash(x, y, z) < 0.6 ? 'k' : "pqrp".charAt(paint);
         } else if (up < 1) {
            c = 'f';
         } else if (corner || run == 0 || run == 8 || run == 4) {
            c = burns && up > 4 ? 'K' : 't';
         } else if (up % 4 == 0) {
            c = burns && up > 4 ? 'K' : alongX ? 'b' : 'B';
         } else if (up % 4 != 1 && (run == 2 || run == 6) && y < eaves(x, z)) {
            c = burns ? 'W' : 'w';
         } else {
            c = burns && hash(x, y, z) < 0.12 * up - 0.1 ? 'k' : "pqrp".charAt(paint);
         }
         put.at(x, y, z, c);
         if (front == 1 && up > 4 && juts(x, z)) {
            for (int[] d : by) {
               int nx = x + d[0], nz = z + d[1];
               if (open(nx, nz) && !lane(nx, nz) && far(nx + d[0], nz + d[1]) == 0) {
                  put.at(nx, y, nz, up == 5 && c != 'K' ? alongX ? 'b' : 'B' : c);
               }
            }
         }
         if (c == 'W' || c == 'w') {
            // the fire of the room stands behind the pane, or the dark
            for (int[] d : by) {
               if (!open(x + d[0], z + d[1]) && open(x - d[0], z - d[1])) {
                  put.at(x + d[0], y, z + d[1], c == 'W' ? 'S' : 'z');
               }
            }
         }
      }
      if (!gone(x, roof, z) || front > 0) {
         put.at(x, roof, z, burns ? hash(x, roof, z) > 0.93 ? 'm' : Math.floorMod(x + z, 3) == 0 ? 'K' : 'k' : 'R');
      }
      if (front == 1 && (!burns || hash(x, 3, z) < 0.6)) {
         // the edge of the roof stands out a block further than the wall
         int out = juts(x, z) ? 2 : 1;
         for (int[] d : by) {
            if (open(x + d[0], z + d[1])) {
               for (int i = 1; i <= out; i++) {
                  if (open(x + d[0] * i, z + d[1] * i) && !lane(x + d[0] * i, z + d[1] * i)) {
                     put.at(x + d[0] * i, roof, z + d[1] * i, burns ? 'k' : 'R');
                  }
               }
            }
         }
      }
   }

   /** How high above the square its walls stand before the break. */
   public static final int BREAK = 62;

   /** The fire watch's tower: pale stone, sixty high, and then the break. */
   private static void watch(Put put) {
      for (int x = -TW - 2; x <= TW + 2; x++) {
         for (int z = TZ - TW - 2; z <= TZ + TW + 2; z++) {
            int ax = Math.abs(x), az = Math.abs(z - TZ), m = Math.max(ax, az), n = Math.min(ax, az);
            boolean corner = ax >= TW - 1 && az >= TW - 1;
            int most = (int)(HIGH + BREAK - 6 + 6 * hash(x / 2, z / 2, 31) + (z < TZ ? 5 : -3) + (x > 0 ? 3 : 0));
            for (int y = HIGH - 1; y <= most; y++) {
               int up = y - HIGH;
               boolean band = up % 13 == 0 || up == 1;
               if (m > TW + 2 || corner && m > TW + (up < 14 ? 2 : 1) || !corner && m > TW + (band ? 1 : 0) || m < TW - 1) {
                  continue;
               }
               char c = corner || band ? 'T' : 'a';
               int v = up % 13;
               if (!corner && !band && n <= 1 && v >= 3 && v <= (n == 0 ? 10 : 9) && up > 13) {
                  c = m == TW ? 'o' : 'S';
               }
               if (z > TZ && ax <= 3 && up < 9 - (ax == 3 ? 2 : ax == 2 ? 1 : 0)) {
                  c = m == TW ? (ax + up) % 3 == 0 ? 'y' : 'o' : 'S';
               }
               if (c == 'a' && hash(x, y, z) < (up - 18) * 0.012) {
                  c = 'k';
               }
               put.at(x, y, z, c);
            }
         }
      }
      // the steps to its door
      for (int i = 0; i < 4; i++) {
         for (int x = -6 + i / 2; x <= 6 - i / 2; x++) {
            put.at(x, HIGH, PZ - PR - 1 - i, i < 3 ? 'T' : 'a');
            put.at(x, HIGH - 1, PZ - PR - 1 - i, 'f');
         }
      }
      for (int x = -TW - 4; x <= TW + 4; x++) {
         for (int z = TZ - TW - 4; z <= PZ - PR + 2; z++) {
            if (!open(x, z) && !(Math.abs(x) <= 6 && z >= PZ - PR - 4)) {
               put.at(x, HIGH - 1, z, 'c');
            }
         }
      }
   }

   /** The well of the lower square, its water still. */
   private static void well(Put put) {
      for (int x = -5; x <= 5; x++) {
         for (int z = -5; z <= 5; z++) {
            double r = Math.hypot(x, z);
            if (r < 4.6) {
               put.at(WX + x, 0, WZ + z, r > 3.5 ? 'T' : r < 0.8 ? 'T' : 'v');
            }
         }
      }
      for (int y = 1; y < 4; y++) {
         put.at(WX, y, WZ, 'T');
      }
      put.at(WX, 4, WZ, 'a');
   }

   public static final int WX = -10, WZ = 80;

   /** West: the covered market, its roof burnt down to the beams. */
   private static void market(Put put) {
      for (int x = -47; x <= -21; x++) {
         for (int z = 20; z <= 40; z++) {
            boolean px = Math.floorMod(x + 47, 13) == 0, pz = (z - 20) % 10 == 0;
            for (int y = 2; y < 10 && px && pz; y++) {
               put.at(x, y, z, y < 4 ? 'f' : y > 6 ? 'K' : 't');
            }
            if ((px || pz) && hash(x / 2, z / 2, 41) > 0.16) {
               put.at(x, 10, z, px ? 'b' : 'B');
            } else if ((x + z) % 4 == 0 && hash(x / 3, z / 3, 42) > 0.45) {
               put.at(x, 11, z, 'K');
            } else if (hash(x / 4, z / 4, 43) > 0.66) {
               put.at(x, 11, z, hash(x, z, 44) < 0.4 ? 'k' : 'R');
            }
         }
      }
      int[][] stalls = {{-42, 24, 0}, {-29, 35, 1}, {-41, 36, 2}, {-28, 24, 3}};
      for (int[] s : stalls) {
         for (int i = -2; i <= 2; i++) {
            put.at(s[0] + i, 2, s[1], Math.abs(i) == 2 ? 'x' : 'n');
            put.at(s[0] + i, 5, s[1], "1234".charAt(s[2]));
            if (Math.abs(i) == 2) {
               put.at(s[0] + i, 3, s[1], 'i');
               put.at(s[0] + i, 4, s[1], 'i');
            }
         }
      }
   }

   public static final int[][] VATS = {{25, 23}, {36, 37}, {45, 27}, {26, 39}};

   /** East: the dyers' yard, four vats of colour. The cloth over it is carved. */
   private static void dyers(Put put) {
      for (int k = 0; k < VATS.length; k++) {
         for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
               double r = Math.hypot(x, z);
               if (r < 2.7) {
                  for (int y = 2; y < 4; y++) {
                     put.at(VATS[k][0] + x, y, VATS[k][1] + z, r > 1.9 ? 'x' : y == 3 ? "1234".charAt(k) : 'f');
                  }
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- fire

   /** The flames that stand on the roofs, the nearest to the way first. */
   public static List<Flame> flames(int most) {
      List<Flame> all = new ArrayList<>();
      for (int far = 2; far <= 12; far++) {
         for (int x = X0; x <= X1; x++) {
            for (int z = Z0; z <= Z1; z++) {
               int u = Math.floorMod(x + shift(row(z)), 9), w = Math.floorMod(z + 3, 9);
               if (far(x, z) == far && u >= 1 && u <= 7 && w >= 1 && w <= 7 && house(x, z) && burns(x, z) && all.size() < most) {
                  int seed = Math.abs(lot(x, z) * 31 + row(z) * 7 + x * 3 + z);
                  int fx = x, fz = z;
                  if (all.stream().noneMatch(f -> Math.hypot(f.x - fx, f.z - fz) < 5)) {
                     all.add(new Flame(x, roof(x, z) - 2.6, z, 5.5 + 6 * hash(seed, 3, 3), seed));
                  }
               }
            }
         }
      }
      return all;
   }

   /** How high the top of the Watch lies on the square when it has come down; 0 for not at all. */
   public static int fallen(int x, int z) {
      return !open(x, z) || z > -50 || Math.abs(x) > 13 ? 0 : (int)Math.clamp((-49 - z) * 1.4 - Math.max(0, Math.abs(x) - 10) * 1.2 + hash(x, z, 51), 0, 7);
   }

   /** Where fire stands on the square in each of his three lives: x, z, height. When a second goes by, one list is left and the next is there. */
   public static final double[][][] STILLS = {{{-14, -26, 4.5}, {15, -29, 5}, {-13, -49, 5}, {12, -51, 4.5}}, {{-19, -37, 6}, {19, -39, 6}, {-7, -22, 5}, {7, -53, 5.5}, {-6, -55, 5}}, {{-12, -24, 6}, {12, -23, 6}, {-20, -42, 7}, {21, -34, 6.5}}};
}
