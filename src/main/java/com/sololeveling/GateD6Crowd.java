package com.sololeveling;

import java.util.UUID;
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

/** Who is still on the fairground: horses of cast iron that charge, men made of a ring stand that throw hoops, and twice the Drum Horse. */
public final class GateD6Crowd {
   private GateD6Crowd() {
   }

   static GateD6Ride ride(FloorStage stage) {
      return stage instanceof GateStage gate && gate.gate instanceof GateD6 plan ? plan.ride(gate) : null;
   }

   /** What all here share: more harm while they are down, and blows that land ahead of a place on a floor that turns. */
   abstract static class Fairground extends FloorMob {
      protected Fairground(EntityType<? extends Fairground> type, Level level, BossEvent.BossBarColor bar) {
         super(type, level, bar);
      }

      protected GateD6Ride ride() {
         return GateD6Crowd.ride(this.stage);
      }

      protected float open() {
         return 1.0F;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         return super.hurt(source, !this.level().isClientSide && source.getEntity() != null ? amount * this.open() : amount);
      }

      /** Inside a strip before it, as long and as wide as this. */
      protected boolean inLane(ServerPlayer player, double from, double to, double wide) {
         double a = Math.toRadians(this.getYRot()), fx = -Math.sin(a), fz = Math.cos(a), dx = player.getX() - this.getX(), dz = player.getZ() - this.getZ(), along = dx * fx + dz * fz;
         return along >= from && along <= to && Math.abs(-dx * fz + dz * fx) <= wide / 2.0 + 0.3 && Math.abs(player.getY() - this.getY()) < 2.2;
      }

      /** Something round lands beside it, wherever it stands by then. */
      protected void stamp(ServerLevel level, double ahead, double radius, float share) {
         Vec3 at = this.ahead(ahead);
         Fx.ring(level, at.x, at.y + 0.2, at.z, GateD6Ride.PINK);
         Fx.shards(level, at.x, at.y + 0.4, at.z, 14, radius * 0.4, 0.3, GateD6Ride.GOLD);
         Fight.burst(this, at.x, at.y, at.z, radius * WIDER, this.power(share), this.throwing());
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.IRON_GOLEM_HURT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.IRON_GOLEM_DEATH;
      }
   }

   // ================================================================ the Galloper

   /** A horse off the great carousel, the stump of its pole still through it. On a deck it keeps to the rails; anywhere else it runs straight. */
   public static class Galloper extends Fairground implements GateD6Ride.Loose {
      public static final int CHARGE = FIRST, STRAIGHT = FIRST + 1, STAMP = FIRST + 2, KICK = FIRST + 3, DOWN = FIRST + 4, SHY = FIRST + 5, TATTOO = FIRST + 6, STUN = FIRST + 7;
      /** How long a charge is announced: on a rail, and straight; and how fast it goes. */
      public static final int READY = 26, SET = 24;
      static final double PACE = 0.75;
      /** It runs now. */
      public static final int RUNS = 0;
      private int rail = -1, way = 1, waited, charged, behindFor, runs;
      private double angle, gone, last;
      private UUID struck;
      private boolean aimed;

      public Galloper(EntityType<? extends Galloper> type, Level level) {
         super(type, level, null);
      }

      protected Galloper(EntityType<? extends Galloper> type, Level level, BossEvent.BossBarColor bar) {
         super(type, level, bar);
      }

      @Override
      public String shape() {
         return "galloper" + Math.floorMod(this.getUUID().hashCode(), 3);
      }

      @Override
      protected int waking() {
         return 26;
      }

      @Override
      protected int dying() {
         return 30;
      }

      @Override
      protected float open() {
         return this.act() == DOWN || this.act() == STUN ? 1.5F : 1.0F;
      }

      @Override
      public boolean loose() {
         return this.act() == CHARGE && this.flag(RUNS);
      }

      private boolean charging() {
         return this.isAlive() && (this.act() == CHARGE || this.act() == STRAIGHT);
      }

