package com.hollowcrown;

/** The Greywaste's relief: dunes, ridges, channels, craters, flats and buried land (Waste.lands says which). Pure. */
final class WasteLand {
   private WasteLand() {
   }

   /** Blocks added to the plain here. 0 at the fog wall and at the dark forest's foot (Terrain.wasteFade), so nothing joins with a step. */
   static double raise(int x, int z, double r) {
      double fade = Terrain.wasteFade(r);
      return fade <= 0 ? 0 : fade * (7 * Terrain.wasteSwell(x, z) + 3.5 * Terrain.wasteRidge(x, z));
   }
}
