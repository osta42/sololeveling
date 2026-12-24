package com.hollowcrown;

import static com.hollowcrown.Citadel.*;
import static com.hollowcrown.CastleMeadow.*;
import static com.hollowcrown.CitadelTowers.*;
import static com.hollowcrown.CitadelKeep.*;
import static com.hollowcrown.Chapel.*;
import static com.hollowcrown.CitadelWings.*;
import static com.hollowcrown.Courtyard.*;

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

/** The crag the Citadel stands on: its rock, ledges and ledge trees, the waterfall, the causeway, and the lawns and rim wall on top. */
final class Crag {
   static BlockState rock(int x, int y, int z) {
      double n = Terrain.noise(x / 6.0 + y / 9.0, z / 6.0 - y / 9.0, 411);
      return ROCK[Math.floorMod((int) Math.floor((n + 1) * 4) + (Palace.hash(x, y, z) & 1), ROCK.length)];
   }

   /** The causeway's deck above the meadow at a column, or -1 where there is none: level from the gate, then a long ramp down south. */
   static int deck(int x, int z) {
      if (Math.abs(x) > 5 || z < 125 || z > 214) {
         return -1;
      }
      return z <= 134 ? RISE : RISE - (z - 134) / 4;
   }

   /** How high the crag's rock stands above the meadow at a column outside its flat top: sheer faces broken by ledges, an outline that wanders. */
   static int cragTop(int x, int z, double t) {
      double n = Terrain.noise(x / 30.0, z / 30.0, 401), mid = Terrain.noise(x / 11.0, z / 11.0, 404), fine = Terrain.noise(x / 4.0, z / 4.0, 402);
      double raw = RISE - 7.0 * Math.max(0, t + 7 * n + 4 * mid - 1);
      double ledge = Math.floor(raw / 5.0) * 5.0;
      raw = ledge + Math.min(5.0, (raw - ledge) * 4.0) + 1.2 * fine;
      return (int) Math.round(Math.max(0, Math.min(RISE - 1, raw)));
   }

