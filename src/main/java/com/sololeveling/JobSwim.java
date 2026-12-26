package com.sololeveling;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Swimmers (docs/MOB-OVERHAUL.md, section 6; docs/jobs/swim.md): a closing circle, a ram along a drawn lane, and a hunter it catches is
 * dragged down for two seconds. On land they fight on foot, with a warned lunge.
 */
final class JobSwim implements MobJobs.Job {
   private static final int WATER = 0x58E0FF, LAND = 0xFF9A3C;

   @Override
   public int rest(Mob mob) {
      return JobFlyTools.big(mob) ? 140 + mob.getRandom().nextInt(70) : 110 + mob.getRandom().nextInt(60);
   }

   /** In the water, or in a boat on it. */
   private static boolean afloat(ServerPlayer player) {
      return player.isInWater() || boat(player);
   }

   private static boolean boat(ServerPlayer player) {
      return player.getVehicle() instanceof Boat boat && (boat.isInWater() || boat.level().getFluidState(boat.blockPosition().below()).is(net.minecraft.tags.FluidTags.WATER));
   }

   /** What its body aims for: under the keel if they sit in a boat, else level with their middle. */
   private static Vec3 body(Mob mob, ServerPlayer prey) {
      return prey.position().add(0.0, boat(prey) ? -0.4 - mob.getBbHeight() * 0.6 : Math.min(0.0, 0.7 - mob.getBbHeight() * 0.5), 0.0);
   }

   /** Between rams it goes round them instead of hanging in front of them. */
   @Override
   public void roam(Mob mob, ServerPlayer target, ServerLevel level) {
      double far = mob.distanceTo(target);
      if (!mob.isInWater() || !afloat(target) || far > 11.0 || far < 2.0 || !JobFlyTools.ready(mob)) {
         return;
      }
      double turn = mob.getId() % 2 == 0 ? 0.8 : -0.8, r = 4.5 + mob.getBbWidth(), a = Math.atan2(mob.getZ() - target.getZ(), mob.getX() - target.getX()) + turn;
      Vec3 to = new Vec3(target.getX() + Math.cos(a) * r, body(mob, target).y, target.getZ() + Math.sin(a) * r);
      if (JobFlyTools.wet(mob, to) && JobFlyTools.free(mob, to)) {
         mob.getNavigation().moveTo(to.x, to.y, to.z, 1.2);
      }
   }

   @Override
   public MobJobs.Act begin(Mob mob, ServerPlayer target, ServerLevel level) {
      if (!JobFlyTools.ready(mob) || !mob.hasLineOfSight(target)) {
         return null;
      }
      double far = mob.distanceTo(target);
      if (mob.isInWater() && afloat(target)) {
         if (far > 16.0 || !JobFlyTools.way(mob, mob.position(), body(mob, target).lerp(mob.position(), 0.25), true)) {
            return null;
         }
         JobFlyTools.take(mob);
         return new Ram(mob, target, level);
      }
      double half = mob.getBbWidth() * 0.5;
      if (!mob.onGround() || mob.isInWater() || far < 2.0 + half || far > 8.0 + half || Math.abs(target.getY() - mob.getY()) > 2.5) {
         return null;
      }
      Vec3 up = mob.position().add(0.0, 0.7, 0.0);
      if (!JobFlyTools.way(mob, up, new Vec3(target.getX(), up.y, target.getZ()).lerp(up, 0.2), false)) {
         return null;
      }
      JobFlyTools.take(mob);
      return new Lunge(mob, target, level);
   }

   // ---------------------------------------------------------------- in the water

   private static final class Ram implements MobJobs.Act {
      private enum Phase {
         ROUND, WARN, RAM, DRAG, OFF
      }

      private final Mob mob;
      private final ServerPlayer prey;
      private final ServerLevel level;
      private final boolean big;
      private final int circling, warn;
      private final Set<UUID> struck = new HashSet<>();
      private Phase phase = Phase.ROUND;
      private int since;
      private double turn, sunk, left;
      private Vec3 aim, dir = Vec3.ZERO;
      private ServerPlayer caught;
      private boolean let;

