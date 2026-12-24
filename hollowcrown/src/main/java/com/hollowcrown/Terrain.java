package com.hollowcrown;

/**
 * The region's ground height at any column. A pure function of x and z: no world seed, no game classes, its own
 * noise, so every world gets the same land and a later game version cannot change it.
 *
 * SKELETON (2026-12-16): the heights and the layout follow docs/HOLLOW_CROWN.md; the shapes are a first pass that
 * the owner refines. West is -x, north is -z.
 */
public final class Terrain {
   public static final int SEA = 63;
   public static final int EDGE_Y = 72;
   public static final int VALLEY_Y = 100;
   /** A bedrock roof under the valley, over the space kept for the cavern. */
   public static final int CAVERN_ROOF_Y = 79;
   /** The surface of the valley's rivers and lakes. */
   public static final int WATER_Y = 97;
   public static final int NO_WATER = Integer.MIN_VALUE;

   /** The four ways in, as route numbers and as directions. */
   public static final int PASS = 0, FROST_TRAIL = 1, EMBER_TRAIL = 2, VERDANT_TRAIL = 3;
   private static final double FROST = -Math.PI / 2, EMBER = 0, VERDANT = Math.PI / 2, WEST = Math.PI;
   private static final double RANGE_IN = Region.RANGE_INNER, RANGE_OUT = Region.RANGE_OUTER;
   /** The circle the range's crest follows. */
   private static final double CREST = (RANGE_IN + RANGE_OUT) / 2;
   /** Frost's glacier: a basin high on the range, north-north-west. */
   public static final int GLACIER_X = -481, GLACIER_Z = -1075, GLACIER_Y = 240;

   private Terrain() {
   }

   /** The y of the highest solid block. */
   public static int height(int x, int z) {
      return (int) Math.round(exact(x, z));
   }

   /** The ground's height before rounding, camps levelled in: lets snow lie in part-blocks so slopes run smooth. */
   public static double exact(int x, int z) {
      return Valley.locked(x, z) ? oldExact(x, z) : Valley.exact(x, z);
   }

   /** The y of the water's surface over this column, or NO_WATER. The valley is dry (owner, 2026-12-23): only the mountains have water. */
   public static int water(int x, int z) {
      return Valley.locked(x, z) ? oldWater(x, z) : NO_WATER;
   }

   // ---- the land as it was before the valley's overhaul. Locked: every column of the mountains is still made from
   // these, so nothing they call may change. Valley makes the rest ----

   static int oldHeight(int x, int z) {
      return (int) Math.round(oldExact(x, z));
   }

   static double oldExact(int x, int z) {
      return Camps.level(natural(x, z), x, z);
   }

   static int oldWater(int x, int z) {
      if ((double) x * x + (double) z * z < WET * WET && shore(x, z) <= 0) {
         return WATER_Y;
      }
      int brook = brookLevel(x, z);
      return brook != NO_WATER ? brook : z > 850 ? fallsWater(x, z) : NO_WATER;
   }

   /** The water of a mountain stream or of a pool of Verdant's falls over this column, or NO_WATER: cheap, for the trees. */
   public static int streamWater(int x, int z) {
      int brook = brookLevel(x, z);
      return brook != NO_WATER ? brook : z > 850 ? fallsWater(x, z) : NO_WATER;
   }

   /** The old ground before the camps are levelled into it: the camps take their heights from it, so they never move. */
   public static double natural(int x, int z) {
      double g = slope(x, z);
      if (z > 850 && (double) x * x + (double) z * z < 1150.0 * 1150.0) {
         g = falls(x, z, g);
      }
      double[] b = brook(x, z);
      if (b != null) {
         // the stream's bed in a V-shaped valley of its own, not a slot; its banks always stand above the water
         double side = b[0] - BROOK_HALF, lip = b[2] + 1.6;
         g = side < 0 ? Math.min(g, b[1]) : Math.max(Math.min(g, lip + 0.5 * Math.pow(side, 1.22) + 3 * noise(x / 17.0, z / 17.0, 706) * smooth(3, 12, side)), side < 2.5 ? lip : -1e9);
      }
      return g;
   }

   // ---- mountain streams (owner's form, 2026-12-21: waterfalls and streams): each runs down the fall line from a
   // spring high on the range to the head of one of the valley's streams, dropping over the rock ledges ----

   /** The valley stream head each one runs down to (x, z), and the salt of its bends. */
   private static final double[][] BROOKS = {{880, 350, 701}, {-890, -310, 702}, {660, 700, 703}, {670, -670, 704}, {-260, -945, 705}};
   private static final double BROOK_TOP = 1190, BROOK_HALF = 1.3;

   /** Each stream's bed, block by block outward from its head: never rising on the way down. */
   private static final class Brooks {
      static final double[][] BED = build();

      private static double[][] build() {
         double[][] bed = new double[BROOKS.length][];
         for (int i = 0; i < bed.length; i++) {
            double r0 = Math.hypot(BROOKS[i][0], BROOKS[i][1]);
            int n = (int) (BROOK_TOP - r0);
            bed[i] = new double[n + 1];
            double low = Double.MAX_VALUE;
            for (int s = n; s >= 0; s--) {
               double a = brookAngle(i, r0 + s);
               low = Math.min(low, slope((int) Math.round((r0 + s) * Math.cos(a)), (int) Math.round((r0 + s) * Math.sin(a))) - 1.6);
               bed[i][s] = Math.max(low, WATER_Y - 1);
            }
         }
         return bed;
      }
   }

   private static double brookAngle(int i, double r) {
      double r0 = Math.hypot(BROOKS[i][0], BROOKS[i][1]), salt = BROOKS[i][2];
      double side = smooth(r0, r0 + 50, r) * (26 * noise(r / 120.0, salt, (int) salt) + 9 * noise(r / 31.0, salt, (int) salt + 1));
      return Math.atan2(BROOKS[i][1], BROOKS[i][0]) + side / r;
   }

