package com.sololeveling;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;

/** A block a creature has picked up and thrown: a copy, so the world stays whole. Made by {@link Fight#hurl}. */
public final class Hurled extends ThrowableProjectile {
   public static final double GRAVITY = 0.06;
   private static final EntityDataAccessor<BlockState> WHAT = SynchedEntityData.defineId(Hurled.class, EntityDataSerializers.BLOCK_STATE);
   private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(Hurled.class, EntityDataSerializers.FLOAT);
   private float amount;
   private double radius;
   private Wounds.Kind wound;
   /** Runs where it lands, after the hurt. */
   public java.util.function.Consumer<net.minecraft.world.phys.Vec3> landed;

   public Hurled(EntityType<? extends Hurled> type, Level level) {
      super(type, level);
   }

   Hurled(Mob by, BlockState what, float size, float amount, double radius, Wounds.Kind wound) {
      this(Deep.HURLED.get(), by.level());
      this.setOwner(by);
      this.entityData.set(WHAT, what.isAir() ? Blocks.COBBLESTONE.defaultBlockState() : what);
      this.entityData.set(SIZE, size);
      this.amount = amount;
      this.radius = radius;
      this.wound = wound;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      builder.define(WHAT, Blocks.COBBLESTONE.defaultBlockState()).define(SIZE, 1.0F);
   }

   public BlockState what() {
      return this.entityData.get(WHAT);
   }

   public float size() {
      return this.entityData.get(SIZE);
   }

   @Override
   protected double getDefaultGravity() {
      return GRAVITY;
   }

   @Override
   protected boolean canHitEntity(Entity entity) {
      return entity instanceof ServerPlayer player && Fight.fair(player) && super.canHitEntity(entity);
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.level().isClientSide && (this.tickCount > 120 || !(this.getOwner() instanceof Mob mob) || !mob.isAlive())) {
         this.discard();
      }
   }

   @Override
   protected void onHit(HitResult hit) {
      super.onHit(hit);
      if (!(this.level() instanceof ServerLevel level) || !(this.getOwner() instanceof Mob mob)) {
         return;
      }
      ServerPlayer struck = hit instanceof net.minecraft.world.phys.EntityHitResult one && one.getEntity() instanceof ServerPlayer player ? player : null;
      if (struck != null) {
         if (Fight.hurt(struck, this.damageSources().mobProjectile(this, mob), this.amount)) {
            Fight.throwBack(struck, this.getX() - this.getDeltaMovement().x * 4.0, this.getZ() - this.getDeltaMovement().z * 4.0, Fight.blocks(mob), 0.4);
            if (this.wound != null) {
               Wounds.add(struck, this.wound, mob, 1);
            }
         }
      }
      for (ServerPlayer player : java.util.List.copyOf(level.players())) {
         double d = player.position().distanceTo(this.position());
         if (player != struck && Fight.fair(player) && d < this.radius + Fight.SPLASH
            && Fight.hurt(player, Fight.area(mob), this.amount * (d < this.radius ? Fight.EDGE_SHARE : Fight.SPLASH_SHARE))) {
            Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(mob) * 0.5, 0.35);
         }
      }
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, this.what()), this.getX(), this.getY() + 0.3, this.getZ(), 30 + (int)(this.size() * 20), 0.5, 0.4, 0.5, 0.15);
      var sound = this.what().getSoundType();
      level.playSound(null, this.getX(), this.getY(), this.getZ(), sound.getBreakSound(), SoundSource.HOSTILE, 1.6F, 0.7F);
      if (this.landed != null) {
         this.landed.accept(this.position());
      }
      this.discard();
   }

   @Override
   public boolean shouldBeSaved() {
      return false;
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag tag) {
   }
}
