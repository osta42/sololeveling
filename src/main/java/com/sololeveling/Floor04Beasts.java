package com.sololeveling;

import static com.sololeveling.Floor04Ground.*;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The three beasts of the Kennels (docs/floors/04-kennels.md, section 6). */
final class Floor04Beasts {
   private Floor04Beasts() {
   }

   /** What all three share: the ways round the rings, taking turns, meat, and running faster unseen. */
   abstract static class Beast extends FloorMob {
      /** Set ways still to go before it thinks for itself: out through a cage. */
      final Deque<Vec3> route = new ArrayDeque<>();
      /** The shutter that way leads through: it stays up until this one is out. */
      int door = -1;
      private Vec3 next;
      private int look;
      private Vec3 last = Vec3.ZERO;
      private int still;
      private Object eaten;
      private double angle;
      private int turned;

      Beast(EntityType<? extends Beast> type, Level level) {
         super(type, level);
      }

      Floor04Fight pack() {
         return Floor04.fight(this.stage);
      }

      boolean broad() {
         return false;
      }

      /** Its own meal: the number of the act. */
      abstract int eating();

      /** Is a hunter looking at it? Bars do not hide it. */
      boolean watched() {
         for (ServerPlayer player : this.hunters(40.0)) {
            Vec3 to = this.position().add(0, this.getBbHeight() * .5, 0).subtract(player.getEyePosition()).normalize();
            if (to.dot(player.getLookAngle()) > .5) {
               return true;
            }
         }
         return false;
      }

