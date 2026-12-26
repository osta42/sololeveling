package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Madam Nine, the Mask Broker: the Lord of gate b2 (docs/gates/b2-lantern-night.md, section 8). Eight masks hang behind
 * her, two of each of four kinds, and each kind is a way of fighting. A parry, or enough blows in the opening after it,
 * cracks the mask she has just worn; four cracks break it, and with both of a kind broken she can never fight so again.
 */
public final class GateB2Nine extends GateLord {
   public static final int PARASOL = FIRST, WHITE = FIRST + 1, RED = FIRST + 2, GOLD = FIRST + 3, BLACK = FIRST + 4, TENTH = FIRST + 5, TANGLED = FIRST + 6, OPEN = FIRST + 7, BROKE = FIRST + 8, LEAVES = FIRST + 9,
      GONE = FIRST + 10, ARRIVES = FIRST + 11;
   /** She plays the attack going on with its second part; the first blow of the parasol was parried; the parasol is thrown away. */
   public static final int FULL = 0, STOPPED = 1, BARE = 2;
   /** From this flag, two bits: how she stands open. */
   private static final int HOW = 3;
   public static final int LEANS = 0, SLIPPED = 1, LIES = 2, STUCK = 3;
   /** What she wears besides masks 1 to 8: nothing, the blank one, and from SMOKE the grey memory of a kind. */
   public static final int NONE = 0, BLANK = 9, SMOKE = 10;
   /** The kinds of mask. */
   public static final int HOSTESS = 0, DRUNKARD = 1, LANDLORD = 2, THIEF = 3;
   private static final int BROKEN = 4, NOBODY = -1, HERSELF = 4, TENTHS = 5;
   private static final float[] CLACK = {1.4F, 1.1F, 0.7F, 0.5F};
   /** Eight times three bits of cracks, then four bits for what she wears. */
   private static final EntityDataAccessor<Long> MASKS = SynchedEntityData.defineId(GateB2Nine.class, EntityDataSerializers.LONG);

   private record Plate(FloorProp prop, Vec3 from, double dx, double dz, int born, Set<UUID> struck) {
   }

   private final List<Plate> plates = new ArrayList<>();
   private final Set<UUID> struck = new HashSet<>();
   private int last = NOBODY, open, cracksNow, nextTenth = 300, alone, dash, spent, twice, still, stall = -1;
   private float taken, lane, worth = 1.0F;
   private boolean parriedNow, struckOut;
   private int lastBroken = NOBODY;
   private double x0, y0, z0, x1, y1, z1, dashX, dashZ;
   private int fall;
   private final java.util.Map<UUID, double[]> stood = new java.util.HashMap<>();
   private UUID archer;
   private int archerAt;

   public GateB2Nine(EntityType<? extends GateB2Nine> type, Level level) {
      super(type, level, BossEvent.BossBarColor.RED);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(MASKS, 0L);
   }

   @Override
   public String shape() {
      return "nine";
   }

   // ---------------------------------------------------------------- the masks

   /** Cracks in this mask, 0 to 3; 4 is broken. */
   public int cracks(int mask) {
      return (int)(this.entityData.get(MASKS) >> mask * 3 & 7);
   }

   private void cracks(int mask, int cracks) {
      long all = this.entityData.get(MASKS);
      this.entityData.set(MASKS, all & ~(7L << mask * 3) | (long)cracks << mask * 3);
   }

   public boolean whole(int mask) {
      return this.cracks(mask) < BROKEN;
   }

   /** What is before her face or, in an opening, before her chest: 0 none, 1 to 8 a mask, then {@link #BLANK} and {@link #SMOKE}. */
   public int worn() {
      return (int)(this.entityData.get(MASKS) >> 24 & 15);
   }

   private void worn(int what) {
      this.entityData.set(MASKS, this.entityData.get(MASKS) & ~(15L << 24) | (long)what << 24);
   }

   public int how() {
      return (this.flag(HOW) ? 1 : 0) + (this.flag(HOW + 1) ? 2 : 0);
   }

   private boolean awake(int mask) {
      return mask < 4 || this.phase() > 1;
   }

   private int left() {
      int n = 0;
      for (int i = 0; i < 8; i++) {
         n += this.whole(i) ? 1 : 0;
      }
      return n;
   }

   /** The mask she would take for this kind, or -1 if both are broken or still asleep. */
   private int mask(int kind) {
      return this.whole(kind) ? kind : this.whole(kind + 4) && this.awake(kind + 4) ? kind + 4 : NOBODY;
   }

   /** Whether this mask may break now: never the last she has, nor the last that is awake before the turn. */
   private boolean mayBreak(int mask) {
      if (this.act() == TURN || !this.isAlive()) {
         return false;
      }
      int awake = 0;
      for (int i = 0; i < 8; i++) {
         awake += this.whole(i) && this.awake(i) ? 1 : 0;
      }
      return this.whole(mask) && awake > 1;
   }

   /** One more crack in what she wears. True if it broke. */
   private boolean crack() {
      int mask = this.worn() - 1;
      if (mask < 0 || mask >= 8 || !this.whole(mask) || this.cracksNow >= 2) {
         return false;
      }
      this.cracksNow++;
      int cracks = this.cracks(mask) + 1;
      if (cracks >= BROKEN && !this.mayBreak(mask)) {
         return false;
      }
      this.cracks(mask, cracks);
      ServerLevel level = (ServerLevel)this.level();
      Vec3 at = this.ahead(0.8);
      Fx.shards(level, at.x, at.y + (this.act() == OPEN ? 3.4 : 4.4), at.z, 10, 0.2, 0.3, 0xFFF0E0);
      this.sound(SoundEvents.DECORATED_POT_HIT, 1.8F, 0.8F + 0.2F * cracks);
      if (cracks < BROKEN) {
         return false;
      }
      this.shatter(mask);
      return true;
   }

