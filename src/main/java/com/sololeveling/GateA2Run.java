package com.sololeveling;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PinkPetalsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** One party's time in the Held Blossom: the petals that hang and are caught, who wakes when, what has been cut away, and how it ends. */
final class GateA2Run {
   /** No neighbour is told and nothing is dropped: whole isles change at once. */
   private static final int QUIET = 2 | 16 | 32;
   private static final int[] SIDE_ISLE = {GateA2Garden.D, GateA2Garden.E};

   /** A cloud of petals that hangs; struck, it sinks. */
   static final class Drift {
      static final int HANGS = 0, SINKS = 1, LIFTED = 2, GONE = 3, LANDS = 4;
      final double x, y, z;
      FloorProp prop;
      int state = HANGS, t;

      Drift(double x, double y, double z) {
         this.x = x;
         this.y = y;
         this.z = z;
      }
   }

   /** Whoever may not let petals land. */
   interface Keeper {
      /** A drift near it has begun to sink. */
      void called(Drift drift);

      /** Its hands are under this drift. */
      boolean holds(Drift drift);
   }

   /** Blocks that change a few at a time. {@code kinds} says what each becomes, -1 to leave it. */
   private static final class Job {
      int wait;
      final int rate;
      final List<int[]> cells;
      final ToIntFunction<int[]> kinds;
      final Runnable then;
      int at;

      Job(int wait, int rate, List<int[]> cells, ToIntFunction<int[]> kinds, Runnable then) {
         this.wait = wait;
         this.rate = Math.max(1, rate);
         this.cells = cells;
         this.kinds = kinds;
         this.then = then;
      }
   }

   /** Something laid for a while: a bough, a fence. */
   private record Laid(BlockPos at, BlockState state, long until, Object by) {
   }

   final GateStage stage;
   final GateA2Garden garden;
   final List<Drift> drifts = new ArrayList<>();
   final List<FloorMob> mobs = new ArrayList<>();
   /** Where Grafters stood: a watered one comes back. The state of each is its group. */
   final List<FloorProp> shoots = new ArrayList<>();
   private final ArrayDeque<Job> jobs = new ArrayDeque<>();
   private final List<Laid> laid = new ArrayList<>();
   private final Set<Integer> woken = new HashSet<>();
   private final Map<Integer, GateA2Garden.Road> gates = new HashMap<>();
   private final FloorProp[] pieces = new FloorProp[3];
   private FloorProp hall, petals, roads, statue, sapling, landed;
   /** The pieces that are gone, a bit for each. */
   int cuts;
   private boolean shut, guest;
   private int quiet, roadState, waveSleeps;
   /** Where he knelt, in the stage's own counting. */
   private double kneltX, kneltZ;
   /** The game's time when it last lived: long ago means that it is over. */
   long ticked;

   GateA2Run(GateStage stage) {
      this.stage = stage;
      this.garden = GateA2Garden.get(stage.arrangement);
      this.ticked = stage.level.getGameTime();
      for (int i = 0; i < this.garden.roads.size(); i++) {
         GateA2Garden.Road road = this.garden.roads.get(i);
         if (road.to == GateA2Garden.F) {
            this.gates.put(i, road);
         }
      }
   }

   private boolean twist(GateRoll.Twist twist) {
      return this.stage.twist == twist;
   }

   String drawn(String shape) {
      return shape.equals("petals") ? this.stage.red ? "petalsred" : "petals" : this.stage.red ? "driftred" : this.twist(GateRoll.Twist.DARKNESS) ? "driftglow" : "drift";
   }

   int petal() {
      return this.stage.red ? 0xC81C38 : GateA2.PETAL;
   }

   // ---------------------------------------------------------------- the ground, as it now is

   private BlockPos at(int x, int y, int z) {
      return this.stage.middle.offset(x, y, z);
   }

   boolean cut(double x, double z) {
      int piece = GateA2Garden.piece(x, GateA2Garden.TOP, z);
      return piece >= 0 && (this.cuts & 1 << piece) != 0;
   }

   boolean road(int x, int y, int z) {
      if (this.garden.onRoad(x, y, z)) {
         return true;
      }
      if (y == 11) {
         for (int piece = 0; piece < 2; piece++) {
            if ((this.cuts & 1 << piece) != 0 && GateA2Garden.bridge(piece).stream().anyMatch(c -> c[0] == x && c[1] == z)) {
               return true;
            }
         }
      }
      return false;
   }

   /** Ground of an isle that is still there: no road, no step. In the stage's own counting. */
   boolean safe(double x, double y, double z) {
      int bx = (int)Math.round(x), by = (int)Math.round(y), bz = (int)Math.round(z);
      return this.garden.floor(bx, by, bz) && !this.road(bx, by - 1, bz) && !this.road(bx, by, bz) && !(by >= 8 && this.cut(x, z)) && !this.stage.level.getBlockState(this.at(bx, by - 1, bz)).isAir();
   }