      Ram(Mob mob, ServerPlayer prey, ServerLevel level) {
         this.mob = mob;
         this.prey = prey;
         this.level = level;
         this.big = JobFlyTools.big(mob);
         this.circling = this.big ? 44 : 32;
         this.warn = this.big ? 24 : 16;
         this.turn = mob.getRandom().nextBoolean() ? 1.0 : -1.0;
      }

      private void next(Phase phase) {
         this.phase = phase;
         this.since = -1;
      }

      @Override
      public boolean tick(int age) {
         if (age > 260 || !this.mob.isInWater() || !Fight.fair(this.prey) || this.prey.level() != this.level) {
            return false;
         }
         JobFlyTools.quiet(this.mob);
         boolean on = switch (this.phase) {
            case ROUND -> this.round();
            case WARN -> this.warn();
            case RAM -> this.ram();
            case DRAG -> this.drag();
            case OFF -> this.off();
         };
         this.since++;
         return on;
      }

      private void bubbles(int count) {
         Vec3 at = JobFlyTools.middle(this.mob);
         double w = this.mob.getBbWidth() * 0.4;
         this.level.sendParticles(ParticleTypes.BUBBLE, at.x, at.y, at.z, count, w, this.mob.getBbHeight() * 0.3, w, 0.05);
      }

      /** Where the water ends above a place, looked for a few blocks up; what can be seen from a boat or the shore. */
      private double surface(Vec3 at) {
         double y = Math.floor(at.y);
         for (int i = 0; i < 6 && this.level.getFluidState(net.minecraft.core.BlockPos.containing(at.x, y + 1.0, at.z)).is(net.minecraft.tags.FluidTags.WATER); i++) {
            y++;
         }
         return y + 0.95;
      }

      private void fin() {
         Vec3 at = this.mob.position();
         double y = this.surface(at);
         if (y - at.y < 6.0) {
            this.level.sendParticles(ParticleTypes.SPLASH, at.x, y, at.z, 6, 0.2, 0.05, 0.2, 0.1);
         }
      }

      /** A ring round them that closes. */
      private boolean round() {
         if (this.since == 0) {
            this.mob.playAmbientSound();
         }
         if (this.since % 10 == 0) {
            JobFlyTools.sound(this.mob, SoundEvents.DOLPHIN_SWIM, 1.4F, JobFlyTools.pitch(this.mob) * 0.7F);
         }
         Vec3 at = body(this.mob, this.prey), from = this.mob.position();
         double r = this.mob.getBbWidth() * 0.5 + 6.5 - 2.0 * this.since / this.circling, a = Math.atan2(from.z - at.z, from.x - at.x) + this.turn * 0.35;
         Vec3 way = new Vec3(at.x + Math.cos(a) * r, at.y, at.z + Math.sin(a) * r).subtract(from);
         double v = this.big ? 0.34 : 0.42;
         way = way.scale(Math.min(1.0, v / Math.max(way.length(), 0.01)));
         JobFlyTools.face(this.mob, way, 20.0F);
         if (!JobFlyTools.step(this.mob, way, true)) {
            // a bank: round the other way
            this.turn = -this.turn;
         }
         this.bubbles(3);
         if (this.since % 3 == 0) {
            this.fin();
         }
         if (this.since < this.circling) {
            return true;
         }
         if (!afloat(this.prey) || !this.mob.hasLineOfSight(this.prey) || this.mob.distanceTo(this.prey) > 14.0F) {
            return false;
         }
         this.next(Phase.WARN);
         return true;
      }

