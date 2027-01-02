package com.huntercampaign.people;

import com.huntercampaign.places.Spots;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Somebody's own day: up in the morning, to work or about the town by turns, in the evening where the others are, at night home
 * behind their door. Out of the rain. Everything hangs on the hour and on who they are, so a loaded town is where it should be.
 */
final class Day {
   /** Where to be now, and how. */
   private record Plan(String name, Vec3 at, float yaw, Stance stance, boolean home) {
   }

   /** One stay somewhere, in ticks. */
   private static final int STAY = 1500, EVENING = 10800;
   private final Folk me;
   private Plan plan;
   private boolean there, settled;
   private int idle, avoid = -1;
   private Folk partner;
   /** For the test, which may not touch the world's time and weather. */
   int shift;
   /** Whose spots they live by: "town." is Threescore; somewhere else for a later chapter. */
   String place = "town.";
   boolean rain;

   Day(Folk me) {
      this.me = me;
   }

   void again() {
      this.plan = null;
      this.there = false;
      this.partner = null;
   }

   String at() {
      return this.plan == null ? "" : this.plan.name;
   }

   /** For the test: the place itself. */
   Vec3 goal() {
      return this.plan == null ? Vec3.ZERO : this.plan.at;
   }

   boolean arrived() {
      return this.there;
   }

   private ServerLevel level() {
      return (ServerLevel)this.me.level();
   }

   int hour() {
      return (int)Math.floorMod(this.level().getDayTime() + this.shift, 24000L);
   }

