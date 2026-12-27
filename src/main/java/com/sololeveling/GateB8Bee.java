package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Where the pack's Basalt Wyvern is not there: a bee, six blocks of basalt and glowing glass, faithful to the only flower left. */
public final class GateB8Bee extends GateLord {
   public static final int STING = FIRST, SWIPE = FIRST + 1, DROP = FIRST + 2, FAN = FIRST + 3, POLLEN = FIRST + 4, CHARGE = FIRST + 5, OPEN = 40;
   private boolean parried;
   private int open, last;
   private long drop, fan, pollen, charge;
   private Vec3 land = Vec3.ZERO;
   private final Set<ServerPlayer> run = new HashSet<>();

   public GateB8Bee(EntityType<? extends GateB8Bee> type, Level level) {
      super(type, level, BossEvent.BossBarColor.RED);
   }

   @Override
   public String shape() {
      return "bee";
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            GateB8Bee.this.yBodyRot = GateB8Bee.this.getYRot();
            GateB8Bee.this.yHeadRot = GateB8Bee.this.getYRot();
         }
      };
   }

   @Override
   protected double throwing() {
      return 5.0;
   }

   @Override
   public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
      return false;
   }

   @Override
   protected void parried(ServerPlayer player) {
      super.parried(player);
      this.parried = true;
   }

   private void opened(int ticks) {
      this.parried = false;
      this.open = ticks;
      this.clearFloor();
      this.act(OPEN);
   }

   /** A petal has gone to pieces beside it. */
   void cut(float share) {
      if (this.act() == TURN || this.act() == WAKE || !this.isAlive()) {
         return;
      }
      this.roomHurt(this.getMaxHealth() * share);
      if (this.isAlive() && this.act() != TURN) {
         this.opened(54);
      }
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return super.hurt(source, !this.level().isClientSide && this.act() == OPEN && source.getEntity() instanceof ServerPlayer ? amount * 1.25F : amount);
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.gap <= 0) {
         long now = level.getGameTime();
         boolean flat = Math.abs(hunter.getY() - this.getY()) < 1.5;
         if (this.phase() >= 2 && now > this.charge && distance > 7 && distance < 18 && flat) {
            this.charge = now + 230;
            this.act(CHARGE);
            return;
         }
         if (now > this.drop && distance > 4 && distance < 14 && flat && this.floor(hunter.position())) {
            this.drop = now + 260;
            this.land = hunter.position();
            this.act(DROP);
            return;
         }
         if (now > this.pollen && distance > 4) {
            this.pollen = now + 240;
            this.act(POLLEN);
            return;
         }
         if (now > this.fan && distance < 9) {
            this.fan = now + 320;
            this.act(FAN);
            return;
         }
         if (distance < 5.6) {
            this.last = this.last == STING || distance < 3.4 ? SWIPE : STING;
            this.act(this.last);
            return;
         }
      }
      this.stalk(hunter, this.gap > 14 ? 5.6 : 3.8, 1.0);
   }

   private boolean floor(Vec3 at) {
      BlockPos p = BlockPos.containing(at).below();
      return !this.level().getBlockState(p).getCollisionShape(this.level(), p).isEmpty();
   }

   private void turn(ServerPlayer hunter, float speed) {
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), speed);
      }
   }

   private void glint(ServerLevel level, double up) {
      Vec3 at = this.ahead(1.6);
      Fx.shards(level, at.x, this.getY() + up, at.z, 8, 0.2, 0.15, GateB8Bloom.WHITE);
      this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 1.6F, 1.4F);
   }

   private void along(double from, double far, double half, float power, double thrown, boolean once) {
      double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
      for (ServerPlayer one : this.hunters(far + 3)) {
         double px = one.getX() - this.getX(), pz = one.getZ() - this.getZ(), along = px * dx + pz * dz, across = Math.abs(px * dz - pz * dx);
         if (along > from && along < far && across < half + 0.3 && Math.abs(one.getY() - this.getY()) < 3 && (!once || this.run.add(one)) && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(power))) {
            Fight.throwBack(one, this.getX(), this.getZ(), thrown, 0.35);
         }
      }
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      if (this.age <= 1) {
         this.parried = false;
      }
      switch (act) {
         case OPEN -> {
            this.getNavigation().stop();
            if (this.age >= this.open) {
               this.done(12);
            }
         }
         case STING -> {
            // it bends double and brings the sting through under itself
            if (this.age < 15) {
               this.turn(hunter, 13);
            }
            if (this.age == 8 || this.age == 13) {
               GateB8Bloom.lane(level, this.position(), this.getYRot(), 6.4, 0.9);
            }
            if (this.age == 13) {
               this.glint(level, 1.4);
            }
            if (this.age == 20) {
               this.lunge(0.5, 0);
               this.sound(SoundEvents.BEE_STING, 2.4F, 0.4F);
               this.along(-0.5, 6.6, 0.9, 1.3F, 3, false);
            }
            this.end(54, 24, 46);
         }
         case SWIPE -> {
            if (this.age < 14) {
               this.turn(hunter, 11);
            }
            if (this.age == 11) {
               this.glint(level, 2.4);
            }
            if (this.age == 18 || this.age == 30) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, this.age == 18 ? 0.6F : 0.5F);
               this.swing(4.8, 170, 0.85F);
            }
            this.end(58, 24, 44);
         }
         case DROP -> {
            if (this.age == 1) {
               this.sound(SoundEvents.BEE_LOOP_AGGRESSIVE, 3.0F, 0.4F);
               this.mark(this.land.x, this.land.y, this.land.z, 4.2, 34, 1.5F, GateB8Bloom.BLUE, () -> {
                  this.sound(SoundEvents.GENERIC_EXPLODE.value(), 2.0F, 0.6F);
                  Fx.shards(level, this.land.x, this.land.y + 0.3, this.land.z, 40, 2.6, 0.4, 0x3A3046);
               });
            }
            if (this.age == 22) {
               // up it goes in its picture only; it is set down where the ring is
               this.teleportTo(this.land.x, this.land.y, this.land.z);
            }
            if (this.age >= 74) {
               this.done(22);
            }
         }
         case FAN -> {
            this.turn(hunter, this.age < 24 ? 9 : 2.2F);
            if (this.age == 1) {
               this.sound(SoundEvents.BEE_LOOP_AGGRESSIVE, 3.0F, 0.6F);
            }
            if (this.age < 24 && this.age % 7 == 0) {
               GateB8Bloom.lane(level, this.position(), this.getYRot() - 28, 9, 0.2);
               GateB8Bloom.lane(level, this.position(), this.getYRot() + 28, 9, 0.2);
            }
            if (this.age >= 26 && this.age < 52) {
               double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
               for (int i = 0; i < 7; i++) {
                  double w = (this.random.nextDouble() - 0.5) * 1.05;
                  level.sendParticles(ParticleTypes.FLAME, this.getX() + dx * 1.6, this.getY() + 1 + this.random.nextDouble() * 2, this.getZ() + dz * 1.6, 0, dx - dz * w, 0, dz + dx * w, 0.7);
               }
               if (this.age % 6 == 2) {
                  this.sound(SoundEvents.FIRECHARGE_USE, 1.4F, 0.5F);
                  for (ServerPlayer one : this.hunters(9.5)) {
                     if (this.off(one) < 32 && Math.abs(one.getY() - this.getY()) < 3) {
                        Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.3F));
                        Fight.throwBack(one, this.getX(), this.getZ(), 1.4, 0.12);
                     }
                  }
               }
            }
            if (this.age >= 72) {
               this.done(24);
            }
         }
         case POLLEN -> {
            this.turn(hunter, 7);
            if (this.age == 1) {
               this.sound(SoundEvents.BEE_POLLINATE, 3.0F, 0.4F);
            }
            if (this.age == 12 && hunter != null) {
               double a = Math.atan2(hunter.getZ() - this.getZ(), hunter.getX() - this.getX()), far = Math.max(4, flat(this.getX(), this.getZ(), hunter));
               for (int i = -2; i <= 2; i++) {
                  double r = far + (i % 2 == 0 ? 0 : 2);
                  Vec3 to = new Vec3(this.getX() + Math.cos(a + i * 0.36) * r, hunter.getY(), this.getZ() + Math.sin(a + i * 0.36) * r);
                  this.mark(to.x, to.y, to.z, 1.4, 30, 0.8F, GateB8Bloom.BLUE, () -> this.patch(to.x, to.y, to.z, 1.6, 70, false));
                  this.stage.after(10, () -> {
                     if (this.isAlive()) {
                        Fight.hurl(this, this.position().add(0, 4.2, 0), to, Blocks.SHROOMLIGHT.defaultBlockState(), 0.6F, 0.0F, 0.1);
                     }
                  });
               }
            }
            if (this.age >= 62) {
               this.done(22);
            }
         }
         case CHARGE -> {
            if (this.age == 1) {
               this.run.clear();
               this.sound(SoundEvents.BEE_LOOP_AGGRESSIVE, 3.0F, 0.8F);
            }
            if (this.age < 20) {
               this.turn(hunter, 12);
            }
            if (this.age == 12 || this.age == 18 || this.age == 24) {
               GateB8Bloom.lane(level, this.position(), this.getYRot(), 15, 1.6);
            }
            if (this.age >= 27 && this.age < 44) {
               Vec3 next = this.ahead(2.4);
               if (this.floor(next) || this.floor(next.add(0, -1, 0))) {
                  this.lunge(0.9, this.getDeltaMovement().y);
               } else {
                  this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
                  this.age = 44;
               }
               this.along(-1, 3.0, 1.6, 1.2F, 5, true);
            }
            this.end(76, 24, 46);
         }
         default -> this.done(10);
      }
   }

   private void end(int at, int gap, int open) {
      if (this.parried) {
         this.opened(open);
      } else if (this.age >= at) {
         this.done(gap);
      }
   }

   @Override
   protected void turning(ServerLevel level, int phase) {
      if (this.age == 1) {
         this.clearFloor();
         this.sound(SoundEvents.BEE_HURT, 4.0F, 0.3F);
      }
      if (this.age == 26) {
         this.sound(SoundEvents.BEE_LOOP_AGGRESSIVE, 5.0F, 0.4F);
         Fx.ring(level, this.getX(), this.getY() + 0.4, this.getZ(), GateB8Bloom.EMBER);
         for (ServerPlayer one : this.hunters(7)) {
            Fight.throwBack(one, this.getX(), this.getZ(), 4, 0.35);
         }
         GateB8Bloom all = GateB8Bloom.of(this.stage);
         if (all != null) {
            all.hurry();
         }
      }
   }
}
