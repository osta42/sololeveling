package com.sololeveling;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The three common hands of gate a7: a coat with nobody in it, a lantern with wings, and a coil of rope that has stood up. */
public final class GateA7Creatures {
   private GateA7Creatures() {
   }

   // ---------------------------------------------------------------- Slicker

   /** An oilskin with a small flame between hat and collar, and a boat-hook in its gloves. */
   public static class Slicker extends GateA7Creature {
      public static final int GAFF = FIRST, FISH = FIRST + 1;
      static final double LONG = 6;
      private double wayYaw;

      public Slicker(EntityType<? extends Slicker> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "slicker";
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
         this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.4F, .6F);
         this.sound(SoundEvents.FLINTANDSTEEL_USE, .6F, 1.2F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean may = this.mayStrike();
         if (!may && distance < 9) {
            this.circleRound(hunter, 6.5, 1);
         } else {
            this.stalk(hunter, 2.7, 1);
         }
         if (this.tickCount % 12 == this.getId() % 12 && this.walkAnimation.speed() > .2F) {
            this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), .5F, .7F);
         }
         if (this.gap > 0 || !may) {
            return;
         }
         if (distance < 5.6 && distance > 3 && this.off(hunter) < 25 && this.ready(FISH) && this.hasLineOfSight(hunter)) {
            this.start(FISH, 160);
         } else if (distance < 3.3 && this.ready(GAFF)) {
            this.start(GAFF, 50);
         }
      }

      @Override
      protected void strike(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         this.getNavigation().stop();
         if (act == GAFF) {
            if (hunter != null && this.age < 9) {
               this.face(hunter.getX(), hunter.getZ(), 10);
            }
            if (this.age == 4 || this.age == 8) {
               for (int k = -3; k <= 3; k++) {
                  Vec3 d = way(this.getYRot() + k * 13);
                  circle(level, this.getX() + d.x * 3.4, this.getY() + .15, this.getZ() + d.z * 3.4, .12, ORANGE, 1);
               }
            }
            if (this.age == 13) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, .8F);
               this.swing(3.4, 90, .9F);
               if (this.turned) {
                  this.open(40);
               }
            } else if (this.age > 24) {
               this.done(16);
            }
            return;
         }
         // it lays the hook out on the planks, long, and draws it home
         if (this.age < 13 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 7);
         }
         if (this.age <= 18) {
            this.wayYaw = this.getYRot();
            if (this.age % 3 == 1) {
               lane(level, this.position(), this.wayYaw, LONG, 1.6, ORANGE);
            }
            if (this.age == 5) {
               this.sound(SoundEvents.CHAIN_STEP, 1.2F, .7F);
            }
         }
         if (this.age == 18) {
            this.sound(SoundEvents.FISHING_BOBBER_THROW, 1.4F, .5F);
            for (ServerPlayer one : inLane(this, this.hunters(9), this.wayYaw, LONG, 1.6)) {
               boolean hit = Fight.hurt(one, this.damageSources().mobAttack(this), this.power(.5F));
               if (this.turned) {
                  // pulled off its own feet
                  Vec3 d = way(this.wayYaw);
                  this.setDeltaMovement(d.x * .35, .2, d.z * .35);
                  this.open(50);
                  return;
               }
               if (hit) {
                  Wounds.add(one, Wounds.Kind.BLEED, this, 1);
                  // drawn to where it stands, and then the pole's end
                  double far = flat(this.getX(), this.getZ(), one);
                  Fight.throwBack(one, one.getX() * 2 - this.getX(), one.getZ() * 2 - this.getZ(), Math.max(.5, far - 1.8), .2);
                  this.sound(SoundEvents.FISHING_BOBBER_RETRIEVE, 1.4F, .6F);
               }
            }
         }
         if (this.age == 25 || this.age == 29) {
            Vec3 at = this.ahead(1.6);
            circle(level, at.x, at.y + .15, at.z, 1.2, ORANGE, 12);
         }
         if (this.age == 32) {
            this.swing(2.6, 100, .6F);
            if (this.turned) {
               this.open(40);
            }
         } else if (this.age > 42) {
            this.done(20);
         }
      }
   }

   // ---------------------------------------------------------------- Lampwing

   /** A storm lantern on two wings of sailcloth. Asleep it hangs among real ones; it is the one that does not swing. */
   public static class Lampwing extends GateA7Creature {
      public static final int SWOOP = FIRST, WICK = FIRST + 1;
      private double wayX, wayY, wayZ, round;

      public Lampwing(EntityType<? extends Lampwing> type, Level level) {
         super(type, level);
         this.round = this.getId() * 2.4;
      }

      @Override
      public String shape() {
         return "lampwing";
      }

      @Override
      protected boolean airborne() {
         return true;
      }

      @Override
      protected int waking() {
         return 20;
      }

      @Override
      protected int dying() {
         return 22;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.setNoGravity(true);
         this.sound(SoundEvents.LANTERN_HIT, 1.2F, 1.3F);
      }

      private void fly(Vec3 to, double speed, double ease) {
         Vec3 d = to.subtract(this.position());
         double l = Math.max(.001, d.length()), v = Math.min(speed, l * .2);
         this.setDeltaMovement(this.getDeltaMovement().lerp(d.scale(v / l), ease));
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.fallDistance = 0;
         if (this.act() == WAKE) {
            this.setDeltaMovement(0, .12, 0);
         } else if (this.act() == REEL) {
            this.setDeltaMovement(this.getDeltaMovement().scale(.8));
         }
      }

      private int busy() {
         return (int)this.level().getEntitiesOfClass(Lampwing.class, this.getBoundingBox().inflate(28)).stream().filter(f -> f != this && f.isAlive() && f.act() >= FIRST && f.act() != OPEN).count();
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.round += .032 * (this.getId() % 2 == 0 ? 1 : -1);
         double far = 6 + this.getId() % 4, high = 3 + (this.getId() % 3) * .4 + Math.sin(this.tickCount * .07) * .5;
         this.fly(new Vec3(hunter.getX() + Math.cos(this.round) * far, hunter.getY() + high, hunter.getZ() + Math.sin(this.round) * far), .5, .15);
         this.face(hunter.getX(), hunter.getZ(), 12);
         if (this.tickCount % 19 == this.getId() % 19) {
            this.sound(SoundEvents.WOOL_STEP, .7F, .6F);
         }
         if (this.gap > 0 || distance > 13 || this.busy() >= (this.gate() == null ? 1 : this.gate().party) || !this.hasLineOfSight(hunter)) {
            return;
         }
         if (this.ready(WICK) && this.random.nextInt(3) == 0) {
            this.start(WICK, 170);
         } else if (this.ready(SWOOP)) {
            this.start(SWOOP, 90);
         }
      }

      @Override
      protected void strike(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (hunter == null) {
            this.done(20);
            return;
         }
         if (act == SWOOP) {
            if (this.age <= 15) {
               this.setDeltaMovement(this.getDeltaMovement().scale(.6));
               if (this.age <= 11) {
                  Vec3 d = hunter.position().add(0, 1, 0).subtract(this.position()).normalize();
                  this.wayX = d.x;
                  this.wayY = d.y;
                  this.wayZ = d.z;
                  this.face(hunter.getX(), hunter.getZ(), 40);
               }
               if (this.age % 3 == 1 && this.age > 3) {
                  line(level, this.position().add(0, .4, 0), this.position().add(this.wayX * 13, this.wayY * 13 + .4, this.wayZ * 13), ORANGE, .9F, .6);
               }
               if (this.age == 4) {
                  this.sound(SoundEvents.LANTERN_HIT, 1.3F, 1.6F);
               }
               return;
            }
            if (this.age == 16) {
               this.sound(SoundEvents.PHANTOM_SWOOP, .8F, 1.4F);
            }
            this.setDeltaMovement(this.wayX * 1.15, this.wayY * 1.15, this.wayZ * 1.15);
            for (ServerPlayer one : this.hunters(3)) {
               if (one.getBoundingBox().inflate(.45).intersects(this.getBoundingBox())) {
                  boolean hit = Fight.hurt(one, this.damageSources().mobAttack(this), this.power(.6F));
                  if (this.turned) {
                     this.down(45);
                     return;
                  }
                  if (hit) {
                     Fight.throwBack(one, this.getX() - this.wayX, this.getZ() - this.wayZ, this.throwing(), .25);
                  }
                  this.done(30);
                  return;
               }
            }
            if (this.horizontalCollision || this.verticalCollision) {
               this.down(24);
            } else if (this.age > 27) {
               this.done(24);
            }
            return;
         }
         // it hangs over a head, ticking, and lets its wick drop
         if (this.age < 22) {
            this.fly(new Vec3(hunter.getX(), hunter.getY() + 4.4, hunter.getZ()), .8, .4);
            if (this.age % 5 == 0) {
               this.sound(SoundEvents.LANTERN_HIT, 1, 1.7F + this.age * .01F);
            }
            return;
         }
         this.setDeltaMovement(this.getDeltaMovement().scale(.5));
         if (this.age == 22) {
            double y = ground(level, this.getX(), this.getY() - 4, this.getZ(), 5);
            if (Double.isNaN(y)) {
               this.done(20);
               return;
            }
            double x = this.getX(), z = this.getZ();
            this.markExactly(x, y, z, 1.8, 24, .8F, ORANGE, () -> {
               this.level().playSound(null, x, y, z, SoundEvents.FIRECHARGE_USE, net.minecraft.sounds.SoundSource.HOSTILE, 1.1F, .8F);
               this.patch(x, y, z, 1.6, 50, false);
            });
         } else if (this.age > 48) {
            this.done(30);
         }
      }

      /** Down on the deck, its wings over it. */
      private void down(int ticks) {
         this.flat();
         this.open(ticks);
      }

      @Override
      protected void flat() {
         this.setNoGravity(false);
         this.setDeltaMovement(0, .1, 0);
         this.sound(SoundEvents.LANTERN_BREAK, 1.1F, .8F);
      }

      @Override
      protected void closed() {
         this.setNoGravity(true);
      }
   }

   // ---------------------------------------------------------------- Bight

   /** A coil that has stood up, its free end raised, a hook at the tip. */
   public static class Bight extends GateA7Creature {
      public static final int LASH = FIRST, UNDER = FIRST + 1, TURN_ROUND = FIRST + 2;
      /** The moments of going under, for its art too. */
      public static final int DOWN = 9, MARK = 15, UP = MARK + 26;
      private double toX, toZ;
      private boolean landed;

      public Bight(EntityType<? extends Bight> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "bight";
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
         this.sound(SoundEvents.LEASH_KNOT_PLACE, 1.4F, .6F);
      }

      @Override
      protected boolean untouched(DamageSource source) {
         return this.act() == UNDER && this.age > DOWN && this.age < UP || super.untouched(source);
      }

      @Override
      protected boolean canReel() {
         return super.canReel() && this.act() != UNDER;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean may = this.mayStrike();
         if (!may && distance < 8) {
            this.circleRound(hunter, 6, .9);
         } else {
            this.stalk(hunter, 2.6, 1);
         }
         if (this.tickCount % 10 == 0 && this.walkAnimation.speed() > .15F) {
            this.sound(SoundEvents.WOOL_STEP, .7F, .7F);
         }
         if (this.gap > 0 || !may) {
            return;
         }
         if (distance < 2.9 && this.ready(TURN_ROUND) && Holds.can(hunter)) {
            this.start(TURN_ROUND, 200);
         } else if (distance > 4 && distance < 16 && this.ready(UNDER)) {
            this.start(UNDER, 170);
         } else if (distance < 3.6 && this.ready(LASH)) {
            this.start(LASH, 55);
         }
      }

      @Override
      protected void strike(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act != UNDER) {
            this.getNavigation().stop();
         }
         switch (act) {
            case LASH -> {
               if (hunter != null && this.age < 9) {
                  this.face(hunter.getX(), hunter.getZ(), 10);
               }
               if (this.age == 3) {
                  this.sound(SoundEvents.LEASH_KNOT_PLACE, 1.1F, .8F);
               }
               if (this.age == 5 || this.age == 9) {
                  for (int k = -2; k <= 2; k++) {
                     Vec3 d = way(this.getYRot() + k * 15);
                     circle(level, this.getX() + d.x * 3.8, this.getY() + .15, this.getZ() + d.z * 3.8, .12, ORANGE, 1);
                  }
               }
               if (this.age == 13) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, 1.2F);
                  this.swing(3.8, 70, .8F);
                  if (this.turned) {
                     this.open(45);
                  }
               } else if (this.age > 24) {
                  this.done(16);
               }
            }
            case UNDER -> this.under(level);
            default -> {
               if (this.age <= 18) {
                  this.landed = false;
                  Vec3 at = this.position();
                  if (hunter != null && this.age < 10) {
                     this.face(hunter.getX(), hunter.getZ(), 12);
                     this.toX = hunter.getX();
                     this.toZ = hunter.getZ();
                  }
                  if (this.age % 3 == 1) {
                     circle(level, this.toX, at.y + .15, this.toZ, 1.5, ORANGE, 16);
                  }
                  if (this.age == 18) {
                     this.sound(SoundEvents.LEASH_KNOT_PLACE, 1.6F, .7F);
                     for (ServerPlayer one : this.hunters(7)) {
                        if (flat(this.toX, this.toZ, one) < 1.7 && this.burnt(one, .3F) && Holds.seize(this, one, 24, 1.8, 1.2, held -> {
                           this.landed = true;
                           Holds.toss(this, held, 4, this.power(.5F));
                           Wounds.add(held, Wounds.Kind.UNMOORED, this, 1);
                        })) {
                           return;
                        }
                     }
                     this.done(26);
                  }
               } else if (this.landed || this.age > 50) {
                  Holds.drop(this);
                  this.done(24);
               } else if (Holds.of(this) == null) {
                  // a friend's blow has cut the loop
                  this.open(40);
               }
            }
         }
      }

      private void under(ServerLevel level) {
         if (this.age == 1) {
            this.getNavigation().stop();
            this.sound(SoundEvents.LEASH_KNOT_PLACE, 1.4F, .5F);
         }
         if (this.age == DOWN) {
            // the farthest one it can get to
            ServerPlayer far = null;
            for (ServerPlayer one : this.hunters(16)) {
               if (Math.abs(one.getY() - this.getY()) < 2.5 && (far == null || one.distanceToSqr(this) > far.distanceToSqr(this))) {
                  far = one;
               }
            }
            if (far == null) {
               this.done(10);
               return;
            }
            this.prey(far);
         }
         ServerPlayer hunter = this.nearest();
         if (this.age >= DOWN && this.age <= MARK && hunter != null) {
            this.toX = hunter.getX();
            this.toZ = hunter.getZ();
         }
         if (this.age == MARK) {
            double y = ground(level, this.toX, this.getY() + 1, this.toZ, 4);
            if (Double.isNaN(y)) {
               this.done(10);
               return;
            }
            double x = this.toX, z = this.toZ;
            this.markExactly(x, y, z, 1.7, UP - MARK, .9F, ORANGE, () -> {
               this.level().playSound(null, x, y, z, SoundEvents.WOOD_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, .6F);
               Fx.shards(level, x, y + .3, z, 14, .7, .4, WHITE);
            });
         }
         if (this.age > DOWN && this.age < UP) {
            double dx = this.toX - this.getX(), dz = this.toZ - this.getZ(), l = Math.hypot(dx, dz);
            double v = Math.min(.75, l * .3);
            this.setDeltaMovement(l < .1 ? 0 : dx / l * v, this.getDeltaMovement().y, l < .1 ? 0 : dz / l * v);
            this.face(this.toX, this.toZ, 40);
            if (this.age % 2 == 0) {
               level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SPRUCE_PLANKS.defaultBlockState()), this.getX(), this.getY() + .1, this.getZ(), 5, .5, .05, .5, .05);
            }
            if (this.age % 5 == 0) {
               this.sound(SoundEvents.WOOD_HIT, 1, .6F);
            }
         } else if (this.age >= UP + 2) {
            this.open(30);
         }
      }
   }
}
