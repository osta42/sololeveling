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
 * PLACEHOLDERS that mark where things will stand: the palace wall with its four gate gaps, a marker on each camp,
 * signposts in the Greywaste. Plain on purpose; each is replaced when its own step is built.
 */
public final class Marks {
   private static final BlockState BRICKS = Blocks.STONE_BRICKS.defaultBlockState(), CRACKED = Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
   private static final BlockState CHISELED = Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
   private static final BlockState WALL_POST = Blocks.COBBLESTONE_WALL.defaultBlockState(), FENCE = Blocks.SPRUCE_FENCE.defaultBlockState();
   private static final BlockState LANTERN = Blocks.LANTERN.defaultBlockState();
   private static final BlockState SOUL_LANTERN = Blocks.SOUL_LANTERN.defaultBlockState();
   private static final BlockState HANGING = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);

   public static final int WALL_OUTER = Region.PALACE, WALL_THICK = 5, WALL_HEIGHT = 12;
   /** Half the width of a gate gap; the gate towers stand TOWER blocks beyond it on each side. */
   public static final int GATE_HALF = 7, TOWER = 5, TOWER_HEIGHT = 20;
   private static final int PAD = 5;

   private Marks() {
   }

   static void place(ChunkAccess chunk) {
      int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
      long nearX = Math.min(Math.abs(x0), Math.abs(x0 + 15)), nearZ = Math.min(Math.abs(z0), Math.abs(z0 + 15));
      if (nearX * nearX + nearZ * nearZ < (long) (WALL_OUTER + 1) * (WALL_OUTER + 1)) {
         wall(chunk, x0, z0);
      }
      for (Camps.Camp camp : Camps.ALL) {
         if (touches(camp.x(), camp.z(), PAD, x0, z0)) {
            camp(chunk, camp);
         }
      }
      for (Camps.Sign sign : Camps.SIGNS) {
         if (touches(sign.x(), sign.z(), 1, x0, z0)) {
            sign(chunk, sign);
         }
      }
   }

   private static boolean touches(int x, int z, int reach, int x0, int z0) {
      return x + reach >= x0 && x - reach <= x0 + 15 && z + reach >= z0 && z - reach <= z0 + 15;
   }

   /** A ring wall round the palace grounds, open at the four gates, with a tower each side of every gate. */
   private static void wall(ChunkAccess chunk, int x0, int z0) {
      for (int x = x0; x < x0 + 16; x++) {
         for (int z = z0; z < z0 + 16; z++) {
            double r = Math.sqrt((double) x * x + (double) z * z);
            if (r >= WALL_OUTER || r < WALL_OUTER - WALL_THICK) {
               continue;
            }
            int side = Math.min(Math.abs(x), Math.abs(z)); // blocks from the nearest gate's centre line
            if (side < GATE_HALF) {
               continue;
            }
            int ground = Terrain.height(x, z);
            boolean tower = side < GATE_HALF + TOWER;
            boolean face = r >= WALL_OUTER - 1 || r < WALL_OUTER - WALL_THICK + 1;
            int top = tower ? TOWER_HEIGHT : WALL_HEIGHT;
            for (int h = 1; h <= top; h++) {
               put(chunk, x, ground + h, z, tower && (h == top || h == 1) ? CHISELED : hash(x, ground + h, z) % 9 == 0 ? CRACKED : BRICKS);
            }
            // merlons along both faces of the wall walk
            if (!tower && face && (Math.floorMod((int) Math.floor(Math.atan2(z, x) * WALL_OUTER / 2.0), 2) == 0)) {
               put(chunk, x, ground + top + 1, z, BRICKS);
            }
         }
      }
   }

   /** A levelled stone pad with a lit post: soul light at an edge camp, with four corner posts. */
   private static void camp(ChunkAccess chunk, Camps.Camp camp) {
      int y = camp.y();
      for (int dx = -PAD; dx <= PAD; dx++) {
         for (int dz = -PAD; dz <= PAD; dz++) {
            if (dx * dx + dz * dz <= PAD * PAD + 2) {
               put(chunk, camp.x() + dx, y, camp.z() + dz, hash(camp.x() + dx, y, camp.z() + dz) % 5 == 0 ? CRACKED : BRICKS);
            }
         }
      }
      put(chunk, camp.x(), y + 1, camp.z(), CHISELED);
      for (int h = 2; h <= 4; h++) {
         put(chunk, camp.x(), y + h, camp.z(), WALL_POST);
      }
      put(chunk, camp.x(), y + 5, camp.z(), camp.edge() ? SOUL_LANTERN : LANTERN);
      if (camp.edge()) {
         for (int i = 0; i < 4; i++) {
            int px = camp.x() + (i < 2 ? -3 : 3), pz = camp.z() + (i % 2 == 0 ? -3 : 3);
            put(chunk, px, y + 1, pz, FENCE);
            put(chunk, px, y + 2, pz, FENCE);
            put(chunk, px, y + 3, pz, SOUL_LANTERN);
         }
      }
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

   private static int hash(int x, int y, int z) {
      int h = x * 0x27D4EB2D ^ y * 0x9E3779B1 ^ z * 0x165667B1;
      h ^= h >>> 15;
      h *= 0x85EBCA6B;
      return (h ^ h >>> 13) & 0x7FFFFFFF;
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
