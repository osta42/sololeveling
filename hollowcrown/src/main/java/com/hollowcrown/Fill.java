package com.hollowcrown;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;

/** Writes the region's blocks into a chunk: rock, the ash and autumn ground, water, then the placeholders. */
public final class Fill {
   private static final BlockState BEDROCK = Blocks.BEDROCK.defaultBlockState(), DEEPSLATE = Blocks.DEEPSLATE.defaultBlockState();
   private static final BlockState STONE = Blocks.STONE.defaultBlockState(), TUFF = Blocks.TUFF.defaultBlockState();
   private static final BlockState ANDESITE = Blocks.ANDESITE.defaultBlockState(), GRAVEL = Blocks.GRAVEL.defaultBlockState();
   private static final BlockState COBBLE = Blocks.COBBLESTONE.defaultBlockState();
   private static final BlockState DIRT = Blocks.DIRT.defaultBlockState(), GRASS = Blocks.GRASS_BLOCK.defaultBlockState();
   private static final BlockState PODZOL = Blocks.PODZOL.defaultBlockState(), COARSE = Blocks.COARSE_DIRT.defaultBlockState();
   private static final BlockState SAND = Blocks.SAND.defaultBlockState(), CLAY = Blocks.CLAY.defaultBlockState();
   private static final BlockState ASH = Blocks.LIGHT_GRAY_CONCRETE_POWDER.defaultBlockState(), CINDER = Blocks.GRAY_CONCRETE_POWDER.defaultBlockState();
   private static final BlockState AIR = Blocks.AIR.defaultBlockState(), WATER = Blocks.WATER.defaultBlockState();

   /** Mountain rock starts where the land stands this far above the plain. */
   public static final double ROCK = 6;
   /** Inside this distance low ground is the valley's; outside it, the Greywaste's. */
   public static final int VALLEY_GROUND = 1150;
   /** Beyond the fog wall the ash thins out over this many blocks. */
   public static final int EDGE_FADE = 70;

   private Fill() {
   }

   /** A chunk wholly inside the fog wall: nothing of the seed's terrain is made, every block is ours. */
   public static void inside(ChunkAccess chunk) {
      int minY = chunk.getMinBuildHeight(), maxY = chunk.getMaxBuildHeight() - 1;
      int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
      LevelChunkSection[] sections = chunk.getSections();
      // the ground of this chunk and one block round it, so each column knows how steep it stands
      int[] ground = new int[18 * 18];
      for (int i = 0; i < 18; i++) {
         for (int j = 0; j < 18; j++) {
            ground[i * 18 + j] = Terrain.height(x0 + i - 1, z0 + j - 1);
         }
      }
      for (int lx = 0; lx < 16; lx++) {
         for (int lz = 0; lz < 16; lz++) {
            int x = x0 + lx, z = z0 + lz;
            int at = (lx + 1) * 18 + lz + 1;
            int top = Math.min(ground[at], maxY);
            int drop = Math.max(Math.max(ground[at] - ground[at - 18], ground[at] - ground[at + 18]), Math.max(ground[at] - ground[at - 1], ground[at] - ground[at + 1]));
            int rise = Math.max(Math.max(ground[at - 18], ground[at + 18]), Math.max(ground[at - 1], ground[at + 1])) - ground[at];
            long d2 = (long) x * x + (long) z * z;
            boolean rock = Terrain.mountain(x, z) > ROCK;
            boolean valley = d2 < (long) VALLEY_GROUND * VALLEY_GROUND;
            boolean roofed = d2 < (long) Region.RANGE_INNER * Region.RANGE_INNER;
            int water = valley ? Terrain.water(x, z) : Terrain.NO_WATER;
            int strata = rock ? (int) Math.round(7 * Terrain.noise(x / 46.0, z / 46.0, 81)) : 0;
            for (int y = minY; y <= top; y++) {
               BlockState state;
               int depth = top - y;
               if (y == minY || roofed && y == Terrain.CAVERN_ROOF_Y) {
                  state = BEDROCK;
               } else if (rock) {
                  state = depth == 0 && drop <= 1 && rise <= 2 ? ledge(x, z, rise) : rock(x, y, z, strata);
               } else if (depth >= 4) {
                  state = y < 0 ? DEEPSLATE : STONE;
               } else if (water != Terrain.NO_WATER) {
                  state = bed(x, z, depth);
               } else if (valley) {
                  state = depth == 0 ? turf(x, z) : DIRT;
               } else {
                  state = depth == 0 ? ash(x, z) : TUFF;
               }
               sections[(y - minY) >> 4].setBlockState(lx, y & 15, lz, state, false);
            }
            for (int y = top + 1; y <= water; y++) {
               sections[(y - minY) >> 4].setBlockState(lx, y & 15, lz, WATER, false);
            }
         }
      }
      Flora.place(chunk);
      Marks.place(chunk);
      Heightmap.primeHeightmaps(chunk, EnumSet.of(Heightmap.Types.OCEAN_FLOOR_WG, Heightmap.Types.WORLD_SURFACE_WG));
   }

