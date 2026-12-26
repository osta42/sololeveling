package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The Rower: goes round the tower over the fog, rams across the gallery, and lies aground until the light has passed over it. */
public final class GateE1Rower extends GateE1Foggy {
   public static final int RAM = FIRST, AGROUND = FIRST + 1, OAR = FIRST + 2, LEAVE = FIRST + 3;
   /** Ticks of warning, then blocks a tick. */
   public static final int WARNS = 26, STROKE = 14;
   static final double FAST = 0.85, AFLOAT = 0.5;
   private final Set<UUID> met = new HashSet<>();
   private double way = this.random.nextBoolean() ? 1.0 : -1.0, gone, goes;
   private int ground, shone, oarAt;
   private Vec3 from;

   public GateE1Rower(EntityType<? extends GateE1Rower> type, Level level) {
      super(type, level);
      this.setNoGravity(true);
      this.noPhysics = true;
   }

   @Override
   protected String figure() {
      return "rower";
   }

   @Override
   protected Vec3 landing(double x, double z) {
      return this.stage.world(x * GateE1Light.LANE_FROM, AFLOAT, z * GateE1Light.LANE_FROM);
   }

   @Override
   protected double crest() {
      return AFLOAT;
   }

   @Override
   protected void landed() {
   }

   @Override
   protected boolean canReel() {
      // a boat in full run is not stopped by a stagger
      return super.canReel() && this.act() != RAM && this.act() != LEAVE;
   }

   @Override
   public boolean isPushable() {
      return false;
   }

   @Override
   protected float open() {
      return this.act() == AGROUND || this.act() == OAR ? 1.25F : 1.0F;
   }

   private void at(double x, double y, double z) {
      this.setDeltaMovement(Vec3.ZERO);
      Vec3 to = this.stage.world(x, y, z);
      this.setPos(to.x, to.y, to.z);
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      this.getNavigation().stop();
      if (this.radius() < 26.8) {
         // it was staggered or shown on the stones: it is aground
         this.ground = 0;
         this.act(AGROUND);
         return;
      }
      double here = this.around(), off = GateE1Light.wrap(Math.toDegrees(Math.atan2(this.stage.x(hunter.getX()), this.stage.z(hunter.getZ()))) - here), side = Math.abs(off);
      if (side > 34.0) {
         this.way = Math.signum(off);
      } else if (side < 14.0) {
         this.way = off == 0.0 ? this.way : -Math.signum(off);
      }
      double a = Math.toRadians(here + this.way * (side > 60.0 ? 0.95 : 0.6)), r = Mth.lerp(0.1, this.radius(), GateE1Light.LANE_FROM);
      this.at(Math.sin(a) * r, Mth.lerp(0.15, this.stage.y(this.getY()), AFLOAT + 0.15 * Math.sin(this.tickCount * 0.08)), Math.cos(a) * r);
      this.face(this.getX() + Math.cos(a) * this.way * 4.0, this.getZ() - Math.sin(a) * this.way * 4.0, 9.0F);
      if (this.tickCount % 24 == 0) {
         this.sound(SoundEvents.BOAT_PADDLE_WATER, 0.9F, 0.7F);
      }
      if (this.gap <= 0 && side > 12.0 && side < 40.0 && Math.abs(hunter.getY() - this.stage.middle.getY()) < 2.0 && !this.another() && this.free(yaw(hunter.getX() - this.getX(), hunter.getZ() - this.getZ()))) {
         this.met.clear();
         this.act(RAM);
      }
   }

   /** One boat at a time comes across. */
   private boolean another() {
      for (FloorMob mob : this.stage.group(this.group())) {
         if (mob != this && mob.act() == RAM && mob instanceof GateE1Rower) {
            return true;
         }
      }
      return false;
   }

   /** Nothing taller than the rail stands in the lane. */
   private boolean free(float yaw) {
      double a = Math.toRadians(yaw), dx = -Math.sin(a), dz = Math.cos(a), x = this.x(), z = this.z(), end = GateE1Light.lane(x, z, yaw);
      if (end < 8.0) {
         return false;
      }
      for (double s = 0.0; s <= end; s += 0.5) {
         for (int side = -1; side <= 1; side++) {
            BlockPos at = this.stage.middle.offset(Mth.floor(x + dx * s + dz * side * 1.1 + 0.5), 1, Mth.floor(z + dz * s - dx * side * 1.1 + 0.5));
            // the rail's candles stand no higher than this
            if (!this.level().getBlockState(at).getCollisionShape(this.level(), at).isEmpty() && !this.level().getBlockState(at).is(Blocks.CANDLE)) {
               return false;
            }
         }
      }
      return true;
   }

