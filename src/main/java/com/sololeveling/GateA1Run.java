package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** One party's time in gate a1: what stands on the field, and what the field itself does (the hedges, the standards, the Last Charge, the Square). */
final class GateA1Run {
   private static final Map<GateStage, GateA1Run> ALL = new StageMap<>();
   final GateStage stage;
   private long seen;

   /** What the Marshal's great moves are measured on: its middle, half its sizes, and whether the charge runs from west to east. */
   record Field(int id, double x, double z, double wide, double deep, boolean alongX) {
      boolean has(double px, double pz, double less) {
         return this.id == 0 ? Math.hypot(px - this.x, pz - this.z) <= this.wide + 1 - less : Math.abs(px - this.x) <= this.wide - less && Math.abs(pz - this.z) <= this.deep - less;
      }
   }

   static final Field GROUND = new Field(0, 0, -22, 28, 28, false), CAMP = new Field(1, 0, 46, 32, 11, true), CROSSING = new Field(2, 0, 20, 27, 8, true);
   private static final List<Field> FIELDS = List.of(GROUND, CAMP, CROSSING);

   static final class Hedge {
      final double x, z;
      final boolean alongZ;
      FloorProp prop;
      boolean broken;

      Hedge(double x, double z, boolean alongZ) {
         this.x = x;
         this.z = z;
         this.alongZ = alongZ;
      }

      boolean near(double px, double pz, double more) {
         return Math.abs(px - this.x) <= (this.alongZ ? 1.2 : 3.2) + more && Math.abs(pz - this.z) <= (this.alongZ ? 3.2 : 1.2) + more;
      }
   }

   /** A standard driven into the ground: who planted it, and what it still does. */
   final class Standard {
      final FloorMob by;
      final boolean slate;
      final Vec3 at;
      final double ring;
      FloorProp prop;
      int left, until, strikes, age;
      boolean gone, cut;

      Standard(FloorMob by, Vec3 at, boolean slate, double ring) {
         this.by = by;
         this.at = at;
         this.slate = slate;
         this.ring = ring;
      }

      boolean stands() {
         return !this.gone && this.by.isAlive();
      }

      void end(boolean toppled) {
         if (this.gone) {
            return;
         }
         this.gone = true;
         this.cut = toppled;
         if (toppled) {
            this.prop.state(9);
            this.prop.passing(60);
            GateA1Run.this.stage.level.playSound(null, this.at.x, this.at.y, this.at.z, SoundEvents.WOOD_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 2.0F, 0.5F);
         } else {
            this.prop.discard();
         }
      }
   }

   FloorProp vigil, ranks, press, colours, towers, beacon, courier, horse, marshal;
   final List<FloorProp> walls = new ArrayList<>(), wagons = new ArrayList<>();
   final List<Hedge> hedges = new ArrayList<>();
   private final List<Standard> standards = new ArrayList<>();
   /** Those of a wave who wait outside until one falls. */
   final List<Supplier<FloorMob>> waiting = new ArrayList<>();
   private Wave wave;
   private Square square;
   /** A red gate's guest, if it is one of the pack's. */
   Mob guest;
   /** What the sky is told ({@code GateA1.clock}): 1 once the field rides, 2 at the end; eighths of a time limit gone; its whole length. */
   int unit, gone, time;
   /** Where he stood when he stopped. */
   double endX, endZ;

   private GateA1Run(GateStage stage) {
      this.stage = stage;
      this.seen = stage.level.getGameTime();
   }

   static GateA1Run of(GateStage stage) {
      GateA1Run run = ALL.get(stage);
      if (run == null) {
         long now = stage.level.getGameTime();
         ALL.values().removeIf(old -> now - old.seen > 400L || now < old.seen);
         run = new GateA1Run(stage);
         ALL.put(stage, run);
      }
      return run;
   }

   // ---------------------------------------------------------------- blocks that come and go

   /** An unseen wall, up or gone. Only air is taken, and only the wall is taken away again. */
   void barrier(int x0, int y0, int z0, int x1, int y1, int z1, boolean up) {
      for (BlockPos at : BlockPos.betweenClosed(x0, y0, z0, x1, y1, z1)) {
         BlockPos pos = this.stage.middle.offset(at);
         var state = this.stage.level.getBlockState(pos);
         if (up ? state.isAir() : state.is(Blocks.BARRIER)) {
            this.stage.level.setBlock(pos, (up ? Blocks.BARRIER : Blocks.AIR).defaultBlockState(), 2);
         }
      }
   }

