package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;

/**
 * What is written into a chunk after the land: the palace (Palace), the 20 camps (CampBuild), what stands beside
 * the valley's paths (ValleyWayside) and the Greywaste's own roads, finds and places (Waste).
 */
public final class Marks {
   private static final BlockState FENCE = Blocks.SPRUCE_FENCE.defaultBlockState();
   private static final BlockState HANGING = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);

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
      }
      for (Camps.Sign sign : Camps.SIGNS) {
         if (touches(sign.x(), sign.z(), 1, x0, z0)) {
            sign(chunk, sign);
         }
      }
   }

   private static boolean outside(int x0, int z0) {
      return Math.hypot(x0 + 8, z0 + 8) > Region.RANGE_OUTER - 100;
   }

   private static boolean touches(int x, int z, int reach, int x0, int z0) {
      return x + reach >= x0 && x - reach <= x0 + 15 && z + reach >= z0 && z - reach <= z0 + 15;
   }


   /** A post with an arm pointing inwards and a lantern hanging from it. */
   private static void sign(ChunkAccess chunk, Camps.Sign sign) {
      int x = sign.x(), z = sign.z(), y = Terrain.height(x, z);
      Direction in = Math.abs(x) > Math.abs(z) ? (x > 0 ? Direction.WEST : Direction.EAST) : (z > 0 ? Direction.NORTH : Direction.SOUTH);
      for (int h = 1; h <= 3; h++) {
         put(chunk, x, y + h, z, FENCE);
      }
      put(chunk, x, y + 4, z, FENCE.setValue(side(in), true));
      int ax = x + in.getStepX(), az = z + in.getStepZ();
      put(chunk, ax, y + 4, az, FENCE.setValue(side(in.getOpposite()), true));
      put(chunk, ax, y + 3, az, HANGING);
   }

   private static BooleanProperty side(Direction direction) {
      return switch (direction) {
         case NORTH -> CrossCollisionBlock.NORTH;
         case SOUTH -> CrossCollisionBlock.SOUTH;
         case WEST -> CrossCollisionBlock.WEST;
         default -> CrossCollisionBlock.EAST;
      };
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
