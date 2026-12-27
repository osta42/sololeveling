package com.sololeveling;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** What is going on in one Sun's Tomb: where the sun is, what lies in its shade, how hot each hunter is, and which stones still stand. */
final class GateA8Fight {
   /** Warnings are violet: everything here is gold, and the shade is blue. */
   static final int VIOLET = 0xB84CFF, WHITE = 0xFFFFFF, GOLD = 0xFFC24A;
   /** Where the door to the court stands, along z. */
   static final int DOOR = -14;
   /** So long in the light before it burns, how often it does then, and what it takes. */
   static final int HOT = 100, EVERY = 20;
   static final float BURN = 0.03F;
   /** From the first bell until the light breaks, and what it does to those who stand in it. */
   static final int WARNS = 64;
   static final float BREAKS = 0.24F;
   private static final Map<GateStage, GateA8Fight> ALL = new StageMap<>();

   final GateStage stage;
   final int arrangement;
   FloorProp door, lamp, jar;
   private FloorProp sun;
   private final FloorProp[] hands = new FloorProp[8];
   private final BitSet solid, dim = new BitSet();
   private final List<int[]> paving = new ArrayList<>();
   private final List<Stone> stones = new ArrayList<>();
   private final List<Falling> falling = new ArrayList<>();
   private final Map<UUID, Integer> heat = new HashMap<>();
   private int code, codeAt, slice, called, lastBlow = -100, phase = 1, flareAt = -1, flareNext, passNext, emberNext, struckAt = -100;
   private boolean told, dark;
   private Vec3 was = Vec3.ZERO;
   private double fast;

   /** A standing stone: its corner, how wide, deep and high it is, and how often it has been run into. */
   private static final class Stone {
      int x, z, wide, deep, high, hits;
   }

   private static final class Falling {
      double x, z;
      int left;
   }

   GateA8Fight(GateStage stage) {
      this.stage = stage;
      this.arrangement = stage.arrangement;
      this.solid = GateA8Ground.solid(this.arrangement);
      for (int z = GateA8Ground.Z0; z <= GateA8Ground.Z1; z++) {
         for (int x = GateA8Ground.X0; x <= GateA8Ground.X1; x++) {
            if (GateA8Ground.paved(x, z, this.arrangement) && !this.solid.get(GateA8Ground.index(x, 0, z))) {
               this.paving.add(new int[] {x, z});
            }
         }
      }
      for (int i = 0; i < GateA8Ground.STONES_MANY; i++) {
         int[] at = GateA8Ground.stone(this.arrangement, i);
         this.stone(at[0], at[1], 4, 4, GateA8Ground.STONE);
      }
      for (int k = -1; k <= 1; k += 2) {
         this.stone(k * 11 - 1, 40, 3, 3, 11);
         this.stone(k * 21 - 1, 44, 3, 3, 11);
         this.stone(k * 13 - 2, -1, 5, 2, 10);
      }
      ALL.put(stage, this);
   }

   static GateA8Fight of(FloorStage stage) {
      return stage instanceof GateStage gate ? ALL.get(gate) : null;
   }

   static void forget(GateStage stage) {
      ALL.remove(stage);
   }

   private void stone(int x, int z, int wide, int deep, int high) {
      Stone one = new Stone();
      one.x = x;
      one.z = z;
      one.wide = wide;
      one.deep = deep;
      one.high = high;
      this.stones.add(one);
   }

   // ---------------------------------------------------------------- the sun and its shade

   /** The sun is in this hand, and every shadow lies where it then lies. */
   void raise(int hand) {
      this.sun = this.stage.prop("sun", 0, 0, GateA8Ground.HZ, 0, 0);
      for (int i = 0; i < 8; i++) {
         if (i != GateA8Ground.MISSING) {
            double a = Math.toRadians(i * 45);
            this.hands[i] = this.stage.prop("hand", Math.sin(a) * GateA8Ground.OUT, GateA8Ground.WRIST, GateA8Ground.HZ - Math.cos(a) * GateA8Ground.OUT, i * 45, i == hand ? 1 : 0);
         }
      }
      this.go(GateA8Ground.code(GateA8Ground.ROUND, hand, hand, 1));
      this.passNext = 700;
      double[] at = this.sun();
      for (int[] p : this.paving) {
         this.lay(p, at, List.of());
      }
   }

