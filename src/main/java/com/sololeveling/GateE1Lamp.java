package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** The great lamp and the storm lamps of one fight in The Last Lamp: where the light is now, asked by everything that can only be hurt in it. */
final class GateE1Lamp {
   private static final Map<FloorStage, GateE1Lamp> ALL = new WeakHashMap<>();
   /** Ticks a storm lamp burns, and then must cool. */
   static final int BURNS = 280, COOLS = 320;
   /** What a storm lamp's shape is told. */
   static final int DARK = 0, BURNING = 1, COOLING = 2;

   private static final class Storm {
      FloorProp prop;
      double x, y, z;
      int left;
   }

   /** A patch of light that goes by itself: burning oil. */
   private static final class Patch {
      double x, y, z;
      int left;
   }

   final GateStage stage;
   private final List<Storm> storms = new ArrayList<>();
   private final List<Patch> patches = new ArrayList<>();
   private FloorProp beam;
   /** Degrees a tick, and which way round. */
   private double speed = 0.75;
   private int way;
   private int rest;

   private GateE1Lamp(GateStage stage) {
      this.stage = stage;
      this.way = stage.arrangement == 0 ? -1 : 1;
   }

   static GateE1Lamp of(FloorStage stage) {
      return ALL.get(stage);
   }

   static void forget(FloorStage stage) {
      ALL.remove(stage);
   }

   static GateE1Lamp light(GateStage stage) {
      GateE1Lamp lamp = new GateE1Lamp(stage);
      ALL.put(stage, lamp);
      lamp.beam = stage.prop("beam", 0, 10, 0, 0, GateE1Light.pack(30, lamp.way * lamp.speed, GateE1Light.HALF, true, GateE1Light.TURN));
      for (double[] at : GateE1Light.lamps(stage.arrangement)) {
         Storm storm = new Storm();
         storm.x = at[0];
         storm.y = at[1];
         storm.z = at[2];
         storm.prop = stage.prop("storm", at[0], at[1], at[2], 0, DARK, 1.3F, 3.2F, (prop, hunter) -> lamp.kindle(storm));
         lamp.storms.add(storm);
      }
      return lamp;
   }

   // ---------------------------------------------------------------- who stands in the light

   boolean lit(Entity one) {
      double x = this.stage.x(one.getX()), y = this.stage.y(one.getY()), z = this.stage.z(one.getZ()), body = one.getBbWidth() * 0.5;
      if (GateE1Light.lit(this.beam.state(), this.beam.since(0.0F), x, z, body)) {
         return true;
      }
      for (Storm storm : this.storms) {
         if (storm.prop.state() == BURNING && Math.abs(y - storm.y) < 3.0 && GateE1Light.ringed(storm.x, storm.z, GateE1Light.STORM, x, z, body)) {
            return true;
         }
      }
      for (Patch patch : this.patches) {
         if (Math.abs(y - patch.y) < 3.0 && GateE1Light.ringed(patch.x, patch.z, GateE1Light.OIL + 1.0, x, z, body)) {
            return true;
         }
      }
      return false;
   }

   /** Whether this place would be in the light. */
   boolean litAt(double x, double z) {
      return GateE1Light.lit(this.beam.state(), this.beam.since(0.0F), x, z, 0.0) || this.storms.stream().anyMatch(s -> s.prop.state() == BURNING && GateE1Light.ringed(s.x, s.z, GateE1Light.STORM, x, z, 0.0));
   }

   // ---------------------------------------------------------------- the storm lamps

   private void kindle(Storm storm) {
      if (this.stage.won) {
         return;
      }
      if (storm.prop.state() != DARK) {
         this.stage.sound(SoundEvents.CHAIN_HIT, storm.x, storm.y + 2, storm.z, 0.6F, 0.7F);
         return;
      }
      storm.prop.state(BURNING);
      storm.left = BURNS;
      this.stage.sound(SoundEvents.FLINTANDSTEEL_USE, storm.x, storm.y + 2, storm.z, 1.0F, 0.8F);
      this.stage.sound(SoundEvents.FIRECHARGE_USE, storm.x, storm.y + 2, storm.z, 0.6F, 1.4F);
   }

