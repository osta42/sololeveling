package com.sololeveling;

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
   private int still;

   protected Floor07Mob(EntityType<? extends Floor07Mob> type, Level level) {
      super(type, level);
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
         int[] free = Floor07Water.nearest((int)Math.round(this.fx(this.getX())), (int)Math.round(this.fz(this.getZ())), 5, false);
         if (free != null) {
            this.moveTo(this.wx(free[0]), this.getY() + 0.1, this.wz(free[1]), this.getYRot(), 0.0F);
         }
      }
      this.lastX = this.getX();
      this.lastZ = this.getZ();
      this.still = 0;
   }

   /** A blow behind it, or to any side: {@code turned} degrees from where it looks. */
   protected int swingAt(float turned, double reach, float arc, float power) {
      float yaw = this.getYRot();
      this.setYRot(Mth.wrapDegrees(yaw + turned));
      int hit = this.swing(reach, arc, power);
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
