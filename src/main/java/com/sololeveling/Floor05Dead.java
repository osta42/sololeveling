package com.sololeveling;

import java.util.List;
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
import net.minecraft.world.level.Level;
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
      for (ServerPlayer player : level.players()) {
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
      static final int SHOVE = FIRST, FALL = FIRST + 1;
      /** It has let go of its tray. */
      static final int DROPPED = 0;
      private int without, fallAgain;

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
         if (this.flag(DROPPED) || this.act() == FALL || this.act() == REEL || source.getEntity() == null) {
            return false;
         }
         Vec3 from = source.getEntity().position();
         float to = (float)Math.toDegrees(Mth.atan2(from.z - this.getZ(), from.x - this.getX())) - 90.0F;
         return Math.abs(Mth.wrapDegrees(to - this.getYRot())) < 65.0F;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (this.level() instanceof ServerLevel level && this.covered(source)) {
            boolean hit = super.hurt(source, amount * 0.2F);
            if (hit) {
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
         this.stalk(hunter, 2.3, 1.0);
         if (distance < 6.0) {
            this.face(hunter.getX(), hunter.getZ(), 7.0F);
         }
         if (this.gap > 0 || Math.abs(hunter.getY() - this.getY()) > 2.5) {
            return;
         }
         if (distance < 4.0 && this.tickCount >= this.fallAgain && this.random.nextInt(3) == 0) {
            this.fallAgain = this.tickCount + 140;
            this.act(FALL);
         } else if (distance < 3.0) {
            this.act(SHOVE);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (act == SHOVE) {
            this.shove(level);
         } else {
            this.fallOver(level);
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
            boolean parried = false;
            for (ServerPlayer player : this.hunters(6.0)) {
               if (flat(this.getX(), this.getZ(), player) <= 3.4 && this.off(player) <= 55.0F) {
                  parried |= guarding(player);
               }
            }
            this.swing(3.0, 110.0F, 1.0F);
            this.sound(SoundEvents.ANVIL_LAND, 0.7F, 0.6F);
            for (ServerPlayer player : this.hunters(6.0)) {
               if (!parried && flat(this.getX(), this.getZ(), player) <= 3.4 && this.off(player) <= 55.0F) {
                  this.along(player);
               }
            }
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

      /** Throws them back three blocks; on the walk along it, never over the rail. */
      private void along(ServerPlayer player) {
         Vec3 to = this.ahead(1.0).subtract(this.position());
         double x = this.stage == null ? 0 : this.stage.x(player.getX()), z = this.stage == null ? 0 : this.stage.z(player.getZ()), r = Math.hypot(x, z);
         if (r > 33.0 && r < 41.5 && this.stage.y(player.getY()) > 0.6) {
            double tx = -z / r, tz = x / r, d = to.x * tx + to.z * tz;
            d = Math.abs(d) < 0.3 ? 0.3 : Math.abs(d);
            double way = to.x * tx + to.z * tz < 0 ? -1 : 1;
            to = new Vec3(tx * way * Math.min(1, d + 0.3), 0, tz * way * Math.min(1, d + 0.3));
         }
         push(player, to.x * 0.85, 0.28, to.z * 0.85);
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
               if (f > 0 && f < 4.3 && side < 1.2 && Math.abs(player.getY() - this.getY()) < 2.0) {
                  this.burnt(player, 1.6F);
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
         super.die(source);
         this.sound(SoundEvents.CHAIN_BREAK, 1.0F, 0.6F);
         this.sound(SoundEvents.ANVIL_LAND, 0.8F, 0.55F);
      }
   }

   // ---------------------------------------------------------------- the one on the drawers

   static final class Drawn extends Floor05Dead {
      static final int DROP = FIRST, RAKE = FIRST + 1, LIE = FIRST + 2, CLIMB = FIRST + 3;
      /** It hangs on the drawers. */
      static final int WALL = 0;
      static final double HANGS = 38.3;
      private int blows;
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
         this.stalk(hunter, 2.0, 1.0);
         if (this.gap <= 0 && distance < 2.8 && Math.abs(hunter.getY() - this.getY()) < 2.0) {
            this.act(RAKE);
         }
      }

      /** Sideways over the handles, until it hangs above them. */
      private void along(ServerPlayer hunter) {
         double t = this.angle(), x = this.stage.x(hunter.getX()), z = this.stage.z(hunter.getZ()), want = Floor05Tower.angle(x, z), y = this.stage.y(this.getY());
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
                  this.done(46);
               }
            }
            default -> this.done(10);
         }
      }

      private void drop(ServerLevel level) {
         ServerPlayer hunter = this.nearest();
         if (this.age == 1) {
            this.from = this.position();
            this.to = hunter == null ? this.ahead(2.0) : hunter.position();
            this.sound(SoundEvents.BARREL_OPEN, 1.2F, 0.7F);
            level.sendParticles(ParticleTypes.WHITE_ASH, this.getX(), this.getY(), this.getZ(), 24, 0.6, 0.3, 0.6, 0.0);
            this.mark(this.to.x, this.to.y, this.to.z, 1.6, 20, 1.0F, Floor05.WARNING, null);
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
            boolean parried = this.hunters(5.0).stream().anyMatch(p -> flat(this.getX(), this.getZ(), p) <= 3.2 && this.off(p) <= 60.0F && guarding(p));
            this.swing(2.8, 120.0F, 0.7F);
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
      static final int WAX = FIRST, HUSH = FIRST + 1;
      private int hushAgain;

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
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (distance < 9.0 && this.tickCount % 10 == 0) {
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
            this.act(WAX);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act == WAX) {
            if (this.age == 1 && hunter != null) {
               this.sound(SoundEvents.LAVA_EXTINGUISH, 0.7F, 0.7F);
               Vec3 at = hunter.position();
               this.mark(at.x, at.y, at.z, 2.2, 20, 0.8F, Floor05.WARNING, () -> {
                  level.playSound(null, at.x, at.y, at.z, SoundEvents.HONEY_BLOCK_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, 0.6F);
                  level.sendParticles(ParticleTypes.FALLING_HONEY, at.x, at.y + 1.0, at.z, 30, 1.0, 0.6, 1.0, 0.0);
                  for (ServerPlayer player : this.hunters(40.0)) {
                     if (flat(at.x, at.z, player) <= 2.5 && Math.abs(player.getY() - at.y) < 2.5) {
                        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1), this);
                     }
                  }
               });
            }
            if (hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 8.0F);
            }
            if (this.age >= 32) {
               this.done(48);
            }
            return;
         }
         if (this.age == 1) {
            this.sound(SoundEvents.BEACON_DEACTIVATE, 0.8F, 1.6F);
         }
         if (this.age < 24 && this.age % 3 == 0) {
            circle(level, this.getX(), this.getY() + 0.15, this.getZ(), 6.0, Floor05.WARNING, 40);
         }
         if (this.age == 24) {
            for (ServerPlayer player : this.hunters(9.0)) {
               double d = flat(this.getX(), this.getZ(), player);
               if (d <= 6.3 && Math.abs(player.getY() - this.getY()) < 3.0 && this.burnt(player, 0.5F)) {
                  double by = 1.05 / Math.max(0.2, d);
                  push(player, (player.getX() - this.getX()) * by, 0.35, (player.getZ() - this.getZ()) * by);
               }
            }
            Fx.ring(level, this.getX(), this.getY() + 0.4, this.getZ(), Floor05.TURQUOISE);
            this.sound(SoundEvents.AMETHYST_BLOCK_BREAK, 1.6F, 0.5F);
         }
         if (this.age >= 38) {
            this.done(30);
         }
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         this.sound(SoundEvents.CANDLE_EXTINGUISH, 1.6F, 0.6F);
      }
   }
}
