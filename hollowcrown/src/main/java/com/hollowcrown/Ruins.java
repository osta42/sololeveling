package com.hollowcrown;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * The old kingdom's ruins in the meadows (owner's form, 2026-12-21: standing stones and shrines, old farmsteads
 * and wells, broken bridges, statues of the old kingdom, overgrown watchtowers). The standing stones are Terrain.RINGS;
 * the rest are here. Hand-designed shapes like the trees, set down at fixed places that are the same in every world.
 * No game classes.
 */
public final class Ruins {
   public static final int TOWER = 0, FARM = 1, SHRINE = 2, STATUE = 3, BRIDGE = 4;
   public static final String[] NAMES = {"watchtower", "farmstead", "shrine", "statue", "bridge"};
   /** Blocks from the centre each kind covers. */
   public static final int[] REACH = {10, 15, 6, 6, 13};
   /** How many of each stand in the valley (Claude's default, 2026-12-22; the owner can change them). */
   public static final int[] COUNT = {4, 6, 6, 8, 3};
   /** No two ruins stand closer than this. */
   private static final int APART = 110;

   /** `y` is the ground the shape stands on; `turn` quarter turns; `variant` picks the shape. */
   public record Site(int kind, int x, int z, int y, int turn, int variant) {
   }

   private static final int[][] SIDES = {{1, 0, Mat.WEST}, {-1, 0, Mat.EAST}, {0, 1, Mat.NORTH}, {0, -1, Mat.SOUTH}};
   /** Two broken bridges on the small streams, away from the trails: {x0, z0, x1, z1} is the stretch searched. */
   private static final int[][] BRIDGE_REACHES = {{870, 347, 540, 244}, {527, 225, 521, -50}, {640, 695, 200, 588}};

   public static final Trees.Shape[][] SHAPES = new Trees.Shape[5][];
   public static final List<Site> SITES;

   static {
      SHAPES[TOWER] = many(3, 9101, Ruins::tower);
      SHAPES[FARM] = many(3, 9102, Ruins::farm);
      SHAPES[SHRINE] = many(3, 9103, Ruins::shrine);
      SHAPES[STATUE] = many(4, 9104, Ruins::statue);
      SHAPES[BRIDGE] = many(2, 9105, Ruins::bridge);
      for (int k = 0; k < 5; k++) {
         Trees.ALL.put("ruin: " + NAMES[k], SHAPES[k]);
      }
      SITES = List.copyOf(sites());
   }

   private Ruins() {
   }

   private interface Maker {
      Trees.Shape make(Random rnd, int i);
   }

   private static Trees.Shape[] many(int n, long seed, Maker maker) {
      Trees.Shape[] out = new Trees.Shape[n];
      for (int i = 0; i < n; i++) {
         out[i] = maker.make(new Random(seed * 7919 + i * 104729L), i);
      }
      return out;
   }

   /** True within `reach` blocks of a ruin's own footprint: trees keep off. */
   static boolean near(int x, int z, int reach) {
      for (Site s : SITES) {
         int r = reach + (s.kind == TOWER ? 5 : REACH[s.kind] - 2);
         if (Math.abs(x - s.x) <= r && Math.abs(z - s.z) <= r) {
            return true;
         }
      }
      return false;
   }

   // ---- where they stand ----

   private static List<Site> sites() {
      List<Site> out = new ArrayList<>();
      bridges(out);
      // towers on the knolls first, then farms in the open, shrines anywhere quiet, statues beside the trails
      for (int kind = 0; kind < 4; kind++) {
         int[] perQuarter = new int[4];
         int each = (COUNT[kind] + 3) / 4, placed = 0;
         List<int[]> order = new ArrayList<>();
         int step = kind == STATUE ? 3 : 8;
         for (int x = -936; x <= 936; x += step) {
            for (int z = -936; z <= 936; z += step) {
               order.add(new int[] {x, z, Terrain.hash(x, z, 930 + kind)});
            }
         }
         order.sort((a, b) -> Integer.compare(a[2], b[2]));
         for (int pass = 0; pass < 2 && placed < COUNT[kind]; pass++) {
            for (int[] c : order) {
               int x = c[0], z = c[1], q = (x < 0 ? 1 : 0) + (z < 0 ? 2 : 0);
               if (placed >= COUNT[kind] || pass == 0 && perQuarter[q] >= each || !fits(kind, x, z) || crowded(out, kind, x, z)) {
                  continue;
               }
               out.add(new Site(kind, x, z, Terrain.height(x, z), c[2] >>> 8 & 3, (c[2] >>> 12 & 0xFF) % SHAPES[kind].length));
               perQuarter[q]++;
               placed++;
            }
         }
      }
      return out;
   }

