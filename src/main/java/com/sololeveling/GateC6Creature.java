package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** What all who keep time on the mountain share: they begin between two beats and strike on the beat. */
public abstract class GateC6Creature extends FloorMob {
   /** Off balance: for its art. */
   public static final int OPEN = 40;
   private int open;
   /** Half a beat, as it was when this blow began. */
   protected int half = GateC6.HALF[0];
   /** A hunter has parried it since it last looked. */
   protected boolean parried;

   GateC6Creature(EntityType<? extends GateC6Creature> type, Level level) {
      super(type, level);
   }

   /** It looks where it was turned, at once: a body that lags behind the head would miss what it swings at. */
   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            GateC6Creature.this.yBodyRot = GateC6Creature.this.getYRot();
            GateC6Creature.this.yHeadRot = GateC6Creature.this.getYRot();
         }
      };
   }

   /** The fight it is in, or null for one that was put down by a command. */
   protected GateC6Fight house() {
      return GateC6Fight.of(this.stage);
   }

   protected boolean may() {
      GateC6Fight house = this.house();
      return this.gap <= 0 && (house == null || house.lifts() && house.turn());
   }

   protected void begin(int act) {
      GateC6Fight house = this.house();
      this.half = house == null ? GateC6.HALF[0] : house.half();
      this.parried = false;
      this.act(act);
   }

   @Override
   protected void parried(ServerPlayer player) {
      super.parried(player);
      this.parried = true;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      boolean answer = false;
      if (!this.level().isClientSide && source.getEntity() instanceof ServerPlayer) {
         GateC6Fight house = this.house();
         answer = house != null && house.off();
         amount *= (this.act() == OPEN ? 1.25F : 1) * (answer ? GateC6.ANSWER : 1);
      }
      boolean done = super.hurt(source, amount);
      if (done && answer) {
         this.house().rings(this.position().add(0, this.getBbHeight() * 0.7, 0), 0);
      }
      return done;
   }

   protected void opened(int ticks) {
      this.parried = false;
      this.open = ticks;
      this.act(OPEN);
      this.sound(SoundEvents.SHIELD_BLOCK, 0.9F, 0.7F);
   }

   /** A gold ring has gone under it. */
   void reels() {
      if (!this.asleep() && this.act() != WAKE) {
         this.opened(34);
         this.setDeltaMovement(0, 0.34, 0);
         this.hasImpulse = true;
      }
   }

   /** One tick of standing open; true while it does. */
   protected boolean standing(int act) {
      if (act != OPEN) {
         return false;
      }
      this.getNavigation().stop();
      if (this.age >= this.open) {
         this.done(14);
      }
      return true;
   }

   protected void turn(ServerPlayer hunter, float speed) {
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), speed);
      }
   }

   /** Light on what is about to strike: for blows with no ring on the floor. */
   protected void glint(ServerLevel level, double up) {
      Vec3 at = this.ahead(0.9);
      Fx.shards(level, at.x, this.getY() + up, at.z, 5, 0.1, 0.12, GateC6Fight.WARN);
      this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 0.9F, 1.5F);
   }

   @Override
   public void die(DamageSource source) {
      super.die(source);
      if (this.level() instanceof ServerLevel level) {
         Fx.shards(level, this.getX(), this.getY() + this.getBbHeight() * 0.5, this.getZ(), 14, 0.4, 0.3, GateC6Fight.GOLD);
         level.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, this.getX(), this.getY() + 0.4, this.getZ(), (int)(12 * this.getBbWidth()), 0.4, 0.3, 0.4, 0.03);
         this.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 1.2F, 1.2F);
      }
   }
}