   private void dark(Storm storm) {
      storm.prop.state(COOLING);
      storm.left = COOLS;
      Vec3 at = this.stage.world(storm.x, storm.y + 2.6, storm.z);
      this.stage.level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 8, 0.15, 0.2, 0.15, 0.01);
      this.stage.sound(SoundEvents.FIRE_EXTINGUISH, storm.x, storm.y + 2, storm.z, 0.7F, 1.2F);
   }

   /** Puts out what burns within this reach of a place. */
   void snuff(double x, double z, double reach) {
      for (Storm storm : this.storms) {
         if (storm.prop.state() == BURNING && Math.hypot(storm.x - x, storm.z - z) <= reach) {
            this.dark(storm);
         }
      }
   }

   /** Oil burns here: it gives light as well. */
   void oil(double x, double y, double z, int ticks) {
      Patch patch = new Patch();
      patch.x = x;
      patch.y = y;
      patch.z = z;
      patch.left = ticks;
      this.patches.add(patch);
      this.stage.prop("oil", x, y, z, 0, ticks).passing(ticks);
   }

   // ---------------------------------------------------------------- the great lamp

   private double angle() {
      return GateE1Light.angle(this.beam.state(), this.beam.since(0.0F));
   }

   private void turn(double from) {
      this.beam.state(GateE1Light.pack(from, this.way * this.speed, GateE1Light.HALF, true, GateE1Light.TURN));
   }

   /** So fast from now on; {@code back} turns it the other way. */
   void faster(double speed, boolean back) {
      double at = this.angle();
      this.speed = speed;
      this.way = back ? -this.way : this.way;
      if (GateE1Light.mode(this.beam.state()) == GateE1Light.TURN && this.rest <= 0) {
         this.turn(at);
      }
   }

   /** The nearer arm grows thin and swings to where the Burning Glass will begin, in so many ticks. */
   void thin(double start, int ticks) {
      this.rest = 0;
      double at = this.angle(), one = GateE1Light.wrap(start - at), two = GateE1Light.wrap(start - at - 180.0);
      double go = Math.abs(one) <= Math.abs(two) ? one : two;
      this.beam.state(GateE1Light.pack(start - go, go / ticks, 5, false, GateE1Light.WARN));
   }

   void burn(double start, double way, int ticks) {
      this.beam.state(GateE1Light.pack(start, way * GateE1Light.GLASS * 2.0 / ticks, 6, false, GateE1Light.BURN));
   }

   /** Whether the burning arm stands on this hunter. */
   boolean burns(ServerPlayer hunter) {
      double x = this.stage.x(hunter.getX()), z = this.stage.z(hunter.getZ());
      return GateE1Light.mode(this.beam.state()) == GateE1Light.BURN && Math.hypot(x, z) < 27.0 && GateE1Light.lit(this.beam.state(), this.beam.since(0.0F), x, z, 0.3);
   }

   /** The chain is still drawn, whoever holds it. */
   boolean drawn() {
      int mode = GateE1Light.mode(this.beam.state());
      return mode == GateE1Light.WARN || mode == GateE1Light.BURN;
   }

   /** Opens wide on this place and stands still so long; then it turns again. */
   void rest(double x, double z, int ticks) {
      this.beam.state(GateE1Light.pack(Math.toDegrees(Math.atan2(x, z)), 0.0, GateE1Light.HALF, true, GateE1Light.TURN));
      this.rest = ticks;
   }

   /** The keeper is down: it runs on until one arm points east, where the sun will rise. */
   void stop() {
      this.rest = 0;
      double at = this.angle(), go = Math.floorMod((int)Math.round(this.way * (90.0 - at)), 180);
      if (go < 12) {
         go += 180;
      }
      // the arm that will get there is the first one
      double from = 90.0 - this.way * go;
      this.beam.state(GateE1Light.pack(from, this.way * go * 2.0 / GateE1Light.STOPS, GateE1Light.HALF, true, GateE1Light.LAST));
   }

   void goOut() {
      this.beam.state(GateE1Light.pack(90, 0, GateE1Light.HALF, false, GateE1Light.GOING));
   }

   void out() {
      this.beam.state(GateE1Light.pack(90, 0, 0, false, GateE1Light.OUT));
   }

   /** One storm lamp goes out for good. */
   void last(int i) {
      Storm storm = this.storms.get(i);
      if (storm.prop.state() == BURNING) {
         this.dark(storm);
      }
      storm.prop.state(DARK);
      storm.left = 0;
   }

   int storms() {
      return this.storms.size();
   }

   FloorProp beam() {
      return this.beam;
   }

   void tick() {
      if (this.stage.won) {
         return;
      }
      for (Storm storm : this.storms) {
         if (storm.left > 0 && --storm.left == 0) {
            if (storm.prop.state() == BURNING) {
               this.dark(storm);
            } else {
               storm.prop.state(DARK);
               this.stage.sound(SoundEvents.LANTERN_PLACE, storm.x, storm.y + 2, storm.z, 0.7F, 1.3F);
            }
         }
      }
      this.patches.removeIf(p -> --p.left <= 0);
      if (this.rest > 0 && --this.rest == 0) {
         this.turn(this.angle());
      }
      int mode = GateE1Light.mode(this.beam.state());
      // the wheels under it: the faster it turns the faster they are heard
      if (this.stage.age % (this.speed > 1.0 ? 14 : 22) == 0 && mode == GateE1Light.TURN && this.rest <= 0) {
         this.stage.sound(SoundEvents.GRINDSTONE_USE, 0, 11, 0, 0.35F, 0.5F);
      }
   }
}
