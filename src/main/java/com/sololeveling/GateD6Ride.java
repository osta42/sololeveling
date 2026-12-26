package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The server's side of gate d6's floors, for one party: the clocks of the three decks, whoever is carried by them, the
 * rails and the horses that come down onto them, and what lands on a floor that turns.
 */
final class GateD6Ride {
   static final int PINK = 0xFF3C9C, GOLD = 0xFFD282;
   /** A creature that goes its own way for now: the floor does not take it along. */
   interface Loose {
      boolean loose();
   }

   private static final class Mark {
      int deck, left;
      double x, z, y, from;
      FloorProp drawn;
      java.util.function.Consumer<Vec3> then;
   }

   private static final class Trio {
      FloorProp drawn;
      int ride, age;
      boolean rode;
      GateLord by;
      final Map<UUID, Integer> hit = new HashMap<>();
   }

   final GateStage stage;
   private final FloorProp[] gears = new FloorProp[3];
   private final int[] wants = new int[3];
   private final double[] was = new double[3], turned = new double[3], sum = new double[3];
   private final FloorProp rails;
   private final int[] lit = new int[GateD6Deck.RAILS.length];
   private final List<Mark> marks = new ArrayList<>();
   private final List<Trio> trios = new ArrayList<>();
   private final Map<UUID, Integer> riding = new HashMap<>();
   /** Ticks the brake still holds, and until it can be pulled again. */
   int brake, brakeAgain;

   GateD6Ride(GateStage stage) {
      this.stage = stage;
      int[] small = GateD6Deck.SMALL[stage.arrangement];
      for (int i = 0; i < 3; i++) {
         int speed = i == 0 ? GateD6Deck.CHILD : GateD6Deck.IDLE;
         this.wants[i] = speed;
         this.gears[i] = i == 0 ? stage.prop("gear0", small[0], 0, small[1], 0, GateD6Deck.state(0, speed, speed))
            : stage.prop("gear" + i, GateD6Deck.CX, GateD6Deck.CY, GateD6Deck.CZ, 0, GateD6Deck.state(0, speed, speed));
      }
      this.rails = stage.prop("rails", GateD6Deck.CX, GateD6Deck.CY, GateD6Deck.CZ, 0, 0);
   }

   // ---------------------------------------------------------------- the clocks

   /** The great decks are to turn at these speeds. */
   void speed(int inner, int outer) {
      this.wants[1] = inner;
      this.wants[2] = outer;
   }

   /** Every deck comes slowly to rest: the end. */
   void still() {
      this.wants[0] = this.wants[1] = this.wants[2] = GateD6Deck.STILL;
      this.brake = 0;
      this.trios.stream().filter(t -> t.age < GateD6Deck.GO + GateD6Deck.runs(t.ride)).forEach(this::halt);
      this.trios.clear();
      java.util.Arrays.fill(this.lit, 0);
   }

   /** How far a deck has turned in all, in degrees. */
   double sum(int deck) {
      return this.sum[deck];
   }

   /** Degrees this deck went in this tick. */
   double turned(int deck) {
      return this.turned[deck];
   }

   void tick() {
      for (int i = 0; i < 3; i++) {
         FloorProp gear = this.gears[i];
         double since = gear.since(0.0F), now = GateD6Deck.angle(gear.state(), since);
         this.turned[i] = Mth.wrapDegrees(now - this.was[i]);
         this.sum[i] += this.turned[i];
         this.was[i] = now;
         int speed = GateD6Deck.speed(gear.state()), want = i > 0 && this.brake > 0 ? GateD6Deck.STOP : this.wants[i];
         if (want != speed && since >= Math.min(40, GateD6Deck.ease(speed))) {
            gear.state(GateD6Deck.state(now, speed, want));
         }
      }
      this.carry();
      if (this.brake > 0) {
         this.brake--;
      }
      if (this.brakeAgain > 0) {
         this.brakeAgain--;
      }
      this.land();
      this.trot();
      int mask = 0;
      for (int i = 0; i < this.lit.length; i++) {
         mask |= this.lit[i]-- > 0 ? 1 << i : 0;
      }
      if (mask != this.rails.state()) {
         this.rails.state(mask);
      }
      for (ServerPlayer player : this.stage.hunters()) {
         boolean on = this.deck(player.getX(), player.getY(), player.getZ()) == GateD6Deck.OUTER;
         if (on) {
            this.riding.merge(player.getUUID(), 1, Integer::sum);
         } else if (player.onGround()) {
            this.riding.remove(player.getUUID());
         }
      }
   }

   /** Ticks this hunter has ridden the outer deck without leaving it. */
   int rode(ServerPlayer player) {
      return this.riding.getOrDefault(player.getUUID(), 0);
   }

   // ---------------------------------------------------------------- who is on them

   /** The deck under a place in the world, or -1. */
   int deck(double x, double y, double z) {
      return GateD6Deck.deck(this.stage.arrangement, this.stage.x(x), this.stage.y(y), this.stage.z(z));
   }

