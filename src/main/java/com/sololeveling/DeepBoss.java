package com.sololeveling;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * What the descent's two bosses share: one attack at a time, told to every client with the moment it began so its shape
 * moves with it; marks on the floor before anything lands there; and phases that a big hit cannot skip.
 *
 * <p>The rule of both fights (docs/HOLLOW_CROWN.md): every attack is announced. A blow from a weapon can be parried; what
 * comes out of the floor or down from above can only be avoided.
 */
public abstract class DeepBoss extends Monster {
   private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(DeepBoss.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> BEGAN = SynchedEntityData.defineId(DeepBoss.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> FORM = SynchedEntityData.defineId(DeepBoss.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> FLAGS = SynchedEntityData.defineId(DeepBoss.class, EntityDataSerializers.INT);
   public static final int REST = 0, SLEEP = 1, WAKE = 2, REEL = 3;
   /** Something that lands on the floor after a warning. */
   private static final class Mark {
      double x, y, z, radius;
      float power;
      int left, colour;
      Runnable then;
   }

   /** A patch of floor that hurts to stand on. */
   private static final class Patch {
      double x, y, z, radius;
      int left;
      boolean green;
   }

   private final List<Mark> marks = new ArrayList<>();
   private final List<Patch> patches = new ArrayList<>();
   private final ServerBossEvent bar;
   /** The middle of the hall: shapes and places are counted from it. */
   protected BlockPos home;
   protected int age, gap = 30;
   private boolean ending;

   protected DeepBoss(EntityType<? extends DeepBoss> type, Level level, BossEvent.BossBarColor colour) {
      super(type, level);
      this.bar = colour == null ? null : new ServerBossEvent(this.getDisplayName(), colour, BossEvent.BossBarOverlay.PROGRESS);
      if (this.bar != null) {
         this.bar.setDarkenScreen(false);
      }
      this.xpReward = 0;
      this.setPersistenceRequired();
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(ACT, SLEEP).define(BEGAN, 0).define(FORM, 1).define(FLAGS, 0);
   }

   // ---------------------------------------------------------------- what the client sees

   public int act() {
      return this.entityData.get(ACT);
   }

   /** Ticks since the attack going on began. */
   public float acting(float partial) {
      return Math.max(0.0F, (int)this.level().getGameTime() - this.entityData.get(BEGAN) + partial);
   }

   public int form() {
      return this.entityData.get(FORM);
   }

   public boolean flag(int bit) {
      return (this.entityData.get(FLAGS) & 1 << bit) != 0;
   }

   protected void flag(int bit, boolean on) {
      int flags = this.entityData.get(FLAGS);
      this.entityData.set(FLAGS, on ? flags | 1 << bit : flags & ~(1 << bit));
   }

   protected void form(int form) {
      this.entityData.set(FORM, form);
      this.refreshDimensions();
   }

   /** Tests and screenshots: begins an attack now. */
   public void show(int act) {
      this.act(act);
   }

   protected void act(int act) {
      this.entityData.set(ACT, act);
      this.entityData.set(BEGAN, (int)this.level().getGameTime());
      this.age = 0;
      if (act == REST) {
         this.again = true;
      }
      if (act != REST) {
         this.getNavigation().stop();
      }
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
      super.onSyncedDataUpdated(key);
      if (FORM.equals(key)) {
         this.refreshDimensions();
      }
   }

   // ---------------------------------------------------------------- the fight's clock

   /** One tick of the attack going on: {@link #age} is how far it has come. */
   protected abstract void playing(ServerLevel level, int act);

   /** Nothing is going on: walk, or start something. */
   protected abstract void idle(ServerLevel level);

   /** Every tick, whatever is going on. */
   protected void always(ServerLevel level) {
   }

   /** The health this phase ends at: no hit goes past it. */
   protected abstract float floorHealth();

   /** The phase's health is spent. */
   protected abstract void spent(ServerLevel level);

   /** Whether a stagger may stop what is going on. */
   protected boolean canReel() {
      return this.act() != SLEEP && this.act() != WAKE;
   }

   @Override
   protected void customServerAiStep() {
      super.customServerAiStep();
      ServerLevel level = (ServerLevel)this.level();
      if (this.home == null) {
         this.home = this.findHome(level);
      }
      this.age++;
      if (this.bar != null) {
         this.bar.setProgress(this.getHealth() / this.getMaxHealth());
         this.bar.setName(this.getDisplayName());
      }
      this.land(level);
      this.burn(level);
      this.always(level);
      if (this.isRemoved() || this.act() == SLEEP) {
         return;
      }
      this.kick(level);
      if (Combat.staggered(this) && this.canReel()) {
         if (this.act() != REEL) {
            this.act(REEL);
         }
         return;
      }
      if (this.act() == REEL && this.age > 14) {
         this.act(REST);
      }
      float floor = this.floorHealth();
      if (floor > 0.0F && this.getHealth() <= floor + 0.01F && this.canReel() && this.act() != REEL) {
         this.spent(level);
      }
      int act = this.act();
      if (act == REST) {
         if (this.gap > 0) {
            this.gap--;
         }
         this.idle(level);
      } else if (act != REEL) {
         this.playing(level, act);
      }
   }

   private BlockPos findHome(ServerLevel level) {
      int floor = Pocket.is(level) ? Pocket.floorAt(level, this.blockPosition().getX()) : 0;
      int hall = Halls.of(floor);
      return hall != 0 && Halls.stands(hall) && Math.abs(this.getZ()) < 125 ? Halls.middle(level, hall) : this.blockPosition();
   }

   /** The attack is over; the next may come after this many ticks. */
   protected void done(int gap) {
      this.gap = gap;
      this.act(REST);
   }

   @Override
   public void setHealth(float health) {
      if (this.home != null && !this.ending && !this.level().isClientSide && health < this.getHealth()) {
         health = Math.max(health, this.floorHealth());
      }
      super.setHealth(health);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         this.ending = true;
      } else if (this.untouched(source)) {
         return false;
      }
      return super.hurt(source, amount);
   }

   /** What cannot hurt it now. */
   protected boolean untouched(DamageSource source) {
      return this.act() == SLEEP || this.act() == WAKE || source.getEntity() == null;
   }

   /** Of common size: it can be pushed about and poisoned, as a boss cannot. */
   protected boolean small() {
      return false;
   }

   /** Ticks its death is played for. */
   protected int dying() {
      return 60;
   }

   // ---------------------------------------------------------------- hunters

   protected List<ServerPlayer> hunters(double reach) {
      List<ServerPlayer> all = new ArrayList<>();
      for (ServerPlayer player : java.util.List.copyOf(((ServerLevel)this.level()).players())) {
         if (player.isAlive() && !player.isSpectator() && !player.isCreative() && player.distanceToSqr(this) < reach * reach) {
            all.add(player);
         }
      }
      return all;
   }

   private ServerPlayer prey;
   private int preyFor;
   private boolean again = true;

   /**
    * Whom it fights now ({@link Threat}): chosen anew after every attack, and every five seconds while it only walks. The name
    * is from when it was always the nearest; for that ask {@link #closest}.
    */
   protected ServerPlayer nearest() {
      if (!MobRules.targets() || this.act() == SLEEP || this.act() == WAKE) {
         return this.closest();
      }
      boolean gone = this.prey == null || !this.prey.isAlive() || this.prey.isSpectator() || this.prey.isCreative() || this.prey.hasDisconnected() || this.prey.level() != this.level()
         || this.prey.distanceToSqr(this) > 120.0 * 120.0;
      if (gone || this.act() == REST && (this.again || this.tickCount - this.preyFor > 100)) {
         List<ServerPlayer> all = this.hunters(this.reaches());
         this.prey = all.isEmpty() ? this.closest() : Threat.choose(this, all);
         this.preyFor = this.tickCount;
         this.again = false;
      }
      return this.prey;
   }

   /** How far off it still chooses hunters, while any is nearer than that. */
   protected double reaches() {
      return this instanceof FloorMob ? 28.0 : 60.0;
   }

   /** Fights this one from now on, until its next choice. */
   protected void prey(ServerPlayer hunter) {
      this.prey = hunter;
      this.preyFor = this.tickCount;
      this.again = false;
   }

   private int behind;

   /** Whether it answers a hunter who stays behind it. Heavy ones and bosses do. */
   protected boolean kicks() {
      return this.getBbWidth() >= 1.6F;
   }

   /** Two seconds behind a heavy one: it is heard and seen to notice, then it strikes back. */
   private void kick(ServerLevel level) {
      if (!this.kicks() || this.act() == WAKE || this.act() == REEL) {
         this.behind = 0;
         return;
      }
      double reach = this.getBbWidth() * 0.5 + 2.6;
      boolean there = this.hunters(reach + 3.0).stream().anyMatch(p -> flat(this.getX(), this.getZ(), p) <= reach && this.off(p) > 115.0F && Math.abs(p.getY() - this.getY()) < 3.0);
      if (this.behind < 28 && !there) {
         this.behind = Math.max(0, this.behind - 2);
         return;
      }
      this.behind++;
      Vec3 back = this.ahead(-reach * 0.55);
      if (this.behind == 28) {
         this.sound(net.minecraft.sounds.SoundEvents.RAVAGER_STEP, 1.6F, 0.6F);
      }
      if (this.behind >= 28 && this.behind % 3 == 0) {
         circle(level, back.x, this.getY() + 0.15, back.z, reach * 0.6, 0xFF7A2A, 14);
      }
      if (this.behind >= 42) {
         this.behind = -30;
         this.sound(net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.6F, 0.6F);
         Fx.shards(level, back.x, this.getY() + 0.6, back.z, 16, 0.8, 0.35, 0xFF7A2A);
         for (ServerPlayer player : this.hunters(reach + 3.0)) {
            if (flat(this.getX(), this.getZ(), player) <= reach + 0.4 && this.off(player) > 100.0F && Math.abs(player.getY() - this.getY()) < 3.0
               && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.7F))) {
               Fight.throwBack(player, this.getX(), this.getZ(), this.throwing(), 0.4);
            }
         }
      }
   }

