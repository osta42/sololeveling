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

/** A Bellback (docs/gates/d7-low-tide-court.md, section 7): a crab in a ship's bell. It goes sideways, snaps, and tolls. A Herald is a larger one, whose toll goes out twice. */
public final class GateD7Bell extends FloorMob {
   public static final int CLAW = FIRST, TOLL = FIRST + 1, TIPPED = FIRST + 2;
   /** Ticks to the snap, to the toll, to a Herald's second ring; how long it lies on its back. */
   public static final int SNAP = 14, RINGS = 28, AGAIN = 46, LIES = 50;
   public static final double NEAR = 4.2, WIDE = 7.4;
   private int side = this.random.nextBoolean() ? 1 : -1, tolls = 60, stuck;

   public GateD7Bell(EntityType<? extends GateD7Bell> type, Level level) {
      super(type, level);
   }

   public boolean herald() {
      return GateD7.herald != null && this.getType() == GateD7.herald.get();
   }

   @Override
   public String shape() {
      return "bell";
   }

   @Override
   public float scale() {
      return this.herald() ? 1.4F : 1.0F;
   }

   @Override
   protected int waking() {
      return 24;
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.BELL_BLOCK, 1.2F, this.herald() ? 0.6F : 0.9F);
      this.spray(level, 16);
   }

   private void spray(ServerLevel level, int count) {
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SANDSTONE.defaultBlockState()), this.getX(), this.getY() + 0.1, this.getZ(), count, 0.7, 0.1, 0.7, 0.1);
   }

   /** From 0 to 1: drawn into its bell. */
   public static double shut(int act, double t) {
      return act == SLEEP ? 1.0 : act == TOLL ? GateD7Tide.smooth(t / 6.0) : 0.0;
   }

   private double reach(boolean second) {
      return second ? WIDE : this.herald() ? NEAR * 1.15 : NEAR;
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      this.tolls--;
      if (this.gap <= 0) {
         if (this.tolls <= 0 && distance < 3.6 || distance < 2.2 && this.random.nextInt(18) == 0) {
            this.act(TOLL);
            return;
         }
         if (distance < 3.1 + this.getBbWidth() * 0.4) {
            this.act(CLAW);
            return;
         }
      }
      // sideways round them, its face to them always
      double want = this.gap > 0 ? 4.4 : 2.4;
      if (distance > 7.5) {
         this.stalk(hunter, 5.0, 1.15);
         return;
      }
      if (this.tickCount % 6 == 0 || this.getNavigation().isDone()) {
         double a = Math.atan2(this.getX() - hunter.getX(), this.getZ() - hunter.getZ()) + this.side * 0.75;
         Vec3 to = new Vec3(hunter.getX() + Math.sin(a) * want, hunter.getY(), hunter.getZ() + Math.cos(a) * want);
         if (!this.getNavigation().moveTo(to.x, to.y, to.z, this.gap > 0 ? 1.0 : 1.25) || this.horizontalCollision && ++this.stuck > 2) {
            this.side = -this.side;
            this.stuck = 0;
         }
      }
      this.face(hunter.getX(), hunter.getZ(), 40.0F);
      if (this.tickCount % 11 == 0) {
         this.sound(SoundEvents.TURTLE_SHAMBLE, 0.7F, 0.7F);
      }
   }

   @Override
   protected void parried(ServerPlayer player) {
      if (this.act() == CLAW) {
         this.act(TIPPED);
         this.sound(SoundEvents.BELL_BLOCK, 1.6F, 1.3F);
      }
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case CLAW -> {
            if (this.age == 1) {
               this.sound(SoundEvents.TURTLE_EGG_CRACK, 1.4F, 0.5F);
            }
            if (this.age < 9 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 12.0F);
            }
            if (this.age == SNAP) {
               this.sound(SoundEvents.TURTLE_EGG_BREAK, 1.6F, 0.6F);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.8F);
               this.swing(3.0 + this.getBbWidth() * 0.35, 100.0F, 0.9F);
            }
            if (this.act() == CLAW && this.age >= 32) {
               this.side = this.random.nextBoolean() ? 1 : -1;
               this.done(24 + this.random.nextInt(16));
            }
         }
         case TOLL -> this.toll(level);
         default -> {
            if (this.age == 4) {
               this.spray(level, 14);
            }
            if (this.age >= LIES) {
               this.done(14);
            }
         }
      }
   }

   private void toll(ServerLevel level) {
      boolean twice = this.herald();
      if (this.age == 1) {
         this.sound(SoundEvents.ANVIL_PLACE, 0.6F, 0.8F);
         this.spray(level, 10);
      }
      if (this.age == 8 || this.age == 15 || this.age == 22) {
         this.sound(SoundEvents.NOTE_BLOCK_BELL.value(), 1.6F, 0.5F + this.age * 0.012F);
      }
      if (this.age == RINGS) {
         this.ring(level, this.reach(false), 0.0);
      }
      if (twice && this.age == AGAIN) {
         this.ring(level, WIDE, NEAR);
      }
      if (this.age >= (twice ? AGAIN : RINGS) + 26) {
         this.tolls = 170 + this.random.nextInt(60);
         this.done(16);
      }
   }

   /** The toll goes out: everyone between these two distances. */
   private void ring(ServerLevel level, double to, double from) {
      this.sound(SoundEvents.BELL_BLOCK, 3.0F, this.herald() ? 0.5F : 0.7F);
      this.sound(SoundEvents.BELL_RESONATE, 1.4F, 1.0F);
      Fx.ring(level, this.getX(), this.getY() + 0.2, this.getZ(), GateD7Tide.WARNS);
      for (int i = 0; i < 36; i++) {
         double a = Math.PI * 2 * i / 36;
         level.sendParticles(ParticleTypes.SPLASH, this.getX() + Math.cos(a) * to * 0.9, this.getY() + 0.2, this.getZ() + Math.sin(a) * to * 0.9, 2, 0.1, 0.1, 0.1, 0.1);
      }
      for (ServerPlayer player : this.hunters(to + 3.0)) {
         double d = flat(this.getX(), this.getZ(), player);
         if (d <= to + 0.2 && d >= from && Math.abs(player.getY() - this.getY()) < 2.5 && this.burnt(player, 0.8F)) {
            Fight.throwBack(player, this.getX(), this.getZ(), 4.0, 0.42);
         }
      }
   }

   @Override
   protected boolean canReel() {
      return super.canReel() && this.act() != TOLL && this.act() != TIPPED;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (this.level() instanceof ServerLevel level && source.getEntity() != null) {
         if (this.act() == TOLL && this.age < (this.herald() ? AGAIN : RINGS)) {
            amount *= 0.25F;
            if (this.invulnerableTime <= 10) {
               level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + 1.0, this.getZ(), 8, 0.6, 0.5, 0.6, 0.1);
               this.sound(SoundEvents.BELL_BLOCK, 0.8F, 1.6F);
            }
         } else if (this.act() == TIPPED) {
            amount *= 1.25F;
         }
      }
      return super.hurt(source, amount);
   }
}
