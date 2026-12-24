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

   // ---- dunes: wind-shaped crescents, a long back to the wind and a steep lee between two horns ----

   private static double dunes(Shape s, int x, int z, double w) {
      double wx = x + 15 * Terrain.noise(x / 88.0, z / 88.0, 1211), wz = z + 15 * Terrain.noise(x / 88.0, z / 88.0, 1212);
      double u = wx * WIND_X + wz * WIND_Z, v = wz * WIND_X - wx * WIND_Z;
      final double cell = 138;
      int cu = (int) Math.floor(u / cell), cv = (int) Math.floor(v / cell);
      double h4 = 0, best = 0, crest = 0, lee = 0;
      for (int i = cu - 1; i <= cu + 1; i++) {
         for (int j = cv - 1; j <= cv + 1; j++) {
            double q = Land.unit(i, j, 1213);
            double wide = 46 + 46 * q, pv = (j + 0.5 + 0.6 * (Land.unit(i, j, 1214) - 0.5)) * cell, dv = (v - pv) / wide;
            if (dv <= -1 || dv >= 1) {
               continue;
            }
            double t = 1 - dv * dv, lean = 0.7 * (Land.unit(i, j, 1215) - 0.5);
            double line = (i + 0.4 + 0.6 * (Land.unit(i, j, 1216) - 0.5)) * cell + wide * 0.75 * dv * dv * (1 + lean * dv);
            double du = u - line, back = (48 + 48 * q) * (0.45 + 0.55 * t), front = (13 + 17 * q) * (0.45 + 0.55 * t);
            if (du <= -back || du >= front) {
               continue;
            }
            double high = (4 + 10 * q) * t * Math.sqrt(t), k = 1 + du / back;
            double y = high * (du < 0 ? k * k * (2.2 - 1.2 * k) : 1 - Terrain.smooth(0, front, du));
            h4 += y * y * y * y;
            if (y > best) {
               best = y;
               crest = Terrain.clamp(1 - Math.abs(du) / (du < 0 ? 0.22 * back : 0.3 * front)) * Terrain.smooth(1, 5, high);
               lee = du > 0 ? Terrain.smooth(0, 0.25 * front, du) * Terrain.smooth(0, 3, y) : 0;
            }
         }
      }
      double h = Math.sqrt(Math.sqrt(h4)) + 0.7 * Terrain.noise(u / 34.0, v / 60.0, 1217);
      s.crest = w * crest;
      s.lee = w * lee;
      s.trough = w * (1 - Terrain.smooth(0.4, 3, h));
      return h;
   }

   // ---- ridges: long uneven spines of dark rock, broken by gaps ----

   private static double ridges(Shape s, int x, int z, double w) {
      double wx = x + 30 * Terrain.noise(x / 115.0, z / 115.0, 1221) + 7 * Terrain.noise(x / 31.0, z / 31.0, 1222);
      double wz = z + 30 * Terrain.noise(x / 115.0, z / 115.0, 1223) + 7 * Terrain.noise(x / 31.0, z / 31.0, 1224);
      final double cell = 205;
      int cx = (int) Math.floor(wx / cell), cz = (int) Math.floor(wz / cell);
      double h4 = 0, spine = 0;
      for (int i = cx - 1; i <= cx + 1; i++) {
         for (int j = cz - 1; j <= cz + 1; j++) {
            double dx = wx - (i + 0.5 + 0.5 * (Land.unit(i, j, 1225) - 0.5)) * cell, dz = wz - (j + 0.5 + 0.5 * (Land.unit(i, j, 1226) - 0.5)) * cell;
            double q = Land.unit(i, j, 1227), half = 90 + 110 * Land.unit(i, j, 1228), high = 11 + 17 * q, wide = 1.3 * high + 7;
            double far = half + wide;
            if (dx * dx + dz * dz > far * far) {
               continue;
            }
            // neighbours lie much the same way, so the ridges run in families
            double turn = 0.7 + 2.4 * Terrain.noise(i / 3.0, j / 3.0, 1229) + 0.7 * (Land.unit(i, j, 1230) - 0.5), c = Math.cos(turn), n = Math.sin(turn);
            double along = dx * c + dz * n, t = 1 - along * along / (half * half);
            if (t <= 0) {
               continue;
            }
            double bend = 0.0016 * (Land.unit(i, j, 1231) - 0.5) * 2, side = dz * c - dx * n - bend * along * along;
            // one side is steeper than the other
            double p = 1 - Math.abs(side) / (side > 0 ? wide : 1.35 * wide);
            if (p <= 0) {
               continue;
            }
            double seed = Terrain.hash(i, j, 1232) % 997 * 1.37;
            double gap = 0.12 + 0.88 * Terrain.smooth(0.03, 0.26, Math.abs(Terrain.noise(along / 88.0, seed, 1233)));
            double top = gap * (0.78 + 0.42 * Terrain.noise(along / 30.0, seed, 1234)) * Terrain.smooth(0, 0.6, t);
            double y = high * top * p * p * (1.6 - 0.6 * p);
            h4 += y * y * y * y;
            spine = Math.max(spine, Terrain.smooth(0, 0.85, p) * Terrain.smooth(1, 7, high * top));
         }
      }
      s.spine = w * spine;
      double h = Math.sqrt(Math.sqrt(h4));
      return h * (1 + 0.16 * Terrain.noise(x / 21.0, z / 21.0, 1235)) + 1.2 * Terrain.noise(x / 38.0, z / 38.0, 1236);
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
         field(at, x, z, 122, 1262, 0.85, 14, 21);
         field(at, x, z, 57, 1272, 0.5, 8, 4);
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
   private static void field(double[] at, int x, int z, double cell, int salt, double chance, double small, double more) {
      int cx = (int) Math.floor(x / cell), cz = (int) Math.floor(z / cell);
      for (int i = cx - 1; i <= cx + 1; i++) {
         for (int j = cz - 1; j <= cz + 1; j++) {
            if (Land.unit(i, j, salt) > chance) {
               continue;
            }
            double q = Land.unit(i, j, salt + 1), radius = small + more * q;
            double dx = x - (i + 0.5 + 0.7 * (Land.unit(i, j, salt + 2) - 0.5)) * cell, dz = z - (j + 0.5 + 0.7 * (Land.unit(i, j, salt + 3) - 0.5)) * cell;
            double d = dx * dx + dz * dz;
            if (d < 4.2 * radius * radius) {
               crater(at, dx, dz, Math.sqrt(d), radius, radius * (0.2 + 0.1 * Land.unit(i, j, salt + 4)), 0.13 * radius, Terrain.hash(i, j, salt + 5) % 991 * 1.7, 0.2);
            }
         }
      }
   }

   private static void crater(double[] at, double dx, double dz, double d, double radius, double deep, double high, double seed, double bent) {
      double a = d < 0.01 ? 0 : dx / d, b = d < 0.01 ? 0 : dz / d;
      double q = d * (1 + bent * Terrain.noise(1.5 * a + seed, 1.5 * b, 1281)) / radius;
      if (q >= 1.75) {
         return;
      }
      // the rim stands high on one side and is breached on another
      double rim = high * (0.55 + 1.9 * Terrain.noise(1.3 * a + seed, 1.3 * b + 9.5, 1282) + 0.5 * Terrain.noise(3.1 * a + seed, 3.1 * b, 1283));
      double out = 1 - Terrain.smooth(1, 1.75, q);
      if (q < 1) {
         double old = at[0] * 0.3;
         at[0] = old - deep + (deep + rim + at[0] - old) * q * q * (0.6 + 0.4 * q) + 0.1 * deep * (1 - Terrain.smooth(0, 0.3, q));
         at[1] = at[1] * Terrain.smooth(0.7, 1, q);
         at[2] = Math.max(at[2] * q, 1 - q * q);
      } else {
         at[0] += rim * out;
         at[2] *= 1 - 0.5 * out;
      }
      at[1] = Math.max(at[1], (1 - Terrain.smooth(0.05, 0.4, Math.abs(q - 1.03))) * Terrain.clamp(0.55 + rim / (2 * high)));
   }

   // ---- buried land: hummocks in rows, for they lie over the houses of a town ----

   private static double buried(Shape s, int x, int z, double w) {
      double wx = x + 9 * Terrain.noise(x / 60.0, z / 60.0, 1291), wz = z + 9 * Terrain.noise(x / 60.0, z / 60.0, 1292);
      double u = wx * 0.94 + wz * 0.342, v = wz * 0.94 - wx * 0.342;
      final double cu = 53, cv = 44;
      int iu = (int) Math.floor(u / cu), iv = (int) Math.floor(v / cv);
      double h4 = 0, top = 0;
      for (int i = iu - 1; i <= iu + 1; i++) {
         for (int j = iv - 1; j <= iv + 1; j++) {
            double q = Land.unit(i, j, 1293);
            if (q < 0.22) {
               continue;
            }
            double du = u - (i + 0.5 + 0.2 * (Land.unit(i, j, 1294) - 0.5)) * cu, dv = v - (j + 0.5 + 0.2 * (Land.unit(i, j, 1295) - 0.5)) * cv;
            // the drift trails away behind it, down the wind
            double a = du / ((14 + 10 * Land.unit(i, j, 1296)) * (du > 0 ? 1.5 : 1)), b = dv / (12 + 9 * Land.unit(i, j, 1297)), e = a * a * a * a + b * b * b * b;
            if (e >= 1.6) {
               continue;
            }
            double f = 1 - Terrain.smooth(0.2, 1.12, Math.sqrt(Math.sqrt(e))), y = (1 + 5.5 * q * q) * f;
            h4 += y * y * y * y;
            top = Math.max(top, f);
         }
      }
      s.mound = w * top;
      // some quarters lie deeper under the ash than others
      double deep = Terrain.smooth(-0.35, 0.25, Terrain.noise(x / 190.0, z / 190.0, 1298));
      s.mound *= 0.25 + 0.75 * deep;
      return Math.sqrt(Math.sqrt(h4)) * (0.25 + 0.75 * deep) + 1.6 * Terrain.noise(x / 75.0, z / 75.0, 1299);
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
