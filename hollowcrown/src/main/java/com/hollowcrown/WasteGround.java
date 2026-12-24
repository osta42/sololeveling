package com.hollowcrown;

/**
 * The Greywaste's ground: what lies on top of each column (docs/overhaul/outer/ash-ground.md). Each of the six lands
 * has its own, chosen by slope and by the parts of the land WasteLand names (crest, trough, spine, floor, rim ...).
 * Blocks change in veins, patches and beds, never as single-block speckle. Pure: Fill turns the materials into blocks.
 */
final class WasteGround {
   /** Beyond this the ground is Land.ash alone and nothing lies loose: Fill.ashEdge carries it on in chunks that straddle the fog wall. */
   private static final int PLAIN = Region.FOG_WALL - 26;
   /** The land of a column that belongs to none: by the fog wall and at the dying forest. */
   private static final int NONE = -1;
   /** Beds of rock from the bottom up, repeated, each about 2 blocks thick. */
   private static final int[][] BEDS = new int[Waste.KINDS][];

   static {
      BEDS[Waste.DUNES] = new int[] {Mat.TUFF, Mat.TUFF, Mat.ANDESITE, Mat.STONE, Mat.TUFF, Mat.ANDESITE};
      BEDS[Waste.RIDGES] = new int[] {Mat.BLACKSTONE, Mat.SMOOTH_BASALT, Mat.DEEPSLATE, Mat.DEEPSLATE, Mat.TUFF, Mat.COBBLED_DEEPSLATE, Mat.BLACKSTONE, Mat.DEEPSLATE, Mat.SMOOTH_BASALT};
      BEDS[Waste.CHANNELS] = new int[] {Mat.TUFF, Mat.DRIPSTONE, Mat.STONE, Mat.TUFF, Mat.DRIPSTONE, Mat.ANDESITE, Mat.TUFF, Mat.DRIPSTONE, Mat.BROWN_TERRACOTTA};
      BEDS[Waste.CRATERS] = new int[] {Mat.SMOOTH_BASALT, Mat.COBBLED_DEEPSLATE, Mat.BLACKSTONE, Mat.TUFF, Mat.SMOOTH_BASALT, Mat.COBBLED_DEEPSLATE};
      BEDS[Waste.FLATS] = new int[] {Mat.TUFF, Mat.ANDESITE, Mat.TUFF, Mat.DEEPSLATE};
      BEDS[Waste.BURIED] = new int[] {Mat.STONE, Mat.TUFF, Mat.ANDESITE, Mat.TUFF, Mat.COBBLE};
   }

   private WasteGround() {
   }

   /** One column as its land sees it. patch: about -1 to 1, streaks some 25 blocks wide. tilt: how the beds of rock lean here. */
   private record Spot(int x, int z, int top, double slope, double patch, double tilt) {
   }

   /** Writes one column of the ash; how many eighths of a block of it lie loose on top. */
   static int column(Land.Sink s, Land.Ground g, int x, int z, int top, double r) {
      int i = (x - g.x0 + 2) * 20 + z - g.z0 + 2;
      int drop = top - Math.min(Math.min(g.y[i - 20], g.y[i + 20]), Math.min(g.y[i - 1], g.y[i + 1]));
      int land = land(x, z, r);
      double tilt = land == NONE ? 0 : 0.06 * x - 0.045 * z + 5 * Terrain.noise(x / 120.0, z / 120.0, 1801) + 0.8 * Terrain.noise(x / 13.0, z / 13.0, 1802);
      s.fill(x, z, top, Mat.STONE);
      for (int d = 1; d <= Math.max(3, Math.min(drop, 40)); d++) {
         s.set(x, top - d, z, land == NONE ? Mat.TUFF : bed(land, top - d, tilt));
      }
      double u = Land.unit(x, z, 151), way = Terrain.trail(x, z);
      if (way < 5 && !Camps.near(x, z, 6) && Land.road(s, x, z, top, way, u, true)) {
         return 0;
      }
      double slope = slope(g, i);
      Spot at = new Spot(x, z, top, slope, vein(x, z, 22, 2.2, 1803), tilt);
      int mat = land == NONE ? Land.ash(x, z) : drop >= 2 ? bed(land, top, tilt) : switch (land) {
         case Waste.DUNES -> dunes(at);
         case Waste.RIDGES -> ridges(at);
         case Waste.CHANNELS -> channels(at);
         case Waste.CRATERS -> craters(at);
         case Waste.FLATS -> flats(at);
         default -> buried(at);
      };
      // the forest's dead earth creeps out over the first of the ash
      double foot = 1 - Terrain.smooth(Region.RANGE_OUTER + 20, Region.RANGE_OUTER + 240, r);
      if (foot > 0 && Terrain.noise(x / 14.0, z / 14.0, 154) + 0.4 * Terrain.noise(x / 4.0, z / 4.0, 164) < foot * 1.5 - 0.95) {
         mat = Terrain.noise(x / 6.0, z / 6.0, 1804) > -0.12 ? Mat.CINDER : Mat.COARSE;
      }
      s.set(x, top, z, mat);
      if (u < 0.003 && land != Waste.FLATS && (mat == Mat.ASH || mat == Mat.CINDER || mat == Mat.COARSE)) {
         s.set(x, top + 1, z, Mat.DEAD_BUSH);
         return 0;
      }
      int thin = layers(x, z, slope, mat, way, r);
      if (thin > 0) {
         s.add(x, top + 1, z, Mat.of(loose(mat, land), thin));
      }
      return thin;
   }

