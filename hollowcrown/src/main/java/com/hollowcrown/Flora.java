package com.hollowcrown;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

/**
 * What grows and lies on the open ash, beyond the dark forest range (docs/overhaul/outer/ash-flora.md). The ash is
 * cut into squares of CELL blocks; a square holds one group of things that belong together, or nothing, and what the
 * group is follows from the land it lies in (Waste.lands). Within a group every piece looks for its own right place:
 * trees behind the ridge, driftwood along the channel, trunks thrown away from the crater. A group is a pure function
 * of its square, so neighbouring chunks agree and every world gets the same land. No game classes. The shapes are
 * WasteShapes'; the range's own trees are RangeFlora's, the valley's ValleyFlora's.
 */
public final class Flora {
   private Flora() {
   }

   /** The valley's woods as they were before its overhaul: the land's old swells near the mountains still read this number. */
   public static double woods(int x, int z) {
      double r = Math.sqrt((double) x * x + (double) z * z);
      double w = 0.8 * Terrain.fbm(x / 330.0, z / 330.0, 95, 2) + 0.2 * Terrain.fbm(x / 70.0, z / 70.0, 93, 2) + 0.1;
      w += 0.3 * Terrain.smooth(770, 940, r);
      if (r < Region.RANGE_INNER + 80) {
         double wet = 1 - Terrain.smooth(10, 95, Terrain.shore(x, z));
         if (wet > 0) {
            w -= 0.6 * wet * Terrain.smooth(-0.35, 0.1, Terrain.noise(x / 210.0, z / 210.0, 96));
         }
      }
      for (int[] ring : Terrain.RINGS) {
         w -= 0.6 * (1 - Terrain.smooth(26, 64, Math.hypot(x - ring[0], z - ring[1]))); // the standing stones stand in the open
      }
      return w;
   }

   /** Above about 0.3 a wood stood on the castle's own meadow; the pictures read this number. */
   public static double castleWood(int x, int z) {
      return Terrain.noise(x / 52.0, z / 52.0, 430);
   }

   // ---- the open ash ----

   /** The side of a square that holds one group. */
   static final int CELL = 104;
   /** How far a group's blocks may lie outside its square. */
   private static final int OVER = 30;
   /** How many squares in a hundred hold a group, by land (Waste.DUNES and so on). The rest is open ground. */
   private static final int[] FILLED = {46, 82, 72, 78, 30, 74};
   private static final double TURN = Math.PI * 2;
   private static final Waste.Site GIANTS = Waste.site("petrified-giants");

   /** One thing set down: a shape with its foot at x, y, z. */
   private record Piece(Trees.Shape shape, int x, int y, int z) {
   }

   /** Ash blown against something: `high` blocks deep at x, z, running out `west` blocks to windward and `wide` to each side. */
   private record Drift(double x, double z, double high, double west, double wide) {
      double at(int px, int pz) {
         double u = px - this.x, v = (pz - this.z) / this.wide;
         double along = u < 0 ? 1 + u / this.west : 1 - u / (0.35 * this.west + 1.5);
         if (along <= 0 || Math.abs(v) >= 1) {
            return 0;
         }
         double across = 1 - v * v;
         return this.high * along * along * (3 - 2 * along) * across * across;
      }
   }

   private record Group(List<Piece> pieces, List<Drift> drifts) {
   }

   /** Groups made lately. The land is made in neighbouring chunks, which ask for the same squares again and again. */
   private static final ConcurrentHashMap<Long, Group> MADE = new ConcurrentHashMap<>();

   static void place(Land.Ground ground, Land.Sink sink) {
      if (Math.hypot(ground.x0 + 8, ground.z0 + 8) < Region.RANGE_OUTER - 120) {
         return;
      }
      List<Group> groups = new ArrayList<>();
      for (int cx = Math.floorDiv(ground.x0 - OVER, CELL); cx <= Math.floorDiv(ground.x0 + 15 + OVER, CELL); cx++) {
         for (int cz = Math.floorDiv(ground.z0 - OVER, CELL); cz <= Math.floorDiv(ground.z0 + 15 + OVER, CELL); cz++) {
            groups.add(group(cx, cz));
         }
      }
      // the drifts first: what stands in them is then buried by them
      for (Group g : groups) {
         for (Drift d : g.drifts) {
            drift(ground, sink, d);
         }
      }
      for (Group g : groups) {
         for (Piece p : g.pieces) {
            Trees.Shape s = p.shape;
            if (p.x + s.reach < ground.x0 || p.x - s.reach > ground.x0 + 15 || p.z + s.reach < ground.z0 || p.z - s.reach > ground.z0 + 15) {
               continue;
            }
            for (int i = 0; i < s.x.length; i++) {
               int x = p.x + s.x[i], z = p.z + s.z[i];
               if (ground.inChunk(x, z) && s.mat[i] != Mat.AIR) {
                  sink.add(x, p.y + s.y[i], z, s.mat[i]);
               }
            }
         }
      }
   }

