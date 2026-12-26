package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Ropewalker (docs/gates/c5-rope-city.md, section 8): he kept the ropes, and never let the city down. He cuts the square
 * away from under his hunters; who strikes the pin of the rope he stands on, or leads him on to a leaf that is about to go,
 * pulls him down with it.
 */
public final class GateC5Ropewalker extends GateLord {
   public static final int SWEEP = FIRST, VAULT = FIRST + 1, NOOSE = FIRST + 2, CUT = FIRST + 3, SKIP = FIRST + 4, THREE = FIRST + 5, SPENT = FIRST + 6, FALLEN = FIRST + 7, RIDE = FIRST + 8;
   /** Ticks: the two blows of the sweep; the vault's leap and landing; the noose; the cut's run and its end; each of three; the climb after a fall; a ride down a rope. */
   public static final int SWEEPS = 16, CHOPS = 32, LEAPS = 14, LANDS = 32, NOOSES = 22, SWINGS = 34, RUNS = 20, SAWS = 90, EACH = 45, CLIMBS = 76, RIDES = 34, TURNS = 60;
   public static final double LANE = 14.0, REACH = 5.6, CHOP = 6.8;
   /** He holds somebody on the noose; he is up on a stay; he was pulled down and is falling; the sweep was turned aside. */
   public static final int HOLDS = 0, ALOFT = 1, TUMBLES = 2;
   private static final int[] LASTS = {34, 36, 40, 56, 60, 80};
   private int spent = 40, noose = 140, vault = 60, cut = 130, skip = 200, three = 80, away, last, held, leaf = -1;
   private float struck;
   private boolean shot;
   private ServerPlayer pulled;
   private Vec3 from, to, aim;
   private final List<Integer> leaves = new ArrayList<>();

   public GateC5Ropewalker(EntityType<? extends GateC5Ropewalker> type, Level level) {
      super(type, level, BossEvent.BossBarColor.YELLOW);
   }

   @Override
   public String shape() {
      return "ropewalker";
   }

   private GateStage gate() {
      return this.stage instanceof GateStage gate ? gate : null;
   }

   private GateC5Square square() {
      GateStage gate = this.gate();
      return gate != null && gate.gate instanceof GateC5 plan ? plan.square(gate) : null;
   }

   /** Half his strength is gone: the ropes he cuts are only frayed, and he fights on under them. */
   private boolean second() {
      return this.phase() > 1;
   }

   @Override
   protected double throwing() {
      // the rim is never far
      return 3.5;
   }

   @Override
   protected int turns() {
      return TURNS;
   }

   // ---------------------------------------------------------------- what can be done to him

   private boolean high() {
      return this.flag(ALOFT) && (this.act() == CUT || this.act() == THREE);
   }

   @Override
   protected boolean canReel() {
      int act = this.act();
      return act != SPENT && act != FALLEN && act != RIDE && !(act == VAULT && this.age >= LEAPS && this.age < LANDS) && act != SKIP && super.canReel();
   }

   @Override
   protected boolean untouched(DamageSource source) {
      return this.act() == FALLEN && this.age < CLIMBS - 8 && source.getEntity() != null || super.untouched(source);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      boolean ours = !this.level().isClientSide && source.getEntity() != null;
      float before = this.getHealth();
      boolean hit = super.hurt(source, ours && this.act() == SPENT ? amount * 1.3F : amount);
      if (hit && ours && this.isAlive() && this.high()) {
         // shot off his rope: a thirtieth of all his strength does it
         this.struck += before - this.getHealth();
         if (this.struck >= this.getMaxHealth() / 30.0F) {
            this.topple(60);
         }
      }
      return hit;
   }

   /** The pin of this leaf's rope has been struck. True if he stood on it. */
   boolean pinned(int leaf) {
      if (this.isAlive() && this.high() && this.leaf == leaf && this.age >= 4) {
         this.topple(80);
         return true;
      }
      return false;
   }

   /** Off his rope, on to the edge of the middle, flat. */
   private void topple(int ticks) {
      GateC5Square square = this.square();
      if (square == null) {
         return;
      }
      int leaf = this.leaf;
      square.spare(leaf);
      this.from = this.position();
      this.to = square.place(leaf * 45 + 22, 5.2, 0);
      this.sound(SoundEvents.CROSSBOW_SHOOT, 2.0F, 0.6F);
      this.open(ticks);
      this.flag(TUMBLES, true);
      this.noPhysics = true;
   }

