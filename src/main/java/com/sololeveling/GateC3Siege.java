package com.sololeveling;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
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

/** What is going on in one Siege of Nowhere: the oil, the ram, the slings, who climbs over the wall, and whose turn it is. */
final class GateC3Siege {
   /** Warnings are ice blue: everything warm here is a fire. */
   static final int ICE = 0x58E0FF, WHITE = 0xFFFFFF, EMBER = 0xFF9A3C;
   private static final Map<GateStage, GateC3Siege> ALL = new StageMap<>();

   final GateStage stage;
   final GateC3Place place;
   final List<Pot> pots = new ArrayList<>();
   final List<FloorProp> fires = new ArrayList<>(), flags = new ArrayList<>();
   FloorProp grille, ram, supper, standard, host;
   boolean found;
   private final List<Falling> falling = new ArrayList<>();
   private final java.util.Set<ServerPlayer> run = new java.util.HashSet<>();
   private boolean ranLord;
   private int called, lastBlow = -100, ramAt = -1, ramNext, overNext, slingNext;

   /** One pot of oil on its gallows: where it stands, and which way it pours. */
   static final class Pot {
      double x, z, dx, dz;
      FloorProp prop;
      int at = -1;
      ServerPlayer by;
   }

   private static final class Falling {
      double x, y, z, r;
      int left;
      float share;
   }

   GateC3Siege(GateStage stage) {
      this.stage = stage;
      this.place = GateC3Place.of(stage.arrangement);
      ALL.put(stage, this);
   }

   static GateC3Siege of(FloorStage stage) {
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
      if (this.stage.age - this.lastBlow < Math.max(6, 20 - 4 * this.stage.party)) {
         return false;
      }
      this.lastBlow = this.stage.age;
      return true;
   }

