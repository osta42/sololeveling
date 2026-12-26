package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * What the four beasts of the drowned stables share: they go by the floor's own map ({@link Floor07Water}), since knee-deep
 * water is neither land nor sea to the game's own path search.
 */
abstract class Floor07Mob extends FloorMob {
   private double lastX, lastZ;
   private int still, astray;
   /** Which way round a hunter it goes: turned about where the way is shut. */
   private int side = 1;

   protected Floor07Mob(EntityType<? extends Floor07Mob> type, Level level) {
      super(type, level);
      this.side = this.random.nextBoolean() ? 1 : -1;
   }

   /** The floor's own places. */
   protected final double fx(double world) {
      return world - this.home.getX() - 0.5;
   }

   protected final double fz(double world) {
      return world - this.home.getZ() - 0.5;
   }

   protected final double wx(double floor) {
      return floor + this.home.getX() + 0.5;
   }

   protected final double wz(double floor) {
      return floor + this.home.getZ() + 0.5;
   }

   protected final double waterY() {
      return this.home.getY() - 0.5;
   }

   protected final Floor07Water.Field field(ServerPlayer hunter) {
      return Floor07Water.field(hunter, this.fx(hunter.getX()), this.fz(hunter.getZ()));
   }

   protected final boolean inWater(double x, double z) {
      return Floor07Water.wet((int)Math.round(this.fx(x)), (int)Math.round(this.fz(z)));
   }

   /** It stands on stone: slower, softer, and it cannot go under. */
   protected final boolean ashore() {
      return this.home != null && !this.inWater(this.getX(), this.getZ());
   }

   // ---------------------------------------------------------------- never in the ground

   /** Under water by its own doing: it has no body to set right. */
   protected boolean sunk() {
      return false;
   }

   /** The height of the world its feet have here: on the highest stone under any part of it. In the floor's places. */
   protected final double footing(double fx, double fz) {
      double half = this.getType().getWidth() * 0.5 - 0.02, high = -0.5;
      for (int z = (int)Math.round(fz - half); z <= Math.round(fz + half); z++) {
         for (int x = (int)Math.round(fx - half); x <= Math.round(fx + half); x++) {
            if (Floor07Water.kind(x, z) == Floor07Water.DRY) {
               high = Math.max(high, Floor07Water.steps(x, z) * 0.5);
            }
         }
      }
      return this.home.getY() + high;
   }

   /** It could stand here at its full size, with nothing in its way: by the map, and by what stands there now. */
   protected final boolean fits(int x, int z) {
      return Floor07Water.room(x, z)
         && this.level().noCollision(this, this.getType().getDimensions().makeBoundingBox(this.wx(x), this.footing(x, z) + 0.06, this.wz(z)).deflate(0.04));
   }

   /** The nearest cell it can stand in, or null. */
   protected final int[] landing(double fx, double fz, int reach, boolean wet) {
      int cx = (int)Math.round(fx), cz = (int)Math.round(fz);
      int[] best = null;
      double least = 1e9;
      for (int z = cz - reach; z <= cz + reach; z++) {
         for (int x = cx - reach; x <= cx + reach; x++) {
            double d = Math.hypot(x - fx, z - fz);
            if (d < least && (!wet || Floor07Water.wet(x, z)) && this.fits(x, z)) {
               least = d;
               best = new int[] {x, z};
            }
         }
      }
      return best;
   }

   /** Sets it on its feet in this cell. */
   protected final void set(int[] cell) {
      this.moveTo(this.wx(cell[0]), this.footing(cell[0], cell[1]) + 0.02, this.wz(cell[1]), this.getYRot(), 0.0F);
      this.setDeltaMovement(Vec3.ZERO);
   }

