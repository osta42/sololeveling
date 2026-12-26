package com.sololeveling;

import static com.sololeveling.Sculpt.hash;

import java.util.ArrayList;
import java.util.List;

/**
 * The isles of the Held Blossom, worked out as plain numbers: which kind of block stands where, in both arrangements, where
 * the roads run and which part of the Held Isle each cut takes. No block of the game is named here ({@link GateA2} does
 * that), so the same grid serves the building, the cuts, the ending and what is carved to fit it.
 */
final class GateA2Garden {
   // ---------------------------------------------------------------- kinds of block
   static final byte AIR = 0, GRASS = 1, MOSS = 2, DIRT = 3, ROOTED = 4, STONE = 5, TUFF = 6, WALL = 7, PAVE = 8, CLAY = 9, QUARTZ = 10, CALCITE = 11, SLAB = 12, TOPSLAB = 13, POST = 14, TRUNK = 15,
      BOUGH = 16, LEAF = 17, PINK = 18, WHITE = 19, HEDGE = 20, HEDGEWOOD = 21, COARSE = 22, GRAVEL = 23, POOL = 24, LIGHT = 25, PLANK = 26, TULIP = 27, LILY = 28, ALLIUM = 29, CHISELED = 30;

   /** Isle marks, as in the plan's drawing. */
   static final int A = 0, B = 1, C = 2, G = 3, D = 4, E = 5, F = 6;
   /** Middle x, middle z, radius, y of the feet. */
   static final double[][] ISLES = {{0, 64, 14, 0}, {-42, 40, 22, 2}, {44, 34, 20, 2}, {0, 24, 14, 4}, {-58, -6, 17, 9}, {60, -12, 17, 9}, {0, -34, 34, 12}};

   static final int X0 = -80, X1 = 82, Y0 = -32, Y1 = 80, Z0 = -108, Z1 = 82;
   private static final int WX = X1 - X0 + 1, WY = Y1 - Y0 + 1, WZ = Z1 - Z0 + 1;
   /** The Held Isle's feet, its cuts, and the highest thing on it that is cut with it. */
   static final int TOP = 12, SIDE = 17, SOUTH = -14, HIGH = 24;
   /** The three pieces he prunes. */
   static final int WEST = 0, EAST = 1, FRONT = 2;
   /** Rows of the two roads to the Held Isle that are missing until the way is open. */
   static final int LAST = 9;

   /** A road: which isles it joins, and its blocks row by row from the lower end. */
   static final class Road {
      final int from, to;
      /** x, y, z, kind, row. */
      final List<int[]> cells = new ArrayList<>();
      /** Rows where there is no step and petals carry you: x, y of the feet, z, across (-2 to 2), row. */
      final List<int[]> carpet = new ArrayList<>();
      int rows;

      Road(int from, int to) {
         this.from = from;
         this.to = to;
      }
   }

   private static final GateA2Garden[] MADE = new GateA2Garden[2];

   final int arrangement;
   final byte[] cells = new byte[WX * WY * WZ];
   final List<Road> roads = new ArrayList<>();
   private final java.util.BitSet road = new java.util.BitSet();
   /** The pillars round the lawn, in order: x, z of the first of their four blocks, and height. */
   static final int[][] PILLARS = pillars();
   /** The great tree's boughs: x, y, z of the middle of each cloud of blossom, and its radius. */
   static final double[][] CLOUDS = clouds();

   static synchronized GateA2Garden get(int arrangement) {
      if (MADE[arrangement] == null) {
         MADE[arrangement] = new GateA2Garden(arrangement);
      }
      return MADE[arrangement];
   }

   private GateA2Garden(int arrangement) {
      this.arrangement = arrangement;
      this.build();
   }

   private static int[][] pillars() {
      List<int[]> all = new ArrayList<>();
      int n = 16;
      for (int i = 0; i < n; i++) {
         double a = Math.PI * 2 * (i + 0.5) / n;
         int x = (int)Math.round(Math.cos(a) * 22.8), z = (int)Math.round(Math.sin(a) * 22.8) - 30;
         // none where the tree stands, and none across the roads
         if (z < -44 && x < 7 || Math.abs(x) > 18 && Math.abs(z + 24) < 4) {
            all.add(null);
         } else {
            all.add(new int[] {x < 0 ? x - 1 : x, z, i % 5 == 3 ? 4 : i % 7 == 5 ? 6 : 9});
         }
      }
      return all.toArray(int[][]::new);
   }

   /** The arches between pillars that still stand whole: x, z of either middle, and the piece it goes with, or -1. */
   static List<double[]> arches() {
      List<double[]> all = new ArrayList<>();
      for (int i = 0; i < PILLARS.length; i++) {
         int[] a = PILLARS[i], b = PILLARS[(i + 1) % PILLARS.length];
         if (a != null && b != null && a[2] == 9 && b[2] == 9) {
            int one = piece(a[0], TOP, a[1]), two = piece(b[0], TOP, b[1]);
            all.add(new double[] {a[0] + 0.5, a[1] + 0.5, b[0] + 0.5, b[1] + 0.5, one >= 0 ? one : two});
         }
      }
      return all;
   }

