package com.sololeveling;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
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

/**
 * Those who tend the machine of gate s5 (docs/gates/s5-orrery.md, section 6). They live on their world and find their way by
 * its own blocks ({@link GateS5Ways}); no more than two attack one hunter at once.
 */
abstract class GateS5Folk extends FloorMob {
   /** Flags its art sees: it lies open; its shield is up. */
   public static final int OPEN = 0, GUARD = 1;
   /** Over a gap, from a world to the table: for every one of them. */
   public static final int LEAP = FIRST + 9, LEAPS = 24;
   private static final float BARE = 1.5F;
   private GateS5Ways ways;
   private int side = 1;
   private boolean struck;
   ServerPlayer mark;
   private Vec3 from;
   private int toWay;
   private double toX, toZ;

   GateS5Folk(EntityType<? extends GateS5Folk> type, Level level) {
      super(type, level);
   }

   GateS5Folk(EntityType<? extends GateS5Folk> type, Level level, BossEvent.BossBarColor bar) {
      super(type, level, bar);
   }

   /** What it does next, a hunter this far off: one of its attacks, or 0 to come nearer. */
   abstract int choose(ServerPlayer hunter, double distance);

   /** One tick of one of its own attacks. */
   abstract void play(ServerLevel level, int act);

   double near() {
      return 2.6;
   }

   final GateS5Ways ways() {
      return this.ways;
   }

   final GateS5Gears gears() {
      return this.stage instanceof GateStage gate ? GateS5Gears.of(gate) : null;
   }

   /** It stands on this world from the start. */
   final void on(int way) {
      GateS5Gears g = this.gears();
      if (g != null && this.ways == null) {
         this.ways = new GateS5Ways(this, 1.1);
         g.feet.add(this.ways);
      }
      if (this.ways != null) {
         this.ways.way = way;
      }
   }

   @Override
   protected double senses() {
      return this.stage instanceof GateStage gate && gate.clear == GateRoll.Clear.HUNT ? 7.0 : 11.0;
   }

   /** As many awake as {@link GateStage#most} says; the others go on lying about until there is room. */
   @Override
   public void rouse() {
      if (this.asleep() && !this.struck && this.stage instanceof GateStage gate && this.group() < 100 && gate.awake() >= gate.most()) {
         return;
      }
      super.rouse();
   }

   @Override
   protected void woken(ServerLevel level) {
      this.side = this.getRandom().nextBoolean() ? 1 : -1;
      this.sound(SoundEvents.CHAIN_PLACE, 0.8F, 1.3F);
   }

   @Override
   protected int waking() {
      return 24;
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      GateS5Gears g = this.gears();
      if (g == null) {
         return;
      }
      if (this.ways == null) {
         this.on(-1);
      }
      this.ways.led = this.act() == LEAP && this.from != null;
      this.ways.kept(g);
      if (this.act() < FIRST) {
         this.flag(OPEN, false);
      }
   }

   // ---------------------------------------------------------------- walking

   final void rest() {
      this.getNavigation().stop();
      this.setDeltaMovement(0.0, Math.min(0.0, this.getDeltaMovement().y), 0.0);
   }

   /** So far along where it looks, but over no edge and into no wall. False if there was one. */
   final boolean go(double blocks) {
      GateS5Gears g = this.gears();
      Vec3 ahead = this.ahead(1.0).subtract(this.position());
      this.getNavigation().stop();
      if (g != null && this.ways != null && this.ways.way >= 0) {
         double x = this.ways.x(g) + ahead.x * (blocks + 0.7), z = this.ways.z(g) + ahead.z * (blocks + 0.7);
         double top = g.top(this.ways.way, Mth.floor(x + 0.5), Mth.floor(z + 0.5)), here = this.getY() - g.stage.middle.getY();
         if (top < -1.0 || top > here + 1.15) {
            this.rest();
            return false;
         }
      }
      this.move(MoverType.SELF, new Vec3(ahead.x * blocks, 0.0, ahead.z * blocks));
      this.setDeltaMovement(0.0, Math.min(0.0, this.getDeltaMovement().y), 0.0);
      this.hasImpulse = true;
      return true;
   }