   private void open(int ticks) {
      this.spent = ticks;
      this.act(SPENT);
   }

   /** How long he stands open now, for his art. */
   public int lasts() {
      for (int i = 0; i < LASTS.length; i++) {
         if (this.flag(8 + i)) {
            return LASTS[i];
         }
      }
      return 40;
   }

   @Override
   protected void act(int act) {
      if (act != this.act()) {
         this.leave(act);
      }
      if (act == SPENT) {
         for (int i = 0; i < LASTS.length; i++) {
            this.flag(8 + i, LASTS[i] == this.spent);
         }
      }
      super.act(act);
   }

   /** Tidies up after what he did, however it ended. */
   private void leave(int act) {
      this.shot = act == REEL && this.high();
      this.pulled = null;
      GateC5Square square = this.square();
      if (this.flag(HOLDS)) {
         this.flag(HOLDS, false);
         Holds.drop(this);
      }
      if (square != null) {
         if (this.act() == CUT || this.act() == THREE) {
            square.spare(this.leaf);
         }
         if (this.act() == SKIP) {
            square.still();
         }
      }
      if (this.flag(ALOFT) && act == TURN && square != null) {
         // half his strength went while he was up there: down to the middle first
         Vec3 down = square.place(this.leaf * 45, 4.6, 0);
         this.setPos(down.x, down.y, down.z);
      }
      this.flag(ALOFT, false);
      this.flag(TUMBLES, false);
      this.noPhysics = false;
      this.setNoGravity(false);
      this.struck = 0.0F;
   }

   @Override
   public void die(DamageSource source) {
      if (!this.level().isClientSide) {
         this.leave(REST);
      }
      super.die(source);
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      this.noose--;
      this.vault--;
      this.cut--;
      this.skip--;
      this.three--;
      GateC5Square square = this.square();
      if (square == null || !this.isAlive()) {
         return;
      }
      if (this.shot) {
         this.shot = false;
         this.topple(60);
         return;
      }
      int under = square.leaf(this.getX(), this.getZ()), act = this.act();
      if (under >= 0 && (square.state(under) == GateC5Square.DOWN || square.state(under) == GateC5Square.HAULED) && !this.noPhysics && act != FALLEN && act != TURN && Math.abs(this.stage.y(this.getY())) < 1.5) {
         // the leaf he has frayed himself, and he is on it
         this.leaf = under;
         this.act(FALLEN);
      }
   }

   private void begin(int act) {
      this.last = act;
      this.act(act);
   }

   private static boolean near(Vec3 a, double x, double z, double by) {
      return Math.hypot(a.x - x, a.z - z) < by;
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      GateC5Square square = this.square();
      GateStage gate = this.gate();
      if (square == null || gate == null) {
         return;
      }
      boolean on = square.leaf(hunter.getX(), hunter.getZ()) > -2 && Math.abs(gate.y(hunter.getY())) < 3.0, mine = square.leaf(this.getX(), this.getZ()) > -2;
      this.away = on && mine ? 0 : this.away + 1;
      // he does not wait for those who stay out of his reach: there is a rope over every place in this city
      boolean stays = this.second() && gate.clear == GateRoll.Clear.HUNT;
      if (stays && !mine && this.gap <= 0 && this.last != RIDE) {
         // home: from half on the square is his ground, and he only leaves it for those who will not come
         this.begin(RIDE);
         return;
      }
      if (this.gap <= 0 && (distance > 17.0 || !this.hasLineOfSight(hunter)) && this.away > (stays ? 240 : 60) && GateC5Crowd.ground(level, hunter.getX(), hunter.getY(), hunter.getZ())) {
         this.away = 0;
         this.begin(RIDE);
         return;
      }
      if (this.gap <= 0 && this.choose(level, square, hunter, distance, on && mine)) {
         return;
      }
      this.stalk(hunter, 3.8, distance > 11.0 ? 1.35 : 1.0);
   }