   /** Blocks to the nearest mountain stream's line and the bed's height there; null away from them. */
   private static double[] brook(int x, int z) {
      double r2 = (double) x * x + (double) z * z;
      if (r2 < 930.0 * 930.0 || r2 > (BROOK_TOP + 1) * (BROOK_TOP + 1)) {
         return null;
      }
      double r = Math.sqrt(r2), a = Math.atan2(z, x);
      for (int i = 0; i < BROOKS.length; i++) {
         double r0 = Math.hypot(BROOKS[i][0], BROOKS[i][1]);
         if (r < r0 || Math.abs(angle(a, Math.atan2(BROOKS[i][1], BROOKS[i][0]))) > 0.09) {
            continue;
         }
         double d = Math.abs(r * angle(a, brookAngle(i, r)));
         if (d < 44) {
            double[] bed = Brooks.BED[i];
            double s = Math.min(r - r0, bed.length - 1.001);
            int k = (int) s;
            // steps, not a ramp: the bed holds each level a few blocks, so the water lies in short reaches
            return new double[] {d, bed[Math.max(0, k - k % 3)], bed[Math.min(bed.length - 1, k + 5)]};
         }
      }
      return null;
   }

   /** The water's surface on a mountain stream, or NO_WATER. */
   public static int brookLevel(int x, int z) {
      double[] b = brook(x, z);
      return b != null && b[0] < BROOK_HALF ? (int) Math.round(b[1]) + 1 : NO_WATER;
   }

   /** The ground before Verdant's falls are cut into it. */
   private static double slope(int x, int z) {
      double r = Math.sqrt((double) x * x + (double) z * z);
      double g = base(x, z, r) + mountain(x, z);
      if (r < WET) {
         double d = shore(x, z);
         if (d <= 0) {
            g = WATER_Y - 1 - Math.min(6, -d * 0.45); // the bed: shallow at the bank, 6 deep in the middle
         } else if (d < 1.3 && reeds(x, z)) {
            g = WATER_Y; // a shelf at the water's level, for the reeds to stand on
         } else if (d < 40) {
            // banks: always above the water, and where the river leaves the mountains they open into a gorge
            g = Math.max(g, WATER_Y + 1 + Math.min(2, d * 0.25) - 6 * smooth(20, 40, d));
            g = Math.min(g, WATER_Y + 1 + d * 1.6 + 0.02 * d * d * d);
         }
      } else if (r > RANGE_IN && r < RANGE_OUT && x > 0) {
         g = crater(x, z, g);
      }
      return g;
   }

   // ---- Verdant's falls: a staircase of pools cut into the mountainside, down to the head of the main river ----

   /** The chain runs straight up the slope from the river's head, wandering a little. */
   private static final double FALLS_UX = 220 / Math.hypot(220, 800), FALLS_UZ = 800 / Math.hypot(220, 800);
   /** Rock left standing between one pool and the next: the face its water drops over. */
   private static final double STEP = 2;

   /**
    * Pools from the spring down: blocks from 0,0 along the chain, water surface y, radius. The last is the plunge
    * pool. Each pool's level is read off the slope round it (the lowest ground on its rim), so a pool is a notch in
    * the mountainside with a cliff behind it, never a basin held up on built rock. Made on first use, when the rest
    * of this class is ready; a pure function of the land, so the same in every world.
    */
   private static final class Chain {
      static final double[][] POOLS = build();

      private static double[][] build() {
         double[] radii = {5, 4.5, 5.5};
         java.util.ArrayList<double[]> up = new java.util.ArrayList<>();
         up.add(new double[] {988, WATER_Y, 9});
         for (int n = 0;; n++) {
            double[] below = up.get(up.size() - 1);
            double radius = radii[n % radii.length], at = below[0] + below[2] + STEP + radius;
            if (at > 1116) {
               break;
            }
            up.add(new double[] {at, 0, radius});
         }
         double[][] pools = new double[up.size()][];
         for (int i = 0; i < pools.length; i++) {
            pools[i] = up.get(pools.length - 1 - i);
         }
         for (int i = 0; i + 1 < pools.length; i++) {
            double low = Double.MAX_VALUE;
            for (int k = 0; k < 72; k++) {
               double a = k * Math.PI / 12, out = pools[i][2] + 0.5 + k / 24, along = pools[i][0] + out * Math.cos(a), across = out * Math.sin(a); // three rings across the bank
               double side = across + 3 * Math.sin(along / 11.0);
               low = Math.min(low, slope((int) Math.round(along * FALLS_UX - side * FALLS_UZ), (int) Math.round(along * FALLS_UZ + side * FALLS_UX)));
            }
            pools[i][1] = Math.floor(low) - 1;
            if (i > 0) {
               pools[i][1] = Math.min(pools[i][1], pools[i - 1][1] - 6); // always a real drop from the pool above
            }
         }
         return pools;
      }
   }

   private static double fallsAlong(int x, int z) {
      return x * FALLS_UX + z * FALLS_UZ;
   }

   private static double fallsAcross(int x, int z, double along) {
      return -x * FALLS_UZ + z * FALLS_UX - 3 * Math.sin(along / 11.0);
   }

   /** Pool i's water leaves through a notch in the rock step below it: from one block inside the pool ... */
   private static double lipFrom(double[][] pools, int i) {
      return pools[i][0] - pools[i][2] + 1;
   }

   /** ... to the edge of the next pool, where it drops. */
   private static double lipTo(double[][] pools, int i) {
      return pools[i + 1][0] + pools[i + 1][2];
   }

   /** The ground with the pools cut, a low bank round each and the notch that lets each pool's water out to its drop. */
   private static double falls(int x, int z, double g) {
      double along = fallsAlong(x, z);
      if (along < 970 || along > 1130) {
         return g;
      }
      double across = Math.abs(fallsAcross(x, z, along));
      if (across > 18) {
         return g;
      }
      double[][] pools = Chain.POOLS;
      for (int i = 0; i < pools.length; i++) {
         double d = Math.hypot(along - pools[i][0], across), radius = pools[i][2], level = pools[i][1];
         boolean plunge = i == pools.length - 1;
         if (d < radius) {
            g = Math.min(g, level - 1.5 - Math.min(plunge ? 5 : 2.5, (radius - d) * 0.8));
         } else if (d < radius + 3 && !plunge) {
            g = Math.max(g, level + 1);
         }
      }
      if (across <= 1.5) {
         for (int i = 0; i + 1 < pools.length; i++) {
            if (along <= lipFrom(pools, i) && along >= lipTo(pools, i)) {
               g = pools[i][1] - 1;
            }
         }
      }
      return g;
   }