   private void shatter(int mask) {
      ServerLevel level = (ServerLevel)this.level();
      this.lastBroken = mask;
      this.cracks(mask, BROKEN);
      this.worn(NONE);
      Fx.shards(level, this.getX(), this.getY() + 4.2, this.getZ(), 50, 0.6, 0.6, new int[] {0xF4EFE8, 0xB01C28, 0xF0C050, 0x302838}[mask % 4]);
      Fx.ring(level, this.getX(), this.getY() + 3.6, this.getZ(), 0xFFE8D0);
      this.sound(SoundEvents.DECORATED_POT_SHATTER, 3.0F, 0.7F);
      this.sound(SoundEvents.GLASS_BREAK, 2.0F, 0.6F);
      if (this.stage != null && this.kindGone(mask % 4)) {
         this.stage.say("mask." + (mask % 4 + 1));
      }
      ServerPlayer hunter = this.nearest();
      if (hunter != null) {
         Vec3 away = this.position().subtract(hunter.position()).multiply(1, 0, 1).normalize();
         this.dash(away.x * 3.0, away.z * 3.0);
      }
      this.act(BROKE);
   }

   private boolean kindGone(int kind) {
      return !this.whole(kind) && !this.whole(kind + 4);
   }

   /** This mask was taken from her before she could use it (the mender's bench). */
   void lose(int mask) {
      if (this.whole(mask) && this.left() > 1) {
         this.cracks(mask, BROKEN);
      }
   }

   // ---------------------------------------------------------------- where she may be

   private GateStage gate() {
      return this.stage instanceof GateStage gate ? gate : null;
   }

   /** She keeps to the court and the terrace, but in a hunt's first half and in a hold she goes everywhere. */
   private boolean free() {
      GateStage gate = this.gate();
      return gate != null && (gate.clear == GateRoll.Clear.HOLD || this.roams());
   }

   private boolean roams() {
      GateStage gate = this.gate();
      return gate != null && gate.clear == GateRoll.Clear.HUNT && this.phase() == 1;
   }

   private boolean court() {
      GateStage gate = this.gate();
      return gate != null && gate.z(this.getZ()) < -28 && gate.y(this.getY()) > 12;
   }

   @Override
   protected int turns() {
      return 70;
   }

   @Override
   protected boolean untouched(DamageSource source) {
      int act = this.act();
      return act == GONE || act == BLACK && this.age > 10 && this.age <= 20 || super.untouched(source);
   }

   @Override
   protected boolean canReel() {
      int act = this.act();
      return super.canReel() && act != GONE && act != LEAVES && act != ARRIVES && !(act == BLACK && this.age > 10 && this.age < 38) && act != BROKE && act != OPEN && act != TANGLED;
   }

   private void glide(double dx, double dy, double dz) {
      this.setDeltaMovement(Vec3.ZERO);
      this.move(MoverType.SELF, new Vec3(dx, dy, dz));
      this.hasImpulse = true;
   }

