package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** A coach horse drawn out long, still in its blinkers: it sees only what is before it. */
public final class Floor07Coacher extends Floor07Beast {
   public static final int FORELEGS = FIRST, KICK = FIRST + 1, PLUNGE = FIRST + 2;
   /** Ticks it has not seen its hunter. */
   private int lost;
   /** When it may next go under and round behind. */
   private int nextPlunge;

   public Floor07Coacher(EntityType<? extends Floor07Coacher> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "coacher";
   }

   @Override
   protected void risen(ServerLevel level, boolean hit) {
      if (this.nextPlunge < this.tickCount + 60) {
         this.nextPlunge = this.tickCount + 60 + this.random.nextInt(60);
      }
      super.risen(level, hit);
   }

   @Override
   protected void stand(ServerLevel level, ServerPlayer hunter, double distance) {
      float off = this.off(hunter);
      if (this.gap <= 0 && off > 135.0F && distance < 3.6) {
         this.lost = 0;
         this.act(KICK);
         return;
      }
      if (this.gap <= 20 && this.tickCount >= this.nextPlunge && distance > 2.2 && distance < 10.0 && this.mayRound(hunter)) {
         this.lost = 0;
         this.flag(0, false);
         this.nextPlunge = this.tickCount + 240 + this.random.nextInt(100);
         this.act(PLUNGE);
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
      if (distance < 7.0 && (this.gap > 14 || this.crowded(hunter)) && this.orbit(hunter.getX(), hunter.getZ(), 4.6, 0.2, false)) {
         // between blows it gives ground, and passes sideways round its hunter with its eyes on them
         this.face(hunter.getX(), hunter.getZ(), 8.0F);
         if (this.tickCount % 9 == 0) {
            this.sound(SoundEvents.HORSE_STEP_WOOD, 0.6F, 0.7F);
         }
         return;
      }
      if (distance > 2.5) {
         this.tread(hunter, 2.4, 0.25, 10.0F);
      } else {
         this.face(hunter.getX(), hunter.getZ(), 7.0F);
      }
      if (this.tickCount % 11 == 0 && distance > 2.6) {
         this.sound(SoundEvents.HORSE_STEP_WOOD, 0.7F, 0.6F);
      }
      if (this.gap <= 0 && distance < 3.1 && off < 40.0F && !this.crowded(hunter)) {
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
            for (ServerPlayer player : this.strike(180.0F, 3.2, 70.0F, 1.2F)) {
               Fight.throwBack(player, this.getX(), this.getZ(), 6.0, 0.42);
            }
            this.sound(SoundEvents.WOOD_HIT, 1.6F, 0.4F);
         }
         if (this.age >= 30) {
            this.done(70);
         }
      } else if (act == PLUNGE) {
         if (this.age == 1) {
            this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.4F, 0.5F);
         }
         if (this.age < 8 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 9.0F);
         }
         if (this.age == 13) {
            this.sound(SoundEvents.GENERIC_SPLASH, 1.3F, 0.6F);
            this.burst(level, 0.9);
         }
         if (this.age >= 18) {
            if (this.ashore()) {
               this.done(10);
            } else {
               this.act(BEHIND);
            }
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
