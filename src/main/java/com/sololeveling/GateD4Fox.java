package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** A Chimefox (docs/gates/d4-glass-dunes.md, section 4): a desert fox the storm caught mid-step. Its ears hear everything, and they ring. */
public final class GateD4Fox extends FloorMob {
   public static final int POUNCE = FIRST, CHIME = FIRST + 1, UPSET = FIRST + 2;
   /** Ticks: crouched, in the air, all of it; the note, and all of it; on its side. */
   public static final int COILS = 13, FLIES = 7, POUNCE_ENDS = 36, RINGS = 17, CHIME_ENDS = 36, UPSET_ENDS = 42;
   public static final double FAR = 6.0, HALF = 0.7, ROUND = 2.9;
   private boolean hit;
   private int side = 1;

   public GateD4Fox(EntityType<? extends GateD4Fox> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "fox";
   }

   /** Its warning lies on the ground before it. */
   @Override
   public AABB getBoundingBoxForCulling() {
      return super.getBoundingBoxForCulling().inflate(6.0, 1.0, 6.0);
   }

   @Override
   protected int waking() {
      return 18;
   }

   @Override
   protected double throwing() {
      return 2.0;
   }

   @Override
   protected void woken(ServerLevel level) {
      this.side = this.getId() % 2 == 0 ? 1 : -1;
      this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.4F, 1.5F);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.act() == REST && this.tickCount % 7 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.004) {
         this.sound(SoundEvents.AMETHYST_BLOCK_STEP, 0.6F, 1.7F);
      }
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (distance > 9.0 || Math.abs(hunter.getY() - this.getY()) > 2.5) {
         this.stalk(hunter, 6.0, 1.15);
      } else {
         this.face(hunter.getX(), hunter.getZ(), 14.0F);
         if (this.tickCount % 10 == 0) {
            // round and round, each its own way
            double a = Math.atan2(this.getX() - hunter.getX(), this.getZ() - hunter.getZ()) + this.side * 0.6, r = Math.clamp(distance, 3.6, 5.4);
            this.getNavigation().moveTo(hunter.getX() + Math.sin(a) * r, hunter.getY(), hunter.getZ() + Math.cos(a) * r, 1.0);
         }
      }
      if (this.gap > 0 || Math.abs(hunter.getY() - this.getY()) > 1.8) {
         return;
      }
      if (distance < 2.6 && this.random.nextInt(3) > 0) {
         this.act(CHIME);
      } else if (distance < FAR && this.onGround() && this.hasLineOfSight(hunter)) {
         this.act(POUNCE);
      }
   }

   @Override
   protected void parried(ServerPlayer player) {
      if (this.act() == POUNCE) {
         this.act(UPSET);
         this.setDeltaMovement(this.position().subtract(player.position()).multiply(1, 0, 1).normalize().scale(0.35).add(0, 0.25, 0));
         this.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, 1.4F, 1.2F);
      }
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      this.getNavigation().stop();
      switch (act) {
         case POUNCE -> this.pounce(hunter);
         case CHIME -> {
            if (this.age == 1 || this.age == 7 || this.age == 13) {
               this.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.2F, 1.0F + this.age * 0.05F);
            }
            if (this.age == RINGS) {
               this.sound(SoundEvents.BELL_BLOCK, 1.4F, 1.9F);
               Fx.ring(level, this.getX(), this.getY() + 0.2, this.getZ(), 0xA8E0C2);
               this.swing(ROUND, 360.0F, 0.5F);
               if (this.act() != CHIME) {
                  return;
               }
            }
            if (this.age >= CHIME_ENDS) {
               this.done(26 + this.random.nextInt(20));
            }
         }
         default -> {
            if (this.age >= UPSET_ENDS) {
               this.done(16);
            }
         }
      }
   }

   private void pounce(ServerPlayer hunter) {
      if (this.age == 1) {
         this.hit = false;
         this.sound(SoundEvents.FOX_AGGRO, 1.0F, 1.6F);
      }
      if (this.age < COILS - 3 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 16.0F);
      }
      if (this.age == COILS) {
         double far = hunter == null ? 4.0 : Math.clamp(flat(this.getX(), this.getZ(), hunter) + 0.8, 2.0, FAR);
         Vec3 on = this.ahead(1.0).subtract(this.position());
         this.setDeltaMovement(on.x * far / FLIES * 1.1, 0.34, on.z * far / FLIES * 1.1);
         this.hasImpulse = true;
         this.sound(SoundEvents.AMETHYST_CLUSTER_PLACE, 1.2F, 1.6F);
      }
      if (this.age >= COILS && this.age <= COILS + FLIES + 2 && !this.hit) {
         for (ServerPlayer one : this.hunters(3.0)) {
            if (flat(this.getX(), this.getZ(), one) < 1.15 && Math.abs(one.getY() - this.getY()) < 1.8) {
               this.hit = true;
               if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.6F))) {
                  Fight.throwBack(one, this.getX(), this.getZ(), 1.5, 0.2);
               }
               break;
            }
         }
      }
      if (this.act() == POUNCE && this.age >= POUNCE_ENDS) {
         this.done(24 + this.random.nextInt(24));
      }
   }
}
