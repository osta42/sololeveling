package com.sololeveling;

import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;

/**
 * A place on the Broodmother that can be struck: her head, a length of neck or tail, a wing. Unseen; it goes where that
 * part of her is and hands every blow to her. A living thing of its own, so that swords, arrows and skills all find it.
 */
public final class Floor15Part extends LivingEntity {
   private static final EntityDataAccessor<Float> WIDE = SynchedEntityData.defineId(Floor15Part.class, EntityDataSerializers.FLOAT);
   private Floor15Mother mother;

   public Floor15Part(EntityType<? extends Floor15Part> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.setNoGravity(true);
      this.setSilent(true);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(WIDE, 2.0F);
   }

   void of(Floor15Mother mother, float wide) {
      this.mother = mother;
      this.entityData.set(WIDE, wide);
      this.refreshDimensions();
      var health = this.getAttribute(Attributes.MAX_HEALTH);
      if (health != null) {
         health.setBaseValue(mother.getMaxHealth());
      }
      this.setHealth(mother.getHealth());
      if (mother.hasData(Mobs.LEVEL)) {
         this.setData(Mobs.LEVEL, mother.getData(Mobs.LEVEL));
      }
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
      super.onSyncedDataUpdated(key);
      if (WIDE.equals(key)) {
         this.refreshDimensions();
      }
   }

   @Override
   public EntityDimensions getDefaultDimensions(Pose pose) {
      float wide = this.entityData.get(WIDE);
      return EntityDimensions.fixed(wide, wide);
   }

   /** Its middle goes here. */
   void middle(Vec3 at) {
      this.setPos(at.x, Math.max(at.y - this.getBbHeight() / 2, this.mother.getY() + 0.02), at.z);
   }

   @Override
   public void tick() {
      if (!this.level().isClientSide) {
         if (this.mother == null || this.mother.isRemoved() || !this.mother.isAlive()) {
            this.discard();
            return;
         }
         if (this.tickCount % 4 == 0 && this.getHealth() != this.mother.getHealth()) {
            this.setHealth(this.mother.getHealth());
         }
         this.invulnerableTime = this.mother.invulnerableTime;
      }
      this.baseTick();
      if (this.level().isClientSide && this.lerpLeft > 0) {
         double by = 1.0 / this.lerpLeft--;
         this.setPos(this.getX() + (this.toX - this.getX()) * by, this.getY() + (this.toY - this.getY()) * by, this.getZ() + (this.toZ - this.getZ()) * by);
      }
   }

   private int lerpLeft;
   private double toX, toY, toZ;

   @Override
   public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps) {
      this.toX = x;
      this.toY = y;
      this.toZ = z;
      this.lerpLeft = Math.max(1, steps);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return !this.level().isClientSide && this.mother != null && this.mother.isAlive() && this.mother.struck(this, source, amount);
   }

   @Override
   public boolean isInWall() {
      return false;
   }

   @Override
   public boolean isPushable() {
      return false;
   }

   @Override
   protected void pushEntities() {
   }

   @Override
   protected void doPush(Entity entity) {
   }

   @Override
   public void knockback(double strength, double x, double z) {
   }

   @Override
   public void setDeltaMovement(Vec3 motion) {
      super.setDeltaMovement(Vec3.ZERO);
   }

   @Override
   public boolean canBeAffected(MobEffectInstance effect) {
      return false;
   }

   @Override
   public boolean isOnFire() {
      return false;
   }

   @Override
   public boolean canChangeDimensions(Level from, Level to) {
      return false;
   }

   @Override
   public boolean shouldBeSaved() {
      return false;
   }

   @Override
   public Iterable<ItemStack> getArmorSlots() {
      return List.of();
   }

   @Override
   public ItemStack getItemBySlot(EquipmentSlot slot) {
      return ItemStack.EMPTY;
   }

   @Override
   public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
   }

   @Override
   public HumanoidArm getMainArm() {
      return HumanoidArm.RIGHT;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
   }
}
