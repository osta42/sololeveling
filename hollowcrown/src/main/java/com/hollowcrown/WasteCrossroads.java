package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The old crossroads: a wide road of dark stone, long given up, meets the living one and runs out under the drifts on both
 * sides. Four plinths stand in the corners. One still bears its figure, the Waykeeper: a hooded walker with a ringed staff
 * who points down the lost road.
 */
final class WasteCrossroads {
   private static final Direction N = Direction.NORTH, E = Direction.EAST, S = Direction.SOUTH, W = Direction.WEST;
   private static final Block[] LOST = {Blocks.DEEPSLATE_TILES, Blocks.POLISHED_DEEPSLATE, Blocks.CRACKED_DEEPSLATE_TILES, Blocks.COBBLED_DEEPSLATE};
   private static final Block[] PLINTH = {Blocks.TUFF_BRICKS, Blocks.POLISHED_TUFF, Blocks.TUFF_BRICKS, Blocks.TUFF};
   /** The lost road's direction; the living road runs across it. */
   private static final double UX = 0.82, UZ = -0.57;

   private WasteCrossroads() {
   }

   static void build(WasteMediumA b) {
      road(b);
      plinth(b, -3, 12, 4);
      figure(b, new Turn(-3, 5, 12, N, false), 99);
      plinth(b, 12, 1, 4);
      figure(b, new Turn(12, 5, 1, W, false), 1);
      plinth(b, 3, -12, 4);
      figure(b, new Turn(3, 5, -12, S, false), 6);
      broken(b);
      // the eastern figure lies across the lost road, face down, its ring beside it
      figure(b, new Turn(12, b.ground(12, -4) + 2, -4, W, true), 13);
      ring(b, 15, b.ground(16, -14) + 1, -15);
      b.drift(-19, 12, 6, 5, 6, 2.6);
      b.drift(-14, -4, 6, 7, 5, 3.2);
      b.drift(0, -15, 7, 5, 4, 1.7);
      b.drift(19, -13, 5, 4, 5, 1.6);
      b.drift(8, 5, 4, 6, 3, 1.2);
      b.drift(-7, 14, 6, 6, 5, 1.6);
   }

   private static void road(WasteMediumA b) {
      for (int x = -20; x <= 20; x++) {
         for (int z = -20; z <= 20; z++) {
            double s = x * UX + z * UZ, t = Math.abs(z * UX - x * UZ), way = b.trail(x, z);
            if (way < 4.3 || t > 5) {
               continue;
            }
            int g = b.ground(x, z);
            double shows = 1.5 - Math.abs(s) / 17 + 0.6 * b.patch(x, 0, z, 5, 71);
            if (t <= 4) {
               if (shows > 0) {
                  b.put(x, g, z, b.mix(x, 0, z, LOST));
                  if (shows > 0.35) {
                     b.put(x, g + 1, z, WastePiece.AIR);
                  }
               }
            } else if (shows > 0.1 && b.patch(s, 0, z, 3, 72) < 0.35) {
               b.foot(x, g + 1, z, Blocks.POLISHED_DEEPSLATE, Blocks.COBBLED_DEEPSLATE, Blocks.POLISHED_DEEPSLATE);
            }
         }
      }
   }

   private static void plinth(WasteMediumA b, int cx, int cz, int high) {
      for (int x = -3; x <= 3; x++) {
         for (int z = -3; z <= 3; z++) {
            int m = Math.max(Math.abs(x), Math.abs(z));
            if (m == 3) {
               b.foot(cx + x, 0, cz + z, PLINTH);
               Direction in = Math.abs(x) == 3 ? x < 0 ? E : W : z < 0 ? S : N;
               b.put(cx + x, 1, cz + z, WasteMediumA.stair(Blocks.TUFF_BRICK_STAIRS, in, false));
               b.put(cx + x, high, cz + z, WasteMediumA.stair(Blocks.POLISHED_TUFF_STAIRS, in, true));
            } else {
               b.foot(cx + x, high, cz + z, PLINTH);
            }
         }
      }
      // a sunk panel on each side
      for (Direction d : new Direction[] {N, E, S, W}) {
         for (int h = 2; h < high; h++) {
            b.put(cx + d.getStepX() * 2, h, cz + d.getStepZ() * 2, h == 2 ? Blocks.CHISELED_TUFF_BRICKS : Blocks.CHISELED_TUFF);
         }
      }
   }

