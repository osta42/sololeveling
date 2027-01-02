package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * The Head Surgeon, floor 10: a scalpel of his own and four arms on his back, each with one thing it does. What is hit
 * while an arm is out counts against that arm; broken, it takes its attack with it. At half health he goes to his table
 * to stitch one back on, and can be stopped. The great lamp goes out from then on, and the dome's own arms join in.
 *
 * <p>Since the mob overhaul (docs/floors/10-head-surgeon.md) he fights the whole party: the hook takes one hunter and throws
 * them at another, the saw blade is rolled from hunter to hunter, and a rail let down from the dome carries him to whoever stands back.
 */
public final class HeadSurgeon extends DeepBoss {
   public static final int SCALPEL = 10, SAW = 11, HOOK = 12, NEEDLE = 13, LANTERN = 14, STITCH = 15, DARK = 16, ROLL = 17, RAIL = 18, HAUL = 19, HOLD = 20, THROW = 21;
   /** Flags: arms 0 lantern, 1 saw, 2 hook, 3 needle broken; the lamp out; the second phase. */
   public static final int LAMP_OUT = 4, SECOND = 5, JAR = 6;
   private static final int[] ARM_OF = {1, 2, 3, 0};
   /** Two places on the floor: the way the blade rolls now, or the two ends of the rail. */
   private static final EntityDataAccessor<Vector3f> FROM = SynchedEntityData.defineId(HeadSurgeon.class, EntityDataSerializers.VECTOR3);
   private static final EntityDataAccessor<Vector3f> TO = SynchedEntityData.defineId(HeadSurgeon.class, EntityDataSerializers.VECTOR3);
   /** Game time the blade set out on this stretch, or he lands from the rail; 0 not yet. */
   private static final EntityDataAccessor<Integer> WHEN = SynchedEntityData.defineId(HeadSurgeon.class, EntityDataSerializers.INT);
   /** Whom the hook has, as an entity's number; 0 nobody. */
   private static final EntityDataAccessor<Integer> HOOKED = SynchedEntityData.defineId(HeadSurgeon.class, EntityDataSerializers.INT);
   /** Game time he last drew his foot back for a kick. */
   private static final EntityDataAccessor<Integer> KICKED = SynchedEntityData.defineId(HeadSurgeon.class, EntityDataSerializers.INT);
   /** The rail's height over the floor, how high he hangs under it, and half the width the blade cuts. */
   public static final double RAIL_UP = 10.4, HANG = 3.6, BLADE = 1.5;
   public static final int HELD_FOR = 26;
   private final float[] worn = new float[4];
   private int dark, lampNext = 500, ceilingNext = 160, last;
   private float stitched;
   private boolean table;
   private Vec3 aim = Vec3.ZERO;
   private int rollNext = 100, railNext = 160;
   /** The blade: which stretch it is on, when that began, where it goes after, and whom it has cut on it. */
   private int leg, legAt;
   private Vec3 after = Vec3.ZERO;
   private final Set<Integer> cut = new HashSet<>();
   /** The rail: where he took hold of it, where he lets go, and how many ticks lie between. */
   private Vec3 start = Vec3.ZERO, stop = Vec3.ZERO;
   private int crossing;

   public HeadSurgeon(EntityType<? extends HeadSurgeon> type, Level level) {
      super(type, level, BossEvent.BossBarColor.YELLOW);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(FROM, new Vector3f()).define(TO, new Vector3f()).define(WHEN, 0).define(HOOKED, 0).define(KICKED, -1000);
   }

   // ---------------------------------------------------------------- what the client draws from

   public Vec3 from() {
      return new Vec3(this.entityData.get(FROM));
   }

   public Vec3 to() {
      return new Vec3(this.entityData.get(TO));
   }

   /** Whether the blade has left his arm, or his landing from the rail is settled. */
   public boolean under() {
      return this.entityData.get(WHEN) != 0;
   }

   /** Ticks since {@link #WHEN}; below nothing while it is still to come. */
   public float when(float partial) {
      return (int)this.level().getGameTime() - this.entityData.get(WHEN) + partial;
   }

   /** Ticks since he drew back for a kick; the kick lands at 14. */
   public float kicking(float partial) {
      return (int)this.level().getGameTime() - this.entityData.get(KICKED) + partial;
   }

   public Entity hooked() {
      int id = this.entityData.get(HOOKED);
      return id == 0 ? null : this.level().getEntity(id);
   }

   /** Ticks the blade takes for a stretch this long. */
   public static int rolls(double far) {
      return Math.max(12, (int)Math.ceil(far / 1.5));
   }

   private void way(Vec3 from, Vec3 to, int when) {
      this.entityData.set(FROM, from.toVector3f());
      this.entityData.set(TO, to.toVector3f());
      this.entityData.set(WHEN, when);
   }

