package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** A wading beast on legs like poles, a coach lamp at its beak: the one thing here that makes no ripple. */
public final class Floor07Stilt extends Floor07Mob {
   public static final int SPILL = FIRST, STAB = FIRST + 1;
   private double oilX, oilZ;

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
         if (distance < 4.6 && this.off(hunter) < 15.0F) {
            this.act(STAB);
            return;
         }
         if (distance > 4.0 && distance < 11.5 && this.off(hunter) < 40.0F && this.hasLineOfSight(hunter)) {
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
      }
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      if (act == SPILL) {
         if (this.age == 1) {
            this.sound(SoundEvents.LANTERN_PLACE, 1.6F, 0.6F);
            this.oilX = hunter == null ? this.ahead(6.0).x : hunter.getX();
            this.oilZ = hunter == null ? this.ahead(6.0).z : hunter.getZ();
            this.mark(this.oilX, this.waterY() + 0.45, this.oilZ, 2.5, 22, 0.3F, 0xFF9A3C, () -> {
               this.patch(this.oilX, this.waterY() + 0.45, this.oilZ, 2.5, 100, false);
               Floor07Water.fire(this.oilX, this.oilZ, 2.6, level.getGameTime() + 100);
               if (this.stage != null) {
                  this.stage.prop("oil", this.fx(this.oilX), -0.1, this.fz(this.oilZ), level.random.nextInt(4) * 90.0F, 0).passing(104);
               }
               level.playSound(null, this.oilX, this.waterY(), this.oilZ, SoundEvents.FIRECHARGE_USE, net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, 0.8F);
            });
         }
         if (this.age == 6) {
            this.sound(SoundEvents.LAVA_EXTINGUISH, 0.5F, 1.4F);
         }
         if (this.age >= 38) {
            this.done(140);
         }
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

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.LANTERN_PLACE, 1.5F, 0.5F);
   }
}
