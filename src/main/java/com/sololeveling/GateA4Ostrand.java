package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Ostrand, the Architect. He never let his tower land: as long as it falls it is not broken. He stands on the nib of a
 * pen and needs no floor; what he draws in blue will stand there. Section 11 of docs/gates/a4-long-fall.md.
 */
public class GateA4Ostrand extends GateLord {
   public static final int RULE = FIRST, SQUARE = FIRST + 1, PLUMB = FIRST + 2, COLONNADE = FIRST + 3, STRIKEOUT = FIRST + 4, ELEVATION = FIRST + 5, ROLL = FIRST + 6, LETGO = FIRST + 7;
   /** Open after a parry; one of his sheets round a hunter; on his knee; folding himself away; drawn again elsewhere. */
   public static final int OPEN = 40, HELD = 41, KNEEL = 42, FOLD = 43, DRAWN = 44;
   /** Flags: he is folded away; his square is stuck in the floor. */
   public static final int AWAY = 1, STUCK = 2;
   /** The moments of his attacks, for his art too. */
   public static final int RULE1 = 15, RULE2 = 29, RULE3 = 43, FALLS = 25, SWINGS = 24, TURN_TICKS = 22, PUSH = 38, SNIP = 40, LANDS = 116;
   public static final double INNER = 6.2, OUTER = 10.8, REACH = 7.4;
   private static final int BLUE = GateA4Works.BLUE, ORANGE = GateA4Works.ORANGE;

   private final int[] ready = new int[16];
   private final Map<UUID, Integer> struck = new HashMap<>();
   private final List<Vec3> safe = new ArrayList<>();
   private int last = -1, before = -1, openFor, side = 1, parries, sector = -1, cuts, alone, cycle, awayUntil, visit;
   private boolean turnedAside, lands;
   private float visitHealth;
   private double wallYaw;
   private float soft = 1.0F;

   public GateA4Ostrand(EntityType<? extends GateA4Ostrand> type, Level level) {
      super(type, level, BossEvent.BossBarColor.BLUE);
      this.noPhysics = true;
      this.setNoGravity(true);
   }

   @Override
   public String shape() {
      return "ostrand";
   }

   @Override
   protected double throwing() {
      return this.phase() >= 3 ? 4 : 5;
   }

   @Override
   protected int turns() {
      return GateA4Air.TURN;
   }

   @Override
   protected int dying() {
      return 66;
   }

   private GateStage gate() {
      return this.stage instanceof GateStage gate ? gate : null;
   }

   private boolean hunts() {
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
      this.act(act);
   }

   private void open(int ticks, float soft) {
      this.openFor = ticks;
      this.soft = soft;
      this.setDeltaMovement(Vec3.ZERO);
      this.act(OPEN);
   }

   @Override
   protected void done(int gap) {
      this.soft = 1.0F;
      this.flag(STUCK, false);
      this.side = this.random.nextBoolean() ? 1 : -1;
      super.done(gap);
   }

