package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** What lives on Kite Hill. The wind carries it as it carries hunters, by its weight, and it knows which way that is. */
public abstract class GateE6Beast extends FloorMob {
   private boolean struck;
   private int side = this.getRandom().nextBoolean() ? 1 : -1;
   protected final Set<UUID> hit = new HashSet<>();

   protected GateE6Beast(EntityType<? extends GateE6Beast> type, Level level) {
      super(type, level);
   }

   /** How far the wind carries it, where a hunter is 1. */
   protected abstract double heft();

   /** One tick of an attack of its own. */
   protected abstract void trick(ServerLevel level, int act);

   // ---------------------------------------------------------------- the wind

   protected GateE6.Hill hill() {
      return this.stage instanceof GateStage gate ? GateE6.hill(gate) : null;
   }

   /** How hard a gust blows on it now, 0 to 1. */
   protected double wind() {
      GateE6.Hill hill = this.hill();
      return hill == null ? 0.0 : hill.feels(this);
   }

   /** How far a hunter is down the wind from it: 1 straight before the wind, -1 straight against it. */
   protected double before(ServerPlayer hunter) {
      GateE6.Hill hill = this.hill();
      double x = hunter.getX() - this.getX(), z = hunter.getZ() - this.getZ(), far = Math.hypot(x, z);
      return hill == null || far < 0.3 ? 0.0 : (x * GateE6Wind.wx(hill.way) + z * GateE6Wind.wz(hill.way)) / far;
   }

   /** Moved by its own will just now: the wind leaves it alone. */
   protected boolean flying() {
      return false;
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      GateE6.Hill hill = this.hill();
      if (hill == null || this.asleep() || this.flying()) {
         return;
      }
      double feels = hill.feels(this) * this.heft();
      if (feels > 0.02) {
         double wx = GateE6Wind.wx(hill.way), wz = GateE6Wind.wz(hill.way);
         Vec3 now = this.getDeltaMovement();
         double more = GateE6Wind.push(feels, this.onGround(), now.x * wx + now.z * wz);
         this.setDeltaMovement(now.x + wx * more, now.y, now.z + wz * more);
         this.hasImpulse = true;
         if (this.horizontalCollision && feels > 0.5) {
            this.slammed();
         }
      }
   }

   /** The wind presses it against something. */
   protected void slammed() {
   }

   /** Whether one of the standing stones is beside it. */
   protected boolean atStone() {
      if (this.stage instanceof GateStage gate) {
         for (double[] stone : GateE6Place.STONES[gate.arrangement]) {
            if (Math.hypot(this.stage.x(this.getX()) - stone[0], this.stage.z(this.getZ()) - stone[1]) < 2.6) {
               return true;
            }
         }
      }
      return false;
   }

   /** What a blow counts for, by the wind and by how it lies. */
   protected float eased(DamageSource source, float amount) {
      GateE6.Hill hill = this.hill();
      return hill == null ? amount : hill.backed(this, source, amount);
   }

