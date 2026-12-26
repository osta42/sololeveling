package com.sololeveling;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * One party's time in the Stilled Storm: the storm clock and its lurches, who waits where, what the place does by itself
 * (leads, swells, spars, falling rain, loose shot), and the wave coming down at the end. Creatures are never kept here, so
 * a stage that is over can be forgotten.
 */
final class GateS2Fight {
   private static final Map<GateStage, GateS2Fight> ALL = new WeakHashMap<>();
   static final int ORANGE = 0xFF7A1E, AURORA = 0x5FE3C0;
   /** What the wave, the hall, the ship and the bolt are told when the storm goes on for good. */
   static final int ENDS = 256;
   /** How far a swell of the Running Sea goes in a tick, and how long it runs. */
   static final double ROLLS = 0.35;
   static final int ROLL_TICKS = 160;
   /** The surge: where its front is when it is put down, and on which tick of the ending. */
   static final int SURGE_AT = 110;
   static final double SURGE_Z = -66;

   private final WeakReference<GateStage> owner;
   final int arrangement;
   private int clock, wanted, lurch = -1, quiet, lamps;
   private FloorProp wave, hall, ship, bolt, breaker, masts, patience, statue, boat, anchor, surge, calm;
   private FloorProp lamp;
   private boolean settled, open, warned, foundBoat;
   private int balls, melted = -1, fallen;
   private final ArrayDeque<BlockPos> thawing = new ArrayDeque<>();
   private final boolean[] leads = new boolean[7];
   private final Map<BlockPos, Integer> frozen = new HashMap<>();
   private final List<Strike> strikes = new ArrayList<>();
   private final List<Swell> swells = new ArrayList<>();
   private final List<Spar> spars = new ArrayList<>();
   private final Map<UUID, List<Integer>> warnings = new HashMap<>();
   private final Map<UUID, Integer> pressing = new HashMap<>(), rooted = new HashMap<>(), strayed = new HashMap<>();
   private List<GateS2Sea.Share> shares;
   private int taken;
   private UUID guest;
   private double[] den;
   /** Set while a net holds somebody: the sailors guard it. */
   int netted;

   private static final class Strike {
      double x, y, z, radius;
      float share;
      int left;
   }

   private static final class Swell {
      double z = GateS2Ground.LEE_Z - 28;
      int gapA, gapB, age;
      float power;
      final List<UUID> struck = new ArrayList<>();
   }

   private static final class Spar {
      double z, dir;
      int age;
      final List<UUID> struck = new ArrayList<>();
   }

   private GateS2Fight(GateStage stage) {
      this.owner = new WeakReference<>(stage);
      this.arrangement = stage.arrangement;
   }

   static GateS2Fight of(FloorStage stage) {
      return stage instanceof GateStage gate && gate.gate instanceof GateS2 ? ALL.computeIfAbsent(gate, GateS2Fight::new) : null;
   }

   GateStage stage() {
      return this.owner.get();
   }

   int clock() {
      return this.clock;
   }

   // ---------------------------------------------------------------- the beginning

   void begin() {
      GateStage stage = this.stage();
      GateS2Sea.mend(stage);
      this.hall = stage.prop("hall", 0, 0, 0, 0, 0);
      this.wave = stage.prop("wave", 0, 0, -60, 0, 0);
      this.ship = stage.prop("constancy", -31, 16, -88, 0, 0);
      this.bolt = stage.prop("bolt", 0, 0, -60, 0, 0);
      this.masts = stage.prop("masts", 56, 0, -12, 0, 0);
      this.patience = stage.prop("patience", GateS2Ground.HULK_X, 1, GateS2Ground.HULK_Z, (float)Math.toDegrees(Math.atan2(-GateS2Ground.AX, GateS2Ground.AZ)), this.arrangement == 0 ? 0 : 3);
      double[] b = this.arrangement == 0 ? new double[]{-50, 22, -14} : new double[]{50, -14, 41};
      this.boat = stage.prop("boat", b[0], b[1], b[2], 25, 0, 1.0F, 0.8F, (boat, hunter) -> {
         if (boat.state() == 0) {
            boat.state(1);
            this.foundBoat = true;
            stage.level.playSound(null, boat.blockPosition(), SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, net.minecraft.sounds.SoundSource.NEUTRAL, 2.0F, 1.2F);
            stage.level.playSound(null, boat.blockPosition(), SoundEvents.GENERIC_SPLASH, net.minecraft.sounds.SoundSource.NEUTRAL, 0.4F, 1.8F);
            stage.find(hunter);
         }
      });
      if (stage.clear != GateRoll.Clear.HUNT) {
         // he has stood there all along
         this.statue = stage.prop("ysveld", 0, 0, -34, 180, 0);
         this.statue.size(GateS2Ysveld.SIZE);
      }
      if (stage.clear == GateRoll.Clear.PURGE) {
         GateS2Sea.mouth(stage, -1);
         double[] o = GateS2Ground.outside(this.arrangement);
         this.breaker = stage.prop("breaker", o[0] > 0 ? 27.7 : -27.7, 0, -24.4, o[0] > 0 ? 289 : 71, 0);
      } else {
         this.open = true;
      }
      if (stage.clear == GateRoll.Clear.HOLD) {
         this.lamp = stage.prop("lamp", 0, 0, -14, 0, 0);
         int i = 0;
         for (ServerPlayer player : stage.watchers()) {
            Vec3 at = stage.world(-3 + i % 7, 0, -8 + i / 7);
            player.teleportTo(stage.level, at.x, at.y, at.z, 180.0F, 0.0F);
            this.flurry(at);
            i++;
         }
      } else {
         for (int group = 1; group <= 5; group++) {
            if (group < 5 || !stage.red) {
               this.group(group);
            }
         }
      }
      if (stage.red) {
         this.guest();
         this.clock = this.wanted = 2;
         this.show(2, 2);
      }
      stage.mood(this.clock);
   }

