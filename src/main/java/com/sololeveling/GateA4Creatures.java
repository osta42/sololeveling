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

/** The three common creatures of gate a4: a drawing that flies, a door that walks, and the thing that carries the bricks. */
public final class GateA4Creatures {
   private GateA4Creatures() {
   }

   // ---------------------------------------------------------------- Foldling

   /** A drawing folded into a swift. Asleep it is a sheet of paper that does not blow away. */
   public static class Foldling extends GateA4Creature {
      public static final int DART = FIRST, CUT = FIRST + 1;
      private double wayX, wayY, wayZ, round;

      public Foldling(EntityType<? extends Foldling> type, Level level) {
         super(type, level);
         this.round = this.getId() * 2.4;
      }

      @Override
      public String shape() {
         return "foldling";
      }

      @Override
      protected boolean airborne() {
         return true;
      }

      @Override
      protected int waking() {
         return 22;
      }

      @Override
      protected int dying() {
         return 26;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.setNoGravity(true);
         this.sound(SoundEvents.BOOK_PAGE_TURN, 1.2F, 1.4F);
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
            this.setDeltaMovement(0, .13, 0);
         } else if (this.act() == REEL) {
            this.setDeltaMovement(this.getDeltaMovement().scale(.8));
         }
      }

      private int diving() {
         return (int)this.level().getEntitiesOfClass(Foldling.class, this.getBoundingBox().inflate(28)).stream().filter(f -> f != this && f.isAlive() && f.act() >= FIRST && f.act() != OPEN).count();
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.round += .035 * (this.getId() % 2 == 0 ? 1 : -1);
         double far = 7 + this.getId() % 3, high = 3 + (this.getId() % 4) * .4 + Math.sin(this.tickCount * .06) * .6;
         Vec3 to = new Vec3(hunter.getX() + Math.cos(this.round) * far, hunter.getY() + high, hunter.getZ() + Math.sin(this.round) * far);
         this.fly(to, .52, .16);
         Vec3 v = this.getDeltaMovement();
         if (v.horizontalDistanceSqr() > .004) {
            this.face(this.getX() + v.x * 10, this.getZ() + v.z * 10, 12);
         }
         if (this.tickCount % 23 == this.getId() % 23) {
            this.sound(SoundEvents.BOOK_PAGE_TURN, .5F, 1.7F);
         }
         if (this.gap > 0 || distance > 13 || this.diving() >= 1 + (this.gate() == null ? 1 : this.gate().party) || !this.hasLineOfSight(hunter)) {
            return;
         }
         if (this.ready(CUT) && this.random.nextInt(3) == 0) {
            this.start(CUT, 150);
         } else if (this.ready(DART)) {
            this.start(DART, 90);
         }
      }

