package com.sololeveling;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Who lives on a beast that may not rest (docs/gates/b6-walking-hill.md, section 8): seeds with teeth, flies with needles, and those who see to its chains. */
public final class GateB6Crowd {
   private GateB6Crowd() {
   }

   /** What all of them share. */
   abstract static class Hillfolk extends FloorMob {
      protected Hillfolk(EntityType<? extends Hillfolk> type, Level level, BossEvent.BossBarColor bar) {
         super(type, level, bar);
      }

      /** Down, or stuck: blows count for more. */
      protected abstract boolean open();

      @Override
      public boolean hurt(DamageSource source, float amount) {
         return super.hurt(source, !this.level().isClientSide && source.getEntity() != null && this.open() ? amount * 1.4F : amount);
      }

      /** A blow at all before it, with a wound for whom it hits. */
      protected void strikes(double reach, float arc, float share, Wounds.Kind wound) {
         for (ServerPlayer player : this.hunters(reach + 3.0)) {
            if (flat(this.getX(), this.getZ(), player) <= reach + 0.4 && this.off(player) <= arc / 2.0F && Math.abs(player.getY() - this.getY()) < 3.0 && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(share))) {
               Fight.throwBack(player, this.getX(), this.getZ(), this.throwing(), 0.3);
               if (wound != null) {
                  Wounds.add(player, wound, this, 1);
               }
            }
         }
      }

      /** Whoever is first in a strip before it, or null. */
      protected ServerPlayer first(double length, double wide, double high) {
         double a = Math.toRadians(this.getYRot()), fx = -Math.sin(a), fz = Math.cos(a), best = 1.0E9;
         ServerPlayer first = null;
         for (ServerPlayer player : this.hunters(length + 3.0)) {
            double dx = player.getX() - this.getX(), dz = player.getZ() - this.getZ(), along = dx * fx + dz * fz;
            if (along > -0.4 && along <= length + 0.3 && Math.abs(-dx * fz + dz * fx) <= wide / 2.0 + 0.3 && Math.abs(player.getY() - this.getY()) < high && along < best) {
               best = along;
               first = player;
            }
         }
         return first;
      }

      /** How many near it of this kind are in the middle of something that comes flying or rolling. */
      protected <T extends Hillfolk> int busy(Class<T> kind, int act) {
         return this.level().getEntitiesOfClass(kind, this.getBoundingBox().inflate(20.0), w -> w != this && w.isAlive() && w.act() == act).size();
      }