   private void flurry(Vec3 at) {
      this.stage().level.sendParticles(ParticleTypes.SNOWFLAKE, at.x, at.y + 1.0, at.z, 50, 0.6, 0.9, 0.6, 0.06);
      this.stage().level.playSound(null, at.x, at.y, at.z, SoundEvents.POWDER_SNOW_BREAK, net.minecraft.sounds.SoundSource.PLAYERS, 1.2F, 0.7F);
   }

   private void group(int group) {
      GateStage stage = this.stage();
      List<int[]> all = new ArrayList<>(List.of(GateS2Ground.waiting(this.arrangement, group)));
      int[] elite = all.stream().filter(w -> w[0] >= GateS2Ground.PROW).findFirst().orElse(null);
      int whole = all.size();
      if (elite != null) {
         for (int i = 1; i < stage.elites(1); i++) {
            // each one more takes the place of two common ones
            for (int k = 0; k < 2 && all.size() > 2; k++) {
               all.remove(all.size() - 1);
            }
            int[] at = GateS2Ground.second(elite[0], this.arrangement);
            all.add(new int[]{elite[0], at[0], at[1]});
         }
      }
      for (int[] w : all) {
         this.put(w[0], group, w[1], w[2], false);
      }
      List<int[]> common = all.stream().filter(w -> w[0] < GateS2Ground.PROW).toList();
      for (int i = 0; i < stage.count(whole) - whole && !common.isEmpty(); i++) {
         int[] w = common.get(i % common.size());
         this.put(w[0], group, w[1], w[2], true);
      }
   }

   /** Puts one creature down: here, or beside here where it has room. */
   GateS2Mob put(int kind, int group, double x, double z, boolean beside) {
      return switch (kind) {
         case GateS2Ground.STILLHAND -> this.put(GateS2.STILLHAND.get(), group, x, z, beside, 0);
         case GateS2Ground.SPINDRIFT -> this.put(GateS2.SPINDRIFT.get(), group, x, z, beside, 3.5);
         case GateS2Ground.LEADSMAN -> this.put(GateS2.LEADSMAN.get(), group, x, z, beside, 0);
         case GateS2Ground.BULKHEAD -> this.put(GateS2.BULKHEAD.get(), group, x, z, beside, 0);
         case GateS2Ground.PROW -> this.put(GateS2.PROW.get(), group, x, z, beside, 0);
         default -> this.put(GateS2.TRAWL.get(), group, x, z, beside, 0);
      };
   }

   private <T extends GateS2Mob> T put(EntityType<T> type, int group, double x, double z, boolean beside, double up) {
      GateStage stage = this.stage();
      double y = GateS2Sea.ground(stage, x, z);
      if (beside) {
         search:
         for (double r = 2.2; r < 7; r += 1.2) {
            for (int k = 0; k < 10; k++) {
               double a = Math.PI * 2 * k / 10 + r, tx = Math.round(x + Math.cos(a) * r), tz = Math.round(z + Math.sin(a) * r), ty = GateS2Sea.ground(stage, tx, tz);
               Vec3 at = stage.world(tx, ty + up, tz);
               AABB body = type.getDimensions().makeBoundingBox(at).deflate(0.05);
               if (Math.abs(ty - y) <= 2 && GateS2Ground.off(tx, tz, this.arrangement) <= 0 && stage.level.noCollision(body)) {
                  x = tx;
                  z = tz;
                  y = ty;
                  break search;
               }
            }
         }
      }
      double[] look = GateS2Ground.back(x, z + 14, this.arrangement);
      float yaw = (float)Math.toDegrees(Math.atan2(-(look[0] - x), look[1] - z));
      T mob = stage.add(group, type, x, y + up, z, yaw);
      if (mob != null) {
         mob.sense = stage.clear == GateRoll.Clear.HUNT ? 7.0 : group == 2 && this.arrangement == 0 ? 11.0 : group == 3 && this.arrangement == 0 ? 0.0 : mob.getBbWidth() > 2.4F ? 16.0 : 12.0;
      }
      return mob;
   }

   /** A red gate: something else has the side way, and what lies there. */
   private void guest() {
      GateStage stage = this.stage();
      this.den = this.arrangement == 0 ? new double[]{-45, 1, -9} : new double[]{50, -14, 37};
      Mob one = stage.pack("cataclysm:coralssus", this.den[0], this.den[1], this.den[2], 0);
      if (one == null) {
         one = stage.pack("mowziesmobs:frostmaw", this.den[0], this.den[1], this.den[2], 0);
      }
      if (one == null) {
         this.put(GateS2Ground.TRAWL, 5, this.den[0], this.den[2], false);
      } else {
         this.guest = one.getUUID();
      }
   }

   // ---------------------------------------------------------------- the storm clock

   /** The storm gets this far of its time back, a heartbeat at a time. It never goes back. */
   void clock(int to) {
      this.wanted = Math.max(this.wanted, Math.min(8, to));
   }

   private void show(int from, int to) {
      int state = from << 4 | to;
      for (FloorProp prop : new FloorProp[]{this.wave, this.hall, this.ship}) {
         if (prop != null) {
            prop.state(state);
         }
      }
      this.bolt();
   }

   /** The bolt shows a piece more with each heartbeat, and under a time limit with the minutes. */
   private void bolt() {
      GateStage stage = this.stage();
      int left = stage.timeLeft(), pieces = this.clock + (left < 0 ? 0 : (int)Math.round(5.0 * (1.0 - Math.min(1.0, left / (21.0 * 1200.0)))));
      if (this.bolt != null && this.bolt.state() != pieces && this.bolt.state() < ENDS) {
         this.bolt.state(pieces);
      }
   }

