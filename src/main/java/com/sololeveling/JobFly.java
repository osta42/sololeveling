package com.sololeveling;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Flyers (docs/MOB-OVERHAUL.md, section 6; docs/jobs/fly.md): up to a side they did not come from last time, a warned dive along a drawn
 * line, and away upwards. Small ones rake through and may come twice; great ones come down like a stone and beat the air out.
 */
final class JobFly implements MobJobs.Job {
   private static final int SMALL = 0xFFE07A, GREAT = 0xFF8A3C;
   /** The side of its hunter each one dived from last, as an angle. */
   private static final Map<Mob, Double> SIDE = new WeakHashMap<>();
   /** Half seconds it has hung within reach. */
   private static final Map<Mob, Integer> NEAR = new WeakHashMap<>();

   @Override
   public int rest(Mob mob) {
      return JobFlyTools.big(mob) ? 150 + mob.getRandom().nextInt(70) : 90 + mob.getRandom().nextInt(60);
   }

   private static boolean flying(Mob mob) {
      return mob instanceof FlyingMob || mob.isNoGravity();
   }

   /** Never hangs within reach: after a second and a half there it throws itself up and back. */
   @Override
   public void roam(Mob mob, ServerPlayer target, ServerLevel level) {
      if (!JobFlyTools.ready(mob) || mob.onGround() || !flying(mob) || mob.distanceTo(target) > 3.5 + mob.getBbWidth() * 0.5) {
         NEAR.remove(mob);
         return;
      }
      if (NEAR.merge(mob, 1, Integer::sum) < 3) {
         return;
      }
      Vec3 away = JobFlyTools.flat(mob.position().subtract(target.position()));
      for (double turn : new double[] {0.0, 0.9, -0.9, 1.7, -1.7}) {
         Vec3 out = away.yRot((float)turn);
         if (JobFlyTools.way(mob, mob.position(), mob.position().add(out.x * 4.0, 2.5, out.z * 4.0), false)) {
            NEAR.remove(mob);
            mob.setDeltaMovement(out.x * 0.5, 0.32, out.z * 0.5);
            mob.hasImpulse = true;
            JobFlyTools.sound(mob, JobFlyTools.big(mob) ? SoundEvents.ENDER_DRAGON_FLAP : SoundEvents.PHANTOM_FLAP, 1.0F, JobFlyTools.pitch(mob));
            level.sendParticles(ParticleTypes.CLOUD, mob.getX(), mob.getY(), mob.getZ(), 5, mob.getBbWidth() * 0.4, 0.1, mob.getBbWidth() * 0.4, 0.03);
            return;
         }
      }
   }

   @Override
   public MobJobs.Act begin(Mob mob, ServerPlayer target, ServerLevel level) {
      boolean big = JobFlyTools.big(mob);
      if (!JobFlyTools.ready(mob) || target.isUnderWater() || mob.isInWater() || mob.distanceTo(target) > (big ? 30.0F : 20.0F) || !mob.hasLineOfSight(target)) {
         return null;
      }
      Vec3 perch = perch(mob, target, big);
      if (perch == null) {
         return null;
      }
      JobFlyTools.take(mob);
      return new Dive(mob, target, level, perch, big);
   }

   /** A place to dive from: well round from the last side, with a clear way there and down to the hunter. Null in too narrow a place. */
   private static Vec3 perch(Mob mob, ServerPlayer prey, boolean big) {
      double now = Math.atan2(mob.getZ() - prey.getZ(), mob.getX() - prey.getX()), last = SIDE.getOrDefault(mob, now);
      double turn = mob.getRandom().nextBoolean() ? 1.0 : -1.0, far = (big ? 9.0 : 6.5) + mob.getBbWidth() * 0.5;
      for (double share : new double[] {1.0, 0.65}) {
         for (double round : new double[] {1.9, -1.9, 2.8, 1.2, -1.2}) {
            double a = last + turn * round + (mob.getRandom().nextDouble() - 0.5) * 0.4;
            for (double up : big ? new double[] {7.0, 4.0} : new double[] {5.0, 2.5}) {
               Vec3 at = prey.position().add(Math.cos(a) * far * share, up, Math.sin(a) * far * share);
               if (JobFlyTools.free(mob, at) && JobFlyTools.sees(mob, at.add(0.0, mob.getBbHeight() * 0.5, 0.0), prey.getEyePosition()) && JobFlyTools.way(mob, mob.position(), at, false)
                  && JobFlyTools.way(mob, at, prey.position().add(0.0, 0.6, 0.0).lerp(at, 0.25), false)) {
                  return at;
               }
            }
         }
      }
      return null;
   }

