package com.sololeveling;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A Dipper (docs/gates/e4-wishing-well.md, section 4): a bucket on a rope that goes up into the dark. It swings at you, and it is let go over you. */
public final class GateE4Dipper extends FloorMob {
   public static final int SWING = FIRST, PLUNGE = FIRST + 1, LIES = FIRST + 2;
   /** Ticks: hauled back, the swing; up and over you, the ring still, let go; on its side. */
   public static final int HAULS = 18, SWEEPS = 16, SWING_ENDS = 48, OVER = 26, STILL = 14, FALLS = 5, LIES_END = 44;
   public static final double HANGS = 1.7, ABOVE = 8.0, RING = 1.7, HALF = 1.1, LONG = 9.0;
   private Vec3 from = Vec3.ZERO, along = Vec3.ZERO, to;
   private int side = 1;
   private final java.util.Set<Integer> met = new java.util.HashSet<>();

   public GateE4Dipper(EntityType<? extends GateE4Dipper> type, Level level) {
      super(type, level);
      this.setNoGravity(true);
      this.moveControl = new net.minecraft.world.entity.ai.control.FlyingMoveControl(this, 20, true);
   }

   @Override
   public String shape() {
      return "dipper";
   }

   @Override
   protected int waking() {
      return 20;
   }

   @Override
   protected double throwing() {
      return 3.0;
   }

   @Override
   public boolean isPushable() {
      return false;
   }

   @Override
   protected void woken(ServerLevel level) {
      this.side = this.getId() % 2 == 0 ? 1 : -1;
      this.sound(SoundEvents.LADDER_STEP, 1.6F, 0.6F);
      this.sound(SoundEvents.WOODEN_TRAPDOOR_OPEN, 1.0F, 0.8F);
   }

   private double floor(double x, double z) {
      int arr = this.stage instanceof GateStage gate ? gate.arrangement : 0;
      double at = GateE4Well.ground(arr, Math.round(this.stage.x(x)), Math.round(this.stage.z(z)));
      return this.stage.world(0, at, 0).y;
   }

