package com.sololeveling;

import java.util.BitSet;

/**
 * The shape of gate a8, The Sun's Tomb (docs/gates/a8-suns-tomb.md), and where its sun stands: numbers only, so that the game, its
 * art and the drawing tools all reckon with the same temple and the same shadows. Letters for blocks are read in {@code GateA8Place}.
 */
public final class GateA8Ground {
   /** The middle of the court; how far the paving goes; how far out the hands stand; how high the sun is over a hand, and how large. */
   public static final int HZ = -40, COURT = 25, OUT = 40, WRIST = 35, HIGH = 52, SUN = 12;
   /** How high the standing stones of the court are. */
   public static final int STONE = 12;
   static final int X0 = -62, X1 = 62, Z0 = -88, Z1 = 72, Y0 = -5, Y1 = 62, W = X1 - X0 + 1, L = Z1 - Z0 + 1, H = Y1 - Y0 + 1;
   /** The hand that is missing: the south one. It lies beside the way in. */
   public static final int MISSING = 4;
   private static final char NONE = 0;
   private static final char[][] BUILT = new char[2][];
   private static final BitSet[] SOLID = new BitSet[2];
   /** Degrees from north, clockwise, of the six stones of the court. */
   private static final double[][] STONES = {{30, 90, 150, 210, 270, 330}, {38, 82, 145, 215, 278, 322}};

   /** Takes a block, by its letter. */
   public interface Sink {
      void set(int x, int y, int z, char c);
   }

   private GateA8Ground() {
   }

   public static double hash(int x, int y, int z) {
      int h = x * 374761393 + y * 668265263 + z * 1274126177;
      h = (h ^ h >>> 13) * 1274126177;
      return ((h ^ h >>> 16) & 0xFFFFFF) / (double)0x1000000;
   }

   private static double smooth(double x, double z, int seed) {
      int ix = (int)Math.floor(x), iz = (int)Math.floor(z);
      double fx = x - ix, fz = z - iz;
      fx = fx * fx * (3 - 2 * fx);
      fz = fz * fz * (3 - 2 * fz);
      return (hash(ix, seed, iz) * (1 - fx) + hash(ix + 1, seed, iz) * fx) * (1 - fz) + (hash(ix, seed, iz + 1) * (1 - fx) + hash(ix + 1, seed, iz + 1) * fx) * fz;
   }

   // ---------------------------------------------------------------- the sun

   /** Over the circle of hands; straight across the court; round and round low over it; let go, into the west. */
   public static final int ROUND = 0, ACROSS = 1, LOW = 2, SETS = 3;
   /** The low circle of its last third: how wide, how high, and ticks for once round. */
   public static final double LOWR = 15, LOWY = 37, LAP = 1100;

   public static int code(int kind, int from, int to, int ticks) {
      return from | to << 3 | Math.min(ticks, 255) << 6 | kind << 14;
   }

   public static int kind(int code) {
      return code >> 14 & 3;
   }

   public static int from(int code) {
      return code & 7;
   }

   public static int to(int code) {
      return code >> 3 & 7;
   }

   public static int ticks(int code) {
      return Math.max(1, code >> 6 & 255);
   }

   private static double ease(double t) {
      t = Math.clamp(t, 0.0, 1.0);
      return t * t * (3 - 2 * t);
   }

