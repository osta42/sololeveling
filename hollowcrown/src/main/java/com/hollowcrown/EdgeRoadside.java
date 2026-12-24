package com.hollowcrown;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * `pass-frost-edge`: a halt strung out along an old paved road. The road runs right across the camp in front of the hearth;
 * tents and a covered wagon stand in one long row on its near side, the drying line and a wrecked cart on its far side.
 */
final class EdgeRoadside {
   private EdgeRoadside() {
   }

   private static int middle(int u) {
      return 11 + (int) Math.round(Math.sin((u + 4) / 9.0) * 0.8);
   }

   static void draw(EdgeCamps c) {
      c.worn(0, 3, 9.5, 7);
      c.worn(-13, 5, 5, 4);
      c.worn(13, 5, 5, 4);
      for (int u = -17; u <= 17; u++) {
         int m = middle(u);
         for (int v = m - 2; v <= m + 2; v++) {
            c.paving(u, v, Math.abs(v - m) / 2.0);
         }
         // kerbstones, many gone or heaved up
         for (int side = -1; side <= 1; side += 2) {
            int v = m + 3 * side, h = c.hash(u, 11, v) % 9;
            if (h < 4) {
               c.floor(u, v, h < 2 ? EdgeCamps.BRICKS : EdgeCamps.CRACKED);
            } else if (h == 4 && Math.abs(u) > 5) {
               c.put(u, 1, v, EdgeCamps.b(Blocks.STONE_BRICK_SLAB));
            }
         }
      }
      c.waygate();
      c.hearth(5);


      // the row on the near side: a big tent and a lean-to over the stores to the left, a torn tent to the right
      c.canvas(-12, 1, 0, 1, 3, 7, true, EdgeCamps.BONE, 0, 1);
      c.canvas(13, 1, 0, 1, 3, 6, true, EdgeCamps.BONE, 2, 2);
      c.leanTo(-14, -8, 0, 1, 6, EdgeCamps.ASHEN, 3);
      c.stores(new int[] {-15, -7, 2}, new int[] {-14, -7, 1}, new int[] {-12, -7, 1});
      c.put(-16, 1, -7, CampBuild.HAY);
      // the far side: the covered wagon where it last pulled off the road, then the drying line
      c.wagon(11, 15, 1, 0, 4, EdgeCamps.ASHEN);
      dryingLine(c);
      c.cart(13, -8, 0, -1);
      c.fallenWheel(8, -10);

      milestone(c, -16, 15);
      c.lamp(-9, 7, 0, 1, 4);
      c.lamp(4, 15, 0, -1, 4);
      c.bannerPole(-6, -3, 4);
      c.bannerPole(6, -3, 4);
      c.trophy(-17, 8, 2);
      c.trophy(17, 8, 2);

      c.guard(0, 8);
      c.guard(-7, 4);
      c.guard(8, 3);
      c.guard(-6, -7);
      c.guard(5, 10);
      c.guard(-5, 10);
      c.guard(5, -7);
      c.guard(-4, -6);
      c.guard(0, -9);
   }

   private static void dryingLine(EdgeCamps c) {
      int v = 16, y = c.lie(-6, v);
      for (int u = -12; u <= 0; u += 6) {
         for (int k = c.lie(u, v) + 1; k <= y + 4; k++) {
            c.set(u, k, v, EdgeCamps.POLE);
         }
      }
      for (int u = -11; u <= -1; u++) {
         if (u == -6) {
            continue;
         }
         c.set(u, y + 4, v, EdgeCamps.chain(true));
      }
      BlockState hide = EdgeCamps.sheet(Blocks.GRANITE_WALL, true), linen = EdgeCamps.sheet(Blocks.SANDSTONE_WALL, true), grey = EdgeCamps.sheet(Blocks.ANDESITE_WALL, true);
      int[][] hung = {{-11, 2, 0}, {-10, 2, 0}, {-8, 1, 1}, {-7, 1, 1}, {-5, 2, 1}, {-4, 2, 1}, {-2, 1, 2}};
      for (int[] h : hung) {
         for (int k = 0; k < h[1]; k++) {
            c.set(h[0], y + 3 - k, v, h[2] == 0 ? hide : h[2] == 1 ? linen : grey);
         }
      }
   }

   private static void milestone(EdgeCamps c, int u, int v) {
      c.put(u, 1, v, EdgeCamps.b(Blocks.CHISELED_STONE_BRICKS));
      c.put(u, 2, v, EdgeCamps.b(Blocks.STONE_BRICK_SLAB));
   }
}
