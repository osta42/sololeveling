package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The people of the Kiln Village (docs/gates/d1-kiln-village.md, section 6): neighbours, crocks, the Water Carrier and the Likeness. */
public abstract class GateD1Folk extends FloorMob implements GateD1Clay.Of {
   /** Stands open; is being baked and cannot help it. */
   public static final int OPEN = 40, SET = 41;
   /** The art's flags: comes up out of the ground as it wakes; is a puddle now. */
   public static final int RISES = 2, PUDDLE = 3;
   final GateD1Clay clay;
   private int open;
   protected boolean parried;
   protected double nervous;

   GateD1Folk(EntityType<? extends GateD1Folk> type, Level level, double full, double pace) {
      super(type, level);
      this.clay = new GateD1Clay(this, full, 0.55F, 2.2F, 0.06F, pace);
   }

   GateD1Folk(EntityType<? extends GateD1Folk> type, Level level, BossEvent.BossBarColor bar, double full, double pace) {
      super(type, level, bar);
      this.clay = new GateD1Clay(this, full, 0.65F, 1.7F, 0.03F, pace);
   }

   abstract String body();

   @Override
   public String shape() {
      return this.body() + this.clay.suffix();
   }

   @Override
   public GateD1Clay clay() {
      return this.clay;
   }