   /** How far from the great carousel's middle. */
   double out(double x, double z) {
      return Math.hypot(this.stage.x(x) - GateD6Deck.CX, this.stage.z(z) - GateD6Deck.CZ);
   }

   /** The angle a place lies at from the great carousel's middle, from the east toward the south. */
   double round(double x, double z) {
      return Math.atan2(this.stage.z(z) - GateD6Deck.CZ, this.stage.x(x) - GateD6Deck.CX);
   }

   Vec3 place(double angle, double r) {
      return this.stage.world(GateD6Deck.CX + Math.cos(angle) * r, GateD6Deck.CY, GateD6Deck.CZ + Math.sin(angle) * r);
   }

   private Vec3 middle(int deck) {
      return this.gears[deck].position();
   }

   private void carry() {
      Vec3 great = this.middle(2), small = this.middle(0);
      for (LivingEntity one : this.stage.level.getEntitiesOfClass(LivingEntity.class, new AABB(great, great).inflate(21.0, 1.2, 21.0))) {
         this.carry(one, great, false);
      }
      for (LivingEntity one : this.stage.level.getEntitiesOfClass(LivingEntity.class, new AABB(small, small).inflate(7.0, 1.2, 7.0))) {
         this.carry(one, small, true);
      }
   }

   private void carry(LivingEntity one, Vec3 middle, boolean little) {
      if (one instanceof Player || one.isPassenger() || one.isNoGravity() || one instanceof Loose own && own.loose() || Math.abs(one.getY() - middle.y) > 0.7) {
         return;
      }
      double x = one.getX() - middle.x, z = one.getZ() - middle.z, r = Math.hypot(x, z);
      double by = little ? GateD6Deck.pull(r, this.turned[0]) : GateD6Deck.pull(r, this.turned[1], this.turned[2]);
      if (Math.abs(by) < 1.0E-6) {
         return;
      }
      Floor03Belts.shift(one, GateD6Deck.step(x, z, by));
      one.setYRot(one.getYRot() - (float)by);
      one.yBodyRot -= (float)by;
      one.yHeadRot -= (float)by;
   }

   // ---------------------------------------------------------------- what lands on a floor that turns

   /** Puts something drawn on the floor that rides with it: {@code state}'s lowest two bits are kept for the deck it is on. */
   FloorProp lay(String shape, double x, double y, double z, float yaw, int state, float size, int ticks) {
      int deck = this.deck(x, y, z);
      return this.stage.prop(shape, this.stage.x(x), this.stage.y(y), this.stage.z(z), yaw, state << 2 | deck + 1).size(size).passing(ticks);
   }

   /** A ring on the floor that turns with it; after so many ticks something lands there. The blow is a third wider than its number, as everywhere, and so is what is drawn. */
   void mark(DeepBoss by, double x, double y, double z, double radius, int ticks, float share, java.util.function.Consumer<Vec3> then) {
      this.lay("mark", x, y, z, 0, ticks, (float)(radius * DeepBoss.WIDER), ticks + 5);
      this.after(x, y, z, ticks, at -> {
         if (by.isAlive()) {
            Fx.ring(this.stage.level, at.x, at.y + 0.2, at.z, PINK);
            Fight.burst(by, at.x, at.y, at.z, radius * DeepBoss.WIDER, by.power(share), by.throwing());
            if (then != null) {
               then.accept(at);
            }
         }
      });
   }

   /** Does something in so many ticks where this place on the floor will be by then. */
   void after(double x, double y, double z, int ticks, java.util.function.Consumer<Vec3> then) {
      Mark m = new Mark();
      m.deck = this.deck(x, y, z);
      m.x = x;
      m.y = y;
      m.z = z;
      m.from = m.deck < 0 ? 0 : this.sum[m.deck];
      m.left = ticks;
      m.then = then;
      this.marks.add(m);
   }

   private void land() {
      for (Mark m : List.copyOf(this.marks)) {
         if (--m.left <= 0) {
            this.marks.remove(m);
            Vec3 at = new Vec3(m.x, m.y, m.z);
            if (m.deck >= 0) {
               Vec3 middle = this.middle(m.deck);
               at = at.add(GateD6Deck.step(m.x - middle.x, m.z - middle.z, this.sum[m.deck] - m.from));
            }
            m.then.accept(at);
         }
      }
   }

   // ---------------------------------------------------------------- rails

   /** Lights a rail for so many ticks from now. */
   void light(int rail, int ticks) {
      if (this.lit[rail] <= 0) {
         Vec3 at = this.middle(2);
         this.stage.level.playSound(null, at.x, at.y + 2.0, at.z, SoundEvents.NOTE_BLOCK_BELL.value(), net.minecraft.sounds.SoundSource.HOSTILE, 3.0F, 0.7F + rail * 0.12F);
      }
      this.lit[rail] = Math.max(this.lit[rail], ticks);
   }

   /** Its rider is done with a rail. It stays lit while three horses are still to come along it. */
   void dark(int rail) {
      for (Trio trio : this.trios) {
         if (GateD6Deck.rail(trio.ride) == rail && trio.age < GateD6Deck.GO + GateD6Deck.runs(trio.ride)) {
            return;
         }
      }
      this.lit[rail] = 0;
   }

