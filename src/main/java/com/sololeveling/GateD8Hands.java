package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** What still works in a harbour nothing leaves: the Fender and the Oilskin. */
public final class GateD8Hands {
   private GateD8Hands() {
   }

   /** What both share: they look where they were turned, take turns, and lie open once parried. */
   public abstract static class Hand extends FloorMob {
      public static final int OPEN = 40;
      private int open;
      protected boolean parried;

      Hand(EntityType<? extends Hand> type, Level level) {
         super(type, level);
      }

      @Override
      protected BodyRotationControl createBodyControl() {
         return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
               Hand.this.yBodyRot = Hand.this.getYRot();
               Hand.this.yHeadRot = Hand.this.getYRot();
            }
         };
      }

      protected boolean may() {
         GateD8Storm storm = GateD8Storm.of(this.stage);
         return this.gap <= 0 && (storm == null || storm.turn());
      }

      @Override
      protected void parried(ServerPlayer player) {
         super.parried(player);
         this.parried = true;
      }

      @Override
      public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
         return false;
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
         Fx.shards(level, at.x, this.getY() + up, at.z, 5, 0.1, 0.12, GateD8Storm.WHITE);
         this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 0.9F, 1.8F);
      }

      /** Hunters in a lane before it, as long and half as wide as this. */
      protected void lane(double length, double half, java.util.function.Consumer<ServerPlayer> then) {
         Vec3 to = this.ahead(1).subtract(this.position());
         for (ServerPlayer one : this.hunters(length + 2)) {
            double px = one.getX() - this.getX(), pz = one.getZ() - this.getZ(), along = px * to.x + pz * to.z, across = Math.abs(px * to.z - pz * to.x);
            if (along > -0.6 && along < length + 0.3 && across < half + 0.3 && one.getY() < this.getY() + 2.2 && one.getY() > this.getY() - 2.9) {
               then.accept(one);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Fender

   /** A ball of old rope and cork. All its life it was squeezed between a boat and a wall; now it has room. */
   public static final class Fender extends Hand {
      public static final int ROLL = FIRST, LASH = FIRST + 1;
      /** Ticks it winds itself up, and ticks it rolls. */
      public static final int WINDS = 16, ROLLS = 18;
      private long roll;
      private boolean stopped;
      private final Set<ServerPlayer> hit = new HashSet<>();

      public Fender(EntityType<? extends Fender> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "fender";
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.LEASH_KNOT_BREAK, 1.6F, 0.6F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean even = Math.abs(hunter.getY() - this.getY()) < 2.6;
         if (even && distance < 3 && this.may()) {
            this.act(LASH);
         } else if (even && distance > 3 && distance < 8.5 && level.getGameTime() > this.roll && this.hasLineOfSight(hunter) && this.may()) {
            this.roll = level.getGameTime() + 70;
            this.act(ROLL);
         } else {
            this.stalk(hunter, level.getGameTime() > this.roll - 20 ? 6 : 2.4, 1.0);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         if (this.age == 1) {
            this.parried = this.stopped = false;
            this.hit.clear();
         }
         ServerPlayer hunter = this.nearest();
         if (act == ROLL) {
            if (this.age < 11) {
               this.turn(hunter, 16);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.CROSSBOW_LOADING_MIDDLE.value(), 1.6F, 0.6F);
            }
            if (this.age == 5 || this.age == 11) {
               GateD8Storm.lane(level, this.position(), this.getYRot(), 9, 0.8, 0);
            }
            if (this.age == 12) {
               this.glint(level, 0.9);
            }
            if (this.age >= WINDS && this.age < WINDS + ROLLS && !this.stopped) {
               Vec3 to = this.ahead(1).subtract(this.position());
               if (GateD8Storm.ground(level, this.position().add(to.scale(1.1)))) {
                  this.setDeltaMovement(to.x * 0.55, this.getDeltaMovement().y, to.z * 0.55);
               } else {
                  // it knows where a pier ends
                  this.stopped = true;
                  this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
               }
               if (this.age % 4 == 0) {
                  this.sound(SoundEvents.WOOD_STEP, 1.2F, 0.6F);
               }
               for (ServerPlayer one : this.hunters(4)) {
                  if (flat(this.getX(), this.getZ(), one) < 1.6 && Math.abs(one.getY() - this.getY()) < 1.6 && this.hit.add(one) && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.0F))) {
                     this.sound(SoundEvents.GOAT_RAM_IMPACT, 1.2F, 0.7F);
                     Fight.throwBack(one, this.getX(), this.getZ(), 3, 0.3);
                  }
               }
            }
            if (this.parried) {
               this.opened(34);
            } else if (this.age >= WINDS + ROLLS + 18) {
               this.done(24);
            }
         } else if (act == LASH) {
            if (this.age < 9) {
               this.turn(hunter, 14);
            }
            if (this.age == 3 || this.age == 9) {
               circle(level, this.getX(), this.getY() + 0.15, this.getZ(), 3.4, GateD8Storm.MAGENTA, 26);
            }
            if (this.age == 10) {
               this.glint(level, 1.2);
            }
            if (this.age == 14) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.6F);
               this.swing(3.4, 360, 0.8F);
            }
            if (this.parried) {
               this.opened(28);
            } else if (this.age >= 34) {
               this.done(24);
            }
         } else {
            this.done(10);
         }
      }
   }

   // ---------------------------------------------------------------- the Oilskin

   /** A coat and a hat on a peg, until the peg was not enough. It brings things in with its boathook. */
   public static final class Oilskin extends Hand {
      public static final int HOOK = FIRST, JAB = FIRST + 1;
      /** How far its hook reaches, and when it is out. */
      public static final double FAR = 7;
      public static final int OUT = 18;
      private long hook;

      public Oilskin(EntityType<? extends Oilskin> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "oilskin";
      }

      /** The harbour master wore the same coat, a size larger. */
      @Override
      public float scale() {
         return this.getBbHeight() > 2.6F ? 1.35F : 1.0F;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.6F, 0.6F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean even = Math.abs(hunter.getY() - this.getY()) < 2.9;
         if (even && distance < 3.3 && this.may()) {
            this.act(JAB);
         } else if (even && distance > 3 && distance < FAR && level.getGameTime() > this.hook && this.hasLineOfSight(hunter) && this.may()) {
            this.hook = level.getGameTime() + 90;
            this.act(HOOK);
         } else if (distance < 4 && this.tickCount % 10 == 0) {
            // it gives ground, if there is ground
            Vec3 back = this.position().add(this.getX() - hunter.getX(), 0, this.getZ() - hunter.getZ());
            if (GateD8Storm.ground(level, back)) {
               this.getNavigation().moveTo(back.x, back.y, back.z, 0.9);
            }
            this.turn(hunter, 14);
         } else {
            this.stalk(hunter, 5.5, 1.0);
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
         if (act == HOOK) {
            if (this.age < 13) {
               this.turn(hunter, 14);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.7F, 0.6F);
            }
            if (this.age == 6 || this.age == 13) {
               GateD8Storm.lane(level, this.position(), this.getYRot(), FAR, 0.7, 0);
            }
            if (this.age == 14) {
               this.glint(level, 1.6);
            }
            if (this.age == OUT) {
               this.sound(SoundEvents.TRIDENT_THROW.value(), 1.4F, 0.7F);
               boolean[] got = {false};
               this.lane(FAR, 0.7, one -> {
                  if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.8F))) {
                     got[0] = true;
                     // in it comes, over the edge of the step too
                     Vec3 way = this.ahead(1.6).subtract(one.position());
                     double up = Math.max(0, way.y);
                     one.setDeltaMovement(Math.clamp(way.x * 0.24, -1.6, 1.6), 0.3 + up * 0.17, Math.clamp(way.z * 0.24, -1.6, 1.6));
                     one.hurtMarked = true;
                     one.fallDistance = 0;
                  }
               });
               if (got[0]) {
                  this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.7F);
               }
            }
            if (this.parried) {
               this.opened(36);
            } else if (this.age >= 46) {
               this.done(24);
            }
         } else if (act == JAB) {
            if (this.age < 9) {
               this.turn(hunter, 16);
            }
            if (this.age == 9) {
               this.glint(level, 1.4);
            }
            if (this.age == 13) {
               this.sound(SoundEvents.PLAYER_ATTACK_STRONG, 1.2F, 0.8F);
               this.lunge(0.3, 0);
               this.swing(3.5, 60, 1.0F);
            }
            if (this.parried) {
               this.opened(30);
            } else if (this.age >= 32) {
               this.done(20);
            }
         } else {
            this.done(10);
         }
      }

      @Override
      protected int dying() {
         return 30;
      }

      @Override
      protected void spent(ServerLevel level) {
         level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 1, this.getZ(), 20, 0.3, 0.6, 0.3, 0);
      }
   }
}