   private static boolean crowded(List<Site> sites, int kind, int x, int z) {
      for (Site s : sites) {
         if (Math.hypot(x - s.x, z - s.z) < (kind == STATUE ? 75 : APART)) {
            return true;
         }
      }
      return false;
   }

   private static boolean fits(int kind, int x, int z) {
      double r = Math.hypot(x, z);
      if (r < Region.PALACE + 110 || r > Region.RANGE_INNER - 70) {
         return false;
      }
      int reach = REACH[kind];
      double way = Terrain.trail(x, z);
      if (kind == STATUE ? way < 6 || way > 11 : kind == FARM ? way < 22 || way > 130 : way < reach + 8 || way > 160) {
         return false;
      }
      if (Terrain.shore(x, z) < reach + 8 || Camps.near(x, z, reach + 14)) {
         return false;
      }
      for (int[] ring : Terrain.RINGS) {
         if (Math.hypot(x - ring[0], z - ring[1]) < 70) {
            return false;
         }
      }
      int h = Terrain.height(x, z), lo = h, hi = h;
      for (int i = 0; i < 16; i++) {
         double a = i * Math.PI / 4, d = i < 8 ? reach : reach * 0.5;
         int px = x + (int) Math.round(d * Math.cos(a)), pz = z + (int) Math.round(d * Math.sin(a));
         if (Terrain.water(px, pz) != Terrain.NO_WATER) {
            return false;
         }
         int g = Terrain.height(px, pz);
         lo = Math.min(lo, g);
         hi = Math.max(hi, g);
      }
      if (hi - lo > (kind == FARM ? 2 : 3)) {
         return false;
      }
      double woods = Flora.woods(x, z);
      if (kind == FARM) {
         return woods < -0.08;
      }
      if (kind == TOWER) {
         // on a rise: nothing 24 blocks away stands higher
         for (int i = 0; i < 8; i++) {
            if (Terrain.height(x + (int) Math.round(24 * Math.cos(i * Math.PI / 4)), z + (int) Math.round(24 * Math.sin(i * Math.PI / 4))) > h) {
               return false;
            }
         }
         return h >= Terrain.VALLEY_Y + 3 && woods < 0.05;
      }
      return kind != STATUE || woods < 0.12;
   }

