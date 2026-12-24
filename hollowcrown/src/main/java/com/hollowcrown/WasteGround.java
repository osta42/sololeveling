package com.hollowcrown;

/** The Greywaste's ground: what lies on top of each column. Pure: Fill turns the materials into blocks. */
final class WasteGround {
   private WasteGround() {
   }

   /**
    * How many eighths of a block of ash lie loose on a column, 0 to 7. Terrain.height is the true height rounded, so
    * the part lost by rounding goes back on as thin layers and the slope shows no contour lines.
    */
   static int layers(int x, int z) {
      double s = Terrain.exact(x, z) + 0.5;
      return Math.min(7, (int) ((s - Math.floor(s)) * 8));
   }

   static void column(Land.Sink s, Land.Ground ground, int x, int z, int top, double r) {
      Land.waste(s, x, z, top, r);
      int thin = layers(x, z);
      if (thin > 0 && Terrain.trail(x, z) > 4) {
         s.add(x, top + 1, z, Mat.of(Mat.ASH_LAYERS, thin));
      }
   }
}
