package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The Mortuary's garrison: those who were filed, and got up. */
abstract class Floor05Dead extends FloorMob {
   /** It has already been called back once by a Vigil. */
   boolean risen;
   /** It fell out of a drawer in the Mortician's fight and does not count for the win. */
   boolean called;

   protected Floor05Dead(EntityType<? extends Floor05Dead> type, Level level) {
      super(type, level);
   }

   final Floor05Room room() {
      return Floor05Room.of(this.stage);
   }

   @Override
   protected List<ServerPlayer> hunters(double reach) {
      List<ServerPlayer> all = super.hunters(reach);
      Floor05Room room = this.room();
      if (room != null) {
         all.removeIf(room::filed);
      }
      return all;
   }

   /** Whoever has just been shut in a drawer is left alone. */
   @Override
   protected ServerPlayer nearest() {
      ServerPlayer hunter = super.nearest();
      Floor05Room room = this.room();
      if (hunter != null && room != null && room.filed(hunter)) {
         this.prey(null);
         hunter = super.nearest();
      }
      return hunter;
   }

   // ---------------------------------------------------------------- what they share in a fight

   /** On the walk along the wall, or the ramp it ends in: throws go along it there, never over the rail. */
   private boolean onWalk(ServerPlayer player) {
      if (this.stage == null) {
         return false;
      }
      double r = Math.hypot(this.stage.x(player.getX()), this.stage.z(player.getZ()));
      return r > 33.0 && r < 41.5 && this.stage.y(player.getY()) > 0.6;
   }

   /** Throws a hunter away from a point; on the walk along it. */
   final void thrown(ServerPlayer player, double fromX, double fromZ, double blocks, double up) {
      double x = player.getX() - fromX, z = player.getZ() - fromZ, l = Math.hypot(x, z);
      if (l > 0.05 && this.onWalk(player)) {
         double fx = this.stage.x(player.getX()), fz = this.stage.z(player.getZ()), r = Math.hypot(fx, fz), tx = -fz / r, tz = fx / r, along = (x * tx + z * tz) / l;
         double way = along < 0 ? -1 : 1;
         x = tx * way;
         z = tz * way;
         blocks *= Math.min(1.0, Math.abs(along) + 0.4);
         Fight.throwBack(player, player.getX() - x, player.getZ() - z, blocks, up);
         return;
      }
      Fight.throwBack(player, fromX, fromZ, blocks, up);
   }

   /** As {@link #swing}, but throws nobody over the rail, and tells whom it hit. */
   final List<ServerPlayer> strike(double reach, float arc, float power, double blocks) {
      List<ServerPlayer> hit = new ArrayList<>();
      for (ServerPlayer player : this.hunters(reach + 4.0)) {
         if (flat(this.getX(), this.getZ(), player) <= reach + 0.4 && this.off(player) <= arc / 2.0F && Math.abs(player.getY() - this.getY()) < 3.5
            && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
            this.thrown(player, this.getX(), this.getZ(), blocks, 0.34);
            hit.add(player);
         }
      }
      return hit;
   }

   /** As {@link Fight#burst}, but throws nobody over the rail. Tells whom it hit inside the ring, not those the splash reached. */
   final List<ServerPlayer> blast(double x, double y, double z, double radius, float power, double blocks) {
      List<ServerPlayer> hit = new ArrayList<>();
      for (ServerPlayer player : this.hunters(60.0)) {
         double d = flat(x, z, player);
         if (d > radius + Fight.SPLASH || player.getY() < y - 1.5 || player.getY() > y + 3.0) {
            continue;
         }
         float share = d <= radius * 0.5 ? 1.0F : d <= radius + 0.3 ? Fight.EDGE_SHARE : Fight.SPLASH_SHARE;
         if (this.burnt(player, power * share)) {
            this.thrown(player, x, z, blocks * (share == 1.0F ? 1.0 : share == Fight.EDGE_SHARE ? 0.7 : 0.35), 0.28 + 0.12 * share);
            if (d <= radius + 0.3) {
               hit.add(player);
            }
         }
      }
      return hit;
   }

   /** Someone who guards beside a blow of this reach. */
   final boolean met(double reach, float half) {
      return this.hunters(reach + 3.0).stream().anyMatch(p -> flat(this.getX(), this.getZ(), p) <= reach + 0.4 && this.off(p) <= half && guarding(p));
   }

   /** The hunter standing farthest off, between these distances and in sight; null if there is none. */
   final ServerPlayer back(double least, double most) {
      ServerPlayer best = null;
      double far = least;
      for (ServerPlayer player : this.hunters(most + 2.0)) {
         double d = flat(this.getX(), this.getZ(), player);
         if (d > far && d <= most && Math.abs(player.getY() - this.getY()) < 3.5 && this.hasLineOfSight(player)) {
            far = d;
            best = player;
         }
      }
      return best;
   }

   /** Room to stand there, and something to stand on. */
   final boolean footing(double x, double z) {
      AABB there = this.getBoundingBox().move(x - this.getX(), 0.6, z - this.getZ()).deflate(0.05);
      return this.level().noBlockCollision(this, there) && !this.level().noBlockCollision(this, there.move(0.0, -1.7, 0.0));
   }

   /** Steps sideways or backwards without turning from whom it fights. Stops at walls and edges. */
   final void shuffle(double x, double z, double speed) {
      double l = Math.hypot(x, z);
      if (l < 0.01 || !this.onGround()) {
         return;
      }
      if (this.footing(this.getX() + x / l * 0.9, this.getZ() + z / l * 0.9)) {
         this.setDeltaMovement(x / l * speed, this.getDeltaMovement().y, z / l * speed);
      }
   }

