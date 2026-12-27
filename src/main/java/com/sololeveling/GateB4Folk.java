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

/** Who is still at table in Thornkeep: Trenchermen, Prickets, Ramblers, and the Marshal of the Feast. */
public final class GateB4Folk {
   private GateB4Folk() {
   }

   /** What all share: they look where they were turned, take turns, and stand open once parried. */
   public abstract static class Folk extends FloorMob {
      public static final int OPEN = 40;
      private int open;
      protected boolean parried;

      Folk(EntityType<? extends Folk> type, Level level) {
         super(type, level);
      }

      @Override
      protected BodyRotationControl createBodyControl() {
         return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
               Folk.this.yBodyRot = Folk.this.getYRot();
               Folk.this.yHeadRot = Folk.this.getYRot();
            }
         };
      }

      protected boolean may() {
         GateB4Feast feast = GateB4Feast.of(this.stage);
         return this.gap <= 0 && (feast == null || feast.turn());
      }

      @Override
      protected void parried(ServerPlayer player) {
         super.parried(player);
         this.parried = true;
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
         if (this.age == 1 && act != OPEN) {
            this.parried = false;
         }
         if (act != OPEN) {
            return false;
         }
         this.getNavigation().stop();
         if (this.age >= this.open) {
            this.done(14);
         }
         return true;
      }

      /** The end of a blow: open if it was turned aside, or a pause. */
      protected void end(int at, int gap, int open) {
         if (this.parried) {
            this.opened(open);
         } else if (this.age >= at) {
            this.done(gap);
         }
      }

      protected void turn(ServerPlayer hunter, float speed) {
         if (hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), speed);
         }
      }

      protected void glint(ServerLevel level, double up) {
         Fx.shards(level, this.ahead(0.9).x, this.getY() + up, this.ahead(0.9).z, 5, 0.1, 0.12, GateB4Feast.WHITE);
         this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 0.9F, 1.8F);
      }

      /** Goes round a hunter at this distance, one way or the other. */
      protected void round(ServerPlayer hunter, double far, double speed) {
         if (this.tickCount % 12 == 0 || this.getNavigation().isDone()) {
            double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()) + (this.getId() % 2 == 0 ? 0.6 : -0.6);
            this.getNavigation().moveTo(hunter.getX() + Math.cos(a) * far, hunter.getY(), hunter.getZ() + Math.sin(a) * far, speed);
         }
      }

      /** Everyone in a strip before it is struck once. */
      protected void strip(double length, double half, float power, double push) {
         double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
         for (ServerPlayer one : this.hunters(length + 3)) {
            double px = one.getX() - this.getX(), pz = one.getZ() - this.getZ(), along = px * dx + pz * dz, across = Math.abs(px * dz - pz * dx);
            if (along > 0 && along < length && across < half && Math.abs(one.getY() - this.getY()) < 2.4 && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(power))) {
               Fight.throwBack(one, this.getX(), this.getZ(), push, 0.25);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Trencherman

   /** A knight who never got up from table. His shield is the platter. */
   public static final class Trencherman extends Folk {
      public static final int HACK = FIRST, PLATTER = FIRST + 1, TURNS = FIRST + 2;
      private int last;

      public Trencherman(EntityType<? extends Trencherman> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "trencherman";
      }

      @Override
      protected int waking() {
         return 34;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.ARMOR_EQUIP_IRON.value(), 1.2F, 0.6F);
         this.sound(SoundEvents.WOOD_BREAK, 1.0F, 0.7F);
      }

      @Override
      protected float takes(DamageSource source) {
         if (this.act() != REST || !(source.getEntity() instanceof ServerPlayer hunter) || this.off(hunter) > 55) {
            return 1.0F;
         }
         this.sound(SoundEvents.SHIELD_BLOCK, 0.8F, 1.4F);
         return 0.5F;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (distance < 3.4 && this.may()) {
            this.last = this.last == HACK ? TURNS : this.last == TURNS ? PLATTER : HACK;
            this.act(this.last);
         } else if (this.gap > 12 && distance < 6) {
            this.round(hunter, 4.6, 0.8);
            this.turn(hunter, 14);
         } else {
            this.stalk(hunter, 2.6, 1.0);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case HACK -> {
               if (this.age < 11) {
                  this.turn(hunter, 16);
               }
               if (this.age == 10) {
                  this.glint(level, 2.3);
               }
               if (this.age == 16) {
                  this.lunge(0.35, 0);
                  this.sound(SoundEvents.PLAYER_ATTACK_STRONG, 1.0F, 0.6F);
                  this.swing(3.3, 60, 1.1F);
               }
               this.end(40, 26, 34);
            }
            case TURNS -> {
               if (this.age < 9 || this.age > 17 && this.age < 24) {
                  this.turn(hunter, 14);
               }
               if (this.age == 8 || this.age == 24) {
                  this.glint(level, 1.4);
               }
               if (this.age == 13 || this.age == 29) {
                  this.lunge(0.3, 0);
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.7F);
                  this.swing(3.2, 150, 0.7F);
               }
               this.end(50, 28, 30);
            }
            case PLATTER -> {
               if (this.age < 9) {
                  this.turn(hunter, 18);
               }
               if (this.age == 7) {
                  this.glint(level, 1.0);
               }
               if (this.age == 13) {
                  this.lunge(0.5, 0);
                  this.sound(SoundEvents.BELL_BLOCK, 1.2F, 1.5F);
                  this.swing(2.9, 90, 0.6F);
               }
               this.end(34, 24, 34);
            }
            default -> this.done(10);
         }
      }
   }

   // ---------------------------------------------------------------- the Pricket

   /** A candlestick that learned to walk. Where it falls, it burns: briars and all. */
   public static final class Pricket extends Folk {
      public static final int SPILL = FIRST, FLARE = FIRST + 1;
      private long spill;
      private boolean out;

      public Pricket(EntityType<? extends Pricket> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "pricket";
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.FLINTANDSTEEL_USE, 1.2F, 1.2F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (distance < 2.6 && this.may()) {
            this.act(FLARE);
         } else if (distance > 3.5 && distance < 13 && level.getGameTime() > this.spill && this.hasLineOfSight(hunter) && this.may()) {
            this.spill = level.getGameTime() + 80;
            this.act(SPILL);
         } else if (distance < 6) {
            this.round(hunter, 7.5, 1.0);
         } else {
            this.stalk(hunter, 7.5, 1.0);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         ServerPlayer hunter = this.nearest();
         if (act == SPILL) {
            if (this.age < 14) {
               this.turn(hunter, 16);
            }
            if (this.age == 4 && hunter != null) {
               Vec3 at = hunter.position();
               this.mark(at.x, at.y, at.z, 1.5, 28, 0.8F, GateB4Feast.HIP, () -> {
                  this.patch(at.x, at.y, at.z, 1.7, 50, false);
                  this.sound(SoundEvents.LAVA_POP, 1.4F, 0.8F);
               });
            }
            if (this.age == 16) {
               this.sound(SoundEvents.BLAZE_SHOOT, 0.8F, 1.6F);
               if (hunter != null) {
                  // only to be seen: the ring is what counts
                  Fight.hurl(this, this.position().add(0, 1.6, 0), hunter.position(), Blocks.BONE_BLOCK.defaultBlockState(), 0.25F, 0.0F, 0.1);
               }
            }
            if (this.age >= 40) {
               this.done(28);
            }
         } else if (act == FLARE) {
            this.getNavigation().stop();
            if (this.age % 4 == 1 && this.age < 20) {
               circle(level, this.getX(), this.getY() + 0.15, this.getZ(), 2.7, GateB4Feast.HIP, 22);
            }
            if (this.age == 12) {
               this.glint(level, 1.7);
            }
            if (this.age == 20) {
               this.sound(SoundEvents.FIRECHARGE_USE, 1.0F, 1.3F);
               level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.8, this.getZ(), 40, 0.8, 0.4, 0.8, 0.08);
               this.swing(2.7, 360, 0.8F);
            }
            this.end(42, 30, 28);
         } else {
            this.done(10);
         }
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         GateB4Feast feast = GateB4Feast.of(this.stage);
         if (!this.out && feast != null && !this.level().isClientSide && !feast.stage.won) {
            this.out = true;
            feast.fire(feast.stage.x(this.getX()), feast.stage.z(this.getZ()), 2.6, source.getEntity() instanceof ServerPlayer hunter ? hunter : null, false);
         }
      }
   }

   // ---------------------------------------------------------------- the Rambler

   /** A knot of cane on five stems, and the long one it carries on its back. */
   public static final class Rambler extends Folk {
      public static final int WHIP = FIRST, POUNCE = FIRST + 1;
      private Vec3 land = Vec3.ZERO;
      private long pounce;

      public Rambler(EntityType<? extends Rambler> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "rambler";
      }

      @Override
      public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
         return false;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.SWEET_BERRY_BUSH_BREAK, 1.4F, 0.5F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gap <= 0) {
            if (distance > 4.5 && distance < 10 && level.getGameTime() > this.pounce && Math.abs(hunter.getY() - this.getY()) < 1.5 && this.hasLineOfSight(hunter) && this.may()) {
               this.pounce = level.getGameTime() + 140;
               this.land = hunter.position();
               this.act(POUNCE);
               return;
            }
            if (distance < 5 && this.may()) {
               this.act(WHIP);
               return;
            }
         }
         if (this.gap > 8 && distance < 8) {
            this.round(hunter, 6.5, 1.1);
            this.turn(hunter, 20);
         } else {
            this.stalk(hunter, 4.2, 1.1);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         ServerPlayer hunter = this.nearest();
         if (act == WHIP) {
            if (this.age < 11) {
               this.turn(hunter, 18);
            }
            if (this.age == 11 || this.age == 14) {
               GateB4Feast.lane(level, this.position(), this.getYRot(), 5.6, 0.7);
            }
            if (this.age == 12) {
               this.glint(level, 1.4);
            }
            if (this.age == 18) {
               this.sound(SoundEvents.FISHING_BOBBER_THROW, 1.4F, 0.5F);
               this.sound(SoundEvents.SWEET_BERRY_BUSH_PLACE, 1.4F, 0.7F);
               this.strip(5.8, 1.0, 0.9F, 1.0);
            }
            this.end(42, 26, 32);
         } else if (act == POUNCE) {
            if (this.age <= 16) {
               this.face(this.land.x, this.land.z, 20);
               if (this.age % 4 == 1) {
                  circle(level, this.land.x, this.land.y + 0.15, this.land.z, 1.9, GateB4Feast.HIP, 18);
               }
            }
            if (this.age == 16) {
               Fight.fling(this, this.land, 0.6);
               this.sound(SoundEvents.SPIDER_STEP, 1.6F, 0.5F);
            }
            if (this.age > 20 && this.age < 44 && this.onGround()) {
               this.age = 44;
               for (ServerPlayer one : this.hunters(4)) {
                  if (flat(this.getX(), this.getZ(), one) < 2.2 && Math.abs(one.getY() - this.getY()) < 2 && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.9F))) {
                     Fight.throwBack(one, this.getX(), this.getZ(), 2, 0.25);
                     Wounds.add(one, Wounds.Kind.BLEED, this, 1);
                  }
               }
               this.sound(SoundEvents.ROOTED_DIRT_BREAK, 1.4F, 0.6F);
            }
            this.end(64, 30, 28);
         } else {
            this.done(10);
         }
      }
   }

   // ---------------------------------------------------------------- the Marshal of the Feast

   /** The elite: he keeps order at table with a spit as long as a cart, and has never once got out of his chair. */
   public static final class Marshal extends Folk {
      public static final int SPIT = FIRST, ROUND = FIRST + 1, SEAT = FIRST + 2;
      private int last;

      public Marshal(EntityType<? extends Marshal> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "marshal";
      }

      @Override
      public float scale() {
         return 1.3F;
      }

      @Override
      protected int waking() {
         return 40;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.RAVAGER_ROAR, 1.4F, 0.6F);
      }

      /** His chair takes what comes from behind. */
      @Override
      protected float takes(DamageSource source) {
         if (this.act() == OPEN) {
            return 1.25F;
         }
         if (source.getEntity() instanceof ServerPlayer hunter && this.off(hunter) > 125) {
            this.sound(SoundEvents.SHIELD_BLOCK, 0.9F, 0.7F);
            return 0.4F;
         }
         return 1.0F;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (distance < 6.6 && this.may()) {
            this.last = distance > 4.4 ? SPIT : this.last == ROUND ? SEAT : this.last == SEAT ? SPIT : ROUND;
            this.act(this.last);
         } else {
            this.stalk(hunter, this.gap > 14 ? 5.2 : 3.6, 1.0);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case SPIT -> {
               if (this.age < 14) {
                  this.turn(hunter, 13);
               }
               if (this.age == 12 || this.age == 16) {
                  GateB4Feast.lane(level, this.position(), this.getYRot(), 7, 0.8);
               }
               if (this.age == 14) {
                  this.glint(level, 2.0);
               }
               if (this.age == 20) {
                  this.sound(SoundEvents.TRIDENT_THROW.value(), 1.4F, 0.6F);
                  this.strip(7.2, 1.1, 1.2F, 3);
               }
               this.end(48, 28, 40);
            }
            case ROUND -> {
               if (this.age < 15) {
                  this.turn(hunter, 10);
               }
               if (this.age == 15) {
                  this.glint(level, 1.8);
               }
               if (this.age == 21) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.5F);
                  this.swing(4.6, 200, 1.0F);
               }
               this.end(50, 28, 40);
            }
            case SEAT -> {
               if (this.age == 1) {
                  this.mark(this.getX(), this.getY(), this.getZ(), 3.4, 24, 1.1F, GateB4Feast.HIP, () -> {
                     this.sound(SoundEvents.ANVIL_LAND, 1.2F, 0.5F);
                     this.sound(SoundEvents.WOOD_BREAK, 1.6F, 0.5F);
                  });
               }
               if (this.age >= 58) {
                  // he has to get up again
                  this.done(24);
               }
            }
            default -> this.done(10);
         }
      }
   }
}
