package com.hollowcrown;

/**
 * What the region's ground is made of, column by column: the surface every region shows (snow and ice on Frost,
 * basalt and lava on Ember, turf and moss on Verdant, golden forest floor in the valley, ash in the Greywaste) and
 * the small plants on it. No game classes: Fill turns the materials into blocks, the tools draw them.
 *
 * The rules follow the builders' gradients in the research notes: the surface is chosen by slope (level ground,
 * scree, cliff), cliffs show layers, blocks change in veins and patches of some size, never as single-block speckle.
 */
public final class Land {
   public interface Sink {
      /** A solid column from the bottom of the world up to `top`. */
      void fill(int x, int z, int top, int interior);

      /** One of the ground's own blocks. */
      void set(int x, int y, int z, int mat);

      /** A block of a tree, rock or log: wood and stone push plants aside, leaves only fill air. */
      void add(int x, int y, int z, int mat);
   }

   /** Mountain rock starts where the land stands about this far above the plain. */
   public static final double ROCK = 6;
   /** Inside this distance low ground is the valley's; outside it, the Greywaste's. */
   public static final int VALLEY_GROUND = 1225;

   public static final int B_GREYWASTE = 0, B_RANGE = 1, B_VALLEY = 2, B_AMBER = 3, B_CRIMSON = 4, B_FROST = 5, B_EMBER = 6, B_VERDANT = 7, B_MEADOW = 8;
   /** The region's biomes, by the numbers above. They carry the colours of grass, leaves, sky and fog. */
   public static final String[] BIOMES = {"greywaste", "range", "valley", "valley_amber", "valley_crimson", "frost", "ember", "verdant", "meadow"};

   private Land() {
   }

   /** The chunk's ground and one or two blocks round it. */
   public static final class Ground {
      final int x0, z0;
      final boolean old;
      final int[] y = new int[20 * 20];
      final double[] exact = new double[20 * 20];

      /** `old`: the land the mountains are made from; otherwise the land as it is now. */
      Ground(int x0, int z0, boolean old) {
         this.x0 = x0;
         this.z0 = z0;
         this.old = old;
         for (int i = 0; i < 20; i++) {
            for (int j = 0; j < 20; j++) {
               double e = old ? Terrain.oldExact(x0 + i - 2, z0 + j - 2) : Terrain.exact(x0 + i - 2, z0 + j - 2);
               this.exact[i * 20 + j] = e;
               this.y[i * 20 + j] = (int) Math.round(e);
            }
         }
      }

      boolean inChunk(int x, int z) {
         return x >= this.x0 && x < this.x0 + 16 && z >= this.z0 && z < this.z0 + 16;
      }

      int at(int x, int z) {
         int i = x - this.x0 + 2, j = z - this.z0 + 2;
         return i >= 0 && i < 20 && j >= 0 && j < 20 ? this.y[i * 20 + j] : this.old ? Terrain.oldHeight(x, z) : Terrain.height(x, z);
      }
   }

   public static void build(int x0, int z0, Sink sink) {
      int locked = Valley.locked(x0, z0, true);
      Ground old = locked > 0 || Flora.reaches(x0, z0) ? new Ground(x0, z0, true) : null, now = locked < 2 ? new Ground(x0, z0, false) : null;
      for (int lx = 0; lx < 16; lx++) {
         for (int lz = 0; lz < 16; lz++) {
            int x = x0 + lx, z = z0 + lz;
            if (locked == 2 || locked == 1 && Valley.locked(x, z)) {
               column(sink, old, x, z); // the mountains, as they always were
            } else {
               ValleyPlants.column(sink, now, x, z);
            }
         }
      }
      if (old != null) {
         Flora.place(old, now, sink);
      }
      if (now != null) {
         ValleyFlora.place(now, sink);
      }
   }

   /** True where the mountains' own ground shows: the edge is ragged, so foothills do not end on a line. */
   public static boolean rocky(int x, int z, double rise) {
      return rise > ROCK + 4 * Terrain.noise(x / 11.0, z / 11.0, 141);
   }

   /** The valley's autumn colour here: below -0.12 gold (aspen groves), above 0.14 crimson (maples), amber between. */
   public static double autumn(int x, int z) {
      return Terrain.fbm(x / 60.0, z / 60.0, 301, 2);
   }

   /** The last chunk asked for: the game asks for each of its 16 squares once for every height. */
   private static final class Last {
      long chunk = Long.MIN_VALUE;
      final int[] biome = new int[16];
   }

   private static final ThreadLocal<Last> LAST = ThreadLocal.withInitial(Last::new);

   public static int biome(int x, int z) {
      if ((x & 3 | z & 3) != 0) {
         return biomeAt(x, z);
      }
      Last last = LAST.get();
      long chunk = (long) (x >> 4) << 32 | z >> 4 & 0xFFFFFFFFL;
      if (last.chunk != chunk) {
         last.chunk = chunk;
         java.util.Arrays.fill(last.biome, -1);
      }
      int i = x & 12 | (z & 12) >> 2;
      return last.biome[i] >= 0 ? last.biome[i] : (last.biome[i] = biomeAt(x, z));
   }

   private static int biomeAt(int x, int z) {
      if ((long) x * x + (long) z * z < 960L * 960 && Valley.open(x & ~3, z & ~3)) {
         return Valley.biome(x, z);
      }
      if (rocky(x, z, Terrain.mountain(x, z))) {
         return switch (Terrain.theme(x, z)) {
            case Terrain.T_FROST -> B_FROST;
            case Terrain.T_EMBER -> B_EMBER;
            case Terrain.T_VERDANT -> B_VERDANT;
            default -> B_RANGE;
         };
      }
      if ((long) x * x + (long) z * z >= (long) VALLEY_GROUND * VALLEY_GROUND) {
         return B_GREYWASTE;
      }
      // the castle stands on a meadow of its own (foliage pass, 2026-12-23: green like the valley's, it was autumn gold)
      if ((long) x * x + (long) z * z <= (long) (Region.PALACE + 2) * (Region.PALACE + 2) || Flora.woods(x, z) <= 0.02) {
         return B_MEADOW; // lush green (owner's form, 2026-12-21), against the woods' autumn gold
      }
      double a = autumn(x, z);
      return a < -0.12 ? B_VALLEY : a > 0.14 ? B_CRIMSON : B_AMBER;
   }

