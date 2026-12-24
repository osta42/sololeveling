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

   private Terrain() {
   }

   /** The y of the highest solid block. */
   public static int height(int x, int z) {
      return (int) Math.round(exact(x, z));
   }

   /** The ground's height before rounding, camps levelled in. */
   public static double exact(int x, int z) {
      return Valley.locked(x, z) ? Camps.level(natural(x, z), x, z) : Valley.exact(x, z);
   }

   /** The y of the water's surface over this column, or NO_WATER: only the pools of the falls on the south range. */
   public static int water(int x, int z) {
      return z > 850 && z < 1130 && x > 150 && x < 400 ? fallsWater(x, z) : NO_WATER;
   }

   /** The range's ground before the camps are levelled into it: the camps take their heights from it. */
   public static double natural(int x, int z) {
      double g = slope(x, z);
      return z > 850 && (double) x * x + (double) z * z < 1150.0 * 1150.0 ? falls(x, z, g) : g;
   }

   /** The plain and the range on it, before the falls are cut. By the valley the ground is the valley's own, so no join shows. */
   private static double slope(int x, int z) {
      double r = Math.sqrt((double) x * x + (double) z * z), t = smooth(950, 1040, r);
      double g = t >= 1 ? base(x, z, r) : Valley.foot(x, z, r);
      if (t > 0 && t < 1) {
         g += (base(x, z, r) - g) * t;
      }
      g += mountain(x, z);
      // the falls come down an open gully, so they are seen from the valley
      double along = fallsAlong(x, z), bank = fallsBank(x, z);
      if (bank < 90 && along > 940) {
         double floor = WATER_Y + 3 + 0.5 * Math.max(0, along - 985) + 46 * smooth(9, 90, bank) + 2 * noise(x / 9.0, z / 9.0, 173) * smooth(8, 20, bank);
         g += (Math.min(g, floor) - g) * smooth(940, 970, along) * (1 - smooth(1125, 1190, along));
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

   /** Blocks sideways to the line of the falls, from the valley's edge to above their spring; 999 away from it. */
   static double fallsBank(int x, int z) {
      if (z < 640 || z > 1200 || x < 40 || x > 480) {
         return 999;
      }
      double along = fallsAlong(x, z);
      return along < 700 || along > 1190 ? 999 : Math.abs(fallsAcross(x, z, along));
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
   /** Blocks sideways to the nearest of the four routes' centre lines. */
   public static double trail(int x, int z) {
      double r = Math.sqrt((double) x * x + (double) z * z), a = Math.atan2(z, x), d = Double.MAX_VALUE;
      for (int route = 0; route < 4; route++) {
         d = Math.min(d, across(route, r, a));
      }
      return d;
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
   static double across(int route, double r, double a) {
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

   // ---- the range ----

   /** How far the dark forest range rises above the plain here; 0 away from it. */
   public static double mountain(int x, int z) {
      return Range.height(x, z);
   }

   /** The distance from the centre as the mountains count it: an irregular horseshoe, not a ring, so the band's edges wander. */
   static double band(int x, int z, double r) {
      return r + 95 * fbm(x / 620.0, z / 620.0, 11, 3) + 45 * fbm(x / 210.0, z / 210.0, 12, 2);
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
         // but not across a way in, nor before the falls
         rim *= (r > 760 ? smooth(24, 130, trail(x, z)) : 1) * smooth(26, 120, fallsBank(x, z));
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