   private boolean choose(ServerLevel level, GateC5Square square, ServerPlayer hunter, double distance, boolean square_) {
      boolean sees = this.hasLineOfSight(hunter) && Math.abs(hunter.getY() - this.getY()) < 2.5;
      if (square_ && !square.skipping()) {
         if (this.phase() > 2 && this.three <= 0 && this.last != THREE && this.pick(square, hunter)) {
            this.three = 620;
            this.cut = Math.max(this.cut, 260);
            this.begin(THREE);
            return true;
         }
         if (this.cut <= 0 && this.last != CUT) {
            int leaf = square.under(hunter);
            if (leaf >= 0) {
               this.cut = this.second() ? 230 : 290;
               this.leaf = leaf;
               this.begin(CUT);
               return true;
            }
         }
         if (this.second() && this.skip <= 0 && this.last != SKIP) {
            this.skip = 560;
            this.begin(SKIP);
            return true;
         }
      }
      if (this.noose <= 0 && sees && distance > 3.0 && distance < LANE - 1.0 && this.last != NOOSE) {
         this.noose = 260 + this.random.nextInt(80);
         this.begin(NOOSE);
         return true;
      }
      if (this.vault <= 0 && distance > 5.0 && distance < 16.0 && this.last != VAULT && this.solid(level, square, hunter.position())) {
         this.vault = 150 + this.random.nextInt(60);
         this.begin(VAULT);
         return true;
      }
      if (distance < REACH + 0.4 && sees && this.off(hunter) < 70.0F) {
         this.begin(SWEEP);
         return true;
      }
      return false;
   }

   private boolean solid(Level level, GateC5Square square, Vec3 at) {
      return GateC5Crowd.ground(level, at.x, at.y, at.z);
   }

   /** Three leaves, or as many as may still go, no two of them side by side. */
   private boolean pick(GateC5Square square, ServerPlayer hunter) {
      this.leaves.clear();
      int first = square.under(hunter);
      if (first < 0) {
         return false;
      }
      int room = Math.min(3, square.room());
      this.leaves.add(first);
      for (int by : new int[] {3, 5, 2, 6, 4}) {
         int next = first + by & 7;
         if (this.leaves.size() < room && square.may(next) && this.leaves.stream().noneMatch(l -> Math.abs(l - next) == 1 || Math.abs(l - next) == 7)) {
            this.leaves.add(next);
         }
      }
      return this.leaves.size() > 1;
   }

   // ---------------------------------------------------------------- his attacks

   private boolean inLane(ServerPlayer player, double length, double wide) {
      double a = Math.toRadians(this.getYRot()), fx = -Math.sin(a), fz = Math.cos(a), dx = player.getX() - this.getX(), dz = player.getZ() - this.getZ(), along = dx * fx + dz * fz;
      return along > -0.5 && along <= length + 0.3 && Math.abs(-dx * fz + dz * fx) <= wide / 2.0 + 0.3 && Math.abs(player.getY() - this.getY()) < 3.0;
   }

   /** Through the air from one place to another: {@code k} from 0 to 1. */
   private void sail(double part, double high) {
      double k = Math.clamp(part, 0.0, 1.0);
      Vec3 at = this.from.lerp(this.to, k);
      this.setPos(at.x, at.y + 4.0 * high * k * (1.0 - k), at.z);
      this.setDeltaMovement(Vec3.ZERO);
      this.fallDistance = 0.0F;
      this.hasImpulse = true;
   }

   private void loose() {
      this.noPhysics = true;
      this.setNoGravity(true);
      this.getNavigation().stop();
   }

