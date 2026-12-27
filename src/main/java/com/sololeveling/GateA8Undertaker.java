package com.sololeveling;

import net.minecraft.core.particles.BlockParticleOption;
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

/** Who dug the grave and was never given the body: stands in where the pack's Ancient Remnant is not there. Seven blocks and a half. */
public final class GateA8Undertaker extends GateLord {
   public static final int CHARGE = FIRST, CLEAVE = FIRST + 1, SHOVEL = FIRST + 2, HEAP = FIRST + 3, OPEN = 40;
   /** Ticks the charge is warned of, and runs at most. */
   public static final int WARNED = 34, RUNS = 30;
   private final java.util.Set<ServerPlayer> hit = new java.util.HashSet<>();
   private boolean parried;
   private int open, last;
   private long charge, heap;

   public GateA8Undertaker(EntityType<? extends GateA8Undertaker> type, Level level) {
      super(type, level, BossEvent.BossBarColor.YELLOW);
   }

   @Override
   public String shape() {
      return "undertaker";
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            GateA8Undertaker.this.yBodyRot = GateA8Undertaker.this.getYRot();
            GateA8Undertaker.this.yHeadRot = GateA8Undertaker.this.getYRot();
         }
      };
   }

   @Override
   protected double throwing() {
      return 6.0;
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

   /** Its doors stand open only when something has stopped it: then every blow counts for more. */
   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && source.getEntity() instanceof ServerPlayer) {
         amount *= this.act() == OPEN ? 1.35F : 0.8F;
      }
      return super.hurt(source, amount);
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.gap <= 0) {
         long now = level.getGameTime();
         if (distance > 8 && distance < 24 && now > this.charge && Math.abs(hunter.getY() - this.getY()) < 3) {
            this.charge = now + 200;
            this.act(CHARGE);
            return;
         }
         if (distance > 7 && now > this.heap) {
            this.heap = now + 240;
            this.act(HEAP);
            return;
         }
         if (distance < 8.2) {
            this.last = distance > 6 ? CLEAVE : this.last == CLEAVE ? SHOVEL : CLEAVE;
            this.act(this.last);
            return;
         }
      }
      this.stalk(hunter, this.gap > 14 ? 8 : 5.4, 1.0);
   }

   private void turn(ServerPlayer hunter, float speed) {
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), speed);
      }
   }

   private void glint(ServerLevel level, double up) {
      Vec3 at = this.ahead(2.4);
      Fx.shards(level, at.x, this.getY() + up, at.z, 12, 0.2, 0.2, GateA8Fight.WHITE);
      this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 1.8F, 1.3F);
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      if (this.age == 1) {
         this.parried = false;
         this.hit.clear();
      }
      switch (act) {
         case OPEN -> {
            this.getNavigation().stop();
            if (this.age >= this.open) {
               this.done(16);
            }
         }
         case CHARGE -> this.charge(level, hunter);
         case CLEAVE -> {
            if (this.age < 17) {
               this.turn(hunter, 9);
            }
            if (this.age == 10 || this.age == 16 || this.age == 21) {
               GateA8Fight.lane(level, this.position(), this.getYRot(), 9.6, 1.4, GateA8Fight.VIOLET);
            }
            if (this.age == 18) {
               this.glint(level, 5.5);
            }
            if (this.age == 25) {
               this.sound(SoundEvents.ANVIL_LAND, 2.0F, 0.4F);
               this.sound(SoundEvents.SAND_BREAK, 3.0F, 0.5F);
               double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
               for (ServerPlayer one : this.hunters(13)) {
                  double px = one.getX() - this.getX(), pz = one.getZ() - this.getZ(), on = px * dx + pz * dz, across = Math.abs(px * dz - pz * dx);
                  if (on > 0 && on < 9.8 && across < 1.7 && Math.abs(one.getY() - this.getY()) < 3 && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.4F))) {
                     Fight.throwBack(one, this.getX(), this.getZ(), 4, 0.35);
                  }
               }
               for (double t = 3; t < 10; t += 1) {
                  level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()), this.getX() + dx * t, this.getY() + 0.3, this.getZ() + dz * t, 14, 0.7, 0.3, 0.7, 0.1);
               }
            }
            this.end(66, 28, 56);
         }
         case SHOVEL -> {
            if (this.age < 18) {
               this.turn(hunter, 9);
            }
            if (this.age == 19) {
               this.glint(level, 2.2);
            }
            if (this.age == 26) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.4F);
               Vec3 at = this.ahead(4);
               Fx.slash(level, at.x, this.getY() + 1.4, at.z, 3, 0.8, GateA8Fight.VIOLET);
               this.swing(7.0, 200, 1.2F);
            }
            this.end(64, 28, 56);
         }
         case HEAP -> {
            this.turn(hunter, 6);
            if (this.age == 12) {
               int i = 0;
               for (ServerPlayer one : this.hunters(40)) {
                  for (int k = 0; k < 3; k++, i++) {
                     double a = this.getYRot() + k * 2.1 + i, r = k == 0 ? 0 : 3.6;
                     this.mark(one.getX() + Math.cos(a) * r, one.getY(), one.getZ() + Math.sin(a) * r, 2.2, 26 + k * 5, 0.9F, GateA8Fight.VIOLET, () -> this.sound(SoundEvents.SAND_FALL, 2.0F, 0.5F));
                     Fight.hurl(this, this.position().add(0, 5, 0), one.position().add(Math.cos(a) * r, 0, Math.sin(a) * r), Blocks.CUT_SANDSTONE.defaultBlockState(), 1.1F, 0.0F, 0.1);
                  }
               }
               this.sound(SoundEvents.SAND_BREAK, 3.0F, 0.5F);
            }
            this.end(56, 24, 40);
         }
         default -> this.done(10);
      }
   }

   /** Straight on until something stops it. The stones do. */
   private void charge(ServerLevel level, ServerPlayer hunter) {
      if (this.age < 26) {
         this.turn(hunter, 7);
      }
      if (this.age == 1) {
         this.sound(SoundEvents.RAVAGER_ROAR, 3.0F, 0.5F);
      }
      if (this.age < WARNED && this.age % 6 == 2) {
         GateA8Fight.lane(level, this.position(), this.getYRot(), 20, 2.0, GateA8Fight.VIOLET);
         this.sound(SoundEvents.RAVAGER_STEP, 2.0F, 0.5F);
      }
      if (this.age >= WARNED && this.age < WARNED + RUNS) {
         this.lunge(0.78, -0.2);
         if (this.age % 3 == 0) {
            this.sound(SoundEvents.RAVAGER_STEP, 3.0F, 0.4F);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()), this.getX(), this.getY() + 0.2, this.getZ(), 20, 1.4, 0.1, 1.4, 0.1);
         }
         for (ServerPlayer one : this.hunters(5)) {
            if (flat(this.getX(), this.getZ(), one) < 3.0 && Math.abs(one.getY() - this.getY()) < 4 && this.hit.add(one) && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.5F))) {
               Fight.throwBack(one, this.getX(), this.getZ(), 6, 0.5);
            }
         }
         if (this.age > WARNED + 2 && this.horizontalCollision) {
            GateA8Fight f = GateA8Fight.of(this.stage);
            if (f != null && f.struck(this)) {
               this.roomHurt(this.getMaxHealth() * 0.03F);
               if (this.isAlive() && this.act() != TURN) {
                  this.opened(100);
               }
               return;
            }
            // only a wall: it thinks nothing of that
            this.age = WARNED + RUNS;
         }
      }
      if (this.parried) {
         this.opened(50);
      } else if (this.age >= WARNED + RUNS + 20) {
         this.done(26);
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
         this.sound(SoundEvents.IRON_GOLEM_DAMAGE, 3.0F, 0.4F);
      }
      if (this.age == 24) {
         this.sound(SoundEvents.RAVAGER_ROAR, 5.0F, 0.4F);
         Fx.ring(level, this.getX(), this.getY() + 0.4, this.getZ(), GateA8Fight.VIOLET);
         for (ServerPlayer one : this.hunters(8)) {
            Fight.throwBack(one, this.getX(), this.getZ(), 5, 0.4);
         }
      }
   }
}
