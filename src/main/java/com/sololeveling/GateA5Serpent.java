package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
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

/** What the great serpent itself does in one fight on its stair: scales, breath and tail, and the bronze that puts it back to sleep. */
public final class GateA5Serpent {
   /** Warnings are rose: jade and lantern light are everywhere here. */
   static final int ROSE = 0xFF4FD0, WHITE = 0xFFFFFF, JADE = 0x7DFFD0;
   /** What the great head does. */
   public static final int ASLEEP = 0, WAKES = 1, BREATH = 2, AWAY = 3, WATCHES = 4;
   /** Its breath: ticks it draws in, ticks it blows. */
   public static final int DRAWS = 50, BLOWS = 36;
   /** Its tail: ticks until it falls, until it is drawn away, until it is gone; how long and half how wide the lane is. */
   public static final int FALLS = 44, LIES = 74, GONE = 120;
   static final double TAIL_LONG = 34, TAIL_HALF = 2.6;
   private static final Map<GateStage, GateA5Serpent> ALL = new StageMap<>();

   final GateStage stage;
   final GateA5Place place;
   FloorProp head, ribs, bell, lamp, sleeper;
   final List<Fin> fins = new ArrayList<>();
   private final List<Falling> falling = new ArrayList<>();
   private final Set<ServerPlayer> struck = new HashSet<>();
   private boolean struckLord;
   private int called, lastBlow = -100, phase = 1, scaleNext, breathNext, tailNext, breath = -1, tail = -1;
   private double tailX, tailZ, tailYaw;
   private double count, held;

   static final class Fin {
      double x, z;
      FloorProp prop;
      int at = -1;
   }

   private static final class Falling {
      double x, y, z;
      int left;
   }

   GateA5Serpent(GateStage stage) {
      this.stage = stage;
      this.place = GateA5Place.of(stage.arrangement);
      ALL.put(stage, this);
   }

   static GateA5Serpent of(FloorStage stage) {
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
      if (this.stage.age - this.lastBlow < Math.max(5, 18 - 4 * this.stage.party)) {
         return false;
      }
      this.lastBlow = this.stage.age;
      return true;
   }

   /** A landing's keepers notice hunters who come to it, as many at a time as may be awake. */
   void call(int group, double[] at, double y, double r) {
      List<FloorMob> all = this.stage.group(group);
      if (all.isEmpty()) {
         return;
      }
      int bit = 1 << group;
      if ((this.called & bit) == 0) {
         boolean near = this.stage.everyone().stream().anyMatch(p -> Math.hypot(this.stage.x(p.getX()) - at[0], this.stage.z(p.getZ()) - at[1]) < r && Math.abs(this.stage.y(p.getY()) - y) < 3.5);
         if (!near && all.stream().allMatch(FloorMob::asleep)) {
            return;
         }
         this.called |= bit;
         this.stage.sound(SoundEvents.BELL_BLOCK, at[0], y + 2, at[1], 3.0F, 0.5F);
      }
      int room = Math.max(this.stage.most() - this.stage.awake(), this.stage.awake() == 0 ? 1 : 0);
      for (FloorMob one : all) {
         if (room > 0 && one.isAlive() && one.asleep()) {
            one.rouse();
            room--;
         }
      }
   }

   // ---------------------------------------------------------------- the ribs before the summit

   void shut() {
      this.blocks(Blocks.AIR, Blocks.BARRIER);
   }

   void open() {
      if (this.ribs != null && this.ribs.state() == 0) {
         this.ribs.state(1);
         this.blocks(Blocks.BARRIER, Blocks.AIR);
         this.stage.sound(SoundEvents.COPPER_DOOR_OPEN, this.ribs == null ? 0 : -this.place.side * 23, 3, 0, 5.0F, 0.5F);
         this.stage.sound(SoundEvents.GRINDSTONE_USE, -this.place.side * 23, 3, 0, 4.0F, 0.4F);
      }
   }

   private void blocks(Block from, Block to) {
      for (BlockPos one : this.place.door()) {
         BlockPos at = this.stage.middle.offset(one);
         if (this.stage.level.getBlockState(at).is(from)) {
            this.stage.level.setBlock(at, to.defaultBlockState(), 2);
         }
      }
   }

