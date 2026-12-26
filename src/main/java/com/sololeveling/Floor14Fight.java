package com.sololeveling;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

/**
 * One fight on floor 14: the clock of the six lanes, who comes when, the wall of names, and the snow at the end. The fire
 * that is drawn and the fire that hurts are the same eight parts of half a lane ({@link Floor14Shapes#RANK}), begun and
 * ended by the same ticks ({@link #burns}).
 */
final class Floor14Fight {
   /** What a lane's fire is told to do; its art counts from there. */
   static final int RESTING = 0, HUSH = 1, BURNING = 2, OUT = 3, FIRST_HUSH = 4;
   /** What the hearth and the names are told to do. */
   static final int DARK = 0, MOMENT = 1, FLARE = 2, BREATHING = 3, COALS = 4;
   static final int DRAW = 40, FIRST_DRAW = 60, NEXT = 64, PAUSE = 120, ALIGHT = 30, LIES_DOWN = 40;
   static final int HEARTH_EVERY = 260, READS = 60;
   private static final int[][] LANES_OF = {{}, {0}, {1}, {2, 3}, {4}, {5}};
   private static final double[] WAKES = {0, 46, 27, 11, -9, -22}, TOO_FAR = {0, -2, -24, -30, -99, -99};
   /** Safe ground to set down a creature that could not find its way. */
   private static final double[][] SAFE = {{0, 0, 40}, {-10, 0, 23}, {9, 0, 9}, {13, 0, -4}, {7, 0, -19}, {3, 0, -32}, {0, 0, -49}, {-32, -7, 38}, {-32, -7, 14}, {-32, -7, -10}, {-32, -7, -36}};

   final FloorStage stage;
   private final ServerLevel level;
   private final FloorProp[][] fires = new FloorProp[6][2], doors = new FloorProp[6][2];
   private final boolean[] alive = {true, true, true, true, true, true};
   private final int[] at = {-1, -1, -1, -1, -1, -1}, draw = new int[6];
   private final List<Set<UUID>> burnt = new ArrayList<>();
   private final Map<UUID, Integer> smoulder = new HashMap<>();
   private final boolean[] called = new boolean[7], fallen = new boolean[7];
   private final List<Pull> pulls = new ArrayList<>();
   private final ArrayDeque<Runnable> work = new ArrayDeque<>();
   private final List<int[]> shut = new ArrayList<>();
   private final List<Sleeper> sleepers = new ArrayList<>();
   private final List<FloorProp> readers = new ArrayList<>();
   private FloorProp hall, hearth, names, inked;
   private int next, wait = 20, quiet, calm, moment = -1, reading = -1, snow = -1, ease;
   private int hearthLight = -1;
   private boolean firstHush = true, seenHush, seenBurn, seenWall;
   private Floor14Mobs.Tally tally;

   private static final class Pull {
      ServerPlayer player;
      Mob to;
      int left;
   }

   private static final class Sleeper {
      FloorProp prop;
      double x, z;
   }

   Floor14Fight(FloorStage stage) {
      this.stage = stage;
      this.level = stage.level;
      for (int i = 0; i < 7; i++) {
         this.burnt.add(new HashSet<>());
      }
   }

   // ---------------------------------------------------------------- everything in its place

   void begin() {
      this.hall = this.stage.prop("hall", 0, 0, 0, 0, 0);
      for (int lane = 0; lane < 6; lane++) {
         for (int e = 0; e < 2; e++) {
            int s = e == 0 ? -1 : 1;
            // a shape looks along +z: the west mouth to the east, the east one to the west
            this.fires[lane][e] = this.stage.prop("fire", s * 46.5, 0, Floor14.middle(lane), s * 90, RESTING);
            this.doors[lane][e] = this.stage.prop("door", s * 46.5, 0, Floor14.middle(lane), s * 90, 0);
            for (int[] g : Floor14.GLOW) {
               this.light(s * g[0], g[1], Floor14.LOW[lane] + 3, g[2]);
            }
            this.furnace(lane, s, true, false);
            this.bar(lane, s, false);
         }
         this.torches(lane, false);
      }
      this.hearthLights(0);
      this.hearth = this.stage.prop("hearth", 0, 0, -60.5, 0, DARK);
      this.names = this.stage.prop("names", 0, 0, -60.5, 0, DARK);
      this.inked = this.stage.prop("inked", 0, 0, -60.5, 0, DARK);
      for (int i = 0; i < Floor14Shapes.TAGS.length; i++) {
         Sleeper one = new Sleeper();
         one.x = -36.6;
         one.z = 35 - i * 7;
         one.prop = this.stage.prop("sleeper" + i, one.x, -7, one.z, 0, 0);
         this.sleepers.add(one);
      }
      boolean party = this.stage.everyone().size() >= 3;
      this.clinker(1, 0, -1, 30);
      this.clinker(1, 0, -1, 33);
      this.clinker(1, 0, 1, 31.5);
      this.put(2, Floor14Mobs.RAKER.get(), -8, 8, 0);
      this.put(2, Floor14Mobs.RAKER.get(), 14, 8, 0);
      this.put(3, Floor14Mobs.PALL.get(), -2.4, -3, 20);
      this.put(3, Floor14Mobs.PALL.get(), 2.6, -3.6, -30);
      this.clinker(3, 2, 1, 3.5);
      this.put(4, Floor14Mobs.RAKER.get(), 25, -17, 0);
      this.put(4, Floor14Mobs.RAKER.get(), -6, -20, 0);
      this.clinker(4, 4, -1, -24.5);
      this.put(5, Floor14Mobs.RAKER.get(), 8, -31, 0);
      this.put(5, Floor14Mobs.PALL.get(), -10, -31, 0);
      this.clinker(5, 5, -1, -38.5);
      if (party) {
         this.put(3, Floor14Mobs.RAKER.get(), -13, -3, -40);
         this.put(4, Floor14Mobs.PALL.get(), 7, -17, 0);
      }
      // what will stand up in the last hearth
      this.stage.owe(1);
   }

