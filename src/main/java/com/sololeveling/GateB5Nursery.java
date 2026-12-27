package com.sololeveling;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** What nursed the moon and still will not let it go: the Woolgather, the Leadfoot, the Hushabye. */
public final class GateB5Nursery {
   /** The pull on those who live here: a quarter of the usual. */
   static final double PULL = 0.02;

   private GateB5Nursery() {
   }

   /** Throws a living thing in one long arc that comes down there after so many ticks, under its own weight. */
   static void leap(LivingEntity who, Vec3 to, int ticks) {
      double g = who.getAttributeValue(Attributes.GRAVITY), along = 0, up = 0, sunk = 0, v = 0, a = 1, b = 1;
      // the air keeps 0.91 of its way and 0.98 of its rise each tick
      for (int k = 0; k < ticks; k++) {
         along += a;
         up += b;
         sunk += v;
         a *= 0.91;
         b *= 0.98;
         v = (v - g) * 0.98;
      }
      Vec3 way = to.subtract(who.position());
      who.setDeltaMovement(way.x / along, Math.min(1.4, (way.y - sunk) / up), way.z / along);
      who.hasImpulse = true;
      who.fallDistance = 0.0F;
   }

   /** Whether there is ground to stand on there, and room. */
   static boolean ground(Level level, Vec3 at) {
      BlockPos p = BlockPos.containing(at);
      return !level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty() && level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty();
   }

   /** The top of the ground under a place, at most so far down; its own height if there is none. */
   static Vec3 down(Level level, Vec3 at, int most) {
      for (int k = 0; k <= most; k++) {
         BlockPos p = BlockPos.containing(at.x, at.y + 0.1 - k, at.z);
         if (!level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty()) {
            return new Vec3(at.x, p.getY(), at.z);
         }
      }
      return at;
   }

   /** What all three share: they look where they were turned, take turns, and lie open once parried. */
   public abstract static class Nursed extends FloorMob {
      public static final int OPEN = 40;
      private int open;
      protected boolean parried;

      Nursed(EntityType<? extends Nursed> type, Level level) {
         super(type, level);
      }