   private boolean wet(Vec3 at) {
      BlockPos p = BlockPos.containing(at.x, at.y + 1.0, at.z);
      return this.rain ? this.level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, p.getX(), p.getZ()) <= p.getY() : this.level().isRainingAt(p);
   }

   void tick() {
      if (this.plan == null || (this.me.tickCount + this.me.getId()) % 20 == 0) {
         Plan next = this.plan();
         if (this.plan == null || !next.name.equals(this.plan.name) || !next.at.equals(this.plan.at)) {
            this.plan = next;
            this.there = false;
            this.partner = null;
         }
      }
      if (!this.settled) { // just made or loaded: where the hour wants them, if nobody sees it
         this.settled = true;
         if (this.me.position().distanceToSqr(this.plan.at) > 64.0 && !People.seen(this.me, this.me.position()) && !People.seen(this.me, this.plan.at)) {
            this.me.rise();
            this.me.teleportTo(this.plan.at.x, this.plan.at.y, this.plan.at.z);
         }
      }
      if (!this.there) {
         if (this.me.gone()) {
            this.me.gone(false);
            this.me.door();
         }
         if (this.me.stance() != Stance.STAND) {
            this.me.take(Stance.STAND);
         }
         if (this.me.go(this.plan.at, this.plan.home && this.wet(this.me.position()) ? 2.2 : 1.0, false)) {
            this.there = true;
            this.avoid = -1;
            this.idle = 0;
            if (this.plan.home) {
               this.me.gone(true);
               this.me.door();
            }
         } else if (this.me.givesUp()) {
            this.avoid = this.block();
            this.again();
         }
         return;
      }
      if (this.plan.home) {
         return;
      }
      this.stand();
   }

   /** At their place: their work, or a word with who stands near, or what they do when they wait. */
   private void stand() {
      if (this.plan.stance != null) {
         this.me.turn(this.plan.yaw);
         if (this.me.stance() != this.plan.stance && !(this.plan.stance == Stance.SIT && this.me.stance() == Stance.GROUND)) {
            this.me.take(this.plan.stance);
         }
         return;
      }
      if (this.me.tickCount % 40 == 0) {
         this.partner = null;
         double near = 12.5;
         for (Folk one : People.loaded(this.level())) {
            if (one != this.me && !one.told() && !one.gone() && one.day.there && one.day.plan != null && one.day.plan.stance == null && one.distanceToSqr(this.me) < near) {
               near = one.distanceToSqr(this.me);
               this.partner = one;
            }
         }
      }
      Stance want;
      if (this.partner != null && !this.partner.isRemoved()) {
         this.me.turnTo(this.partner.position());
         this.me.getLookControl().setLookAt(this.partner, 10.0F, 30.0F);
         boolean mine = (this.level().getGameTime() / 90 + (this.me.getId() < this.partner.getId() ? 1 : 0)) % 2 == 0;
         want = mine ? Stance.CHAT : Stance.STAND;
      } else {
         this.me.turn(this.plan.yaw);
         Stance[] habits = People.life(this.me).habits();
         want = habits[(this.idle++ / 260) % habits.length];
      }
      if (this.me.stance() != want && !(want == Stance.SIT && this.me.stance() == Stance.GROUND)) {
         this.me.take(want);
      }
   }

   private int block() {
      return (this.hour() + People.index(this.me.who()) * 211) / STAY;
   }

   private Plan plan() {
      People.Life life = People.life(this.me);
      int i = People.index(this.me.who()), hour = this.hour(), up = 100 + i * 173 % 1300, bed = 12300 + i * 137 % 900;
      if (life.child()) {
         bed -= 900;
      }
      Plan home = this.home(life);
      if ((hour < up || hour > bed) && home != null) {
         return home;
      }
      Plan out = hour > EVENING ? this.ring("inn", i) : null;
      if (out == null) {
         out = this.about(life, i);
      }
      if (life.minds() && this.wet(out.at)) {
         Plan inn = i % 2 == 0 ? this.ring("inn", i) : null;
         return inn != null && !this.wet(inn.at) ? inn : home != null ? home : out;
      }
      return out;
   }

   private Plan home(People.Life life) {
      Map<String, Spots.Spot> doors = Spots.under(this.level(), this.place + "home.");
      if (doors.isEmpty()) {
         return null;
      }
      String name = this.place + "home." + life.home(); // the later ones have numbers of their own
      if (!doors.containsKey(name)) {
         name = this.place + "home." + (Math.floorMod(life.home() - 1, doors.size()) + 1);
      }
      Spots.Spot door = doors.containsKey(name) ? doors.get(name) : doors.values().iterator().next();
      return new Plan(name, door.at(), door.yaw(), null, true);
   }

   private Plan about(People.Life life, int i) {
      int block = this.block();
      Spots.Spot work = life.work().isEmpty() ? null : Spots.get(this.level(), this.place + life.work());
      if (work != null && block != this.avoid && (life.always() || (block + i) % 3 != 2)) {
         return new Plan(this.place + life.work(), work.at(), work.yaw(), life.at(), false);
      }
      List<Map.Entry<String, Spots.Spot>> walks = new ArrayList<>(Spots.under(this.level(), this.place + "walk.").entrySet());
      for (int k = 0; k < walks.size(); k++) {
         var one = walks.get(Math.floorMod(i * 5 + block * 3 + k + (block == this.avoid ? 7 : 0), walks.size()));
         if (People.loaded(this.level()).stream().noneMatch(f -> f != this.me && !f.told() && f.day.at().equals(one.getKey()))) {
            return new Plan(one.getKey(), one.getValue().at(), one.getValue().yaw(), null, false);
         }
      }
      Plan square = this.ring("square", i);
      return square != null ? square : new Plan("", this.me.anchor, this.me.anchorYaw, null, false);
   }

   /** Not all on one dot: round it, on firm ground, looking in, wider and wider until there is a place nobody else has. */
   private Plan ring(String name, int i) {
      Spots.Spot spot = Spots.get(this.level(), this.place + name);
      if (spot == null) {
         return null;
      }
      if (this.plan != null && this.plan.name.equals(this.place + name) && this.plan.at.distanceToSqr(spot.at()) > 0.01 && this.free(this.plan.at)) {
         return this.plan;
      }
      for (int k = 0; k < 120; k++) {
         double turn = (i + k * 3) * 2.39996, far = 1.5 + (i + k) % 3 * 0.9 + k / 10 * 0.6;
         Vec3 at = firm(this.level(), spot.at().add(Math.cos(turn) * far, 0.0, Math.sin(turn) * far));
         if (at != null && this.free(at)) {
            return new Plan(this.place + name, at, Folk.yaw(at, spot.at()), null, false);
         }
      }
      return new Plan(this.place + name, spot.at(), spot.yaw(), null, false);
   }

   /** Nobody else of the place stands there or is on the way there. */
   private boolean free(Vec3 at) {
      return People.loaded(this.level()).stream().noneMatch(f -> f != this.me && !f.told() && f.day.plan != null && !f.day.plan.home && f.day.plan.at.distanceToSqr(at) < 1.9);
   }

   /** Firm ground with room for somebody, within a block up or down; null if there is none. */
   static Vec3 firm(ServerLevel level, Vec3 at) {
      for (int dy : new int[] {0, 1, -1}) {
         BlockPos p = BlockPos.containing(at.x, at.y + 0.01 + dy, at.z);
         var below = level.getBlockState(p.below()).getCollisionShape(level, p.below());
         if (!below.isEmpty() && below.max(net.minecraft.core.Direction.Axis.Y) >= 0.9 && below.max(net.minecraft.core.Direction.Axis.Y) <= 1.0
            && level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty() && level.getFluidState(p).isEmpty()) {
            return new Vec3(Mth.floor(at.x) + 0.5, p.getY(), Mth.floor(at.z) + 0.5);
         }
      }
      return null;
   }
}