   private <T extends Floor14Mobs.Leftover> T put(int group, net.minecraft.world.entity.EntityType<T> type, double x, double z, float yaw) {
      T mob = this.stage.add(group, type, x, Floor14.ground(x, z, 0.8), z, yaw);
      if (mob != null) {
         mob.lane = -1;
      }
      return mob;
   }

   private void clinker(int group, int lane, int side, double z) {
      Floor14Mobs.Clinker one = this.put(group, Floor14Mobs.CLINKER.get(), side * 48.6, z, side * 90);
      if (one != null) {
         one.lane = lane;
      }
   }

   private BlockPos pos(int x, int y, int z) {
      return this.stage.middle.offset(x, y, z);
   }

   private void block(int x, int y, int z, BlockState state) {
      BlockPos pos = this.pos(x, y, z);
      if (this.level.getBlockState(pos) != state) {
         this.level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
      }
   }

   /** An unseen light, or none; never in place of anything solid. */
   private void light(int x, int y, int z, int strength) {
      BlockState was = this.level.getBlockState(this.pos(x, y, z));
      if (was.isAir() || was.is(Blocks.LIGHT)) {
         this.block(x, y, z, strength <= 0 ? Blocks.AIR.defaultBlockState() : Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, strength));
      }
   }

   /** Lights or puts out the bed of coals behind a furnace's bars. */
   private void furnace(int lane, int s, boolean hot, boolean slowly) {
      for (int z = Floor14.LOW[lane]; z < Floor14.LOW[lane] + 8; z++) {
         for (int y = 0; y < 6; y++) {
            BlockState state = (hot ? Floor14.bed(lane, s, y, z) ? Blocks.SHROOMLIGHT : Blocks.MAGMA_BLOCK : Sculpt.hash(y, z, lane) < 0.4 ? Blocks.COAL_BLOCK : Blocks.BLACKSTONE).defaultBlockState();
            int by = y, bz = z;
            if (slowly) {
               this.work.add(() -> this.block(s * 53, by, bz, state));
            } else {
               this.block(s * 53, by, bz, state);
            }
         }
      }
   }

   /** The body of a door that is down. */
   private void bar(int lane, int s, boolean down) {
      BlockState state = (down ? Blocks.BARRIER : Blocks.AIR).defaultBlockState();
      for (int z = Floor14.LOW[lane]; z < Floor14.LOW[lane] + 8; z++) {
         for (int y = 0; y < 9; y++) {
            BlockState was = this.level.getBlockState(this.pos(s * 46, y, z));
            if (was.isAir() || was.is(Blocks.BARRIER) || was.is(Blocks.LIGHT)) {
               this.block(s * 46, y, z, state);
            }
         }
      }
   }

   /** The light of a lane while it burns. */
   private void torches(int lane, boolean on) {
      for (int x = -40; x <= 40; x += 16) {
         this.light(x, 2, Floor14.LOW[lane] + 4, on ? 14 : 0);
      }
   }

   private void hearthLights(int strength) {
      if (strength == this.hearthLight) {
         return;
      }
      this.hearthLight = strength;
      for (int x = -27; x <= 27; x += 9) {
         this.light(x, 3, -55, strength);
         this.light(x, 16, -57, strength - 1);
         this.light(x, 30, -57, strength - 3);
      }
   }

   // ---------------------------------------------------------------- seen and heard

   private Vec3 at(double x, double y, double z) {
      return this.stage.world(x, y, z);
   }

   /** Particles for everyone here, far or near. With a count of 0 the spread is a direction. */
   private void puff(ParticleOptions what, double x, double y, double z, int count, double dx, double dy, double dz, double speed) {
      Vec3 p = this.at(x, y, z);
      for (ServerPlayer player : this.stage.everyone()) {
         if (player.distanceToSqr(p) < 70 * 70) {
            this.level.sendParticles(player, what, true, p.x, p.y, p.z, count, dx, dy, dz, speed);
         }
      }
   }

   private double chance() {
      return this.level.random.nextDouble();
   }

   // ---------------------------------------------------------------- the lanes

   /**
    * Whether the fire of half a lane stands here this many ticks after it broke out. It runs in from the mouth, one part
    * each tick, and goes out from the middle. The art draws each part for exactly as long (and a breath longer).
    */
   static boolean burns(double x, double y, double z, int lane, int since) {
      if (Math.abs(z - Floor14.middle(lane)) > 4.0 || y >= 3.4 || y < -0.6 || Math.abs(x) > 50.6) {
         return false;
      }
      int rank = Math.clamp((int)Math.floor((46.5 - Math.abs(x) - Floor14Shapes.THROAT) / Floor14Shapes.RANK), 0, Floor14Shapes.RANKS - 1);
      return since > rank && since < ALIGHT + Floor14Shapes.RANKS - 1 - rank;
   }

   /** The lane whose ground this is, or -1. */
   static int laneAt(double z) {
      for (int i = 0; i < 6; i++) {
         if (Math.abs(z - Floor14.middle(i)) <= 4.0) {
            return i;
         }
      }
      return -1;
   }

   boolean alive(int lane) {
      return lane >= 0 && lane < 6 && this.alive[lane];
   }

   /** Ticks until this lane burns if it is drawing breath, 0 while it burns, else -1; so also between the lanes (lane -1). */
   int until(int lane) {
      if (lane < 0) {
         return -1;
      }
      int t = this.at[lane];
      return t < 0 ? -1 : Math.max(0, this.draw[lane] - t);
   }

   private void state(FloorProp[] pair, int state) {
      for (FloorProp prop : pair) {
         prop.state(state);
      }
   }

   private void kindle(int lane, int draw) {
      this.at[lane] = 0;
      this.draw[lane] = draw;
      this.burnt.get(lane).clear();
      this.state(this.fires[lane], draw == FIRST_DRAW ? FIRST_HUSH : HUSH);
      for (int s = -1; s <= 1; s += 2) {
         this.stage.sound(SoundEvents.BREEZE_INHALE, s * 40, 2, Floor14.middle(lane), 4.0F, 0.4F);
      }
      this.stage.sound(SoundEvents.BREEZE_INHALE, 0, 2, Floor14.middle(lane), 2.5F, 0.5F);
   }

   private void lanes() {
      if (--this.wait <= 0) {
         while (this.next < 6 && (!this.alive[this.next] || this.at[this.next] >= 0)) {
            this.next++;
         }
         if (this.next >= 6) {
            this.next = 0;
            this.wait = LIES_DOWN + DRAW + PAUSE - NEXT;
         } else {
            boolean first = this.next == 0 && this.firstHush;
            this.kindle(this.next, first ? FIRST_DRAW : DRAW);
            this.wait = first ? NEXT + FIRST_DRAW - DRAW : NEXT;
            this.next++;
         }
      }
      for (int lane = 0; lane < 6; lane++) {
         double z = Floor14.middle(lane);
         if (this.at[lane] < 0) {
            // the roar of a lane at rest: silence is the warning
            if (this.alive[lane] && (this.stage.age + lane * 7) % 26 == 0) {
               for (int s = -1; s <= 1; s += 2) {
                  this.stage.sound(SoundEvents.FIRE_AMBIENT, s * 44, 3, z, 2.2F, 0.5F);
                  this.stage.sound(SoundEvents.BLASTFURNACE_FIRE_CRACKLE, s * 44, 3, z, 1.2F, 0.6F);
               }
            }
            if (this.alive[lane] && this.stage.age % 8 == lane) {
               int s = this.chance() < 0.5 ? -1 : 1;
               this.puff(ParticleTypes.SMALL_FLAME, s * 49, 1 + 3 * this.chance(), z, 1, 0.3, 0.8, 1.8, 0.01);
            }
            continue;
         }
         int t = this.at[lane]++, since = t - this.draw[lane];
         if (since < 0) {
            if (t % 2 == 0) {
               // thin at first, then in ribbons
               int n = 3 + 9 * t / this.draw[lane];
               for (int i = 0; i < n; i++) {
                  double x = (this.chance() - 0.5) * 88;
                  this.puff(ParticleTypes.POOF, x, 0.12, z + (this.chance() - 0.5) * 7.4, 0, Math.signum(x), 0.0, 0.0, 0.35 + 0.5 * t / this.draw[lane]);
               }
            }
            if (since == -14) {
               for (int s = -1; s <= 1; s += 2) {
                  this.stage.sound(SoundEvents.BREEZE_INHALE, s * 34, 2, z, 4.0F, 0.7F);
               }
            }
            continue;
         }
         if (since == 0) {
            this.state(this.fires[lane], BURNING);
            this.torches(lane, true);
            for (int s = -1; s <= 1; s += 2) {
               this.stage.sound(SoundEvents.FIRECHARGE_USE, s * 40, 2, z, 4.0F, 0.4F);
               this.stage.sound(SoundEvents.FIRE_AMBIENT, s * 20, 2, z, 4.0F, 0.6F);
            }
            this.ride(lane);
         }
         if (since == 8) {
            this.stage.sound(SoundEvents.GENERIC_EXPLODE.value(), 0, 2, z, 1.4F, 0.5F);
            this.stage.sound(SoundEvents.BLAZE_SHOOT, 0, 2, z, 2.0F, 0.4F);
         }
         if (since < ALIGHT && since % 2 == 0) {
            for (int i = 0; i < 5; i++) {
               double x = (this.chance() - 0.5) * 92;
               if (burns(x, 1, z, lane, since)) {
                  this.puff(this.chance() < 0.7 ? ParticleTypes.FLAME : ParticleTypes.LAVA, x, 0.4 + 2.2 * this.chance(), z + (this.chance() - 0.5) * 7, 0, -Math.signum(x), 0.25, 0.0, 0.18);
               }
            }
            if (since % 8 == 0) {
               this.puff(ParticleTypes.CAMPFIRE_COSY_SMOKE, (this.chance() - 0.5) * 80, 3.4, z, 0, 0.0, 1.0, 0.0, 0.07);
            }
         }
         for (ServerPlayer player : this.stage.hunters()) {
            if (burns(this.stage.x(player.getX()), this.stage.y(player.getY()), this.stage.z(player.getZ()), lane, since) && this.burnt.get(lane).add(player.getUUID())) {
               this.scorch(player);
            }
         }
         for (Floor14Mobs.Leftover mob : this.standing()) {
            if (burns(this.stage.x(mob.getX()), this.stage.y(mob.getY()), this.stage.z(mob.getZ()), lane, since)) {
               mob.heat(120);
            }
         }
         if (since == ALIGHT) {
            this.stage.sound(SoundEvents.FIRE_EXTINGUISH, 0, 1, z, 1.2F, 0.4F);
            this.torches(lane, false);
         }
         if (since >= LIES_DOWN) {
            this.at[lane] = -1;
            this.state(this.fires[lane], RESTING);
            this.stage.sound(SoundEvents.BASALT_BREAK, 12, 0, z, 0.6F, 1.6F);
         }
      }
   }

   /** The fire's price: a fifth of full health, once for each firing, and flames on the clothes that do nothing more. */
   private void scorch(ServerPlayer player) {
      this.stage.hurt(player, 0.2F);
      this.smoulder.put(player.getUUID(), 40);
      this.level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_HURT_ON_FIRE, net.minecraft.sounds.SoundSource.PLAYERS, 0.8F, 0.8F);
   }

   /** A lane's fires go out for good: first the door on the left falls, then the one on the right. */
   private void out(int lane) {
      if (!this.alive[lane]) {
         return;
      }
      this.alive[lane] = false;
      this.at[lane] = -1;
      this.torches(lane, false);
      double z = Floor14.middle(lane);
      for (int e = 0; e < 2; e++) {
         int side = e, s = e == 0 ? -1 : 1;
         this.stage.after(10 + e * 14, () -> {
            this.doors[lane][side].state(1);
            this.stage.sound(SoundEvents.CHAIN_BREAK, s * 44, 8, z, 3.0F, 0.5F);
         });
         this.stage.after(17 + e * 14, () -> {
            this.fires[lane][side].state(OUT);
            this.stage.sound(SoundEvents.IRON_DOOR_CLOSE, s * 40, 2, z, 5.0F, 0.4F);
            this.stage.sound(SoundEvents.ANVIL_LAND, s * 40, 2, z, 3.0F, 0.5F);
            this.puff(ParticleTypes.CAMPFIRE_COSY_SMOKE, s * 45, 0.4, z, 14, 0.4, 0.2, 2.4, 0.01);
            for (int[] g : Floor14.GLOW) {
               this.work.add(() -> this.light(s * g[0], g[1], Floor14.LOW[lane] + 3, 0));
            }
            this.furnace(lane, s, false, true);
            this.shut.add(new int[] {lane, s});
         });
      }
      this.state(this.fires[lane], RESTING);
   }

   /** Doors that are down get a body as soon as nobody would be shut in. */
   private void doorways() {
      for (Iterator<int[]> it = this.shut.iterator(); it.hasNext();) {
         int[] d = it.next();
         double z = Floor14.middle(d[0]);
         boolean free = true;
         for (ServerPlayer player : this.stage.everyone()) {
            double x = this.stage.x(player.getX()) * d[1], pz = this.stage.z(player.getZ()), y = this.stage.y(player.getY());
            if (x > 44.9 && Math.abs(pz - z) < 4.6 && y > -1 && y < 10) {
               free = false;
               player.setDeltaMovement(-d[1] * 0.5, 0.12, 0.0);
               player.hurtMarked = true;
            }
         }
         for (Floor14Mobs.Leftover mob : this.standing()) {
            double x = this.stage.x(mob.getX()) * d[1], pz = this.stage.z(mob.getZ());
            if (x > 44.4 && Math.abs(pz - z) < 5.2) {
               Vec3 to = this.at(d[1] * 38, 0, Floor14.LOW[d[0]] + (d[0] == 0 ? 9.5 : 9));
               mob.teleportTo(to.x, to.y, to.z);
            }
         }
         if (free) {
            this.bar(d[0], d[1], true);
            it.remove();
         }
      }
   }

   // ---------------------------------------------------------------- who comes when

   List<Floor14Mobs.Leftover> standing() {
      List<Floor14Mobs.Leftover> all = new ArrayList<>();
      for (int group = 0; group < 7; group++) {
         for (FloorMob mob : this.stage.group(group)) {
            if (mob instanceof Floor14Mobs.Leftover one) {
               all.add(one);
            }
         }
      }
      return all;
   }

   private void call(int group) {
      if (this.called[group]) {
         return;
      }
      this.called[group] = true;
      for (FloorMob mob : this.stage.group(group)) {
         if (mob instanceof Floor14Mobs.Clinker one && one.asleep() && this.alive(one.lane)) {
            // it comes with the fire; if the fire is late, without it
            this.stage.after(420, one::rouse);
         } else {
            mob.rouse();
         }
      }
      if (group == 1) {
         // the run starts again: the first fire of the fight brings the first of them
         this.next = 0;
         this.wait = 1;
      }
   }

   /** What slept in this lane's mouths comes in on the front of the fire. */
   private void ride(int lane) {
      for (Floor14Mobs.Leftover mob : this.standing()) {
         if (mob instanceof Floor14Mobs.Clinker one && one.lane == lane && one.asleep() && this.called[one.group()]) {
            one.heat(160);
            one.rouse();
         }
      }
   }

   private void groups() {
      int limit = Math.min(9, 5 + Math.max(1, this.stage.everyone().size()));
      List<Floor14Mobs.Leftover> all = this.standing();
      int awake = (int)all.stream().filter(m -> !m.asleep() || this.called[m.group()]).count();
      for (int group = 1; group <= 5; group++) {
         int g = group;
         if (!this.fallen[g] && this.stage.down(g)) {
            this.fallen[g] = true;
            this.called[g] = true;
            for (int lane : LANES_OF[g]) {
               this.out(lane);
            }
            this.hall.state(this.down());
         }
         if (this.called[g]) {
            continue;
         }
         boolean here = false, woken = this.stage.group(g).stream().anyMatch(m -> !m.asleep());
         for (ServerPlayer player : this.stage.everyone()) {
            double z = this.stage.z(player.getZ()), y = this.stage.y(player.getY());
            here |= y > -2.5 && z < WAKES[g] && z > TOO_FAR[g] || g == 3 && y > 0.4 && Math.hypot(this.stage.x(player.getX()), z + 3) < 8.6;
         }
         if (woken || here && awake + this.stage.group(g).size() <= limit) {
            this.call(g);
            awake += this.stage.group(g).size();
         }
      }
      // nobody is left over: who was walked past comes after
      boolean idle = awake == 0 && !all.isEmpty() && this.stage.everyone().stream().anyMatch(p -> this.stage.z(p.getZ()) < 40 || this.stage.y(p.getY()) < -2.5);
      this.quiet = idle ? this.quiet + 1 : 0;
      if (this.quiet > 500) {
         this.quiet = 0;
         for (int g = 1; g <= 5; g++) {
            if (!this.called[g]) {
               this.call(g);
               break;
            }
         }
      }
   }

   private int down() {
      int n = 0;
      for (int g = 1; g <= 5; g++) {
         n += this.fallen[g] ? 1 : 0;
      }
      return n;
   }

   /** Ground near this hunter where a lost creature may be set down again. */
   Vec3 safeNear(ServerPlayer hunter) {
      double[] best = SAFE[0];
      double least = 1e9;
      for (double[] p : SAFE) {
         double d = this.at(p[0], p[1], p[2]).distanceToSqr(hunter.position());
         // not on top of them
         d = d < 16 ? 1e6 : d;
         if (d < least) {
            least = d;
            best = p;
         }
      }
      return this.at(best[0], best[1], best[2]);
   }

   /** Drags a hunter toward this creature, four blocks in ten ticks, by their own feet. */
   void pull(ServerPlayer player, Mob to) {
      Pull pull = new Pull();
      pull.player = player;
      pull.to = to;
      pull.left = 10;
      this.pulls.add(pull);
      for (Floor14Mobs.Leftover mob : this.standing()) {
         if (mob instanceof Floor14Mobs.Clinker one) {
            one.hurry();
         }
      }
   }

   private void bodies() {
      for (Iterator<Pull> it = this.pulls.iterator(); it.hasNext();) {
         Pull p = it.next();
         Vec3 way = p.to.position().subtract(p.player.position()).multiply(1, 0, 1);
         if (--p.left < 0 || !p.player.isAlive() || p.to.isRemoved() || way.length() < 2.0) {
            it.remove();
            continue;
         }
         way = way.normalize().scale(0.42);
         p.player.setDeltaMovement(way.x, Math.min(0.06, p.player.getDeltaMovement().y), way.z);
         p.player.hurtMarked = true;
      }
      for (Iterator<Map.Entry<UUID, Integer>> it = this.smoulder.entrySet().iterator(); it.hasNext();) {
         Map.Entry<UUID, Integer> e = it.next();
         e.setValue(e.getValue() - 1);
         if (e.getValue() <= 0) {
            it.remove();
         } else if (e.getValue() % 3 == 0) {
            for (ServerPlayer player : this.stage.everyone()) {
               if (player.getUUID().equals(e.getKey())) {
                  this.level.sendParticles(ParticleTypes.SMALL_FLAME, player.getX(), player.getY() + 0.8, player.getZ(), 2, 0.25, 0.45, 0.25, 0.01);
               }
            }
         }
      }
      // whoever comes near a sleeper brings a breath of air, and it falls in
      if (this.stage.age % 4 == 0) {
         for (Iterator<Sleeper> it = this.sleepers.iterator(); it.hasNext();) {
            Sleeper one = it.next();
            for (ServerPlayer player : this.stage.everyone()) {
               double x = this.stage.x(player.getX()) - one.x, z = Math.max(0, Math.abs(this.stage.z(player.getZ()) - one.z) - 1.2);
               if (this.stage.y(player.getY()) < -5 && Math.hypot(Math.max(0, Math.abs(x) - 0.5), z) < 1.3) {
                  one.prop.state(1);
                  this.puff(ParticleTypes.WHITE_ASH, one.x, -6, one.z, 24, 0.4, 0.3, 1.0, 0.0);
                  it.remove();
                  break;
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- the wall

   private boolean hearthBurns(double x, double y, double z) {
      return z < -55.4 && Math.abs(x) < 32.6 && y < 3.4 && y > -0.6;
   }

   /** Groups one to five are down. A wall that shows nothing; then all that is on it. */
   private void moment() {
      if (this.moment < 0) {
         boolean near = false;
         for (ServerPlayer player : this.stage.everyone()) {
            near |= this.stage.z(player.getZ()) < -34 && this.stage.y(player.getY()) > -3;
         }
         // it does not wait for ever for one who will not come
         if (near || ++this.calm > 1800) {
            this.moment = 0;
         }
         return;
      }
      int t = this.moment++;
      if (t == 30) {
         this.hearth.state(BREATHING);
         for (int x = -24; x <= 24; x += 24) {
            this.stage.sound(SoundEvents.BREEZE_INHALE, x, 2, -54, 5.0F, 0.4F);
         }
      }
      if (t >= 30 && t < 70 && t % 2 == 0) {
         for (int i = 0; i < 10; i++) {
            this.puff(ParticleTypes.POOF, (this.chance() - 0.5) * 60, 0.12, -34 - 20 * this.chance(), 0, 0.0, 0.0, -1.0, 0.5);
         }
      }
      if (t == 70) {
         this.hearth.state(MOMENT);
         for (int x = -24; x <= 24; x += 24) {
            this.stage.sound(SoundEvents.FIRECHARGE_USE, x, 2, -58, 4.0F, 0.4F);
            this.stage.sound(SoundEvents.FIRE_AMBIENT, x, 2, -58, 4.0F, 0.5F);
         }
      }
      if (t == 90) {
         this.names.state(MOMENT);
      }
      if (t >= 70 && t <= 160 && t % 10 == 0) {
         this.hearthLights(Math.min(15, 5 + (t - 70) / 8));
      }
      if (t >= 100 && t < 172 && t % 3 == 0) {
         // hot glass: one voice more with every few rows
         this.stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, (this.chance() - 0.5) * 50, 2 + (t - 100) * 0.6, -58, 2.6F, 1.2F + 0.7F * (t - 100) / 72.0F);
      }
      if (t >= 200 && t < 240 && t % 10 == 0) {
         this.hearthLights(15 - (t - 190) / 5);
         this.stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, (this.chance() - 0.5) * 40, 20, -58, 2.0F, 1.6F - (t - 200) * 0.015F);
      }
      if (t == 200) {
         this.hearth.state(COALS);
      }
      if (t == 240) {
         this.hearthLights(5);
         this.tally = this.stage.add(6, Floor14Mobs.TALLY.get(), 0, 0, -53, 0);
         this.stage.paid();
         if (this.tally != null) {
            this.tally.rouse();
         }
         this.reading = 0;
      }
   }

   /** The last hearth breathes as the lanes did. When it burns, the names light, and what stands before them stops to read. */
   private void hearth() {
      int t = this.reading++ % HEARTH_EVERY, since = t;
      boolean first = this.reading <= HEARTH_EVERY;
      if (t == HEARTH_EVERY - DRAW) {
         this.hearth.state(BREATHING);
         for (int x = -20; x <= 20; x += 20) {
            this.stage.sound(SoundEvents.BREEZE_INHALE, x, 2, -57, 4.0F, 0.4F);
         }
      }
      if (t > HEARTH_EVERY - DRAW && t % 2 == 0) {
         for (int i = 0; i < 6; i++) {
            this.puff(ParticleTypes.POOF, (this.chance() - 0.5) * 60, 0.12, -43 - 11 * this.chance(), 0, 0.0, 0.0, -1.0, 0.5);
         }
      }
      if (first) {
         return;
      }
      if (since == 0) {
         this.hearth.state(FLARE);
         this.names.state(FLARE);
         this.burnt.get(6).clear();
         this.hearthLights(12);
         for (int x = -20; x <= 20; x += 20) {
            this.stage.sound(SoundEvents.FIRECHARGE_USE, x, 2, -58, 4.0F, 0.4F);
            this.stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, x, 12, -58, 3.0F, 1.5F);
         }
         if (this.tally != null && this.tally.isAlive()) {
            this.tally.read();
         }
      }
      if (since > 2 && since < ALIGHT) {
         for (ServerPlayer player : this.stage.hunters()) {
            if (this.hearthBurns(this.stage.x(player.getX()), this.stage.y(player.getY()), this.stage.z(player.getZ())) && this.burnt.get(6).add(player.getUUID())) {
               this.scorch(player);
            }
         }
      }
      if (since == ALIGHT + 8) {
         this.hearth.state(COALS);
      }
      if (since == READS) {
         this.hearthLights(5);
      }
   }

   // ---------------------------------------------------------------- the snow

   void won() {
      this.snow = 0;
      this.hearth.state(DARK);
      this.hearthLights(0);
      this.stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 0, 1, -58, 2.0F, 1.9F);
      // whatever still burned is over
      for (int lane = 0; lane < 6; lane++) {
         this.out(lane);
      }
   }

   private void snow() {
      int t = this.snow++;
      if (t == 60) {
         this.hall.state(7);
      }
      if (t == 120) {
         this.names.state(DARK);
         this.inked.state(MOMENT);
         this.hearthLights(8);
      }
      if (t > 60 && t % 2 == 0) {
         double thick = Math.min(1, (t - 60) / 100.0);
         for (ServerPlayer player : this.stage.everyone()) {
            double x = player.getX(), y = player.getY() + 7, z = player.getZ();
            this.level.sendParticles(player, ParticleTypes.WHITE_ASH, true, x, y - 3, z, (int)(16 * thick), 14, 5, 14, 0.0);
            // large flakes, straight down and slow
            for (int i = 0; i < 5 * thick; i++) {
               this.level.sendParticles(player, ParticleTypes.SNOWFLAKE, true, x + (this.chance() - 0.5) * 30, y + 3 * this.chance(), z + (this.chance() - 0.5) * 30, 0, 0.0, -1.0, 0.0, 0.05);
            }
         }
      }
      if (t == 180) {
         this.people();
      }
      if (t > 180 && t % 3 == 0) {
         for (Iterator<FloorProp> it = this.readers.iterator(); it.hasNext();) {
            FloorProp one = it.next();
            for (ServerPlayer player : this.stage.everyone()) {
               if (one.state() == 1 && Math.hypot(player.getX() - one.getX(), player.getZ() - one.getZ()) < 1.6 && Math.abs(player.getY() - one.getY()) < 3) {
                  one.state(2);
                  this.level.playSound(null, one.blockPosition(), SoundEvents.SAND_FALL, net.minecraft.sounds.SoundSource.AMBIENT, 1.0F, 0.6F);
                  this.level.sendParticles(ParticleTypes.WHITE_ASH, one.getX(), one.getY() + 1, one.getZ(), 30, 0.3, 0.6, 0.3, 0.0);
                  it.remove();
                  break;
               }
            }
         }
      }
   }

   /** They stand with their backs to the hunters, and read. One, then six, then all. A way four wide is left between them. */
   private void people() {
      int n = 0;
      for (int i = 0; i < 25; i++) {
         int row = i % 3, col = i / 3;
         double side = i % 2 == 0 ? -1 : 1, x = side * (3.4 + col * 2.9 + 1.1 * Sculpt.hash(i, 1, 14)), z = -54.4 + row * 1.7 + 0.9 * Sculpt.hash(i, 2, 14);
         int kind = i % 6 == 4 ? 2 : i % 5 == 1 || i % 7 == 3 ? 1 : 0;
         if (x < -13 && x > -24 && z < -47 && z > -49 || Math.abs(x) > 31) {
            x = side * 29.5;
         }
         FloorProp one = this.stage.prop("reader" + kind, x, 0, z, 180 + (float)(16 * (Sculpt.hash(i, 3, 14) - 0.5)), 0);
         this.readers.add(one);
         this.stage.after(1 + (n == 0 ? 0 : n < 6 ? 14 + n * 5 : 44 + n * 3), () -> one.state(1));
         n++;
         if (kind == 2) {
            // a small one stands beside someone
            one.setPos(one.getX(), one.getY(), one.getZ() + 0.1);
         }
      }
      // and the one on the ladder, an arm raised to the last line
      FloorProp writer = this.stage.prop("reader3", 25.4, 2.6, -58.4, 180, 0);
      this.readers.add(writer);
      this.stage.after(130, () -> writer.state(1));
   }

   // ---------------------------------------------------------------- the clock

   void tick() {
      for (int i = 0; i < 3 && !this.work.isEmpty(); i++) {
         this.work.poll().run();
      }
      this.doorways();
      this.bodies();
      this.looks();
      if (this.stage.age % 6 == 0) {
         // ash in the air: rising by the mouths, falling in the middle
         for (ServerPlayer player : this.stage.everyone()) {
            this.level.sendParticles(player, ParticleTypes.ASH, true, player.getX(), player.getY() + 4, player.getZ(), 5, 10, 4, 10, 0.0);
            this.level.sendParticles(player, ParticleTypes.WHITE_ASH, true, player.getX(), player.getY() + 4, player.getZ(), 5, 12, 4, 12, 0.0);
         }
         this.puff(ParticleTypes.WHITE_ASH, 0, 9, -3, 4, 1.2, 2, 1.2, 0.0);
      }
      if (this.snow >= 0) {
         this.snow();
         return;
      }
      this.lanes();
      if (this.moment < 0) {
         this.groups();
      }
      if (this.down() == 5 && (this.moment < 0 || this.reading < 0)) {
         this.moment();
      } else if (this.reading >= 0) {
         this.hearth();
      } else if (this.moment >= 0) {
         this.moment();
      }
      if (this.stage.age % 90 == 0) {
         this.stage.sound(SoundEvents.BREEZE_IDLE_GROUND, 0, 10, 0, 1.5F, 0.3F);
      }
   }

   private static boolean stands(FloorStage stage, ServerPlayer player, double[] at) {
      return Math.hypot(stage.x(player.getX()) - at[0], stage.z(player.getZ()) - at[1]) < 0.7;
   }

   /** For the test's camera only: with nobody here who can be hurt, the scenes are played to one who stands in their places. */
   private void looks() {
      if (this.stage.won || !this.stage.hunters().isEmpty()) {
         return;
      }
      for (ServerPlayer player : this.stage.everyone()) {
         if (!this.seenHush && stands(this.stage, player, Floor14.SEE_HUSH) || !this.seenBurn && stands(this.stage, player, Floor14.SEE_BURN)) {
            this.seenBurn = this.seenHush;
            this.seenHush = true;
            if (this.alive[0]) {
               this.kindle(0, DRAW);
               this.next = 1;
               this.wait = NEXT;
            }
         } else if (this.moment < 0 && stands(this.stage, player, Floor14.SEE_MOMENT)) {
            for (int lane = 0; lane < 6; lane++) {
               this.out(lane);
            }
            this.hall.state(5);
            this.moment = 0;
         } else if (!this.seenWall && this.reading >= 0 && stands(this.stage, player, Floor14.SEE_WALL)) {
            this.seenWall = true;
            this.reading = HEARTH_EVERY * 2 - DRAW + 10;
         } else if (this.snow < 0 && stands(this.stage, player, Floor14.SEE_END)) {
            if (this.tally != null) {
               this.tally.setPos(this.at(-33, -7, 0));
            }
            this.won();
         }
      }
   }
}