   void hedge(double x, double z, boolean alongZ) {
      Hedge hedge = new Hedge(x, z, alongZ);
      hedge.prop = this.stage.prop("hedge", x, 0, z, alongZ ? 90 : 0, 0);
      this.hedges.add(hedge);
      this.block(hedge, true);
   }

   private void block(Hedge h, boolean up) {
      int a = h.alongZ ? 1 : 3, b = h.alongZ ? 3 : 1;
      this.barrier((int)h.x - a, 0, (int)h.z - b, (int)h.x + a, 1, (int)h.z + b, up);
   }

   /** It is broken for good: one shelter less. */
   void shatter(Hedge h) {
      if (h.broken) {
         return;
      }
      h.broken = true;
      h.prop.state(1);
      this.block(h, false);
      this.stage.sound(SoundEvents.WOOD_BREAK, h.x, 1, h.z, 3.0F, 0.5F);
      this.stage.sound(SoundEvents.CHAIN_BREAK, h.x, 1, h.z, 2.0F, 0.6F);
      Vec3 at = this.stage.world(h.x, 1, h.z);
      Fx.shards(this.stage.level, at.x, at.y, at.z, 40, 1.6, 0.5, 0x5A4030);
   }

   // ---------------------------------------------------------------- where he can ride

   /** The field he stands in, or null. */
   static Field field(double x, double z) {
      for (Field f : FIELDS) {
         if (f.has(x, z, 0)) {
            return f;
         }
      }
      return null;
   }

   static Field nearest(double x, double z) {
      Field best = GROUND;
      for (Field f : FIELDS) {
         if (Math.hypot(f.x - x, f.z - z) < Math.hypot(best.x - x, best.z - z)) {
            best = f;
         }
      }
      return best;
   }

   /** A lane from here, as long as the ground lets a horse go; {@link #met} is the hedge it ends at, if any. */
   double lane(double x, double z, double dx, double dz, double length) {
      this.met = null;
      double foot = GateA1Field.height(x, z);
      for (double d = 2; d < length; d += 0.5) {
         double px = x + dx * d, pz = z + dz * d;
         for (Hedge h : this.hedges) {
            if (!h.broken && h.near(px, pz, 0.8)) {
               this.met = h;
               return d;
            }
         }
         for (int side = -1; side <= 1; side++) {
            int y = GateA1Field.height(px + dz * side * 1.4, pz - dx * side * 1.4);
            if (Math.abs(y - foot) > 1.1) {
               return Math.max(3.0, d - 2.4);
            }
         }
         if (Math.abs(px) < 10 && Math.abs(pz - 21) < 3) {
            // the Press
            return Math.max(3.0, d - 2);
         }
         foot = GateA1Field.height(px, pz);
      }
      return length;
   }

   Hedge met;

   // ---------------------------------------------------------------- standards

   Standard plant(FloorMob by, Vec3 at, boolean slate, double ring, int rises, int ticks, int strikes) {
      Standard one = new Standard(by, at, slate, ring);
      one.left = rises;
      one.until = ticks;
      one.strikes = strikes;
      one.prop = this.stage.prop(slate ? "standard_slate" : "standard_red", this.stage.x(at.x), this.stage.y(at.y), this.stage.z(at.z), by.getYRot(), 1, 1.3F, slate ? 4.5F : 5.5F, (prop, hunter) -> {
         if (one.gone) {
            return;
         }
         one.strikes--;
         prop.state(prop.state() == 2 ? 3 : 2);
         this.stage.level.playSound(null, at.x, at.y + 1, at.z, SoundEvents.WOOD_HIT, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.6F);
         Fx.shards(this.stage.level, at.x, at.y + 1.4, at.z, 8, 0.2, 0.3, 0xFFF3B8);
         if (one.strikes <= 0) {
            one.end(true);
         }
      });
      this.standards.add(one);
      return one;
   }

   /** The standard under which this soldier may fall and rise again, or null. */
   Standard covering(GateA1Soldier who) {
      if (who.flag(GateA1Soldier.RISEN)) {
         return null;
      }
      for (Standard one : this.standards) {
         if (one.stands() && one.left > 0 && one.slate == who.slate() && one.by != who && Math.hypot(one.at.x - who.getX(), one.at.z - who.getZ()) <= one.ring) {
            return one;
         }
      }
      return null;
   }

   private void standards() {
      for (Standard one : List.copyOf(this.standards)) {
         if (!one.gone && (!one.by.isAlive() || ++one.age >= one.until)) {
            one.end(!one.by.isAlive());
         }
         if (one.gone) {
            this.standards.remove(one);
            continue;
         }
         if (one.age % 8 == 0) {
            DeepBoss.circle(this.stage.level, one.at.x, one.at.y + 0.12, one.at.z, one.ring, 0xC8B880, one.slate ? 40 : 24);
         }
      }
   }

