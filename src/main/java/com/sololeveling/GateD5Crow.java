package com.sololeveling;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** What the court's officers have in common: turns are taken, a mistake leaves them open, and nothing that shines is ever let lie. */
public abstract class GateD5Crow extends FloorMob {
   /** Stands or lies open after a mistake of its own. Out of the way of the creatures' own numbers. */
   public static final int OPEN = FIRST + 31;
   static final int WARN = 0xFF3B30;
   private final int[] ready = new int[16];
   private int openFor;
   private double goX, goZ;
   private int going;
   protected int round;
   /** A hunter has parried it in this move. */
   protected boolean parried;

   protected GateD5Crow(EntityType<? extends GateD5Crow> type, Level level) {
      super(type, level);
      this.round = this.random.nextBoolean() ? 1 : -1;
   }

   /** One tick of an attack of its own. */
   protected abstract void deed(ServerLevel level, int act);

   protected float pitch() {
      return 0.7F;
   }

   protected final GateStage gate() {
      return this.stage instanceof GateStage gate ? gate : null;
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
      for (GateD5Crow one : this.level().getEntitiesOfClass(GateD5Crow.class, this.getBoundingBox().inflate(28), m -> m != this && m.isAlive())) {
         if (one.act() >= FIRST && one.act() < FIRST + 4) {
            now++;
         }
      }
      return now < 1 + (gate == null ? 1 : gate.party);
   }

   protected final void open(int ticks) {
      this.openFor = ticks;
      this.act(OPEN);
   }

   /** Every tick of standing open. */
   protected void opened(ServerLevel level) {
   }

