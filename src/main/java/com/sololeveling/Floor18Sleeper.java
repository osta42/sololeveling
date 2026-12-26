package com.sololeveling;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * What the four creatures of the Sleeping City share. Nothing here weighs much: one that is parried or staggered loses
 * hold of the ground and hangs in the air for two seconds; a blow struck with both feet off the ground counts a quarter
 * more; some of their blows lift a hunter in the same way. They find their way by the streets, and one that falls out of
 * the city is set back in it.
 */
abstract class Floor18Sleeper extends FloorMob {
   /** Hanging in the air with nothing to hold on to, once the stagger itself is over. */
   static final int ADRIFT = 9;
   static final int ORANGE = 0xFF7A1E;
   private static final int UP = 8, HANG = 48, DOWN = 64;
   private Vec3 first, last;
   private float firstYaw;
   private int drift = -1, still;
   private long hold;
   /** The blow just struck was turned aside by a hunter. */
   protected boolean parried;

   /** Which way round a hunter it walks. */
   private int side = 1;

   Floor18Sleeper(EntityType<? extends Floor18Sleeper> type, Level level) {
      super(type, level);
      this.side = this.getId() % 2 == 0 ? 1 : -1;
   }

   /** It looks where it was turned, at once: a body that lags behind the head would miss what it swings at. */
   @Override
   protected net.minecraft.world.entity.ai.control.BodyRotationControl createBodyControl() {
      return new net.minecraft.world.entity.ai.control.BodyRotationControl(this) {
         @Override
         public void clientTick() {
            Floor18Sleeper.this.yBodyRot = Floor18Sleeper.this.getYRot();
            Floor18Sleeper.this.yHeadRot = Floor18Sleeper.this.getYRot();
         }
      };
   }

   /** The heavy ones do not float: they have their own way of losing their guard. */
   protected boolean drifts() {
      return true;
   }

   /** It moves without walking now. */
   protected boolean flies() {
      return false;
   }

