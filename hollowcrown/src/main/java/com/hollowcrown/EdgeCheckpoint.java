package com.hollowcrown;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * `verdant-pass-edge`: a checkpoint nobody mans any more. The old road runs straight through the camp and through the waygate
 * itself, between stone kerbs; a striped barrier, the guard hut and a cage close its outer end, a tent stands behind.
 */
final class EdgeCheckpoint {
   private EdgeCheckpoint() {
   }

   static void draw(EdgeCamps c) {
      c.worn(0, 4, 9.5, 7);
      c.worn(-8, -6, 6, 5);
      c.worn(6, -9, 5, 5);
      for (int v = -17; v <= 17; v++) {
         int m = (int) Math.round(Math.sin((v + 6) / 11.0) * 0.7 * Math.min(1, Math.abs(v) / 8.0));
         for (int u = m - 3; u <= m + 3; u++) {
            c.paving(u, v, Math.abs(u - m) / 3.0);
         }
         for (int side = -1; side <= 1; side += 2) {
            kerb(c, m + 4 * side, v);
         }
      }
      c.waygate();
      c.hearth(6);
      barrier(c);
      hut(c);
      cage(c);

      // behind the gate: the watch's tent on one side, their stores on the other, a broken line of stakes over the road
      c.canvas(-10, -9, 1, 0, 3, 7, true, EdgeCamps.SLATE, 1, 1);
      c.stores(new int[] {10, -11, 2}, new int[] {11, -11, 1}, new int[] {10, -12, 1}, new int[] {12, -10, 1});
      c.put(12, 1, -12, CampBuild.HAY);
      c.put(13, 1, -12, CampBuild.HAY);
      c.put(12, 2, -12, CampBuild.HAY);
      c.cheval(-6, -16, true, 5);
      c.cheval(4, -15, true, 3);
      c.lamp(6, -13, -1, 0, 4);
      c.bannerPole(-6, -4, 4);
      c.bannerPole(6, -4, 4);

      c.guard(0, 10);
      c.guard(-5, 10);
      c.guard(6, 10);
      c.guard(-9, 4);
      c.guard(9, 4);
      c.guard(0, -10);
      c.guard(8, -7);
      c.guard(-9, -2);
      c.guard(6, -10);
   }

   /** Stone kerbs: a low line with an upright every fourth block, some fallen, left out round the open middle. */
   private static void kerb(EdgeCamps c, int u, int v) {
      int h = c.hash(u, 21, v) % 10;
      if (v > -5 && v < 10) {
         if (h < 6) {
            c.floor(u, v, h < 3 ? EdgeCamps.BRICKS : EdgeCamps.CRACKED);
         }
         return;
      }
      if (h == 0) {
         return;
      }
      c.put(u, 0, v, EdgeCamps.BRICKS);
      if (Math.floorMod(v, 4) == 0) {
         c.put(u, 1, v, EdgeCamps.b(h < 7 ? Blocks.CHISELED_STONE_BRICKS : Blocks.CRACKED_STONE_BRICKS));
         if (h < 7) {
            c.put(u, 2, v, EdgeCamps.b(Blocks.STONE_BRICK_SLAB));
         }
      } else {
         c.put(u, 1, v, EdgeCamps.b(h < 7 ? Blocks.STONE_BRICK_SLAB : Blocks.COBBLED_DEEPSLATE_SLAB));
      }
   }

