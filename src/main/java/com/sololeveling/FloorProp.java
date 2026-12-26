package com.sololeveling;

import java.util.function.BiConsumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * One of a floor's shapes standing in it ({@link FloorPlan#shape}): furniture, machinery, the one great thing. A shape
 * named {@code fNN/hall} is the floor's own fittings drawn whole from its middle, however far they reach: use it for all
 * that does not move alone, since one entity with many parts is far cheaper than many entities. It has no body: where
 * hunters must not walk through it, lay {@code WALL} in {@link FloorPlan#build}.
 */
public class FloorProp extends Entity {
   private static final EntityDataAccessor<String> SHAPE = SynchedEntityData.defineId(FloorProp.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(FloorProp.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> SINCE = SynchedEntityData.defineId(FloorProp.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(FloorProp.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> WIDE = SynchedEntityData.defineId(FloorProp.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> HIGH = SynchedEntityData.defineId(FloorProp.class, EntityDataSerializers.FLOAT);
   private BiConsumer<FloorProp, ServerPlayer> touched;
   private int life = -1;

   public FloorProp(EntityType<? extends FloorProp> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.noCulling = true;
   }

   static FloorProp place(ServerLevel level, String shape, double x, double y, double z, float yaw, float size, int state) {
      FloorProp prop = Deep.THING.get().create(level);
      prop.entityData.set(SHAPE, shape);
      prop.entityData.set(SIZE, size);
      prop.state(state);
      prop.moveTo(x, y, z, yaw, 0.0F);
      level.addFreshEntity(prop);
      return prop;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      builder.define(SHAPE, "").define(STATE, 0).define(SINCE, 0).define(SIZE, 1.0F).define(WIDE, 0.0F).define(HIGH, 0.0F);
   }

   /** The full name of what is drawn, {@code fNN/name}. */
   public String shape() {
      return this.entityData.get(SHAPE);
   }

   public boolean hall() {
      return this.shape().endsWith("/hall");
   }

   /** The floor or gate it belongs to, or null. */
   public FloorPlan plan() {
      String shape = this.shape();
      return shape.length() < 4 ? null : FloorPlan.byCode(shape.substring(0, 3));
   }

   public int state() {
      return this.entityData.get(STATE);
   }

   /** What it does now; its art sees when that began ({@link #since}). */
   public void state(int state) {
      this.entityData.set(STATE, state);
      this.entityData.set(SINCE, (int)this.level().getGameTime());
   }

   /** Ticks since the state changed. */
   public float since(float partial) {
      return Math.max(0.0F, (int)this.level().getGameTime() - this.entityData.get(SINCE) + partial);
   }

   public float size() {
      return this.entityData.get(SIZE);
   }

   public FloorProp size(float size) {
      this.entityData.set(SIZE, size);
      return this;
   }

   /** Goes by itself after this many ticks. */
   public FloorProp passing(int ticks) {
      this.life = ticks;
      return this;
   }

   void touchable(float wide, float high, BiConsumer<FloorProp, ServerPlayer> touched) {
      this.touched = touched;
      this.entityData.set(WIDE, wide);
      this.entityData.set(HIGH, high);
      this.refreshDimensions();
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
      super.onSyncedDataUpdated(key);
      if (WIDE.equals(key) || HIGH.equals(key)) {
         this.refreshDimensions();
      }
   }

   @Override
   public EntityDimensions getDimensions(Pose pose) {
      float wide = this.entityData.get(WIDE);
      return wide > 0.0F ? EntityDimensions.fixed(wide, this.entityData.get(HIGH)) : EntityDimensions.fixed(0.5F, 0.5F);
   }

   private double reach() {
      FloorPlan plan = this.plan();
      String shape = this.shape();
      return plan == null ? 24.0 : plan.reach(shape.substring(shape.indexOf('/') + 1));
   }

   @Override
   public AABB getBoundingBoxForCulling() {
      return this.getBoundingBox().inflate(this.hall() ? 250.0 : this.reach());
   }

   @Override
   public boolean shouldRenderAtSqrDistance(double distance) {
      return distance < (this.hall() ? 400.0 * 400.0 : 200.0 * 200.0);
   }

   @Override
   public boolean isPickable() {
      return this.entityData.get(WIDE) > 0.0F;
   }

   @Override
   public boolean isAttackable() {
      return this.isPickable();
   }

   @Override
   public InteractionResult interact(Player player, InteractionHand hand) {
      if (!this.isPickable() || hand != InteractionHand.MAIN_HAND) {
         return InteractionResult.PASS;
      }
      if (player instanceof ServerPlayer hunter && this.touched != null) {
         this.touched.accept(this, hunter);
      }
      return InteractionResult.sidedSuccess(this.level().isClientSide);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (this.touched == null || this.isRemoved() || this.invulnerableTime > 0 || !(source.getEntity() instanceof ServerPlayer hunter)) {
         return false;
      }
      this.invulnerableTime = 6;
      this.touched.accept(this, hunter);
      return true;
   }

   @Override
   public void tick() {
      if (this.invulnerableTime > 0) {
         this.invulnerableTime--;
      }
      if (this.life > 0 && !this.level().isClientSide && --this.life == 0) {
         this.discard();
      }
   }

   @Override
   public boolean isIgnoringBlockTriggers() {
      return true;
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
