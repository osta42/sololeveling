package com.hollowcrown;

/**
 * The dark forest range round the valley (owner, 2026-12-23: one uniform dark forest theme, mountains that look good
 * without being massive; docs/overhaul/dark-range.md). It replaces the four regions Frost, Ember, Verdant and West.
 * This is the shape of its land and where its forest begins and ends; RangeGround makes the ground and small plants,
 * RangeFlora the trees. A pure function of x and z, no game classes.
 *
 * Across the range, `depth` runs from 0 at the valley's side to 1 at the Greywaste's. The crest lies a little nearer
 * the valley, so the forest climbs quickly from the meadow and runs out long and broken into the ash.
 */
public final class Range {
   private static final double IN = Region.RANGE_INNER, WIDE = Region.RANGE_OUTER - Region.RANGE_INNER, CREST = IN + 0.46 * WIDE;
   /** Where the land may first rise above the plain, and where it is back on it. */
   private static final double FIRST = -0.17, LAST = 1.3;
   /** Above this the forest thins to bare crag; a little above it the first snow lies. */
   public static final int TREE_LINE = 190, SNOW_LINE = 207;

   /** The peaks that stand out of the crest: x, z, height above the plain, reach, ribs, turn of the ribs. */
   private static final double[][] PEAKS = {
         {367, -1134, 128, 210, 3, 0.4}, {-270, -1215, 98, 165, 4, 1.3}, {-756, -864, 112, 185, 3, 2.2}, {788, -832, 104, 170, 4, 0.9},
         {-1112, -518, 122, 205, 3, 0.3}, {-1090, 600, 116, 200, 4, 1.1}, {1150, -440, 118, 200, 3, 2.7}, {1090, 520, 96, 175, 4, 0.1},
         {660, 1040, 108, 180, 3, 1.7}, {-500, 1105, 100, 170, 4, 2.4}, {-821, 853, 90, 160, 3, 0.7}, {318, 1176, 106, 165, 4, 0.5}};

   private Range() {
   }

   /** How far across the range a column lies: 0 at the valley's side, 1 at the Greywaste's. Both edges wander. */
   static double depth(int x, int z) {
      double r = Math.sqrt((double) x * x + (double) z * z);
      return (Terrain.band(x, z, r) - IN) / WIDE;
   }

