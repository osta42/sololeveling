package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** One fight in the Instrument Works, on the server: the beat, the presses, who wakes when, and the fifth arm. */
final class Floor03Works {
   /** What each group stands near: a hunter this close wakes it. */
   private static final double NEAR = 14.0;

   final FloorStage stage;
   private FloorProp hall;
   private double before, now;
   /** Who was under a press at the blow, and is asked again two ticks later. */
   private final Set<Integer> under = new HashSet<>();
   private int again = -1, againBelt;
   private final List<Hot> hot = new ArrayList<>();
   private final java.util.Map<UUID, Integer> thrown = new java.util.HashMap<>();
   private int quiet;
   // the arm that is alive just now
   private FloorProp grip;
   private int did, struck;
   private UUID held;
   /** The moment: -1 not yet, else ticks since it began; {@link #TOLD} once it is over. */
   private int moment = -1;
   private static final int TOLD = 10_000;
   private int limp;

   /** A rivet still glowing on the floor, or on a belt. */
   private static final class Hot {
      double x, y, z;
      int left;
      LivingEntity from;
      FloorProp drawn;
   }

   Floor03Works(FloorStage stage) {
      this.stage = stage;
   }

   private Floor03Mob mob(int group, net.minecraft.world.entity.EntityType<? extends Floor03Mob> type, double x, double z, float yaw) {
      Floor03Mob mob = this.stage.add(group, type, x, 0.0, z, yaw);
      if (mob != null) {
         mob.post(x, z, yaw);
      }
      return mob;
   }

   void begin() {
      this.hall = this.stage.prop("hall", 0, 0, 0, 0.0F, Floor03Belts.state(16, Floor03Belts.RUN));
      this.now = this.before = 16.0;
      var hand = Floor03.journeyman.get();
      var legs = Floor03.caliper.get();
      var press = Floor03.press.get();
      // they work at their benches, their backs to whoever comes
      this.mob(1, hand, -12, 28.7, 180.0F);
      this.mob(1, hand, -20, 28.7, 180.0F);
      this.mob(2, legs, 8, 11.5, 20.0F);
      this.mob(2, legs, 12, 9.5, -30.0F);
      this.mob(2, legs, 15, 12.0, 70.0F);
      this.mob(3, press, -33, 9, -90.0F);
      this.mob(3, hand, -38, 12.3, 0.0F);
      this.mob(4, legs, 2, -11, 40.0F);
      this.mob(4, legs, 14, -12, -20.0F);
      this.mob(4, hand, 8, -7.7, 0.0F);
      this.mob(5, press, 0, -32, 0.0F);
      this.mob(5, hand, -14, -35.3, 180.0F);
      this.mob(5, hand, 14, -35.3, 180.0F);
      this.mob(5, legs, 7, -31, 30.0F);
      if (this.stage.everyone().size() >= 3) {
         this.mob(4, legs, 20, -10, 60.0F);
         this.mob(4, hand, 38, -7.7, 0.0F);
         this.mob(5, legs, -7, -31, -30.0F);
         this.mob(5, hand, 20, -33, 0.0F);
      }
   }

   // ---------------------------------------------------------------- the clock

   int mode() {
      return Floor03Belts.mode(this.hall.state());
   }

   boolean running() {
      return this.mode() == Floor03Belts.RUN;
   }

   /** The clock's reading, for creatures that fall in with the beat. */
   double clock() {
      return this.now;
   }

   private void turn(int mode) {
      this.hall.state(Floor03Belts.state(this.now, mode));
      // half a tick back, so that a whistle due just where it stood is still heard
      this.now = Math.round(this.now) - (mode == Floor03Belts.HALT ? 0.0 : 0.5);
   }

