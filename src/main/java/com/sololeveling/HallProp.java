package com.sololeveling;

import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * What a hall has that blocks cannot make: its jars, statues, gears, beds and crystal, drawn whole by one entity in its
 * middle; the lift's car where it stands on a floor; and the tubes that keep the First Patient alive, which can be cut.
 */
public class HallProp extends Entity {
   public static final int THEATRE = Halls.THEATRE, CATHEDRAL = Halls.CATHEDRAL, VOID = Halls.VOID, CAR = 4, FEED = 5, ANCHOR = 6, STRIKE = 7, HAND = 8, SPIKE = 9;
   /** What a car does that comes down to an island after the last fight: hanging lower and lower; standing there. Any other state is a floor's own car. */
   public static final int LOWERING = 1000, LOWERED = 1001;
   private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(HallProp.class, EntityDataSerializers.INT);
   /** What the prop is doing: a hall's parts broken or struck, a car's gate, a tube's side. */
   private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(HallProp.class, EntityDataSerializers.INT);
   /** The game time (low bits) the state last changed. */
   private static final EntityDataAccessor<Integer> SINCE = SynchedEntityData.defineId(HallProp.class, EntityDataSerializers.INT);
   /** Cuts a tube still needs. */
   private int whole = 6;
   /** Ticks a passing thing (a blow from above, a hand, a spike) has left; -1 stays. */
   private int life = -1;

   public HallProp(EntityType<? extends HallProp> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.noCulling = true;
   }

   static HallProp place(ServerLevel level, int kind, double x, double y, double z, int state) {
      HallProp prop = Deep.PROP.get().create(level);
      prop.entityData.set(KIND, kind);
      prop.state(state);
      prop.moveTo(x, y, z, 0.0F, 0.0F);
      level.addFreshEntity(prop);
      return prop;
   }

   /** One that goes by itself after this many ticks. */
   static HallProp passing(ServerLevel level, int kind, double x, double y, double z, int state, int ticks) {
      HallProp prop = place(level, kind, x, y, z, state);
      prop.life = ticks;
      return prop;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      builder.define(KIND, 0).define(STATE, 0).define(SINCE, 0);
   }

   public int kind() {
      return this.entityData.get(KIND);
   }

   public int state() {
      return this.entityData.get(STATE);
   }

   void state(int state) {
      this.entityData.set(STATE, state);
      this.entityData.set(SINCE, (int)this.level().getGameTime());
   }

   /** Ticks since the state changed. */
   public float since(float partial) {
      return (int)this.level().getGameTime() - this.entityData.get(SINCE) + partial;
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
      super.onSyncedDataUpdated(key);
      if (KIND.equals(key)) {
         this.refreshDimensions();
      }
   }

   @Override
   public net.minecraft.world.entity.EntityDimensions getDimensions(net.minecraft.world.entity.Pose pose) {
      return switch (this.kind()) {
         case CAR -> net.minecraft.world.entity.EntityDimensions.fixed(1.2F, 2.4F);
         case FEED -> net.minecraft.world.entity.EntityDimensions.fixed(1.8F, 5.0F);
         case ANCHOR -> net.minecraft.world.entity.EntityDimensions.fixed(2.4F, 5.0F);
         default -> net.minecraft.world.entity.EntityDimensions.fixed(0.5F, 0.5F);
      };
   }

   /** A car sent down after the last fight, on a chain that goes up into the dark. */
   public boolean sent() {
      return this.kind() == CAR && this.state() >= LOWERING;
   }

   /** The halls reach far past their entity: culling mods are told so. */
   @Override
   public AABB getBoundingBoxForCulling() {
      return this.getBoundingBox().inflate(this.kind() <= VOID || this.sent() ? 200.0 : 40.0);
   }

   @Override
   public boolean shouldRenderAtSqrDistance(double distance) {
      return distance < (this.kind() <= VOID ? 400.0 * 400.0 : 160.0 * 160.0);
   }

   @Override
   public boolean isPickable() {
      return this.kind() >= CAR && this.kind() <= ANCHOR;
   }

   /** The dial in a car on a floor takes whoever stands with it back up. */
   @Override
   public InteractionResult interact(Player player, InteractionHand hand) {
      if (this.kind() != CAR || hand != InteractionHand.MAIN_HAND) {
         return InteractionResult.PASS;
      }
      if (player instanceof ServerPlayer hunter && this.state() != LOWERING) {
         Ride.up(hunter, this);
      }
      return InteractionResult.sidedSuccess(this.level().isClientSide);
   }

   /** A tube is cut with six blows, of any weapon. */
   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!(this.level() instanceof ServerLevel level) || !this.isAttackable() || !(source.getEntity() instanceof ServerPlayer) || this.invulnerableTime > 0 || this.isRemoved()) {
         return false;
      }
      this.invulnerableTime = 6;
      double y = this.getY() + 1.6;
      Fx.shards(level, this.getX(), y, this.getZ(), 14, 0.4, 0.3, 0xB060FF);
      level.playSound(null, this.blockPosition(), net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_HIT, net.minecraft.sounds.SoundSource.HOSTILE, 1.5F, 0.6F + 0.1F * this.whole);
      if (--this.whole <= 0) {
         Fx.ring(level, this.getX(), y, this.getZ(), 0xB060FF);
         Fx.shards(level, this.getX(), y, this.getZ(), 60, 0.8, 0.6, 0xB060FF);
         level.playSound(null, this.blockPosition(), net.minecraft.sounds.SoundEvents.GLASS_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 3.0F, 0.6F);
         this.discard();
      } else {
         this.state(this.state());
      }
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
   public boolean isAttackable() {
      return this.kind() >= FEED && this.kind() <= ANCHOR;
   }

   @Override
   public boolean isIgnoringBlockTriggers() {
      return true;
   }

   @Override
   public boolean shouldBeSaved() {
      // a floor is built anew when it is next entered
      return false;
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag tag) {
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag tag) {
   }

   static HallProp near(ServerLevel level, int kind, BlockPos at, double reach) {
      for (HallProp prop : level.getEntitiesOfClass(HallProp.class, new AABB(at).inflate(reach))) {
         if (prop.kind() == kind) {
            return prop;
         }
      }
      return null;
   }
}
