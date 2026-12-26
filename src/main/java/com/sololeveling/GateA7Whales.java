package com.sololeveling;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/**
 * The four whales of gate a7, on the server: what holds each, who draws her pin, what happens when she goes over a ship,
 * and how she comes back once. A whale is no creature: there is nothing here that could be struck.
 */
final class GateA7Whales {
   static final int HOLD = 3, OPENS = 90, KNEELS = 100;
   private static final int BLOWS = 3, BETWEEN = 45 * 20, SOON = 30 * 20;
   private static final Map<GateStage, GateA7Whales> ALL = new WeakHashMap<>();

   FloorProp hall, line;
   private final FloorProp[] body = new FloorProp[4], chain = new FloorProp[4], pin = new FloorProp[4];
   private final int[] spot = {0, 1, 2, 0}, blows = new int[4], struck = new int[4], does = new int[4], since = new int[4];
   final boolean[] free = new boolean[4];
   private final boolean[] helped = new boolean[4];
   private FloorProp brow;
   private int visitor = -1, next = -1;
   private boolean over;

   private GateA7Whales() {
   }

   static GateA7Whales of(GateStage stage) {
      return ALL.computeIfAbsent(stage, s -> new GateA7Whales());
   }

   static void forget(GateStage stage) {
      ALL.remove(stage);
   }

   /** x in the gate for an x of the first arrangement. */
   static double side(GateStage stage, double x) {
      return stage.arrangement == 1 ? -x : x;
   }

   void begin(GateStage stage) {
      this.hall = stage.prop("hall", 0, 0, 0, 0, stage.arrangement * 2000);
      boolean hold = stage.clear == GateRoll.Clear.HOLD;
      for (int w = 0; w < 4; w++) {
         if (w < 3) {
            this.spot[w] = hold ? HOLD + w : w;
         }
         this.body[w] = stage.prop(w == GateA7Paths.MOTHER ? "mother" : "kin", 0, 0, 0, 0, this.state(w, GateA7Paths.TIED));
         this.since[w] = -999;
         double[] from = GateA7Paths.windlass(w, this.spot[w]);
         this.chain[w] = stage.prop("chain", side(stage, from[0]), from[1], from[2], 0, w * 10 + this.spot[w]);
         if (w < 3) {
            this.pin(stage, w);
         }
      }
   }

   private int state(int whale, int does) {
      return whale * 100 + does * 10 + this.spot[whale];
   }

   private void does(GateStage stage, int whale, int what) {
      this.does[whale] = what;
      this.since[whale] = stage.age;
      this.body[whale].state(this.state(whale, what));
   }

   private int t(GateStage stage, int whale) {
      return stage.age - this.since[whale];
   }

   private static double clock(GateStage stage) {
      return stage.level.getGameTime() % GateA7Paths.ROUND;
   }

   /** Where a whale is now, in the gate's own numbers. */
   Vec3 where(GateStage stage, int whale) {
      double[] p = GateA7Paths.at(whale, this.does[whale], this.spot[whale], this.t(stage, whale), clock(stage));
      return stage.world(side(stage, p[0]), p[1], p[2]);
   }

   int freed() {
      return (int)java.util.stream.IntStream.range(0, 3).filter(w -> this.free[w]).count();
   }

   // ---------------------------------------------------------------- the pin

   private void pin(GateStage stage, int whale) {
      double[] at = GateA7Paths.pin(whale, this.spot[whale]);
      this.pin[whale] = stage.prop("pin", side(stage, at[0]), at[1], at[2], 0, 0, 1.3F, 2.3F, (prop, hunter) -> this.blow(stage, whale, hunter));
   }

