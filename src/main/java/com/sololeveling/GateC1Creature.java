package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;

/** What all creatures of the Moth Observatory share: what is pale goes to the light. */
public abstract class GateC1Creature extends FloorMob {
   /** Off balance, and lost in the light: for its art. */
   public static final int OPEN = 40, GAZE = 41;
   private int open;
   private GateC1Glass seen;
   /** A hunter has parried it since it last looked. */
   protected boolean parried;

   GateC1Creature(EntityType<? extends GateC1Creature> type, Level level) {
      super(type, level);
   }

   /** It looks where it was turned, at once: a body that lags behind the head would miss what it swings at. */
   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            GateC1Creature.this.yBodyRot = GateC1Creature.this.getYRot();
            GateC1Creature.this.yHeadRot = GateC1Creature.this.getYRot();
         }
      };
   }

   /** The fight it is in, or null for one that was put down by a command. */
   protected GateC1Fight house() {
      return GateC1Fight.of(this.stage);
   }

   protected boolean may() {
      GateC1Fight house = this.house();
      return this.gap <= 0 && (house == null || house.turn());
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      GateC1Fight house = this.house();
      if (house == null || this.asleep() || !this.isAlive() || this.act() == WAKE) {
         return;
      }
      if (this.seen != null && !this.seen.shines()) {
         this.seen = null;
      }
      if (this.seen == null && this.gazes()) {
         GateC1Glass lit = house.lit(this);
         if (lit != null) {
            this.seen = lit;
            this.clearFloor();
            this.act(GAZE);
            this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.7F, 1.4F);
         }
      }
   }

   /** Whether light stops it where it stands. */
   protected boolean gazes() {
      return true;
   }

   @Override
   protected void parried(ServerPlayer player) {
      super.parried(player);
      this.parried = true;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && source.getEntity() instanceof ServerPlayer) {
         amount *= this.takes(source);
      }
      return super.hurt(source, amount);
   }

   /** How much of a hunter's blow gets through. */
   protected float takes(DamageSource source) {
      return this.act() == GAZE ? 1.25F : 1.0F;
   }

   protected void opened(int ticks) {
      this.parried = false;
      this.open = ticks;
      this.act(OPEN);
   }

   /** One tick of standing open, or of staring; true while it does. */
   protected boolean standing(int act) {
      if (act != OPEN && act != GAZE) {
         return false;
      }
      this.getNavigation().stop();
      if (act == GAZE && this.seen != null) {
         this.face(this.stage.world(this.seen.x, 0, 0).x, this.stage.world(0, 0, this.seen.z).z, 12);
      }
      if (act == GAZE ? this.age >= 60 || this.seen == null || this.age > 10 && !this.seen.over(this) : this.age >= this.open) {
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
      Fx.shards(level, this.ahead(0.9).x, this.getY() + up, this.ahead(0.9).z, 5, 0.1, 0.12, GateC1Fight.WHITE);
      this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 0.9F, 1.8F);
   }
}
