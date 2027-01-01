package com.huntercampaign.chapters;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Things of this chapter one can put a hand to: Orla's jars of dye, the book, the phial, the plug. Gone with the game that made them. */
public final class Chapter3Thing extends Entity {
   public static final int JAR = 0, BOOK = 1, PHIAL = 2, PLUG = 3, SLEEPER = 4, TIN = 5, PEGS = 6, ELL = 7;
   public static final int RED = 0xC8242F, BLUE = 0x2F5FC0, YELLOW = 0xEDB41F, GREEN = 0x3F9A46, ASH = 0x3A3836;
   private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(Chapter3Thing.class, EntityDataSerializers.INT), COLOR = SynchedEntityData.defineId(Chapter3Thing.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> SPENT = SynchedEntityData.defineId(Chapter3Thing.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<String> LABEL = SynchedEntityData.defineId(Chapter3Thing.class, EntityDataSerializers.STRING);
   private int back;

   public Chapter3Thing(EntityType<? extends Chapter3Thing> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.setNoGravity(true);
   }

   /** who: the name a scene asks for; label: what one reads over it. Not in the world yet. */
   static Chapter3Thing of(ServerLevel level, int kind, int color, String who, String label) {
      Chapter3Thing one = new Chapter3Thing(Chapter3.THING.get(), level);
      one.entityData.set(KIND, kind);
      one.entityData.set(COLOR, color);
      one.entityData.set(LABEL, label);
      one.getPersistentData().putString("campaign.who", who);
      return one;
   }

   static Chapter3Thing make(ServerLevel level, int kind, int color, String who, String label, Vec3 at, float yaw) {
      Chapter3Thing one = of(level, kind, color, who, label);
      one.moveTo(at.x, at.y, at.z, yaw, 0.0F);
      level.addFreshEntity(one);
      return one;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      builder.define(KIND, 0).define(COLOR, 0xFFFFFF).define(SPENT, false).define(LABEL, "");
   }

   public int kind() {
      return this.entityData.get(KIND);
   }

   public int color() {
      return this.entityData.get(COLOR);
   }

   public boolean spent() {
      return this.entityData.get(SPENT);
   }

   public String label() {
      return this.entityData.get(LABEL);
   }

   /** Thrown: another stands there after so many ticks. */
   void spend(int ticks) {
      this.entityData.set(SPENT, true);
      this.back = ticks;
   }

   @Override
   protected Component getTypeName() {
      return Component.literal(this.label());
   }

   @Override
   public void tick() {
      this.baseTick();
      if (!this.level().isClientSide && this.spent() && --this.back <= 0) {
         this.entityData.set(SPENT, false);
      }
   }

   @Override
   public boolean isPickable() {
      return !this.isRemoved() && !this.spent() && this.kind() != SLEEPER;
   }

   @Override
   public boolean canBeHitByProjectile() {
      return false;
   }

   @Override
   public boolean skipAttackInteraction(Entity by) {
      return true;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return false;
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