   private static void barrier(EdgeCamps c) {
      int v = 14, y = c.lie(0, v);
      // the pivot: two posts and a stone weight on the short end of the pole
      for (int s = -1; s <= 1; s += 2) {
         c.footing(-5, v + s, y + 1, EdgeCamps.RUBBLE);
         for (int dy = 1; dy <= 3; dy++) {
            c.set(-5, y + dy, v + s, EdgeCamps.LOG);
         }
         c.set(-5, y + 4, v + s, EdgeCamps.b(Blocks.DARK_OAK_SLAB));
      }
      c.footing(-5, v, y + 1, EdgeCamps.RUBBLE);
      c.set(-5, y + 1, v, EdgeCamps.LOG);
      for (int u = -7; u <= 1; u++) {
         c.set(u, y + 2, v, EdgeCamps.along(Math.floorMod(u, 4) < 2 ? EdgeCamps.PALE_LOG : EdgeCamps.LOG, true));
      }
      c.set(-7, y + 1, v, EdgeCamps.b(Blocks.CHISELED_STONE_BRICKS));
      c.set(-7, y + 3, v, EdgeCamps.b(Blocks.STONE_BRICK_SLAB));
      for (int u : new int[] {-3, -1}) {
         c.set(u, y + 1, v, EdgeCamps.CHAIN);
      }
      // it was broken through on the right: the rest of the pole lies where it fell, its rest still stands
      c.put(3, 1, v + 1, EdgeCamps.along(EdgeCamps.PALE_LOG, false));
      c.put(3, 1, v + 2, EdgeCamps.along(EdgeCamps.LOG, false));
      for (int dy = 1; dy <= 3; dy++) {
         c.put(5, dy, v, EdgeCamps.LOG);
      }
      c.put(5, 4, v, EdgeCamps.POLE);
      c.put(5, 5, v, EdgeCamps.POLE);
      c.poleBanners.add(c.at(5, c.lie(5, v) + 6, v));
      c.trophy(-4, 17, 2);
      c.trophy(6, 17, 2);
   }

   private static BlockState wall(EdgeCamps c, int u, int dy, int v) {
      int h = c.hash(u, dy, v) % 9;
      return h < 4 ? EdgeCamps.BRICKS : h < 6 ? EdgeCamps.CRACKED : h < 8 ? EdgeCamps.b(Blocks.COBBLESTONE) : EdgeCamps.RUBBLE;
   }

   /** The guard hut: stone to the sill, timber above, a slate roof whose back corner has come down. */
   private static void hut(EdgeCamps c) {
      int u0 = -14, u1 = -8, v0 = 9, v1 = 14, f = c.lie(u1, 11);
      for (int u = u0; u <= u1; u++) {
         for (int v = v0; v <= v1; v++) {
            boolean su = u == u0 || u == u1, sv = v == v0 || v == v1;
            c.footing(u, v, f + 1, wall(c, u, 0, v));
            c.set(u, f, v, su || sv ? EdgeCamps.BRICKS : EdgeCamps.OLD_PLANKS);
            c.sweep(u, u, v, v);
            boolean fallen = u <= u0 + 2 && v <= v0 + 2;
            for (int dy = 1; dy <= 6; dy++) {
               BlockState s = EdgeCamps.AIR;
               if (su && sv) {
                  s = dy <= (fallen ? 2 : 4) ? EdgeCamps.LOG : s;
               } else if ((su || sv) && dy <= 4) {
                  s = dy <= 2 ? wall(c, u, dy, v) : dy == 3 ? EdgeCamps.OLD_PLANKS : EdgeCamps.along(EdgeCamps.BARE, sv);
                  s = fallen && dy > 1 + c.hash(u, 3, v) % 2 ? EdgeCamps.AIR : s;
               }
               c.set(u, f + dy, v, s);
            }
         }
      }
      // the door on the road, a wide hatch beside it and one looking down the road
      for (int dy = 1; dy <= 2; dy++) {
         c.set(u1, f + dy, 11, EdgeCamps.AIR);
         c.set(u1, f + dy, 10, EdgeCamps.AIR);
      }
      c.set(u1, f + 3, 10, EdgeCamps.along(EdgeCamps.BARE, false));
      c.set(u1, f + 3, 11, EdgeCamps.along(EdgeCamps.BARE, false));
      c.sweep(u1 + 1, u1 + 2, 10, 11);
      for (int u = -12; u <= -10; u++) {
         c.set(u, f + 3, v1, EdgeCamps.BARS);
      }
      c.set(u1, f + 2, 13, EdgeCamps.topSlab(Blocks.SPRUCE_SLAB));
      c.set(u1, f + 3, 13, EdgeCamps.AIR);
      c.set(u1 + 1, f + 3, 13, EdgeCamps.board(Blocks.SPRUCE_TRAPDOOR, -1, 0));
      // the roof, its ridge along the road
      for (int v = v0 - 1; v <= v1 + 1; v++) {
         for (int k = 0; k <= 4; k++) {
            for (int s = -1; s <= 1; s += 2) {
               int u = -11 + s * (4 - k);
               boolean verge = v == v0 - 1 || v == v1 + 1 || k == 0;
               if (s < 0 && v <= v0 + 3 - k / 2 + (c.hash(u, 4, v) & 1) && k < 4) {
                  continue;
               }
               Block tile = verge ? Blocks.DARK_OAK_STAIRS : c.patch(u, v, 2.0, 701) > 0.3 ? Blocks.COBBLED_DEEPSLATE_STAIRS : Blocks.DEEPSLATE_TILE_STAIRS;
               c.set(u, f + 4 + k, v, k == 4 ? EdgeCamps.b(Blocks.DEEPSLATE_TILE_SLAB) : EdgeCamps.stair(tile, -s, 0));
               if (k > 1 && k < 4 && v == v1) {
                  for (int dy = 5; dy < 4 + k; dy++) {
                     c.set(u, f + dy, v, EdgeCamps.OLD_PLANKS);
                  }
               }
            }
         }
         c.set(-11, f + 7, v, EdgeCamps.along(EdgeCamps.BARE, false));
      }
      for (int dy = 5; dy <= 6; dy++) {
         c.set(-11, f + dy, v1, EdgeCamps.OLD_PLANKS);
      }
      // what fell: slates and a rafter inside and beside the corner
      c.put(-13, 1, 10, EdgeCamps.b(Blocks.DEEPSLATE_TILE_SLAB));
      c.put(-12, 1, 10, EdgeCamps.along(EdgeCamps.BARE, true));
      c.put(-15, 1, 9, EdgeCamps.b(Blocks.COBBLED_DEEPSLATE_SLAB));
      c.put(-15, 1, 10, EdgeCamps.RUBBLE);
      c.put(-14, 1, 8, EdgeCamps.b(Blocks.STONE_BRICK_SLAB));
      c.set(-12, f + 1, 13, EdgeCamps.BARREL);
      c.set(-11, f + 1, 13, EdgeCamps.topSlab(Blocks.SPRUCE_SLAB));
      c.set(-10, f + 1, 13, EdgeCamps.topSlab(Blocks.SPRUCE_SLAB));
      c.set(-11, f + 2, 13, EdgeCamps.b(Blocks.WHITE_CANDLE));
      c.set(-11, f + 6, 12, EdgeCamps.HANGING);
      // the garrison's colours either side of the hatch, on the wall that faces down the road
      c.wallBanners.add(c.at(-13, f + 3, v1 + 1));
      c.wallBanners.add(c.at(-9, f + 3, v1 + 1));
   }

