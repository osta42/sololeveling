package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.Steps;
import com.huntercampaign.Tess;
import com.sololeveling.Mobs;
import com.sololeveling.Sys;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Slag that has learned to walk. What holds for the small ones and for the Slagback: one act at a time, seen before it lands; cold it is hard, hot it is soft. */
@EventBusSubscriber(modid = Campaign.MODID)
public abstract class Chapter4Slag extends Monster {
   public static final int SLEEP = 0, RISE = 1, WALK = 2, GLOW = 3, LEAP = 4, SOFT = 5, CRACKED = 6, STAMP = 7, REAR = 8, TURN = 9, CHARGE = 10;
   private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(Chapter4Slag.class, EntityDataSerializers.INT);
   static final Set<Chapter4Slag> LIVE = Collections.newSetFromMap(new WeakHashMap<>());
   /** While a blow of this chapter is dealt: what it takes of the hunter's whole health. */
   static float share;

   protected int began;
   protected UUID hunter;
   String group = "";
   protected boolean struck;
   protected Vec3 home;
   private float most;

   Chapter4Slag(EntityType<? extends Chapter4Slag> type, Level level) {
      super(type, level);
      this.setPersistenceRequired();
      this.xpReward = 0;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(ACT, WALK);
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
      super.onSyncedDataUpdated(key);
      if (ACT.equals(key) && this.level().isClientSide) {
         this.began = this.tickCount;
      }
   }

   public final int act() {
      return this.entityData.get(ACT);
   }

   public final float since(float partial) {
      return this.tickCount - this.began + partial;
   }

   protected final int since() {
      return this.tickCount - this.began;
   }

   protected final void act(int act) {
      this.entityData.set(ACT, act, true);
      this.began = this.tickCount;
      this.struck = false;
   }

   /** For pictures only. */
   public final void pose(int act) {
      this.setNoAi(true);
      this.act(act);
   }

   /** How hot it is, 0 to 1: what the model glows with. */
   public abstract float heat(float partial);

   public final boolean asleep() {
      return this.act() == SLEEP;
   }

   /** Somebody the fight is about is near: no longer a heap of stones. */
   final void wake() {
      if (this.asleep()) {
         this.act(RISE);
         this.sound(SoundEvents.BASALT_BREAK, 1.0F, 0.6F);
      }
   }

   static <T extends Chapter4Slag> T make(EntityType<T> type, ServerPlayer hunter, Vec3 at, String group, int strong, boolean asleep) {
      ServerLevel level = hunter.serverLevel();
      T one = type.create(level);
      one.moveTo(at.x, at.y, at.z, hunter.getRandom().nextFloat() * 360.0F, 0.0F);
      one.hunter = hunter.getUUID();
      one.group = group;
      one.home = at;
      plain(one);
      level.addFreshEntity(one);
      Mobs.setLevel(one, strong);
      one.act(asleep ? SLEEP : RISE);
      LIVE.add(one);
      return one;
   }

