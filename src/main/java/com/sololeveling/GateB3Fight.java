package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** What is going on at one Mirror Lake: who has made a ring on it and where, which rocks still stand, whose turn it is. */
final class GateB3Fight {
   /** Warnings are vermilion with a white line: there is no other strong colour here. */
   static final int WARN = 0xFF4A2E, WHITE = 0xFFFFFF, FOAM = 0xE8FBF2, PALE = 0xBFE6D8, DARK = 0x376163;
   /** Below this height above the water a hunter can be reached from under it. */
   static final double REACH = 0.45;
   private static final Map<GateStage, GateB3Fight> ALL = new WeakHashMap<>();

   /** The last ring a hunter made. */
   private static final class Step {
      double x, z, px, pz, vx, vz;
      int at = -1000, shown;
      boolean up;
   }

   final GateStage stage;
   final GateB3Place place;
   final boolean[] rocks = new boolean[GateB3Place.ROCKS.length];
   private final Map<UUID, Step> steps = new HashMap<>();
   FloorProp lamp;
   GateB3Below below;
   private int called, lastBlow = -100, lastDeep = -100, rockAt;

   GateB3Fight(GateStage stage) {
      this.stage = stage;
      this.place = GateB3Place.of(stage.arrangement);
      java.util.Arrays.fill(this.rocks, true);
      ALL.put(stage, this);
   }

   static GateB3Fight of(FloorStage stage) {
      return stage instanceof GateStage gate ? ALL.get(gate) : null;
   }

   static void forget(GateStage stage) {
      ALL.remove(stage);
   }

   static float yaw(double dx, double dz) {
      return (float)Math.toDegrees(Math.atan2(-dx, dz));
   }

   // ---------------------------------------------------------------- rings on the water

   /** Low enough over open water to be reached from under it. */
   boolean wet(ServerPlayer hunter) {
      return this.stage.y(hunter.getY()) < REACH && this.water(this.stage.x(hunter.getX()), this.stage.z(hunter.getZ()));
   }

   boolean water(double x, double z) {
      BlockState at = this.stage.level.getBlockState(this.stage.middle.offset((int)Math.floor(x + 0.5), GateB3Place.WATER, (int)Math.floor(z + 0.5)));
      return at.is(Blocks.BARRIER);
   }

   private void listen() {
      for (ServerPlayer one : this.stage.hunters()) {
         Step s = this.steps.computeIfAbsent(one.getUUID(), k -> new Step());
         double x = this.stage.x(one.getX()), z = this.stage.z(one.getZ()), dx = x - s.px, dz = z - s.pz, d = Math.hypot(dx, dz);
         s.px = x;
         s.pz = z;
         if (d > 6) {
            continue;
         }
         s.vx = s.vx * 0.7 + dx * 0.3;
         s.vz = s.vz * 0.7 + dz * 0.3;
         boolean wet = this.wet(one), landed = s.up && one.onGround();
         s.up = !one.onGround();
         // who steals along with bent knees makes no ring
         if (!wet || !one.onGround() || d < 0.09 && !landed) {
            continue;
         }
         s.at = this.stage.age;
         s.x = x;
         s.z = z;
         if (landed || this.stage.age - s.shown >= 7) {
            s.shown = this.stage.age;
            this.ring(one.getX(), one.getZ(), landed ? 1.3 : 0.7, FOAM);
            this.stage.level.playSound(null, one.getX(), one.getY(), one.getZ(), landed ? SoundEvents.PLAYER_SPLASH : SoundEvents.GENERIC_SWIM, SoundSource.PLAYERS, landed ? 0.25F : 0.12F, 1.5F);
         }
      }
   }

   /** Whom the one below hears from there: the nearest who made a ring just now. */
   ServerPlayer heard(double wx, double wz, double reach) {
      ServerPlayer best = null;
      double far = reach;
      for (ServerPlayer one : this.stage.hunters()) {
         Step s = this.steps.get(one.getUUID());
         if (s == null || this.stage.age - s.at > 12 || !this.wet(one)) {
            continue;
         }
         double d = Math.hypot(one.getX() - wx, one.getZ() - wz);
         if (d < far) {
            far = d;
            best = one;
         }
      }
      return best;
   }

