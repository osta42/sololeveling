package com.sololeveling;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/**
 * Leapers and climbers (docs/MOB-OVERHAUL.md, section 6; docs/jobs/leap.md): up a wall and down on a hunter, or straight at one,
 * over gaps too. The place is marked before it springs. All of it is speed given tick by tick: nothing stays behind if it is broken off.
 */
final class JobLeap implements MobJobs.Job {
   private static final int RED = 0xE04838;

   @Override
   public int rest(Mob mob) {
      return 70 + mob.getRandom().nextInt(60);
   }

   @Override
   public MobJobs.Act begin(Mob mob, ServerPlayer target, ServerLevel level) {
      if (!JobLeapTools.ready(mob) || mob.isInWater() || mob.isInLava() || !mob.onGround() && !mob.horizontalCollision) {
         return null;
      }
      double far = Math.hypot(target.getX() - mob.getX(), target.getZ() - mob.getZ()), above = target.getY() - mob.getY();
      if (above > 2.5 && far < 14.0 || above > -3.0 && far > 2.0 && far < 11.0 && mob.getRandom().nextFloat() < 0.45F) {
         Wall wall = wall(mob, target, above > 2.5 ? Math.min(above + 1.5, 14.0) : 4.0 + mob.getRandom().nextDouble() * 2.0);
         if (wall != null) {
            return new Leap(mob, target, level, wall);
         }
      }
      if (far > 2.5 && far < reach(mob) && above < 5.0 && mob.hasLineOfSight(target)) {
         Way way = way(mob, target, level);
         return way == null ? null : new Leap(mob, target, level, null);
      }
      return null;
   }

   private static double reach(Mob mob) {
      return 9.0 + Math.min(mob.getBbWidth(), 2.0F) * 2.0;
   }

   // ---------------------------------------------------------------- where

   /** A wall to go up: where its foot is, which way it stands and how far up to climb. */
   private record Wall(Vec3 foot, Direction side, double top) {
   }

   private static Wall wall(Mob mob, ServerPlayer target, double want) {
      Wall best = null;
      double least = Double.MAX_VALUE;
      for (Direction side : Direction.Plane.HORIZONTAL) {
         double y = mob.getY();
         Vec3 foot = null;
         double gone = 0.0;
         for (double s = 0.0; s <= 6.0; s += 0.5) {
            double x = mob.getX() + side.getStepX() * s, z = mob.getZ() + side.getStepZ() * s;
            if (!JobLeapTools.free(mob, x, y + 0.05, z)) {
               break;
            }
            if (s > 0.0 && Double.isNaN(JobLeapTools.ground((ServerLevel)mob.level(), x, y, z, 0.6, 1.2, false))) {
               foot = null;
               break;
            }
            foot = new Vec3(x, y, z);
            gone = s;
         }
         if (foot == null || gone >= 6.0) {
            continue;
         }
         double top = 0.0;
         for (double h = 0.5; h <= want; h += 0.5) {
            if (!JobLeapTools.free(mob, foot.x, y + h, foot.z)) {
               break;
            }
            top = h;
            if (JobLeapTools.free(mob, foot.x + side.getStepX() * 0.6, y + h, foot.z + side.getStepZ() * 0.6)) {
               // over the edge
               break;
            }
         }
         double score = Math.hypot(foot.x - target.getX(), foot.z - target.getZ()) + gone * 0.5;
         if (top >= 2.5 && score < least && score < 15.0 && JobLeapTools.sees(mob, foot.add(0.0, top + mob.getEyeHeight(), 0.0), target.getEyePosition())) {
            least = score;
            best = new Wall(foot, side, top);
         }
      }
      return best;
   }

   /** A leap: from here to there, this high above the straight line, in this many ticks. */
   private record Way(Vec3 from, Vec3 to, double high, int ticks) {
      Vec3 at(double tick) {
         double u = Math.clamp(tick / this.ticks, 0.0, 1.0);
         return this.from.lerp(this.to, u).add(0.0, 4.0 * this.high * u * (1.0 - u), 0.0);
      }
   }

