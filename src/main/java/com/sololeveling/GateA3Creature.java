package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/**
 * What the creatures of gate a3 have in common: the tick that all bronze keeps ({@link GateA3Sand}), strides instead of
 * walking, places where they lie open, and the sand that takes them back when the glass is turned over.
 */
public abstract class GateA3Creature extends FloorMob {
   /** A flag: it is under the sand and cannot be hurt. */
   public static final int UNDER = 7;
   private final int[] ready = new int[32];
   private double goX, goZ;
   private int going, sinking;
   private double sense = 12;
   private Vec3 spot;
   /** How long it lies open now. */
   protected int openFor;

   protected GateA3Creature(EntityType<? extends GateA3Creature> type, Level level) {
      super(type, level);
   }

   protected GateA3Creature(EntityType<? extends GateA3Creature> type, Level level, BossEvent.BossBarColor bar) {
      super(type, level, bar);
   }

   // ---------------------------------------------------------------- warnings, also Meridian's and the place's own

   static void ring(ServerLevel level, double x, double y, double z, double radius, int colour, int points) {
      circle(level, x, y, z, radius, colour, points);
   }

   /** The outline of a lane, from {@code at} along {@code (dx, dz)}. */
   static void lane(ServerLevel level, Vec3 at, double dx, double dz, double length, double wide, int colour) {
      DustParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), 1.6F);
      for (ServerPlayer player : java.util.List.copyOf(level.players())) {
         if (player.distanceToSqr(at) > 90.0 * 90.0) {
            continue;
         }
         for (double d = level.random.nextDouble() * .8; d <= length; d += .8) {
            for (int side = -1; side <= 1; side += 2) {
               level.sendParticles(player, dust, true, at.x + dx * d - dz * side * wide / 2, at.y + .15, at.z + dz * d + dx * side * wide / 2, 1, 0, 0, 0, 0);
            }
         }
         for (double d = -wide / 2; d <= wide / 2; d += .5) {
            level.sendParticles(player, dust, true, at.x + dx * length - dz * d, at.y + .15, at.z + dz * length + dx * d, 1, 0, 0, 0, 0);
         }
      }
   }

   /** The way a yaw looks. */
   static Vec3 way(double yaw) {
      double a = Math.toRadians(yaw);
      return new Vec3(-Math.sin(a), 0, Math.cos(a));
   }

   /** Fair hunters in a lane that begins at a creature. */
   static List<ServerPlayer> inLane(FloorMob mob, List<ServerPlayer> hunters, Vec3 way, double length, double wide) {
      List<ServerPlayer> all = new ArrayList<>();
      for (ServerPlayer one : hunters) {
         if (Math.abs(one.getY() - mob.getY()) < 4 && GateA3Sand.inLane(one.getX() - mob.getX(), one.getZ() - mob.getZ(), way.x, way.z, length, wide)) {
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
         if (!shape.isEmpty() && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()
            && level.getBlockState(pos.above(2)).getCollisionShape(level, pos.above(2)).isEmpty()) {
            return pos.getY() + shape.max(net.minecraft.core.Direction.Axis.Y);
         }
      }
      return Double.NaN;
   }

   // ---------------------------------------------------------------- the tick

   protected final GateStage gate() {
      return this.stage instanceof GateStage gate ? gate : null;
   }

   protected final GateA3Sand sand() {
      GateStage gate = this.gate();
      return gate == null ? null : GateA3Sand.of(gate);
   }

   private int clock() {
      return this.stage != null ? this.stage.age : (int)this.level().getGameTime();
   }

   /** True on the tick. */
   protected final boolean beat() {
      return this.clock() % 20 == 0;
   }

   /** True on the half tick. */
   protected final boolean half() {
      return this.clock() % 20 == 10;
   }

   /** Whether a blow so many ticks from now falls on the tick. */
   protected final boolean due(int from) {
      return (this.clock() + from) % 20 == 0;
   }

   /** Whether a blow of sand so many ticks from now falls well between two ticks. */
   protected final boolean between(int from) {
      int at = (this.clock() + from) % 20;
      return at > 4 && at < 16;
   }

   protected final boolean ready(int act) {
      return this.tickCount >= this.ready[act - FIRST];
   }

   protected final void rest(int act, int ticks) {
      this.ready[act - FIRST] = this.tickCount + ticks;
   }

   // ---------------------------------------------------------------- strides

   /** One stride this way, over so many blocks in 5 ticks. It takes none over an edge of more than three. */
   protected final void stride(double x, double z, double blocks) {
      double l = Math.hypot(x, z);
      if (l < .01) {
         return;
      }
      double gx = x / l, gz = z / l;
      if (Double.isNaN(ground(this.level(), this.getX() + gx * blocks, this.getY(), this.getZ() + gz * blocks, 4))) {
         return;
      }
      this.goX = gx * blocks / 5;
      this.goZ = gz * blocks / 5;
      this.going = 5;
   }

   /** One stride towards a place, round what stands between. */
   protected final void strideTo(double x, double y, double z, double blocks) {
      Path path = this.getNavigation().createPath(x, y, z, 1);
      Vec3 to = new Vec3(x, y, z);
      if (path != null) {
         for (int i = 0; i < path.getNodeCount(); i++) {
            Vec3 node = path.getEntityPosAtNode(this, i);
            to = node;
            if (Math.hypot(node.x - this.getX(), node.z - this.getZ()) >= blocks) {
               break;
            }
         }
      }
      double dx = to.x - this.getX(), dz = to.z - this.getZ();
      this.stride(dx, dz, Math.min(blocks, Math.max(.4, Math.hypot(dx, dz))));
   }

   protected final boolean striding() {
      return this.going > 0;
   }

   /** In a hold, with no hunter near: the anchor. Null otherwise. */
   protected final Vec3 drawn(ServerPlayer hunter) {
      GateStage gate = this.gate();
      if (gate == null || gate.clear != GateRoll.Clear.HOLD || this.group() == 0 || this.distanceToSqr(hunter) < 100.0) {
         return null;
      }
      BlockPos at = gate.gate.anchor(gate.arrangement);
      return gate.world(at.getX(), at.getY(), at.getZ());
   }

   // ---------------------------------------------------------------- being here

   GateA3Creature sensing(double blocks) {
      this.sense = blocks;
      return this;
   }

   @Override
   protected double senses() {
      GateStage gate = this.gate();
      return this.flag(UNDER) || gate != null && gate.mood() != GateA3Sand.UPRIGHT && gate.mood() != GateA3Sand.BARE ? 0 : this.sense;
   }

   /** The glass is being turned: the sand takes it back to where it stood. */
   void sink() {
      if (this.group() == 0) {
         this.discard();
         return;
      }
      if (!this.asleep()) {
         Holds.drop(this);
         this.clearFloor();
         // whatever it was about to do is not done
         this.act(REEL);
         this.sinking = 12;
         this.flag(UNDER, true);
      }
   }

   /** Waits unseen, until it is called up. */
   void hide() {
      this.flag(UNDER, true);
      this.sense = 0;
   }

   @Override
   protected void woken(ServerLevel level) {
      this.flag(UNDER, false);
      this.level().playSound(null, this.blockPosition(), SoundEvents.SAND_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, .7F);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.spot == null) {
         this.spot = this.position();
      }
      if (this.sinking > 0) {
         this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
         if (this.sinking % 3 == 0) {
            level.sendParticles(GateA3Sand.dust(), this.getX(), this.getY() + .6, this.getZ(), 16, .5, .5, .5, 0);
         }
         if (--this.sinking == 0) {
            this.act(SLEEP);
            this.flag(UNDER, false);
            this.teleportTo(this.spot.x, this.spot.y, this.spot.z);
         }
         return;
      }
      if (this.going > 0) {
         this.going--;
         this.setDeltaMovement(this.goX, this.getDeltaMovement().y, this.goZ);
      }
   }

   @Override
   protected boolean untouched(DamageSource source) {
      return this.flag(UNDER) || super.untouched(source);
   }

   /** Attacks and rests in which it lies open, and no stagger cuts them short. */
   protected boolean open(int act) {
      return false;
   }

   /** How much more hurts it now. */
   protected float softer() {
      return 1.0F;
   }

   protected final void lie(int act, int ticks) {
      this.openFor = ticks;
      this.act(act);
   }

   @Override
   protected boolean canReel() {
      return super.canReel() && !this.open(this.act()) && this.sinking == 0;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return super.hurt(source, amount * (this.level().isClientSide ? 1.0F : this.softer()));
   }
}
