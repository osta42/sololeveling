package com.hollowcrown;

/**
 * The Greywaste's relief: dunes, ridges, channels, craters, flats and buried land (Waste.lands says which), each a
 * shape of its own, laid over one slow swell (docs/overhaul/outer/ash-land.md). Pure: only position counts.
 *
 * The functions named after a part of the land (crest, spine, floor ...) run from 0 to 1 and are for whoever paints,
 * plants or peoples it. A column is worked out once and remembered for a while, so they cost next to nothing.
 */
public final class WasteLand {
   /** The wind blows this way, a little south of east: dunes and drifts lie by it. */
   public static final double WIND_X = Math.cos(0.28), WIND_Z = Math.sin(0.28);

   /** The one great channel: under the south road at channel-bridge, past rock-crack in its bank. x, z, about every 12 blocks. */
   private static final double[][] GREAT = great();
   private static final double GREAT_REACH = 130;
   private static final double[] GREAT_BOX = box(GREAT);
   /** The crater the small keep stands in: x, z, radius, depth. */
   private static final double[] HOLD = {-1680, -1010, 30, 10};
   /** The eight camps by the fog: the land is quiet round them. (Camps itself is made from this relief, so it cannot be asked.) */
   private static final double[][] EDGE = edge();

   private WasteLand() {
   }

   // ---- what others may ask ----

   /** One column, worked out. */
   private static final class Shape {
      int x, z;
      boolean made;
      double raise;
      double[] land;
      double crest, lee, trough, spine, floor, bank, hard, rim, bowl, flat, mound;
   }

   /** The columns a thread asked for last: a window of 32 by 32, more than a chunk and its border. */
   private static final ThreadLocal<Shape[]> LAST = ThreadLocal.withInitial(() -> new Shape[1024]);

   private static Shape at(int x, int z) {
      Shape[] last = LAST.get();
      int i = x & 31 | (z & 31) << 5;
      Shape s = last[i];
      if (s == null) {
         s = last[i] = new Shape();
      }
      if (!s.made || s.x != x || s.z != z) {
         s.made = false;
         make(s, x, z);
         s.x = x;
         s.z = z;
         s.made = true;
      }
      return s;
   }

   /** Blocks added to the plain here. 0 at the fog wall and at the dark forest's foot (Terrain.wasteFade), so nothing joins with a step. */
   static double raise(int x, int z, double r) {
      return Terrain.wasteFade(r) <= 0 ? 0 : at(x, z).raise;
   }

   private static double open(int x, int z, double v) {
      return v <= 0 ? 0 : v * (1 - Waste.held(x, z));
   }

   /** The sharp top line of a dune. */
   public static double crest(int x, int z) {
      return open(x, z, at(x, z).crest);
   }

   /** The steep, sheltered side of a dune, away from the wind. */
   public static double lee(int x, int z) {
      return open(x, z, at(x, z).lee);
   }

   /** The low ground between dunes, where rock shows. */
   public static double trough(int x, int z) {
      return open(x, z, at(x, z).trough);
   }

   /** A dark ridge: 0 off it, 1 along its top. */
   public static double spine(int x, int z) {
      return open(x, z, at(x, z).spine);
   }

   /** The level floor of a channel. */
   public static double floor(int x, int z) {
      return open(x, z, at(x, z).floor);
   }

   /** The side of a channel, most halfway up. */
   public static double bank(int x, int z) {
      return open(x, z, at(x, z).bank);
   }

   /** Where a channel's bank is hard rock and stands in terraces. */
   public static double hard(int x, int z) {
      return open(x, z, at(x, z).hard);
   }

   /** The broken edge of a crater. */
   public static double rim(int x, int z) {
      return open(x, z, at(x, z).rim);
   }

   /** Inside a crater: 0 at its edge, 1 in the middle, where the strange deposits lie. */
   public static double bowl(int x, int z) {
      return open(x, z, at(x, z).bowl);
   }

   /** The dead level crust. */
   public static double flat(int x, int z) {
      return open(x, z, at(x, z).flat);
   }

