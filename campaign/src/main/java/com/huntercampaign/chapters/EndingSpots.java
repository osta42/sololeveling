package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.places.Places;
import com.huntercampaign.places.Spots;
import com.sololeveling.Explored;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * Where chapters 6 to 8 play: names for places that Hollow Crown has built. Nothing is built here. A spot is first set from the
 * plan, without loading land, and once more exactly, on free ground, when a hunter comes near and the land is there.
 */
final class EndingSpots {
   /** by: the camp or place it belongs to, empty for the Citadel; x, z from its middle (for a camp with far: times its distance from the middle of the land); up: above its ground, or SURFACE. */
   private record Plan(String name, String by, double far, double x, double z, int up, float yaw) {
   }

   private static final int SURFACE = Integer.MIN_VALUE;
   private static final int LIFT = -40;
   private static final List<Plan> PLANS = new ArrayList<>();
   private static final Set<String> EXACT = new HashSet<>();
   /** In the test: everything of ours on a flat field about here. */
   static BlockPos field;

   static {
      // the ash, from the west (chapter 6)
      PLANS.add(new Plan("ash.wall", "pass-edge", 1.064, 0, 0, SURFACE, -90));
      PLANS.add(new Plan("ash.edge", "pass-edge", 1, 5, 3, SURFACE, -90));
      PLANS.add(new Plan("ash.inn", "caravanserai", 1, 10, 9, 0, -90));
      PLANS.add(new Plan("ash.fire", "caravanserai", 1, 20, 19, 0, 180));
      PLANS.add(new Plan("ash.street", "waiting-town", 1, 14, 2, 0, 90));
      PLANS.add(new Plan("ash.tents", "waiting-town", 1, 35, 33, SURFACE, 0));
      PLANS.add(new Plan("ash.crooked", "waiting-town", 1, 1, -3, 0, 180));
      PLANS.add(new Plan("ash.shoal", "rays-shoal", 1, 0, 56, SURFACE, 180));
      PLANS.add(new Plan("ash.ray", "rays-shoal", 1, 0, -4, SURFACE, 180));
      PLANS.add(new Plan("ash.foot", "pass-foot", 1, 5, 3, SURFACE, -90));
      // the valley and the castle (chapter 7)
      PLANS.add(new Plan("vale.mouth", "pass-mouth", 1, -10, 1, SURFACE, -90));
      PLANS.add(new Plan("vale.gate", "westgate", 1, 0, 0, 0, -90));
      PLANS.add(new Plan("keep.front", "", 1, 0, 224, SURFACE, 180));
      PLANS.add(new Plan("keep.warden", "", 1, 0, 168, SURFACE, 180));
      PLANS.add(new Plan("keep.court", "", 1, 0, 58, 1, 180));
      PLANS.add(new Plan("keep.door", "", 1, 0, 14, 1, 0));
      PLANS.add(new Plan("keep.hall", "", 1, 0, -4, 1, 180));
      PLANS.add(new Plan("keep.stone", "", 1, 0, -13, 1, 180));
      PLANS.add(new Plan("keep.chapel", "", 1, 2, 2, 25, 180));
      PLANS.add(new Plan("keep.upper", "", 1, 0, -16, 65, 180));
      PLANS.add(new Plan("keep.throne", "", 1, 0, 11, 97, 180));
      PLANS.add(new Plan("keep.steps", "", 1, 0, 6, 97, 0));
      // the lift hall (chapter 8)
      PLANS.add(new Plan("lift.hall", "", 1, 0, 15, LIFT + 1, 180));
      PLANS.add(new Plan("lift.wait", "", 1, 4, 16, LIFT + 1, 90));
   }

   private EndingSpots() {
   }

   static void init() {
      Places.ALL.put("ending", EndingSpots::all);
   }

   static List<String> names() {
      return PLANS.stream().map(Plan::name).toList();
   }

   /** Everything from the plan; nothing where Hollow Crown is not there. */
   static void all(ServerLevel level) {
      EXACT.clear();
      int set = 0;
      for (Plan plan : PLANS) {
         Vec3 at = planned(plan);
         if (at != null) {
            Spots.set(level, plan.name, at, plan.yaw);
            set++;
         }
      }
      Campaign.LOG.info("[campaign ending] {} of {} spots set", set, PLANS.size());
   }

   static void ready(ServerLevel level) {
      if (Spots.get(level, "ash.wall") == null || Spots.get(level, "lift.wait") == null) {
         all(level);
      }
   }

   private static Vec3 planned(Plan plan) {
      if (field != null) {
         int i = PLANS.indexOf(plan);
         return Vec3.atBottomCenterOf(field.offset(i % 5 * 44, 0, i / 5 * 44));
      }
      if (!EndingBridge.crown()) {
         return null;
      }
      if (plan.by.isEmpty()) {
         int x = (int)plan.x, z = (int)plan.z;
         return new Vec3(x + 0.5, plan.up == SURFACE ? EndingBridge.height(x, z) + 1 : EndingBridge.height(280, 0) + 20 + plan.up, z + 0.5);
      }
      int[] by = EndingBridge.place(plan.by);
      if (by == null) {
         return null;
      }
      int x = (int)Math.round(by[0] * plan.far + plan.x), z = (int)Math.round(by[1] * plan.far + plan.z);
      BlockPos ground = plan.up == SURFACE ? null : Explored.where(plan.by);
      return new Vec3(x + 0.5, ground == null ? EndingBridge.height(x, z) + 1 : ground.getY() + plan.up, z + 0.5);
   }

