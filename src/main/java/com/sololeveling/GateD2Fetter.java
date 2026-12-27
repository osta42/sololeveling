package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A Fetter (docs/gates/d2-chained-falls.md, section 4): two open cuffs on a short chain. It loops along like a caterpillar, and it would like to have your legs. */
public final class GateD2Fetter extends FloorMob {
   public static final int LEAP = FIRST, SNAP = FIRST + 1, SHUT = FIRST + 2, UPSET = FIRST + 3;
   /** Ticks: coiled, in the air, all of it; the snap, and all of it; shut round somebody; on its back. */
   public static final int COILS = 14, FLIES = 9, LEAP_ENDS = 40, SNAPS = 12, SNAP_ENDS = 28, KEEPS = 26, SHUT_ENDS = 42, UPSET_ENDS = 44;
   public static final double FAR = 7.0, HALF = 0.8, ROUND = 2.4;
   private Vec3 from, to;
   private boolean hit;
   private int side = 1;

   public GateD2Fetter(EntityType<? extends GateD2Fetter> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "fetter";
   }

   @Override
   protected int waking() {
      return 16;
   }

   @Override
   protected double throwing() {
      return 2.0;
   }

   @Override
   protected void woken(ServerLevel level) {
      this.side = this.getId() % 2 == 0 ? 1 : -1;
      this.sound(SoundEvents.CHAIN_PLACE, 1.4F, 1.3F);
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (distance > 9.0 || Math.abs(hunter.getY() - this.getY()) > 2.5) {
         this.stalk(hunter, 6.0, 1.15);
      } else {
         // round to where you do not look
         this.face(hunter.getX(), hunter.getZ(), 14.0F);
         if (this.tickCount % 10 == 0) {
            double back = Math.toRadians(hunter.getYRot()), want = Math.atan2(Math.sin(back), -Math.cos(back)), at = Math.atan2(this.getX() - hunter.getX(), this.getZ() - hunter.getZ());
            double turn = Math.IEEEremainder(want - at, Math.PI * 2), a = at + (Math.abs(turn) < 0.4 ? 0.3 * this.side : Math.signum(turn) * 0.7), r = Math.clamp(distance, 4.0, 6.0);
            this.getNavigation().moveTo(hunter.getX() + Math.sin(a) * r, hunter.getY(), hunter.getZ() + Math.cos(a) * r, 1.0);
         }
      }
      if (this.gap > 0) {
         return;
      }
      if (distance < 2.3) {
         this.act(SNAP);
      } else if (distance < FAR && this.onGround() && Math.abs(hunter.getY() - this.getY()) < 2.0 && this.hasLineOfSight(hunter)) {
         this.act(LEAP);
      }
   }

   @Override
   protected void parried(ServerPlayer player) {
      if (this.act() == LEAP || this.act() == SNAP) {
         this.act(UPSET);
         this.setDeltaMovement(this.position().subtract(player.position()).multiply(1, 0, 1).normalize().scale(0.35).add(0, 0.25, 0));
         this.sound(SoundEvents.CHAIN_FALL, 1.4F, 1.3F);
      }
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.act() == REST && this.tickCount % 9 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.002) {
         this.sound(SoundEvents.CHAIN_STEP, 0.7F, 1.4F);
      }
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      this.getNavigation().stop();
      switch (act) {
         case LEAP -> this.leaps(hunter);
         case SNAP -> {
            if (this.age == 1) {
               this.sound(SoundEvents.CHAIN_PLACE, 1.2F, 1.6F);
            }
            if (this.age == SNAPS) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 1.5F);
               this.swing(ROUND, 360.0F, 0.6F);
               if (this.act() != SNAP) {
                  return;
               }
            }
            if (this.age >= SNAP_ENDS) {
               this.done(22 + this.random.nextInt(20));
            }
         }
         case SHUT -> {
            if (this.age < KEEPS && this.age > 2 && Holds.of(this) == null) {
               this.act(UPSET);
               return;
            }
            if (this.age % 7 == 3 && this.age < KEEPS) {
               this.sound(SoundEvents.CHAIN_HIT, 1.0F, 1.2F);
            }
            if (this.age >= SHUT_ENDS) {
               this.done(50 + this.random.nextInt(30));
            }
         }
         default -> {
            if (this.age == 12 || this.age == 24) {
               this.sound(SoundEvents.CHAIN_HIT, 0.9F, 1.5F);
            }
            if (this.age >= UPSET_ENDS) {
               this.done(16);
            }
         }
      }
   }

   private void leaps(ServerPlayer hunter) {
      if (this.age == 1) {
         this.from = this.to = null;
         this.hit = false;
         this.sound(SoundEvents.CHAIN_PLACE, 1.4F, 0.9F);
      }
      if (this.age < COILS - 3 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 16.0F);
      }
      if (this.age < COILS) {
         return;
      }
      if (this.age == COILS || this.from == null) {
         this.from = this.position();
         double far = hunter == null ? 4.0 : Math.clamp(flat(this.getX(), this.getZ(), hunter) + 0.6, 2.0, FAR);
         Vec3 on = this.ahead(1.0).subtract(this.position());
         this.setDeltaMovement(on.x * far / FLIES * 1.12, 0.42, on.z * far / FLIES * 1.12);
         this.hasImpulse = true;
         this.sound(SoundEvents.CHAIN_BREAK, 1.2F, 1.5F);
      }
      if (this.age <= COILS + FLIES + 3 && !this.hit) {
         for (ServerPlayer one : this.hunters(3.0)) {
            if (flat(this.getX(), this.getZ(), one) < 1.15 && Math.abs(one.getY() - this.getY()) < 1.8) {
               this.hit = true;
               boolean may = Holds.can(one);
               if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.6F)) && this.act() == LEAP && one.isAlive()) {
                  if (may) {
                     // round the legs: it stands where they stand
                     this.setDeltaMovement(Vec3.ZERO);
                     this.setPos(one.getX(), one.getY(), one.getZ());
                     if (Holds.seize(this, one, KEEPS, 0.0, 0.0, held -> Fight.throwBack(held, this.getX() - 0.1, this.getZ(), 1.5, 0.25))) {
                        this.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, 1.6F, 1.2F);
                        this.act(SHUT);
                        return;
                     }
                  }
                  Fight.throwBack(one, this.getX(), this.getZ(), 2.0, 0.3);
               }
               if (this.act() != LEAP) {
                  return;
               }
               break;
            }
         }
      }
      if (this.age == COILS + FLIES + 2) {
         this.sound(SoundEvents.CHAIN_FALL, 1.0F, 1.3F);
      }
      if (this.age >= LEAP_ENDS) {
         this.done(24 + this.random.nextInt(24));
      }
   }
}
