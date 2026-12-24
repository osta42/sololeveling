package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** A coach horse drawn out long, still in its blinkers: it sees only what is before it. */
public final class Floor07Coacher extends Floor07Beast {
   public static final int FORELEGS = FIRST, KICK = FIRST + 1;
   /** Ticks it has not seen its hunter. */
   private int lost;

   public Floor07Coacher(EntityType<? extends Floor07Coacher> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "coacher";
   }

   @Override
   protected void stand(ServerLevel level, ServerPlayer hunter, double distance) {
      float off = this.off(hunter);
      if (this.gap <= 0 && off > 135.0F && distance < 3.4) {
         this.lost = 0;
         this.act(KICK);
         return;
      }
      if (off > 50.0F && distance < 7.0) {
         // the blinkers: it has lost you, and swings its head for a moment
         this.flag(0, true);
         if (++this.lost < 12) {
            return;
         }
         this.face(hunter.getX(), hunter.getZ(), 9.0F);
         return;
      }
      this.lost = 0;
      this.flag(0, false);
      if (distance > 2.5) {
         this.tread(hunter, 2.4, 0.25, 10.0F);
      } else {
         this.face(hunter.getX(), hunter.getZ(), 7.0F);
      }
      if (this.tickCount % 11 == 0 && distance > 2.6) {
         this.sound(SoundEvents.HORSE_STEP_WOOD, 0.7F, 0.6F);
      }
      if (this.gap <= 0 && distance < 3.1 && off < 40.0F) {
         this.act(FORELEGS);
      }
   }

   @Override
   protected void blow(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      if (act == FORELEGS) {
         if (this.age == 1) {
            this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.4F, 0.6F);
         }
         if (this.age < 11 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 5.0F);
         }
         if (this.age == 14 || this.age == 26) {
            this.swing(3.2, 80.0F, this.age == 14 ? 0.7F : 0.9F);
            this.sound(SoundEvents.WOOD_HIT, 1.3F, 0.5F);
            this.sound(SoundEvents.GENERIC_SPLASH, 0.5F, 1.0F);
         }
         if (this.age >= 40) {
            this.done(50);
         }
      } else if (act == KICK) {
         if (this.age == 1) {
            this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.4F, 0.8F);
         }
         if (this.age == 16) {
            if (this.swingAt(180.0F, 3.0, 70.0F, 1.2F) > 0) {
               for (ServerPlayer player : this.hunters(5.0)) {
                  if (this.off(player) > 130.0F) {
                     player.knockback(1.3, this.getX() - player.getX(), this.getZ() - player.getZ());
                     player.hurtMarked = true;
                  }
               }
            }
            this.sound(SoundEvents.WOOD_HIT, 1.6F, 0.4F);
         }
         if (this.age >= 30) {
            this.done(70);
         }
      } else {
         this.done(10);
      }
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      // from beside it, past the blinkers
      if (!this.level().isClientSide && !this.under() && source.getEntity() instanceof ServerPlayer player) {
         float off = this.off(player);
         if (off > 50.0F && off < 135.0F) {
            amount *= 1.25F;
         }
      }
      return super.hurt(source, amount);
   }
}
