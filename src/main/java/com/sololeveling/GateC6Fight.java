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
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/** What is going on at one mountain: the beat, the rings that run over it, which drums are silent, whose turn it is. */
final class GateC6Fight {
   /** Warnings are cyan with white; gold is only ever good for the hunters. */
   static final int WARN = 0x30E4FF, WHITE = 0xFFFFFF, GOLD = 0xFFCC66;
   /** Ticks a great drum is silent once it has answered, and one of the four on the rim. */
   private static final int HUSHED = 240, RIM_HUSHED = 400;
   private static final StageMap<GateStage, GateC6Fight> ALL = new StageMap<>();

   /** A wave over the ground. */
   private static final class Ring {
      double x, z;
      int level, state, at;
      boolean wall, gold;
      FloorMob by;
      float power;
      final Set<Object> felt = new HashSet<>();
      /** Those it is passing now: true while they have been on the ground all the time. */
      final Map<ServerPlayer, Boolean> under = new HashMap<>();
   }

   /** A plate a Cymbalist has thrown. */
   private static final class Plate {
      GateC6Folk.Cymbalist by;
      FloorProp prop;
      double x, z, dx, dz;
      int level, half, at, long_;
      final Set<ServerPlayer> out = new HashSet<>(), back = new HashSet<>();
   }

   private static final class Step {
      double px, pz, vx, vz;
   }

   final GateStage stage;
   final GateC6Place place;
   final FloorProp hall;
   final FloorProp[] skins, rims;
   private final boolean[] armed;
   private final int[] silent, rimSilent;
   private final List<Ring> rings = new ArrayList<>();
   private final List<Plate> plates = new ArrayList<>();
   private final Map<UUID, Step> steps = new HashMap<>();
   private final List<double[]> taken = new ArrayList<>();
   FloorProp old;
   /** Where he knelt down. */
   Vec3 last;
   float lastYaw;
   private int tempo, called, turnBeat = -1, turns, lastRung = -10;
   private long start;
   private boolean told, quiet;

   GateC6Fight(GateStage stage) {
      this.stage = stage;
      this.place = GateC6Place.of(stage.arrangement);
      this.hall = stage.prop("hall", 0, 0, 0, 0, 0);
      this.start = stage.level.getGameTime();
      this.skins = new FloorProp[this.place.houses.length];
      this.silent = new int[this.skins.length];
      this.armed = new boolean[this.skins.length];
      this.rims = new FloorProp[4];
      this.rimSilent = new int[4];
      ALL.put(stage, this);
   }

   static GateC6Fight of(FloorStage stage) {
      return stage instanceof GateStage gate ? ALL.get(gate) : null;
   }

   static void forget(GateStage stage) {
      ALL.remove(stage);
   }

   static float yaw(double dx, double dz) {
      return (float)Math.toDegrees(Math.atan2(-dx, dz));
   }

   // ---------------------------------------------------------------- the beat

   int half() {
      return GateC6.HALF[this.tempo];
   }

   /** Ticks since the last beat. */
   int phase() {
      return (int)Math.floorMod(this.stage.level.getGameTime() - this.start, (long)(2 * this.half()));
   }

   int beat() {
      return (int)((this.stage.level.getGameTime() - this.start) / (2 * this.half()));
   }

   /** Everything lifts its stick: a blow that lands now is an answer. */
   boolean off() {
      return !this.quiet && Math.abs(this.phase() - this.half()) <= GateC6.WINDOW;
   }

   /** The tick on which everything here begins its blows. */
   boolean lifts() {
      return this.phase() == this.half();
   }

   void tempo(int tempo) {
      this.tempo = Math.clamp(tempo, 0, GateC6.HALF.length - 1);
      this.start = this.stage.level.getGameTime();
      this.hall.state(this.tempo);
   }

   /** No more of it. */
   void hush() {
      this.quiet = true;
      this.hall.state(GateC6.HUSH);
      this.rings.clear();
      this.plates.clear();
   }

