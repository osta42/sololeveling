package com.sololeveling;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** A Razor (docs/gates/d7-low-tide-court.md, section 7): a razor shell taller than a man. It runs under the sand, springs up beneath a hunter, or spurts from afar. */
public final class GateD7Razor extends FloorMob {
   public static final int UP = FIRST, SPURT = FIRST + 1, SINK = FIRST + 2;
   /** It stands out of the sand and can be hurt. */
   public static final int OUT = 0;
   /** Ticks: the ring under a hunter's feet, how long it stands after; the spurt, how long after that; going down. */
   public static final int SPRINGS = 20, STANDS = 46, SPOUTS = 30, RESTS = 34, SINKS = 14;
   public static final double RING = 1.5, LONG = 11.0, HALF = 0.65;
   private int spurts = 40 + this.random.nextInt(60), under;

   public GateD7Razor(EntityType<? extends GateD7Razor> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "razor";
   }

   @Override
   public boolean isPushable() {
      return this.flag(OUT) && super.isPushable();
   }

   @Override
   protected int waking() {
      return 10;
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.SAND_BREAK, 1.2F, 0.6F);
   }

   private void sand(ServerLevel level, int count, double wide) {
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SANDSTONE.defaultBlockState()), this.getX(), this.getY() + 0.1, this.getZ(), count, wide, 0.05, wide, 0.12);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.asleep() && this.tickCount % 34 == this.getId() % 34) {
         level.sendParticles(ParticleTypes.BUBBLE_POP, this.getX(), this.getY() + 0.08, this.getZ(), 3, 0.15, 0.02, 0.15, 0.01);
      }
      // a stagger may have caught it between two things
      if (this.act() == REST && this.flag(OUT)) {
         this.act(SINK);
      }
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      this.spurts--;
      this.under++;
      if (this.tickCount % 3 == 0) {
         this.sand(level, 3, 0.2);
         level.sendParticles(ParticleTypes.BUBBLE_POP, this.getX(), this.getY() + 0.1, this.getZ(), 1, 0.1, 0.02, 0.1, 0.01);
      }
      if (this.tickCount % 9 == 0) {
         this.sound(SoundEvents.SAND_STEP, 0.8F, 0.6F);
      }
      if (this.gap <= 0) {
         if (this.spurts <= 0 && distance > 5.0 && distance < LONG && this.hasLineOfSight(hunter)) {
            this.act(SPURT);
            return;
         }
         if (distance < 1.1 || distance < 2.6 && this.under > 140) {
            this.act(UP);
            return;
         }
      }
      double want = this.gap > 0 || this.crowded() ? 6.5 : 0.0;
      if (want > 0.0) {
         if (this.getNavigation().isDone()) {
            double a = Math.atan2(this.getX() - hunter.getX(), this.getZ() - hunter.getZ()) + (this.random.nextDouble() - 0.5) * 1.6;
            this.getNavigation().moveTo(hunter.getX() + Math.sin(a) * want, hunter.getY(), hunter.getZ() + Math.cos(a) * want, 1.0);
         }
      } else if (this.tickCount % 5 == 0 || this.getNavigation().isDone()) {
         this.getNavigation().moveTo(hunter, 1.35);
      }
   }

   /** Two at a time are enough under one hunter. */
   private boolean crowded() {
      int n = 0;
      for (FloorMob mob : this.stage.group(this.group())) {
         if (mob != this && mob instanceof GateD7Razor && (mob.act() == UP && mob.age < SPRINGS + 10)) {
            n++;
         }
      }
      return n >= 1 + this.hunters(40.0).size();
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case UP -> {
            if (this.age == 1) {
               this.setDeltaMovement(Vec3.ZERO);
               this.sound(SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT, 1.6F, 1.2F);
            }
            if (this.age < SPRINGS && this.age % 2 == 0) {
               this.sand(level, 4, 0.7);
               level.sendParticles(ParticleTypes.BUBBLE_POP, this.getX(), this.getY() + 0.1, this.getZ(), 4, 0.6, 0.02, 0.6, 0.01);
            }
            if (this.age == SPRINGS) {
               this.flag(OUT, true);
               this.sand(level, 40, 0.5);
               this.sound(SoundEvents.TRIDENT_HIT_GROUND, 1.6F, 0.6F);
               this.sound(SoundEvents.SAND_BREAK, 2.0F, 0.5F);
               for (ServerPlayer player : this.hunters(6.0)) {
                  if (flat(this.getX(), this.getZ(), player) <= RING + 0.3 && player.getY() - this.getY() < 2.4 && this.burnt(player, 0.9F)) {
                     Fight.throwBack(player, this.getX(), this.getZ(), 2.0, 0.62);
                  }
               }
            }
            if (this.age > SPRINGS + 6 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 5.0F);
            }
            if (this.age >= SPRINGS + STANDS) {
               this.act(SINK);
            }
         }
         case SPURT -> this.spurt(level, hunter);
         default -> {
            if (this.age % 3 == 0) {
               this.sand(level, 6, 0.4);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.SAND_PLACE, 1.2F, 0.5F);
            }
            if (this.age >= SINKS) {
               this.flag(OUT, false);
               this.under = 0;
               this.done(30 + this.random.nextInt(40));
            }
         }
      }
   }

   private void spurt(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.flag(OUT, true);
         this.sand(level, 24, 0.4);
         this.sound(SoundEvents.SAND_BREAK, 1.4F, 0.7F);
      }
      if (this.age < SPOUTS - 12 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 14.0F);
      }
      if (this.age == 12) {
         this.sound(SoundEvents.BUCKET_FILL, 1.4F, 0.6F);
      }
      if (this.age == SPOUTS) {
         this.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.4F, 1.2F);
         double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
         for (double s = 0.6; s < LONG; s += 0.4) {
            double y = this.getY() + 2.1 - 1.2 * s / LONG;
            level.sendParticles(ParticleTypes.SPLASH, this.getX() + dx * s, y, this.getZ() + dz * s, 5, 0.12, 0.12, 0.12, 0.05);
            level.sendParticles(ParticleTypes.CLOUD, this.getX() + dx * s, y, this.getZ() + dz * s, 1, 0.05, 0.05, 0.05, 0.02);
         }
         for (ServerPlayer player : this.hunters(LONG + 3.0)) {
            double px = player.getX() - this.getX(), pz = player.getZ() - this.getZ(), on = px * dx + pz * dz;
            if (on > 0.0 && on < LONG + 0.4 && Math.abs(px * dz - pz * dx) < HALF + 0.35 && Math.abs(player.getY() - this.getY()) < 2.4 && this.burnt(player, 0.5F)) {
               Fight.throwBack(player, this.getX(), this.getZ(), 4.5, 0.36);
            }
         }
      }
      if (this.age >= SPOUTS + RESTS) {
         this.spurts = 150 + this.random.nextInt(100);
         this.act(SINK);
      }
   }

   @Override
   protected boolean canReel() {
      return super.canReel() && this.flag(OUT);
   }

   @Override
   protected boolean untouched(DamageSource source) {
      return super.untouched(source) || !this.flag(OUT) && !this.asleep() && source.getEntity() != null;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      // asleep under the sand nothing reaches it, and a blow on the sand does not wake it
      if (!this.level().isClientSide && this.asleep() && source.getEntity() != null) {
         this.rouse();
         return false;
      }
      return super.hurt(source, amount);
   }
}