   private static int fallsWater(int x, int z) {
      double along = fallsAlong(x, z);
      if (along < 970 || along > 1130) {
         return NO_WATER;
      }
      double across = Math.abs(fallsAcross(x, z, along));
      if (across > 12) {
         return NO_WATER;
      }
      double[][] pools = Chain.POOLS;
      if (across <= 1.5) {
         for (int i = 0; i + 1 < pools.length; i++) {
            if (along <= lipFrom(pools, i) && along >= lipTo(pools, i)) {
               return (int) pools[i][1];
            }
         }
      }
      for (double[] pool : pools) {
         if (Math.hypot(along - pool[0], across) < pool[2]) {
            return (int) pool[1];
         }
      }
      return NO_WATER;
   }

   /** Over a column where a pool's water drops into the next: the y the falling water starts at. Otherwise NO_WATER. */
   public static int fallTop(int x, int z) {
      double along = fallsAlong(x, z);
      if (along < 970 || along > 1130 || Math.abs(fallsAcross(x, z, along)) > 1.5) {
         return NO_WATER;
      }
      double[][] pools = Chain.POOLS;
      for (int i = 0; i + 1 < pools.length; i++) {
         if (along < lipTo(pools, i) && along >= lipTo(pools, i) - 2.3) {
            return (int) pools[i][1];
         }
      }
      return NO_WATER;
   }

   /** The pools from the spring down, for checks: blocks along the chain, water surface y, radius. */
   public static double[][] pools() {
      double[][] copy = new double[Chain.POOLS.length][];
      for (int i = 0; i < copy.length; i++) {
         copy[i] = Chain.POOLS[i].clone();
      }
      return copy;
   }

   // ---- themes: which mountain region a column belongs to ----

   public static final int T_FROST = 0, T_EMBER = 1, T_VERDANT = 2, T_WEST = 3;
   private static final double[] TOWARDS = {FROST, EMBER, VERDANT, WEST};

   /** The region a column belongs to. The borders between regions wander instead of running straight. */
   public static int theme(int x, int z) {
      double a = Math.atan2(z, x) + 0.1 * noise(x / 130.0, z / 130.0, 111) + 0.04 * noise(x / 37.0, z / 37.0, 112);
      int best = 0;
      double most = -1;
      for (int i = 0; i < 4; i++) {
         double w = weight(a, TOWARDS[i]);
         if (w > most) {
            most = w;
            best = i;
         }
      }
      return best;
   }

   /** How deep inside a region a column lies: 1 on its axis, 0.5 on the border with the next region, 0 a quarter turn away. */
   public static double strength(int x, int z, int theme) {
      return weight(Math.atan2(z, x), TOWARDS[theme]);
   }

   /** Blocks sideways to the nearest of the four routes' centre lines. */
   public static double trail(int x, int z) {
      double r = Math.sqrt((double) x * x + (double) z * z), a = Math.atan2(z, x), d = Double.MAX_VALUE;
      for (int route = 0; route < 4; route++) {
         d = Math.min(d, across(route, r, a));
      }
      return d;
   }

   // ---- Ember's lava: crater lakes on the tablelands, each inside its own rim so the lava cannot run out ----

   private static final int CRATER_CELL = 190;
   private static final java.util.concurrent.ConcurrentHashMap<Long, double[]> CRATERS = new java.util.concurrent.ConcurrentHashMap<>();
   private static final double[] NO_CRATER = new double[0];

   /** The crater of the cell this column lies in: x, z, radius, lava surface y. Empty if the cell has none. */
   private static double[] craterAt(int x, int z) {
      if (Math.abs(x - CAULDRON[0]) < 45 && Math.abs(z - CAULDRON[1]) < 45) {
         return Great.CRATER;
      }
      int cx = Math.floorDiv(x, CRATER_CELL), cz = Math.floorDiv(z, CRATER_CELL);
      return CRATERS.computeIfAbsent((long) cx << 32 | cz & 0xFFFFFFFFL, key -> {
         int h = hash(cx, cz, 131);
         int px = cx * CRATER_CELL + 45 + (h & 0xFF) % 100, pz = cz * CRATER_CELL + 45 + (h >> 8 & 0xFF) % 100;
         double pr = Math.sqrt((double) px * px + (double) pz * pz), pa = Math.atan2(pz, px);
         double rise = mountain(px, pz);
         if ((h >> 16 & 3) == 0 || weight(pa, EMBER) < 0.62 || rise < 60 || across(EMBER_TRAIL, pr, pa) < 130) {
            return NO_CRATER;
         }
         // only where the tableland is level enough to hold a lake
         double lo = rise, hi = rise;
         for (int i = 0; i < 8; i++) {
            double m = mountain(px + (int) Math.round(26 * Math.cos(i * Math.PI / 4)), pz + (int) Math.round(26 * Math.sin(i * Math.PI / 4)));
            lo = Math.min(lo, m);
            hi = Math.max(hi, m);
         }
         if (hi - lo > 14) {
            return NO_CRATER;
         }
         double radius = 11 + (h >> 18 & 15);
         return new double[] {px, pz, radius, Math.floor(base(px, pz, pr) + lo) - 2};
      });
   }

   /** The Cauldron's own lake: wider than the tablelands' lakes, its level read off the crater floor. */
   private static final class Great {
      static final double[] CRATER = {CAULDRON[0], CAULDRON[1], 19, Math.floor(VALLEY_Y + body((int) CAULDRON[0], (int) CAULDRON[1])) + 6};
   }