   /** Called now and then: what is near the hunter and loaded is set exactly, once each time the game runs. */
   static void near(ServerPlayer hunter) {
      if (field != null) {
         return;
      }
      ServerLevel level = hunter.serverLevel();
      for (Plan plan : PLANS) {
         Spots.Spot spot = EXACT.contains(plan.name) ? null : Spots.get(level, plan.name);
         if (spot == null || hunter.position().subtract(spot.at()).horizontalDistanceSqr() > 90.0 * 90.0 || !level.isLoaded(BlockPos.containing(spot.at()))) {
            continue;
         }
         EXACT.add(plan.name);
         Vec3 from = plan.name.equals("ash.wall") ? lookout(level, planned(plan)) : planned(plan);
         Vec3 at = from == null ? null : free(level, plan.up == SURFACE ? from.with(net.minecraft.core.Direction.Axis.Y, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int)Math.floor(from.x), (int)Math.floor(from.z))) : from, 7);
         if (at != null) {
            Spots.set(level, plan.name, at, plan.yaw);
         } else {
            Campaign.LOG.warn("[campaign ending] no free ground at {} {}", plan.name, spot.at());
         }
      }
   }

   /** Out there the land is the game's own, and the plan may hit a gully: up on the highest ground near by, where one sees the mist. */
   private static Vec3 lookout(ServerLevel level, Vec3 plan) {
      Vec3 best = plan;
      int top = Integer.MIN_VALUE;
      for (int x = -24; plan != null && x <= 24; x += 3) {
         for (int z = -24; z <= 24; z += 3) {
            BlockPos p = BlockPos.containing(plan.x + x, 0.0, plan.z + z);
            int high = level.isLoaded(p) ? level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getX(), p.getZ()) : Integer.MIN_VALUE;
            if (high > top && stands(level, p.atY(high)) && !level.getBlockState(p.atY(high - 1)).is(net.minecraft.tags.BlockTags.LOGS)) {
               top = high;
               best = new Vec3(p.getX() + 0.5, high, p.getZ() + 0.5);
            }
         }
      }
      return best;
   }

   static void forget() {
      EXACT.clear();
   }

   // ---------------------------------------------------------------- free ground

   /** Near by on the floor itself if it can be, and only then up on something or further off. */
   static Vec3 free(ServerLevel level, Vec3 about, int far) {
      Vec3 floor = free(level, about, Math.min(far, 4), 0, -1);
      return floor != null ? floor : free(level, about, far, 0, 1, -1, 2, -2, 3, -3);
   }

   /** The nearest place to stand, ring by ring, and of each ring's columns the height nearest to where it should be. Null: none. */
   private static Vec3 free(ServerLevel level, Vec3 about, int far, int... heights) {
      for (int r = 0; r <= far; r++) {
         for (int a = -r; a <= r; a++) {
            for (int b = -r; b <= r; b++) {
               if (Math.max(Math.abs(a), Math.abs(b)) != r) {
                  continue;
               }
               for (int dy : heights) {
                  BlockPos p = BlockPos.containing(about.x + a, about.y + dy, about.z + b);
                  if (level.isLoaded(p) && stands(level, p)) {
                     double top = level.getBlockState(p).getCollisionShape(level, p).max(net.minecraft.core.Direction.Axis.Y);
                     return new Vec3(p.getX() + 0.5, p.getY() + Math.max(0.0, top == Double.NEGATIVE_INFINITY ? 0.0 : top), p.getZ() + 0.5);
                  }
               }
            }
         }
      }
      return null;
   }

   private static boolean stands(ServerLevel level, BlockPos p) {
      BlockState on = level.getBlockState(p), under = level.getBlockState(p.below());
      var low = on.getCollisionShape(level, p);
      return (low.isEmpty() || low.max(net.minecraft.core.Direction.Axis.Y) <= 0.1) && on.getFluidState().isEmpty() && !on.is(net.minecraft.tags.BlockTags.FIRE) && !(on.getBlock() instanceof net.minecraft.world.level.block.CampfireBlock)
         && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty() && level.getBlockState(p.above()).getFluidState().isEmpty()
         && under.isFaceSturdy(level, p.below(), net.minecraft.core.Direction.UP) && !under.hasBlockEntity(); // not on a barrel or an oven
   }

   /** From head to head, with nothing solid between. */
   static boolean sees(ServerLevel level, Vec3 from, Vec3 to) {
      return level.clip(new net.minecraft.world.level.ClipContext(from.add(0.0, 1.5, 0.0), to.add(0.0, 1.5, 0.0), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE,
         net.minecraft.world.phys.shapes.CollisionContext.empty())).getType() == net.minecraft.world.phys.HitResult.Type.MISS;
   }

   /** So far ahead of a spot (as it looks) and to its right, on free ground; the spot itself if there is none. */
   static Spots.Spot by(ServerLevel level, Spots.Spot spot, double ahead, double side, float turn) {
      Vec3 at = spot.at().add(Vec3.directionFromRotation(0.0F, spot.yaw()).scale(ahead)).add(Vec3.directionFromRotation(0.0F, spot.yaw() + 90.0F).scale(side));
      Vec3 free = free(level, at, 3);
      return new Spots.Spot(free == null ? spot.at() : free, spot.yaw() + turn);
   }
}
