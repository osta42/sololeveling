package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The ash shrine: one tall pointed frame of pale stone standing free on a round stepped floor, a soul flame in a bowl
 * under it and a lantern in its opening, so its blue shows as far as the road. A half ring of broken wall holds off the wind.
 */
final class WasteShrine {
   private static final Direction N = Direction.NORTH, E = Direction.EAST, S = Direction.SOUTH, W = Direction.WEST;
   private static final Block[] PALE = {Blocks.BONE_BLOCK, Blocks.BONE_BLOCK, Blocks.CALCITE, Blocks.BONE_BLOCK};
   private static final Block[] WORN = {Blocks.POLISHED_ANDESITE, Blocks.ANDESITE, Blocks.TUFF_BRICKS, Blocks.ANDESITE};
   /** The wall behind is greyer, so the frame stands out of it. */
   private static final Block[] GREY = {Blocks.STONE_BRICKS, Blocks.POLISHED_ANDESITE, Blocks.CRACKED_STONE_BRICKS, Blocks.ANDESITE};
   private static final Block[] FLOOR = {Blocks.POLISHED_ANDESITE, Blocks.SMOOTH_STONE, Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS};

   private WasteShrine() {
   }

   static void build(WasteMediumA b) {
      floor(b);
      wall(b);
      frame(b);
      columns(b);
      // the way in from the road: flags, two pairs of low posts
      for (int x = 9; x <= 18; x++) {
         for (int z = -2; z <= 2; z++) {
            if (Math.abs(z) + 1.6 * b.patch(x, 0, z, 2.5, 41) + (x - 9) * 0.09 < 2) {
               int g = b.ground(x, z);
               b.put(x, g, z, b.mix(x, g, z, FLOOR));
            }
         }
      }
      for (int x = 13; x <= 17; x += 4) {
         for (int z = -4; z <= 4; z += 8) {
            int g = b.ground(x, z);
            b.foot(x, g + 1, z, WORN);
            if (x == 13 || z > 0) {
               b.put(x, g + 2, z, Blocks.ANDESITE_WALL);
               b.put(x, g + 3, z, x == 13 ? candle(z > 0 ? 3 : 2) : WastePiece.AIR);
            }
         }
      }
      b.drift(-12.5, 0, 6, 3.4, 12, 5.2);
      b.drift(-9, 11, 7, 5, 4.5, 2.6);
      b.drift(-6, -12, 7, 5, 4, 2);
      b.drift(10, 12, 6, 4, 4, 1.3);
   }

