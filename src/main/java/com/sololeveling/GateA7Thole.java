package com.sololeveling;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Thole, the Harpooner. He said he would hold on till morning, and there has been no morning. He watches the line more
 * than the hunters. Section 11 of docs/gates/a7-sky-whalers.md.
 */
public class GateA7Thole extends GateLord {
   public static final int GAFF = FIRST, IRON = FIRST + 1, RAIN = FIRST + 2, CHAIN = FIRST + 3, HEAD = FIRST + 4, HAND = FIRST + 5, TOW = FIRST + 6, STAR = FIRST + 7;
   /** Open after a parry; walking off with a hunter in tow; on a knee; going over the rail; coming over it; dragged by the chain. */
   public static final int OPEN = 40, TOWING = 41, KNEEL = 42, LEAVES = 43, COMES = 44, DRAGGED = 45;
   /** Flags: he is not here; his iron is stuck in a mast; the chain goes round to his left; the Mother is free. */
   public static final int AWAY = 1, STUCK = 2, LEFT = 4, LOOSE = 8;
   /** The moments of his attacks, for his art too. */
   public static final int GAFF1 = 15, GAFF2 = 29, THROWN = 28, HAULS = 62, SWEEPS = 26, SWEPT = 70, FIRST_RUN = 44, RUNS = 34, NEXT_RUN = 64, JUMPS = 20, LANDS = 38, LOOPS = 24, VOLLEY = 32, AGAIN = 24;
   public static final double REACH = 7.4, SPEED = 2.4, INNER = 3, OUTER = 13, ARC = 150, LONG = 30;
   private static final int ORANGE = GateA7Creature.ORANGE;

   /** An iron of his that stands in the deck. */
   private record Standing(double x, double z, int until) {
   }

   private final int[] ready = new int[16];
   private final Map<UUID, Integer> struck = new HashMap<>();
   private final Set<UUID> once = new HashSet<>();
   private final List<Standing> irons = new ArrayList<>();
   private final List<Integer> lanes = new ArrayList<>();
   private int last = -1, before = -1, openFor, side = 1, parries, alone, awayUntil, visit, tugs, comesAt;
   private boolean turnedAside, lands;
   private float visitHealth, soft = 1;
   private double toX, toZ, fromX, fromZ, castLong, starYaw;
   private Vec3 comes;

   public GateA7Thole(EntityType<? extends GateA7Thole> type, Level level) {
      super(type, level, BossEvent.BossBarColor.GREEN);
      this.noPhysics = true;
      this.setNoGravity(true);
   }

   @Override
   public String shape() {
      return "thole";
   }

   @Override
   protected double throwing() {
      return 5;
   }

   @Override
   protected int turns() {
      return this.phase() >= 3 ? 80 : 60;
   }

   @Override
   protected int dying() {
      return 90;
   }

   private GateStage gate() {
      return this.stage instanceof GateStage gate ? gate : null;
   }

   /** In a hunt, before he has made up his mind to stay on his own deck. */
   boolean hunts() {
      GateStage gate = this.gate();
      return gate != null && gate.clear == GateRoll.Clear.HUNT && this.phase() == 1;
   }

   private double x() {
      return this.stage == null ? 0 : this.stage.x(this.getX());
   }

   private double z() {
      return this.stage == null ? 0 : this.stage.z(this.getZ());
   }

   private boolean ready(int act) {
      return this.tickCount >= this.ready[act - FIRST];
   }

   private void start(int act, int rest) {
      this.ready[act - FIRST] = this.tickCount + rest;
      this.before = this.last;
      this.last = act;
      this.turnedAside = false;
      this.parries = 0;
      this.struck.clear();
      this.once.clear();
      this.act(act);
   }

   private void open(int act, int ticks, float soft) {
      Holds.drop(this);
      this.clearFloor();
      this.flag(STUCK, false);
      this.openFor = ticks;
      this.soft = soft;
      this.setDeltaMovement(Vec3.ZERO);
      this.act(act);
   }

   /** A whale has gone over his deck. */
   void kneel(int ticks) {
      if (this.act() == TURN || this.act() == DRAGGED || this.flag(AWAY) || !this.isAlive()) {
         return;
      }
      this.sound(SoundEvents.ANVIL_LAND, 1.4F, .5F);
      this.open(KNEEL, ticks, 1.1F);
   }

   /** The Mother goes, and he does not let go of her chain. */
   void dragged() {
      this.flag(LOOSE, true);
      if (!this.isAlive() || this.act() == TURN) {
         return;
      }
      this.sound(SoundEvents.CHAIN_BREAK, 3, .5F);
      this.sound(SoundEvents.TRIDENT_RIPTIDE_3.value(), 2, .5F);
      this.open(DRAGGED, 140, 1.25F);
   }

   @Override
   protected void done(int gap) {
      this.soft = 1;
      this.flag(STUCK, false);
      this.side = this.random.nextBoolean() ? 1 : -1;
      super.done(gap);
   }

   @Override
   protected boolean canReel() {
      int act = this.act();
      return super.canReel() && act < OPEN && act != HEAD && act != STAR && act != HAND && !this.flag(STUCK) && !this.flag(AWAY);
   }

   @Override
   protected boolean untouched(DamageSource source) {
      return this.flag(AWAY) || super.untouched(source);
   }

