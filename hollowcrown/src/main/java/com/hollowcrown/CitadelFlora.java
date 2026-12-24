package com.hollowcrown;

import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * The small plants at the crag's foot, the same as the valley's meadow (ValleyPlants). No tree stands there (owner,
 * 2026-12-22). The groves, thickets and the avenue on the castle's meadow are ValleyFlora's.
 */
final class CitadelFlora {
   /** Read by Crag and Citadel: the meadow round the castle has its own planting. */
   static final boolean ENABLED = true;

   private CitadelFlora() {
   }

   /** One column at the crag's foot: `turf` is the y of its top block. Called where nothing else stands. */
   static void ground(ChunkAccess chunk, int x, int turf, int z, double r, double way) {
      int plant = ValleyPlants.plant(x, z, r, -0.3, 0, ValleyPlants.verge(x, z, r, way));
      if (plant < 0) {
         Marks.putInAir(chunk, x, turf + 1, z, Fill.state(-plant));
         Marks.putInAir(chunk, x, turf + 2, z, Fill.state(-plant + 1)); // the tall plants' top halves are the next material along
      } else if (plant > 0) {
         Marks.putInAir(chunk, x, turf + 1, z, Fill.state(plant));
      }
   }

   /** Called by Citadel after its columns. Nothing left to do: ValleyFlora has planted the meadow with the land. */
   static void trees(ChunkAccess chunk) {
   }
}