   /** The cage: bars between dark posts on a stone floor, its door torn open. */
   private static void cage(EdgeCamps c) {
      int u0 = 8, u1 = 13, v0 = 10, v1 = 14, f = c.lie(u0, 12);
      for (int u = u0; u <= u1; u++) {
         for (int v = v0; v <= v1; v++) {
            boolean su = u == u0 || u == u1, sv = v == v0 || v == v1;
            c.footing(u, v, f + 1, EdgeCamps.RUBBLE);
            c.set(u, f, v, c.hash(u, 0, v) % 3 == 0 ? EdgeCamps.b(Blocks.TUFF_BRICKS) : EdgeCamps.RUBBLE);
            c.sweep(u, u, v, v);
            for (int dy = 1; dy <= 3; dy++) {
               c.set(u, f + dy, v, su && sv ? EdgeCamps.LOG : su || sv ? EdgeCamps.BARS : EdgeCamps.AIR);
            }
            c.set(u, f + 4, v, su || sv ? su && sv ? EdgeCamps.LOG : EdgeCamps.along(EdgeCamps.BARE, sv) : EdgeCamps.BARS);
         }
      }
      for (int dy = 1; dy <= 3; dy++) {
         c.set(u0, f + dy, 11, EdgeCamps.AIR);
         c.set(u0, f + dy, 12, EdgeCamps.AIR);
      }
      c.sweep(u0 - 2, u0 - 1, 11, 12);
      // the door hangs open beside its opening
      for (int dy = 1; dy <= 2; dy++) {
         c.set(u0 - 1, f + dy, 13, EdgeCamps.BARS);
      }
      c.set(12, f + 3, 12, EdgeCamps.CHAIN);
      c.set(12, f + 2, 12, EdgeCamps.CHAIN);
      c.set(12, f + 1, 11, EdgeCamps.b(Blocks.BONE_BLOCK));
      c.set(12, f + 1, 13, CampBuild.HAY);
      c.set(11, f + 1, 13, EdgeCamps.b(Blocks.BROWN_CARPET));
   }
}