   /** Won: everything runs down. */
   void stop() {
      this.turn(Floor03Belts.OVER);
      this.drop();
      this.hot.clear();
      this.stage.sound(SoundEvents.FIRE_EXTINGUISH, 0, 8, 0, 4.0F, 0.5F);
      this.stage.after(30, () -> this.stage.sound(SoundEvents.PISTON_CONTRACT, 0, 20, 0, 4.0F, 0.5F));
      // the great dummy lets its arms down
      this.stage.after(50, () -> this.stage.sound(SoundEvents.CHAIN_STEP, 0, 16, Floor03.FORM_Z, 5.0F, 0.4F));
      this.stage.after(80, () -> this.stage.sound(SoundEvents.BELL_RESONATE, 0, 16, Floor03.FORM_Z, 4.0F, 0.5F));
      this.stage.after(170, () -> this.stage.sound(SoundEvents.HEAVY_CORE_PLACE, 0, 12, Floor03.FORM_Z, 5.0F, 0.5F));
   }

   void tick() {
      if (this.hall == null || this.hall.isRemoved()) {
         return;
      }
      this.before = this.now;
      this.now = Floor03Belts.clock(this.hall.state(), this.hall.since(0.0F));
      if (this.now < this.before) {
         this.before = this.now;
      }
      for (int b = 0; b < 3; b++) {
         if (this.running()) {
            this.beat(b);
         }
      }
      if (this.again > 0 && --this.again == 0) {
         this.crush();
      }
      this.glow();
      if (this.stage.won) {
         return;
      }
      this.waking();
      this.arms();
   }

   /** Whether belt b's beat passed this place in it since the last tick. */
   private boolean passed(int belt, int at) {
      double from = this.before - belt * Floor03Belts.APART - at, to = this.now - belt * Floor03Belts.APART - at;
      return Math.floor(from / Floor03Belts.BEAT) != Math.floor(to / Floor03Belts.BEAT);
   }