   /** Comes on until it is this near; to a hunter it cannot reach, as near as its own world lets it. */
   final void follow(ServerPlayer hunter, double near, double speed) {
      GateS5Gears g = this.gears();
      if (g == null || this.ways == null || this.ways.way < 0) {
         this.stalk(hunter, near, speed);
         return;
      }
      double far = flat(this.getX(), this.getZ(), hunter);
      if (far <= near && Math.abs(hunter.getY() - this.getY()) < 2.0) {
         this.rest();
         this.face(hunter.getX(), hunter.getZ(), 14.0F);
         return;
      }
      int there = g.under(hunter);
      double x, z;
      if (there == this.ways.way) {
         x = g.localX(there, hunter.getX());
         z = g.localZ(there, hunter.getZ());
      } else {
         int[] edge = this.ways.edge(g, hunter.getX(), hunter.getZ());
         x = edge[0];
         z = edge[1];
      }
      if (Math.hypot(this.ways.x(g) - x, this.ways.z(g) - z) < 0.8 || !this.ways.go(g, x, z, speed)) {
         this.face(hunter.getX(), hunter.getZ(), 14.0F);
      }
   }

   /** Round a hunter: {@code in} blocks a tick nearer, or further off. */
   private void circle(ServerPlayer hunter, double pace, double in) {
      this.getNavigation().stop();
      this.face(hunter.getX(), hunter.getZ(), 16.0F);
      double dx = hunter.getX() - this.getX(), dz = hunter.getZ() - this.getZ(), l = Math.max(0.1, Math.hypot(dx, dz));
      dx /= l;
      dz /= l;
      double vx = dx * in - dz * this.side * pace, vz = dz * in + dx * this.side * pace;
      GateS5Gears g = this.gears();
      if (g == null || this.ways == null || this.ways.way < 0) {
         this.rest();
      } else if (!this.ways.drift(g, vx, vz)) {
         this.side = -this.side;
         this.rest();
      }
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      GateS5Gears g = this.gears();
      if (g != null && this.held(g, hunter, distance)) {
         return;
      }
      if (this.tickCount % 60 == 0 && this.getRandom().nextInt(3) == 0) {
         this.side = -this.side;
      }
      boolean reach = g == null || this.ways == null || this.ways.way < 0 || g.under(hunter) == this.ways.way;
      if (this.gap <= 0 && reach && this.room(level, hunter)) {
         int next = this.choose(hunter, distance);
         if (next != 0) {
            this.mark = hunter;
            this.act(next);
            return;
         }
         this.follow(hunter, Math.max(1.4, this.near() - 0.6), 1.0);
         return;
      }
      double wait = this.near() + 2.4;
      if (distance > wait + 2.0 || !reach) {
         this.follow(hunter, wait, 1.0);
      } else {
         this.circle(hunter, 0.08, distance < wait - 0.6 ? -0.08 : distance > wait + 0.8 ? 0.06 : 0.0);
      }
   }

   /** In a hold: over onto the table, and to what is defended. */
   private boolean held(GateS5Gears g, ServerPlayer hunter, double distance) {
      if (g.stage.clear != GateRoll.Clear.HOLD || this.ways == null || this.ways.way < 0) {
         return false;
      }
      if (this.ways.way != GateS5Gears.TABLE) {
         double x = g.stage.x(this.getX()), z = g.stage.z(this.getZ());
         if (Math.hypot(x, z) < 20.0) {
            double far = Math.hypot(x, z), side = (this.getRandom().nextDouble() - 0.5) * 6.0;
            int[] free = GateS5Ways.near(g, GateS5Gears.TABLE, (int)Math.round(x / far * 11.0 - z / far * side), (int)Math.round(z / far * 11.0 + x / far * side));
            this.leap(GateS5Gears.TABLE, free[0], free[1]);
         } else {
            int[] edge = this.ways.edge(g, g.stage.world(0, 0, 0).x, g.stage.world(0, 0, 0).z);
            this.ways.go(g, edge[0], edge[1], 1.1);
         }
         return true;
      }
      if (distance < 9.0) {
         return false;
      }
      if (Math.hypot(this.ways.x(g), this.ways.z(g)) > 1.8) {
         this.ways.go(g, 0, 0, 1.0);
      } else {
         this.rest();
      }
      return true;
   }