   /** A hummock over something buried: 1 on its top. */
   public static double mound(int x, int z) {
      return open(x, z, at(x, z).mound);
   }

   /** How much the column belongs to one kind of land (Waste.DUNES ...): Waste.lands, remembered. */
   public static double land(int x, int z, int kind) {
      return at(x, z).land[kind];
   }

   // ---- one column ----

   private static void make(Shape s, int x, int z) {
      s.raise = s.crest = s.lee = s.trough = s.spine = s.floor = s.bank = s.hard = s.rim = s.bowl = s.flat = s.mound = 0;
      double[] w = s.land = Waste.lands(x, z);
      double r = Math.sqrt((double) x * x + (double) z * z), fade = Terrain.wasteFade(r);
      if (fade <= 0) {
         s.flat = w[Waste.FLATS];
         return;
      }
      double road = Terrain.smooth(14, 90, road(x, z, r)), calm = 1;
      if (r > 2740) {
         for (double[] camp : EDGE) {
            double dx = x - camp[0], dz = z - camp[1], d = dx * dx + dz * dz;
            if (d < 150 * 150) {
               calm = 0.15 + 0.85 * Terrain.smooth(50, 150, Math.sqrt(d));
            }
         }
      }
      double great = great(x, z), free = Terrain.smooth(30, GREAT_REACH, great);
      // one slow swell under everything but the flats
      double h = w[Waste.FLATS] >= 1 ? 0 : (1 - w[Waste.FLATS]) * 5 * Terrain.fbm(x / 330.0, z / 330.0, 1201, 2);
      if (w[Waste.DUNES] > 0) {
         h += w[Waste.DUNES] * dunes(s, x, z, w[Waste.DUNES] * fade) * (0.35 + 0.65 * road);
      }
      if (w[Waste.RIDGES] > 0) {
         h += w[Waste.RIDGES] * (3 + ridges(s, x, z, w[Waste.RIDGES] * fade * road) * road);
      }
      if (w[Waste.CHANNELS] > 0) {
         double deep = (0.3 + 0.7 * road) * free;
         h += w[Waste.CHANNELS] * (4 - channels(s, x, z, w[Waste.CHANNELS] * fade * deep) * deep);
      }
      if (w[Waste.CRATERS] > 0) {
         h += w[Waste.CRATERS] * craters(s, x, z, w[Waste.CRATERS] * fade * road) * road;
      }
      if (w[Waste.FLATS] > 0) {
         // sunk a little below the rest, and the plain's own roll (Terrain.base) taken out again: dead level
         s.flat = w[Waste.FLATS];
         h += w[Waste.FLATS] * (0.35 * Terrain.noise(x / 60.0, z / 60.0, 1202) - 3 - 2.5 * Terrain.fbm(x / 140.0, z / 140.0, 61, 3));
      }
      if (w[Waste.BURIED] > 0) {
         h += w[Waste.BURIED] * buried(s, x, z, w[Waste.BURIED] * fade) * (0.4 + 0.6 * road);
      }
      if (great < GREAT_REACH) {
         h -= greatCut(s, x, z, great);
      }
      s.raise = fade * calm * h;
   }

   // ---- squares of the map: each dune, ridge, crater and hummock is worked out once, from its square's numbers ----

   private static final class Cells {
      private static final double[] NONE = {};
      final double cell;
      private final int half, across;
      private final java.util.concurrent.atomic.AtomicReferenceArray<double[]> made;
      private final java.util.function.IntFunction<java.util.function.IntFunction<double[]>> make;

      Cells(double cell, java.util.function.IntFunction<java.util.function.IntFunction<double[]>> make) {
         this.cell = cell;
         this.half = (int) (3300 / cell) + 3;
         this.across = 2 * this.half + 1;
         this.made = new java.util.concurrent.atomic.AtomicReferenceArray<>(this.across * this.across);
         this.make = make;
      }