   private static Way way(Mob mob, ServerPlayer target, ServerLevel level) {
      Vec3 lead = target.getKnownMovement().multiply(5.0, 0.0, 5.0);
      if (lead.length() > 2.5) {
         lead = lead.normalize().scale(2.5);
      }
      Vec3 from = mob.position(), here = target.position(), back = new Vec3(from.x - here.x, 0.0, from.z - here.z);
      back = back.lengthSqr() < 0.01 ? Vec3.ZERO : back.normalize();
      for (Vec3 want : new Vec3[] {here.add(lead), here, here.add(back), here.add(back.scale(2.0))}) {
         double y = JobLeapTools.ground(level, want.x, want.y, want.z, 0.6, 4.0, false);
         if (Double.isNaN(y)) {
            continue;
         }
         // a wide one comes down on a step beside the hunter if it must
         for (double lift = 0.0; lift <= 1.0; lift += 0.5) {
            Vec3 to = new Vec3(want.x, y + lift, want.z);
            double far = Math.hypot(to.x - from.x, to.z - from.z);
            if (far > reach(mob) + 3.0 || !JobLeapTools.free(mob, to.x, to.y + 0.05, to.z) || !JobLeapTools.sees(mob, mob.getEyePosition(), to.add(0.0, 1.0, 0.0))) {
               continue;
            }
            double high = to.y < from.y - 2.0 ? 0.8 : Math.clamp(1.2 + far * 0.16, 1.2, 3.5);
            for (double share : new double[] {1.0, 0.5, 0.2}) {
               Way way = new Way(from, to, high * share, Math.clamp((int)(8 + far * 0.9), 10, 22));
               if (clear(mob, way)) {
                  return way;
               }
            }
         }
      }
      return null;
   }

   private static boolean clear(Mob mob, Way way) {
      for (int i = 1; i < 8; i++) {
         Vec3 at = way.at(way.ticks * i / 8.0);
         if (!JobLeapTools.free(mob, at.x, at.y + 0.05, at.z)) {
            return false;
         }
      }
      return true;
   }

   // ---------------------------------------------------------------- the move

   private static final class Leap implements MobJobs.Act {
      private enum Phase {
         RUN, CLIMB, AIM, FLY, LAND
      }

      private final Mob mob;
      private final ServerPlayer prey;
      private final ServerLevel level;
      private final Wall wall;
      private final double radius;
      private final int warning;
      private Phase phase;
      private int since, stuck;
      private double lastY;
      private Way way;

      Leap(Mob mob, ServerPlayer prey, ServerLevel level, Wall wall) {
         this.mob = mob;
         this.prey = prey;
         this.level = level;
         this.wall = wall;
         this.radius = Math.clamp(1.2 + mob.getBbWidth() * 0.75, 1.4, 4.5);
         this.warning = mob.getBbWidth() > 1.3F ? 20 : 14;
         this.phase = wall == null ? Phase.AIM : Phase.RUN;
      }

      private void next(Phase phase) {
         this.phase = phase;
         this.since = -1;
         this.stuck = 0;
      }

      @Override
      public boolean tick(int age) {
         if (!Fight.fair(this.prey) || this.prey.level() != this.level || age > 260) {
            return false;
         }
         JobLeapTools.quiet(this.mob);
         this.mob.fallDistance = 0.0F;
         boolean on = switch (this.phase) {
            case RUN -> this.run();
            case CLIMB -> this.climb();
            case AIM -> this.aim();
            case FLY -> this.fly();
            case LAND -> {
               this.hold();
               yield this.since < 8;
            }
         };
         this.since++;
         return on;
      }

      private void hold() {
         JobLeapTools.push(this.mob, 0.0, Math.min(0.0, this.mob.getDeltaMovement().y), 0.0);
      }

      private boolean run() {
         double x = this.wall.foot.x - this.mob.getX(), z = this.wall.foot.z - this.mob.getZ(), far = Math.hypot(x, z);
         if (far < 0.35 || this.mob.horizontalCollision && far < 0.8) {
            this.lastY = this.mob.getY();
            this.mob.playAmbientSound();
            this.next(Phase.CLIMB);
            return true;
         }
         double v = Math.min(0.32, far);
         JobLeapTools.face(this.mob, x, z);
         JobLeapTools.push(this.mob, x / far * v, this.mob.getDeltaMovement().y, z / far * v);
         return this.since < 40;
      }

      private boolean climb() {
         double left = this.wall.foot.y + this.wall.top - this.mob.getY();
         Direction side = this.wall.side;
         JobLeapTools.face(this.mob, side.getStepX(), side.getStepZ());
         if (left < 0.1) {
            this.next(Phase.AIM);
            this.cling();
            return true;
         }
         this.stuck = this.since > 0 && this.mob.getY() - this.lastY < 0.05 ? this.stuck + 1 : 0;
         this.lastY = this.mob.getY();
         JobLeapTools.push(this.mob, (this.wall.foot.x - this.mob.getX()) * 0.3, Math.min(0.28, left), (this.wall.foot.z - this.mob.getZ()) * 0.3);
         if (this.since % 4 == 0) {
            // the wall it holds on to
            double reach = this.mob.getBbWidth() * 0.5 + 0.4;
            double x = this.mob.getX() + side.getStepX() * reach, z = this.mob.getZ() + side.getStepZ() * reach, y = this.mob.getY() + 0.4;
            JobLeapTools.dust(this.level, x, y, z, 4, 0.2, 0.05);
            JobLeapTools.stepSound(this.level, x, y, z, 0.5F, 1.3F);
         }
         return this.stuck < 8 && this.since < 70;
      }

