package com.sololeveling;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** He said the feast should go on. Lord of Thornkeep where the pack's Colossus is not there to be it. */
public final class GateB4Seneschal extends GateLord {
   public static final int CARVE = FIRST, SLICE = FIRST + 1, COVER = FIRST + 2, SERVE = FIRST + 3, WAX = FIRST + 4, TOAST = FIRST + 5, OPEN = 40;
   private boolean parried;
   private int open, last;
   private long toast, wax, cover;
   private Vec3 dish = Vec3.ZERO;

   public GateB4Seneschal(EntityType<? extends GateB4Seneschal> type, Level level) {
      super(type, level, BossEvent.BossBarColor.PINK);
   }

   @Override
   public String shape() {
      return "seneschal";
   }

   @Override
   public float scale() {
      return 1.3F;
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            GateB4Seneschal.this.yBodyRot = GateB4Seneschal.this.getYRot();
            GateB4Seneschal.this.yHeadRot = GateB4Seneschal.this.getYRot();
         }
      };
   }

   @Override
   protected double throwing() {
      return 5.0;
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

   /** A candelabrum has come down on him: wax burns. */
   void caught(float share) {
      if (this.act() == TURN || this.act() == WAKE || !this.isAlive()) {
         return;
      }
      this.roomHurt(this.getMaxHealth() * share);
      if (this.isAlive() && this.act() != TURN) {
         this.sound(SoundEvents.BLAZE_HURT, 2.0F, 0.5F);
         this.opened(60);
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
         if (now > this.toast && distance > 6) {
            this.toast = now + 480;
            this.act(TOAST);
            return;
         }
         if (now > this.wax && distance < 13) {
            this.wax = now + 300;
            this.act(WAX);
            return;
         }
         if (distance > 6.5 && distance < 18) {
            if (now > this.cover) {
               this.cover = now + 220;
               this.act(COVER);
               return;
            }
            if (this.last != SERVE) {
               this.last = SERVE;
               this.act(SERVE);
               return;
            }
         }
         if (distance < 6.2) {
            this.last = this.last == CARVE ? SLICE : CARVE;
            this.act(this.last);
            return;
         }
      }
      this.stalk(hunter, this.gap > 14 ? 5.8 : 3.8, 1.0);
   }

   private void turn(ServerPlayer hunter, float speed) {
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), speed);
      }
   }

   private void glint(ServerLevel level, double up) {
      Vec3 at = this.ahead(1.6);
      Fx.shards(level, at.x, this.getY() + up, at.z, 8, 0.15, 0.15, GateB4Feast.WHITE);
      this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 1.4F, 1.5F);
   }

   private void strip(double yaw, double length, double half, float power) {
      double a = Math.toRadians(yaw), dx = -Math.sin(a), dz = Math.cos(a);
      for (ServerPlayer one : this.hunters(length + 3)) {
         double px = one.getX() - this.getX(), pz = one.getZ() - this.getZ(), along = px * dx + pz * dz, across = Math.abs(px * dz - pz * dx);
         if (along > 0 && along < length && across < half && Math.abs(one.getY() - this.getY()) < 3 && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(power))) {
            Fight.throwBack(one, this.getX(), this.getZ(), 3, 0.3);
         }
      }
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      if (this.age == 1) {
         this.parried = false;
      }
      switch (act) {
         case OPEN -> {
            this.getNavigation().stop();
            if (this.age >= this.open) {
               this.done(12);
            }
         }
         case CARVE -> {
            // the long knife, straight down
            if (this.age < 15) {
               this.turn(hunter, 11);
            }
            if (this.age == 13 || this.age == 17) {
               GateB4Feast.lane(level, this.position(), this.getYRot(), 7, 1.1);
            }
            if (this.age == 15) {
               this.glint(level, 5);
            }
            if (this.age == 22) {
               this.sound(SoundEvents.PLAYER_ATTACK_STRONG, 2.0F, 0.5F);
               this.sound(SoundEvents.ANVIL_PLACE, 1.4F, 1.2F);
               this.strip(this.getYRot(), 7.2, 1.4, 1.3F);
            }
            this.end(56, 24, 44);
         }
         case SLICE -> {
            if (this.age < 16) {
               this.turn(hunter, 10);
            }
            if (this.age == 15 || this.age == 35 && this.phase() > 1) {
               this.glint(level, 2.6);
            }
            if (this.age == 22 || this.age == 42 && this.phase() > 1) {
               this.lunge(0.4, 0);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.5F);
               Vec3 at = this.ahead(2.8);
               Fx.slash(level, at.x, this.getY() + 1.4, at.z, 2, 0.4, GateB4Feast.HIP);
               this.swing(5.8, 200, 1.0F);
            }
            this.end(this.phase() > 1 ? 72 : 54, 26, 44);
         }
         case COVER -> {
            // the lid of the great dish comes down where somebody stands
            this.turn(hunter, 6);
            if (this.age == 1) {
               this.dish = hunter != null ? hunter.position() : this.ahead(8);
               this.mark(this.dish.x, this.dish.y, this.dish.z, 3.0, 32, 1.2F, GateB4Feast.HIP, () -> {
                  this.sound(SoundEvents.BELL_BLOCK, 3.0F, 0.5F);
                  Fx.ring(level, this.dish.x, this.dish.y + 0.3, this.dish.z, GateB4Feast.WHITE);
                  if (this.stage instanceof GateStage gate) {
                     gate.prop("dish", gate.x(this.dish.x), 0, gate.z(this.dish.z), 0, 1).passing(30);
                  }
               });
            }
            if (this.age == 14) {
               this.sound(SoundEvents.TRIDENT_THROW.value(), 1.8F, 0.5F);
            }
            if (this.age >= 56) {
               this.done(24);
            }
         }
         case SERVE -> {
            // plates, three ways at once; five in his second phase
            if (this.age < 14) {
               this.turn(hunter, 12);
            }
            int side = this.phase() > 1 ? 2 : 1;
            if (this.age == 12 || this.age == 18) {
               for (int i = -side; i <= side; i++) {
                  GateB4Feast.lane(level, this.position(), this.getYRot() + i * 24, 14, 0.7);
               }
            }
            if (this.age == 24) {
               this.sound(SoundEvents.GLASS_BREAK, 1.8F, 0.6F);
               for (int i = -side; i <= side; i++) {
                  double yaw = this.getYRot() + i * 24, a = Math.toRadians(yaw), dx = -Math.sin(a), dz = Math.cos(a);
                  this.strip(yaw, 14, 0.95, 0.9F);
                  for (double t = 1; t < 14; t += 0.7) {
                     level.sendParticles(ParticleTypes.CRIT, this.getX() + dx * t, this.getY() + 1.1, this.getZ() + dz * t, 2, 0.1, 0.05, 0.1, 0);
                  }
               }
            }
            if (this.age >= 54) {
               this.done(24);
            }
         }
         case WAX -> {
            // all seven candles run over
            this.getNavigation().stop();
            if (this.age == 6 || this.age == 16 || this.age == 26) {
               this.sound(SoundEvents.LAVA_POP, 2.0F, 0.6F);
               int n = this.phase() > 1 ? 6 : 4;
               for (int i = 0; i < n; i++) {
                  double a = i * Math.PI * 2 / n + this.age * 0.35, d = 3.4 + (this.age - 6) * 0.26, x = this.getX() + Math.cos(a) * d, z = this.getZ() + Math.sin(a) * d;
                  this.mark(x, this.getY(), z, 1.7, 26, 0.7F, GateB4Feast.HIP, () -> level.sendParticles(ParticleTypes.FLAME, x, this.getY() + 0.3, z, 14, 0.7, 0.2, 0.7, 0.03));
               }
            }
            if (this.age >= 60) {
               this.done(26);
            }
         }
         case TOAST -> {
            this.turn(hunter, 5);
            if (this.age == 16 || this.age == 26 || this.age == 36) {
               this.sound(SoundEvents.BELL_BLOCK, 3.0F, 1.2F);
            }
            if (this.age == 36) {
               GateB4Feast feast = GateB4Feast.of(this.stage);
               if (feast != null) {
                  feast.hurry();
               }
            }
            if (this.age >= 56) {
               this.done(18);
            }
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
         this.sound(SoundEvents.CANDLE_EXTINGUISH, 3.0F, 0.5F);
      }
      if (this.age == 26) {
         this.sound(SoundEvents.FIRECHARGE_USE, 3.0F, 0.5F);
         Fx.ring(level, this.getX(), this.getY() + 0.4, this.getZ(), GateB4Feast.HIP);
         level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 5.6, this.getZ(), 60, 1.0, 0.4, 1.0, 0.06);
         for (ServerPlayer one : this.hunters(6)) {
            Fight.throwBack(one, this.getX(), this.getZ(), 4, 0.35);
         }
      }
   }
}