      /** What stands in a square, empty if nothing does. Two threads may work it out at once: they get the same. */
      double[] at(int i, int j) {
         int n = (i + this.half) * this.across + j + this.half;
         double[] c = this.made.get(n);
         if (c == null) {
            c = this.make.apply(i).apply(j);
            this.made.set(n, c);
         }
         return c;
      }
   }

   private static final Cells GREAT_DUNES = dunes(186, 1213, 46, 38, 8, 7), SMALL_DUNES = dunes(97, 1313, 24, 20, 2.4, 3.8);
   private static final Cells GREAT_SPINES = spines(262, 1225, 120, 120, 12, 13), SMALL_SPINES = spines(137, 1325, 45, 60, 4, 8);
   private static final Cells GREAT_CRATERS = field(148, 1262, 0.9, 20, 15), SMALL_CRATERS = field(87, 1272, 0.45, 8, 7);
   private static final Cells HALLS = houses(146, 1303, 0.25, 30, 20, 15, 11, 4, 4.5), HOUSES = houses(71, 1293, 0.42, 11, 13, 9, 9, 1.2, 3.6);

   // ---- dunes: wind-shaped crescents, a long back to the wind and a steep lee between two horns ----

   private static double dunes(Shape s, int x, int z, double w) {
      double wx = x + 15 * Terrain.noise(x / 88.0, z / 88.0, 1211) + 30 * Terrain.noise(x / 300.0, z / 300.0, 1218);
      double wz = z + 15 * Terrain.noise(x / 88.0, z / 88.0, 1212) + 30 * Terrain.noise(x / 300.0, z / 300.0, 1219);
      double u = wx * WIND_X + wz * WIND_Z, v = wz * WIND_X - wx * WIND_Z;
      // the ash gathers in seas: great dunes in their middles, small ones at their edges, bare ground between
      double sea = Terrain.noise(x / 210.0, z / 210.0, 1220);
      double[] at = {0, 0, 0, 0};
      dunes(at, u, v, GREAT_DUNES, Terrain.smooth(-0.5, -0.08, sea));
      dunes(at, u, v, SMALL_DUNES, 0.35 + 0.65 * Terrain.smooth(0.3, -0.2, sea));
      // low waves of ash run between them, crest after crest across the wind
      double roll = Terrain.noise(u / 150.0, v / 64.0, 1217), wave = (u + 46 * roll) / 71, f = wave - Math.floor(wave);
      double low = (f < 0.7 ? Terrain.smooth(0, 0.7, f) : 1 - Terrain.smooth(0.7, 1, f)) * (2.1 + 2.6 * Terrain.noise(u / 120.0, v / 120.0, 1207));
      low = Math.max(0, low);
      double h = Math.sqrt(Math.sqrt(at[0] + low * low * low * low));
      s.crest = w * at[2];
      s.lee = w * at[3];
      s.trough = w * (1 - Terrain.smooth(0.2, 1.7, h));
      return h;
   }

   /** One size of dune, one to a square: half width from `wide`, height from `low`, each with so much `more`. */
   private static Cells dunes(double cell, int salt, double wide, double wideMore, double low, double lowMore) {
      return new Cells(cell, i -> j -> {
         double q = Land.unit(i, j, salt), high = low + lowMore * q;
         return new double[] {(j + 0.5 + 0.6 * (Land.unit(i, j, salt + 1) - 0.5)) * cell, wide + wideMore * q, 1.1 * (Land.unit(i, j, salt + 2) - 0.5),
               (i + 0.4 + 0.6 * (Land.unit(i, j, salt + 3) - 0.5)) * cell, 0.35 + 0.55 * Land.unit(i, j, salt + 4), high, 0.75 * wide + wideMore * q, 7 + 1.75 * high};
      });
   }

