package com.hollowcrown;

/**
 * The four routes through the valley: where they run and what they are worn from. Outside the gate camps (322 from the
 * centre) each keeps the winding line it always had (Terrain.routeAngle); inside, each finds its own way over the
 * castle's meadow to the foot of the causeway at 0, 214. The circular road and the four straight roads are gone
 * (owner, 2026-12-23). No game classes.
 */
public final class ValleyPaths {
   /** Where the causeway's ramp meets the meadow. */
   public static final int FOOT_X = 0, FOOT_Z = 214;

   /** The way in from each gate camp, by route number: points the path bends through. North joins the western way; west and east join the southern one. */
   private static final double[][] INNER = {
         {-322, 0, -290, 30, -276, 78, -232, 112, -214, 166, -158, 196, -118, 238, -70, 262, -30, 256, -1, 268},
         {0, -322, -34, -286, -92, -268, -128, -218, -196, -196, -206, -132, -262, -92, -246, -34, -290, 30},
         {322, 0, 286, -8, 252, 34, 262, 84, 206, 116, 200, 168, 150, 192, 128, 252, 76, 276, 34, 282, 6, 296},
         {2, 322, 6, 296, -4, 266, 4, 238, 0, 214}};
   /** The same as short straight pieces: x, z, x, z ... */
   private static final double[][] LINES = new double[4][];

   static {
      for (int i = 0; i < 4; i++) {
         double[] p = INNER[i];
         int n = p.length / 2, steps = 8;
         double[] out = new double[((n - 1) * steps + 1) * 2];
         int k = 0;
         for (int s = 0; s < n - 1; s++) {
            int a = Math.max(0, s - 1), b = s, c = s + 1, d = Math.min(n - 1, s + 2);
            for (int j = 0; j < steps; j++) {
               double t = j / (double) steps;
               for (int axis = 0; axis < 2; axis++) {
                  double p0 = p[a * 2 + axis], p1 = p[b * 2 + axis], p2 = p[c * 2 + axis], p3 = p[d * 2 + axis];
                  out[k++] = 0.5 * (2 * p1 + (p2 - p0) * t + (2 * p0 - 5 * p1 + 4 * p2 - p3) * t * t + (3 * p1 - p0 - 3 * p2 + p3) * t * t * t);
               }
            }
         }
         out[k++] = p[p.length - 2];
         out[k] = p[p.length - 1];
         LINES[i] = out;
      }
   }

   private ValleyPaths() {
   }

   /** A route's line inside the gate camps, as x, z pairs from the camp in. */
   public static double[] inner(int route) {
      return LINES[route].clone();
   }

   /** Blocks sideways to the nearest route's middle; exact within about 80 blocks of one, at least 80 beyond. */
   public static double way(int x, int z) {
      double r2 = (double) x * x + (double) z * z;
      if (r2 > 345.0 * 345.0) {
         return Terrain.trail(x, z);
      }
      double best = r2 > 318.0 * 318.0 ? Terrain.trail(x, z) : 1e9;
      for (double[] line : LINES) {
         for (int i = 0; i + 3 < line.length; i += 2) {
            double ax = line[i], az = line[i + 1];
            if (Math.abs(x - ax) > 100 || Math.abs(z - az) > 100) {
               continue;
            }
            double dx = line[i + 2] - ax, dz = line[i + 3] - az, t = Terrain.clamp(((x - ax) * dx + (z - az) * dz) / (dx * dx + dz * dz));
            best = Math.min(best, Math.hypot(x - ax - t * dx, z - az - t * dz));
         }
      }
      return best;
   }

   /** Half the worn width of the path here. */
   static double half(int x, int z) {
      return 2.0 + 0.8 * Terrain.noise(x / 26.0, z / 26.0, 152) + 0.45 * Terrain.noise(x / 6.0, z / 6.0, 165);
   }

   /**
    * The path's own block at an unlocked column, or 0 where the land shows. Earth and gravel in the valley; cobble and
    * the old road's bricks come in towards the castle. Grass eats into both sides.
    */
   static int surface(int x, int z, double r, double way, double u) {
      double half = half(x, z);
      if (way > half) {
         return 0;
      }
      if (way > half - 0.9 && u < 0.45) {
         return 0; // the grass takes the edges back
      }
      double old = 1 - Terrain.smooth(215, 480, r + 60 * Terrain.noise(x / 40.0, z / 40.0, 157));
      double patch = Terrain.noise(x / 9.0, z / 9.0, 851) * 0.5 + 0.5;
      double v = (Terrain.hash(x, z, 852) & 0xFFFF) / 65536.0;
      if (v < old * (0.35 + 0.6 * patch)) {
         return u < 0.3 ? Mat.COBBLE : u < 0.55 ? Mat.MOSSY_COBBLE : u < 0.75 ? Mat.STONE_BRICKS : u < 0.88 ? Mat.MOSSY_BRICKS : Mat.CRACKED_BRICKS;
      }
      return patch > 0.68 ? (u < 0.75 ? Mat.GRAVEL : Mat.COARSE) : u < 0.5 ? Mat.PATH : u < 0.8 ? Mat.COARSE : Mat.GRAVEL;
   }
}
