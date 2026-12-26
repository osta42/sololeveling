package com.sololeveling;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * One telescope and its light. Everything its picture needs is in one number, the state of its shape: from which angle it
 * swings, by how much, how it shines and how many of its lamps are lit. Server and picture both work the angle out from that
 * and the ticks since, so what is seen on the floor is exactly what counts.
 */
public final class GateC1Glass {
   public static final double GREAT_FROM = 3.5, GREAT_TO = 21.5, GREAT_HALF = 2.5, SMALL_FROM = 1.5, SMALL_TO = 10.0, SMALL_HALF = 1.5;
   public static final int DULL = 0, FLARE = 1, HOT = 2, BURN = 3;
   static final int FLARES = 120, FILLS = 160, LAMPS = 8;
   /** Degrees a tick when a hunter turns it, and when it burns. */
   static final float QUICK = 6, SLOW = 1.5F;

   final GateStage stage;
   final double x, y, z, from, to, half;
   final FloorProp prop;
   private int fill = FILLS, flare;
   /** The hunters' last word: ticks until it can be turned again. */
   private int rest;
   /** Its lamps are out for good. */
   boolean dead;

   GateC1Glass(GateStage stage, boolean great, double x, double y, double z, int angle) {
      this.stage = stage;
      this.x = x;
      this.y = y;
      this.z = z;
      this.from = great ? GREAT_FROM : SMALL_FROM;
      this.to = great ? GREAT_TO : SMALL_TO;
      this.half = great ? GREAT_HALF : SMALL_HALF;
      this.prop = stage.prop(great ? "glass" : "finder", x, y, z, 0, state(angle, 0, DULL, LAMPS));
   }

   // ---------------------------------------------------------------- the one number

   static int state(int from, int by, int mode, int lamps) {
      return Math.floorMod(from, 360) | by + 360 << 9 | mode << 19 | lamps << 21;
   }

   public static int mode(int state) {
      return state >> 19 & 3;
   }

   public static int lamps(int state) {
      return state >> 21 & 15;
   }

   /** Where its light lies after so many ticks: degrees as a creature's yaw, 0 south, 90 west. */
   public static float angle(int state, float since) {
      int from = state & 511, by = (state >> 9 & 1023) - 360;
      return from + Math.signum(by) * Math.min(Math.abs(by), since * (mode(state) == BURN ? SLOW : QUICK));
   }

   private int state() {
      return this.prop.state();
   }

   float angle() {
      return angle(this.state(), this.prop.since(0));
   }

   private boolean swings() {
      int by = Math.abs((this.state() >> 9 & 1023) - 360);
      return this.prop.since(0) * (mode(this.state()) == BURN ? SLOW : QUICK) < by;
   }

   boolean shines() {
      return mode(this.state()) == FLARE;
   }

   boolean burns() {
      return mode(this.state()) == BURN;
   }

   /** It is his now: about to burn, or burning. */
   boolean taken() {
      return mode(this.state()) >= HOT;
   }

   boolean full() {
      return this.fill >= FILLS;
   }

   // ---------------------------------------------------------------- where its light is

   /** Whether this place lies in the lane, bright or not. */
   boolean over(double px, double py, double pz) {
      double a = Math.toRadians(this.angle()), dx = px - this.x, dz = pz - this.z, along = -Math.sin(a) * dx + Math.cos(a) * dz, across = Math.cos(a) * dx + Math.sin(a) * dz;
      return along >= this.from && along <= this.to && Math.abs(across) <= this.half && py > this.y - 1.5 && py < this.y + 7;
   }

   boolean over(Entity one) {
      return this.over(this.stage.x(one.getX()), this.stage.y(one.getY()), this.stage.z(one.getZ()));
   }

   /** A point in the lane, so far along (0 to 1) and so far aside (-1 to 1), in the stage's own numbers. */
   Vec3 at(double along, double aside, double up) {
      double a = Math.toRadians(this.angle()), l = this.from + (this.to - this.from) * along, w = this.half * aside;
      return new Vec3(this.x - Math.sin(a) * l + Math.cos(a) * w, this.y + up, this.z + Math.cos(a) * l + Math.sin(a) * w);
   }

