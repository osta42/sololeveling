package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** What goes on in one Thornkeep: briars that grow where one stands too long, candelabra that burn them down again, and whose turn it is. */
final class GateB4Feast {
   /** Warnings are crimson with a white line: everything warm here is a candle, everything pale a rose. */
   static final int HIP = 0xFF2E50, WHITE = 0xFFFFFF, FIRE = 0xFFA63C, ROSE = 0xF8C4D2;
   private static final Map<GateStage, GateB4Feast> ALL = new StageMap<>();

   final GateStage stage;
   final GateB4Place place;
   final List<FloorProp> briars = new ArrayList<>(), sitters = new ArrayList<>(), lights = new ArrayList<>();
   final List<Stand> stands = new ArrayList<>();
   private final List<Thicket> thickets = new ArrayList<>();
   private final Map<UUID, Rest> rests = new HashMap<>();
   FloorProp hedge, taper, wheel;
   private int called, lastBlow = -100, creepNext, comeNext, phases = 1;

   /** A candelabrum: where it stands, which way it falls, how long ago it did. */
   static final class Stand {
      double x, z, dx, dz;
      FloorProp prop;
      int at = -1;
      ServerPlayer by;
   }

   private static final class Thicket {
      double x, z;
      FloorProp prop;
      int age;
   }

   /** Where a hunter has been standing, and for how long. */
   private static final class Rest {
      double x, z;
      int ticks;
   }

   GateB4Feast(GateStage stage) {
      this.stage = stage;
      this.place = GateB4Place.of(stage.arrangement);
      ALL.put(stage, this);
   }

   static GateB4Feast of(FloorStage stage) {
      return stage instanceof GateStage gate ? ALL.get(gate) : null;
   }

   static void forget(GateStage stage) {
      ALL.remove(stage);
   }

   static float yaw(double dx, double dz) {
      return (float)Math.toDegrees(Math.atan2(-dx, dz));
   }

   // ---------------------------------------------------------------- manners and waking

   /** One blow is begun at a time, with a breath between. */
   boolean turn() {
      if (this.stage.age - this.lastBlow < Math.max(6, 19 - 4 * this.stage.party)) {
         return false;
      }
      this.lastBlow = this.stage.age;
      return true;
   }

   /** A group is called when hunters come to it, and wakes as fast as there may be more awake: the nearest first. */
   void call(int group, double x, double z, double wide, double deep) {
      List<FloorMob> all = this.stage.group(group);
      if (all.isEmpty()) {
         return;
      }
      int bit = 1 << group;
      if ((this.called & bit) == 0) {
         boolean near = this.stage.everyone().stream().anyMatch(p -> Math.abs(this.stage.x(p.getX()) - x) < wide && Math.abs(this.stage.z(p.getZ()) - z) < deep);
         if (!near && all.stream().allMatch(FloorMob::asleep)) {
            return;
         }
         this.called |= bit;
         this.stage.sound(SoundEvents.BELL_BLOCK, x, 3, z, 2.0F, 0.7F);
      }
      int room = Math.max(this.stage.most() - this.stage.awake(), this.stage.awake() == 0 ? 1 : 0);
      if (room <= 0) {
         return;
      }
      List<ServerPlayer> hunters = this.stage.hunters();
      List<FloorMob> asleep = new ArrayList<>(all.stream().filter(m -> m.isAlive() && m.asleep()).toList());
      asleep.sort(java.util.Comparator.comparingDouble(m -> hunters.stream().mapToDouble(p -> p.distanceToSqr(m)).min().orElse(0)));
      for (int i = 0; i < Math.min(room, asleep.size()); i++) {
         asleep.get(i).rouse();
      }
   }

   /** The next free place about a middle. */
   double[] spot(double cx, double cz, double r, int[] k) {
      for (int tries = 0; tries < 160; tries++, k[0]++) {
         double a = k[0] * 2.39996, d = 1.5 + (k[0] * 1.9) % (r - 1.5), x = cx + Math.cos(a) * d, z = cz + Math.sin(a) * d;
         if (this.free(x, z)) {
            k[0]++;
            return new double[] {x, 0, z};
         }
      }
      return new double[] {cx, 0, cz};
   }