   private void beat(int b) {
      int z = Floor03Belts.Z[b];
      int[] presses = Floor03Belts.PRESSES[b];
      double phase = Floor03Belts.phase(b, this.now);
      if (this.passed(b, Floor03Belts.WARNS)) {
         for (int x : presses) {
            this.stage.sound(SoundEvents.FIRE_EXTINGUISH, x, 6, z, 1.1F, 1.7F - b * 0.15F);
         }
         this.steam(b);
      }
      if (this.passed(b, Floor03Belts.STANDS)) {
         this.stage.sound(SoundEvents.CHAIN_PLACE, 0, 1, z, 2.0F, 0.6F);
      }
      if (phase >= Floor03Belts.WARNS && this.stage.age % 5 == 0) {
         for (int x : presses) {
            this.edge(x, z);
         }
      }
      if (this.passed(b, 0)) {
         for (int x : presses) {
            this.stage.sound(SoundEvents.ANVIL_LAND, x, 1, z, 2.4F, 0.60F - b * 0.08F);
            this.stage.sound(SoundEvents.PISTON_EXTEND, x, 1, z, 2.6F, 0.5F);
            this.sparks(x, z);
         }
         if (presses.length > 0) {
            this.under.clear();
            for (LivingEntity one : this.walkers()) {
               if (this.under(b, one)) {
                  this.under.add(one.getId());
               }
            }
            this.again = 2;
            this.againBelt = b;
         } else {
            this.stage.sound(SoundEvents.HEAVY_CORE_PLACE, 0, 2, z, 2.6F, 0.6F);
         }
         // whoever still sleeps strikes with it
         for (int g = 1; g <= 5; g++) {
            for (FloorMob mob : this.stage.group(g)) {
               if (mob instanceof Floor03Mob.Journeyman && mob.asleep() && ((Floor03Mob)mob).belt() == b) {
                  this.stage.level.playSound(null, mob.blockPosition(), SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 0.35F, 1.5F);
                  Vec3 at = mob.ahead(1.6);
                  this.stage.level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y + 1.3, at.z, 4, 0.1, 0.05, 0.1, 0.1);
               }
            }
         }
      }
   }

   private List<LivingEntity> walkers() {
      List<LivingEntity> all = new ArrayList<>(this.stage.hunters());
      for (int g = 0; g <= 5; g++) {
         for (FloorMob mob : this.stage.group(g)) {
            if (!mob.asleep()) {
               all.add(mob);
            }
         }
      }
      return all;
   }

   private boolean under(int belt, LivingEntity one) {
      double y = this.stage.y(one.getY());
      return y > -0.5 && y < 5.5 && Floor03Belts.press(belt, this.stage.x(one.getX()), this.stage.z(one.getZ()), Math.min(0.25, one.getBbWidth() * 0.3)) != 999;
   }

   /** Two ticks after the blow: whoever was under it then and still is. A hunter leaving in time is never caught by delay. */
   private void crush() {
      for (LivingEntity one : this.walkers()) {
         if (!this.under.contains(one.getId()) || !this.under(this.againBelt, one)) {
            continue;
         }
         if (one instanceof ServerPlayer hunter) {
            // a quarter of their health, whatever they wear: it never kills a healthy hunter
            this.stage.hurt(hunter, 0.25F);
         } else if (one instanceof Floor03Mob mob) {
            mob.pressed();
         }
         this.stage.level.sendParticles(ParticleTypes.CRIT, one.getX(), one.getY() + 0.8, one.getZ(), 14, 0.4, 0.3, 0.4, 0.4);
      }
      this.under.clear();
   }

   private void sparks(double x, double z) {
      Vec3 at = this.stage.world(x, 0.35, z);
      for (ServerPlayer player : this.stage.everyone()) {
         if (player.distanceToSqr(at) < 44.0 * 44.0) {
            this.stage.level.sendParticles(player, ParticleTypes.LAVA, true, at.x, at.y, at.z, 6, 1.6, 0.05, 1.6, 0.0);
            this.stage.level.sendParticles(player, ParticleTypes.ELECTRIC_SPARK, true, at.x, at.y, at.z, 10, 1.9, 0.1, 1.9, 0.5);
            this.stage.level.sendParticles(player, ParticleTypes.CLOUD, true, at.x, at.y, at.z, 6, 2.0, 0.05, 2.0, 0.06);
         }
      }
   }

   /** Steam from the housings, and from the presses' crowns: the whistle can be seen. */
   private void steam(int b) {
      for (int x : Floor03Belts.PRESSES[b]) {
         Vec3 at = this.stage.world(x, 9.3, Floor03Belts.Z[b]);
         for (int side = -1; side <= 1; side += 2) {
            this.stage.level.sendParticles(ParticleTypes.CLOUD, at.x + side * 3.4, at.y, at.z, 6, 0.1, 0.1, 1.4, 0.03);
         }
      }
   }

   /** The square a head comes down on, in orange. */
   private void edge(double x, double z) {
      DustParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(0xFF7A2C).toVector3f(), 1.5F);
      for (ServerPlayer player : this.stage.everyone()) {
         Vec3 at = this.stage.world(x, 0.2, z);
         if (player.distanceToSqr(at) > 30.0 * 30.0) {
            continue;
         }
         for (double d = -2.5; d <= 2.5; d += 1.0) {
            for (int side = -1; side <= 1; side += 2) {
               this.stage.level.sendParticles(player, dust, true, at.x + d, at.y, at.z + side * 2.5, 1, 0, 0, 0, 0);
               this.stage.level.sendParticles(player, dust, true, at.x + side * 2.5, at.y, at.z + d, 1, 0, 0, 0, 0);
            }
         }
      }
   }

   /** The step a creature on a belt is carried this tick. */
   void carry(Floor03Mob mob) {
      double x = this.stage.x(mob.getX()), y = this.stage.y(mob.getY()), z = this.stage.z(mob.getZ());
      int belt = mob.onGround() ? Floor03Belts.belt(x, y, z) : -1;
      if (belt >= 0) {
         Floor03Belts.shift(mob, new Vec3(Floor03Belts.step(belt, x, z, this.before, this.now, this.running()), 0.0, 0.0));
      }
   }

   // ---------------------------------------------------------------- rivets

   /** Whether another rivet may be thrown at this hunter now. */
   boolean mayThrow(ServerPlayer at) {
      return this.stage.age - this.thrown.getOrDefault(at.getUUID(), -100) > 44;
   }

   /** Something is on its way to this hunter: the next waits. */
   void threw(ServerPlayer at) {
      this.thrown.put(at.getUUID(), this.stage.age);
   }

   /** Steel that has just come down here, glowing where it lies. */
   FloorProp lies(Vec3 at) {
      return this.stage.prop("rivet", this.stage.x(at.x), this.stage.y(at.y), this.stage.z(at.z), 0.0F, 1).size(1.5F).passing(64);
   }

   /** A rivet in the air, landing after so many ticks: drawn from its thrower to its place. */
   FloorProp rivet(Vec3 from, Vec3 to, int ticks, ServerPlayer at) {
      this.thrown.put(at.getUUID(), this.stage.age);
      double dx = from.x - to.x, dz = from.z - to.z, far = Math.hypot(dx, dz);
      float yaw = (float)Math.toDegrees(Math.atan2(-dx, dz));
      return this.stage.prop("rivet", this.stage.x(to.x), this.stage.y(to.y), this.stage.z(to.z), yaw, (int)Math.round(far * 4.0) << 8 | ticks).passing(ticks + 64);
   }

   void landed(LivingEntity from, Vec3 at, FloorProp drawn) {
      Hot spot = new Hot();
      spot.x = this.stage.x(at.x);
      spot.y = this.stage.y(at.y);
      spot.z = this.stage.z(at.z);
      spot.left = 60;
      spot.from = from;
      spot.drawn = drawn;
      this.hot.add(spot);
      // other hands are no safer from it
      for (int g = 0; g <= 5; g++) {
         for (FloorMob mob : this.stage.group(g)) {
            if (mob != from && !mob.asleep() && mob.distanceToSqr(at) < 2.1 * 2.1) {
               this.stage.hurt(mob, 0.05F);
            }
         }
      }
   }

   private void glow() {
      for (Iterator<Hot> it = this.hot.iterator(); it.hasNext();) {
         Hot spot = it.next();
         if (--spot.left <= 0) {
            it.remove();
            continue;
         }
         int belt = Floor03Belts.belt(spot.x, spot.y, spot.z);
         if (belt >= 0) {
            spot.x += (Floor03Belts.gone(belt, this.now) - Floor03Belts.gone(belt, this.before)) * Floor03Belts.WAY[belt];
         }
         Vec3 at = this.stage.world(spot.x, spot.y, spot.z);
         if (belt >= 0 && spot.drawn != null && !spot.drawn.isRemoved()) {
            spot.drawn.setPos(at.x, at.y, at.z);
         }
         if (spot.left % 5 == 0) {
            this.stage.level.sendParticles(ParticleTypes.FLAME, at.x, at.y + 0.15, at.z, 4, 0.5, 0.05, 0.5, 0.01);
            this.stage.level.sendParticles(ParticleTypes.SMOKE, at.x, at.y + 0.3, at.z, 2, 0.4, 0.1, 0.4, 0.01);
         }
         if (spot.left % 12 == 0 && spot.from instanceof Floor03Mob mob) {
            for (ServerPlayer hunter : this.stage.hunters()) {
               if (hunter.distanceToSqr(at.x, hunter.getY(), at.z) < 1.2 * 1.2 && Math.abs(hunter.getY() - at.y) < 1.3) {
                  mob.scorch(hunter);
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- who wakes when

   private int awake() {
      int n = 0;
      for (int g = 0; g <= 5; g++) {
         for (FloorMob mob : this.stage.group(g)) {
            n += mob.asleep() ? 0 : 1;
         }
      }
      return n;
   }

   private void waking() {
      int awake = this.awake();
      this.quiet = awake > 0 ? 0 : this.quiet + 1;
      if (this.stage.age % 5 != 0) {
         return;
      }
      int most = Math.max(6, 3 + this.stage.hunters().size() * 3), nearest = 0;
      double least = 1.0E9;
      for (int g = 1; g <= 5; g++) {
         List<FloorMob> all = this.stage.group(g);
         if (all.isEmpty() || !all.getFirst().asleep()) {
            continue;
         }
         double near = 1.0E9;
         for (FloorMob mob : all) {
            for (ServerPlayer hunter : this.stage.hunters()) {
               near = Math.min(near, hunter.position().multiply(1, 0.6, 1).distanceTo(mob.position().multiply(1, 0.6, 1)));
            }
         }
         if (near < least) {
            least = near;
            nearest = g;
         }
         // the last group waits for the arm, unless someone is already among them
         double reach = g == 5 && this.moment < TOLD ? 9.0 : NEAR;
         if (near < reach && awake + all.size() <= most) {
            this.stage.wake(g);
            awake += all.size();
            this.quiet = 0;
         }
      }
      // nobody hides from a hunter, and no hunter from them
      if (nearest != 0 && (this.quiet > 20 * 45 || awake == 0 && this.stage.standing() <= 2)) {
         this.stage.wake(nearest);
         this.quiet = 0;
      }
   }

   // ---------------------------------------------------------------- the arms on the third belt

   private boolean dodging(UUID who) {
      return Skills.IFRAMES.getOrDefault(who, 0L) > this.stage.level.getGameTime();
   }

   static boolean guarding(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      long at = player.level().getGameTime();
      return data.time("parry.until") >= at && data.time("parry.until") - at <= Combat.PARRY_WINDOW;
   }

   private double off(LivingEntity one) {
      double y = this.stage.y(one.getY()), x = this.stage.x(one.getX());
      return y > -0.6 && y < 3.0 && x > -46 && x < 42 ? Math.max(0.0, Math.abs(this.stage.z(one.getZ()) - Floor03Belts.Z[2]) - Floor03Belts.HALF) : 99.0;
   }

   /** The shoulder an arm on a carriage would have at the next blow, nearest to here. */
   private int carriage(double x) {
      return Math.clamp((int)Math.round(x / 8.0) * 8, -40, 32);
   }

   private void act(int state, int who) {
      if (this.grip != null && !this.grip.isRemoved()) {
         this.grip.state(state | who << 3);
         this.did = 0;
      }
   }

   private void drop() {
      if (this.grip != null) {
         this.grip.discard();
         this.grip = null;
      }
      this.held = null;
   }

   private void rises(int x) {
      this.drop();
      this.struck = 0;
      // it can be struck: three blows and it lets go
      this.grip = this.stage.prop("grip", x, 0.65, Floor03Belts.Z[2], 0.0F, Floor03Belts.STIR, 1.6F, 1.6F, (arm, hunter) -> {
         this.struck++;
         Fx.shards(this.stage.level, arm.getX(), arm.getY() + 1.0, arm.getZ(), 10, 0.3, 0.3, 0xE0B060);
         this.stage.level.playSound(null, arm.blockPosition(), SoundEvents.IRON_GOLEM_HURT, net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, 1.5F);
      });
      this.did = 0;
   }

   private void arms() {
      if (this.moment == TOLD) {
         this.snatches();
         return;
      }
      if (this.moment < 0) {
         // everything must stand, and it does so right after a blow, before the next whistle
         boolean between = this.running() && Math.floorMod((long)Math.floor(this.now), (long)Floor03Belts.APART) == 0;
         if (between && this.stage.age > 40) {
            for (ServerPlayer one : this.stage.everyone()) {
               if (!one.isSpectator() && this.off(one) <= 4.0) {
                  this.moment = 0;
                  // where the carriages stand now, not where they stand at a blow
                  double shift = Floor03Belts.load(2, this.now + 4.0);
                  double x = this.stage.x(one.getX()) - shift;
                  this.turn(Floor03Belts.HALT);
                  this.stage.memory.put("shift", (int)Math.round(shift * 1000.0));
                  this.stage.memory.put("arm", Math.min(this.carriage(x), shift > 3.0 ? 24 : 32));
                  this.stage.sound(SoundEvents.PISTON_CONTRACT, 0, 6, 0, 4.0F, 0.5F);
                  break;
               }
            }
         }
         return;
      }
      this.moment++;
      this.did++;
      double x = this.stage.memory.get("arm") + this.stage.memory.get("shift") / 1000.0, z = Floor03Belts.Z[2];
      switch (this.moment) {
         case 12 -> {
            this.rises(0);
            Vec3 at = this.stage.world(x, 0.65, z);
            this.grip.setPos(at.x, at.y, at.z);
            this.stage.sound(SoundEvents.TRIPWIRE_CLICK_ON, x, 1, z, 1.6F, 0.6F);
         }
         case 18, 24, 30 -> this.stage.sound(SoundEvents.CHAIN_STEP, x, 1, z, 1.6F, 0.5F + this.moment * 0.01F);
         case 40 -> this.take(4.2, 0.10F);
         case 80 -> this.stage.sound(SoundEvents.CHAIN_STEP, x, 1, z, 2.0F, 0.5F);
         case 70 -> {
            if ((this.grip.state() & 7) == Floor03Belts.GRAB) {
               this.held = null;
               this.act(Floor03Belts.LETGO, 0);
            }
            this.stage.sound(SoundEvents.HEAVY_CORE_PLACE, x, 1, z, 1.2F, 1.2F);
         }
         case 100 -> {
            // up on its elbow, and north
            this.act(Floor03Belts.POINT, 0);
            this.stage.sound(SoundEvents.GRINDSTONE_USE, 0, 14, Floor03.FORM_Z, 3.0F, 0.5F);
            this.stage.sound(SoundEvents.CHAIN_PLACE, x, 1, z, 1.6F, 0.5F);
         }
         case 112 -> {
            this.stage.sound(SoundEvents.BELL_RESONATE, 0, 16, Floor03.FORM_Z, 6.0F, 0.4F);
            for (int i = -3; i <= 3; i++) {
               Vec3 at = this.stage.world(i * 5.0, 30.0, Floor03.FORM_Z + 6);
               this.stage.level.sendParticles(ParticleTypes.WHITE_ASH, at.x, at.y, at.z, 40, 2.0, 3.0, 3.0, 0.02);
            }
         }
         case 128 -> {
            this.act(Floor03Belts.LIMP, 0);
            this.stage.sound(SoundEvents.HEAVY_CORE_PLACE, x, 0, z, 2.0F, 0.8F);
            this.stage.wake(5);
         }
         case 138 -> {
            this.turn(Floor03Belts.RAISED);
            this.stage.sound(SoundEvents.PISTON_EXTEND, 0, 6, 0, 4.0F, 0.5F);
            this.drop();
            this.moment = TOLD;
            this.limp = 1;
         }
         default -> {
         }
      }
      if (this.moment > 40 && this.moment < 100) {
         this.holding(30);
      }
   }

   /** The hand closes: on whoever stands in reach, or on nothing. */
   private void take(double reach, float share) {
      ServerPlayer best = null;
      for (ServerPlayer one : this.stage.hunters()) {
         if (one.distanceToSqr(this.grip) < reach * reach && this.off(one) < 9.0 && !dodging(one.getUUID())
            && (best == null || one.distanceToSqr(this.grip) < best.distanceToSqr(this.grip))) {
            best = one;
         }
      }
      this.stage.level.playSound(null, this.grip.blockPosition(), SoundEvents.PISTON_CONTRACT, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.8F);
      if (best != null && guarding(best)) {
         // turned aside: it is a limb after all
         Fx.ring(this.stage.level, best.getX(), best.getY() + 1.2, best.getZ(), Combat.PARRY_CYAN);
         this.stage.level.playSound(null, best.blockPosition(), SoundEvents.SHIELD_BLOCK, net.minecraft.sounds.SoundSource.PLAYERS, 1.2F, 1.2F);
         this.limp = 3;
         best = null;
      }
      if (best == null) {
         this.stage.level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.grip.getX(), this.grip.getY() + 0.4, this.grip.getZ(), 16, 0.8, 0.2, 0.8, 0.4);
         this.act(Floor03Belts.GRAB, 0);
         return;
      }
      this.held = best.getUUID();
      this.struck = 0;
      this.act(Floor03Belts.GRAB, best.getId());
      this.stage.hurt(best, share);
      this.stage.level.playSound(null, best.blockPosition(), SoundEvents.CHAIN_PLACE, net.minecraft.sounds.SoundSource.HOSTILE, 2.0F, 0.6F);
   }

   /** While it holds someone: a dodge, three blows, or time frees them. */
   private void holding(int ticks) {
      if (this.grip == null || (this.grip.state() & 7) != Floor03Belts.GRAB) {
         return;
      }
      ServerPlayer hunter = null;
      for (ServerPlayer one : this.stage.hunters()) {
         if (one.getUUID().equals(this.held)) {
            hunter = one;
         }
      }
      boolean free = this.held != null && (hunter == null || this.struck >= 3 || this.did > 3 && this.dodging(this.held));
      if (hunter != null && this.did % 9 == 4) {
         this.stage.level.playSound(null, hunter.blockPosition(), SoundEvents.CHAIN_STEP, net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, 0.6F);
      }
      if (free || this.did >= ticks) {
         this.held = null;
         this.act(Floor03Belts.LETGO, 0);
      }
   }

   /** From then on: at every halt of the third belt the arm nearest to someone tries again. */
   private void snatches() {
      this.did++;
      if (!this.running()) {
         return;
      }
      if (this.passed(2, Floor03Belts.WARNS)) {
         if (this.limp > 0) {
            this.limp--;
            return;
         }
         LivingEntity best = null;
         for (LivingEntity one : this.walkers()) {
            if (this.off(one) <= 3.0 && (best == null || one instanceof ServerPlayer && !(best instanceof ServerPlayer))) {
               best = one;
            }
         }
         if (best != null) {
            // it lies here when the belt has come to rest
            this.rises(this.carriage(this.stage.x(best.getX())));
         }
      }
      if (this.grip == null) {
         return;
      }
      double phase = Floor03Belts.phase(2, this.now);
      if ((this.grip.state() & 7) == Floor03Belts.STIR) {
         if (phase > 72 && phase < 92 && this.did % 6 == 0) {
            this.stage.level.playSound(null, this.grip.blockPosition(), SoundEvents.CHAIN_STEP, net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, 0.6F + this.did * 0.01F);
         }
         if (this.passed(2, 0)) {
            this.take(4.1, 0.08F);
            if (this.held == null) {
               // a creature will do as well
               for (LivingEntity one : this.walkers()) {
                  if (one instanceof Floor03Mob mob && mob.distanceToSqr(this.grip) < 9.0) {
                     mob.caught();
                     break;
                  }
               }
            }
         }
      } else {
         // the hand goes with its carriage
         double go = Floor03Belts.gone(2, this.now) - Floor03Belts.gone(2, this.before);
         this.grip.setPos(this.grip.getX() + go * Floor03Belts.WAY[2], this.grip.getY(), this.grip.getZ());
         this.holding(20);
         if ((this.grip.state() & 7) == Floor03Belts.LETGO && this.did > 14) {
            this.drop();
         }
      }
   }
}
