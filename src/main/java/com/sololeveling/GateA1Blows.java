package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** What the soldiers of gate a1 and their Marshal share: lanes on the ground, one-sided sweeps, and riding by hand. */
final class GateA1Blows {
   /** The gate's warnings are the yellow of old straw: orange would drown in its light. */
   static final int STRAW = 0xFFF3B8;

   private GateA1Blows() {
   }

   private static DustParticleOptions dust(int colour, float size) {
      return new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), size);
   }

   private static void send(ServerLevel level, ParticleOptions what, double x, double y, double z) {
      for (ServerPlayer player : java.util.List.copyOf(level.players())) {
         if (player.distanceToSqr(x, y, z) < 64.0 * 64.0) {
            level.sendParticles(player, what, true, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
         }
      }
   }

   /** The edges of a lane on the ground, from a point along a direction of length 1. */
   static void lane(ServerLevel level, double x, double y, double z, double dx, double dz, double length, double half, int colour) {
      DustParticleOptions dust = dust(colour, 1.5F);
      double step = length > 24 ? 1.5 : 0.9, shift = level.random.nextDouble() * step;
      for (double d = shift; d <= length; d += step) {
         for (int side = -1; side <= 1; side += 2) {
            send(level, dust, x + dx * d - dz * half * side, y + 0.2, z + dz * d + dx * half * side);
         }
      }
      for (double s = -half; s <= half; s += 0.6) {
         send(level, dust, x + dx * length - dz * s, y + 0.2, z + dz * length + dx * s);
      }
   }

   /** A thin line through the air. */
   static void line(ServerLevel level, Vec3 from, Vec3 to, int colour, double step) {
      DustParticleOptions dust = dust(colour, 0.7F);
      Vec3 way = to.subtract(from);
      double l = way.length();
      for (double d = level.random.nextDouble() * step; d < l; d += step) {
         Vec3 p = from.add(way.scale(d / l));
         send(level, dust, p.x, p.y, p.z);
      }
   }

   static boolean in(Entity who, double x, double z, double dx, double dz, double length, double half) {
      double rx = who.getX() - x, rz = who.getZ() - z, along = rx * dx + rz * dz, off = Math.abs(rx * dz - rz * dx);
      return along >= -0.4 && along <= length + 0.3 && off <= half + 0.3;
   }

   /** Everyone in a lane once, each by a blow that can be parried. {@code hit} remembers them. Returns how many it landed on. */
   static int run(FloorMob mob, double x, double z, double dx, double dz, double length, double half, float power, double thrown, boolean aside, Wounds.Kind wound, Set<UUID> hit) {
      int landed = 0;
      for (ServerPlayer player : mob.hunters(length + 12.0)) {
         if (hit.contains(player.getUUID()) || Math.abs(player.getY() - mob.getY()) > 3.2 || !in(player, x, z, dx, dz, length, half)) {
            continue;
         }
         hit.add(player.getUUID());
         if (Fight.hurt(player, mob.damageSources().mobAttack(mob), mob.power(power))) {
            landed++;
            if (thrown > 0) {
               double side = (player.getX() - x) * dz - (player.getZ() - z) * dx >= 0 ? 1 : -1;
               if (aside) {
                  Fight.throwBack(player, player.getX() - dz * side - dx * 0.4, player.getZ() + dx * side - dz * 0.4, thrown, 0.38);
               } else {
                  Fight.throwBack(player, player.getX() - dx, player.getZ() - dz, thrown, 0.34);
               }
            }
            if (wound != null) {
               Wounds.add(player, wound, mob, 1);
            }
         }
      }
      return landed;
   }

   /** A swing whose middle is turned to the right of where it looks by so many degrees. */
   static int sweep(FloorMob mob, double reach, float arc, float right, float power, double thrown, double tall, Wounds.Kind wound) {
      int landed = 0;
      for (ServerPlayer player : mob.hunters(reach + 6.0)) {
         if (DeepBoss.flat(mob.getX(), mob.getZ(), player) <= reach + 0.4 && within(mob, player, arc, right) && Math.abs(player.getY() - mob.getY()) < tall
            && Fight.hurt(player, mob.damageSources().mobAttack(mob), mob.power(power))) {
            landed++;
            Fight.throwBack(player, mob.getX(), mob.getZ(), thrown, 0.34);
            if (wound != null) {
               Wounds.add(player, wound, mob, 1);
            }
         }
      }
      return landed;
   }

   static boolean within(FloorMob mob, Entity who, float arc, float right) {
      float to = (float)Math.toDegrees(Mth.atan2(who.getZ() - mob.getZ(), who.getX() - mob.getX())) - 90.0F;
      return Math.abs(Mth.wrapDegrees(to - mob.getYRot() - right)) <= arc / 2.0F;
   }

   /**
    * Old orders: a blow that passes through a soldier of the other army hurts him. The Marshal's army is the red one.
    * {@code hit} keeps one blow from counting twice; null where it is struck in one tick.
    */
   static void cut(FloorMob by, boolean slate, float soldier, float elite, Set<UUID> hit, Predicate<Entity> in) {
      if (by.stage == null) {
         return;
      }
      for (GateA1Soldier other : by.level().getEntitiesOfClass(GateA1Soldier.class, by.getBoundingBox().inflate(34.0, 5.0, 34.0))) {
         if (other != by && other.isAlive() && other.slate() != slate && !other.asleep() && other.act() != DeepBoss.WAKE && in.test(other) && (hit == null || hit.add(other.getUUID()))) {
            by.stage.hurt(other, other.elite() ? elite : soldier);
            Fx.shards((ServerLevel)by.level(), other.getX(), other.getY() + 1.2, other.getZ(), 6, 0.3, 0.25, 0xCFC3A8);
         }
      }
   }

   static Set<UUID> none() {
      return new HashSet<>();
   }

   // ---------------------------------------------------------------- riding by hand

   /** Goes on along where it looks, so many blocks this tick. Whatever pulls it down still does. */
   static void go(FloorMob mob, double speed) {
      double a = Math.toRadians(mob.getYRot());
      mob.getNavigation().stop();
      mob.setDeltaMovement(-Math.sin(a) * speed, Math.min(0.0, mob.getDeltaMovement().y), Math.cos(a) * speed);
      mob.hasImpulse = true;
   }

   static void stand(FloorMob mob) {
      mob.getNavigation().stop();
      mob.setDeltaMovement(0.0, Math.min(0.0, mob.getDeltaMovement().y), 0.0);
   }

   /** Nothing higher than a step stands so many blocks ahead of it, at this turn from where it looks. */
   static boolean free(FloorMob mob, double ahead, float turn) {
      double a = Math.toRadians(mob.getYRot() + turn);
      return mob.level().noBlockCollision(mob, mob.getBoundingBox().deflate(0.15).move(-Math.sin(a) * ahead, 1.7, Math.cos(a) * ahead));
   }

   /** Rides towards a point at this speed, turning no faster than {@code turn} degrees a tick; where the way is blocked it bears off to the open side. */
   static void ride(FloorMob mob, double x, double z, double speed, float turn) {
      mob.face(x, z, turn);
      if (!free(mob, 3.0, 0.0F)) {
         float way = free(mob, 3.5, 50.0F) ? 1.0F : -1.0F, yaw = mob.getYRot() + way * turn * 1.5F;
         mob.setYRot(yaw);
         mob.yBodyRot = yaw;
         mob.setYHeadRot(yaw);
         if (!free(mob, 1.2, 0.0F)) {
            stand(mob);
            return;
         }
         speed *= 0.6;
      }
      go(mob, speed);
   }
}
