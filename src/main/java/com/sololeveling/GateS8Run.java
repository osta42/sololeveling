package com.sololeveling;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** What is kept about one fight where gates go: the eight doors, the rule that comes out of one of them, and what has gone already. */
public final class GateS8Run {
   /** What a door does, as its state: shut; open; one comes out of it; shut and bolted; it goes down; it slams. From 20 on: pushed so far, of 60. */
   public static final int SHUT = 0, OPEN = 1, COMES = 5, BOLTED = 3, SINKS = 4, SLAMS = 6, PUSHED = 20;
   /** How far from the middle the two rings of horses run, and how fast, in radians a tick. */
   public static final double NEAR = 9, WIDE = 18, INNER = 0.042, OUTER = -0.024;
   /** A wave: it stands so long, then comes so fast, from so far. */
   public static final int RISES = 30;
   public static final double WAVE = 0.74, FROM = 37;
   /** The lamp's beam: it wanders so long; then so long to find a hunter, to stand on them, and to burn. */
   public static final int WANDERS = 100, FINDS = 14, STANDS = 26, BURNS = 12;
   static final int LASTS = 440, SHORT = 300;
   private static final double WAKES = 15;

   final GateStage stage;
   final FloorProp[] doors = new FloorProp[8];
   FloorProp hall, ring;
   private final boolean[] fallen = new boolean[8], bolted = new boolean[8];
   private final Set<Integer> roused = new HashSet<>();
   private final List<FloorProp> things = new ArrayList<>(), buds = new ArrayList<>();
   private final Map<UUID, Integer> through = new HashMap<>(), ridden = new HashMap<>();
   private FloorProp grip, beam;
   private int rule = -1, from, pushes, pushed, gone, idle, free, last = -1;
   private double angle, hits;

   GateS8Run(GateStage stage) {
      this.stage = stage;
   }

   GateS8Ostiary lord() {
      return this.stage.lord() instanceof GateS8Ostiary lord && lord.isAlive() ? lord : null;
   }

   private boolean red() {
      return this.stage.red;
   }

   // ---------------------------------------------------------------- blocks

   void block(int x, int y, int z, BlockState state) {
      this.stage.level.setBlock(this.stage.middle.offset(x, y, z), state, 2);
   }

   BlockState block(int x, int y, int z) {
      return this.stage.level.getBlockState(this.stage.middle.offset(x, y, z));
   }

   private void bars(int door, boolean posts, boolean shut) {
      for (int[] at : GateS8Place.doorway(door, posts)) {
         BlockState now = this.block(at[0], at[1], at[2]);
         if (shut ? now.isAir() || now.is(Blocks.LIGHT) : now.is(Blocks.BARRIER)) {
            this.block(at[0], at[1], at[2], shut ? GateS8Place.BARRIER : GateS8Place.AIR);
         }
      }
   }

   /** Which way a door looks: to the middle. */
   static float yaw(int door) {
      return (float)(180 - (22.5 + 45 * door));
   }

   /** The way out of a door into the ground. */
   static Vec3 inwards(int door) {
      double a = Math.toRadians(22.5 + 45 * door);
      return new Vec3(-Math.sin(a), 0, -Math.cos(a));
   }

   private Vec3 door(int door) {
      double[] at = GateS8Place.door(door);
      return this.stage.world(at[0], 0, at[1]);
   }

   boolean gone(int wedge) {
      return this.fallen[wedge];
   }

   /** Still on the Lord's ground, and on a part of it that is still there. */
   boolean ground(double x, double z) {
      double r = Math.hypot(x, z - GateS8Place.CZ);
      return r < GateS8Place.WIDE && (r < GateS8Place.STAYS - 0.6 || !this.fallen[GateS8Place.wedge(x, z)]);
   }

   // ---------------------------------------------------------------- the bridge of doors

   void bridge(boolean there) {
      for (int[] at : GateS8Place.bridge()) {
         this.block(at[0], at[1], at[2], there ? GateS8Place.bridge(at) : GateS8Place.AIR);
      }
   }

   private boolean lies = true;

   void noBridge() {
      this.lies = false;
      this.bridge(false);
   }

   /** One leaf after another comes up out of the depth, turns over and lies down. */
   void lays() {
      if (this.lies) {
         return;
      }
      this.lies = true;
      GateStage s = this.stage;
      s.prop("rise", 0, 0, 0, 0, 0).passing(20 + GateS8Shapes.LEAVES * 9 + 60);
      for (int i = 0; i < GateS8Shapes.LEAVES; i++) {
         int z0 = 13 - 2 * i;
         s.after(6 + 9 * i, () -> s.sound(SoundEvents.WOODEN_DOOR_OPEN, 0, -6, z0, 3.0F, 0.5F));
         s.after(48 + 9 * i, () -> {
            for (int[] at : GateS8Place.bridge()) {
               if (at[2] <= z0 && at[2] > z0 - 2) {
                  this.block(at[0], at[1], at[2], GateS8Place.bridge(at));
               }
            }
            s.sound(SoundEvents.WOODEN_DOOR_CLOSE, 0, 0, z0, 3.0F, 0.6F);
            s.sound(SoundEvents.ANVIL_PLACE, 0, 0, z0, 0.8F, 0.6F);
         });
      }
   }

   // ---------------------------------------------------------------- one rule at a time

   /** The rule that holds now, or -1. */
   int rule() {
      return this.rule;
   }

   private int age() {
      return this.stage.age - this.from;
   }

