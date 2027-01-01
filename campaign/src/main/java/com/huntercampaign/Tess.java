package com.huntercampaign;

import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Tess Marlow, who comes along. The rules she is built on (docs/campaign/TESS.md): she is never in the way, never has to be
 * waited for, never dies, and never takes a kill. She walks through her hunter and lets their clicks pass in a fight;
 * left behind, she turns up again out of their sight; beaten, she goes down on a knee until she is helped or gets up alone.
 */
public final class Tess extends PathfinderMob implements OwnableEntity {
   private static final EntityDataAccessor<Optional<UUID>> OWNER = SynchedEntityData.defineId(Tess.class, EntityDataSerializers.OPTIONAL_UUID);
   private static final EntityDataAccessor<Boolean> WAITS = SynchedEntityData.defineId(Tess.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DOWN = SynchedEntityData.defineId(Tess.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> FIGHTS = SynchedEntityData.defineId(Tess.class, EntityDataSerializers.BOOLEAN);

   /** How long she stays down when nobody helps, and how long helping takes (ticks of holding use). */
   static final int DOWN_TICKS = 20 * 30, HELP_TICKS = 32;
   /** From here on she is fetched instead of waited for. */
   static final double LOST = 32.0;
   private static final double NEAR = 3.2, FAR = 5.5, SIGHT = 20.0;

   private int downFor, helped, safeFor, stuckFor, quietFor;
   private Vec3 was;
   /** Which Tess this is: an older one than the hunter's story knows goes (see {@link Company}). */
   int serial;

   public Tess(EntityType<? extends Tess> type, Level level) {
      super(type, level);
      this.setPersistenceRequired();
      if (this.getNavigation() instanceof GroundPathNavigation ground) {
         ground.setCanOpenDoors(true);
         ground.setCanPassDoors(true);
         ground.setCanFloat(true);
      }
      this.setPathfindingMalus(PathType.DANGER_FIRE, 8.0F);
      this.setPathfindingMalus(PathType.DAMAGE_FIRE, -1.0F);
      this.hold(false);
   }

   static AttributeSupplier.Builder attributes() {
      return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 40.0).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 3.0)
         .add(Attributes.FOLLOW_RANGE, 48.0).add(Attributes.STEP_HEIGHT, 1.1).add(Attributes.KNOCKBACK_RESISTANCE, 0.6).add(Attributes.SAFE_FALL_DISTANCE, 64.0);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(OWNER, Optional.empty()).define(WAITS, false).define(DOWN, false).define(FIGHTS, false);
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new Kneel());
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(2, new Climb());
      this.goalSelector.addGoal(3, new Shoot());
      this.goalSelector.addGoal(4, new Follow());
      this.goalSelector.addGoal(5, new OpenDoorGoal(this, true));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
   }

   // ---------------------------------------------------------------- whose she is, and how she is

   @Override
   public UUID getOwnerUUID() {
      return this.entityData.get(OWNER).orElse(null);
   }

   void belongTo(ServerPlayer hunter) {
      this.entityData.set(OWNER, Optional.of(hunter.getUUID()));
   }

   ServerPlayer hunter() {
      return this.getOwnerUUID() != null && this.level().getPlayerByUUID(this.getOwnerUUID()) instanceof ServerPlayer hunter && hunter.isAlive() && !hunter.isSpectator() ? hunter : null;
   }

   public boolean waits() {
      return this.entityData.get(WAITS);
   }

   public void waits(boolean waits) {
      this.entityData.set(WAITS, waits);
      this.getNavigation().stop();
   }

   public boolean down() {
      return this.entityData.get(DOWN);
   }

   public boolean fights() {
      return this.entityData.get(FIGHTS);
   }

   /** Following, on her feet. */
   private boolean along() {
      return !this.waits() && !this.down();
   }

   /** At supper, and wherever else a scene says so: nothing in her hand until somebody attacks. */
   public boolean emptyHanded;

   /** What she has in her hand: the blade close by, the crossbow otherwise. */
   private void hold(boolean blade) {
      if (this.emptyHanded && !this.fights()) {
         if (!this.getMainHandItem().isEmpty()) {
            this.stopUsingItem();
            this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
         }
         return;
      }
      if (!this.getMainHandItem().is(blade ? Items.IRON_SWORD : Items.CROSSBOW)) {
         this.stopUsingItem();
         this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(blade ? Items.IRON_SWORD : Items.CROSSBOW));
         this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
      }
   }

   private void loaded(boolean loaded) {
      if (this.getMainHandItem().is(Items.CROSSBOW)) {
         this.getMainHandItem().set(DataComponents.CHARGED_PROJECTILES, loaded ? ChargedProjectiles.of(new ItemStack(Items.ARROW)) : ChargedProjectiles.EMPTY);
      }
   }

   // ---------------------------------------------------------------- never in the way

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

   /** In a fight a click meant for a foe passes through her. */
   @Override
   public boolean isPickable() {
      return super.isPickable() && !(this.fights() && !this.down());
   }

   @Override
   public boolean skipAttackInteraction(Entity by) {
      return by instanceof Player || super.skipAttackInteraction(by);
   }

   @Override
   public boolean removeWhenFarAway(double distance) {
      return false;
   }

   @Override
   public boolean canBeLeashed() {
      return false;
   }

   @Override
   protected boolean shouldDropLoot() {
      return false;
   }

   // ---------------------------------------------------------------- never dies

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         if (source.is(DamageTypes.FELL_OUT_OF_WORLD) && this.hunter() != null) {
            Company.fetch(this.hunter(), this); // fallen out of the world: not the end of her
            return false;
         }
         return super.hurt(source, amount);
      }
      if (this.down() || this.safeFor > 0 || source.getEntity() instanceof Player || source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_DROWNING)
         || source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.CRAMMING)) {
         return false;
      }
      return super.hurt(source, amount);
   }

   void goDown() {
      this.entityData.set(DOWN, true);
      this.entityData.set(FIGHTS, false);
      this.setHealth(1.0F);
      this.downFor = DOWN_TICKS;
      this.helped = 0;
      this.setTarget(null);
      this.stopUsingItem();
      this.getNavigation().stop();
      if (this.level() instanceof ServerLevel level) {
         for (Mob mob : level.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(32.0), mob -> mob.getTarget() == this)) {
            mob.setTarget(null);
         }
         this.playSound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.0F, 0.7F);
      }
      Company.says(this.hunter(), "down");
   }

   /** For the test: what she is at. */
   String running() {
      return this.goalSelector.getAvailableGoals().stream().filter(g -> g.isRunning()).map(g -> g.getGoal().getClass().getSimpleName()).toList().toString();
   }

   /** For pictures only. */
   public void pose(String what) {
      this.entityData.set(DOWN, what.equals("down"));
      this.entityData.set(FIGHTS, what.equals("aim"));
      this.hold(false);
      this.loaded(what.equals("aim"));
   }

   void getUp(boolean helpedUp) {
      this.entityData.set(DOWN, false);
      this.setHealth(this.getMaxHealth() * (helpedUp ? 0.75F : 0.5F));
      this.safeFor = 60;
      Company.says(this.hunter(), helpedUp ? "helped" : "up");
   }

   @Override
   protected InteractionResult mobInteract(Player player, InteractionHand hand) {
      if (hand != InteractionHand.MAIN_HAND || !player.getUUID().equals(this.getOwnerUUID())) {
         return InteractionResult.PASS;
      }
      if (player instanceof ServerPlayer hunter) {
         if (this.down()) {
            this.helped += 4; // a held use comes round every four ticks
            if (this.helped >= HELP_TICKS) {
               this.getUp(true);
            }
         } else {
            if (this.safeFor == 0) { // a hand still held from helping her up opens no talk
               Talk.open(hunter, this, Company.talk(hunter));
            }
         }
      }
      return InteractionResult.sidedSuccess(this.level().isClientSide);
   }

   // ---------------------------------------------------------------- each tick

   @Override
   protected void customServerAiStep() {
      super.customServerAiStep();
      if (this.safeFor > 0) {
         this.safeFor--;
      }
      if (this.down()) {
         if (--this.downFor <= 0) {
            this.getUp(false);
         } else if (this.downFor % 20 == 0 && this.helped > 0) {
            this.helped -= 4; // let go: it has to be begun again
         }
         return;
      }
      this.quietFor = this.fights() ? 0 : this.quietFor + 1;
      if (this.quietFor > 60 && this.tickCount % 20 == 0) {
         this.heal(2.0F);
      }
      ServerPlayer hunter = this.hunter();
      if (hunter == null) {
         return;
      }
      if (this.tickCount % 5 == 0) {
         this.choose(hunter);
      }
      if (this.along() && this.tickCount % 10 == 0) {
         double distance = this.distanceTo(hunter);
         boolean standing = hunter.onGround() || hunter.isInWater() || hunter.isPassenger();
         // stuck is: still not with her hunter, and hardly a step nearer anything in the last half second
         boolean still = this.was == null || this.was.subtract(this.position()).horizontalDistanceSqr() < 0.36;
         this.was = this.position();
         this.stuckFor = (distance > FAR + 0.5 && still) || Math.abs(hunter.getY() - this.getY()) > 5.0 && distance > FAR ? this.stuckFor + 10 : Math.max(0, this.stuckFor - 20);
         if ((distance > LOST || this.stuckFor > 100) && standing && !hunter.isFallFlying()) {
            Company.fetch(hunter, this);
            this.stuckFor = 0;
         }
      }
   }

   /** Foes of hers: what fights her hunter or what her hunter fights. Never somebody's animal, never a bystander. */
   private boolean foe(LivingEntity one, ServerPlayer hunter) {
      if (one == null || !one.isAlive() || one == this || one instanceof Player || one instanceof Ruddock he && !he.fights() || one.level() != this.level() || one.getHealth() <= 1.5F || one.distanceToSqr(hunter) > SIGHT * SIGHT
         || one instanceof OwnableEntity owned && owned.getOwnerUUID() != null) {
         return false;
      }
      return one instanceof Enemy || one instanceof Mob mob && (mob.getTarget() == hunter || mob.getTarget() == this);
   }

   private void choose(ServerPlayer hunter) {
      LivingEntity now = this.getTarget();
      if (this.foe(now, hunter) && this.tickCount % 20 != 0) {
         this.entityData.set(FIGHTS, true);
         return;
      }
      LivingEntity best = null;
      if (hunter.tickCount - hunter.getLastHurtMobTimestamp() < 120 && this.foe(hunter.getLastHurtMob(), hunter)) {
         best = hunter.getLastHurtMob();
      }
      double nearest = Double.MAX_VALUE;
      AABB round = hunter.getBoundingBox().inflate(16.0, 8.0, 16.0);
      // whoever goes for one of the two, the nearest to her hunter first; the one the hunter is busy with only if there is no other
      for (Mob mob : this.level().getEntitiesOfClass(Mob.class, round, m -> (m.getTarget() == hunter || m.getTarget() == this) && m != hunter.getLastHurtMob() && this.foe(m, hunter))) {
         double d = mob.distanceToSqr(hunter);
         if (d < nearest && this.hasLineOfSight(mob)) {
            nearest = d;
            best = mob;
         }
      }
      this.setTarget(best);
      this.entityData.set(FIGHTS, best != null);
      if (best == null) {
         this.hold(false);
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      if (this.getOwnerUUID() != null) {
         tag.putUUID("Hunter", this.getOwnerUUID());
      }
      tag.putBoolean("Waits", this.waits());
      tag.putInt("Serial", this.serial);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.hasUUID("Hunter")) {
         this.entityData.set(OWNER, Optional.of(tag.getUUID("Hunter")));
      }
      this.entityData.set(WAITS, tag.getBoolean("Waits"));
      this.serial = tag.getInt("Serial");
   }

   // ---------------------------------------------------------------- what she does

   private final class Kneel extends Goal {
      Kneel() {
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
      }

      @Override
      public boolean canUse() {
         return Tess.this.down();
      }
   }

   /** Comes along: at a walk beside a walker, at a run behind a runner, and as fast as it takes behind a rider. */
   private final class Follow extends Goal {
      private int again;

      Follow() {
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      @Override
      public boolean canUse() {
         ServerPlayer hunter = Tess.this.hunter();
         return hunter != null && Tess.this.along() && Tess.this.distanceToSqr(hunter) > FAR * FAR;
      }

      @Override
      public boolean canContinueToUse() {
         ServerPlayer hunter = Tess.this.hunter();
         return hunter != null && Tess.this.along() && Tess.this.distanceToSqr(hunter) > NEAR * NEAR;
      }

      @Override
      public void start() {
         this.again = 0;
      }

      @Override
      public void stop() {
         Tess.this.getNavigation().stop();
      }

      @Override
      public void tick() {
         ServerPlayer hunter = Tess.this.hunter();
         if (hunter == null) {
            return;
         }
         Tess.this.getLookControl().setLookAt(hunter, 10.0F, 30.0F);
         if (--this.again <= 0) {
            this.again = 8;
            double distance = Tess.this.distanceTo(hunter);
            double pace = hunter.isPassenger() ? 2.2 : distance > 12.0 ? 1.6 : hunter.isSprinting() || distance > 8.0 ? 1.3 : 0.95;
            Tess.this.getNavigation().moveTo(hunter, pace);
         }
      }
   }

   /** The crossbow from seven to fourteen blocks, the blade when something is upon her. */
   private final class Shoot extends Goal {
      private static final int DRAW = 25, AIM = 12;
      private int phase, rest, aside;

      Shoot() {
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      @Override
      public boolean canUse() {
         ServerPlayer hunter = Tess.this.hunter();
         return hunter != null && !Tess.this.down() && Tess.this.getTarget() != null && Tess.this.getTarget().isAlive() && (Tess.this.waits() || Tess.this.distanceToSqr(hunter) < SIGHT * SIGHT);
      }

      @Override
      public void start() {
         this.phase = 0;
         this.rest = 0;
      }

      @Override
      public void stop() {
         Tess.this.stopUsingItem();
         Tess.this.getNavigation().stop();
         Tess.this.setAggressive(false);
      }

      @Override
      public boolean requiresUpdateEveryTick() {
         return true;
      }

      @Override
      public void tick() {
         LivingEntity foe = Tess.this.getTarget();
         ServerPlayer hunter = Tess.this.hunter();
         if (foe == null || hunter == null) {
            return;
         }
         Tess me = Tess.this;
         me.setAggressive(true);
         me.getLookControl().setLookAt(foe, 30.0F, 30.0F);
         double distance = me.distanceTo(foe);
         boolean sees = me.hasLineOfSight(foe);
         if (distance < 3.0) {
            me.hold(true);
            this.phase = 0;
            me.getNavigation().stop();
            if (--this.rest <= 0 && sees) {
               this.rest = 24;
               me.swing(InteractionHand.MAIN_HAND);
               me.doHurtTarget(foe);
               this.back(foe, hunter);
            }
            return;
         }
         if (distance > 4.5) {
            me.hold(false);
         }
         if (foe instanceof Creeper creeper && creeper.getSwellDir() > 0 && distance < 7.0) {
            this.back(foe, hunter);
         } else if (!me.waits() && me.tickCount % 10 == 0) {
            if (distance > 14.0 || !sees) {
               me.getNavigation().moveTo(foe, 1.1);
            } else if (distance < 6.0) {
               this.back(foe, hunter);
            } else if (this.aside-- > 0) {
               this.sideways(foe);
            } else {
               me.getNavigation().stop();
            }
         }
         if (!me.getMainHandItem().is(Items.CROSSBOW)) {
            return;
         }
         // draw, aim, let go
         if (++this.phase == 1) {
            me.loaded(false);
            me.startUsingItem(InteractionHand.MAIN_HAND);
         } else if (this.phase == DRAW) {
            me.stopUsingItem();
            me.loaded(true);
            me.playSound(SoundEvents.CROSSBOW_LOADING_END.value(), 0.7F, 1.0F);
         } else if (this.phase >= DRAW + AIM) {
            if (!sees || distance > SIGHT) {
               this.phase = DRAW + AIM - 4;
            } else if (Company.inTheLine(hunter, me.getEyePosition(), foe.getBoundingBox().getCenter())) {
               this.phase = DRAW + AIM - 4; // never past her hunter's ear: she goes round
               this.aside = 2;
            } else {
               me.shoot(foe);
               this.phase = -me.random.nextInt(12);
            }
         }
      }

      private void back(LivingEntity foe, ServerPlayer hunter) {
         if (Tess.this.waits()) {
            return;
         }
         Vec3 away = Tess.this.position().subtract(foe.position()).multiply(1.0, 0.0, 1.0).normalize().scale(6.0);
         Vec3 to = Tess.this.position().add(away).add(hunter.position().subtract(Tess.this.position()).scale(0.15));
         Tess.this.getNavigation().moveTo(to.x, to.y, to.z, 1.25);
      }

      private void sideways(LivingEntity foe) {
         Vec3 to = foe.position().subtract(Tess.this.position()).multiply(1.0, 0.0, 1.0).normalize();
         int side = Tess.this.getId() % 2 == 0 ? 1 : -1;
         Tess.this.getNavigation().moveTo(Tess.this.getX() - to.z * 4.0 * side, Tess.this.getY(), Tess.this.getZ() + to.x * 4.0 * side, 1.1);
      }
   }

   void shoot(LivingEntity foe) {
      Arrow bolt = new Arrow(this.level(), this, new ItemStack(Items.ARROW), this.getMainHandItem());
      bolt.pickup = AbstractArrow.Pickup.DISALLOWED;
      double dx = foe.getX() - this.getX(), dz = foe.getZ() - this.getZ(), dy = foe.getY(0.55) - bolt.getY(), flat = Math.sqrt(dx * dx + dz * dz);
      Vec3 lead = foe.getDeltaMovement().multiply(1.0, 0.0, 1.0).scale(flat / 3.0);
      bolt.shoot(dx + lead.x, dy + flat * 0.02, dz + lead.z, 3.0F, 1.0F);
      this.loaded(false);
      this.playSound(SoundEvents.CROSSBOW_SHOOT, 0.8F, 1.0F);
      this.level().addFreshEntity(bolt);
   }

   /**
    * Ladders and vines, which the game's walkers cannot plan for: when her hunter is above or below and something to climb
    * is near, she goes to it and climbs.
    */
   private final class Climb extends Goal {
      private BlockPos foot;
      private double goal;
      private boolean up, on;
      private int left, off, look;

      Climb() {
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
      }

      @Override
      public boolean canUse() {
         ServerPlayer hunter = Tess.this.hunter();
         if (hunter == null || !Tess.this.along() || Tess.this.fights() || ++this.look % 5 != 0) {
            return false;
         }
         double dy = hunter.getY() - Tess.this.getY();
         if (Math.abs(dy) < 2.0 || !hunter.onGround() || Mth.square(hunter.getX() - Tess.this.getX()) + Mth.square(hunter.getZ() - Tess.this.getZ()) > 24.0 * 24.0) {
            return false;
         }
         this.up = dy > 0;
         this.foot = this.find(hunter);
         return this.foot != null;
      }

      /** The column nearest to her whose other end is nearer to her hunter's height. */
      private BlockPos find(ServerPlayer hunter) {
         BlockPos at = Tess.this.blockPosition();
         BlockPos best = null;
         double nearest = Double.MAX_VALUE;
         for (BlockPos p : BlockPos.betweenClosed(at.offset(-8, this.up ? 0 : -1, -8), at.offset(8, this.up ? 1 : 0, 8))) {
            double d = p.distSqr(at);
            if (d < nearest && this.climbable(p)) {
               BlockPos end = p.immutable();
               while (this.climbable(this.up ? end.above() : end.below())) {
                  end = this.up ? end.above() : end.below();
               }
               int long_ = Math.abs(end.getY() - p.getY()) + 1;
               double reached = this.up ? end.getY() + 1.0 : end.getY();
               if (long_ >= 2 && Math.abs(reached - hunter.getY()) < Math.abs(Tess.this.getY() - hunter.getY()) - 1.0) {
                  nearest = d;
                  best = p.immutable();
                  this.goal = reached;
               }
            }
         }
         return best;
      }

      private boolean climbable(BlockPos p) {
         return Tess.this.level().getBlockState(p).is(BlockTags.CLIMBABLE);
      }

      @Override
      public void start() {
         this.on = false;
         this.left = 300;
         this.off = 0;
         Tess.this.getNavigation().moveTo(this.foot.getX() + 0.5, this.foot.getY(), this.foot.getZ() + 0.5, 1.1);
      }

      @Override
      public boolean canContinueToUse() {
         return this.left > 0 && Tess.this.along() && Tess.this.hunter() != null;
      }

      @Override
      public boolean requiresUpdateEveryTick() {
         return true;
      }

      @Override
      public void tick() {
         Tess me = Tess.this;
         this.left--;
         Vec3 to = new Vec3(this.foot.getX() + 0.5 - me.getX(), 0.0, this.foot.getZ() + 0.5 - me.getZ());
         double flat = to.length();
         if (!this.on) {
            if (flat < 1.3) {
               this.on = true;
               me.getNavigation().stop();
            } else if (me.getNavigation().isDone() && this.left % 20 == 0) {
               me.getNavigation().moveTo(this.foot.getX() + 0.5, this.foot.getY(), this.foot.getZ() + 0.5, 1.1);
            }
            return;
         }
         me.fallDistance = 0.0F;
         Vec3 in = flat > 0.1 ? to.normalize().scale(Math.min(0.15, flat)) : Vec3.ZERO;
         if (this.off > 0 || this.up && me.getY() >= this.goal - 0.1) {
            // over the edge, towards the wall the ladder hangs on
            Direction wall = this.wall();
            me.setDeltaMovement(wall.getStepX() * 0.2, this.off < 4 ? 0.2 : me.getDeltaMovement().y, wall.getStepZ() * 0.2);
            if (++this.off > 14) {
               this.left = 0;
            }
         } else if (this.up) {
            me.setDeltaMovement(in.x, 0.2, in.z);
         } else if (me.getY() <= this.goal + 0.1 || me.onGround() && me.getY() < this.foot.getY() - 0.5) {
            this.left = 0;
         } else {
            me.setDeltaMovement(in.x, flat < 0.45 ? -0.15 : me.getDeltaMovement().y, in.z);
         }
      }

      private Direction wall() {
         BlockPos top = BlockPos.containing(this.foot.getX(), this.goal - 0.5, this.foot.getZ());
         BlockState state = Tess.this.level().getBlockState(top);
         if (state.hasProperty(LadderBlock.FACING)) {
            return state.getValue(LadderBlock.FACING).getOpposite();
         }
         ServerPlayer hunter = Tess.this.hunter();
         return hunter == null ? Direction.NORTH : Direction.getNearest(hunter.getX() - Tess.this.getX(), 0.0, hunter.getZ() - Tess.this.getZ());
      }
   }
}