   /** There is ground under this place within a step up or down: how high its feet would be, or -99. Counted as the stage does. */
   double ground(double x, double y, double z) {
      if (y > 7 && this.cut(x, z) && !this.road((int)Math.round(x), 11, (int)Math.round(z))) {
         return -99;
      }
      int bx = (int)Math.round(x), bz = (int)Math.round(z);
      for (int by = (int)Math.round(y) + 2; by >= (int)Math.round(y) - 3; by--) {
         BlockPos pos = this.at(bx, by - 1, bz);
         var shape = this.stage.level.getBlockState(pos).getCollisionShape(this.stage.level, pos);
         if (!shape.isEmpty() && this.stage.level.getBlockState(pos.above()).getCollisionShape(this.stage.level, pos.above()).isEmpty()) {
            return by - 1 + shape.max(Direction.Axis.Y);
         }
      }
      return -99;
   }

   /** The isle this place is on, or -1. */
   int isle(double x, double z) {
      for (int i = 0; i < GateA2Garden.ISLES.length; i++) {
         double[] isle = GateA2Garden.ISLES[i];
         if (Math.hypot(x - isle[0], z - isle[1]) <= isle[2] + 1) {
            return i;
         }
      }
      return -1;
   }

   private static double top(int isle) {
      return GateA2Garden.ISLES[isle][3];
   }

   // ---------------------------------------------------------------- blocks that change

   private void job(int wait, int rate, List<int[]> cells, ToIntFunction<int[]> kinds, Runnable then) {
      this.jobs.add(new Job(wait, rate, cells, kinds, then));
   }

   private void work() {
      for (Job job : List.copyOf(this.jobs)) {
         if (job.wait-- > 0) {
            continue;
         }
         for (int n = 0; n < job.rate && job.at < job.cells.size(); n++) {
            int[] c = job.cells.get(job.at++);
            int kind = job.kinds.applyAsInt(c);
            if (kind >= 0) {
               BlockPos pos = this.at(c[0], c[1], c[2]);
               if (GateA2Garden.solid(kind) && this.stood(pos)) {
                  continue;
               }
               this.stage.level.setBlock(pos, GateA2.state(kind), QUIET);
            }
         }
         if (job.at >= job.cells.size()) {
            this.jobs.remove(job);
            if (job.then != null) {
               job.then.run();
            }
         }
      }
      long now = this.stage.level.getGameTime();
      for (Laid one : List.copyOf(this.laid)) {
         if (now >= one.until || one.by instanceof Mob mob && !mob.isAlive()) {
            this.lift(one);
         }
      }
   }

   private boolean stood(BlockPos pos) {
      AABB box = new AABB(pos);
      return this.stage.watchers().stream().anyMatch(p -> p.getBoundingBox().intersects(box));
   }