   private void go(int code) {
      this.code = code;
      this.codeAt = this.stage.age;
      this.sun.state(code);
   }

   double[] sun() {
      return GateA8Ground.sun(this.code, this.stage.age - this.codeAt);
   }

   private boolean resting() {
      return GateA8Ground.kind(this.code) != GateA8Ground.LOW && this.stage.age - this.codeAt >= GateA8Ground.ticks(this.code);
   }

   private void hands(int hand) {
      for (int i = 0; i < 8; i++) {
         if (this.hands[i] != null && this.hands[i].state() != (i == hand ? 1 : 0)) {
            this.hands[i].state(i == hand ? 1 : 0);
         }
      }
   }

   /** One hand gives it to the next, or, later on, throws it right across. */
   void pass() {
      if (this.stage.won || !this.resting() || this.flareAt >= 0) {
         return;
      }
      int from = GateA8Ground.to(this.code), to = GateA8Ground.next(from);
      if (this.phase >= 2) {
         to = (from + 4) % 8;
         to = to == GateA8Ground.MISSING ? to + 1 : to;
         this.go(GateA8Ground.code(GateA8Ground.ACROSS, from, to, 200));
         this.emberNext = this.stage.age + 50;
      } else {
         this.go(GateA8Ground.code(GateA8Ground.ROUND, from, to, 180));
      }
      this.hands(to);
      this.passNext = this.stage.age + (this.stage.lord() == null ? 760 : 400);
      this.stage.sound(SoundEvents.GRINDSTONE_USE, 0, 30, GateA8Ground.HZ, 6.0F, 0.4F);
   }

   /** What throws a shade though it is no stone: canopies, and the Lord. */
   private List<double[]> round() {
      List<double[]> all = new ArrayList<>();
      for (int group : new int[] {2, 3, 4, this.stage.waveGroup()}) {
         for (FloorMob mob : this.stage.group(group)) {
            if (mob instanceof GateA8Mobs.Canopist one && one.shades()) {
               all.add(new double[] {this.stage.x(mob.getX()), this.stage.y(mob.getY()) + 4.4, this.stage.z(mob.getZ()), 2.9});
            }
         }
      }
      Mob lord = this.stage.lord();
      if (lord != null && lord.isAlive()) {
         all.add(new double[] {this.stage.x(lord.getX()), this.stage.y(lord.getY()) + lord.getBbHeight() * 0.55, this.stage.z(lord.getZ()), lord.getBbWidth() * 0.6});
      }
      return all;
   }

   private List<double[]> rounds = List.of();

   /** Whether a place lies in the shade now. */
   boolean shade(double x, double y, double z) {
      double[] at = this.sun();
      return this.dark || this.under(x, y, z, at, this.rounds) || GateA8Ground.shaded(this.solid, x, y + 0.2, z, at);
   }

   /** For one of its creatures: whether it stands in the light. */
   boolean lit(Mob mob) {
      return !this.shade(this.stage.x(mob.getX()), this.stage.y(mob.getY()), this.stage.z(mob.getZ()));
   }

   private boolean under(double x, double y, double z, double[] at, List<double[]> rounds) {
      for (double[] o : rounds) {
         if (Math.abs(o[0] - x) < 12 && Math.abs(o[2] - z) < 12 && GateA8Ground.behind(x, y + 0.2, z, at, o[0], o[1], o[2], o[3])) {
            return true;
         }
      }
      return false;
   }