   private static final class Dive implements MobJobs.Act {
      private enum Phase {
         GO, WARN, DOWN, THROUGH, AWAY
      }

      private final Mob mob;
      private final ServerPlayer prey;
      private final ServerLevel level;
      private final boolean big;
      private final double radius;
      private final int warn, colour;
      private final Set<UUID> struck = new HashSet<>();
      private Phase phase = Phase.GO;
      private int since, dives;
      private Vec3 perch, aim, spot, dir = Vec3.ZERO;
      private double left;

      Dive(Mob mob, ServerPlayer prey, ServerLevel level, Vec3 perch, boolean big) {
         this.mob = mob;
         this.prey = prey;
         this.level = level;
         this.perch = perch;
         this.big = big;
         this.radius = 1.6 + mob.getBbWidth() * 0.45;
         this.warn = big ? 26 : 17;
         this.colour = big ? GREAT : SMALL;
      }

      private void next(Phase phase) {
         this.phase = phase;
         this.since = -1;
      }

      @Override
      public boolean tick(int age) {
         if (age > 300 || !Fight.fair(this.prey) || this.prey.level() != this.level) {
            return false;
         }
         JobFlyTools.quiet(this.mob);
         boolean on = switch (this.phase) {
            case GO -> this.go();
            case WARN -> this.warn();
            case DOWN -> this.down();
            case THROUGH -> this.through();
            case AWAY -> this.away();
         };
         this.since++;
         return on;
      }

      private void flap(int every) {
         if (this.since % every == 0) {
            JobFlyTools.sound(this.mob, this.big ? SoundEvents.ENDER_DRAGON_FLAP : SoundEvents.PHANTOM_FLAP, this.big ? 1.2F : 0.8F, JobFlyTools.pitch(this.mob));
         }
      }

      /** Round to the other side, in a bow. */
      private boolean go() {
         Vec3 way = this.perch.subtract(this.mob.position());
         double far = way.length(), v = this.big ? 0.5 : 0.65;
         this.flap(this.big ? 12 : 8);
         if (far < 0.8) {
            return this.lookOut();
         }
         JobFlyTools.face(this.mob, way, this.big ? 12.0F : 24.0F);
         if (!JobFlyTools.step(this.mob, way.scale(Math.min(1.0, v * Math.min(1.0, 0.3 + this.since * 0.12) / far)), false) || this.since > 70) {
            // stopped on the way: from here, if here will do
            return this.mob.getY() > this.prey.getY() + 1.5 && this.mob.distanceTo(this.prey) > 4.0F + this.mob.getBbWidth() * 0.5F && this.lookOut();
         }
         return true;
      }

      private boolean lookOut() {
         if (this.mob.distanceTo(this.prey) > 24.0F || !this.mob.hasLineOfSight(this.prey)) {
            return false;
         }
         this.next(Phase.WARN);
         return true;
      }

