package com.sololeveling;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Who keeps the sun company: the Gilded Mourner, the Mirrorman, the Ember Scarab, and the Canopist, who alone brings shade. */
public final class GateA8Mobs {
   private GateA8Mobs() {
   }

   /** What all share: gold over them that is hard while the sun is on it, manners, and that they stand open once parried. */
   public abstract static class Kin extends FloorMob {
      public static final int OPEN = 40;
      /** For its art: the light is on it, and its gold is hard. */
      public static final int GILT = 2;
      private int open;
      protected boolean parried;

      Kin(EntityType<? extends Kin> type, Level level) {
         super(type, level);
      }

      Kin(EntityType<? extends Kin> type, Level level, BossEvent.BossBarColor bar) {
         super(type, level, bar);
      }

      @Override
      protected BodyRotationControl createBodyControl() {
         return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
               Kin.this.yBodyRot = Kin.this.getYRot();
               Kin.this.yHeadRot = Kin.this.getYRot();
            }
         };
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         GateA8Fight f = GateA8Fight.of(this.stage);
         if (f != null && this.tickCount % 5 == this.getId() % 5) {
            boolean lit = f.lit(this);
            if (lit != this.flag(GILT)) {
               this.flag(GILT, lit);
            }
         }
      }

      protected boolean may() {
         GateA8Fight f = GateA8Fight.of(this.stage);
         return this.gap <= 0 && (f == null || f.turn());
      }

      @Override
      protected void parried(ServerPlayer player) {
         super.parried(player);
         this.parried = true;
      }

      /** In the light half of every blow glances off; in the shade the gold is cold and takes it. */
      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (!this.level().isClientSide && source.getEntity() instanceof ServerPlayer && this.flag(GILT) && this.act() != OPEN) {
            amount *= 0.5F;
            if (this.tickCount % 3 == 0) {
               this.sound(SoundEvents.COPPER_HIT, 1.0F, 1.4F);
            }
         }
         return super.hurt(source, amount);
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
         Vec3 at = this.ahead(0.9);
         Fx.shards(level, at.x, this.getY() + up, at.z, 5, 0.1, 0.12, GateA8Fight.WHITE);
         this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 0.9F, 1.8F);
      }

      protected void end(int at, int gap, int open) {
         if (this.parried) {
            this.opened(open);
         } else if (this.age >= at) {
            this.done(gap);
         }
      }

      protected void round(ServerPlayer hunter, double far, double speed) {
         if (this.tickCount % 12 == 0 || this.getNavigation().isDone()) {
            double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()) + (this.getId() % 2 == 0 ? 0.6 : -0.6);
            this.getNavigation().moveTo(hunter.getX() + Math.cos(a) * far, hunter.getY(), hunter.getZ() + Math.sin(a) * far, speed);
         }
      }

      /** Whoever stands in a lane straight ahead is hit. */
      protected int along(double far, double half, float share, double back) {
         double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
         int hits = 0;
         for (ServerPlayer one : this.hunters(far + 3)) {
            double px = one.getX() - this.getX(), pz = one.getZ() - this.getZ(), on = px * dx + pz * dz, across = Math.abs(px * dz - pz * dx);
            if (on > 0 && on < far && across < half + 0.3 && Math.abs(one.getY() - this.getY()) < 2.5 && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(share))) {
               Fight.throwBack(one, this.getX(), this.getZ(), back, 0.25);
               hits++;
            }
         }
         return hits;
      }
   }

   // ---------------------------------------------------------------- the Gilded Mourner

   /** Hired to weep for the sun, and never told to stop. */
   public static final class Mourner extends Kin {
      public static final int REAP = FIRST, CROSS = FIRST + 1;
      private int last;

      public Mourner(EntityType<? extends Mourner> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "mourner";
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.GHAST_WARN, 0.6F, 0.7F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (distance < 3.0 && this.may()) {
            this.last = this.last == REAP ? CROSS : REAP;
            this.act(this.last);
         } else if (this.gap > 10 && distance < 7) {
            this.round(hunter, 4.8, 1.0);
            this.turn(hunter, 12);
         } else {
            this.stalk(hunter, 2.4, 1.0);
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
         if (act == REAP) {
            if (this.age < 11) {
               this.turn(hunter, 16);
            }
            if (this.age == 9) {
               this.glint(level, 2.0);
            }
            if (this.age == 14) {
               this.lunge(0.35, 0);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.8F);
               Vec3 at = this.ahead(1.6);
               Fx.slash(level, at.x, this.getY() + 1.1, at.z, 1, 0.2, GateA8Fight.VIOLET);
               if (this.swing(3.0, 130, 1.0F) > 0) {
                  this.sound(SoundEvents.TRIDENT_HIT, 1.0F, 0.8F);
               }
            }
            this.end(38, 26, 32);
         } else if (act == CROSS) {
            // the second cut comes as soon as one would strike back
            if (this.age < 14 || this.age > 18 && this.age < 25) {
               this.turn(hunter, 14);
            }
            if (this.age == 7 || this.age == 21) {
               this.glint(level, 1.6);
            }
            if (this.age == 12 || this.age == 27) {
               this.lunge(0.45, 0);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, this.age == 12 ? 1.1F : 0.9F);
               this.swing(2.8, 90, 0.7F);
            }
            this.end(50, 30, 36);
         } else {
            this.done(10);
         }
      }
   }

   // ---------------------------------------------------------------- the Mirrorman

   /** He turns the light where it is wanted. In the shade he has only a heavy piece of bronze. */
   public static final class Mirrorman extends Kin {
      public static final int GLEAM = FIRST, BASH = FIRST + 1;
      private long gleam;

      public Mirrorman(EntityType<? extends Mirrorman> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "mirrorman";
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (distance < 3.0 && this.may()) {
            this.act(BASH);
         } else if (distance > 3.5 && distance < 15 && this.flag(GILT) && level.getGameTime() > this.gleam && this.hasLineOfSight(hunter) && this.may()) {
            this.gleam = level.getGameTime() + 110;
            this.act(GLEAM);
         } else if (this.flag(GILT) && distance < 11) {
            this.getNavigation().stop();
            this.turn(hunter, 14);
         } else {
            this.stalk(hunter, this.flag(GILT) ? 10 : 2.6, 1.0);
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
         if (act == GLEAM) {
            if (this.age < 20) {
               this.turn(hunter, 8);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.BEACON_POWER_SELECT, 1.0F, 1.5F);
            }
            if (this.age % 5 == 0 && this.age < 28) {
               GateA8Fight.lane(level, this.position(), this.getYRot(), 15, 0.7, GateA8Fight.VIOLET);
            }
            if (this.age == 24) {
               this.glint(level, 1.4);
            }
            if (this.age == 30) {
               if (!this.flag(GILT)) {
                  // a shadow has come over him: there is nothing to turn
                  this.sound(SoundEvents.CANDLE_EXTINGUISH, 1.4F, 0.6F);
                  this.opened(40);
                  return;
               }
               this.sound(SoundEvents.BLAZE_SHOOT, 1.4F, 1.3F);
               double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
               Vec3 from = this.position().add(0, 1.2, 0);
               var hit = level.clip(new net.minecraft.world.level.ClipContext(from, from.add(dx * 15, 0, dz * 15), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this));
               double far = hit.getLocation().distanceTo(from);
               for (double t = 0.8; t < far; t += 0.4) {
                  level.sendParticles(ParticleTypes.FLAME, from.x + dx * t, from.y, from.z + dz * t, 1, 0.05, 0.05, 0.05, 0.005);
                  level.sendParticles(ParticleTypes.END_ROD, from.x + dx * t, from.y, from.z + dz * t, 1, 0.02, 0.02, 0.02, 0);
               }
               this.along(far, 0.7, 1.1F, 1.0);
            }
            this.end(52, 30, 30);
         } else if (act == BASH) {
            if (this.age < 11) {
               this.turn(hunter, 16);
            }
            if (this.age == 9) {
               this.glint(level, 1.4);
            }
            if (this.age == 14) {
               this.lunge(0.4, 0);
               this.sound(SoundEvents.BELL_BLOCK, 1.0F, 1.4F);
               this.swing(3.0, 100, 0.9F);
            }
            this.end(40, 28, 34);
         } else {
            this.done(10);
         }
      }
   }

   // ---------------------------------------------------------------- the Ember Scarab

   /** It rolls a small sun of its own, for practice. */
   public static final class Scarab extends Kin {
      public static final int ROLL = FIRST, PINCH = FIRST + 1;
      private final java.util.Set<ServerPlayer> hit = new java.util.HashSet<>();
      private long roll;

      public Scarab(EntityType<? extends Scarab> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "scarab";
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.SPIDER_AMBIENT, 1.0F, 0.6F);
      }

      private boolean clear() {
         for (int i = 1; i <= 8; i++) {
            BlockPos p = BlockPos.containing(this.ahead(i));
            if (this.level().getBlockState(p.below()).getCollisionShape(this.level(), p.below()).isEmpty()) {
               return false;
            }
         }
         return true;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (distance < 2.4 && this.may()) {
            this.act(PINCH);
         } else if (distance > 4 && distance < 10 && level.getGameTime() > this.roll && Math.abs(hunter.getY() - this.getY()) < 1.5 && this.hasLineOfSight(hunter) && this.off(hunter) < 40 && this.clear() && this.may()) {
            this.roll = level.getGameTime() + 100;
            this.act(ROLL);
         } else if (this.gap > 10 && distance < 8) {
            this.round(hunter, 7, 1.0);
         } else {
            this.stalk(hunter, 2.0, 1.0);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         if (this.age == 1) {
            this.parried = false;
            this.hit.clear();
         }
         ServerPlayer hunter = this.nearest();
         if (act == ROLL) {
            if (this.age < 16) {
               this.turn(hunter, 14);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.SAND_PLACE, 1.4F, 0.6F);
            }
            if (this.age == 6 || this.age == 12 || this.age == 18) {
               GateA8Fight.lane(level, this.position(), this.getYRot(), 9, 0.9, GateA8Fight.VIOLET);
            }
            if (this.age >= 22 && this.age < 36) {
               this.lunge(0.62, -0.1);
               level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.5, this.getZ(), 3, 0.3, 0.2, 0.3, 0.01);
               for (ServerPlayer one : this.hunters(3)) {
                  if (flat(this.getX(), this.getZ(), one) < 1.7 && Math.abs(one.getY() - this.getY()) < 1.6 && this.hit.add(one) && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.0F))) {
                     Fight.throwBack(one, this.getX(), this.getZ(), 2.5, 0.3);
                  }
               }
               if (this.horizontalCollision && this.age > 24) {
                  // on its back, all six legs going
                  this.sound(SoundEvents.SHIELD_BLOCK, 1.2F, 0.6F);
                  this.opened(56);
                  return;
               }
            }
            this.end(56, 26, 46);
         } else if (act == PINCH) {
            if (this.age < 9) {
               this.turn(hunter, 18);
            }
            if (this.age == 7) {
               this.glint(level, 0.7);
            }
            if (this.age == 11) {
               this.lunge(0.35, 0);
               this.sound(SoundEvents.EVOKER_FANGS_ATTACK, 0.8F, 1.3F);
               this.swing(2.3, 80, 0.7F);
            }
            this.end(30, 24, 40);
         } else {
            this.done(10);
         }
      }
   }

   // ---------------------------------------------------------------- the Canopist

   /** An elite with a sunshade as wide as a room: whoever is quick may stand in it too. */
   public static final class Canopist extends Kin {
      public static final int SWEEP = FIRST, DRIVE = FIRST + 1;
      private int last;

      public Canopist(EntityType<? extends Canopist> type, Level level) {
         super(type, level, BossEvent.BossBarColor.BLUE);
      }

      @Override
      public String shape() {
         return "canopist";
      }

      @Override
      protected int waking() {
         return 34;
      }

      /** The canopy is over him and throws its shade. */
      boolean shades() {
         int act = this.act();
         return this.isAlive() && act != SLEEP && act != OPEN && !(act == DRIVE && this.age > 6 && this.age < 50) && !(act == SWEEP && this.age > 10 && this.age < 34);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (distance < 6.4 && this.may()) {
            this.last = distance > 4.2 ? DRIVE : this.last == SWEEP ? DRIVE : SWEEP;
            this.act(this.last);
         } else {
            this.stalk(hunter, this.gap > 10 ? 5.0 : 3.2, 1.0);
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
         if (act == SWEEP) {
            if (this.age < 15) {
               this.turn(hunter, 12);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.ENDER_DRAGON_FLAP, 1.2F, 0.6F);
            }
            if (this.age == 15) {
               this.glint(level, 2.4);
            }
            if (this.age == 20) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.6F);
               Vec3 at = this.ahead(2.4);
               Fx.slash(level, at.x, this.getY() + 1.3, at.z, 2, 0.4, GateA8Fight.VIOLET);
               this.swing(4.8, 200, 1.1F);
            }
            this.end(52, 26, 44);
         } else if (act == DRIVE) {
            if (this.age < 17) {
               this.turn(hunter, 11);
            }
            if (this.age == 3) {
               this.sound(SoundEvents.ENDER_DRAGON_FLAP, 1.0F, 1.1F);
            }
            if (this.age == 10 || this.age == 15 || this.age == 20) {
               GateA8Fight.lane(level, this.position(), this.getYRot(), 7, 0.8, GateA8Fight.VIOLET);
            }
            if (this.age == 18) {
               this.glint(level, 1.8);
            }
            if (this.age == 23) {
               this.lunge(0.6, 0);
               this.sound(SoundEvents.TRIDENT_THROW.value(), 1.4F, 0.7F);
               this.along(7.2, 0.9, 1.3F, 4);
            }
            this.end(58, 28, 50);
         } else {
            this.done(10);
         }
      }
   }
}