   private void lay(int[] p, double[] at, List<double[]> rounds) {
      int i = GateA8Ground.index(p[0], 0, p[1]);
      boolean now = this.dark || this.under(p[0], 0, p[1], at, rounds) || GateA8Ground.shaded(this.solid, p[0], 0.1, p[1], at);
      if (now == this.dim.get(i)) {
         return;
      }
      this.dim.set(i, now);
      BlockPos place = this.stage.middle.offset(p[0], -1, p[1]);
      BlockState to = GateA8Place.paving(this.stage.level.getBlockState(place), now);
      if (to != null) {
         this.stage.level.setBlock(place, to, 2 | 16);
      }
   }

   /** The paving is gone over again and again, a sixteenth of it each tick, scattered: a shadow's edge crumbles rather than jumps. */
   private void lay() {
      if (this.slice == 0) {
         this.rounds = this.round();
      }
      double[] at = this.sun();
      for (int i = this.slice * 7 % 16; i < this.paving.size(); i += 16) {
         this.lay(this.paving.get(i), at, this.rounds);
      }
      this.slice = (this.slice + 1) % 16;
   }

   // ---------------------------------------------------------------- how hot it is

   private void burn() {
      for (ServerPlayer hunter : this.stage.hunters()) {
         int hot = this.heat.getOrDefault(hunter.getUUID(), 0);
         boolean in = !this.shade(this.stage.x(hunter.getX()), this.stage.y(hunter.getY()), this.stage.z(hunter.getZ()));
         hot = in ? Math.min(HOT + EVERY, hot + 2) : Math.max(0, hot - 8);
         if (in && hot >= HOT * 0.55) {
            this.stage.level.sendParticles(ParticleTypes.SMOKE, hunter.getX(), hunter.getY() + 1.2, hunter.getZ(), hot >= HOT ? 5 : 2, 0.25, 0.5, 0.25, 0.01);
            if (hot >= HOT * 0.55 && hot < HOT * 0.55 + 2) {
               this.stage.level.playSound(null, hunter.blockPosition(), SoundEvents.FIRE_EXTINGUISH, net.minecraft.sounds.SoundSource.HOSTILE, 0.5F, 1.6F);
               if (!this.told) {
                  this.told = true;
                  this.stage.say("heat");
               }
            }
         }
         if (hot >= HOT + EVERY) {
            hot = HOT;
            this.stage.hurt(hunter, BURN);
            this.stage.level.sendParticles(ParticleTypes.FLAME, hunter.getX(), hunter.getY() + 0.9, hunter.getZ(), 14, 0.3, 0.6, 0.3, 0.02);
            this.stage.level.playSound(null, hunter.blockPosition(), SoundEvents.PLAYER_HURT_ON_FIRE, net.minecraft.sounds.SoundSource.HOSTILE, 0.7F, 1.0F);
         }
         this.heat.put(hunter.getUUID(), hot);
      }
   }

   // ---------------------------------------------------------------- the light breaks

   private void flare() {
      if (this.flareAt < 0) {
         return;
      }
      int t = this.flareAt++;
      if (t == 0) {
         this.stage.mood(GateA8.FLARE);
      }
      if (t < WARNS && t % 16 == 0) {
         this.stage.sound(SoundEvents.BELL_BLOCK, 0, 12, this.stage.clear == GateRoll.Clear.HOLD ? 30 : GateA8Ground.HZ, 6.0F, 0.6F + t * 0.012F);
      }
      if (t < WARNS && t % 4 == 0) {
         // whoever stands in it is told so
         for (ServerPlayer hunter : this.stage.hunters()) {
            if (!this.shade(this.stage.x(hunter.getX()), this.stage.y(hunter.getY()), this.stage.z(hunter.getZ()))) {
               DeepBoss.circle(this.stage.level, hunter.getX(), hunter.getY() + 0.15, hunter.getZ(), 1.1, VIOLET, 14);
            }
         }
      }
      if (t == WARNS) {
         double[] at = this.sun();
         this.stage.sound(SoundEvents.FIRECHARGE_USE, at[0] * 0.4, 10, at[2], 8.0F, 0.4F);
         this.stage.sound(SoundEvents.GENERIC_EXPLODE.value(), at[0] * 0.4, 10, at[2], 5.0F, 0.5F);
         for (ServerPlayer hunter : this.stage.hunters()) {
            if (!this.shade(this.stage.x(hunter.getX()), this.stage.y(hunter.getY()), this.stage.z(hunter.getZ()))) {
               this.stage.hurt(hunter, BREAKS);
               this.stage.level.sendParticles(ParticleTypes.FLAME, hunter.getX(), hunter.getY() + 1, hunter.getZ(), 40, 0.4, 0.8, 0.4, 0.06);
            }
         }
      }
      if (t >= WARNS + 16) {
         this.flareAt = -1;
         if (this.stage.mood() == GateA8.FLARE) {
            this.stage.mood(GateA8.NOON);
         }
         this.passNext = Math.min(this.passNext, this.stage.age + 30);
      }
   }

