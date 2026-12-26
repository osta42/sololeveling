package com.sololeveling;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Who walks in the streets of salt: neighbours, what falls from the chisel, his spare hands, and her Likeness. */
public final class GateC2Folk {
   private GateC2Folk() {
   }

   // ---------------------------------------------------------------- a neighbour, of three trades

   /** {@link #form} is the trade: 0 baker, 1 washer, 2 porter. */
   public static final class Neighbour extends GateC2Creature {
      public static final int PEEL = FIRST, FLOUR = FIRST + 1, SHEET = FIRST + 2, WRING = FIRST + 3, SACK = FIRST + 4, SHOULDER = FIRST + 5;
      /** Got up from its rock just now: for its art, as it wakes. */
      public static final int FRESH = 0;
      private long second;
      private boolean hit;

      public Neighbour(EntityType<? extends Neighbour> type, Level level) {
         super(type, level);
      }

      void trade(int trade) {
         this.form(trade);
      }

      void fresh() {
         this.flag(FRESH, true);
         this.rouse();
      }

      @Override
      public String shape() {
         return GateC2Shapes.TRADES[Math.floorMod(this.form(), 3)];
      }

      @Override
      protected int waking() {
         return this.flag(FRESH) ? 26 : 20;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.CALCITE_STEP, 1.2F, 0.6F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         long now = level.getGameTime();
         int trade = Math.floorMod(this.form(), 3);
         double near = trade == 0 ? 3.8 : trade == 1 ? 2.9 : 2.8;
         if (this.gap <= 0 && distance < 9) {
            boolean ready = now > this.second;
            if (trade == 0 && ready && distance < 4.6 && this.may()) {
               this.second = now + 150;
               this.act(FLOUR);
               return;
            }
            if (trade == 1 && ready && distance > 2.6 && distance < 6 && this.may()) {
               this.second = now + 130;
               this.act(WRING);
               return;
            }
            if (trade == 2 && ready && distance > 3.2 && distance < 6.5 && this.may()) {
               this.second = now + 140;
               this.act(SHOULDER);
               return;
            }
            if (distance < near && this.may()) {
               this.act(trade == 0 ? PEEL : trade == 1 ? SHEET : SACK);
               return;
            }
         }
         this.stalk(hunter, this.gap > 14 ? 4.4 : near - 0.6, 1.0);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         if (this.age == 1) {
            this.parried = false;
            this.hit = false;
         }
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case PEEL -> {
               if (this.age < 11) {
                  this.turn(hunter, 22);
               }
               if (this.age == 6) {
                  this.glint(level, 1.3);
               }
               if (this.age == 14) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, 1.3F);
                  this.lunge(0.25, 0);
                  this.swing(4.0, 40.0F, 0.8F);
               }
               if (this.parried) {
                  this.opened(28);
               } else if (this.age >= 36) {
                  this.done(24);
               }
            }
            case FLOUR -> {
               if (this.age < 14) {
                  this.turn(hunter, 16);
               }
               if (this.age >= 4 && this.age < 22 && this.age % 4 == 0) {
                  GateC2Fight.cone(level, this.position(), this.getYRot(), 5, 70);
               }
               if (this.age == 22) {
                  this.sound(SoundEvents.SAND_BREAK, 1.6F, 0.7F);
                  for (int i = 0; i < 24; i++) {
                     double a = Math.toRadians(this.getYRot() - 35 + 70 * this.random.nextDouble()), r = 1 + 4 * this.random.nextDouble();
                     level.sendParticles(ParticleTypes.CLOUD, this.getX() - Math.sin(a) * r, this.getY() + 1.0, this.getZ() + Math.cos(a) * r, 1, 0.2, 0.3, 0.2, 0.01);
                  }
                  for (ServerPlayer one : this.hunters(7)) {
                     if (flat(this.getX(), this.getZ(), one) <= 5 && this.off(one) <= 35 && Math.abs(one.getY() - this.getY()) < 3 && this.burnt(one, 0.6F)) {
                        heavy(one, 30, 1);
                     }
                  }
               }
               if (this.age >= 52) {
                  this.done(20);
               }
            }
            case SHEET -> {
               if (this.age < 13) {
                  this.turn(hunter, 20);
               }
               if (this.age == 7) {
                  this.glint(level, 1.4);
               }
               if (this.age == 16) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.8F);
                  Fx.slash(level, this.ahead(1.6).x, this.getY() + 1.1, this.ahead(1.6).z, 1, 0.1, GateC2Fight.DUST);
                  this.swing(3.2, 200.0F, 0.8F);
               }
               if (this.parried) {
                  this.opened(28);
               } else if (this.age >= 40) {
                  this.done(26);
               }
            }
            case WRING -> {
               if (this.age < 18) {
                  this.turn(hunter, 14);
               }
               if (this.age == 1 && hunter != null) {
                  Vec3 at = hunter.position();
                  this.markExactly(at.x, at.y, at.z, 1.8, 20, 0.8F, GateC2Fight.WARN, () -> {
                     Fx.shards(level, at.x, at.y + 0.3, at.z, 14, 0.5, 0.25, GateC2Fight.DUST);
                     this.sound(SoundEvents.CALCITE_BREAK, 1.4F, 0.8F);
                  });
                  this.sound(SoundEvents.WOOL_BREAK, 1.2F, 0.6F);
               }
               if (this.age >= 46) {
                  this.done(24);
               }
            }
            case SACK -> {
               if (this.age < 16) {
                  this.turn(hunter, 10);
               }
               if (this.age == 16) {
                  Vec3 at = this.ahead(2.0);
                  this.markExactly(at.x, at.y, at.z, 2.2, 10, 1.4F, GateC2Fight.WARN, () -> {
                     Fx.shards(level, at.x, at.y + 0.4, at.z, 26, 0.8, 0.3, GateC2Fight.DUST);
                     this.sound(SoundEvents.CALCITE_BREAK, 2.0F, 0.5F);
                  });
               }
               if (this.age < 16 && this.age % 4 == 1) {
                  Vec3 at = this.ahead(2.0);
                  circle(level, at.x, at.y + 0.15, at.z, 2.2, GateC2Fight.WARN, 18);
               }
               if (this.age >= 66) {
                  this.done(20);
               }
            }
            case SHOULDER -> {
               if (this.age < 14) {
                  this.turn(hunter, 14);
               }
               if (this.age < 18 && this.age % 4 == 2) {
                  GateC2Fight.lane(level, this.position(), this.getYRot(), 6, 0.9);
               }
               if (this.age >= 18 && this.age < 27) {
                  this.lunge(0.66, -0.08);
                  if (this.age == 18) {
                     this.sound(SoundEvents.CALCITE_STEP, 1.6F, 0.5F);
                  }
                  for (ServerPlayer one : this.hunters(3)) {
                     if (!this.hit && flat(this.getX(), this.getZ(), one) < 1.5 && this.off(one) < 80 && Math.abs(one.getY() - this.getY()) < 2.2) {
                        this.hit = true;
                        if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.0F))) {
                           Fight.throwBack(one, this.getX(), this.getZ(), 3.0, 0.32);
                        }
                     }
                  }
               }
               if (this.parried) {
                  this.opened(34);
               } else if (this.age >= 52) {
                  this.done(24);
               }
            }
            default -> this.done(10);
         }
      }
   }

   // ---------------------------------------------------------------- a chipling

   public static final class Chipling extends GateC2Creature {
      public static final int LEAP = FIRST;
      private boolean hit;

      public Chipling(EntityType<? extends Chipling> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "chipling";
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gap <= 0 && distance < 4.4 && this.may()) {
            this.act(LEAP);
            return;
         }
         if (this.gap > 10 && distance < 3.4) {
            // it skitters off sideways between two leaps
            double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()) + (this.getId() % 2 == 0 ? 0.9 : -0.9);
            if (this.getNavigation().isDone()) {
               this.getNavigation().moveTo(hunter.getX() + Math.cos(a) * 5, this.getY(), hunter.getZ() + Math.sin(a) * 5, 1.25);
            }
            return;
         }
         this.stalk(hunter, 2.8, 1.15);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         ServerPlayer hunter = this.nearest();
         if (this.age == 1) {
            this.parried = false;
            this.hit = false;
            this.sound(SoundEvents.CALCITE_HIT, 1.0F, 1.7F);
         }
         if (this.age < 11) {
            this.turn(hunter, 24);
         }
         if (this.age == 5) {
            this.glint(level, 0.6);
         }
         if (this.age == 13) {
            this.lunge(0.72, 0.34);
         }
         if (this.age > 13 && this.age < 22 && !this.hit) {
            for (ServerPlayer one : this.hunters(2.4)) {
               if (!this.hit && this.distanceToSqr(one) < 1.8) {
                  this.hit = true;
                  if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.5F)) && this.random.nextInt(3) == 0) {
                     Wounds.add(one, Wounds.Kind.BLEED, this, 1);
                  }
               }
            }
         }
         if (this.parried) {
            // it was only splinters
            this.roomHurt(this.getMaxHealth());
            return;
         }
         if (this.age >= 32) {
            this.done(30);
         }
      }
   }

   // ---------------------------------------------------------------- a hand

   public static final class Hand extends GateC2Creature {
      public static final int WORK = FIRST, STAB = FIRST + 1, FLICK = FIRST + 2;
      private GateC2Fight.Figure at;
      private long angry, flick;

      public Hand(EntityType<? extends Hand> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "hand";
      }

      @Override
      protected void bothered() {
         this.angry = this.level().getGameTime() + 160;
         if (this.act() == WORK) {
            this.done(6);
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         long now = level.getGameTime();
         GateC2Fight house = this.house();
         if (house != null && now > this.angry && !house.full()) {
            // as long as there is work it has no eye for hunters
            GateC2Fight.Figure best = house.best(this, 26, this.group() >= 100 ? 1 : this.group());
            if (best != null) {
               if (best.far(this) < 2.6) {
                  this.at = best;
                  this.getNavigation().stop();
                  this.act(WORK);
               } else if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
                  this.getNavigation().moveTo(best.prop.getX(), best.prop.getY(), best.prop.getZ(), 1.0);
               }
               return;
            }
         }
         if (this.gap <= 0 && distance < 6) {
            if (now > this.flick && distance < 3.4 && this.may()) {
               this.flick = now + 120;
               this.act(FLICK);
               return;
            }
            if (distance < 3 && this.may()) {
               this.act(STAB);
               return;
            }
         }
         this.stalk(hunter, this.gap > 14 ? 4.2 : 2.4, 1.0);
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
         switch (act) {
            case WORK -> {
               GateC2Fight house = this.house();
               if (house == null || this.at == null || this.at.place.figure != this.at) {
                  this.done(6);
                  return;
               }
               this.face(this.at.prop.getX(), this.at.prop.getZ(), 18);
               if (this.age % 20 == 4) {
                  house.works(this.at);
               }
               if (this.age % 10 == 0) {
                  Vec3 p = this.at.prop.position();
                  house.chips(p.x, p.y + 1.2, p.z, 4, 0.3);
                  this.sound(SoundEvents.CALCITE_HIT, 0.9F, 1.3F);
               }
               if (this.age >= 100) {
                  house.advance(this.at);
                  this.done(10);
               }
            }
            case STAB -> {
               if (this.age < 11) {
                  this.turn(hunter, 22);
               }
               if (this.age == 6) {
                  this.glint(level, 1.0);
               }
               if (this.age == 14) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, 1.5F);
                  this.lunge(0.42, 0);
                  this.swing(3.2, 60.0F, 0.8F);
               }
               if (this.parried) {
                  this.opened(28);
               } else if (this.age >= 36) {
                  this.done(24);
               }
            }
            case FLICK -> {
               if (this.age < 13) {
                  this.turn(hunter, 16);
               }
               if (this.age >= 3 && this.age < 20 && this.age % 4 == 3) {
                  GateC2Fight.cone(level, this.position(), this.getYRot(), 3.6, 80);
               }
               if (this.age == 20) {
                  this.sound(SoundEvents.CROSSBOW_SHOOT, 1.2F, 0.6F);
                  for (ServerPlayer one : this.hunters(5)) {
                     if (flat(this.getX(), this.getZ(), one) <= 3.6 && this.off(one) <= 40 && Math.abs(one.getY() - this.getY()) < 2.5 && this.burnt(one, 0.6F)) {
                        Fight.throwBack(one, this.getX(), this.getZ(), 5.0, 0.38);
                     }
                  }
               }
               if (this.age >= 46) {
                  this.done(24);
               }
            }
            default -> this.done(10);
         }
      }
   }

   // ---------------------------------------------------------------- the Likeness: the elite

   public static final class Likeness extends GateC2Creature {
      public static final int SHAWL = FIRST, FACES = FIRST + 1, EMBRACE = FIRST + 2;
      private long faces, embrace;

      public Likeness(EntityType<? extends Likeness> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "likeness";
      }

      @Override
      protected int waking() {
         return 34;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.6F, 0.5F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         long now = level.getGameTime();
         if (this.gap <= 0) {
            if (now > this.faces && distance < 14 && distance > 3 && this.may()) {
               this.faces = now + 170;
               this.act(FACES);
               return;
            }
            if (now > this.embrace && distance < 6 && this.may()) {
               this.embrace = now + 200;
               this.act(EMBRACE);
               return;
            }
            if (distance < 3.6 && this.may()) {
               this.act(SHAWL);
               return;
            }
         }
         this.stalk(hunter, 2.8, 1.0);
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
         switch (act) {
            case SHAWL -> {
               if (this.age < 13) {
                  this.turn(hunter, 18);
               }
               if (this.age == 7) {
                  this.glint(level, 2.0);
               }
               if (this.age == 16) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.6F);
                  Fx.slash(level, this.ahead(2).x, this.getY() + 1.6, this.ahead(2).z, 2, 0.3, GateC2Fight.ROSE);
                  this.swing(3.8, 200.0F, 1.0F);
               }
               if (this.parried) {
                  this.opened(34);
               } else if (this.age >= 44) {
                  this.done(24);
               }
            }
            case FACES -> {
               this.turn(hunter, 6);
               if (this.age == 1) {
                  this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.8F, 0.5F);
                  var all = this.hunters(18);
                  for (int i = 0; i < 3; i++) {
                     Vec3 at = all.isEmpty() ? this.ahead(4 + i * 2) : all.get(i % all.size()).position();
                     if (i > 0 && !all.isEmpty()) {
                        double a = this.random.nextDouble() * Math.PI * 2;
                        at = at.add(Math.cos(a) * 2.8, 0, Math.sin(a) * 2.8);
                     }
                     Vec3 to = at;
                     this.markExactly(to.x, to.y, to.z, 1.7, 26 + i * 5, 0.9F, GateC2Fight.WARN, () -> {
                        Fx.shards(level, to.x, to.y + 0.4, to.z, 18, 0.5, 0.3, GateC2Fight.DUST);
                        level.playSound(null, to.x, to.y, to.z, SoundEvents.DECORATED_POT_SHATTER, net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, 0.8F);
                     });
                  }
               }
               if (this.age >= 66) {
                  this.done(20);
               }
            }
            case EMBRACE -> {
               if (this.age < 24) {
                  this.turn(hunter, 5);
                  if (this.age > 6) {
                     Vec3 to = this.ahead(1).subtract(this.position());
                     this.setDeltaMovement(to.x * 0.13, this.getDeltaMovement().y, to.z * 0.13);
                  }
               }
               if (this.age < 30 && this.age % 4 == 2) {
                  GateC2Fight.cone(level, this.position(), this.getYRot(), 3.0, 120);
               }
               if (this.age == 20) {
                  this.glint(level, 2.2);
               }
               if (this.age == 30) {
                  this.sound(SoundEvents.CALCITE_BREAK, 1.8F, 0.6F);
                  this.swing(2.6, 120.0F, 1.5F);
               }
               if (this.parried) {
                  this.opened(40);
               } else if (this.age >= 66) {
                  this.done(24);
               }
            }
            default -> this.done(10);
         }
      }
   }
}