   private void lurches() {
      GateStage stage = this.stage();
      if (this.lurch < 0) {
         if (this.wanted > this.clock && --this.quiet <= 0) {
            this.lurch = 0;
            this.everywhere(SoundEvents.BEACON_DEACTIVATE, 1.0F, 0.6F);
         }
         return;
      }
      this.lurch++;
      if (this.lurch == 6) {
         this.clock++;
         this.show(this.clock - 1, this.clock);
         stage.mood(this.clock);
         this.everywhere(SoundEvents.GENERIC_SPLASH, 2.0F, 0.5F);
         for (ServerPlayer player : stage.watchers()) {
            stage.level.sendParticles(player, ParticleTypes.SNOWFLAKE, false, player.getX(), player.getY() + 3.0, player.getZ(), 60, 7.0, 3.0, 7.0, 0.12);
         }
         this.rain();
      }
      if (this.lurch >= 26) {
         this.everywhere(SoundEvents.GLASS_BREAK, 2.0F, 0.5F);
         this.lurch = -1;
         this.quiet = 16;
      }
   }

   private void everywhere(net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
      for (ServerPlayer player : this.stage().watchers()) {
         player.playNotifySound(sound, net.minecraft.sounds.SoundSource.AMBIENT, volume, pitch);
      }
   }

   /** With a heartbeat the rain that hangs in the Hanging Rain comes down there. */
   private void rain() {
      GateStage stage = this.stage();
      if (stage.won || !stage.near(GateS2Ground.RAIN_X, GateS2Ground.RAIN_Z, 21)) {
         return;
      }
      for (int i = 0; i < 26; i++) {
         double a = i * 2.39996 + this.clock, r = 9 + 10 * Math.sqrt(GateS2Ground.hash(i, this.clock, 5)), x = GateS2Ground.RAIN_X + Math.cos(a) * r, z = GateS2Ground.RAIN_Z + Math.sin(a) * r;
         this.strike(x, 1, z, 1.2, 30, 0.08F);
      }
   }

   /** The place itself strikes here after this many ticks: a share of a hunter's full health. */
   void strike(double x, double y, double z, double radius, int ticks, float share) {
      Strike s = new Strike();
      s.x = x;
      s.y = y;
      s.z = z;
      s.radius = radius;
      s.left = ticks;
      s.share = share;
      this.strikes.add(s);
   }

