package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** What is going on at one steppe: which roads burn, where the herd is on them, which bells are silent, whose turn it is. */
final class GateC4Fight {
   /** Warnings are violet with a white line: nothing else here is violet. */
   static final int WARN = 0xB45CFF, WHITE = 0xFFFFFF, AMBER = 0xFFC860, SPARK = 0xDCE6FF, DUST = 0x9A8058;
   /** Blocks a tick; how long one lot of seven is; how far from the middle they come out of the storm; how long the road is. */
   public static final double SPEED = GateC4.SPEED, LONG = 19, FROM = 56;
   static final double LENGTH = 2 * FROM;
   /** Ticks between the first lot and the second. */
   private static final int SECOND = 14;
   private static final Map<GateStage, GateC4Fight> ALL = new StageMap<>();

   /** The herd on one road. */
   static final class Run {
      final int road;
      /** 1 towards larger x or z, -1 the other way. */
      final int way;
      /** The tick its first beast leaves the storm. */
      final int at;
      /** Called by the Drover himself. */
      final boolean his;
      /** Only he comes along it, on the back of one of them. */
      final boolean lone;
      final Set<Object> felt = new HashSet<>();
      boolean first, second;

      Run(int road, int way, int at, boolean his, boolean lone) {
         this.road = road;
         this.way = way;
         this.at = at;
         this.his = his;
         this.lone = lone;
      }
   }

   private static final class Step {
      double px, pz, vx, vz;
   }

   final GateStage stage;
   final GateC4Place place;
   final List<Run> runs = new ArrayList<>();
   final FloorProp[] bells;
   private final int[] silent;
   private final Map<UUID, Step> steps = new HashMap<>();
   private final List<double[]> taken = new ArrayList<>();
   FloorProp lead, calf;
   private int called, lastBlow = -100, next = 160;
   private boolean told;

   GateC4Fight(GateStage stage) {
      this.stage = stage;
      this.place = GateC4Place.of(stage.arrangement);
      this.bells = new FloorProp[this.place.bells.length];
      this.silent = new int[this.bells.length];
      ALL.put(stage, this);
   }

   static GateC4Fight of(FloorStage stage) {
      return stage instanceof GateStage gate ? ALL.get(gate) : null;
   }

   static void forget(GateStage stage) {
      ALL.remove(stage);
   }

   static float yaw(double dx, double dz) {
      return (float)Math.toDegrees(Math.atan2(-dx, dz));
   }

   // ---------------------------------------------------------------- the herd

   /** Where the road's middle line is, so far from the end they come from: x, z of the place. */
   double[] along(int road, int way, double far) {
      GateC4Place.Road r = this.place.roads[road];
      double t = way * (far - FROM);
      return r.row() ? new double[] {t, r.at()} : new double[] {r.at(), GateC4Place.MID + t};
   }

   float heading(int road, int way) {
      return this.place.roads[road].row() ? yaw(way, 0) : yaw(0, way);
   }

   /** Prints burn along a road, and after {@code warn} ticks the herd comes out of the storm. False if that road is taken. */
   boolean run(int road, int way, int warn, boolean his) {
      return this.run(road, way, warn, his, false);
   }

