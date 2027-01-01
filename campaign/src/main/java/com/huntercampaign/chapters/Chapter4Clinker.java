package com.huntercampaign.chapters;

import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.sololeveling.Fx;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A clinker. Walks up, glows for a second, jumps, and is soft for two seconds after it lands. Cold, hardly anything gets into it. */
public final class Chapter4Clinker extends Chapter4Slag {
   static final int SIGN = 20, SOFT_FOR = 42, CRACKED_FOR = 70;
   static final float BLOW = 0.12F;
   private Vec3 aim = Vec3.ZERO;
   private int wait = 20;

   public Chapter4Clinker(EntityType<? extends Chapter4Clinker> type, Level level) {
      super(type, level);
   }

   static AttributeSupplier.Builder attributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 12.0).add(Attributes.MOVEMENT_SPEED, 0.26).add(Attributes.FOLLOW_RANGE, 48.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.7).add(Attributes.STEP_HEIGHT, 1.1)
         .add(Attributes.SAFE_FALL_DISTANCE, 64.0).add(Attributes.ATTACK_DAMAGE, 4.0);
   }

   @Override
   public float heat(float partial) {
      float t = this.since(partial);
      return switch (this.act()) {
         case SLEEP -> 0.05F;
         case GLOW -> 0.15F + 0.85F * Mth.clamp(t / SIGN, 0.0F, 1.0F);
         case LEAP, CRACKED -> 1.0F;
         case SOFT -> 1.0F - 0.75F * Mth.clamp((t - SOFT_FOR + 14) / 14.0F, 0.0F, 1.0F);
         default -> 0.18F;
      };
   }

   boolean soft() {
      return this.act() == SOFT || this.act() == CRACKED || this.act() == LEAP;
   }

   @Override
   protected void tick(ServerPlayer one) {
      int since = this.since();
      double far = this.distanceTo(one);
      switch (this.act()) {
         case SLEEP -> {
            this.getNavigation().stop();
            boolean soft = one.isCrouching() || one.getDeltaMovement().horizontalDistanceSqr() < 0.0004;
            if (far < (soft ? 1.8 : one.isSprinting() ? 9.0 : 4.5)) {
               this.wake();
            }
         }
         case RISE -> {
            if (since > 18) {
               this.act(WALK);
            }
         }
         case WALK -> {
            this.turn(one.position(), 20.0F);
            if (since > 160 && this.dig(one)) {
               return;
            }
            this.wait--;
            if (far < 6.5 && this.wait <= 0 && this.onGround() && this.getSensing().hasLineOfSight(one) && this.turnToJump()) {
               this.getNavigation().stop();
               this.act(GLOW);
               this.sound(SoundEvents.FURNACE_FIRE_CRACKLE, 1.4F, 0.7F);
            } else if (far > 4.0) {
               this.getNavigation().moveTo(one, far > 12.0 ? 1.35 : 1.0);
            } else {
               this.getNavigation().stop();
            }
         }
         case GLOW -> {
            if (since < SIGN - 5) {
               this.turn(one.position(), 20.0F);
            }
            if (since == SIGN - 6) {
               this.sound(SoundEvents.FLINTANDSTEEL_USE, 1.0F, 0.6F);
               this.aim = one.position();
            }
            if (since >= SIGN) {
               Vec3 to = this.aim.subtract(this.position());
               double flat = Math.min(7.0, to.horizontalDistance() + 0.8);
               Vec3 by = to.multiply(1.0, 0.0, 1.0).normalize();
               // ten ticks in the air: up, over, down
               this.setDeltaMovement(by.x * flat / 10.5, 0.42 + Mth.clamp(to.y * 0.08, 0.0, 0.25), by.z * flat / 10.5);
               this.hasImpulse = true;
               this.act(LEAP);
               this.sound(SoundEvents.BLAZE_SHOOT, 0.5F, 0.6F);
            }
         }
         case LEAP -> {
            if (!this.struck && one.getBoundingBox().inflate(0.35).intersects(this.getBoundingBox())) {
               int how = this.strike(one, BLOW);
               if (how == PARRIED) {
                  this.parried(one);
                  return;
               }
               if (how == TAKEN) {
                  one.setRemainingFireTicks(Math.max(one.getRemainingFireTicks(), 0));
               }
            }
            if (since > 3 && this.onGround() || since > 40) {
               this.land();
            }
         }
         case SOFT, CRACKED -> {
            this.getNavigation().stop();
            if (since % 5 == 0) {
               ((ServerLevel)this.level()).sendParticles(ParticleTypes.SMALL_FLAME, this.getX(), this.getY(0.9), this.getZ(), 2, 0.3, 0.1, 0.3, 0.01);
            }
            if (since > (this.act() == SOFT ? SOFT_FOR : CRACKED_FOR)) {
               this.wait = 15 + this.getRandom().nextInt(25);
               this.act(WALK);
               this.sound(SoundEvents.FIRE_EXTINGUISH, 0.4F, 1.3F);
            }
         }
         default -> this.act(WALK);
      }
   }

   /** It cannot get to the hunter from there: it falls apart and comes up out of the ground near them. */
   private boolean dig(ServerPlayer one) {
      for (int i = 0; i < 24; i++) {
         Vec3 by = Vec3.directionFromRotation(0.0F, this.getRandom().nextInt(360)).scale(4.0 + i % 3);
         for (int h = 2; h >= -3; h--) {
            net.minecraft.core.BlockPos p = net.minecraft.core.BlockPos.containing(one.position().add(by)).offset(0, h, 0);
            Vec3 at = Vec3.atBottomCenterOf(p);
            if (this.level().getBlockState(p.below()).isFaceSturdy(this.level(), p.below(), net.minecraft.core.Direction.UP) && this.level().noCollision(this, this.getBoundingBox().move(at.subtract(this.position())))) {
               this.crumbs(20, 0.4, true);
               this.moveTo(at.x, at.y, at.z, this.getYRot(), 0.0F);
               this.setDeltaMovement(Vec3.ZERO);
               this.act(RISE);
               this.crumbs(20, 0.4, true);
               this.sound(SoundEvents.BASALT_BREAK, 1.3F, 0.5F);
               return true;
            }
         }
      }
      return false;
   }

   /** Not two in the same half second: there is always time to answer one. */
   private boolean turnToJump() {
      return LIVE.stream().noneMatch(other -> other != this && !other.isRemoved() && java.util.Objects.equals(other.hunter, this.hunter) && (other.act() == GLOW && other.since() < 12 || other.act() == LEAP));
   }

   private void land() {
      this.setDeltaMovement(Vec3.ZERO);
      this.act(SOFT);
      this.sound(SoundEvents.BASALT_PLACE, 1.2F, 0.5F);
      this.crumbs(14, 0.4, true);
      if (this.young > 0 && this.hunter() != null) {
         this.young--;
         Chapter4Clinker one = make(Chapter4.CLINKER.get(), this.hunter(), this.position().add(0.0, 1.6, 0.0), this.group, 50, false);
         Vec3 by = Vec3.directionFromRotation(0.0F, this.getYRot() + 180.0F + this.getRandom().nextInt(120) - 60);
         one.setDeltaMovement(by.x * 0.35, 0.35, by.z * 0.35);
      }
   }

   private void parried(ServerPlayer one) {
      Vec3 by = this.position().subtract(one.position()).multiply(1.0, 0.0, 1.0).normalize();
      this.setDeltaMovement(by.x * 0.35, 0.25, by.z * 0.35);
      this.crack(true);
      Chapter4Greer greer = Chapter4Greer.of(one);
      if (greer != null) {
         greer.finish(this); // turned aside: it is hers
      }
   }

   /** Her sabre has found the seam, or a shield has: open and glowing, and the next blow counts three times. */
   void crack(boolean loud) {
      this.getNavigation().stop();
      this.act(CRACKED);
      this.crumbs(20, 0.4, true);
      Fx.ring((ServerLevel)this.level(), this.getX(), this.getY() + 0.1, this.getZ(), 0xFF9A3C);
      if (loud) {
         this.sound(SoundEvents.AMETHYST_BLOCK_BREAK, 1.4F, 0.6F);
      }
   }

   /** Ended by her hand, and the hunter is paid as if it were theirs. */
   void ended(ServerPlayer one) {
      if (this.brood > 0) {
         this.setHealth(Math.max(1.0F, this.getHealth() - this.getMaxHealth() * 0.25F));
         this.crumbs(20, 0.6, true);
         return;
      }
      this.setLastHurtByPlayer(one);
      this.invulnerableTime = 0;
      this.once = 1.0F;
      this.setHealth(1.0F);
      super.hurt(this.damageSources().playerAttack(one), 1000.0F);
   }

   private float once = -1.0F;
   /** A big one, with so many small ones on its back; each time it lands one of them drops off. */
   private int brood, young;

   void brood(int young) {
      this.brood = this.young = young;
      this.getAttribute(Attributes.SCALE).setBaseValue(1.9);
      this.refreshDimensions();
   }

   @Override
   protected float counts(DamageSource source) {
      return switch (this.act()) {
         case CRACKED -> 3.0F;
         case SOFT, LEAP -> 1.0F;
         case GLOW -> 0.6F;
         default -> 0.25F;
      };
   }

   @Override
   protected float most(DamageSource source) {
      return this.once > 0.0F ? this.once : (this.brood > 0 ? 0.3F : 1.0F) * switch (this.act()) {
         case CRACKED -> 1.0F;
         case SOFT, LEAP -> 0.55F;
         default -> 0.1F;
      };
   }

   @Override
   protected float least() {
      return (this.brood > 0 ? 0.3F : 1.0F) * switch (this.act()) {
         case CRACKED -> 0.5F;
         case SOFT, LEAP -> 0.17F;
         default -> 0.0F;
      };
   }

   @Override
   protected void wounded(ServerPlayer one) {
      Story story = Story.of(one);
      if (this.act() == WALK && !story.get("c4.hot").equals("yes")) {
         int tried = story.number("c4.cold") + 1;
         story.set("c4.cold", String.valueOf(tried));
         if (tried == 3) {
            Talk.passing(one, "Tess", "c4_fight", "cold");
         }
      } else if (this.act() == SOFT && !story.get("c4.hot").equals("yes")) {
         story.set("c4.hot", "yes");
         Talk.passing(one, "Tess", "c4_fight", "hot");
      }
   }

   @Override
   public void die(DamageSource source) {
      super.die(source);
      if (!this.level().isClientSide) {
         this.crumbs(50, 0.5, true);
         this.sound(SoundEvents.DEEPSLATE_BRICKS_BREAK, 1.2F, 0.6F);
      }
   }

   @Override
   protected void tickDeath() {
      if (++this.deathTime >= 3 && !this.level().isClientSide && !this.isRemoved()) { // it falls apart, it does not fall over
         this.remove(RemovalReason.KILLED);
      }
   }

   @Override
   protected Component getTypeName() {
      return Component.literal("Clinker");
   }
}