      private boolean warn() {
         if (this.since <= 3) {
            this.aim = body(this.mob, this.prey);
            Vec3 way = this.aim.subtract(this.mob.position());
            this.dir = way.lengthSqr() < 0.01 ? JobFlyTools.flat(this.mob.getLookAngle()) : way.normalize();
            // on past them, as far as there is water
            double most = way.length() + 4.0, far = 0.0;
            while (far < most) {
               Vec3 at = this.mob.position().add(this.dir.scale(far + 0.5));
               if (!JobFlyTools.free(this.mob, at) || !JobFlyTools.wet(this.mob, at)) {
                  break;
               }
               far += 0.5;
            }
            this.left = far;
            if (this.since == 3 && far < way.length() - 1.5 - this.mob.getBbWidth() * 0.5) {
               return false;
            }
         }
         JobFlyTools.face(this.mob, this.dir, 40.0F);
         JobFlyTools.step(this.mob, this.dir.scale(-0.05), true);
         if (this.since == 0) {
            JobFlyTools.sound(this.mob, SoundEvents.ELDER_GUARDIAN_FLOP, 1.5F, this.big ? 0.6F : 1.0F);
            this.mob.swing(InteractionHand.MAIN_HAND, true);
         }
         if (this.since == this.warn - 8) {
            JobFlyTools.sound(this.mob, SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, 1.5F, JobFlyTools.pitch(this.mob));
         }
         if (this.since >= 3 && this.since % 3 == 0) {
            Vec3 at = JobFlyTools.middle(this.mob), end = at.add(this.dir.scale(this.left)), side = new Vec3(-this.dir.z, 0.0, this.dir.x).scale(this.mob.getBbWidth() * 0.5 + 0.3);
            JobFlyTools.line(this.level, at.add(side), end.add(side), WATER);
            JobFlyTools.line(this.level, at.subtract(side), end.subtract(side), WATER);
            Vec3 mark = this.aim;
            DeepBoss.circle(this.level, mark.x, this.surface(mark) + 0.1, mark.z, 1.0 + this.mob.getBbWidth() * 0.5, WATER, 16);
         }
         this.bubbles(6);
         if (this.since >= this.warn) {
            JobFlyTools.sound(this.mob, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.4F, JobFlyTools.pitch(this.mob));
            this.next(Phase.RAM);
         }
         return true;
      }

      private boolean ram() {
         double v = Math.min(this.left, Math.min(this.big ? 0.8 : 0.95, 0.4 + this.since * 0.15));
         Vec3 way = this.dir.scale(v);
         JobFlyTools.face(this.mob, this.dir, 45.0F);
         boolean on = JobFlyTools.step(this.mob, way, true);
         this.left -= v;
         this.bubbles(10);
         this.fin();
         AABB box = this.mob.getBoundingBox().inflate(0.3, 0.3, 0.3).expandTowards(-way.x, -way.y, -way.z);
         for (ServerPlayer player : List.copyOf(this.level.players())) {
            boolean boat = Fight.fair(player) && boat(player);
            if (!Fight.fair(player) || !(boat ? player.getVehicle().getBoundingBox().minmax(player.getBoundingBox()) : player.getBoundingBox()).intersects(box) || !this.struck.add(player.getUUID())) {
               continue;
            }
            if (!Fight.hurt(player, this.mob.damageSources().mobAttack(this.mob), MobJobs.power(this.mob, this.big ? 1.2F : 0.9F)) || !player.isAlive()) {
               continue;
            }
            JobFlyTools.sound(this.mob, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.4F, 0.7F);
            Wounds.add(player, Wounds.of(this.mob), this.mob, 1);
            if (boat) {
               // out of the boat they go
               player.stopRiding();
            } else if (this.deep() >= 1.5 && player.isInWater() && Holds.can(player) && this.seize(player)) {
               return true;
            }
            Fight.throwBack(player, player.getX() - this.dir.x, player.getZ() - this.dir.z, Fight.blocks(this.mob) * 1.2, 0.4);
         }
         if (!on || this.left <= 0.05 || this.since > 40) {
            this.next(Phase.OFF);
         }
         return true;
      }

      /** How far down there is water for it, three blocks at most. */
      private double deep() {
         double down = 0.0;
         while (down < 3.0) {
            Vec3 at = this.mob.position().add(0.0, -down - 0.5, 0.0);
            if (!JobFlyTools.free(this.mob, at) || !JobFlyTools.wet(this.mob, at)) {
               break;
            }
            down += 0.5;
         }
         return down;
      }

