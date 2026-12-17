package com.hollowcrown;

/**
 * The region's ground height at any column. A pure function of x and z: no world seed, no game classes, its own
 * noise, so every world gets the same land and a later game version cannot change it.
 *
 * ROUGH SKELETON (2026-12-16): the heights and the layout follow docs/HOLLOW_CROWN.md, the shapes are crude.
 * West is -x, north is -z.
 */
public final class Terrain {
   public static final int SEA = 63;
   public static final int EDGE_Y = 72;
   public static final int VALLEY_Y = 100;
   /** A bedrock roof under the valley, over the space kept for the cavern. */
   public static final int CAVERN_ROOF_Y = 79;

   private static final double FROST = -Math.PI / 2, EMBER = 0, VERDANT = Math.PI / 2, WEST = Math.PI;

   private Terrain() {
   }

   /** The y of the highest solid block. */
   public static int height(int x, int z) {
      return (int) Math.round(base(x, z) + mountain(x, z));
   }

   /** How far the mountains rise above the plain here; 0 away from the range. */
   public static double mountain(int x, int z) {
      double r = Math.sqrt((double) x * x + (double) z * z);
      if (r < RANGE_IN - 140 || r > RANGE_OUT + 140) {
         return 0;
      }
      // an irregular horseshoe, not a ring: the band's edges wander
      double rw = r + 95 * fbm(x / 620.0, z / 620.0, 11, 3);
      double p = (rw - RANGE_IN) / (RANGE_OUT - RANGE_IN);
      if (p <= 0 || p >= 1) {
         return 0;
      }
      // steep towards the valley, long towards the Greywaste
      double profile = smooth(0, 0.3, p) * (1 - smooth(0.5, 1, p));
      double a = Math.atan2(z, x);
      double wF = weight(a, FROST), wE = weight(a, EMBER), wV = weight(a, VERDANT), wW = weight(a, WEST);

      // Frost: the tallest and sharpest, knife ridges
      double ridge = 1 - Math.abs(fbm(x / 170.0, z / 170.0, 21, 3));
      double frost = (500 - VALLEY_Y) * (0.5 + 0.5 * ridge * ridge) * profile;
      // Ember: flat-topped plateaus split by deep, narrow ravines
      double table = Math.min(1, profile * 1.9);
      double slot = Math.abs(noise(x / 240.0, z / 240.0, 31));
      double ember = (440 - VALLEY_Y) * table * (0.9 + 0.1 * fbm(x / 400.0, z / 400.0, 32, 2)) * (0.22 + 0.78 * smooth(0.03, 0.09, slot));
      // Verdant: the lowest, rounded ridges in rows
      double rows = 0.5 + 0.5 * Math.cos(rw / 52.0 + 2.5 * noise(x / 300.0, z / 300.0, 41));
      double verdant = (380 - VALLEY_Y) * (0.72 + 0.28 * rows) * Math.pow(profile, 0.8);
      // the west: two great shoulders
      double west = (480 - VALLEY_Y) * (0.82 + 0.18 * fbm(x / 260.0, z / 260.0, 51, 3)) * profile;

      double h = wF * frost + wE * ember + wV * verdant + wW * west;

      // the Royal Pass: a floor 120 wide winding in S-bends through the west
      double bend = WEST + 0.13 * Math.sin(p * Math.PI * 2.6);
      double across = Math.abs(r * angle(a, bend));
      h *= smooth(60, 300, across);
      h += 10 * profile * (1 - smooth(60, 300, across)); // the floor falls from about y 110 to the valley

      // the three trails: a col in Frost near y 300, a wooded saddle in Verdant near y 200, a ravine floor in Ember
      h = Math.min(h, cap(r * Math.abs(angle(a, FROST + 0.05)), 300 - VALLEY_Y, 25, 260));
      h = Math.min(h, cap(r * Math.abs(angle(a, VERDANT - 0.04)), 200 - VALLEY_Y, 40, 320));
      h = Math.min(h, cap(r * Math.abs(angle(a, EMBER + 0.03)), 135 - VALLEY_Y, 10, 70));
      return Math.max(0, h);
   }

   /** The plain the mountains stand on: y 72 at the fog wall, y 100 at the mountains' foot and across the valley. */
   private static double base(int x, int z) {
      double r = Math.sqrt((double) x * x + (double) z * z);
      double t = clamp((r - RANGE_OUT) / (Region.FOG_WALL - RANGE_OUT));
      double y = VALLEY_Y + (EDGE_Y - VALLEY_Y) * t;
      // the palace grounds are dead flat; the valley rolls a little; the Greywaste barely
      double roll = r < Region.PALACE ? 0 : r < RANGE_IN ? 4 * smooth(Region.PALACE, Region.PALACE + 80, r) : 2.5;
      return y + roll * fbm(x / 140.0, z / 140.0, 61, 3);
   }

   private static final double RANGE_IN = Region.RANGE_INNER, RANGE_OUT = Region.RANGE_OUTER;

   /** A trail's ceiling: `floor` on the trail, rising steeply to nothing-in-the-way `reach` blocks to the side. */
   private static double cap(double across, double floor, double half, double reach) {
      return floor + 600 * smooth(half, reach, across);
   }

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