   /** at: sum of 4th powers, highest, crest, lee. `ash`: how much of their height they have here. */
   private static void dunes(double[] at, double u, double v, Cells cells, double ash) {
      if (ash <= 0) {
         return;
      }
      int cu = (int) Math.floor(u / cells.cell), cv = (int) Math.floor(v / cells.cell);
      for (int i = cu - 1; i <= cu + 1; i++) {
         for (int j = cv - 1; j <= cv + 1; j++) {
            double[] c = cells.at(i, j);
            double wide = c[1], dv = (v - c[0]) / wide;
            if (dv <= -1 || dv >= 1) {
               continue;
            }
            double t = 1 - dv * dv, line = c[3] + wide * c[4] * dv * dv * (1 + c[2] * dv), high = c[5] * ash, thin = 0.45 + 0.55 * t;
            double du = u - line, back = c[6] * thin, front = c[7] * thin;
            if (du <= -back || du >= front) {
               continue;
            }
            high *= t * Math.sqrt(t);
            double k = 1 + du / back, y = high * (du < 0 ? k * k * (2.2 - 1.2 * k) : 1 - Terrain.smooth(0, front, du));
            at[0] += y * y * y * y;
            if (y > at[1]) {
               at[1] = y;
               at[2] = Terrain.clamp(1 - Math.abs(du) / (du < 0 ? 0.22 * back : 0.3 * front)) * Terrain.smooth(1, 5, high);
               at[3] = du > 0 ? Terrain.smooth(0, 0.25 * front, du) * Terrain.smooth(0, 3, y) : 0;
            }
         }
      }
   }

   // ---- ridges: long uneven spines of dark rock, broken by gaps ----

   private static double ridges(Shape s, int x, int z, double w) {
      double wx = x + 30 * Terrain.noise(x / 115.0, z / 115.0, 1221) + 7 * Terrain.noise(x / 31.0, z / 31.0, 1222);
      double wz = z + 30 * Terrain.noise(x / 115.0, z / 115.0, 1223) + 7 * Terrain.noise(x / 31.0, z / 31.0, 1224);
      double[] at = {0, 0};
      spines(at, wx, wz, GREAT_SPINES);
      spines(at, wx, wz, SMALL_SPINES);
      s.spine = w * at[1];
      double h = Math.sqrt(Math.sqrt(at[0])), rough = Terrain.noise(x / 21.0, z / 21.0, 1235);
      return h * (1 + 0.17 * rough) + 2.6 * Terrain.noise(x / 52.0, z / 52.0, 1236) + 0.5 * rough;
   }

   /** One size of ridge, one to a square: half its length from `half`, height from `low`. */
   private static Cells spines(double cell, int salt, double half, double halfMore, double low, double lowMore) {
      return new Cells(cell, i -> j -> {
         double lies = half + halfMore * Land.unit(i, j, salt + 3), high = low + lowMore * Land.unit(i, j, salt + 2), wide = 1.45 * high + 7, far = lies + 1.35 * wide;
         // neighbours lie much the same way, so the ridges run in families; each bends a little
         double turn = 0.7 + 1.6 * Terrain.noise(i * cell / 900, j * cell / 900, 1229) + 0.8 * (Land.unit(i, j, salt + 4) - 0.5);
         return new double[] {(i + 0.5 + 0.6 * (Land.unit(i, j, salt) - 0.5)) * cell, (j + 0.5 + 0.6 * (Land.unit(i, j, salt + 1) - 0.5)) * cell, lies, high, wide, far * far,
               Math.cos(turn), Math.sin(turn), 0.0022 * (Land.unit(i, j, salt + 5) - 0.5), Terrain.hash(i, j, salt + 6) % 997 * 1.37};
      });
   }