   protected ServerPlayer closest() {
      ServerPlayer best = null;
      for (ServerPlayer player : this.hunters(120.0)) {
         if (best == null || player.distanceToSqr(this) < best.distanceToSqr(this)) {
            best = player;
         }
      }
      return best;
   }

   protected static double flat(double x, double z, ServerPlayer player) {
      return Math.hypot(player.getX() - x, player.getZ() - z);
   }

   /** Turns towards a point, no faster than this many degrees a tick. */
   protected void face(double x, double z, float speed) {
      float want = (float)Math.toDegrees(Mth.atan2(z - this.getZ(), x - this.getX())) - 90.0F;
      float yaw = Mth.approachDegrees(this.getYRot(), want, speed);
      this.setYRot(yaw);
      this.yBodyRot = yaw;
      this.setYHeadRot(yaw);
   }

   protected Vec3 ahead(double distance) {
      double a = Math.toRadians(this.getYRot());
      return new Vec3(this.getX() - Math.sin(a) * distance, this.getY(), this.getZ() + Math.cos(a) * distance);
   }

   /** Degrees between where the boss looks and where the hunter stands. */
   protected float off(ServerPlayer player) {
      float to = (float)Math.toDegrees(Mth.atan2(player.getZ() - this.getZ(), player.getX() - this.getX())) - 90.0F;
      return Math.abs(Mth.wrapDegrees(to - this.getYRot()));
   }

