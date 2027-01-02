package com.sololeveling;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** What grabbers and throwers share: holding another mod's creature still, turning it, and drawing what is coming. */
final class JobGrabTools {
   private JobGrabTools() {
   }

   static String id(Mob mob) {
      return BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getPath();
   }

   /**
    * Its own mind rests for this tick: no walking, no blows of its own. The game gives the flags back by itself within five
    * ticks, so a creature that is unloaded in the middle of a move is never left standing.
    */
   static void still(Mob mob) {
      mob.getNavigation().stop();
      mob.goalSelector.disableControlFlag(Goal.Flag.MOVE);
      mob.goalSelector.disableControlFlag(Goal.Flag.LOOK);
      mob.goalSelector.disableControlFlag(Goal.Flag.JUMP);
      mob.setSpeed(0.0F);
      mob.setZza(0.0F);
      mob.setXxa(0.0F);
      // creatures with a brain (piglin brutes) have no goals: they wait as after a blow. Those without this memory ignore it
      mob.getBrain().setMemoryWithExpiry(MemoryModuleType.ATTACK_COOLING_DOWN, true, 5L);
   }

   static void free(Mob mob) {
      mob.goalSelector.enableControlFlag(Goal.Flag.MOVE);
      mob.goalSelector.enableControlFlag(Goal.Flag.LOOK);
      mob.goalSelector.enableControlFlag(Goal.Flag.JUMP);
   }

   static float yaw(Mob mob, double x, double z) {
      return (float)Math.toDegrees(Math.atan2(-(x - mob.getX()), z - mob.getZ()));
   }

   /** Body and head together; {@code pitch} 90 looks at its feet. */
   static void turn(Mob mob, float yaw, float pitch) {
      yaw = Mth.wrapDegrees(yaw);
      mob.setYRot(yaw);
      mob.setYBodyRot(yaw);
      mob.setYHeadRot(yaw);
      mob.setXRot(pitch);
   }

   static void face(Mob mob, float yaw, float most, float pitch) {
      turn(mob, Mth.approachDegrees(mob.getYRot(), yaw, most), pitch);
   }

   static float pitch(Mob mob, Vec3 at) {
      Vec3 way = at.subtract(mob.getEyePosition());
      return (float)Mth.clamp(-Math.toDegrees(Math.atan2(way.y, Math.max(0.1, way.horizontalDistance()))), -70.0, 70.0);
   }

   static Vec3 way(float yaw) {
      double a = Math.toRadians(yaw);
      return new Vec3(-Math.sin(a), 0.0, Math.cos(a));
   }

   /** Nothing solid between two points. */
   static boolean clear(Mob mob, Vec3 from, Vec3 to) {
      return mob.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mob)).getType() == HitResult.Type.MISS;
   }

   /** Something to stand on (or water) no more than {@code deep} below, and no lava. */
   static boolean ground(ServerLevel level, double x, double y, double z, int deep) {
      BlockPos at = BlockPos.containing(x, y + 0.5, z);
      for (int i = 0; i <= deep; i++) {
         BlockPos pos = at.below(i);
         if (!level.isLoaded(pos) || level.getFluidState(pos).is(FluidTags.LAVA)) {
            return false;
         }
         if (level.getFluidState(pos).is(FluidTags.WATER) || !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) {
            return true;
         }
      }
      return false;
   }

   static void line(ServerLevel level, Vec3 from, Vec3 to, int colour, float size, double step) {
      DustParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), size);
      double long_ = from.distanceTo(to);
      int n = Math.max(1, (int)Math.ceil(long_ / step));
      for (ServerPlayer player : java.util.List.copyOf(level.players())) {
         if (player.distanceToSqr(from) < 64.0 * 64.0) {
            for (int i = 0; i <= n; i++) {
               Vec3 p = from.lerp(to, i / (double)n);
               level.sendParticles(player, dust, true, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
            }
         }
      }
   }

   static void sound(Mob mob, SoundEvent sound, float volume, float pitch) {
      mob.level().playSound(null, mob.getX(), mob.getY() + mob.getBbHeight() * 0.6, mob.getZ(), sound, SoundSource.HOSTILE, volume, pitch);
   }

   /** Big ones sound deep. */
   static float voice(Mob mob) {
      return Mth.clamp(1.45F - mob.getBbHeight() * 0.22F, 0.6F, 1.4F);
   }
}