   boolean lit(int rail) {
      return this.lit[rail] > 0;
   }

   /** A lit rail runs under this place, or within so much of it: its number, or -1. */
   int under(double x, double z, double wide) {
      double r = this.out(x, z);
      for (int i = 0; i < this.lit.length; i++) {
         if (this.lit[i] > 0 && Math.abs(GateD6Deck.RAILS[i] - r) < wide) {
            return i;
         }
      }
      return -1;
   }

   /** Three horses come down from the roof onto a rail and ride it, to pass this hunter on their way. */
   void aboard(GateLord by, int rail, boolean back, ServerPlayer prey) {
      double r = GateD6Deck.RAILS[rail], way = back ? -1.0 : 1.0;
      // they set off a third of the way round behind whom they are for
      double from = this.round(prey.getX(), prey.getZ()) - way * Math.max(1.6, 15.0 / r);
      Trio trio = new Trio();
      trio.by = by;
      trio.ride = GateD6Deck.ride(rail, back, from, false);
      int all = GateD6Deck.GO + (int)Math.ceil(GateD6Deck.runs(trio.ride)) + GateD6Deck.UP;
      trio.drawn = this.stage.prop("ride", GateD6Deck.CX, GateD6Deck.CY, GateD6Deck.CZ, 0, trio.ride).passing(all);
      this.trios.add(trio);
      this.light(rail, all - GateD6Deck.UP);
   }

   boolean trotting() {
      return !this.trios.isEmpty();
   }

   private void halt(Trio trio) {
      int rail = GateD6Deck.rail(trio.ride);
      trio.ride = GateD6Deck.ride(rail, GateD6Deck.back(trio.ride), GateD6Deck.at(trio.ride, 0, trio.age), true);
      trio.drawn.state(trio.ride);
      trio.drawn.passing(GateD6Deck.UP);
      this.lit[rail] = 0;
   }

   private void trot() {
      for (Iterator<Trio> it = this.trios.iterator(); it.hasNext();) {
         Trio trio = it.next();
         int t = ++trio.age;
         double runs = GateD6Deck.runs(trio.ride), r = GateD6Deck.RAILS[GateD6Deck.rail(trio.ride)];
         if (this.brake > 0 && !GateD6Deck.halted(trio.ride) && t < GateD6Deck.GO + runs) {
            // the brake: they stop where they are and go back up
            this.halt(trio);
            it.remove();
            continue;
         }
         if (!trio.by.isAlive() && t < GateD6Deck.GO + runs) {
            this.halt(trio);
            it.remove();
            continue;
         }
         if (t > GateD6Deck.GO + runs) {
            it.remove();
            continue;
         }
         if (t < GateD6Deck.GO) {
            continue;
         }
         double way = GateD6Deck.back(trio.ride) ? -1.0 : 1.0;
         for (int h = 0; h < 3; h++) {
            double a = GateD6Deck.at(trio.ride, h, t);
            Vec3 at = this.place(a, r);
            if (t % 5 == h) {
               this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.HORSE_GALLOP, net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, 0.7F);
            }
            for (ServerPlayer player : this.stage.hunters()) {
               if (Math.abs(this.out(player.getX(), player.getZ()) - r) < 1.2 && Math.abs(player.getY() - at.y) < 1.7 && at.distanceToSqr(player.position()) < 2.6
                  && trio.age - trio.hit.getOrDefault(player.getUUID(), -99) > 40) {
                  trio.hit.put(player.getUUID(), trio.age);
                  if (Fight.hurt(player, Fight.area(trio.by), trio.by.power(1.1F))) {
                     aside(player, at, a, way, this.out(player.getX(), player.getZ()) >= r, 4.0);
                  }
               }
            }
            if (!trio.rode && trio.by instanceof GateD6Ringmaster master && Math.abs(this.out(master.getX(), master.getZ()) - r) < 1.4 && at.distanceToSqr(master.position()) < 4.0) {
               trio.rode = master.riddenDown();
            }
         }
      }
   }

   /** Thrown on and off the rail, to the side they stood on. */
   static void aside(ServerPlayer player, Vec3 horse, double angle, double way, boolean outside, double blocks) {
      double side = outside ? 1.0 : -1.0;
      double x = Math.cos(angle) * side - Math.sin(angle) * way * 0.7, z = Math.sin(angle) * side + Math.cos(angle) * way * 0.7;
      Fight.throwBack(player, player.getX() - x, player.getZ() - z, blocks, 0.36);
   }

   // ---------------------------------------------------------------- the brake

   /** Pulled: the great decks stand for eight seconds. False if it is not ready. */
   boolean pull() {
      if (this.brakeAgain > 0 || this.stage.won) {
         return false;
      }
      this.brake = 40 + 160;
      this.brakeAgain = 40 * 20;
      return true;
   }

   /** The decks stand, or nearly. */
   boolean braked() {
      return this.brake > 0;
   }
}