   /** Where the sun is, {@code since} ticks after it was given this code: x, y, z, and its size as a share of the usual. */
   public static double[] sun(int code, double since) {
      double a = Math.toRadians(from(code) * 45), b = Math.toRadians(to(code) * 45), t = ease(since / ticks(code));
      switch (kind(code)) {
         case ACROSS -> {
            double x0 = Math.sin(a) * OUT, z0 = -Math.cos(a) * OUT, x1 = Math.sin(b) * OUT, z1 = -Math.cos(b) * OUT;
            return new double[]{x0 + (x1 - x0) * t, HIGH + 5 * Math.sin(Math.PI * t), HZ + z0 + (z1 - z0) * t, 1};
         }
         case LOW -> {
            double r = OUT + (LOWR - OUT) * t, turn = a + Math.PI * 2 * since / LAP;
            return new double[]{Math.sin(turn) * r, HIGH + (LOWY - HIGH) * t, HZ - Math.cos(turn) * r, 1 - 0.25 * t};
         }
         case SETS -> {
            double r = from(code) * OUT / 7.0, high = r > 30 ? HIGH : LOWY;
            double x = Math.sin(b) * r, z = -Math.cos(b) * r;
            return new double[]{x + (-150 - x) * t, high + 8 * Math.sin(Math.PI * t) - (high + 18) * t * t, HZ + z * (1 - t), 1 - 0.1 * t};
         }
         default -> {
            double turn = Math.PI * 2 * ((to(code) - from(code) + 8) % 8) / 8, now = a + turn * t;
            return new double[]{Math.sin(now) * OUT, HIGH + 7 * Math.sin(Math.PI * t) * (turn == 0 ? 0 : 1), HZ - Math.cos(now) * OUT, 1};
         }
      }
   }

   /** The hand the sun goes to after this one. */
   public static int next(int hand) {
      int to = (hand + 1) % 8;
      return to == MISSING ? MISSING + 1 : to;
   }

   // ---------------------------------------------------------------- the temple

   /** 1 if the way goes through the hall in the east, -1 in the west. */
   public static int side(int arrangement) {
      return arrangement == 0 ? -1 : 1;
   }

   /** Corner (least x and z) of a standing stone of the court, four by four. */
   public static int[] stone(int arrangement, int i) {
      double a = Math.toRadians(STONES[arrangement][i]);
      return new int[]{(int)Math.round(Math.sin(a) * 13.5) - 2, (int)Math.round(HZ - Math.cos(a) * 13.5) - 2};
   }

   public static final int STONES_MANY = 6;

   /** Whether loose sand lies there. */
   static boolean sand(int arrangement, int x, int y, int z) {
      return inside(x, y, z) && built(arrangement)[index(x, y, z)] == 's';
   }

   static int index(int x, int y, int z) {
      return ((y - Y0) * L + z - Z0) * W + x - X0;
   }

   static boolean inside(int x, int y, int z) {
      return x >= X0 && x <= X1 && z >= Z0 && z <= Z1 && y >= Y0 && y <= Y1;
   }

   /** Whether paving lies there: where hunters are meant to go, and where shadows are drawn. */
   public static boolean paved(int x, int z, int arrangement) {
      int ax = Math.abs(x), sx = x * side(arrangement);
      if (Math.hypot(x, z - HZ) < COURT + 0.5) {
         return true;
      }
      return ax <= 6 && z >= 51 && z <= 70 || ax <= 28 && z >= 33 && z <= 51 || sx >= 11 && sx <= 46 && z >= 10 && z <= 30 || sx <= -11 && sx >= -34 && z >= 10 && z <= 30
         || sx >= 20 && sx <= 26 && z >= 31 && z <= 32 || ax >= 11 && ax <= 17 && z >= 8 && z <= 9 || ax <= 22 && z >= -9 && z <= 7 || ax <= 4 && z >= -18 && z <= -10;
   }

   /** Under the roof of the hall, holes and all. */
   public static boolean roofed(int x, int z, int arrangement) {
      int sx = x * side(arrangement);
      return sx >= 11 && sx <= 46 && z >= 10 && z <= 30;
   }

   private static boolean lines(int x, int z) {
      double r = Math.hypot(x, z - HZ);
      if (r < COURT + 0.5) {
         double a = Math.toDegrees(Math.atan2(x, HZ - z)), off = Math.abs(a - Math.round(a / 45) * 45) * Math.PI / 180 * r;
         return Math.abs(r - 7) < 0.55 || Math.abs(r - 19) < 0.55 || Math.abs(r - 24) < 0.6 || r > 7 && r < 19 && off < 0.6;
      }
      if (z <= 7 && z >= -9) {
         double d = Math.hypot(x, z + 1);
         return Math.abs(d - 7) < 0.55 || d < 1.5 || d > 3 && d < 7 && (x == 0 || z == -1 || Math.abs(x) == Math.abs(z + 1)) || Math.abs(x) == 21;
      }
      if (z >= 51) {
         return Math.abs(x) == 5 || z % 6 == 0 && Math.abs(x) < 5;
      }
      return z >= 33 && (Math.abs(x) == 26 || z == 35 || z == 49) || z < 33 && z > 9 && (Math.abs(x) - 3) % 10 == 0 && z % 10 == 0;
   }