   boolean run(int road, int way, int warn, boolean his, boolean lone) {
      for (Run one : this.runs) {
         if (one.road == road) {
            return false;
         }
      }
      // it is not sixty blocks off that matters but the middle: they need this long to get there
      Run run = new Run(road, way, this.stage.age + warn, his, lone);
      this.runs.add(run);
      double[] from = this.along(road, way, 0);
      float yaw = this.heading(road, way);
      this.stage.prop("prints", from[0], 0.02, from[1], yaw, warn).passing(warn + (int)((LENGTH + 2 * LONG) / SPEED) + 14);
      double[] near = this.along(road, way, 22);
      this.stage.sound(SoundEvents.RAVAGER_STEP, near[0], 1, near[1], 3.5F, 0.5F);
      this.stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, near[0] * 0.4, 1, near[1] * 0.4, 2.4F, 0.6F);
      return true;
   }

   boolean running(int road) {
      return this.runs.stream().anyMatch(r -> r.road == road);
   }

   /** How soon the herd is at this place, in ticks: 1000 if it does not come here, 0 or less while it goes over it. */
   double soon(double x, double z, boolean onlyHis) {
      double best = 1000;
      for (Run one : this.runs) {
         GateC4Place.Road r = this.place.roads[one.road];
         if (one.lone || onlyHis && !one.his || r.off(x, z) > GateC4Place.HALF + 0.9) {
            continue;
         }
         double far = one.way * ((r.row() ? x : z - GateC4Place.MID)) + FROM, t = one.at + far / SPEED - this.stage.age;
         if (t > -(2 * LONG + 4) / SPEED) {
            best = Math.min(best, t);
         }
      }
      return best;
   }

   private void herd() {
      for (Run one : List.copyOf(this.runs)) {
         int t = this.stage.age - one.at;
         double[] from = this.along(one.road, one.way, 0);
         float yaw = this.heading(one.road, one.way);
         if (t < 0) {
            if (t % 9 == 0) {
               double[] end = this.along(one.road, one.way, 8);
               this.stage.sound(SoundEvents.RAVAGER_STEP, end[0], 1, end[1], 4.0F, 0.5F + 0.1F * (t & 1));
            }
            continue;
         }
         int life = (int)((LENGTH + LONG) / SPEED);
         if (!one.first && !one.lone) {
            one.first = true;
            this.stage.prop("herd", from[0], 0, from[1], yaw, 0).passing(life);
            this.stage.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, from[0] * 0.8, 6, from[1] * 0.8, 3.0F, 0.8F);
         }
         if (!one.second && !one.lone && t >= SECOND) {
            one.second = true;
            this.stage.prop("herd", from[0], 0, from[1], yaw, 1).passing(life);
         }
         double head = t * SPEED;
         if (t % 4 == 0) {
            double[] at = this.along(one.road, one.way, Math.min(head, LENGTH) - 3);
            this.stage.sound(SoundEvents.HORSE_GALLOP, at[0], 1, at[1], 3.0F, 0.6F);
            this.stage.sound(SoundEvents.RAVAGER_STEP, at[0], 1, at[1], 3.0F, 0.6F);
            if (GateC4Place.far(at[0], at[1]) < 50) {
               Vec3 w = this.stage.world(at[0], 0.3, at[1]);
               this.stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_MUD.defaultBlockState()), w.x, w.y, w.z, 26, 1.6, 0.2, 1.6, 0.2);
               this.stage.level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, w.x, w.y, w.z, 3, 1.6, 0.2, 1.6, 0.01);
            }
         }
         this.trample(one, head);
         if (head > LENGTH + 2 * LONG + 6) {
            this.runs.remove(one);
         }
      }
   }

   /** Whether the herd whose first beast has come so far stands over this place: both lots, with no hole between them. */
   private boolean over(Run run, double head, double x, double z, double wide) {
      GateC4Place.Road r = this.place.roads[run.road];
      double far = run.way * (r.row() ? x : z - GateC4Place.MID) + FROM;
      return r.off(x, z) < GateC4Place.HALF + wide && far < head + 1 && far > head - (run.lone ? 5 : SECOND * SPEED + LONG);
   }

   private void trample(Run run, double head) {
      if (this.stage.won) {
         return;
      }
      GateC4Place.Road r = this.place.roads[run.road];
      for (ServerPlayer one : this.stage.hunters()) {
         double x = this.stage.x(one.getX()), z = this.stage.z(one.getZ());
         if (this.stage.y(one.getY()) < 2.6 && this.over(run, head, x, z, -0.1) && run.felt.add(one)) {
            this.stage.hurt(one, 0.17F);
            // out over the nearer edge, and on a little the way they run
            double side = (r.row() ? z : x) >= r.at() ? 1 : -1;
            double dx = r.row() ? run.way * 0.5 : side, dz = r.row() ? side : run.way * 0.5;
            Fight.throwBack(one, one.getX() - dx, one.getZ() - dz, 5.5, 0.45);
            this.stage.level.playSound(null, one.getX(), one.getY(), one.getZ(), SoundEvents.RAVAGER_ATTACK, net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, 0.7F);
         }
      }
      for (FloorMob mob : this.creatures()) {
         double x = this.stage.x(mob.getX()), z = this.stage.z(mob.getZ());
         if (this.stage.y(mob.getY()) > 3 || !this.over(run, head, x, z, 0.2) || !run.felt.add(mob)) {
            continue;
         }
         if (mob instanceof GateC4Drover he) {
            he.trampled(run, r);
         } else if (mob.asleep()) {
            run.felt.remove(mob); // they stand beside the roads, not on them
         } else if (!(mob instanceof GateC4Folk.Thunderhead)) {
            this.stage.hurt(mob, 0.5F);
            double side = (r.row() ? z : x) >= r.at() ? 1 : -1;
            mob.setDeltaMovement(r.row() ? run.way * 0.5 : side * 0.7, 0.45, r.row() ? side * 0.7 : run.way * 0.5);
            mob.hasImpulse = true;
         } else {
            this.stage.hurt(mob, 0.15F);
         }
      }
   }

   private List<FloorMob> creatures() {
      List<FloorMob> all = new ArrayList<>();
      // a Lord is in no group
      if (this.stage.lord() instanceof GateC4Drover he && he.isAlive()) {
         all.add(he);
      }
      for (int group : new int[] {0, 1, 2, this.stage.waveGroup(), this.stage.waveGroup() - 1}) {
         for (FloorMob one : this.stage.group(group)) {
            all.add(one);
         }
      }
      return all;
   }

   /** Until the Lord is there the herd comes by itself, on a road somebody can see. */
   private void byItself() {
      if (this.stage.age < this.next || !this.runs.isEmpty()) {
         return;
      }
      this.next = this.stage.age + 60;
      List<ServerPlayer> all = this.stage.hunters();
      if (all.isEmpty()) {
         return;
      }
      ServerPlayer one = all.get(this.stage.level.random.nextInt(all.size()));
      double x = this.stage.x(one.getX()), z = this.stage.z(one.getZ());
      int road = this.place.nearest(x, z);
      if (this.place.roads[road].off(x, z) < 24 && this.run(road, this.stage.level.random.nextBoolean() ? 1 : -1, 58, false)) {
         this.next = this.stage.age + (this.stage.clear == GateRoll.Clear.HOLD ? 520 : 400) + this.stage.level.random.nextInt(80);
      }
   }

   // ---------------------------------------------------------------- the bells

   void bells() {
      for (int i = 0; i < this.bells.length; i++) {
         double[] b = this.place.bells[i];
         GateC4Place.Road r = this.place.roads[(int)b[2]];
         double dx = r.row() ? 0 : r.at() - b[0], dz = r.row() ? r.at() - b[1] : 0;
         int k = i;
         this.bells[i] = this.stage.prop("bell", b[0], 1.0, b[1], yaw(dx, dz), 0, 1.9F, 3.6F, (prop, hunter) -> this.struck(k, hunter));
      }
   }

   private void struck(int k, ServerPlayer hunter) {
      if (this.stage.won || this.stage.age < this.silent[k]) {
         return;
      }
      double[] b = this.place.bells[k];
      // from the end that is farther from who rang it: there is always time to get off
      GateC4Place.Road r = this.place.roads[(int)b[2]];
      double along = r.row() ? this.stage.x(hunter.getX()) : this.stage.z(hunter.getZ()) - GateC4Place.MID;
      if (!this.run((int)b[2], along > 0 ? 1 : -1, 14, false)) {
         return;
      }
      for (int i = 0; i < this.bells.length; i++) {
         if (this.place.bells[i][2] == b[2]) {
            this.silent[i] = this.stage.age + 480;
            this.bells[i].state(1);
         }
      }
      this.stage.sound(SoundEvents.BELL_BLOCK, b[0], 3, b[1], 3.0F, 0.7F);
      this.stage.sound(SoundEvents.BELL_RESONATE, b[0], 3, b[1], 2.0F, 0.9F);
      Vec3 at = this.stage.world(b[0], 4, b[1]);
      Fx.ring(this.stage.level, at.x, at.y, at.z, AMBER);
      if (!this.told) {
         this.told = true;
         this.stage.say("rung");
      }
      if (this.stage.lord() instanceof GateC4Drover he && he.isAlive()) {
         he.heard(hunter);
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

   /** Where this hunter will be in so many ticks if they go on as they do, at most five blocks from where they are. */
   Vec3 going(ServerPlayer hunter, int ticks) {
      Step s = this.steps.get(hunter.getUUID());
      double dx = s == null ? 0 : s.vx * ticks, dz = s == null ? 0 : s.vz * ticks, d = Math.hypot(dx, dz), k = d > 5 ? 5 / d : 1;
      double x = this.stage.x(hunter.getX() + dx * k), z = this.stage.z(hunter.getZ() + dz * k);
      if (GateC4Place.far(x, z) > 48) {
         x = this.stage.x(hunter.getX());
         z = this.stage.z(hunter.getZ());
      }
      return this.stage.world(x, 0, z);
   }

   // ---------------------------------------------------------------- manners

   /** One blow is begun at a time, with a breath between. */
   boolean turn() {
      if (this.stage.age - this.lastBlow < Math.max(6, 20 - 4 * this.stage.party)) {
         return false;
      }
      this.lastBlow = this.stage.age;
      return true;
   }

   /** A group is called when hunters come to it, and wakes as fast as there may be more awake. */
   void call(int group, GateC4Place.Area area, double reach) {
      List<FloorMob> all = this.stage.group(group);
      if (all.isEmpty()) {
         return;
      }
      int bit = 1 << group;
      if ((this.called & bit) == 0) {
         if (!this.stage.near(area.x(), area.z(), reach) && all.stream().allMatch(FloorMob::asleep)) {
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

   /** The next free place in an area, counting from {@code k}: never on a road, never against something. */
   double[] spot(GateC4Place.Area a, int[] k, double from, int wide) {
      for (int tries = 0; tries < 300; tries++) {
         int n = k[0]++;
         double q = n * 2.39996, r = a.r() * (from + (n * 0.137) % (0.95 - from)), x = a.x() + Math.cos(q) * r, z = a.z() + Math.sin(q) * r;
         if (this.place.on(x, z, 0.8 + wide * 0.4) < 0 && this.taken.stream().noneMatch(o -> Math.hypot(o[0] - x, o[1] - z) < 2 + wide * 0.6) && GateC4Place.clear(this.stage, x, z, wide, wide + 2)) {
            this.taken.add(new double[] {x, z});
            if (this.taken.size() > 8) {
               this.taken.remove(0);
            }
            return new double[] {x, z};
         }
      }
      return new double[] {a.x(), a.z()};
   }

   /** A place for one who comes for the bell wagon: 14 to 21 blocks from it, so that there is time to meet them, on the flat grass. */
   double[] away(int[] k, int wide) {
      GateC4Place.Area ring = new GateC4Place.Area(this.place.first.x(), this.place.first.z(), 22);
      for (int tries = 0; tries < 40; tries++) {
         double[] at = this.spot(ring, k, 0.66, wide);
         if (GateC4Place.far(at[0], at[1]) < GateC4Place.FLAT - 2 && Math.hypot(at[0] - ring.x(), at[1] - ring.z()) > 13) {
            return at;
         }
      }
      return this.spot(this.place.first, k, 0.55, wide);
   }

   // ---------------------------------------------------------------- lightning

   /** Lightning falls here now: only what is seen and heard. */
   void bolt(double wx, double wy, double wz) {
      this.stage.prop("bolt", this.stage.x(wx), this.stage.y(wy), this.stage.z(wz), this.stage.level.random.nextInt(360), 0).passing(9);
      Fx.shards(this.stage.level, wx, wy + 0.5, wz, 26, 0.5, 0.45, SPARK);
      this.stage.level.sendParticles(ParticleTypes.ELECTRIC_SPARK, wx, wy + 0.3, wz, 30, 0.9, 0.2, 0.9, 0.3);
      this.stage.level.playSound(null, wx, wy, wz, SoundEvents.LIGHTNING_BOLT_IMPACT, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.9F);
      this.stage.level.playSound(null, wx, wy, wz, SoundEvents.LIGHTNING_BOLT_THUNDER, net.minecraft.sounds.SoundSource.HOSTILE, 0.7F, 1.4F);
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
      this.watch();
      this.herd();
      if (this.stage.won) {
         return;
      }
      boolean lord = this.stage.lord() != null;
      if (!lord) {
         this.byItself();
      }
      for (int i = 0; i < this.bells.length; i++) {
         if (this.bells[i] != null && this.bells[i].state() == 1 && this.stage.age >= this.silent[i]) {
            this.bells[i].state(0);
            this.stage.sound(SoundEvents.BELL_BLOCK, this.place.bells[i][0], 3, this.place.bells[i][1], 0.6F, 1.6F);
         }
      }
   }
}