      @Override
      protected void strike(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (hunter == null) {
            this.done(20);
            return;
         }
         if (act == DART) {
            if (this.age <= 15) {
               this.setDeltaMovement(this.getDeltaMovement().scale(.6));
               if (this.age <= 11) {
                  Vec3 d = hunter.position().add(0, 1.0, 0).subtract(this.position()).normalize();
                  this.wayX = d.x;
                  this.wayY = d.y;
                  this.wayZ = d.z;
                  this.face(hunter.getX(), hunter.getZ(), 40);
               }
               if (this.age % 3 == 1 && this.age > 3) {
                  line(level, this.position().add(0, .3, 0), this.position().add(this.wayX * 14, this.wayY * 14 + .3, this.wayZ * 14), ORANGE, .9F, .6);
               }
               if (this.age == 4) {
                  this.sound(SoundEvents.BOOK_PUT, 1.2F, 1.8F);
               }
               return;
            }
            if (this.age == 16) {
               this.sound(SoundEvents.PHANTOM_SWOOP, .8F, 1.8F);
            }
            this.setDeltaMovement(this.wayX * 1.2, this.wayY * 1.2, this.wayZ * 1.2);
            for (ServerPlayer one : this.hunters(3)) {
               if (one.getBoundingBox().inflate(.45).intersects(this.getBoundingBox())) {
                  boolean hit = Fight.hurt(one, this.damageSources().mobAttack(this), this.power(.6F));
                  if (this.turned) {
                     this.crumple(45);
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
               this.crumple(24);
            } else if (this.age > 28) {
               this.done(24);
            }
            return;
         }
         // round the hunter once, close by, and then the edge of the paper
         double a = this.round + this.age * .32;
         this.fly(new Vec3(hunter.getX() + Math.cos(a) * 2, hunter.getY() + 1.1, hunter.getZ() + Math.sin(a) * 2), .85, .5);
         this.face(this.getX() - Math.sin(a) * 9, this.getZ() + Math.cos(a) * 9, 40);
         if (this.age % 5 == 0) {
            this.sound(SoundEvents.BOOK_PAGE_TURN, .9F, 1.2F + this.age * .03F);
         }
         if (this.age % 3 == 0) {
            circle(level, hunter.getX(), hunter.getY() + .15, hunter.getZ(), 2, ORANGE, 10);
         }
         if (this.age >= 26) {
            this.round = a;
            if (this.distanceTo(hunter) < 3) {
               boolean hit = Fight.hurt(hunter, this.damageSources().mobAttack(this), this.power(.5F));
               if (this.turned) {
                  this.crumple(45);
                  return;
               }
               if (hit) {
                  Wounds.add(hunter, Wounds.Kind.BLEED, this, 1);
                  this.sound(SoundEvents.SHEEP_SHEAR, .8F, 1.6F);
               }
            }
            this.done(30);
         }
      }

      private void crumple(int ticks) {
         this.setNoGravity(false);
         this.setDeltaMovement(0, .1, 0);
         this.sound(SoundEvents.BOOK_PUT, 1.4F, .7F);
         this.open(ticks);
      }

      @Override
      protected void closed() {
         this.setNoGravity(true);
      }

      @Override
      protected void tickDeath() {
         this.setNoGravity(true);
         if (this.deathTime > 6) {
            this.setDeltaMovement(Math.sin(this.deathTime * .4) * .08, .22, Math.cos(this.deathTime * .3) * .08);
         }
         super.tickDeath();
      }
   }

   // ---------------------------------------------------------------- Lintel

   /** A door frame that walks. Behind its door, when that stands open, there is sky; and what goes in there comes out elsewhere. */
   public static class Lintel extends GateA4Creature {
      public static final int SHUT = FIRST, SLAM = FIRST + 1, COME = FIRST + 2;
      private float stopped;

      public Lintel(EntityType<? extends Lintel> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "lintel";
      }

      @Override
      protected int waking() {
         return 26;
      }

      @Override
      protected int dying() {
         return 32;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.WOODEN_DOOR_OPEN, 1.3F, .6F);
      }

      @Override
      protected float takes(DamageSource source) {
         if (this.act() != SHUT || !(source.getEntity() instanceof ServerPlayer hunter)) {
            return 1.0F;
         }
         if (this.off(hunter) > 100) {
            this.flung(45);
            return 1.15F;
         }
         return .3F;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         boolean shut = !this.level().isClientSide && this.act() == SHUT;
         boolean hit = super.hurt(source, amount);
         if (shut && this.act() == SHUT) {
            this.stopped += amount * .7F;
            this.sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, .7F, .9F);
            if (this.stopped > this.getMaxHealth() * .15F) {
               this.flung(45);
            }
         }
         return hit;
      }

