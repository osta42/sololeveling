package com.sololeveling;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** What leapers, chargers and burrowers share: letting a creature's own mind rest, looking for room and ground, dust and sounds. */
final class JobLeapTools {
   private static final Goal.Flag[] BODY = {Goal.Flag.MOVE, Goal.Flag.JUMP, Goal.Flag.LOOK};

   private JobLeapTools() {
   }

   /** Whether it can begin a move at all: on its own feet, whole, seen, and not in some move of its own through the ground. */
   static boolean ready(Mob mob) {
      return !mob.isPassenger() && !mob.isLeashed() && !mob.noPhysics && !mob.isInvulnerable() && !mob.isSleeping() && !SpawnRise.rising(mob) && Holds.of(mob) == null;
   }

   /** Its own mind keeps still for this tick. The game switches it on again by itself within five ticks, whatever happens to the move. */
   static void quiet(Mob mob) {
      mob.getNavigation().stop();
      for (Goal.Flag flag : BODY) {
         mob.goalSelector.disableControlFlag(flag);
      }
      mob.setSpeed(0.0F);
      mob.setXxa(0.0F);
      mob.setJumping(false);
   }

   static void wake(Mob mob) {
      for (Goal.Flag flag : BODY) {
         mob.goalSelector.enableControlFlag(flag);
      }
   }

   static void face(Mob mob, double x, double z) {
      if (x * x + z * z < 1.0E-4) {
         return;
      }
      float yaw = (float)(Mth.atan2(z, x) * Mth.RAD_TO_DEG) - 90.0F;
      mob.setYRot(yaw);
      mob.yBodyRot = yaw;
      mob.setYHeadRot(yaw);
   }

   static void push(Mob mob, double x, double y, double z) {
      mob.setDeltaMovement(x, y, z);
      mob.hasImpulse = true;
   }

   /** Whether its body fits there, counting blocks only. */
   static boolean free(Mob mob, double x, double y, double z) {
      return mob.level().isLoaded(BlockPos.containing(x, y, z))
         && !mob.level().getBlockCollisions(mob, mob.getDimensions(mob.getPose()).makeBoundingBox(x, y, z).deflate(0.02)).iterator().hasNext();
   }

   /** Nothing solid between two points. */
   static boolean sees(Mob mob, Vec3 from, Vec3 to) {
      return mob.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mob)).getType() == HitResult.Type.MISS;
   }

   /** The height of the first floor below open air, looked for from {@code up} above to {@code down} below; NaN if there is none. */
   static double ground(ServerLevel level, double x, double y, double z, double up, double down, boolean fluids) {
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      boolean open = false;
      for (int at = Mth.floor(y + up); at >= Mth.floor(y - down); at--) {
         pos.set(Mth.floor(x), at, Mth.floor(z));
         if (!level.isLoaded(pos)) {
            return Double.NaN;
         }
         VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
         FluidState fluid = level.getFluidState(pos);
         if (!shape.isEmpty()) {
            if (open) {
               return at + shape.max(net.minecraft.core.Direction.Axis.Y);
            }
         } else if (!fluid.isEmpty()) {
            if (open && fluids) {
               return at + fluid.getHeight(level, pos);
            }
            if (fluid.is(FluidTags.LAVA)) {
               return Double.NaN;
            }
            open = true;
         } else {
            open = true;
         }
      }
      return Double.NaN;
   }

   /** Dust of whatever the floor there is made of. */
   static void dust(ServerLevel level, double x, double y, double z, int count, double spread, double speed) {
      BlockPos below = BlockPos.containing(x, y - 0.2, z);
      BlockState state = level.getBlockState(below);
      if (state.getFluidState().is(FluidTags.LAVA)) {
         level.sendParticles(ParticleTypes.LAVA, x, y + 0.1, z, Math.max(1, count / 4), spread, 0.1, spread, speed);
      } else if (!state.getFluidState().isEmpty()) {
         level.sendParticles(ParticleTypes.SPLASH, x, y + 0.1, z, count, spread, 0.1, spread, speed);
      } else if (!state.isAir()) {
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), x, y + 0.1, z, count, spread, 0.1, spread, speed);
      }
   }

   static void stepSound(ServerLevel level, double x, double y, double z, float volume, float pitch) {
      BlockPos below = BlockPos.containing(x, y - 0.2, z);
      BlockState state = level.getBlockState(below);
      if (!state.isAir()) {
         level.playSound(null, x, y, z, state.getSoundType(level, below, null).getBreakSound(), SoundSource.HOSTILE, volume, pitch);
      }
   }

   static void sound(Mob mob, SoundEvent sound, float volume, float pitch) {
      mob.level().playSound(null, mob.getX(), mob.getY(), mob.getZ(), sound, SoundSource.HOSTILE, volume, pitch);
   }

   /** Small ones sound high, great ones deep. */
   static float pitch(Mob mob) {
      return Math.clamp(1.5F - 0.22F * Math.max(mob.getBbHeight(), mob.getBbWidth()), 0.55F, 1.4F);
   }

   /** One coloured point, seen from afar and on the lowest particle setting. */
   static void dot(ServerLevel level, double x, double y, double z, int colour) {
      DustParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), 1.5F);
      for (ServerPlayer player : java.util.List.copyOf(level.players())) {
         if (player.distanceToSqr(x, y, z) < 64.0 * 64.0) {
            level.sendParticles(player, dust, true, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
         }
      }
   }

   /** The warning of an area: its edge, and fainter the splash round it. */
   static void warn(ServerLevel level, Vec3 at, double radius, int colour, int age) {
      if (age % 3 == 0) {
         DeepBoss.circle(level, at.x, at.y + 0.12, at.z, radius, colour, 10 + (int)(radius * 7));
      }
      if (age % 6 == 0) {
         DeepBoss.circle(level, at.x, at.y + 0.12, at.z, radius + Fight.SPLASH, 0x806040, 8 + (int)(radius * 4));
      }
   }

   /** {@link Fight#burst}, and whoever stood in the inner half and was hurt gets the creature's wound. */
   static void burst(Mob mob, ServerLevel level, Vec3 at, double radius, float amount, double blocks) {
      java.util.Map<ServerPlayer, Float> inner = new java.util.HashMap<>();
      for (ServerPlayer player : java.util.List.copyOf(level.players())) {
         if (Fight.fair(player) && Math.hypot(player.getX() - at.x, player.getZ() - at.z) <= radius * 0.5 && Math.abs(player.getY() - at.y) < 3.5) {
            inner.put(player, player.getHealth() + player.getAbsorptionAmount());
         }
      }
      Fight.burst(mob, at.x, at.y, at.z, radius, amount, blocks);
      inner.forEach((player, before) -> {
         if (player.isAlive() && player.getHealth() + player.getAbsorptionAmount() < before) {
            Wounds.add(player, Wounds.of(mob), mob, 1);
         }
      });
      Fx.ring(level, at.x, at.y + 0.2, at.z, 0xD8C8A0);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12;
         dust(level, at.x + Math.cos(a) * radius * 0.7, at.y, at.z + Math.sin(a) * radius * 0.7, 6, 0.3, 0.15);
      }
   }
}