   private static final java.util.concurrent.ConcurrentHashMap<Long, Land.Ground> LOOKED = new java.util.concurrent.ConcurrentHashMap<>();
   private static final Land.Sink NOWHERE = new Land.Sink() {
      @Override
      public void fill(int x, int z, int top, int interior) {
      }

      @Override
      public void set(int x, int y, int z, int mat) {
      }

      @Override
      public void add(int x, int y, int z, int mat) {
      }
   };

   /** How many eighths of a block of loose ash the land lays on a column: for camps and places that meet it. 0 off the ash. */
   static int layers(int x, int z) {
      double r = Math.sqrt((double) x * x + (double) z * z);
      if (!Range.ash(x, z, r)) {
         return 0;
      }
      int x0 = x & ~15, z0 = z & ~15;
      long key = (long) x0 << 32 | z0 & 0xFFFFFFFFL;
      Land.Ground g = LOOKED.get(key);
      if (g == null) {
         g = new Land.Ground(x0, z0);
         if (LOOKED.size() > 160) {
            LOOKED.clear();
         }
         LOOKED.put(key, g);
      }
      return column(NOWHERE, g, x, z, g.at(x, z), r);
   }

   // ---- which land ----

   /** The kind of land a column's ground follows. The lands reach into each other in tongues. */
   private static int land(int x, int z, double r) {
      if (r > PLAIN) {
         return NONE;
      }
      double wild = Terrain.smooth(Region.RANGE_OUTER + 20, Region.RANGE_OUTER + 200, r)
            * (1 - Terrain.smooth(Region.FOG_WALL - 230, Region.FOG_WALL - 70, r + 40 * Terrain.noise(x / 60.0, z / 60.0, 1805)));
      if (wild < 1 && wild < 0.5 + 0.6 * Terrain.noise(x / 24.0, z / 24.0, 1806)) {
         return NONE;
      }
      int best = 0;
      double most = -1;
      for (int k = 0; k < Waste.KINDS; k++) {
         double w = WasteLand.land(x, z, k);
         if (w >= 1) {
            return k;
         }
         double v = w <= 0 ? -1 : w + 0.35 * Terrain.noise(x / 28.0, z / 28.0, 1810 + k);
         if (v > most) {
            most = v;
            best = k;
         }
      }
      return best;
   }

   /** How steep the ground is, from the plane that fits the 25 columns round it: a whole block's step does not make it jump. */
   private static double slope(Land.Ground g, int i) {
      int sx = 0, sz = 0;
      for (int a = -2; a <= 2; a++) {
         for (int b = -2; b <= 2; b++) {
            int y = g.y[i + a * 20 + b];
            sx += a * y;
            sz += b * y;
         }
      }
      return Math.hypot(sx, sz) / 50;
   }

