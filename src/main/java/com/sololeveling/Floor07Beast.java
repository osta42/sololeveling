package com.sololeveling;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A beast that goes under water no deeper than a knee, and the ripple that always gives it away: it comes, draws a ring
 * round its hunter in one lap, the ring closes, falls in on where they stood, and only then does it come up. The time is
 * kept here; the client draws the very same ring from the numbers sent (client.Floor07Art).
 */
public abstract class Floor07Beast extends Floor07Mob {
   /** What it does under water: coming, ringing, closed, falling in; then up, thrown up by a blow, going under, coming ashore, going round behind. */
   public static final int UNDER = 30, RING = 31, CLOSED = 32, FALL = 33, UP = 34, FLUNG = 35, DIVE = 36, SHORE = 37, BEHIND = 38;
   /** How wide it breaks out at an edge, as drawn and as felt. */
   public static final double SHORE_WIDE = 1.6 * WIDER;
   public static final int PALE = 0xBFE6CF, ORANGE = 0xFF9A3C;
   private static final EntityDataAccessor<Float> AT_X = SynchedEntityData.defineId(Floor07Beast.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> AT_Z = SynchedEntityData.defineId(Floor07Beast.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> FROM = SynchedEntityData.defineId(Floor07Beast.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(Floor07Beast.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> LAP = SynchedEntityData.defineId(Floor07Beast.class, EntityDataSerializers.INT);
   /** When something last fell in on a hunter: never two at once. */
   static final Map<UUID, Long> FALLS = new HashMap<>();
   /** The first ring on the floor is slow, the last group's are quick. */
   protected int lap = 56;
   private ServerPlayer prey;
   private int dives, upFor, alone, broken, wait;
   /** Ticks it has been making for a hunter unseen. It never stays under longer than {@link #LONGEST}. */
   private int below;
   private static final int LONGEST = 160, MOST_DIVES = 1;
   private boolean halfDive, wasUnder;
   private double sx, sz;
   private boolean placed;
   /** Client: the ring's middle, smoothed. */
   private double seenX, seenZ, oldX, oldZ;
   private boolean seen;
   private int risenAt;
   static final int MOMENT = 90;

   protected Floor07Beast(EntityType<? extends Floor07Beast> type, Level level) {
      super(type, level);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(AT_X, 0.0F).define(AT_Z, 0.0F).define(FROM, 0.0F).define(RADIUS, 4.5F).define(LAP, 56);
   }

   // ---------------------------------------------------------------- what each is

   /** Whether it draws rings; a Halter only comes. */
   protected boolean rings() {
      return true;
   }

   /** How far out it draws its ring where the water is wide enough. */
   protected float ringWide() {
      return 4.5F;
   }

   /** Under water it is wide, but has nothing to kick with. */
   @Override
   protected boolean kicks() {
      return !this.under() && super.kicks();
   }

   @Override
   protected boolean sunk() {
      return this.under();
   }

   /** How wide the ring falls in before it is made {@link #WIDER}, how long that is warned, and what it does. */
   protected float fallRadius() {
      return 2.2F;
   }

   public int fallTicks() {
      return 20;
   }

   protected float fallPower() {
      return 1.3F;
   }

   /** Only where the water is wide. */
   protected boolean needsRoom() {
      return false;
   }

   /** Awake, on its feet. */
   protected abstract void stand(ServerLevel level, ServerPlayer hunter, double distance);

   /** One of its own attacks, tick by tick. */
   protected abstract void blow(ServerLevel level, int act);

   /** It has come up; {@code hit} is whether the ring caught anyone. */
   protected void risen(ServerLevel level, boolean hit) {
      this.done(12);
   }

   // ---------------------------------------------------------------- under and up

   /** Stands in harness before the last fight: asleep, but there to be seen. */
   public boolean harnessed() {
      return this.flag(5);
   }

   public void harness(boolean on) {
      this.flag(5, on);
      this.sync();
   }

   public static boolean hides(int act) {
      return act == SLEEP || act == WAKE || act == UNDER || act == RING || act == CLOSED || act == FALL || act == SHORE || act == BEHIND;
   }

   /** Nothing of it can be seen but its ripple. */
   public boolean under() {
      return hides(this.act()) && !this.harnessed();
   }

   private void sync() {
      boolean under = this.under();
      this.noPhysics = under;
      this.setNoGravity(under);
      this.setInvisible(under);
      this.wasUnder = under;
      this.refreshDimensions();
   }

   @Override
   protected void act(int act) {
      boolean before = this.under();
      super.act(act);
      if (this.level().isClientSide || this.home == null && act == SLEEP) {
         return;
      }
      if (this.home == null) {
         this.home = this.blockPosition();
      }
      if (before && !this.under()) {
         int[] cell = this.opening();
         if (cell != null) {
            this.set(cell);
         }
      }
      if (before != this.under()) {
         this.placed = false;
         this.sync();
      }
      if (act == RING || act == FALL || act == SHORE) {
         if (this.prey == null) {
            this.entityData.set(AT_X, (float)this.getX());
            this.entityData.set(AT_Z, (float)this.getZ());
            this.entityData.set(LAP, this.lap);
         }
      }
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
      super.onSyncedDataUpdated(key);
      if (this.level() != null && this.level().isClientSide && this.wasUnder != this.under()) {
         this.wasUnder = this.under();
         this.risenAt = this.tickCount;
         this.refreshDimensions();
      }
   }

   @Override
   void join(FloorStage stage, int group) {
      super.join(stage, group);
      this.sync();
   }

   /** The nearest place with room to come up in: from the middle of the pile it is seven blocks to one, so it looks far. */
   private int[] opening() {
      double x = this.fx(this.getX()), z = this.fz(this.getZ());
      int[] cell = this.landing(x, z, 6, true);
      if (cell == null) {
         cell = this.landing(x, z, 20, true);
      }
      return cell != null ? cell : Floor07Water.rising(x, z, 20);
   }

   /** Its ripple and ring reach far beyond its body, and are drawn with it: they must not vanish when the body is out of sight. */
   @Override
   public net.minecraft.world.phys.AABB getBoundingBoxForCulling() {
      return super.getBoundingBoxForCulling().inflate(this.under() ? 7.0 : 3.0, 2.0, this.under() ? 7.0 : 3.0);
   }

   /** Just woken it is still under, and comes from there. */
   @Override
   protected void done(int gap) {
      if (this.act() == WAKE && !this.harnessed()) {
         this.act(UNDER);
      } else {
         super.done(gap);
      }
   }

   /** Client: ticks since it came out of the water. */
   public float emerged(float partial) {
      return this.tickCount - this.risenAt + partial;
   }

   /** For the pictures: numbers from {@link #MOMENT} set the floor's own moment going instead. */
   @Override
   public void show(int act) {
      if (act >= MOMENT) {
         if (this.stage != null) {
            this.stage.memory.put("show", 1);
         }
      } else {
         super.show(act);
      }
   }

   @Override
   protected EntityDimensions getDefaultDimensions(Pose pose) {
      return this.under() ? EntityDimensions.scalable(1.6F, 0.8F).withEyeHeight(0.4F) : super.getDefaultDimensions(pose);
   }

   @Override
   public boolean isPushable() {
      return !this.under() && !this.harnessed() && super.isPushable();
   }

   @Override
   protected int waking() {
      return this.harnessed() ? 24 : 4;
   }

   @Override
   protected final void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.harnessed()) {
         this.harness(false);
         this.upFor = 0;
      } else if (this.prey == null) {
         // just woken: it is still under
         this.prey = hunter;
         this.act(UNDER);
         return;
      }
      this.prey = hunter;
      this.upFor++;
      this.alone = distance > 16.0 ? this.alone + 1 : 0;
      boolean half = !this.halfDive && this.getHealth() < this.getMaxHealth() * 0.5F && this.upFor > 180;
      if (this.dives < MOST_DIVES && !this.ashore() && (half || distance > 12.0 && this.upFor > 60) || this.alone > 800 && !this.ashore()) {
         this.halfDive |= half;
         this.dives++;
         this.alone = 0;
         this.act(DIVE);
         return;
      }
      this.stand(level, hunter, distance);
   }

   @Override
   protected final void attack(ServerLevel level, int act) {
      if (act < UNDER || act > BEHIND) {
         this.blow(level, act);
         return;
      }
      ServerPlayer hunter = this.prey;
      if (hunter == null || !hunter.isAlive() || hunter.isSpectator() || hunter.level() != level || this.age % 40 == 0) {
         ServerPlayer near = this.nearest();
         if (near != null) {
            hunter = near;
         } else if (hunter != null && (hunter.isSpectator() || !hunter.isAlive() || hunter.level() != level)) {
            hunter = null;
         }
      }
      if (act == UNDER || act == RING || act == BEHIND) {
         if (Floor07Water.burning(this.getX(), this.getZ(), level.getGameTime())) {
            this.fling(level);
            return;
         }
      }
      this.prey = hunter;
      if (act == UNDER) {
         // nobody to come for, or too long on the way: it shows itself where it is
         if (++this.below > LONGEST || hunter == null && this.age > 40) {
            this.below = 0;
            this.act(SHORE);
            return;
         }
      } else if (act == UP || act == FLUNG) {
         this.below = 0;
      }
      switch (act) {
         case UNDER -> this.come(level, hunter);
         case RING -> this.ring(level, hunter);
         case CLOSED -> this.closed(level, hunter);
         case FALL -> this.fall(level);
         case SHORE -> this.shore(level);
         case BEHIND -> this.round(level, hunter);
         case UP -> {
            if (this.age == 1) {
               this.burst(level, this.fallsTo());
            }
            if (this.age >= 16) {
               this.upFor = 0;
               this.risen(level, this.flag(4));
            }
         }
         case FLUNG -> {
            if (this.age >= 38) {
               this.upFor = 0;
               this.done(10);
            }
         }
         case DIVE -> {
            if (this.age == 1) {
               this.sound(SoundEvents.GENERIC_SPLASH, 0.9F, 0.6F);
            }
            if (this.age >= 14) {
               this.act(UNDER);
            }
         }
         default -> this.done(10);
      }
   }

   /** Set down by hand, tick by tick: under water it has no body to run into things with. */
   private void place(double x, double z) {
      if (!this.placed) {
         this.placed = true;
         this.sx = this.getX();
         this.sz = this.getZ();
      }
      double dx = x - this.sx, dz = z - this.sz;
      if (dx * dx + dz * dz > 1.0E-4) {
         float want = (float)Math.toDegrees(Mth.atan2(dz, dx)) - 90.0F;
         float yaw = Mth.approachDegrees(this.getYRot(), want, 24.0F);
         this.setYRot(yaw);
         this.yBodyRot = yaw;
         this.setYHeadRot(yaw);
      }
      this.sx = x;
      this.sz = z;
      this.setDeltaMovement(Vec3.ZERO);
      this.setPos(x, this.waterY(), z);
   }

   protected double pace() {
      return 0.36;
   }

   private void come(ServerLevel level, ServerPlayer hunter) {
      if (hunter == null) {
         return;
      }
      this.wait = Math.max(0, this.wait - 1);
      if (this.age % 9 == 1) {
         this.note(this.getX(), this.getZ(), 0.55F, 1.1F);
      }
      double distance = flat(this.getX(), this.getZ(), hunter), hx = this.fx(hunter.getX()), hz = this.fz(hunter.getZ());
      double x = this.fx(this.getX()), z = this.fz(this.getZ());
      boolean wide = Floor07Water.ringed(hx, hz, this.ringWide()) > 0.8;
      float radius = wide ? this.ringWide() : 3.3F;
      boolean water = Floor07Water.ringed(hx, hz, radius) >= 0.5 && Floor07Water.wet((int)Math.round(hx), (int)Math.round(hz));
      int others = this.ringing(hunter);
      double hold = 0.0;
      if (!this.rings()) {
         if (distance < 5.0 || this.age > 400 && Floor07Water.rising(x, z, 3) != null) {
            this.entityData.set(RADIUS, 1.4F);
            this.flag(4, false);
            this.act(UP);
            return;
         }
      } else if (water && (wide || !this.needsRoom())) {
         if (distance <= radius + 1.6 && this.wait == 0) {
            if (others < 2 && (this.stage == null || !Floor07Halter.tied(hunter))) {
               this.entityData.set(RADIUS, others == 0 ? radius : radius + 1.5F);
               this.entityData.set(FROM, (float)Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()));
               this.entityData.set(LAP, this.lap);
               this.entityData.set(AT_X, (float)hunter.getX());
               this.entityData.set(AT_Z, (float)hunter.getZ());
               this.broken = 0;
               this.act(RING);
               return;
            }
            hold = 7.5;
         }
      } else if (this.needsRoom() && distance < 11.0 && distance > 6.5 && Floor07Water.rising(x, z, 1) != null) {
         // no room for its ring: it comes up a little way off, just as clearly warned
         this.entityData.set(AT_X, (float)this.getX());
         this.entityData.set(AT_Z, (float)this.getZ());
         this.entityData.set(RADIUS, this.ringWide());
         this.act(FALL);
         return;
      } else {
         double[] to = Floor07Water.next(this.field(hunter).swim, x, z, true);
         if (to == null || Math.hypot(to[0] - x, to[1] - z) < 0.6 || distance < 3.0) {
            this.act(SHORE);
            return;
         }
      }
      if (hold > 0.0) {
         // two are at it already: it waits, going slowly round
         double a = Math.atan2(z - hz, x - hx) + 0.03;
         double tx = hx + Math.cos(a) * hold, tz = hz + Math.sin(a) * hold;
         if (Floor07Water.wet((int)Math.round(tx), (int)Math.round(tz))) {
            this.swim(tx, tz, 0.24);
         }
         return;
      }
      double[] to = Floor07Water.next(this.field(hunter).swim, x, z, true);
      if (to != null) {
         this.swim(to[0], to[1], this.pace());
      }
   }

   private void swim(double tx, double tz, double speed) {
      double x = this.fx(this.getX()), z = this.fz(this.getZ()), d = Math.hypot(tx - x, tz - z);
      if (d > 0.01) {
         double s = Math.min(speed, d);
         this.place(this.wx(x + (tx - x) / d * s), this.wz(z + (tz - z) / d * s));
      }
   }

   private int ringing(ServerPlayer hunter) {
      int n = 0;
      for (Floor07Beast other : this.level().getEntitiesOfClass(Floor07Beast.class, hunter.getBoundingBox().inflate(14.0))) {
         if (other != this && other.prey == hunter && (other.act() == RING || other.act() == CLOSED || other.act() == FALL || other.act() == BEHIND)) {
            n++;
         }
      }
      return n;
   }

   private void ring(ServerLevel level, ServerPlayer hunter) {
      int lap = this.entityData.get(LAP);
      double r = this.entityData.get(RADIUS);
      if (hunter != null) {
         this.entityData.set(AT_X, (float)hunter.getX());
         this.entityData.set(AT_Z, (float)hunter.getZ());
      }
      double cx = this.entityData.get(AT_X), cz = this.entityData.get(AT_Z);
      double a = this.entityData.get(FROM) + Math.PI * 2 * this.age / lap;
      // it slides onto the ring in the first few ticks
      double x = cx + Math.cos(a) * r, z = cz + Math.sin(a) * r, in = Math.min(1.0, this.age / 6.0);
      this.place(this.getX() + (x - this.getX()) * in, this.getZ() + (z - this.getZ()) * in);
      if (this.age % 5 == 0) {
         this.note(x, z, 0.5F + 0.42F * this.age / lap, 1.5F);
      }
      double hx = this.fx(cx), hz = this.fz(cz);
      boolean good = Floor07Water.ringed(hx, hz, r) >= 0.4 && (hunter == null || Floor07Water.wet((int)Math.round(hx), (int)Math.round(hz)));
      this.broken = good ? 0 : this.broken + 1;
      if (this.broken > 10 && hunter != null) {
         this.act(SHORE);
      } else if (this.age >= lap) {
         this.act(CLOSED);
      }
   }

   private void closed(ServerLevel level, ServerPlayer hunter) {
      if (hunter != null && this.age <= 6) {
         this.entityData.set(AT_X, (float)hunter.getX());
         this.entityData.set(AT_Z, (float)hunter.getZ());
      }
      if (this.age < 6) {
         return;
      }
      long now = level.getGameTime();
      if (hunter != null) {
         if (this.age < 60 && (now - FALLS.getOrDefault(hunter.getUUID(), 0L) < 30L || Floor07Halter.tied(hunter))) {
            this.entityData.set(AT_X, (float)hunter.getX());
            this.entityData.set(AT_Z, (float)hunter.getZ());
            return;
         }
         FALLS.put(hunter.getUUID(), now);
      }
      this.act(FALL);
   }

   private void fall(ServerLevel level) {
      double x = this.entityData.get(AT_X), z = this.entityData.get(AT_Z);
      if (this.age == 1) {
         this.flag(4, false);
         level.playSound(null, x, this.waterY(), z, SoundEvents.CONDUIT_DEACTIVATE, SoundSource.HOSTILE, 1.6F, 0.5F);
         // the blow is counted when the ring has fallen in, never sooner
         this.mark(x, this.waterY() + 0.4, z, this.fallRadius(), this.fallTicks() - 1, 0.0F, ORANGE, () -> {
         });
      }
      double in = Math.min(1.0, this.age / (this.fallTicks() * 0.7));
      this.place(this.getX() + (x - this.getX()) * in, this.getZ() + (z - this.getZ()) * in);
      if (this.age >= this.fallTicks()) {
         boolean within = this.hunters(14.0).stream().anyMatch(p -> flat(x, z, p) <= this.fallsTo() + 0.3);
         int hit = Fight.burst(this, x, this.waterY() + 0.4, z, this.fallsTo(), this.power(this.fallPower()), Fight.blocks(this));
         // the splash beyond the ring is no hit: who got out has won
         this.flag(4, within && hit > 0);
         this.act(UP);
      }
   }

   // ---------------------------------------------------------------- round behind

   /** A place in the water at a hunter's back with room to come up in, in the floor's places, or null. */
   private double[] back(ServerPlayer hunter) {
      double hx = this.fx(hunter.getX()), hz = this.fz(hunter.getZ()), yaw = Math.toRadians(hunter.getYRot()), away = Math.atan2(-Math.cos(yaw), Math.sin(yaw));
      for (double turn : new double[] {0.0, 0.6, -0.6, 1.2, -1.2}) {
         int x = (int)Math.round(hx + Math.cos(away + turn) * 2.5), z = (int)Math.round(hz + Math.sin(away + turn) * 2.5);
         if (Floor07Water.wet(x, z) && this.fits(x, z)) {
            return new double[] {x, z};
         }
      }
      return null;
   }

   /** Whether it can go under here and come up behind this hunter. */
   protected final boolean mayRound(ServerPlayer hunter) {
      return !this.ashore() && this.inWater(hunter.getX(), hunter.getZ()) && this.ringing(hunter) < 2 && !Floor07Halter.tied(hunter) && this.back(hunter) != null;
   }

   /** Its wake runs round the hunter, seen all the way, and the ring falls in at their back. It ends by itself after three seconds and a half. */
   private void round(ServerLevel level, ServerPlayer hunter) {
      double[] to = hunter == null || this.age > 70 ? null : this.back(hunter);
      if (to == null) {
         this.act(SHORE);
         return;
      }
      if (this.age % 5 == 1) {
         this.note(this.getX(), this.getZ(), 0.6F + 0.006F * this.age, 1.4F);
      }
      double x = this.fx(this.getX()), z = this.fz(this.getZ()), hx = this.fx(hunter.getX()), hz = this.fz(hunter.getZ()), r = Math.hypot(x - hx, z - hz);
      double a = Math.atan2(z - hz, x - hx), left = Mth.wrapDegrees(Math.toDegrees(Math.atan2(to[1] - hz, to[0] - hx) - a));
      if (this.age >= 14 && Math.abs(left) < 24.0 && r < 4.5) {
         long now = level.getGameTime();
         if (now - FALLS.getOrDefault(hunter.getUUID(), 0L) < 30L || Floor07Halter.tied(hunter)) {
            return;
         }
         FALLS.put(hunter.getUUID(), now);
         this.entityData.set(AT_X, (float)this.wx(to[0]));
         this.entityData.set(AT_Z, (float)this.wz(to[1]));
         this.entityData.set(RADIUS, this.fallsTo() + 1.2F);
         this.act(FALL);
         return;
      }
      double wide = r + Mth.clamp(3.3 - r, -0.3, 0.3), step = Math.min(Math.toRadians(Math.abs(left)), 0.38 / Math.max(1.5, wide));
      for (int way = 1; way >= -1; way -= 2) {
         double b = a + Math.signum(left) * way * step, tx = hx + Math.cos(b) * wide, tz = hz + Math.sin(b) * wide;
         if (Floor07Water.wet((int)Math.round(tx), (int)Math.round(tz))) {
            this.place(this.wx(tx), this.wz(tz));
            return;
         }
      }
      // stone all about: it comes up where it is
      this.act(SHORE);
   }

   /** The hunter is on stone: it comes out at the nearest edge, which glows first. */
   private void shore(ServerLevel level) {
      if (this.age == 1) {
         int[] cell = this.opening();
         double x = cell == null ? this.getX() : this.wx(cell[0]), z = cell == null ? this.getZ() : this.wz(cell[1]);
         this.entityData.set(AT_X, (float)x);
         this.entityData.set(AT_Z, (float)z);
         this.flag(4, false);
         this.mark(x, this.waterY() + 0.4, z, 1.6, 20, 0.0F, ORANGE, () -> {
         });
         level.playSound(null, x, this.waterY(), z, SoundEvents.CONDUIT_DEACTIVATE, SoundSource.HOSTILE, 1.0F, 0.7F);
      }
      double x = this.entityData.get(AT_X), z = this.entityData.get(AT_Z);
      this.place(this.getX() + (x - this.getX()) * 0.2, this.getZ() + (z - this.getZ()) * 0.2);
      if (this.age >= 21) {
         Fight.burst(this, x, this.waterY() + 0.4, z, SHORE_WIDE, this.power(0.6F), Fight.blocks(this) * 0.8);
         this.act(UP);
      }
   }

   /** A crown of water. */
   protected void burst(ServerLevel level, double wide) {
      this.sound(SoundEvents.GENERIC_SPLASH, 1.6F, 0.5F);
      this.sound(SoundEvents.DOLPHIN_SPLASH, 1.8F, 0.5F);
      double y = this.waterY() + 0.5;
      level.sendParticles(ParticleTypes.SPLASH, this.getX(), y, this.getZ(), 90, wide * 0.5, 0.3, wide * 0.5, 0.3);
      level.sendParticles(ParticleTypes.CLOUD, this.getX(), y, this.getZ(), 10, wide * 0.4, 0.1, wide * 0.4, 0.04);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12;
         level.sendParticles(ParticleTypes.FALLING_WATER, this.getX() + Math.cos(a) * wide, y + 1.4, this.getZ() + Math.sin(a) * wide, 4, 0.2, 0.6, 0.2, 0.0);
      }
   }

