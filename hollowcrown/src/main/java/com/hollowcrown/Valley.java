package com.hollowcrown;

import java.util.concurrent.ConcurrentHashMap;

/**
 * The green valley round the Citadel (overhaul of 2026-12-23, docs/overhaul/valley-land.md): the shape of its land,
 * where its woods stand, and the line that parts it from the mountains. A pure function of x and z, no game classes.
 *
 * The mountains are locked: a column 950 or more from the centre, or on which Terrain.mountain is above 0, is still
 * made by the old code (Terrain.old..., Land, Flora) and must come out block for block as before. Everything else is
 * made here, in ValleyPlants (ground and small plants), ValleyFlora (trees, rocks) and ValleyPaths (the routes).
 * hollowcrown/tools/LockCheck.java proves it.
 */
public final class Valley {
   private static final int LOCK = Region.RANGE_INNER;
   /** No mountain reaches further in than this. */
   private static final int CLEAR = 720;

   private Valley() {
   }

   // ---- the lock ----

   private static final ConcurrentHashMap<Long, long[]> LOCKS = new ConcurrentHashMap<>();

   /** True where the land is the mountains' (or beyond them) and may not change. */
   public static boolean locked(int x, int z) {
      long d = (long) x * x + (long) z * z;
      if (d >= (long) LOCK * LOCK) {
         return true;
      }
      if (d < (long) CLEAR * CLEAR) {
         return false;
      }
      return (locks(x >> 4, z >> 4)[(x & 15) >> 2] >>> ((x & 3) << 4 | z & 15) & 1) != 0;
   }

   /** One bit for each column of a chunk: set where it is locked. */
   private static long[] locks(int cx, int cz) {
      long key = (long) cx << 32 | cz & 0xFFFFFFFFL;
      long[] bits = LOCKS.get(key);
      if (bits == null) {
         bits = new long[4];
         for (int i = 0; i < 256; i++) {
            int x = (cx << 4) + (i >> 4), z = (cz << 4) + (i & 15);
            if ((long) x * x + (long) z * z >= (long) LOCK * LOCK || Terrain.mountain(x, z) > 0) {
               bits[i >> 6] |= 1L << (i & 63);
            }
         }
         LOCKS.put(key, bits);
      }
      return bits;
   }

   /** How much of a chunk is locked: 0 none, 1 some, 2 all. */
   static int locked(int x0, int z0, boolean chunk) {
      long nx = Math.min(Math.abs(x0), Math.abs(x0 + 15)), nz = Math.min(Math.abs(z0), Math.abs(z0 + 15)), fx = Math.max(Math.abs(x0), Math.abs(x0 + 15)), fz = Math.max(Math.abs(z0), Math.abs(z0 + 15));
      if (nx * nx + nz * nz >= (long) LOCK * LOCK) {
         return 2;
      }
      if (fx * fx + fz * fz < (long) CLEAR * CLEAR) {
         return 0;
      }
      long[] b = locks(x0 >> 4, z0 >> 4);
      return (b[0] | b[1] | b[2] | b[3]) == 0 ? 0 : (b[0] & b[1] & b[2] & b[3]) == -1L ? 2 : 1;
   }

   /** True where none of the 4 by 4 columns from x, z on is locked: biomes come in squares of that size. */
   static boolean open(int x, int z) {
      if ((long) x * x + (long) z * z < 710L * 710) {
         return true;
      }
      for (int i = 0; i < 16; i++) {
         if (locked(x + (i >> 2), z + (i & 3))) {
            return false;
         }
      }
      return true;
   }

   /**
    * 1 in the valley proper, 0 near the mountains, where the ground keeps the height it always had so the join shows
    * nowhere; 0 for at least a great tree's reach before the first locked column.
    */
   public static double edge(int x, int z) {
      double r = Math.sqrt((double) x * x + (double) z * z);
      if (r < 625) {
         return 1;
      }
      double out = 1 - Terrain.smooth(845, 920, r);
      return out <= 0 ? 0 : out * (1 - Terrain.smooth(745, 834, Terrain.band(x, z, r)));
   }

   // ---- the land ----

   /** The mounds the three rings of standing stones stand on (Terrain.RINGS), and the hollows where willows grow: x, z, reach, depth. */
   private static final double[][] HOLLOWS = {{-505, 292, 92, 4}, {-70, 640, 104, 4.5}, {-262, -520, 84, 3.5}, {452, -92, 98, 4.5}, {610, -300, 76, 3.5}, {352, 455, 82, 4}, {-640, -120, 70, 3}};

