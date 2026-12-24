package com.sololeveling;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A Gable: the one house in the row that is the wrong way up. It stands on its chimneys, and it can stand up. */
public final class Floor18Gable extends Floor18Sleeper {
   public static final int SHUTTERS = FIRST, SLATES = FIRST + 1, SIT = FIRST + 2, OPEN = FIRST + 3, TIPPED = FIRST + 4;
   private long slates, sit;

   public Floor18Gable(EntityType<? extends Floor18Gable> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "gable";
   }

   @Override
   protected double senses() {
      return 9.0;
   }

   @Override
   protected int waking() {
      return 44;
   }

   @Override
   protected int dying() {
      return 50;
   }

   @Override
   protected boolean drifts() {
      return false;
   }

   @Override
   protected float open() {
      return this.act() == OPEN || this.act() == TIPPED ? 1.3F : 1.0F;
   }

   @Override
   public boolean isPushable() {
      return false;
   }

   @Override
   public void knockback(double strength, double x, double z) {
      super.knockback(strength * 0.15, x, z);
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.CHEST_OPEN, 1.6F, 0.5F);
      if (this.stage != null) {
         this.stage.after(16, () -> this.sound(SoundEvents.WOODEN_TRAPDOOR_OPEN, 1.4F, 0.6F));
         this.stage.after(30, () -> this.sound(SoundEvents.DECORATED_POT_HIT, 1.4F, 0.7F));
      }
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      this.stalk(hunter, 2.7, 1.0);
      long now = level.getGameTime();
      if (this.walkAnimation.speed() > 0.15F && this.tickCount % 11 == 0) {
         this.sound(this.tickCount % 22 == 0 ? SoundEvents.DECORATED_POT_HIT : SoundEvents.DEEPSLATE_BRICKS_STEP, 0.9F, 0.6F);
      }
      if (this.gap > 0) {
         return;
      }
      boolean above = hunter.getY() - this.getY() > 3.2;
      if (distance < 3.2 && now >= this.sit && !above && this.random.nextInt(3) == 0) {
         this.act(SIT);
      } else if (distance < 3.8 && !above && this.off(hunter) < 80.0F) {
         this.act(SHUTTERS);
      } else if (distance < 22.0 && now >= this.slates && (above || distance > 4.5)) {
         this.act(SLATES);
      }
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case SHUTTERS -> {
            if (hunter != null && this.age < 15) {
               this.face(hunter.getX(), hunter.getZ(), 6.0F);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.CHEST_OPEN, 1.4F, 0.6F);
            }
            if (this.age == 12) {
               this.sound(SoundEvents.WOODEN_TRAPDOOR_OPEN, 1.2F, 0.5F);
            }
            if (this.age == 21) {
               this.sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 1.2F, 0.8F);
               Vec3 at = this.ahead(2.2);
               level.sendParticles(ParticleTypes.SWEEP_ATTACK, at.x, at.y + 1.6, at.z, 3, 0.9, 0.3, 0.9, 0);
               this.strike(0, 3.8, 200.0F, 1.4F, -2.5, 4.4, false);
               if (this.parried) {
                  this.act(TIPPED);
                  return;
               }
            }
            if (this.age >= 38) {
               this.done(60);
            }
         }
         case SLATES -> {
            if (this.age == 1) {
               this.slates = level.getGameTime() + 150;
               this.sound(SoundEvents.DEEPSLATE_TILES_BREAK, 1.5F, 0.7F);
               if (hunter != null) {
                  double turn = this.random.nextDouble() * Math.PI * 2;
                  for (int i = 0; i < 5; i++) {
                     // one where the hunter stands, four about them, with room to stand between
                     double a = turn + Math.PI / 2 * i, r = i == 4 ? 0 : 3.1 + this.random.nextDouble() * 3.4;
                     double x = hunter.getX() + Math.cos(a) * r, z = hunter.getZ() + Math.sin(a) * r, y = this.under(level, x, hunter.getY(), z);
                     this.mark(x, y, z, 1.1, 24 + i, 0.8F, ORANGE, () -> {
                        level.playSound(null, x, y, z, SoundEvents.DEEPSLATE_TILES_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, 1.0F);
                        level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.DARK_PRISMARINE.defaultBlockState()), x, y + 0.4, z, 30, 0.4, 0.3, 0.4, 0.1);
                     });
                     if (this.stage != null) {
                        this.stage.prop("slate", this.stage.x(x), this.stage.y(y), this.stage.z(z), (float)Math.toDegrees(a), i).passing(32 + i);
                     }
                  }
               }
            }
            if (this.age % 5 == 0 && this.age < 22) {
               this.sound(SoundEvents.DECORATED_POT_HIT, 1.0F, 0.8F + this.age * 0.02F);
            }
            if (this.age >= 34) {
               this.done(50);
            }
         }
         case SIT -> {
            if (this.age == 1) {
               this.sit = level.getGameTime() + 190;
               this.sound(SoundEvents.WOODEN_TRAPDOOR_CLOSE, 1.6F, 0.5F);
               this.mark(this.getX(), this.getY(), this.getZ(), 3.4, 30, 2.2F, ORANGE, () -> {
                  this.sound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.2F, 0.5F);
                  level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.3, this.getZ(), 30, 1.8, 0.1, 1.8, 0.06);
               });
            }
            this.getNavigation().stop();
            double up = this.age < 10 ? 0 : this.age < 22 ? 0.25 : this.age < 28 ? 0 : -1.1;
            this.setNoGravity(this.age >= 10 && this.age < 33);
            if (this.age >= 10 && this.age < 33) {
               this.setDeltaMovement(0, up, 0);
            }
            if (this.age >= 34) {
               this.setNoGravity(false);
               this.sound(SoundEvents.CHEST_OPEN, 1.4F, 0.7F);
               this.act(OPEN);
            }
         }
         case OPEN -> {
            if (this.age % 12 == 0) {
               this.sound(SoundEvents.WOODEN_DOOR_OPEN, 0.9F, 0.6F);
            }
            if (this.age >= 40) {
               this.done(60);
            }
         }
         case TIPPED -> {
            if (this.age == 1 || this.age == 12) {
               this.sound(this.age == 1 ? SoundEvents.CHEST_CLOSE : SoundEvents.DECORATED_POT_SHATTER, 1.4F, 0.6F);
            }
            if (this.age % 9 == 0) {
               this.sound(SoundEvents.DEEPSLATE_BRICKS_STEP, 1.0F, 0.8F);
            }
            if (this.age >= 50) {
               this.done(30);
            }
         }
         default -> this.done(20);
      }
   }

   /** The ground, or the roof, under a place near this height. */
   private double under(ServerLevel level, double x, double y, double z) {
      net.minecraft.core.BlockPos.MutableBlockPos at = new net.minecraft.core.BlockPos.MutableBlockPos();
      for (int i = 3; i >= -8; i--) {
         at.set((int)Math.floor(x), (int)Math.floor(y) + i, (int)Math.floor(z));
         var body = level.getBlockState(at).getCollisionShape(level, at);
         if (!body.isEmpty() && !level.getBlockState(at).is(net.minecraft.world.level.block.Blocks.BARRIER)) {
            return at.getY() + body.max(net.minecraft.core.Direction.Axis.Y);
         }
      }
      return y;
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.act() != SIT && this.isNoGravity()) {
         // whatever stopped it, it comes down
         this.setNoGravity(false);
      }
   }

   @Override
   protected void tickDeath() {
      super.tickDeath();
      if (this.deathTime == 2) {
         this.sound(SoundEvents.CHEST_CLOSE, 1.4F, 0.5F);
      }
      if (this.deathTime == 36 && this.level() instanceof ServerLevel level) {
         this.sound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.3F, 0.5F);
         Vec3 at = this.ahead(2.6);
         level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.2, at.z, 40, 1.6, 0.1, 1.6, 0.05);
      }
   }

   double pace() {
      return this.getAttributeValue(Attributes.MOVEMENT_SPEED);
   }
}
