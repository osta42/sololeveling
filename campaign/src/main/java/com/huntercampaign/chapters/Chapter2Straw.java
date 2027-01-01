package com.huntercampaign.chapters;

import com.huntercampaign.places.Spots;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** A straw person in somebody's Sunday clothes: in a field, at the table, or standing about with a plate before its face. */
public final class Chapter2Straw extends Mob {
   /** Arms out with the left one up or the right one, sitting, standing, a plate held before the face. */
   public static final int FIELD = 0, FIELD_OTHER = 1, SIT = 2, STAND = 3, PLATE = 4;
   private static final EntityDataAccessor<Integer> WEAR = SynchedEntityData.defineId(Chapter2Straw.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> HOW = SynchedEntityData.defineId(Chapter2Straw.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> SCARF = SynchedEntityData.defineId(Chapter2Straw.class, EntityDataSerializers.BOOLEAN);
   private String group = "";
   /** In the fight: whose guest it is, and when it may pinch again. */
   Chapter2Lodger host;
   int wait;

   public Chapter2Straw(EntityType<? extends Chapter2Straw> type, Level level) {
      super(type, level);
      this.setPersistenceRequired();
      this.xpReward = 0;
      this.setNoAi(true);
   }

   static AttributeSupplier.Builder attributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.STEP_HEIGHT, 1.6);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(WEAR, 0).define(HOW, STAND).define(SCARF, false);
   }

   public int wear() {
      return this.entityData.get(WEAR);
   }

   public int how() {
      return this.entityData.get(HOW);
   }

   void how(int how) {
      this.entityData.set(HOW, how);
   }

   public boolean scarf() {
      return this.entityData.get(SCARF);
   }

   void scarf(boolean on) {
      this.entityData.set(SCARF, on);
   }

   // ---------------------------------------------------------------- where they come from

   static Chapter2Straw make(ServerLevel level, Spots.Spot spot, int wear, int how, String group) {
      Chapter2Straw one = new Chapter2Straw(Chapter2.STRAW.get(), level);
      one.entityData.set(WEAR, Math.floorMod(wear, 6));
      one.entityData.set(HOW, how);
      one.group = group;
      one.moveTo(spot.at().x, spot.at().y, spot.at().z, spot.yaw(), 0.0F);
      one.setYBodyRot(spot.yaw());
      one.setYHeadRot(spot.yaw());
      level.addFreshEntity(one);
      return one;
   }

   String group() {
      return this.group;
   }

   static List<Chapter2Straw> of(ServerLevel level, String group) {
      return level.getEntities(Chapter2.STRAW.get(), one -> one.group.equals(group) && !one.isRemoved()).stream().map(one -> (Chapter2Straw)one).toList();
   }

   static void clear(ServerLevel level, String group) {
      of(level, group).forEach(Entity::discard);
   }

   /** Falls apart into what it is made of. */
   void burst() {
      burst((ServerLevel)this.level(), this.position().add(0.0, 1.0, 0.0), 45);
      this.discard();
   }

   static void burst(ServerLevel level, Vec3 at, int much) {
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HAY_BLOCK.defaultBlockState()), at.x, at.y, at.z, much, 0.35, 0.6, 0.35, 0.12);
      level.playSound(null, at.x, at.y, at.z, SoundEvents.GRASS_BREAK, SoundSource.HOSTILE, 1.2F, 0.7F);
   }

   void creep(Vec3 to, double pace) {
      Vec3 by = to.subtract(this.position()).multiply(1.0, 0.0, 1.0);
      if (by.lengthSqr() > 0.04) {
         by = by.normalize().scale(pace);
         this.move(MoverType.SELF, new Vec3(by.x, -0.3, by.z));
      }
      this.face(to);
   }

   void face(Vec3 to) {
      float yaw = (float)Math.toDegrees(Math.atan2(to.z - this.getZ(), to.x - this.getX())) - 90.0F;
      this.setYRot(yaw);
      this.setYBodyRot(yaw);
      this.setYHeadRot(yaw);
   }

   // ---------------------------------------------------------------- what reaches it

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (this.level().isClientSide || source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return super.hurt(source, amount);
      }
      if (source.getEntity() instanceof ServerPlayer one) {
         if (this.host != null) {
            this.host.hit(this, one);
         } else {
            burst((ServerLevel)this.level(), this.position().add(0.0, 1.2, 0.0), 6);
         }
      }
      return false;
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.level().isClientSide && this.group.equals("fight") && (this.host == null || this.host.isRemoved())) {
         this.discard();
      }
   }

   @Override
   public boolean isPushable() {
      return false;
   }

   @Override
   protected void pushEntities() {
   }

   @Override
   public boolean removeWhenFarAway(double distance) {
      return false;
   }

   @Override
   protected boolean shouldDespawnInPeaceful() {
      return false;
   }

   @Override
   public boolean canBeLeashed() {
      return false;
   }

   @Override
   protected void playStepSound(BlockPos at, net.minecraft.world.level.block.state.BlockState on) {
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("wear", this.wear());
      tag.putInt("how", this.how());
      tag.putBoolean("scarf", this.scarf());
      tag.putString("group", this.group);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.entityData.set(WEAR, tag.getInt("wear"));
      this.entityData.set(HOW, tag.getInt("how"));
      this.entityData.set(SCARF, tag.getBoolean("scarf"));
      this.group = tag.getString("group");
      this.setNoAi(true);
   }
}