   /** at: sum of 4th powers, how much of a spine. */
   private static void spines(double[] at, double x, double z, Cells cells) {
      int cx = (int) Math.floor(x / cells.cell), cz = (int) Math.floor(z / cells.cell);
      for (int i = cx - 1; i <= cx + 1; i++) {
         for (int j = cz - 1; j <= cz + 1; j++) {
            double[] c = cells.at(i, j);
            double dx = x - c[0], dz = z - c[1];
            if (dx * dx + dz * dz > c[5]) {
               continue;
            }
            double high = c[3], wide = c[4], along = dx * c[6] + dz * c[7], t = 1 - along * along / (c[2] * c[2]);
            if (t <= 0) {
               continue;
            }
            // one side is steeper than the other
            double side = dz * c[6] - dx * c[7] - c[8] * along * along;
            double p = 1 - Math.abs(side) / (side > 0 ? wide : 1.35 * wide);
            if (p <= 0) {
               continue;
            }
            // passes: the spine sinks to a low saddle where this noise crosses 0
            double seed = c[9], gap = Math.abs(Terrain.noise(along / 125.0, seed, 1233));
            double top = (0.12 + 0.88 * Terrain.smooth(-0.1, 0.3, gap)) * (0.86 + 0.3 * Terrain.noise(along / 47.0, seed, 1234) + 0.16 * Terrain.noise(along / 15.0, seed, 1237)) * Terrain.smooth(0, 0.55, t);
            // loose talus below, bare rock standing steeper out of it, a narrow top to walk on
            double y = high * top * (0.42 * Terrain.smooth(0, 0.75, p) + 0.58 * Terrain.smooth(0.42, 0.95, p));
            at[0] += y * y * y * y;
            at[1] = Math.max(at[1], Terrain.smooth(0, 0.85, p) * Terrain.smooth(1, 7, high * top));
         }
      }
   }

   // ---- channels: a net of winding dry valleys with side gullies ----

   /** Blocks to the nearest line where the noise is 0: a winding line that never crosses itself, every channel as wide as the next. */
   private static double line(double x, double z, double size, int salt) {
      double n = Terrain.noise(x / size, z / size, salt), e = 0.02;
      double gx = (Terrain.noise(x / size + e, z / size, salt) - n) / e, gz = (Terrain.noise(x / size, z / size + e, salt) - n) / e;
      return Math.abs(n) * size / Math.sqrt(gx * gx + gz * gz + 0.03);
   }

   /** A bank: 0 at the floor, 1 at the lip; three ledges where the rock is hard. */
   private static double climb(double t, double hard) {
      double soft = t * t * (3 - 2 * t);
      if (hard <= 0 || t <= 0 || t >= 1) {
         return soft;
      }
      double n = Math.floor(3 * t);
      return soft + (0.8 * hard) * ((n + Terrain.smooth(0.25, 1, 3 * t - n)) / 3 - soft);
   }

   /** Blocks cut out of the plain. */
   private static double channels(Shape s, int x, int z, double w) {
      double wx = x + 20 * Terrain.noise(x / 72.0, z / 72.0, 1241), wz = z + 20 * Terrain.noise(x / 72.0, z / 72.0, 1242);
      double d = line(wx, wz, 265, 1243);
      double wide = 9 + 6 * Terrain.noise(x / 170.0, z / 170.0, 1244), side = 21, deep = 10 + 5 * Terrain.noise(x / 290.0, z / 290.0, 1245);
      double cut = 0, floor = 0, bank = 0;
      if (d < wide + side) {
         double t = Terrain.clamp((d - wide) / side), hard = Terrain.smooth(0, 0.3, Terrain.noise(x / 105.0, z / 105.0, 1246));
         cut = deep * (1 - climb(t, hard));
         floor = 1 - Terrain.smooth(0, 0.2, t);
         bank = 4 * t * (1 - t);
         s.hard = w * bank * hard;
      }
      if (d > wide && d < 120) {
         // side gullies, deepest where they run out into the channel
         double g = line(wx, wz, 118, 1247), t = Terrain.clamp((g - 2) / 11);
         if (t < 1) {
            double y = 0.5 * deep * (1 - Terrain.smooth(wide, 120, d)) * (1 - t * t * (3 - 2 * t));
            cut = Math.sqrt(Math.sqrt(cut * cut * cut * cut + y * y * y * y));
            floor = Math.max(floor, 0.6 * (1 - t) * Terrain.smooth(0.5, 3, y));
         }
      }
      s.floor = w * floor;
      s.bank = w * bank;
      return cut;
   }