   private static void drift(Land.Ground ground, Land.Sink sink, Drift d) {
      int x0 = Math.max(ground.x0, (int) (d.x - d.west)), x1 = Math.min(ground.x0 + 15, (int) (d.x + 0.35 * d.west + 2));
      int z0 = Math.max(ground.z0, (int) (d.z - d.wide)), z1 = Math.min(ground.z0 + 15, (int) (d.z + d.wide + 1));
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            double deep = d.at(x, z);
            if (deep < 0.06) {
               continue;
            }
            // the same true height the loose ash is laid by (WasteGround.layers), raised by the drift
            double s = Terrain.exact(x, z) + 0.5 + deep;
            int top = (int) Math.floor(s), thin = Math.min(7, (int) ((s - top) * 8));
            for (int y = ground.at(x, z) + 1; y <= top; y++) {
               sink.set(x, y, z, Mat.ASH);
            }
            if (thin > 0) {
               sink.set(x, top + 1, z, Mat.of(Mat.ASH_LAYERS, thin));
            }
         }
      }
   }

   /** True if one of this land's own things stands within `more` blocks of x, z. For whatever else is set on the ash. */
   static boolean stands(int x, int z, int more) {
      int far = OVER + more;
      for (int cx = Math.floorDiv(x - far, CELL); cx <= Math.floorDiv(x + far, CELL); cx++) {
         for (int cz = Math.floorDiv(z - far, CELL); cz <= Math.floorDiv(z + far, CELL); cz++) {
            for (Piece p : group(cx, cz).pieces) {
               int r = p.shape.reach + more;
               if (Math.abs(p.x - x) <= r && Math.abs(p.z - z) <= r) {
                  return true;
               }
            }
         }
      }
      return false;
   }

   private static Group group(int cx, int cz) {
      long key = (long) cx << 32 | cz & 0xFFFFFFFFL;
      Group g = MADE.get(key);
      if (g == null) {
         g = new Maker(cx, cz).make();
         if (MADE.size() > 160) {
            MADE.clear();
         }
         MADE.put(key, g);
      }
      return g;
   }

   /** Names of what stands in a square and where, for the tools: "kind x z". */
   static List<String> list(int cx, int cz) {
      Maker m = new Maker(cx, cz);
      m.make();
      return m.names;
   }

   /** Makes one square's group. */
   private static final class Maker {
      final Random rnd;
      /** The group's middle. */
      final int x, z;
      final List<Piece> pieces = new ArrayList<>();
      final List<Drift> drifts = new ArrayList<>();
      final List<String> names = new ArrayList<>();
      /** Where things stand and how much room each takes. */
      private final List<double[]> taken = new ArrayList<>();

      Maker(int cx, int cz) {
         this.rnd = new Random(Terrain.hash(cx, cz, 510) * 7919L + 13);
         this.x = cx * CELL + 20 + this.rnd.nextInt(CELL - 40);
         this.z = cz * CELL + 20 + this.rnd.nextInt(CELL - 40);
      }

      double r(double from, double to) {
         return from + (to - from) * this.rnd.nextDouble();
      }

      boolean chance(double p) {
         return this.rnd.nextDouble() < p;
      }

      Group make() {
         double r = Math.hypot(this.x, this.z);
         if (r > Region.RANGE_OUTER - 60 && r < Region.FOG_WALL - 24) {
            // near a border the two lands share the squares between them
            double[] lands = Waste.lands(this.x, this.z);
            double u = this.rnd.nextDouble();
            int land = 0;
            while (land < Waste.KINDS - 1 && (u -= lands[land]) > 0) {
               land++;
            }
            if (this.rnd.nextInt(100) < FILLED[land]) {
               switch (land) {
                  case Waste.DUNES -> this.dunes();
                  case Waste.RIDGES -> this.ridges();
                  case Waste.CHANNELS -> this.channels();
                  case Waste.CRATERS -> this.craters();
                  case Waste.FLATS -> this.flats();
                  default -> this.buried();
               }
            }
         }
         return new Group(List.copyOf(this.pieces), List.copyOf(this.drifts));
      }

      // ---- finding a place ----

      int h(double px, double pz) {
         return Terrain.height((int) Math.round(px), (int) Math.round(pz));
      }

      /** Free ground for something `reach` wide: on the ash, off the roads, camps, places and its own neighbours. */
      boolean free(int px, int pz, double reach, double room) {
         double r = Math.hypot(px, pz);
         int all = (int) Math.ceil(reach);
         if (r > Region.FOG_WALL - 14 - all || !Range.ash(px, pz, r) || Terrain.trail(px, pz) < 8 + reach || RingLine.way(px, pz) < 8 + reach || Camps.near(px, pz, all + 9) || Waste.near(px, pz, all + 6)) {
            return false;
         }
         // the stone giants stand alone: bare ash round them, so their outline is clean from the road
         if (Math.hypot(px - GIANTS.x(), pz - GIANTS.z()) < GIANTS.reach() + 25 + all) {
            return false;
         }
         for (Camps.Sign s : Camps.SIGNS) {
            if (Math.max(Math.abs(px - s.x()), Math.abs(pz - s.z())) < all + 5) {
               return false;
            }
         }
         for (double[] t : this.taken) {
            if (Math.hypot(px - t[0], pz - t[1]) < t[2] + room) {
               return false;
            }
         }
         return true;
      }

      private interface Score {
         double of(int px, int pz);
      }

      /** The best of `tries` free spots within `round` of cx, cz, or null. */
      int[] seek(double cx, double cz, double round, int tries, double reach, double room, Score score) {
         int[] best = null;
         double top = -1e9;
         for (int i = 0; i < tries; i++) {
            double a = this.rnd.nextDouble() * TURN, d = round * Math.sqrt(this.rnd.nextDouble());
            int px = (int) Math.round(cx + Math.cos(a) * d), pz = (int) Math.round(cz + Math.sin(a) * d);
            double s = score.of(px, pz);
            if (s > top && this.free(px, pz, reach, room)) {
               top = s;
               best = new int[] {px, pz};
            }
         }
         return best;
      }

      /** How far a column stands above the ground round it: below 0 in a trough. */
      double crest(int px, int pz, int far) {
         return this.h(px, pz) - (this.h(px + far, pz) + this.h(px - far, pz) + this.h(px, pz + far) + this.h(px, pz - far)) / 4.0;
      }

      /** Sheltered from the west wind: the ground stands higher to the west than to the east. */
      double lee(int px, int pz) {
         return this.h(px - 12, pz) - this.h(px + 8, pz) + 0.5 * (this.h(px - 5, pz) - this.h(px, pz));
      }

      private interface Form {
         Trees.Shape make(Random rnd, WasteShapes.Lie lie);
      }

      /** Sets a shape down at px, pz, `sunk` blocks deep. It must not reach over a road, a camp or a place. */
      boolean put(String name, int px, int pz, int sunk, double room, Form form) {
         int y = Terrain.height(px, pz);
         Trees.Shape shape = form.make(new Random(this.rnd.nextLong()), (dx, dz) -> Terrain.height(px + dx, pz + dz) - y + sunk);
         // a group's middle keeps 20 blocks inside its square; what would still reach too far is left out
         int far = shape.reach;
         if (!this.free(px, pz, far, 0) || this.outside(px, pz, far)) {
            return false;
         }
         this.pieces.add(new Piece(shape, px, y + 1 - sunk, pz));
         this.taken.add(new double[] {px, pz, room});
         this.names.add(name + " " + px + " " + pz);
         return true;
      }

      private boolean outside(int px, int pz, int far) {
         int cx = Math.floorDiv(this.x, CELL) * CELL, cz = Math.floorDiv(this.z, CELL) * CELL;
         return px - far < cx - OVER || px + far > cx + CELL + OVER || pz - far < cz - OVER || pz + far > cz + CELL + OVER;
      }

      void drift(double px, double pz, double high, double west, double wide) {
         if (!this.outside((int) px, (int) pz, (int) Math.ceil(Math.max(west, wide))) && Math.min(Terrain.trail((int) px, (int) pz), RingLine.way(px, pz)) > 4 + Math.max(west, wide)) {
            this.drifts.add(new Drift(px, pz, high, west, wide));
         }
      }

      // ---- dunes: a few things, half buried, ash piled on their west side ----

      void dunes() {
         double u = this.rnd.nextDouble();
         if (u < 0.44) {
            // a reef of rock breaking through in a trough: fins one behind the other, all on one strike
            double strike = Math.PI / 2 + this.r(-0.45, 0.45);
            int[] at = this.seek(this.x, this.z, 26, 14, 13, 0, (px, pz) -> -this.crest(px, pz, 22));
            int n = 1 + this.rnd.nextInt(3);
            for (int i = 0; at != null && i < n; i++) {
               double big = i == 0 ? 1 : this.r(0.45, 0.7), half = 8 * big + this.r(0, 2), high = 9 * big + this.r(0, 2.5);
               int px = (int) Math.round(at[0] + (i == 0 ? 0 : Math.cos(strike) * (i == 1 ? 15 : -14)) + (i == 0 ? 0 : this.r(-4, 4)));
               int pz = (int) Math.round(at[1] + (i == 0 ? 0 : Math.sin(strike) * (i == 1 ? 15 : -14)));
               WasteShapes.Rock rock = WasteShapes.WORN;
               if (this.put("fin", px, pz, 0, half * 0.8, (k, lie) -> WasteShapes.fin(k, lie, rock, half, high, strike))) {
                  this.drift(px - 1, pz, high * 0.42, 8 + high * 1.1, half * 1.15);
               }
            }
         } else if (u < 0.82) {
            // trunks lying up out of the ash, pointing much the same way, or only the crown of a drowned tree
            double az = this.r(-0.5, 0.5) + (this.chance(0.5) ? 0 : 0.9);
            int n = 1 + this.rnd.nextInt(3);
            for (int i = 0; i < n; i++) {
               int[] at = this.seek(this.x, this.z, 24, 8, 9, 13, (px, pz) -> this.crest(px, pz, 16) * 0.3);
               if (at == null) {
                  continue;
               }
               double t = az + this.r(-0.35, 0.35), high = this.r(6, 10);
               WasteShapes.Wood wood = this.chance(0.55) ? WasteShapes.BONE : WasteShapes.GREY;
               boolean drowned = this.chance(0.45);
               if (this.put(drowned ? "drowned" : "leaner", at[0], at[1], 0, 6, (k, lie) -> drowned ? WasteShapes.drowned(k, lie, wood, high) : WasteShapes.leaner(k, lie, wood, high, t))) {
                  this.drift(at[0] + (drowned ? 0 : 1.5), at[1], this.r(1.5, 2.4), this.r(8, 12), this.r(5, 7));
               }
            }
         } else {
            // one tree that still stands above it all
            int[] at = this.seek(this.x, this.z, 24, 10, 9, 0, (px, pz) -> this.crest(px, pz, 20));
            if (at != null) {
               double high = this.r(10, 15);
               boolean twin = this.chance(0.5);
               this.put(twin ? "twin" : "snag", at[0], at[1], 0, 6, (k, lie) -> twin ? WasteShapes.twin(k, lie, WasteShapes.GREY, high) : WasteShapes.snag(k, lie, WasteShapes.BONE, high));
               this.drift(at[0], at[1], 1.6, 9, 4.5);
            }
         }
      }

      // ---- ridges: dark wood bent by the wind in the lee, shards and columns on the crest ----

      void ridges() {
         double u = this.rnd.nextDouble();
         if (u < 0.55) {
            int n = 3 + this.rnd.nextInt(5);
            int[] first = this.seek(this.x, this.z, 32, 18, 10, 0, this::lee);
            for (int i = 0; first != null && i < n; i++) {
               int[] at = i == 0 ? first : this.seek(first[0], first[1], 21, 9, 8, 6, this::lee);
               if (at == null) {
                  continue;
               }
               double high = i == 0 ? this.r(8.5, 10.5) : this.r(5, 8.8);
               boolean crook = i > 0 && this.chance(0.18), broke = i > 1 && this.chance(0.22);
               this.put(broke ? "snapped" : crook ? "crook" : "bent", at[0], at[1], 0, 4, (k, lie) -> broke ? WasteShapes.snapped(k, lie, WasteShapes.DARK, high * 0.6, 0)
                     : crook ? WasteShapes.crook(k, lie, WasteShapes.DARK, high) : WasteShapes.bent(k, lie, WasteShapes.DARK, high));
            }
         } else if (u < 0.83) {
            // shards thrust up together, all leaning one way, the tallest in the middle
            double az = this.r(-0.7, 0.7);
            int[] first = this.seek(this.x, this.z, 32, 16, 8, 0, (px, pz) -> this.crest(px, pz, 16));
            int n = 4 + this.rnd.nextInt(4);
            for (int i = 0; first != null && i < n; i++) {
               double a = this.rnd.nextDouble() * TURN, d = i == 0 ? 0 : 3 + i * 1.5, high = i == 0 ? this.r(11, 15) : this.r(3, 9) * (1 - i * 0.05), t = az + this.r(-0.3, 0.3);
               this.put("shard", (int) Math.round(first[0] + Math.cos(a) * d), (int) Math.round(first[1] + Math.sin(a) * d * 1.5), 0, 2, (k, lie) -> WasteShapes.shard(k, lie, WasteShapes.CINDER, high, t));
            }
         } else {
            double az = this.r(-1, 1);
            int[] first = this.seek(this.x, this.z, 32, 16, 9, 0, (px, pz) -> this.crest(px, pz, 16));
            int n = 1 + this.rnd.nextInt(3);
            for (int i = 0; first != null && i < n; i++) {
               double a = this.rnd.nextDouble() * TURN, d = i == 0 ? 0 : 9 + i * 2, wide = i == 0 ? this.r(4.5, 6) : this.r(2.6, 3.8), high = i == 0 ? this.r(9, 13) : this.r(4, 7);
               this.put("columns", (int) Math.round(first[0] + Math.cos(a) * d), (int) Math.round(first[1] + Math.sin(a) * d), 0, wide, (k, lie) -> WasteShapes.columns(k, lie, wide, high, az));
            }
         }
      }

      // ---- channels: what water once carried and left ----

      /** The way a channel runs here: the direction in which the ground changes least. */
      double along(int px, int pz) {
         double best = 0, least = 1e9;
         int g = this.h(px, pz);
         for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 12, c = Math.cos(a), s = Math.sin(a);
            double up = Math.abs(this.h(px + c * 18, pz + s * 18) - g) + Math.abs(this.h(px - c * 18, pz - s * 18) - g) + 0.5 * (Math.abs(this.h(px + c * 9, pz + s * 9) - g) + Math.abs(this.h(px - c * 9, pz - s * 9) - g));
            if (up < least) {
               least = up;
               best = a;
            }
         }
         return best;
      }

      void channels() {
         int[] low = this.seek(this.x, this.z, 38, 26, 8, 0, (px, pz) -> -this.crest(px, pz, 24) - 0.6 * Math.abs(this.h(px + 5, pz) - this.h(px - 5, pz)) - 0.6 * Math.abs(this.h(px, pz + 5) - this.h(px, pz - 5)));
         if (low == null) {
            return;
         }
         double run = this.along(low[0], low[1]), c = Math.cos(run), s = Math.sin(run), u = this.rnd.nextDouble();
         if (u < 0.45) {
            // a jam: logs caught against a boulder, crossed a little, lying with the stream
            this.put("washed", low[0], low[1], 0, 2.2, (k, lie) -> WasteShapes.washed(k, lie, WasteShapes.PALE, 3.1, run + 0.3));
            int n = 4 + this.rnd.nextInt(3);
            for (int i = 0; i < n; i++) {
               double back = 2.5 + i * 1.5, off = this.r(-3.6, 3.6), az = run + (i % 2 == 0 ? 1 : -1) * this.r(0.12, 0.95), len = this.r(6, 13), up = this.r(0, 2.4);
               WasteShapes.Wood wood = i % 3 == 1 ? WasteShapes.GREY : WasteShapes.BONE;
               this.put("driftwood", (int) Math.round(low[0] - c * back - s * off), (int) Math.round(low[1] - s * back + c * off), 0, 0.4, (k, lie) -> WasteShapes.drift(k, lie, wood, len, az, up));
            }
         } else if (u < 0.8) {
            // a bar of rounded boulders strung out down the stream, big ones first
            int n = 5 + this.rnd.nextInt(5);
            for (int i = 0; i < n; i++) {
               double far = i * 4.2 + this.r(-1, 1), off = this.r(-1, 1) * (2 + i * 0.8), size = Math.max(0.9, (i < 2 ? this.r(2.8, 3.9) : this.r(1, 2.7)) * (1 - i * 0.04));
               WasteShapes.Rock rock = i % 4 == 2 ? WasteShapes.WORN : WasteShapes.PALE;
               this.put("washed", (int) Math.round(low[0] + c * far - s * off), (int) Math.round(low[1] + s * far + c * off), 0, size, (k, lie) -> WasteShapes.washed(k, lie, rock, size, run + this.r(-0.3, 0.3)));
            }
            if (this.chance(0.6)) {
               double len = this.r(8, 13);
               this.put("driftwood", (int) Math.round(low[0] - c * 7), (int) Math.round(low[1] - s * 7), 0, 1, (k, lie) -> WasteShapes.drift(k, lie, WasteShapes.BONE, len, run + 0.2, 0.8));
            }
         } else {
            // one great trunk stranded on the floor
            double len = this.r(13, 17);
            this.put("stranded", low[0], low[1], 0, 3, (k, lie) -> WasteShapes.thrown(k, lie, WasteShapes.BONE, len, run + this.r(-0.2, 0.2)));
         }
         // roots in the banks, where the ground is cut steepest
         int n = 1 + this.rnd.nextInt(3);
         for (int i = 0; i < n; i++) {
            int[] at = this.seek(low[0], low[1], 40, 26, 7, 10, (px, pz) -> Math.hypot(this.h(px + 4, pz) - this.h(px - 4, pz), this.h(px, pz + 4) - this.h(px, pz - 4)));
            if (at == null) {
               continue;
            }
            double gx = this.h(at[0] + 4, at[1]) - this.h(at[0] - 4, at[1]), gz = this.h(at[0], at[1] + 4) - this.h(at[0], at[1] - 4);
            if (Math.hypot(gx, gz) < 3) {
               continue; // no bank here
            }
            double down = Math.atan2(-gz, -gx), high = this.r(7, 11);
            if (this.chance(0.7)) {
               this.put("bank roots", at[0], at[1], 0, 3, (k, lie) -> WasteShapes.bankRoots(k, lie, WasteShapes.GREY, down));
            } else {
               this.put("leaner", at[0], at[1], 0, 3, (k, lie) -> WasteShapes.leaner(k, lie, WasteShapes.GREY, high, down));
            }
         }
      }

      // ---- craters: everything thrown outward, burnt, shattered ----

      void craters() {
         // the bowl this square belongs to: the lowest ground near its middle
         int cx = this.x, cz = this.z, low = Integer.MAX_VALUE;
         for (int dx = -56; dx <= 56; dx += 8) {
            for (int dz = -56; dz <= 56; dz += 8) {
               int g = this.h(this.x + dx, this.z + dz);
               if (g < low) {
                  low = g;
                  cx = this.x + dx;
                  cz = this.z + dz;
               }
            }
         }
         int n = 5 + this.rnd.nextInt(4);
         double a = this.rnd.nextDouble() * TURN, gap = this.r(0.8, 1.6); // the ring is open on one side, never a full wreath
         for (int i = 0; i < n; i++) {
            double t = a + gap + (TURN - gap) * (i + this.r(0, 0.7)) / n, c = Math.cos(t), s = Math.sin(t), rim = 10, top = -1e9;
            for (int d = 8; d <= 44; d += 4) {
               double g = this.h(cx + c * d, cz + s * d) - 0.06 * d;
               if (g > top) {
                  top = g;
                  rim = d;
               }
            }
            double d = rim + this.r(1, 13);
            int px = (int) Math.round(cx + c * d), pz = (int) Math.round(cz + s * d);
            double u = this.rnd.nextDouble(), big = this.r(11, 16);
            if (u < 0.36) {
               WasteShapes.Wood wood = this.chance(0.7) ? WasteShapes.DARK : WasteShapes.GREY;
               if (this.put("thrown", px, pz, 0, 5, (k, lie) -> WasteShapes.thrown(k, lie, wood, big, t))) {
                  this.taken.add(new double[] {px + c * big * 0.6, pz + s * big * 0.6, 5}); // its head needs room too
               }
            } else if (u < 0.5) {
               this.put("snapped", px, pz, 0, 4, (k, lie) -> WasteShapes.snapped(k, lie, WasteShapes.DARK, big * 0.36, t));
            } else if (u < 0.74) {
               for (int q = 0; q < 2; q++) {
                  double high = q == 0 ? this.r(3, 7) : this.r(1.5, 3);
                  this.put("burnt", px + (q == 0 ? 0 : 5), pz + (q == 0 ? 0 : 3), 0, 2.4, (k, lie) -> WasteShapes.burnt(k, lie, high));
               }
            } else {
               double size = this.r(1.9, 3.6);
               WasteShapes.Rock rock = this.chance(0.6) ? WasteShapes.DEEP : WasteShapes.CINDER;
               this.put("shattered", px, pz, 0, size, (k, lie) -> WasteShapes.shattered(k, lie, rock, size));
               this.put("rubble", (int) Math.round(px + c * (size + 4)), (int) Math.round(pz + s * (size + 4)), 0, 1, (k, lie) -> WasteShapes.rubble(k, lie, new int[] {rock.main(), rock.band()}, 3.5, 7));
            }
         }
      }

      // ---- flats: almost nothing ----

      void flats() {
         double u = this.rnd.nextDouble();
         int[] at = this.seek(this.x, this.z, 18, 6, 12, 0, (px, pz) -> 0);
         if (at == null) {
            return;
         }
         if (u < 0.36) {
            double high = this.r(12.5, 15.5);
            boolean candle = this.chance(0.4);
            WasteShapes.Wood wood = this.chance(0.5) ? WasteShapes.BONE : WasteShapes.GREY;
            this.put(candle ? "candle" : "lone tree", at[0], at[1], 0, 8, (k, lie) -> candle ? WasteShapes.candle(k, lie, wood, high) : WasteShapes.spread(k, lie, wood, high));
         } else if (u < 0.6) {
            double high = this.r(7, 11), az = this.r(0, TURN);
            this.put("bole", at[0], at[1], 0, 4, (k, lie) -> WasteShapes.bole(k, lie, WasteShapes.BONE, high));
            if (this.chance(0.5)) {
               this.put("driftwood", at[0] + (int) Math.round(Math.cos(az) * 11), at[1] + (int) Math.round(Math.sin(az) * 11), 0, 2, (k, lie) -> WasteShapes.drift(k, lie, WasteShapes.BONE, high, az, 0));
            }
         } else {
            // sheets of the crust pushed up along one line
            double az = this.r(0, TURN), c = Math.cos(az + Math.PI / 2), s = Math.sin(az + Math.PI / 2);
            int n = 2 + this.rnd.nextInt(4);
            for (int i = 0; i < n; i++) {
               double far = (i - (n - 1) / 2.0) * 10.5, size = this.r(2.8, 4.6), rise = size * this.r(0.75, 1.25), t = az + this.r(-0.35, 0.35) + (this.chance(0.25) ? Math.PI : 0);
               this.put("plate", (int) Math.round(at[0] + c * far + this.r(-2, 2)), (int) Math.round(at[1] + s * far + this.r(-2, 2)), 0, size * 0.7, (k, lie) -> WasteShapes.plate(k, lie, WasteShapes.SALT, size, rise, t));
            }
         }
      }

      // ---- buried land: a lost settlement and its orchards ----

      void buried() {
         double u = this.rnd.nextDouble();
         if (u < 0.36) {
            // an orchard in rows; trees are missing, more towards one end. Rows run with the walls: along x or z
            int rows = 3 + this.rnd.nextInt(2), long1 = 4 + this.rnd.nextInt(3), step = 8;
            boolean turned = this.chance(0.5), fromStart = this.chance(0.5);
            for (int i = 0; i < rows; i++) {
               for (int j = 0; j < long1; j++) {
                  double gone = 0.12 + 0.5 * (fromStart ? j : long1 - 1 - j) / long1;
                  int a = (int) Math.round((i - (rows - 1) / 2.0) * step), b = (int) Math.round((j - (long1 - 1) / 2.0) * step);
                  int px = this.x + (turned ? b : a) + this.rnd.nextInt(2), pz = this.z + (turned ? a : b) + this.rnd.nextInt(2);
                  double high = this.r(6, 7.6), v = this.rnd.nextDouble();
                  if (v > gone) {
                     this.put("orchard", px, pz, 0, 1, (k, lie) -> WasteShapes.orchard(k, lie, WasteShapes.GREY, high));
                  } else if (v > gone * 0.6) {
                     double az = this.r(-0.6, 0.6);
                     this.put("orchard, down", px, pz, 0, 1, (k, lie) -> WasteShapes.drift(k, lie, WasteShapes.GREY, 5, az, 0));
                  }
               }
            }
            // the last of the wall that kept the wind off, on its west
            int wx = this.x - (turned ? long1 : rows) * step / 2 - 4;
            this.drift(wx + 1, this.z, 1.9, 9, 9);
            this.put("orchard wall", wx, this.z + this.rnd.nextInt(9) - 4, 0, 2, (k, lie) -> WasteShapes.wall(k, lie, 14, 2.6, false));
         } else if (u < 0.82) {
            // houses: corners and stubs that share one street's line
            int n = 2 + this.rnd.nextInt(3), side = this.chance(0.5) ? 1 : 0;
            for (int i = 0; i < n; i++) {
               int far = (int) Math.round((i - (n - 1) / 2.0) * 17), off = i % 2 == 0 ? -7 : 8;
               int px = this.x + (side == 1 ? far : off) + this.rnd.nextInt(4), pz = this.z + (side == 1 ? off : far) + this.rnd.nextInt(4);
               int w = 7 + this.rnd.nextInt(5), d = 6 + this.rnd.nextInt(4), sunk = this.rnd.nextInt(2);
               double high = this.r(3, 7), v = this.rnd.nextDouble();
               if (v < 0.72) {
                  boolean whole = v < 0.4;
                  if (this.put(whole ? "house" : "corner", px, pz, sunk, 6, (k, lie) -> WasteShapes.house(k, lie, w, d, high, whole))) {
                     this.drift(px - w / 2.0, pz, this.r(1.6, 2.8), this.r(8, 12), d * 0.5 + 4);
                     this.drift(px + 1, pz, 1.1, w * 0.6, d * 0.5 + 1);
                  }
               } else {
                  boolean alongX = this.chance(0.4);
                  if (this.put("wall stub", px, pz, sunk, 6, (k, lie) -> WasteShapes.wall(k, lie, 7 + w / 2, high + 1, alongX))) {
                     this.drift(px, pz, high * 0.4, this.r(7, 11), alongX ? 4 : 8);
                  }
               }
            }
            if (this.chance(0.55)) {
               int[] at = this.seek(this.x, this.z, 24, 8, 8, 9, (px, pz) -> 0);
               if (at != null) {
                  double high = this.r(8, 13);
                  this.put("snag", at[0], at[1], 0, 3, (k, lie) -> WasteShapes.snag(k, lie, WasteShapes.GREY, high));
               }
            }
         } else {
            // a colonnade: column ends in two rows, some down
            int n = 3 + this.rnd.nextInt(3);
            boolean turned = this.chance(0.5);
            for (int i = 0; i < n; i++) {
               for (int j = 0; j < 2; j++) {
                  double v = this.rnd.nextDouble();
                  if (v < 0.2) {
                     continue;
                  }
                  int a = (int) Math.round((i - (n - 1) / 2.0) * 7), b = j * 9 - 4, tall = 1 + this.rnd.nextInt(6);
                  boolean down = v < 0.36;
                  int px = this.x + (turned ? a : b), pz = this.z + (turned ? b : a);
                  if (this.put(down ? "column, down" : "column", px, pz, 0, 1.5, (k, lie) -> WasteShapes.column(k, lie, down ? 7 : tall, down)) && tall > 2) {
                     this.drift(px, pz, 1.2, 6, 3);
                  }
               }
            }
         }
      }
   }
}