   private static double edge(int x, int z) {
      return Math.max(Math.abs(x) / 62.0, z < -8 ? (-8 - z) / 80.0 : (z + 8) / 80.0);
   }

   /** The highest block of the sand there. */
   static int dune(int x, int z) {
      double far = Math.hypot(x / 62.0, (z + 8) / 80.0), n = smooth(x / 17.0, z / 13.0, 3) * 5 + smooth(x / 7.0, z / 6.0, 4) * 1.6;
      double rise = Math.max(0, edge(x, z) - 0.74) * 34 + Math.max(0, far - 0.9) * 9, ridge = Math.abs(((x * 0.6 + z * 0.35 + n * 2) / 21 % 1 + 1) % 1 - 0.5) * 3;
      double near = Math.hypot(x, z - HZ) < 50 ? 0.4 : z > 58 && Math.abs(x) < 24 ? 0.6 : 1;
      return (int)Math.round(-2.2 + (n * 0.55 + ridge) * near + rise);
   }

   private static final class Pen {
      final char[] to = new char[W * L * H];

      void set(int x, int y, int z, char c) {
         if (inside(x, y, z)) {
            this.to[index(x, y, z)] = c;
         }
      }

      char at(int x, int y, int z) {
         return inside(x, y, z) ? this.to[index(x, y, z)] : NONE;
      }