      private boolean seize(ServerPlayer player) {
         if (!Holds.seize(this.mob, player, 40, this.mob.getBbWidth() * 0.5 + 0.4, this.mob.getBbHeight() * 0.3, who -> {
            // let go: up towards the air
            this.let = true;
            who.setDeltaMovement(this.dir.x * 0.3, 0.6, this.dir.z * 0.3);
            who.hurtMarked = true;
         })) {
            return false;
         }
         this.caught = player;
         this.sunk = 0.0;
         JobFlyTools.sound(this.mob, SoundEvents.EVOKER_FANGS_ATTACK, 1.4F, 0.6F);
         this.next(Phase.DRAG);
         return true;
      }

      /** Down with them for two seconds. They always keep a breath, and the pull itself never kills. */
      private boolean drag() {
         if (this.let) {
            this.next(Phase.OFF);
            return true;
         }
         if (Holds.of(this.mob) != this.caught) {
            // a friend struck it, or a skill took them away
            JobFlyTools.sound(this.mob, SoundEvents.DOLPHIN_SPLASH, 1.4F, 0.8F);
            Fx.shards(this.level, this.mob.getX(), this.mob.getY(0.5), this.mob.getZ(), 14, 0.4, 0.2, WATER);
            this.next(Phase.OFF);
            return true;
         }
         float yaw = this.mob.getYRot() + 4.0F;
         this.mob.setYRot(yaw);
         this.mob.yBodyRot = yaw;
         this.mob.setYHeadRot(yaw);
         this.mob.setXRot(Mth.approachDegrees(this.mob.getXRot(), 50.0F, 8.0F));
         if (this.sunk < 3.0 && JobFlyTools.step(this.mob, new Vec3(0.0, -0.12, 0.0), true)) {
            this.sunk += 0.12;
         } else {
            JobFlyTools.step(this.mob, Vec3.ZERO, true);
         }
         this.caught.setAirSupply(Math.max(this.caught.getAirSupply(), 60));
         this.level.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, this.caught.getX(), this.caught.getY() + 1.0, this.caught.getZ(), 6, 0.3, 0.5, 0.3, 0.1);
         if (this.since % 3 == 0) {
            // friends see from above where to strike
            DeepBoss.circle(this.level, this.mob.getX(), this.surface(this.mob.position()) + 0.1, this.mob.getZ(), 1.4, 0xFF5050, 14);
         }
         if (this.since % 10 == 9) {
            JobFlyTools.sound(this.mob, SoundEvents.PLAYER_HURT_DROWN, 1.0F, 0.8F);
            float amount = Math.min(MobJobs.power(this.mob, 0.15F), this.caught.getHealth() - 1.0F);
            if (amount > 0.0F) {
               Fight.hurt(this.caught, Fight.area(this.mob), amount);
            }
         }
         return this.since < 60;
      }

      /** It glides off and away before it comes round again. */
      private boolean off() {
         Vec3 v = JobFlyTools.flat(this.dir).yRot((float)this.turn * 0.5F).scale(0.4 * (1.0 - this.since / 24.0));
         JobFlyTools.face(this.mob, v, 20.0F);
         if (!JobFlyTools.step(this.mob, v, true)) {
            this.dir = this.dir.yRot((float)Math.PI * 0.5F);
         }
         this.bubbles(3);
         return this.since < 18;
      }

