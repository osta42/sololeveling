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
      return (int) Math.round(Camps.level(natural(x, z), x, z));
   }

   /** The y of the water's surface over this column, or NO_WATER. */
   public static int water(int x, int z) {
      return (double) x * x + (double) z * z < WET * WET && shore(x, z) <= 0 ? WATER_Y : NO_WATER;
   }

   /** The ground before the camps are levelled into it. */
   static double natural(int x, int z) {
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
      }
      return g;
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
      // steep towards the valley, long towards the Greywaste
      double profile = smooth(0, 0.3, p) * (1 - smooth(0.5, 1, p));
      double a = Math.atan2(z, x);
      double wF = weight(a, FROST), wE = weight(a, EMBER), wV = weight(a, VERDANT), wW = weight(a, WEST);

      // Frost: the tallest and sharpest, knife ridges and horns
      double ridge = 1 - Math.abs(fbm(x / 170.0, z / 170.0, 21, 3));
      double frost = (500 - VALLEY_Y) * (0.5 + 0.5 * ridge * ridge) * profile;
      // Ember: flat-topped plateaus split by deep, narrow ravines
      double table = Math.min(1, profile * 1.9);
      double slot = Math.abs(noise(x / 240.0, z / 240.0, 31));
      double ember = (440 - VALLEY_Y) * table * (0.9 + 0.1 * fbm(x / 400.0, z / 400.0, 32, 2)) * (0.22 + 0.78 * smooth(0.03, 0.09, slot));
      // Verdant: the lowest, rounded ridges in rows, stepped into terraces
      double rows = 0.5 + 0.5 * Math.cos(rw / 52.0 + 2.5 * noise(x / 300.0, z / 300.0, 41));
      double verdant = (380 - VALLEY_Y) * (0.72 + 0.28 * rows) * Math.pow(profile, 0.8);
      verdant = terrace(verdant, 26, 0.55);
      // the west: two great shoulders
      double west = (480 - VALLEY_Y) * (0.82 + 0.18 * fbm(x / 260.0, z / 260.0, 51, 3)) * profile;

      double h = wF * frost + wE * ember + wV * verdant + wW * west;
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
      return y;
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
   static double shore(int x, int z) {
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
