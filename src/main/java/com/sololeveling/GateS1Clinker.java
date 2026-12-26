package com.sololeveling;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A louse of coal. It nips; when it is half gone or has been heated it rolls up beside a hunter and bursts, unless it is knocked away first. */
public final class GateS1Clinker extends GateS1Thing {
   public static final int NIP = FIRST, FLARE = FIRST + 1, FLUNG = FIRST + 2;
   private boolean burst;

   public GateS1Clinker(EntityType<? extends GateS1Clinker> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "clinker";
   }

   @Override
   protected int dying() {
      return 20;
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.isAlive() && !this.asleep() && this.tickCount % 5 == 0 && this.gate() != null) {
         if (GateS1Hammer.of(this.gate()).eat(this)) {
            // it has run over a rivet that still glowed
            this.stoke(160);
         }
      }
      if (!this.asleep() && this.tickCount % 9 == 0 && this.walkAnimation.speed() > 0.2F) {
         this.sound(SoundEvents.CORAL_BLOCK_STEP, 0.5F, 1.8F);
      }
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      boolean ripe = this.stoked() || this.getHealth() < this.getMaxHealth() * 0.5F;
      // it likes to be where the hunter does not look
      Vec3 look = hunter.getLookAngle(), way = this.position().subtract(hunter.position()).normalize();
      if (!ripe && distance > 3.0 && distance < 8.0 && look.dot(way) > 0.4 || !this.turnFree()) {
         this.round(hunter, 4.5, 1.1);
      } else {
         this.stalk(hunter, 1.5, 1.15);
      }
      if (this.gap <= 0 && distance < 2.2 && Math.abs(hunter.getY() - this.getY()) < 1.5 && this.turnFree()) {
         this.act(ripe ? FLARE : NIP);
      }
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      if (act == NIP) {
         if (hunter != null && this.age < 8) {
            this.face(hunter.getX(), hunter.getZ(), 20.0F);
         }
         if (this.age % 3 == 1 && this.age < 12) {
            this.sound(SoundEvents.CORAL_BLOCK_STEP, 0.8F, 2.0F);
         }
         if (this.age == 12) {
            this.lunge(0.35, 0.1);
            this.cut(2.0, 80.0F, 0.5F, 2.0, null);
         }
         if (this.age >= 20) {
            this.done(40);
         }
      } else if (act == FLARE) {
         if (this.age == 1) {
            this.sound(SoundEvents.CREEPER_PRIMED, 1.2F, 1.4F);
         }
         if (this.age % 3 == 1) {
            circle(level, this.getX(), this.getY() + 0.15, this.getZ(), 2.4, PALE, 18);
         }
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.4, 1.0, 0.4));
         if (this.age >= 24) {
            this.flare(level);
         }
      } else if (act == FLUNG) {
         if (this.age > 4 && (this.onGround() || this.horizontalCollision) || this.age > 30) {
            this.flare(level);
         }
      } else {
         this.done(20);
      }
   }

   private void flare(ServerLevel level) {
      if (this.burst) {
         return;
      }
      this.burst = true;
      slam(this, this.getX(), this.getY(), this.getZ(), 2.4, this.power(1.0F), 5.0, Wounds.Kind.BURN);
      this.sound(SoundEvents.GENERIC_EXPLODE.value(), 1.0F, 1.5F);
      level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.5, this.getZ(), 14, 0.5, 0.3, 0.5, 0.2);
      Fx.shards(level, this.getX(), this.getY() + 0.5, this.getZ(), 24, 0.5, 0.45, 0xFFB050);
      for (GateS1Thing other : level.getEntitiesOfClass(GateS1Thing.class, this.getBoundingBox().inflate(3.0), m -> m != this && m.isAlive() && !m.asleep())) {
         other.pay(0.15F);
      }
      this.perish();
   }

   /** Rolled up it cannot be broken, only sent away: six blocks from whoever strikes it. */
   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && this.act() == FLARE && source.getEntity() != null) {
         Vec3 from = source.getEntity().position(), away = this.position().subtract(from).multiply(1, 0, 1);
         away = away.lengthSqr() < 0.01 ? this.ahead(-1).subtract(this.position()) : away.normalize();
         this.act(FLUNG);
         Fight.fling(this, this.position().add(away.scale(6.0)), 0.6);
         this.sound(SoundEvents.CORAL_BLOCK_STEP, 1.4F, 0.8F);
         return false;
      }
      return this.act() != FLUNG && super.hurt(source, amount);
   }

   @Override
   protected void parried(ServerPlayer player) {
      if (this.act() == NIP) {
         // on its back
         this.open(40, false);
      }
   }
}
