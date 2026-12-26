package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * What the creatures of the frozen reservoir share: they go by the floor's own map ({@link Floor12Ice}), so none of them
 * walks into a hole or gets caught on anything; and one that is dropped into the water comes out of it again.
 */
public abstract class Floor12Mob extends FloorMob {
   /** In the water; and on its knees after it. */
   public static final int DUNK = 40, KNEEL = 41;
   protected static final int ORANGE = 0xFF9A3C;
   private final Set<UUID> struck = new HashSet<>();
   private double lastX, lastZ;
   private int still;
   /** Where it hangs in the water. */
   protected double wetX, wetZ;

   protected Floor12Mob(EntityType<? extends Floor12Mob> type, Level level) {
      super(type, level);
   }

   protected final Floor12.Fight fight() {
      return Floor12.fight(this.stage);
   }

   protected final Floor12Ice ice() {
      return this.fight().ice;
   }

   /** The floor's own places. */
   protected final double fx() {
      return this.stage.x(this.getX());
   }

   protected final double fz() {
      return this.stage.z(this.getZ());
   }

   protected final double wx(double floor) {
      return this.stage.middle.getX() + 0.5 + floor;
   }

   protected final double wz(double floor) {
      return this.stage.middle.getZ() + 0.5 + floor;
   }

   protected final double wy(double floor) {
      return this.stage.middle.getY() + floor;
   }

   /** The ground's height in the world at one of its places. */
   protected final double groundAt(double worldX, double worldZ) {
      return this.wy(Floor12Ice.ground(this.stage.x(worldX), this.stage.z(worldZ)));
   }

   /** The floor itself did it, but the hunter who led it there is owed it. */
   protected final void owed() {
      ServerPlayer hunter = this.nearest();
      if (this.getLastHurtByMob() == null && hunter != null) {
         this.setLastHurtByPlayer(hunter);
      }
   }

   // ---------------------------------------------------------------- blows

   @Override
   protected void act(int act) {
      this.struck.clear();
      if (act == REEL || act == DUNK) {
         // what it had raised does not come down
         this.clearFloor();
      }
      super.act(act);
   }

   /** True just after a blow of this tick was parried by them. */
   protected static boolean parriedBy(ServerPlayer hunter) {
      return Sys.data(hunter).time("parry.cd") == hunter.level().getGameTime() + 5L && Sys.data(hunter).time("parry.until") == 0L;
   }

   /** Whom it has struck in this attack may be struck again. */
   protected final void again() {
      this.struck.clear();
   }

   /** Not while it hangs in the water or kneels beside it. */
   @Override
   protected boolean kicks() {
      return super.kicks() && this.act() != DUNK && this.act() != KNEEL;
   }

   /** Something of the ice lands here now, this wide just as said, and leaves frost on whoever it caught within. */
   protected final void frostBurst(double x, double y, double z, double radius, float power) {
      Fight.burst(this, x, y, z, radius, this.power(power), Fight.blocks(this));
      for (ServerPlayer hunter : this.hunters(radius + 14)) {
         if (flat(x, z, hunter) <= radius + 0.3 && hunter.getLastHurtByMob() == this && hunter.tickCount == hunter.getLastHurtByMobTimestamp()) {
            Wounds.add(hunter, Wounds.Kind.FROST, this, 1);
         }
      }
   }

   /** Goes round a hunter at about this distance, the way {@code side} says (1 or -1). False if there is no ground for it. */
   protected final boolean circleRound(ServerPlayer hunter, double radius, double speed, int side, float turn, int how) {
      double hx = this.stage.x(hunter.getX()), hz = this.stage.z(hunter.getZ()), x = this.fx(), z = this.fz(), a = Math.atan2(z - hz, x - hx) + side * 0.5;
      double tx = hx + Math.cos(a) * radius, tz = hz + Math.sin(a) * radius;
      if (!this.ice().straight(x, z, tx, tz, how) || !this.ice().may(tx, tz, how)) {
         return false;
      }
      this.go(this.wx(tx), this.wz(tz), speed);
      this.face(hunter.getX(), hunter.getZ(), turn);
      return true;
   }

