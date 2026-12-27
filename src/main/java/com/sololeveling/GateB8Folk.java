package com.sololeveling;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Who still tends the flower: the Pruner, the Waterer, the Bulb, and the Head Gardener. */
public final class GateB8Folk {
   private GateB8Folk() {
   }

   /** What all of them share: they look where they were turned, take turns, and stand open once parried. */
   public abstract static class Hand extends FloorMob {
      public static final int OPEN = 40;
      private int open;
      protected boolean parried;

      Hand(EntityType<? extends Hand> type, Level level) {
         super(type, level);
      }

      Hand(EntityType<? extends Hand> type, Level level, BossEvent.BossBarColor bar) {
         super(type, level, bar);
      }

      @Override
      protected BodyRotationControl createBodyControl() {
         return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
               Hand.this.yBodyRot = Hand.this.getYRot();
               Hand.this.yHeadRot = Hand.this.getYRot();
            }
         };
      }

      protected boolean may() {
         GateB8Bloom all = GateB8Bloom.of(this.stage);
         return this.gap <= 0 && (all == null || all.turn());
      }

      @Override
      protected void parried(ServerPlayer player) {
         super.parried(player);
         this.parried = true;
      }

      protected void opened(int ticks) {
         this.parried = false;
         this.open = ticks;
         Holds.drop(this);
         this.act(OPEN);
      }

      @Override
      public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
         return false;
      }

      @Override
      protected final void attack(ServerLevel level, int act) {
         if (act == OPEN) {
            this.getNavigation().stop();
            if (this.age >= this.open) {
               this.done(14);
            }
            return;
         }
         if (this.age <= 1) {
            this.parried = false;
         }
         this.blow(level, act, this.nearest());
      }

      protected abstract void blow(ServerLevel level, int act, ServerPlayer hunter);

      protected void end(int at, int gap, int open) {
         if (this.parried) {
            this.opened(open);
         } else if (this.age >= at) {
            this.done(gap);
         }
      }

      protected void turn(ServerPlayer hunter, float speed) {
         if (hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), speed);
         }
      }

      protected void glint(ServerLevel level, double up) {
         Vec3 at = this.ahead(0.9);
         Fx.shards(level, at.x, this.getY() + up, at.z, 5, 0.1, 0.12, GateB8Bloom.WHITE);
         this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 0.9F, 1.8F);
      }

      /** Goes round a hunter at this distance, if the stair is wide enough for it. */
      protected void round(ServerPlayer hunter, double far, double speed) {
         if (this.tickCount % 12 == 0 || this.getNavigation().isDone()) {
            for (int way = this.getId() % 2 == 0 ? 1 : -1, tries = 0; tries < 2; tries++, way = -way) {
               double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()) + 0.6 * way;
               Vec3 to = new Vec3(hunter.getX() + Math.cos(a) * far, hunter.getY(), hunter.getZ() + Math.sin(a) * far);
               if (this.ground(to)) {
                  this.getNavigation().moveTo(to.x, to.y, to.z, speed);
                  return;
               }
            }
            this.getNavigation().stop();
         }
      }

      /** Whether there is ground to stand on there, and room; half a step up or down counts too. */
      protected boolean ground(Vec3 at) {
         Level level = this.level();
         for (int dy = 1; dy >= -1; dy--) {
            BlockPos p = BlockPos.containing(at).above(dy);
            if (!level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty() && level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()) {
               return true;
            }
         }
         return false;
      }

      protected void back(ServerPlayer hunter, double far, double speed) {
         if (this.tickCount % 10 == 0) {
            Vec3 away = this.position().add(this.position().subtract(hunter.position()).multiply(1, 0, 1).normalize().scale(far));
            if (this.ground(away)) {
               this.getNavigation().moveTo(away.x, away.y, away.z, speed);
            }
         }
         this.turn(hunter, 14);
      }

      protected int along(double far, double half, float power, double thrown, Wounds.Kind wound) {
         double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
         int hit = 0;
         for (ServerPlayer one : this.hunters(far + 3)) {
            double px = one.getX() - this.getX(), pz = one.getZ() - this.getZ(), along = px * dx + pz * dz, across = Math.abs(px * dz - pz * dx);
            if (along > -0.3 && along < far && across < half + 0.3 && Math.abs(one.getY() - this.getY()) < 2.2 && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(power))) {
               Fight.throwBack(one, this.getX(), this.getZ(), thrown, 0.28);
               if (wound != null) {
                  Wounds.add(one, wound, this, 1);
               }
               hit++;
            }
         }
         return hit;
      }

      protected void lane(ServerLevel level, double far, double half) {
         GateB8Bloom.lane(level, this.position(), this.getYRot(), far, half);
      }
   }


   // ---------------------------------------------------------------- the Pruner

   /** Thin as a cane, with shears as long as itself. */
   public static final class Pruner extends Hand {
      public static final int SNIP = FIRST, LOP = FIRST + 1;
      private long lop;

      public Pruner(EntityType<? extends Pruner> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "pruner";
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean flat = Math.abs(hunter.getY() - this.getY()) < 1.6;
         if (distance > 3.4 && distance < 7 && flat && level.getGameTime() > this.lop && this.may()) {
            this.lop = level.getGameTime() + 120;
            this.act(LOP);
         } else if (distance < 3.2 && flat && this.may()) {
            this.act(SNIP);
         } else if (this.gap > 12 && distance < 6) {
            this.round(hunter, 4.8, 1.0);
            this.turn(hunter, 12);
         } else {
            this.stalk(hunter, 2.4, 1.0);
         }
      }

      @Override
      protected void blow(ServerLevel level, int act, ServerPlayer hunter) {
         if (act == SNIP) {
            if (this.age < 10) {
               this.turn(hunter, 16);
            }
            if (this.age == 2) {
               this.sound(SoundEvents.SHEEP_SHEAR, 1.2F, 0.6F);
            }
            if (this.age == 10) {
               this.glint(level, 1.4);
            }
            if (this.age == 16) {
               this.sound(SoundEvents.SHEEP_SHEAR, 1.8F, 1.1F);
               this.along(3.5, 0.8, 1.0F, 1, Wounds.Kind.BLEED);
            }
            this.end(38, 24, 34);
         } else if (act == LOP) {
            // two quick steps and a cut from below
            if (this.age < 13) {
               this.turn(hunter, 14);
            }
            if (this.age == 7 || this.age == 12) {
               this.lane(level, 6.4, 0.8);
            }
            if (this.age == 13) {
               this.glint(level, 0.8);
            }
            if (this.age >= 16 && this.age < 21 && this.ground(this.ahead(1.2))) {
               this.lunge(0.75, this.getDeltaMovement().y);
            }
            if (this.age == 20) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.3F, 1.2F);
               this.swing(3.0, 110, 1.1F);
            }
            this.end(46, 28, 36);
         } else {
            this.done(10);
         }
      }
   }

   // ---------------------------------------------------------------- the Waterer

   /** It has gone on watering. What is in the can is not water. */
   public static final class Waterer extends Hand {
      public static final int POUR = FIRST, SPRAY = FIRST + 1;
      private long pour;

      public Waterer(EntityType<? extends Waterer> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "waterer";
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (distance < 3.6 && this.may()) {
            this.act(SPRAY);
         } else if (distance > 3.6 && distance < 13 && level.getGameTime() > this.pour && this.hasLineOfSight(hunter) && this.may()) {
            this.pour = level.getGameTime() + 95;
            this.act(POUR);
         } else if (distance < 6) {
            this.back(hunter, 4, 0.95);
         } else {
            this.stalk(hunter, 9, 1.0);
         }
      }

      @Override
      protected void blow(ServerLevel level, int act, ServerPlayer hunter) {
         if (act == POUR) {
            if (this.age < 14) {
               this.turn(hunter, 14);
            }
            if (this.age == 1 && hunter != null) {
               this.sound(SoundEvents.BUCKET_FILL_LAVA, 1.4F, 0.8F);
               Vec3 at = hunter.position();
               this.mark(at.x, at.y, at.z, 1.7, 28, 0.9F, GateB8Bloom.BLUE, () -> {
                  this.patch(at.x, at.y, at.z, 2.0, 60, false);
                  this.sound(SoundEvents.LAVA_EXTINGUISH, 1.2F, 0.7F);
               });
               this.stage.after(15, () -> {
                  if (this.isAlive()) {
                     this.sound(SoundEvents.BUCKET_EMPTY_LAVA, 1.4F, 0.9F);
                     Fight.hurl(this, this.position().add(0, 1.8, 0), at, Blocks.MAGMA_BLOCK.defaultBlockState(), 0.45F, 0.0F, 0.1);
                  }
               });
            }
            this.end(46, 28, 26);
         } else if (act == SPRAY) {
            if (this.age < 12) {
               this.turn(hunter, 16);
            }
            if (this.age == 5 || this.age == 11) {
               this.lane(level, 4.4, 1.3);
            }
            if (this.age == 12) {
               this.glint(level, 1.2);
            }
            if (this.age == 18) {
               this.sound(SoundEvents.FIRECHARGE_USE, 1.3F, 0.8F);
               double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
               for (int i = 0; i < 26; i++) {
                  double w = (this.random.nextDouble() - 0.5) * 0.5;
                  level.sendParticles(ParticleTypes.FLAME, this.getX() + dx, this.getY() + 1.1, this.getZ() + dz, 0, dx - dz * w, 0.05, dz + dx * w, 0.35);
               }
               this.along(4.6, 1.5, 0.9F, 2.5, null);
            }
            this.end(44, 26, 34);
         } else {
            this.done(10);
         }
      }
   }

   // ---------------------------------------------------------------- the Bulb

   /** What the flower seeds itself with. Shut it is as hard as the flower; it has to open to do anything about you. */
   public static final class Bulb extends Hand {
      public static final int ROLL = FIRST, SPIT = FIRST + 1;
      private long roll;
      private final java.util.Set<ServerPlayer> run = new java.util.HashSet<>();

      public Bulb(EntityType<? extends Bulb> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "bulb";
      }

      private boolean shut() {
         int act = this.act();
         return act == REST || act == ROLL && this.age < 44;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (!this.level().isClientSide && source.getEntity() instanceof ServerPlayer && this.shut()) {
            this.sound(SoundEvents.GLASS_HIT, 1.2F, 0.6F);
            amount *= 0.35F;
         }
         return super.hurt(source, amount);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean flat = Math.abs(hunter.getY() - this.getY()) < 1.4;
         if (distance > 3.5 && distance < 10 && flat && level.getGameTime() > this.roll && this.may()) {
            this.roll = level.getGameTime() + 150;
            this.act(ROLL);
         } else if (distance < 8 && this.hasLineOfSight(hunter) && this.may()) {
            this.act(SPIT);
         } else {
            this.stalk(hunter, 5, 1.0);
         }
      }

      @Override
      protected void blow(ServerLevel level, int act, ServerPlayer hunter) {
         if (act == ROLL) {
            if (this.age == 1) {
               this.run.clear();
               this.sound(SoundEvents.GRINDSTONE_USE, 1.0F, 1.4F);
            }
            if (this.age < 16) {
               this.turn(hunter, 14);
            }
            if (this.age == 9 || this.age == 15 || this.age == 20) {
               this.lane(level, 9, 0.8);
            }
            if (this.age >= 22 && this.age < 40) {
               if (this.ground(this.ahead(1.2))) {
                  this.lunge(0.58, this.getDeltaMovement().y);
               } else {
                  this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
                  this.age = 40;
               }
               for (ServerPlayer one : this.hunters(3)) {
                  if (flat(this.getX(), this.getZ(), one) < 1.5 && Math.abs(one.getY() - this.getY()) < 1.6 && this.run.add(one) && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.0F))) {
                     Fight.throwBack(one, this.getX(), this.getZ(), 2.6, 0.3);
                  }
               }
            }
            if (this.age == 44) {
               // it has rolled itself open
               this.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, 1.2F, 0.8F);
               this.opened(46);
            }
         } else if (act == SPIT) {
            if (this.age < 14) {
               this.turn(hunter, 16);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.4F, 0.7F);
            }
            if (this.age == 10 || this.age == 15) {
               for (int k = -1; k <= 1; k++) {
                  GateB8Bloom.lane(level, this.position(), this.getYRot() + k * 24, 8, 0.35);
               }
            }
            if (this.age == 20) {
               this.sound(SoundEvents.GLASS_BREAK, 1.2F, 1.2F);
               java.util.Set<ServerPlayer> hit = new java.util.HashSet<>();
               for (int k = -1; k <= 1; k++) {
                  double a = Math.toRadians(this.getYRot() + k * 24), dx = -Math.sin(a), dz = Math.cos(a);
                  for (double s = 0.8; s < 8; s += 0.6) {
                     level.sendParticles(ParticleTypes.CRIT, this.getX() + dx * s, this.getY() + 0.7, this.getZ() + dz * s, 1, 0, 0, 0, 0);
                  }
                  for (ServerPlayer one : this.hunters(10)) {
                     double px = one.getX() - this.getX(), pz = one.getZ() - this.getZ(), along = px * dx + pz * dz, across = Math.abs(px * dz - pz * dx);
                     if (along > 0 && along < 8.2 && across < 0.7 && Math.abs(one.getY() - this.getY()) < 1.7 && hit.add(one) && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.8F))) {
                        Wounds.add(one, Wounds.Kind.BLEED, this, 1);
                     }
                  }
               }
            }
            this.end(56, 26, 40);
         } else {
            this.done(10);
         }
      }
   }

   // ---------------------------------------------------------------- an elite: the Head Gardener

   /** It planted this. It was meant to be a rose. */
   public static final class Gardener extends Hand {
      public static final int RAKE = FIRST, DIBBLE = FIRST + 1, HARROW = FIRST + 2;
      private long dibble, harrow;
      private final java.util.Set<ServerPlayer> run = new java.util.HashSet<>();

      public Gardener(EntityType<? extends Gardener> type, Level level) {
         super(type, level, BossEvent.BossBarColor.YELLOW);
      }

      @Override
      public String shape() {
         return "gardener";
      }

      @Override
      protected int waking() {
         return 34;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         long now = level.getGameTime();
         boolean flat = Math.abs(hunter.getY() - this.getY()) < 1.8;
         if (distance > 6 && distance < 14 && flat && now > this.harrow && this.hasLineOfSight(hunter) && this.may()) {
            this.harrow = now + 210;
            this.act(HARROW);
         } else if (distance > 3.6 && distance < 12 && now > this.dibble && this.may()) {
            this.dibble = now + 140;
            this.act(DIBBLE);
         } else if (distance < 4.6 && flat && this.may()) {
            this.act(RAKE);
         } else {
            this.stalk(hunter, 3.6, 1.0);
         }
      }

      @Override
      protected void blow(ServerLevel level, int act, ServerPlayer hunter) {
         if (act == RAKE) {
            if (this.age < 16) {
               this.turn(hunter, 11);
            }
            if (this.age == 14) {
               this.glint(level, 2.4);
            }
            if (this.age == 22) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.5F);
               this.swing(5.0, 190, 1.2F);
            }
            this.end(58, 24, 46);
         } else if (act == DIBBLE) {
            // a row of holes towards somebody, and up it comes
            if (this.age < 12) {
               this.turn(hunter, 13);
            }
            if (this.age == 12) {
               this.sound(SoundEvents.HOE_TILL, 2.0F, 0.5F);
               for (int i = 0; i < 5; i++) {
                  Vec3 at = this.ahead(2.2 + i * 2.1);
                  if (!this.ground(at)) {
                     break;
                  }
                  this.mark(at.x, this.getY(), at.z, 1.25, 20 + i * 5, 1.0F, GateB8Bloom.BLUE, () -> {
                     Fx.shards(level, at.x, this.getY() + 0.8, at.z, 16, 0.6, 0.4, 0x3A3046);
                     this.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, 1.6F, 0.6F);
                  });
               }
            }
            this.end(64, 24, 36);
         } else if (act == HARROW) {
            if (this.age == 1) {
               this.run.clear();
               this.sound(SoundEvents.RAVAGER_STEP, 2.0F, 0.6F);
            }
            if (this.age < 16) {
               this.turn(hunter, 13);
            }
            if (this.age == 10 || this.age == 16 || this.age == 21) {
               this.lane(level, 12, 1.2);
            }
            if (this.age >= 24 && this.age < 42) {
               if (this.ground(this.ahead(1.8))) {
                  this.lunge(0.7, this.getDeltaMovement().y);
               } else {
                  this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
                  this.age = 42;
               }
               for (ServerPlayer one : this.hunters(4)) {
                  if (flat(this.getX(), this.getZ(), one) < 2.2 && this.off(one) < 80 && Math.abs(one.getY() - this.getY()) < 2.2 && this.run.add(one) && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.2F))) {
                     Fight.throwBack(one, this.getX(), this.getZ(), 4, 0.35);
                  }
               }
            }
            this.end(76, 26, 50);
         } else {
            this.done(10);
         }
      }
   }
}