   /** Struck under water: up it comes on its side, and lies open. */
   private void fling(ServerLevel level) {
      this.act(FLUNG);
      this.clearFloor();
      this.burst(level, 1.6);
      this.sound(SoundEvents.PLAYER_ATTACK_CRIT, 1.4F, 0.7F);
   }

   private void note(double x, double z, float pitch, float volume) {
      this.level().playSound(null, x, this.waterY() + 0.5, z, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, volume, pitch);
      this.level().playSound(null, x, this.waterY() + 0.5, z, SoundEvents.BOAT_PADDLE_WATER, SoundSource.HOSTILE, volume * 0.5F, 0.6F);
   }

   protected static void at(Level level, double x, double y, double z, SoundEvent sound, float volume, float pitch) {
      level.playSound(null, x, y, z, sound, SoundSource.HOSTILE, volume, pitch);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (this.level() instanceof ServerLevel level) {
         if (this.asleep() && this.stage != null && Floor07.waits(this.stage, this)) {
            return false;
         }
         boolean under = this.under() && !this.asleep() && this.act() != WAKE && this.act() != SHORE;
         float before = this.getHealth();
         boolean hurt = super.hurt(source, this.ashore() && !under ? amount * 1.1F : amount);
         if (hurt && under && this.isAlive() && before - this.getHealth() >= this.getMaxHealth() * 0.02F) {
            this.fling(level);
         }
         return hurt;
      }
      return super.hurt(source, amount);
   }

   // ---------------------------------------------------------------- what its art reads

   @Override
   public void tick() {
      super.tick();
      if (this.level().isClientSide) {
         double x = this.entityData.get(AT_X), z = this.entityData.get(AT_Z);
         if (!this.seen || Math.hypot(x - this.seenX, z - this.seenZ) > 6.0) {
            this.seenX = this.oldX = x;
            this.seenZ = this.oldZ = z;
            this.seen = true;
         } else {
            this.oldX = this.seenX;
            this.oldZ = this.seenZ;
            this.seenX += (x - this.seenX) * 0.5;
            this.seenZ += (z - this.seenZ) * 0.5;
         }
      }
   }

   public double ringX(float partial) {
      return Mth.lerp(partial, this.oldX, this.seenX);
   }

   public double ringZ(float partial) {
      return Mth.lerp(partial, this.oldZ, this.seenZ);
   }

   public float ringFrom() {
      return this.entityData.get(FROM);
   }

   public float ringRadius() {
      return this.entityData.get(RADIUS);
   }

   public int ringLap() {
      return Math.max(1, this.entityData.get(LAP));
   }

   /** The ring as it lands, drawn and felt alike. */
   public float fallsTo() {
      return (float)(this.fallRadius() * WIDER);
   }
}