   @Override
   protected void parried(ServerPlayer player) {
      if (this.act() == RAM) {
         this.goes = 0.0;
      }
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case RAM -> this.ram(level, hunter);
         case OAR -> {
            this.ground++;
            this.shone += this.lit() ? 1 : 0;
            if (this.age < 9 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 6.0F);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.WOOD_PLACE, 1.2F, 0.5F);
            }
            if (this.age == STROKE) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.6F);
               this.swing(3.2, 150.0F, 0.8F);
            }
            if (this.age >= 28) {
               this.oarAt = this.ground + 30;
               this.act(AGROUND);
            }
         }
         case AGROUND -> {
            this.ground++;
            this.shone += this.lit() ? 1 : 0;
            double y = this.stage.y(this.getY());
            this.at(this.x(), y > 0.05 ? y - 0.05 : 0.0, this.z());
            if (hunter != null && this.ground > 24 && this.ground > this.oarAt && flat(this.getX(), this.getZ(), hunter) < 3.3) {
               this.act(OAR);
            } else if (this.ground > 50 && (this.shone > 50 && !this.lit() || this.ground > 260)) {
               this.from = this.position();
               this.sound(SoundEvents.BOAT_PADDLE_LAND, 1.4F, 0.6F);
               this.act(LEAVE);
            }
         }
         default -> {
            // off the stones, stern first, over the rail and out
            double t = GateE1Light.smooth(this.age / 34.0), r = Math.max(1.0, Math.hypot(this.stage.x(this.from.x), this.stage.z(this.from.z))), ux = this.stage.x(this.from.x) / r, uz = this.stage.z(this.from.z) / r;
            double out = r + (GateE1Light.LANE_FROM - r) * t;
            this.at(ux * out, 2.1 * Math.sin(Math.PI * Math.min(1.0, t * 1.1)) + AFLOAT * t, uz * out);
            if (this.age >= 34) {
               this.done(50 + this.random.nextInt(50));
            }
         }
      }
   }

   private void ram(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.BELL_BLOCK, 2.0F, 0.7F);
         this.gone = 0.0;
      }
      if (this.age < 9 && hunter != null) {
         float yaw = this.getYRot();
         this.face(hunter.getX(), hunter.getZ(), 40.0F);
         if (this.age > 3 && !this.free(this.getYRot())) {
            this.face(this.getX() - Math.sin(Math.toRadians(yaw)), this.getZ() + Math.cos(Math.toRadians(yaw)), 180.0F);
         }
      }
      if (this.age == 9) {
         this.goes = GateE1Light.lane(this.x(), this.z(), this.getYRot());
         this.from = this.position();
         this.sound(SoundEvents.BELL_BLOCK, 2.0F, 0.9F);
      }
      if (this.age <= WARNS) {
         return;
      }
      if (this.age == WARNS + 1) {
         this.sound(SoundEvents.RAVAGER_ATTACK, 1.4F, 0.6F);
      }
      this.gone = Math.min(this.goes, this.gone + FAST);
      double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a), x = this.stage.x(this.from.x) + dx * this.gone, z = this.stage.z(this.from.z) + dz * this.gone, r = Math.hypot(x, z);
      // over the rail, then with its keel on the stones
      double want = r > 23.6 ? 1.75 : 0.0, y = this.stage.y(this.getY());
      if (this.goes > 0.0) {
         this.at(x, r > 29.0 ? y : y + Math.clamp(want - y, -0.4, 0.75), z);
      }
      if (r < 24.0) {
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SPRUCE_PLANKS.defaultBlockState()), this.getX(), this.getY() + 0.1, this.getZ(), 5, 0.6, 0.05, 0.6, 0.05);
      }
      for (ServerPlayer one : this.hunters(6.0)) {
         double px = one.getX() - this.getX(), pz = one.getZ() - this.getZ(), on = px * dx + pz * dz;
         if (on > -1.2 && on < 2.6 && Math.abs(px * dz - pz * dx) <= GateE1Light.LANE && Math.abs(one.getY() - this.getY()) < 2.4 && this.met.add(one.getUUID())
            && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.2F))) {
            // to the side, out of the way of the keel
            double side = Math.signum(px * dz - pz * dx) * 2.0;
            Fight.throwBack(one, this.getX() - dz * side, this.getZ() + dx * side, 4.0, 0.4);
         }
      }
      if (this.gone >= this.goes) {
         this.sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 1.2F, 0.6F);
         this.ground = 0;
         this.shone = 0;
         this.oarAt = 0;
         if (this.radius() > 25.0) {
            // stopped on the rail itself: it slides down inside
            double k = 23.4 / this.radius();
            this.at(this.x() * k, 0.6, this.z() * k);
         }
         this.act(AGROUND);
      }
   }
}
