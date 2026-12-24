package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * pass-edge: a ruined gatehouse, occupied. Two drum towers once held a gate passage between them; the road still runs
 * through it. The right drum stands, torn open down its inner side; the left is a stump in its own rubble; the arch
 * between hangs on by its outer ring. The hunters hung canvas in the passage and pitched two tents behind the gate.
 */
final class EdgeGatehouse {
   static final EdgeRuins.Stone OLD = new EdgeRuins.Stone(EdgeRuins.b(Blocks.TUFF_BRICKS), EdgeRuins.b(Blocks.STONE_BRICKS), EdgeRuins.b(Blocks.CRACKED_STONE_BRICKS),
         EdgeRuins.b(Blocks.COBBLED_DEEPSLATE), EdgeRuins.b(Blocks.COBBLESTONE), EdgeRuins.b(Blocks.TUFF), EdgeRuins.b(Blocks.POLISHED_DEEPSLATE),
         EdgeRuins.b(Blocks.TUFF_BRICK_STAIRS), EdgeRuins.b(Blocks.TUFF_BRICK_SLAB));
   /** The passage's middle, on the road; the drums' middles and radius. */
   private static final int GATE = 4, RIGHT = 12, LEFT = -4, DEEP = 12;
   private static final double R = 4.7;

   private EdgeGatehouse() {
   }

   private static boolean drum(int u, int v, int cu, double r) {
      return (u - cu) * (u - cu) + (v - DEEP) * (v - DEEP) <= r * r;
   }

   /** The gate's opening: seven wide, a round arch. */
   private static boolean opening(int u, int dy, double wide, double rise) {
      double du = (u - GATE) / wide, up = Math.max(0, dy - 4) / rise;
      return Math.pow(Math.abs(du), 2.6) + Math.pow(up, 2.6) < 1;
   }

