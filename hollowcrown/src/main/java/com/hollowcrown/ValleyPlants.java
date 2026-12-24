package com.hollowcrown;

/**
 * The valley's ground and the small plants on it, column by column (overhaul of 2026-12-23): green from the castle to
 * the mountains' foot. Locked columns never come here (Valley.locked). No game classes.
 *
 * No step of the land may show as a line of bare earth. A column that stands above its neighbour is moss, stone or
 * roots here and there instead of turf, and something tall grows against the foot of nearly every step.
 */
final class ValleyPlants {
   private ValleyPlants() {
   }

   /** Inside this distance of the crag the Citadel's own code dresses the ground (CastleMeadow). */
   static final int CRAG_FOOT = 40;

   static void column(Land.Sink s, Land.Ground g, int x, int z) {
      int at = (x - g.x0 + 2) * 20 + z - g.z0 + 2, top = g.y[at];
      int drop = top - Math.min(Math.min(g.y[at - 20], g.y[at + 20]), Math.min(g.y[at - 1], g.y[at + 1]));
      int rise = Math.max(Math.max(g.y[at - 20], g.y[at + 20]), Math.max(g.y[at - 1], g.y[at + 1])) - top;
      double r = Math.sqrt((double) x * x + (double) z * z);
      s.fill(x, z, top, Mat.STONE);
      for (int d = 1; d <= 3 + Math.min(drop, 6); d++) {
         s.set(x, top - d, z, Mat.DIRT);
      }
      if (r < Region.PALACE && Valley.crag(x, z) < CRAG_FOOT) {
         s.set(x, top, z, Mat.GRASS);
         return;
      }
      double u = Land.unit(x, z, 151);
      if (Camps.near(x, z, 7)) {
         s.set(x, top, z, u < 0.3 ? Mat.COARSE : Mat.GRASS);
         if (r > 850 && Terrain.theme(x, z) == Terrain.T_FROST && creep(x, z) < Terrain.smooth(790, 980, r) * 1.7 - 0.95) {
            s.set(x, top, z, Mat.GRASS);
            s.set(x, top + 1, z, Mat.of(Mat.SNOW_LAYERS, 1 + (int) (u * 2.5)));
         }
         return;
      }
      double way = ValleyPaths.way(x, z);
      if (way < 4) {
         int path = ValleyPaths.surface(x, z, r, way, u);
         if (path != 0) {
            s.set(x, top, z, path);
            return;
         }
      }
      double e = Valley.edge(x, z), sink = Valley.sink(x, z, r, e);
      if (sink > 0.08) {
         sink(s, x, z, top, sink, u);
         return;
      }
      if (r > 850) {
         // the mountains' own mark, creeping out over the last of the turf: snow under Frost, cinders under Ember
         double edge = Terrain.smooth(845, 975, r);
         int theme = Terrain.theme(x, z);
         if ((theme == Terrain.T_FROST || theme == Terrain.T_EMBER) && creep(x, z) < edge * 1.7 - 0.95) {
            if (theme == Terrain.T_FROST) {
               s.set(x, top, z, Mat.GRASS);
               s.set(x, top + 1, z, Mat.of(Mat.SNOW_LAYERS, 1 + (int) (u * 2.5)));
            } else {
               s.set(x, top, z, u < 0.4 ? Mat.COARSE : u < 0.6 ? Mat.SOOT : u < 0.8 ? Mat.GRAVEL : Mat.TUFF);
            }
            return;
         }
      }
      double woods = Valley.woods(x, z), damp = Valley.hollow(x, z), n = Terrain.fbm(x / 9.0, z / 9.0, 82, 2);
      if (drop >= 3 || drop == 2 && rise >= 2) {
         rock(s, x, z, top, drop, n, u);
         return;
      }
      if (woods > 0.03) {
         floor(s, x, z, top, drop, rise, woods, damp, n, u);
      } else {
         meadow(s, x, z, top, drop, rise, r, way, woods, damp, n, u);
      }
   }

