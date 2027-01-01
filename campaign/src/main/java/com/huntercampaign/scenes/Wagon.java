package com.huntercampaign.scenes;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Tess's cart with its cover and its one lantern, or the toll's handcart. It goes where its scene puts it; whoever sits on it
 * looks about freely and cannot fall off. Drawn by client/SceneWagonRender out of the game's own blocks.
 */
public final class Wagon extends Entity {
   public static final int CART = 0, HAND = 1;
   private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(Wagon.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> LOAD = SynchedEntityData.defineId(Wagon.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> TIPS = SynchedEntityData.defineId(Wagon.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> LEANT = SynchedEntityData.defineId(Wagon.class, EntityDataSerializers.INT);
   /** Nobody gets down while it is moving. */
   boolean locked;
   // what the picture reads
   public float rolled, rolledO, tip, tipO;
   private int leantAt = -1000, steps;
   private double toX, toY, toZ, toYaw, toPitch;

   public Wagon(EntityType<? extends Wagon> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.setNoGravity(true);
   }

   public static Wagon of(Level level, int kind, int load) {
      Wagon one = new Wagon(Props.WAGON.get(), level);
      one.entityData.set(KIND, kind);
      one.entityData.set(LOAD, load);
      return one;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      builder.define(KIND, 0).define(LOAD, 0).define(TIPS, 0.0F).define(LEANT, 0);
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
      super.onSyncedDataUpdated(key);
      if (LEANT.equals(key) && this.entityData.get(LEANT) > 0) {
         this.leantAt = this.tickCount;
      }
   }

   public int kind() {
      return this.entityData.get(KIND);
   }

   /** How many sacks are on it. */
   public int load() {
      return this.entityData.get(LOAD);
   }

   void load(int sacks) {
      this.entityData.set(LOAD, sacks);
   }

   /** How far it has gone over on its side, in degrees. */
   void tips(float degrees) {
      this.entityData.set(TIPS, degrees);
   }

   /** The flame leans, and stands up again. */
   void lean() {
      this.entityData.set(LEANT, this.entityData.get(LEANT) + 1);
   }

   public float sinceLean(float partial) {
      return this.tickCount - this.leantAt + partial;
   }

   @Override
   public void tick() {
      this.baseTick();
      if (this.level().isClientSide) {
         Vec3 was = this.position();
         if (this.steps > 0) {
            this.lerpPositionAndRotationStep(this.steps, this.toX, this.toY, this.toZ, this.toYaw, this.toPitch);
            this.steps--;
         }
         Vec3 gone = this.position().subtract(was);
         this.rolledO = this.rolled;
         this.rolled += (float)(gone.horizontalDistance() * Math.signum(gone.dot(Vec3.directionFromRotation(0.0F, this.getYRot())) + 1.0E-6));
         this.tipO = this.tip;
         this.tip = Mth.approach(this.tip, this.entityData.get(TIPS), 9.0F);
      }
   }

   @Override
   public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps) {
      this.toX = x;
      this.toY = y;
      this.toZ = z;
      this.toYaw = yaw;
      this.toPitch = pitch;
      this.steps = 3;
   }

   @Override
   public double lerpTargetX() {
      return this.steps > 0 ? this.toX : this.getX();
   }

   @Override
   public double lerpTargetY() {
      return this.steps > 0 ? this.toY : this.getY();
   }

   @Override
   public double lerpTargetZ() {
      return this.steps > 0 ? this.toZ : this.getZ();
   }

   // ---------------------------------------------------------------- the bench

   @Override
   protected boolean canAddPassenger(Entity one) {
      return this.kind() == CART && this.getPassengers().size() < 2;
   }

   /** The hunter on the left of the bench, Tess with the reins on the right. */
   @Override
   protected void positionRider(Entity rider, MoveFunction move) {
      boolean left = rider instanceof Player;
      Vec3 seat = new Vec3(left ? 0.42 : -0.42, 0.92, 0.55).yRot(-this.getYRot() * Mth.DEG_TO_RAD).add(this.position());
      move.accept(rider, seat.x, seat.y, seat.z);
      if (!left) {
         rider.setYRot(this.getYRot());
         rider.setYBodyRot(this.getYRot());
      }
   }

   @Override
   public Vec3 getDismountLocationForPassenger(net.minecraft.world.entity.LivingEntity rider) {
      return rider.position();
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag tag) {
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag tag) {
   }
}
