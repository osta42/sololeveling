package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The Deckhand: two press at a time, the others go round their hunter outside the light. Its line pulls hunters out of it. */
public final class GateE1Deckhand extends GateE1Foggy {
   public static final int HAND = FIRST, LINE = FIRST + 1, FLINCH = FIRST + 2;
   /** The line: from and to how far it is thrown, half its width, and the tick it flies. */
   public static final double NEAR = 4.0, LONG = 10.0, WIDE = 0.6;
   public static final int THROWN = 18, SLAPS = 13;
   private boolean presses;
   private int lineAt;
   private double side = this.random.nextBoolean() ? 1.0 : -1.0;

   public GateE1Deckhand(EntityType<? extends GateE1Deckhand> type, Level level) {
      super(type, level);
      this.setNoGravity(true);
   }

   @Override
   protected String figure() {
      return "deckhand";
   }

   @Override
   protected boolean flinch() {
      if (this.act() == REST || this.age < 8 && (this.act() == HAND || this.act() == LINE)) {
         this.act(FLINCH);
         this.sound(SoundEvents.VEX_HURT, 0.9F, 0.6F);
         return true;
      }
      return false;
   }

   /** Two at a time for one hunter, one more for each hunter more. */
   private boolean mayPress() {
      if (this.presses) {
         return true;
      }
      int others = 0;
      for (FloorMob mob : this.stage.group(this.group())) {
         others += mob instanceof GateE1Deckhand hand && hand.presses ? 1 : 0;
      }
      this.presses = others < 1 + (this.stage instanceof GateStage gate ? gate.party : 1);
      return this.presses;
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.stage == null || this.gap <= 0 && this.mayPress()) {
         if (distance > NEAR + 0.6 && distance < LONG - 0.5 && this.tickCount > this.lineAt && Math.abs(hunter.getY() - this.getY()) < 1.5 && this.getSensing().hasLineOfSight(hunter)) {
            this.lineAt = this.tickCount + 160 + this.random.nextInt(80);
            this.act(LINE);
            return;
         }
         this.stalk(hunter, 2.0, 1.15);
         if (distance < 2.7 && Math.abs(hunter.getY() - this.getY()) < 2.0) {
            this.act(HAND);
         }
         return;
      }
      this.presses = false;
      this.round(hunter, distance);
   }

   /** Round its hunter at some distance, rather where it is dark. */
   private void round(ServerPlayer hunter, double distance) {
      if (this.tickCount % 10 != 0 && !this.getNavigation().isDone()) {
         return;
      }
      GateE1Lamp lamp = GateE1Lamp.of(this.stage);
      double hx = this.stage.x(hunter.getX()), hz = this.stage.z(hunter.getZ()), at = Math.atan2(this.x() - hx, this.z() - hz);
      for (int i = 0; i < 4; i++) {
         double a = at + this.side * (0.5 + 0.35 * (i / 2)) * (i % 2 == 0 ? 1 : -1), x = hx + Math.sin(a) * 6.0, z = hz + Math.cos(a) * 6.0, r = Math.max(1.0, Math.hypot(x, z)), keep = Math.clamp(r, 18.3, 24.4);
         x *= keep / r;
         z *= keep / r;
         if (i == 3 || lamp == null || !lamp.litAt(x, z)) {
            if (i % 2 == 1) {
               this.side = -this.side;
            }
            Vec3 to = this.stage.world(x, 0.0, z);
            this.getNavigation().moveTo(to.x, to.y, to.z, 1.0);
            return;
         }
      }
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case HAND -> {
            if (this.age == 1) {
               this.sound(SoundEvents.VEX_CHARGE, 0.9F, 0.5F);
            }
            if (this.age < 9 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 14.0F);
            }
            if (this.age == SLAPS) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.9F, 0.7F);
               if (this.swing(2.7, 100.0F, 0.6F) > 0) {
                  for (ServerPlayer one : this.hunters(3.6)) {
                     if (one.hurtTime > 0 && this.off(one) <= 50.0F) {
                        Wounds.add(one, Wounds.Kind.FROST, this, 1);
                     }
                  }
               }
            }
            if (this.age >= 28) {
               this.over(34);
            }
         }
         case LINE -> {
            if (this.age == 1) {
               this.sound(SoundEvents.CROSSBOW_LOADING_START.value(), 1.0F, 0.6F);
            }
            if (this.age < 11 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 14.0F);
            }
            if (this.age % 5 == 0 && this.age < THROWN) {
               this.sound(SoundEvents.FISHING_BOBBER_THROW, 0.7F, 0.6F);
            }
            if (this.age == THROWN) {
               this.sound(SoundEvents.TRIDENT_THROW.value(), 1.0F, 0.8F);
               this.heave();
            }
            if (this.age >= THROWN + 24) {
               this.over(40);
            }
         }
         default -> {
            if (this.age >= 14) {
               this.done(10);
            }
         }
      }
   }

   private void over(int gap) {
      this.presses = false;
      this.done(gap);
   }

   /** The first in the strip is pulled towards it: out of the light, or into a Rower's lane. */
   private void heave() {
      double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a), best = LONG;
      ServerPlayer first = null;
      for (ServerPlayer one : this.hunters(LONG + 2.0)) {
         double x = one.getX() - this.getX(), z = one.getZ() - this.getZ(), on = x * dx + z * dz;
         if (on > 0.5 && on <= best && Math.abs(x * dz - z * dx) <= WIDE + 0.3 && Math.abs(one.getY() - this.getY()) < 2.0) {
            best = on;
            first = one;
         }
      }
      if (first != null && Fight.hurt(first, this.damageSources().mobAttack(this), this.power(0.4F))) {
         double pull = Math.min(4.6, best - 1.8);
         // thrown away from a point behind them is thrown towards it
         Fight.throwBack(first, first.getX() + dx, first.getZ() + dz, Math.max(1.0, pull), 0.32);
         this.sound(SoundEvents.FISHING_BOBBER_RETRIEVE, 1.4F, 0.5F);
      }
   }
}
