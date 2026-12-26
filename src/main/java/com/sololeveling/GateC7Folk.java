package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The five kinds who live on the Giant's Table (docs/gates/c7-giants-table.md, section 6). */
public final class GateC7Folk {
   private GateC7Folk() {
   }

   // ---------------------------------------------------------------- the Nibbler

   /** A mouse with a crumb in its cheek. It runs round to the back and bites, and in the light it does not stay. */
   public static final class Nibbler extends GateC7Rat {
      public static final int NIP = FIRST, JUMP = FIRST + 1, FLED = FIRST + 2;
      private double slot;
      private Vec3 way = Vec3.ZERO;
      private boolean bit;

      public Nibbler(EntityType<? extends Nibbler> type, Level level) {
         super(type, level);
         this.slot = this.random.nextDouble() * 100 - 50;
      }

      @Override
      public String shape() {
         return "nibbler";
      }

      @Override
      protected float pitch() {
         return 1.7F;
      }

      @Override
      protected int waking() {
         return 14;
      }

      @Override
      protected void hunt(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gap > 0 && !this.bold()) {
            // out of reach, round and round
            if (this.random.nextInt(60) == 0) {
               this.round = -this.round;
            }
            this.slot += this.round * 2.2;
            this.about(hunter, this.slot, 6, 1.25);
            return;
         }
         if (this.gap <= 0 && distance < 2.3 && Math.abs(hunter.getY() - this.getY()) < 1.8) {
            if (this.may()) {
               this.act(NIP);
            }
            return;
         }
         if (this.gap <= 0 && this.ready(JUMP) && distance > 3 && distance < 5.4 && this.hasLineOfSight(hunter) && this.may()) {
            this.again(JUMP, 110);
            this.act(JUMP);
            return;
         }
         // to the back of whoever it hunts, and in
         double off = Math.clamp(this.slot, -50, 50);
         if (this.about(hunter, this.bold() ? 0 : off, 1.5, 1.35)) {
            this.face(hunter.getX(), hunter.getZ(), 25);
         }
      }