   @Override
   protected boolean canReel() {
      int act = this.act();
      return super.canReel() && act != OPEN && act != KNEEL && act != ELEVATION && act != LETGO && act != FOLD && act != DRAWN && !this.flag(STUCK) && !this.flag(AWAY);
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
         if (this.act() == OPEN || this.act() == KNEEL || this.flag(STUCK)) {
            amount *= this.soft;
         } else if (this.act() == ELEVATION && this.age > PUSH && source.getEntity() instanceof ServerPlayer hunter && this.off(hunter) > 90) {
            amount *= 1.25F;
         }
      }
      return super.hurt(source, amount);
   }

   // ---------------------------------------------------------------- gliding

   /** Goes towards a place, in the gate's own numbers, no faster than so many blocks a tick, and never farther out than he may. */
   private void glide(double x, double z, double speed) {
      double r = Math.hypot(x, z), most = this.hunts() ? 200 : 22.5;
      if (r > most) {
         x *= most / r;
         z *= most / r;
      }
      double dx = x - this.x(), dz = z - this.z(), l = Math.hypot(dx, dz), v = Math.min(speed, l * .2);
      Vec3 to = l < .05 ? Vec3.ZERO : new Vec3(dx / l * v, 0, dz / l * v);
      Vec3 now = this.getDeltaMovement();
      this.setDeltaMovement(now.x + (to.x - now.x) * .25, now.y, now.z + (to.z - now.z) * .25);
   }

   private void still() {
      Vec3 now = this.getDeltaMovement();
      this.setDeltaMovement(now.x * .6, now.y, now.z * .6);
   }

   /** He keeps to the height of the floor under him; over a gap to that of the core. */
   private double height() {
      if (this.stage == null) {
         return this.getY();
      }
      if (this.flag(AWAY)) {
         return this.getY();
      }
      if (this.hunts() && Math.hypot(this.x(), this.z()) > 27) {
         double y = GateA4Creature.ground(this.level(), this.getX(), this.getY(), this.getZ(), 5);
         return Double.isNaN(y) ? this.getY() : y;
      }
      double feet = GateA4Works.of(this.gate()).feet(this.x(), this.z());
      return this.stage.world(0, feet < -50 ? 0 : feet, 0).y;
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      this.setNoGravity(true);
      this.fallDistance = 0;
      double dy = this.height() - this.getY();
      Vec3 v = this.getDeltaMovement();
      this.setDeltaMovement(v.x, Math.clamp(dy * .25, -.5, .5), v.z);
      GateStage gate = this.gate();
      if (gate == null || !this.isAlive()) {
         return;
      }
      if (!this.flag(AWAY) && this.act() != SLEEP && this.tickCount % 2 == 0 && v.horizontalDistanceSqr() > .002) {
         // the line his pen leaves
         level.sendParticles(new net.minecraft.core.particles.DustParticleOptions(Vec3.fromRGB24(0x3F69A8).toVector3f(), .7F), this.getX(), this.getY() + .06, this.getZ(), 1, 0, 0, 0, 0);
      }
      if (this.phase() >= 3 && this.act() != TURN && ++this.cycle % 320 == 0) {
         this.shift(gate);
      }
   }

   /** In the last phase the ground is never the same for long: a shard comes, and after it another goes. */
   private void shift(GateStage gate) {
      GateA4Works works = GateA4Works.of(gate);
      List<Integer> gaps = new ArrayList<>(), lying = new ArrayList<>();
      for (int s = 0; s < 6; s++) {
         if (works.empty(s)) {
            gaps.add(s);
         } else if (works.still(s)) {
            lying.add(s);
         }
      }
      if (gaps.isEmpty()) {
         return;
      }
      works.dock(gate, gaps.get(this.random.nextInt(gaps.size())), GateA4Pieces.SHARD);
      if (lying.size() >= 4) {
         int goes = lying.get(this.random.nextInt(lying.size()));
         gate.after(130, () -> {
            if (this.isAlive() && works.lying() > 4) {
               works.strikeOut(gate, goes, 60, -1, 0);
            }
         });
      }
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
      if (this.hunts() && (this.age > 1 || this.visit > 0)) {
         if (this.visit++ > 500 || this.visitHealth - this.getHealth() > this.getMaxHealth() * .1F) {
            this.act(FOLD);
            return;
         }
      }
      double hx = this.stage.x(hunter.getX()), hz = this.stage.z(hunter.getZ());
      if (!this.hunts() && Math.hypot(hx, hz) > 34) {
         // nobody is on his floor: he goes back to his drawing
         this.glide(0, -6, .12);
         this.face(hunter.getX(), hunter.getZ(), 3);
         return;
      }
      if (gate.clear == GateRoll.Clear.HOLD && gate.drawn) {
         this.alone = distance > 14 ? this.alone + 1 : 0;
         if (this.alone > 160) {
            this.glide(GateA4.STONE.getX(), GateA4.STONE.getZ(), .16);
            this.face(gate.world(GateA4.STONE.getX(), 0, GateA4.STONE.getZ()).x, gate.world(0, 0, GateA4.STONE.getZ()).z, 6);
            return;
         }
      }
      // five to seven off, and a quarter round while he thinks
      double a = Math.atan2(this.z() - hz, this.x() - hx) + this.side * .32;
      this.glide(hx + Math.cos(a) * 5.8, hz + Math.sin(a) * 5.8, distance > 11 ? .34 : .2);
      this.face(hunter.getX(), hunter.getZ(), 9);
      if (this.gap > 0) {
         return;
      }
      int next = this.choose(gate, hunter, distance);
      if (next >= 0) {
         this.begins(gate, next);
      }
   }

   private int choose(GateStage gate, ServerPlayer hunter, double distance) {
      GateA4Works works = GateA4Works.of(gate);
      int phase = this.phase();
      double best = 0;
      int found = -1;
      for (int act = RULE; act <= LETGO; act++) {
         if (!this.ready(act) || act == this.last && act == this.before) {
            continue;
         }
         boolean may = switch (act) {
            case RULE -> distance < REACH;
            case SQUARE -> distance < 8.5;
            case PLUMB -> distance < 13;
            case COLONNADE -> phase <= 2 && !this.hunts() && works.columns.size() < 5;
            case STRIKEOUT -> !this.hunts() && !works.busy() && works.lying() >= (phase == 3 ? 5 : 6);
            case ELEVATION -> phase >= 2 && !this.hunts();
            case ROLL -> phase >= 3 && distance < 8;
            default -> phase >= 3 && !works.busy() && this.getHealth() < this.getMaxHealth() * .3F;
         };
         if (!may) {
            continue;
         }
         double weight = switch (act) {
            case RULE -> 3;
            case SQUARE -> 2.6;
            case PLUMB, ROLL -> 2.4;
            case COLONNADE -> 2.2;
            case STRIKEOUT -> 2.6;
            case ELEVATION -> 3;
            default -> 6;
         };
         weight *= (act == this.last ? .25 : 1) * (.4 + this.random.nextDouble());
         if (weight > best) {
            best = weight;
            found = act;
         }
      }
      return found;
   }

   private void begins(GateStage gate, int act) {
      this.start(act, switch (act) {
         case RULE -> 40;
         case SQUARE -> 90;
         case PLUMB -> 170;
         case COLONNADE -> 300;
         case STRIKEOUT -> 300;
         case ELEVATION -> 380;
         case ROLL -> 240;
         default -> 620;
      });
      this.cuts = 0;
      if (act == STRIKEOUT) {
         this.sector = this.crossed(gate);
         if (this.sector < 0) {
            this.done(10);
         }
      }
   }

   /** Which sector he is not satisfied with: one that hunters stand on, a raised one first. */
   private int crossed(GateStage gate) {
      GateA4Works works = GateA4Works.of(gate);
      double best = -1;
      int found = -1;
      for (int s = 0; s < 6; s++) {
         if (!works.still(s)) {
            continue;
         }
         double weight = this.random.nextDouble();
         for (ServerPlayer hunter : gate.hunters()) {
            double x = gate.x(hunter.getX()), z = gate.z(hunter.getZ());
            if (Math.hypot(x, z) > GateA4Pieces.CORE && GateA4Pieces.sector(x, z) == s) {
               weight += works.kind[s] == GateA4Pieces.RAISED ? 1.6 : .8;
            }
         }
         if (weight > best) {
            best = weight;
            found = s;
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
         case RULE -> this.rule(level, gate, hunter);
         case SQUARE -> this.square(level, gate, hunter);
         case PLUMB -> this.plumb(level, gate, hunter);
         case COLONNADE -> this.colonnade(gate);
         case STRIKEOUT -> this.crossOut(level, gate);
         case ELEVATION -> this.elevation(level, gate);
         case ROLL -> this.roll(level, hunter);
         case HELD -> this.held(level);
         case LETGO -> this.letGo(level, gate);
         case FOLD -> this.foldAway(level, gate);
         case DRAWN -> {
            this.still();
            if (this.age >= 34) {
               this.done(8);
            }
         }
         default -> {
            // open, or on his knee
            this.still();
            if (this.age >= this.openFor) {
               this.done(16);
            }
         }
      }
   }

   private void rule(ServerLevel level, GateStage gate, ServerPlayer hunter) {
      this.still();
      int blows = gate.red ? 3 : 2;
      int next = this.age <= RULE1 ? RULE1 : this.age <= RULE2 ? RULE2 : RULE3;
      if (hunter != null && next - this.age > 5) {
         this.face(hunter.getX(), hunter.getZ(), 6);
         if (flat(this.getX(), this.getZ(), hunter) > 5.4) {
            Vec3 d = GateA4Creature.way(this.getYRot());
            this.setDeltaMovement(d.x * .22, this.getDeltaMovement().y, d.z * .22);
         }
      }
      if (this.age == 2 || this.age == RULE1 + 2 || blows == 3 && this.age == RULE2 + 2) {
         this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), .7F, 1.3F);
      }
      if (this.age < (blows == 3 ? RULE3 : RULE2) && this.age % 4 == 1) {
         for (int k = -5; k <= 5; k++) {
            Vec3 d = GateA4Creature.way(this.getYRot() + k * 11);
            circle(level, this.getX() + d.x * REACH, this.getY() + .15, this.getZ() + d.z * REACH, .15, ORANGE, 1);
         }
      }
      for (int k = 0; k < blows; k++) {
         if (this.age == (k == 0 ? RULE1 : k == 1 ? RULE2 : RULE3)) {
            this.sound(SoundEvents.TRIDENT_THROW.value(), 1.8F, .6F);
            this.cut(gate, REACH, 120, k == 0 ? .7F : .8F);
         }
      }
      if (this.age == (blows == 3 ? RULE3 : RULE2) + 4) {
         if (this.parries >= blows) {
            this.open(40, 1.15F);
         }
      } else if (this.age > (blows == 3 ? RULE3 : RULE2) + 12) {
         this.done(16);
      }
   }

   /** A sweep of the square: a column between turns it aside from whoever stands behind it. */
   private void cut(GateStage gate, double reach, float arc, float power) {
      GateA4Works works = GateA4Works.of(gate);
      for (ServerPlayer one : this.hunters(reach + 4)) {
         if (flat(this.getX(), this.getZ(), one) > reach + .4 || this.off(one) > arc / 2 || Math.abs(one.getY() - this.getY()) > 5) {
            continue;
         }
         GateA4Works.Column column = works.between(this.x(), this.z(), gate.x(one.getX()), gate.z(one.getZ()));
         if (column != null) {
            gate.sound(SoundEvents.ANVIL_LAND, column.x, 2, column.z, .7F, 1.4F);
            Vec3 at = gate.world(column.x, 2, column.z);
            Fx.shards(gate.level, at.x, at.y, at.z, 12, .6, .3, GateA4Works.WHITE);
            continue;
         }
         if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(power))) {
            Fight.throwBack(one, this.getX(), this.getZ(), this.throwing() * .7, .3);
         }
      }
   }

   private void square(ServerLevel level, GateStage gate, ServerPlayer hunter) {
      this.still();
      if (this.age < FALLS) {
         if (hunter != null && this.age < 17) {
            this.face(hunter.getX(), hunter.getZ(), 7);
         }
         if (this.age % 3 == 1) {
            GateA4Creature.lane(level, this.position(), this.getYRot(), 9, 2.6, ORANGE);
         }
         if (this.age == 3) {
            this.sound(SoundEvents.BREEZE_INHALE, 1.6F, .7F);
         }
         return;
      }
      if (this.age == FALLS) {
         this.sound(SoundEvents.ANVIL_LAND, 1.4F, .6F);
         this.sound(SoundEvents.MACE_SMASH_GROUND, 1.8F, .7F);
         this.turnedAside = false;
         Vec3 d = GateA4Creature.way(this.getYRot());
         for (double t = 2; t < 9; t += 1.4) {
            Fx.shards(level, this.getX() + d.x * t, this.getY() + .2, this.getZ() + d.z * t, 5, .4, .3, GateA4Works.WHITE);
         }
         for (ServerPlayer one : GateA4Creature.inLane(this, this.hunters(13), this.getYRot(), 9, 2.6)) {
            if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.5F))) {
               Fight.throwBack(one, one.getX() - d.x, one.getZ() - d.z, this.throwing(), .42);
            }
         }
         int stuck = 50;
         GateA4Works works = GateA4Works.of(gate);
         for (GateA4Works.Column column : List.copyOf(works.columns)) {
            Vec3 at = gate.world(column.x, 0, column.z);
            double x = at.x - this.getX(), z = at.z - this.getZ(), along = x * d.x + z * d.z, off = Math.abs(x * -d.z + z * d.x);
            if (column.stands && along > 0 && along < 10 && off < 2.4) {
               works.fell(gate, column, true);
               stuck = 75;
            }
         }
         this.openFor = FALLS + stuck;
         this.soft = 1.15F;
         this.flag(STUCK, true);
         return;
      }
      if (this.age > this.openFor) {
         this.done(14);
      } else if (this.age % 14 == 0) {
         this.sound(SoundEvents.GRINDSTONE_USE, .7F, 1.4F);
      }
   }

   /** Where the bob is on its round, as a yaw. */
   public static double bob(float t, float yaw) {
      return yaw + 90 + (t - SWINGS) * 360.0 / TURN_TICKS;
   }

   private void plumb(ServerLevel level, GateStage gate, ServerPlayer hunter) {
      this.still();
      int over = SWINGS + 2 * TURN_TICKS;
      if (this.age < over && this.age % 4 == 1) {
         circle(level, this.getX(), this.getY() + .15, this.getZ(), INNER, ORANGE, 26);
         circle(level, this.getX(), this.getY() + .15, this.getZ(), OUTER, ORANGE, 40);
      }
      if (this.age < SWINGS) {
         if (this.age == 3 || this.age == 13) {
            this.sound(SoundEvents.BREEZE_IDLE_AIR, 1.6F, .6F + this.age * .02F);
         }
         return;
      }
      if (this.age < over) {
         double yaw = bob(this.age, this.getYRot());
         if (this.age % 6 == 0) {
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, .6F);
         }
         for (ServerPlayer one : this.hunters(OUTER + 2)) {
            double d = flat(this.getX(), this.getZ(), one);
            double to = Math.toDegrees(Math.atan2(one.getZ() - this.getZ(), one.getX() - this.getX())) - 90;
            double off = Math.IEEEremainder(yaw - to, 360);
            if (d < INNER || d > OUTER + .3 || off < 0 || off > 24 || Math.abs(one.getY() - this.getY()) > 4.5 || this.age - this.struck.getOrDefault(one.getUUID(), -99) < 15) {
               continue;
            }
            this.struck.put(one.getUUID(), this.age);
            if (GateA4Works.of(gate).between(this.x(), this.z(), gate.x(one.getX()), gate.z(one.getZ())) != null) {
               this.sound(SoundEvents.ANVIL_LAND, .7F, 1.6F);
               continue;
            }
            this.turnedAside = false;
            if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(.8F))) {
               Fight.throwBack(one, this.getX(), this.getZ(), this.throwing() * .7, .3);
            }
            if (this.turnedAside) {
               // the line winds round him
               this.sound(SoundEvents.CHAIN_PLACE, 1.8F, .6F);
               this.open(45, 1.15F);
               return;
            }
         }
         return;
      }
      if (this.age == over) {
         ServerPlayer far = null;
         for (ServerPlayer one : this.hunters(34)) {
            if (far == null || one.distanceToSqr(this) > far.distanceToSqr(this)) {
               far = one;
            }
         }
         if (far != null) {
            // true as a plumb: it hangs over them, and drops
            Vec3 at = far.position();
            double y = this.floorUnder(gate, at);
            gate.prop("bob", gate.x(at.x), gate.y(y), gate.z(at.z), 0, 0).passing(46);
            this.markExactly(at.x, y, at.z, 2.4, 22, 1.0F, ORANGE, () -> {
               gate.sound(SoundEvents.ANVIL_LAND, gate.x(at.x), gate.y(y), gate.z(at.z), 1.1F, .8F);
               for (ServerPlayer one : this.hunters(60)) {
                  if (flat(at.x, at.z, one) < 2.4 && Math.abs(one.getY() - y) < 2.5) {
                     Wounds.add(one, Wounds.Kind.DENT, this, 1);
                  }
               }
            });
         }
      } else if (this.age > over + 26) {
         this.done(18);
      }
   }

   private double floorUnder(GateStage gate, Vec3 at) {
      double y = GateA4Creature.ground(gate.level, at.x, at.y, at.z, 6);
      return Double.isNaN(y) ? at.y : y;
   }

   private void colonnade(GateStage gate) {
      this.still();
      if (this.age == 8) {
         this.sound(SoundEvents.BASALT_BREAK, 2, .5F);
         GateA4Works works = GateA4Works.of(gate);
         List<int[]> marks = new ArrayList<>();
         for (ServerPlayer one : gate.hunters()) {
            marks.add(new int[]{(int)Math.round(gate.x(one.getX())), (int)Math.round(gate.z(one.getZ()))});
         }
         for (int k = 0; k < 3; k++) {
            double a = Math.PI * 2 * k / 3 + this.random.nextDouble() * 1.4, r = 5 + this.random.nextDouble() * 12;
            marks.add(new int[]{(int)Math.round(Math.cos(a) * r), (int)Math.round(Math.sin(a) * r)});
         }
         for (int[] m : marks) {
            if (works.columns.size() >= 4 + gate.party || !works.clear(m[0], m[1]) || Math.hypot(m[0] - this.x(), m[1] - this.z()) < 3 || gate.clear == GateRoll.Clear.HOLD && Math.hypot(m[0], m[1] - GateA4.STONE.getZ()) < 4) {
               continue;
            }
            Vec3 at = gate.world(m[0], 0, m[1]);
            works.column(gate, m[0], m[1], 28, 320);
            // it is drawn in blue, since it will stand there, and in orange, since it will strike there
            circle(gate.level, at.x, at.y + .16, at.z, 1.5, BLUE, 16);
            this.markExactly(at.x, at.y, at.z, 2.0, 27, 1.1F, ORANGE, () -> gate.sound(SoundEvents.BASALT_FALL, m[0], 1, m[1], 3, .5F));
         }
      }
      if (this.age > 40) {
         this.done(14);
      }
   }

   private void crossOut(ServerLevel level, GateStage gate) {
      this.still();
      this.sector = Math.max(0, this.sector); // the gate's pictures call this blow with no part chosen
      GateA4Works works = GateA4Works.of(gate);
      double[] at = GateA4Pieces.middle(Math.max(0, this.sector), 20);
      Vec3 to = gate.world(at[0], 0, at[1]);
      this.face(to.x, to.z, 12);
      if (this.age == 6) {
         int phase = this.phase(), kind = works.kind[this.sector];
         int back = phase == 1 ? GateA4Pieces.FLAT : phase == 2 ? kind == GateA4Pieces.FLAT ? GateA4Pieces.RAISED : GateA4Pieces.FLAT : -1;
         works.strikeOut(gate, this.sector, 60, back, phase == 1 ? 280 : 180);
         int next = (this.sector + 1) % 6;
         if (gate.red && works.still(next)) {
            int was = works.kind[next];
            works.strikeOut(gate, next, 72, phase == 1 ? GateA4Pieces.FLAT : phase == 2 ? was == GateA4Pieces.FLAT ? GateA4Pieces.RAISED : GateA4Pieces.FLAT : -1, phase == 1 ? 280 : 180);
         }
      }
      if (this.age > 58) {
         this.done(16);
      }
   }

   private void elevation(ServerLevel level, GateStage gate) {
      if (this.age == 1) {
         // it comes in from behind him, so that he pushes it towards most of them
         ServerPlayer hunter = this.nearest();
         double a = hunter == null ? 0 : Math.toDegrees(Math.atan2(gate.z(hunter.getZ()) - this.z(), gate.x(hunter.getX()) - this.x())) - 90;
         this.wallYaw = Math.round(a / 45) * 45;
         this.wall(gate, this.wallYaw);
         if (this.phase() >= 3) {
            double across = this.wallYaw + (this.random.nextBoolean() ? 90 : -90);
            gate.after(50, () -> {
               if (this.isAlive() && this.act() == ELEVATION) {
                  this.wall(gate, across);
               }
            });
         }
      }
      Vec3 d = GateA4Creature.way(this.wallYaw);
      double along = GateA4Air.wall(this.age) - 2.6;
      Vec3 at = gate.world(d.x * Math.max(-23, along), 0, d.z * Math.max(-23, along));
      if (this.age <= PUSH) {
         this.face(this.getX() + d.x * 9, this.getZ() + d.z * 9, 14);
         this.setDeltaMovement((at.x - this.getX()) / Math.max(1, PUSH - this.age + 1), this.getDeltaMovement().y, (at.z - this.getZ()) / Math.max(1, PUSH - this.age + 1));
         return;
      }
      this.face(this.getX() + d.x * 9, this.getZ() + d.z * 9, 30);
      Vec3 v = at.subtract(this.position());
      this.setDeltaMovement(Math.clamp(v.x, -.8, .8), this.getDeltaMovement().y, Math.clamp(v.z, -.8, .8));
      if (this.age > GateA4Air.WALL_GOES - 8) {
         this.done(24);
      }
   }

   /** One wall on its way across: it strikes whoever is not in line with one of its doorways, once. */
   private void wall(GateStage gate, double yaw) {
      gate.prop("piece", 0, 0, 0, (float)yaw, 400 + GateA4Pieces.WALL).passing(GateA4Air.WALL_GOES + 50);
      gate.prop("lines", 0, 0, 0, (float)yaw, 200).passing(GateA4Air.WALL_GOES);
      gate.sound(SoundEvents.PISTON_EXTEND, 0, 1, 0, 2.4F, .5F);
      Map<UUID, Boolean> hit = new HashMap<>();
      int era = GateA4Works.of(gate).era;
      Vec3 d = GateA4Creature.way(yaw);
      for (int t = GateA4Air.WALL_COMES - 6; t < GateA4Air.WALL_GOES + 6; t++) {
         int now = t;
         gate.after(t, () -> {
            if (!this.isAlive() || era != GateA4Works.of(gate).era) {
               return;
            }
            double at = GateA4Air.wall(now);
            if (now % 12 == 0) {
               gate.sound(SoundEvents.GRINDSTONE_USE, d.x * at, 1, d.z * at, 1.6F, .5F);
            }
            for (ServerPlayer one : gate.hunters()) {
               double x = gate.x(one.getX()), z = gate.z(one.getZ()), y = gate.y(one.getY()), far = x * d.x + z * d.z, off = x * -d.z + z * d.x;
               if (Math.abs(far - at) < 1.0 && Math.abs(off) <= GateA4Pieces.WIDE + .5 && y < GateA4Pieces.TALL && y > -3 && !GateA4Pieces.doorway(off) && hit.putIfAbsent(one.getUUID(), true) == null) {
                  if (Fight.hurt(one, Fight.area(this), this.power(1.1F))) {
                     // carried aside through the nearer door, not off the floor
                     double door = off < 0 ? -GateA4Pieces.DOOR : GateA4Pieces.DOOR;
                     Vec3 to = gate.world(d.x * (at + 3) - d.z * door, 0, d.z * (at + 3) + d.x * door);
                     Fight.throwBack(one, one.getX() * 2 - to.x, one.getZ() * 2 - to.z, this.throwing(), .35);
                  }
                  gate.sound(SoundEvents.MACE_SMASH_GROUND, x, 1, z, 1.4F, .8F);
               }
            }
         });
      }
   }

   private void roll(ServerLevel level, ServerPlayer hunter) {
      this.still();
      if (hunter != null && this.age < 14) {
         this.face(hunter.getX(), hunter.getZ(), 6);
      }
      if (this.age % 3 == 1 && this.age < 22) {
         GateA4Creature.lane(level, this.position(), this.getYRot(), 7, 2.6, ORANGE);
      }
      if (this.age == 4) {
         this.sound(SoundEvents.BOOK_PAGE_TURN, 2.4F, .5F);
      }
      if (this.age == 22) {
         this.sound(SoundEvents.BOOK_PUT, 2.4F, .5F);
         for (ServerPlayer one : GateA4Creature.inLane(this, this.hunters(11), this.getYRot(), 7, 2.6)) {
            this.turnedAside = false;
            boolean hit = Fight.hurt(one, this.damageSources().mobAttack(this), this.power(.5F));
            if (this.turnedAside) {
               this.open(40, 1.15F);
               return;
            }
            if (hit && Holds.seize(this, one, 34, 3.0, 2.4, held -> {
               this.lands = true;
               Holds.toss(this, held, 7, this.power(.8F));
               Wounds.add(held, Wounds.Kind.UNMOORED, this, 1);
               this.sound(SoundEvents.BOOK_PAGE_TURN, 2, .7F);
            })) {
               this.lands = false;
               this.act(HELD);
               return;
            }
         }
      }
      if (this.age > 38) {
         this.done(16);
      }
   }

   private void held(ServerLevel level) {
      this.still();
      if (this.lands) {
         if (this.age > 48) {
            this.done(18);
         }
      } else if (Holds.of(this) == null) {
         // a friend's blow has opened the roll
         this.sound(SoundEvents.SHEEP_SHEAR, 2, .6F);
         this.open(60, 1.2F);
      } else if (this.age > 60) {
         Holds.drop(this);
         this.done(18);
      }
   }

   private void letGo(ServerLevel level, GateStage gate) {
      if (this.age < SNIP) {
         this.glide(0, 0, .3);
         Vec3 at = this.position().add(0, 8.4, 0);
         if (this.age % 2 == 0) {
            GateA4Creature.line(level, at, at.add(0, 40, 0), BLUE, 1.6F, 1);
         }
         if (this.age % 10 == 1) {
            this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, .5F + this.age * .012F);
         }
         return;
      }
      this.still();
      if (this.age == SNIP) {
         this.sound(SoundEvents.SHEEP_SHEAR, 3, .6F);
         for (ServerPlayer one : gate.hunters()) {
            Holds.drop(this);
            one.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 16, 8, true, false, false));
            one.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, LANDS - SNIP + 16, 0, true, false, false));
         }
         this.rings(gate);
      }
      if (this.age > SNIP && this.age < LANDS) {
         if (this.age % 3 == 0) {
            for (Vec3 at : this.safe) {
               circle(level, at.x, at.y + .2, at.z, 2.6, BLUE, 26);
               circle(level, at.x, at.y + 1.6, at.z, 2.6, BLUE, 10);
            }
         }
         if (this.age % 12 == 0 && this.age > LANDS - 40) {
            circle(level, gate.world(0, 0, 0).x, gate.world(0, .2, 0).y, gate.world(0, 0, 0).z, GateA4Pieces.CORE, ORANGE, 60);
         }
         return;
      }
      if (this.age == LANDS) {
         gate.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 0, 0, 0, 5, .5F);
         Vec3 mid = gate.world(0, 0, 0);
         for (int k = 0; k < 60; k++) {
            double a = k * 2.399, r = 3 + k * .38;
            level.sendParticles(ParticleTypes.CLOUD, mid.x + Math.cos(a) * r, mid.y + .3, mid.z + Math.sin(a) * r, 3, .4, .1, .4, .1);
         }
         for (ServerPlayer one : gate.hunters()) {
            boolean kept = this.safe.stream().anyMatch(at -> flat(at.x, at.z, one) <= 2.9);
            if (!kept && Math.hypot(gate.x(one.getX()), gate.z(one.getZ())) < 28 && this.burnt(one, 1.3F)) {
               Fight.throwBack(one, one.getX() * 2 - mid.x, one.getZ() * 2 - mid.z, 3, .4);
            }
         }
         if (gate.red && this.cuts == 0) {
            this.cuts = 1;
            int cuts = this.cuts;
            this.act(LETGO);
            this.cuts = cuts;
            return;
         }
         this.safe.clear();
         this.openFor = 80;
         this.soft = 1.3F;
         this.sound(SoundEvents.CHAIN_FALL, 2, .6F);
         this.act(KNEEL);
      }
   }

   /** Blue rings on the core, one within reach of each hunter and one more; fewer the second time. */
   private void rings(GateStage gate) {
      this.safe.clear();
      List<ServerPlayer> all = gate.hunters();
      int many = Math.max(1, all.size() + 1 - this.cuts * Math.max(1, all.size() / 2));
      for (int k = 0; k < many; k++) {
         double x, z;
         if (k < all.size()) {
            double hx = gate.x(all.get(k).getX()), hz = gate.z(all.get(k).getZ()), a = this.random.nextDouble() * Math.PI * 2, r = 4 + this.random.nextDouble() * 3;
            x = hx + Math.cos(a) * r;
            z = hz + Math.sin(a) * r;
         } else {
            double a = this.random.nextDouble() * Math.PI * 2, r = 6 + this.random.nextDouble() * 4;
            x = Math.cos(a) * r;
            z = Math.sin(a) * r;
         }
         double r = Math.hypot(x, z);
         if (r > 10.5) {
            x *= 10.5 / r;
            z *= 10.5 / r;
         } else if (r < 4) {
            // not on top of him
            double f = r < .1 ? 0 : 4 / r;
            x = f == 0 ? 4 : x * f;
            z = f == 0 ? 0 : z * f;
         }
         this.safe.add(gate.world(x, 0, z));
         gate.prop("safe", x, 0, z, 0, 0).passing(LANDS - SNIP + 6);
      }
   }

   // ---------------------------------------------------------------- the turn to a phase

   @Override
   protected void turning(ServerLevel level, int phase) {
      GateStage gate = this.gate();
      if (gate == null) {
         return;
      }
      GateA4Works works = GateA4Works.of(gate);
      this.flag(AWAY, false);
      this.flag(STUCK, false);
      this.soft = 1;
      if (this.age <= 1) {
         Holds.drop(this);
         this.clearFloor();
         this.safe.clear();
         this.cycle = 0;
         this.sound(SoundEvents.BREEZE_INHALE, 3, .5F);
         if (Math.hypot(this.x(), this.z()) > 26) {
            gate.move(this, 0, 0, -6);
         }
      }
      this.glide(0, -7, .3);
      if (this.age >= GateA4Air.GATHER && this.age <= GateA4Air.SHUT) {
         for (ServerPlayer one : gate.everyone()) {
            double r = Math.hypot(gate.x(one.getX()), gate.z(one.getZ()));
            if (r > 30) {
               continue;
            }
            if (this.age == GateA4Air.SHUT && r > 7) {
               GateA4Works.carry(gate, one, 5);
            } else if (this.age % 7 == 1 && r > 8) {
               GateA4Works.gust(gate, one, 4.5);
            }
         }
      }
      if (this.age == GateA4Air.SHUT + 2) {
         int f = GateA4Pieces.FLAT, r = GateA4Pieces.RAISED, s = GateA4Pieces.SHARD;
         if (phase == 2) {
            works.swap(gate, r, f, r, f, r, f);
         } else {
            works.swap(gate, s, s, -1, s, s, -1);
         }
      }
      if (this.age == GateA4Air.SWAP) {
         this.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, 2, .5F);
      }
      // nobody walks off into the white while the floor is changed
      if (this.age > GateA4Air.SHUT && this.age < GateA4Air.OPEN && this.age % 5 == 0) {
         for (ServerPlayer one : gate.everyone()) {
            double r = Math.hypot(gate.x(one.getX()), gate.z(one.getZ()));
            if (r > 11.5 && r < 30) {
               GateA4Works.gust(gate, one, 6);
            }
         }
      }
   }

   // ---------------------------------------------------------------- a hunt: a drawing on the wind

   private void foldAway(ServerLevel level, GateStage gate) {
      this.still();
      if (this.age == 2) {
         this.sound(SoundEvents.BOOK_PAGE_TURN, 2.4F, .5F);
      }
      if (this.age == 30) {
         this.flag(AWAY, true);
         this.awayUntil = this.tickCount + 360 + this.random.nextInt(120);
         this.visit = 0;
         this.clearFloor();
         gate.move(this, 0, 24, 0);
         this.setDeltaMovement(Vec3.ZERO);
         this.done(0);
      }
   }

   private void waits(ServerLevel level, GateStage gate) {
      this.setDeltaMovement(Vec3.ZERO);
      this.gap = 0;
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
         double far = this.tickCount - this.awayUntil < 200 ? 6.5 : 4 + this.random.nextDouble() * 14;
         double a = this.random.nextDouble() * Math.PI * 2, x = hunter.getX() + Math.cos(a) * far, z = hunter.getZ() + Math.sin(a) * far, y = GateA4Creature.ground(level, x, hunter.getY(), z, 2);
         if (Double.isNaN(y) || Math.abs(y - hunter.getY()) > 2.2) {
            continue;
         }
         boolean room = true;
         for (int i = 0; i < 4 && room; i++) {
            double gy = GateA4Creature.ground(level, x + Math.cos(i * Math.PI / 2) * 1.6, y, z + Math.sin(i * Math.PI / 2) * 1.6, 2);
            room = !Double.isNaN(gy) && Math.abs(gy - y) < 1.2;
         }
         if (!room) {
            continue;
         }
         gate.move(this, gate.x(x), gate.y(y), gate.z(z));
         this.setYRot((float)Math.toDegrees(Math.atan2(hunter.getZ() - z, hunter.getX() - x)) - 90);
         this.yBodyRot = this.yHeadRot = this.getYRot();
         this.flag(AWAY, false);
         this.prey(hunter);
         this.visit = 1;
         this.visitHealth = this.getHealth();
         this.act(DRAWN);
         this.sound(SoundEvents.CALCITE_PLACE, 2, 1.5F);
         this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, .6F);
         return;
      }
   }

   /** A hunt begins on the Drawing Floor, and there he folds himself up at once. */
   void setOut() {
      this.visit = 420;
      this.visitHealth = this.getHealth();
   }
}
