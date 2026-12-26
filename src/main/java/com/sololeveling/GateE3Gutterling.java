package com.sololeveling;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** A Gutterling (docs/gates/e3-tollbridge.md, section 6): a rain spout with wings. It goes from post to post, pushes across the bridge, and comes down on hunters nose first. */
public final class GateE3Gutterling extends FloorMob {
   public static final int BUFFET = FIRST, POUNCE = FIRST + 1, HOP = FIRST + 2;
   /** Ticks: the beat of its wings, and all of that; until it leaps, how long it flies, how long it is stuck; from post to post. */
   public static final int BEATS = 20, BUFFET_ENDS = 40, LEAPS = 20, FLIES = 11, STUCK = 46, HOPS = 16;
   public static final double CONE = 8.0, HALF = 35.0, RING = 1.6;
   private Vec3 from, to;
   private int beats;
   /** The post it sits on or flies to: x and z of the gate. */
   private double perchX, perchZ;

   public GateE3Gutterling(EntityType<? extends GateE3Gutterling> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "gutterling";
   }

   @Override
   protected int waking() {
      return 24;
   }

   @Override
   public boolean isPushable() {
      return false;
   }

   @Override
   protected double throwing() {
      return 2.0;
   }

   @Override
   protected void woken(ServerLevel level) {
      this.perchX = this.stage.x(this.getX());
      this.perchZ = this.stage.z(this.getZ());
      this.sound(SoundEvents.DRIPSTONE_BLOCK_BREAK, 1.4F, 0.6F);
      level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.8, this.getZ(), 24, 0.4, 0.4, 0.4, 0.1);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.tickCount % 28 == this.getId() % 28 && this.act() != POUNCE) {
         Vec3 at = this.ahead(1.0);
         level.sendParticles(ParticleTypes.FALLING_WATER, at.x, at.y + 1.1, at.z, 1, 0.02, 0.0, 0.02, 0.0);
      }
      if (this.noPhysics && this.act() != POUNCE && this.act() != HOP) {
         this.noPhysics = false;
         this.setNoGravity(false);
      }
   }

   private boolean perched() {
      return this.stage.y(this.getY()) > 1.7 && Math.hypot(this.stage.x(this.getX()) - this.perchX, this.stage.z(this.getZ()) - this.perchZ) < 0.6;
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      this.face(hunter.getX(), hunter.getZ(), 10.0F);
      if (!this.perched() || distance > 13.0 && this.gap <= 0) {
         this.hop(hunter);
         return;
      }
      if (this.gap > 0) {
         return;
      }
      boolean low = Math.abs(this.stage.y(hunter.getY())) < 1.6;
      if (low && this.beats < 1 && distance < CONE - 0.6) {
         GateE3Fight.warn(this, hunter);
         this.beats++;
         this.act(BUFFET);
      } else if (low && this.stands(this.stage.x(hunter.getX()), this.stage.z(hunter.getZ()))) {
         this.beats = this.random.nextInt(2);
         this.act(POUNCE);
      } else {
         this.hop(hunter);
      }
   }

   /** Stone under this place, and no wall: here it may come down. */
   private boolean stands(double x, double z) {
      return GateE3Bridge.inside(x, z) > 0.75 && !GateE3Bridge.hole(this.stage instanceof GateStage gate ? gate.arrangement : 0, (int)Math.round(x), (int)Math.round(z));
   }

   /** To the free post that suits it best: near the hunter, but not beside them. */
   private void hop(ServerPlayer hunter) {
      double hx = this.stage.x(hunter.getX()), hz = this.stage.z(hunter.getZ()), best = 1.0E9, bx = 0, bz = 0;
      for (int s = -1; s <= 1; s += 2) {
         for (int z : GateE3Bridge.POSTS) {
            double x = s * 6.0, d = Math.abs(Math.hypot(x - hx, z - hz) - 5.5) + this.random.nextDouble() * 2.0;
            if (x == this.perchX && z == this.perchZ && this.perched() || this.taken(x, z)) {
               continue;
            }
            if (d < best) {
               best = d;
               bx = x;
               bz = z;
            }
         }
      }
      if (best < 1.0E8) {
         this.perchX = bx;
         this.perchZ = bz;
         this.from = this.position();
         this.to = this.stage.world(bx, 2.0, bz);
         this.act(HOP);
      }
   }

   private boolean taken(double x, double z) {
      for (FloorMob mob : this.stage.group(this.group())) {
         if (mob != this && mob instanceof GateE3Gutterling one) {
            double px = one.asleep() ? this.stage.x(one.getX()) : one.perchX, pz = one.asleep() ? this.stage.z(one.getZ()) : one.perchZ;
            if (Math.hypot(px - x, pz - z) < 1.0) {
               return true;
            }
         }
      }
      return false;
   }

   /** One tick of a leap that takes so many, this high over the straight line. */
   private void leap(int t, int all, double high) {
      this.noPhysics = true;
      this.setNoGravity(true);
      this.setDeltaMovement(Vec3.ZERO);
      double f = Math.min(1.0, t / (double)all);
      this.setPos(this.from.x + (this.to.x - this.from.x) * f, this.from.y + (this.to.y - this.from.y) * f + high * 4.0 * f * (1.0 - f), this.from.z + (this.to.z - this.from.z) * f);
      this.fallDistance = 0.0F;
      if (f >= 1.0) {
         this.noPhysics = false;
         this.setNoGravity(false);
      }
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case BUFFET -> {
            if (this.age == 1) {
               this.sound(SoundEvents.DRIPSTONE_BLOCK_STEP, 1.4F, 0.6F);
            }
            if (this.age < BEATS - 7 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 12.0F);
            }
            if (this.age == BEATS) {
               this.sound(SoundEvents.ENDER_DRAGON_FLAP, 1.6F, 1.1F);
               this.sound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 1.0F, 0.8F);
               for (int i = 0; i < 16; i++) {
                  double a = Math.toRadians(this.getYRot() + (this.random.nextDouble() * 2 - 1) * HALF), r = 1.0 + this.random.nextDouble() * (CONE - 1.5);
                  level.sendParticles(i % 3 == 0 ? ParticleTypes.CLOUD : ParticleTypes.SPLASH, this.getX() - Math.sin(a) * r, this.stage.middle.getY() + 0.5 + this.random.nextDouble(), this.getZ() + Math.cos(a) * r, 0, -Math.sin(a), 0.05, Math.cos(a), 0.5);
               }
               for (ServerPlayer one : this.hunters(CONE + 3.0)) {
                  if (flat(this.getX(), this.getZ(), one) <= CONE + 0.2 && this.off(one) <= HALF + 3.0F && this.stage.y(one.getY()) < 2.6 && this.burnt(one, 0.3F)) {
                     GateE3Fight.push(this, one, this.getX(), this.getZ(), 6.0);
                  }
               }
            }
            if (this.age >= BUFFET_ENDS) {
               this.done(30 + this.random.nextInt(20));
            }
         }
         case POUNCE -> this.pounce(level, hunter);
         default -> {
            if (this.from == null) {
               this.done(0);
               return;
            }
            if (this.age == 1) {
               this.sound(SoundEvents.PHANTOM_FLAP, 1.2F, 0.8F);
            }
            this.face(this.to.x, this.to.z, 30.0F);
            this.leap(this.age, HOPS, 1.7);
            if (this.age >= HOPS) {
               this.sound(SoundEvents.DRIPSTONE_BLOCK_PLACE, 1.0F, 0.7F);
               this.done(22 + this.random.nextInt(18));
            }
         }
      }
   }

   private void pounce(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.to = null;
         this.sound(SoundEvents.DRIPSTONE_BLOCK_HIT, 1.6F, 0.5F);
      }
      if (this.age == 5) {
         // the ring lies still from now on
         Vec3 at = hunter == null ? this.ahead(3.0) : hunter.position();
         double x = this.stage.x(at.x), z = this.stage.z(at.z);
         if (!this.stands(x, z)) {
            this.done(10);
            return;
         }
         this.from = this.position();
         this.to = this.stage.world(x, 0.0, z);
         this.stage.prop("spot", x, 0, z, 0, 0).passing(LEAPS + FLIES - 5);
      }
      if (this.to == null) {
         return;
      }
      this.face(this.to.x, this.to.z, this.age < LEAPS ? 20.0F : 6.0F);
      if (this.age == LEAPS) {
         this.sound(SoundEvents.PHANTOM_SWOOP, 1.4F, 0.7F);
      }
      int t = this.age - LEAPS;
      if (t > 0 && t <= FLIES) {
         this.leap(t, FLIES, 2.4);
      }
      if (t == FLIES) {
         this.sound(SoundEvents.DEEPSLATE_BREAK, 1.8F, 0.6F);
         this.sound(SoundEvents.PLAYER_SPLASH, 1.0F, 1.0F);
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE_BRICKS.defaultBlockState()), this.getX(), this.getY() + 0.1, this.getZ(), 40, 0.7, 0.1, 0.7, 0.2);
         for (ServerPlayer one : this.hunters(5.0)) {
            if (flat(this.getX(), this.getZ(), one) <= RING + 0.3 && Math.abs(one.getY() - this.getY()) < 1.8 && this.burnt(one, 0.9F)) {
               GateE3Fight.push(this, one, this.getX(), this.getZ(), 3.0);
            }
         }
      }
      if (t >= FLIES + STUCK) {
         this.sound(SoundEvents.DRIPSTONE_BLOCK_BREAK, 1.0F, 0.9F);
         this.gap = 0;
         if (hunter != null) {
            this.hop(hunter);
         } else {
            this.done(0);
         }
      }
   }

   @Override
   protected boolean canReel() {
      // in the air it goes on to where it is going
      return super.canReel() && this.act() != HOP && !(this.act() == POUNCE && this.age > LEAPS);
   }

   @Override
   protected int dying() {
      return 26;
   }
}