      @Override
      protected void deed(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case NIP -> {
               if (this.age == 1) {
                  this.voice(SoundEvents.RABBIT_ATTACK, 0.8F);
               }
               if (this.age < 9 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 18);
               }
               if (this.age == 11) {
                  this.dash(this.look(), 1, 0.08);
               }
               if (this.age == 12) {
                  this.blow(2.0, 80, 0.5F, 2, null);
                  if (this.parried) {
                     this.open(40);
                     return;
                  }
               }
               if (this.age >= 19) {
                  this.slot = this.random.nextDouble() * 200 - 100;
                  this.rest(45);
               }
            }
            case JUMP -> {
               if (this.age == 1) {
                  this.bit = false;
                  this.voice(SoundEvents.FOX_AGGRO, 0.8F);
               }
               if (this.age < 12 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 20);
                  this.way = this.look();
               }
               if (this.age == 16) {
                  this.dash(this.way, 5, 0.34);
                  this.voice(SoundEvents.RABBIT_JUMP, 1.0F);
               }
               if (this.age > 16 && this.age < 28 && !this.bit) {
                  for (ServerPlayer one : this.hunters(3)) {
                     if (one.getBoundingBox().inflate(0.35).intersects(this.getBoundingBox())) {
                        this.bit = true;
                        if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.6F))) {
                           Fight.throwBack(one, this.getX() - this.way.x, this.getZ() - this.way.z, 2.5, 0.3);
                        }
                        break;
                     }
                  }
                  if (this.parried) {
                     this.setDeltaMovement(this.way.scale(-0.4).add(0, 0.25, 0));
                     this.open(40);
                     return;
                  }
               }
               if (this.age >= 28) {
                  // missed: it slides on its belly
                  if (this.bit) {
                     this.rest(70);
                  } else {
                     this.open(25);
                  }
               }
            }
            case FLED -> {
               // the court, let off its string: away, and it comes back later
               if (this.age == 1) {
                  this.voice(SoundEvents.RABBIT_HURT, 1.0F);
               }
               this.to(this.getX() + this.way.x * 6, this.getZ() + this.way.z * 6, 1.6);
               if (this.age >= 50) {
                  this.done(20);
               }
            }
            default -> this.done(10);
         }
      }

      /** Runs off this way first. */
      void off(double yaw) {
         this.way = GateA3Creature.way(yaw);
         this.act(FLED);
      }

      private Vec3 look() {
         return GateA3Creature.way(this.getYRot());
      }
   }

   // ---------------------------------------------------------------- the Thimble

   /** Helm, button and pin. From the front the button stops seven tenths of a blow. It stands before those who shoot. */
   public static final class Thimble extends GateC7Rat {
      public static final int PIN = FIRST, BUTTON = FIRST + 1;

      public Thimble(EntityType<? extends Thimble> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "thimble";
      }

      @Override
      protected float pitch() {
         return 0.85F;
      }

      /** The button is up: not while it is dazzled, open or staggered. */
      public boolean guards() {
         return !this.asleep() && this.act() != COWER && this.act() != OPEN && this.act() != REEL;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (!this.level().isClientSide && this.guards() && source.getEntity() != null) {
            Vec3 from = source.getDirectEntity() != null ? source.getDirectEntity().position() : source.getEntity().position();
            Vec3 to = from.subtract(this.position()), look = GateA3Creature.way(this.getYRot());
            if (to.horizontalDistance() > 0.1 && (to.x * look.x + to.z * look.z) / to.horizontalDistance() > 0.42) {
               amount *= 0.3F;
               this.level().playSound(null, this.getX(), this.getY() + 1, this.getZ(), SoundEvents.SHIELD_BLOCK, net.minecraft.sounds.SoundSource.HOSTILE, 0.8F, 1.5F);
               ((ServerLevel)this.level()).sendParticles(ParticleTypes.CRIT, this.getX() + look.x * 0.8, this.getY() + 0.9, this.getZ() + look.z * 0.8, 5, 0.2, 0.2, 0.2, 0.1);
            }
         }
         return super.hurt(source, amount);
      }

      @Override
      protected void hunt(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean level1 = Math.abs(hunter.getY() - this.getY()) < 2.2;
         if (this.gap <= 0 && level1 && distance < 2.6 && this.ready(BUTTON) && this.may()) {
            this.again(BUTTON, 130);
            this.act(BUTTON);
            return;
         }
         if (this.gap <= 0 && level1 && distance < 3.8 && this.off(hunter) < 40 && this.may()) {
            this.act(PIN);
            return;
         }
         FloorMob ward = null;
         for (Straw one : level.getEntitiesOfClass(Straw.class, this.getBoundingBox().inflate(16), m -> m.isAlive() && !m.asleep())) {
            if (ward == null || one.distanceToSqr(this) < ward.distanceToSqr(this)) {
               ward = one;
            }
         }
         if (ward != null && distance > 4.5) {
            // before the one who shoots, three steps towards the hunter
            Vec3 to = hunter.position().subtract(ward.position());
            double l = Math.max(0.1, to.horizontalDistance());
            if (this.to(ward.getX() + to.x / l * Math.min(4, l * 0.5), ward.getZ() + to.z / l * Math.min(4, l * 0.5), 1.1)) {
               this.getNavigation().stop();
               this.face(hunter.getX(), hunter.getZ(), 9);
            }
            return;
         }
         this.stalk(hunter, 2.9, 1.0);
      }

      @Override
      protected void deed(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         boolean pin = act == PIN;
         if (this.age == 1) {
            this.sound(pin ? SoundEvents.CHAIN_STEP : SoundEvents.ANVIL_STEP, 1.0F, pin ? 1.6F : 1.3F);
         }
         if (!pin && (this.age == 5 || this.age == 11)) {
            this.sound(SoundEvents.WOOL_STEP, 1.6F, 0.6F);
            level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.1, this.getZ(), 4, 0.3, 0, 0.3, 0.02);
         }
         if (hunter != null && this.age < (pin ? 10 : 12)) {
            this.face(hunter.getX(), hunter.getZ(), 10);
         }
         if (pin && this.age == 14) {
            this.sound(SoundEvents.TRIDENT_THROW.value(), 0.7F, 1.7F);
            this.dash(GateA3Creature.way(this.getYRot()), 1, 0);
            this.blow(3.8, 40, 0.8F, 3, Wounds.Kind.BLEED);
            if (this.parried) {
               this.open(30);
               return;
            }
         }
         if (!pin && this.age == 16) {
            this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.0F, 1.0F);
            this.dash(GateA3Creature.way(this.getYRot()), 1.4, 0.05);
            this.blow(2.8, 110, 0.6F, 4, null);
            if (this.parried) {
               this.open(50);
               return;
            }
         }
         if (this.age >= (pin ? 24 : 28)) {
            this.rest(pin ? 40 : 60);
         }
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.FOX_HURT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.FOX_DEATH;
      }
   }

   // ---------------------------------------------------------------- the Straw

   /** It shoots peas through a drinking straw, from afar, and never twice from one place. */
   public static final class Straw extends GateC7Rat {
      public static final int PEA = FIRST, PODFUL = FIRST + 1, HOP = FIRST + 2;
      private Vec3 aim = Vec3.ZERO;
      private final Vec3[] three = new Vec3[3];
      private double side = 70;

      public Straw(EntityType<? extends Straw> type, Level level) {
         super(type, level);
         this.side = this.random.nextDouble() * 200 - 100;
      }

      @Override
      public String shape() {
         return "straw";
      }

      @Override
      protected float pitch() {
         return 1.3F;
      }

      @Override
      protected void hunt(ServerLevel level, ServerPlayer hunter, double distance) {
         if (distance < 5 && this.ready(HOP)) {
            Vec3 back = this.position().subtract(hunter.position()).multiply(1, 0, 1).normalize();
            if (free(this, back, 5) > 2.5) {
               this.again(HOP, 160);
               this.aim = back;
               this.act(HOP);
               return;
            }
         }
         boolean clear = this.hasLineOfSight(hunter);
         if (this.gap <= 0 && clear && distance < 18 && this.may()) {
            this.face(hunter.getX(), hunter.getZ(), 40);
            if (this.ready(PODFUL) && this.heavy() && distance > 5) {
               this.again(PODFUL, 260);
               this.act(PODFUL);
            } else {
               this.act(PEA);
            }
            return;
         }
         if (!clear || distance > 15 || distance < 8 || this.gap > 20) {
            this.about(hunter, this.side, clear ? 11.5 : 8, 1.1);
         } else {
            this.getNavigation().stop();
            this.face(hunter.getX(), hunter.getZ(), 14);
         }
      }

      private Vec3 mouth() {
         Vec3 look = GateA3Creature.way(this.getYRot());
         return new Vec3(this.getX() + look.x * 1.9, this.getEyeY() + 0.35, this.getZ() + look.z * 1.9);
      }

      private void pea(ServerLevel level, Vec3 at, float power) {
         Fight.hurl(this, this.mouth(), at, Blocks.LIME_CONCRETE.defaultBlockState(), 0.36F, this.power(power), 1.2);
         this.sound(SoundEvents.CHICKEN_EGG, 1.2F, 1.5F);
         Vec3 m = this.mouth();
         level.sendParticles(ParticleTypes.POOF, m.x, m.y, m.z, 3, 0.05, 0.05, 0.05, 0.03);
      }

      @Override
      protected void deed(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case PEA -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.PLAYER_BREATH, 0.8F, 1.8F);
               }
               if (this.age <= 10 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 14);
                  this.aim = hunter.position();
               }
               if (this.age == 14) {
                  this.pea(level, this.aim, 0.7F);
               }
               if (this.age >= 22) {
                  this.side = this.random.nextDouble() * 240 - 120;
                  this.rest(50);
               }
            }
            case PODFUL -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.PLAYER_BREATH, 1.2F, 1.2F);
                  if (hunter == null) {
                     this.done(20);
                     return;
                  }
                  Vec3 to = hunter.position().subtract(this.position()).multiply(1, 0, 1).normalize();
                  for (int i = 0; i < 3; i++) {
                     this.three[i] = hunter.position().add(-to.z * (i - 1) * 3, 0, to.x * (i - 1) * 3);
                  }
               }
               if (this.three[1] == null) {
                  this.done(20);
                  return;
               }
               this.face(this.three[1].x, this.three[1].z, 10);
               if (this.age % 3 == 0 && this.age < 34) {
                  for (Vec3 one : this.three) {
                     circle(level, one.x, one.y + 0.15, one.z, 1.2, WARN, 12);
                  }
               }
               if (this.age == 24 || this.age == 27 || this.age == 30) {
                  this.pea(level, this.three[(this.age - 24) / 3], 0.5F);
               }
               if (this.age >= 40) {
                  this.side = this.random.nextDouble() * 240 - 120;
                  this.rest(60);
               }
            }
            case HOP -> {
               if (this.age == 1) {
                  this.dash(this.aim, 5, 0.36);
                  this.voice(SoundEvents.RABBIT_JUMP, 1.0F);
               }
               if (this.age >= 14) {
                  this.done(Math.max(this.gap, 8));
               }
            }
            default -> this.done(10);
         }
      }
   }

   // ---------------------------------------------------------------- the Underling

   /**
    * It lives under the cloth. {@link #form} 2 is a lump that runs; 1 is the rat, up through the linen or walking. It cannot
    * come up through china, silver, wood, biscuit or bread.
    */
   public static final class Underling extends GateC7Rat {
      public static final int UP = FIRST, BITE = FIRST + 1, DOWN = FIRST + 2;
      /** A flag: it sits in its hole, so its legs are not seen. */
      public static final int HOLE = 1;
      private Vec3 spot = Vec3.ZERO;
      private int waits, above;

      public Underling(EntityType<? extends Underling> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "underling";
      }

      @Override
      protected float pitch() {
         return 0.7F;
      }

      @Override
      protected EntityDimensions getDefaultDimensions(Pose pose) {
         return this.form() == 2 ? EntityDimensions.scalable(1.0F, 0.6F).withEyeHeight(0.5F) : super.getDefaultDimensions(pose);
      }

      public boolean under() {
         return this.form() == 2;
      }

      /** Where it waits from the start. */
      void dive() {
         this.form(2);
         this.flag(HOLE, false);
         this.waits = 0;
      }

      private void rise(boolean hole) {
         this.form(1);
         this.flag(HOLE, hole);
         this.above = 0;
      }

      private boolean soft(double x, double z) {
         double y = GateA3Creature.ground(this.level(), x, this.getY(), z, 2);
         return !Double.isNaN(y) && Math.abs(y - this.getY()) < 1.2 && GateC7Place.soft(this.level(), x, y, z);
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         return super.hurt(source, this.under() ? amount / 3 : amount);
      }

      @Override
      protected boolean canReel() {
         return !this.under() && super.canReel();
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.under() && !this.asleep() && this.getDeltaMovement().horizontalDistanceSqr() > 0.002 && this.tickCount % 5 == 0) {
            this.sound(SoundEvents.WOOL_HIT, 0.8F, 0.6F);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.WHITE_WOOL.defaultBlockState()), this.getX(), this.getY() + 0.1, this.getZ(), 3, 0.4, 0, 0.4, 0.02);
         }
      }

      @Override
      protected void hunt(ServerLevel level, ServerPlayer hunter, double distance) {
         if (!this.under()) {
            this.above++;
            if (this.flag(HOLE)) {
               if (this.gap <= 0 && distance < 2.8 && Math.abs(hunter.getY() - this.getY()) < 2) {
                  this.act(BITE);
               } else if (this.above > 50) {
                  this.act(DOWN);
               } else {
                  this.face(hunter.getX(), hunter.getZ(), 8);
               }
               return;
            }
            if (this.gap <= 0 && distance < 2.6 && this.may() && Math.abs(hunter.getY() - this.getY()) < 2) {
               this.act(BITE);
            } else if (this.above > 120 && this.soft(this.getX(), this.getZ()) && this.soft(hunter.getX(), hunter.getZ())) {
               this.act(DOWN);
            } else {
               this.stalk(hunter, 2.0, 0.95);
            }
            return;
         }
         if (!this.soft(this.getX(), this.getZ())) {
            // pushed or put on hard ground: it cannot stay under
            if (++this.waits > 12) {
               this.rise(false);
            }
         }
         boolean at = this.soft(hunter.getX(), hunter.getZ()) && Math.abs(hunter.getY() - this.getY()) < 2;
         if (at && distance < 3 && this.gap <= 0 && this.heavy() && this.may()) {
            this.waits = 0;
            this.act(UP);
            return;
         }
         Vec3 to = hunter.position().subtract(this.position());
         double l = Math.max(0.1, to.horizontalDistance()), far = 0;
         while (far < Math.min(l, 9) && this.soft(this.getX() + to.x / l * (far + 0.6), this.getZ() + to.z / l * (far + 0.6))) {
            far += 0.6;
         }
         if (far > 1 || at) {
            this.waits = at ? 0 : this.waits + 1;
            double go = at ? l : far;
            this.to(this.getX() + to.x / l * go, this.getZ() + to.z / l * go, 1.15);
         } else {
            // round the edge of what it cannot get through
            this.waits++;
            double x = -to.z / l * this.round, z = to.x / l * this.round;
            if (this.soft(this.getX() + x * 2, this.getZ() + z * 2)) {
               this.to(this.getX() + x * 2, this.getZ() + z * 2, 0.9);
            } else if (this.tickCount % 10 == 0) {
               this.round = -this.round;
               this.getNavigation().stop();
            }
         }
         if (this.waits > 160) {
            this.rise(false);
            this.voice(SoundEvents.SILVERFISH_AMBIENT, 1.0F);
         }
      }

      @Override
      protected void deed(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case UP -> {
               if (this.age == 1) {
                  Vec3 at = hunter == null ? this.position() : hunter.position();
                  double y = GateA3Creature.ground(level, at.x, this.getY(), at.z, 3);
                  this.spot = new Vec3(at.x, Double.isNaN(y) ? this.getY() : y, at.z);
                  this.markExactly(this.spot.x, this.spot.y, this.spot.z, 1.8, 21, 0, WARN, null);
                  this.sound(SoundEvents.WOOL_BREAK, 1.6F, 0.5F);
               }
               if (this.age <= 12) {
                  double k = 1.0 / (13 - this.age);
                  this.setPos(this.getX() + (this.spot.x - this.getX()) * k, this.getY() + (this.spot.y - this.getY()) * k, this.getZ() + (this.spot.z - this.getZ()) * k);
                  this.setDeltaMovement(Vec3.ZERO);
               }
               if (this.age == 14) {
                  this.sound(SoundEvents.SILVERFISH_AMBIENT, 1.2F, 0.6F);
               }
               if (this.age == 22) {
                  this.rise(true);
                  this.sound(SoundEvents.SHEEP_SHEAR, 1.4F, 0.6F);
                  level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.WHITE_WOOL.defaultBlockState()), this.getX(), this.getY() + 0.4, this.getZ(), 40, 0.9, 0.4, 0.9, 0.1);
                  for (ServerPlayer one : this.hunters(5)) {
                     if (flat(this.spot.x, this.spot.z, one) <= 1.9 && Math.abs(one.getY() - this.spot.y) < 1.4 && this.burnt(one, 1.0F)) {
                        Fight.throwBack(one, this.spot.x, this.spot.z, 3, 0.75);
                     }
                  }
               }
               if (this.age >= 26) {
                  // it sits there, out of its hole
                  this.open(46);
               }
            }
            case BITE -> {
               if (this.age == 1) {
                  this.voice(SoundEvents.FOX_AGGRO, 1.0F);
               }
               if (this.age < 9 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 14);
               }
               if (this.age == 13) {
                  this.sound(SoundEvents.FOX_BITE, 1.0F, 0.7F);
                  if (!this.flag(HOLE)) {
                     this.dash(GateA3Creature.way(this.getYRot()), 0.8, 0);
                  }
                  this.blow(2.6, 100, 0.7F, 3, Wounds.Kind.VENOM);
                  if (this.parried) {
                     this.above = Math.min(this.above, 10);
                     this.open(40);
                     return;
                  }
               }
               if (this.age >= 21) {
                  this.rest(30);
               }
            }
            case DOWN -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.WOOL_PLACE, 1.4F, 0.6F);
               }
               if (this.age >= 16) {
                  this.dive();
                  this.rest(40);
               }
            }
            default -> this.done(10);
         }
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return this.under() ? SoundEvents.WOOL_HIT : SoundEvents.SILVERFISH_HURT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.SILVERFISH_DEATH;
      }
   }

   // ---------------------------------------------------------------- the Corkscrew

   /** An elite: a black rat in an eggshell with a corkscrew for a lance. In along a line, and out again; what it misses it is stuck in. */
   public static final class Corkscrew extends GateC7Rat {
      public static final int JAB = FIRST, DRILL = FIRST + 1, BOTTLE = FIRST + 2;
      /** Flags for its art: the screw turns; it is stuck in the ground; it runs. */
      public static final int SPINS = 1, STUCK = 2, RUNS = 3;
      private final Set<Integer> hit = new HashSet<>();
      private Vec3 way = Vec3.ZERO, from = Vec3.ZERO, land = Vec3.ZERO;
      private double lane;

      public Corkscrew(EntityType<? extends Corkscrew> type, Level level) {
         super(type, level, BossEvent.BossBarColor.RED);
      }

      @Override
      public String shape() {
         return "corkscrew";
      }

      @Override
      protected float pitch() {
         return 0.6F;
      }

      @Override
      protected int waking() {
         return 34;
      }

      @Override
      protected double throwing() {
         return 5.0;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         int act = this.act();
         if (act != DRILL && act != BOTTLE && act != JAB) {
            this.flag(SPINS, false);
            this.flag(RUNS, false);
            this.setNoGravity(false);
         }
         if (act != OPEN) {
            this.flag(STUCK, false);
         }
         if (this.flag(SPINS) && this.tickCount % 3 == 0) {
            this.sound(SoundEvents.GRINDSTONE_USE, 0.35F, 1.7F);
         }
      }

      @Override
      protected void hunt(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean flat = Math.abs(hunter.getY() - this.getY()) < 2.5, clear = this.hasLineOfSight(hunter);
         if (this.gap <= 0 && flat && distance < 4.2 && this.may()) {
            this.act(JAB);
            return;
         }
         if (this.gap <= 0 && clear && this.heavy() && this.may()) {
            if (flat && distance > 5 && distance < 13 && this.ready(DRILL)) {
               this.way = hunter.position().subtract(this.position()).multiply(1, 0, 1).normalize();
               if (this.line(this.way) > Math.min(distance, 6)) {
                  this.again(DRILL, 150);
                  this.act(DRILL);
                  return;
               }
            }
            if (distance > 4 && distance < 14 && this.ready(BOTTLE)) {
               double y = GateA3Creature.ground(level, hunter.getX(), hunter.getY(), hunter.getZ(), 3);
               if (!Double.isNaN(y)) {
                  this.again(BOTTLE, 200);
                  this.act(BOTTLE);
                  return;
               }
            }
         }
         if (this.gap > 14 && distance < 7) {
            // out again
            this.about(hunter, 180 + 50 * this.round, 10, 1.2);
         } else if (distance > 10 || !clear || this.gap <= 0) {
            this.stalk(hunter, 3.4, 1.15);
         } else {
            this.about(hunter, 180 + 70 * this.round, 9.5, 1.0);
         }
      }

      /** How long the lane may be this way: over firm ground, and in a hold never into what is defended. */
      private double line(Vec3 way) {
         double most = 14;
         GateStage gate = this.gate();
         if (gate != null && gate.clear == GateRoll.Clear.HOLD) {
            Vec3 cake = gate.world(0, 0, 24).subtract(this.position());
            double along = cake.x * way.x + cake.z * way.z, off = Math.abs(cake.x * way.z - cake.z * way.x);
            if (along > 0 && off < 3.2) {
               most = Math.min(most, Math.max(0, along - 3.5));
            }
         }
         return free(this, way, most);
      }

      private void stuck(int ticks) {
         this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
         this.flag(SPINS, false);
         this.flag(RUNS, false);
         this.open(ticks);
         this.flag(STUCK, true);
         this.sound(SoundEvents.TRIDENT_HIT_GROUND, 1.4F, 0.7F);
      }

      @Override
      protected void deed(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case JAB -> {
               if (this.age == 1 || this.age == 19) {
                  this.sound(SoundEvents.CHAIN_PLACE, 1.0F, 1.3F);
               }
               if (hunter != null && (this.age < 11 || this.age > 16 && this.age < 28)) {
                  this.face(hunter.getX(), hunter.getZ(), 12);
               }
               if (this.age == 14 || this.age == 32) {
                  this.dash(GateA3Creature.way(this.getYRot()), 1.2, 0);
                  this.sound(SoundEvents.TRIDENT_THROW.value(), 1.0F, 1.2F);
                  this.blow(4.2, 50, 0.6F, 3, Wounds.Kind.BLEED);
                  if (this.parried) {
                     this.open(36);
                     return;
                  }
               }
               if (this.age >= 42) {
                  this.rest(45);
               }
            }
            case DRILL -> {
               if (this.age == 1) {
                  this.hit.clear();
                  this.flag(SPINS, true);
                  this.sound(SoundEvents.RAVAGER_STEP, 1.0F, 1.4F);
               }
               if (this.age < 12 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 14);
                  this.way = GateA3Creature.way(this.getYRot());
                  this.lane = this.line(this.way);
               }
               if (this.age < 24) {
                  if (this.age % 4 == 0 && this.age >= 4) {
                     GateA3Creature.lane(level, this.position(), this.way.x, this.way.z, this.lane, 2.2, WARN);
                  }
                  return;
               }
               if (this.age == 24) {
                  this.from = this.position();
                  this.flag(RUNS, true);
                  this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 1.2F, 1.2F);
               }
               double gone = this.position().subtract(this.from).horizontalDistance();
               if (this.age < 46 && gone < this.lane && !(this.age > 27 && this.horizontalCollision)) {
                  this.setDeltaMovement(this.way.x * 1.0, this.onGround() ? -0.08 : -0.25, this.way.z * 1.0);
                  this.hasImpulse = true;
                  level.sendParticles(ParticleTypes.CRIT, this.getX() + this.way.x * 2, this.getY() + 1.2, this.getZ() + this.way.z * 2, 3, 0.2, 0.2, 0.2, 0.1);
                  for (ServerPlayer one : this.hunters(6)) {
                     Vec3 to = one.position().subtract(this.position());
                     double along = to.x * this.way.x + to.z * this.way.z, off = Math.abs(to.x * this.way.z - to.z * this.way.x);
                     if (along > -0.6 && along < 3.2 && off < 1.3 && Math.abs(to.y) < 2.4 && this.hit.add(one.getId())) {
                        if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.3F))) {
                           Fight.throwBack(one, this.getX() - this.way.x * 2, this.getZ() - this.way.z * 2, 5, 0.45);
                        }
                        if (this.parried) {
                           // spun round by its own screw
                           this.setDeltaMovement(Vec3.ZERO);
                           this.flag(SPINS, false);
                           this.flag(RUNS, false);
                           this.open(60);
                           return;
                        }
                     }
                  }
                  return;
               }
               this.stuck(50);
            }
            case BOTTLE -> {
               if (this.age == 1) {
                  this.flag(SPINS, true);
                  this.sound(SoundEvents.CHAIN_PLACE, 1.4F, 0.6F);
               }
               if (this.age < 6 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 30);
               }
               if (this.age == 6) {
                  Vec3 at = hunter == null ? this.position() : hunter.position();
                  double y = GateA3Creature.ground(level, at.x, at.y, at.z, 3);
                  this.land = Double.isNaN(y) ? this.position() : new Vec3(at.x, y, at.z);
                  this.markExactly(this.land.x, this.land.y, this.land.z, 2.6, 22, 1.4F, WARN, () -> {
                     for (ServerPlayer one : this.hunters(4)) {
                        if (flat(this.land.x, this.land.z, one) < 1.4) {
                           Wounds.add(one, Wounds.Kind.DENT, this, 1);
                        }
                     }
                  });
               }
               if (this.age == 14) {
                  this.from = this.position();
                  this.setNoGravity(true);
                  this.sound(SoundEvents.BREEZE_JUMP, 1.4F, 0.8F);
               }
               if (this.age >= 14 && this.age <= 28) {
                  double k = (this.age - 14) / 14.0;
                  this.setDeltaMovement(Vec3.ZERO);
                  this.setPos(this.from.x + (this.land.x - this.from.x) * k, this.from.y + (this.land.y - this.from.y) * k + 6.5 * 4 * k * (1 - k), this.from.z + (this.land.z - this.from.z) * k);
                  this.fallDistance = 0;
               }
               if (this.age >= 29) {
                  this.setNoGravity(false);
                  this.stuck(45);
               }
            }
            default -> this.done(10);
         }
      }

      @Override
      protected int dying() {
         return 34;
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.TURTLE_EGG_CRACK;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.TURTLE_EGG_BREAK;
      }
   }
}
