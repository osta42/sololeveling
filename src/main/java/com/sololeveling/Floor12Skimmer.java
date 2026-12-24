package com.sololeveling;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A pond skater of clear ice: it never walks, it glides dead straight, and where two of its lines cross the ice goes. */
public final class Floor12Skimmer extends Floor12Mob {
   public static final int GLIDE = FIRST, NICK = FIRST + 1, FLIPPED = FIRST + 2, HOP = FIRST + 3;
   public static final int WIND = 14, RUN = 20;
   private double dx, dz, length = 10, fromX, fromZ, lastX, lastZ;
   private boolean aimed;
   private int calm;
   /** Its first glide, laid down beforehand: to where, and after how many ticks. */
   private double[] lesson;

   public Floor12Skimmer(EntityType<? extends Floor12Skimmer> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "skimmer";
   }

   @Override
   protected double senses() {
      return this.group() == 1 ? 9.0 : 14.0;
   }

   void lesson(double x, double z, int wait) {
      this.lesson = new double[] {x, z, wait};
   }

   /** How far it can glide this way from here, up to ten. */
   private double free(double ax, double az) {
      double x = this.fx(), z = this.fz(), t = 0.5;
      while (t <= 10 && this.ice().may(x + ax * t, z + az * t, Floor12Ice.ANY)) {
         t += 0.5;
      }
      return t - 0.5;
   }

