package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * The region's trees, built block by block because no biome feature runs inside the fog wall: the valley's autumn
 * forest (its colour comes from the valley biome) and the Greywaste's broken dead trees. Every tree is decided by
 * its own position, so neighbouring chunks agree and every world gets the same forest.
 */
final class Flora {
   private static final BlockState OAK = Blocks.OAK_LOG.defaultBlockState(), DARK_OAK = Blocks.DARK_OAK_LOG.defaultBlockState();
   private static final BlockState LEAVES = Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
   private static final BlockState DARK_LEAVES = Blocks.DARK_OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
   private static final BlockState DEAD = Blocks.SPRUCE_LOG.defaultBlockState(), DIRT = Blocks.DIRT.defaultBlockState();

   private static final int FOREST_CELL = 6, WASTE_CELL = 19, REACH = 5;

   private Flora() {
   }

   static void place(ChunkAccess chunk) {
      int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
      long far = Math.max(Math.abs(x0), Math.abs(x0 + 15)), farZ = Math.max(Math.abs(z0), Math.abs(z0 + 15));
      long near = Math.min(Math.abs(x0), Math.abs(x0 + 15)), nearZ = Math.min(Math.abs(z0), Math.abs(z0 + 15));
      long reach = Fill.VALLEY_GROUND + 16;
      boolean forest = near * near + nearZ * nearZ < reach * reach;
      boolean waste = far * far + farZ * farZ > (long) (Fill.VALLEY_GROUND - 16) * (Fill.VALLEY_GROUND - 16);
      if (forest) {
         for (int cx = Math.floorDiv(x0 - REACH, FOREST_CELL); cx <= Math.floorDiv(x0 + 15 + REACH, FOREST_CELL); cx++) {
            for (int cz = Math.floorDiv(z0 - REACH, FOREST_CELL); cz <= Math.floorDiv(z0 + 15 + REACH, FOREST_CELL); cz++) {
               int h = hash(cx, cz, 91);
               autumnTree(chunk, cx * FOREST_CELL + (h & 0xFF) % FOREST_CELL, cz * FOREST_CELL + (h >> 8 & 0xFF) % FOREST_CELL, h >>> 16);
            }
         }
      }
      if (waste) {
         for (int cx = Math.floorDiv(x0 - REACH, WASTE_CELL); cx <= Math.floorDiv(x0 + 15 + REACH, WASTE_CELL); cx++) {
            for (int cz = Math.floorDiv(z0 - REACH, WASTE_CELL); cz <= Math.floorDiv(z0 + 15 + REACH, WASTE_CELL); cz++) {
               int h = hash(cx, cz, 92);
               deadTree(chunk, cx * WASTE_CELL + (h & 0xFF) % WASTE_CELL, cz * WASTE_CELL + (h >> 8 & 0xFF) % WASTE_CELL, h >>> 16);
            }
         }
      }
   }

   /** True where the valley's forest may stand: valley ground, off the palace grounds, the water, the rock, the camps. */
   private static boolean forestGround(int x, int z) {
      long d2 = (long) x * x + (long) z * z;
      if (d2 >= (long) Fill.VALLEY_GROUND * Fill.VALLEY_GROUND || d2 < (long) (Region.PALACE + 14) * (Region.PALACE + 14)) {
         return false;
      }
      if (Terrain.mountain(x, z) > Fill.ROCK || Camps.near(x, z, 11)) {
         return false;
      }
      return d2 >= (long) (Region.RANGE_INNER + 80) * (Region.RANGE_INNER + 80) || Terrain.shore(x, z) > 3;
   }