      private void flung(int ticks) {
         this.sound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, .7F, 1.2F);
         this.open(ticks);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean may = this.mayStrike();
         if (!may && distance < 8) {
            this.circleRound(hunter, 7, 1);
         } else {
            this.stalk(hunter, 2.4, 1);
         }
         if (this.tickCount % 11 == 0 && this.walkAnimation.speed() > .2F) {
            this.sound(SoundEvents.WOOD_STEP, .8F, .6F);
         }
         if (this.gap > 0) {
            return;
         }
         if (distance < 9 && distance > 2.6 && this.ready(SHUT) && this.random.nextInt(24) == 0) {
            this.stopped = 0;
            this.sound(SoundEvents.WOODEN_DOOR_CLOSE, 1.2F, .7F);
            this.start(SHUT, 260);
         } else if (may && distance < 5.6 && this.off(hunter) < 25 && this.ready(COME)) {
            this.sound(SoundEvents.WOODEN_DOOR_OPEN, 1.2F, .5F);
            this.start(COME, 200);
         } else if (may && distance < 3.1 && this.ready(SLAM)) {
            this.sound(SoundEvents.WOODEN_DOOR_OPEN, 1.1F, .8F);
            this.start(SLAM, 60);
         }
      }

      @Override
      protected void strike(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case SHUT -> {
               if (hunter != null) {
                  double d = flat(this.getX(), this.getZ(), hunter);
                  this.face(hunter.getX(), hunter.getZ(), 5);
                  if (d > 2.4 && this.tickCount % 8 == 0) {
                     this.getNavigation().moveTo(hunter, .7);
                  }
                  if (this.age > 20 && d < 3 && this.mayStrike()) {
                     this.start(SLAM, 60);
                     return;
                  }
               }
               if (this.age > 100) {
                  this.done(10);
               }
            }
            case SLAM -> {
               this.getNavigation().stop();
               if (hunter != null && this.age < 9) {
                  this.face(hunter.getX(), hunter.getZ(), 9);
               }
               if (this.age == 4 || this.age == 9) {
                  Vec3 at = this.ahead(1.8);
                  circle(level, at.x, at.y + .15, at.z, 1.5, ORANGE, 14);
               }
               if (this.age == 14) {
                  this.sound(SoundEvents.WOODEN_DOOR_CLOSE, 1.6F, .5F);
                  this.swing(3.2, 90, .9F);
                  if (this.turned) {
                     this.flung(40);
                  }
               } else if (this.age > 26) {
                  this.done(16);
               }
            }
            default -> {
               this.getNavigation().stop();
               if (this.age <= 22) {
                  if (hunter != null && this.age < 14) {
                     this.face(hunter.getX(), hunter.getZ(), 5);
                  }
                  if (this.age % 3 == 1) {
                     lane(level, this.position(), this.getYRot(), 6, 2.2, ORANGE);
                     Vec3 d = way(this.getYRot()), at = this.ahead(5.5);
                     level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 1.2, at.z, 0, -d.x, 0, -d.z, .35);
                  }
                  if (this.age == 8) {
                     this.sound(SoundEvents.BREEZE_INHALE, 1.2F, .8F);
                  }
                  if (this.age == 22) {
                     for (ServerPlayer one : inLane(this, this.hunters(9), this.getYRot(), 6, 2.2)) {
                        boolean hit = Fight.hurt(one, this.damageSources().mobAttack(this), this.power(.4F));
                        if (this.turned) {
                           this.flung(50);
                           return;
                        }
                        if (hit && Holds.seize(this, one, 20, .1, .1, this::through)) {
                           break;
                        }
                     }
                  }
                  return;
               }
               if (this.age > 24 && Holds.of(this) == null) {
                  if (this.age < 40) {
                     // a friend's blow, or nobody came in
                     this.flung(this.age < 27 ? 10 : 40);
                  } else {
                     this.done(20);
                  }
               } else if (this.age > 60) {
                  Holds.drop(this);
                  this.done(20);
               }
            }
         }
      }

      /** Out at another door, if another stands open anywhere near; else out at the back of this one. */
      private void through(ServerPlayer hunter) {
         Lintel other = null;
         for (Lintel one : this.level().getEntitiesOfClass(Lintel.class, this.getBoundingBox().inflate(18))) {
            if (one != this && one.isAlive() && !one.asleep() && one.act() != OPEN && (other == null || this.random.nextBoolean())) {
               other = one;
            }
         }
         Vec3 to = null;
         if (other != null) {
            Vec3 out = other.ahead(1.4);
            if (!Double.isNaN(ground(this.level(), out.x, out.y, out.z, 2)) && !Double.isNaN(ground(this.level(), other.ahead(5).x, out.y, other.ahead(5).z, 2))) {
               hunter.teleportTo((ServerLevel)this.level(), out.x, out.y + .1, out.z, other.getYRot(), 0);
               other.sound(SoundEvents.WOODEN_DOOR_OPEN, 1.4F, .9F);
               to = other.ahead(6);
            }
         }
         if (to == null) {
            Vec3 back = this.ahead(-1.4), far = this.ahead(-6);
            boolean floor = !Double.isNaN(ground(this.level(), far.x, far.y, far.z, 3)) && !Double.isNaN(ground(this.level(), back.x, back.y, back.z, 2));
            if (floor) {
               hunter.teleportTo((ServerLevel)this.level(), back.x, back.y + .1, back.z, this.getYRot() + 180, 0);
            }
            to = floor ? far : this.ahead(5);
         }
         Fight.fling(hunter, to, .8);
         Fight.hurt(hunter, Fight.area(this), this.power(.5F));
         Wounds.add(hunter, Wounds.Kind.UNMOORED, this, 1);
         this.sound(SoundEvents.WOODEN_DOOR_CLOSE, 1.5F, .6F);
      }
   }

   // ---------------------------------------------------------------- Hod

   /** The hod that carries the bricks, on two stilts of scaffold tube. It throws them; when it has tipped them all out it runs. */
   public static class Hod extends GateA4Creature {
      public static final int LAY = FIRST, THREE = FIRST + 1, TIP = FIRST + 2, RUN = FIRST + 3;
      /** A flag: its trough is empty. */
      public static final int EMPTY = 0;
      private Vec3 aim;

      public Hod(EntityType<? extends Hod> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "hod";
      }

      @Override
      protected int dying() {
         return 26;
      }

      @Override
      protected float takes(DamageSource source) {
         return this.flag(EMPTY) ? 1.34F : 1.0F;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (distance < 7 && distance > 3.4) {
            this.withdraw(hunter, 5, 1.1);
         } else if (distance > 15 || !this.hasLineOfSight(hunter)) {
            this.stalk(hunter, 12, 1);
         } else if (distance > 3.4) {
            this.getNavigation().stop();
            this.face(hunter.getX(), hunter.getZ(), 14);
         }
         if (this.tickCount % 9 == 0 && this.walkAnimation.speed() > .2F) {
            this.sound(SoundEvents.SCAFFOLDING_STEP, .8F, .9F);
         }
         if (this.gap > 0) {
            return;
         }
         if (distance < 3.6 && this.ready(TIP)) {
            this.start(TIP, 130);
         } else if (distance < 20 && this.hasLineOfSight(hunter) && this.mayStrike()) {
            if (this.ready(THREE) && distance > 6) {
               this.start(THREE, 150);
            } else if (this.ready(LAY)) {
               this.start(LAY, 60);
            }
         }
      }

      private Vec3 trough() {
         return this.position().add(0, 2.1, 0);
      }

      private void brick(Vec3 to, float size, float power, double radius) {
         double ticks = Math.ceil(Math.max(6, to.subtract(this.position()).horizontalDistance() / 1.1));
         this.markExactly(to.x, to.y, to.z, radius, (int)ticks, 0, ORANGE, null);
         Fight.hurl(this, this.trough(), to, Blocks.BRICKS.defaultBlockState(), size, this.power(power), radius);
      }

      @Override
      protected void strike(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (hunter == null) {
            this.done(20);
            return;
         }
         switch (act) {
            case LAY -> {
               this.getNavigation().stop();
               this.face(hunter.getX(), hunter.getZ(), 18);
               if (this.age == 2) {
                  this.sound(SoundEvents.MUD_BRICKS_HIT, 1.4F, .8F);
               }
               if (this.age == 14) {
                  this.brick(hunter.position(), .55F, .8F, 1.5);
                  this.sound(SoundEvents.SNOWBALL_THROW, 1, .6F);
               } else if (this.age > 24) {
                  this.done(20);
               }
            }
            case THREE -> {
               this.getNavigation().stop();
               if (this.age <= 24) {
                  if (this.age < 10 || this.aim == null) {
                     this.aim = hunter.position();
                  }
                  this.face(this.aim.x, this.aim.z, 18);
                  if (this.age % 8 == 3) {
                     this.sound(SoundEvents.SCAFFOLDING_PLACE, 1.2F, .7F);
                  }
                  if (this.age >= 10 && this.age % 4 == 0) {
                     for (int k = -1; k <= 1; k++) {
                        Vec3 at = this.side(k);
                        circle(level, at.x, at.y + .15, at.z, 1.5, ORANGE, 12);
                     }
                  }
                  if (this.age == 24) {
                     for (int k = -1; k <= 1; k++) {
                        this.brick(this.side(k), .55F, .7F, 1.5);
                     }
                     this.sound(SoundEvents.SNOWBALL_THROW, 1.4F, .5F);
                  }
               } else if (this.age > 38) {
                  this.aim = null;
                  this.done(26);
               }
            }
            case TIP -> {
               this.getNavigation().stop();
               if (this.age < 9) {
                  this.face(hunter.getX(), hunter.getZ(), 14);
               }
               Vec3 at = this.ahead(1.7);
               if (this.age == 1) {
                  this.sound(SoundEvents.MUD_BRICKS_HIT, 1.6F, .6F);
               }
               if (this.age == 9) {
                  this.markExactly(at.x, at.y, at.z, 2.4, 9, 1.0F, ORANGE, () -> {
                     for (ServerPlayer one : this.hunters(6)) {
                        if (flat(at.x, at.z, one) < 2.4) {
                           Wounds.add(one, Wounds.Kind.DENT, this, 1);
                        }
                     }
                     level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BRICKS.defaultBlockState()), at.x, at.y + .4, at.z, 40, 1, .4, 1, .1);
                     this.sound(SoundEvents.DECORATED_POT_SHATTER, 1.5F, .6F);
                     this.flag(EMPTY, true);
                  });
               }
               if (this.age > 24) {
                  this.start(RUN, 0);
               }
            }
            default -> {
               this.withdraw(hunter, 8, 1.35);
               if (this.age % 12 == 0) {
                  this.sound(SoundEvents.SCAFFOLDING_STEP, 1, 1.3F);
               }
               if (this.age > 50) {
                  this.flag(EMPTY, false);
                  this.sound(SoundEvents.MUD_BRICKS_PLACE, 1.4F, .8F);
                  this.done(24);
               }
            }
         }
      }

      private Vec3 side(int k) {
         Vec3 d = this.aim.subtract(this.position()).multiply(1, 0, 1).normalize();
         return this.aim.add(-d.z * k * 3.4, 0, d.x * k * 3.4);
      }
   }
}
