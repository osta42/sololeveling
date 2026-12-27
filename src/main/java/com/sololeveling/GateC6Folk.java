package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/** Those before the Drummer: two boards, a coat with bronze plates, a drum that got up. */
public final class GateC6Folk {
   private GateC6Folk() {
   }

   // ---------------------------------------------------------------- the Clapper

   /** It moves on the beat only, in jumps. */
   public static final class Clapper extends GateC6Creature {
      public static final int SNAP = FIRST, DOUBLE = FIRST + 1;
      private float side = 1;

      public Clapper(EntityType<? extends Clapper> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "clapper";
      }

      @Override
      protected void woken(ServerLevel level) {
         this.side = this.random.nextBoolean() ? 1 : -1;
         this.clap(1.4F);
      }

      private void clap(float volume) {
         this.sound(SoundEvents.WOODEN_TRAPDOOR_CLOSE, volume, 1.5F);
         this.sound(SoundEvents.NOTE_BLOCK_HAT.value(), volume, 0.6F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (distance < 4.4 && Math.abs(hunter.getY() - this.getY()) < 2 && this.may()) {
            this.begin(this.random.nextInt(3) == 0 ? DOUBLE : SNAP);
            return;
         }
         GateC6Fight house = this.house();
         int phase = house == null ? this.tickCount % 36 : house.phase();
         if (phase == 0 && this.onGround()) {
            this.hop(hunter, distance);
         } else if (this.onGround()) {
            this.getNavigation().stop();
            this.turn(hunter, 12);
         }
      }

      private void hop(ServerPlayer hunter, double distance) {
         double x = hunter.getX(), z = hunter.getZ();
         if (distance > 3.4 || Math.abs(hunter.getY() - this.getY()) > 1.5) {
            Path path = this.getNavigation().createPath(hunter, 1);
            if (path != null) {
               for (int i = 0; i < path.getNodeCount() && i < 5; i++) {
                  Vec3 at = path.getEntityPosAtNode(this, i);
                  if (at.y > this.getY() + 1.1) {
                     break;
                  }
                  x = at.x;
                  z = at.z;
                  if (Math.hypot(x - this.getX(), z - this.getZ()) > 2.6) {
                     break;
                  }
               }
            }
         } else {
            // beside them, not into them
            double a = Math.atan2(this.getZ() - z, this.getX() - x) + 1.0 * this.side;
            x += Math.cos(a) * 2.6;
            z += Math.sin(a) * 2.6;
         }
         this.leap(x, z, 3.2, 0.4);
         this.sound(SoundEvents.WOODEN_TRAPDOOR_OPEN, 0.7F, 1.7F);
      }

      private void leap(double x, double z, double most, double up) {
         double dx = x - this.getX(), dz = z - this.getZ(), d = Math.max(0.01, Math.hypot(dx, dz)), v = Math.min(d, most) * 0.135;
         this.setDeltaMovement(dx / d * v, up, dz / d * v);
         this.hasImpulse = true;
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         ServerPlayer hunter = this.nearest();
         int first = this.half, second = act == DOUBLE ? 2 * this.half : -1;
         if (this.age < first - 5 || act == DOUBLE && this.age > first + 2 && this.age < second - 4) {
            this.turn(hunter, 24);
         }
         if (this.age == first - 10 || this.age == second - 9) {
            this.glint(level, 0.9);
         }
         if ((this.age == first - 7 || this.age == second - 7) && hunter != null) {
            this.leap(hunter.getX(), hunter.getZ(), Math.max(0.2, Math.min(3, flat(this.getX(), this.getZ(), hunter) - 0.9)), 0.26);
         }
         if (this.age == first || this.age == second) {
            this.clap(1.6F);
            this.swing(2.1, 80.0F, 0.75F);
         }
         if (this.parried) {
            this.opened(28);
         } else if (this.age >= Math.max(first, second) + 14) {
            this.done(20 + this.random.nextInt(40));
         }
      }
   }

   // ---------------------------------------------------------------- the Cymbalist