   /** This hunter has just parried a blow of this creature. */
   protected void parried(ServerPlayer player) {
   }

   /** A weapon's blow at everyone in reach before the boss. It can be parried. */
   protected int swing(double reach, float arc, float power) {
      int hit = 0;
      for (ServerPlayer player : this.hunters(reach + 4.0)) {
         if (flat(this.getX(), this.getZ(), player) <= reach + 0.4 && this.off(player) <= arc / 2.0F && Math.abs(player.getY() - this.getY()) < 5.0) {
            if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
               Fight.throwBack(player, this.getX(), this.getZ(), this.throwing() * Math.clamp(power, 0.6, 1.2), 0.36);
               hit++;
            }
         }
      }
      return hit;
   }

   /** How many blocks a usual blow of it throws a hunter ({@link Fight#blocks}). */
   protected double throwing() {
      return Fight.blocks(this);
   }

   protected float power(float share) {
      return (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE) * share;
   }

   /** What no weapon turns aside: it has no body to parry. */
   protected boolean burnt(ServerPlayer player, float power) {
      return Fight.hurt(player, Fight.area(this), this.power(power));
   }

   // ---------------------------------------------------------------- the floor

   /** An area is this much wider than its number says: what is drawn for it by hand should be too. */
   public static final double WIDER = 1.33;

   /** Warns of something landing here after this many ticks, then lands it: {@link #WIDER}, and with a splash round it. */
   protected void mark(double x, double y, double z, double radius, int ticks, float power, int colour, Runnable then) {
      this.markExactly(x, y, z, radius * WIDER, ticks, power, colour, then);
   }

   /** As {@link #mark}, just as wide as it says. */
   protected void markExactly(double x, double y, double z, double radius, int ticks, float power, int colour, Runnable then) {
      Mark m = new Mark();
      m.x = x;
      m.y = y;
      m.z = z;
      m.radius = radius;
      m.left = ticks;
      m.power = power;
      m.colour = colour;
      m.then = then;
      this.marks.add(m);
   }

   protected void patch(double x, double y, double z, double radius, int ticks, boolean green) {
      Patch p = new Patch();
      p.x = x;
      p.y = y;
      p.z = z;
      p.radius = radius;
      p.left = ticks;
      p.green = green;
      this.patches.add(p);
   }

   protected void clearFloor() {
      this.marks.clear();
      this.patches.clear();
   }

   private void land(ServerLevel level) {
      for (Mark m : List.copyOf(this.marks)) {
         if (m.left % 3 == 0) {
            circle(level, m.x, m.y + 0.15, m.z, m.radius, m.colour, (int)(m.radius * 7.0) + 4);
         }
         if (m.left-- > 0) {
            continue;
         }
         this.marks.remove(m);
         Fx.ring(level, m.x, m.y + 0.2, m.z, m.colour);
         Fx.shards(level, m.x, m.y + 0.6, m.z, 12 + (int)(m.radius * 6), m.radius * 0.4, 0.4, m.colour);
         if (m.then != null) {
            m.then.run();
         }
         if (m.power > 0.0F) {
            Fight.burst(this, m.x, m.y, m.z, m.radius, this.power(m.power), this.throwing());
         }
      }
   }

   /** A ring of light on the floor, as wide as what will land there. */
   protected static void circle(ServerLevel level, double x, double y, double z, double radius, int colour, int points) {
      ParticleOptions dust = new net.minecraft.core.particles.DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), 1.6F);
      double from = level.random.nextDouble() * Math.PI;
      for (ServerPlayer player : java.util.List.copyOf(level.players())) {
         if (player.distanceToSqr(x, y, z) > 90.0 * 90.0) {
            continue;
         }
         for (int i = 0; i < points; i++) {
            double a = from + Math.PI * 2 * i / points;
            level.sendParticles(player, dust, true, x + Math.cos(a) * radius, y, z + Math.sin(a) * radius, 1, 0.0, 0.0, 0.0, 0.0);
         }
      }
   }

   /** What a burning floor does each time, as a share of the attack: many small ones. */
   protected static final float PATCH = 0.12F;

   private void burn(ServerLevel level) {
      for (Iterator<Patch> it = this.patches.iterator(); it.hasNext();) {
         Patch p = it.next();
         if (--p.left <= 0) {
            it.remove();
            continue;
         }
         if (p.left % 4 == 0) {
            level.sendParticles(p.green ? net.minecraft.core.particles.ParticleTypes.SCULK_SOUL : net.minecraft.core.particles.ParticleTypes.FLAME, p.x, p.y + 0.2, p.z, (int)(p.radius * 5), p.radius * 0.45, 0.1, p.radius * 0.45, 0.02);
            circle(level, p.x, p.y + 0.1, p.z, p.radius, p.green ? 0x40E090 : 0xFF9030, (int)(p.radius * 4));
         }
         if (p.left % 12 == 0) {
            for (ServerPlayer player : this.hunters(120.0)) {
               if (flat(p.x, p.z, player) <= p.radius && Math.abs(player.getY() - p.y) < 1.6) {
                  this.burnt(player, PATCH);
               }
            }
         }
      }
   }

   protected void sound(SoundEvent sound, float volume, float pitch) {
      this.level().playSound(null, this.getX(), this.getY() + 2.0, this.getZ(), sound, SoundSource.HOSTILE, volume, pitch);
   }

   /** A line in the middle of every hunter's screen. */
   protected void say(String key) {
      for (ServerPlayer player : this.hunters(160.0)) {
         player.displayClientMessage(Component.translatable(key), true);
      }
   }

   // ---------------------------------------------------------------- housekeeping

   @Override
   public void startSeenByPlayer(ServerPlayer player) {
      super.startSeenByPlayer(player);
      if (this.bar != null) {
         this.bar.addPlayer(player);
      }
   }

   @Override
   public void stopSeenByPlayer(ServerPlayer player) {
      super.stopSeenByPlayer(player);
      if (this.bar != null) {
         this.bar.removePlayer(player);
      }
   }

   @Override
   public void baseTick() {
      super.baseTick();
      if (this.bar != null && !this.level().isClientSide() && this.isDeadOrDying()) {
         // its own turn ends with its life, so the bar would keep the last share it had: empty at once, gone after a second
         this.bar.setProgress(0.0F);
         if (this.deathTime >= 20) {
            this.bar.removeAllPlayers();
         }
      }
   }

   @Override
   protected void tickDeath() {
      this.deathTime++;
      if (!(this.level() instanceof ServerLevel level)) {
         return;
      }
      if (this.deathTime % 5 == 0) {
         Fx.shards(level, this.getX(), this.getY() + this.getBbHeight() * 0.5, this.getZ(), 24, 1.2, 0.4, 0xC090FF);
      }
      if (this.deathTime >= this.dying()) {
         this.remove(RemovalReason.KILLED);
      }
   }

   @Override
   public boolean removeWhenFarAway(double distance) {
      return false;
   }

   @Override
   public void checkDespawn() {
   }

   @Override
   protected boolean canRide(net.minecraft.world.entity.Entity vehicle) {
      return false;
   }

   @Override
   public boolean isPushable() {
      return this.small() && super.isPushable();
   }

   @Override
   protected void doPush(net.minecraft.world.entity.Entity entity) {
      if (this.small()) {
         super.doPush(entity);
      }
   }

   @Override
   public boolean canBeAffected(net.minecraft.world.effect.MobEffectInstance effect) {
      return this.small() && super.canBeAffected(effect);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.form(Math.max(1, tag.getInt("form")));
      if (tag.contains("home")) {
         this.home = BlockPos.of(tag.getLong("home"));
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("form", this.form());
      if (this.home != null) {
         tag.putLong("home", this.home.asLong());
      }
   }
}