   /** Where Frost's snow begins. Lowest in the heart of the region; towards its borders only the peaks are white. */
   public static double snowLine(int x, int z) {
      double deep = Terrain.smooth(0.42, 0.8, Terrain.strength(x, z, Terrain.T_FROST));
      return 150 + 100 * (1 - deep) + 9 * Terrain.noise(x / 70.0, z / 70.0, 201);
   }

   // ---- one column ----

   static double unit(int x, int z, int salt) {
      return (Terrain.hash(x, z, salt) & 0xFFFF) / 65536.0;
   }

   private static void column(Sink s, Ground g, int x, int z) {
      int at = (x - g.x0 + 2) * 20 + z - g.z0 + 2;
      int top = g.y[at];
      int lowest = Math.min(Math.min(g.y[at - 20], g.y[at + 20]), Math.min(g.y[at - 1], g.y[at + 1]));
      int highest = Math.max(Math.max(g.y[at - 20], g.y[at + 20]), Math.max(g.y[at - 1], g.y[at + 1]));
      int drop = top - lowest, rise = highest - top;
      double r = Math.sqrt((double) x * x + (double) z * z);
      double m = Terrain.mountain(x, z);
      boolean valley = r < VALLEY_GROUND;
      int water = valley ? Terrain.oldWater(x, z) : Terrain.NO_WATER;
      int lava = Terrain.lava(x, z);
      if (lava != Terrain.NO_WATER) {
         s.fill(x, z, top, Mat.SMOOTH_BASALT);
         s.set(x, top, z, Mat.MAGMA);
         s.set(x, top - 1, z, unit(x, z, 160) < 0.5 ? Mat.MAGMA : Mat.BLACKSTONE);
         for (int y = top + 1; y <= lava; y++) {
            s.set(x, y, z, Mat.LAVA);
         }
         return;
      }
      if (water != Terrain.NO_WATER) {
         s.fill(x, z, top, Mat.STONE);
         double n = Terrain.noise(x / 9.0, z / 9.0, 84);
         s.set(x, top, z, n > 0.3 ? Mat.SAND : n < -0.45 ? Mat.CLAY : n < -0.2 ? Mat.MUD : Mat.GRAVEL);
         s.set(x, top - 1, z, Mat.CLAY);
         s.set(x, top - 2, z, Mat.CLAY);
         for (int y = top + 1; y <= water; y++) {
            s.set(x, y, z, Mat.WATER);
         }
         int fall = Terrain.fallTop(x, z);
         if (fall != Terrain.NO_WATER) {
            // the water of the pool above, dropping into this one
            for (int y = water + 1; y < fall; y++) {
               s.set(x, y, z, Mat.of(Mat.WATER, 8));
            }
            s.set(x, fall, z, Mat.WATER);
            return;
         }
         int brook = Terrain.brookLevel(x, z);
         if (brook != Terrain.NO_WATER) {
            // a mountain stream: where the reach above is higher, its water falls into this one
            s.set(x, top, z, unit(x, z, 168) < 0.6 ? Mat.GRAVEL : Mat.STONE);
            for (int i = 0; i < 4; i++) {
               int above = Terrain.brookLevel(x + (i == 0 ? 1 : i == 1 ? -1 : 0), z + (i == 2 ? 1 : i == 3 ? -1 : 0));
               for (int y = water + 1; above != Terrain.NO_WATER && y < above; y++) {
                  s.set(x, y, z, Mat.of(Mat.WATER, 8));
               }
            }
            return;
         }
         // where a trail meets water a low timber bridge carries it over: a deck one above the water on log piles
         double way = Terrain.trail(x, z);
         if (way < 3.4 && water == Terrain.WATER_Y && r < Region.RANGE_INNER) {
            if (way < 2.4 || (x + z & 1) == 0) {
               for (int y = top + 1; y <= water; y++) {
                  s.set(x, y, z, way < 2.4 ? Mat.WATER : Mat.SPRUCE_LOG);
               }
               s.set(x, water + 1, z, Mat.SPRUCE_PLANKS);
               if (way >= 2.4) {
                  s.set(x, water + 2, z, Mat.SPRUCE_FENCE);
               }
            }
            return;
         }
         if (water - top <= 2 && unit(x, z, 161) < 0.07 && Terrain.noise(x / 21.0, z / 21.0, 162) > 0.0) {
            s.set(x, water + 1, z, Mat.LILY_PAD);
         }
         return;
      }
      if (rocky(x, z, m)) {
         switch (Terrain.theme(x, z)) {
            case Terrain.T_FROST -> frost(s, g, at, x, z, top, drop, rise);
            case Terrain.T_EMBER -> ember(s, g, at, x, z, top, drop, rise);
            case Terrain.T_VERDANT -> verdant(s, x, z, top, drop, rise);
            default -> west(s, x, z, top, drop, rise);
         }
         cave(s, x, z, top, m);
      } else if (valley) {
         valley(s, x, z, top, r);
      } else {
         waste(s, x, z, top, r);
      }
   }

