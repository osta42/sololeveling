package com.huntercampaign.chapters;

import com.sololeveling.Sys;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** A dinner plate, thrown. Step aside, or send it back where it came from. */
public final class Chapter2Plate extends Entity {
   private Chapter2Lodger from;
   private ServerPlayer at;
   private Vec3 way = Vec3.ZERO;
   private boolean back;

   public Chapter2Plate(EntityType<? extends Chapter2Plate> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.setNoGravity(true);
   }

   static void fly(Chapter2Lodger from, ServerPlayer at) {
      Chapter2Plate one = new Chapter2Plate(Chapter2.PLATE.get(), from.level());
      Vec3 start = from.position().add(Vec3.directionFromRotation(0.0F, from.getYRot()).scale(0.9)).add(0.0, 1.7, 0.0);
      one.from = from;
      one.at = at;
      one.way = at.position().add(0.0, 1.1, 0.0).subtract(start).normalize().scale(0.78);
      one.moveTo(start.x, start.y, start.z, from.getYRot(), 0.0F);
      from.level().addFreshEntity(one);
   }

   private void turn() {
      this.back = true;
      this.tickCount = 0;
      this.way = this.from.position().add(0.0, 1.9, 0.0).subtract(this.position()).normalize().scale(1.25);
      this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.AMETHYST_CLUSTER_HIT, SoundSource.HOSTILE, 1.5F, 1.4F);
   }

   private void shatter() {
      ((ServerLevel)this.level()).sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.QUARTZ_BLOCK.defaultBlockState()), this.getX(), this.getY(), this.getZ(), 22, 0.15, 0.15, 0.15, 0.1);
      this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.DECORATED_POT_SHATTER, SoundSource.HOSTILE, 1.1F, 1.3F);
      this.discard();
   }

   @Override
   public void tick() {
      super.tick();
      if (this.level().isClientSide) {
         return;
      }
      if (this.from == null || this.from.isRemoved() || this.at == null || this.at.isRemoved() || this.tickCount > 50) {
         this.shatter();
         return;
      }
      Vec3 to = this.position().add(this.way);
      if (!this.level().getBlockState(net.minecraft.core.BlockPos.containing(to)).getCollisionShape(this.level(), net.minecraft.core.BlockPos.containing(to)).isEmpty()) {
         this.shatter();
         return;
      }
      this.setPos(to);
      if (this.back) {
         if (this.from.getBoundingBox().inflate(0.5).intersects(this.getBoundingBox())) {
            this.shatter();
            this.from.caught(this.at, "plate");
         }
      } else if (this.at.getBoundingBox().inflate(0.25).intersects(this.getBoundingBox())) {
         if (Sys.data(this.at).time("parry.until") >= this.level().getGameTime()) {
            this.from.strike(this.at, Chapter2Lodger.PLATE_SHARE, "plate"); // spends the parry
            this.turn();
         } else {
            this.from.strike(this.at, Chapter2Lodger.PLATE_SHARE, "plate");
            this.shatter();
         }
      }
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && !this.back && source.getEntity() instanceof ServerPlayer && this.from != null) {
         this.turn();
         return true;
      }
      return false;
   }

   @Override
   public boolean isPickable() {
      return true;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
   }

   @Override
   public boolean shouldBeSaved() {
      return false;
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag tag) {
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag tag) {
   }
}
