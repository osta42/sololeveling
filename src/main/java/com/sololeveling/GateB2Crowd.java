package com.sololeveling;

import java.util.List;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Who is at the market on the Lantern Night: customers, sellers, acrobats, a doorkeeper. Nobody is behind any of the masks. */
public final class GateB2Crowd {
   /** Every warning in this gate: cold, because everything else here is red. */
   static final int WARN = 0xBFE6FF;

   private GateB2Crowd() {
   }

   // ---------------------------------------------------------------- what is drawn on the paving

   private static void dust(ServerLevel level, ParticleOptions dust, double x, double y, double z) {
      for (ServerPlayer player : java.util.List.copyOf(level.players())) {
         if (player.distanceToSqr(x, y, z) < 70.0 * 70.0) {
            level.sendParticles(player, dust, true, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
         }
      }
   }

   /** The two edges and the end of a lane on the ground: from here, along this yaw, so long and so wide. */
   static void strip(ServerLevel level, double x, double y, double z, float yaw, double from, double to, double wide, int colour) {
      ParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), 1.7F);
      double a = Math.toRadians(yaw), fx = -Math.sin(a), fz = Math.cos(a);
      for (double d = from; d <= to; d += 0.75) {
         for (int s = -1; s <= 1; s += 2) {
            dust(level, dust, x + fx * d - fz * s * wide / 2, y + 0.12, z + fz * d + fx * s * wide / 2);
         }
      }
      for (double w = -wide / 2; w <= wide / 2; w += 0.6) {
         dust(level, dust, x + fx * to - fz * w, y + 0.12, z + fz * to + fx * w);
      }
   }

   /** The edge of a blow swung round: an arc on the ground. */
   static void fan(ServerLevel level, double x, double y, double z, float yaw, double reach, double arc, int colour) {
      ParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), 1.7F);
      int n = Math.max(4, (int)(reach * Math.toRadians(arc) / 0.6));
      for (int i = 0; i <= n; i++) {
         double a = Math.toRadians(yaw - arc / 2 + arc * i / n);
         dust(level, dust, x - Math.sin(a) * reach, y + 0.12, z + Math.cos(a) * reach);
      }
   }

   /** How far along a lane and how far beside it somebody stands: from here, along this yaw. */
   static double[] along(double x, double z, float yaw, double px, double pz) {
      double a = Math.toRadians(yaw), fx = -Math.sin(a), fz = Math.cos(a), dx = px - x, dz = pz - z;
      return new double[] {dx * fx + dz * fz, Math.abs(-dx * fz + dz * fx)};
   }

   // ---------------------------------------------------------------- what they share

   abstract static class Guest extends FloorMob {
      protected Guest(EntityType<? extends Guest> type, Level level) {
         super(type, level);
      }

      protected Guest(EntityType<? extends Guest> type, Level level, BossEvent.BossBarColor bar) {
         super(type, level, bar);
      }

      /** How much more a blow does to it as it stands now. */
      protected float open() {
         return 1.0F;
      }

      /** A blow that can be parried, at all in reach before it, with a wound for whoever it lands on. */
      protected int cut(double reach, float arc, float power, Wounds.Kind wound) {
         int hit = 0;
         for (ServerPlayer player : this.hunters(reach + 4.0)) {
            if (flat(this.getX(), this.getZ(), player) <= reach + 0.4 && this.off(player) <= arc / 2.0F && Math.abs(player.getY() - this.getY()) < 3.0
               && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
               Fight.throwBack(player, this.getX(), this.getZ(), this.throwing() * Math.clamp(power, 0.6, 1.2), 0.36);
               if (wound != null) {
                  Wounds.add(player, wound, this, 1);
               }
               hit++;
            }
         }
         return hit;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (!this.level().isClientSide && source.getEntity() != null) {
            amount *= this.open();
            if (this.stage != null && !(this instanceof Doorkeeper)) {
               for (FloorMob mob : this.stage.group(this.group())) {
                  if (mob instanceof Doorkeeper keeper && keeper.covers(this, source)) {
                     amount *= 0.6F;
                     break;
                  }
               }
            }
         }
         return super.hurt(source, amount);
      }

      protected List<FloorMob> friends() {
         return this.stage == null ? List.of() : this.stage.group(this.group());
      }

      protected void turnTo(ServerPlayer hunter, float speed) {
         this.face(hunter.getX(), hunter.getZ(), speed);
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.WOOL_HIT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.ARMOR_EQUIP_LEATHER.value();
      }

      @Override
      protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
         this.playSound(SoundEvents.WOOL_STEP, 0.35F, 0.9F + this.random.nextFloat() * 0.3F);
      }
   }

   // ---------------------------------------------------------------- the Reveller

   /** A customer. Its calm face is before; it can only strike with the red one, and must turn its head right round first. */
   public static final class Reveller extends Guest {
      public static final int CUT = FIRST, BEHIND = FIRST + 1, STAB = FIRST + 2, DAZED = FIRST + 3;
      /** The red mask is split; it presses; its white mask weeps (a red gate). */
      public static final int SPLIT = 0, PRESS = 1, WEEPS = 2;
      private int behindAgain = 60;

      public Reveller(EntityType<? extends Reveller> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "reveller" + Math.floorMod(this.getUUID().hashCode(), 5);
      }

      @Override
      protected float open() {
         return this.act() == DAZED ? 1.3F : 1.0F;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.behindAgain > 0) {
            this.behindAgain--;
         }
      }

      private boolean room() {
         int pressing = 0;
         for (FloorMob mob : this.friends()) {
            pressing += mob != this && mob instanceof Reveller one && (one.flag(PRESS) || one.act() >= FIRST && one.act() <= STAB) ? 1 : 0;
         }
         return pressing < 2;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gap <= 0 && !this.flag(PRESS) && this.room()) {
            if (this.behindAgain <= 0 && distance < 9.0 && this.random.nextInt(3) == 0) {
               this.behindAgain = 180;
               this.act(BEHIND);
               return;
            }
            this.flag(PRESS, true);
         }
         if (this.flag(PRESS)) {
            this.stalk(hunter, 2.0, 1.15);
            if (distance < 2.6 && Math.abs(hunter.getY() - this.getY()) < 2.0) {
               this.flag(PRESS, false);
               this.act(CUT);
            }
            return;
         }
         // round the hunter, the whole party evenly spread, the calm face always toward them
         int n = 0, mine = 0;
         for (FloorMob mob : this.friends()) {
            if (mob instanceof Reveller) {
               if (mob == this) {
                  mine = n;
               }
               n++;
            }
         }
         double a = Math.PI * 2 * mine / Math.max(1, n) + this.tickCount * 0.012, r = distance < 4.0 ? 6.0 : 5.5;
         double x = hunter.getX() + Math.cos(a) * r, z = hunter.getZ() + Math.sin(a) * r;
         if (Math.hypot(x - this.getX(), z - this.getZ()) > 1.2) {
            if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
               if (!this.getNavigation().moveTo(x, hunter.getY(), z, distance > 10.0 ? 1.1 : 0.85)) {
                  this.stalk(hunter, 4.5, 0.9);
               }
            }
         } else {
            this.getNavigation().stop();
         }
         if (distance < 8.0) {
            this.turnTo(hunter, 16.0F);
         }
      }

      private void click() {
         this.sound(SoundEvents.BAMBOO_WOOD_BUTTON_CLICK_ON, 1.4F, 0.8F);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case CUT -> {
               if (this.age == 1) {
                  this.click();
               }
               if (this.age < 11 && hunter != null) {
                  this.turnTo(hunter, 14.0F);
               }
               if (this.age % 4 == 1 && this.age < 13) {
                  fan(level, this.getX(), this.getY(), this.getZ(), this.getYRot(), 2.9, 90, WARN);
               }
               if (this.age == 11) {
                  this.lunge(0.32, 0.05);
               }
               if (this.age == 13) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.9F, 1.5F);
                  this.swing(2.6, 90.0F, 0.6F);
               }
               if (this.age >= 26) {
                  this.back(hunter);
                  this.done(40);
               }
            }
            case BEHIND -> {
               if (hunter == null || this.age > 90) {
                  // the hunter has kept turning: it gives up and comes from the front
                  this.done(12);
                  return;
               }
               Vec3 look = Vec3.directionFromRotation(0.0F, hunter.getYRot());
               Vec3 to = hunter.position().subtract(look.scale(2.0));
               if (this.age % 4 == 1) {
                  this.getNavigation().moveTo(to.x, to.y, to.z, 1.5);
               }
               Vec3 me = this.position().subtract(hunter.position());
               double flat = me.horizontalDistance();
               if (this.age > 6 && flat < 2.7 && (me.x * look.x + me.z * look.z) / Math.max(0.1, flat) < -0.5) {
                  this.getNavigation().stop();
                  this.act(STAB);
               }
            }
            case STAB -> {
               if (this.age == 1) {
                  this.click();
                  this.sound(SoundEvents.BOOK_PAGE_TURN, 1.5F, 0.7F);
               }
               if (this.age < 13 && hunter != null) {
                  this.turnTo(hunter, 12.0F);
               }
               if (this.age % 4 == 1 && this.age < 16) {
                  fan(level, this.getX(), this.getY(), this.getZ(), this.getYRot(), 3.0, 100, WARN);
               }
               if (this.age == 16 || this.age == 26) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, this.age == 16 ? 1.5F : 1.2F);
                  this.cut(2.8, 100.0F, this.age == 16 ? 0.5F : 0.7F, this.age == 16 ? null : Wounds.Kind.BLEED);
               }
               if (this.age == 20 && hunter != null) {
                  this.turnTo(hunter, 40.0F);
               }
               if (this.age >= 38) {
                  this.back(hunter);
                  this.done(110);
               }
            }
            default -> {
               if (this.age >= 40) {
                  this.done(30);
               }
            }
         }
      }

      /** After its blows it is polite again, at a distance. */
      private void back(ServerPlayer hunter) {
         if (hunter != null) {
            Vec3 away = this.position().subtract(hunter.position()).multiply(1, 0, 1).normalize();
            this.setDeltaMovement(away.x * 0.55, 0.16, away.z * 0.55);
         }
      }

      @Override
      protected void parried(ServerPlayer player) {
         if (this.act() == CUT || this.act() == STAB) {
            if (!this.flag(SPLIT)) {
               this.flag(SPLIT, true);
            }
            this.sound(SoundEvents.DECORATED_POT_SHATTER, 1.0F, 1.5F);
            Fx.shards((ServerLevel)this.level(), this.getX(), this.getEyeY(), this.getZ(), 10, 0.2, 0.3, 0xD82030);
            this.act(DAZED);
         }
      }

      @Override
      protected boolean canReel() {
         return this.act() != DAZED && super.canReel();
      }
   }

   // ---------------------------------------------------------------- the Yoke Seller

   /** Two great lit lanterns on a pole. When both are thrown it squats and lights new ones; any blow puts those out. */
   public static final class Seller extends Guest {
      public static final int THROW = FIRST, POLE = FIRST + 1, KINDLE = FIRST + 2;
      /** The lantern on its right is gone, the one on its left; it will burst when it dies. */
      public static final int RIGHT = 0, LEFT = 1, BURSTS = 2;
      private int thrown, retreat, dark;
      private Hurled lantern;
      private double tx, ty, tz;

      public Seller(EntityType<? extends Seller> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "seller";
      }

      @Override
      protected int dying() {
         return this.flag(BURSTS) ? 20 : 40;
      }

      private boolean guarded() {
         for (FloorMob mob : this.friends()) {
            if (mob instanceof Doorkeeper keeper && keeper.guards() && keeper.distanceToSqr(this) < 144.0) {
               return true;
            }
         }
         return false;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.retreat > 0) {
            this.retreat--;
         }
         if (this.dark > 0) {
            this.dark--;
         }
         if (this.act() != SLEEP && this.tickCount % 14 == 0) {
            this.playSound(SoundEvents.BAMBOO_STEP, 0.5F, 0.6F);
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean none = this.flag(RIGHT) && this.flag(LEFT);
         if (this.gap <= 0) {
            if (distance < 3.6) {
               this.act(POLE);
               return;
            }
            if (none && this.dark <= 0 && distance > 5.0) {
               this.act(KINDLE);
               return;
            }
            if (!none && distance > 5.0 && distance < 17.0 && this.hasLineOfSight(hunter) && this.free(hunter)) {
               this.act(THROW);
               return;
            }
         }
         if (none && this.dark > 0) {
            // only its pole is left to it
            this.stalk(hunter, 3.0, 1.0);
            return;
         }
         if (distance < 5.0 && this.retreat <= 0) {
            this.retreat = 100;
            Vec3 away = this.position().subtract(hunter.position()).multiply(1, 0, 1).normalize().scale(6.0).add(this.position());
            this.getNavigation().moveTo(away.x, away.y, away.z, 1.35);
         } else if (distance > 13.0 || !this.hasLineOfSight(hunter)) {
            if (!this.guarded() || distance > 17.0) {
               this.stalk(hunter, 8.0, 1.0);
            }
         } else if (this.getNavigation().isDone()) {
            this.turnTo(hunter, 12.0F);
         }
      }

      /** One lantern at a time in the air for one hunter, two for a party of three. */
      private boolean free(ServerPlayer hunter) {
         int going = 0;
         for (FloorMob mob : this.friends()) {
            going += mob != this && mob instanceof Seller one && (one.act() == THROW || one.lantern != null && !one.lantern.isRemoved()) ? 1 : 0;
         }
         return going < (this.stage instanceof GateStage gate && gate.party >= 3 ? 2 : 1);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case THROW -> {
               if (this.age == 1) {
                  if (hunter == null) {
                     this.done(20);
                     return;
                  }
                  this.sound(SoundEvents.FIRECHARGE_USE, 0.9F, 1.3F);
                  this.thrown++;
                  Vec3 to = hunter.position();
                  if (this.thrown % 3 == 0) {
                     // every third is meant for where the hunter will be
                     Vec3 going = hunter.position().subtract(hunter.xOld, hunter.yOld, hunter.zOld).multiply(1, 0, 1);
                     to = to.add(going.scale(Math.min(10.0, 3.0 / Math.max(0.05, going.length()))));
                  }
                  this.tx = to.x;
                  this.ty = to.y;
                  this.tz = to.z;
                  double far = Math.hypot(this.tx - this.getX(), this.tz - this.getZ());
                  this.mark(this.tx, this.ty, this.tz, 1.6, 18 + (int)Math.ceil(Math.max(6.0, far / 1.1)), 0.0F, WARN, null);
               }
               this.face(this.tx, this.tz, 20.0F);
               if (this.age == 18) {
                  boolean left = this.flag(RIGHT);
                  this.flag(left ? LEFT : RIGHT, true);
                  double a = Math.toRadians(this.getYRot()), side = left ? 1.6 : -1.6;
                  Vec3 from = this.position().add(Math.cos(a) * side, 1.4, Math.sin(a) * side);
                  this.lantern = Fight.hurl(this, from, new Vec3(this.tx, this.ty + 0.1, this.tz), Blocks.LANTERN.defaultBlockState(), 1.7F, this.power(0.8F), 1.6, Wounds.Kind.BURN);
                  Hurled mine = this.lantern;
                  mine.landed = at -> {
                     if (this.lantern == mine && this.isAlive()) {
                        this.patch(at.x, this.ty, at.z, 2.0, 100, false);
                     }
                     this.level().playSound(null, at.x, at.y, at.z, SoundEvents.FIRECHARGE_USE, net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, 0.8F);
                  };
                  this.sound(SoundEvents.WITCH_THROW, 1.0F, 0.7F);
               }
               if (this.age >= 28) {
                  this.done(this.guarded() ? 40 : 60);
               }
            }
            case POLE -> {
               if (this.age < 11 && hunter != null) {
                  this.turnTo(hunter, 12.0F);
               }
               if (this.age % 4 == 1 && this.age < 14) {
                  fan(level, this.getX(), this.getY(), this.getZ(), this.getYRot(), 3.7, 200, WARN);
               }
               if (this.age == 14) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.1F, 0.8F);
                  this.swing(3.4, 200.0F, 0.7F);
               }
               if (this.age >= 28) {
                  this.done(70);
               }
            }
            default -> {
               if (this.age % 12 == 1) {
                  this.sound(SoundEvents.FLINTANDSTEEL_USE, 0.8F, 1.1F);
                  level.sendParticles(ParticleTypes.SMALL_FLAME, this.getX(), this.getY() + 0.7, this.getZ(), 6, 0.6, 0.2, 0.6, 0.01);
               }
               if (this.age >= 50) {
                  this.flag(RIGHT, false);
                  this.flag(LEFT, false);
                  this.sound(SoundEvents.FIRECHARGE_USE, 0.7F, 1.6F);
                  this.done(20);
               }
            }
         }
      }

      @Override
      protected void parried(ServerPlayer player) {
         if (this.lantern != null && !this.lantern.isRemoved() && this.act() != POLE) {
            // it flies back and breaks over the seller
            this.lantern = null;
            ServerLevel level = (ServerLevel)this.level();
            Vec3 from = player.getEyePosition(), to = this.position().add(0, 1.4, 0);
            for (int i = 0; i <= 12; i++) {
               Vec3 p = from.lerp(to, i / 12.0);
               level.sendParticles(ParticleTypes.FLAME, p.x, p.y + Math.sin(Math.PI * i / 12.0), p.z, 3, 0.1, 0.1, 0.1, 0.01);
            }
            this.stage.after(5, () -> {
               if (this.isAlive()) {
                  Fx.shards(level, this.getX(), this.getY() + 1.4, this.getZ(), 24, 0.6, 0.4, 0xFF8030);
                  this.sound(SoundEvents.LANTERN_BREAK, 1.6F, 0.7F);
                  this.roomHurt(this.getMaxHealth() * 0.25F);
               }
            });
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         boolean hit = super.hurt(source, amount);
         if (hit && !this.level().isClientSide && this.act() == KINDLE && this.isAlive()) {
            this.dark = 160;
            this.sound(SoundEvents.FIRE_EXTINGUISH, 0.8F, 1.2F);
            ((ServerLevel)this.level()).sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.8, this.getZ(), 14, 0.7, 0.2, 0.7, 0.02);
            this.done(20);
         }
         return hit;
      }

      @Override
      protected void tickDeath() {
         if (this.deathTime == 0) {
            this.clearFloor();
            this.sound(SoundEvents.BAMBOO_WOOD_BREAK, 1.0F, 0.8F);
         }
         super.tickDeath();
      }
   }

   // ---------------------------------------------------------------- the Sash Tumbler

   /** An acrobat whose road is the washing lines. Whatever ends its time in the air, it comes down and can be struck. */
   public static final class Tumbler extends Guest {
      public static final int HOP = FIRST, HANG = FIRST + 1, SWING = FIRST + 2, DROP = FIRST + 3, SNAP = FIRST + 4, FALLEN = FIRST + 5, TANGLED = FIRST + 6;
      /** It dropped from the line, not from the ground. */
      public static final int HIGH = 0;
      private double[] line;
      private double fx, fy, fz, tx, ty, tz;
      private float lane;
      private int hopAgain = 40;
      private final java.util.Set<java.util.UUID> struck = new java.util.HashSet<>();

      public Tumbler(EntityType<? extends Tumbler> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "tumbler";
      }

      @Override
      protected int dying() {
         return 30;
      }

      @Override
      protected float open() {
         return this.act() == TANGLED ? 1.3F : 1.0F;
      }

      private static boolean aloft(int act, int age) {
         return act == HOP && age > 10 || act == HANG || act == SWING || act == TANGLED || act == DROP;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.hopAgain > 0) {
            this.hopAgain--;
         }
         // gravity comes back whatever has ended the flight
         boolean air = aloft(this.act(), this.age) && this.act() != DROP;
         if (this.isNoGravity() != air) {
            this.setNoGravity(air);
         }
         if (!air) {
            this.fallDistance = 0.0F;
         }
         if (this.act() != SLEEP && this.tickCount % 9 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.001) {
            this.playSound(SoundEvents.NOTE_BLOCK_BELL.value(), 0.35F, 1.7F + this.random.nextFloat() * 0.25F);
         }
      }

      /** The nearest line whose middle part it can reach from here, as {x0, y, z0, x1, z1} in the world. */
      private double[] over() {
         if (!(this.stage instanceof GateStage gate)) {
            return null;
         }
         double best = 8.0;
         double[] found = null;
         for (double[] l : GateB2.lines(gate.arrangement)) {
            double x0 = Math.min(l[0], l[3]), x1 = Math.max(l[0], l[3]), x = Math.clamp(gate.x(this.getX()), x0 + 2.0, x1 - 2.0), up = l[1] - gate.y(this.getY());
            double far = Math.hypot(x - gate.x(this.getX()), l[2] - gate.z(this.getZ()));
            if (up > 3.5 && up < 11.0 && far < best) {
               best = far;
               Vec3 at = gate.world(x, l[1], l[2]);
               found = new double[] {at.x, at.y, at.z, gate.world(x0 + 1.5, 0, 0).x, gate.world(x1 - 1.5, 0, 0).x};
            }
         }
         return found;
      }

      private boolean another(int act, int most) {
         int n = 0;
         for (FloorMob mob : this.friends()) {
            n += mob != this && mob instanceof Tumbler one && one.act() == act ? 1 : 0;
         }
         return n >= (this.stage instanceof GateStage gate && gate.party >= 3 ? most + 1 : most);
      }

      /** Somebody holds the hunter's eye, or there is nobody left who could. */
      private boolean covered(ServerPlayer hunter) {
         boolean any = false;
         Vec3 look = Vec3.directionFromRotation(0.0F, hunter.getYRot());
         for (FloorMob mob : this.friends()) {
            if (mob instanceof Reveller && !mob.asleep()) {
               any = true;
               Vec3 to = mob.position().subtract(hunter.position()).multiply(1, 0, 1);
               if (to.length() < 9.0 && to.normalize().dot(look) > 0.4) {
                  return true;
               }
            }
         }
         return !any;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gap <= 0) {
            if (distance < 4.4 && this.hasLineOfSight(hunter)) {
               this.act(SNAP);
               return;
            }
            if (this.hopAgain <= 0 && (this.line = this.over()) != null) {
               this.act(HOP);
               return;
            }
            if (distance > 4.0 && distance < 9.0 && this.onGround() && this.hasLineOfSight(hunter) && this.random.nextInt(12) == 0) {
               this.flag(HIGH, false);
               this.act(DROP);
               return;
            }
         }
         // in and out, never still
         if (this.gap > 14) {
            if (this.tickCount % 10 == 0 || this.getNavigation().isDone()) {
               double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()) + (this.getId() % 2 == 0 ? 0.9 : -0.9);
               this.getNavigation().moveTo(hunter.getX() + Math.cos(a) * 6.5, hunter.getY(), hunter.getZ() + Math.sin(a) * 6.5, 1.15);
            }
         } else {
            this.stalk(hunter, 3.4, 1.2);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case HOP -> {
               if (this.line == null) {
                  this.done(10);
                  return;
               }
               if (this.age == 1) {
                  this.face(this.line[0], this.line[2], 180.0F);
                  this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.5F, 1.7F);
                  this.fx = this.getX();
                  this.fy = this.getY();
                  this.fz = this.getZ();
               }
               if (this.age > 10) {
                  double q = Math.min(1.0, (this.age - 10) / 8.0), e = q * q * (3 - 2 * q);
                  this.glide(Mth.lerp(e, this.fx, this.line[0]), Mth.lerp(q, this.fy, this.line[1] - this.hang()), Mth.lerp(e, this.fz, this.line[2]));
               }
               if (this.age >= 18) {
                  this.act(HANG);
               }
            }
            case HANG -> {
               this.setDeltaMovement(Vec3.ZERO);
               if (this.line == null || hunter == null) {
                  this.act(FALLEN);
                  return;
               }
               this.turnTo(hunter, 16.0F);
               double x = Math.clamp(hunter.getX(), this.line[3], this.line[4]);
               this.glide(this.getX() + Math.clamp(x - this.getX(), -0.16, 0.16), this.line[1] - this.hang(), this.line[2]);
               double far = flat(this.getX(), this.getZ(), hunter);
               if (this.age > 18 && far > 2.0 && far < 10.0 && !this.another(SWING, 1) && this.covered(hunter)) {
                  this.act(SWING);
               } else if (this.age > 44 && far < 9.0 || this.age >= 66) {
                  this.flag(HIGH, true);
                  this.act(DROP);
               }
            }
            case SWING -> this.swinging(level, hunter);
            case DROP -> {
               if (this.age == 1) {
                  Vec3 to = hunter == null ? this.ahead(4.0) : hunter.position();
                  Vec3 way = to.subtract(this.position()).multiply(1, 0, 1);
                  double far = Math.clamp(way.length(), 3.0, 9.0);
                  way = way.lengthSqr() < 0.01 ? new Vec3(0, 0, 1) : way.normalize();
                  double y = hunter == null ? this.getY() - (this.flag(HIGH) ? 6.0 : 0.0) : hunter.getY();
                  this.tx = this.getX() + way.x * far;
                  this.ty = y;
                  this.tz = this.getZ() + way.z * far;
                  this.fx = this.getX();
                  this.fy = this.getY();
                  this.fz = this.getZ();
                  this.sound(SoundEvents.ARMOR_EQUIP_ELYTRA.value(), 0.9F, 1.5F);
                  this.mark(this.tx, this.ty, this.tz, 1.5, 22, 1.0F, WARN, null);
               }
               if (this.age <= 14) {
                  this.face(this.tx, this.tz, 30.0F);
                  if (this.flag(HIGH)) {
                     this.setDeltaMovement(Vec3.ZERO);
                     this.setPos(this.fx, this.fy, this.fz);
                  }
               } else if (this.age <= 23) {
                  double q = (this.age - 14) / 9.0;
                  this.glide(Mth.lerp(q, this.fx, this.tx), Mth.lerp(q * q, this.fy, this.ty) + (this.flag(HIGH) ? 0.0 : 9.0 * q * (1 - q)), Mth.lerp(q, this.fz, this.tz));
               }
               if (this.age == 23) {
                  this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 0.8F, 1.3F);
               }
               if (this.age >= 34) {
                  this.hopAgain = 70;
                  this.done(70);
               }
            }
            case SNAP -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.LEASH_KNOT_PLACE, 1.2F, 1.4F);
               }
               if (this.age < 10 && hunter != null) {
                  this.turnTo(hunter, 14.0F);
               }
               if (this.age % 4 == 1 && this.age < 12) {
                  fan(level, this.getX(), this.getY(), this.getZ(), this.getYRot(), 4.7, 50, WARN);
               }
               if (this.age == 12) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 1.8F);
                  this.swing(4.5, 50.0F, 0.5F);
               }
               if (this.age >= 22) {
                  if (hunter != null) {
                     Vec3 away = this.position().subtract(hunter.position()).multiply(1, 0, 1).normalize();
                     this.setDeltaMovement(away.x * 0.7, 0.3, away.z * 0.7);
                  }
                  this.done(45);
               }
            }
            case TANGLED -> {
               this.setDeltaMovement(Vec3.ZERO);
               if (this.age == 1) {
                  this.sound(SoundEvents.WOOL_PLACE, 1.4F, 0.6F);
               }
               if (this.age >= 60) {
                  this.hopAgain = 120;
                  this.done(20);
               }
            }
            default -> {
               // flat on its back
               if (this.age == 1) {
                  this.sound(SoundEvents.WOOL_FALL, 1.6F, 0.6F);
               }
               if (this.age >= 40 && this.onGround() || this.age >= 80) {
                  this.hopAgain = 140;
                  this.done(20);
               }
            }
         }
      }

      /** How far below the line its feet are drawn: it hangs by its knees, so its body box is lower. */
      private double hang() {
         return this.getBbHeight() + 0.2;
      }

      private void glide(double x, double y, double z) {
         this.setDeltaMovement(Vec3.ZERO);
         this.move(MoverType.SELF, new Vec3(x - this.getX(), y - this.getY(), z - this.getZ()));
         this.hasImpulse = true;
      }

      private void swinging(ServerLevel level, ServerPlayer hunter) {
         if (this.age == 1) {
            if (hunter == null) {
               this.act(FALLEN);
               return;
            }
            this.face(hunter.getX(), hunter.getZ(), 180.0F);
            this.lane = this.getYRot();
            this.fx = this.getX();
            this.fy = this.getY();
            this.fz = this.getZ();
            this.ty = hunter.getY();
            double far = flat(this.fx, this.fz, hunter);
            // the lowest point of the swing is where the hunter stands
            this.tx = Math.clamp(far, 3.0, 8.0);
            this.struck.clear();
            this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.7F, 1.4F);
            this.sound(SoundEvents.NOTE_BLOCK_BELL.value(), 1.2F, 1.9F);
         }
         double a = Math.toRadians(this.lane), dx = -Math.sin(a), dz = Math.cos(a);
         if (this.age <= 20) {
            double back = Math.min(1.0, this.age / 16.0) * 1.4;
            this.glide(this.fx - dx * back, this.fy + back * 0.3, this.fz - dz * back);
            if (this.age % 3 == 1) {
               strip(level, this.fx, this.ty, this.fz, this.lane, 0.0, 14.0, 2.2, WARN);
            }
            return;
         }
         if (this.age <= 30) {
            double q = (this.age - 20) / 10.0, d = -1.4 + 15.4 * q, low = this.tx / 14.0, side = (q - low) / (q < low ? low : 1 - low);
            this.glide(this.fx + dx * d, this.ty + 0.25 + (this.fy - this.ty - 0.25) * side * side * (q < low ? 1.0 : 0.35), this.fz + dz * d);
            if (this.age == 22) {
               this.sound(SoundEvents.PHANTOM_FLAP, 1.2F, 1.5F);
            }
            for (ServerPlayer player : this.hunters(5.0)) {
               double[] at = along(this.getX(), this.getZ(), this.lane, player.getX(), player.getZ());
               if (!this.struck.contains(player.getUUID()) && Math.abs(at[0]) < 1.5 && at[1] < 1.2 && Math.abs(player.getY() - this.getY()) < 2.2) {
                  this.struck.add(player.getUUID());
                  if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(1.2F))) {
                     Fight.throwBack(player, player.getX() - dx, player.getZ() - dz, this.throwing(), 0.4);
                     Wounds.add(player, Wounds.Kind.UNMOORED, this, 1);
                  } else if (this.act() == TANGLED) {
                     return;
                  }
               }
            }
            return;
         }
         this.hopAgain = 90;
         this.done(90);
      }

      @Override
      protected void parried(ServerPlayer player) {
         if (this.act() == SWING) {
            this.act(TANGLED);
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         boolean hit = super.hurt(source, amount);
         if (hit && !this.level().isClientSide && this.isAlive() && (this.act() == HANG || this.act() == HOP && this.age > 8 || this.act() == SWING && this.age <= 20)) {
            this.act(FALLEN);
         }
         return hit;
      }

      @Override
      protected void tickDeath() {
         this.setNoGravity(false);
         super.tickDeath();
      }
   }

   // ---------------------------------------------------------------- the Doorkeeper

   /** Broad as a door, behind a folding screen of four painted panels. Blows on the screen tear them out one by one. */
   public static final class Doorkeeper extends Guest {
      public static final int SWEEP = FIRST, FOLD = FIRST + 1, FLAT = FIRST + 2, OPENED = FIRST + 3;
      /** The screen is up; somebody is inside it. */
      public static final int UP = 0, FULL = 1;
      private static final int PANELS = 4;
      private float stopped;
      private int guard = 80, opened;
      private boolean late;
      private int last;

      public Doorkeeper(EntityType<? extends Doorkeeper> type, Level level) {
         super(type, level, BossEvent.BossBarColor.WHITE);
      }

      @Override
      public String shape() {
         return "doorkeeper";
      }

      @Override
      protected int dying() {
         return 60;
      }

      @Override
      protected boolean small() {
         return false;
      }

      /** The second of two waits until the first has lost half his health. */
      void waits() {
         this.late = true;
      }

      @Override
      public void rouse() {
         if (this.late && this.stage != null) {
            for (FloorMob mob : this.friends()) {
               if (mob != this && mob instanceof Doorkeeper first && !first.late && first.isAlive() && first.getHealth() > first.getMaxHealth() * 0.5F) {
                  return;
               }
            }
         }
         super.rouse();
      }

      /** Panels left in the screen, 0 to 4: {@link #form} counts those torn out. */
      int panels() {
         return PANELS + 1 - this.form();
      }

      boolean guards() {
         return this.flag(UP) && this.isAlive();
      }

      /** Whether his screen stands between this friend, close behind him, and the blow. */
      boolean covers(FloorMob friend, DamageSource source) {
         if (!this.guards() || source.getEntity() == null || friend.distanceToSqr(this) > 16.0) {
            return false;
         }
         return this.front(friend.getX(), friend.getZ()) > 100.0F && this.front(source.getEntity().getX(), source.getEntity().getZ()) < 80.0F;
      }

      private float front(double x, double z) {
         float to = (float)Math.toDegrees(Mth.atan2(z - this.getZ(), x - this.getX())) - 90.0F;
         return Math.abs(Mth.wrapDegrees(to - this.getYRot()));
      }

      @Override
      protected float open() {
         return this.act() == OPENED || this.act() == FLAT && this.age > 26 ? 1.25F : 1.0F;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (!this.level().isClientSide && source.getEntity() != null) {
            this.late = false;
            if (this.guards() && this.act() == REST && this.front(source.getEntity().getX(), source.getEntity().getZ()) <= 80.0F) {
               this.stopped += amount * 0.7F;
               amount *= 0.3F;
               this.sound(SoundEvents.BAMBOO_WOOD_HIT, 1.4F, 0.7F);
               if (this.stopped >= this.getMaxHealth() * 0.04F && this.panels() > 0) {
                  this.stopped = 0.0F;
                  this.tear();
               }
            }
         }
         return super.hurt(source, amount);
      }

      private void tear() {
         this.form(this.form() + 1);
         this.sound(SoundEvents.LADDER_BREAK, 2.0F, 0.7F);
         this.sound(SoundEvents.BOOK_PAGE_TURN, 2.0F, 0.5F);
         ServerLevel level = (ServerLevel)this.level();
         Vec3 at = this.ahead(1.6);
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BAMBOO_PLANKS.defaultBlockState()), at.x, at.y + 2.0, at.z, 60, 0.8, 1.0, 0.8, 0.1);
         if (this.panels() == 0) {
            this.flag(UP, false);
            var speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null) {
               speed.setBaseValue(speed.getBaseValue() * 1.2);
            }
         }
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.late && this.asleep() && this.tickCount % 10 == 0 && !this.friends().isEmpty() && this.friends().stream().anyMatch(m -> m != this && !m.asleep())) {
            this.rouse();
         }
         if (this.act() == SLEEP || this.act() == WAKE) {
            this.flag(UP, this.panels() > 0);
            return;
         }
         if (this.panels() > 0 && --this.guard <= 0) {
            this.guard = this.flag(UP) ? 45 : 80;
            this.flag(UP, !this.flag(UP));
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean screen = this.panels() > 0;
         if (this.gap <= 0 && this.front(hunter.getX(), hunter.getZ()) < 50.0F && Math.abs(hunter.getY() - this.getY()) < 3.0) {
            int pick = this.random.nextInt(3);
            if (screen && distance < 5.6 && distance > 2.0 && pick == 0 && this.last != FOLD) {
               this.act(this.last = FOLD);
               return;
            }
            if (screen && distance < 4.6 && pick == 1 && this.last != FLAT) {
               this.act(this.last = FLAT);
               return;
            }
            if (distance < 4.0) {
               this.act(this.last = SWEEP);
               return;
            }
         }
         // between the hunter and the seller he looks after
         FloorMob seller = null;
         for (FloorMob mob : this.friends()) {
            if (mob instanceof Seller && !mob.asleep() && (seller == null || mob.distanceToSqr(this) < seller.distanceToSqr(this))) {
               seller = mob;
            }
         }
         if (seller != null && distance > 5.0 && seller.distanceToSqr(hunter) > 36.0) {
            Vec3 to = hunter.position().lerp(seller.position(), 0.45);
            if (this.position().distanceToSqr(to) > 4.0) {
               if (this.tickCount % 10 == 0 || this.getNavigation().isDone()) {
                  this.getNavigation().moveTo(to.x, to.y, to.z, 1.0);
               }
            } else {
               this.getNavigation().stop();
               this.turnTo(hunter, this.guards() ? 4.0F : 10.0F);
            }
         } else if (distance > 3.2) {
            if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
               this.getNavigation().moveTo(hunter, 1.0);
            }
         } else {
            this.getNavigation().stop();
            this.turnTo(hunter, this.guards() ? 4.0F : 10.0F);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case SWEEP -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.RAVAGER_STEP, 1.4F, 0.7F);
               }
               if (this.age < 18 && hunter != null) {
                  this.turnTo(hunter, 6.0F);
               }
               if (this.age % 4 == 1 && this.age < 22) {
                  fan(level, this.getX(), this.getY(), this.getZ(), this.getYRot(), 4.5, 160, WARN);
               }
               if (this.age == 22) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.5F);
                  this.swing(4.2, 160.0F, 1.3F);
               }
               if (this.age >= 36) {
                  this.done(50);
               }
            }
            case FOLD -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.BAMBOO_WOOD_DOOR_OPEN, 2.0F, 0.5F);
               }
               if (this.age < 19 && hunter != null) {
                  this.turnTo(hunter, 5.0F);
               }
               if (this.age % 3 == 1 && this.age < 24) {
                  strip(level, this.getX(), this.getY(), this.getZ(), this.getYRot(), 1.0, 6.0, 2.4, WARN);
               }
               if (this.age == 24) {
                  this.sound(SoundEvents.BAMBOO_WOOD_DOOR_CLOSE, 2.2F, 0.5F);
                  boolean held = false;
                  for (ServerPlayer player : this.hunters(8.0)) {
                     double[] at = along(this.getX(), this.getZ(), this.getYRot(), player.getX(), player.getZ());
                     if (at[0] > -0.5 && at[0] < 6.3 && at[1] < 1.4 && Math.abs(player.getY() - this.getY()) < 3.0 && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.5F)) && !held) {
                        held = Holds.seize(this, player, 30, 1.5, 0.3, one -> {
                           this.flag(FULL, false);
                           this.sound(SoundEvents.BAMBOO_WOOD_DOOR_OPEN, 2.0F, 0.6F);
                           Holds.toss(this, one, 8.0, this.power(0.8F));
                        });
                     }
                  }
                  this.flag(FULL, held);
                  if (!held && this.act() == FOLD) {
                     this.opened = 45;
                     this.act(OPENED);
                     return;
                  }
               }
               if (this.age > 24 && this.flag(FULL) && Holds.of(this) == null) {
                  // a friend's blow has freed whoever was inside
                  this.flag(FULL, false);
                  this.opened = 45;
                  this.act(OPENED);
                  return;
               }
               if (this.age >= 66) {
                  this.flag(FULL, false);
                  this.done(100);
               }
            }
            case FLAT -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.BAMBOO_WOOD_TRAPDOOR_OPEN, 1.8F, 0.4F);
               }
               if (this.age < 20 && hunter != null) {
                  this.turnTo(hunter, 5.0F);
               }
               if (this.age % 3 == 1 && this.age < 26) {
                  strip(level, this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.8, 5.0, 4.0, WARN);
               }
               if (this.age == 26) {
                  Vec3 at = this.ahead(3.0);
                  this.sound(SoundEvents.MACE_SMASH_GROUND, 1.4F, 0.7F);
                  this.sound(SoundEvents.WOOD_BREAK, 1.8F, 0.5F);
                  level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.2, at.z, 40, 1.6, 0.1, 1.6, 0.08);
                  for (ServerPlayer player : this.hunters(9.0)) {
                     double[] q = along(this.getX(), this.getZ(), this.getYRot(), player.getX(), player.getZ());
                     if (q[0] > 0.2 && q[0] < 5.3 && q[1] < 2.3 && Math.abs(player.getY() - this.getY()) < 2.0 && this.burnt(player, 1.5F)) {
                        Wounds.add(player, Wounds.Kind.DENT, this, 1);
                        Fight.throwBack(player, this.getX(), this.getZ(), 4.0, 0.3);
                     }
                  }
               }
               if (this.age >= 71) {
                  this.done(100);
               }
            }
            default -> {
               if (this.age >= this.opened) {
                  this.done(40);
               }
            }
         }
      }

      @Override
      protected void parried(ServerPlayer player) {
         if (this.act() == SWEEP || this.act() == FOLD) {
            this.opened = this.act() == SWEEP ? 50 : 45;
            this.act(OPENED);
            this.flag(UP, false);
            this.guard = 70;
         }
      }

      @Override
      protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
         this.playSound(SoundEvents.WOOD_STEP, 1.2F, 0.45F);
      }

      @Override
      protected void tickDeath() {
         if (this.deathTime == 0) {
            Holds.drop(this);
            this.sound(SoundEvents.BAMBOO_WOOD_DOOR_OPEN, 1.6F, 0.5F);
         }
         if (this.deathTime == 46) {
            this.sound(SoundEvents.BAMBOO_WOOD_FALL, 2.0F, 0.6F);
         }
         super.tickDeath();
      }
   }
}