   /**
    * Caves and overhangs (owner's form, 2026-12-21): at the foot of a rock face seven or more high the rock is
    * hollowed three deep and three or four high, in patches, so a ledge hangs over a shelter. Not cave systems.
    */
   private static void cave(Sink s, int x, int z, int top, double m) {
      if (m < 30 || Terrain.noise(x / 13.0, z / 13.0, 271) + 0.5 * Terrain.noise(x / 90.0, z / 90.0, 272) < 0.6 || Terrain.trail(x, z) < 30) {
         return;
      }
      int low = top;
      for (int i = 0; i < 8; i++) {
         low = Math.min(low, Terrain.oldHeight(x + (int) Math.round(3 * Math.cos(i * Math.PI / 4)), z + (int) Math.round(3 * Math.sin(i * Math.PI / 4))));
      }
      if (top - low < 7 || Terrain.streamWater(x, z) != Terrain.NO_WATER) {
         return;
      }
      for (int y = low + 1, roof = low + 3 + (Terrain.noise(x / 5.0, z / 5.0, 273) > 0 ? 1 : 0); y <= roof; y++) {
         s.set(x, y, z, Mat.AIR);
      }
   }

   /** How far down a column's side shows: to the lowest neighbour, and a little more. */
   private static int shown(int drop) {
      return Math.min(drop + 1, 48);
   }

   private static int strata(int x, int z) {
      return (int) Math.round(7 * Terrain.noise(x / 46.0, z / 46.0, 81));
   }

   // ---- Frost ----

   private static void frost(Sink s, Ground g, int at, int x, int z, int top, int drop, int rise) {
      s.fill(x, z, top, Mat.STONE);
      double line = snowLine(x, z);
      int strata = strata(x, z);
      boolean snowy = top > line;
      // frozen falls: streaks of ice down the big faces
      double streak = Terrain.noise(x / 5.0, z / 5.0, 211) + 0.25 * Terrain.noise(x / 37.0, z / 37.0, 212);
      boolean ice = drop >= 6 && streak > 0.74 && snowy;
      for (int d = 0; d <= shown(drop); d++) {
         s.set(x, top - d, z, ice ? (streak > 0.9 ? Mat.BLUE_ICE : Mat.PACKED_ICE) : frostRock(x, top - d, z, strata));
      }
      // the glacier in its basin: ice with crevasses, drifted over with snow
      double basin = Math.hypot(x - Terrain.GLACIER_X, z - Terrain.GLACIER_Z);
      if (basin < 115 && Math.abs(top - Terrain.GLACIER_Y) < 14 && drop <= 2) {
         double flow = Math.sin((x * 0.55 + z * 0.83) / 7.0 + 3.2 * Terrain.noise(x / 44.0, z / 44.0, 213));
         double drift = Terrain.fbm(x / 19.0, z / 19.0, 214, 2);
         boolean crevasse = Math.abs(flow) < 0.11 && Terrain.noise(x / 60.0, z / 60.0, 215) > -0.3;
         for (int d = 0; d < 4; d++) {
            s.set(x, top - d, z, crevasse || d > 1 ? Mat.BLUE_ICE : Mat.PACKED_ICE);
         }
         if (!crevasse && drift > 0.12) {
            s.set(x, top, z, Mat.SNOW);
            snowLayers(s, g, at, x, z, top, rise);
         }
         return;
      }
      if (snowy) {
         boolean lies = drop <= 1 || drop <= 3 && Terrain.noise(x / 6.0, z / 6.0, 216) > -0.1 || top > 270 && drop <= 4;
         if (lies) {
            s.set(x, top, z, Mat.SNOW);
            if (drop <= 1) {
               s.set(x, top - 1, z, Mat.SNOW);
               snowLayers(s, g, at, x, z, top, rise);
            }
         } else if (drop <= 5 && unit(x, z, 217) < 0.5) {
            s.set(x, top + 1, z, Mat.of(Mat.SNOW_LAYERS, 1 + (int) (unit(x, z, 218) * 3))); // a dusting on the ledges
         }
         return;
      }
      // under the snow line: frost-shattered ground, thin cold turf, the first drifts
      if (drop <= 2) {
         double n = Terrain.fbm(x / 12.0, z / 12.0, 219, 2);
         if (rise >= 3) {
            s.set(x, top, z, Terrain.noise(x / 6.0, z / 6.0, 88) > -0.1 ? Mat.GRAVEL : Mat.COBBLE); // scree under the faces
            return;
         }
         double patch = Terrain.noise(x / 15.0, z / 15.0, 220) + (top - line) / 25.0;
         if (patch > 0.15) {
            s.set(x, top, z, Mat.SNOW);
            if (drop <= 1) {
               snowLayers(s, g, at, x, z, top, rise);
            }
         } else if (drop <= 1) {
            // alpine meadow on the level shelves: turf, short grass and mountain flowers
            s.set(x, top, z, n > 0.42 ? Mat.GRAVEL : n < -0.4 ? Mat.COARSE : n < 0.24 ? Mat.GRASS : Mat.STONE);
            if (n < 0.24 && n >= -0.4) {
               s.set(x, top - 1, z, Mat.DIRT);
               plant(s, x, top + 1, z, alpine(x, z, unit(x, z, 151)));
            }
         } else {
            s.set(x, top, z, n > 0 ? Mat.GRAVEL : Mat.COBBLE);
         }
      }
   }

   /** Snow lying in part-blocks, as deep as the ground's true height asks, so white slopes run smooth. */
   private static void snowLayers(Sink s, Ground g, int at, int x, int z, int top, int rise) {
      int layers = (int) Math.round((g.exact[at] - top + 0.5) * 8);
      if (rise >= 1) {
         layers = Math.max(layers, 3); // drifted against the step above
      }
      layers += (int) Math.round(1.5 * Terrain.noise(x / 4.0, z / 4.0, 221));
      if (layers >= 1) {
         s.set(x, top + 1, z, Mat.of(Mat.SNOW_LAYERS, Math.min(7, layers)));
      }
   }