   /** Patches drawn out along the wind, bent and ragged at the edge; `wide` blocks across, `stretch` times as long. About -1 to 1. */
   private static double vein(int x, int z, double wide, double stretch, int salt) {
      double along = x * WasteLand.WIND_X + z * WasteLand.WIND_Z, side = z * WasteLand.WIND_X - x * WasteLand.WIND_Z, bend = Terrain.noise(x / (1.7 * wide), z / (1.7 * wide), salt + 40);
      return Terrain.noise(along / (wide * stretch) + 0.4 * bend, side / wide + 0.9 * bend, salt) + 0.24 * Terrain.noise(x / 5.3, z / 5.3, salt + 41);
   }

   private static int bed(int land, int y, double tilt) {
      int[] beds = BEDS[land];
      return beds[Math.floorMod((int) Math.floor((y + tilt) / 1.9), beds.length)];
   }

   // ---- the six grounds ----

   /** Pale crests, grey flanks combed by the wind, and between the dunes the rock they wander over. */
   private static int dunes(Spot s) {
      double bare = WasteLand.trough(s.x, s.z) + 0.75 * s.patch;
      if (bare > 0.95) {
         return bare > 1.3 ? Mat.ANDESITE : bare > 1.08 ? Mat.TUFF : Mat.GRAVEL;
      }
      // the wind's own ripples lie across it
      double along = s.x * WasteLand.WIND_X + s.z * WasteLand.WIND_Z;
      double comb = Math.sin(0.6 * (along + 11 * Terrain.noise(s.x / 48.0, s.z / 48.0, 1820) + 3 * Terrain.noise(s.x / 14.0, s.z / 14.0, 1821)));
      double tone = 0.15 + 0.9 * WasteLand.crest(s.x, s.z) - 0.55 * WasteLand.lee(s.x, s.z) - 0.45 * WasteLand.trough(s.x, s.z) + 0.6 * s.patch + 0.3 * comb;
      return tone > 0.42 ? Mat.PALE_ASH : tone < -0.95 ? Mat.CINDER : Mat.ASH;
   }

   /** Bare dark rock in tilted beds, broken rock below it, hard cinder between, ash only in the lee. */
   private static int ridges(Spot s) {
      double rock = 1.15 * WasteLand.spine(s.x, s.z) + 0.9 * s.slope + 0.5 * s.patch;
      if (rock > 0.68) {
         return bed(Waste.RIDGES, s.top, 2 * s.tilt);
      }
      if (rock > 0.5) {
         return Mat.COBBLED_DEEPSLATE;
      }
      double lee = vein(s.x, s.z, 31, 3, 1830);
      return lee > 0.42 ? Mat.ASH : lee < -0.5 ? Mat.TUFF : s.patch < -0.42 ? Mat.SOOT : Mat.CINDER;
   }

   /** Gravel floors with ribbons of brown earth, banks that show their beds, thin grey ash above. */
   private static int channels(Spot s) {
      double bank = WasteLand.bank(s.x, s.z), floor = WasteLand.floor(s.x, s.z), hard = WasteLand.hard(s.x, s.z);
      double ribbon = Terrain.noise(s.x / 19.0 + 0.7 * Terrain.noise(s.x / 50.0, s.z / 50.0, 1840), s.z / 19.0, 1841);
      if (floor + 0.3 * s.patch > 0.5) {
         return ribbon > 0.46 ? Mat.COARSE : ribbon > 0.27 ? Mat.DRIPSTONE : ribbon < -0.42 ? Mat.TUFF : Math.abs(ribbon) < 0.05 ? Mat.CINDER : Mat.GRAVEL;
      }
      if (hard > 0.3 || bank + 0.8 * s.slope + 0.4 * s.patch > 0.75) {
         return bed(Waste.CHANNELS, s.top, s.tilt);
      }
      return bank > 0.12 ? (s.patch > 0 ? Mat.DRIPSTONE : Mat.GRAVEL) : s.patch > 0.52 ? Mat.GRAVEL : s.patch < -0.55 ? Mat.TUFF : Mat.ASH;
   }

