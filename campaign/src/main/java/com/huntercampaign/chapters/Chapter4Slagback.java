package com.huntercampaign.chapters;

import com.huntercampaign.Tess;
import com.sololeveling.Fx;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * The Slagback. Shut all round but for the vent between its shoulders, and it looks at one of two at a time: while it looks at
 * Greer its back is the hunter's, while it looks at the hunter it is hers. Below half it brings the roof down on her.
 */
public final class Chapter4Slagback extends Chapter4Slag {
   private static final EntityDataAccessor<Boolean> MINDS = SynchedEntityData.defineId(Chapter4Slagback.class, EntityDataSerializers.BOOLEAN);
   static final int STAMP_AT = 20, CHARGE_AT = 24, REAR_FOR = 46;
   static final float CHARGE_BLOW = 0.24F, WAVE = 0.16F;
   private final ServerBossEvent bar = new ServerBossEvent(Component.literal("The Slagback"), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);
   private int minded, next = 40;
   private float when = 1.0F;
   private double wave = -1.0;
   private boolean waved;
   private Vec3 waveAt = Vec3.ZERO, aim = Vec3.ZERO;
   /** 0: not yet; 1: the roof is coming down; 2: she lies under it; 3: she is up again. */
   int roof;

   public Chapter4Slagback(EntityType<? extends Chapter4Slagback> type, Level level) {
      super(type, level);
   }

