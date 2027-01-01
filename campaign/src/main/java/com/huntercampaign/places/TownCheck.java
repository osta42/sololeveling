package com.huntercampaign.places;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

/** What must be true of the town and the road once they stand: every agreed spot is there, free, and can be walked to. */
final class TownCheck {
   private static final List<String> NAMES = new ArrayList<>(List.of("road.cart", "road.start", "road.ditch", "road.tollmen.1", "road.tollmen.2", "road.tollmen.3", "road.tess", "road.load", "road.hill", "road.pitbend",
      "town.gate", "town.square", "town.founders", "town.sign", "town.smithy", "town.bellpost", "town.posthouse.door", "town.posthouse.bed", "town.posthouse.board", "town.toll", "town.inn", "town.streetend"));

   static {
      for (int i = 1; i <= 14; i++) {
         NAMES.add("town.table." + i);
      }
      for (int i = 1; i <= 11; i++) {
         NAMES.add("town.home." + i);
      }
      for (int i = 1; i <= 12; i++) {
         NAMES.add("town.walk." + i);
      }
   }

   private TownCheck() {
   }

   /** One line for each fault; empty when all is well. */
   static List<String> run(ServerLevel level) {
      List<String> faults = new ArrayList<>();
      for (String name : NAMES) {
         if (Spots.get(level, name) == null) {
            faults.add(name + " is not set");
         }
      }
      Map<String, Spots.Spot> all = Spots.under(level, "town.");
      all.putAll(Spots.under(level, "road."));
      Spots.Spot square = all.get("town.square");
      if (square == null) {
         return faults;
      }
      // whatever has words on it must really stand there, and not have been cut off at a border
      BlockPos o = Town.middle(level);
      Town.draw(level, Set.of()).words.forEach((at, lines) -> {
         if (!(level.getBlockEntity(at.offset(o)) instanceof net.minecraft.world.level.block.entity.SignBlockEntity)) {
            faults.add("no sign with " + String.join("/", lines) + " at " + at.toShortString());
         }
      });
      Set<BlockPos> there = walk(level, square);
      all.forEach((name, spot) -> {
         AABB body = new AABB(spot.at().x - 0.3, spot.at().y + 0.01, spot.at().z - 0.3, spot.at().x + 0.3, spot.at().y + 1.8, spot.at().z + 0.3);
         if (level.getBlockCollisions(null, body).iterator().hasNext()) {
            faults.add(name + " is not free at " + spot.at() + ": " + level.getBlockState(BlockPos.containing(spot.at())) + " / " + level.getBlockState(BlockPos.containing(spot.at()).above()));
         }
         if (!level.getBlockCollisions(null, body.move(0, -0.15, 0).setMaxY(spot.at().y)).iterator().hasNext()) {
            faults.add(name + " hangs in the air at " + spot.at());
         }
         if (!level.getFluidState(BlockPos.containing(spot.at())).isEmpty()) {
            faults.add(name + " is in the water");
         }
         BlockPos cell = BlockPos.containing(spot.at().x, spot.at().y + 0.07, spot.at().z);
         if (!there.contains(cell) && !name.equals("road.cart")) {
            faults.add(name + " cannot be walked to, at " + spot.at());
         }
      });
      return faults;
   }

   /** The height one stands at in this cell, or not a number. Doors, gates and hatches can be opened by hand. */
   private static double floor(ServerLevel level, BlockPos at) {
      if (solid(level, at.above()) > 0 || !level.getFluidState(at).isEmpty()) {
         return Double.NaN;
      }
      double here = solid(level, at);
      if (here > 0) {
         return here > 1.0 || here > 0.25 && solid(level, at.above(2)) > 0 && low(level, at.above(2)) < here - 0.2 ? Double.NaN : at.getY() + here;
      }
      double below = solid(level, at.below());
      return below >= 1.0 && below < 1.1 || below > 0.85 && below <= 1.0 ? at.getY() - 1 + below : Double.NaN;
   }