      /** It hangs and draws back; after the first moments the line stays where it is drawn. */
      private boolean warn() {
         if (this.since <= 4) {
            double low = this.big ? 0.3 : Math.max(0.15, 0.9 - this.mob.getBbHeight() * 0.5);
            this.aim = this.prey.position().add(0.0, low, 0.0);
            double floor = JobFlyTools.floor(this.mob, this.prey.position().add(0.0, 0.5, 0.0), 5.0);
            this.spot = Double.isNaN(floor) ? this.prey.position() : new Vec3(this.prey.getX(), floor, this.prey.getZ());
            if (this.big && this.prey.getY() - this.spot.y < 3.0) {
               this.aim = this.spot.add(0.0, low, 0.0);
            } else if (this.big) {
               // high in the air themselves: it strikes there
               this.spot = this.prey.position();
            }
            this.dir = this.aim.subtract(this.mob.position()).normalize();
         }
         JobFlyTools.face(this.mob, this.dir, 30.0F);
         JobFlyTools.step(this.mob, new Vec3(-this.dir.x * 0.05, 0.03, -this.dir.z * 0.05), false);
         if (this.since == 0) {
            this.mob.playAmbientSound();
            this.mob.swing(InteractionHand.MAIN_HAND, true);
            JobFlyTools.sound(this.mob, this.big ? SoundEvents.ENDER_DRAGON_GROWL : SoundEvents.PHANTOM_AMBIENT, this.big ? 0.9F : 1.2F, this.big ? 1.4F : JobFlyTools.pitch(this.mob));
            this.charging(true);
         }
         this.flap(this.big ? 9 : 6);
         if (this.since >= 4 && this.since % 3 == 1) {
            Vec3 half = new Vec3(0.0, this.mob.getBbHeight() * 0.5, 0.0), end = this.aim.add(half);
            JobFlyTools.line(this.level, JobFlyTools.middle(this.mob), end, this.colour);
            DeepBoss.circle(this.level, this.spot.x, this.spot.y + 0.12, this.spot.z, this.big ? this.radius : 0.9, this.colour, this.big ? 12 + (int)(this.radius * 7) : 12);
            if (this.big) {
               DeepBoss.circle(this.level, this.spot.x, this.spot.y + 0.12, this.spot.z, this.radius + Fight.SPLASH, 0x806040, 18);
            } else {
               // it goes on past them
               JobFlyTools.line(this.level, end, end.add(JobFlyTools.flat(this.dir).scale(3.0)), this.colour);
            }
         }
         if (this.since >= this.warn) {
            Vec3 way = this.aim.subtract(this.mob.position());
            this.left = way.length();
            this.dir = way.normalize();
            this.struck.clear();
            this.dives++;
            SIDE.put(this.mob, Math.atan2(-this.dir.z, -this.dir.x));
            JobFlyTools.sound(this.mob, SoundEvents.PHANTOM_SWOOP, 1.6F, this.big ? 0.6F : JobFlyTools.pitch(this.mob));
            this.next(Phase.DOWN);
         }
         return true;
      }

      private boolean down() {
         double v = Math.min(this.left, Math.min(this.big ? 0.8 : 1.05, 0.35 + this.since * (this.big ? 0.07 : 0.16)));
         JobFlyTools.face(this.mob, this.dir, 45.0F);
         boolean on = JobFlyTools.step(this.mob, this.dir.scale(v), false);
         this.left -= v;
         Vec3 at = JobFlyTools.middle(this.mob);
         if (this.big) {
            this.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 4, this.mob.getBbWidth() * 0.4, 0.3, this.mob.getBbWidth() * 0.4, 0.01);
         } else {
            Fx.motes(this.level, at.x, at.y, at.z, 2, 0.15, 0.01, this.colour);
            this.strike(this.dir.scale(v));
         }
         if (on && this.left > 0.05 && this.since < 60) {
            return true;
         }
         if (this.big) {
            // a wall or a roof in between: nothing lands where it was drawn
            if (this.mob.position().distanceTo(this.aim) < 2.0) {
               this.land();
            }
            this.next(Phase.AWAY);
         } else {
            this.next(on ? Phase.THROUGH : Phase.AWAY);
         }
         return true;
      }

      private void land() {
         JobFlyTools.sound(this.mob, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.4F, 0.7F);
         JobFlyTools.sound(this.mob, SoundEvents.ENDER_DRAGON_FLAP, 1.6F, 0.6F);
         Fx.ring(this.level, this.spot.x, this.spot.y + 0.2, this.spot.z, this.colour);
         this.level.sendParticles(ParticleTypes.POOF, this.spot.x, this.spot.y + 0.3, this.spot.z, 30, this.radius * 0.5, 0.2, this.radius * 0.5, 0.12);
         float before = this.prey.getHealth() + this.prey.getAbsorptionAmount();
         Fight.burst(this.mob, this.spot.x, this.spot.y, this.spot.z, this.radius, MobJobs.power(this.mob, 1.3F), Fight.blocks(this.mob) * 1.2);
         if (this.prey.isAlive() && this.prey.getHealth() + this.prey.getAbsorptionAmount() < before) {
            this.struck.add(this.prey.getUUID());
            Wounds.add(this.prey, Wounds.of(this.mob), this.mob, 1);
         }
      }

