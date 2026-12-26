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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Who is still in Rope City (docs/gates/c5-rope-city.md, section 7): clothes left on the line, pulleys that walk, and the stones that held the houses level. */
public final class GateC5Crowd {
   private GateC5Crowd() {
   }

   /** Something one can stand on is not far under this place. */
   static boolean ground(Level level, double x, double y, double z) {
      BlockPos at = BlockPos.containing(x, y - 0.2, z);
      for (int i = 0; i < 3; i++) {
         if (!level.getBlockState(at.below(i)).getCollisionShape(level, at.below(i)).isEmpty()) {
            return true;
         }
      }
      return false;
   }

   /** What all of them share. */
   abstract static class Townsfolk extends FloorMob {
      /** Let down on a rope from above, not woken where it stood. */
      public static final int LOWERED = 9;
      protected Vec3 from, to;

      protected Townsfolk(EntityType<? extends Townsfolk> type, Level level, BossEvent.BossBarColor bar) {
         super(type, level, bar);
      }

      /** Down, or stuck: blows count for more. */
      protected abstract boolean open();

      /** Comes with a wave of a hold: down a rope. */
      void lowered() {
         this.flag(LOWERED, true);
         this.rouse();
      }

      @Override
      protected int waking() {
         return this.flag(LOWERED) ? 40 : 22;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         return super.hurt(source, !this.level().isClientSide && source.getEntity() != null && this.open() ? amount * 1.4F : amount);
      }

      @Override
      public void die(DamageSource source) {
         this.noPhysics = false;
         super.die(source);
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

      /** Through the air from where it began to {@link #to}: {@code k} from 0 to 1. */
      protected void sail(double k, double high) {
         Vec3 at = this.from.lerp(this.to, k);
         this.setPos(at.x, at.y + 4.0 * high * k * (1.0 - k), at.z);
         this.setDeltaMovement(Vec3.ZERO);
         this.fallDistance = 0.0F;
         this.hasImpulse = true;
      }
   }

   // ================================================================ the Washing

   /** A shirt and trousers with nobody in them. It flies; it slaps, and wraps itself round people. */
   public static class Washing extends Townsfolk {
      public static final int SLAP = FIRST, WRAP = FIRST + 1, DOWN = FIRST + 2;
      /** Ticks before the slap lands and before the wrap flies, how long it flies, and how fast. */
      public static final int SLAPS = 13, SNAPS = 18, FLIES = 12;
      public static final double PACE = 0.75, LONG = 9.0;
      public static final int HOLDS = 0;
      private double round;

      public Washing(EntityType<? extends Washing> type, Level level) {
         super(type, level, null);
         this.setNoGravity(true);
         this.round = this.getId() * 2.4;
      }

      @Override
      public String shape() {
         return "wash" + Math.floorMod(this.getUUID().hashCode(), 3);
      }

      @Override
      protected BodyRotationControl createBodyControl() {
         return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
               Washing.this.yBodyRot = Washing.this.getYRot();
               Washing.this.yHeadRot = Washing.this.getYRot();
            }
         };
      }

      @Override
      public boolean causeFallDamage(float distance, float share, DamageSource source) {
         return false;
      }

