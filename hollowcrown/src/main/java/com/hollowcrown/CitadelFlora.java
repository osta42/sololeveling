package com.hollowcrown;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;

/**
 * What grows on the castle's own meadow, between the crag's foot and the old palace ring (foliage pass, owner
 * 2026-12-23: "increase the foliage variety and density of the meadow and then have it line the path that leads up
 * to the castle bridge with tall custom trees in and about the forests that are around the tower").
 *
 * The turf carries the valley meadow's own planting (Land.meadowPlant), so the two are one meadow; the roads have
 * flower borders, the richest along the road from the south and beside the causeway; the groves are woods of the
 * tree library's shapes (Trees), with sentinel pines standing over them; an avenue of cypresses lines the way up to
 * the bridge. Every plant is decided by its own position: the same in every world.
 */
final class CitadelFlora {
   /** False brings back the first pass: thin grass, and small plain spruces in the groves. */
   static final boolean ENABLED = true;

   private static final BlockState AIR = Blocks.AIR.defaultBlockState();
   private static final BlockState PODZOL = Blocks.PODZOL.defaultBlockState(), COARSE = Blocks.COARSE_DIRT.defaultBlockState();
   private static final BlockState ROOTED = Blocks.ROOTED_DIRT.defaultBlockState(), MOSS = Blocks.MOSS_BLOCK.defaultBlockState();

   private CitadelFlora() {
   }

   // ---- the turf ----

   /** How much of a flower border a column is, 0 to 1: full beside the road from the south and the causeway, lighter on the other roads. */
   static double verge(int x, int z) {
      double ragged = 1.5 * Terrain.noise(x / 9.0, z / 9.0, 188);
      int ax = Math.abs(x);
      if (z >= 150 && ax < 16) {
         // the way up to the bridge: the south road, and the foot of the causeway's piers
         double d = z < 214 ? ax - 5 : ax;
         return d < 3.4 ? 0 : 1 - Terrain.smooth(6, 10.5, d + ragged);
      }
      return CastleMeadow.road(x, z, 4.2) || !CastleMeadow.road(x, z, 8) ? 0 : 0.45 * (CastleMeadow.road(x, z, 6.4 - ragged) ? 1 : 0.5);
   }

   /** One column of the meadow: `turf` is the y of its top block. Called where nothing else stands. */
   static void ground(ChunkAccess chunk, int x, int turf, int z, double t) {
      double wood = Flora.castleWood(x, z);
      if (wood > 0.36 && t > 30) {
         // under the trees: needles, bare earth and moss in patches, fern over all of it
         double n = Terrain.noise(x / 9.0, z / 9.0, 440);
         BlockState floor = n > 0.25 ? PODZOL : n < -0.5 ? COARSE : n > 0.02 && n < 0.09 ? ROOTED : n < -0.28 ? MOSS : null;
         if (floor != null) {
            Marks.put(chunk, x, turf, z, floor);
         }
         int pick = Palace.hash(x, 5, z) % 100;
         int plant = floor == COARSE ? 0 : pick < 30 ? Mat.FERN : pick < 42 ? -Mat.LARGE_FERN : pick < 58 ? Mat.SHORT_GRASS : pick < 62 && floor == PODZOL ? Mat.BROWN_MUSHROOM
               : pick < 64 && floor == PODZOL ? Mat.RED_MUSHROOM : pick < 74 && floor == MOSS ? Mat.MOSS_CARPET : pick < 66 ? -Mat.TALL_GRASS : 0;
         plant(chunk, x, turf + 1, z, plant);
         return;
      }
      plant(chunk, x, turf + 1, z, Land.meadowPlant(x, z, wood > 0.2 ? -0.05 : -0.2, verge(x, z)));
   }

   private static void plant(ChunkAccess chunk, int x, int y, int z, int plant) {
      if (plant < 0) {
         Marks.putInAir(chunk, x, y, z, Fill.state(-plant));
         Marks.putInAir(chunk, x, y + 1, z, Fill.state(-plant + 1)); // the tall plants' top halves are the next material along
      } else if (plant > 0) {
         Marks.putInAir(chunk, x, y, z, Fill.state(plant));
      }
   }

   // ---- the trees ----

   private interface Picker {
      /** The shape for a spot: `wood` is Flora.castleWood there, `u` and `v` the spot's own numbers from 0 to 1. */
      Trees.Shape pick(int x, int z, double wood, double u, double v, int h);
   }

