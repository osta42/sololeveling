package com.hollowcrown;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;

/** Writes the region's blocks into a chunk. Placeholder blocks for the rough skeleton; real surfaces come later. */
public final class Fill {
   private static final BlockState BEDROCK = Blocks.BEDROCK.defaultBlockState(), DEEPSLATE = Blocks.DEEPSLATE.defaultBlockState();
   private static final BlockState STONE = Blocks.STONE.defaultBlockState(), TUFF = Blocks.TUFF.defaultBlockState();
   private static final BlockState DIRT = Blocks.DIRT.defaultBlockState(), GRASS = Blocks.GRASS_BLOCK.defaultBlockState();
   private static final BlockState AIR = Blocks.AIR.defaultBlockState(), WATER = Blocks.WATER.defaultBlockState();

   private Fill() {
   }

   /** A chunk wholly inside the fog wall: nothing of the seed's terrain is made, every block is ours. */
   public static void inside(ChunkAccess chunk) {
      int minY = chunk.getMinBuildHeight(), maxY = chunk.getMaxBuildHeight() - 1;
      int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
      LevelChunkSection[] sections = chunk.getSections();
      for (int lx = 0; lx < 16; lx++) {
         for (int lz = 0; lz < 16; lz++) {
            int x = x0 + lx, z = z0 + lz;
            int top = Math.min(Terrain.height(x, z), maxY);
            double mountain = Terrain.mountain(x, z);
            boolean valley = (long) x * x + (long) z * z < (long) Region.RANGE_INNER * Region.RANGE_INNER;
            for (int y = minY; y <= top; y++) {
               BlockState state;
               if (y == minY || valley && y == Terrain.CAVERN_ROOF_Y) {
                  state = BEDROCK;
               } else if (mountain > 6) {
                  state = y < 0 ? DEEPSLATE : STONE;
               } else if (y > top - 4) {
                  state = valley ? y == top ? GRASS : DIRT : TUFF;
               } else {
                  state = y < 0 ? DEEPSLATE : STONE;
               }
               sections[(y - minY) >> 4].setBlockState(lx, y & 15, lz, state, false);
            }
         }
      }
      Heightmap.primeHeightmaps(chunk, EnumSet.of(Heightmap.Types.OCEAN_FLOOR_WG, Heightmap.Types.WORLD_SURFACE_WG));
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
               chunk.setBlockState(pos.set(x, y, z), Blocks.STONE.defaultBlockState(), false);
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