      protected int turns() {
         return this.stage instanceof GateStage gate && gate.party > 2 ? 2 : 1;
      }
   }

   // ================================================================ the Burr

   /** A hooked seed as large as a sheep, with a mouth across it. It rolls. */
   public static class Burr extends Hillfolk {
      public static final int ROLL = FIRST, SNAP = FIRST + 1, DOWN = FIRST + 2;
      public static final int WINDS = 15, ROLLS = 14, SNAPS = 10;
      public static final double LANE = 8.0, REACH = 2.2;
      private boolean met;

      public Burr(EntityType<? extends Burr> type, Level level) {
         super(type, level, null);
      }

      @Override
      public String shape() {
         return "burr";
      }

      @Override
      protected boolean open() {
         return this.act() == DOWN;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gap <= 0) {
            if (distance < REACH && this.off(hunter) < 60.0F) {
               this.act(SNAP);
               return;
            }
            if (distance > 3.0 && distance < LANE - 0.5 && this.hasLineOfSight(hunter) && Math.abs(hunter.getY() - this.getY()) < 1.5 && this.busy(Burr.class, ROLL) < this.turns()) {
               this.act(ROLL);
               return;
            }
         }
         this.stalk(hunter, this.gap > 14 ? 5.0 : 1.7, 1.1);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case ROLL -> {
               if (this.age == 1) {
                  this.met = false;
                  this.sound(SoundEvents.SWEET_BERRY_BUSH_BREAK, 1.4F, 0.6F);
               }
               if (this.age < WINDS - 4 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 14.0F);
               }
               if (this.age >= WINDS && this.age < WINDS + ROLLS && !this.met) {
                  Vec3 on = this.ahead(1.2);
                  if (GateB6.solid(level, on.x, this.getY(), on.z)) {
                     this.lunge(LANE / ROLLS, this.getDeltaMovement().y);
                  } else {
                     this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                  }
                  ServerPlayer hit = this.first(1.0, 1.2, 1.6);
                  if (hit != null) {
                     this.met = true;
                     boolean hurt = Fight.hurt(hit, this.damageSources().mobAttack(this), this.power(0.7F));
                     if (this.act() != ROLL) {
                        return;
                     }
                     if (hurt) {
                        Fight.throwBack(hit, this.getX(), this.getZ(), this.throwing(), 0.3);
                     }
                     this.lunge(-0.3, 0.3);
                  }
               }
               if (this.age % 4 == 0 && this.age >= WINDS && this.age < WINDS + ROLLS) {
                  this.sound(SoundEvents.GRASS_STEP, 1.2F, 0.7F);
               }
               if (this.age >= WINDS + ROLLS + 10) {
                  this.done(36 + this.random.nextInt(24));
               }
            }
            case SNAP -> {
               if (this.age < SNAPS - 3 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 14.0F);
               }
               if (this.age == SNAPS) {
                  this.sound(SoundEvents.EVOKER_FANGS_ATTACK, 0.8F, 1.6F);
                  this.strikes(REACH, 90.0F, 0.6F, Wounds.Kind.BLEED);
                  if (this.act() != SNAP) {
                     return;
                  }
               }
               if (this.age >= SNAPS + 12) {
                  this.done(28 + this.random.nextInt(18));
               }
            }
            case DOWN -> {
               if (this.age >= 45) {
                  this.done(16);
               }
            }
            default -> this.done(20);
         }
      }

      @Override
      protected void parried(ServerPlayer player) {
         if (this.act() == ROLL) {
            this.lunge(-0.35, 0.35);
            this.sound(SoundEvents.SWEET_BERRY_BUSH_BREAK, 1.4F, 1.2F);
            this.act(DOWN);
         }
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.AZALEA_LEAVES_HIT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.SWEET_BERRY_BUSH_BREAK;
      }
   }

   // ================================================================ the Gadfly

   /** Green glass eyes and a steel needle. It hums before it stabs, and sticks in the turf when it misses. */
   public static class Gadfly extends Hillfolk {
      public static final int STAB = FIRST, STUCK = FIRST + 1;
      public static final int HUMS = 17, FLIES = 10;
      public static final double LANE = 9.0;
      private double round;

      public Gadfly(EntityType<? extends Gadfly> type, Level level) {
         super(type, level, null);
         this.setNoGravity(true);
         this.round = this.getId() * 2.4;
      }

      @Override
      public String shape() {
         return "gadfly";
      }

      @Override
      protected BodyRotationControl createBodyControl() {
         return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
               Gadfly.this.yBodyRot = Gadfly.this.getYRot();
               Gadfly.this.yHeadRot = Gadfly.this.getYRot();
            }
         };
      }

      @Override
      public boolean causeFallDamage(float distance, float share, DamageSource source) {
         return false;
      }

      @Override
      protected boolean open() {
         return this.act() == STUCK;
      }

      private void glide(Vec3 to, double speed) {
         Vec3 way = to.subtract(this.position());
         double far = way.length();
         Vec3 want = far < 0.05 ? Vec3.ZERO : way.scale(Math.min(speed, far * 0.3) / far);
         if (this.horizontalCollision) {
            want = new Vec3(want.x * 0.4, 0.26, want.z * 0.4);
         }
         this.setDeltaMovement(this.getDeltaMovement().scale(0.7).add(want.scale(0.3)));
         this.hasImpulse = true;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         boolean falls = this.act() == STUCK || this.act() == REEL || this.act() == SLEEP;
         if (this.isNoGravity() == falls) {
            this.setNoGravity(!falls);
         }
         if (this.act() == WAKE) {
            this.setDeltaMovement(0.0, 0.09, 0.0);
            if (this.age == 2) {
               this.sound(SoundEvents.BEE_LOOP_AGGRESSIVE, 1.0F, 0.8F);
            }
         }
         if (this.act() == REST && this.tickCount % 50 == this.getId() % 50) {
            this.sound(SoundEvents.BEE_LOOP, 0.7F, 0.7F);
         }
         if (this.act() == REST && this.stage instanceof GateStage gate && gate.clear == GateRoll.Clear.HOLD) {
            ServerPlayer hunter = this.nearest();
            if (hunter != null && this.distanceToSqr(hunter) >= 100.0) {
               BlockPos at = gate.gate.anchor(gate.arrangement);
               Vec3 to = gate.world(at.getX(), at.getY() + 1.4, at.getZ());
               this.face(to.x, to.z, 12.0F);
               this.glide(to, 0.36);
            }
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean caught = Wounds.stacks(hunter, Wounds.Kind.VENOM) == 0 && this.held(hunter);
         if ((this.gap <= 0 || caught && this.gap < 30) && distance > 2.5 && distance < LANE - 1.0 && this.hasLineOfSight(hunter) && this.busy(Gadfly.class, STAB) < (caught ? 2 : this.turns())) {
            this.act(STAB);
            return;
         }
         this.round += this.getId() % 2 == 0 ? 0.045 : -0.045;
         double r = distance > 14.0 ? 3.0 : 6.2, up = 2.2 + 0.7 * Math.sin(this.tickCount * 0.09 + this.getId());
         this.glide(new Vec3(hunter.getX() + Math.cos(this.round) * r, hunter.getY() + up, hunter.getZ() + Math.sin(this.round) * r), 0.46);
         this.face(hunter.getX(), hunter.getZ(), 14.0F);
      }

      /** A Hobbler near by has just caught this one's feet. */
      private boolean held(ServerPlayer hunter) {
         for (Hobbler one : this.level().getEntitiesOfClass(Hobbler.class, this.getBoundingBox().inflate(16.0), h -> h.isAlive() && h.flag(Hobbler.CAUGHT))) {
            if (one.nearest() == hunter) {
               return true;
            }
         }
         return false;
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act == STAB) {
            this.stab(level, hunter);
         } else if (act == STUCK) {
            this.setDeltaMovement(0.0, Math.min(this.getDeltaMovement().y, 0.0), 0.0);
            if (this.age % 8 == 0) {
               this.sound(SoundEvents.BEE_HURT, 0.6F, 1.4F);
            }
            if (this.age >= 40) {
               this.done(24);
            }
         } else {
            this.done(20);
         }
      }

      private void stab(ServerLevel level, ServerPlayer hunter) {
         if (this.age == 1) {
            this.sound(SoundEvents.BEE_LOOP_AGGRESSIVE, 1.6F, 1.3F);
         }
         if (this.age < HUMS) {
            this.setDeltaMovement(0.0, hunter == null ? 0.0 : Math.clamp((hunter.getY() + 1.0 - this.getY()) * 0.2, -0.25, 0.25), 0.0);
            if (hunter != null && this.age < HUMS - 5) {
               this.face(hunter.getX(), hunter.getZ(), 16.0F);
            }
            return;
         }
         if (this.age < HUMS + FLIES) {
            Vec3 on = this.ahead(LANE / FLIES).subtract(this.position());
            this.setDeltaMovement(on.x, 0.0, on.z);
            this.hasImpulse = true;
            ServerPlayer met = this.first(1.3, 1.2, 2.0);
            if (met != null) {
               boolean hurt = Fight.hurt(met, this.damageSources().mobAttack(this), this.power(0.7F));
               if (this.act() != STAB) {
                  return;
               }
               if (hurt) {
                  Wounds.add(met, Wounds.Kind.VENOM, this, 1);
                  this.sound(SoundEvents.BEE_STING, 1.2F, 0.8F);
               }
               this.setDeltaMovement(on.x * -0.5, 0.3, on.z * -0.5);
               this.done(44 + this.random.nextInt(24));
            }
            return;
         }
         // past its prey, and into the ground
         this.sound(SoundEvents.TRIDENT_HIT_GROUND, 1.0F, 1.5F);
         this.act(GateB6.solid(level, this.getX(), this.getY() - 1.0, this.getZ()) ? STUCK : REST);
         this.gap = 40;
      }

      @Override
      protected void parried(ServerPlayer player) {
         if (this.act() == STAB) {
            this.sound(SoundEvents.TRIDENT_HIT, 1.2F, 1.6F);
            this.act(STUCK);
         }
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.BEE_HURT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.BEE_DEATH;
      }
   }

   // ================================================================ the Hobbler

   /** A sack of straw in a horse's collar, chained at its own ankles. It holds others by theirs. */
   public static class Hobbler extends Hillfolk {
      public static final int MAUL = FIRST, HOBBLE = FIRST + 1, DOWN = FIRST + 2;
      public static final int STRIKES = 17, THROWS = 20;
      public static final double REACH = 3.4, LANE = 9.0;
      /** Its chain lies round somebody's feet. */
      public static final int CAUGHT = 0;
      private int hobble = 40;

      public Hobbler(EntityType<? extends Hobbler> type, Level level) {
         super(type, level, null);
      }

      @Override
      public String shape() {
         return "hobbler";
      }

      @Override
      protected int dying() {
         return 30;
      }

      @Override
      protected boolean open() {
         return this.act() == DOWN;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.hobble--;
         if (this.gap <= 0) {
            if (distance < REACH + 0.2 && this.off(hunter) < 50.0F) {
               this.act(MAUL);
               return;
            }
            if (this.hobble <= 0 && distance > 4.0 && distance < LANE - 0.5 && this.hasLineOfSight(hunter) && Math.abs(hunter.getY() - this.getY()) < 1.5 && this.busy(Hobbler.class, HOBBLE) < 1) {
               this.hobble = 130 + this.random.nextInt(60);
               this.act(HOBBLE);
               return;
            }
         }
         this.stalk(hunter, 2.6, 1.0);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case MAUL -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.CHAIN_STEP, 1.4F, 0.6F);
               }
               if (this.age < STRIKES - 5 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 10.0F);
               }
               if (this.age == STRIKES) {
                  this.sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 0.9F, 0.6F);
                  this.strikes(REACH, 110.0F, 1.1F, Wounds.Kind.DENT);
                  if (this.act() != MAUL) {
                     return;
                  }
               }
               if (this.age >= STRIKES + 19) {
                  this.done(28);
               }
            }
            case HOBBLE -> {
               if (this.age % 6 == 1 && this.age < THROWS) {
                  this.sound(SoundEvents.CHAIN_HIT, 1.0F, 0.9F + this.age * 0.02F);
               }
               if (this.age < THROWS - 5 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 12.0F);
               }
               if (this.age == THROWS) {
                  this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.6F);
                  ServerPlayer met = this.first(LANE, 1.4, 1.4);
                  if (met != null && this.hasLineOfSight(met)) {
                     boolean hurt = Fight.hurt(met, this.damageSources().mobAttack(this), this.power(0.4F));
                     if (this.act() != HOBBLE) {
                        return;
                     }
                     if (hurt) {
                        this.prey(met);
                        this.flag(CAUGHT, true);
                        Wounds.root(met, 30);
                     }
                  }
               }
               if (this.age >= THROWS + 30) {
                  this.done(30);
               }
            }
            case DOWN -> {
               if (this.age >= 50) {
                  this.done(16);
               }
            }
            default -> this.done(20);
         }
      }

      @Override
      protected void act(int act) {
         this.flag(CAUGHT, false);
         super.act(act);
      }

      @Override
      protected void parried(ServerPlayer player) {
         if (this.act() == HOBBLE) {
            this.sound(SoundEvents.CHAIN_BREAK, 1.6F, 0.7F);
            this.act(DOWN);
         }
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.WOOL_HIT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.CHAIN_BREAK;
      }
   }

   // ================================================================ the Farrier

   /** An anvil for a breastplate and a horseshoe for a head. It made the spurs. */
   public static final class Farrier extends Hillfolk {
      public static final int HAMMER = FIRST, NAILS = FIRST + 1, STAMP = FIRST + 2, TONGS = FIRST + 3, DOWN = FIRST + 4;
      public static final int STRIKES = 16, THROWS = 22, STAMPS = 20, SHUTS = 18, HOLDS = 24;
      public static final double REACH = 4.2, FAN = 11.0, LANE = 4.6;
      /** Somebody is in its tongs. */
      public static final int HOLDING = 0;
      private int nails = 50, stamp = 90, tongs = 120;

      public Farrier(EntityType<? extends Farrier> type, Level level) {
         super(type, level, BossEvent.BossBarColor.WHITE);
      }

      @Override
      public String shape() {
         return "farrier";
      }

      @Override
      protected int dying() {
         return 40;
      }

      @Override
      protected boolean open() {
         return this.act() == DOWN;
      }

      @Override
      protected double throwing() {
         // it works in a basket
         return 2.5;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.nails--;
         this.stamp--;
         this.tongs--;
         if (this.gap <= 0) {
            boolean sees = this.hasLineOfSight(hunter);
            if (this.tongs <= 0 && sees && distance < LANE - 0.4 && Holds.can(hunter)) {
               this.tongs = 220;
               this.act(TONGS);
               return;
            }
            if (this.stamp <= 0 && distance < 4.0) {
               this.stamp = 170;
               this.act(STAMP);
               return;
            }
            if (this.nails <= 0 && sees && distance > 3.5 && distance < FAN - 0.5) {
               this.nails = 130;
               this.act(NAILS);
               return;
            }
            if (distance < REACH && this.off(hunter) < 60.0F) {
               this.act(HAMMER);
               return;
            }
         }
         this.stalk(hunter, 3.0, 1.0);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case HAMMER -> {
               if (this.age < STRIKES - 5 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 10.0F);
               }
               if (this.age == STRIKES) {
                  this.sound(SoundEvents.ANVIL_LAND, 1.0F, 0.8F);
                  this.strikes(REACH, 130.0F, 1.2F, Wounds.Kind.DENT);
                  if (this.act() != HAMMER) {
                     return;
                  }
               }
               if (this.age >= STRIKES + 18) {
                  this.done(24);
               }
            }
            case NAILS -> {
               if (this.age == 4 || this.age == 9 || this.age == 14) {
                  this.sound(SoundEvents.CHAIN_HIT, 1.4F, 1.4F);
               }
               if (this.age < THROWS - 6 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 10.0F);
               }
               if (this.age == THROWS) {
                  this.sound(SoundEvents.CROSSBOW_SHOOT, 1.8F, 0.7F);
                  for (ServerPlayer player : this.hunters(FAN + 3.0)) {
                     if (flat(this.getX(), this.getZ(), player) <= FAN + 0.3 && this.off(player) <= 30.0F && Math.abs(player.getY() - this.getY()) < 3.0 && this.burnt(player, 0.8F)) {
                        Wounds.add(player, Wounds.Kind.BLEED, this, 1);
                     }
                  }
                  for (int i = 0; i < 60; i++) {
                     double a = Math.toRadians(this.getYRot() + (this.random.nextDouble() - 0.5) * 56), r = 1.5 + this.random.nextDouble() * (FAN - 1.5);
                     Fx.shards(level, this.getX() - Math.sin(a) * r, this.getY() + 0.7, this.getZ() + Math.cos(a) * r, 1, 0.1, 0.1, 0xC6CCD3);
                  }
               }
               if (this.age >= THROWS + 20) {
                  this.done(26);
               }
            }
            case STAMP -> {
               if (this.age == 1) {
                  this.markExactly(this.getX(), this.getY(), this.getZ(), 3.2, STAMPS, 1.2F, GateB6.VIOLET, () -> this.sound(SoundEvents.ANVIL_PLACE, 1.4F, 0.5F));
               }
               if (this.age >= STAMPS + 18) {
                  this.done(24);
               }
            }
            case TONGS -> this.tongs(hunter);
            case DOWN -> {
               if (this.age >= 40) {
                  this.done(14);
               }
            }
            default -> this.done(20);
         }
      }

      private void tongs(ServerPlayer hunter) {
         if (this.age == 1) {
            this.sound(SoundEvents.IRON_DOOR_OPEN, 1.4F, 0.7F);
         }
         if (this.age < SHUTS - 5 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 12.0F);
         }
         if (this.age == SHUTS) {
            this.sound(SoundEvents.IRON_DOOR_CLOSE, 1.6F, 0.8F);
            ServerPlayer met = this.first(LANE, 1.4, 2.2);
            boolean hurt = met != null && Fight.hurt(met, this.damageSources().mobAttack(this), this.power(0.4F));
            if (this.act() != TONGS) {
               return;
            }
            if (hurt && Holds.seize(this, met, HOLDS, 3.0, 1.4, held -> {
               this.flag(HOLDING, false);
               Vec3 to = this.ahead(5.0);
               Holds.toss(this, held, GateB6.solid(this.level(), to.x, this.getY(), to.z) ? 5.0 : 1.0, this.power(0.6F));
               this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.4F, 0.7F);
            })) {
               this.flag(HOLDING, true);
            }
         }
         if (this.flag(HOLDING)) {
            if (Holds.of(this) == null) {
               this.act(DOWN);
               return;
            }
            // round to where there is floor to throw them on: the middle of its basket
            Vec3 to = this.stage == null ? this.ahead(3.0) : this.stage.world(Math.signum(this.stage.x(this.getX())) * 40, 0, GateB6Place.PZ);
            this.face(to.x, to.z, 10.0F);
         }
         if (this.age >= SHUTS + HOLDS + 14) {
            this.done(26);
         }
      }

      @Override
      protected void act(int act) {
         if (act != TONGS && this.flag(HOLDING)) {
            this.flag(HOLDING, false);
            Holds.drop(this);
         }
         super.act(act);
      }

      @Override
      protected void parried(ServerPlayer player) {
         if (this.act() == HAMMER || this.act() == TONGS) {
            this.sound(SoundEvents.ANVIL_LAND, 1.2F, 1.4F);
            this.act(DOWN);
         }
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.ANVIL_HIT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.ANVIL_DESTROY;
      }
   }
}
