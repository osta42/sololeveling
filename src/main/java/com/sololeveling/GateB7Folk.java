package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The guests of the Long Odds: what they will do is on their dice, their chips, their reels (docs/gates/b7-long-odds.md, 7). */
public abstract class GateB7Folk extends FloorMob {
   static final int VIOLET = GateB7Table.VIOLET;
   protected boolean parried;
   protected final Set<UUID> hit = new HashSet<>();

   GateB7Folk(EntityType<? extends GateB7Folk> type, Level level) {
      super(type, level);
   }

   GateB7Folk(EntityType<? extends GateB7Folk> type, Level level, BossEvent.BossBarColor bar) {
      super(type, level, bar);
   }

   protected GateB7Table table() {
      return GateB7Table.of(this.stage);
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            GateB7Folk.this.yBodyRot = GateB7Folk.this.getYRot();
            GateB7Folk.this.yHeadRot = GateB7Folk.this.getYRot();
         }
      };
   }

   @Override
   protected double senses() {
      return this.stage instanceof GateStage gate && gate.awake() >= gate.most() ? 0.0 : 12.0;
   }

   /** Struck in its sleep it wakes alone: a whole room at once would be too many. */
   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && this.asleep() && source.getEntity() != null) {
         this.rouse();
         this.done(5);
      }
      return super.hurt(source, amount);
   }

   @Override
   protected void parried(ServerPlayer player) {
      super.parried(player);
      this.parried = true;
      GateB7Table t = this.table();
      if (t != null) {
         t.parried = true;
      }
   }

   protected boolean may(int ticks) {
      GateB7Table t = this.table();
      return t == null || t.may(this, ticks);
   }

   protected void stay() {
      this.getNavigation().stop();
      if (this.hurtTime == 0) {
         this.setDeltaMovement(0, Math.min(0, this.getDeltaMovement().y), 0);
      }
   }

   protected void turn(ServerPlayer hunter, float speed) {
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), speed);
      }
   }

   /** Violet points on the floor along two lines before it. */
   protected static void lane(ServerLevel level, Vec3 at, float yaw, double from, double to, double half) {
      var dust = new DustParticleOptions(Vec3.fromRGB24(VIOLET).toVector3f(), 1.4F);
      double a = Math.toRadians(yaw), sx = -Math.sin(a), sz = Math.cos(a);
      for (double d = from; d <= to; d += 0.6) {
         for (int k = half == 0 ? 1 : -1; k <= 1; k += 2) {
            level.sendParticles(dust, at.x + sx * d + sz * half * k, at.y + 0.15, at.z + sz * d - sx * half * k, 1, 0, 0, 0, 0);
         }
      }
   }

   /** Violet points along the edge of a fan. */
   protected static void fan(ServerLevel level, Vec3 at, float yaw, float arc, double radius) {
      var dust = new DustParticleOptions(Vec3.fromRGB24(VIOLET).toVector3f(), 1.5F);
      int n = (int)(radius * Math.toRadians(arc) / 0.6) + 2;
      for (int i = 0; i <= n; i++) {
         double a = Math.toRadians(yaw - arc / 2 + arc * i / n);
         level.sendParticles(dust, at.x - Math.sin(a) * radius, at.y + 0.15, at.z + Math.cos(a) * radius, 1, 0, 0, 0, 0);
      }
   }

   /** Runs whoever stands in its way down, each once. */
   protected void rams(double reach, float power, double back) {
      for (ServerPlayer player : this.hunters(reach + 3)) {
         if (flat(this.getX(), this.getZ(), player) <= reach && Math.abs(player.getY() - this.getY()) < 2.2 && this.off(player) < 100 && this.hit.add(player.getUUID())
            && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
            Fight.throwBack(player, this.getX(), this.getZ(), back, 0.35);
         }
      }
   }

   protected void chips(int many) {
      if (this.level() instanceof ServerLevel level) {
         int[] c = {0xB82A34, 0x1F7350, 0xD8A63C, 0xF2EAD8};
         for (int i = 0; i < many; i++) {
            Fx.shards(level, this.getX(), this.getY() + this.getBbHeight() * 0.6, this.getZ(), 1, 0.35, 0.25, c[i % 4]);
         }
      }
   }

   @Override
   protected void tickDeath() {
      this.deathTime++;
      if (this.level() instanceof ServerLevel) {
         if (this.deathTime == 1) {
            this.noPhysics = false;
            this.setNoGravity(false);
            this.sound(SoundEvents.CHAIN_FALL, 1.4F, 1.3F);
         }
         if (this.deathTime % 5 == 1) {
            this.chips(6);
         }
         if (this.deathTime >= this.dying()) {
            this.remove(RemovalReason.KILLED);
         }
      }
   }

   // ---------------------------------------------------------------- the punter

   /** Evening clothes and a die for a head. {@link #form} is what is on top of it. */
   public static final class Punter extends GateB7Folk {
      public static final int ROLL = FIRST, CANE = 11, LUNGE = 12, DOUBLE = 13, TRIP = 14, SPENT = 15;
      public static final int ROLLS = 16, CANES = 12, LUNGES = 15, SECOND = 24, TRIPS = 34;

      Punter(EntityType<? extends Punter> type, Level level) {
         super(type, level);
      }

      /** Two sorts of guests in one crowd. */
      @Override
      public String shape() {
         return (this.getId() & 1) == 0 ? "punter" : "lady";
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.BONE_BLOCK_HIT, 1.0F, 1.4F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gap <= 0 && distance < 5.2 && Math.abs(hunter.getY() - this.getY()) < 2 && this.may(ROLLS + 30)) {
            this.form(1 + this.random.nextInt(6));
            this.act(ROLL);
            return;
         }
         this.stalk(hunter, this.gap > 0 ? 3.4 : 2.2, 1.0);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act != LUNGE || this.age < LUNGES) {
            this.stay();
         }
         switch (act) {
            case ROLL -> {
               this.turn(hunter, 14);
               if (this.age % 3 == 1 && this.age < 13) {
                  this.sound(SoundEvents.BONE_BLOCK_STEP, 0.9F, 1.2F + this.random.nextFloat() * 0.6F);
               }
               if (this.age == 13) {
                  this.sound(SoundEvents.BONE_BLOCK_PLACE, 1.2F, 0.8F + this.form() * 0.1F);
               }
               if (this.age >= ROLLS) {
                  this.parried = false;
                  this.hit.clear();
                  this.act(this.form() <= 2 ? TRIP : this.form() <= 4 ? CANE : this.form() == 5 ? LUNGE : DOUBLE);
               }
            }
            case CANE, DOUBLE -> {
               this.turn(hunter, this.age < 6 ? 10 : 2);
               int last = act == DOUBLE ? SECOND : CANES;
               if (this.age < last && this.age % 3 == 1) {
                  fan(level, this.position(), this.getYRot(), 110, 2.8);
               }
               if (this.age == 1 || act == DOUBLE && this.age == CANES + 1) {
                  this.sound(SoundEvents.PLAYER_ATTACK_WEAK, 1.0F, 0.7F);
               }
               if (this.age == CANES || this.age == last) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, 1.3F);
                  if (!this.parried) {
                     this.swing(2.6, 110, 0.9F);
                  }
               }
               if (this.age >= last + 2) {
                  this.act(SPENT);
               }
            }
            case LUNGE -> {
               if (this.age < 9) {
                  this.turn(hunter, 14);
               }
               if (this.age < LUNGES && this.age % 3 == 1) {
                  lane(level, this.position(), this.getYRot(), 0.6, 6, 0.6);
               }
               if (this.age == LUNGES) {
                  this.sound(SoundEvents.TRIDENT_THROW.value(), 0.9F, 1.4F);
               }
               if (this.age >= LUNGES && this.age < LUNGES + 7 && !this.parried) {
                  this.lunge(0.86, this.getDeltaMovement().y);
                  this.rams(1.5, 1.0F, 3);
               }
               if (this.age >= LUNGES + 9) {
                  this.act(SPENT);
               }
            }
            case TRIP -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.PLAYER_SMALL_FALL, 1.4F, 0.8F);
                  this.sound(SoundEvents.BONE_BLOCK_FALL, 1.2F, 0.8F);
               }
               if (this.age >= TRIPS) {
                  this.done(14);
               }
            }
            default -> {
               if (this.age >= (this.parried ? 34 : 18)) {
                  this.done(24 + this.random.nextInt(20));
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- the stake

   /** A pile of chips: as high as its health. */
   public static final class Stake extends GateB7Folk {
      public static final int ROLL = FIRST, SPILL = 11, DOWN = 12;
      public static final int ROLLS = 18, SPILLS = 16;
      static final double FAR = 9, RING = 2.2;

      Stake(EntityType<? extends Stake> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "stake";
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.CHAIN_PLACE, 1.2F, 1.4F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gap <= 0 && Math.abs(hunter.getY() - this.getY()) < 1.5) {
            if (distance < 2.4 && this.may(SPILLS + 6)) {
               this.act(SPILL);
               return;
            }
            if (distance > 3 && distance < 9 && this.getSensing().hasLineOfSight(hunter) && this.may(ROLLS + 18)) {
               this.act(ROLL);
               return;
            }
         }
         this.stalk(hunter, 1.9, 1.0);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case ROLL -> {
               if (this.age == 1) {
                  this.parried = false;
                  this.hit.clear();
                  this.sound(SoundEvents.CHAIN_STEP, 1.6F, 0.7F);
               }
               if (this.age < ROLLS) {
                  this.stay();
                  if (this.age < 11) {
                     this.turn(hunter, 14);
                  }
                  if (this.age % 3 == 1) {
                     lane(level, this.position(), this.getYRot(), 0.8, FAR, 0.7);
                  }
                  return;
               }
               if (this.age % 3 == 0) {
                  this.sound(SoundEvents.DEEPSLATE_STEP, 1.2F, 1.4F);
               }
               this.lunge(0.62, this.getDeltaMovement().y);
               this.rams(1.35, 1.0F, 4);
               if (this.parried || this.age > ROLLS + 2 && this.horizontalCollision) {
                  this.sound(SoundEvents.CHAIN_BREAK, 1.6F, 0.8F);
                  this.chips(16);
                  this.stay();
                  this.act(DOWN);
               } else if (this.age >= ROLLS + 15) {
                  this.stay();
                  this.done(30);
               }
            }
            case SPILL -> {
               this.stay();
               if (this.age < SPILLS && this.age % 3 == 1) {
                  circle(level, this.getX(), this.getY() + 0.15, this.getZ(), RING, VIOLET, 22);
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.CHAIN_HIT, 1.4F, 0.8F);
               }
               if (this.age == SPILLS) {
                  this.sound(SoundEvents.CHAIN_FALL, 2.0F, 1.0F);
                  this.chips(26);
                  Fight.burst(this, this.getX(), this.getY(), this.getZ(), RING, this.power(0.8F), 2.5);
               }
               if (this.age >= SPILLS + 22) {
                  this.done(34);
               }
            }
            default -> {
               this.stay();
               if (this.age >= 40) {
                  this.done(16);
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- the sleight

   /** Two gloves and a pack of cards. */
   public static final class Sleight extends GateB7Folk {
      public static final int FAN = FIRST, CLAP = 11;
      public static final int THROWS = 16, CLAPS = 6;
      private int clap = 30;
      private float side = 1;

      Sleight(EntityType<? extends Sleight> type, Level level) {
         super(type, level);
         this.setNoGravity(true);
         this.moveControl = new MoveControl(this) {
            @Override
            public void tick() {
               if (this.operation == Operation.MOVE_TO) {
                  this.operation = Operation.WAIT;
                  Sleight.this.steer(new Vec3(this.wantedX, this.wantedY, this.wantedZ), 0.24);
               }
            }
         };
      }

      @Override
      public String shape() {
         return "sleight";
      }

      @Override
      public boolean causeFallDamage(float distance, float by, DamageSource source) {
         return false;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.side = this.random.nextBoolean() ? 1 : -1;
         this.sound(SoundEvents.BOOK_PAGE_TURN, 1.4F, 1.3F);
      }

      private void steer(Vec3 to, double speed) {
         Vec3 d = to.subtract(this.position());
         double l = d.length();
         Vec3 want = l < 0.4 ? Vec3.ZERO : d.scale(Math.min(speed, l * 0.3) / l);
         this.setDeltaMovement(this.getDeltaMovement().scale(0.7).add(want.scale(0.4)));
         this.hasImpulse = true;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.clap = Math.max(0, this.clap - 1);
         if (this.isAlive() && !this.asleep() && this.clap == 0 && this.act() != CLAP && this.act() != WAKE && this.act() != REEL && (this.hurtTime > 0 || this.act() == REST && !this.hunters(3).isEmpty())) {
            this.clap = 100;
            this.act(CLAP);
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean sees = this.getSensing().hasLineOfSight(hunter);
         if (this.gap <= 0 && distance < 13 && distance > 2.5 && sees && this.may(THROWS + 4)) {
            this.act(FAN);
            return;
         }
         if (this.tickCount % 70 == 0 || this.horizontalCollision) {
            this.side = -this.side;
         }
         if (!sees) {
            // the shortest way: up or down first, then toward them
            this.steer(new Vec3(hunter.getX(), hunter.getY() + 1.6, hunter.getZ()), 0.24);
         } else {
            double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()) + 0.35 * this.side;
            this.steer(new Vec3(hunter.getX() + Math.cos(a) * 7.5, hunter.getY() + 1.5 + 0.3 * Math.sin(this.tickCount * 0.12), hunter.getZ() + Math.sin(a) * 7.5), 0.24);
         }
         this.turn(hunter, 18);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         this.setDeltaMovement(this.getDeltaMovement().scale(0.6));
         if (act == FAN) {
            this.turn(hunter, 18);
            if (this.age == 1) {
               this.sound(SoundEvents.BOOK_PAGE_TURN, 1.4F, 0.8F);
            }
            if (this.age < THROWS && this.age % 3 == 1) {
               for (int i = -1; i <= 1; i++) {
                  lane(level, this.position(), this.getYRot() + i * 14, 0.8, 5, 0);
               }
            }
            if (this.age == THROWS && hunter != null && this.table() != null) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, 1.8F);
               Vec3 from = this.position().add(0, 0.5, 0), d = hunter.position().add(0, 1.0, 0).subtract(from);
               float pitch = (float)-Math.toDegrees(Mth.atan2(d.y, d.horizontalDistance()));
               for (int i = -1; i <= 1; i++) {
                  this.table().throwCard(this, from, this.getYRot() + i * 14, pitch, 14, 0.6F, false);
               }
            }
            if (this.age >= THROWS + 12) {
               this.done(44 + this.random.nextInt(26));
            }
            return;
         }
         if (this.age == CLAPS) {
            this.sound(SoundEvents.WOOL_HIT, 2.0F, 1.6F);
            Fx.motes(level, this.getX(), this.getY() + 0.5, this.getZ(), 12, 0.3, 0.05, VIOLET);
            // six blocks from here, in free air it can see
            for (int i = 0; i < 16; i++) {
               double a = this.random.nextDouble() * Math.PI * 2, r = 4.5 + this.random.nextDouble() * 2;
               Vec3 to = this.position().add(Math.cos(a) * r, 0, Math.sin(a) * r);
               if (level.noCollision(this, this.getBoundingBox().move(to.subtract(this.position())).inflate(0.1))
                  && level.clip(new net.minecraft.world.level.ClipContext(this.getEyePosition(), to.add(0, 0.5, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this)).getType() == net.minecraft.world.phys.HitResult.Type.MISS) {
                  this.teleportTo(to.x, to.y, to.z);
                  break;
               }
            }
            Fx.motes(level, this.getX(), this.getY() + 0.5, this.getZ(), 12, 0.3, 0.05, VIOLET);
         }
         if (this.age >= CLAPS + 8) {
            this.done(Math.max(this.gap, 10));
         }
      }
   }
}
