package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** What all who drive the herd, or are of it, share. */
public abstract class GateC4Creature extends FloorMob {
   /** Off balance: for its art. */
   public static final int OPEN = 40;
   private int open;
   /** A hunter has parried it since it last looked. */
   protected boolean parried;

   GateC4Creature(EntityType<? extends GateC4Creature> type, Level level) {
      super(type, level);
   }

   /** It looks where it was turned, at once: a body that lags behind the head would miss what it swings at. */
   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            GateC4Creature.this.yBodyRot = GateC4Creature.this.getYRot();
            GateC4Creature.this.yHeadRot = GateC4Creature.this.getYRot();
         }
      };
   }

   /** The fight it is in, or null for one that was put down by a command. */
   protected GateC4Fight house() {
      return GateC4Fight.of(this.stage);
   }

   protected boolean may() {
      GateC4Fight house = this.house();
      return this.gap <= 0 && (house == null || house.turn());
   }

   @Override
   protected void parried(ServerPlayer player) {
      super.parried(player);
      this.parried = true;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && this.act() == OPEN && source.getEntity() instanceof ServerPlayer) {
         amount *= 1.25F;
      }
      return super.hurt(source, amount);
   }

   protected void opened(int ticks) {
      this.parried = false;
      this.open = ticks;
      this.act(OPEN);
      this.sound(SoundEvents.SHIELD_BLOCK, 0.9F, 0.7F);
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
      Fx.shards(level, at.x, this.getY() + up, at.z, 5, 0.1, 0.12, GateC4Fight.WARN);
      this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 0.9F, 1.5F);
   }

   @Override
   public void die(DamageSource source) {
      super.die(source);
      if (this.level() instanceof ServerLevel level) {
         // what is left of it is weather, and goes up
         Fx.shards(level, this.getX(), this.getY() + this.getBbHeight() * 0.5, this.getZ(), 14, 0.4, 0.3, GateC4Fight.SPARK);
         level.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, this.getX(), this.getY() + this.getBbHeight() * 0.5, this.getZ(), (int)(14 * this.getBbWidth()), 0.4, 0.4, 0.4, 0.05);
         this.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, 0.4F, 1.8F);
      }
   }
}