   /** The western plinth has split; the drift has nearly closed over it. Something was hidden in its hollow. */
   private static void broken(WasteMediumA b) {
      int cx = -12, cz = -1;
      for (int x = -2; x <= 2; x++) {
         for (int z = -2; z <= 2; z++) {
            int m = Math.max(Math.abs(x), Math.abs(z)), top = m == 2 ? (int) Math.round(3.2 - 0.7 * x - 0.3 * z + b.patch(x, 0, z, 2, 73)) : 0;
            b.foot(cx + x, Math.max(0, Math.min(4, top)), cz + z, PLINTH);
         }
      }
      b.air(cx - 1, 1, cz - 1, cx + 1, 4, cz + 1);
      b.air(cx + 2, 1, cz, cx + 3, 3, cz);
      b.chest(cx - 1, 1, cz, E, "cache");
      b.put(cx + 4, b.ground(cx + 4, cz + 3) + 1, cz + 3, WasteMediumA.stair(Blocks.POLISHED_TUFF_STAIRS, N, false));
      WasteWatch.rubble(b, cx + 3, cz + 3, 2.4, 1.5, Blocks.TUFF_BRICKS, Blocks.TUFF, Blocks.POLISHED_TUFF);
   }

   /** Turns the figure's own right, up and front into the piece's directions; lying: up points north along the ground. */
   private record Turn(int x, int h, int z, Direction front, boolean lying) {
      void put(WasteMediumA b, int right, int up, int fore, BlockState state) {
         if (this.lying) {
            // face down, head to the north
            b.put(this.x + right, this.h - fore, this.z - up, state);
            return;
         }
         Direction r = this.front.getClockWise();
         b.put(this.x + r.getStepX() * right + this.front.getStepX() * fore, this.h + up, this.z + r.getStepZ() * right + this.front.getStepZ() * fore, state);
      }

      /** Stairs only where the figure stands; lying, the shape is given in whole blocks. */
      void edge(WasteMediumA b, int right, int up, int fore, Direction high, boolean hanging) {
         if (this.lying) {
            return;
         }
         Direction world = Direction.from2DDataValue(high.get2DDataValue() + this.front.get2DDataValue());
         this.put(b, right, up, fore, WasteMediumA.stair(Blocks.ANDESITE_STAIRS, world, hanging));
      }

      void stone(WasteMediumA b, int right, int up, int fore) {
         // one stone throughout; its hem has darkened and a belt is cut finer
         this.put(b, right, up, fore, (up == 8 && Math.abs(right) < 3 ? Blocks.POLISHED_ANDESITE : up <= 1 + b.patch(right, up, fore, 2, 74) ? Blocks.ANDESITE : Blocks.STONE).defaultBlockState());
      }
   }

