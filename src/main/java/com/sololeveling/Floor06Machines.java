package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The four machines of floor 6 (docs/floors/06-pump-house.md, 6). Every blow of theirs lands on a lub of {@link Floor06Pump}. */
public final class Floor06Machines {
   /** Told to the art: its valves stand open whatever the beat. A Turncock's: it has torn the wheel off its own tank. */
   public static final int GAPING = 0;
   /** What is left of a hunter's blow while the valves are shut. */
   private static final float HIDE = 0.8F;

   private Floor06Machines() {
   }

   // ---------------------------------------------------------------- what they share

   public abstract static class Machine extends FloorMob {
      /** Where it stands guard. */
      Vec3 post;

      Machine(EntityType<? extends Machine> type, Level level) {
         super(type, level);
      }

      /** Its body looks where it is turned, at once: what is drawn is what hits. */
      @Override
      protected BodyRotationControl createBodyControl() {
         return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
               Machine.this.yBodyRot = Machine.this.getYRot();
               Machine.this.yHeadRot = Machine.this.getYRot();
            }
         };
      }

      /** Broken off: whatever it had announced on the floor does not come. */
      @Override
      protected void act(int act) {
         if (act == REEL) {
            this.clearFloor();
         }
         super.act(act);
      }

      Floor06Pump pump() {
         return ((Floor06)this.stage.plan).pump;
      }

      /**
       * Begins an attack whose blow lands this many ticks on, if that is a lub; false if it is not yet time. Its art is
       * told the length of the warning by {@link #form}.
       */
      boolean begin(int act, int ticks) {
         if (!this.pump().fits(ticks)) {
            return false;
         }
         this.form(ticks);
         this.act(act);
         return true;
      }

      @Override
      public void show(int act) {
         this.form(24);
         super.show(act);
      }

      int heavy() {
         return this.pump().period();
      }

      /** The blow lands now: on a lub, and never sooner than the hunter was promised. */
      boolean lands(int least) {
         return this.age >= Math.min(least, this.form()) && this.pump().lub();
      }

      void rest(int beats) {
         this.done(beats * this.pump().period() - this.pump().period() / 2);
      }

      /** Thrown out of what it was doing. */
      void jolt() {
         if (this.canReel()) {
            this.act(REEL);
         }
      }

      boolean gaping() {
         return this.flag(GAPING);
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (!this.level().isClientSide && this.stage != null && source.getEntity() instanceof ServerPlayer hunter) {
            Floor06 floor = (Floor06)this.stage.plan;
            if (floor.thinned.getOrDefault(hunter.getUUID(), 0L) > this.level().getGameTime()) {
               amount *= Floor06.THINNED;
            }
            // "Valves": the hide takes a fifth off every blow; with the valves up it takes nothing
            if (!this.gaping() && !floor.pump.open()) {
               amount *= HIDE;
            }
         }
         float before = this.getHealth();
         boolean hit = super.hurt(source, amount);
         if (hit && !this.level().isClientSide && source.getEntity() instanceof ServerPlayer) {
            this.struck((before - this.getHealth()) / this.getMaxHealth());
         }
         return hit;
      }

      /** A hunter's blow took this share of its health. */
      void struck(float share) {
      }

      /** Something to stand on here, no more than a step up or down. */
      boolean footing(double x, double z) {
         for (int dy = 1; dy >= -2; dy--) {
            BlockPos at = BlockPos.containing(x, this.getY() + dy - 0.2, z);
            if (!this.level().getBlockState(at).getCollisionShape(this.level(), at).isEmpty()) {
               return true;
            }
         }
         return false;
      }

      boolean sees(ServerPlayer hunter, double high) {
         return this.level().clip(new ClipContext(this.position().add(0, high, 0), hunter.position().add(0, 1, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
      }

      /** Draws a hunter along the ground, on top of their own steps: they can still run or dodge against it. */
      static void pull(ServerPlayer hunter, double x, double z, double force) {
         Vec3 own = hunter.getKnownMovement();
         hunter.setDeltaMovement(own.x * 0.546 + x * force, hunter.getDeltaMovement().y, own.z * 0.546 + z * force);
         hunter.hurtMarked = true;
      }

      /** Slides one tick along the ground this way, unless it would leave the deck. */
      boolean glide(double x, double z, double speed) {
         double l = Math.hypot(x, z), out = this.getBbWidth() * 0.5 + 0.9;
         if (l < 0.01 || !this.onGround()) {
            return false;
         }
         x /= l;
         z /= l;
         if (!this.footing(this.getX() + x * out, this.getZ() + z * out) || !this.footing(this.getX() + x * out * 0.5, this.getZ() + z * out * 0.5)) {
            return false;
         }
         this.setDeltaMovement(x * speed, this.getDeltaMovement().y, z * speed);
         this.hasImpulse = true;
         return true;
      }

      /** Walks to a place this near the hunter, so many degrees round them from where it stands; straight on where there is no floor for that. */
      void flank(ServerPlayer hunter, double near, double degrees, double speed) {
         double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()) + Math.toRadians(degrees);
         double x = hunter.getX() + Math.cos(a) * near, z = hunter.getZ() + Math.sin(a) * near;
         if (!this.footing(x, z) || !this.getNavigation().moveTo(x, hunter.getY(), z, speed)) {
            this.getNavigation().moveTo(hunter, speed);
         }
      }

      /** One point of light on the floor. */
      static void dot(ServerLevel level, double x, double y, double z, int colour) {
         circle(level, x, y, z, 0.0, colour, 1);
      }

      /** Keeps to its post: false if it is to walk home first. */
      boolean guard(double reach) {
         if (this.post != null && this.distanceToSqr(this.post) > reach * reach) {
            if (this.tickCount % 10 == 0) {
               this.getNavigation().moveTo(this.post.x, this.post.y, this.post.z, 1.0);
            }
            return false;
         }
         return true;
      }
   }

   // ---------------------------------------------------------------- the Spigot

   public static final class Spigot extends Machine {
      public static final int SPURT = FIRST, BURST = FIRST + 1, JET = FIRST + 2, SCUTTLE = FIRST + 3;
      /** Ticks the jet takes from one side to the other, how many degrees that is, and how far it reaches. */
      public static final int SWEEP = 24;
      private static final float ARC = 84.0F;
      private static final double JETS = 8.0;
      private Vec3 bolt, way;
      private boolean fired;
      /** Shots from this place, and what the jet has done: which way it goes, where it began, whom it met. */
      private int shots, side = 1;
      private float start;
      private final Set<UUID> met = new HashSet<>();

      public Spigot(EntityType<? extends Spigot> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "spigot";
      }

      @Override
      protected int waking() {
         return 14;
      }

      @Override
      protected int dying() {
         return 30;
      }

      @Override
      public void knockback(double strength, double x, double z) {
         super.knockback(strength * 2.0, x, z);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.getNavigation().stop();
         this.face(hunter.getX(), hunter.getZ(), 20.0F);
         if (this.pump().lub() && this.onGround()) {
            this.hop(hunter, distance);
            return;
         }
         if (this.gap > 0 || Math.abs(hunter.getY() - this.getY()) > 6.0) {
            return;
         }
         if (this.shots >= 3 && this.onGround()) {
            // it has given itself away here: off to another pipe
            this.shots = 0;
            Vec3 to = this.pipe(hunter);
            if (to != null) {
               this.act(SCUTTLE);
               this.getNavigation().moveTo(to.x, to.y, to.z, 1.9);
               this.sound(SoundEvents.CHAIN_PLACE, 1.0F, 1.6F);
               return;
            }
         }
         if (distance < 2.6 && (this.getHealth() < this.getMaxHealth() * 0.6F || (this.getId() + this.tickCount / 40) % 3 == 0)) {
            if (this.begin(BURST, Math.max(24, this.heavy()))) {
               return;
            }
         }
         if (distance < 10.5 && this.sees(hunter, 0.8)) {
            if (this.shots == 1 && distance < JETS - 0.5) {
               if (this.begin(JET, Math.max(20, this.pump().light()))) {
                  this.side = this.random.nextBoolean() ? 1 : -1;
               }
            } else if (distance > 2.0) {
               this.begin(SPURT, this.pump().light());
            }
         }
      }

      /** A place to shoot from next: beside a vent if one is near enough, else anywhere with floor, never too near the hunter. */
      private Vec3 pipe(ServerPlayer hunter) {
         List<Vec3> all = new ArrayList<>();
         for (int i = 0; i < 14; i++) {
            Vec3 vent = this.pump().vent(i);
            double a = this.random.nextDouble() * Math.PI * 2;
            all.add(vent.add(Math.cos(a) * 3.1, 0.0, Math.sin(a) * 3.1));
         }
         for (int i = 0; i < 12; i++) {
            double a = this.random.nextDouble() * Math.PI * 2, far = 4.5 + 4.0 * this.random.nextDouble();
            all.add(this.position().add(Math.cos(a) * far, 0.0, Math.sin(a) * far));
         }
         int tried = 0;
         for (Vec3 to : all) {
            double own = to.distanceTo(this.position()), his = Math.hypot(to.x - hunter.getX(), to.z - hunter.getZ());
            if (own < 4.0 || own > 11.0 || his < 4.5 || his > 10.0 || Math.abs(to.y - this.getY()) > 1.5 || !this.footing(to.x, to.z)) {
               continue;
            }
            Path path = this.getNavigation().createPath(BlockPos.containing(to.x, to.y + 0.1, to.z), 0);
            if (path != null && path.canReach()) {
               return to;
            }
            if (++tried >= 5) {
               break;
            }
         }
         return null;
      }

      private void turn(float yaw, float speed) {
         float now = Mth.approachDegrees(this.getYRot(), yaw, speed);
         this.setYRot(now);
         this.yBodyRot = now;
         this.setYHeadRot(now);
      }

      /** The jet: aimed to one side of the hunter, then drawn across to the other. It is low: a jump clears it. */
      private void jet(ServerLevel level) {
         int form = this.form(), t = this.age - form;
         if (!this.fired) {
            ServerPlayer hunter = this.nearest();
            if (hunter != null && this.age < form - 4) {
               float to = (float)Math.toDegrees(Mth.atan2(hunter.getZ() - this.getZ(), hunter.getX() - this.getX())) - 90.0F;
               this.turn(to - this.side * ARC / 2, 14.0F);
            }
            if (this.age % 6 == 1) {
               this.sound(SoundEvents.FIRE_EXTINGUISH, 0.8F, 1.0F + 0.8F * this.age / Math.max(1, form));
            }
            if (this.age % 3 == 0) {
               // the whole fan it will cross
               for (int i = 0; i <= 10; i++) {
                  double a = Math.toRadians(this.getYRot() + this.side * ARC * i / 10);
                  dot(level, this.getX() - Math.sin(a) * JETS, this.getY() + 0.15, this.getZ() + Math.cos(a) * JETS, 0xFF9A3C);
                  if (i == 0 || i == 10) {
                     for (int d = 1; d < 7; d++) {
                        dot(level, this.getX() - Math.sin(a) * d * 1.15, this.getY() + 0.15, this.getZ() + Math.cos(a) * d * 1.15, 0xFF9A3C);
                     }
                  }
               }
            }
            if (this.lands(20)) {
               this.fired = true;
               this.start = this.getYRot();
               this.met.clear();
               this.sound(SoundEvents.WIND_CHARGE_BURST.value(), 1.2F, 1.5F);
            }
            return;
         }
         if (t > SWEEP) {
            if (t >= SWEEP + 9) {
               this.shots++;
               this.rest(3);
            }
            return;
         }
         this.turn(this.start + this.side * ARC * t / SWEEP, 30.0F);
         double a = Math.toRadians(this.getYRot()), ax = -Math.sin(a), az = Math.cos(a);
         Vec3 lip = this.position().add(ax * 0.7, 0.7, az * 0.7);
         HitResult wall = level.clip(new ClipContext(lip, lip.add(ax * JETS, 0.0, az * JETS), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
         double far = wall.getType() == HitResult.Type.MISS ? JETS : wall.getLocation().distanceTo(lip);
         for (double d = 0.2; d < far; d += 0.5) {
            level.sendParticles(((int)(d * 2) + t) % 4 == 0 ? ParticleTypes.WITCH : ParticleTypes.CLOUD, lip.x + ax * d, lip.y - 0.02 * d, lip.z + az * d, 0, ax, 0.03, az, 0.25);
         }
         if (t % 3 == 0) {
            this.sound(SoundEvents.LAVA_EXTINGUISH, 0.9F, 1.5F);
         }
         for (ServerPlayer player : this.hunters(JETS + 4.0)) {
            double dx = player.getX() - this.getX(), dz = player.getZ() - this.getZ(), on = dx * ax + dz * az;
            if (on > 0.2 && on < far + 1.0 && Math.abs(dx * az - dz * ax) < 0.75 && player.getY() < this.getY() + 0.95 && player.getY() > this.getY() - 1.6 && this.met.add(player.getUUID()) && this.burnt(player, 0.6F)) {
               Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(this) * 0.7, 0.28);
               Wounds.add(player, Wounds.Kind.BURN, this, 1);
            }
         }
      }

      /** One hop to a beat, along the way there, never over an edge. */
      private void hop(ServerPlayer hunter, double distance) {
         double dx = hunter.getX() - this.getX(), dz = hunter.getZ() - this.getZ();
         boolean back = distance < 4.0 && this.getHealth() > this.getMaxHealth() * 0.6F, stay = distance >= 5.0 && distance <= 8.0;
         if (back || stay) {
            // away, or round
            double t = dx;
            dx = back ? -dx : (this.getId() & 1) == 0 ? dz : -dz;
            dz = back ? -dz : (this.getId() & 1) == 0 ? -t : t;
         } else {
            Path path = this.getNavigation().createPath(hunter, 1);
            if (path != null && !path.isDone()) {
               Vec3 next = path.getEntityPosAtNode(this, Math.min(path.getNodeCount() - 1, path.getNextNodeIndex() + 2));
               dx = next.x - this.getX();
               dz = next.z - this.getZ();
            }
         }
         double l = Math.max(0.01, Math.hypot(dx, dz));
         dx /= l;
         dz /= l;
         double far = 2.5;
         if (!this.footing(this.getX() + dx * 3.0, this.getZ() + dz * 3.0) || !this.footing(this.getX() + dx * 1.6, this.getZ() + dz * 1.6)) {
            far = this.footing(this.getX() + dx * 1.2, this.getZ() + dz * 1.2) ? 0.9 : 0.0;
         }
         this.setDeltaMovement(dx * far * 0.155, 0.36, dz * far * 0.155);
         this.hasImpulse = true;
         this.sound(SoundEvents.COPPER_BULB_TURN_ON, 0.8F, 1.2F);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (act == JET) {
            this.jet(level);
            return;
         }
         if (act == SCUTTLE) {
            if (this.age % 3 == 1) {
               this.sound(SoundEvents.COPPER_STEP, 0.8F, 1.6F);
               level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 1, 0.2, 0.0, 0.2, 0.02);
            }
            if (this.age > 3 && this.getNavigation().isDone() || this.age >= 44) {
               this.getNavigation().stop();
               this.sound(SoundEvents.COPPER_BULB_TURN_ON, 1.0F, 0.8F);
               this.done(6);
            }
            return;
         }
         ServerPlayer hunter = this.nearest();
         if (act == SPURT) {
            if (this.bolt != null) {
               this.fly(level);
               return;
            }
            if (this.fired) {
               // the tap comes down again
               if (this.age >= this.form() + 11) {
                  this.shots++;
                  this.rest(3);
               }
               return;
            }
            if (hunter != null && this.age < this.form() - 3) {
               this.face(hunter.getX(), hunter.getZ(), 16.0F);
               this.way = hunter.position().add(0, 0.9, 0);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.BREEZE_INHALE, 0.6F, 1.7F);
            }
            if (this.age % 3 == 0) {
               Vec3 lip = this.ahead(0.75);
               level.sendParticles(ParticleTypes.WITCH, lip.x, this.getY() + 0.75, lip.z, 2, 0.05, 0.05, 0.05, 0.0);
            }
            if (this.lands(12)) {
               this.fired = true;
               this.bolt = this.ahead(0.8).add(0, 0.7, 0);
               Vec3 to = this.way == null ? this.ahead(5) : this.way;
               this.way = to.subtract(this.bolt).normalize();
               this.sound(SoundEvents.BREEZE_SHOOT, 1.0F, 1.6F);
            }
            return;
         }
         // it squats and whistles, and the ring goes where it goes
         if (this.age == 1) {
            this.sound(SoundEvents.BREEZE_SLIDE, 1.2F, 1.8F);
         }
         if (this.age % 3 == 0) {
            circle(level, this.getX(), this.getY() + 0.15, this.getZ(), 2.5 * WIDER, 0xFF7A2A, 30);
            level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 1.3, this.getZ(), 2, 0.1, 0.0, 0.1, 0.06);
         }
         if (this.age % 6 == 0) {
            this.sound(SoundEvents.NOTE_BLOCK_FLUTE.value(), 0.7F, 1.2F + 0.8F * this.age / Math.max(1, this.form()));
         }
         if (this.lands(20)) {
            this.sound(SoundEvents.GLASS_BREAK, 2.0F, 0.6F);
            this.sound(SoundEvents.WIND_CHARGE_BURST.value(), 1.6F, 0.8F);
            Fx.ring(level, this.getX(), this.getY() + 0.3, this.getZ(), 0xB060FF);
            Fx.shards(level, this.getX(), this.getY() + 0.8, this.getZ(), 70, 0.9, 0.7, 0xB060FF);
            Fight.burst(this, this.getX(), this.getY(), this.getZ(), 2.5 * WIDER, this.power(1.4F), Fight.blocks(this) * 1.5);
            this.roomHurt(this.getMaxHealth() * 20.0F);
         }
      }

      private void fly(ServerLevel level) {
         for (int i = 0; i < 3; i++) {
            Vec3 next = this.bolt.add(this.way.scale(0.45));
            if (level.clip(new ClipContext(this.bolt, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS || next.distanceToSqr(this.position()) > 121.0) {
               this.bolt = null;
               Fx.shards(level, next.x, next.y, next.z, 8, 0.2, 0.2, 0xA060FF);
               return;
            }
            this.bolt = next;
            Fx.motes(level, next.x, next.y, next.z, 2, 0.05, 0.0, 0xC9A2FF);
            level.sendParticles(ParticleTypes.WITCH, next.x, next.y, next.z, 1, 0.03, 0.03, 0.03, 0.0);
            for (ServerPlayer player : this.hunters(16.0)) {
               if (player.getBoundingBox().inflate(0.35).contains(next)) {
                  if (this.burnt(player, 0.6F)) {
                     Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(this) * 0.7, 0.25);
                  }
                  Fx.shards(level, next.x, next.y, next.z, 14, 0.3, 0.3, 0xA060FF);
                  this.bolt = null;
                  return;
               }
            }
         }
      }

      @Override
      protected void act(int act) {
         this.bolt = null;
         this.fired = false;
         super.act(act);
      }
   }

   // ---------------------------------------------------------------- the Turncock

   public static final class Turncock extends Machine {
      public static final int LUBDUB = FIRST, PROD = FIRST + 1, FORCE = FIRST + 2, HURL = FIRST + 3;
      /** Blocks a tick its thrown wheel flies. Its art moves it by the same. */
      public static final float FLIES = 0.95F;
      private int blows, next;
      private long forceAfter, hurlAfter, bareUntil;
      /** Which side it goes round by, and where its stride of this beat goes. */
      private int side = (this.getId() & 1) == 0 ? 1 : -1;
      private Vec3 stride, aim;
      private FloorProp disc;
      private Vec3 discAt, discWay;
      private int discFor;
      private float slipped;
      private Vec3 plate;

      public Turncock(EntityType<? extends Turncock> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "turncock";
      }

      @Override
      protected int waking() {
         return 24;
      }

      @Override
      protected int dying() {
         return 70;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.hurlAfter = level.getGameTime() + 50;
      }

      /** It walks as the pumps do: a stride on the lub, a shorter one on the dub, and stands between. */
      private void march(ServerPlayer hunter, double distance) {
         long stroke = this.pump().stroke();
         boolean lub = this.pump().in() == stroke;
         if (stroke == 0) {
            this.sound(SoundEvents.COPPER_STEP, lub ? 1.4F : 1.0F, lub ? 0.5F : 0.65F);
         }
         if (distance > 4.2 || Math.abs(hunter.getY() - this.getY()) > 2.5) {
            this.stride = null;
            if (this.tickCount % 8 == 0 || this.tickCount % 3 == 0 && this.getNavigation().isDone()) {
               this.flank(hunter, 3.0, 50.0 * this.side, 1.0);
            }
            this.getNavigation().setSpeedModifier(stroke < (lub ? 8 : 6) ? 2.2 - 0.15 * this.pump().step() : 0.3);
            if (distance < 8.0) {
               this.face(hunter.getX(), hunter.getZ(), 9.0F);
            }
            return;
         }
         this.getNavigation().stop();
         this.face(hunter.getX(), hunter.getZ(), 9.0F);
         if (stroke == 0) {
            double x = hunter.getX() - this.getX(), z = hunter.getZ() - this.getZ();
            // away after a blow, in for the next, else round
            this.stride = this.gap > this.pump().period() && distance < 3.4 ? new Vec3(-x, 0, -z) : this.gap <= 0 && distance > 3.2 ? new Vec3(x, 0, z) : new Vec3(-z * this.side, 0, x * this.side);
         }
         if (this.stride != null && stroke < (lub ? 5 : 4) && !this.glide(this.stride.x, this.stride.z, 0.28)) {
            this.stride = null;
            this.side = -this.side;
         }
      }

      /** The hunter who stands furthest back, within a throw. */
      private ServerPlayer back() {
         ServerPlayer best = null;
         double far = 6.0;
         for (ServerPlayer player : this.hunters(18.0)) {
            double d = flat(this.getX(), this.getZ(), player);
            if (d > far && Math.abs(player.getY() - this.getY()) < 6.0 && this.sees(player, 1.8)) {
               far = d;
               best = player;
            }
         }
         return best;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.discAt != null) {
            this.roll(level);
         }
         if (this.gaping() && this.act() != HURL && level.getGameTime() >= this.bareUntil) {
            // it has screwed on another
            this.flag(GAPING, false);
            this.sound(SoundEvents.CHAIN_PLACE, 1.0F, 0.8F);
         }
      }

      /** Lets the wheel go: it flies straight and spins, and whoever parries it strikes it down. */
      private void loose(ServerLevel level) {
         Vec3 from = this.ahead(1.0).add(0, 1.6, 0), way = (this.aim == null ? this.ahead(8.0).add(0, 1, 0) : this.aim).subtract(from);
         double flat = Math.max(0.5, way.horizontalDistance());
         int slope = (int)Math.round(Math.clamp(way.y / flat, -1.0, 1.0) * 200.0);
         this.discWay = new Vec3(way.x / flat, slope / 200.0, way.z / flat);
         this.discAt = from;
         this.discFor = 0;
         float yaw = (float)Math.toDegrees(Mth.atan2(way.z, way.x)) - 90.0F;
         this.disc = this.stage.prop("disc", this.stage.x(from.x), this.stage.y(from.y), this.stage.z(from.z), yaw, 1000 + slope).passing(26);
         this.sound(SoundEvents.TRIDENT_THROW.value(), 1.6F, 0.6F);
      }

      private void roll(ServerLevel level) {
         if (++this.discFor > 22) {
            this.shatter(level, false);
            return;
         }
         if (this.discFor % 3 == 0) {
            level.playSound(null, this.discAt.x, this.discAt.y, this.discAt.z, SoundEvents.PLAYER_ATTACK_SWEEP, net.minecraft.sounds.SoundSource.HOSTILE, 0.8F, 1.5F);
         }
         for (int i = 0; i < 2; i++) {
            Vec3 next = this.discAt.add(this.discWay.scale(FLIES * 0.5));
            if (level.clip(new ClipContext(this.discAt, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS) {
               this.shatter(level, true);
               return;
            }
            this.discAt = next;
            for (ServerPlayer player : this.hunters(40.0)) {
               if (player.getBoundingBox().inflate(0.5, 0.25, 0.5).contains(next)) {
                  if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(1.1F))) {
                     Fight.throwBack(player, next.x - this.discWay.x * 3.0, next.z - this.discWay.z * 3.0, Fight.blocks(this), 0.36);
                     Wounds.add(player, Wounds.Kind.DENT, this, 1);
                  }
                  this.shatter(level, false);
                  return;
               }
            }
         }
         level.sendParticles(ParticleTypes.CRIT, this.discAt.x, this.discAt.y, this.discAt.z, 2, 0.2, 0.05, 0.2, 0.05);
      }

      private void shatter(ServerLevel level, boolean splash) {
         Vec3 at = this.discAt;
         this.discAt = null;
         if (this.disc != null) {
            this.disc.discard();
            this.disc = null;
         }
         Fx.shards(level, at.x, at.y, at.z, 22, 0.5, 0.4, 0xB83A30);
         level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, 1.5F);
         if (splash) {
            Fight.burst(this, at.x, at.y - 0.5, at.z, 1.2 * WIDER, this.power(0.5F), 2.0);
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.march(hunter, distance);
         int heavy = Math.max(24, this.heavy());
         if (this.gap <= 0 && !this.gaping() && level.getGameTime() >= this.hurlAfter && this.discAt == null && this.pump().fits(heavy)) {
            ServerPlayer far = this.back();
            if (far != null && this.begin(HURL, heavy)) {
               this.prey(far);
               this.blows = 0;
               this.aim = null;
               this.hurlAfter = level.getGameTime() + 9L * this.heavy();
               return;
            }
         }
         if (this.gap > 0 || Math.abs(hunter.getY() - this.getY()) > 2.5) {
            return;
         }
         if (level.getGameTime() >= this.forceAfter && this.pump().vents) {
            Vec3 at = this.beside(hunter);
            if (at != null && this.begin(FORCE, Math.max(24, this.heavy()))) {
               this.plate = at;
               this.slipped = 0.0F;
               this.forceAfter = level.getGameTime() + 8L * this.heavy();
               this.mark(at.x, at.y, at.z, 2.0, this.form(), 0.9F, 0xFF9A3C, () -> {
                  this.pump().steam(at, true);
                  this.pump().scald(at);
               });
               return;
            }
         }
         int light = this.pump().light();
         if (this.next == 0 && distance < 3.9 && this.pump().fits(light) && this.pump().claim(hunter, light)) {
            this.blows = 0;
            this.begin(LUBDUB, light);
         } else if (this.next == 1 && distance < 6.0 && this.pump().fits(Math.max(20, this.heavy())) && this.pump().claim(hunter, Math.max(20, this.heavy()))) {
            this.blows = 0;
            this.begin(PROD, Math.max(20, this.heavy()));
         } else if (this.next == 1 && distance > 7.0) {
            this.next = 0;
         }
      }

      /** A vent within reach of its key with the hunter on it. */
      private Vec3 beside(ServerPlayer hunter) {
         for (int i = 0; i < 14; i++) {
            Vec3 at = this.pump().vent(i);
            if (at.distanceToSqr(this.position()) < 16.0 && at.distanceToSqr(this.position()) > 1.5 && at.distanceToSqr(hunter.position()) < 7.0) {
               return at;
            }
         }
         return null;
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act == FORCE) {
            if (this.plate != null) {
               this.face(this.plate.x, this.plate.z, 12.0F);
            }
            if (this.age % 7 == 1) {
               this.sound(SoundEvents.GRINDSTONE_USE, 0.9F, 0.7F + this.age * 0.01F);
            }
            if (this.age >= this.form() + 12) {
               this.rest(3);
            }
            return;
         }
         if (act == HURL) {
            int tear = this.form() * 2 / 5;
            if (this.blows == 0 && hunter != null && this.age < this.form() - 4) {
               this.face(hunter.getX(), hunter.getZ(), 10.0F);
               this.aim = hunter.position().add(0, 0.9, 0);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.CHAIN_PLACE, 1.4F, 0.6F);
            }
            if (this.age == tear) {
               // off its own tank: that stands open until it finds another
               this.flag(GAPING, true);
               this.bareUntil = level.getGameTime() + 5L * this.heavy() + this.form();
               this.sound(SoundEvents.ANVIL_LAND, 0.9F, 1.7F);
               this.sound(SoundEvents.LAVA_EXTINGUISH, 1.4F, 1.1F);
               Vec3 tank = this.ahead(-0.7);
               level.sendParticles(ParticleTypes.CLOUD, tank.x, this.getY() + 1.8, tank.z, 14, 0.15, 0.2, 0.15, 0.12);
            }
            if (this.blows == 0 && this.age > tear && this.age % 3 == 0 && this.aim != null) {
               Vec3 way = this.aim.subtract(this.position());
               for (double d = 1.5; d < way.horizontalDistance(); d += 1.2) {
                  double k = d / way.horizontalDistance();
                  dot(level, this.getX() + way.x * k, this.getY() + 1.3 + (way.y - 1.3) * k, this.getZ() + way.z * k, 0xD0382E);
               }
            }
            if (this.blows == 0 && this.lands(20)) {
               this.blows = 1;
               this.loose(level);
            }
            if (this.blows == 1 && this.age >= this.form() + 17) {
               this.rest(3);
            }
            return;
         }
         if (hunter != null && this.age < this.form() * 0.7) {
            this.face(hunter.getX(), hunter.getZ(), act == PROD ? 7.0F : 10.0F);
         }
         if (act == LUBDUB) {
            if (this.age == 1 || this.age == 5 || this.age == 9) {
               this.sound(SoundEvents.CHAIN_PLACE, 1.0F, 0.7F + this.age * 0.05F);
            }
            if (this.blows == 0 && this.lands(12)) {
               this.blows = 1;
               this.sweep(level, 0.7F, 0.9F);
            } else if (this.blows == 1 && this.pump().dub()) {
               this.blows = 2;
               this.sweep(level, 0.9F, 0.7F);
               this.next = 1;
            } else if (this.blows == 2 && this.age >= this.form() + Floor06Pump.DUB[this.pump().step()] + 14) {
               this.rest(3);
            }
            return;
         }
         if (this.age == 1) {
            this.sound(SoundEvents.FIRE_EXTINGUISH, 0.9F, 0.5F);
         }
         if (this.age % 4 == 0 && this.blows == 0) {
            Vec3 tip = this.ahead(2.4);
            level.sendParticles(ParticleTypes.CLOUD, tip.x, this.getY() + 1.3, tip.z, 1, 0.05, 0.05, 0.05, 0.01);
         }
         if (this.blows == 0 && this.lands(20)) {
            this.blows = 1;
            this.next = 0;
            this.lunge(0.32, 0.02);
            this.sound(SoundEvents.IRON_GOLEM_ATTACK, 1.4F, 0.7F);
            double a = Math.toRadians(this.getYRot()), ax = -Math.sin(a), az = Math.cos(a);
            for (int i = 1; i <= 6; i++) {
               level.sendParticles(ParticleTypes.CRIT, this.getX() + ax * i, this.getY() + 1.3, this.getZ() + az * i, 3, 0.1, 0.1, 0.1, 0.1);
            }
            for (ServerPlayer player : this.hunters(9.0)) {
               double dx = player.getX() - this.getX(), dz = player.getZ() - this.getZ(), on = dx * ax + dz * az, side = Math.abs(dx * az - dz * ax);
               if (on > -0.3 && on <= 6.3 && side <= 1.0 && Math.abs(player.getY() - this.getY()) < 2.5 && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(1.2F))) {
                  Fight.throwBack(player, player.getX() - ax, player.getZ() - az, Fight.blocks(this) * 1.2, 0.35);
               }
            }
         }
         if (this.blows == 1 && this.age >= this.form() + 20) {
            this.rest(4);
         }
      }

      private void sweep(ServerLevel level, float power, float pitch) {
         this.swing(4.0, 110.0F, power);
         this.sound(SoundEvents.IRON_GOLEM_ATTACK, 1.2F, pitch);
         Vec3 at = this.ahead(2.2);
         level.sendParticles(ParticleTypes.SWEEP_ATTACK, at.x, this.getY() + 1.3, at.z, 2, 0.5, 0.1, 0.5, 0.0);
      }

      /** Its key can be knocked out of the vent. */
      @Override
      void struck(float share) {
         if (this.act() == FORCE) {
            this.slipped += share;
            if (this.slipped >= 0.04F && this.age < this.form()) {
               this.plate = null;
               this.sound(SoundEvents.ANVIL_LAND, 1.0F, 1.5F);
               this.jolt();
               this.gap = 40;
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Bellows

   public static final class Bellows extends Machine {
      public static final int BLAST = FIRST, CLAP = FIRST + 1, CHOKE = FIRST + 2, GULP = FIRST + 3, LEAP = FIRST + 4;
      /** Ticks it is in the air. */
      public static final int FLIGHT = 20;
      private boolean struck;
      /** Of a gulp: 0 drawing in, 1 somebody is in its throat, 2 nobody is, 3 it is out again, since {@link #out}. */
      private int gulp, out, breaths;
      private long leapAfter;
      private Vec3 to;
      private float taken;
      private int next;

      public Bellows(EntityType<? extends Bellows> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "bellows";
      }

      @Override
      protected int waking() {
         return 30;
      }

      @Override
      protected int dying() {
         return 50;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.guard(14.0)) {
            if (distance > (this.next == 0 ? 6.0 : 3.2) && this.post != null && flat(this.post.x, this.post.z, hunter) < 16.0) {
               if (this.tickCount % 10 == 0) {
                  this.getNavigation().moveTo(hunter, 1.0);
               }
            } else {
               this.getNavigation().stop();
               this.face(hunter.getX(), hunter.getZ(), 4.0F);
            }
         }
         if (this.gap > 0 || Math.abs(hunter.getY() - this.getY()) > 3.0 || this.off(hunter) > 35.0F) {
            return;
         }
         if (distance < 3.8 && (this.next == 1 || distance < 2.4)) {
            if (this.begin(CLAP, Math.max(20, this.heavy()))) {
               this.struck = false;
               this.next = 0;
            }
            return;
         }
         int warn = Math.max(24, this.heavy());
         if (distance > 6.0 && distance < 14.0 && level.getGameTime() >= this.leapAfter && this.pump().fits(warn)) {
            Vec3 spot = this.landing(hunter);
            if (spot != null && this.begin(LEAP, warn)) {
               this.to = spot;
               this.struck = false;
               this.leapAfter = level.getGameTime() + 8L * this.heavy();
               return;
            }
         }
         if (distance < 9.0) {
            // one breath out, one breath in
            if (this.begin((this.breaths & 1) == 0 && distance < 8.0 ? GULP : BLAST, warn)) {
               this.breaths++;
               this.struck = false;
               this.gulp = 0;
               this.taken = 0.0F;
               this.next = 1;
               this.flag(GAPING, true);
            }
         } else {
            this.next = 0;
         }
      }

      /** How high the floor is here, within a step or two of its own feet, with room over it; NaN if there is none. */
      private double floorAt(double x, double z) {
         for (int dy = 1; dy >= -2; dy--) {
            BlockPos at = BlockPos.containing(x, this.getY() + dy - 0.2, z);
            var shape = this.level().getBlockState(at).getCollisionShape(this.level(), at);
            if (!shape.isEmpty()) {
               return this.level().getBlockState(at.above()).getCollisionShape(this.level(), at.above()).isEmpty() ? at.getY() + shape.max(Direction.Axis.Y) : Double.NaN;
            }
         }
         return Double.NaN;
      }

      /** Where it can come down on or before this hunter: floor under all of it, on its own ground, and nothing in the way. */
      private Vec3 landing(ServerPlayer hunter) {
         double dx = hunter.getX() - this.getX(), dz = hunter.getZ() - this.getZ(), far = Math.hypot(dx, dz);
         if (far < 1.0) {
            return null;
         }
         for (double want = Math.min(far, 11.0); want >= 4.0; want -= 1.5) {
            double x = this.getX() + dx / far * want, z = this.getZ() + dz / far * want, y = this.floorAt(x, z);
            boolean good = !Double.isNaN(y) && (this.post == null || Math.hypot(x - this.post.x, z - this.post.z) < 13.0);
            for (int i = 0; good && i < 4; i++) {
               double h = this.floorAt(x + (i < 2 ? -1.3 : 1.3), z + (i % 2 == 0 ? -1.3 : 1.3));
               good = !Double.isNaN(h) && Math.abs(h - y) <= 0.6;
            }
            if (!good || !this.level().noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(x, y + 0.6, z))) {
               continue;
            }
            Vec3 spot = new Vec3(x, y, z);
            boolean clear = true;
            for (double high : new double[] {1.9, 3.8}) {
               clear &= this.level().clip(new ClipContext(this.position().add(0, high, 0), spot.add(0, high, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
            }
            if (clear) {
               return spot;
            }
         }
         return null;
      }

      /** The speed up that brings it to this height after so many ticks. */
      private static double rise(int ticks, double height) {
         double reach = 0, one = 1, fall = 0, v = 0;
         for (int i = 0; i < ticks; i++) {
            reach += one;
            one *= 0.98;
            fall += v;
            v = (v - 0.08) * 0.98;
         }
         return (height - fall) / reach;
      }

      /** Streaks of air run into the throat. */
      private void streaks(ServerLevel level, int many, double ax, double az, double speed) {
         for (int i = 0; i < many; i++) {
            double r = 4.5 + 4.5 * this.random.nextDouble(), side = (this.random.nextDouble() - 0.5) * r * 0.9;
            double x = this.getX() + ax * r - az * side, z = this.getZ() + az * r + ax * side, y = this.getY() + 0.6 + this.random.nextDouble() * 1.8;
            Vec3 to = this.position().add(ax * 1.6, 1.7, az * 1.6).subtract(x, y, z).normalize();
            level.sendParticles(ParticleTypes.CLOUD, x, y, z, 0, to.x, to.y, to.z, speed);
         }
      }

      /** Its breath goes out: everyone before the throat is thrown. */
      private void blow(ServerLevel level, double reach, float power, ServerPlayer but) {
         double a = Math.toRadians(this.getYRot()), ax = -Math.sin(a), az = Math.cos(a);
         this.flag(GAPING, false);
         this.sound(SoundEvents.WIND_CHARGE_BURST.value(), 3.0F, 0.6F);
         for (int i = 0; i < 40; i++) {
            double turn = (this.random.nextDouble() - 0.5) * 1.05, x = ax * Math.cos(turn) - az * Math.sin(turn), z = az * Math.cos(turn) + ax * Math.sin(turn);
            level.sendParticles(i % 6 == 0 ? ParticleTypes.GUST : ParticleTypes.CLOUD, this.getX() + ax * 1.8, this.getY() + 0.7 + this.random.nextDouble() * 1.6, this.getZ() + az * 1.8, 0, x, 0.02, z,
               0.5 + this.random.nextDouble() * 0.7);
         }
         for (ServerPlayer player : this.hunters(reach + 2.0)) {
            if (player != but && this.before(player, reach, 60.0F) && this.burnt(player, power)) {
               Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(this) * 1.2, 0.36);
            }
         }
      }

      /** It draws hunters into its throat, shuts on one, and blows them out on the next lub, at a friend if one stands there. */
      private void gulping(ServerLevel level, ServerPlayer hunter, double ax, double az) {
         int form = this.form();
         if (this.gulp == 0) {
            if (this.age == 1) {
               this.sound(SoundEvents.BREEZE_INHALE, 2.6F, 0.4F);
               this.sound(SoundEvents.WOOL_PLACE, 2.0F, 0.4F);
            } else if (this.age % 10 == 0) {
               this.sound(SoundEvents.BREEZE_INHALE, 2.0F, 0.4F + 0.4F * this.age / Math.max(1, form));
            }
            if (hunter != null && this.age < form * 0.85) {
               this.face(hunter.getX(), hunter.getZ(), 3.0F);
            }
            this.streaks(level, 5, ax, az, 0.8);
            if (this.age % 4 == 0) {
               Vec3 lip = this.ahead(2.3);
               circle(level, lip.x, this.getY() + 0.15, lip.z, 1.7, 0xB060FF, 16);
            }
            double force = 0.035 + 0.065 * Math.min(1.0, (double)this.age / Math.max(1, form));
            for (ServerPlayer player : this.hunters(11.0)) {
               if (player.onGround() && flat(this.getX(), this.getZ(), player) > 2.0 && this.before(player, 10.0, 70.0F)) {
                  double x = this.getX() - player.getX(), z = this.getZ() - player.getZ(), l = Math.max(0.01, Math.hypot(x, z));
                  pull(player, x / l, z / l, force);
               }
            }
            if (this.lands(20)) {
               this.gulp = 2;
               this.sound(SoundEvents.IRON_DOOR_CLOSE, 1.8F, 0.6F);
               ServerPlayer caught = null;
               for (ServerPlayer player : this.hunters(6.0)) {
                  if (Holds.can(player) && this.before(player, 3.7, 110.0F) && (caught == null || player.distanceToSqr(this) < caught.distanceToSqr(this))) {
                     caught = player;
                  }
               }
               if (caught != null && Fight.hurt(caught, this.damageSources().mobAttack(this), this.power(0.5F)) && Holds.seize(this, caught, Math.clamp(this.heavy(), 20, 40), 1.9, 1.0, this::spit)) {
                  this.gulp = 1;
                  this.taken = 0.0F;
               }
            }
            return;
         }
         if (this.gulp == 1) {
            if (Holds.of(this) == null) {
               // torn out of its throat: that is worse for it than the blow
               this.act(CHOKE);
               this.sound(SoundEvents.BREEZE_HURT, 2.0F, 0.5F);
               return;
            }
            if (this.age % 7 == 0) {
               this.sound(SoundEvents.WOOL_PLACE, 1.6F, 0.6F);
               Vec3 lip = this.ahead(1.9);
               level.sendParticles(ParticleTypes.WITCH, lip.x, this.getY() + 1.7, lip.z, 8, 0.4, 0.4, 0.4, 0.0);
            }
         } else if (this.gulp == 2 && this.age > form && this.pump().lub()) {
            this.gulp = 3;
            this.out = this.age;
            this.blow(level, 7.5, 0.9F, null);
         }
         if (this.gulp == 3 && this.age >= this.out + 14 || this.age > form + 100) {
            this.rest(4);
         }
      }

      /** Out with whoever it swallowed. */
      private void spit(ServerPlayer player) {
         if (!this.isAlive() || this.act() != GULP || !(this.level() instanceof ServerLevel level)) {
            return;
         }
         this.gulp = 3;
         this.out = this.age;
         this.blow(level, 7.5, 0.9F, player);
         Fight.hurt(player, Fight.area(this), this.power(1.0F));
         Holds.toss(this, player, 10.0, this.power(0.7F));
      }

      /** It blows itself off the ground and comes down on somebody. */
      private void leaping(ServerLevel level, ServerPlayer hunter) {
         int form = this.form(), t = this.age - form;
         if (!this.struck) {
            if (this.age == 1) {
               this.sound(SoundEvents.BREEZE_INHALE, 2.2F, 0.7F);
               this.sound(SoundEvents.CHAIN_PLACE, 1.8F, 0.4F);
            }
            if (this.to != null) {
               this.face(this.to.x, this.to.z, 5.0F);
            }
            if (this.age % 3 == 0) {
               circle(level, this.getX(), this.getY() + 0.15, this.getZ(), 2.4 * WIDER, 0xFF7A2A, 26);
               level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 4, 1.0, 0.05, 1.0, 0.03);
            }
            if (this.lands(20)) {
               Vec3 now = hunter == null ? null : this.landing(hunter);
               this.to = now != null ? now : this.to;
               this.struck = true;
               if (this.to == null) {
                  this.rest(2);
                  return;
               }
               Vec3 to = this.to;
               this.sound(SoundEvents.WIND_CHARGE_BURST.value(), 3.0F, 0.5F);
               Fx.ring(level, this.getX(), this.getY() + 0.2, this.getZ(), 0xFF7A2A);
               level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.3, this.getZ(), 50, 1.2, 0.1, 1.2, 0.25);
               Fight.burst(this, this.getX(), this.getY(), this.getZ(), 2.4 * WIDER, this.power(0.7F), Fight.blocks(this));
               this.mark(to.x, to.y, to.z, 2.6, FLIGHT, 1.4F, 0xFF7A2A, () -> {
                  this.sound(SoundEvents.ANVIL_LAND, 2.0F, 0.5F);
                  this.sound(SoundEvents.WOOL_BREAK, 2.4F, 0.4F);
                  level.sendParticles(ParticleTypes.CLOUD, to.x, to.y + 0.2, to.z, 36, 1.5, 0.1, 1.5, 0.15);
               });
               this.setDeltaMovement(0.0, rise(FLIGHT, to.y - this.getY()), 0.0);
               this.hasImpulse = true;
               this.steer(FLIGHT);
            }
            return;
         }
         if (this.to == null) {
            // a leap forced without a place to land (the picture run): nothing to steer to
            this.rest(2);
         } else if (t < FLIGHT) {
            this.steer(FLIGHT - t);
         } else if (t == FLIGHT) {
            this.setDeltaMovement(0.0, Math.min(0.0, this.getDeltaMovement().y), 0.0);
            // flat on its feet, everything hangs open
            this.flag(GAPING, true);
         } else if (t >= FLIGHT + 16) {
            this.flag(GAPING, false);
            this.next = 1;
            this.rest(2);
         }
      }

      private void steer(int left) {
         double x = (this.to.x - this.getX()) / left, z = (this.to.z - this.getZ()) / left, l = Math.hypot(x, z), cut = l > 1.2 ? 1.2 / l : 1.0;
         this.setDeltaMovement(x * cut, this.getDeltaMovement().y, z * cut);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         double a = Math.toRadians(this.getYRot()), ax = -Math.sin(a), az = Math.cos(a);
         switch (act) {
            case GULP -> this.gulping(level, hunter, ax, az);
            case LEAP -> this.leaping(level, hunter);
            case BLAST -> {
               if (this.struck) {
                  if (this.age >= this.form() + 13) {
                     this.rest(5);
                  }
                  return;
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.BREEZE_INHALE, 2.2F, 0.5F);
                  this.sound(SoundEvents.WOOL_PLACE, 2.0F, 0.5F);
               }
               if (hunter != null && this.age < this.form() * 0.7) {
                  this.face(hunter.getX(), hunter.getZ(), 3.0F);
               }
               this.streaks(level, 2, ax, az, 0.55);
               for (ServerPlayer player : this.hunters(11.0)) {
                  if (this.before(player, 10.0, 60.0F) && player.onGround()) {
                     pull(player, -ax, -az, 0.035);
                  }
               }
               if (this.lands(20)) {
                  this.struck = true;
                  this.blow(level, 9.0, 1.3F, null);
               }
            }
            case CLAP -> {
               if (this.struck) {
                  if (this.age >= this.form() + 13) {
                     this.rest(4);
                  }
                  return;
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.WOOL_PLACE, 2.0F, 0.4F);
                  this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.5F);
               }
               if (this.age % 5 == 0) {
                  this.sound(SoundEvents.WOOL_PLACE, 1.4F, 0.5F + 0.012F * this.age);
               }
               if (hunter != null && this.age < this.form() * 0.7) {
                  this.face(hunter.getX(), hunter.getZ(), 4.0F);
               }
               if (this.lands(20)) {
                  this.struck = true;
                  this.swing(4.0, 120.0F, 1.7F);
                  this.sound(SoundEvents.ANVIL_LAND, 1.6F, 0.7F);
                  Vec3 at = this.ahead(2.2);
                  level.sendParticles(ParticleTypes.CRIT, at.x, this.getY() + 1.6, at.z, 26, 0.7, 0.6, 0.7, 0.4);
               }
            }
            default -> {
               if (this.age % 10 == 0) {
                  this.sound(SoundEvents.BREEZE_INHALE, 1.0F, 0.7F);
                  level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, this.getX() + ax * 1.7, this.getY() + 1.6, this.getZ() + az * 1.7, 3, 0.2, 0.2, 0.2, 0.01);
               }
               if (this.age >= 60) {
                  this.flag(GAPING, false);
                  this.rest(2);
               }
            }
         }
      }

      /** In the cone before its throat, with nothing solid between. */
      private boolean before(ServerPlayer player, double reach, float arc) {
         return flat(this.getX(), this.getZ(), player) <= reach && this.off(player) <= arc / 2.0F && Math.abs(player.getY() - this.getY()) < 3.0 && this.sees(player, 1.7);
      }

      @Override
      void struck(float share) {
         if (this.act() == BLAST && !this.struck || this.act() == GULP && this.gulp < 2) {
            this.taken += share;
            if (this.taken >= 0.05F) {
               this.sound(SoundEvents.BREEZE_HURT, 2.0F, 0.5F);
               this.act(CHOKE);
               this.flag(GAPING, true);
            }
         }
      }

      @Override
      protected void act(int act) {
         if (act != BLAST && act != CHOKE && act != GULP) {
            this.flag(GAPING, false);
         }
         if (act != GULP) {
            Holds.drop(this);
         }
         super.act(act);
      }
   }

   // ---------------------------------------------------------------- the Governor

   public static final class Governor extends Machine {
      public static final int ROUND = FIRST, DROP = FIRST + 1, OPEN = FIRST + 2, FLY = FIRST + 3;
      /** How near its rods draw the balls in before they fly, and how far out they go. */
      private static final double NEAR = 2.2, FAR = 9.0;
      /** The vents of the North Deck, first four and then the rest. */
      private static final int[][] DECK = {{4, 6, 11, 12}, {3, 5, 10, 13}};
      private boolean struck, opened;
      private int last, times, laps, flight, calm = 3;
      private long flyAfter;
      private final Set<UUID> met = new HashSet<>(), again = new HashSet<>();

      public Governor(EntityType<? extends Governor> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "governor";
      }

      @Override
      protected int waking() {
         return 34;
      }

      @Override
      protected int dying() {
         return 70;
      }

      /** How far its balls fly at a step. */
      public static double reach(int step) {
         return 4.0 + 0.55 * step;
      }

      /** Ticks its balls are out, with a beat of this length. */
      public static int flight(float period) {
         return Math.max(22, Math.round(period * 0.8F));
      }

      /** How far out they are then: from {@link #NEAR} to {@link #FAR} and back. */
      public static double out(float t, int flight) {
         return NEAR + (FAR - NEAR) * Math.sin(Math.PI * Math.clamp(t / flight, 0.0F, 1.0F));
      }

      /** Beats it rests between attacks: three, and with each third of its health gone one less. */
      private int calm() {
         float left = this.getHealth() / this.getMaxHealth();
         return left > 0.66F ? 3 : left > 0.33F ? 2 : 1;
      }

      /** Where a ball is, for whoever stands on the floor: the art turns its arms by the same clock. */
      private Vec3 ball(int i, double turn, double far) {
         double a = Math.toRadians(120.0 * (i + turn) - this.getYRot());
         return this.position().add(Math.sin(a) * far, 0.0, Math.cos(a) * far);
      }

      /** Its rods shoot out with the balls on them, turning as they go, and draw them in again. */
      private void flying(ServerLevel level, int warn) {
         ServerPlayer hunter = this.nearest();
         if (!this.struck) {
            if (hunter != null && this.age < warn * 0.6) {
               this.face(hunter.getX(), hunter.getZ(), 6.0F);
            }
            if (this.age % 5 == 1) {
               this.sound(SoundEvents.GRINDSTONE_USE, 1.6F, 0.6F + 1.0F * this.age / Math.max(1, warn));
            }
            if (this.age % 4 == 0) {
               // the three ways they will take, out and back
               int ticks = flight(this.pump().period());
               for (int i = 0; i < 3; i++) {
                  for (int k = 0; k <= 16; k++) {
                     float t = ticks * k / 16.0F;
                     Vec3 at = this.ball(i, t / this.pump().period(), out(t, ticks));
                     dot(level, at.x, this.getY() + 0.15, at.z, k <= 8 ? 0xE8BD55 : 0xC07830);
                  }
               }
            }
            if (this.lands(20)) {
               this.struck = true;
               this.laps = 0;
               this.flight = flight(this.pump().period());
               this.met.clear();
               this.again.clear();
               this.sound(SoundEvents.TRIDENT_THROW.value(), 2.4F, 0.5F);
               this.sound(SoundEvents.CHAIN_BREAK, 2.4F, 0.5F);
            }
            return;
         }
         if (this.pump().lub()) {
            this.laps++;
         }
         int t = this.age - warn;
         if (t > this.flight) {
            if (t == this.flight + 1) {
               this.sound(SoundEvents.ANVIL_LAND, 1.4F, 0.9F);
            }
            if (t >= this.flight + 11) {
               this.rest(this.calm());
            }
            return;
         }
         if (t % 4 == 0) {
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.6F);
         }
         boolean home = t > this.flight / 2;
         double turn = this.laps + this.pump().part();
         for (int half = 1; half >= 0; half--) {
            double far = out(t - half * 0.5F, this.flight);
            for (int i = 0; i < 3; i++) {
               Vec3 at = this.ball(i, turn - half * 0.5 / this.pump().period(), far);
               if (half == 0) {
                  level.sendParticles(ParticleTypes.CRIT, at.x, this.getY() + 1.4, at.z, 3, 0.2, 0.2, 0.2, 0.05);
               }
               for (ServerPlayer player : this.hunters(FAR + 4.0)) {
                  Set<UUID> done = home ? this.again : this.met;
                  if (flat(at.x, at.z, player) < 1.15 && Math.abs(player.getY() - this.getY()) < 2.0 && !done.contains(player.getUUID()) && this.sees(player, 1.4)) {
                     done.add(player.getUUID());
                     if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(home ? 0.9F : 1.3F))) {
                        // out: away from it; home: carried a little way in
                        Vec3 from = home ? this.ball(i, turn, FAR + 4.0) : this.position();
                        Fight.throwBack(player, from.x, from.z, Fight.blocks(this) * (home ? 0.5 : 1.0), 0.36);
                        Wounds.add(player, Wounds.Kind.DENT, this, 1);
                     }
                  }
               }
            }
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         int calm = this.calm();
         if (calm < this.calm) {
            // it runs faster from here on, and says so
            this.sound(SoundEvents.BREEZE_SLIDE, 2.6F, 1.7F - 0.3F * calm);
            this.sound(SoundEvents.CHAIN_BREAK, 2.0F, 0.6F);
            Fx.ring(level, this.getX(), this.getY() + 0.3, this.getZ(), 0xE8BD55);
         }
         this.calm = calm;
         double speed = 1.0 + 0.9 * (1.0 - this.getHealth() / this.getMaxHealth());
         if (this.guard(12.0)) {
            if ((distance > 3.4 || calm < 3) && this.post != null && flat(this.post.x, this.post.z, hunter) < 15.0) {
               // it comes round the hunter, not at them
               if (this.tickCount % 8 == 0 || this.tickCount % 3 == 0 && this.getNavigation().isDone()) {
                  this.flank(hunter, 2.8, 45.0, speed);
               }
            } else {
               this.getNavigation().stop();
               this.face(hunter.getX(), hunter.getZ(), 6.0F);
            }
         }
         if (this.gap > 0 || Math.abs(hunter.getY() - this.getY()) > 4.0) {
            return;
         }
         int warn = Math.max(20, this.heavy());
         if (!this.opened && this.getHealth() < this.getMaxHealth() * 0.5F) {
            if (this.begin(OPEN, warn * 2)) {
               this.opened = true;
               this.vents(DECK[0], warn);
            }
            return;
         }
         double wide = reach(this.pump().step()) + 0.6;
         if (level.getGameTime() >= this.flyAfter && this.pump().fits(warn)
            && this.hunters(14.0).stream().anyMatch(p -> flat(this.getX(), this.getZ(), p) > wide && flat(this.getX(), this.getZ(), p) < FAR + 0.8 && Math.abs(p.getY() - this.getY()) < 2.5)) {
            if (this.begin(FLY, warn)) {
               this.struck = false;
               this.flyAfter = level.getGameTime() + 4L * this.heavy() + warn;
               this.last = FLY;
               this.times = 1;
            }
            return;
         }
         if (distance < wide) {
            // near its foot it drops, further out it swings; never the same three times
            int act = distance < 2.4 ? DROP : ROUND;
            if ((this.tickCount / 40 & 3) == 0) {
               act = act == DROP ? ROUND : DROP;
            }
            if (act == this.last && this.times >= 2) {
               act = act == DROP ? ROUND : DROP;
            }
            if (this.begin(act, warn)) {
               this.times = act == this.last ? this.times + 1 : 1;
               this.last = act;
               this.struck = false;
               if (act == DROP) {
                  this.mark(this.getX(), this.getY(), this.getZ(), 3.2, warn, 2.6F, 0xFF7A2A, () -> {
                     this.sound(SoundEvents.ANVIL_LAND, 2.4F, 0.6F);
                     this.sound(SoundEvents.HEAVY_CORE_PLACE, 2.4F, 0.5F);
                     level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 40, 1.8, 0.1, 1.8, 0.12);
                  });
               }
            }
         }
      }

      private void vents(int[] which, int ticks) {
         for (int i : which) {
            Vec3 at = this.pump().vent(i);
            this.mark(at.x, at.y, at.z, 2.0, ticks, 0.9F, 0xFF9A3C, () -> this.pump().steam(at, true));
         }
         this.sound(SoundEvents.LAVA_EXTINGUISH, 2.4F, 0.6F);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         int warn = this.form();
         if (act == FLY) {
            this.flying(level, warn);
            return;
         }
         if (act == OPEN) {
            if (this.age % 8 == 1) {
               this.sound(SoundEvents.GRINDSTONE_USE, 2.0F, 0.5F + 0.006F * this.age);
            }
            if (this.age == warn / 2) {
               this.vents(DECK[1], warn / 2);
            }
            if (this.age >= warn + 10) {
               this.rest(3);
            }
            return;
         }
         double reach = reach(this.pump().step());
         if (act == ROUND) {
            if (this.age % 5 == 1 && !this.struck) {
               this.sound(SoundEvents.BREEZE_SLIDE, 1.6F, 0.6F + 0.9F * this.age / Math.max(1, warn));
            }
            if (this.age % 4 == 0 && !this.struck) {
               circle(level, this.getX(), this.getY() + 0.15, this.getZ(), reach, 0xE8BD55, 34);
               circle(level, this.getX(), this.getY() + 0.15, this.getZ(), 1.8, 0x8AE0B0, 12);
            }
            if (!this.struck && this.lands(20)) {
               this.struck = true;
               this.sound(SoundEvents.IRON_GOLEM_ATTACK, 2.4F, 0.5F);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.4F, 0.5F);
               for (int i = 0; i < 12; i++) {
                  double a = Math.PI * i / 6;
                  level.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX() + Math.cos(a) * reach * 0.8, this.getY() + 1.5, this.getZ() + Math.sin(a) * reach * 0.8, 1, 0, 0, 0, 0);
               }
               for (ServerPlayer player : this.hunters(reach + 3.0)) {
                  double d = flat(this.getX(), this.getZ(), player);
                  if (d >= 1.8 && d <= reach + 0.3 && Math.abs(player.getY() - this.getY()) < 3.0 && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(1.6F))) {
                     Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(this), 0.36);
                  }
               }
            }
            if (this.struck && this.age >= warn + 14) {
               this.rest(this.calm());
            }
            return;
         }
         if (this.age % 5 == 1 && this.age < warn) {
            this.sound(SoundEvents.BREEZE_SLIDE, 1.6F, 1.4F - 0.8F * this.age / Math.max(1, warn));
         }
         if (this.age == warn) {
            // its balls stick in the deck for a beat
            this.flag(GAPING, true);
         }
         if (this.age >= warn + Math.max(24, this.heavy())) {
            this.flag(GAPING, false);
            this.rest(this.calm());
         }
      }

      @Override
      protected void act(int act) {
         if (act != DROP) {
            this.flag(GAPING, false);
         }
         super.act(act);
      }
   }
}