   private static double crater(int x, int z, double g) {
      double[] c = craterAt(x, z);
      if (c.length == 0) {
         return g;
      }
      double d = Math.hypot(x - c[0], z - c[1]) + 2.5 * noise(x / 9.0, z / 9.0, 132);
      if (d < c[2]) {
         return Math.min(g, c[3] - 1.5 - 5 * (1 - d / c[2])); // the lake's bed
      }
      if (d < c[2] + 9) {
         // the rim: always above the lava, highest just outside it, then a cone's slope down to the land
         double rim = d < c[2] + 2.5 ? c[3] + 1.5 + (d - c[2]) : c[3] + 4 - (d - c[2] - 2.5) * 1.3;
         return Math.max(g, rim);
      }
      return g;
   }

   /** The y of the lava's surface over this column, or NO_WATER. */
   public static int lava(int x, int z) {
      if (x <= 0) {
         return NO_WATER;
      }
      double r2 = (double) x * x + (double) z * z;
      if (r2 < RANGE_IN * RANGE_IN || r2 > RANGE_OUT * RANGE_OUT) {
         return NO_WATER;
      }
      double[] c = craterAt(x, z);
      return c.length > 0 && Math.hypot(x - c[0], z - c[1]) + 2.5 * noise(x / 9.0, z / 9.0, 132) < c[2] ? (int) c[3] : NO_WATER;
   }

   static int hash(int x, int z, int salt) {
      int h = x * 0x27D4EB2D ^ z * 0x165667B1 ^ salt * 0x9E3779B1;
      h ^= h >>> 15;
      h *= 0x85EBCA6B;
      h ^= h >>> 13;
      h *= 0xC2B2AE35;
      return (h ^ h >>> 16) & 0x7FFFFFFF;
   }

   // ---- the way each route winds through the range ----

   /** The direction (from 0,0) of a route's centre line at distance r. Straight outside the range. */
   public static double routeAngle(int route, double r) {
      if (r <= RANGE_IN || r >= RANGE_OUT) {
         // through the valley and across the Greywaste no route runs straight (owner, 2026-12-21): it swings from
         // side to side, and comes back to its line at the palace gate and at the mountains' foot
         double straight = route == PASS ? WEST : route == FROST_TRAIL ? FROST : route == EMBER_TRAIL ? EMBER : VERDANT;
         return r < 1 ? straight : straight + wander(route, r) / r;
      }
      double p = clamp((r - RANGE_IN) / (RANGE_OUT - RANGE_IN));
      return switch (route) {
         case PASS -> WEST + 0.13 * Math.sin(p * Math.PI * 3); // three S-bends: the valley stays hidden to the last
         case FROST_TRAIL -> FROST + 0.075 * zigzag(p * 4.5); // switchbacks
         case EMBER_TRAIL -> EMBER + 0.08 * Math.sin(p * Math.PI * 4); // a ravine floor
         default -> VERDANT + 0.11 * Math.sin(p * Math.PI * 3); // a river valley
      };
   }

   /** Blocks sideways from a route's centre line. */
   private static double across(int route, double r, double a) {
      double d = Math.abs(r * angle(a, routeAngle(route, r)));
      if (d < 80 && (r < RANGE_IN || r > RANGE_OUT)) {
         // where the route runs aslant, the distance round the circle overstates the distance to it
         double lean = (wander(route, r + 3) - wander(route, r - 3)) / 6, f = 1 / Math.sqrt(1 + lean * lean);
         d *= f + (1 - f) * smooth(40, 80, d);
      }
      return d;
   }

   /** How many in ten the paths wind: the owner's form left 7 (to confirm). */
   public static final double WINDING = 7;
   /** One salt per route for its bends, picked so no route runs into a lake, a pond or a ring of stones. */
   private static final int[] BENDS = {671, 631, 861, 801};

   /** Blocks a route swings to the side of its straight line at distance r; 0 in the range, at the palace gate and at the mountains' foot. */
   static double wander(int route, double r) {
      double k = WINDING / 7;
      if (r < RANGE_IN) {
         double fade = smooth(Region.PALACE + 12, Region.PALACE + 100, r) * (1 - smooth(RANGE_IN - 100, RANGE_IN - 12, r));
         return fade == 0 ? 0 : k * fade * (85 * noise(r / 92.0, route * 17.3, BENDS[route]) + 24 * noise(r / 38.0, route * 9.1, BENDS[route] + 1));
      }
      double fade = smooth(RANGE_OUT + 12, RANGE_OUT + 130, r);
      return fade == 0 ? 0 : k * fade * (130 * noise(r / 140.0, route * 17.3, BENDS[route] + 2) + 36 * noise(r / 52.0, route * 9.1, BENDS[route] + 3));
   }

   /** A triangle wave from -1 to 1 that is 0 at whole and half numbers. */
   private static double zigzag(double t) {
      double f = t + 0.25 - Math.floor(t + 0.25);
      return 4 * Math.abs(f - 0.5) - 1;
   }

   // ---- mountains ----
   // Redesigned 2026-12-21 (docs/HOLLOW_CROWN.md, "Mountains and meadow redesign"): a skyline with great peaks and
   // saddles, foothills on both sides, ridges and gullies that follow the fall line, uneven terraces.

   private static final int HORN = 0, MASSIF = 1, DOME = 2, VOLCANO = 3;
   /** The great peaks: x, z, summit y, radius, kind, the turn of its ridges. Names are placeholders. */
   private static final double[][] PEAKS = {
         {367, -1134, 300, 230, HORN, 0.4}, // the Fang: the Crown's highest point
         {-270, -1220, 268, 160, HORN, 1.3},
         {-756, -864, 262, 170, HORN, 2.2},
         {788, -832, 255, 155, HORN, 0.9},
         {-1123, -518, 285, 220, MASSIF, 0.3}, // the North Shoulder
         {-1090, 605, 272, 215, MASSIF, 1.1}, // the South Shoulder
         {1177, -454, 280, 200, VOLCANO, 0}, // the Cauldron
         {648, 1069, 250, 185, DOME, 0}, // the Three Sisters
         {-508, 1123, 238, 170, DOME, 0},
         {-821, 853, 228, 160, DOME, 0}};
   private static final double[] CAULDRON = PEAKS[6];
   /** The Cauldron's crater: the rim's distance from its centre, and how far the floor lies under the rim. */
   private static final double RIM = 30, CRATER_DEPTH = 20;
   /** Terraces of uneven height, repeated up the slope. */
   private static final double[] VERDANT_STEPS = {8, 17, 6, 21, 10, 13, 7, 19}, EMBER_STEPS = {36, 24, 52, 30, 44};
   /** Verdant's Pillars: a field of free-standing stone towers on the inner slope, west of the trail. */
   public static final int PILLARS_X = -369, PILLARS_Z = 1012, PILLARS_R = 120;
   private static final int PILLAR_CELL = 26;
   /** Claude's default until the owner says (2026-12-22): the Pillars are not alpine, so they are left out. True brings them back. */
   public static final boolean PILLARS = false;