   private static double creep(int x, int z) {
      return Terrain.noise(x / 13.0, z / 13.0, 154) + 0.4 * Terrain.noise(x / 4.0, z / 4.0, 164);
   }

   /** The last two columns before the mountains' water: heaped stone under moss and bushes, so its end is no clean edge. */
   private static boolean bank(Land.Sink s, int x, int z, int top, double u) {
      boolean wet = false;
      for (int d = 1; d <= 2 && !wet; d++) {
         wet = water(x + d, z) || water(x - d, z) || water(x, z + d) || water(x, z - d);
      }
      if (!wet) {
         return false;
      }
      double n = Terrain.noise(x / 3.1, z / 3.1, 868), m = Terrain.noise(x / 4.3, z / 4.3, 869);
      for (int d = 0; d <= 4; d++) {
         double w = Terrain.noise(x / 4.0 + (top - d) / 3.0, z / 4.0, 857);
         s.set(x, top - d, z, d == 0 && n < 0.3 ? Mat.MOSS : w > 0.15 ? Mat.MOSSY_COBBLE : w > -0.4 ? Mat.STONE : Mat.ANDESITE);
      }
      if (n > 0.3) {
         s.set(x, top + 1, z, u < 0.5 ? Mat.MOSSY_COBBLE : Mat.STONE);
         s.set(x, top + 2, z, Mat.MOSS_CARPET);
      } else if (m > 0.12) {
         s.set(x, top + 1, z, Mat.OAK_LEAVES);
         if (m > 0.4) {
            s.set(x, top + 2, z, Mat.OAK_LEAVES);
         }
      } else {
         Land.plant(s, x, top + 1, z, u < 0.4 ? -Mat.LARGE_FERN : u < 0.65 ? Mat.FERN : u < 0.85 ? Mat.SHORT_GRASS : Mat.MOSS_CARPET);
      }
      return true;
   }

   private static boolean water(int x, int z) {
      return Valley.locked(x, z) && Terrain.water(x, z) != Terrain.NO_WATER;
   }

   /** Where a mountain stream goes underground: a dry bed of boulders and gravel under moss, fern at its sides. */
   private static void sink(Land.Sink s, int x, int z, int top, double sink, double u) {
      if (bank(s, x, z, top, u)) {
         return;
      }
      double n = Terrain.noise(x / 5.0, z / 5.0, 853), m = Terrain.noise(x / 11.0, z / 11.0, 854);
      int mat = sink < 0.45 && n < 0.1 ? Mat.GRASS : m > -0.05 ? Mat.MOSS : n > 0.3 ? Mat.MOSSY_COBBLE : n > 0.12 ? Mat.STONE : n > -0.3 ? Mat.GRAVEL : Mat.MOSS;
      s.set(x, top, z, mat);
      double v = Land.unit(x, z, 855);
      if (sink > 0.4 && Terrain.noise(x / 3.4, z / 3.4, 856) > 0.5) {
         s.set(x, top + 1, z, v < 0.5 ? Mat.MOSSY_COBBLE : v < 0.8 ? Mat.STONE : Mat.ANDESITE);
         if (Terrain.noise(x / 3.4, z / 3.4, 856) > 0.8) {
            s.set(x, top + 2, z, v < 0.6 ? Mat.MOSSY_COBBLE : Mat.STONE);
         } else if (u < 0.4) {
            s.set(x, top + 2, z, Mat.MOSS_CARPET);
         }
      } else if (mat == Mat.GRASS || mat == Mat.MOSS) {
         Land.plant(s, x, top + 1, z, u < 0.3 ? Mat.FERN : u < 0.45 ? -Mat.LARGE_FERN : u < 0.62 ? Mat.SHORT_GRASS : u < 0.75 && mat == Mat.MOSS ? Mat.MOSS_CARPET : u < 0.78 && mat == Mat.MOSS ? Mat.AZALEA : 0);
      } else if (u < 0.12) {
         s.set(x, top + 1, z, Mat.MOSS_CARPET);
      }
   }