   /** How deep in one of the damp hollows a column lies: 0 outside, 1 in the middle. Their outlines wander. */
   public static double hollow(int x, int z) {
      double best = 0;
      for (double[] h : HOLLOWS) {
         double dx = x - h[0], dz = z - h[1];
         if (Math.abs(dx) > h[2] * 1.6 || Math.abs(dz) > h[2] * 1.6) {
            continue;
         }
         double d = Math.hypot(dx * (h[3] > 4 ? 0.72 : 1.15), dz) / h[2] + 0.34 * Terrain.noise(x / 47.0, z / 47.0, 841) + 0.12 * Terrain.noise(x / 17.0, z / 17.0, 842);
         best = Math.max(best, 1 - Terrain.smooth(0.15, 1, d));
      }
      return best;
   }

   /** How strongly the land rolls, 0 to 1: calm by the crag, the causeway and the gate camps, full from about 450 out. */
   private static double roll(int x, int z, double r) {
      if (r > 560) {
         return 1;
      }
      double full = 0.42 + 0.58 * Terrain.smooth(225, 470, r + 60 * Terrain.noise(x / 120.0, z / 120.0, 811));
      if (r < 380) {
         double t = crag(x, z);
         full *= Terrain.smooth(22, 60, t);
         if (z > 100) {
            full *= Terrain.smooth(9, 44, Math.abs(x) + 0.5 * Math.max(0, z - 216)); // level beside the causeway
         }
      }
      for (Camps.Camp camp : GateCamps.ALL) {
         double dx = x - camp.x(), dz = z - camp.z();
         if (Math.abs(dx) < 110 && Math.abs(dz) < 110) {
            full *= Terrain.smooth(20, 84, Math.sqrt(dx * dx + dz * dz) + 15 * Terrain.noise(x / 33.0, z / 33.0, 820));
         }
      }
      if (Math.abs(x - 280) < 30 && Math.abs(z) < 30) {
         full *= Terrain.smooth(1.5, 28, Math.hypot(x - 280, z)); // the Citadel takes its own level from this column (Palace.Y0)
      }
      return full;
   }

   private static final class GateCamps {
      static final Camps.Camp[] ALL = Camps.ALL.stream().filter(c -> c.size() == Camps.Size.GATE).toArray(Camps.Camp[]::new);
   }

   /** Blocks outside the crag's flat top, as Citadel.rim counts them. */
   static double crag(int x, int z) {
      double a = x / 96.0, b = (z - 31) / 100.0;
      return (Math.sqrt(Math.sqrt(a * a * a * a + b * b * b * b)) - 1) * 98;
   }

   /** The valley's own ground, not levelled for camps: long swells, broad hills with one steeper side, low ridges, shallow vales. */
   private static double land(int x, int z, double r) {
      double roll = roll(x, z, r);
      if (roll <= 0) {
         return Terrain.VALLEY_Y;
      }
      // a bent copy of the map, so no hill is round and no two are alike
      double bx = x + 42 * Terrain.noise(x / 150.0, z / 150.0, 801), bz = z + 42 * Terrain.noise(x / 150.0, z / 150.0, 802);
      double y = 8 * Terrain.fbm(bx / 165.0, bz / 140.0, 803, 2);
      double hill = Terrain.clamp((Terrain.noise(bx / 178.0, bz / 142.0, 804) + 0.22 * Terrain.noise(bx / 64.0, bz / 64.0, 805) - 0.06) / 0.76);
      y += 19 * hill * hill * (1.75 - 0.75 * hill);
      // ridges run north-west in the west and north, north-east in the east, in some stretches only
      double west = 1 - Math.abs(Terrain.noise((bx * 0.8 + bz * 0.6) / 125.0, (bz * 0.8 - bx * 0.6) / 330.0, 806)), east = 1 - Math.abs(Terrain.noise((bx * 0.75 - bz * 0.66) / 125.0, (bz * 0.75 + bx * 0.66) / 330.0, 817));
      double side = Terrain.smooth(-160, 160, x + 0.3 * z), ridge = west + (east - west) * side;
      y += 6.5 * ridge * ridge * ridge * ridge * Terrain.smooth(-0.1, 0.45, Terrain.noise(x / 280.0, z / 280.0, 807));
      y -= 4 * Terrain.smooth(0.25, 0.75, Terrain.noise(bx / 140.0, bz / 190.0, 808));
      y -= hollowDepth(x, z);
      // small rises and dips, and a rough edge to every step so none runs on as a line
      y += 2.3 * Terrain.noise(bx / 50.0, bz / 44.0, 818) + 1.4 * Terrain.noise(x / 23.0, z / 23.0, 809);
      double rough = 0.7 * Terrain.noise(x / 11.0, z / 11.0, 819) + 0.6 * Terrain.noise(x / 5.7, z / 5.7, 810);
      // the whole valley climbs slowly to the mountains' foot
      y += 2.5 * Terrain.smooth(420, 860, r + 80 * Terrain.noise(x / 230.0, z / 230.0, 812));
      return Terrain.VALLEY_Y + roll * (y + 1.2) + rough * Terrain.clamp(3 * roll);
   }