   @Override
   protected void parried(ServerPlayer player) {
      super.parried(player);
      this.turnedAside = true;
      this.parries++;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide) {
         int act = this.act();
         if (act == OPEN || act == KNEEL || act == DRAGGED || this.flag(STUCK)) {
            amount *= this.soft;
         }
      }
      boolean hit = super.hurt(source, amount);
      if (hit && !this.level().isClientSide && this.act() == TOWING && source.getEntity() instanceof ServerPlayer hunter) {
         ServerPlayer held = Holds.of(this);
         if (held != null && (held != hunter || ++this.tugs >= 2)) {
            // the line parts
            Holds.drop(this);
            this.sound(SoundEvents.LEASH_KNOT_BREAK, 2.4F, .6F);
            this.open(OPEN, 60, 1.15F);
         }
      }
      return hit;
   }

   // ---------------------------------------------------------------- his deck

   /** Goes towards a place in the gate's own numbers, round the masts, and never off his deck. */
   private void glide(double x, double z, double speed) {
      if (!this.hunts()) {
         x = Math.clamp(x, -11, 11);
         z = Math.clamp(z, -19.5, 21);
      }
      double dx = x - this.x(), dz = z - this.z(), l = Math.hypot(dx, dz), v = Math.min(speed, l * .2);
      Vec3 to = l < .05 ? Vec3.ZERO : new Vec3(dx / l * v, 0, dz / l * v);
      if (!this.hunts()) {
         for (double[] m : new double[][]{{0, -14, 3.4}, {0, 14, 3.4}, {11 * this.m(), 0, 4.2}}) {
            double ax = this.x() - m[0], az = this.z() - m[1], far = Math.hypot(ax, az);
            if (far < m[2] && far > .01) {
               // out from it, and along it the way that leads on
               double out = (m[2] - far) * .16, turn = Math.signum(ax * dz - az * dx);
               to = to.add(ax / far * out - az / far * turn * .07, 0, az / far * out + ax / far * turn * .07);
            }
         }
      }
      Vec3 now = this.getDeltaMovement();
      this.setDeltaMovement(now.x + (to.x - now.x) * .25, now.y, now.z + (to.z - now.z) * .25);
   }

   private int m() {
      GateStage gate = this.gate();
      return gate != null && gate.arrangement == 1 ? -1 : 1;
   }

   private void still() {
      Vec3 now = this.getDeltaMovement();
      this.setDeltaMovement(now.x * .55, now.y, now.z * .55);
   }

   private double height() {
      if (this.stage == null || this.flag(AWAY)) {
         return this.getY();
      }
      if (this.hunts() && !GateA7Place.main(this.x(), this.z())) {
         double y = GateA7Creature.ground(this.level(), this.getX(), this.getY(), this.getZ(), 5);
         return Double.isNaN(y) ? this.getY() : y;
      }
      double up = this.act() == HAND && this.age > JUMPS && this.age < LANDS ? 5 * Math.sin(Math.PI * (this.age - JUMPS) / (LANDS - JUMPS)) : 0;
      return this.stage.world(0, up, 0).y;
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      this.setNoGravity(true);
      this.fallDistance = 0;
      double dy = this.height() - this.getY();
      Vec3 v = this.getDeltaMovement();
      double vx = v.x, vz = v.z;
      if (this.hunts() && !this.flag(AWAY) && Math.hypot(vx, vz) > .01) {
         double l = Math.hypot(vx, vz), x = this.getX() + vx / l * 1.5, z = this.getZ() + vz / l * 1.5, y = GateA7Creature.ground(level, x, this.getY(), z, 2);
         if (Double.isNaN(y) || Math.abs(y - this.getY()) > 1.3) {
            vx = vz = 0;
         }
      }
      this.setDeltaMovement(vx, this.act() == HAND ? Math.clamp(dy, -1.2, 1.2) : Math.clamp(dy * .25, -.5, .5), vz);
      if (this.gate() == null || !this.isAlive()) {
         return;
      }
      this.irons.removeIf(i -> this.tickCount > i.until);
      if (!this.flag(AWAY) && this.act() != SLEEP && this.tickCount % 11 == 0 && v.horizontalDistance() > .06) {
         this.sound(SoundEvents.WOOD_STEP, 1.6F, .5F);
      }
      if (this.tickCount % 90 == 0 && !this.flag(LOOSE) && !this.flag(AWAY)) {
         this.sound(SoundEvents.CHAIN_STEP, 1.2F, .5F);
      }
   }

   /** Whether a mast, or an iron of his own that stands there, is between two places on his deck. */
   private boolean between(double x0, double z0, double x1, double z1) {
      if (crosses(0, -14, 1.7, x0, z0, x1, z1) || crosses(0, 14, 1.7, x0, z0, x1, z1)) {
         return true;
      }
      return this.irons.stream().anyMatch(i -> crosses(i.x, i.z, .9, x0, z0, x1, z1));
   }

   private static boolean crosses(double x, double z, double wide, double x0, double z0, double x1, double z1) {
      double dx = x1 - x0, dz = z1 - z0, l = dx * dx + dz * dz, t = l < .01 ? 0 : ((x - x0) * dx + (z - z0) * dz) / l;
      return t > .05 && t < .97 && Math.hypot(x0 + dx * t - x, z0 + dz * t - z) < wide;
   }

   /** How far his iron flies from here before something stops it, and whether that is a mast; in the gate's numbers. His art asks too. */
   public static double[] cast(double x, double z, double yaw) {
      Vec3 d = GateA7Creature.way(yaw);
      if (!GateA7Place.main(x, z)) {
         return new double[]{14, 0};
      }
      for (double t = 2; t < LONG; t += .25) {
         double px = x + d.x * t, pz = z + d.z * t;
         if (Math.hypot(px, pz - 14) < 1.9 || Math.hypot(px, pz + 14) < 1.9) {
            return new double[]{t, 1};
         }
         if (pz < -24 || pz > 34 || Math.abs(px) > GateA7Place.breadth(pz) - .3) {
            return new double[]{t, 0};
         }
      }
      return new double[]{LONG, 0};
   }

   // ---------------------------------------------------------------- what he does next

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      GateStage gate = this.gate();
      if (gate == null) {
         return;
      }
      if (this.flag(AWAY)) {
         this.waits(level, gate);
         return;
      }
      if (this.hunts()) {
         if (this.visit++ > 500 || this.visitHealth - this.getHealth() > this.getMaxHealth() * .1F) {
            this.act(LEAVES);
            return;
         }
      }
      double hx = this.stage.x(hunter.getX()), hz = this.stage.z(hunter.getZ());
      if (!this.hunts() && (hz < -24.5 || hz > 36 || Math.abs(hx) > 16)) {
         if (this.gap <= 0 && this.ready(RAIN) && distance < 60) {
            // from the stern or the boards nobody shoots at him for nothing: his irons come down there too
            this.start(RAIN, 110);
            return;
         }
         // nobody is on his deck: he goes back to the line, and looks along it
         this.glide(5 * this.m(), 2, .14);
         this.face(this.stage.world(12 * this.m(), 0, 0).x, this.stage.world(0, 0, 0).z, 3);
         return;
      }
      if (gate.clear == GateRoll.Clear.HOLD && gate.drawn) {
         this.alone = distance > 14 ? this.alone + 1 : 0;
         if (this.alone > 160) {
            this.glide(GateA7.CAPSTAN.getX(), GateA7.CAPSTAN.getZ() - 2.6, .16);
            Vec3 at = gate.world(GateA7.CAPSTAN.getX(), 0, GateA7.CAPSTAN.getZ());
            this.face(at.x, at.z, 6);
            return;
         }
      }
      double a = Math.atan2(this.z() - hz, this.x() - hx) + this.side * .3;
      this.glide(hx + Math.cos(a) * 6, hz + Math.sin(a) * 6, distance > 11 ? .32 : .19);
      this.face(hunter.getX(), hunter.getZ(), 9);
      if (this.gap > 0) {
         return;
      }
      int next = this.choose(gate, distance);
      if (next >= 0) {
         this.start(next, switch (next) {
            case GAFF -> 40;
            case IRON -> 110;
            case RAIN -> 190;
            case CHAIN -> 180;
            case HEAD -> 380;
            case HAND -> 170;
            case TOW -> 240;
            default -> 420;
         });
         if (next == CHAIN) {
            this.flag(LEFT, this.random.nextBoolean());
         }
      }
   }

   private int choose(GateStage gate, double distance) {
      int phase = this.phase();
      boolean held = !this.flag(LOOSE), home = !this.hunts();
      double best = 0;
      int found = -1;
      for (int act = GAFF; act <= STAR; act++) {
         if (!this.ready(act) || act == this.last && act == this.before) {
            continue;
         }
         boolean may = switch (act) {
            case GAFF -> distance < REACH + .4;
            case IRON -> distance > 4 && distance < 24;
            case RAIN -> phase <= 2;
            case CHAIN -> held && home && distance < OUTER + 2;
            case HEAD -> held && home && phase >= 2;
            case HAND -> home && phase >= 2 && distance > 5;
            case TOW -> home && phase >= 2;
            default -> phase >= 3;
         };
         if (!may) {
            continue;
         }
         double weight = switch (act) {
            case GAFF -> 3;
            case IRON -> 2.8;
            case RAIN -> 2.2;
            case CHAIN -> 2.6;
            case HEAD -> phase == 2 ? 3 : 2;
            case HAND -> 2.4;
            case TOW -> 2.4;
            default -> 3.6;
         };
         weight *= (act == this.last ? .25 : 1) * (.4 + this.random.nextDouble());
         if (weight > best) {
            best = weight;
            found = act;
         }
      }
      return found;
   }

   // ---------------------------------------------------------------- his attacks

   @Override
   protected void strike(ServerLevel level, int act) {
      GateStage gate = this.gate();
      if (gate == null) {
         if (this.age > 160) {
            this.done(20);
         }
         return;
      }
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case GAFF -> this.gaff(level, gate, hunter);
         case IRON -> this.iron(level, gate, hunter);
         case RAIN -> this.rain(level, gate);
         case CHAIN -> this.chain(level, gate);
         case HEAD -> this.head(level, gate);
         case HAND -> this.hand(level, gate, hunter);
         case TOW -> this.tow(level, gate);
         case TOWING -> this.towing(gate);
         case STAR -> this.star(level, gate);
         case LEAVES -> this.leaves(gate);
         case COMES -> {
            this.still();
            if (this.age == 14) {
               this.sound(SoundEvents.MACE_SMASH_GROUND, 1.4F, .6F);
            }
            if (this.age > 30) {
               this.done(8);
            }
         }
         case DRAGGED -> {
            // on his knees, across the planks, to the rail
            if (this.age < 40) {
               this.glide(10 * this.m(), 5, .42);
               this.face(this.stage.world(30 * this.m(), 0, 5).x, this.stage.world(0, 0, 5).z, 12);
               if (this.age % 3 == 0) {
                  level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + .3, this.getZ(), 6, .6, .1, .6, .2);
               }
            } else {
               this.still();
            }
            if (this.age >= this.openFor) {
               this.done(20);
            }
         }
         default -> {
            this.still();
            if (this.age >= this.openFor) {
               this.done(16);
            }
         }
      }
   }

   private void gaff(ServerLevel level, GateStage gate, ServerPlayer hunter) {
      this.still();
      int next = this.age <= GAFF1 ? GAFF1 : GAFF2;
      if (hunter != null && next - this.age > 5) {
         this.face(hunter.getX(), hunter.getZ(), 6);
         if (flat(this.getX(), this.getZ(), hunter) > 5.6) {
            Vec3 d = GateA7Creature.way(this.getYRot());
            this.glide(this.x() + d.x * 2, this.z() + d.z * 2, .24);
         }
      }
      if (this.age < GAFF2 && this.age % 4 == 1) {
         for (int k = -5; k <= 5; k++) {
            Vec3 d = GateA7Creature.way(this.getYRot() + k * 11);
            circle(level, this.getX() + d.x * REACH, this.getY() + .15, this.getZ() + d.z * REACH, .15, ORANGE, 1);
         }
      }
      if (this.age == GAFF1 || this.age == GAFF2) {
         this.sound(SoundEvents.TRIDENT_THROW.value(), 1.8F, .6F);
         float power = this.age == GAFF1 ? .7F : .8F;
         for (ServerPlayer one : this.hunters(REACH + 4)) {
            if (flat(this.getX(), this.getZ(), one) > REACH + .4 || this.off(one) > 60 || Math.abs(one.getY() - this.getY()) > 5) {
               continue;
            }
            if (this.between(this.x(), this.z(), gate.x(one.getX()), gate.z(one.getZ()))) {
               this.sound(SoundEvents.ANVIL_LAND, .7F, 1.3F);
               continue;
            }
            if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(power))) {
               Fight.throwBack(one, this.getX(), this.getZ(), this.throwing() * .7, .3);
            }
         }
      }
      if (this.age == GAFF2 + 4 && this.parries >= 2) {
         this.open(OPEN, 40, 1.15F);
      } else if (this.age > GAFF2 + 12) {
         this.done(16);
      }
   }

   /** He throws it down the deck, and hauls it home on its line. */
   private void iron(ServerLevel level, GateStage gate, ServerPlayer hunter) {
      this.still();
      if (this.age < THROWN) {
         if (hunter != null && this.age < THROWN - 8) {
            this.face(hunter.getX(), hunter.getZ(), 7);
         }
         if (this.age % 4 == 1) {
            GateA7Creature.lane(level, this.position(), this.getYRot(), cast(this.x(), this.z(), this.getYRot())[0], 1.8, ORANGE);
         }
         if (this.age == 6) {
            this.sound(SoundEvents.LEASH_KNOT_PLACE, 2, .5F);
         }
         return;
      }
      double[] flies = cast(this.x(), this.z(), this.getYRot());
      Vec3 d = GateA7Creature.way(this.getYRot());
      if (this.age == THROWN) {
         this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 2.4F, .7F);
         this.castLong = flies[0];
      }
      double now = (this.age - THROWN + 1) * SPEED, was = now - SPEED;
      int home = THROWN + (int)Math.ceil(this.castLong / SPEED);
      if (this.age <= home) {
         for (ServerPlayer one : GateA7Creature.inLane(this, this.hunters(LONG + 4), this.getYRot(), Math.min(now, this.castLong), 1.8)) {
            double along = (one.getX() - this.getX()) * d.x + (one.getZ() - this.getZ()) * d.z;
            if (along < was - .6 || !this.once.add(one.getUUID())) {
               continue;
            }
            boolean hit = Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.3F));
            if (this.turnedAside) {
               this.sound(SoundEvents.ANVIL_LAND, 1.4F, 1.2F);
               this.open(OPEN, 50, 1.15F);
               return;
            }
            if (hit) {
               Wounds.add(one, Wounds.Kind.BLEED, this, 1);
               Fight.throwBack(one, one.getX() - d.x, one.getZ() - d.z, 3, .3);
            }
         }
      }
      if (this.age == home) {
         Vec3 at = this.position().add(d.x * this.castLong, 1.4, d.z * this.castLong);
         level.playSound(null, at.x, at.y, at.z, SoundEvents.TRIDENT_HIT_GROUND, SoundSource.HOSTILE, 2.4F, .6F);
         Fx.shards(level, at.x, at.y, at.z, 12, .4, .3, GateA7Creature.WHITE);
         if (flies[1] > 0) {
            // it sits in the mast, and he pulls
            this.flag(STUCK, true);
            this.soft = 1.15F;
            this.openFor = this.age + 70;
         }
         return;
      }
      if (this.flag(STUCK)) {
         if (this.age > this.openFor) {
            this.done(14);
         } else if (this.age % 16 == 0) {
            this.sound(SoundEvents.LEASH_KNOT_PLACE, 1.8F, .5F);
         }
         return;
      }
      if (this.age > home && this.age < HAULS && this.age % 4 == 1) {
         GateA7Creature.lane(level, this.position(), this.getYRot(), this.castLong, 1.8, ORANGE);
      }
      if (this.age == HAULS) {
         this.sound(SoundEvents.TRIDENT_RETURN, 2.4F, .6F);
         this.once.clear();
      }
      if (this.age >= HAULS && this.age <= HAULS + 10) {
         double at = this.castLong * (1 - (this.age - HAULS) / 9.0);
         for (ServerPlayer one : GateA7Creature.inLane(this, this.hunters(LONG + 4), this.getYRot(), this.castLong, 1.8)) {
            double along = (one.getX() - this.getX()) * d.x + (one.getZ() - this.getZ()) * d.z;
            if (along < at - 1.5 || along < 2 || !this.once.add(one.getUUID())) {
               continue;
            }
            if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(.7F))) {
               Fight.throwBack(one, one.getX() * 2 - this.getX(), one.getZ() * 2 - this.getZ(), Math.min(6, along - 2), .3);
            }
         }
      } else if (this.age > HAULS + 16) {
         this.done(16);
      }
   }

   /** Straight up from his back; they come down one by one, and stay. */
   private void rain(ServerLevel level, GateStage gate) {
      this.still();
      if (this.age == 8) {
         this.sound(SoundEvents.TRIDENT_THROW.value(), 2.4F, .5F);
         int many = gate.red ? 8 : 5;
         List<double[]> at = new ArrayList<>();
         for (ServerPlayer one : gate.hunters()) {
            at.add(new double[]{gate.x(one.getX()), gate.y(one.getY()), gate.z(one.getZ())});
         }
         int people = at.size();
         for (int k = 0; at.size() < many && k < 60; k++) {
            double[] by = people == 0 ? new double[]{this.x(), 0, this.z()} : at.get(k % people);
            double a = this.random.nextDouble() * Math.PI * 2, r = 3.6 + this.random.nextDouble() * 5, x = by[0] + Math.cos(a) * r, z = by[2] + Math.sin(a) * r;
            if (at.stream().allMatch(p -> Math.hypot(p[0] - x, p[2] - z) > 3.4)) {
               at.add(new double[]{x, by[1], z});
            }
         }
         for (double[] p : at) {
            Vec3 w = gate.world(p[0], p[1], p[2]);
            double y = GateA7Creature.ground(level, w.x, w.y, w.z, 4);
            if (Double.isNaN(y)) {
               continue;
            }
            gate.prop("iron", p[0], gate.y(y), p[2], this.random.nextInt(360), 400).passing(230);
            this.markExactly(w.x, y, w.z, 1.9, 30, 0, ORANGE, () -> {
               level.playSound(null, w.x, y, w.z, SoundEvents.TRIDENT_HIT_GROUND, SoundSource.HOSTILE, 1.8F, .7F);
               for (ServerPlayer one : this.hunters(80)) {
                  if (flat(w.x, w.z, one) <= 2 && Math.abs(one.getY() - y) < 2.6 && this.burnt(one, 1)) {
                     Fight.throwBack(one, w.x, w.z, 2.5, .3);
                     Wounds.add(one, Wounds.Kind.DENT, this, 1);
                  }
               }
               this.irons.add(new Standing(gate.x(w.x), gate.z(w.z), this.tickCount + 196));
            });
         }
      }
      if (this.age > 34) {
         this.done(16);
      }
   }

   /** Where the chain is on its way round, as a yaw. */
   public static double sweep(float t, float yaw, boolean left) {
      double share = Math.clamp((t - SWEEPS) / (SWEPT - SWEEPS), 0, 1);
      return yaw + (left ? -1 : 1) * (share - .5) * ARC;
   }

   private void chain(ServerLevel level, GateStage gate) {
      this.still();
      boolean left = this.flag(LEFT);
      if (this.age < SWEEPS) {
         ServerPlayer hunter = this.nearest();
         if (hunter != null && this.age < 14) {
            this.face(hunter.getX(), hunter.getZ(), 7);
         }
         if (this.age == 4 || this.age == 15) {
            this.sound(SoundEvents.CHAIN_PLACE, 2.4F, .5F);
         }
         if (this.age % 3 == 1) {
            double from = sweep(0, this.getYRot(), left);
            Vec3 d = GateA7Creature.way(from), o = this.position().add(0, .2, 0);
            GateA7Creature.line(level, o.add(d.scale(INNER)), o.add(d.scale(OUTER)), ORANGE, 1.6F, .5);
            // sparks run ahead the way it will go
            double at = from + (left ? -1 : 1) * ARC * (this.age % 12) / 12.0;
            for (double r = 5; r <= OUTER; r += 2.6) {
               Vec3 p = GateA7Creature.way(at).scale(r);
               circle(level, o.x + p.x, o.y, o.z + p.z, .15, ORANGE, 2);
            }
         }
         return;
      }
      if (this.age <= SWEPT) {
         double yaw = sweep(this.age, this.getYRot(), left);
         if (this.age % 7 == 0) {
            this.sound(SoundEvents.CHAIN_FALL, 1.8F, .5F);
         }
         for (ServerPlayer one : this.hunters(OUTER + 2)) {
            double d = flat(this.getX(), this.getZ(), one), to = Math.toDegrees(Math.atan2(one.getZ() - this.getZ(), one.getX() - this.getX())) - 90, off = Math.IEEEremainder(yaw - to, 360) * (left ? -1 : 1);
            if (d < INNER || d > OUTER + .3 || off < -2 || off > 9 || Math.abs(one.getY() - this.getY()) > 2 || !this.once.add(one.getUUID())) {
               continue;
            }
            if (this.between(this.x(), this.z(), gate.x(one.getX()), gate.z(one.getZ()))) {
               this.sound(SoundEvents.ANVIL_LAND, .7F, 1.5F);
               continue;
            }
            this.turnedAside = false;
            if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(.9F))) {
               Fight.throwBack(one, this.getX(), this.getZ(), 4, .35);
            }
            if (this.turnedAside) {
               // it jumps back, round his legs
               this.sound(SoundEvents.CHAIN_PLACE, 2.4F, .7F);
               this.open(OPEN, 60, 1.15F);
               return;
            }
         }
      } else if (this.age > SWEPT + 14) {
         this.done(18);
      }
   }

   /** He leans on the chain, she buries her bow, and what is loose at the stern comes down the deck. */
   private void head(ServerLevel level, GateStage gate) {
      this.still();
      Vec3 rail = gate.world(14 * this.m(), 0, this.z());
      this.face(rail.x, rail.z, 8);
      int runs = gate.red ? 3 : 2;
      if (this.age == 1) {
         this.lanes.clear();
         for (int i = 0; i < 9; i++) {
            if (i != 4) {
               this.lanes.add(i);
            }
         }
         Collections.shuffle(this.lanes, new java.util.Random(this.random.nextLong()));
         this.sound(SoundEvents.WOOD_BREAK, 3, .5F);
         this.sound(SoundEvents.CHAIN_PLACE, 2.4F, .5F);
      }
      for (int run = 0; run < runs; run++) {
         int goes = FIRST_RUN + run * NEXT_RUN, t = this.age - goes;
         if (t < -FIRST_RUN || t > RUNS + 2) {
            continue;
         }
         List<Integer> now = this.lanes.subList(run % 2 * 4, run % 2 * 4 + 4);
         if (t < 0 && this.age % 6 == 1) {
            for (int lane : now) {
               Vec3 from = gate.world(-12 + lane * 3, 0, -21);
               GateA7Creature.lane(level, from, 0, 21 + this.end(lane), 2.8, ORANGE);
            }
         }
         if (t == -4) {
            for (int lane : now) {
               gate.prop("cask", -12 + lane * 3, 0, -21, 0, 100 + (int)(21 + this.end(lane))).passing(RUNS + 12);
            }
            this.once.clear();
         }
         if (t >= 0 && t <= RUNS) {
            double z = -21 + casks(t);
            if (t % 6 == 0) {
               gate.sound(SoundEvents.WOOD_HIT, 0, 1, z, 3, .5F);
               gate.sound(SoundEvents.BARREL_OPEN, 6, 1, z, 2, .5F);
            }
            for (ServerPlayer one : gate.hunters()) {
               double x = gate.x(one.getX()), pz = gate.z(one.getZ());
               int lane = (int)Math.floor((x + 13.5) / 3);
               if (Math.abs(pz - z) < 1.5 && gate.y(one.getY()) < 1.9 && gate.y(one.getY()) > -1 && now.contains(lane) && Math.abs(x + 12 - lane * 3) < 1.4 && this.once.add(one.getUUID()) && this.burnt(one, 1)) {
                  Fight.throwBack(one, one.getX(), one.getZ() - 1, 4, .4);
               }
            }
         }
      }
      if (this.age > FIRST_RUN + (runs - 1) * NEXT_RUN + RUNS + 10) {
         this.done(24);
      }
   }

   /** How far down the deck a cask has come. His art asks too. */
   public static double casks(double t) {
      return t <= 0 ? 0 : t < 12 ? t * t * .07 : 10.08 + (t - 12) * 1.68;
   }

   /** Where a lane ends towards the bow. */
   private double end(int lane) {
      double x = Math.abs(-12 + lane * 3) + 1.6, z = 34;
      while (z > 20 && GateA7Place.breadth(z) - 1 < x) {
         z -= .5;
      }
      return z;
   }

   /** Over on the line, feet first. */
   private void hand(ServerLevel level, GateStage gate, ServerPlayer hunter) {
      if (this.age < 10) {
         this.still();
         if (hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 12);
         }
         return;
      }
      if (this.age == 10) {
         if (hunter == null) {
            this.done(10);
            return;
         }
         double x = gate.x(hunter.getX()), z = gate.z(hunter.getZ()), dx = x - this.x(), dz = z - this.z(), l = Math.hypot(dx, dz), f = l > 20 ? 20 / l : 1;
         this.toX = Math.clamp(this.x() + dx * f, -11, 11);
         this.toZ = Math.clamp(this.z() + dz * f, -19, 21);
         for (int s : new int[]{-14, 14}) {
            if (Math.hypot(this.toX, this.toZ - s) < 3.2) {
               this.toX = this.toX < 0 ? -3.2 : 3.2;
            }
         }
         this.fromX = this.x();
         this.fromZ = this.z();
         this.sound(SoundEvents.TRIDENT_THROW.value(), 2, .6F);
         Vec3 at = gate.world(this.toX, 0, this.toZ);
         this.markExactly(at.x, at.y, at.z, 3.4, LANDS - 10, 0, ORANGE, null);
      }
      if (this.age == JUMPS) {
         this.sound(SoundEvents.TRIDENT_RETURN, 2, .5F);
      }
      if (this.age >= JUMPS && this.age <= LANDS) {
         double t = (this.age - JUMPS + 1.0) / (LANDS - JUMPS), x = this.fromX + (this.toX - this.fromX) * Math.min(1, t), z = this.fromZ + (this.toZ - this.fromZ) * Math.min(1, t);
         this.setDeltaMovement(x - this.x(), this.getDeltaMovement().y, z - this.z());
      } else {
         this.still();
      }
      if (this.age == LANDS) {
         this.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 2, .6F);
         for (ServerPlayer one : this.hunters(9)) {
            if (flat(this.getX(), this.getZ(), one) <= 3.6 && Math.abs(one.getY() - gate.world(0, 0, 0).y) < 2.6 && this.burnt(one, 1.3F)) {
               Fight.throwBack(one, this.getX(), this.getZ(), 4, .4);
               Wounds.add(one, Wounds.Kind.UNMOORED, this, 1);
            }
         }
         this.open(OPEN, 45, 1.1F);
      }
   }

   private void tow(ServerLevel level, GateStage gate) {
      this.still();
      if (this.age == 1) {
         ServerPlayer far = null;
         for (ServerPlayer one : this.hunters(20)) {
            if (GateA7Place.main(gate.x(one.getX()), gate.z(one.getZ())) && (far == null || one.distanceToSqr(this) > far.distanceToSqr(this))) {
               far = one;
            }
         }
         if (far == null) {
            this.done(10);
            return;
         }
         this.prey(far);
         this.sound(SoundEvents.LEASH_KNOT_PLACE, 2.4F, .6F);
      }
      ServerPlayer hunter = this.nearest();
      if (hunter == null) {
         this.done(10);
         return;
      }
      if (this.age < LOOPS) {
         this.face(hunter.getX(), hunter.getZ(), 14);
         if (this.age % 3 == 0) {
            GateA7Creature.line(level, this.position().add(0, 4, 0), hunter.position().add(0, 1, 0), ORANGE, 1.2F, .6);
         }
         if (this.age % 8 == 4) {
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, .5F);
         }
         return;
      }
      if (this.age == LOOPS) {
         this.sound(SoundEvents.FISHING_BOBBER_THROW, 2.4F, .5F);
         if (flat(this.getX(), this.getZ(), hunter) > 21 || this.between(this.x(), this.z(), gate.x(hunter.getX()), gate.z(hunter.getZ()))) {
            this.done(24);
            return;
         }
         this.turnedAside = false;
         boolean hit = Fight.hurt(hunter, this.damageSources().mobAttack(this), this.power(.4F));
         if (this.turnedAside) {
            this.open(OPEN, 40, 1.15F);
            return;
         }
         if (hit && Holds.seize(this, hunter, 50, 3.4, .1, held -> {
            this.lands = true;
            Holds.toss(this, held, 5, this.power(.7F));
            Wounds.add(held, Wounds.Kind.UNMOORED, this, 1);
            this.sound(SoundEvents.LEASH_KNOT_BREAK, 2, .7F);
         })) {
            this.lands = false;
            this.tugs = 0;
            this.act(TOWING);
            return;
         }
      }
      if (this.age > LOOPS + 14) {
         this.done(20);
      }
   }

   /** He walks off, and whoever is on the line comes with him. */
   private void towing(GateStage gate) {
      Vec3 d = GateA7Creature.way(this.getYRot());
      double x = this.x() - d.x * 4, z = this.z() - d.z * 4;
      if (Math.abs(x) > 10.5 || z < -19 || z > 20.5) {
         // round, before the rail
         this.setYRot(this.getYRot() + 7);
         this.yBodyRot = this.yHeadRot = this.getYRot();
      }
      this.glide(x, z, .24);
      if (this.lands) {
         if (this.age > 62) {
            this.done(18);
         }
      } else if (Holds.of(this) == null) {
         this.sound(SoundEvents.LEASH_KNOT_BREAK, 2.4F, .6F);
         this.open(OPEN, 60, 1.15F);
      } else if (this.age > 70) {
         Holds.drop(this);
         this.done(18);
      }
   }

   /** Every iron he has, out in a star, and again between. */
   private void star(ServerLevel level, GateStage gate) {
      this.still();
      if (this.age == 1) {
         this.starYaw = this.getYRot();
         this.sound(SoundEvents.TRIDENT_RETURN, 2.4F, .5F);
      }
      int stars = gate.red ? 4 : 3;
      for (int k = 0; k < stars; k++) {
         int at = VOLLEY + k * AGAIN;
         double base = this.starYaw + (k % 2) * 22.5;
         if (this.age < at && this.age >= at - (k == 0 ? VOLLEY : AGAIN) && this.age % 4 == 1) {
            for (int i = 0; i < 8; i++) {
               GateA7Creature.lane(level, this.position(), base + i * 45, this.rail(base + i * 45), 1.8, ORANGE);
            }
         }
         if (this.age == at) {
            this.sound(SoundEvents.TRIDENT_RIPTIDE_2.value(), 2.4F, .6F);
            this.once.clear();
            for (int i = 0; i < 8; i++) {
               double yaw = base + i * 45, far = this.rail(yaw);
               gate.prop("iron", this.x(), 1.3, this.z(), (float)yaw, 200 + (int)far).passing(16);
               for (ServerPlayer one : GateA7Creature.inLane(this, this.hunters(26), yaw, far, 1.8)) {
                  if (flat(this.getX(), this.getZ(), one) > 1.3 && this.once.add(one.getUUID()) && this.burnt(one, 1.1F)) {
                     Fight.throwBack(one, this.getX(), this.getZ(), 4, .35);
                  }
               }
            }
         }
      }
      if (this.age > VOLLEY + (stars - 1) * AGAIN + 8) {
         this.open(KNEEL, 80, 1.25F);
      }
   }

   private double rail(double yaw) {
      return Math.min(20, cast(this.x(), this.z(), yaw)[0]);
   }

   // ---------------------------------------------------------------- the turn to a phase

   @Override
   protected void turning(ServerLevel level, int phase) {
      GateStage gate = this.gate();
      if (gate == null) {
         return;
      }
      if (this.age <= 1) {
         Holds.drop(this);
         this.clearFloor();
         this.soft = 1;
         this.flag(STUCK, false);
         boolean away = this.flag(AWAY) || !GateA7Place.main(this.x(), this.z());
         this.flag(AWAY, false);
         if (away) {
            // from now on he stays on his own deck
            gate.move(this, 0, 0, 4);
            this.setDeltaMovement(Vec3.ZERO);
         }
         GateA7Whales.of(gate).fast(gate);
         this.sound(SoundEvents.CHAIN_PLACE, 3, .5F);
      }
      this.glide(6 * this.m(), 0, .3);
      Vec3 rail = gate.world(20 * this.m(), 0, 0);
      this.face(rail.x, rail.z, 8);
      if (phase == 2) {
         if (this.age % 9 == 4 && this.age < 50) {
            this.sound(SoundEvents.CHAIN_FALL, 2.4F, .5F + this.age * .004F);
         }
         if (this.age == 50) {
            GateA7.over(gate);
         }
      } else if (this.age == 20) {
         GateA7Song.call(gate, GateA7Paths.MOTHER, GateA7Whales.of(gate).where(gate, GateA7Paths.MOTHER), 1.5F);
         gate.sound(SoundEvents.WARDEN_SONIC_CHARGE, 20 * this.m(), 14, 0, 2, .5F);
      }
   }

   // ---------------------------------------------------------------- a hunt: he comes and goes on an iron with a line

   private void leaves(GateStage gate) {
      this.still();
      if (this.age == 2) {
         this.sound(SoundEvents.TRIDENT_THROW.value(), 2, .6F);
      }
      if (this.age == 20) {
         this.sound(SoundEvents.TRIDENT_RETURN, 2.4F, .6F);
      }
      if (this.age == 30) {
         this.flag(AWAY, true);
         this.awayUntil = this.tickCount + 340 + this.random.nextInt(110);
         this.comes = null;
         this.clearFloor();
         gate.move(this, 0, 26, 0);
         this.setDeltaMovement(Vec3.ZERO);
         this.done(0);
      }
   }

   private void waits(ServerLevel level, GateStage gate) {
      this.setDeltaMovement(Vec3.ZERO);
      this.gap = 0;
      if (this.comes != null) {
         if (this.tickCount < this.comesAt) {
            return;
         }
         ServerPlayer hunter = this.nearest();
         gate.move(this, gate.x(this.comes.x), gate.y(this.comes.y), gate.z(this.comes.z));
         if (hunter != null) {
            this.setYRot((float)Math.toDegrees(Math.atan2(hunter.getZ() - this.comes.z, hunter.getX() - this.comes.x)) - 90);
            this.yBodyRot = this.yHeadRot = this.getYRot();
         }
         this.comes = null;
         this.flag(AWAY, false);
         this.visit = 1;
         this.visitHealth = this.getHealth();
         this.act(COMES);
         this.sound(SoundEvents.TRIDENT_RETURN, 2, .5F);
         return;
      }
      if (this.tickCount < this.awayUntil || this.tickCount % 10 != 0) {
         return;
      }
      List<ServerPlayer> all = gate.hunters();
      if (all.isEmpty()) {
         return;
      }
      ServerPlayer hunter = all.get(this.random.nextInt(all.size()));
      for (int k = 0; k < 16; k++) {
         // where there is no room at that distance he looks nearer and farther after ten seconds
         double far = this.tickCount - this.awayUntil < 200 ? 7 : 4 + this.random.nextDouble() * 14;
         double a = this.random.nextDouble() * Math.PI * 2, x = hunter.getX() + Math.cos(a) * far, z = hunter.getZ() + Math.sin(a) * far, y = GateA7Creature.ground(level, x, hunter.getY(), z, 2);
         if (Double.isNaN(y) || Math.abs(y - hunter.getY()) > 2.2) {
            continue;
         }
         boolean room = true;
         for (int i = 0; i < 8 && room; i++) {
            double gy = GateA7Creature.ground(level, x + Math.cos(i * Math.PI / 4) * 1.8, y, z + Math.sin(i * Math.PI / 4) * 1.8, 2);
            room = !Double.isNaN(gy) && Math.abs(gy - y) < .7;
         }
         if (!room) {
            continue;
         }
         this.prey(hunter);
         double fy = y;
         this.comes = new Vec3(x, y, z);
         this.comesAt = this.tickCount + 46;
         gate.prop("iron", gate.x(x), gate.y(y), gate.z(z), this.random.nextInt(360), 400).passing(60);
         this.markExactly(x, y, z, 2.2, 26, .6F, ORANGE, () -> level.playSound(null, x, fy, z, SoundEvents.TRIDENT_HIT_GROUND, SoundSource.HOSTILE, 2, .6F));
         return;
      }
   }

   /** A hunt begins on his own deck, and he sets out at once. */
   void setOut() {
      this.visit = 420;
      this.visitHealth = this.getHealth();
   }
}