   /** One blow of a limb at one hunter, once in an attack. 0 missed, 1 struck, 2 parried. It throws them back this many blocks. */
   protected int blow(ServerPlayer hunter, float power, double push) {
      if (!this.struck.add(hunter.getUUID())) {
         return 0;
      }
      if (Fight.hurt(hunter, this.damageSources().mobAttack(this), this.power(power))) {
         if (push > 0) {
            Fight.throwBack(hunter, this.getX(), this.getZ(), push, 0.35);
         }
         return 1;
      }
      return parriedBy(hunter) ? 2 : 0;
   }

   /** Everyone between two distances and within an arc before it. True if someone parried. */
   protected boolean arc(double from, double to, float arc, float power, double push) {
      boolean parried = false;
      for (ServerPlayer hunter : this.hunters(to + 5)) {
         double d = flat(this.getX(), this.getZ(), hunter);
         if (d >= from && d <= to + 0.3 && this.off(hunter) <= arc / 2 && Math.abs(hunter.getY() - this.getY()) < 3.2) {
            parried |= this.blow(hunter, power, push) == 2;
         }
      }
      return parried;
   }

   /** How far before it (x) and beside it (z) a hunter stands. */
   protected Vec3 before(ServerPlayer hunter) {
      double a = Math.toRadians(this.getYRot()), dx = hunter.getX() - this.getX(), dz = hunter.getZ() - this.getZ();
      return new Vec3(-Math.sin(a) * dx + Math.cos(a) * dz, hunter.getY() - this.getY(), Math.cos(a) * dx + Math.sin(a) * dz);
   }

   // ---------------------------------------------------------------- going about

   protected int way() {
      return Floor12Ice.ANY;
   }

   /** Goes this way, blocks a tick. A push it was given fades into it. */
   protected void go(double tx, double tz, double speed) {
      double dx = tx - this.getX(), dz = tz - this.getZ(), d = Math.hypot(dx, dz);
      if (d < 0.05) {
         return;
      }
      double s = Math.min(speed, d) / 0.69;
      Vec3 now = this.getDeltaMovement();
      this.setDeltaMovement(now.x + (dx / d * s - now.x) * 0.5, now.y, now.z + (dz / d * s - now.z) * 0.5);
   }

   /** Walks toward a hunter by the map until this near; blocks a tick. True once there. */
   protected boolean tread(ServerPlayer hunter, double near, double speed, float turn, int how) {
      double distance = flat(this.getX(), this.getZ(), hunter), x = this.fx(), z = this.fz();
      boolean stands = this.ice().may(x, z, how);
      if (distance <= near && stands) {
         this.still = 0;
         return true;
      }
      double tx = hunter.getX(), tz = hunter.getZ();
      if (!stands || distance > 5 || !this.ice().straight(x, z, this.stage.x(tx), this.stage.z(tz), how)) {
         double[] to = this.ice().next(this.ice().field(hunter, how), x, z, how);
         if (to == null || stands && Math.hypot(to[0] - x, to[1] - z) < 0.3) {
            // as near as there is ground to stand on
            this.still = 0;
            return true;
         }
         tx = this.wx(to[0]);
         tz = this.wz(to[1]);
      }
      this.go(tx, tz, speed);
      this.face(tx, tz, turn);
      this.unstick();
      return false;
   }

   /** One that wants to go and does not is put on the nearest white cell. */
   private void unstick() {
      if (++this.still < 80) {
         return;
      }
      if (Math.hypot(this.getX() - this.lastX, this.getZ() - this.lastZ) < 1) {
         this.toWhite(1);
      }
      this.lastX = this.getX();
      this.lastZ = this.getZ();
      this.still = 0;
   }

