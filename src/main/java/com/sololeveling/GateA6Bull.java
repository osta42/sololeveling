package com.sololeveling;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * The Threadbound Bull. He was told to follow the thread, and then the other end was let go of. He goes where the thread
 * goes; hunters are in the way. He never asks the game for a path, only the maze's own drawing, so he finds his way after
 * every shift. Section 11 of docs/gates/a6-red-thread.md.
 */
public class GateA6Bull extends GateLord {
   public static final int HORNS = FIRST, CHARGE = FIRST + 1, STAMP = FIRST + 2, FOLLOW = FIRST + 3, HEDGE = FIRST + 4, TOSS = FIRST + 5, TAUT = FIRST + 6, WIND = FIRST + 7;
   /** Open after a parry or a hedge; his horns in a stone; wound up on the needle; walking off; a hunter on his horns. */
   public static final int OPEN = 40, STUCK = 41, BOUND = 42, WALKS = 43, HOLDS = 44;
   /** Flag: he is running now, in the attacks where he does. */
   public static final int RUNNING = 1;
   /** The moments of his attacks, for his art too. */
   public static final int HOOK1 = 16, HOOK2 = 31, SETS_OFF = 34, LANDS = 26, SECOND = 38, LIGHTS = 30, SCOOPS = 22, PULLS = 34, RING1 = 32, RINGS = 24;
   public static final double REACH = 7, WIDE = 3.4, SPEED = 1.25, LONG = 36;
   private static final int YELLOW = GateA6Creature.YELLOW;
   /** How far from the needle he may stand. */
   private static final double HEART = 19;

   /** A thread he has left on the ground. */
   private record Line(double x0, double z0, double x1, double z1, int until, FloorProp prop) {
   }

   private final int[] ready = new int[16];
   private final Set<UUID> once = new HashSet<>();
   private final List<Line> lines = new ArrayList<>();
   private final List<double[]> path = new ArrayList<>();
   private int last = -1, before = -1, openFor, side = 1, parries, visit, tugs, alone, boundAt = -9999, away = -1;
   private boolean turnedAside, lands, far;
   private float visitHealth, soft = 1;
   private double run, fromX, fromZ;

   public GateA6Bull(EntityType<? extends GateA6Bull> type, Level level) {
      super(type, level, BossEvent.BossBarColor.RED);
      this.noPhysics = true;
      this.setNoGravity(true);
   }

   @Override
   public String shape() {
      return "bull";
   }

   @Override
   protected double throwing() {
      return 6;
   }

   @Override
   protected int turns() {
      return this.phase() >= 3 ? 80 : 60;
   }

   @Override
   protected int dying() {
      return 90;
   }

   private GateStage gate() {
      return this.stage instanceof GateStage gate ? gate : null;
   }

   /** In a hunt, before he has run home. */
   boolean hunts() {
      GateStage gate = this.gate();
      return gate != null && gate.clear == GateRoll.Clear.HUNT && this.phase() == 1;
   }

   private double x() {
      return this.stage == null ? 0 : this.stage.x(this.getX());
   }

   private double z() {
      return this.stage == null ? 0 : this.stage.z(this.getZ());
   }

   /** Whether a place lies in the heart. */
   private static boolean heart(double x, double z) {
      return Math.max(Math.abs(x), Math.abs(z)) < 23.8 && Math.abs(x) + Math.abs(z) < 36;
   }

   private boolean home() {
      return heart(this.x(), this.z());
   }

   private boolean ready(int act) {
      return this.tickCount >= this.ready[act - FIRST];
   }

   private void start(int act, int rest) {
      this.ready[act - FIRST] = this.tickCount + rest;
      this.before = this.last;
      this.last = act;
      this.turnedAside = false;
      this.parries = 0;
      this.run = 0;
      this.once.clear();
      this.flag(RUNNING, false);
      this.act(act);
   }

   private void open(int act, int ticks, float soft) {
      Holds.drop(this);
      this.clearFloor();
      this.flag(RUNNING, false);
      this.openFor = ticks;
      this.soft = soft;
      this.setDeltaMovement(Vec3.ZERO);
      this.act(act);
   }

   @Override
   protected void done(int gap) {
      this.soft = 1;
      this.flag(RUNNING, false);
      this.side = this.random.nextBoolean() ? 1 : -1;
      super.done(this.phase() >= 3 ? gap * 2 / 3 : gap);
   }

   @Override
   protected boolean canReel() {
      int act = this.act();
      return super.canReel() && act < OPEN && act != FOLLOW && act != WIND && !this.flag(RUNNING);
   }

