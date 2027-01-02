package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** The gardeners under Orrin: Grafter, Drift Koi, Ewer, and the two elites, Topiary and Espalier. */
public final class GateA2Mobs {
   static DeferredHolder<EntityType<?>, EntityType<Grafter>> GRAFTER;
   static DeferredHolder<EntityType<?>, EntityType<Koi>> KOI;
   static DeferredHolder<EntityType<?>, EntityType<Ewer>> EWER;
   static DeferredHolder<EntityType<?>, EntityType<Topiary>> TOPIARY;
   static DeferredHolder<EntityType<?>, EntityType<Espalier>> ESPALIER;

   private GateA2Mobs() {
   }

   static void register() {
      GRAFTER = FloorMob.type("ga2", "grafter", Grafter::new, 0.8F, 2.2F);
      KOI = FloorMob.type("ga2", "koi", Koi::new, 1.3F, 1.0F);
      EWER = FloorMob.type("ga2", "ewer", Ewer::new, 0.9F, 2.4F);
      TOPIARY = FloorMob.type("ga2", "topiary", Topiary::new, 2.6F, 3.0F);
      ESPALIER = FloorMob.type("ga2", "espalier", Espalier::new, 1.8F, 4.8F);
   }

   static void attributes(EntityAttributeCreationEvent event) {
      event.put(GRAFTER.get(), FloorMob.stats(1.0, 1.0, 0.27).build());
      event.put(KOI.get(), FloorMob.stats(0.6, 0.8, 0.30).build());
      event.put(EWER.get(), FloorMob.stats(1.2, 0.9, 0.22).build());
      event.put(TOPIARY.get(), FloorMob.stats(7.0, 1.4, 0.24).build());
      event.put(ESPALIER.get(), FloorMob.stats(6.0, 1.3, 0.20).build());
   }

   // ---------------------------------------------------------------- what they share

   /** Lanes, edges, and waits for each attack. */
   abstract static class Gardener extends FloorMob {
      private final int[] waits = new int[16];
      /** This blow of its own has just been turned aside. */
      protected boolean turned;
      protected GateA2Run.Drift drift;
      protected int side = 1;

      protected Gardener(EntityType<? extends Gardener> type, Level level) {
         super(type, level);
         this.side = this.getId() % 2 == 0 ? 1 : -1;
      }

      protected Gardener(EntityType<? extends Gardener> type, Level level, BossEvent.BossBarColor bar) {
         super(type, level, bar);
         this.side = this.getId() % 2 == 0 ? 1 : -1;
      }

      protected GateA2Run run() {
         return GateA2.of(this.stage);
      }

      protected boolean ready(int act) {
         return this.tickCount >= this.waits[act - FIRST];
      }

      protected void rest(int act, int ticks) {
         this.waits[act - FIRST] = this.tickCount + ticks;
      }

      @Override
      protected void act(int act) {
         this.turned = false;
         super.act(act);
      }

      @Override
      protected void parried(ServerPlayer player) {
         this.turned = true;
      }

      /** How high the ground is at a place in the world, or -99 over nothing. */
      protected double ground(double x, double z) {
         GateA2Run run = this.run();
         if (run == null) {
            return this.getY();
         }
         double y = run.ground(run.stage.x(x), run.stage.y(this.getY()), run.stage.z(z));
         return y == -99 ? -99 : y + run.stage.middle.getY();
      }

      protected boolean firm(double x, double z) {
         return this.ground(x, z) != -99;
      }

      /** How far it can run along this way: to a wall, or so much before an edge. */
      protected double free(Vec3 way, double most, double before) {
         double d = 0;
         while (d < most + before && this.firm(this.getX() + way.x * (d + 0.5), this.getZ() + way.z * (d + 0.5))) {
            d += 0.5;
         }
         return Math.min(most, d >= most + before ? most : Math.max(0, d - before));
      }

      protected Vec3 look() {
         double a = Math.toRadians(this.getYRot());
         return new Vec3(-Math.sin(a), 0, Math.cos(a));
      }

      /** Two orange lines on the ground: what lies between them is about to be hit. */
      protected void lane(ServerLevel level, Vec3 from, Vec3 way, double length, double half) {
         lane(level, from, way, length, half, this.age);
      }

      static void lane(ServerLevel level, Vec3 from, Vec3 way, double length, double half, int age) {
         if (age % 3 != 0) {
            return;
         }
         DustParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(GateA2.ORANGE).toVector3f(), 1.4F);
         for (ServerPlayer player : java.util.List.copyOf(level.players())) {
            if (player.distanceToSqr(from) > 60 * 60) {
               continue;
            }
            for (double t = 0.6; t < length; t += 0.7) {
               for (int s = -1; s <= 1; s += 2) {
                  level.sendParticles(player, dust, true, from.x + way.x * t - way.z * half * s, from.y + 0.15, from.z + way.z * t + way.x * half * s, 1, 0, 0, 0, 0);
               }
            }
         }
      }

      /** Hunters in a strip on the ground from here along this way. */
      protected List<ServerPlayer> strip(Vec3 from, Vec3 way, double length, double half) {
         List<ServerPlayer> all = new ArrayList<>();
         for (ServerPlayer player : this.hunters(length + 12)) {
            double x = player.getX() - from.x, z = player.getZ() - from.z, along = x * way.x + z * way.z, off = Math.abs(x * way.z - z * way.x);
            if (along > -0.6 && along < length + 0.3 && off < half + 0.3 && Math.abs(player.getY() - from.y) < 4.0) {
               all.add(player);
            }
         }
         return all;
      }