   private static void bridges(List<Site> out) {
      for (int[] reach : BRIDGE_REACHES) {
         boolean alongZ = Math.abs(reach[3] - reach[1]) > Math.abs(reach[2] - reach[0]);
         int bestX = 0, bestZ = 0;
         double best = -1;
         for (int i = 0; i <= 60; i++) {
            int x = reach[0] + (reach[2] - reach[0]) * i / 60, z = reach[1] + (reach[3] - reach[1]) * i / 60;
            // the middle of the water, looking across the stream
            int first = Integer.MAX_VALUE, last = Integer.MIN_VALUE;
            for (int d = -14; d <= 14; d++) {
               if (Terrain.water(alongZ ? x + d : x, alongZ ? z : z + d) != Terrain.NO_WATER) {
                  first = Math.min(first, d);
                  last = Math.max(last, d);
               }
            }
            if (first > last || last - first > 9) {
               continue;
            }
            int mid = (first + last) / 2, cx = alongZ ? x + mid : x, cz = alongZ ? z : z + mid;
            int ha = Terrain.height(alongZ ? cx - 9 : cx, alongZ ? cz : cz - 9), hb = Terrain.height(alongZ ? cx + 9 : cx, alongZ ? cz : cz + 9);
            // low banks of the same height, so both ends meet the ground
            double score = Math.min(Terrain.trail(cx, cz), 120) - 8 * (last - first) - 25 * Math.abs(ha - hb) - 10 * Math.max(0, Math.min(ha, hb) - Terrain.WATER_Y - 3);
            for (double[] pond : Terrain.PONDS) {
               if (Math.hypot(cx - pond[0], cz - pond[1]) < pond[2] + 30) {
                  score = -1;
               }
            }
            if (Terrain.trail(cx, cz) > 45 && score > best && Math.abs(ha - hb) <= 2) {
               best = score;
               bestX = cx;
               bestZ = cz;
            }
         }
         if (best > 0) {
            int a = Terrain.height(alongZ ? bestX - 9 : bestX, alongZ ? bestZ : bestZ - 9), b = Terrain.height(alongZ ? bestX + 9 : bestX, alongZ ? bestZ : bestZ + 9);
            out.add(new Site(BRIDGE, bestX, bestZ, Math.max(Terrain.WATER_Y, Math.min(a, b)), alongZ ? 0 : 1, out.size() % 2));
            if (out.size() > 1 && Math.hypot(out.get(out.size() - 1).x - out.get(out.size() - 2).x, out.get(out.size() - 1).z - out.get(out.size() - 2).z) < 200) {
               out.remove(out.size() - 1);
            }
         }
      }
   }

   // ---- the shapes ----

   /** Dressed stone, mossier near the ground. */
   private static int brick(Trees.B b, int y) {
      double u = b.r(), moss = y < 2 ? 0.42 : 0.2;
      return u < moss ? Mat.MOSSY_BRICKS : u < moss + 0.22 ? Mat.CRACKED_BRICKS : Mat.STONE_BRICKS;
   }

   /** Fieldstone, for farm walls and wells. */
   private static int field(Trees.B b, int y) {
      double u = b.r();
      return u < (y < 1 ? 0.45 : 0.28) ? Mat.MOSSY_COBBLE : u < 0.78 ? Mat.COBBLE : u < 0.9 ? Mat.STONE : Mat.ANDESITE;
   }

   /** The old kingdom's pale stone, as in the palace wall. */
   private static int pale(Trees.B b) {
      return b.r() < 0.28 ? Mat.CALCITE : Mat.DIORITE;
   }

   /** Stone under everything that stands on the ground, so nothing hangs over a dip. */
   private static void footing(Trees.B b, int depth, int mat) {
      for (Map.Entry<Integer, Integer> e : new ArrayList<>(b.vox.entrySet())) {
         int k = e.getKey(), x = (k & 1023) - 512, z = (k >> 10 & 1023) - 512, y = (k >> 20 & 1023) - 512;
         if (y == 0 && !Mat.soft(e.getValue()) && Mat.kind(e.getValue()) != Mat.FENCE) {
            for (int d = 1; d <= depth; d++) {
               if (b.empty(x, -d, z)) {
                  b.hard(x, -d, z, mat);
               }
            }
         }
      }
   }

   /** Vines hanging down the outer faces of the stonework. */
   private static void vines(Trees.B b, double chance, int from, int longest) {
      for (Map.Entry<Integer, Integer> e : new ArrayList<>(b.vox.entrySet())) {
         int k = e.getKey(), x = (k & 1023) - 512, z = (k >> 10 & 1023) - 512, y = (k >> 20 & 1023) - 512;
         if (y < from || Mat.soft(e.getValue()) || b.r() >= chance) {
            continue;
         }
         int[] side = SIDES[b.rnd.nextInt(4)];
         int vx = x + side[0], vz = z + side[1], n = 2 + b.rnd.nextInt(longest);
         for (int i = 0; i < n && y - i >= 0 && b.empty(vx, y - i, vz) && !b.empty(x, y - i, z); i++) {
            b.soft(vx, y - i, vz, Mat.of(Mat.VINES, side[2]));
         }
      }
   }