   /** Frost's rock changes with height: dark at the foot, grey in the middle, pale near the top under the snow. */
   private static int frostRock(int x, int y, int z, int strata) {
      int band = Math.floorMod(y + strata, 23);
      double w = Terrain.noise(x / 13.0, z / 13.0 + y / 9.0, 87);
      double e = y + 7 * Terrain.noise(x / 45.0, z / 45.0, 261);
      if (e < 125) {
         return band < 2 ? Mat.TUFF : w > 0.5 ? Mat.COBBLED_DEEPSLATE : Mat.DEEPSLATE;
      }
      if (e < 140) {
         return band < 2 || w < -0.2 ? Mat.TUFF : w > 0.45 ? Mat.COBBLED_DEEPSLATE : Mat.STONE;
      }
      if (band < 2) {
         return Mat.TUFF; // dark seams
      }
      if (band == 11 || band == 12) {
         return e > 245 ? Mat.DIORITE : Mat.ANDESITE;
      }
      if (e > 260) {
         return w > 0.5 ? Mat.CALCITE : w < -0.5 ? Mat.ANDESITE : Mat.DIORITE;
      }
      if (e > 222) {
         return w > 0.45 ? Mat.DIORITE : w < -0.5 ? Mat.STONE : Mat.ANDESITE;
      }
      if (y > 215) {
         // rime and old ice in patches high up
         double rime = Terrain.noise(x / 9.0 + y / 6.0, z / 9.0, 222) + (y - 260) / 80.0;
         if (rime > 0.55) {
            return rime > 0.8 ? Mat.SNOW : Mat.CALCITE;
         }
      }
      return w > 0.55 ? Mat.COBBLE : w < -0.6 ? Mat.ANDESITE : Mat.STONE;
   }

   // ---- Ember ----

   private static void ember(Sink s, Ground g, int at, int x, int z, int top, int drop, int rise) {
      s.fill(x, z, top, Mat.SMOOTH_BASALT);
      int strata = strata(x, z);
      double heat = Terrain.fbm(x / 130.0, z / 130.0, 225, 2);
      // columnar basalt in great patches of the cliffs, layered beds elsewhere
      boolean columnar = Terrain.noise(x / 55.0, z / 55.0, 226) > -0.15;
      double seam = Terrain.noise(x / 3.5, z / 3.5, 223);
      for (int d = 0; d <= shown(drop); d++) {
         int y = top - d, mat;
         if (drop >= 3 && d >= 1 && seam > 0.8 && heat > 0.05 && Terrain.noise(x / 30.0, z / 30.0 + y / 14.0, 224) > 0) {
            mat = Mat.MAGMA; // glowing seams, ringed by dark rock
         } else if (columnar && drop >= 3) {
            int h = Terrain.hash(x, z, 227) & 15;
            mat = h == 0 ? Mat.BLACKSTONE : h < 3 ? Mat.SMOOTH_BASALT : Mat.BASALT;
         } else {
            int band = Math.floorMod(y + strata, 19);
            mat = band < 2 ? Mat.BLACKSTONE : band == 9 ? Mat.TUFF : band == 13 && Terrain.noise(x / 80.0, z / 80.0, 228) > 0.1 ? Mat.BROWN_TERRACOTTA
                  : Terrain.noise(x / 13.0, z / 13.0 + y / 9.0, 87) > 0.5 ? Mat.COBBLED_DEEPSLATE : Mat.SMOOTH_BASALT;
         }
         s.set(x, y, z, mat);
      }
      if (drop > 2) {
         return;
      }
      // beside a lava lake the rim glows
      int ix = x - g.x0 + 2, iz = z - g.z0 + 2;
      if (heat > -0.6 && (Terrain.lava(x + 1, z) != Terrain.NO_WATER || Terrain.lava(x - 1, z) != Terrain.NO_WATER || Terrain.lava(x, z + 1) != Terrain.NO_WATER
            || Terrain.lava(x, z - 1) != Terrain.NO_WATER) && ix >= 0 && iz >= 0) {
         s.set(x, top, z, unit(x, z, 229) < 0.7 ? Mat.MAGMA : Mat.BLACKSTONE);
         return;
      }
      // steam vents: a smoking hole in the crust here and there
      if (drop == 0 && rise == 0 && heat > -0.1 && unit(x, z, 232) < 0.0016) {
         s.set(x, top, z, Mat.AIR);
         s.set(x, top - 1, z, Mat.VENT);
         s.set(x, top - 2, z, Mat.MAGMA);
         return;
      }
      double n = Terrain.fbm(x / 13.0, z / 13.0, 230, 2);
      // cooled crust: plates of basalt with heat still showing in the cracks between them
      double crack = Math.abs(Terrain.noise(x / 15.0, z / 15.0, 231));
      int mat;
      if (drop <= 1 && crack < 0.04 && heat > 0.12) {
         mat = Mat.MAGMA;
      } else if (drop == 2) {
         mat = n > 0.2 ? Mat.GRAVEL : n < -0.3 ? Mat.TUFF : Mat.COBBLED_DEEPSLATE;
      } else {
         mat = n > 0.38 ? Mat.BLACKSTONE : n < -0.42 ? Mat.SOOT : n > 0.12 && n < 0.2 ? Mat.COBBLED_DEEPSLATE : n < -0.3 ? Mat.TUFF : Mat.SMOOTH_BASALT;
      }
      s.set(x, top, z, mat);
      if (mat == Mat.SOOT) {
         s.set(x, top - 1, z, Mat.BLACKSTONE);
         if (unit(x, z, 151) < 0.03) {
            s.set(x, top, z, Mat.COARSE);
            s.set(x, top + 1, z, Mat.DEAD_BUSH);
         }
      }
   }

   // ---- Verdant ----