   /** A drop of it falls on the place where a hunter stands. */
   private void ember(double x, double z) {
      Falling one = new Falling();
      one.x = x;
      one.z = z;
      one.left = 34;
      this.falling.add(one);
      this.stage.prop("ember", x, 0, z, 0, 0).passing(70);
   }

   private void fall() {
      for (Iterator<Falling> it = this.falling.iterator(); it.hasNext();) {
         Falling one = it.next();
         Vec3 at = this.stage.world(one.x, 0, one.z);
         if (one.left % 3 == 0) {
            DeepBoss.circle(this.stage.level, at.x, at.y + 0.15, at.z, 2.6, VIOLET, 24);
         }
         if (one.left-- > 0) {
            continue;
         }
         it.remove();
         this.stage.sound(SoundEvents.FIRECHARGE_USE, one.x, 0, one.z, 2.0F, 0.6F);
         this.stage.level.sendParticles(ParticleTypes.LAVA, at.x, at.y + 0.3, at.z, 18, 1.0, 0.2, 1.0, 0);
         for (ServerPlayer hunter : this.stage.hunters()) {
            if (hunter.position().distanceTo(at) < 2.9) {
               this.stage.hurt(hunter, 0.14F);
               Fight.throwBack(hunter, at.x, at.z, 3, 0.35);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the stones

   /**
    * Something great runs against a stone: it breaks to half its height, and the next time to nothing. Shade is what it costs.
    * True if there was a stone there.
    */
   boolean struck(Mob mob) {
      AABB box = mob.getBoundingBox().inflate(1.0, 0, 1.0);
      double x0 = this.stage.x(box.minX) + 0.5, x1 = this.stage.x(box.maxX) + 0.5, z0 = this.stage.z(box.minZ) + 0.5, z1 = this.stage.z(box.maxZ) + 0.5;
      if (this.stage.age - this.struckAt < 50) {
         return false;
      }
      for (Stone one : this.stones) {
         if (one.hits < 2 && x1 > one.x && x0 < one.x + one.wide && z1 > one.z && z0 < one.z + one.deep) {
            this.struckAt = this.stage.age;
            this.crack(one);
            return true;
         }
      }
      return false;
   }

   private void crack(Stone one) {
      one.hits++;
      int from = one.hits == 1 ? one.high / 2 : 0;
      for (int y = from; y < one.high; y++) {
         for (int x = one.x; x < one.x + one.wide; x++) {
            for (int z = one.z; z < one.z + one.deep; z++) {
               int i = GateA8Ground.index(x, y, z);
               if (this.solid.get(i)) {
                  this.solid.clear(i);
                  this.stage.level.setBlock(this.stage.middle.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2 | 16);
                  if (y == 0) {
                     this.paving.add(new int[] {x, z});
                  }
               }
            }
         }
      }
      double x = one.x + one.wide * 0.5 - 0.5, z = one.z + one.deep * 0.5 - 0.5;
      Vec3 at = this.stage.world(x, from + 2, z);
      this.stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CUT_SANDSTONE.defaultBlockState()), at.x, at.y, at.z, 260, one.wide * 0.5, 2.0, one.deep * 0.5, 0.2);
      this.stage.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 40, one.wide * 0.6, 1.5, one.deep * 0.6, 0.06);
      this.stage.sound(SoundEvents.GENERIC_EXPLODE.value(), x, 3, z, 4.0F, 0.6F);
      this.stage.sound(SoundEvents.DEEPSLATE_BREAK, x, 3, z, 4.0F, 0.4F);
   }

   /** The pack's Lord has no word for us when it runs into something: it is seen by how it stops. */
   private void watch() {
      Mob lord = this.stage.lord();
      if (lord == null || !lord.isAlive() || lord instanceof GateLord) {
         return;
      }
      double now = lord.position().subtract(this.was).horizontalDistance();
      this.was = lord.position();
      if (now < 3 && this.fast > 0.34 && now < this.fast * 0.4 && this.struck(lord)) {
         ServerPlayer by = this.stage.hunters().stream().findFirst().orElse(null);
         lord.invulnerableTime = 0;
         lord.hurt(by == null ? this.stage.level.damageSources().magic() : this.stage.level.damageSources().indirectMagic(by, by), lord.getMaxHealth() * 0.03F);
         lord.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 3));
         if (by != null) {
            Combat.addPosture(lord, Combat.maxPosture(lord) * 0.5F, by);
         }
         this.fast = 0;
         return;
      }
      this.fast = now < 3 ? now : 0;
   }

   // ---------------------------------------------------------------- its Lord

   void phase(int phase) {
      this.phase = phase;
      if (phase >= 3 && GateA8Ground.kind(this.code) != GateA8Ground.LOW) {
         int hand = GateA8Ground.to(this.code);
         this.go(GateA8Ground.code(GateA8Ground.LOW, hand, hand, 160));
         this.hands(-1);
      } else {
         this.passNext = Math.min(this.passNext, this.stage.age + 60);
      }
   }

   private void sunday() {
      Mob lord = this.stage.lord();
      int now = this.stage.age;
      if (lord == null) {
         if (now >= this.passNext) {
            this.pass();
         }
         return;
      }
      if (!lord.isAlive()) {
         return;
      }
      if (this.flareNext == 0) {
         this.flareNext = now + 260;
         this.passNext = now + 500;
      }
      if (now >= this.flareNext && (this.resting() || this.phase >= 3)) {
         this.flareNext = now + (this.phase >= 3 ? 320 : 400);
         this.flareAt = 0;
      } else if (now >= this.passNext && this.phase < 3) {
         this.pass();
      }
      if (this.phase >= 2 && now >= this.emberNext && this.flareAt < 0 && (!this.resting() || this.phase >= 3)) {
         this.emberNext = now + (this.phase >= 3 ? 130 : 60);
         List<ServerPlayer> all = this.stage.hunters();
         for (int i = 0; i < Math.min(3, all.size()); i++) {
            ServerPlayer hunter = all.get((now / 60 + i) % all.size());
            if (this.stage.y(hunter.getY()) < 3) {
               this.ember(this.stage.x(hunter.getX()), this.stage.z(hunter.getZ()));
            }
         }
      }
   }

   // ---------------------------------------------------------------- manners and waking

   static float yaw(double dx, double dz) {
      return (float)Math.toDegrees(Math.atan2(-dx, dz));
   }

   /** One blow is begun at a time, with a breath between. */
   boolean turn() {
      if (this.stage.age - this.lastBlow < Math.max(6, 18 - 4 * this.stage.party)) {
         return false;
      }
      this.lastBlow = this.stage.age;
      return true;
   }

   /** A group is called when hunters come to it, and wakes as fast as there may be more awake. */
   void call(int group, double x, double z, double r) {
      List<FloorMob> all = this.stage.group(group);
      if (all.isEmpty()) {
         return;
      }
      int bit = 1 << group;
      if ((this.called & bit) == 0) {
         if (!this.stage.near(x, z, r) && all.stream().allMatch(FloorMob::asleep)) {
            return;
         }
         this.called |= bit;
         this.stage.sound(SoundEvents.BELL_RESONATE, x, 3, z, 2.5F, 1.2F);
      }
      int room = Math.max(this.stage.most() - this.stage.awake(), this.stage.awake() == 0 ? 1 : 0);
      for (FloorMob one : all) {
         if (room > 0 && one.isAlive() && one.asleep()) {
            one.rouse();
            room--;
         }
      }
   }

   /** The next free place about a middle, three blocks clear. */
   double[] spot(double cx, double cz, double r, int[] k) {
      for (int tries = 0; tries < 240; tries++, k[0]++) {
         double a = k[0] * 2.39996, d = 1.5 + (k[0] * 2.3) % (r - 1.5), x = cx + Math.cos(a) * d * 1.3, z = cz + Math.sin(a) * d * 0.8;
         if (this.free((int)Math.round(x), (int)Math.round(z))) {
            k[0]++;
            return new double[] {x, 0, z};
         }
      }
      return new double[] {cx, 0, cz};
   }

   private boolean free(int x, int z) {
      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            if (!GateA8Ground.paved(x + dx, z + dz, this.arrangement)) {
               return false;
            }
            for (int up = 0; up < 4; up++) {
               if (this.solid.get(GateA8Ground.index(x + dx, up, z + dz))) {
                  return false;
               }
            }
         }
      }
      return true;
   }

   // ---------------------------------------------------------------- the door

   void shut() {
      this.blocks(Blocks.AIR, Blocks.BARRIER);
   }

   void open() {
      if (this.door != null && this.door.state() == 0) {
         this.door.state(1);
         this.blocks(Blocks.BARRIER, Blocks.AIR);
         this.stage.sound(SoundEvents.IRON_DOOR_OPEN, 0, 5, DOOR, 5.0F, 0.4F);
         this.stage.sound(SoundEvents.GRINDSTONE_USE, 0, 5, DOOR, 4.0F, 0.4F);
      }
   }

   private void blocks(Block from, Block to) {
      for (int x = -4; x <= 4; x++) {
         for (int y = 0; y <= 15; y++) {
            BlockPos at = this.stage.middle.offset(x, y, DOOR);
            if (this.stage.level.getBlockState(at).is(from)) {
               this.stage.level.setBlock(at, to.defaultBlockState(), 2);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the end

   void letGo() {
      for (FloorProp hand : this.hands) {
         if (hand != null) {
            hand.state(2);
         }
      }
   }

   void sets() {
      double[] at = this.sun();
      int from = Math.clamp((int)Math.round(Math.hypot(at[0], at[2] - GateA8Ground.HZ) * 7 / GateA8Ground.OUT), 0, 7);
      int hand = Math.floorMod((int)Math.round(Math.toDegrees(Math.atan2(at[0], GateA8Ground.HZ - at[2])) / 45), 8);
      this.go(GateA8Ground.code(GateA8Ground.SETS, from, hand, 210));
   }

   void night() {
      this.dark = true;
   }

   // ---------------------------------------------------------------- light on the ground

   private static void dust(ServerLevel level, double x, double y, double z, int colour, float size) {
      level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), size), x, y, z, 1, 0, 0, 0, 0);
   }

   /** Two coloured edges and a white line between: something will come along here. */
   static void lane(ServerLevel level, Vec3 from, double yaw, double length, double half, int colour) {
      double a = Math.toRadians(yaw), dx = -Math.sin(a), dz = Math.cos(a);
      for (double t = 0.4; t <= length; t += 0.8) {
         for (int side = -1; side <= 1; side++) {
            dust(level, from.x + dx * t - dz * half * side, from.y + 0.15, from.z + dz * t + dx * half * side, side == 0 ? WHITE : colour, side == 0 ? 0.8F : 1.5F);
         }
      }
   }

   void tick() {
      this.lay();
      this.fall();
      if (this.stage.won) {
         if (this.stage.mood() == GateA8.FLARE) {
            this.stage.mood(GateA8.NOON);
         }
         return;
      }
      if (this.stage.age % 2 == 0) {
         this.burn();
      }
      this.watch();
      this.flare();
      this.sunday();
   }
}