   static final BlockState TRUNK = Blocks.SPRUCE_LOG.defaultBlockState();
   static final BlockState NEEDLES = Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true);

   /** Dark spruces on the crag's ledges and round its foot. Writes this column's share of any tree near it; true if a trunk stands here. */
   static boolean tree(ChunkAccess chunk, int x, int z) {
      boolean trunk = false;
      for (int cx = Math.floorDiv(x - 2, 6); cx <= Math.floorDiv(x + 2, 6); cx++) {
         for (int cz = Math.floorDiv(z - 2, 6); cz <= Math.floorDiv(z + 2, 6); cz++) {
            int seed = Palace.hash(cx, 77, cz);
            int px = cx * 6 + 1 + seed % 4, pz = cz * 6 + 1 + (seed / 4) % 4;
            double tp = rim(px, pz);
            boolean foot = !(tp < 2 || tp > 24 + 10 * Terrain.noise(px / 40.0, pz / 40.0, 409) || (seed / 16) % 100 >= (tp < 12 ? 50 : 28))
                  && cragTop(px, pz, tp) >= 5; // owner 2026-12-22: "remove the trees at the base"; those on the crag's ledges stay
            // groves out on the meadow, thinning to single trees at their edges
            double wood = Terrain.noise(px / 52.0, pz / 52.0, 430);
            boolean grove = !CitadelFlora.ENABLED && !foot && tp > 30 && Math.hypot(px, pz) < 284 && wood > 0.3 && (seed / 16) % 100 < (wood > 0.48 ? 55 : 18) && !road(px, pz, 6) && stream(px, pz) > 5;
            if (!foot && !grove || Math.abs(px) <= 9 && pz > 100 || px > 86 && Math.abs(pz - 19) <= 12) {
               continue;
            }
            int ground = Palace.Y0 + (grove ? lift(px, pz) : cragTop(px, pz, tp)), tall = 6 + (seed / 1600) % 6, dx = Math.abs(x - px), dz = Math.abs(z - pz);
            if (dx == 0 && dz == 0) {
               for (int dy = 1; dy <= tall; dy++) {
                  set(chunk, x, ground + dy, z, TRUNK);
               }
               Marks.putInAir(chunk, x, ground + tall + 1, z, NEEDLES);
               Marks.putInAir(chunk, x, ground + tall + 2, z, NEEDLES);
               trunk = true;
               continue;
            }
            for (int dy = 3; dy <= tall; dy++) {
               int reach = dy == tall ? 1 : (tall - dy) % 2 == 1 ? 2 : 1;
               if (dx <= reach && dz <= reach && dx + dz <= reach + (reach == 2 ? 1 : 0)) {
                  Marks.putInAir(chunk, x, ground + dy, z, NEEDLES);
               }
            }
         }
      }
      return trunk;
   }

   static void outside(ChunkAccess chunk, int x, int z, double t) {
      int y0 = Palace.Y0;
      double fine = Terrain.noise(x / 4.0, z / 4.0, 402);
      int high = cragTop(x, z, t);
      // the waterfall on the east face and its pool
      boolean band = x > 90 && Math.abs(z - 19) <= 2, fall = false;
      if (band) {
         boolean lip = t <= 1;
         fall = !lip && t <= 3 && Math.abs(z - 19) <= 1;
         high = lip ? RISE - 1 : Math.abs(z - 19) <= 1 ? 0 : high;
         if (lip && Math.abs(z - 19) <= 1) {
            set(chunk, x, y0 + RISE, z, WATER);
         }
      }
      double pool = Math.hypot(x - 108, z - 19);
      for (int h = 1; h <= high; h++) {
         set(chunk, x, y0 + h, z, h == high && (fine > 0.25 || high < 4) ? (fine > 0.55 ? MOSS : GRASS) : rock(x, y0 + h, z));
      }
      if (fall) {
         for (int h = 1; h <= RISE; h++) {
            set(chunk, x, y0 + h, z, WATER);
         }
         return;
      } else if (pool <= 7.5 && high <= 2) {
         set(chunk, x, y0, z, pool > 6.2 ? ROCK[4] : WATER);
         set(chunk, x, y0 - 1, z, pool > 6.2 ? ROCK[0] : WATER);
         for (int h = 1; h <= high; h++) {
            set(chunk, x, y0 + h, z, AIR);
         }
         return;
      }
      int deck = deck(x, z);
      if (deck >= 0) {
         int a = Math.floorMod(z, 14), ax = Math.abs(x);
         int depth = a < 3 ? 99 : 2 + (a - 8) * (a - 8) / 5;
         for (int h = Math.max(1, Math.min(high + 1, deck - depth + 1)); h <= deck; h++) {
            set(chunk, x, y0 + h, z, h == deck ? (ax == 0 || ax == 4 ? TRIM : Palace.paving(x, z)) : stone(x, y0 + h, z, 0));
         }
         for (int h = deck + 1; h <= deck + 6; h++) {
            set(chunk, x, y0 + h, z, AIR);
         }
         if (ax == 5) {
            set(chunk, x, y0 + deck + 1, z, stone(x, y0 + deck + 1, z, 0.5));
            if (a == 1) {
               set(chunk, x, y0 + deck + 2, z, TRIM);
               set(chunk, x, y0 + deck + 3, z, LANTERN);
            }
         }
         return;
      }
      CastleMeadow.column(chunk, x, z, t, high);
   }

   /** The top of the crag where nothing stands: the courtyard, its cloister, paving and the low wall on the rim. */
   static void grounds(ChunkAccess chunk, int x, int z, double t) {
      int ax = Math.abs(x);
      if (t > -2.2 && !(ax <= 5 && z > 100) && !(x > 90 && Math.abs(z - 19) <= 2)) {
         // the rim wall
         set(chunk, x, F, z, stone(x, F, z, 0));
         set(chunk, x, F + 1, z, stone(x, F + 1, z, 0));
         set(chunk, x, F + 2, z, stone(x, F + 2, z, 0.6));
         if (Math.floorMod(x + z, 4) < 2) {
            set(chunk, x, F + 3, z, stone(x, F + 3, z, 1));
         }
         return;
      }
      if (x > 84 && Math.abs(z - 19) <= 1) {
         set(chunk, x, F, z, WATER);
         return;
      }
      boolean court = ax <= 27 && z >= 12 && z <= 97;
      if ((z == 125 || z == 126) && ax <= 5) {
         porch(chunk, x, z);
         return;
      }
      double ap = rho(x, z + 34);
      if (ap > 14 && ap <= 16.2 && z + 34 < 4 && hip(x, z + 34, ap) && blockAt(x, z) == null) {
         buttress(chunk, x, z, ap);
         return;
      }
      if (!court) {
         int[] face = face(x, z);
         if (face != null) {
            facade(chunk, x, z, face);
            return;
         }
         boolean path = ax <= 4 && z > 110 || Math.abs(t + 6) < 1.5;
         int pick = Palace.hash(x, 6, z) % 100;
         set(chunk, x, F, z, path ? Palace.paving(x, z) : pick < 15 ? MOSS : GRASS);
         if (!path && pick >= 70 && !built(x + 1, z) && !built(x - 1, z) && !built(x, z + 1) && !built(x, z - 1)) {
            set(chunk, x, F + 1, z, WILD[pick % 4]);
         }
         return;
      }
      Courtyard.column(chunk, x, z);
      CitadelWings.courtFace(chunk, x, z);
   }
}
