package com.sololeveling;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Crumb, the Rat King: a mouse that ate for an age. First on two feet with a fork, his court knotted to his tail; then,
 * without either, a rat. He keeps the flame's rule as all his folk do. (docs/gates/c7-giants-table.md, section 8)
 */
public final class GateC7Crumb extends GateLord {
   public static final int FORK = FIRST, KNOT = FIRST + 1, SCURRY = FIRST + 2, SUGAR = FIRST + 3, TALLOW = FIRST + 4, BITES = FIRST + 5, SCRUFF = FIRST + 6, NIGHT = FIRST + 7, HOLDS = FIRST + 8, FLUNG = FIRST + 9;
   public static final int COWER = GateC7Rat.COWER, OPEN = GateC7Rat.OPEN;
   /**
    * For his art: eyes red; on four feet; no fork; no knot; stuck head first; sits in the spoon; gone but for his eyes; on
    * his back; eats; the run is on; sorts his court; hands ring from the fork; comes up over the edge.
    */
   public static final int BOLD = 0, FOUR = 1, NOFORK = 2, NOKNOT = 3, STUCK = 4, SEATED = 5, GONE = 6, ONBACK = 7, EATS = 8, RUNS = 9, SORTS = 10, RINGS = 11, CLIMBS = 12;
   private static final int WARN = GateC7Rat.WARN;

   private final int[] ready = new int[12];
   private final Set<Integer> hit = new HashSet<>();
   private Vec3 way = Vec3.ZERO, from = Vec3.ZERO, spot = Vec3.ZERO;
   private double lane;
   private int openFor, dazzled = -1, last = SLEEP, round = 1, seatFor, missed;
   private boolean parried, second, court, climbs;
   private ServerPlayer mark;

   public GateC7Crumb(EntityType<? extends GateC7Crumb> type, Level level) {
      super(type, level, BossEvent.BossBarColor.YELLOW);
   }

   @Override
   public String shape() {
      return "crumb";
   }

   @Override
   protected int waking() {
      return 60;
   }

   @Override
   protected int turns() {
      return 70;
   }

   @Override
   protected int dying() {
      return 70;
   }

   @Override
   protected double throwing() {
      return 6.0;
   }

   @Override
   protected boolean kicks() {
      return !this.flag(GONE) && this.act() != OPEN && this.act() != COWER && this.act() != HOLDS && this.act() != FLUNG;
   }

   @Override
   protected EntityDimensions getDefaultDimensions(Pose pose) {
      return this.form() == 2 ? EntityDimensions.scalable(2.8F, 2.9F).withEyeHeight(2.0F) : super.getDefaultDimensions(pose);
   }

   private GateStage gate() {
      return this.stage instanceof GateStage gate ? gate : null;
   }

   private boolean hold() {
      GateStage gate = this.gate();
      return gate != null && gate.clear == GateRoll.Clear.HOLD;
   }

   private boolean low() {
      return GateC7Rat.flame(this.gate()) == GateC7.LOW;
   }

   private boolean flare() {
      return GateC7Rat.flame(this.gate()) == GateC7.FLARE;
   }

   private boolean heavy() {
      return !this.low() || GateC7.since(this.gate()) > 20;
   }

   private boolean ready(int act) {
      return this.tickCount >= this.ready[act - FIRST];
   }

   private void again(int act, int ticks) {
      this.ready[act - FIRST] = this.tickCount + ticks;
   }

   private void rest(int ticks) {
      int less = (int)(ticks * (this.phase() >= 2 ? 0.85 : 1));
      this.done(this.low() ? less / 2 : less);
   }

   private void open(int ticks) {
      this.openFor = ticks;
      this.setDeltaMovement(0, Math.min(0, this.getDeltaMovement().y), 0);
      this.act(OPEN);
   }

   private void open(int ticks, int how) {
      this.open(ticks);
      this.flag(how, true);
   }

   // ---------------------------------------------------------------- what can touch him