   // ----------------------------------------------------------------

   /** Whatever ends an attack (its end, a stagger, a broken arm, the table) also lets go of the hunter, the rail and the blade. */
   @Override
   protected void act(int act) {
      super.act(act);
      if (act != RAIL) {
         this.setNoGravity(false);
      }
      if (act != HAUL && act != HOLD) {
         Holds.drop(this);
         this.entityData.set(HOOKED, 0);
      }
      this.entityData.set(WHEN, 0);
      this.leg = 0;
      this.cut.clear();
   }

   @Override
   protected void tickDeath() {
      this.setNoGravity(false);
      super.tickDeath();
   }

   @Override
   protected boolean kicks() {
      return super.kicks() && this.act() != RAIL && this.act() != STITCH;
   }

   /** The kick is the shared code's ({@link DeepBoss}); its first sound is the only sign of it, and tells the client to draw the foot back. */
   @Override
   protected void sound(net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
      if (sound == SoundEvents.RAVAGER_STEP) {
         this.entityData.set(KICKED, (int)this.level().getGameTime());
      }
      super.sound(sound, volume, pitch);
   }

   /** The arm an attack is made with, or -1. */
   private static int arm(int act) {
      return act == ROLL ? 1 : act == HAUL || act == HOLD ? 2 : act >= SAW && act <= LANTERN ? ARM_OF[act - SAW] : -1;
   }

   @Override
   protected float floorHealth() {
      return this.table ? 0.0F : this.getMaxHealth() * 0.5F;
   }

   @Override
   protected boolean canReel() {
      return super.canReel() && this.act() != DARK;
   }

   @Override
   protected void spent(ServerLevel level) {
      this.table = true;
      this.flag(SECOND, true);
      this.stitched = 0.0F;
      Vec3 at = Vec3.atBottomCenterOf(this.home.offset(0, 0, -2));
      Fx.shards(level, this.getX(), this.getY() + 2.5, this.getZ(), 40, 0.8, 0.4, 0xE0B060);
      this.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
      this.act(STITCH);
      this.say("boss.solo_leveling.surgeon.stitch");
      this.sound(SoundEvents.SMITHING_TABLE_USE, 3.0F, 0.6F);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      float before = this.getHealth();
      boolean hurt = super.hurt(source, amount);
      float lost = before - this.getHealth();
      if (!hurt || !(this.level() instanceof ServerLevel level) || !this.isAlive()) {
         return hurt;
      }
      if (this.act() == STITCH) {
         this.stitched += lost;
         if (this.stitched >= this.getMaxHealth() * 0.05F) {
            // stopped at the table: nothing is mended
            this.say("boss.solo_leveling.surgeon.stopped");
            this.act(REEL);
            this.age = -40;
         }
         return true;
      }
      int arm = arm(this.act());
      if (arm >= 0 && !this.flag(arm)) {
         this.worn[arm] += lost;
         if (this.worn[arm] >= this.getMaxHealth() * 0.055F) {
            this.breakArm(level, arm);
         }
      }
      return true;
   }