   private static void verdant(Sink s, int x, int z, int top, int drop, int rise) {
      s.fill(x, z, top, Mat.STONE);
      int strata = strata(x, z);
      // how green: full in the heart of the region, thinning to bare rock at its borders
      double lush = Terrain.smooth(0.42, 0.7, Terrain.strength(x, z, Terrain.T_VERDANT) + 0.08 * Terrain.noise(x / 40.0, z / 40.0, 241));
      for (int d = 0; d <= shown(drop); d++) {
         int y = top - d, band = Math.floorMod(y + strata, 21);
         double moss = Terrain.noise(x / 7.0 + y / 5.0, z / 7.0, 242) + 0.3 * Terrain.noise(x / 31.0, z / 31.0, 243) + lush - 0.9;
         double w = Terrain.noise(x / 13.0, z / 13.0 + y / 9.0, 87);
         int mat = band < 2 ? Mat.TUFF : band == 12 ? Mat.DEEPSLATE : w > 0.55 ? Mat.COBBLE : w < -0.35 ? Mat.TUFF : y < 125 && w < 0.1 ? Mat.COBBLED_DEEPSLATE : Mat.STONE;
         s.set(x, y, z, moss > 0.45 ? Mat.MOSS : moss > 0.05 ? Mat.MOSSY_COBBLE : mat);
      }
      boolean green = unit(x, z, 244) < lush * 1.3;
      if (drop <= 4 && green) {
         // turf and moss lap over the cliff tops
         double n = Terrain.fbm(x / 10.0, z / 10.0, 245, 2);
         int mat = n > 0.38 ? Mat.MOSS : n < -0.5 ? Mat.PODZOL : n < -0.42 ? Mat.ROOTED : Mat.GRASS;
         s.set(x, top, z, mat);
         if (drop <= 2) {
            s.set(x, top - 1, z, Mat.DIRT);
            s.set(x, top - 2, z, Mat.DIRT);
            double u = unit(x, z, 151), flowers = Terrain.noise(x / 17.0, z / 17.0, 246);
            int plant = u < 0.22 ? Mat.SHORT_GRASS : u < 0.34 ? Mat.FERN : u < 0.40 ? -Mat.LARGE_FERN : u < 0.46 ? -Mat.TALL_GRASS
                  : u < 0.475 && mat == Mat.MOSS ? Mat.AZALEA : u < 0.48 && mat == Mat.MOSS ? Mat.FLOWERING_AZALEA_BUSH
                  : u < 0.51 && flowers > 0.45 ? Mat.BLUE_ORCHID : u < 0.53 && flowers < -0.5 ? Mat.ALLIUM : u < 0.56 && mat == Mat.MOSS ? Mat.MOSS_CARPET : 0;
            plant(s, x, top + 1, z, plant);
         }
      } else if (drop <= 2) {
         double n = Terrain.noise(x / 6.0, z / 6.0, 88);
         s.set(x, top, z, n > 0.4 ? Mat.GRAVEL : n < -0.4 ? Mat.MOSSY_COBBLE : Mat.STONE);
      }
   }

   static void plant(Sink s, int x, int y, int z, int plant) {
      if (plant < 0) {
         s.set(x, y, z, -plant);
         s.set(x, y + 1, z, -plant + 1); // the tall plants' top halves are the next material along
      } else if (plant > 0) {
         s.set(x, y, z, plant);
      }
   }

   // ---- the west shoulders ----

   private static void west(Sink s, int x, int z, int top, int drop, int rise) {
      s.fill(x, z, top, Mat.STONE);
      int strata = strata(x, z);
      for (int d = 0; d <= shown(drop); d++) {
         int y = top - d, band = Math.floorMod(y + strata, 29);
         double w = Terrain.noise(x / 13.0, z / 13.0 + y / 9.0, 87);
         // pale "royal" stone, so the Pass echoes the palace: diorite faces, white calcite seams, grey bands; darker at the foot
         int mat = band < 3 ? Mat.ANDESITE : band == 14 || band == 15 ? Mat.CALCITE : w > 0.5 ? Mat.STONE : w < -0.55 ? Mat.ANDESITE : Mat.DIORITE;
         if (y + 6 * Terrain.noise(x / 45.0, z / 45.0, 261) < 119) {
            mat = band < 3 ? Mat.TUFF : w > 0.3 ? Mat.ANDESITE : Mat.STONE;
         }
         s.set(x, y, z, mat);
      }
      if (drop > 2) {
         return;
      }
      double n = Terrain.noise(x / 6.0, z / 6.0, 88);
      double turf = Terrain.fbm(x / 16.0, z / 16.0, 251, 2) + (165 - top) / 55.0;
      if (top > 252 + 10 * Terrain.noise(x / 50.0, z / 50.0, 252) && drop <= 1) {
         s.set(x, top, z, Mat.SNOW);
         s.set(x, top + 1, z, Mat.of(Mat.SNOW_LAYERS, 1 + (int) (unit(x, z, 218) * 3)));
      } else if (turf > 0.25 && drop <= 1) {
         s.set(x, top, z, turf > 0.4 || n > 0 ? Mat.GRASS : Mat.COARSE);
         s.set(x, top - 1, z, Mat.DIRT);
         double u = unit(x, z, 151);
         plant(s, x, top + 1, z, alpine(x, z, u));
      } else if (rise >= 2) {
         s.set(x, top, z, n > -0.2 ? Mat.GRAVEL : Mat.COBBLE);
      } else {
         s.set(x, top, z, n > 0.45 ? Mat.GRAVEL : n < -0.45 ? Mat.ANDESITE : n > 0.1 && n < 0.18 ? Mat.CALCITE : n > 0.1 ? Mat.STONE : Mat.DIORITE);
      }
   }

   /** Mountain turf: short grass, and flowers in drifts on the level shelves under the snow line. */
   private static int alpine(int x, int z, double u) {
      double drift = Terrain.noise(x / 19.0, z / 19.0, 262);
      if (u < 0.3 * Terrain.smooth(0.2, 0.7, Math.abs(drift))) {
         double kind = Terrain.noise(x / 60.0, z / 60.0, 263);
         return drift > 0 ? (kind > 0 ? Mat.CORNFLOWER : Mat.AZURE_BLUET) : kind > 0 ? Mat.OXEYE : Mat.ALLIUM;
      }
      return u < 0.5 ? Mat.SHORT_GRASS : u < 0.56 ? Mat.FERN : 0;
   }

   // ---- the valley ----