   /** A steep spot: weathered stone under moss, not a wall of earth. */
   private static void rock(Land.Sink s, int x, int z, int top, int drop, double n, double u) {
      for (int d = 0; d <= Math.min(drop, 8); d++) {
         double w = Terrain.noise(x / 5.0 + (top - d) / 4.0, z / 5.0, 857);
         s.set(x, top - d, z, d == 0 && n > -0.2 ? Mat.MOSS : w > 0.35 ? Mat.MOSSY_COBBLE : w < -0.45 ? Mat.ANDESITE : w < -0.1 ? Mat.MOSS : Mat.STONE);
      }
      if (n > -0.2) {
         Land.plant(s, x, top + 1, z, u < 0.35 ? Mat.FERN : u < 0.6 ? Mat.SHORT_GRASS : u < 0.75 ? Mat.MOSS_CARPET : 0);
      }
   }

   /** Green to the ground: what a column shows where its side stands open to a lower neighbour. */
   private static int stepped(int x, int z, int turf) {
      double n = Terrain.noise(x / 7.0, z / 7.0, 858) + 0.35 * (Land.unit(x, z, 859) - 0.5);
      return n > -0.72 ? Mat.MOSS : n < -0.95 ? Mat.MOSSY_COBBLE : turf;
   }

   /** What grows against the foot of a step, hiding it: 0 where nothing does. */
   private static int against(double u, double damp, boolean wood) {
      if (u < 0.1) {
         return Mat.OAK_LEAVES;
      }
      return u < (wood || damp > 0.3 ? 0.62 : 0.3) ? -Mat.LARGE_FERN : u < 0.9 ? -Mat.TALL_GRASS : Mat.FERN;
   }

   /** The woods' floor: moss, needles, roots and bare earth in patches that hang together, fern and low growth over it. */
   private static void floor(Land.Sink s, int x, int z, int top, int drop, int rise, double woods, double damp, double n, double u) {
      double deep = Terrain.smooth(0.03, 0.3, woods), cool = Valley.cool(x, z);
      double patch = Terrain.noise(x / 14.0, z / 14.0, 861);
      int mat;
      if (patch + 0.3 * n + 0.5 * damp > 0.42) {
         mat = Mat.MOSS;
      } else if (n + 0.35 * cool > 0.34 - 0.14 * deep) {
         mat = Mat.PODZOL;
      } else if (n < -0.56) {
         mat = Mat.COARSE;
      } else if (n > 0.02 && n < 0.07) {
         mat = Mat.ROOTED;
      } else {
         mat = Mat.GRASS;
      }
      if (drop >= 1 && mat != Mat.MOSS) {
         mat = mat == Mat.GRASS ? stepped(x, z, mat) : u < 0.5 ? Mat.MOSS : mat == Mat.COARSE ? Mat.ROOTED : mat;
      }
      s.set(x, top, z, mat);
      if (mat == Mat.MOSSY_COBBLE) {
         s.set(x, top + 1, z, Mat.MOSS_CARPET);
         return;
      }
      double v = Land.unit(x, z, 862);
      if (rise >= 1 && v < 0.85) {
         Land.plant(s, x, top + 1, z, against(u, damp, true));
         return;
      }
      if (mat == Mat.COARSE || mat == Mat.ROOTED) {
         Land.plant(s, x, top + 1, z, u < 0.16 ? Mat.FERN : u < 0.22 ? Mat.MOSS_CARPET : 0);
         return;
      }
      // fern stands in banks, with stretches of low moss and grass between them
      double bank = Terrain.noise(x / 12.0, z / 12.0, 863) + 0.4 * damp;
      int plant;
      if (bank > 0.12) {
         plant = u < 0.42 ? Mat.FERN : u < 0.72 ? -Mat.LARGE_FERN : u < 0.86 ? Mat.SHORT_GRASS : 0;
      } else if (mat == Mat.MOSS) {
         plant = u < 0.28 ? Mat.MOSS_CARPET : u < 0.42 ? Mat.SHORT_GRASS : u < 0.52 ? Mat.FERN : u < 0.56 ? Mat.AZALEA : u < 0.575 ? Mat.FLOWERING_AZALEA_BUSH : u < 0.60 ? Mat.LILY_VALLEY : 0;
      } else {
         plant = u < 0.38 ? Mat.SHORT_GRASS : u < 0.52 ? Mat.FERN : u < 0.58 ? -Mat.TALL_GRASS : mat == Mat.PODZOL && u < 0.60 ? Mat.BROWN_MUSHROOM : mat == Mat.PODZOL && u < 0.606 ? Mat.RED_MUSHROOM
               : u < 0.615 ? Mat.SWEET_BERRY : 0;
      }
      // spring flowers carpet the ground where the trees stand thin
      double carpet = Terrain.noise(x / 24.0, z / 24.0, 864);
      if (mat != Mat.PODZOL && carpet > 0.34 && v < 0.62 * Terrain.smooth(0.34, 0.6, carpet)) {
         plant = Terrain.noise(x / 90.0, z / 90.0, 865) > 0 ? (v < 0.08 ? Mat.ALLIUM : Mat.CORNFLOWER) : v < 0.1 ? Mat.OXEYE : Mat.LILY_VALLEY;
      }
      Land.plant(s, x, top + 1, z, plant);
   }