   private static BlockState candle(int count) {
      return Blocks.LIGHT_BLUE_CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, count).setValue(CandleBlock.LIT, true);
   }

   private static void floor(WasteMediumA b) {
      for (int x = -10; x <= 10; x++) {
         for (int z = -10; z <= 10; z++) {
            double r = Math.hypot(x, z);
            if (r > 10.3) {
               continue;
            }
            b.foot(x, 0, z, FLOOR);
            if (r <= 9.3) {
               for (int h = 1; h <= Math.min(4, b.ground(x, z)); h++) {
                  b.put(x, h, z, WastePiece.AIR);
               }
            }
            if (r <= 6.3) {
               b.put(x, 1, z, r <= 3.8 ? b.mix(x, 1, z, WORN) : b.mix(x, 1, z, FLOOR));
            } else if (r <= 7.4) {
               b.put(x, 1, z, WasteMediumA.slab(Blocks.POLISHED_ANDESITE_SLAB, false));
            }
            if (r <= 3.9) {
               b.put(x, 2, z, b.mix(x, 2, z, WORN));
            } else if (r <= 5.1) {
               b.put(x, 2, z, WasteMediumA.slab(Blocks.POLISHED_ANDESITE_SLAB, false));
            }
         }
      }
      // candles on the lower step, gathered towards the flame's west side where the wall shelters them
      int[][] at = {{-6, 0, 4}, {-5, 3, 2}, {-5, -3, 3}, {-3, 5, 1}, {-3, -5, 2}, {0, 6, 3}, {3, -5, 1}, {5, 3, 2}, {5, -3, 1}};
      for (int[] c : at) {
         b.put(c[0], 2, c[1], candle(c[2]));
      }
   }

   /** The half ring: highest in the west, down to knee height at its ends, a pointed niche between every two ribs. */
   private static void wall(WasteMediumA b) {
      for (int x = -13; x <= 4; x++) {
         for (int z = -13; z <= 13; z++) {
            double r = Math.hypot(x, z), a = Math.toDegrees(Math.atan2(z, -x)), off = Math.abs(a);
            if (r < 9.4 || r > 12.4 || off > 101) {
               continue;
            }
            double top = 9.2 - 7.4 * Math.pow(off / 101, 2.2) + 1.5 * b.patch(x, 0, z, 3, 51) - (a > 38 && a < 62 ? 3.4 : 0);
            double step = a / 24 - Math.rint(a / 24), rib = Math.abs(step) * 24 * Math.PI / 180 * 10; // blocks from the nearest rib
            boolean inner = r < 10.4, outer = r > 11.6;
            for (int h = 1; h <= top; h++) {
               boolean stone;
               if (inner) {
                  stone = rib < 0.75 || h == 8;
               } else if (outer) {
                  stone = h <= 2 || rib < 0.9 && h <= 5;
               } else {
                  double half = h <= 4 ? 1.3 : h == 5 ? 0.8 : 0;
                  stone = r > 11 || 2.09 - rib > half || h < 2;
               }
               if (stone) {
                  b.put(x, h, z, h <= 2 ? b.mix(x, h, z, WORN) : inner ? Blocks.POLISHED_ANDESITE.defaultBlockState() : b.mix(x, h, z, GREY));
               }
            }
            if (!inner) {
               b.foot(x, 0, z, WORN);
            }
         }
      }
      // what the middle niches hold
      b.put(-10, 1, 0, Blocks.POLISHED_ANDESITE);
      for (int i = -2; i <= 2; i++) {
         double a = Math.toRadians(24 * (i + 0.5));
         int x = (int) Math.round(-10.6 * Math.cos(a)), z = (int) Math.round(10.6 * Math.sin(a));
         if (i != 1 && b.solid(x, 1, z) && !b.solid(x, 2, z)) {
            b.put(x, 2, z, candle(i == 0 ? 3 : 2));
         }
      }
      b.chest(-8, 1, 0, E, "ruin");
   }

   private static boolean stone(WasteMediumA b, int x, int h, int z) {
      BlockState s = b.at(x, h, z);
      return s != null && !(s.getBlock() instanceof net.minecraft.world.level.block.StairBlock) && !s.isAir();
   }

   private static double open(double h) {
      return h <= 9 ? 3.4 : Math.sqrt(Math.max(0, 70.6 - (h - 9) * (h - 9))) - 5;
   }

   private static void frame(WasteMediumA b) {
      for (int s = -1; s <= 1; s += 2) {
         b.box(-1, 2, 4 * s, 1, 2, 5 * s, Blocks.POLISHED_ANDESITE.defaultBlockState()); // whole stone under the legs, not the step's slabs
      }
      for (int h = 3; h <= 20; h++) {
         double in = open(h), out = h <= 9 ? 5.4 : Math.sqrt(Math.max(0, 108.2 - (h - 9) * (h - 9))) - 5;
         for (int z = -7; z <= 7; z++) {
            double az = Math.abs(z);
            if (az > out || az <= in && !(in < 0.5 && z == 0)) {
               continue;
            }
            boolean rim = az > out - 1.05, lip = az <= in + 1.05;
            // the south shoulder has lost its outer course
            boolean lost = z > 0 && rim && !lip && h >= 10 + 1.5 * b.patch(0, h, z, 2, 61) && h <= 16;
            if (lost) {
               continue;
            }
            b.put(0, h, z, h <= 4 ? b.mix(0, h, z, WORN) : b.mix(0, h, z, PALE));
            if (rim || h <= 4) {
               b.put(-1, h, z, h <= 4 ? b.mix(-1, h, z, WORN) : b.mix(-1, h, z, PALE));
               b.put(1, h, z, h <= 4 ? b.mix(1, h, z, WORN) : b.mix(1, h, z, PALE));
            }
         }
      }
      // both curves of the arch are smoothed with stairs
      for (int h = 8; h <= 20; h++) {
         for (int z = -6; z <= 6; z++) {
            for (int x = -1; x <= 1; x++) {
               if (z == 0 || b.at(x, h, z) != null) {
                  continue;
               }
               Direction in = z > 0 ? N : S;
               boolean toMiddle = stone(b, x, h, z + in.getStepZ()), toSide = stone(b, x, h, z - in.getStepZ());
               if (toMiddle && stone(b, x, h - 1, z)) {
                  b.put(x, h, z, WasteMediumA.stair(Blocks.SMOOTH_SANDSTONE_STAIRS, in, false));
               } else if (toSide && stone(b, x, h + 1, z)) {
                  b.put(x, h, z, WasteMediumA.stair(Blocks.SMOOTH_SANDSTONE_STAIRS, in.getOpposite(), true));
               }
            }
         }
      }
      // capitals where the curve springs, a stepped foot on both sides
      for (int s = -1; s <= 1; s += 2) {
         for (int x = -1; x <= 1; x++) {
            b.put(x, 9, 4 * s, Blocks.POLISHED_ANDESITE);
            b.put(x, 9, 3 * s, WasteMediumA.stair(Blocks.POLISHED_ANDESITE_STAIRS, s > 0 ? S : N, true));
            b.put(x, 5, 4 * s, WasteMediumA.stair(Blocks.POLISHED_ANDESITE_STAIRS, x < 0 ? E : x > 0 ? W : s > 0 ? S : N, false));
            for (int h = 1; h <= 5; h++) {
               b.put(x, h, 6 * s, b.mix(x, h, 6 * s, WORN));
            }
            b.put(x, 6, 6 * s, WasteMediumA.stair(Blocks.POLISHED_ANDESITE_STAIRS, s > 0 ? N : S, false));
         }
      }
      b.put(0, 6, 4, Blocks.BONE_BLOCK);
      b.put(0, 6, -4, Blocks.BONE_BLOCK);
      // the lantern on its chain
      int apex = 20;
      while (b.at(0, apex, 0) == null || !b.solid(0, apex - 1, 0) && b.at(0, apex, 0) == null) {
         apex--;
      }
      while (b.solid(0, apex, 0)) {
         apex--;
      }
      for (int h = apex; h > 10; h--) {
         b.put(0, h, 0, Blocks.CHAIN);
      }
      b.put(0, 10, 0, Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      // the bowl and its flame
      b.put(0, 3, 0, Blocks.CHISELED_TUFF);
      b.put(0, 4, 0, Blocks.SOUL_SOIL);
      b.put(1, 4, 0, WasteMediumA.stair(Blocks.POLISHED_ANDESITE_STAIRS, W, true));
      b.put(-1, 4, 0, WasteMediumA.stair(Blocks.POLISHED_ANDESITE_STAIRS, E, true));
      b.put(0, 4, 1, WasteMediumA.stair(Blocks.POLISHED_ANDESITE_STAIRS, N, true));
      b.put(0, 4, -1, WasteMediumA.stair(Blocks.POLISHED_ANDESITE_STAIRS, S, true));
      b.put(0, 5, 0, Blocks.SOUL_FIRE);
   }

   /** The other half of the ring was a row of columns. Two stumps, one still tall, one lying in the ash. */
   private static void columns(WasteMediumA b) {
      int[][] at = {{4, -10, 7}, {4, 10, 3}, {9, -7, 2}, {8, 7, 5}};
      for (int[] c : at) {
         for (int dx = 0; dx < 2; dx++) {
            for (int dz = 0; dz < 2; dz++) {
               int x = c[0] + dx, z = c[1] + dz;
               b.foot(x, 1, z, WORN);
               for (int h = 2; h <= c[2] - (dx * dz); h++) {
                  b.put(x, h, z, b.mix(x, h, z, PALE));
               }
            }
         }
         for (int i = -1; i <= 2; i++) {
            b.put(c[0] + i, 1, c[1] - 1, WasteMediumA.stair(Blocks.POLISHED_ANDESITE_STAIRS, S, false));
            b.put(c[0] + i, 1, c[1] + 2, WasteMediumA.stair(Blocks.POLISHED_ANDESITE_STAIRS, N, false));
            if (i == 0 || i == 1) {
               b.put(c[0] - 1, 1, c[1] + i, WasteMediumA.stair(Blocks.POLISHED_ANDESITE_STAIRS, E, false));
               b.put(c[0] + 2, 1, c[1] + i, WasteMediumA.stair(Blocks.POLISHED_ANDESITE_STAIRS, W, false));
            }
            for (int[] z : new int[][] {{-1}, {2}}) {
               b.foot(c[0] + i, 0, c[1] + z[0], WORN);
            }
            b.foot(c[0] - 1, 0, c[1] + Math.floorMod(i, 2), WORN);
            b.foot(c[0] + 2, 0, c[1] + Math.floorMod(i, 2), WORN);
         }
      }
      // the drums of the one that fell, in a line outwards
      for (int i = 0; i < 9; i++) {
         if (i == 3 || i == 6) {
            continue;
         }
         int x = 6 + i / 3 + (i > 6 ? 1 : 0), z = -(9 + i);
         for (int dx = 0; dx < 2; dx++) {
            int g = b.ground(x + dx, z);
            b.soft(x + 1 + dx, g + 1, z, WasteMediumA.log(Blocks.BONE_BLOCK, Direction.Axis.Z));
            if (i < 6) {
               b.soft(x + 1 + dx, g + 2, z, b.mix(x, 2, z, PALE));
            }
         }
      }
   }
}
