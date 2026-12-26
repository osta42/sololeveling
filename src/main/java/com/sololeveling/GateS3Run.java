package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** One party's sea (docs/gates/s3-parted-sea.md, section 3): how wide each part is held, what its skin does, the Breath, the lamp in the wall, the valve, and the lanes of everything that comes out of it. */
final class GateS3Run {
   private static final Map<FloorStage, GateS3Run> ALL = new WeakHashMap<>();
   static final int ORANGE = 0xFF7A1E, FOAM = 0xD0F4EC;
   final GateStage stage;
   final int a;
   final FloorProp[] part = new FloorProp[GateS3Sea.PARTS];
   FloorProp lamp, weir, shot, pump, small;
   final List<FloorProp> falseLamps = new ArrayList<>();
   /** The small helmet has been found: two lamps go along from now on. */
   boolean child;
   private final Map<UUID, Integer> taken = new HashMap<>();
   private final List<Lane> lanes = new ArrayList<>();
   private final int[] breath = {200, 300, 400, 500, 0};
   private double lampZ = 66;
   private int lampWait;
   private final Set<Integer> lampSeen = new HashSet<>();
   private int turns, turnedAt = -1000, stiff, wheel;
   private double pumped;

   private GateS3Run(GateStage stage) {
      this.stage = stage;
      this.a = stage.arrangement;
   }

   static GateS3Run of(FloorStage stage) {
      return stage instanceof GateStage gate ? ALL.computeIfAbsent(stage, s -> new GateS3Run(gate)) : null;
   }

   // ---------------------------------------------------------------- the caps

   /** The cap of the sea at this place, now. */
   double cap(double z) {
      return this.capOf(GateS3Sea.slice(z));
   }

   private double capOf(int slice) {
      FloorProp p = this.part[GateS3Sea.part(slice)];
      return p == null ? GateS3Sea.OPEN : GateS3Sea.cap(p.state(), p.since(0.0F), slice);
   }

   /** Where the skin stands now, at the bed. */
   double edge(int side, double z) {
      return GateS3Sea.edge(this.a, side, z, this.cap(z));
   }

   /** The same at a height over the bed: it leans out, and at the top in. */
   double skin(int side, double z, double y) {
      return this.edge(side, z) + side * GateS3Sea.lean(z, y - GateS3Sea.bed(z));
   }

   double middle(double z) {
      return GateS3Sea.middle(this.a, z);
   }

   /** What one stands on there: banks and stairs counted. */
   double ground(double x, double z) {
      return GateS3Place.ground(this.a, (int)Math.round(x), (int)Math.round(z));
   }

   /** A part of the sea moves, from where it is, to this cap. */
   void move(int part, int cap, int ticks, boolean follow) {
      int from = (int)Math.round(this.capOf(GateS3Sea.first(part)));
      this.part[part].state(GateS3Sea.pack(from, cap, ticks, follow));
   }

   /** This part is on its way, or began to move less than a second ago. */
   boolean moving(int part) {
      FloorProp p = this.part[part];
      return p != null && p.since(0.0F) < Math.max(20, (p.state() >> 12 & 255) * 5) && (p.state() & 63) != (p.state() >> 6 & 63);
   }

   boolean shut(int part) {
      FloorProp p = this.part[part];
      return p != null && (p.state() >> 6 & 63) == 0;
   }

   /** On the west side the sea goes round the ship or the reef there, and in the second arrangement the ship stands before the east wall: nothing comes out of it. */
   boolean open(int side, double z) {
      return side > 0 ? GateS3Place.front(this.a, z) > 100 : GateS3Sea.round(this.a, z) < 0;
   }

   /** How far to that side one can go on the road: to the skin, or to the ship's planks. */
   double limit(int side, double z) {
      if (this.open(side, z)) {
         return this.edge(side, z);
      }
      if (side > 0) {
         return Math.min(this.edge(1, z), GateS3Place.front(this.a, z));
      }
      return this.a == 0 ? Math.max(this.edge(side, z), GateS3Place.SHIP + 7.6) : Math.max(this.edge(side, z), GateS3Sea.middle(1, z) - GateS3Sea.half(z) + 1.5);
   }

