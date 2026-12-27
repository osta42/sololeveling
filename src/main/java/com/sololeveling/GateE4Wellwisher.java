package com.sololeveling;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A Wellwisher (docs/gates/e4-wishing-well.md, section 4): a wish that nobody granted. It throws its coin at you again and again, and will not be spoken to. */
public final class GateE4Wellwisher extends FloorMob {
   public static final int TOSS = FIRST, SEEP = FIRST + 1;
   /** Ticks: the flip, how long the coin is up there, all of it; down, away, up again. */
   public static final int FLIPS = 16, AIR = 26, TOSS_ENDS = 32, DRAINS = 14, STANDS = 34, SEEP_ENDS = 48;
   public static final double RING = 1.6, CLOSE = 3.4;
   private Vec3 to;
   private int wary;

   public GateE4Wellwisher(EntityType<? extends GateE4Wellwisher> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "wellwisher";
   }

   @Override
   protected int waking() {
      return 24;
   }

   @Override
   protected double throwing() {
      return 2.0;
   }

   /** It is water now, and between the coins. */
   private boolean runs() {
      return this.act() == SEEP && this.age >= DRAINS - 2 && this.age < STANDS;
   }

   @Override
   protected boolean untouched(DamageSource source) {
      return super.untouched(source) || this.runs();
   }

   @Override
   protected boolean canReel() {
      return super.canReel() && this.act() != SEEP;
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, 1.2F, 0.7F);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      this.wary--;
      if (!this.asleep() && this.tickCount % 14 == 0) {
         level.sendParticles(ParticleTypes.FALLING_WATER, this.getX(), this.getY() + 1.0, this.getZ(), 1, 0.25, 0.3, 0.25, 0.0);
      }
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      this.face(hunter.getX(), hunter.getZ(), 9.0F);
      if (distance < CLOSE && this.wary <= 0) {
         this.act(SEEP);
         return;
      }
      if (this.tickCount % 12 == 0) {
         double a = Math.atan2(this.getX() - hunter.getX(), this.getZ() - hunter.getZ()) + (this.getId() % 2 == 0 ? 0.18 : -0.18), x = this.stage.x(hunter.getX()) + Math.sin(a) * 8.5, z = this.stage.z(hunter.getZ()) + Math.cos(a) * 8.5, r = Math.hypot(x, z), f = r > 19.0 ? 19.0 / r : 1.0;
         Vec3 at = this.stage.world(x * f, this.stage.y(this.getY()), z * f);
         if (this.distanceToSqr(at) > 4.0) {
            this.getNavigation().moveTo(at.x, at.y, at.z, 0.9);
         }
      }
      if (this.gap <= 0 && distance < 18.0) {
         this.act(TOSS);
      }
   }

   private double floor(double x, double z) {
      int arr = this.stage instanceof GateStage gate ? gate.arrangement : 0;
      return this.stage.world(0, GateE4Well.ground(arr, Math.round(this.stage.x(x)), Math.round(this.stage.z(z))), 0).y;
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      this.getNavigation().stop();
      if (act == TOSS) {
         if (this.age == 1) {
            this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 1.3F);
         }
         if (hunter != null && this.age < FLIPS) {
            this.face(hunter.getX(), hunter.getZ(), 12.0F);
         }
         if (this.age == FLIPS) {
            this.sound(SoundEvents.NOTE_BLOCK_BELL.value(), 1.4F, 1.8F);
            Vec3 at = hunter == null ? this.ahead(6.0) : hunter.position();
            this.lands(new Vec3(at.x, this.floor(at.x, at.z), at.z));
         }
         if (this.age >= TOSS_ENDS) {
            this.done(34 + this.random.nextInt(24));
         }
         return;
      }
      if (this.age == 1) {
         this.to = null;
         this.sound(SoundEvents.PLAYER_SPLASH, 1.2F, 0.7F);
      }
      if (this.age < DRAINS && this.age % 2 == 0) {
         level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 1.2 - this.age * 0.08, this.getZ(), 14, 0.3, 0.3, 0.3, 0.1);
      }
      if (this.age == DRAINS) {
         this.to = this.away(hunter);
      }
      if (this.age > DRAINS && this.age < STANDS && this.to != null) {
         double left = STANDS - this.age;
         Vec3 step = this.to.subtract(this.position()).scale(1.0 / left);
         this.setDeltaMovement(Vec3.ZERO);
         this.setPos(this.getX() + step.x, this.floor(this.getX() + step.x, this.getZ() + step.z), this.getZ() + step.z);
         level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.15, this.getZ(), 8, 0.35, 0.05, 0.35, 0.05);
      }
      if (this.age == STANDS) {
         this.sound(SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 1.4F, 1.0F);
         if (hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 180.0F);
         }
      }
      if (this.age >= SEEP_ENDS) {
         this.wary = 150;
         this.done(16);
      }
   }

   /** Eight blocks off, where there is room: the free side that is nearest to the middle. */
   private Vec3 away(ServerPlayer hunter) {
      double hx = hunter == null ? this.getX() : hunter.getX(), hz = hunter == null ? this.getZ() : hunter.getZ(), best = 1.0E9;
      Vec3 to = this.position();
      for (int i = 0; i < 12; i++) {
         double a = i * Math.PI / 6.0 + this.random.nextDouble() * 0.4, x = hx + Math.sin(a) * 8.0, z = hz + Math.cos(a) * 8.0, r = Math.hypot(this.stage.x(x), this.stage.z(z));
         if (r < 17.0 && r + this.random.nextDouble() * 6.0 < best) {
            best = r;
            to = new Vec3(x, this.floor(x, z), z);
         }
      }
      return to;
   }

   private void lands(Vec3 at) {
      this.stage.prop("ring", this.stage.x(at.x), this.stage.y(at.y), this.stage.z(at.z), 0, (int)Math.round(RING * 10) + AIR * 1000).passing(AIR);
      this.stage.prop("falls", this.stage.x(at.x), this.stage.y(at.y), this.stage.z(at.z), this.random.nextInt(360), AIR).passing(AIR + 24);
      this.stage.after(AIR, () -> {
         if (this.isRemoved() || !(this.level() instanceof ServerLevel level) || this.stage instanceof GateStage gate && gate.won) {
            return;
         }
         level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 0.6F, 1.6F);
         GateE4Fight.spray(level, at.x, at.y, at.z, 24, 0.7, 0.2);
         for (ServerPlayer one : this.hunters(60.0)) {
            if (flat(at.x, at.z, one) <= RING + 0.3 && Math.abs(one.getY() - at.y) < 2.2 && this.burnt(one, 1.0F)) {
               Fight.throwBack(one, at.x, at.z, 2.5, 0.3);
            }
         }
      });
   }

   @Override
   protected int dying() {
      return 30;
   }
}
