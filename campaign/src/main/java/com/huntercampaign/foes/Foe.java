package com.huntercampaign.foes;

import com.huntercampaign.Company;
import com.huntercampaign.Tess;
import com.sololeveling.Combat;
import com.sololeveling.Sys;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * One of Ruddock's people: does one thing at a time ({@link #act}), shows it before it lands, and never dies. Beaten, a foe
 * is out of the fight for good. What the hunter loses to a blow is a share of their whole health, as with Ruddock.
 */
public abstract class Foe extends Monster {
   // what a foe is at; the models read it with the ticks since it began
   public static final int STAND = 0, READY = 1, WIND = 2, STUCK = 3, REEL = 4, DOWN = 5, OUT = 6, BASH_WIND = 7, BASH = 8, RAISE = 9, HIT = 10, SLIP = 11, DRAW = 12, THRUST = 13, SPENT = 14, SNEEZE = 15, WIPE = 16,
      WHISTLE = 17, LOOK = 18, FLEE = 19, HEAVE = 20, SLAM = 21, SWING = 22, SWEEP = 23, LEAN = 24;
   /** Out of the story's hands; on duty in the Pit; waiting for their turn; fighting; beaten; running away. */
   public static final int IDLE = 0, DUTY = 1, TURN = 2, FIGHT = 3, BEATEN = 4, GONE = 5;
   private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(Foe.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> NOTICE = SynchedEntityData.defineId(Foe.class, EntityDataSerializers.INT);
   /** While one of our blows is being dealt: what it takes of the hunter's whole health. */
   static float share;

   protected int mode, actStart, alone;
   protected boolean struck;
   protected UUID hunter;
   protected Vec3 aim = Vec3.ZERO, home;
   protected float homeYaw;
   /** Which fight this one belongs to ("road", "cold", "weigher", "pit"), and when its turn comes in it. */
   String group = "";
   int turn;

   protected Foe(EntityType<? extends Foe> type, Level level) {
      super(type, level);
      this.setPersistenceRequired();
      this.xpReward = 0;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(ACT, STAND).define(NOTICE, 0);
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
      super.onSyncedDataUpdated(key);
      if (ACT.equals(key) && this.level().isClientSide) {
         this.actStart = this.tickCount;
      }
   }

   public final int act() {
      return this.entityData.get(ACT);
   }

   public final float since(float partial) {
      return this.tickCount - this.actStart + partial;
   }

   protected final int since() {
      return this.tickCount - this.actStart;
   }

   protected final void act(int act) {
      this.entityData.set(ACT, act, true); // the same one twice running must reach the client as a new one
      this.actStart = this.tickCount;
      this.struck = false;
   }

   /** For pictures only. */
   public final void pose(int act) {
      this.setNoAi(true);
      this.act(act);
   }

   /** For pictures only: how sure he is of having seen somebody. */
   public final void pose(int act, int sure) {
      this.pose(act);
      this.notice(sure);
   }

   public final int mode() {
      return this.mode;
   }

   public final boolean fights() {
      return this.mode == FIGHT;
   }

   public final boolean beaten() {
      return this.mode >= BEATEN;
   }

   /** How sure a guard is of having seen somebody, 0 to 100. */
   public final int notice() {
      return this.entityData.get(NOTICE);
   }

   final void notice(int sure) {
      this.entityData.set(NOTICE, Mth.clamp(sure, 0, 100));
   }

   // ---------------------------------------------------------------- whom it fights

   final void belongTo(ServerPlayer hunter, String group, int turn) {
      this.hunter = hunter.getUUID();
      this.group = group;
      this.turn = turn;
   }

   final boolean against(ServerPlayer one) {
      return one.getUUID().equals(this.hunter);
   }

   /** Whose story this foe stands in; the nearest hunter's if it was set down without one. */
   protected final ServerPlayer hunter() {
      if (this.hunter == null && this.level().getNearestPlayer(this, 48.0) instanceof ServerPlayer near) {
         this.hunter = near.getUUID();
      }
      ServerPlayer one = this.hunter == null ? null : Foes.player(this.level().getServer(), this.hunter);
      return one != null && one.level() == this.level() && one.isAlive() && !one.isSpectator() ? one : null;
   }

   /** The hunter, or Tess when she is upon it and the hunter is far. */
   protected final LivingEntity victim(ServerPlayer one) {
      Tess tess = Company.tess(one);
      return tess != null && !tess.down() && this.distanceToSqr(one) > 81.0 && this.distanceToSqr(tess) < 36.0 ? tess : one;
   }

   public void begin(ServerPlayer one) {
      if (this.mode == FIGHT || this.beaten()) {
         return;
      }
      this.hunter = one.getUUID();
      this.mode = FIGHT;
      this.alone = 0;
      this.setTarget(one); // Tess goes by this
      this.act(READY);
   }

   /** The hunter fell or ran: back to where it stood. Its wounds stay, so a fall costs no progress. */
   protected void again() {
      this.mode = this.turn > 0 ? TURN : IDLE;
      this.setTarget(null);
      this.getNavigation().stop();
      this.setDeltaMovement(Vec3.ZERO);
      if (this.home != null) {
         this.teleportTo(this.home.x, this.home.y, this.home.z);
         this.face(this.homeYaw);
      }
      this.notice(0);
      this.act(STAND);
   }

   /** Out of the fight for good. */
   protected void fallen(ServerPlayer one) {
      this.mode = BEATEN;
      this.setHealth(1.0F);
      this.setTarget(null);
      this.notice(0);
      this.getNavigation().stop();
      this.setDeltaMovement(Vec3.ZERO);
      this.act(DOWN);
      Foes.beaten(one, this);
   }

   // ---------------------------------------------------------------- blows

   protected enum Blow {
      TOOK, PARRIED, MISSED
   }

   /** One blow, one try: taken, parried or dodged. */
   protected final Blow strike(LivingEntity one, float much) {
      this.struck = true;
      if (!(one instanceof ServerPlayer hunter)) {
         one.hurt(this.damageSources().mobAttack(this), 6.0F);
         return Blow.TOOK;
      }
      boolean ready = Sys.data(hunter).time("parry.until") >= this.level().getGameTime();
      share = much;
      one.invulnerableTime = 0;
      boolean took = one.hurt(this.damageSources().mobAttack(this), 6.0F);
      share = 0.0F;
      if (this.mode != FIGHT) {
         return Blow.MISSED; // it brought the hunter down, and they are somewhere else by now
      }
      return took ? Blow.TOOK : ready && Sys.data(hunter).time("parry.until") == 0L ? Blow.PARRIED : Blow.MISSED;
   }

   /** Whether somebody stands in the lane of a straight blow: this far ahead along {@link #aim}, this far to its side. */
   protected final boolean inLane(LivingEntity one, double reach, double side) {
      Vec3 by = this.aim.normalize(), to = one.position().subtract(this.position());
      double along = to.x * by.x + to.z * by.z, across = Math.abs(to.x * by.z - to.z * by.x);
      return along > -0.4 && along < reach && across < side && Math.abs(to.y) < 2.2;
   }

   /** Whether this comes from before it, as it stands. */
   protected final boolean before(Vec3 from, double narrow) {
      Vec3 to = from.subtract(this.position()).multiply(1.0, 0.0, 1.0);
      return to.lengthSqr() < 0.01 || to.normalize().dot(Vec3.directionFromRotation(0.0F, this.yBodyRot)) > narrow;
   }

   /** What a blow of the hunter counts right now: more while it is open. 0: it does not land at all. */
   protected abstract float open(ServerPlayer one, DamageSource source);

   /** The most of its whole health one blow may take. */
   protected abstract float most();

   /** What one of Tess's hits takes of its whole health. */
   protected float tess() {
      return 0.06F;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (this.level().isClientSide || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return super.hurt(source, amount);
      }
      if (this.beaten()) {
         return false;
      }
      if (source.getEntity() instanceof Tess) {
         return this.fights() && this.struckByTess(source);
      }
      if (!(source.getEntity() instanceof ServerPlayer one) || this.hunter != null && !this.against(one)) {
         return false; // the story's own fight: nothing else decides it
      }
      float much = this.open(one, source);
      if (much <= 0.0F) {
         return false;
      }
      boolean took = super.hurt(source, amount * much);
      if (took && !this.beaten()) {
         this.wounded(one);
      }
      return took;
   }

   /** Struck by the hunter, and still standing. */
   protected void wounded(ServerPlayer one) {
   }

   /** Her hit wears it down, never to the end, and never through a raised shield. */
   protected boolean struckByTess(DamageSource source) {
      this.setHealth(Math.max(1.0F, this.getHealth() - this.getMaxHealth() * this.tess()));
      this.level().broadcastDamageEvent(this, source);
      return true;
   }

   // ---------------------------------------------------------------- small things

   protected final void face(float yaw) {
      this.setYRot(yaw);
      this.setYBodyRot(yaw);
      this.setYHeadRot(yaw);
   }

   static float yaw(Vec3 from, Vec3 to) {
      return (float)Math.toDegrees(Math.atan2(to.z - from.z, to.x - from.x)) - 90.0F;
   }

   protected final void turn(Vec3 to, float most) {
      this.face(Mth.approachDegrees(this.getYRot(), yaw(this.position(), to), most));
   }

   protected final void sound(SoundEvent what, float loud, float pitch) {
      this.level().playSound(null, this.getX(), this.getY(), this.getZ(), what, SoundSource.HOSTILE, loud, pitch);
   }

   protected final ServerLevel world() {
      return (ServerLevel)this.level();
   }

   /** A line over the hotbar, from this foe. */
   protected final void says(ServerPlayer one, String talk, String occasion) {
      com.huntercampaign.Talk.passing(one, this.getName().getString(), talk, occasion);
   }

   protected final boolean broken() {
      return Combat.staggered(this);
   }

   // ---------------------------------------------------------------- each tick

   @Override
   protected void customServerAiStep() {
      super.customServerAiStep();
      if (this.home == null) {
         this.home = this.position();
         this.homeYaw = this.getYRot();
      }
      Foes.LIVE.add(this);
      ServerPlayer one = this.hunter();
      if (this.mode == FIGHT && (one == null || one.distanceToSqr(this) > 48.0 * 48.0)) {
         if (++this.alone > 100) {
            this.alone = 0;
            this.again();
         }
         return;
      }
      if (one != null) {
         this.tick(one);
      }
   }

   protected abstract void tick(ServerPlayer one);

   @Override
   public boolean removeWhenFarAway(double distance) {
      return false;
   }

   @Override
   protected boolean shouldDespawnInPeaceful() {
      return false;
   }

   @Override
   public boolean isPushable() {
      return false;
   }

   @Override
   public boolean isPickable() {
      return super.isPickable() && !this.beaten(); // a click meant for the next one passes over who lies on the ground
   }

   @Override
   protected boolean shouldDropLoot() {
      return false;
   }

   @Override
   protected net.minecraft.network.chat.Component getTypeName() {
      return net.minecraft.network.chat.Component.translatableWithFallback(this.getType().getDescriptionId(), Foes.NAMES.getOrDefault(Foes.kind(this), "Toll man"));
   }

   @Override
   public void remove(RemovalReason reason) {
      Foes.LIVE.remove(this);
      super.remove(reason);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("Mode", this.mode == FIGHT ? this.turn > 0 ? TURN : IDLE : this.mode); // a fight left halfway begins again
      tag.putString("Group", this.group);
      tag.putInt("Turn", this.turn);
      if (this.hunter != null) {
         tag.putUUID("Hunter", this.hunter);
      }
      if (this.home != null) {
         tag.putDouble("HomeX", this.home.x);
         tag.putDouble("HomeY", this.home.y);
         tag.putDouble("HomeZ", this.home.z);
         tag.putFloat("HomeYaw", this.homeYaw);
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.mode = tag.getInt("Mode");
      this.group = tag.getString("Group");
      this.turn = tag.getInt("Turn");
      this.hunter = tag.hasUUID("Hunter") ? tag.getUUID("Hunter") : null;
      if (tag.contains("HomeX")) {
         this.home = new Vec3(tag.getDouble("HomeX"), tag.getDouble("HomeY"), tag.getDouble("HomeZ"));
         this.homeYaw = tag.getFloat("HomeYaw");
      }
      this.act(this.mode == BEATEN ? DOWN : STAND);
   }
}