   private static void meadow(Land.Sink s, int x, int z, int top, int drop, int rise, double r, double way, double woods, double damp, double n, double u) {
      double moss = Terrain.noise(x / 17.0, z / 17.0, 866) + 0.6 * damp;
      int mat = moss > 0.55 ? Mat.MOSS : n < -0.68 && way > 6 ? Mat.COARSE : Mat.GRASS;
      if (drop >= 1) {
         mat = stepped(x, z, Mat.GRASS);
      }
      s.set(x, top, z, mat);
      if (mat == Mat.COARSE) {
         Land.plant(s, x, top + 1, z, u < 0.5 ? Mat.SHORT_GRASS : 0);
         return;
      }
      if (mat == Mat.MOSSY_COBBLE) {
         s.set(x, top + 1, z, Mat.MOSS_CARPET);
         return;
      }
      double rich = verge(x, z, r, way);
      if (rise >= 1 && way > 5 && Land.unit(x, z, 862) < 0.95 - 0.2 * near(x, z, r)) {
         Land.plant(s, x, top + 1, z, against(u, damp, false));
         return;
      }
      Land.plant(s, x, top + 1, z, plant(x, z, r, woods, damp, rich));
   }

   /** 1 in the castle's own meadow, whose grass is shorter, fading out well into the valley without a line. */
   private static double near(int x, int z, double r) {
      return 1 - Terrain.smooth(215, 440, r + 70 * Terrain.noise(x / 85.0, z / 85.0, 867));
   }

