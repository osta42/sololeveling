package com.sololeveling;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * What flyers and swimmers share. A creature in one of their moves is carried along its way step by step ({@link #step}), so its own
 * gravity, friction and way of flying do not matter and none of them has to be switched off.
 */
final class JobFlyTools {
   private static final Goal.Flag[] BODY = {Goal.Flag.MOVE, Goal.Flag.JUMP, Goal.Flag.LOOK};

   private JobFlyTools() {
   }

   /** Whether it can begin a move at all. */
   static boolean ready(Mob mob) {
      return !mob.isPassenger() && !mob.isLeashed() && !mob.isInvulnerable() && !mob.isInvisible() && !mob.isSleeping() && !SpawnRise.rising(mob) && Holds.of(mob) == null;
   }

   /** Large ones are slower, heavier and warn longer. */
   static boolean big(Mob mob) {
      return mob.getBbWidth() > 1.3F || mob.getBbHeight() > 2.6F;
   }

   /** Ends what its own mind is doing with its body. Some (a swooping phantom) forget their target with it: that is given back. */
   static void take(Mob mob) {
      LivingEntity target = mob.getTarget();
      for (WrappedGoal goal : mob.goalSelector.getAvailableGoals()) {
         if (goal.isRunning() && (goal.getFlags().contains(Goal.Flag.MOVE) || goal.getFlags().contains(Goal.Flag.JUMP))) {
            goal.stop();
         }
      }
      if (mob.getTarget() != target) {
         mob.setTarget(target);
      }
      quiet(mob);
   }

   /** Its own mind keeps still for this tick. The game wakes it by itself within five ticks, whatever becomes of the move. */
   static void quiet(Mob mob) {
      mob.getNavigation().stop();
      mob.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
      for (Goal.Flag flag : BODY) {
         mob.goalSelector.disableControlFlag(flag);
      }
      // where it is: it has arrived
      mob.getMoveControl().setWantedPosition(mob.getX(), mob.getY(), mob.getZ(), 0.0);
      mob.setSpeed(0.0F);
      mob.setXxa(0.0F);
      mob.setYya(0.0F);
      mob.setZza(0.0F);
      mob.setJumping(false);
   }

   static void wake(Mob mob) {
      for (Goal.Flag flag : BODY) {
         mob.goalSelector.enableControlFlag(flag);
      }
      mob.setXRot(0.0F);
   }

   /** Turns it, body and head, along this way, at most so many degrees. */
   static void face(Mob mob, Vec3 way, float most) {
      double flat = way.horizontalDistance();
      if (flat > 0.02) {
         float yaw = Mth.approachDegrees(mob.getYRot(), (float)(Mth.atan2(way.z, way.x) * Mth.RAD_TO_DEG) - 90.0F, most);
         mob.setYRot(yaw);
         mob.yBodyRot = yaw;
         mob.setYHeadRot(yaw);
      }
      if (way.lengthSqr() > 1.0E-4) {
         mob.setXRot(Mth.approachDegrees(mob.getXRot(), (float)(-Mth.atan2(way.y, flat) * Mth.RAD_TO_DEG), most));
      }
   }

   /** Carries it this far, now. False if something solid (or, for {@code water}, the end of the water) stopped it. */
   static boolean step(Mob mob, Vec3 way, boolean water) {
      Vec3 from = mob.position(), to = from.add(way);
      mob.setDeltaMovement(Vec3.ZERO);
      mob.fallDistance = 0.0F;
      if (way.lengthSqr() < 1.0E-6) {
         return true;
      }
      if (water && !wet(mob, to) || lava(mob, to) || mob.noPhysics && !free(mob, to)) {
         return false;
      }
      mob.move(MoverType.SELF, way);
      mob.setDeltaMovement(Vec3.ZERO);
      mob.fallDistance = 0.0F;
      mob.hasImpulse = true;
      return mob.position().distanceToSqr(from) > way.lengthSqr() * 0.2;
   }

   private static boolean lava(Mob mob, Vec3 at) {
      return !mob.fireImmune() && mob.level().getFluidState(BlockPos.containing(at)).is(FluidTags.LAVA);
   }

   /** Whether its body would be in water there. */
   static boolean wet(Mob mob, Vec3 at) {
      return mob.level().getFluidState(BlockPos.containing(at.x, at.y + Math.min(mob.getBbHeight() * 0.4, 1.0), at.z)).is(FluidTags.WATER);
   }

   /** Whether its body fits there, counting blocks only. */
   static boolean free(Mob mob, Vec3 at) {
      return mob.level().isLoaded(BlockPos.containing(at)) && !lava(mob, at)
         && !mob.level().getBlockCollisions(mob, mob.getDimensions(mob.getPose()).makeBoundingBox(at).deflate(0.05)).iterator().hasNext();
   }

   /** Whether its body fits all the way from one place to another. */
   static boolean way(Mob mob, Vec3 from, Vec3 to, boolean water) {
      Vec3 way = to.subtract(from);
      int steps = Math.max(1, (int)Math.ceil(way.length() / Math.clamp(mob.getBbWidth() * 0.6, 0.5, 2.0)));
      for (int i = 1; i <= steps; i++) {
         Vec3 at = from.add(way.scale(i / (double)steps));
         if (!free(mob, at) || water && !wet(mob, at)) {
            return false;
         }
      }
      return true;
   }

   /** Nothing solid between two points. */
   static boolean sees(Mob mob, Vec3 from, Vec3 to) {
      return mob.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mob)).getType() == HitResult.Type.MISS;
   }

   /** The top of the floor under a point, at most so far down; NaN if there is none. */
   static double floor(Mob mob, Vec3 at, double down) {
      HitResult hit = mob.level().clip(new ClipContext(at, at.add(0.0, -down, 0.0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mob));
      return hit.getType() == HitResult.Type.MISS ? Double.NaN : hit.getLocation().y;
   }

   static Vec3 flat(Vec3 v) {
      Vec3 f = new Vec3(v.x, 0.0, v.z);
      return f.lengthSqr() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : f.normalize();
   }

   static Vec3 middle(Mob mob) {
      return mob.position().add(0.0, mob.getBbHeight() * 0.5, 0.0);
   }

   static void sound(Mob mob, SoundEvent sound, float volume, float pitch) {
      mob.level().playSound(null, mob.getX(), mob.getY(), mob.getZ(), sound, SoundSource.HOSTILE, volume, pitch);
   }

   /** Small ones sound high, great ones deep. */
   static float pitch(Mob mob) {
      return Math.clamp(1.5F - 0.2F * Math.max(mob.getBbHeight(), mob.getBbWidth()), 0.55F, 1.4F);
   }

   /** Coloured points along a line, a block apart, seen from afar and on the lowest particle setting. */
   static void line(ServerLevel level, Vec3 from, Vec3 to, int colour) {
      DustParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), 1.4F);
      Vec3 way = to.subtract(from);
      int points = Math.clamp((int)Math.ceil(way.length()), 1, 32);
      for (ServerPlayer player : java.util.List.copyOf(level.players())) {
         if (player.distanceToSqr(to) < 64.0 * 64.0) {
            for (int i = 0; i <= points; i++) {
               Vec3 at = from.add(way.scale(i / (double)points));
               level.sendParticles(player, dust, true, at.x, at.y, at.z, 1, 0.0, 0.0, 0.0, 0.0);
            }
         }
      }
   }
}