   /** Whatever moved it: one that is in the floor, in a wall or in a wreck for a second is set back in the open. */
   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.home == null || this.stage == null || this.asleep() || this.sunk() || !this.isAlive()) {
         this.astray = 0;
         return;
      }
      int x = (int)Math.round(this.fx(this.getX())), z = (int)Math.round(this.fz(this.getZ()));
      boolean lost = this.getY() < this.home.getY() - 1.25 || !Floor07Water.walks(x, z);
      this.astray = lost ? this.astray + 1 : 0;
      if (this.astray >= 20) {
         this.astray = 0;
         int[] cell = this.landing(x, z, 8, false);
         if (cell == null) {
            cell = this.landing(x, z, 20, false);
         }
         if (cell != null) {
            this.set(cell);
         }
      }
   }

   // ---------------------------------------------------------------- going about

   /** Goes round a place at this distance, blocks a tick, and turns about where the way is shut. False if both ways are. */
   protected final boolean orbit(double cx, double cz, double radius, double speed, boolean wet) {
      double x = this.fx(this.getX()), z = this.fz(this.getZ()), mx = this.fx(cx), mz = this.fz(cz), at = Math.atan2(z - mz, x - mx);
      for (int i = 0; i < 2; i++) {
         double a = at + this.side * Math.min(1.2, 2.2 / radius), tx = mx + Math.cos(a) * radius, tz = mz + Math.sin(a) * radius;
         int ix = (int)Math.round(tx), iz = (int)Math.round(tz);
         if (Floor07Water.room(ix, iz) && (!wet || Floor07Water.wet(ix, iz)) && Floor07Water.straight(x, z, tx, tz, false)) {
            this.go(this.wx(tx), this.wz(tz), this.ashore() ? speed * 0.84 : speed);
            return true;
         }
         this.side = -this.side;
      }
      return false;
   }

   /** Two others are striking at this hunter already: it waits its turn. */
   protected final boolean crowded(ServerPlayer hunter) {
      int n = 0;
      for (Floor07Mob other : this.level().getEntitiesOfClass(Floor07Mob.class, hunter.getBoundingBox().inflate(4.5))) {
         if (other != this && other.isAlive() && other.act() >= FIRST && other.act() < Floor07Beast.UNDER) {
            n++;
         }
      }
      return n >= 2;
   }

   /** Goes this way over the ground, blocks a tick. A push it was given fades into it. */
   protected void go(double tx, double tz, double speed) {
      double dx = tx - this.getX(), dz = tz - this.getZ(), d = Math.hypot(dx, dz);
      if (d < 0.05) {
         return;
      }
      double s = Math.min(speed, d) / 0.69;
      Vec3 now = this.getDeltaMovement();
      this.setDeltaMovement(now.x + (dx / d * s - now.x) * 0.5, now.y, now.z + (dz / d * s - now.z) * 0.5);
   }

   /** Walks toward a hunter by the map until this near; blocks a tick. */
   protected void tread(ServerPlayer hunter, double near, double speed, float turn) {
      double distance = flat(this.getX(), this.getZ(), hunter);
      if (distance <= near) {
         this.still = 0;
         return;
      }
      double x = this.fx(this.getX()), z = this.fz(this.getZ());
      double tx = hunter.getX(), tz = hunter.getZ();
      if (distance > 6.0 || !Floor07Water.straight(x, z, this.fx(tx), this.fz(tz), false)) {
         double[] to = Floor07Water.next(this.field(hunter).walk, x, z, false);
         if (to != null) {
            tx = this.wx(to[0]);
            tz = this.wz(to[1]);
         }
      }
      this.go(tx, tz, this.ashore() ? speed * 0.84 : speed);
      this.face(tx, tz, turn);
      this.unstick();
   }

   /** One that wants to go and does not is put on the nearest free cell. */
   private void unstick() {
      if (++this.still < 60) {
         return;
      }
      if (Math.hypot(this.getX() - this.lastX, this.getZ() - this.lastZ) < 1.0) {
         int[] free = this.landing(this.fx(this.getX()), this.fz(this.getZ()), 5, false);
         if (free != null) {
            this.set(free);
         }
      }
      this.lastX = this.getX();
      this.lastZ = this.getZ();
      this.still = 0;
   }

   /** A blow of its body that can be parried, without a throw. {@code turned}: degrees from where it looks. Who was hit. */
   protected List<ServerPlayer> strike(float turned, double reach, float arc, float power) {
      List<ServerPlayer> hit = new ArrayList<>();
      float yaw = this.getYRot();
      this.setYRot(Mth.wrapDegrees(yaw + turned));
      for (ServerPlayer player : this.hunters(reach + 3.0)) {
         if (flat(this.getX(), this.getZ(), player) <= reach + 0.4 && this.off(player) <= arc / 2.0F && Math.abs(player.getY() - this.getY()) < 4.0
            && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
            hit.add(player);
         }
      }
      this.setYRot(yaw);
      return hit;
   }

   protected boolean inReach(double reach, float arc) {
      for (ServerPlayer player : this.hunters(reach + 2.0)) {
         if (flat(this.getX(), this.getZ(), player) <= reach && this.off(player) <= arc / 2.0F) {
            return true;
         }
      }
      return false;
   }

   /** For its art: on stone it dies otherwise than in water. */
   public boolean dry() {
      return this.flag(6);
   }

   @Override
   public void die(net.minecraft.world.damagesource.DamageSource source) {
      if (!this.level().isClientSide) {
         this.flag(6, this.ashore());
      }
      super.die(source);
   }

   @Override
   protected int dying() {
      return 44;
   }

   @Override
   protected void tickDeath() {
      // no violet sparks here: the water takes them
      this.deathTime++;
      if (this.level() instanceof net.minecraft.server.level.ServerLevel level) {
         if (this.deathTime % 6 == 0) {
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.SPLASH, this.getX(), this.getY() + 0.5, this.getZ(), 14, this.getBbWidth() * 0.4, 0.1, this.getBbWidth() * 0.4, 0.1);
         }
         if (this.deathTime >= this.dying()) {
            this.remove(RemovalReason.KILLED);
         }
      }
   }

   @Override
   public boolean canDrownInFluidType(net.neoforged.neoforge.fluids.FluidType type) {
      return false;
   }

   @Override
   public boolean isPushedByFluid(net.neoforged.neoforge.fluids.FluidType type) {
      return false;
   }
}
