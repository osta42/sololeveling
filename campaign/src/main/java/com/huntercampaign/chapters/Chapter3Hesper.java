package com.huntercampaign.chapters;

import com.huntercampaign.Company;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.people.People;
import com.huntercampaign.people.Posed;
import com.huntercampaign.people.Stance;
import com.sololeveling.Fx;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Hesper on the road with her hunter. She does not fight: she throws powder that slows what comes at you, and when you are
 * badly hurt a phial, which bursts at your feet and mends a fifth of you. She keeps out of the way and cannot be killed.
 * While a scene has her, this one is not there.
 */
public final class Chapter3Hesper extends PathfinderMob implements Posed {
   static final float HEAL = 0.2F;
   static final int HEAL_EVERY = 20 * 16, POWDER_EVERY = 20 * 11;
   private static final EntityDataAccessor<Integer> STANCE = SynchedEntityData.defineId(Chapter3Hesper.class, EntityDataSerializers.INT);
   private static final Map<UUID, Chapter3Hesper> HERE = new HashMap<>();
   private Stance was = Stance.STAND, now = Stance.STAND;
   private int began, heal, powder = 60, quiet, lost;
   private UUID hunter;

   public Chapter3Hesper(EntityType<? extends Chapter3Hesper> type, Level level) {
      super(type, level);
      this.setPersistenceRequired();
   }

