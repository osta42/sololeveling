package com.huntercampaign.chapters;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;

/** The last bend before the yard: three handcarts on the road, and the cutting through old slag that is not as cold as it should be. */
final class Chapter4Way extends Chapter4Kit {
   static final int R = 34;
   private final int[] high = new int[this.w * this.w];

   Chapter4Way(BlockPos zero, int[] land) {
      super(zero, R, -12, 30, land);
      for (int u = -R; u <= R; u++) {
         for (int v = -R; v <= R; v++) {
            this.high[(u + R) * this.w + v + R] = this.plan(u, v);
         }
      }
   }

   int high(int u, int v) {
      return Math.abs(u) > R || Math.abs(v) > R ? this.land(u, v) : this.high[(u + R) * this.w + v + R];
   }

   static int road(int u) {
      return (int)Math.round(2.2 * Math.sin(u / 11.0));
   }

   private int plan(int u, int v) {
      double n = this.land(u, v), q = R - Math.max(Math.abs(u), Math.abs(v)), line = this.land(-R, road(-R)) + (this.land(R, road(R)) - this.land(-R, road(-R))) * (u + R) / (2.0 * R);
      double side = Math.abs(v - road(u)), cut = smooth(-9, 0, u) * smooth(28, 20, u), bank = cut * (7 + 1.8 * patch(u, v, 6, 201)) * smooth(4, 9, side) * smooth(24, 15, side);
      double h = line + bank;
      h = h + (n - h) * (1 - cut) * smooth(5, 14, side);
      h = h + (n - h) * smooth(24, 31, side);
      return (int)Math.round(side <= 3 ? line : h + (n - h) * smooth(6, 0, q));
   }

   void all() {
      for (int u = -R; u <= R; u++) {
         for (int v = -R; v <= R; v++) {
            int h = this.high(u, v), n = this.land(u, v);
            double side = Math.abs(v - road(u));
            boolean road = side <= 2, slag = h > n + 1 || side > 3 && u > -8 && u < 26 && side < 20;
            if (h == n && !road && !slag) {
               continue;
            }
            for (int at = Math.max(this.down, Math.min(h, n) - 4); at <= h; at++) {
               double c = chance(u, at, v, 202);
               this.set(u, at, v, road && at == h ? of(c > 0.55 ? Blocks.PACKED_MUD : c > 0.25 ? Blocks.GRAVEL : Blocks.COARSE_DIRT) : slag ? Chapter4Shape.slag(u, at, v, at == h) : Chapter4Shape.rock(u, at, v));
            }
            for (int at = h + 1; at <= Math.max(h + 5, n + 2); at++) {
               this.set(u, at, v, AIR);
            }
         }
      }
      this.cart(-20, 0, Blocks.WAXED_EXPOSED_CUT_COPPER, Blocks.CAULDRON);
      this.cart(-13, 1, Blocks.RAW_IRON_BLOCK, Blocks.LANTERN);
      this.cart(-6, 0, Blocks.IRON_BLOCK, Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE);
      // a sign that somebody keeps this road: posts with lamps
      for (int u : new int[] {-30, -2, 29}) {
         int v = road(u) + 4, h = this.high(u, v);
         this.box(u, h + 1, v, u, h + 2, v, Blocks.SPRUCE_FENCE);
         this.set(u, h + 3, v, Blocks.LANTERN);
      }
   }

   /** A handcart on the side of the road, its shafts down. */
   private void cart(int u, int side, Block load, Block top) {
      int v = road(u) + (side == 0 ? -2 : 2), h = this.high(u, road(u)) + 1;
      for (int a = 0; a <= 2; a++) {
         for (int b = 0; b <= 1; b++) {
            int z = v + (side == 0 ? -b : b);
            this.set(u + a, h - 1, z, this.get(u + a, h - 1, z) == null ? of(Blocks.GRAVEL) : this.get(u + a, h - 1, z));
            this.set(u + a, h, z, top(Blocks.SPRUCE_SLAB));
            double c = chance(u + a, 2, z, 203);
            this.set(u + a, h + 1, z, a == 1 ? of(load) : of(c > 0.5 ? Blocks.BARREL : c > 0.25 ? Blocks.WAXED_COPPER_BLOCK : Blocks.RAW_IRON_BLOCK));
            this.set(u + a, h + 2, z, a == 1 && b == 0 ? of(top) : a == 0 && b == 1 ? of(Blocks.IRON_BARS) : AIR);
         }
         BlockState board = of(Blocks.SPRUCE_TRAPDOOR).setValue(TrapDoorBlock.OPEN, true);
         this.set(u + a, h + 1, v + (side == 0 ? 1 : -1), a == 1 ? AIR : board.setValue(TrapDoorBlock.FACING, side == 0 ? S : N));
      }
      for (int b : new int[] {v + (side == 0 ? 1 : -1), v + (side == 0 ? -2 : 2)}) { // wheels
         this.set(u + 1, h, b, of(Blocks.DARK_OAK_TRAPDOOR).setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.FACING, b > v ? S : N));
      }
      this.set(u + 3, h, v, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X));
   }
}