   // ---------------------------------------------------------------- the Last Charge

   /** Ticks of thunder before the wave runs, and blocks it runs in one. */
   static final int THUNDER = 50;
   static final double RUNS = 0.8;

   /** Twelve riders side by side, or five where the field is narrow. */
   final class Wave {
      final Field field;
      final int riders;
      final FloorMob by;
      final Set<UUID> hit = GateA1Blows.none();
      int gaps, age;
      double lead;
      FloorProp prop;

      Wave(Field field, FloorMob by) {
         this.field = field;
         this.riders = field.id == 0 ? 12 : 5;
         this.by = by;
      }

      double across(int i) {
         return (this.field.alongX ? this.field.z : this.field.x) + (i - (this.riders - 1) / 2.0) * 5;
      }

      double front() {
         return start(this.field.id) + (this.age - THUNDER) * RUNS;
      }

      boolean missing(int i) {
         return (this.gaps & 1 << i) != 0;
      }
   }

   public static double start(int field) {
      return field == 0 ? -64 : field == 1 ? -40 : -34;
   }

   static double end(int field) {
      return field == 0 ? 14 : field == 1 ? 40 : 34;
   }

   boolean charging() {
      return this.wave != null;
   }

   Wave wave() {
      return this.wave;
   }

   /** Calls the wave over this field. Its gaps are never more than twelve blocks to the side of a hunter. */
   Wave charge(Field field, FloorMob by) {
      Wave w = new Wave(field, by);
      List<ServerPlayer> hunters = this.stage.hunters();
      int gaps = field.id == 0 && hunters.size() > 2 ? 2 : 1;
      double sum = 0;
      for (int g = 0; g < gaps; g++) {
         double side = 0;
         if (!hunters.isEmpty()) {
            ServerPlayer p = hunters.get((g * (hunters.size() - 1) + this.stage.level.random.nextInt(2)) % hunters.size());
            side = field.alongX ? this.stage.z(p.getZ()) : this.stage.x(p.getX());
         }
         int best = -1;
         double top = -1e9;
         for (int i = 0; i + 1 < w.riders; i++) {
            double mid = (w.across(i) + w.across(i + 1)) / 2, far = Math.abs(mid - side);
            boolean out = field.id == 0 && Math.abs(mid) > 20;
            double score = this.stage.level.random.nextDouble() * 4 - (out ? 60 : 0) - (far > 12 ? 20 + far : 0) - (far < 3.5 ? 5 : 0) - (w.missing(i) || w.missing(i + 1) ? 40 : 0);
            if (score > top) {
               top = score;
               best = i;
            }
         }
         w.gaps |= 1 << best | 1 << best + 1;
         sum += (w.across(best) + w.across(best + 1)) / 2;
      }
      double mid = field.alongX ? field.z : field.x, gap = sum / gaps - mid;
      w.lead = mid + (gap > 0 ? -1 : 1) * (field.id == 0 ? 9 : 4);
      // along x it is the same wave, turned a quarter: its riders then count from the south
      w.prop = this.stage.prop("wave", 0, 0, field.alongX ? field.z : 0, field.alongX ? -90 : 0, w.gaps | field.id << 12);
      this.wave = w;
      return w;
   }