      private void strike(Vec3 way) {
         AABB box = this.mob.getBoundingBox().inflate(0.3, 0.25, 0.3).expandTowards(-way.x, -way.y, -way.z);
         for (ServerPlayer player : List.copyOf(this.level.players())) {
            if (!Fight.fair(player) || !player.getBoundingBox().intersects(box) || !this.struck.add(player.getUUID())) {
               continue;
            }
            this.mob.swing(InteractionHand.MAIN_HAND, true);
            Fx.slash(this.level, player.getX(), player.getY() + 1.0, player.getZ(), 2, 0.3, this.colour);
            if (Fight.hurt(player, this.mob.damageSources().mobAttack(this.mob), MobJobs.power(this.mob, 0.9F))) {
               Vec3 on = JobFlyTools.flat(this.dir);
               Fight.throwBack(player, player.getX() - on.x, player.getZ() - on.z, Fight.blocks(this.mob), 0.35);
               Wounds.add(player, Wounds.of(this.mob), this.mob, 1);
            }
         }
      }

      /** Low over the ground, through where the hunter stood. */
      private boolean through() {
         Vec3 v = JobFlyTools.flat(this.dir).scale(0.9);
         JobFlyTools.face(this.mob, v, 45.0F);
         boolean on = JobFlyTools.step(this.mob, v, false);
         this.strike(v);
         if (!on || this.since >= 3) {
            this.next(Phase.AWAY);
         }
         return true;
      }

      /** Up and off to one side, out of reach. */
      private boolean away() {
         if (this.since == 0) {
            this.charging(false);
            if (this.big) {
               JobFlyTools.take(this.mob);
            }
         }
         // great ones stay down for a moment: that is when to hit them
         if (this.big && this.since < 10) {
            JobFlyTools.step(this.mob, Vec3.ZERO, false);
            return true;
         }
         this.flap(this.big ? 8 : 6);
         Vec3 out = JobFlyTools.flat(this.dir).yRot((this.mob.getId() + this.dives) % 2 == 0 ? 0.6F : -0.6F);
         double v = this.big ? 0.42 : 0.55, high = this.mob.getY() - this.prey.getY();
         Vec3 way = new Vec3(out.x * v, high < (this.big ? 8.0 : 5.5) ? v * 0.7 : 0.0, out.z * v);
         JobFlyTools.face(this.mob, way, 20.0F);
         if (!JobFlyTools.step(this.mob, way, false)) {
            // a wall: straight up, or back over their heads
            this.dir = this.dir.yRot((float)Math.PI * 0.5F);
            JobFlyTools.step(this.mob, new Vec3(0.0, v * 0.6, 0.0), false);
         }
         if (this.since < (this.big ? 34 : 14)) {
            return true;
         }
         // a small one that caught nobody, or is badly hurt, comes again from another side
         if (!this.big && this.dives < 2 && (this.struck.isEmpty() || this.mob.getHealth() < this.mob.getMaxHealth() * 0.5F)) {
            Vec3 next = JobFly.perch(this.mob, this.prey, false);
            if (next != null) {
               this.perch = next;
               this.next(Phase.GO);
               return true;
            }
         }
         return false;
      }

      /** The two of the game's own that can show it. */
      private void charging(boolean on) {
         if (this.mob instanceof Vex vex) {
            vex.setIsCharging(on);
         } else if (this.mob instanceof Ghast ghast) {
            ghast.setCharging(on);
         }
      }

      @Override
      public void stop() {
         this.charging(false);
         JobFlyTools.wake(this.mob);
         this.mob.fallDistance = 0.0F;
         if (this.mob.isAlive() && !flying(this.mob) && !this.mob.onGround()) {
            // one that does not really fly comes down unhurt
            this.mob.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, false, false));
         }
      }
   }
}
