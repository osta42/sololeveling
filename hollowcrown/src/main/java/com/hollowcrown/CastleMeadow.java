package com.hollowcrown;

import static com.hollowcrown.Citadel.*;
import static com.hollowcrown.Crag.*;
import static com.hollowcrown.CitadelTowers.*;
import static com.hollowcrown.CitadelKeep.*;
import static com.hollowcrown.Chapel.*;
import static com.hollowcrown.CitadelWings.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkAccess;

/** The meadow round the crag, out to the old palace ring: roads, swells, boulders, brook. */
final class CastleMeadow {
   /** One column of the meadow; `high` is how far the crag's foot still stands above it here. */
   static void column(ChunkAccess chunk, int x, int z, double t, int high) {
      int y0 = Palace.Y0, deck = -1;
      double pool = Math.hypot(x - 108, z - 19);
      double brook = stream(x, z);
      if (deck < 0 && brook < 3 && high <= 1 && pool > 6.2) {
         // the brook from the waterfall's pool, cut one block into the meadow; the ring road crosses it on a stone bridge
         boolean wet = brook < 1.7, bridge = road(x, z, 2.2);
         for (int h = 1; h <= high; h++) {
            set(chunk, x, y0 + h, z, AIR);
         }
         if (wet) {
            set(chunk, x, y0, z, bridge ? Palace.paving(x, z) : AIR);
            set(chunk, x, y0 - 1, z, WATER);
            set(chunk, x, y0 - 2, z, Blocks.GRAVEL.defaultBlockState());
         } else {
            int pick = Palace.hash(x, 8, z) % 10;
            set(chunk, x, y0, z, bridge ? Palace.paving(x, z) : pick < 3 ? Blocks.GRAVEL.defaultBlockState() : pick < 5 ? MOSS : pick < 6 ? ROCK[4] : GRASS);
            if (!bridge && pick >= 6 && pick < 9) {
               set(chunk, x, y0 + 1, z, Blocks.FERN.defaultBlockState());
            }
         }
         return;
      }
      // the meadow rolls in low swells; it lies flat at the crag's foot, the causeway, the brook and its outer edge
      int lift = high > 0 ? 0 : lift(x, z);
      for (int h = 1; h <= lift; h++) {
         set(chunk, x, y0 + h, z, h == lift ? GRASS : Blocks.DIRT.defaultBlockState());
      }
      if (tree(chunk, x, z) || high > 0 || t < 6) {
         return;
      }
      y0 += lift;
      boolean way = road(x, z, 2.2);
      // boulders lie about the meadow, and scree at the crag's foot thins away from it
      int stone = way ? 0 : boulder(x, z);
      if (stone > 0) {
         for (int h = 0; h <= stone; h++) {
            set(chunk, x, y0 + h, z, h == stone && Palace.hash(x, 9, z) % 3 == 0 ? MOSS : rock(x, y0 + h, z));
         }
         return;
      }
      double away = t + 7 * Terrain.noise(x / 30.0, z / 30.0, 401) + 4 * Terrain.noise(x / 11.0, z / 11.0, 404) - 3.9;
      if (!way && away < 18) {
         double p = (18 - Math.max(0, away)) / 18, v = 0.5 + 0.5 * Terrain.noise(x / 5.0, z / 5.0, 433);
         if (v < p * 0.7) {
            set(chunk, x, y0, z, v < p * 0.2 ? Blocks.GRAVEL.defaultBlockState() : rock(x, y0, z));
            if (v < p * 0.3 && Palace.hash(x, 10, z) % 3 > 0) {
               set(chunk, x, y0 + 1, z, rock(x, y0 + 1, z));
            }
            return;
         }
      }
      // the roads are abandoned: lantern posts still stand along them, and stretches of a low broken wall
      if (!way && road(x, z, 4.2) && !road(x, z, 3.2) && brook > 4) {
         double r4 = Math.hypot(x, z);
         long step = r4 < 240 ? Math.round(Math.atan2(z, x) * 232) : Math.abs(x) > Math.abs(z) ? x : z;
         boolean outer = r4 > 233 || Math.abs(r4 - 232) > 3;
         if (outer && Math.floorMod(step, 22) == 0) {
            set(chunk, x, y0 + 1, z, stone(x, y0 + 1, z, 0));
            set(chunk, x, y0 + 2, z, stone(x, y0 + 2, z, 0.5));
            set(chunk, x, y0 + 3, z, TRIM);
            set(chunk, x, y0 + 4, z, LANTERN);
            return;
         }
         double wall = Terrain.noise(x / 13.0, z / 13.0, 434);
         if (outer && wall > 0.5 && Palace.hash(x, 11, z) % 5 > 0) {
            set(chunk, x, y0 + 1, z, stone(x, y0 + 1, z, 0.8));
            if (wall > 0.65 && Palace.hash(x, 12, z) % 3 == 0) {
               set(chunk, x, y0 + 2, z, stone(x, y0 + 2, z, 1));
            }
            return;
         }
      }
      // the meadow: a road from each route to a ring road, the ring road to the causeway's foot, wild grass and flowers between
      double r = Math.sqrt((double) x * x + (double) z * z);
      if (way) {
         int pick = Palace.hash(x, 3, z) % 10;
         set(chunk, x, y0, z, pick < 5 ? Blocks.GRAVEL.defaultBlockState() : pick < 8 ? Blocks.COARSE_DIRT.defaultBlockState() : ROCK[4]);
         return;
      }
      if (CitadelFlora.ENABLED) {
         CitadelFlora.ground(chunk, x, y0, z, t); // the foliage pass (2026-12-23): the valley meadow's planting, flower borders, a wood's floor
         return;
      }
      int pick = Palace.hash(x, 5, z) % 100;
      double patch = Terrain.noise(x / 19.0, z / 19.0, 403);
      // under the groves the ground is needles and fern, not flowers
      double wood = Terrain.noise(x / 52.0, z / 52.0, 430);
      if (wood > 0.4 && t > 30) {
         if (pick < 30) {
            set(chunk, x, y0, z, pick < 18 ? Blocks.PODZOL.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState());
         } else if (pick < 55) {
            set(chunk, x, y0 + 1, z, Blocks.FERN.defaultBlockState());
         }
         return;
      }
      if (pick < 34 + (int) (patch * 22)) {
         set(chunk, x, y0 + 1, z, WILD[pick % (patch > 0.2 ? WILD.length : 4)]);
      }
   }

