package com.sololeveling;

import java.util.ArrayList;
import java.util.List;

/** The Tollbridge in numbers (docs/gates/e3-tollbridge.md, sections 2, 3 and 9): asked by the blocks, by the fight, and by what is drawn. Places are the gate's own. */
public final class GateE3Bridge {
   /** What the gate says of itself: mist; the Toll has risen; the place ends. */
   public static final int MIST = 0, LORD = 1, OPENS = 2;
   /** The colour of a warning: the coins he has for eyes. */
   public static final int WARNS = 0xFFC83C;
   /** Half of the bridge between its parapets, half of the square, and where the square begins and ends. */
   public static final double HALF = 5.5, WIDE = 10.5, SOUTH = -13.5, NORTH = -33.5;
   /** The middles of the two piers; each is five blocks thick. */
   public static final int[] PIERS = {13, -1};
   /** The three arches, first and last block, from the south. */
   public static final int[][] ARCHES = {{26, 16}, {10, 2}, {-4, -13}};
   /** What goes with each arch: from here to there, with the pier behind it. */
   public static final int[][] GOES = {{26, 11}, {10, -3}, {-4, -13}};
   /** Ticks of the ending: each arch groans, then lets go; the mist sinks between the last two. */
   public static final int[] LETS_GO = {60, 110, 160};
   public static final int GROANS = 26, SINKS = 175, SUNK = 265, ENDING = 300;
   /** Posts along the bridge, east and west of it, at which the parapet begins anew. */
   static final int[] POSTS = {26, 21, 16, 10, 6, 2, -4, -9};

   /** A piece of parapet between two posts: its first and last block, and the way it falls. */
   public record Piece(int id, int x0, int z0, int x1, int z1, int outX, int outZ) {
      public double x() {
         return (this.x0 + this.x1) / 2.0;
      }

      public double z() {
         return (this.z0 + this.z1) / 2.0;
      }

      /** How far a place is from it. */
      public double far(double x, double z) {
         return Math.hypot(Math.max(0.0, Math.max(this.x0 - 0.5 - x, x - this.x1 - 0.5)), Math.max(0.0, Math.max(this.z0 - 0.5 - z, z - this.z1 - 0.5)));
      }

      public boolean onSquare() {
         return this.z1 <= -14;
      }
   }

   public static final List<Piece> PIECES = pieces();

   private GateE3Bridge() {
   }

   private static List<Piece> pieces() {
      List<Piece> all = new ArrayList<>();
      int[][] along = {{25, 22}, {20, 17}, {9, 7}, {5, 3}, {-5, -8}, {-10, -13}};
      for (int s = -1; s <= 1; s += 2) {
         for (int[] p : along) {
            all.add(new Piece(all.size(), s * 6, p[1], s * 6, p[0], s, 0));
         }
         all.add(new Piece(all.size(), s < 0 ? -10 : 7, -14, s < 0 ? -7 : 10, -14, 0, 1));
         for (int z = -15; z > -34; z -= 5) {
            all.add(new Piece(all.size(), s * 11, z - 3, s * 11, z, s, 0));
         }
      }
      return List.copyOf(all);
   }

   /** Gone before anyone came. */
   public static boolean gone(int arrangement, Piece p) {
      return arrangement == 1 && (p.x0 == -6 && p.z1 <= 9 && p.z0 >= 3 || p.x0 == 6 && p.z1 == 20 || p.x0 == 6 && p.z1 == -5);
   }

   /** On which side the stair goes down into the second pier: -1 west. */
   public static int stair(int arrangement) {
      return arrangement == 0 ? -1 : 1;
   }

   /** The hole in the middle arch of the second arrangement. */
   static boolean hole(int arrangement, int x, int z) {
      if (arrangement != 1 || x > 1 || z > 10 || z < 2) {
         return false;
      }
      double a = (z - 6.0) / (4.3 + 0.9 * Sculpt.hash(x, 11, z));
      return a * a < 1.0 && (x > -3 || x < -5 || Math.abs(z - 6) < 4) && x < 1.9 - Math.abs(z - 6) * 0.45;
   }

   /** The two planks across it. */
   static boolean plank(int arrangement, int x, int z) {
      return arrangement == 1 && (x == -4 || x == -5) && z >= 1 && z <= 11;
   }

   /** Blocks from here to the nearest edge of the ground one fights on, below 0 beyond it. Refuges count as ground. */
   public static double inside(double x, double z) {
      double in = z < SOUTH ? Math.min(WIDE - Math.abs(x), z - NORTH) : z > 27.0 ? 12.0 - Math.abs(x) : HALF - Math.abs(x);
      for (int pier : PIERS) {
         if (Math.abs(z - pier) < 1.5) {
            in = Math.max(in, Math.min(8.5 - Math.abs(x), 1.5 - Math.abs(z - pier)));
         }
      }
      return in;
   }

   /** How high the underside of the bridge is at this row: the lowest block of an arch. */
   static int under(int z) {
      for (int[] a : ARCHES) {
         if (z <= a[0] && z >= a[1]) {
            double r = (a[0] - a[1] + 1) / 2.0 + 0.35, d = z - (a[0] + a[1]) / 2.0;
            return -3 - (int)Math.round(r - Math.sqrt(Math.max(0.0, r * r - d * d)));
         }
      }
      return -14;
   }

   /** The river's middle this far east, and half its width. */
   public static double river(double x) {
      return -4.0 + 5.0 * Math.sin(x * 0.07 + 0.8) + 2.0 * Math.sin(x * 0.19);
   }

   public static final double RIVER = 6.5;

   /** Soft, from 0 to 1. */
   public static double smooth(double t) {
      t = Math.clamp(t, 0.0, 1.0);
      return t * t * (3.0 - 2.0 * t);
   }

   /** Where the cliffs' faces stand, for what is drawn beyond the blocks: as a place on z, south (1) or north (-1). */
   public static double cliff(int side, int x, int y) {
      return side * GateE3Place.face(side, x, Math.min(-1, y));
   }

   /** The height of the land at the cliff's edge. */
   public static double rim(int side, int x) {
      return GateE3Place.land(side, x, side * (int)Math.floor(GateE3Place.face(side, x, -1)));
   }

   public static double grain(int x, int y, int seed) {
      return Sculpt.hash(x, y, seed);
   }
}