   static AttributeSupplier.Builder attributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 110.0).add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.FOLLOW_RANGE, 64.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.STEP_HEIGHT, 1.3)
         .add(Attributes.SAFE_FALL_DISTANCE, 64.0).add(Attributes.ATTACK_DAMAGE, 8.0);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(MINDS, false);
   }

   /** Whether it looks at the hunter (else at Greer). */
   public boolean mindsHunter() {
      return this.entityData.get(MINDS);
   }

   @Override
   public float heat(float partial) {
      float t = this.since(partial);
      return switch (this.act()) {
         case SLEEP -> 0.08F;
         case STAMP -> 0.35F + 0.5F * Mth.clamp(t / STAMP_AT, 0.0F, 1.0F);
         case GLOW -> 0.35F + 0.65F * Mth.clamp(t / CHARGE_AT, 0.0F, 1.0F);
         case CHARGE, REAR -> 1.0F;
         default -> 0.4F;
      };
   }

   @Override
   protected void tick(ServerPlayer one) {
      Chapter4Greer greer = Chapter4Greer.of(one);
      if (one.distanceTo(this) > 40.0) {
         this.bar.removeAllPlayers();
         return;
      }
      if (this.asleep()) {
         if (one.distanceTo(this) < 15.0) {
            this.wake();
            this.sound(SoundEvents.RAVAGER_ROAR, 2.0F, 0.5F);
         }
         return;
      }
      this.bar.addPlayer(one);
      this.bar.setProgress(this.getHealth() / this.getMaxHealth());
      this.waveTick(one);
      int since = this.since();
      boolean alone = greer == null || greer.pinned();
      if (alone && !this.mindsHunter()) {
         this.minds(true, one, null);
      }
      if (this.roof == 0 && this.getHealth() < this.getMaxHealth() * 0.5F && greer != null && (this.act() == WALK || this.act() == TURN)) {
         this.roof = 1;
         this.act(REAR);
         this.sound(SoundEvents.RAVAGER_ROAR, 2.0F, 0.45F);
         return;
      }
      net.minecraft.world.entity.LivingEntity at = this.mindsHunter() || greer == null ? one : greer;
      boolean fast = this.roof == 3;
      double far = this.distanceTo(at);
      switch (this.act()) {
         case RISE -> {
            if (since > 40) {
               this.act(WALK);
            }
         }
         case WALK -> {
            this.minded++;
            this.next--;
            if (this.roof != 2) {
               float lost = this.when - this.getHealth() / this.getMaxHealth();
               if (this.minded > (this.mindsHunter() ? fast ? 110 : 170 : fast ? 170 : 260) || !this.mindsHunter() && lost > 0.13F || this.mindsHunter() && lost > 0.09F) {
                  this.minds(!this.mindsHunter(), one, greer);
                  this.act(TURN);
                  return;
               }
            }
            this.turn(at.position(), fast ? 5.0F : 3.5F);
            if (this.next <= 0 && far < 9.0) {
               this.getNavigation().stop();
               this.next = (this.roof == 2 ? 75 : fast ? 24 : 42) + this.getRandom().nextInt(16);
               this.act(far > 4.5 && this.getRandom().nextInt(3) > 0 ? GLOW : STAMP);
            } else if (far > 4.0) {
               this.getNavigation().moveTo(at, 1.0);
            } else {
               this.getNavigation().stop();
            }
         }
         case TURN -> {
            this.getNavigation().stop();
            this.turn(at.position(), 9.0F);
            if (since > 22) {
               this.act(WALK);
            }
         }
         case STAMP -> {
            if (since < STAMP_AT - 6) {
               this.turn(at.position(), 4.0F);
            }
            if (since == STAMP_AT) {
               this.wave = 2.0;
               this.waved = false;
               this.waveAt = this.position();
               this.sound(SoundEvents.GENERIC_EXPLODE.value(), 0.9F, 0.6F);
               this.crumbs(50, 1.4, true);
            }
            if (since > STAMP_AT + 12) {
               this.act(WALK);
            }
         }
         case GLOW -> {
            if (since < CHARGE_AT - 6) {
               this.turn(at.position(), 8.0F);
               this.aim = at.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
            }
            if (since == CHARGE_AT - 8) {
               this.sound(SoundEvents.RAVAGER_STEP, 1.5F, 0.5F);
               this.sound(SoundEvents.FLINTANDSTEEL_USE, 1.4F, 0.5F);
            }
            if (since >= CHARGE_AT) {
               this.act(CHARGE);
               this.sound(SoundEvents.RAVAGER_ATTACK, 1.5F, 0.6F);
            }
         }
         case CHARGE -> {
            Vec3 by = this.aim.lengthSqr() < 0.01 ? this.getLookAngle() : this.aim.normalize();
            if (since < 12) {
               this.setDeltaMovement(by.x * 0.75, this.getDeltaMovement().y, by.z * 0.75);
               if (!this.struck && one.getBoundingBox().inflate(0.3).intersects(this.getBoundingBox())) {
                  int how = this.strike(one, CHARGE_BLOW);
                  if (how == TAKEN) {
                     one.push(by.x * 0.9, 0.35, by.z * 0.9);
                     one.hurtMarked = true;
                  } else if (how == PARRIED) {
                     this.crumbs(40, 1.0, true);
                     this.setDeltaMovement(Vec3.ZERO);
                     this.began -= 12;
                  }
               }
               if (!this.struck && greer != null && !this.mindsHunter() && this.distanceTo(greer) < 3.0) {
                  this.struck = true;
                  greer.sidestep(by);
               }
            } else {
               this.setDeltaMovement(this.getDeltaMovement().multiply(0.5, 1.0, 0.5));
            }
            if (since > 34) {
               this.act(WALK);
            }
         }
         case REAR -> {
            this.getNavigation().stop();
            if (since == 16 && greer != null) {
               greer.say(one, "c4_fight", "roof");
            }
            if (since > 16 && since < 40 && since % 3 == 0 && greer != null) {
               this.rubble(greer.position(), since % 2 == 0);
            }
            if (since >= REAR_FOR) {
               this.roof = 2;
               if (greer != null) {
                  greer.pin();
               }
               this.minds(true, one, null);
               this.next = 50;
               this.act(WALK);
            }
         }
         default -> this.act(WALK);
      }
   }

   private void rubble(Vec3 over, boolean mid) {
      ServerLevel level = (ServerLevel)this.level();
      BlockPos p = BlockPos.containing(over.x + this.getRandom().nextInt(5) - 2, over.y + 8.0, over.z + this.getRandom().nextInt(5) - 2);
      if (level.getBlockState(p).isAir()) {
         FallingBlockEntity fall = FallingBlockEntity.fall(level, p, (mid ? Blocks.COBBLED_DEEPSLATE : Blocks.DEEPSLATE_BRICKS).defaultBlockState());
         fall.disableDrop();
         fall.setHurtsEntities(0.0F, 0);
         CLEAN.add(fall);
      }
      level.playSound(null, BlockPos.containing(over), SoundEvents.DEEPSLATE_BRICKS_FALL, net.minecraft.sounds.SoundSource.HOSTILE, 1.5F, 0.6F);
   }

   /** What fell and must not stay as a block. */
   private static final java.util.List<FallingBlockEntity> CLEAN = new java.util.ArrayList<>();

   static void clean() {
      CLEAN.removeIf(one -> {
         if (!one.isRemoved() && one.level() instanceof ServerLevel level && !level.getBlockState(BlockPos.containing(one.getX(), one.getY() - 0.9, one.getZ())).isAir()) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, one.getBlockState()), one.getX(), one.getY(), one.getZ(), 24, 0.4, 0.2, 0.4, 0.1);
            one.discard();
         }
         return one.isRemoved();
      });
   }

   /** She is out from under it. */
   void up() {
      this.roof = 3;
      this.when = this.getHealth() / this.getMaxHealth();
      this.minded = 0;
   }

   private void minds(boolean hunter, ServerPlayer one, Chapter4Greer greer) {
      this.entityData.set(MINDS, hunter);
      this.minded = 0;
      this.when = this.getHealth() / this.getMaxHealth();
      // its eyes burn along the ground to whoever it has chosen
      Vec3 from = this.position(), to = hunter || greer == null ? one.position() : greer.position();
      for (double f = 0.15; f <= 1.0; f += 0.05) {
         Vec3 at = from.lerp(to, f);
         ((ServerLevel)this.level()).sendParticles(ParticleTypes.FLAME, at.x, at.y + 0.1, at.z, 2, 0.06, 0.0, 0.06, 0.0);
      }
      this.sound(SoundEvents.RAVAGER_AMBIENT, 1.4F, hunter ? 0.55F : 0.75F);
      if (hunter) {
         Fx.ring((ServerLevel)this.level(), to.x, to.y + 0.1, to.z, 0xFF5A2A);
      }
   }

   private void waveTick(ServerPlayer one) {
      if (this.wave < 0.0) {
         return;
      }
      this.wave += 0.42;
      if (this.wave > 12.0) {
         this.wave = -1.0;
         return;
      }
      ServerLevel level = (ServerLevel)this.level();
      int dots = (int)(this.wave * 5.0);
      for (int i = 0; i < dots; i++) {
         double a = Math.PI * 2.0 * i / dots;
         double x = this.waveAt.x + Math.cos(a) * this.wave, z = this.waveAt.z + Math.sin(a) * this.wave;
         level.sendParticles(i % 3 == 0 ? ParticleTypes.FLAME : i % 3 == 1 ? ParticleTypes.SMALL_FLAME : new BlockParticleOption(ParticleTypes.BLOCK, HOT), x, this.waveAt.y + 0.15, z, 1, 0.05, 0.08, 0.05, 0.0);
      }
      double far = one.position().subtract(this.waveAt).horizontalDistance();
      if (!this.waved && Math.abs(far - this.wave) < 0.55) {
         this.waved = true;
         if (one.getY() < this.waveAt.y + 0.45) {
            strike(this, one, WAVE);
         }
      }
   }

   /** Her blow into the vent, when its back is hers. */
   void stabbed(float much) {
      float left = this.getHealth() - this.getMaxHealth() * much;
      this.setHealth(Math.max(this.getMaxHealth() * 0.02F, left)); // the last blow is the hunter's
      this.level().broadcastDamageEvent(this, this.damageSources().generic());
      this.crumbs(24, 0.8, true);
      this.sound(SoundEvents.DEEPSLATE_BREAK, 1.2F, 0.6F);
   }

   /** From behind and above: into the vent. */
   private boolean open(DamageSource source) {
      if (this.act() == CHARGE && this.since() > 12) {
         return true; // it has run itself fast: two heartbeats
      }
      Vec3 from = source.getSourcePosition();
      if (from == null) {
         return false;
      }
      Vec3 to = from.subtract(this.position()).multiply(1.0, 0.0, 1.0);
      return to.lengthSqr() < 0.01 || to.normalize().dot(Vec3.directionFromRotation(0.0F, this.getYRot())) < 0.2;
   }

   @Override
   protected float counts(DamageSource source) {
      return this.open(source) ? 1.0F : 0.2F;
   }

   @Override
   protected float most(DamageSource source) {
      return source.getEntity() instanceof Tess ? 0.003F : this.open(source) ? 0.016F : 0.005F;
   }

   @Override
   protected float least() {
      return 0.008F;
   }

   @Override
   public void die(DamageSource source) {
      super.die(source);
      this.bar.removeAllPlayers();
      if (!this.level().isClientSide) {
         for (int i = 0; i < 4; i++) {
            this.crumbs(60, 1.6, i % 2 == 0);
         }
         this.sound(SoundEvents.RAVAGER_DEATH, 2.0F, 0.5F);
         this.sound(SoundEvents.DEEPSLATE_BRICKS_BREAK, 2.0F, 0.5F);
      }
   }

   @Override
   protected void tickDeath() {
      if (++this.deathTime >= 12 && !this.level().isClientSide && !this.isRemoved()) {
         this.crumbs(120, 1.8, false);
         this.remove(RemovalReason.KILLED);
      }
   }

   @Override
   public void remove(RemovalReason reason) {
      this.bar.removeAllPlayers();
      super.remove(reason);
   }

   @Override
   protected Component getTypeName() {
      return Component.literal("The Slagback");
   }
}