   /**
    * What grows on one block of meadow: a material, 0 for nothing, or a tall plant's lower half negated. Grass of three
    * heights that changes from stretch to stretch; flowers in drifts of one family; fern by the woods and in the damp.
    *
    * @param rich 0 to 1, how much of a flower border this is
    */
   static int plant(int x, int z, double r, double woods, double damp, double rich) {
      double u = Land.unit(x, z, 151), f = Land.unit(x, z, 174), near = near(x, z, r);
      double patch = Terrain.noise(x / 21.0, z / 21.0, 153) + 0.35 * Terrain.noise(x / 7.0, z / 7.0, 172) + 0.75 * rich + 0.06 * near - 0.5 * damp;
      double hue = rich > 0 ? 0.5 * Terrain.noise(x / 34.0, z / 34.0, 183) : Terrain.fbm(x / 115.0, z / 115.0, 171, 2) + 0.05 * Terrain.noise(x / 9.0, z / 9.0, 177);
      if (patch > 0.4 && f < 0.16 + 0.62 * Terrain.smooth(0.4, 0.9, patch)) {
         return flower(x, z, hue, f, rich);
      }
      if (hue > -0.04 && hue < 0.16 && Terrain.noise(x / 11.0, z / 11.0, 180) > 0.5 && f < 0.6) {
         return Mat.of(Mat.PINK_PETALS, (int) (Land.unit(x, z, 184) * 4) | (Terrain.hash(x, z, 185) & 3) << 2);
      }
      if (Terrain.noise(x / 16.0, z / 16.0, 179) > 0.5 + 0.12 * near && f > 0.72) {
         return f > 0.95 ? Mat.FLOWERING_AZALEA : Mat.OAK_LEAVES;
      }
      // the height of the grass: cropped short near the castle and on open downs, standing tall in the lee of the woods
      double lee = Terrain.noise(x / 44.0, z / 44.0, 173) + 0.3 * Terrain.noise(x / 13.0, z / 13.0, 868) - 0.55 * near + 0.3 * damp;
      double shorter = 0.5 - 0.3 * Terrain.smooth(-0.3, 0.5, lee) + 0.22 * near, fern = 0.05 + 0.22 * Terrain.smooth(-0.12, 0.03, woods) + 0.3 * damp;
      if (u < shorter) {
         return Mat.SHORT_GRASS;
      }
      if (u < 0.92 - fern) {
         return lee > -0.45 || u > 0.8 ? -Mat.TALL_GRASS : Mat.SHORT_GRASS;
      }
      if (u < 0.92) {
         return f < 0.6 ? Mat.FERN : -Mat.LARGE_FERN;
      }
      if (u < 0.975) {
         int k = Terrain.hash(x, z, 186) % 11; // single flowers through the grass; yellow only ever like this
         return k == 0 ? Mat.DANDELION : k < 3 ? Mat.OXEYE : k < 5 ? Mat.CORNFLOWER : k < 7 ? Mat.POPPY : k < 9 ? Mat.AZURE_BLUET : Mat.ALLIUM;
      }
      return 0;
   }

   /** One flower of a drift: red, blue, white, pink or purple by `hue`, daisies through all of them, the tall kind sparingly. */
   private static int flower(int x, int z, double hue, double f, double rich) {
      double second = Terrain.noise(x / 13.0, z / 13.0, 178);
      boolean high = f < 0.05 + 0.15 * rich;
      if (Land.unit(x, z, 187) < 0.09) {
         return Mat.OXEYE;
      }
      if (hue < -0.24) {
         return high ? -Mat.ROSE_BUSH : second < -0.3 ? Mat.RED_TULIP : Mat.POPPY;
      }
      if (hue < -0.08) {
         return second > 0.45 ? Mat.AZURE_BLUET : Mat.CORNFLOWER;
      }
      if (hue < 0.04) {
         return second > 0.3 ? Mat.AZURE_BLUET : second < -0.45 ? Mat.LILY_VALLEY : second < -0.1 ? Mat.WHITE_TULIP : Mat.OXEYE;
      }
      if (hue < 0.16) {
         return high ? -Mat.PEONY : second > 0.35 ? Mat.WHITE_TULIP : Mat.PINK_TULIP;
      }
      if (hue < 0.32) {
         return high ? -Mat.LILAC : second > 0.5 ? Mat.CORNFLOWER : Mat.ALLIUM;
      }
      return second > 0.2 ? Mat.CORNFLOWER : second < -0.4 ? Mat.BLUE_ORCHID : Mat.AZURE_BLUET;
   }

   /** The flower borders along the way up to the bridge: 1 beside the path, gone about ten blocks from it and 470 from the castle. */
   static double verge(int x, int z, double r, double way) {
      if (z < 214 || Math.abs(x) > (r < 325 ? 18 : 0.6 * z) || r > 470 || way > 11) {
         return 0;
      }
      return (1 - Terrain.smooth(3.5, 10, way + 1.8 * Terrain.noise(x / 9.0, z / 9.0, 188))) * (1 - Terrain.smooth(390, 470, r));
   }
}
