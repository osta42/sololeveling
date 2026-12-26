package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A player of the Puppet Cart: it hangs from strings, and its body in the game is as tall as they are. What strikes it above
 * the head has struck a string. The first one cut takes its best trick; the second lets it drop for good.
 */
public abstract class GateE5Hung extends FloorMob {
   /** On its knees after the first string. */
   public static final int TANGLED = FIRST + 9;
   /** Flags: its left string is cut, its last one too; it sits on a bench. */
   public static final int CUT = 0, DOWN = 1, SITS = 2;
   private int lastCut = -100;
   private boolean struck;
   private int side = this.getRandom().nextBoolean() ? 1 : -1;

   protected GateE5Hung(EntityType<? extends GateE5Hung> type, Level level) {
      super(type, level);
   }

   /** Over this height above its feet it is all string. */
   protected abstract double head();

   // ---------------------------------------------------------------- strings

   /**
    * Whether this blow went over the head: a shot by where it struck, a weapon by where the hunter looks as the line of
    * sight passes the creature. {@code wide} is how far beside the middle still counts.
    */
   static boolean atString(LivingEntity mob, DamageSource source, double head, double wide) {
      if (!(source.getEntity() instanceof ServerPlayer hunter)) {
         return false;
      }
      double top = mob.getBbHeight() + 1.2;
      Entity direct = source.getDirectEntity();
      if (direct != null && direct != hunter) {
         double y = direct.getY() + direct.getBbHeight() * 0.5 - mob.getY();
         return y > head && y < top + 1.0;
      }
      Vec3 eye = hunter.getEyePosition(), look = hunter.getLookAngle();
      double flat = look.x * look.x + look.z * look.z, dx = mob.getX() - eye.x, dz = mob.getZ() - eye.z;
      if (flat < 1.0E-4) {
         return look.y > 0.0 && Math.hypot(dx, dz) < wide;
      }
      double t = Math.max(0.0, (dx * look.x + dz * look.z) / flat);
      double off = Math.hypot(eye.x + look.x * t - mob.getX(), eye.z + look.z * t - mob.getZ()), y = eye.y + look.y * t - mob.getY();
      return off <= wide && y > head && y < top;
   }

   /** Gold and a snap, where a string was. */
   static void snap(ServerLevel level, double x, double y, double z) {
      Fx.shards(level, x, y, z, 18, 0.35, 0.3, GateE5.GOLD);
      Fx.slash(level, x, y, z, 2, 0.2, GateE5.GOLD);
      level.playSound(null, x, y, z, SoundEvents.LEASH_KNOT_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, 1.5F);
      level.playSound(null, x, y, z, SoundEvents.CROSSBOW_SHOOT, net.minecraft.sounds.SoundSource.HOSTILE, 0.7F, 1.9F);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (this.level() instanceof ServerLevel level && this.isAlive() && !this.asleep() && this.act() != WAKE && atString(this, source, this.head(), 0.95)
         && this.tickCount - this.lastCut >= 10) {
         this.lastCut = this.tickCount;
         snap(level, this.getX(), this.getY() + this.head() + 0.5, this.getZ());
         if (!this.flag(CUT)) {
            this.flag(CUT, true);
            this.act(TANGLED);
            this.sound(SoundEvents.SCAFFOLDING_BREAK, 1.2F, 0.7F);
            return super.hurt(source, amount);
         }
         this.flag(DOWN, true);
         super.hurt(source, amount);
         if (this.isAlive()) {
            this.setHealth(0.0F);
            this.die(source);
         }
         this.sound(SoundEvents.BAMBOO_WOOD_BREAK, 1.4F, 0.6F);
         return true;
      }
      this.struck = true;
      try {
         return super.hurt(source, this.eased(source, amount));
      } finally {
         this.struck = false;
      }
   }

   /** What is left of a blow on its body. */
   protected float eased(DamageSource source, float amount) {
      return amount;
   }

   // ---------------------------------------------------------------- the company

   /** Never more awake than the stage wants: the rest of a group that is struck sleep on until there is room. */
   @Override
   public void rouse() {
      if (this.struck || !(this.stage instanceof GateStage gate) || !this.asleep() || gate.awake() < gate.most()) {
         super.rouse();
      }
   }

