package com.sololeveling;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The guests of the Fox Wedding. They stand in file with their backs to whoever comes, until they are disturbed. */
public abstract class GateE8Guest extends FloorMob {
   private boolean struck;
   private int side = this.getRandom().nextBoolean() ? 1 : -1;

   protected GateE8Guest(EntityType<? extends GateE8Guest> type, Level level) {
      super(type, level);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && this.asleep()) {
         this.struck = true;
      }
      return super.hurt(source, amount);
   }

   /** Never more awake than the stage wants: the rest of a file that is struck stand on until there is room. */
   @Override
   public void rouse() {
      if (this.struck || !(this.stage instanceof GateStage gate) || !this.asleep() || gate.awake() < gate.most()) {
         super.rouse();
      }
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.FOX_AGGRO, 1.2F, 0.8F);
   }

   /** While it wakes it turns round. */
   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.act() == WAKE && this.age > 5) {
         ServerPlayer hunter = this.closest();
         if (hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 15.0F);
         }
      }
   }

   /** Whether another may begin an attack: never more than two at a time. */
   protected boolean turn() {
      int busy = 0;
      for (GateE8Guest one : this.level().getEntitiesOfClass(GateE8Guest.class, this.getBoundingBox().inflate(24.0))) {
         if (one != this && one.isAlive() && one.act() >= FIRST && one.act() != Rainkeeper.OPEN) {
            busy++;
         }
      }
      return busy < 2;
   }

   /** Walks round a hunter at this distance. */
   protected void circle(ServerPlayer hunter, double near, double speed) {
      if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
         double a = Mth.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX());
         for (int tries = 0; tries < 2; tries++) {
            double x = hunter.getX() + Math.cos(a + this.side * 0.7) * near, z = hunter.getZ() + Math.sin(a + this.side * 0.7) * near;
            if (this.clear(x, z) && this.getNavigation().moveTo(x, hunter.getY(), z, speed)) {
               break;
            }
            this.side = -this.side;
         }
      }
      this.getLookControl().setLookAt(hunter, 30.0F, 30.0F);
   }

   private boolean clear(double x, double z) {
      return !(this.stage instanceof GateStage gate) || GateE8Place.free(this.stage.x(x), this.stage.z(z), gate.arrangement);
   }

   /** The height of the ground here, in the world. */
   protected double ground(double x, double z) {
      return this.stage instanceof GateStage gate ? this.stage.middle.getY() + Math.max(-1.0, GateE8Place.stands(this.stage.x(x), this.stage.z(z), 0.2, gate.arrangement)) : this.getY();
   }

   /** Blue fire that lands here after this many ticks. */
   protected void flame(double x, double z, int ticks, float power) {
      double y = this.ground(x, z);
      this.mark(x, y, z, 0.9, ticks, power, GateE8.RED, () -> this.sound(SoundEvents.SOUL_ESCAPE.value(), 1.6F, 0.9F));
      if (this.stage != null) {
         this.stage.prop("flame", this.stage.x(x), this.stage.y(y), this.stage.z(z), 0, ticks).passing(ticks + 24);
      }
   }

   @Override
   protected int waking() {
      return 24;
   }

   @Override
   protected int dying() {
      return 28;
   }

   // ================================================================ the Linkboy

   /** He lights the way with a lantern on a pole. */
   public static final class Linkboy extends GateE8Guest {
      public static final int SWING = FIRST, FIRE = FIRST + 1;

      public Linkboy(EntityType<? extends Linkboy> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "linkboy";
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gap <= 0 && this.turn()) {
            if (distance < 3.0) {
               this.act(SWING);
               return;
            }
            if (distance > 3.6 && distance < 9.5 && this.hasLineOfSight(hunter)) {
               this.act(FIRE);
               return;
            }
         }
         this.circle(hunter, 5.6, 1.1);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (hunter != null && this.age < 10) {
            this.face(hunter.getX(), hunter.getZ(), 12.0F);
         }
         if (act == SWING) {
            if (this.age == 1) {
               this.sound(SoundEvents.FOX_SCREECH, 0.7F, 1.4F);
            }
            if (this.age == 12) {
               this.lunge(0.28, 0.0);
               this.swing(3.0, 120.0F, 0.7F);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 1.2F);
               this.sound(SoundEvents.LANTERN_HIT, 1.4F, 0.9F);
            }
            if (this.age >= 32) {
               this.done(30);
            }
            return;
         }
         if (this.age == 1) {
            this.sound(SoundEvents.SOUL_ESCAPE.value(), 1.6F, 1.4F);
         }
         if (this.age == 16) {
            this.sound(SoundEvents.FIRECHARGE_USE, 0.7F, 1.5F);
            double wide = hunter == null ? 6.0 : Math.clamp(flat(this.getX(), this.getZ(), hunter), 4.5, 8.0);
            if (this.stage != null) {
               this.stage.prop("hop", this.stage.x(this.getX()), this.stage.y(this.getY()), this.stage.z(this.getZ()), this.getYRot(), (int)Math.round(wide * 10)).passing(44);
            }
            for (int i = 1; i <= 3; i++) {
               Vec3 at = this.ahead(wide * i / 3.0);
               this.mark(at.x, this.ground(at.x, at.z), at.z, 0.85, 12 * i, 0.6F, GateE8.RED, () -> this.sound(SoundEvents.SOUL_ESCAPE.value(), 1.4F, 1.1F));
            }
         }
         if (this.age >= 46) {
            this.done(40);
         }
      }
   }

   // ================================================================ the Rainkeeper

   /** She keeps the rain off the guests, and hunters too. */
   public static final class Rainkeeper extends GateE8Guest {
      public static final int SHOVE = FIRST, SPIN = FIRST + 1, OPEN = FIRST + 2;
      /** Blows on the umbrella before it folds, and how long she then stands without it. */
      static final int BLOWS = 3, FOLDED = 60;
      private int blows, clinked, left;

      public Rainkeeper(EntityType<? extends Rainkeeper> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "rainkeeper";
      }

      /** The umbrella is held out before her. */
      public boolean guards() {
         return this.act() == REST || this.act() == SHOVE;
      }

      @Override
      protected boolean untouched(DamageSource source) {
         if (super.untouched(source)) {
            return true;
         }
         Entity from = source.getEntity();
         if (!this.guards() || from == null || source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR)) {
            return false;
         }
         float to = (float)Math.toDegrees(Mth.atan2(from.getZ() - this.getZ(), from.getX() - this.getX())) - 90.0F;
         if (Math.abs(Mth.wrapDegrees(to - this.getYRot())) > 62.0F) {
            return false;
         }
         if (this.level() instanceof ServerLevel level && this.tickCount - this.clinked > 6) {
            this.clinked = this.tickCount;
            this.sound(SoundEvents.LEASH_KNOT_BREAK, 1.6F, 0.7F);
            Vec3 at = this.ahead(1.0);
            level.sendParticles(ParticleTypes.SPLASH, at.x, this.getY() + 1.2, at.z, 14, 0.5, 0.5, 0.5, 0.1);
            if (++this.blows >= BLOWS) {
               this.folds(FOLDED);
            }
         }
         return true;
      }

      private void folds(int ticks) {
         this.blows = 0;
         this.left = ticks;
         this.act(OPEN);
         this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.6F, 0.6F);
         this.sound(SoundEvents.FOX_HURT, 1.2F, 0.9F);
      }

      @Override
      protected void parried(ServerPlayer player) {
         this.folds(FOLDED);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gap <= 0 && this.turn() && distance < 3.0) {
            this.act(this.getRandom().nextInt(5) < 3 ? SHOVE : SPIN);
            return;
         }
         if (distance < 5.0) {
            this.face(hunter.getX(), hunter.getZ(), 5.0F);
         }
         this.stalk(hunter, 2.3, 1.0);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case SHOVE -> {
               if (hunter != null && this.age < 11) {
                  this.face(hunter.getX(), hunter.getZ(), 7.0F);
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.4F, 0.8F);
               }
               if (this.age == 14) {
                  this.lunge(0.42, 0.0);
                  this.swing(2.9, 100.0F, 0.6F);
                  this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.2F, 0.9F);
               }
               if (this.age >= 34 && this.act() == SHOVE) {
                  this.done(28);
               }
            }
            case SPIN -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.8F, 1.3F);
                  this.markExactly(this.getX(), this.getY(), this.getZ(), 3.2, 20, 0.8F, GateE8.RED, () -> {
                     this.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.2F, 1.2F);
                     if (this.stage != null) {
                        this.stage.prop("ring", this.stage.x(this.getX()), this.stage.y(this.getY()), this.stage.z(this.getZ()), 0, 32).passing(16);
                     }
                  });
               }
               if (this.age >= 28) {
                  this.left = 40;
                  this.act(OPEN);
               }
            }
            default -> {
               if (this.age == this.left - 12) {
                  this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.4F, 1.1F);
               }
               if (this.age >= Math.max(20, this.left)) {
                  this.done(16);
               }
            }
         }
      }
   }

   // ================================================================ the Dowry

   /** Two foxes, one beam, and what the bride brings with her. */
   public static final class Dowry extends GateE8Guest {
      public static final int CHEST = FIRST, DOWN = FIRST + 1;
      /** Down: when the chest lands, and how long its lid stands open. */
      public static final int LANDS = 22, OPENS = 60;

      public Dowry(EntityType<? extends Dowry> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "dowry";
      }

      private boolean gapes() {
         return this.act() == DOWN && this.age > LANDS && this.age < LANDS + OPENS;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         return super.hurt(source, !this.level().isClientSide && this.gapes() ? amount * 1.5F : amount);
      }

      @Override
      protected boolean canReel() {
         return this.act() != DOWN && super.canReel();
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gap <= 0 && this.turn() && distance < 3.9) {
            this.act(this.getRandom().nextInt(5) < 3 ? CHEST : DOWN);
            return;
         }
         this.stalk(hunter, 2.7, 1.0);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act == CHEST) {
            if (this.age == 1 || this.age == 10) {
               this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.6F);
            }
            if (hunter != null && this.age < 15) {
               this.face(hunter.getX(), hunter.getZ(), 6.0F);
            }
            if (this.age == 18) {
               this.lunge(0.36, 0.0);
               this.swing(3.6, 110.0F, 1.2F);
               this.sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 1.0F, 0.7F);
            }
            if (this.age >= 44) {
               this.done(34);
            }
            return;
         }
         if (this.age == 1) {
            this.sound(SoundEvents.CHAIN_HIT, 1.8F, 0.6F);
            this.sound(SoundEvents.FOX_SCREECH, 1.0F, 0.7F);
            this.markExactly(this.getX(), this.getY(), this.getZ(), 3.0, LANDS, 1.3F, GateE8.RED, () -> {
               this.sound(SoundEvents.ANVIL_LAND, 0.9F, 0.6F);
               this.sound(SoundEvents.CHEST_OPEN, 1.8F, 0.7F);
            });
         }
         if (this.age == LANDS + 6) {
            var all = this.hunters(14.0);
            for (int i = 0; i < 3; i++) {
               Vec3 at = i < all.size() ? all.get(i).position() : this.position().add(5.0 * Math.cos(i * 2.1 + this.tickCount), 0, 5.0 * Math.sin(i * 2.1 + this.tickCount));
               this.flame(at.x, at.z, 20 + i * 7, 0.6F);
            }
         }
         if (this.age == LANDS + OPENS) {
            this.sound(SoundEvents.CHEST_CLOSE, 1.8F, 0.7F);
         }
         if (this.age >= LANDS + OPENS + 14) {
            this.done(40);
         }
      }
   }
}