   /** The part whose terrace this is, for the breath and for where a creature may go; 4 is the Lamp Floor. */
   static int zone(double z) {
      return z > 58 ? 0 : z > 22 ? 1 : z > -12 ? 2 : z > -45 ? 3 : 4;
   }

   static double north(int zone) {
      return zone == 4 ? -100 : GateS3Sea.TERRACES[zone][0];
   }

   static double south(int zone) {
      return zone == 4 ? -55 : GateS3Sea.TERRACES[zone][1];
   }

   // ---------------------------------------------------------------- lanes

   /** Something that goes along the ground after a warning. */
   private static final class Lane {
      Mob by;
      double x, z, y, dx, dz, length, wide, speed;
      float power;
      int left, run;
      final Set<UUID> hit = new HashSet<>();
   }

   /** Draws a lane on the ground from here, this way: it fills in so many ticks, then goes. */
   FloorProp lane(double x, double y, double z, float yaw, double length, double wide, int ticks) {
      return this.stage.prop("lane", x, y + 0.06, z, yaw, (int)Math.min(255, wide * 10) | (int)Math.min(255, length * 4) << 8 | Math.min(255, ticks) << 16).passing(ticks + 4);
   }

   static float yaw(double dx, double dz) {
      return (float)Math.toDegrees(Mth.atan2(dz, dx)) - 90.0F;
   }