      /** One blow at one hunter: true if it got through. {@link #turned} says whether it was parried. */
      protected boolean blow(ServerPlayer player, float share, double blocks) {
         if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(share))) {
            Fight.throwBack(player, this.getX(), this.getZ(), blocks, 0.36);
            return true;
         }
         return false;
      }

      /** Round the hunter at this distance, always on ground, away from edges; the other way when that ends. */
      protected void circle(ServerPlayer hunter, double radius, double speed) {
         if (this.tickCount % 8 != 0 && !this.getNavigation().isDone()) {
            return;
         }
         double at = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX());
         for (int i = 0; i < 4; i++) {
            double a = at + this.side * (i < 2 ? 0.7 : 0.15), r = i < 2 ? radius : radius * 0.7, x = hunter.getX() + Math.cos(a) * r, z = hunter.getZ() + Math.sin(a) * r, y = this.ground(x, z);
            if (y != -99 && this.firm(x + Math.cos(a) * 1.8, z + Math.sin(a) * 1.8) && this.getNavigation().moveTo(x, y, z, speed)) {
               return;
            }
            this.side = -this.side;
         }
         this.stalk(hunter, radius, speed);
      }

      /** Away from the hunter while there is ground. */
      protected void back(ServerPlayer hunter, double speed) {
         if (this.tickCount % 6 != 0 && !this.getNavigation().isDone()) {
            return;
         }
         double at = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX());
         for (double turn : new double[] {0, 0.6, -0.6, 1.2, -1.2}) {
            double x = this.getX() + Math.cos(at + turn) * 5, z = this.getZ() + Math.sin(at + turn) * 5, y = this.ground(x, z);
            if (y != -99 && this.getNavigation().moveTo(x, y, z, speed)) {
               return;
            }
         }
      }

      protected boolean held() {
         return this.drift != null && (this.drift.state != GateA2Run.Drift.SINKS || this.run() == null);
      }

      protected Vec3 place(GateA2Run.Drift drift) {
         return this.run().stage.world(drift.x, drift.y, drift.z);
      }

      protected double far(Vec3 at) {
         return Math.hypot(at.x - this.getX(), at.z - this.getZ());
      }
   }

   // ---------------------------------------------------------------- the Grafter

   public static final class Grafter extends Gardener implements GateA2Run.Keeper {
      static final int HOOK = FIRST, TWO = FIRST + 1, STAKE = FIRST + 2, KEEP = FIRST + 3, SLIPPED = FIRST + 4;
      private boolean second, again;

      public Grafter(EntityType<? extends Grafter> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "grafter";
      }

      /** Flag 0: it is the second of a pair, twelve ticks behind. */
      public boolean later() {
         return this.flag(0);
      }

      @Override
      public void called(GateA2Run.Drift drift) {
         this.drift = drift;
         int act = this.act();
         // a blow that is past its warning is not taken back
         if (act == HOOK && this.age < 10 || act == STAKE && this.age < 18 || act == TWO) {
            this.done(10);
         }
      }

      @Override
      public boolean holds(GateA2Run.Drift drift) {
         return this.act() == KEEP && this.drift == drift && this.far(this.place(drift)) < 2.6;
      }

      private boolean busy(ServerPlayer hunter) {
         // one pair at a time
         GateA2Run run = this.run();
         if (run == null) {
            return false;
         }
         int striking = 0;
         for (FloorMob mob : run.mobs) {
            if (mob != this && mob instanceof Grafter other && other.isAlive() && (other.act() == HOOK || other.act() == TWO) && other.distanceToSqr(hunter) < 100) {
               striking++;
            }
         }
         return striking >= 1;
      }

      private Grafter mate(ServerPlayer hunter) {
         GateA2Run run = this.run();
         if (run != null) {
            for (FloorMob mob : run.mobs) {
               if (mob != this && mob instanceof Grafter other && other.isAlive() && other.act() == REST && other.drift == null && other.distanceToSqr(hunter) < 49 && other.ready(TWO)) {
                  return other;
               }
            }
         }
         return null;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.held()) {
            this.drift = null;
         }
         if (this.drift != null) {
            Vec3 at = this.place(this.drift);
            if (this.far(at) < 1.5) {
               this.act(KEEP);
            } else if (this.tickCount % 4 == 0 || this.getNavigation().isDone()) {
               this.getNavigation().moveTo(at.x, at.y, at.z, 1.9);
            }
            return;
         }
         boolean busy = this.busy(hunter);
         if (this.gap > 0 || busy) {
            this.circle(hunter, this.gap > 20 ? 6.0 : 5.0, 1.0);
            return;
         }
         if (distance > 7 && distance < 18 && this.ready(STAKE) && this.hasLineOfSight(hunter)) {
            this.act(STAKE);
            return;
         }
         Grafter mate = distance < 6.5 && this.ready(TWO) ? this.mate(hunter) : null;
         if (mate != null) {
            this.start(false);
            mate.prey(hunter);
            mate.start(true);
         } else {
            this.stalk(hunter, 2.1, 1.15);
            if (distance < 2.7) {
               this.act(HOOK);
            }
         }
      }

      private void start(boolean second) {
         this.second = second;
         this.flag(0, second);
         this.act(TWO);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case HOOK -> {
               if (this.age < 10 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 12);
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.CHERRY_WOOD_STEP, 1.2F, 0.7F);
               } else if (this.age == 5) {
                  this.sound(SoundEvents.SHEEP_SHEAR, 1.0F, 1.3F);
                  Vec3 at = this.ahead(-0.3);
                  Fx.shards(level, at.x, this.getY() + 2.4, at.z, 4, 0.1, 0.05, 0xFFFFFF);
               } else if (this.age == 14) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, 1.2F);
                  this.swing(2.8, 100, 0.8F);
                  if (this.turned) {
                     this.act(SLIPPED);
                     return;
                  }
               }
               if (this.age >= 30) {
                  this.done(40);
               }
            }
            case TWO -> {
               int late = this.second ? 12 : 0, strike = 16 + late;
               if (this.age < strike - 3 && hunter != null) {
                  // they close in from two sides while the blades click
                  this.face(hunter.getX(), hunter.getZ(), 14);
                  if (flat(this.getX(), this.getZ(), hunter) > 2.4 && this.firm(this.ahead(0.8).x, this.ahead(0.8).z)) {
                     this.lunge(0.2, this.getDeltaMovement().y);
                  }
               }
               if (this.age == 2 || this.age == 7) {
                  this.sound(SoundEvents.SHEEP_SHEAR, 1.0F, this.second ? 1.1F : 1.4F);
               }
               if (this.age == strike) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, this.second ? 1.0F : 1.3F);
                  for (ServerPlayer player : this.hunters(7)) {
                     if (flat(this.getX(), this.getZ(), player) <= 3.4 && this.off(player) <= 40 && Math.abs(player.getY() - this.getY()) < 4 && this.blow(player, this.second ? 0.6F : 0.5F, this.second ? 2 : 0.6)
                        && this.second) {
                        Wounds.add(player, Wounds.Kind.BLEED, this, 1);
                     }
                  }
                  if (this.turned) {
                     this.act(SLIPPED);
                     return;
                  }
               }
               if (this.age >= strike + 16) {
                  this.rest(TWO, 90);
                  this.done(40);
               }
            }
            case STAKE -> {
               if (hunter == null) {
                  this.done(20);
                  return;
               }
               if (this.age < 18) {
                  this.face(hunter.getX(), hunter.getZ(), 12);
               }
               if (this.age == 7) {
                  this.sound(SoundEvents.CHERRY_WOOD_BREAK, 1.2F, 1.2F);
               } else if (this.age == 8) {
                  this.mark(hunter.getX(), hunter.getY(), hunter.getZ(), 1.2, 26, 0, GateA2.ORANGE, null);
                  this.aim = hunter.position();
               } else if (this.age == 23 && this.aim != null) {
                  this.sound(SoundEvents.TRIDENT_THROW.value(), 0.9F, 1.3F);
                  Fight.hurl(this, this.getEyePosition().add(this.look().scale(0.7)), this.aim, Blocks.STRIPPED_CHERRY_LOG.defaultBlockState(), 0.5F, this.power(0.7F), 1.2);
               }
               if (this.age >= 36) {
                  this.rest(STAKE, 120);
                  this.done(40);
               }
            }
            case KEEP -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.CHERRY_WOOD_STEP, 1.0F, 0.6F);
               }
               if (this.age >= 52) {
                  this.drift = null;
                  this.done(16);
               }
            }
            case SLIPPED -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.CHERRY_WOOD_BREAK, 1.4F, 0.7F);
               }
               if (this.age >= 45) {
                  this.done(10);
               }
            }
            default -> this.done(10);
         }
      }

      private Vec3 aim;

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.stage instanceof GateStage gate && gate.clear == GateRoll.Clear.HOLD && this.act() == REST && this.tickCount % 30 == 0) {
            BlockPos a = gate.gate.anchor(gate.arrangement);
            Vec3 at = gate.world(a.getX(), a.getY(), a.getZ());
            if (this.distanceToSqr(at) < 9) {
               // it only clips; it does not defend itself
               this.face(at.x, at.z, 180);
               this.sound(SoundEvents.SHEEP_SHEAR, 1.0F, 1.2F);
               Fx.shards(level, at.x, at.y + 1.3, at.z, 4, 0.3, 0.02, 0x5C9044);
            }
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         return super.hurt(source, this.act() == KEEP || this.act() == SLIPPED ? amount * 1.25F : amount);
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         GateA2Run run = this.run();
         if (run == null || this.again || this.stage.won || !(this.level() instanceof ServerLevel)) {
            return;
         }
         double y = this.ground(this.getX(), this.getZ());
         if (y == -99) {
            return;
         }
         // a green shoot stays where it stood; whoever strikes it down in time need not meet this one twice
         FloorProp shoot = run.stage.prop("shoot", this.stage.x(this.getX()), y - this.stage.middle.getY(), this.stage.z(this.getZ()), this.getYRot(), this.group(), 1.0F, 1.0F, (prop, hunter) -> {
            prop.discard();
            Fx.shards((ServerLevel)prop.level(), prop.getX(), prop.getY() + 0.5, prop.getZ(), 8, 0.2, 0.1, 0x5C9044);
            prop.level().playSound(null, prop.blockPosition(), SoundEvents.CHERRY_SAPLING_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, 1.2F);
            if (run.stage.twist == GateRoll.Twist.NO_NATURAL_HEALING) {
               hunter.setHealth(Math.min(hunter.getMaxHealth(), hunter.getHealth() + hunter.getMaxHealth() * 0.03F));
            }
         });
         shoot.passing(160);
         run.shoots.add(shoot);
      }

      /** Come back from its shoot, watered: only once. */
      void again() {
         this.again = true;
         this.setHealth(this.getMaxHealth() * 0.5F);
      }
   }

   // ---------------------------------------------------------------- the Drift Koi

   public static final class Koi extends Gardener {
      static final int RAKE = FIRST, SCHOOL = FIRST + 1, FLOP = FIRST + 2, TIRED = FIRST + 3, FALLS = FIRST + 4;
      private double turn;
      private Vec3 from, way;
      private double length;
      private final Set<ServerPlayer> hit = new HashSet<>();

      public Koi(EntityType<? extends Koi> type, Level level) {
         super(type, level);
         this.turn = this.side * 1.57;
         this.setNoGravity(true);
      }

      @Override
      public String shape() {
         return "koi";
      }

      @Override
      protected BodyRotationControl createBodyControl() {
         return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
               Koi.this.yBodyRot = Koi.this.getYRot();
               Koi.this.yHeadRot = Koi.this.getYRot();
            }
         };
      }

      @Override
      public boolean causeFallDamage(float distance, float share, DamageSource source) {
         return false;
      }

      private void glide(Vec3 to, double speed) {
         glide(this, to, speed);
      }

      static void glide(FloorMob mob, Vec3 to, double speed) {
         Vec3 d = to.subtract(mob.position());
         double len = d.length();
         Vec3 want = len < 0.05 ? Vec3.ZERO : d.scale(Math.min(speed, len * 0.3) / len);
         if (mob.horizontalCollision) {
            want = new Vec3(want.x * 0.4, 0.28, want.z * 0.4);
         }
         mob.setNoGravity(true);
         mob.setDeltaMovement(mob.getDeltaMovement().scale(0.7).add(want.scale(0.3)));
         mob.hasImpulse = true;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         boolean flop = this.act() == FLOP;
         if (this.isNoGravity() == flop) {
            this.setNoGravity(!flop);
         }
         if (this.act() == SLEEP || this.act() == WAKE) {
            this.setDeltaMovement(Vec3.ZERO);
         }
         if (this.act() == REST && this.stage instanceof GateStage gate && gate.clear == GateRoll.Clear.HOLD) {
            // it has nothing to do with the sapling: it keeps to the hunters
            ServerPlayer hunter = this.nearest();
            if (hunter != null && this.distanceToSqr(hunter) >= 100) {
               this.getNavigation().stop();
               this.swim(hunter, 0.45);
            }
         }
      }

      private void swim(ServerPlayer hunter, double speed) {
         this.turn += this.side * 0.035;
         double a = this.turn + this.side * 0.5, r = 5.5, up = 3.6 + Math.sin(this.tickCount * 0.04 + this.getId()) * 0.7;
         Vec3 to = new Vec3(hunter.getX() + Math.cos(a) * r, hunter.getY() + up, hunter.getZ() + Math.sin(a) * r);
         Vec3 before = this.position();
         this.glide(to, speed);
         Vec3 go = this.getDeltaMovement();
         if (go.horizontalDistanceSqr() > 0.002) {
            this.face(before.x + go.x * 20, before.z + go.z * 20, 12);
         }
      }

      private Koi mate(ServerPlayer hunter) {
         GateA2Run run = this.run();
         if (run != null) {
            for (FloorMob mob : run.mobs) {
               if (mob != this && mob instanceof Koi other && other.isAlive() && other.act() == REST && other.distanceToSqr(hunter) < 144) {
                  return other;
               }
            }
         }
         return null;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.swim(hunter, distance > 12 ? 0.55 : 0.34);
         if (this.tickCount % 50 == 0) {
            this.sound(SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, 0.25F, 1.2F);
         }
         if (this.gap > 0 || distance > 11 || !this.hasLineOfSight(hunter)) {
            return;
         }
         Koi mate = this.ready(SCHOOL) ? this.mate(hunter) : null;
         if (mate != null && mate.ready(SCHOOL)) {
            this.leads = true;
            mate.leads = false;
            mate.prey(hunter);
            mate.turn = this.turn + Math.PI;
            mate.side = this.side;
            this.act(SCHOOL);
            mate.act(SCHOOL);
         } else if (distance > 3) {
            this.act(RAKE);
         }
      }

      private boolean leads;
      private Vec3 ring;

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case RAKE -> {
               if (hunter == null) {
                  this.done(20);
                  return;
               }
               if (this.age <= 12) {
                  // down to where hunters are, bent like a bow
                  this.glide(new Vec3(this.getX(), hunter.getY() + 0.9, this.getZ()), 0.4);
                  this.face(hunter.getX(), hunter.getZ(), 20);
                  this.way = this.look();
                  this.from = new Vec3(this.getX(), hunter.getY(), this.getZ());
                  this.hit.clear();
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.COD_FLOP, 1.4F, 0.5F);
               }
               if (this.age < 17) {
                  if (this.age > 12) {
                     this.setDeltaMovement(this.way.scale(-0.05));
                  }
                  this.lane(level, this.from, this.way, 13, 0.7);
                  return;
               }
               if (this.age < 32) {
                  this.setDeltaMovement(this.way.scale(0.95));
                  this.hasImpulse = true;
                  for (ServerPlayer player : this.hunters(6)) {
                     if (!this.hit.contains(player) && flat(this.getX(), this.getZ(), player) < 1.5 && Math.abs(player.getY() + 0.9 - this.getY()) < 2) {
                        this.hit.add(player);
                        this.blow(player, 0.7F, 2);
                     }
                  }
                  if (this.turned) {
                     this.act(FLOP);
                     return;
                  }
                  if (this.horizontalCollision || this.from.distanceTo(this.position()) > 13.5) {
                     this.rest(RAKE, 60);
                     this.act(TIRED);
                  }
                  return;
               }
               this.act(TIRED);
            }
            case TIRED -> {
               // low, and slow: now it can be reached
               double y = this.ground(this.getX(), this.getZ());
               this.glide(new Vec3(this.getX(), (y == -99 ? this.getY() : y + 1.3), this.getZ()), 0.12);
               if (this.age >= 30) {
                  this.done(30);
               }
            }
            case SCHOOL -> {
               if (hunter == null) {
                  this.done(20);
                  return;
               }
               if (this.age == 1) {
                  this.ring = hunter.position();
                  if (this.leads) {
                     this.sound(SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, 1.2F, 0.7F);
                     this.mark(this.ring.x, this.ring.y, this.ring.z, 2.6, 24, 0, GateA2.ORANGE, this::pull);
                  }
               }
               this.turn += this.side * 0.2;
               double r = 3.6 - 1.2 * Math.min(1, this.age / 24.0);
               Vec3 to = this.ring.add(Math.cos(this.turn) * r, 1.4, Math.sin(this.turn) * r), was = this.position();
               this.glide(to, 0.75);
               this.face(was.x + this.getDeltaMovement().x * 20, was.z + this.getDeltaMovement().z * 20, 30);
               if (this.age >= 32) {
                  this.rest(SCHOOL, 140);
                  this.done(40);
               }
            }
            case FLOP -> {
               if (this.age == 1 || this.age % 9 == 0 && this.age < 36) {
                  this.sound(SoundEvents.COD_FLOP, 1.2F, 0.8F);
               }
               if (this.age >= 45) {
                  this.setNoGravity(true);
                  this.done(30);
               }
            }
            default -> this.done(10);
         }
      }

      /** The ring closes: whoever is in it is drawn to its middle, not thrown out. */
      private void pull() {
         if (!this.isAlive()) {
            return;
         }
         Fx.ring((ServerLevel)this.level(), this.ring.x, this.ring.y + 0.3, this.ring.z, 0xFFFFFF);
         for (ServerPlayer player : this.hunters(16)) {
            double d = Math.hypot(player.getX() - this.ring.x, player.getZ() - this.ring.z);
            if (d < 2.6 * WIDER && Math.abs(player.getY() - this.ring.y) < 3 && this.burnt(player, 0.6F)) {
               player.setDeltaMovement((this.ring.x - player.getX()) * 0.25, 0.42, (this.ring.z - player.getZ()) * 0.25);
               player.hurtMarked = true;
               Wounds.add(player, Wounds.Kind.UNMOORED, this, 1);
            }
         }
      }

      @Override
      protected void tickDeath() {
         super.tickDeath();
         if (!this.level().isClientSide) {
            // belly up, down to one hand above the grass, and there it hangs
            this.setNoGravity(true);
            double y = this.ground(this.getX(), this.getZ());
            this.setDeltaMovement(0, y != -99 && this.getY() > y + 0.35 ? -0.12 : 0, 0);
         }
      }

      @Override
      protected int dying() {
         return 30;
      }
   }

   // ---------------------------------------------------------------- the Ewer

   public static final class Ewer extends Gardener {
      static final int POUR = FIRST, KNOCK = FIRST + 1, WATER = FIRST + 2, SPILT = FIRST + 3;
      private Vec3 from, way;
      private FloorProp shoot;
      private FloorMob friend;
      private int hopped = -200;

      public Ewer(EntityType<? extends Ewer> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "ewer";
      }

      private boolean thirsty() {
         this.shoot = null;
         this.friend = null;
         GateA2Run run = this.run();
         if (run == null) {
            return false;
         }
         for (FloorProp prop : run.shoots) {
            // only its own group's: so no group is over while one of it can still come back
            if (!prop.isRemoved() && prop.state() == this.group() && prop.distanceToSqr(this) < 256 && prop.tickCount < 115) {
               this.shoot = prop;
               return true;
            }
         }
         for (FloorMob mob : run.mobs) {
            if (mob != this && mob.isAlive() && !mob.asleep() && !(mob instanceof GateLord) && mob.getHealth() < mob.getMaxHealth() * 0.7F && mob.distanceToSqr(this) < 256) {
               this.friend = mob;
               return true;
            }
         }
         return false;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.ready(WATER) && this.tickCount % 5 == 0 && this.thirsty()) {
            this.act(WATER);
            return;
         }
         if (distance < 5 && this.tickCount - this.hopped > 100) {
            this.hopped = this.tickCount;
            Vec3 away = this.position().subtract(hunter.position()).multiply(1, 0, 1).normalize();
            if (this.firm(this.getX() + away.x * 4, this.getZ() + away.z * 4) && this.firm(this.getX() + away.x * 5.5, this.getZ() + away.z * 5.5)) {
               this.setDeltaMovement(away.x * 0.75, 0.32, away.z * 0.75);
               this.hasImpulse = true;
               this.sound(SoundEvents.MOSS_PLACE, 1.0F, 0.8F);
               return;
            }
         }
         if (this.gap <= 0) {
            if (distance < 2.6 && this.ready(KNOCK)) {
               this.act(KNOCK);
               return;
            }
            if (distance < 12 && this.ready(POUR) && this.hasLineOfSight(hunter)) {
               this.act(POUR);
               return;
            }
         }
         if (distance < 9) {
            this.back(hunter, 1.0);
            if (this.getNavigation().isDone()) {
               this.face(hunter.getX(), hunter.getZ(), 10);
            }
         } else {
            this.stalk(hunter, 12, 1.0);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case POUR -> {
               if (hunter != null && this.age < 9) {
                  this.face(hunter.getX(), hunter.getZ(), 14);
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.BOTTLE_FILL, 1.2F, 0.6F);
               }
               if (this.age == 9) {
                  this.way = this.look();
                  this.from = this.position();
               }
               if (this.age >= 9 && this.age < 20) {
                  this.lane(level, this.from, this.way, 12, 1.0);
               }
               if (this.age == 21) {
                  this.sound(SoundEvents.GENERIC_SPLASH, 0.8F, 1.5F);
                  double free = this.reach(12);
                  for (double d = 1; d < free; d += 0.6) {
                     level.sendParticles(ParticleTypes.SPLASH, this.from.x + this.way.x * d, this.from.y + 0.3, this.from.z + this.way.z * d, 4, 0.5, 0.1, 0.5, 0.05);
                  }
                  for (ServerPlayer player : this.strip(this.from, this.way, free, 1.0)) {
                     if (this.burnt(player, 0.6F)) {
                        Wounds.root(player, 15);
                     }
                  }
               }
               if (this.age >= 42) {
                  this.rest(POUR, 90);
                  this.done(24);
               }
            }
            case KNOCK -> {
               if (hunter != null && this.age < 10) {
                  this.face(hunter.getX(), hunter.getZ(), 14);
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.COPPER_HIT, 1.0F, 1.1F);
               }
               if (this.age == 14) {
                  this.sound(SoundEvents.COPPER_HIT, 1.2F, 0.7F);
                  this.swing(2.6, 120, 0.6F);
                  if (this.turned) {
                     this.act(SPILT);
                     return;
                  }
               }
               if (this.age >= 30) {
                  this.rest(KNOCK, 50);
                  this.done(20);
               }
            }
            case WATER -> {
               Vec3 to = this.shoot != null && !this.shoot.isRemoved() ? this.shoot.position().add(0, 0.6, 0) : this.friend != null && this.friend.isAlive() ? this.friend.position().add(0, this.friend.getBbHeight() * 0.6, 0) : null;
               if (to == null) {
                  this.done(20);
                  return;
               }
               this.face(to.x, to.z, 20);
               if (this.age % 8 == 1) {
                  this.sound(SoundEvents.BOTTLE_FILL, 0.9F, 0.8F + this.age * 0.01F);
               }
               if (this.age % 2 == 0) {
                  // a thread of beads, from the spout to what it waters
                  Vec3 spout = this.getEyePosition().add(this.look().scale(1.1));
                  double part = Math.min(1, this.age / 12.0);
                  for (int i = 0; i < 8; i++) {
                     Vec3 at = spout.lerp(to, part * i / 8.0).add(0, Math.sin(Math.PI * part * i / 8.0) * 0.8, 0);
                     Fx.motes(level, at.x, at.y, at.z, 1, 0.02, 0.0, 0xB4D2EC);
                  }
               }
               if (this.age >= 34) {
                  this.watered(level, to);
                  this.rest(WATER, 200);
                  this.done(20);
               }
            }
            case SPILT -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.GENERIC_SPLASH, 1.0F, 1.2F);
               }
               if (this.age % 6 == 0 && this.age < 34) {
                  Vec3 at = this.ahead(0.9);
                  level.sendParticles(ParticleTypes.SPLASH, at.x, this.getY() + 1.2, at.z, 8, 0.2, 0.2, 0.2, 0.05);
               }
               if (this.age >= 40) {
                  this.done(10);
               }
            }
            default -> this.done(10);
         }
      }

      /** How far the water runs before something stands in its way. */
      private double reach(double most) {
         Vec3 a = this.from.add(0, 0.7, 0);
         HitResult hit = this.level().clip(new ClipContext(a, a.add(this.way.scale(most)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
         return hit.getType() == HitResult.Type.MISS ? most : hit.getLocation().distanceTo(a);
      }

      private void watered(ServerLevel level, Vec3 at) {
         GateA2Run run = this.run();
         Fx.motes(level, at.x, at.y, at.z, 20, 0.5, 0.05, 0x9AD070);
         if (this.shoot != null) {
            FloorProp old = this.shoot;
            old.discard();
            Grafter back = run.add(this.group(), GRAFTER.get(), run.stage.x(old.getX()), run.stage.y(old.getY()), run.stage.z(old.getZ()), this.getYRot());
            if (back != null) {
               back.again();
               back.rouse();
            }
         } else if (this.friend != null) {
            this.friend.heal(this.friend.getMaxHealth() * 0.12F);
         }
         this.sound(SoundEvents.CHERRY_SAPLING_PLACE, 1.2F, 0.8F);
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         boolean hit = super.hurt(source, this.act() == SPILT ? amount * 1.25F : amount);
         if (hit && this.act() == WATER && !this.level().isClientSide && this.isAlive()) {
            this.rest(WATER, 200);
            this.act(SPILT);
         }
         return hit;
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         this.sound(SoundEvents.COPPER_HIT, 1.6F, 0.6F);
      }

      @Override
      protected int dying() {
         return 28;
      }
   }

   // ---------------------------------------------------------------- the Topiary

   public static final class Topiary extends Gardener {
      static final int CHARGE = FIRST, TOSS = FIRST + 1, CLIPPINGS = FIRST + 2, HEDGE = FIRST + 3, STUCK = FIRST + 4;
      private Vec3 from, way = Vec3.ZERO;
      private double length;
      private final Set<ServerPlayer> hit = new HashSet<>();

      public Topiary(EntityType<? extends Topiary> type, Level level) {
         super(type, level, BossEvent.BossBarColor.GREEN);
      }

      @Override
      public String shape() {
         return "topiary";
      }

      @Override
      protected int waking() {
         return 26;
      }

      /** Below half its health one side has no leaves. */
      public boolean bare() {
         return this.getHealth() < this.getMaxHealth() * 0.5F;
      }

      private FloorMob ward() {
         GateA2Run run = this.run();
         if (run != null) {
            for (FloorMob mob : run.mobs) {
               if (mob != this && mob.isAlive() && (mob instanceof Ewer || mob instanceof Grafter) && mob.distanceToSqr(this) < 144) {
                  return mob;
               }
            }
         }
         return null;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.stalk(hunter, 3.2, 1.0);
         if (this.gap > 0) {
            return;
         }
         if (distance > 6 && this.ready(CHARGE) && this.hasLineOfSight(hunter) && Math.abs(hunter.getY() - this.getY()) < 2.5) {
            this.act(CHARGE);
         } else if (distance < 3.6 && this.ready(TOSS)) {
            this.act(TOSS);
         } else if (distance < 9 && this.ready(CLIPPINGS)) {
            this.act(CLIPPINGS);
         } else if (this.ready(HEDGE) && distance > 4 && this.ward() != null) {
            this.act(HEDGE);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case CHARGE -> {
               if (this.age <= 12) {
                  if (hunter != null) {
                     this.face(hunter.getX(), hunter.getZ(), 10);
                  }
                  this.way = this.look();
                  if (this.firm(this.getX() - this.way.x * 2.2, this.getZ() - this.way.z * 2.2)) {
                     this.setDeltaMovement(this.way.x * -0.09, this.getDeltaMovement().y, this.way.z * -0.09);
                  }
                  this.from = this.position();
                  this.length = this.free(this.way, 20, 3);
                  this.hit.clear();
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.RAVAGER_ROAR, 1.2F, 0.7F);
               }
               if (this.age < 34) {
                  if (this.age % 7 == 0) {
                     this.sound(SoundEvents.ROOTED_DIRT_BREAK, 1.4F, 0.7F);
                     Vec3 at = this.ahead(1.2);
                     level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState()), at.x, at.y + 0.2, at.z, 10, 0.5, 0.1, 0.5, 0.1);
                  }
                  this.lane(level, this.from, this.way, this.length, 1.6);
                  return;
               }
               double gone = Math.hypot(this.getX() - this.from.x, this.getZ() - this.from.z);
               if (this.age == 34) {
                  this.sound(SoundEvents.RAVAGER_STEP, 2.0F, 0.6F);
               }
               for (ServerPlayer player : this.hunters(7)) {
                  if (!this.hit.contains(player) && flat(this.getX(), this.getZ(), player) < 2.5 && this.off(player) < 100 && Math.abs(player.getY() - this.getY()) < 3) {
                     this.hit.add(player);
                     if (this.blow(player, 1.4F, 5)) {
                        Wounds.add(player, Wounds.Kind.DENT, this, 1);
                     }
                  }
               }
               if (this.turned || this.horizontalCollision && this.age > 36) {
                  this.sound(SoundEvents.CHERRY_WOOD_BREAK, 2.0F, 0.6F);
                  this.setDeltaMovement(Vec3.ZERO);
                  this.rest(CHARGE, 150);
                  this.act(STUCK);
                  return;
               }
               if (gone >= this.length || this.age > 66) {
                  this.setDeltaMovement(this.getDeltaMovement().multiply(0.2, 1, 0.2));
                  this.rest(CHARGE, 150);
                  this.done(30);
                  return;
               }
               this.setDeltaMovement(this.way.x * 0.8, this.getDeltaMovement().y, this.way.z * 0.8);
               this.hasImpulse = true;
            }
            case TOSS -> {
               if (hunter != null && this.age < 10) {
                  this.face(hunter.getX(), hunter.getZ(), 9);
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.AZALEA_LEAVES_BREAK, 1.6F, 0.6F);
               }
               if (this.age == 14) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.6F);
                  this.swing(3.6, 110, 1.0F);
               }
               if (this.age >= 30) {
                  this.rest(TOSS, 50);
                  this.done(24);
               }
            }
            case CLIPPINGS -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.AZALEA_LEAVES_BREAK, 2.0F, 0.5F);
                  if (hunter != null) {
                     for (int i = 0; i < 5; i++) {
                        double a = Math.PI * 2 * i / 5 + this.random.nextDouble(), r = i == 0 ? 0 : 3 + this.random.nextDouble() * 4, x = hunter.getX() + Math.cos(a) * r, z = hunter.getZ() + Math.sin(a) * r, y = this.ground(x, z);
                        if (y != -99) {
                           this.mark(x, y, z, 1.3, 24, 0.6F, GateA2.ORANGE, null);
                        }
                     }
                  }
               }
               if (this.age % 4 == 0 && this.age < 24) {
                  Fx.shards(level, this.getX(), this.getY() + 2.6, this.getZ(), 8, 1.2, 0.25, 0x4D7A34);
               }
               if (this.age >= 32) {
                  this.rest(CLIPPINGS, 120);
                  this.done(20);
               }
            }
            case HEDGE -> {
               FloorMob ward = this.ward();
               if (this.age == 1 && ward != null && hunter != null) {
                  // between them
                  Vec3 mid = ward.position().lerp(hunter.position(), 0.4);
                  this.getNavigation().moveTo(mid.x, mid.y, mid.z, 1.5);
                  this.sound(SoundEvents.AZALEA_LEAVES_PLACE, 1.6F, 0.5F);
               }
               if (this.age == 16) {
                  this.getNavigation().stop();
               }
               if (this.age > 16 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 2);
               }
               if (this.age >= 96 || ward == null) {
                  this.rest(HEDGE, 200);
                  this.done(20);
               }
            }
            case STUCK -> {
               if (this.age >= 60) {
                  this.done(20);
               }
            }
            default -> this.done(10);
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (this.act() == STUCK) {
            amount *= 1.25F;
         } else if (this.act() == HEDGE && this.age > 12 && source.getEntity() instanceof ServerPlayer player) {
            if (this.off(player) > 110) {
               // from behind it breaks
               this.rest(HEDGE, 200);
               this.sound(SoundEvents.AZALEA_LEAVES_BREAK, 2.0F, 0.6F);
               this.done(40);
            } else if (!this.bare() || this.off(player) < 45) {
               amount *= 0.3F;
            }
         }
         return super.hurt(source, amount);
      }

      @Override
      protected int dying() {
         return 40;
      }
   }

   // ---------------------------------------------------------------- the Espalier

   public static final class Espalier extends Gardener implements GateA2Run.Keeper {
      static final int RAILS = FIRST, TIE = FIRST + 1, LATTICE = FIRST + 2, LEAN = FIRST + 3, TIED = FIRST + 4, FACE = FIRST + 5;
      private Vec3 from, way = Vec3.ZERO;

      public Espalier(EntityType<? extends Espalier> type, Level level) {
         super(type, level, BossEvent.BossBarColor.PINK);
      }

      @Override
      public String shape() {
         return "espalier";
      }

      @Override
      protected int waking() {
         return 34;
      }

      @Override
      public void called(GateA2Run.Drift drift) {
         if (this.act() == REST || this.act() == RAILS && this.age < 14 || this.act() == LATTICE && this.age < 18) {
            this.drift = drift;
            Vec3 at = this.place(drift);
            this.face(at.x, at.z, 180);
            this.act(LEAN);
         }
      }

      @Override
      public boolean holds(GateA2Run.Drift drift) {
         return this.drift == drift && this.act() == LEAN && this.far(this.place(drift)) < 7;
      }

      /** It comes on sideways and turns slowly: whoever is quick is beside it. */
      @Override
      protected void stalk(ServerPlayer hunter, double near, double speed) {
         if (flat(this.getX(), this.getZ(), hunter) > near) {
            super.stalk(hunter, near, speed);
         } else {
            this.getNavigation().stop();
            this.face(hunter.getX(), hunter.getZ(), 4.0F);
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.stalk(hunter, 3.6, 1.0);
         if (this.gap > 0) {
            return;
         }
         if (distance < 6 && this.ready(TIE) && this.off(hunter) < 25 && Holds.can(hunter)) {
            this.act(TIE);
         } else if (distance < 4.8 && this.off(hunter) < 80) {
            this.act(RAILS);
         } else if (distance < 12 && distance > 4 && this.ready(LATTICE)) {
            this.act(LATTICE);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case RAILS -> {
               if (hunter != null && this.age < 16) {
                  this.face(hunter.getX(), hunter.getZ(), 4);
               }
               if (this.age <= 13 && this.age % 4 == 1) {
                  this.sound(SoundEvents.CHERRY_WOOD_DOOR_OPEN, 1.2F, 0.6F + this.age * 0.02F);
               }
               if (this.age < 20) {
                  this.arc(level, 4.6, 170);
               }
               if (this.age == 21) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.6F);
                  this.swing(4.6, 170, 1.2F);
               }
               if (this.age >= 40) {
                  this.done(60);
               }
            }
            case TIE -> {
               if (hunter != null && this.age < 18) {
                  this.face(hunter.getX(), hunter.getZ(), 4);
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.CHERRY_WOOD_DOOR_OPEN, 1.6F, 0.5F);
               }
               if (this.age < 22) {
                  this.lane(level, this.position(), this.look(), 6, 1.1);
               }
               if (this.age == 23) {
                  this.sound(SoundEvents.CHERRY_WOOD_DOOR_CLOSE, 1.6F, 0.6F);
                  this.rest(TIE, 220);
                  for (ServerPlayer player : this.strip(this.position(), this.look(), 6, 1.1)) {
                     if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.5F)) && Holds.seize(this, player, 36, 1.5, 1.3, p -> Holds.toss(this, p, 6, this.power(0.8F)))) {
                        Wounds.add(player, Wounds.Kind.VENOM, this, 1);
                        this.act(TIED);
                        return;
                     }
                  }
                  this.act(FACE);
               }
            }
            case TIED -> {
               // shown to the others
               this.setYRot(this.getYRot() + 3);
               this.yBodyRot = this.getYRot();
               this.setYHeadRot(this.getYRot());
               if (this.age >= 40 || this.age > 2 && Holds.of(this) == null && this.age < 34) {
                  this.done(40);
               }
            }
            case FACE -> {
               if (this.age == 7) {
                  this.sound(SoundEvents.CHERRY_WOOD_FALL, 2.0F, 0.6F);
               }
               if (this.age >= 45) {
                  this.done(20);
               }
            }
            case LATTICE -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.ROOTED_DIRT_BREAK, 1.6F, 0.6F);
                  Vec3 look = this.look();
                  Vec3 mid = this.position().add(look.scale(hunter == null ? 5 : Math.clamp(flat(this.getX(), this.getZ(), hunter), 3.5, 9)));
                  this.way = new Vec3(look.z, 0, -look.x);
                  this.from = mid.subtract(this.way.scale(5.5));
               }
               if (this.age < 26) {
                  this.lane(level, this.from, this.way, 11, 0.6);
               }
               if (this.age == 27) {
                  this.sound(SoundEvents.CHERRY_WOOD_PLACE, 2.0F, 0.6F);
                  for (ServerPlayer player : this.strip(this.from, this.way, 11, 0.6)) {
                     if (this.burnt(player, 0.7F)) {
                        Fight.throwBack(player, this.getX(), this.getZ(), 3, 0.36);
                     }
                  }
                  this.fence();
               }
               if (this.age >= 48) {
                  this.rest(LATTICE, 260);
                  this.done(20);
               }
            }
            case LEAN -> {
               if (this.drift != null) {
                  Vec3 at = this.place(this.drift);
                  this.face(at.x, at.z, 20);
                  if (this.far(at) > 4.5 && this.firm(this.ahead(1.5).x, this.ahead(1.5).z)) {
                     this.lunge(0.22, this.getDeltaMovement().y);
                  }
               }
               if (this.age >= (this.held() ? 30 : 66)) {
                  this.drift = null;
                  this.done(20);
               }
            }
            default -> this.done(10);
         }
      }

      private void arc(ServerLevel level, double reach, double wide) {
         if (this.age % 4 != 0) {
            return;
         }
         DustParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(GateA2.ORANGE).toVector3f(), 1.3F);
         for (double a = -wide / 2; a <= wide / 2; a += 8) {
            double r = Math.toRadians(this.getYRot() + a);
            level.sendParticles(dust, this.getX() - Math.sin(r) * reach, this.getY() + 0.15, this.getZ() + Math.cos(r) * reach, 1, 0, 0, 0, 0);
         }
      }

      /** A fence of cherry, two high: only in free air, never near an edge nor on a road. */
      private void fence() {
         GateA2Run run = this.run();
         if (run == null) {
            return;
         }
         Set<BlockPos> done = new HashSet<>(), laid = new HashSet<>();
         for (double d = 0; d <= 11; d += 0.5) {
            Vec3 at = this.from.add(this.way.scale(d));
            double y = this.ground(at.x, at.z);
            boolean near = y == -99 || Math.abs(y - this.getY()) > 1.6;
            for (int i = 0; i < 8 && !near; i++) {
               near = !this.firm(at.x + Math.cos(i * 0.785) * 3, at.z + Math.sin(i * 0.785) * 3);
            }
            BlockPos pos = near ? null : BlockPos.containing(at.x, y + 0.01, at.z);
            if (pos == null || !done.add(pos) || run.road((int)Math.round(run.stage.x(at.x)), (int)Math.round(run.stage.y(y)) - 1, (int)Math.round(run.stage.z(at.z)))) {
               continue;
            }
            for (int up = 0; up < 2; up++) {
               if (run.lay(pos.above(up), Blocks.CHERRY_FENCE.defaultBlockState(), 120, this)) {
                  laid.add(pos.above(up));
               }
            }
         }
         for (BlockPos pos : laid) {
            // each piece reaches for its neighbours
            this.level().setBlock(pos, net.minecraft.world.level.block.Block.updateFromNeighbourShapes(this.level().getBlockState(pos), this.level(), pos), 2 | 16 | 32);
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         return super.hurt(source, this.act() == LEAN || this.act() == FACE ? amount * 1.25F : amount);
      }

      @Override
      public void die(DamageSource source) {
         Holds.drop(this);
         super.die(source);
      }

      @Override
      protected int dying() {
         return 50;
      }
   }
}