   private static void moss(Trees.B b, double chance) {
      for (Map.Entry<Integer, Integer> e : new ArrayList<>(b.vox.entrySet())) {
         int k = e.getKey(), x = (k & 1023) - 512, z = (k >> 10 & 1023) - 512, y = (k >> 20 & 1023) - 512;
         if (y >= 0 && Mat.kind(e.getValue()) == Mat.PLAIN && e.getValue() != Mat.WATER && b.empty(x, y + 1, z) && b.r() < chance) {
            b.soft(x, y + 1, z, Mat.MOSS_CARPET);
         }
      }
   }

   private static void leaves(Trees.B b, double cx, double cy, double cz, double radius, int leaf, int leaf2) {
      int n = (int) Math.ceil(radius);
      for (int x = -n; x <= n; x++) {
         for (int y = -n; y <= n; y++) {
            for (int z = -n; z <= n; z++) {
               double d = Math.sqrt(x * x + y * y * 1.6 + z * z);
               if (d <= radius - 0.9 * b.r()) {
                  b.soft((int) Math.round(cx) + x, (int) Math.round(cy) + y, (int) Math.round(cz) + z, b.r() < 0.3 ? leaf2 : leaf);
               }
            }
         }
      }
   }

   /**
    * A round watchtower, seven across, one side fallen in; what is left of a timber floor; a tree grown up inside
    * it whose crown comes out of the broken top; vines down the walls and rubble where the wall fell.
    */
   private static Trees.Shape tower(Random rnd, int i) {
      Trees.B b = new Trees.B(rnd);
      int high = 15 + 2 * i;
      double radius = 4.4, fallen = b.r() * Math.PI * 2;
      for (int x = -5; x <= 5; x++) {
         for (int z = -5; z <= 5; z++) {
            double d = Math.hypot(x, z);
            if (d > radius + 0.1) {
               continue;
            }
            if (d <= radius - 1.15) {
               // inside: a few boards of the first floor
               if (Terrain.noise(x * 0.7 + i * 5, z * 0.7, 612) > 0.1 && (x != 0 || z != 0)) {
                  b.hard(x, 6, z, Mat.SPRUCE_PLANKS);
               }
               continue;
            }
            double off = Math.abs(Math.atan2(Math.sin(Math.atan2(z, x) - fallen), Math.cos(Math.atan2(z, x) - fallen)));
            int top = (int) Math.round(high - (high - 4) * Math.max(0, 1 - off / 1.25) - 2.5 * (0.5 + 0.5 * Terrain.noise(x * 0.9 + i * 7, z * 0.9, 611)));
            for (int y = 0; y < top; y++) {
               boolean door = z >= 4 && x == 0 && y < 3;
               boolean slit = (y == 4 || y == 5 || y == 9 || y == 10) && (x == 0 && z < 0 || z == 0);
               if (!door && !slit) {
                  b.hard(x, y, z, brick(b, y));
               }
            }
            if (top >= high - 2 && (x + z & 1) == 0) {
               b.hard(x, top, z, brick(b, top));
            }
         }
      }
      // rubble where the wall came down
      for (int n = 0; n < 16; n++) {
         double a = fallen + (b.r() - 0.5) * 1.1, d = 4.5 + b.r() * 4.5;
         int x = (int) Math.round(d * Math.cos(a)), z = (int) Math.round(d * Math.sin(a));
         b.hard(x, 0, z, brick(b, 0));
         if (b.r() < 0.3) {
            b.hard(x, 1, z, brick(b, 0));
         }
      }
      // the tree inside
      for (int y = 0; y < high - 4; y++) {
         b.hard(0, y, 0, Mat.OAK_WOOD);
      }
      b.hard(1, 0, 0, Mat.OAK_WOOD);
      b.hard(0, 0, -1, Mat.OAK_WOOD);
      leaves(b, 0, high - 3, 0, 5.0, Mat.OAK_LEAVES, Mat.AZALEA_LEAVES);
      leaves(b, 3.5 * Math.cos(fallen), high - 6, 3.5 * Math.sin(fallen), 3.4, Mat.OAK_LEAVES, Mat.FLOWERING_AZALEA);
      vines(b, 0.16, 3, 6);
      moss(b, 0.35);
      footing(b, 4, Mat.COBBLE);
      return new Trees.Shape(b, false);
   }

