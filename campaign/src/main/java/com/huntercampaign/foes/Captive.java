package com.huntercampaign.foes;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** A plain stand-in for one of the people on the chain, until the townspeople have bodies of their own ({@link Shed#bodies}). */
public final class Captive extends PathfinderMob {
   private static final EntityDataAccessor<Integer> LOOK = SynchedEntityData.defineId(Captive.class, EntityDataSerializers.INT);

   public Captive(EntityType<? extends Captive> type, Level level) {
      super(type, level);
      this.setPersistenceRequired();
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(LOOK, 0);
   }

   /** Which of a few hair and shirt colours. */
   public int look() {
      return this.entityData.get(LOOK);
   }

   public void look(int look) {
      this.entityData.set(LOOK, look);
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 8.0F));
   }

   @Override
   public boolean removeWhenFarAway(double distance) {
      return false;
   }

   @Override
   public boolean isPushable() {
      return false;
   }

   @Override
   protected Component getTypeName() {
      return Component.translatableWithFallback(this.getType().getDescriptionId(), "Slate cutter");
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("Look", this.look());
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.look(tag.getInt("Look"));
   }
}