   // ---------------------------------------------------------------- the grid

   private static int at(int x, int y, int z) {
      return ((y - Y0) * WZ + z - Z0) * WX + x - X0;
   }

   static boolean inside(int x, int y, int z) {
      return x >= X0 && x <= X1 && y >= Y0 && y <= Y1 && z >= Z0 && z <= Z1;
   }

   byte kind(int x, int y, int z) {
      return inside(x, y, z) ? this.cells[at(x, y, z)] : AIR;
   }

   void set(int x, int y, int z, int kind) {
      if (inside(x, y, z)) {
         this.cells[at(x, y, z)] = (byte)kind;
      }
   }

   private void put(int x, int y, int z, int kind) {
      if (inside(x, y, z) && this.cells[at(x, y, z)] == AIR) {
         this.cells[at(x, y, z)] = (byte)kind;
      }
   }

   private void fill(int x0, int y0, int z0, int x1, int y1, int z1, int kind) {
      for (int x = x0; x <= x1; x++) {
         for (int y = y0; y <= y1; y++) {
            for (int z = z0; z <= z1; z++) {
               this.set(x, y, z, kind);
            }
         }
      }
   }

   boolean onRoad(int x, int y, int z) {
      return inside(x, y, z) && this.road.get(at(x, y, z));
   }

   /** Something a body does not pass through. */
   static boolean solid(int kind) {
      return kind != AIR && kind != LIGHT && kind != TULIP && kind != LILY && kind != ALLIUM;
   }

   /** Fills its whole block: nothing falls out of leaves that lie on it. */
   static boolean whole(int kind) {
      return solid(kind) && kind != SLAB && kind != TOPSLAB && kind != POST;
   }

   // ---------------------------------------------------------------- the pieces of the Held Isle

   /** Which piece this place is on: one of the three, or -1 for the ground that stays. Roads are never part of one. */
   static int piece(int x, int y, int z) {
      if (y > HIGH || y < Y0 || Math.hypot(x, z + 34) > 37.5 || Math.abs(x) > 37) {
         return -1;
      }
      return x < -SIDE ? WEST : x > SIDE ? EAST : z > SOUTH ? FRONT : -1;
   }

   /** The same for a point. */
   static int piece(double x, double y, double z) {
      return piece((int)Math.round(x), (int)Math.floor(y), (int)Math.round(z));
   }

   /** All that is cut away with a piece, nearest the cut first. */
   List<int[]> pieceCells(int piece) {
      List<int[]> all = new ArrayList<>();
      for (int y = Y0; y <= HIGH; y++) {
         for (int z = -72; z <= 4; z++) {
            for (int x = -37; x <= 37; x++) {
               if (this.cells[at(x, y, z)] != AIR && piece(x, y, z) == piece && !this.onRoad(x, y, z)) {
                  all.add(new int[] {x, y, z, this.cells[at(x, y, z)]});
               }
            }
         }
      }
      all.sort(java.util.Comparator.comparingInt(c -> piece == FRONT ? c[2] : Math.abs(c[0])));
      return all;
   }

   /** Where a road to the Held Isle grows on to when the ground it led to is gone: x, z of the feet and how far along, on y 12. */
   static List<int[]> bridge(int piece) {
      List<int[]> all = new ArrayList<>();
      double x0 = piece == WEST ? -36 : 37, z0 = piece == WEST ? -19.4 : -21.7, x1 = piece == WEST ? -SIDE : SIDE, z1 = -23;
      double dx = x1 - x0, dz = z1 - z0, l = Math.hypot(dx, dz);
      for (int x = -36; x <= 37; x++) {
         for (int z = -30; z <= -14; z++) {
            double t = ((x - x0) * dx + (z - z0) * dz) / l, off = Math.abs((x - x0) * dz - (z - z0) * dx) / l;
            if (piece(x, TOP, z) == piece && t >= -0.5 && off <= 2.3) {
               all.add(new int[] {x, z, (int)t});
            }
         }
      }
      all.sort(java.util.Comparator.comparingInt(c -> c[2]));
      return all;
   }

   // ---------------------------------------------------------------- the ground

   static double noise(double x, double z, double s, int seed) {
      x /= s;
      z /= s;
      int i = (int)Math.floor(x), j = (int)Math.floor(z);
      double u = x - i, w = z - j;
      u = u * u * (3 - 2 * u);
      w = w * w * (3 - 2 * w);
      return (hash(i, j, seed) * (1 - u) + hash(i + 1, j, seed) * u) * (1 - w) + (hash(i, j + 1, seed) * (1 - u) + hash(i + 1, j + 1, seed) * u) * w;
   }

   /** How far out this place is on an isle, its ragged edge reckoned in. */
   static double out(double x, double z, double radius, int seed) {
      return Math.hypot(x, z) + 3.4 * (noise(x + seed * 40, z, 6, seed) - 0.5) * Math.min(1.5, radius / 12);
   }

   /** How deep an isle goes here. */
   static double deep(double x, double z, double d, double radius, int seed) {
      return radius * (0.95 * Math.pow(Math.max(0, 1 - d / radius), 0.62) + 0.1) * (0.7 + 0.6 * noise(x, z + seed * 9, 4, seed + 1)) + 1.4;
   }

