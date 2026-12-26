package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;

/** What all who got up in the Salt Saints share. */
public abstract class GateC2Creature extends FloorMob {
   /** Off balance: for its art. */
   public static final int OPEN = 40;
   private int open;
   /** A hunter has parried it since it last looked. */
   protected boolean parried;

   GateC2Creature(EntityType<? extends GateC2Creature> type, Level level) {
      super(type, level);
   }

   /** It looks where it was turned, at once: a body that lags behind the head would miss what it swings at. */
   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            GateC2Creature.this.yBodyRot = GateC2Creature.this.getYRot();
            GateC2Creature.this.yHeadRot = GateC2Creature.this.getYRot();
         }
      };
   }

   /** The fight it is in, or null for one that was put down by a command. */
   protected GateC2Fight house() {
      return GateC2Fight.of(this.stage);
   }

   protected boolean may() {
      GateC2Fight house = this.house();
      return this.gap <= 0 && (house == null || house.turn());
   }

   @Override
   protected void parried(ServerPlayer player) {
      super.parried(player);
      this.parried = true;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && source.getEntity() instanceof ServerPlayer) {
         if (this.act() == OPEN) {
            amount *= 1.25F;
         }
         this.bothered();
      }
      return super.hurt(source, amount);
   }

   /** A hunter has struck it. */
   protected void bothered() {
   }

   protected void opened(int ticks) {
      this.parried = false;
      this.open = ticks;
      this.act(OPEN);
      this.sound(SoundEvents.CALCITE_BREAK, 1.0F, 1.2F);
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
      Fx.shards(level, this.ahead(0.9).x, this.getY() + up, this.ahead(0.9).z, 5, 0.1, 0.12, GateC2Fight.WARN);
      this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 0.9F, 1.7F);
   }

   /** Salt about the feet. */
   static void heavy(ServerPlayer hunter, int ticks, int how) {
      hunter.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, how, false, false, true));
   }

   @Override
   public void die(DamageSource source) {
      super.die(source);
      if (this.level() instanceof ServerLevel level) {
         Fx.shards(level, this.getX(), this.getY() + this.getBbHeight() * 0.5, this.getZ(), 16, 0.4, 0.25, GateC2Fight.DUST);
         this.sound(SoundEvents.DECORATED_POT_SHATTER, 0.9F, 0.7F);
      }
   }
}