   public static final class Cymbalist extends GateC6Creature {
      public static final int PLATE = FIRST, CLASH = FIRST + 1;
      public static final double WIDE = 5;
      /** One of its plates has just been struck down. */
      boolean parriedPlate;
      private boolean dropped;
      private long plate;
      private double line = GateC6.FLIGHT;

      public Cymbalist(EntityType<? extends Cymbalist> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "cymbalist";
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.NOTE_BLOCK_BELL.value(), 1.0F, 0.5F);
         this.plate = level.getGameTime() + this.random.nextInt(50);
      }

      @Override
      protected void parried(ServerPlayer player) {
         super.parried(player);
         this.parriedPlate = true;
      }

      /** Its plate lies on the ground. */
      void bare() {
         this.parried = false;
         this.dropped = true;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         long now = level.getGameTime();
         boolean same = Math.abs(hunter.getY() - this.getY()) < 1.5;
         if (same && distance < 3.8 && this.may()) {
            this.begin(CLASH);
            return;
         }
         if (same && now > this.plate && distance >= 3.8 && distance < 11 && this.hasLineOfSight(hunter) && this.may()) {
            this.plate = now + 170;
            GateC6Fight house = this.house();
            this.line = GateC6.FLIGHT;
            this.dropped = false;
            if (house != null) {
               this.face(hunter.getX(), hunter.getZ(), 180);
               this.line = house.clearWay(this.stage.x(this.getX()), this.stage.z(this.getZ()), this.getYRot(), (int)Math.round(this.stage.y(this.getY())));
            }
            this.begin(PLATE);
            return;
         }
         if (same && distance < 5 && this.gap > 0) {
            // back, never turning round
            Vec3 away = this.position().subtract(hunter.position()).normalize();
            if (this.tickCount % 8 == 0) {
               this.getNavigation().moveTo(this.getX() + away.x * 4, this.getY(), this.getZ() + away.z * 4, 0.9);
            }
            this.turn(hunter, 14);
         } else {
            this.stalk(hunter, now > this.plate - 40 ? 8 : 3.2, 1.0);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         ServerPlayer hunter = this.nearest();
         GateC6Fight house = this.house();
         if (act == PLATE) {
            if (this.age < this.half - 6) {
               this.turn(hunter, 14);
            }
            if (this.age < this.half && this.age % 5 == 1) {
               GateC6Fight.lane(level, this.position(), this.getYRot(), this.line, 0.6);
            }
            if (this.age == this.half) {
               this.sound(SoundEvents.TRIDENT_THROW.value(), 1.2F, 1.4F);
               this.sound(SoundEvents.NOTE_BLOCK_BELL.value(), 1.6F, 0.7F);
               if (house != null) {
                  house.plate(this, this.half);
               }
            }
            if (this.dropped) {
               this.dropped = false;
               this.opened(44);
               return;
            }
            this.parried = false;
            if (this.age == 3 * this.half) {
               this.sound(SoundEvents.TRIDENT_RETURN, 1.0F, 1.2F);
            }
            if (this.age >= 3 * this.half + GateC6.FLIES + 8) {
               this.done(26);
            }
            return;
         }
         if (act != CLASH) {
            this.done(10);
            return;
         }
         if (this.age < this.half - 6) {
            this.turn(hunter, 14);
         }
         if (this.age < this.half && this.age % 5 == 1) {
            GateC6Fight.cone(level, this.position(), this.getYRot(), WIDE, 90);
         }
         if (this.age == this.half) {
            this.sound(SoundEvents.BELL_BLOCK, 1.6F, 1.8F);
            this.sound(SoundEvents.TRIDENT_HIT_GROUND, 1.6F, 0.8F);
            Vec3 to = this.ahead(1.6);
            Fx.ring(level, to.x, this.getY() + 1.2, to.z, GateC6Fight.WARN);
            this.swing(WIDE - 0.4, 90.0F, 0.9F);
         }
         if (this.parried) {
            this.opened(36);
         } else if (this.age >= this.half + 20) {
            this.done(26);
         }
      }

      @Override
      protected double throwing() {
         return 4.5;
      }
   }

   // ---------------------------------------------------------------- the Thudder