   private void waves() {
      Wave w = this.wave;
      if (w == null) {
         return;
      }
      w.age++;
      Field f = w.field;
      double front = w.front(), from = start(f.id);
      if (w.age % 4 == 1 && w.age < THUNDER + 20) {
         for (int i = 0; i < w.riders; i++) {
            double c = w.across(i);
            if (!w.missing(i)) {
               this.streak(f, c, f.alongX ? f.x - f.wide : f.z - f.deep, f.alongX ? f.x + f.wide : f.z + f.deep, front, 2.2, 0xFFF3B8);
            }
         }
      }
      if (w.age % 7 == 0 || w.age > THUNDER && w.age % 3 == 0) {
         double c = w.across(this.stage.level.random.nextInt(w.riders)), at = Math.max(from, Math.min(front, end(f.id)));
         this.stage.sound(SoundEvents.SKELETON_HORSE_GALLOP_WATER, f.alongX ? at : c, 1, f.alongX ? c : at, 3.4F, 0.5F + 0.1F * this.stage.level.random.nextFloat());
      }
      if (w.age == 1) {
         this.stage.sound(SoundEvents.RAID_HORN.value(), f.alongX ? from : 0, 6, f.alongX ? f.z : from, 6.0F, 0.6F);
      }
      if (w.age < THUNDER) {
         return;
      }
      if (front > end(f.id)) {
         w.prop.discard();
         this.wave = null;
         return;
      }
      for (int i = 0; i < w.riders; i++) {
         if (w.missing(i)) {
            continue;
         }
         double c = w.across(i), px = f.alongX ? front : c, pz = f.alongX ? c : front;
         if (w.age % 2 == 0) {
            // the ground before them jumps, six ticks early
            double ahead = front + 4.8, y = GateA1Field.height(f.alongX ? ahead : c, f.alongX ? c : ahead);
            Vec3 at = this.stage.world(f.alongX ? ahead : c, y + 0.1, f.alongX ? c : ahead);
            this.stage.level.sendParticles(ParticleTypes.SPLASH, at.x, at.y, at.z, 5, 0.8, 0.1, 0.8, 0.1);
         }
         if (!f.has(px, pz, -1.5)) {
            continue;
         }
         FloorMob by = w.by;
         for (ServerPlayer p : this.stage.hunters()) {
            double x = this.stage.x(p.getX()), z = this.stage.z(p.getZ()), y = this.stage.y(p.getY()), off = Math.abs((f.alongX ? z : x) - c), to = (f.alongX ? x : z) - front;
            if (off > 2.2 || Math.abs(to) > 1.7 || y > 3.4 || y < -1.6 || w.hit.contains(p.getUUID()) || this.sheltered(f, x, z)) {
               continue;
            }
            w.hit.add(p.getUUID());
            if (Fight.hurt(p, Fight.area(by), by.power(1.4F))) {
               Fight.throwBack(p, p.getX() - (f.alongX ? 1 : 0), p.getZ() - (f.alongX ? 0 : 1), 6.0, 0.42);
               Wounds.add(p, Wounds.Kind.DENT, by, 1);
            }
         }
         GateA1Blows.cut(by, false, 0.6F, 0.6F, w.hit, e -> Math.abs(this.stage.x(e.getX()) - px) <= (f.alongX ? 1.7 : 2.2) && Math.abs(this.stage.z(e.getZ()) - pz) <= (f.alongX ? 2.2 : 1.7));
      }
   }

   /** Behind a hedge that still stands the wave parts. */
   private boolean sheltered(Field f, double x, double z) {
      for (Hedge h : this.hedges) {
         double off = f.alongX ? z - h.z : x - h.x, behind = f.alongX ? x - h.x : z - h.z;
         if (!h.broken && Math.abs(off) <= 3.2 && behind >= -0.5 && behind <= 8.5) {
            return true;
         }
      }
      return false;
   }

