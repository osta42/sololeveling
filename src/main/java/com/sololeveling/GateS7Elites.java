package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The two great ones of gate s7: a hearth that has had enough of its house, and the cock off some roof. */
public final class GateS7Elites {
   private GateS7Elites() {
   }

   /** A tiled hearth. Its fire is behind two doors; when they stand open it is bare. */
   public static final class Inglenook extends GateS7Kin {
      public static final int DRAUGHT = FIRST, POKER = FIRST + 1, MOVING = FIRST + 2;
      public static final int BLOWS = 26, STOPS = 50, ROLLS = 24;
      private int last, draught = -200, moved = -200;

      Inglenook(EntityType<? extends Inglenook> type, Level level) {
         super(type, level, BossEvent.BossBarColor.YELLOW);
      }

      @Override
      public String shape() {
         return "inglenook";
      }

      @Override
      double near() {
         return 3.8;
      }

      /** Shut, it is a wall of tiles. */
      @Override
      float turned(ServerPlayer hunter) {
         return !this.flag(WIDE) && this.off(hunter) < 70.0F ? 0.5F : 1.0F;
      }

      @Override
      int choose(ServerPlayer hunter, double distance) {
         int next = 0;
         if (distance > 5.0 && distance < 13.0 && this.tickCount - this.moved > 160) {
            next = MOVING;
            this.moved = this.tickCount;
         } else if (distance < 8.0 && this.tickCount - this.draught > 150) {
            next = DRAUGHT;
            this.draught = this.tickCount;
         } else if (distance < 4.4) {
            next = POKER;
         }
         this.last = next == 0 ? this.last : next;
         return next;
      }

      @Override
      void play(ServerLevel level, GateStage gate, int act) {
         switch (act) {
            case DRAUGHT -> {
               this.aim(this.age < 18 ? 7.0F : 0.0F);
               if (this.age == 3) {
                  this.sound(SoundEvents.IRON_DOOR_OPEN, 2.0F, 0.6F);
                  this.flag(WIDE, true);
               }
               if (this.age == 6) {
                  this.sound(SoundEvents.BREEZE_INHALE, 2.4F, 0.5F);
                  for (int i = -1; i <= 1; i++) {
                     GateS7.lane(gate, this.position(), this.getYRot() + i * 33.0F, 9.0, 4.4, BLOWS - 6);
                  }
               }
               if (this.age >= BLOWS && this.age <= STOPS) {
                  Vec3 mouth = this.ahead(1.4).add(0, 1.2, 0);
                  for (int i = 0; i < 9; i++) {
                     double a = Math.toRadians(this.getYRot() + level.random.nextDouble() * 100 - 50), d = 1.5 + 7.5 * level.random.nextDouble();
                     level.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME, this.getX() - Math.sin(a) * d, this.getY() + 0.3 + level.random.nextDouble() * 1.6, this.getZ() + Math.cos(a) * d, 1, 0.2, 0.2, 0.2, 0.02);
                  }
                  if (this.age % 5 == 0) {
                     this.sound(SoundEvents.BLAZE_SHOOT, 1.2F, 0.6F);
                  }
                  if ((this.age - BLOWS) % 6 == 0) {
                     for (ServerPlayer player : this.hunters(16.0)) {
                        if (flat(this.getX(), this.getZ(), player) < 9.3 && this.off(player) < 50.0F && Math.abs(player.getY() - this.getY()) < 3.0 && !GateS7.behind(gate, mouth, player.position().add(0, 1.0, 0))
                           && Fight.hurt(player, Fight.area(this), this.power(0.35F))) {
                           Wounds.add(player, Wounds.Kind.BURN, this, 1);
                        }
                     }
                  }
               }
               if (this.age == STOPS + 2) {
                  this.opens();
               }
               this.ends(STOPS + 42);
            }
            case MOVING -> {
               if (this.age <= ROLLS) {
                  this.aim(this.age < 12 ? 10.0F : 0.0F);
                  if (this.age == 1) {
                     this.sound(SoundEvents.RAVAGER_AMBIENT, 1.4F, 0.5F);
                  }
                  if (this.age == 12) {
                     GateS7.lane(gate, this.position(), this.getYRot(), 12.0, 3.0, ROLLS - 12);
                  }
                  return;
               }
               if (this.age <= ROLLS + 18) {
                  boolean went = this.go(0.66);
                  strip(this, this.position(), this.getYRot(), 1.8, 3.0, 1.3F, this.hit);
                  if (this.age % 4 == 0) {
                     this.sound(SoundEvents.ANVIL_STEP, 1.6F, 0.6F);
                  }
                  if (!went) {
                     this.age = ROLLS + 18;
                  }
               } else {
                  this.rest();
                  if (this.age == ROLLS + 20) {
                     this.sound(SoundEvents.DECORATED_POT_SHATTER, 2.0F, 0.5F);
                     this.flag(WIDE, true);
                     this.opens();
                  }
               }
               this.ends(ROLLS + 54);
            }
            default -> {
               this.aim(this.age < 11 ? 14.0F : 0.0F);
               if (this.age == 2) {
                  this.sound(SoundEvents.CHAIN_STEP, 1.8F, 0.5F);
               }
               if (this.age == 15) {
                  this.swing(4.4, 130.0F, 0.9F);
                  this.slash(2.6, 1.0);
               }
               this.ends(32);
            }
         }
      }