   /** What an isle is made of, {@code y} blocks under its turf. */
   static int earth(int x, int y, int z, int seed) {
      return y == 0 ? noise(x, z, 4.5, seed + 11) + 0.35 * (hash(x, seed, z) - 0.5) > 0.5 ? GRASS : MOSS : y <= 2 ? hash(x, y, z) > 0.4 ? ROOTED : DIRT : noise(x - y * 2, z, 5, seed + 3) > 0.55 ? STONE : noise(x, y * 1.7, 4, seed + 5) > 0.6 ? TUFF : ROOTED;
   }

   /** The faces he leaves are as smooth as cheese: layer on layer. */
   private static int layer(int y) {
      return y == 0 ? MOSS : y <= 3 ? ROOTED : y <= 5 ? DIRT : y % 7 < 2 ? STONE : y % 7 < 6 ? TUFF : ROOTED;
   }

   private void isle(int mark) {
      double[] isle = ISLES[mark];
      int q = (int)isle[2] + 3, cx = (int)isle[0], cz = (int)isle[1], top = (int)isle[3] - 1, seed = 3 + mark;
      double r = isle[2];
      for (int x = -q; x <= q; x++) {
         for (int z = -q; z <= q; z++) {
            double d = out(x, z, r, seed);
            if (d > r) {
               continue;
            }
            double dep = deep(x, z, d, r, seed);
            int wx = cx + x, wz = cz + z;
            boolean face = mark == F && (Math.abs(wx) >= SIDE - 1 && Math.abs(wx) <= SIDE + 2 || Math.abs(wx) <= SIDE + 1 && wz >= SOUTH - 1 && wz <= SOUTH + 2);
            for (int y = 0; y <= dep; y++) {
               if (face) {
                  this.set(wx, top - y, wz, y == 0 ? earth(wx, 0, wz, seed) : layer(y));
               } else if (y < 2 || d > r - 2.3 || y > dep - 2.4) {
                  this.set(wx, top - y, wz, earth(wx, y, wz, seed));
               } else if (y == 2) {
                  this.set(wx, top - y, wz, WALL);
               }
            }
         }
      }
      for (int x = -q; x <= q; x += 8) {
         for (int z = -q; z <= q; z += 8) {
            if (Math.hypot(x, z) < r) {
               this.put(cx + x, top + 6, cz + z, LIGHT);
            }
         }
      }
   }

   /** The isle nobody goes to: cut through, one half lower, its colour gone. */
   private void pruned(int mark) {
      double[] isle = ISLES[mark];
      int q = (int)isle[2] + 3, cx = (int)isle[0], cz = (int)isle[1], top = (int)isle[3] - 1, seed = 3 + mark;
      double r = isle[2];
      for (int x = -q; x <= q; x++) {
         for (int z = -q; z <= q; z++) {
            double d = out(x, z, r, seed);
            if (d > r) {
               continue;
            }
            // the cut runs aslant, straight as a rule
            double cut = x * 0.94 + z * 0.34;
            int wx = cx + x + (cut < 0 ? -3 : 3), wz = cz + z + (cut < 0 ? -1 : 1), up = top - (cut < 0 ? 0 : 3);
            double dep = deep(x, z, d, r, seed);
            for (int y = 0; y <= dep; y++) {
               if (Math.abs(cut) < 2.2) {
                  this.set(wx, up - y, wz, layer(y));
               } else if (y < 2 || d > r - 2.3 || y > dep - 2.4) {
                  this.set(wx, up - y, wz, y == 0 ? hash(x, seed, z) > 0.45 ? COARSE : hash(x, 5, z) > 0.4 ? GRAVEL : ROOTED : earth(wx, y, wz, seed));
               }
            }
            int stump = mark == B && Math.floorMod(x, 7) == 0 && Math.floorMod(z, 7) == 0 && Math.abs(x) <= 7 && Math.abs(z) <= 7 ? 1 : 0;
            if (stump == 1 && Math.abs(cut) > 2.2) {
               this.set(wx, up + 1, wz, BOUGH);
            }
         }
      }
   }

   // ---------------------------------------------------------------- trees

   private void line(double x0, double y0, double z0, double x1, double y1, double z1, double r0, double r1, int floor) {
      double l = Math.sqrt((x1 - x0) * (x1 - x0) + (y1 - y0) * (y1 - y0) + (z1 - z0) * (z1 - z0));
      int n = Math.max(1, (int)Math.ceil(l * 2));
      for (int i = 0; i <= n; i++) {
         double t = i / (double)n, r = r0 + (r1 - r0) * t, x = x0 + (x1 - x0) * t, y = y0 + (y1 - y0) * t, z = z0 + (z1 - z0) * t;
         int q = (int)Math.ceil(r);
         for (int a = -q; a <= q; a++) {
            for (int b = -q; b <= q; b++) {
               for (int c = -q; c <= q; c++) {
                  int bx = (int)Math.round(x) + a, by = (int)Math.round(y) + b, bz = (int)Math.round(z) + c;
                  double e = Math.sqrt((bx - x) * (bx - x) + (by - y) * (by - y) + (bz - z) * (bz - z));
                  if (by >= floor && e <= Math.max(0.55, r)) {
                     // bark shows, wood within does not: leave a great trunk hollow
                     if (r > 3.2 && e < r - 2.2) {
                        continue;
                     }
                     this.set(bx, by, bz, noise(bx * 1.3 + bz, by * 0.3, 2.2, 31) > 0.5 ? BOUGH : TRUNK);
                  }
               }
            }
         }
      }
   }

