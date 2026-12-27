package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A Gatehand (docs/gates/d2-chained-falls.md, section 4): a mooring post that has torn a door off a lock, and holds it before it. */
public final class GateD2Gatehand extends FloorMob {
   public static final int SHOVE = FIRST, HOOK = FIRST + 1, SITS = FIRST + 2;
   /** Ticks: set, running, all of it; the hook goes out, all of it; sat down by a parry. */
   public static final int SETS = 18, PUSHES = 11, SHOVE_ENDS = 50, REACHES = 16, HOOK_ENDS = 42, SITS_ENDS = 44;
   public static final double RUNS = 6.0, HALF = 1.0, POLE = 7.0, THIN = 0.7;
   private Vec3 along = Vec3.ZERO;
   private boolean hit;
   private int side = 1;

   public GateD2Gatehand(EntityType<? extends GateD2Gatehand> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "gatehand";
   }

   @Override
   protected int waking() {
      return 24;
   }

   @Override
   protected double throwing() {
      return 5.0;
   }

   @Override
   protected void woken(ServerLevel level) {
      this.side = this.getId() % 2 == 0 ? 1 : -1;
      this.sound(SoundEvents.WOODEN_DOOR_OPEN, 1.4F, 0.6F);
   }

   /** Whether its door is before it: for the blow, and for the art. */
   public static boolean guards(int act, double t) {
      return act == REST || act == WAKE || act == SHOVE && t < SETS + PUSHES || act == HOOK && t < 6;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && guards(this.act(), this.age) && source.getEntity() instanceof Entity from) {
         float to = (float)Math.toDegrees(Mth.atan2(from.getZ() - this.getZ(), from.getX() - this.getX())) - 90.0F;
         if (Math.abs(Mth.wrapDegrees(to - this.getYRot())) < 62.0F) {
            amount *= 0.25F;
            this.sound(SoundEvents.SHIELD_BLOCK, 1.0F, 0.7F);
            Vec3 at = this.ahead(0.9);
            ((ServerLevel)this.level()).sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS.defaultBlockState()), at.x, at.y + 1.2, at.z, 8, 0.3, 0.4, 0.3, 0.05);
         }
      }
      return super.hurt(source, amount);
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (distance > 7.5 || Math.abs(hunter.getY() - this.getY()) > 2.5) {
         this.stalk(hunter, 5.5, 1.0);
      } else {
         // the door towards you, always, and slowly nearer
         this.face(hunter.getX(), hunter.getZ(), 5.5F);
         if (this.tickCount % 12 == 0) {
            double a = Math.atan2(this.getX() - hunter.getX(), this.getZ() - hunter.getZ()) + this.side * 0.18, r = Math.clamp(distance - 0.5, 3.4, 6.0);
            this.getNavigation().moveTo(hunter.getX() + Math.sin(a) * r, hunter.getY(), hunter.getZ() + Math.cos(a) * r, 0.8);
         }
      }
      if (this.gap > 0 || Math.abs(hunter.getY() - this.getY()) > 2.0 || this.off(hunter) > 30.0F) {
         return;
      }
      if (distance < 4.4) {
         this.act(this.random.nextInt(4) == 0 ? HOOK : SHOVE);
      } else if (distance < POLE - 0.3 && this.hasLineOfSight(hunter)) {
         this.act(this.random.nextInt(4) == 0 ? SHOVE : HOOK);
      }
   }

   @Override
   protected void parried(ServerPlayer player) {
      this.setDeltaMovement(Vec3.ZERO);
      this.sound(SoundEvents.WOOD_BREAK, 1.6F, 0.6F);
      this.act(SITS);
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      this.getNavigation().stop();
      switch (act) {
         case SHOVE -> {
            if (this.age == 1) {
               this.hit = false;
               this.sound(SoundEvents.WOOD_STEP, 1.6F, 0.5F);
               this.sound(SoundEvents.CHAIN_PLACE, 1.0F, 0.7F);
            }
            if (this.age < SETS - 4 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 9.0F);
            }
            if (this.age == SETS) {
               this.along = this.ahead(1.0).subtract(this.position());
               this.sound(SoundEvents.RAVAGER_STEP, 1.6F, 0.7F);
            }
            if (this.age >= SETS && this.age < SETS + PUSHES) {
               this.setDeltaMovement(this.along.x * RUNS / PUSHES, this.getDeltaMovement().y, this.along.z * RUNS / PUSHES);
               if (!this.hit) {
                  Vec3 at = this.ahead(0.9);
                  for (ServerPlayer one : this.hunters(4.0)) {
                     if (Math.hypot(one.getX() - at.x, one.getZ() - at.z) < HALF + 0.35 && Math.abs(one.getY() - this.getY()) < 1.8) {
                        this.hit = true;
                        if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.9F))) {
                           Fight.throwBack(one, one.getX() - this.along.x, one.getZ() - this.along.z, 5.0, 0.36);
                           this.sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 1.2F, 0.7F);
                        }
                        if (this.act() != SHOVE) {
                           return;
                        }
                     }
                  }
               }
            }
            if (this.age >= SHOVE_ENDS) {
               this.done(26 + this.random.nextInt(20));
            }
         }
         case HOOK -> {
            if (this.age == 1) {
               this.sound(SoundEvents.TRIDENT_RETURN, 1.0F, 0.7F);
            }
            if (this.age < REACHES - 4 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 12.0F);
            }
            if (this.age == REACHES) {
               this.sound(SoundEvents.TRIDENT_THROW.value(), 1.0F, 0.7F);
               Vec3 on = this.ahead(1.0).subtract(this.position());
               for (ServerPlayer one : this.hunters(POLE + 2.0)) {
                  double x = one.getX() - this.getX(), z = one.getZ() - this.getZ(), far = x * on.x + z * on.z, by = Math.abs(x * on.z - z * on.x);
                  if (far > 0.3 && far < POLE + 0.3 && by < THIN + 0.3 && Math.abs(one.getY() - this.getY()) < 2.0) {
                     if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.6F))) {
                        // to it, not away from it
                        Fight.throwBack(one, one.getX() + on.x, one.getZ() + on.z, Math.max(0.5, far - 1.8), 0.25);
                        this.sound(SoundEvents.CHAIN_HIT, 1.4F, 0.8F);
                     }
                     if (this.act() != HOOK) {
                        return;
                     }
                  }
               }
            }
            if (this.age >= HOOK_ENDS) {
               this.done(24 + this.random.nextInt(24));
            }
         }
         default -> {
            if (this.age == 8) {
               this.sound(SoundEvents.WOOD_FALL, 1.4F, 0.6F);
            }
            if (this.age >= SITS_ENDS) {
               this.done(16);
            }
         }
      }
   }

   @Override
   protected int dying() {
      return 30;
   }
}