      private boolean unseen;

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.tickCount % 5 == 0) {
            this.unseen = !this.watched();
         }
      }

      /** Straight at a place. What nobody looks at runs faster: the floor's twist. */
      void go(Vec3 to, double speed) {
         this.getMoveControl().setWantedPosition(to.x, to.y, to.z, speed * (this.unseen ? 1.2 : 1.0));
      }

      boolean clear(ServerPlayer hunter) {
         Floor04Fight pack = this.pack();
         return pack == null || pack.net.line(this.position(), hunter.position(), this.broad() ? .9 : .4);
      }

      /** Comes to a hunter by whatever way there is. */
      void seek(ServerPlayer hunter, double speed) {
         Floor04Fight pack = this.pack();
         if (pack == null) {
            this.stalk(hunter, 1.0, speed);
            return;
         }
         if (this.clear(hunter)) {
            this.next = null;
            this.go(hunter.position(), speed);
         } else {
            if (this.next == null || --this.look <= 0 || this.flatTo(this.next) < Floor04Net.NEAR) {
               this.look = 10;
               this.next = pack.net.next(this.position(), hunter.getUUID(), hunter.position(), this.broad());
            }
            if (this.next != null) {
               this.go(this.next, speed);
            }
         }
         this.unstick(pack, speed);
      }

      double flatTo(Vec3 to) {
         return Math.hypot(to.x - this.getX(), to.z - this.getZ());
      }

      /** One that wants to move and has not for three seconds is set down where it can, when nobody looks. */
      private void unstick(Floor04Fight pack, double speed) {
         if (this.position().distanceToSqr(this.last) > 1.0) {
            this.last = this.position();
            this.still = 0;
         } else if (++this.still > 60 && (this.unseen || this.still > 200)) {
            Vec3 to = pack.net.nearest(this.position(), this.broad());
            this.still = 0;
            this.teleportTo(to.x, to.y, to.z);
         }
      }

      /** Along its set way. True while there is some left. */
      boolean routed(double speed) {
         while (!this.route.isEmpty() && this.flatTo(this.route.peek()) < .9) {
            this.route.poll();
         }
         if (this.route.isEmpty()) {
            return false;
         }
         this.go(this.route.peek(), speed);
         if (this.pack() != null) {
            this.unstick(this.pack(), speed);
         }
         return true;
      }

      /** Goes to fresh meat and eats. True while that is what it does. */
      boolean fed(int ticks) {
         Floor04Fight pack = this.pack();
         if (pack == null || pack.meat == null || pack.meat == this.eaten || pack.meat.distanceTo(this.position()) > 20 || !pack.net.line(this.position(), pack.meat, .4)) {
            return false;
         }
         if (this.flatTo(pack.meat) > (this.broad() ? 3.4 : 2.2)) {
            this.go(pack.meat, 1.1);
            this.unstick(pack, 1);
         } else {
            this.eaten = pack.meat;
            this.face(pack.meat.x, pack.meat.z, 60);
            this.act(this.eating());
         }
         return true;
      }

      /** Waits its turn on a side nobody holds, 5 to 9 blocks off. */
      void circle(ServerPlayer hunter, double far) {
         Floor04Fight pack = this.pack();
         if (pack == null) {
            this.stalk(hunter, far, 1.0);
            return;
         }
         if (--this.turned <= 0) {
            this.turned = 24;
            double best = -1;
            for (int i = 0; i < 12; i++) {
               double a = Math.PI * 2 * i / 12;
               Vec3 at = hunter.position().add(Math.cos(a) * far, 0, Math.sin(a) * far);
               if (!pack.net.line(hunter.position(), at, .4)) {
                  continue;
               }
               double free = Math.PI;
               for (Beast other : pack.awake()) {
                  if (other != this && other.distanceTo(hunter) < 14) {
                     free = Math.min(free, Math.abs(Math.IEEEremainder(a - Math.atan2(other.getZ() - hunter.getZ(), other.getX() - hunter.getX()), Math.PI * 2)));
                  }
               }
               free -= this.flatTo(at) * .02;
               if (free > best) {
                  best = free;
                  this.angle = a;
               }
            }
            if (best < 0) {
               this.angle = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX());
            }
         }
         Vec3 at = hunter.position().add(Math.cos(this.angle) * far, 0, Math.sin(this.angle) * far);
         if (this.flatTo(at) > 1.3 && pack.net.line(this.position(), at, .4)) {
            this.go(at, .8);
         } else {
            this.face(hunter.getX(), hunter.getZ(), 16);
         }
      }

      boolean busy() {
         return this.act() >= FIRST && this.act() != this.eating();
      }

      boolean turn(ServerPlayer hunter) {
         return this.pack() == null || this.pack().mayStrike(this, hunter);
      }

      /** Half as much again while it eats or is caught. */
      boolean open() {
         return this.act() == this.eating();
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         return super.hurt(source, this.open() && source.getEntity() != null ? amount * 1.5F : amount);
      }

      /** A straight warning on the floor. */
      void warn(ServerLevel level, double length, double half, int colour) {
         var dust = new net.minecraft.core.particles.DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), 1.5F);
         Vec3 to = this.ahead(1).subtract(this.position());
         for (double d = 1; d <= length; d += .8) {
            for (int side = -1; side <= 1; side += 2) {
               level.sendParticles(dust, this.getX() + to.x * d - to.z * half * side, this.getY() + .15, this.getZ() + to.z * d + to.x * half * side, 1, 0, 0, 0, 0);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Shorn

   /** The pack: lean, shaved and stitched. It keeps to the hunter's back. */
   static final class Shorn extends Beast {
      static final int SNAP = FIRST, LEAP = FIRST + 1, HAMSTRING = FIRST + 2, EAT = FIRST + 3;
      /** Behind the bars, at the hunter's pace. */
      boolean prowl;
      double beside;
      /** A Hark has cried: it leaps next. */
      boolean called;
      private int leap = 40, ham, back, ticking;
      private boolean struck;

      Shorn(EntityType<? extends Shorn> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "shorn";
      }

      @Override
      int eating() {
         return EAT;
      }

      /** Its partner has died: it backs off a moment. */
      void bereft() {
         this.back = 60;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.leap--;
         this.ham--;
         this.back--;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.WOLF_GROWL, 1.2F, .6F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.routed(1.1)) {
            return;
         }
         if (this.prowl) {
            if (this.pack() != null && !(distance < 14 && this.clear(hunter))) {
               this.pace(hunter);
               return;
            }
            this.prowl = false;
         }
         if (this.fed(80)) {
            return;
         }
         boolean clear = this.clear(hunter);
         if (!clear) {
            this.seek(hunter, 1.0);
            return;
         }
         if (this.back > 0) {
            Vec3 away = this.position().subtract(hunter.position()).multiply(1, 0, 1).normalize();
            Vec3 at = this.position().add(away.scale(2.5));
            if (distance < 11 && this.pack() != null && this.pack().net.line(this.position(), at, .5)) {
               this.go(at, 1.0);
            } else {
               this.face(hunter.getX(), hunter.getZ(), 16);
            }
            return;
         }
         if (!this.turn(hunter)) {
            this.circle(hunter, 6.5);
            return;
         }
         if (this.gap <= 0) {
            boolean level_ = Math.abs(hunter.getY() - this.getY()) < 1.5;
            if (this.ham <= 0 && distance < 2.7 && this.behind(hunter)) {
               this.act(HAMSTRING);
               return;
            }
            if (this.leap <= 0 && distance > 3.6 && distance < 8 && level_ || this.called && distance > 2.7 && distance < 9 && level_) {
               this.called = false;
               this.act(LEAP);
               return;
            }
            if (distance < 2.6) {
               this.act(SNAP);
               return;
            }
         }
         if (distance > 2.2) {
            this.go(hunter.position(), 1.0);
         } else {
            this.face(hunter.getX(), hunter.getZ(), 20);
         }
      }

      private boolean behind(ServerPlayer hunter) {
         Vec3 look = hunter.getLookAngle().multiply(1, 0, 1).normalize(), to = this.position().subtract(hunter.position()).multiply(1, 0, 1).normalize();
         return look.dot(to) < -.25;
      }

      /** Runs along the inner side of the bars, stops when the hunter stops, and drags its claws on the iron. */
      private void pace(ServerPlayer hunter) {
         Floor04Net net = this.pack().net;
         double mine = net.bearingOf(this.position()), theirs = net.bearingOf(hunter.position());
         double off = Floor04Ground.turn(theirs + this.beside - mine);
         if (Math.abs(off) < 2.5 || hunter.getDeltaMovement().horizontalDistanceSqr() < .0004 && Math.abs(off) < 9) {
            this.face(hunter.getX(), hunter.getZ(), 12);
            return;
         }
         double b = mine + Math.clamp(off, -12, 12);
         this.go(net.world(x(30.3, b), 0, z(30.3, b)), Math.abs(off) > 14 ? 1.15 : .85);
         if (++this.ticking % 4 == 0) {
            this.level().playSound(null, this.getX(), this.getY() + 1, this.getZ(), SoundEvents.CHAIN_STEP, SoundSource.HOSTILE, 1.5F, 1.5F + this.random.nextFloat() * .3F);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case SNAP -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.WOLF_GROWL, 1.0F, 1.0F);
               }
               if (this.age < 9 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 16);
               }
               if (this.age == 8) {
                  this.sound(SoundEvents.BONE_BLOCK_HIT, 1.0F, 1.7F);
               }
               if (this.age == 13) {
                  this.lunge(.35, .08);
                  this.sound(SoundEvents.FOX_BITE, 1.2F, .7F);
                  this.swing(2.5, 90.0F, .8F);
               }
               if (this.age >= 22) {
                  this.done(20);
               }
            }
            case LEAP -> {
               if (this.age == 1) {
                  this.struck = false;
                  this.sound(SoundEvents.WOLF_WHINE, 1.4F, .55F);
               }
               if (this.age < 13 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 14);
               }
               if (this.age < 16 && this.age % 4 == 1) {
                  this.warn(level, 8, .6, 0xF0F4FF);
               }
               if (this.age == 16) {
                  this.sound(SoundEvents.RAVAGER_ATTACK, .9F, 1.5F);
                  this.lunge(1.0, .34);
               } else if (this.age > 16 && this.age <= 24) {
                  this.lunge(.95, this.getDeltaMovement().y);
                  if (!this.struck) {
                     for (ServerPlayer player : this.hunters(4.0)) {
                        if (flat(this.getX(), this.getZ(), player) < 1.5 && Math.abs(player.getY() - this.getY()) < 1.8) {
                           this.struck = true;
                           if (player.hurt(this.damageSources().mobAttack(this), this.power(1.2F))) {
                              player.knockback(.8, this.getX() - player.getX(), this.getZ() - player.getZ());
                           }
                        }
                     }
                  }
               } else if (this.age == 25) {
                  this.setDeltaMovement(this.getDeltaMovement().multiply(.4, 1, .4));
                  this.sound(SoundEvents.CHAIN_PLACE, .7F, 1.6F);
               }
               if (this.age >= 40) {
                  this.leap = 140;
                  this.done(14);
               }
            }
            case HAMSTRING -> {
               if (this.age == 1) {
                  this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GRINDSTONE_USE, SoundSource.HOSTILE, .7F, 1.8F);
               }
               if (hunter != null && this.age < 13) {
                  this.face(hunter.getX(), hunter.getZ(), 18);
                  if (this.age > 3 && !this.behind(hunter)) {
                     // looked at: it thinks better of it
                     this.sound(SoundEvents.WOLF_WHINE, 1.0F, .8F);
                     this.lunge(-.6, .12);
                     this.ham = 180;
                     this.done(24);
                     return;
                  }
               }
               if (this.age == 14) {
                  this.sound(SoundEvents.FOX_BITE, 1.2F, .6F);
                  for (ServerPlayer player : this.hunters(4.0)) {
                     if (flat(this.getX(), this.getZ(), player) < 2.9 && this.off(player) < 45 && player.hurt(this.damageSources().mobAttack(this), this.power(.6F))) {
                        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0));
                     }
                  }
               }
               if (this.age >= 24) {
                  this.ham = 180;
                  this.done(16);
               }
            }
            default -> {
               if (this.age % 11 == 3) {
                  this.sound(SoundEvents.GENERIC_EAT, 1.0F, .6F);
               }
               if (this.age >= 80) {
                  this.done(10);
               }
            }
         }
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         this.sound(SoundEvents.WOLF_DEATH, 1.2F, .6F);
         this.level().playSound(null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, .8F, 1.9F);
         if (this.pack() != null) {
            this.pack().fallen(this);
         }
      }

      @Override
      protected int dying() {
         return 30;
      }

      @Override
      protected net.minecraft.sounds.SoundEvent getAmbientSound() {
         return this.asleep() ? null : SoundEvents.WOLF_PANT;
      }

      @Override
      public float getVoicePitch() {
         return .6F;
      }

      @Override
      protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.WOLF_HURT;
      }
   }

   // ---------------------------------------------------------------- the Hark

   /** Blind, all ears, hanging from the bars. It hears a hunter who runs, and calls the pack. Form 1 hangs, form 2 is down. */
   static final class Hark extends Beast {
      static final int CRY = FIRST, DROP = FIRST + 1, RAKE = FIRST + 2, LISTEN = FIRST + 3, EAT = FIRST + 4;
      static final int DOWN = 2;
      /** The ring it hangs along, its place on it, how high the lintel is. */
      double ring = 45.6, place, spot, lintel = 7;
      private double high = Double.NaN;
      private int cry = 30, drop = 60, cries, heard, deaf, alone;
      private float before;
      private boolean shown;

      Hark(EntityType<? extends Hark> type, Level level) {
         super(type, level);
      }

      /** Along the inner face of the bars of a ring, at a bearing. */
      void hang(double ring, double bearing, double lintel) {
         this.ring = ring;
         this.place = this.spot = bearing;
         this.lintel = lintel;
         this.setNoGravity(true);
      }

      /** Where it sleeps: hanging from the bars' middle rail, low enough to be struck. */
      static double asleepAt(double lintel) {
         return lintel > 5 ? 2.9 : 2.2;
      }

      @Override
      public String shape() {
         return "hark";
      }

      @Override
      int eating() {
         return EAT;
      }

      @Override
      public void show(int act) {
         this.shown = true;
         if (act == RAKE || act == EAT) {
            this.down();
         } else {
            this.setNoGravity(true);
            this.moveTo(this.getX(), this.getY() + 2.2, this.getZ(), this.getYRot(), 0);
         }
         super.show(act);
      }

      private void down() {
         this.form(DOWN);
         this.setNoGravity(false);
      }

      boolean hanging() {
         return this.form() != DOWN;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.cry--;
         this.drop--;
         if (!this.hanging() || this.shown || this.pack() == null || this.deathTime > 0) {
            return;
         }
         double want = this.asleep() ? asleepAt(this.lintel) : this.act() == LISTEN ? 1.7 : this.lintel > 5 ? 4.6 : 2.4;
         if (Double.isNaN(this.high)) {
            this.high = want;
         }
         this.high += Math.clamp(want - this.high, -.16, .16);
         Vec3 at = this.pack().net.world(x(this.ring, this.place), this.high, z(this.ring, this.place));
         this.setDeltaMovement(Vec3.ZERO);
         this.setPos(at.x, at.y, at.z);
         if (this.getHealth() < this.getMaxHealth() * .5F && !this.asleep() && this.act() != WAKE && this.act() != DROP) {
            // it can hold on no longer
            this.act(DROP);
         }
      }

      /** Does it hear this hunter? A run at 16, a walk at 8, one who creeps at 3; a blow as far as a run. */
      private boolean hears(ServerPlayer hunter, double distance) {
         boolean loud = hunter.isSprinting() || hunter.swinging, moves = hunter.getDeltaMovement().horizontalDistanceSqr() > .001 || hunter.walkDist - hunter.walkDistO > .02F;
         return distance < (loud ? 16 : hunter.isShiftKeyDown() ? 3 : moves ? 8 : 3.5);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.hears(hunter, distance)) {
            if (this.heard <= 0) {
               // the ears turn a full second before anything else
               this.gap = Math.max(this.gap, 20);
               this.sound(SoundEvents.WARDEN_LISTENING, 1.0F, 1.6F);
            }
            this.heard = 60;
            this.deaf = 0;
         } else {
            this.heard--;
            this.deaf++;
         }
         this.flag(0, this.heard > 0);
         if (this.hanging()) {
            this.hung(hunter, distance);
            return;
         }
         if (this.fed(80)) {
            return;
         }
         if (this.heard <= 0 && this.deaf < 200) {
            if (this.tickCount % 30 == 0) {
               this.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, 1.0F, 1.8F);
            }
            return;
         }
         if (distance > 2.0 || !this.clear(hunter)) {
            if (this.cry <= 0 && this.gap <= 0 && distance < 8 && this.clear(hunter)) {
               this.act(CRY);
               return;
            }
            this.seek(hunter, 1.0);
            return;
         }
         this.face(hunter.getX(), hunter.getZ(), 12);
         if (this.gap <= 0 && this.turn(hunter)) {
            this.act(RAKE);
         }
      }

      private void hung(ServerPlayer hunter, double distance) {
         double off = Math.toRadians(Floor04Ground.turn(this.pack() == null ? 0 : this.pack().net.bearingOf(hunter.position()) - this.place)) * this.ring;
         this.face(hunter.getX(), hunter.getZ(), this.heard > 0 ? 8 : 1);
         if (this.heard > 0) {
            if (this.tickCount % 9 == 0) {
               this.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, 1.0F, 1.4F + this.random.nextFloat() * .5F);
            }
            // along the bars, no more than 10 from its place
            double to = this.place + Math.toDegrees(Math.clamp(off, -.13, .13) / this.ring), far = Math.toDegrees(10 / this.ring);
            if (this.gap <= 14) {
               this.place = this.spot + Math.clamp(Floor04Ground.turn(to - this.spot), -far, far);
            }
         }
         // nobody left near: it comes down and looks for them
         this.alone = distance > 20 ? this.alone + 1 : 0;
         if (this.alone > 500) {
            this.act(DROP);
            return;
         }
         if (this.gap > 0 || this.heard <= 0) {
            return;
         }
         if (distance < 1.9 && this.drop <= 0) {
            this.act(DROP);
         } else if (this.cry <= 0 && distance < 9.5) {
            this.act(CRY);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case CRY -> {
               if (this.age == 1) {
                  this.before = this.getHealth();
                  this.sound(SoundEvents.WARDEN_SNIFF, 2.0F, 1.5F);
               }
               if (this.age < 24) {
                  if (hunter != null) {
                     this.face(hunter.getX(), hunter.getZ(), 8);
                  }
                  if (this.age % 6 == 2) {
                     circle(level, this.getX(), this.ground() + .15, this.getZ(), 9, 0xE8DDE4, 60);
                  }
                  if (this.before - this.getHealth() >= this.getMaxHealth() * .1F) {
                     this.sound(SoundEvents.WARDEN_HURT, 1.0F, 1.7F);
                     this.cry = 120;
                     this.done(50);
                     return;
                  }
               }
               if (this.age == 24) {
                  this.sound(SoundEvents.WOLF_HOWL, 3.0F, .5F);
                  this.sound(SoundEvents.WARDEN_ROAR, .7F, 1.8F);
                  if (this.pack() != null) {
                     this.pack().called(this);
                  }
               }
               if (this.age >= 24 && this.age < 36) {
                  double r = (this.age - 23) * .75, was = r - .75;
                  circle(level, this.getX(), this.ground() + .2, this.getZ(), r, 0xFFD6DE, 20 + (int)(r * 5));
                  for (ServerPlayer player : this.hunters(16.0)) {
                     double d = flat(this.getX(), this.getZ(), player);
                     if (d <= r + .3 && d > was - .3 && Math.abs(player.getY() - this.ground()) < 2 && (this.pack() == null || this.pack().net.heard(this.position().add(0, .5, 0), player.getEyePosition()))
                        && this.burnt(player, .5F)) {
                        player.knockback(.5, this.getX() - player.getX(), this.getZ() - player.getZ());
                     }
                  }
               }
               if (this.age >= 46) {
                  this.cry = 200;
                  if (this.hanging()) {
                     if (++this.cries >= 3) {
                        this.act(DROP);
                     } else {
                        this.act(LISTEN);
                     }
                  } else {
                     this.done(20);
                  }
               }
            }
            case LISTEN -> {
               // low on the bars, within reach of a sword
               if (this.age == 6) {
                  this.sound(SoundEvents.CHAIN_FALL, 1.0F, 1.2F);
               }
               if (this.age >= 60) {
                  this.done(20);
               }
            }
            case DROP -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.CHAIN_BREAK, 1.2F, 1.5F);
                  this.mark(this.getX(), this.ground(), this.getZ(), 1.8, 18, 1.0F, 0xFF5068, null);
               }
               if (this.age == 16) {
                  this.down();
               }
               if (this.age > 16 && this.age < 30 && !this.onGround()) {
                  this.setDeltaMovement(0, -.9, 0);
               }
               if (this.age == 20) {
                  this.sound(SoundEvents.RAVAGER_STEP, 1.5F, .8F);
               }
               if (this.age >= 34) {
                  this.done(14);
               }
            }
            case RAKE -> {
               if (hunter != null && this.age < 9) {
                  this.face(hunter.getX(), hunter.getZ(), 14);
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.BAT_TAKEOFF, 1.0F, .5F);
               }
               if (this.age == 13) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, .7F);
                  this.swing(2.2, 110.0F, .7F);
               }
               if (this.age >= 24) {
                  this.done(28);
               }
            }
            default -> {
               if (this.age % 11 == 3) {
                  this.sound(SoundEvents.GENERIC_EAT, 1.0F, 1.2F);
               }
               if (this.age >= 80) {
                  this.done(10);
               }
            }
         }
      }

      /** The floor under it. */
      private double ground() {
         if (this.onGround()) {
            return this.getY();
         }
         for (double y = this.getY(); y > this.getY() - 9; y -= 1) {
            double at = this.pack() == null ? Double.NaN : this.pack().net.feet(this.getX(), this.getZ(), y);
            if (!Double.isNaN(at)) {
               return at;
            }
         }
         return this.getY();
      }

      @Override
      protected boolean canReel() {
         return super.canReel() && !(this.hanging() && this.act() == DROP);
      }

      @Override
      public boolean isPushable() {
         return !this.hanging() && super.isPushable();
      }

      @Override
      public void die(DamageSource source) {
         this.setNoGravity(false);
         super.die(source);
         this.sound(SoundEvents.WARDEN_DEATH, .6F, 1.9F);
      }

      @Override
      protected int dying() {
         return 30;
      }

      @Override
      protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.BAT_HURT;
      }

      @Override
      public float getVoicePitch() {
         return .5F;
      }
   }

   // ---------------------------------------------------------------- the Yoked

   /** The heavy one, still wearing the frame of its door. It cannot turn once it runs, and its own bars catch on the wall. */
   static final class Yoked extends Beast {
      static final int CHARGE = FIRST, HOOK = FIRST + 1, STAMP = FIRST + 2, STUCK = FIRST + 3, EAT = FIRST + 4;
      private int charge = 40, hook, stamp = 80;
      private double run;
      private Vec3 from = Vec3.ZERO;
      private final List<ServerPlayer> hit = new ArrayList<>();
      private int side = 1;
      /** Standing over the drain with its back to the way in. */
      boolean meal;

      Yoked(EntityType<? extends Yoked> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "yoked";
      }

      @Override
      boolean broad() {
         return true;
      }

      @Override
      int eating() {
         return EAT;
      }

      @Override
      boolean open() {
         return super.open() || this.act() == STUCK;
      }

      @Override
      protected int waking() {
         return 34;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.RAVAGER_ROAR, 1.6F, .6F);
         this.sound(SoundEvents.CHAIN_PLACE, 1.6F, .5F);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.charge--;
         this.hook--;
         this.stamp--;
         // heard round the ring long before it is seen
         if (!this.asleep() && this.act() == REST && this.tickCount % 17 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > .001) {
            this.sound(SoundEvents.RAVAGER_STEP, 1.8F, .6F);
            this.sound(SoundEvents.CHAIN_STEP, 1.8F, .5F);
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.fed(40)) {
            return;
         }
         if (!this.clear(hunter)) {
            this.seek(hunter, 1.0);
            return;
         }
         if (this.gap <= 0 && this.turn(hunter)) {
            if (this.stamp <= 0 && distance < 4 && this.off(hunter) > 60) {
               this.act(STAMP);
               return;
            }
            if (this.hook <= 0 && distance < 3.9 && this.off(hunter) < 70) {
               this.act(HOOK);
               return;
            }
            if (this.stamp <= 0 && distance < 4.4) {
               this.act(STAMP);
               return;
            }
            if (this.charge <= 0 && distance > 5 && distance < 16 && Math.abs(hunter.getY() - this.getY()) < 1.2 && (this.pack() == null || this.pack().net.line(this.position(), hunter.position(), 1.2))) {
               this.act(CHARGE);
               return;
            }
         }
         if (distance > 2.8) {
            this.seek(hunter, 1.0);
         } else {
            this.face(hunter.getX(), hunter.getZ(), 5);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case CHARGE -> this.charging(level, hunter);
            case HOOK -> {
               if (this.age == 1) {
                  this.side = this.random.nextBoolean() ? 1 : -1;
                  this.flag(1, this.side > 0);
                  this.sound(SoundEvents.IRON_DOOR_OPEN, 1.6F, .4F);
               }
               if (this.age < 13 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 6);
               }
               if (this.age == 21) {
                  this.sound(SoundEvents.RAVAGER_ATTACK, 1.6F, .6F);
                  this.sound(SoundEvents.ANVIL_LAND, .4F, .6F);
                  for (ServerPlayer player : this.hunters(8.0)) {
                     float to = (float)Math.toDegrees(Mth.atan2(player.getZ() - this.getZ(), player.getX() - this.getX())) - 90.0F;
                     float angle = Mth.wrapDegrees(to - this.getYRot());
                     // the head went down on one side and comes up across: beside where it went down is free
                     if (flat(this.getX(), this.getZ(), player) <= 4.4 && Math.abs(angle) <= 90 && !(angle * this.side > 42) && Math.abs(player.getY() - this.getY()) < 3
                        && player.hurt(this.damageSources().mobAttack(this), this.power(1.8F))) {
                        player.knockback(1.2, this.getX() - player.getX(), this.getZ() - player.getZ());
                     }
                  }
               }
               if (this.age >= 38) {
                  this.hook = 40;
                  this.done(16);
               }
            }
            case STAMP -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.RAVAGER_AMBIENT, 1.6F, .5F);
                  this.mark(this.getX(), this.getY(), this.getZ(), 5.0, 22, 1.2F, 0xFF9040, () -> {
                     this.sound(SoundEvents.GENERIC_EXPLODE.value(), .8F, .7F);
                     this.sound(SoundEvents.CHAIN_FALL, 1.6F, .5F);
                  });
               }
               if (this.age >= 40) {
                  this.stamp = 220;
                  this.done(18);
               }
            }
            case STUCK -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.ANVIL_LAND, 1.4F, .5F);
                  this.sound(SoundEvents.RAVAGER_STUNNED, 1.6F, .7F);
               }
               if (this.age % 14 == 8) {
                  this.sound(SoundEvents.CHAIN_HIT, 1.4F, .5F);
               }
               if (this.age >= 60) {
                  this.sound(SoundEvents.CHAIN_BREAK, 1.6F, .5F);
                  this.done(14);
               }
            }
            default -> {
               if (this.age % 13 == 3) {
                  this.sound(SoundEvents.GENERIC_EAT, 1.4F, .4F);
               }
               if (this.age >= 40) {
                  this.done(8);
               }
            }
         }
      }

      private void charging(ServerLevel level, ServerPlayer hunter) {
         if (this.age == 1) {
            this.sound(SoundEvents.RAVAGER_ROAR, 1.6F, .7F);
            this.hit.clear();
            this.run = 0;
         }
         if (this.age <= 30) {
            if (this.age % 9 == 4) {
               this.sound(SoundEvents.GRINDSTONE_USE, 1.0F, .6F);
               Vec3 at = this.ahead(1.6);
               level.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT, at.x, at.y + .2, at.z, 10, .4, .1, .4, .3);
            }
            if (this.age < 22 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 7);
            }
            if (this.age % 4 == 0) {
               this.warn(level, 18, 1.5, 0xFF7030);
            }
            this.from = this.position();
            return;
         }
         if (this.act() != CHARGE) {
            return;
         }
         // where it stands is where the last push brought it: stopped short means a wall
         double gone = this.position().subtract(this.from).horizontalDistance();
         if (this.age > 33 && gone < .15) {
            boolean iron = this.horizontalCollision;
            this.charge = 180;
            if (iron) {
               this.act(STUCK);
            } else {
               this.done(20);
            }
            return;
         }
         this.run += gone;
         this.from = this.position();
         Vec3 to = this.ahead(1).subtract(this.position());
         double edge = this.pack() == null ? 0 : this.pack().net.feet(this.getX() + to.x * 1.6, this.getZ() + to.z * 1.6, this.getY());
         boolean brink = Double.isNaN(edge) && level.getBlockState(net.minecraft.core.BlockPos.containing(this.getX() + to.x * 1.8, this.getY() + .5, this.getZ() + to.z * 1.8)).isAir()
            && level.getBlockState(net.minecraft.core.BlockPos.containing(this.getX() + to.x * 1.8, this.getY() - 1.5, this.getZ() + to.z * 1.8)).isAir();
         if (this.run > 18 || brink) {
            // it will not run off the rim
            this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
            this.charge = 180;
            this.done(26);
            return;
         }
         this.setDeltaMovement(to.x * .62, this.getDeltaMovement().y, to.z * .62);
         this.hasImpulse = true;
         if (this.age % 5 == 0) {
            this.sound(SoundEvents.RAVAGER_STEP, 2.0F, .7F);
         }
         for (ServerPlayer player : this.hunters(6.0)) {
            if (!this.hit.contains(player) && flat(this.getX() + to.x * 1.2, this.getZ() + to.z * 1.2, player) < 1.9 && Math.abs(player.getY() - this.getY()) < 2.5) {
               this.hit.add(player);
               if (this.burnt(player, 2.5F)) {
                  player.setDeltaMovement(to.x * 1.1, .5, to.z * 1.1);
                  player.hurtMarked = true;
               }
            }
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         // the yoke takes the edge off what comes from the front
         if (source.getEntity() instanceof ServerPlayer player && !this.open() && this.act() != REEL && this.off(player) < 70) {
            amount *= .6F;
            if (this.level() instanceof ServerLevel level) {
               Vec3 at = this.ahead(1.4);
               level.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT, at.x, at.y + 1.7, at.z, 5, .5, .5, .5, .2);
            }
         }
         return super.hurt(source, amount);
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         this.sound(SoundEvents.RAVAGER_DEATH, 1.6F, .6F);
         if (this.stage != null) {
            // the frame stays standing a while when the beast is gone
            Vec3 at = this.ahead(.9);
            float yaw = this.yBodyRot;
            this.stage.after(40, () -> {
               this.stage.prop("yoke", this.stage.x(at.x), this.stage.y(at.y), this.stage.z(at.z), yaw, 0).passing(200);
               this.stage.sound(SoundEvents.ANVIL_LAND, this.stage.x(at.x), this.stage.y(at.y), this.stage.z(at.z), .6F, .5F);
            });
         }
      }

      @Override
      protected int dying() {
         return 44;
      }

      @Override
      protected net.minecraft.sounds.SoundEvent getAmbientSound() {
         return SoundEvents.RAVAGER_AMBIENT;
      }

      @Override
      public float getVoicePitch() {
         return .5F;
      }

      @Override
      protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.RAVAGER_HURT;
      }
   }
}