   private static double[][] clouds() {
      double h = 62;
      List<double[]> all = new ArrayList<>();
      double[] tip = tip();
      for (int i = 0; i < 15; i++) {
         double q = Math.PI * 2 * i * 0.618 + 2, up = 0.4 + 0.5 * hash(i, 2, 1), l = h * (0.3 + 0.26 * hash(i, 2, 2));
         double fx = tip[0] * up, fy = h * 0.62 * up, fz = tip[2] * up;
         // x, y, z and radius of the blossom, then where the bough leaves the trunk and where it bends
         all.add(new double[] {-5 + fx + Math.cos(q) * l, TOP + fy + l * 0.55, -56 + fz + Math.sin(q) * l, h * 0.17, -5 + fx, TOP + fy, -56 + fz, -5 + fx + Math.cos(q) * l * 0.6, TOP + fy + l * 0.42, -56 + fz + Math.sin(q) * l * 0.6});
      }
      // the crown's own middle, and two low boughs over the lawn, so that whoever fights there has flowers for a ceiling
      all.add(new double[] {-3, TOP + 50, -57, 11.5, -3, TOP + 38, -57, -3, TOP + 44, -57});
      all.add(new double[] {9, TOP + 33, -31, 9.5, 0, TOP + 21, -53, 5, TOP + 30, -42});
      all.add(new double[] {-15, TOP + 35, -29, 9, -5, TOP + 24, -53, -11, TOP + 32, -41});
      return all.toArray(double[][]::new);
   }

   private static double[] tip() {
      double h = 62;
      return new double[] {h * 0.07 * Math.sin(6 * 0.9 + 2), h * 0.62, h * 0.05 * Math.cos(6 * 1.2 + 2)};
   }

   private void greatTree() {
      double h = 62;
      int x = -5, z = -56;
      double[] a = {0, -1, 0};
      for (int i = 0; i < 7; i++) {
         double[] b = {h * 0.07 * Math.sin(i * 0.9 + 2), h * 0.62 * (i + 1) / 7, h * 0.05 * Math.cos(i * 1.2 + 2)};
         this.line(x + a[0], TOP + a[1], z + a[2], x + b[0], TOP + b[1], z + b[2], 4.7 * (1.05 - i * 0.1), 4.7 * (0.95 - i * 0.1), TOP - 1);
         a = b;
      }
      for (int i = 0; i < 8; i++) {
         double q = Math.PI * 2 * i / 8 + 2.2, c = Math.cos(q), s = Math.sin(q), l = s > 0.55 ? 7.2 : Math.abs(c) > 0.7 ? 10.5 : 11.5;
         this.line(x + c * 2, TOP + 5.5, z + s * 2, x + c * l * 0.62, TOP + 1.4, z + s * l * 0.62, 2.1, 1.5, TOP - 1);
         this.line(x + c * l * 0.62, TOP + 1.4, z + s * l * 0.62, x + c * l, TOP - 0.8, z + s * l, 1.5, 0.8, TOP - 1);
      }
      for (double[] c : CLOUDS) {
         this.line(c[4], c[5], c[6], c[7], c[8], c[9], 1.9, 1.4, TOP);
         this.line(c[7], c[8], c[9], c[0], c[1] - 1, c[2], 1.4, 0.8, TOP);
         // twigs that hold the blossom from within
         for (int k = 0; k < 5; k++) {
            double g = k * 1.257 + c[0];
            this.line((c[7] + c[0]) / 2, (c[8] + c[1]) / 2, (c[9] + c[2]) / 2, c[0] + Math.cos(g) * c[3] * 0.9, c[1] - 1, c[2] + Math.sin(g) * c[3] * 0.9, 0.6, 0.5, TOP);
         }
      }
      for (double[] c : CLOUDS) {
         this.cloud(c[0], c[1], c[2], c[3] * 1.3, c[3] * 0.62, CLOUDS);
      }
   }

   private static double within(double[] c, double x, double y, double z) {
      double w = c[3] * 1.3, t = c[3] * 0.62;
      return Math.sqrt((x - c[0]) * (x - c[0]) / (w * w) + (y - c[1]) * (y - c[1]) / (t * t) + (z - c[2]) * (z - c[2]) / (w * w));
   }