   /** Where the newest ring is, in the world, or null when the lake has been still for this many ticks. */
   Vec3 lastRing(int ticks) {
      Step best = null;
      for (Step s : this.steps.values()) {
         if (this.stage.age - s.at < ticks && (best == null || s.at > best.at)) {
            best = s;
         }
      }
      return best == null ? null : this.stage.world(best.x, 0, best.z);
   }

   /** Where this hunter will be in so many ticks if they go on as they do, and still on the lake. */
   Vec3 going(ServerPlayer hunter, int ticks) {
      Step s = this.steps.get(hunter.getUUID());
      double x = this.stage.x(hunter.getX()), z = this.stage.z(hunter.getZ());
      if (s != null) {
         for (double k = 1; k > 0; k -= 0.25) {
            if (this.water(x + s.vx * ticks * k, z + s.vz * ticks * k)) {
               return this.stage.world(x + s.vx * ticks * k, 0, z + s.vz * ticks * k);
            }
         }
      }
      return this.stage.world(x, 0, z);
   }

   /** A ring on the water, seen by all. */
   void ring(double wx, double wz, double r, int colour) {
      double y = this.stage.middle.getY() + 0.06;
      int n = (int)(8 + r * 7);
      for (int i = 0; i < n; i++) {
         double a = Math.PI * 2 * i / n;
         this.stage.level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), 0.7F), wx + Math.cos(a) * r, y, wz + Math.sin(a) * r, 1, 0, 0, 0, 0);
      }
      this.stage.level.sendParticles(ParticleTypes.SPLASH, wx, y, wz, 3, r * 0.3, 0, r * 0.3, 0.05);
   }

   /** Something comes up through the water here. */
   void splash(double wx, double wz, float size) {
      this.stage.prop("splash", this.stage.x(wx), 0, this.stage.z(wz), 0, 0).size(size).passing(18);
      this.stage.level.sendParticles(ParticleTypes.SPLASH, wx, this.stage.middle.getY() + 0.3, wz, (int)(40 * size), 0.5 * size, 0.2, 0.5 * size, 0.3);
      this.stage.level.sendParticles(ParticleTypes.FALLING_WATER, wx, this.stage.middle.getY() + 1.4 * size, wz, (int)(20 * size), 0.5 * size, 0.6 * size, 0.5 * size, 0);
      this.stage.level.playSound(null, wx, this.stage.middle.getY(), wz, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.HOSTILE, 0.8F * size, 0.8F);
   }

   // ---------------------------------------------------------------- the rocks

   /** Goes down under a blow at this place (in the world). */
   void crush(double wx, double wz, double r) {
      for (int i = 0; i < this.rocks.length; i++) {
         if (this.rocks[i] && Math.hypot(GateB3Place.ROCKS[i][0] - this.stage.x(wx), GateB3Place.ROCKS[i][1] - this.stage.z(wz)) < r) {
            this.sink(i);
         }
      }
   }

   private void sink(int i) {
      if (!this.rocks[i]) {
         return;
      }
      this.rocks[i] = false;
      GateB3Place.sink(this.stage, i);
      Vec3 at = this.stage.world(GateB3Place.ROCKS[i][0], 0, GateB3Place.ROCKS[i][1]);
      this.stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SMOOTH_STONE.defaultBlockState()), at.x, at.y + 0.4, at.z, 60, 1.2, 0.2, 1.2, 0.1);
      this.splash(at.x, at.z, 1.8F);
      this.stage.sound(SoundEvents.STONE_BREAK, GateB3Place.ROCKS[i][0], 0, GateB3Place.ROCKS[i][1], 2.0F, 0.5F);
   }

   /** From the second phase they go by themselves, but two are left. */
   private void rocks() {
      if (!(this.stage.lord() instanceof GateB3Heron he) || !he.isAlive() || he.phase() < 2 || this.stage.clear == GateRoll.Clear.HOLD) {
         return;
      }
      if (this.rockAt == 0) {
         this.rockAt = this.stage.age + 300;
      }
      int left = 0;
      for (boolean one : this.rocks) {
         left += one ? 1 : 0;
      }
      if (left <= 2 || this.stage.age < this.rockAt) {
         return;
      }
      this.rockAt = this.stage.age + 500;
      int k = this.stage.level.random.nextInt(this.rocks.length);
      while (!this.rocks[k]) {
         k = (k + 1) % this.rocks.length;
      }
      int rock = k;
      Vec3 at = this.stage.world(GateB3Place.ROCKS[k][0], 0, GateB3Place.ROCKS[k][1]);
      for (int t = 0; t < 60; t += 6) {
         int now = t;
         this.stage.after(t, () -> {
            if (this.rocks[rock]) {
               FloorMob.circle(this.stage.level, at.x, at.y + 0.6, at.z, 2.7, WARN, 22);
               if (now % 12 == 0) {
                  this.stage.sound(SoundEvents.GRINDSTONE_USE, GateB3Place.ROCKS[rock][0], 0, GateB3Place.ROCKS[rock][1], 1.0F, 0.5F);
               }
            }
         });
      }
      this.stage.after(60, () -> this.sink(rock));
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

   /** The Twins take turns: what the one below begins and what the one above begins are never one second apart. */
   boolean pair(boolean deep) {
      if (deep ? this.stage.age - this.lastBlow < 22 : this.stage.age - this.lastDeep < 22) {
         return false;
      }
      if (deep) {
         this.lastDeep = this.stage.age;
      } else {
         this.lastBlow = this.stage.age;
      }
      return true;
   }

   /** A group is called when hunters come to it, and wakes as fast as there may be more awake. */
   void call(int group, GateB3Place.Area area, double reach) {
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

   /** The next free place in an area, counting from {@code k}. */
   double[] spot(GateB3Place.Area a, int[] k, double from) {
      for (int tries = 0; tries < 200; tries++, k[0]++) {
         double q = k[0] * 2.39996, r = a.r() * (from + (k[0] * 0.137) % (0.88 - from)), x = a.x() + Math.cos(q) * r, z = a.z() + Math.sin(q) * r;
         if (this.free(x, z)) {
            k[0]++;
            return new double[] {x, 0, z};
         }
      }
      return new double[] {a.x(), 0, a.z() + 3};
   }

   private final List<double[]> taken = new ArrayList<>();

   private boolean free(double x, double z) {
      if (!this.water(x, z) || this.taken.stream().anyMatch(o -> Math.hypot(o[0] - x, o[1] - z) < 2)) {
         return false;
      }
      for (double[] b : this.place.beds) {
         if (Math.hypot(b[0] - x, b[1] - z) < 2.2) {
            return false;
         }
      }
      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            for (int up = 0; up < 5; up++) {
               BlockPos at = this.stage.middle.offset((int)Math.round(x) + dx, up, (int)Math.round(z) + dz);
               if (!this.stage.level.getBlockState(at).getCollisionShape(this.stage.level, at).isEmpty()) {
                  return false;
               }
            }
         }
      }
      this.taken.add(new double[] {x, z});
      if (this.taken.size() > 24) {
         this.taken.remove(0);
      }
      return true;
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
            dust(level, from.x + dx * t - dz * half * side, from.y + 0.15, from.z + dz * t + dx * half * side, side == 0 ? WHITE : WARN, side == 0 ? 0.8F : 1.4F);
         }
      }
   }

   /** The edges of a cone before a creature, and a white arc across its end. */
   static void cone(ServerLevel level, Vec3 from, double yaw, double length, double wide) {
      for (int side = -1; side <= 1; side += 2) {
         double a = Math.toRadians(yaw + side * wide / 2);
         for (double t = 0.8; t <= length; t += 0.8) {
            dust(level, from.x - Math.sin(a) * t, from.y + 0.15, from.z + Math.cos(a) * t, WARN, 1.4F);
         }
      }
      int parts = (int)(Math.toRadians(wide) * length / 0.8);
      for (int i = 0; i <= parts; i++) {
         double a = Math.toRadians(yaw - wide / 2 + wide * i / parts);
         dust(level, from.x - Math.sin(a) * length, from.y + 0.15, from.z + Math.cos(a) * length, WHITE, 1.0F);
      }
   }

   void tick() {
      if (!this.stage.won) {
         this.listen();
         if (this.stage.age % 10 == 0) {
            this.rocks();
         }
      }
   }
}
