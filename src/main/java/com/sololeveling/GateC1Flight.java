package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Those who came to the light: the Lampmoth, the Page, the Clerk, the Swaddler. */
public final class GateC1Flight {
   private GateC1Flight() {
   }

   // ---------------------------------------------------------------- the Lampmoth

   /** Weak, and never alone. It hangs, dives and climbs; in a shining lane it forgets all that and dances. */
   public static final class Moth extends GateC1Creature {
      public static final int DIVE = FIRST, DUST = FIRST + 1;
      /** For its art: it dances. */
      public static final int DANCES = 0;
      private Vec3 aim = Vec3.ZERO;
      private final Set<ServerPlayer> hit = new HashSet<>();
      private float bend;

      public Moth(EntityType<? extends Moth> type, Level level) {
         super(type, level);
         this.setNoGravity(true);
         this.moveControl = new MoveControl(this) {
            @Override
            public void tick() {
               if (this.operation == Operation.MOVE_TO) {
                  this.operation = Operation.WAIT;
                  Moth.this.steer(new Vec3(this.wantedX, this.wantedY, this.wantedZ), 0.24);
               }
            }
         };
      }

      @Override
      public String shape() {
         return "moth";
      }

      @Override
      protected boolean gazes() {
         return false;
      }

      @Override
      public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
         return false;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.PHANTOM_FLAP, 0.7F, 1.7F);
         this.bend = this.random.nextFloat() * 6.28F;
      }

      /** Flies towards a place, softly. */
      private void steer(Vec3 to, double speed) {
         Vec3 way = to.subtract(this.position());
         double l = way.length();
         Vec3 want = l < 0.01 ? Vec3.ZERO : way.scale(Math.min(speed, l * 0.25) / l);
         this.setDeltaMovement(this.getDeltaMovement().scale(0.80).add(want.scale(0.30)));
         this.hasImpulse = true;
      }

      private boolean dancing() {
         return this.flag(DANCES);
      }

      @Override
      protected float takes(DamageSource source) {
         return this.dancing() ? 1.25F : 1.0F;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         GateC1Fight house = this.house();
         GateC1Glass bright = house == null ? null : house.bright(this, 7);
         if (bright != null) {
            double k = this.getId() % 7 / 7.0, t = this.tickCount * 0.11 + this.getId();
            Vec3 at = bright.at(0.25 + 0.6 * k, 0.6 * Math.sin(t), 1.2 + 0.7 * Math.sin(t * 1.7));
            this.steer(this.stage.world(at.x, at.y, at.z), 0.62);
            this.setYRot(this.getYRot() + 11);
            if (bright.over(this) != this.dancing()) {
               this.flag(DANCES, bright.over(this));
            }
            this.gap = Math.max(this.gap, 16);
            return;
         }
         if (this.dancing()) {
            this.flag(DANCES, false);
         }
         // it hangs a few blocks off, a little above their heads, and goes round
         double a = this.bend + level.getGameTime() * 0.021 * (this.getId() % 2 == 0 ? 1 : -1), r = 4.2 + this.getId() % 3 * 0.8;
         this.steer(new Vec3(hunter.getX() + Math.cos(a) * r, hunter.getY() + 1.9 + 0.4 * Math.sin(this.tickCount * 0.1 + this.bend), hunter.getZ() + Math.sin(a) * r), 0.30);
         this.turn(hunter, 16);
         if (distance < 7 && this.may()) {
            this.act(this.random.nextInt(3) == 0 ? DUST : DIVE);
         }
      }

      /** The Clerk has read its name out. */
      void called() {
         if (this.act() == REST && !this.dancing()) {
            this.act(DIVE);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         ServerPlayer hunter = this.nearest();
         if (act == DIVE) {
            if (this.age == 1) {
               this.hit.clear();
               this.parried = false;
               this.sound(SoundEvents.PHANTOM_FLAP, 0.8F, 2.0F);
            }
            if (this.age < 14) {
               this.setDeltaMovement(this.getDeltaMovement().scale(0.6).add(0, 0.012, 0));
               if (this.age <= 9) {
                  this.turn(hunter, 30);
                  if (hunter != null) {
                     this.aim = hunter.position().add(0, 0.9, 0);
                  }
               }
               if (this.age == 9 || this.age == 12) {
                  Vec3 way = this.aim.subtract(this.position());
                  GateC1Fight.lane(level, new Vec3(this.getX(), this.aim.y - 0.9, this.getZ()), GateC1Fight.yaw(way.x, way.z), 7, 0.5);
               }
               return;
            }
            if (this.age == 14) {
               Vec3 way = this.aim.subtract(this.position());
               double l = Math.max(0.5, way.length());
               this.aim = way.scale(0.72 / l);
               this.sound(SoundEvents.PHANTOM_SWOOP, 0.7F, 1.8F);
            }
            if (this.age < 25 && !this.parried) {
               this.setDeltaMovement(this.aim.x, this.age > 21 ? 0.08 : this.aim.y, this.aim.z);
               this.hasImpulse = true;
               for (ServerPlayer one : this.hunters(4)) {
                  if (this.getBoundingBox().inflate(0.35, 0.3, 0.35).intersects(one.getBoundingBox()) && this.hit.add(one) && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.6F))) {
                     Fight.throwBack(one, this.getX() - this.aim.x * 3, this.getZ() - this.aim.z * 3, 1.0, 0.2);
                  }
               }
            } else {
               this.setDeltaMovement(this.getDeltaMovement().scale(0.8).add(0, 0.03, 0));
            }
            if (this.parried && this.age > 14) {
               this.opened(22);
            } else if (this.age >= 32) {
               this.done(38 + this.random.nextInt(20));
            }
         } else if (act == DUST) {
            if (this.age == 1 && hunter != null) {
               this.aim = hunter.position();
               this.markExactly(this.aim.x, this.aim.y, this.aim.z, 1.5, 22, 0.5F, GateC1Fight.RED, () -> {
                  Fx.motes(level, this.aim.x, this.aim.y + 1.2, this.aim.z, 40, 0.8, 0.05, GateC1Fight.PALE);
                  for (ServerPlayer one : this.hunters(8)) {
                     if (flat(this.aim.x, this.aim.z, one) <= 1.5 && Math.abs(one.getY() - this.aim.y) < 2.5) {
                        Wounds.add(one, Wounds.Kind.FROST, this, 1);
                     }
                  }
               });
               this.sound(SoundEvents.WOOL_BREAK, 1.0F, 1.6F);
            }
            this.steer(this.aim.add(0, 2.9, 0), 0.4);
            if (this.age % 2 == 0 && this.age < 24) {
               level.sendParticles(ParticleTypes.WHITE_ASH, this.getX(), this.getY() + 0.3, this.getZ(), 6, 0.5, 0.2, 0.5, 0);
            }
            if (this.age >= 40) {
               this.done(50 + this.random.nextInt(20));
            }
         } else {
            this.done(10);
         }
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.act() == REEL || this.act() == OPEN) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.8));
         }
      }
   }

   // ---------------------------------------------------------------- the Page

   /** A robed one with a lantern on a pole. */
   public static class Page extends GateC1Creature {
      public static final int POKE = FIRST, SWEEP = FIRST + 1, LANTERN = FIRST + 2, ROLL = FIRST + 3;
      private long lantern, roll;

      public Page(EntityType<? extends Page> type, Level level) {
         super(type, level);
      }

      protected boolean clerk() {
         return false;
      }

      @Override
      public String shape() {
         return this.clerk() ? "clerk" : "page";
      }

      @Override
      public float scale() {
         return this.clerk() ? 1.42F : 1.0F;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.LANTERN_PLACE, 1.0F, this.clerk() ? 0.5F : 0.9F);
      }

      private double reach() {
         return this.clerk() ? 4.2 : 3.2;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         long now = level.getGameTime();
         if (this.gap <= 0 && distance < 14) {
            if (this.clerk() && now > this.roll && !level.getEntitiesOfClass(Moth.class, this.getBoundingBox().inflate(16), m -> m.isAlive() && !m.asleep()).isEmpty() && this.may()) {
               this.roll = now + 300;
               this.act(ROLL);
               return;
            }
            if (distance > 2.6 && distance < 6.5 && now > this.lantern && this.may()) {
               this.lantern = now + 160;
               this.act(LANTERN);
               return;
            }
            if (distance < this.reach() - 0.2 && this.may()) {
               this.act(this.random.nextInt(5) < 3 ? POKE : SWEEP);
               return;
            }
         }
         this.stalk(hunter, this.gap > 14 ? 4.6 : this.reach() - 0.9, 1.0);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         if (this.age == 1) {
            this.parried = false;
         }
         ServerPlayer hunter = this.nearest();
         double up = this.clerk() ? 2.6 : 1.8;
         switch (act) {
            case POKE -> {
               if (this.age < 11) {
                  this.turn(hunter, 22);
               }
               if (this.age == 6) {
                  this.glint(level, up);
               }
               if (this.age == 13) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, 1.4F);
                  this.lunge(0.32, 0.0);
                  this.swing(this.reach(), 45.0F, 0.8F);
               }
               if (this.parried) {
                  this.opened(26);
               } else if (this.age >= 35) {
                  this.done(26);
               }
            }
            case SWEEP -> {
               if (this.age < 13) {
                  this.turn(hunter, 20);
               }
               if (this.age == 7) {
                  this.glint(level, up);
               }
               if (this.age == 16) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.9F);
                  Fx.slash(level, this.ahead(1.6).x, this.getY() + 1.1, this.ahead(1.6).z, 1, 0.1, GateC1Fight.PALE);
                  this.swing(this.reach() - 0.2, 180.0F, 0.8F);
               }
               if (this.parried) {
                  this.opened(28);
               } else if (this.age >= 40) {
                  this.done(30);
               }
            }
            case LANTERN -> {
               double long_ = this.clerk() ? 7.5 : 6.0;
               if (this.age < 14) {
                  this.turn(hunter, 16);
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.IRON_TRAPDOOR_OPEN, 0.8F, 1.6F);
               }
               if (this.age >= 6 && this.age < 22 && this.age % 4 == 2) {
                  GateC1Fight.cone(level, this.position(), this.getYRot(), long_, 60);
               }
               if (this.age == 22) {
                  this.sound(SoundEvents.FIRECHARGE_USE, 0.9F, 1.5F);
                  for (int i = 0; i < 26; i++) {
                     double a = Math.toRadians(this.getYRot() - 30 + 60 * this.random.nextDouble()), r = 1 + (long_ - 1) * this.random.nextDouble();
                     Fx.motes(level, this.getX() - Math.sin(a) * r, this.getY() + 0.9, this.getZ() + Math.cos(a) * r, 2, 0.3, 0.05, 0xFFD890);
                  }
                  for (ServerPlayer one : this.hunters(long_ + 2)) {
                     if (flat(this.getX(), this.getZ(), one) <= long_ && this.off(one) <= 30 && Math.abs(one.getY() - this.getY()) < 3) {
                        this.burnt(one, 0.9F);
                     }
                  }
               }
               if (this.age >= 56) {
                  this.done(24);
               }
            }
            case ROLL -> {
               this.turn(hunter, 6);
               if (this.age % 8 == 2 && this.age < 26) {
                  this.sound(SoundEvents.BELL_BLOCK, 0.8F, 1.2F + this.age * 0.02F);
                  Fx.ring(level, this.getX(), this.getY() + 4.2, this.getZ(), GateC1Fight.WHITE);
               }
               if (this.age == 26) {
                  for (Moth one : level.getEntitiesOfClass(Moth.class, this.getBoundingBox().inflate(18), m -> m.isAlive() && !m.asleep())) {
                     one.called();
                  }
               }
               if (this.age >= 60) {
                  this.done(20);
               }
            }
            default -> this.done(10);
         }
      }
   }

   /** The first of the Pages, grown tall: the elite. */
   public static final class Clerk extends Page {
      public Clerk(EntityType<? extends Clerk> type, Level level) {
         super(type, level);
      }

      @Override
      protected boolean clerk() {
         return true;
      }

      @Override
      protected int waking() {
         return 34;
      }
   }

   // ---------------------------------------------------------------- the Swaddler

   /** A cocoon that walks. Its silk turns half of what strikes it from the front, but not when it lies on its face. */
   public static final class Swaddler extends GateC1Creature {
      public static final int THREAD = FIRST, FALL = FIRST + 1;
      private boolean hatched;
      private long thread;

      public Swaddler(EntityType<? extends Swaddler> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "swaddler";
      }

      @Override
      protected int waking() {
         return 28;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.SPIDER_AMBIENT, 0.8F, 0.6F);
      }

      private boolean down() {
         return this.act() == FALL && this.age > 26;
      }

      @Override
      protected float takes(DamageSource source) {
         if (this.act() == GAZE) {
            return 1.25F;
         }
         if (this.down() || this.act() == OPEN || this.act() == REEL || !(source.getEntity() instanceof ServerPlayer hunter) || this.off(hunter) > 70) {
            return 1.0F;
         }
         if (this.tickCount % 4 == 0) {
            this.sound(SoundEvents.WOOL_HIT, 1.0F, 0.7F);
         }
         return 0.5F;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (distance < 3.6 && this.may()) {
            this.act(FALL);
         } else if (distance > 4 && distance < 9.5 && level.getGameTime() > this.thread && this.hasLineOfSight(hunter) && this.may()) {
            this.thread = level.getGameTime() + 110;
            this.act(THREAD);
         } else {
            this.stalk(hunter, 2.4, 1.0);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         ServerPlayer hunter = this.nearest();
         if (act == THREAD) {
            if (this.age < 15) {
               this.turn(hunter, 10);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.SPIDER_STEP, 1.2F, 0.5F);
            }
            if (this.age >= 5 && this.age < 24 && this.age % 4 == 0) {
               GateC1Fight.lane(level, this.position(), this.getYRot(), 10, 0.8);
            }
            if (this.age == 24) {
               this.sound(SoundEvents.WOOL_BREAK, 1.4F, 0.6F);
               this.sound(SoundEvents.CROSSBOW_SHOOT, 0.8F, 0.7F);
               double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
               for (double t = 1; t < 10; t += 0.35) {
                  level.sendParticles(ParticleTypes.ITEM_SNOWBALL, this.getX() + dx * t, this.getY() + 1.0, this.getZ() + dz * t, 1, 0.08, 0.08, 0.08, 0);
               }
               for (ServerPlayer one : this.hunters(13)) {
                  double px = one.getX() - this.getX(), pz = one.getZ() - this.getZ(), along = px * dx + pz * dz, across = Math.abs(px * dz - pz * dx);
                  if (along > 0 && along < 10.3 && across < 1.1 && Math.abs(one.getY() - this.getY()) < 2.2 && this.burnt(one, 0.7F)) {
                     one.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2));
                  }
               }
            }
            if (this.age >= 50) {
               this.done(30);
            }
         } else if (act == FALL) {
            if (this.age < 14) {
               this.turn(hunter, 9);
            }
            if (this.age == 14) {
               Vec3 at = this.ahead(1.9);
               this.markExactly(at.x, this.getY(), at.z, 2.4, 12, 1.3F, GateC1Fight.RED, () -> {
                  this.sound(SoundEvents.WOOL_FALL, 2.0F, 0.5F);
                  this.sound(SoundEvents.RAVAGER_STEP, 1.2F, 0.6F);
               });
            } else if (this.age < 14 && this.age % 3 == 1) {
               Vec3 at = this.ahead(1.9);
               circle(level, at.x, this.getY() + 0.15, at.z, 2.4, GateC1Fight.RED, 20);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.SPIDER_AMBIENT, 1.0F, 0.5F);
            }
            if (this.age >= 71) {
               this.done(26);
            }
         } else {
            this.done(10);
         }
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         if (!this.hatched && this.stage instanceof GateStage gate && !gate.won) {
            this.hatched = true;
            this.sound(SoundEvents.WOOL_BREAK, 1.6F, 0.8F);
            double x = gate.x(this.getX()), y = gate.y(this.getY()), z = gate.z(this.getZ());
            gate.after(12, () -> {
               if (!gate.won) {
                  Moth one = gate.add(this.group(), GateC1.moth(), x, y + 1.2, z, this.getYRot());
                  if (one != null) {
                     GateStage.worthless(one);
                     one.rouse();
                  }
               }
            });
         }
      }
   }
}