   public static final class Thudder extends GateC6Creature {
      public static final int STAMP = FIRST, ROLL = FIRST + 1;
      public static final double RING = 9, PACE = 0.52;
      /** Ticks it rolls. */
      public static final int ROLLS = 24;
      private final Set<ServerPlayer> hit = new HashSet<>();
      private long roll;
      private boolean struck;

      public Thudder(EntityType<? extends Thudder> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "thudder";
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 2.0F, 0.6F);
         this.sound(SoundEvents.RAVAGER_AMBIENT, 1.0F, 0.6F);
         this.roll = level.getGameTime() + 60;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         long now = level.getGameTime();
         boolean same = Math.abs(hunter.getY() - this.getY()) < 1.5;
         if (same && now > this.roll && distance > 4 && distance < 12 && this.hasLineOfSight(hunter) && this.may()) {
            this.roll = now + 200;
            this.begin(ROLL);
            return;
         }
         if (same && distance < 6.5 && this.may()) {
            this.begin(STAMP);
            return;
         }
         this.stalk(hunter, 3.4, 1.0);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         ServerPlayer hunter = this.nearest();
         GateC6Fight house = this.house();
         if (act == STAMP) {
            if (this.age < this.half) {
               this.turn(hunter, 6);
            }
            if (this.age < this.half && this.age % 5 == 1) {
               circle(level, this.getX(), this.getY() + 0.15, this.getZ(), 2.2, GateC6Fight.WARN, 18);
            }
            if (this.age == this.half) {
               this.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 3.0F, 0.5F);
               this.sound(SoundEvents.RAVAGER_STEP, 2.0F, 0.6F);
               level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 20, 1.0, 0.1, 1.0, 0.06);
               if (house != null) {
                  house.ring(this.stage.x(this.getX()), this.stage.z(this.getZ()), GateC6Fight.level(this.stage.y(this.getY())), RING, false, false, this, 0.8F);
               }
            }
            if (this.age >= this.half + 22) {
               this.done(30);
            }
            return;
         }
         if (act != ROLL) {
            this.done(10);
            return;
         }
         int from = this.half, to = from + ROLLS;
         if (this.age == 1) {
            this.hit.clear();
            this.struck = false;
            this.sound(SoundEvents.RAVAGER_AMBIENT, 1.4F, 0.5F);
         }
         if (this.age < from - 5) {
            this.turn(hunter, 9);
         }
         if (this.age < from && this.age % 5 == 1) {
            GateC6Fight.lane(level, this.position(), this.getYRot(), ROLLS * PACE + 1.5, 1.3);
         }
         if (this.age >= from && this.age < to) {
            Vec3 way = this.ahead(1).subtract(this.position());
            boolean edge = false;
            if (house != null) {
               Vec3 next = this.ahead(1.8);
               int top = house.place.stand(this.stage.x(next.x), this.stage.z(next.z)), here = (int)Math.round(this.stage.y(this.getY()));
               edge = top < here - 1;
               this.struck |= top > here + 1;
            }
            this.struck |= this.age > from + 2 && this.horizontalCollision;
            if (this.struck) {
               this.setDeltaMovement(-way.x * 0.3, 0.3, -way.z * 0.3);
               this.hasImpulse = true;
               this.sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 1.6F, 0.6F);
               this.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 2.4F, 0.7F);
               this.opened(50);
               return;
            }
            if (edge) {
               this.setDeltaMovement(0, 0, 0);
               this.done(40);
               return;
            }
            this.setDeltaMovement(way.x * PACE, this.getDeltaMovement().y, way.z * PACE);
            this.hasImpulse = true;
            if (this.age % 5 == 0) {
               this.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 1.4F, 0.8F);
               level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 5, 0.6, 0.1, 0.6, 0.03);
            }
            for (ServerPlayer one : this.hunters(3)) {
               if (flat(this.getX(), this.getZ(), one) < 1.7 && Math.abs(one.getY() - this.getY()) < 2 && this.hit.add(one) && this.burnt(one, 1.1F)) {
                  Fight.throwBack(one, this.getX(), this.getZ(), 4.5, 0.4);
               }
            }
         }
         if (this.age >= to + 14) {
            this.done(34);
         }
      }
   }
}