      private void cling() {
         JobLeapTools.push(this.mob, (this.wall.foot.x - this.mob.getX()) * 0.3, 0.0, (this.wall.foot.z - this.mob.getZ()) * 0.3);
      }

      private boolean aim() {
         if (this.wall == null) {
            this.hold();
         } else {
            this.cling();
         }
         JobLeapTools.face(this.mob, this.prey.getX() - this.mob.getX(), this.prey.getZ() - this.mob.getZ());
         if (this.way == null) {
            this.way = way(this.mob, this.prey, this.level);
            if (this.way == null) {
               // nobody to be reached from up here: it lets go
               return this.stuck++ < 25;
            }
            this.since = 0;
            this.mob.playAmbientSound();
            JobLeapTools.sound(this.mob, SoundEvents.CROSSBOW_LOADING_START.value(), 1.0F, JobLeapTools.pitch(this.mob) * 0.8F);
         }
         JobLeapTools.warn(this.level, this.way.to, this.radius, RED, this.since);
         if (this.since % 4 == 0) {
            JobLeapTools.dust(this.level, this.way.to.x, this.way.to.y, this.way.to.z, 3, this.radius * 0.4, 0.05);
            if (this.wall == null) {
               JobLeapTools.dust(this.level, this.mob.getX(), this.mob.getY(), this.mob.getZ(), 5, this.mob.getBbWidth() * 0.4, 0.05);
            }
         }
         if (this.since >= this.warning) {
            this.way = new Way(this.mob.position(), this.way.to, this.way.high, this.way.ticks);
            this.mob.swing(InteractionHand.MAIN_HAND);
            JobLeapTools.sound(this.mob, SoundEvents.GOAT_LONG_JUMP, 1.4F, JobLeapTools.pitch(this.mob));
            this.next(Phase.FLY);
            this.steer(1);
         }
         return true;
      }

      private void steer(int tick) {
         Vec3 v = this.way.at(tick).subtract(this.mob.position());
         // never faster than it was sent, if something held it up
         if (v.length() > 2.0) {
            v = v.normalize().scale(2.0);
         }
         JobLeapTools.push(this.mob, v.x, v.y, v.z);
      }

      private boolean fly() {
         int tick = this.since + 1;
         JobLeapTools.face(this.mob, this.way.to.x - this.way.from.x, this.way.to.z - this.way.from.z);
         JobLeapTools.warn(this.level, this.way.to, this.radius, RED, tick);
         this.stuck = this.mob.horizontalCollision ? this.stuck + 1 : 0;
         if (tick >= this.way.ticks || this.stuck > 3 || tick > this.way.ticks * 0.7 && this.mob.onGround()) {
            this.land();
            this.next(Phase.LAND);
            return true;
         }
         this.steer(tick + 1);
         return true;
      }

      private void land() {
         this.hold();
         Vec3 at = this.mob.position();
         if (Math.hypot(at.x - this.way.to.x, at.z - this.way.to.z) > 1.5 || Math.abs(at.y - this.way.to.y) > 2.0) {
            // something was in the way: only what was marked is ever hit
            return;
         }
         this.mob.swing(InteractionHand.MAIN_HAND);
         boolean big = this.mob.getBbWidth() > 1.3F;
         JobLeapTools.sound(this.mob, big ? SoundEvents.MACE_SMASH_GROUND_HEAVY : SoundEvents.MACE_SMASH_GROUND, big ? 1.4F : 0.9F, JobLeapTools.pitch(this.mob));
         JobLeapTools.burst(this.mob, this.level, this.way.to, this.radius, MobJobs.power(this.mob, big ? 1.3F : this.mob.getBbWidth() < 0.8F ? 0.7F : 1.0F), Fight.blocks(this.mob));
      }

      @Override
      public void stop() {
         JobLeapTools.wake(this.mob);
         this.mob.fallDistance = 0.0F;
         if (this.phase == Phase.FLY || this.phase == Phase.CLIMB) {
            // broken off in the air: straight down from there
            JobLeapTools.push(this.mob, 0.0, Math.min(0.0, this.mob.getDeltaMovement().y), 0.0);
         }
      }
   }
}
