package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/** One fight in the Crown Foundry: the hammer's clock, the gold, who wakes when, the moment and the end. */
final class Floor16Fight {
   /** Warnings are pale blue here: gold or orange would drown in the room. */
   static final int BLUE = 0xCFE6FF;
   /** Where the pillar of crowns rises. */
   static final double MX = 21, MZ = -27;
   private static final int RISES = 188, WAKES = 220;

   /** Something flying or rolling down a lane: a rod, a hoop. Its art slides it by the same numbers. */
   private static final class Shot {
      FloorMob from;
      FloorProp prop;
      double x, y, z, dx, dz, speed, length, half;
      float power;
      int age;
      final Set<UUID> struck = new HashSet<>();
   }

   /** The ways to a hunter, worked out now and then and shared by all who go to them. */
   private record Far(int[] over, int[] round, int at) {
   }

   final FloorStage stage;
   int mode = Floor16Gold.BEATING;
   private int began, beats, quiet, moment = -1, won = -1;
   private double pillarX = MX;
   private FloorProp hall, hammer, wheel, crane, crown, pillar;
   private final List<Shot> shots = new ArrayList<>();
   private final List<Floor16Mobs.Mould> casting = new ArrayList<>();
   private final Map<UUID, Integer> standing = new HashMap<>();
   private final Map<UUID, Far> ways = new HashMap<>();
   private Vec3 lastFell;

   Floor16Fight(FloorStage stage) {
      this.stage = stage;
   }

   // ---------------------------------------------------------------- the clock

   /** Ticks since the blow, counted as the art counts them. */
   int time() {
      int now = this.stage.age - this.began;
      // the art sees the hall's own clock; here it is the same one, unless the world's clock stands still (tests)
      int seen = this.hall == null ? now : (int)this.hall.since(0.0F);
      return Math.abs(seen - now) <= 2 ? seen : now;
   }

   private void turn(int mode) {
      this.mode = mode;
      this.began = this.stage.age;
      this.hall.state(mode);
      this.hammer.state(mode);
      this.wheel.state(mode);
      this.crane.state(mode);
      this.crown.state(mode + 10 * (this.beats % Floor16Crown.KINDS));
   }

   int beats() {
      return this.beats;
   }

   /** The piece of river someone stands down in, or null. */
   Floor16Gold.Piece in(net.minecraft.world.entity.Entity who) {
      if (this.stage.y(who.getY()) >= -0.2) {
         return null;
      }
      double x = this.stage.x(who.getX()), z = this.stage.z(who.getZ());
      Floor16Gold.Piece p = Floor16Gold.nearest(x, z);
      return p.off(x, z) < 4.6 ? p : null;
   }

   boolean set(Floor16Gold.Piece p) {
      return Floor16Gold.set(this.mode, p.far(), this.time());
   }

   // ---------------------------------------------------------------- it begins

   void begin() {
      FloorStage s = this.stage;
      this.hall = s.prop("hall", 0, 0, 0, 0, Floor16Gold.BEATING);
      this.hammer = s.prop("hammer", 0, Floor16Shapes.AXLE_Y, Floor16Shapes.AXLE_Z, 0, Floor16Gold.BEATING);
      this.wheel = s.prop("wheel", 0, Floor16Shapes.WHEEL_Y, Floor16Shapes.WHEEL_Z, 0, Floor16Gold.BEATING);
      this.crane = s.prop("crane", Floor16Shapes.POST_X, 0, Floor16Shapes.POST_Z, 0, Floor16Gold.BEATING);
      this.crown = s.prop("crown", 0, 0, 0, 0, Floor16Gold.BEATING);
      boolean party = s.hunters().size() >= 3;
      s.add(1, Floor16.sprue.get(), -17, 0, 29, 0);
      s.add(1, Floor16.sprue.get(), -13, 0, 29, 0);
      s.add(2, Floor16.dross.get(), -28, -0.5, -23.5, 30);
      s.add(2, Floor16.dross.get(), -14.5, -0.5, -6.8, 90);
      s.add(2, Floor16.dross.get(), -14.2, -0.5, 7.4, 60);
      if (party) {
         s.add(2, Floor16.dross.get(), -38, -0.5, -29.5, 30);
      }
      this.casts(s.add(3, Floor16.mould.get(), -18, 0, -43, -40));
      s.add(3, Floor16.sprue.get(), -22, 0, -40, -30);
      this.casts(s.add(4, Floor16.mould.get(), 22, 0, 24, 60));
      s.add(4, Floor16.dross.get(), 26, 0, 21, 60);
      s.add(4, Floor16.dross.get(), 19, 0, 27, 80);
      s.add(5, Floor16.sprue.get(), 19, 0, -46, 20);
      if (party) {
         s.add(5, Floor16.sprue.get(), 24, 0, -50, 20);
      }
      // two castings, spoiled or not, and the one who is made of the pillar
      s.owe(3);
   }