   /**
    * A farmhouse with its roof gone: fieldstone walls of uneven height, one gable and the chimney still standing, a
    * roof beam, a fallen beam and a bush inside, a stretch of field wall, and the well beside it with water in it.
    */
   private static Trees.Shape farm(Random rnd, int i) {
      Trees.B b = new Trees.B(rnd);
      int hx = 4 + i % 2, hz = 3;
      for (int x = -hx; x <= hx; x++) {
         for (int z = -hz; z <= hz; z++) {
            if (Math.abs(x) != hx && Math.abs(z) != hz) {
               double u = b.r();
               b.hard(x, -1, z, u < 0.5 ? Mat.COARSE : u < 0.75 ? Mat.PODZOL : Mat.GRAVEL);
               continue;
            }
            int h = 1 + (int) (3.6 * (0.5 + 0.5 * Terrain.noise(x * 0.45 + i * 13, z * 0.45, 613)));
            if (x == -hx) {
               h = Math.max(h, 3 + hz - Math.abs(z));
            }
            if (z == hz && x == 1) {
               h = 0; // the door
            }
            for (int y = 0; y < h; y++) {
               if (!(z == -hz && x == -1 && (y == 1 || y == 2))) {
                  b.hard(x, y, z, field(b, y));
               }
            }
         }
      }
      for (int y = 0; y < 7 + i % 2; y++) {
         b.hard(hx, y, 0, field(b, y));
         b.hard(hx, y, 1, field(b, y));
         if (y < 3) {
            b.hard(hx + 1, y, 0, field(b, y));
            b.hard(hx + 1, y, 1, field(b, y));
         }
      }
      for (int k = 1; k <= 3; k++) {
         b.hard(-hx + k, 5, 0, Mat.of(Mat.DARK_OAK_LOG, Mat.AXIS_X));
      }
      for (int k = -2; k <= 1; k++) {
         b.hard(1, 0, k, Mat.of(Mat.DARK_OAK_LOG, Mat.AXIS_Z));
      }
      leaves(b, -2, 0.5, 1, 1.9, Mat.OAK_LEAVES, Mat.AZALEA_LEAVES);
      leaves(b, hx - 1, 0, -2, 1.5, Mat.AZALEA_LEAVES, Mat.FLOWERING_AZALEA);
      // the field wall: out from the corner and round
      for (int k = 1; k <= 9; k++) {
         if (b.r() < 0.8) {
            b.hard(hx + k, 0, -hz, field(b, 0));
            if (b.r() < 0.3) {
               b.hard(hx + k, 1, -hz, field(b, 1));
            }
         }
         if (k <= 7 && b.r() < 0.75) {
            b.hard(hx + 9, 0, -hz + k, field(b, 0));
         }
      }
      // the well
      int wx = -hx - 5, wz = hz + 4;
      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            boolean shaft = dx == 0 && dz == 0;
            for (int y = -4; y <= 0; y++) {
               if (!shaft) {
                  b.hard(wx + dx, y, wz + dz, field(b, y < 0 ? 0 : 2));
               } else if (y == -4) {
                  b.hard(wx, y, wz, Mat.COBBLE);
               } else if (y < 0) {
                  b.hard(wx, y, wz, Mat.WATER);
               }
            }
         }
      }
      for (int y = 1; y <= 2; y++) {
         b.hard(wx - 1, y, wz, Mat.OAK_FENCE);
         b.hard(wx + 1, y, wz, Mat.OAK_FENCE);
      }
      for (int dx = -1; dx <= 1; dx++) {
         b.hard(wx + dx, 3, wz, Mat.of(Mat.SPRUCE_LOG, Mat.AXIS_X));
      }
      vines(b, 0.08, 2, 3);
      moss(b, 0.3);
      footing(b, 3, Mat.COBBLE);
      return new Trees.Shape(b, false);
   }

   /** A round dais with six pillars, some broken and one pair still joined by its lintel, an altar stone in the middle. */
   private static Trees.Shape shrine(Random rnd, int i) {
      Trees.B b = new Trees.B(rnd);
      for (int x = -5; x <= 5; x++) {
         for (int z = -5; z <= 5; z++) {
            double d = Math.hypot(x, z);
            if (d <= 3.4) {
               b.hard(x, 0, z, d < 1.3 ? Mat.DIORITE : brick(b, 0));
            } else if (d <= 4.6 && Terrain.noise(x * 0.6 + i * 9, z * 0.6, 614) > -0.25) {
               b.hard(x, -1, z, b.r() < 0.5 ? Mat.COBBLE : Mat.MOSSY_COBBLE); // the paved step, sunk in the turf
            }
         }
      }
      double turn = b.r() * Math.PI / 3;
      int[] px = new int[6], pz = new int[6], ph = new int[6];
      for (int k = 0; k < 6; k++) {
         double a = turn + k * Math.PI / 3;
         px[k] = (int) Math.round(2.7 * Math.cos(a));
         pz[k] = (int) Math.round(2.7 * Math.sin(a));
         ph[k] = k == i || k == (i + 1) % 6 || b.r() > 0.45 ? 5 : 1 + rnd.nextInt(3);
         for (int y = 1; y <= ph[k]; y++) {
            b.hard(px[k], y, pz[k], y == 5 ? Mat.CALCITE : brick(b, y));
         }
         if (ph[k] < 5) {
            // its drum lies where it fell
            b.hard((int) Math.round(4.8 * Math.cos(a + 0.3)), 0, (int) Math.round(4.8 * Math.sin(a + 0.3)), Mat.STONE_BRICKS);
         }
      }
      for (int k = 0; k < 6; k++) {
         int n = (k + 1) % 6;
         if (ph[k] == 5 && ph[n] == 5 && (k == i || b.r() < 0.3)) {
            for (int t = 0; t <= 4; t++) {
               b.hard((int) Math.round(px[k] + (px[n] - px[k]) * t / 4.0), 6, (int) Math.round(pz[k] + (pz[n] - pz[k]) * t / 4.0), brick(b, 6));
            }
         }
      }
      b.hard(0, 1, 0, Mat.CALCITE);
      vines(b, 0.12, 3, 3);
      moss(b, 0.3);
      footing(b, 3, Mat.COBBLE);
      return new Trees.Shape(b, false);
   }

   /**
    * A king or queen of the old kingdom in the palace's pale stone, twelve high on a plinth, hands on a sword set
    * point down. One stands whole, one has lost its head (it lies beside the plinth), one is broken at the waist,
    * one has lost an arm.
    */
   private static Trees.Shape statue(Random rnd, int i) {
      Trees.B b = new Trees.B(rnd);
      for (int x = -3; x <= 2; x++) {
         for (int z = -2; z <= 2; z++) {
            b.hard(x, 0, z, brick(b, 0));
            if (x > -3 && x < 2 && z > -2 && z < 2 || b.r() < 0.5) {
               b.hard(x, 1, z, x == -3 || x == 2 || z == -2 || z == 2 ? brick(b, 1) : Mat.ANDESITE);
            }
         }
      }
      int top = i == 2 ? 7 : 10;
      for (int y = 2; y <= top; y++) {
         for (int x = -2; x <= 1; x++) {
            for (int z = 0; z <= 1; z++) {
               // the robe is wider at the hem
               b.hard(x, y, z, y == 7 ? Mat.ANDESITE : pale(b)); // the belt
            }
         }
         // the cloak down the back, narrowing upward; the robe's hem spreads at the foot
         if (y <= top - 1) {
            b.hard(-1, y, 2, pale(b));
            b.hard(0, y, 2, pale(b));
         }
         if (y <= 5) {
            b.hard(-2, y, 2, pale(b));
            b.hard(1, y, 2, pale(b));
         }
         if (y <= 3) {
            b.hard(-3, y, 1, pale(b));
            b.hard(2, y, 1, pale(b));
            b.hard(-1, y, 3, pale(b));
            b.hard(0, y, 3, pale(b));
         }
      }
      if (i != 2) {
         for (int y = 8; y <= 10; y++) {
            b.hard(-3, y, 0, pale(b));
            if (i != 3) {
               b.hard(2, y, 0, pale(b));
            }
         }
         // broad shoulders under a mantle
         for (int x = -3; x <= 2; x++) {
            if (i != 3 || x < 2) {
               b.hard(x, 10, 1, pale(b));
            }
         }
         b.hard(-2, 8, -1, pale(b));
         if (i != 3) {
            b.hard(1, 8, -1, pale(b));
         }
         if (i != 1) {
            for (int x = -1; x <= 0; x++) {
               for (int z = 0; z <= 1; z++) {
                  b.hard(x, 11, z, pale(b));
                  b.hard(x, 12, z, pale(b));
               }
            }
            // the crown
            b.hard(-1, 13, 0, Mat.CALCITE);
            b.hard(0, 13, 1, Mat.CALCITE);
            b.hard(-1, 13, 1, Mat.CALCITE);
            b.hard(0, 13, 0, Mat.CALCITE);
            b.vox.remove(Trees.B.key(0, 13, 0));
            b.vox.remove(Trees.B.key(-1, 13, 1));
         }
      }
      // the sword
      for (int y = 2; y <= Math.min(top, 8); y++) {
         b.hard(-1, y, -1, Mat.ANDESITE);
         b.hard(0, y, -1, Mat.ANDESITE);
      }
      if (i != 2) {
         for (int x = -2; x <= 1; x++) {
            b.hard(x, 7, -1, Mat.ANDESITE);
         }
      }
      if (i == 1) {
         for (int x = 4; x <= 5; x++) {
            for (int z = 0; z <= 1; z++) {
               b.hard(x, 0, z, pale(b));
               b.hard(x, 1, z, pale(b));
            }
         }
      }
      if (i == 2) {
         for (int n = 0; n < 7; n++) {
            int x = 3 + rnd.nextInt(3), z = -2 + rnd.nextInt(5);
            b.hard(x, 0, z, pale(b));
            if (n < 2) {
               b.hard(x, 1, z, pale(b));
            }
         }
      }
      vines(b, 0.07, 3, 4);
      moss(b, 0.22);
      footing(b, 3, Mat.COBBLE);
      return new Trees.Shape(b, false);
   }

   /**
    * A stone bridge five wide whose middle has fallen into the stream: an abutment and a pier on each bank with a
    * small arch between them, a ragged end over the water, parapets in pieces, its stones lying in the stream bed.
    */
   private static Trees.Shape bridge(Random rnd, int i) {
      Trees.B b = new Trees.B(rnd);
      for (int x = -12; x <= 12; x++) {
         int ax = Math.abs(x);
         for (int z = -2; z <= 2; z++) {
            int ragged = (int) Math.round(1.4 * Terrain.noise(z * 0.9 + i * 11, x < 0 ? 3 : 9, 615));
            if (x >= -3 + (x < 0 ? ragged : 0) - (i == 1 && x < 0 ? 1 : 0) && x <= 2 + (x > 0 ? ragged : 0)) {
               continue; // the gap
            }
            int deck = ax <= 10 ? 2 : ax == 11 ? 1 : 0;
            int under = ax >= 8 ? -4 : ax >= 4 && ax <= 5 ? -6 : deck == 2 ? (ax == 3 || ax <= 2 ? 2 : 1) : deck;
            for (int y = under; y <= deck; y++) {
               b.hard(x, y, z, brick(b, y + 2));
            }
            if (Math.abs(z) == 2 && ax <= 10 && b.r() < 0.6) {
               b.hard(x, 3, z, brick(b, 4));
            }
         }
      }
      for (int n = 0; n < 9; n++) {
         int x = -3 + rnd.nextInt(6), z = -4 + rnd.nextInt(9);
         b.hard(x, -3, z, brick(b, 0));
         if (b.r() < 0.35) {
            b.hard(x, -2, z, brick(b, 0));
         }
      }
      vines(b, 0.1, 0, 3);
      moss(b, 0.3);
      return new Trees.Shape(b, false);
   }
}
