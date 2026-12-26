package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** What all who came up out of the Mirror Lake share. */
public abstract class GateB3Creature extends FloorMob {
   /** Off balance: for its art. */
   public static final int OPEN = 40;
   /** Flag: it walks under the water, feet up. */
   public static final int UNDER = 0;
   private int open;
   /** A hunter has parried it since it last looked. */
   protected boolean parried;

   GateB3Creature(EntityType<? extends GateB3Creature> type, Level level) {
      super(type, level);
   }

   /** It looks where it was turned, at once: a body that lags behind the head would miss what it swings at. */
   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            GateB3Creature.this.yBodyRot = GateB3Creature.this.getYRot();
            GateB3Creature.this.yHeadRot = GateB3Creature.this.getYRot();
         }
      };
   }

   /** The fight it is in, or null for one that was put down by a command. */
   protected GateB3Fight house() {
      return GateB3Fight.of(this.stage);
   }

   protected boolean may() {
      GateB3Fight house = this.house();
      return this.gap <= 0 && (house == null || house.turn());
   }

   @Override
   protected void parried(ServerPlayer player) {
      super.parried(player);
      this.parried = true;
   }

   /** Through the water nothing can be struck. */
   @Override
   protected boolean untouched(DamageSource source) {
      return this.flag(UNDER) || super.untouched(source);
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
      this.sound(SoundEvents.PLAYER_SPLASH, 0.8F, 1.2F);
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
      Fx.shards(level, at.x, this.getY() + up, at.z, 5, 0.1, 0.12, GateB3Fight.WARN);
      this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 0.9F, 1.7F);
   }

   @Override
   public void die(DamageSource source) {
      super.die(source);
      if (this.level() instanceof ServerLevel level) {
         // it goes back to being water
         Fx.shards(level, this.getX(), this.getY() + this.getBbHeight() * 0.5, this.getZ(), 16, 0.4, 0.25, GateB3Fight.FOAM);
         level.sendParticles(net.minecraft.core.particles.ParticleTypes.SPLASH, this.getX(), this.getY() + 0.4, this.getZ(), 40, 0.4, 0.4, 0.4, 0.1);
         this.sound(SoundEvents.PLAYER_SPLASH, 0.9F, 0.8F);
      }
   }
}