      @Override
      protected boolean open() {
         return this.act() == DOWN;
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
         boolean falls = this.act() == DOWN || this.act() == REEL;
         if (this.isNoGravity() == falls) {
            this.setNoGravity(!falls);
         }
         if (this.act() == SLEEP || this.act() == WAKE) {
            this.setDeltaMovement(Vec3.ZERO);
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

      /** Not all at once: one at a time for one or two hunters, two for more. */
      private boolean turn() {
         int busy = 0;
         for (Washing one : this.level().getEntitiesOfClass(Washing.class, this.getBoundingBox().inflate(20.0), w -> w.isAlive() && (w.act() == SLAP || w.act() == WRAP))) {
            busy += one != this ? 1 : 0;
         }
         return busy < (this.stage instanceof GateStage gate && gate.party > 2 ? 2 : 1);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gap <= 0 && distance < 9.0 && this.hasLineOfSight(hunter) && this.turn()) {
            boolean behind = !this.level().getEntitiesOfClass(Townsfolk.class, this.getBoundingBox().inflate(9.0), w -> w.isAlive() && !w.asleep() && !(w instanceof Washing)).isEmpty();
            this.act(Holds.can(hunter) && this.random.nextInt(behind ? 2 : 3) == 0 ? WRAP : SLAP);
            return;
         }
         this.round += this.getId() % 2 == 0 ? 0.03 : -0.03;
         double r = distance > 14.0 ? 3.0 : 6.4, up = 1.9 + 0.6 * Math.sin(this.tickCount * 0.05 + this.getId());
         this.glide(new Vec3(hunter.getX() + Math.cos(this.round) * r, hunter.getY() + up, hunter.getZ() + Math.sin(this.round) * r), 0.42);
         this.face(hunter.getX(), hunter.getZ(), 10.0F);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case SLAP -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.WOOL_PLACE, 1.4F, 0.6F);
               }
               if (this.age < SLAPS && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), this.age < SLAPS - 3 ? 16.0F : 4.0F);
                  Vec3 off = this.position().subtract(hunter.position()).multiply(1, 0, 1).normalize().scale(1.9);
                  this.glide(hunter.position().add(off.x, 0.4, off.z), 0.62);
               } else {
                  this.setDeltaMovement(this.getDeltaMovement().scale(0.6));
               }
               if (this.age == SLAPS) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 1.4F);
                  this.sound(SoundEvents.PLAYER_SPLASH, 0.6F, 1.6F);
                  this.strikes(3.0, 90.0F, 0.7F, null);
               }
               if (this.age >= SLAPS + 12) {
                  this.done(34 + this.random.nextInt(24));
               }
            }
            case WRAP -> this.wrap(hunter);
            case DOWN -> {
               if (this.age >= 50) {
                  this.done(20);
               }
            }
            default -> this.done(20);
         }
      }

      private void wrap(ServerPlayer hunter) {
         if (this.flag(HOLDS)) {
            this.setDeltaMovement(Vec3.ZERO);
            if (Holds.of(this) == null || this.age > SNAPS + FLIES + 60) {
               // a friend struck it off, or it is through
               Holds.drop(this);
               this.done(60);
            }
            return;
         }
         if (this.age == 1 || this.age == 7) {
            this.sound(SoundEvents.WOOL_BREAK, 1.6F, 0.5F);
         }
         if (this.age < SNAPS) {
            if (hunter != null) {
               if (this.age < SNAPS - 5) {
                  this.face(hunter.getX(), hunter.getZ(), 14.0F);
               }
               // down to the height of a chest, and still
               this.setDeltaMovement(0.0, Math.clamp((hunter.getY() + 0.3 - this.getY()) * 0.2, -0.3, 0.3), 0.0);
            }
            return;
         }
         if (this.age == SNAPS) {
            this.sound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 1.2F, 0.6F);
         }
         if (this.age < SNAPS + FLIES) {
            Vec3 on = this.ahead(PACE).subtract(this.position());
            this.setDeltaMovement(on.x, 0.0, on.z);
            this.hasImpulse = true;
            ServerPlayer met = this.first(1.1, 1.4, 2.2);
            if (met != null) {
               boolean hit = Fight.hurt(met, this.damageSources().mobAttack(this), this.power(0.4F));
               if (this.act() != WRAP) {
                  return;
               }
               this.setDeltaMovement(Vec3.ZERO);
               if (hit && Holds.seize(this, met, 30, 0.35, 0.1, held -> {
                  this.flag(HOLDS, false);
                  this.done(50);
               })) {
                  this.flag(HOLDS, true);
                  this.sound(SoundEvents.WOOL_PLACE, 1.6F, 0.5F);
               } else {
                  this.done(40);
               }
            }
         } else {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.7));
            if (this.age > SNAPS + FLIES + 14) {
               this.done(36);
            }
         }
      }

      @Override
      protected void act(int act) {
         if (act != WRAP && this.flag(HOLDS)) {
            this.flag(HOLDS, false);
            Holds.drop(this);
         }
         super.act(act);
      }

      @Override
      protected void parried(ServerPlayer player) {
         if (this.act() == WRAP) {
            this.sound(SoundEvents.WOOL_FALL, 1.6F, 0.6F);
            this.setDeltaMovement(Vec3.ZERO);
            this.act(DOWN);
         }
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.WOOL_HIT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.WOOL_BREAK;
      }
   }

   // ================================================================ the Rigger

   /** A pulley for a head and hooks for hands. It keeps off, and pulls its prey to where it wants them. */
   public static class Rigger extends Townsfolk {
      public static final int GRAPNEL = FIRST, HOOK = FIRST + 1, SWING = FIRST + 2, DOWN = FIRST + 3;
      public static final int THROWS = 18, HOOKS = 12, LETS = 16, SAILS = 14;
      public static final double LANE = 12.0;
      /** The grapnel has caught somebody. */
      public static final int CAUGHT = 0;
      private int waited, swung = 60;

      public Rigger(EntityType<? extends Rigger> type, Level level) {
         super(type, level, null);
      }

      @Override
      public String shape() {
         return "rigger";
      }

      @Override
      protected boolean open() {
         return this.act() == DOWN;
      }

      /** A Ballast that could strike whoever is pulled to this one: now drawing back, or at least near. */
      private Ballast mate(boolean now) {
         for (Ballast one : this.level().getEntitiesOfClass(Ballast.class, this.getBoundingBox().inflate(9.0), b -> b.isAlive() && !b.asleep())) {
            if (!now || one.act() == Ballast.WEIGHT && one.age < Ballast.STRIKES) {
               return one;
            }
         }
         return null;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.swung--;
         if (this.gap <= 0) {
            if (distance < 2.9 && this.off(hunter) < 60.0F) {
               this.act(HOOK);
               return;
            }
            boolean sees = this.hasLineOfSight(hunter) && Math.abs(hunter.getY() - this.getY()) < 2.0;
            if (sees && distance > 3.5 && distance < LANE - 0.5) {
               this.face(hunter.getX(), hunter.getZ(), 14.0F);
               // it waits two seconds at most for a Ballast to draw back
               if (this.mate(false) == null || this.mate(true) != null || this.waited++ > 40) {
                  this.waited = 0;
                  if (this.swung <= 0 && this.random.nextInt(3) == 0 && ground(level, hunter.getX(), hunter.getY(), hunter.getZ())) {
                     this.swung = 200;
                     this.act(SWING);
                  } else {
                     this.act(GRAPNEL);
                  }
                  return;
               }
            }
         }
         if (distance < 4.5 && this.gap > 6) {
            // back, but only where there is something to stand on
            Vec3 off = this.position().subtract(hunter.position()).multiply(1, 0, 1).normalize().scale(5.0).add(this.position());
            if (this.tickCount % 10 == 0 && ground(level, off.x, this.getY(), off.z)) {
               this.getNavigation().moveTo(off.x, off.y, off.z, 1.15);
            }
            return;
         }
         this.stalk(hunter, 8.0, 1.0);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case GRAPNEL -> this.grapnel(level, hunter);
            case HOOK -> {
               if (this.age < HOOKS - 3 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 14.0F);
               }
               if (this.age == HOOKS) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 1.1F);
                  this.strikes(2.8, 100.0F, 0.8F, Wounds.Kind.BLEED);
               }
               if (this.age >= HOOKS + 14) {
                  this.done(28 + this.random.nextInt(20));
               }
            }
            case SWING -> {
               if (this.age == 1) {
                  if (hunter == null) {
                     this.done(20);
                     return;
                  }
                  this.from = this.position();
                  this.to = hunter.position();
                  this.face(this.to.x, this.to.z, 180.0F);
                  this.sound(SoundEvents.CROSSBOW_LOADING_START.value(), 1.4F, 0.8F);
                  this.markExactly(this.to.x, this.to.y, this.to.z, 1.6, LETS + SAILS, 0.8F, GateC5Square.VIOLET, null);
               }
               if (this.age == LETS) {
                  this.sound(SoundEvents.LEASH_KNOT_PLACE, 1.6F, 0.6F);
                  this.noPhysics = true;
               }
               if (this.age >= LETS && this.age <= LETS + SAILS) {
                  this.sail((this.age - LETS) / (double)SAILS, 3.0);
               }
               if (this.age >= LETS + SAILS + 16) {
                  this.done(40);
               } else if (this.age == LETS + SAILS) {
                  this.noPhysics = false;
               }
            }
            case DOWN -> {
               if (this.age >= 50) {
                  this.done(20);
               }
            }
            default -> this.done(20);
         }
      }

      private void grapnel(ServerLevel level, ServerPlayer hunter) {
         if (this.age % 5 == 1 && this.age < THROWS) {
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.7F, 1.3F + this.age * 0.02F);
         }
         if (this.age < THROWS - 5 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 14.0F);
         }
         if (this.age == THROWS) {
            this.sound(SoundEvents.CROSSBOW_SHOOT, 1.4F, 1.1F);
            ServerPlayer met = this.first(LANE, 1.2, 2.2);
            if (met != null && this.hasLineOfSight(met) && Fight.hurt(met, this.damageSources().mobAttack(this), this.power(0.6F)) && this.act() == GRAPNEL) {
               this.flag(CAUGHT, true);
               this.sound(SoundEvents.CHAIN_PLACE, 1.4F, 0.8F);
               // up to six blocks nearer, and never to a place with nothing under it
               double far = flat(this.getX(), this.getZ(), met);
               for (double by = Math.min(6.0, far - 2.2); by > 0.8; by -= 0.8) {
                  Vec3 to = met.position().add(this.position().subtract(met.position()).multiply(1, 0, 1).normalize().scale(by));
                  if (ground(level, to.x, this.getY(), to.z)) {
                     Fight.fling(met, new Vec3(to.x, this.getY(), to.z), 0.8);
                     break;
                  }
               }
            }
         }
         if (this.age >= THROWS + 22) {
            this.done(46 + this.random.nextInt(30));
         }
      }

      @Override
      protected void act(int act) {
         this.flag(CAUGHT, false);
         this.noPhysics = false;
         super.act(act);
      }

      @Override
      protected void parried(ServerPlayer player) {
         if (this.act() == GRAPNEL) {
            // the line is taut, and now it is the one that comes
            this.sound(SoundEvents.CHAIN_BREAK, 1.6F, 0.7F);
            Vec3 to = player.position().add(this.position().subtract(player.position()).multiply(1, 0, 1).normalize().scale(1.8));
            this.act(DOWN);
            if (ground(this.level(), to.x, player.getY(), to.z)) {
               Fight.fling(this, to, 0.9);
            }
         }
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.WOOD_HIT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.WOOD_BREAK;
      }
   }

   // ================================================================ the Ballast

   /** The stones that held a house level, still in their net. It goes first, and slowly. */
   public static class Ballast extends Townsfolk {
      public static final int WEIGHT = FIRST, DROP = FIRST + 1, DAZED = FIRST + 2, TOLL = FIRST + 3;
      public static final int STRIKES = 16, SQUATS = 20, SAILS = 14, TOLLS = 24;
      private int dropped = 80, toll = 60;

      public Ballast(EntityType<? extends Ballast> type, Level level) {
         super(type, level, null);
      }

      protected Ballast(EntityType<? extends Ballast> type, Level level, BossEvent.BossBarColor bar) {
         super(type, level, bar);
      }

      @Override
      public String shape() {
         return "ballast";
      }

      @Override
      protected int dying() {
         return 32;
      }

      @Override
      protected boolean open() {
         return this.act() == DAZED;
      }

      protected boolean tolls() {
         return false;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.dropped--;
         this.toll--;
         if (this.gap <= 0) {
            if (this.tolls() && this.toll <= 0 && distance < 16.0) {
               this.toll = 320;
               this.act(TOLL);
               return;
            }
            if (distance < 3.6 && this.off(hunter) < 50.0F) {
               this.act(WEIGHT);
               return;
            }
            // it draws back too when a Rigger near it is about to pull somebody in
            if (distance < 9.0 && !this.level().getEntitiesOfClass(Rigger.class, this.getBoundingBox().inflate(6.0), r -> r.isAlive() && r.act() == Rigger.GRAPNEL && r.age < Rigger.THROWS - 6).isEmpty()) {
               this.face(hunter.getX(), hunter.getZ(), 30.0F);
               this.act(WEIGHT);
               return;
            }
            if (this.dropped <= 0 && distance > 3.0 && distance < 7.0 && ground(level, hunter.getX(), hunter.getY(), hunter.getZ()) && Math.abs(hunter.getY() - this.getY()) < 1.5) {
               this.dropped = 150;
               this.act(DROP);
               return;
            }
         }
         this.stalk(hunter, 2.6, 1.0);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case WEIGHT -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.CHAIN_STEP, 1.6F, 0.5F);
               }
               if (this.age < STRIKES - 5 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 9.0F);
               }
               if (this.age == STRIKES) {
                  this.sound(SoundEvents.ANVIL_LAND, 0.8F, 0.6F);
                  this.strikes(this.tolls() ? 4.3 : 3.4, 120.0F, 1.1F, Wounds.Kind.DENT);
               }
               if (this.age >= STRIKES + 20) {
                  this.done(30);
               }
            }
            case DROP -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.GRAVEL_STEP, 1.8F, 0.5F);
               }
               if (this.age == 6) {
                  if (hunter == null) {
                     this.done(20);
                     return;
                  }
                  this.to = hunter.position();
                  double far = this.to.subtract(this.position()).horizontalDistance();
                  if (far > 7.0) {
                     this.to = this.position().lerp(this.to, 7.0 / far);
                  }
                  if (!ground(level, this.to.x, this.to.y, this.to.z)) {
                     this.done(20);
                     return;
                  }
                  this.face(this.to.x, this.to.z, 180.0F);
                  this.markExactly(this.to.x, this.to.y, this.to.z, 2.4, SQUATS + SAILS - 6, 1.3F, GateC5Square.VIOLET, () -> this.sound(SoundEvents.STONE_BREAK, 2.0F, 0.5F));
               }
               if (this.age == SQUATS) {
                  this.from = this.position();
                  this.noPhysics = true;
               }
               if (this.age >= SQUATS && this.age <= SQUATS + SAILS) {
                  this.sail((this.age - SQUATS) / (double)SAILS, 2.6);
               }
               if (this.age == SQUATS + SAILS) {
                  this.noPhysics = false;
               }
               if (this.age >= SQUATS + SAILS + 24) {
                  this.done(30);
               }
            }
            case DAZED -> {
               if (this.age >= 40) {
                  this.done(16);
               }
            }
            case TOLL -> {
               if (this.age == TOLLS) {
                  this.sound(SoundEvents.BELL_BLOCK, 3.0F, 0.7F);
                  this.sound(SoundEvents.BELL_RESONATE, 1.6F, 0.8F);
                  Fx.ring(level, this.getX(), this.getY() + 3.0, this.getZ(), 0xEBA22C);
                  for (Townsfolk one : level.getEntitiesOfClass(Townsfolk.class, new AABB(this.position(), this.position()).inflate(16.0), t -> t != this && t.isAlive() && t.act() == REST)) {
                     one.gap = 0;
                     if (one instanceof Rigger rigger) {
                        rigger.waited = 60;
                     }
                  }
               }
               if (this.age >= TOLLS + 14) {
                  this.done(20);
               }
            }
            default -> this.done(20);
         }
      }

      @Override
      protected void act(int act) {
         this.noPhysics = false;
         super.act(act);
      }

      @Override
      protected void parried(ServerPlayer player) {
         if (this.act() == WEIGHT) {
            this.toll = Math.max(this.toll, 0) + 260;
            this.sound(SoundEvents.ANVIL_LAND, 1.4F, 1.4F);
            this.act(DAZED);
         }
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.STONE_HIT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.DEEPSLATE_BREAK;
      }
   }

   /** Twice a Ballast's worth of stone, and a bell for a hat: when it tolls, the others begin. Only with the twist of double elites. */
   public static final class Foreman extends Ballast {
      public Foreman(EntityType<? extends Foreman> type, Level level) {
         super(type, level, BossEvent.BossBarColor.WHITE);
      }

      @Override
      public String shape() {
         return "foreman";
      }

      @Override
      protected boolean tolls() {
         return true;
      }
   }
}
