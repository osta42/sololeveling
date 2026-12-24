package com.hollowcrown;

import static com.hollowcrown.Citadel.*;
import static com.hollowcrown.Crag.*;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * Where the meadow meets the foot of the crag: scree and boulders thinning out into the grass. The meadow itself is
 * the valley's (ValleyPlants, ValleyFlora): one land from here to the mountains. The circular road, the four straight
 * roads, the brook and its pond are gone (owner, 2026-12-23).
 */
final class CastleMeadow {
   /** One column outside the crag; `high` is how far the crag's foot still stands above the meadow here. */
   static void column(ChunkAccess chunk, int x, int z, double t, int high) {
      if (t >= ValleyPlants.CRAG_FOOT || high > 0 || t < 6) {
         return;
      }
      int y0 = Palace.Y0 + lift(x, z);
      double r = Math.sqrt((double) x * x + (double) z * z), way = ValleyPaths.way(x, z);
      boolean clear = way < 4.5 || z > 140 && Math.abs(x) < 16; // the path, and the avenue beside the causeway
      int stone = clear ? 0 : boulder(x, z);
      if (stone > 0) {
         for (int h = 0; h <= stone; h++) {
            set(chunk, x, y0 + h, z, h == stone && Palace.hash(x, 9, z) % 3 == 0 ? MOSS : fallen(x, y0 + h, z));
         }
         return;
      }
      double away = clear ? 99 : foot(x, z, t) + 3 * Terrain.noise(x / 11.0, z / 11.0, 404);
      if (!clear && away < 18) {
         double p = (18 - Math.max(0, away)) / 18, v = 0.5 + 0.5 * Terrain.noise(x / 5.0, z / 5.0, 433);
         if (v < p * 0.7) {
            set(chunk, x, y0, z, v < p * 0.2 ? Blocks.GRAVEL.defaultBlockState() : v < p * 0.4 ? MOSS : fallen(x, y0, z));
            if (v < p * 0.3 && Palace.hash(x, 10, z) % 3 > 0) {
               set(chunk, x, y0 + 1, z, fallen(x, y0 + 1, z));
            }
            return;
         }
      }
      double u = Land.unit(x, z, 151);
      int path = way < 4 ? ValleyPaths.surface(x, z, r, way, u) : 0;
      if (path != 0) {
         set(chunk, x, y0, z, Fill.state(path));
         return;
      }
      CitadelFlora.ground(chunk, x, y0, z, r, way);
   }

   /** Loose rock comes from the crag's paler upper beds, so it is not black on the grass. */
   private static net.minecraft.world.level.block.state.BlockState fallen(int x, int y, int z) {
      return rock(x, y + 13, z);
   }

   /** Blocks from a free column in to the real foot of the rock, to within 2; 20 or more where it is further. */
   private static double foot(int x, int z, double t) {
      double nx = Math.pow(x / 96.0, 3) / 96, nz = Math.pow((z - 31) / 100.0, 3) / 100, n = Math.hypot(nx, nz);
      for (double d = Math.max(1, t - 13); d < Math.min(20, t); d += 2) {
         int px = (int) Math.round(x - d * nx / n), pz = (int) Math.round(z - d * nz / n);
         double tp = rim(px, pz);
         if (tp <= 0 || cragTop(px, pz, tp) > 0) {
            return d;
         }
      }
      return Math.min(20, t);
   }

   static double clamp(double v) {
      return Math.max(0, Math.min(1, v));
   }

   /** True on a path across the meadow, `w` blocks or less from its middle. */
   static boolean road(int x, int z, double w) {
      return ValleyPaths.way(x, z) <= w;
   }

   /** Blocks to the brook: there is none any more. */
   static double stream(int x, int z) {
      return 99;
   }

   /** How many blocks the meadow stands above its level at a column. */
   static int lift(int x, int z) {
      return Terrain.height(x, z) - Palace.Y0;
   }

   /** How high a boulder stands at a column (0: none). They lie in loose groups under the crag. */
   static int boulder(int x, int z) {
      int best = 0;
      for (int cx = Math.floorDiv(x - 4, 22); cx <= Math.floorDiv(x + 4, 22); cx++) {
         for (int cz = Math.floorDiv(z - 4, 22); cz <= Math.floorDiv(z + 4, 22); cz++) {
            int seed = Palace.hash(cx, 78, cz);
            int px = cx * 22 + 4 + seed % 14, pz = cz * 22 + 4 + (seed / 14) % 14;
            double tp = rim(px, pz);
            if (tp < 14 || tp > ValleyPlants.CRAG_FOOT - 5 || (seed / 196) % 100 >= 46 || road(px, pz, 7) || Math.hypot(px - 108, pz - 19) < 20 || Math.abs(px) < 20 && pz > 100) {
               continue;
            }
            double size = 1.6 + (seed / 19600) % 20 / 10.0, d = Math.hypot(x - px, (z - pz) * 1.25);
            if (d < size) {
               best = Math.max(best, 1 + (int) Math.floor((size - d) * 0.9));
            }
         }
      }
      return best;
   }
}