      @Override
      protected BodyRotationControl createBodyControl() {
         return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
               Nursed.this.yBodyRot = Nursed.this.getYRot();
               Nursed.this.yHeadRot = Nursed.this.getYRot();
            }
         };
      }

      protected boolean may() {
         GateB5Hour hour = GateB5Hour.of(this.stage);
         return this.gap <= 0 && (hour == null || hour.turn());
      }

      @Override
      protected void parried(ServerPlayer player) {
         super.parried(player);
         this.parried = true;
      }

      @Override
      public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
         return false;
      }

      protected void opened(int ticks) {
         this.parried = false;
         this.open = ticks;
         this.act(OPEN);
      }

      protected boolean standing(int act) {
         if (act != OPEN) {
            return false;
         }
         this.getNavigation().stop();
         if (this.age >= this.open) {
            this.done(14);
         }
         return true;
      }

      protected void turn(ServerPlayer hunter, float speed) {
         if (hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), speed);
         }
      }

      protected void glint(ServerLevel level, double up) {
         Vec3 at = this.ahead(0.9);
         Fx.shards(level, at.x, this.getY() + up, at.z, 5, 0.1, 0.12, GateB5Hour.WHITE);
         this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 0.9F, 1.8F);
      }

      /** Goes round a hunter at this distance, one way or the other. */
      protected void round(ServerPlayer hunter, double far, double speed) {
         if (this.tickCount % 12 == 0 || this.getNavigation().isDone()) {
            double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()) + (this.getId() % 2 == 0 ? 0.6 : -0.6);
            this.getNavigation().moveTo(hunter.getX() + Math.cos(a) * far, hunter.getY(), hunter.getZ() + Math.sin(a) * far, speed);
         }
      }
   }

   // ---------------------------------------------------------------- the Woolgather

   /** A sheep out of somebody's counting. It goes over things; that is what it was counted for. */
   public static final class Woolgather extends Nursed {
      public static final int BOUND = FIRST, BUTT = FIRST + 1;
      /** Ticks it gathers itself, and ticks it is in the air. */
      public static final int SINKS = 16, AIR = 26;
      private Vec3 land = Vec3.ZERO;
      private long bound;
      private boolean hit;

      public Woolgather(EntityType<? extends Woolgather> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "woolgather";
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.SHEEP_AMBIENT, 1.2F, 0.7F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gap <= 0) {
            if (distance > 2.5 && distance < 11 && level.getGameTime() > this.bound && this.onGround() && this.over(level, hunter) && this.may()) {
               this.bound = level.getGameTime() + 90;
               this.act(BOUND);
               return;
            }
            if (distance < 6.5 && Math.abs(hunter.getY() - this.getY()) < 1.6 && this.hasLineOfSight(hunter) && this.may()) {
               this.act(BUTT);
               return;
            }
         }
         if (distance < 7) {
            this.round(hunter, 6, 1.0);
         } else {
            this.stalk(hunter, 5.5, 1.0);
         }
      }

      /** Picks where it will come down: a little past the hunter, or on them if there is no ground behind. */
      private boolean over(ServerLevel level, ServerPlayer hunter) {
         Vec3 at = down(level, hunter.position(), 6), way = at.subtract(this.position()).multiply(1, 0, 1).normalize().scale(1.4);
         for (Vec3 one : new Vec3[] {at.add(way), at}) {
            if (ground(level, one) && Math.abs(one.y - this.getY()) < 7) {
               this.land = one;
               return true;
            }
         }
         return false;
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         if (this.age == 1) {
            this.parried = this.hit = false;
         }
         ServerPlayer hunter = this.nearest();
         if (act == BOUND) {
            if (this.age == 1) {
               if (this.land == Vec3.ZERO) {
                  this.land = this.ahead(5);
               }
               this.sound(SoundEvents.WOOL_PLACE, 1.4F, 0.6F);
               this.mark(this.land.x, this.land.y, this.land.z, 1.35, SINKS + AIR, 0.9F, GateB5Hour.CORAL, () -> this.sound(SoundEvents.WOOL_FALL, 2.0F, 0.6F));
            }
            if (this.age < SINKS) {
               this.face(this.land.x, this.land.z, 20);
            }
            if (this.age == SINKS) {
               leap(this, this.land, AIR);
               this.sound(SoundEvents.SHEEP_AMBIENT, 1.4F, 1.3F);
               level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 8, 0.4, 0.1, 0.4, 0.02);
            }
            if (this.age >= SINKS + AIR + 24) {
               this.done(26);
            }
         } else if (act == BUTT) {
            if (this.age < 11) {
               this.turn(hunter, 18);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.SHEEP_STEP, 1.6F, 0.6F);
            }
            if (this.age == 6 || this.age == 10) {
               GateB5Hour.lane(level, this.position(), this.getYRot(), 7, 0.7);
            }
            if (this.age == 11) {
               this.glint(level, 1.0);
            }
            if (this.age >= 14 && this.age < 25 && !this.hit) {
               Vec3 to = this.ahead(1).subtract(this.position());
               if (ground(level, this.position().add(to.scale(1.2))) || !this.onGround()) {
                  this.setDeltaMovement(to.x * 0.62, this.getDeltaMovement().y, to.z * 0.62);
               }
               for (ServerPlayer one : this.hunters(4)) {
                  if (flat(this.getX(), this.getZ(), one) < 1.7 && Math.abs(one.getY() - this.getY()) < 1.5 && this.off(one) < 80) {
                     this.hit = true;
                     this.sound(SoundEvents.GOAT_RAM_IMPACT, 1.2F, 0.8F);
                     if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.0F))) {
                        Fight.throwBack(one, this.getX(), this.getZ(), 2.6, 0.25);
                     }
                  }
               }
            }
            if (this.parried) {
               this.opened(32);
            } else if (this.age >= 40) {
               this.done(24);
            }
         } else {
            this.done(10);
         }
      }
   }

   // ---------------------------------------------------------------- the Leadfoot

   /** Sewn from sacking, in boots of lead: the one thing here that stays down. */
   public static final class Leadfoot extends Nursed {
      public static final int STOMP = FIRST, LINE = FIRST + 1;
      /** How far his plummet flies. */
      public static final double FAR = 10;
      private long line;

      public Leadfoot(EntityType<? extends Leadfoot> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "leadfoot";
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.CHAIN_STEP, 1.6F, 0.6F);
      }

      @Override
      protected void playStepSound(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
         this.playSound(SoundEvents.NETHERITE_BLOCK_STEP, 0.8F, 0.6F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (distance < 3.6 && this.may()) {
            this.act(STOMP);
         } else if (distance > 3 && distance < FAR && level.getGameTime() > this.line && this.hasLineOfSight(hunter) && this.may()) {
            this.line = level.getGameTime() + 110;
            this.act(LINE);
         } else {
            this.stalk(hunter, 2.6, 1.0);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         if (this.age == 1) {
            this.parried = false;
         }
         ServerPlayer hunter = this.nearest();
         if (act == STOMP) {
            if (this.age < 12) {
               this.turn(hunter, 10);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.5F);
            }
            if (this.age % 4 == 0 && this.age < 22) {
               circle(level, this.getX(), this.getY() + 0.15, this.getZ(), 4.0, GateB5Hour.CORAL, 32);
            }
            if (this.age == 22) {
               this.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.6F, 0.7F);
               Fx.ring(level, this.getX(), this.getY() + 0.2, this.getZ(), GateB5Hour.CORAL);
            }
            if (this.age >= 22 && this.age <= 30) {
               // it runs out along the ground, and only there
               double r = 0.5 * (this.age - 21), before = r - 0.6;
               for (int i = 0; i < 14; i++) {
                  double a = Math.PI * i / 7 + this.age;
                  level.sendParticles(ParticleTypes.POOF, this.getX() + Math.cos(a) * r, this.getY() + 0.1, this.getZ() + Math.sin(a) * r, 1, 0, 0, 0, 0.01);
               }
               for (ServerPlayer one : this.hunters(7)) {
                  double d = flat(this.getX(), this.getZ(), one);
                  if (d >= before && d < r + 0.35 && one.getY() < this.getY() + 0.7 && one.getY() > this.getY() - 1.5 && Fight.hurt(one, Fight.area(this), this.power(1.1F))) {
                     Fight.throwBack(one, this.getX(), this.getZ(), 3.5, 0.3);
                  }
               }
            }
            if (this.age >= 56) {
               this.done(26);
            }
         } else if (act == LINE) {
            if (this.age < 17) {
               this.turn(hunter, 14);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.FISHING_BOBBER_RETRIEVE, 1.4F, 0.5F);
            }
            if (this.age == 9 || this.age == 13 || this.age == 17) {
               GateB5Hour.lane(level, this.position().add(0, 0.8, 0), this.getYRot(), FAR, 0.5);
            }
            if (this.age == 17) {
               this.glint(level, 1.5);
            }
            if (this.age == 22) {
               this.sound(SoundEvents.FISHING_BOBBER_THROW, 1.8F, 0.5F);
               this.cast(level);
            }
            if (this.parried) {
               this.opened(36);
            } else if (this.age >= 54) {
               this.done(28);
            }
         } else {
            this.done(10);
         }
      }

      private void cast(ServerLevel level) {
         double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a), best = FAR;
         Vec3 from = this.position().add(0, 1.2, 0);
         var wall = level.clip(new net.minecraft.world.level.ClipContext(from, from.add(dx * FAR, 0, dz * FAR), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this));
         best = Math.min(best, wall.getLocation().distanceTo(from));
         ServerPlayer first = null;
         for (ServerPlayer one : this.hunters(FAR + 3)) {
            double px = one.getX() - this.getX(), pz = one.getZ() - this.getZ(), along = px * dx + pz * dz, across = Math.abs(px * dz - pz * dx);
            if (along > 0 && along < best && across < 0.8 && Math.abs(one.getY() - this.getY()) < 1.9) {
               best = along;
               first = one;
            }
         }
         if (first != null && Fight.hurt(first, this.damageSources().mobAttack(this), this.power(0.6F)) && !this.parried) {
            GateB5Hour hour = GateB5Hour.of(this.stage);
            if (hour != null) {
               hour.heavy(first, 80);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Hushabye

   /** It hung over the crib and turned and sang. It still turns. */
   public static final class Hushabye extends Nursed {
      public static final int STARS = FIRST, DROP = FIRST + 1;
      /** Ticks until it lets go of the air, and until it lies there. */
      public static final int HANGS = 22, LANDS = 32;
      private Vec3 land = Vec3.ZERO;
      private long drop;

      public Hushabye(EntityType<? extends Hushabye> type, Level level) {
         super(type, level);
         this.setNoGravity(true);
      }

      @Override
      public String shape() {
         return "hushabye";
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.6F, 1.2F);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.setNoGravity(true);
         this.fallDistance = 0.0F;
         int act = this.act();
         if (act == REEL || act == OPEN) {
            // it sinks to where one can get at it
            this.steer(down(level, this.position(), 8).add(0, 0.6, 0), 0.12);
         } else if (act == SLEEP || act == WAKE) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.8));
         }
         if (act != SLEEP && this.tickCount % 24 == 0) {
            float[] tune = {1.0F, 1.26F, 1.5F, 1.26F, 1.12F, 0.94F};
            this.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 0.5F, tune[this.tickCount / 24 % tune.length]);
         }
      }

      private void steer(Vec3 to, double speed) {
         Vec3 way = to.subtract(this.position());
         double l = way.length();
         this.setDeltaMovement(this.getDeltaMovement().scale(0.8).add(l < 0.05 ? Vec3.ZERO : way.scale(Math.min(1, l) / l * speed * 0.4)));
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         Vec3 foot = down(level, hunter.position(), 6);
         if (this.gap <= 0) {
            if (distance < 4.5 && level.getGameTime() > this.drop && this.may()) {
               this.drop = level.getGameTime() + 170;
               this.act(DROP);
               return;
            }
            if (distance < 14 && this.hasLineOfSight(hunter) && this.may()) {
               this.act(STARS);
               return;
            }
         }
         // round and round, five over their heads; nearer when it has a mind to drop
         double a = this.tickCount * 0.018 + this.getId(), r = level.getGameTime() > this.drop ? 1.5 : 6;
         this.steer(new Vec3(hunter.getX() + Math.cos(a) * r, foot.y + 4.6 + 0.4 * Math.sin(this.tickCount * 0.07), hunter.getZ() + Math.sin(a) * r), 0.34);
         this.turn(hunter, 10);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         ServerPlayer hunter = this.nearest();
         if (act == STARS) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.85));
            this.turn(hunter, 10);
            if (hunter != null && (this.age == 6 || this.age == 16 || this.age == 26)) {
               Vec3 going = hunter.getKnownMovement(), at = down(level, hunter.position().add(Math.clamp(going.x * 10, -3, 3), 0, Math.clamp(going.z * 10, -3, 3)), 6);
               this.sound(SoundEvents.NOTE_BLOCK_BELL.value(), 1.4F, this.age == 6 ? 1.0F : this.age == 16 ? 1.26F : 1.5F);
               this.mark(at.x, at.y, at.z, 1.1, 24, 0.7F, GateB5Hour.CORAL, () -> {
                  for (int k = 1; k < 8; k++) {
                     level.sendParticles(ParticleTypes.END_ROD, at.x, at.y + k * 0.7, at.z, 1, 0.05, 0.1, 0.05, 0);
                  }
                  this.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, 1.4F, 1.4F);
               });
            }
            if (this.age >= 58) {
               this.done(40);
            }
         } else if (act == DROP) {
            if (this.age == 1) {
               Vec3 at = hunter == null ? this.position() : hunter.position();
               this.land = down(level, at, 8);
               this.sound(SoundEvents.CHAIN_BREAK, 1.6F, 1.4F);
               this.mark(this.land.x, this.land.y, this.land.z, 1.7, LANDS, 1.3F, GateB5Hour.CORAL, () -> {
                  this.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 2.0F, 0.5F);
                  this.sound(SoundEvents.SCAFFOLDING_BREAK, 2.0F, 0.6F);
               });
            }
            if (this.age < HANGS) {
               this.steer(this.land.add(0, 6, 0), 0.7);
            } else if (this.age < LANDS + 6) {
               Vec3 way = this.land.subtract(this.position());
               this.setDeltaMovement(way.x * 0.3, Math.max(way.y, -0.85), way.z * 0.3);
            } else {
               // its strings are in a tangle
               this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
            }
            if (this.age >= LANDS + 50) {
               this.done(40);
            }
         } else {
            this.done(10);
         }
      }
   }
}
