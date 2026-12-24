package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** The two horses nearest the coach, harnessed so long that they are one beast, with the coach's pole grown in between. */
public final class Floor07Wheeler extends Floor07Beast {
   public static final int POLE = FIRST, HEADS = FIRST + 1, WAVE = FIRST + 2, STUCK = FIRST + 3;
   /** The wave: warned this long, then as many blocks a tick, as far. */
   public static final int WAVE_AT = 26;
   public static final double WAVE_PACE = 0.5, WAVE_FAR = 14.0;
   private final Set<UUID> washed = new HashSet<>();
   private int waves;

   public Floor07Wheeler(EntityType<? extends Floor07Wheeler> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "wheeler";
   }

   @Override
   protected float fallRadius() {
      return 3.5F;
   }

   @Override
   public int fallTicks() {
      return 28;
   }

   @Override
   protected float fallPower() {
      return 2.4F;
   }

   @Override
   protected boolean needsRoom() {
      return true;
   }

   @Override
   protected double pace() {
      return 0.3;
   }

   @Override
   protected void risen(ServerLevel level, boolean hit) {
      if (hit) {
         this.done(24);
      } else {
         // nobody there: the heads fall out over it
         this.act(STUCK);
      }
   }

   @Override
   protected void stand(ServerLevel level, ServerPlayer hunter, double distance) {
      float off = this.off(hunter);
      this.waves = Math.max(0, this.waves - 1);
      if (this.gap <= 0) {
         if (distance < 3.2 && off < 40.0F && this.random.nextInt(3) > 0) {
            this.act(HEADS);
            return;
         }
         if (distance < 5.0 && off < 90.0F) {
            this.flag(1, this.random.nextBoolean());
            this.act(POLE);
            return;
         }
         if (this.waves == 0 && distance > 4.5 && distance < 14.0 && off < 12.0F && !this.ashore()) {
            this.waves = 180;
            this.act(WAVE);
            return;
         }
      }
      if (distance > 3.0) {
         this.tread(hunter, 2.9, 0.17, 4.5F);
      } else {
         this.face(hunter.getX(), hunter.getZ(), 4.5F);
      }
      if (distance > 4.5 && distance < 14.0) {
         this.face(hunter.getX(), hunter.getZ(), 3.0F);
      }
      if (this.tickCount % 14 == 0) {
         this.sound(SoundEvents.HORSE_STEP_WOOD, 1.1F, 0.45F);
      }
   }

   @Override
   protected void blow(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case POLE -> {
            if (this.age == 1) {
               this.sound(SoundEvents.WOOD_BREAK, 1.6F, 0.5F);
            }
            if (this.age < 14 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 3.0F);
            }
            if (this.age == 22) {
               boolean there = this.inReach(5.2, 200.0F);
               int hit = this.swing(5.0, 200.0F, 1.8F);
               this.sound(SoundEvents.WOOD_HIT, 1.8F, 0.35F);
               if (there && hit == 0) {
                  // turned away, or slipped under: the pole drags the two apart
                  this.act(STUCK);
                  return;
               }
            }
            if (this.age >= 40) {
               this.done(70);
            }
         }
         case HEADS -> {
            if (this.age == 1) {
               this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.6F, 0.5F);
            }
            if (this.age == 14 || this.age == 28) {
               this.swing(3.4, 60.0F, this.age == 14 ? 0.7F : 0.9F);
               this.sound(SoundEvents.WOOD_HIT, 1.3F, 0.7F);
            }
            if (this.age >= 42) {
               this.done(44);
            }
         }
         case WAVE -> this.wave(level);
         case STUCK -> {
            if (this.age == 1) {
               this.sound(SoundEvents.WOOD_BREAK, 1.4F, 0.4F);
               this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.6F, 0.5F);
            }
            if (this.age >= 50) {
               this.done(16);
            }
         }
         default -> this.done(10);
      }
   }

   /** A front of water nine wide runs on before it: over nothing dry, and not through walls. */
   private void wave(ServerLevel level) {
      if (this.age == 1) {
         this.washed.clear();
         this.sound(SoundEvents.CONDUIT_DEACTIVATE, 1.6F, 0.7F);
      }
      if (this.age == WAVE_AT) {
         this.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 2.0F, 0.5F);
      }
      double front = 2.0 + (this.age - WAVE_AT) * WAVE_PACE;
      if (this.age >= WAVE_AT && front <= WAVE_FAR) {
         double yaw = Math.toRadians(this.getYRot()), fx = -Math.sin(yaw), fz = Math.cos(yaw);
         for (ServerPlayer player : this.hunters(20.0)) {
            double dx = player.getX() - this.getX(), dz = player.getZ() - this.getZ(), along = dx * fx + dz * fz, across = dx * fz - dz * fx;
            if (Math.abs(along - front) > 0.8 || Math.abs(across) > 4.6 || player.getY() > this.waterY() + 0.75 || !this.inWater(player.getX(), player.getZ()) || this.washed.contains(player.getUUID())) {
               continue;
            }
            if (!Floor07Water.straight(this.fx(player.getX() - fx * along), this.fz(player.getZ() - fz * along), this.fx(player.getX()), this.fz(player.getZ()), true)) {
               continue; // behind something
            }
            this.washed.add(player.getUUID());
            if (this.burnt(player, 1.2F)) {
               player.setDeltaMovement(fx * 0.9, 0.32, fz * 0.9);
               player.hurtMarked = true;
            }
         }
      }
      if (front > WAVE_FAR + 6.0) {
         this.done(40);
      }
   }
}