   /** Goes round a hunter at this distance; {@code way} is 1 or -1. Only on the washing floor: on the walk there is no room for it. */
   static void orbit(FloorMob mob, ServerPlayer hunter, double radius, double speed, int way) {
      if (mob.stage == null || mob.stage.y(mob.getY()) > 1.0 || mob.stage.y(hunter.getY()) > 1.5 || Math.hypot(mob.stage.x(mob.getX()), mob.stage.z(mob.getZ())) > 36.0) {
         mob.stalk(hunter, radius, speed);
         return;
      }
      if (mob.tickCount % 7 != 0 && !mob.getNavigation().isDone()) {
         return;
      }
      double a = Math.atan2(mob.getZ() - hunter.getZ(), mob.getX() - hunter.getX()) + way * 0.75;
      double x = mob.stage.x(hunter.getX() + Math.cos(a) * radius), z = mob.stage.z(hunter.getZ() + Math.sin(a) * radius), r = Math.hypot(x, z);
      if (r > 32.0) {
         x *= 32.0 / r;
         z *= 32.0 / r;
      }
      Vec3 at = mob.stage.world(x, 0, z);
      mob.getNavigation().moveTo(at.x, at.y, at.z, speed);
   }

   @Override
   public void die(DamageSource source) {
      boolean first = !this.dead && !this.isRemoved() && !this.level().isClientSide;
      super.die(source);
      Floor05Room room = this.room();
      if (first && room != null) {
         room.fell(this);
      }
   }

   /** The hunter has their guard up: what strikes them now will be parried. */
   static boolean guarding(ServerPlayer player) {
      return Sys.data(player).time("parry.until") >= player.level().getGameTime();
   }

   static void push(ServerPlayer player, double x, double y, double z) {
      player.setDeltaMovement(x, y, z);
      player.hurtMarked = true;
   }

