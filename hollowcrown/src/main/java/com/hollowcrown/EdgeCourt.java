package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;

/**
 * verdant-edge: a ruined courtyard. Three sides of a cloister round a paved court: the left walk still has most of its slate
 * roof, the back is a high gable with an empty window standing over the waygate, the right is column stumps. The road was
 * laid through later, across one corner. The hunters live in the walk and in one tent among the stumps.
 */
final class EdgeCourt {
   static final EdgeRuins.Stone OLD = new EdgeRuins.Stone(EdgeRuins.b(Blocks.STONE_BRICKS), EdgeRuins.b(Blocks.ANDESITE), EdgeRuins.b(Blocks.CRACKED_STONE_BRICKS),
         EdgeRuins.b(Blocks.TUFF_BRICKS), EdgeRuins.b(Blocks.COBBLESTONE), EdgeRuins.b(Blocks.ANDESITE), EdgeRuins.b(Blocks.POLISHED_DIORITE),
         EdgeRuins.b(Blocks.STONE_BRICK_STAIRS), EdgeRuins.b(Blocks.STONE_BRICK_SLAB));

   private EdgeCourt() {
   }

   /** The arcade: a pier every four blocks, pointed arches between, a string course over them. */
   private static boolean arcade(int t, int dy) {
      int k = Math.floorMod(t, 4);
      return k == 0 || dy > 5 || dy == 5 && k != 2 || dy == 4 && false;
   }

   /** The great window: pointed, five wide, with a mullion. */
   private static boolean window(int u, int dy) {
      int half = dy < 4 ? -1 : dy <= 9 ? 3 : dy == 10 ? 2 : dy == 11 ? 2 : dy == 12 ? 1 : dy == 13 ? 0 : -1;
      return Math.abs(u) <= half;
   }

