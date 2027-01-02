package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * What a forge throws away or lays aside, still busy: the parent of the six creatures of the Giant's Anvil. It keeps the
 * gate's one rule: iron that glows is soft ({@link #HOT}: three tenths more from every blow), and what glows and touches
 * water is quenched. It also pays for a fall as hunters do, and holds back while enough others are awake.
 */
public abstract class GateS1Thing extends FloorMob {
   /** Flags: it glows; it glows because a Wheeze has blown on it. Creatures' own begin at 2. */
   public static final int HOT = 0, STOKED = 1;
   /** Acts all of them share: struck cold by water, and open after a mistake. */
   public static final int QUENCHED = 90, OPEN = 91;
   static final int PALE = 0xD8F0FF;
   static final float SOFT = 1.3F;
   private long softUntil, stokedUntil, quenchedAt = -1000;
   private int openFor;
   private Vec3 spot;
   private boolean called, struck;
   private int side = 1;

   protected GateS1Thing(EntityType<? extends GateS1Thing> type, Level level) {
      super(type, level);
   }

   protected GateS1Thing(EntityType<? extends GateS1Thing> type, Level level, BossEvent.BossBarColor bar) {
      super(type, level, bar);
   }

   /** One tick of an attack of its own. End it with {@link #done}. */
   protected abstract void strike(ServerLevel level, int act);

   protected boolean elite() {
      return false;
   }

   final GateStage gate() {
      return this.stage instanceof GateStage gate ? gate : null;
   }

   // ---------------------------------------------------------------- soft while it glows

   /** It glows for so long: its opening. */
   protected final void soft(int ticks) {
      this.softUntil = Math.max(this.softUntil, this.level().getGameTime() + ticks);
      this.flag(HOT, true);
   }

   /** Blown on: it glows, rests less, and burns whom it strikes. */
   final void stoke(int ticks) {
      if (this.isAlive()) {
         this.stokedUntil = this.level().getGameTime() + ticks;
         this.flag(STOKED, true);
         this.soft(ticks);
         this.sound(SoundEvents.FIRECHARGE_USE, 0.7F, 1.3F);
      }
   }

   public final boolean hot() {
      return this.flag(HOT);
   }

   public final boolean stoked() {
      return this.flag(STOKED);
   }

   /** Stands open, for so long, glowing or not. */
   protected final void open(int ticks, boolean soft) {
      this.openFor = ticks;
      this.act(OPEN);
      this.setNoGravity(false);
      if (soft) {
         this.soft(ticks);
      }
   }

   @Override
   protected void done(int gap) {
      super.done(this.stoked() ? gap * 2 / 3 : gap);
   }

   @Override
   protected final void attack(ServerLevel level, int act) {
      if (act == QUENCHED) {
         if (this.age >= 40) {
            this.done(10);
         }
      } else if (act == OPEN) {
         if (this.age >= this.openFor) {
            this.done(8);
         }
      } else {
         this.strike(level, act);
      }
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (!this.isAlive()) {
         return;
      }
      if (this.spot == null) {
         this.spot = this.position();
      }
      long now = level.getGameTime();
      if (this.flag(HOT) && now >= this.softUntil) {
         this.flag(HOT, false);
      }
      if (this.flag(STOKED) && now >= this.stokedUntil) {
         this.flag(STOKED, false);
      }
      if (this.flag(HOT)) {
         if (this.tickCount % 6 == 0) {
            level.sendParticles(ParticleTypes.SMALL_FLAME, this.getX(), this.getY() + this.getBbHeight() * 0.6, this.getZ(), 1, this.getBbWidth() * 0.3, this.getBbHeight() * 0.2, this.getBbWidth() * 0.3, 0.01);
         }
         if (this.isInWater() && now - this.quenchedAt > 200) {
            this.quench(level, now);
         }
      }
      if (this.called && this.asleep() && this.tickCount % 10 == 0 && this.room()) {
         super.rouse();
      }
      if (this.stage != null && this.stage.y(this.getY()) < -12.0) {
         this.fallen();
      }
   }

