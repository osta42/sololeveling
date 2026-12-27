package com.sololeveling;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The three common things that were dropped in the maze of gate a6 and never fetched: a rag doll, a pair of shears, a pincushion. */
public final class GateA6Creatures {
   private GateA6Creatures() {
   }

   // ---------------------------------------------------------------- Moppet

   /** A rag doll as large as a child. It never comes straight: always round to the back. */
   public static class Moppet extends GateA6Creature {
      public static final int POUNCE = FIRST, FLAIL = FIRST + 1;
      /** When it leaves the ground, for its art too. */
      public static final int LEAPS = 15;
      static final double FAR = 6;

      public Moppet(EntityType<? extends Moppet> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "moppet";
      }

      @Override
      protected int waking() {
         return 24;
      }

      @Override
      protected int dying() {
         return 26;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.WOOL_PLACE, 1.4F, .6F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean may = this.mayStrike();
         // how far off the hunter's back it stands
         double look = Math.toRadians(hunter.getYRot()), bx = Math.sin(look), bz = -Math.cos(look), dx = this.getX() - hunter.getX(), dz = this.getZ() - hunter.getZ(), l = Math.max(.1, Math.hypot(dx, dz));
         boolean behind = (dx * bx + dz * bz) / l > .2;
         if (distance < 9 && !behind && this.hasLineOfSight(hunter)) {
            if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
               double side = dx * -bz + dz * bx > 0 ? 1 : -1, a = Math.atan2(bz, bx) + side * .7;
               Vec3 at = hunter.position().add(Math.cos(a) * 4.6, 0, Math.sin(a) * 4.6);
               if (Double.isNaN(ground(level, at.x, at.y, at.z, 2)) || !this.getNavigation().moveTo(at.x, at.y, at.z, 1.15)) {
                  this.stalk(hunter, 3.6, 1);
               }
            }
         } else if (!may && distance < 9) {
            this.circleRound(hunter, 6, 1);
         } else {
            this.stalk(hunter, 2.4, 1);
         }
         if (this.tickCount % 9 == this.getId() % 9 && this.walkAnimation.speed() > .2F) {
            this.sound(SoundEvents.WOOL_STEP, .5F, 1.1F);
         }
         if (this.gap > 0 || !may || !this.hasLineOfSight(hunter)) {
            return;
         }
         if (distance < 2.8 && this.ready(FLAIL)) {
            this.start(FLAIL, 100);
         } else if (distance > 2.4 && distance < FAR && this.ready(POUNCE) && (behind || this.tickCount % 40 == 0)) {
            this.start(POUNCE, 70);
         }
      }