   /** How far the mountains rise above the plain here; 0 away from the range. */
   public static double mountain(int x, int z) {
      double h = body(x, z);
      double fx = x - PILLARS_X, fz = z - PILLARS_Z;
      return PILLARS && fx * fx + fz * fz < PILLARS_R * PILLARS_R ? pillars(x, z, h) : h;
   }

   /** One great peak's height above the plain at this column; 0 outside its reach. */
   private static double peak(double[] k, int x, int z) {
      double radius = k[3], dx = x - k[0], dz = z - k[1];
      if (Math.abs(dx) > radius + 30 || Math.abs(dz) > radius + 30) {
         return 0;
      }
      double wx = dx + 14 * noise(x / 46.0, z / 46.0, 501), wz = dz + 14 * noise(x / 46.0, z / 46.0, 502);
      double d = Math.hypot(wx, wz), th = Math.atan2(wz, wx) + k[5] + 0.45 * noise(x / 170.0, z / 170.0, 503);
      double top = k[2] - VALLEY_Y, t, p;
      switch ((int) k[4]) {
         case HORN -> {
            // three arêtes with hollow faces (cirques) between them; the faces steepen towards the summit
            t = d / (radius * (1 - 0.36 * Math.pow(Math.abs(Math.sin(1.5 * th)), 0.6)));
            p = t >= 1 ? 0 : top * (0.55 * Math.pow(1 - t, 1.6) + 0.45 * (1 - t));
         }
         case MASSIF -> {
            // a broad shoulder held up by five buttresses, stepped
            t = d / (radius * (1 - 0.3 * Math.pow(Math.abs(Math.sin(2.5 * th)), 0.8)));
            p = t >= 1 ? 0 : top * Math.pow(1 - t, 1.2);
            p += 0.4 * (terrace(p, 26, 0.3) - p);
         }
         case DOME -> {
            t = d / (radius * (0.9 + 0.1 * noise(x / 120.0, z / 120.0, 505)));
            p = t >= 1 ? 0 : top * Math.pow(1 - t * t, 1.25);
         }
         default -> {
            // a cone ribbed by gullies, its top a crater; the rim is lowest towards the valley
            t = d / (radius * (1 - 0.18 * Math.pow(Math.abs(Math.sin(3.5 * th)), 0.8)));
            double cone = top / Math.pow(1 - RIM / radius, 1.35);
            if (d >= RIM) {
               p = t >= 1 ? 0 : Math.min(top, cone * Math.pow(1 - t, 1.35));
            } else {
               p = top - CRATER_DEPTH * smooth(RIM, RIM - 12, d);
            }
            double toValley = Math.abs(angle(Math.atan2(dz, dx), Math.atan2(-k[1], -k[0])));
            p -= 9 * smooth(0.5, 0.12, toValley) * smooth(RIM - 10, RIM - 3, d) * (1 - smooth(RIM + 5, RIM + 28, d));
         }
      }
      if (p <= 0) {
         return 0;
      }
      // gullies down every face: noise stretched along the lines that run out from the summit
      double c = d < 1 ? 0 : (radius * 0.5 + (d - radius * 0.5) * 0.22) / d;
      double gully = 1 - 2 * Math.abs(noise((k[0] + wx * c) / 26.0, (k[1] + wz * c) / 26.0, 504));
      return p * (1 + (k[4] == DOME ? 0.04 : 0.12) * gully * smooth(0.02, 0.3, t));
   }

   /** The distance from the centre as the mountains count it: an irregular horseshoe, not a ring, so the band's edges wander. */
   static double band(int x, int z, double r) {
      return r + 95 * fbm(x / 620.0, z / 620.0, 11, 3) + 45 * fbm(x / 210.0, z / 210.0, 12, 2);
   }

