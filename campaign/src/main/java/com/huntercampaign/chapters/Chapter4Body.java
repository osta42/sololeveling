package com.huntercampaign.chapters;

import com.huntercampaign.people.Posed;
import com.huntercampaign.people.Stance;
import com.huntercampaign.places.Spots;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

/** What Greer and the people of the yard have in common: a body of the people's own kind, a way of walking, and nobody dies. Never saved: the chapter sets them down again. */
abstract class Chapter4Body extends PathfinderMob implements Posed {
   private static final EntityDataAccessor<String> WHO = SynchedEntityData.defineId(Chapter4Body.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Integer> STANCE = SynchedEntityData.defineId(Chapter4Body.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> GONE = SynchedEntityData.defineId(Chapter4Body.class, EntityDataSerializers.BOOLEAN);
   private Stance last = Stance.STAND, shown = Stance.STAND;
   private int since = -100;
   protected int began;

   // where they are told to go
   private Vec3 to, was, eyesAt, stood;
   private float facing;
   private double pace = 1.0;
   private Stance then = Stance.STAND;
   private Entity eyesOn;
   private int again, stuck;

   Chapter4Body(EntityType<? extends Chapter4Body> type, Level level) {
      super(type, level);
      this.setPersistenceRequired();
      this.xpReward = 0;
      this.setPathfindingMalus(PathType.DANGER_FIRE, 16.0F);
      this.setPathfindingMalus(PathType.DAMAGE_FIRE, -1.0F);
      this.setPathfindingMalus(PathType.LAVA, -1.0F);
      this.getNavigation().setMaxVisitedNodesMultiplier(3.0F);
   }

   static AttributeSupplier.Builder attributes(double health) {
      return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, health).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 64.0).add(Attributes.STEP_HEIGHT, 1.1)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.SAFE_FALL_DISTANCE, 256.0).add(Attributes.ATTACK_DAMAGE, 6.0);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(WHO, "greer").define(STANCE, 0).define(GONE, false);
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            Chapter4Body me = Chapter4Body.this;
            double dx = me.getX() - me.xo, dz = me.getZ() - me.zo;
            if (!me.stance().fights() && dx * dx + dz * dz > 2.5E-6) {
               super.clientTick();
            } else {
               me.yBodyRot = Mth.approachDegrees(me.yBodyRot, me.getYRot(), me.stance().fights() ? 40.0F : 14.0F);
               if (!me.level().isClientSide) {
                  me.yHeadRot = Mth.rotateIfNecessary(me.yHeadRot, me.yBodyRot, 70.0F);
               }
            }
         }
      };
   }

   // ---------------------------------------------------------------- what the model reads

   @Override
   public String who() {
      return this.entityData.get(WHO);
   }

   void who(String who) {
      this.entityData.set(WHO, who);
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
      super.onSyncedDataUpdated(key);
      if (STANCE.equals(key) && this.level().isClientSide) {
         this.last = this.shown;
         this.shown = this.stance();
         this.since = this.tickCount < 2 ? -100 : this.tickCount;
      }
   }

   @Override
   public Stance stance() {
      return Stance.values()[Math.floorMod(this.entityData.get(STANCE), Stance.values().length)];
   }

   @Override
   public Stance was() {
      return this.last;
   }

   @Override
   public float since(float partial) {
      return this.tickCount - this.since + partial;
   }

   @Override
   public boolean gone() {
      return this.entityData.get(GONE);
   }

   void gone(boolean gone) {
      if (gone != this.gone()) {
         this.entityData.set(GONE, gone);
      }
   }

   /** A stance, begun now even if it is the same again. */
   public void show(Stance stance) {
      this.entityData.set(STANCE, stance.ordinal(), true);
      this.began = this.tickCount;
   }

   protected final int held() {
      return this.tickCount - this.began;
   }

   private void quietly(Stance stance) {
      if (this.stance() != stance) {
         this.show(stance);
      }
   }

   @Override
   protected Component getTypeName() {
      return Component.literal(Chapter4Hand.NAMES.getOrDefault(this.who(), "One of the yard"));
   }

   // ---------------------------------------------------------------- what they can be told

   final void walk(Vec3 at, float yaw, double pace, Stance then) {
      this.rise();
      this.to = at;
      this.facing = yaw;
      this.pace = pace;
      this.then = then;
      this.eyesOn = null;
      this.eyesAt = null;
      this.again = this.stuck = 0;
      this.was = null;
      if (this.stance() != Stance.CARRY || then != Stance.CARRY) {
         this.quietly(then == Stance.CARRY ? Stance.CARRY : Stance.STAND);
      }
   }

   final void walk(Spots.Spot spot, double pace) {
      this.walk(spot.at(), spot.yaw(), pace, Stance.STAND);
   }

   final void place(Spots.Spot spot) {
      this.place(spot, Stance.STAND);
   }

   final void place(Spots.Spot spot, Stance stance) {
      this.rise();
      this.to = null;
      this.eyesOn = null;
      this.eyesAt = null;
      this.facing = spot.yaw();
      this.getNavigation().stop();
      this.setDeltaMovement(Vec3.ZERO);
      this.moveTo(spot.at().x, spot.at().y, spot.at().z, spot.yaw(), 0.0F);
      this.turned(spot.yaw());
      this.hold(stance);
   }

   final void look(Entity at) {
      this.eyesOn = at;
      this.eyesAt = null;
   }

   final void look(Vec3 at) {
      this.eyesOn = null;
      this.eyesAt = at;
   }

   final void hold(Stance stance) {
      this.then = stance;
      if (this.to == null) {
         if (stance.seated()) {
            this.sit();
         } else {
            this.rise();
         }
         this.quietly(stance);
      }
   }

   final boolean there() {
      return this.to == null;
   }

   final void halt() {
      this.to = null;
      this.getNavigation().stop();
      this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0);
   }

   private void sit() {
      BlockPos p = this.blockPosition();
      for (BlockPos q : new BlockPos[] {p, p.below()}) {
         BlockState state = this.level().getBlockState(q);
         if (state.getBlock() instanceof StairBlock) {
            if (this.stood == null) {
               this.stood = this.position();
            }
            this.setNoGravity(true);
            this.setDeltaMovement(Vec3.ZERO);
            this.setPos(q.getX() + 0.5, q.getY() + 0.5, q.getZ() + 0.5);
            return;
         }
      }
   }

   private void rise() {
      if (this.stood != null) {
         this.setPos(this.stood);
         this.stood = null;
      }
      this.setNoGravity(false);
   }

   final void turned(float yaw) {
      this.setYRot(yaw);
      this.setYBodyRot(yaw);
      this.setYHeadRot(yaw);
   }

   static float yaw(Vec3 from, Vec3 to) {
      return (float)Math.toDegrees(Math.atan2(to.z - from.z, to.x - from.x)) - 90.0F;
   }

   final void turn(Vec3 to, float most) {
      this.turned(Mth.approachDegrees(this.getYRot(), yaw(this.position(), to), most));
   }

   // ---------------------------------------------------------------- each tick

   /** Walks, or stands as told. */
   protected final void obey() {
      if (this.to != null) {
         double flat = Math.hypot(this.to.x - this.getX(), this.to.z - this.getZ()), dy = Math.abs(this.to.y - this.getY()), speed = 0.72 * Math.sqrt(this.pace);
         if (flat < 0.35 && dy < 1.4) {
            this.halt();
            this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
            this.hold(this.then);
            return;
         }
         if (flat < 1.5 && dy < 1.4) {
            this.getNavigation().stop();
            this.getMoveControl().setWantedPosition(this.to.x, this.to.y, this.to.z, speed);
         } else if (--this.again <= 0) {
            this.again = 20;
            this.getNavigation().moveTo(this.to.x, this.to.y, this.to.z, speed);
         }
         if (this.tickCount % 20 == 0) {
            this.stuck = this.was != null && this.was.distanceToSqr(this.position()) < 0.16 ? this.stuck + 1 : Math.max(0, this.stuck - 1);
            this.was = this.position();
            if (this.stuck >= 4) {
               this.teleportTo(this.to.x, this.to.y, this.to.z);
            }
         }
         return;
      }
      Vec3 at = this.eyesOn != null && !this.eyesOn.isRemoved() ? this.eyesOn.getEyePosition() : this.eyesAt;
      if (at != null) {
         this.getLookControl().setLookAt(at.x, at.y, at.z, 20.0F, 40.0F);
         this.facing = yaw(this.position(), at);
      }
      if (!this.stance().seated()) {
         float turned = Mth.approachDegrees(this.getYRot(), this.facing, 14.0F);
         this.setYRot(turned);
         this.setYBodyRot(turned);
         if (at == null) {
            this.setYHeadRot(turned);
         }
      }
   }

   // ---------------------------------------------------------------- nobody here dies

   @Override
   public InteractionResult mobInteract(Player player, InteractionHand hand) {
      if (hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer hunter && !this.gone()) {
         Chapter4Use.used(hunter, this.who());
      }
      return InteractionResult.sidedSuccess(this.level().isClientSide);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurt(source, amount);
   }

   /** For the one who does fight. */
   protected final boolean reallyHurt(DamageSource source, float amount) {
      return super.hurt(source, amount);
   }

   @Override
   public boolean shouldBeSaved() {
      return false;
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
   public boolean isPickable() {
      return super.isPickable() && !this.gone();
   }

   @Override
   public boolean canBeLeashed() {
      return false;
   }

   @Override
   public boolean fireImmune() {
      return true;
   }

   @Override
   protected boolean shouldDespawnInPeaceful() {
      return false;
   }
}
