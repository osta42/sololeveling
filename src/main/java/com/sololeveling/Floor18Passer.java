package com.sololeveling;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A Passer-by: a wide hat, a good long coat, and between them nobody. Weak, polite, and the lesson of the floor: parried, it floats. */
public final class Floor18Passer extends Floor18Sleeper {
   public static final int GREET = FIRST, THRUST = FIRST + 1, AFTER_YOU = FIRST + 2;
   /** Its umbrella is open and carries it. */
   static final int UMBRELLA = 0;
   private boolean greeted, up;
   private int over, blows;

   public Floor18Passer(EntityType<? extends Floor18Passer> type, Level level) {
      super(type, level);
   }

   /** One of six hats, six colours. */
   Floor18Passer dressed(int n) {
      this.form(n % 6 + 1);
      return this;
   }

   /** He has seen the Watch already: no hat is lifted to a hunter, and he comes under an open umbrella. */
   void arrives() {
      this.greeted = true;
   }

   @Override
   public String shape() {
      return "passer" + Math.clamp(this.form() - 1, 0, 5);
   }

   @Override
   protected double senses() {
      return 10.0;
   }

   @Override
   protected int waking() {
      return 34;
   }

   @Override
   protected boolean flies() {
      return this.up;
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.2F, 0.8F);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      ServerPlayer hunter = this.act() == WAKE && this.age > 14 ? this.nearest() : null;
      if (hunter != null) {
         // the hat has turned round already; now the coat
         this.face(hunter.getX(), hunter.getZ(), 11.0F);
      }
   }

   private void umbrella(boolean open) {
      if (this.up != open) {
         this.up = open;
         this.flag(UMBRELLA, open);
         this.setNoGravity(open);
         this.sound(SoundEvents.ENDER_DRAGON_FLAP, 0.6F, open ? 1.8F : 1.5F);
      }
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      double dy = hunter.getY() - this.getY();
      this.over = dy > 3.0 ? this.over + 1 : this.up ? this.over : 0;
      if (this.over >= 40 || this.up) {
         this.umbrella(true);
         this.face(hunter.getX(), hunter.getZ(), 10.0F);
         if (dy < -1.5 || hunter.onGround() && Math.abs(dy) < 1.0 && this.onGround()) {
            // down again, gently
            this.glide(this.position().add(0, -3, 0), 0.16);
            if (this.onGround()) {
               this.umbrella(false);
               this.over = 0;
            }
         } else {
            Vec3 at = hunter.position(), off = this.position().subtract(at).multiply(1, 0, 1);
            off = off.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : off.normalize().scale(2.0);
            this.glide(at.add(off.x, 0.2, off.z), 0.2);
         }
      } else {
         this.stalk(hunter, 2.3, this.gap > 20 && distance < 5 ? 0.6 : 1.0);
      }
      if (this.gap <= 0 && distance < 7.0 && !this.greeted) {
         this.greeted = true;
         this.act(GREET);
      } else if (this.gap <= 0 && distance < 3.0 && Math.abs(dy) < 2.4) {
         this.act(this.blows++ % 3 == 2 ? AFTER_YOU : THRUST);
      } else if (this.tickCount % 14 == 0 && !this.up && this.walkAnimation.speed() > 0.2F) {
         this.sound(SoundEvents.STONE_HIT, 0.25F, 1.7F);
      }
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      if (this.up) {
         this.setDeltaMovement(this.getDeltaMovement().scale(0.6));
      }
      switch (act) {
         case GREET -> {
            if (hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 12.0F);
            }
            if (this.age == 8) {
               this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 0.8F, 1.4F);
            }
            if (this.age >= 30) {
               this.done(6);
            }
         }
         case THRUST -> {
            if (hunter != null && this.age < 11) {
               this.face(hunter.getX(), hunter.getZ(), 9.0F);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.0F, 1.4F);
            }
            if (this.age == 6) {
               this.sound(SoundEvents.TRIPWIRE_CLICK_ON, 0.8F, 1.6F);
            }
            if (this.age == 13 && !this.up) {
               this.lunge(0.35, 0.02);
            }
            if (this.age == 15) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, 1.5F);
               this.strike(0, 3.2, 50.0F, 0.6F, -2.6, 2.6, false);
               if (this.parried) {
                  this.adrift(level);
                  return;
               }
            }
            if (this.age >= 26) {
               this.done(45);
            }
         }
         case AFTER_YOU -> {
            if (hunter != null && this.age < 12) {
               this.face(hunter.getX(), hunter.getZ(), 9.0F);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.0F, 0.8F);
            }
            if (this.age % 4 == 2 && this.age < 19) {
               Vec3 at = this.ahead(1.2);
               level.sendParticles(new net.minecraft.core.particles.DustParticleOptions(Vec3.fromRGB24(ORANGE).toVector3f(), 1.1F), at.x, at.y + 0.3, at.z, 5, 0.5, 0.1, 0.5, 0);
            }
            if (this.age == 19) {
               this.sound(SoundEvents.ENDER_DRAGON_FLAP, 0.8F, 1.8F);
               Vec3 at = this.ahead(1.4);
               level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.6, at.z, 10, 0.5, 0.4, 0.5, 0.04);
               this.strike(0, 2.6, 90.0F, 0.4F, -2.6, 2.6, true);
               if (this.parried) {
                  this.adrift(level);
                  return;
               }
            }
            if (this.age >= 36) {
               this.done(110);
            }
         }
         case ADRIFT -> {
            if (!this.drifting()) {
               this.done(10);
            }
         }
         default -> this.done(10);
      }
   }

   @Override
   protected void tickDeath() {
      super.tickDeath();
      if (this.deathTime == 14 && !this.level().isClientSide && this.stage != null) {
         // the hat stays where it was, and turns
         this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.0F, 0.6F);
         this.stage.prop("hat" + Math.clamp(this.form() - 1, 0, 5), this.stage.x(this.getX()), this.stage.y(this.getY()), this.stage.z(this.getZ()), this.yBodyRot, 0);
      }
   }
}