   static void draw(EdgeRuins c) {
      c.worn(EdgeRuins.b(Blocks.STONE_BRICKS), EdgeRuins.b(Blocks.CRACKED_STONE_BRICKS));
      // the court's paving, whole in places
      for (int u = -15; u <= 15; u++) {
         for (int v = -14; v <= 12; v++) {
            boolean walk = u <= -12 && v <= 8 || v <= -12 && u <= 7;
            double n = c.patch(u, v, 5.5, 541);
            if (n > (walk ? -0.35 : 0.2)) {
               boolean line = Math.floorMod(u, 4) == 0 || Math.floorMod(v, 4) == 0;
               c.floor(u, v, line ? EdgeRuins.b(Blocks.POLISHED_ANDESITE) : c.patch(u, v, 2, 542) > 0.3 ? EdgeRuins.b(Blocks.CRACKED_STONE_BRICKS) : EdgeRuins.b(Blocks.STONE_BRICKS));
            }
            if (walk) {
               c.keep(u, v);
            }
         }
      }
      // the left walk's outer wall, with a blocked and a broken doorway's gap at its front end
      c.mass(OLD, -17, -16, -17, 11, 10, (u, dy, v) -> u == -16 || dy <= 2 || Math.floorMod(v, 4) == 0 && dy <= 7,
            (u, v) -> c.line(v, u, v, 0.8, -17, 10.2, -6, 9.6, -1, 7.4, 1, 8.8, 5, 6.2, 8, 3.0, 11, 1.0), (u, dy, v) -> dy == 9 && u == -16);
      // its arcade
      c.mass(OLD, -11, -11, -12, 8, 7, (u, dy, v) -> arcade(v, dy), (u, v) -> c.line(v, u, v, 0.4, -12, 7, 1, 7, 3, 6.4, 5, 4.2, 8, 3.2),
            (u, dy, v) -> dy == 6 || Math.floorMod(v, 4) == 0 && dy == 3);
      // the back: the gable with its window, and the wall running off to the broken corner
      c.mass(OLD, -15, 9, -17, -16, 19, (u, dy, v) -> {
         if (Math.abs(u) <= 7) {
            if (Math.abs(u) >= 6 && dy <= 13) {
               return true; // buttresses either side
            }
            return v == -16 && !window(u, dy) && dy <= 19 - Math.abs(u) || v == -17 && dy <= 3;
         }
         return dy <= 9 && (v == -16 || dy <= 2);
      }, (u, v) -> c.line(u, u, v, 0.7, -15, 9.4, -9, 8.6, -7, 13, -6, 14.4, -4, 16.2, 0, 19.4, 2, 17.0, 4, 13.6, 6, 11.4, 7, 8.6, 8, 4.0, 9, 1.4),
            (u, dy, v) -> v == -16 && Math.abs(u) <= 5 && !window(u, dy) && (window(u - 1, dy) || window(u + 1, dy) || window(u, dy - 1)));
      // tracery: a mullion and what is left of the bars
      for (int dy = 4; dy <= 10; dy++) {
         c.set(0, dy, -16, EdgeRuins.b(Blocks.STONE_BRICK_WALL));
      }
      for (int[] t : new int[][] {{-2, 9}, {-1, 9}, {1, 9}, {-1, 10}, {-2, 8}, {-1, 11}, {0, 11}, {0, 12}, {1, 10}}) {
         if (c.free(t[0], t[1], -16)) {
            c.set(t[0], t[1], -16, EdgeRuins.b(Blocks.STONE_BRICK_WALL));
         }
      }
      // the back arcade: two bays by the left corner, then stumps before the window
      c.mass(OLD, -10, 7, -12, -12, 7, (u, dy, v) -> arcade(u + 1, dy) || u == -10, (u, v) -> c.line(u, u, v, 0.4, -10, 7, -6, 6.4, -5, 4.4, -3, 2.2, 1, 1.4, 5, 2.6, 7, 1),
            (u, dy, v) -> dy == 6);
      // the slates over the left walk, holed
      for (int v = -15; v <= 7; v++) {
         for (int k = 0; k <= 5; k++) {
            int u = -15 + k, dy = 9 - k / 1;
            if (k > 3 || c.patch(u, v, 3.0, 543) > 0.38 - (v > 2 ? (v - 2) * 0.16 : 0)) {
               continue;
            }
            c.set(u, dy + 1, v, EdgeRuins.b(c.patch(u, v, 2.2, 544) > 0.3 ? Blocks.COBBLED_DEEPSLATE_STAIRS : Blocks.DEEPSLATE_TILE_STAIRS).setValue(StairBlock.FACING, Direction.WEST));
         }
      }
      for (int v = -12; v <= 4; v += 4) {
         for (int k = 0; k < 4; k++) {
            c.set(-15 + k, 9 - k, v, EdgeRuins.axis(EdgeRuins.DARK, Direction.Axis.X)); // rafters
         }
      }
      // the right side: stumps, a length of low wall, columns lying in drums
      c.mass(OLD, 16, 17, -4, 11, 5, (u, dy, v) -> u == 16 || dy <= 1, (u, v) -> c.line(v, u, v, 0.8, -4, 1.0, 0, 2.6, 5, 4.4, 8, 2.6, 11, 1.0));
      int[] tall = {2, 5, 1, 4};
      for (int i = 0; i < 4; i++) {
         int v = -3 + i * 4, h = tall[i];
         c.mass(OLD, 11, 11, v, v, 6, (u, dy, w) -> true, (u, w) -> h, (u, dy, w) -> dy == 3);
      }
      for (int u = 7; u <= 10; u++) {
         c.set(u, 1, 11, EdgeRuins.axis(EdgeRuins.b(Blocks.POLISHED_BASALT), Direction.Axis.X));
      }
      c.rubble(OLD, 9.5, -14.5, 2.0, 1.6, 1.7);
      c.rubble(OLD, 6, -14.5, 2.4, 1.6, 2.0);
      c.rubble(OLD, -14, 9.5, 2.6, 2.0, 1.6);
      c.rubble(OLD, 14, 11, 2.4, 1.8, 1.5);

      // ---- the hunters: in the walk, and among the stumps
      c.bed(-15, -10, Direction.EAST, Blocks.BROWN_CARPET);
      c.bed(-15, -8, Direction.EAST, Blocks.GRAY_CARPET);
      c.bed(-15, -2, Direction.EAST, Blocks.BROWN_CARPET);
      c.barrel(-15, -5, 2);
      c.barrel(-15, -4, 1);
      c.box(-15, 1, 2);
      c.box(-15, 2, 1);
      // canvas hung in two of the arches against the wind
      for (int v0 : new int[] {-11, -3}) {
         for (int v = v0; v < v0 + 3; v++) {
            for (int dy = v == v0 + 1 && v0 == -3 ? 4 : 2; dy <= 4; dy++) {
               if (c.free(-11, dy, v)) {
                  c.set(-11, dy, v, dy == 2 ? EdgeRuins.WORN : EdgeRuins.CLOTH);
               }
            }
         }
      }
      c.set(-13, 6, -8, EdgeRuins.HANGING);
      c.set(-13, 6, 0, EdgeRuins.HANGING);
      c.ridge(13, 3, false, true, 2, false, 3);
      c.rack(5, 13, true, 4);
      c.lamp(-3, 13, Direction.WEST);
      c.lamp(10, -8, Direction.WEST);
      c.bannerPole(-4, 15);
      c.bannerPole(3, 15);
      c.wallBanner(-6, 7, -15);
      c.wallBanner(6, 7, -15);
      c.stake(-15, 15);
      c.stake(-5, 17);

      c.post(0, 3);
      c.post(-8, 8);
      c.post(6, 8);
      c.post(-8, 0);
      c.post(-7, -8);
      c.post(0, -9);
      c.post(8, -6);
      c.post(8, 2);
      c.post(1, 11);
   }
}
