package com.sololeveling;

import java.util.HashSet;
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
 * The Mainspring, Lord of gate s5 (docs/gates/s5-orrery.md, section 7). His key clicks as often as blows will come; after four
 * he is run down and lies open. He leaps from world to world, and his ribbon goes round everything that has no hill to hide behind.
 */
public final class GateS5Spring extends GateLord {
   /** {@code CHAIN + n - 1}: a chain of n blows, n from 1 to 4; {@link #SIX} after he has wound himself. */
   public static final int CHAIN = FIRST, SIX = FIRST + 4, LASH = FIRST + 5, SWEEP = FIRST + 6, SPRING = FIRST + 7, STAMP = FIRST + 8, HOOK = FIRST + 9, BARREL = FIRST + 10, MOONS = FIRST + 11, OVERWIND = FIRST + 12,
      UNWOUND = FIRST + 13, FALL = FIRST + 14, DOWN = FIRST + 15, BROKEN = FIRST + 16;
   /** Flags: run down and open; his ribbon goes the other way round. */
   public static final int OPEN = 0, BACK = 1;
   static final int BEAT = 13, LATE = 20, SWEEPS = 34, ROUND = 40, AGAIN = 14;
   private static final float BARE = 1.5F;
   private GateS5Ways ways;
   private ServerPlayer mark;
   private final Set<UUID> hit = new HashSet<>();
   private int last, toWay, flight, swept = -400, sprang = -400, wound = -900, stuck, blows, unwound = -900, fell = -900;
   private double toX, toZ;
   private float yaw, taken;
   private Vec3 from;
   private boolean six;
   /** Where the gate sends him next, or -1: in the third phase the table. */
   int sent = -1;

   public GateS5Spring(EntityType<? extends GateS5Spring> type, Level level) {
      super(type, level, BossEvent.BossBarColor.BLUE);
   }

   @Override
   public String shape() {
      return "mainspring";
   }

   private GateS5Gears gears() {
      return this.stage instanceof GateStage gate ? GateS5Gears.of(gate) : null;
   }

   private boolean red() {
      return this.stage instanceof GateStage gate && gate.red;
   }

   /** The world he is on, or -1. */
   int way() {
      return this.ways == null ? -1 : this.ways.way;
   }

   // ---------------------------------------------------------------- the clock of a chain, for his art too

   /** Blows of this act, 0 if it is no chain. */
   public static int many(int act) {
      return act >= CHAIN && act < SIX ? act - CHAIN + 1 : act == SIX ? 6 : 0;
   }

   /** The key clicks at 8, 16, ...: its last click, then twelve ticks. */
   public static int blow(int act, int i) {
      int n = many(act);
      return 8 * n + 12 + BEAT * i + (i == n - 1 && n > 1 ? LATE - BEAT : 0);
   }

   private static int ends(int act) {
      return blow(act, many(act) - 1) + 14;
   }

   // ---------------------------------------------------------------- being him

   @Override
   protected int waking() {
      return 80;
   }

   @Override
   protected int turns() {
      return 70;
   }