   /** The next door he will open: one of this phase's, not the same again; -1 if there is none. */
   int next(int phase) {
      List<Integer> all = new ArrayList<>();
      if (phase >= 3) {
         for (int i : new int[] {GateS8Place.ANVIL, GateS8Place.SWORDS, GateS8Place.LAMP, GateS8Place.BLOSSOM, GateS8Place.SEA, GateS8Place.FIELD, GateS8Place.RIDE, GateS8Place.WIND}) {
            if (!this.fallen[i] && !this.bolted[i]) {
               return i;
            }
         }
         return -1;
      }
      for (int i : phase == 2 ? new int[] {GateS8Place.BLOSSOM, GateS8Place.RIDE, GateS8Place.SEA} : new int[] {GateS8Place.LAMP, GateS8Place.FIELD, GateS8Place.WIND}) {
         if (!this.fallen[i] && !this.bolted[i]) {
            all.add(i);
         }
      }
      if (all.size() > 1) {
         all.remove((Integer)this.last);
      }
      return all.isEmpty() ? -1 : all.get(this.stage.level.random.nextInt(all.size()));
   }

   /** Nothing holds, and the last one is long enough over. */
   boolean ready() {
      return this.rule < 0 && this.stage.age >= this.free && !this.stage.won;
   }

   /** The key has turned: this door opens, and its gate's rule holds everywhere. */
   void opens(int kind) {
      if (kind < 0 || this.rule >= 0 || this.fallen[kind]) {
         return;
      }
      GateStage s = this.stage;
      this.rule = this.last = kind;
      this.from = s.age;
      this.pushes = 0;
      this.pushed = s.age;
      this.hits = -1000;
      this.angle = 0;
      this.ridden.clear();
      this.doors[kind].state(OPEN);
      this.bars(kind, false, false);
      s.mood(10 + kind);
      double[] at = GateS8Place.door(kind);
      s.sound(SoundEvents.IRON_DOOR_OPEN, at[0], 4, at[1], 5.0F, 0.5F);
      s.sound(SoundEvents.WOODEN_DOOR_OPEN, at[0], 4, at[1], 5.0F, 0.5F);
      Vec3 in = inwards(kind);
      this.grip = s.prop("grip", at[0] + in.x * 0.9, 0.5, at[1] + in.z * 0.9, yaw(kind), 0, 3.0F, 3.4F, (prop, hunter) -> this.push(hunter));
      switch (kind) {
         case GateS8Place.LAMP -> {
            this.beam = this.thing(s.prop("beam", at[0], 0, at[1], yaw(kind), beam(false, 0, 30)));
            this.angle = 30;
         }
         case GateS8Place.BLOSSOM -> this.plants();
         case GateS8Place.RIDE -> this.thing(s.prop("horses", 0, 0, GateS8Place.CZ, 0, 0));
         default -> {
         }
      }
   }

   private FloorProp thing(FloorProp prop) {
      this.things.add(prop);
      return prop;
   }