   private void blow(GateStage stage, int whale, ServerPlayer hunter) {
      if (this.free[whale] || this.over || stage.age - this.struck[whale] < 6) {
         return;
      }
      this.struck[whale] = stage.age;
      int n = ++this.blows[whale];
      double[] at = GateA7Paths.pin(whale, this.spot[whale]);
      double x = side(stage, at[0]);
      this.pin[whale].state(n);
      stage.sound(SoundEvents.AMETHYST_BLOCK_HIT, x, at[1] + 1, at[2], 2.2F, n == 1 ? .8F : n == 2 ? 1 : 1.3F);
      stage.sound(SoundEvents.CHAIN_HIT, x, at[1] + 1, at[2], 1.4F, .7F + n * .15F);
      Vec3 w = stage.world(x, at[1] + 1.4 + n * .3, at[2]);
      stage.level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(GateA7Creature.GREEN).toVector3f(), 1.2F), w.x, w.y, w.z, 10 + 6 * n, .3, .4, .3, 0);
      if (n >= BLOWS) {
         this.runs(stage, whale);
      }
   }

   /** The chain runs out. */
   private void runs(GateStage stage, int whale) {
      this.free[whale] = true;
      double[] at = GateA7Paths.windlass(whale, this.spot[whale]);
      double x = side(stage, at[0]);
      this.pin[whale].passing(50);
      this.chain[whale].state(1000 + whale * 10 + this.spot[whale]);
      this.chain[whale].passing(90);
      stage.sound(SoundEvents.TRIDENT_RIPTIDE_3.value(), x, at[1], at[2], 2.4F, .6F);
      for (int k = 0; k < GateA7Paths.RUNS; k += 3) {
         int now = k;
         stage.after(1 + k, () -> {
            stage.sound(SoundEvents.CHAIN_FALL, x, at[1], at[2], 2, .7F + now * .02F);
            Vec3 w = stage.world(x, at[1], at[2]);
            stage.level.sendParticles(ParticleTypes.ELECTRIC_SPARK, w.x, w.y + .4, w.z, 8, .5, .3, .5, .3);
         });
      }
      if (whale == GateA7Paths.MOTHER) {
         this.does(stage, whale, GateA7Paths.FREE);
         if (this.line != null) {
            this.line.state(1000 + 90);
            this.line.passing(70);
         }
         if (stage.lord() instanceof GateA7Thole one) {
            one.dragged();
         }
         GateA7Song.call(stage, whale, this.where(stage, whale), 1);
         return;
      }
      this.does(stage, whale, GateA7Paths.OUT);
      GateA7Song.call(stage, whale, this.where(stage, whale), .9F);
      boolean here = this.spot[whale] >= HOLD;
      int slot = this.spot[whale];
      stage.after(GateA7Paths.WIND - 34, () -> this.breeze(stage, whale));
      stage.after(GateA7Paths.WIND, () -> this.wind(stage, whale, here ? -1 : slot));
   }

   // ---------------------------------------------------------------- she goes over

   private void breeze(GateStage stage, int whale) {
      Vec3 at = this.where(stage, whale);
      stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.PHANTOM_FLAP, net.minecraft.sounds.SoundSource.NEUTRAL, 3, .5F);
      GateA7Song.call(stage, whale, at, 1);
   }

   /** Whether a place is on the ship of a slot; -1 is the Longreach's main deck. */
   static boolean on(GateStage stage, int slot, double x, double z) {
      x = side(stage, x);
      if (slot < 0) {
         return GateA7Place.main(x, z);
      }
      int[] s = GateA7Place.SLOTS[slot];
      double dx = Math.abs(x - s[0]), dz = Math.abs(z - s[2]);
      return s[3] == 1 ? dx <= 23 && dz <= 9.5 : dx <= 9.5 && dz <= 21;
   }

   /** The wind of her tail comes down on a deck: the crew is thrown flat. Hunters feel it, and no more. */
   private void wind(GateStage stage, int whale, int slot) {
      if (this.over) {
         return;
      }
      double[] mid = slot < 0 ? new double[]{0, 0, 4} : new double[]{GateA7Place.SLOTS[slot][0], GateA7Place.SLOTS[slot][1], GateA7Place.SLOTS[slot][2]};
      double mx = side(stage, mid[0]);
      stage.sound(SoundEvents.WIND_CHARGE_BURST.value(), mx, mid[1] + 2, mid[2], 3.4F, .5F);
      stage.sound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), mx, mid[1] + 2, mid[2], 2.6F, .6F);
      for (int k = 0; k < 70; k++) {
         double a = k * 2.39996, r = 1.6 * Math.sqrt(k), x = mx + Math.cos(a) * r, z = mid[2] + Math.sin(a) * r;
         if (on(stage, slot, x, z)) {
            Vec3 w = stage.world(x, mid[1] + .3, z);
            stage.level.sendParticles(k % 3 == 0 ? ParticleTypes.GLOW : ParticleTypes.CLOUD, w.x, w.y, w.z, 0, Math.cos(a), .15, Math.sin(a), .5);
         }
      }
      for (GateA7Creature one : stage.level.getEntitiesOfClass(GateA7Creature.class, new net.minecraft.world.phys.AABB(stage.world(mx, mid[1], mid[2]), stage.world(mx, mid[1], mid[2])).inflate(30, 16, 30))) {
         if (one.isAlive() && !one.asleep() && on(stage, slot, stage.x(one.getX()), stage.z(one.getZ()))) {
            one.thrown(OPENS);
         }
      }
      if (stage.lord() instanceof GateA7Thole one && one.isAlive() && on(stage, slot, stage.x(one.getX()), stage.z(one.getZ()))) {
         one.kneel(KNEELS);
      }
   }

   // ---------------------------------------------------------------- she comes back, once

   private void visits(GateStage stage) {
      if (this.visitor >= 0) {
         int t = this.t(stage, this.visitor), what = this.does[this.visitor];
         if (what == GateA7Paths.COME) {
            if (t == GateA7Paths.COMES) {
               double[] at = GateA7Paths.brow(this.spot[this.visitor]);
               int whale = this.visitor;
               this.brow = stage.prop("brow", side(stage, at[0]), at[1], at[2], 0, 0, 2.6F, 2.6F, (prop, hunter) -> this.touch(stage, whale, hunter));
               stage.sound(SoundEvents.CONDUIT_ACTIVATE, side(stage, at[0]), 1, at[2], 2.4F, .7F);
            } else if (t > GateA7Paths.COMES && t % 60 == 10) {
               stage.sound(SoundEvents.PUFFER_FISH_BLOW_OUT, side(stage, GateA7Paths.brow(this.spot[this.visitor])[0]), 1, GateA7Paths.brow(this.spot[this.visitor])[2], 1.6F, .5F);
            }
            if (t > GateA7Paths.COMES + GateA7Paths.WAITS) {
               this.gone();
               this.does(stage, this.visitor, GateA7Paths.SINK);
               this.next = stage.age + SOON;
            }
         } else if (what == GateA7Paths.SINK && t > 52 || what == GateA7Paths.OVER && t > 112) {
            this.does(stage, this.visitor, GateA7Paths.ROAM);
            this.visitor = -1;
         }
         return;
      }
      if (!(stage.lord() instanceof GateA7Thole one) || !one.isAlive() || one.hunts()) {
         return;
      }
      if (this.next < 0) {
         this.next = stage.age + 60 * 20;
      }
      if (stage.age < this.next || stage.clear == GateRoll.Clear.HOLD && (!this.free[0] || !this.free[1])) {
         return;
      }
      for (int w = 0; w < 3; w++) {
         if (this.free[w] && !this.helped[w] && this.does[w] == GateA7Paths.ROAM) {
            this.visitor = w;
            this.spot[w] = stage.level.random.nextInt(3);
            this.does(stage, w, GateA7Paths.COME);
            GateA7Song.call(stage, w, stage.world(side(stage, -20), 2, 6), .8F);
            return;
         }
      }
   }

   private void gone() {
      if (this.brow != null) {
         this.brow.state(2);
         this.brow.passing(16);
         this.brow = null;
      }
   }

   private void touch(GateStage stage, int whale, ServerPlayer hunter) {
      if (this.over || this.visitor != whale || this.does[whale] != GateA7Paths.COME || this.helped[whale]) {
         return;
      }
      this.helped[whale] = true;
      this.gone();
      this.next = stage.age + BETWEEN;
      double[] at = GateA7Paths.brow(this.spot[whale]);
      stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, side(stage, at[0]), 1.4, at[2], 2.6F, .6F);
      GateA7Song.call(stage, whale, stage.world(side(stage, at[0]), 2, at[2]), 1);
      this.does(stage, whale, GateA7Paths.OVER);
      stage.after(GateA7Paths.WIND_AGAIN - 30, () -> this.breeze(stage, whale));
      stage.after(GateA7Paths.WIND_AGAIN, () -> this.wind(stage, whale, -1));
   }

   // ---------------------------------------------------------------- the Mother

   /** He has come, and her chain goes from his belt. */
   void fast(GateStage stage) {
      if (this.line == null && !this.free[GateA7Paths.MOTHER]) {
         this.line = stage.prop("chain", side(stage, 11), 2, 0, 0, 90);
      }
   }

   void turned(GateStage stage, int phase) {
      if (this.free[GateA7Paths.MOTHER]) {
         return;
      }
      this.does(stage, GateA7Paths.MOTHER, phase == 2 ? GateA7Paths.HAULED : GateA7Paths.SINGS);
      if (phase == 3 && this.pin[GateA7Paths.MOTHER] == null) {
         stage.after(60, () -> {
            if (!this.over && !this.free[GateA7Paths.MOTHER]) {
               this.pin(stage, GateA7Paths.MOTHER);
               stage.sound(SoundEvents.CONDUIT_ACTIVATE, side(stage, 9), 1, 0, 3, .6F);
            }
         });
      }
   }

   // ---------------------------------------------------------------- every tick, and the end

   void tick(GateStage stage) {
      if (this.hall == null) {
         return;
      }
      if (this.over) {
         return;
      }
      for (int w = 0; w < 3; w++) {
         if (this.does[w] == GateA7Paths.OUT && this.t(stage, w) > GateA7Paths.WIND + 235) {
            this.does(stage, w, GateA7Paths.ROAM);
         }
      }
      this.visits(stage);
      GateA7Song.tick(stage, this);
      if (stage.age % 40 == 7) {
         // breath, now and then, from the blowhole of whoever is near
         int w = stage.level.random.nextInt(4);
         double[] lie = GateA7Paths.at(w, this.does[w], this.spot[w], this.t(stage, w), clock(stage)), p = GateA7Paths.point(w, lie, 0, 7.6, 30);
         Vec3 at = stage.world(side(stage, p[0]), p[1], p[2]);
         for (ServerPlayer hunter : stage.watchers()) {
            if (hunter.distanceToSqr(at) < 70 * 70) {
               stage.level.sendParticles(hunter, ParticleTypes.CLOUD, true, at.x, at.y + .6, at.z, 14, .3, .9, .3, .03);
            }
         }
      }
   }

   /** Everything that still holds one springs open by itself, and they gather. */
   void end(GateStage stage) {
      if (this.over) {
         return;
      }
      this.over = true;
      this.gone();
      List<Integer> held = new java.util.ArrayList<>();
      for (int w = 0; w < 4; w++) {
         if (!this.free[w]) {
            held.add(w);
         }
      }
      for (int k = 0; k < held.size(); k++) {
         int w = held.get(k);
         this.chain[w].state(1000 + w * 10 + this.spot[w]);
         this.chain[w].passing(80);
         if (this.pin[w] != null) {
            this.pin[w].state(3);
            this.pin[w].passing(60);
         }
         stage.after(1 + k * 7, () -> stage.sound(SoundEvents.AMETHYST_BLOCK_HIT, 0, 3, 0, 3, .8F + .17F * w));
      }
      if (this.line != null) {
         this.line.state(1090);
         this.line.passing(60);
      }
      for (int w = 0; w < 4; w++) {
         if (w == GateA7Paths.MOTHER) {
            this.spot[w] = this.free[w] ? 0 : 1;
         }
         this.free[w] = true;
         this.does(stage, w, GateA7Paths.END);
      }
   }

   /** For the ending's sounds. */
   Vec3 place(GateStage stage, int whale) {
      return this.where(stage, whale);
   }

   static boolean near(GateStage stage, Mob mob) {
      return on(stage, -1, stage.x(mob.getX()), stage.z(mob.getZ()));
   }
}