   /** Cinder and shattered rock on the rims, and in each bowl a deposit of its own. */
   private static int craters(Spot s) {
      double bowl = WasteLand.bowl(s.x, s.z), rim = WasteLand.rim(s.x, s.z);
      if (bowl + 0.25 * s.patch > 0.52) {
         double kind = Terrain.noise((s.x + 0.6 * s.z) / 560, (s.z - 0.6 * s.x) / 560, 1850) - 0.03, grain = Terrain.noise(s.x / 7.0, s.z / 7.0, 1851);
         return kind > 0.22 ? (grain > 0.2 ? Mat.SMOOTH_BASALT : Mat.SOOT) : kind > 0 ? (grain > 0.28 ? Mat.BONE : Mat.PALE_ASH)
               : kind > -0.22 ? (grain > 0 ? Mat.BLACKSTONE : Mat.SMOOTH_BASALT) : grain > 0.25 ? Mat.COARSE : Mat.DRIPSTONE;
      }
      double shattered = rim + 0.7 * s.slope + 0.5 * s.patch;
      if (shattered > 0.85) {
         return bed(Waste.CRATERS, s.top, 2 * s.tilt);
      }
      return shattered > 0.66 ? Mat.COBBLED_DEEPSLATE : shattered > 0.02 || bowl > 0.1 ? Mat.CINDER : s.patch < -0.55 ? Mat.GRAVEL : Mat.ASH;
   }

   /** A pale crust split into great plates, those in places into small ones; some worn down to the rock, some drifted over. */
   private static int flats(Spot s) {
      double drift = vein(s.x, s.z, 17, 4, 1865);
      double wx = s.x + 6 * Terrain.noise(s.x / 23.0, s.z / 23.0, 1860) + 1.6 * Terrain.noise(s.x / 5.0, s.z / 5.0, 1861);
      double wz = s.z + 6 * Terrain.noise(s.x / 23.0, s.z / 23.0, 1862) + 1.6 * Terrain.noise(s.x / 5.0, s.z / 5.0, 1863);
      double[] great = plate(wx, wz, 31, 1866);
      // the cracks open and close along the way, and the wind has filled some
      double open = 1 - 1.3 * Terrain.smooth(0.2, 0.5, drift);
      if (great[0] < 2.3 * open) {
         return great[0] < 0.9 && drift < 0 ? Mat.SOOT : Mat.CINDER;
      }
      double split = Terrain.noise(s.x / 64.0 + 0.3, s.z / 64.0, 1867) + 0.25;
      if (split > 0) {
         double[] small = plate(wx, wz, 11, 1868);
         if (small[0] < Math.min(1.25, 3.5 * split) * open) {
            return Mat.CINDER;
         }
         if (small[1] < 0.2 * Math.min(1, 3 * split)) {
            return small[1] < 0.07 ? Mat.DEEPSLATE : small[1] < 0.14 ? Mat.TUFF : Mat.ANDESITE;
         }
      }
      return drift > 0.4 ? Mat.ASH : Mat.PALE_ASH;
   }

   /** Cells of a net about `size` across: how far this point is from the net's line, and a number from 0 to 1 that is the cell's own. */
   private static double[] plate(double x, double z, double size, int salt) {
      int cx = (int) Math.floor(x / size), cz = (int) Math.floor(z / size), own = 0;
      double first = 1e9, second = 1e9;
      for (int a = cx - 1; a <= cx + 1; a++) {
         for (int b = cz - 1; b <= cz + 1; b++) {
            int h = Terrain.hash(a, b, salt);
            double dx = (a + (h & 0xFF) / 255.0) * size - x, dz = (b + (h >> 8 & 0xFF) / 255.0) * size - z, d = Math.sqrt(dx * dx + dz * dz);
            if (d < first) {
               second = first;
               first = d;
               own = h;
            } else if (d < second) {
               second = d;
            }
         }
      }
      return new double[] {second - first, (own >> 16 & 0xFF) / 256.0};
   }

