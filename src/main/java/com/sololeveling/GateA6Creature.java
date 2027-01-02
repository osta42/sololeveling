package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * What the lost things of gate a6 have in common: they go from cell to cell as the maze stands now, only two come at a
 * hunter at once, and each of them, struck at the right moment, stands open. Red is the thread alone: every mark is yellow.
 */
public abstract class GateA6Creature extends FloorMob {
   /** Standing open: after a parry, or when its own weight has carried it too far. */
   public static final int OPEN = 40;
   static final int YELLOW = 0xFFD040, WHITE = 0xF4F0E0;
   private final int[] ready = new int[32];
   private double sense = 12;
   /** How long it stands open now. */
   protected int openFor;
   /** The blow going on has been turned aside. */
   protected boolean turned;
   /** How much of a blow gets through while it stands open. */
   private float soft = 1;

   protected GateA6Creature(EntityType<? extends GateA6Creature> type, Level level) {
      super(type, level);
   }

   protected GateA6Creature(EntityType<? extends GateA6Creature> type, Level level, BossEvent.BossBarColor bar) {
      super(type, level, bar);
   }

   // ---------------------------------------------------------------- warnings, the Bull's too

   /** The edges of a lane from {@code at} the way a yaw looks, and its end. */
   static void lane(ServerLevel level, Vec3 at, double yaw, double length, double wide, int colour) {
      Vec3 d = way(yaw);
      DustParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), 1.5F);
      for (ServerPlayer player : java.util.List.copyOf(level.players())) {
         if (player.distanceToSqr(at) > 90.0 * 90.0) {
            continue;
         }
         for (double t = level.random.nextDouble() * .7; t <= length; t += .7) {
            for (int side = -1; side <= 1; side += 2) {
               level.sendParticles(player, dust, true, at.x + d.x * t - d.z * side * wide / 2, at.y + .15, at.z + d.z * t + d.x * side * wide / 2, 1, 0, 0, 0, 0);
            }
         }
         for (double t = -wide / 2; t <= wide / 2; t += .5) {
            level.sendParticles(player, dust, true, at.x + d.x * length - d.z * t, at.y + .15, at.z + d.z * length + d.x * t, 1, 0, 0, 0, 0);
         }
      }
   }

   /** One line of light through the air. */
   static void line(ServerLevel level, Vec3 from, Vec3 to, int colour, float size, double step) {
      DustParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), size);
      double l = to.distanceTo(from);
      for (ServerPlayer player : java.util.List.copyOf(level.players())) {
         if (player.distanceToSqr(from) < 90.0 * 90.0) {
            for (double t = level.random.nextDouble() * step; t <= l; t += step) {
               Vec3 p = from.lerp(to, t / l);
               level.sendParticles(player, dust, true, p.x, p.y, p.z, 1, 0, 0, 0, 0);
            }
         }
      }
   }

   static Vec3 way(double yaw) {
      double a = Math.toRadians(yaw);
      return new Vec3(-Math.sin(a), 0, Math.cos(a));
   }

   /** Fair hunters in a lane that begins at a creature. */
   static List<ServerPlayer> inLane(FloorMob mob, List<ServerPlayer> hunters, double yaw, double length, double wide) {
      Vec3 d = way(yaw);
      List<ServerPlayer> all = new ArrayList<>();
      for (ServerPlayer one : hunters) {
         double x = one.getX() - mob.getX(), z = one.getZ() - mob.getZ(), along = x * d.x + z * d.z, off = Math.abs(x * -d.z + z * d.x);
         if (along > -.4 && along < length + .4 && off < wide / 2 + .35 && Math.abs(one.getY() - mob.getY()) < 4.5) {
            all.add(one);
         }
      }
      return all;
   }

   /** Where feet can stand in this column, at most three up and {@code down} below a height; NaN if nowhere. */
   static double ground(Level level, double x, double y, double z, int down) {
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      for (int k = 3; k >= -down; k--) {
         pos.set(Math.floor(x), Math.floor(y) + k, Math.floor(z));
         BlockState state = level.getBlockState(pos);
         var shape = state.getCollisionShape(level, pos);
         if (!shape.isEmpty() && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty() && level.getBlockState(pos.above(2)).getCollisionShape(level, pos.above(2)).isEmpty()) {
            return pos.getY() + shape.max(net.minecraft.core.Direction.Axis.Y);
         }
      }
      return Double.NaN;
   }

   // ---------------------------------------------------------------- being one

   protected final GateStage gate() {
      return this.stage instanceof GateStage gate ? gate : null;
   }

   protected final GateA6Hedges hedges() {
      GateStage gate = this.gate();
      return gate == null ? null : GateA6Hedges.of(gate);
   }

   /** Comes on as the maze stands: straight if it can see the way, else to the next cell of it. */
   @Override
   protected void stalk(ServerPlayer hunter, double near, double speed) {
      GateA6Hedges hedges = this.hedges();
      if (hedges != null) {
         double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ()), hx = this.stage.x(hunter.getX()), hz = this.stage.z(hunter.getZ());
         if (hz < 56 && z < 56 && !hedges.clear(x, z, hx, hz, 0)) {
            if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
               double[] to = hedges.towards(x, z, hx, hz, Math.min(1, this.getBbWidth() * .5));
               Vec3 at = this.stage.world(to[0], 0, to[1]);
               this.getNavigation().moveTo(at.x, at.y, at.z, speed);
            }
            return;
         }
      }
      super.stalk(hunter, near, speed);
   }

   GateA6Creature sensing(double blocks) {
      this.sense = blocks;
      return this;
   }

   @Override
   protected double senses() {
      return this.sense;
   }

   protected final boolean ready(int act) {
      return this.tickCount >= this.ready[act - FIRST];
   }

   protected final void rest(int act, int ticks) {
      this.ready[act - FIRST] = this.tickCount + ticks;
   }

   /** Begins one of its attacks. */
   protected final void start(int act, int rest) {
      this.turned = false;
      this.rest(act, rest);
      this.act(act);
   }

   /** Whether it may come in: two at a time, one more for each hunter more. */
   protected boolean mayStrike() {
      GateStage gate = this.gate();
      int most = 1 + (gate == null ? 1 : gate.party), now = 0;
      for (GateA6Creature one : this.level().getEntitiesOfClass(GateA6Creature.class, this.getBoundingBox().inflate(26))) {
         if (one != this && one.isAlive() && one.act() >= FIRST && one.act() != OPEN) {
            now++;
         }
      }
      return now < most;
   }

   /** He has run over it: whatever it was doing, it lies flat. */
   void thrown(int ticks) {
      Holds.drop(this);
      this.flat();
      this.open(ticks);
      this.soft = 1.25F;
   }

   /** Leaves off what it was at, at once. */
   protected void flat() {
   }

   protected void open(int ticks, float soft) {
      this.open(ticks);
      this.soft = soft;
   }

   protected void open(int ticks) {
      this.soft = 1;
      this.openFor = ticks;
      this.clearFloor();
      this.act(OPEN);
   }

   /** How much of a blow gets through now. */
   protected float takes(DamageSource source) {
      return this.act() == OPEN ? this.soft : 1.0F;
   }

   /** One tick of an attack of its own. */
   protected abstract void strike(ServerLevel level, int act);

   @Override
   protected final void attack(ServerLevel level, int act) {
      if (act == OPEN) {
         this.getNavigation().stop();
         if (this.age >= this.openFor) {
            this.done(14);
            this.closed();
         }
         return;
      }
      this.strike(level, act);
   }

   /** It is no longer open. */
   protected void closed() {
   }

   @Override
   protected boolean canReel() {
      return super.canReel() && this.act() != OPEN;
   }

   @Override
   protected void parried(ServerPlayer player) {
      super.parried(player);
      this.turned = true;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return super.hurt(source, this.level().isClientSide ? amount : amount * this.takes(source));
   }

   /** Moves through the air, or in a leap of its own: edges mean nothing to it now. */
   protected boolean airborne() {
      return false;
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (!this.airborne() && this.onGround()) {
         Vec3 v = this.getDeltaMovement();
         double l = Math.hypot(v.x, v.z);
         if (l > .01) {
            double far = .5 + this.getBbWidth() * .4;
            if (Double.isNaN(ground(level, this.getX() + v.x / l * far, this.getY(), this.getZ() + v.z / l * far, 3))) {
               this.setDeltaMovement(-v.x * .2, v.y, -v.z * .2);
               this.getNavigation().stop();
            }
         }
      }
   }

   /** Goes back from a hunter, if there is floor there. */
   protected void withdraw(ServerPlayer hunter, double blocks, double speed) {
      if (this.tickCount % 8 != 0 && !this.getNavigation().isDone()) {
         return;
      }
      double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX());
      for (int k = 0; k < 7; k++) {
         double b = a + (k % 2 == 0 ? 1 : -1) * ((k + 1) / 2) * .5, x = this.getX() + Math.cos(b) * blocks, z = this.getZ() + Math.sin(b) * blocks, y = ground(this.level(), x, this.getY(), z, 3);
         if (!Double.isNaN(y)) {
            this.getNavigation().moveTo(x, y, z, speed);
            return;
         }
      }
      this.face(hunter.getX(), hunter.getZ(), 14);
   }

   /** Goes round a hunter at this distance while others are busy with them. */
   protected void circleRound(ServerPlayer hunter, double far, double speed) {
      if (this.tickCount % 10 != 0 && !this.getNavigation().isDone()) {
         return;
      }
      double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()) + (this.getId() % 2 == 0 ? .5 : -.5), x = hunter.getX() + Math.cos(a) * far, z = hunter.getZ() + Math.sin(a) * far;
      double y = ground(this.level(), x, hunter.getY(), z, 3);
      if (Double.isNaN(y)) {
         this.stalk(hunter, far, speed);
      } else {
         this.getNavigation().moveTo(x, y, z, speed);
      }
   }
}