   private void lift(Laid one) {
      this.laid.remove(one);
      if (this.stage.level.getBlockState(one.at).is(one.state.getBlock())) {
         this.stage.level.setBlock(one.at, Blocks.AIR.defaultBlockState(), QUIET);
         this.stage.level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, one.state), one.at.getX() + 0.5, one.at.getY() + 0.5, one.at.getZ() + 0.5, 5, 0.3, 0.3, 0.3, 0.02);
      }
   }

   /** Lays a block in free air for a while. World places. */
   boolean lay(BlockPos pos, BlockState state, int ticks, Object by) {
      if (!this.stage.level.getBlockState(pos).isAir() || !this.stage.level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new AABB(pos)).isEmpty()) {
         return false;
      }
      this.stage.level.setBlock(pos, state, QUIET);
      this.laid.add(new Laid(pos, state, this.stage.level.getGameTime() + ticks, by));
      return true;
   }

   /** A bough that lies between these two places, both in the world: it is cover, and it is gone. */
   boolean cover(Vec3 from, Vec3 to) {
      Vec3 way = to.subtract(from);
      double far = way.length();
      for (Laid one : this.laid) {
         if (one.by instanceof String) {
            Vec3 at = Vec3.atCenterOf(one.at).subtract(from);
            double along = at.dot(way) / Math.max(0.01, far);
            // it has to lie close before them, not somewhere on the lawn
            if (along > far - 5 && along < far && at.subtract(way.scale(along / far)).horizontalDistance() < 1.0) {
               for (Laid other : List.copyOf(this.laid)) {
                  if (other.by.equals(one.by)) {
                     this.lift(other);
                  }
               }
               return true;
            }
         }
      }
      return false;
   }

   /** What hunters have built higher than a man where he swings his blades. */
   void trim(double worldX, double worldZ, double reach) {
      int cx = (int)Math.round(this.stage.x(worldX)), cz = (int)Math.round(this.stage.z(worldZ)), r = (int)Math.ceil(reach);
      for (int x = cx - r; x <= cx + r; x++) {
         for (int z = cz - r; z <= cz + r; z++) {
            for (int y = 14; y <= 20; y++) {
               if (Math.hypot(x - cx, z - cz) <= reach && this.garden.kind(x, y, z) == GateA2Garden.AIR) {
                  BlockPos pos = this.at(x, y, z);
                  if (!this.stage.level.getBlockState(pos).isAir()) {
                     this.stage.level.destroyBlock(pos, false);
                  }
               }
            }
         }
      }
   }

   /** He is a gardener: he puts back turf and paving that is missing. */
   private void mend() {
      int put = 0;
      for (int y = 9; y <= 11; y++) {
         for (int z = -50; z <= -5; z++) {
            for (int x = -GateA2Garden.SIDE; x <= GateA2Garden.SIDE; x++) {
               int kind = this.garden.kind(x, y, z);
               if (!GateA2Garden.whole(kind) || this.cut(x, z)) {
                  continue;
               }
               BlockPos pos = this.at(x, y, z);
               if (this.stage.level.getBlockState(pos).isAir() && !this.stood(pos)) {
                  this.stage.level.setBlock(pos, GateA2.state(kind), QUIET);
                  if (++put >= 40) {
                     return;
                  }
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- creatures

   <T extends FloorMob> T add(int group, EntityType<T> type, double x, double y, double z, float yaw) {
      T mob = this.stage.add(group, type, x, y, z, yaw);
      if (mob != null) {
         this.mobs.add(mob);
      }
      return mob;
   }

   private void add(int group, EntityType<? extends FloorMob> type, int count, double[][] places, float yaw) {
      for (int i = 0; i < count; i++) {
         double[] p = places[i % places.length];
         int round = i / places.length;
         double x = p[0] + (round % 2 == 0 ? round : -round) * 1.4, z = p[2] + round * 0.8;
         this.add(group, type, x, p[1], z, yaw);
      }
   }

   /** The creatures of an isle for a purge or a hunt: how many Grafters, Koi and Ewers; the elite is put down for itself. */
   private void isle(int group, int isle, int grafters, int koi, int ewers) {
      double[][] stand = switch (isle) {
         case GateA2Garden.B -> new double[][] {{-38, 2, 46}, {-48, 2, 42}, {-44, 2, 32}, {-34, 2, 37}};
         case GateA2Garden.C -> new double[][] {{44, 2, 40}, {38, 2, 38}, {44, 2, 30}, {54, 2, 30}};
         case GateA2Garden.G -> new double[][] {{-6, 4, 22}, {6, 4, 19}, {2, 4, 30}};
         case GateA2Garden.D -> new double[][] {{-54, 9, -4}, {-53, 9, 1}, {-52, 9, -12}};
         default -> new double[][] {{56, 9, -8}, {62, 9, -4}, {54, 9, -14}};
      };
      double[][] water = switch (isle) {
         case GateA2Garden.G -> new double[][] {{0, 4, 14}, {4, 4, 13}};
         case GateA2Garden.D -> new double[][] {{-62, 9, -16}, {-60, 9, -14}};
         default -> new double[][] {{64, 9, -20}, {66, 9, -12}};
      };
      double[] m = GateA2Garden.ISLES[isle];
      this.add(group, GateA2Mobs.GRAFTER.get(), this.stage.count(grafters), stand, 0);
      this.add(group, GateA2Mobs.EWER.get(), ewers == 0 ? 0 : this.stage.count(ewers), water, 0);
      this.add(group, GateA2Mobs.KOI.get(), this.stage.count(koi), new double[][] {{m[0] - 4, m[3] + 5, m[1]}, {m[0] + 4, m[3] + 5.6, m[1] - 2}, {m[0], m[3] + 6.2, m[1] + 4}}, 90);
   }

   private void espaliers(int group, int isle) {
      for (int i = 0; i < this.stage.elites(1); i++) {
         if (isle == GateA2Garden.E) {
            this.add(group, GateA2Mobs.ESPALIER.get(), i == 0 ? 68.4 : 60, 9, i == 0 ? -14.5 : -21, 90);
         } else {
            this.add(group, GateA2Mobs.ESPALIER.get(), -68.2, 9, i == 0 ? 0 : 5, -90);
         }
      }
   }

   private void topiaries(int group, int isle, int count) {
      for (int i = 0; i < count; i++) {
         if (isle == GateA2Garden.D) {
            this.add(group, GateA2Mobs.TOPIARY.get(), i == 0 ? -62 : -61, 9, i == 0 ? -10 : -5, -60);
         } else {
            this.add(group, GateA2Mobs.TOPIARY.get(), i == 0 ? 62 : 58, 9, i == 0 ? -16 : -10, 40);
         }
      }
   }

   private int side() {
      return SIDE_ISLE[this.stage.arrangement];
   }

   private int third() {
      return this.stage.arrangement == 0 ? GateA2Garden.E : GateA2Garden.D;
   }

   // ---------------------------------------------------------------- it begins

   void begin() {
      GateStage s = this.stage;
      this.hall = s.prop("hall", 0, 0, 0, 0, 0);
      this.petals = s.prop(this.drawn("petals"), 0, 0, 0, 0, 0);
      this.roads = s.prop("roads" + s.arrangement, 0, 0, 0, 0, 0);
      if (this.twist(GateRoll.Twist.TIME_LIMIT)) {
         s.mood(GateA2.SINKING);
      }
      // drifts: two on every isle with creatures, three on the lawn, all on ground that is never cut
      double[][] places = {{0, 4, 32}, {-5, 4, 17}, {-10, 12, -22}, {10, 12, -26}, {0, 12, -42}, {-52, 9, -7}, {-59, 9, -2}, {55, 9, -11}, {60, 9, -8}, s.arrangement == 0 ? new double[] {-36, 2, 48} : new double[] {41, 2, 42},
         s.arrangement == 0 ? new double[] {-45, 2, 37} : new double[] {45, 2, 32}};
      for (double[] p : places) {
         double y = this.ground(p[0], p[1], p[2]);
         Drift drift = new Drift(p[0], y == -99 ? p[1] : y, p[2]);
         drift.prop = s.prop(this.drawn("drift"), drift.x, drift.y + 1.3, drift.z, (float)(Sculpt.hash((int)p[0], 3, (int)p[2]) * 360), Drift.HANGS, 3.4F, 3.0F, (prop, hunter) -> this.struck(drift));
         this.drifts.add(drift);
      }
      // the one that has landed
      boolean west = s.arrangement == 0;
      this.landed = s.prop("landed", west ? -71 : 70, 9.02, west ? -11 : -6, west ? 70 : 20, 0, 1.2F, 0.8F, (prop, hunter) -> this.found(hunter));
      if (s.clear == GateRoll.Clear.HOLD) {
         BlockPos a = s.gate.anchor(s.arrangement);
         this.sapling = s.prop("sapling", a.getX(), a.getY(), a.getZ(), 0, 10);
         this.road(1, 0);
         return;
      }
      int first = s.arrangement == 0 ? GateA2Garden.B : GateA2Garden.C, third = this.third(), side = this.side();
      boolean purge = s.clear == GateRoll.Clear.PURGE;
      this.isle(1, first, purge ? 4 : 2, purge ? 2 : 1, 0);
      this.isle(2, GateA2Garden.G, purge ? 3 : 1, purge ? 2 : 1, 1);
      this.isle(3, third, purge ? 2 : 1, purge ? 2 : 1, 1);
      this.espaliers(3, third);
      this.isle(4, side, purge ? 2 : 1, purge ? 2 : 1, purge ? 1 : 0);
      if (!s.red) {
         this.topiaries(4, side, s.elites(1));
      }
      if (purge) {
         this.shut = true;
         for (GateA2Garden.Road road : this.gates.values()) {
            this.job(0, 400, last(road), c -> GateA2Garden.AIR, null);
         }
         this.statue = s.prop("orrin", 6, 12, -46, 160, 0);
         this.statue.size(1.7F);
      } else {
         this.road(1, 0);
      }
   }

   private static List<int[]> last(GateA2Garden.Road road) {
      List<int[]> all = new ArrayList<>();
      for (int[] c : road.cells) {
         if (c[4] >= road.rows - GateA2Garden.LAST) {
            all.add(c);
         }
      }
      return all;
   }

   /** Bit 0: the way to the Held Isle; 1 and 2: the roads that grow after a cut. The art is told which has just come. */
   private void road(int bits, int fresh) {
      this.roadState |= bits;
      this.roads.state(this.roadState | fresh << 4);
   }

   /** The way opens: petals come from all sides and lie down as a road. */
   void open() {
      if (!this.shut) {
         return;
      }
      this.shut = false;
      this.road(1, 1);
      float[] notes = {0.53F, 0.6F, 0.67F, 0.8F, 0.9F, 1.06F, 1.2F};
      for (GateA2Garden.Road road : this.gates.values()) {
         List<int[]> cells = last(road);
         cells.sort(java.util.Comparator.comparingInt(c -> c[4]));
         this.job(6, Math.max(1, cells.size() / 54), cells, c -> c[3], null);
         int[] mid = cells.get(cells.size() / 2);
         for (int i = 0; i < notes.length; i++) {
            float pitch = notes[i];
            this.stage.after(6 + i * 8, () -> {
               this.stage.sound(SoundEvents.NOTE_BLOCK_HARP.value(), mid[0], mid[1], mid[2], 5.0F, pitch);
               this.stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, mid[0], mid[1], mid[2], 4.0F, pitch);
            });
         }
      }
   }

   /** The hidden thing: the only petal that has ever come down. */
   private void found(ServerPlayer hunter) {
      if (this.landed == null || this.landed.isRemoved()) {
         return;
      }
      Vec3 at = this.landed.position();
      this.landed.discard();
      Fx.motes(this.stage.level, at.x, at.y + 0.2, at.z, 40, 0.35, 0.06, 0xFFD890);
      this.petals.state(1);
      this.quiet = 120;
      for (ServerPlayer player : this.stage.everyone()) {
         player.playNotifySound(SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.AMBIENT, 1.0F, 0.5F);
      }
      this.stage.find(hunter);
   }

   // ---------------------------------------------------------------- nothing may land

   private void struck(Drift drift) {
      if (drift.state != Drift.HANGS || this.stage.won) {
         return;
      }
      this.set(drift, Drift.SINKS);
      this.stage.sound(SoundEvents.CHERRY_LEAVES_BREAK, drift.x, drift.y + 2, drift.z, 1.4F, 0.8F);
      Vec3 at = this.stage.world(drift.x, drift.y, drift.z);
      for (FloorMob mob : this.mobs) {
         if (mob.isAlive() && !mob.asleep() && mob instanceof Keeper keeper && mob.position().distanceTo(at) < (mob instanceof GateA2Orrin ? 45 : 9)) {
            keeper.called(drift);
         }
      }
   }

   private void set(Drift drift, int state) {
      drift.state = state;
      drift.t = 0;
      drift.prop.state(state);
   }

   private void drift(Drift drift) {
      drift.t++;
      Vec3 at = this.stage.world(drift.x, drift.y, drift.z);
      switch (drift.state) {
         case Drift.SINKS -> {
            if (drift.t % 6 == 1) {
               FloorMob.circle(this.stage.level, at.x, at.y + 0.15, at.z, 1.7, GateA2.ORANGE, 16);
            }
            if (drift.t % 10 == 0 && drift.t <= 60) {
               this.stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, drift.x, drift.y + 1, drift.z, 1.5F, 0.8F + 0.8F * drift.t / 60.0F);
            }
            if (drift.t >= 40) {
               boolean coming = false;
               for (FloorMob mob : this.mobs) {
                  if (mob.isAlive() && mob instanceof Keeper keeper) {
                     if (keeper.holds(drift)) {
                        if (drift.t >= 60) {
                           this.set(drift, Drift.LIFTED);
                           this.stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, drift.x, drift.y + 1, drift.z, 1.5F, 1.3F);
                           return;
                        }
                     } else if (mob instanceof GateA2Orrin orrin && orrin.comes(drift)) {
                        coming = true;
                     }
                  }
               }
               // for him it waits a moment longer
               if (drift.t >= (coming ? 120 : 60)) {
                  Fx.shards(this.stage.level, at.x, at.y + 0.5, at.z, 40, 1.2, 0.12, this.petal());
                  this.stage.sound(SoundEvents.CHERRY_LEAVES_BREAK, drift.x, drift.y, drift.z, 2.0F, 0.6F);
                  this.set(drift, Drift.GONE);
               }
            }
         }
         case Drift.LIFTED -> {
            if (drift.t >= 500) {
               this.set(drift, Drift.HANGS);
            }
         }
         case Drift.GONE -> {
            if (drift.t >= 800) {
               this.set(drift, Drift.HANGS);
            }
         }
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- every tick

   void tick() {
      GateStage s = this.stage;
      this.ticked = s.level.getGameTime();
      this.work();
      if (this.hall == null || s.won) {
         return;
      }
      this.mobs.removeIf(mob -> mob.isRemoved());
      this.shoots.removeIf(FloorProp::isRemoved);
      for (Drift drift : this.drifts) {
         this.drift(drift);
      }
      if (s.age % 90 == 20) {
         for (ServerPlayer player : s.watchers()) {
            player.playNotifySound(SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.AMBIENT, 0.15F, 1.6F);
         }
      }
      if (s.age % 40 == 7) {
         // dust in the low sun, never a petal
         for (ServerPlayer player : s.everyone()) {
            Fx.motes(s.level, player.getX(), player.getY() + 2, player.getZ(), 4, 6, 0.005, 0xFFC8A0);
         }
      }
      if (this.quiet > 0) {
         this.quiet--;
      } else if (this.statue != null && s.age % 80 == 40) {
         this.statue.state(1);
         s.after(12, this::snip);
      }
      if (s.age % 10 == 0) {
         this.waking();
      }
      if (this.sapling != null && s.age % 20 == 0) {
         int left = Math.clamp(s.anchor() / 10, 0, 10);
         if (left != this.sapling.state()) {
            this.sapling.state(left);
         }
      }
      if (s.lord() instanceof GateA2Orrin orrin && orrin.isAlive()) {
         if (s.age % 200 == 0 && orrin.phase() < 4) {
            this.mend();
         }
         Vec3 at = orrin.position();
         this.kneltX = s.x(at.x);
         this.kneltZ = s.z(at.z);
      }
   }

   void snip() {
      if (this.stage.won) {
         return;
      }
      this.stage.sound(SoundEvents.SHEEP_SHEAR, 6, 16, -46, 7.0F, 0.7F);
      this.stage.sound(SoundEvents.ANVIL_LAND, 6, 16, -46, 0.9F, 1.9F);
   }

   private void waking() {
      GateStage s = this.stage;
      if (s.clear == GateRoll.Clear.HOLD) {
         if (this.waveSleeps > 0 && --this.waveSleeps == 0 || s.near(s.gate.anchor(s.arrangement).getX(), s.gate.anchor(s.arrangement).getZ(), 20)) {
            s.wake(101);
            this.waveSleeps = 0;
         }
         return;
      }
      int side = this.side();
      double[] far = GateA2Garden.ISLES[side];
      if (s.red && !this.guest && s.near(far[0], far[1], 22)) {
         // a creature of the pack is awake at once, so it is put there only when somebody comes
         this.guest = true;
         this.guest(4, side == GateA2Garden.D ? -62 : 62, 9, side == GateA2Garden.D ? -8 : -14, side);
      }
      int[] isles = {0, s.arrangement == 0 ? GateA2Garden.B : GateA2Garden.C, GateA2Garden.G, this.third(), side};
      double[] reach = {0, 14, 12, 13, 13};
      boolean home = s.lord() instanceof GateA2Orrin orrin && orrin.turningHome();
      for (int group = 1; group <= 4; group++) {
         if (this.woken.contains(group) || home) {
            continue;
         }
         double[] isle = GateA2Garden.ISLES[isles[group]];
         if (s.near(isle[0], isle[1], reach[group])) {
            int awake = s.awake();
            if (awake == 0 || awake + s.group(group).size() <= s.most()) {
               this.woken.add(group);
               s.wake(group);
            }
         }
      }
   }

   /** A hart among the hedges; where the pack has none, two clipped boars. */
   private void guest(int group, double x, double y, double z, int isle) {
      if (this.stage.pack("threateningly_mobs:the_regalhart", x, y, z, 0) == null) {
         if (isle >= 0) {
            this.topiaries(group, isle, 2);
         } else {
            this.rouse(this.add(group, GateA2Mobs.TOPIARY.get(), x, y, z, 0));
         }
      }
   }

   private void rouse(FloorMob mob) {
      if (mob != null) {
         mob.rouse();
      }
   }

   // ---------------------------------------------------------------- a hold

   void wave(int wave) {
      int g = this.stage.waveGroup();
      boolean west = this.stage.arrangement == 0;
      // where the two roads come up; most of them over the one, the rest over the other
      double[] main = west ? new double[] {-30, 12, -21} : new double[] {31, 12, -23}, other = west ? new double[] {31, 12, -23} : new double[] {-30, 12, -21};
      double[][] ways = {main, {main[0], 12, main[2] - 3}, other, {main[0], 12, main[2] + 3}};
      double[][] sky = {{-10, 26, -44}, {10, 27, -40}, {0, 28, -20}};
      int[][] numbers = {{4, 0, 0}, {2, 2, 1}, {0, 2, 1}, {3, 1, 1}, {2, 2, 1}, {2, 0, 1}};
      int[] n = numbers[Math.min(wave, numbers.length) - 1];
      int before = this.mobs.size();
      this.add(g, GateA2Mobs.GRAFTER.get(), this.stage.count(n[0]), ways, 0);
      this.add(g, GateA2Mobs.KOI.get(), n[1] == 0 ? 0 : this.stage.count(n[1]), sky, 0);
      this.add(g, GateA2Mobs.EWER.get(), n[2] == 0 ? 0 : this.stage.count(n[2]), new double[][] {{main[0], 12, main[2] - 5}, other}, 0);
      if (wave == 3) {
         for (int i = 0; i < this.stage.elites(1); i++) {
            this.add(g, GateA2Mobs.ESPALIER.get(), i == 0 ? main[0] : other[0], 12, i == 0 ? main[2] : other[2], 0);
         }
      } else if (wave == 5) {
         for (int i = 0; i < this.stage.elites(1); i++) {
            this.add(g, GateA2Mobs.TOPIARY.get(), i == 0 ? main[0] : other[0], 12, i == 0 ? main[2] : other[2], 0);
         }
      } else if (wave == 6) {
         this.guest(g, main[0] * 0.9, 12, main[2], -1);
      }
      if (wave == 1) {
         // the walk here is long: they stand among the pillars until somebody comes
         this.waveSleeps = 180;
      } else {
         for (FloorMob mob : List.copyOf(this.mobs).subList(before, this.mobs.size())) {
            mob.rouse();
         }
      }
      this.stage.sound(SoundEvents.NOTE_BLOCK_FLUTE.value(), main[0], 13, main[2], 4.0F, 0.7F);
   }

   // ---------------------------------------------------------------- Orrin

   void lord() {
      GateStage s = this.stage;
      if (this.statue != null) {
         this.statue.discard();
         this.statue = null;
      }
      boolean hold = s.clear == GateRoll.Clear.HOLD;
      GateA2Orrin orrin = s.lord(GateA2Orrin.TYPE.get(), hold ? 0 : 6, 12, hold ? -8 : -46, hold ? 180 : 0);
      if (orrin != null) {
         this.mobs.add(orrin);
         if (hold) {
            // out of the sun, over the sky, and onto the lawn from the south
            orrin.over(s.world(0, 18, 26));
         }
      }
   }

   /** At the turn to his second phase: help, if there is any. */
   void whistle() {
      for (FloorMob mob : this.mobs) {
         if (mob instanceof GateA2Mobs.Topiary boar && boar.isAlive() && this.stage.clear != GateRoll.Clear.HOLD) {
            this.stage.move(boar, -9, 12, -18);
            boar.rouse();
            Fx.shards(this.stage.level, boar.getX(), boar.getY() + 1, boar.getZ(), 30, 1.5, 0.2, this.petal());
            return;
         }
      }
      for (int i = 0; i < this.stage.count(2); i++) {
         this.rouse(this.add(9, GateA2Mobs.GRAFTER.get(), i % 2 == 0 ? -9 - i : 8 + i, 12, -20, 0));
      }
   }

   /** The isle is cut: this piece stands there as a carving, its blocks go, and it drifts off. */
   void prune(int piece) {
      if ((this.cuts & 1 << piece) != 0) {
         return;
      }
      GateStage s = this.stage;
      this.cuts |= 1 << piece;
      this.pieces[piece] = s.prop(piece == GateA2Garden.WEST ? "west" : piece == GateA2Garden.EAST ? "east" : "south", 0, 0, 0, 0, 0);
      this.hall.state(this.cuts);
      List<int[]> cells = this.garden.pieceCells(piece);
      this.job(1, 1100, cells, c -> GateA2Garden.AIR, null);
      // what hunters have built on it goes with it
      List<int[]> built = new ArrayList<>();
      for (int x = -37; x <= 37; x++) {
         for (int z = -72; z <= 4; z++) {
            if (GateA2Garden.piece(x, GateA2Garden.TOP, z) == piece) {
               for (int y = 9; y <= GateA2Garden.HIGH; y++) {
                  if (this.garden.kind(x, y, z) == GateA2Garden.AIR && !this.stage.level.getBlockState(this.at(x, y, z)).isAir()) {
                     built.add(new int[] {x, y, z});
                  }
               }
            }
         }
      }
      this.job(1, 1100, built, c -> GateA2Garden.AIR, null);
      if (piece != GateA2Garden.FRONT) {
         List<int[]> way = new ArrayList<>();
         for (int[] c : GateA2Garden.bridge(piece)) {
            way.add(new int[] {c[0], 11, c[1]});
         }
         this.job(10, Math.max(1, way.size() / 18), way, c -> GateA2Garden.WALL, null);
      }
      for (FloorMob mob : this.mobs) {
         if (mob.isAlive() && !(mob instanceof GateA2Orrin) && s.y(mob.getY()) > 7 && GateA2Garden.piece(s.x(mob.getX()), GateA2Garden.TOP, s.z(mob.getZ())) == piece) {
            s.move(mob, mob.getRandom().nextInt(17) - 8, 12, -34 + mob.getRandom().nextInt(9));
         }
      }
      for (int i = 0; i < 14; i++) {
         double x = piece == GateA2Garden.FRONT ? -16 + i * 2.4 : piece == GateA2Garden.WEST ? -17.5 : 17.5, z = piece == GateA2Garden.FRONT ? -13.5 : -62 + i * 4.3;
         Vec3 at = s.world(x, 12.5, z);
         Fx.shards(s.level, at.x, at.y, at.z, 14, 1.0, 0.3, this.petal());
      }
      s.sound(SoundEvents.ROOTED_DIRT_BREAK, piece == GateA2Garden.FRONT ? 0 : piece == GateA2Garden.WEST ? -24 : 24, 12, piece == GateA2Garden.FRONT ? -8 : -30, 5.0F, 0.5F);
   }

   /** The roads that grow after both side pieces are gone. */
   void bridges() {
      this.road(2 | 4, 2 | 4);
   }

   // ---------------------------------------------------------------- the ending: the petals land

   void ending(int t) {
      GateStage s = this.stage;
      switch (t) {
         case 0 -> {
            s.mood(GateA2.ENDING);
            if (this.statue != null) {
               this.statue.discard();
            }
            for (Laid one : List.copyOf(this.laid)) {
               this.lift(one);
            }
            double cx = this.kneltX, cz = this.kneltZ + 30, far = Math.hypot(cx, cz);
            if (far < 7) {
               // not on the chest
               double a = far < 0.1 ? -Math.PI / 2 : Math.atan2(cz, cx);
               this.kneltX = Math.cos(a) * 7;
               this.kneltZ = -30 + Math.sin(a) * 7;
            }
            s.sound(SoundEvents.ANVIL_LAND, this.kneltX, 12, this.kneltZ, 3.0F, 1.6F);
         }
         case 24 -> {
            // one petal, onto his palm: nothing at all is heard
         }
         case 68 -> {
            s.sound(SoundEvents.NOTE_BLOCK_BASS.value(), this.kneltX, 12, this.kneltZ, 6.0F, 0.53F);
            Vec3 at = s.world(this.kneltX, 12.4, this.kneltZ);
            Fx.motes(s.level, at.x, at.y, at.z, 24, 1.2, 0.04, 0xFFE0C0);
         }
         case 90 -> this.land();
         case 140 -> {
            for (double[] f : new double[][] {{-69, 10, -11}, {-30, 0, -40}, {40, 0, -40}, {0, 0, 40}}) {
               s.sound(SoundEvents.WATER_AMBIENT, f[0], f[1], f[2], 6.0F, 0.8F);
               s.sound(SoundEvents.GENERIC_SPLASH, f[0], f[1], f[2], 5.0F, 0.6F);
            }
         }
         case 180 -> {
            for (int piece = 0; piece < 3; piece++) {
               if (this.pieces[piece] != null) {
                  this.pieces[piece].state(1);
                  this.home(piece);
               }
            }
            s.sound(SoundEvents.ROOTED_DIRT_PLACE, 0, 12, -30, 6.0F, 0.5F);
         }
         case 220 -> this.green();
         case 225 -> s.sound(SoundEvents.PARROT_AMBIENT, -5, 40, -50, 6.0F, 1.7F);
         case 250 -> {
            s.prop("youngtree", this.kneltX, 12, this.kneltZ, 0, 0);
            s.sound(SoundEvents.MOSS_PLACE, this.kneltX, 12, this.kneltZ, 2.0F, 0.8F);
            if (this.sapling != null) {
               this.sapling.state(20);
            }
         }
         default -> {
         }
      }
      if (t >= 95 && t < 280 && t % 14 == 0) {
         for (ServerPlayer player : s.watchers()) {
            player.playNotifySound(SoundEvents.CHERRY_LEAVES_FALL, SoundSource.AMBIENT, 0.9F, 0.8F + 0.02F * (t % 5));
         }
      }
      if (t >= 145 && t % 30 == 0) {
         s.sound(SoundEvents.WATER_AMBIENT, -69, 10, -11, 3.0F, 1.0F);
      }
      if (t >= 142 && t % 3 == 0) {
         Vec3 at = s.world(-68.4, 9.3, -11);
         s.level.sendParticles(ParticleTypes.SPLASH, at.x, at.y, at.z, 12, 0.4, 0.1, 2.6, 0.1);
      }
      if (t >= 280 && t % 10 == 0) {
         for (int i = 0; i < 8; i++) {
            Vec3 at = s.world(-14 + 28 * Math.random(), 13 + Math.random(), -44 + 26 * Math.random());
            Fx.motes(s.level, at.x, at.y, at.z, 1, 0.4, 0.02, 0xE8F080);
         }
      }
   }

   /** The wool of the crown becomes leaves, the bands of petals come down, and for the first time something lies on the grass. */
   private void land() {
      this.petals.state(2);
      for (Drift drift : this.drifts) {
         this.set(drift, Drift.LANDS);
      }
      List<int[]> wool = new ArrayList<>(), turf = new ArrayList<>();
      for (int y = GateA2Garden.Y0; y <= GateA2Garden.Y1; y++) {
         for (int z = GateA2Garden.Z0; z <= GateA2Garden.Z1; z++) {
            for (int x = GateA2Garden.X0; x <= GateA2Garden.X1; x++) {
               int kind = this.garden.kind(x, y, z);
               if (kind == GateA2Garden.PINK || kind == GateA2Garden.WHITE) {
                  wool.add(new int[] {x, y, z});
               } else if ((kind == GateA2Garden.GRASS || kind == GateA2Garden.MOSS) && this.garden.kind(x, y + 1, z) == GateA2Garden.AIR && Sculpt.hash(x, y, z + 7) < 0.72) {
                  turf.add(new int[] {x, y + 1, z});
               }
            }
         }
      }
      this.job(0, 320, wool, c -> GateA2Garden.LEAF, null);
      turf.sort(java.util.Comparator.comparingDouble(c -> Sculpt.hash(c[0], 5, c[2])));
      Direction[] ways = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
      // the same few at a time; laid by hand, since each lies its own way
      int each = turf.size() / 60 + 1;
      for (int i = 0; i < 60; i++) {
         List<int[]> some = turf.subList(Math.min(turf.size(), i * each), Math.min(turf.size(), (i + 1) * each));
         this.stage.after(20 + i * 2, () -> {
            for (int[] c : some) {
               BlockPos pos = this.at(c[0], c[1], c[2]);
               if (this.stage.level.getBlockState(pos).isAir() && this.stage.level.getBlockState(pos.below()).is(GateA2.state(this.garden.kind(c[0], c[1] - 1, c[2])).getBlock())) {
                  this.stage.level.setBlock(pos, Blocks.PINK_PETALS.defaultBlockState().setValue(PinkPetalsBlock.FACING, ways[(int)(Sculpt.hash(c[0], 1, c[2]) * 4) & 3])
                     .setValue(PinkPetalsBlock.AMOUNT, 1 + (int)(Sculpt.hash(c[2], 2, c[0]) * 4) % 4), QUIET);
               }
            }
         });
      }
   }

   /** A piece comes back and closes without a seam. */
   private void home(int piece) {
      List<int[]> cells = this.garden.pieceCells(piece);
      Collections.reverse(cells);
      FloorProp prop = this.pieces[piece];
      this.job(52, 400, cells, c -> c[3], () -> {
         prop.discard();
         this.cuts &= ~(1 << piece);
         this.hall.state(this.cuts);
      });
   }

   /** From below upwards: half the blossom goes, and what was behind it is green. */
   private void green() {
      List<int[]> all = new ArrayList<>();
      for (int y = GateA2Garden.Y0; y <= GateA2Garden.Y1; y++) {
         for (int z = GateA2Garden.Z0; z <= GateA2Garden.Z1; z++) {
            for (int x = GateA2Garden.X0; x <= GateA2Garden.X1; x++) {
               int kind = this.garden.kind(x, y, z);
               if (kind == GateA2Garden.LEAF || kind == GateA2Garden.PINK || kind == GateA2Garden.WHITE) {
                  all.add(new int[] {x, y, z});
               }
            }
         }
      }
      // whole tufts turn, not every second leaf; and enough go to let the evening through
      this.job(0, all.size() / 84 + 1, all, c -> {
         double tuft = GateA2Garden.noise(c[0] + c[1] * 0.7, c[2] + c[1] * 0.4, 3.4, 77) + 0.3 * (Sculpt.hash(c[0], c[1], c[2]) - 0.5);
         return tuft < 0.3 ? GateA2Garden.AIR : GateA2Garden.HEDGE;
      }, null);
   }
}
