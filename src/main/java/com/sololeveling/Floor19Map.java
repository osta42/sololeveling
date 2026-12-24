package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Where everything on floor 19 is, in plain numbers (docs/floors/19-last-corridor.md, section 2): the pieces of the ward
 * and how high they lie, the lamps and the ground they light, the 22 beds and how far each has turned north. The blocks,
 * the shapes, the fight and the art all ask here, so they agree. No game class is used, so shapes can be looked at without it.
 */
public final class Floor19Map {
   /** No ground here. */
   public static final double NONE = -99;
   /** Lamps, from the lift northward: x, floor under it, z, how far its ground reaches. */
   public static final double[][] LAMPS = {{0, 0, 88, 8}, {0, 0, 76, 8}, {0, 0, 56, 8}, {0, 0, 44, 8}, {-10, -2, 16, 7}, {10, -2, 16, 7}, {0, 0, -14, 8}, {0, 0, -26, 8}, {0, 0, -50, 8}, {0, 0, -64, 8}, {0, 0, -80, 8}};
   public static final int BELL_LAMP = 8, SHADE_LAMP = 9;
   /** Those that were dead before anyone came. */
   public static final int DEAD = 1 << 3 | 1 << 6;
   /** The beds: x and z of a cubicle's middle, its floor, its side (1 east) and its turn: 0 has the head due north. */
   public static final double[][] BEDS = beds();
   /** Chairs by the beds with a Visitor on them: x, floor, z, yaw. The last two are for a third hunter. */
   public static final double[][] SEATS = {{6.5, 0, 79, -135}, {-6.5, 0, 73, 135}, {5.5, 0, 52, -150}, {-5.5, 0, 48, 150}, {-5.5, 0, -13, 170}, {5.5, 0, -16, -170}, {-5.5, 0, 58, 150}, {5, 0, -27, -170}};
   /** Where the others stand: x, floor, z. */
   public static final double[][] POSTS = {{6, 0, 41}, {0, -2, 7}, {-17, -2, 20}, {17, -2, 12}, {0, 0, -20}};
   /** Loose pieces of floor for who likes to jump: x, floor, z of their middles. */
   public static final double[][] STONES = {{-24, 0, 33}, {-27, -1, 26}, {-20, -1, -3}, {-23, 0, -10}, {-22, 0, -19}, {-21, 0, -27}, {-20, 0, -35}};
   private static final Set<Long> FIXED = fixed();
   private static final double[][] HEIGHTS = heights();

   private Floor19Map() {
   }

   private static double[][] beds() {
      List<double[]> all = new ArrayList<>();
      for (double z : new double[] {90.5, 84.5, 78.5, 72.5}) {
         all.add(new double[] {10.5, 0, z, 1, -90});
         all.add(new double[] {-10.5, 0, z, -1, 90});
      }
      for (double z : new double[] {58.5, 52.5, 46.5, 40.5}) {
         all.add(new double[] {10, 0, z, 1, -70});
         all.add(new double[] {-16.5, 1, z, -1, 70});
      }
      for (double z : new double[] {-12, -20, -28}) {
         all.add(new double[] {9.3, 0, z, 1, -30});
         all.add(new double[] {-9.3, 0, z, -1, 30});
      }
      return all.toArray(double[][]::new);
   }

   /** How strongly things are pulled north here, from 0 at the lift's end to 1 before the doors. */
   public static double lean(double z) {
      return Math.max(0, Math.min(1, (80 - z) / 170));
   }

   // ---------------------------------------------------------------- the pieces

   /** The pieces, south to north. */
   public static final int LOBBY = 1, WHOLE = 2, SPLIT = 3, STRIP = 4, CROSSING = 5, TURNED = 6, DESK = 7, LAST = 8, FRONT = 9, RIBBON = 10, STONE = 11;

   public static int piece(int x, int z) {
      int ax = Math.abs(x);
      if (z >= 94 && z <= 110 && ax <= 11) {
         return LOBBY;
      }
      if (z >= 70 && z <= 94 && ax <= 16) {
         return WHOLE;
      }
      if (z >= 38 && z <= 61) {
         return x >= -7 && x <= 16 ? SPLIT : x >= -21 && x <= -12 ? STRIP : 0;
      }
      if (z >= 2 && z <= 29 && ax <= 22 && ax + Math.abs(z - 15.5) <= 28) {
         return CROSSING;
      }
      if (z >= -32 && z <= -9 && ax <= 13) {
         return TURNED;
      }
      if (z >= -56 && z <= -41 && ax <= 21) {
         return DESK;
      }
      if (z >= -90 && z <= -57 && ax <= 18) {
         return LAST;
      }
      if (z >= -110 && z <= -91 && ax <= (z >= -94 ? 16 : 11)) {
         return FRONT;
      }
      if (ax <= 2 && z >= -40 && z <= 69) {
         return RIBBON;
      }
      for (double[] s : STONES) {
         if (Math.abs(x - s[0]) <= 2 && Math.abs(z - s[2]) <= 2) {
            return STONE;
         }
      }
      return 0;
   }