   @Override
   protected int dying() {
      return 90;
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.CHAIN_BREAK, 3.0F, 0.5F);
      this.sound(SoundEvents.WARDEN_EMERGE, 1.6F, 1.6F);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      GateS5Gears g = this.gears();
      if (g == null) {
         return;
      }
      if (this.ways == null) {
         this.ways = new GateS5Ways(this, 1.6);
         g.feet.add(this.ways);
      }
      this.ways.led = this.act() == SPRING && this.from != null;
      this.ways.kept(g);
      int act = this.act();
      if (act < FIRST) {
         this.flag(OPEN, false);
         this.flag(BACK, false);
      }
   }

   private void rest() {
      this.getNavigation().stop();
      this.setDeltaMovement(0.0, Math.min(0.0, this.getDeltaMovement().y), 0.0);
   }

   private void aim(float turn) {
      if (this.mark != null && this.mark.isAlive()) {
         this.face(this.mark.getX(), this.mark.getZ(), turn);
      }
      this.rest();
   }

   /** So far along where he looks, over no edge and through no hill. */
   private boolean go(GateS5Gears g, double blocks) {
      Vec3 ahead = this.ahead(1.0).subtract(this.position());
      this.getNavigation().stop();
      if (this.ways.way >= 0) {
         double x = this.ways.x(g) + ahead.x * (blocks + 1.4), z = this.ways.z(g) + ahead.z * (blocks + 1.4);
         double top = g.top(this.ways.way, Mth.floor(x + 0.5), Mth.floor(z + 0.5));
         if (top < -1.0 || top > this.getY() - g.stage.middle.getY() + 1.7) {
            this.rest();
            return false;
         }
      }
      this.move(MoverType.SELF, new Vec3(ahead.x * blocks, 0.0, ahead.z * blocks));
      this.setDeltaMovement(0.0, Math.min(0.0, this.getDeltaMovement().y), 0.0);
      this.hasImpulse = true;
      return true;
   }

   // ---------------------------------------------------------------- what he does next

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      GateS5Gears g = this.gears();
      if (g == null || this.ways == null) {
         return;
      }
      this.mark = hunter;
      int there = g.under(hunter), phase = this.phase();
      if (this.sent >= 0) {
         int to = this.sent;
         this.sent = -1;
         if (this.ways.way != to) {
            this.spring(g, to, 0, to == GateS5Gears.TABLE ? 3 : 0);
            return;
         }
      }
      if (this.ways.way >= 0 && this.ways.way < GateS5Gears.TABLE && !g.sky.there[this.ways.way]) {
         this.spring(g, GateS5Gears.TABLE, 0, 0);
         return;
      }
      if (this.gap > 0) {
         this.walk(g, hunter, distance, there);
         return;
      }
      if (there != this.ways.way) {
         // they are on another world
         if (there >= 0 && there != GateS5Orbit.COMET && this.tickCount - this.sprang > 50) {
            this.spring(g, there, g.localX(there, hunter.getX()), g.localZ(there, hunter.getZ()));
         } else if (distance < 14.0 && Math.abs(hunter.getY() - this.getY()) < 2.5) {
            this.begin(this.getRandom().nextBoolean() ? LASH : HOOK);
         } else if (there >= 0 || distance < 60.0) {
            this.begin(MOONS);
         }
         return;
      }
      int next = this.choose(hunter, distance, phase);
      if (next == SPRING) {
         this.spring(g, there, g.localX(there, hunter.getX()), g.localZ(there, hunter.getZ()));
      } else if (next != 0) {
         this.begin(next);
      } else {
         this.walk(g, hunter, distance, there);
      }
   }

   private void walk(GateS5Gears g, ServerPlayer hunter, double distance, int there) {
      if (there == this.ways.way && distance > 4.4) {
         if (this.ways.go(g, g.localX(there, hunter.getX()), g.localZ(there, hunter.getZ()), 1.0)) {
            return;
         }
      }
      this.aim(8.0F);
   }

   private void begin(int act) {
      this.last = act;
      this.hit.clear();
      this.stuck = 0;
      this.act(act);
   }

   private int choose(ServerPlayer hunter, double distance, int phase) {
      var random = this.getRandom();
      if (this.six) {
         if (distance < 6.0) {
            this.six = false;
            return SIX;
         }
         return distance > 10.0 ? SPRING : 0;
      }
      if (phase >= 2 && this.tickCount - this.wound > 700 && distance > 3.0 && random.nextInt(3) == 0) {
         this.wound = this.tickCount;
         return OVERWIND;
      }
      if (this.tickCount - this.swept > 260 && random.nextInt(3) == 0) {
         this.swept = this.tickCount;
         return SWEEP;
      }
      if (phase >= 3 && this.ways.way == GateS5Gears.TABLE) {
         if (this.tickCount - this.unwound > 300 && random.nextInt(2) == 0) {
            this.unwound = this.tickCount;
            return UNWOUND;
         }
         if (this.tickCount - this.fell > 380 && random.nextInt(2) == 0) {
            this.fell = this.tickCount;
            return FALL;
         }
      }
      if (this.off(hunter) > 100.0F && distance < 3.6 && this.last != STAMP) {
         return STAMP;
      }
      if (distance < 5.6) {
         int pick = random.nextInt(10);
         return pick < 2 && this.last != STAMP ? STAMP : pick < 3 ? CHAIN : pick < 5 ? CHAIN + 1 : pick < 7 ? CHAIN + 2 : CHAIN + 3;
      }
      int pick = random.nextInt(phase >= 2 ? 10 : 7);
      if (distance > 15.0) {
         return this.tickCount - this.sprang > 60 ? SPRING : phase >= 2 ? MOONS : 0;
      }
      return pick < 2 && this.last != LASH ? LASH : pick < 4 && this.last != HOOK ? HOOK : pick < 6 && this.last != SPRING ? SPRING : pick == 7 || pick == 8 ? BARREL : pick == 9 ? MOONS : 0;
   }

   private void spring(GateS5Gears g, int way, double x, double z) {
      int[] free = GateS5Ways.near(g, way, (int)Math.round(x), (int)Math.round(z));
      this.toWay = way;
      this.toX = free[0];
      this.toZ = free[1];
      this.from = null;
      this.sprang = this.tickCount;
      Vec3 to = g.world(way, this.toX, 0, this.toZ);
      this.flight = (int)Mth.clamp(16 + to.distanceTo(this.position()) * 0.55, 22, 50);
      this.begin(SPRING);
      double top = g.top(way, free[0], free[1]);
      Vec3 at = g.world(way, this.toX, top, this.toZ);
      g.mark(this, at.x, at.y, at.z, 3.0, 24 + this.flight, 1.4F, p -> {
         this.sound(SoundEvents.GENERIC_EXPLODE.value(), 1.4F, 0.6F);
         this.sound(SoundEvents.ANVIL_LAND, 1.6F, 0.5F);
      });
   }

   /** Ticks his flight takes, for his art: from the height of it. */
   private void springing(GateS5Gears g) {
      if (this.age <= 24) {
         Vec3 to = g.world(this.toWay, this.toX, 0, this.toZ);
         this.face(to.x, to.z, 14.0F);
         this.rest();
         if (this.age == 2) {
            this.sound(SoundEvents.PISTON_CONTRACT, 2.0F, 0.5F);
         }
         return;
      }
      if (this.from == null) {
         this.from = this.position();
         this.ways.led = true;
         this.sound(SoundEvents.PISTON_EXTEND, 2.4F, 0.5F);
      }
      double top = g.top(this.toWay, Mth.floor(this.toX + 0.5), Mth.floor(this.toZ + 0.5));
      if (top < -1.0) {
         // it is gone: to the table then
         this.toWay = GateS5Gears.TABLE;
         this.toX = this.toZ = 0;
         top = 0;
      }
      Vec3 to = g.world(this.toWay, this.toX, top, this.toZ);
      double t = Math.min(1.0, (this.age - 24) / (double)this.flight);
      this.setDeltaMovement(Vec3.ZERO);
      this.fallDistance = 0.0F;
      this.setPos(this.from.lerp(to, t).add(0.0, Math.sin(t * Math.PI) * (5.0 + this.flight * 0.12), 0.0));
      if (t >= 1.0) {
         this.ways.way = this.toWay;
         this.ways.led = false;
         this.from = null;
         this.done(22);
      }
   }

   // ---------------------------------------------------------------- the blows

   @Override
   protected void strike(ServerLevel level, int act) {
      GateS5Gears g = this.gears();
      if (g == null || this.ways == null) {
         this.done(20);
         return;
      }
      if (many(act) > 0) {
         this.chain(level, g, act);
         return;
      }
      switch (act) {
         case LASH -> {
            this.aim(this.age < 13 ? 10.0F : 0.0F);
            if (this.age == 6) {
               this.sound(SoundEvents.CHAIN_PLACE, 1.8F, 0.6F);
            }
            if (this.age == 13) {
               g.lane(this.ways.way, this.getX(), this.getY(), this.getZ(), this.getYRot(), 15.0, 1.6, 8);
            }
            if (this.age == 20) {
               GateS5Folk.strip(this, this.position(), this.getYRot(), 15.0, 1.6, 1.0F, null);
               this.sound(SoundEvents.TRIDENT_THROW.value(), 2.0F, 0.7F);
            }
            if (this.age >= 34) {
               this.done(12);
            }
         }
         case SWEEP -> this.sweep(level, g);
         case SPRING -> this.springing(g);
         case STAMP -> {
            this.rest();
            if (this.age == 1) {
               g.mark(this, this.getX(), this.getY(), this.getZ(), 3.6, 18, 0.8F, p -> this.sound(SoundEvents.ANVIL_LAND, 1.4F, 0.5F));
            }
            if (this.age >= 32) {
               this.done(12);
            }
         }
         case HOOK -> this.hook(level, g);
         case BARREL -> this.barrel(level, g);
         case MOONS -> {
            this.aim(5.0F);
            if (this.age == 6 || this.age == 20 || this.age == 34) {
               ServerPlayer hunter = this.age == 6 ? this.mark : this.nearest();
               if (hunter != null) {
                  this.sound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 1.4F, 0.6F);
                  this.moon(g, hunter);
               }
            }
            if (this.age >= 54) {
               this.done(16);
            }
         }
         case OVERWIND -> {
            this.rest();
            if (this.age == 1) {
               this.taken = 0.0F;
               this.blows = 0;
            }
            if (this.age % 9 == 0) {
               this.sound(SoundEvents.SPYGLASS_USE, 2.4F, 0.6F + this.age * 0.008F);
            }
            if (this.age % 20 == 10) {
               Vec3 key = this.ahead(-2.4);
               Fx.motes(level, key.x, key.y + 5.6, key.z, 8, 0.6, 0.03, 0xFFD070);
            }
            if (this.age >= 110) {
               this.six = true;
               this.sound(SoundEvents.ANVIL_USE, 1.6F, 1.4F);
               this.done(6);
            }
         }
         case UNWOUND -> {
            this.rest();
            if (this.age == 1) {
               this.sound(SoundEvents.WARDEN_SONIC_CHARGE, 1.6F, 1.4F);
            }
            for (int i = 0; i < 4; i++) {
               double r = 4 + 3 * i;
               if (this.age == 6 + 11 * i) {
                  g.lay("mark", this.ways.way, this.ways.x(g), 0.06, this.ways.z(g), 30, (float)r, 32);
               }
               if (this.age == 36 + 11 * i) {
                  this.ring(g, r);
               }
            }
            if (this.age >= 86) {
               this.done(16);
            }
         }
         case FALL -> this.worldFall(g);
         case DOWN, BROKEN -> {
            this.rest();
            if (this.age == 1) {
               this.flag(OPEN, true);
               this.sound(SoundEvents.CHAIN_BREAK, 2.4F, 0.6F);
               this.sound(SoundEvents.BEACON_DEACTIVATE, 1.6F, 0.6F);
            }
            if (this.age >= (act == DOWN ? 50 : 70)) {
               this.flag(OPEN, false);
               this.done(20);
            }
         }
         default -> this.done(20);
      }
   }

   private void chain(ServerLevel level, GateS5Gears g, int act) {
      int n = many(act);
      if (this.age % 8 == 0 && this.age <= 8 * n) {
         this.sound(SoundEvents.LEVER_CLICK, 3.0F, 0.7F + 0.16F * (this.age / 8));
         this.sound(SoundEvents.SPYGLASS_USE, 2.4F, 0.6F + 0.14F * (this.age / 8));
      }
      if (this.age <= 8 * n) {
         this.aim(8.0F);
         return;
      }
      for (int i = 0; i < n; i++) {
         int at = blow(act, i), left = at - this.age;
         if (left < 0) {
            continue;
         }
         boolean end = i == n - 1;
         if (end && left == 12 && n > 2) {
            // the last may go to whoever stands behind him
            this.hunters(6.0).stream().filter(p -> this.off(p) > 110.0F).findFirst().ifPresent(p -> this.mark = p);
         }
         if (left > 4) {
            this.aim(16.0F);
         } else if (left > 0) {
            boolean room = this.mark == null || flat(this.getX(), this.getZ(), this.mark) > 3.0;
            if (room) {
               this.go(g, 0.3);
            } else {
               this.rest();
            }
         } else {
            this.swing(5.4, 120.0F, end && n > 1 ? 1.3F : 0.7F);
            Vec3 f = this.ahead(3.2);
            Fx.slash(level, f.x, f.y + 1.6, f.z, end ? 5 : 3, 0.9, 0x5A8CF4);
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, end ? 0.45F : 0.7F);
            this.sound(SoundEvents.CHAIN_HIT, 1.8F, end ? 0.5F : 0.8F);
         }
         break;
      }
      if (this.age >= ends(act)) {
         if (n >= 4) {
            this.begin(DOWN);
         } else {
            this.done(12 + 2 * n);
         }
      }
   }

   /** Where his ribbon points in the great turn, in degrees from where he looks, or -1 while it does not go. */
   public static double round(double t, boolean twice) {
      if (t >= SWEEPS && t <= SWEEPS + ROUND) {
         return 360.0 * (t - SWEEPS) / ROUND;
      }
      double again = SWEEPS + ROUND + AGAIN;
      return twice && t >= again && t <= again + ROUND ? 360.0 - 360.0 * (t - again) / ROUND : -1.0;
   }

   private void sweep(ServerLevel level, GateS5Gears g) {
      boolean twice = this.red();
      if (this.age == 1) {
         this.flag(BACK, twice);
         this.sound(SoundEvents.PISTON_CONTRACT, 2.4F, 0.5F);
      }
      if (this.age < 24) {
         this.aim(6.0F);
         this.yaw = this.getYRot();
      } else {
         this.rest();
      }
      if (this.age == 12) {
         g.lay("mark", this.ways.way, this.ways.x(g), g.stage.y(this.getY()) + 0.06, this.ways.z(g), 22, 15.0F, 24);
      }
      if (this.age == SWEEPS || twice && this.age == SWEEPS + ROUND + AGAIN) {
         this.hit.clear();
         this.sound(SoundEvents.TRIDENT_RIPTIDE_3.value(), 2.0F, 0.6F);
      }
      double now = round(this.age, twice), was = round(this.age - 1, twice);
      if (now >= 0.0 && was >= 0.0) {
         double lo = Math.min(now, was) - 3.0, hi = Math.max(now, was) + 3.0;
         for (ServerPlayer player : this.hunters(18.0)) {
            double far = flat(this.getX(), this.getZ(), player), up = player.getY() - this.getY();
            double at = Mth.positiveModulo(Math.toDegrees(Math.atan2(player.getZ() - this.getZ(), player.getX() - this.getX())) - 90.0 - this.yaw, 360.0);
            boolean there = at >= lo && at <= hi || at + 360.0 <= hi || at - 360.0 >= lo;
            if (!there || far > 16.2 || far < 1.2 || up > 0.75 || up < -1.6 || this.hit.contains(player.getUUID())) {
               continue;
            }
            int way = g.under(player);
            if (way == this.ways.way && g.covered(way, this.ways.x(g), this.ways.z(g), g.localX(way, player.getX()), g.localZ(way, player.getZ()), g.stage.y(this.getY()) + 0.9)) {
               continue;
            }
            this.hit.add(player.getUUID());
            if (Fight.hurt(player, Fight.area(this), this.power(1.1F))) {
               Fight.throwBack(player, this.getX(), this.getZ(), 3.2, 0.4);
            }
         }
      }
      if (this.age >= SWEEPS + ROUND + (twice ? AGAIN + ROUND : 0) + 12) {
         this.done(20);
      }
   }

   private void hook(ServerLevel level, GateS5Gears g) {
      this.aim(this.age < 15 || this.age > 26 && this.age < 38 ? 12.0F : 0.0F);
      if (this.age == 4) {
         this.sound(SoundEvents.CHAIN_STEP, 2.0F, 0.6F);
      }
      if (this.age == 14) {
         g.lane(this.ways.way, this.getX(), this.getY(), this.getZ(), this.getYRot(), 16.0, 1.4, 9);
      }
      if (this.age == 22) {
         this.sound(SoundEvents.TRIDENT_THROW.value(), 2.0F, 0.5F);
         ServerPlayer first = null;
         double a = Math.toRadians(this.getYRot()), least = 17.0;
         for (ServerPlayer player : this.hunters(20.0)) {
            double rx = player.getX() - this.getX(), rz = player.getZ() - this.getZ(), along = -rx * Math.sin(a) + rz * Math.cos(a), off = Math.abs(rx * Math.cos(a) + rz * Math.sin(a));
            if (along > 0.0 && along < least && off < 1.0 && Math.abs(player.getY() - this.getY()) < 2.8) {
               least = along;
               first = player;
            }
         }
         if (first != null && Fight.hurt(first, this.damageSources().mobAttack(this), this.power(0.6F))) {
            Fight.fling(first, this.ahead(3.0), 0.9);
            this.mark = first;
         }
      }
      if (this.age == 42) {
         this.swing(5.4, 110.0F, 1.0F);
         Vec3 f = this.ahead(3.0);
         Fx.slash(level, f.x, f.y + 1.6, f.z, 3, 0.8, 0x5A8CF4);
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.5F);
      }
      if (this.age >= 56) {
         this.done(14);
      }
   }

   private void barrel(ServerLevel level, GateS5Gears g) {
      if (this.age <= 24) {
         this.aim(this.age < 15 ? 10.0F : 0.0F);
         if (this.age == 4) {
            this.sound(SoundEvents.GRINDSTONE_USE, 2.0F, 0.6F);
         }
         if (this.age == 14) {
            g.lane(this.ways.way, this.getX(), this.getY(), this.getZ(), this.getYRot(), 14.0, 3.2, 11);
         }
         return;
      }
      if (this.stuck > 0) {
         this.rest();
         if (this.age >= this.stuck + 40) {
            this.flag(OPEN, false);
            this.done(16);
         }
         return;
      }
      boolean went = this.go(g, 0.7);
      GateS5Folk.strip(this, this.position(), this.getYRot(), 2.2, 3.2, 1.2F, this.hit);
      if (this.age % 3 == 0) {
         this.sound(SoundEvents.MINECART_RIDING, 0.6F, 0.7F);
         Fx.shards(level, this.getX(), this.getY() + 0.2, this.getZ(), 6, 0.8, 0.3, 0xFFD890);
      }
      if (!went) {
         // a horn or a hill stops him and he sticks; at an edge he only stops
         Vec3 on = this.ahead(2.4);
         double top = g.top(this.ways.way, Mth.floor(g.localX(this.ways.way, on.x) + 0.5), Mth.floor(g.localZ(this.ways.way, on.z) + 0.5));
         if (top > 1.0) {
            this.stuck = this.age;
            this.flag(OPEN, true);
            this.sound(SoundEvents.ANVIL_LAND, 2.0F, 0.5F);
         } else {
            this.done(20);
         }
      } else if (this.age >= 44) {
         this.done(18);
      }
   }

   private void moon(GateS5Gears g, ServerPlayer hunter) {
      Vec3 at = hunter.position();
      double x = this.stage.x(at.x), z = this.stage.z(at.z);
      int way = Math.hypot(x, z) < 14.6 ? GateS5Gears.TABLE : Math.max(-1, g.sky.over(x, z));
      g.lay("moon", way < 0 ? GateS5Gears.TABLE : way, g.localX(way, at.x), this.stage.y(at.y), g.localZ(way, at.z), 26, 1.0F, 28);
      g.mark(this, at.x, at.y, at.z, 1.9, 26, 0.9F, p -> this.level().playSound(null, p.x, p.y, p.z, SoundEvents.GENERIC_EXPLODE.value(), net.minecraft.sounds.SoundSource.HOSTILE, 1.2F, 1.0F));
   }

   /** One ring of the ribbon he has let go, running over the ground: jump it. */
   private void ring(GateS5Gears g, double r) {
      g.lay("wave", this.ways.way, this.ways.x(g), g.stage.y(this.getY()), this.ways.z(g), 0, (float)r, 7);
      this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 1.6F, 0.5F + 0.04F * (float)r);
      for (ServerPlayer player : this.hunters(18.0)) {
         if (Math.abs(flat(this.getX(), this.getZ(), player) - r) < 1.1 && player.getY() - this.getY() < 0.6 && Fight.hurt(player, Fight.area(this), this.power(0.8F))) {
            Fight.throwBack(player, this.getX(), this.getZ(), 2.4, 0.4);
         }
      }
   }

   /** He drags the innermost world against the table's edge. */
   private void worldFall(GateS5Gears g) {
      if (this.age < 30) {
         this.face(this.stage.world(g.sky.x[3], 0, g.sky.z[3]).x, this.stage.world(g.sky.x[3], 0, g.sky.z[3]).z, 12.0F);
      }
      this.rest();
      if (this.age == 1) {
         this.sound(SoundEvents.CHAIN_STEP, 2.4F, 0.4F);
         this.stage.prop("third", 0, 0, 0, 0, 50).passing(54);
      }
      if (this.age % 10 == 5 && this.age < 50) {
         this.stage.sound(SoundEvents.CHAIN_HIT, g.sky.x[3], 0, g.sky.z[3], 2.4F, 0.4F);
      }
      if (this.age == 50) {
         double a = g.sky.angle[3];
         this.stage.sound(SoundEvents.GENERIC_EXPLODE.value(), Math.cos(Math.toRadians(a)) * 13, 0, Math.sin(Math.toRadians(a)) * 13, 4.0F, 0.5F);
         for (ServerPlayer player : this.hunters(40.0)) {
            double x = this.stage.x(player.getX()), z = this.stage.z(player.getZ());
            if (Math.hypot(x, z) < 14.8 && Math.hypot(x, z) > 1.5 && Math.abs(Mth.wrapDegrees(Math.toDegrees(Math.atan2(z, x)) - a)) < 60.0 && Math.abs(this.stage.y(player.getY())) < 2.5
               && Fight.hurt(player, Fight.area(this), this.power(1.5F))) {
               Vec3 edge = this.stage.world(Math.cos(Math.toRadians(a)) * 20, 0, Math.sin(Math.toRadians(a)) * 20);
               Fight.throwBack(player, edge.x, edge.z, 3.4, 0.5);
            }
         }
      }
      if (this.age >= 66) {
         this.done(16);
      }
   }

   // ---------------------------------------------------------------- blows he takes

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && source.getEntity() instanceof ServerPlayer hunter) {
         if (this.flag(OPEN)) {
            amount *= BARE;
            Fx.shards((ServerLevel)this.level(), this.getX(), this.getY() + 5.0, this.getZ(), 6, 0.6, 0.3, 0xDFE9FF);
         }
         if (this.act() == OVERWIND && this.off(hunter) > 100.0F) {
            float before = this.getHealth();
            boolean did = super.hurt(source, amount);
            this.taken += Math.max(0.0F, before - this.getHealth());
            this.blows += did ? 1 : 0;
            if (did) {
               this.sound(SoundEvents.ANVIL_PLACE, 0.8F, 1.6F);
            }
            if (this.act() == OVERWIND && (this.blows >= 8 || this.taken >= (this.getHealth() + this.taken - this.floorHealth()) * 0.1F)) {
               this.begin(BROKEN);
            }
            return did;
         }
      }
      return super.hurt(source, amount);
   }

   /** Heavier than most: he throws a hunter off no world. */
   @Override
   protected double throwing() {
      return this.way() == GateS5Gears.TABLE ? 4.5 : 2.8;
   }

   @Override
   protected void turning(ServerLevel level, int phase) {
      this.rest();
      if (this.age == 1) {
         this.sound(SoundEvents.CHAIN_BREAK, 3.0F, 0.5F);
         this.flag(OPEN, false);
      }
      if (this.age == 24) {
         this.sound(SoundEvents.WARDEN_ROAR, 1.6F, 1.7F);
         for (ServerPlayer player : this.hunters(8.0)) {
            if (flat(this.getX(), this.getZ(), player) < 6.0) {
               Fight.throwBack(player, this.getX(), this.getZ(), 3.0, 0.4);
            }
         }
      }
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.CHAIN_HIT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.CHAIN_BREAK;
   }
}