   /** Blocks the range rises above the plain here; 0 away from it. */
   public static double height(int x, int z) {
      double r = Math.sqrt((double) x * x + (double) z * z);
      if (r < IN - 240 || r > IN + WIDE + 330) {
         return 0;
      }
      double p = (Terrain.band(x, z, r) - IN) / WIDE;
      if (p <= FIRST || p >= LAST) {
         return 0;
      }
      double a = Math.atan2(z, x);
      // the fall line: noise squeezed towards the crest's circle, so spurs and gullies run down the slopes
      double squeeze = (CREST + (r - CREST) * 0.32) / r, gx = x * squeeze, gz = z * squeeze;
      // a bent copy of the map, so ridges curve
      double bx = x + 34 * Terrain.noise(x / 95.0, z / 95.0, 1001), bz = z + 34 * Terrain.noise(x / 95.0, z / 95.0, 1002);
      double grain = 1 - Math.abs(Terrain.fbm(gx / 58.0 + 0.45 * Terrain.noise(x / 190.0, z / 190.0, 1003), gz / 58.0, 1004, 2));

      double h = 0;
      if (p > -0.08 && p < 1.12) {
         double spur = p + 0.13 * Terrain.fbm(x / 150.0, z / 150.0, 1005, 2) * Terrain.smooth(0.3, 0.8, p);
         double profile = Terrain.smooth(-0.08, 0.36 + 0.09 * Terrain.noise(gx / 150.0, gz / 150.0, 1006), p) * (1 - Terrain.smooth(0.5, 1.06, spur));
         double ridge = 1 - Math.abs(Terrain.fbm(bx / 150.0, bz / 150.0, 1007, 2)), fine = 1 - Math.abs(Terrain.noise(bx / 54.0, bz / 54.0, 1008));
         double sag = 0.7 + 0.46 * Terrain.noise(gx / 230.0, gz / 230.0, 1009);
         h = 96 * profile * sag * (0.34 + 0.38 * ridge * ridge + 0.13 * fine * ridge + 0.18 * grain * grain);
      }
      if (p > -0.1 && p < 1.05) {
         double peaks = 0;
         for (double[] k : PEAKS) {
            peaks = Math.max(peaks, peak(k, x, z));
         }
         if (peaks > 0) {
            h = join(h, peaks * Terrain.smooth(-0.1, 0.17, p) * (1 - Terrain.smooth(0.72, 1.05, p)), 18);
         }
      }
      double route = Double.MAX_VALUE;
      for (int i = 0; i < 4; i++) {
         route = Math.min(route, Terrain.across(i, r, a));
      }
      // foothills: wooded spurs into the valley's edge, broken ones out into the ash; none on the four ways in
      double clear = Terrain.smooth(80, 200, route);
      if (clear > 0) {
         double foot = Math.max(0, Terrain.fbm(bx / 88.0, bz / 88.0, 1012, 2) + 0.18);
         h += clear * foot * (17 * Terrain.smooth(FIRST, 0.03, p) * (1 - Terrain.smooth(0.08, 0.34, p)) + 34 * Terrain.smooth(0.62, 0.94, p) * (1 - Terrain.smooth(1.0, 1.28, p)));
      }
      // the four ways in, each its own shape under the same trees: a broad pass, a climb over a col, a ravine, a wooded saddle
      double hump = Math.pow(Math.sin(Math.PI * Terrain.clamp((r - IN) / WIDE)), 0.6);
      h = Math.min(h, cap(side(x, z, Terrain.across(Terrain.PASS, r, a)), 10 * hump, 52, 300, 150));
      h = Math.min(h, cap(side(x, z, Terrain.across(Terrain.FROST_TRAIL, r, a)), 46 * hump, 15, 190, 160));
      h = Math.min(h, cap(side(x, z, Terrain.across(Terrain.EMBER_TRAIL, r, a)), 14 * hump, 13, 110, 170));
      h = Math.min(h, cap(side(x, z, Terrain.across(Terrain.VERDANT_TRAIL, r, a)), 30 * hump, 34, 240, 150));
      // bands of hard rock, a little tilted, stand out of the forest as ledges and low cliffs; they come and go
      if (h > 16) {
         double tilt = 0.05 * x - 0.035 * z + 6 * Terrain.noise(x / 170.0, z / 170.0, 1010), step = 13;
         double hard = Terrain.smooth(-0.05, 0.42, Terrain.noise(x / 105.0, z / 105.0, 1011));
         if (hard > 0) {
            double t = (h + tilt) / step, n = Math.floor(t);
            h += 0.72 * hard * Terrain.smooth(22, 75, route) * Terrain.smooth(16, 40, h) * ((n + Terrain.smooth(0.46, 1, t - n)) * step - tilt - h);
         }
      }
      h += Math.min(1, h / 24) * Terrain.smooth(4, 40, route) * (3.4 * Terrain.fbm(x / 21.0, z / 21.0, 1013, 2) + 0.9 * Terrain.noise(x / 6.1, z / 6.1, 1014));
      return Math.max(0, h) * Terrain.smooth(FIRST, FIRST + 0.05, p) * (1 - Terrain.smooth(LAST - 0.06, LAST, p));
   }

   /** One peak: its summit and two lower shoulders at uneven distances, so none is a cone. */
   private static double peak(double[] k, int x, int z) {
      double dx = x - k[0], dz = z - k[1], reach = k[3];
      if (Math.abs(dx) > 1.5 * reach || Math.abs(dz) > 1.5 * reach) {
         return 0;
      }
      dx += 18 * Terrain.noise(x / 52.0, z / 52.0, 1015) + 6 * Terrain.noise(x / 19.0, z / 19.0, 1029);
      dz += 18 * Terrain.noise(x / 52.0, z / 52.0, 1016) + 6 * Terrain.noise(x / 19.0, z / 19.0, 1019);
      double bend = 0.5 * Terrain.noise(x / 150.0, z / 150.0, 1017);
      // the shoulders follow the crest, one on either side
      double along = Math.atan2(k[1], k[0]) + Math.PI / 2, lean = 0.45 * Math.sin(3 * k[5]), near = (0.34 + 0.05 * Math.cos(5 * k[5])) * reach, far = (0.5 + 0.06 * Math.sin(7 * k[5])) * reach;
      double side = Math.sin(11 * k[5]) > 0 ? 1 : -1;
      double h = top(dx, dz, reach, k[4], k[5] + bend);
      h = join(h, 0.79 * top(dx - side * near * Math.cos(along + lean), dz - side * near * Math.sin(along + lean), 0.8 * reach, 3, 2 * k[5] + bend), 0.09);
      h = join(h, 0.64 * top(dx + side * far * Math.cos(along - lean), dz + side * far * Math.sin(along - lean), 0.78 * reach, 4, 3 * k[5] + bend), 0.09);
      // broken rock along the ridges
      double ridge = 1 - Math.abs(Terrain.noise(x / 33.0, z / 33.0, 1000));
      return 1.12 * k[2] * h * (0.9 + 0.14 * ridge * ridge);
   }

