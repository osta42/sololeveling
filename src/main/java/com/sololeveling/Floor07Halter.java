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
   public static final int LOOP = FIRST, NIP = FIRST + 1, HOLD = FIRST + 2, PAIR = FIRST + 3, LEASH = FIRST + 4;
   private static final EntityDataAccessor<Integer> TIED = SynchedEntityData.defineId(Floor07Halter.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> SECOND = SynchedEntityData.defineId(Floor07Halter.class, EntityDataSerializers.INT);
   /** Ticks two hunters stay tied to each other, and how far apart they may go. */
   private static final int LEASHED = 90;
   private static final double SHORT = 3.6;
   /** Until when nobody ties this hunter again. */
   static final Map<UUID, Long> FREED = new HashMap<>();
   /** Who is tied, and by which: one at a time. */
   static final Map<UUID, Floor07Halter> TIES = new HashMap<>();
   private ServerPlayer held, other;
   private float healthThen;
   /** Where the two stood when it let fly. */
   private double ax, az, bx, bz;
   private int nextPair;

   public Floor07Halter(EntityType<? extends Floor07Halter> type, Level level) {
      super(type, level);
   }

   static boolean tied(ServerPlayer hunter) {
      Floor07Halter by = TIES.get(hunter.getUUID());
      return by != null && by.isAlive() && !by.isRemoved() && (by.held == hunter && (by.act() == HOLD || by.act() == LEASH) || by.other == hunter && by.act() == LEASH);
   }

   /** Not tied, and not just let go. */
   private static boolean free(ServerPlayer hunter) {
      return Fight.fair(hunter) && !tied(hunter) && !Holds.held(hunter) && FREED.getOrDefault(hunter.getUUID(), 0L) <= hunter.level().getGameTime();
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(TIED, -1).define(SECOND, -1);
   }

   /** Client: whom its strap holds, or null. */
   public Entity holds() {
      int id = this.entityData.get(TIED);
      return id < 0 ? null : this.level().getEntity(id);
   }

   /** Client: the second of two it ties, or null. */
   public Entity second() {
      int id = this.entityData.get(SECOND);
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
      boolean free = free(hunter);
      if (this.gap > 10 && distance < 9.0 && !this.ashore() && this.orbit(hunter.getX(), hunter.getZ(), 4.4, 0.32, true)) {
         // it swims rings round them, nose along its way
         Vec3 way = this.getDeltaMovement();
         if (way.horizontalDistanceSqr() > 0.002) {
            this.face(this.getX() + way.x * 20.0, this.getZ() + way.z * 20.0, 14.0F);
         }
         if (this.tickCount % 12 == 0) {
            this.sound(SoundEvents.BOAT_PADDLE_WATER, 0.6F, 1.3F);
         }
         return;
      }
      this.face(hunter.getX(), hunter.getZ(), 12.0F);
      if (distance > (free ? 4.2 : 1.8)) {
         this.tread(hunter, free ? 4.0 : 1.7, this.ashore() ? 0.18 : 0.29, 14.0F);
      }
      if (this.gap > 0) {
         return;
      }
      if (free && this.tickCount >= this.nextPair && distance < 7.0 && this.friend(hunter) != null) {
         this.nextPair = this.tickCount + 260;
         this.act(PAIR);
      } else if (distance < 1.9) {
         this.act(NIP);
      } else if (free && distance < 4.8 && this.off(hunter) < 12.0F) {
         this.act(LOOP);
      }
   }

   /** Another hunter near enough to be tied to this one. */
   private ServerPlayer friend(ServerPlayer hunter) {
      ServerPlayer best = null;
      for (ServerPlayer player : this.hunters(7.0)) {
         if (player != hunter && free(player) && Math.abs(player.getY() - this.getY()) < 2.5 && player.distanceTo(hunter) < 8.0F && this.hasLineOfSight(player) && (best == null || player.distanceTo(hunter) < best.distanceTo(hunter))) {
            best = player;
         }
      }
      return best;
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
                  if (d <= 5.2 && ahead && free(player) && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.4F))) {
                     this.take(player, null);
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
         case PAIR -> this.pair(level);
         case LEASH -> this.leash();
         default -> this.done(10);
      }
   }

   private static boolean gone(ServerPlayer hunter, Level level) {
      return hunter == null || !hunter.isAlive() || hunter.isSpectator() || hunter.hasDisconnected() || hunter.level() != level;
   }

   private void take(ServerPlayer first, ServerPlayer second) {
      this.healthThen = this.getHealth();
      this.held = first;
      this.other = second;
      TIES.put(first.getUUID(), this);
      this.entityData.set(TIED, first.getId());
      if (second != null) {
         TIES.put(second.getUUID(), this);
      }
      this.entityData.set(SECOND, second == null ? -1 : second.getId());
   }

   /** Two loops at once, for two who stand together: where they stand lights up, and who steps out of it or parries is not caught. */
   private void pair(ServerLevel level) {
      if (this.age == 1) {
         ServerPlayer first = this.nearest(), second = first == null ? null : this.friend(first);
         if (second == null) {
            this.act(LOOP);
            return;
         }
         this.sound(SoundEvents.CHAIN_STEP, 1.7F, 1.2F);
         this.entityData.set(TIED, first.getId());
         this.entityData.set(SECOND, second.getId());
      }
      if (this.age > 1 && this.age <= 22) {
         ServerPlayer first = level.getEntity(this.entityData.get(TIED)) instanceof ServerPlayer p ? p : null, second = level.getEntity(this.entityData.get(SECOND)) instanceof ServerPlayer p ? p : null;
         if (gone(first, level) || gone(second, level)) {
            this.done(40);
            return;
         }
         if (this.age <= 12) {
            this.ax = first.getX();
            this.az = first.getZ();
            this.bx = second.getX();
            this.bz = second.getZ();
            this.face((this.ax + this.bx) / 2, (this.az + this.bz) / 2, 14.0F);
         }
         if (this.age % 3 == 0) {
            circle(level, this.ax, this.waterY() + 0.65, this.az, 1.3, ORANGE, 12);
            circle(level, this.bx, this.waterY() + 0.65, this.bz, 1.3, ORANGE, 12);
         }
         if (this.age == 12) {
            this.sound(SoundEvents.CHAIN_STEP, 1.7F, 1.7F);
         }
         if (this.age == 22) {
            this.sound(SoundEvents.LEASH_KNOT_PLACE, 1.8F, 0.6F);
            boolean one = this.caught(first, this.ax, this.az), two = this.caught(second, this.bx, this.bz);
            if (one && two) {
               this.take(first, second);
               this.act(LEASH);
            } else if (one || two) {
               this.take(one ? first : second, null);
               this.act(HOLD);
            }
            return;
         }
      }
      if (this.age >= 38) {
         this.done(90);
      }
   }

   private boolean caught(ServerPlayer player, double x, double z) {
      return flat(x, z, player) <= 1.4 && flat(this.getX(), this.getZ(), player) <= 9.0 && free(player) && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.4F));
   }

   /** The two are on one short strap, and it swims rings round both. A twelfth of its health sets them free. */
   private void leash() {
      ServerPlayer a = this.held, b = this.other;
      if (gone(a, this.level()) || gone(b, this.level()) || this.age >= LEASHED || this.healthThen - this.getHealth() >= this.getMaxHealth() * 0.08F) {
         this.done(120);
         return;
      }
      double dx = b.getX() - a.getX(), dz = b.getZ() - a.getZ(), d = Math.max(0.01, Math.hypot(dx, dz));
      if (d > 12.0) {
         this.done(120);
         return;
      }
      if (d > SHORT && this.age % 2 == 0) {
         double pull = Math.min(0.42, 0.1 + (d - SHORT) * 0.25);
         for (ServerPlayer player : new ServerPlayer[] {a, b}) {
            double way = player == a ? 1.0 : -1.0;
            player.setDeltaMovement(dx / d * pull * way, player.getDeltaMovement().y, dz / d * pull * way);
            player.hurtMarked = true;
         }
      }
      if (this.age % 14 == 0) {
         this.sound(SoundEvents.CHAIN_STEP, 1.0F, 1.5F);
      }
      double mx = (a.getX() + b.getX()) / 2, mz = (a.getZ() + b.getZ()) / 2;
      if (this.orbit(mx, mz, Math.min(6.5, d / 2 + 3.0), 0.3, false)) {
         Vec3 way = this.getDeltaMovement();
         if (way.horizontalDistanceSqr() > 0.002) {
            this.face(this.getX() + way.x * 20.0, this.getZ() + way.z * 20.0, 14.0F);
         }
      } else {
         this.face(mx, mz, 14.0F);
      }
   }

   private void hold() {
      ServerPlayer hunter = this.held;
      if (gone(hunter, this.level()) || this.age >= 60 || this.healthThen - this.getHealth() >= this.getMaxHealth() * 0.08F) {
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
      for (ServerPlayer player : new ServerPlayer[] {this.held, this.other}) {
         if (player != null) {
            TIES.remove(player.getUUID(), this);
            FREED.put(player.getUUID(), this.level().getGameTime() + 120L);
         }
      }
      this.held = this.other = null;
      this.entityData.set(TIED, -1);
      this.entityData.set(SECOND, -1);
      this.sound(SoundEvents.LEASH_KNOT_BREAK, 1.4F, 0.8F);
   }

   @Override
   protected void act(int act) {
      if (this.held != null && act != HOLD && act != LEASH) {
         this.release();
      } else if (this.held == null && this.entityData.get(TIED) >= 0) {
         // the two loops never closed
         this.entityData.set(TIED, -1);
         this.entityData.set(SECOND, -1);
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