   private static void valley(Sink s, int x, int z, int top, double r) {
      s.fill(x, z, top, Mat.STONE);
      s.set(x, top - 1, z, Mat.DIRT);
      s.set(x, top - 2, z, Mat.DIRT);
      s.set(x, top - 3, z, Mat.DIRT);
      if (r < Region.PALACE + 2) {
         s.set(x, top, z, Mat.GRASS); // the palace grounds belong to the palace
         return;
      }
      double u = unit(x, z, 151);
      if (Camps.near(x, z, 7)) {
         s.set(x, top, z, u < 0.3 ? Mat.COARSE : Mat.GRASS);
         // Frost's snow creeps over a camp's mound as it does over the turf around it (QC 2026-12-21: the mound of the
         // Frost mouth camp was a bare square cut out of the snow); the camp's own build clears what falls inside its ring
         double frost = Terrain.smooth(790, 980, r);
         if (frost > 0 && Terrain.theme(x, z) == Terrain.T_FROST
               && Terrain.noise(x / 13.0, z / 13.0, 154) + 0.4 * Terrain.noise(x / 4.0, z / 4.0, 164) < frost * 1.7 - 0.95) {
            s.set(x, top, z, Mat.GRASS);
            s.set(x, top + 1, z, Mat.of(Mat.SNOW_LAYERS, 1 + (int) (u * 2.5)));
         }
         return;
      }
      // the four routes show as worn trails
      // the four routes: near the palace the old stone road, through the meadows a soft worn trail (owner, 2026-12-21)
      double way = Terrain.trail(x, z);
      if (way < 5) {
         if (r < Region.PALACE + 130 + 25 * Terrain.noise(x / 30.0, z / 30.0, 157)) {
            if (road(s, x, z, top, way, u, false)) {
               return;
            }
         } else {
            double half = 1.5 + 0.9 * Terrain.noise(x / 26.0, z / 26.0, 152) + 0.5 * Terrain.noise(x / 6.0, z / 6.0, 165);
            if (way < half) {
               s.set(x, top, z, u < 0.5 ? Mat.PATH : u < 0.78 ? Mat.COARSE : u < 0.9 ? Mat.ROOTED : Mat.GRASS);
               return;
            }
            if (way < half + 1.6 && u < 0.5) {
               s.set(x, top, z, u < 0.15 ? Mat.COARSE : Mat.GRASS); // trodden: the grass stays short beside the trail
               return;
            }
         }
      }
      if (r < Region.RANGE_INNER + 80) {
         double shore = Terrain.shore(x, z);
         if (top == Terrain.WATER_Y && Terrain.reeds(x, z) && (Terrain.oldWater(x + 1, z) == top || Terrain.oldWater(x - 1, z) == top
               || Terrain.oldWater(x, z + 1) == top || Terrain.oldWater(x, z - 1) == top)) {
            // reeds on a shelf at the water's level
            s.set(x, top, z, u < 0.5 ? Mat.MUD : Mat.GRASS);
            for (int y = 1, tall = 1 + (int) (unit(x, z, 166) * 3); y <= tall; y++) {
               s.set(x, top + y, z, Mat.SUGAR_CANE);
            }
            return;
         }
         if (shore < 2.6 + 1.5 * Terrain.noise(x / 8.0, z / 8.0, 163)) {
            double n = Terrain.noise(x / 9.0, z / 9.0, 84);
            s.set(x, top, z, n > 0.3 ? Mat.SAND : n < -0.4 ? Mat.MUD : n < -0.1 ? Mat.COARSE : Mat.GRAVEL);
            return;
         }
      }
      // where a mountain region meets the valley its mark creeps out onto the turf
      double edge = Terrain.smooth(790, 980, r);
      if (edge > 0) {
         int theme = Terrain.theme(x, z);
         double creep = Terrain.noise(x / 13.0, z / 13.0, 154) + 0.4 * Terrain.noise(x / 4.0, z / 4.0, 164);
         if (creep < edge * 1.7 - 0.95) {
            if (theme == Terrain.T_FROST) {
               s.set(x, top, z, Mat.GRASS);
               s.set(x, top + 1, z, Mat.of(Mat.SNOW_LAYERS, 1 + (int) (u * 2.5)));
               return;
            }
            if (theme == Terrain.T_EMBER) {
               s.set(x, top, z, u < 0.4 ? Mat.COARSE : u < 0.6 ? Mat.SOOT : u < 0.8 ? Mat.GRAVEL : Mat.TUFF);
               if (u < 0.04) {
                  s.set(x, top, z, Mat.COARSE);
                  s.set(x, top + 1, z, Mat.DEAD_BUSH);
               }
               return;
            }
         }
      }
      double woods = Flora.woods(x, z);
      double n = Terrain.fbm(x / 9.0, z / 9.0, 82, 2);
      double rich = verge(x, z, r, way);
      if (woods > 0.02 && rich < 0.15) {
         // forest floor: leaf litter and bare earth in patches under the trees
         int mat = n > 0.28 ? Mat.PODZOL : n < -0.46 ? Mat.COARSE : n > 0.04 && n < 0.1 ? Mat.ROOTED : Mat.GRASS;
         s.set(x, top, z, mat);
         int plant = u < 0.11 ? Mat.FERN : u < 0.2 ? Mat.SHORT_GRASS : u < 0.225 ? -Mat.LARGE_FERN : u < 0.237 && mat == Mat.PODZOL ? Mat.BROWN_MUSHROOM
               : u < 0.241 && mat == Mat.PODZOL ? Mat.RED_MUSHROOM : u < 0.247 ? Mat.SWEET_BERRY : u < 0.2476 ? Mat.PUMPKIN : 0;
         plant(s, x, top + 1, z, mat == Mat.COARSE && plant != 0 ? (u < 0.02 ? Mat.DEAD_BUSH : 0) : plant);
      } else {
         meadow(s, x, z, top, n, u, woods, rich);
      }
   }