   private void strikes() {
      GateStage stage = this.stage();
      for (Iterator<Strike> it = this.strikes.iterator(); it.hasNext();) {
         Strike s = it.next();
         Vec3 at = stage.world(s.x, s.y, s.z);
         if (s.left % 4 == 0) {
            GateS2Mob.ring(stage, at.x, at.y + 0.15, at.z, s.radius, 8);
         }
         if (--s.left > 0) {
            continue;
         }
         it.remove();
         stage.level.sendParticles(ParticleTypes.SPLASH, at.x, at.y + 0.3, at.z, 24, s.radius * 0.4, 0.2, s.radius * 0.4, 0.2);
         stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_CLUSTER_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 0.7F, 0.8F);
         for (ServerPlayer player : stage.hunters()) {
            if (Math.hypot(player.getX() - at.x, player.getZ() - at.z) < s.radius + 0.3 && Math.abs(player.getY() - at.y) < 2.5) {
               stage.hurt(player, s.share);
            }
         }
      }
   }

   // ---------------------------------------------------------------- warnings and turns

   /** Whether one more warning may be laid on this hunter: never more than two at a time. */
   boolean may(ServerPlayer hunter, int ticks) {
      List<Integer> all = this.warnings.computeIfAbsent(hunter.getUUID(), id -> new ArrayList<>());
      int now = this.stage().age;
      all.removeIf(until -> until <= now);
      if (all.size() >= 2) {
         return false;
      }
      all.add(now + ticks);
      return true;
   }

   /** Of the sailors, one presses while the rest stand like posts; two for three hunters. */
   boolean presses(Mob mob) {
      int now = this.stage().age;
      this.pressing.values().removeIf(until -> until <= now);
      if (this.pressing.containsKey(mob.getUUID()) || this.pressing.size() < 1 + (this.stage().hunters().size() - 1) / 2) {
         this.pressing.put(mob.getUUID(), now + 50);
         return true;
      }
      return false;
   }

   void rests(Mob mob) {
      this.pressing.remove(mob.getUUID());
   }

   /** Cold on a hunter, from whatever side: nobody is held by it twice within six seconds, and it does not reach where a lamp warms. */
   void frost(ServerPlayer player, Mob by, int stacks) {
      GateStage stage = this.stage();
      if (by == null || this.warm(player)) {
         return;
      }
      int now = stage.age;
      for (int i = 0; i < stacks; i++) {
         if (Wounds.stacks(player, Wounds.Kind.FROST) >= 2) {
            if (now < this.rooted.getOrDefault(player.getUUID(), 0)) {
               return;
            }
            this.rooted.put(player.getUUID(), now + 120);
         }
         Wounds.add(player, Wounds.Kind.FROST, by, 1);
      }
   }

   /** Beside the Lamp, or in the light of the ship's own on the ice below her. */
   private boolean warm(ServerPlayer player) {
      GateStage stage = this.stage();
      if (stage.twist != GateRoll.Twist.NO_NATURAL_HEALING) {
         return false;
      }
      double x = stage.x(player.getX()), z = stage.z(player.getZ());
      return this.lamp != null && Math.hypot(x, z + 14) < 4 || Math.hypot(x + 15, z + 54) < 4;
   }

   // ---------------------------------------------------------------- the leads

   /** These leads begin to thaw: cracks and steam first, water half a second and more later. */
   void thaw(int... which) {
      GateStage stage = this.stage();
      for (int lead : which) {
         if (this.leads[lead]) {
            continue;
         }
         this.leads[lead] = true;
         List<BlockPos> blocks = GateS2Sea.lead(lead);
         for (int i = 0; i < blocks.size(); i += 3) {
            Vec3 at = stage.world(blocks.get(i).getX(), 0.1, blocks.get(i).getZ());
            stage.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 2, 0.6, 0.05, 0.6, 0.01);
         }
         stage.after(30, () -> this.thawing.addAll(blocks));
      }
      this.sound(SoundEvents.LAVA_EXTINGUISH, 0, 0, -34, 1.2F, 0.7F);
   }

   private void sound(net.minecraft.sounds.SoundEvent sound, double x, double y, double z, float volume, float pitch) {
      this.stage().sound(sound, x, y, z, volume, pitch);
   }

   /** His breath: what it touches of the leads is ground again for twelve seconds. */
   void freeze(double x, double z, double yaw, double reach, double half) {
      GateStage stage = this.stage();
      for (int lead = 0; lead < this.leads.length; lead++) {
         if (!this.leads[lead]) {
            continue;
         }
         for (BlockPos place : GateS2Sea.lead(lead)) {
            double dx = place.getX() - x, dz = place.getZ() - z, d = Math.hypot(dx, dz);
            double off = Math.abs(net.minecraft.util.Mth.wrapDegrees(Math.toDegrees(Math.atan2(-dx, dz)) - yaw));
            if (d < reach && off <= half) {
               GateS2Sea.freeze(stage, place);
               this.frozen.put(place, stage.age + 240);
            }
         }
      }
   }

   private void leads() {
      GateStage stage = this.stage();
      for (int i = 0; i < 20 && !this.thawing.isEmpty(); i++) {
         BlockPos place = this.thawing.poll();
         if (this.frozen.containsKey(place)) {
            continue;
         }
         GateS2Sea.thaw(stage, place);
         if (i % 6 == 0) {
            Vec3 at = stage.world(place.getX(), 0.1, place.getZ());
            stage.level.sendParticles(ParticleTypes.SPLASH, at.x, at.y, at.z, 6, 0.4, 0.1, 0.4, 0.1);
            this.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, place.getX(), 0, place.getZ(), 1.0F, 0.8F);
         }
      }
      if (stage.age % 10 == 0 && !this.frozen.isEmpty()) {
         for (Iterator<Map.Entry<BlockPos, Integer>> it = this.frozen.entrySet().iterator(); it.hasNext();) {
            var one = it.next();
            if (one.getValue() <= stage.age) {
               it.remove();
               this.thawing.add(one.getKey());
            }
         }
      }
      if (stage.age % 40 == 0 && this.leads[0]) {
         for (ServerPlayer player : stage.hunters()) {
            if (player.isInWater() && Math.hypot(stage.x(player.getX()), stage.z(player.getZ()) - GateS2Ground.LEE_Z) < 30) {
               this.frost(player, stage.lord(), 1);
            }
         }
      }
   }

   // ---------------------------------------------------------------- what runs over the floor

   /** A swell from the wave crosses the Lee: ten pieces, two of them missing. */
   void swell(float power) {
      GateStage stage = this.stage();
      Swell s = new Swell();
      var random = stage.level.random;
      s.gapA = random.nextInt(5);
      s.gapB = s.gapA + 4 + random.nextInt(9 - s.gapA - 3);
      s.power = power;
      this.swells.add(s);
      stage.prop("roll", 0, 0, -34, 0, s.gapA | s.gapB << 4 | (this.lamp != null ? 256 : 0)).passing(ROLL_TICKS + 14);
      this.sound(SoundEvents.GENERIC_SPLASH, 0, 0, -58, 3.0F, 0.5F);
   }

   private void swells() {
      GateStage stage = this.stage();
      for (Iterator<Swell> it = this.swells.iterator(); it.hasNext();) {
         Swell s = it.next();
         s.age++;
         s.z += ROLLS;
         if (s.age > ROLL_TICKS || !(stage.lord() instanceof GateS2Ysveld lord) || !lord.isAlive()) {
            it.remove();
            continue;
         }
         if (s.age % 24 == 0) {
            this.sound(SoundEvents.GLASS_BREAK, 0, 0, s.z, 1.2F, 0.5F);
         }
         for (ServerPlayer player : stage.hunters()) {
            double x = stage.x(player.getX()), z = stage.z(player.getZ()), y = stage.y(player.getY());
            if (s.struck.contains(player.getUUID()) || !this.rolls(s, x, z) || y > 1.2 || y < -2 || sheltered(x, z)) {
               continue;
            }
            s.struck.add(player.getUUID());
            if (lord.burnt(player, s.power)) {
               Fight.throwBack(player, player.getX(), player.getZ() - 1.0, 5.0, 0.5);
            }
         }
         if (s.age % 3 == 0) {
            for (Mob mob : stage.level.getEntitiesOfClass(Mob.class, new AABB(stage.world(-29, -1, s.z - 1), stage.world(29, 2, s.z + 1)))) {
               if (mob instanceof GateS2Mob one && !s.struck.contains(mob.getUUID()) && this.rolls(s, stage.x(mob.getX()), stage.z(mob.getZ())) && one.onGround()) {
                  s.struck.add(mob.getUUID());
                  mob.setDeltaMovement(0, 0.45, 0.5);
                  mob.hasImpulse = true;
               }
            }
         }
      }
   }

   private boolean rolls(Swell s, double x, double z) {
      int piece = (int)Math.floor((x + 30) / 6);
      return Math.abs(z - s.z) < 1.7 && piece >= 0 && piece < 10 && piece != s.gapA && piece != s.gapB && Math.hypot(x, s.z - GateS2Ground.LEE_Z) < 28.5
         && !(this.lamp != null && Math.abs(x) < 6 && Math.abs(s.z + 14) < 6);
   }

   /** South of an ice tooth, near enough that it takes the blow. */
   static boolean sheltered(double x, double z) {
      for (int[] t : GateS2Ground.TEETH) {
         if (Math.abs(x - t[0] - 0.5) < 1.8 && z > t[1] && z < t[1] + 5) {
            return true;
         }
      }
      return false;
   }

   /** How near the nearest ice tooth is. */
   static double tooth(double x, double z) {
      double best = 99;
      for (int[] t : GateS2Ground.TEETH) {
         best = Math.min(best, Math.hypot(x - t[0] - 0.5, z - t[1] - 0.5));
      }
      return best;
   }

   /** A spar rolls down the tilted floor: east (1) or west (-1), after a warning. */
   void spar(double z, int dir) {
      GateStage stage = this.stage();
      Spar s = new Spar();
      s.z = z;
      s.dir = dir;
      s.age = -20;
      this.spars.add(s);
      stage.prop("spar", 0, 0, z, dir > 0 ? 0 : 180, 0).passing(20 + 56);
   }

   private void spars() {
      GateStage stage = this.stage();
      for (Iterator<Spar> it = this.spars.iterator(); it.hasNext();) {
         Spar s = it.next();
         s.age++;
         double wide = Math.sqrt(Math.max(0, 29 * 29 - (s.z - GateS2Ground.LEE_Z) * (s.z - GateS2Ground.LEE_Z)));
         if (s.age <= 0) {
            if (s.age % 4 == 0) {
               GateS2Mob.lane(stage, stage.world(-wide * s.dir, 0.15, s.z), stage.world(wide * s.dir, 0.15, s.z), 1.5, 1.6);
            }
            continue;
         }
         double x = s.dir * (-28 + s.age);
         if (s.age > 56 || !(stage.lord() instanceof GateS2Ysveld lord) || !lord.isAlive()) {
            it.remove();
            continue;
         }
         if (s.age % 7 == 1) {
            this.sound(SoundEvents.WOODEN_TRAPDOOR_CLOSE, x, 0, s.z, 1.4F, 0.5F);
         }
         for (ServerPlayer player : stage.hunters()) {
            double px = stage.x(player.getX()), pz = stage.z(player.getZ());
            if (!s.struck.contains(player.getUUID()) && Math.abs(px - x) < 1.0 && Math.abs(pz - s.z) < 1.7 && stage.y(player.getY()) < 0.9 && tooth(px, pz) > 1.9) {
               s.struck.add(player.getUUID());
               if (lord.burnt(player, 0.7F)) {
                  Fight.throwBack(player, player.getX() - s.dir, player.getZ(), 4.0, 0.4);
               }
            }
         }
      }
   }

   /** The Prow has run into this place: a mast of the field near it comes down, a moment later. */
   boolean mast(double x, double z, GateS2Mob by) {
      GateStage stage = this.stage();
      for (int i = 0; i < GateS2Ground.MASTS.length; i++) {
         int[] m = GateS2Ground.MASTS[i];
         if ((this.fallen & 1 << i) != 0 || Math.hypot(x - m[0], z - m[1]) > 3.4) {
            continue;
         }
         this.fallen |= 1 << i;
         int n = i;
         double a = mastTurn(i), ax = -Math.sin(a), az = Math.cos(a);
         this.masts.state(this.fallen | (n + 1) << 8);
         for (int k = 0; k < 7; k++) {
            stage.after(1 + k * 4, () -> GateS2Mob.lane(stage, stage.world(m[0], 0.15, m[1]), stage.world(m[0] + ax * 12, 0.15, m[1] + az * 12), 1.0, 1.4));
         }
         this.sound(SoundEvents.WOOD_BREAK, m[0], 2, m[1], 2.0F, 0.5F);
         // its logs give way to the carved trunk the moment it begins to lean
         stage.after(10, () -> {
            for (int y = 0; y < GateS2Ground.trunk(n); y++) {
               GateS2Sea.drop(stage.level, stage.middle.offset(m[0], y, m[1]));
            }
         });
         stage.after(30, () -> {
            this.sound(SoundEvents.ANVIL_LAND, m[0] + ax * 6, 0, m[1] + az * 6, 1.4F, 0.5F);
            Vec3 foot = stage.world(m[0], 0, m[1]);
            for (ServerPlayer player : stage.hunters()) {
               double dx = player.getX() - foot.x, dz = player.getZ() - foot.z, along = dx * ax + dz * az, side = Math.abs(dx * az - dz * ax);
               if (along > 0 && along < 12.5 && side < 1.4 && stage.y(player.getY()) < 2.5) {
                  if (by.isAlive() ? by.burnt(player, 1.0F) : player.hurt(stage.level.damageSources().magic(), player.getMaxHealth() * 0.15F)) {
                     Fight.throwBack(player, foot.x + ax * along, foot.z + az * along, 3.0, 0.4);
                  }
               }
            }
         });
         return true;
      }
      return false;
   }

   /** Which way this mast falls, as a yaw in radians. */
   static double mastTurn(int mast) {
      return Math.toRadians(40 + mast * 101);
   }

   // ---------------------------------------------------------------- every tick

   void tick() {
      GateStage stage = this.stage();
      for (ServerPlayer player : stage.watchers()) {
         player.fallDistance = 0.0F;
      }
      this.netted = Math.max(0, this.netted - 1);
      if (stage.won) {
         return;
      }
      this.lurches();
      this.strikes();
      this.leads();
      this.swells();
      this.spars();
      this.melt();
      if (stage.age % 10 == 0) {
         this.watch();
      }
      if (stage.age % 100 == 0) {
         this.bolt();
      }
      if (this.lamp != null && stage.anchor() <= 40 && this.lamp.state() == 0) {
         this.lamp.state(1);
      }
   }

   private void watch() {
      GateStage stage = this.stage();
      for (int group = 1; group <= 5; group++) {
         List<FloorMob> all = stage.group(group);
         boolean some = all.stream().anyMatch(m -> !m.asleep());
         if (some && all.stream().anyMatch(FloorMob::asleep)) {
            stage.wake(group);
         }
         if (group == 3 && this.arrangement == 0 && !some && stage.clear != GateRoll.Clear.HOLD
            && stage.hunters().stream().anyMatch(p -> stage.y(p.getY()) < -4 && Math.hypot(stage.x(p.getX()) - GateS2Ground.WHIRL_X, stage.z(p.getZ()) - GateS2Ground.WHIRL_Z) < 24)) {
            stage.wake(3);
         }
         if (group == 2 && this.arrangement == 0 && some) {
            this.settle();
         }
      }
      this.early();
      this.stray();
      this.nudge();
      if (this.guest != null && stage.level.getEntity(this.guest) instanceof Mob one && one.isAlive()) {
         // it keeps to its own place, whoever is about elsewhere
         Vec3 home = stage.world(this.den[0], this.den[1], this.den[2]);
         boolean near = stage.hunters().stream().anyMatch(p -> p.distanceToSqr(home) < 20 * 20);
         if (!near) {
            one.setTarget(null);
            if (one.distanceToSqr(home) > 30 * 30) {
               one.teleportTo(home.x, home.y, home.z);
            } else if (one.distanceToSqr(home) > 16) {
               one.getNavigation().moveTo(home.x, home.y, home.z, 1.0);
            }
         }
      }
   }

   /** The Patience settles at the first blow, and her shot runs loose down the hold: twice a fight. */
   private void settle() {
      GateStage stage = this.stage();
      if (!this.settled) {
         this.settled = true;
         this.patience.state(1);
         this.sound(SoundEvents.WOOD_BREAK, -52, 4, 38, 2.5F, 0.5F);
         this.balls = stage.age + 60;
      }
      if (this.balls > 0 && stage.age >= this.balls && stage.near(GateS2Ground.HULK_X, GateS2Ground.HULK_Z, 17)) {
         this.balls = this.warned ? 0 : stage.age + 340;
         this.warned = true;
         double v = (stage.level.random.nextBoolean() ? 3.0 : -3.0), ax = GateS2Ground.AX, az = GateS2Ground.AZ;
         double fx = GateS2Ground.HULK_X + ax * 17 + az * v, fz = GateS2Ground.HULK_Z + az * 17 - ax * v;
         for (int i = 0; i < 4; i++) {
            stage.after(1 + i * 4, () -> GateS2Mob.lane(stage, stage.world(fx, 1.15, fz), stage.world(fx - ax * 34, 1.15, fz - az * 34), 0.9, 1.4));
         }
         stage.prop("ball", fx, 1, fz, (float)Math.toDegrees(Math.atan2(ax, -az)), 0).passing(16 + 38);
         List<UUID> struck = new ArrayList<>();
         for (int i = 0; i < 38; i++) {
            double far = i * 0.9;
            stage.after(17 + i, () -> {
               Vec3 at = stage.world(fx - ax * far, 1, fz - az * far);
               if ((int)(far / 0.9) % 6 == 0) {
                  stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.STONE_STEP, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.5F);
               }
               for (ServerPlayer player : stage.hunters()) {
                  if (!struck.contains(player.getUUID()) && Math.hypot(player.getX() - at.x, player.getZ() - at.z) < 1.2 && player.getY() < at.y + 0.9) {
                     struck.add(player.getUUID());
                     stage.hurt(player, 0.1F);
                     Fight.throwBack(player, player.getX() + ax, player.getZ() + az, 2.0, 0.35);
                  }
               }
            });
         }
      }
   }

   /** Whoever gets to him before the way is open is washed out of the Lee, unhurt. */
   private void early() {
      GateStage stage = this.stage();
      if (this.open) {
         return;
      }
      for (ServerPlayer player : stage.everyone()) {
         if (!player.isCreative() && Math.hypot(stage.x(player.getX()), stage.z(player.getZ()) - GateS2Ground.LEE_Z) < 28 && stage.y(player.getY()) < 7) {
            double[] out = GateS2Ground.outside(this.arrangement);
            this.set(player, out[0], GateS2Sea.ground(stage, out[0], out[1]), out[1]);
            stage.say("early");
         }
      }
   }

   private void set(ServerPlayer player, double x, double y, double z) {
      GateStage stage = this.stage();
      this.flurry(player.position());
      Vec3 at = stage.world(x, y, z);
      player.setDeltaMovement(Vec3.ZERO);
      player.teleportTo(stage.level, at.x, at.y, at.z, player.getYRot(), player.getXRot());
      player.fallDistance = 0.0F;
      this.flurry(at);
      stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_SPLASH, net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 0.7F);
   }

   /** Out on the open sea for eight seconds: back to the nearest way, at no cost. */
   private void stray() {
      GateStage stage = this.stage();
      for (ServerPlayer player : stage.hunters()) {
         double x = stage.x(player.getX()), z = stage.z(player.getZ());
         if (GateS2Ground.off(x, z, this.arrangement) <= 14) {
            this.strayed.remove(player.getUUID());
         } else if (this.strayed.merge(player.getUUID(), 1, Integer::sum) >= 16) {
            this.strayed.remove(player.getUUID());
            double[] to = GateS2Ground.back(x, z, this.arrangement);
            this.set(player, Math.round(to[0]), GateS2Sea.ground(stage, to[0], to[1]), Math.round(to[1]));
         }
      }
   }

   /** Nothing awake for forty seconds: the nearest group that must fall comes by itself. */
   private void nudge() {
      GateStage stage = this.stage();
      if (stage.clear != GateRoll.Clear.PURGE || stage.awake() > 0 || stage.lord() != null) {
         this.lamps = stage.age;
         return;
      }
      if (stage.age - this.lamps < 800) {
         return;
      }
      this.lamps = stage.age;
      int best = 0;
      double least = 48;
      for (int group = 1; group <= 4; group++) {
         for (FloorMob mob : stage.group(group)) {
            for (ServerPlayer player : stage.hunters()) {
               if (mob.distanceTo(player) < least) {
                  least = mob.distanceTo(player);
                  best = group;
               }
            }
         }
      }
      if (best > 0) {
         stage.wake(best);
      }
   }

   private void melt() {
      if (this.melted < 0) {
         return;
      }
      if (this.melted % 6 == 0) {
         GateS2Sea.mouth(this.stage(), 6 - this.melted / 6);
      }
      if (++this.melted >= 42) {
         this.melted = -1;
      }
   }

   // ---------------------------------------------------------------- the clears

   void cleared(int group) {
      if (group <= 4 && this.wanted < 4 + (this.stage().red ? 1 : 0)) {
         this.clock(Math.min(4, this.wanted + 1));
      }
   }

   void opened() {
      GateStage stage = this.stage();
      this.open = true;
      this.melted = 0;
      this.clock(4);
      if (this.breaker != null) {
         this.breaker.state(1);
         this.breaker.passing(60);
      }
      double[] out = GateS2Ground.outside(this.arrangement);
      this.sound(SoundEvents.LAVA_EXTINGUISH, out[0], 2, out[1], 2.0F, 0.6F);
      stage.say("open");
   }

   void lord() {
      GateStage stage = this.stage();
      this.open = true;
      if (this.statue != null) {
         this.statue.discard();
         this.statue = null;
      }
      GateS2Ysveld him = stage.lord(GateS2.YSVELD.get(), 0, 0, -34, 180);
      if (him != null && stage.clear != GateRoll.Clear.HUNT) {
         this.clock(5);
      }
      if (stage.red) {
         this.thaw(0, 1, 2);
      }
   }

   void turned(int phase) {
      GateStage stage = this.stage();
      this.clock(phase == 2 ? 6 : 7);
      if (phase == 2) {
         this.thaw(0, 1, 2);
      } else {
         this.thaw(0, 1, 2, 3, 4, 5, 6);
      }
      if (stage.clear == GateRoll.Clear.HUNT && phase == 3) {
         return;
      }
      this.hands();
   }

   /** Two of his sailors climb over the rim and salute. */
   void hands() {
      GateStage stage = this.stage();
      if (!(stage.lord() instanceof GateS2Ysveld him)) {
         return;
      }
      double x = stage.x(him.getX()), z = stage.z(him.getZ());
      boolean lee = Math.hypot(x, z - GateS2Ground.LEE_Z) < 30;
      for (int i = 0; i < stage.count(2); i++) {
         double a = lee ? Math.toRadians(i % 2 == 0 ? 15 + i * 6 : 165 - i * 6) : i * 2.1;
         GateS2Mob one = this.put(GateS2Ground.STILLHAND, 0, lee ? Math.round(Math.cos(a) * 26) : x + Math.cos(a) * 5, lee ? Math.round(GateS2Ground.LEE_Z + Math.sin(a) * 26) : z + Math.sin(a) * 5, !lee);
         if (one != null) {
            one.rouse();
            one.act(GateS2Crew.Stillhand.SALUTE);
            this.flurry(one.position());
         }
      }
   }

   void wave(int wave) {
      GateStage stage = this.stage();
      if (wave > 1) {
         this.clock(Math.min(4, wave - 1));
      }
      int[][] waves = {{0, 0, 0, 1}, {2, 2, 0, 0, 1}, {3, 3, 0, 0, 1}, {4, 0, 0, 1, 1}, {3, 3, 2, 2, 0, 0}, {5, 2, 2, 1, 1, 1}, {4, 5, 0, 0}};
      List<Integer> kinds = new ArrayList<>();
      for (int kind : waves[Math.clamp(wave - 1, 0, waves.length - 1)]) {
         kinds.add(kind);
      }
      int whole = kinds.size();
      for (int kind : List.copyOf(kinds)) {
         if (kind >= GateS2Ground.PROW && stage.elites(1) > 1) {
            kinds.add(kind);
            for (int k = 0; k < 2; k++) {
               for (int i = kinds.size() - 1; i >= 0; i--) {
                  if (kinds.get(i) < GateS2Ground.PROW) {
                     kinds.remove(i);
                     break;
                  }
               }
            }
         }
      }
      List<Integer> common = kinds.stream().filter(k -> k < GateS2Ground.PROW).toList();
      for (int i = stage.count(whole) - whole; i > 0 && !common.isEmpty(); i--) {
         kinds.add(common.get(i % common.size()));
      }
      double[][] from = {{24, -22}, {-24, -22}, {0, -60}};
      for (int i = 0; i < kinds.size(); i++) {
         double[] at = from[(i + wave) % 3];
         GateS2Mob one = this.put(kinds.get(i), stage.waveGroup(), at[0], at[1], i >= 3);
         if (one != null) {
            one.rouse();
            this.flurry(one.position());
         }
      }
   }

   // ---------------------------------------------------------------- the wave comes down

   /** Where the surge's front is on this tick of the ending. */
   static double front(double t) {
      return SURGE_Z + (t - SURGE_AT);
   }

   void ending(int t) {
      GateStage stage = this.stage();
      Mob him = stage.lord();
      double hx = him == null ? 0 : stage.x(him.getX()), hz = him == null ? -34 : stage.z(him.getZ());
      if (t == 0) {
         this.strikes.clear();
         this.swells.clear();
         this.spars.clear();
         this.thawing.clear();
         this.frozen.clear();
         this.wave.state(ENDS + (this.clock >= 8 ? 20 : this.clock == 7 ? (int)Math.clamp((this.wave.since(0) - 60) / 160.0, 0, 20) : 0) + (this.clock < 7 ? 32 : 0));
         this.ship.state(ENDS);
         stage.mood(20);
         if (this.statue != null) {
            this.statue.discard();
         }
         double a = him == null ? 0 : Math.toRadians(him.getYRot());
         this.anchor = stage.prop("anchor", hx + Math.cos(a) * 2.8 - Math.sin(a) * 2.6, 0, hz + Math.sin(a) * 2.8 + Math.cos(a) * 2.6, him == null ? 0 : him.getYRot(), 1);
         this.memory(hx, hz);
         this.sound(SoundEvents.ANVIL_LAND, hx, 0, hz, 1.5F, 0.5F);
      }
      double ax = this.anchor == null ? 0 : stage.x(this.anchor.getX()), az = this.anchor == null ? -34 : stage.z(this.anchor.getZ());
      if (t == 24) {
         stage.prop("wheel", this.fallX, 0, this.fallZ, 180, 3).passing(90);
         this.sound(SoundEvents.WOODEN_TRAPDOOR_CLOSE, this.fallX, 0, this.fallZ, 1.6F, 0.6F);
      }
      if (t == 42) {
         this.sound(SoundEvents.BUCKET_EMPTY, this.fallX, 1, this.fallZ, 2.0F, 0.6F);
         stage.prop("coat", this.fallX, 0, this.fallZ, him == null ? 0 : him.getYRot(), 0).passing(358);
      }
      if (t == 48) {
         this.bolt.state(ENDS);
         stage.prop("strike", ax, 0, az, 0, 0).passing(26);
      }
      if (t == 60) {
         this.hall.state(ENDS);
         this.everywhere(SoundEvents.LIGHTNING_BOLT_THUNDER, 6.0F, 0.5F);
         this.shares = GateS2Sea.shares(stage);
      }
      if (t == 62) {
         this.bolt.discard();
      }
      if (t == 90) {
         this.everywhere(SoundEvents.LIGHTNING_BOLT_THUNDER, 6.0F, 0.7F);
      }
      if (t == 130) {
         this.everywhere(SoundEvents.LIGHTNING_BOLT_THUNDER, 4.0F, 0.4F);
      }
      if (t >= 60 && t < 250 && t % 14 == 0) {
         this.everywhere(SoundEvents.GENERIC_SPLASH, Math.min(1.6F, (t - 50) / 40.0F) * (t > 190 ? 0.5F : 1.0F), 0.5F);
      }
      if (t == 90) {
         this.surge = stage.prop("surge", 0, 0, -60, 0, 0);
         this.calm = stage.prop("calm", 0, 0, -60, 0, 0);
      }
      if (t == 100) {
         GateS2Sea.mend(stage);
         int i = 0;
         for (ServerPlayer player : stage.watchers()) {
            double x = stage.x(player.getX()), z = stage.z(player.getZ());
            if (Math.hypot(x, z - GateS2Ground.LEE_Z) > 26 || z < -50) {
               this.set(player, -3 + i++ % 7, 0, -16);
            }
         }
      }
      if (t == SURGE_AT) {
         this.everywhere(SoundEvents.GENERIC_EXPLODE.value(), 3.0F, 0.5F);
         for (int i = 0; i < 40; i++) {
            Vec3 at = stage.world(-78 + i * 4, 4, -72);
            stage.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 6, 2.0, 5.0, 1.0, 0.3);
         }
      }
      double front = front(t);
      if (t >= SURGE_AT && this.shares != null) {
         int most = front > 100 ? 3 : 2;
         for (int i = 0; i < most && this.taken < this.shares.size() && this.shares.get(this.taken).z() + 4 <= front; i++) {
            GateS2Sea.take(stage, this.shares.get(this.taken++));
         }
      }
      this.under(front);
      if (t == 200) {
         this.sound(SoundEvents.BELL_BLOCK, -31, 6, -82, 5.0F, 0.7F);
         this.sound(SoundEvents.WOOD_BREAK, -31, 4, -82, 4.0F, 0.5F);
      }
      if (t == 300) {
         this.sound(SoundEvents.WOOL_BREAK, -31, 8, -82, 4.0F, 0.6F);
         this.surge.discard();
      }
      if (t == 320 || t == 384) {
         this.everywhere(SoundEvents.PARROT_AMBIENT, 0.25F, 1.7F);
      }
      if (t == 340 && this.foundBoat) {
         stage.prop("boat", -12, -0.9, -70, -90, 2);
      }
      if (t == 400) {
         this.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, 0, 0, -34, 2.0F, 0.6F);
         if (this.anchor != null) {
            this.anchor.state(2);
            this.anchor.passing(38);
         }
      }
      this.keep();
   }

   private double fallX, fallZ;

   private void memory(double x, double z) {
      this.fallX = x;
      this.fallZ = z;
   }

   /** Her masts, the hulk and what else stands by itself go under as the front reaches them. */
   private void under(double front) {
      if (this.masts != null && front > -18) {
         this.masts.state(ENDS);
         this.masts.passing(44);
         this.masts = null;
      }
      if (this.patience != null && front > 26) {
         this.patience.state(ENDS);
         this.patience.passing(44);
         this.patience = null;
      }
      if (this.boat != null && front > (this.arrangement == 0 ? -14 : 40)) {
         this.boat.discard();
         this.boat = null;
      }
   }

   /** On the floe: whoever steps off it is set back on it, at no cost. */
   void keep() {
      GateStage stage = this.stage();
      if (!stage.won || stage.age % 4 != 0) {
         return;
      }
      for (ServerPlayer player : stage.everyone()) {
         double x = stage.x(player.getX()), z = stage.z(player.getZ()), d = Math.hypot(x, z - GateS2Ground.LEE_Z);
         if (this.shares != null && this.taken > 0 && d > 30.6 && !player.isCreative()) {
            this.set(player, x / d * 26, 0, GateS2Ground.LEE_Z + (z - GateS2Ground.LEE_Z) / d * 26);
         }
      }
   }
}
