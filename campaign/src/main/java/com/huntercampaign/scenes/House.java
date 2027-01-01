package com.huntercampaign.scenes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Is it fit to sleep in? Looks at what the hunter really built about the bed's place; how it is built is their own affair. */
record House(boolean bed, boolean door, boolean roof, boolean light, boolean fire) {
   private static final int ROUND = 9;

   boolean ready() {
      return this.door && this.roof && this.light && this.fire;
   }

   static House look(ServerLevel level, Vec3 bedAt, Vec3 doorAt) {
      BlockPos middle = BlockPos.containing(bedAt);
      boolean bed = false, door = false, light = false, fire = false;
      BlockPos head = middle;
      double nearest = Double.MAX_VALUE;
      for (BlockPos p : BlockPos.betweenClosed(middle.offset(-ROUND, -3, -ROUND), middle.offset(ROUND, 5, ROUND))) {
         BlockState state = level.getBlockState(p);
         if (state.isAir()) {
            continue;
         }
         if (state.getBlock() instanceof BedBlock) {
            bed = true;
            if (p.distSqr(middle) < nearest) {
               nearest = p.distSqr(middle);
               head = p.immutable();
            }
         }
         door |= state.getBlock() instanceof DoorBlock;
      }
      // fire and light only in the same room: a neighbour's hearth behind a wall warms nobody here
      java.util.Set<BlockPos> room = new java.util.HashSet<>();
      java.util.ArrayDeque<BlockPos> next = new java.util.ArrayDeque<>(java.util.List.of(middle.above(), middle));
      while (!next.isEmpty()) {
         BlockPos at = next.poll();
         for (Direction way : Direction.values()) {
            BlockPos p = at.relative(way);
            if (Math.abs(p.getX() - middle.getX()) > ROUND || Math.abs(p.getZ() - middle.getZ()) > ROUND || p.getY() < middle.getY() - 1 || p.getY() > middle.getY() + 4 || !room.add(p)) {
               continue;
            }
            BlockState state = level.getBlockState(p);
            boolean burns = state.getBlock() instanceof CampfireBlock ? state.getValue(CampfireBlock.LIT) : state.getBlock() instanceof BaseFireBlock || state.getBlock() instanceof AbstractFurnaceBlock;
            fire |= burns;
            light |= !burns && state.getLightEmission(level, p) >= 7;
            if (!(state.getBlock() instanceof DoorBlock) && state.getCollisionShape(level, p).isEmpty()) {
               next.add(p);
            }
         }
      }
      // a door further off, where the house had its door
      for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(doorAt).offset(-2, -1, -2), BlockPos.containing(doorAt).offset(2, 2, 2))) {
         door |= level.getBlockState(p).getBlock() instanceof DoorBlock;
      }
      return new House(bed, door, covered(level, head), light, fire);
   }

   /** Nine columns about the bed, each with something over it that keeps the rain out. */
   private static boolean covered(ServerLevel level, BlockPos bed) {
      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            boolean over = false;
            for (int dy = 2; dy <= 14 && !over; dy++) {
               BlockPos p = bed.offset(dx, dy, dz);
               BlockState state = level.getBlockState(p);
               over = !state.is(net.minecraft.tags.BlockTags.LEAVES) && (state.isFaceSturdy(level, p, Direction.DOWN) || state.isFaceSturdy(level, p, Direction.UP) || !state.getCollisionShape(level, p).isEmpty());
            }
            if (!over) {
               return false;
            }
         }
      }
      return true;
   }
}