   /** The range without Verdant's Pillars. */
   private static double body(int x, int z) {
      double r = Math.sqrt((double) x * x + (double) z * z);
      if (r < RANGE_IN - 200 || r > RANGE_OUT + 400) {
         return 0;
      }
      double rw = band(x, z, r);
      double p = (rw - RANGE_IN) / (RANGE_OUT - RANGE_IN);
      if (p <= -0.17 || p >= 1.37) {
         return 0;
      }
      double a = Math.atan2(z, x);
      // the fall line: noise squeezed towards the crest's circle, so its ridges and gullies run down the slopes
      double squeeze = (CREST + (r - CREST) * 0.24) / r, gx = x * squeeze, gz = z * squeeze;
      double grain = 1 - Math.abs(fbm(gx / 44.0 + 0.5 * noise(x / 210.0, z / 210.0, 19), gz / 44.0, 20, 2));
      double h = 0;
      if (p > 0 && p < 1) {
         // steep towards the valley; towards the Greywaste the fall is uneven, so spurs and foothills run out into the ash
         double spur = p + 0.11 * fbm(x / 150.0, z / 150.0, 15, 2) * smooth(0.35, 0.8, p);
         double profile = smooth(0, 0.3 + 0.1 * noise(gx / 150.0, gz / 150.0, 16), p) * (1 - smooth(0.5, 1, clamp(spur)));
         double wF = weight(a, FROST), wE = weight(a, EMBER), wV = weight(a, VERDANT), wW = weight(a, WEST);
         // a bent copy of the map, so ridges and ravines curve instead of running straight
         double bx = x + 38 * noise(x / 90.0, z / 90.0, 13), bz = z + 38 * noise(x / 90.0, z / 90.0, 14);
         // the crest between the great peaks sags to saddles
         double sag = (0.8 + 0.2 * noise(gx / 300.0, gz / 300.0, 18)) * (0.78 + 0.3 * grain * grain);

         // Frost: the sharpest. Knife ridges between the horns
         double ridge = 1 - Math.abs(fbm(bx / 115.0, bz / 115.0, 21, 3));
         double arete = 1 - Math.abs(fbm(bx / 44.0, bz / 44.0, 22, 2));
         double frost = 0.76 * sag * (300 - VALLEY_Y) * profile * (0.42 + 0.43 * ridge * ridge + 0.15 * arete * ridge);
         // Ember and Verdant are alpine too (owner's form, 2026-12-21: one alpine look, the regions toned down).
         // Ember: dark, heavy ridges; a few of its slot ravines remain
         double ridgeE = 1 - Math.abs(fbm(bx / 125.0, bz / 125.0, 36, 3));
         double sx = x + 70 * noise(x / 200.0, z / 200.0, 33), sz = z + 70 * noise(x / 200.0, z / 200.0, 34);
         double slot = Math.abs(noise(sx / 240.0, sz / 240.0, 31));
         double ember = 0.76 * sag * (275 - VALLEY_Y) * profile * (0.46 + 0.4 * ridgeE * ridgeE + 0.14 * arete * ridgeE);
         ember *= 0.6 + 0.4 * smooth(0.02, 0.08, slot);
         // Verdant: the lowest and roundest, ridges in rows under forest
         double rows = 0.5 + 0.5 * Math.cos(rw / 36.0 + 2.5 * noise(x / 300.0, z / 300.0, 41));
         double ridgeV = 1 - Math.abs(fbm(bx / 135.0, bz / 135.0, 45, 2));
         double verdant = 0.76 * sag * (255 - VALLEY_Y) * profile * (0.5 + 0.32 * ridgeV + 0.18 * rows) * (0.9 + 0.16 * grain);
         // the west: buttressed and cragged, low beside the two Shoulders so the Pass reads as a gate
         double buttress = 1 - Math.abs(fbm(bx / 80.0, bz / 80.0, 52, 2));
         double west = 0.7 * sag * (290 - VALLEY_Y) * profile * (0.6 + 0.18 * fbm(x / 260.0, z / 260.0, 51, 3) + 0.22 * buttress * buttress);
         west += 0.45 * (terrace(west, 26, 0.3) - west);

         h = wF * frost + wE * ember + wV * verdant + wW * west;
      }
      // the great peaks stand out of the crest
      if (p > -0.1 && p < 1.1) {
         double peaks = 0;
         for (double[] k : PEAKS) {
            peaks = Math.max(peaks, peak(k, x, z));
         }
         if (peaks > 0) {
            h = join(h, peaks * smooth(-0.1, 0.16, p) * (1 - smooth(0.78, 1.1, p)), 16);
         }
      }
      // Frost's glacier keeps its basin high among the horns
      double basin = Math.hypot(x - GLACIER_X, z - GLACIER_Z);
      if (basin < 110) {
         h += (Math.min(h, GLACIER_Y - VALLEY_Y) - h) * (1 - smooth(50, 110, basin));
      }
      // rock strata: hard bands, a little tilted, stand out as ledges that carry through gullies; they come and go
      if (h > 35) {
         double tilt = 0.055 * x + 0.03 * z + 5 * noise(x / 210.0, z / 210.0, 57);
         double hard = smooth(-0.25, 0.3, noise(x / 150.0, z / 150.0, 59));
         h += 0.55 * hard * smooth(35, 80, h) * (terrace(h + tilt, 11, 0.42) - tilt - h);
      }
      // foothills: ridges that run out into the ash and sink in steps, spurs and benches down into the valley.
      // None on the four routes
      double route = Double.MAX_VALUE;
      for (int i = 0; i < 4; i++) {
         route = Math.min(route, across(i, r, a));
      }
      double clear = smooth(90, 220, route);
      if (clear > 0) {
         // squeezed less than the crest's grain and bent, and only in some stretches: foothills come in groups
         double fs = (CREST + (r - CREST) * 0.45) / r, fx = x * fs + 55 * noise(x / 180.0, z / 180.0, 28), fz = z * fs + 55 * noise(x / 180.0, z / 180.0, 29);
         double foot = 1 - Math.abs(fbm(fx / 85.0, fz / 85.0, 27, 2));
         foot = foot * foot * smooth(-0.15, 0.4, noise(x / 330.0, z / 330.0, 25));
         double out = 40 * smooth(0.6, 0.94, p) * (1 - smooth(1.0, 1.36, p)) * Math.max(0, foot);
         out += 0.5 * (terrace(out, 9, 0.5) - out);
         double in = 30 * smooth(-0.16, 0.02, p) * (1 - smooth(0.04, 0.3, p)) * Math.max(0, foot);
         h += clear * (out + in);
      }
      // broken rock everywhere, least on Ember's flat tops
      h += Math.min(1, h / 30) * (1 - 0.65 * weight(a, EMBER)) * 5 * fbm(x / 19.0, z / 19.0, 17, 2);
      double hump = Math.pow(Math.sin(Math.PI * clamp((r - RANGE_IN) / (RANGE_OUT - RANGE_IN))), 0.6);

      // the Royal Pass: a floor 120 wide between the shoulders, rising gently to the middle of the range
      double pass = across(PASS, r, a);
      h *= smooth(60, 300, pass);
      h += 10 * hump * (1 - smooth(60, 300, pass));

      // the three trails: switchbacks over a col in Frost near y 300, a ravine floor in Ember, a river valley and a
      // wooded saddle in Verdant near y 200
      h = Math.min(h, cap(across(FROST_TRAIL, r, a), (215 - VALLEY_Y) * hump, 16, 90));
      h = Math.min(h, cap(across(EMBER_TRAIL, r, a), (125 - VALLEY_Y) * hump, 14, 70));
      h = Math.min(h, cap(across(VERDANT_TRAIL, r, a), (160 - VALLEY_Y) * hump, 40, 220));
      return Math.max(0, h);
   }

