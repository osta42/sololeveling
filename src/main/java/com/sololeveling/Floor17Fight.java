package com.sololeveling;

import com.sololeveling.Floor17Mobs.Heir;
import com.sololeveling.Floor17Mobs.Ninth;
import com.sololeveling.Floor17Mobs.Page;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** One evening in the Hall of Heirs: who wakes when, four crowns, the empty plinth, and what goes on down through it. */
final class Floor17Fight {
   /** A crown: on a head, on its way over the floor, lying, in a Page's hands, gone. */
   private static final int WORN = 0, ROLLS = 1, LIES = 2, HELD = 3, GONE = 4;
   /** The crown prop's states: lying, dull; anything else is a roll ({@link #roll}). */
   static final int STILL = 0, DULL = 1;
   static final int ROLLING = 40;
   /** The chain's states: up in the shaft, coming down, being drawn up, let down for him, on through the lid, away. */
   static final int UP = 0, DOWN = 1, DRAWN = 2, TEASE = 3, THROUGH = 4, AWAY = 5, AGAIN = 6, PULLED = 7;
   /** Where a hunter must be north of for each pair to wake. */
   private static final int[] LINES = {62, 32, 2, -28};
   /** The stage's groups: VIII has one of its own, for it stays seated. */
   private static final int NINTH = 5, EIGHTH = 6;

   private static final class Pair {
      final Heir[] heirs = new Heir[2];
      final java.util.List<Heir> pages = new java.util.ArrayList<>();
      int crown = WORN, since;
      Heir runner;
      FloorProp prop;
      Vec3 at;
      boolean struck;

      boolean gone() {
         return this.awakeOrAsleep() == 0;
      }

      int awakeOrAsleep() {
         return (int)this.all().filter(Heir::isAlive).count();
      }

      java.util.stream.Stream<Heir> all() {
         return java.util.stream.Stream.concat(java.util.Arrays.stream(this.heirs), this.pages.stream()).filter(java.util.Objects::nonNull);
      }

      int awake() {
         return (int)this.all().filter(h -> h.isAlive() && !h.asleep()).count();
      }

      boolean heir() {
         return this.heirs[0].isAlive() || this.heirs[1].isAlive();
      }
   }

   private final FloorStage stage;
   private final Pair[] pairs = {new Pair(), new Pair(), new Pair(), new Pair()};
   private final FloorProp[] cloths = new FloorProp[8], candles = new FloorProp[8];
   private final Map<UUID, Heir> turns = new HashMap<>();
   private final Map<UUID, Integer> gilded = new HashMap<>();
   private FloorProp chain, lid, beam, robe;
   private Ninth ninth;
   /** The Pages who hid behind the last plinth, and how often he has called for them. */
   private final java.util.List<Heir> hidden = new java.util.ArrayList<>();
   private int called;
   private int quiet, eighth, moment = -1, end = -1, more;

   Floor17Fight(FloorStage stage) {
      this.stage = stage;
   }

   // ---------------------------------------------------------------- the beginning

   void begin() {
      this.stage.prop("hall", 0, 0, 0, 0, 0);
      for (int i = 0; i < 8; i++) {
         int[] h = Floor17Room.HEIRS[i];
         int pair = i / 2, q = h[0] < 0 ? -1 : 1;
         double g = Floor17Room.ground(h[1]);
         float yaw = q < 0 ? -90 : 90;
         Heir heir = pair < 3 ? this.stage.add(pair + 1, Floor17.CADET.get(), q * 17, g + 2, h[1], yaw) : this.stage.add(q < 0 ? 4 : EIGHTH, Floor17.PRETENDER.get(), q * 17, g + 2, h[1], yaw);
         heir.is(pair, i);
         heir.crown(q < 0);
         this.pairs[pair].heirs[q < 0 ? 0 : 1] = heir;
         this.cloths[i] = this.stage.prop("cloth" + (pair + 1), h[0], g + h[3], h[1], 0, 0);
         double w = new double[] {1.35, 1.5, 1.7, 2.1}[pair];
         this.candles[i] = this.stage.prop("candle", q * 16, g + 2 + 1.62, h[1] + q * w, 0, 0);
      }
      this.page(0, -14, 51);
      this.page(1, 14, 20);
      this.page(2, -14, -10);
      this.page(2, 14, -10);
      this.page(3, -12, -40);
      this.ninth = this.stage.add(NINTH, Floor17.NINTH.get(), 4.8, 8, -62.6, -146);
      this.ninth.is(0, -1);
      this.chain = this.stage.prop("chain", 0, Floor17Room.TOP, Floor17Room.PLINTH_Z, 0, UP);
      this.lid = this.stage.prop("lid", 0, Floor17Room.TOP, Floor17Room.PLINTH_Z, 0, 0);
      this.beam = this.stage.prop("beam", 0, Floor17Room.TOP, Floor17Room.PLINTH_Z, 0, 0);
      this.robe = this.stage.prop("robe", 5, 0, 78, 20, 0);
   }