      void fill(int x0, int y0, int z0, int x1, int y1, int z1, char c) {
         for (int y = y0; y <= y1; y++) {
            for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) {
               for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) {
                  this.set(x, y, z, c);
               }
            }
         }
      }
   }

   /** Every letter of one arrangement, by {@link #index}. */
   static synchronized char[] built(int arrangement) {
      if (BUILT[arrangement] == null) {
         Pen pen = new Pen();
         raise(pen, arrangement);
         BitSet solid = new BitSet(pen.to.length);
         for (int i = 0; i < pen.to.length; i++) {
            if (pen.to[i] != NONE && i >= W * L * -Y0) {
               solid.set(i);
            }
         }
         SOLID[arrangement] = solid;
         BUILT[arrangement] = pen.to;
      }
      return BUILT[arrangement];
   }

   /** What stands in the light, by {@link #index}: a copy, for stones fall. */
   static BitSet solid(int arrangement) {
      built(arrangement);
      return (BitSet)SOLID[arrangement].clone();
   }

   public static void temple(int arrangement, Sink out) {
      char[] all = built(arrangement);
      for (int y = Y0; y <= Y1; y++) {
         for (int z = Z0; z <= Z1; z++) {
            for (int x = X0; x <= X1; x++) {
               char c = all[index(x, y, z)];
               if (c != NONE) {
                  out.set(x, y, z, c);
               }
            }
         }
      }
   }

   private static void raise(Pen p, int arrangement) {
      int s = side(arrangement);
      for (int x = X0; x <= X1; x++) {
         for (int z = Z0; z <= Z1; z++) {
            if (Math.hypot(x / 62.5, (z + 8) / 80.5) > 1.12) {
               continue;
            }
            if (paved(x, z, arrangement)) {
               p.set(x, -1, z, lines(x, z) ? 'F' : 'f');
               p.set(x, -2, z, 'b');
               continue;
            }
            int top = dune(x, z), low = top;
            for (int k = 0; k < 4; k++) {
               low = Math.min(low, dune(x + (k == 0 ? 1 : k == 1 ? -1 : 0), z + (k == 2 ? 1 : k == 3 ? -1 : 0)));
            }
            // no sand higher than the foot of a wall right beside it, and none over the way
            double out = Math.max(Math.abs(x) - 46.0, Math.max(z - 61.0, -78.0 - z));
            top = Math.min(top, (int)Math.floor(Math.max(0, out) * 0.55 * (0.7 + 0.6 * smooth(x / 9.0, z / 9.0, 6))));
            if (Math.abs(x) <= 9 && z > 50) {
               top = Math.min(top, -1);
            }
            for (int y = Math.max(Y0, Math.min(low, top) - 1); y <= top; y++) {
               p.set(x, y, z, y >= top - 1 ? 's' : 'b');
            }
         }
      }
      towers(p);
      forecourt(p, s);
      wings(p, s);
      hours(p);
      court(p, arrangement);
      arms(p);
      // under everything that stands there is stone, never air
      for (int x = X0; x <= X1; x++) {
         for (int z = Z0; z <= Z1; z++) {
            if (p.at(x, 0, z) != NONE && p.at(x, 0, z) != 's') {
               for (int y = -1; y >= -2; y--) {
                  if (p.at(x, y, z) == NONE || p.at(x, y, z) == 's') {
                     p.set(x, y, z, 'b');
                  }
               }
            }
         }
      }
   }

   /** One leaning tower from x0 to x1, z0 to z1: every so many blocks it draws in by one. */
   private static void tower(Pen p, int x0, int x1, int z0, int z1, int high, int every, char wall) {
      for (int y = 0; y < high; y++) {
         int in = y / every, a = x0 + in, b = x1 - in, c = z0 + in, d = z1 - in;
         boolean cap = y >= high - 2;
         if (cap) {
            a -= y - high + 2;
            b += y - high + 2;
            c -= y - high + 2;
            d += y - high + 2;
         }
         for (int x = a; x <= b; x++) {
            for (int z = c; z <= d; z++) {
               boolean shell = x <= a + 1 || x >= b - 1 || z <= c + 1 || z >= d - 1 || y == high - 1;
               if (!shell) {
                  continue;
               }
               boolean rim = x == a || x == b || z == c || z == d, corner = (x == a || x == b) && (z == c || z == d);
               char k = y == high - 1 ? 'G' : y == high - 4 || y == high - 3 ? (rim && (x + z + y & 1) == 0 ? 't' : 'T') : y < 2 ? 'B' : corner ? 'c' : wall;
               p.set(x, y, z, k);
            }
         }
      }
   }

   private static void towers(Pen p) {
      for (int k = -1; k <= 1; k += 2) {
         int x0 = k < 0 ? -28 : 7, x1 = k < 0 ? -7 : 28;
         tower(p, x0, x1, 52, 61, 27, 9, 'w');
         // four tall niches on the south face, blue inside, and a band of signs
         for (int i = 0; i < 4; i++) {
            int x = k * (11 + i * 4);
            for (int y = 3; y < 20; y++) {
               int z = 61 - y / 9;
               p.set(x, y, z, y % 5 == 0 ? 'G' : 'T');
               p.set(x + k, y, z, 'n');
            }
         }
         for (int x = Math.min(x0, x1) + 2; x <= Math.max(x0, x1) - 2; x++) {
            p.set(x, 21, 59, (x & 1) == 0 ? 'c' : 'n');
         }
         // the walls of the way between them
         for (int z = 54; z < 60; z++) {
            for (int y = 2; y < 9; y++) {
               p.set(k * 7, y, z, y == 2 || y == 8 ? 'G' : (z & 1) == 0 ? 'T' : 't');
            }
         }
      }
   }

   private static void wall(Pen p, int x0, int z0, int x1, int z1, int high) {
      for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) {
         for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) {
            for (int y = 0; y < high; y++) {
               int along = Math.abs(x1 - x0) > Math.abs(z1 - z0) ? x : z;
               p.set(x, y, z, y == high - 1 ? 'c' : y == 0 ? 'B' : y == high - 2 ? 'T' : Math.floorMod(along, 6) == 0 ? 'c' : 'w');
            }
         }
      }
   }

   /** A stone that throws shade: wide, deep and high, its corner given. */
   private static void slab(Pen p, int x, int z, int wide, int deep, int high) {
      for (int y = 0; y < high; y++) {
         for (int i = 0; i < wide; i++) {
            for (int k = 0; k < deep; k++) {
               boolean corner = (i == 0 || i == wide - 1) && (k == 0 || k == deep - 1);
               p.set(x + i, y, z + k, y == high - 1 ? 'G' : y == high - 2 || y == 1 ? 'T' : y == 0 ? 'B' : corner ? 'c' : 'w');
            }
         }
      }
   }

   private static void forecourt(Pen p, int s) {
      wall(p, -30, 33, -29, 51, 5);
      wall(p, 29, 33, 30, 51, 5);
      wall(p, -30, 31, 30, 32, 5);
      wall(p, -30, 50, -29, 53, 7);
      wall(p, 29, 50, 30, 53, 7);
      // the way on: seven wide
      p.fill(s * 20, 0, 31, s * 26, 9, 32, NONE);
      for (int k = -1; k <= 1; k += 2) {
         slab(p, k * 11 - 1, 40, 3, 3, 11);
         slab(p, k * 21 - 1, 44, 3, 3, 11);
         slab(p, k * 2 + (k < 0 ? -2 : 0), 43, 3, 2, 3);
      }
      slab(p, s * 14 - 1, 35, 3, 2, 8);
   }

   private static void wings(Pen p, int s) {
      // the bier the sun was brought on
      p.fill(-10, 0, 8, 10, 3, 32, 'w');
      p.fill(-10, 3, 8, 10, 3, 32, 'c');
      p.fill(-9, 3, 9, 9, 3, 31, 'P');
      p.fill(-10, 0, 8, 10, 0, 32, 'B');
      for (int x = -8; x <= 8; x += 2) {
         p.set(x, 1, 32, 'T');
         p.set(x, 2, 32, 't');
         p.set(x, 1, 8, 'T');
         p.set(x, 2, 8, 't');
      }
      // the hall on the way
      int high = 10;
      wall(p, s * 10, 8, s * 10, 32, high);
      wall(p, s * 47, 8, s * 48, 32, high);
      wall(p, s * 10, 31, s * 48, 32, high);
      wall(p, s * 10, 8, s * 48, 9, high);
      p.fill(s * 20, 0, 31, s * 26, 7, 32, NONE);
      p.fill(s * 11, 0, 8, s * 17, 7, 9, NONE);
      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 2; j++) {
            int cx = s * (18 + i * 10), cz = 16 + j * 8;
            for (int y = 0; y < high; y++) {
               int r = y >= high - 2 ? 2 : 1;
               for (int x = -r; x <= r; x++) {
                  for (int z = -r; z <= r; z++) {
                     if (r == 2 && Math.abs(x) == 2 && Math.abs(z) == 2) {
                        continue;
                     }
                     p.set(cx + x, y, cz + z, y == high - 1 || y == 0 ? 'B' : y == high - 2 ? 'T' : y % 3 == 0 ? 't' : 'C');
                  }
               }
            }
         }
      }
      for (int x = 10; x <= 48; x++) {
         for (int z = 8; z <= 32; z++) {
            int i = Math.floorDiv(x - 11, 10), j = Math.floorDiv(z - 10, 8);
            boolean hole = x >= 11 && x <= 45 && z >= 10 && z <= 30 && Math.floorMod(x - 11, 10) <= 4 && Math.floorMod(z - 10, 8) <= 4 && (i + j & 1) == 0;
            if (!hole) {
               p.set(s * x, high, z, x == 10 || x == 48 || z == 8 || z == 32 ? 'c' : (x + z & 3) == 0 ? 'r' : 'P');
            }
         }
      }
      // the other wing: shades, folded and never needed again
      wall(p, -s * 10, 8, -s * 36, 9, 5);
      wall(p, -s * 35, 8, -s * 36, 32, 5);
      p.fill(-s * 11, 0, 8, -s * 17, 6, 9, NONE);
      slab(p, -s * 25 - 1, 22, 3, 3, 10);
      slab(p, -s * 17 - 1, 19, 3, 2, 7);
   }

   private static void hours(Pen p) {
      wall(p, -24, -10, -23, 9, 5);
      wall(p, 23, -10, 24, 9, 5);
      wall(p, -24, -11, 24, -10, 5);
      p.fill(-4, 0, -11, 4, 9, -10, NONE);
      for (int k = -1; k <= 1; k += 2) {
         slab(p, k * 13 - 2, -1, 5, 2, 10);
      }
   }

   private static void court(Pen p, int arrangement) {
      for (int x = -30; x <= 30; x++) {
         for (int z = HZ - 30; z <= HZ + 30; z++) {
            double r = Math.hypot(x, z - HZ);
            if (r >= COURT + 0.5 && r < COURT + 2.7 && z < -11) {
               int a = (int)Math.round(Math.toDegrees(Math.atan2(x, HZ - z)));
               for (int y = 0; y < 5; y++) {
                  p.set(x, y, z, y == 4 ? 'c' : y == 0 ? 'B' : y == 3 ? 'T' : Math.floorMod(a, 15) < 2 ? 'c' : 'w');
               }
            }
         }
      }
      tower(p, 5, 13, -17, -10, 16, 8, 'w');
      tower(p, -13, -5, -17, -10, 16, 8, 'w');
      p.fill(-4, 0, -18, 4, 20, -9, NONE);
      for (int i = 0; i < STONES_MANY; i++) {
         int[] at = stone(arrangement, i);
         slab(p, at[0], at[1], 4, 4, STONE);
      }
   }

   private static void arms(Pen p) {
      for (int k = 0; k < 8; k++) {
         if (k == MISSING) {
            continue;
         }
         double a = Math.toRadians(k * 45), cx = Math.sin(a) * OUT, cz = HZ - Math.cos(a) * OUT;
         for (int y = -2; y < WRIST; y++) {
            double t = Math.max(0, y) / (double)WRIST, r = 6.4 - 2.1 * t + 0.9 * Math.sin(Math.PI * Math.min(1, t * 1.5));
            boolean band = y >= 25 && y <= 29;
            r += band ? 0.7 : 0;
            for (int x = (int)(cx - 9); x <= cx + 9; x++) {
               for (int z = (int)(cz - 9); z <= cz + 9; z++) {
                  double d = Math.hypot(x - cx, z - cz);
                  if (d < r && (d > r - 2.3 || y >= WRIST - 1)) {
                     p.set(x, y, z, band ? y == 25 || y == 29 ? 'G' : Math.floorMod(x + z, 3) == 0 ? 'G' : 'T' : hash(x, y / 2, z) < 0.3 ? 'A' : 'a');
                  }
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- shade

   private static final int TALLEST = WRIST + 1;

   /** Whether something of stone stands between this place and the sun. */
   static boolean shaded(BitSet solid, double x, double y, double z, double[] sun) {
      double dx = sun[0] - x, dy = sun[1] - y, dz = sun[2] - z, l = Math.sqrt(dx * dx + dy * dy + dz * dz), step = 0.7;
      dx *= step / l;
      dy *= step / l;
      dz *= step / l;
      for (int i = 0; i < 260 && y < TALLEST; i++) {
         x += dx;
         y += dy;
         z += dz;
         int bx = (int)Math.floor(x + 0.5), by = (int)Math.floor(y), bz = (int)Math.floor(z + 0.5);
         if (by >= 0 && inside(bx, by, bz) && solid.get(index(bx, by, bz))) {
            return true;
         }
      }
      return false;
   }

   /** Whether something round, this large, hangs between this place and the sun. */
   static boolean behind(double x, double y, double z, double[] sun, double ox, double oy, double oz, double r) {
      double dx = sun[0] - x, dy = sun[1] - y, dz = sun[2] - z, l = Math.sqrt(dx * dx + dy * dy + dz * dz), px = ox - x, py = oy - y, pz = oz - z;
      double along = (px * dx + py * dy + pz * dz) / l;
      return along > 0 && along < l && px * px + py * py + pz * pz - along * along < r * r;
   }

   /** The same for the drawing tools: the paving of one arrangement under a sun that stands somewhere. */
   public static boolean shadedFor(int arrangement, int x, int z, double[] sun) {
      built(arrangement);
      return shaded(SOLID[arrangement], x, 0.1, z, sun);
   }
}
