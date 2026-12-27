package com.hollowcrown;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;

/**
 * What is written into a chunk after the land: the palace (Palace), the 20 camps (CampBuild), what stands beside
 * the valley's paths (ValleyWayside) and the Greywaste's own roads, finds and places (Waste).
 */
public final class Marks {
   private Marks() {
   }

   static void place(ChunkAccess chunk) {
      int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
      Palace.place(chunk);
      for (Camps.Camp camp : Camps.ALL) {
         if (touches(camp.x(), camp.z(), camp.size().reach, x0, z0)) {
            CampBuild.place(chunk, camp);
         }
      }
      ValleyWayside.place(chunk);
      if (outside(x0, z0)) {
         WasteRoads.place(chunk);
         WasteFinds.place(chunk);
         WastePiece.place(chunk);
      } else if (!Places.INNER.isEmpty()) {
         WastePiece.place(chunk);
      }
   }

   private static boolean outside(int x0, int z0) {
      return Math.hypot(x0 + 8, z0 + 8) > Region.RANGE_OUTER - 100;
   }

   private static boolean touches(int x, int z, int reach, int x0, int z0) {
      return x + reach >= x0 && x - reach <= x0 + 15 && z + reach >= z0 && z - reach <= z0 + 15;
   }

   /** Sets a block if it lies in this chunk and nothing is there yet. */
   static void putInAir(ChunkAccess chunk, int x, int y, int z, BlockState state) {
      if (x >> 4 != chunk.getPos().x || z >> 4 != chunk.getPos().z || y < chunk.getMinBuildHeight() || y >= chunk.getMaxBuildHeight()) {
         return;
      }
      LevelChunkSection section = chunk.getSections()[(y - chunk.getMinBuildHeight()) >> 4];
      if (section.getBlockState(x & 15, y & 15, z & 15).isAir()) {
         section.setBlockState(x & 15, y & 15, z & 15, state, false);
      }
   }

   /** Sets a block if it lies in this chunk. */
   static void put(ChunkAccess chunk, int x, int y, int z, BlockState state) {
      if (x >> 4 != chunk.getPos().x || z >> 4 != chunk.getPos().z || y < chunk.getMinBuildHeight() || y >= chunk.getMaxBuildHeight()) {
         return;
      }
      LevelChunkSection section = chunk.getSections()[(y - chunk.getMinBuildHeight()) >> 4];
      section.setBlockState(x & 15, y & 15, z & 15, state, false);
   }
}