   /** How much harder a blow lands on it now, for what it is doing. */
   protected float open() {
      return 1.0F;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (source.getEntity() instanceof ServerPlayer player) {
         if (source.getDirectEntity() == player && !player.onGround()) {
            amount *= 1.25F;
         }
         amount *= this.open();
      }
      return super.hurt(source, amount);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.first == null) {
         this.first = this.position();
         this.firstYaw = this.getYRot();
      }
      if (this.stage == null) {
         return;
      }
      this.fallDistance = 0.0F;
      if (this.stage.y(this.getY()) < -6.0) {
         // out of the city: it is set back, the worse for it
         this.back(level);
         this.stage.hurt(this, 0.15F);
         return;
      }
      if (this.drifts() && this.drift < 0 && Combat.staggered(this) && this.act() != SLEEP && this.act() != WAKE) {
         this.adrift(level);
      }
      if (this.drift >= 0) {
         this.drift++;
         Vec3 v = this.getDeltaMovement();
         double up = this.drift <= UP ? 0.3125 : this.drift <= HANG ? 0.0 : -0.156;
         this.setNoGravity(true);
         this.getNavigation().stop();
         this.setDeltaMovement(v.x * 0.8, up, v.z * 0.8);
         if (this.act() == REST || this.act() == REEL && !Combat.staggered(this)) {
            this.act(ADRIFT);
         }
         if (this.drift >= DOWN || this.drift > HANG && this.onGround()) {
            this.drift = -1;
            this.setNoGravity(this.flies());
            if (this.act() == ADRIFT) {
               this.done(10);
            }
         }
         return;
      }
      this.stuck(level);
   }

   /** Loses hold of the ground, if it has not just done so. */
   protected boolean adrift(ServerLevel level) {
      if (this.drift >= 0 || level.getGameTime() < this.hold || !this.isAlive()) {
         return false;
      }
      this.drift = 0;
      this.hold = level.getGameTime() + 184;
      if (!Combat.staggered(this)) {
         this.act(ADRIFT);
      }
      for (int i = 0; i < 4; i++) {
         float pitch = 1.2F + i * 0.13F;
         this.stage.after(1 + i * 3, () -> this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, pitch));
      }
      return true;
   }

   protected boolean drifting() {
      return this.drift >= 0;
   }

   /** Goes back to where it first stood. */
   protected void back(ServerLevel level) {
      this.drift = -1;
      this.setNoGravity(this.flies());
      this.setDeltaMovement(Vec3.ZERO);
      this.puff(level);
      this.teleportTo(this.first.x, this.first.y + 0.05, this.first.z);
      this.setYRot(this.firstYaw);
      this.puff(level);
      this.still = 0;
      this.last = this.position();
      if (!this.asleep() && this.act() != WAKE) {
         this.done(20);
      }
   }

   /** Someone who has not been down first: where it is set back to can be moved. */
   protected void home(Vec3 at) {
      this.first = at;
   }

   private void puff(ServerLevel level) {
      level.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, this.getX(), this.getY() + this.getBbHeight() * 0.5, this.getZ(), 14, 0.4, 0.8, 0.4, 0.01);
      this.sound(SoundEvents.WOOL_FALL, 1.0F, 0.6F);
   }

   private void stuck(ServerLevel level) {
      if (this.act() != REST) {
         this.still = 0;
         return;
      }
      if (this.last == null || this.last.distanceToSqr(this.position()) > 1.0) {
         this.last = this.position();
         this.still = 0;
         return;
      }
      ServerPlayer hunter = this.nearest();
      if (hunter != null && hunter.distanceTo(this) > 11.0F && Math.abs(hunter.getY() - this.getY()) < 5.0 && ++this.still > 120) {
         this.back(level);
      }
   }

   @Override
   public void die(DamageSource source) {
      super.die(source);
      this.setNoGravity(false);
   }

   // ---------------------------------------------------------------- blows

   /** A blow with a weapon or a limb, from {@code inner} out to {@code reach}: true for {@link #parried}, and lifting whoever it lands on if they stand on the ground. */
   protected int strike(double inner, double reach, float arc, float power, double low, double high, boolean lifts) {
      return this.strike(inner, reach, arc, power, low, high, lifts, null);
   }

   /** As above; {@code then} is asked about everyone it lands on. */
   protected int strike(double inner, double reach, float arc, float power, double low, double high, boolean lifts, java.util.function.Consumer<ServerPlayer> then) {
      int hit = 0;
      this.parried = false;
      for (ServerPlayer player : this.hunters(reach + 5.0)) {
         double d = flat(this.getX(), this.getZ(), player), dy = player.getY() - this.getY();
         if (d < inner || d > reach + 0.4 || d > 0.7 && this.off(player) > arc / 2.0F || dy < low || dy > high) {
            continue;
         }
         PlayerData data = Sys.data(player);
         boolean ready = data.time("parry.until") >= this.level().getGameTime(), stood = player.onGround();
         if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
            hit++;
            double blocks = Fight.blocks(this) * Math.clamp(power, 0.6, 1.2);
            if (lifts && stood) {
               lift(player, this.getX(), this.getZ(), blocks * 0.5);
            } else {
               Fight.throwBack(player, this.getX(), this.getZ(), blocks, 0.36);
            }
            if (then != null) {
               then.accept(player);
            }
         } else if (ready && data.time("parry.until") == 0L) {
            this.parried = true;
         }
      }
      return hit;
   }

   /** The ground lets go of a hunter: four blocks up, about two seconds to come down, and this far away from a point. Never one who is in the air already. */
   static void lift(ServerPlayer player, double fromX, double fromZ, double blocks) {
      Fight.throwBack(player, fromX, fromZ, blocks, 0.9);
      player.fallDistance = 0.0F;
      player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, 1.6F);
   }

   /** An orange line of light in the air, as wide as what will come along it. */
   protected static void lane(ServerLevel level, Vec3 from, Vec3 to, double half) {
      ParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(ORANGE).toVector3f(), 1.4F);
      Vec3 d = to.subtract(from);
      double len = d.length();
      Vec3 side = new Vec3(-d.z, 0, d.x);
      side = side.lengthSqr() < 1.0E-4 ? new Vec3(half, 0, 0) : side.normalize().scale(half);
      for (double t = 1.0; t < len; t += 0.7) {
         Vec3 p = from.add(d.scale(t / len));
         for (int s = -1; s <= 1; s += 2) {
            level.sendParticles(dust, p.x + side.x * s, p.y, p.z + side.z * s, 1, 0, 0, 0, 0);
         }
      }
   }

   // ---------------------------------------------------------------- ways

   /** The ground, or the roof, under a place near this height. */
   protected static double under(ServerLevel level, double x, double y, double z) {
      net.minecraft.core.BlockPos.MutableBlockPos at = new net.minecraft.core.BlockPos.MutableBlockPos();
      for (int i = 3; i >= -8; i--) {
         at.set((int)Math.floor(x), (int)Math.floor(y) + i, (int)Math.floor(z));
         var body = level.getBlockState(at).getCollisionShape(level, at);
         if (!body.isEmpty() && !level.getBlockState(at).is(net.minecraft.world.level.block.Blocks.BARRIER)) {
            return at.getY() + body.max(net.minecraft.core.Direction.Axis.Y);
         }
      }
      return y;
   }

   /** Its body has room here. */
   protected boolean fits(Vec3 at) {
      return this.level().noCollision(this, this.getType().getDimensions().makeBoundingBox(at));
   }

   /** The first thing in the way between two points, or null. */
   protected Vec3 wall(Vec3 from, Vec3 to) {
      var hit = this.level().clip(new net.minecraft.world.level.ClipContext(from, to, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this));
      return hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? null : hit.getLocation();
   }

   /** Between blows it walks round a hunter at this distance, as far as the street allows, and the other way when it does not. */
   protected void pace(ServerPlayer hunter, double radius, double speed) {
      if (this.stage == null || this.tickCount % 8 != 0 && !this.getNavigation().isDone()) {
         return;
      }
      double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ()), hx = this.stage.x(hunter.getX()), hz = this.stage.z(hunter.getZ()), at = Math.atan2(z - hz, x - hx);
      for (int i = 0; i < 2; i++) {
         double a = at + this.side * 0.75, tx = hx + Math.cos(a) * radius, tz = hz + Math.sin(a) * radius;
         if (Floor18City.get().clear(x, z, tx, tz)) {
            Vec3 to = this.stage.world(tx, Floor18City.level((int)Math.round(tx), (int)Math.round(tz)), tz);
            this.getNavigation().moveTo(to.x, to.y, to.z, speed);
            return;
         }
         this.side = -this.side;
      }
      this.getNavigation().stop();
      this.face(hunter.getX(), hunter.getZ(), 14.0F);
   }

   /** Comes on by the streets until it is this near, then turns to face them. */
   @Override
   protected void stalk(ServerPlayer hunter, double near, double speed) {
      double d = flat(this.getX(), this.getZ(), hunter);
      if (d > near) {
         if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
            double[] way = Floor18City.get().way(this.stage.x(this.getX()), this.stage.z(this.getZ()), this.stage.x(hunter.getX()), this.stage.z(hunter.getZ()));
            Vec3 to = this.stage.world(way[0], Floor18City.level((int)Math.round(way[0]), (int)Math.round(way[1])), way[1]);
            this.getNavigation().moveTo(to.x, to.y, to.z, speed);
         }
      } else {
         this.getNavigation().stop();
         this.face(hunter.getX(), hunter.getZ(), 14.0F);
      }
   }

   /** Moves by hand, without weight: towards a place, no faster than this; over a wall that is in the way. */
   protected void glide(Vec3 to, double speed) {
      Vec3 d = to.subtract(this.position());
      double len = d.length();
      Vec3 want = len < 0.05 ? Vec3.ZERO : d.scale(Math.min(speed, len * 0.25) / len);
      if (this.horizontalCollision) {
         want = new Vec3(want.x * 0.4, 0.28, want.z * 0.4);
      }
      this.setNoGravity(true);
      this.setDeltaMovement(this.getDeltaMovement().scale(0.7).add(want.scale(0.3)));
      if (len > 1.0E-3) {
         this.hasImpulse = true;
      }
   }

   @Override
   public boolean causeFallDamage(float distance, float share, DamageSource source) {
      return false;
   }
}
