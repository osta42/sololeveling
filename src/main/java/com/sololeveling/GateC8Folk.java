package com.sololeveling;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** What the train's staff have in common: turns are taken, a mistake leaves them open, red holds them as it holds hunters, and the brake throws them down. */
public abstract class GateC8Folk extends FloorMob {
   /** Stands or lies open after a mistake of its own. Out of the way of the creatures' own numbers. */
   public static final int OPEN = FIRST + 31;
   static final int WARN = 0xFF3428;
   private final int[] ready = new int[16];
   private int openFor;
   /** A hunter has parried it in this move. */
   protected boolean parried;

   protected GateC8Folk(EntityType<? extends GateC8Folk> type, Level level) {
      super(type, level);
   }

   /** One tick of an attack of its own. */
   protected abstract void deed(ServerLevel level, int act);

   /** Nothing holds it: walk, or begin something. */
   protected abstract void goes(ServerLevel level, ServerPlayer hunter, double distance);

   protected final GateStage gate() {
      return this.stage instanceof GateStage gate ? gate : null;
   }

   protected final GateC8.Journey journey() {
      GateStage gate = this.gate();
      return gate == null ? null : GateC8.of(gate);
   }

   protected final boolean ready(int act) {
      return this.tickCount >= this.ready[act - FIRST];
   }

   protected final void again(int act, int ticks) {
      this.ready[act - FIRST] = this.tickCount + ticks;
   }

   /** Only two of them, and one more for each hunter more, attack at the same time. */
   protected final boolean may() {
      GateStage gate = this.gate();
      int now = 0;
      for (GateC8Folk one : this.level().getEntitiesOfClass(GateC8Folk.class, this.getBoundingBox().inflate(28), m -> m != this && m.isAlive())) {
         if (one.act() >= FIRST && one.act() < FIRST + 4) {
            now++;
         }
      }
      return now < 1 + (gate == null ? 1 : gate.party);
   }

   /** Under a green lamp everything here is a third faster. */
   protected final double pace() {
      GateC8.Journey j = this.journey();
      return j != null && j.green() ? 1.35 : 1;
   }

   protected final void open(int ticks) {
      this.openFor = ticks;
      this.act(OPEN);
   }

   /** Somebody pulled the brake. */
   void lurched() {
      if (this.act() != SLEEP && this.act() != WAKE && this.isAlive()) {
         this.open(44);
         this.setDeltaMovement(this.getDeltaMovement().add(0, 0.12, -0.35));
         this.hasImpulse = true;
      }
   }