   /** Blocks from here to the nearest edge of the piece, before the edge is broken. */
   static int margin(int piece, int x, int z) {
      int ax = Math.abs(x);
      return switch (piece) {
         case LOBBY -> Math.min(11 - ax, 110 - z);
         case WHOLE -> Math.min(16 - ax, z - 70);
         case SPLIT -> Math.min(Math.min(x + 7, 16 - x), Math.min(z - 38, 61 - z));
         case STRIP -> Math.min(Math.min(x + 21, -12 - x), Math.min(z - 38, 61 - z));
         case CROSSING -> Math.min(Math.min(22 - ax, (int)(28 - ax - Math.abs(z - 15.5))), Math.min(z - 2, 29 - z));
         case TURNED -> Math.min(13 - ax, Math.min(z + 32, -9 - z));
         case DESK -> Math.min(21 - ax, z > -49 ? -41 - z : 20);
         case LAST -> 18 - ax;
         case FRONT -> Math.min((z >= -94 ? 16 : 11) - ax, z + 110);
         default -> 0;
      };
   }

   /** Smooth chance, about three blocks wide. */
   static double noise(double x, double z, int seed) {
      double u = x / 3.2, w = z / 3.2;
      int iu = (int)Math.floor(u), iw = (int)Math.floor(w);
      double fu = u - iu, fw = w - iw;
      fu = fu * fu * (3 - 2 * fu);
      fw = fw * fw * (3 - 2 * fw);
      return (Sculpt.hash(iu, seed, iw) * (1 - fu) + Sculpt.hash(iu + 1, seed, iw) * fu) * (1 - fw) + (Sculpt.hash(iu, seed, iw + 1) * (1 - fu) + Sculpt.hash(iu + 1, seed, iw + 1) * fu) * fw;
   }

   /** Ground that must be whole whatever the edge does: the runner, and under beds, chairs and those who wait. */
   private static boolean kept(int x, int z) {
      if (Math.abs(x) <= 4) {
         return true;
      }
      for (double[] s : SEATS) {
         if (Math.hypot(x - s[0], z - s[2]) < 2.3) {
            return true;
         }
      }
      for (double[] s : POSTS) {
         if (Math.hypot(x - s[0], z - s[2]) < 2.6) {
            return true;
         }
      }
      for (double[] b : BEDS) {
         double[] at = inBed(b, x, z);
         if (Math.abs(at[0]) < 2.3 && Math.abs(at[1]) < 3.3) {
            return true;
         }
      }
      return false;
   }

   /** A place as a cubicle sees it: x along its front, z towards its foot, both from its middle. */
   private static double[] inBed(double[] b, double x, double z) {
      double t = Math.toRadians(b[4]), dx = x - b[0], dz = z - b[2];
      return new double[] {dx * Math.cos(t) - dz * Math.sin(t), dx * Math.sin(t) + dz * Math.cos(t)};
   }

   private static double[][] heights() {
      double[][] all = new double[71][221];
      for (int x = -35; x <= 35; x++) {
         for (int z = -110; z <= 110; z++) {
            all[x + 35][z + 110] = work(x, z);
         }
      }
      return all;
   }

   /** Where hunters' feet stand on this block, or {@link #NONE}. */
   public static double height(int x, int z) {
      return Math.abs(x) > 35 || Math.abs(z) > 110 ? NONE : HEIGHTS[x + 35][z + 110];
   }

