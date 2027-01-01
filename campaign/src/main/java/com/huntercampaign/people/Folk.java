package com.huntercampaign.people;

import com.huntercampaign.Talk;
import com.huntercampaign.places.Spots;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

/**
 * Somebody who does not fight. Left alone they live their day ({@link Day}); told something by a scene they do that and nothing
 * else until {@link #free}. What a scene may ask for: {@link #walk}, {@link #place}, {@link #face}, {@link #hold}, {@link #hide},
 * {@link #quiet}, {@link #stay}, {@link #free}; {@link #there} says when it is done. Told things are saved with them.
 */
public final class Folk extends PathfinderMob implements Posed {
   private static final EntityDataAccessor<String> WHO = SynchedEntityData.defineId(Folk.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Integer> STANCE = SynchedEntityData.defineId(Folk.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> GONE = SynchedEntityData.defineId(Folk.class, EntityDataSerializers.BOOLEAN);
   /** A stroll of two blocks a second. The game squares the speed of its walkers; {@link #go} takes the root, so pace 2 is twice as fast. */
   private static final double STROLL = 0.72;

   /** Which one of this name this is: an older one goes (see {@link People}). */
   int serial;
   /** Where they belong when nothing else is known: where they were made. */
   Vec3 anchor = Vec3.ZERO;
   float anchorYaw;
   final Day day = new Day(this);

   // told
   private boolean told, quiet;
   private Vec3 to;
   private float facing;
   private double pace = 1.0;
   private Stance then = Stance.STAND;
   private Entity eyesOn;
   private Vec3 eyesAt;

   // walking
   private Vec3 heading, was, stood;
   private int again, stuck, going;
   /** Where they were five seconds of walking ago. */
   private Vec3 from;

   private ServerPlayer talker;
   private final Map<UUID, Long> greeted = new HashMap<>();

   // what the model reads
   private Stance last = Stance.STAND, shown = Stance.STAND;
   private int since = -100;

   public Folk(EntityType<? extends Folk> type, Level level) {
      super(type, level);
      this.setPersistenceRequired();
      if (this.getNavigation() instanceof GroundPathNavigation ground) {
         ground.setCanOpenDoors(true);
         ground.setCanPassDoors(true);
         ground.setCanFloat(true);
         ground.setMaxVisitedNodesMultiplier(3.0F);
      }
      this.setPathfindingMalus(PathType.DANGER_FIRE, 16.0F);
      this.setPathfindingMalus(PathType.DAMAGE_FIRE, -1.0F);
      this.setPathfindingMalus(PathType.WATER, 12.0F);
      this.setPathfindingMalus(PathType.WATER_BORDER, 4.0F);
   }

   static AttributeSupplier.Builder attributes() {
      return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 64.0).add(Attributes.STEP_HEIGHT, 1.1)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.SAFE_FALL_DISTANCE, 256.0);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(WHO, "").define(STANCE, 0).define(GONE, false);
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new OpenDoorGoal(this, true));
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            Folk me = Folk.this;
            double dx = me.getX() - me.xo, dz = me.getZ() - me.zo;
            if (dx * dx + dz * dz > 2.5E-6) {
               super.clientTick();
            } else { // standing: the body stays as it was put, only the head turns
               me.yBodyRot = Mth.approachDegrees(me.yBodyRot, me.getYRot(), 14.0F);
               if (!me.level().isClientSide) { // there the server's word comes only once
                  me.yHeadRot = Mth.rotateIfNecessary(me.yHeadRot, me.yBodyRot, 70.0F);
               }
            }
         }
      };
   }

   // ---------------------------------------------------------------- who

   @Override
   public String who() {
      return this.entityData.get(WHO);
   }

   void who(String who) {
      this.entityData.set(WHO, who);
      this.refreshDimensions();
   }

   public Look look() {
      return Look.of(this.who());
   }

   @Override
   protected Component getTypeName() {
      return Component.literal(this.who().isEmpty() ? "Somebody" : this.look().title);
   }

   /** No name tags: they have names. */
   @Override
   public void setCustomName(Component name) {
   }

   @Override
   protected EntityDimensions getDefaultDimensions(Pose pose) {
      return super.getDefaultDimensions(pose).scale(1.0F, (float)this.look().tall);
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
      super.onSyncedDataUpdated(key);
      if (WHO.equals(key)) {
         this.refreshDimensions();
      } else if (STANCE.equals(key) && this.shown != this.stance()) {
         this.last = this.shown;
         this.shown = this.stance();
         this.since = this.tickCount < 2 ? -100 : this.tickCount; // just come into sight: no movement into it
      }
   }

   // ---------------------------------------------------------------- what the model reads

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

   /** Also for pictures. */
   public void show(Stance stance) {
      this.entityData.set(STANCE, stance.ordinal());
   }

   void gone(boolean gone) {
      if (this.gone() != gone) {
         this.entityData.set(GONE, gone);
      }
   }

   // ---------------------------------------------------------------- what a scene may ask for

   /** Go there, at a stroll; at the end turned as the spot is. */
   public Folk walk(Spots.Spot spot) {
      return this.walk(spot.at(), spot.yaw(), 1.0);
   }

   /** pace 1 is a stroll, 2.2 as fast as a hunter walks. Whoever cannot get there turns up there after a few seconds: no scene ever waits for ever. */
   public Folk walk(Vec3 at, float yaw, double pace) {
      this.tell();
      this.rise();
      this.gone(false);
      this.to = at;
      this.facing = yaw;
      this.pace = pace;
      this.eyesOn = null;
      this.then = Stance.STAND;
      this.show(Stance.STAND);
      return this;
   }

   /** Be there at once. */
   public Folk place(Spots.Spot spot) {
      this.tell();
      this.rise();
      this.getNavigation().stop();
      this.setDeltaMovement(Vec3.ZERO);
      this.to = null;
      this.facing = spot.yaw();
      this.moveTo(spot.at().x, spot.at().y, spot.at().z, spot.yaw(), 0.0F);
      this.yBodyRot = this.yBodyRotO = spot.yaw();
      this.setYHeadRot(spot.yaw());
      this.then = Stance.STAND;
      this.show(Stance.STAND);
      return this;
   }

   /** Turn to somebody and keep looking at them. */
   public Folk face(Entity one) {
      this.tell();
      this.eyesOn = one;
      this.eyesAt = null;
      return this;
   }

   /** Turn to a point. */
   public Folk face(Vec3 point) {
      this.tell();
      this.eyesOn = null;
      this.eyesAt = point;
      return this;
   }

   public Folk face(float yaw) {
      this.tell();
      this.eyesOn = null;
      this.eyesAt = null;
      this.facing = yaw;
      return this;
   }

   /** This stance from now on, or from the moment they arrive. SIT where there is nothing to sit on is on the ground. */
   public Folk hold(Stance stance) {
      this.tell();
      this.then = stance;
      if (this.to == null) {
         this.take(stance);
      }
      return this;
   }

   /** Out of sight, and back. */
   public Folk hide(boolean hidden) {
      this.tell();
      this.gone(hidden);
      return this;
   }

   /** No talk and no lines in passing, for as long as they are told what to do. */
   public Folk quiet(boolean quiet) {
      this.tell();
      this.quiet = quiet;
      return this;
   }

   /** Stay here and wait for what comes. */
   public Folk stay() {
      this.tell();
      this.to = null;
      this.getNavigation().stop();
      return this;
   }

   /** Back to their own day. */
   public void free() {
      this.told = this.quiet = false;
      this.to = null;
      this.eyesOn = null;
      this.eyesAt = null;
      this.rise();
      this.day.again();
   }

   /** Arrived, or never sent anywhere. */
   public boolean there() {
      return this.to == null;
   }

   /** Whose spots they live by: "town." is Threescore. */
   public String place() {
      return this.day.place;
   }

   public boolean told() {
      return this.told;
   }

   private void tell() {
      if (!this.told) {
         this.told = true;
         this.getNavigation().stop();
         this.facing = this.getYRot();
         this.to = null;
         this.then = this.stance();
      }
   }

   /** Takes a stance here and now; a seat is looked for under them. */
   void take(Stance stance) {
      if (stance.seated()) {
         BlockPos p = BlockPos.containing(this.position());
         double seat = seat(p);
         if (seat < 0.0) {
            p = p.below();
            seat = Math.abs(this.getY() - p.getY() - 1.0) < 0.01 ? -1.0 : seat(p);
         }
         if (seat > 0.0) {
            if (this.stood == null) {
               this.stood = this.position();
            }
            this.setNoGravity(true);
            this.setDeltaMovement(Vec3.ZERO);
            this.setPos(p.getX() + 0.5, p.getY() + seat, p.getZ() + 0.5);
            this.halt();
         } else if (stance == Stance.SIT) {
            stance = Stance.GROUND;
         }
      } else {
         this.rise();
      }
      this.show(stance);
   }

   /** How high one sits in this block; below 0: not at all. */
   private double seat(BlockPos p) {
      BlockState state = this.level().getBlockState(p);
      if (state.getBlock() instanceof StairBlock) {
         return 0.5;
      }
      var shape = state.getCollisionShape(this.level(), p);
      return shape.isEmpty() || shape.max(net.minecraft.core.Direction.Axis.Y) > 0.7 || shape.max(net.minecraft.core.Direction.Axis.Y) < 0.2 ? -1.0 : shape.max(net.minecraft.core.Direction.Axis.Y);
   }

   void rise() {
      if (this.stood != null) {
         this.setPos(this.stood);
         this.stood = null;
      }
      this.setNoGravity(false);
   }

   // ---------------------------------------------------------------- walking

   /** One tick of going there. True when there. */
   boolean go(Vec3 at, double pace, boolean mustArrive) {
      if (!at.equals(this.heading)) {
         this.heading = at;
         this.again = 0;
         this.stuck = 0;
         this.was = this.position();
         this.from = this.position();
         this.going = 0;
         this.rise();
      }
      double flat = Math.sqrt(Mth.square(at.x - this.getX()) + Mth.square(at.z - this.getZ())), dy = Math.abs(at.y - this.getY());
      if (flat < 0.3 && dy < 1.3) {
         this.halt();
         this.getNavigation().stop();
         this.heading = null;
         return true;
      }
      double speed = STROLL * Math.sqrt(pace * People.life(this).pace());
      if (flat < 1.4 && dy < 1.3) {
         this.getNavigation().stop();
         this.getMoveControl().setWantedPosition(at.x, at.y, at.z, speed);
      } else if (--this.again <= 0) {
         this.again = 20;
         this.getNavigation().moveTo(at.x, at.y, at.z, speed);
      }
      if (this.tickCount % 20 == 0) {
         this.stuck = this.was != null && this.was.distanceToSqr(this.position()) < 0.16 ? this.stuck + 20 : Math.max(0, this.stuck - 10);
         this.was = this.position();
      }
      // whoever hops at a step or paces before a wall moves, but gets nowhere
      if (++this.going % 100 == 0) {
         if (this.from != null && Mth.square(this.from.x - this.getX()) + Mth.square(this.from.z - this.getZ()) < 1.0) {
            this.stuck += 100;
         }
         this.from = this.position();
      }
      if (this.stuck >= 80 && (mustArrive || !People.seen(this, this.position()) && !People.seen(this, at))) {
         this.teleportTo(at.x, at.y, at.z);
         this.getPersistentData().putInt("set_down", this.getPersistentData().getInt("set_down") + 1); // for the tests: not on their own feet
         this.heading = null;
         return true;
      }
      return false;
   }

   private void halt() {
      this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0);
      this.setDeltaMovement(Vec3.ZERO);
   }

   /** Stuck for so long that somewhere else would be better. */
   boolean givesUp() {
      return this.stuck >= 300;
   }

   void turn(float yaw) {
      this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 12.0F));
   }

   void turnTo(Vec3 point) {
      if (Mth.square(point.x - this.getX()) + Mth.square(point.z - this.getZ()) > 0.01) {
         this.turn(yaw(this.position(), point));
      }
   }

   static float yaw(Vec3 from, Vec3 to) {
      return (float)(Mth.atan2(to.z - from.z, to.x - from.x) * Mth.RAD_TO_DEG) - 90.0F;
   }

   // ---------------------------------------------------------------- each tick

   @Override
   protected void customServerAiStep() {
      super.customServerAiStep();
      if (this.talker != null && (!Talk.talking(this.talker) || !this.talker.isAlive() || this.talker.level() != this.level() || this.talker.distanceToSqr(this) > 64.0)) {
         this.talker = null;
      }
      if (this.told) {
         if (this.to != null) {
            if (this.go(this.to, this.pace, true)) {
               this.setPos(this.to);
               this.halt();
               this.to = null;
               this.take(this.then);
            }
            return;
         }
         Vec3 eyes = this.eyesOn != null && !this.eyesOn.isRemoved() ? this.eyesOn.getEyePosition() : this.talker != null ? this.talker.getEyePosition() : this.eyesAt;
         if (eyes != null) {
            this.getLookControl().setLookAt(eyes.x, eyes.y, eyes.z, 14.0F, 40.0F);
         }
         if (eyes != null && !this.stance().low() && this.talker == null) {
            this.turnTo(eyes);
         } else {
            this.turn(this.facing);
         }
         return;
      }
      if (this.talker != null) {
         this.getNavigation().stop();
         this.getLookControl().setLookAt(this.talker, 14.0F, 40.0F);
         if (!this.stance().low()) {
            this.turnTo(this.talker.position());
            if (this.tickCount % 10 == 0 && this.stance() != Stance.STAND) {
               this.show(Stance.STAND);
            }
         }
         return;
      }
      this.day.tick();
      if (this.tickCount % 5 == 0 && !this.gone()) {
         this.greet();
      }
   }

   boolean walking() {
      return this.heading != null;
   }

   /** Looks at who passes, and now and then has a word for them. */
   private void greet() {
      ServerPlayer near = null;
      for (Player one : this.level().players()) {
         if (one instanceof ServerPlayer hunter && !hunter.isSpectator() && hunter.isAlive() && hunter.distanceToSqr(this) < 49.0 && (near == null || hunter.distanceToSqr(this) < near.distanceToSqr(this)) && this.notices(hunter)) {
            near = hunter;
         }
      }
      if (near == null) {
         return;
      }
      this.getLookControl().setLookAt(near, 12.0F, 35.0F);
      long now = this.level().getGameTime();
      if (near.distanceToSqr(this) < 14.0 && now >= this.greeted.getOrDefault(near.getUUID(), 0L) && !Talk.talking(near) && near.getLastHurtByMob() == null && People.mayHear(near, now)) {
         this.greeted.put(near.getUUID(), now + 20 * 150 + this.random.nextInt(20 * 90));
         People.says(near, this, "");
      }
   }

   /** Osbert has no ears: only who stands before him is there. */
   boolean notices(LivingEntity one) {
      if (!this.who().equals("osbert") || one.distanceToSqr(this) < 2.0) {
         return this.hasLineOfSight(one);
      }
      Vec3 to = one.position().subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize();
      return to.dot(Vec3.directionFromRotation(0.0F, this.getYRot())) > 0.25 && this.hasLineOfSight(one);
   }

   @Override
   protected InteractionResult mobInteract(Player player, InteractionHand hand) {
      if (hand != InteractionHand.MAIN_HAND || this.gone()) {
         return InteractionResult.PASS;
      }
      if (player instanceof ServerPlayer hunter && !(this.told && this.quiet)) {
         String talk = People.talk(hunter, this.who());
         if (talk != null) {
            if (!Talk.talking(hunter) && Talk.open(hunter, this, talk)) {
               this.talker = hunter;
            }
         } else {
            this.getLookControl().setLookAt(hunter, 30.0F, 35.0F);
            People.says(hunter, this, "");
         }
      }
      return InteractionResult.sidedSuccess(this.level().isClientSide);
   }

   void door() {
      this.level().playSound(null, this.blockPosition(), SoundEvents.WOODEN_DOOR_CLOSE, SoundSource.NEUTRAL, 0.5F, 0.95F);
   }

   // ---------------------------------------------------------------- cannot be killed, pushed, caught or carried off

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return false;
      }
      if (source.is(DamageTypes.FELL_OUT_OF_WORLD) && !this.anchor.equals(Vec3.ZERO)) {
         this.fallDistance = 0.0F;
         this.setDeltaMovement(Vec3.ZERO);
         this.teleportTo(this.anchor.x, this.anchor.y, this.anchor.z);
         return false;
      }
      return super.hurt(source, amount);
   }

   @Override
   public boolean skipAttackInteraction(Entity by) {
      if (by instanceof ServerPlayer hunter && !(this.told && this.quiet) && People.mayHear(hunter, this.level().getGameTime())) {
         People.says(hunter, this, "hit");
      }
      return true;
   }

   @Override
   public boolean isPushable() {
      return false;
   }

   @Override
   protected void doPush(Entity other) {
   }

   @Override
   public void push(Entity other) {
   }

   @Override
   public void push(double x, double y, double z) {
   }

   @Override
   public void knockback(double strength, double x, double z) {
   }

   @Override
   public boolean isPushedByFluid(net.neoforged.neoforge.fluids.FluidType type) {
      return false;
   }

   @Override
   public boolean ignoreExplosion(net.minecraft.world.level.Explosion explosion) {
      return true;
   }

   @Override
   public boolean canBeAffected(net.minecraft.world.effect.MobEffectInstance effect) {
      return false;
   }

   @Override
   public boolean canBeSeenAsEnemy() {
      return false;
   }

   @Override
   protected boolean canRide(Entity vehicle) {
      return false;
   }

   @Override
   public boolean canBeLeashed() {
      return false;
   }

   @Override
   public boolean isPickable() {
      return super.isPickable() && !this.gone();
   }

   @Override
   public boolean removeWhenFarAway(double distance) {
      return false;
   }

   @Override
   protected boolean shouldDropLoot() {
      return false;
   }

   @Override
   public boolean canPickUpLoot() {
      return false;
   }

   @Override
   public void remove(RemovalReason reason) {
      if (reason.shouldDestroy() && this.level() instanceof ServerLevel level) {
         People.forget(level, this);
      }
      super.remove(reason);
   }

   // ---------------------------------------------------------------- saving

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putString("Who", this.who());
      tag.putInt("Serial", this.serial);
      tag.putInt("Stance", this.stance().ordinal());
      tag.putBoolean("Gone", this.gone());
      put(tag, "Anchor", this.anchor);
      tag.putFloat("AnchorYaw", this.anchorYaw);
      tag.putString("Place", this.day.place);
      tag.putBoolean("Told", this.told);
      if (this.told) {
         tag.putBoolean("Quiet", this.quiet);
         tag.putFloat("Facing", this.facing);
         tag.putDouble("Pace", this.pace);
         tag.putInt("Then", this.then.ordinal());
         put(tag, "To", this.to);
         put(tag, "Eyes", this.eyesAt);
      }
      put(tag, "Stood", this.stood);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.who(tag.getString("Who"));
      this.serial = tag.getInt("Serial");
      this.entityData.set(STANCE, tag.getInt("Stance"));
      this.gone(tag.getBoolean("Gone"));
      this.anchor = get(tag, "Anchor") == null ? this.position() : get(tag, "Anchor");
      this.anchorYaw = tag.getFloat("AnchorYaw");
      this.day.place = tag.contains("Place") ? tag.getString("Place") : "town.";
      this.told = tag.getBoolean("Told");
      if (this.told) {
         this.quiet = tag.getBoolean("Quiet");
         this.facing = tag.getFloat("Facing");
         this.pace = tag.getDouble("Pace");
         this.then = Stance.values()[Math.floorMod(tag.getInt("Then"), Stance.values().length)];
         this.to = get(tag, "To");
         this.eyesAt = get(tag, "Eyes");
      }
      this.stood = get(tag, "Stood");
   }

   private static void put(CompoundTag tag, String name, Vec3 at) {
      if (at != null) {
         CompoundTag one = new CompoundTag();
         one.putDouble("x", at.x);
         one.putDouble("y", at.y);
         one.putDouble("z", at.z);
         tag.put(name, one);
      }
   }

   private static Vec3 get(CompoundTag tag, String name) {
      CompoundTag one = tag.getCompound(name);
      return tag.contains(name) ? new Vec3(one.getDouble("x"), one.getDouble("y"), one.getDouble("z")) : null;
   }
}