   private boolean free(double x, double z) {
      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            for (int up = -1; up < 3; up++) {
               BlockPos at = this.stage.middle.offset((int)Math.round(x) + dx, up, (int)Math.round(z) + dz);
               if (this.stage.level.getBlockState(at).getCollisionShape(this.stage.level, at).isEmpty() == (up < 0)) {
                  return false;
               }
            }
         }
      }
      return true;
   }

   // ---------------------------------------------------------------- the hedge in the north door

   void shut() {
      this.blocks(Blocks.AIR, Blocks.BARRIER);
   }

   /** The candles by the door go over and it burns. */
   void open() {
      if (this.hedge != null && this.hedge.state() == 0) {
         this.hedge.state(1);
         this.stage.sound(SoundEvents.FIRECHARGE_USE, 0, 3, GateB4Place.NORTH, 4.0F, 0.6F);
         this.stage.sound(SoundEvents.FIRE_AMBIENT, 0, 3, GateB4Place.NORTH, 4.0F, 0.8F);
         for (int t = 0; t < 40; t += 2) {
            this.stage.after(1 + t, () -> {
               Vec3 at = this.stage.world(0, 3.5, GateB4Place.NORTH - 2);
               this.stage.level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 16, 1.7, 2.0, 0.3, 0.02);
               this.stage.level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 1, at.z, 5, 1.6, 2.0, 0.3, 0.02);
            });
         }
         this.stage.after(34, () -> this.blocks(Blocks.BARRIER, Blocks.AIR));
      }
   }

   private void blocks(Block from, Block to) {
      for (BlockPos one : GateB4Place.hedge()) {
         BlockPos at = this.stage.middle.offset(one);
         if (this.stage.level.getBlockState(at).is(from)) {
            this.stage.level.setBlock(at, to.defaultBlockState(), 2);
         }
      }
   }

   // ---------------------------------------------------------------- the candelabra

   /** Fire lies in a ring this wide, so far from the foot, from so many ticks after the blow; it stands again after so many. */
   static final double POOL = 3.4, POOL_AT = 3.4;
   static final int FALLS = 13, BURNS = 60, STANDS = 380;

   void stand(double x, double z, double yaw) {
      Stand one = new Stand();
      double a = Math.toRadians(yaw);
      one.x = x;
      one.z = z;
      one.dx = -Math.sin(a);
      one.dz = Math.cos(a);
      one.prop = this.stage.prop("stand", x, 0, z, (float)yaw, 0, 1.6F, 3.0F, (prop, hunter) -> this.tip(one, hunter));
      this.stands.add(one);
   }

   private void tip(Stand one, ServerPlayer hunter) {
      if (one.at >= 0 || this.stage.won) {
         return;
      }
      one.at = 0;
      one.by = hunter;
      one.prop.state(1);
      this.stage.sound(SoundEvents.CHAIN_HIT, one.x, 1, one.z, 2.0F, 0.5F);
   }

   private void burn(Stand one) {
      if (one.at < 0) {
         return;
      }
      int t = one.at++;
      double x = one.x + one.dx * POOL_AT, z = one.z + one.dz * POOL_AT;
      Vec3 at = this.stage.world(x, 0, z);
      if (t < FALLS && t % 4 == 0) {
         DeepBoss.circle(this.stage.level, at.x, at.y + 0.15, at.z, POOL, FIRE, 28);
      }
      if (t == FALLS) {
         this.stage.sound(SoundEvents.ANVIL_LAND, x, 1, z, 1.4F, 1.4F);
         this.fire(x, z, POOL, one.by, true);
      }
      if (t > FALLS && t < BURNS && t % 10 == 0) {
         // it goes on burning what grows into it
         this.clear(x, z, POOL + 1.4);
      }
      if (t == BURNS + 20) {
         one.prop.state(2);
      }
      if (t >= STANDS) {
         one.at = -1;
         one.prop.state(0);
         this.stage.sound(SoundEvents.FLINTANDSTEEL_USE, one.x, 3, one.z, 1.6F, 0.8F);
      }
   }

   /** Fire here: briars go up in it, and so do those the briars wear. Hunters are not hurt. */
   void fire(double x, double z, double r, ServerPlayer by, boolean great) {
      ServerLevel level = this.stage.level;
      Vec3 at = this.stage.world(x, 0.3, z);
      this.stage.sound(SoundEvents.FIRECHARGE_USE, x, 1, z, 2.0F, 0.7F);
      level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, (int)(r * 16), r * 0.45, 0.4, r * 0.45, 0.05);
      level.sendParticles(ParticleTypes.LAVA, at.x, at.y, at.z, 8, r * 0.4, 0.2, r * 0.4, 0);
      this.clear(x, z, r + 1.4);
      for (Mob mob : level.getEntitiesOfClass(Mob.class, new AABB(at.x - r - 2, at.y - 2, at.z - r - 2, at.x + r + 2, at.y + 6, at.z + r + 2), Mob::isAlive)) {
         if (Math.hypot(mob.getX() - at.x, mob.getZ() - at.z) > r + mob.getBbWidth() * 0.5) {
            continue;
         }
         if (mob == this.stage.lord()) {
            if (great) {
               this.scorch(mob, by);
            }
         } else if (mob instanceof FloorMob one && !(mob instanceof GateB4Folk.Pricket)) {
            this.stage.hurt(one, great ? 0.5F : 0.3F);
         }
      }
   }

   private void scorch(Mob lord, ServerPlayer by) {
      if (lord instanceof GateB4Seneschal he) {
         he.caught(0.03F);
         return;
      }
      var source = by != null ? this.stage.level.damageSources().indirectMagic(by, by) : this.stage.level.damageSources().magic();
      lord.invulnerableTime = 0;
      lord.hurt(source, lord.getMaxHealth() * 0.03F);
      lord.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 70, 2));
      if (by != null) {
         Combat.addPosture(lord, Combat.maxPosture(lord) * 0.45F, by);
      }
   }

   // ---------------------------------------------------------------- the thickets

   static final double THICK = 1.9;

   private void clear(double x, double z, double r) {
      for (Thicket one : this.thickets) {
         if (one.prop.state() == 0 && Math.hypot(one.x - x, one.z - z) < r + THICK * 0.6) {
            this.wither(one);
            Vec3 at = this.stage.world(one.x, 0.8, one.z);
            this.stage.level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 24, 0.8, 0.6, 0.8, 0.03);
         }
      }
      this.thickets.removeIf(one -> one.prop.state() != 0);
   }

   private void wither(Thicket one) {
      one.prop.state(1);
      one.prop.passing(50);
   }

   /** Something will grow here: a ring, a breath, and then it is there. */
   void sow(double x, double z, int ticks) {
      if (!this.ground(x, z) || this.thickets.stream().anyMatch(t -> Math.hypot(t.x - x, t.z - z) < 1.8)) {
         return;
      }
      Vec3 at = this.stage.world(x, 0, z);
      for (int t = 0; t < ticks; t += 4) {
         this.stage.after(1 + t, () -> DeepBoss.circle(this.stage.level, at.x, at.y + 0.15, at.z, THICK, HIP, 20));
      }
      this.stage.sound(SoundEvents.ROOTED_DIRT_BREAK, x, 0, z, 1.4F, 0.6F);
      this.stage.after(ticks, () -> {
         if (this.stage.won) {
            return;
         }
         Thicket one = new Thicket();
         one.x = x;
         one.z = z;
         one.prop = this.stage.prop("thicket", x, 0, z, this.stage.level.random.nextInt(360), 0);
         this.thickets.add(one);
         this.stage.sound(SoundEvents.SWEET_BERRY_BUSH_BREAK, x, 1, z, 1.8F, 0.5F);
         for (ServerPlayer hunter : this.stage.hunters()) {
            if (this.in(one, hunter)) {
               this.stage.hurt(hunter, 0.07F);
            }
         }
         int most = 10 + 4 * this.stage.party;
         while (this.thickets.size() > most) {
            this.wither(this.thickets.remove(0));
         }
      });
   }

   private boolean ground(double x, double z) {
      if (GateB4Place.edge(x, z) > 0.92) {
         return false;
      }
      BlockPos at = this.stage.middle.offset((int)Math.round(x), 0, (int)Math.round(z));
      return this.stage.level.getBlockState(at).getCollisionShape(this.stage.level, at).isEmpty() && !this.stage.level.getBlockState(at.below()).getCollisionShape(this.stage.level, at.below()).isEmpty();
   }

   private boolean in(Thicket one, ServerPlayer hunter) {
      return Math.hypot(this.stage.x(hunter.getX()) - one.x, this.stage.z(hunter.getZ()) - one.z) < THICK && this.stage.y(hunter.getY()) < 1.8;
   }

   private void grow() {
      for (Thicket one : List.copyOf(this.thickets)) {
         if (++one.age > 760) {
            this.wither(one);
            this.thickets.remove(one);
         }
      }
      boolean fight = this.stage.awake() > 0;
      if (this.stage.age % 10 == 0) {
         for (ServerPlayer hunter : this.stage.hunters()) {
            if (this.thickets.stream().anyMatch(t -> t.age > 6 && this.in(t, hunter))) {
               this.stage.hurt(hunter, 0.012F);
               hunter.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 24, 1, true, false));
               this.stage.sound(SoundEvents.PLAYER_HURT_SWEET_BERRY_BUSH, this.stage.x(hunter.getX()), 1, this.stage.z(hunter.getZ()), 0.8F, 0.8F);
            }
            // keep moving
            double x = this.stage.x(hunter.getX()), z = this.stage.z(hunter.getZ());
            Rest rest = this.rests.computeIfAbsent(hunter.getUUID(), id -> new Rest());
            if (!fight || Math.hypot(x - rest.x, z - rest.z) > 3.2) {
               rest.x = x;
               rest.z = z;
               rest.ticks = 0;
            } else if ((rest.ticks += 10) >= (this.phases > 1 ? 80 : 110)) {
               rest.ticks = 0;
               this.sow(x, z, 28);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the gate fights beside its Lord

   int phase() {
      return this.phases;
   }

   void phase(int phase) {
      this.phases = phase;
      this.creepNext = Math.min(this.creepNext, this.stage.age + 60);
      this.comeNext = Math.min(this.comeNext, this.stage.age + 40);
   }

   /** The toast: whatever is due comes sooner. */
   void hurry() {
      this.creepNext = Math.min(this.creepNext, this.stage.age + 10);
      this.comeNext = Math.min(this.comeNext, this.stage.age + 20);
   }

   private void feast() {
      Mob lord = this.stage.lord();
      if (lord == null || !lord.isAlive()) {
         return;
      }
      int now = this.stage.age;
      if (this.creepNext == 0) {
         this.creepNext = now + 160;
         this.comeNext = now + 300;
      }
      if (now >= this.creepNext) {
         this.creepNext = now + (this.phases > 1 ? 210 : 300);
         List<ServerPlayer> all = this.stage.hunters();
         if (!all.isEmpty()) {
            this.creep(all.get(this.stage.level.random.nextInt(all.size())), lord);
         }
      }
      if (this.phases > 1 && now >= this.comeNext) {
         this.comeNext = now + 340;
         this.come(lord);
      }
   }

   /** The briars close behind: a row of them across a hunter's way back from the Lord. */
   private void creep(ServerPlayer hunter, Mob lord) {
      double x = this.stage.x(hunter.getX()), z = this.stage.z(hunter.getZ()), dx = x - this.stage.x(lord.getX()), dz = z - this.stage.z(lord.getZ()), l = Math.hypot(dx, dz);
      if (l < 0.5) {
         dx = 0;
         dz = l = 1;
      }
      dx /= l;
      dz /= l;
      int n = this.phases > 1 ? 7 : 5;
      this.stage.sound(SoundEvents.ROOTED_DIRT_PLACE, x, 0, z, 3.0F, 0.5F);
      for (int i = 0; i < n; i++) {
         double off = (i - (n - 1) / 2.0) * 3.0, back = 4.5 - Math.abs(i - (n - 1) / 2.0) * 0.9;
         this.sow(x + dx * back - dz * off, z + dz * back + dx * off, 30 + 3 * Math.abs(i - n / 2));
      }
   }

   /** Two of the small ones come out of the thorns; at most so many at once. */
   void come(Mob lord) {
      int there = this.stage.group(4).size();
      double cx = this.stage.x(lord.getX()), cz = this.stage.z(lord.getZ());
      for (int i = 0; i < 2 && there + i < 1 + this.stage.party && this.stage.awake() + i < this.stage.most(); i++) {
         int[] k = {this.stage.age / 7 + i * 5};
         double[] at = this.spot(cx, cz, 11, k);
         Vec3 w = this.stage.world(at[0], 0, at[2]);
         for (int t = 0; t < 24; t += 4) {
            this.stage.after(1 + t, () -> DeepBoss.circle(this.stage.level, w.x, w.y + 0.15, w.z, 1.4, HIP, 16));
         }
         this.stage.after(24, () -> {
            if (!this.stage.won) {
               GateB4Folk.Rambler one = this.stage.add(4, GateB4.rambler(), at[0], 0, at[2], 0);
               if (one != null) {
                  GateStage.worthless(one);
                  one.rouse();
               }
            }
         });
      }
   }

   // ---------------------------------------------------------------- light on the ground

   static void dust(ServerLevel level, double x, double y, double z, int colour, float size) {
      level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), size), x, y, z, 1, 0, 0, 0, 0);
   }

   /** Two coloured edges and a white line between: something will come along here. */
   static void lane(ServerLevel level, Vec3 from, double yaw, double length, double half) {
      double a = Math.toRadians(yaw), dx = -Math.sin(a), dz = Math.cos(a);
      for (double t = 0.4; t <= length; t += 0.8) {
         for (int side = -1; side <= 1; side++) {
            dust(level, from.x + dx * t - dz * half * side, from.y + 0.15, from.z + dz * t + dx * half * side, side == 0 ? WHITE : HIP, side == 0 ? 0.8F : 1.4F);
         }
      }
   }

   void tick() {
      this.stands.forEach(this::burn);
      if (!this.stage.won) {
         this.grow();
         this.feast();
      } else if (!this.thickets.isEmpty() && this.stage.age % 2 == 0) {
         // they flower too
         this.thickets.remove(0).prop.state(2);
      }
   }
}