   private void page(int pair, double x, double z) {
      double g = Floor17Room.ground(x, z);
      Heir page = this.stage.add(pair + 1, Floor17.PAGE.get(), x, g, z, x < 0 ? -90 : 90);
      page.is(pair, -1);
      this.pairs[pair].pages.add(page);
   }

   // ---------------------------------------------------------------- every tick

   void tick() {
      this.air();
      if (this.end >= 0) {
         this.end++;
         this.ending();
         return;
      }
      if (this.moment < 0) {
         if (this.chain.state() == UP && this.ninth.act() == FloorMob.WAKE) {
            // only when a picture is taken of it: the crown belongs to the bow
            this.chain.state(DOWN);
         }
         this.waking();
         for (Pair p : this.pairs) {
            this.crown(p);
         }
         boolean clear = java.util.Arrays.stream(this.pairs).allMatch(Pair::gone);
         if (clear && this.ninth.isAlive() && this.ninth.asleep() && (this.stage.past(-56) || this.quiet > 500)) {
            this.moment = 0;
         }
      } else if (this.moment < 1000) {
         this.moment();
      }
   }

   private void waking() {
      int up = 0;
      boolean single = false, any = false;
      for (Pair p : this.pairs) {
         int n = p.awake();
         any |= n > 0;
         if (n > 0) {
            up++;
            single |= p.awakeOrAsleep() <= 1;
         }
      }
      this.quiet = any ? 0 : this.quiet + 1;
      for (int i = 0; i < 4; i++) {
         Pair p = this.pairs[i];
         if (p.gone() || p.awake() > 0 || !p.pages.stream().allMatch(h -> !h.isAlive() || h.asleep()) || i == 3 && !this.pairs[3].heirs[0].isAlive()) {
            continue;
         }
         boolean near = this.stage.past(LINES[i]) || this.stage.near(-17, Floor17Room.BAYS[i][2], 12) || this.stage.near(17, Floor17Room.BAYS[i][2], 12);
         if (near && (up < 2 || up == 2 && single) || this.quiet > 500 && this.stage.past(70)) {
            this.stage.wake(i + 1);
            this.quiet = 0;
            up++;
            // for a party one more to serve them
            if ((i == 1 || i == 3) && this.stage.hunters().size() >= 3 && (this.more & 1 << i) == 0) {
               this.more |= 1 << i;
               this.page(i, i == 1 ? -14 : 12, i == 1 ? 20 : -40);
               p.pages.get(p.pages.size() - 1).rouse();
            }
         }
      }
      // the eighth sits and watches, until the seventh is at half
      Heir seventh = this.pairs[3].heirs[0], eighth = this.pairs[3].heirs[1];
      if (eighth.isAlive() && eighth.asleep()) {
         if (seventh.isAlive() && !seventh.asleep()) {
            this.eighth++;
         }
         if (!seventh.isAlive() || seventh.getHealth() < seventh.getMaxHealth() / 2 || this.eighth > 500) {
            eighth.rouse();
         }
      }
   }

   /** Struck from behind in its sleep: half its health, once for each pair, and only if nobody of it is awake. */
   void ambush(Heir heir) {
      if (heir instanceof Ninth || heir.serves) {
         return;
      }
      Pair p = this.pairs[heir.pair];
      if (!p.struck && p.awake() == 0) {
         p.struck = true;
         heir.setHealth(heir.getMaxHealth() / 2);
      }
   }

