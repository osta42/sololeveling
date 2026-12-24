package com.hollowcrown;

/**
 * The dark forest range's ground and the small plants on it, column by column (docs/overhaul/dark-range.md). One rock,
 * one floor and one undergrowth all the way round: dark slate in tilted beds, needles, moss and roots under the trees,
 * fern in banks, pale flowers in the glades. Towards the ash the floor dries out and greys. No game classes.
 */
final class RangeGround {
   private RangeGround() {
   }

   static void column(Land.Sink s, Land.Ground g, int x, int z) {
      int at = (x - g.x0 + 2) * 20 + z - g.z0 + 2, top = g.y[at];
      int drop = top - Math.min(Math.min(g.y[at - 20], g.y[at + 20]), Math.min(g.y[at - 1], g.y[at + 1]));
      int rise = Math.max(Math.max(g.y[at - 20], g.y[at + 20]), Math.max(g.y[at - 1], g.y[at + 1])) - top;
      double r = Math.sqrt((double) x * x + (double) z * z);
      s.fill(x, z, top, Mat.STONE);
      for (int d = 0; d <= Math.max(3, Math.min(drop + 1, 48)); d++) {
         s.set(x, top - d, z, rock(x, top - d, z));
      }
      if (water(s, x, z, top)) {
         return;
      }
      double u = Land.unit(x, z, 151), blight = Range.blight(x, z), damp = Range.damp(x, z);
      if (Camps.near(x, z, 6)) {
         s.set(x, top, z, blight > 0.6 ? Land.ash(x, z) : trodden(x, z));
         return;
      }
      if (path(s, x, z, top, blight, u)) {
         return;
      }
      if (drop >= 3) {
         face(s, x, z, top, drop, damp, blight, u);
         cave(s, x, z, top);
         return;
      }
      double line = Range.treeLine(x, z), n = Terrain.fbm(x / 10.0, z / 10.0, 1030, 2);
      if (top > line) {
         crag(s, x, z, top, drop, rise, top - line, n, u);
         return;
      }
      if (rise >= 4 && n > -0.3) {
         // broken rock lies under the faces
         s.set(x, top, z, n > 0.35 ? Mat.GRAVEL : patch(x, z) + damp > 0.1 ? Mat.MOSSY_COBBLE : Mat.COBBLED_DEEPSLATE);
         if (u > 0.8 && blight < 0.5) {
            s.set(x, top + 1, z, Mat.MOSS_CARPET);
         }
         return;
      }
      floor(s, x, z, top, drop, rise, n, damp, blight, u);
   }

   private static double patch(int x, int z) {
      return Terrain.noise(x / 15.0, z / 15.0, 1039);
   }

   /** The ground round a camp: earth, needles and grass in patches, no speckle. */
   private static int trodden(int x, int z) {
      double n = Terrain.fbm(x / 8.0, z / 8.0, 1044, 2);
      return n > 0.22 ? Mat.PODZOL : n < -0.3 ? Mat.COARSE : Mat.GRASS;
   }

   /** The range's rock: dark beds of slate and tuff, a paler bed here and there, lighter towards the peaks so their shape reads. */
   static int rock(int x, int y, int z) {
      double tilt = 0.05 * x - 0.035 * z + 6 * Terrain.noise(x / 170.0, z / 170.0, 1010);
      int band = Math.floorMod((int) Math.round(y + tilt + 1.5 * Terrain.noise(x / 19.0, z / 19.0, 1031)), 26);
      double w = Terrain.noise(x / 12.0, z / 12.0 + y / 8.0, 1032), high = Terrain.smooth(165, 215, y + 8 * Terrain.noise(x / 40.0, z / 40.0, 1033));
      if (band < 3) {
         return Mat.TUFF;
      }
      if (band == 13 || band == 14) {
         return high > 0.5 ? Mat.STONE : Mat.ANDESITE;
      }
      if (w + 0.9 * high > 0.72) {
         return w > 0.5 ? Mat.ANDESITE : Mat.STONE;
      }
      return w < -0.32 ? Mat.COBBLED_DEEPSLATE : w > 0.42 ? Mat.TUFF : Mat.DEEPSLATE;
   }

   /** The pools of the falls, the only water on the range. True where this column is water. */
   private static boolean water(Land.Sink s, int x, int z, int top) {
      int water = Terrain.water(x, z);
      if (water == Terrain.NO_WATER) {
         return false;
      }
      double n = Terrain.noise(x / 6.0, z / 6.0, 1034);
      s.set(x, top, z, n > 0.25 ? Mat.MOSSY_COBBLE : n < -0.3 ? Mat.MUD : Mat.GRAVEL);
      s.set(x, top - 1, z, Mat.CLAY);
      s.set(x, top - 2, z, Mat.CLAY);
      for (int y = top + 1; y <= water; y++) {
         s.set(x, y, z, Mat.WATER);
      }
      int fall = Terrain.fallTop(x, z);
      if (fall != Terrain.NO_WATER) {
         for (int y = water + 1; y < fall; y++) {
            s.set(x, y, z, Mat.of(Mat.WATER, 8)); // the pool above, dropping into this one
         }
         s.set(x, fall, z, Mat.WATER);
      }
      return true;
   }