   public static AttributeSupplier.Builder attributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 40.0).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 48.0).add(Attributes.STEP_HEIGHT, 1.1);
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(STANCE, 0);
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
      super.onSyncedDataUpdated(key);
      if (STANCE.equals(key)) {
         this.was = this.now;
         this.now = Stance.values()[this.entityData.get(STANCE)];
         this.began = this.tickCount;
      }
   }

   private void take(Stance stance) {
      if (this.entityData.get(STANCE) != stance.ordinal()) {
         this.entityData.set(STANCE, stance.ordinal());
      }
   }

   // ---------------------------------------------------------------- with whom

   /** Called every tick: she is there when she is in the story, near her hunter, and no scene has her. */
   static void keep(ServerLevel level) {
      if (level.getGameTime() % 20 != 0) {
         return;
      }
      for (ServerLevel one : level.getServer().getAllLevels()) {
         for (ServerPlayer hunter : java.util.List.copyOf(one.players())) {
            keep(hunter);
         }
      }
   }

   static void keep(ServerPlayer hunter) {
      Chapter3Hesper one = HERE.get(hunter.getUUID());
      boolean with = Story.of(hunter).get("hesper.with").equals("yes") && hunter.isAlive() && !hunter.isSpectator();
      var told = People.get(hunter.serverLevel(), "hesper");
      if (told != null && told.told() && !told.gone()) {
         with = false; // a scene has her
      }
      // in Threescore she is at home, at her stall (TownLater); she leaves the hunter's side when they look elsewhere, and is back at it on the road
      boolean home = told != null && told.place().equals("town.");
      if (home && with && (one == null || one.isRemoved() || one.position().subtract(hunter.position()).normalize().dot(hunter.getLookAngle()) < 0.3)) {
         with = false;
      }
      if (one != null && (!with || one.isRemoved() || one.level() != hunter.level())) {
         one.discard();
         HERE.remove(hunter.getUUID());
         one = null;
      }
      if (with && !home && told != null && !told.gone()) {
         told.discard(); // never two of her
      }
      if (with && one == null) {
         one = new Chapter3Hesper(Chapter3.HESPER.get(), hunter.serverLevel());
         one.hunter = hunter.getUUID();
         Vec3 at = Company.spot(hunter);
         one.moveTo(at.x, at.y, at.z, hunter.getYRot(), 0.0F);
         hunter.serverLevel().addFreshEntity(one);
         HERE.put(hunter.getUUID(), one);
      }
   }

   static Chapter3Hesper of(ServerPlayer hunter) {
      Chapter3Hesper one = HERE.get(hunter.getUUID());
      return one == null || one.isRemoved() ? null : one;
   }

   static void gone(UUID hunter) {
      Chapter3Hesper one = HERE.remove(hunter);
      if (one != null) {
         one.discard();
      }
   }

   // ---------------------------------------------------------------- what she does

   @Override
   protected void customServerAiStep() {
      super.customServerAiStep();
      if (!(this.hunter != null && this.level().getPlayerByUUID(this.hunter) instanceof ServerPlayer one)) {
         if (++this.lost > 200) {
            this.discard();
         }
         return;
      }
      this.lost = 0;
      this.heal--;
      this.powder--;
      double far = this.distanceTo(one);
      if (far > 26.0 && one.onGround()) {
         Vec3 at = Company.spot(one);
         this.getNavigation().stop();
         this.fallDistance = 0.0F;
         this.teleportTo(at.x, at.y, at.z);
         return;
      }
      LivingEntity foe = this.foe(one);
      if (this.heal <= 0 && one.getHealth() < one.getMaxHealth() * 0.45F && far < 18.0) {
         this.heal = HEAL_EVERY;
         this.mend(one);
      } else if (foe != null && this.powder <= 0) {
         this.powder = POWDER_EVERY;
         this.face(foe);
         powder((ServerLevel)this.level(), this.getEyePosition(), foe.position().add(0.0, foe.getBbHeight() * 0.6, 0.0));
      }
      if (this.quiet > 0) {
         this.quiet--;
         return;
      }
      double near = foe != null ? 6.5 : 3.6;
      if (foe != null && foe.distanceToSqr(this) < 16.0) {
         Vec3 off = this.position().subtract(foe.position()).multiply(1.0, 0.0, 1.0).normalize().scale(5.0);
         this.getNavigation().moveTo(this.getX() + off.x, this.getY(), this.getZ() + off.z, 1.35);
         this.take(Stance.STAND);
      } else if (far > near + 2.0) {
         if (this.tickCount % 8 == 0) {
            this.getNavigation().moveTo(one, one.isPassenger() ? 2.2 : far > 12.0 ? 1.6 : one.isSprinting() || far > 8.0 ? 1.3 : 0.95);
         }
         this.take(Stance.STAND);
      } else if (far < near || this.getNavigation().isDone()) {
         if (far < near) {
            this.getNavigation().stop();
         }
         this.getLookControl().setLookAt(foe != null ? foe : one, 12.0F, 30.0F);
         this.take(this.tickCount / 300 % 3 == 2 && foe == null ? Stance.READ : Stance.STAND);
      }
   }

   private void face(Entity to) {
      this.getLookControl().setLookAt(to, 60.0F, 40.0F);
      this.take(Stance.POINT);
      this.getNavigation().stop();
      this.quiet = 16;
   }

   private LivingEntity foe(ServerPlayer one) {
      LivingEntity best = null;
      for (Mob mob : this.level().getEntitiesOfClass(Mob.class, one.getBoundingBox().inflate(12.0, 6.0, 12.0), m -> m instanceof Enemy && m.isAlive() && (m.getTarget() == one || one.getLastHurtMob() == m))) {
         if (best == null || mob.distanceToSqr(one) < best.distanceToSqr(one)) {
            best = mob;
         }
      }
      return best;
   }

   private void mend(ServerPlayer one) {
      this.face(one);
      one.heal(one.getMaxHealth() * HEAL);
      ServerLevel level = (ServerLevel)this.level();
      Fx.motes(level, one.getX(), one.getY() + 1.0, one.getZ(), 24, 0.6, 0.06, 0x9BD9A8);
      level.playSound(null, one.blockPosition(), SoundEvents.SPLASH_POTION_BREAK, SoundSource.NEUTRAL, 0.8F, 1.3F);
      Talk.passing(one, "Hesper", "folk_hesper", "mend");
   }

   /** A bag of powder bursts there: what flies falls, what walks is slow. Also thrown by her in the scenes of Madder. */
   static void powder(ServerLevel level, Vec3 from, Vec3 at) {
      Vec3 by = at.subtract(from);
      for (int i = 0; i < 14; i++) {
         Vec3 p = from.add(by.scale(i / 14.0)).add(0.0, Math.sin(Math.PI * i / 14.0) * 1.2, 0.0);
         level.sendParticles(Chapter3Colour.dust(0xF2EBDA, 0.9F), p.x, p.y, p.z, 1, 0.03, 0.03, 0.03, 0.0);
      }
      level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 30, 1.2, 0.7, 1.2, 0.02);
      level.sendParticles(Chapter3Colour.dust(0xE9DDBE, 2.0F), at.x, at.y, at.z, 50, 1.5, 0.9, 1.5, 0.0);
      level.playSound(null, at.x, at.y, at.z, SoundEvents.WOOL_BREAK, SoundSource.NEUTRAL, 1.6F, 0.7F);
      for (Mob mob : level.getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(at, at).inflate(3.5), m -> m instanceof Enemy && m.isAlive())) {
         if (mob instanceof Chapter3Moth moth && !(mob instanceof Chapter3Motley)) {
            moth.choke();
         } else if (!(mob instanceof Chapter3Motley)) {
            mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
            mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0));
         }
      }
   }

   @Override
   protected InteractionResult mobInteract(Player player, InteractionHand hand) {
      if (hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer one && !Talk.talking(one)) {
         Talk.open(one, this, "folk_hesper");
         this.face(one);
      }
      return InteractionResult.sidedSuccess(this.level().isClientSide);
   }

   // ---------------------------------------------------------------- her body

   @Override
   protected Component getTypeName() {
      return Component.literal("Hesper");
   }

   @Override
   public String who() {
      return "hesper";
   }

   @Override
   public Stance stance() {
      return this.now;
   }

   @Override
   public Stance was() {
      return this.was;
   }

   @Override
   public float since(float partial) {
      return this.tickCount - this.began + partial;
   }

   @Override
   public boolean gone() {
      return false;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurt(source, amount);
   }

   @Override
   public boolean canBeSeenAsEnemy() {
      return false;
   }

   @Override
   public boolean isPushable() {
      return false;
   }

   @Override
   public boolean removeWhenFarAway(double distance) {
      return false;
   }

   @Override
   public boolean shouldBeSaved() {
      return false; // made anew beside her hunter
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
   }
}