   @Override
   protected void parried(ServerPlayer player) {
      super.parried(player);
      this.turnedAside = true;
      this.parries++;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && (this.act() == OPEN || this.act() == STUCK || this.act() == BOUND)) {
         amount *= this.soft;
      }
      boolean hit = super.hurt(source, amount);
      if (hit && !this.level().isClientSide && this.act() == HOLDS && source.getEntity() instanceof ServerPlayer hunter) {
         ServerPlayer held = Holds.of(this);
         if (held != null && (held != hunter || ++this.tugs >= 2)) {
            boolean other = held != hunter;
            Holds.drop(this);
            this.sound(SoundEvents.LEASH_KNOT_BREAK, 2.4F, .6F);
            this.open(OPEN, other ? 60 : 30, 1.1F);
         }
      }
      return hit;
   }

   // ---------------------------------------------------------------- how he goes

   /** Towards a place in the gate's own numbers, as the maze stands now; in the heart round the needle and the stones. */
   private void glide(double x, double z, double speed) {
      GateStage gate = this.gate();
      if (gate == null) {
         return;
      }
      double mx = this.x(), mz = this.z();
      boolean here = this.home();
      if (here && heart(x, z)) {
         double r = Math.hypot(x, z);
         if (r > HEART) {
            x *= HEART / r;
            z *= HEART / r;
         }
      } else {
         double[] to = GateA6Hedges.of(gate).towards(mx, mz, x, z, 1.6);
         x = to[0];
         z = to[1];
      }
      double dx = x - mx, dz = z - mz, l = Math.hypot(dx, dz), v = Math.min(speed, l * .22);
      double tx = l < .05 ? 0 : dx / l * v, tz = l < .05 ? 0 : dz / l * v;
      if (here) {
         double[] push = this.round(mx, mz, dx, dz, 0, 0, 5.6);
         tx += push[0];
         tz += push[1];
         for (GateA6Thread.Stone s : GateA6Thread.of(gate).stones) {
            if (s.until == 0) {
               push = this.round(mx, mz, dx, dz, s.x, s.z, 4);
               tx += push[0];
               tz += push[1];
            }
         }
      }
      Vec3 now = this.getDeltaMovement();
      this.setDeltaMovement(now.x + (tx - now.x) * .25, 0, now.z + (tz - now.z) * .25);
   }

   /** Out from something that stands there, and along it the way that leads on. */
   private double[] round(double mx, double mz, double dx, double dz, double x, double z, double wide) {
      double ax = mx - x, az = mz - z, far = Math.hypot(ax, az);
      if (far > wide || far < .01) {
         return new double[2];
      }
      double out = (wide - far) * .16, turn = Math.signum(ax * dz - az * dx);
      return new double[]{ax / far * out - az / far * turn * .09, az / far * out + ax / far * turn * .09};
   }

   private void still() {
      Vec3 now = this.getDeltaMovement();
      this.setDeltaMovement(now.x * .5, 0, now.z * .5);
   }

   private void look(double dx, double dz, double most) {
      float yaw = (float)Math.toDegrees(Math.atan2(dz, dx)) - 90;
      this.setYRot(this.getYRot() + (float)Mth.clamp(Mth.wrapDegrees(yaw - this.getYRot()), -most, most));
      this.yBodyRot = this.yHeadRot = this.getYRot();
   }

   /** One tick at a run in this direction, in the gate's numbers. */
   private void runs(double dx, double dz, double speed) {
      double l = Math.max(.001, Math.hypot(dx, dz));
      this.setDeltaMovement(dx / l * speed, 0, dz / l * speed);
      this.look(dx, dz, 26);
      if (this.age % 3 == 0) {
         this.sound(SoundEvents.RAVAGER_STEP, 2.4F, .6F);
         this.sound(SoundEvents.WOOD_STEP, 2, .5F);
      }
      if (this.level() instanceof ServerLevel level && this.age % 2 == 0) {
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GRASS_BLOCK.defaultBlockState()), this.getX(), this.getY() + .2, this.getZ(), 8, 1.2, .1, 1.2, .1);
      }
   }

   /** Whoever stands before him while he runs. */
   private void tramples(float power) {
      Vec3 d = GateA6Creature.way(this.getYRot());
      for (ServerPlayer one : this.hunters(8)) {
         double x = one.getX() - this.getX(), z = one.getZ() - this.getZ(), along = x * d.x + z * d.z, off = Math.abs(x * -d.z + z * d.x);
         if (along < -2.4 || along > 5 || off > WIDE / 2 + .35 || Math.abs(one.getY() - this.getY()) > 3 || !this.once.add(one.getUUID())) {
            continue;
         }
         if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(power))) {
            Fight.throwBack(one, one.getX() - d.x + d.z * .7, one.getZ() - d.z - d.x * .7, 6, .42);
         }
      }
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      this.setNoGravity(true);
      this.fallDistance = 0;
      if (this.stage == null) {
         return;
      }
      Vec3 v = this.getDeltaMovement();
      this.setDeltaMovement(v.x, Mth.clamp(this.stage.world(0, 0, 0).y - this.getY(), -.5, .5), v.z);
      GateStage gate = this.gate();
      if (gate == null || !this.isAlive()) {
         return;
      }
      GateA6Hedges.of(gate).parts(this.x(), this.z(), 2.2);
      this.lines.removeIf(line -> {
         if (this.tickCount > line.until) {
            line.prop.discard();
            return true;
         }
         return false;
      });
      if (this.act() == REST && this.tickCount % 12 == 0 && v.horizontalDistance() > .06) {
         this.sound(SoundEvents.CAMEL_STEP, 2.4F, .5F);
         this.sound(SoundEvents.WOOD_STEP, 1.4F, .5F);
      }
      if (this.phase() >= 3 && this.tickCount % 4 == 0) {
         level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.WHITE_WOOL)), this.getX(), this.getY() + 5, this.getZ(), 2, 1.4, 1, 1.4, .04);
      }
   }

   // ---------------------------------------------------------------- what he does next

   /** A hunt begins in the heart, and he sets out at once. */
   void setOut() {
      this.visit = 0;
      this.visitHealth = this.getMaxHealth();
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      GateStage gate = this.gate();
      if (gate == null) {
         return;
      }
      double hx = gate.x(hunter.getX()), hz = gate.z(hunter.getZ());
      GateA6Thread thread = GateA6Thread.of(gate);
      GateA6Hedges hedges = GateA6Hedges.of(gate);
      if (!this.hunts() && !this.home()) {
         // the thread leads home, and there he stays
         this.away = -1;
         this.act(WALKS);
         return;
      }
      if (this.follows(gate, thread, hedges)) {
         return;
      }
      if (this.hunts()) {
         boolean sees = distance < 26 && hedges.clear(this.x(), this.z(), hx, hz, 1);
         if (sees && ++this.visit > 500 || this.visitHealth - this.getHealth() > this.getMaxHealth() * .1F) {
            this.away = this.farthest(gate, hedges);
            this.act(WALKS);
            return;
         }
         if (!sees) {
            this.visitHealth = Math.max(this.visitHealth, this.getHealth());
            if (hz > 56) {
               // they are on the terrace: he waits below
               hx = 0;
               hz = 40;
            }
            this.glide(hx, hz, .42);
            Vec3 v = this.getDeltaMovement();
            if (v.horizontalDistance() > .05) {
               this.look(v.x, v.z, 9);
            }
            return;
         }
      } else if (!heart(hx, hz)) {
         // nobody shoots him from the lanes for nothing
         if (this.gap <= 0 && this.ready(STAMP) && distance < 70) {
            this.far = true;
            this.start(STAMP, 110);
            return;
         }
         this.glide(0, this.z() < 0 ? -9 : 9, .16);
         this.face(hunter.getX(), hunter.getZ(), 4);
         return;
      } else if (gate.clear == GateRoll.Clear.HOLD && gate.drawn) {
         this.alone = distance > 14 ? this.alone + 1 : 0;
         if (this.alone > 160) {
            double r = Math.max(.1, Math.hypot(this.x(), this.z()));
            this.glide(this.x() / r * 6, this.z() / r * 6, .2);
            this.look(-this.x(), -this.z(), 6);
            return;
         }
      }
      double a = Math.atan2(this.z() - hz, this.x() - hx) + this.side * .3;
      this.glide(hx + Math.cos(a) * 7, hz + Math.sin(a) * 7, distance > 12 ? .36 : .2);
      this.face(hunter.getX(), hunter.getZ(), 7);
      if (this.gap > 0) {
         return;
      }
      int next = this.choose(gate, distance, hx, hz);
      if (next >= 0) {
         this.far = false;
         this.start(next, switch (next) {
            case HORNS -> 45;
            case CHARGE -> 130;
            case STAMP -> 160;
            case HEDGE -> 420;
            case TOSS -> 240;
            case TAUT -> 260;
            default -> 400;
         });
      }
   }

   /** A thread lies there. Then there is nothing else. */
   private boolean follows(GateStage gate, GateA6Thread thread, GateA6Hedges hedges) {
      GateA6Thread.Trail trail = thread.trail;
      if (trail == null || !trail.done() && trail.length() < 14 || trail.length() < 8) {
         return false;
      }
      double[] first = trail.points.get(0);
      if (!this.hunts() && trail.part != GateA6Maze.HEART) {
         thread.clear();
         return false;
      }
      double d = Math.hypot(first[0] - this.x(), first[1] - this.z());
      if (d < 24 && hedges.clear(this.x(), this.z(), first[0], first[1], 1.2) || d < 5) {
         this.start(FOLLOW, 0);
         return true;
      }
      if (trail.age > 700) {
         thread.clear();
         return false;
      }
      this.glide(first[0], first[1], .75);
      Vec3 v = this.getDeltaMovement();
      if (v.horizontalDistance() > .05) {
         this.look(v.x, v.z, 14);
      }
      return true;
   }

   private int farthest(GateStage gate, GateA6Hedges hedges) {
      int found = 1, most = -1, here = GateA6Maze.at(this.x(), this.z());
      for (int part = 1; part <= 5; part++) {
         int way = hedges.maze.way(here, hedges.maze.middle(part)).size();
         if (way > most) {
            most = way;
            found = part;
         }
      }
      return found;
   }

   private int choose(GateStage gate, double distance, double hx, double hz) {
      int phase = this.phase();
      boolean home = !this.hunts();
      double best = 0;
      int found = -1;
      for (int act = HORNS; act <= WIND; act++) {
         if (act == FOLLOW || !this.ready(act) || act == this.last && act == this.before) {
            continue;
         }
         boolean may = switch (act) {
            case HORNS -> distance < REACH + .4;
            case CHARGE -> distance > 5;
            case STAMP -> distance < 10;
            case HEDGE -> home && phase >= 2;
            case TOSS -> home && phase >= 2 && distance < 6.6;
            case TAUT -> home && phase >= 2 && this.lines.size() >= 2;
            default -> home && phase >= 3 && distance < 16;
         };
         if (!may) {
            continue;
         }
         double weight = switch (act) {
            case HORNS -> 3;
            case CHARGE -> 3.2;
            case STAMP -> 2.4;
            case HEDGE -> 2.6;
            case TOSS -> 2.4;
            case TAUT -> 3;
            default -> 3.6;
         };
         weight *= (act == this.last ? .25 : 1) * (.4 + this.random.nextDouble());
         if (weight > best) {
            best = weight;
            found = act;
         }
      }
      return found;
   }

   /** The ball falls from his nose ring and rolls a little way. */
   private void drops(GateStage gate) {
      GateA6Thread thread = GateA6Thread.of(gate);
      if (this.hunts() || !this.home() || thread.trail != null || thread.lies(GateA6Maze.HEART) || gate.age - thread.used < 400 && thread.used > 0) {
         return;
      }
      for (int k = 0; k < 24; k++) {
         double a = Math.toRadians(this.getYRot() + 90) + (this.random.nextDouble() - .5) * (1 + k * .3), x = this.x() + Math.cos(a) * 8, z = this.z() + Math.sin(a) * 8;
         if (Math.hypot(x, z) < 17 && Math.hypot(x, z) > 5 && thread.stone(x, z, 3) == null && !GateA6Hedges.of(gate).solid(x, z)) {
            thread.put(GateA6Maze.HEART, x, z);
            this.sound(SoundEvents.WOOL_FALL, 2, .7F);
            return;
         }
      }
   }

   // ---------------------------------------------------------------- his attacks

   @Override
   protected void strike(ServerLevel level, int act) {
      GateStage gate = this.gate();
      if (gate == null) {
         // shown for a picture
         if (this.age > 160) {
            this.done(20);
         }
         return;
      }
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case HORNS -> this.horns(level, gate, hunter);
         case CHARGE -> this.charge(level, gate, hunter);
         case STAMP -> this.stamp(level, gate, hunter);
         case FOLLOW -> this.follow(level, gate);
         case HEDGE -> this.hedge(gate);
         case TOSS -> this.scoop(level, gate, hunter);
         case HOLDS -> this.holds();
         case TAUT -> this.taut(level, gate);
         case WIND -> this.wind(level, gate);
         case WALKS -> this.walks(gate);
         default -> {
            this.still();
            if (act == BOUND && this.age % 18 == 5) {
               this.sound(SoundEvents.LEASH_KNOT_PLACE, 2, .5F);
            }
            if (this.age >= this.openFor) {
               this.done(16);
            }
         }
      }
   }

   private void horns(ServerLevel level, GateStage gate, ServerPlayer hunter) {
      this.still();
      int next = this.age <= HOOK1 ? HOOK1 : HOOK2;
      if (hunter != null && next - this.age > 5) {
         this.face(hunter.getX(), hunter.getZ(), 6);
         if (flat(this.getX(), this.getZ(), hunter) > 5.6) {
            Vec3 d = GateA6Creature.way(this.getYRot());
            this.glide(this.x() + d.x * 2, this.z() + d.z * 2, .26);
         }
      }
      if (this.age < HOOK2 && this.age % 4 == 1) {
         for (int k = -6; k <= 6; k++) {
            Vec3 d = GateA6Creature.way(this.getYRot() + k * 10.8);
            circle(level, this.getX() + d.x * REACH, this.getY() + .15, this.getZ() + d.z * REACH, .15, YELLOW, 1);
         }
      }
      if (this.age == HOOK1 || this.age == HOOK2) {
         this.sound(SoundEvents.TRIDENT_THROW.value(), 1.8F, .5F);
         this.swing(REACH, 130, this.age == HOOK1 ? .7F : .8F);
      }
      if (this.age == HOOK2 + 3 && this.parries >= 2) {
         this.drops(gate);
         this.open(OPEN, 45, 1.15F);
      } else if (this.age > HOOK2 + 13) {
         this.drops(gate);
         this.done(18);
      }
   }

   private void charge(ServerLevel level, GateStage gate, ServerPlayer hunter) {
      GateA6Hedges hedges = GateA6Hedges.of(gate);
      Vec3 d = GateA6Creature.way(this.getYRot());
      if (this.age < SETS_OFF) {
         this.still();
         if (hunter != null && this.age < SETS_OFF - 9) {
            this.face(hunter.getX(), hunter.getZ(), 6);
         }
         if (this.age % 10 == 4) {
            this.sound(SoundEvents.GRASS_BREAK, 2.4F, .5F);
            this.sound(SoundEvents.CAMEL_STEP, 2, .6F);
         }
         if (this.age % 4 == 1) {
            double l = 4;
            while (l < LONG && !hedges.solid(this.x() + d.x * l, this.z() + d.z * l)) {
               l += .5;
            }
            GateA6Creature.lane(level, this.position(), this.getYRot(), l, WIDE, YELLOW);
         }
         this.fromX = this.x();
         this.fromZ = this.z();
         return;
      }
      if (this.age == SETS_OFF) {
         this.flag(RUNNING, true);
         this.sound(SoundEvents.COW_AMBIENT, 3, .4F);
      }
      double x = this.x(), z = this.z(), gone = Math.hypot(x - this.fromX, z - this.fromZ);
      hedges.parts(x + d.x * 3, z + d.z * 3, 1.9);
      GateA6Thread.Stone stone = GateA6Thread.of(gate).stone(x + d.x * 2.4, z + d.z * 2.4, 2.4);
      boolean needle = Math.hypot(x + d.x * 2.6, z + d.z * 2.6) < 3, hedge = false;
      for (int s = -1; s <= 1; s++) {
         hedge |= hedges.solid(x + d.x * 3.6 - d.z * s * 1.2, z + d.z * 3.6 + d.x * s * 1.2);
      }
      // the way out may stand open: in the last fight he does not run through it
      boolean out = !this.hunts() && !heart(x + d.x * 2, z + d.z * 2) && heart(this.fromX, this.fromZ);
      if (stone != null || needle || hedge || gone > LONG || this.age > SETS_OFF + 34 || out) {
         this.setDeltaMovement(Vec3.ZERO);
         this.leaves(gate, this.fromX, this.fromZ, x + d.x * 3, z + d.z * 3);
         if (stone != null) {
            GateA6Thread.of(gate).breaks(stone);
            this.open(STUCK, 90, 1.1F);
         } else if (needle || hedge) {
            this.sound(needle ? SoundEvents.ANVIL_LAND : SoundEvents.AZALEA_LEAVES_BREAK, 2.4F, .5F);
            this.open(OPEN, 45, 1.1F);
         } else {
            this.done(20);
         }
         this.drops(gate);
         return;
      }
      this.runs(d.x, d.z, SPEED);
      this.tramples(1.3F);
   }

   /** Where he has run a thread stays on the ground. */
   private void leaves(GateStage gate, double x0, double z0, double x1, double z1) {
      double l = Math.hypot(x1 - x0, z1 - z0);
      if (this.phase() < 2 || !this.home() || l < 6) {
         return;
      }
      if (this.lines.size() >= 4) {
         this.lines.remove(0).prop.discard();
      }
      float yaw = (float)Math.toDegrees(Math.atan2(z1 - z0, x1 - x0)) - 90;
      this.lines.add(new Line(x0, z0, x1, z1, this.tickCount + 500, gate.prop("line", x0, 0, z0, yaw, (int)Math.round(l * 4))));
   }

   private void stamp(ServerLevel level, GateStage gate, ServerPlayer hunter) {
      this.still();
      if (hunter != null && this.age < 14) {
         this.face(hunter.getX(), hunter.getZ(), 6);
      }
      Vec3 at = this.ahead(3.4);
      if (this.age < LANDS && this.age % 3 == 1) {
         circle(level, at.x, at.y + .15, at.z, 4.6, YELLOW, 34);
      } else if (this.age >= LANDS && this.age < SECOND && this.age % 3 == 1) {
         circle(level, at.x, at.y + .15, at.z, 5.2, YELLOW, 34);
         circle(level, at.x, at.y + .15, at.z, 8, YELLOW, 46);
      }
      if (this.age == 5) {
         this.sound(SoundEvents.COW_AMBIENT, 2.6F, .5F);
         if (this.far) {
            // the ground answers under those who are not there
            for (ServerPlayer one : gate.hunters()) {
               double y = GateA6Creature.ground(level, one.getX(), one.getY(), one.getZ(), 4);
               if (!heart(gate.x(one.getX()), gate.z(one.getZ())) && !Double.isNaN(y)) {
                  this.markExactly(one.getX(), y, one.getZ(), 1.9, LANDS - 5 + 6, .9F, YELLOW, null);
               }
            }
         }
      }
      if (this.age == LANDS || this.age == SECOND) {
         boolean first = this.age == LANDS;
         this.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 2.4F, first ? .6F : .5F);
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState()), at.x, at.y + .2, at.z, 60, first ? 2 : 4, .1, first ? 2 : 4, .2);
         for (ServerPlayer one : this.hunters(16)) {
            double d = flat(at.x, at.z, one);
            if (Math.abs(one.getY() - this.getY()) < (first ? 3 : 1) && (first ? d <= 4.9 : d > 4.6 && d <= 8.3) && this.burnt(one, first ? 1.2F : .7F)) {
               Fight.throwBack(one, at.x, at.z, first ? 5 : 2.5, .35);
               Wounds.add(one, Wounds.Kind.DENT, this, 1);
            }
         }
      }
      if (this.age > SECOND + 12) {
         this.drops(gate);
         this.done(20);
      }
   }

   /** Along the laid thread, from its beginning to its end. */
   private void follow(ServerLevel level, GateStage gate) {
      GateA6Thread thread = GateA6Thread.of(gate);
      GateA6Thread.Trail trail = thread.trail;
      if (trail == null || this.age > 340) {
         thread.clear();
         this.done(12);
         return;
      }
      double x = this.x(), z = this.z();
      double[] first = trail.points.get(0);
      if (this.age < LIGHTS) {
         this.still();
         if (this.age == 2) {
            thread.light();
            this.sound(SoundEvents.COW_AMBIENT, 2.6F, .45F);
         }
         if (this.age % 5 == 1) {
            thread.edges();
         }
         this.look(first[0] - x, first[1] - z, 9);
         this.path.clear();
         this.path.add(new double[]{x, z});
         // to its beginning, round the needle
         double dx = first[0] - x, dz = first[1] - z, l = dx * dx + dz * dz, t = l < .01 ? 0 : -(x * dx + z * dz) / l, nx = x + dx * t, nz = z + dz * t, r = Math.hypot(nx, nz);
         if (t > 0 && t < 1 && r < 4.6) {
            double ax = r < .1 ? -dz / Math.sqrt(l) : nx / r, az = r < .1 ? dx / Math.sqrt(l) : nz / r;
            this.path.add(new double[]{ax * 6, az * 6});
         }
         return;
      }
      this.flag(RUNNING, true);
      if (this.age % 6 == 1) {
         thread.edges();
      }
      List<double[]> all = new ArrayList<>(this.path);
      int lead = all.size();
      all.addAll(trail.points);
      double speed = 1.12, left = this.run += speed;
      int at = 0;
      double[] to = all.get(all.size() - 1);
      boolean end = true;
      for (int i = 0; i + 1 < all.size(); i++) {
         double[] a = all.get(i), b = all.get(i + 1);
         double l = Math.hypot(b[0] - a[0], b[1] - a[1]);
         at = i;
         if (left <= l) {
            double t = l < .01 ? 1 : left / l;
            to = new double[]{a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t};
            end = false;
            break;
         }
         left -= l;
      }
      boolean on = at >= lead - 1;
      double r = Math.hypot(to[0], to[1]);
      if (r < 3.9 && r > .01) {
         to = new double[]{to[0] / r * 3.9, to[1] / r * 3.9};
      }
      double dx = to[0] - x, dz = to[1] - z, l = Math.hypot(dx, dz);
      if (l > .05) {
         this.runs(dx, dz, Math.min(l, 1.7));
      }
      this.tramples(1.2F);
      if (on) {
         GateA6Thread.Stone stone = thread.stone(to[0], to[1], GateA6Thread.CORNER);
         if (stone != null) {
            thread.breaks(stone);
            thread.clear();
            this.open(STUCK, 90, 1.1F);
            return;
         }
         if (this.phase() >= 3 && this.tickCount - this.boundAt > 1000 && wound(trail.points, at - lead + 1) >= 300) {
            this.boundAt = this.tickCount;
            thread.clear();
            this.sound(SoundEvents.LEASH_KNOT_PLACE, 3, .4F);
            this.sound(SoundEvents.ANVIL_LAND, 2, .5F);
            this.open(BOUND, 140, 1.25F);
            return;
         }
      }
      if (end) {
         if (trail.done()) {
            thread.clear();
            this.done(24);
         } else {
            this.run -= speed;
         }
      }
   }

   /** How far round the needle a thread goes, in degrees, up to its n-th step; what lies further off than nine blocks does not count. */
   static double wound(List<double[]> points, int n) {
      double sum = 0;
      for (int i = 0; i < Math.min(n, points.size() - 1); i++) {
         double[] a = points.get(i), b = points.get(i + 1);
         if (Math.hypot(a[0], a[1]) < 9 && Math.hypot(b[0], b[1]) < 9) {
            sum += Mth.wrapDegrees(Math.toDegrees(Math.atan2(b[1], b[0]) - Math.atan2(a[1], a[0])));
         }
      }
      return Math.abs(sum);
   }

   private void hedge(GateStage gate) {
      this.still();
      if (this.age == 2) {
         this.sound(SoundEvents.COW_AMBIENT, 3, .45F);
         this.sound(SoundEvents.AZALEA_LEAVES_BREAK, 3, .5F);
      }
      if (this.age == 12) {
         this.wings(gate);
      }
      if (this.age > 44) {
         this.done(16);
      }
   }

   /** Two of the four rise, three in a red gate; what stands and is not wanted sinks. */
   private void wings(GateStage gate) {
      GateA6Hedges hedges = GateA6Hedges.of(gate);
      List<Integer> all = new ArrayList<>(List.of(0, 1, 2, 3));
      Collections.shuffle(all, new java.util.Random(this.random.nextLong()));
      // rather those that do not stand yet
      all.sort((a, b) -> Boolean.compare(hedges.wings[a], hedges.wings[b]));
      for (int i = 0; i < 4; i++) {
         hedges.wing(all.get(i), i < (gate.red ? 3 : 2));
      }
   }

   private void scoop(ServerLevel level, GateStage gate, ServerPlayer hunter) {
      this.still();
      if (hunter != null && this.age < 15) {
         this.face(hunter.getX(), hunter.getZ(), 7);
      }
      if (this.age < SCOOPS && this.age % 3 == 1) {
         for (int k = -4; k <= 4; k++) {
            Vec3 d = GateA6Creature.way(this.getYRot() + k * 10);
            circle(level, this.getX() + d.x * 5.6, this.getY() + .15, this.getZ() + d.z * 5.6, .15, YELLOW, 1);
         }
      }
      if (this.age == SCOOPS) {
         this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 2, .5F);
         ServerPlayer taken = null;
         for (ServerPlayer one : this.hunters(9)) {
            if (flat(this.getX(), this.getZ(), one) > 6 || this.off(one) > 40 || Math.abs(one.getY() - this.getY()) > 3) {
               continue;
            }
            this.turnedAside = false;
            boolean hit = Fight.hurt(one, this.damageSources().mobAttack(this), this.power(.5F));
            if (this.turnedAside) {
               this.open(OPEN, 50, 1.1F);
               return;
            }
            if (hit && taken == null) {
               taken = one;
            }
         }
         this.lands = false;
         this.tugs = 0;
         if (taken != null && Holds.seize(this, taken, 40, 4.4, 4.6, held -> {
            this.lands = true;
            Holds.toss(this, held, 9, this.power(.8F));
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, .5F);
         })) {
            this.act(HOLDS);
            return;
         }
      }
      if (this.age > SCOOPS + 18) {
         this.done(20);
      }
   }

   private void holds() {
      this.still();
      if (this.lands) {
         if (this.age > 52) {
            this.done(20);
         }
      } else if (Holds.of(this) == null) {
         this.open(OPEN, 60, 1.1F);
      } else if (this.age > 60) {
         Holds.drop(this);
         this.done(20);
      }
   }

   private void taut(ServerLevel level, GateStage gate) {
      this.still();
      if (this.age == 1) {
         this.sound(SoundEvents.LEASH_KNOT_PLACE, 3, .5F);
         for (Line line : this.lines) {
            line.prop.state(line.prop.state() % 1000 + 1000);
         }
      }
      if (this.age < PULLS) {
         if (this.age % 4 == 1) {
            for (Line line : this.lines) {
               GateA6Creature.line(level, gate.world(line.x0, .9, line.z0), gate.world(line.x1, .9, line.z1), YELLOW, 1.4F, .6);
            }
         }
         if (this.age % 8 == 2) {
            this.sound(SoundEvents.NOTE_BLOCK_BASS.value(), 2.4F, .5F + this.age * .02F);
         }
         return;
      }
      if (this.age == PULLS) {
         this.sound(SoundEvents.CROSSBOW_SHOOT, 3, .5F);
         for (ServerPlayer one : gate.hunters()) {
            double x = gate.x(one.getX()), z = gate.z(one.getZ()), y = gate.y(one.getY());
            for (Line s : this.lines) {
               double dx = s.x1 - s.x0, dz = s.z1 - s.z0, t = Math.clamp(((x - s.x0) * dx + (z - s.z0) * dz) / (dx * dx + dz * dz), 0, 1), nx = s.x0 + dx * t, nz = s.z0 + dz * t;
               if (Math.hypot(x - nx, z - nz) < 1.1 && y < 1 && y > -2 && this.burnt(one, .9F)) {
                  Vec3 at = gate.world(nx, 0, nz);
                  Fight.throwBack(one, at.x, at.z, 3, .35);
                  Wounds.add(one, Wounds.Kind.UNMOORED, this, 1);
                  break;
               }
            }
         }
         this.lines.forEach(line -> line.prop.passing(8));
         this.lines.clear();
      }
      if (this.age > PULLS + 14) {
         this.done(20);
      }
   }

   /** The bands of the Winding: from and to, in blocks round him. */
   public static double[] band(int k) {
      return k % 2 == 0 ? new double[]{3.4, 9} : new double[]{9, 15};
   }

   private void wind(ServerLevel level, GateStage gate) {
      this.still();
      int many = gate.red ? 4 : 3;
      for (int k = 0; k < many; k++) {
         int at = RING1 + k * RINGS;
         double[] band = band(k);
         if (this.age < at && this.age >= at - (k == 0 ? RING1 : RINGS) && this.age % 4 == 1) {
            circle(level, this.getX(), this.getY() + .15, this.getZ(), band[0] + .2, YELLOW, (int)(band[0] * 7));
            circle(level, this.getX(), this.getY() + .15, this.getZ(), (band[0] + band[1]) / 2, YELLOW, (int)(band[0] * 5));
            circle(level, this.getX(), this.getY() + .15, this.getZ(), band[1] - .2, YELLOW, (int)(band[1] * 7));
         }
         if (this.age == at) {
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.4F, .4F);
            this.sound(SoundEvents.TRIDENT_THROW.value(), 2, .5F);
            for (ServerPlayer one : this.hunters(20)) {
               double d = flat(this.getX(), this.getZ(), one);
               if (d >= band[0] && d <= band[1] && Math.abs(one.getY() - this.getY()) < 4 && this.burnt(one, 1)) {
                  Fight.throwBack(one, this.getX(), this.getZ(), 4, .35);
               }
            }
         }
      }
      if (this.age > RING1 + (many - 1) * RINGS + 8) {
         // wound up in his own thread
         this.open(OPEN, 80, 1.25F);
      }
   }

   /** Off to the farthest clearing at a trot, or home to the heart. */
   private void walks(GateStage gate) {
      GateA6Hedges hedges = GateA6Hedges.of(gate);
      boolean home = this.away < 0 || !this.hunts();
      int cell = hedges.maze.middle(home ? GateA6Maze.HEART : this.away);
      double x = home ? 7 : GateA6Maze.x(cell), z = home ? 7 : GateA6Maze.z(cell);
      this.glide(x, z, home ? .8 : .55);
      Vec3 v = this.getDeltaMovement();
      if (v.horizontalDistance() > .05) {
         this.look(v.x, v.z, 10);
      }
      if (this.age % 7 == 0) {
         this.sound(SoundEvents.CAMEL_STEP, 2.6F, .5F);
      }
      if (home ? Math.hypot(this.x(), this.z()) < 15 && this.home() : Math.hypot(this.x() - x, this.z() - z) < 4 || this.age > 420) {
         this.visit = 0;
         this.visitHealth = this.getHealth();
         this.done(10);
      }
   }

   // ---------------------------------------------------------------- the turn to a phase

   @Override
   protected void turning(ServerLevel level, int phase) {
      GateStage gate = this.gate();
      if (gate == null) {
         return;
      }
      this.still();
      if (this.age <= 1) {
         Holds.drop(this);
         this.clearFloor();
         this.soft = 1;
         this.flag(RUNNING, false);
         GateA6Thread.of(gate).clear();
      }
      if (this.age == 10) {
         this.sound(SoundEvents.COW_AMBIENT, 4, .4F);
         this.sound(SoundEvents.RAVAGER_ROAR, 1.6F, .5F);
      }
      if (this.age == 22) {
         for (ServerPlayer hunter : gate.watchers()) {
            hunter.playNotifySound(SoundEvents.AZALEA_LEAVES_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, .5F);
         }
         this.wings(gate);
      }
      if (phase >= 3 && this.age % 5 == 0) {
         this.sound(SoundEvents.WOOL_BREAK, 2.4F, .6F);
         level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.WHITE_WOOL)), this.getX(), this.getY() + 4.5, this.getZ(), 30, 1.8, 1.4, 1.8, .18);
      }
   }
}