   @SuppressWarnings("unchecked")
   private static void plain(Chapter4Slag one) { // no affixes rolled on the story's own
      var mask = NeoForgeRegistries.ATTACHMENT_TYPES.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("solo_leveling", "affixes"));
      if (mask != null) {
         one.setData((net.neoforged.neoforge.attachment.AttachmentType<Integer>)mask, 1 << 30);
      }
   }

   static List<Chapter4Slag> of(ServerPlayer hunter, String group) {
      LIVE.removeIf(one -> one.isRemoved() || !one.isAlive());
      return LIVE.stream().filter(one -> hunter.getUUID().equals(one.hunter) && (group.isEmpty() || one.group.equals(group))).toList();
   }

   static void clear(ServerPlayer hunter, String group) {
      of(hunter, group).forEach(Entity::discard);
   }

   protected final ServerPlayer hunter() {
      return this.hunter == null ? this.level().getNearestPlayer(this, 32.0) instanceof ServerPlayer one ? one : null : Chapter4.player((ServerLevel)this.level(), this.hunter);
   }

   protected final void sound(SoundEvent what, float loud, float pitch) {
      this.level().playSound(null, this.getX(), this.getY(), this.getZ(), what, SoundSource.HOSTILE, loud, pitch);
   }

   protected final void turn(Vec3 to, float most) {
      float yaw = Mth.approachDegrees(this.getYRot(), Chapter4Body.yaw(this.position(), to), most);
      this.setYRot(yaw);
      this.setYBodyRot(yaw);
      this.setYHeadRot(yaw);
   }

   protected static final int TAKEN = 1, PARRIED = 2, MISSED = 0;

   /** One blow, one try. */
   protected final int strike(ServerPlayer one, float much) {
      this.struck = true;
      return strike(this, one, much);
   }

   static int strike(net.minecraft.world.entity.LivingEntity by, ServerPlayer one, float much) {
      boolean ready = Sys.data(one).time("parry.until") >= by.level().getGameTime();
      share = much;
      one.invulnerableTime = 0;
      boolean took = one.hurt(by.damageSources().mobAttack(by), 6.0F);
      share = 0.0F;
      return took ? TAKEN : ready && Sys.data(one).time("parry.until") == 0L ? PARRIED : MISSED;
   }

   @Override
   protected void customServerAiStep() {
      super.customServerAiStep();
      LIVE.add(this);
      ServerPlayer one = this.hunter();
      if (one == null || this.isNoAi()) {
         this.getNavigation().stop();
         return;
      }
      if (!this.asleep() && this.getTarget() != one) {
         this.setTarget(one); // the hunter's skills look for whoever means them harm
      }
      this.tick(one);
   }

   protected abstract void tick(ServerPlayer one);

   /** What share of the whole a blow of the hunter's may take now, and how much of it counts. */
   protected abstract float counts(DamageSource source);

   protected abstract float most(DamageSource source);

   /** A good blow takes at least this, however weak the hand. */
   protected float least() {
      return 0.0F;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (this.level().isClientSide || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return super.hurt(source, amount);
      }
      if (source.is(DamageTypeTags.IS_FIRE) || source.getEntity() instanceof Chapter4Slag || source.getEntity() == null) {
         return false;
      }
      if (source.getEntity() instanceof Tess && this.asleep()) {
         return false;
      }
      this.wake();
      float counts = this.counts(source);
      if (counts < 0.5F && source.getEntity() instanceof ServerPlayer) { // one hears that it is no use
         this.sound(SoundEvents.ANVIL_LAND, 0.35F, 1.9F);
         ((ServerLevel)this.level()).sendParticles(ParticleTypes.CRIT, this.getX(), this.getY(0.7), this.getZ(), 6, 0.3, 0.2, 0.3, 0.2);
      }
      this.most = this.most(source);
      boolean took = super.hurt(source, amount * counts);
      if (took && source.getEntity() instanceof ServerPlayer one) {
         this.wounded(one);
      }
      return took;
   }

   protected void wounded(ServerPlayer one) {
   }

   static final BlockState STONE = Blocks.BASALT.defaultBlockState(), HOT = Blocks.MAGMA_BLOCK.defaultBlockState();

   protected final void crumbs(int count, double wide, boolean hot) {
      ServerLevel level = (ServerLevel)this.level();
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, hot ? HOT : STONE), this.getX(), this.getY(0.5), this.getZ(), count, wide, wide * 0.6, wide, 0.12);
      if (hot) {
         level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY(0.5), this.getZ(), count / 8 + 1, wide, 0.2, wide, 0.0);
      }
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.DEEPSLATE_BREAK;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.DEEPSLATE_BRICKS_BREAK;
   }

   @Override
   protected void playStepSound(BlockPos p, BlockState state) {
      this.playSound(SoundEvents.BASALT_STEP, 0.5F, 0.7F);
   }

   @Override
   public boolean fireImmune() {
      return true;
   }

   @Override
   public boolean shouldBeSaved() {
      return false;
   }

   @Override
   protected boolean shouldDespawnInPeaceful() {
      return false;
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
   public void remove(RemovalReason reason) {
      LIVE.remove(this);
      super.remove(reason);
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onDamage(LivingDamageEvent.Pre event) {
      if (share > 0.0F && event.getEntity() instanceof ServerPlayer one) {
         event.setNewDamage(one.getMaxHealth() * share * (1.0F - Math.min(20, one.getArmorValue()) * 0.0175F));
      }
      if (event.getEntity() instanceof Chapter4Slag slag && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         float whole = slag.getMaxHealth(), much = Math.min(event.getNewDamage(), whole * slag.most);
         if (event.getSource().getEntity() instanceof ServerPlayer) {
            much = Math.max(much, whole * Math.min(slag.least(), slag.most));
         }
         event.setNewDamage(much);
      }
   }
}