   protected final void toWhite(double least) {
      double[] to = this.ice().nearest(this.fx() + (least > 0 ? this.random.nextDouble() * 2 - 1 : 0), this.fz() + (least > 0 ? this.random.nextDouble() * 2 - 1 : 0), 30, Floor12Ice.SURE);
      if (to == null) {
         to = new double[] {-2, 2};
      }
      this.setDeltaMovement(Vec3.ZERO);
      this.fallDistance = 0;
      this.moveTo(this.wx(to[0]), this.wy(Floor12Ice.ground(to[0], to[1])), this.wz(to[1]), this.getYRot(), 0);
   }

   // ---------------------------------------------------------------- the water

   /** Ticks it hangs in the water, and on its knees after. */
   protected int wet() {
      return 40;
   }

   /** How low it hangs there. */
   protected double sunk() {
      return -1.5;
   }

   /** It is let down or thrown down by itself now, or lives there: leave it alone. */
   protected boolean aloft() {
      return false;
   }

   /** Someone hangs in this hole: it must not close over them. */
   static boolean under(FloorStage stage, int pane) {
      var at = stage.world(Floor12Ice.MID_X[pane], -3, Floor12Ice.MID_Z[pane]);
      return !stage.level.getEntitiesOfClass(Floor12Mob.class, new AABB(at, at).inflate(6), m -> m.isAlive() && m.act() == DUNK).isEmpty();
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.stage == null || !this.isAlive() || this.aloft() || this.act() == DUNK) {
         return;
      }
      double y = this.stage.y(this.getY());
      if (y < -0.5) {
         this.wetX = this.getX();
         this.wetZ = this.getZ();
         this.act(DUNK);
         this.setNoGravity(true);
         this.sound(SoundEvents.GENERIC_SPLASH, 1.4F, 0.6F);
         level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.wy(0), this.getZ(), 30, 0.8, 0.1, 0.8, 0.2);
         this.owed();
         this.stage.hurt(this, 0.15F);
      }
   }

   @Override
   protected final void attack(ServerLevel level, int act) {
      if (act == DUNK) {
         this.setDeltaMovement(Vec3.ZERO);
         this.setPos(this.wetX, Mth.lerp(0.25, this.getY(), this.wy(this.sunk())), this.wetZ);
         if (this.age % 8 == 0) {
            level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.wy(-0.4), this.getZ(), 8, this.getBbWidth() * 0.5, 0.1, this.getBbWidth() * 0.5, 0.1);
         }
         if (this.age >= this.wet()) {
            this.setNoGravity(false);
            this.toWhite(0);
            this.act(KNEEL);
         }
      } else if (act == KNEEL) {
         if (this.age >= 40) {
            this.done(10);
         }
      } else {
         this.play(level, act);
      }
   }

   /** One tick of an attack of its own. */
   protected abstract void play(ServerLevel level, int act);

   @Override
   protected boolean canReel() {
      return super.canReel() && this.act() != DUNK && this.act() != KNEEL;
   }

   /** How much more a blow does now. */
   protected float open() {
      return 1.0F;
   }

   /** The same, for a blow from where this one comes. */
   protected float open(DamageSource source) {
      return this.open();
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return super.hurt(source, source.getEntity() instanceof ServerPlayer ? amount * this.open(source) : amount);
   }

   // ---------------------------------------------------------------- the end of one

   /** Ice dust, and no violet on this floor. */
   @Override
   protected void tickDeath() {
      this.deathTime++;
      if (this.level() instanceof ServerLevel level) {
         if (this.deathTime % 5 == 1) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, FloorBlocks.PALE_ICE.get().defaultBlockState()), this.getX(), this.getY() + this.getBbHeight() * 0.5, this.getZ(), 10, this.getBbWidth() * 0.4,
               this.getBbHeight() * 0.3, this.getBbWidth() * 0.4, 0.05);
            level.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + this.getBbHeight() * 0.5, this.getZ(), 4, 0.4, 0.3, 0.4, 0.02);
         }
         if (this.deathTime >= this.dying()) {
            this.remove(RemovalReason.KILLED);
         }
      }
   }

   @Override
   public AABB getBoundingBoxForCulling() {
      return this.getBoundingBox().inflate(4.0);
   }

   @Override
   public boolean causeFallDamage(float distance, float factor, DamageSource source) {
      return false;
   }
}
