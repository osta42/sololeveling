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
   /** Frost's glacier: a basin high on the range, north-north-west. */
   public static final int GLACIER_X = -445, GLACIER_Z = -995, GLACIER_Y = 335;

   private Terrain() {
   }

   /** The y of the highest solid block. */
   public static int height(int x, int z) {
      return (int) Math.round(Camps.level(natural(x, z), x, z));
   }

   /** The ground's height before rounding, camps levelled in: lets snow lie in part-blocks so slopes run smooth. */
   public static double exact(int x, int z) {
      return Camps.level(natural(x, z), x, z);
   }

   /** The y of the water's surface over this column, or NO_WATER. */
   public static int water(int x, int z) {
      if ((double) x * x + (double) z * z < WET * WET && shore(x, z) <= 0) {
         return WATER_Y;
      }
      return z > 700 ? fallsWater(x, z) : NO_WATER;
   }

   /** The ground before the camps are levelled into it. */
   public static double natural(int x, int z) {
      double g = slope(x, z);
      return z > 700 && (double) x * x + (double) z * z < 1000.0 * 1000.0 ? falls(x, z, g) : g;
   }

   /** The ground before Verdant's falls are cut into it. */
   private static double slope(int x, int z) {
      double r = Math.sqrt((double) x * x + (double) z * z);
      double g = base(x, z, r) + mountain(x, z);
      if (r < WET) {
         double d = shore(x, z);
         if (d <= 0) {
            g = WATER_Y - 1 - Math.min(6, -d * 0.45); // the bed: shallow at the bank, 6 deep in the middle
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
         up.add(new double[] {838, WATER_Y, 9});
         for (int n = 0;; n++) {
            double[] below = up.get(up.size() - 1);
            double radius = radii[n % radii.length], at = below[0] + below[2] + STEP + radius;
            if (at > 966) {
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
      if (along < 820 || along > 980) {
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
      if (along < 820 || along > 980) {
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
      if (along < 820 || along > 980 || Math.abs(fallsAcross(x, z, along)) > 1.5) {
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
      int cx = Math.floorDiv(x, CRATER_CELL), cz = Math.floorDiv(z, CRATER_CELL);
      return CRATERS.computeIfAbsent((long) cx << 32 | cz & 0xFFFFFFFFL, key -> {
         int h = hash(cx, cz, 131);
         int px = cx * CRATER_CELL + 45 + (h & 0xFF) % 100, pz = cz * CRATER_CELL + 45 + (h >> 8 & 0xFF) % 100;
         double pr = Math.sqrt((double) px * px + (double) pz * pz), pa = Math.atan2(pz, px);
         double rise = mountain(px, pz);
         if ((h >> 16 & 3) == 0 || weight(pa, EMBER) < 0.62 || rise < 110 || across(EMBER_TRAIL, pr, pa) < 130) {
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
      return Math.abs(r * angle(a, routeAngle(route, r)));
   }

   /** A triangle wave from -1 to 1 that is 0 at whole and half numbers. */
   private static double zigzag(double t) {
      double f = t + 0.25 - Math.floor(t + 0.25);
      return 4 * Math.abs(f - 0.5) - 1;
   }

   // ---- mountains ----

   /** How far the mountains rise above the plain here; 0 away from the range. */
   public static double mountain(int x, int z) {
      double r = Math.sqrt((double) x * x + (double) z * z);
      if (r < RANGE_IN - 200 || r > RANGE_OUT + 200) {
         return 0;
      }
      // an irregular horseshoe, not a ring: the band's edges wander
      double rw = r + 95 * fbm(x / 620.0, z / 620.0, 11, 3) + 45 * fbm(x / 210.0, z / 210.0, 12, 2);
      double p = (rw - RANGE_IN) / (RANGE_OUT - RANGE_IN);
      if (p <= 0 || p >= 1) {
         return 0;
      }
      // steep towards the valley; towards the Greywaste the fall is uneven, so spurs and foothills run out into the ash
      double spur = p + 0.11 * fbm(x / 150.0, z / 150.0, 15, 2) * smooth(0.35, 0.8, p);
      double profile = smooth(0, 0.3, p) * (1 - smooth(0.5, 1, clamp(spur)));
      double a = Math.atan2(z, x);
      double wF = weight(a, FROST), wE = weight(a, EMBER), wV = weight(a, VERDANT), wW = weight(a, WEST);
      // a bent copy of the map, so ridges and ravines curve instead of running straight
      double bx = x + 38 * noise(x / 90.0, z / 90.0, 13), bz = z + 38 * noise(x / 90.0, z / 90.0, 14);

      // Frost: the tallest and sharpest. Knife ridges, horns where ridges meet, a glacier's basin high up
      double ridge = 1 - Math.abs(fbm(bx / 170.0, bz / 170.0, 21, 3));
      double arete = 1 - Math.abs(fbm(bx / 64.0, bz / 64.0, 22, 2));
      double frost = (500 - VALLEY_Y) * profile * (0.42 + 0.43 * ridge * ridge + 0.15 * arete * ridge);
      double basin = Math.hypot(x - GLACIER_X, z - GLACIER_Z);
      if (basin < 170) {
         frost += (Math.min(frost, GLACIER_Y - VALLEY_Y) - frost) * (1 - smooth(80, 170, basin));
      }
      // Ember: the heaviest. Flat-topped tablelands in great steps, split by deep, narrow, winding ravines
      double table = Math.min(1, profile * 1.9);
      double sx = x + 70 * noise(x / 200.0, z / 200.0, 33), sz = z + 70 * noise(x / 200.0, z / 200.0, 34);
      double slot = Math.abs(noise(sx / 240.0, sz / 240.0, 31));
      double ember = terrace((440 - VALLEY_Y) * table * (0.9 + 0.1 * fbm(x / 400.0, z / 400.0, 32, 2)), 85, 0.72);
      ember *= 0.22 + 0.78 * smooth(0.03, 0.09, slot);
      // Verdant: the lowest and most layered. Rounded ridges in rows, stepped into terraces
      double rows = 0.5 + 0.5 * Math.cos(rw / 52.0 + 2.5 * noise(x / 300.0, z / 300.0, 41));
      double verdant = (380 - VALLEY_Y) * (0.72 + 0.28 * rows) * Math.pow(profile, 0.8);
      verdant = terrace(verdant, 26, 0.55);
      // the west: two enormous shoulders, buttressed and cragged, not domes
      double buttress = 1 - Math.abs(fbm(bx / 120.0, bz / 120.0, 52, 2));
      double west = (480 - VALLEY_Y) * profile * (0.6 + 0.18 * fbm(x / 260.0, z / 260.0, 51, 3) + 0.22 * buttress * buttress);
      west += 0.45 * (terrace(west, 46, 0.3) - west);

      double h = wF * frost + wE * ember + wV * verdant + wW * west;
      // broken rock everywhere, least on Ember's flat tops
      h += Math.min(1, h / 50) * (1 - 0.65 * wE) * 7 * fbm(x / 26.0, z / 26.0, 17, 2);
      double hump = Math.pow(Math.sin(Math.PI * clamp((r - RANGE_IN) / (RANGE_OUT - RANGE_IN))), 0.6);

      // the Royal Pass: a floor 120 wide between the shoulders, rising gently to the middle of the range
      double pass = across(PASS, r, a);
      h *= smooth(60, 300, pass);
      h += 14 * hump * (1 - smooth(60, 300, pass));

      // the three trails: switchbacks over a col in Frost near y 300, a ravine floor in Ember, a river valley and a
      // wooded saddle in Verdant near y 200
      h = Math.min(h, cap(across(FROST_TRAIL, r, a), (300 - VALLEY_Y) * hump, 16, 120));
      h = Math.min(h, cap(across(EMBER_TRAIL, r, a), (135 - VALLEY_Y) * hump, 14, 80));
      h = Math.min(h, cap(across(VERDANT_TRAIL, r, a), (200 - VALLEY_Y) * hump, 40, 320));
      return Math.max(0, h);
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
   private static double base(int x, int z, double r) {
      double t = clamp((r - RANGE_OUT) / (Region.FOG_WALL - RANGE_OUT));
      double y = VALLEY_Y + (EDGE_Y - VALLEY_Y) * t;
      // the palace grounds are dead flat; the valley rolls a little; the Greywaste barely
      double roll = r < Region.PALACE ? 0 : r < RANGE_IN ? 4 * smooth(Region.PALACE, Region.PALACE + 80, r) : 2.5;
      y += roll * fbm(x / 140.0, z / 140.0, 61, 3);
      // the valley's rim is not a smooth bowl: hills and spurs run out from the mountains' foot
      double rim = smooth(520, 790, r) * (1 - smooth(900, 1100, r));
      if (rim > 0) {
         y += 34 * rim * Math.max(0, fbm(x / 105.0, z / 105.0, 63, 3) + 0.12);
      }
      // the Greywaste is not a table: long ash swells, low wind-cut ridges and dry hollows (Claude, overnight
      // 2026-12-21; docs/HOLLOW_CROWN.md "The Greywaste's shape"); none at the fog wall, so the blend stays as it was
      double waste = wasteFade(r);
      if (waste > 0) {
         y += waste * (7 * wasteSwell(x, z) + 3.5 * wasteRidge(x, z));
      }
      return y;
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
   /** Rivers: half width, then the points they run through. Each ends in a lake. */
   private static final double[][] RIVERS = {
         {9, 220, 800, -120, 610, -330, 480, -560, 260}, // Verdant's falls, the plunge pool, the west lake
         {6, -220, -800, -200, -560, 150, -430, 520, -180}}; // Frost's meltwater, the tarn, the great lake

   /** Blocks to the nearest water's edge: negative in the water. Only meaningful in the valley. */
   public static double shore(int x, int z) {
      double wx = x + 13 * noise(x / 55.0, z / 55.0, 71) + 22 * noise(x / 170.0, z / 170.0, 73);
      double wz = z + 13 * noise(x / 55.0, z / 55.0, 72) + 22 * noise(x / 170.0, z / 170.0, 74);
      double d = Double.MAX_VALUE;
      for (double[] lake : LAKES) {
         d = Math.min(d, Math.hypot(wx - lake[0], wz - lake[1]) - lake[2]);
      }
      for (double[] river : RIVERS) {
         for (int i = 1; i + 3 < river.length; i += 2) {
            d = Math.min(d, segment(wx, wz, river[i], river[i + 1], river[i + 2], river[i + 3]) - river[0]);
         }
      }
      return d;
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