   /**
    * Open meadow (redesigned 2026-12-21; foliage pass 2026-12-23): rock on the knolls' crowns, a little bare earth,
    * and everywhere else something growing. `rich` is above 0 on the verges of the road to the castle's bridge.
    */
   private static void meadow(Sink s, int x, int z, int top, double n, double u, double woods, double rich) {
      // rock breaks through on the knolls' crowns
      if (rich <= 0 && Terrain.knoll(x, z) + 0.2 * Terrain.noise(x / 6.0, z / 6.0, 176) > 0.9) {
         s.set(x, top, z, n > 0.2 ? Mat.MOSSY_COBBLE : n < -0.25 ? Mat.ANDESITE : Mat.STONE);
         if (u < 0.3) {
            s.set(x, top + 1, z, Mat.MOSS_CARPET);
         }
         return;
      }
      if (n < -0.62 && rich <= 0) {
         s.set(x, top, z, Mat.COARSE);
         return;
      }
      s.set(x, top, z, Mat.GRASS);
      plant(s, x, top + 1, z, meadowPlant(x, z, woods, rich));
   }

   /**
    * What grows on one block of meadow turf (foliage pass, 2026-12-23): 0 for nothing, a material, or a tall plant's
    * lower half negated. The valley's meadows and the castle's own meadow both ask here, so they are one meadow.
    *
    * Layers, thickest first: grass of three heights on nearly every block; wildflowers in drifts 10 to 40 blocks
    * across, seven families, one leading each drift with daisies and a tall kind through it; carpets of fallen
    * petals; bushes in loose clumps; single flowers sprinkled through the grass between the drifts.
    *
    * @param woods Flora.woods here (ferns thicken towards a wood's edge); rich 0 to 1, how much of a flower border
    *              this is (the verges of the road to the bridge)
    */
   public static int meadowPlant(int x, int z, double woods, double rich) {
      double u = unit(x, z, 151), f = unit(x, z, 174);
      double patch = Terrain.noise(x / 19.0, z / 19.0, 153) + 0.35 * Terrain.noise(x / 7.0, z / 7.0, 172) + 0.75 * rich;
      double hue = Terrain.fbm(x / 120.0, z / 120.0, 171, 2) + 0.04 * Terrain.noise(x / 9.0, z / 9.0, 177);
      if (rich > 0) {
         hue = 0.45 * Terrain.noise(x / 34.0, z / 34.0, 183); // a border changes colour every few dozen blocks
      }
      if (patch > 0.36 && f < 0.18 + 0.7 * Terrain.smooth(0.36, 0.85, patch)) {
         return flower(x, z, hue, f, rich);
      }
      // fallen petals lie in carpets round the pink and white drifts
      if (hue > -0.09 && hue < 0.18 && Terrain.noise(x / 11.0, z / 11.0, 180) > 0.42 && f < 0.7) {
         return Mat.of(Mat.PINK_PETALS, (int) (unit(x, z, 184) * 4) | (Terrain.hash(x, z, 185) & 3) << 2);
      }
      // bushes in loose clumps, some in flower
      if (Terrain.noise(x / 16.0, z / 16.0, 179) > 0.45 && f > 0.7) {
         return f > 0.93 ? Mat.FLOWERING_AZALEA : f > 0.84 ? Mat.AZALEA_LEAVES : Mat.OAK_LEAVES;
      }
      // grass of three heights on nearly every block, ferns thickest at the wood's edge and in the damp hollows
      double lee = Terrain.noise(x / 23.0, z / 23.0, 173);
      double tall = lee > 0.1 ? 0.76 : 0.6, fern = woods > -0.07 || lee < -0.45 ? 0.9 : 0.82;
      if (u < 0.36) {
         return Mat.SHORT_GRASS;
      }
      if (u < tall) {
         return -Mat.TALL_GRASS;
      }
      if (u < fern) {
         return Mat.FERN;
      }
      if (u < 0.9) {
         return -Mat.LARGE_FERN;
      }
      if (u < 0.965) {
         // single flowers through the grass, whatever the meadow's colour
         int k = Terrain.hash(x, z, 186) % 6;
         return k == 0 ? Mat.DANDELION : k == 1 ? Mat.OXEYE : k == 2 ? Mat.CORNFLOWER : k == 3 ? Mat.POPPY : k == 4 ? Mat.AZURE_BLUET : Mat.ALLIUM;
      }
      return 0;
   }

   /** One flower of a drift: the family by `hue`, its kinds in patches, daisies through all of them, the tall kind sparingly. */
   private static int flower(int x, int z, double hue, double f, double rich) {
      double second = Terrain.noise(x / 13.0, z / 13.0, 178);
      boolean high = f < 0.07 + 0.16 * rich; // the tall kind stands over the drift
      if (unit(x, z, 187) < 0.09) {
         return Mat.OXEYE;
      }
      if (hue < -0.33) {
         return high ? -Mat.ROSE_BUSH : second < -0.3 ? Mat.RED_TULIP : Mat.POPPY;
      }
      if (hue < -0.21) {
         return second > 0.1 ? Mat.ORANGE_TULIP : second < -0.45 ? Mat.DANDELION : Mat.POPPY;
      }
      if (hue < -0.09) {
         return second > 0.45 ? Mat.AZURE_BLUET : Mat.CORNFLOWER;
      }
      if (hue < 0.04) {
         return second > 0.3 ? Mat.AZURE_BLUET : second < -0.45 ? Mat.LILY_VALLEY : second < -0.1 ? Mat.WHITE_TULIP : Mat.OXEYE;
      }
      if (hue < 0.16) {
         return high ? -Mat.PEONY : second > 0.35 ? Mat.WHITE_TULIP : Mat.PINK_TULIP;
      }
      if (hue < 0.28) {
         return high ? -Mat.LILAC : second > 0.5 ? Mat.CORNFLOWER : Mat.ALLIUM;
      }
      return high ? -Mat.SUNFLOWER : second > 0.45 ? Mat.ORANGE_TULIP : Mat.DANDELION;
   }

