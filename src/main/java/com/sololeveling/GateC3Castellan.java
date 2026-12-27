package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Who gives both orders, to storm and to hold, where the pack's Paladin is not there to do it. */
public final class GateC3Castellan extends GateLord {
   public static final int BASH = FIRST, THRUST = FIRST + 1, SWEEP = FIRST + 2, PLANT = FIRST + 3, HORN = FIRST + 4, OPEN = 40;
   private boolean parried;
   private int open, last;
   private long horn, plant;

   public GateC3Castellan(EntityType<? extends GateC3Castellan> type, Level level) {
      super(type, level, BossEvent.BossBarColor.BLUE);
   }

   @Override
   public String shape() {
      return "castellan";
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            GateC3Castellan.this.yBodyRot = GateC3Castellan.this.getYRot();
            GateC3Castellan.this.yHeadRot = GateC3Castellan.this.getYRot();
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

   /** The oil or the ram has caught him. */
   void caught(float share) {
      if (this.act() == TURN || this.act() == WAKE || !this.isAlive()) {
         return;
      }
      this.roomHurt(this.getMaxHealth() * share);
      if (this.isAlive() && this.act() != TURN) {
         this.sound(SoundEvents.IRON_GOLEM_DAMAGE, 2.0F, 0.6F);
         this.opened(50);
      }
   }

   /** Half a gate on his arm turns some of what comes from the front, unless he stands open or is about to strike. */
   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && source.getEntity() instanceof ServerPlayer hunter) {
         if (this.act() == OPEN) {
            amount *= 1.25F;
         } else if (this.act() == REST && this.off(hunter) < 60) {
            amount *= 0.6F;
            if (this.tickCount % 3 == 0) {
               this.sound(SoundEvents.SHIELD_BLOCK, 1.0F, 0.6F);
            }
         }
      }
      return super.hurt(source, amount);
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.gap <= 0) {
         long now = level.getGameTime();
         if (now > this.horn && distance > 5) {
            this.horn = now + 460;
            this.act(HORN);
            return;
         }
         if (now > this.plant && distance < 5.5) {
            this.plant = now + 260;
            this.act(PLANT);
            return;
         }
         if (distance < 7.5) {
            int next = distance > 4.8 ? THRUST : this.last == BASH ? SWEEP : this.last == SWEEP ? THRUST : BASH;
            this.last = next;
            this.act(next);
            return;
         }
      }
      this.stalk(hunter, this.gap > 14 ? 5.6 : 3.4, 1.0);
   }

   private void turn(ServerPlayer hunter, float speed) {
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), speed);
      }
   }

   private void glint(ServerLevel level, double up) {
      Vec3 at = this.ahead(1.4);
      Fx.shards(level, at.x, this.getY() + up, at.z, 8, 0.15, 0.15, GateC3Siege.WHITE);
      this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 1.4F, 1.5F);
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
         case BASH -> {
            if (this.age < 12) {
               this.turn(hunter, 14);
            }
            if (this.age == 9) {
               this.glint(level, 2.4);
            }
            if (this.age == 16) {
               this.lunge(0.7, 0);
               this.sound(SoundEvents.SHIELD_BLOCK, 2.0F, 0.5F);
               this.swing(4.0, 100, 1.0F);
            }
            this.end(48, 24, 36);
         }
         case THRUST -> {
            if (this.age < 15) {
               this.turn(hunter, 12);
            }
            if (this.age == 12 || this.age == 16) {
               GateC3Siege.lane(level, this.position(), this.getYRot(), 8, 0.9, GateC3Siege.ICE);
            }
            if (this.age == 15) {
               this.glint(level, 2.8);
            }
            if (this.age == 20) {
               this.sound(SoundEvents.TRIDENT_THROW.value(), 1.6F, 0.7F);
               double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
               for (ServerPlayer one : this.hunters(11)) {
                  double px = one.getX() - this.getX(), pz = one.getZ() - this.getZ(), along = px * dx + pz * dz, across = Math.abs(px * dz - pz * dx);
                  if (along > 0 && along < 8.2 && across < 1.2 && Math.abs(one.getY() - this.getY()) < 3 && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.2F))) {
                     Fight.throwBack(one, this.getX(), this.getZ(), 4, 0.3);
                     Wounds.add(one, Wounds.Kind.BLEED, this, 1);
                  }
               }
            }
            this.end(56, 26, 44);
         }
         case SWEEP -> {
            if (this.age < 17) {
               this.turn(hunter, 10);
            }
            if (this.age == 16) {
               this.glint(level, 2.2);
            }
            if (this.age == 23) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.5F);
               Vec3 at = this.ahead(2.6);
               Fx.slash(level, at.x, this.getY() + 1.6, at.z, 2, 0.4, GateC3Siege.ICE);
               this.swing(5.4, 210, 1.1F);
            }
            this.end(58, 26, 44);
         }
         case PLANT -> {
            if (this.age == 1) {
               this.sound(SoundEvents.ARMOR_EQUIP_NETHERITE.value(), 2.0F, 0.6F);
               this.mark(this.getX(), this.getY(), this.getZ(), 4.0, 28, 1.3F, GateC3Siege.ICE, () -> {
                  this.sound(SoundEvents.ANVIL_LAND, 2.0F, 0.5F);
                  this.sound(SoundEvents.RAVAGER_STEP, 2.0F, 0.5F);
               });
            }
            if (this.age >= 70) {
               // the lance is in the ground: he has to work it loose
               this.done(26);
            }
         }
         case HORN -> {
            this.turn(hunter, 5);
            if (this.age == 14) {
               this.sound(SoundEvents.RAID_HORN.value(), 5.0F, 0.9F);
            }
            if (this.age == 30) {
               GateC3Siege siege = GateC3Siege.of(this.stage);
               if (siege != null) {
                  siege.hurry();
               }
            }
            if (this.age >= 54) {
               this.done(20);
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
         this.sound(SoundEvents.IRON_GOLEM_DAMAGE, 2.0F, 0.5F);
      }
      if (this.age == 24) {
         this.sound(SoundEvents.RAID_HORN.value(), 6.0F, 0.7F);
         Fx.ring(level, this.getX(), this.getY() + 0.4, this.getZ(), GateC3Siege.ICE);
         for (ServerPlayer one : this.hunters(6)) {
            Fight.throwBack(one, this.getX(), this.getZ(), 4, 0.35);
         }
      }
   }
}