   // ---------------------------------------------------------------- the bronze

   /** How near its Lord must be to a plate that is struck, and ticks until it can ring again. */
   static final double HEARS = 7;
   static final int STILL = 440;

   void fin(double x, double z) {
      Fin fin = new Fin();
      fin.x = x;
      fin.z = z;
      fin.prop = this.stage.prop("fin", x, 0, z, yaw(-x, -z), 0, 1.8F, 4.0F, (prop, hunter) -> this.ring(fin, hunter));
      this.fins.add(fin);
   }

   private void ring(Fin fin, ServerPlayer hunter) {
      if (fin.at >= 0 || this.stage.won) {
         return;
      }
      fin.at = 0;
      fin.prop.state(1);
      Vec3 at = this.stage.world(fin.x, 0.2, fin.z);
      this.stage.sound(SoundEvents.BELL_RESONATE, fin.x, 2, fin.z, 3.0F, 0.7F);
      this.stage.sound(SoundEvents.BELL_BLOCK, fin.x, 2, fin.z, 4.0F, 0.6F);
      for (int i = 1; i <= 4; i++) {
         double r = HEARS * i / 4;
         this.stage.after(1 + i * 3, () -> DeepBoss.circle(this.stage.level, at.x, at.y, at.z, r, JADE, (int)(r * 9)));
      }
      Mob lord = this.stage.lord();
      if (lord != null && lord.isAlive() && lord.position().distanceTo(at) < HEARS + lord.getBbWidth() * 0.5) {
         this.lulled(lord, hunter, 0.03F);
      }
   }