   private static double solid(ServerLevel level, BlockPos at) {
      BlockState s = level.getBlockState(at);
      if (s.is(BlockTags.DOORS) || s.is(BlockTags.FENCE_GATES) || s.getBlock() instanceof TrapDoorBlock) {
         return 0;
      }
      VoxelShape shape = s.getCollisionShape(level, at);
      return shape.isEmpty() ? 0 : shape.max(Direction.Axis.Y);
   }

   private static double low(ServerLevel level, BlockPos at) {
      VoxelShape shape = level.getBlockState(at).getCollisionShape(level, at);
      return shape.isEmpty() ? 9 : shape.min(Direction.Axis.Y);
   }

   /** Every cell somebody can get to on foot from here, climbing one block at most and dropping three. */
   private static Set<BlockPos> walk(ServerLevel level, Spots.Spot from) {
      BlockPos middle = Town.middle(level);
      ArrayDeque<BlockPos> next = new ArrayDeque<>();
      Set<BlockPos> seen = new HashSet<>();
      BlockPos first = BlockPos.containing(from.at().x, from.at().y + 0.07, from.at().z);
      next.add(first);
      seen.add(first);
      while (!next.isEmpty()) {
         BlockPos at = next.poll();
         double y = floor(level, at);
         for (Direction way : Direction.Plane.HORIZONTAL) {
            for (int up = 1; up >= -3; up--) {
               BlockPos to = at.relative(way).above(up);
               int x = to.getX() - middle.getX(), z = to.getZ() - middle.getZ();
               if (x < -112 || x > 184 || z < -256 || z > 184) {
                  break;
               }
               double h = floor(level, to);
               if (Double.isNaN(h) || h - y > 1.01 || up < 0 && solid(level, to.above(2)) > 0) {
                  continue;
               }
               if (seen.add(to)) {
                  next.add(to);
               }
               break;
            }
         }
      }
      return seen;
   }

   /** Chimneys that smoke. */
   static int smoke(ServerLevel level) {
      BlockPos o = Town.middle(level);
      int n = 0;
      for (BlockPos p : BlockPos.betweenClosed(o.offset(-90, 0, -84), o.offset(80, 45, 76))) {
         BlockState s = level.getBlockState(p);
         if (s.is(Blocks.CAMPFIRE) && s.getValue(CampfireBlock.LIT) && s.getValue(CampfireBlock.SIGNAL_FIRE) && level.canSeeSky(p.above())) {
            n++;
         }
      }
      return n;
   }

   /** Every block of the last look, to say what is different now. */
   private static java.util.Map<BlockPos, BlockState> seen = new java.util.HashMap<>();

   static List<String> differ(ServerLevel level) {
      java.util.Map<BlockPos, BlockState> old = seen;
      sum(level);
      List<String> out = new ArrayList<>();
      Set<BlockPos> all = new HashSet<>(old.keySet());
      all.addAll(seen.keySet());
      BlockPos o = Town.middle(level);
      for (BlockPos p : all) {
         if (old.get(p) != seen.get(p)) {
            out.add(p.subtract(o).toShortString() + ": was " + old.get(p) + ", is " + seen.get(p));
         }
      }
      seen = old;
      return out;
   }

   /** One number for everything that stands there. */
   static long sum(ServerLevel level) {
      seen = new java.util.HashMap<>();
      BlockPos o = Town.middle(level);
      long h = 0;
      for (int x = -110; x <= 182; x++) {
         for (int z = -256; z <= 180; z++) {
            if (!Town.mine(x, z) && Road.far(x, z) > 9 && !(z > 60 && TownKit.lift(x, z) > 0.2)) {
               continue;
            }
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            for (int y = -12; y <= 45; y++) {
               BlockState s = level.getBlockState(p.set(o.getX() + x, o.getY() + y, o.getZ() + z));
               if (!s.isAir()) {
                  seen.put(p.immutable(), s);
                  h = h * 31 + net.minecraft.world.level.block.Block.getId(s) * 7919L + TownKit.hash(x, y, z);
               }
            }
         }
      }
      return h;
   }
}