   private void cloud(double cx, double cy, double cz, double wide, double tall, double[][] others) {
      int q = (int)Math.ceil(wide) + 1, u = (int)Math.ceil(tall) + 1;
      for (int x = (int)cx - q; x <= cx + q; x++) {
         for (int y = (int)cy - u; y <= cy + u; y++) {
            for (int z = (int)cz - q; z <= cz + q; z++) {
               double e = Math.sqrt((x - cx) * (x - cx) / (wide * wide) + (y - cy) * (y - cy) / (tall * tall) + (z - cz) * (z - cz) / (wide * wide));
               double rag = 0.24 * (noise(x + y * 0.7, z - y * 0.4, 3.4, 77) - 0.5) + 0.12 * (hash(x, y, z) - 0.5);
               if (e + rag > 1 || others != null && e < 0.72 || others == null && e < 0.45) {
                  continue;
               }
               if (others != null) {
                  boolean deep = false;
                  for (double[] o : others) {
                     deep |= (o[0] != cx || o[2] != cz) && within(o, x, y, z) < 0.74;
                  }
                  if (deep) {
                     continue;
                  }
               }
               this.put(x, y, z, LEAF);
            }
         }
      }
   }

   /** A cherry tree of common size. */
   private void tree(int x, int y, int z, double h, int seed) {
      double lx = (hash(seed, 1, 4) - 0.5) * 1.6, lz = (hash(seed, 2, 4) - 0.5) * 1.6;
      this.line(x, y - 1, z, x, y + h * 0.3, z, 0.5, 0.5, y - 1);
      this.line(x, y + h * 0.3, z, x + lx, y + h * 0.6, z + lz, 0.5, 0.5, y);
      for (int i = 0; i < 5; i++) {
         double q = Math.PI * 2 * i / 5 + seed, l = h * 0.28;
         double ex = x + lx + Math.cos(q) * l, ey = y + h * (0.62 + 0.16 * hash(seed, i, 6)), ez = z + lz + Math.sin(q) * l;
         this.line(x + lx * 0.7, y + h * 0.5, z + lz * 0.7, ex, ey, ez, 0.4, 0.4, y);
         this.cloud(ex, ey, ez, h * 0.24, h * 0.15, null);
      }
      this.cloud(x + lx, y + h * 0.86, z + lz, h * 0.28, h * 0.17, null);
   }

