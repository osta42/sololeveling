package com.sololeveling;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The half of the garrison whose turn it is to be the enemy: the Ladderman, the Pavisier, the Pitchman. */
public final class GateC3Men {
   private GateC3Men() {
   }

   /** What all three share: they look where they were turned, take turns, and stand open once parried. */
   public abstract static class Man extends FloorMob {
      public static final int OPEN = 40;
      private int open;
      protected boolean parried;

      Man(EntityType<? extends Man> type, Level level) {
         super(type, level);
      }

      @Override
      protected BodyRotationControl createBodyControl() {
         return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
               Man.this.yBodyRot = Man.this.getYRot();
               Man.this.yHeadRot = Man.this.getYRot();
            }
         };
      }

      protected boolean may() {
         GateC3Siege siege = GateC3Siege.of(this.stage);
         return this.gap <= 0 && (siege == null || siege.turn());
      }

      @Override
      protected void parried(ServerPlayer player) {
         super.parried(player);
         this.parried = true;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), 1.2F, 0.8F);
      }

      protected float takes(DamageSource source) {
         return 1.0F;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         return super.hurt(source, !this.level().isClientSide && source.getEntity() instanceof ServerPlayer ? amount * this.takes(source) : amount);
      }

      protected void opened(int ticks) {
         this.parried = false;
         this.open = ticks;
         this.act(OPEN);
      }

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

      protected void glint(ServerLevel level, double up) {
         Fx.shards(level, this.ahead(0.9).x, this.getY() + up, this.ahead(0.9).z, 5, 0.1, 0.12, GateC3Siege.WHITE);
         this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 0.9F, 1.8F);
      }

      /** Goes round a hunter at this distance, one way or the other. */
      protected void round(ServerPlayer hunter, double far, double speed) {
         if (this.tickCount % 12 == 0 || this.getNavigation().isDone()) {
            double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()) + (this.getId() % 2 == 0 ? 0.6 : -0.6);
            this.getNavigation().moveTo(hunter.getX() + Math.cos(a) * far, hunter.getY(), hunter.getZ() + Math.sin(a) * far, speed);
         }
      }

      /** Whether there is ground to stand on there, and room. */
      protected boolean ground(Vec3 at) {
         net.minecraft.core.BlockPos p = net.minecraft.core.BlockPos.containing(at);
         Level level = this.level();
         return !level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty() && level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty();
      }
   }

   // ---------------------------------------------------------------- the Ladderman

   /** He has a ladder and no other weapon, and needs none. */
   public static final class Ladderman extends Man {
      public static final int FELL = FIRST, VAULT = FIRST + 1;
      private Vec3 land = Vec3.ZERO;
      private long vault;

      public Ladderman(EntityType<? extends Ladderman> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "ladderman";
      }

      @Override
      public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
         return false;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gap <= 0 && Math.abs(hunter.getY() - this.getY()) < 1.5) {
            if (distance > 2.2 && distance < 6 && level.getGameTime() > this.vault) {
               Vec3 over = hunter.position().add(hunter.position().subtract(this.position()).multiply(1, 0, 1).normalize().scale(2.6));
               if (this.ground(over) && this.may()) {
                  this.vault = level.getGameTime() + 130;
                  this.land = over;
                  this.act(VAULT);
                  return;
               }
            }
            if (distance < 4.6 && this.may()) {
               this.act(FELL);
               return;
            }
         }
         if (this.gap > 12 && distance < 7) {
            this.round(hunter, 5.2, 1.0);
            this.turn(hunter, 12);
         } else {
            this.stalk(hunter, 3.6, 1.0);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         if (this.age == 1) {
            this.parried = false;
         }
         ServerPlayer hunter = this.nearest();
         if (act == FELL) {
            if (this.age < 11) {
               this.turn(hunter, 16);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.LADDER_STEP, 1.4F, 0.6F);
            }
            if (this.age == 11 || this.age == 14) {
               GateC3Siege.lane(level, this.position(), this.getYRot(), 5.6, 0.7, GateC3Siege.ICE);
            }
            if (this.age == 12) {
               this.glint(level, 2.4);
            }
            if (this.age == 18) {
               this.sound(SoundEvents.LADDER_BREAK, 1.6F, 0.6F);
               double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
               for (ServerPlayer one : this.hunters(8)) {
                  double px = one.getX() - this.getX(), pz = one.getZ() - this.getZ(), along = px * dx + pz * dz, across = Math.abs(px * dz - pz * dx);
                  if (along > 0 && along < 5.8 && across < 1.0 && Math.abs(one.getY() - this.getY()) < 2 && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.0F))) {
                     Fight.throwBack(one, this.getX(), this.getZ(), 1.5, 0.25);
                  }
               }
               Vec3 end = this.ahead(5);
               Fx.shards(level, end.x, end.y + 0.3, end.z, 10, 0.5, 0.25, 0x9A8A70);
            }
            if (this.parried) {
               this.opened(30);
            } else if (this.age >= 46) {
               this.done(28);
            }
         } else if (act == VAULT) {
            if (this.age == 1) {
               this.sound(SoundEvents.LADDER_PLACE, 1.4F, 0.7F);
            }
            if (this.age <= 16) {
               this.face(this.land.x, this.land.z, 20);
               if (this.age % 4 == 1) {
                  circle(level, this.land.x, this.land.y + 0.15, this.land.z, 1.8, GateC3Siege.ICE, 16);
               }
            }
            if (this.age == 16) {
               Fight.fling(this, this.land, 0.55);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.7F);
            }
            if (this.age > 20 && this.age < 44 && this.onGround()) {
               this.age = 44;
               for (ServerPlayer one : this.hunters(4)) {
                  if (flat(this.getX(), this.getZ(), one) < 2.3 && Math.abs(one.getY() - this.getY()) < 2 && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.8F))) {
                     Fight.throwBack(one, this.getX(), this.getZ(), 2.4, 0.3);
                  }
               }
               Fx.ring(level, this.getX(), this.getY() + 0.2, this.getZ(), GateC3Siege.ICE);
               this.sound(SoundEvents.GENERIC_BIG_FALL, 1.0F, 0.9F);
            }
            if (this.parried) {
               this.opened(26);
            } else if (this.age >= 62) {
               this.done(30);
            }
         } else {
            this.done(10);
         }
      }
   }

   // ---------------------------------------------------------------- the Pavisier

   /** A crossbow, and a door to stand behind. */
   public static final class Pavisier extends Man {
      public static final int BOLT = FIRST, SHOVE = FIRST + 1;
      private long bolt;

      public Pavisier(EntityType<? extends Pavisier> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "pavisier";
      }

      /** Behind his shield: at rest, walking, and until the bolt is loose. */
      private boolean behind() {
         int act = this.act();
         return act == REST || act == BOLT && this.age < 20;
      }

      @Override
      protected float takes(DamageSource source) {
         if (!this.behind() || !(source.getEntity() instanceof ServerPlayer hunter) || this.off(hunter) > 65) {
            return 1.0F;
         }
         this.sound(SoundEvents.SHIELD_BLOCK, 0.8F, 0.8F);
         return 0.34F;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (distance < 3.0 && this.may()) {
            this.act(SHOVE);
         } else if (distance > 4 && distance < 17 && level.getGameTime() > this.bolt && this.hasLineOfSight(hunter) && this.may()) {
            this.bolt = level.getGameTime() + 90;
            this.act(BOLT);
         } else if (distance < 6 && this.gap <= 0) {
            // he gives ground, his door before him
            if (this.tickCount % 10 == 0) {
               Vec3 away = this.position().add(this.position().subtract(hunter.position()).multiply(1, 0, 1).normalize().scale(5));
               if (this.ground(away)) {
                  this.getNavigation().moveTo(away.x, away.y, away.z, 0.8);
               }
            }
            this.turn(hunter, 14);
         } else {
            this.stalk(hunter, 11, 1.0);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         if (this.age == 1) {
            this.parried = false;
         }
         ServerPlayer hunter = this.nearest();
         if (act == BOLT) {
            if (this.age < 16) {
               this.turn(hunter, 14);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.CROSSBOW_LOADING_END.value(), 1.0F, 0.8F);
            }
            if (this.age == 8 || this.age == 13 || this.age == 18) {
               GateC3Siege.lane(level, this.position().add(0, 0.9, 0), this.getYRot(), 16, 0.32, GateC3Siege.ICE);
            }
            if (this.age == 18) {
               this.glint(level, 1.5);
            }
            if (this.age == 23) {
               this.sound(SoundEvents.CROSSBOW_SHOOT, 1.2F, 0.9F);
               this.loose(level);
            }
            if (this.parried) {
               this.opened(20);
            } else if (this.age >= 58) {
               // he winds the next one, and nobody holds the door
               this.done(20);
            }
         } else if (act == SHOVE) {
            if (this.age < 10) {
               this.turn(hunter, 20);
            }
            if (this.age == 7) {
               this.glint(level, 1.2);
            }
            if (this.age == 14) {
               this.lunge(0.4, 0);
               this.sound(SoundEvents.SHIELD_BLOCK, 1.4F, 0.5F);
               this.swing(3.0, 90, 0.7F);
            }
            if (this.parried) {
               this.opened(34);
            } else if (this.age >= 36) {
               this.done(26);
            }
         } else {
            this.done(10);
         }
      }

      private void loose(ServerLevel level) {
         double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a), far = 16;
         Vec3 from = this.position().add(0, 1.3, 0);
         var hit = level.clip(new net.minecraft.world.level.ClipContext(from, from.add(dx * far, 0, dz * far), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this));
         far = Math.min(far, hit.getLocation().distanceTo(from));
         ServerPlayer first = null;
         double best = far;
         for (ServerPlayer one : this.hunters(18)) {
            double px = one.getX() - this.getX(), pz = one.getZ() - this.getZ(), along = px * dx + pz * dz, across = Math.abs(px * dz - pz * dx);
            if (along > 0 && along < best && across < 0.75 && Math.abs(one.getY() - this.getY()) < 1.8) {
               best = along;
               first = one;
            }
         }
         for (double t = 0.8; t < best; t += 0.5) {
            level.sendParticles(ParticleTypes.CRIT, from.x + dx * t, from.y, from.z + dz * t, 1, 0, 0, 0, 0);
         }
         if (first != null && Fight.hurt(first, this.damageSources().mobAttack(this), this.power(0.9F))) {
            Fight.throwBack(first, this.getX(), this.getZ(), 1.0, 0.15);
            Wounds.add(first, Wounds.Kind.BLEED, this, 1);
         }
      }
   }

   // ---------------------------------------------------------------- the Pitchman

   /** A keg of pitch on his back and a pot of it in his hand. */
   public static final class Pitchman extends Man {
      public static final int POT = FIRST, FUSE = FIRST + 1;
      /** For its art: the keg is lit. */
      public static final int LIT = 0;
      private long pot;
      private boolean burst;

      public Pitchman(EntityType<? extends Pitchman> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "pitchman";
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.getHealth() < this.getMaxHealth() * 0.34F && !this.flag(LIT) && distance < 14) {
            this.act(FUSE);
         } else if (distance > 3 && distance < 12 && level.getGameTime() > this.pot && this.hasLineOfSight(hunter) && this.may()) {
            this.pot = level.getGameTime() + 100;
            this.act(POT);
         } else if (distance < 5) {
            this.round(hunter, 8, 1.1);
         } else {
            this.stalk(hunter, 8, 1.0);
         }
      }

      @Override
      protected boolean canReel() {
         return this.act() != FUSE && super.canReel();
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         ServerPlayer hunter = this.nearest();
         if (act == POT) {
            if (this.age < 12) {
               this.turn(hunter, 16);
            }
            if (this.age == 1 && hunter != null) {
               Vec3 at = hunter.position();
               this.sound(SoundEvents.FLINTANDSTEEL_USE, 1.2F, 0.8F);
               this.mark(at.x, at.y, at.z, 1.6, 30, 0.9F, GateC3Siege.ICE, () -> {
                  this.patch(at.x, at.y, at.z, 2.0, 60, false);
                  this.sound(SoundEvents.GLASS_BREAK, 1.4F, 0.6F);
                  this.sound(SoundEvents.FIRECHARGE_USE, 1.2F, 0.7F);
               });
            }
            if (this.age == 14) {
               this.sound(SoundEvents.SPLASH_POTION_THROW, 1.2F, 0.6F);
               if (hunter != null) {
                  // only to be seen: the ring is what counts
                  Fight.hurl(this, this.position().add(0, 1.9, 0), hunter.position(), Blocks.MAGMA_BLOCK.defaultBlockState(), 0.35F, 0.0F, 0.1);
               }
            }
            if (this.age >= 44) {
               this.done(30);
            }
         } else if (act == FUSE) {
            if (this.age == 1) {
               this.flag(LIT, true);
               this.sound(SoundEvents.TNT_PRIMED, 1.6F, 0.9F);
            }
            if (this.age % 8 == 0) {
               this.sound(SoundEvents.NOTE_BLOCK_HAT.value(), 1.6F, 0.8F + this.age * 0.02F);
            }
            if (this.age % 3 == 0) {
               circle(level, this.getX(), this.getY() + 0.15, this.getZ(), 3.2, GateC3Siege.ICE, 24);
               level.sendParticles(ParticleTypes.SMALL_FLAME, this.getX(), this.getY() + 1.9, this.getZ(), 3, 0.15, 0.1, 0.15, 0.02);
            }
            if (this.age > 10 && this.age < 34 && hunter != null) {
               this.getNavigation().moveTo(hunter, 1.35);
            } else {
               this.getNavigation().stop();
            }
            if (this.age >= 44) {
               this.burst(level);
               this.roomHurt(this.getMaxHealth() * 2);
               this.done(20);
            }
         } else {
            this.done(10);
         }
      }

      private void burst(ServerLevel level) {
         if (this.burst) {
            return;
         }
         this.burst = true;
         this.sound(SoundEvents.GENERIC_EXPLODE.value(), 2.0F, 0.9F);
         level.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 1, this.getZ(), 4, 0.8, 0.4, 0.8, 0);
         Fight.burst(this, this.getX(), this.getY(), this.getZ(), 3.2, this.power(1.5F), 4);
         if (this.stage != null) {
            for (FloorMob one : level.getEntitiesOfClass(FloorMob.class, this.getBoundingBox().inflate(3.2), m -> m != this && m.isAlive() && !(m instanceof GateLord))) {
               this.stage.hurt(one, 0.5F);
            }
         }
      }

      /** Cut down with the fuse burning, he goes off where he fell. */
      @Override
      public void die(DamageSource source) {
         super.die(source);
         if (this.flag(LIT) && !this.burst && this.level() instanceof ServerLevel level && !(this.stage != null && this.stage.won)) {
            this.burst(level);
         }
      }
   }
}