   private void glide(double ax, double az, double far, boolean at) {
      this.dx = ax;
      this.dz = az;
      this.length = Math.min(10, far);
      this.aimed = at;
      this.act(GLIDE);
      this.face(this.getX() + ax * 5, this.getZ() + az * 5, 360);
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (Math.hypot(hunter.getX() - this.lastX, hunter.getZ() - this.lastZ) > 1.6) {
         this.lastX = hunter.getX();
         this.lastZ = hunter.getZ();
         this.calm = 0;
      }
      this.calm++;
      if (this.lesson != null) {
         if (--this.lesson[2] <= 0) {
            double ax = this.lesson[0] - this.fx(), az = this.lesson[1] - this.fz(), d = Math.max(0.1, Math.hypot(ax, az));
            this.lesson = null;
            this.glide(ax / d, az / d, this.free(ax / d, az / d), false);
         }
         return;
      }
      this.face(hunter.getX(), hunter.getZ(), 10);
      if (this.gap > 0) {
         return;
      }
      if (distance < 2.6 && Math.abs(hunter.getY() - this.getY()) < 2) {
         this.act(NICK);
         return;
      }
      double hx = this.stage.x(hunter.getX()), hz = this.stage.z(hunter.getZ()), x = this.fx(), z = this.fz();
      if (distance < 9 && this.random.nextFloat() < 0.6F) {
         double ax = (hx - x) / distance, az = (hz - z) / distance, far = this.free(ax, az);
         if (far >= distance - 1.2 && far >= 3) {
            this.glide(ax, az, far, true);
            return;
         }
      }
      // one of sixteen ways: nearer by the map, and under a hunter who stands still if a line lies there already
      short[] map = this.ice().field(hunter, Floor12Ice.ANY);
      double best = 1e9, bx = 0, bz = 0, bl = 0;
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * i / 8, ax = Math.cos(a), az = Math.sin(a), far = this.free(ax, az);
         if (far < 3.5) {
            continue;
         }
         int c = Floor12Ice.at((int)Math.round(x + ax * far), (int)Math.round(z + az * far));
         double score = Math.abs(Math.min(map[c], 400) - 6) + this.random.nextDouble() * 3.0;
         double t = (hx - x) * ax + (hz - z) * az, off = Math.abs((hx - x) * az - (hz - z) * ax);
         if (this.calm > 30 && t > 0 && t < far && off < 1.4) {
            score -= 7;
         }
         if (score < best) {
            best = score;
            bx = ax;
            bz = az;
            bl = far;
         }
      }
      if (bl > 0) {
         this.glide(bx, bz, bl, false);
      } else {
         this.act(HOP);
      }
   }

   @Override
   protected void play(ServerLevel level, int act) {
      switch (act) {
         case GLIDE -> this.gliding(level);
         case NICK -> {
            if (this.age == 1) {
               this.sound(SoundEvents.GLASS_STEP, 1.2F, 1.8F);
            }
            if (this.age == 12) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.7F, 1.7F);
               if (this.arc(0, 2.4, 120, 0.4F, 0)) {
                  this.act(FLIPPED);
                  return;
               }
            }
            if (this.age >= 22) {
               this.done(40);
            }
         }
         case FLIPPED -> {
            if (this.age == 1) {
               this.sound(SoundEvents.GLASS_HIT, 1.4F, 1.6F);
            }
            if (this.age >= 50) {
               this.done(14);
            }
         }
         case HOP -> {
            if (this.age == 6) {
               double[] to = this.ice().nearest(this.fx() + this.random.nextInt(5) - 2, this.fz() + this.random.nextInt(5) - 2, 12, Floor12Ice.ANY);
               if (to != null) {
                  double ax = this.wx(to[0]) - this.getX(), az = this.wz(to[1]) - this.getZ(), d = Math.max(0.3, Math.hypot(ax, az)), s = Math.min(0.5, d * 0.16);
                  this.setDeltaMovement(ax / d * s, 0.3, az / d * s);
               }
            }
            if (this.age >= 22) {
               if (this.free(1, 0) < 0.6 && !this.ice().may(this.fx(), this.fz(), Floor12Ice.ANY)) {
                  this.toWhite(0);
               }
               this.done(6);
            }
         }
         default -> this.done(10);
      }
   }

   private void gliding(ServerLevel level) {
      if (this.age == 1) {
         this.sound(SoundEvents.GLASS_STEP, 1.4F, 1.8F);
      }
      if (this.age < WIND) {
         this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
         return;
      }
      if (this.age == WIND) {
         if (this.length < 1) {
            // shown for a picture, or the ice has gone before it
            double a = Math.toRadians(this.getYRot());
            this.dx = -Math.sin(a);
            this.dz = Math.cos(a);
            this.length = Math.max(1, this.free(this.dx, this.dz));
         }
         this.fromX = this.fx();
         this.fromZ = this.fz();
         this.sound(SoundEvents.BREEZE_SLIDE, 0.9F, 1.6F);
         this.fight().scratch(this, this.fromX, this.fromZ, this.fromX + this.dx * this.length, this.fromZ + this.dz * this.length);
      }
      double gone = Math.hypot(this.fx() - this.fromX, this.fz() - this.fromZ), next = this.length / RUN;
      boolean on = this.age < WIND + RUN && this.ice().may(this.fx() + this.dx * 0.6, this.fz() + this.dz * 0.6, Floor12Ice.ANY);
      if (on) {
         this.setDeltaMovement(this.dx * next, this.getDeltaMovement().y, this.dz * next);
         if (this.age % 3 == 0) {
            level.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + 0.1, this.getZ(), 2, 0.9, 0.02, 0.9, 0.01);
         }
         for (ServerPlayer hunter : this.hunters(6)) {
            if (flat(this.getX(), this.getZ(), hunter) < 1.15 && Math.abs(hunter.getY() - this.getY()) < 1.5 && this.blow(hunter, 0.6F, 1) == 2) {
               this.setDeltaMovement(-this.dx * 0.35, 0.2, -this.dz * 0.35);
               this.fight().crossed(this, gone);
               this.act(FLIPPED);
               return;
            }
         }
         return;
      }
      this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
      this.fight().crossed(this, gone);
      this.done(this.aimed ? 50 : 14);
   }

   @Override
   protected int dying() {
      return 34;
   }

   @Override
   public void die(net.minecraft.world.damagesource.DamageSource source) {
      super.die(source);
      if (!this.level().isClientSide) {
         this.sound(SoundEvents.GLASS_BREAK, 1.0F, 1.7F);
      }
   }

   /** It slides on, the way it was going, and falls apart as it slides. */
   @Override
   protected void tickDeath() {
      if (!this.level().isClientSide && !this.isNoGravity() && this.stage != null) {
         double a = Math.toRadians(this.getYRot()), s = 0.3 * Mth.square(1 - Math.min(1, this.deathTime / 30.0F));
         boolean on = this.ice().may(this.fx() - Math.sin(a), this.fz() + Math.cos(a), Floor12Ice.ANY);
         this.setDeltaMovement(on ? new Vec3(-Math.sin(a) * s, this.getDeltaMovement().y, Math.cos(a) * s) : Vec3.ZERO);
      }
      super.tickDeath();
   }
}