   private void quench(ServerLevel level, long now) {
      this.quenchedAt = now;
      this.softUntil = this.stokedUntil = 0;
      this.flag(HOT, false);
      this.flag(STOKED, false);
      this.setNoGravity(false);
      this.act(QUENCHED);
      this.sound(SoundEvents.LAVA_EXTINGUISH, 1.6F, 0.6F);
      level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 1, this.getZ(), 26, 0.6, 0.7, 0.6, 0.05);
      this.pay(this.elite() ? 0.05F : 0.10F);
   }

   /** Over the edge: it costs them too, and never kills. */
   private void fallen() {
      this.setDeltaMovement(Vec3.ZERO);
      this.fallDistance = 0.0F;
      this.setNoGravity(false);
      this.teleportTo(this.spot.x, this.spot.y, this.spot.z);
      this.pay(this.elite() ? 0.10F : 0.40F);
      this.sound(SoundEvents.CHAIN_FALL, 1.0F, 0.6F);
      if (this.isAlive() && !this.asleep()) {
         this.done(30);
      }
   }

   /** Loses this share of its full health to the place itself, down to one point at the least. */
   protected final void pay(float share) {
      float least = Math.max(1.0F, this.getHealth() - this.getMaxHealth() * share);
      if (this.getHealth() > this.getMaxHealth() * share + 1.0F) {
         this.stage.hurt(this, share);
      }
      if (this.isAlive() && this.getHealth() > least) {
         this.setHealth(least);
      }
   }

   /** It is over with it, whatever lands. */
   protected final void perish() {
      if (this.isAlive()) {
         this.stage.hurt(this, 2.0F);
      }
      if (this.isAlive()) {
         this.setHealth(0.0F);
         this.die(this.damageSources().generic());
      }
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && source.getEntity() != null) {
         this.struck = true;
      }
      return super.hurt(source, this.flag(HOT) && source.getEntity() != null ? amount * SOFT : amount);
   }

   // ---------------------------------------------------------------- awake, but not all at once

   private boolean room() {
      return this.gate() == null || this.gate().awake() < this.gate().most();
   }

   /** Whether it may get up now, were there room. */
   protected boolean ready() {
      return true;
   }

   @Override
   public void rouse() {
      if (this.asleep() && !this.level().isClientSide && !this.struck && (!this.room() || !this.ready())) {
         this.called = true;
         return;
      }
      super.rouse();
   }

   @Override
   protected void woken(ServerLevel level) {
      if (this.stage != null && this.group() > 0) {
         this.stage.wake(this.group());
      }
   }

   @Override
   protected double senses() {
      return this.called && !this.ready() ? 0.0 : 14.0;
   }

   /** At most two of a kind strike at once, so that each can be seen. */
   protected final boolean turnFree() {
      if (this.stage == null) {
         return true;
      }
      int busy = 0;
      for (FloorMob other : this.stage.group(this.group())) {
         if (other != this && other.getClass() == this.getClass() && other.act() >= FIRST && other.act() < QUENCHED) {
            busy++;
         }
      }
      return busy < 2;
   }

   // ---------------------------------------------------------------- ground

   /** Something to stand on within two blocks of this height. */
   static boolean ground(Level level, double x, double y, double z) {
      BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
      for (int d = 1; d >= -2; d--) {
         at.set(x, y + d - 0.01, z);
         if (!level.getBlockState(at).getCollisionShape(level, at).isEmpty()) {
            return true;
         }
      }
      return false;
   }

   protected final boolean ground(double x, double z) {
      return ground(this.level(), x, this.getY(), z);
   }

   /** Rushes on along where it looks; false, and it stands, if there is no floor two blocks on or something is in the way. */
   protected final boolean dash(double speed) {
      Vec3 on = this.ahead(this.getBbWidth() * 0.5 + 1.6);
      if (this.onGround() && !this.ground(on.x, on.z)) {
         this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
         return false;
      }
      this.lunge(speed, this.getDeltaMovement().y);
      return !this.horizontalCollision;
   }

   /** Walks round a hunter at this distance, never over an edge. */
   protected final void round(ServerPlayer hunter, double distance, double speed) {
      if (this.random.nextInt(90) == 0) {
         this.side = -this.side;
      }
      if (this.tickCount % 7 != 0) {
         this.getLookControl().setLookAt(hunter);
         return;
      }
      double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX());
      for (int k = 0; k < 4; k++) {
         double b = a + this.side * 0.55, x = hunter.getX() + Math.cos(b) * distance, z = hunter.getZ() + Math.sin(b) * distance;
         if (k < 2 && this.ground(x, z)) {
            this.getNavigation().moveTo(x, this.getY(), z, speed);
            return;
         }
         if (k == 1) {
            distance *= 0.6;
         }
         this.side = -this.side;
      }
      this.stalk(hunter, distance, speed);
   }

   // ---------------------------------------------------------------- blows

   /** A blow of its body before it: it can be parried. Returns how many it struck. */
   protected final int cut(double reach, float arc, float power, double blocks, Wounds.Kind wound) {
      int hit = 0;
      for (ServerPlayer player : this.hunters(reach + 4.0)) {
         if (flat(this.getX(), this.getZ(), player) <= reach + 0.4 && this.off(player) <= arc / 2.0F && Math.abs(player.getY() - this.getY()) < 3.5 && this.blow(player, power, blocks, wound)) {
            hit++;
         }
      }
      return hit;
   }

   protected final boolean blow(ServerPlayer player, float power, double blocks, Wounds.Kind wound) {
      if (!Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
         return false;
      }
      Fight.throwBack(player, this.getX(), this.getZ(), blocks, 0.36);
      this.wound(player, wound);
      return true;
   }

   protected final void wound(ServerPlayer player, Wounds.Kind wound) {
      if (wound != null) {
         Wounds.add(player, wound, this, 1);
      }
      if (this.stoked() && wound != Wounds.Kind.BURN) {
         Wounds.add(player, Wounds.Kind.BURN, this, 1);
      }
   }

   /** Something heavy comes down after a ring of warning: it cannot be parried. */
   protected final void smash(double x, double y, double z, double radius, int ticks, float power, double blocks, Wounds.Kind wound, Runnable then) {
      this.mark(x, y, z, radius, ticks, 0.0F, PALE, () -> {
         if (this.isAlive()) {
            slam(this, x, y, z, radius * WIDER, this.power(power), blocks, wound);
            if (then != null) {
               then.run();
            }
         }
      });
   }

   /** Everyone within reach of a place is struck and thrown from it: whole in the inner half, three fifths beyond. */
   static int slam(DeepBoss by, double x, double y, double z, double radius, float amount, double blocks, Wounds.Kind wound) {
      int hit = 0;
      for (ServerPlayer player : java.util.List.copyOf(((ServerLevel)by.level()).players())) {
         double d = Math.hypot(player.getX() - x, player.getZ() - z);
         if (Fight.fair(player) && d <= radius + 0.3 && player.getY() > y - 1.5 && player.getY() < y + 3.0 && Fight.hurt(player, Fight.area(by), amount * (d <= radius * 0.5 ? 1.0F : Fight.EDGE_SHARE))) {
            Fight.throwBack(player, x, z, blocks, 0.42);
            if (wound != null) {
               Wounds.add(player, wound, by, 1);
            }
            hit++;
         }
      }
      return hit;
   }

   // ---------------------------------------------------------------- warnings on the floor

   /** Two pale lines on the floor, from a place along a yaw. */
   static void lane(ServerLevel level, Vec3 from, double yaw, double length, double half, int colour) {
      double a = Math.toRadians(yaw), dx = -Math.sin(a), dz = Math.cos(a);
      for (double t = 0.6; t <= length; t += 0.7) {
         for (int side = -1; side <= 1; side += 2) {
            dot(level, from.x + dx * t - dz * half * side, from.y + 0.15, from.z + dz * t + dx * half * side, colour);
         }
      }
   }

   static void dot(ServerLevel level, double x, double y, double z, int colour) {
      DustParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), 1.5F);
      for (ServerPlayer player : java.util.List.copyOf(level.players())) {
         if (player.distanceToSqr(x, y, z) < 80.0 * 80.0) {
            level.sendParticles(player, dust, true, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
         }
      }
   }

   static boolean inLane(ServerPlayer player, Vec3 from, double yaw, double length, double half) {
      double a = Math.toRadians(yaw), dx = -Math.sin(a), dz = Math.cos(a), x = player.getX() - from.x, z = player.getZ() - from.z;
      double along = x * dx + z * dz;
      return along > 0 && along <= length && Math.abs(z * dx - x * dz) <= half + 0.3 && Math.abs(player.getY() - from.y) < 3.0;
   }

   /** The nearest of the gate's other creatures that fits, awake and no farther than this. */
   protected final GateS1Thing friend(double reach, java.util.function.Predicate<GateS1Thing> fits) {
      GateS1Thing best = null;
      List<GateS1Thing> all = this.level().getEntitiesOfClass(GateS1Thing.class, this.getBoundingBox().inflate(reach, 4, reach), m -> m != this && m.isAlive() && !m.asleep() && fits.test(m));
      for (GateS1Thing one : all) {
         if (best == null || one.distanceToSqr(this) < best.distanceToSqr(this)) {
            best = one;
         }
      }
      return best != null && best.distanceTo(this) <= reach ? best : null;
   }
}