   @Override
   protected boolean untouched(DamageSource source) {
      return this.flag(GONE) || super.untouched(source);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && this.flare()) {
         amount *= 1.25F;
      }
      return super.hurt(source, amount);
   }

   @Override
   protected void parried(ServerPlayer player) {
      this.parried = true;
   }

   // ---------------------------------------------------------------- every tick

   /** He comes up over the edge of the table instead of from under a cover. */
   void climb() {
      this.flag(EATS, false);
      this.flag(CLIMBS, true);
      this.climbs = true;
      this.setNoGravity(true);
      this.from = this.position();
   }

   @Override
   protected void woken(ServerLevel level) {
      this.flag(this.climbs ? CLIMBS : EATS, true);
      for (int act : new int[] {SUGAR, TALLOW}) {
         this.again(act, 260 + this.random.nextInt(120));
      }
      this.again(KNOT, 60);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      int act = this.act();
      if (act != this.last) {
         this.changed(act);
      }
      if (this.tickCount % 4 == 0) {
         this.flag(BOLD, this.low());
      }
      GateStage gate = this.gate();
      if (act == WAKE) {
         this.entering(level);
      } else if (act == REST && gate != null && this.flare() && this.dazzled != gate.memory.getOrDefault("round", 0)) {
         this.dazzled = gate.memory.getOrDefault("round", 0);
         this.act(COWER);
      }
      if (act == REST && this.random.nextInt(140) == 0) {
         this.sound(SoundEvents.FOX_SNIFF, 2.0F, 0.45F);
      }
      if (!this.court && this.phase() == this.phases() && this.phases() > 1 && this.getHealth() < this.getMaxHealth() * 0.25F && act != TURN && act != WAKE && this.isAlive()) {
         this.court = true;
         this.sound(SoundEvents.FOX_SCREECH, 2.0F, 0.6F);
         this.callCourt();
      }
   }

   /** The one place where a move is let go of, however it ended. */
   private void changed(int act) {
      this.last = act;
      for (int bit : new int[] {STUCK, SEATED, GONE, ONBACK, EATS, RUNS, SORTS, RINGS, CLIMBS}) {
         boolean keeps = act == OPEN && (bit == STUCK || bit == ONBACK || bit == SORTS || bit == RINGS) || act == WAKE && (bit == EATS || bit == CLIMBS);
         if (!keeps) {
            this.flag(bit, false);
         }
      }
      this.flag(FOUR, this.phase() == 2 || act == SCURRY || act == BITES || act == SCRUFF || act == NIGHT);
      this.setNoGravity(act == WAKE && this.climbs);
      this.parried = false;
      this.missed = 0;
      this.hit.clear();
      GateStage gate = this.gate();
      if (act != SUGAR && gate != null) {
         GateC7.of(gate).rises();
      }
      if (act != HOLDS && Holds.of(this) != null) {
         Holds.drop(this);
      }
   }

   private void entering(ServerLevel level) {
      if (this.climbs) {
         double k = Math.clamp((this.age - 14) / 24.0, 0, 1);
         this.setDeltaMovement(Vec3.ZERO);
         this.setPos(this.from.x, this.from.y + 7 * Math.min(1, k * 1.35), this.from.z + 5 * Math.max(0, k * 1.5 - 0.5));
         if (this.age == 4 || this.age == 12) {
            this.sound(SoundEvents.CHAIN_HIT, 2.4F, 0.6F);
         }
         if (this.age == 40) {
            this.setNoGravity(false);
            this.sound(SoundEvents.RAVAGER_STEP, 2.4F, 0.6F);
         }
      } else if (this.age < 26 && this.age % 7 == 2) {
         this.sound(SoundEvents.GENERIC_EAT, 2.0F, 0.6F);
         Vec3 at = this.ahead(1.6);
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SPONGE.defaultBlockState()), at.x, this.getY() + 2.6, at.z, 8, 0.3, 0.2, 0.3, 0.05);
      }
      if (this.age == 30 && !this.climbs) {
         this.sound(SoundEvents.PLAYER_BURP, 2.4F, 0.5F);
      }
      if (this.age == 44) {
         this.sound(SoundEvents.TRIDENT_HIT_GROUND, 2.4F, 0.6F);
      }
      if (this.age == 50) {
         this.sound(SoundEvents.FOX_SCREECH, 3.0F, 0.5F);
      }
      ServerPlayer hunter = this.closest();
      if (hunter != null && this.age > 28) {
         this.face(hunter.getX(), hunter.getZ(), 8);
      }
   }

   private void callCourt() {
      GateStage gate = this.gate();
      if (gate == null) {
         return;
      }
      int n = gate.count(2);
      for (int i = 0; i < n; i++) {
         double yaw = this.getYRot() + 180 + (i - (n - 1) / 2.0) * 60;
         Vec3 at = this.position().add(GateA3Creature.way(yaw).scale(1.8));
         double y = GateA3Creature.ground(this.level(), at.x, this.getY(), at.z, 3);
         if (Double.isNaN(y)) {
            at = this.position();
            y = at.y;
         }
         GateC7Folk.Nibbler one = gate.add(0, GateC7.NIBBLER.get(), gate.x(at.x), gate.y(y), gate.z(at.z), (float)yaw);
         if (one != null) {
            GateStage.worthless(one);
            one.off(yaw);
         }
      }
   }

   // ---------------------------------------------------------------- the turn

   @Override
   protected void turning(ServerLevel level, int phase) {
      GateStage gate = this.gate();
      if (phase >= 3) {
         // he takes his fork again
         this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
         if (this.age == 2) {
            this.sound(SoundEvents.FOX_SCREECH, 3.0F, 0.4F);
         }
         if (this.age == 24) {
            this.flag(NOFORK, false);
            this.flag(FOUR, false);
            this.sound(SoundEvents.TRIDENT_RETURN, 3.0F, 0.6F);
            if (gate != null) {
               GateC7.of(gate).forkGone();
            }
         }
         if (this.age == 50) {
            this.sound(SoundEvents.TRIDENT_THUNDER.value(), 1.4F, 1.4F);
            this.shove(level);
         }
         return;
      }
      if (this.age <= 20) {
         this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
      }
      if (this.age == 4) {
         this.sound(SoundEvents.FOX_SCREECH, 3.0F, 0.45F);
      }
      if (this.age == 10) {
         this.flag(NOFORK, true);
         this.sound(SoundEvents.TRIDENT_THROW.value(), 2.4F, 0.6F);
         if (gate != null) {
            Vec3 at = this.ahead(4.5);
            double y = GateA3Creature.ground(level, at.x, this.getY(), at.z, 3);
            GateC7.of(gate).forkAt(gate.x(at.x), Double.isNaN(y) ? gate.y(this.getY()) : gate.y(y), gate.z(at.z), this.getYRot());
         }
         this.shove(level);
      }
      if (this.age == 20) {
         this.flag(NOKNOT, true);
         this.sound(SoundEvents.FOX_BITE, 2.4F, 0.6F);
         this.sound(SoundEvents.RABBIT_HURT, 2.0F, 1.2F);
         this.callCourt();
      }
      if (this.age > 22 && gate != null && !this.hold()) {
         // to the candle, and a bite out of its foot
         Vec3 foot = gate.world(0, 0, GateC7Place.CANDLEZ + 11.5), to = foot.subtract(this.position());
         double far = to.horizontalDistance();
         if (far > 1.2 && this.age < 56) {
            this.face(foot.x, foot.z, 30);
            double v = Math.min(0.95, far / Math.max(4, 56 - this.age) + 0.25);
            this.setDeltaMovement(to.x / far * v, this.onGround() ? 0 : -0.2, to.z / far * v);
            this.hasImpulse = true;
            this.flag(RUNS, true);
         } else {
            this.flag(RUNS, false);
            this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
            Vec3 candle = gate.world(0, 0, GateC7Place.CANDLEZ);
            this.face(candle.x, candle.z, 30);
            if (this.age % 5 == 0) {
               this.sound(SoundEvents.GENERIC_EAT, 2.0F, 0.6F);
            }
         }
      }
      if (this.age == 62 && gate != null) {
         gate.sound(SoundEvents.BLAZE_SHOOT, 0, 44, GateC7Place.CANDLEZ, 5.0F, 0.6F);
      }
   }

   private void shove(ServerLevel level) {
      Fx.ring(level, this.getX(), this.getY() + 0.2, this.getZ(), WARN);
      for (ServerPlayer one : this.hunters(6)) {
         Fight.throwBack(one, this.getX(), this.getZ(), 5, 0.35);
      }
   }

   // ---------------------------------------------------------------- what he chooses

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.gap <= 0 && this.choose(level, hunter, distance)) {
         return;
      }
      if (this.gap > 12 && distance < 6 && this.phase() == 2) {
         // round them, low
         Vec3 to = this.position().subtract(hunter.position());
         double a = Math.atan2(to.z, to.x) + 0.5 * this.round;
         if (this.random.nextInt(50) == 0) {
            this.round = -this.round;
         }
         double x = hunter.getX() + Math.cos(a) * 6, z = hunter.getZ() + Math.sin(a) * 6, y = GateA3Creature.ground(level, x, this.getY(), z, 2);
         if (!Double.isNaN(y) && (this.tickCount % 6 == 0 || this.getNavigation().isDone())) {
            this.getNavigation().moveTo(x, y, z, 1.2);
         }
         return;
      }
      this.stalk(hunter, this.phase() == 2 ? 3.0 : 4.4, this.phase() == 2 ? 1.25 : 1.0);
   }

   private boolean choose(ServerLevel level, ServerPlayer hunter, double distance) {
      GateStage gate = this.gate();
      boolean flat = Math.abs(hunter.getY() - this.getY()) < 3;
      int phase = this.phase();
      if (phase >= 2 && this.low() && GateC7.since(gate) > 6 && GateC7.since(gate) < 34 && this.ready(NIGHT)) {
         this.mark = this.loneliest();
         if (this.mark != null) {
            this.again(NIGHT, 200);
            this.act(NIGHT);
            return true;
         }
      }
      if (gate != null && phase == 1 && !this.hold() && this.heavy() && this.ready(SUGAR) && this.onFar()) {
         // to the tilting spoon, if there is a way in four seconds
         Vec3 seat = GateC7.of(gate).seat();
         if (this.position().distanceTo(seat) < 3.2) {
            this.again(SUGAR, 620);
            this.act(SUGAR);
            return true;
         }
         if (++this.seatFor > 90) {
            this.seatFor = 0;
            this.again(SUGAR, 300);
         } else {
            if (this.tickCount % 6 == 0 || this.getNavigation().isDone()) {
               this.getNavigation().moveTo(seat.x, seat.y, seat.z, 1.5);
            }
            if (distance > 5 || !flat) {
               return true;
            }
         }
      }
      if (!this.hold() && this.heavy() && this.ready(TALLOW) && this.onDish() && this.onFar()) {
         this.again(TALLOW, 420);
         this.act(TALLOW);
         return true;
      }
      if (flat && this.heavy() && this.ready(SCURRY) && distance > 6 && distance < 26 && this.hasLineOfSight(hunter)) {
         this.second = false;
         this.again(SCURRY, phase == 2 ? 170 : 220);
         this.act(SCURRY);
         return true;
      }
      if (!flat) {
         return false;
      }
      if (phase >= 2 && distance < 7 && this.ready(SCRUFF) && Holds.can(hunter)) {
         this.again(SCRUFF, 280);
         this.act(SCRUFF);
         return true;
      }
      if (phase != 2) {
         int close = (int)this.hunters(6).stream().count();
         if (phase == 1 && distance < 5.4 && this.ready(KNOT) && (close > 1 || this.random.nextInt(3) == 0 || this.off(hunter) > 80)) {
            this.again(KNOT, 190);
            this.act(KNOT);
            return true;
         }
         if (distance < 6.4) {
            this.act(phase == 3 && this.random.nextInt(3) == 0 ? BITES : FORK);
            return true;
         }
      } else if (distance < 5.5) {
         this.act(BITES);
         return true;
      }
      return false;
   }

   private boolean onFar() {
      GateStage gate = this.gate();
      return gate != null && gate.z(this.getZ()) < GateC7Place.FAR1;
   }

   private boolean onDish() {
      GateStage gate = this.gate();
      return gate != null && Math.hypot(gate.x(this.getX()), gate.z(this.getZ()) - GateC7Place.DISHZ) < GateC7Place.DISHR;
   }

   /** The hunter farthest from every other one. */
   private ServerPlayer loneliest() {
      List<ServerPlayer> all = this.hunters(40).stream().filter(p -> Math.abs(p.getY() - this.getY()) < 4).toList();
      return all.stream().max(Comparator.comparingDouble(p -> all.stream().filter(o -> o != p).mapToDouble(o -> o.distanceToSqr(p)).min().orElse(0))).orElse(null);
   }

   // ---------------------------------------------------------------- what he does

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case COWER -> {
            if (this.age == 1) {
               this.sound(SoundEvents.FOX_HURT, 2.0F, 0.5F);
            }
            if (this.age >= 40) {
               this.done(16);
            }
         }
         case OPEN -> {
            if (this.age % 6 == 1) {
               GateC7.stars(level, this);
            }
            if (this.age >= this.openFor) {
               this.done(14);
            }
         }
         case FORK -> this.fork(hunter);
         case KNOT -> this.knot(level);
         case SCURRY -> this.scurry(level, hunter);
         case SUGAR -> this.sugar(level);
         case FLUNG -> this.flung(level);
         case TALLOW -> this.tallow(level);
         case BITES -> this.bites(hunter);
         case SCRUFF -> this.scruff(level, hunter);
         case HOLDS -> this.holds(level);
         case NIGHT -> this.night(level);
         default -> this.done(20);
      }
   }

   /** Two thrusts, narrow and long. Whoever parries the second makes the fork ring in his hands. */
   private void fork(ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 2.0F, 0.7F);
      }
      if (hunter != null && (this.age < 14 || this.age > 20 && this.age < 28)) {
         this.face(hunter.getX(), hunter.getZ(), 9);
      }
      if (this.age == 18 || this.age == 32) {
         this.parried = false;
         this.sound(SoundEvents.TRIDENT_THROW.value(), 1.8F, 0.8F);
         this.step(1.1);
         GateC7Rat.blow(this, this.hunters(10), this.power(this.age == 18 ? 0.8F : 0.9F), 6.2, 36, 4, Wounds.Kind.BLEED);
         if (this.parried && this.age == 32) {
            this.sound(SoundEvents.BELL_BLOCK, 2.0F, 1.5F);
            this.open(50, RINGS);
            return;
         }
      }
      if (this.age >= 44) {
         this.rest(40);
      }
   }

   /** Moves on by about so many blocks, if there is ground. */
   private void step(double blocks) {
      Vec3 look = GateA3Creature.way(this.getYRot());
      double far = Math.min(blocks, GateC7Rat.free(this, look, blocks + 1.5) - 1.2);
      if (far > 0.2) {
         this.setDeltaMovement(look.x * far * 0.42, 0.04, look.z * far * 0.42);
         this.hasImpulse = true;
      }
   }

   /** His court, swung round him by its tails: once, and back again. */
   private void knot(ServerLevel level) {
      double reach = 5.6;
      if (this.age == 1 || this.age == 13) {
         this.sound(SoundEvents.RABBIT_HURT, 2.0F, this.age == 1 ? 0.9F : 1.2F);
      }
      if (this.age % 4 == 0 && this.age < 42) {
         circle(level, this.getX(), this.getY() + 0.15, this.getZ(), reach, WARN, 40);
      }
      if (this.age == 26 || this.age == 42) {
         this.parried = false;
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.6F);
         this.sound(SoundEvents.BAT_HURT, 1.6F, 0.9F);
         Fx.slash(level, this.getX(), this.getY() + 0.9, this.getZ(), 14, 2.6, 0xE8C0B0);
         GateC7Rat.blow(this, this.hunters(9), this.power(0.9F), reach, 360, 7, null);
         if (this.parried) {
            // they are dizzy: he sits down to sort them
            this.open(45, SORTS);
            return;
         }
      }
      if (this.age >= 54) {
         this.rest(45);
      }
   }

   // ---------------------------------------------------------------- the run

   /** The way of the run: through the hunter and on, to five blocks from an edge. Jelly does not end it: it stops him. */
   private double lane(Vec3 way, double most) {
      GateStage gate = this.gate();
      double y = this.getY();
      for (double d = 1; d <= most; d += 0.5) {
         double x = this.getX() + way.x * d, z = this.getZ() + way.z * d;
         if (this.jelly(x, y, z) || this.saucer(x, z)) {
            return d + 1;
         }
         double g = GateA3Creature.ground(this.level(), x, y, z, 2);
         if (Double.isNaN(g)) {
            // an edge, or something to run into
            boolean wall = !this.level().getBlockState(BlockPos.containing(x, y + 1.2, z)).getCollisionShape(this.level(), BlockPos.containing(x, y + 1.2, z)).isEmpty();
            return wall ? d + 0.5 : Math.max(3, d - 5);
         }
         if (gate != null) {
            double lx = Math.abs(gate.x(x)), lz = gate.z(z);
            if (d > 3 && (lx > GateC7Place.WIDE - 5 || lz < GateC7Place.FAR0 + 5 || lz > GateC7Place.NEAR1 - 5)) {
               return d;
            }
         }
         y = g > y + 1.7 ? y : g;
      }
      return most;
   }

   private boolean jelly(double x, double y, double z) {
      return GateC7Place.jelly(this.level().getBlockState(BlockPos.containing(x, y + 0.5, z)));
   }

   private boolean saucer(double x, double z) {
      GateStage gate = this.gate();
      return gate != null && Math.hypot(gate.x(x), gate.z(z) - GateC7Place.CANDLEZ) < GateC7Place.SAUCER + 1.6;
   }

   private void scurry(ServerLevel level, ServerPlayer hunter) {
      int warn = this.phase() == 2 ? this.second ? 16 : 22 : 24;
      double most = this.phase() == 2 ? 20 : 24;
      if (this.age == 1) {
         this.hit.clear();
         this.sound(SoundEvents.FOX_AGGRO, 2.4F, 0.5F);
      }
      if (this.age < warn) {
         if (this.age < warn - 9 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), this.second ? 40 : 16);
            this.way = GateA3Creature.way(this.getYRot());
            this.lane = this.lane(this.way, most);
         }
         if (this.age % 5 == 0) {
            this.sound(SoundEvents.WOOL_STEP, 2.0F, 0.6F);
            Vec3 back = this.ahead(-1.4);
            level.sendParticles(ParticleTypes.POOF, back.x, this.getY() + 0.1, back.z, 5, 0.6, 0, 0.6, 0.04);
         }
         if (this.age % 4 == 0) {
            GateA3Creature.lane(level, this.position(), this.way.x, this.way.z, this.lane, 3.0, WARN);
         }
         return;
      }
      if (this.age == warn) {
         this.from = this.position();
         this.flag(RUNS, true);
         this.sound(SoundEvents.RAVAGER_ROAR, 1.4F, 1.6F);
      }
      double gone = this.position().subtract(this.from).horizontalDistance();
      Vec3 next = this.position().add(this.way.scale(2.0));
      if (this.jelly(next.x, this.getY(), next.z)) {
         // in to the shoulders
         this.sound(SoundEvents.SLIME_BLOCK_FALL, 3.0F, 0.5F);
         level.sendParticles(ParticleTypes.ITEM_SLIME, next.x, this.getY() + 1.2, next.z, 30, 1, 0.8, 1, 0.1);
         this.open(80, STUCK);
         return;
      }
      if (this.saucer(next.x, next.z)) {
         this.sound(SoundEvents.COPPER_BREAK, 3.0F, 0.5F);
         this.open(50, STUCK);
         this.rain(level, 3, 24);
         return;
      }
      if (this.age > warn + 4 && this.horizontalCollision) {
         this.sound(SoundEvents.CALCITE_BREAK, 3.0F, 0.5F);
         this.open(45, STUCK);
         return;
      }
      if (gone >= this.lane - 1.5 || this.age > warn + 40) {
         this.setDeltaMovement(this.getDeltaMovement().scale(0.25));
         if (this.phase() == 2 && !this.second && hunter != null) {
            this.second = true;
            this.flag(RUNS, false);
            this.act(REST);
            this.act(SCURRY);
            return;
         }
         this.rest(this.phase() == 2 ? 45 : 30);
         return;
      }
      this.setDeltaMovement(this.way.x * 0.98, this.onGround() ? -0.08 : -0.3, this.way.z * 0.98);
      this.hasImpulse = true;
      if (this.age % 3 == 0) {
         this.sound(SoundEvents.RAVAGER_STEP, 1.4F, 1.4F);
      }
      for (ServerPlayer one : this.hunters(6)) {
         Vec3 to = one.position().subtract(this.position());
         double along = to.x * this.way.x + to.z * this.way.z, off = to.x * this.way.z - to.z * this.way.x;
         if (along > -1.2 && along < 2.4 && Math.abs(off) < 1.8 && Math.abs(to.y) < 2.6 && this.hit.add(one.getId())
            && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(this.phase() == 2 ? 1.1F : 1.3F))) {
            // on and out to the side they stood on
            double s = off > 0 ? 1 : -1;
            Fight.throwBack(one, one.getX() - this.way.x - this.way.z * s, one.getZ() - this.way.z + this.way.x * s, 8, 0.45);
         }
      }
   }

   // ---------------------------------------------------------------- sugar

   /** Sits in the bowl of the tilting spoon and throws sugar over his shoulder. {@link GateC7.Table#struck} is what a hunter does about it. */
   private void sugar(ServerLevel level) {
      GateStage gate = this.gate();
      if (gate == null) {
         this.done(20);
         return;
      }
      GateC7.Table table = GateC7.of(gate);
      Vec3 seat = table.seat();
      if (this.age == 1) {
         this.from = this.position();
         this.flag(SEATED, true);
         this.sound(SoundEvents.FOX_AMBIENT, 2.4F, 0.5F);
      }
      double k = Math.min(1, this.age / 8.0);
      this.setDeltaMovement(Vec3.ZERO);
      this.setPos(this.from.x + (seat.x - this.from.x) * k, this.from.y + (seat.y - this.from.y) * k + 1.4 * 4 * k * (1 - k), this.from.z + (seat.z - this.from.z) * k);
      this.fallDistance = 0;
      if (this.age == 8) {
         table.sits();
         this.sound(SoundEvents.ANVIL_LAND, 1.4F, 1.5F);
      }
      Vec3 mid = gate.world(0, 0, GateC7Place.DISHZ);
      this.face(mid.x, mid.z, 12);
      if (this.age == 20 || this.age == 46 || this.age == 72) {
         List<ServerPlayer> all = this.hunters(60);
         if (!all.isEmpty()) {
            ServerPlayer one = all.get(this.random.nextInt(all.size()));
            this.falls(level, "lump", one.position(), 2.2, 26, 1.0F, true, false);
            this.sound(SoundEvents.CALCITE_HIT, 2.4F, 0.7F);
         }
      }
      if (this.age >= 100) {
         this.rest(20);
      }
   }

   /** Struck at the raised end while he sat in the bowl. */
   void thrown(ServerPlayer hunter) {
      if (this.act() != SUGAR || this.age < 9 || !(this.level() instanceof ServerLevel level)) {
         return;
      }
      GateStage gate = this.gate();
      this.act(FLUNG);
      this.flag(ONBACK, true);
      this.last = FLUNG;
      this.from = this.position();
      this.spot = gate == null ? this.position() : gate.world(GateC7Place.seesawX(gate.arrangement) * 0.36, 0, GateC7Place.DISHZ - 2);
      this.setNoGravity(true);
      this.sound(SoundEvents.FOX_SCREECH, 3.0F, 0.8F);
      Fx.ring(level, this.getX(), this.getY() + 0.3, this.getZ(), 0xFFD58A);
   }

   private void flung(ServerLevel level) {
      double k = Math.min(1, this.age / 18.0);
      this.setDeltaMovement(Vec3.ZERO);
      this.setPos(this.from.x + (this.spot.x - this.from.x) * k, this.from.y + (this.spot.y - this.from.y) * k + 7.5 * 4 * k * (1 - k), this.from.z + (this.spot.z - this.from.z) * k);
      this.fallDistance = 0;
      if (this.age >= 18) {
         this.setNoGravity(false);
         this.sound(SoundEvents.ANVIL_LAND, 3.0F, 0.6F);
         this.sound(SoundEvents.RAVAGER_HURT, 2.4F, 1.2F);
         level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.3, this.getZ(), 24, 1.4, 0.1, 1.4, 0.06);
         this.open(90, ONBACK);
      }
   }

   // ---------------------------------------------------------------- tallow

   /** Something falls out of the dark on a ring: a lump of sugar, or tallow that stays hot for three seconds. */
   private void falls(ServerLevel level, String shape, Vec3 at, double radius, int ticks, float power, boolean dent, boolean hot) {
      GateStage gate = this.gate();
      double y = GateA3Creature.ground(level, at.x, at.y, at.z, 6);
      Vec3 to = new Vec3(at.x, Double.isNaN(y) ? at.y : y, at.z);
      FloorProp prop = gate == null ? null : gate.prop(shape, gate.x(to.x), gate.y(to.y), gate.z(to.z), this.random.nextInt(360), 100 + ticks);
      if (prop != null) {
         prop.passing(ticks + (hot ? 160 : 60));
      }
      // drawn by hand, not marked: a ring keeps its place even if he is stopped, and must then still land
      this.markExactly(to.x, to.y, to.z, radius, ticks, power, WARN, () -> {
         if (prop != null && !prop.isRemoved()) {
            prop.state(1);
         }
         level.playSound(null, to.x, to.y, to.z, hot ? SoundEvents.HONEY_BLOCK_FALL : SoundEvents.CALCITE_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 2.0F, 0.6F);
         for (ServerPlayer one : this.hunters(80)) {
            if (flat(to.x, to.z, one) < radius * 0.5 + 0.3 && Math.abs(one.getY() - to.y) < 2) {
               Wounds.add(one, dent ? Wounds.Kind.DENT : Wounds.Kind.BURN, this, 1);
            }
         }
         if (hot) {
            this.patch(to.x, to.y, to.z, radius, 60, false);
            if (gate != null) {
               gate.after(60, () -> {
                  if (prop != null && !prop.isRemoved()) {
                     prop.state(2);
                  }
               });
            }
         }
      });
   }

   /** So many gobs: on hunters first, then round about on the dish. */
   private void rain(ServerLevel level, int count, int ticks) {
      List<Vec3> at = new ArrayList<>();
      for (ServerPlayer one : this.hunters(34)) {
         if (at.size() < count) {
            at.add(one.position());
         }
      }
      GateStage gate = this.gate();
      for (int tries = 0; at.size() < count && tries < 40; tries++) {
         double a = this.random.nextDouble() * Math.PI * 2, r = 3 + this.random.nextDouble() * 11;
         Vec3 p = gate == null ? this.position().add(Math.cos(a) * r, 0, Math.sin(a) * r) : gate.world(Math.cos(a) * r, 0, GateC7Place.DISHZ + Math.sin(a) * r);
         if (at.stream().allMatch(o -> o.distanceTo(p) > 3.4)) {
            at.add(p);
         }
      }
      for (int i = 0; i < at.size(); i++) {
         this.falls(level, "gob", at.get(i), 1.9, ticks + i * 2, 1.0F, false, true);
      }
   }

   private void tallow(ServerLevel level) {
      this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
      if (this.age == 6 || this.age == 14) {
         this.sound(this.phase() == 2 ? SoundEvents.RAVAGER_STEP : SoundEvents.ANVIL_LAND, 2.2F, 0.7F);
         Fx.ring(level, this.getX(), this.getY() + 0.1, this.getZ(), WARN);
      }
      if (this.age == 14) {
         GateStage gate = this.gate();
         if (gate != null) {
            gate.sound(SoundEvents.HONEY_BLOCK_SLIDE, 0, 30, GateC7Place.CANDLEZ + 6, 4.0F, 0.5F);
         }
         this.rain(level, this.phase() >= 3 ? 7 : 5, 30);
      }
      if (this.age >= 40) {
         this.rest(40);
      }
   }

   // ---------------------------------------------------------------- the rat

   /** Three bites, each a dash, each aimed anew. Whoever parries the third has him bite silver. */
   private void bites(ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.FOX_AGGRO, 2.4F, 0.6F);
      }
      int[] at = {16, 26, 36};
      for (int i = 0; i < 3; i++) {
         if (hunter != null && this.age < at[i] - 3 && (i == 0 || this.age > at[i - 1] + 1)) {
            this.face(hunter.getX(), hunter.getZ(), 16);
            break;
         }
      }
      for (int i = 0; i < 3; i++) {
         if (this.age == at[i] - 2) {
            this.step(4);
         }
         if (this.age == at[i]) {
            this.parried = false;
            this.sound(SoundEvents.FOX_BITE, 2.0F, 0.6F);
            GateC7Rat.blow(this, this.hunters(8), this.power(i == 2 ? 0.9F : 0.6F), 3.4, 80, i == 2 ? 6 : 1.5, i == 2 ? Wounds.Kind.BLEED : null);
            if (this.parried && i == 2) {
               this.sound(SoundEvents.ANVIL_LAND, 1.6F, 1.7F);
               this.open(50, RINGS);
               return;
            }
         }
      }
      if (this.age >= 46) {
         this.rest(45);
      }
   }

   private void scruff(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.FOX_SCREECH, 2.2F, 0.5F);
      }
      if (this.age < 14 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 12);
         this.way = GateA3Creature.way(this.getYRot());
         this.lane = Math.min(6, GateC7Rat.free(this, this.way, 7.5) - 1);
      }
      if (this.age < 20 && this.age % 4 == 0) {
         GateA3Creature.lane(level, this.position(), this.way.x, this.way.z, Math.max(3, this.lane + 1.4), 2.4, WARN);
      }
      if (this.age == 20 && this.lane > 0.5) {
         this.sound(SoundEvents.RAVAGER_STEP, 2.0F, 0.7F);
      }
      if (this.age >= 20 && this.age < 28) {
         if (this.lane > 0.5) {
            this.setDeltaMovement(this.way.x * this.lane / 7, this.onGround() ? 0.02 : -0.2, this.way.z * this.lane / 7);
            this.hasImpulse = true;
         }
         for (ServerPlayer one : this.hunters(5)) {
            Vec3 to = one.position().subtract(this.position());
            double along = to.x * this.way.x + to.z * this.way.z, off = Math.abs(to.x * this.way.z - to.z * this.way.x);
            if (along > -0.4 && along < 2.8 && off < 1.4 && Math.abs(to.y) < 2.4 && this.hit.add(one.getId())) {
               boolean hurt = Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.5F));
               if (this.parried) {
                  this.open(40);
                  return;
               }
               if (hurt && Holds.seize(this, one, 34, 2.4, 1.7, p -> Holds.toss(this, p, 8, this.power(0.7F)))) {
                  this.setDeltaMovement(Vec3.ZERO);
                  this.act(HOLDS);
                  return;
               }
            }
         }
      }
      if (this.age >= 40) {
         this.rest(60);
      }
   }

   /** Shakes whomever he has by the collar. The throw comes by itself; a friend's blow frees. */
   private void holds(ServerLevel level) {
      this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
      if (this.age % 6 == 1) {
         this.sound(SoundEvents.FOX_BITE, 1.6F, 0.7F);
      }
      if (Holds.of(this) == null && this.age > 2) {
         if (this.missed++ > 10) {
            this.rest(50);
         }
         return;
      }
      // turned to another hunter, if there is one
      ServerPlayer held = Holds.of(this);
      this.hunters(20).stream().filter(p -> p != held).min(Comparator.comparingDouble(p -> p.distanceToSqr(this))).ifPresent(p -> this.face(p.getX(), p.getZ(), 7));
      if (this.age > 60) {
         this.rest(50);
      }
   }

   /** The light is low and he is not there: two eyes behind whoever stands alone, and then all of him. */
   private void night(ServerLevel level) {
      if (this.mark == null || !Fight.fair(this.mark) || this.mark.level() != level) {
         this.rest(30);
         return;
      }
      if (this.age == 1) {
         level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.2, this.getZ(), 30, 1, 0.8, 1, 0.02);
         this.sound(SoundEvents.WOOL_STEP, 1.6F, 0.5F);
         this.flag(GONE, true);
         // behind them, on firm ground; the nearer the better if there is little of it
         Vec3 back = GateA3Creature.way(this.mark.getYRot()).scale(-1);
         Vec3 to = this.position();
         search:
         for (double turn : new double[] {0, 35, -35, 70, -70, 110, -110, 180}) {
            double c = Math.cos(Math.toRadians(turn)), s = Math.sin(Math.toRadians(turn));
            Vec3 w = new Vec3(back.x * c - back.z * s, 0, back.x * s + back.z * c);
            for (double far : new double[] {8, 6, 5}) {
               double x = this.mark.getX() + w.x * far, z = this.mark.getZ() + w.z * far, y = GateA3Creature.ground(level, x, this.mark.getY(), z, 2);
               if (!Double.isNaN(y) && Math.abs(y - this.mark.getY()) < 2.2 && level.noCollision(this, this.getDimensions(Pose.STANDING).makeBoundingBox(x, y + 0.05, z).deflate(0.15, 0, 0.15))) {
                  to = new Vec3(x, y, z);
                  break search;
               }
            }
         }
         this.setDeltaMovement(Vec3.ZERO);
         this.teleportTo(to.x, to.y, to.z);
         double y = GateA3Creature.ground(level, this.mark.getX(), this.mark.getY(), this.mark.getZ(), 4);
         this.spot = new Vec3(this.mark.getX(), Double.isNaN(y) ? this.mark.getY() : y, this.mark.getZ());
         this.markExactly(this.spot.x, this.spot.y, this.spot.z, 2.8, 26, 1.4F, WARN, null);
         level.playSound(null, this.spot.x, this.spot.y, this.spot.z, SoundEvents.FOX_SNIFF, net.minecraft.sounds.SoundSource.HOSTILE, 2.0F, 0.4F);
      }
      this.face(this.spot.x, this.spot.z, 60);
      if (this.age == 13) {
         this.sound(SoundEvents.FOX_AGGRO, 2.4F, 0.4F);
      }
      if (this.age == 16) {
         this.flag(GONE, false);
         this.from = this.position();
         this.setNoGravity(true);
      }
      if (this.age >= 16 && this.age <= 27) {
         double k = Math.min(1, (this.age - 16) / 11.0);
         this.setDeltaMovement(Vec3.ZERO);
         this.setPos(this.from.x + (this.spot.x - this.from.x) * k, this.from.y + (this.spot.y - this.from.y) * k + 2.6 * 4 * k * (1 - k), this.from.z + (this.spot.z - this.from.z) * k);
         this.fallDistance = 0;
      }
      if (this.age >= 28) {
         this.setNoGravity(false);
         this.sound(SoundEvents.RAVAGER_STEP, 2.4F, 0.6F);
         this.open(45, STUCK);
      }
   }

   // ---------------------------------------------------------------- his voice

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.RAVAGER_HURT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.FOX_DEATH;
   }

   @Override
   public float getVoicePitch() {
      return this.isDeadOrDying() ? 0.5F : 1.6F;
   }

   @Override
   protected float getSoundVolume() {
      return 2.0F;
   }
}