   private static double[][] great() {
      int[] site = Waste.beside(Terrain.VERDANT_TRAIL, 1940, 0), east = Waste.beside(Terrain.VERDANT_TRAIL, 1940, -55), west = Waste.beside(Terrain.VERDANT_TRAIL, 1940, 55);
      if (east[0] < west[0]) {
         int[] swap = east;
         east = west;
         west = swap;
      }
      double[][] p = {{470, 1990}, {390, 1945}, {290, 1990}, {180, 1925}, {east[0], east[1]}, {site[0], site[1]}, {west[0], west[1]}, {-120, 2010}, {-215, 1985}, {-300, 2060},
            {-395, 2070}, {-478, 2113}, {-560, 2100}, {-625, 2170}, {-720, 2160}, {-800, 2090}, {-880, 2085}};
      java.util.List<double[]> out = new java.util.ArrayList<>();
      for (int i = 1; i + 2 < p.length; i++) {
         for (int k = 0; k < 8; k++) {
            double t = k / 8.0;
            double[] at = new double[2];
            for (int c = 0; c < 2; c++) {
               double a = p[i - 1][c], b = p[i][c], e = p[i + 1][c], f = p[i + 2][c];
               at[c] = 0.5 * (2 * b + (e - a) * t + (2 * a - 5 * b + 4 * e - f) * t * t + (3 * b - a - 3 * e + f) * t * t * t);
            }
            out.add(at);
         }
      }
      return out.toArray(new double[0][]);
   }

   private static double[] box(double[][] line) {
      double[] b = {1e9, -1e9, 1e9, -1e9};
      for (double[] p : line) {
         b[0] = Math.min(b[0], p[0]);
         b[1] = Math.max(b[1], p[0]);
         b[2] = Math.min(b[2], p[1]);
         b[3] = Math.max(b[3], p[1]);
      }
      return b;
   }

   /** Blocks to the great channel's middle line; GREAT_REACH if farther. */
   private static double great(int x, int z) {
      if (x < GREAT_BOX[0] - GREAT_REACH || x > GREAT_BOX[1] + GREAT_REACH || z < GREAT_BOX[2] - GREAT_REACH || z > GREAT_BOX[3] + GREAT_REACH) {
         return GREAT_REACH;
      }
      double best = GREAT_REACH * GREAT_REACH;
      for (int i = 1; i < GREAT.length; i++) {
         double ax = GREAT[i - 1][0], az = GREAT[i - 1][1], dx = GREAT[i][0] - ax, dz = GREAT[i][1] - az;
         double t = Terrain.clamp(((x - ax) * dx + (z - az) * dz) / (dx * dx + dz * dz)), ex = x - ax - t * dx, ez = z - az - t * dz;
         best = Math.min(best, ex * ex + ez * ez);
      }
      return Math.sqrt(best);
   }

   /** 10 deep; 26 wide halfway up at the bridge, wider and easier away from it, dying out at both ends. */
   private static double greatCut(Shape s, int x, int z, double d) {
      double sx = x - GREAT_SITE[0], sz = z - GREAT_SITE[1], away = Terrain.smooth(35, 110, Math.sqrt(sx * sx + sz * sz));
      double wide = 7 + away * (3 + 5 * Terrain.noise(x / 120.0, z / 120.0, 1251)), side = 12 + 10 * away;
      double cx = x + 480, cz = z - 2130, rock = 1 - Terrain.smooth(24, 60, Math.sqrt(cx * cx + cz * cz));
      side -= 8 * rock;
      double t = Terrain.clamp((d - wide) / side);
      if (t >= 1) {
         return 0;
      }
      double ends = Terrain.smooth(GREAT_BOX[0], GREAT_BOX[0] + 120, x) * (1 - Terrain.smooth(GREAT_BOX[1] - 120, GREAT_BOX[1], x));
      double hard = Math.max(rock, away * Terrain.smooth(-0.1, 0.25, Terrain.noise(x / 105.0, z / 105.0, 1246)));
      double bank = 4 * t * (1 - t);
      s.floor = Math.max(s.floor, ends * (1 - Terrain.smooth(0, 0.2, t)));
      s.bank = Math.max(s.bank, ends * bank);
      s.hard = Math.max(s.hard, ends * bank * hard);
      return ends * (10 + 1.5 * away * Terrain.noise(x / 90.0, z / 90.0, 1252)) * (1 - climb(t, hard));
   }