   /** Nothing may fall: where a leaf has air under it stands wool, and the carved blossom before it hides that. */
   private void line() {
      for (int y = Y0 + 1; y <= Y1; y++) {
         for (int z = Z0; z <= Z1; z++) {
            for (int x = X0; x <= X1; x++) {
               if (this.cells[at(x, y, z)] == LEAF && !whole(this.cells[at(x, y - 1, z)])) {
                  this.cells[at(x, y, z)] = hash(x, y, z) < (y > 30 ? 0.34 : 0.1) ? WHITE : PINK;
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- roads

   private Road road(int from, int to, double tx, double tz, double bend) {
      double[] a = ISLES[from], b = ISLES[to];
      Road road = new Road(from, to);
      double cx = tx == 0 && tz == 0 ? b[0] : tx, cz = tx == 0 && tz == 0 ? b[1] : tz, dx = cx - a[0], dz = cz - a[1], l = Math.hypot(dx, dz);
      dx /= l;
      dz /= l;
      // from three blocks inside one isle to three inside the other
      double s0 = a[2] - 4, s1 = l - (to == F ? -3 : b[2] - 3), len = s1 - s0, edge = l - (to == F ? 1 : b[2] + 1.5);
      double[][] line = new double[(int)(len * 4) + 1][];
      for (int i = 0; i < line.length; i++) {
         double t = i / (double)(line.length - 1), s = s0 + len * t, side = bend * 4 * t * (1 - t);
         line[i] = new double[] {a[0] + dx * s - dz * side, a[1] + dz * s + dx * side, s};
      }
      double rise = b[3] - a[3], run = Math.max(2 * rise + 1, edge - a[2] - 1), start = edge - run;
      int x0 = (int)Math.min(line[0][0], line[line.length - 1][0]) - 8, x1 = (int)Math.max(line[0][0], line[line.length - 1][0]) + 8;
      int z0 = (int)Math.min(line[0][1], line[line.length - 1][1]) - 8, z1 = (int)Math.max(line[0][1], line[line.length - 1][1]) + 8;
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            int near = 0;
            double best = 1e9;
            for (int i = 0; i < line.length; i++) {
               double d = (line[i][0] - x) * (line[i][0] - x) + (line[i][1] - z) * (line[i][1] - z);
               if (d < best) {
                  best = d;
                  near = i;
               }
            }
            best = Math.sqrt(best);
            if (best > 2.55 || (near == 0 || near == line.length - 1) && best > 0.8) {
               continue;
            }
            double s = line[near][2];
            // each whole block of rise is two half steps close together, then a landing
            double u = Math.clamp(s - start, 0, run - 1e-6), part = rise == 0 ? run : run / rise, step = Math.min(1.25, part / 2), f = u % part;
            int row = (int)Math.floor(s - s0), half = s >= edge ? (int)(2 * rise) : 2 * (int)(u / part) + (f >= part - step ? 1 : 0);
            boolean flat = half % 2 == 0, still = flat && f > 1 && f < part - step - 0.8;
            int feet = (int)a[3] + half / 2, y = flat ? feet - 1 : feet;
            boolean inA = this.ground(x, z) == (int)a[3] - 1, inB = this.ground(x, z) == (int)b[3] - 1;
            boolean gap = still && (int)(u / part) % 2 == (rise > 3 ? 1 : 0) && s > a[2] + 2.5 && s < edge - 1;
            if (best > 2.0 && hash(x, 7, z) > 0.62 && !inA && !inB) {
               continue;
            }
            int kind = !flat ? SLAB : gap ? WALL : hash(x, 3, z) < 0.25 ? CALCITE : hash(x, 4, z) < 0.13 ? PAVE : QUARTZ;
            if (flat && (inA && half == 0 || inB && half == 2 * rise)) {
               // on the isles it is paving in the grass, fading out
               if (hash(x, 9, z) < 0.35 || best > 1.6) {
                  continue;
               }
               kind = hash(x, 4, z) < 0.5 ? PAVE : QUARTZ;
            }
            road.cells.add(new int[] {x, y, z, kind, row});
            if (gap) {
               road.carpet.add(new int[] {x, feet, z, (int)Math.round(best), row});
            } else if (flat && !inA && !inB && hash(x, 11, z) > 0.45) {
               road.cells.add(new int[] {x, y - 1, z, hash(x, 12, z) > 0.5 ? QUARTZ : CALCITE, row});
            }
            road.rows = Math.max(road.rows, row + 1);
         }
      }
      road.cells.sort(java.util.Comparator.comparingInt(c -> c[4]));
      for (int[] c : road.cells) {
         this.set(c[0], c[1], c[2], c[3]);
         if (piece(c[0], c[1], c[2]) < 0) {
            this.road.set(at(c[0], c[1], c[2]));
         }
         for (int up = 1; up <= 4; up++) {
            if (inside(c[0], c[1] + up, c[2]) && road.cells.stream().noneMatch(o -> o[0] == c[0] && o[2] == c[2] && o[1] > c[1])) {
               this.set(c[0], c[1] + up, c[2], AIR);
            }
         }
      }
      this.roads.add(road);
      return road;
   }

   /** The road between two isles, or null if this arrangement has none. */
   Road between(int from, int to) {
      for (Road road : this.roads) {
         if (road.from == from && road.to == to) {
            return road;
         }
      }
      return null;
   }

   /** The y of an isle's turf here, or -99 over the void. */
   int ground(int x, int z) {
      for (int i = 0; i < ISLES.length; i++) {
         if (i == (this.arrangement == 0 ? C : B)) {
            continue;
         }
         double[] isle = ISLES[i];
         if (Math.hypot(x - isle[0], z - isle[1]) < isle[2] + 3 && out(x - isle[0], z - isle[1], isle[2], 3 + i) <= isle[2]) {
            return (int)isle[3] - 1;
         }
      }
      return -99;
   }

   // ---------------------------------------------------------------- all of it

   private void build() {
      boolean first = this.arrangement == 0;
      for (int i = 0; i < ISLES.length; i++) {
         if (i == (first ? C : B)) {
            this.pruned(i);
         } else {
            this.isle(i);
         }
      }
      this.gateLawn();
      if (first) {
         this.orchard();
      } else {
         this.nursery();
      }
      this.sundial();
      this.falls();
      this.walk();
      this.greatTree();
      this.lawn();
      this.line();
      if (first) {
         this.road(A, B, 0, 0, 1.5);
         this.road(B, G, 0, 0, 0);
         this.road(G, E, 0, 0, 5);
         this.road(B, D, 0, 0, 0);
      } else {
         this.road(A, C, 0, 0, -1.5);
         this.road(C, G, 0, 0, 0);
         this.road(G, D, 0, 0, -5);
         this.road(C, E, 0, 0, 0);
      }
      this.road(D, F, -31, -20, 0);
      this.road(E, F, 32, -23, 0);
   }

   private int stone(int x, int y, int z) {
      double p = hash(x, y * 3 + 1, z);
      return p < 0.25 ? CALCITE : p < 0.37 ? PAVE : QUARTZ;
   }

   private void gateLawn() {
      // a stone ring standing in the grass: the way they came
      for (int x = -5; x <= 5; x++) {
         for (int y = -1; y <= 9; y++) {
            double d = Math.hypot(x, y - 4);
            if (d <= 5.3 && d >= 3.9) {
               this.set(x, y, 74, this.stone(x, y, 74));
               if (d > 4.4 && y < 2) {
                  this.set(x, y, 75, this.stone(x, y, 75));
               }
            }
         }
      }
      for (int x = -2; x <= 2; x++) {
         for (int z = 62; z <= 73; z++) {
            if (hash(x, 1, z) > 0.45 + Math.abs(x) * 0.12) {
               this.set(x, -1, z, hash(x, 2, z) > 0.5 ? PAVE : QUARTZ);
            }
         }
      }
      this.tree(-9, 0, 71, 8.5, 5);
      this.tree(9, 0, 59, 9.5, 8);
   }

   private void orchard() {
      for (int i = 0; i < 9; i++) {
         this.tree(-49 + i % 3 * 7, 2, 33 + i / 3 * 7, 8.4 + 1.6 * hash(i, 3, 3), 20 + i);
      }
      for (int[] at : new int[][] {{-57, 34}, {-54, 51}, {-30, 27}}) {
         this.hedge(at[0], 2, at[1], 1.7, false);
      }
   }

   private void nursery() {
      for (int i = 0; i < 6; i++) {
         int x = i % 2 == 0 ? 37 : 51, z = 25 + i / 2 * 9;
         for (int a = -4; a <= 4; a++) {
            for (int b = -2; b <= 2; b++) {
               this.set(x + a, 2, z + b, Math.abs(a) == 4 || Math.abs(b) == 2 ? PLANK : ROOTED);
            }
         }
      }
      this.tree(58, 2, 26, 9, 41);
      this.tree(31, 2, 44, 8, 43);
      this.hedge(58, 2, 43, 1.7, true);
   }

   private void sundial() {
      for (int x = -13; x <= 13; x++) {
         for (int z = 11; z <= 37; z++) {
            double d = Math.hypot(x, z - 24);
            if (d < 6.5 && this.kind(x, 3, z) != AIR) {
               this.set(x, 3, z, d > 5.4 ? QUARTZ : hash(x, 2, z) > 0.6 ? MOSS : PAVE);
            }
            // low hedges in four quarters
            double a = Math.abs(Math.IEEEremainder(Math.toDegrees(Math.atan2(z - 24, x)) + 45, 90));
            if (d >= 8.4 && d < 9.6 && a < 27) {
               this.set(x, 4, z, HEDGE);
            }
         }
      }
      this.fill(-1, 4, 23, 1, 4, 25, QUARTZ);
      this.set(0, 5, 24, CHISELED);
      this.set(0, 6, 24, SLAB);
      // the shadow has worn a groove, for it never moved
      for (int i = 2; i <= 5; i++) {
         this.set(-(int)Math.round(i * 0.55), 3, 24 + i, GRAVEL);
      }
   }

   private void falls() {
      // a rock wall, with a niche behind the hanging water
      for (int z = -20; z <= 8; z++) {
         int high = (int)Math.round(12.6 - Math.pow(Math.abs(z + 7) / 13.5, 3) * 9 + 1.6 * (noise(z, 3, 3, 9) - 0.5));
         for (int x = -73; x <= -70; x++) {
            if (Math.hypot(x + 58, z + 6) > 18.4) {
               continue;
            }
            int lean = x == -70 ? (int)(noise(z, 8, 4, 12) * 3) : 0;
            for (int y = 5; y < 9 + high - lean; y++) {
               if (y >= 9 || this.kind(x, y, z) == AIR) {
                  this.set(x, y, z, noise(z, y * 1.4, 4, 15) > 0.62 ? MOSS : noise(z + x, y, 3, 16) > 0.5 ? STONE : TUFF);
               }
            }
         }
      }
      for (int z = -12; z <= -10; z++) {
         this.fill(-71, 9, z, -70, z == -11 ? 11 : 10, z, AIR);
      }
      this.fill(-72, 9, -13, -72, 12, -9, TUFF);
      this.set(-71, 8, -11, MOSS);
      // a pool like glass
      for (int x = -69; x <= -64; x++) {
         for (int z = -15; z <= -7; z++) {
            double d = Math.hypot((x + 68.5) / 4.4, (z + 11) / 4.2);
            if (d < 1) {
               this.set(x, 8, z, POOL);
               this.set(x, 7, z, PAVE);
            } else if (d < 1.35) {
               this.set(x, 8, z, this.stone(x, 8, z));
            }
         }
      }
      this.hedge(-61, 9, -2, 1.8, false);
      this.hedge(-57, 9, 4, 1.6, true);
      this.tree(-46, 9, 0, 9.5, 51);
      this.tree(-60, 9, -18, 7.5, 53);
   }

   private void walk() {
      // a garden wall round a corner
      for (int y = 5; y < 15; y++) {
         for (int z = -24; z <= -10; z++) {
            for (int x = 70; x <= 71; x++) {
               this.wall(x, y, z);
            }
         }
         for (int x = 54; x <= 71; x++) {
            for (int z = -25; z <= -24; z++) {
               this.wall(x, y, z);
            }
         }
      }
      for (int z = -24; z <= -10; z++) {
         this.set(70, 15, z, SLAB);
         this.set(71, 15, z, SLAB);
      }
      for (int x = 54; x <= 71; x++) {
         this.set(x, 15, -24, SLAB);
         this.set(x, 15, -25, SLAB);
      }
      this.fill(70, 9, -10, 71, 16, -9, QUARTZ);
      this.fill(54, 9, -25, 55, 16, -24, QUARTZ);
      // the bench, and room under it
      this.set(70, 9, -8, QUARTZ);
      this.set(70, 9, -4, QUARTZ);
      for (int z = -7; z <= -5; z++) {
         this.set(70, 9, z, TOPSLAB);
      }
      this.hedge(57, 9, -20, 1.6, false);
      this.hedge(67, 9, -20, 1.4, true);
      this.tree(66, 9, 1, 9, 61);
      this.tree(55, 9, 2, 8.5, 63);
      for (int z = -20; z <= -3; z++) {
         for (int x = 60; x <= 62; x++) {
            if (hash(x, 6, z) > 0.4) {
               this.set(x, 8, z, hash(x, 5, z) > 0.4 ? PAVE : CLAY);
            }
         }
      }
   }

   private void wall(int x, int y, int z) {
      if (Math.hypot(x - 60, z + 12) < 19.5 && (y >= 9 || this.kind(x, y, z) == AIR)) {
         this.set(x, y, z, this.stone(x, y, z));
      }
   }

   /** Clipped green: a ball or a cone. */
   private void hedge(int x, int y, int z, double r, boolean cone) {
      int high = cone ? 4 : (int)Math.round(r * 2);
      for (int a = -2; a <= 2; a++) {
         for (int c = -2; c <= 2; c++) {
            for (int b = 0; b < high; b++) {
               double d = Math.hypot(a, c), wide = cone ? r * (1.1 - b / 4.4) : Math.sqrt(Math.max(0, r * r + 0.5 - (b + 0.5 - r) * (b + 0.5 - r)));
               if (d <= wide) {
                  this.set(x + a, y + b, z + c, a == 0 && c == 0 && b < high - 1 ? HEDGEWOOD : HEDGE);
               }
            }
         }
      }
   }

   private void lawn() {
      for (int x = -21; x <= 21; x++) {
         for (int z = -51; z <= -9; z++) {
            double d = Math.hypot(x, z + 30);
            if (d > 20.2 || !solid(this.kind(x, TOP - 1, z)) || this.kind(x, TOP, z) != AIR && this.kind(x, TOP, z) != LIGHT) {
               continue;
            }
            double spoke = Math.abs(Math.IEEEremainder(Math.toDegrees(Math.atan2(z + 30, x)) + 22.5, 45)) * Math.PI / 180 * d;
            boolean line = Math.abs(x) == SIDE || z == SOUTH && Math.abs(x) <= SIDE;
            int kind = d > 18.6 || Math.abs(d - 8) < 0.6 || line ? QUARTZ : d > 8 && spoke < 0.75 ? QUARTZ : noise(x, z, 3.2, 90) + 0.5 * hash(x, 4, z) > 1.02 ? MOSS : hash(x, 5, z) > 0.8 ? CLAY : PAVE;
            if (d < 2.6) {
               kind = d < 1.2 ? CHISELED : QUARTZ;
            }
            this.set(x, TOP - 1, z, kind);
         }
      }
      // outside the paving the two cuts still show, as a joint nobody asks about
      for (int z = -64; z <= -2; z++) {
         for (int side = -1; side <= 1; side += 2) {
            if (this.kind(side * SIDE, TOP - 1, z) == GRASS || this.kind(side * SIDE, TOP - 1, z) == MOSS) {
               this.set(side * SIDE, TOP - 1, z, hash(z, 2, side) > 0.3 ? QUARTZ : CALCITE);
            }
         }
      }
      // a broken ring of arches
      for (int[] p : PILLARS) {
         if (p == null) {
            continue;
         }
         int x = p[0], z = p[1], high = p[2];
         for (int b = 0; b < 2; b++) {
            for (int c = 0; c < 2; c++) {
               int px = x + b, pz = z + c;
               if (this.kind(px, TOP - 1, pz) == AIR) {
                  continue;
               }
               for (int y = 0; y < high - (high < 9 ? (int)(hash(px, 1, pz) * 2.5) : 0); y++) {
                  this.set(px, TOP + y, pz, this.stone(px, y, pz));
               }
               if (high == 9) {
                  this.set(px, TOP + 9, pz, SLAB);
               }
            }
         }
      }
      // two beds, on the ground that goes first
      for (int side = -1; side <= 1; side += 2) {
         for (int x = 22; x <= 27; x++) {
            for (int z = -42; z <= -31; z++) {
               int wx = side * x;
               if (this.kind(wx, TOP - 1, z) == AIR || this.kind(wx, TOP, z) != AIR && this.kind(wx, TOP, z) != LIGHT) {
                  continue;
               }
               if (x == 22 || x == 27 || z == -42 || z == -31) {
                  this.set(wx, TOP, z, SLAB);
               } else {
                  this.set(wx, TOP - 1, z, GRASS);
                  double p = hash(wx, 21, z);
                  this.set(wx, TOP, z, p < 0.3 ? TULIP : p < 0.55 ? LILY : p < 0.75 ? ALLIUM : AIR);
               }
            }
         }
      }
      // light under the crown
      for (int x = -12; x <= 12; x += 8) {
         for (int z = -46; z <= -16; z += 8) {
            this.put(x, TOP + 5, z, LIGHT);
         }
      }
      for (double[] c : CLOUDS) {
         this.put((int)c[0], (int)(c[1] - c[3] * 0.62) - 3, (int)c[2], LIGHT);
      }
   }

   /** Is there floor a body can stand on here, with this y for its feet? The pieces that are gone are not asked about. */
   boolean floor(int x, int y, int z) {
      return solid(this.kind(x, y - 1, z)) && !solid(this.kind(x, y, z));
   }

   int count() {
      int n = 0;
      for (byte cell : this.cells) {
         n += cell == AIR ? 0 : 1;
      }
      return n;
   }
}