      @Override
      protected int dying() {
         return 40;
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.DECORATED_POT_HIT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.DECORATED_POT_SHATTER;
      }
   }

   /** Where its arrow stands still, that way the fire goes. {@link #form} tells its art which way it points: nothing. */
   public static final class Weathercock extends GateS7Kin {
      public static final int POINTS = FIRST, WHIRL = FIRST + 1, PECK = FIRST + 2;
      public static final int BURNS = 32;
      private int pointed = -200, whirled = -200;
      private Vec3 from;
      private float yaw;

      Weathercock(EntityType<? extends Weathercock> type, Level level) {
         super(type, level, BossEvent.BossBarColor.GREEN);
      }

      @Override
      public String shape() {
         return "weathercock";
      }

      @Override
      double near() {
         return 3.4;
      }

      @Override
      int choose(ServerPlayer hunter, double distance) {
         if (distance < 15.0 && this.tickCount - this.pointed > 150) {
            this.pointed = this.tickCount;
            return POINTS;
         }
         if (distance < 8.0 && this.tickCount - this.whirled > 120) {
            this.whirled = this.tickCount;
            return WHIRL;
         }
         return distance < 3.8 ? PECK : 0;
      }

      @Override
      void play(ServerLevel level, GateStage gate, int act) {
         switch (act) {
            case POINTS -> {
               this.aim(this.age < 14 ? 12.0F : 0.0F);
               if (this.age % 3 == 0 && this.age < 14) {
                  this.sound(SoundEvents.COPPER_TRAPDOOR_OPEN, 1.4F, 0.6F + this.age * 0.05F);
               }
               if (this.age == 14) {
                  this.from = this.position();
                  this.yaw = this.getYRot();
                  GateS7.strip(gate, this.ahead(8.5), this.yaw, 8.0, 3.4, BURNS - 14);
                  this.sound(SoundEvents.COPPER_BULB_TURN_ON, 2.0F, 0.6F);
               }
               if (this.age == BURNS && this.from != null) {
                  strip(this, this.from, this.yaw, 16.5, 3.4, 1.3F, this.hit);
                  this.burns();
                  this.sound(SoundEvents.FIRECHARGE_USE, 2.4F, 0.6F);
               }
               if (this.age == BURNS + 6) {
                  this.opens();
               }
               this.ends(BURNS + 42);
            }
            case WHIRL -> {
               this.aim(this.age < 12 ? 14.0F : 0.0F);
               if (this.age == 2) {
                  this.sound(SoundEvents.COPPER_DOOR_OPEN, 1.8F, 0.5F);
               }
               for (int i = 0; i < 3; i++) {
                  int at = 22 + i * 8;
                  if (this.age == at - 12) {
                     // three rings where it will turn, each a step further towards its hunter
                     Vec3 ahead = this.ahead(1.0).subtract(this.position());
                     Vec3 there = this.position().add(ahead.scale(i == 0 ? 0 : Mth.clamp(this.mark == null ? 3 : this.distanceTo(this.mark), 0, 3.2)));
                     GateS7.mark(gate, this, there, 3.6, 12, 0.7F, null);
                     this.from = there;
                  }
                  if (this.age > at - 7 && this.age <= at && this.from != null && i > 0) {
                     Vec3 way = this.from.subtract(this.position()).multiply(1, 0, 1);
                     drift(this, this.stage, way.x / (at + 1 - this.age), way.z / (at + 1 - this.age), 0.8, 1.2);
                  }
                  if (this.age == at) {
                     this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.5F);
                     if (this.mark != null) {
                        this.face(this.mark.getX(), this.mark.getZ(), 180.0F);
                     }
                  }
               }
               if (this.age == 44) {
                  this.opens();
               }
               this.ends(68);
            }
            default -> {
               this.aim(this.age < 10 || this.age > 13 && this.age < 19 ? 16.0F : 0.0F);
               if (this.age == 13 || this.age == 22) {
                  this.swing(3.6, 80.0F, 0.7F);
                  this.sound(SoundEvents.COPPER_HIT, 1.8F, 0.6F);
               }
               this.ends(36);
            }
         }
      }

      @Override
      protected int dying() {
         return 40;
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.COPPER_HIT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.COPPER_BREAK;
      }
   }
}