   private static double work(int x, int z) {
      int piece = piece(x, z);
      if (piece == 0) {
         return NONE;
      }
      if (piece == RIBBON) {
         if (z >= 30 && z <= 37) {
            return -0.5 * ((37 - z) / 2 + 1);
         }
         if (z >= -5 && z <= 1) {
            return z >= 0 ? -1.5 : z >= -2 ? -1 : z >= -4 ? -0.5 : 0;
         }
         return 0;
      }
      if (piece == STONE) {
         for (double[] s : STONES) {
            if (Math.abs(x - s[0]) <= 2 && Math.abs(z - s[2]) <= 2) {
               return Math.abs(x - s[0]) == 2 && Math.abs(z - s[2]) == 2 && Sculpt.hash(x, 5, z) < 0.7 ? NONE : s[1];
            }
         }
      }
      if (piece != LOBBY && piece != FRONT && !(piece == WHOLE && z > 73) && !(piece == SPLIT && x > 13) && !kept(x, z) && margin(piece, x, z) < noise(x, z, 7) * 2.7 - 0.4) {
         return NONE;
      }
      return piece == CROSSING ? -2 : piece == STRIP ? 1 : 0;
   }

   /** The top tile is gone and the stone under it shows. */
   static boolean chipped(int x, int z) {
      int piece = piece(x, z);
      return piece >= WHOLE && piece <= LAST && margin(piece, x, z) <= 3 && !kept(x, z) && !(piece == WHOLE && z > 76) && Sculpt.hash(x, 11, z) < 0.2;
   }

   /** A ribbon carries nobody who throws, and nobody is set back on one. */
   public static boolean ribbon(double z) {
      return z > 61.5 && z < 69.5 || z > 29.5 && z < 37.5 || z > -8.5 && z < 1.5 || z > -40.5 && z < -32.5;
   }

   /** Ground under a point of the floor. */
   public static double under(double x, double z) {
      return height((int)Math.floor(x + 0.5), (int)Math.floor(z + 0.5));
   }

   /** A creature can go straight from one place to another: ground all the way, at one height, and nothing in it. */
   public static boolean free(double x0, double z0, double x1, double z1) {
      double far = Math.hypot(x1 - x0, z1 - z0), y = under(x0, z0);
      for (double d = 0; d <= far; d += 0.4) {
         double t = far < 0.01 ? 0 : d / far, x = x0 + (x1 - x0) * t, z = z0 + (z1 - z0) * t;
         if (Math.abs(under(x, z) - y) > 0.6 || filled((int)Math.floor(x + 0.5), (int)Math.floor(z + 0.5))) {
            return false;
         }
      }
      return y != NONE && Math.abs(under(x1, z1) - y) < 0.6 && !filled((int)Math.floor(x1 + 0.5), (int)Math.floor(z1 + 0.5));
   }

   // ---------------------------------------------------------------- what stands in the way

   private static long key(int x, int z) {
      return (long)x << 32 | z & 0xFFFFFFFFL;
   }

   private static Set<Long> fixed() {
      Set<Long> all = new HashSet<>();
      for (int x = -22; x <= 16; x++) {
         for (int z = -56; z <= 94; z++) {
            for (double[] b : beds()) {
               // the bed itself: a block nearer to the wall than its cubicle's middle
               double[] at = inBed(b, x, z);
               if (Math.abs(at[0]) < 0.8 && Math.abs(at[1] + 1) < 1.35) {
                  all.add(key(x, z));
               }
            }
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
               if (station(side, x, z)) {
                  all.add(key(side * 10 + x, 16 + z));
               }
            }
         }
      }
      for (int x = -4; x <= 4; x++) {
         all.add(key(x, -50));
         all.add(key(x, -51));
      }
      for (int x = -18; x <= -5; x++) {
         for (int z = -53; z <= -49; z++) {
            all.add(key(x, z));
         }
      }
      return all;
   }

   /** One half of the nurses' desk, counted from its own middle. */
   static boolean station(int side, int x, int z) {
      double r = Math.hypot(x, z);
      return r < 5.7 && r > 3.9 && x * side >= 0;
   }

   /** A bed, the desk or the station stands on this block. */
   public static boolean filled(int x, int z) {
      return FIXED.contains(key(x, z));
   }

   static boolean bed(int x, int z) {
      return filled(x, z) && piece(x, z) != CROSSING && piece(x, z) != DESK;
   }

   // ---------------------------------------------------------------- lamplight

   /** The lamp whose ground this is, or -1. {@code out} has a bit for every lamp that does not burn. */
   public static int lamp(double x, double z, int out) {
      for (int i = 0; i < LAMPS.length; i++) {
         double[] l = LAMPS[i];
         if ((out & 1 << i) == 0 && Math.hypot(x - l[0], z - l[2]) <= l[3]) {
            return i;
         }
      }
      return -1;
   }

   public static boolean lit(double x, double z, int out) {
      // the lobby is as it always was
      return z > 94 || lamp(x, z, out) >= 0;
   }
}