   static double clamp(double v) {
      return Math.max(0, Math.min(1, v));
   }

   /** True on a meadow road, with half its width: the ring road, the road from each route, the stub to the causeway's foot. */
   static boolean road(int x, int z, double w) {
      double r = Math.sqrt((double) x * x + (double) z * z);
      return Math.abs(r - 232) <= w && !(z > 0 && Math.abs(x) < 3) || r > 232 && (Math.abs(x) <= w || Math.abs(z) <= w) || z >= 214 && z < 234 && Math.abs(x) <= w + 1;
   }

   static double brookZ(int x) {
      return 19 + 20 * Terrain.noise(x / 45.0, 3.3, 421) * clamp((x - 112) / 40.0);
   }

   /** Blocks from the middle of the brook that runs east from the waterfall's pool to a pond, or from the pond's shore (below 0 inside it). */
   static double stream(int x, int z) {
      if (x < 108) {
         return 99;
      }
      double line = x <= 272 ? Math.abs(z - brookZ(x)) : 99;
      return Math.min(line, Math.hypot(x - 272, z - brookZ(272)) - 5.5);
   }

   /** How many blocks the meadow swells above its level at a column. */
   static int lift(int x, int z) {
      double t = rim(x, z), r = Math.sqrt((double) x * x + (double) z * z);
      double f = clamp((t - 40) / 25) * clamp((288 - r) / 30) * clamp((stream(x, z) - 4) / 10);
      if (z > 100) {
         f *= clamp((Math.abs(x) - 7) / 12.0);
      }
      if (f <= 0) {
         return 0;
      }
      double n = 0.5 + 0.5 * Terrain.noise(x / 48.0, z / 48.0, 431);
      return (int) Math.max(0, Math.round((4.6 * n * n + 0.8 * Terrain.noise(x / 15.0, z / 15.0, 432)) * f));
   }

   /** How high a boulder stands at a column (0: none). They lie in loose groups, more of them toward the crag. */
   static int boulder(int x, int z) {
      int best = 0;
      for (int cx = Math.floorDiv(x - 4, 22); cx <= Math.floorDiv(x + 4, 22); cx++) {
         for (int cz = Math.floorDiv(z - 4, 22); cz <= Math.floorDiv(z + 4, 22); cz++) {
            int seed = Palace.hash(cx, 78, cz);
            int px = cx * 22 + 4 + seed % 14, pz = cz * 22 + 4 + (seed / 14) % 14;
            double tp = rim(px, pz), pr = Math.hypot(px, pz);
            if (tp < 14 || pr > 286 || (seed / 196) % 100 >= (tp < 70 ? 46 : 20) || road(px, pz, 7) || stream(px, pz) < 6 || Math.abs(px) < 14 && pz > 100) {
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
