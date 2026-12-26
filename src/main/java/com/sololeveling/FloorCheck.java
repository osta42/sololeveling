package com.sololeveling;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.shapes.VoxelShape;

/** What every floor of the descent has to keep to (docs/floors/README.md, "Limits"), looked at without a hunter. */
final class FloorCheck {
   static final int MOST_BLOCKS = 250_000;
   static final int MOST_BOXES = 24_000;

   private final FloorPlan plan;
   private final java.util.Map<Long, BlockState> blocks = new java.util.HashMap<>();
   private final Set<Long> walked = new HashSet<>();
   final List<String> faults = new ArrayList<>();

   /** The most blocks a gate may be, by rank (docs/gates/README.md, "How a gate scales"). */
   static final int[] GATE_BLOCKS = {60_000, 90_000, 120_000, 160_000, 200_000, 250_000};

   FloorCheck(FloorPlan plan) {
      this(plan, Halls.draw(Halls.FLOORS + plan.floor), Halls.draw(Halls.FLOORS + plan.floor));
   }

   /** One of a gate's two arrangements. */
   FloorCheck(GatePlan plan, int arrangement) {
      this(plan, GateLaying.draw(plan, arrangement), GateLaying.draw(plan, arrangement));
      if (this.blocks.size() > GATE_BLOCKS[plan.rank.ordinal()]) {
         this.faults.add(this.blocks.size() + " blocks, more than " + GATE_BLOCKS[plan.rank.ordinal()] + " for rank " + plan.rank);
      }
      if (this.body(plan.chest().below()).isEmpty()) {
         this.faults.add("its chest has no floor");
      }
      if (GateRoll.clears(plan.rank).contains(GateRoll.Clear.HOLD) && !this.reached(plan.anchor(arrangement), 3)) {
         this.faults.add("what a hold defends cannot be walked to");
      }
   }

   private FloorCheck(FloorPlan plan, Halls.Plan laid, Halls.Plan again) {
      this.plan = plan;
      if (!java.util.Arrays.equals(laid.at(), again.at()) || !java.util.Arrays.equals(laid.states(), again.states())) {
         this.faults.add("two buildings of it differ");
      }
      BoundingBox room = plan.room();
      int out = 0;
      for (int i = 0; i < laid.at().length; i++) {
         this.blocks.put(laid.at()[i], laid.states()[i]);
         out += room.isInside(BlockPos.of(laid.at()[i])) ? 0 : 1;
      }
      if (out > 0) {
         this.faults.add(out + " blocks stand outside its room");
      }
      if (laid.at().length > MOST_BLOCKS) {
         this.faults.add(laid.at().length + " blocks, more than " + MOST_BLOCKS);
      }
      if (room.minY() < -60 || room.maxY() > 190 || Math.max(Math.max(-room.minX(), room.maxX()), Math.max(-room.minZ(), room.maxZ())) > 120) {
         this.faults.add("its room is too large: " + room);
      }
      BlockPos entry = plan.entry();
      for (BlockPos pos : BlockPos.betweenClosed(entry.offset(-3, 0, -3), entry.offset(3, 5, 3))) {
         if (Math.hypot(pos.getX() - entry.getX(), pos.getZ() - entry.getZ()) <= 3.3 && !this.open(pos)) {
            this.faults.add("the lift's car has no room: a block at " + pos.toShortString());
            break;
         }
      }
      this.walk(entry);
      if (!this.reached(plan.heart(), 3)) {
         this.faults.add("its heart " + plan.heart().toShortString() + " cannot be walked to from the lift");
      }
      int boxes = 0;
      for (String name : plan.shapes()) {
         SculptProps shape = FloorPlan.make(plan.full(name));
         int n = shape.bones.stream().mapToInt(b -> b.boxes.size()).sum();
         boxes += n;
         if (n == 0) {
            this.faults.add("its shape \"" + name + "\" is empty");
         }
      }
      if (boxes > MOST_BOXES) {
         this.faults.add("its shapes have " + boxes + " boxes, more than " + MOST_BOXES);
      }
   }

   int count() {
      return this.blocks.size();
   }

   private VoxelShape body(BlockPos pos) {
      BlockState state = this.blocks.get(pos.asLong());
      return state == null ? net.minecraft.world.phys.shapes.Shapes.empty() : state.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
   }

   private boolean open(BlockPos pos) {
      return this.body(pos).isEmpty();
   }

   /** Can be stood in: low enough underfoot, free above, and something to stand on. */
   private boolean stands(BlockPos pos) {
      VoxelShape here = this.body(pos);
      if (!here.isEmpty() && here.max(Direction.Axis.Y) > 0.6) {
         return false;
      }
      return this.open(pos.above()) && (!here.isEmpty() || !this.body(pos.below()).isEmpty() && this.body(pos.below()).max(Direction.Axis.Y) <= 1.0);
   }

   private void walk(BlockPos from) {
      ArrayDeque<BlockPos> next = new ArrayDeque<>();
      if (!this.stands(from)) {
         this.faults.add("hunters arrive in a wall or over a hole");
         return;
      }
      next.add(from);
      this.walked.add(from.asLong());
      while (!next.isEmpty()) {
         BlockPos at = next.poll();
         for (Direction side : Direction.Plane.HORIZONTAL) {
            for (int up = 1; up >= -3; up--) {
               BlockPos to = at.relative(side).above(up);
               if (up == 1 && !this.open(at.above(2))) {
                  continue;
               }
               if (up < 1 && !this.open(at.relative(side).above(1))) {
                  break;
               }
               if (this.stands(to)) {
                  if (this.walked.add(to.asLong())) {
                     next.add(to);
                  }
                  break;
               }
            }
         }
      }
   }

   /** Somewhere this near can be walked to. */
   boolean reached(BlockPos to, int near) {
      for (BlockPos pos : BlockPos.betweenClosed(to.offset(-near, -near, -near), to.offset(near, near, near))) {
         if (this.walked.contains(pos.asLong())) {
            return true;
         }
      }
      return false;
   }

   /** The creatures of a fight that has just begun: each in free air, where a hunter can come to it. */
   void creatures(FloorStage stage, List<Mob> mobs) {
      if (stage.plan.shapes().contains("hall") && !stage.hasHall()) {
         this.faults.add("its hall was drawn and never put up");
      }
      for (Mob mob : mobs) {
         BlockPos at = BlockPos.containing(stage.x(mob.getX()) + 0.5, stage.y(mob.getY()) + 0.01, stage.z(mob.getZ()) + 0.5);
         String what = mob.getType().builtInRegistryHolder().key().location().getPath() + " at " + at.toShortString();
         // what waits inside a wall or under a floor on purpose has no body there yet
         if (!mob.noPhysics && !stage.level.noBlockCollision(mob, mob.getBoundingBox().deflate(0.05))) {
            this.faults.add(what + " stands in a wall");
         }
         // what flies, swims or hides under the floor comes to the hunter by itself
         if (!mob.isNoGravity() && !mob.noPhysics && !this.reached(at, 3)) {
            this.faults.add(what + " cannot be walked to");
         }
      }
   }
}
