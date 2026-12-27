package com.hollowcrown;

import java.util.List;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;

/** The south-east beacon, among the craters: an open timber frame on four black stone feet, with a stair inside it and a boarded cabin on top. */
final class WasteSiteBeaconSouthEast extends WasteBeacon {
   WasteSiteBeaconSouthEast() {
      super("beacon-south-east", 21, 26);
   }

   @Override
   List<Guards> companies() {
      return List.of(new Guards(false, WasteHostiles.IMP, WasteHostiles.IMP));
   }

   @Override
   void build(WasteKit k) {
      int g = k.y0, f = g + this.room, r = g + this.roof;
      WasteKit.Stuff black = k.worn(Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS, Blocks.BLACKSTONE);
      WasteKit.Stuff boards = k.worn(Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.DARK_OAK_PLANKS);
      for (int x = -3; x <= 3; x++) {
         for (int z = -3; z <= 3; z++) {
            k.keep(x, z);
            k.foot(x, z, g, k.worn(Blocks.SMOOTH_BASALT, Blocks.COBBLED_DEEPSLATE, Blocks.BLACKSTONE));
         }
      }
      // four feet, a strut from each to the frame, and crossed timbers on every side
      for (int sx = -1; sx <= 1; sx += 2) {
         for (int sz = -1; sz <= 1; sz += 2) {
            for (int a = 5; a <= 7; a++) {
               for (int b = 5; b <= 7; b++) {
                  int high = a == 6 && b == 6 ? 4 : a != 6 && b != 6 ? 2 : 3;
                  for (int h = 0; h <= high; h++) {
                     k.foot(sx * a, sz * b, g + h, black);
                  }
               }
            }
            k.beam(sx * 6, g + 4, sz * 6, sx * 4, g + 18, sz * 4, Blocks.DARK_OAK_LOG);
            for (int h = 0; h < this.room; h++) {
               k.set(sx * 3, g + h, sz * 3, WasteKit.log(Blocks.STRIPPED_DARK_OAK_LOG, Y));
            }
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         for (int[] span : new int[][] {{5, 11}, {12, 18}}) {
            double a = 5.6 - span[0] * 0.09, b = 5.6 - span[1] * 0.09;
            k.beam(-a, g + span[0], side * a, b, g + span[1], side * b, Blocks.SPRUCE_LOG);
            k.beam(a, g + span[0], side * a, -b, g + span[1], side * b, Blocks.SPRUCE_LOG);
            k.beam(side * a, g + span[0], -a, side * b, g + span[1], b, Blocks.SPRUCE_LOG);
            k.beam(side * a, g + span[0], a, side * b, g + span[1], -b, Blocks.SPRUCE_LOG);
         }
         for (int h : new int[] {5, 11, 18}) {
            int o = h == 5 ? 5 : 4;
            for (int i = -o; i <= o; i++) {
               k.set(i, g + h, side * o, WasteKit.log(Blocks.DARK_OAK_LOG, X));
               k.set(side * o, g + h, i, WasteKit.log(Blocks.DARK_OAK_LOG, Z));
            }
         }
      }
      // the stair, with a rail along the frame
      winding(k, 0, 0, g, 7, Blocks.SPRUCE_STAIRS, boards);
      for (int h = 0; h < this.room; h++) {
         k.set(0, g + h, 0, WasteKit.log(Blocks.STRIPPED_SPRUCE_LOG, Y));
         if (h > 0 && h % 3 == 0) {
            // what carries each landing
            int corner = (h / 3 - 1) % 4, x = corner == 0 || corner == 3 ? -1 : 1, z = corner < 2 ? -1 : 1;
            k.set(3 * x, g + h, 2 * z, WasteKit.log(Blocks.DARK_OAK_LOG, X));
            k.set(2 * x, g + h, 3 * z, WasteKit.log(Blocks.DARK_OAK_LOG, Z));
            k.set(3 * x, g + h + 1, 2 * z, Blocks.SPRUCE_FENCE);
            k.set(2 * x, g + h + 1, 3 * z, Blocks.SPRUCE_FENCE);
         }
      }
      // the cabin: boards to the breast, open above, shut to the north and east where the ash comes from
      for (int x = -5; x <= 5; x++) {
         for (int z = -5; z <= 5; z++) {
            int m = Math.max(Math.abs(x), Math.abs(z)), n = Math.min(Math.abs(x), Math.abs(z));
            boolean well = x == 2 && z >= -2 && z <= 1;
            if (m <= 4 && !well) {
               k.set(x, f, z, m == 4 ? WasteKit.log(Blocks.DARK_OAK_LOG, Math.abs(z) == 4 ? X : Z) : boards.at(x, f, z));
            } else if (m == 5 && n % 2 == 0 && n < 5) {
               k.set(x, f, z, WasteKit.log(Blocks.DARK_OAK_LOG, Math.abs(x) == 5 ? X : Z)); // the joists' ends
            }
            if (m == 4) {
               for (int h = 1; h <= 4; h++) {
                  boolean shut = z == -4 || x == 4 && z < 2;
                  if (n == 4) {
                     k.set(x, f + h, z, WasteKit.log(Blocks.DARK_OAK_LOG, Y));
                  } else if (h == 1 || h == 4 || shut && k.chance(x, h, z) > 0.12) {
                     k.set(x, f + h, z, boards);
                  }
               }
            }
            if (m <= 4) {
               k.set(x, r, z, m == 4 ? WasteKit.log(Blocks.DARK_OAK_LOG, Math.abs(z) == 4 ? X : Z) : Blocks.DARK_OAK_PLANKS.defaultBlockState());
            } else {
               k.set(x, r, z, WasteKit.slab(Blocks.DARK_OAK_SLAB, true));
            }
            if (m == 5 && n < 5 && n % 4 != 3 || m == 5 && n == 5) {
               k.set(x, r + 1, z, Blocks.SPRUCE_FENCE);
            }
         }
      }
      for (int z = -2; z <= 0; z++) {
         k.set(1, f + 1, z, Blocks.DARK_OAK_FENCE);
         k.set(3, f + 1, z, Blocks.DARK_OAK_FENCE);
      }
      for (int x = 1; x <= 3; x++) {
         k.set(x, f + 1, -3, Blocks.DARK_OAK_FENCE);
      }
      this.things(k, f, WasteKit.of(Blocks.STRIPPED_DARK_OAK_LOG), Blocks.CHISELED_POLISHED_BLACKSTONE);
      basket(k, r, black, Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, Blocks.POLISHED_BLACKSTONE_WALL, Blocks.DARK_OAK_LOG, Blocks.STRIPPED_DARK_OAK_LOG);
      k.set(-2, r, -3, WasteKit.ladder(E));
      // the hoist for the wood: an arm, its chain, and the last load still on the ground
      for (int x = 5; x <= 9; x++) {
         k.set(x, r, 0, WasteKit.log(Blocks.STRIPPED_DARK_OAK_LOG, X));
      }
      for (int y = g + 3; y < r; y++) {
         k.set(9, y, 0, Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Y));
      }
      int low = k.g(9, 0);
      for (int z = -1; z <= 1; z++) {
         for (int y = low + 1; y <= g + 2; y++) {
            k.set(9, y, z, WasteKit.log(y == g + 2 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_LOG, X));
         }
      }
      for (int[] p : new int[][] {{10, 5, 2}, {10, 6, 2}, {11, 5, 1}, {11, 6, 1}}) {
         for (int h = 1; h <= p[2]; h++) {
            k.set(p[0], k.g(p[0], p[1]) + h, p[1], WasteKit.log(Blocks.DARK_OAK_LOG, Z));
         }
      }
      k.guard(0, -1, f + 1, -1);
      k.guard(0, 0, f + 1, 1);
      k.drifts(0.7);
   }
}