      @Override
      public void stop() {
         if (this.caught != null && Holds.of(this.mob) == this.caught) {
            Holds.drop(this.mob);
         }
         JobFlyTools.wake(this.mob);
      }
   }

   // ---------------------------------------------------------------- on land

   private static final class Lunge implements MobJobs.Act {
      private final Mob mob;
      private final ServerPlayer prey;
      private final ServerLevel level;
      private final int warn;
      private final double reach;
      private final Set<UUID> struck = new HashSet<>();
      private Vec3 to, dir = Vec3.ZERO;
      private int landed = -1;

      Lunge(Mob mob, ServerPlayer prey, ServerLevel level) {
         this.mob = mob;
         this.prey = prey;
         this.level = level;
         this.warn = JobFlyTools.big(mob) ? 22 : 15;
         this.reach = mob.getBbWidth() * 0.5 + 1.2;
      }

      @Override
      public boolean tick(int age) {
         if (!Fight.fair(this.prey) || this.prey.level() != this.level) {
            return false;
         }
         JobFlyTools.quiet(this.mob);
         if (age <= 3) {
            Vec3 way = this.prey.position().subtract(this.mob.position());
            this.dir = JobFlyTools.flat(way);
            // it comes down just short of them
            Vec3 at = this.mob.position().add(this.dir.scale(Math.max(1.0, way.horizontalDistance() - this.mob.getBbWidth() * 0.5 - 0.4)));
            double floor = JobFlyTools.floor(this.mob, new Vec3(at.x, Math.max(this.mob.getY(), this.prey.getY()) + 0.8, at.z), 4.5);
            if (Double.isNaN(floor)) {
               return false;
            }
            this.to = new Vec3(at.x, floor, at.z);
            if (!JobFlyTools.free(this.mob, this.to.add(0.0, 0.1, 0.0))) {
               return false;
            }
         }
         if (age < this.warn) {
            JobFlyTools.face(this.mob, this.dir, 40.0F);
            if (age == 0) {
               this.mob.playAmbientSound();
               JobFlyTools.sound(this.mob, SoundEvents.ELDER_GUARDIAN_FLOP, 1.2F, JobFlyTools.pitch(this.mob));
            }
            // it leans back before it goes, never off an edge
            if (age < 8 && !Double.isNaN(JobFlyTools.floor(this.mob, this.mob.position().add(this.dir.scale(-0.8)).add(0.0, 0.3, 0.0), 1.4))) {
               this.mob.setDeltaMovement(this.dir.x * -0.08, this.mob.getDeltaMovement().y, this.dir.z * -0.08);
            }
            if (age % 3 == 0) {
               JobFlyTools.line(this.level, this.mob.position().add(0.0, 0.2, 0.0), this.to.add(0.0, 0.2, 0.0), LAND);
               DeepBoss.circle(this.level, this.to.x, this.to.y + 0.12, this.to.z, this.reach + 0.3, LAND, 16);
               this.level.sendParticles(ParticleTypes.SPLASH, this.mob.getX(), this.mob.getY() + 0.2, this.mob.getZ(), 8, this.mob.getBbWidth() * 0.4, 0.1, this.mob.getBbWidth() * 0.4, 0.1);
            }
            return true;
         }
         if (age == this.warn) {
            JobFlyTools.sound(this.mob, SoundEvents.DOLPHIN_JUMP, 1.4F, JobFlyTools.pitch(this.mob) * 0.8F);
            this.mob.swing(InteractionHand.MAIN_HAND, true);
            Fight.fling(this.mob, this.to, 0.75);
            return true;
         }
         this.mob.fallDistance = 0.0F;
         if (this.landed < 0) {
            this.strike();
            if (age > this.warn + 3 && (this.mob.onGround() || this.mob.isInWater()) || age > this.warn + 30) {
               this.landed = age;
               JobFlyTools.sound(this.mob, SoundEvents.DOLPHIN_SPLASH, 1.2F, JobFlyTools.pitch(this.mob));
               this.level.sendParticles(ParticleTypes.SPLASH, this.mob.getX(), this.mob.getY() + 0.2, this.mob.getZ(), 24, this.reach * 0.5, 0.1, this.reach * 0.5, 0.2);
            }
            return true;
         }
         // it has to find its feet again
         return age < this.landed + 14;
      }

      private void strike() {
         AABB box = this.mob.getBoundingBox().inflate(0.45, 0.3, 0.45);
         for (ServerPlayer player : List.copyOf(this.level.players())) {
            if (!Fight.fair(player) || !player.getBoundingBox().intersects(box) || !this.struck.add(player.getUUID())) {
               continue;
            }
            Fx.slash(this.level, player.getX(), player.getY() + 1.0, player.getZ(), 2, 0.3, LAND);
            if (Fight.hurt(player, this.mob.damageSources().mobAttack(this.mob), MobJobs.power(this.mob, 1.0F))) {
               Fight.throwBack(player, player.getX() - this.dir.x, player.getZ() - this.dir.z, Fight.blocks(this.mob), 0.35);
            }
         }
      }

      @Override
      public void stop() {
         JobFlyTools.wake(this.mob);
      }
   }
}