   /** The edges of a strip of floor something will come along. */
   static void lane(ServerLevel level, double x, double y, double z, double dx, double dz, double length, double half, int colour) {
      DustParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), 1.5F);
      double from = level.random.nextDouble();
      for (ServerPlayer player : java.util.List.copyOf(level.players())) {
         if (player.distanceToSqr(x, y, z) > 90.0 * 90.0) {
            continue;
         }
         for (double d = from; d < length; d += 0.9) {
            for (int side = -1; side <= 1; side += 2) {
               level.sendParticles(player, dust, true, x + dx * d - dz * half * side, y + 0.15, z + dz * d + dx * half * side, 1, 0.0, 0.0, 0.0, 0.0);
            }
         }
         for (double s = -half; s <= half; s += 0.6) {
            level.sendParticles(player, dust, true, x + dx * length - dz * s, y + 0.15, z + dz * length + dx * s, 1, 0.0, 0.0, 0.0, 0.0);
         }
      }
   }

   // ---------------------------------------------------------------- the one behind its tray

   static final class Traybearer extends Floor05Dead {
      static final int SHOVE = FIRST, FALL = FIRST + 1, DISC = FIRST + 2, BRACE = FIRST + 3, CATCH = FIRST + 4;
      /** Its tray lies before it; its tray is in the air. */
      static final int DROPPED = 0, GONE = 1;
      /** The tick the tray leaves its hands at, and how many ticks it flies on at most. */
      private static final int THROWN = 20, FLIES = 14;
      private int without, fallAgain, discAgain, braceAgain, blocked, blockedAt;
      private Vec3 at = Vec3.ZERO, by = Vec3.ZERO;
      private int flight;
      private boolean homing;
      private FloorProp plate;
      private final Set<UUID> struck = new HashSet<>();

      Traybearer(EntityType<? extends Traybearer> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "tray";
      }

      @Override
      protected double senses() {
         return 14.0;
      }

      @Override
      protected int waking() {
         return 26;
      }

      @Override
      protected int dying() {
         return 44;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.CHAIN_PLACE, 1.2F, 0.6F);
      }

      /** The tray stands between it and whoever is before it. */
      private boolean covered(DamageSource source) {
         if (this.flag(DROPPED) || this.flag(GONE) || this.act() == FALL || this.act() == DISC || this.act() == CATCH || this.act() == REEL || source.getEntity() == null) {
            return false;
         }
         Vec3 from = source.getEntity().position();
         float to = (float)Math.toDegrees(Mth.atan2(from.z - this.getZ(), from.x - this.getX())) - 90.0F;
         return Math.abs(Mth.wrapDegrees(to - this.getYRot())) < 65.0F;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (this.level() instanceof ServerLevel level && this.covered(source)) {
            boolean hit = super.hurt(source, amount * (this.act() == BRACE ? 0.05F : 0.2F));
            if (hit) {
               this.blocked = this.tickCount - this.blockedAt > 60 ? 1 : this.blocked + 1;
               this.blockedAt = this.tickCount;
               if (this.blocked >= 3 && this.isAlive() && this.act() == REST && this.tickCount >= this.braceAgain) {
                  // struck three times on the same steel: it sets it down and heaves
                  this.blocked = 0;
                  this.braceAgain = this.tickCount + 200;
                  this.act(BRACE);
               }
               Vec3 at = this.ahead(0.8);
               this.sound(SoundEvents.ANVIL_LAND, 0.5F, 0.5F + this.random.nextFloat() * 0.1F);
               level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y + 1.3, at.z, 8, 0.25, 0.4, 0.25, 0.2);
            }
            return hit;
         }
         return super.hurt(source, amount);
      }

      private void drop() {
         if (!this.flag(DROPPED)) {
            this.sound(SoundEvents.ANVIL_LAND, 0.9F, 0.7F);
         }
         this.flag(DROPPED, true);
         this.without = 60;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.flag(GONE) && this.act() != DISC) {
            // broken off while it flew
            this.landed();
         }
         if (this.act() == REEL && !this.flag(DROPPED)) {
            this.drop();
         }
         if (this.flag(DROPPED) && --this.without <= 0 && this.act() != REEL) {
            this.flag(DROPPED, false);
            this.sound(SoundEvents.CHAIN_PLACE, 1.0F, 0.7F);
         }
         if (this.act() == REST && this.tickCount % 9 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.001) {
            this.sound(SoundEvents.GRINDSTONE_USE, 0.22F, 0.55F);
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.flag(DROPPED)) {
            this.getNavigation().stop();
            return;
         }
         this.move(hunter, distance);
         if (distance < 6.0) {
            this.face(hunter.getX(), hunter.getZ(), 7.0F);
         }
         if (this.gap > 0) {
            return;
         }
         if (this.tickCount >= this.discAgain && this.stage != null) {
            ServerPlayer far = this.back(5.5, 15.0);
            if (far != null && (far == hunter || this.random.nextInt(3) == 0)) {
               this.discAgain = this.tickCount + 200;
               this.prey(far);
               this.act(DISC);
               return;
            }
         }
         if (Math.abs(hunter.getY() - this.getY()) > 2.5) {
            return;
         }
         if (distance < 4.0 && this.tickCount >= this.fallAgain && this.random.nextInt(3) == 0) {
            this.fallAgain = this.tickCount + 140;
            this.act(FALL);
         } else if (distance < 3.0) {
            this.act(SHOVE);
         }
      }

      /** Never without the steel between them: back after a blow, then sideways; and before a Vigil, if there is one to stand before. */
      private void move(ServerPlayer hunter, double distance) {
         if (this.gap > 0 && distance < 4.5) {
            this.getNavigation().stop();
            double x = (this.getX() - hunter.getX()) / Math.max(0.2, distance), z = (this.getZ() - hunter.getZ()) / Math.max(0.2, distance);
            if (this.gap > 14 || distance < 2.0) {
               this.shuffle(x, z, 0.12);
            } else {
               int way = (this.getId() + this.tickCount / 80) % 2 == 0 ? 1 : -1;
               this.shuffle(-z * way, x * way, 0.09);
            }
            return;
         }
         Vigil ward = distance > 5.0 ? this.ward() : null;
         if (ward == null) {
            this.stalk(hunter, 2.3, 1.0);
            return;
         }
         double x = hunter.getX() - ward.getX(), z = hunter.getZ() - ward.getZ(), l = Math.max(0.2, Math.hypot(x, z));
         Vec3 post = new Vec3(ward.getX() + x / l * 3.0, ward.getY(), ward.getZ() + z / l * 3.0);
         if (Math.hypot(post.x - this.getX(), post.z - this.getZ()) > 1.6) {
            if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
               this.getNavigation().moveTo(post.x, post.y, post.z, 1.1);
            }
         } else {
            this.getNavigation().stop();
            this.face(hunter.getX(), hunter.getZ(), 10.0F);
         }
      }

      private Vigil ward() {
         if (this.stage != null) {
            for (int group = 1; group <= 4; group++) {
               for (FloorMob mob : this.stage.group(group)) {
                  if (mob instanceof Vigil vigil && !vigil.asleep() && vigil.distanceToSqr(this) < 14.0 * 14.0) {
                     return vigil;
                  }
               }
            }
         }
         return null;
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         switch (act) {
            case SHOVE -> this.shove(level);
            case FALL -> this.fallOver(level);
            case DISC -> this.disc(level);
            case BRACE -> this.brace(level);
            case CATCH -> {
               if (this.age >= 11) {
                  this.done(34);
               }
            }
            default -> this.done(10);
         }
      }

      // ------------------------------------------------ the tray, thrown

      /** Flat over the floor like a disc, as far as a wall or fifteen blocks, and home again on its cord. It strikes on both ways. */
      private void disc(ServerLevel level) {
         ServerPlayer hunter = this.nearest();
         if (this.age == 1) {
            this.sound(SoundEvents.CHAIN_PLACE, 1.4F, 0.5F);
            this.flag(GONE, false);
            this.plate = null;
         }
         if (this.age == 8) {
            this.sound(SoundEvents.GRINDSTONE_USE, 1.0F, 0.8F);
         }
         if (this.age < 16 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 9.0F);
         }
         Vec3 to = this.ahead(1.0).subtract(this.position());
         if (this.age >= 4 && this.age < THROWN && this.age % 3 == 1) {
            lane(level, this.getX(), this.getY(), this.getZ(), to.x, to.z, 15.0, 1.1, Floor05.WARNING);
         }
         if (this.age < THROWN) {
            return;
         }
         if (this.stage == null) {
            this.done(20);
            return;
         }
         if (this.age == THROWN) {
            this.at = this.ahead(0.8).add(0, 1.0, 0);
            double slope = hunter == null ? 0 : Math.clamp((hunter.getY() + 0.9 - this.at.y) / Math.max(3.0, flat(this.getX(), this.getZ(), hunter)), -0.4, 0.4);
            this.by = new Vec3(to.x, slope, to.z).normalize().scale(1.1);
            this.homing = false;
            this.flight = FLIES;
            this.struck.clear();
            this.flag(GONE, true);
            this.picture(1000, FLIES);
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.6F);
            this.sound(SoundEvents.TRIDENT_THROW.value(), 1.4F, 0.6F);
            return;
         }
         Vec3 next = this.at.add(this.by);
         HitResult wall = this.homing ? null : level.clip(new ClipContext(this.at, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
         for (ServerPlayer player : this.hunters(24.0)) {
            AABB body = player.getBoundingBox().inflate(0.75, 0.3, 0.75);
            if (this.struck.contains(player.getUUID()) || !body.contains(this.at) && body.clip(this.at, next).isEmpty()) {
               continue;
            }
            this.struck.add(player.getUUID());
            boolean parried = guarding(player);
            if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(this.homing ? 0.5F : 0.9F))) {
               this.thrown(player, player.getX() - this.by.x, player.getZ() - this.by.z, Fight.blocks(this), 0.34);
               this.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 0.7F, 1.2F);
            } else if (parried) {
               // struck out of the air, and the cord with it
               this.landed();
               this.act(REEL);
               return;
            }
         }
         this.at = next;
         if (this.age % 5 == 0) {
            level.playSound(null, this.at.x, this.at.y, this.at.z, SoundEvents.GRINDSTONE_USE, net.minecraft.sounds.SoundSource.HOSTILE, 0.5F, 1.7F);
         }
         boolean stopped = wall != null && wall.getType() != HitResult.Type.MISS;
         if (--this.flight > 0 && !stopped) {
            return;
         }
         if (this.homing) {
            this.caught();
            return;
         }
         if (stopped) {
            this.at = this.at.subtract(this.by);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.at.x, this.at.y, this.at.z, 12, 0.3, 0.2, 0.3, 0.3);
         }
         level.playSound(null, this.at.x, this.at.y, this.at.z, SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 0.9F, 0.9F);
         Vec3 home = this.ahead(0.8).add(0, 1.0, 0).subtract(this.at);
         if (home.horizontalDistance() < 1.0) {
            this.caught();
            return;
         }
         this.homing = true;
         this.struck.clear();
         this.flight = Math.clamp((int)Math.ceil(home.length()), 1, 24);
         this.by = home.normalize();
         this.picture(11000, this.flight);
         this.sound(SoundEvents.CHAIN_STEP, 1.4F, 0.8F);
      }

      /** Its picture flies by itself: the state tells which way it goes and how steeply. */
      private void picture(int state, int ticks) {
         if (this.plate != null) {
            this.plate.discard();
         }
         double slope = Math.clamp(this.by.y / Math.max(0.05, this.by.horizontalDistance()), -3.0, 3.0);
         this.plate = this.stage.prop("disc", this.stage.x(this.at.x), this.stage.y(this.at.y), this.stage.z(this.at.z), (float)Math.toDegrees(Math.atan2(-this.by.x, this.by.z)), state + (int)Math.round(slope * 100));
         this.plate.passing(ticks + 1);
      }

      private void caught() {
         this.away();
         this.sound(SoundEvents.ANVIL_LAND, 0.8F, 0.8F);
         this.act(CATCH);
      }

      /** Nobody catches it: it lies before them for a while. */
      private void landed() {
         this.away();
         this.drop();
      }

      private void away() {
         this.flag(GONE, false);
         if (this.plate != null) {
            this.plate.discard();
            this.plate = null;
         }
      }

      /** Set down on the floor, nothing passes; then it is heaved at whoever still stands before it. */
      private void brace(ServerLevel level) {
         ServerPlayer hunter = this.nearest();
         if (this.age == 1) {
            this.sound(SoundEvents.ANVIL_LAND, 0.9F, 0.6F);
         }
         if (this.age < 20 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 3.0F);
         }
         if (this.age >= 8 && this.age < 26 && this.age % 3 == 0) {
            Vec3 to = this.ahead(1.0).subtract(this.position());
            lane(level, this.getX(), this.getY(), this.getZ(), to.x, to.z, 3.2, 1.8, Floor05.WARNING);
         }
         if (this.age == 12) {
            this.sound(SoundEvents.GRINDSTONE_USE, 0.9F, 0.45F);
         }
         if (this.age == 26) {
            boolean parried = this.met(3.2, 65.0F);
            this.strike(3.2, 130.0F, 0.8F, Fight.blocks(this) + 1.0);
            this.sound(SoundEvents.ANVIL_LAND, 1.1F, 0.5F);
            if (parried) {
               this.act(REEL);
               return;
            }
         }
         if (this.age >= 40) {
            this.done(26);
         }
      }

      private void shove(ServerLevel level) {
         ServerPlayer hunter = this.nearest();
         if (this.age == 1) {
            this.sound(SoundEvents.GRINDSTONE_USE, 0.8F, 0.6F);
         }
         if (this.age < 13 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 5.0F);
         }
         if (this.age == 15) {
            this.lunge(0.42, 0.0);
         }
         if (this.age == 16) {
            boolean parried = this.met(3.0, 55.0F);
            this.strike(3.0, 110.0F, 1.0F, Fight.blocks(this));
            this.sound(SoundEvents.ANVIL_LAND, 0.7F, 0.6F);
            if (parried) {
               this.drop();
               this.act(REEL);
               return;
            }
         }
         if (this.age >= 30) {
            this.done(30);
         }
      }

      private void fallOver(ServerLevel level) {
         Vec3 to = this.ahead(1.0).subtract(this.position());
         if (this.age == 1) {
            this.sound(SoundEvents.WOOL_PLACE, 1.4F, 0.5F);
            this.sound(SoundEvents.CHAIN_PLACE, 1.0F, 0.5F);
         }
         ServerPlayer hunter = this.nearest();
         if (this.age < 8 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 6.0F);
         }
         if (this.age >= 8 && this.age < 22 && this.age % 3 == 0) {
            lane(level, this.getX(), this.getY(), this.getZ(), to.x, to.z, 4.0, 0.9, Floor05.WARNING);
         }
         if (this.age == 22) {
            for (ServerPlayer player : this.hunters(8.0)) {
               double dx = player.getX() - this.getX(), dz = player.getZ() - this.getZ(), f = dx * to.x + dz * to.z, side = Math.abs(dx * -to.z + dz * to.x);
               if (f > 0 && f < 4.3 && side < 1.2 && Math.abs(player.getY() - this.getY()) < 2.0 && this.burnt(player, 1.6F)) {
                  this.thrown(player, this.getX(), this.getZ(), Fight.blocks(this), 0.3);
               }
            }
            this.sound(SoundEvents.ANVIL_LAND, 1.4F, 0.45F);
            Vec3 at = this.ahead(2.2);
            level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.1, at.z, 14, 0.8, 0.05, 0.8, 0.03);
         }
         if (this.age >= 66) {
            this.done(16);
         }
      }

      @Override
      public void die(DamageSource source) {
         if (this.plate != null && !this.level().isClientSide) {
            this.plate.discard();
            this.plate = null;
         }
         super.die(source);
         this.sound(SoundEvents.CHAIN_BREAK, 1.0F, 0.6F);
         this.sound(SoundEvents.ANVIL_LAND, 0.8F, 0.55F);
      }
   }

   // ---------------------------------------------------------------- the one on the drawers

   static final class Drawn extends Floor05Dead {
      static final int DROP = FIRST, RAKE = FIRST + 1, LIE = FIRST + 2, CLIMB = FIRST + 3, SPRING = FIRST + 4, POUNCE = FIRST + 5;
      /** It hangs on the drawers. */
      static final int WALL = 0;
      static final double HANGS = 38.3;
      private int blows;
      /** Degrees round the wall it goes aside after climbing, so that it never drops from where it went up. */
      private double swerve;
      /** It has sprung back, and will leap from there. */
      private boolean crouched;
      private Vec3 from = Vec3.ZERO, to = Vec3.ZERO;

      Drawn(EntityType<? extends Drawn> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "drawn";
      }

      @Override
      protected double senses() {
         return 10.0;
      }

      @Override
      protected int waking() {
         return 16;
      }

      @Override
      protected int dying() {
         return 34;
      }

      /** On the drawers, or off them. */
      void hang(boolean on) {
         this.flag(WALL, on);
         this.setNoGravity(on);
         this.noPhysics = on;
         if (on) {
            this.setDeltaMovement(Vec3.ZERO);
         }
      }

      private boolean hanging() {
         return this.flag(WALL);
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.CHAIN_STEP, 1.4F, 1.3F);
      }

      private double angle() {
         return Floor05Tower.angle(this.stage.x(this.getX()), this.stage.z(this.getZ()));
      }

      private void cling(double t, double y) {
         Vec3 at = this.stage.world(Floor05Tower.x(t, HANGS), y, Floor05Tower.z(t, HANGS));
         this.setPos(at.x, at.y, at.z);
         float yaw = Floor05Tower.inward(t);
         this.setYRot(yaw);
         this.yBodyRot = yaw;
         this.setYHeadRot(yaw);
         this.setDeltaMovement(Vec3.ZERO);
         this.fallDistance = 0.0F;
      }

      /** Over the walk, where there are drawers to hold. */
      private boolean canClimb(ServerPlayer hunter) {
         if (this.stage == null || this.called) {
            return false;
         }
         double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ()), t = Floor05Tower.angle(x, z), r = Math.hypot(x, z);
         return r > 34 && r < 41.5 && t > 14 && t < 320 && this.stage.y(this.getY()) < 24 && Math.abs(this.stage.y(this.getY()) - Floor05Tower.walk(t)) < 3;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.act() == REEL && this.hanging()) {
            this.knocked();
         }
         if (!this.hanging() && this.isNoGravity() && this.act() != DROP && this.act() != CLIMB && this.act() != SPRING && this.act() != POUNCE) {
            // a leap broken off half way: down it comes
            this.hang(false);
         }
      }

      private void knocked() {
         this.hang(false);
         this.blows = 0;
         this.act(LIE);
         this.sound(SoundEvents.CHAIN_BREAK, 1.0F, 1.2F);
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         boolean hit = super.hurt(source, amount);
         if (hit && !this.level().isClientSide && this.isAlive() && this.hanging()) {
            this.knocked();
         }
         return hit;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.hanging()) {
            this.along(hunter);
            return;
         }
         if (this.blows >= 2 && this.canClimb(hunter)) {
            this.act(CLIMB);
            return;
         }
         if (this.blows >= 2) {
            this.act(SPRING);
            return;
         }
         if (this.crouched) {
            // it keeps its distance on all fours, round and round, and then leaps
            orbit(this, hunter, 6.5, 1.0, this.getId() % 2 == 0 ? 1 : -1);
            if (this.gap <= 0 && distance > 3.2 && distance < 10.0 && this.hasLineOfSight(hunter) && this.clear(this.position(), hunter.position(), 1.4)) {
               this.act(POUNCE);
               return;
            }
            if (this.gap <= -60) {
               this.crouched = false;
            } else if (this.gap <= 0) {
               this.gap--;
            }
         } else if (this.gap > 0 && distance < 5.0) {
            orbit(this, hunter, 3.8, 1.0, this.getId() % 2 == 0 ? 1 : -1);
         } else {
            this.stalk(hunter, 2.0, 1.0);
         }
         if (this.gap <= 0 && distance < 2.8 && Math.abs(hunter.getY() - this.getY()) < 2.0) {
            this.act(RAKE);
         }
      }

      /** Sideways over the handles, until it hangs above them. */
      private void along(ServerPlayer hunter) {
         double t = this.angle(), x = this.stage.x(hunter.getX()), z = this.stage.z(hunter.getZ()), want = Floor05Tower.angle(x, z), y = this.stage.y(this.getY());
         if (this.gap > 14) {
            want += this.swerve;
         }
         want = Math.clamp(want, 14.0, 320.0);
         double by = Math.clamp(want - t, -0.46, 0.46), high = Floor05Tower.walk(t + by) + 5.2;
         if (Floor05Tower.taken(t + by, high - 0.5, high + 1.5)) {
            high = Floor05Tower.walk(t + by) + 3.2;
         }
         this.cling(t + by, y + Math.clamp(high - y, -0.25, 0.25));
         if (this.tickCount % 5 == 0 && Math.abs(by) > 0.1) {
            this.sound(SoundEvents.CHAIN_STEP, 0.8F, 1.5F);
         }
         double r = Math.hypot(x, z), under = this.getY() - hunter.getY();
         if (this.gap <= 0 && Floor05Tower.apart(t, Floor05Tower.angle(x, z)) < 5.0 && r > 30 && r < 41.5 && under > 1.5 && under < 9.0) {
            this.act(DROP);
         } else if (this.gap <= 0 && (r < 30 || under > 9.0 || t > 316)) {
            // nobody comes near the wall any more: down after them
            this.hang(false);
            this.blows = 0;
            this.act(LIE);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         switch (act) {
            case DROP -> this.drop(level);
            case RAKE -> this.rake(level);
            case LIE -> {
               if (this.age >= 40 && (this.onGround() || this.age > 90)) {
                  this.done(12);
               }
            }
            case CLIMB -> {
               if (this.age == 1) {
                  double t = Math.clamp(this.angle(), 14.0, 320.0);
                  this.from = this.position();
                  this.to = this.stage.world(Floor05Tower.x(t, HANGS), Floor05Tower.walk(t) + 3.2, Floor05Tower.z(t, HANGS));
                  this.noPhysics = true;
                  this.setNoGravity(true);
               }
               double f = Math.min(1.0, this.age / 14.0);
               this.setPos(this.from.lerp(this.to, f));
               this.setDeltaMovement(Vec3.ZERO);
               if (this.age >= 14) {
                  this.hang(true);
                  this.blows = 0;
                  this.crouched = false;
                  this.swerve = (this.random.nextBoolean() ? 1 : -1) * (12.0 + this.random.nextDouble() * 8.0);
                  this.done(56);
               }
            }
            case SPRING -> this.spring(level);
            case POUNCE -> this.pounce(level);
            default -> this.done(10);
         }
      }

      /** Free air all the way of a leap this high. */
      private boolean clear(Vec3 from, Vec3 to, double high) {
         for (int i = 1; i <= 7; i++) {
            double f = i / 8.0;
            Vec3 by = from.lerp(to, f).add(0, 4 * high * f * (1 - f) + 0.3, 0).subtract(this.position());
            if (!this.level().noBlockCollision(this, this.getBoundingBox().move(by).deflate(0.1))) {
               return false;
            }
         }
         return true;
      }

      private void leap(double f, double high) {
         this.setPos(this.from.x + (this.to.x - this.from.x) * f, this.from.y + (this.to.y - this.from.y) * f + 4 * high * f * (1 - f), this.from.z + (this.to.z - this.from.z) * f);
         this.setDeltaMovement(Vec3.ZERO);
         this.fallDistance = 0.0F;
      }

      /** Where there are no drawers to climb it springs back out of reach instead. */
      private void spring(ServerLevel level) {
         ServerPlayer hunter = this.nearest();
         if (this.age == 1) {
            this.blows = 0;
            this.crouched = true;
            this.from = this.position();
            this.to = null;
            this.sound(SoundEvents.WARDEN_SNIFF, 0.6F, 1.6F);
            double away = hunter == null ? Math.toRadians(this.getYRot() - 90.0F) : Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX());
            for (int i = 0; i < 7 && this.to == null; i++) {
               double a = away + (i + 1) / 2 * 0.5 * (i % 2 == 0 ? 1 : -1);
               for (double d = 5.5; d > 2.0 && this.to == null; d -= 1.5) {
                  Vec3 there = this.from.add(Math.cos(a) * d, 0, Math.sin(a) * d);
                  if (this.footing(there.x, there.z) && this.clear(this.from, there, 0.8)) {
                     this.to = there;
                  }
               }
            }
            if (this.to == null) {
               // cornered: then it fights on where it is
               this.to = this.from;
               this.done(14);
               return;
            }
         }
         if (hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 12.0F);
         }
         if (this.age == 7) {
            this.setNoGravity(true);
            this.sound(SoundEvents.BONE_BLOCK_BREAK, 0.9F, 1.4F);
         }
         if (this.age >= 7 && this.age <= 16) {
            this.leap(Math.min(1.0, (this.age - 6) / 10.0), 0.8);
         }
         if (this.age == 16) {
            this.hang(false);
            this.sound(SoundEvents.CHAIN_STEP, 1.0F, 1.2F);
         }
         if (this.age >= 26) {
            this.done(34);
         }
      }

      /** From all fours, over whatever is between, onto the place that is marked. */
      private void pounce(ServerLevel level) {
         ServerPlayer hunter = this.nearest();
         if (this.age == 1) {
            this.crouched = false;
            this.from = this.position();
            this.to = hunter == null ? this.from : hunter.position();
            this.sound(SoundEvents.WARDEN_SNIFF, 1.0F, 1.4F);
            this.sound(SoundEvents.CHAIN_STEP, 1.2F, 0.9F);
            this.mark(this.to.x, this.to.y, this.to.z, 1.4, 19, 0.0F, Floor05.WARNING, () -> this.landing(this.to, 1.4, 0.9F));
         }
         this.face(this.to.x, this.to.z, 14.0F);
         if (this.age == 12) {
            this.from = this.position();
            this.setNoGravity(true);
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.9F, 0.8F);
         }
         if (this.age >= 12 && this.age <= 20) {
            this.leap(Math.min(1.0, (this.age - 11) / 9.0), 1.4);
         }
         if (this.age == 20) {
            this.hang(false);
            this.sound(SoundEvents.BONE_BLOCK_BREAK, 1.2F, 0.7F);
         }
         if (this.age >= 32) {
            this.done(12);
         }
      }

      private void landing(Vec3 at, double radius, float power) {
         // broken off in the air: nothing lands there
         if (this.act() == DROP || this.act() == POUNCE) {
            this.blast(at.x, at.y, at.z, radius * WIDER, power, Fight.blocks(this));
         }
      }

      private void drop(ServerLevel level) {
         ServerPlayer hunter = this.nearest();
         if (this.age == 1) {
            this.from = this.position();
            this.to = hunter == null ? this.ahead(2.0) : hunter.position();
            this.sound(SoundEvents.BARREL_OPEN, 1.2F, 0.7F);
            level.sendParticles(ParticleTypes.WHITE_ASH, this.getX(), this.getY(), this.getZ(), 24, 0.6, 0.3, 0.6, 0.0);
            this.mark(this.to.x, this.to.y, this.to.z, 1.6, 20, 0.0F, Floor05.WARNING, () -> this.landing(this.to, 1.6, 1.0F));
            this.noPhysics = true;
            this.setNoGravity(true);
         }
         if (this.age >= 13) {
            double f = Math.min(1.0, (this.age - 12) / 8.0);
            this.flag(WALL, false);
            this.setPos(this.from.x + (this.to.x - this.from.x) * f, this.from.y + (this.to.y - this.from.y) * f * f + (1 - f) * f * 1.2, this.from.z + (this.to.z - this.from.z) * f);
            this.setDeltaMovement(Vec3.ZERO);
            this.face(this.to.x, this.to.z, 40.0F);
         }
         if (this.age == 20) {
            this.hang(false);
            this.fallDistance = 0.0F;
            this.blows = 0;
            this.sound(SoundEvents.BONE_BLOCK_BREAK, 1.2F, 0.6F);
         }
         if (this.age >= 32) {
            this.done(8);
         }
      }

      private void rake(ServerLevel level) {
         ServerPlayer hunter = this.nearest();
         if (this.age == 1) {
            this.sound(SoundEvents.WARDEN_SNIFF, 0.7F, 1.8F);
         }
         if (this.age < 11 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 9.0F);
         }
         if (this.age == 12 || this.age == 24) {
            boolean parried = this.met(2.8, 60.0F);
            for (ServerPlayer player : this.strike(2.8, 120.0F, 0.7F, Fight.blocks(this) * (this.age == 12 ? 0.3 : 1.0))) {
               if (this.age == 24) {
                  // what is under its nails has been dead a long time
                  Wounds.add(player, Wounds.Kind.ROT, this, 1);
               }
            }
            Vec3 at = this.ahead(1.4);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, at.x, at.y + 0.9, at.z, 1, 0, 0, 0, 0);
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, 1.4F);
            if (parried) {
               this.blows++;
               this.done(30);
               return;
            }
         }
         if (this.age >= 34) {
            this.blows++;
            this.done(16);
         }
      }

      @Override
      public void die(DamageSource source) {
         this.hang(false);
         super.die(source);
         this.sound(SoundEvents.BONE_BLOCK_BREAK, 1.2F, 1.3F);
      }
   }

   // ---------------------------------------------------------------- the one who keeps them up

   static final class Vigil extends Floor05Dead {
      static final int WAX = FIRST, HUSH = FIRST + 1, SPILL = FIRST + 2;
      /** How many coats of wax hold a hunter, how long each lasts, and for how long they are held. */
      private static final int COATS = 3, LASTS = 200, HARD = 30;
      /** How far the Hush reaches. */
      private static final double HUSHED = 6.0 * WIDER;

      private static final class Coat {
         int count;
         long until;
      }

      private static final Map<UUID, Coat> WAXED = new HashMap<>();
      private int hushAgain;
      private boolean spill;

      Vigil(EntityType<? extends Vigil> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "vigil";
      }

      @Override
      protected double senses() {
         return 16.0;
      }

      @Override
      protected int waking() {
         return 30;
      }

      @Override
      protected int dying() {
         return 50;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (!this.asleep() && this.act() != HUSH && this.tickCount % 45 == 0) {
            this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.3F, 0.5F);
         }
         if (this.tickCount % 10 == 0 && !WAXED.isEmpty()) {
            long now = level.getGameTime();
            WAXED.values().removeIf(coat -> now > coat.until || coat.until - now > LASTS);
            for (ServerPlayer player : this.hunters(40.0)) {
               Coat coat = WAXED.get(player.getUUID());
               if (coat != null && coat.count > 0) {
                  // the wax on them can be seen, more with every coat
                  level.sendParticles(ParticleTypes.FALLING_HONEY, player.getX(), player.getY() + 0.3 + 0.4 * coat.count, player.getZ(), 3 * coat.count, 0.3, 0.2, 0.3, 0.0);
               }
            }
         }
      }

      /** Hot wax on a hunter: slow with each coat, and with the third it sets. */
      private void coat(ServerLevel level, ServerPlayer player) {
         player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1), this);
         Coat coat = WAXED.computeIfAbsent(player.getUUID(), id -> new Coat());
         coat.count++;
         coat.until = level.getGameTime() + LASTS;
         player.displayClientMessage(net.minecraft.network.chat.Component.translatable(coat.count >= COATS ? "floor05.wax.hard" : "floor05.wax", coat.count, COATS), true);
         if (coat.count >= COATS) {
            WAXED.remove(player.getUUID());
            Wounds.root(player, HARD);
            Fx.shards(level, player.getX(), player.getY() + 0.5, player.getZ(), 26, 0.45, 0.12, 0xE9DDB8);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.CALCITE_PLACE, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.6F);
         }
      }

      /** A place wax will fall on. */
      private void wax(ServerLevel level, Vec3 at, double radius, int ticks, float power) {
         this.mark(at.x, at.y, at.z, radius, ticks, 0.0F, Floor05.WARNING, () -> {
            level.playSound(null, at.x, at.y, at.z, SoundEvents.HONEY_BLOCK_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, 0.6F);
            level.sendParticles(ParticleTypes.FALLING_HONEY, at.x, at.y + 1.0, at.z, (int)(radius * 14), radius * 0.5, 0.6, radius * 0.5, 0.0);
            for (ServerPlayer player : this.blast(at.x, at.y, at.z, radius * WIDER, power, Fight.blocks(this) * 0.4)) {
               this.coat(level, player);
            }
         });
      }

      /** The nearest of the garrison still on their feet, not another flame. */
      private FloorMob fellow() {
         FloorMob best = null;
         for (int group = 0; this.stage != null && group <= 4; group++) {
            for (FloorMob mob : this.stage.group(group)) {
               if (!(mob instanceof Vigil) && !mob.asleep() && mob.distanceToSqr(this) < 24.0 * 24.0 && (best == null || mob.distanceToSqr(this) < best.distanceToSqr(this))) {
                  best = mob;
               }
            }
         }
         return best;
      }

      /** Behind one of its own, four blocks further from the hunter than they are. */
      private boolean behind(FloorMob fellow, ServerPlayer hunter) {
         Vec3 spot;
         if (this.stage.y(this.getY()) > 1.0) {
            double t = Floor05Tower.angle(this.stage.x(fellow.getX()), this.stage.z(fellow.getZ())), h = Floor05Tower.angle(this.stage.x(hunter.getX()), this.stage.z(hunter.getZ()));
            t = Math.clamp(t + (h < t ? 7 : -7), 14, 326);
            spot = this.stage.world(Floor05Tower.x(t, 37.6), Floor05Tower.walk(t), Floor05Tower.z(t, 37.6));
         } else {
            double x = fellow.getX() - hunter.getX(), z = fellow.getZ() - hunter.getZ(), l = Math.max(0.2, Math.hypot(x, z));
            double fx = this.stage.x(fellow.getX() + x / l * 4.0), fz = this.stage.z(fellow.getZ() + z / l * 4.0), r = Math.hypot(fx, fz);
            if (r > 32.0) {
               fx *= 32.0 / r;
               fz *= 32.0 / r;
            }
            spot = this.stage.world(fx, 0, fz);
         }
         if (Math.hypot(spot.x - this.getX(), spot.z - this.getZ()) < 2.0) {
            return false;
         }
         if (this.tickCount % 10 == 0 || this.getNavigation().isDone()) {
            this.getNavigation().moveTo(spot.x, spot.y, spot.z, 1.15);
         }
         return true;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         FloorMob fellow = distance < 6.0 ? null : this.fellow();
         if (fellow != null && fellow.distanceToSqr(this) < 24.0 * 24.0) {
            if (!this.behind(fellow, hunter)) {
               this.getNavigation().stop();
               this.face(hunter.getX(), hunter.getZ(), 10.0F);
            }
         } else if (distance < 9.0 && this.tickCount % 10 == 0) {
            double d = Math.max(0.1, distance), x = this.getX() + (this.getX() - hunter.getX()) / d * 6.0, z = this.getZ() + (this.getZ() - hunter.getZ()) / d * 6.0, y = this.getY();
            if (this.stage != null) {
               double fx = this.stage.x(x), fz = this.stage.z(z), r = Math.hypot(fx, fz);
               if (this.stage.y(y) > 1.0) {
                  // on the walk it gives way along it
                  double t = Floor05Tower.angle(this.stage.x(this.getX()), this.stage.z(this.getZ())), h = Floor05Tower.angle(this.stage.x(hunter.getX()), this.stage.z(hunter.getZ()));
                  t = Math.clamp(t + (h < t ? 9 : -9), 14, 326);
                  Vec3 at = this.stage.world(Floor05Tower.x(t, 37.6), Floor05Tower.walk(t), Floor05Tower.z(t, 37.6));
                  x = at.x;
                  y = at.y;
                  z = at.z;
               } else if (r > 33) {
                  // round the floor rather than into a corner
                  Vec3 at = this.stage.world(fx / r * 31 - fz / r * 6, 0, fz / r * 31 + fx / r * 6);
                  x = at.x;
                  z = at.z;
               }
            }
            this.getNavigation().moveTo(x, y, z, 1.1);
         } else if (distance > 14.0) {
            this.stalk(hunter, 13.0, 1.0);
         } else if (distance >= 9.0) {
            this.getNavigation().stop();
            this.face(hunter.getX(), hunter.getZ(), 10.0F);
         }
         if (this.gap > 0) {
            return;
         }
         if (distance < 5.0 && this.tickCount >= this.hushAgain) {
            this.hushAgain = this.tickCount + 160;
            this.act(HUSH);
         } else if (distance < 16.0 && Math.abs(hunter.getY() - this.getY()) < 6.0) {
            // one large pool, or three small ones that walk
            this.spill = !this.spill;
            this.act(this.spill ? WAX : SPILL);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act == WAX) {
            if (this.age == 1 && hunter != null) {
               this.sound(SoundEvents.LAVA_EXTINGUISH, 0.7F, 0.7F);
               this.wax(level, hunter.position(), 2.2, 20, 0.8F);
            }
            if (hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 8.0F);
            }
            if (this.age >= 32) {
               this.done(48);
            }
            return;
         }
         if (act == SPILL) {
            this.spill(level, hunter);
            return;
         }
         if (this.age == 1) {
            this.sound(SoundEvents.BEACON_DEACTIVATE, 0.8F, 1.6F);
         }
         if (this.age < 24 && this.age % 3 == 0) {
            circle(level, this.getX(), this.getY() + 0.15, this.getZ(), HUSHED, Floor05.WARNING, 52);
         }
         if (this.age == 24) {
            this.blast(this.getX(), this.getY(), this.getZ(), HUSHED, 0.5F, 5.0);
            Fx.ring(level, this.getX(), this.getY() + 0.4, this.getZ(), Floor05.TURQUOISE);
            this.sound(SoundEvents.AMETHYST_BLOCK_BREAK, 1.6F, 0.5F);
         }
         if (this.age >= 38) {
            this.done(30);
         }
      }

      /** The bowl swings left, right and forward, and each time some of it goes over the rim: before them, on them, behind them. */
      private void spill(ServerLevel level, ServerPlayer hunter) {
         if (this.age == 1) {
            this.sound(SoundEvents.LAVA_EXTINGUISH, 0.7F, 1.1F);
            if (hunter != null) {
               double x = hunter.getX() - this.getX(), z = hunter.getZ() - this.getZ(), l = Math.max(0.2, Math.hypot(x, z));
               for (int i = 0; i < 3; i++) {
                  double by = (i - 1) * 2.8;
                  this.wax(level, hunter.position().add(x / l * by, 0, z / l * by), 1.4, 16 + i * 8, 0.5F);
               }
            }
         }
         if (this.age == 12 || this.age == 20 || this.age == 28) {
            this.sound(SoundEvents.HONEY_BLOCK_SLIDE, 1.2F, 0.8F);
         }
         if (hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 5.0F);
         }
         if (this.age >= 44) {
            this.done(48);
         }
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         this.sound(SoundEvents.CANDLE_EXTINGUISH, 1.6F, 0.6F);
      }
   }
}