   /** The Waykeeper, 14 blocks to the hood's tip, the staff's ring at 19. `to`: where the stone has broken off. */
   private static void figure(WasteMediumA b, Turn t, int to) {
      // front is "south" for edges: S points out of the chest, N into it, E and W along the shoulders (E: its left)
      for (int h = 0; h <= Math.min(13, to); h++) {
         for (int r = -3; r <= 3; r++) {
            for (int d = -2; d <= 2; d++) {
               int a = Math.abs(r), v = Math.abs(d);
               boolean in = h <= 1 ? a <= 2 && a + v < 4
                     : h <= 7 ? a <= 1 && v <= 1 || a == 2 && (d == 0 || h <= 4 && v == 1) || a == 1 && d == 2 && h <= 4 || r == 0 && d == -2 && h <= 6
                     : h <= 9 ? a <= 2 && v <= 1 || a == 3 && d == 0
                     : h <= 12 ? a <= 1 && v <= 1 && !(a == 0 && d == 1 && h < 12)
                     : a == 0 && v <= 1 && d <= 0;
               if (in) {
                  t.stone(b, r, h, d);
               }
            }
         }
      }
      if (to < 9) {
         return;
      }
      // the dark under the hood
      t.put(b, 0, 10, 0, Blocks.POLISHED_BLACKSTONE.defaultBlockState());
      t.put(b, 0, 11, 0, Blocks.POLISHED_BLACKSTONE.defaultBlockState());
      // hem, folds, shoulders, brim and peak
      for (int r = -2; r <= 2; r++) {
         if (Math.abs(r) == 2) {
            t.edge(b, r, 0, 2, N, false);
            t.edge(b, r, 0, -2, S, false);
         }
         if (r != 0) {
            t.edge(b, r, 2, -2, S, false);
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         t.edge(b, side, 5, 2, N, false);
         t.edge(b, 2 * side, 5, 1, N, false);
         t.edge(b, 2 * side, 5, -1, S, false);
         t.edge(b, 2 * side, 7, 1, N, true);
         t.edge(b, 2 * side, 7, -1, S, true);
         t.edge(b, 2 * side, 2, 2, N, false);
      }
      t.edge(b, 0, 7, -2, S, false);
      for (int d = -1; d <= 1; d++) {
         t.edge(b, 3, 0, d, E, false);
         t.edge(b, -3, 0, d, W, false);
      }
      for (int side = -1; side <= 1; side += 2) {
         for (int d = -1; d <= 1; d++) {
            t.edge(b, 2 * side, 10, d, side > 0 ? E : W, false);
         }
         t.edge(b, side, 13, 0, side > 0 ? E : W, false);
      }
      t.edge(b, 0, 12, 2, N, true);
      t.edge(b, 0, 13, 1, N, false);
      t.edge(b, 0, 14, -1, N, false);
      if (t.lying) {
         return;
      }
      // the arm that points: along the shoulders, a long sleeve hanging from it
      for (int r = -4; r >= -7; r--) {
         t.stone(b, r, 8, 0);
      }
      t.edge(b, -8, 8, 0, W, true);
      t.stone(b, -3, 7, 0);
      t.stone(b, -4, 7, 0);
      t.stone(b, -5, 7, 0);
      t.edge(b, -6, 7, 0, W, true);
      t.stone(b, -4, 6, 0);
      t.edge(b, -5, 6, 0, W, true);
      t.edge(b, -4, 5, 0, W, true);
      t.edge(b, -4, 9, 0, W, false);
      // the other holds the staff before the shoulder
      t.stone(b, 2, 8, 2);
      t.stone(b, 3, 8, 1);
      t.stone(b, 3, 8, 2);
      t.stone(b, 3, 7, 1);
      for (int h = 0; h <= 14; h++) {
         if (h != 8) {
            t.put(b, 3, h, 2, h == 0 ? Blocks.POLISHED_DEEPSLATE.defaultBlockState() : Blocks.POLISHED_DEEPSLATE_WALL.defaultBlockState());
         }
      }
      for (int r = -2; r <= 2; r++) {
         for (int h = 0; h <= 4; h++) {
            int a = Math.abs(r), v = Math.abs(h - 2);
            if (Math.max(a, v) == 2 && a + v < 4 && !(r == -2 && h == 3)) { // the ring, one stone gone
               t.put(b, 3 + r, 15 + h, 2, Blocks.POLISHED_DEEPSLATE.defaultBlockState());
            }
         }
      }
   }

   /** A staff's ring in the ash, half sunk. */
   private static void ring(WasteMediumA b, int x, int h, int z) {
      for (int r = -2; r <= 2; r++) {
         for (int v = -1; v <= 2; v++) {
            int a = Math.abs(r), c = Math.abs(v);
            if (Math.max(a, c) == 2 && a + c < 4 || a == 2 && v == -1) {
               b.put(x + r, h + v, z, Blocks.POLISHED_DEEPSLATE);
            }
         }
      }
   }
}
