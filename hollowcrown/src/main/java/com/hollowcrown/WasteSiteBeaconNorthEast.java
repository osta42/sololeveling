package com.hollowcrown;

import java.util.List;
import net.minecraft.world.level.block.Blocks;

/** The north-east beacon, in the dunes: a round tower of pale tuff that narrows as it rises, with one broad ramp wound round its outside to an open round watch room on pillars. */
final class WasteSiteBeaconNorthEast extends WasteBeacon {
   private static final Ramp RAMP = new Ramp(10.2, 2.35, 9, 22, 0);

   WasteSiteBeaconNorthEast() {
      super("beacon-north-east", 22, 27);
   }

   @Override
   List<Guards> companies() {
      return List.of(new Guards(false, WasteHostiles.MUMMY, WasteHostiles.IMP));
   }

   @Override
   void build(WasteKit k) {
      int g = k.y0, f = g + this.room, r = g + this.roof;
      WasteKit.Stuff body = k.worn(Blocks.TUFF_BRICKS, Blocks.TUFF_BRICKS, Blocks.TUFF_BRICKS, Blocks.TUFF, Blocks.ANDESITE), pale = k.worn(Blocks.POLISHED_ANDESITE, Blocks.POLISHED_ANDESITE, Blocks.ANDESITE);
      WasteKit.Stuff trim = k.worn(Blocks.POLISHED_TUFF, Blocks.CHISELED_TUFF_BRICKS);
      ramp(k, RAMP, g, body, pale, Blocks.POLISHED_ANDESITE_SLAB);
      // the faces between the turns: a pale course under the ramp's edge, and blind niches
      for (int x = -11; x <= 11; x++) {
         for (int z = -11; z <= 11; z++) {
            double d = Math.hypot(x, z), h = RAMP.high(x, z);
            if (h < 5) {
               continue;
            }
            double low = Math.max(0, RAMP.high(x * (d + 1.1) / d, z * (d + 1.1) / d));
            if (h - low < 5) {
               continue;
            }
            int top = g + (int) Math.floor(h);
            k.set(x, top - 1, z, pale);
            if (Math.floorMod((int) Math.floor(Math.atan2(x, z) * (d + 0.5)), 4) == 0) {
               int from = g + (int) Math.floor(low) + 2;
               for (int y = from; y <= Math.min(from + 3, top - 3); y++) {
                  k.set(x, y, z, WasteKit.AIR);
               }
            }
         }
      }
      // the watch room: a rail, pillars, a round roof
      int[][] pillars = {{4, 2}, {2, 4}, {-2, 4}, {-4, 2}, {-4, -2}, {-2, -4}, {2, -4}};
      for (int x = -6; x <= 6; x++) {
         for (int z = -6; z <= 6; z++) {
            double d = Math.hypot(x, z), turn = Math.atan2(x, z) / (2 * Math.PI);
            if (d > 3.7 && d < 4.6 && RAMP.high(x, z) >= 21 && !(turn > 0.24 && turn < 0.48)) {
               k.set(x, f + 1, z, Blocks.TUFF_BRICK_WALL);
            }
            if (d < 4.6) {
               k.set(x, r, z, d < 3.6 ? Blocks.POLISHED_TUFF.defaultBlockState() : pale.at(x, r, z));
            } else if (d < 5.7) {
               k.set(x, r, z, WasteKit.slab(Blocks.POLISHED_ANDESITE_SLAB, true));
            }
            if (d > 3.7 && d < 4.6) {
               k.set(x, r + 1, z, Blocks.TUFF_BRICK_WALL);
            }
         }
      }
      for (int[] p : pillars) {
         for (int y = f - 1; y < r; y++) {
            k.set(p[0], y, p[1], y == r - 1 || y == f + 1 ? trim : WasteKit.of(Blocks.POLISHED_TUFF));
         }
      }
      this.things(k, f, trim, Blocks.CHISELED_TUFF);
      basket(k, r, trim, Blocks.POLISHED_TUFF_STAIRS, Blocks.TUFF_BRICK_WALL, Blocks.DARK_OAK_LOG, Blocks.STRIPPED_DARK_OAK_LOG);
      k.set(-2, r, -3, WasteKit.ladder(E));
      k.set(-2, r + 1, -3, WasteKit.AIR);
      // two stones beside the ramp's foot, and what fell from its edge
      for (int[] p : new int[][] {{-1, 12, 3}, {3, 12, 2}}) {
         for (int h = 0; h <= p[2]; h++) {
            k.foot(p[0], p[1], g + h, trim);
         }
      }
      for (int[] b : new int[][] {{-10, 5}, {-11, 4}, {-9, 7}, {-8, -9}, {10, -7}}) {
         k.foot(b[0], b[1], k.g(b[0], b[1]) + 1, body);
      }
      k.guard(0, 1, f + 1, 0);
      k.guard(0, 0, f + 1, -2);
      k.drifts(0.9);
   }
}