   protected GateD1Fight village() {
      return this.stage instanceof GateStage gate ? GateD1Fight.of(gate) : null;
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            GateD1Folk.this.yBodyRot = GateD1Folk.this.getYRot();
            GateD1Folk.this.yHeadRot = GateD1Folk.this.getYRot();
         }
      };
   }

   /** They wake as hunters come near, but never more together than one hunter can watch. */
   @Override
   protected double senses() {
      if (!(this.stage instanceof GateStage gate)) {
         return 12.0;
      }
      return gate.awake() + gate.group(this.group()).size() > gate.most() ? 0.0 : 12.5;
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.MUD_BREAK, 1.0F, 0.6F);
      if (this.stage != null && this.group() != 0) {
         // whoever stood beside it gets up with it
         this.stage.after(4 + this.random.nextInt(10), () -> this.stage.wake(this.group()));
      }
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.isAlive() && !this.asleep()) {
         this.clay.tick(level, this.village(), 1.0, 1.0F);
      }
   }

   @Override
   public void baked(ServerLevel level) {
      Holds.drop(this);
      this.clearFloor();
      this.flag(PUDDLE, false);
      this.act(SET);
   }

   @Override
   public void breath(ServerLevel level) {
      if (this.asleep()) {
         this.rouse();
      }
      this.clay.warm(level, 1000);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && !this.asleep()) {
         amount = this.clay.takes(source, amount);
      }
      return super.hurt(source, amount);
   }

   @Override
   public void die(DamageSource source) {
      Holds.drop(this);
      super.die(source);
      if (this.level() instanceof ServerLevel level) {
         this.clay.broken(level, this.village());
      }
   }

   /** What is baked is gone at once; what is wet sinks down. */
   @Override
   protected int dying() {
      return this.clay.fired() ? 12 : 26;
   }

   @Override
   protected void tickDeath() {
      this.deathTime++;
      if (this.level() instanceof ServerLevel level) {
         if (!this.clay.fired() && this.deathTime % 6 == 0) {
            GateD1Clay.bits(level, this, Blocks.CLAY, 5);
         }
         if (this.deathTime >= this.dying()) {
            this.remove(RemovalReason.KILLED);
         }
      }
   }

   @Override
   protected void parried(ServerPlayer player) {
      super.parried(player);
      this.parried = true;
   }

   protected void opened(int ticks) {
      this.parried = false;
      this.open = ticks;
      this.act(OPEN);
   }

   /** The states every one of them has: true while one of them goes on. */
   protected boolean common(int act) {
      if (act == OPEN) {
         this.getNavigation().stop();
         if (this.age >= this.open) {
            this.done(10);
         }
         return true;
      }
      if (act == SET) {
         this.getNavigation().stop();
         if (this.age >= 18) {
            this.done(6);
         }
         return true;
      }
      return false;
   }

   protected void turn(ServerPlayer hunter, float speed) {
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), speed);
      }
   }

   protected void warn(ServerLevel level) {
      Vec3 at = this.ahead(0.5);
      Fx.shards(level, at.x, at.y + this.getBbHeight() * 0.7, at.z, 5, 0.12, 0.12, GateD1Clay.BLUE);
      this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 0.8F, 1.7F);
   }

   /** It is one of the few whose turn it is. */
   protected boolean may() {
      GateD1Fight f = this.village();
      return f == null || f.turn(this);
   }

   /** Not its turn: it walks round the hunter, out of reach, facing them. */
   protected void prowl(ServerPlayer hunter, double at) {
      double d = flat(this.getX(), this.getZ(), hunter);
      if (d > at + 1.6) {
         this.stalk(hunter, at, 1.0);
         return;
      }
      if (this.tickCount % 14 == 0) {
         double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()) + ((this.getId() & 1) * 2 - 1) * 0.5;
         this.getNavigation().moveTo(hunter.getX() + Math.cos(a) * at, this.getY(), hunter.getZ() + Math.sin(a) * at, 0.8);
      }
      if (this.getNavigation().isDone()) {
         this.turn(hunter, 14.0F);
      }
   }

   // ---------------------------------------------------------------- the neighbour

   public static final class Neighbour extends GateD1Folk {
      public static final int SLAP = FIRST, CLING = 11, SINK = 12, CUT = 13, RUSH = 14, RISE = 15;
      private final Set<UUID> struck = new HashSet<>();
      private int sinks, clings;

      Neighbour(EntityType<? extends Neighbour> type, Level level) {
         super(type, level, 60, 0.3);
      }

      @Override
      String body() {
         return "neighbour";
      }

      @Override
      protected int waking() {
         return this.flag(RISES) ? 26 : 20;
      }

      /** Whatever takes it out of the ground early, a stagger too, it is a neighbour again and no puddle. */
      @Override
      protected void act(int act) {
         if (act != SINK && act != RISE && this.flag(PUDDLE)) {
            this.flag(PUDDLE, false);
         }
         super.act(act);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean fired = this.clay.fired(), ready = this.gap <= 0 && this.may();
         if (!ready) {
            if (this.gap > 0 && distance < 3.4) {
               this.turn(hunter, 12.0F);
               this.getNavigation().stop();
            } else {
               this.prowl(hunter, 4.6);
            }
            return;
         }
         if (fired) {
            this.stalk(hunter, 2.0, 1.0);
            if (distance < 2.7) {
               this.act(CUT);
            } else if (distance > 3.6 && distance < 6.6 && this.hasLineOfSight(hunter) && this.random.nextInt(12) == 0) {
               this.act(RUSH);
            }
            return;
         }
         this.stalk(hunter, 2.4, 1.0);
         GateD1Fight f = this.village();
         if (distance < 2.6 && this.tickCount > this.clings && Holds.can(hunter) && this.random.nextInt(3) == 0) {
            this.clings = this.tickCount + 200;
            this.act(CLING);
         } else if (distance < 3.2) {
            this.act(SLAP);
         } else if (distance > 5.0 && distance < 13.0 && this.tickCount > this.sinks && this.clay.heat < 5 && (f == null || !f.hot(this)) && this.random.nextInt(20) == 0) {
            this.sinks = this.tickCount + 220;
            this.act(SINK);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.common(act)) {
            return;
         }
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case SLAP -> {
               if (this.age < 11) {
                  this.turn(hunter, 9.0F);
               }
               if (this.age == 1) {
                  this.warn(level);
                  this.sound(SoundEvents.HONEY_BLOCK_SLIDE, 0.9F, 0.7F);
               }
               if (this.age == 14) {
                  this.parried = false;
                  int hit = GateD1Clay.strike(this, 3.8, 80, 0.9F, p -> GateD1Clay.push(this, p, 0.9F));
                  this.sound(hit > 0 ? SoundEvents.SLIME_BLOCK_BREAK : SoundEvents.MUD_HIT, 1.2F, 0.7F);
                  if (this.parried) {
                     this.opened(28);
                     return;
                  }
               }
               if (this.age >= 30) {
                  this.done(16);
               }
            }
            case CLING -> this.cling(level, hunter);
            case SINK -> this.sink(level, hunter);
            case RISE -> {
               if (this.age % 3 == 1) {
                  circle(level, this.getX(), this.getY() + 0.15, this.getZ(), 1.5, GateD1Clay.BLUE, 12);
               }
               this.turn(hunter, 20.0F);
               if (this.age >= 14) {
                  this.flag(PUDDLE, false);
                  this.act(SLAP);
               }
            }
            case CUT -> {
               if (this.age < 9 || this.age > 13 && this.age < 19) {
                  this.turn(hunter, 10.0F);
               }
               if (this.age == 1) {
                  this.warn(level);
                  this.sound(SoundEvents.DECORATED_POT_HIT, 1.2F, 1.5F);
               }
               if (this.age == 12 || this.age == 22) {
                  boolean second = this.age == 22;
                  this.parried = false;
                  this.lunge(0.28, 0);
                  int hit = GateD1Clay.strike(this, 3.0, 95, second ? 0.7F : 0.5F, p -> {
                     GateD1Clay.push(this, p, 0.5F);
                     if (second) {
                        Wounds.add(p, Wounds.Kind.BLEED, this, 1);
                     }
                  });
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.9F, hit > 0 ? 1.0F : 1.4F);
                  if (this.parried) {
                     this.opened(32);
                     return;
                  }
               }
               if (this.age >= 36) {
                  this.done(14);
               }
            }
            case RUSH -> this.rush(level, hunter);
            default -> this.done(10);
         }
      }

      private void cling(ServerLevel level, ServerPlayer hunter) {
         if (this.age < 15) {
            this.turn(hunter, 8.0F);
         }
         if (this.age == 1) {
            this.warn(level);
            this.sound(SoundEvents.DROWNED_AMBIENT_WATER, 1.0F, 0.5F);
         }
         if (this.age == 18) {
            this.parried = false;
            this.lunge(0.3, 0);
            ServerPlayer[] got = new ServerPlayer[1];
            GateD1Clay.strike(this, 2.8, 90, 0.5F, p -> got[0] = got[0] == null ? p : got[0]);
            if (this.parried) {
               this.opened(34);
               return;
            }
            if (got[0] != null && Holds.seize(this, got[0], 28, 0.95, 0.05, p -> Fight.throwBack(p, this.getX(), this.getZ(), 4.0, 0.36))) {
               this.sound(SoundEvents.SLIME_BLOCK_PLACE, 1.4F, 0.5F);
            }
         }
         if (this.age > 18 && Holds.of(this) != null && this.age % 5 == 0) {
            GateD1Clay.bits(level, this, Blocks.CLAY, 4);
         }
         if (this.age > 20 && Holds.of(this) == null) {
            this.opened(20);
         }
      }

      private void sink(ServerLevel level, ServerPlayer hunter) {
         if (this.age == 1) {
            this.sound(SoundEvents.HONEY_BLOCK_SLIDE, 1.4F, 0.5F);
         }
         if (this.age == 14) {
            this.flag(PUDDLE, true);
         }
         if (hunter == null) {
            this.act(RISE);
            return;
         }
         if (this.age > 14) {
            double a = Math.toRadians(hunter.getYRot()), x = hunter.getX() + Math.sin(a) * 2.2, z = hunter.getZ() - Math.cos(a) * 2.2;
            if (this.age % 5 == 0) {
               this.getNavigation().moveTo(x, hunter.getY(), z, 2.4);
            }
            if (this.age % 2 == 0) {
               level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MUD.defaultBlockState()), this.getX(), this.getY() + 0.1, this.getZ(), 5, 0.4, 0.05, 0.4, 0.02);
            }
            GateD1Fight f = this.village();
            if (Math.hypot(this.getX() - x, this.getZ() - z) < 1.1 || this.age > 44 || f != null && f.hot(this)) {
               this.act(RISE);
               this.sound(SoundEvents.MUD_BREAK, 1.4F, 0.6F);
            }
         }
      }

      private void rush(ServerLevel level, ServerPlayer hunter) {
         if (this.age < 11) {
            this.turn(hunter, 9.0F);
         }
         if (this.age < 14) {
            if (this.age % 4 == 1) {
               GateD1Clay.lane(level, this.position(), this.getYRot(), 6.5, 0.7);
            }
            if (this.age == 1) {
               this.warn(level);
               this.struck.clear();
            }
            return;
         }
         if (this.age <= 23) {
            this.parried = false;
            this.lunge(0.68, -0.05);
            for (ServerPlayer p : this.hunters(2.2)) {
               if (flat(this.getX(), this.getZ(), p) < 1.35 && this.struck.add(p.getUUID()) && Fight.hurt(p, this.damageSources().mobAttack(this), this.power(0.9F))) {
                  GateD1Clay.push(this, p, 0.9F);
               }
            }
            if (this.age % 2 == 0) {
               this.sound(SoundEvents.DECORATED_POT_STEP, 1.2F, 1.0F);
            }
            if (this.parried) {
               this.setDeltaMovement(Vec3.ZERO);
               this.opened(36);
            }
            return;
         }
         if (this.age >= 42) {
            this.done(20);
         }
      }
   }

   // ---------------------------------------------------------------- the crock

   public static final class Crock extends GateD1Folk {
      public static final int SLIP = FIRST, COALS = 11, ROLL = 12;
      private final Set<UUID> struck = new HashSet<>();
      private int rolls = 80;
      private Vec3 aim = Vec3.ZERO;

      Crock(EntityType<? extends Crock> type, Level level) {
         super(type, level, 80, 0.25);
      }

      @Override
      String body() {
         return "crock";
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (distance < 5.0 && this.tickCount % 10 == 0) {
            Vec3 away = this.position().subtract(hunter.position()).multiply(1, 0, 1).normalize().scale(5).add(this.position());
            this.getNavigation().moveTo(away.x, away.y, away.z, 1.15);
         } else if (distance > 10.0 || !this.hasLineOfSight(hunter)) {
            this.stalk(hunter, 6.0, 1.0);
         } else if (distance >= 5.0) {
            this.getNavigation().stop();
            this.turn(hunter, 10.0F);
         }
         if (this.gap > 0 || !this.may() || !this.hasLineOfSight(hunter)) {
            return;
         }
         if (distance < 12.0 && this.tickCount > this.rolls && this.random.nextInt(10) == 0) {
            this.rolls = this.tickCount + 220;
            this.act(ROLL);
         } else if (distance > 2.5 && distance < 14.0) {
            this.act(this.clay.fired() ? COALS : SLIP);
         } else if (distance <= 2.5 && this.tickCount > this.rolls - 120) {
            this.rolls = this.tickCount + 220;
            this.act(ROLL);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.common(act)) {
            return;
         }
         ServerPlayer hunter = this.nearest();
         if (act == ROLL) {
            this.roll(level, hunter);
            return;
         }
         if (this.age < 14) {
            this.turn(hunter, 12.0F);
         }
         if (this.age == 1) {
            this.warn(level);
            this.sound(act == SLIP ? SoundEvents.SLIME_BLOCK_STEP : SoundEvents.BLAZE_AMBIENT, 1.0F, 0.6F);
         }
         if (this.age == 6 && hunter != null) {
            this.aim = hunter.position();
            for (int i = act == SLIP ? 0 : -1; i <= (act == SLIP ? 0 : 1); i++) {
               Vec3 at = this.spot(i);
               this.markExactly(at.x, at.y, at.z, act == SLIP ? 2.4 : 1.7, 10 + this.flies(at), 0, GateD1Clay.BLUE, null);
            }
         }
         if (this.age == 16) {
            Vec3 from = this.ahead(0.3).add(0, 1.7, 0);
            if (act == SLIP) {
               this.sound(SoundEvents.SLIME_BLOCK_FALL, 1.4F, 0.5F);
               Hurled lump = Fight.hurl(this, from, this.spot(0), Blocks.CLAY.defaultBlockState(), 0.9F, this.power(0.8F), 1.8);
               lump.landed = at -> {
                  for (ServerPlayer p : java.util.List.copyOf(level.players())) {
                     if (Fight.fair(p) && p.position().distanceTo(at) < 2.6) {
                        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
                     }
                  }
                  level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CLAY.defaultBlockState()), at.x, at.y + 0.2, at.z, 24, 1.0, 0.1, 1.0, 0.1);
               };
            } else {
               this.sound(SoundEvents.BLAZE_SHOOT, 0.9F, 0.7F);
               for (int i = -1; i <= 1; i++) {
                  Fight.hurl(this, from, this.spot(i), Blocks.SHROOMLIGHT.defaultBlockState(), 0.4F, this.power(0.45F), 1.3, Wounds.Kind.BURN);
               }
            }
         }
         if (this.age >= 34) {
            this.done(36);
         }
      }

      private int flies(Vec3 at) {
         return (int)Math.ceil(Math.max(6.0, at.subtract(this.position()).horizontalDistance() / 1.1));
      }

      /** Where a throw goes: at the hunter, or so many steps beside them. */
      private Vec3 spot(int side) {
         Vec3 way = this.aim.subtract(this.position()).multiply(1, 0, 1).normalize();
         return this.aim.add(-way.z * side * 2.5, 0, way.x * side * 2.5);
      }

      private void roll(ServerLevel level, ServerPlayer hunter) {
         if (this.age < 15) {
            this.turn(hunter, 8.0F);
         }
         if (this.age < 20) {
            if (this.age == 1) {
               this.warn(level);
               this.struck.clear();
            }
            if (this.age % 4 == 1) {
               GateD1Clay.lane(level, this.position(), this.getYRot(), 13, 0.9);
               this.sound(SoundEvents.GRINDSTONE_USE, 0.6F, 0.8F + this.age * 0.04F);
            }
            return;
         }
         Vec3 to = this.ahead(1.0).subtract(this.position());
         this.setDeltaMovement(to.x * 0.68, this.onGround() ? -0.05 : -0.4, to.z * 0.68);
         this.hasImpulse = true;
         this.parried = false;
         for (ServerPlayer p : this.hunters(2.6)) {
            if (flat(this.getX(), this.getZ(), p) < 1.6 && this.struck.add(p.getUUID()) && Fight.hurt(p, this.damageSources().mobAttack(this), this.power(1.2F))) {
               GateD1Clay.push(this, p, 1.2F);
            }
         }
         if (this.age % 3 == 0) {
            this.sound(SoundEvents.DECORATED_POT_STEP, 1.4F, 0.6F);
         }
         boolean wall = this.age > 22 && this.horizontalCollision;
         if (wall || this.parried) {
            this.setDeltaMovement(Vec3.ZERO);
            this.sound(SoundEvents.DECORATED_POT_HIT, 2.0F, 0.5F);
            if (this.clay.fired()) {
               // it breaks itself
               this.roomHurt(this.getMaxHealth() * 4);
               return;
            }
            this.opened(40);
         } else if (this.age >= 42) {
            this.setDeltaMovement(Vec3.ZERO);
            this.opened(14);
         }
      }
   }

   // ---------------------------------------------------------------- the Water Carrier

   public static final class Carrier extends GateD1Folk {
      public static final int YOKE = FIRST, SLOSH = 11;
      private int sloshes;

      Carrier(EntityType<? extends Carrier> type, Level level) {
         super(type, level, BossEvent.BossBarColor.BLUE, 100, 0.1);
      }

      @Override
      String body() {
         return "carrier";
      }

      @Override
      protected boolean small() {
         return false;
      }

      private FloorMob thirsty() {
         FloorMob best = null;
         for (FloorMob other : GateD1Clay.near(this, 14)) {
            if (!(other instanceof GateD1Potter) && ((GateD1Clay.Of)other).clay().fired() && (best == null || other.distanceToSqr(this) < best.distanceToSqr(this))) {
               best = other;
            }
         }
         return best;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         FloorMob dry = this.clay.fired() || this.tickCount < this.sloshes ? null : this.thirsty();
         if (dry != null) {
            if (this.distanceTo(dry) > 5.0) {
               if (this.tickCount % 8 == 0) {
                  this.getNavigation().moveTo(dry, 1.25);
               }
            } else if (this.gap <= 0) {
               this.face(dry.getX(), dry.getZ(), 60.0F);
               this.sloshes = this.tickCount + 130;
               this.act(SLOSH);
            }
            return;
         }
         this.stalk(hunter, 2.8, 1.0);
         if (this.gap > 0) {
            return;
         }
         if (distance < 3.8) {
            this.act(YOKE);
         } else if (!this.clay.fired() && distance < 6.5 && this.tickCount > this.sloshes) {
            this.sloshes = this.tickCount + 130;
            this.act(SLOSH);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.common(act)) {
            return;
         }
         if (this.age == 1) {
            this.warn(level);
            this.sound(act == YOKE ? SoundEvents.CHAIN_PLACE : SoundEvents.BUCKET_FILL, 1.4F, 0.6F);
         }
         if (act == YOKE) {
            if (this.age < 18 && this.age % 4 == 1) {
               circle(level, this.getX(), this.getY() + 0.15, this.getZ(), 3.8, GateD1Clay.BLUE, 26);
            }
            if (this.age == 18) {
               this.parried = false;
               GateD1Clay.strike(this, 3.8, 360, 1.0F, p -> GateD1Clay.push(this, p, 1.0F));
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.5F);
               if (this.parried) {
                  this.opened(40);
                  return;
               }
            }
            if (this.age >= 44) {
               this.done(24);
            }
            return;
         }
         if (this.age < 18) {
            if (this.age % 4 == 1) {
               this.fan(level);
            }
            return;
         }
         if (this.age == 18) {
            this.slosh(level);
         }
         if (this.age >= 40) {
            this.done(24);
         }
      }

      private void fan(ServerLevel level) {
         for (int side = -1; side <= 1; side++) {
            double a = Math.toRadians(this.getYRot() + side * 28);
            for (double t = 1; t <= 7; t += 0.7) {
               GateD1Clay.dust(level, new Vec3(this.getX() - Math.sin(a) * t, this.getY() + 0.15, this.getZ() + Math.cos(a) * t), side == 0 ? GateD1Clay.WHITE : GateD1Clay.BLUE, side == 0 ? 0.8F : 1.3F);
            }
         }
      }

      private void slosh(ServerLevel level) {
         this.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.8F, 0.7F);
         this.sound(SoundEvents.BUCKET_EMPTY, 1.8F, 0.6F);
         for (double t = 1; t <= 7; t += 1) {
            Vec3 at = this.ahead(t);
            level.sendParticles(ParticleTypes.SPLASH, at.x, at.y + 0.5, at.z, 26, t * 0.28, 0.3, t * 0.28, 0.2);
            level.sendParticles(ParticleTypes.FALLING_WATER, at.x, at.y + 1.2, at.z, 10, t * 0.28, 0.4, t * 0.28, 0);
         }
         for (ServerPlayer p : this.hunters(8)) {
            if (flat(this.getX(), this.getZ(), p) <= 7.3 && this.off(p) <= 30 && Fight.hurt(p, Fight.area(this), this.power(0.6F))) {
               Fight.throwBack(p, this.getX(), this.getZ(), 5.0, 0.4);
            }
         }
         for (FloorMob other : GateD1Clay.near(this, 8)) {
            double to = Math.toDegrees(Math.atan2(other.getZ() - this.getZ(), other.getX() - this.getX())) - 90;
            if (!(other instanceof GateD1Potter) && other.distanceTo(this) < 7.6 && Math.abs(net.minecraft.util.Mth.wrapDegrees(to - this.getYRot())) < 36) {
               ((GateD1Clay.Of)other).clay().soak(level);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Likeness

   /** A hunter in clay, made for one of them: it fights as they do, and no one else. */
   public static final class Likeness extends GateD1Folk {
      public static final int CUT = FIRST, THREE = 11, DODGE = 12;
      private ServerPlayer of;
      private int dodges;

      Likeness(EntityType<? extends Likeness> type, Level level) {
         super(type, level, 60, 0.15);
      }

      Likeness of(ServerPlayer hunter) {
         this.of = hunter;
         return this;
      }

      @Override
      String body() {
         return "likeness";
      }

      @Override
      protected int waking() {
         return 30;
      }

      @Override
      protected ServerPlayer nearest() {
         return this.of != null && Fight.fair(this.of) && this.of.level() == this.level() && this.of.distanceToSqr(this) < 60 * 60 ? this.of : super.nearest();
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         boolean hurt = super.hurt(source, amount);
         if (hurt && this.isAlive() && this.level() instanceof ServerLevel && source.getEntity() instanceof ServerPlayer && this.tickCount > this.dodges && (this.act() == REST || this.act() == CUT && this.age < 6)) {
            this.dodges = this.tickCount + 90;
            this.act(DODGE);
         }
         return hurt;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.stalk(hunter, 2.2, 1.0);
         if (this.gap <= 0 && distance < 3.0) {
            this.act(this.random.nextInt(5) < 2 ? THREE : CUT);
         } else if (this.gap <= 0 && distance > 3.2 && this.tickCount % 50 < 25 && distance < 7) {
            this.prowl(hunter, 3.6);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.common(act)) {
            return;
         }
         ServerPlayer hunter = this.nearest();
         if (act == DODGE) {
            if (this.age == 1 && hunter != null) {
               this.turn(hunter, 360);
               double a = Math.toRadians(this.getYRot() + (this.random.nextBoolean() ? 125 : -125));
               this.setDeltaMovement(-Math.sin(a) * 0.95, 0.12, Math.cos(a) * 0.95);
               this.hasImpulse = true;
               this.sound(SoundEvents.MUD_FALL, 1.0F, 1.2F);
            }
            if (this.age >= 14) {
               this.done(4);
            }
            return;
         }
         int[] at = act == CUT ? new int[] {12} : new int[] {12, 22, 36};
         float[] power = act == CUT ? new float[] {0.8F} : new float[] {0.5F, 0.5F, 0.8F};
         for (int i = 0; i < at.length; i++) {
            if (this.age == Math.max(1, at[i] - 11)) {
               this.warn(level);
            }
            if (this.age < at[i] - 2 && (i == 0 || this.age > at[i - 1] + 1)) {
               this.turn(hunter, 14.0F);
            }
            if (this.age == at[i]) {
               float share = power[i];
               this.parried = false;
               this.lunge(0.32, 0);
               GateD1Clay.strike(this, 3.2, 100, share, p -> GateD1Clay.push(this, p, share));
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.9F + i * 0.1F);
               if (this.parried) {
                  this.opened(34);
                  return;
               }
            }
         }
         if (this.age >= at[at.length - 1] + 18) {
            this.done(16);
         }
      }
   }
}