   // ---------------------------------------------------------------- the company

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && this.asleep()) {
         this.struck = true;
      }
      return super.hurt(source, this.level().isClientSide ? amount : this.eased(source, amount));
   }

   /** Never more awake than the stage wants: the rest of a group that is struck sleep on until there is room. */
   @Override
   public void rouse() {
      if (this.struck || !(this.stage instanceof GateStage gate) || !this.asleep() || gate.awake() < gate.most()) {
         super.rouse();
      }
   }

   /** Whether another may begin an attack: never more than two at a time. */
   protected boolean turn() {
      int busy = 0;
      for (GateE6Beast one : this.level().getEntitiesOfClass(GateE6Beast.class, this.getBoundingBox().inflate(24.0))) {
         if (one != this && one.isAlive() && one.act() >= FIRST && one.act() != Tatter.TORN) {
            busy++;
         }
      }
      return busy < 2;
   }

   /** Walks round a hunter at this distance; with a gust on its way it makes for the side the wind comes from. */
   protected void circle(ServerPlayer hunter, double near, double speed) {
      if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
         GateE6.Hill hill = this.hill();
         double a = Mth.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX());
         if (hill != null && hill.coming()) {
            double up = Math.atan2(-GateE6Wind.wz(hill.way), -GateE6Wind.wx(hill.way)), by = Mth.wrapDegrees(Math.toDegrees(up - a));
            this.side = by >= 0.0 ? 1 : -1;
            if (Math.abs(by) < 45.0) {
               a = up - this.side * 0.7;
            }
         }
         for (int tries = 0; tries < 2; tries++) {
            double x = hunter.getX() + Math.cos(a + this.side * 0.7) * near, z = hunter.getZ() + Math.sin(a + this.side * 0.7) * near;
            if (this.free(x, z) && this.getNavigation().moveTo(x, hunter.getY(), z, speed)) {
               break;
            }
            this.side = -this.side;
         }
      }
      this.getLookControl().setLookAt(hunter, 30.0F, 30.0F);
   }

   protected boolean free(double x, double z) {
      return !(this.stage instanceof GateStage gate) || GateE6Place.free(this.stage.x(x), this.stage.z(z), gate.arrangement);
   }

   /** A place in the world on the ground of the hill, given in the world's x and z. */
   protected Vec3 onHill(double x, double z) {
      return this.stage == null ? new Vec3(x, this.getY(), z) : this.stage.world(this.stage.x(x), GateE6Place.feet(this.stage.x(x), this.stage.z(z)), this.stage.z(z));
   }

   /** The body itself strikes whoever it runs into, each once in an attack. */
   protected void ram(double reach, float power) {
      for (ServerPlayer player : this.hunters(reach + 3.0)) {
         if (!this.hit.contains(player.getUUID()) && flat(this.getX(), this.getZ(), player) <= reach && Math.abs(player.getY() - this.getY()) < 2.4) {
            this.hit.add(player.getUUID());
            if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
               Fight.throwBack(player, this.getX(), this.getZ(), this.throwing(), 0.34);
            }
         }
      }
   }

   @Override
   protected final void attack(ServerLevel level, int act) {
      this.trick(level, act);
   }

   @Override
   protected int waking() {
      return 24;
   }

   @Override
   protected int dying() {
      return 26;
   }

   // ================================================================ the Tatter

   /** A kite that fell and got up again: it lives on the wind, and a stone is the end of it. */
   public static final class Tatter extends GateE6Beast {
      public static final int SWOOP = FIRST, FLAP = FIRST + 1, TORN = FIRST + 2;
      /** Flags: this swoop has the wind behind it; it holds on against the wind. */
      public static final int LONG = 0, CLINGS = 1;
      private int lastTorn = -200;

      public Tatter(EntityType<? extends Tatter> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "tatter";
      }

      @Override
      protected double heft() {
         return this.act() == TORN ? 0.3 : 1.5;
      }

      @Override
      protected boolean flying() {
         return this.act() == SWOOP && this.age >= 14;
      }

      @Override
      protected float eased(DamageSource source, float amount) {
         return super.eased(source, this.act() == TORN ? amount * 1.5F : amount);
      }

      @Override
      protected void slammed() {
         if (this.act() != WAKE && this.atStone()) {
            this.tear();
         }
      }

      private void tear() {
         if (this.act() == TORN || this.tickCount - this.lastTorn < 160) {
            return;
         }
         this.lastTorn = this.tickCount;
         this.act(TORN);
         this.setDeltaMovement(Vec3.ZERO);
         this.sound(SoundEvents.BAMBOO_BREAK, 1.6F, 0.7F);
         this.sound(SoundEvents.WOOL_BREAK, 1.6F, 0.8F);
         if (this.level() instanceof ServerLevel level) {
            Fx.shards(level, this.getX(), this.getY() + 1.0, this.getZ(), 14, 0.5, 0.3, 0xF08030);
         }
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         ServerPlayer hunter = this.act() == REST ? this.nearest() : null;
         this.flag(CLINGS, hunter != null && this.wind() > 0.35 && this.before(hunter) < 0.2);
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.BOOK_PAGE_TURN, 1.6F, 0.6F);
         this.sound(SoundEvents.WOOL_PLACE, 1.2F, 1.4F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         double wind = this.wind(), before = this.before(hunter);
         if (wind > 0.35 && before < 0.2) {
            this.getNavigation().stop();
            this.face(hunter.getX(), hunter.getZ(), 8.0F);
            return;
         }
         if (wind > 0.35 && before > 0.6 && distance > 2.5 && distance < 13.0 && this.gap <= 14 && this.turn() && this.hasLineOfSight(hunter)) {
            this.swoop(true);
            return;
         }
         if (this.gap <= 0 && this.turn()) {
            if (distance < 2.5) {
               this.act(FLAP);
               return;
            }
            if (distance < 7.0 && this.hasLineOfSight(hunter)) {
               this.swoop(false);
               return;
            }
            this.stalk(hunter, 2.2, 1.1);
            return;
         }
         this.circle(hunter, 4.8, 1.0);
      }

      private void swoop(boolean far) {
         this.hit.clear();
         this.flag(LONG, far);
         this.act(SWOOP);
      }

      @Override
      protected void trick(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act == TORN) {
            this.getNavigation().stop();
            if (this.age >= 60) {
               this.done(14);
            }
            return;
         }
         if (act == FLAP) {
            if (this.age == 1) {
               this.sound(SoundEvents.WOOL_HIT, 1.2F, 1.4F);
            }
            if (hunter != null && this.age < 10) {
               this.face(hunter.getX(), hunter.getZ(), 12.0F);
            }
            if (this.age == 10 || this.age == 16) {
               this.lunge(0.2, 0.0);
               this.swing(2.4, 100.0F, 0.5F);
               this.sound(SoundEvents.PLAYER_ATTACK_WEAK, 1.0F, 1.5F);
               this.sound(SoundEvents.WOOL_HIT, 1.2F, 1.2F);
            }
            if (this.age >= 30) {
               this.done(20 + this.getRandom().nextInt(12));
            }
            return;
         }
         boolean far = this.flag(LONG);
         if (this.age == 1) {
            this.getNavigation().stop();
            this.sound(SoundEvents.BOOK_PAGE_TURN, 1.8F, 0.5F);
            this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.4F, 0.7F);
         }
         if (hunter != null && this.age < 12) {
            this.face(hunter.getX(), hunter.getZ(), 11.0F);
         }
         if (this.age == 14) {
            this.sound(SoundEvents.ELYTRA_FLYING, 0.35F, 2.0F);
         }
         int ends = far ? 28 : 21;
         if (this.age >= 14 && this.age <= ends) {
            Vec3 to = this.ahead(1.0).subtract(this.position());
            double speed = 0.86;
            this.setDeltaMovement(to.x * speed, Math.min(0.0, this.getDeltaMovement().y), to.z * speed);
            this.hasImpulse = true;
            this.ram(1.5, far ? 1.0F : 0.8F);
            if (this.horizontalCollision && this.age > 15 && this.atStone()) {
               this.tear();
               return;
            }
         }
         if (this.age >= ends + 18) {
            this.done(30 + this.getRandom().nextInt(16));
         }
      }
   }

   // ================================================================ the Sailhare

   /** A tall hare that has learned what its ears are for. */
   public static final class Sailhare extends GateE6Beast {
      public static final int BOUND = FIRST, KICK = FIRST + 1;
      private static final int CROUCH = 15, LANDS = 32;
      private Vec3 from, to;

      public Sailhare(EntityType<? extends Sailhare> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "sailhare";
      }

      @Override
      protected double heft() {
         return 1.0;
      }

      @Override
      protected boolean flying() {
         return this.act() == BOUND && this.age >= CROUCH;
      }

      @Override
      protected double throwing() {
         return this.act() == KICK ? 4.0 : super.throwing();
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.RABBIT_AMBIENT, 1.8F, 0.5F);
         this.sound(SoundEvents.GRASS_BREAK, 1.2F, 0.8F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean carried = this.wind() > 0.3 && this.before(hunter) > 0.5;
         if ((this.gap <= 0 || carried && this.gap <= 14) && this.turn()) {
            if (distance > 3.2 && distance < (carried ? 14.0 : 8.0) && this.hasLineOfSight(hunter)) {
               this.act(BOUND);
               return;
            }
            if (distance < 2.6) {
               this.act(KICK);
               return;
            }
            this.stalk(hunter, 2.2, 1.2);
            return;
         }
         this.circle(hunter, 6.0, 1.15);
      }

      @Override
      protected void trick(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act == KICK) {
            if (this.age == 1) {
               this.sound(SoundEvents.GRASS_BREAK, 1.4F, 0.6F);
               this.sound(SoundEvents.RABBIT_AMBIENT, 1.4F, 0.6F);
            }
            if (hunter != null && this.age < 9) {
               this.face(hunter.getX(), hunter.getZ(), 12.0F);
            }
            if (this.age == 12) {
               this.swing(2.9, 100.0F, 0.8F);
               this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.2F, 1.2F);
            }
            if (this.age >= 28) {
               this.done(24 + this.getRandom().nextInt(12));
            }
            return;
         }
         if (this.age == 1) {
            if (hunter == null) {
               this.done(10);
               return;
            }
            this.getNavigation().stop();
            this.from = this.position();
            this.to = this.onHill(hunter.getX(), hunter.getZ());
            this.face(this.to.x, this.to.z, 360.0F);
            this.mark(this.to.x, this.to.y, this.to.z, 1.2, LANDS, 1.1F, GateE6.VIOLET, () -> this.sound(SoundEvents.RABBIT_JUMP, 2.0F, 0.5F));
            this.sound(SoundEvents.RABBIT_HURT, 1.2F, 0.6F);
            this.sound(SoundEvents.WOOL_PLACE, 1.6F, 0.8F);
         }
         if (this.age == CROUCH) {
            this.sound(SoundEvents.GOAT_LONG_JUMP, 1.4F, 1.3F);
            this.from = this.position();
         }
         if (this.from != null && this.age >= CROUCH && this.age <= LANDS) {
            double u = (this.age - CROUCH + 1) / (double)(LANDS - CROUCH + 1), up = (2.4 + 0.12 * this.from.distanceTo(this.to)) * 4.0 * u * (1.0 - u);
            Vec3 at = new Vec3(this.from.x + (this.to.x - this.from.x) * u, this.from.y + (this.to.y - this.from.y) * u + up, this.from.z + (this.to.z - this.from.z) * u);
            this.setDeltaMovement(at.subtract(this.position()));
            this.hasImpulse = true;
            this.fallDistance = 0.0F;
         }
         if (this.age >= LANDS + 18) {
            this.done(30 + this.getRandom().nextInt(18));
         }
      }
   }

   // ================================================================ the Thistleback

   /** Broad, slow and cross. The wind hardly moves it, but it carries what falls off its back. */
   public static final class Thistleback extends GateE6Beast {
      public static final int BUTT = FIRST, SHAKE = FIRST + 1;
      /** Flag: its clocks are blown. */
      public static final int BARE = 0;
      private int since = 90, bare;

      public Thistleback(EntityType<? extends Thistleback> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "thistleback";
      }

      @Override
      protected double heft() {
         return 0.25;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.HOGLIN_AMBIENT, 1.2F, 0.8F);
         this.sound(SoundEvents.SWEET_BERRY_BUSH_BREAK, 1.6F, 0.6F);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.bare > 0 && --this.bare == 0) {
            this.flag(BARE, false);
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.since++;
         this.stalk(hunter, 2.3, 1.0);
         if (this.gap <= 0 && this.turn()) {
            boolean carried = this.wind() > 0.2 && this.before(hunter) > 0.6;
            if (this.since > (carried ? 70 : 150) && distance < (carried ? 9.0 : 5.0)) {
               this.since = 0;
               this.act(SHAKE);
            } else if (distance < 2.9) {
               this.act(BUTT);
            }
         }
      }

      @Override
      protected void trick(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act == BUTT) {
            if (this.age == 1) {
               this.sound(SoundEvents.HOGLIN_ANGRY, 1.0F, 0.9F);
            }
            if (hunter != null && this.age < 12) {
               this.face(hunter.getX(), hunter.getZ(), 9.0F);
            }
            if (this.age == 15) {
               this.lunge(0.55, 0.0);
            }
            if (this.age == 16) {
               this.swing(3.0, 80.0F, 1.0F);
               this.sound(SoundEvents.HOGLIN_ATTACK, 1.2F, 0.9F);
            }
            if (this.age >= 38) {
               this.done(26 + this.getRandom().nextInt(12));
            }
            return;
         }
         if (this.age == 1) {
            this.getNavigation().stop();
            this.sound(SoundEvents.SWEET_BERRY_BUSH_BREAK, 1.8F, 0.7F);
            GateE6.Hill hill = this.hill();
            boolean carried = this.wind() > 0.2;
            for (int i = 0; i < 3; i++) {
               double x, z;
               if (carried) {
                  x = this.getX() + GateE6Wind.wx(hill.way) * (2.6 + 2.5 * i);
                  z = this.getZ() + GateE6Wind.wz(hill.way) * (2.6 + 2.5 * i);
               } else {
                  double a = Math.toRadians(this.getYRot() + 90.0F) + i * Math.PI * 2.0 / 3.0;
                  x = this.getX() + Math.cos(a) * 2.6;
                  z = this.getZ() + Math.sin(a) * 2.6;
               }
               Vec3 at = this.onHill(x, z);
               int falls = 26 + (carried ? i * 6 : 0);
               this.mark(at.x, at.y, at.z, 1.15, falls, 0.8F, GateE6.VIOLET, () -> this.sound(SoundEvents.AZALEA_LEAVES_BREAK, 1.6F, 0.7F));
               if (this.stage != null) {
                  // what floats down is told how long it may take
                  this.stage.prop("down", this.stage.x(at.x), this.stage.y(at.y), this.stage.z(at.z), this.getYRot(), falls).passing(falls + 14);
               }
            }
         }
         if (this.age % 6 == 2 && this.age < 26) {
            this.sound(SoundEvents.AZALEA_LEAVES_HIT, 1.6F, 0.8F + this.age * 0.02F);
         }
         if (this.age == 12) {
            this.flag(BARE, true);
            this.bare = 170;
         }
         if (this.age >= 46) {
            this.done(30);
         }
      }
   }
}