   /** Writes this chunk's share of every tree, bush, log and stone on the castle's meadow. After the columns. */
   static void trees(ChunkAccess chunk) {
      scatter(chunk, 30, 14, 610, CitadelFlora::giant);
      scatter(chunk, 13, 17, 611, CitadelFlora::grown);
      scatter(chunk, 7, 8, 612, CitadelFlora::young);
      scatter(chunk, 5, 5, 613, CitadelFlora::small);
      avenue(chunk);
   }

   private static Trees.Shape of(Trees.Shape[] kind, int h) {
      return kind[(h >>> 8) % kind.length];
   }

   /** True inside a thicket out on the open meadow (the valley's meadows have the same ones: Flora). */
   private static boolean thicket(int x, int z) {
      return Flora.thicket(x, z);
   }

   /** The sentinel pines and elder oaks: in the woods, and singly round their edges. */
   private static Trees.Shape giant(int x, int z, double wood, double u, double v, int h) {
      if (wood > 0.24) {
         return u < 0.72 ? (v < 0.78 ? of(Trees.SENTINEL, h) : of(Trees.ELDER, h)) : null;
      }
      return wood > 0.04 && u < 0.16 ? (v < 0.7 ? of(Trees.SENTINEL, h) : of(Trees.ELDER, h)) : null;
   }

   /** The body of the woods: dark spruces and firs with old oaks among them, white aspens at the edge. */
   private static Trees.Shape grown(int x, int z, double wood, double u, double v, int h) {
      if (wood > 0.3) {
         if (u > (wood > 0.46 ? 0.85 : 0.5)) {
            return null;
         }
         return v < 0.4 ? of(Trees.DARK_SPRUCE, h) : v < 0.58 ? of(Trees.AUTUMN_OAK_OLD, h) : v < 0.74 ? of(Trees.AUTUMN_OAK, h) : v < 0.9 ? of(Trees.DARK_FIR, h) : of(Trees.ASPEN, h);
      }
      return wood > 0.18 && u < 0.2 ? (v < 0.45 ? of(Trees.DARK_FIR, h) : v < 0.8 ? of(Trees.ASPEN, h) : of(Trees.AUTUMN_OAK, h)) : null;
   }

   private static Trees.Shape young(int x, int z, double wood, double u, double v, int h) {
      if (wood > 0.26) {
         return u > 0.5 ? null : v < 0.38 ? of(Trees.DARK_FIR, h) : v < 0.58 ? of(Trees.AUTUMN_OAK_YOUNG, h) : v < 0.74 ? of(Trees.HAWTHORN, h) : v < 0.87 ? of(Trees.LOG_SPRUCE, h) : of(Trees.LOG_OAK, h);
      }
      return wood < 0.2 && thicket(x, z) && u < 0.45 ? (v < 0.45 ? of(Trees.HAWTHORN, h) : of(Trees.MEADOW_BUSH, h)) : null;
   }

   private static Trees.Shape small(int x, int z, double wood, double u, double v, int h) {
      if (wood > 0.2) {
         return u > 0.3 ? null : v < 0.62 ? of(Trees.MEADOW_BUSH, h) : v < 0.82 ? of(Trees.STUMP_OAK, h) : of(Trees.PEBBLE, h);
      }
      return thicket(x, z) && u < 0.3 ? of(Trees.MEADOW_BUSH, h) : null;
   }

   private static void scatter(ChunkAccess chunk, int cell, int reach, int salt, Picker picker) {
      int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
      for (int cx = Math.floorDiv(x0 - reach, cell); cx <= Math.floorDiv(x0 + 15 + reach, cell); cx++) {
         for (int cz = Math.floorDiv(z0 - reach, cell); cz <= Math.floorDiv(z0 + 15 + reach, cell); cz++) {
            int h = Terrain.hash(cx, cz, salt), h2 = Terrain.hash(cx, cz, salt + 50);
            int x = cx * cell + (h & 0xFF) % cell, z = cz * cell + (h >> 8 & 0xFF) % cell;
            double t = Citadel.rim(x, z), r = Math.hypot(x, z);
            if (t < 34 || r > 296) {
               continue; // owner 2026-12-22: no trees at the crag's base
            }
            double u = (Terrain.hash(x, z, 400) & 0xFFFF) / 65536.0, v = (Terrain.hash(x, z, 401) & 0xFFFF) / 65536.0;
            Trees.Shape shape = picker.pick(x, z, Flora.castleWood(x, z), u, v, h2);
            if (shape == null || shape.reach > reach || r + shape.reach > 298) {
               continue;
            }
            // nothing on the roads, the brook, its pool and pond, a boulder, or over the way up to the bridge
            int clear = Math.min(6, 2 + shape.reach / 3);
            if (CastleMeadow.road(x, z, 4.4 + clear) || CastleMeadow.stream(x, z) < 4 + clear || Math.hypot(x - 108, z - 19) < 10 + clear || CastleMeadow.boulder(x, z) > 0
                  || z > 100 && Math.abs(x) < 9 + shape.reach || z > 140 && Math.abs(x) < 24 + shape.reach / 2) {
               continue;
            }
            set(chunk, shape, x, z, h2 >>> 4 & 3, (h2 >>> 6 & 1) == 1);
         }
      }
   }

