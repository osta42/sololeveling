package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Who was planted on floor 8, and has come up: Cutting, Espalier, Heliotrope and Cloche. */
public final class Floor08Mobs {
   static final int ORANGE = 0xFF9238, SUN = 0xDFF08A;

   private Floor08Mobs() {
   }

   /**
    * What all four share: they mend in sunlight and only there, rest longer in the shade, and go home to the light once
    * when they are half spent.
    */
   public abstract static class Grown extends FloorMob {
      /** In the sun: its leaves stand up. */
      public static final int LIT = 0;
      private boolean went;
      private double[] home08;
      private int homeward;
      /** Ticks a Heliotrope's thread still feeds it. */
      int thread;
      private int tornAt = -100;
      /** Whom the move going on has struck already: a blow that travels strikes each hunter once. */
      final Set<ServerPlayer> struck = new HashSet<>();
      private int round = 1;

      protected Grown(EntityType<? extends Grown> type, Level level) {
         super(type, level);
      }

      protected final Floor08.Garden garden() {
         return this.stage == null ? null : Floor08.garden(this.stage);
      }

      protected final boolean sunny() {
         return this.flag(LIT);
      }

      /** Its share of health mended in a second of sunlight. */
      protected float mends() {
         return 0.02F;
      }

      protected void rest(int gap) {
         this.done(this.sunny() ? gap : gap * 3 / 2);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         Floor08.Garden g = this.garden();
         if (g == null) {
            return;
         }
         double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ());
         if (this.tickCount % 10 == 0) {
            this.flag(LIT, g.sunny(x, z));
         }
         if (this.thread > 0) {
            this.thread--;
         }
         if (this.tickCount % 20 == 0 && !this.asleep() && this.isAlive() && this.getHealth() < this.getMaxHealth() && this.mends() > 0.0F) {
            float share = Math.max(this.sunny() ? this.mends() : 0.0F, this.thread > 0 ? 0.03F : 0.0F);
            if (share > 0.0F) {
               this.heal(this.getMaxHealth() * share);
               DustParticleOptions gold = new DustParticleOptions(Vec3.fromRGB24(0xFFE27A).toVector3f(), 1.1F);
               level.sendParticles(gold, this.getX(), this.getY() + 0.3, this.getZ(), 7, this.getBbWidth() * 0.5, 0.15, this.getBbWidth() * 0.5, 0.0);
               level.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + this.getBbHeight() * 0.6, this.getZ(), 2, this.getBbWidth() * 0.4, 0.4, this.getBbWidth() * 0.4, 0.0);
            }
         }
         if (this.stage.y(this.getY()) < -3.0) {
            Vec3 at = this.stage.world(12, 3, Floor08House.GZ);
            this.teleportTo(at.x, at.y, at.z);
         }
      }

      @Override
      protected final void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         Floor08.Garden g = this.garden();
         if (g != null && !this.went && this.mends() > 0.0F && this.getHealth() < this.getMaxHealth() * 0.5F && !this.sunny()) {
            this.home08 = g.light(this.stage.x(this.getX()), this.stage.z(this.getZ()), 24);
            if (this.home08 != null) {
               this.went = true;
               this.homeward = 160;
            }
         }
         if (this.getHealth() > this.getMaxHealth() * 0.6F) {
            this.went = false;
         }
         if (this.homeward > 0) {
            this.homeward--;
            if (this.sunny() || distance < 3.0) {
               this.homeward = 0;
            } else {
               this.go(this.home08[0], this.home08[1], 1.25);
               return;
            }
         }
         this.hunt(level, hunter, distance);
      }

      protected abstract void hunt(ServerLevel level, ServerPlayer hunter, double distance);

      /** Walks to a place of the floor's own. */
      protected final void go(double x, double z, double speed) {
         if (this.tickCount % 10 == 0 || this.getNavigation().isDone()) {
            Vec3 at = this.stage.world(x, this.stage.y(this.getY()), z);
            this.getNavigation().moveTo(at.x, at.y, at.z, speed);
         }
      }

      /** A blow that knows whether it was turned aside. */
      protected final int blow(double reach, float arc, float power) {
         float before = Combat.posture(this);
         boolean reeled = Combat.staggered(this);
         int hit = this.swing(reach, arc, power);
         if (Combat.posture(this) > before + 0.01F || !reeled && Combat.staggered(this)) {
            this.once(true);
         }
         return hit;
      }

      /** As {@link #blow}, at one hunter only. True if it landed. */
      protected final boolean strike(ServerPlayer player, float power) {
         float before = Combat.posture(this);
         boolean reeled = Combat.staggered(this);
         boolean landed = Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power));
         if (Combat.posture(this) > before + 0.01F || !reeled && Combat.staggered(this)) {
            this.once(true);
         }
         return landed;
      }

      /** The nearest hunter this close whom the move has not struck yet, or null. */
      protected final ServerPlayer touching(double reach) {
         ServerPlayer best = null;
         for (ServerPlayer player : this.hunters(reach + 3.0)) {
            double d = flat(this.getX(), this.getZ(), player);
            if (d < reach && Math.abs(player.getY() - this.getY()) < 2.0 && !this.struck.contains(player) && (best == null || d < flat(this.getX(), this.getZ(), best))) {
               best = player;
            }
         }
         return best;
      }

      /** Whether it can stand at this place of the world: floor of about the same height, nothing in the way, not the well. */
      protected final boolean clear(double x, double z) {
         double up = 0.0;
         if (this.stage != null) {
            double fx = this.stage.x(x), fz = this.stage.z(z), h = Floor08House.ground((int)Math.round(fx), (int)Math.round(fz));
            if (Double.isNaN(h) || Math.abs(h - this.stage.y(this.getY())) > 1.1 || Math.hypot(fx, fz - Floor08House.GZ) < 9.0 + this.getBbWidth() * 0.5) {
               return false;
            }
            up = h - this.stage.y(this.getY());
         }
         return this.level().noCollision(this, this.getBoundingBox().move(x - this.getX(), up + 0.6, z - this.getZ()));
      }

      /** How far it can go this way in a straight line, up to {@code most}. */
      protected final double room(double dx, double dz, double most) {
         double free = 0.0;
         for (double d = 0.5; d <= most + 0.01; d += 0.5) {
            if (!this.clear(this.getX() + dx * d, this.getZ() + dz * d)) {
               break;
            }
            free = d;
         }
         return free;
      }

      /** Glides one tick this way, if there is room: the way itself, not a push. */
      protected final void slide(double dx, double dz, double speed) {
         boolean free = this.clear(this.getX() + dx * (speed + 0.2), this.getZ() + dz * (speed + 0.2));
         this.setDeltaMovement(free ? dx * speed : 0.0, Math.min(0.0, this.getDeltaMovement().y), free ? dz * speed : 0.0);
         this.hasImpulse = true;
      }

      /** Walks away from a hunter, to the side where there is no room behind. */
      protected final void backOff(ServerPlayer hunter, double speed) {
         if (this.tickCount % 8 != 0 && !this.getNavigation().isDone()) {
            return;
         }
         double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX());
         for (double turn : new double[] {0.0, 0.8 * this.round, -0.8 * this.round, 1.5 * this.round}) {
            double x = this.getX() + Math.cos(a + turn) * 3.5, z = this.getZ() + Math.sin(a + turn) * 3.5;
            if (this.clear(x, z)) {
               this.getNavigation().moveTo(x, this.getY(), z, speed);
               return;
            }
         }
         this.getNavigation().stop();
         this.face(hunter.getX(), hunter.getZ(), 14.0F);
      }

      /** Walks round a hunter at this distance; it turns about where the way ends. */
      protected final void circleRound(ServerPlayer hunter, double far, double speed) {
         if (this.tickCount % 8 != 0 && !this.getNavigation().isDone()) {
            return;
         }
         double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX());
         for (int i = 0; i < 2; i++) {
            double to = a + this.round * 2.6 / Math.max(2.0, far), x = hunter.getX() + Math.cos(to) * far, z = hunter.getZ() + Math.sin(to) * far;
            if (this.clear(x, z)) {
               this.getNavigation().moveTo(x, this.getY(), z, speed);
               return;
            }
            this.round = -this.round;
         }
         this.stalk(hunter, far, speed);
      }

      private void once(boolean parry) {
         if (this.tickCount - this.tornAt > 12) {
            this.tornAt = this.tickCount;
            this.turned(parry);
         }
      }

      /** Its blow was parried, or it was staggered. */
      protected void turned(boolean parry) {
      }

      @Override
      protected void act(int act) {
         boolean fresh = act == REEL && this.act() != REEL;
         super.act(act);
         if (fresh) {
            // what it was about to bring down does not come
            this.clearFloor();
            this.once(false);
         }
      }

      protected final void hold(ServerPlayer player, int ticks) {
         Floor08.Garden g = this.garden();
         if (g == null || g.hold(player, ticks)) {
            this.sound(SoundEvents.ROOTS_BREAK, 1.2F, 0.6F);
         }
      }

      /** Comes up out of the ground somewhere else. */
      final void sprout(ServerLevel level, double x, double y, double z) {
         Vec3 at = this.stage.world(x, y, z);
         soil(level, this.getX(), this.getY(), this.getZ(), 30);
         this.getNavigation().stop();
         this.teleportTo(at.x, at.y, at.z);
         soil(level, at.x, at.y, at.z, 40);
         this.act(WAKE);
         this.sound(SoundEvents.ROOTED_DIRT_BREAK, 1.6F, 0.6F);
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.AZALEA_LEAVES_BREAK, 1.4F, 0.6F);
         soil(level, this.getX(), this.getY(), this.getZ(), 16);
      }

      @Override
      protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.CHERRY_LEAVES_HIT;
      }

      @Override
      protected net.minecraft.sounds.SoundEvent getDeathSound() {
         return SoundEvents.BIG_DRIPLEAF_BREAK;
      }
   }

   static void soil(ServerLevel level, double x, double y, double z, int count) {
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState()), x, y + 0.2, z, count, 0.5, 0.15, 0.5, 0.08);
   }

   private static void chips(ServerLevel level, net.minecraft.world.level.block.Block of, double x, double y, double z, int count, double wide) {
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, of.defaultBlockState()), x, y, z, count, wide, wide, wide, 0.12);
   }

   private static void line(ServerLevel level, Vec3 a, Vec3 b, int colour, float size, double step) {
      DustParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), size);
      double l = a.distanceTo(b);
      for (double d = 0; d < l; d += step) {
         Vec3 p = a.lerp(b, d / l);
         level.sendParticles(dust, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
      }
   }

   // ---------------------------------------------------------------- the Cutting

   /** A hand in a pot. It holds the hunter for the others. */
   public static final class Cutting extends Grown {
      public static final int CLUTCH = FIRST, TUMBLE = FIRST + 1, BACK = FIRST + 2, THORNS = FIRST + 3, DIVE = FIRST + 4, LURK = FIRST + 5, SPRING = FIRST + 6;
      /** Its pot is cracked; it rolls in a curve to its +x side, else to the other. */
      public static final int CRACKED = 1, BENT = 2;
      /** Degrees it turns in each tick of a roll. */
      private static final float BEND = 5.0F;
      private int tumble = 60, thorns = 40, hide = 100, seek, moves;
      private float bend;
      private Floor08House.Bed bed;
      private ServerPlayer held;

      public Cutting(EntityType<? extends Cutting> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "cutting";
      }

      @Override
      protected int dying() {
         return 44;
      }

      @Override
      protected void hunt(ServerLevel level, ServerPlayer hunter, double distance) {
         this.tumble--;
         this.thorns--;
         this.hide--;
         boolean level2 = Math.abs(hunter.getY() - this.getY()) < 2.0;
         if (this.gap <= 0 && distance < 3.8 && level2) {
            this.seek = 0;
            this.act(CLUTCH);
            return;
         }
         if (this.seek > 0) {
            // on its way to a bed
            this.seek--;
            Vec3 at = this.stage.world(this.bed.x(), this.bed.y(), this.bed.z());
            if (Math.hypot(at.x - this.getX(), at.z - this.getZ()) < 1.2) {
               this.seek = 0;
               this.moves = 0;
               this.act(DIVE);
            } else {
               this.go(this.bed.x(), this.bed.z(), 1.3);
            }
            return;
         }
         if (this.gap <= 0 && level2 && distance > 4.0 && this.hasLineOfSight(hunter)) {
            if (this.tumble <= 0 && distance < 8.5 && Math.abs(hunter.getY() - this.getY()) < 1.2) {
               this.act(TUMBLE);
               return;
            }
            if (this.thorns <= 0 && distance < 7.5) {
               this.act(THORNS);
               return;
            }
         }
         if (this.hide <= 0 && distance > 4.5 && distance < 18.0) {
            this.hide = 60;
            this.bed = this.bedNear(this.getX(), this.getZ(), 0.0, 8.0, 8.0);
            if (this.bed != null) {
               this.hide = 320;
               this.seek = 70;
               return;
            }
         }
         // after a blow it scurries off; then short runs, each from a side of its own
         if (this.gap > 14 && distance < 5.5) {
            this.backOff(hunter, 1.25);
         } else if ((this.tickCount + this.getId() * 13) % 46 < 32 || distance > 14.0) {
            if (distance > 6.0) {
               this.stalk(hunter, 3.0, 1.15);
            } else if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
               double a = this.getId() * 2.1 + this.tickCount * 0.012, r = this.gap > 6 ? 5.0 : 2.4;
               this.getNavigation().moveTo(hunter.getX() + Math.cos(a) * r, hunter.getY(), hunter.getZ() + Math.sin(a) * r, 1.15);
            }
         } else {
            this.getNavigation().stop();
            this.face(hunter.getX(), hunter.getZ(), 16.0F);
         }
         if (this.tickCount % 5 == 0 && !this.getNavigation().isDone()) {
            this.sound(SoundEvents.DECORATED_POT_STEP, 0.5F, 1.2F);
         }
      }

      /** The free bed nearest to a place of the world, so far from it and no further than {@code mine} from here, in the same house. Null if there is none. */
      private Floor08House.Bed bedNear(double wx, double wz, double least, double most, double mine) {
         if (this.stage == null) {
            return null;
         }
         double x = this.stage.x(wx), z = this.stage.z(wz), mx = this.stage.x(this.getX()), mz = this.stage.z(this.getZ());
         int house = Floor08House.house((int)Math.round(mx), (int)Math.round(mz));
         Floor08House.Bed best = null;
         double near = most;
         for (List<Floor08House.Bed> beds : List.of(Floor08House.SOWN, Floor08House.FLOWER, Floor08House.CUT)) {
            for (Floor08House.Bed b : beds) {
               double d = Math.hypot(b.x() - x, b.z() - z);
               if (d < least || d >= near || Math.hypot(b.x() - mx, b.z() - mz) > mine || Floor08House.house((int)Math.round(b.x()), (int)Math.round(b.z())) != house) {
                  continue;
               }
               Vec3 at = this.stage.world(b.x(), b.y(), b.z());
               if (this.clear(at.x, at.z) && this.level().getEntitiesOfClass(Grown.class, new AABB(at, at).inflate(1.4), one -> one != this).isEmpty()) {
                  near = d;
                  best = b;
               }
            }
         }
         return best;
      }

      /** The way it will roll, from here and as it looks now. */
      private void way(ServerLevel level) {
         double x = this.getX(), z = this.getZ();
         float yaw = this.getYRot();
         DustParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(ORANGE).toVector3f(), 1.0F);
         for (int i = 0; i < 17; i++) {
            yaw += this.bend;
            x -= Math.sin(Math.toRadians(yaw)) * 0.5;
            z += Math.cos(Math.toRadians(yaw)) * 0.5;
            level.sendParticles(dust, x, this.getY() + 0.12, z, 1, 0.0, 0.0, 0.0, 0.0);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (this.age == 1) {
            this.struck.clear();
         }
         switch (act) {
            case CLUTCH -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.DECORATED_POT_HIT, 1.2F, 0.6F);
               }
               if (this.age < 13 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 12.0F);
               }
               if (this.age == 14) {
                  this.lunge(0.72, 0.26);
                  this.sound(SoundEvents.VINE_STEP, 1.5F, 0.6F);
               }
               if (this.age > 14 && this.age < 24 && this.struck.isEmpty()) {
                  ServerPlayer one = this.touching(1.7);
                  if (one != null && this.off(one) < 80.0F) {
                     this.struck.add(one);
                     if (this.strike(one, 0.5F)) {
                        this.held = one;
                        this.hold(one, 20);
                     }
                  }
               }
               if (this.act() == CLUTCH && this.age >= 32) {
                  this.rest(38);
               }
            }
            case TUMBLE -> {
               if (this.age == 1) {
                  this.tumble = 130;
                  boolean side = this.random.nextBoolean();
                  this.flag(BENT, side);
                  this.bend = side ? -BEND : BEND;
               }
               if (this.age < 18) {
                  if (this.age % 4 == 0) {
                     this.sound(SoundEvents.DECORATED_POT_STEP, 1.2F, 0.6F + this.age * 0.04F);
                  }
                  if (this.age < 13 && hunter != null) {
                     // it starts beside them, so that the curve ends where they stand
                     double way = Math.min(8.5, flat(this.getX(), this.getZ(), hunter)), a = Math.atan2(hunter.getZ() - this.getZ(), hunter.getX() - this.getX()) - Math.toRadians(this.bend * way);
                     this.face(this.getX() + Math.cos(a) * 4.0, this.getZ() + Math.sin(a) * 4.0, 20.0F);
                  }
                  if (this.age % 3 == 0) {
                     this.way(level);
                  }
               } else if (this.age < 35) {
                  this.setYRot(this.getYRot() + this.bend);
                  this.yBodyRot = this.getYRot();
                  this.setYHeadRot(this.getYRot());
                  this.lunge(0.5, Math.min(0.0, this.getDeltaMovement().y));
                  if (this.age % 3 == 0) {
                     this.sound(SoundEvents.DECORATED_POT_FALL, 1.0F, 0.7F);
                  }
                  ServerPlayer one = this.touching(1.35);
                  if (one != null) {
                     this.struck.add(one);
                     if (this.strike(one, 0.8F)) {
                        Fight.throwBack(one, this.getX(), this.getZ(), Fight.blocks(this), 0.36);
                     }
                  }
               }
               if (this.act() == TUMBLE && this.age >= 48) {
                  this.rest(34);
               }
            }
            case THORNS -> this.thorns(level, hunter);
            case DIVE -> {
               this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
               if (this.age % 4 == 1) {
                  this.sound(SoundEvents.ROOTED_DIRT_BREAK, 1.0F, 0.7F + this.age * 0.02F);
                  soil(level, this.getX(), this.getY(), this.getZ(), 10);
               }
               if (this.age >= 18) {
                  this.act(LURK);
               }
            }
            case LURK -> this.lurk(level);
            case SPRING -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.DECORATED_POT_HIT, 1.4F, 0.5F);
                  this.mark(this.getX(), this.getY(), this.getZ(), 1.4, 13, 0.7F, ORANGE, () -> {
                     soil(level, this.getX(), this.getY(), this.getZ(), 30);
                     this.sound(SoundEvents.ROOTS_BREAK, 1.5F, 0.6F);
                  });
               }
               if (this.age >= 32) {
                  this.rest(26);
               }
            }
            default -> {
               if (this.age >= 40) {
                  this.rest(16);
               }
            }
         }
      }

      /** Five thorns in a fan. One can stand between two of them. */
      private void thorns(ServerLevel level, ServerPlayer hunter) {
         if (this.age == 1) {
            this.thorns = 150;
            this.sound(SoundEvents.SWEET_BERRY_BUSH_PLACE, 1.6F, 0.5F);
         }
         if (this.age < 12 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 14.0F);
         }
         if (this.age == 9) {
            this.sound(SoundEvents.CROSSBOW_LOADING_MIDDLE.value(), 1.2F, 1.6F);
         }
         double yaw = Math.toRadians(this.getYRot());
         if (this.age < 17 && this.age % 3 == 0) {
            for (int i = -2; i <= 2; i++) {
               double a = yaw + i * 0.21;
               line(level, this.position().add(-Math.sin(a) * 1.2, 0.12, Math.cos(a) * 1.2), this.position().add(-Math.sin(a) * 8.0, 0.12, Math.cos(a) * 8.0), ORANGE, 0.8F, 0.9);
            }
         }
         if (this.age == 17) {
            this.sound(SoundEvents.CROSSBOW_SHOOT, 1.2F, 1.5F);
            this.sound(SoundEvents.SWEET_BERRY_BUSH_BREAK, 1.6F, 0.8F);
         }
         if (this.age >= 17 && this.age < 24) {
            double far = 1.0 + (this.age - 16) * 1.05;
            for (int i = -2; i <= 2; i++) {
               double a = yaw + i * 0.21;
               Vec3 p = this.position().add(-Math.sin(a) * far, 0.9, Math.cos(a) * far);
               line(level, p, p.add(-Math.sin(a) * 0.9, 0.0, Math.cos(a) * 0.9), i % 2 == 0 ? 0x86AD48 : 0x40B030, 0.9F, 0.2);
            }
            for (ServerPlayer player : this.hunters(10.0)) {
               double d = flat(this.getX(), this.getZ(), player);
               if (this.struck.contains(player) || d > far + 1.2 || d < far - 1.0 || Math.abs(player.getY() - this.getY()) > 1.6) {
                  continue;
               }
               double to = Math.atan2(player.getZ() - this.getZ(), player.getX() - this.getX()) - Math.PI / 2 - yaw;
               to = Math.atan2(Math.sin(to), Math.cos(to));
               double aside = Math.abs(to - Math.clamp(Math.round(to / 0.21), -2, 2) * 0.21) * d;
               if (aside < 0.6 && Math.abs(to) < 1.2 && this.hasLineOfSight(player)) {
                  this.struck.add(player);
                  if (this.strike(player, 0.5F)) {
                     Wounds.add(player, Wounds.Kind.VENOM, this, 1);
                     Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(this) * 0.5, 0.25);
                  }
                  if (this.act() != THORNS) {
                     return;
                  }
               }
            }
         }
         if (this.age >= 36) {
            this.rest(30);
         }
      }

      /** In a bed: only five pale tips look out, as from every other bed. */
      private void lurk(ServerLevel level) {
         this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
         if (this.age == 1 && this.bed != null && this.stage != null) {
            Vec3 at = this.stage.world(this.bed.x(), this.bed.y(), this.bed.z());
            this.teleportTo(at.x, at.y, at.z);
         }
         if (this.age % 16 == 0) {
            soil(level, this.getX(), this.getY(), this.getZ(), 3);
         }
         ServerPlayer near = this.closest();
         if (this.age > 14 && (near == null || flat(this.getX(), this.getZ(), near) < 2.6 && Math.abs(near.getY() - this.getY()) < 2.0)) {
            this.act(SPRING);
            return;
         }
         if (this.age < 60) {
            return;
         }
         // nobody came: through the soil to a bed nearer to one, twice at most
         ServerPlayer prey = this.nearest();
         Floor08House.Bed next = this.moves >= 2 || prey == null ? null : this.bedNear(prey.getX(), prey.getZ(), 1.5, 7.0, 15.0);
         if (next == null || next == this.bed) {
            this.act(SPRING);
            return;
         }
         this.moves++;
         this.bed = next;
         Vec3 at = this.stage.world(next.x(), next.y(), next.z()), from = this.position();
         for (double d = 0.0; d < 1.0; d += 0.12) {
            Vec3 p = from.lerp(at, d);
            soil(level, p.x, at.y, p.z, 4);
         }
         level.playSound(null, at.x, at.y, at.z, SoundEvents.ROOTED_DIRT_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.2F, 0.6F);
         this.act(LURK);
      }

      @Override
      protected void turned(boolean parry) {
         if (!parry) {
            return;
         }
         if (this.act() == TUMBLE) {
            this.flag(CRACKED, true);
            this.sound(SoundEvents.DECORATED_POT_BREAK, 1.4F, 0.8F);
            if (this.level() instanceof ServerLevel level) {
               chips(level, Blocks.TERRACOTTA, this.getX(), this.getY() + 0.6, this.getZ(), 24, 0.3);
            }
         }
         this.act(BACK);
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         boolean hurt = super.hurt(source, this.flag(CRACKED) ? amount * 2.0F : amount);
         if (hurt && !this.level().isClientSide && this.isAlive() && this.act() == LURK) {
            // found out
            this.act(SPRING);
         }
         if (hurt && this.held != null) {
            // whoever strikes the hand, it lets go
            this.held.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            this.held = null;
         }
         return hurt;
      }

      @Override
      protected net.minecraft.sounds.SoundEvent getDeathSound() {
         return SoundEvents.DECORATED_POT_SHATTER;
      }
   }

   // ---------------------------------------------------------------- the Espalier

   /** Trained flat on brass rods, three pairs of arms wide. Every blow turned aside tears a side loose. */
   public static final class Espalier extends Grown {
      public static final int RAKEL = FIRST, RAKER = FIRST + 1, SHUT = FIRST + 2, RUNNER = FIRST + 3, HEDGE = FIRST + 4, HAUL = FIRST + 5;
      /** The ties of its left side (its own right hand is +x) are torn; of its right. */
      public static final int TORNL = 1, TORNR = 2;
      /** It pulls itself towards its +x side, else towards the other. */
      public static final int HAULR = 3;
      private int shut = 60, runner = 90, hedge = 70, haul = 40;
      private double wayX, wayZ, far;
      private float look;
      private Vec3 wall;
      private boolean alongX;

      public Espalier(EntityType<? extends Espalier> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "espalier";
      }

      @Override
      protected int dying() {
         return 50;
      }

      @Override
      protected int waking() {
         return 28;
      }

      private boolean torn(int side) {
         return this.flag(side);
      }

      @Override
      protected void hunt(ServerLevel level, ServerPlayer hunter, double distance) {
         this.shut--;
         this.runner--;
         this.hedge--;
         this.haul--;
         boolean both = this.torn(TORNL) && this.torn(TORNR);
         if (this.gap <= 0) {
            if (distance < 2.9 && this.shut <= 0) {
               this.shut = 140;
               this.act(SHUT);
               return;
            }
            if (distance < (both ? 2.4 : 4.0)) {
               // the side that still holds, or either
               boolean left = this.torn(TORNL) == this.torn(TORNR) ? this.random.nextBoolean() : !this.torn(TORNL);
               this.act(left ? RAKEL : RAKER);
               return;
            }
            if (distance > 3.0 && distance < 11.0 && this.hedge <= 0 && this.stage != null && this.hasLineOfSight(hunter)) {
               this.hedge = 260;
               this.act(HEDGE);
               return;
            }
            if (distance > 5.0 && distance < 11.0 && this.runner <= 0 && this.hasLineOfSight(hunter)) {
               this.runner = 150;
               this.act(RUNNER);
               return;
            }
         }
         if (this.haul <= 0 && this.gap <= 14 && distance > 4.4 && distance < 18.0) {
            this.haul = 20;
            if (this.course(hunter)) {
               this.haul = 110;
               this.act(HAUL);
               return;
            }
         }
         if (this.gap > 12 && distance < 4.4) {
            // its reach is longer than theirs: a step back after each blow
            this.backOff(hunter, 1.0);
            return;
         }
         this.stalk(hunter, both ? 1.9 : 3.4, 1.0);
         if (distance < 6.0) {
            this.face(hunter.getX(), hunter.getZ(), 5.0F);
         }
      }

      /** Where it would pull itself: along a trellis it stands at, else round the hunter. False if that leads nowhere. */
      private boolean course(ServerPlayer hunter) {
         if (this.stage != null) {
            double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ()), hx = this.stage.x(hunter.getX()), hz = this.stage.z(hunter.getZ());
            for (int[] t : Floor08House.TRELLISES) {
               boolean north = t[0] == t[2];
               double aside = north ? x - t[0] : z - t[1], mine = north ? z : x, from = north ? t[1] : t[0], to = north ? t[3] : t[2];
               if (Math.abs(this.stage.y(this.getY()) - 3.0) > 1.0 || Math.abs(aside) > 2.8 || mine < from - 1.0 || mine > to + 1.0) {
                  continue;
               }
               double way = Math.clamp(north ? hz : hx, from + 0.5, to - 0.5) - mine;
               if (Math.abs(way) < 3.0) {
                  continue;
               }
               double dx = north ? 0.0 : Math.signum(way), dz = north ? Math.signum(way) : 0.0, side = Math.signum(aside);
               // its back to the rods
               if (this.set(dx, dz, Math.min(11.0, Math.abs(way)), north ? side : 0.0, north ? 0.0 : side)) {
                  return true;
               }
            }
         }
         double tx = hunter.getX() - this.getX(), tz = hunter.getZ() - this.getZ(), l = Math.max(0.1, Math.hypot(tx, tz));
         tx /= l;
         tz /= l;
         int side = this.random.nextBoolean() ? 1 : -1;
         for (int i = 0; i < 2; i++, side = -side) {
            if (this.set(tx * 0.5 - tz * side * 0.866, tz * 0.5 + tx * side * 0.866, 5.0, tx, tz)) {
               return true;
            }
         }
         return false;
      }

      private boolean set(double dx, double dz, double length, double lookX, double lookZ) {
         double free = this.room(dx, dz, length);
         if (free < 2.5) {
            return false;
         }
         this.wayX = dx;
         this.wayZ = dz;
         this.far = free;
         this.look = (float)Math.toDegrees(Math.atan2(lookZ, lookX)) - 90.0F;
         double yaw = Math.toRadians(this.look);
         this.flag(HAULR, Math.cos(yaw) * dx + Math.sin(yaw) * dz > 0.0);
         return true;
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case RAKEL, RAKER -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.BAMBOO_WOOD_DOOR_OPEN, 1.2F, 0.6F);
               }
               if (this.age < 13 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 6.0F);
               }
               if (this.age == 16) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.6F);
                  boolean torn = this.torn(act == RAKEL ? TORNL : TORNR);
                  this.blow(torn ? 2.2 : 4.2, torn ? 130.0F : 200.0F, 0.9F);
               }
               if (this.act() == act && this.age >= 30) {
                  this.rest(26);
               }
            }
            case SHUT -> {
               if (this.age == 1 || this.age == 12) {
                  this.sound(SoundEvents.LEASH_KNOT_PLACE, 1.4F, 0.5F + this.age * 0.02F);
               }
               if (this.age < 17 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 5.0F);
               }
               if (this.age == 22) {
                  this.sound(SoundEvents.BAMBOO_WOOD_DOOR_CLOSE, 1.6F, 0.5F);
                  boolean both = this.torn(TORNL) && this.torn(TORNR);
                  if (this.blow(both ? 1.9 : 3.0, 110.0F, both ? 0.9F : 1.4F) > 0 && hunter != null) {
                     this.hold(hunter, 20);
                  }
               }
               if (this.act() == act && this.age >= 42) {
                  this.rest(30);
               }
            }
            case RUNNER -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.ROOTED_DIRT_PLACE, 1.6F, 0.5F);
               }
               if (this.age < 7 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 14.0F);
               }
               if (this.age == 7) {
                  for (int i = 0; i < 4; i++) {
                     Vec3 at = this.ahead(2.8 + 2.4 * i);
                     this.mark(at.x, at.y, at.z, 1.2, 14 + 3 * i, 0.7F, ORANGE, () -> {
                        soil(level, at.x, at.y, at.z, 18);
                        level.playSound(null, at.x, at.y, at.z, SoundEvents.ROOTS_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, 0.6F);
                     });
                  }
               }
               if (this.age >= 40) {
                  this.rest(28);
               }
            }
            case HEDGE -> this.hedge(level, hunter);
            case HAUL -> {
               float yaw = Mth.approachDegrees(this.getYRot(), this.look, 14.0F);
               this.setYRot(yaw);
               this.yBodyRot = yaw;
               this.setYHeadRot(yaw);
               if (this.age == 1) {
                  this.sound(SoundEvents.BAMBOO_WOOD_DOOR_OPEN, 1.0F, 1.0F);
               }
               if (this.age >= 10 && this.age < 28) {
                  this.slide(this.wayX, this.wayZ, this.far / 18.0);
                  if (this.age % 5 == 0) {
                     this.sound(SoundEvents.LADDER_STEP, 1.4F, 0.6F + this.age * 0.01F);
                     chips(level, Blocks.AZALEA_LEAVES, this.getX(), this.getY() + 1.8, this.getZ(), 6, 0.6);
                  }
               }
               if (this.age >= 38) {
                  this.done(Math.min(this.gap, 4));
               }
            }
            default -> this.rest(20);
         }
      }

      /** Its arms go into the ground, and a hedge comes up behind the hunter: across their way back, for six seconds. */
      private void hedge(ServerLevel level, ServerPlayer hunter) {
         if (this.age == 1) {
            this.wall = null;
            this.sound(SoundEvents.BAMBOO_WOOD_DOOR_OPEN, 1.4F, 0.4F);
         }
         if (this.age < 12 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 12.0F);
         }
         if (this.age == 12 && hunter != null) {
            this.sound(SoundEvents.ROOTED_DIRT_BREAK, 1.8F, 0.5F);
            double dx = hunter.getX() - this.getX(), dz = hunter.getZ() - this.getZ(), l = Math.max(0.1, Math.hypot(dx, dz));
            this.alongX = Math.abs(dz) > Math.abs(dx);
            this.wayX = this.alongX ? 0.0 : Math.signum(dx);
            this.wayZ = this.alongX ? Math.signum(dz) : 0.0;
            // on whole blocks, as it will stand
            Vec3 at = new Vec3(hunter.getX() + dx / l * 0.6 + this.wayX * 2.0, this.getY(), hunter.getZ() + dz / l * 0.6 + this.wayZ * 2.0);
            this.wall = new Vec3(Math.floor(at.x) + 0.5, at.y, Math.floor(at.z) + 0.5);
         }
         if (this.wall != null && this.age >= 12 && this.age < 30) {
            Vec3 half = this.alongX ? new Vec3(2.5, 0.0, 0.0) : new Vec3(0.0, 0.0, 2.5);
            if (this.age % 3 == 0) {
               line(level, this.wall.subtract(half).add(0, 0.12, 0), this.wall.add(half).add(0, 0.12, 0), ORANGE, 1.4F, 0.35);
               Vec3 p = this.position().lerp(this.wall, (this.age - 12) / 18.0);
               soil(level, p.x, this.getY(), p.z, 8);
               level.playSound(null, this.wall.x, this.wall.y, this.wall.z, SoundEvents.ROOTED_DIRT_HIT, net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, 0.6F);
            }
         }
         if (this.age == 30 && this.wall != null) {
            Floor08.Garden g = this.garden();
            for (ServerPlayer player : this.hunters(24.0)) {
               double across = this.alongX ? player.getZ() - this.wall.z : player.getX() - this.wall.x, along = this.alongX ? player.getX() - this.wall.x : player.getZ() - this.wall.z;
               if (Math.abs(across) < 0.95 && Math.abs(along) < 2.8 && Math.abs(player.getY() - this.wall.y) < 2.0 && this.burnt(player, 0.6F)) {
                  // out of the hedge, back to the one who grew it
                  Fight.throwBack(player, player.getX() + this.wayX, player.getZ() + this.wayZ, Fight.blocks(this), 0.36);
               }
            }
            if (g != null && g.hedge(this.wall, this.alongX)) {
               level.playSound(null, this.wall.x, this.wall.y, this.wall.z, SoundEvents.AZALEA_LEAVES_PLACE, net.minecraft.sounds.SoundSource.HOSTILE, 2.0F, 0.5F);
               level.playSound(null, this.wall.x, this.wall.y, this.wall.z, SoundEvents.ROOTS_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.8F, 0.6F);
            }
            // now it comes to fold them against it
            this.shut = Math.min(this.shut, 10);
            this.haul = Math.max(this.haul, 60);
         }
         if (this.age >= 44) {
            this.rest(6);
         }
      }

      @Override
      protected void turned(boolean parry) {
         int act = this.act();
         if (act == SHUT && parry) {
            this.tear(TORNL);
            this.tear(TORNR);
         } else {
            this.tear(act == RAKER ? TORNR : act == RAKEL ? TORNL : this.torn(TORNL) ? TORNR : TORNL);
         }
      }

      private void tear(int side) {
         if (this.torn(side)) {
            return;
         }
         this.flag(side, true);
         this.sound(SoundEvents.CROSSBOW_SHOOT, 1.4F, 1.7F);
         this.sound(SoundEvents.WOOL_BREAK, 1.4F, 0.8F);
         if (this.level() instanceof ServerLevel level) {
            chips(level, Blocks.WHITE_WOOL, this.getX(), this.getY() + 2.0, this.getZ(), 20, 0.7);
         }
      }

      @Override
      protected net.minecraft.sounds.SoundEvent getDeathSound() {
         return SoundEvents.BAMBOO_WOOD_BREAK;
      }
   }

   // ---------------------------------------------------------------- the Heliotrope

   /** Its head has become a dish. It lives on light, and hands it on. */
   public static final class Heliotrope extends Grown {
      public static final int GLASS = FIRST, BOW = FIRST + 1, BEAM = FIRST + 2, GLIDE = FIRST + 3;
      /** Nothing left in the dish; the dish is tipped up and gives no thread. */
      public static final int EMPTY = 1, TIPPED = 2;
      private static final int FULL = 120;
      private int stored = FULL, tipped, glass = 30, beam = 90, glide = 40;
      private Vec3 spot;
      private double wayX, wayZ, far;

      public Heliotrope(EntityType<? extends Heliotrope> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "heliotrope";
      }

      @Override
      protected int dying() {
         return 56;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.asleep() || !this.isAlive()) {
            return;
         }
         this.stored = Mth.clamp(this.stored + (this.sunny() ? 4 : -1), 0, FULL);
         if (this.stored == 0 && !this.flag(EMPTY)) {
            this.flag(EMPTY, true);
            this.clearFloor();
            this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.6F, 0.5F);
         } else if (this.stored > 40 && this.flag(EMPTY)) {
            this.flag(EMPTY, false);
            this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.6F, 1.2F);
         }
         if (this.tipped > 0 && --this.tipped == 0) {
            this.flag(TIPPED, false);
         }
         if (this.stage != null && this.stored > 0 && this.tipped == 0 && this.tickCount % 4 == 0 && this.act() != REEL) {
            this.feed(level);
         }
      }

      /** A gold thread to whoever is hurt worst, or two when many hunt. */
      private void feed(ServerLevel level) {
         List<Grown> friends = new ArrayList<>();
         for (Grown one : level.getEntitiesOfClass(Grown.class, this.getBoundingBox().inflate(16.0))) {
            if (one != this && one.isAlive() && !one.asleep() && one.mends() > 0.0F && one.getHealth() < one.getMaxHealth()) {
               friends.add(one);
            }
         }
         friends.sort(java.util.Comparator.comparingDouble(one -> one.getHealth() / one.getMaxHealth()));
         int most = this.stage.hunters().size() >= 3 ? 2 : 1;
         for (int i = 0; i < Math.min(most, friends.size()); i++) {
            Grown one = friends.get(i);
            one.thread = 24;
            line(level, this.dish(), one.position().add(0, one.getBbHeight() * 0.7, 0), 0xFFE27A, 0.8F, 0.45);
         }
      }

      private Vec3 dish() {
         return this.ahead(0.5).add(0, 3.4, 0);
      }

      @Override
      protected void hunt(ServerLevel level, ServerPlayer hunter, double distance) {
         this.glass--;
         this.beam--;
         this.glide--;
         if (this.flag(EMPTY)) {
            this.getNavigation().stop();
            return;
         }
         if (this.gap <= 0 && distance < 2.5) {
            this.act(BOW);
            return;
         }
         if (this.gap <= 0 && this.beam <= 0 && this.stored > 80) {
            // at whoever stands furthest back
            ServerPlayer back = null;
            for (ServerPlayer one : this.hunters(18.0)) {
               double d = one.distanceToSqr(this);
               if (d > 4.0 * 4.0 && this.hasLineOfSight(one) && (back == null || d > back.distanceToSqr(this))) {
                  back = one;
               }
            }
            if (back != null) {
               this.beam = 240;
               this.glass = Math.max(this.glass, 40);
               this.prey(back);
               this.act(BEAM);
               return;
            }
         }
         if (this.gap <= 0 && this.glass <= 0 && this.stored > 40 && distance < 18.0 && this.hasLineOfSight(hunter)) {
            this.glass = 90;
            this.act(GLASS);
            return;
         }
         Floor08.Garden g = this.garden();
         double x = this.stage == null ? 0 : this.stage.x(this.getX()), z = this.stage == null ? 0 : this.stage.z(this.getZ());
         if (this.glide <= 0 && distance < 6.0) {
            this.glide = 20;
            Vec3 to = this.place(hunter, true);
            if (to != null) {
               double dx = to.x - this.getX(), dz = to.z - this.getZ(), l = Math.max(0.1, Math.hypot(dx, dz));
               this.wayX = dx / l;
               this.wayZ = dz / l;
               this.far = l;
               this.glide = 130;
               this.act(GLIDE);
               return;
            }
         }
         if (g != null && !this.sunny()) {
            double[] to = g.light(x, z, 24);
            if (to != null) {
               this.go(to[0], to[1], 1.3);
               return;
            }
         }
         if (this.sunny()) {
            // from one good place in the light to a better one: with the lamp as it walks, and away from blades
            if (this.tickCount % 12 == 0) {
               Vec3 to = this.place(hunter, false);
               if (to != null) {
                  this.getNavigation().moveTo(to.x, to.y, to.z, 1.2);
               }
            }
            if (this.getNavigation().isDone()) {
               this.face(hunter.getX(), hunter.getZ(), 8.0F);
            }
         } else if (distance < 8.0) {
            this.backOff(hunter, 1.0);
         } else if (distance > 14.0) {
            this.stalk(hunter, 13.0, 0.9);
         } else {
            this.circleRound(hunter, 11.0, 0.8);
         }
      }

      /** How good a place is: in the light, some eleven blocks from every blade, and still lit when the wandering lamp has gone on. */
      private double worth(Floor08.Garden g, ServerPlayer hunter, double x, double z) {
         double worth = -Math.abs(flat(x, z, hunter) - 11.0);
         if (g != null) {
            double fx = this.stage.x(x), fz = this.stage.z(z);
            worth += g.sunny(fx, fz) ? 14.0 : 0.0;
            if (g.wander.open() && Math.hypot(fx - g.wander.x, fz - g.wander.z) < g.wander.r) {
               worth -= Math.hypot(fx - g.wander.x - (g.rest > 0 ? 0.0 : g.way * 3.0), fz - g.wander.z) * 0.8;
            }
         }
         return worth;
      }

      /** A place a straight way from here that is clearly better, or null. For a glide it must also be further off and near enough. */
      private Vec3 place(ServerPlayer hunter, boolean glide) {
         Floor08.Garden g = this.garden();
         Vec3 best = null;
         double most = this.worth(g, hunter, this.getX(), this.getZ()) + 2.0, now = flat(this.getX(), this.getZ(), hunter);
         for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6;
            for (double r = glide ? 6.0 : 7.0; r > 3.0; r -= 3.0) {
               double x = this.getX() + Math.cos(a) * r, z = this.getZ() + Math.sin(a) * r, worth = this.worth(g, hunter, x, z) - r * 0.15;
               if (worth > most && (!glide || flat(x, z, hunter) > now + 2.0) && this.room(Math.cos(a), Math.sin(a), r) >= r - 0.5) {
                  most = worth;
                  best = new Vec3(x, this.getY(), z);
               }
            }
         }
         return best;
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act == BEAM) {
            this.beam(level, hunter);
            return;
         }
         if (act == GLIDE) {
            if (hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 12.0F);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.ROOTS_STEP, 1.8F, 1.2F);
            }
            if (this.age >= 6 && this.age < 24) {
               this.slide(this.wayX, this.wayZ, this.far / 18.0);
               if (this.age % 3 == 0) {
                  this.sound(SoundEvents.ROOTS_STEP, 1.2F, 1.5F);
                  soil(level, this.getX(), this.getY(), this.getZ(), 5);
               }
            }
            if (this.age >= 32) {
               this.done(Math.min(this.gap, 6));
            }
            return;
         }
         if (act == GLASS) {
            if (this.age == 1) {
               this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.8F, 1.5F);
               this.spot = null;
            }
            if (hunter != null && this.age <= 14) {
               this.face(hunter.getX(), hunter.getZ(), 14.0F);
               this.spot = hunter.position();
            }
            if (this.spot != null && this.age <= 14) {
               level.sendParticles(ParticleTypes.END_ROD, this.spot.x, this.spot.y + 0.1, this.spot.z, 2, 0.12, 0.02, 0.12, 0.0);
            }
            if (this.age == 14 && this.spot != null) {
               Vec3 at = this.spot;
               this.stored = Math.max(1, this.stored - 20);
               this.mark(at.x, at.y, at.z, 1.8, 14, 1.1F, ORANGE, () -> {
                  this.patch(at.x, at.y, at.z, 1.8, 40, false);
                  level.playSound(null, at.x, at.y, at.z, SoundEvents.FIRECHARGE_USE, net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, 1.4F);
               });
            }
            if (this.spot != null && this.age > 14 && this.age < 30 && this.age % 2 == 0) {
               line(level, this.dish(), this.spot, 0xFFF0B0, 0.7F, 0.8);
            }
            if (this.age >= 40) {
               this.rest(24);
            }
            return;
         }
         if (this.age == 1) {
            this.sound(SoundEvents.BIG_DRIPLEAF_TILT_UP, 1.4F, 0.6F);
         }
         if (this.age < 11 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 12.0F);
         }
         if (this.age == 14) {
            this.sound(SoundEvents.BIG_DRIPLEAF_TILT_DOWN, 1.4F, 0.6F);
            for (ServerPlayer player : this.hunters(6.0)) {
               if (flat(this.getX(), this.getZ(), player) <= 3.0 && this.off(player) <= 60.0F && Math.abs(player.getY() - this.getY()) < 3.0 && this.strike(player, 0.6F)) {
                  // it clears a space round itself: further than its weight would
                  Fight.throwBack(player, this.getX(), this.getZ(), 4.0, 0.4);
               }
            }
         }
         if (this.age >= 28) {
            this.rest(30);
         }
      }

      /** The light of its dish on the ground, for two seconds: it crawls after one hunter a little slower than they walk. */
      private void beam(ServerLevel level, ServerPlayer hunter) {
         if (this.age == 1) {
            this.spot = null;
            this.sound(SoundEvents.BEACON_ACTIVATE, 1.4F, 1.6F);
         }
         if (this.flag(EMPTY) || hunter == null || this.stored <= 1) {
            // its light was put out
            this.sound(SoundEvents.BEACON_DEACTIVATE, 1.2F, 1.6F);
            this.rest(20);
            return;
         }
         if (this.age < 62) {
            this.face(hunter.getX(), hunter.getZ(), 7.0F);
         }
         if (this.age <= 20) {
            // a bright dot beside them first: that is where it will begin
            if (this.age == 8) {
               Vec3 to = hunter.position(), way = new Vec3(this.getX() - to.x, 0.0, this.getZ() - to.z);
               this.spot = to.add(way.normalize().scale(Math.min(2.6, way.length() * 0.5)));
            }
            if (this.spot != null) {
               level.sendParticles(ParticleTypes.END_ROD, this.spot.x, this.spot.y + 0.15, this.spot.z, 2, 0.15, 0.02, 0.15, 0.0);
               if (this.age % 3 == 0) {
                  circle(level, this.spot.x, this.spot.y + 0.12, this.spot.z, 1.2, ORANGE, 14);
               }
            }
            if (this.age == 20) {
               this.sound(SoundEvents.FIRECHARGE_USE, 1.4F, 0.7F);
            }
            return;
         }
         if (this.age <= 60 && this.spot != null) {
            Vec3 way = hunter.position().subtract(this.spot);
            double l = way.horizontalDistance(), go = Math.min(l, 0.2);
            this.spot = new Vec3(this.spot.x + (l < 0.01 ? 0.0 : way.x / l * go), Mth.clamp(hunter.getY(), this.spot.y - 0.15, this.spot.y + 0.15), this.spot.z + (l < 0.01 ? 0.0 : way.z / l * go));
            this.stored = Math.max(1, this.stored - 2);
            Vec3 from = this.dish();
            var hit = level.clip(new net.minecraft.world.level.ClipContext(from, this.spot.add(0, 0.5, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this));
            boolean open = hit.getType() == HitResult.Type.MISS;
            Vec3 end = open ? this.spot : hit.getLocation();
            if (this.age % 2 == 0) {
               line(level, from, end, 0xFFE08A, 1.1F, 0.45);
               level.sendParticles(ParticleTypes.FLAME, end.x, end.y + 0.1, end.z, 3, 0.35, 0.05, 0.35, 0.01);
            }
            if (this.age % 3 == 0 && open) {
               circle(level, this.spot.x, this.spot.y + 0.12, this.spot.z, 1.2, ORANGE, 14);
            }
            if (this.age % 8 == 0) {
               this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.6F, 1.0F + (this.age - 20) * 0.015F);
               level.playSound(null, end.x, end.y, end.z, SoundEvents.FIRE_AMBIENT, net.minecraft.sounds.SoundSource.HOSTILE, 1.2F, 1.4F);
            }
            if (open && (this.age - 20) % 10 == 5) {
               for (ServerPlayer player : this.hunters(26.0)) {
                  if (flat(this.spot.x, this.spot.z, player) <= 1.3 && Math.abs(player.getY() - this.spot.y) < 1.8 && this.burnt(player, 0.25F) && (this.age - 25) % 20 == 0) {
                     Wounds.add(player, Wounds.Kind.BURN, this, 1);
                  }
               }
            }
         }
         if (this.age >= 74) {
            this.rest(30);
         }
      }

      @Override
      protected void turned(boolean parry) {
         this.tipped = 80;
         this.flag(TIPPED, true);
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         return super.hurt(source, this.flag(EMPTY) ? amount * 1.25F : amount);
      }
   }

   // ---------------------------------------------------------------- the Cloche

   /** Somebody asleep under a glass bell. Break the glass. */
   public static final class Cloche extends Grown {
      public static final int SET = FIRST, LASH = FIRST + 1, HOT = FIRST + 2, OUT = FIRST + 3, SIT = FIRST + 4, BREAK = FIRST + 5, STUCK = FIRST + 6, TRAP = FIRST + 7, TRAPPED = FIRST + 8, ROLL = FIRST + 9, BUMP = FIRST + 10;
      /** Its first crack and its second; the third breaks it, and it is {@link #form} 2. */
      public static final int CRACK1 = 1, CRACK2 = 2;
      /** Ticks somebody stays under the glass. */
      private static final int UNDER = 40;
      private int cracks, steps, set = 60, hot = 100, trap = 90, roll = 30;
      private Vec3 spot;
      /** Whoever was under the glass is out of it already, thrown or freed. */
      private boolean out;
      private float lost;

      public Cloche(EntityType<? extends Cloche> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "cloche";
      }

      @Override
      protected int dying() {
         return 60;
      }

      @Override
      protected int waking() {
         return 30;
      }

      @Override
      protected float mends() {
         return this.form() > 1 ? 0.0F : 0.04F;
      }

      /** It answers whoever stands behind it, but not with somebody under the glass or on its rim. */
      @Override
      protected boolean kicks() {
         int act = this.act();
         return super.kicks() && act != TRAP && act != TRAPPED && act != ROLL && act != BUMP;
      }

      private void crack() {
         if (this.form() > 1 || !this.isAlive()) {
            return;
         }
         // whoever is under it comes free with every crack
         this.out = true;
         Holds.drop(this);
         this.cracks++;
         ServerLevel level = (ServerLevel)this.level();
         if (this.cracks < 3) {
            this.flag(this.cracks == 1 ? CRACK1 : CRACK2, true);
            this.sound(SoundEvents.GLASS_HIT, 2.0F, 0.6F);
            this.sound(SoundEvents.TURTLE_EGG_CRACK, 2.0F, 0.5F);
            chips(level, Blocks.LIGHT_BLUE_STAINED_GLASS, this.getX(), this.getY() + 2.6, this.getZ(), 24, 1.1);
            return;
         }
         this.form(2);
         this.clearFloor();
         this.sound(SoundEvents.GLASS_BREAK, 3.0F, 0.6F);
         this.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, 3.0F, 0.8F);
         chips(level, Blocks.GLASS, this.getX(), this.getY() + 2.4, this.getZ(), 120, 1.3);
         chips(level, Blocks.AZALEA_LEAVES, this.getX(), this.getY() + 2.2, this.getZ(), 40, 1.0);
         AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
         if (speed != null) {
            speed.setBaseValue(speed.getBaseValue() * 1.6);
         }
         this.act(BREAK);
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         float before = this.getHealth();
         boolean hurt = super.hurt(source, this.form() > 1 ? amount : amount * 0.5F);
         if (hurt && !this.level().isClientSide && this.isAlive()) {
            this.lost += Math.max(0.0F, before - this.getHealth());
            while (this.lost > this.getMaxHealth() * 0.15F * (this.steps + 1)) {
               this.steps++;
               this.crack();
            }
         }
         return hurt;
      }

      @Override
      protected void turned(boolean parry) {
         if (this.form() > 1) {
            if (parry) {
               this.act(SIT);
            }
         } else {
            this.crack();
         }
      }

      @Override
      protected void hunt(ServerLevel level, ServerPlayer hunter, double distance) {
         this.set--;
         this.hot--;
         this.trap--;
         this.roll--;
         if (this.gap <= 0) {
            if (this.form() > 1) {
               if (distance < 4.0) {
                  this.act(OUT);
                  return;
               }
            } else if (this.trap <= 0 && distance < 8.0 && Holds.can(hunter) && this.hasLineOfSight(hunter) && this.clear(hunter.getX(), hunter.getZ())) {
               this.trap = 260;
               this.act(TRAP);
               return;
            } else if (this.roll <= 0 && distance > 6.5 && distance < 18.0 && this.hasLineOfSight(hunter)
               && this.room((hunter.getX() - this.getX()) / distance, (hunter.getZ() - this.getZ()) / distance, 5.0) >= 5.0) {
               this.roll = 170;
               this.act(ROLL);
               return;
            } else if (this.set <= 0 && distance < 3.6) {
               this.set = 150;
               this.act(SET);
               return;
            } else if (this.hot <= 0 && distance < 6.5) {
               this.hot = 190;
               this.act(HOT);
               return;
            } else if (distance < 4.6) {
               this.act(LASH);
               return;
            }
         }
         if (this.form() > 1 && this.gap > 8 && distance < 7.0) {
            // awake and frightened: it strikes and shrinks away
            this.backOff(hunter, 1.1);
         } else {
            this.stalk(hunter, this.form() > 1 ? 2.8 : 3.2, 1.0);
         }
         if (this.tickCount % 24 == 0) {
            this.sound(SoundEvents.ROOTS_STEP, 1.4F, 0.5F);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (this.age == 1) {
            this.struck.clear();
         }
         switch (act) {
            case TRAP -> this.trap(level, hunter);
            case TRAPPED -> this.under(level);
            case ROLL -> this.roll(level, hunter);
            case BUMP -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.GLASS_STEP, 2.0F, 0.5F);
                  this.sound(SoundEvents.ROOTS_FALL, 2.0F, 0.5F);
               }
               if (this.age >= 34) {
                  this.rest(16);
               }
            }
            case SET -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.ROOTS_PLACE, 2.0F, 0.4F);
                  this.mark(this.getX(), this.getY(), this.getZ(), 4.0, 26, 2.2F, ORANGE, () -> {
                     this.sound(SoundEvents.ANVIL_LAND, 0.8F, 0.5F);
                     soil(level, this.getX(), this.getY(), this.getZ(), 60);
                  });
               }
               if (this.age >= 30) {
                  this.act(STUCK);
               }
            }
            case STUCK -> {
               if (this.age % 13 == 5) {
                  this.sound(SoundEvents.GLASS_STEP, 1.6F, 0.7F);
               }
               if (this.age >= 40) {
                  this.rest(20);
               }
            }
            case LASH -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.ROOTS_BREAK, 1.8F, 0.5F);
               }
               if (this.age < 16 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 6.0F);
               }
               if (this.age == 20) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.5F);
                  this.blow(5.0, 120.0F, 1.3F);
               }
               if (this.act() == act && this.age >= 36) {
                  this.rest(34);
               }
            }
            case HOT -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.FIRE_EXTINGUISH, 1.0F, 0.5F);
               }
               if (this.age < 12 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 6.0F);
               }
               double yaw = Math.toRadians(this.getYRot());
               if (this.age < 24 && this.age % 3 == 0) {
                  for (int side = -1; side <= 1; side += 2) {
                     double a = yaw + side * Math.PI / 6;
                     line(level, this.position().add(-Math.sin(a) * 1.8, 0.15, Math.cos(a) * 1.8), this.position().add(-Math.sin(a) * 7, 0.15, Math.cos(a) * 7), ORANGE, 1.2F, 0.6);
                  }
                  for (int i = -3; i <= 3; i++) {
                     double a = yaw + i * Math.PI / 21;
                     Vec3 p = this.position().add(-Math.sin(a) * 7, 0.15, Math.cos(a) * 7);
                     line(level, p, p.add(0.01, 0, 0), ORANGE, 1.2F, 1);
                  }
               }
               if (this.age >= 24 && this.age < 32) {
                  for (int i = 0; i < 6; i++) {
                     double a = yaw + (this.random.nextDouble() - 0.5) * Math.PI / 3, d = 1.5 + this.random.nextDouble() * 5.5;
                     level.sendParticles(ParticleTypes.CLOUD, this.getX() - Math.sin(a) * d, this.getY() + 0.8, this.getZ() + Math.cos(a) * d, 2, 0.3, 0.4, 0.3, 0.02);
                  }
               }
               if (this.age == 24) {
                  this.sound(SoundEvents.BREEZE_SHOOT, 1.6F, 0.6F);
                  for (ServerPlayer player : this.hunters(7.5)) {
                     if (flat(this.getX(), this.getZ(), player) <= 7.2 && this.off(player) <= 32.0F && Math.abs(player.getY() - this.getY()) < 3.0 && this.burnt(player, 0.9F)) {
                        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1, false, false));
                     }
                  }
               }
               if (this.age >= 42) {
                  this.rest(30);
               }
            }
            case OUT -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.BREEZE_INHALE, 1.4F, 0.6F);
               }
               if (this.age < 16 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 8.0F);
               }
               if (this.age == 20) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.4F);
                  this.blow(4.5, 180.0F, 2.4F);
               }
               if (this.act() == act && this.age >= 38) {
                  this.rest(44);
               }
            }
            case BREAK -> {
               if (this.age >= 34) {
                  this.rest(16);
               }
            }
            default -> {
               if (this.age >= 60) {
                  this.rest(16);
               }
            }
         }
      }

      /** A leap with the open bell: whoever stands under it is caught. */
      private void trap(ServerLevel level, ServerPlayer hunter) {
         if (this.age == 1) {
            this.spot = null;
            this.sound(SoundEvents.ROOTS_PLACE, 2.0F, 0.6F);
            this.sound(SoundEvents.BREEZE_INHALE, 1.6F, 0.5F);
         }
         if (this.age < 13 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 10.0F);
         }
         if (this.age == 13) {
            // no further than it can go in a straight line
            double dx = hunter == null ? 0.0 : hunter.getX() - this.getX(), dz = hunter == null ? 0.0 : hunter.getZ() - this.getZ(), l = Math.hypot(dx, dz);
            double far = l < 0.1 ? 0.0 : this.room(dx / l, dz / l, Math.min(8.5, l));
            this.spot = l < 0.1 ? this.position() : this.position().add(dx / l * Math.min(far, l), 0.0, dz / l * Math.min(far, l));
         }
         if (this.spot != null && this.age < 36 && this.age % 3 == 1) {
            circle(level, this.spot.x, this.spot.y + 0.15, this.spot.z, 1.7 * WIDER, ORANGE, 22);
         }
         if (this.age == 22) {
            this.setDeltaMovement(0.0, 0.62, 0.0);
            this.hasImpulse = true;
            this.sound(SoundEvents.ROOTS_BREAK, 2.0F, 0.5F);
         }
         if (this.age >= 22 && this.age < 36 && this.spot != null) {
            double left = 36 - this.age;
            this.setDeltaMovement((this.spot.x - this.getX()) / left, this.getDeltaMovement().y, (this.spot.z - this.getZ()) / left);
         }
         if (this.age < 37) {
            return;
         }
         this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
         this.sound(SoundEvents.ANVIL_LAND, 0.7F, 0.6F);
         this.sound(SoundEvents.GLASS_HIT, 2.0F, 0.5F);
         soil(level, this.getX(), this.getY(), this.getZ(), 50);
         ServerPlayer caught = null;
         for (ServerPlayer player : this.hunters(7.0)) {
            if (flat(this.getX(), this.getZ(), player) > 1.7 * WIDER || Math.abs(player.getY() - this.getY()) > 2.5 || !this.strike(player, 0.6F)) {
               continue;
            }
            if (caught == null && this.act() == TRAP && Holds.can(player)) {
               caught = player;
            } else {
               Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(this), 0.4);
            }
         }
         if (this.act() != TRAP) {
            // turned aside, and that was its last pane
            return;
         }
         this.out = false;
         if (caught != null && Holds.seize(this, caught, UNDER, 0.3, 0.1, player -> {
            this.out = true;
            this.sound(SoundEvents.BREEZE_SHOOT, 1.6F, 0.6F);
            Holds.toss(this, player, 7.0, this.power(0.7F));
         })) {
            this.act(TRAPPED);
         } else {
            this.act(STUCK);
         }
      }

      /** Somebody is under the glass, and it is hot in there. A friend's blow, or a crack, lets them out. */
      private void under(ServerLevel level) {
         ServerPlayer inside = Holds.of(this);
         this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
         if (inside != null) {
            if (this.age % 10 == 5) {
               this.sound(SoundEvents.GLASS_HIT, 1.4F, 0.7F + this.random.nextFloat() * 0.2F);
               this.burnt(inside, 0.15F);
            }
            if (this.age % 3 == 0) {
               level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 1.8, this.getZ(), 4, 0.8, 0.9, 0.8, 0.01);
            }
            if (this.age == UNDER - 10) {
               this.sound(SoundEvents.ROOTS_PLACE, 2.0F, 0.6F);
            }
         } else if (!this.out && this.age > 1) {
            // broken open from outside: that costs it a pane
            this.crack();
            if (this.act() == TRAPPED) {
               this.act(STUCK);
            }
            return;
         }
         if (this.age >= UNDER + 16 || this.out && this.age < UNDER - 2) {
            this.rest(40);
         }
      }

      /** On its rim like a cartwheel, in a straight line at whoever stands far off. */
      private void roll(ServerLevel level, ServerPlayer hunter) {
         if (this.age == 1) {
            this.sound(SoundEvents.GLASS_STEP, 2.0F, 0.5F);
            this.sound(SoundEvents.ROOTS_PLACE, 2.0F, 0.5F);
         }
         if (this.age < 15 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 9.0F);
         }
         double yaw = Math.toRadians(this.getYRot()), dx = -Math.sin(yaw), dz = Math.cos(yaw);
         if (this.age < 22) {
            if (this.age % 3 == 0) {
               for (int side = -1; side <= 1; side += 2) {
                  Vec3 edge = this.position().add(dz * side * 1.7, 0.14, -dx * side * 1.7);
                  line(level, edge.add(dx * 1.5, 0, dz * 1.5), edge.add(dx * 12.0, 0, dz * 12.0), ORANGE, 1.2F, 0.7);
               }
            }
            if (this.age % 7 == 0) {
               this.sound(SoundEvents.GLASS_STEP, 1.6F, 0.6F + this.age * 0.02F);
            }
            return;
         }
         if (this.age >= 46 || !this.clear(this.getX() + dx * 0.7, this.getZ() + dz * 0.7)) {
            this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
            this.act(BUMP);
            return;
         }
         this.lunge(0.5, Math.min(0.0, this.getDeltaMovement().y));
         if (this.age % 4 == 0) {
            this.sound(SoundEvents.ANVIL_STEP, 1.2F, 0.5F);
            this.sound(SoundEvents.GLASS_STEP, 1.8F, 0.6F);
            soil(level, this.getX(), this.getY(), this.getZ(), 8);
         }
         ServerPlayer one = this.touching(2.1);
         if (one != null) {
            this.struck.add(one);
            if (this.strike(one, 1.2F)) {
               Fight.throwBack(one, this.getX(), this.getZ(), Fight.blocks(this), 0.42);
            }
         }
      }

      @Override
      protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
         return this.form() > 1 ? SoundEvents.CHERRY_LEAVES_HIT : SoundEvents.GLASS_HIT;
      }
   }
}