   /** One tick towards this place, no faster than so much. True once there. */
   private boolean go(double x, double y, double z, double speed) {
      Vec3 way = new Vec3(x, y, z).subtract(this.position());
      double d = way.length();
      this.setDeltaMovement(d < speed ? way : way.scale(speed / d));
      return d < speed;
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      this.fallDistance = 0.0F;
      if (this.asleep()) {
         this.setDeltaMovement(Vec3.ZERO);
      } else if (this.act() == REEL || this.act() == WAKE) {
         this.setDeltaMovement(this.getDeltaMovement().scale(0.7));
      }
      if (!this.asleep() && this.tickCount % 9 == 0) {
         level.sendParticles(ParticleTypes.FALLING_WATER, this.getX(), this.getY() + 0.1, this.getZ(), 1, 0.25, 0.0, 0.25, 0.0);
      }
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      this.face(hunter.getX(), hunter.getZ(), 10.0F);
      double a = Math.atan2(this.getX() - hunter.getX(), this.getZ() - hunter.getZ()) + this.side * 0.35, r = 4.6;
      double x = hunter.getX() + Math.sin(a) * r, z = hunter.getZ() + Math.cos(a) * r, gx = this.stage.x(x), gz = this.stage.z(z), far = Math.hypot(gx, gz);
      if (far > 21.0) {
         x = this.stage.world(gx * 21.0 / far, 0, 0).x;
         z = this.stage.world(0, 0, gz * 21.0 / far).z;
         this.side = -this.side;
      }
      this.go(x, this.floor(x, z) + HANGS + 0.25 * Math.sin(this.tickCount * 0.12), z, 0.17);
      if (this.gap > 0) {
         return;
      }
      if (distance < 6.6) {
         this.act(this.random.nextInt(5) < 3 ? SWING : PLUNGE);
      } else if (distance < 14.0) {
         this.act(PLUNGE);
      }
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case SWING -> this.swings(level, hunter);
         case PLUNGE -> this.plunges(level, hunter);
         default -> {
            this.setDeltaMovement(Vec3.ZERO);
            if (this.age == 6 || this.age == 16) {
               this.sound(SoundEvents.WOOD_STEP, 1.2F, 0.7F);
            }
            if (this.age == LIES_END - 8) {
               this.sound(SoundEvents.LADDER_STEP, 1.4F, 0.6F);
            }
            if (this.age > LIES_END - 8) {
               this.setDeltaMovement(0.0, 0.2, 0.0);
            }
            if (this.age >= LIES_END) {
               this.done(26 + this.random.nextInt(20));
            }
         }
      }
   }

   private void swings(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.met.clear();
         this.sound(SoundEvents.LADDER_STEP, 1.6F, 0.5F);
      }
      if (this.age < HAULS - 5 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 16.0F);
      }
      if (this.age < HAULS) {
         Vec3 back = this.ahead(-1.0).subtract(this.position());
         this.setDeltaMovement(back.x * 0.07, 0.10, back.z * 0.07);
         return;
      }
      if (this.age == HAULS) {
         this.from = this.position();
         this.along = this.ahead(1.0).subtract(this.position());
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.5F);
      }
      double t = (this.age - HAULS + 1) / (double)SWEEPS;
      if (t <= 1.0) {
         // down one side of a bow and up the other
         double way = LONG * (0.5 - 0.5 * Math.cos(Math.PI * t)), x = this.from.x + this.along.x * way, z = this.from.z + this.along.z * way, foot = this.floor(this.from.x + this.along.x * LONG * 0.5, this.from.z + this.along.z * LONG * 0.5) + 0.35;
         double y = foot + (this.from.y - foot) * Math.pow(2.0 * way / LONG - 1.0, 2.0);
         this.setDeltaMovement(new Vec3(x, Math.max(y, this.floor(x, z) + 0.2), z).subtract(this.position()));
         for (ServerPlayer one : this.hunters(4.0)) {
            if (flat(this.getX(), this.getZ(), one) < HALF + 0.4 && one.getY() + 1.8 > this.getY() && one.getY() < this.getY() + 1.4 && this.met.add(one.getId())) {
               if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.0F))) {
                  Fight.throwBack(one, one.getX() - this.along.x, one.getZ() - this.along.z, 4.0, 0.4);
                  this.sound(SoundEvents.WOOD_BREAK, 1.2F, 0.7F);
               }
               if (this.act() != SWING) {
                  return;
               }
            }
         }
      } else {
         this.setDeltaMovement(this.getDeltaMovement().scale(0.75));
      }
      if (this.age >= SWING_ENDS) {
         this.done(24 + this.random.nextInt(20));
      }
   }

   private void plunges(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.to = null;
         this.sound(SoundEvents.LADDER_STEP, 1.8F, 0.8F);
         this.sound(SoundEvents.FISHING_BOBBER_RETRIEVE, 1.2F, 0.5F);
      }
      if (this.age <= OVER) {
         Vec3 at = hunter == null ? this.ahead(3.0) : hunter.position();
         double foot = this.floor(at.x, at.z);
         this.go(at.x, foot + ABOVE, at.z, 0.5);
         if (this.age == OVER) {
            // from now on the ring lies still
            this.to = new Vec3(this.getX(), this.floor(this.getX(), this.getZ()), this.getZ());
            this.stage.prop("ring", this.stage.x(this.to.x), this.stage.y(this.to.y), this.stage.z(this.to.z), 0, (int)Math.round(RING * 10) + (STILL + FALLS) * 1000).passing(STILL + FALLS);
            this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, 0.8F);
         }
         return;
      }
      if (this.to == null) {
         this.done(10);
         return;
      }
      int t = this.age - OVER - STILL;
      if (t < 0) {
         this.setDeltaMovement(Vec3.ZERO);
      } else if (t < FALLS) {
         this.setDeltaMovement(0.0, (this.to.y - this.getY()) / (FALLS - t), 0.0);
      } else {
         this.setDeltaMovement(Vec3.ZERO);
         this.setPos(this.to.x, this.to.y, this.to.z);
         this.sound(SoundEvents.WOOD_BREAK, 1.8F, 0.5F);
         this.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.0F, 0.9F);
         this.sound(SoundEvents.CHAIN_FALL, 1.4F, 1.0F);
         GateE4Fight.spray(level, this.getX(), this.getY(), this.getZ(), 40, 0.9, 0.25);
         level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.3, this.getZ(), 60, 0.8, 0.2, 0.8, 0.2);
         for (ServerPlayer one : this.hunters(6.0)) {
            if (flat(this.getX(), this.getZ(), one) <= RING + 0.3 && Math.abs(one.getY() - this.getY()) < 2.0 && this.burnt(one, 1.2F)) {
               Fight.throwBack(one, this.getX(), this.getZ(), 3.0, 0.35);
            }
         }
         this.act(LIES);
      }
   }

   @Override
   protected boolean canReel() {
      return super.canReel() && this.act() != PLUNGE;
   }

   @Override
   protected int dying() {
      return 26;
   }
}