   private void dash(double x, double z) {
      this.dashX = x / 6.0;
      this.dashZ = z / 6.0;
      this.dash = 6;
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.nextTenth > 0) {
         this.nextTenth--;
      }
      if (this.archerAt > 0 && --this.archerAt == 0) {
         this.archer = null;
      }
      if (this.dash > 0) {
         this.dash--;
         this.glide(this.dashX, 0.0, this.dashZ);
      }
      boolean air = this.act() == GOLD && this.age > 8 && this.age <= 28;
      if (this.isNoGravity() != air) {
         this.setNoGravity(air);
      }
      this.fly(level);
      if (this.tickCount % 10 == 0) {
         // how long each hunter has stood in one place
         for (ServerPlayer player : this.hunters(60.0)) {
            double[] was = this.stood.get(player.getUUID());
            if (was == null || Math.hypot(was[0] - player.getX(), was[1] - player.getZ()) > 2.5) {
               this.stood.put(player.getUUID(), new double[] {player.getX(), player.getZ(), this.tickCount});
            }
         }
      }
      if (this.act() != SLEEP && this.tickCount % 7 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.002) {
         this.playSound(SoundEvents.BRUSH_GENERIC, 0.5F, 0.6F + this.random.nextFloat() * 0.2F);
      }
   }

   private void fly(ServerLevel level) {
      for (Iterator<Plate> it = this.plates.iterator(); it.hasNext();) {
         Plate plate = it.next();
         int t = this.tickCount - plate.born;
         if (t > 20 || plate.prop.isRemoved()) {
            plate.prop.discard();
            it.remove();
            continue;
         }
         double x = plate.from.x + plate.dx * 1.1 * t, z = plate.from.z + plate.dz * 1.1 * t;
         BlockPos at = BlockPos.containing(x, plate.from.y, z);
         if (!level.getBlockState(at).getCollisionShape(level, at).isEmpty()) {
            this.burst(level, plate, x, z);
            it.remove();
            continue;
         }
         for (ServerPlayer player : this.hunters(30.0)) {
            if (plate.struck.contains(player.getUUID()) || Math.hypot(player.getX() - x, player.getZ() - z) > 0.95 || player.getY() > plate.from.y + 0.4 || player.getY() + player.getBbHeight() < plate.from.y - 0.3) {
               continue;
            }
            plate.struck.add(player.getUUID());
            this.parriedNow = false;
            if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.5F * this.worth))) {
               Fight.throwBack(player, player.getX() - plate.dx, player.getZ() - plate.dz, 2.5, 0.25);
            }
            this.burst(level, plate, x, z);
            it.remove();
            break;
         }
      }
   }

   private void burst(ServerLevel level, Plate plate, double x, double z) {
      plate.prop.discard();
      Fx.shards(level, x, plate.from.y, z, 8, 0.15, 0.25, 0xF4EFE8);
      level.playSound(null, x, plate.from.y, z, SoundEvents.DECORATED_POT_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 0.8F, 1.7F);
   }

   /** The Great Mask has breathed out: no fire in the court, and no plate in the air. */
   void blownOut() {
      if (this.act() != GOLD && this.act() != TENTH) {
         this.clearFloor();
      }
      for (Plate plate : this.plates) {
         plate.prop.discard();
      }
      this.plates.clear();
   }

   // ---------------------------------------------------------------- what is done to her

   @Override
   public boolean hurt(DamageSource source, float amount) {
      float before = this.getHealth();
      boolean hit = super.hurt(source, amount);
      if (hit && !this.level().isClientSide && this.isAlive() && source.getEntity() instanceof ServerPlayer hunter) {
         if (hunter.distanceToSqr(this) > 10.0 * 10.0) {
            this.archer = hunter.getUUID();
            this.archerAt = 100;
         }
         int act = this.act();
         if (act == BLACK && this.age > 20 && this.age < 38) {
            // whoever finds her before she strikes drives her out
            this.struckOut = true;
         } else if (act == LEAVES && this.age > 6) {
            this.opens(LEANS, 40);
         } else if (act == OPEN || act == TANGLED) {
            float was = this.taken;
            this.taken += Math.max(0.0F, before - this.getHealth());
            float need = this.getMaxHealth() * 0.015F;
            if (was < need && this.taken >= need) {
               this.crack();
            }
         }
      }
      return hit;
   }

   @Override
   protected void parried(ServerPlayer player) {
      this.parriedNow = true;
      ServerLevel level = (ServerLevel)this.level();
      switch (this.act()) {
         case PARASOL -> {
            this.flag(STOPPED, true);
            this.opens(LEANS, 45);
         }
         case WHITE -> {
            // the plate flies back at her
            Vec3 from = player.getEyePosition(), to = this.position().add(0, 3.6, 0);
            for (int i = 0; i <= 14; i++) {
               Vec3 p = from.lerp(to, i / 14.0);
               level.sendParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0.02);
            }
            this.crack();
         }
         case RED -> {
            if (!this.crack()) {
               this.opens(LIES, 50);
            }
         }
         case BLACK -> {
            if (!this.crack()) {
               this.opens(SLIPPED, 60);
            }
         }
         case TENTH -> this.opens(LEANS, 60);
         default -> {
            // a plate that was still in the air when her attack had ended
            if (this.act() == OPEN) {
               this.crack();
            }
         }
      }
   }

   /** Caught in the wire of a string of lanterns. */
   void tangled(int ticks) {
      int act = this.act();
      if (act == TURN || act == WAKE || act == SLEEP || act == GONE || act == LEAVES || act == BROKE || !this.isAlive()) {
         return;
      }
      Holds.drop(this);
      this.clearFloor();
      this.open = ticks;
      this.taken = 0.0F;
      this.flags(SLIPPED);
      this.act(TANGLED);
   }

   /** In the second half she sees the wire coming, unless she is busy. */
   void sees(double line) {
      GateStage gate = this.gate();
      if (gate != null && this.phase() > 1 && this.act() == REST) {
         double z = gate.z(this.getZ()), way = z >= line ? 1 : -1;
         if (Math.abs(z - line) < 3.0) {
            this.dash(0.0, way * (3.6 - Math.abs(z - line)) + way * 0.6);
         }
      }
   }

   /** In a hunt: struck through the great mask of the stall she was about to step out of. */
   void thrownOut(int stall) {
      if (this.act() == GONE && this.stall == stall && this.age >= 40) {
         this.arrive(true);
      }
   }

   /** The stall she is about to come out of, or -1. */
   int coming() {
      return this.act() == GONE && this.age >= 40 ? this.stall : -1;
   }

   private void flags(int how) {
      this.flag(HOW, (how & 1) != 0);
      this.flag(HOW + 1, (how & 2) != 0);
   }

   /** Her attack is over and she stands open. */
   private void opens(int how, int ticks) {
      this.flags(how);
      this.open = ticks;
      this.taken = 0.0F;
      this.flag(FULL, false);
      this.act(OPEN);
   }

   // ---------------------------------------------------------------- choosing

   private boolean has(int kind) {
      return this.mask(kind) != NOBODY || this.phase() > 2;
   }

   private void begins(int kind, int act) {
      int mask = this.mask(kind);
      this.worth = 1.0F;
      this.cracksNow = 0;
      this.parriedNow = false;
      this.struckOut = false;
      this.fall = 0;
      this.struck.clear();
      this.flag(STOPPED, false);
      if (mask != NOBODY) {
         this.worn(mask + 1);
         this.flag(FULL, this.phase() > 2 || this.phase() > 1 && this.whole(kind) && this.whole(kind + 4));
      } else {
         this.worn(SMOKE + kind);
         this.worth = 0.7F;
         this.flag(FULL, false);
      }
      this.sound(SoundEvents.ARMOR_EQUIP_GENERIC.value(), 1.6F, 0.8F);
      this.sound(SoundEvents.WOODEN_BUTTON_CLICK_ON, 2.4F, CLACK[kind]);
      this.last = kind;
      this.spent++;
      this.act(act);
   }

   private ServerPlayer longest(double reach) {
      ServerPlayer best = null;
      double at = 0;
      for (ServerPlayer player : this.hunters(reach)) {
         double[] was = this.stood.get(player.getUUID());
         double t = was == null ? 0 : this.tickCount - was[2];
         if (best == null || t > at) {
            best = player;
            at = t;
         }
      }
      return best;
   }

   private boolean byLamp(ServerPlayer player) {
      GateStage gate = this.gate();
      if (gate == null || gate.clear != GateRoll.Clear.HOLD) {
         return false;
      }
      int[] lamp = GateB2Street.lamp(gate.arrangement);
      return Math.hypot(gate.x(player.getX()) - lamp[0], gate.z(player.getZ()) - lamp[2]) < 8.0;
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      GateStage gate = this.gate();
      if (gate == null) {
         return;
      }
      if (this.worn() != NONE) {
         this.worn(NONE);
      }
      for (ServerPlayer player : this.hunters(40.0)) {
         if (Holds.held(player)) {
            this.getNavigation().stop();
            return;
         }
      }
      this.alone = this.hunters(this.roams() ? 24.0 : 30.0).isEmpty() ? this.alone + 1 : 0;
      if (this.roams()) {
         if (this.alone > 200 || this.spent >= 3 && this.gap <= 0) {
            this.spent = 0;
            this.alone = 0;
            this.act(LEAVES);
            return;
         }
      } else if (!this.free() && this.alone > 200) {
         Vec3 home = gate.world(0, 14, -52);
         if (this.position().distanceToSqr(home) > 9.0) {
            if (this.tickCount % 20 == 0) {
               this.getNavigation().moveTo(home.x, home.y, home.z, 1.0);
            }
         } else {
            this.getNavigation().stop();
         }
         return;
      }
      if (this.gap <= 0 && distance < 34.0 && this.choose(hunter, distance)) {
         return;
      }
      // she glides nearer, but never far down the hill
      boolean south = !this.free() && gate.z(this.getZ()) > -9.0 && hunter.getZ() > this.getZ();
      if (south) {
         this.getNavigation().stop();
         this.face(hunter.getX(), hunter.getZ(), 10.0F);
      } else {
         this.stalk(hunter, this.gap > 10 ? 5.5 : 3.8, 1.0);
      }
   }

   private boolean choose(ServerPlayer hunter, double distance) {
      if (!this.hasLineOfSight(hunter) && distance > 6.0) {
         return false;
      }
      double high = Math.abs(hunter.getY() - this.getY());
      if (this.phase() > 1 && this.nextTenth <= 0 && this.last != TENTHS) {
         ServerPlayer far = null;
         for (ServerPlayer player : this.hunters(12.0)) {
            if (Holds.can(player) && Math.abs(player.getY() - this.getY()) < 1.5 && this.hasLineOfSight(player) && (far == null || player.distanceToSqr(this) > far.distanceToSqr(this))) {
               far = player;
            }
         }
         if (far != null) {
            this.prey(far);
            this.nextTenth = 500 + this.random.nextInt(200);
            this.last = TENTHS;
            this.spent++;
            this.cracksNow = 2;
            this.parriedNow = false;
            this.struck.clear();
            this.worth = 1.0F;
            this.worn(BLANK);
            this.flag(FULL, false);
            this.sound(SoundEvents.WOODEN_BUTTON_CLICK_ON, 2.4F, 0.4F);
            this.act(TENTH);
            return true;
         }
      }
      int[] weight = new int[5];
      weight[HERSELF] = !this.flag(BARE) && distance < 4.5 ? 5 : 0;
      weight[HOSTESS] = distance > 14.0 ? 9 : distance > 7.0 ? 5 : distance > 3.0 ? 1 : 0;
      weight[DRUNKARD] = distance > 5.0 && distance < 10.0 ? 5 : distance <= 5.0 ? 2 : 0;
      ServerPlayer still = this.longest(18.0);
      double[] stood = still == null ? null : this.stood.get(still.getUUID());
      weight[LANDLORD] = still == null || this.byLamp(still) || high > 1.5 ? 0 : stood != null && this.tickCount - stood[2] > 60 ? 7 : 2;
      weight[THIEF] = this.archer != null ? 7 : hunter.isOnFire() ? 5 : distance < 16.0 ? 2 : 0;
      int all = 0;
      for (int kind = 0; kind < 5; kind++) {
         if (kind == this.last || kind < 4 && !this.has(kind)) {
            weight[kind] = 0;
         }
         all += weight[kind];
      }
      if (all == 0) {
         return false;
      }
      int pick = this.random.nextInt(all), kind = 0;
      while (pick >= weight[kind]) {
         pick -= weight[kind++];
      }
      if (kind == HERSELF) {
         this.last = HERSELF;
         this.spent++;
         this.cracksNow = 2;
         this.worth = 1.0F;
         this.parriedNow = false;
         this.flag(STOPPED, false);
         this.act(PARASOL);
         return true;
      }
      if (kind == LANDLORD) {
         this.prey(still);
      } else if (kind == THIEF && this.archer != null) {
         for (ServerPlayer player : this.hunters(40.0)) {
            if (player.getUUID().equals(this.archer)) {
               this.prey(player);
            }
         }
         this.archer = null;
      }
      this.begins(kind, WHITE + kind);
      return true;
   }

   /** The rest after an opening. With her face gone she plays two attacks together and then stands open. */
   private void rest() {
      this.worn(NONE);
      this.done(this.phase() > 1 ? 20 : 24);
   }

   /** An attack has run its whole length. */
   private void over(int how, int ticks) {
      if (this.phase() > 2) {
         this.twice++;
         if (this.twice % 2 == 1) {
            this.worn(NONE);
            this.done(2);
            return;
         }
         ticks = 70;
      }
      this.opens(how, ticks);
   }

   // ---------------------------------------------------------------- the attacks

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      if (hunter == null && act != OPEN && act != BROKE && act != TANGLED && act != GONE && act != LEAVES && act != ARRIVES) {
         this.rest();
         return;
      }
      switch (act) {
         case PARASOL -> this.parasol(level, hunter);
         case WHITE -> this.courses(level, hunter);
         case RED -> this.reels(level, hunter);
         case GOLD -> this.rent(level, hunter);
         case BLACK -> this.nobody(level, hunter);
         case TENTH -> this.tenth(level, hunter);
         case OPEN, TANGLED -> {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.3, 1.0, 0.3));
            if (act == TANGLED && this.age == 1) {
               this.sound(SoundEvents.CHAIN_FALL, 2.0F, 0.7F);
            }
            if (this.age >= this.open) {
               this.rest();
            }
         }
         case BROKE -> {
            if (this.age >= 40) {
               this.rest();
            }
         }
         case LEAVES -> {
            if (this.age == 1) {
               this.sound(SoundEvents.ARMOR_EQUIP_ELYTRA.value(), 2.0F, 0.6F);
            }
            if (this.age % 5 == 0) {
               level.sendParticles(ParticleTypes.SMALL_FLAME, this.getX(), this.getY() + 2.0, this.getZ(), 6, 0.7, 1.4, 0.7, 0.01);
            }
            if (this.age >= 30) {
               this.clearFloor();
               this.stall = -1;
               this.act(GONE);
            }
         }
         case GONE -> {
            this.setDeltaMovement(Vec3.ZERO);
            if (this.age == 40) {
               this.stall = this.pick(hunter);
            }
            if (this.age >= 80) {
               this.arrive(false);
            }
         }
         default -> {
            if (this.age >= 20) {
               this.rest();
            }
         }
      }
   }

   private void parasol(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.BAMBOO_WOOD_TRAPDOOR_CLOSE, 2.2F, 1.2F);
      }
      if (this.age < 16) {
         this.face(hunter.getX(), hunter.getZ(), 9.0F);
      }
      if (this.age < 40 && this.age % 4 == 1) {
         GateB2Crowd.fan(level, this.getX(), this.getY(), this.getZ(), this.getYRot(), 5.4, 200, GateB2Crowd.WARN);
      }
      if (this.age == 20 || this.age == 40) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, this.age == 20 ? 0.7F : 0.9F);
         this.swing(5.0, 200.0F, this.age == 20 ? 1.0F : 0.7F);
      }
      if (this.age >= 46 && this.act() == PARASOL) {
         this.over(LEANS, 30);
      }
   }

   private void courses(ServerLevel level, ServerPlayer hunter) {
      if (this.age < 14) {
         this.face(hunter.getX(), hunter.getZ(), 12.0F);
      }
      if (this.age == 14) {
         this.lane = this.getYRot();
         this.sound(SoundEvents.DECORATED_POT_INSERT, 2.0F, 1.5F);
      }
      if (this.age == 1) {
         this.lane = this.getYRot();
      }
      boolean second = this.flag(FULL) && this.age > 22;
      if (this.age >= 10 && this.age < (this.flag(FULL) ? 38 : 22) && this.age % 4 == 0) {
         float yaw = this.age < 14 ? this.getYRot() : this.lane;
         for (int i = 0; i < (second ? 4 : 5); i++) {
            GateB2Crowd.strip(level, this.getX(), this.getY(), this.getZ(), yaw + (i - (second ? 1.5F : 2.0F)) * 11.0F, 2.5, 14.0, 1.2, GateB2Crowd.WARN);
         }
      }
      if (this.age == 22 || this.age == 38 && this.flag(FULL)) {
         Set<UUID> once = new HashSet<>();
         int n = this.age == 22 ? 5 : 4;
         this.sound(SoundEvents.WITCH_THROW, 1.8F, 1.3F);
         GateStage gate = this.gate();
         for (int i = 0; i < n && gate != null; i++) {
            float yaw = this.lane + (i - (n - 1) / 2.0F) * 11.0F;
            double a = Math.toRadians(yaw), dx = -Math.sin(a), dz = Math.cos(a);
            Vec3 from = new Vec3(this.getX() + dx * 1.2, this.getY() + 1.1, this.getZ() + dz * 1.2);
            FloorProp prop = gate.prop("plate", gate.x(from.x), gate.y(from.y), gate.z(from.z), yaw, 1).passing(24);
            this.plates.add(new Plate(prop, from, dx, dz, this.tickCount, once));
         }
      }
      if (this.age >= (this.flag(FULL) ? 54 : 38)) {
         this.over(SLIPPED, 35);
      }
   }

   private void reels(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 6) {
         this.sound(SoundEvents.GENERIC_DRINK, 1.6F, 0.6F);
      }
      // when each fall begins: the first after the long pull at the gourd
      int begin = this.fall == 0 ? 20 : this.fall == 1 ? 39 : 58, t = this.age - begin;
      if (t < -5) {
         this.face(hunter.getX(), hunter.getZ(), 18.0F);
         this.lane = this.getYRot();
      }
      if (t < 0 && t > -14 && this.age % 3 == 0) {
         GateB2Crowd.strip(level, this.getX(), this.getY(), this.getZ(), t < -5 ? this.getYRot() : this.lane, 0.5, 7.0, 2.6, GateB2Crowd.WARN);
      }
      if (t == 0) {
         this.x0 = this.getX();
         this.y0 = this.getY();
         this.z0 = this.getZ();
         this.struck.clear();
         this.sound(SoundEvents.PHANTOM_FLAP, 1.6F, 0.8F);
      }
      if (t >= 0 && t < 5) {
         double a = Math.toRadians(this.lane), dx = -Math.sin(a), dz = Math.cos(a);
         this.glide(dx * 1.3, -0.1, dz * 1.3);
         float share = (this.fall == 2 ? 1.3F : 0.9F) * this.worth;
         for (ServerPlayer player : this.hunters(6.0)) {
            double[] at = GateB2Crowd.along(this.getX(), this.getZ(), this.lane, player.getX(), player.getZ());
            if (!this.struck.contains(player.getUUID()) && at[0] > -1.6 && at[0] < 1.8 && at[1] < 1.5 && Math.abs(player.getY() - this.getY()) < 2.5) {
               this.struck.add(player.getUUID());
               this.parriedNow = false;
               if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(share))) {
                  Fight.throwBack(player, this.x0, this.z0, 4.0, 0.36);
                  if (this.fall == 2 && this.flag(FULL)) {
                     Wounds.add(player, Wounds.Kind.BURN, this, 1);
                  }
               } else if (this.act() != RED) {
                  return;
               }
            }
         }
      }
      if (t == 5) {
         this.sound(SoundEvents.WOOL_FALL, 2.0F, 0.5F);
         if (this.flag(FULL)) {
            Vec3 a = new Vec3(this.x0, this.y0, this.z0);
            for (int i = 0; i < 4; i++) {
               Vec3 p = a.lerp(this.position(), (i + 0.5) / 4.0);
               this.patch(p.x, p.y, p.z, 1.3, 80, false);
            }
            this.sound(SoundEvents.FIRECHARGE_USE, 1.2F, 0.7F);
         }
         if (++this.fall > 2) {
            this.over(LIES, 50);
         }
      }
   }

   private void rent(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.BELL_BLOCK, 2.0F, 0.5F);
         this.x0 = this.getX();
         this.y0 = this.getY();
         this.z0 = this.getZ();
         this.x1 = hunter.getX();
         this.y1 = hunter.getY();
         this.z1 = hunter.getZ();
         this.rents(this.x1, this.y1, this.z1);
         if (this.gate() != null && this.gate().party >= 3) {
            for (ServerPlayer other : this.hunters(18.0)) {
               if (other != hunter && !this.byLamp(other) && other.distanceToSqr(hunter) > 25.0) {
                  this.rents(other.getX(), other.getY(), other.getZ());
                  break;
               }
            }
         }
      }
      if (this.age < 24) {
         this.face(this.x1, this.z1, 16.0F);
      }
      if (this.age > 8 && this.age <= 20) {
         this.glide(0.0, 0.25, 0.0);
      } else if (this.age > 20 && this.age <= 28) {
         double left = 29 - this.age;
         this.glide((this.x1 - this.getX()) / left, this.age < 24 ? 0.1 : (this.y1 - this.getY()) / left, (this.z1 - this.getZ()) / left);
      }
      if (this.age == 29) {
         this.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 2.2F, 0.7F);
         this.sound(SoundEvents.CHAIN_FALL, 2.0F, 1.4F);
         this.x1 = this.getX();
         this.z1 = this.getZ();
         this.y1 = this.getY();
      }
      boolean full = this.flag(FULL);
      if (this.age >= 29 && this.age < 41 && this.age % 4 == 1) {
         this.rays(level, 0.0F);
      }
      if (full && this.age >= 45 && this.age < 61 && this.age % 4 == 1) {
         this.rays(level, 22.5F);
      }
      if (this.age == 41 || this.age == 61 && full) {
         float off = this.age == 41 ? 0.0F : 22.5F;
         this.sound(SoundEvents.CHAIN_BREAK, 2.0F, 1.6F);
         for (int k = 0; k < 8; k++) {
            double a = Math.toRadians(off + k * 45.0);
            for (double d = 1.5; d <= 10.0; d += 0.9) {
               level.sendParticles(ParticleTypes.WAX_ON, this.x1 - Math.sin(a) * d, this.y1 + 0.3, this.z1 + Math.cos(a) * d, 3, 0.25, 0.25, 0.25, 0.3);
            }
         }
         for (ServerPlayer player : this.hunters(16.0)) {
            for (int k = 0; k < 8; k++) {
               double[] at = GateB2Crowd.along(this.x1, this.z1, off + k * 45.0F, player.getX(), player.getZ());
               if (at[0] > 1.0 && at[0] < 10.3 && at[1] < 0.95 && Math.abs(player.getY() - this.y1) < 1.6) {
                  if (this.burnt(player, 0.7F * this.worth)) {
                     Fight.throwBack(player, this.x1, this.z1, 3.0, 0.3);
                  }
                  break;
               }
            }
         }
      }
      if (this.age >= (full ? 66 : 46)) {
         this.over(STUCK, 55);
      }
   }

   private void rents(double x, double y, double z) {
      float worth = this.worth;
      this.mark(x, y, z, 3.2, 28, 0.0F, GateB2Crowd.WARN, () -> {
         for (ServerPlayer player : this.hunters(60.0)) {
            if (Math.hypot(player.getX() - x, player.getZ() - z) < 2.2 && Math.abs(player.getY() - y) < 2.0) {
               Wounds.add(player, Wounds.Kind.DENT, this, 1);
            }
         }
         Fight.burst(this, x, y, z, 3.2 * WIDER, this.power(1.6F * worth), Fight.blocks(this));
      });
   }

   private void rays(ServerLevel level, float off) {
      for (int k = 0; k < 8; k++) {
         GateB2Crowd.strip(level, this.x1, this.y1, this.z1, off + k * 45.0F, 1.5, 10.0, 1.4, GateB2Crowd.WARN);
      }
   }

   private void nobody(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.ILLUSIONER_PREPARE_MIRROR, 1.4F, 0.6F);
         GateB2.dim(this.gate(), true);
      }
      if (this.age <= 20 && this.age % 4 == 0) {
         level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 2.6, this.getZ(), 10, 0.5, 1.2, 0.5, 0.01);
      }
      if (this.age == 20) {
         this.step(level, hunter);
         return;
      }
      if (this.age > 20 && this.age < 38) {
         this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
         this.face(hunter.getX(), hunter.getZ(), 12.0F);
         if (this.age % 4 == 1) {
            GateB2Crowd.fan(level, this.getX(), this.getY(), this.getZ(), this.getYRot(), 3.7, 80, GateB2Crowd.WARN);
         }
         if (this.struckOut) {
            GateB2.dim(this.gate(), false);
            if (!this.crack()) {
               this.opens(SLIPPED, 60);
            }
            return;
         }
      }
      if (this.age == 37) {
         GateB2.dim(this.gate(), false);
      }
      if (this.age == 38 || this.age == 48) {
         if (this.age == 38) {
            Vec3 way = hunter.position().subtract(this.position()).multiply(1, 0, 1);
            double far = Math.clamp(way.length() - 2.2, 0.0, 1.8);
            if (way.lengthSqr() > 0.01) {
               way = way.normalize().scale(far);
               this.glide(way.x, 0.0, way.z);
            }
         } else {
            this.face(hunter.getX(), hunter.getZ(), 30.0F);
         }
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, this.age == 38 ? 1.5F : 1.2F);
         GateB2Crowd.fan(level, this.getX(), this.getY(), this.getZ(), this.getYRot(), 3.7, 80, GateB2Crowd.WARN);
         for (ServerPlayer player : this.hunters(8.0)) {
            if (flat(this.getX(), this.getZ(), player) <= 3.8 && this.off(player) <= 40.0F && Math.abs(player.getY() - this.getY()) < 3.0) {
               if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power((this.age == 38 ? 0.7F : 0.9F) * this.worth))) {
                  Fight.throwBack(player, this.getX(), this.getZ(), 3.0, 0.3);
                  if (this.age == 48) {
                     Wounds.add(player, Wounds.Kind.BLEED, this, 1);
                  }
               } else if (this.act() != BLACK) {
                  return;
               }
            }
         }
      }
      if (this.age >= 56) {
         this.over(SLIPPED, 30);
      }
   }

   /** Unseen, she goes behind her prey. Where there is no room she comes back where she was. */
   private void step(ServerLevel level, ServerPlayer prey) {
      GateStage gate = this.gate();
      if (gate == null) {
         return;
      }
      boolean full = this.flag(FULL);
      double first = Math.toRadians(prey.getYRot()) - Math.PI / 2, r = full ? 4.0 : 2.8;
      // behind the prey, looking along its back; if she is one of three, any of the three may be the true one
      int turn = full ? this.random.nextInt(3) : 0;
      Vec3 found = null;
      double angle = 0;
      for (int i = 0; i < 12 && found == null; i++) {
         double a = first + turn * Math.PI * 2 / 3 + (i % 2 == 0 ? 1 : -1) * ((i + 1) / 2) * 0.42;
         Vec3 at = new Vec3(prey.getX() + Math.cos(a) * r, prey.getY(), prey.getZ() + Math.sin(a) * r);
         if (this.fits(level, at)) {
            found = at;
            angle = a;
         }
      }
      if (found != null) {
         this.getNavigation().stop();
         this.teleportTo(found.x, found.y, found.z);
         this.face(prey.getX(), prey.getZ(), 180.0F);
      }
      if (full && found != null) {
         for (int k = 1; k < 3; k++) {
            double a = angle + k * Math.PI * 2 / 3, x = prey.getX() + Math.cos(a) * r, z = prey.getZ() + Math.sin(a) * r;
            float yaw = (float)Math.toDegrees(Math.atan2(prey.getZ() - z, prey.getX() - x)) - 90.0F;
            FloorProp one = gate.prop("falsemask", gate.x(x), gate.y(prey.getY()), gate.z(z), yaw, 0).passing(30);
            gate.after(18, () -> {
               if (!one.isRemoved()) {
                  one.state(1);
                  level.sendParticles(ParticleTypes.POOF, x, prey.getY() + 2.4, z, 8, 0.3, 0.3, 0.3, 0.02);
               }
            });
         }
      }
      level.playSound(null, this.getX(), this.getY() + 2.0, this.getZ(), SoundEvents.WOODEN_BUTTON_CLICK_ON, net.minecraft.sounds.SoundSource.HOSTILE, 2.4F, 0.5F);
   }

   private boolean fits(ServerLevel level, Vec3 at) {
      GateStage gate = this.gate();
      if (gate == null || !level.noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(at).deflate(0.05))) {
         return false;
      }
      BlockPos under = BlockPos.containing(at.x, at.y - 0.6, at.z);
      if (level.getBlockState(under).getCollisionShape(level, under).isEmpty()) {
         return false;
      }
      double x = gate.x(at.x), z = gate.z(at.z);
      if (!this.free() && (z > -8.0 || z < -61.0 || Math.abs(x) > GateB2Street.half((int)Math.round(z)) - 1.0)) {
         return false;
      }
      return gate.plan.room().isInside(new BlockPos((int)x, (int)gate.y(at.y), (int)z));
   }

   private void tenth(ServerLevel level, ServerPlayer hunter) {
      if (this.age < 24) {
         this.face(hunter.getX(), hunter.getZ(), 7.0F);
         this.lane = this.getYRot();
      }
      if (this.age == 4) {
         this.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 2.0F, 0.6F);
      }
      if (this.age < 30 && this.age % 3 == 1) {
         GateB2Crowd.strip(level, this.getX(), this.getY(), this.getZ(), this.lane, 0.8, 10.0, 3.0, GateB2Crowd.WARN);
      }
      if (this.age == 30) {
         this.struck.clear();
         this.still = 0;
         this.sound(SoundEvents.ARMOR_EQUIP_ELYTRA.value(), 2.0F, 0.8F);
      }
      if (this.age > 30 && this.age <= 39 && this.still == 0) {
         double a = Math.toRadians(this.lane), dx = -Math.sin(a), dz = Math.cos(a);
         this.glide(dx, -0.1, dz);
         for (ServerPlayer player : this.hunters(6.0)) {
            double[] at = GateB2Crowd.along(this.getX(), this.getZ(), this.lane, player.getX(), player.getZ());
            if (!this.struck.contains(player.getUUID()) && at[0] > -1.4 && at[0] < 1.9 && at[1] < 1.7 && Math.abs(player.getY() - this.getY()) < 2.5) {
               this.struck.add(player.getUUID());
               if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.5F))) {
                  if (Holds.seize(this, player, 36, 1.7, 0.9, one -> {
                     this.still = 2;
                     Holds.toss(this, one, 9.0, this.power(0.8F));
                     Wounds.add(one, Wounds.Kind.UNMOORED, this, 1);
                     this.sold();
                  })) {
                     this.still = 1;
                     this.age = 100;
                     return;
                  }
               } else if (this.act() != TENTH) {
                  this.sound(SoundEvents.DECORATED_POT_SHATTER, 2.0F, 1.0F);
                  this.worn(NONE);
                  return;
               }
            }
         }
      }
      if (this.age == 41) {
         // it falls and breaks on the paving
         this.worn(NONE);
         this.sound(SoundEvents.DECORATED_POT_SHATTER, 2.0F, 1.0F);
         Vec3 at = this.ahead(1.6);
         Fx.shards(level, at.x, at.y + 0.4, at.z, 16, 0.3, 0.3, 0xF4EFE8);
         this.over(LEANS, 60);
         return;
      }
      if (this.age > 100) {
         if (this.still == 1 && Holds.of(this) == null) {
            // a friend has cut it short
            this.worn(NONE);
            this.sound(SoundEvents.DECORATED_POT_SHATTER, 2.0F, 1.0F);
            this.opens(LEANS, 60);
         } else if (this.age > 146) {
            this.rest();
         }
      }
   }

   /** The hold has run its full time: the blank mask has a face now, and hangs where the last broken one hung. */
   private void sold() {
      if (this.lastBroken != NOBODY && !this.whole(this.lastBroken)) {
         this.cracks(this.lastBroken, 2);
         this.lastBroken = NOBODY;
         this.sound(SoundEvents.ANVIL_USE, 0.8F, 1.6F);
      }
      this.worn(NONE);
   }

   // ---------------------------------------------------------------- a hunt: from stall to stall

   private int pick(ServerPlayer prey) {
      GateStage gate = this.gate();
      if (gate == null || prey == null) {
         return 0;
      }
      double[][] stalls = GateB2.stalls(gate.arrangement);
      int best = -1;
      double near = 1e9;
      for (int i = 0; i < stalls.length; i++) {
         Vec3 at = gate.world(stalls[i][0], stalls[i][1], stalls[i][2]);
         double far = prey.position().distanceToSqr(at);
         boolean crowded = this.hunters(140.0).stream().anyMatch(p -> p.position().distanceToSqr(at) < 64.0);
         if (!crowded && far < near) {
            near = far;
            best = i;
         }
      }
      return best < 0 ? stalls.length - 1 : best;
   }

   private void arrive(boolean struck) {
      GateStage gate = this.gate();
      if (gate == null) {
         this.done(20);
         return;
      }
      double[] at = GateB2.stalls(gate.arrangement)[Math.max(0, this.stall)];
      gate.move(this, at[0], at[1], at[2]);
      this.sound(SoundEvents.ARMOR_EQUIP_ELYTRA.value(), 2.0F, 1.0F);
      ServerPlayer hunter = this.nearest();
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 180.0F);
      }
      this.stall = -1;
      if (struck) {
         this.sound(SoundEvents.DECORATED_POT_SHATTER, 2.0F, 0.6F);
         this.opens(LIES, 60);
      } else {
         this.act(ARRIVES);
      }
   }

   // ---------------------------------------------------------------- from phase to phase

   @Override
   protected void woken(ServerLevel level) {
      if (this.gate() != null && this.gate().memory.getOrDefault("mended", 0) == 1) {
         this.lose(LANDLORD + 4);
      }
   }

   @Override
   protected void turning(ServerLevel level, int phase) {
      if (this.age == 1) {
         Holds.drop(this);
         this.blownOut();
         this.clearFloor();
         this.worn(NONE);
         this.nextTenth = Math.min(this.nextTenth, 200);
         this.twice = 0;
         this.dash = 0;
         GateB2.dim(this.gate(), false);
         this.sound(SoundEvents.BAMBOO_WOOD_TRAPDOOR_CLOSE, 2.4F, 0.7F);
      }
      if (this.age == 10) {
         for (ServerPlayer player : this.hunters(14.0)) {
            Fight.throwBack(player, this.getX(), this.getZ(), 6.0, 0.3);
         }
         Fx.ring(level, this.getX(), this.getY() + 0.3, this.getZ(), 0xFFB060);
         this.sound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 1.8F, 0.6F);
      }
      if (phase == 2 && this.age >= 22 && this.age <= 52 && (this.age - 22) % 10 == 0) {
         this.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 3.0F, 0.6F);
      }
      if (phase == 3 && this.age == 30) {
         this.sound(SoundEvents.DECORATED_POT_SHATTER, 3.0F, 0.5F);
         Fx.shards(level, this.getX(), this.getY() + 4.6, this.getZ(), 40, 0.4, 0.5, 0xF4EFE8);
      }
      if (phase == 3 && this.age == 50) {
         this.flag(BARE, true);
         this.sound(SoundEvents.TRIDENT_THROW.value(), 2.0F, 0.6F);
         GateB2.umbrella(this.gate());
      }
   }

   @Override
   protected void tickDeath() {
      if (this.deathTime == 0) {
         Holds.drop(this);
         this.blownOut();
         this.clearFloor();
         this.setNoGravity(false);
         this.worn(NONE);
         GateB2.dim(this.gate(), false);
      }
      this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
      if (this.deathTime > 4 && this.deathTime < 44 && this.deathTime % 5 == 0) {
         int mask = this.deathTime / 5 - 1;
         if (mask >= 0 && mask < 8 && this.whole(mask)) {
            this.sound(SoundEvents.DECORATED_POT_FALL, 1.4F, 0.8F + 0.05F * mask);
         }
      }
      if (this.deathTime == 60) {
         this.sound(SoundEvents.WOOL_FALL, 2.0F, 0.5F);
      }
      super.tickDeath();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.WOOL_HIT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.BRUSH_SAND_COMPLETED;
   }

   @Override
   protected void playStepSound(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
      // no feet are ever seen, and none are heard
   }
}