   /** The higher of two heights, rounded where they meet so a peak grows out of the crest without a crease. */
   private static double join(double a, double b, double k) {
      double t = clamp(0.5 + 0.5 * (a - b) / k);
      return b + (a - b) * t + k * t * (1 - t) * Math.min(1, Math.max(a, b) / k);
   }

   /** Steps a height into terraces of the given heights, repeated; `flat` is the share of each step that is level. */
   private static double ladder(double h, double[] steps, double flat) {
      double total = 0;
      for (double s : steps) {
         total += s;
      }
      double base = Math.floor(h / total) * total, f = h - base;
      for (double s : steps) {
         if (f < s) {
            return base + smooth(flat, 1, f / s) * s;
         }
         f -= s;
         base += s;
      }
      return base;
   }

   /** Verdant's Pillars: stone towers standing clear of the slope, each on its own, tallest in the middle of the field. */
   private static double pillars(int x, int z, double h) {
      int cx = Math.floorDiv(x, PILLAR_CELL), cz = Math.floorDiv(z, PILLAR_CELL), k = hash(cx, cz, 521);
      if (k % 100 >= 58) {
         return h;
      }
      int px = cx * PILLAR_CELL + 9 + (k >> 8) % 8, pz = cz * PILLAR_CELL + 9 + (k >> 12) % 8;
      double field = 1 - Math.hypot(px - PILLARS_X, pz - PILLARS_Z) / PILLARS_R;
      if (field <= 0.08 || trail(px, pz) < 110) {
         return h;
      }
      double radius = 3.5 + (k >> 16 & 7) * 0.4, d = Math.hypot(x - px, z - pz) + 1.2 * noise(x / 5.0, z / 5.0, 522);
      if (d > radius + 4) {
         return h;
      }
      double foot = body(px, pz);
      if (foot < 8) {
         return h;
      }
      double top = foot + (16 + (k >> 20 & 31) * 0.8) * (0.45 + 0.75 * field) - 0.06 * d * d;
      return d < radius ? Math.max(h, top) : Math.max(h, Math.min(top, h + (radius + 4 - d) * 2.2));
   }
   /** Steps a height into terraces `step` tall; `flat` is the share of each step that is level. */
   private static double terrace(double h, double step, double flat) {
      double n = Math.floor(h / step), f = h / step - n;
      return (n + smooth(flat, 1, f)) * step;
   }

   /** A trail's ceiling: `floor` on the trail, rising steeply to nothing-in-the-way `reach` blocks to the side. */
   private static double cap(double across, double floor, double half, double reach) {
      return floor + 600 * smooth(half, reach, across);
   }

   // ---- the plain the mountains stand on ----

   /** y 72 at the fog wall, y 100 at the mountains' foot and across the valley. */
   static double base(int x, int z, double r) {
      double t = clamp((r - RANGE_OUT) / (Region.FOG_WALL - RANGE_OUT));
      double y = VALLEY_Y + (EDGE_Y - VALLEY_Y) * t;
      // the palace grounds are dead flat; the valley rolls a little; the Greywaste barely
      double roll = r < Region.PALACE ? 0 : r < RANGE_IN ? 4 * smooth(Region.PALACE, Region.PALACE + 80, r) : 2.5;
      y += roll * fbm(x / 140.0, z / 140.0, 61, 3);
      // the meadows roll: long swells, rounded knolls and shallow dells (2026-12-21 redesign); the woods, the palace
      // grounds and the trails keep their ground
      if (r > Region.PALACE + 30 && r < RANGE_IN) {
         double open = clamp(-5 * Flora.woods(x, z)) * smooth(Region.PALACE + 30, Region.PALACE + 110, r) * smooth(6, 36, trail(x, z));
         if (open > 0) {
            y += open * 19 * knoll(x, z);
         }
         // the long swells run under the trails too, so a path rises and falls with the land
         double swell = clamp(-5 * Flora.woods(x, z)) * smooth(Region.PALACE + 30, Region.PALACE + 110, r);
         if (swell > 0) {
            y += swell * 6 * fbm(x / 170.0, z / 170.0, 65, 2);
         }
      }
      for (int[] ring : RINGS) {
         double d = Math.hypot(x - ring[0], z - ring[1]);
         if (d < 62) {
            y += 8 * (1 - smooth(9, 60, d));
         }
      }
      // the valley's rim is not a smooth bowl: hills and spurs run out from the mountains' foot
      double rim = smooth(670, 940, r) * (1 - smooth(1050, 1250, r));
      if (rim > 0) {
         y += 26 * rim * Math.max(0, fbm(x / 105.0, z / 105.0, 63, 3) + 0.12);
      }
      // the Greywaste is not a table: long ash swells, low wind-cut ridges and dry hollows (Claude, overnight
      // 2026-12-21; docs/HOLLOW_CROWN.md "The Greywaste's shape"); none at the fog wall, so the blend stays as it was
      double waste = wasteFade(r);
      if (waste > 0) {
         y += waste * (7 * wasteSwell(x, z) + 3.5 * wasteRidge(x, z));
      }
      return y;
   }

   /** The meadows' knolls: 0 on level ground, 1 on a crown. */
   public static double knoll(int x, int z) {
      return Math.pow(clamp((noise(x / 85.0, z / 85.0, 66) - 0.08) / 0.6), 1.4);
   }

   /** 1 across the open Greywaste, 0 at the mountains' foot and at the fog wall. */
   static double wasteFade(double r) {
      return smooth(RANGE_OUT + 60, RANGE_OUT + 320, r) * (1 - smooth(Region.FOG_WALL - 320, Region.FOG_WALL - 60, r));
   }

   /** The Greywaste's long swells, about -1 in a hollow to 1 on a crest. */
   public static double wasteSwell(int x, int z) {
      return fbm(x / 230.0, z / 230.0, 401, 3);
   }

