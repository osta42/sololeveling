package com.sololeveling;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** What gets up in the Unreaped Field (docs/gates/e2-unreaped-field.md, sections 2 and 7): the mawkin, which moves while nobody looks, and the stook. */
public abstract class GateE2Folk extends FloorMob {
   /** Cold blue: the only warning in all that gold. */
   static final int BLUE = 0x66C8FF, GOLD = 0xE8B040;

   GateE2Folk(EntityType<? extends GateE2Folk> type, Level level) {
      super(type, level);
   }

   protected GateE2Fight field() {
      return this.stage instanceof GateStage gate ? GateE2Fight.of(gate) : null;
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            GateE2Folk.this.yBodyRot = GateE2Folk.this.getYRot();
            GateE2Folk.this.yHeadRot = GateE2Folk.this.getYRot();
         }
      };
   }

   /** They wake one by one, and never more together than the hunters can watch. */
   @Override
   protected double senses() {
      return this.stage instanceof GateStage gate && gate.awake() >= gate.most() ? 0.0 : 11.0;
   }

   /** Struck in its sleep it wakes alone: the whole field at once would be too many. */
   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && this.asleep() && source.getEntity() != null) {
         this.rouse();
         this.done(5);
      }
      return super.hurt(source, amount);
   }

   protected void straw(int many) {
      if (this.level() instanceof ServerLevel level) {
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HAY_BLOCK.defaultBlockState()), this.getX(), this.getY() + this.getBbHeight() * 0.6, this.getZ(), many, 0.35, 0.5, 0.35, 0.05);
      }
   }

   @Override
   protected int dying() {
      return 22;
   }

   @Override
   protected void tickDeath() {
      this.deathTime++;
      if (this.level() instanceof ServerLevel) {
         if (this.deathTime % 5 == 1) {
            this.straw(12);
         }
         if (this.deathTime >= this.dying()) {
            this.remove(RemovalReason.KILLED);
         }
      }
   }

   /** The ears nod where it goes through standing wheat. */
   protected void rustle(GateE2Fight f) {
      if (f != null && this.tickCount % 3 == 0) {
         f.wheat.bend(f.stage.x(this.getX()), f.stage.z(this.getZ()));
      }
   }

   // ---------------------------------------------------------------- the mawkin

   /** A scarecrow. {@link #form} is the pose it stands in, from 1 to {@link #POSES}; its art shows nothing between two poses. */
   public static final class Mawkin extends GateE2Folk {
      /** Stands because it is looked at; its arm comes down; it has struck and is only straw for a while. */
      public static final int STILL = FIRST, RAKE = 11, SPENT = 12;
      public static final int LANDS = 16, STIFF = 30, POSES = 6;
      /** Caught in the act: for its art. */
      public static final int CAUGHT = 2;
      static final double RING = 1.6;
      private int unseen, caught, paces, stuck;
      private double nearest = 99, markX, markZ;

      Mawkin(EntityType<? extends Mawkin> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "mawkin";
      }

      @Override
      protected int waking() {
         return 2;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.stuck = 0;
         this.nearest = 99;
      }

      private int lag() {
         return this.stage instanceof GateStage gate && gate.red ? 3 : 6;
      }

      @Override
      protected void act(int act) {
         if (act != STILL && this.flag(CAUGHT)) {
            this.flag(CAUGHT, false);
            this.caught = 0;
         }
         super.act(act);
      }

      private void stand() {
         this.getNavigation().stop();
         Vec3 v = this.getDeltaMovement();
         if (this.hurtTime == 0) {
            this.setDeltaMovement(0, Math.min(0, v.y), 0);
         }
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         GateE2Fight f = this.field();
         if (f == null || !this.isAlive() || this.asleep()) {
            return;
         }
         if (!f.sight.watched(this)) {
            this.unseen++;
            return;
         }
         this.unseen = 0;
         int act = this.act();
         if (act == REST) {
            this.stand();
            this.act(STILL);
         } else if (act == RAKE && this.age < LANDS) {
            // turned round in time: the arm stops in the air
            this.clearFloor();
            this.act(STILL);
            this.caught = STIFF;
            this.flag(CAUGHT, true);
            this.stand();
            this.sound(SoundEvents.BAMBOO_BREAK, 1.4F, 0.5F);
            this.sound(SoundEvents.LEASH_KNOT_BREAK, 1.2F, 0.6F);
            Fx.shards(level, this.getX(), this.getY() + 1.8, this.getZ(), 10, 0.3, 0.2, BLUE);
            f.once("intime");
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         GateE2Fight f = this.field();
         if (f == null) {
            return;
         }
         // only ever here while nobody looks
         if (distance <= 2.7 && Math.abs(hunter.getY() - this.getY()) < 2 && this.gap <= 0 && f.turn(this, hunter)) {
            this.markX = hunter.getX();
            this.markZ = hunter.getZ();
            this.form(5);
            this.act(RAKE);
            return;
         }
         this.stalk(hunter, 2.1, distance > 9 ? 1.25 : 1.0);
         if (this.getNavigation().isDone()) {
            this.face(hunter.getX(), hunter.getZ(), 40);
         }
         if (distance > 2.6) {
            this.rustle(f);
            if (this.paces++ % 8 == 0) {
               if (this.paces == 1) {
                  this.sound(SoundEvents.FENCE_GATE_OPEN, 0.8F, 0.5F);
                  f.once("moved");
               }
               this.sound(this.random.nextInt(3) == 0 ? SoundEvents.LADDER_STEP : SoundEvents.CROP_BREAK, 0.75F, 0.55F + this.random.nextFloat() * 0.2F);
               // from one pose to the next, never the same twice
               int next = distance < 4.5 ? 4 + this.random.nextInt(3) : 1 + this.random.nextInt(4);
               this.form(next == this.form() ? 1 + next % POSES : next);
            }
         }
         // no way to its hunter: it is somewhere else when they next look
         if (distance < this.nearest - 0.5 || distance < 4) {
            this.nearest = distance;
            this.stuck = 0;
         } else if (++this.stuck > 200) {
            this.stuck = 0;
            this.nearest = 99;
            f.elsewhere(this, hunter);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         GateE2Fight f = this.field();
         switch (act) {
            case STILL -> {
               this.stand();
               this.paces = 0;
               if (this.caught > 0) {
                  if (--this.caught == 0) {
                     this.flag(CAUGHT, false);
                  }
               } else if (this.unseen >= this.lag()) {
                  this.done(Math.max(this.gap, 6));
               }
            }
            case RAKE -> {
               this.stand();
               this.face(this.markX, this.markZ, 30);
               if (this.age == 1) {
                  this.sound(SoundEvents.FENCE_GATE_CLOSE, 1.6F, 0.5F);
                  this.sound(SoundEvents.LEASH_KNOT_PLACE, 1.6F, 0.5F);
               }
               if (this.age % 2 == 1 && this.age < LANDS) {
                  circle(level, this.markX, this.getY() + 0.12, this.markZ, RING, BLUE, 16);
               }
               if (this.age == LANDS) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.6F);
                  for (ServerPlayer player : this.hunters(6)) {
                     if (flat(this.markX, this.markZ, player) <= RING + 0.3 && Math.abs(player.getY() - this.getY()) < 2.2 && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(1.0F))) {
                        Fight.throwBack(player, this.getX(), this.getZ(), this.throwing(), 0.3);
                     }
                  }
                  this.straw(8);
                  if (f != null) {
                     f.struck(this);
                  }
                  this.form(6);
                  this.act(SPENT);
               }
            }
            default -> {
               this.stand();
               if (this.age >= 50) {
                  this.done(8);
               }
            }
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         return super.hurt(source, !this.level().isClientSide && this.caught > 0 ? amount * 1.5F : amount);
      }
   }

   // ---------------------------------------------------------------- the stook

   /** A sheaf that got up. Nobody set it to keep watch, so it does as it likes. */
   public static final class Stook extends GateE2Folk {
      public static final int CHAFF = FIRST, LEAP = 11, DOWN = 12;
      public static final int THROWS = 14, LEAPS = 13;
      private boolean hit;
      private int chaff = 40;

      Stook(EntityType<? extends Stook> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "stook";
      }

      @Override
      protected int waking() {
         return 16;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.CROP_BREAK, 1.2F, 1.1F);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.chaff = Math.max(0, this.chaff - 1);
         if (!this.asleep() && this.getDeltaMovement().horizontalDistanceSqr() > 0.004) {
            this.rustle(this.field());
            if (this.tickCount % 7 == 0) {
               this.sound(SoundEvents.CROP_BREAK, 0.4F, 1.5F);
            }
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         GateE2Fight f = this.field();
         boolean may = this.gap <= 0 && (f == null || f.turn(this, hunter));
         if (may && this.chaff == 0 && distance > 3 && distance < 9 && GateE2Sight.clear(level, this.getEyePosition(), hunter.getEyePosition())) {
            this.act(CHAFF);
         } else if (may && distance < 3.8) {
            this.act(LEAP);
         } else if (may) {
            this.stalk(hunter, 3.2, 1.0);
         } else if (distance > 6.5) {
            this.stalk(hunter, 5.5, 1.0);
         } else if (this.tickCount % 12 == 0) {
            // round the hunter, so that they must turn
            double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()) + ((this.getId() & 1) * 2 - 1) * 0.7;
            this.getNavigation().moveTo(hunter.getX() + Math.cos(a) * 5, this.getY(), hunter.getZ() + Math.sin(a) * 5, 1.0);
         } else if (this.getNavigation().isDone()) {
            this.face(hunter.getX(), hunter.getZ(), 16);
         }
      }

      @Override
      protected void parried(ServerPlayer player) {
         super.parried(player);
         this.act(DOWN);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case CHAFF -> {
               this.getNavigation().stop();
               if (hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 14);
               }
               if (this.age == 1 && hunter != null) {
                  this.sound(SoundEvents.AZALEA_LEAVES_BREAK, 1.2F, 0.7F);
                  double x = hunter.getX(), y = hunter.getY(), z = hunter.getZ();
                  this.markExactly(x, y, z, 1.6, THROWS, 0.35F, BLUE, () -> this.lands(level, x, y, z));
               }
               if (this.age == THROWS - 4) {
                  this.sound(SoundEvents.SNOWBALL_THROW, 1.0F, 0.6F);
               }
               if (this.age >= THROWS + 10) {
                  this.chaff = 160;
                  this.done(24);
               }
            }
            case LEAP -> {
               this.getNavigation().stop();
               if (this.age < LEAPS - 3 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 18);
               }
               if (this.age == 1) {
                  this.hit = false;
                  this.sound(SoundEvents.CROP_BREAK, 1.2F, 0.5F);
               }
               if (this.age < LEAPS && this.age % 3 == 1) {
                  Vec3 at = this.ahead(2.4);
                  circle(level, at.x, this.getY() + 0.12, at.z, 1.1, BLUE, 12);
               }
               if (this.age == LEAPS) {
                  this.lunge(0.62, 0.3);
                  this.sound(SoundEvents.PLAYER_ATTACK_WEAK, 1.0F, 1.4F);
               }
               if (this.age > LEAPS && this.age < LEAPS + 9 && !this.hit) {
                  this.hit = this.swing(1.3, 150, 0.7F) > 0;
               }
               if (this.act() == LEAP && this.age >= LEAPS + 10) {
                  this.act(DOWN);
               }
            }
            default -> {
               this.getNavigation().stop();
               if (this.age % 6 == 0) {
                  this.straw(3);
               }
               if (this.age >= 26) {
                  this.done(18);
               }
            }
         }
      }

      /** Where the chaff comes down: whoever is in it sees nothing for two seconds. */
      private void lands(ServerLevel level, double x, double y, double z) {
         level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.HAY_BLOCK.defaultBlockState()), x, y + 1.6, z, 60, 0.8, 0.7, 0.8, 0);
         level.playSound(null, x, y, z, SoundEvents.SAND_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, 1.4F);
         GateE2Fight f = this.field();
         for (ServerPlayer player : this.hunters(16)) {
            if (f != null && flat(x, z, player) <= 1.7 && Math.abs(player.getY() - y) < 2 && Fight.fair(player)) {
               f.dust(player);
            }
         }
      }
   }
}