   private static double hollowDepth(int x, int z) {
      double best = 0;
      for (double[] h : HOLLOWS) {
         if (Math.abs(x - h[0]) < h[2] * 1.6 && Math.abs(z - h[1]) < h[2] * 1.6) {
            best = Math.max(best, h[3]);
         }
      }
      return best == 0 ? 0 : best * hollow(x, z);
   }

   /** The old ground without its water: what the valley keeps near the mountains. The rivers' beds there are dry, stony gullies. */
   private static double foot(int x, int z, double r) {
      double g = Terrain.base(x, z, r), d = Terrain.shore(x, z);
      if (d < 40) {
         double low = Terrain.WATER_Y + 1.2 + 0.7 * Terrain.noise(x / 7.0, z / 7.0, 813);
         if (d <= 0) {
            return low;
         }
         g = Math.max(g, Terrain.WATER_Y + 1 + Math.min(2, d * 0.25) - 6 * Terrain.smooth(20, 40, d));
         g = Math.max(low, Math.min(g, Terrain.WATER_Y + 1 + d * 1.6 + 0.02 * d * d * d));
      }
      return g;
   }

   /** The unrounded height of an unlocked column. */
   static double exact(int x, int z) {
      double r = Math.sqrt((double) x * x + (double) z * z), e = edge(x, z);
      double g = e > 0 ? land(x, z, r) : 0;
      for (int[] ring : Terrain.RINGS) {
         double dx = x - ring[0], dz = z - ring[1];
         if (Math.abs(dx) < 90 && Math.abs(dz) < 90) {
            // the standing stones keep their hill, but not the compass-drawn mound it was
            double d = Math.hypot(dx, dz);
            d += Terrain.smooth(14, 40, d) * 13 * Terrain.noise(x / 34.0, z / 34.0, 814);
            g += 7 * (1 - Terrain.smooth(11, 72, d));
         }
      }
      if (e < 1) {
         double f = foot(x, z, r);
         g = f + (g - f) * e;
      }
      if (r > 265 && r < 380 || r > 870) {
         g = Camps.level(g, x, z);
      }
      if (e <= 0 && r > 740) {
         g = bar(g, x, z);
         // a bank wherever the mountains' water comes down to the line: it goes underground here
         for (int i = 0; i < 4; i++) {
            int nx = x + (i == 0 ? 1 : i == 1 ? -1 : 0), nz = z + (i == 2 ? 1 : i == 3 ? -1 : 0);
            if (locked(nx, nz)) {
               int water = Terrain.oldWater(nx, nz);
               if (water != Terrain.NO_WATER) {
                  g = Math.max(g, water + ((Terrain.hash(x, z, 815) & 3) == 0 ? 1 : 0));
               }
            }
         }
      }
      return g;
   }

   /** A low bar of boulders and moss across each riverbed, just inside the line, so the water does not end at a straight edge. */
   private static double bar(double g, int x, int z) {
      if (Terrain.shore(x, z) > 5) {
         return g;
      }
      double near = 99;
      for (int i = 0; i < 16; i++) {
         double a = i * Math.PI / 8;
         for (int d = 1; d < Math.min(14, near); d++) {
            int nx = x + (int) Math.round(d * Math.cos(a)), nz = z + (int) Math.round(d * Math.sin(a));
            if (locked(nx, nz) && Terrain.shore(nx, nz) <= 0) {
               near = d;
               break;
            }
         }
      }
      if (near > 13) {
         return g;
      }
      double lump = 1.3 * Terrain.noise(x / 6.5, z / 6.5, 843) + 0.8 * Terrain.noise(x / 3.0, z / 3.0, 844);
      double rise = (2.4 + lump) * (0.45 + 0.55 * Terrain.smooth(1, 4, near)) * (1 - Terrain.smooth(6, 13, near));
      return Math.max(g, Terrain.WATER_Y + 0.6 + rise);
   }

   /** How far an unlocked column lies in the stony end of a mountain stream, 0 to 1: boulders, gravel, moss and fern. */
   static double sink(int x, int z, double r, double e) {
      if (r < 700 || e > 0.95) {
         return 0;
      }
      double d = Terrain.shore(x, z) + 2.5 * Terrain.noise(x / 6.0, z / 6.0, 816);
      return (1 - e) * (1 - Terrain.smooth(-1, 8, d));
   }

   // ---- where the woods stand ----

   /** Views kept open through the woods towards the castle, from a point on a route: route, distance out, length, half width. */
   private static final double[][] VISTAS = {{Terrain.PASS, 600, 170, 17}, {Terrain.PASS, 810, 120, 15}, {Terrain.FROST_TRAIL, 545, 150, 15}, {Terrain.FROST_TRAIL, 745, 150, 16}, {Terrain.EMBER_TRAIL, 470, 120, 14},
         {Terrain.EMBER_TRAIL, 690, 190, 17}, {Terrain.VERDANT_TRAIL, 610, 150, 18}, {Terrain.VERDANT_TRAIL, 800, 130, 15}};