   /** The four ways in: a trodden earth track under the trees that turns to the old stone road as the ash begins. */
   private static boolean path(Land.Sink s, int x, int z, int top, double blight, double u) {
      double r = Math.sqrt((double) x * x + (double) z * z);
      if (r < Region.RANGE_INNER) {
         // the valley's own ways, side trails too, run on under the first dark trees
         double near = ValleyPaths.way(x, z);
         int mat = near < 4 ? ValleyPaths.surface(x, z, r, near, u) : 0;
         if (mat != 0) {
            s.set(x, top, z, mat);
         }
         return mat != 0;
      }
      double way = Terrain.trail(x, z);
      if (way >= 5) {
         return false;
      }
      if (blight > 0.5 + 0.2 * Terrain.noise(x / 14.0, z / 14.0, 1035)) {
         return Land.road(s, x, z, top, way, u, true);
      }
      double half = 1.7 + 0.8 * Terrain.noise(x / 26.0, z / 26.0, 152) + 0.5 * Terrain.noise(x / 6.0, z / 6.0, 165);
      if (way < half) {
         s.set(x, top, z, Terrain.noise(x / 5.0, z / 5.0, 1046) + 0.5 * (u - 0.5) > -0.1 ? Mat.PATH : u < 0.75 ? Mat.COARSE : Mat.GRAVEL);
         return true;
      }
      if (way < half + 1.5 && u < 0.55) {
         s.set(x, top, z, u < 0.3 ? Mat.PODZOL : Mat.COARSE);
         return true;
      }
      return false;
   }

   /** A rock face: moss runs down it in streaks where it is damp, and laps over its top edge. */
   private static void face(Land.Sink s, int x, int z, int top, int drop, double damp, double blight, double u) {
      double streak = Terrain.noise(x / 4.5, z / 4.5, 1036) + 0.35 * Terrain.noise(x / 23.0, z / 23.0, 1037) + 0.4 * damp - 1.4 * blight;
      for (int d = 0, run = (int) (streak * 9); d <= Math.min(drop, run); d++) {
         s.set(x, top - d, z, d < run / 2 ? Mat.MOSS : Mat.MOSSY_COBBLE);
      }
      if (drop <= 6 && blight < 0.6 && top < Range.treeLine(x, z)) {
         s.set(x, top, z, streak > 0.25 ? Mat.MOSS : streak > -0.2 ? Mat.GRASS : Mat.MOSSY_COBBLE);
         Land.plant(s, x, top + 1, z, u < 0.3 ? Mat.FERN : u < 0.42 ? -Mat.LARGE_FERN : u < 0.55 ? Mat.MOSS_CARPET : 0);
      }
   }

   /** Overhangs: at the foot of a face seven or more high the rock is hollowed three deep, in patches. */
   private static void cave(Land.Sink s, int x, int z, int top) {
      if (Terrain.noise(x / 13.0, z / 13.0, 271) + 0.5 * Terrain.noise(x / 90.0, z / 90.0, 272) < 0.6 || Terrain.trail(x, z) < 30) {
         return;
      }
      int low = top;
      for (int i = 0; i < 8; i++) {
         int nx = x + (int) Math.round(3 * Math.cos(i * Math.PI / 4)), nz = z + (int) Math.round(3 * Math.sin(i * Math.PI / 4));
         if (Terrain.water(nx, nz) != Terrain.NO_WATER) {
            return;
         }
         low = Math.min(low, Terrain.height(nx, nz));
      }
      if (top - low >= 7) {
         for (int y = low + 1, roof = low + 3 + (Terrain.noise(x / 5.0, z / 5.0, 273) > 0 ? 1 : 0); y <= roof; y++) {
            s.set(x, y, z, Mat.AIR);
         }
      }
   }

   /** Above the trees: bare rock, gravel and thin turf, and on the highest tops a little snow. */
   private static void crag(Land.Sink s, int x, int z, int top, int drop, int rise, double over, double n, double u) {
      if (drop <= 1 && top + 5 * n > Range.SNOW_LINE) {
         s.set(x, top, z, Mat.SNOW);
         s.set(x, top + 1, z, Mat.of(Mat.SNOW_LAYERS, 1 + (int) (u * 2) + (rise > 0 ? 2 : 0)));
      } else if (n > 0.3) {
         s.set(x, top, z, Mat.GRAVEL);
      } else if (n < -0.05 && over < 9) {
         s.set(x, top, z, n < -0.4 ? Mat.MOSS : Mat.GRASS);
         Land.plant(s, x, top + 1, z, u < 0.4 ? Mat.SHORT_GRASS : u < 0.6 ? Mat.FERN : u < 0.66 ? Mat.SWEET_BERRY : 0);
      }
   }

