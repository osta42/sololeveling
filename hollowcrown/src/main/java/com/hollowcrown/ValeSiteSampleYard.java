package com.hollowcrown;

import java.util.List;
import net.minecraft.world.level.block.Blocks;

/** For tests only (-Dhollowcrown.sampleplace=true): the smallest whole place in the valley's wood, on footings, with guards. Never in a real game. */
final class ValeSiteSampleYard extends WasteSite {
   ValeSiteSampleYard() {
      super("sample-yard");
   }

   /** Is not asked in the valley: with this the wood would have a hole down to 0. */
   @Override
   double ground(double dx, double dz, double land) {
      return 0;
   }

   @Override
   int clearing() {
      return 8;
   }

   @Override
   List<Guards> companies() {
      return List.of(new Guards(false, WasteHostiles.DECREPIT, WasteHostiles.DECREPIT));
   }

   @Override
   void build(WasteKit k) {
      for (int x = -6; x <= 6; x++) {
         for (int z = -6; z <= 6; z++) {
            k.foot(x, z, k.y0, k.worn(Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS));
         }
      }
      k.guard(0, -4, k.y0 + 1, 0);
      k.guard(0, 4, k.y0 + 1, 0);
   }
}