   private static final class Views {
      /** x, z, the direction to the castle, length, half width. */
      static final double[][] LINES = new double[VISTAS.length][];

      static {
         for (int i = 0; i < LINES.length; i++) {
            double[] v = VISTAS[i];
            double a = Terrain.routeAngle((int) v[0], v[1]);
            LINES[i] = new double[] {v[1] * Math.cos(a), v[1] * Math.sin(a), -Math.cos(a), -Math.sin(a), v[2], v[3]};
         }
      }
   }

   /** Above 0 a wood stands here, below it open meadow: large woods that hang together, with clearings, and islands of trees in the open. */
   public static double woods(int x, int z) {
      double r = Math.sqrt((double) x * x + (double) z * z);
      double w = 0.74 * Terrain.fbm(x / 290.0, z / 290.0, 821, 2) + 0.3 * Terrain.fbm(x / 78.0, z / 78.0, 822, 2) + 0.115;
      // the castle's meadow is open, and opens out gradually: no line anywhere
      w -= 0.36 * (1 - Terrain.smooth(205, 455, r + 95 * Terrain.noise(x / 130.0, z / 130.0, 823)));
      if (r > 200) {
         // each route's side of the valley: meadows to the west, deep woods to the east
         double far = Terrain.smooth(260, 420, r), c = x / r;
         w += far * (c > 0 ? 0.13 * c * c : -0.13 * c * c);
      }
      // clearings
      w -= 0.5 * Terrain.smooth(0.46, 0.68, Terrain.noise(x / 60.0, z / 60.0, 824));
      for (int[] ring : Terrain.RINGS) {
         double dx = x - ring[0], dz = z - ring[1];
         if (Math.abs(dx) < 70 && Math.abs(dz) < 70) {
            w -= 0.6 * (1 - Terrain.smooth(24, 62, Math.hypot(dx, dz) + 9 * Terrain.noise(x / 25.0, z / 25.0, 825)));
         }
      }
      for (double[] v : Views.LINES) {
         double dx = x - v[0], dz = z - v[1], s = dx * v[2] + dz * v[3];
         if (s > -25 && s < v[4]) {
            double side = Math.abs(dx * v[3] - dz * v[2]) + 7 * Terrain.noise(x / 24.0, z / 24.0, 826);
            w -= 0.55 * (1 - Terrain.smooth(v[5] * 0.7, v[5] * 1.7, side)) * Terrain.smooth(-25, 0, s) * (1 - Terrain.smooth(v[4] * 0.6, v[4], s));
         }
      }
      if (z > 200 && r < 520) {
         // the way up to the bridge runs through open meadow, so the avenue stands clear
         w -= 0.45 * (1 - Terrain.smooth(22, 70, ValleyPaths.main(x, z))) * (1 - Terrain.smooth(430, 520, r));
      }
      double e = edge(x, z);
      if (e < 1) {
         double old = 0.8 * Terrain.fbm(x / 330.0, z / 330.0, 95, 2) + 0.2 * Terrain.fbm(x / 70.0, z / 70.0, 93, 2) + 0.1 + 0.3 * Terrain.smooth(770, 940, r);
         w = old + (w - old) * e;
      }
      return w;
   }

   /** Evergreens rather than broad leaves: about -1 to 1. Highest towards Frost. */
   static double cool(int x, int z) {
      double r = Math.sqrt((double) x * x + (double) z * z);
      return 0.95 * Terrain.fbm(x / 230.0, z / 230.0, 831, 2) + 0.12 * Terrain.noise(x / 40.0, z / 40.0, 832) + (r < 1 ? 0 : -0.3 * Terrain.smooth(250, 600, r) * z / r) - (x > 0 ? 0.16 * x / Math.max(r, 1) : 0);
   }

   /** White-trunked young woods rather than old oaks: about -1 to 1. */
   static double pale(int x, int z) {
      return 0.95 * Terrain.fbm(x / 190.0, z / 190.0, 833, 2) + 0.12 * Terrain.noise(x / 36.0, z / 36.0, 834);
   }

   /** The biome of an unlocked column: four greens, each leading over into the next. */
   static int biome(int x, int z) {
      if (crag(x, z) < 60 || woods(x, z) <= 0.02) {
         return Land.B_MEADOW;
      }
      return cool(x, z) > 0.2 || hollow(x, z) > 0.4 ? Land.B_CRIMSON : pale(x, z) > 0.14 ? Land.B_VALLEY : Land.B_AMBER;
   }
}
