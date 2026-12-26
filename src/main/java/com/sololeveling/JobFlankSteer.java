package com.sololeveling;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Walks a creature of another mod somewhere while its own mind rests: for flankers and shooters. Nothing has to be put back:
 * the game itself gives the creature its mind again within five ticks of the last {@link #hold}.
 */
@EventBusSubscriber(modid = SoloLeveling.MODID)
public final class JobFlankSteer {
   private static final class Walk {
      ServerPlayer watch;
      int left;
      boolean linger;
   }

   private static final Map<Mob, Walk> WALKS = new WeakHashMap<>();

   private JobFlankSteer() {
   }

   /** Its own walking, looking and striking rest for this tick. Call every tick, after the creature's own. */
   static void hold(Mob mob) {
      // Mob.updateControlFlags sets these anew every fifth tick
      mob.goalSelector.setControlFlag(Goal.Flag.MOVE, false);
      mob.goalSelector.setControlFlag(Goal.Flag.LOOK, false);
      // and for those that think with a brain (piglins and the like); a brain without these memories ignores it
      mob.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
      mob.getBrain().setMemoryWithExpiry(MemoryModuleType.ATTACK_COOLING_DOWN, true, 4L);
   }

   static void watch(Mob mob, ServerPlayer target) {
      mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
   }

   /** Turns the whole body, for a blow. */
   static void face(Mob mob, ServerPlayer target) {
      float yaw = (float)(Mth.atan2(target.getZ() - mob.getZ(), target.getX() - mob.getX()) * Mth.RAD_TO_DEG) - 90.0F;
      mob.setYRot(yaw);
      mob.setYHeadRot(yaw);
      mob.yBodyRot = yaw;
   }

   /** Where the creature stands round the hunter, as an angle. */
   static double angle(Mob mob, ServerPlayer target) {
      return Math.atan2(mob.getZ() - target.getZ(), mob.getX() - target.getX());
   }

   static double wrap(double angle) {
      return Math.atan2(Math.sin(angle), Math.cos(angle));
   }

   static double flat(Mob mob, ServerPlayer target) {
      return Math.hypot(mob.getX() - target.getX(), mob.getZ() - target.getZ());
   }

   /** A place round the hunter where this creature can stand (or swim), in their sight and so in the same room. Null if there is none. */
   static Vec3 spot(Mob mob, ServerPlayer target, double angle, double radius) {
      ServerLevel level = (ServerLevel)mob.level();
      double x = target.getX() + Math.cos(angle) * radius, z = target.getZ() + Math.sin(angle) * radius;
      int base = Mth.floor(Math.abs(target.getY() - mob.getY()) > 3.0 ? mob.getY() : target.getY());
      if (!level.isLoaded(BlockPos.containing(x, base, z))) {
         return null;
      }
      boolean wet = mob.isInWater();
      double tall = mob.getBbHeight();
      for (int y = base + 2; y >= base - 3; y--) {
         BlockPos at = BlockPos.containing(x, y, z);
         FluidState fluid = level.getFluidState(at);
         if (fluid.is(FluidTags.LAVA) && !mob.isInLava() && !mob.canStandOnFluid(fluid)) {
            return null;
         }
         VoxelShape floor = level.getBlockState(at.below()).getCollisionShape(level, at.below());
         boolean swim = wet && fluid.is(FluidTags.WATER) || !fluid.isEmpty() && mob.canStandOnFluid(fluid);
         if (floor.isEmpty() && !swim) {
            continue;
         }
         double feet = swim ? y : at.below().getY() + floor.max(net.minecraft.core.Direction.Axis.Y);
         AABB box = mob.getBoundingBox().move(x - mob.getX(), feet - mob.getY(), z - mob.getZ()).inflate(-0.1, 0.0, -0.1);
         // a wide one may stand on uneven ground
         box = box.setMinY(feet + Math.min(1.0, tall * 0.3));
         if (!level.noCollision(mob, box)) {
            continue;
         }
         Vec3 eye = new Vec3(x, feet + tall * 0.8, z);
         return level.clip(new ClipContext(target.getEyePosition(), eye, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mob)).getType() == HitResult.Type.MISS ? new Vec3(x, feet, z) : null;
      }
      return null;
   }

   /** Sets out for a place, if there is a way there. */
   static boolean go(Mob mob, Vec3 to, double speed) {
      if (to == null) {
         return false;
      }
      Path path = mob.getNavigation().createPath(BlockPos.containing(to.x, to.y + 0.1, to.z), 1);
      return path != null && path.canReach() && mob.getNavigation().moveTo(path, speed);
   }

   /** Walks to the first of these angles round the hunter that can be reached, eyes on them, for this long. With {@code linger} it waits there until the time is up. */
   static boolean walk(Mob mob, ServerPlayer target, double speed, int ticks, boolean linger, double radius, double... angles) {
      for (double angle : angles) {
         if (go(mob, spot(mob, target, angle, radius), speed)) {
            Walk walk = new Walk();
            walk.watch = target;
            walk.left = ticks;
            walk.linger = linger;
            WALKS.put(mob, walk);
            hold(mob);
            return true;
         }
      }
      return false;
   }

   static boolean walking(Mob mob) {
      return WALKS.containsKey(mob);
   }

   @SubscribeEvent
   public static void onTick(EntityTickEvent.Post event) {
      if (!(event.getEntity() instanceof Mob mob) || !(mob.level() instanceof ServerLevel) || WALKS.isEmpty()) {
         return;
      }
      Walk walk = WALKS.get(mob);
      if (walk == null) {
         return;
      }
      if (MobJobs.busy(mob)) {
         // a move has begun: that steers now
         WALKS.remove(mob);
         return;
      }
      if (!mob.isAlive() || mob.isNoAi() || Combat.staggered(mob) || mob.getTarget() != walk.watch || !Fight.fair(walk.watch) || walk.left-- <= 0 || !walk.linger && mob.getNavigation().isDone()) {
         WALKS.remove(mob);
         mob.getNavigation().stop();
         return;
      }
      hold(mob);
      watch(mob, walk.watch);
   }
}