   /** Called fish, and what gunports throw: a lane right over the road from one wall, a warning, then it goes along. It is no creature. */
   void called(Mob by, int side, double z, Vec3 at, int warn, boolean ball, double wide, float power) {
      double x = this.limit(side, z) + side * 0.4;
      double tx = at == null ? this.limit(-side, z) : this.stage.x(at.x), tz = at == null ? z : this.stage.z(at.z);
      double dx = tx - x, dz = tz - z, l = Math.max(0.1, Math.hypot(dx, dz));
      dx /= l;
      dz /= l;
      if (side * dx > -0.35) {
         dx = -side * 0.94;
         dz = Math.copySign(0.34, dz);
      }
      double far = 0;
      while (far < 62) {
         double px = x + dx * (far + 1), pz = z + dz * (far + 1);
         if (far > 4 && (px - this.limit(-side, pz)) * side < 0) {
            break;
         }
         far++;
      }
      Lane lane = new Lane();
      lane.by = by;
      lane.x = x;
      lane.z = z;
      lane.y = this.ground(this.middle(z), z);
      lane.dx = dx;
      lane.dz = dz;
      lane.length = far;
      lane.wide = wide;
      lane.speed = ball ? 1.4 : 0.9;
      lane.power = power;
      lane.left = warn;
      this.lanes.add(lane);
      float yaw = yaw(dx, dz);
      this.lane(x, lane.y, z, yaw, far, wide, warn);
      this.stage.prop("needle", x, lane.y, z, yaw, warn | (int)far << 8 | (ball ? 1 << 16 : 0)).passing(warn + (int)(far / lane.speed) + 6);
      if (ball) {
         this.stage.sound(SoundEvents.BARREL_OPEN, x, lane.y + 2, z, 2.0F, 0.5F);
      } else {
         this.stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, x, lane.y + 1, z, 1.6F, 1.8F);
      }
   }

   private void lanes() {
      for (Lane lane : List.copyOf(this.lanes)) {
         if (!lane.by.isAlive() && !(lane.by instanceof GateLord) || this.stage.won) {
            this.lanes.remove(lane);
            continue;
         }
         if (lane.left > 0) {
            lane.left--;
            if (lane.left % 3 == 0) {
               this.dust(ParticleTypes.SPLASH, lane.x, lane.y + 1, lane.z, 8, 0.4);
            }
            if (lane.left == 0) {
               this.stage.sound(lane.speed > 1 ? SoundEvents.GENERIC_EXPLODE.value() : SoundEvents.TRIDENT_THROW.value(), lane.x, lane.y + 1, lane.z, 1.6F, lane.speed > 1 ? 1.3F : 1.8F);
            }
            continue;
         }
         double far = ++lane.run * lane.speed;
         Vec3 at = this.stage.world(lane.x + lane.dx * far, lane.y, lane.z + lane.dz * far);
         for (ServerPlayer player : this.stage.hunters()) {
            double px = player.getX() - at.x, pz = player.getZ() - at.z, along = px * lane.dx + pz * lane.dz, off = Math.abs(px * lane.dz - pz * lane.dx);
            if (Math.abs(along) < lane.speed + 0.4 && off < lane.wide * 0.5 + 0.35 && player.getY() - at.y < 2.0 && player.getY() - at.y > -1.5 && lane.hit.add(player.getUUID())
               && Fight.hurt(player, lane.by.damageSources().mobAttack(lane.by), (float)lane.by.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) * lane.power)) {
               Fight.throwBack(player, player.getX() - lane.dx, player.getZ() - lane.dz, 2.5, 0.3);
            }
         }
         if (far >= lane.length) {
            this.dust(ParticleTypes.SPLASH, lane.x + lane.dx * far, lane.y + 1, lane.z + lane.dz * far, 20, 0.5);
            this.lanes.remove(lane);
         }
      }
   }

   void dust(ParticleOptions what, double x, double y, double z, int count, double spread) {
      Vec3 at = this.stage.world(x, y, z);
      this.stage.level.sendParticles(what, at.x, at.y, at.z, count, spread, spread, spread, 0.05);
   }

   /** Foam along the ground where a wall of this part will stop. */
   void foam(int part, int cap, int ticks) {
      for (int k = GateS3Sea.first(part); k < GateS3Sea.first(part + 1); k += 16) {
         this.stage.prop("foamline", 0, GateS3Sea.UP[part], GateS3Sea.AT[part], 0, k | cap + 5 << 6 | Math.min(255, ticks) << 12).passing(ticks + 10);
      }
   }

   // ---------------------------------------------------------------- every tick

   void tick() {
      if (this.part[0] == null) {
         return;
      }
      this.lanes();
      if (this.stiff > 0) {
         this.stiff--;
      }
      if (!this.stage.won) {
         this.skin();
         if (this.stage.age % 2 == 0) {
            this.others();
         }
         this.breathe();
         this.guide();
         this.pumping();
      }
      this.air();
   }

   /** The current takes whoever touches a wall and throws them back on the road. It never holds them. */
   private void skin() {
      for (ServerPlayer player : this.stage.everyone()) {
         if (player.isSpectator() || player.isCreative()) {
            continue;
         }
         double x = this.stage.x(player.getX()), y = this.stage.y(player.getY()), z = this.stage.z(player.getZ());
         if (z > 97.5 || z < -112 || y < -4) {
            continue;
         }
         int cool = this.taken.merge(player.getUUID(), -1, (had, one) -> Math.max(0, had - 1));
         cool = Math.max(0, cool);
         double west = this.skin(-1, z, y), east = this.skin(1, z, y);
         if (this.edge(1, z) - this.edge(-1, z) < 4) {
            // the road has closed over this place
            this.carry(player);
            continue;
         }
         double in = Math.max(west - x, x - east);
         if (in < -0.5) {
            continue;
         }
         int side = x - east > west - x ? 1 : -1;
         if (in > 3.0) {
            Vec3 at = this.stage.world(this.middle(z), this.ground(this.middle(z), z) + 0.1, z);
            this.set(player, at, player.getYRot());
            this.stage.hurt(player, 0.05F);
            this.taken.put(player.getUUID(), 20);
            continue;
         }
         player.stopRiding();
         player.fallDistance = 0.0F;
         if (cool <= 0) {
            this.taken.put(player.getUUID(), 20);
            Vec3 from = this.stage.world(x + side * 4.0, y, z);
            Fight.throwBack(player, from.x, from.z, 5.0, 0.32);
            this.stage.hurt(player, 0.03F);
            this.stage.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, x, y + 1, z, 1.2F, 0.7F);
            this.dust(ParticleTypes.SPLASH, x + side * 0.4, y + 1, z, 30, 0.5);
         } else {
            Vec3 v = player.getDeltaMovement();
            player.setDeltaMovement(-side * Math.max(0.25, Math.abs(v.x)), Math.max(v.y, 0.0), v.z);
            player.hurtMarked = true;
         }
      }
   }

   /** Whoever the closing road would shut in is carried down to the Lamp Floor. */
   void carry(ServerPlayer player) {
      double spread = (player.getId() % 5 - 2) * 1.2;
      this.set(player, this.stage.world(spread, 0.1, -58), 180.0F);
      this.taken.put(player.getUUID(), 20);
      this.stage.sound(SoundEvents.AMBIENT_UNDERWATER_EXIT, spread, 1, -58, 1.5F, 0.8F);
      this.dust(ParticleTypes.SPLASH, spread, 1, -58, 40, 0.6);
   }

   void set(ServerPlayer player, Vec3 at, float yaw) {
      player.stopRiding();
      player.setDeltaMovement(Vec3.ZERO);
      player.fallDistance = 0.0F;
      player.teleportTo(this.stage.level, at.x, at.y, at.z, yaw, player.getXRot());
   }

   /** Shadows, pets, walkers of ours: pushed out, never hurt. */
   private void others() {
      Vec3 low = this.stage.world(-60, -4, -112), high = this.stage.world(60, 70, 97);
      for (LivingEntity one : this.stage.level.getEntitiesOfClass(LivingEntity.class, new AABB(low, high), e -> !(e instanceof ServerPlayer) && e.isAlive())) {
         if (one instanceof FloorMob ours && (ours.asleep() || ours.isNoGravity() || ours instanceof GateLord)) {
            continue;
         }
         double x = this.stage.x(one.getX()), y = this.stage.y(one.getY()), z = this.stage.z(one.getZ()), half = one.getBbWidth() * 0.5;
         if (this.edge(1, z) - this.edge(-1, z) < 4) {
            Vec3 at = this.stage.world(0, 0.1, -60);
            one.teleportTo(at.x, at.y, at.z);
            continue;
         }
         double in = Math.max(this.skin(-1, z, y) - x, x - this.skin(1, z, y)) + half;
         if (in > 0) {
            int side = x > this.middle(z) ? 1 : -1;
            if (in > 4) {
               Vec3 at = this.stage.world(this.middle(z), this.ground(this.middle(z), z) + 0.1, z);
               one.teleportTo(at.x, at.y, at.z);
            } else {
               one.setDeltaMovement(-side * 0.4, one.getDeltaMovement().y, one.getDeltaMovement().z);
               one.hurtMarked = true;
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Breath

   /** While hunters fight on a terrace, its part breathes. */
   private void breathe() {
      if (this.stage.clear == GateRoll.Clear.HOLD) {
         return;
      }
      for (int p = 0; p < 4; p++) {
         if (this.shut(p) || --this.breath[p] > 0) {
            continue;
         }
         int zone = p;
         boolean there = this.stage.everyone().stream().anyMatch(h -> this.stage.z(h.getZ()) < 98 && zone(this.stage.z(h.getZ())) == zone);
         if (!there) {
            this.breath[p] = 60;
            continue;
         }
         boolean late = this.stage.timeLeft() >= 0 && this.stage.timeLeft() < 20 * 60 * 10;
         int to = this.stage.red || late ? 17 : 19;
         this.breath[p] = this.stage.red ? 480 : 760;
         this.breath(p, to, 120);
      }
   }

   /** One breath of a part: heard, foam where it will come to, in, held, out again. */
   void breath(int p, int to, int held) {
      double z = GateS3Sea.AT[p], y = GateS3Sea.UP[p] + 6;
      this.stage.sound(SoundEvents.BREEZE_INHALE, this.middle(z), y, z, 6.0F, 0.5F);
      this.foam(p, to, 100);
      this.stage.after(40, () -> {
         if (!this.shut(p) && !this.stage.won) {
            this.part[p].state(GateS3Sea.pack(24, to, 60, false));
         }
      });
      this.stage.after(100 + held, () -> {
         if (!this.shut(p) && !this.stage.won) {
            this.stage.sound(SoundEvents.BREEZE_IDLE_AIR, this.middle(z), y, z, 5.0F, 0.5F);
            this.part[p].state(GateS3Sea.pack(to, p == 4 ? this.floor(1) : GateS3Sea.OPEN, 80, false));
         }
      });
   }

   /** This terrace is held narrow now: swimmers have a shorter way. */
   boolean narrow(double z) {
      return this.cap(z) < 22;
   }

   /** How wide the Lamp Floor is held in each of his phases. */
   int floor(int phase) {
      return this.stage.red ? new int[]{27, 20, 14}[Math.min(3, phase) - 1] : new int[]{30, 23, 16}[Math.min(3, phase) - 1];
   }

   // ---------------------------------------------------------------- the lamp in the wall

   /** What the lamp's shape is told: from where to where along the road, which wall, how it looks, how long it takes. */
   static int lampState(double from, double to, int side, boolean child, boolean white, boolean hidden, int ticks) {
      return (int)Math.clamp(from + 118, 0, 255) | (int)Math.clamp(to + 118, 0, 255) << 8 | (side < 0 ? 1 << 16 : 0) | (child ? 1 << 17 : 0) | (white ? 1 << 18 : 0) | (hidden ? 1 << 19 : 0) | Math.min(255, ticks / 2) << 20;
   }

   double lampAt() {
      return this.lampZ;
   }

   void lamp(double to, int ticks, boolean white, boolean hidden) {
      this.lamp.state(lampState(this.lampZ, to, 1, this.child, white, hidden, ticks));
      this.lampZ = to;
      this.lampWait = ticks;
   }

   /** Ahead of the first of them, in the east wall. After each terrace it stops and turns to them. */
   private void guide() {
      if (this.lampWait > 0) {
         this.lampWait--;
         return;
      }
      if (this.stage.lord() != null && this.stage.clear != GateRoll.Clear.HUNT || this.stage.lord() instanceof GateS3Fathom f && !f.walled()) {
         return;
      }
      double first = this.stage.everyone().stream().mapToDouble(h -> this.stage.z(h.getZ())).min().orElse(102);
      if (first > 88) {
         return;
      }
      double to = Math.max(-92, 6 * Math.floor((first - 12) / 6.0));
      int zone = zone(this.lampZ);
      if (zone < 4 && this.stage.clear == GateRoll.Clear.PURGE && to < north(zone) - 3 && this.lampSeen.add(zone)) {
         // it stops, turns to the hunters, and goes on
         this.lamp(this.lampZ, 60, true, false);
         return;
      }
      if (to < this.lampZ - 5) {
         this.lamp(to, (int)Math.clamp((this.lampZ - to) * 4, 60, 400), false, false);
      }
   }

   // ---------------------------------------------------------------- the valve

   /** Somebody turns, or strikes, the wheel on the Shot. */
   void valve(ServerPlayer hunter) {
      if (this.stage.won) {
         return;
      }
      GateS3Fathom lord = this.stage.lord() instanceof GateS3Fathom f ? f : null;
      if (this.stiff > 0 && (lord == null || lord.phase() < 3)) {
         this.stage.sound(SoundEvents.IRON_TRAPDOOR_OPEN, 0, 2, -66, 0.8F, 0.5F);
         return;
      }
      this.shot.state(++this.wheel);
      this.stage.sound(SoundEvents.CHAIN_STEP, 0, 2, -66, 1.5F, 0.6F);
      this.stage.sound(SoundEvents.FIRE_EXTINGUISH, 0, 2, -66, 0.5F, 0.6F);
      this.turns = this.stage.age - this.turnedAt > 80 ? 1 : this.turns + 1;
      this.turnedAt = this.turns == 1 ? this.stage.age : this.turnedAt;
      if (this.turns >= 3) {
         this.turns = 0;
         this.turnedAt = -1000;
         if (lord != null && lord.phase() < 3) {
            this.stiff = 900;
            this.stage.sound(SoundEvents.PISTON_CONTRACT, 0, 2, -66, 2.0F, 0.5F);
            this.dust(ParticleTypes.CLOUD, 0, 2, -66, 20, 0.4);
            lord.choke();
         }
      }
   }

   // ---------------------------------------------------------------- sound and air

   /** The gate's heartbeat. */
   private void pumping() {
      GateS3Fathom lord = this.stage.lord() instanceof GateS3Fathom f ? f : null;
      int phase = lord == null ? 1 : lord.phase();
      double every = phase == 1 ? 60 : phase == 2 ? 45 : 30 + 8 * Math.sin(this.stage.age * 0.07);
      this.pumped += 1 / every;
      if (this.pumped < 1) {
         return;
      }
      this.pumped = 0;
      this.stroke(1.0F);
   }

   void stroke(float loud) {
      for (ServerPlayer player : this.stage.watchers()) {
         float near = this.stage.z(player.getZ()) > 90 || this.stage.lord() != null && player.distanceTo(this.stage.lord()) < 20 ? 0.9F : 0.4F;
         player.playNotifySound(SoundEvents.PISTON_EXTEND, net.minecraft.sounds.SoundSource.AMBIENT, near * loud, 0.5F);
      }
      this.stage.after(8, () -> {
         for (ServerPlayer player : this.stage.watchers()) {
            player.playNotifySound(SoundEvents.FIRE_EXTINGUISH, net.minecraft.sounds.SoundSource.AMBIENT, 0.12F * loud, 0.4F);
         }
      });
   }

   private void air() {
      int age = this.stage.age;
      if (age % 90 == 1 && !this.stage.won) {
         for (ServerPlayer player : this.stage.watchers()) {
            double z = this.stage.z(player.getZ()), x = this.stage.x(player.getX());
            float near = z > 97 ? 0.2F : Math.min(Math.abs(x - this.edge(-1, z)), Math.abs(this.edge(1, z) - x)) < 8 ? 0.7F : 0.35F;
            player.playNotifySound(SoundEvents.AMBIENT_UNDERWATER_LOOP, net.minecraft.sounds.SoundSource.AMBIENT, near, 0.7F);
            player.playNotifySound(SoundEvents.WEATHER_RAIN, net.minecraft.sounds.SoundSource.AMBIENT, near * 0.3F, 0.5F);
         }
      }
      if (age % 1100 == 700 && !this.stage.won) {
         for (ServerPlayer player : this.stage.watchers()) {
            player.playNotifySound(age % 2200 == 700 ? SoundEvents.ELDER_GUARDIAN_AMBIENT : SoundEvents.AMBIENT_UNDERWATER_LOOP_ADDITIONS_RARE, net.minecraft.sounds.SoundSource.AMBIENT, 0.5F, 0.5F);
         }
      }
      if (age % 6 != 0) {
         return;
      }
      for (ServerPlayer player : this.stage.watchers()) {
         double z = this.stage.z(player.getZ()) + player.getRandom().nextInt(25) - 18;
         if (z > 92 || z < -108 || this.edge(1, z) - this.edge(-1, z) < 4) {
            continue;
         }
         int side = age % 12 == 0 ? 1 : -1;
         double y = GateS3Sea.bed(z), top = Math.min(62, y + 26);
         Vec3 foot = this.stage.world(this.edge(side, z) - side * 0.4, y + 0.4, z), high = this.stage.world(this.skin(side, z, top) - side * 1.2, top, z);
         this.stage.level.sendParticles(player, ParticleTypes.CLOUD, false, foot.x, foot.y, foot.z, 2, 0.2, 0.1, 1.0, 0.01);
         this.stage.level.sendParticles(player, ParticleTypes.FALLING_WATER, true, high.x, high.y, high.z, 3, 0.3, 0.5, 1.5, 0.0);
      }
   }
}