   double far(Entity one) {
      return Math.hypot(this.stage.x(one.getX()) - this.x, this.stage.z(one.getZ()) - this.z);
   }

   // ---------------------------------------------------------------- turning it

   /** A hunter has put a hand to the wheel: the light falls on the far side of the glass from them. True if it broke his hold on it. */
   boolean struck(ServerPlayer hunter) {
      if (this.dead || this.rest > 0 || this.stage.won) {
         return false;
      }
      this.rest = 8;
      boolean freed = this.taken();
      double dx = this.x - this.stage.x(hunter.getX()), dz = this.z - this.stage.z(hunter.getZ());
      int want = (int)Math.round(Math.toDegrees(Math.atan2(-dx, dz)));
      int now = Math.round(this.angle()), by = Math.floorMod(want - now + 180, 360) - 180;
      if (this.full() || freed) {
         this.flare = FLARES;
         this.fill = 0;
         this.prop.state(state(now, by, FLARE, 0));
         this.stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, this.x, this.y + 2, this.z, 2.4F, 0.6F);
         this.stage.sound(SoundEvents.BEACON_ACTIVATE, this.x, this.y + 2, this.z, 0.9F, 1.7F);
      } else {
         this.prop.state(state(now, by, this.shines() ? FLARE : DULL, lamps(this.state())));
      }
      this.stage.sound(SoundEvents.COPPER_GRATE_HIT, this.x, this.y + 1, this.z, 1.4F, 0.6F);
      this.stage.sound(SoundEvents.GRINDSTONE_USE, this.x, this.y + 5, this.z, 0.8F, 0.55F);
      return freed;
   }

   /** He takes it: it glows red where it lies, for as long as he warns. */
   void take() {
      this.flare = 0;
      this.prop.state(state(Math.round(this.angle()), 0, HOT, lamps(this.state())));
   }

   /** And it burns along the floor. */
   void sweep(int by) {
      this.prop.state(state(Math.round(this.angle()), by, BURN, lamps(this.state())));
   }

   /** He lets it go. */
   void free() {
      if (this.taken()) {
         this.prop.state(state(Math.round(this.angle()), 0, DULL, lamps(this.state())));
      }
   }

   /** For the ending: back to the south, its eye to the north; and its lamps go out, one by one. */
   void home(int lamps) {
      this.dead = true;
      int now = Math.round(this.angle());
      this.prop.state(state(now, Math.floorMod(-now + 180, 360) - 180, DULL, lamps));
   }

   void dim(int lamps) {
      this.prop.state(state(Math.round(this.angle()), 0, DULL, lamps));
   }

   void tick() {
      if (this.rest > 0) {
         this.rest--;
      }
      if (this.dead) {
         return;
      }
      if (this.shines() && --this.flare <= 0 && !this.swings()) {
         this.prop.state(state(Math.round(this.angle()), 0, DULL, 0));
         this.stage.sound(SoundEvents.CANDLE_EXTINGUISH, this.x, this.y + 3, this.z, 1.6F, 0.6F);
         return;
      }
      if (this.shines() || this.fill >= FILLS) {
         return;
      }
      this.fill++;
      int lit = this.fill * LAMPS / FILLS;
      if (lit > lamps(this.state()) && !this.swings() && !this.taken()) {
         this.prop.state(state(Math.round(this.angle()), 0, DULL, lit));
         this.stage.sound(lit == LAMPS ? SoundEvents.AMETHYST_BLOCK_RESONATE : SoundEvents.AMETHYST_CLUSTER_STEP, this.x, this.y + 3, this.z, lit == LAMPS ? 1.8F : 0.6F, lit == LAMPS ? 1.2F : 0.8F + lit * 0.1F);
      }
   }
}
