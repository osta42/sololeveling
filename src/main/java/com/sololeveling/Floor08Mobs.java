package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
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
      public static final int CLUTCH = FIRST, TUMBLE = FIRST + 1, BACK = FIRST + 2;
      /** Its pot is cracked. */
      public static final int CRACKED = 1;
      private boolean struck;
      private int tumble = 60;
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
         if (this.tumble > 0) {
            this.tumble--;
         }
         if (this.gap <= 0 && distance < 3.8 && Math.abs(hunter.getY() - this.getY()) < 2.0) {
            this.act(CLUTCH);
            return;
         }
         if (this.gap <= 0 && this.tumble <= 0 && distance > 4.0 && distance < 8.5 && Math.abs(hunter.getY() - this.getY()) < 1.2 && this.hasLineOfSight(hunter)) {
            this.act(TUMBLE);
            return;
         }
         // short runs, each from a side of its own
         if ((this.tickCount + this.getId() * 13) % 46 < 32 || distance > 14.0) {
            if (distance > 5.0) {
               this.stalk(hunter, 3.0, 1.15);
            } else if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
               double a = this.getId() * 2.1 + this.tickCount * 0.012, r = this.gap > 10 ? 4.0 : 2.4;
               this.getNavigation().moveTo(hunter.getX() + Math.cos(a) * r, hunter.getY(), hunter.getZ() + Math.sin(a) * r, 1.15);
            }
            if (this.tickCount % 5 == 0) {
               this.sound(SoundEvents.DECORATED_POT_STEP, 0.5F, 1.2F);
            }
         } else {
            this.getNavigation().stop();
            this.face(hunter.getX(), hunter.getZ(), 16.0F);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case CLUTCH -> {
               if (this.age == 1) {
                  this.struck = false;
                  this.sound(SoundEvents.DECORATED_POT_HIT, 1.2F, 0.6F);
               }
               if (this.age < 13 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 12.0F);
               }
               if (this.age == 14) {
                  this.lunge(0.72, 0.26);
                  this.sound(SoundEvents.VINE_STEP, 1.5F, 0.6F);
               }
               if (this.age > 14 && this.age < 24 && !this.struck && hunter != null && flat(this.getX(), this.getZ(), hunter) < 1.7) {
                  this.struck = true;
                  if (this.blow(1.8, 150.0F, 0.5F) > 0) {
                     this.held = hunter;
                     this.hold(hunter, 20);
                  }
               }
               if (this.act() == CLUTCH && this.age >= 32) {
                  this.rest(38);
               }
            }
            case TUMBLE -> {
               if (this.age == 1) {
                  this.struck = false;
                  this.tumble = 130;
               }
               if (this.age < 18) {
                  if (this.age % 4 == 0) {
                     this.sound(SoundEvents.DECORATED_POT_STEP, 1.2F, 0.6F + this.age * 0.04F);
                  }
                  if (this.age < 13 && hunter != null) {
                     this.face(hunter.getX(), hunter.getZ(), 14.0F);
                  }
                  if (this.age % 3 == 0) {
                     line(level, this.ahead(1.0).add(0, 0.12, 0), this.ahead(8.0).add(0, 0.12, 0), ORANGE, 1.0F, 0.7);
                  }
               } else if (this.age < 35) {
                  this.lunge(0.5, Math.min(0.0, this.getDeltaMovement().y));
                  if (this.age % 3 == 0) {
                     this.sound(SoundEvents.DECORATED_POT_FALL, 1.0F, 0.7F);
                  }
                  if (!this.struck && hunter != null && flat(this.getX(), this.getZ(), hunter) < 1.35) {
                     this.struck = true;
                     this.blow(1.5, 200.0F, 0.8F);
                  }
               }
               if (this.act() == TUMBLE && this.age >= 48) {
                  this.rest(34);
               }
            }
            default -> {
               if (this.age >= 40) {
                  this.rest(16);
               }
            }
         }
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
      public static final int RAKEL = FIRST, RAKER = FIRST + 1, SHUT = FIRST + 2, RUNNER = FIRST + 3;
      /** The ties of its left side (its own right hand is +x) are torn; of its right. */
      public static final int TORNL = 1, TORNR = 2;
      private int shut = 60, runner = 90;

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
            if (distance > 5.0 && distance < 11.0 && this.runner <= 0 && this.hasLineOfSight(hunter)) {
               this.runner = 150;
               this.act(RUNNER);
               return;
            }
         }
         this.stalk(hunter, both ? 1.9 : 2.8, 1.0);
         if (distance < 6.0) {
            this.face(hunter.getX(), hunter.getZ(), 5.0F);
         }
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
            default -> this.rest(20);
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
      public static final int GLASS = FIRST, BOW = FIRST + 1;
      /** Nothing left in the dish; the dish is tipped up and gives no thread. */
      public static final int EMPTY = 1, TIPPED = 2;
      private static final int FULL = 120;
      private int stored = FULL, tipped, glass = 30;
      private Vec3 spot;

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
         if (this.flag(EMPTY)) {
            this.getNavigation().stop();
            return;
         }
         if (this.gap <= 0 && distance < 2.5) {
            this.act(BOW);
            return;
         }
         if (this.gap <= 0 && this.glass <= 0 && this.stored > 40 && distance < 18.0 && this.hasLineOfSight(hunter)) {
            this.glass = 90;
            this.act(GLASS);
            return;
         }
         Floor08.Garden g = this.garden();
         double x = this.stage == null ? 0 : this.stage.x(this.getX()), z = this.stage == null ? 0 : this.stage.z(this.getZ());
         if (g != null && !this.sunny()) {
            double[] to = g.light(x, z, 24);
            if (to != null) {
               this.go(to[0], to[1], 1.1);
               return;
            }
         }
         if (distance < 8.0) {
            double dx = (this.getX() - hunter.getX()) / Math.max(0.1, distance), dz = (this.getZ() - hunter.getZ()) / Math.max(0.1, distance);
            if (g == null || !this.sunny() || g.sunny(x + dx * 3, z + dz * 3)) {
               if (this.tickCount % 10 == 0 || this.getNavigation().isDone()) {
                  this.getNavigation().moveTo(this.getX() + dx * 4, this.getY(), this.getZ() + dz * 4, 1.0);
               }
               return;
            }
         } else if (distance > 14.0 && (g == null || !this.sunny() || g.sunny(x + (hunter.getX() - this.getX()) / distance * 3, z + (hunter.getZ() - this.getZ()) / distance * 3))) {
            this.stalk(hunter, 13.0, 0.9);
            return;
         }
         this.getNavigation().stop();
         this.face(hunter.getX(), hunter.getZ(), 8.0F);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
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
                  this.patch(at.x, at.y, at.z, 1.5, 40, false);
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
            if (this.blow(2.6, 120.0F, 0.6F) > 0 && hunter != null) {
               hunter.knockback(1.1, this.getX() - hunter.getX(), this.getZ() - hunter.getZ());
               hunter.hurtMarked = true;
            }
         }
         if (this.age >= 28) {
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
      public static final int SET = FIRST, LASH = FIRST + 1, HOT = FIRST + 2, OUT = FIRST + 3, SIT = FIRST + 4, BREAK = FIRST + 5, STUCK = FIRST + 6;
      /** Its first crack and its second; the third breaks it, and it is {@link #form} 2. */
      public static final int CRACK1 = 1, CRACK2 = 2;
      private int cracks, steps, set = 60, hot = 100;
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

      private void crack() {
         if (this.form() > 1 || !this.isAlive()) {
            return;
         }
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
         if (this.gap <= 0) {
            if (this.form() > 1) {
               if (distance < 4.0) {
                  this.act(OUT);
                  return;
               }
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
         this.stalk(hunter, this.form() > 1 ? 2.8 : 3.2, 1.0);
         if (this.tickCount % 24 == 0) {
            this.sound(SoundEvents.ROOTS_STEP, 1.4F, 0.5F);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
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

      @Override
      protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
         return this.form() > 1 ? SoundEvents.CHERRY_LEAVES_HIT : SoundEvents.GLASS_HIT;
      }
   }
}