   private void streak(Field f, double c, double from, double to, double front, double step, int colour) {
      for (double d = Math.max(from, front) + this.stage.level.random.nextDouble() * step; d < to; d += step) {
         double x = f.alongX ? d : c, z = f.alongX ? c : d;
         if (f.has(x, z, 0)) {
            Vec3 at = this.stage.world(x, 0.2, z);
            for (int side = -1; side <= 1; side += 2) {
               DeepBoss.circle(this.stage.level, at.x + (f.alongX ? 0 : 1.9 * side), at.y, at.z + (f.alongX ? 1.9 * side : 0), 0.01, colour, 1);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Square

   /** How far its sides stand from its middle, by its age. The art asks too. */
   public static double half(float t, boolean small) {
      double wide = small ? 8 : 13, narrow = small ? 7 : 9;
      return t < 40 ? Mth.lerp(t / 40.0, wide + 9, wide) : wide + (narrow - wide) * Math.clamp((t - 40) / 100.0, 0.0, 1.0);
   }

   static final int SQUARE_ENDS = 280;

   final class Square {
      double x, z;
      boolean small;
      int age;
      final FloorProp[] sides = new FloorProp[4];
      final int[] struck = new int[4];
      final boolean[] open = new boolean[4];
      final Map<UUID, Integer> stung = new HashMap<>();
      FloorMob by;
   }

   boolean squared() {
      return this.square != null;
   }

   void square(Field f, double x, double z, FloorMob by) {
      Square s = new Square();
      s.small = f.id != 0;
      double room = s.small ? 8 : 13;
      if (f.id == 0) {
         double d = Math.hypot(x - f.x, z - f.z), most = 30 - room * 1.25;
         s.x = d > most ? f.x + (x - f.x) * most / d : x;
         s.z = d > most ? f.z + (z - f.z) * most / d : z;
      } else {
         s.x = Math.clamp(x, f.x - f.wide + room, f.x + f.wide - room);
         s.z = Math.clamp(z, f.z - Math.max(0, f.deep - room), f.z + Math.max(0, f.deep - room));
      }
      s.by = by;
      for (int k = 0; k < 4; k++) {
         s.sides[k] = this.stage.prop("square", s.x, 0, s.z, k * 90, s.small ? 2 : 1);
      }
      this.square = s;
      this.stage.sound(SoundEvents.RAID_HORN.value(), s.x, 3, s.z, 3.0F, 0.75F);
   }

   private void squares() {
      Square s = this.square;
      if (s == null) {
         return;
      }
      s.age++;
      double half = half(s.age, s.small);
      if (s.age == 40) {
         this.stage.sound(SoundEvents.SHIELD_BLOCK, s.x, 1, s.z, 3.0F, 0.5F);
      }
      if (s.age % 12 == 0 && s.age < 150) {
         this.stage.sound(SoundEvents.MUD_STEP, s.x, 1, s.z + half, 2.0F, 0.5F);
      }
      for (ServerPlayer p : this.stage.hunters()) {
         double x = this.stage.x(p.getX()) - s.x, z = this.stage.z(p.getZ()) - s.z;
         if (Math.abs(this.stage.y(p.getY())) > 3.0 || s.age < 36) {
            continue;
         }
         // a side's men stand north of the middle at turn 0 and look south
         for (int k = 0; k < 4; k++) {
            double out = k == 0 ? -z : k == 1 ? x : k == 2 ? z : -x, off = Math.abs(k % 2 == 0 ? x : z);
            if (s.open[k] || off > half + 0.6) {
               continue;
            }
            if (out > half - 3.0 && out < half + 0.7 && s.stung.getOrDefault(p.getUUID(), 0) <= s.age) {
               s.stung.put(p.getUUID(), s.age + 20);
               if (Fight.hurt(p, Fight.area(s.by), s.by.power(0.5F))) {
                  Vec3 mid = this.stage.world(s.x, 0, s.z);
                  Fight.throwBack(p, p.getX() * 2 - mid.x, p.getZ() * 2 - mid.z, 3.0, 0.22);
               }
            } else if (out >= half + 0.7 && out < half + 4.0 && p.swinging && p.swingTime == 1 && ++s.struck[k] >= 6) {
               s.open[k] = true;
               s.sides[k].state(1000 + (int)Math.round(half * 10));
               this.stage.sound(SoundEvents.SHIELD_BREAK, s.x, 1, s.z, 2.0F, 0.7F);
            }
         }
      }
      if (s.age >= SQUARE_ENDS || !s.by.isAlive()) {
         this.unsquare();
      }
   }

   private void unsquare() {
      if (this.square != null) {
         for (int k = 0; k < 4; k++) {
            if (!this.square.open[k]) {
               this.square.sides[k].state(1000 + (int)Math.round(half(this.square.age, this.square.small) * 10));
            }
            this.square.sides[k].passing(40);
         }
         this.square = null;
      }
   }

   /** Keeps the Marshal from stepping into his own pikes. */
   boolean outside(FloorMob mob) {
      return this.square != null && this.square.age > 30 && Math.max(Math.abs(this.stage.x(mob.getX()) - this.square.x), Math.abs(this.stage.z(mob.getZ()) - this.square.z)) > half(this.square.age, this.square.small) - 3.4;
   }

   Vec3 squareMiddle() {
      return this.stage.world(this.square.x, 0, this.square.z);
   }

   /** Everything of his that is under way stops: a new phase, or his end. */
   void clear() {
      this.unsquare();
      if (this.wave != null) {
         this.wave.prop.discard();
         this.wave = null;
      }
      for (Standard one : this.standards) {
         one.end(false);
      }
      this.standards.clear();
   }

   // ---------------------------------------------------------------- those who wait, and time

   /** How many are awake. A guest of the pack stands by himself and is not counted. */
   int awake() {
      return this.stage.awake() - (this.guest != null && this.guest.isAlive() ? 1 : 0);
   }

   /** Puts one down now, or keeps him outside until there is room. */
   void call(Supplier<FloorMob> one) {
      this.waiting.add(one);
   }

   <T extends GateA1Soldier> T add(int group, EntityType<T> type, double x, double y, double z, float yaw, boolean slate) {
      T mob = this.stage.add(group, type, x, y, z, yaw);
      if (mob != null) {
         mob.side(slate);
      }
      return mob;
   }

   void tick() {
      this.seen = this.stage.level.getGameTime();
      if (this.stage.won) {
         return;
      }
      while (!this.waiting.isEmpty() && this.awake() < this.stage.most()) {
         FloorMob one = this.waiting.removeFirst().get();
         if (one != null) {
            one.rouse();
         }
      }
      this.standards();
      this.waves();
      this.squares();
   }
}