   private static void floor(Land.Sink s, int x, int z, int top, int drop, int rise, double n, double damp, double blight, double u) {
      double v = Land.unit(x, z, 1038), patch = patch(x, z);
      if (blight > 0.25 + 0.5 * (Terrain.noise(x / 8.0, z / 8.0, 1040) * 0.5 + 0.5)) {
         // the dying side: dry earth, dead needles, ash drifting in
         int mat = blight + 0.35 * n > 0.62 ? Land.ash(x, z) : n > 0.2 ? Mat.PODZOL : n < -0.45 ? Mat.GRAVEL : patch > 0.05 ? Mat.COARSE : Mat.CINDER;
         s.set(x, top, z, mat);
         if (mat == Mat.COARSE || mat == Mat.PODZOL) {
            Land.plant(s, x, top + 1, z, u < 0.05 ? Mat.DEAD_BUSH : u < 0.11 && blight < 0.6 ? Mat.FERN : u < 0.12 ? Mat.BROWN_MUSHROOM : 0);
         }
         return;
      }
      double glade = Range.glade(x, z);
      for (int d = 1; d <= 2; d++) {
         s.set(x, top - d, z, Mat.DIRT);
      }
      int mat;
      if (glade > 0) {
         mat = patch > 0.6 ? Mat.MOSS : Mat.GRASS;
      } else if (patch + 0.55 * damp + 0.2 * n > 0.58) {
         mat = Mat.MOSS;
      } else if (n > 0.02) {
         mat = Mat.PODZOL;
      } else {
         mat = n < -0.52 ? Mat.COARSE : n < -0.42 ? Mat.ROOTED : Mat.GRASS;
      }
      if (drop >= 1 && mat != Mat.MOSS) {
         // steps show turf, with stone and moss in stretches
         double edge = Terrain.noise(x / 7.0, z / 7.0, 1045);
         mat = edge > 0.5 ? Mat.MOSS : edge < -0.42 ? Mat.MOSSY_COBBLE : mat;
      }
      s.set(x, top, z, mat);
      if (mat == Mat.MOSSY_COBBLE) {
         s.set(x, top + 1, z, Mat.MOSS_CARPET);
         return;
      }
      if (rise >= 1 && v < 0.8) {
         Land.plant(s, x, top + 1, z, u < 0.55 ? -Mat.LARGE_FERN : u < 0.8 ? Mat.FERN : u < 0.88 ? Mat.SPRUCE_LEAVES : 0);
         return;
      }
      if (glade > 0) {
         glade(s, x, z, top, glade, u, v);
         return;
      }
      double bank = Terrain.noise(x / 13.0, z / 13.0, 1041) + 0.45 * damp;
      int plant;
      if (bank > 0.08) {
         plant = u < 0.36 ? Mat.FERN : u < 0.74 ? -Mat.LARGE_FERN : u < 0.8 ? Mat.SHORT_GRASS : 0;
      } else if (mat == Mat.MOSS) {
         plant = u < 0.3 ? Mat.MOSS_CARPET : u < 0.46 ? Mat.FERN : u < 0.5 ? Mat.AZALEA : u < 0.53 ? Mat.BROWN_MUSHROOM : u < 0.56 ? Mat.LILY_VALLEY : 0;
      } else {
         plant = u < 0.24 ? Mat.FERN : u < 0.33 ? Mat.SHORT_GRASS : u < 0.36 ? Mat.SWEET_BERRY : u < 0.385 ? Mat.BROWN_MUSHROOM : u < 0.392 ? Mat.RED_MUSHROOM : u < 0.42 && mat == Mat.PODZOL ? Mat.DEAD_BUSH : 0;
      }
      Land.plant(s, x, top + 1, z, plant);
   }

   /** The light falls in here: grass to the knee, and drifts of white and deep blue flowers. */
   private static void glade(Land.Sink s, int x, int z, int top, double glade, double u, double v) {
      double drift = Terrain.noise(x / 9.0, z / 9.0, 1042);
      if (drift > 0.1 && v < 0.15 + 0.6 * Terrain.smooth(0, 0.2, glade)) {
         boolean blue = Terrain.noise(x / 70.0, z / 70.0, 1043) > 0.1;
         Land.plant(s, x, top + 1, z, blue ? (u < 0.75 ? Mat.CORNFLOWER : Mat.ALLIUM) : u < 0.75 ? Mat.LILY_VALLEY : Mat.AZURE_BLUET);
         return;
      }
      Land.plant(s, x, top + 1, z, u < 0.34 ? Mat.SHORT_GRASS : u < 0.62 ? -Mat.TALL_GRASS : u < 0.82 ? Mat.FERN : u < 0.9 ? -Mat.LARGE_FERN : 0);
   }
}
