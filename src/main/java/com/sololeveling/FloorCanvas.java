package com.sololeveling;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What a floor is drawn on, block by block. Takes blocks as they are, and also the materials the great halls are made of
 * ({@code set(x, y, z, DEEP)}), which bring their own wear. The later of two at one place wins. Fences, bars and panes
 * join their neighbours by themselves.
 */
public final class FloorCanvas extends SculptHalls {
   private static final Mat EXACT = mat(BRICK, 0, 0, 0x808080);
   private final Map<Long, BlockState> exact = new HashMap<>();

   FloorCanvas() {
      this.blocksOnly = true;
   }

   public void set(int x, int y, int z, BlockState state) {
      if (state.isAir()) {
         this.air(x, y, z);
         return;
      }
      this.blocks.put(key(x, y, z), EXACT);
      this.exact.put(key(x, y, z), state);
   }

   public void set(int x, int y, int z, Block block) {
      this.set(x, y, z, block.defaultBlockState());
   }

   /** Only where nothing stands yet. */
   public void put(int x, int y, int z, Block block) {
      if (this.empty(x, y, z)) {
         this.set(x, y, z, block);
      }
   }

   public void air(int x, int y, int z) {
      this.blocks.remove(key(x, y, z));
   }

   public boolean empty(int x, int y, int z) {
      return !this.blocks.containsKey(key(x, y, z));
   }

   public void fill(int x0, int y0, int z0, int x1, int y1, int z1, Block block) {
      this.fill(x0, y0, z0, x1, y1, z1, block.defaultBlockState());
   }

   public void fill(int x0, int y0, int z0, int x1, int y1, int z1, BlockState state) {
      for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) {
         for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++) {
            for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) {
               this.set(x, y, z, state);
            }
         }
      }
   }

   public void fill(int x0, int y0, int z0, int x1, int y1, int z1, Mat m) {
      for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) {
         for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++) {
            for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) {
               this.set(x, y, z, m);
            }
         }
      }
   }

   public void clear(int x0, int y0, int z0, int x1, int y1, int z1) {
      for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) {
         for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++) {
            for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) {
               this.air(x, y, z);
            }
         }
      }
   }

   /** The state to lay here if it was given as a block, or null if it is one of the halls' materials. */
   BlockState exact(int x, int y, int z) {
      if (this.blocks.get(key(x, y, z)) != EXACT) {
         return null;
      }
      BlockState state = this.exact.get(key(x, y, z));
      if (state.getBlock() instanceof CrossCollisionBlock) {
         state = state.setValue(CrossCollisionBlock.NORTH, this.joins(x, y, z - 1, state, Direction.SOUTH)).setValue(CrossCollisionBlock.SOUTH, this.joins(x, y, z + 1, state, Direction.NORTH))
            .setValue(CrossCollisionBlock.WEST, this.joins(x - 1, y, z, state, Direction.EAST)).setValue(CrossCollisionBlock.EAST, this.joins(x + 1, y, z, state, Direction.WEST));
      }
      return state;
   }

   private boolean joins(int x, int y, int z, BlockState from, Direction side) {
      Mat m = this.blocks.get(key(x, y, z));
      if (m == null || m == WALL || m == UNSEEN) {
         return false;
      }
      if (m != EXACT) {
         return m != RAIL && m != RAILLAMP;
      }
      BlockState other = this.exact.get(key(x, y, z));
      return other.getBlock().getClass() == from.getBlock().getClass() || other.isFaceSturdy(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, side);
   }

   public int count() {
      return this.blocks.size();
   }
}