   @Override
   protected final void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      GateC8.Journey j = this.journey();
      if (j != null && j.red() && this != j.shows) {
         this.getNavigation().stop();
         return;
      }
      this.goes(level, hunter, distance);
   }

   @Override
   protected final void attack(ServerLevel level, int act) {
      if (act == OPEN) {
         if (this.age % 6 == 1) {
            GateC8.stars(level, this);
         }
         if (this.age >= this.openFor) {
            this.done(12);
         }
         return;
      }
      if (this.age == 1) {
         this.parried = false;
      }
      this.deed(level, act);
   }

   @Override
   protected void parried(ServerPlayer player) {
      this.parried = true;
   }

   protected final void voice(SoundEvent sound, float volume, float pitch) {
      this.level().playSound(null, this.getX(), this.getY() + 0.5, this.getZ(), sound, SoundSource.HOSTILE, volume, pitch * (0.94F + this.random.nextFloat() * 0.12F));
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.CHAIN_HIT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.CHAIN_BREAK;
   }

   /** A blow before it, at everybody in reach: throws so far and leaves a wound. How many were hurt. */
   static int blow(FloorMob mob, List<ServerPlayer> hunters, float amount, double reach, float arc, double blocks, Wounds.Kind wound) {
      int hit = 0;
      for (ServerPlayer player : hunters) {
         double x = player.getX() - mob.getX(), z = player.getZ() - mob.getZ();
         float off = Math.abs(Mth.wrapDegrees((float)Math.toDegrees(Mth.atan2(z, x)) - 90.0F - mob.getYRot()));
         if (Math.hypot(x, z) <= reach + 0.4 && off <= arc / 2 && Math.abs(player.getY() - mob.getY()) < 3.2 && Fight.hurt(player, mob.damageSources().mobAttack(mob), amount)) {
            Fight.throwBack(player, mob.getX(), mob.getZ(), blocks, 0.3);
            if (wound != null) {
               Wounds.add(player, wound, mob, 1);
            }
            hit++;
         }
      }
      return hit;
   }

   protected final int blow(double reach, float arc, float power, double blocks, Wounds.Kind wound) {
      return blow(this, this.hunters(reach + 3), this.power(power), reach, arc, blocks, wound);
   }

   /** Somewhere to stand that far ahead. */
   protected final boolean firm(Vec3 way, double far) {
      return !Double.isNaN(GateA3Creature.ground(this.level(), this.getX() + way.x * far, this.getY(), this.getZ() + way.z * far, 3));
   }

   // ---------------------------------------------------------------- the Clipper

   /** A ticket punch on its own handles. It goes over the seats and comes from the side. */
   public static final class Clipper extends GateC8Folk {
      public static final int CLIP = FIRST, SNAP = FIRST + 1, HOP = FIRST + 4;
      private final Set<ServerPlayer> struck = new HashSet<>();
      private Vec3 to = Vec3.ZERO;

      public Clipper(EntityType<? extends Clipper> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "clipper";
      }

      @Override
      protected int waking() {
         return 14;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.voice(SoundEvents.SHEEP_SHEAR, 1.4F, 0.8F);
         this.gap = 10 + this.random.nextInt(50);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.isAlive() && this.act() == REST && this.random.nextInt(70) == 0) {
            this.voice(SoundEvents.SHEEP_SHEAR, 0.6F, 1.5F);
         }
      }

      @Override
      protected void goes(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean flat = Math.abs(hunter.getY() - this.getY()) < 2.6;
         if (this.gap <= 0 && this.may()) {
            if (distance < 2.6 && flat) {
               this.act(SNAP);
               return;
            }
            if (distance < 6.4 && flat && this.ready(CLIP) && this.hasLineOfSight(hunter)) {
               this.again(CLIP, 70);
               this.act(CLIP);
               return;
            }
         }
         // it never waits in the aisle: from bench to bench
         if (this.ready(HOP) && this.onGround() && distance < 11) {
            this.again(HOP, 34 + this.random.nextInt(30));
            double a = this.random.nextDouble() * Math.PI * 2, x = hunter.getX() + Math.cos(a) * 4, z = hunter.getZ() + Math.sin(a) * 4;
            Vec3 away = new Vec3(x - this.getX(), 0, z - this.getZ());
            double far = Math.min(5, away.length()), y = GateA3Creature.ground(level, this.getX() + away.x / away.length() * far, this.getY(), this.getZ() + away.z / away.length() * far, 3);
            if (far > 1.6 && !Double.isNaN(y)) {
               Vec3 way = away.normalize().scale(far);
               this.to = new Vec3(this.getX() + way.x, y, this.getZ() + way.z);
               this.act(HOP);
               return;
            }
         }
         this.stalk(hunter, 4.4, this.pace());
      }

      @Override
      protected void deed(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case HOP -> {
               if (this.age == 1) {
                  this.face(this.to.x, this.to.z, 180);
               }
               if (this.age == 5) {
                  Vec3 way = this.to.subtract(this.position());
                  this.setDeltaMovement(way.x * 0.12, 0.42 + Math.max(0, way.y) * 0.1, way.z * 0.12);
                  this.hasImpulse = true;
                  this.voice(SoundEvents.CHAIN_STEP, 0.8F, 1.6F);
               }
               if (this.age > 8 && this.onGround() || this.age > 30) {
                  this.done(Math.min(this.gap, 10));
               }
            }
            case CLIP -> {
               if (this.age == 1) {
                  this.struck.clear();
                  this.voice(SoundEvents.CROSSBOW_LOADING_START.value(), 1.2F, 1.6F);
               }
               if (this.age < 11 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 24);
               }
               Vec3 way = GateA3Creature.way(this.getYRot());
               if (this.age % 4 == 1 && this.age < 12) {
                  GateA3Creature.lane(level, this.position(), way.x, way.z, 6, 1.2, WARN);
               }
               if (this.age == 12) {
                  double far = hunter == null ? 5 : Math.clamp(this.distanceTo(hunter) + 0.8, 3, 6);
                  boolean safe = this.firm(way, far);
                  this.setDeltaMovement(way.x * far * (safe ? 0.17 : 0.05), 0.3, way.z * far * (safe ? 0.17 : 0.05));
                  this.hasImpulse = true;
                  this.voice(SoundEvents.CROSSBOW_SHOOT, 1.0F, 1.4F);
               }
               if (this.age > 12 && this.age <= 22) {
                  for (ServerPlayer one : this.hunters(4)) {
                     if (!this.struck.contains(one) && one.getBoundingBox().intersects(this.getBoundingBox().inflate(0.45, 0.3, 0.45))) {
                        this.struck.add(one);
                        if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.6F))) {
                           Wounds.add(one, Wounds.Kind.BLEED, this, 1);
                           this.voice(SoundEvents.SHEEP_SHEAR, 1.6F, 0.7F);
                        }
                        if (this.parried) {
                           this.setDeltaMovement(way.x * -0.3, 0.3, way.z * -0.3);
                           this.open(40);
                           return;
                        }
                     }
                  }
               }
               if (this.age >= 40) {
                  this.done(30);
               }
            }
            case SNAP -> {
               if (this.age < 18 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 14);
               }
               if (this.age == 1) {
                  this.voice(SoundEvents.CROSSBOW_LOADING_START.value(), 1.0F, 1.9F);
               }
               if (this.age == 12 || this.age == 19) {
                  this.parried = false;
                  this.voice(SoundEvents.SHEEP_SHEAR, 1.4F, 1.1F);
                  this.blow(2.2, 80, 0.4F, 1.4, null);
                  if (this.parried) {
                     this.open(24);
                     return;
                  }
               }
               if (this.age >= 33) {
                  this.done(24);
               }
            }
            default -> this.done(10);
         }
      }
   }

   // ---------------------------------------------------------------- the Porter

   /** Other people's luggage with somebody under it. In an aisle he is a door. */
   public static final class Porter extends GateC8Folk {
      public static final int BARGE = FIRST, HEAVE = FIRST + 1, SETDOWN = FIRST + 2;
      /** For its art: the load has come off; it runs. */
      public static final int BARE = 0, RUNS = 1;
      private final Set<ServerPlayer> struck = new HashSet<>();
      private double ran;
      private boolean threw;

      public Porter(EntityType<? extends Porter> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "porter";
      }

      @Override
      protected int waking() {
         return 26;
      }

      @Override
      protected int dying() {
         return 34;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.voice(SoundEvents.RAVAGER_AMBIENT, 1.2F, 0.6F);
         this.again(HEAVE, 40);
      }

      /** What he carries takes most of a blow from behind. */
      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (!this.level().isClientSide && !this.flag(BARE) && this.act() != OPEN && source.getSourcePosition() != null) {
            Vec3 from = source.getSourcePosition().subtract(this.position()), way = GateA3Creature.way(this.getYRot());
            if (from.x * way.x + from.z * way.z < -0.25 * from.horizontalDistance()) {
               amount *= 0.4F;
               this.voice(SoundEvents.WOOL_HIT, 1.4F, 0.6F);
            }
         }
         return super.hurt(source, amount);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.act() != BARGE) {
            this.flag(RUNS, false);
         }
         if (this.act() != OPEN && this.act() != SETDOWN && this.flag(BARE)) {
            this.flag(BARE, false);
         }
         if (this.act() == REST && this.tickCount % 16 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.001) {
            this.voice(SoundEvents.WOOD_STEP, 1.0F, 0.6F);
         }
      }

      @Override
      protected void goes(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean flat = Math.abs(hunter.getY() - this.getY()) < 2;
         if (this.gap <= 0 && this.may()) {
            if (flat && distance < 3.4) {
               this.act(SETDOWN);
               return;
            }
            if (flat && distance > 3 && distance < 12 && this.ready(BARGE) && this.hasLineOfSight(hunter)) {
               this.again(BARGE, 150);
               this.act(BARGE);
               return;
            }
            if (distance > 5 && distance < 16 && this.ready(HEAVE) && this.hasLineOfSight(hunter)) {
               this.again(HEAVE, 120);
               this.act(HEAVE);
               return;
            }
         }
         this.stalk(hunter, 2.6, this.pace());
      }

      @Override
      protected void deed(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case BARGE -> this.barge(level, hunter);
            case HEAVE -> {
               if (this.age < 14 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 12);
               }
               if (this.age == 1) {
                  this.threw = false;
                  this.voice(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.6F, 0.6F);
               }
               if (this.age == 14 && hunter != null && this.gate() != null) {
                  GateStage gate = this.gate();
                  Vec3 lead = hunter.getKnownMovement().multiply(5, 0, 5), at = hunter.position().add(lead);
                  double x = Math.clamp(gate.x(at.x), -5.8, 5.8), z = gate.z(at.z), y = GateA3Creature.ground(level, gate.world(x, 0, 0).x, hunter.getY() + 0.5, at.z, 4);
                  if (Double.isNaN(y)) {
                     y = hunter.getY();
                  }
                  double px = gate.x(this.getX()), pz = gate.z(this.getZ()), far = Math.hypot(x - px, z - pz);
                  float yaw = (float)Math.toDegrees(Mth.atan2(z - pz, x - px)) - 90;
                  // the art throws it: so far, in twenty ticks
                  gate.prop("case", px, gate.y(y), pz, yaw, (int)Math.round(far * 10)).passing(90);
                  this.threw = true;
                  double fy = y;
                  Vec3 there = gate.world(x, 0, z);
                  this.mark(there.x, y + 0.1, there.z, 1.3, 20, 0.9F, WARN, () -> {
                     level.playSound(null, there.x, fy, there.z, SoundEvents.CHEST_CLOSE, SoundSource.HOSTILE, 2.0F, 0.6F);
                     level.playSound(null, there.x, fy, there.z, SoundEvents.WOOL_BREAK, SoundSource.HOSTILE, 2.0F, 0.8F);
                     level.sendParticles(ParticleTypes.POOF, there.x, fy + 0.3, there.z, 12, 0.6, 0.2, 0.6, 0.05);
                  });
                  this.voice(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.4F, 0.6F);
               }
               if (this.age >= 40) {
                  this.done(this.threw ? 30 : 10);
               }
            }
            case SETDOWN -> {
               if (this.age < 18 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 8);
               }
               Vec3 at = this.ahead(2);
               if (this.age == 1) {
                  this.voice(SoundEvents.RAVAGER_ATTACK, 1.2F, 0.6F);
               }
               if (this.age % 3 == 0 && this.age < 24) {
                  circle(level, at.x, this.getY() + 0.15, at.z, 2.6, WARN, 18);
               }
               if (this.age == 24) {
                  this.flag(BARE, true);
                  Fx.ring(level, at.x, this.getY() + 0.2, at.z, WARN);
                  this.voice(SoundEvents.ANVIL_LAND, 1.6F, 0.6F);
                  this.voice(SoundEvents.CHEST_CLOSE, 2.0F, 0.5F);
                  level.sendParticles(ParticleTypes.POOF, at.x, this.getY() + 0.2, at.z, 24, 1.2, 0.2, 1.2, 0.06);
                  Fight.burst(this, at.x, this.getY(), at.z, 2.6, this.power(1.4F), 4);
                  this.open(40);
               }
            }
            default -> this.done(10);
         }
      }

      private void barge(ServerLevel level, ServerPlayer hunter) {
         if (this.age < 17 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 10);
         }
         Vec3 way = GateA3Creature.way(this.getYRot());
         if (this.age == 1 || this.age == 9 || this.age == 16) {
            this.voice(SoundEvents.RAVAGER_STEP, 1.4F, 0.8F);
         }
         if (this.age == 1) {
            this.voice(SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 2.0F, 0.7F);
            this.struck.clear();
            this.ran = 0;
         }
         if (this.age < 22) {
            if (this.age % 4 == 1) {
               GateA3Creature.lane(level, this.position(), way.x, way.z, 13, 1.8, WARN);
            }
            return;
         }
         this.flag(RUNS, true);
         Vec3 was = this.position();
         if (!this.firm(way, 1.2) || this.ran > 13 || this.age > 60) {
            this.setDeltaMovement(way.x * 0.1, this.getDeltaMovement().y, way.z * 0.1);
            this.done(36);
            return;
         }
         this.setDeltaMovement(way.x * 0.68, this.getDeltaMovement().y, way.z * 0.68);
         this.hasImpulse = true;
         this.ran += 0.68;
         if (this.age % 4 == 0) {
            this.voice(SoundEvents.RAVAGER_STEP, 1.6F, 0.7F);
         }
         for (ServerPlayer one : this.hunters(4)) {
            if (!this.struck.contains(one) && one.getBoundingBox().intersects(this.getBoundingBox().inflate(0.4, 0, 0.4))) {
               this.struck.add(one);
               this.parried = false;
               if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.2F))) {
                  Fight.throwBack(one, was.x - way.x, was.z - way.z, 4.5, 0.4);
               }
               if (this.parried) {
                  this.open(50);
                  return;
               }
            }
         }
         if (this.horizontalCollision && this.age > 24) {
            // what is on his back goes on without him
            this.flag(BARE, true);
            this.voice(SoundEvents.CHEST_CLOSE, 2.0F, 0.5F);
            this.voice(SoundEvents.ANVIL_LAND, 1.2F, 0.7F);
            level.sendParticles(ParticleTypes.POOF, this.getX() + way.x, this.getY() + 1, this.getZ() + way.z, 20, 0.6, 0.8, 0.6, 0.05);
            this.open(60);
         }
      }
   }

   // ---------------------------------------------------------------- the Signalman

   /** A post for a spine, a lamp for a head. Red: nobody moves. Green: everything does. */
   public static final class Signalman extends GateC8Folk {
      public static final int STOP = FIRST, CAPS = FIRST + 1, BLADE = FIRST + 2;
      /** Red lasts so long after its warning. */
      public static final int WARNS = 28, LASTS = 44;
      private static final double SEES = 14;
      private final java.util.Map<ServerPlayer, Vec3> stood = new java.util.WeakHashMap<>();
      private final java.util.Map<ServerPlayer, Integer> struck = new java.util.WeakHashMap<>();

      public Signalman(EntityType<? extends Signalman> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "signalman";
      }

      @Override
      protected int waking() {
         return 24;
      }

      @Override
      protected int dying() {
         return 32;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.again(STOP, 70);
         this.voice(SoundEvents.NOTE_BLOCK_BELL.value(), 1.4F, 0.9F);
      }

      /** Whatever ends it early, a stagger or its death, puts the lamp out. */
      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         GateC8.Journey j = this.journey();
         if (j != null && j.shows == this && this.act() != STOP) {
            this.dark(j);
         }
      }

      @Override
      public void remove(RemovalReason reason) {
         if (!this.level().isClientSide && this.journey() != null && this.journey().shows == this) {
            this.dark(this.journey());
         }
         super.remove(reason);
      }

      @Override
      public void die(DamageSource source) {
         if (this.journey() != null && this.journey().shows == this) {
            this.dark(this.journey());
         }
         super.die(source);
      }

      private void dark(GateC8.Journey j) {
         j.shows = null;
         j.redTo = Math.min(j.redTo, j.stage.age);
      }

      @Override
      protected void goes(ServerLevel level, ServerPlayer hunter, double distance) {
         GateC8.Journey j = this.journey();
         if (this.gap <= 0) {
            if (distance < 3.2 && this.may()) {
               this.act(BLADE);
               return;
            }
            if (j != null && j.shows == null && j.stage.age > j.redTo + 160 && this.ready(STOP) && distance < SEES - 1 && this.hasLineOfSight(hunter)) {
               this.again(STOP, 320);
               j.shows = this;
               this.act(STOP);
               return;
            }
            if (this.may() && distance > 5 && distance < 14 && this.ready(CAPS) && this.hasLineOfSight(hunter)) {
               this.again(CAPS, 150);
               this.act(CAPS);
               return;
            }
         }
         if (distance < 6.5 && this.random.nextInt(3) > 0) {
            // it keeps off, behind the others
            Vec3 away = this.position().subtract(hunter.position()).multiply(1, 0, 1).normalize();
            if (this.firm(away, 2.5) && this.getNavigation().isDone()) {
               this.getNavigation().moveTo(this.getX() + away.x * 4, this.getY(), this.getZ() + away.z * 4, this.pace());
            }
            this.face(hunter.getX(), hunter.getZ(), 14);
         } else {
            this.stalk(hunter, 9.5, this.pace());
         }
      }

      @Override
      protected void deed(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case STOP -> this.stop(level, hunter);
            case CAPS -> this.caps(level, hunter);
            case BLADE -> {
               if (this.age < 12 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 12);
               }
               if (this.age == 1) {
                  this.voice(SoundEvents.CHAIN_PLACE, 1.4F, 0.8F);
               }
               if (this.age == 14) {
                  this.voice(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.8F);
                  this.voice(SoundEvents.ANVIL_PLACE, 0.8F, 1.3F);
                  this.blow(3.2, 70, 0.9F, 3, null);
                  if (this.parried) {
                     this.open(36);
                     return;
                  }
               }
               if (this.age >= 30) {
                  this.done(40);
               }
            }
            default -> this.done(10);
         }
      }

      private void stop(ServerLevel level, ServerPlayer hunter) {
         GateC8.Journey j = this.journey();
         if (j == null || j.shows != this) {
            this.done(20);
            return;
         }
         this.getNavigation().stop();
         if (this.age < WARNS && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 8);
         }
         if (this.age <= WARNS && this.age % 7 == 1) {
            this.voice(SoundEvents.BELL_BLOCK, 2.4F, 1.6F);
         }
         if (this.age == 1) {
            j.redFrom = j.stage.age + WARNS;
            j.redTo = j.redFrom + LASTS;
            this.stood.clear();
         }
         Vec3 lamp = this.position().add(0, 2.75, 0).add(GateA3Creature.way(this.getYRot()).scale(0.4));
         if (this.age > 10 && this.age < WARNS + LASTS && this.age % 4 == 0) {
            circle(level, this.getX(), this.getY() + 0.15, this.getZ(), SEES, WARN, 40);
         }
         if (this.age >= WARNS && this.age < WARNS + LASTS) {
            if (this.age == WARNS) {
               this.voice(SoundEvents.ANVIL_PLACE, 1.6F, 0.7F);
               this.voice(SoundEvents.NOTE_BLOCK_BIT.value(), 2.0F, 0.5F);
            }
            for (ServerPlayer one : this.hunters(SEES)) {
               Vec3 was = this.stood.put(one, one.position());
               // a blow or a fall that moves them is no fault of theirs
               boolean own = one.hurtTime == 0 && one.onGround();
               if (was == null || !own || this.age < WARNS + 5 || one.position().subtract(was).horizontalDistance() < 0.07 || !this.hasLineOfSight(one)) {
                  continue;
               }
               if (this.tickCount - this.struck.getOrDefault(one, -100) >= 14) {
                  this.struck.put(one, this.tickCount);
                  if (this.burnt(one, 0.5F)) {
                     this.voice(SoundEvents.FIRECHARGE_USE, 1.6F, 1.4F);
                  }
                  Vec3 to = one.position().add(0, 1, 0).subtract(lamp);
                  for (int i = 0; i <= 12; i++) {
                     Vec3 at = lamp.add(to.scale(i / 12.0));
                     level.sendParticles(new net.minecraft.core.particles.DustParticleOptions(Vec3.fromRGB24(WARN).toVector3f(), 1.4F), at.x, at.y, at.z, 1, 0, 0, 0, 0);
                  }
               }
            }
         }
         if (this.age == WARNS + LASTS) {
            j.greenTo = j.stage.age + 100;
            this.voice(SoundEvents.NOTE_BLOCK_BELL.value(), 2.4F, 1.4F);
            this.voice(SoundEvents.CHAIN_PLACE, 1.4F, 0.8F);
         }
         if (this.age >= WARNS + LASTS + 14) {
            j.shows = null;
            this.done(50);
         }
      }

      private void caps(ServerLevel level, ServerPlayer hunter) {
         if (this.age < 10 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 14);
         }
         if (this.age == 1) {
            this.voice(SoundEvents.TNT_PRIMED, 1.0F, 1.4F);
         }
         if (this.age == 10 && hunter != null && this.gate() != null) {
            GateStage gate = this.gate();
            this.voice(SoundEvents.SNOWBALL_THROW, 1.4F, 0.7F);
            double turn = this.random.nextDouble() * 360;
            double hx = gate.x(hunter.getX()), hz = gate.z(hunter.getZ()), y = GateA3Creature.ground(level, hunter.getX(), hunter.getY(), hunter.getZ(), 4);
            if (Double.isNaN(y)) {
               y = hunter.getY();
            }
            for (int i = 0; i < 3; i++) {
               double a = Math.toRadians(turn + i * 120), x = Math.clamp(hx + (i == 0 ? 0 : Math.cos(a) * 2.6), -5.6, 5.6), z = hz + (i == 0 ? 0 : Math.sin(a) * 2.6), fy = y;
               Vec3 at = gate.world(x, 0, z);
               gate.prop("caps", x, gate.y(y), z, i * 50, i).passing(24 + i * 4);
               this.mark(at.x, y + 0.1, at.z, 1.05, 22 + i * 4, 0.7F, WARN, () -> {
                  level.playSound(null, at.x, fy, at.z, SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.HOSTILE, 2.0F, 0.7F);
                  level.sendParticles(ParticleTypes.EXPLOSION, at.x, fy + 0.4, at.z, 1, 0, 0, 0, 0);
               });
            }
         }
         if (this.age >= 30) {
            this.done(40);
         }
      }
   }
}