   private static final int[] GREAT_SITE = Waste.beside(Terrain.VERDANT_TRAIL, 1940, 0);

   // ---- craters: old and young, the young cut into the old ----

   private static double craters(Shape s, int x, int z, double w) {
      double hx = x - HOLD[0], hz = z - HOLD[1], hold = Math.sqrt(hx * hx + hz * hz);
      double h = 1.5 * Terrain.noise(x / 55.0, z / 55.0, 1261), clear = Terrain.smooth(50, 95, hold);
      double[] at = {h, 0, 0};
      if (clear > 0) {
         field(at, x, z, GREAT_CRATERS);
         field(at, x, z, SMALL_CRATERS);
         at[0] = h + (at[0] - h) * clear;
         at[1] *= clear;
         at[2] *= clear;
      }
      if (hold < 60) {
         crater(at, hx, hz, hold, HOLD[2], HOLD[3], 0.07 * HOLD[2], 77.7, 0.05);
      }
      s.rim = w * at[1];
      s.bowl = w * at[2];
      return at[0];
   }

   /** One size of crater, one to a square at most. */
   private static Cells field(double cell, int salt, double chance, double small, double more) {
      return new Cells(cell, i -> j -> {
         if (Land.unit(i, j, salt) > chance) {
            return Cells.NONE;
         }
         double radius = small + more * Land.unit(i, j, salt + 1);
         return new double[] {(i + 0.5 + 0.95 * (Land.unit(i, j, salt + 2) - 0.5)) * cell, (j + 0.5 + 0.95 * (Land.unit(i, j, salt + 3) - 0.5)) * cell, radius,
               radius * (0.2 + 0.1 * Land.unit(i, j, salt + 4)), Terrain.hash(i, j, salt + 5) % 991 * 1.7};
      });
   }

   private static void field(double[] at, int x, int z, Cells cells) {
      int cx = (int) Math.floor(x / cells.cell), cz = (int) Math.floor(z / cells.cell);
      for (int i = cx - 1; i <= cx + 1; i++) {
         for (int j = cz - 1; j <= cz + 1; j++) {
            double[] c = cells.at(i, j);
            if (c.length == 0) {
               continue;
            }
            double dx = x - c[0], dz = z - c[1], d = dx * dx + dz * dz;
            if (d < 4.2 * c[2] * c[2]) {
               crater(at, dx, dz, Math.sqrt(d), c[2], c[3], 0.13 * c[2], c[4], 0.2);
            }
         }
      }
   }

   private static void crater(double[] at, double dx, double dz, double d, double radius, double deep, double high, double seed, double bent) {
      double a = d < 0.01 ? 0 : dx / d, b = d < 0.01 ? 0 : dz / d;
      double q = d * (1 + bent * Terrain.noise(a + seed, b, 1281)) / radius;
      if (q >= 1.75) {
         return;
      }
      // the rim stands high on one side and is breached on another
      double rim = high * (0.7 + 1.5 * Terrain.noise(0.8 * a + seed, 0.8 * b + 9.5, 1282) + 0.35 * Terrain.noise(1.9 * a + seed, 1.9 * b, 1283));
      double out = 1 - Terrain.smooth(1, 1.75, q);
      if (q < 1) {
         double old = at[0] * 0.3;
         double up = Math.max(0, (q - 0.27) / 0.73); // a level middle, then the wall
         at[0] = old - deep + (deep + rim + at[0] - old) * Math.pow(up, 1.6) + 0.1 * deep * (1 - Terrain.smooth(0, 0.3, q));
         at[1] = at[1] * Terrain.smooth(0.7, 1, q);
         at[2] = Math.max(at[2] * q, 1 - q * q);
      } else {
         at[0] += rim * out;
         at[2] *= 1 - 0.5 * out;
      }
      at[1] = Math.max(at[1], (1 - Terrain.smooth(0.05, 0.4, Math.abs(q - 1.03))) * Terrain.clamp(0.55 + rim / (2 * high)));
   }

