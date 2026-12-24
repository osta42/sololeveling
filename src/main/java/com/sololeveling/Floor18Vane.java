package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A Vane: a weathercock that has left its roof, flat as a plate. Edge-on it is only a line, but it must show its broad side before it strikes. */
public final class Floor18Vane extends Floor18Sleeper {
   public static final int POINT = FIRST, WHEEL = FIRST + 1, LOW = FIRST + 2, SPUN = FIRST + 3, CAUGHT = FIRST + 4;
   private static final int DIVE = 11;
   private final Set<Integer> hit = new HashSet<>();
   private Vec3 aim = new Vec3(0, 0, 1);
   private int blows;
   private double around = 1.0;

   public Floor18Vane(EntityType<? extends Floor18Vane> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "vane";
   }

   @Override
   protected double senses() {
      return 12.0;
   }

   @Override
   protected int waking() {
      return 26;
   }

   @Override
   protected boolean flies() {
      return true;
   }

   @Override
   protected float open() {
      return this.act() == SPUN || this.act() == CAUGHT ? 1.15F : 1.0F;
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.IRON_TRAPDOOR_OPEN, 1.0F, 1.2F);
      this.setNoGravity(true);
   }

   /** The height of what is under a place: streets, or the roofs a hunter stands on. */
   private double floor(ServerPlayer hunter) {
      return this.stage == null ? hunter.getY() : Math.max(this.stage.world(0, 0, 0).y, Math.min(hunter.getY(), this.getY() + 2.0));
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()) + 0.16 * this.around;
      double base = hunter.onGround() ? hunter.getY() : Math.min(hunter.getY(), this.getY());
      Vec3 to = new Vec3(hunter.getX() + Math.cos(a) * 5.5, base + 4.3 + 0.4 * Math.sin(this.tickCount * 0.11), hunter.getZ() + Math.sin(a) * 5.5);
      this.glide(to, distance > 14 ? 0.42 : 0.26);
      // it goes round with its edge to the hunter
      this.face(hunter.getX(), hunter.getZ(), 7.0F);
      if (this.tickCount % 90 == 0) {
         this.around = -this.around;
      }
      if (this.gap <= 0 && distance < 12.0) {
         boolean level2 = Math.abs(hunter.getY() - this.getY()) < 1.9 && distance < 5.5;
         this.act(level2 || !hunter.onGround() && distance < 5 && this.random.nextInt(3) == 0 ? WHEEL : POINT);
      }
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case POINT -> {
            if (this.age == 1) {
               this.hit.clear();
               this.sound(SoundEvents.IRON_TRAPDOOR_OPEN, 1.0F, 1.7F);
            }
            if (this.age < 7) {
               if (hunter != null) {
                  this.aim = hunter.position().add(0, 0.9, 0).subtract(this.position().add(0, 0.6, 0)).normalize();
                  this.face(hunter.getX(), hunter.getZ(), 40.0F);
               } else {
                  this.aim = this.ahead(1).subtract(this.position()).add(0, -0.4, 0).normalize();
               }
            }
            if (this.age == 7) {
               // stops dead, with a squeak: it does not turn again
               this.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, 1.2F, 2.0F);
            }
            if (this.age < 20) {
               this.setDeltaMovement(this.getDeltaMovement().scale(0.6));
               if (this.age >= 6 && this.age % 3 == 0) {
                  Vec3 from = this.position().add(0, 0.6, 0);
                  lane(level, from, from.add(this.aim.scale(14)), 0.6);
               }
            } else if (this.age < 20 + DIVE) {
               if (this.age == 20) {
                  this.sound(SoundEvents.TRIDENT_THROW.value(), 0.9F, 1.5F);
               }
               this.setDeltaMovement(this.aim.scale(1.27));
               this.hasImpulse = true;
               this.cut(1.2, 1.1F, 1.7);
               if (this.parried) {
                  this.act(SPUN);
                  return;
               }
               if (this.linen()) {
                  this.act(CAUGHT);
                  return;
               }
               if ((this.horizontalCollision || this.verticalCollision) && this.age > 21) {
                  this.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, 1.0F, 0.9F);
                  this.age = 20 + DIVE;
               }
            } else {
               this.setDeltaMovement(this.getDeltaMovement().scale(0.5).add(0, 0.06, 0));
               if (this.age >= 40) {
                  this.after(50);
               }
            }
         }
         case WHEEL -> {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.7));
            if (this.age == 1) {
               this.hit.clear();
               this.sound(SoundEvents.IRON_TRAPDOOR_OPEN, 1.0F, 1.4F);
            }
            if (this.age < 17) {
               if (this.age % 4 == 0) {
                  this.sound(SoundEvents.CHAIN_STEP, 0.9F, 0.8F + this.age * 0.06F);
                  circle(level, this.getX(), this.getY() + 0.6, this.getZ(), 2.8, ORANGE, 22);
               }
            } else if (this.age < 27) {
               if (this.age == 17) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.7F);
               }
               this.cut(2.8, 0.8F, 1.2);
               if (this.parried) {
                  this.act(SPUN);
                  return;
               }
            } else if (this.age >= 34) {
               this.after(80);
            }
         }
         case LOW -> {
            // tired: it hangs a little over the ground, within reach
            double down = hunter == null ? this.getY() : this.floor(hunter) + 1.4;
            this.glide(new Vec3(this.getX(), down, this.getZ()), 0.22);
            if (this.age >= 52) {
               this.done(24);
            }
         }
         case SPUN -> {
            if (this.age == 1) {
               this.sound(SoundEvents.CHAIN_BREAK, 1.0F, 1.3F);
            }
            double chest = hunter == null ? this.getY() : this.floor(hunter) + 0.9;
            this.glide(new Vec3(this.getX(), chest, this.getZ()), 0.2);
            if (this.age % 6 == 0) {
               this.sound(SoundEvents.CHAIN_STEP, 0.6F, 1.6F - this.age * 0.012F);
            }
            if (this.age >= 50) {
               this.done(30);
            }
         }
         case CAUGHT -> {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.3).add(0, -0.03, 0));
            if (this.age == 1 || this.age % 10 == 0) {
               this.sound(SoundEvents.WOOL_BREAK, 1.0F, 0.7F);
            }
            if (this.age >= 40) {
               this.done(30);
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

   private void after(int gap) {
      if (++this.blows % 2 == 0) {
         this.act(LOW);
      } else {
         this.done(gap);
      }
   }

   /** Its edge, along the way it goes: everyone it meets, once. */
   private void cut(double reach, float power, double tall) {
      this.parried = false;
      Vec3 at = this.position().add(0, 0.6, 0);
      for (ServerPlayer player : this.hunters(6.0)) {
         double dy = player.getY() + 0.9 - at.y;
         if (this.hit.contains(player.getId()) || flat(at.x, at.z, player) > reach + 0.3 || Math.abs(dy) > tall) {
            continue;
         }
         this.hit.add(player.getId());
         PlayerData data = Sys.data(player);
         boolean ready = data.time("parry.until") >= this.level().getGameTime();
         if (player.hurt(this.damageSources().mobAttack(this), this.power(power))) {
            player.knockback(0.5, this.getX() - player.getX(), this.getZ() - player.getZ());
         } else if (ready && data.time("parry.until") == 0L) {
            this.parried = true;
         }
      }
   }

   /** One that dives through the washing is caught in it. */
   private boolean linen() {
      if (this.stage == null) {
         return false;
      }
      double x = this.stage.x(this.getX()), y = this.stage.y(this.getY()) + 0.6, z = this.stage.z(this.getZ());
      for (double[] l : Floor18Shapes.LINES) {
         if (y > 4.0 && y < 7.6 && Floor18City.toLine(new double[][] {{l[0], l[1]}, {l[2], l[3]}}, x, z) < 0.8) {
            return true;
         }
      }
      return false;
   }

   @Override
   public void die(net.minecraft.world.damagesource.DamageSource source) {
      super.die(source);
      this.setDeltaMovement(0, 0.1, 0);
      this.sound(SoundEvents.IRON_TRAPDOOR_OPEN, 1.0F, 0.6F);
   }

   @Override
   protected void tickDeath() {
      super.tickDeath();
      if (this.deathTime == 20) {
         this.sound(SoundEvents.TRIDENT_HIT_GROUND, 1.0F, 0.8F);
      }
      if (this.deathTime == this.dying() - 1 && !this.level().isClientSide && this.stage != null) {
         // it stands in the paving for a while
         this.stage.prop("vane", this.stage.x(this.getX()), this.stage.y(this.getY()), this.stage.z(this.getZ()), this.yBodyRot, 5).passing(400);
      }
   }
}