   final void leap(int way, double x, double z) {
      this.toWay = way;
      this.toX = x;
      this.toZ = z;
      this.from = null;
      this.act(LEAP);
   }

   private void leaping(GateS5Gears g) {
      Vec3 to = g.world(this.toWay, this.toX, Math.max(0.0, g.top(this.toWay, Mth.floor(this.toX + 0.5), Mth.floor(this.toZ + 0.5))), this.toZ);
      this.face(to.x, to.z, 30.0F);
      if (this.age < 8) {
         this.rest();
         return;
      }
      if (this.from == null) {
         this.from = this.position();
         this.ways.led = true;
         this.sound(SoundEvents.PISTON_EXTEND, 0.8F, 1.4F);
      }
      double t = Math.min(1.0, (this.age - 8) / (double)(LEAPS - 8));
      Vec3 at = this.from.lerp(to, t).add(0.0, Math.sin(t * Math.PI) * 2.6, 0.0);
      this.setDeltaMovement(Vec3.ZERO);
      this.fallDistance = 0.0F;
      this.setPos(at);
      if (this.age >= LEAPS) {
         this.ways.way = this.toWay;
         this.ways.led = false;
         this.from = null;
         this.sound(SoundEvents.CHAIN_STEP, 1.0F, 0.7F);
         this.done(8);
      }
   }

   /** Manners: two at a time at one hunter. */
   private boolean room(ServerLevel level, ServerPlayer hunter) {
      int now = 0;
      for (GateS5Folk other : level.getEntitiesOfClass(GateS5Folk.class, this.getBoundingBox().inflate(22.0, 10.0, 22.0))) {
         if (other != this && other.isAlive() && other.act() >= FIRST && other.act() != LEAP && other.mark == hunter && !other.flag(OPEN)) {
            now++;
         }
      }
      return now < 2;
   }

   // ---------------------------------------------------------------- blows

   @Override
   protected final void attack(ServerLevel level, int act) {
      GateS5Gears g = this.gears();
      if (g == null) {
         this.done(20);
      } else if (act == LEAP) {
         this.leaping(g);
      } else {
         this.play(level, act);
      }
   }

   /** Faces whom it is for, and holds its feet still. */
   final void aim(float turn) {
      if (this.mark != null && this.mark.isAlive()) {
         this.face(this.mark.getX(), this.mark.getZ(), turn);
      }
      this.rest();
   }

   /** Lies open now; {@link #ends} closes it. */
   final void opens() {
      this.flag(OPEN, true);
      this.sound(SoundEvents.COPPER_BULB_TURN_OFF, 1.2F, 0.7F);
      Fx.motes((ServerLevel)this.level(), this.getX(), this.getY() + this.getBbHeight() * 0.6, this.getZ(), 6, 0.3, 0.02, 0xA8FFD8);
   }

   final void ends(int at) {
      if (this.age >= at) {
         this.flag(OPEN, false);
         this.done(16 + this.getRandom().nextInt(18));
      }
   }

   /** Everyone in a strip before it, once each: {@code hit} remembers them. A blow with a body: it can be parried. */
   final int strip(double length, double wide, float power, Set<UUID> hit) {
      return strip(this, this.position(), this.getYRot(), length, wide, power, hit);
   }