   /** The old song of the bronze, or its own tail, has reached the Lord. */
   private void lulled(Mob lord, ServerPlayer by, float share) {
      Fx.shards(this.stage.level, lord.getX(), lord.getY() + lord.getBbHeight() * 0.7, lord.getZ(), 30, 1.0, 0.3, JADE);
      if (lord instanceof GateA5Ormoro ours) {
         ours.lulled(share);
         return;
      }
      var source = by != null ? this.stage.level.damageSources().indirectMagic(by, by) : this.stage.level.damageSources().magic();
      lord.invulnerableTime = 0;
      lord.hurt(source, lord.getMaxHealth() * share);
      lord.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 3));
      if (by != null) {
         Combat.addPosture(lord, Combat.maxPosture(lord) * 0.45F, by);
      }
   }

   // ---------------------------------------------------------------- scales

   private void shed(double x, double y, double z) {
      Falling one = new Falling();
      one.x = x;
      one.y = y;
      one.z = z;
      one.left = 30;
      this.falling.add(one);
      this.stage.prop("scale", x, y, z, this.stage.level.random.nextInt(360), 1).passing(80);
   }

   /** Scales come down where hunters stand, one after another. */
   void shed(int many) {
      List<ServerPlayer> all = this.stage.hunters();
      this.stage.sound(SoundEvents.COPPER_BREAK, 0, 12, 10, 5.0F, 0.5F);
      for (int i = 0; i < many && !all.isEmpty(); i++) {
         ServerPlayer hunter = all.get(i % all.size());
         this.stage.after(1 + i * 14, () -> {
            if (!this.stage.won && hunter.isAlive() && hunter.onGround()) {
               this.shed(this.stage.x(hunter.getX()), this.stage.y(hunter.getY()), this.stage.z(hunter.getZ()));
            }
         });
      }
   }

   private void fall() {
      for (Iterator<Falling> it = this.falling.iterator(); it.hasNext();) {
         Falling one = it.next();
         Vec3 at = this.stage.world(one.x, one.y, one.z);
         if (one.left % 3 == 0) {
            DeepBoss.circle(this.stage.level, at.x, at.y + 0.15, at.z, 2.4, ROSE, 22);
         }
         if (one.left-- > 0) {
            continue;
         }
         it.remove();
         this.stage.sound(SoundEvents.ANVIL_LAND, one.x, one.y, one.z, 1.4F, 0.7F);
         Fx.shards(this.stage.level, at.x, at.y + 0.5, at.z, 24, 1.1, 0.4, 0x5AAB92);
         for (ServerPlayer hunter : this.stage.hunters()) {
            if (hunter.position().distanceTo(at) < 2.7) {
               this.stage.hurt(hunter, 0.14F);
               Fight.throwBack(hunter, at.x, at.z, 3, 0.35);
            }
         }
      }
   }

   // ---------------------------------------------------------------- breath

   /** Its mouth while it looks at the summit. */
   private double[] mouth() {
      return new double[] {this.place.side * 1.5, 15};
   }

   /** Whether a plate of bronze stands between this place and its mouth. */
   boolean covered(double x, double z) {
      double[] m = this.mouth();
      double dx = x - m[0], dz = z - m[1], l = Math.hypot(dx, dz);
      for (Fin fin : this.fins) {
         double fx = fin.x - m[0], fz = fin.z - m[1], along = (fx * dx + fz * dz) / Math.max(0.1, l), across = Math.abs(fx * dz - fz * dx) / Math.max(0.1, l);
         if (across < 1.35 && along > 0 && along < l - 0.4 && l - along < 9) {
            return true;
         }
      }
      return false;
   }

   private void breathe() {
      if (this.breath < 0) {
         return;
      }
      int t = this.breath++;
      ServerLevel level = this.stage.level;
      double[] m = this.mouth();
      if (t == 0) {
         this.head.state(BREATH);
         this.stage.sound(SoundEvents.WARDEN_ROAR, 0, 14, 16, 6.0F, 0.6F);
      }
      if (t < DRAWS + BLOWS && t % 5 == 0) {
         // the lee of each plate is shown in jade, all the rest of the floor in rose
         for (Fin fin : this.fins) {
            double dx = fin.x - m[0], dz = fin.z - m[1], l = Math.hypot(dx, dz);
            if (l < 3) {
               continue;
            }
            for (double s = 1.2; s < 8; s += 0.9) {
               double x = fin.x + dx / l * s, z = fin.z + dz / l * s;
               if (Math.hypot(x, z) < 21.5) {
                  for (int k = -1; k <= 1; k += 2) {
                     Vec3 at = this.stage.world(x - dz / l * 1.2 * k, 0.15, z + dx / l * 1.2 * k);
                     dust(level, at.x, at.y, at.z, JADE, 1.4F);
                  }
               }
            }
         }
         Vec3 at = this.stage.world(0, 0.15, 0);
         DeepBoss.circle(level, at.x, at.y, at.z, 20.5, ROSE, 80);
         if (t < DRAWS) {
            Vec3 mouth = this.stage.world(m[0], 13, m[1]);
            for (int i = 0; i < 14; i++) {
               double a = level.random.nextDouble() * Math.PI * 2, r = 6 + 12 * level.random.nextDouble();
               Vec3 from = this.stage.world(Math.sin(a) * r, 1, Math.cos(a) * r), way = mouth.subtract(from);
               level.sendParticles(ParticleTypes.CLOUD, from.x, from.y, from.z, 0, way.x * 0.05, way.y * 0.05, way.z * 0.05, 1);
            }
         }
      }
      if (t == DRAWS) {
         this.stage.sound(SoundEvents.ENDER_DRAGON_GROWL, 0, 12, 14, 6.0F, 0.5F);
      }
      if (t >= DRAWS && t < DRAWS + BLOWS) {
         for (int i = 0; i < 16; i++) {
            double x = (level.random.nextDouble() * 2 - 1) * 19, z = 12 - level.random.nextDouble() * 30;
            if (Math.hypot(x, z) < 21) {
               Vec3 at = this.stage.world(x, 0.6 + 2 * level.random.nextDouble(), z);
               level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 0, (x - m[0]) * 0.04, 0, -0.9, 0.8);
            }
         }
         if (t % 4 == 0) {
            this.stage.sound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 0, 3, 0, 2.0F, 0.6F);
         }
         for (ServerPlayer hunter : this.stage.hunters()) {
            double x = this.stage.x(hunter.getX()), z = this.stage.z(hunter.getZ());
            if (Math.hypot(x, z) > 22 || this.stage.y(hunter.getY()) < -2 || this.covered(x, z)) {
               continue;
            }
            if ((t - DRAWS) % 9 == 0) {
               this.stage.hurt(hunter, 0.055F);
            }
            // it pushes, and cannot push over the wall: the rim is higher than a step
            double l = Math.max(1, Math.hypot(x - m[0], z - m[1]));
            hunter.push((x - m[0]) / l * 0.045, 0, (z - m[1]) / l * 0.045);
            hunter.hurtMarked = true;
         }
      }
      if (t >= DRAWS + BLOWS + 24) {
         this.breath = -1;
         this.head.state(WATCHES);
      }
   }

   // ---------------------------------------------------------------- tail

   private void tail(ServerPlayer hunter) {
      double x = this.stage.x(hunter.getX()), z = this.stage.z(hunter.getZ());
      // over the open north half of the rim, never through the gate or its own neck
      double a = Math.toRadians(180 + (this.stage.level.random.nextDouble() * 2 - 1) * 55), rx = 24 * Math.sin(a), rz = 24 * Math.cos(a);
      this.tailX = rx;
      this.tailZ = rz;
      this.tailYaw = yaw(x - rx, z - rz);
      this.tail = 0;
      this.struck.clear();
      this.struckLord = false;
      this.stage.prop("tail", rx, 0, rz, (float)this.tailYaw, 1).passing(GONE + 4);
      this.stage.sound(SoundEvents.WARDEN_DIG, rx, 0, rz, 5.0F, 0.5F);
   }

   private boolean under(double x, double z, double more) {
      double a = Math.toRadians(this.tailYaw), dx = -Math.sin(a), dz = Math.cos(a), px = x - this.tailX, pz = z - this.tailZ, along = px * dx + pz * dz;
      return along > 0 && along < TAIL_LONG && Math.abs(px * dz - pz * dx) < TAIL_HALF + more;
   }

   private void lash() {
      if (this.tail < 0) {
         return;
      }
      int t = this.tail++;
      if (t < FALLS && t % 6 == 0) {
         lane(this.stage.level, this.stage.world(this.tailX, 0, this.tailZ), this.tailYaw, TAIL_LONG, TAIL_HALF, ROSE);
         this.stage.sound(SoundEvents.GRINDSTONE_USE, this.tailX, 4, this.tailZ, 3.0F, 0.4F + t * 0.008F);
      }
      if (t == FALLS) {
         this.stage.sound(SoundEvents.GENERIC_EXPLODE.value(), 0, 1, 0, 4.0F, 0.5F);
         this.stage.sound(SoundEvents.ANVIL_LAND, 0, 1, 0, 3.0F, 0.4F);
         double a = Math.toRadians(this.tailYaw), dx = -Math.sin(a), dz = Math.cos(a);
         for (double s = 2; s < TAIL_LONG; s += 3) {
            Vec3 at = this.stage.world(this.tailX + dx * s, 0.4, this.tailZ + dz * s);
            Fx.shards(this.stage.level, at.x, at.y, at.z, 9, 1.8, 0.35, 0x8A9088);
         }
         for (ServerPlayer hunter : this.stage.hunters()) {
            double x = this.stage.x(hunter.getX()), z = this.stage.z(hunter.getZ());
            if (this.stage.y(hunter.getY()) > -1.5 && this.stage.y(hunter.getY()) < 5 && this.under(x, z, 0.2) && this.struck.add(hunter)) {
               this.stage.hurt(hunter, 0.22F);
               double px = x - this.tailX, pz = z - this.tailZ, off = px * dz - pz * dx >= 0 ? 1 : -1;
               Fight.throwBack(hunter, hunter.getX() - dz * off, hunter.getZ() + dx * off, 5, 0.45);
            }
         }
         Vec3 mid = this.stage.world(0, 0, 0);
         for (Mob mob : this.stage.level.getEntitiesOfClass(Mob.class, new AABB(mid.x - 24, mid.y - 2, mid.z - 24, mid.x + 24, mid.y + 8, mid.z + 24), Mob::isAlive)) {
            if (this.under(this.stage.x(mob.getX()), this.stage.z(mob.getZ()), mob.getBbWidth() * 0.4)) {
               if (mob == this.stage.lord()) {
                  if (!this.struckLord) {
                     this.struckLord = true;
                     this.lulled(mob, this.stage.hunters().stream().findFirst().orElse(null), 0.05F);
                  }
               } else if (mob instanceof FloorMob one) {
                  this.stage.hurt(one, 0.8F);
               }
            }
         }
      }
      if (t >= GONE) {
         this.tail = -1;
      }
   }

   // ---------------------------------------------------------------- its part in the fight

   void phase(int phase) {
      this.phase = phase;
      if (phase >= 2 && this.head != null && this.head.state() == ASLEEP) {
         this.head.state(WAKES);
         this.stage.sound(SoundEvents.WARDEN_EMERGE, 0, 12, 14, 8.0F, 0.5F);
      }
      this.breathNext = this.stage.age + 130;
      this.tailNext = this.stage.age + 90;
   }

   /** The Lord calls on the rest of itself. */
   void hurry() {
      this.scaleNext = Math.min(this.scaleNext, this.stage.age + 8);
      if (this.breath < 0 && this.tail < 0) {
         this.tailNext = Math.min(this.tailNext, this.stage.age + 50);
      }
   }

   private void joins() {
      Mob lord = this.stage.lord();
      if (lord == null || !lord.isAlive() || this.stage.won) {
         return;
      }
      int now = this.stage.age;
      if (this.scaleNext == 0) {
         this.scaleNext = now + 180;
      }
      if (now >= this.scaleNext) {
         this.scaleNext = now + 280;
         this.shed(2 + this.phase / 2);
      }
      // the head and the tail reach only the summit
      List<ServerPlayer> up = this.stage.hunters().stream().filter(p -> this.stage.y(p.getY()) > -2 && Math.hypot(this.stage.x(p.getX()), this.stage.z(p.getZ())) < 22).toList();
      if (up.isEmpty() || this.breath >= 0 || this.tail >= 0) {
         return;
      }
      if (this.phase >= 2 && now >= this.breathNext) {
         this.breathNext = now + 400;
         this.tailNext = Math.max(this.tailNext, now + 170);
         this.breath = 0;
      } else if (this.phase >= 3 && now >= this.tailNext) {
         this.tailNext = now + 280;
         this.breathNext = Math.max(this.breathNext, now + 150);
         this.tail(up.get(this.stage.level.random.nextInt(up.size())));
      }
   }

   /**
    * The pack's Earthloong keeps a count in its own data, {@code havetarget}: set to 15 as it bites, 60 as it gathers, 75 as it roars,
    * then counted down to its next move. So its roar can be drawn on the ground, and a bite held back until it has been seen.
    */
   private void guest() {
      Mob lord = this.stage.lord();
      if (lord == null || lord instanceof GateLord || !lord.isAlive()) {
         return;
      }
      var data = lord.getPersistentData();
      if (!data.contains("havetarget")) {
         return;
      }
      double now = data.getDouble("havetarget");
      if (now >= 70 && now > this.count + 5) {
         for (int t = 0; t < 27; t += 3) {
            this.stage.after(t + 1, () -> DeepBoss.circle(this.stage.level, lord.getX(), lord.getY() + 0.15, lord.getZ(), 7.5, ROSE, 50));
         }
         this.stage.sound(SoundEvents.WARDEN_SONIC_CHARGE, this.stage.x(lord.getX()), this.stage.y(lord.getY()) + 1, this.stage.z(lord.getZ()), 3.0F, 0.6F);
      } else if (now >= 50 && now > this.count + 5) {
         this.stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, this.stage.x(lord.getX()), this.stage.y(lord.getY()) + 1, this.stage.z(lord.getZ()), 3.0F, 0.5F);
      }
      if (now > 2) {
         this.held = 0;
      } else if (now > 0 && this.held < 12 && this.stage.hunters().stream().anyMatch(p -> p.distanceTo(lord) < 6.5)) {
         if (this.held++ % 3 == 0) {
            DeepBoss.circle(this.stage.level, lord.getX(), lord.getY() + 0.15, lord.getZ(), 4.9, ROSE, 34);
         }
         now = 2;
         data.putDouble("havetarget", now);
      }
      this.count = now;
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
      for (Fin fin : this.fins) {
         if (fin.at >= 0 && ++fin.at >= STILL) {
            fin.at = -1;
            fin.prop.state(0);
         }
      }
      this.fall();
      if (this.stage.won) {
         return;
      }
      this.breathe();
      this.lash();
      this.guest();
      this.joins();
   }
}