   private void casts(Floor16Mobs.Mould mould) {
      if (mould != null) {
         this.casting.add(mould);
      } else {
         this.stage.after(1, this.stage::paid);
      }
   }

   /** This mould's casting is over: {@code made} if a Sprue came of it. */
   void cast(Floor16Mobs.Mould mould, boolean made) {
      if (!this.casting.remove(mould)) {
         return;
      }
      if (made) {
         Vec3 out = mould.ahead(1.7);
         this.stage.add(0, Floor16.sprue.get(), this.stage.x(out.x), this.stage.y(mould.getY()), this.stage.z(out.z), mould.getYRot());
      }
      this.stage.paid();
   }

   /** A mould has had a hunter in it: a Sprue in their shape steps out, half cast and half as strong. */
   void copy(Floor16Mobs.Mould mould) {
      Vec3 out = mould.ahead(1.7);
      Floor16Mobs.Sprue twin = this.stage.add(0, Floor16.sprue.get(), this.stage.x(out.x), this.stage.y(mould.getY()), this.stage.z(out.z), mould.getYRot());
      if (twin != null) {
         twin.copied();
      }
   }

   // ---------------------------------------------------------------- every tick

   void tick() {
      FloorStage s = this.stage;
      if (s.won) {
         this.end();
         return;
      }
      // a mould that is gone casts nothing more
      for (Floor16Mobs.Mould mould : List.copyOf(this.casting)) {
         if (!mould.isAlive()) {
            this.cast(mould, false);
         }
      }
      int t = s.age - this.began;
      if (this.mode != Floor16Gold.HELD) {
         if (t >= Floor16Gold.BEAT || s.age == 1) {
            this.blow(Floor16Gold.BEATING, 1.0F);
            t = 0;
         }
         this.machines(t);
      }
      this.edges();
      this.burn();
      this.fly();
      if (this.moment >= 0) {
         this.play(this.moment++);
      } else if (s.age % 5 == 0) {
         this.wake();
      }
      if (s.age % 6 == 0) {
         this.sparks();
      }
   }

