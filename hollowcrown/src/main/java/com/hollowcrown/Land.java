package com.hollowcrown;

/**
 * Puts the region's ground together, chunk by chunk: the valley (ValleyPlants, ValleyFlora), the dark forest range
 * round it (RangeGround, RangeFlora) and the open ash beyond (here and Flora). No game classes: Fill turns the
 * materials into blocks, the tools draw them.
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

   public static final int B_GREYWASTE = 0, B_RANGE = 1, B_VALLEY = 2, B_AMBER = 3, B_CRIMSON = 4, B_MEADOW = 5, B_FOOT = 6;
   /**
    * The region's biomes, by the numbers above. They carry the colours of grass, leaves, sky and fog. The files of the
    * four old mountain regions (frost, ember, verdant) stay in the mod so worlds made with them still open.
    */
   public static final String[] BIOMES = {"greywaste", "range", "valley", "valley_amber", "valley_crimson", "meadow", "range_foot"};

   private Land() {
   }

   /** The chunk's ground and two blocks round it. */
   public static final class Ground {
      final int x0, z0;
      final int[] y = new int[20 * 20];

      Ground(int x0, int z0) {
         this.x0 = x0;
         this.z0 = z0;
         for (int i = 0; i < 20; i++) {
            for (int j = 0; j < 20; j++) {
               this.y[i * 20 + j] = Terrain.height(x0 + i - 2, z0 + j - 2);
            }
         }
      }

      boolean inChunk(int x, int z) {
         return x >= this.x0 && x < this.x0 + 16 && z >= this.z0 && z < this.z0 + 16;
      }

      int at(int x, int z) {
         int i = x - this.x0 + 2, j = z - this.z0 + 2;
         return i >= 0 && i < 20 && j >= 0 && j < 20 ? this.y[i * 20 + j] : Terrain.height(x, z);
      }
   }

   public static void build(int x0, int z0, Sink sink) {
      Ground ground = new Ground(x0, z0);
      for (int lx = 0; lx < 16; lx++) {
         for (int lz = 0; lz < 16; lz++) {
            int x = x0 + lx, z = z0 + lz;
            double r = Math.sqrt((double) x * x + (double) z * z);
            if (Range.ash(x, z, r)) {
               WasteGround.column(sink, ground, x, z, ground.at(x, z), r);
            } else if (Range.dark(x, z) > 0.5 || r > Region.RANGE_INNER + 200) {
               RangeGround.column(sink, ground, x, z);
            } else {
               ValleyPlants.column(sink, ground, x, z);
            }
         }
      }
      Flora.place(ground, sink);
      RangeFlora.place(ground, sink);
      if (Valley.locked(x0, z0, true) < 2) {
         ValleyFlora.place(ground, sink);
      }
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
      double r = Math.sqrt((double) x * x + (double) z * z);
      if (Range.ash(x, z, r)) {
         return B_GREYWASTE;
      }
      // the green darkens in two steps from the meadow to the forest
      double dark = Range.dark(x, z);
      return dark > 1.5 || r > Region.RANGE_INNER + 200 ? B_RANGE : dark > 0.1 ? B_FOOT : Valley.biome(x, z);
   }

   static double unit(int x, int z, int salt) {
      return (Terrain.hash(x, z, salt) & 0xFFFF) / 65536.0;
   }

   static void plant(Sink s, int x, int y, int z, int plant) {
      if (plant < 0) {
         s.set(x, y, z, -plant);
         s.set(x, y + 1, z, -plant + 1); // the tall plants' top halves are the next material along
      } else if (plant > 0) {
         s.set(x, y, z, plant);
      }
   }

   /**
    * The old kingdom's stone road (owner, 2026-12-21: in the Greywaste and near the palace): paved stretches,
    * cracked and sunk stretches, kerbstones, and stretches the ash or the grass has drifted over, where enough
    * stones still show to follow it. False where this column is left to the land.
    */
   static boolean road(Sink s, int x, int z, int top, double way, double u, boolean waste) {
      if (waste) {
         int stone = wasteRoad(x, z, way, u);
         if (stone != 0) {
            s.set(x, top, z, stone);
         }
         return stone != 0;
      }
      double half = roadHalf(x, z);
      if (way > half + 1) {
         return false;
      }
      double state = roadState(x, z);
      int whole = Mat.MOSSY_BRICKS;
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

   /** Half the paved width of the old stone road here, without its kerbs. */
   static double roadHalf(int x, int z) {
      return 2.4 + 0.5 * Terrain.noise(x / 31.0, z / 31.0, 158);
   }

   /** How well the road has lasted here: above 0.05 paved, above -0.4 cracked and sunken, below that drifted over. */
   static double roadState(int x, int z) {
      return Terrain.noise(x / 48.0, z / 48.0, 159) + 0.25 * Terrain.noise(x / 9.0, z / 9.0, 167);
   }

   /**
    * The stone of the Greywaste's road in this column, or 0 where the ash has it. The ash lies across it in tongues,
    * the stones change in patches, and the dark kerbs outlast the paving, so two lines always lead on.
    */
   private static int wasteRoad(int x, int z, double way, double u) {
      double half = roadHalf(x, z);
      if (way > half + 1) {
         return 0;
      }
      double state = roadState(x, z);
      if (way > half) {
         double run = Terrain.noise(x / 6.0, z / 6.0, 1301) + 0.5 * (u - 0.5);
         return run > (state > 0.05 ? -0.38 : state > -0.4 ? -0.22 : -0.26) ? run > 0.42 ? Mat.DEEPSLATE : Mat.COBBLED_DEEPSLATE : 0;
      }
      double tongue = Terrain.noise(x / 9.0, z / 4.5, 1302) + 0.35 * (u - 0.5);
      if (tongue > (state > 0.05 ? 0.62 : state > -0.4 ? 0.28 : 0.15)) {
         return 0;
      }
      double patch = Terrain.noise(x / 4.0, z / 4.0, 1303) + 0.9 * (u - 0.5);
      if (state > 0.05) {
         return patch > 0.42 ? Mat.ANDESITE : patch > -0.3 ? Mat.STONE_BRICKS : patch > -0.52 ? Mat.CRACKED_BRICKS : Mat.COBBLE;
      }
      return patch > 0.4 ? Mat.GRAVEL : patch > 0.12 ? Mat.COBBLE : patch > -0.18 ? Mat.STONE_BRICKS : patch > -0.45 ? Mat.CRACKED_BRICKS : Mat.TUFF;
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

   static void waste(Sink s, int x, int z, int top, double r) {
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
      // the forest's dead earth creeps out over the first of the ash
      double foot = 1 - Terrain.smooth(Region.RANGE_OUTER + 20, Region.RANGE_OUTER + 240, r);
      if (foot > 0 && Terrain.noise(x / 14.0, z / 14.0, 154) + 0.4 * Terrain.noise(x / 4.0, z / 4.0, 164) < foot * 1.5 - 0.95) {
         mat = u < 0.45 ? Mat.COARSE : u < 0.75 ? Mat.CINDER : Mat.GRAVEL;
      }
      s.set(x, top, z, mat);
      if (u < 0.004 && (mat == Mat.ASH || mat == Mat.CINDER)) {
         s.set(x, top, z, Mat.COARSE);
         s.set(x, top + 1, z, Mat.DEAD_BUSH);
      }
   }
}