   /**
    * The avenue: a cypress either side of the way up to the bridge every thirteen blocks, the pair of one height,
    * from the palace ring past the ring road and along the causeway to where the crag's rock begins.
    */
   private static void avenue(ChunkAccess chunk) {
      int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
      if (x0 > 24 || x0 + 15 < -24 || z0 > 300 || z0 + 15 < 140) {
         return;
      }
      for (int z = 159; z <= 290; z += 13) {
         int off = z < 216 ? 13 : 10;
         if (Math.abs(Math.hypot(off, z) - 232) < 7) {
            continue; // the ring road crosses here
         }
         int h = Palace.hash(z, 90, 0);
         for (int side = -1; side <= 1; side += 2) {
            set(chunk, Trees.CYPRESS[h % Trees.CYPRESS.length], side * off, z, h / 7 + side & 3, false);
         }
      }
   }

   /** Sets a shape down on the meadow, turned and mirrored; only the blocks that fall in this chunk. */
   private static void set(ChunkAccess chunk, Trees.Shape shape, int x, int z, int turns, boolean mirror) {
      int foot = Palace.Y0 + CastleMeadow.lift(x, z);
      for (int i = 0; i < shape.x.length; i++) {
         int dx = mirror ? -shape.x[i] : shape.x[i], dz = shape.z[i];
         for (int t = 0; t < turns; t++) {
            int old = dx;
            dx = -dz;
            dz = old;
         }
         int wx = x + dx, wz = z + dz;
         if (wx >> 4 != chunk.getPos().x || wz >> 4 != chunk.getPos().z) {
            continue;
         }
         int y = foot + 1 + shape.y[i];
         if (shape.lies) {
            int local = Palace.Y0 + CastleMeadow.lift(wx, wz);
            if (Math.abs(local - foot) > 2) {
               continue;
            }
            y = local + 1 + shape.y[i];
         }
         int mat = Mat.turn(shape.mat[i], turns, mirror), id = Mat.id(mat);
         // the crag's own dark rock for the stones
         mat = id == Mat.ROCK_A ? Mat.TUFF : id == Mat.ROCK_B ? Mat.COBBLED_DEEPSLATE : id == Mat.ROCK_C ? Mat.STONE : id == Mat.COVER ? Mat.MOSS_CARPET : mat;
         add(chunk, wx, y, wz, mat);
      }
   }

   /** Wood and stone push plants aside, leaves and plants only fill air (as Fill does it for the valley's trees). */
   private static void add(ChunkAccess chunk, int x, int y, int z, int mat) {
      int min = chunk.getMinBuildHeight();
      if (mat == Mat.AIR || y <= min || y >= chunk.getMaxBuildHeight() - 1) {
         return;
      }
      LevelChunkSection section = chunk.getSections()[(y - min) >> 4];
      BlockState old = section.getBlockState(x & 15, y & 15, z & 15);
      if (old.isAir()) {
         section.setBlockState(x & 15, y & 15, z & 15, Fill.state(mat), false);
      } else if (!Mat.soft(mat) && (old.canBeReplaced() || old.getBlock() instanceof LeavesBlock)) {
         section.setBlockState(x & 15, y & 15, z & 15, Fill.state(mat), false);
         // a tall plant loses both halves
         if (old.getBlock() instanceof DoublePlantBlock) {
            for (int dy = -1; dy <= 1; dy += 2) {
               LevelChunkSection other = chunk.getSections()[(y + dy - min) >> 4];
               if (other.getBlockState(x & 15, y + dy & 15, z & 15).is(old.getBlock())) {
                  other.setBlockState(x & 15, y + dy & 15, z & 15, AIR, false);
               }
            }
         }
      }
   }
}