      @Override
      protected void strike(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         this.getNavigation().stop();
         if (act == FLAIL) {
            if (this.age % 3 == 1 && this.age < 20) {
               circle(level, this.getX(), this.getY() + .15, this.getZ(), 2.8, YELLOW, 16);
            }
            if (this.age == 12 || this.age == 20) {
               this.turned = false;
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, 1.2F);
               this.swing(2.8, 360, .6F);
               if (this.turned) {
                  this.open(40);
               }
            } else if (this.age > 30) {
               this.done(18);
            }
            return;
         }
         if (this.age < LEAPS) {
            if (hunter != null && this.age < 11) {
               this.face(hunter.getX(), hunter.getZ(), 16);
            }
            if (this.age % 3 == 1) {
               lane(level, this.position(), this.getYRot(), FAR, 1.4, YELLOW);
            }
            if (this.age == 2) {
               this.sound(SoundEvents.WOOL_BREAK, 1.2F, .7F);
            }
            return;
         }
         if (this.age == LEAPS) {
            this.lunge(.95, .34);
            this.sound(SoundEvents.WOOL_FALL, 1.3F, .7F);
            return;
         }
         if (this.age < LEAPS + 9) {
            for (ServerPlayer one : this.hunters(3)) {
               if (!one.getBoundingBox().inflate(.35).intersects(this.getBoundingBox())) {
                  continue;
               }
               boolean hit = Fight.hurt(one, this.damageSources().mobAttack(this), this.power(.8F));
               Vec3 v = this.getDeltaMovement();
               this.setDeltaMovement(-v.x * .3, .2, -v.z * .3);
               if (this.turned) {
                  this.open(45);
               } else {
                  if (hit) {
                     Fight.throwBack(one, this.getX(), this.getZ(), 2.5, .25);
                  }
                  this.done(26);
               }
               return;
            }
         } else if (this.onGround() || this.age > LEAPS + 24) {
            // on its face
            this.open(18);
         }
      }

      @Override
      protected boolean airborne() {
         return this.act() == POUNCE && this.age >= LEAPS;
      }
   }

   // ---------------------------------------------------------------- Snips

   /** Garden shears that walk like a heron. */
   public static class Snips extends GateA6Creature {
      public static final int SNAP = FIRST, CUT = FIRST + 1;
      public static final int RUNS = 20, SHUTS = 30;
      static final double LONG = 9;
      private double wayYaw;
      private boolean cut;

      public Snips(EntityType<? extends Snips> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "snips";
      }

      @Override
      protected int waking() {
         return 26;
      }

      @Override
      protected int dying() {
         return 24;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.SHEEP_SHEAR, 1.4F, .6F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean may = this.mayStrike();
         if (!may && distance < 9) {
            this.circleRound(hunter, 7, 1);
         } else {
            this.stalk(hunter, 2.8, 1);
         }
         if (this.tickCount % 14 == this.getId() % 14 && this.walkAnimation.speed() > .2F) {
            this.sound(SoundEvents.CHAIN_STEP, .6F, 1.6F);
         }
         if (this.gap > 0 || !may) {
            return;
         }
         if (distance > 4 && distance < LONG && this.ready(CUT) && this.off(hunter) < 30 && this.hasLineOfSight(hunter)) {
            this.start(CUT, 150);
         } else if (distance < 3.3 && this.ready(SNAP)) {
            this.start(SNAP, 45);
         }
      }

      @Override
      protected void strike(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         this.getNavigation().stop();
         if (act == SNAP) {
            if (hunter != null && this.age < 9) {
               this.face(hunter.getX(), hunter.getZ(), 10);
            }
            if (this.age == 3 || this.age == 7 || this.age == 11) {
               for (int k = -3; k <= 3; k++) {
                  Vec3 d = way(this.getYRot() + k * 10);
                  circle(level, this.getX() + d.x * 3.4, this.getY() + .15, this.getZ() + d.z * 3.4, .12, YELLOW, 1);
               }
            }
            if (this.age == 13) {
               this.sound(SoundEvents.SHEEP_SHEAR, 1.6F, .8F);
               this.swing(3.4, 70, .9F);
               if (this.turned) {
                  // jammed
                  this.sound(SoundEvents.ANVIL_LAND, .6F, 1.7F);
                  this.open(45);
               }
            } else if (this.age > 24) {
               this.done(16);
            }
            return;
         }
         if (this.age <= RUNS) {
            if (hunter != null && this.age < 14) {
               this.face(hunter.getX(), hunter.getZ(), 8);
            }
            this.wayYaw = this.getYRot();
            this.cut = false;
            if (this.age % 3 == 1) {
               lane(level, this.position(), this.wayYaw, LONG, 1.8, YELLOW);
            }
            if (this.age == 4) {
               this.sound(SoundEvents.TRIDENT_RETURN, 1, 1.5F);
            }
            return;
         }
         Vec3 d = way(this.wayYaw);
         if (this.age <= SHUTS) {
            if (this.age == RUNS + 1) {
               this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), .8F, 1.6F);
            }
            this.setDeltaMovement(d.x * .92, this.getDeltaMovement().y, d.z * .92);
            this.setYRot((float)this.wayYaw);
            this.yBodyRot = this.yHeadRot = this.getYRot();
            for (ServerPlayer one : this.hunters(3)) {
               if (!this.cut && inLane(this, java.util.List.of(one), this.wayYaw, 1.8, 1.8).contains(one)) {
                  this.cut = true;
                  this.sound(SoundEvents.SHEEP_SHEAR, 1.6F, .7F);
                  boolean hit = Fight.hurt(one, this.damageSources().mobAttack(this), this.power(.8F));
                  if (this.turned) {
                     this.setDeltaMovement(d.x * .3, .1, d.z * .3);
                     this.open(50);
                     return;
                  }
                  if (hit) {
                     Wounds.add(one, Wounds.Kind.BLEED, this, 1);
                     Fight.throwBack(one, this.getX(), this.getZ(), 2.5, .25);
                  }
               }
            }
            if (this.horizontalCollision) {
               // both points in the hedge
               this.sound(SoundEvents.AZALEA_LEAVES_BREAK, 1.4F, .8F);
               this.open(35);
            }
            return;
         }
         if (this.age == SHUTS + 1 && !this.cut) {
            this.sound(SoundEvents.SHEEP_SHEAR, 1.4F, .8F);
         }
         if (this.age > SHUTS + 12) {
            this.done(22);
         }
      }
   }

   // ---------------------------------------------------------------- Pincushion

   /** A velvet cushion on four stub feet, full of pins with glass heads. */
   public static class Pincushion extends GateA6Creature {
      public static final int VOLLEY = FIRST, BRISTLE = FIRST + 1;
      public static final int SHOOTS = 18, OUT = 16;
      static final double LONG = 12;

      public Pincushion(EntityType<? extends Pincushion> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "pincushion";
      }

      @Override
      protected int waking() {
         return 20;
      }

      @Override
      protected int dying() {
         return 24;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.WOOL_FALL, 1.4F, .7F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean sees = this.hasLineOfSight(hunter);
         if (sees && distance < 6.5) {
            this.withdraw(hunter, 5, 1.35);
         } else {
            this.stalk(hunter, 10, 1);
         }
         if (this.gap > 0 || !sees) {
            return;
         }
         if (distance < 3 && this.ready(BRISTLE)) {
            this.start(BRISTLE, 130);
         } else if (distance > 4 && distance < LONG + 1 && this.ready(VOLLEY) && this.mayStrike()) {
            this.start(VOLLEY, 80);
         }
      }

      private static double line(int k) {
         return (k - 2) * 13;
      }

      @Override
      protected void strike(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         this.getNavigation().stop();
         if (act == VOLLEY) {
            if (hunter != null && this.age < 12) {
               this.face(hunter.getX(), hunter.getZ(), 14);
            }
            if (this.age < SHOOTS && this.age % 4 == 1) {
               Vec3 o = this.position().add(0, .2, 0);
               for (int k = 0; k < 5; k++) {
                  GateA6Creature.line(level, o, o.add(way(this.getYRot() + line(k)).scale(LONG)), YELLOW, .9F, .6);
               }
            }
            if (this.age == SHOOTS) {
               this.sound(SoundEvents.ARROW_SHOOT, 1.4F, 1.6F);
               java.util.Set<ServerPlayer> hit = new java.util.HashSet<>();
               for (int k = 0; k < 5; k++) {
                  for (ServerPlayer one : inLane(this, this.hunters(LONG + 2), this.getYRot() + line(k), LONG, .7)) {
                     GateA6Hedges hedges = this.hedges();
                     if (hedges != null && !hedges.clear(this.stage.x(this.getX()), this.stage.z(this.getZ()), this.stage.x(one.getX()), this.stage.z(one.getZ()), 0) || !this.hasLineOfSight(one)) {
                        continue;
                     }
                     boolean first = hit.add(one);
                     if (first && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(.5F))) {
                        Wounds.add(one, Wounds.Kind.BLEED, this, 1);
                     }
                  }
               }
               if (this.turned) {
                  this.open(40);
               }
            } else if (this.age > SHOOTS + 14) {
               this.done(30);
            }
            return;
         }
         if (this.age < OUT) {
            if (this.age % 3 == 1) {
               circle(level, this.getX(), this.getY() + .15, this.getZ(), 2.6, YELLOW, 18);
            }
            return;
         }
         if (this.age == OUT) {
            this.sound(SoundEvents.ARROW_SHOOT, 1.4F, 1.2F);
            for (ServerPlayer one : this.hunters(5)) {
               if (flat(this.getX(), this.getZ(), one) <= 2.9 && Math.abs(one.getY() - this.getY()) < 2.4 && this.burnt(one, .7F)) {
                  Fight.throwBack(one, this.getX(), this.getZ(), 3, .3);
               }
            }
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.LIGHT_GRAY_WOOL.defaultBlockState()), this.getX(), this.getY() + .8, this.getZ(), 20, .4, .3, .4, .1);
         } else if (this.age > OUT + 8) {
            // bald
            this.open(40);
         }
      }
   }
}
