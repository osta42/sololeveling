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
   public static final int TOWER = 0, FARM = 1, SHRINE = 2, STATUE = 3, BRIDGE = 4, LANDMARK = 5;
   public static final String[] NAMES = {"watchtower", "farmstead", "shrine", "statue", "bridge", "landmark"};
   /** Blocks from the centre each kind covers. */
   public static final int[] REACH = {13, 17, 7, 6, 13, 21};
   /** How many of each stand in the valley (Claude's default, 2026-12-22; the owner can change them). */
   public static final int[] COUNT = {4, 6, 6, 8, 3, 4};
   /** No two ruins stand closer than this. */
   private static final int APART = 110;

   /** `y` is the ground the shape stands on; `turn` quarter turns; `variant` picks the shape. */
   public record Site(int kind, int x, int z, int y, int turn, int variant) {
   }

   private static final int[][] SIDES = {{1, 0, Mat.WEST}, {-1, 0, Mat.EAST}, {0, 1, Mat.NORTH}, {0, -1, Mat.SOUTH}};
   /** Two broken bridges on the small streams, away from the trails: {x0, z0, x1, z1} is the stretch searched. */
   private static final int[][] BRIDGE_REACHES = {{870, 347, 540, 244}, {527, 225, 521, -50}, {640, 695, 200, 588}};

   public static final Trees.Shape[][] SHAPES = new Trees.Shape[6][];
   public static final List<Site> SITES;

   static {
      SHAPES[TOWER] = many(3, 9101, Ruins::tower);
      SHAPES[FARM] = many(3, 9102, Ruins::farm);
      SHAPES[SHRINE] = many(3, 9103, Ruins::shrine);
      SHAPES[STATUE] = many(4, 9104, Ruins::statue);
      SHAPES[BRIDGE] = many(2, 9105, Ruins::bridge);
      SHAPES[LANDMARK] = many(4, 9106, Ruins::landmark);
      for (int k = 0; k < 6; k++) {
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
         int r = reach + (s.kind == TOWER ? 6 : REACH[s.kind] - 2);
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
      // the four landmarks take their ground first, one to a quarter
      for (int kind : new int[] {LANDMARK, TOWER, FARM, SHRINE, STATUE}) {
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
               out.add(new Site(kind, x, z, Terrain.height(x, z), c[2] >>> 8 & 3, placed % SHAPES[kind].length));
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
      if (kind == STATUE ? way < 6 || way > 11 : kind == FARM ? way < 22 || way > 130 : kind == LANDMARK ? way < 40 || way > 230 : way < reach + 8 || way > 160) {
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
      if (hi - lo > (kind == FARM ? 2 : kind == LANDMARK ? 4 : 3)) {
         return false;
      }
      double woods = Flora.woods(x, z);
      if (kind == LANDMARK) {
         return woods < 0.1 && r > Region.PALACE + 200;
      }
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

   private static final int N = 0, E = 1, S = 2, W = 3;

   /** The facing of a stair at (x, z) that climbs towards the middle of the shape. */
   private static int inward(int x, int z) {
      return Math.abs(x) >= Math.abs(z) ? (x > 0 ? W : E) : (z > 0 ? N : S);
   }

   private static int step(Trees.B b, int facing, boolean upsideDown) {
      return Mat.stair(b.r() < 0.3 ? Mat.MOSSY_BRICK_STAIRS : Mat.BRICK_STAIRS, facing, upsideDown);
   }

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
         int kind = Mat.kind(e.getValue());
         if (y == 0 && (kind == Mat.PLAIN || kind == Mat.PILLAR || kind == Mat.STAIR)) {
            for (int d = 1; d <= depth; d++) {
               if (b.empty(x, -d, z)) {
                  b.hard(x, -d, z, mat);
               }
            }
         }
      }
   }

   /** Nothing grows on this stone: clears the plants off a paved block set into the ground. */
   private static void clear(Trees.B b, int x, int z) {
      b.soft(x, 0, z, Mat.CLEAR);
      b.soft(x, 1, z, Mat.CLEAR);
   }

   /** Joins fences, walls and bars to what stands beside them. */
   static void link(Trees.B b) {
      int[][] around = {{0, -1, Mat.NORTH}, {1, 0, Mat.EAST}, {0, 1, Mat.SOUTH}, {-1, 0, Mat.WEST}};
      for (Map.Entry<Integer, Integer> e : new ArrayList<>(b.vox.entrySet())) {
         int kind = Mat.kind(e.getValue());
         if (kind != Mat.FENCE && kind != Mat.WALL) {
            continue;
         }
         int k = e.getKey(), x = (k & 1023) - 512, z = (k >> 10 & 1023) - 512, y = (k >> 20 & 1023) - 512, sides = 0;
         for (int[] a : around) {
            int other = b.at(x + a[0], y, z + a[1]), ok = Mat.kind(other), id = Mat.id(other);
            if (other != Mat.AIR && (ok == kind || ok == Mat.PLAIN && id != Mat.FIRE && id != Mat.SOUL_FIRE && id != Mat.VENT || ok == Mat.PILLAR && id != Mat.CHAIN)) {
               sides |= a[2];
            }
         }
         boolean straight = sides == (Mat.NORTH | Mat.SOUTH) || sides == (Mat.EAST | Mat.WEST);
         b.hard(x, y, z, Mat.of(Mat.id(e.getValue()), sides | (kind == Mat.WALL && (!straight || !b.empty(x, y + 1, z)) ? Mat.UP : 0)));
      }
   }

   /** Vines hanging down the outer faces of the stonework. */
   private static void vines(Trees.B b, double chance, int from, int longest) {
      for (Map.Entry<Integer, Integer> e : new ArrayList<>(b.vox.entrySet())) {
         int k = e.getKey(), x = (k & 1023) - 512, z = (k >> 10 & 1023) - 512, y = (k >> 20 & 1023) - 512;
         if (y < from || Mat.kind(e.getValue()) != Mat.PLAIN || b.r() >= chance) {
            continue;
         }
         int[] side = SIDES[b.rnd.nextInt(4)];
         int vx = x + side[0], vz = z + side[1], n = 2 + b.rnd.nextInt(longest);
         for (int i = 0; i < n && y - i >= 0 && b.empty(vx, y - i, vz) && Mat.kind(b.at(x, y - i, z)) == Mat.PLAIN && b.at(x, y - i, z) != Mat.AIR; i++) {
            b.soft(vx, y - i, vz, Mat.of(Mat.VINES, side[2]));
         }
      }
   }

   private static void moss(Trees.B b, double chance) {
      for (Map.Entry<Integer, Integer> e : new ArrayList<>(b.vox.entrySet())) {
         int k = e.getKey(), x = (k & 1023) - 512, z = (k >> 10 & 1023) - 512, y = (k >> 20 & 1023) - 512;
         int id = Mat.id(e.getValue());
         if (y >= 0 && Mat.kind(e.getValue()) == Mat.PLAIN && id != Mat.FIRE && id != Mat.SOUL_FIRE && id != Mat.PUMPKIN && id != Mat.BARREL
               && b.empty(x, y + 1, z) && b.r() < chance) {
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

   static Trees.Shape done(Trees.B b, double vine, int vineFrom, double moss, int foot) {
      vines(b, vine, vineFrom, 5);
      moss(b, moss);
      link(b);
      if (foot > 0) {
         footing(b, foot, Mat.COBBLE);
      }
      return new Trees.Shape(b, false);
   }

   /**
    * A round watchtower, nine across, one side fallen in: a stepped foot, a parapet carried out on corbels where the
    * wall still stands to its top, the stair winding up inside, boards of a floor. The first has a tree grown up
    * through it; the second keeps the bare rafters of its roof, a third of the shingles and a ghost-light hanging
    * from the peak; the third keeps a stretch of the curtain wall it guarded, with its gate.
    */
   private static Trees.Shape tower(Random rnd, int i) {
      Trees.B b = new Trees.B(rnd);
      int high = 15 + 2 * i;
      double radius = 4.4, fallen = b.r() * Math.PI * 2;
      Map<Integer, Integer> tops = new java.util.HashMap<>();
      for (int x = -5; x <= 5; x++) {
         for (int z = -5; z <= 5; z++) {
            double d = Math.hypot(x, z);
            if (d > radius + 0.1) {
               continue;
            }
            if (d <= radius - 1.15) {
               if (Terrain.noise(x * 0.7 + i * 5, z * 0.7, 612) > 0.1 && (x != 0 || z != 0)) {
                  b.hard(x, 6, z, Mat.SPRUCE_PLANKS);
               }
               continue;
            }
            double off = Math.abs(Math.atan2(Math.sin(Math.atan2(z, x) - fallen), Math.cos(Math.atan2(z, x) - fallen)));
            int top = (int) Math.round(high - (high - 4) * Math.max(0, 1 - off / 1.25) - 2.5 * (0.5 + 0.5 * Terrain.noise(x * 0.9 + i * 7, z * 0.9, 611)));
            tops.put(Trees.B.key(x, 0, z), top);
            for (int y = 0; y < top; y++) {
               boolean door = z >= 4 && x == 0 && y < 3;
               boolean slit = (y == 4 || y == 5 || y == 9 || y == 10) && (x == 0 && z < 0 || z == 0);
               if (!door && !slit) {
                  b.hard(x, y, z, y == 7 ? (b.r() < 0.6 ? Mat.CHISELED : Mat.STONE_BRICKS) : brick(b, y));
               }
            }
            if (top >= high - 2 && (x + z & 1) == 0) {
               b.hard(x, top, z, brick(b, top));
            }
         }
      }
      // the stepped foot, and the parapet on its corbels
      for (int x = -6; x <= 6; x++) {
         for (int z = -6; z <= 6; z++) {
            double d = Math.hypot(x, z);
            if (d <= radius + 0.1 || d > radius + 1.2) {
               continue;
            }
            boolean wide = Math.abs(x) >= Math.abs(z);
            int top = tops.getOrDefault(Trees.B.key(x - (wide ? Integer.signum(x) : 0), 0, z - (wide ? 0 : Integer.signum(z))), 0);
            if (top > 5 && !(x == 0 && z > 0)) {
               b.hard(x, 0, z, step(b, inward(x, z), false));
            }
            if (top >= high - 2) {
               b.hard(x, high - 4, z, step(b, inward(x, z), true));
               b.hard(x, high - 3, z, brick(b, high));
               if ((x + z & 1) == 0 || b.r() < 0.25) {
                  b.hard(x, high - 2, z, Mat.BRICK_WALL);
               }
            }
         }
      }
      // the stair up the inside of the wall
      for (int k = 0; k < 13; k++) {
         double a = fallen + Math.PI + k * 0.46;
         int sx = (int) Math.round(2.4 * Math.cos(a)), sz = (int) Math.round(2.4 * Math.sin(a));
         if (b.r() > 0.14 && b.empty(sx, k / 2, sz)) {
            b.hard(sx, k / 2, sz, Mat.of(Mat.BRICK_SLAB, k & 1));
         }
      }
      // rubble where the wall came down
      for (int n = 0; n < 18; n++) {
         double a = fallen + (b.r() - 0.5) * 1.1, d = 4.5 + b.r() * 4.5;
         int x = (int) Math.round(d * Math.cos(a)), z = (int) Math.round(d * Math.sin(a));
         b.hard(x, 0, z, b.r() < 0.3 ? Mat.of(Mat.BRICK_SLAB, 0) : brick(b, 0));
         if (b.r() < 0.3) {
            b.hard(x, 1, z, brick(b, 0));
         }
      }
      if (i == 1) {
         // the roof's bare rafters, the shingles left on the side that stands, and the light that still hangs there
         int peak = high + 6;
         for (int k = 0; k < 8; k++) {
            double a = k * Math.PI / 4 + 0.2;
            double off = Math.abs(Math.atan2(Math.sin(a - fallen), Math.cos(a - fallen)));
            if (off > 0.9) {
               b.limb(4 * Math.cos(a), high - 1, 4 * Math.sin(a), 0, peak, 0, 0.5, 0.5, Mat.DARK_OAK_LOG);
            }
         }
         for (int j = 0; j < 5; j++) {
            double rr = radius + 1.2 - j * 1.1;
            for (int x = -6; x <= 6; x++) {
               for (int z = -6; z <= 6; z++) {
                  double d = Math.hypot(x, z), a = Math.atan2(z, x);
                  double off = Math.abs(Math.atan2(Math.sin(a - fallen), Math.cos(a - fallen)));
                  if (d <= rr && d > rr - 1.1 && off > 1.9 - 0.25 * j && b.r() < 0.86) {
                     b.hard(x, high - 1 + j, z, Mat.stair(Mat.DARK_OAK_STAIRS, inward(x, z), false));
                  }
               }
            }
         }
         for (int y = peak - 1; y >= peak - 3; y--) {
            b.hard(0, y, 0, Mat.CHAIN);
         }
         b.hard(0, peak - 4, 0, Mat.of(Mat.SOUL_LANTERN, 1));
         leaves(b, 0, 0.5, 0, 2.3, Mat.AZALEA_LEAVES, Mat.FLOWERING_AZALEA);
      } else {
         // the tree inside
         for (int y = 0; y < high - 4; y++) {
            b.hard(0, y, 0, Mat.OAK_WOOD);
         }
         b.hard(1, 0, 0, Mat.OAK_WOOD);
         b.hard(0, 0, -1, Mat.OAK_WOOD);
         leaves(b, 0, high - 3, 0, 5.0, Mat.OAK_LEAVES, Mat.AZALEA_LEAVES);
         leaves(b, 3.5 * Math.cos(fallen), high - 6, 3.5 * Math.sin(fallen), 3.4, Mat.OAK_LEAVES, Mat.FLOWERING_AZALEA);
      }
      if (i == 2) {
         // the curtain wall it guarded: two thick, a gate through it, then its broken end
         int q = (int) Math.floor((fallen + Math.PI) / (Math.PI / 2) + 0.5) & 3;
         int ux = q == 0 ? 1 : q == 2 ? -1 : 0, uz = q == 1 ? 1 : q == 3 ? -1 : 0;
         for (int d = 5; d <= 12; d++) {
            int h = d >= 11 ? 13 - d + (int) (b.r() * 2) : 8 - (d > 8 ? 1 : 0);
            for (int side = 0; side <= 1; side++) {
               int x = ux * d - uz * side, z = uz * d + ux * side;
               boolean gate = d >= 7 && d <= 9;
               for (int y = 0; y < h; y++) {
                  if (gate && y < 3 || gate && y == 3 && d == 8) {
                     continue;
                  }
                  if (gate && y == 3) {
                     b.hard(x, y, z, step(b, ux != 0 ? ((d == 7) == (ux > 0) ? W : E) : ((d == 7) == (uz > 0) ? N : S), true));
                  } else {
                     b.hard(x, y, z, brick(b, y));
                  }
               }
               if (side == 0 && h >= 7 && (d & 1) == 1) {
                  b.hard(x, h, z, brick(b, h));
               }
            }
         }
      }
      return done(b, 0.16, 3, 0.35, 4);
   }

   /**
    * A farmhouse: fieldstone walls of uneven height, the gable and chimney standing, what is left of the roof over
    * the gable end, hay by the door; the garden gone wild inside its field wall, with pumpkins and sunflowers in what
    * were the rows; the well under its little roof; and a paddock's broken fence, or (the third) a barn's frame.
    */
   private static Trees.Shape farm(Random rnd, int i) {
      Trees.B b = new Trees.B(rnd);
      int hx = 5 + i % 2, hz = 4;
      for (int x = -hx; x <= hx; x++) {
         for (int z = -hz; z <= hz; z++) {
            if (Math.abs(x) != hx && Math.abs(z) != hz) {
               double u = b.r();
               b.hard(x, -1, z, u < 0.5 ? Mat.COARSE : u < 0.75 ? Mat.PODZOL : Mat.GRAVEL);
               continue;
            }
            int h = 2 + (int) (3.4 * (0.5 + 0.5 * Terrain.noise(x * 0.45 + i * 13, z * 0.45, 613)));
            if (x == -hx) {
               h = Math.max(h, 4 + hz - Math.abs(z));
            }
            if (x == hx) {
               // the far gable stands part-way
               h = Math.max(h, 3 + (hz - Math.abs(z)) / 2);
            }
            if (x < -hx + 5) {
               h = Math.max(h, 4);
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
      // the door's posts and lintel
      for (int y = 0; y <= 2; y++) {
         b.hard(0, y, hz, Mat.DARK_OAK_LOG);
         b.hard(2, y, hz, Mat.DARK_OAK_LOG);
      }
      for (int x = 0; x <= 2; x++) {
         b.hard(x, 3, hz, Mat.of(Mat.DARK_OAK_LOG, Mat.AXIS_X));
      }
      // the chimney
      for (int y = 0; y < 9 + i % 2; y++) {
         b.hard(hx, y, 0, field(b, y));
         b.hard(hx, y, 1, field(b, y));
         if (y < 4) {
            b.hard(hx + 1, y, 0, field(b, y));
            b.hard(hx + 1, y, 1, field(b, y));
         }
      }
      b.hard(hx, 9 + i % 2, 0, Mat.of(Mat.COBBLE_WALL, Mat.UP));
      // what is left of the roof, over the gable end
      int roof = i % 2 == 0 ? Mat.DARK_OAK_STAIRS : Mat.SPRUCE_STAIRS;
      double[] gone = {0, 0.04, 0.12, 0.3, 0.5, 0.72};
      for (int k = 0; k < 6; k++) {
         for (int z = -hz - 1; z <= hz + 1; z++) {
            if (b.r() < gone[k]) {
               continue;
            }
            int y = 4 + hz - Math.abs(z);
            b.hard(-hx - 1 + k, y, z, z == 0 ? Mat.of(i % 2 == 0 ? Mat.DARK_OAK_SLAB : Mat.SPRUCE_SLAB, 0) : Mat.stair(roof, z < 0 ? S : N, false));
         }
      }
      for (int k = 0; k <= 7; k++) {
         b.hard(-hx + k, 3 + hz, 0, Mat.of(Mat.DARK_OAK_LOG, Mat.AXIS_X));
      }
      // tie beams across, where the walls still carry them
      for (int k = 3; k <= 6; k += 3) {
         for (int z = -hz + 1; z < hz; z++) {
            b.hard(-hx + k, 4, z, Mat.of(Mat.DARK_OAK_LOG, Mat.AXIS_Z));
         }
      }
      for (int k = -2; k <= 1; k++) {
         b.hard(1, 0, k, Mat.of(Mat.DARK_OAK_LOG, Mat.AXIS_Z));
      }
      b.hard(-hx + 1, 0, -hz + 1, Mat.BARREL);
      b.hard(hx - 1, 0, hz + 1, Mat.HAY);
      b.hard(hx - 2, 0, hz + 1, Mat.of(Mat.HAY, Mat.AXIS_X));
      b.hard(hx - 1, 1, hz + 1, Mat.of(Mat.HAY, Mat.AXIS_Z));
      leaves(b, -2, 0.5, 1, 1.9, Mat.OAK_LEAVES, Mat.AZALEA_LEAVES);
      leaves(b, hx - 1, 0, -2, 1.5, Mat.AZALEA_LEAVES, Mat.FLOWERING_AZALEA);
      // the field wall: out from the corner and round
      for (int k = 1; k <= 9; k++) {
         if (b.r() < 0.8) {
            b.hard(hx + k, 0, -hz, field(b, 0));
            if (b.r() < 0.3) {
               b.hard(hx + k, 1, -hz, Mat.MOSSY_COBBLE_WALL);
            }
         }
         if (k <= 7 && b.r() < 0.75) {
            b.hard(hx + 9, 0, -hz + k, field(b, 0));
         }
      }
      // the garden's rows
      for (int x = hx + 2; x <= hx + 7; x++) {
         for (int row = 1; row <= 5; row += 2) {
            int z = -hz + row;
            b.hard(x, -1, z, b.r() < 0.7 ? Mat.COARSE : Mat.ROOTED);
            double u = b.r();
            if (u < 0.2) {
               b.hard(x, 0, z, Mat.PUMPKIN);
            } else if (u < 0.45) {
               b.hard(x, 0, z, Mat.SUNFLOWER);
               b.hard(x, 1, z, Mat.SUNFLOWER_TOP);
            } else if (u < 0.6) {
               b.hard(x, 0, z, Mat.TALL_GRASS);
               b.hard(x, 1, z, Mat.TALL_GRASS_TOP);
            }
         }
      }
      // the well: a round of fieldstone, two posts, a beam, a little roof, the chain still hanging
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
            b.hard(wx + dx, 4, wz + dz, dz == 0 ? Mat.of(Mat.SPRUCE_SLAB, 1) : Mat.stair(Mat.SPRUCE_STAIRS, dz < 0 ? S : N, false));
         }
      }
      for (int y = 1; y <= 3; y++) {
         b.hard(wx - 1, y, wz, Mat.OAK_FENCE);
         b.hard(wx + 1, y, wz, Mat.OAK_FENCE);
      }
      b.hard(wx, 3, wz, Mat.of(Mat.SPRUCE_LOG, Mat.AXIS_X));
      b.hard(wx, 2, wz, Mat.CHAIN);
      b.hard(wx, 1, wz, Mat.CHAIN);
      if (i != 2) {
         // the paddock
         for (int x = -hx - 10; x <= -hx - 3; x++) {
            for (int z = -hz - 7; z <= -hz - 1; z++) {
               boolean rim = x == -hx - 10 || x == -hx - 3 || z == -hz - 7 || z == -hz - 1;
               if (rim && b.r() < 0.72 && !(z == -hz - 1 && x == -hx - 6)) {
                  b.hard(x, 0, z, Mat.OAK_FENCE);
               }
            }
         }
         b.hard(-hx - 8, 0, -hz - 5, Mat.HAY);
      } else {
         // the barn: its posts and plates, one bay fallen
         int x0 = -hx - 10, z0 = -hz - 8;
         for (int px = 0; px <= 6; px += 3) {
            for (int pz = 0; pz <= 6; pz += 6) {
               int h = px == 6 && pz == 6 ? 2 : 5;
               for (int y = 0; y < h; y++) {
                  b.hard(x0 + px, y, z0 + pz, Mat.DARK_OAK_LOG);
               }
            }
         }
         for (int px = 0; px <= 6; px++) {
            b.hard(x0 + px, 5, z0, Mat.of(Mat.DARK_OAK_LOG, Mat.AXIS_X));
            if (px <= 3) {
               b.hard(x0 + px, 5, z0 + 6, Mat.of(Mat.DARK_OAK_LOG, Mat.AXIS_X));
            }
         }
         for (int pz = 1; pz < 6; pz++) {
            b.hard(x0, 5, z0 + pz, Mat.of(Mat.DARK_OAK_LOG, Mat.AXIS_Z));
            b.hard(x0 + 3, 5, z0 + pz, Mat.of(Mat.DARK_OAK_LOG, Mat.AXIS_Z));
         }
         b.limb(x0 + 6, 4, z0, x0 + 6, 0, z0 + 5, 0.5, 0.5, Mat.DARK_OAK_LOG);
         for (int k = 0; k < 4; k++) {
            for (int pz = 0; pz <= 6; pz++) {
               if (b.r() < 0.7 - 0.12 * k) {
                  b.hard(x0 + k, 6 + Math.min(pz, 6 - pz), z0 + pz, pz == 3 ? Mat.of(Mat.DARK_OAK_SLAB, 0) : Mat.stair(Mat.DARK_OAK_STAIRS, pz < 3 ? S : N, false));
               }
            }
         }
         b.hard(x0 + 1, 0, z0 + 2, Mat.HAY);
         b.hard(x0 + 1, 1, z0 + 2, Mat.HAY);
         b.hard(x0 + 2, 0, z0 + 2, Mat.of(Mat.HAY, Mat.AXIS_X));
         b.hard(x0 + 1, 0, z0 + 3, Mat.BARREL);
      }
      return done(b, 0.08, 2, 0.3, 3);
   }

   /**
    * A round dais up a ring of steps, six slender pillars on carved feet with pale capitals, some broken, one pair
    * still joined by its lintel, and a light on the altar that has never gone out. The second holds a pool with
    * lilies where the altar was; the third stands before a great broken arch.
    */
   private static Trees.Shape shrine(Random rnd, int i) {
      Trees.B b = new Trees.B(rnd);
      for (int x = -6; x <= 6; x++) {
         for (int z = -6; z <= 6; z++) {
            double d = Math.hypot(x, z);
            if (d <= 3.4) {
               b.hard(x, 0, z, d < 1.3 ? Mat.POLISHED_DIORITE : d > 2.6 ? Mat.POLISHED_ANDESITE : brick(b, 0));
            } else if (d <= 4.5) {
               b.hard(x, 0, z, step(b, inward(x, z), false));
            } else if (d <= 5.7 && Terrain.noise(x * 0.6 + i * 9, z * 0.6, 614) > -0.25) {
               b.hard(x, -1, z, b.r() < 0.5 ? Mat.COBBLE : Mat.MOSSY_COBBLE); // the paved round, sunk in the turf
               clear(b, x, z);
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
            b.hard(px[k], y, pz[k], y == 1 ? Mat.CHISELED : y == 5 ? Mat.CALCITE : Mat.of(b.r() < 0.3 ? Mat.MOSSY_BRICK_WALL : Mat.BRICK_WALL, Mat.UP));
         }
         if (ph[k] < 5) {
            // its drum lies where it fell
            b.hard((int) Math.round(5.2 * Math.cos(a + 0.3)), 0, (int) Math.round(5.2 * Math.sin(a + 0.3)), Mat.CHISELED);
         }
      }
      for (int k = 0; k < 6; k++) {
         int n = (k + 1) % 6;
         if (ph[k] == 5 && ph[n] == 5 && (k == i || b.r() < 0.4)) {
            for (int t = 1; t <= 3; t++) {
               b.hard((int) Math.round(px[k] + (px[n] - px[k]) * t / 4.0), 5, (int) Math.round(pz[k] + (pz[n] - pz[k]) * t / 4.0), Mat.of(Mat.BRICK_SLAB, 1));
            }
         }
      }
      if (i == 1) {
         for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
               b.hard(x, 0, z, Mat.WATER);
               b.hard(x, -1, z, Mat.CALCITE);
               if (b.r() < 0.35) {
                  b.hard(x, 1, z, Mat.LILY_PAD);
               }
            }
         }
         b.hard(px[i], 6, pz[i], Mat.of(Mat.SOUL_LANTERN, 0));
      } else {
         b.hard(0, 1, 0, Mat.CHISELED);
         b.hard(0, 2, 0, Mat.of(Mat.SOUL_LANTERN, 0));
      }
      if (i == 2) {
         // the arch behind the altar: two piers, and as much of its curve as still hangs
         for (int side = -1; side <= 1; side += 2) {
            for (int y = 0; y <= 7; y++) {
               b.hard(4 * side, y, -5, y == 6 ? Mat.CHISELED : brick(b, y));
               b.hard(4 * side, y, -6, brick(b, y));
            }
            b.hard(3 * side, 7, -5, step(b, side < 0 ? W : E, true));
            b.hard(3 * side, 8, -5, brick(b, 8));
            b.hard(4 * side, 8, -5, brick(b, 8));
            if (side < 0) {
               b.hard(-2, 8, -5, step(b, W, true));
               b.hard(-2, 9, -5, brick(b, 9));
               b.hard(-1, 9, -5, step(b, W, true));
               b.hard(-1, 10, -5, Mat.of(Mat.BRICK_SLAB, 0));
            }
         }
         b.hard(1, 0, -5, brick(b, 0));
         b.hard(2, 0, -4, Mat.of(Mat.BRICK_SLAB, 0));
      }
      leaves(b, 4.6, 0.5, 2.5, 1.7, Mat.AZALEA_LEAVES, Mat.FLOWERING_AZALEA);
      leaves(b, -4.2, 0.4, -3.4, 1.5, Mat.FLOWERING_AZALEA, Mat.AZALEA_LEAVES);
      return done(b, 0.1, 3, 0.22, 3);
   }

   /**
    * A king or queen of the old kingdom in the palace's pale stone, twelve high on a stepped plinth, cloaked, hands
    * on a sword set point down, the crown and the sword's hilt in green bronze, and two lamps someone still keeps
    * lit at its feet. One stands whole, one has lost its head (it lies beside the plinth), one is broken at the
    * waist, one has lost an arm.
    */
   private static Trees.Shape statue(Random rnd, int i) {
      Trees.B b = new Trees.B(rnd);
      for (int x = -4; x <= 3; x++) {
         for (int z = -3; z <= 3; z++) {
            boolean ring = x == -4 || x == 3 || z == -3 || z == 3, corner = (x == -4 || x == 3) && (z == -3 || z == 3);
            if (ring) {
               if (!corner && b.r() < 0.9) {
                  b.hard(x, 0, z, step(b, x == -4 ? E : x == 3 ? W : z == -3 ? S : N, false));
               }
               continue;
            }
            boolean edge = x == -3 || x == 2 || z == -2 || z == 2;
            b.hard(x, 0, z, brick(b, 0));
            b.hard(x, 1, z, (x == -3 || x == 2) && (z == -2 || z == 2) ? Mat.CHISELED : edge ? brick(b, 1) : Mat.POLISHED_ANDESITE);
         }
      }
      b.hard(-3, 2, -2, Mat.of(Mat.LANTERN, 0));
      b.hard(2, 2, -2, Mat.of(Mat.LANTERN, 0));
      int top = i == 2 ? 7 : 10;
      for (int y = 2; y <= top; y++) {
         for (int x = -2; x <= 1; x++) {
            for (int z = 0; z <= 1; z++) {
               b.hard(x, y, z, y == 7 ? Mat.POLISHED_ANDESITE : pale(b)); // the belt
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
         b.hard(-3, 11, 0, Mat.of(Mat.DIORITE_SLAB, 0));
         if (i != 3) {
            b.hard(2, 11, 0, Mat.of(Mat.DIORITE_SLAB, 0));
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
            b.hard(-1, 13, 0, Mat.COPPER);
            b.hard(0, 13, 1, Mat.COPPER);
            b.hard(-1, 13, 1, Mat.of(Mat.DIORITE_SLAB, 0));
            b.hard(0, 13, 0, Mat.of(Mat.DIORITE_SLAB, 0));
         }
      }
      // the sword
      for (int y = 2; y <= Math.min(top, 8); y++) {
         b.hard(-1, y, -1, Mat.POLISHED_ANDESITE);
         b.hard(0, y, -1, Mat.POLISHED_ANDESITE);
      }
      if (i != 2) {
         for (int x = -2; x <= 1; x++) {
            b.hard(x, 7, -1, Mat.OLD_COPPER);
         }
         b.hard(-1, 9, -1, Mat.COPPER);
         b.hard(0, 9, -1, Mat.COPPER);
      }
      if (i == 1) {
         for (int x = 5; x <= 6; x++) {
            for (int z = 0; z <= 1; z++) {
               b.hard(x, 0, z, pale(b));
               b.hard(x, 1, z, pale(b));
            }
         }
         b.hard(7, 0, 0, Mat.COPPER);
         b.hard(7, 1, 1, Mat.COPPER);
      }
      if (i == 2) {
         for (int n = 0; n < 9; n++) {
            int x = 4 + rnd.nextInt(3), z = -2 + rnd.nextInt(5);
            b.hard(x, 0, z, pale(b));
            if (n < 3) {
               b.hard(x, 1, z, pale(b));
            }
         }
      }
      return done(b, 0.07, 3, 0.2, 3);
   }

   /**
    * A stone bridge five wide whose middle has fallen into the stream: an abutment and a pier on each bank with a
    * rounded arch between them, a ragged end over the water, a parapet in pieces with a lamp post at each end, its
    * stones lying in the stream bed.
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
            if (ax == 6 || ax == 7) {
               b.hard(x, 0, z, step(b, (ax == 6) == (x > 0) ? W : E, true));
            }
            if (ax == 11 || ax == 12) {
               b.hard(x, deck, z, step(b, x > 0 ? W : E, false));
            }
            if (Math.abs(z) == 2 && ax <= 10 && b.r() < 0.66) {
               b.hard(x, 3, z, b.r() < 0.35 ? Mat.MOSSY_BRICK_WALL : Mat.BRICK_WALL);
            }
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         int z = side * 2 * (i == 0 ? 1 : -1);
         b.hard(10 * side, 3, z, brick(b, 4));
         b.hard(10 * side, 4, z, Mat.BRICK_WALL);
         b.hard(10 * side, 5, z, Mat.of(Mat.LANTERN, 0));
      }
      for (int n = 0; n < 9; n++) {
         int x = -3 + rnd.nextInt(6), z = -4 + rnd.nextInt(9);
         b.hard(x, -3, z, brick(b, 0));
         if (b.r() < 0.35) {
            b.hard(x, -2, z, brick(b, 0));
         }
      }
      return done(b, 0.1, 0, 0.3, 0);
   }

   // ---- the four landmarks: one of each, a quarter of the valley apiece ----

   private static Trees.Shape landmark(Random rnd, int i) {
      Trees.B b = new Trees.B(rnd);
      return switch (i) {
         case 0 -> chapel(b);
         case 1 -> colossus(b);
         case 2 -> aqueduct(b);
         default -> gate(b);
      };
   }

   /**
    * The roofless chapel: a nave eleven wide and twenty-five long with lancet windows between its buttresses, the west
    * front's gable with its door and round window, the tall frame of the east window still standing against the
    * sky, one stone rib left spanning the nave, pews, an oak grown up through the floor, the belfry at the corner
    * with a lamp burning in it, and a light on the altar.
    */
   private static Trees.Shape chapel(Trees.B b) {
      int hw = 5, hl = 12;
      for (int x = -hw + 1; x < hw; x++) {
         for (int z = -hl + 1; z < hl; z++) {
            double u = b.r();
            if (x == 0 && u < 0.85) {
               b.hard(x, -1, z, Mat.POLISHED_ANDESITE);
               clear(b, x, z);
            } else if (u < 0.62) {
               b.hard(x, -1, z, u < 0.42 ? brick(b, 0) : Mat.COBBLE);
               clear(b, x, z);
            }
         }
      }
      // the side walls: whole to the eaves for most of their length, down to the sills where they fell
      for (int z = -hl; z <= hl; z++) {
         for (int side = -1; side <= 1; side += 2) {
            int x = side * hw;
            boolean rib = z == -8 || z == 0 || z == 8, window = Math.floorMod(z + hl, 4) == 2;
            double fall = Terrain.noise(z * 0.2 + (side > 0 ? 40 : 0), 3.3, 616);
            int h = rib ? 11 : fall > 0.28 ? 3 + (int) (b.r() * 3) : 10;
            for (int y = 0; y < h; y++) {
               if (window && y >= 3 && y <= 7) {
                  continue;
               }
               b.hard(x, y, z, y == 8 && window || y == 2 ? Mat.CHISELED : brick(b, y));
            }
            if (window && h == 10) {
               b.hard(x, 7, z, Mat.of(Mat.BRICK_SLAB, 1));
            }
            if (Math.floorMod(z + hl, 4) == 0 && Math.abs(z) < hl) {
               int top = Math.min(h - 2, 7);
               for (int y = 0; y <= top; y++) {
                  b.hard(x + side, y, z, brick(b, y));
                  if (y < 4) {
                     b.hard(x + 2 * side, y, z, brick(b, y));
                  }
               }
               b.hard(x + side, top + 1, z, step(b, side > 0 ? W : E, false));
               b.hard(x + 2 * side, 4, z, step(b, side > 0 ? W : E, false));
            }
         }
      }
      // the west front
      for (int x = -hw; x <= hw; x++) {
         int ax = Math.abs(x), h = 11 + hw - ax - (x > 1 ? (int) (x * 1.6 * b.r()) : 0);
         for (int y = 0; y < h; y++) {
            boolean door = ax <= 1 && y < 4 || x == 0 && y == 4;
            boolean rose = ax <= 1 && Math.abs(y - 10) <= 1 && (x == 0 || y == 10);
            if (door || rose) {
               continue;
            }
            if (ax == 1 && y == 4) {
               b.hard(x, y, hl, step(b, x < 0 ? W : E, true));
            } else {
               b.hard(x, y, hl, ax == 1 && Math.abs(y - 10) == 1 || y == 6 && ax <= 3 ? Mat.CHISELED : brick(b, y));
            }
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         b.hard(2 * side, 0, hl + 1, brick(b, 0));
         b.hard(2 * side, 1, hl + 1, Mat.BRICK_WALL);
         b.hard(2 * side, 2, hl + 1, Mat.of(Mat.LANTERN, 0));
      }
      // the east window: sill, piers, mullions and the pointed head
      for (int x = -hw; x <= hw; x++) {
         int ax = Math.abs(x), head = 18 - ax;
         for (int y = 0; y <= 3; y++) {
            b.hard(x, y, -hl, y == 3 ? Mat.CHISELED : brick(b, y));
         }
         if (ax == hw || ax == 2) {
            int to = x == 2 ? 10 : head - 1;
            for (int y = 4; y <= to; y++) {
               b.hard(x, y, -hl, ax == 2 ? Mat.of(Mat.BRICK_WALL, Mat.UP) : brick(b, y));
            }
         }
         if (x < 3 || b.r() < 0.25) {
            b.hard(x, head, -hl, x == 0 ? Mat.CHISELED : brick(b, head));
            if (ax > 0 && ax < hw && x < 3) {
               b.hard(x, head - 1, -hl, step(b, x < 0 ? W : E, true));
            }
         }
      }
      // the ribs that carried the roof: one whole, one half, one gone but for its springers
      for (int rib = 0; rib < 3; rib++) {
         int z = -8 + rib * 8;
         for (int x = -hw + 1; x < hw; x++) {
            int ax = Math.abs(x), y = 10 + 4 - ax;
            if (rib == 0 || rib == 1 && x <= -1 || ax == 4) {
               b.hard(x, y, z, brick(b, y));
               if (ax > 0) {
                  b.hard(x, y - 1, z, step(b, x < 0 ? W : E, true));
               }
            }
         }
      }
      // the altar and its light, and the pews
      for (int x = -1; x <= 1; x++) {
         b.hard(x, 0, -hl + 2, Mat.POLISHED_DIORITE);
         b.hard(x, 0, -hl + 3, step(b, N, false));
      }
      b.hard(0, 1, -hl + 2, Mat.CHISELED);
      b.hard(0, 2, -hl + 2, Mat.of(Mat.SOUL_LANTERN, 0));
      for (int z = -6; z <= 8; z += 2) {
         for (int x = -4; x <= 4; x++) {
            if (Math.abs(x) >= 2 && b.r() < 0.6) {
               b.hard(x, 0, z, Mat.stair(Mat.SPRUCE_STAIRS, S, false));
            }
         }
      }
      // the oak in the nave
      for (int y = 0; y <= 10; y++) {
         b.hard(-2, y, 4, Mat.OAK_WOOD);
      }
      b.hard(-1, 0, 4, Mat.OAK_WOOD);
      b.hard(-2, 0, 5, Mat.OAK_WOOD);
      leaves(b, -2, 12, 4, 5.2, Mat.OAK_LEAVES, Mat.AZALEA_LEAVES);
      // the belfry
      for (int x = hw + 1; x <= hw + 5; x++) {
         for (int z = hl - 4; z <= hl; z++) {
            boolean wall = x == hw + 1 || x == hw + 5 || z == hl - 4 || z == hl, corner = (x == hw + 1 || x == hw + 5) && (z == hl - 4 || z == hl);
            if (!wall) {
               b.hard(x, 15, z, Mat.SPRUCE_PLANKS);
               continue;
            }
            int h = 22 - (x >= hw + 4 && z <= hl - 3 ? 4 + (int) (b.r() * 3) : 0);
            for (int y = 0; y < h; y++) {
               boolean open = !corner && y >= 16 && y <= 18 || !corner && (y == 4 || y == 5 || y == 10 || y == 11) && (x == hw + 3 || z == hl - 2);
               if (!open) {
                  b.hard(x, y, z, y == 14 || y == 20 ? Mat.CHISELED : brick(b, y));
               }
            }
            if (h == 22 && (corner || (x + z & 1) == 0)) {
               b.hard(x, 22, z, corner ? brick(b, 22) : Mat.BRICK_WALL);
            }
         }
      }
      for (int x = hw + 2; x <= hw + 4; x++) {
         b.hard(x, 19, hl - 2, Mat.of(Mat.DARK_OAK_LOG, Mat.AXIS_X));
      }
      b.hard(hw + 3, 18, hl - 2, Mat.CHAIN);
      b.hard(hw + 3, 17, hl - 2, Mat.of(Mat.LANTERN, 1));
      return done(b, 0.1, 3, 0.22, 4);
   }

   /**
    * The fallen colossus: a king four times the size of the statues by the trails. The legs still stand on the
    * plinth; the body lies broken in two where it fell, an arm beside it, the crowned head further on, and the blade
    * of his sword in the grass.
    */
   private static Trees.Shape colossus(Trees.B b) {
      int o = -15;
      for (int x = -6; x <= 6; x++) {
         for (int z = -6; z <= 6; z++) {
            boolean ring = Math.abs(x) == 6 || Math.abs(z) == 6, corner = Math.abs(x) == 6 && Math.abs(z) == 6;
            if (ring) {
               if (!corner) {
                  b.hard(o + x, 0, z, step(b, inward(x, z), false));
               }
               continue;
            }
            boolean edge = Math.abs(x) == 5 || Math.abs(z) == 5;
            b.hard(o + x, 0, z, brick(b, 0));
            b.hard(o + x, 1, z, Math.abs(x) == 5 && Math.abs(z) == 5 ? Mat.CHISELED : edge ? brick(b, 1) : Mat.POLISHED_ANDESITE);
            if (!edge) {
               b.hard(o + x, 2, z, Math.abs(x) == 4 || Math.abs(z) == 4 ? Mat.CHISELED : Mat.POLISHED_ANDESITE);
            }
         }
      }
      b.hard(o - 5, 2, 5, Mat.of(Mat.LANTERN, 0));
      b.hard(o + 5, 2, 5, Mat.of(Mat.LANTERN, 0));
      // the legs: one to the thigh, one to the knee
      for (int leg = 0; leg < 2; leg++) {
         int lx = leg == 0 ? -4 : 1, h = leg == 0 ? 16 : 11;
         for (int x = lx; x <= lx + 3; x++) {
            for (int z = -2; z <= 3; z++) {
               int top = z >= 2 ? (z == 3 ? 3 : 4) : h - (int) (b.r() * 2.6);
               for (int y = 3; y <= top; y++) {
                  b.hard(o + x, y, z, y == 9 || y == 3 ? Mat.POLISHED_DIORITE : pale(b));
               }
            }
         }
      }
      // the body, breast up, in two pieces
      for (int x = 9; x <= 25; x++) {
         if (x == 16) {
            continue;
         }
         int w = x >= 21 ? 5 : 4;
         for (int z = -w; z <= w; z++) {
            int az = Math.abs(z), top = 5 - (az >= w ? 3 : az == w - 1 ? 1 : 0) - (x == 15 || x == 17 ? (int) (b.r() * 3) : 0);
            for (int y = -1; y <= top; y++) {
               b.hard(o + x, y, z, x == 10 || x == 11 ? Mat.POLISHED_ANDESITE : pale(b));
            }
         }
      }
      for (int x = 21; x <= 23; x++) {
         for (int z = -1; z <= 1; z++) {
            if (x == 22 || z == 0) {
               b.hard(o + x, 5, z, Mat.COPPER); // the crown on his breastplate
            }
         }
      }
      b.limb(o + 22, 1, 9, o + 12, 0, 11, 1.9, 1.4, Mat.DIORITE);
      // the head, lying on its cheek, crown towards the far end
      for (int x = 28; x <= 34; x++) {
         for (int y = -1; y <= 5; y++) {
            for (int z = -7; z <= -1; z++) {
               boolean cx = x == 28 || x == 34, cy = y == 5, cz = z == -7 || z == -1;
               if ((cx ? 1 : 0) + (cy ? 1 : 0) + (cz ? 1 : 0) >= 2) {
                  continue; // rounded
               }
               b.hard(o + x, y, z, pale(b));
            }
         }
      }
      b.hard(o + 32, 1, -1, Mat.POLISHED_ANDESITE);
      b.hard(o + 32, 4, -1, Mat.POLISHED_ANDESITE);
      b.hard(o + 31, 2, 0, Mat.DIORITE);
      b.hard(o + 31, 3, 0, Mat.DIORITE);
      b.hard(o + 29, 2, -1, Mat.POLISHED_ANDESITE);
      b.hard(o + 29, 3, -1, Mat.POLISHED_ANDESITE);
      for (int y = -1; y <= 5; y++) {
         for (int z = -7; z <= -1; z++) {
            boolean rim = y == -1 || y == 5 || z == -7 || z == -1, corner = (y == -1 || y == 5) && (z == -7 || z == -1);
            if (rim && !corner) {
               b.hard(o + 35, y, z, Mat.COPPER);
               if ((y + z & 1) == 0) {
                  b.hard(o + 36, y, z, Mat.OLD_COPPER);
               }
            }
         }
      }
      // the sword's blade
      b.limb(o + 10, 0, -10, o + 27, 0, -13, 1.1, 0.6, Mat.POLISHED_ANDESITE);
      for (int z = -13; z <= -7; z++) {
         b.hard(o + 9, 0, z, Mat.OLD_COPPER);
         b.hard(o + 9, 1, z, Mat.OLD_COPPER);
      }
      for (int x = 5; x <= 8; x++) {
         b.hard(o + x, 0, -10, Mat.COPPER);
      }
      leaves(b, o + 16, 1, 1, 2.6, Mat.AZALEA_LEAVES, Mat.FLOWERING_AZALEA);
      leaves(b, o + 27, 0.5, -3, 1.8, Mat.FLOWERING_AZALEA, Mat.AZALEA_LEAVES);
      return done(b, 0.08, 2, 0.2, 4);
   }

   /**
    * The aqueduct: five piers thirteen high carrying the old water channel on rounded arches. Two spans still hold
    * water, which pours from the broken end into a basin it has worn in the ground; one span is down; the last
    * stands dry.
    */
   private static Trees.Shape aqueduct(Trees.B b) {
      int[] rise = {0, 1, 2, 2, 1, 0};
      for (int x = -19; x <= 19; x++) {
         int cell = Math.floorMod(x + 19, 9), span = Math.floorDiv(x + 19, 9);
         boolean pier = cell <= 2;
         if (span == 2 && !pier && x != 7) {
            continue; // the fallen span, but for its stub
         }
         for (int z = -1; z <= 1; z++) {
            int from = pier ? 0 : x == 7 ? 10 + (int) (b.r() * 2) : 10 + rise[cell - 3];
            for (int y = from; y <= 12; y++) {
               b.hard(x, y, z, pier && y == 8 ? Mat.CHISELED : brick(b, y > 8 ? 4 : y));
            }
            if (x == 7) {
               continue;
            }
            if (!pier && (cell == 3 || cell == 8)) {
               b.hard(x, 9, z, step(b, cell == 3 ? W : E, true));
            }
            boolean wet = x >= -18 && x <= 1;
            if (z == 0) {
               if (wet) {
                  b.hard(x, 13, 0, Mat.WATER);
               }
            } else if (wet || b.r() < 0.7) {
               b.hard(x, 13, z, brick(b, 6));
            }
         }
         if (pier && cell == 1) {
            for (int dx = -2; dx <= 2; dx++) {
               for (int dz = -2; dz <= 2; dz++) {
                  if ((Math.abs(dx) == 2) != (Math.abs(dz) == 2)) {
                     b.hard(x + dx, 0, dz, step(b, inward(dx, dz), false));
                  }
               }
            }
         }
      }
      b.hard(-19, 13, 0, brick(b, 6));
      // the water off the broken end, and its basin
      b.hard(2, 13, 0, Mat.of(Mat.WATER, 1));
      for (int y = 0; y <= 12; y++) {
         b.hard(2, y, 0, Mat.of(Mat.WATER, 8));
      }
      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            boolean rim = Math.abs(dx) == 2 || Math.abs(dz) == 2;
            if (Math.abs(dx) == 2 && Math.abs(dz) == 2) {
               continue;
            }
            for (int y = -3; y <= -1; y++) {
               b.hard(3 + dx, y, dz, rim || y == -3 ? (b.r() < 0.5 ? Mat.MOSSY_COBBLE : Mat.COBBLE) : Mat.WATER);
            }
         }
      }
      for (int n = 0; n < 12; n++) {
         int x = 4 + b.rnd.nextInt(5), z = -3 + b.rnd.nextInt(7);
         if (Math.abs(z) > 2 || x > 6) {
            b.hard(x, 0, z, b.r() < 0.4 ? Mat.of(Mat.BRICK_SLAB, 0) : brick(b, 0));
         }
      }
      vines(b, 0.14, 4, 7);
      moss(b, 0.2);
      link(b);
      footing(b, 6, Mat.COBBLE);
      return new Trees.Shape(b, false);
   }

   /**
    * The Crown Gate: the arch the old road came in under. Two piers and a pointed archway nine high, a cornice and
    * a battlemented attic with the crown in green bronze on both faces, a king and a queen in their niches, a lamp
    * on a chain in the passage, the stubs of the boundary wall to either side and the road's paving under it.
    */
   private static Trees.Shape gate(Trees.B b) {
      for (int x = -7; x <= 7; x++) {
         for (int z = -2; z <= 2; z++) {
            int ax = Math.abs(x);
            for (int y = 0; y <= 14; y++) {
               boolean opening = ax <= 2 && y <= 7 || ax <= 1 && y == 8 || ax == 0 && y == 9;
               boolean hollow = y >= 12 && ax < 7 && Math.abs(z) < 2 && y < 14;
               boolean niche = z == 2 && ax >= 4 && ax <= 6 && y >= 2 && y <= 5;
               boolean crumbled = x + (y - 12) * 1.5 + 2 * Terrain.noise(x * 0.5, y * 0.5 + z, 617) > 8.2;
               if (opening || hollow || niche || crumbled) {
                  continue;
               }
               if (ax == 2 && y == 8 || ax == 1 && y == 9) {
                  b.hard(x, y, z, step(b, x < 0 ? W : E, true));
               } else if (Math.abs(z) == 2 && (ax <= 2 && y == 13 || (ax == 0 || ax == 2) && y == 14)) {
                  b.hard(x, y, z, b.r() < 0.3 ? Mat.OLD_COPPER : Mat.COPPER);
               } else {
                  b.hard(x, y, z, ax == 0 && y == 10 || y == 11 || y == 6 && Math.abs(z) == 2 && ax >= 4 ? Mat.CHISELED : brick(b, y));
               }
            }
            if (z == 2 && ax == 5) {
               b.hard(x, 2, 2, Mat.POLISHED_DIORITE);
               b.hard(x, 3, 2, Mat.DIORITE);
               b.hard(x, 4, 2, Mat.of(Mat.DIORITE_WALL, Mat.UP));
            }
         }
      }
      // the plinths, the cornice and the battlements
      for (int x = -8; x <= 8; x++) {
         for (int z = -3; z <= 3; z++) {
            int ax = Math.abs(x);
            boolean ring = (ax == 8 || Math.abs(z) == 3) && !(ax == 8 && Math.abs(z) == 3);
            if (!ring) {
               continue;
            }
            int face = ax == 8 ? (x > 0 ? W : E) : (z > 0 ? N : S);
            if (ax >= 3) {
               b.hard(x, 0, z, brick(b, 0));
               b.hard(x, 1, z, step(b, face, false));
            }
            if (!b.empty(x - (ax == 8 ? Integer.signum(x) : 0), 12, z - (ax == 8 ? 0 : Integer.signum(z)))) {
               b.hard(x, 12, z, step(b, face, true));
            }
         }
      }
      for (int x = -7; x <= 7; x++) {
         for (int z = -2; z <= 2; z++) {
            boolean rim = Math.abs(x) == 7 || Math.abs(z) == 2;
            if (rim && (x + z & 1) == 0 && !b.empty(x, 14, z)) {
               b.hard(x, 15, z, brick(b, 15));
            }
         }
      }
      b.hard(0, 9, 0, Mat.CHAIN);
      b.hard(0, 8, 0, Mat.CHAIN);
      b.hard(0, 7, 0, Mat.of(Mat.LANTERN, 1));
      // the boundary wall's stubs, and the rubble of the corner that fell
      for (int side = -1; side <= 1; side += 2) {
         for (int d = 8; d <= 13; d++) {
            int h = Math.max(1, 15 - d - (int) (b.r() * 2) - (side > 0 ? 2 : 0));
            for (int y = 0; y < h; y++) {
               b.hard(side * d, y, 0, brick(b, y));
            }
         }
      }
      for (int n = 0; n < 14; n++) {
         int x = 8 + b.rnd.nextInt(5), z = -4 + b.rnd.nextInt(9);
         if (z != 0) {
            b.hard(x, 0, z, b.r() < 0.35 ? Mat.of(Mat.BRICK_SLAB, 0) : brick(b, 0));
         }
      }
      // the road
      for (int x = -2; x <= 2; x++) {
         for (int z = -13; z <= 13; z++) {
            double u = b.r();
            if (u < 0.82 - 0.03 * Math.max(0, Math.abs(z) - 4)) {
               b.hard(x, -1, z, u < 0.3 ? Mat.COBBLE : u < 0.4 ? Mat.GRAVEL : brick(b, 0));
               clear(b, x, z);
            }
         }
      }
      return done(b, 0.11, 3, 0.22, 4);
   }
}
