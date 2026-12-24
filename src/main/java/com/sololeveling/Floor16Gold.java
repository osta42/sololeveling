package com.sololeveling;

import java.util.ArrayList;
import java.util.List;

/**
 * The rivers of floor 16 and their one clock. The server burns by it and the art draws by it, piece by piece, so what is
 * seen and what hurts are the same: a river is a row of pieces, and all of one piece sets and melts in the same tick.
 * Plain numbers only, for both sides. Places are the floor's own.
 */
public final class Floor16Gold {
   /** From one blow of the hammer to the next, how long gold stays set, and when it starts to crack. */
   public static final int BEAT = 160, FIRM = 60, CRACKS = 40;
   /** The hammer: lies, rises, hangs (its chain rattles from RATTLE), falls. */
   public static final int RISE = 60, UP = 120, RATTLE = 124, FALL = 152;
   /** What the gold does: beats; is held still (the moment); beats again after that; has set for good. */
   public static final int BEATING = 1, HELD = 2, AGAIN = 3, OVER = 4;
   /** The gold's skin over the floor's 0: feet stand on the bed at -0.5. */
   public static final double TOP = -0.38;
   /** Blocks from the middle of a river to its bank. */
   public static final double HALF = 3.05;
   public static final double RING = 16.0;

   /** A piece of river: its middle, the way it flows, its length, how far it is from the anvil, how high over its neighbours. */
   public record Piece(double x, double z, double dx, double dz, double length, double far, double lift) {
      /** How far this place is from the piece's middle line. */
      double off(double px, double pz) {
         double along = (px - this.x) * this.dx + (pz - this.z) * this.dz, half = this.length / 2;
         double beyond = Math.max(0, Math.abs(along) - half), side = (px - this.x) * this.dz - (pz - this.z) * this.dx;
         return Math.hypot(beyond, side);
      }

      /** The tick after a blow at which the ring of setting reaches it: two blocks a tick, the straight way. */
      public double start() {
         return this.far / 2;
      }
   }

   static final double[][] INFLOW = {{-45, -53}, {-43, -40}, {-35, -28}, {-22, -20}, {-11.6, -11}}, LANE = {{0, 16.6}, {0, 33}}, OUTFLOW = {{15.4, 5.2}, {28, 9}, {44, 9}, {63, 13}};
   public static final List<Piece> PIECES = pieces();

   private Floor16Gold() {
   }

   private static List<Piece> pieces() {
      List<Piece> all = new ArrayList<>();
      for (int i = 0; i < 24; i++) {
         double a = Math.PI * 2 * (i + .5) / 24;
         all.add(new Piece(Math.cos(a) * RING, Math.sin(a) * RING, -Math.sin(a), Math.cos(a), 4.3, RING, (i & 1) * .015));
      }
      for (double[][] line : new double[][][] {INFLOW, LANE, OUTFLOW}) {
         int k = 0;
         for (int i = 0; i + 1 < line.length; i++) {
            double x = line[i][0], z = line[i][1], lx = line[i + 1][0] - x, lz = line[i + 1][1] - z, l = Math.hypot(lx, lz);
            int n = (int)Math.ceil(l / 4.6);
            for (int j = 0; j < n; j++, k++) {
               double t = (j + .5) / n, px = x + lx * t, pz = z + lz * t;
               all.add(new Piece(px, pz, lx / l, lz / l, l / n + .05, Math.hypot(px, pz), .03 + (k & 1) * .015));
            }
         }
      }
      return List.copyOf(all);
   }

   public static Piece nearest(double x, double z) {
      Piece best = null;
      double least = 1e9;
      for (Piece p : PIECES) {
         double off = p.off(x, z);
         if (off < least) {
            least = off;
            best = p;
         }
      }
      return best;
   }

   /** Within the banks, bridges left out of account. */
   public static boolean river(double x, double z, double half) {
      if (Math.abs(Math.hypot(x, z) - RING) <= half) {
         return true;
      }
      for (double[][] line : new double[][][] {INFLOW, LANE, OUTFLOW}) {
         for (int i = 0; i + 1 < line.length; i++) {
            if (away(line[i], line[i + 1], x, z) <= half) {
               return true;
            }
         }
      }
      return false;
   }

   static double away(double[] a, double[] b, double x, double z) {
      double lx = b[0] - a[0], lz = b[1] - a[1], t = Math.clamp(((x - a[0]) * lx + (z - a[1]) * lz) / (lx * lx + lz * lz), 0.0, 1.0);
      return Math.hypot(x - a[0] - lx * t, z - a[1] - lz * t);
   }

   /** Whether gold this far from the anvil is firm {@code t} ticks after the blow (or after the mode began). */
   public static boolean set(int mode, double far, double t) {
      return switch (mode) {
         case HELD -> true;
         case AGAIN -> t < far / 2 + FIRM;
         case OVER -> t >= far / 2;
         default -> t >= far / 2 && t < far / 2 + FIRM;
      };
   }

   /** From 0 to 1: how far the skin has cracked before it goes. */
   public static float cracks(int mode, double far, double t) {
      return mode == HELD || mode == OVER ? 0.0F : (float)Math.clamp((t - far / 2 - CRACKS) / (FIRM - CRACKS), 0.0, 1.0);
   }
}