   /** A group is called when hunters come to it, and wakes as fast as there may be more awake. */
   void call(int group, double x, double y, double z, double r) {
      List<FloorMob> all = this.stage.group(group);
      if (all.isEmpty()) {
         return;
      }
      int bit = 1 << group;
      if ((this.called & bit) == 0) {
         boolean near = this.stage.everyone().stream().anyMatch(p -> Math.hypot(this.stage.x(p.getX()) - x, this.stage.z(p.getZ()) - z) < r && Math.abs(this.stage.y(p.getY()) - y) < 3.5);
         if (!near && all.stream().allMatch(FloorMob::asleep)) {
            return;
         }
         this.called |= bit;
         this.stage.sound(SoundEvents.RAID_HORN.value(), x, y + 2, z, 2.0F, 1.3F);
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
      for (int tries = 0; tries < 160; tries++, k[0]++) {
         double a = k[0] * 2.39996, d = 1.5 + (k[0] * 1.9) % (r - 1.5), x = cx + Math.cos(a) * d, z = cz + Math.sin(a) * d;
         if (this.free(x, 0, z)) {
            k[0]++;
            return new double[] {x, 0, z};
         }
      }
      return new double[] {cx, 0, cz};
   }

   private boolean free(double x, double y, double z) {
      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            for (int up = -1; up < 3; up++) {
               BlockPos at = this.stage.middle.offset((int)Math.round(x) + dx, (int)y + up, (int)Math.round(z) + dz);
               if (this.stage.level.getBlockState(at).getCollisionShape(this.stage.level, at).isEmpty() == (up < 0)) {
                  return false;
               }
            }
         }
      }
      return true;
   }

   // ---------------------------------------------------------------- the gate

   void shut() {
      this.blocks(Blocks.AIR, Blocks.BARRIER);
   }

   void open() {
      if (this.grille != null && this.grille.state() == 0) {
         this.grille.state(1);
         this.blocks(Blocks.BARRIER, Blocks.AIR);
         this.stage.sound(SoundEvents.CHAIN_PLACE, 0, 5, -11, 3.0F, 0.5F);
         this.stage.sound(SoundEvents.IRON_DOOR_OPEN, 0, 5, -11, 4.0F, 0.5F);
      }
   }

   private void blocks(Block from, Block to) {
      for (BlockPos one : GateC3Place.grille()) {
         BlockPos at = this.stage.middle.offset(one);
         if (this.stage.level.getBlockState(at).is(from)) {
            this.stage.level.setBlock(at, to.defaultBlockState(), 2);
         }
      }
   }

   // ---------------------------------------------------------------- the oil

   /** The lane it pours along: from here to there out from the pot, and half as wide as this. */
   static final double POUR_FROM = 1.6, POUR_TO = 10.6, POUR_HALF = 2.5;
   /** Ticks from the blow on the wheel until it pours, and until it is full again. */
   static final int TIPS = 18, FULL = 420;

   void pot(double x, double z, double dx, double dz) {
      Pot pot = new Pot();
      double l = Math.hypot(dx, dz);
      pot.x = x;
      pot.z = z;
      pot.dx = dx / l;
      pot.dz = dz / l;
      pot.prop = this.stage.prop("pot", x, 0, z, yaw(dx, dz), 0, 2.2F, 2.4F, (prop, hunter) -> this.tip(pot, hunter));
      this.pots.add(pot);
   }

   private void tip(Pot pot, ServerPlayer hunter) {
      if (pot.at >= 0 || this.stage.won) {
         return;
      }
      pot.at = 0;
      pot.by = hunter;
      pot.prop.state(1);
      this.stage.sound(SoundEvents.CHAIN_BREAK, pot.x, 3, pot.z, 2.0F, 0.6F);
      this.stage.sound(SoundEvents.GRINDSTONE_USE, pot.x, 3, pot.z, 1.4F, 0.6F);
   }

   private boolean under(Pot pot, double x, double z, double more) {
      double px = x - pot.x, pz = z - pot.z, along = px * pot.dx + pz * pot.dz, across = Math.abs(px * pot.dz - pz * pot.dx);
      return along > POUR_FROM - more && along < POUR_TO + more && across < POUR_HALF + more;
   }

   private void pour(Pot pot) {
      if (pot.at < 0) {
         return;
      }
      int t = pot.at++;
      ServerLevel level = this.stage.level;
      Vec3 from = this.stage.world(pot.x + pot.dx * POUR_FROM, 0, pot.z + pot.dz * POUR_FROM);
      if (t < TIPS && t % 5 == 0) {
         lane(level, from, yaw(pot.dx, pot.dz), POUR_TO - POUR_FROM, POUR_HALF, EMBER);
      }
      if (t == TIPS) {
         this.stage.sound(SoundEvents.LAVA_POP, pot.x, 1, pot.z, 3.0F, 0.6F);
         this.stage.sound(SoundEvents.FIRECHARGE_USE, pot.x, 1, pot.z, 2.0F, 0.6F);
         Vec3 at = this.stage.world(pot.x, 0, pot.z);
         for (Mob mob : level.getEntitiesOfClass(Mob.class, new AABB(at.x - 14, at.y - 2, at.z - 14, at.x + 14, at.y + 5, at.z + 14), Mob::isAlive)) {
            if (this.under(pot, this.stage.x(mob.getX()), this.stage.z(mob.getZ()), mob.getBbWidth() * 0.5)) {
               this.scald(mob, pot.by, 0.03F);
            }
         }
      }
      if (t >= TIPS && t < TIPS + 50 && t % 2 == 0) {
         for (int i = 0; i < 10; i++) {
            double a = POUR_FROM + (POUR_TO - POUR_FROM) * level.random.nextDouble() * Math.min(1, (t - TIPS + 4) / 12.0), s = (level.random.nextDouble() * 2 - 1) * POUR_HALF;
            Vec3 at = this.stage.world(pot.x + pot.dx * a + pot.dz * s, 0.15, pot.z + pot.dz * a - pot.dx * s);
            level.sendParticles(i % 3 == 0 ? ParticleTypes.LAVA : ParticleTypes.FLAME, at.x, at.y, at.z, 1, 0.1, 0.05, 0.1, 0.01);
         }
      }
      if (t == TIPS + 60) {
         pot.prop.state(2);
      }
      if (t >= FULL) {
         pot.at = -1;
         pot.prop.state(0);
         this.stage.sound(SoundEvents.LAVA_AMBIENT, pot.x, 3, pot.z, 1.5F, 1.2F);
      }
   }

   /** Their own siege has caught one of them. */
   private void scald(Mob mob, ServerPlayer by, float share) {
      if (mob == this.stage.lord()) {
         if (mob instanceof GateC3Castellan he) {
            he.caught(share);
            return;
         }
         var source = by != null ? this.stage.level.damageSources().indirectMagic(by, by) : this.stage.level.damageSources().magic();
         mob.invulnerableTime = 0;
         mob.hurt(source, mob.getMaxHealth() * share);
         mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
         if (by != null) {
            Combat.addPosture(mob, Combat.maxPosture(mob) * 0.45F, by);
         }
      } else if (mob instanceof FloorMob one) {
         this.stage.hurt(one, 0.6F);
      }
      Fx.shards(this.stage.level, mob.getX(), mob.getY() + mob.getBbHeight() * 0.6, mob.getZ(), 24, 0.6, 0.3, EMBER);
   }

   // ---------------------------------------------------------------- the ram

   /** The lane is this wide to each side; it is warned of for so many ticks, and then takes so many to run. */
   static final double RAM_HALF = 2.5;

   private void ram() {
      if (this.ramAt < 0 || this.ram == null) {
         return;
      }
      int t = this.ramAt++;
      ServerLevel level = this.stage.level;
      if (t == 0) {
         this.ram.state(1);
         this.run.clear();
         this.ranLord = false;
         this.stage.sound(SoundEvents.RAID_HORN.value(), 0, 4, 6, 6.0F, 0.8F);
      }
      if (t < GateC3.RAM_WARNS) {
         if (t % 6 == 0) {
            lane(level, this.stage.world(0, 0, GateC3Place.BACK + 1), 180, 25, RAM_HALF, ICE);
            this.stage.sound(SoundEvents.RAVAGER_STEP, 0, 2, 4, 3.0F, 0.5F + t * 0.01F);
         }
      } else if (t < GateC3.RAM_WARNS + GateC3.RAM_RUNS) {
         double head = GateC3.RAM_REST - 5 + GateC3.ram(t), before = GateC3.RAM_REST - 5 + GateC3.ram(t - 1);
         if (t % 3 == 0) {
            this.stage.sound(SoundEvents.RAVAGER_ROAR, 0, 2, head, 2.0F, 0.6F);
         }
         for (ServerPlayer hunter : this.stage.hunters()) {
            double x = this.stage.x(hunter.getX()), z = this.stage.z(hunter.getZ()), y = this.stage.y(hunter.getY());
            if (Math.abs(x) < RAM_HALF && z > head - 1.2 && z < before + 1.2 && y < 3.5 && this.run.add(hunter)) {
               this.stage.hurt(hunter, 0.22F);
               Fight.throwBack(hunter, hunter.getX() - (x >= 0 ? 1 : -1), hunter.getZ(), 6, 0.5);
            }
         }
         Vec3 at = this.stage.world(0, 0, head);
         for (Mob mob : level.getEntitiesOfClass(Mob.class, new AABB(at.x - 3, at.y - 1, at.z - 2, at.x + 3, at.y + 4, at.z + 4), Mob::isAlive)) {
            if (mob == this.stage.lord()) {
               if (!this.ranLord) {
                  this.ranLord = true;
                  this.stage.sound(SoundEvents.ANVIL_LAND, 0, 2, head, 3.0F, 0.5F);
                  this.scald(mob, this.stage.hunters().stream().findFirst().orElse(null), 0.05F);
               }
            } else if (mob instanceof FloorMob one) {
               this.stage.hurt(one, 0.8F);
            }
         }
         Fx.shards(level, at.x, at.y + 0.4, at.z, 6, 1.6, 0.3, 0x9A8A70);
      } else if (t == GateC3.RAM_WARNS + GateC3.RAM_RUNS) {
         this.stage.sound(SoundEvents.ANVIL_LAND, 0, 2, -36, 4.0F, 0.4F);
      } else if (t >= GateC3.RAM_ALL) {
         this.ramAt = -1;
         this.ram.state(0);
      }
   }

   // ---------------------------------------------------------------- the slings

   private void stone(double x, double z, int ticks) {
      Falling one = new Falling();
      one.x = x;
      one.y = 0;
      one.z = z;
      one.r = 3.0;
      one.left = ticks;
      one.share = 0.16F;
      this.falling.add(one);
      this.stage.prop("stone", x, 0, z, (float)(this.stage.level.random.nextInt(360)), 30 - ticks + 1).passing(ticks + 40);
      this.stage.sound(SoundEvents.CROSSBOW_SHOOT, 30, 8, 24, 5.0F, 0.4F);
   }

   private void fall() {
      for (Iterator<Falling> it = this.falling.iterator(); it.hasNext();) {
         Falling one = it.next();
         Vec3 at = this.stage.world(one.x, one.y, one.z);
         if (one.left % 3 == 0) {
            DeepBoss.circle(this.stage.level, at.x, at.y + 0.15, at.z, one.r, ICE, 26);
         }
         if (one.left-- > 0) {
            continue;
         }
         it.remove();
         this.stage.sound(SoundEvents.GENERIC_EXPLODE.value(), one.x, one.y, one.z, 2.0F, 0.7F);
         Fx.shards(this.stage.level, at.x, at.y + 0.5, at.z, 30, 1.4, 0.4, 0x8A8478);
         for (ServerPlayer hunter : this.stage.hunters()) {
            if (hunter.position().distanceTo(at) < one.r + 0.3) {
               this.stage.hurt(hunter, one.share);
               Fight.throwBack(hunter, at.x, at.z, 4, 0.4);
            }
         }
      }
   }

   // ---------------------------------------------------------------- over the wall

   /** Laddermen let themselves down into the yard: at most two stand there at once. */
   void over() {
      long there = this.stage.group(4).size();
      if (there >= 1 + this.stage.party || this.stage.awake() >= this.stage.most()) {
         return;
      }
      ServerLevel level = this.stage.level;
      boolean hold = this.stage.clear == GateRoll.Clear.HOLD;
      double x = (level.random.nextBoolean() ? 1 : -1) * (6 + level.random.nextInt(7)), z = hold ? 8 : -23;
      Vec3 at = this.stage.world(x, 0, z);
      this.stage.sound(SoundEvents.LADDER_PLACE, x, 12, -8, 3.0F, 0.6F);
      for (int t = 0; t < 24; t += 4) {
         this.stage.after(t + 1, () -> DeepBoss.circle(level, at.x, at.y + 0.15, at.z, 1.6, ICE, 18));
      }
      this.stage.after(24, () -> {
         if (this.stage.won) {
            return;
         }
         GateC3Men.Ladderman one = this.stage.add(4, GateC3.ladderman(), x, hold ? 0.1 : 11, z, hold ? 180 : 0);
         if (one != null) {
            GateStage.worthless(one);
            one.rouse();
         }
      });
   }

   /** The Castellan blows his horn: everything that is due comes a little sooner. */
   void hurry() {
      this.overNext = Math.min(this.overNext, this.stage.age + 10);
      if (this.ramAt < 0) {
         this.ramNext = Math.min(this.ramNext, this.stage.age + 40);
      }
   }

   /** The siege goes on round its Lord. */
   private void siege() {
      Mob lord = this.stage.lord();
      if (lord == null || !lord.isAlive() || this.stage.won) {
         return;
      }
      int phase = this.phase(), now = this.stage.age;
      if (this.overNext == 0) {
         this.overNext = now + 200;
         this.ramNext = now + 80;
         this.slingNext = now + 100;
      }
      if (now >= this.overNext) {
         this.overNext = now + 300;
         this.over();
      }
      boolean hold = this.stage.clear == GateRoll.Clear.HOLD;
      if (phase >= 2 && this.ram != null && this.ramAt < 0 && now >= this.ramNext) {
         // only while there is a fight in the yard
         if (this.stage.hunters().stream().anyMatch(p -> this.stage.z(p.getZ()) < GateC3Place.BACK && this.stage.y(p.getY()) < 6)) {
            this.ramAt = 0;
            this.ramNext = now + 320;
         } else {
            this.ramNext = now + 40;
         }
      }
      if ((phase >= 3 || hold && phase >= 2) && now >= this.slingNext) {
         this.slingNext = now + 220;
         List<ServerPlayer> all = this.stage.hunters();
         for (int i = 0; i < 3 && !all.isEmpty(); i++) {
            ServerPlayer hunter = all.get(i % all.size());
            this.stage.after(1 + i * 16, () -> {
               if (!this.stage.won && this.stage.y(hunter.getY()) < 4) {
                  this.stone(this.stage.x(hunter.getX()), this.stage.z(hunter.getZ()), 30);
               }
            });
         }
      }
   }

   private int phases = 1;

   int phase() {
      return this.phases;
   }

   void phase(int phase) {
      this.phases = phase;
      this.ramNext = Math.min(this.ramNext, this.stage.age + 70);
   }

   // ---------------------------------------------------------------- light on the ground

   static void dust(ServerLevel level, double x, double y, double z, int colour, float size) {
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
      this.pots.forEach(this::pour);
      this.ram();
      this.fall();
      if (!this.stage.won) {
         this.siege();
      }
   }
}