   /** Six blows drive a door's leaves together; four hunters need nine. */
   private void push(ServerPlayer hunter) {
      GateStage s = this.stage;
      if (this.rule < 0 || s.age - this.pushed < 7) {
         return;
      }
      int need = 5 + s.party;
      this.pushed = s.age;
      this.pushes++;
      double[] at = GateS8Place.door(this.rule);
      s.sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, at[0], 2, at[1], 2.4F, 0.6F + 0.06F * this.pushes);
      s.level.sendParticles(ParticleTypes.CRIT, hunter.getX(), hunter.getY() + 1.2, hunter.getZ(), 8, 0.4, 0.4, 0.4, 0.2);
      if (this.pushes >= need) {
         this.closes(true);
      } else {
         this.doors[this.rule].state(PUSHED + this.pushes * 60 / need);
      }
   }

   private void creeps() {
      if (this.pushes > 0 && this.stage.age - this.pushed >= 60) {
         this.pushed = this.stage.age;
         this.pushes--;
         this.doors[this.rule].state(this.pushes == 0 ? OPEN : PUSHED + this.pushes * 60 / (5 + this.stage.party));
         double[] at = GateS8Place.door(this.rule);
         this.stage.sound(SoundEvents.WOODEN_DOOR_OPEN, at[0], 2, at[1], 1.6F, 0.5F);
      }
   }

   /** The door falls shut, and its rule is over. */
   void closes(boolean byHunters) {
      if (this.rule < 0) {
         return;
      }
      GateStage s = this.stage;
      int kind = this.rule;
      GateS8Ostiary lord = this.lord();
      boolean last = lord != null && lord.phase() >= 3;
      this.rule = -1;
      this.free = s.age + (byHunters ? 130 : last ? 50 : 90);
      this.things.forEach(FloorProp::discard);
      this.things.clear();
      this.buds.forEach(FloorProp::discard);
      this.buds.clear();
      this.beam = null;
      if (this.grip != null) {
         this.grip.discard();
         this.grip = null;
      }
      this.bars(kind, false, true);
      // nobody is left standing in the doorway
      Vec3 door = this.door(kind), in = inwards(kind);
      for (ServerPlayer one : s.watchers()) {
         double x = one.getX() - door.x, z = one.getZ() - door.z;
         if (Math.hypot(x, z) < 5 && x * in.x + z * in.z < 1.1) {
            this.set(one, door.add(in.scale(2.2)), one.getYRot());
         }
      }
      double[] at = GateS8Place.door(kind);
      s.sound(SoundEvents.WOODEN_DOOR_CLOSE, at[0], 4, at[1], 6.0F, 0.5F);
      s.sound(SoundEvents.ANVIL_LAND, at[0], 4, at[1], 3.0F, 0.5F);
      if (s.won) {
         this.doors[kind].state(SHUT);
         return;
      }
      s.mood(last ? 1 : 0);
      if (byHunters) {
         this.bolted[kind] = true;
         this.doors[kind].state(BOLTED);
         s.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, at[0], 4, at[1], 4.0F, 0.5F);
         if (lord != null) {
            lord.turnedBack();
         }
      } else {
         this.doors[kind].state(SHUT);
      }
      if (last) {
         this.warnFall(kind);
      }
   }

   /** What the hunters bolted he unbolts when he turns to his next phase. */
   void unbolts() {
      for (int i = 0; i < 8; i++) {
         if (this.bolted[i]) {
            this.bolted[i] = false;
            if (!this.fallen[i]) {
               this.doors[i].state(SHUT);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the place ends

   /** This door is shut for good: the outer half of its wedge shakes for two seconds and goes down. */
   private void warnFall(int kind) {
      GateStage s = this.stage;
      double a = Math.toRadians(22.5 + 45 * kind);
      this.bolted[kind] = true;
      for (int i = 0; i < 10; i++) {
         s.after(1 + i * 5, () -> {
            for (int k = 0; k < 16; k++) {
               double r = GateS8Place.STAYS + s.level.random.nextDouble() * 13, b = a + (s.level.random.nextDouble() - 0.5) * Math.PI / 4;
               GateS8Folk.dust(s.level, s.world(r * Math.sin(b), 0, 0).x, s.world(0, 0.2, 0).y, s.world(0, 0, GateS8Place.CZ + r * Math.cos(b)).z, 0xFF5040, 2.0F);
            }
            s.sound(SoundEvents.DEEPSLATE_BREAK, 20 * Math.sin(a), 0, GateS8Place.CZ + 20 * Math.cos(a), 3.0F, 0.5F);
         });
      }
      s.after(54, () -> {
         if (!s.won) {
            this.falls(kind);
         }
      });
   }

   private void falls(int kind) {
      if (this.fallen[kind]) {
         return;
      }
      GateStage s = this.stage;
      double a = Math.toRadians(22.5 + 45 * kind);
      this.fallen[kind] = true;
      this.gone |= 1 << kind;
      this.hall.state(this.gone);
      this.doors[kind].state(SINKS);
      this.bars(kind, true, false);
      this.bars(kind, false, false);
      s.prop("chunk", 0, 0, GateS8Place.CZ, 0, kind).passing(90);
      s.sound(SoundEvents.DRAGON_FIREBALL_EXPLODE, 20 * Math.sin(a), -2, GateS8Place.CZ + 20 * Math.cos(a), 5.0F, 0.5F);
      s.sound(SoundEvents.DEEPSLATE_BRICKS_BREAK, 20 * Math.sin(a), -2, GateS8Place.CZ + 20 * Math.cos(a), 5.0F, 0.5F);
      for (int x = -29; x <= 29; x++) {
         for (int z = GateS8Place.CZ - 29; z <= GateS8Place.CZ + 29; z++) {
            double r = Math.hypot(x, z - GateS8Place.CZ);
            if (r > GateS8Place.STAYS && r < 32 && GateS8Place.wedge(x, z) == kind) {
               for (int y = 6; y >= -26; y--) {
                  if (!this.block(x, y, z).isAir()) {
                     this.block(x, y, z, GateS8Place.AIR);
                  }
               }
            }
         }
      }
      this.vanish(kind);
   }

   /** The piece behind a door goes: three layers of it, one after another. */
   private void vanish(int kind) {
      for (int[] at : GateS8Place.BEHIND) {
         if (at[0] == kind) {
            Vec3 middle = this.stage.world(at[1], at[2], at[3]);
            this.stage.level.sendParticles(ParticleTypes.CLOUD, middle.x, middle.y + 2, middle.z, 80, at[4] * 0.6, 4, at[4] * 0.6, 0.05);
            for (int part = 0; part < 5; part++) {
               int top = at[2] + 28 - part * 9;
               this.stage.after(1 + part, () -> {
                  int r = at[4] + 4;
                  for (int x = at[1] - r; x <= at[1] + r; x++) {
                     for (int z = at[3] - r; z <= at[3] + r; z++) {
                        for (int y = top; y > top - 9; y--) {
                           // nothing of the Lord's own ground
                           if (Math.hypot(x, z - GateS8Place.CZ) > 31 && !this.block(x, y, z).isAir()) {
                              this.block(x, y, z, GateS8Place.AIR);
                           }
                        }
                     }
                  }
               });
            }
         }
      }
   }

   /** The ending: this door slams, and what was behind it is no more. */
   void slams(int kind) {
      if (this.fallen[kind]) {
         return;
      }
      this.doors[kind].state(SLAMS);
      double[] at = GateS8Place.door(kind);
      this.stage.sound(SoundEvents.WOODEN_DOOR_CLOSE, at[0], 4, at[1], 6.0F, 0.5F);
      this.stage.sound(SoundEvents.IRON_DOOR_CLOSE, at[0], 4, at[1], 6.0F, 0.5F);
      this.stage.after(4, () -> {
         this.gone |= 1 << kind;
         this.hall.state(this.gone);
         this.vanish(kind);
      });
   }

   // ---------------------------------------------------------------- through a door

   void set(ServerPlayer one, Vec3 at, float yaw) {
      one.stopRiding();
      one.setDeltaMovement(Vec3.ZERO);
      one.fallDistance = 0;
      one.teleportTo(this.stage.level, at.x, at.y + 0.05, at.z, yaw, one.getXRot());
   }

   /** Whoever goes through an open door comes out of the one across. */
   private void portals() {
      Vec3 door = this.door(this.rule), in = inwards(this.rule);
      int across = (this.rule + 4) % 8;
      for (ServerPlayer one : this.stage.everyone()) {
         double x = one.getX() - door.x, z = one.getZ() - door.z, out = -(x * in.x + z * in.z), side = Math.abs(x * in.z - z * in.x);
         if (out > 0.25 && out < 3 && side < 4 && Math.abs(one.getY() - door.y) < 4 && this.stage.age - this.through.getOrDefault(one.getUUID(), -100) > 20) {
            this.through.put(one.getUUID(), this.stage.age);
            Vec3 to = inwards(across), at = this.fallen[across] ? this.stage.world(-to.x * 11, 0, GateS8Place.CZ - to.z * 11) : this.door(across).add(to.scale(2.6));
            // they go on the way they went
            this.set(one, at, one.getYRot());
            this.stage.level.playSound(null, at.x, at.y + 1, at.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 0.6F);
            this.stage.level.sendParticles(ParticleTypes.REVERSE_PORTAL, at.x, at.y + 1, at.z, 30, 0.4, 0.8, 0.4, 0.05);
         }
      }
   }

   // ---------------------------------------------------------------- every tick of a rule

   private List<ServerPlayer> onGround() {
      return this.stage.hunters().stream().filter(p -> Math.abs(this.stage.y(p.getY())) < 8 && Math.hypot(this.stage.x(p.getX()), this.stage.z(p.getZ()) - GateS8Place.CZ) < 31).toList();
   }

   private ServerPlayer one(int n) {
      List<ServerPlayer> all = this.onGround();
      return all.isEmpty() ? null : all.get(Math.floorMod(n, all.size()));
   }

   void tick() {
      this.wakes();
      if (this.rule < 0) {
         return;
      }
      GateS8Ostiary lord = this.lord();
      if (lord == null || lord.act() == GateLord.TURN) {
         this.closes(false);
         return;
      }
      int t = this.age();
      switch (this.rule) {
         case GateS8Place.LAMP -> this.lamp(lord, t);
         case GateS8Place.WIND -> this.wind(lord, t);
         case GateS8Place.BLOSSOM -> this.blossom(lord, t);
         case GateS8Place.RIDE -> this.ride(lord, t);
         case GateS8Place.SEA -> this.sea(lord, t);
         case GateS8Place.ANVIL -> this.anvil(lord, t);
         case GateS8Place.SWORDS -> this.swords(lord, t);
         default -> {
            if (t % 40 == 1) {
               double[] at = GateS8Place.door(this.rule);
               this.stage.sound(SoundEvents.CROP_BREAK, at[0], 2, at[1], 3.0F, 0.5F);
            }
         }
      }
      if (this.rule < 0) {
         return;
      }
      this.portals();
      this.creeps();
      if (t >= (lord.phase() >= 3 ? SHORT : LASTS)) {
         this.closes(false);
      }
   }

   // ------------------------------------------------------- the Lamp

   /** What its beam does now, for whoever draws it and whoever stands in it: it goes from one angle to another. */
   static int beam(boolean finds, double a, double b) {
      return (finds ? 1000000 : 0) + (int)Math.round(a + 180) * 1000 + (int)Math.round(b + 180);
   }

   /** Degrees from straight ahead of its door. */
   public static double beam(int state, double since) {
      double a = state / 1000 % 1000 - 180, b = state % 1000 - 180, k = Math.clamp(since / (state >= 1000000 ? FINDS : WANDERS), 0, 1);
      return a + (b - a) * k * k * (3 - 2 * k);
   }

   private boolean inBeam(double x, double z) {
      if (this.beam == null) {
         return false;
      }
      Vec3 door = this.door(GateS8Place.LAMP), way = GateA3Creature.way(yaw(GateS8Place.LAMP) + beam(this.beam.state(), this.beam.since(0)));
      double dx = x - door.x, dz = z - door.z, along = dx * way.x + dz * way.z;
      return along > 0 && Math.abs(dx * way.z - dz * way.x) < 1.7 + 0.04 * along;
   }

   private void lamp(GateS8Ostiary lord, int t) {
      int cycle = WANDERS + FINDS + STANDS + BURNS + (this.red() ? 0 : 20), k = t % cycle;
      double burns = WANDERS + FINDS + STANDS;
      if (k == 0 && t > 0) {
         double to = (this.stage.level.random.nextDouble() - 0.5) * 80;
         this.beam.state(beam(false, this.angle, to));
         this.angle = to;
      }
      if (k == WANDERS) {
         ServerPlayer hunter = this.one(t / cycle);
         if (hunter != null) {
            Vec3 door = this.door(GateS8Place.LAMP);
            double to = net.minecraft.util.Mth.wrapDegrees(Math.toDegrees(Math.atan2(hunter.getZ() - door.z, hunter.getX() - door.x)) - 90 - yaw(GateS8Place.LAMP));
            this.beam.state(beam(true, this.angle, to));
            this.angle = to;
         }
      }
      if (k == WANDERS + FINDS) {
         Vec3 at = this.door(GateS8Place.LAMP);
         this.stage.level.playSound(null, at.x, at.y + 4, at.z, SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 5.0F, 1.6F);
      }
      if (k >= WANDERS + FINDS && k < burns && k % 4 == 0) {
         // where it will burn, edged
         Vec3 door = this.door(GateS8Place.LAMP), way = GateA3Creature.way(yaw(GateS8Place.LAMP) + this.angle);
         GateA3Creature.lane(this.stage.level, door, way.x, way.z, 52, 4.6, 0xFF7020);
      }
      if (k == burns) {
         this.stage.sound(SoundEvents.FIRECHARGE_USE, 0, 2, GateS8Place.CZ, 5.0F, 0.6F);
         this.ridden.clear();
      }
      if (k >= burns && k < burns + BURNS) {
         for (ServerPlayer one : this.onGround()) {
            if (!this.ridden.containsKey(one.getUUID()) && this.inBeam(one.getX(), one.getZ())) {
               this.ridden.put(one.getUUID(), t);
               if (lord.burns(one, 0.9F)) {
                  one.igniteForSeconds(2);
               }
            }
         }
         Vec3 door = this.door(GateS8Place.LAMP), way = GateA3Creature.way(yaw(GateS8Place.LAMP) + this.angle);
         for (int i = 0; i < 24; i++) {
            double d = this.stage.level.random.nextDouble() * 50, off = (this.stage.level.random.nextDouble() - 0.5) * 3.6;
            this.stage.level.sendParticles(ParticleTypes.FLAME, door.x + way.x * d + way.z * off, door.y + 0.2, door.z + way.z * d - way.x * off, 1, 0, 0.1, 0, 0.03);
         }
      }
   }

   boolean lit(GateS8Ostiary lord) {
      return this.inBeam(lord.getX(), lord.getZ());
   }

   /** This place is on the round floor or right beside it. */
   boolean near(Vec3 at) {
      return Math.hypot(this.stage.x(at.x), this.stage.z(at.z) - GateS8Place.CZ) < 32;
   }

   /** The door he will come out of: the one farthest round from this hunter that still stands and is shut. It flies open for him. */
   int lights(ServerPlayer hunter) {
      double a = Math.atan2(this.stage.x(hunter.getX()), this.stage.z(hunter.getZ()) - GateS8Place.CZ), best = -1;
      int found = -1;
      for (int i = 0; i < 8; i++) {
         double off = Math.abs(net.minecraft.util.Mth.wrapDegrees(Math.toDegrees(a) - 22.5 - 45 * i));
         if (!this.fallen[i] && !this.bolted[i] && i != this.rule && off > best) {
            best = off;
            found = i;
         }
      }
      if (found >= 0) {
         int door = found;
         this.doors[door].state(COMES);
         double[] at = GateS8Place.door(door);
         this.stage.sound(SoundEvents.WOODEN_DOOR_OPEN, at[0], 4, at[1], 5.0F, 0.5F);
         this.stage.after(60, () -> {
            if (this.doors[door].state() == COMES) {
               this.doors[door].state(SHUT);
               this.stage.sound(SoundEvents.WOODEN_DOOR_CLOSE, at[0], 4, at[1], 4.0F, 0.5F);
            }
         });
      }
      return found;
   }

   // ------------------------------------------------------- the Field

   /** Somebody looks at him. */
   boolean watched(GateS8Ostiary lord) {
      for (ServerPlayer one : this.stage.hunters()) {
         Vec3 to = lord.position().add(0, lord.getBbHeight() * 0.55, 0).subtract(one.getEyePosition());
         if (to.length() < 60 && one.getLookAngle().dot(to.normalize()) > 0.62) {
            return true;
         }
      }
      return false;
   }

   // ------------------------------------------------------- the Wind

   private boolean lee(GateS8Ostiary lord, ServerPlayer one, Vec3 way) {
      double x = one.getX() - lord.getX(), z = one.getZ() - lord.getZ(), behind = x * way.x + z * way.z;
      return behind > 0 && behind < 7 && Math.abs(x * way.z - z * way.x) < 2.2;
   }

   private void wind(GateS8Ostiary lord, int t) {
      int cycle = this.red() ? 80 : 95, k = t % cycle;
      Vec3 way = inwards(GateS8Place.WIND), door = this.door(GateS8Place.WIND);
      var random = this.stage.level.random;
      if (k > 26 && k < 56 && k % 2 == 0) {
         // first it is grass and dust that go by
         for (int i = 0; i < 5; i++) {
            double d = random.nextDouble() * 40, off = (random.nextDouble() - 0.5) * 40;
            this.stage.level.sendParticles(ParticleTypes.CLOUD, door.x + way.x * d + way.z * off, door.y + 0.3 + random.nextDouble() * 2, door.z + way.z * d - way.x * off, 0, way.x, 0, way.z, 0.5);
         }
      }
      if (k == 30) {
         this.stage.sound(SoundEvents.BREEZE_INHALE, 0, 3, GateS8Place.CZ, 5.0F, 0.6F);
      }
      if (k == 56) {
         this.stage.sound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 0, 3, GateS8Place.CZ, 6.0F, 0.6F);
         for (int i = 0; i < 90; i++) {
            double d = random.nextDouble() * 50, off = (random.nextDouble() - 0.5) * 50;
            this.stage.level.sendParticles(ParticleTypes.CLOUD, door.x + way.x * d + way.z * off, door.y + 0.3 + random.nextDouble() * 3, door.z + way.z * d - way.x * off, 0, way.x, 0.05, way.z, 1.2);
         }
         for (ServerPlayer one : this.onGround()) {
            if (one.position().subtract(door).horizontalDistance() > 6 && !this.lee(lord, one, way)) {
               Fight.throwBack(one, one.getX() - way.x, one.getZ() - way.z, 5, 0.3);
            }
         }
      }
      if (k == 0 && t > 0 || t == 34) {
         // three kites: one on a hunter, two beside
         for (int i = 0; i < 3; i++) {
            ServerPlayer hunter = this.one(t / cycle + (i == 0 ? 0 : 1));
            if (hunter != null) {
               double a = random.nextDouble() * Math.PI * 2, r = i == 0 ? 0 : 3.4;
               this.dives(lord, this.stage.x(hunter.getX()) + r * Math.cos(a), this.stage.z(hunter.getZ()) + r * Math.sin(a));
            }
         }
      }
   }

   private void dives(GateS8Ostiary lord, double x, double z) {
      this.stage.prop("kite", x, 0.2, z, yaw(GateS8Place.WIND), 0).passing(44);
      Vec3 at = this.stage.world(x, 0.1, z);
      lord.marks(at, 1.9, 26, 0.7F, 0x40C0FF, () -> this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.PHANTOM_BITE, SoundSource.HOSTILE, 1.6F, 0.8F));
   }

   // ------------------------------------------------------- the Blossom

   private void plants() {
      double turn = this.stage.level.random.nextDouble() * Math.PI * 2;
      boolean end = this.lord() != null && this.lord().phase() >= 3;
      for (int i = 0; i < 3; i++) {
         double a = turn + i * Math.PI * 2 / 3, r = end ? 11 : 20;
         double x = r * Math.sin(a), z = GateS8Place.CZ + r * Math.cos(a);
         this.buds.add(this.stage.prop("bud", x, 0, z, (float)(i * 70), 0, 1.6F, 3.0F, (prop, hunter) -> this.plucks(prop)));
      }
   }

   private void plucks(FloorProp bud) {
      if (!this.buds.remove(bud)) {
         return;
      }
      this.stage.prop("bud", this.stage.x(bud.getX()), 0, this.stage.z(bud.getZ()), bud.getYRot(), 1).passing(24);
      this.stage.level.playSound(null, bud.getX(), bud.getY() + 1, bud.getZ(), SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.BLOCKS, 2.0F, 0.7F);
      this.stage.level.playSound(null, bud.getX(), bud.getY() + 1, bud.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 2.0F, 1.0F);
      this.stage.level.sendParticles(ParticleTypes.CHERRY_LEAVES, bud.getX(), bud.getY() + 2, bud.getZ(), 40, 0.8, 0.8, 0.8, 0);
      bud.discard();
   }

   private void blossom(GateS8Ostiary lord, int t) {
      if (t % 5 == 0) {
         Vec3 to = lord.position().add(0, 6, 0);
         for (FloorProp bud : this.buds) {
            // a thread from each to him
            Vec3 from = bud.position().add(0, 2, 0);
            for (int i = 0; i < 9; i++) {
               Vec3 at = from.lerp(to, (i + (t / 5 % 4) / 4.0) / 9);
               this.stage.level.sendParticles(ParticleTypes.CHERRY_LEAVES, at.x, at.y, at.z, 1, 0.1, 0.1, 0.1, 0);
            }
         }
      }
      int cycle = this.red() ? 90 : 110, k = (t + cycle - 34) % cycle;
      if (t < 34 || k != 0) {
         return;
      }
      ServerPlayer hunter = this.one(t / cycle);
      if (hunter == null) {
         return;
      }
      double a = this.stage.level.random.nextDouble() * Math.PI * 2, ux = Math.sin(a), uz = Math.cos(a), px = this.stage.x(hunter.getX()), pz = this.stage.z(hunter.getZ()) - GateS8Place.CZ;
      // back along the line to the rim
      double b = px * ux + pz * uz, far = b + Math.sqrt(Math.max(0, b * b - (px * px + pz * pz) + 29 * 29)), x = px - ux * far, z = pz - uz * far;
      float yaw = (float)Math.toDegrees(Math.atan2(uz, ux)) - 90;
      this.stage.prop("shears", x, 0, GateS8Place.CZ + z, yaw, 0).passing(64);
      Vec3 at = this.stage.world(x, 0, GateS8Place.CZ + z);
      this.stage.level.playSound(null, hunter.blockPosition(), SoundEvents.SHEEP_SHEAR, SoundSource.HOSTILE, 3.0F, 0.5F);
      for (int i = 0; i < 8; i++) {
         this.stage.after(1 + 4 * i, () -> GateA3Creature.lane(this.stage.level, at, ux, uz, 54, 3, 0xFF4070));
      }
      this.stage.after(30, () -> {
         if (this.lord() != lord || this.stage.won) {
            return;
         }
         this.stage.sound(SoundEvents.SHEEP_SHEAR, 0, 2, GateS8Place.CZ, 6.0F, 0.5F);
         this.stage.sound(SoundEvents.ANVIL_PLACE, 0, 2, GateS8Place.CZ, 3.0F, 1.4F);
         for (ServerPlayer one : this.onGround()) {
            double dx = one.getX() - at.x, dz = one.getZ() - at.z;
            if (dx * ux + dz * uz > 0 && Math.abs(dx * uz - dz * ux) < 1.8 && this.stage.y(one.getY()) < 1.6 && lord.burns(one, 1.2F)) {
               Wounds.add(one, Wounds.Kind.BLEED, lord, 1);
            }
         }
      });
   }

   /** How many buds still stand. */
   int budding() {
      return this.buds.size();
   }

   // ------------------------------------------------------- the Ride

   private void ride(GateS8Ostiary lord, int t) {
      if (t % 24 == 0) {
         double[] at = GateS8Place.door(GateS8Place.RIDE);
         this.stage.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), at[0], 4, at[1], 4.0F, new float[] {0.8F, 1.0F, 1.2F, 1.0F}[t / 24 % 4]);
         this.stage.sound(SoundEvents.HORSE_GALLOP, 0, 0, GateS8Place.CZ, 3.0F, 0.7F);
      }
      if (t < 34) {
         if (t % 5 == 0) {
            for (double r : new double[] {NEAR, WIDE}) {
               GateA3Creature.ring(this.stage.level, this.stage.world(0, 0, 0).x, this.stage.world(0, 0.1, 0).y, this.stage.world(0, 0, GateS8Place.CZ).z, r, 0xFF6A48, (int)(r * 6));
            }
         }
         return;
      }
      for (ServerPlayer one : this.onGround()) {
         double x = this.stage.x(one.getX()), z = this.stage.z(one.getZ()) - GateS8Place.CZ, r = Math.hypot(x, z), y = this.stage.y(one.getY());
         boolean inner = Math.abs(r - NEAR) < 1.5, outer = Math.abs(r - WIDE) < 1.5;
         if (!inner && !outer || y > 2.4 || t - this.ridden.getOrDefault(one.getUUID(), -100) < 24) {
            continue;
         }
         int n = inner ? GateS8Shapes.INNER : GateS8Shapes.OUTER;
         double turned = t * (inner ? INNER : OUTER);
         for (int k = 0; k < n; k++) {
            double a = Math.PI * 2 * k / n + turned, ring = inner ? NEAR : WIDE;
            if (Math.hypot(x - ring * Math.sin(a), z - ring * Math.cos(a)) < 1.5) {
               this.ridden.put(one.getUUID(), t);
               if (lord.burns(one, 0.6F)) {
                  double way = inner ? 1 : -1;
                  Fight.throwBack(one, one.getX() - Math.cos(a) * way, one.getZ() + Math.sin(a) * way, 3, 0.35);
                  this.stage.level.playSound(null, one.blockPosition(), SoundEvents.HORSE_ANGRY, SoundSource.HOSTILE, 1.4F, 0.8F);
               }
               break;
            }
         }
      }
   }

   // ------------------------------------------------------- the Sea

   /** How far before the middle a wave stands, by its time. */
   public static double front(double since) {
      return -FROM + WAVE * Math.max(0, since - RISES);
   }

   private void sea(GateS8Ostiary lord, int t) {
      int cycle = this.red() ? 134 : 146, k = (t + cycle - 30) % cycle;
      if (t < 30) {
         return;
      }
      Vec3 way = inwards(GateS8Place.SEA);
      if (k == 0 && t < (lord.phase() >= 3 ? SHORT : LASTS) - 90) {
         int gap = 3 + this.stage.level.random.nextInt(9);
         this.hits = gap;
         this.ridden.clear();
         this.thing(this.stage.prop("sea", 0, 0, GateS8Place.CZ, yaw(GateS8Place.SEA), gap)).passing(144);
         double[] at = GateS8Place.door(GateS8Place.SEA);
         this.stage.sound(SoundEvents.AMBIENT_UNDERWATER_ENTER, at[0], 2, at[1], 6.0F, 0.5F);
      }
      if (this.hits < 0) {
         return;
      }
      double front = front(k), gap = (this.hits - 7) * GateS8Shapes.SEGMENT;
      if (k > RISES && k % 10 == 0 && front < 34) {
         this.stage.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, way.x * front, 1, GateS8Place.CZ + way.z * front, 4.0F, 0.5F);
      }
      if (k <= RISES || front > 34) {
         return;
      }
      for (ServerPlayer one : this.onGround()) {
         double x = this.stage.x(one.getX()), z = this.stage.z(one.getZ()) - GateS8Place.CZ, along = x * way.x + z * way.z;
         // the shape's own right hand, as it looks along its way
         double side = x * way.z - z * way.x;
         if (!this.ridden.containsKey(one.getUUID()) && Math.abs(along - front) < 1.1 && this.stage.y(one.getY()) < 3.4 && Math.abs(side - gap) > GateS8Shapes.SEGMENT - 0.2 && !this.lee(lord, one, way)) {
            this.ridden.put(one.getUUID(), t);
            if (lord.burns(one, 1.0F)) {
               Fight.throwBack(one, one.getX() - way.x, one.getZ() - way.z, 6, 0.4);
            }
         }
      }
   }

   // ------------------------------------------------------- the Anvil

   private void anvil(GateS8Ostiary lord, int t) {
      int cycle = this.red() ? 84 : 100, k = (t + cycle - 14) % cycle;
      if (t < 14 || k > 40) {
         return;
      }
      ServerPlayer hunter = this.one(t / cycle);
      if (hunter == null) {
         return;
      }
      if (k < 40) {
         // a shadow goes with them
         if (k % 3 == 0) {
            GateA3Creature.ring(this.stage.level, hunter.getX(), this.stage.world(0, 0.12, 0).y, hunter.getZ(), 5, 0xFF7A28, 34);
         }
         if (k % 13 == 0) {
            this.stage.level.playSound(null, hunter.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 2.0F, 0.5F);
         }
         return;
      }
      double x = this.stage.x(hunter.getX()), z = this.stage.z(hunter.getZ());
      this.stage.prop("fall", x, 0, z, (float)Math.toDegrees(Math.atan2(z - GateS8Place.CZ, x)), 0).passing(70);
      this.stage.level.playSound(null, hunter.blockPosition(), SoundEvents.CHAIN_FALL, SoundSource.HOSTILE, 3.0F, 0.5F);
      this.stage.after(24, () -> {
         if (this.lord() != lord || this.stage.won) {
            return;
         }
         this.stage.sound(SoundEvents.ANVIL_LAND, x, 0, z, 6.0F, 0.5F);
         this.stage.sound(SoundEvents.DRAGON_FIREBALL_EXPLODE, x, 0, z, 3.0F, 0.6F);
         Vec3 at = this.stage.world(x, 0.2, z);
         this.stage.level.sendParticles(ParticleTypes.LAVA, at.x, at.y, at.z, 40, 3, 0.1, 3, 0);
         this.stage.level.sendParticles(ParticleTypes.POOF, at.x, at.y, at.z, 40, 3, 0.1, 3, 0.1);
         for (ServerPlayer one : this.onGround()) {
            if (Math.hypot(one.getX() - at.x, one.getZ() - at.z) < 5.1 && this.stage.y(one.getY()) < 4 && lord.burns(one, 1.6F)) {
               Fight.throwBack(one, at.x, at.z, 4, 0.4);
            }
         }
         // it does not know him
         if (Math.hypot(lord.getX() - at.x, lord.getZ() - at.z) < 6) {
            lord.hammered();
         }
      });
   }

   // ------------------------------------------------------- the Swords

   private void swords(GateS8Ostiary lord, int t) {
      int cycle = this.red() ? 21 : 26;
      if (t < 30 || (t - 30) % cycle != 0) {
         return;
      }
      ServerPlayer hunter = this.one((t - 30) / cycle);
      if (hunter == null) {
         return;
      }
      Vec3 door = this.door(GateS8Place.SWORDS), in = inwards(GateS8Place.SWORDS);
      double off = (this.stage.level.random.nextDouble() - 0.5) * 5;
      Vec3 from = door.add(in.x * 1.2 + in.z * off, hunter.getY() - door.y + 1.1, in.z * 1.2 - in.x * off), way = hunter.position().add(0, 1.1, 0).subtract(from);
      double far = Math.max(1, way.length());
      Vec3 u = way.scale(1 / far);
      float yaw = (float)Math.toDegrees(Math.atan2(u.z, u.x)) - 90;
      this.sword(from, yaw, far + 14);
      this.stage.level.playSound(null, from.x, from.y, from.z, SoundEvents.TRIDENT_RETURN, SoundSource.HOSTILE, 2.0F, 1.2F);
      for (int i = 0; i < 3; i++) {
         this.stage.after(1 + 4 * i, () -> GateA3Creature.lane(this.stage.level, new Vec3(from.x, hunter.getY(), from.z), u.x, u.z, far, 0.7, 0xFFE070));
      }
      boolean[] over = new boolean[1];
      for (int i = 0; i < (far + 14) / 2; i++) {
         double d = 2 * i;
         this.stage.after(GateS8Run.HANGS + i, () -> {
            if (over[0] || this.lord() != lord || this.stage.won) {
               return;
            }
            for (ServerPlayer one : this.onGround()) {
               double x = one.getX() - from.x, z = one.getZ() - from.z, along = x * u.x + z * u.z;
               if (along > d - 1.6 && along < d + 1.2 && Math.abs(x * u.z - z * u.x) < 0.8 && Math.abs(one.getY() + 1.1 - from.y) < 1.5) {
                  over[0] = true;
                  if (lord.sword(one, 0.5F)) {
                     // back to the one who let it out
                     Vec3 at = one.position().add(0, 1.1, 0), back = lord.position().subtract(one.position());
                     this.sword(at, (float)Math.toDegrees(Math.atan2(back.z, back.x)) - 90, Math.max(2, back.horizontalDistance()) + 0.01);
                     this.stage.after(GateS8Run.HANGS / 2 + (int)(back.horizontalDistance() / 2), lord::cut);
                  }
                  return;
               }
            }
         });
      }
   }

   /** Ticks a sword hangs in the air before it flies, two blocks a tick. */
   public static final int HANGS = 12;

   private void sword(Vec3 from, float yaw, double far) {
      this.stage.prop("sword", this.stage.x(from.x), this.stage.y(from.y), this.stage.z(from.z), yaw, (int)Math.round(far)).passing(HANGS + (int)(far / 2) + 1);
   }

   // ---------------------------------------------------------------- waking

   /** This group comes by itself. */
   void rouse(int group) {
      this.roused.add(group);
   }

   /** Never more awake than the party is meant for: the rest of a roused group come as places fall free. */
   private void wakes() {
      GateStage s = this.stage;
      if (s.age % 5 != 0 || s.won) {
         return;
      }
      for (int group = 1; group <= GateS8.GUESTS; group++) {
         if (!this.roused.contains(group) && s.group(group).stream().anyMatch(m -> !m.asleep() || s.everyone().stream().anyMatch(p -> p.distanceToSqr(m) < WAKES * WAKES && Math.abs(p.getY() - m.getY()) < 5))) {
            this.roused.add(group);
         }
      }
      // if nobody comes to them for long, they come
      this.idle = s.awake() == 0 && s.age > 600 && s.clear == GateRoll.Clear.PURGE ? this.idle + 5 : 0;
      if (this.idle > 900) {
         this.idle = 0;
         for (int group = 1; group <= 4; group++) {
            if (!this.roused.contains(group) && !s.down(group)) {
               this.roused.add(group);
               break;
            }
         }
      }
      int free = s.most() - s.awake();
      for (int group : this.roused) {
         for (FloorMob one : s.group(group)) {
            if (one.asleep() && free > 0) {
               one.rouse();
               free--;
            }
         }
      }
   }

   /** Light where the last door opens. */
   void daylight() {
      for (int z = -39; z <= -27; z += 4) {
         for (int x = -4; x <= 4; x += 4) {
            BlockState now = this.block(x, 2, z);
            if (now.isAir() || now.is(Blocks.LIGHT)) {
               this.block(x, 2, z, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 15));
            }
         }
      }
   }

   @Override
   public String toString() {
      return "GateS8Run " + Arrays.toString(this.fallen) + " rule " + this.rule;
   }

   /** The piece nearest to somebody, as its middle: x, y, z, reach. The last is the Lord's own ground. */
   static final int[][] PIECES = {{0, GateS8Place.LOW, 60, 22}, {-50, GateS8Place.MID, 42, 17}, {50, GateS8Place.MID, 42, 17}, {-54, GateS8Place.HIGH, 5, 16}, {54, GateS8Place.HIGH, 6, 16}, {0, GateS8Place.HIGH, 22, 17}, {0, 0, GateS8Place.CZ, 28}};

   int[] piece(double x, double z) {
      double wx = this.stage.x(x), wz = this.stage.z(z), best = 1e9;
      int[] found = PIECES[5];
      for (int[] one : PIECES) {
         double far = Math.hypot(one[0] - wx, one[2] - wz) - one[3];
         if (far < best) {
            best = far;
            found = one;
         }
      }
      return found;
   }

   static BlockPos place(int[] piece) {
      return new BlockPos(piece[0], piece[1], piece[2]);
   }

   ServerLevel level() {
      return this.stage.level;
   }
}