   // ---- buried land: hummocks that keep the lines of the town below them ----

   private static double buried(Shape s, int x, int z, double w) {
      double wx = x + 9 * Terrain.noise(x / 50.0, z / 50.0, 1291) + 45 * Terrain.noise(x / 230.0, z / 230.0, 1300);
      double wz = z + 9 * Terrain.noise(x / 50.0, z / 50.0, 1292) + 45 * Terrain.noise(x / 230.0, z / 230.0, 1301);
      double u = wx * 0.94 + wz * 0.342, v = wz * 0.94 - wx * 0.342;
      // some quarters lie deeper under the ash than others, some were never built on
      double town = Terrain.smooth(-0.3, 0.2, Terrain.noise(x / 165.0, z / 165.0, 1298));
      double[] at = {0, 0};
      houses(at, u, v, HALLS, 1);
      if (town > 0) {
         houses(at, u, v, HOUSES, town);
      }
      s.mound = w * at[1];
      return Math.sqrt(Math.sqrt(at[0])) + 1.8 * Terrain.noise(x / 75.0, z / 75.0, 1299);
   }

   /** Hummocks of one size, one to a square at most, long along the street or across it. */
   private static Cells houses(double cell, int salt, double none, double longs, double longMore, double wide, double wideMore, double high, double highMore) {
      return new Cells(cell, i -> j -> {
         double q = Land.unit(i, j, salt), a = longs + longMore * Land.unit(i, j, salt + 3), b = wide + wideMore * Land.unit(i, j, salt + 4);
         boolean turned = (Terrain.hash(i, j, salt + 5) & 64) != 0;
         return q < none ? Cells.NONE : new double[] {(i + 0.5 + 0.6 * (Land.unit(i, j, salt + 1) - 0.5)) * cell, (j + 0.5 + 0.6 * (Land.unit(i, j, salt + 2) - 0.5)) * cell,
               turned ? b : a, turned ? a : b, high + highMore * (q - none) / (1 - none)};
      });
   }

   /** at: sum of 4th powers, how much of a top. */
   private static void houses(double[] at, double u, double v, Cells cells, double stand) {
      int iu = (int) Math.floor(u / cells.cell), iv = (int) Math.floor(v / cells.cell);
      for (int i = iu - 1; i <= iu + 1; i++) {
         for (int j = iv - 1; j <= iv + 1; j++) {
            double[] c = cells.at(i, j);
            if (c.length == 0) {
               continue;
            }
            // the drift trails away behind it, down the wind
            double du = u - c[0], a = du / (du > 0 ? 1.45 * c[2] : c[2]), b = (v - c[1]) / c[3], e = a * a * a * a + b * b * b * b;
            if (e >= 1.6) {
               continue;
            }
            double f = 1 - Terrain.smooth(0.15, 1.12, Math.sqrt(Math.sqrt(e))), y = c[4] * stand * f;
            at[0] += y * y * y * y;
            at[1] = Math.max(at[1], f * Terrain.smooth(0.3, 2, y));
         }
      }
   }

   // ---- roads and camps ----

   /** Blocks to the nearest road, right near one and 999 far from all: only the one road that can be near is asked. */
   private static double road(int x, int z, double r) {
      int ax = Math.abs(x), az = Math.abs(z);
      if (Math.min(ax, az) > 360) {
         return 999;
      }
      return Terrain.across(ax > az ? x < 0 ? Terrain.PASS : Terrain.EMBER_TRAIL : z < 0 ? Terrain.FROST_TRAIL : Terrain.VERDANT_TRAIL, r, Math.atan2(z, x));
   }

   private static double[][] edge() {
      double[][] out = new double[8][];
      for (int i = 0; i < 8; i++) {
         double a = Terrain.routeAngle(i / 2, 2900) + (i & 1) * Math.PI / 4;
         out[i] = new double[] {2900 * Math.cos(a), 2900 * Math.sin(a)};
      }
      return out;
   }
}