   /** Against one hunter they take turns, 20 ticks between two of them. */
   boolean turn(Heir heir, ServerPlayer hunter) {
      Heir last = this.turns.get(hunter.getUUID());
      if (last != null && last != heir && (last.striking() || last.isAlive() && this.stage.age - last.ended < 20)) {
         return false;
      }
      this.turns.put(hunter.getUUID(), heir);
      return true;
   }

   // ---------------------------------------------------------------- the crowns

   boolean worn(int pair) {
      return this.pairs[pair].all().anyMatch(h -> h.isAlive() && h.crowned());
   }

   /** The heir a Page stands behind. */
   Heir master(Heir page) {
      if (page.serves) {
         return this.ninth.isAlive() ? this.ninth : null;
      }
      Heir best = null;
      for (Heir h : this.pairs[page.pair].heirs) {
         if (h != null && h.isAlive() && (best == null || h.distanceToSqr(page) < best.distanceToSqr(page))) {
            best = h;
         }
      }
      return best;
   }

   /** One of them is down. */
   void fell(Heir heir) {
      if (heir instanceof Ninth) {
         // they do not outlive him
         this.stage.after(16, () -> {
            for (Heir page : this.hidden) {
               if (page.isAlive()) {
                  page.roomHurt(page.getMaxHealth() * 4);
               }
            }
         });
         return;
      }
      if (heir.serves) {
         return;
      }
      Pair p = this.pairs[heir.pair];
      if (heir.crowned() || heir.flag(Floor17Mobs.CARRY)) {
         heir.crown(false);
         this.spring(p, heir);
      }
      if (p.runner == heir) {
         p.runner = null;
      }
      if (heir.seat >= 0) {
         int i = heir.seat;
         int[] h = Floor17Room.HEIRS[i];
         double g = Floor17Room.ground(h[1]);
         this.stage.after(20, () -> {
            this.cloths[i].state(1);
            this.candles[i].state(1);
            this.stage.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), h[0], g + h[3] + h[4], h[1], 2.4F, 0.4F);
            this.stage.sound(SoundEvents.PHANTOM_FLAP, h[0], g + h[3] + h[4] / 2.0, h[1], 2.0F, 0.4F);
         });
      }
   }

   /** The crown springs off and rolls south, back the way the hunter came, to a place that anyone can walk to. */
   private void spring(Pair p, Heir from) {
      double x = this.stage.x(from.getX()), y = this.stage.y(from.getY()), z = this.stage.z(from.getZ());
      double tx = Math.abs(x) > 36 ? x : Math.clamp(x, -2, 2), tz = z;
      boolean found = false;
      for (double far = 14; far >= 4 && !found; far -= 1) {
         tz = Math.min(71, z + far);
         found = this.free(tx, tz);
      }
      for (int i = 0; i < 40 && !found; i++) {
         // no way down the hall: the nearest free floor to where its wearer stood
         double a = i * 2.4, r = i * 0.15;
         tx = x + Math.cos(a) * r;
         tz = z + Math.sin(a) * r;
         found = this.free(tx, tz);
      }
      if (!found) {
         tx = Math.clamp(x, -2, 2);
         tz = Math.clamp(z, -58, 70);
      }
      double g = Floor17Room.ground(tx, tz);
      p.at = this.stage.world(tx, g, tz);
      p.crown = ROLLS;
      p.since = this.stage.age;
      p.runner = null;
      int state = 2 | bits((x - tx) * 4) << 2 | bits((z - tz) * 4) << 10 | bits((y - g) * 4) << 18 | 1 << 26;
      p.prop = this.stage.prop("crown" + (from.pair + 1), tx, g, tz, 0, state, 1.3F, 1.0F, (prop, hunter) -> this.dull(p, true));
      this.stage.sound(SoundEvents.BELL_BLOCK, x, y + 1, z, 0.8F, 1.8F);
      // it rings on every step, and then faster and faster, like a coin
      double fx = x, fz = z, lx = tx, lz = tz;
      for (int t : new int[] {5, 10, 15, 20, 24, 28, 31, 33, 35, 36, 37, 38}) {
         this.stage.after(t, () -> {
            double k = rolled(t);
            this.stage.sound(SoundEvents.CHAIN_STEP, fx + (lx - fx) * k, g + 0.5, fz + (lz - fz) * k, 1.2F, 1.5F + t * 0.01F);
            this.stage.sound(SoundEvents.BELL_BLOCK, fx + (lx - fx) * k, g + 0.5, fz + (lz - fz) * k, 0.35F, 1.8F);
         });
      }
   }

   private static int bits(double v) {
      return Math.clamp((int)Math.round(v), -127, 127) + 128;
   }

   /** How far along its way a rolling crown is: quick at first. */
   static double rolled(double t) {
      double k = Math.clamp(t / 34, 0, 1);
      return 1 - (1 - k) * (1 - k);
   }

   /** Firm floor, room for a child to stand over it, and inside the hall. */
   private boolean free(double x, double z) {
      if (z > 71 || z < -90 || Math.abs(x) > 47) {
         return false;
      }
      double g = Floor17Room.ground(x, z);
      Vec3 at = this.stage.world(x, g, z);
      return this.stage.level.noCollision(new AABB(at.x - 0.45, at.y + 0.05, at.z - 0.45, at.x + 0.45, at.y + 1.6, at.z + 0.45))
         && !this.stage.level.getBlockState(BlockPos.containing(at.x, at.y - 0.3, at.z)).getCollisionShape(this.stage.level, BlockPos.containing(at.x, at.y - 0.3, at.z)).isEmpty();
   }

   /** A place in the world where one of them can stand. */
   boolean roomy(Vec3 at) {
      return this.free(this.stage.x(at.x), this.stage.z(at.z));
   }

   // ---------------------------------------------------------------- the Ninth's orders

   private java.util.List<Heir> attending() {
      return this.hidden.stream().filter(Heir::isAlive).toList();
   }

   /** Whether an order of his would come to anything: somebody is there, or may still be called. Twice in a fight, no more. */
   boolean obeyed() {
      return this.called < 2 || !this.attending().isEmpty();
   }

   /** Out from behind the last plinth, if nobody is there: two, and a third for a party. */
   void attend() {
      if (this.called >= 2 || !this.attending().isEmpty()) {
         return;
      }
      this.called++;
      int many = this.stage.hunters().size() >= 3 ? 3 : 2;
      double[][] at = {{-7.6, -90}, {7.6, -90}, {0, -93}};
      for (int i = 0; i < many; i++) {
         double g = Floor17Room.ground(at[i][0], at[i][1]);
         Heir page = this.stage.add(NINTH, Floor17.PAGE.get(), at[i][0], g, at[i][1], 0);
         if (page != null) {
            page.serves = true;
            page.is(i, -1);
            page.rouse();
            this.hidden.add(page);
         }
      }
   }

   /** Each to a hunter of its own, the farthest first. */
   void split() {
      java.util.List<ServerPlayer> hunters = new java.util.ArrayList<>(this.stage.hunters());
      if (hunters.isEmpty()) {
         return;
      }
      hunters.sort(java.util.Comparator.comparingDouble(p -> -p.distanceToSqr(this.ninth)));
      int i = 0;
      for (Heir page : this.attending()) {
         page.told(hunters.get(i++ % hunters.size()), 240);
      }
   }

   private void crown(Pair p) {
      if (p.crown == ROLLS && this.stage.age - p.since >= ROLLING) {
         p.crown = LIES;
         p.since = this.stage.age;
         p.prop.state(STILL);
      }
      if (p.crown == LIES) {
         if (p.gone()) {
            this.dull(p, false);
         } else if (this.stage.age - p.since > 400 && (p.runner == null || p.runner.act() != Floor17Mobs.LIFT) || this.stage.age - p.since > 700) {
            this.dull(p, false);
         } else if ((p.runner == null || !p.runner.isAlive()) && this.stage.age % 10 == 0) {
            p.runner = null;
            for (Heir h : p.pages) {
               p.runner = this.nearer(p, h, p.runner);
            }
            if (p.runner == null) {
               for (Heir h : p.heirs) {
                  p.runner = this.nearer(p, h, p.runner);
               }
            }
         }
      } else if (p.crown == HELD) {
         Heir page = p.runner;
         if (page == null || !page.isAlive()) {
            // it fell with it, and rolls again; if not, it is nobody's
            if (p.crown == HELD) {
               p.crown = GONE;
            }
         } else if (page.act() == FloorMob.REST && (this.stage.age - p.since > 300 || this.master(page) == null)) {
            this.don(p, page);
         }
      }
   }

   private Heir nearer(Pair p, Heir h, Heir best) {
      if (h == null || !h.isAlive() || h.asleep()) {
         return best;
      }
      return best == null || h.distanceToSqr(p.at) < best.distanceToSqr(p.at) ? h : best;
   }

   /** What this one has to do about a crown: true while it is busy with that. */
   boolean errand(Heir h) {
      if (h instanceof Ninth || h.serves) {
         return false;
      }
      Pair p = this.pairs[h.pair];
      if (p.runner != h) {
         return false;
      }
      if (p.crown == LIES) {
         double d = Math.hypot(h.getX() - p.at.x, h.getZ() - p.at.z);
         if (d < 1.5 && Math.abs(h.getY() - p.at.y) < 1.6) {
            h.getNavigation().stop();
            h.act(Floor17Mobs.LIFT);
         } else if (h.tickCount % 8 == 0 || h.getNavigation().isDone()) {
            h.getNavigation().moveTo(p.at.x, p.at.y, p.at.z, h instanceof Page ? 1.0 : 1.35);
         }
         return true;
      }
      if (p.crown == HELD) {
         Heir to = this.master(h);
         if (to == null) {
            this.don(p, h);
         } else if (h.distanceToSqr(to) < 3.0 * 3.0) {
            h.getNavigation().stop();
            h.face(to.getX(), to.getZ(), 40.0F);
            h.act(Floor17Mobs.GIVE);
         } else if (h.tickCount % 8 == 0 || h.getNavigation().isDone()) {
            h.getNavigation().moveTo(to, 0.95);
         }
         return true;
      }
      return false;
   }

   /** It has the crown off the floor. */
   void lifted(Heir h) {
      Pair p = this.pairs[h.pair];
      if (p.crown != LIES) {
         return;
      }
      if (p.prop != null) {
         p.prop.discard();
         p.prop = null;
      }
      p.since = this.stage.age;
      if (h instanceof Page && this.master(h) != null) {
         p.crown = HELD;
         p.runner = h;
         h.flag(Floor17Mobs.CARRY, true);
      } else {
         this.don(p, h);
      }
   }

   /** The Page has knelt and held it up. */
   void given(Heir page) {
      Pair p = this.pairs[page.pair];
      Heir to = this.master(page);
      if (p.crown != HELD || p.runner != page) {
         return;
      }
      if (to == null || to.distanceToSqr(page) > 6.0 * 6.0) {
         return;
      }
      page.flag(Floor17Mobs.CARRY, false);
      p.crown = WORN;
      p.runner = null;
      if (to.asleep()) {
         to.rouse();
         to.crown(true);
      } else if (to.act() == FloorMob.REST) {
         to.crown(true);
         to.act(Floor17Mobs.DON);
      } else {
         to.crown(true);
      }
   }

   private void don(Pair p, Heir h) {
      h.crown(true);
      p.crown = WORN;
      p.runner = null;
      h.act(Floor17Mobs.DON);
   }

   /** A blow or a hand on it: it spins flat, sinks with a clap, and nobody will touch it again. */
   private void dull(Pair p, boolean struck) {
      if (p.crown != LIES && p.crown != ROLLS || p.prop == null) {
         return;
      }
      p.crown = GONE;
      if (p.runner != null && p.runner.isAlive() && p.runner.act() == Floor17Mobs.LIFT) {
         p.runner.done(20);
      }
      p.runner = null;
      p.prop.state(DULL);
      p.prop.passing(120);
      p.prop = null;
      double x = this.stage.x(p.at.x), y = this.stage.y(p.at.y), z = this.stage.z(p.at.z);
      this.stage.sound(SoundEvents.CHAIN_PLACE, x, y, z, 1.4F, 0.6F);
      if (struck) {
         this.stage.sound(SoundEvents.BELL_BLOCK, x, y, z, 1.0F, 0.6F);
         Fx.shards(this.stage.level, p.at.x, p.at.y + 0.4, p.at.z, 14, 0.4, 0.3, Floor17Mobs.GOLD);
      }
   }

   // ---------------------------------------------------------------- the moment

   private void moment() {
      int t = this.moment++;
      if (!this.ninth.isAlive()) {
         this.moment = 1000;
         return;
      }
      if (t == 0) {
         this.chain.state(DOWN);
      }
      if (t < 150 && t % 9 == 0) {
         this.stage.sound(SoundEvents.CHAIN_STEP, 0, 50 - Math.min(1, t / 130.0) * 32, Floor17Room.PLINTH_Z, 2.2F, 0.6F);
      }
      if (t == 130) {
         this.stage.sound(SoundEvents.TRIPWIRE_CLICK_ON, 0, 18, Floor17Room.PLINTH_Z, 1.6F, 0.7F);
      }
      if (t == 150) {
         this.ninth.rouse();
      }
      if (t >= 150 && t < 182 && t % 3 == 0) {
         this.stage.sound(SoundEvents.CHAIN_STEP, Math.sin(t * 0.2) * 9, 9, Floor17Room.PLINTH_Z + Math.cos(t * 0.2) * 9, 1.6F, 1.7F);
      }
      if (t == 182) {
         this.stage.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 4.8, 10, -62.6, 1.6F, 0.5F);
      }
      if (t == 248) {
         this.stage.sound(SoundEvents.BONE_BLOCK_STEP, 4.8, 12, -62.6, 1.4F, 0.5F);
      }
      boolean climbs = this.onPlinth() || this.stage.everyone().stream().anyMatch(p -> this.stage.y(p.getY()) > 9.5 && Math.abs(this.stage.x(p.getX())) < 4 && this.stage.z(p.getZ()) < -65);
      if (this.chain.state() == DOWN && (t >= 260 || climbs)) {
         this.chain.state(DRAWN);
         this.stage.sound(SoundEvents.CHAIN_BREAK, 0, 20, Floor17Room.PLINTH_Z, 1.8F, 0.6F);
      }
      if (t >= 260) {
         this.moment = 1000;
         this.stage.sound(SoundEvents.NOTE_BLOCK_BASS.value(), 0, 12, -66, 3.0F, 0.5F);
      }
   }

   /** He stands under it and reaches: down it comes, and is drawn up again. */
   void tease(boolean down) {
      this.chain.state(down ? TEASE : PULLED);
      this.stage.sound(down ? SoundEvents.CHAIN_PLACE : SoundEvents.CHAIN_BREAK, 0, 22, Floor17Room.PLINTH_Z, 1.8F, 0.6F);
   }

   void gild(ServerPlayer hunter) {
      this.gilded.put(hunter.getUUID(), this.stage.age + 60);
   }

   private boolean onPlinth() {
      return this.stage.everyone().stream().anyMatch(p -> Math.hypot(this.stage.x(p.getX()), this.stage.z(p.getZ()) - Floor17Room.PLINTH_Z) < 5 && this.stage.y(p.getY()) > 14);
   }

   // ---------------------------------------------------------------- the end

   void won() {
      this.end = 0;
      this.robe.discard();
      if (this.chain.state() == TEASE) {
         this.tease(false);
      }
      for (Pair p : this.pairs) {
         this.dull(p, false);
      }
      for (int i = 0; i < 8; i++) {
         // in the count of the test nobody dies, they are only gone
         if (this.cloths[i].state() == 0 && !this.pairs[i / 2].heirs[i % 2].isAlive()) {
            int k = i;
            this.stage.after(20 + 6 * i, () -> {
               if (this.cloths[k].state() == 0) {
                  this.cloths[k].state(1);
                  this.candles[k].state(1);
               }
            });
         }
      }
   }

   private void ending() {
      int t = this.end;
      if (t == 100) {
         this.chain.state(this.chain.state() == UP ? DOWN : AGAIN);
      }
      if (t > 100 && t < 230 && t % 9 == 0) {
         this.stage.sound(SoundEvents.CHAIN_STEP, 0, 50 - (t - 100) / 130.0 * 32, Floor17Room.PLINTH_Z, 2.0F, 0.6F);
      }
      if (t == 230) {
         this.stage.sound(SoundEvents.TRIPWIRE_CLICK_ON, 0, 18, Floor17Room.PLINTH_Z, 1.6F, 0.7F);
      }
      if (t < 260) {
         return;
      }
      if (t == 260 && this.onPlinth()) {
         // it hangs a hand's breadth over their head, and waits as long as they stand there
         this.end = 259;
         return;
      }
      int s = t - 260;
      if (s == 30) {
         this.lid.state(1);
         this.stage.sound(SoundEvents.COPPER_TRAPDOOR_OPEN, 0, 15, Floor17Room.PLINTH_Z, 1.6F, 0.6F);
      }
      if (s == 42) {
         this.chain.state(THROUGH);
      }
      if (s > 42 && s < 190 && s % 9 == 0) {
         this.stage.sound(SoundEvents.CHAIN_STEP, 0, 15, Floor17Room.PLINTH_Z, 1.8F - (s - 42) * 0.01F, 0.6F);
      }
      if (s == 200) {
         this.chain.state(AWAY);
         this.lid.state(2);
         this.beam.state(1);
         this.stage.sound(SoundEvents.COPPER_TRAPDOOR_CLOSE, 0, 15, Floor17Room.PLINTH_Z, 1.6F, 0.6F);
      }
      if (s == 230) {
         this.stage.sound(SoundEvents.WARDEN_AMBIENT, 0, 10, Floor17Room.PLINTH_Z, 0.8F, 0.5F);
      }
   }

   // ---------------------------------------------------------------- air and sound

   private void air() {
      int age = this.stage.age;
      this.gilded.values().removeIf(until -> until < age);
      if (age % 4 == 0 && !this.gilded.isEmpty()) {
         for (ServerPlayer p : this.stage.hunters()) {
            if (this.gilded.containsKey(p.getUUID())) {
               Fx.motes(this.stage.level, p.getX(), p.getY() + 1, p.getZ(), 4, 0.4, 0.02, Floor17Mobs.GOLD);
            }
         }
      }
      boolean hush = this.moment >= 0 && this.moment < 1000;
      if (!hush && !this.stage.won && age % 90 == 0) {
         // a full room, waiting, a long way off
         this.stage.sound(SoundEvents.VILLAGER_AMBIENT, (age / 90 % 3 - 1) * 18, 14, 40 - age / 90 % 5 * 22, 0.35F, 0.5F);
      }
      if (hush || this.stage.won && this.chain.state() == AWAY) {
         return;
      }
      // one low string from the third pair on, a second with the fourth, three in three-four time for the ninth
      boolean third = this.pairs[2].awake() > 0, fourth = this.pairs[3].awake() > 0, last = this.ninth.isAlive() && !this.ninth.asleep() || this.stage.won;
      if (third || fourth || last) {
         int beat = last ? 14 : 24;
         if (age % beat == 0) {
            int n = age / beat % 12;
            float[] low = {0.53F, 0.53F, 0.47F, 0.42F};
            for (ServerPlayer p : this.stage.everyone()) {
               if (n % 3 == 0) {
                  p.playNotifySound(SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), net.minecraft.sounds.SoundSource.MUSIC, 0.35F, low[n / 3]);
               } else if ((fourth || last) && !this.stage.won) {
                  p.playNotifySound(SoundEvents.NOTE_BLOCK_HARP.value(), net.minecraft.sounds.SoundSource.MUSIC, 0.25F, low[n / 3] * (n % 3 == 1 ? 1.19F : 1.5F));
               }
            }
         }
      }
   }
}