   @Override
   protected final void attack(ServerLevel level, int act) {
      if (act == OPEN) {
         this.opened(level);
         if (this.age % 6 == 1) {
            GateD5.stars(level, this);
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

   protected final void voice(SoundEvent sound, float volume) {
      this.level().playSound(null, this.getX(), this.getY() + 0.5, this.getZ(), sound, SoundSource.HOSTILE, volume, this.pitch() * (0.94F + this.random.nextFloat() * 0.12F));
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.PARROT_HURT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.PARROT_DEATH;
   }

   @Override
   public float getVoicePitch() {
      return this.pitch();
   }

   /** Goes to a place if there is ground; true once it is there. */
   protected final boolean to(double x, double z, double speed) {
      if (Math.hypot(x - this.getX(), z - this.getZ()) < 0.9) {
         return true;
      }
      if (--this.going <= 0 || Math.hypot(x - this.goX, z - this.goZ) > 2.5 && this.going < 6 || this.getNavigation().isDone()) {
         this.goX = x;
         this.goZ = z;
         this.going = 10;
         double y = GateA3Creature.ground(this.level(), x, this.getY(), z, 4);
         if (Double.isNaN(y) || !this.getNavigation().moveTo(x, y, z, speed)) {
            this.round = -this.round;
         }
      }
      return false;
   }

   /** A blow before it, at everybody in reach: throws so far and leaves a wound. How many were hurt. */
   static int blow(FloorMob mob, List<ServerPlayer> hunters, float amount, double reach, float arc, double blocks, Wounds.Kind wound) {
      int hit = 0;
      for (ServerPlayer player : hunters) {
         double x = player.getX() - mob.getX(), z = player.getZ() - mob.getZ();
         float off = Math.abs(net.minecraft.util.Mth.wrapDegrees((float)Math.toDegrees(net.minecraft.util.Mth.atan2(z, x)) - 90.0F - mob.getYRot()));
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

   /** Throws itself forward by about so many blocks, but never over an edge. */
   protected final void dash(double blocks, double up) {
      Vec3 way = GateA3Creature.way(this.getYRot()), next = this.position().add(way.scale(blocks));
      if (!Double.isNaN(GateA3Creature.ground(this.level(), next.x, this.getY(), next.z, 3))) {
         this.setDeltaMovement(way.x * blocks * 0.2, up, way.z * blocks * 0.2);
         this.hasImpulse = true;
      }
   }

   // ---------------------------------------------------------------- the Tipstaff

   /** An old rook with a shepherd's crook. It brings people in. */
   public static final class Tipstaff extends GateD5Crow {
      public static final int CROOK = FIRST, TIP = FIRST + 1, KNOCKS = FIRST + 2;
      /** For its art: the crook has somebody. */
      public static final int CAUGHT = 0;
      private boolean follow;

      public Tipstaff(EntityType<? extends Tipstaff> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "tipstaff";
      }

      @Override
      protected float pitch() {
         return 0.5F;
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
         this.again(KNOCKS, 50);
         this.voice(SoundEvents.PARROT_AMBIENT, 1.4F);
      }

      private boolean speakers() {
         GateStage gate = this.gate();
         return gate != null && !GateD5.of(gate).pleaders(this.position(), 26).isEmpty();
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean flat = Math.abs(hunter.getY() - this.getY()) < 2.8;
         if (this.gap <= 0 && this.may()) {
            if (this.ready(KNOCKS) && distance > 3.6 && distance < 20 && this.speakers()) {
               this.again(KNOCKS, 340);
               this.act(KNOCKS);
               return;
            }
            if (flat && this.ready(CROOK) && distance > 2.8 && distance < 5.6 && this.hasLineOfSight(hunter)) {
               this.again(CROOK, 110);
               this.act(CROOK);
               return;
            }
            if (flat && distance < 3.3) {
               this.act(TIP);
               return;
            }
         }
         this.stalk(hunter, this.ready(CROOK) ? 4.6 : 2.6, 1.0);
      }

      @Override
      protected void deed(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case CROOK -> this.crook(level, hunter);
            case TIP -> {
               int at = this.follow ? 9 : 12;
               if (this.age < at - 2 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 16);
               }
               if (this.age == 1) {
                  this.voice(SoundEvents.WOOD_HIT, 1.0F);
               }
               if (this.age == at) {
                  this.follow = false;
                  this.voice(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F);
                  this.dash(0.8, 0.02);
                  this.blow(3.4, 44, 0.9F, 3, null);
                  if (this.parried) {
                     this.open(30);
                     return;
                  }
               }
               if (this.age >= at + 16) {
                  this.done(34);
               }
            }
            case KNOCKS -> {
               this.getNavigation().stop();
               if (hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 10);
               }
               if (this.age == 12 || this.age == 24 || this.age == 36) {
                  this.sound(SoundEvents.WOOD_PLACE, 2.6F, 0.5F);
                  this.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 2.0F, 0.7F);
                  Fx.ring(level, this.getX(), this.getY() + 0.1, this.getZ(), WARN);
               }
               if (this.age == 36 && hunter != null && this.gate() != null) {
                  GateD5.of(this.gate()).knocked(this.position(), hunter);
               }
               if (this.age >= 56) {
                  this.done(30);
               }
            }
            default -> this.done(10);
         }
      }

      private void crook(ServerLevel level, ServerPlayer hunter) {
         if (this.age == 1) {
            this.flag(CAUGHT, false);
            this.voice(SoundEvents.GRINDSTONE_USE, 0.8F);
         }
         if (this.age < 13 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 14);
         }
         if (this.age < 16 && this.age % 4 == 0) {
            Vec3 way = GateA3Creature.way(this.getYRot());
            GateA3Creature.lane(level, this.position(), way.x, way.z, 5.6, 1.1, WARN);
         }
         if (this.age == 16) {
            this.voice(SoundEvents.FISHING_BOBBER_THROW, 1.6F);
            for (ServerPlayer one : this.hunters(8)) {
               if (flat(this.getX(), this.getZ(), one) <= 5.9 && this.off(one) < 15 && Math.abs(one.getY() - this.getY()) < 2.8 && this.hasLineOfSight(one)) {
                  boolean hurt = Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.4F));
                  if (this.parried) {
                     // whoever pulls at a crook is pulled by it
                     this.dash(2.4, 0.1);
                     this.voice(SoundEvents.PARROT_IMITATE_VEX, 1.2F);
                     this.open(45);
                     return;
                  }
                  if (hurt) {
                     Vec3 to = this.ahead(1.9);
                     Fight.fling(one, new Vec3(to.x, one.getY(), to.z), 0.5);
                     this.flag(CAUGHT, true);
                     this.voice(SoundEvents.LEASH_KNOT_PLACE, 2.0F);
                  }
                  break;
               }
            }
         }
         if (this.age == 26 && this.flag(CAUGHT)) {
            this.flag(CAUGHT, false);
            this.follow = true;
            this.act(TIP);
            return;
         }
         if (this.age >= 36) {
            this.done(26);
         }
      }
   }

   // ---------------------------------------------------------------- the Pleader

   /** A crow with bands at its throat. It comes down from above, one at a time, and must then stand on the ground like anybody. */
   public static final class Pleader extends GateD5Crow {
      public static final int STOOP = FIRST, PECK = FIRST + 1, OBJECTION = FIRST + 2, DOWN = FIRST + 4, SHINY = FIRST + 5;
      /** For its art: it flies; it falls on its line; it has the shining thing under its claws; it sits on a wall, which is lower than it stands. */
      public static final int FLIES = 0, DIVES = 1, TURNS = 2, LOW = 3;
      private double slot, high = 4;
      private Vec3 way = Vec3.ZERO;
      private int down, called;
      private boolean hit;

      public Pleader(EntityType<? extends Pleader> type, Level level) {
         super(type, level);
         this.slot = this.random.nextDouble() * 360;
         this.high = 3.6 + this.random.nextDouble();
      }

      @Override
      public String shape() {
         return "pleader";
      }

      @Override
      protected float pitch() {
         return 0.78F;
      }

      @Override
      protected int waking() {
         return 14;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.air(true);
         this.voice(SoundEvents.PARROT_IMITATE_VEX, 1.0F);
         this.gap = 20 + this.random.nextInt(50);
      }

      void low() {
         this.flag(LOW, true);
      }

      private void air(boolean on) {
         this.setNoGravity(on);
         this.flag(FLIES, on);
         this.fallDistance = 0;
      }

      /** Called by three knocks: at this hunter, now, one after the other. */
      void called(ServerPlayer hunter, int wait) {
         this.prey(hunter);
         this.called = this.tickCount + 100;
         this.gap = wait;
         this.again(STOOP, 0);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         int act = this.act();
         if (act == SLEEP) {
            // it sits where it was put, on a post no wider than its feet
            this.setNoGravity(true);
            this.setDeltaMovement(Vec3.ZERO);
            return;
         }
         if (act == WAKE) {
            this.flag(LOW, false);
            this.setDeltaMovement(0, 0.16, 0);
         }
         if (act == REEL && this.flag(FLIES)) {
            this.air(false);
         }
         if (act != STOOP) {
            this.flag(DIVES, false);
         }
         if (act != SHINY) {
            this.flag(TURNS, false);
         }
         GateStage gate = this.gate();
         if (act == REST && gate != null) {
            if (!this.flag(FLIES)) {
               this.air(true);
            }
            if (GateD5.of(gate).shines(this.position(), 14) != null) {
               this.act(SHINY);
            }
         }
         if (this.isAlive() && this.random.nextInt(90) == 0) {
            this.voice(this.random.nextBoolean() ? SoundEvents.PARROT_AMBIENT : SoundEvents.PARROT_IMITATE_VEX, 0.7F);
         }
         if (this.flag(FLIES) && this.tickCount % 11 == 0) {
            this.voice(SoundEvents.PHANTOM_FLAP, 0.35F);
         }
      }

      /** Steers through the air to a place. */
      private double fly(double x, double y, double z, double speed) {
         Vec3 to = new Vec3(x - this.getX(), y - this.getY(), z - this.getZ());
         double far = to.length();
         Vec3 want = far < 0.01 ? Vec3.ZERO : to.scale(Math.min(speed, far * 0.25) / far);
         if (this.horizontalCollision) {
            want = want.add(0, 0.22, 0);
         }
         this.setDeltaMovement(this.getDeltaMovement().scale(0.8).add(want.scale(0.24)));
         this.hasImpulse = true;
         return far;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean sent = this.tickCount < this.called;
         if (this.gap <= 0 && (sent || this.may())) {
            boolean clear = this.hasLineOfSight(hunter);
            if (clear && !sent && this.ready(OBJECTION) && (hunter.isUsingItem() && hunter.getUseItem().getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem || distance > 13) && distance < 20) {
               this.again(OBJECTION, 260);
               this.act(OBJECTION);
               return;
            }
            if (clear && this.ready(STOOP) && distance < 13) {
               this.act(STOOP);
               return;
            }
         }
         // round its hunter, seven out and four up
         if (this.random.nextInt(130) == 0) {
            this.round = -this.round;
         }
         this.slot += this.round * 2.3;
         double a = Math.toRadians(this.slot), far = sent ? 5.5 : 7;
         this.fly(hunter.getX() + Math.cos(a) * far, hunter.getY() + this.high + 0.5 * Math.sin(this.tickCount * 0.09), hunter.getZ() + Math.sin(a) * far, 0.95);
         Vec3 v = this.getDeltaMovement();
         if (v.horizontalDistanceSqr() > 0.004) {
            this.face(this.getX() + v.x * 10, this.getZ() + v.z * 10, 16);
         }
      }

      @Override
      protected void opened(ServerLevel level) {
         this.air(false);
      }

      private void land() {
         this.air(false);
         this.act(DOWN);
      }

      @Override
      protected void deed(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case STOOP -> this.stoop(level, hunter);
            case DOWN -> {
               // on the ground, hit or miss: now it can be struck
               if (this.age == 1) {
                  this.down = Math.max(this.down, 40);
               }
               this.down--;
               if (this.down < 30 && this.down > 8 && hunter != null && this.ready(PECK) && flat(this.getX(), this.getZ(), hunter) < 2.3 && Math.abs(hunter.getY() - this.getY()) < 1.6) {
                  this.again(PECK, 60);
                  this.act(PECK);
                  return;
               }
               if (this.down <= 0) {
                  this.air(true);
                  this.setDeltaMovement(0, 0.34, 0);
                  this.voice(SoundEvents.PHANTOM_FLAP, 1.0F);
                  this.done(46 + this.random.nextInt(30));
               }
            }
            case PECK -> {
               this.down--;
               if (this.age < 10 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 18);
               }
               if (this.age == 12 || this.age == 19) {
                  this.parried = false;
                  this.voice(SoundEvents.PARROT_EAT, 1.2F);
                  this.blow(2.0, 70, 0.4F, 1, this.age == 19 ? Wounds.Kind.BLEED : null);
                  if (this.parried) {
                     this.open(30);
                     return;
                  }
               }
               if (this.age >= 30) {
                  this.down = Math.max(this.down, 10);
                  this.act(DOWN);
               }
            }
            case OBJECTION -> {
               this.setDeltaMovement(this.getDeltaMovement().scale(0.7));
               if (hunter != null) {
                  if (this.age < 13) {
                     this.face(hunter.getX(), hunter.getZ(), 20);
                  }
                  if (this.age < 10) {
                     double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX());
                     this.fly(hunter.getX() + Math.cos(a) * 3.6, hunter.getY() + 1.4, hunter.getZ() + Math.sin(a) * 3.6, 1.5);
                  }
               }
               if (this.age == 4) {
                  this.voice(SoundEvents.PARROT_IMITATE_VEX, 1.6F);
               }
               if (this.age == 14) {
                  this.voice(SoundEvents.PARROT_IMITATE_RAVAGER, 1.6F);
                  Vec3 at = this.ahead(2);
                  level.sendParticles(ParticleTypes.POOF, at.x, this.getY() + 0.5, at.z, 16, 0.8, 0.4, 0.8, 0.08);
                  for (ServerPlayer one : this.hunters(8)) {
                     if (flat(this.getX(), this.getZ(), one) < 6.2 && this.off(one) < 32 && Math.abs(one.getY() - this.getY()) < 3) {
                        this.burnt(one, 0.2F);
                        one.stopUsingItem();
                        Fight.throwBack(one, this.getX(), this.getZ(), 4, 0.25);
                     }
                  }
               }
               if (this.age >= 38) {
                  this.done(40);
               }
            }
            case SHINY -> {
               GateStage gate = this.gate();
               Vec3 thing = gate == null ? null : GateD5.of(gate).shines(this.position(), 20);
               if (thing == null && !this.flag(TURNS)) {
                  this.done(10);
                  return;
               }
               if (!this.flag(TURNS)) {
                  double a = this.getId() * 1.3, x = thing.x + Math.cos(a) * 1.3, z = thing.z + Math.sin(a) * 1.3;
                  if (this.fly(x, thing.y - 0.7, z, 1.3) < 1.1 || this.age > 60) {
                     this.flag(TURNS, true);
                     this.air(false);
                     this.way = thing;
                     this.down = this.age + 80;
                  }
                  this.face(thing.x, thing.z, 25);
               } else {
                  this.face(this.way.x, this.way.z, 12);
                  if (this.age % 6 == 1) {
                     GateD5.stars(level, this);
                  }
                  if (this.age >= this.down) {
                     this.down = 0;
                     this.air(true);
                     this.done(50);
                  }
               }
            }
            default -> this.done(10);
         }
      }

      private void stoop(ServerLevel level, ServerPlayer hunter) {
         int warn = 14;
         if (this.age == 1) {
            this.hit = false;
            this.air(true);
            this.voice(SoundEvents.PARROT_IMITATE_PHANTOM, 1.8F);
         }
         if (this.age <= warn) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.55));
            if (hunter != null && this.age < warn - 2) {
               this.face(hunter.getX(), hunter.getZ(), 25);
               Vec3 to = hunter.position().add(0, 0.4, 0).subtract(this.position());
               this.way = to.lengthSqr() < 0.01 ? new Vec3(0, -1, 0) : to.normalize();
            }
            if (this.age % 4 == 0) {
               // the line it will come down on
               for (int i = 1; i < 9; i++) {
                  Vec3 p = this.position().add(this.way.scale(i * 1.1));
                  level.sendParticles(new net.minecraft.core.particles.DustParticleOptions(Vec3.fromRGB24(WARN).toVector3f(), 0.9F), p.x, p.y, p.z, 1, 0, 0, 0, 0);
               }
            }
            return;
         }
         this.flag(DIVES, true);
         if (this.age == warn + 1) {
            this.voice(SoundEvents.PHANTOM_SWOOP, 1.4F);
         }
         this.setDeltaMovement(this.way.scale(0.92));
         this.hasImpulse = true;
         if (!this.hit) {
            for (ServerPlayer one : this.hunters(3)) {
               Vec3 to = one.position().add(0, 0.9, 0).subtract(this.position().add(0, 0.5, 0));
               if (Math.hypot(to.x, to.z) < 1.25 && Math.abs(to.y) < 1.6) {
                  this.hit = true;
                  boolean hurt = Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.7F));
                  if (this.parried) {
                     this.setDeltaMovement(this.way.x * -0.3, 0.25, this.way.z * -0.3);
                     this.voice(SoundEvents.PARROT_HURT, 1.6F);
                     this.air(false);
                     this.open(50);
                     return;
                  }
                  if (hurt) {
                     Fight.throwBack(one, one.getX() - this.way.x, one.getZ() - this.way.z, 2, 0.25);
                  }
                  break;
               }
            }
         }
         if (this.age > warn + 2 && (this.onGround() || this.verticalCollision || this.horizontalCollision) || this.age > warn + 22) {
            this.again(STOOP, 90 + this.random.nextInt(40));
            this.down = 40;
            level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.1, this.getZ(), 5, 0.3, 0.05, 0.3, 0.02);
            this.setDeltaMovement(this.way.x * 0.2, 0, this.way.z * 0.2);
            this.land();
         }
      }
   }
}