   static void draw(EdgeRuins c) {
      c.worn(EdgeRuins.b(Blocks.CRACKED_STONE_BRICKS), EdgeRuins.b(Blocks.COBBLESTONE));
      // the wall that ran on to both sides, robbed to its foot
      c.mass(OLD, -17, -8, 11, 14, 7, (u, dy, v) -> v < 14 || dy <= 2, (u, v) -> c.line(u, u, v, 1.1, -17, 1.2, -13, 2.2, -8, 4.6));
      // the left drum: a stump, its floor open to the sky
      c.mass(OLD, -9, 1, 7, 17, 9, (u, dy, v) -> drum(u, v, LEFT, dy <= 2 ? R + 0.5 : R) && !(drum(u, v, LEFT, 2.7) && dy > 1)
            && !(v < 10 && Math.abs(u - LEFT) <= 1 && dy <= 4), (u, v) -> c.line(u + (v - DEEP) * 0.7, u, v, 1.1, -10, 1.5, -5, 3.0, -1, 5.0, 3, 8.6));
      // the gate block: its outer ring whole, the vault behind it fallen in from the left
      c.mass(OLD, 0, 8, 10, 15, 14, (u, dy, v) -> !opening(u, dy, 3.6, 4.4) && !(v == 13 && u >= 1 && u <= 7 && dy > 4),
            (u, v) -> v >= 14 ? c.line(u, u, v, 0.7, 0, 8.7, 2, 9.4, 5, 10.0, 7, 12.0, 8, 13.5) : c.line(u, u, v, 0.9, 0, 6.5, 2, 6.2, 4, 7.6, 6, 10.4, 8, 12.5),
            (u, dy, v) -> v != 13 && opening(u, dy, 4.7, 5.5) && dy > 4 || dy == 4 && (u == 0 || u == 8));
      // the right drum, broken from its outer shoulder down to the passage
      EdgeRuins.Shape tower = (u, dy, v) -> {
         if (!drum(u, v, RIGHT, dy <= 2 ? R + 0.5 : dy == 16 ? R + 0.6 : R)) {
            return false;
         }
         if (drum(u, v, RIGHT, 2.7)) {
            return false;
         }
         if (dy <= 3 && v < 10 && Math.abs(u - RIGHT) <= 1 && !(dy == 3 && u != RIGHT)) {
            return false; // the door, from the camp's side
         }
         if ((dy == 6 || dy == 7 || dy == 12 || dy == 13) && (u == RIGHT && v > DEEP || v == DEEP && u > RIGHT)) {
            return false; // arrow slits
         }
         return dy < 18 || (Math.floorMod(u + v, 3) != 0); // what is left of the battlements
      };
      c.mass(OLD, 7, 17, 7, 17, 19, tower, (u, v) -> c.line((u - RIGHT) * 0.75 + (v - DEEP) * 0.55, u, v, 0.8, -6, 9.5, -3, 11.0, -1, 13.0, 1, 17.4, 2, 19, 6, 19.4),
            (u, dy, v) -> dy == 10 || dy == 16);
      // the vault and the left drum came down inward and to the front
      c.rubble(OLD, -9.5, 15.5, 3.4, 2.4, 2.2);
      c.rubble(OLD, -4, 12, 2.8, 2.8, 1.8);
      c.rubble(OLD, -0.5, 8.4, 2.0, 1.6, 1.3);
      // the portcullis, jammed in its slot with two bars gone
      for (int u = 3; u <= 7; u++) {
         for (int dy = 7; dy <= 9; dy++) {
            if (dy == 9 || u >= 5 || dy == 8 && u == 4) {
               if (c.free(u, dy, 13)) {
                  c.set(u, dy, 13, EdgeRuins.BARS);
               }
            }
         }
      }

      // ---- the hunters
      // a floor in the right drum, reached by a ladder, and canvas over its broken top
      for (int u = 9; u <= 15; u++) {
         for (int v = 9; v <= 15; v++) {
            if (drum(u, v, RIGHT, 2.7)) {
               boolean hatch = u == RIGHT && v == 14;
               c.floor(u, v, EdgeRuins.b(Blocks.COBBLESTONE));
               c.keep(u, v);
               for (int dy = 9; dy <= 9; dy++) {
                  c.set(u, dy, v, hatch ? EdgeRuins.AIR : EdgeRuins.PLANK);
               }
            }
         }
      }
      c.ladder(RIGHT, 1, 9, 14, Direction.NORTH);
      c.set(13, 10, 13, EdgeRuins.BARREL);
      c.set(10, 10, 13, EdgeRuins.b(Blocks.BROWN_CARPET));
      c.set(10, 10, 12, EdgeRuins.b(Blocks.WHITE_CARPET));
      c.set(11, 8, 12, EdgeRuins.HANGING);
      // canvas along the left side of the passage; the road keeps the right
      c.sheet(1, 10, Direction.EAST, 3, 3, 4, 1, false);
      c.bed(1, 11, Direction.NORTH, Blocks.BROWN_CARPET);
      c.barrel(1, 12, 1);
      c.ridge(-12, 1, false, true, 3, false, 2);
      c.ridge(13, -5, true, false, 3, true, 3);
      c.box(10, 4, 1);
      c.box(9, 5, 2);
      c.barrel(9, 4, 1);
      c.rack(-9, -8, true, 4);
      c.lamp(-8, 7, Direction.EAST);
      c.lamp(9, -10, Direction.EAST);
      c.wallBanner(0, 6, 16);
      c.wallBanner(8, 6, 16);
      c.bannerPole(-6, -11);
      c.stake(-1, 17);
      c.stake(10, 17);

      c.post(0, 3);
      c.post(5, 8);
      c.post(-6, 4);
      c.post(7, 1);
      c.post(-8, -5);
      c.post(6, -8);
      c.post(-1, -6);
      c.post(-3, -11);
      c.post(8, -1);
   }
}