   /** Bare mountain rock, in bands that tilt and wander so cliffs show layers, with seams and weathered patches. */
   private static BlockState rock(int x, int y, int z, int strata) {
      if (y < 0) {
         return DEEPSLATE;
      }
      int band = Math.floorMod(y + strata, 29);
      if (band < 3) {
         return ANDESITE;
      }
      if (band == 14 || band == 15) {
         return TUFF;
      }
      double weathered = Terrain.noise(x / 13.0, z / 13.0 + y / 9.0, 87);
      return weathered > 0.55 ? COBBLE : weathered < -0.62 ? ANDESITE : STONE;
   }

   /** Level places on the rock catch scree: loose gravel under a cliff, broken stone on open ledges. */
   private static BlockState ledge(int x, int z, int rise) {
      double n = Terrain.noise(x / 6.0, z / 6.0, 88);
      if (rise >= 2) {
         return n > -0.2 ? GRAVEL : COBBLE;
      }
      return n > 0.45 ? GRAVEL : n < -0.45 ? COBBLE : n > 0.1 ? TUFF : STONE;
   }

   /** The valley's golden turf (the colour comes from the biome), broken by leaf litter and bare earth. */
   private static BlockState turf(int x, int z) {
      double n = Terrain.fbm(x / 11.0, z / 11.0, 82, 2);
      return n > 0.42 ? PODZOL : n < -0.5 ? COARSE : GRASS;
   }

   /** The Greywaste's ash: pale drifts, darker cinders, gravel and bare tuff showing through. */
   private static BlockState ash(int x, int z) {
      double n = Terrain.fbm(x / 17.0, z / 17.0, 83, 2);
      return n > 0.4 ? GRAVEL : n > 0.27 ? CINDER : n < -0.42 ? TUFF : ASH;
   }

   private static BlockState bed(int x, int z, int depth) {
      double n = Terrain.noise(x / 9.0, z / 9.0, 84);
      return depth > 1 ? CLAY : n > 0.3 ? SAND : n < -0.45 ? CLAY : GRAVEL;
   }

   /**
    * Chunks that straddle the fog wall get the seed's surface (grass, sand, snow) from the game after `blend`.
    * This lays our ash over it inside the wall, thinning out over EDGE_FADE blocks beyond, so the Greywaste
    * does not end in chunk-shaped steps.
    */
   public static void ashEdge(ChunkAccess chunk) {
      int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      for (int lx = 0; lx < 16; lx++) {
         for (int lz = 0; lz < 16; lz++) {
            int x = x0 + lx, z = z0 + lz;
            double r = Math.sqrt((double) x * x + (double) z * z);
            double keep = 1 - Terrain.smooth(Region.FOG_WALL - 6, Region.FOG_WALL + EDGE_FADE, r + 14 * Terrain.noise(x / 31.0, z / 31.0, 85));
            if (keep <= 0 || keep < 1 && (Terrain.noise(x / 2.3, z / 2.3, 86) + 1) / 2 > keep) {
               continue;
            }
            int top = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, lx, lz);
            if (top <= chunk.getMinBuildHeight() || !chunk.getBlockState(pos.set(x, top + 1, z)).getFluidState().isEmpty()) {
               continue; // under the seed's water
            }
            chunk.setBlockState(pos.set(x, top, z), ash(x, z), false);
            for (int y = top - 1; y >= top - 3; y--) {
               chunk.setBlockState(pos.set(x, y, z), TUFF, false);
            }
         }
      }
   }

   /**
    * A chunk on the fog wall or just outside it: the seed's terrain, already made, is bent towards ours. At the
    * fog wall the ground is ours; BLEND blocks further out it is the seed's. Seas are lifted to land on the way in.
    */
   public static void blend(ChunkAccess chunk) {
      int minY = chunk.getMinBuildHeight();
      int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      for (int lx = 0; lx < 16; lx++) {
         for (int lz = 0; lz < 16; lz++) {
            int x = x0 + lx, z = z0 + lz;
            double r = Math.sqrt((double) x * x + (double) z * z);
            double t = 1 - Terrain.smooth(Region.FOG_WALL, Region.FOG_WALL + Region.BLEND, r);
            if (t <= 0) {
               continue;
            }
            int seed = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, lx, lz);
            int ours = Terrain.height(x, z);
            int top = (int) Math.round(seed + (ours - seed) * t);
            for (int y = seed + 1; y <= top; y++) {
               chunk.setBlockState(pos.set(x, y, z), STONE, false);
            }
            int clearTo = Math.max(seed, chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, lx, lz));
            for (int y = Math.max(top + 1, minY + 1); y <= clearTo; y++) {
               // above the new ground: the seed's rock and overhangs go; its sea stays, and fills what was dug below it
               BlockState old = chunk.getBlockState(pos.set(x, y, z));
               if (!old.isAir() && old.getFluidState().isEmpty()) {
                  chunk.setBlockState(pos, y <= Terrain.SEA - 1 ? WATER : AIR, false);
               }
            }
         }
      }
   }
}