   /**
    * How much of a flower border a column is, 0 to 1: the verges of the road that runs from the south up to the
    * castle's bridge, from the road's kerb out to about nine blocks, fading away 480 blocks from the castle.
    */
   static double verge(int x, int z, double r, double way) {
      if (z <= 0 || Math.abs(x) > 0.8 * z || r > 480 || way < 3.4 || way > 9.5) {
         return 0;
      }
      return (1 - Terrain.smooth(5.5, 9.5, way + 1.5 * Terrain.noise(x / 9.0, z / 9.0, 188))) * (1 - Terrain.smooth(400, 480, r));
   }

   /**
    * The old kingdom's stone road (owner, 2026-12-21: in the Greywaste and near the palace): paved stretches,
    * cracked and sunk stretches, kerbstones, and stretches the ash or the grass has drifted over, where enough
    * stones still show to follow it. False where this column is left to the land.
    */
   private static boolean road(Sink s, int x, int z, int top, double way, double u, boolean waste) {
      double half = 2.4 + 0.5 * Terrain.noise(x / 31.0, z / 31.0, 158);
      if (way > half + 1) {
         return false;
      }
      double state = Terrain.noise(x / 48.0, z / 48.0, 159) + 0.25 * Terrain.noise(x / 9.0, z / 9.0, 167);
      int whole = waste ? Mat.COBBLE : Mat.MOSSY_BRICKS;
      if (way > half) {
         // kerbstones
         if (u < (state > 0.05 ? 0.75 : state > -0.4 ? 0.35 : 0.12)) {
            s.set(x, top, z, u < 0.2 ? whole : Mat.STONE_BRICKS);
            return true;
         }
         return false;
      }
      int mat;
      if (state > 0.05) {
         mat = u < 0.5 ? Mat.STONE_BRICKS : u < 0.68 ? Mat.CRACKED_BRICKS : u < 0.8 ? whole : u < 0.92 ? Mat.ANDESITE : Mat.GRAVEL;
      } else if (state > -0.4) {
         mat = u < 0.16 ? Mat.STONE_BRICKS : u < 0.32 ? Mat.CRACKED_BRICKS : u < 0.55 ? Mat.COBBLE : u < 0.8 ? Mat.GRAVEL : 0;
      } else {
         mat = u < 0.1 ? Mat.CRACKED_BRICKS : u < 0.2 ? Mat.COBBLE : u < 0.45 ? Mat.GRAVEL : 0;
      }
      if (mat == 0) {
         return false;
      }
      s.set(x, top, z, mat);
      return true;
   }

   // ---- the Greywaste ----

   /** The ash itself: pale drifts, darker cinders, gravel and bare tuff showing through. */
   public static int ash(int x, int z) {
      double n = Terrain.fbm(x / 17.0, z / 17.0, 83, 2);
      // the ground has dried and split: dark cracks in a net
      double crack = Math.abs(Terrain.noise(x / 21.0, z / 21.0, 155));
      if (crack < 0.03 && Terrain.fbm(x / 95.0, z / 95.0, 156, 2) > 0.05) {
         return Mat.CINDER;
      }
      return n > 0.42 ? Mat.GRAVEL : n > 0.3 ? Mat.CINDER : n < -0.5 ? Mat.DEAD_CORAL : n < -0.4 ? Mat.TUFF : Mat.ASH;
   }

   private static void waste(Sink s, int x, int z, int top, double r) {
      s.fill(x, z, top, Mat.STONE);
      s.set(x, top - 1, z, Mat.TUFF);
      s.set(x, top - 2, z, Mat.TUFF);
      s.set(x, top - 3, z, Mat.TUFF);
      double u = unit(x, z, 151);
      double way = Terrain.trail(x, z);
      if (way < 5 && !Camps.near(x, z, 6) && road(s, x, z, top, way, u, true)) {
         return;
      }
      int mat = ash(x, z);
      // the swells read from afar: cinders gather in the hollows, the crests are bleached pale
      double swell = Terrain.wasteSwell(x, z) * Terrain.wasteFade(r) + 0.25 * Terrain.noise(x / 9.0, z / 9.0, 409);
      if (swell < -0.42 && mat == Mat.ASH) {
         mat = u < 0.6 ? Mat.CINDER : Mat.SOOT;
      } else if (swell > 0.5 && (mat == Mat.CINDER || mat == Mat.GRAVEL)) {
         mat = Mat.ASH;
      }
      // at the mountains' feet each region stains the ash
      double foot = 1 - Terrain.smooth(Region.RANGE_OUTER + 40, Region.RANGE_OUTER + 420, r);
      if (foot > 0) {
         int theme = Terrain.theme(x, z);
         double creep = Terrain.noise(x / 14.0, z / 14.0, 154) + 0.4 * Terrain.noise(x / 4.0, z / 4.0, 164);
         if (creep < foot * 1.6 - 0.8) {
            if (theme == Terrain.T_EMBER) {
               mat = u < 0.45 ? Mat.CINDER : u < 0.7 ? Mat.SOOT : u < 0.88 ? Mat.SMOOTH_BASALT : Mat.BLACKSTONE;
            } else if (theme == Terrain.T_FROST) {
               s.set(x, top, z, mat);
               s.set(x, top + 1, z, Mat.of(Mat.SNOW_LAYERS, 1 + (int) (u * 2.5)));
               return;
            } else if (theme == Terrain.T_VERDANT) {
               mat = u < 0.55 ? Mat.COARSE : u < 0.8 ? Mat.GRASS : Mat.MOSS;
            }
         }
      }
      s.set(x, top, z, mat);
      if (u < 0.004 && (mat == Mat.ASH || mat == Mat.CINDER)) {
         s.set(x, top, z, Mat.COARSE);
         s.set(x, top + 1, z, Mat.DEAD_BUSH);
      }
   }
}