   private void breakArm(ServerLevel level, int arm) {
      this.flag(arm, true);
      Vec3 at = this.position().add(0.0, 4.0, 0.0);
      Fx.shards(level, at.x, at.y, at.z, 50, 0.9, 0.5, 0xE0A040);
      level.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 30, 0.6, 0.6, 0.6, 0.5);
      this.sound(SoundEvents.ITEM_BREAK, 3.0F, 0.5F);
      this.sound(SoundEvents.ANVIL_LAND, 1.5F, 0.7F);
      this.say("boss.solo_leveling.surgeon.arm." + arm);
      this.act(REEL);
      this.age = -26;
   }

   @Override
   protected void always(ServerLevel level) {
      if (this.act() != RAIL && this.isNoGravity()) {
         this.setNoGravity(false);
      }
      this.coals(level);
      this.rollNext--;
      this.railNext--;
      if (this.act() == SLEEP) {
         ServerPlayer near = this.nearest();
         if (near != null && near.distanceToSqr(this) < 23.0 * 23.0) {
            this.act(WAKE);
            this.say("boss.solo_leveling.surgeon.wake");
            this.sound(SoundEvents.BELL_RESONATE, 3.0F, 0.5F);
         }
         return;
      }
      // the channel round the floor burns whoever falls in, and spits them out
      if (this.tickCount % 10 == 0) {
         for (ServerPlayer player : this.hunters(80.0)) {
            double x = player.getX() - this.home.getX() - 0.5, z = player.getZ() - this.home.getZ() - 0.5, d = Math.hypot(x, z);
            if (player.getY() < this.home.getY() - 1.6 && d > 18.0 && d < 32.0) {
               this.burnt(player, 0.35F);
               player.setDeltaMovement(-x / d * 0.75, 1.05, -z / d * 0.75);
               player.hurtMarked = true;
               player.fallDistance = 0.0F;
               level.sendParticles(net.minecraft.core.particles.ParticleTypes.SCULK_SOUL, player.getX(), player.getY() + 0.5, player.getZ(), 20, 0.4, 0.4, 0.4, 0.1);
            }
         }
      }
      // nobody lures him into it
      double hx = this.getX() - this.home.getX() - 0.5, hz = this.getZ() - this.home.getZ() - 0.5, away = Math.hypot(hx, hz);
      if (away > 20.5) {
         this.setPos(this.getX() - hx / away * (away - 20.5), Math.max(this.getY(), this.home.getY()), this.getZ() - hz / away * (away - 20.5));
      }
      if (this.dark > 0 && --this.dark == 0) {
         this.flag(LAMP_OUT, false);
         this.sound(SoundEvents.COPPER_BULB_TURN_ON, 4.0F, 0.5F);
      }
      if (!this.flag(SECOND) || this.act() == STITCH) {
         return;
      }
      if (--this.ceilingNext <= 0) {
         // the dome's own arms: a shadow, then the blow
         this.ceilingNext = 110 - (int)(30 * (1.0F - this.getHealth() / this.getMaxHealth()));
         for (ServerPlayer player : this.hunters(60.0)) {
            Vec3 lead = player.position().add(player.getDeltaMovement().multiply(6.0, 0.0, 6.0));
            this.ceiling(level, lead.x, lead.z, 26);
            double a = this.random.nextDouble() * Math.PI * 2;
            this.ceiling(level, player.getX() + Math.cos(a) * 5.0, player.getZ() + Math.sin(a) * 5.0, 38);
         }
      }
      if (!this.flag(JAR) && this.getHealth() < this.getMaxHealth() * 0.25F) {
         // late in the fight one of the great jars gives way
         this.flag(JAR, true);
         BlockPos at = this.home.offset(15, 0, 0);
         HallProp hall = HallProp.near(level, HallProp.THEATRE, this.home, 4.0);
         if (hall != null) {
            hall.state(hall.state() | 1);
         }
         this.say("boss.solo_leveling.surgeon.jar");
         level.playSound(null, at, SoundEvents.GLASS_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 5.0F, 0.4F);
         for (int i = 0; i < 3; i++) {
            this.mark(at.getX() + 0.5, at.getY(), at.getZ() - 9.5 + i * 9.0, 4.6, 40, 1.4F, 0x40E090, null);
            this.patch(at.getX() + 0.5, at.getY(), at.getZ() - 9.5 + i * 9.0, 4.6 * WIDER, 20 * 600, true);
         }
      }
   }

   private void ceiling(ServerLevel level, double x, double z, int ticks) {
      double dx = x - this.home.getX() - 0.5, dz = z - this.home.getZ() - 0.5;
      if (dx * dx + dz * dz > 21.5 * 21.5) {
         return;
      }
      double y = this.home.getY();
      HallProp.passing(level, HallProp.STRIKE, x, y, z, ticks, ticks + 26);
      this.mark(x, y, z, 2.4, ticks, 1.2F, 0xFF5040, () -> level.playSound(null, x, y, z, SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.6F));
   }

   @Override
   protected void idle(ServerLevel level) {
      ServerPlayer target = this.nearest();
      if (target == null) {
         return;
      }
      this.face(target.getX(), target.getZ(), 14.0F);
      double d = flat(this.getX(), this.getZ(), target);
      if (this.flag(SECOND) && this.dark <= 0 && --this.lampNext <= 0) {
         this.lampNext = 560;
         this.act(DARK);
         return;
      }
      if (this.gap <= 0) {
         ServerPlayer back = this.standingBack();
         if (back != null && back != target && this.random.nextFloat() < 0.5F) {
            // busy with one, he reaches for the one who thinks they are out of it
            this.prey(back);
            target = back;
            d = flat(this.getX(), this.getZ(), target);
         }
         List<Integer> can = new ArrayList<>();
         if (d < 4.6) {
            can.add(SCALPEL);
         }
         if (!this.flag(1) && d < 6.0) {
            can.add(SAW);
         }
         if (!this.flag(3) && d < 6.5) {
            can.add(NEEDLE);
         }
         if (!this.flag(2) && d > 6.0 && d < 21.0) {
            can.add(HOOK);
         }
         if (!this.flag(0) && d > 4.0) {
            can.add(LANTERN);
         }
         if (!this.flag(1) && d > 5.0 && this.rollNext <= 0) {
            can.add(ROLL);
         }
         if (d > 10.0 && this.railNext <= 0) {
            can.add(RAIL);
         }
         if (can.size() > 1) {
            can.remove(Integer.valueOf(this.last));
         }
         if (!can.isEmpty()) {
            this.last = can.get(this.random.nextInt(can.size()));
            this.aim = target.position();
            if (this.last == ROLL) {
               this.rollNext = 260;
            } else if (this.last == RAIL) {
               this.railNext = this.dark > 0 ? 160 : 300;
            }
            this.act(this.last);
            return;
         }
      }
      double speed = this.dark > 0 ? 1.5 : this.flag(SECOND) ? 1.2 : 1.0;
      if (d > 3.2) {
         this.getNavigation().moveTo(target, speed);
      } else {
         this.getNavigation().stop();
      }
   }

   /** The farthest hunter, while another is close to him; else null. */
   private ServerPlayer standingBack() {
      ServerPlayer near = this.closest(), far = null;
      if (near == null || flat(this.getX(), this.getZ(), near) > 7.0) {
         return null;
      }
      for (ServerPlayer player : this.hunters(40.0)) {
         double d = flat(this.getX(), this.getZ(), player);
         if (player != near && d > 9.0 && (far == null || d > flat(this.getX(), this.getZ(), far))) {
            far = player;
         }
      }
      return far;
   }

   private ServerPlayer other(ServerPlayer than, double reach) {
      ServerPlayer best = null;
      for (ServerPlayer player : this.hunters(reach)) {
         if (player != than && (best == null || player.distanceToSqr(this) < best.distanceToSqr(this))) {
            best = player;
         }
      }
      return best;
   }

   // ---------------------------------------------------------------- the floor he fights on

   private Vec3 middle() {
      return Vec3.atBottomCenterOf(this.home);
   }

   /** From here past there, as far as the fighting floor goes (this many blocks from its middle). */
   private Vec3 rim(Vec3 from, Vec3 past, double most) {
      Vec3 m = this.middle();
      double dx = past.x - from.x, dz = past.z - from.z, l = Math.hypot(dx, dz);
      if (l < 0.1) {
         double yaw = Math.toRadians(this.getYRot());
         dx = -Math.sin(yaw);
         dz = Math.cos(yaw);
         l = 1.0;
      }
      dx /= l;
      dz /= l;
      double x = from.x - m.x, z = from.z - m.z, b = x * dx + z * dz, under = b * b - (x * x + z * z - most * most);
      double far = Math.max(0.0, -b + Math.sqrt(Math.max(0.0, under)));
      return new Vec3(from.x + dx * far, m.y, from.z + dz * far);
   }

   /** Two lines of light on the floor, as far apart as what will come along between them. */
   private static void lane(ServerLevel level, Vec3 a, Vec3 b, double half, int colour) {
      double dx = b.x - a.x, dz = b.z - a.z, l = Math.hypot(dx, dz);
      if (l < 0.5) {
         return;
      }
      dx /= l;
      dz /= l;
      var dust = new net.minecraft.core.particles.DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), 1.5F);
      for (ServerPlayer player : java.util.List.copyOf(level.players())) {
         if (player.distanceToSqr(a) > 90.0 * 90.0) {
            continue;
         }
         for (double d = level.random.nextDouble(); d < l; d += 1.1) {
            for (int side = -1; side <= 1; side += 2) {
               level.sendParticles(player, dust, true, a.x + dx * d - dz * half * side, a.y + 0.15, a.z + dz * d + dx * half * side, 1, 0.0, 0.0, 0.0, 0.0);
            }
         }
      }
   }

   private void soundAt(ServerLevel level, Vec3 at, net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
      level.playSound(null, at.x, at.y + 1.0, at.z, sound, net.minecraft.sounds.SoundSource.HOSTILE, volume, pitch);
   }

   // ---------------------------------------------------------------- the attacks

   /** The knife: as {@link #swing}, and whoever it opens bleeds. */
   private void slice(double reach, float arc, float power) {
      for (ServerPlayer player : this.hunters(reach + 4.0)) {
         if (flat(this.getX(), this.getZ(), player) <= reach + 0.4 && this.off(player) <= arc / 2.0F && Math.abs(player.getY() - this.getY()) < 5.0
            && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
            Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(this) * power, 0.36);
            Wounds.add(player, Wounds.Kind.BLEED, this, 1);
         }
      }
   }

   /** The blade on its way: along the lane, from one hunter to the next, and back to his arm. */
   private void rolling(ServerLevel level) {
      Vec3 from = this.from(), to = this.to(), way = to.subtract(from);
      double far = way.horizontalDistance();
      int n = rolls(far), t = this.age - this.legAt;
      Vec3 was = from.add(way.scale(Math.clamp((t - 1.0) / n, 0.0, 1.0))), now = from.add(way.scale(Math.min(1.0, (double)t / n)));
      this.face(now.x, now.z, 7.0F);
      level.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, now.x, now.y + 0.2, now.z, 6, 0.2, 0.1, 0.2, 0.3);
      if (t % 4 == 0) {
         this.soundAt(level, now, SoundEvents.GRINDSTONE_USE, 2.0F, 1.5F);
      }
      double dx = now.x - was.x, dz = now.z - was.z, l2 = dx * dx + dz * dz;
      for (ServerPlayer player : this.hunters(60.0)) {
         double s = l2 < 1.0E-6 ? 0.0 : Math.clamp(((player.getX() - was.x) * dx + (player.getZ() - was.z) * dz) / l2, 0.0, 1.0), x = was.x + dx * s, z = was.z + dz * s;
         if (Math.hypot(player.getX() - x, player.getZ() - z) < BLADE + 0.2 && player.getY() > now.y - 1.0 && player.getY() < now.y + 2.7 && this.cut.add(player.getId())
            && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(this.leg == 1 ? 1.3F : 1.0F))) {
            Fight.throwBack(player, x - (far < 0.1 ? 0.0 : way.x / far) * 0.7, z - (far < 0.1 ? 0.0 : way.z / far) * 0.7, Fight.blocks(this), 0.4);
         }
      }
      boolean home = this.leg == 3;
      if (!home && t % 3 == 0) {
         lane(level, to, this.after, BLADE, 0xFFC060);
      }
      if (t < n) {
         return;
      }
      if (home) {
         this.sound(SoundEvents.ANVIL_LAND, 1.6F, 1.3F);
         this.done(this.after());
         return;
      }
      // it bites into the rim and turns
      Fx.shards(level, to.x, to.y + 0.6, to.z, 18, 0.4, 0.4, 0xFFC060);
      this.soundAt(level, to, SoundEvents.ANVIL_LAND, 1.6F, 1.5F);
      this.way(to, this.after, (int)level.getGameTime());
      this.leg = this.after.distanceToSqr(this.position()) < 1.0 ? 3 : 2;
      this.after = this.position();
      this.legAt = this.age;
      this.cut.clear();
   }

   /** A burning coal out of the lantern, in an arc, and the floor alight where it lands. */
   private void coal(ServerLevel level, Vec3 at) {
      double y = this.home.getY();
      Vec3 from = this.ahead(2.4).add(0.0, 5.4, 0.0);
      this.coals.add(new Coal(from, new Vec3(at.x, y, at.z), this.tickCount));
      this.mark(at.x, y, at.z, 3.0, COAL, 1.0F, 0xFF9030, () -> {
         level.sendParticles(net.minecraft.core.particles.ParticleTypes.LAVA, at.x, y + 0.3, at.z, 30, 1.6, 0.2, 1.6, 0.0);
         level.playSound(null, at.x, y, at.z, SoundEvents.FIRE_EXTINGUISH, net.minecraft.sounds.SoundSource.HOSTILE, 1.5F, 0.5F);
         this.patch(at.x, y, at.z, 3.0 * WIDER, 130, false);
      });
   }

   private record Coal(Vec3 from, Vec3 to, int at) {
   }

   private static final int COAL = 22;
   private final List<Coal> coals = new ArrayList<>();

   private void coals(ServerLevel level) {
      this.coals.removeIf(c -> this.tickCount - c.at > COAL || this.tickCount < c.at);
      for (Coal c : this.coals) {
         double f = (this.tickCount - c.at) / (double)COAL;
         Vec3 p = c.from.lerp(c.to, f).add(0.0, 20.0 * f * (1.0 - f), 0.0);
         level.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME, p.x, p.y, p.z, 6, 0.15, 0.15, 0.15, 0.01);
         level.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE, p.x, p.y, p.z, 1, 0.1, 0.1, 0.1, 0.0);
      }
   }

   /** The rail comes down, takes him over the hunters' heads and drops him by the one who stood back. */
   private void crossing(ServerLevel level, ServerPlayer target) {
      int t = this.age;
      double floor = this.home.getY();
      if (t == 1) {
         this.start = this.position();
         Vec3 end = this.rim(this.start, this.aim, 19.0);
         if (end.subtract(this.start).horizontalDistance() < 6.0) {
            this.done(6);
            return;
         }
         this.way(this.rim(end, this.start, 19.0), end, 0);
         this.stop = end;
         this.crossing = 0;
         this.sound(SoundEvents.CHAIN_PLACE, 4.0F, 0.4F);
         this.sound(SoundEvents.PISTON_EXTEND, 3.0F, 0.5F);
      }
      Vec3 end = this.to();
      if (this.crossing == 0 || t < 24 + this.crossing) {
         this.face(end.x, end.z, 16.0F);
      }
      if (t == 13) {
         this.sound(SoundEvents.ANVIL_LAND, 2.0F, 0.6F);
      }
      if (t == 16) {
         this.setNoGravity(true);
         this.sound(SoundEvents.CHAIN_BREAK, 3.0F, 0.5F);
      }
      if (t == 20) {
         Vec3 way = end.subtract(this.start);
         double far = way.horizontalDistance(), x = way.x / far, z = way.z / far;
         Vec3 at = target == null ? end : target.position();
         double s = Math.clamp((at.x - this.start.x) * x + (at.z - this.start.z) * z, 5.0, far);
         Vec3 m = this.middle();
         if (Math.hypot(this.start.x + x * s - m.x, this.start.z + z * s - m.z) < 2.4) {
            // not on the table
            s = s + 4.0 <= far ? s + 4.0 : Math.max(1.0, s - 4.0);
         }
         this.stop = new Vec3(this.start.x + x * s, floor, this.start.z + z * s);
         this.crossing = Math.clamp((int)Math.ceil(s / 1.15), 12, 36);
         int lands = 4 + this.crossing + 5;
         this.entityData.set(WHEN, (int)level.getGameTime() + lands);
         this.mark(this.stop.x, floor, this.stop.z, 3.0, lands, 0.0F, 0xFF5040, () -> {
            if (this.act() != RAIL || !this.isAlive()) {
               return; // knocked off it on the way: nothing comes down here
            }
            Fight.burst(this, this.stop.x, floor, this.stop.z, 3.0 * WIDER, this.power(1.6F), Fight.blocks(this));
            this.sound(SoundEvents.ANVIL_LAND, 3.0F, 0.5F);
            this.sound(SoundEvents.GENERIC_EXPLODE.value(), 1.6F, 0.7F);
         });
      }
      int lands = 24 + this.crossing + 5;
      if (t > 16 && (this.crossing == 0 || t <= lands)) {
         double along = this.crossing == 0 ? 0.0 : Math.clamp((t - 24.0) / this.crossing, 0.0, 1.0), up = HANG * Math.clamp((t - 16.0) / 8.0, 0.0, 1.0);
         along = along * along * (3.0 - 2.0 * along);
         if (this.crossing > 0 && t > 24 + this.crossing) {
            double fallen = (t - 24.0 - this.crossing) / 5.0;
            up = HANG * (1.0 - fallen * fallen);
         }
         this.setDeltaMovement(Vec3.ZERO);
         this.setPos(this.start.x + (this.stop.x - this.start.x) * along, floor + up, this.start.z + (this.stop.z - this.start.z) * along);
         if (t > 24 && t % 4 == 0) {
            this.sound(SoundEvents.CHAIN_STEP, 3.0F, 0.6F);
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, this.getX(), floor + RAIL_UP, this.getZ(), 6, 0.2, 0.1, 0.2, 0.2);
         }
      }
      if (this.crossing > 0 && t == lands) {
         this.setNoGravity(false);
      }
      if (this.crossing > 0 && t >= lands + 16) {
         this.done(this.after());
      }
   }

   /** Someone is on the hook: in they come. */
   private void hauling(ServerLevel level) {
      if (!(this.hooked() instanceof ServerPlayer player) || !Fight.fair(player) || player.level() != level || this.age > 24) {
         this.done(this.after());
         return;
      }
      this.face(player.getX(), player.getZ(), 10.0F);
      Vec3 way = this.ahead(3.2).add(0.0, 1.4, 0.0).subtract(player.position());
      if (this.age % 4 == 1) {
         this.sound(SoundEvents.CHAIN_STEP, 3.0F, 0.7F);
      }
      if (way.length() < 3.4 && this.age > 3) {
         if (Holds.seize(this, player, HELD_FOR, 3.2, 2.2, this::hurlAway)) {
            this.act(HOLD);
            this.sound(SoundEvents.CHAIN_PLACE, 3.0F, 0.5F);
         } else {
            // cannot be held now: the knife instead
            this.last = SCALPEL;
            this.act(SCALPEL);
         }
         return;
      }
      player.setDeltaMovement(way.normalize().scale(Math.min(1.5, way.length() * 0.45)).add(0.0, 0.08, 0.0));
      player.hurtMarked = true;
      player.fallDistance = 0.0F;
   }

   /** The end of the hold: at the nearest other hunter, or down into the floor and away. */
   private void hurlAway(ServerPlayer player) {
      if (!this.isAlive() || this.act() != HOLD) {
         return;
      }
      ServerPlayer mate = this.other(player, 20.0);
      if (mate == null) {
         Fight.hurt(player, Fight.area(this), this.power(0.9F));
      }
      Holds.toss(this, player, mate == null ? 12.0 : 15.0, this.power(1.2F));
      this.sound(SoundEvents.TRIDENT_THROW.value(), 3.0F, 0.5F);
      this.act(THROW);
   }

   private int after() {
      return this.dark > 0 ? 6 : this.flag(SECOND) ? 12 : 20;
   }

   @Override
   protected void playing(ServerLevel level, int act) {
      ServerPlayer target = this.nearest();
      int t = this.age;
      if (target != null && (act == SCALPEL && t < 22 || act == SAW && t < 18 || act == NEEDLE && t < 9 || act == LANTERN || act == HOOK && t < 13 || act == ROLL && t < 9)) {
         this.face(target.getX(), target.getZ(), act == SCALPEL ? 9.0F : act == ROLL || act == HOOK ? 13.0F : 6.0F);
         this.aim = target.position();
      }
      switch (act) {
         case WAKE -> {
            if (t == 30) {
               this.sound(SoundEvents.CHAIN_PLACE, 3.0F, 0.5F);
            }
            if (t >= 60) {
               this.done(16);
            }
         }
         case SCALPEL -> {
            if (t == 12 || t == 23) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, 1.3F);
               this.slice(4.6, 130.0F, t == 12 ? 0.7F : 1.0F);
               Vec3 at = this.ahead(2.6);
               Fx.slash(level, at.x, at.y + 1.6, at.z, 3, 0.5, 0xE8F0FF);
            }
            if (t >= 34) {
               this.done(this.after());
            }
         }
         case SAW -> {
            if (t == 2) {
               this.sound(SoundEvents.GRINDSTONE_USE, 3.0F, 0.6F);
            }
            if (t > 4 && t < 26 && t % 3 == 0) {
               Vec3 at = this.ahead(1.6);
               level.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, at.x, at.y + 3.6, at.z, 5, 0.5, 0.3, 0.5, 0.2);
            }
            if (t == 22) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 3.0F, 0.6F);
               this.swing(6.8, 220.0F, 1.5F);
               for (int i = -3; i <= 3; i++) {
                  double a = Math.toRadians(this.getYRot() + i * 30);
                  Fx.slash(level, this.getX() - Math.sin(a) * 4.6, this.getY() + 1.3, this.getZ() + Math.cos(a) * 4.6, 2, 0.3, 0xFFC060);
               }
            }
            if (t >= 40) {
               this.done(this.after());
            }
         }
         case HOOK -> {
            if (t == 4) {
               this.sound(SoundEvents.CHAIN_PLACE, 2.5F, 0.6F);
            }
            if (t >= 5 && t < 20 && t % 3 == 0) {
               lane(level, this.position(), this.ahead(22.0), 1.5, 0xD0D8E0);
            }
            if (t == 20) {
               this.sound(SoundEvents.TRIDENT_THROW.value(), 3.0F, 0.6F);
               double yaw = Math.toRadians(this.getYRot()), fx = -Math.sin(yaw), fz = Math.cos(yaw), first = 99.0;
               ServerPlayer caught = null;
               for (ServerPlayer player : this.hunters(24.0)) {
                  double x = player.getX() - this.getX(), z = player.getZ() - this.getZ(), along = x * fx + z * fz, side = Math.abs(x * fz - z * fx);
                  if (along > 0.0 && along < 22.0 && side < 1.5 && Math.abs(player.getY() - this.getY()) < 3.5 && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.6F))
                     && along < first) {
                     first = along;
                     caught = player;
                  }
               }
               if (caught != null) {
                  this.soundAt(level, caught.position(), SoundEvents.CHAIN_BREAK, 2.0F, 0.6F);
                  this.act(HAUL);
                  this.entityData.set(HOOKED, caught.getId());
                  return;
               }
            }
            if (t >= 34) {
               this.done(this.after());
            }
         }
         case HAUL -> this.hauling(level);
         case HOLD -> {
            if (!(this.hooked() instanceof ServerPlayer held) || Holds.of(this) != held) {
               // a friend broke it
               this.done(this.after() + 8);
               return;
            }
            ServerPlayer mate = this.other(held, 20.0);
            if (mate != null) {
               this.face(mate.getX(), mate.getZ(), 11.0F);
            } else if (this.position().distanceToSqr(this.middle()) > 7.0 * 7.0) {
               // alone: across the floor, not into the channel
               this.face(this.middle().x, this.middle().z, 11.0F);
            }
            if (t == 14) {
               this.sound(SoundEvents.PISTON_CONTRACT, 3.0F, 0.5F);
            }
            if (mate != null && t % 3 == 0) {
               circle(level, mate.getX(), mate.getY() + 0.15, mate.getZ(), 1.8, 0xFF5040, 14);
            }
            if (t > HELD_FOR + 10) {
               this.done(this.after());
            }
         }
         case THROW -> {
            if (t >= 16) {
               this.done(this.after());
            }
         }
         case ROLL -> {
            if (t == 2 || t == 12) {
               this.sound(SoundEvents.GRINDSTONE_USE, 3.0F, t == 2 ? 0.7F : 1.1F);
            }
            if (t == 9) {
               this.way(this.position(), this.rim(this.position(), this.aim, 20.8), 0);
            }
            if (t >= 9 && t < 24 && t % 3 == 0) {
               lane(level, this.from(), this.to(), BLADE, 0xFFC060);
               Vec3 at = this.ahead(1.6);
               level.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, at.x, at.y + 2.6, at.z, 6, 0.5, 0.3, 0.5, 0.2);
            }
            if (t == 24) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 3.0F, 0.5F);
               this.entityData.set(WHEN, (int)level.getGameTime());
               this.leg = 1;
               this.legAt = t;
               // past somebody else on its way back
               ServerPlayer next = this.other(target, 40.0);
               this.after = next == null ? this.position() : this.rim(this.to(), next.position(), 20.8);
            } else if (this.leg > 0) {
               this.rolling(level);
            }
         }
         case RAIL -> this.crossing(level, target);
         case NEEDLE -> {
            if (t == 3) {
               this.sound(SoundEvents.BREWING_STAND_BREW, 3.0F, 0.6F);
            }
            Vec3 at = this.ahead(4.6);
            double wide = 2.4 * WIDER;
            if (t < 21 && t % 3 == 0) {
               circle(level, at.x, at.y + 0.15, at.z, wide, 0xA050FF, 26);
            }
            if (t == 21) {
               // through the tiles, and what is in it goes everywhere
               this.sound(SoundEvents.TRIDENT_HIT, 2.0F, 1.4F);
               Map<ServerPlayer, Float> before = new HashMap<>();
               for (ServerPlayer player : this.hunters(14.0)) {
                  if (flat(at.x, at.z, player) <= wide + 0.3) {
                     before.put(player, player.getHealth() + player.getAbsorptionAmount());
                  }
               }
               Fight.burst(this, at.x, this.getY(), at.z, wide, this.power(1.1F), Fight.blocks(this) * 0.7);
               before.forEach((player, had) -> {
                  if (player.isAlive() && player.getHealth() + player.getAbsorptionAmount() < had) {
                     Wounds.add(player, Wounds.Kind.VENOM, this, 2);
                     player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                  }
               });
               Fx.ring(level, at.x, at.y + 0.2, at.z, 0xA050FF);
               Fx.shards(level, at.x, at.y + 0.8, at.z, 40, wide * 0.4, 0.4, 0xA050FF);
               this.patch(at.x, this.home.getY(), at.z, 2.0 * WIDER, 100, true);
            }
            if (t >= 38) {
               this.done(this.after());
            }
         }
         case LANTERN -> {
            if (t == 3) {
               this.sound(SoundEvents.FIRECHARGE_USE, 2.0F, 0.5F);
            }
            if (t == 12) {
               // one coal for everybody
               List<Vec3> lit = new ArrayList<>();
               lit.add(this.aim);
               for (ServerPlayer player : this.hunters(45.0)) {
                  if (lit.stream().allMatch(at -> flat(at.x, at.z, player) > 4.0)) {
                     lit.add(player.position());
                  }
               }
               for (Vec3 at : lit) {
                  this.coal(level, at);
               }
            }
            if (t >= 36) {
               this.done(this.after());
            }
         }
         case STITCH -> {
            this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
            if (t % 14 == 0) {
               this.sound(SoundEvents.SHEEP_SHEAR, 2.0F, 0.6F);
               Fx.glyphs(level, this.getX(), this.getY() + 3.0, this.getZ(), 6, 0.8, 0.03, 0xE0B060);
            }
            if (t >= 150) {
               for (int i = 0; i < 4; i++) {
                  if (this.flag(i)) {
                     this.flag(i, false);
                     this.worn[i] = 0.0F;
                     break;
                  }
               }
               this.heal(this.getMaxHealth() * 0.06F);
               this.say("boss.solo_leveling.surgeon.stitched");
               this.lampNext = 40;
               this.done(10);
            }
         }
         case DARK -> {
            if (t == 1) {
               this.say("boss.solo_leveling.surgeon.lamp");
               HallProp hall = HallProp.near(level, HallProp.THEATRE, this.home, 4.0);
               if (hall != null) {
                  // the lamp swings
                  hall.state(hall.state() ^ 2);
               }
            }
            if (t % 12 == 0) {
               this.sound(SoundEvents.CHAIN_STEP, 4.0F, 0.4F);
            }
            if (t == 44) {
               this.flag(LAMP_OUT, true);
               this.dark = 170;
               this.sound(SoundEvents.COPPER_BULB_TURN_OFF, 4.0F, 0.4F);
               this.sound(SoundEvents.WARDEN_NEARBY_CLOSER, 2.0F, 0.6F);
               this.done(8);
            }
         }
         default -> this.done(10);
      }
   }
}
