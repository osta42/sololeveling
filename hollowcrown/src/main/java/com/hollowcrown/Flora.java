package com.hollowcrown;

/**
 * The open ash's dead trees, boulders and pebbles (Trees), beyond the dark forest range. Every object is decided by its
 * own position, so neighbouring chunks agree and every world gets the same land. No game classes. The range's own
 * trees are RangeFlora's, the valley's ValleyFlora's.
 */
public final class Flora {
   private Flora() {
   }

   /** The valley's woods as they were before its overhaul: the land's old swells near the mountains still read this number. */
   public static double woods(int x, int z) {
      double r = Math.sqrt((double) x * x + (double) z * z);
      double w = 0.8 * Terrain.fbm(x / 330.0, z / 330.0, 95, 2) + 0.2 * Terrain.fbm(x / 70.0, z / 70.0, 93, 2) + 0.1;
      w += 0.3 * Terrain.smooth(770, 940, r);
      if (r < Region.RANGE_INNER + 80) {
         double wet = 1 - Terrain.smooth(10, 95, Terrain.shore(x, z));
         if (wet > 0) {
            w -= 0.6 * wet * Terrain.smooth(-0.35, 0.1, Terrain.noise(x / 210.0, z / 210.0, 96));
         }
      }
      for (int[] ring : Terrain.RINGS) {
         w -= 0.6 * (1 - Terrain.smooth(26, 64, Math.hypot(x - ring[0], z - ring[1]))); // the standing stones stand in the open
      }
      return w;
   }

   /** Above about 0.3 a wood stood on the castle's own meadow; the pictures read this number. */
   public static double castleWood(int x, int z) {
      return Terrain.noise(x / 52.0, z / 52.0, 430);
   }

   private static final int[] ROCK = {Mat.TUFF, Mat.COBBLED_DEEPSLATE, Mat.ANDESITE, Mat.ASH_CARPET};

   /** A spot out on the ash. */
   private record Spot(int x, int z, int h, double r) {
      /** A number from 0 to 1 that is this spot's own, different for each `n`. */
      double roll(int n) {
         return (Terrain.hash(this.x, this.z, 400 + n) & 0xFFFF) / 65536.0;
      }

      Trees.Shape of(Trees.Shape[] kind) {
         return kind[(this.h >>> 8) % kind.length];
      }
   }

   private interface Picker {
      /** The shape to stand at this spot, or null. */
      Trees.Shape pick(Spot spot);
   }

   static void place(Land.Ground ground, Land.Sink sink) {
      if (Math.hypot(ground.x0 + 8, ground.z0 + 8) < Region.RANGE_INNER + 160) {
         return;
      }
      scatter(ground, sink, 58, 26, 500, Flora::giant);
      scatter(ground, sink, 17, 18, 501, Flora::grown);
      scatter(ground, sink, 8, 9, 502, Flora::young);
      scatter(ground, sink, 5, 5, 503, Flora::small);
   }

   private static void scatter(Land.Ground ground, Land.Sink sink, int cell, int reach, int salt, Picker picker) {
      int x0 = ground.x0, z0 = ground.z0;
      for (int cx = Math.floorDiv(x0 - reach, cell); cx <= Math.floorDiv(x0 + 15 + reach, cell); cx++) {
         for (int cz = Math.floorDiv(z0 - reach, cell); cz <= Math.floorDiv(z0 + 15 + reach, cell); cz++) {
            int h = Terrain.hash(cx, cz, salt);
            int x = cx * cell + (h & 0xFF) % cell, z = cz * cell + (h >> 8 & 0xFF) % cell;
            double r = Math.sqrt((double) x * x + (double) z * z);
            if (r > Region.FOG_WALL - 10 || !Range.ash(x, z, r)) {
               continue;
            }
            Spot spot = new Spot(x, z, Terrain.hash(cx, cz, salt + 50), r);
            Trees.Shape shape = picker.pick(spot);
            if (shape == null || shape.reach > reach) {
               continue;
            }
            int clear = Math.min(6, 2 + shape.reach / 3);
            if (Camps.near(x, z, 9 + clear) || Terrain.trail(x, z) < 3 + clear) {
               continue;
            }
            set(ground, sink, shape, x, z, ground.at(x, z), spot.h >>> 4 & 3, (spot.h >>> 6 & 1) == 1);
         }
      }
   }

   /** Sets a shape down, turned and mirrored; only the blocks that fall in this chunk. */
   private static void set(Land.Ground ground, Land.Sink sink, Trees.Shape shape, int x, int z, int y0, int turns, boolean mirror) {
      for (int i = 0; i < shape.x.length; i++) {
         int dx = mirror ? -shape.x[i] : shape.x[i], dz = shape.z[i];
         for (int t = 0; t < turns; t++) {
            int old = dx;
            dx = -dz;
            dz = old;
         }
         int wx = x + dx, wz = z + dz;
         if (!ground.inChunk(wx, wz)) {
            continue;
         }
         int y = y0 + 1 + shape.y[i];
         if (shape.lies) {
            int local = ground.at(wx, wz);
            if (Math.abs(local - y0) > 2) {
               continue;
            }
            y = local + 1 + shape.y[i];
         }
         int mat = Mat.turn(shape.mat[i], turns, mirror), id = Mat.id(mat);
         mat = id == Mat.ROCK_A ? ROCK[0] : id == Mat.ROCK_B ? ROCK[1] : id == Mat.ROCK_C ? ROCK[2] : id == Mat.COVER ? ROCK[3] : mat;
         if (mat != Mat.AIR) {
            sink.add(wx, y, wz, mat);
         }
      }
   }

   /** How thick the dead trees stand: loose stands, thickest towards the range. */
   private static double stand(Spot s) {
      return Terrain.fbm(s.x / 140.0, s.z / 140.0, 412, 2) + 0.25 * (1 - Terrain.smooth(1500, 2600, s.r));
   }

   private static Trees.Shape giant(Spot s) {
      double u = s.roll(0);
      return u < 0.2 ? s.of(Trees.DEAD_BIG) : u < 0.32 ? s.of(Trees.OUTCROP) : null;
   }

   private static Trees.Shape grown(Spot s) {
      double u = s.roll(0), v = s.roll(1);
      return u < 0.1 + 0.35 * Terrain.clamp(stand(s)) ? (v < 0.75 ? s.of(Trees.DEAD) : s.of(Trees.DEAD_BROKEN)) : u > 0.95 ? s.of(Trees.BOULDER_BIG) : null;
   }

   private static Trees.Shape young(Spot s) {
      double u = s.roll(0), v = s.roll(1);
      return u < 0.03 + 0.14 * Terrain.clamp(stand(s)) ? (v < 0.5 ? s.of(Trees.DEAD_SMALL) : v < 0.75 ? s.of(Trees.DEAD_BROKEN) : s.of(Trees.LOG_DEAD)) : u > 0.975 ? s.of(Trees.BOULDER) : null;
   }

   private static Trees.Shape small(Spot s) {
      double u = s.roll(0);
      return u < 0.012 ? s.of(Trees.STUMP_DEAD) : u < 0.045 ? s.of(Trees.PEBBLE) : null;
   }
}
