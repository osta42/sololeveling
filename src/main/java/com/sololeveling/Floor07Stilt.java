package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** A wading beast on legs like poles, a coach lamp at its beak: the one thing here that makes no ripple. */
public final class Floor07Stilt extends Floor07Mob {
   public static final int SPILL = FIRST, STAB = FIRST + 1, STRIDE = FIRST + 2, RAKE = FIRST + 3;
   /** How wide the oil burns, as drawn and as felt; and what its leg flings out of it. */
   private static final double OIL = 2.5, DROPS = 1.5, STEP = 1.2;
   private double oilX, oilZ;
   /** When the oil on the water goes out, in the world's time; whether its leg has been through it. */
   private long oilUntil;
   private boolean raked;
   private int nextSpill, nextStride;
   private double toX, toZ;

   public Floor07Stilt(EntityType<? extends Floor07Stilt> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "stilt";
   }

   @Override
   protected int waking() {
      return 26;
   }

   @Override
   protected int dying() {
      return 52;
   }

   @Override
   public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
      if (!this.level().isClientSide && this.asleep() && this.stage != null && Floor07.waits(this.stage, this)) {
         return false;
      }
      return super.hurt(source, amount);
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      this.face(hunter.getX(), hunter.getZ(), 5.0F);
      if (this.gap <= 0) {
         if (distance < 4.4 && this.tickCount >= this.nextStride && this.over(hunter)) {
            this.nextStride = this.tickCount + 150;
            this.act(STRIDE);
            return;
         }
         double oil = Math.hypot(this.oilX - this.getX(), this.oilZ - this.getZ());
         if (!this.raked && this.oilUntil - level.getGameTime() > 24 && oil < 11.0 && flat(this.oilX, this.oilZ, hunter) < 9.0 && distance > 3.5) {
            // its own oil is burning: it wades up to the edge, and puts a leg in
            if (oil < OIL * WIDER + 1.2) {
               this.raked = true;
               this.act(RAKE);
               return;
            }
            if (Floor07Water.straight(this.fx(this.getX()), this.fz(this.getZ()), this.fx(this.oilX), this.fz(this.oilZ), false)) {
               this.go(this.oilX, this.oilZ, 0.2);
               this.face(this.oilX, this.oilZ, 6.0F);
               return;
            }
         }
         if (distance < 4.6 && this.off(hunter) < 15.0F) {
            this.act(STAB);
            return;
         }
         if (this.tickCount >= this.nextSpill && distance > 4.0 && distance < 11.5 && this.off(hunter) < 40.0F && this.hasLineOfSight(hunter)) {
            this.act(SPILL);
            return;
         }
      }
      if (distance > 10.5 || !this.hasLineOfSight(hunter)) {
         this.tread(hunter, 4.0, 0.15, 5.0F);
      } else if (distance < 5.5 && this.gap > 20) {
         // a slow step back, where there is water to step into
         double d = Math.max(0.1, distance), bx = this.getX() + (this.getX() - hunter.getX()) / d * 1.5, bz = this.getZ() + (this.getZ() - hunter.getZ()) / d * 1.5;
         int cx = (int)Math.round(this.fx(bx)), cz = (int)Math.round(this.fz(bz));
         if (Floor07Water.room(cx, cz) && Floor07Water.wet(cx, cz)) {
            this.go(bx, bz, 0.1);
         }
      } else if (this.gap > 0 && distance < 10.5) {
         // it never stands long where it was last seen
         this.orbit(hunter.getX(), hunter.getZ(), Math.max(7.0, distance), 0.09, true);
      }
   }

   /** Finds a place on the far side of a hunter to step to, all the way free. */
   private boolean over(ServerPlayer hunter) {
      double x = this.fx(this.getX()), z = this.fz(this.getZ()), hx = this.fx(hunter.getX()), hz = this.fz(hunter.getZ()), a = Math.atan2(hz - z, hx - x);
      for (double turn : new double[] {0.0, 0.35, -0.35}) {
         for (double far = 5.5; far >= 3.5; far -= 1.0) {
            int tx = (int)Math.round(hx + Math.cos(a + turn) * far), tz = (int)Math.round(hz + Math.sin(a + turn) * far);
            if (Floor07Water.wet(tx, tz) && this.fits(tx, tz) && Floor07Water.straight(x, z, tx, tz, false)) {
               this.toX = this.wx(tx);
               this.toZ = this.wz(tz);
               return true;
            }
         }
      }
      return false;
   }

   /** Astride a hunter it shoves nobody aside. */
   @Override
   public boolean isPushable() {
      return this.act() != STRIDE && super.isPushable();
   }

   @Override
   protected void doPush(net.minecraft.world.entity.Entity entity) {
      if (this.act() != STRIDE) {
         super.doPush(entity);
      }
   }

   /** Burning oil lies here from now on, on the water or on stone. */
   private void light(ServerLevel level, double x, double z, double radius, int ticks, int state) {
      double y = this.footing(this.fx(x), this.fz(z)), high = y - this.home.getY();
      this.patch(x, y + 0.6, z, radius, ticks, false);
      Floor07Water.fire(x, z, radius, level.getGameTime() + ticks);
      if (this.stage != null) {
         this.stage.prop("oil", this.fx(x), high < 0.0 ? -0.1 : high + 0.03, this.fz(z), level.random.nextInt(4) * 90.0F, state).size((float)(radius / OIL)).passing(ticks + 4);
      }
      level.playSound(null, x, y + 0.5, z, SoundEvents.FIRECHARGE_USE, net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, 0.8F);
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      if (act == SPILL) {
         if (this.age == 1) {
            this.sound(SoundEvents.LANTERN_PLACE, 1.6F, 0.6F);
            this.oilX = hunter == null ? this.ahead(6.0).x : hunter.getX();
            this.oilZ = hunter == null ? this.ahead(6.0).z : hunter.getZ();
            this.nextSpill = this.tickCount + 230;
            this.mark(this.oilX, this.waterY() + 0.45, this.oilZ, OIL, 22, 0.3F, 0xFF9A3C, () -> {
               this.light(level, this.oilX, this.oilZ, OIL * WIDER, 100, 0);
               this.oilUntil = level.getGameTime() + 100;
               this.raked = false;
            });
         }
         if (this.age == 6) {
            this.sound(SoundEvents.LAVA_EXTINGUISH, 0.5F, 1.4F);
         }
         if (this.age >= 38) {
            this.done(8);
         }
      } else if (act == STRIDE) {
         this.stride(hunter);
      } else if (act == RAKE) {
         this.rake(level, hunter);
      } else if (act == STAB) {
         if (this.age == 1) {
            this.sound(SoundEvents.BAMBOO_WOOD_HIT, 1.6F, 0.5F);
         }
         if (this.age < 10 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 5.0F);
         }
         if (this.age == 16) {
            this.swing(4.5, 26.0F, 1.2F);
            this.sound(SoundEvents.WOOD_HIT, 1.6F, 1.3F);
            this.sound(SoundEvents.GENERIC_SPLASH, 0.6F, 1.4F);
         }
         // the beak is fast in the bed: now
         if (this.age >= 46) {
            this.done(60);
         }
      } else {
         this.done(10);
      }
   }

   /** Up go the long legs, over the hunter's head, and down on the far side. The first foot comes down where they stood. */
   private void stride(ServerPlayer hunter) {
      if (this.age == 1) {
         if (hunter == null || !this.over(hunter)) {
            this.done(10);
            return;
         }
         this.sound(SoundEvents.BAMBOO_WOOD_HIT, 1.5F, 0.4F);
         this.mark(hunter.getX(), this.footing(this.fx(hunter.getX()), this.fz(hunter.getZ())) + 0.4, hunter.getZ(), STEP, 18, 0.6F, 0xFF9A3C, null);
      }
      if (this.age == 10) {
         this.sound(SoundEvents.BAMBOO_WOOD_HIT, 1.2F, 0.7F);
      }
      if (this.age == 19 || this.age == 32) {
         this.sound(SoundEvents.GENERIC_SPLASH, 1.0F, 0.8F);
      }
      if (this.age >= 10 && this.age < 34) {
         this.go(this.toX, this.toZ, 0.44);
      } else if (this.age >= 34 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 14.0F);
      }
      if (this.age >= 46) {
         this.done(12);
      }
   }

   /** A leg goes back, and through the burning oil: three gouts of it fly on toward the hunter. */
   private void rake(ServerLevel level, ServerPlayer hunter) {
      if (this.age < 12) {
         this.face(this.oilX, this.oilZ, 9.0F);
      }
      if (this.age == 1) {
         this.sound(SoundEvents.BAMBOO_WOOD_HIT, 1.6F, 0.4F);
         this.sound(SoundEvents.LAVA_EXTINGUISH, 0.6F, 1.2F);
      }
      if (this.age == 4) {
         double fromX = this.oilX, fromZ = this.oilZ, far = OIL * WIDER + DROPS * WIDER;
         double tx = hunter == null ? fromX : hunter.getX(), tz = hunter == null ? fromZ : hunter.getZ(), d = Math.hypot(tx - fromX, tz - fromZ);
         double a = d > 1.5 ? Math.atan2(tz - fromZ, tx - fromX) : Math.atan2(fromZ - this.getZ(), fromX - this.getX());
         for (int i = -1; i <= 1; i++) {
            double out = i == 0 ? Math.clamp(d, far, 8.0) : far, x = fromX + Math.cos(a + i * 0.7) * out, z = fromZ + Math.sin(a + i * 0.7) * out;
            if (Floor07Water.walks((int)Math.round(this.fx(x)), (int)Math.round(this.fz(z)))) {
               this.mark(x, this.footing(this.fx(x), this.fz(z)) + 0.45, z, DROPS, 22, 0.5F, 0xFF9A3C, () -> this.light(level, x, z, DROPS * WIDER, 60, 1));
            }
         }
      }
      if (this.age == 20) {
         this.sound(SoundEvents.GENERIC_SPLASH, 1.3F, 0.7F);
         this.sound(SoundEvents.FIRECHARGE_USE, 1.4F, 0.6F);
      }
      if (this.age >= 19 && this.age <= 25) {
         // the fire on its way
         double k = (this.age - 18) / 7.0, y = this.waterY() + 0.7 + 2.0 * Math.sin(Math.PI * k), a = Math.toRadians(this.getYRot());
         for (int i = -1; i <= 1; i++) {
            double out = 2.0 + 7.0 * k, b = a + i * 0.4 * k;
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME, this.getX() - Math.sin(b) * out, y, this.getZ() + Math.cos(b) * out, 7, 0.25, 0.2, 0.25, 0.02);
         }
      }
      if (this.age >= 40) {
         this.done(34);
      }
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.LANTERN_PLACE, 1.5F, 0.5F);
   }
}