   /** The lines of a lost town's walls and floors, worn level with the ground, between hummocks of grey and brown ash. */
   private static int buried(Spot s) {
      double mound = WasteLand.mound(s.x, s.z), show = Terrain.fbm(s.x / 42.0, s.z / 42.0, 1870, 2) + 0.12 - 0.5 * mound;
      if (show > 0) {
         // the streets run as WasteLand's hummocks lie
         double wx = s.x + 9 * Terrain.noise(s.x / 50.0, s.z / 50.0, 1291) + 45 * Terrain.noise(s.x / 230.0, s.z / 230.0, 1300);
         double wz = s.z + 9 * Terrain.noise(s.x / 50.0, s.z / 50.0, 1292) + 45 * Terrain.noise(s.x / 230.0, s.z / 230.0, 1301);
         double a = wx * 0.94 + wz * 0.342, b = wz * 0.94 - wx * 0.342;
         int ca = (int) Math.floor(a / 15), cb = (int) Math.floor(b / 12), h = Terrain.hash(ca, cb, 1871);
         double ia = a - ca * 15, ib = b - cb * 12, wa = 9 + (h & 3), wb = 7 + (h >> 2 & 3);
         boolean in = (h >> 4 & 7) < 6 && ia > 1 && ia < 1 + wa && ib > 1 && ib < 1 + wb;
         if (in && (ia < 2.5 || ia > wa - 0.5 || ib < 2.5 || ib > wb - 0.5)) {
            int run = Terrain.hash((int) Math.floor(a / 3), (int) Math.floor(b / 3), 1872) & 7;
            return run < 3 ? Mat.STONE_BRICKS : run < 5 ? Mat.CRACKED_BRICKS : run < 7 ? Mat.COBBLE : Mat.GRAVEL;
         }
         if (in && show > 0.14) {
            return s.patch > 0.12 ? Mat.COBBLE : s.patch > -0.25 ? Mat.GRAVEL : Mat.ANDESITE;
         }
         if (!in && show > 0.2 && (ia < 1 || ib < 1)) {
            return Mat.GRAVEL; // the lanes
         }
      }
      return mound + 0.6 * s.patch > 0.72 ? Mat.PALE_ASH : s.patch > 0.62 ? Mat.COARSE : s.patch > 0.5 ? Mat.DRIPSTONE : s.patch < -0.55 ? Mat.CINDER : Mat.ASH;
   }

   // ---- loose ash ----

   private static boolean soft(int mat) {
      return mat == Mat.ASH || mat == Mat.PALE_ASH || mat == Mat.CINDER || mat == Mat.SOOT;
   }

   /** What lies loose here: the ground's own ash, or what the wind of this land brings on to bare rock. */
   private static int loose(int mat, int land) {
      return mat == Mat.PALE_ASH || !soft(mat) && land == Waste.FLATS ? Mat.PALE_ASH_LAYERS
            : mat == Mat.CINDER || mat == Mat.SOOT || !soft(mat) && (land == Waste.RIDGES || land == Waste.CRATERS) ? Mat.CINDER_LAYERS : Mat.ASH_LAYERS;
   }

   /**
    * How many eighths of a block of ash lie loose on a column. Terrain.height is the true height rounded, so the part
    * lost by rounding goes back on as thin layers and the slope shows no contour lines. On nearly level ground one
    * eighth's edge would run ruler-straight for a long way, so it is ruffled first. Bare ground keeps ash only as
    * drifts against the next step up, which hide it.
    */
   private static int layers(int x, int z, double slope, int mat, double way, double r) {
      if (way < 4 || r > PLAIN) {
         return 0; // the roads are ash-roads'
      }
      double s = Terrain.exact(x, z) + 0.5, v = (s - Math.floor(s)) * 8;
      double fine = Terrain.noise(x / 2.7, z / 2.7, 1880), broad = Terrain.noise(x / 8.5, z / 8.5, 1881), level = 1 - Terrain.smooth(0.12, 0.45, slope);
      if (soft(mat)) {
         v += level * (0.75 * fine + 1.1 * broad);
         // on the most level ground the eighths gather into one low bank, with a clean sweep before it
         v += (1 - Terrain.smooth(0.05, 0.14, slope)) * (Math.max(0, Math.min(8, 1.9 * (v - 3.4))) - v);
      } else {
         v = ((v - 4.2) * 1.9 * Terrain.smooth(-0.45, 0.2, broad) + 0.8 * fine) * (1 - Terrain.smooth(0.16, 0.36, slope)); // none stays on a steep one
      }
      if (way < 10) {
         v = Math.min(v, (way - 4) * 1.3 + fine);
      }
      v *= 1 - Terrain.smooth(PLAIN - 70, PLAIN, r);
      return Math.max(0, Math.min(8, (int) Math.floor(v)));
   }
}
