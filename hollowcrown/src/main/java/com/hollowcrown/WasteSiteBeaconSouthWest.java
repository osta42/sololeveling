package com.hollowcrown;

import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** The south-west beacon, on the ridges: a crag of banded dark rock with a path cut round it, and on its top a watch room on four piers that the wind blows through. */
final class WasteSiteBeaconSouthWest extends WasteBeacon {
   /** The crag's top over the ground. */
   private static final int CRAG = 14;
   private static final Ramp PATH = new Ramp(12.4, 2.9, 11, CRAG, 0.38);

   WasteSiteBeaconSouthWest() {
      super("beacon-south-west", 22, 27);
   }

   @Override
   List<Guards> companies() {
      return List.of(new Guards(false, WasteHostiles.DECREPIT, WasteHostiles.WRAITH));
   }

   @Override
   void build(WasteKit k) {
      int g = k.y0, b = g + CRAG, f = g + this.room, r = g + this.roof;
      WasteKit.Stuff rock = (x, y, z) -> {
         int bed = Math.floorMod((int) Math.floor(y + 0.35 * x - 0.2 * z + 1.6 * k.noise(x, z, 6, 21)), 9);
         return (bed < 3 ? Blocks.BLACKSTONE : bed < 5 ? Blocks.SMOOTH_BASALT : bed < 8 ? Blocks.DEEPSLATE : Blocks.TUFF).defaultBlockState();
      };
      ramp(k, PATH, g, rock, k.worn(Blocks.COBBLED_DEEPSLATE, Blocks.TUFF_BRICKS, Blocks.DEEPSLATE), Blocks.COBBLED_DEEPSLATE_SLAB);
      // the crag is no turned thing: spurs and boulders stand out of it below the path
      for (int x = -15; x <= 15; x++) {
         for (int z = -15; z <= 15; z++) {
            double d = Math.hypot(x, z);
            if (d > 15.2 || PATH.high(x, z) >= 0) {
               continue;
            }
            double turn = Math.atan2(x, z) / (2 * Math.PI) - 0.38;
            turn -= Math.floor(turn);
            // clear of the path's foot
            double way = Math.min(Terrain.smooth(0.06, 0.2, turn), 1 - Terrain.smooth(0.9, 0.98, turn));
            double h = (11 * turn - 1.5 + 5 * k.noise(x, z, 4.5, 22)) * way * (1 - Terrain.smooth(10.5, 15, d));
            for (int y = 0; y <= h; y++) {
               k.foot(x, z, g + y, rock);
            }
         }
      }
      WasteKit.Stuff wall = k.worn(Blocks.DEEPSLATE_BRICKS, Blocks.DEEPSLATE_BRICKS, Blocks.CRACKED_DEEPSLATE_BRICKS), trim = k.worn(Blocks.POLISHED_DEEPSLATE, Blocks.CHISELED_DEEPSLATE);
      for (int x = -5; x <= 5; x++) {
         for (int z = -5; z <= 5; z++) {
            int ax = Math.abs(x), az = Math.abs(z), m = Math.max(ax, az), n = Math.min(ax, az);
            Direction in = ax >= az ? x > 0 ? W : E : z > 0 ? N : S;
            if (m <= 4) {
               k.foot(x, z, b, k.worn(Blocks.DEEPSLATE_TILES, Blocks.CRACKED_DEEPSLATE_TILES, Blocks.COBBLED_DEEPSLATE));
            }
            if (n >= 3 && m <= 4) {
               for (int y = b + 1; y < f; y++) {
                  k.set(x, y, z, y == b + 1 || y == f - 3 ? trim : wall); // the piers
               }
            } else if (m >= 3 && m <= 4) {
               // pointed arches between them
               k.set(x, f - 1, z, wall);
               if (n >= 1) {
                  k.set(x, f - 2, z, n == 2 ? wall.at(x, f - 2, z) : WasteKit.under(Blocks.DEEPSLATE_BRICK_STAIRS, ax > az ? z > 0 ? S : N : x > 0 ? E : W));
               }
               if (n == 2) {
                  k.set(x, f - 3, z, WasteKit.under(Blocks.DEEPSLATE_BRICK_STAIRS, ax > az ? z > 0 ? S : N : x > 0 ? E : W));
               }
            } else if (m == 5 && n == 5) {
               for (int y = b - 1; y <= b + 4; y++) {
                  k.foot(x, z, y, wall); // a buttress at every corner
               }
               k.set(x, b + 5, z, Blocks.DEEPSLATE_BRICK_WALL);
            }
            // the watch room and its roof
            if (m <= 4) {
               k.set(x, f, z, m == 4 ? trim.at(x, f, z) : Blocks.DARK_OAK_PLANKS.defaultBlockState());
               k.set(x, r, z, m == 4 ? trim.at(x, r, z) : Blocks.DEEPSLATE_TILES.defaultBlockState());
            } else if (n < 5) {
               k.set(x, f, z, WasteKit.under(Blocks.DEEPSLATE_BRICK_STAIRS, in));
               k.set(x, r, z, WasteKit.under(Blocks.DEEPSLATE_TILE_STAIRS, in));
            }
            if (m == 4) {
               for (int y = f + 1; y < r; y++) {
                  if (n == 4 || n == 3 && y == r - 1) {
                     k.set(x, y, z, wall);
                  } else if (y == f + 1) {
                     k.set(x, y, z, Blocks.DEEPSLATE_BRICK_WALL);
                  }
               }
               k.set(x, r + 1, z, n % 2 == 0 ? Blocks.DEEPSLATE_BRICKS : Blocks.DEEPSLATE_BRICK_WALL);
            }
         }
      }
      this.things(k, f, wall, Blocks.CHISELED_DEEPSLATE);
      // one ladder on the inside of the north-west pier, from the crag to the basket
      for (int y = b + 1; y <= r; y++) {
         k.set(-2, y, -3, WasteKit.ladder(E));
      }
      basket(k, r, trim, Blocks.POLISHED_DEEPSLATE_STAIRS, Blocks.POLISHED_DEEPSLATE_WALL, Blocks.DARK_OAK_LOG, Blocks.STRIPPED_DARK_OAK_LOG);
      // the keeper's fire place under the arch, long cold, and the wood that was carried this far
      k.set(0, b + 1, 0, Blocks.CAMPFIRE.defaultBlockState().setValue(net.minecraft.world.level.block.CampfireBlock.LIT, false));
      for (int z = -1; z <= 1; z++) {
         for (int h = 1; h <= (z == 0 ? 2 : 1); h++) {
            k.set(6, b + h, z, WasteKit.log(Blocks.DARK_OAK_LOG, X));
         }
      }
      k.guard(0, 1, f + 1, 1);
      k.guard(0, 1, b + 1, -1);
      k.drifts(0.8);
   }
}