   private static void autumnTree(ChunkAccess chunk, int x, int z, int h) {
      // woods and clearings: thick in places, open meadow in others
      double woods = Terrain.fbm(x / 95.0, z / 95.0, 93, 2);
      if ((h & 0xFF) > 255 * Terrain.clamp(0.42 + 1.1 * woods) || !forestGround(x, z)) {
         return;
      }
      int ground = Terrain.height(x, z);
      boolean dark = (h >> 8 & 7) == 0;
      boolean tall = (h >> 11 & 7) == 0;
      int trunk = (tall ? 9 : 5) + (h >> 14 & 3);
      double radius = (tall ? 3.3 : 2.5) + (h >> 16 & 1) * 0.5;
      Marks.put(chunk, x, ground, z, DIRT);
      for (int y = 1; y <= trunk; y++) {
         Marks.put(chunk, x, ground + y, z, dark ? DARK_OAK : OAK);
      }
      int top = ground + trunk;
      int r = (int) Math.ceil(radius);
      for (int dx = -r; dx <= r; dx++) {
         for (int dz = -r; dz <= r; dz++) {
            for (int dy = -2; dy <= r - 1; dy++) {
               double d = dx * dx + dz * dz + dy * dy * 1.9;
               // a ragged edge: the outermost leaves come and go
               if (d <= radius * radius && (d < (radius - 1) * (radius - 1) || hash(x + dx, z + dz, top + dy) % 4 != 0)) {
                  Marks.putInAir(chunk, x + dx, top + dy, z + dz, dark ? DARK_LEAVES : LEAVES);
               }
            }
         }
      }
   }

   private static void deadTree(ChunkAccess chunk, int x, int z, int h) {
      long d2 = (long) x * x + (long) z * z;
      if ((h & 0xFF) > 105 || d2 < (long) Fill.VALLEY_GROUND * Fill.VALLEY_GROUND || d2 > (long) (Region.FOG_WALL - 8) * (Region.FOG_WALL - 8)) {
         return;
      }
      if (Terrain.mountain(x, z) > Fill.ROCK || Camps.near(x, z, 12)) {
         return;
      }
      int ground = Terrain.height(x, z);
      Direction.Axis lie = (h >> 8 & 1) == 0 ? Direction.Axis.X : Direction.Axis.Z;
      if ((h >> 9 & 7) == 0) {
         // fallen: a trunk lying on the ash
         int length = 3 + (h >> 12 & 3);
         for (int i = 0; i < length; i++) {
            int lx = x + (lie == Direction.Axis.X ? i : 0), lz = z + (lie == Direction.Axis.Z ? i : 0);
            if (Terrain.height(lx, lz) == ground) {
               Marks.putInAir(chunk, lx, ground + 1, lz, DEAD.setValue(RotatedPillarBlock.AXIS, lie));
            }
         }
         return;
      }
      int trunk = 3 + (h >> 12 & 7) % 6;
      for (int y = 1; y <= trunk; y++) {
         Marks.put(chunk, x, ground + y, z, DEAD);
      }
      // one or two broken boughs
      for (int b = 0; b < 2 && trunk >= 4; b++) {
         int bits = h >> (16 + b * 5);
         if (b == 1 && (bits & 1) == 0) {
            break;
         }
         int at = ground + 3 + (bits >> 1 & 3) % (trunk - 2);
         Direction.Axis axis = (bits >> 3 & 1) == 0 ? Direction.Axis.X : Direction.Axis.Z;
         int way = (bits >> 4 & 1) == 0 ? 1 : -1;
         for (int i = 1; i <= 1 + (bits & 1); i++) {
            Marks.putInAir(chunk, x + (axis == Direction.Axis.X ? way * i : 0), at, z + (axis == Direction.Axis.Z ? way * i : 0),
                  DEAD.setValue(RotatedPillarBlock.AXIS, axis));
         }
      }
   }

   private static int hash(int x, int z, int salt) {
      int h = x * 0x27D4EB2D ^ z * 0x165667B1 ^ salt * 0x9E3779B1;
      h ^= h >>> 15;
      h *= 0x85EBCA6B;
      h ^= h >>> 13;
      h *= 0xC2B2AE35;
      return (h ^ h >>> 16) & 0x7FFFFFFF;
   }
}
