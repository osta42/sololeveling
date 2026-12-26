package com.sololeveling;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The two great ones of the household: a scaffold that lost its wall, and a stair that lost its tower. */
public final class GateA4Elites {
   private GateA4Elites() {
   }

   // ---------------------------------------------------------------- Old Scaffold

   public static class OldScaffold extends GateA4Creature {
      public static final int GANGWAY = FIRST, FEET = FIRST + 1, HOUSE = FIRST + 2, TOOLS = FIRST + 3;
      private Vec3 from, to;

      public OldScaffold(EntityType<? extends OldScaffold> type, Level level) {
         super(type, level, BossEvent.BossBarColor.YELLOW);
      }

      @Override
      public String shape() {
         return "scaffold";
      }

      @Override
      protected boolean kicks() {
         return false;
      }

      @Override
      protected boolean small() {
         return false;
      }

      @Override
      protected int waking() {
         return 44;
      }

      @Override
      protected int dying() {
         return 60;
      }

      @Override
      protected boolean airborne() {
         return this.act() == HOUSE;
      }

      @Override
      protected boolean mayStrike() {
         return true;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.SCAFFOLDING_BREAK, 2, .5F);
      }

      @Override
      protected float takes(DamageSource source) {
         return this.act() == OPEN && this.openFor >= 60 ? 1.25F : 1.0F;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.stalk(hunter, 5.2, 1);
         if (this.tickCount % 12 == 0 && this.walkAnimation.speed() > .15F) {
            this.sound(SoundEvents.SCAFFOLDING_STEP, 1.8F, .6F);
         }
         if (this.gap > 0) {
            return;
         }
         if (distance > 7 && distance < 18 && this.ready(HOUSE)) {
            double y = ground(level, hunter.getX(), hunter.getY(), hunter.getZ(), 2);
            if (!Double.isNaN(y) && Math.abs(y - this.getY()) < 4) {
               this.from = this.position();
               this.to = new Vec3(hunter.getX(), y, hunter.getZ());
               this.start(HOUSE, 170);
               this.mark(this.to.x, this.to.y, this.to.z, 3.6 / WIDER, 38, 1.3F, ORANGE, null);
               return;
            }
         }
         if (distance < 8.5 && this.off(hunter) < 24 && this.ready(GANGWAY)) {
            this.start(GANGWAY, 80);
         } else if (distance < 7 && this.ready(FEET)) {
            this.start(FEET, 110);
         } else if (distance < 9 && this.ready(TOOLS)) {
            this.start(TOOLS, 140);
         }
      }

