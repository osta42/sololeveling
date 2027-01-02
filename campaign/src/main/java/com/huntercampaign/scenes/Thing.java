package com.huntercampaign.scenes;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Something that lies about in a scene and can be taken or used: a sword in the ditch, a sack, a letter. Gone with its scene; never saved. */
public final class Thing extends Entity {
   private static final EntityDataAccessor<ItemStack> ITEM = SynchedEntityData.defineId(Thing.class, EntityDataSerializers.ITEM_STACK);
   private static final EntityDataAccessor<String> LABEL = SynchedEntityData.defineId(Thing.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Integer> HOW = SynchedEntityData.defineId(Thing.class, EntityDataSerializers.INT);
   /** Flat on the ground, leaning on something, lying as a block lies, not seen at all, or a flour sack. */
   public static final int FLAT = 0, LEANS = 1, BLOCK = 2, HIDDEN = 3, SACK = 4;
   private String what = "";
   private boolean touched;

   public Thing(EntityType<? extends Thing> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.setNoGravity(true);
   }

   /** what: the name a scene asks for ({@link Play#used}); label: what the hunter reads when looking at it. */
   public static Thing of(Level level, String what, ItemStack item, String label, int how) {
      Thing one = new Thing(Props.THING.get(), level);
      one.what = what;
      one.entityData.set(ITEM, item);
      one.entityData.set(LABEL, label);
      one.entityData.set(HOW, how);
      return one;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      builder.define(ITEM, ItemStack.EMPTY).define(LABEL, "").define(HOW, 0);
   }

   /** Somebody has used it since this was last asked. */
   boolean touched() {
      boolean was = this.touched;
      this.touched = false;
      return was;
   }

   void touch() {
      this.touched = true;
   }

   String what() {
      return this.what;
   }

   public ItemStack item() {
      return this.entityData.get(ITEM);
   }

   public String label() {
      return this.entityData.get(LABEL);
   }

   public int how() {
      return this.entityData.get(HOW);
   }

   @Override
   protected Component getTypeName() {
      return Component.literal(this.label());
   }

   @Override
   public void tick() {
      this.baseTick();
   }

   @Override
   public boolean isPickable() {
      return !this.isRemoved() && !this.label().isEmpty();
   }

   @Override
   public boolean canBeHitByProjectile() {
      return false;
   }

   @Override
   public boolean skipAttackInteraction(Entity by) {
      if (by instanceof ServerPlayer hunter) {
         Stage.used(hunter, this); // a blow is as good as a hand
      }
      return true;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return false;
   }

   @Override
   public InteractionResult interact(Player player, InteractionHand hand) {
      if (hand != InteractionHand.MAIN_HAND) {
         return InteractionResult.PASS;
      }
      if (player instanceof ServerPlayer hunter) {
         Stage.used(hunter, this);
      }
      return InteractionResult.sidedSuccess(this.level().isClientSide);
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag tag) {
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag tag) {
   }
}
