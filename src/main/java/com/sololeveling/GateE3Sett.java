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

/** A Sett (docs/gates/e3-tollbridge.md, section 6): a badger of paving stones. It rolls along the bridge and pushes; afterwards it is giddy. */
public final class GateE3Sett extends FloorMob {
   public static final int BOWL = FIRST, SNAP = FIRST + 1, GIDDY = FIRST + 2, DAZED = FIRST + 3, OVER = FIRST + 4;
   /** Ticks: until it rolls, until it is through; until it bites, and all of that; giddy, dazed by the parapet, on its back. */
   public static final int SPINS = 22, ROLLS = 37, BITES = 13, SNAP_ENDS = 30, GIDDY_ENDS = 30, DAZED_ENDS = 50, OVER_ENDS = 50;
   public static final double LONG = 12.0, HALF = 1.1, REACH = 2.2;
   private static final double PACE = LONG / (ROLLS - SPINS);
   private int rolls = 20 + this.random.nextInt(40);
   private final java.util.Set<Integer> met = new java.util.HashSet<>();

   public GateE3Sett(EntityType<? extends GateE3Sett> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "sett";
   }

   @Override
   protected int waking() {
      return 22;
   }

   @Override
   protected double throwing() {
      return 1.4;
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.STONE_PLACE, 1.4F, 0.6F);
      this.grit(level, 20);
   }

   private void grit(ServerLevel level, int count) {
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ANDESITE.defaultBlockState()), this.getX(), this.getY() + 0.2, this.getZ(), count, 0.35, 0.1, 0.35, 0.08);
   }

   /** Over the edge: the river has it. */
   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.stage != null && this.isAlive() && this.stage.y(this.getY()) < -8.0) {
         this.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.0F, 0.6F);
         this.stage.hurt(this, 2.0F);
      }
   }

   private boolean crowded(ServerPlayer hunter) {
      int n = 0;
      for (FloorMob mob : this.stage.group(this.group())) {
         if (mob != this && mob instanceof GateE3Sett && (mob.act() == BOWL || mob.act() == SNAP)) {
            n++;
         }
      }
      return n >= 1 + this.hunters(40.0).size();
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      this.rolls--;
      if (this.tickCount % 7 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.002) {
         this.sound(SoundEvents.STONE_STEP, 0.6F, 1.1F);
      }
      boolean free = this.gap <= 0 && !this.crowded(hunter);
      if (free && distance < 2.1) {
         this.act(SNAP);
         return;
      }
      if (free && this.rolls <= 0 && distance > 2.6 && distance < 10.5 && Math.abs(hunter.getY() - this.getY()) < 1.5 && this.hasLineOfSight(hunter)) {
         GateE3Fight.warn(this, hunter);
         this.act(BOWL);
         return;
      }
      if (free && this.rolls > 0) {
         this.stalk(hunter, 1.8, 1.15);
      } else if (this.tickCount % 12 == 0 || this.getNavigation().isDone()) {
         // round about its hunter, along the bridge rather than beside the edge
         double side = (this.getId() & 1) == 0 ? 1.0 : -1.0, a = Math.atan2(this.getX() - hunter.getX(), this.getZ() - hunter.getZ()) + side * 0.5;
         double x = this.stage.x(hunter.getX() + Math.sin(a) * 5.0), z = this.stage.z(hunter.getZ() + Math.cos(a) * 5.0);
         x = Math.clamp(x, -4.2, 4.2);
         Vec3 to = this.stage.world(x, 0, z);
         this.getNavigation().moveTo(to.x, to.y, to.z, 1.0);
      }
   }

   @Override
   protected void parried(ServerPlayer player) {
      if (this.act() == BOWL) {
         this.setDeltaMovement(Vec3.ZERO);
         this.sound(SoundEvents.DEEPSLATE_BREAK, 1.6F, 0.7F);
         this.act(OVER);
      }
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case BOWL -> this.bowl(level, hunter);
         case SNAP -> {
            if (this.age == 1) {
               this.sound(SoundEvents.FOX_AGGRO, 1.0F, 0.6F);
            }
            if (this.age < 9 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 14.0F);
            }
            if (this.age == BITES) {
               this.sound(SoundEvents.FOX_BITE, 1.2F, 0.7F);
               this.sound(SoundEvents.STONE_HIT, 1.2F, 0.7F);
               this.lunge(0.3, 0.0);
               if (this.swing(REACH, 110.0F, 0.6F) > 0) {
                  for (ServerPlayer one : this.hunters(REACH + 2.0)) {
                     if (flat(this.getX(), this.getZ(), one) <= REACH + 0.4 && this.off(one) <= 55.0F) {
                        Wounds.add(one, Wounds.Kind.BLEED, this, 1);
                     }
                  }
               }
            }
            if (this.act() == SNAP && this.age >= SNAP_ENDS) {
               this.done(24 + this.random.nextInt(20));
            }
         }
         default -> {
            if (this.age % 12 == 2) {
               this.sound(SoundEvents.FOX_SNIFF, 0.9F, 0.7F);
            }
            if (this.age >= (act == GIDDY ? GIDDY_ENDS : DAZED_ENDS)) {
               this.rolls = 60 + this.random.nextInt(50);
               this.done(10);
            }
         }
      }
   }

   private void bowl(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.met.clear();
         this.sound(SoundEvents.GRINDSTONE_USE, 1.2F, 0.7F);
      }
      if (this.age < SPINS) {
         if (this.age < SPINS - 6 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 16.0F);
         }
         if (this.age % 3 == 0) {
            Vec3 back = this.ahead(-0.5);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ANDESITE.defaultBlockState()), back.x, back.y + 0.1, back.z, 5, 0.1, 0.05, 0.1, 0.12);
         }
         return;
      }
      Vec3 on = this.ahead(1.0).subtract(this.position());
      double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ());
      GateE3Fight fight = GateE3Fight.of(this);
      if (this.age > SPINS + 1 && (this.horizontalCollision || this.getDeltaMovement().horizontalDistance() < 0.12)) {
         GateE3Bridge.Piece p = fight == null ? null : fight.at(x + on.x * 0.4, z + on.z * 0.4, 0.75);
         if (p != null) {
            fight.crack(p);
         }
         this.setDeltaMovement(on.x * -0.2, 0.2, on.z * -0.2);
         this.sound(SoundEvents.DEEPSLATE_BREAK, 1.6F, 0.6F);
         this.grit(level, 26);
         this.act(DAZED);
         return;
      }
      if (this.age >= ROLLS) {
         this.setDeltaMovement(on.x * 0.15, this.getDeltaMovement().y, on.z * 0.15);
         this.act(GIDDY);
         return;
      }
      this.setDeltaMovement(on.x * PACE, Math.min(0.0, this.getDeltaMovement().y), on.z * PACE);
      this.hasImpulse = true;
      if (this.age % 3 == 0) {
         this.sound(SoundEvents.DEEPSLATE_STEP, 1.2F, 0.6F);
         this.grit(level, 4);
      }
      for (ServerPlayer one : this.hunters(4.0)) {
         if (this.met.contains(one.getId()) || flat(this.getX() + on.x * 0.4, this.getZ() + on.z * 0.4, one) > HALF + 0.15 || Math.abs(one.getY() - this.getY()) > 1.2) {
            continue;
         }
         this.met.add(one.getId());
         if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.7F))) {
            GateE3Fight.push(this, one, one.getX() - on.x * 3.0, one.getZ() - on.z * 3.0, 5.0);
         }
         if (this.act() != BOWL) {
            return;
         }
      }
   }

   @Override
   protected boolean canReel() {
      return super.canReel() && this.act() != OVER && !(this.act() == BOWL && this.age >= SPINS);
   }

   @Override
   protected int dying() {
      return 30;
   }
}
