package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A Tuppence (docs/gates/e4-wishing-well.md, section 4): a coin that has grown legs. It rolls at you on its edge, and when it misses it rattles round like any dropped coin. */
public final class GateE4Tuppence extends FloorMob {
   public static final int ROLL = FIRST, SLAP = FIRST + 1, RATTLES = FIRST + 2;
   /** Ticks: spinning up, rolling at most; the slap, and all of it; rattling. */
   public static final int SPINS = 16, ROLLS = 24, SLAPS = 14, SLAP_ENDS = 30, RATTLES_END = 40;
   public static final double LONG = 10.0, HALF = 0.8, FLAT = 1.9, SPEED = 0.52;
   private Vec3 along = Vec3.ZERO;
   private boolean hit;
   private int side = 1;

   public GateE4Tuppence(EntityType<? extends GateE4Tuppence> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "tuppence";
   }

   @Override
   protected int waking() {
      return 18;
   }

   @Override
   protected double throwing() {
      return 2.5;
   }

   @Override
   protected void woken(ServerLevel level) {
      this.side = this.getId() % 2 == 0 ? 1 : -1;
      this.sound(SoundEvents.CHAIN_STEP, 1.2F, 1.5F);
      GateE4Fight.spray(level, this.getX(), this.getY(), this.getZ(), 14, 0.4, 0.12);
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (distance > 8.5) {
         this.stalk(hunter, 7.0, 1.1);
      } else {
         // sideways, as crabs go
         this.face(hunter.getX(), hunter.getZ(), 14.0F);
         if (this.tickCount % 10 == 0) {
            double a = Math.atan2(this.getX() - hunter.getX(), this.getZ() - hunter.getZ()) + this.side * 0.5, r = Math.clamp(distance, 4.5, 7.0);
            if (this.random.nextInt(6) == 0) {
               this.side = -this.side;
            }
            this.getNavigation().moveTo(hunter.getX() + Math.sin(a) * r, hunter.getY(), hunter.getZ() + Math.cos(a) * r, 0.95);
         }
      }
      if (this.gap > 0) {
         return;
      }
      if (distance < 2.2) {
         this.act(SLAP);
      } else if (distance < 9.5 && this.onGround() && this.hasLineOfSight(hunter)) {
         this.act(ROLL);
      }
   }

   @Override
   protected void parried(ServerPlayer player) {
      if (this.act() == ROLL) {
         this.falls();
      }
   }

   private void falls() {
      this.setDeltaMovement(this.along.x * -0.12, 0.2, this.along.z * -0.12);
      this.sound(SoundEvents.CHAIN_FALL, 1.2F, 1.6F);
      this.act(RATTLES);
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      this.getNavigation().stop();
      switch (act) {
         case ROLL -> {
            if (this.age == 1) {
               this.hit = false;
               this.sound(SoundEvents.GRINDSTONE_USE, 0.8F, 1.7F);
            }
            if (this.age < SPINS - 4 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 14.0F);
            }
            if (this.age < SPINS) {
               if (this.age % 3 == 0) {
                  GateE4Fight.spray(level, this.getX(), this.getY(), this.getZ(), 4, 0.2, 0.12);
               }
               return;
            }
            if (this.age == SPINS) {
               this.along = this.ahead(1.0).subtract(this.position());
               this.sound(SoundEvents.MINECART_RIDING, 0.5F, 1.8F);
            }
            this.setDeltaMovement(this.along.x * SPEED, this.getDeltaMovement().y, this.along.z * SPEED);
            if (this.age % 3 == 0) {
               GateE4Fight.spray(level, this.getX(), this.getY(), this.getZ(), 5, 0.2, 0.1);
            }
            if (!this.hit) {
               for (ServerPlayer one : this.hunters(3.0)) {
                  if (flat(this.getX(), this.getZ(), one) < 1.15 && Math.abs(one.getY() - this.getY()) < 1.4) {
                     this.hit = true;
                     if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.0F))) {
                        Fight.throwBack(one, one.getX() - this.along.x, one.getZ() - this.along.z, 3.0, 0.32);
                        this.sound(SoundEvents.ANVIL_PLACE, 0.5F, 1.7F);
                     }
                     if (this.act() != ROLL) {
                        return;
                     }
                  }
               }
            }
            if (this.age >= SPINS + ROLLS || this.horizontalCollision && this.age > SPINS + 2 || Math.hypot(this.stage.x(this.getX()), this.stage.z(this.getZ())) > 23.0 && this.age > SPINS + 4) {
               this.falls();
            }
         }
         case SLAP -> {
            if (this.age == 1) {
               this.sound(SoundEvents.CHAIN_PLACE, 1.0F, 1.6F);
            }
            if (this.age == SLAPS - 6) {
               this.setDeltaMovement(0.0, 0.34, 0.0);
            }
            if (this.age == SLAPS) {
               this.setDeltaMovement(0.0, -0.6, 0.0);
               this.sound(SoundEvents.ANVIL_LAND, 0.5F, 1.6F);
               GateE4Fight.spray(level, this.getX(), this.getY(), this.getZ(), 24, 0.8, 0.15);
               for (ServerPlayer one : this.hunters(4.0)) {
                  if (flat(this.getX(), this.getZ(), one) <= FLAT + 0.3 && Math.abs(one.getY() - this.getY()) < 1.6 && this.burnt(one, 0.8F)) {
                     Fight.throwBack(one, this.getX(), this.getZ(), 2.5, 0.3);
                  }
               }
            }
            if (this.age >= SLAP_ENDS) {
               this.done(24 + this.random.nextInt(20));
            }
         }
         default -> {
            // round and round, faster and flatter
            if (this.age < 30 && this.age % Math.max(2, 7 - this.age / 5) == 0) {
               this.sound(SoundEvents.CHAIN_HIT, 0.8F, 1.3F + this.age * 0.02F);
            }
            if (this.age >= RATTLES_END) {
               this.done(20 + this.random.nextInt(20));
            }
         }
      }
   }

   @Override
   protected int dying() {
      return 26;
   }
}