      /** Whether another of them may begin: one at a time for one or two hunters, two for more. */
      private boolean turn() {
         int busy = 0;
         for (Galloper one : this.level().getEntitiesOfClass(Galloper.class, this.getBoundingBox().inflate(40.0), Galloper::charging)) {
            busy += one != this ? 1 : 0;
         }
         return busy < (this.stage instanceof GateStage gate && gate.party > 2 ? 2 : 1);
      }

      /** The bell has rung. */
      void shy() {
         if (this.isAlive() && !this.asleep() && this.act() != DOWN && this.act() != WAKE) {
            this.stop();
            this.act(SHY);
            this.sound(SoundEvents.HORSE_ANGRY, 1.4F, 0.7F);
         }
      }

      /** The Drum Horse has beaten its drums: at once, if it can. */
      void drummed() {
         if (this.act() == REST && !this.asleep()) {
            this.gap = 0;
            this.waited = 60;
            this.aimed = true;
         }
      }

      private void stop() {
         this.flag(RUNS, false);
         this.noPhysics = false;
         if (this.rail >= 0 && this.ride() != null) {
            this.ride().dark(this.rail);
         }
         this.rail = -1;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         GateD6Ride ride = this.ride();
         this.charged++;
         this.behindFor = distance < 3.2 && this.off(hunter) > 115.0F ? this.behindFor + 1 : 0;
         if (this.gap <= 0 && this.behindFor > 14) {
            this.behindFor = 0;
            this.act(KICK);
            return;
         }
         if (this.gap <= 0 && distance < 2.6 && this.off(hunter) < 70.0F) {
            this.act(STAMP);
            return;
         }
         int here = ride == null ? -1 : ride.deck(this.getX(), this.getY(), this.getZ()), there = ride == null ? -1 : ride.deck(hunter.getX(), hunter.getY(), hunter.getZ());
         if (this.gap <= 0 && (this.aimed || this.turn())) {
            if (there > 0 && here > 0) {
               if (this.onto(ride, hunter)) {
                  return;
               }
            } else if (distance > 4.5 && distance < 14.0 && Math.abs(hunter.getY() - this.getY()) < 1.3 && this.hasLineOfSight(hunter)) {
               this.face(hunter.getX(), hunter.getZ(), 12.0F);
               if (this.off(hunter) < 12.0F) {
                  this.aimed = false;
                  this.act(STRAIGHT);
                  return;
               }
            }
         }
         // it circles at a canter
         double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()) + (this.getId() % 2 == 0 ? 0.35 : -0.35), r = distance > 13.0 ? 7.0 : 8.0;
         if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
            if (!this.getNavigation().moveTo(hunter.getX() + Math.cos(a) * r, hunter.getY(), hunter.getZ() + Math.sin(a) * r, 1.0)) {
               this.stalk(hunter, 5.0, 1.0);
            }
         }
      }

      /** Onto the rail nearest to its prey: it goes there, and then waits for a hoop to hold them, three seconds at most. False only if the rail is not free. */
      private boolean onto(GateD6Ride ride, ServerPlayer hunter) {
         double r = ride.out(hunter.getX(), hunter.getZ()), mine = ride.out(this.getX(), this.getZ());
         int want = GateD6Deck.rail(r, -1);
         if (Math.abs(mine - GateD6Deck.RAILS[want]) > 0.8) {
            Vec3 to = ride.place(ride.round(this.getX(), this.getZ()), GateD6Deck.RAILS[want]);
            if (this.tickCount % 5 == 0 || this.getNavigation().isDone()) {
               this.getNavigation().moveTo(to.x, to.y, to.z, 1.1);
            }
            this.waited++;
            return true;
         }
         boolean held = hunter.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) < 0.01;
         boolean throwers = this.stage != null && !this.level().getEntitiesOfClass(Hoopla.class, this.getBoundingBox().inflate(26.0), h -> h.isAlive() && !h.asleep()).isEmpty();
         if (this.waited++ < 60 && throwers && !held && !this.aimed) {
            this.getNavigation().stop();
            this.face(hunter.getX(), hunter.getZ(), 10.0F);
            return true;
         }
         if (ride.lit(want) || ride.braked()) {
            return false;
         }
         double from = ride.round(this.getX(), this.getZ()), way = Mth.wrapDegrees(Math.toDegrees(ride.round(hunter.getX(), hunter.getZ()) - from));
         this.rail = want;
         this.way = way >= 0 ? 1 : -1;
         this.waited = 0;
         this.aimed = false;
         ride.light(want, READY + 160);
         this.act(CHARGE);
         return true;
      }

      private void along(int way) {
         // the way the rail goes, not straight at them
         double a = this.ride().round(this.getX(), this.getZ());
         this.face(this.getX() - Math.sin(a) * way * 8.0, this.getZ() + Math.cos(a) * way * 8.0, 20.0F);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case CHARGE -> this.charge(level, hunter);
            case STRAIGHT -> {
               if (this.age == 1 || this.age == 9) {
                  this.sound(SoundEvents.ANVIL_STEP, 1.6F, 1.5F);
                  this.sound(SoundEvents.HORSE_BREATHE, 1.6F, 0.6F);
               }
               if (this.age < SET - 6 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 9.0F);
               }
               if (this.age == SET) {
                  this.flag(RUNS, true);
                  this.struck = null;
                  this.gone = 0;
                  this.sound(SoundEvents.HORSE_GALLOP, 1.8F, 0.6F);
               }
               if (this.age >= SET && this.flag(RUNS)) {
                  Vec3 before = this.position(), to = this.ahead(PACE).subtract(before);
                  this.move(MoverType.SELF, new Vec3(to.x, 0.0, to.z));
                  double went = this.position().subtract(before).horizontalDistance();
                  this.gone += went;
                  this.hooves();
                  if (this.ram(level)) {
                     return;
                  }
                  if (went < PACE * 0.45) {
                     // into something that does not give way
                     this.flag(RUNS, false);
                     this.sound(SoundEvents.ANVIL_LAND, 1.4F, 0.7F);
                     this.act(STUN);
                     return;
                  }
                  if (this.gone >= 14.0) {
                     this.flag(RUNS, false);
                     this.runs = this.age;
                  }
               } else if (this.age > SET && this.age > this.runs + 12) {
                  this.away(hunter);
                  this.done(90);
               }
            }
            case STAMP -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.HORSE_ANGRY, 1.2F, 0.6F);
               }
               if (this.age < 10 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 8.0F);
               }
               if (this.age == 16) {
                  this.sound(SoundEvents.ANVIL_LAND, 1.0F, 1.0F);
                  this.stamp(level, 1.1, 1.7 / WIDER, 1.0F);
               }
               if (this.age >= 28) {
                  this.done(50);
               }
            }
            case KICK -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.HORSE_BREATHE, 1.4F, 0.9F);
               }
               if (this.age == 13) {
                  this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.2F, 0.7F);
                  for (ServerPlayer player : this.hunters(6.0)) {
                     if (flat(this.getX(), this.getZ(), player) <= 3.0 && this.off(player) > 105.0F && Math.abs(player.getY() - this.getY()) < 2.0 && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.8F))) {
                        Fight.throwBack(player, this.getX(), this.getZ(), this.throwing() + 1.0, 0.4);
                        Wounds.add(player, Wounds.Kind.DENT, this, 1);
                     }
                  }
               }
               if (this.age >= 24) {
                  this.done(60);
               }
            }
            case DOWN -> {
               if (this.age >= 60) {
                  this.done(30);
               }
            }
            case STUN -> {
               if (this.age >= 50) {
                  this.done(50);
               }
            }
            case SHY -> {
               if (this.age % 14 == 1) {
                  this.sound(SoundEvents.HORSE_ANGRY, 1.0F, 0.8F);
               }
               if (this.age >= 50) {
                  this.done(30);
               }
            }
            case TATTOO -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.HORSE_ANGRY, 2.0F, 0.45F);
               }
               if (this.age == 12 || this.age == 18) {
                  this.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 2.0F, 0.6F);
               }
               if (this.age == 24) {
                  this.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 3.0F, 0.5F);
                  this.sound(SoundEvents.GENERIC_EXPLODE.value(), 1.0F, 1.3F);
                  this.stamp(level, 0.0, 4.0 / WIDER, 1.3F);
                  for (Galloper one : level.getEntitiesOfClass(Galloper.class, this.getBoundingBox().inflate(30.0), g -> g != this && g.isAlive())) {
                     one.drummed();
                  }
               }
               if (this.age >= 40) {
                  this.done(60);
               }
            }
            default -> this.done(20);
         }
      }

      private void hooves() {
         if (this.age % 4 == 0) {
            this.sound(SoundEvents.ANVIL_STEP, 1.0F, 1.6F);
         }
      }

      /** Rides over whoever is before it. True if it was parried and is down. */
      private boolean ram(ServerLevel level) {
         for (ServerPlayer player : this.hunters(4.0)) {
            if (player.getUUID().equals(this.struck) || Math.abs(player.getY() - this.getY()) > 1.7 || flat(this.getX(), this.getZ(), player) > 1.75 || this.off(player) > 100.0F) {
               continue;
            }
            this.struck = player.getUUID();
            if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(1.2F))) {
               double a = Math.toRadians(this.getYRot()), side = Math.signum((player.getX() - this.getX()) * Math.cos(a) + (player.getZ() - this.getZ()) * Math.sin(a));
               double x = -Math.sin(a) * 0.6 + Math.cos(a) * (side == 0 ? 1 : side), z = Math.cos(a) * 0.6 + Math.sin(a) * (side == 0 ? 1 : side);
               Fight.throwBack(player, player.getX() - x, player.getZ() - z, 4.0, 0.36);
            }
            if (this.act() == DOWN) {
               return true;
            }
         }
         return false;
      }

      private void charge(ServerLevel level, ServerPlayer hunter) {
         GateD6Ride ride = this.ride();
         if (ride == null || this.rail < 0) {
            this.done(20);
            return;
         }
         double r = GateD6Deck.RAILS[this.rail];
         if (this.age < READY) {
            if (this.age == 1 || this.age == 8 || this.age == 15) {
               this.sound(SoundEvents.ANVIL_STEP, 1.8F, 1.4F);
            }
            if (this.age == 10) {
               this.sound(SoundEvents.HORSE_ANGRY, 1.6F, 0.6F);
            }
            this.along(this.way);
            return;
         }
         if (this.age == READY) {
            this.angle = ride.round(this.getX(), this.getZ());
            this.gone = 0;
            this.last = 0;
            this.struck = null;
            this.flag(RUNS, true);
            this.sound(SoundEvents.HORSE_GALLOP, 1.8F, 0.6F);
         }
         if (!this.flag(RUNS)) {
            // carried round now like everything else, until it has got its breath
            if (this.age > this.runs + 12) {
               this.away(hunter);
               this.done(90);
            }
            return;
         }
         if (ride.braked()) {
            // the brake holds it as well: it stands, and hurts nobody
            this.setDeltaMovement(Vec3.ZERO);
            ride.light(this.rail, 40);
            return;
         }
         // over the still ground the pace is its own, whatever the floor does under it
         this.angle += this.way * PACE / r;
         this.gone += PACE;
         Vec3 to = ride.place(this.angle, r);
         this.setPos(to.x, to.y, to.z);
         this.setDeltaMovement(Vec3.ZERO);
         float yaw = (float)Math.toDegrees(Math.atan2(Math.cos(this.angle) * this.way, -Math.sin(this.angle) * this.way)) - 90.0F;
         this.setYRot(yaw);
         this.yBodyRot = yaw;
         this.setYHeadRot(yaw);
         this.hooves();
         if (this.ram(level)) {
            return;
         }
         // eight blocks past its prey, or once round
         double left = hunter == null ? -1 : Mth.wrapDegrees(Math.toDegrees((ride.round(hunter.getX(), hunter.getZ()) - this.angle) * this.way));
         if (left > 0 && left < 170) {
            this.last = this.gone;
         }
         if (this.gone - this.last > 8.0 || this.gone > Math.PI * 2 * r * 0.95) {
            ride.dark(this.rail);
            this.flag(RUNS, false);
            this.runs = this.age;
         }
      }

      private void away(ServerPlayer hunter) {
         this.stop();
         if (hunter != null) {
            Vec3 way = this.position().subtract(hunter.position()).normalize().scale(8.0);
            this.getNavigation().moveTo(this.getX() + way.x, this.getY(), this.getZ() + way.z, 1.15);
         }
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         if (!this.level().isClientSide) {
            this.stop();
         }
      }

      @Override
      protected void parried(ServerPlayer player) {
         if (this.flag(RUNS)) {
            this.stop();
            this.act(DOWN);
            this.sound(SoundEvents.ANVIL_LAND, 1.6F, 0.6F);
         }
      }

      @Override
      protected void act(int act) {
         if (act != CHARGE && act != STRAIGHT && (this.flag(RUNS) || this.rail >= 0)) {
            this.stop();
         }
         super.act(act);
      }

      @Override
      protected boolean canReel() {
         return super.canReel() && this.act() != DOWN;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.CHAIN_BREAK, 1.6F, 0.7F);
         this.gap = 20 + this.random.nextInt(30);
      }

      @Override
      protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
         this.playSound(SoundEvents.ANVIL_STEP, 0.25F, 1.6F + this.random.nextFloat() * 0.2F);
      }
   }

   // ================================================================ the Drum Horse

   public static final class DrumHorse extends Galloper {
      private int tattoo = 60;

      public DrumHorse(EntityType<? extends DrumHorse> type, Level level) {
         super(type, level, BossEvent.BossBarColor.WHITE);
      }

      @Override
      public String shape() {
         return "drumhorse";
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.tattoo--;
      }

      @Override
      protected boolean kicks() {
         // it has a kick of its own
         return false;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gap <= 0 && distance < 8.5 && this.tattoo <= 0) {
            this.tattoo = 240;
            this.act(TATTOO);
            return;
         }
         super.fight(level, hunter, distance);
      }
   }

   // ================================================================ the Hoopla Man

   /** A stall's ring stand that got up. He holds feet, others make use of it. */
   public static final class Hoopla extends Fairground {
      public static final int THROW = FIRST, BOWL = FIRST + 1, CROOK = FIRST + 2, REFILL = FIRST + 3, FLOORED = FIRST + 4;
      /** Ticks until he lets go; until the hoop is down after that; and how fast a bowled one rolls. */
      public static final int LETS = 22, FLIES = 12, ROLLS = 14, FAR = 13;
      static final double SPEED = 0.5;
      private int hoops = 4, spoilt;
      private Roll roll;

      /** One bowled hoop: where from, which way, and what is drawn of it. */
      private static final class Roll {
         Vec3 from;
         float yaw;
         double at;
         boolean back;
         UUID hit;
         FloorProp drawn;
      }

      public Hoopla(EntityType<? extends Hoopla> type, Level level) {
         super(type, level, null);
      }

      @Override
      public String shape() {
         return "hoopla";
      }

      @Override
      protected int waking() {
         return 24;
      }

      @Override
      protected int dying() {
         return 34;
      }

      @Override
      protected float open() {
         return this.act() == FLOORED ? 1.3F : 1.0F;
      }

      /** Hoops left on his neck: bits 0 to 3, so that his art can hide them. */
      private void hoops(int n) {
         this.hoops = n;
         for (int i = 0; i < 4; i++) {
            this.flag(i, i >= n);
         }
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.spoilt > 0) {
            this.spoilt--;
         }
         if (this.roll != null) {
            this.rolling(level);
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean sees = this.hasLineOfSight(hunter);
         if (this.gap <= 0) {
            if (distance < 3.4) {
               this.act(CROOK);
               return;
            }
            if (this.hoops == 0 && this.spoilt <= 0) {
               this.act(REFILL);
               return;
            }
            if (this.hoops > 0 && sees) {
               if (distance > 5.0 && distance < 15.0 && this.random.nextInt(5) < 3) {
                  this.act(THROW);
                  return;
               }
               if (distance > 4.0 && distance < 12.0 && this.roll == null && Math.abs(hunter.getY() - this.getY()) < 0.8) {
                  this.act(BOWL);
                  return;
               }
            }
         }
         if (distance < 6.0) {
            // he gives ground, but not into a corner: sideways if there is no room behind him
            if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
               Vec3 way = this.position().subtract(hunter.position()).normalize().scale(6.0);
               if (!this.getNavigation().moveTo(this.getX() + way.x, this.getY(), this.getZ() + way.z, 1.1)) {
                  this.getNavigation().moveTo(this.getX() - way.z, this.getY(), this.getZ() + way.x, 1.1);
               }
            }
         } else {
            this.stalk(hunter, sees ? 10.5 : 5.0, 1.0);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case THROW -> {
               if (hunter != null && this.age < LETS) {
                  this.face(hunter.getX(), hunter.getZ(), 14.0F);
               }
               if (this.age == 1 || this.age == 8 || this.age == 15) {
                  this.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.4F, 0.8F + this.age * 0.03F);
               }
               if (this.age == LETS - 10 && hunter != null && this.ride() != null) {
                  // the ring is on the floor for 22 ticks; the hoop itself flies the last twelve of them
                  this.hoop(level, hunter);
               }
               if (this.age == LETS) {
                  this.sound(SoundEvents.TRIDENT_THROW.value(), 1.0F, 1.4F);
                  this.hoops(this.hoops - 1);
               }
               if (this.age >= LETS + 12) {
                  this.done(60);
               }
            }
            case BOWL -> {
               if (hunter != null && this.age < ROLLS - 4) {
                  this.face(hunter.getX(), hunter.getZ(), 14.0F);
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.CHAIN_PLACE, 1.4F, 1.2F);
               }
               if (this.age == ROLLS) {
                  this.bowl();
                  this.hoops(this.hoops - 1);
               }
               if (this.age >= ROLLS + 12) {
                  this.done(55);
               }
            }
            case CROOK -> {
               if (hunter != null && this.age < 9) {
                  this.face(hunter.getX(), hunter.getZ(), 14.0F);
               }
               if (this.age == 12) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.9F, 1.3F);
                  for (ServerPlayer player : this.hunters(8.0)) {
                     if (flat(this.getX(), this.getZ(), player) <= 3.8 && this.off(player) <= 35.0F && Math.abs(player.getY() - this.getY()) < 2.5 && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.5F))) {
                        // by the ankle: toward him
                        Fight.throwBack(player, player.getX() * 2 - this.getX(), player.getZ() * 2 - this.getZ(), 2.0, 0.2);
                     }
                  }
               }
               if (this.age >= 24) {
                  this.done(45);
               }
            }
            case REFILL -> {
               if (this.age % 10 == 1) {
                  this.sound(SoundEvents.CHAIN_PLACE, 1.2F, 0.8F + this.age * 0.01F);
               }
               if (this.age >= 50) {
                  this.hoops(4);
                  this.done(25);
               }
            }
            case FLOORED -> {
               if (this.age >= 50) {
                  this.done(30);
               }
            }
            default -> this.done(20);
         }
      }

      /** Where they will be if they stand still: the ring is laid on their floor and rides with it. */
      private void hoop(ServerLevel level, ServerPlayer hunter) {
         GateD6Ride ride = this.ride();
         Vec3 at = hunter.position();
         double y = hunter.onGround() ? at.y : this.getY();
         double dx = this.getX() - at.x, dz = this.getZ() - at.z;
         // turned so that he is before it, and told how far off he is: the art lets it fly in from there
         float yaw = (float)Math.toDegrees(Math.atan2(-dx, dz));
         int far = (int)Math.min(200, Math.hypot(dx, dz) * 10);
         ride.lay("hoop", at.x, y, at.z, yaw, far, 1.0F, 10 + FLIES + 30);
         ride.after(at.x, y, at.z, 10 + FLIES, land -> {
            level.playSound(null, land.x, land.y, land.z, SoundEvents.CHAIN_FALL, net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, 0.8F);
            for (ServerPlayer player : this.stage.hunters()) {
               if (this.isAlive() && Math.hypot(player.getX() - land.x, player.getZ() - land.z) <= 1.5 && Math.abs(player.getY() - land.y) < 1.2 && Fight.hurt(player, Fight.area(this), this.power(0.6F))) {
                  Wounds.root(player, 26);
               }
            }
         });
      }

      private void bowl() {
         Roll r = new Roll();
         r.from = this.ahead(0.9);
         r.yaw = this.getYRot();
         r.drawn = this.stage.prop("roller", this.stage.x(r.from.x), this.stage.y(r.from.y), this.stage.z(r.from.z), r.yaw, 0).passing((int)(FAR / SPEED) + 14);
         this.roll = r;
         this.sound(SoundEvents.MINECART_RIDING, 0.8F, 1.7F);
      }

      private void rolling(ServerLevel level) {
         Roll r = this.roll;
         r.at += r.back ? -SPEED * 1.5 : SPEED;
         double a = Math.toRadians(r.yaw), x = r.from.x - Math.sin(a) * r.at, z = r.from.z + Math.cos(a) * r.at;
         if (r.back) {
            if (r.at <= 0.4) {
               r.drawn.discard();
               this.roll = null;
               if (this.distanceToSqr(r.from.x, this.getY(), r.from.z) < 9.0 && this.act() != REEL) {
                  this.act(FLOORED);
                  this.sound(SoundEvents.ANVIL_LAND, 1.2F, 1.2F);
               }
            }
            return;
         }
         if (r.at >= FAR || !level.getBlockState(net.minecraft.core.BlockPos.containing(x, r.from.y + 0.6, z)).getCollisionShape(level, net.minecraft.core.BlockPos.containing(x, r.from.y + 0.6, z)).isEmpty()) {
            r.drawn.discard();
            this.roll = null;
            return;
         }
         for (ServerPlayer player : this.stage.hunters()) {
            if (!player.getUUID().equals(r.hit) && Math.hypot(player.getX() - x, player.getZ() - z) < 0.95 && player.getY() < r.from.y + 1.0 && player.getY() > r.from.y - 1.0) {
               r.hit = player.getUUID();
               this.parry = false;
               if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.7F))) {
                  Fight.throwBack(player, x + Math.sin(a), z - Math.cos(a), 2.5, 0.3);
               } else if (this.parry) {
                  r.back = true;
                  r.drawn.state(1 + (int)Math.round(r.at * 100));
                  r.drawn.passing(40);
                  return;
               }
            }
         }
      }

      private boolean parry;

      @Override
      protected void parried(ServerPlayer player) {
         this.parry = true;
      }

      @Override
      protected void act(int act) {
         if (this.act() == REFILL && act == REEL) {
            // his hoops are all over the floor
            this.spoilt = 100;
         }
         super.act(act);
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         boolean hit = super.hurt(source, amount);
         if (hit && !this.level().isClientSide && this.act() == REFILL && this.isAlive()) {
            this.spoilt = 100;
            this.sound(SoundEvents.CHAIN_BREAK, 1.4F, 1.1F);
            this.done(20);
         }
         return hit;
      }

      @Override
      public void remove(RemovalReason reason) {
         if (this.roll != null) {
            this.roll.drawn.discard();
            this.roll = null;
         }
         super.remove(reason);
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.WOOD_HIT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.CHAIN_FALL;
      }

      @Override
      protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
         this.playSound(SoundEvents.CHAIN_STEP, 0.4F, 1.3F);
      }
   }
}
