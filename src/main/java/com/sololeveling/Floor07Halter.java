package com.sololeveling;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** An empty halter, swimming, with a body like a rope of glass behind it. It ties hunters, and lets the others do the rest. */
public final class Floor07Halter extends Floor07Beast {
   public static final int LOOP = FIRST, NIP = FIRST + 1, HOLD = FIRST + 2;
   private static final EntityDataAccessor<Integer> TIED = SynchedEntityData.defineId(Floor07Halter.class, EntityDataSerializers.INT);
   /** Who is tied, and by which: one at a time. */
   static final Map<UUID, Floor07Halter> TIES = new HashMap<>();
   private ServerPlayer held;
   private float healthThen;

   public Floor07Halter(EntityType<? extends Floor07Halter> type, Level level) {
      super(type, level);
   }

   static boolean tied(ServerPlayer hunter) {
      Floor07Halter by = TIES.get(hunter.getUUID());
      return by != null && by.isAlive() && !by.isRemoved() && by.held == hunter && by.act() == HOLD;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(TIED, -1);
   }

   /** Client: whom its strap holds, or null. */
   public Entity holds() {
      int id = this.entityData.get(TIED);
      return id < 0 ? null : this.level().getEntity(id);
   }

   @Override
   public String shape() {
      return "halter";
   }

   @Override
   protected boolean rings() {
      return false;
   }

   @Override
   protected double pace() {
      return 0.32;
   }

   @Override
   protected void stand(ServerLevel level, ServerPlayer hunter, double distance) {
      this.face(hunter.getX(), hunter.getZ(), 12.0F);
      boolean free = !tied(hunter);
      if (distance > (free ? 4.2 : 1.8)) {
         this.tread(hunter, free ? 4.0 : 1.7, this.ashore() ? 0.18 : 0.29, 14.0F);
      }
      if (this.gap > 0) {
         return;
      }
      if (distance < 1.9) {
         this.act(NIP);
      } else if (free && distance < 4.8 && this.off(hunter) < 12.0F) {
         this.act(LOOP);
      }
   }

   @Override
   protected void blow(ServerLevel level, int act) {
      switch (act) {
         case LOOP -> {
            if (this.age == 1) {
               this.sound(SoundEvents.CHAIN_STEP, 1.5F, 1.6F);
            }
            if (this.age == 14) {
               this.sound(SoundEvents.LEASH_KNOT_PLACE, 1.6F, 0.7F);
               for (ServerPlayer player : this.hunters(6.0)) {
                  double d = flat(this.getX(), this.getZ(), player);
                  boolean ahead = Math.sin(Math.toRadians(this.off(player))) * d < 0.8 && this.off(player) < 80.0F;
                  if (d <= 5.2 && ahead && !tied(player) && player.hurt(this.damageSources().mobAttack(this), this.power(0.4F))) {
                     this.held = player;
                     this.healthThen = this.getHealth();
                     TIES.put(player.getUUID(), this);
                     this.entityData.set(TIED, player.getId());
                     this.act(HOLD);
                     return;
                  }
               }
            }
            if (this.age >= 28) {
               this.done(110);
            }
         }
         case NIP -> {
            if (this.age == 12) {
               this.swing(2.0, 80.0F, 0.5F);
               this.sound(SoundEvents.CHAIN_STEP, 1.0F, 1.9F);
            }
            if (this.age >= 22) {
               this.done(38);
            }
         }
         case HOLD -> this.hold();
         default -> this.done(10);
      }
   }

   private void hold() {
      ServerPlayer hunter = this.held;
      if (hunter == null || !hunter.isAlive() || hunter.isSpectator() || hunter.level() != this.level() || this.age >= 60 || this.healthThen - this.getHealth() >= this.getMaxHealth() * 0.08F) {
         this.release();
         this.done(120);
         return;
      }
      double dx = this.getX() - hunter.getX(), dz = this.getZ() - hunter.getZ(), d = Math.max(0.01, Math.hypot(dx, dz));
      this.face(hunter.getX(), hunter.getZ(), 20.0F);
      if (d > 7.5) {
         // a dash or a door got them away
         this.release();
         this.done(120);
         return;
      }
      if (d > 3.0 && this.age % 2 == 0) {
         double pull = Math.min(0.42, 0.1 + (d - 3.0) * 0.3);
         Vec3 now = hunter.getDeltaMovement();
         hunter.setDeltaMovement(dx / d * pull, now.y, dz / d * pull);
         hunter.hurtMarked = true;
      }
      // and it draws back into the water
      if (this.age % 3 == 0) {
         int[] water = Floor07Water.nearest((int)Math.round(this.fx(this.getX()) + dx / d * 3.0), (int)Math.round(this.fz(this.getZ()) + dz / d * 3.0), 4, true);
         if (water != null) {
            this.go(this.wx(water[0]), this.wz(water[1]), 0.05);
         }
      }
   }

   private void release() {
      if (this.held != null) {
         TIES.remove(this.held.getUUID(), this);
      }
      this.held = null;
      this.entityData.set(TIED, -1);
      this.sound(SoundEvents.LEASH_KNOT_BREAK, 1.4F, 0.8F);
   }

   @Override
   protected void act(int act) {
      if (this.held != null && act != HOLD) {
         this.release();
      }
      super.act(act);
   }

   @Override
   public void die(net.minecraft.world.damagesource.DamageSource source) {
      if (this.held != null) {
         this.release();
      }
      super.die(source);
   }
}