   private void lands() {
      this.noPhysics = false;
      this.setNoGravity(false);
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case SWEEP -> this.sweep(hunter);
         case VAULT -> this.vault(level, hunter);
         case NOOSE -> this.noose(hunter);
         case CUT -> this.cut(hunter);
         case SKIP -> this.skip(hunter);
         case THREE -> this.three();
         case FALLEN -> this.fallen();
         case RIDE -> this.ride(level, hunter);
         case SPENT -> {
            if (this.flag(TUMBLES) && this.age <= 9) {
               this.sail(this.age / 9.0, 0.0);
               if (this.age == 9) {
                  this.lands();
                  this.sound(SoundEvents.WOOL_FALL, 2.0F, 0.5F);
                  this.sound(SoundEvents.LADDER_BREAK, 1.6F, 0.6F);
               }
            }
            if (this.age >= this.spent) {
               this.done(14);
            }
         }
         default -> this.done(20);
      }
   }

   private void sweep(ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.LEASH_KNOT_PLACE, 1.6F, 0.5F);
      }
      if (hunter != null && (this.age < SWEEPS - 5 || this.age > SWEEPS + 3 && this.age < CHOPS - 6)) {
         this.face(hunter.getX(), hunter.getZ(), 10.0F);
      }
      if (this.age == SWEEPS) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.6F);
         this.swing(REACH, 200.0F, 1.0F);
         if (this.act() != SWEEP) {
            return;
         }
      }
      if (this.age == CHOPS) {
         this.sound(SoundEvents.PLAYER_ATTACK_STRONG, 2.0F, 0.6F);
         this.sound(SoundEvents.WOOD_BREAK, 1.6F, 0.6F);
         for (ServerPlayer player : this.hunters(CHOP + 3.0)) {
            if (this.inLane(player, CHOP, 1.8) && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.8F))) {
               Fight.throwBack(player, this.getX(), this.getZ(), 2.0, 0.3);
            }
         }
         if (this.act() != SWEEP) {
            return;
         }
      }
      if (this.age >= CHOPS + 20) {
         this.done(12);
      }
   }

   private void vault(ServerLevel level, ServerPlayer hunter) {
      if (this.age < 9 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 16.0F);
      }
      if (this.age == 10) {
         GateC5Square square = this.square();
         if (hunter == null || square == null || !this.solid(level, square, hunter.position()) || hunter.distanceToSqr(this) > 18.0 * 18.0) {
            this.done(20);
            return;
         }
         this.from = this.position();
         this.to = new Vec3(hunter.getX(), this.stage.world(0, 0, 0).y, hunter.getZ());
         if (Math.abs(hunter.getY() - this.to.y) > 1.6) {
            this.to = hunter.position();
         }
         this.sound(SoundEvents.WOOD_PLACE, 2.0F, 0.5F);
         this.markExactly(this.to.x, this.to.y, this.to.z, 2.6, LANDS - 10, 1.3F, GateC5Square.VIOLET, null);
      }
      if (this.age == LEAPS) {
         this.loose();
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.5F);
      }
      if (this.age >= LEAPS && this.age <= LANDS) {
         this.sail((this.age - LEAPS) / (double)(LANDS - LEAPS), 3.2);
      }
      if (this.age >= LANDS) {
         this.lands();
         this.sound(SoundEvents.WOOD_BREAK, 2.0F, 0.5F);
         // the pole has gone in between the boards, and will not come out at once
         this.open(40);
      }
   }

   private void noose(ServerPlayer hunter) {
      if (this.age % 7 == 1 && this.age < NOOSES) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.9F + this.age * 0.02F);
      }
      if (this.age < NOOSES - 6 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 10.0F);
      }
      if (this.age == NOOSES) {
         this.sound(SoundEvents.CROSSBOW_SHOOT, 1.8F, 0.8F);
         ServerPlayer taken = null;
         for (ServerPlayer player : this.hunters(LANE + 2.0)) {
            if (this.inLane(player, LANE, 1.3) && (taken == null || player.distanceToSqr(this) < taken.distanceToSqr(this))) {
               taken = player;
            }
         }
         boolean hit = taken != null && Fight.hurt(taken, this.damageSources().mobAttack(this), this.power(0.5F));
         if (this.act() != NOOSE) {
            return;
         }
         // it draws its prey in; a hold only reaches five blocks, so whoever is farther is thrown nearer first
         if (hit && flat(this.getX(), this.getZ(), taken) > 6.0) {
            Vec3 near = this.ahead(4.4);
            if (GateC5Crowd.ground(this.level(), near.x, near.y, near.z)) {
               Fight.fling(taken, near, 1.1);
            }
            this.pulled = taken;
            return;
         }
         if (!hit || !this.takes(taken)) {
            this.open(36);
         }
         return;
      }
      if (this.pulled != null) {
         // on the way to him: he takes hold as they land
         if (this.age >= NOOSES + 13) {
            ServerPlayer one = this.pulled;
            this.pulled = null;
            if (flat(this.getX(), this.getZ(), one) > 5.6 || !this.takes(one)) {
               this.open(36);
            }
         }
         return;
      }
      if (this.age > NOOSES) {
         if (this.flag(HOLDS) && Holds.of(this) != null) {
            // round his head, and in the end toward the middle: never over the rim
            GateC5Square square = this.square();
            if (this.age < this.held + SWINGS - 12 || square == null) {
               this.setYRot(this.getYRot() + 11.0F);
               this.yBodyRot = this.getYRot();
               this.setYHeadRot(this.getYRot());
            } else {
               if (this.aim == null) {
                  this.aim = this.clearing(square);
               }
               this.face(this.aim.x, this.aim.z, 30.0F);
            }
         } else if (this.flag(HOLDS)) {
            // a friend cut them loose
            this.open(36);
         } else if (this.age > this.held + SWINGS + 12) {
            this.done(20);
         }
      }
   }

   private double throwsTo() {
      return 7.0;
   }

   /** Somewhere to throw them that has ground under it and will keep it: across the middle, or along the street. */
   private Vec3 clearing(GateC5Square square) {
      double out = square.out(this.getX(), this.getZ());
      if (out > 3.5 && out < 13.0) {
         return square.place(0, 0, 0);
      }
      for (int i = 0; i < 12; i++) {
         double a = Math.toRadians(this.getYRot() + i * 30), x = this.getX() - Math.sin(a) * this.throwsTo(), z = this.getZ() + Math.cos(a) * this.throwsTo();
         int leaf = square.leaf(x, z);
         if (GateC5Crowd.ground(this.level(), x, this.getY(), z) && (leaf < 0 || square.state(leaf) == GateC5Square.WHOLE)) {
            return new Vec3(x, this.getY(), z);
         }
      }
      return this.ahead(3.0);
   }

   private boolean takes(ServerPlayer one) {
      if (!Holds.seize(this, one, SWINGS, 3.6, 1.7, held -> {
         this.flag(HOLDS, false);
         Vec3 lands = this.ahead(this.throwsTo());
         Holds.toss(this, held, GateC5Crowd.ground(this.level(), lands.x, lands.y, lands.z) ? this.throwsTo() : 1.0, this.power(0.7F));
         this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.6F, 0.6F);
      })) {
         return false;
      }
      this.held = this.age;
      this.aim = null;
      this.flag(HOLDS, true);
      this.sound(SoundEvents.LEASH_KNOT_PLACE, 2.0F, 0.6F);
      return true;
   }

   /** Up the stay of this leaf to its ring. */
   private void climb(GateC5Square square, int age, int ticks) {
      this.leaf = Math.max(0, this.leaf); // the gate's pictures call this blow with no rope chosen
      Vec3 ring = square.place(this.leaf * 45, GateC5Shapes.PIN + GateC5Shapes.STAY_Z - 0.3, GateC5Shapes.STAY_Y + 0.35);
      if (age == 1) {
         this.from = this.position();
         this.to = ring;
         this.flag(ALOFT, true);
         this.loose();
         this.struck = 0.0F;
         square.saw(this.leaf);
         this.sound(SoundEvents.LEASH_KNOT_PLACE, 2.0F, 0.8F);
      }
      if (age <= ticks) {
         this.face(ring.x, ring.z, 24.0F);
         this.sail(age / (double)ticks, 1.2);
      } else {
         Vec3 out = square.place(this.leaf * 45, 20.0, 0);
         this.face(out.x, out.z, 20.0F);
         this.setPos(ring.x, ring.y, ring.z);
         this.setDeltaMovement(Vec3.ZERO);
      }
      this.fallDistance = 0.0F;
   }

   private void cut(ServerPlayer hunter) {
      GateC5Square square = this.square();
      if (square == null) {
         this.done(20);
         return;
      }
      if (this.age < SAWS) {
         this.climb(square, this.age, RUNS);
         if (this.age > RUNS && this.age % 7 == 0) {
            this.sound(SoundEvents.UI_STONECUTTER_TAKE_RESULT, 2.0F, 0.7F + (this.age - RUNS) * 0.008F);
         }
         return;
      }
      if (this.age == SAWS) {
         if (this.second()) {
            square.fray(this.leaf);
         } else {
            square.fall(this.leaf);
         }
         this.from = this.position();
         this.to = square.place(this.leaf * 45 + 24, 4.6, 0);
         this.flag(ALOFT, false);
      }
      if (this.age <= SAWS + 14) {
         this.sail((this.age - SAWS) / 14.0, 1.5);
      }
      if (this.age == SAWS + 14) {
         this.lands();
         this.sound(SoundEvents.WOOD_PLACE, 1.6F, 0.6F);
      }
      if (this.age >= SAWS + 20) {
         this.done(this.second() ? 8 : 24);
      }
   }

   private void three() {
      GateC5Square square = this.square();
      int turn = (this.age - 1) / EACH, at = (this.age - 1) % EACH + 1;
      if (square == null) {
         this.done(20);
         return;
      }
      if (turn < this.leaves.size()) {
         if (at == 1) {
            this.leaf = this.leaves.get(turn);
         }
         this.climb(square, at, 14);
         if (at > 14 && at % 6 == 0) {
            this.sound(SoundEvents.UI_STONECUTTER_TAKE_RESULT, 2.0F, 0.8F + at * 0.01F);
         }
         if (at == EACH) {
            square.fall(this.leaf);
         }
         return;
      }
      int down = this.age - this.leaves.size() * EACH;
      if (down == 1) {
         this.flag(ALOFT, false);
         this.from = this.position();
         this.to = square.place(this.leaf * 45 + 24, 4.4, 0);
      }
      this.sail(down / 14.0, 1.5);
      if (down >= 14) {
         this.lands();
         this.open(60);
      }
   }

   private void skip(ServerPlayer hunter) {
      GateC5Square square = this.square();
      if (square == null) {
         this.done(20);
         return;
      }
      if (this.age == 1) {
         this.from = this.position();
         this.to = square.place(0, 0, 3.0);
         this.loose();
         this.sound(SoundEvents.LEASH_KNOT_PLACE, 2.0F, 0.6F);
      }
      if (this.age <= 12) {
         this.sail(this.age / 12.0, 1.4);
      }
      if (this.age == 12) {
         this.lands();
         double at = hunter == null ? 0.0 : square.round(hunter.getX(), hunter.getZ());
         square.skip(this, at + 180.0);
         this.sound(SoundEvents.CROSSBOW_LOADING_START.value(), 2.0F, 0.6F);
      }
      int end = 12 + GateC5Square.LAID + GateC5Square.ROUND * GateC5Square.ROUNDS;
      if (this.age > 12 + GateC5Square.LAID && this.age <= end) {
         // round with the rope
         this.setYRot(this.getYRot() + 6.0F);
         this.yBodyRot = this.getYRot();
         this.setYHeadRot(this.getYRot());
      }
      if (this.age == end + 1) {
         this.from = this.position();
         this.to = square.place(hunter == null ? 0.0 : square.round(hunter.getX(), hunter.getZ()), 3.9, 0);
         this.loose();
      }
      if (this.age > end) {
         this.sail((this.age - end) / 10.0, 0.6);
         if (this.age >= end + 10) {
            this.lands();
            this.open(56);
         }
      }
   }

   /** The rope has caught somebody's feet. */
   void trips(ServerPlayer hunter) {
      if (this.act() == SKIP && this.burnt(hunter, 0.8F)) {
         GateC5Square square = this.square();
         Vec3 middle = square.place(0, 0, 0);
         Fight.throwBack(hunter, hunter.getX() * 2 - middle.x, hunter.getZ() * 2 - middle.z, 1.2, 0.4);
         this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.4F, 0.8F);
      }
   }

   /** Down with the leaf he frayed; and up again by its rope, out of breath. */
   private void fallen() {
      if (this.age == 0) {
         return;
      }
      GateC5Square square = this.square();
      if (square == null) {
         this.done(20);
         return;
      }
      if (this.age == 1) {
         this.from = this.position();
         this.to = square.place(this.leaf * 45, 7.4, -9.0);
         this.loose();
         this.sound(SoundEvents.LADDER_BREAK, 2.4F, 0.5F);
      }
      if (this.age <= 18) {
         double k = this.age / 18.0;
         this.sail(k * k, 0.0);
         if (this.age == 18 && this.gate() != null) {
            this.gate().hurt(this, 0.06F);
            if (this.act() != FALLEN) {
               return;
            }
            this.sound(SoundEvents.WOOD_BREAK, 2.4F, 0.5F);
            this.from = this.position();
            this.to = square.place(this.leaf * 45 + 20, 5.0, 0);
         }
      } else if (this.age > 30) {
         this.sail((this.age - 30) / (double)(CLIMBS - 30), 0.0);
         if (this.age % 10 == 0) {
            this.sound(SoundEvents.LADDER_STEP, 1.6F, 0.6F);
         }
      } else {
         this.setPos(this.from.x, this.from.y, this.from.z);
         this.setDeltaMovement(Vec3.ZERO);
      }
      if (this.age >= CLIMBS) {
         this.lands();
         this.open(80);
      }
   }

   /** Up on one of the city's ropes, and down on another, beside whoever thought themselves out of reach. */
   private void ride(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         if (hunter == null) {
            this.done(20);
            return;
         }
         this.from = this.position();
         GateC5Square square = this.square();
         boolean home = square != null && this.second() && this.gate().clear == GateRoll.Clear.HUNT && square.leaf(this.getX(), this.getZ()) == -2;
         this.to = home ? square.place(square.round(hunter.getX(), hunter.getZ()), 4.2, 0) : hunter.position();
         this.sound(SoundEvents.CROSSBOW_SHOOT, 2.0F, 0.5F);
         this.markExactly(this.to.x, this.to.y, this.to.z, 2.2, RIDES, 0.9F, GateC5Square.VIOLET, null);
         this.loose();
      }
      this.face(this.to.x, this.to.z, 30.0F);
      if (this.age <= RIDES) {
         double k = this.age / (double)RIDES;
         this.sail(k * k * (3.0 - 2.0 * k), 6.0);
      }
      if (this.age >= RIDES) {
         this.lands();
         this.sound(SoundEvents.WOOD_BREAK, 1.6F, 0.6F);
         this.open(34);
      }
   }

   @Override
   protected void parried(ServerPlayer player) {
      if (this.act() == SWEEP) {
         this.open(34);
      } else if (this.act() == NOOSE && !this.flag(HOLDS)) {
         this.open(36);
      }
   }

   // ---------------------------------------------------------------- half

   /** On the Windlass, sixty ticks: he cuts the rope off his own shoulder, and every line round the square comes down. */
   @Override
   protected void turning(ServerLevel level, int phase) {
      GateC5Square square = this.square();
      if (square == null || this.age == 0) {
         // it is called once in the tick it begins, before anything of it is set up
         return;
      }
      if (this.age == 1) {
         this.from = this.position();
         this.to = square.place(0, 0, 3.0);
         this.loose();
         for (ServerPlayer player : this.hunters(5.0)) {
            Fight.throwBack(player, this.getX(), this.getZ(), 2.5, 0.35);
         }
      }
      if (this.age <= 16) {
         this.sail(this.age / 16.0, 2.0);
      }
      if (this.age == 16) {
         this.lands();
      }
      if (this.age == 34) {
         this.sound(SoundEvents.CROSSBOW_SHOOT, 3.0F, 0.4F);
         this.sound(SoundEvents.UI_STONECUTTER_TAKE_RESULT, 3.0F, 0.5F);
         for (int i = 0; i < 60; i++) {
            Vec3 at = square.place(this.random.nextInt(360), 4.0 + this.random.nextDouble() * 12.0, 5.0 + this.random.nextDouble() * 4.0);
            Fx.shards(level, at.x, at.y, at.z, 2, 0.4, 0.05, i % 3 == 0 ? 0xEBA22C : i % 3 == 1 ? 0xF0E8D8 : 0xD8604A);
         }
      }
      if (this.age == 48) {
         this.from = this.position();
         this.to = square.place(this.getYRot() + 90.0, 3.9, 0);
         this.loose();
      }
      if (this.age > 48) {
         this.sail((this.age - 48) / 11.0, 0.8);
         if (this.age == 59) {
            this.lands();
         }
      }
      if (this.age >= TURNS) {
         this.cut = 30;
         this.skip = 260;
      }
   }

   // ---------------------------------------------------------------- his sounds

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.WOOL_HIT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.LEASH_KNOT_BREAK;
   }

   @Override
   protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
      this.playSound(SoundEvents.LADDER_STEP, 0.7F, 0.6F);
   }
}