   /** Low ridges the wind has cut across the ash: 0 between, up to 1 on a ridge line. */
   static double wasteRidge(int x, int z) {
      double v = 1 - Math.abs(noise(x / 95.0 + 0.3 * noise(x / 300.0, z / 300.0, 405), z / 140.0, 403));
      return v * v * v * smooth(-0.2, 0.3, noise(x / 400.0, z / 400.0, 407));
   }

   // ---- water: the main river from Verdant's falls, a meltwater stream from Frost, separate lakes ----

   private static final double WET = RANGE_IN + 80;
   /** Lakes: x, z, radius. */
   private static final double[][] LAKES = {{520, -180, 130}, {-120, 610, 88}, {-200, -560, 68}, {-560, 260, 62}};
   /** Still ponds in the meadows' dells: x, z, radius. */
   public static final double[][] PONDS = {{-544, 112, 15}, {184, 584, 13}, {528, 240, 14}};
   /** Standing stones on the meadows' highest knolls: x, z. Each stands on a mound of its own. */
   public static final int[][] RINGS = {{208, -624}, {-464, -264}, {600, 150}};
   /** Rivers: half width, then the points they run through. Each ends in a lake. */
   private static final double[][] RIVERS = {
         {9, 260, 945, -120, 610, -330, 480, -560, 260}, // Verdant's falls, the plunge pool, the west lake
         {6, -260, -945, -200, -560, 150, -430, 520, -180}, // Frost's meltwater, the tarn, the great lake
         // small streams from the mountains' foot through the meadows to the lakes (owner's form, 2026-12-21)
         {2, 880, 350, 528, 240, 520, -60}, // east: the east pond, the great lake
         {2, -890, -310, -660, -60, -544, 112, -560, 205}, // west: the west pond, the west lake
         {2, 660, 700, 400, 640, 184, 584, -40, 610}, // south-east: the south pond, the plunge lake
         {1.5, 670, -670, 600, -450, 565, -300}}; // north-east: into the great lake

   /** Blocks to the nearest water's edge: negative in the water. Only meaningful in the valley. */
   public static double shore(int x, int z) {
      double wx = x + 13 * noise(x / 55.0, z / 55.0, 71) + 22 * noise(x / 170.0, z / 170.0, 73);
      double wz = z + 13 * noise(x / 55.0, z / 55.0, 72) + 22 * noise(x / 170.0, z / 170.0, 74);
      double d = Double.MAX_VALUE;
      for (double[] lake : LAKES) {
         d = Math.min(d, Math.hypot(wx - lake[0], wz - lake[1]) - lake[2]);
      }
      for (double[] pond : PONDS) {
         d = Math.min(d, Math.hypot(wx - pond[0], wz - pond[1]) - pond[2]);
      }
      for (double[] river : RIVERS) {
         for (int i = 1; i + 3 < river.length; i += 2) {
            d = Math.min(d, segment(wx, wz, river[i], river[i + 1], river[i + 2], river[i + 3]) - river[0]);
         }
      }
      return d;
   }

   /** True where reeds grow along a bank: in stands, not all round the water, and never where a trail comes down to it. */
   public static boolean reeds(int x, int z) {
      return noise(x / 14.0, z / 14.0, 181) > 0.2 && trail(x, z) > 7;
   }

   private static double segment(double px, double pz, double ax, double az, double bx, double bz) {
      double dx = bx - ax, dz = bz - az;
      double t = clamp(((px - ax) * dx + (pz - az) * dz) / (dx * dx + dz * dz));
      return Math.hypot(px - ax - t * dx, pz - az - t * dz);
   }

   // ---- helpers ----

   /** 1 facing `towards`, 0 a quarter turn away; the four weights always add up to 1. */
   private static double weight(double a, double towards) {
      double c = Math.cos(angle(a, towards));
      return c <= 0 ? 0 : c * c;
   }

   private static double angle(double a, double b) {
      double d = a - b;
      while (d > Math.PI) {
         d -= 2 * Math.PI;
      }
      while (d < -Math.PI) {
         d += 2 * Math.PI;
      }
      return d;
   }

   static double clamp(double v) {
      return v < 0 ? 0 : v > 1 ? 1 : v;
   }

   static double smooth(double from, double to, double v) {
      double t = clamp((v - from) / (to - from));
      return t * t * (3 - 2 * t);
   }

   // ---- noise: gradient noise with hashed gradients, about -1 to 1 ----

   static double fbm(double x, double z, int salt, int octaves) {
      double sum = 0, amp = 1, norm = 0;
      for (int i = 0; i < octaves; i++) {
         sum += amp * noise(x, z, salt + i * 101);
         norm += amp;
         amp *= 0.5;
         x *= 2.03;
         z *= 2.03;
      }
      return sum / norm;
   }

   static double noise(double x, double z, int salt) {
      int x0 = (int) Math.floor(x), z0 = (int) Math.floor(z);
      double fx = x - x0, fz = z - z0;
      double u = fx * fx * fx * (fx * (fx * 6 - 15) + 10), v = fz * fz * fz * (fz * (fz * 6 - 15) + 10);
      double a = grad(x0, z0, salt, fx, fz), b = grad(x0 + 1, z0, salt, fx - 1, fz);
      double c = grad(x0, z0 + 1, salt, fx, fz - 1), d = grad(x0 + 1, z0 + 1, salt, fx - 1, fz - 1);
      double top = a + u * (b - a), bottom = c + u * (d - c);
      return (top + v * (bottom - top)) * 1.5;
   }

   private static final double D = Math.sqrt(0.5);
   private static final double[] GX = {1, -1, 0, 0, D, -D, D, -D}, GZ = {0, 0, 1, -1, D, D, -D, -D};

   private static double grad(int ix, int iz, int salt, double dx, double dz) {
      int h = ix * 0x27D4EB2D ^ iz * 0x165667B1 ^ salt * 0x9E3779B1;
      h ^= h >>> 15;
      h *= 0x85EBCA6B;
      h ^= h >>> 13;
      h *= 0xC2B2AE35;
      h ^= h >>> 16;
      return GX[h & 7] * dx + GZ[h & 7] * dz;
   }
}