      @Override
      protected void strike(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         this.getNavigation().stop();
         switch (act) {
            case GANGWAY -> {
               if (hunter != null && this.age < 17) {
                  this.face(hunter.getX(), hunter.getZ(), 4.5F);
               }
               if (this.age < 26 && this.age % 3 == 1) {
                  lane(level, this.position(), this.getYRot(), 9, 2.6, ORANGE);
               }
               if (this.age == 3 || this.age == 12) {
                  this.sound(SoundEvents.CHAIN_PLACE, 2, .6F);
               }
               if (this.age == 26) {
                  this.sound(SoundEvents.WOOD_BREAK, 2.4F, .5F);
                  Vec3 d = way(this.getYRot());
                  Fx.shards(level, this.ahead(6).x, this.getY() + .3, this.ahead(6).z, 26, 1.6, .4, 0xB08A58);
                  for (ServerPlayer one : inLane(this, this.hunters(12), this.getYRot(), 9, 2.6)) {
                     if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.4F))) {
                        Fight.throwBack(one, one.getX() - d.x, one.getZ() - d.z, this.throwing(), .4);
                        Wounds.add(one, Wounds.Kind.DENT, this, 1);
                     }
                  }
                  if (this.turned) {
                     this.sound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.4F, .7F);
                     this.open(60);
                  }
               } else if (this.age > 46) {
                  this.done(22);
               }
            }
            case FEET -> {
               List<ServerPlayer> near = this.hunters(9);
               for (int k = 0; k < 4; k++) {
                  if (this.age == 6 + k * 12) {
                     // each leg in its turn comes down where somebody stands, or else at its own foot
                     double a = Math.toRadians(this.getYRot() + 45 + k * 90);
                     Vec3 at = this.position().add(-Math.sin(a) * 3.3, 0, Math.cos(a) * 3.3);
                     if (!near.isEmpty()) {
                        ServerPlayer one = near.get(k % near.size());
                        double x = one.getX() - this.getX(), z = one.getZ() - this.getZ(), l = Math.hypot(x, z);
                        if (l > 1.7) {
                           at = this.position().add(x / l * Math.clamp(l, 2.6, 5.4), 0, z / l * Math.clamp(l, 2.6, 5.4));
                        }
                     }
                     this.markExactly(at.x, at.y, at.z, 1.7, 18, .9F, ORANGE, () -> this.sound(SoundEvents.MACE_SMASH_GROUND, 1.1F, .9F));
                  }
               }
               if (this.age > 70) {
                  this.done(24);
               }
            }
            case HOUSE -> {
               if (this.from == null || this.to == null) {
                  this.done(20);
                  return;
               }
               this.face(this.to.x, this.to.z, 10);
               if (this.age == 4) {
                  this.sound(SoundEvents.SCAFFOLDING_BREAK, 2.2F, .5F);
               }
               if (this.age >= 24 && this.age <= 38) {
                  double t = (this.age - 24) / 14.0;
                  Vec3 p = this.from.lerp(this.to, t);
                  this.setPos(p.x, p.y + Math.sin(t * Math.PI) * (this.roofed(level) ? .6 : 5), p.z);
                  this.setDeltaMovement(Vec3.ZERO);
                  this.fallDistance = 0;
               }
               if (this.age == 24) {
                  this.sound(SoundEvents.BREEZE_JUMP, 1.6F, .6F);
               }
               if (this.age == 38) {
                  this.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.8F, .7F);
                  this.open(40);
               }
            }
            default -> {
               if (this.age == 4) {
                  this.sound(SoundEvents.CHAIN_BREAK, 2, .7F);
                  for (int k = 0; k < 6; k++) {
                     double a = Math.PI / 3 * k + this.random.nextDouble() * .7, r = 3.4 + this.random.nextDouble() * 4, x = this.getX() + Math.cos(a) * r, z = this.getZ() + Math.sin(a) * r;
                     if (k == 0 && hunter != null && flat(this.getX(), this.getZ(), hunter) > 2) {
                        x = hunter.getX();
                        z = hunter.getZ();
                     }
                     double y = ground(level, x, this.getY(), z, 2);
                     if (!Double.isNaN(y)) {
                        this.markExactly(x, y, z, 1.3, 20 + k * 2, .6F, ORANGE, () -> this.sound(SoundEvents.CHAIN_FALL, 1.2F, 1.2F));
                     }
                  }
               }
               if (this.age > 44) {
                  this.done(24);
               }
            }
         }
      }

      private boolean roofed(ServerLevel level) {
         for (int y = 6; y < 11; y++) {
            if (!level.getBlockState(this.blockPosition().above(y)).isAir()) {
               return true;
            }
         }
         return false;
      }
   }

   // ---------------------------------------------------------------- the Winding Stair

   public static class WindingStair extends GateA4Creature {
      public static final int UNWIND = FIRST, RAIL = FIRST + 1, UPSTAIRS = FIRST + 2, DOWN = FIRST + 3;
      /** A flag: it is under the floor. */
      public static final int UNDER = 1;
      /** When it is down, when it comes up again. */
      public static final int GONE = 16, UP = 44;
      private Vec3 to;
      private double wayYaw;

      public WindingStair(EntityType<? extends WindingStair> type, Level level) {
         super(type, level, BossEvent.BossBarColor.YELLOW);
      }

      @Override
      public String shape() {
         return "stair";
      }

      @Override
      protected boolean small() {
         return false;
      }

      @Override
      protected boolean kicks() {
         return false;
      }

      @Override
      protected boolean mayStrike() {
         return true;
      }

      @Override
      protected int waking() {
         return 40;
      }

      @Override
      protected int dying() {
         return 50;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.GRINDSTONE_USE, 2, .5F);
      }

      @Override
      protected boolean untouched(DamageSource source) {
         return this.flag(UNDER) || super.untouched(source);
      }

      @Override
      protected boolean canReel() {
         return super.canReel() && this.act() != DOWN;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.stalk(hunter, 3.6, 1);
         if (this.tickCount % 16 == 0 && this.walkAnimation.speed() > .15F) {
            this.sound(SoundEvents.GRINDSTONE_USE, .7F, .8F);
         }
         if (this.gap > 0) {
            return;
         }
         if (this.ready(DOWN) && (distance > 7 || this.random.nextInt(6) == 0)) {
            ServerPlayer far = hunter;
            for (ServerPlayer one : this.hunters(20)) {
               if (one.distanceToSqr(this) > far.distanceToSqr(this)) {
                  far = one;
               }
            }
            double y = ground(level, far.getX(), far.getY(), far.getZ(), 2);
            if (!Double.isNaN(y) && Math.abs(y - this.getY()) < 5) {
               this.prey(far);
               this.start(DOWN, 220);
               this.sound(SoundEvents.GRINDSTONE_USE, 2, .5F);
               return;
            }
         }
         if (distance < 5 && this.ready(UNWIND)) {
            this.start(UNWIND, 120);
         } else if (distance < 5.4 && this.ready(RAIL)) {
            this.start(RAIL, 60);
         } else if (distance < 13 && this.ready(UPSTAIRS)) {
            this.start(UPSTAIRS, 130);
         }
      }

      @Override
      protected void strike(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         this.getNavigation().stop();
         switch (act) {
            case UNWIND -> {
               if (this.age < 24 && this.age % 3 == 1) {
                  circle(level, this.getX(), this.getY() + .15, this.getZ(), 5.4, ORANGE, 34);
               }
               if (this.age == 2 || this.age == 13) {
                  this.sound(SoundEvents.GRINDSTONE_USE, 1.6F, .6F + this.age * .02F);
               }
               if (this.age == 24) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, .5F);
                  Fx.ring(level, this.getX(), this.getY() + 1, this.getZ(), WHITE);
                  this.swing(5.4, 360, 1.2F);
                  this.open(55);
               }
            }
            case RAIL -> {
               if (hunter != null && this.age < 10) {
                  this.face(hunter.getX(), hunter.getZ(), 12);
               }
               if (this.age == 3 || this.age == 8) {
                  for (int k = -3; k <= 3; k++) {
                     Vec3 d = way(this.getYRot() + k * 11.6);
                     circle(level, this.getX() + d.x * 5.6, this.getY() + .15, this.getZ() + d.z * 5.6, .2, ORANGE, 2);
                  }
                  this.sound(SoundEvents.CHAIN_HIT, 1.6F, .6F);
               }
               if (this.age == 14) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, .8F);
                  for (ServerPlayer one : this.hunters(8)) {
                     if (flat(this.getX(), this.getZ(), one) < 6 && this.off(one) < 35 && Math.abs(one.getY() - this.getY()) < 4 && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(.7F))) {
                        Fight.throwBack(one, this.getX(), this.getZ(), this.throwing() * .6, .3);
                        Wounds.add(one, Wounds.Kind.BLEED, this, 1);
                     }
                  }
                  if (this.turned) {
                     this.open(30);
                  }
               } else if (this.age > 26) {
                  this.done(16);
               }
            }
            case UPSTAIRS -> {
               if (this.age == 1) {
                  this.wayYaw = hunter == null ? this.getYRot() : Math.toDegrees(Math.atan2(hunter.getZ() - this.getZ(), hunter.getX() - this.getX())) - 90;
                  this.sound(SoundEvents.STONE_BREAK, 2, .5F);
               }
               this.face(this.getX() + way(this.wayYaw).x * 5, this.getZ() + way(this.wayYaw).z * 5, 20);
               for (int k = 0; k < 6; k++) {
                  if (this.age == 4 + k * 5) {
                     Vec3 d = way(this.wayYaw), at = this.position().add(d.scale(2.4 + k * 2.1));
                     double y = ground(level, at.x, at.y, at.z, 2);
                     if (!Double.isNaN(y)) {
                        float pitch = .6F + k * .1F;
                        this.markExactly(at.x, y, at.z, 1.5, 18, .9F, ORANGE, () -> this.sound(SoundEvents.STONE_PLACE, 2, pitch));
                     }
                  }
               }
               if (this.age > 60) {
                  this.done(20);
               }
            }
            default -> {
               if (this.age < GONE) {
                  if (this.age % 3 == 0) {
                     level.sendParticles(ParticleTypes.WHITE_ASH, this.getX(), this.getY() + .2, this.getZ(), 20, .8, .1, .8, .1);
                  }
                  return;
               }
               if (this.age == GONE) {
                  this.flag(UNDER, true);
               }
               if (this.age < UP) {
                  if (hunter != null && this.age < UP - 14) {
                     double y = ground(level, hunter.getX(), hunter.getY(), hunter.getZ(), 2);
                     if (!Double.isNaN(y)) {
                        this.to = new Vec3(hunter.getX(), y, hunter.getZ());
                        this.setPos(this.to);
                        this.setDeltaMovement(Vec3.ZERO);
                     }
                  }
                  if (this.to != null && this.age % 3 == 0) {
                     circle(level, this.to.x, this.to.y + .15, this.to.z, 3, ORANGE, 24);
                     level.sendParticles(ParticleTypes.WHITE_ASH, this.to.x, this.to.y + .2, this.to.z, 14, 1.2, .1, 1.2, .1);
                  }
                  if (this.age % 9 == 0) {
                     this.sound(SoundEvents.GRINDSTONE_USE, 1, .5F);
                  }
                  return;
               }
               if (this.age == UP) {
                  this.flag(UNDER, false);
                  this.sound(SoundEvents.MACE_SMASH_GROUND, 1.8F, .7F);
                  Fx.shards(level, this.getX(), this.getY() + .5, this.getZ(), 40, 1.6, .6, 0xA8A298);
                  Fight.burst(this, this.getX(), this.getY(), this.getZ(), 3, this.power(1.3F), this.throwing());
                  for (ServerPlayer one : this.hunters(4)) {
                     Wounds.add(one, Wounds.Kind.UNMOORED, this, 1);
                  }
               } else if (this.age > UP + 20) {
                  this.done(20);
               }
            }
         }
      }
   }
}