   private void blow(int mode, float loud) {
      FloorStage s = this.stage;
      this.beats++;
      this.turn(mode);
      s.sound(SoundEvents.ANVIL_LAND, 0, 3, 0, 5.0F * loud, 0.5F);
      s.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 0, 3, 0, 5.0F * loud, 0.5F);
      s.sound(SoundEvents.BELL_RESONATE, 0, 3, 0, 4.0F * loud, 0.6F);
      Vec3 at = s.world(0, 2.4, 0);
      Fx.ring(s.level, at.x, s.middle.getY() + 0.2, at.z, BLUE);
      Fx.shards(s.level, at.x, at.y, at.z, 60, 1.6, 0.9, 0xFFE0A0);
      s.level.sendParticles(ParticleTypes.LAVA, at.x, at.y, at.z, 24, 1.4, 0.3, 1.4, 0.0);
      // dust let go by the vault
      Vec3 up = s.world(0, 30, 0);
      s.level.sendParticles(ParticleTypes.WHITE_ASH, up.x, up.y, up.z, 160, 8, 7, 8, 0.02);
      for (ServerPlayer player : s.hunters()) {
         double x = s.x(player.getX()), z = s.z(player.getZ()), d = Math.hypot(x, z);
         if (d <= 5.2 && s.y(player.getY()) < 4) {
            float share = Math.min(0.25F, player.getHealth() / player.getMaxHealth() - 0.05F);
            if (share > 0) {
               s.hurt(player, share);
            }
            Vec3 mid = s.world(0, 0, 0);
            Fight.throwBack(player, mid.x, mid.z, 7.0, 0.45);
         }
      }
   }

   private void machines(int t) {
      FloorStage s = this.stage;
      if (t == 1) {
         // the setting runs away from the anvil
         for (int i = 1; i <= 10; i++) {
            int far = i * 6;
            s.after(far / 2, () -> {
               for (int k = 0; k < 3; k++) {
                  double a = k * 2.1 + far;
                  s.sound(SoundEvents.AMETHYST_CLUSTER_STEP, Math.cos(a) * far, 0, Math.sin(a) * far, 1.2F, 0.5F);
               }
            });
         }
      }
      if (t == Floor16Gold.RISE || t == Floor16Gold.RISE + 24 || t == Floor16Gold.RISE + 46) {
         s.sound(SoundEvents.WOODEN_TRAPDOOR_OPEN, 0, 12, -50, 3.0F, 0.5F);
         s.sound(SoundEvents.MINECART_RIDING, 0, 12, -50, 1.2F, 0.5F);
      }
      if (t == 82 || t == 107) {
         s.sound(SoundEvents.CHAIN_PLACE, t == 82 ? 0 : 0, 4, t == 82 ? 0 : 9, 1.4F, 0.8F);
      }
      if (t == 100) {
         s.sound(SoundEvents.COPPER_PLACE, 0, 4, 9, 1.2F, 1.5F);
      }
      if (t == 124) {
         s.sound(SoundEvents.TRIDENT_THROW.value(), 8, 6, -4, 1.6F, 0.7F);
      }
      if (t == 154) {
         for (int i = 0; i < 4; i++) {
            float pitch = 1.6F - i * 0.12F, loud = 2.6F - i * 0.6F;
            int n = i;
            s.after(1 + i * 4, () -> s.sound(SoundEvents.COPPER_BULB_PLACE, 40 - n, 14 - n * 3, -28 + n, loud, pitch));
         }
      }
      if (t >= Floor16Gold.RATTLE) {
         int gap = t < 136 ? 6 : t < 146 ? 4 : 2;
         if (t % gap == 0) {
            s.sound(SoundEvents.CHAIN_STEP, 0, 20, -8, 3.0F, 0.7F + (t - 124) * 0.012F);
         }
         if (t % 3 == 0) {
            Vec3 m = s.world(0, 0.15, 0);
            DeepBoss.circle(s.level, m.x, m.y, m.z, 5.0, BLUE, 44);
         }
      }
      if (t % 40 == 7) {
         s.sound(SoundEvents.LAVA_AMBIENT, -45, 2, -50, 2.6F, 0.5F);
      }
   }

   /** What each hunter hears of the gold beside them: it sets, it cracks. */
   private void edges() {
      if (this.mode == Floor16Gold.HELD) {
         return;
      }
      FloorStage s = this.stage;
      int t = this.time();
      for (ServerPlayer player : s.everyone()) {
         double x = s.x(player.getX()), z = s.z(player.getZ());
         Floor16Gold.Piece p = Floor16Gold.nearest(x, z);
         if (p.off(x, z) > 7) {
            continue;
         }
         int start = (int)Math.ceil(p.start());
         if (t == start && this.mode == Floor16Gold.BEATING) {
            s.sound(SoundEvents.LAVA_EXTINGUISH, p.x(), 0, p.z(), 0.9F, 0.5F);
            Vec3 at = s.world(p.x(), -0.2, p.z());
            s.level.sendParticles(ParticleTypes.WHITE_SMOKE, at.x, at.y, at.z, 10, 1.6, 0.05, 1.6, 0.01);
         } else if (t >= start + Floor16Gold.CRACKS && t < start + Floor16Gold.FIRM && (t - start) % 5 == 0) {
            s.sound(SoundEvents.BASALT_BREAK, p.x(), 0, p.z(), 1.0F, 0.7F + (t - start - 40) * 0.03F);
            Vec3 at = s.world(p.x(), -0.1, p.z());
            s.level.sendParticles(ParticleTypes.SMALL_FLAME, at.x, at.y, at.z, 5, 1.6, 0.05, 1.6, 0.01);
         } else if (t == start + Floor16Gold.FIRM) {
            s.sound(SoundEvents.FIRECHARGE_USE, p.x(), 0, p.z(), 0.8F, 0.6F);
         }
      }
   }

   /** Molten gold and those who stand in it. It never kills. */
   private void burn() {
      FloorStage s = this.stage;
      for (ServerPlayer player : s.hunters()) {
         Floor16Gold.Piece p = this.in(player);
         if (p == null || this.set(p)) {
            this.standing.remove(player.getUUID());
            continue;
         }
         int n = this.standing.merge(player.getUUID(), 1, Integer::sum);
         if (n % 4 == 1) {
            s.level.sendParticles(ParticleTypes.LAVA, player.getX(), player.getY() + 0.2, player.getZ(), 1, 0.2, 0, 0.2, 0);
         }
         if (n % 10 == 0 && player.getHealth() > player.getMaxHealth() * 0.2F) {
            s.hurt(player, 0.05F);
            s.sound(SoundEvents.GENERIC_BURN, s.x(player.getX()), 0, s.z(player.getZ()), 0.7F, 0.8F);
         }
      }
   }

   private void sparks() {
      FloorStage s = this.stage;
      for (ServerPlayer player : s.everyone()) {
         Floor16Gold.Piece p = Floor16Gold.PIECES.get(s.level.random.nextInt(Floor16Gold.PIECES.size()));
         Floor16Gold.Piece near = Floor16Gold.nearest(s.x(player.getX()), s.z(player.getZ()));
         for (Floor16Gold.Piece one : new Floor16Gold.Piece[] {p, near}) {
            if (!this.set(one)) {
               Vec3 at = s.world(one.x() + (s.level.random.nextDouble() - 0.5) * 5, -0.1, one.z() + (s.level.random.nextDouble() - 0.5) * 5);
               Fx.motes(s.level, at.x, at.y, at.z, 1, 0.2, 0.03, 0xFFC24A);
            }
         }
      }
   }

   // ---------------------------------------------------------------- what flies

   /** Lets something go down a lane from here, along {@code yaw}: blocks a tick, how far, how wide. */
   void shoot(FloorMob from, String shape, double x, double y, double z, float yaw, double speed, double length, double wide, float power) {
      Shot one = new Shot();
      double a = Math.toRadians(yaw);
      one.from = from;
      one.x = this.stage.x(x);
      one.y = this.stage.y(y);
      one.z = this.stage.z(z);
      one.dx = -Math.sin(a);
      one.dz = Math.cos(a);
      one.speed = speed;
      one.length = length;
      one.half = wide / 2;
      one.power = power;
      one.prop = this.stage.prop(shape, one.x, one.y, one.z, yaw, 0).passing((int)(length / speed) + 40);
      this.shots.add(one);
   }

   private void fly() {
      for (Shot one : List.copyOf(this.shots)) {
         double p = ++one.age * one.speed;
         if (p > one.length || one.from.isRemoved()) {
            this.shots.remove(one);
            if (!one.prop.isRemoved()) {
               one.prop.state(1 + (int)(Math.min(p, one.length) * 10));
            }
            continue;
         }
         for (ServerPlayer player : this.stage.hunters()) {
            double x = this.stage.x(player.getX()) - one.x, z = this.stage.z(player.getZ()) - one.z, along = x * one.dx + z * one.dz, side = Math.abs(x * one.dz - z * one.dx);
            if (side > one.half + 0.3 || along < p - one.speed - 0.4 || along > p + 0.4 || Math.abs(this.stage.y(player.getY()) - one.y) > 2.4 || !one.struck.add(player.getUUID())) {
               continue;
            }
            float before = Combat.posture(one.from);
            boolean held = Combat.staggered(one.from);
            if (Fight.hurt(player, one.from.damageSources().mobAttack(one.from), one.from.power(one.power))) {
               // along its way, not away from who sent it
               Fight.throwBack(player, player.getX() - one.dx, player.getZ() - one.dz, Fight.blocks(one.from) * 0.8, 0.36);
            } else if (Combat.posture(one.from) > before || !held && Combat.staggered(one.from)) {
               // turned aside: it falls where it is
               this.shots.remove(one);
               one.prop.state(1 + (int)(p * 10));
               break;
            }
         }
      }
   }

   /** Warns of a lane: two lines of light along its edges. */
   void lane(double x, double y, double z, float yaw, double length, double wide) {
      ParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(BLUE).toVector3f(), 1.5F);
      double a = Math.toRadians(yaw), dx = -Math.sin(a), dz = Math.cos(a), shift = this.stage.level.random.nextDouble() * 0.7;
      for (ServerPlayer player : this.stage.everyone()) {
         for (int side = -1; side <= 1; side += 2) {
            for (double d = 0.8 + shift; d <= length; d += 0.7) {
               this.stage.level.sendParticles(player, dust, true, x + dx * d + dz * side * wide / 2, y + 0.15, z + dz * d - dx * side * wide / 2, 1, 0, 0, 0, 0);
            }
         }
      }
   }

   /** Gold that lands here in {@code ticks} and then lies burning; {@code drop} shows it in the air first. */
   void spill(double x, double y, double z, int ticks, boolean drop, double radius) {
      this.stage.prop("puddle", this.stage.x(x), this.stage.y(y), this.stage.z(z), (float)(this.stage.level.random.nextInt(8) * 45), drop ? ticks : -ticks).size((float)(radius / 1.4)).passing(ticks + 66);
   }

   // ---------------------------------------------------------------- the way to a hunter

   /** Where a creature should walk to next to come to this hunter: over the gold or {@code round} it. Null if there is no way. */
   Vec3 way(FloorMob mob, ServerPlayer hunter, boolean round) {
      double x = this.stage.x(hunter.getX()), z = this.stage.z(hunter.getZ());
      Far far = this.ways.get(hunter.getUUID());
      if (far == null || this.stage.age - far.at >= 20 || this.stage.age < far.at) {
         far = new Far(Floor16Room.Ways.from(x, z, false), Floor16Room.Ways.from(x, z, true), this.stage.age);
         this.ways.put(hunter.getUUID(), far);
      }
      double[] to = Floor16Room.Ways.step(round ? far.round : far.over, this.stage.x(mob.getX()), this.stage.z(mob.getZ()), 6);
      return to == null ? null : this.stage.world(to[0], to[1], to[2]);
   }

   // ---------------------------------------------------------------- who wakes when

   private int awake() {
      int n = 0;
      for (int group = 0; group <= 5; group++) {
         n += (int)this.stage.group(group).stream().filter(m -> !m.asleep()).count();
      }
      return n;
   }

   private void rouse(int group, boolean when) {
      List<FloorMob> all = this.stage.group(group);
      int most = 6 + Math.clamp(this.stage.hunters().size() - 1, 0, 3);
      if (when && !all.isEmpty() && all.stream().anyMatch(FloorMob::asleep) && this.awake() + all.size() <= most) {
         this.stage.wake(group);
         this.quiet = 0;
      }
   }

   private interface Where {
      boolean at(double x, double z);
   }

   private boolean someone(Where where) {
      return this.stage.everyone().stream().anyMatch(p -> where.at(this.stage.x(p.getX()), this.stage.z(p.getZ())));
   }

   /** North of the inflow, the ring and the outflow. */
   static boolean yard(double x, double z) {
      double[][] line = {{-64, -56}, {-45, -54}, {-43, -40}, {-35, -28}, {-22, -20}, {-12, -13}, {0, -19}, {13, -12}, {18, 3}, {28, 9}, {44, 9}, {64, 13}};
      for (int i = 0; i + 1 < line.length; i++) {
         if (x <= line[i + 1][0]) {
            return z < line[i][1] + (line[i + 1][1] - line[i][1]) * (x - line[i][0]) / (line[i + 1][0] - line[i][0]) - 2;
         }
      }
      return false;
   }

   private void wake() {
      FloorStage s = this.stage;
      boolean lookers = s.hunters().isEmpty() && !s.everyone().isEmpty();
      this.rouse(1, s.near(-15, 29, 11));
      this.rouse(2, this.someone((x, z) -> x < -14 && z < 6 && !yard(x, z)));
      this.rouse(3, this.someone((x, z) -> x < 8 && yard(x, z)));
      this.rouse(4, s.down(3) && s.down(1) && s.down(2) && !lookers || s.near(22, 24, 11));
      // nobody is left over: after a quiet while the nearest group comes by itself
      boolean before = false;
      for (int group = 0; group <= 4; group++) {
         before |= !s.down(group);
      }
      this.quiet = this.awake() == 0 ? this.quiet + 5 : 0;
      if (before && !lookers && this.quiet >= 500 && this.someone((x, z) -> z < 37)) {
         int best = 0;
         double least = 1e9;
         for (int group = 1; group <= 4; group++) {
            for (FloorMob mob : s.group(group)) {
               for (ServerPlayer player : s.everyone()) {
                  if (mob.distanceToSqr(player) < least) {
                     least = mob.distanceToSqr(player);
                     best = group;
                  }
               }
            }
         }
         this.rouse(best, best > 0);
      }
      // the moment: everyone before is down, the hammer hangs, and somebody is there to see it. Whoever only looks round sees it at once
      int t = s.age - this.began;
      boolean near = s.near(MX, MZ, 16), hangs = t >= Floor16Gold.UP && t < Floor16Gold.FALL - 4;
      if (this.moment == -1 && (lookers && near || !before && this.awake() == 0 && hangs && (near || this.quiet >= 500))) {
         this.moment = 0;
      }
   }

   // ---------------------------------------------------------------- the moment

   private void play(int m) {
      FloorStage s = this.stage;
      if (m == 0) {
         this.turn(Floor16Gold.HELD);
         // it does not rise through anybody
         this.pillarX = s.near(MX, MZ, 2.6) ? MX + 3 : MX;
         this.pillar = s.prop("pillar", this.pillarX, 0, MZ, 0, this.pillarX > MX ? 1 : 0);
      }
      double x = this.pillarX, z = MZ;
      if (m == 24) {
         s.sound(SoundEvents.COPPER_BULB_PLACE, x + 14, 12, z - 2, 2.4F, 1.5F);
      }
      if (m > 28 && m < 60 && m % 5 == 0) {
         s.sound(SoundEvents.CHAIN_STEP, x + (60 - m) * 0.4, 0, z, 1.6F, 1.2F);
      }
      if (m >= 52 && m < 70 && m % (m < 60 ? 3 : 2) == 0) {
         s.sound(SoundEvents.COPPER_STEP, x, 0, z, 1.4F, 1.3F + (m - 52) * 0.03F);
      }
      for (int i = 1; i < Floor16Shapes.STACK; i++) {
         if ((int)Math.ceil(Floor16Shapes.settles(i)) == m) {
            s.sound(SoundEvents.COPPER_BULB_TURN_ON, x, i * 0.3, z, 2.2F, 0.7F + i * 0.028F);
            if (i == Floor16Shapes.STACK - 1) {
               s.sound(SoundEvents.HEAVY_CORE_PLACE, x, 8, z, 2.4F, 1.4F);
            }
         }
      }
      if (m >= 174 && m < RISES && m % 2 == 0) {
         s.sound(SoundEvents.CHAIN_PLACE, x, (m - 174) * 0.6, z, 1.8F, 1.2F + (m - 174) * 0.04F);
      }
      if (m == RISES) {
         Floor16Mobs.Refused giant = s.add(0, Floor16.refused.get(), x, 0, z, 0);
         if (giant != null) {
            giant.lookAtHunter();
         }
         s.paid();
         s.after(2, () -> this.pillar.discard());
         for (int i = 0; i < 6; i++) {
            float pitch = 1.0F + i * 0.1F;
            s.after(i * 3, () -> s.sound(SoundEvents.CHAIN_PLACE, x, 2, z, 2.4F, pitch));
         }
      }
      if (m >= WAKES) {
         this.moment = -2;
         this.blow(Floor16Gold.AGAIN, 1.5F);
         s.wake(5);
         this.string();
      }
   }

   /** One low string for as long as the giant stands. */
   private void string() {
      if (!this.stage.won && this.stage.group(0).stream().anyMatch(Floor16Mobs.Refused.class::isInstance)) {
         this.stage.sound(SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), MX, 4, MZ, 6.0F, 0.5F);
         this.stage.sound(SoundEvents.NOTE_BLOCK_BASS.value(), MX, 4, MZ, 5.0F, 0.5F);
         this.stage.after(56, this::string);
      }
   }

   // ---------------------------------------------------------------- the end

   /** Where the last one fell: its crown rolls from there. */
   void fell(FloorMob mob) {
      this.lastFell = mob.position();
   }

   void won() {
      this.won = 0;
      this.shots.clear();
      this.turn(Floor16Gold.OVER);
      FloorStage s = this.stage;
      double x = this.lastFell == null ? MX : Math.clamp(s.x(this.lastFell.x), -60.0, 60.0), z = this.lastFell == null ? MZ : Math.clamp(s.z(this.lastFell.z), -60.0, 60.0);
      // where it starts from is told by its state: its place is the floor's middle
      s.prop("last", 0, 0, 0, 0, (int)Math.round(x + 100) * 1000 + (int)Math.round(z + 100));
      s.sound(SoundEvents.ANVIL_LAND, 0, 3, 0, 1.6F, 0.5F);
   }

   private void end() {
      FloorStage s = this.stage;
      int m = this.won++;
      if (m < 60 && m % 14 == 0) {
         s.sound(SoundEvents.MINECART_RIDING, 0, 14, -50, 1.6F, 0.8F - m * 0.006F);
      }
      if (m > 10 && m < 84 && m % 6 == 0) {
         s.sound(SoundEvents.COPPER_STEP, 2, 0, 11, 1.0F, 1.5F);
      }
      switch (m) {
         case 86 -> s.sound(SoundEvents.CHAIN_PLACE, 1.5, 1, 11, 1.4F, 0.8F);
         case 124 -> s.sound(SoundEvents.CALCITE_PLACE, 0, 4, 9, 1.6F, 1.5F);
         case 236 -> s.sound(SoundEvents.COPPER_BULB_TURN_ON, 8, -2, -5, 0.9F, 1.5F);
         default -> {
            if (m > 190 && m < 232 && m % 4 == 0) {
               s.sound(SoundEvents.CHAIN_STEP, 8, 1 - (m - 190) * 0.1, -5, 1.3F, 0.9F);
            }
         }
      }
   }
}