   private void everywhere(SoundEvent sound, float volume, float pitch) {
      for (ServerPlayer one : this.stage.everyone()) {
         one.playNotifySound(sound, SoundSource.HOSTILE, volume, pitch);
      }
   }

   private void sounds() {
      int phase = this.phase();
      if (phase == 0) {
         boolean first = this.beat() % 4 == 0;
         this.everywhere(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), first ? 1.0F : 0.75F, first ? 0.5F : 0.6F);
         if (first) {
            this.everywhere(SoundEvents.WARDEN_HEARTBEAT, 0.7F, 0.6F);
         }
         this.great();
      } else if (phase == this.half()) {
         this.everywhere(SoundEvents.NOTE_BLOCK_HAT.value(), 0.45F, 0.8F);
      }
   }

   // ---------------------------------------------------------------- rings

   /** Something strikes the ground: a ring as far as {@code reach}; {@code echo} if it comes back again. */
   void ring(double x, double z, int level, double reach, boolean echo, boolean gold, FloorMob by, float power) {
      this.send(x, z, level, reach, echo ? GateC6.ECHO : 0, false, gold, by, power);
   }

   /** Too high to jump, but there is a gap in it, this way from its middle. */
   void wall(double x, double z, int level, double reach, double gap, FloorMob by, float power) {
      this.send(x, z, level, reach, Math.floorMod((int)Math.round(gap / 10), 36) << 8, true, false, by, power);
   }

   private void send(double x, double z, int level, double reach, int more, boolean wall, boolean gold, FloorMob by, float power) {
      Ring r = new Ring();
      r.x = x;
      r.z = z;
      r.level = level;
      r.state = (int)Math.clamp(reach, 2, 60) | more;
      r.wall = wall;
      r.gold = gold;
      r.by = by;
      r.power = power;
      r.at = this.stage.age;
      this.rings.add(r);
      this.stage.prop(wall ? "wall" : gold ? "ring_gold" : "ring", x, level, z, 0, r.state).passing(GateC6.life(r.state, wall) + 1);
   }

   private void run() {
      for (Ring r : List.copyOf(this.rings)) {
         int t = this.stage.age - r.at;
         double at = GateC6.wide(r.state, t, r.wall);
         if (at < 0) {
            this.rings.remove(r);
            continue;
         }
         boolean returns = GateC6.returns(r.state, t);
         if (r.gold) {
            this.answers(r, at);
            continue;
         }
         for (ServerPlayer one : this.stage.hunters()) {
            double x = this.stage.x(one.getX()), z = this.stage.z(one.getZ()), y = this.stage.y(one.getY()), d = Math.hypot(x - r.x, z - r.z);
            List<Object> key = List.of(one, returns);
            boolean here = Math.abs(d - at) < 0.62 && y > r.level - 0.6 && this.place.top((int)Math.round(x), (int)Math.round(z)) == r.level - 1;
            if (r.wall) {
               if (here && y < r.level + 2.3 && !GateC6.gap(r.state, x - r.x, z - r.z, at) && r.felt.add(key)) {
                  this.struck(r, one, 4);
               }
               continue;
            }
            if (here && !r.felt.contains(key)) {
               r.under.merge(one, y < r.level + 0.5, Boolean::logicalAnd);
            } else {
               Boolean low = r.under.remove(one);
               if (low != null && r.felt.add(key) && low) {
                  this.struck(r, one, 1.8);
               }
            }
         }
      }
   }

   private void struck(Ring r, ServerPlayer one, double back) {
      boolean hit;
      if (r.by != null && r.by.isAlive()) {
         hit = r.by.burnt(one, r.power);
      } else {
         this.stage.hurt(one, 0.05F);
         hit = true;
      }
      if (hit) {
         Vec3 from = this.stage.world(r.x, 0, r.z);
         Fight.throwBack(one, from.x, from.z, back, 0.26);
         Fx.shards(this.stage.level, one.getX(), one.getY() + 0.3, one.getZ(), 8, 0.4, 0.3, WARN);
      }
   }

   /** A gold one does nothing to hunters. */
   private void answers(Ring r, double at) {
      for (FloorMob mob : this.creatures()) {
         double d = Math.hypot(this.stage.x(mob.getX()) - r.x, this.stage.z(mob.getZ()) - r.z), y = this.stage.y(mob.getY());
         if (Math.abs(d - at) > 0.9 || y < r.level - 1 || y > r.level + 2.5 || !r.felt.add(mob)) {
            continue;
         }
         Fx.shards(this.stage.level, mob.getX(), mob.getY() + mob.getBbHeight() * 0.5, mob.getZ(), 18, 0.5, 0.4, GOLD);
         if (mob instanceof GateC6Drummer he) {
            he.answered(2, true);
         } else {
            this.stage.hurt(mob, 0.34F);
            if (mob instanceof GateC6Creature one && one.isAlive()) {
               one.reels();
            }
         }
      }
   }

   private List<FloorMob> creatures() {
      List<FloorMob> all = new ArrayList<>();
      // a Lord is in no group
      if (this.stage.lord() instanceof GateC6Drummer he && he.isAlive()) {
         all.add(he);
      }
      for (int group : new int[] {0, 1, 2, this.stage.waveGroup(), this.stage.waveGroup() - 1}) {
         all.addAll(this.stage.group(group));
      }
      return all;
   }

   // ---------------------------------------------------------------- the great drums

   void drums() {
      for (int i = 0; i < this.skins.length; i++) {
         GateC6Place.House h = this.place.houses[i];
         int k = i;
         this.skins[i] = this.stage.prop("skin", h.x(), h.level(), h.front(), 0, i * 4, 1.9F, 7.0F, (prop, hunter) -> this.struckHouse(k));
         for (int side = -1; side <= 1; side += 2) {
            this.stage.prop("tassel", h.x() + side * 1.95, h.level(), h.front(), 0, i, 1.9F, 7.0F, (prop, hunter) -> this.struckHouse(k));
         }
      }
      for (int i = 0; i < 4; i++) {
         double a = Math.PI * (0.25 + 0.5 * i), x = Math.round(Math.sin(a) * 16.3), z = GateC6Place.MID + Math.round(Math.cos(a) * 16.3);
         int k = i;
         this.rims[i] = this.stage.prop("drum", x, GateC6Place.TOP, z, yaw(-x, GateC6Place.MID - z), 0, 2.2F, 2.9F, (prop, hunter) -> this.struckRim(k));
      }
   }

   private void struckHouse(int k) {
      GateC6Place.House h = this.place.houses[k];
      if (this.stage.won || this.armed[k] || this.stage.age < this.silent[k]) {
         return;
      }
      if (!this.off()) {
         this.stage.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), h.x(), h.level() + 3, h.front(), 1.4F, 0.8F);
         return;
      }
      this.armed[k] = true;
      this.skins[k].state(k * 4 + 1);
      this.rung(h.x(), h.level() + 4, h.front());
   }

   private void rung(double x, double y, double z) {
      this.stage.sound(SoundEvents.BELL_BLOCK, x, y, z, 2.4F, 1.4F);
      this.stage.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), x, y, z, 2.4F, 1.0F);
      Vec3 at = this.stage.world(x, y, z);
      Fx.motes(this.stage.level, at.x, at.y, at.z + 0.6, 26, 1.4, 0.08, GOLD);
      Fx.ring(this.stage.level, at.x, at.y, at.z + 0.4, GOLD);
   }

   /** On the beat: one of the great drums after the other, where somebody stands to hear it. */
   private void great() {
      boolean his = this.stage.lord() != null && !(this.stage.clear == GateRoll.Clear.HUNT && this.tempo == 0);
      for (int i = 0; i < this.skins.length; i++) {
         GateC6Place.House h = this.place.houses[i];
         if (this.armed[i]) {
            this.armed[i] = false;
            this.silent[i] = this.stage.age + HUSHED;
            this.skins[i].state(i * 4 + 2);
            this.boom(h, 1.1F);
            this.ring(h.x(), h.front() + 1.2, h.level(), GateC6.HOUSE, false, true, null, 0);
            this.stage.sound(SoundEvents.BELL_RESONATE, h.x(), h.level() + 4, h.front(), 3.0F, 1.0F);
            if (!this.told) {
               this.told = true;
               this.stage.say("answers");
            }
         } else if (!his && this.stage.age >= this.silent[i] && Math.floorMod(this.beat(), 4) == i % 4 && this.near(h)) {
            this.boom(h, 1.0F);
            this.ring(h.x(), h.front() + 1.2, h.level(), GateC6.HOUSE, false, false, null, 0);
         }
      }
   }

   private void boom(GateC6Place.House h, float pitch) {
      this.stage.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), h.x(), h.level() + 4, h.front(), 4.0F, 0.5F * pitch);
      this.stage.sound(SoundEvents.GENERIC_EXPLODE.value(), h.x(), h.level() + 4, h.front(), 0.5F, 0.5F);
      Vec3 at = this.stage.world(h.x(), h.level() + 0.3, h.front() + 1);
      this.stage.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 14, 2.0, 0.1, 0.3, 0.04);
   }

   private boolean near(GateC6Place.House h) {
      for (ServerPlayer one : this.stage.hunters()) {
         double y = this.stage.y(one.getY());
         if (y > h.level() - 1 && y < h.level() + 4 && Math.hypot(this.stage.x(one.getX()) - h.x(), this.stage.z(one.getZ()) - h.front()) < GateC6.HOUSE + 3) {
            return true;
         }
      }
      return false;
   }

   private void struckRim(int k) {
      if (this.stage.won || this.stage.age < this.rimSilent[k]) {
         return;
      }
      double x = this.stage.x(this.rims[k].getX()), z = this.stage.z(this.rims[k].getZ());
      if (!this.off()) {
         this.stage.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), x, GateC6Place.TOP + 1, z, 1.2F, 0.9F);
         return;
      }
      this.rimSilent[k] = this.stage.age + RIM_HUSHED;
      this.rims[k].state(1);
      this.rung(x, GateC6Place.TOP + 1.6, z);
      this.ring(x, z, GateC6Place.TOP, 38, false, true, null, 0);
      if (this.stage.lord() instanceof GateC6Drummer he && he.isAlive()) {
         he.drowned();
      }
   }

   // ---------------------------------------------------------------- plates

   /** How far a plate can fly from here along this line before the ground rises or falls away. */
   double clearWay(double x, double z, double yaw, int level) {
      double a = Math.toRadians(yaw), dx = -Math.sin(a), dz = Math.cos(a);
      for (double d = 1; d <= GateC6.FLIGHT; d += 0.5) {
         int top = this.place.top((int)Math.round(x + dx * d), (int)Math.round(z + dz * d));
         if (top > level || top == GateC6Place.NONE) {
            return Math.max(2, d - 1);
         }
      }
      return GateC6.FLIGHT;
   }

   void plate(GateC6Folk.Cymbalist by, int half) {
      Plate p = new Plate();
      p.by = by;
      p.half = half;
      p.x = this.stage.x(by.getX());
      p.z = this.stage.z(by.getZ());
      double a = Math.toRadians(by.getYRot());
      p.dx = -Math.sin(a);
      p.dz = Math.cos(a);
      p.level = (int)Math.round(this.stage.y(by.getY()));
      p.long_ = (int)Math.round(this.clearWay(p.x, p.z, by.getYRot(), p.level));
      p.at = this.stage.age;
      p.prop = this.stage.prop("plate", p.x, this.stage.y(by.getY()) + 1.0, p.z, by.getYRot(), p.long_ << 8 | half);
      p.prop.passing(2 * half + GateC6.FLIES + 2);
      this.plates.add(p);
   }

   private void plates() {
      for (Plate p : List.copyOf(this.plates)) {
         int t = this.stage.age - p.at;
         if (t > 2 * p.half + GateC6.FLIES || !p.by.isAlive()) {
            this.plates.remove(p);
            if (!p.by.isAlive()) {
               p.prop.discard();
            }
            continue;
         }
         double far = GateC6.flight(t, p.half, p.long_), x = p.x + p.dx * far, z = p.z + p.dz * far;
         boolean back = t >= 2 * p.half;
         if (t > GateC6.FLIES + 1 && !back) {
            if (t % 6 == 0) {
               // the line it will come back along
               Vec3 a = this.stage.world(p.x, p.level, p.z);
               lane(this.stage.level, a, yaw(p.dx, p.dz), p.long_, 0.6);
            }
            continue;
         }
         for (ServerPlayer one : this.stage.hunters()) {
            if (Math.hypot(this.stage.x(one.getX()) - x, this.stage.z(one.getZ()) - z) > 1.15 || Math.abs(this.stage.y(one.getY()) - p.level) > 1.6 || !(back ? p.back : p.out).add(one)) {
               continue;
            }
            p.by.parriedPlate = false;
            if (Fight.hurt(one, p.by.damageSources().mobAttack(p.by), p.by.power(0.9F))) {
               Fight.throwBack(one, one.getX() - (back ? -p.dx : p.dx), one.getZ() - (back ? -p.dz : p.dz), 2.5, 0.3);
            }
            if (p.by.parriedPlate) {
               this.plates.remove(p);
               p.prop.discard();
               this.stage.prop("plate", x, p.level + 1.0, z, yaw(p.dx, p.dz), GateC6.FALLEN).passing(40);
               this.stage.sound(SoundEvents.ANVIL_LAND, x, p.level + 1, z, 0.8F, 1.7F);
               p.by.bare();
               break;
            }
         }
      }
   }

   // ---------------------------------------------------------------- hunters

   private void watch() {
      for (ServerPlayer one : this.stage.hunters()) {
         Step s = this.steps.computeIfAbsent(one.getUUID(), k -> new Step());
         double x = one.getX(), z = one.getZ(), dx = x - s.px, dz = z - s.pz;
         s.px = x;
         s.pz = z;
         if (Math.hypot(dx, dz) < 4) {
            s.vx = s.vx * 0.7 + dx * 0.3;
            s.vz = s.vz * 0.7 + dz * 0.3;
         }
      }
   }

   /** Where this hunter will be in so many ticks if they go on as they do, at most four blocks off and on the same step. In the place's own numbers. */
   double[] going(ServerPlayer hunter, int ticks) {
      Step s = this.steps.get(hunter.getUUID());
      double x = this.stage.x(hunter.getX()), z = this.stage.z(hunter.getZ()), dx = s == null ? 0 : s.vx * ticks, dz = s == null ? 0 : s.vz * ticks, d = Math.hypot(dx, dz), k = d > 4 ? 4 / d : 1;
      return this.place.stand(x + dx * k, z + dz * k) == this.place.stand(x, z) ? new double[] {x + dx * k, z + dz * k} : new double[] {x, z};
   }

   /** The step of the mountain at this height. */
   static int level(double y) {
      return y > GateC6Place.TOP - 0.7 ? GateC6Place.TOP : y > GateC6Place.SECOND - 0.7 ? GateC6Place.SECOND : y > GateC6Place.FIRST - 0.7 ? GateC6Place.FIRST : GateC6Place.VALLEY;
   }

   // ---------------------------------------------------------------- manners

   /** Two blows may begin on one beat, one more for each hunter more. */
   boolean turn() {
      int beat = this.beat();
      if (beat != this.turnBeat) {
         this.turnBeat = beat;
         this.turns = 0;
      }
      return this.turns++ < 1 + this.stage.party;
   }

   /** Somebody has been struck between two beats: it is heard, once for each. */
   void rings(Vec3 at, int step) {
      if (this.stage.age - this.lastRung < 3) {
         return;
      }
      this.lastRung = this.stage.age;
      this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 1.0F, 1.0F + 0.2F * step);
      Fx.shards(this.stage.level, at.x, at.y, at.z, 9, 0.3, 0.3, GOLD);
   }

   /** A group is called when hunters come to it, and wakes as fast as there may be more awake. */
   void call(int group, GateC6Place.Area area, double reach) {
      List<FloorMob> all = this.stage.group(group);
      if (all.isEmpty()) {
         return;
      }
      int bit = 1 << group;
      if ((this.called & bit) == 0) {
         boolean near = this.stage.hunters().stream().anyMatch(one -> Math.hypot(this.stage.x(one.getX()) - area.x(), this.stage.z(one.getZ()) - area.z()) < reach && Math.abs(this.stage.y(one.getY()) - area.level()) < 3);
         if (!near && all.stream().allMatch(FloorMob::asleep)) {
            return;
         }
         this.called |= bit;
      }
      int room = Math.max(this.stage.most() - this.stage.awake(), this.stage.awake() == 0 ? 1 : 0);
      for (FloorMob one : all) {
         if (room > 0 && one.isAlive() && one.asleep()) {
            one.rouse();
            room--;
         }
      }
   }

   /** The next free place in an area, counting from {@code k}. */
   double[] spot(GateC6Place.Area a, int[] k, double from, int wide) {
      for (int tries = 0; tries < 400; tries++) {
         int n = k[0]++;
         double q = n * 2.39996, r = a.r() * (from + (n * 0.137) % (0.97 - from)), x = a.x() + Math.cos(q) * r, z = a.z() + Math.sin(q) * r;
         if (this.taken.stream().noneMatch(o -> Math.hypot(o[0] - x, o[1] - z) < 1.8 + wide * 0.6) && GateC6Place.clear(this.stage, x, a.level(), z, wide, wide + 2)) {
            this.taken.add(new double[] {x, z});
            if (this.taken.size() > 8) {
               this.taken.remove(0);
            }
            return new double[] {x, z};
         }
      }
      return new double[] {a.x(), a.z()};
   }

   // ---------------------------------------------------------------- warnings

   static void dust(ServerLevel level, double x, double y, double z, int colour, float size) {
      level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), size), x, y, z, 1, 0, 0, 0, 0);
   }

   /** Two edges and a white line between: something will come along here. */
   static void lane(ServerLevel level, Vec3 from, double yaw, double length, double half) {
      double a = Math.toRadians(yaw), dx = -Math.sin(a), dz = Math.cos(a);
      for (double t = 0.6; t <= length; t += 0.8) {
         for (int side = -1; side <= 1; side++) {
            dust(level, from.x + dx * t - dz * half * side, from.y + 0.2, from.z + dz * t + dx * half * side, side == 0 ? WHITE : WARN, side == 0 ? 0.8F : 1.5F);
         }
      }
   }

   /** The edges of a cone before a creature, and a white arc across its end. */
   static void cone(ServerLevel level, Vec3 from, double yaw, double length, double wide) {
      for (int side = -1; side <= 1; side += 2) {
         double a = Math.toRadians(yaw + side * wide / 2);
         for (double t = 0.8; t <= length; t += 0.8) {
            dust(level, from.x - Math.sin(a) * t, from.y + 0.2, from.z + Math.cos(a) * t, WARN, 1.5F);
         }
      }
      int parts = (int)(Math.toRadians(wide) * length / 0.8);
      for (int i = 0; i <= parts; i++) {
         double a = Math.toRadians(yaw - wide / 2 + wide * i / parts);
         dust(level, from.x - Math.sin(a) * length, from.y + 0.2, from.z + Math.cos(a) * length, WHITE, 1.0F);
      }
   }

   void tick() {
      if (this.quiet || this.stage.won) {
         return;
      }
      this.watch();
      this.sounds();
      this.run();
      this.plates();
      for (int i = 0; i < this.skins.length; i++) {
         if (!this.armed[i] && this.skins[i].state() % 4 == 2 && this.stage.age >= this.silent[i]) {
            this.skins[i].state(i * 4);
         }
      }
      for (int i = 0; i < 4; i++) {
         if (this.rims[i].state() == 1 && this.stage.age >= this.rimSilent[i]) {
            this.rims[i].state(0);
         }
      }
   }
}