   /** A rocky top, 0 to 1: ribs run down from it with hollows between them, steepening towards the summit. */
   private static double top(double dx, double dz, double reach, double ribs, double turn) {
      double t = Math.hypot(dx, dz) / (reach * (1 - 0.34 * Math.pow(Math.abs(Math.sin(ribs * (Math.atan2(dz, dx) + turn) / 2)), 0.7)));
      return t >= 1 ? 0 : 0.5 * Math.pow(1 - t, 1.8) + 0.5 * (1 - t) * (1 - 0.25 * t);
   }

   /** The higher of two heights, rounded where they meet so a peak grows out of the crest without a crease. */
   private static double join(double a, double b, double k) {
      double t = Terrain.clamp(0.5 + 0.5 * (a - b) / k);
      return b + (a - b) * t + k * t * (1 - t) * Math.min(1, Math.max(a, b) / k);
   }

   /** Distance from a way's line as its walls see it: they bulge and draw back, but leave the way itself alone. */
   private static double side(int x, int z, double across) {
      return across + Terrain.smooth(12, 70, across) * (38 * Terrain.fbm(x / 75.0, z / 75.0, 1018, 2) + 9 * Terrain.noise(x / 17.0, z / 17.0, 1019));
   }

   /** A way's ceiling: its own floor, and walls that climb out of the way between `half` and `reach` blocks to the side. */
   private static double cap(double across, double floor, double half, double reach, double wall) {
      return floor + wall * Terrain.smooth(half, reach, across);
   }

   // ---- the forest ----

   /** How deep in the dark forest a column lies: below 0 the valley's own green, 1 a little way in. Its edge is ragged. */
   static double dark(int x, int z) {
      double r = Math.sqrt((double) x * x + (double) z * z);
      if (r < IN - 230) {
         return -1;
      }
      double p = (Terrain.band(x, z, r) - IN) / WIDE;
      return (p + 0.17 + 0.055 * Terrain.noise(x / 34.0, z / 34.0, 1020) + 0.02 * Terrain.noise(x / 7.0, z / 7.0, 1021)) / 0.12;
   }

   /** How far the forest has died towards the ash: 0 alive, 1 all dead. The living forest ends in tongues. */
   static double blight(int x, int z) {
      double r = Math.sqrt((double) x * x + (double) z * z);
      if (r < IN + 200) {
         return 0;
      }
      double p = (Terrain.band(x, z, r) - IN) / WIDE;
      return Terrain.smooth(0.8, 1.13, p + 0.1 * Terrain.fbm(x / 85.0, z / 85.0, 1022, 2) + 0.02 * Terrain.noise(x / 9.0, z / 9.0, 1023));
   }

   /** Where the range's own ground ends and the open ash begins. */
   static boolean ash(int x, int z, double r) {
      return r > IN + 200 && blight(x, z) >= 0.97;
   }

   /** Glades: small openings in the forest, lit from above, where grass and white flowers grow. Above 0 inside one. */
   static double glade(int x, int z) {
      return Terrain.noise(x / 44.0, z / 44.0, 1024) + 0.18 * Terrain.noise(x / 13.0, z / 13.0, 1025) - 0.56;
   }

   /** How damp the ground is, about -1 to 1: moss, fern and weeping spruce in the damp, needles and pine in the dry. */
   static double damp(int x, int z) {
      return 0.8 * Terrain.fbm(x / 130.0, z / 130.0, 1026, 2) + 0.25 * Terrain.noise(x / 31.0, z / 31.0, 1027);
   }

   /** The height the trees stop at here: the line wanders. */
   static double treeLine(int x, int z) {
      return TREE_LINE + 9 * Terrain.noise(x / 60.0, z / 60.0, 1028);
   }
}