   static int strip(FloorMob mob, Vec3 from, float yaw, double length, double wide, float power, Set<UUID> hit) {
      double a = Math.toRadians(yaw), dx = -Math.sin(a), dz = Math.cos(a);
      int many = 0;
      for (ServerPlayer player : mob.hunters(length + 12.0)) {
         double rx = player.getX() - from.x, rz = player.getZ() - from.z, along = rx * dx + rz * dz, off = Math.abs(rx * dz - rz * dx);
         if (along < -0.6 || along > length + 0.3 || off > wide / 2.0 + 0.3 || Math.abs(player.getY() - from.y) > 2.8 || hit != null && !hit.add(player.getUUID())) {
            continue;
         }
         if (Fight.hurt(player, mob.damageSources().mobAttack(mob), mob.power(power))) {
            Fight.throwBack(player, from.x, from.z, mob.throwing() * Math.min(1.1, 0.4 + power * 0.6), 0.36);
            many++;
         }
      }
      return many;
   }

   final void slash(double far, double high) {
      Vec3 at = this.ahead(far);
      Fx.slash((ServerLevel)this.level(), at.x, at.y + high, at.z, 2, 0.4, 0xFFE0A0);
      this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.8F);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      this.struck = true;
      if (!this.level().isClientSide && source.getEntity() instanceof ServerPlayer hunter) {
         if (this.flag(OPEN)) {
            amount *= BARE;
            Fx.shards((ServerLevel)this.level(), this.getX(), this.getY() + this.getBbHeight() * 0.6, this.getZ(), 6, 0.2, 0.25, 0xA8FFD8);
         } else {
            float turned = this.off(hunter) < 75.0F ? this.turned() : 1.0F;
            if (turned < 1.0F) {
               this.sound(SoundEvents.SHIELD_BLOCK, 0.9F, 0.7F);
               Vec3 at = this.ahead(this.getBbWidth() * 0.5 + 0.4);
               Fx.shards((ServerLevel)this.level(), at.x, at.y + this.getBbHeight() * 0.55, at.z, 5, 0.2, 0.3, 0xFFD890);
               if (turned <= 0.0F) {
                  return false;
               }
               amount *= turned;
            }
         }
      }
      return super.hurt(source, amount);
   }

   /** What part of a blow from the front gets through. */
   float turned() {
      return 1.0F;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.COPPER_HIT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.COPPER_BREAK;
   }

   // ---------------------------------------------------------------- the six

   /** A cogwheel that opens into a hound. */
   static final class Rowel extends GateS5Folk {
      static final int ROLL = FIRST, SNAP = FIRST + 1;
      static final int GOES = 18, ROLLS = 18;
      private final Set<UUID> hit = new HashSet<>();
      private int rolled = -200, fell;

      Rowel(EntityType<? extends Rowel> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "rowel";
      }

      @Override
      int choose(ServerPlayer hunter, double distance) {
         if (distance > 4.0 && distance < 9.0 && this.tickCount - this.rolled > 120 && Math.abs(hunter.getY() - this.getY()) < 1.6) {
            this.rolled = this.tickCount;
            return ROLL;
         }
         return distance < 2.8 ? SNAP : 0;
      }

      @Override
      void play(ServerLevel level, int act) {
         if (act == SNAP) {
            this.aim(this.age < 9 ? 14.0F : 0.0F);
            if (this.age == 9) {
               this.sound(SoundEvents.IRON_TRAPDOOR_OPEN, 0.8F, 1.6F);
            }
            if (this.age > 9 && this.age <= 12) {
               this.go(0.25);
            }
            if (this.age == 12) {
               this.swing(2.6, 90.0F, 0.6F);
               this.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, 1.0F, 1.5F);
            }
            this.ends(24);
            return;
         }
         if (this.age <= GOES) {
            this.aim(this.age < 12 ? 16.0F : 0.0F);
            if (this.age == 1) {
               this.hit.clear();
               this.fell = 0;
               this.sound(SoundEvents.GRINDSTONE_USE, 1.0F, 1.2F);
            }
            if (this.age == 12) {
               this.gears().lane(this.ways().way, this.getX(), this.getY(), this.getZ(), this.getYRot(), 9.0, 1.5, 6);
            }
            return;
         }
         if (this.fell == 0) {
            boolean went = this.go(9.0 / ROLLS);
            this.strip(1.3, 1.3, 1.0F, this.hit);
            if (this.age % 3 == 0) {
               this.sound(SoundEvents.MINECART_RIDING, 0.25F, 1.8F);
               Fx.shards(level, this.getX(), this.getY() + 0.1, this.getZ(), 3, 0.2, 0.3, 0xFFD890);
            }
            if (!went) {
               this.falls();
            } else if (this.age >= GOES + ROLLS) {
               this.done(24);
            }
            return;
         }
         this.rest();
         this.ends(this.fell + 30);
      }

      private void falls() {
         this.fell = this.age;
         this.flag(GUARD, true);
         this.sound(SoundEvents.ANVIL_LAND, 0.7F, 1.7F);
         this.opens();
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.act() < FIRST) {
            this.flag(GUARD, false);
         }
      }

      @Override
      protected void parried(ServerPlayer player) {
         if (this.act() == ROLL && this.fell == 0) {
            this.falls();
         }
      }
   }

   /** It oils what must run, and strikes a light. */
   static final class Oiler extends GateS5Folk {
      static final int SPILL = FIRST, SPARK = FIRST + 1, JAB = FIRST + 2;
      private int spilt = -200;

      Oiler(EntityType<? extends Oiler> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "oiler";
      }

      @Override
      double near() {
         return 5.0;
      }

      @Override
      int choose(ServerPlayer hunter, double distance) {
         if (distance < 2.6) {
            return JAB;
         }
         if (this.tickCount - this.spilt > 110 && distance < 9.0) {
            this.spilt = this.tickCount;
            return SPILL;
         }
         return this.gears().pool(this.position(), 7.0) && this.tickCount - this.spilt > 40 ? SPARK : 0;
      }

      @Override
      void play(ServerLevel level, int act) {
         GateS5Gears g = this.gears();
         switch (act) {
            case SPILL -> {
               this.aim(8.0F);
               if (this.age == 1 && this.mark != null) {
                  Vec3 at = this.mark.position();
                  this.sound(SoundEvents.BOTTLE_EMPTY, 1.4F, 0.6F);
                  g.mark(this, at.x, at.y, at.z, 1.8, 24, 0.6F, p -> g.spill(this, p));
               }
               if (this.age == 24) {
                  this.sound(SoundEvents.SLIME_BLOCK_PLACE, 1.2F, 0.6F);
               }
               this.ends(40);
            }
            case SPARK -> {
               this.aim(6.0F);
               if (this.age == 10 || this.age == 16) {
                  this.sound(SoundEvents.FLINTANDSTEEL_USE, 1.4F, 0.8F);
               }
               if (this.age == 16) {
                  g.light(this, this.position(), 7.0);
               }
               this.ends(46);
            }
            default -> {
               this.aim(this.age < 9 ? 12.0F : 0.0F);
               if (this.age == 12) {
                  this.strip(3.0, 1.0, 0.7F, null);
                  this.slash(1.6, 1.2);
               }
               if (this.age == 16) {
                  this.opens();
               }
               this.ends(36);
            }
         }
      }
   }

   /** What lets a wheel go one tooth at a time. */
   static final class Detent extends GateS5Folk {
      static final int FRO = FIRST, CATCH = FIRST + 1;
      private int caught = -200;

      Detent(EntityType<? extends Detent> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "detent";
      }

      @Override
      float turned() {
         return this.act() == REST ? 0.25F : 1.0F;
      }

      @Override
      int choose(ServerPlayer hunter, double distance) {
         if (distance > 3.4 && distance < 6.4 && this.tickCount - this.caught > 130) {
            this.caught = this.tickCount;
            return CATCH;
         }
         return distance < 3.4 ? FRO : 0;
      }

      @Override
      void play(ServerLevel level, int act) {
         if (act == FRO) {
            if (this.age < 11 || this.age > 15 && this.age < 25) {
               this.aim(12.0F);
            } else if (this.age < 28) {
               this.go(0.16);
            } else {
               this.rest();
            }
            if (this.age == 4 || this.age == 18) {
               this.sound(SoundEvents.COMPARATOR_CLICK, 1.4F, this.age == 4 ? 0.8F : 1.1F);
            }
            if (this.age == 14 || this.age == 28) {
               this.swing(3.4, 130.0F, this.age == 14 ? 0.7F : 0.9F);
               this.slash(1.8, 1.5);
            }
            if (this.age == 32) {
               this.opens();
            }
            this.ends(54);
            return;
         }
         this.aim(this.age < 12 ? 14.0F : 0.0F);
         if (this.age == 8) {
            this.gears().lane(this.ways().way, this.getX(), this.getY(), this.getZ(), this.getYRot(), 6.0, 1.4, 10);
            this.sound(SoundEvents.CHAIN_PLACE, 1.4F, 0.7F);
         }
         if (this.age == 18) {
            Set<UUID> hit = new HashSet<>();
            this.strip(6.0, 1.4, 0.6F, hit);
            this.slash(3.0, 1.2);
            for (ServerPlayer player : this.hunters(9.0)) {
               if (hit.contains(player.getUUID()) && !player.isBlocking()) {
                  Fight.fling(player, this.ahead(1.8), 0.6);
               }
            }
         }
         this.ends(34);
      }
   }

   /** A stone that has lost its way round. */
   static final class Stray extends GateS5Folk {
      static final int FALL = FIRST;
      private double round;
      private Vec3 to;

      Stray(EntityType<? extends Stray> type, Level level) {
         super(type, level);
         this.setNoGravity(true);
      }

      @Override
      public String shape() {
         return "stray";
      }

      @Override
      int choose(ServerPlayer hunter, double distance) {
         return 0;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         GateS5Gears g = this.gears();
         if (g == null) {
            return;
         }
         int there = g.under(hunter);
         if (there >= 0) {
            this.ways().way = there;
         }
         // round its hunter as a moon goes, higher on one side
         this.round += 0.07;
         Vec3 to = hunter.position().add(Math.cos(this.round) * 5.2, 3.0 + Math.sin(this.round * 1.3) * 0.9, Math.sin(this.round) * 4.0), way = to.subtract(this.position());
         double far = way.length();
         this.setDeltaMovement(way.scale(Math.min(0.42, far * 0.16) / Math.max(0.01, far)));
         this.face(hunter.getX(), hunter.getZ(), 12.0F);
         if (this.gap <= 0 && far < 2.6 && distance < 9.0 && there >= 0) {
            this.mark = hunter;
            this.act(FALL);
         }
      }

      @Override
      void play(ServerLevel level, int act) {
         GateS5Gears g = this.gears();
         if (this.age == 1) {
            this.to = null;
            if (this.mark == null) {
               this.done(20);
               return;
            }
            Vec3 at = this.mark.position();
            this.sound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 1.0F, 0.7F);
            g.mark(this, at.x, at.y, at.z, 1.5, 20, 1.0F, p -> {
               this.to = p;
               this.setPos(p.x, p.y - 0.15, p.z);
               this.sound(SoundEvents.GENERIC_EXPLODE.value(), 0.5F, 1.6F);
               this.opens();
            });
            this.to = at;
         }
         if (this.age <= 12) {
            this.setDeltaMovement(0.0, 0.05, 0.0);
            this.aim2();
         } else if (this.age <= 20 && this.to != null) {
            Vec3 way = this.to.subtract(this.position());
            this.setDeltaMovement(way.scale(1.0 / Math.max(1, 21 - this.age)));
         } else {
            this.setDeltaMovement(Vec3.ZERO);
         }
         if (this.age >= 46) {
            this.setDeltaMovement(0.0, 0.3, 0.0);
         }
         this.ends(50);
      }

      private void aim2() {
         if (this.mark != null) {
            this.face(this.mark.getX(), this.mark.getZ(), 20.0F);
         }
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.AMETHYST_CLUSTER_BREAK;
      }
   }

   /** The faster it turns, the higher the balls. */
   static final class Governor extends GateS5Folk {
      static final int WHIRL = FIRST, DROP = FIRST + 1;
      static final int[] BLOWS = {26, 41, 56, 71, 86};

      Governor(EntityType<? extends Governor> type, Level level) {
         super(type, level, BossEvent.BossBarColor.GREEN);
      }

      @Override
      public String shape() {
         return "governor";
      }

      @Override
      double near() {
         return 3.4;
      }

      /** How far out the balls go at this tick of its whirl. */
      static double wide(double t) {
         return Mth.clampedLerp(2.0, 4.6, (t - 26.0) / 60.0);
      }

      @Override
      int choose(ServerPlayer hunter, double distance) {
         return distance > 5.0 ? 0 : this.getRandom().nextInt(5) < 3 ? WHIRL : DROP;
      }

      @Override
      void play(ServerLevel level, int act) {
         GateS5Gears g = this.gears();
         if (act == DROP) {
            this.aim(this.age < 12 ? 10.0F : 0.0F);
            if (this.age == 1) {
               this.sound(SoundEvents.CHAIN_STEP, 1.4F, 0.6F);
            }
            if (this.age == 4) {
               Vec3 at = this.ahead(2.6);
               g.mark(this, at.x, at.y, at.z, 2.2, 18, 1.3F, p -> this.sound(SoundEvents.ANVIL_LAND, 1.0F, 0.6F));
            }
            if (this.age == 26) {
               this.opens();
            }
            this.ends(50);
            return;
         }
         if (this.age == 1) {
            this.sound(SoundEvents.BEACON_ACTIVATE, 1.4F, 0.8F);
         }
         if (this.age < 86 && this.mark != null) {
            this.face(this.mark.getX(), this.mark.getZ(), 5.0F);
            this.go(this.age < 20 ? 0.0 : 0.07);
         }
         for (int i = 0; i < BLOWS.length; i++) {
            if (this.age == BLOWS[i] - 15) {
               // the ground shows how wide the next round will be
               Vec3 at = this.position();
               g.lay("mark", this.ways().way < 0 ? GateS5Gears.TABLE : this.ways().way, g.localX(this.ways().way, at.x), g.stage.y(at.y) + 0.06, g.localZ(this.ways().way, at.z), 15, (float)wide(BLOWS[i]), 18);
            }
            if (this.age == BLOWS[i]) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.5F + 0.12F * i);
               double wide = wide(this.age);
               for (ServerPlayer player : this.hunters(8.0)) {
                  if (flat(this.getX(), this.getZ(), player) < wide + 0.3 && Math.abs(player.getY() - this.getY()) < 3.0 && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.6F))) {
                     Fight.throwBack(player, this.getX(), this.getZ(), this.throwing() * 0.7, 0.34);
                  }
               }
            }
         }
         if (this.age == 92) {
            this.opens();
         }
         this.ends(132);
      }
   }

   /** What stands before a sun. */
   static final class Occulter extends GateS5Folk {
      static final int ECLIPSE = FIRST, EDGE = FIRST + 1;
      static final int THROWN = 18, OUT = 20;
      private final Set<UUID> hit = new HashSet<>();
      private int threw = -200, way;
      private double x, z;
      private float yaw;

      Occulter(EntityType<? extends Occulter> type, Level level) {
         super(type, level, BossEvent.BossBarColor.WHITE);
      }

      @Override
      public String shape() {
         return "occulter";
      }

      @Override
      double near() {
         return 3.4;
      }

      @Override
      float turned() {
         return this.act() == REST || this.act() == EDGE && this.age < 26 || this.act() == ECLIPSE && this.age < THROWN ? 0.0F : 1.0F;
      }

      @Override
      int choose(ServerPlayer hunter, double distance) {
         if (distance > 3.6 && distance < 12.0 && this.tickCount - this.threw > 160) {
            this.threw = this.tickCount;
            return ECLIPSE;
         }
         return distance < 4.4 ? EDGE : 0;
      }

      /** How far out the disc is, so many ticks after it left. */
      static double out(double t) {
         return 12.0 * Math.sin(Mth.clamp(t / (2.0 * OUT), 0.0, 1.0) * Math.PI);
      }

      @Override
      void play(ServerLevel level, int act) {
         GateS5Gears g = this.gears();
         if (act == EDGE) {
            this.aim(this.age < 16 ? 8.0F : 0.0F);
            if (this.age == 12) {
               g.lane(this.ways().way, this.getX(), this.getY(), this.getZ(), this.getYRot(), 6.0, 1.8, 14);
               this.sound(SoundEvents.CHAIN_STEP, 1.6F, 0.5F);
            }
            if (this.age == 26) {
               this.strip(6.0, 1.8, 1.4F, null);
               this.sound(SoundEvents.ANVIL_LAND, 1.2F, 0.6F);
               Vec3 at = this.ahead(3.4);
               Fx.shards(level, at.x, at.y + 0.3, at.z, 20, 0.6, 0.4, 0xDFE9FF);
            }
            if (this.age == 32) {
               this.opens();
            }
            this.ends(58);
            return;
         }
         if (this.age < THROWN) {
            this.aim(this.age < 13 ? 9.0F : 0.0F);
            if (this.age == 4) {
               this.sound(SoundEvents.BEACON_DEACTIVATE, 1.6F, 0.6F);
            }
            if (this.age == 8) {
               g.lane(this.ways().way, this.getX(), this.getY(), this.getZ(), this.getYRot(), 12.0, 2.0, 12);
            }
            return;
         }
         if (this.age == THROWN) {
            this.way = this.ways().way < 0 ? GateS5Gears.TABLE : this.ways().way;
            this.x = g.localX(this.way, this.getX());
            this.z = g.localZ(this.way, this.getZ());
            this.yaw = this.getYRot();
            this.hit.clear();
            g.lay("disc", this.way, this.x, g.stage.y(this.getY()) + 1.1, this.z, Mth.floor(Mth.positiveModulo(this.yaw, 360.0F)), 1.0F, 2 * OUT);
            this.sound(SoundEvents.TRIDENT_THROW.value(), 1.6F, 0.5F);
         }
         double t = this.age - THROWN;
         if (t <= 2 * OUT) {
            if (t == OUT) {
               this.hit.clear();
            }
            double a = Math.toRadians(this.yaw), far = out(t);
            Vec3 at = g.world(this.way, this.x - Math.sin(a) * far, g.stage.y(this.getY()), this.z + Math.cos(a) * far);
            for (ServerPlayer player : this.hunters(20.0)) {
               if (flat(at.x, at.z, player) < 1.5 && Math.abs(player.getY() - at.y) < 1.9 && this.hit.add(player.getUUID()) && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.9F))) {
                  Fight.throwBack(player, at.x, at.z, this.throwing() * 0.8, 0.34);
               }
            }
            this.rest();
            if (t == 6) {
               this.opens();
            }
         } else {
            this.flag(OPEN, false);
            this.sound(SoundEvents.SHIELD_BLOCK, 1.4F, 0.5F);
            this.done(24);
         }
      }
   }

   static List<String> names() {
      return List.of("rowel", "oiler", "detent", "stray", "governor", "occulter");
   }
}
