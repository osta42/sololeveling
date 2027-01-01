package com.huntercampaign.scenes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** For the test: a way on foot as a player has it, block by block: one step up, three down, ladders, water, doors by hand. */
final class ScenesFeet {
   private static final int FALL = 3, MOST = 400000;
   private final ServerLevel level;

   ScenesFeet(ServerLevel level) {
      this.level = level;
   }

   private record Open(BlockPos at, double cost) {
   }

   /** From here to within so far of there (and no more than three higher or lower). Null: there is no way. avoid: keep so far off it if one can. */
   List<Vec3> way(Vec3 from, Vec3 to, double near, Vec3 avoid, double off) {
      BlockPos first = this.near(from);
      if (first == null) {
         return null;
      }
      Map<BlockPos, BlockPos> back = new HashMap<>();
      Map<BlockPos, Double> cost = new HashMap<>();
      PriorityQueue<Open> open = new PriorityQueue<>(java.util.Comparator.comparingDouble(Open::cost));
      open.add(new Open(first, 0.0));
      cost.put(first, 0.0);
      while (!open.isEmpty() && cost.size() < MOST) {
         BlockPos at = open.poll().at;
         Vec3 on = this.on(at);
         if (on.subtract(to).horizontalDistance() <= near && Math.abs(on.y - to.y) <= 3.0) {
            List<Vec3> way = new ArrayList<>();
            for (BlockPos p = at; p != null; p = back.get(p)) {
               way.add(this.on(p));
            }
            Collections.reverse(way);
            return way;
         }
         double so = cost.get(at);
         for (BlockPos next : this.moves(at)) {
            double more = so + 1.0 + Math.abs(next.getY() - at.getY()) * 0.5;
            if (avoid != null && avoid.distanceToSqr(Vec3.atBottomCenterOf(next)) < off * off) {
               more += 60.0;
            }
            if (more < cost.getOrDefault(next, Double.MAX_VALUE)) {
               cost.put(next, more);
               back.put(next, at);
               open.add(new Open(next, more + Math.abs(next.getX() + 0.5 - to.x) + Math.abs(next.getZ() + 0.5 - to.z) + Math.abs(next.getY() - to.y) * 0.5));
            }
         }
      }
      return null;
   }

   private BlockPos near(Vec3 from) {
      BlockPos at = BlockPos.containing(from.x, from.y + 0.07, from.z);
      for (int r = 0; r <= 3; r++) {
         for (BlockPos p : BlockPos.betweenClosed(at.offset(-r, -r, -r), at.offset(r, r, r))) {
            if (this.stands(p)) {
               return p.immutable();
            }
         }
      }
      return null;
   }

   Vec3 on(BlockPos p) {
      return new Vec3(p.getX() + 0.5, p.getY() + this.height(p), p.getZ() + 0.5);
   }

   private boolean open(BlockPos p) {
      BlockState s = this.level.getBlockState(p);
      return s.getCollisionShape(this.level, p).isEmpty() || s.is(BlockTags.CLIMBABLE) || s.is(Blocks.LANTERN) || this.byHand(s);
   }

   private boolean byHand(BlockState s) {
      return s.getBlock() instanceof DoorBlock || s.getBlock() instanceof FenceGateBlock || s.getBlock() instanceof TrapDoorBlock && s.getValue(TrapDoorBlock.OPEN);
   }

   private double height(BlockPos p) {
      BlockState s = this.level.getBlockState(p);
      var shape = s.getCollisionShape(this.level, p);
      return shape.isEmpty() || this.byHand(s) || s.is(BlockTags.CLIMBABLE) || s.is(Blocks.LANTERN) ? 0 : shape.max(Direction.Axis.Y);
   }

   private boolean wet(BlockPos p) {
      return this.level.getFluidState(p).is(FluidTags.WATER) && this.level.getBlockState(p).getCollisionShape(this.level, p).isEmpty();
   }

   private boolean climbs(BlockPos p) {
      return this.level.getBlockState(p).is(BlockTags.CLIMBABLE);
   }

   private boolean stands(BlockPos p) {
      double low = this.height(p);
      if (low > 0.5 && !this.level.getBlockState(p).is(BlockTags.STAIRS) || low > 1) {
         return false;
      }
      if (!this.open(p.above()) || low >= 0.5 && !this.open(p.above(2)) && this.height(p.above(2)) > 0) {
         return false;
      }
      return low > 0 || this.height(p.below()) > 0 && this.height(p.below()) <= 1.0 || this.climbs(p) || this.wet(p);
   }

   private List<BlockPos> moves(BlockPos p) {
      List<BlockPos> to = new ArrayList<>();
      if (this.climbs(p) || this.wet(p)) {
         for (BlockPos q : List.of(p.above(), p.below())) {
            if (this.stands(q) || this.climbs(q) || this.wet(q)) {
               to.add(q);
            }
         }
         if (this.climbs(p) && this.open(p.above()) && this.open(p.above(2))) {
            for (Direction way : Direction.Plane.HORIZONTAL) {
               if (this.stands(p.above().relative(way))) {
                  to.add(p.above().relative(way));
               }
            }
         }
      }
      boolean high = this.height(p) >= 0.5;
      for (Direction way : Direction.Plane.HORIZONTAL) {
         BlockPos q = p.relative(way);
         if (this.stands(q) || this.wet(q)) {
            to.add(q);
            continue;
         }
         if (this.stands(q.above()) && this.open(p.above(2)) && this.height(q) <= (high ? 1.5 : 1.0)) {
            to.add(q.above());
         }
         if (this.open(q) && this.open(q.above())) {
            for (int i = 1; i <= FALL; i++) {
               BlockPos d = q.below(i);
               if (this.stands(d) || this.wet(d)) {
                  to.add(d);
                  break;
               }
               if (!this.open(d)) {
                  break;
               }
            }
         }
      }
      return to;
   }
}
