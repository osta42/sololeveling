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

/** Something bent flat under a block of lake ice with a ward lamp still lit in it. It knows the black ice will not bear it. */
public final class Floor12Burden extends Floor12Mob {
   public static final int SET = FIRST, TONGS = FIRST + 1, SHOVE = FIRST + 2, STUN = FIRST + 3;
   public static final int SHOVES = 22;
   private int sets = 30, shoves = 60, pane = -1, stood;
   private double dx, dz;

   public Floor12Burden(EntityType<? extends Floor12Burden> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "burden";
   }

   @Override
   protected double senses() {
      return 14.0;
   }

   @Override
   protected int waking() {
      return 34;
   }

   @Override
   protected int wet() {
      return 100;
   }

   @Override
   protected double sunk() {
      return -2.6;
   }

   @Override
   protected float open() {
      return this.act() == DUNK ? 1.3F : 1.0F;
   }

   private double pace() {
      return this.form() > 1 ? 0.168 : 0.14;
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.stage == null || this.asleep() || !this.isAlive()) {
         return;
      }
      if (this.form() == 1 && this.getHealth() < this.getMaxHealth() * 0.5F) {
         this.form(2);
         this.sound(SoundEvents.GLASS_BREAK, 2.0F, 0.6F);
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, FloorBlocks.PALE_ICE.get().defaultBlockState()), this.getX(), this.getY() + 3, this.getZ(), 40, 0.9, 0.6, 0.9, 0.2);
      }
      // its weight on the black ice
      if (this.act() != DUNK && this.onGround()) {
         int p = Floor12Ice.pane(this.fx(), this.fz());
         if (p != this.pane) {
            this.pane = p;
            this.stood = 0;
            if (p >= 0) {
               this.ice().strike(p);
            }
         } else if (p >= 0 && ++this.stood == 50) {
            this.ice().strike(p);
         }
      }
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      this.sets--;
      this.shoves--;
      int how = distance < 7 ? Floor12Ice.DEAF : Floor12Ice.SURE;
      if (this.tread(hunter, 2.7, this.pace(), 7, how)) {
         this.face(hunter.getX(), hunter.getZ(), 7);
      }
      if (this.tickCount % 14 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.004) {
         this.sound(SoundEvents.WOOL_STEP, 1.4F, 0.6F);
         if (Floor12Ice.kind(this.fx(), this.fz()) != Floor12Ice.QUAY) {
            this.sound(SoundEvents.GLASS_STEP, 1.4F, 0.5F);
         }
      }
      if (this.gap > 0) {
         return;
      }
      float off = this.off(hunter);
      if (distance < 5.6 && this.sets <= 0 && off < 35) {
         this.act(SET);
      } else if (distance < 4.2 && off < 60) {
         this.act(TONGS);
      } else if (distance > 4 && distance < 11 && this.shoves <= 0 && off < 14 && Math.abs(hunter.getY() - this.getY()) < 1.5) {
         this.act(SHOVE);
      }
   }

   @Override
   protected void play(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      if (act != SHOVE) {
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.4, 1, 0.4));
      }
      switch (act) {
         case SET -> {
            if (this.age == 1) {
               this.sets = 140;
               this.sound(SoundEvents.CHAIN_PLACE, 1.8F, 0.5F);
               Vec3 at = this.ahead(3.0);
               this.mark(at.x, this.groundAt(at.x, at.z), at.z, 3.4, 26, 2.4F, ORANGE, () -> this.landed(level, at));
            }
            if (this.age >= 54) {
               this.done(24);
            }
         }
         case TONGS -> {
            if (this.age == 2) {
               this.sound(SoundEvents.CHAIN_PLACE, 1.8F, 0.6F);
               this.sound(SoundEvents.IRON_TRAPDOOR_OPEN, 1.2F, 0.7F);
            }
            if (this.age < 12 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 5);
            }
            if (this.age == 18) {
               this.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, 1.6F, 0.6F);
               // right under the block they close over the hunter's head
               this.arc(1.75, 4.0, 140, 1.4F, 1.5);
            }
            if (this.age >= 36) {
               this.done(44);
            }
         }
         case SHOVE -> this.shoving(level, hunter);
         case STUN -> {
            if (this.age >= 60) {
               this.done(16);
            }
         }
         default -> this.done(10);
      }
   }

   private void landed(ServerLevel level, Vec3 at) {
      this.sound(SoundEvents.HEAVY_CORE_PLACE, 2.4F, 0.5F);
      this.sound(SoundEvents.GLASS_BREAK, 1.4F, 0.5F);
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SNOW_BLOCK.defaultBlockState()), at.x, at.y + 0.2, at.z, 50, 1.6, 0.1, 1.6, 0.2);
      double x = this.stage.x(at.x), z = this.stage.z(at.z);
      java.util.Set<Integer> hit = new java.util.TreeSet<>();
      for (int i = -3; i <= 3; i++) {
         for (int j = -3; j <= 3; j++) {
            if (Math.hypot(i, j) <= 2.8 && Floor12Ice.pane(x + i, z + j) >= 0) {
               hit.add(Floor12Ice.pane(x + i, z + j));
            }
         }
      }
      for (int p : hit) {
         this.ice().strike(p);
      }
   }

   private void shoving(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.shoves = 160;
         this.sound(SoundEvents.GRINDSTONE_USE, 1.4F, 0.5F);
      }
      if (this.age < 12 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 5);
      }
      if (this.age < SHOVES) {
         this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
         return;
      }
      if (this.age == SHOVES) {
         double a = Math.toRadians(this.getYRot());
         this.dx = -Math.sin(a);
         this.dz = Math.cos(a);
         this.sound(SoundEvents.BREEZE_SLIDE, 1.4F, 0.5F);
      }
      if (this.age <= SHOVES + 14) {
         for (ServerPlayer one : this.hunters(8)) {
            Vec3 at = this.before(one);
            if (at.x > 0 && at.x < 3.4 && Math.abs(at.z) < 1.8 && Math.abs(at.y) < 2.5) {
               this.blow(one, 1.6F, 4);
            }
         }
         // what lies in its way stops it: a heap, the barge, the stair
         for (double t = 1.6; t <= 2.6; t += 0.5) {
            byte k = Floor12Ice.kind(this.fx() + this.dx * t, this.fz() + this.dz * t);
            if (k == Floor12Ice.SOLID || k == Floor12Ice.DECK || k == Floor12Ice.ROCK) {
               this.setDeltaMovement(Vec3.ZERO);
               this.sound(SoundEvents.HEAVY_CORE_PLACE, 2.0F, 0.6F);
               level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()), this.getX() + this.dx * 2.4, this.getY() + 0.8, this.getZ() + this.dz * 2.4, 40, 0.8, 0.5, 0.8, 0.2);
               this.act(STUN);
               return;
            }
            if (k == Floor12Ice.STEP || k == Floor12Ice.QUAY && Floor12Ice.kind(this.fx(), this.fz()) != Floor12Ice.QUAY || k == Floor12Ice.LAND) {
               this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
               this.done(40);
               return;
            }
         }
         this.setDeltaMovement(this.dx * 0.56, this.getDeltaMovement().y, this.dz * 0.56);
         level.sendParticles(ParticleTypes.SNOWFLAKE, this.getX() + this.dx * 2, this.getY() + 0.2, this.getZ() + this.dz * 2, 4, 0.9, 0.1, 0.9, 0.05);
         return;
      }
      this.setDeltaMovement(this.getDeltaMovement().multiply(0.5, 1, 0.5));
      if (this.age >= SHOVES + 30) {
         this.done(40);
      }
   }

   @Override
   protected int dying() {
      return 60;
   }

   @Override
   public void die(DamageSource source) {
      super.die(source);
      if (!this.level().isClientSide) {
         this.clearFloor();
         this.sound(SoundEvents.CHAIN_BREAK, 1.6F, 0.6F);
      }
   }

   /** It sets the block down with care and lies down beside it. The lamp burns on. */
   @Override
   protected void tickDeath() {
      if (!this.level().isClientSide && this.deathTime == this.dying() - 1 && this.stage != null && this.stage.y(this.getY()) > -0.4) {
         this.stage.prop("burden", this.fx(), this.stage.y(this.getY()), this.fz(), this.getYRot(), this.form());
      }
      super.tickDeath();
   }
}