   /** Whether another may begin an attack: never more than two at a time. */
   protected boolean turn() {
      int busy = 0;
      for (GateE5Hung one : this.level().getEntitiesOfClass(GateE5Hung.class, this.getBoundingBox().inflate(24.0))) {
         if (one != this && one.isAlive() && one.act() >= FIRST && one.act() != TANGLED) {
            busy++;
         }
      }
      return busy < 2;
   }

   /** Walks round a hunter at this distance, the other way when it comes to the wood. */
   protected void circle(ServerPlayer hunter, double near, double speed) {
      if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
         double a = Mth.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX());
         for (int tries = 0; tries < 2; tries++) {
            double x = hunter.getX() + Math.cos(a + this.side * 0.7) * near, z = hunter.getZ() + Math.sin(a + this.side * 0.7) * near;
            if (this.free(x, z) && this.getNavigation().moveTo(x, hunter.getY(), z, speed)) {
               break;
            }
            this.side = -this.side;
         }
      }
      this.getLookControl().setLookAt(hunter, 30.0F, 30.0F);
   }

   protected boolean free(double x, double z) {
      return this.stage == null || GateE5Place.inside(this.stage.x(x) * 1.08, this.stage.z(z) * 1.04) && this.stage.z(z) > GateE5Place.FRONT + 6;
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      if (act == TANGLED) {
         this.getNavigation().stop();
         if (this.age >= 30) {
            this.done(12);
         }
      } else {
         this.trick(level, act);
      }
   }

   /** One tick of an attack of its own. */
   protected abstract void trick(ServerLevel level, int act);

   @Override
   protected int waking() {
      return 26;
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.BAMBOO_WOOD_HIT, 1.2F, 0.6F + 0.3F * this.getRandom().nextFloat());
      this.sound(SoundEvents.NOTE_BLOCK_XYLOPHONE.value(), 0.8F, 0.6F + 0.2F * this.getRandom().nextInt(4));
   }

   @Override
   protected int dying() {
      return 30;
   }

   // ================================================================ the Caper

   /** Motley, a long nose, a cap with bells: he circles, and his strings swing him down on you. */
   public static final class Caper extends GateE5Hung {
      public static final int SWING = FIRST, SLAPS = FIRST + 1;
      private Vec3 from, to;
      private boolean called;

      public Caper(EntityType<? extends Caper> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "caper";
      }

      @Override
      protected double head() {
         return 2.25;
      }

      /** A drum has called him: he swings as soon as he can. */
      void call() {
         this.called = true;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gap <= 0 && this.turn() || this.called && this.gap <= 10) {
            if (!this.flag(CUT) && distance < 10.0 && (distance > 3.4 || this.called) && this.hasLineOfSight(hunter)) {
               this.called = false;
               this.act(SWING);
               return;
            }
            if (distance < 2.8) {
               this.called = false;
               this.act(SLAPS);
               return;
            }
            if (this.flag(CUT) || distance <= 3.4) {
               this.stalk(hunter, 2.2, 1.15);
               return;
            }
         }
         this.circle(hunter, 5.2, 1.0);
      }

      @Override
      protected void trick(ServerLevel level, int act) {
         if (act == SLAPS) {
            if (this.age == 1) {
               this.sound(SoundEvents.BAMBOO_WOOD_BUTTON_CLICK_ON, 1.2F, 1.3F);
            }
            ServerPlayer hunter = this.nearest();
            if (hunter != null && this.age < 12) {
               this.face(hunter.getX(), hunter.getZ(), 12.0F);
            }
            if (this.age == 12 || this.age == 19) {
               this.lunge(0.22, 0.0);
               this.swing(2.6, 90.0F, 0.5F);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, 1.6F);
               this.sound(SoundEvents.BAMBOO_WOOD_HIT, 1.0F, 1.4F);
            }
            if (this.age == 25) {
               this.lunge(-0.55, 0.28);
            }
            if (this.age >= 34) {
               this.done(22 + this.getRandom().nextInt(12));
            }
            return;
         }
         // the swing: up on his strings, and down where the ring lies
         if (this.age == 1) {
            ServerPlayer hunter = this.nearest();
            if (hunter == null) {
               this.done(10);
               return;
            }
            this.from = this.position();
            this.to = hunter.position();
            this.face(this.to.x, this.to.z, 360.0F);
            this.mark(this.to.x, this.to.y, this.to.z, 1.45, 24, 1.2F, GateE5.CORAL, () -> this.sound(SoundEvents.SCAFFOLDING_FALL, 1.4F, 0.6F));
            this.sound(SoundEvents.NOTE_BLOCK_XYLOPHONE.value(), 1.4F, 1.0F);
            this.sound(SoundEvents.LEASH_KNOT_PLACE, 1.4F, 0.7F);
         }
         if (this.age == 8 || this.age == 14) {
            this.sound(SoundEvents.NOTE_BLOCK_XYLOPHONE.value(), 1.4F, this.age == 8 ? 1.26F : 1.5F);
         }
         if (this.from != null && this.age >= 6 && this.age <= 25) {
            double u = (this.age - 5) / 20.0, up = 4.2 * 4.0 * u * (1.0 - u), w = u * u * (3.0 - 2.0 * u);
            Vec3 at = new Vec3(this.from.x + (this.to.x - this.from.x) * w, this.from.y + (this.to.y - this.from.y) * w + up, this.from.z + (this.to.z - this.from.z) * w);
            this.setDeltaMovement(at.subtract(this.position()));
            this.hasImpulse = true;
            this.fallDistance = 0.0F;
         }
         if (this.age >= 42) {
            this.done(34 + this.getRandom().nextInt(16));
         }
      }
   }

   // ================================================================ the Drum Major

   /** A toy soldier behind a drum: his body is guarded, his strings are not. */
   public static final class Major extends GateE5Hung {
      public static final int SABRE = FIRST, ROLL = FIRST + 1;
      private int since = 60;

      public Major(EntityType<? extends Major> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "major";
      }

      @Override
      protected double head() {
         return 3.05;
      }

      /** His drum is before him. */
      public boolean guards() {
         return !this.flag(CUT) && (this.act() == REST || this.act() == ROLL);
      }

      @Override
      protected float eased(DamageSource source, float amount) {
         if (this.guards() && source.getEntity() instanceof ServerPlayer hunter && this.off(hunter) < 65.0F) {
            this.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 1.6F, 0.7F);
            if (this.level() instanceof ServerLevel level) {
               Vec3 at = this.ahead(0.8);
               Fx.shards(level, at.x, this.getY() + 1.0, at.z, 6, 0.3, 0.2, 0xE8DCC0);
            }
            return amount * 0.25F;
         }
         return amount;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.since++;
         this.stalk(hunter, 2.7, 1.0);
         if (this.gap <= 0 && this.turn()) {
            if (this.since > 140 && distance < 7.0) {
               this.since = 0;
               this.act(ROLL);
            } else if (distance < 3.2) {
               this.act(SABRE);
            }
         }
      }

      @Override
      protected void trick(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act == SABRE) {
            if (this.age == 1) {
               this.sound(SoundEvents.ARMOR_EQUIP_IRON.value(), 1.2F, 0.8F);
            }
            if (hunter != null && this.age < 12) {
               this.face(hunter.getX(), hunter.getZ(), 9.0F);
            }
            if (this.age == 16) {
               this.lunge(0.3, 0.0);
               this.swing(3.0, 120.0F, 1.0F);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.8F);
            }
            if (this.age >= 38) {
               this.done(22 + this.getRandom().nextInt(12));
            }
            return;
         }
         if (this.age == 1) {
            this.mark(this.getX(), this.getY(), this.getZ(), 2.5, 28, 0.8F, GateE5.CORAL, null);
         }
         if (this.age == 3 || this.age == 12 || this.age == 21 || this.age == 29) {
            this.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 2.0F, this.age == 29 ? 0.5F : 0.8F);
            this.sound(SoundEvents.NOTE_BLOCK_SNARE.value(), 1.4F, 0.9F);
         }
         if (this.age == 24) {
            for (Caper one : level.getEntitiesOfClass(Caper.class, this.getBoundingBox().inflate(14.0))) {
               if (one.isAlive() && one.act() == REST) {
                  one.call();
                  break;
               }
            }
         }
         if (this.age >= 44) {
            this.done(26);
         }
      }
   }
}
