package com.sololeveling;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Jury: twelve crows and their cloud, one creature. It flies straight at the hunter who was named, through whatever is
 * in the way. If that is the Judge, it takes him. If something shines, it forgets why it came. (d5-crows-assize.md, section 2)
 */
public final class GateD5Jury extends FloorMob {
   /** It flies at the one; it is all over the Judge; it is round a shining thing; it goes home. */
   public static final int AFTER = FIRST, MOBS = FIRST + 1, SHINY = FIRST + 2, HOME = FIRST + 3;
   static final int LASTS = 240;
   private static final double SPEED = 0.235;
   private ServerPlayer named;
   private int flown, pecks, last;
   private Vec3 at = Vec3.ZERO;

   public GateD5Jury(EntityType<? extends GateD5Jury> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.setNoGravity(true);
   }

   @Override
   public String shape() {
      return "jury";
   }

   @Override
   protected int waking() {
      return 12;
   }

   @Override
   protected int dying() {
      return 22;
   }

   void after(ServerPlayer hunter) {
      this.named = hunter;
   }

   ServerPlayer named() {
      return this.named;
   }

   private GateD5.Court court() {
      return this.stage instanceof GateStage gate ? GateD5.of(gate) : null;
   }

   /** Whoever is named has them all round; it is the others who can strike them. */
   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && source.getEntity() != null && source.getEntity() == this.named) {
         amount *= 0.15F;
      }
      return super.hurt(source, amount);
   }

   @Override
   protected boolean canReel() {
      return false;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.PARROT_HURT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.PARROT_IMITATE_PHANTOM;
   }

   @Override
   public float getVoicePitch() {
      return 0.7F;
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      this.noPhysics = true;
      if (this.tickCount % 7 == 0) {
         level.playSound(null, this.getX(), this.getY() + 1, this.getZ(), SoundEvents.PHANTOM_FLAP, SoundSource.HOSTILE, 0.8F, 1.2F);
      }
      if (this.random.nextInt(9) == 0) {
         level.playSound(null, this.getX(), this.getY() + 1, this.getZ(), this.random.nextBoolean() ? SoundEvents.PARROT_IMITATE_VEX : SoundEvents.PARROT_HURT, SoundSource.HOSTILE, 0.9F, 0.55F + 0.3F * this.random.nextFloat());
      }
      if (this.act() == WAKE) {
         this.setDeltaMovement(0, 0.08, 0);
      }
   }

   private void steer(double x, double y, double z, double speed) {
      Vec3 to = new Vec3(x - this.getX(), y - this.getY(), z - this.getZ());
      double far = to.length();
      Vec3 want = far < 0.05 ? Vec3.ZERO : to.scale(Math.min(speed, far) / far);
      this.setDeltaMovement(this.getDeltaMovement().scale(0.45).add(want.scale(0.55)));
      this.hasImpulse = true;
      if (want.horizontalDistanceSqr() > 0.001) {
         this.face(x, z, 20);
      }
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      this.act(AFTER);
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      GateD5.Court court = this.court();
      if (court == null) {
         this.discard();
         return;
      }
      this.flown++;
      switch (act) {
         case AFTER -> {
            ServerPlayer one = this.named;
            if (one == null || !one.isAlive() || one.isSpectator() || one.level() != level || this.flown > LASTS || one.distanceToSqr(this) > 70 * 70) {
               this.act(HOME);
               return;
            }
            Vec3 shine = court.shines(this.position(), 34);
            if (shine != null) {
               this.at = shine;
               court.forget(one);
               this.act(SHINY);
               return;
            }
            this.steer(one.getX(), one.getY() + 0.1, one.getZ(), SPEED);
            GateD5Judge judge = court.judge();
            if (judge != null && this.flown > 14 && Math.hypot(judge.getX() - this.getX(), judge.getZ() - this.getZ()) < 1.9 && Math.abs(judge.getY() - this.getY()) < 3.4 && judge.mobbed(this)) {
               court.forget(one);
               this.act(MOBS);
               return;
            }
            if (this.tickCount - this.last >= 14) {
               for (ServerPlayer near : this.hunters(4)) {
                  if (Math.hypot(near.getX() - this.getX(), near.getZ() - this.getZ()) < 1.7 && Math.abs(near.getY() - this.getY()) < 2.4 && near == one) {
                     this.last = this.tickCount;
                     this.burnt(near, 0.3F);
                     if (++this.pecks % 3 == 0) {
                        Wounds.add(near, Wounds.Kind.BLEED, this, 1);
                     }
                  }
               }
            }
         }
         case MOBS -> {
            GateD5Judge judge = court.judge();
            if (judge == null || this.age > GateD5Judge.BLIND) {
               this.act(HOME);
               return;
            }
            this.steer(judge.getX(), judge.getY() + 1.4, judge.getZ(), 0.6);
         }
         case SHINY -> {
            this.steer(this.at.x, this.at.y - 1.0, this.at.z, 0.42);
            if (this.age > 110) {
               this.act(HOME);
            }
         }
         case HOME -> {
            if (this.age == 1 && this.named != null) {
               court.forget(this.named);
            }
            this.setDeltaMovement(0, 0.1 + this.age * 0.02, 0);
            if (this.age > 16) {
               court.home(this);
               this.discard();
            }
         }
         default -> this.act(HOME);
      }
   }

   @Override
   public void die(DamageSource source) {
      if (!this.level().isClientSide && this.court() != null) {
         this.court().forget(this.named);
         this.court().home(this);
         ((ServerLevel)this.level()).sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 1.2, this.getZ(), 24, 0.9, 0.7, 0.9, 0.05);
      }
      super.die(source);
   }
}
