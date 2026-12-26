package com.sololeveling;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;

/** The Crown Foundry block by block, and the ways through it that its creatures walk by. */
final class Floor16Room {
   /** The bridges: x, z. They lie across whatever piece of river is nearest. */
   static final double[][] BRIDGES = {{-39, -34}, {38, 9}, {-16, 0}, {11.3, -11.3}};
   /** Iron fire baskets on the piers: x, z, and the way out of the wall. */
   static final double[][] FIRES = {{-60, -26, 1, 0}, {-60, 0, 1, 0}, {-60, 26, 1, 0}, {60, -26, -1, 0}, {60, 0, -1, 0}, {60, 26, -1, 0}, {-13, -60, 0, 1}, {13, -60, 0, 1}, {26, -60, 0, 1}, {39, -60, 0, 1},
      {-39, 60, 0, -1}, {-26, 60, 0, -1}, {26, 60, 0, -1}, {39, 60, 0, -1}};
   /** The mould beds' corners. */
   static final int[][] BEDS = {{-50, 29}, {-39, 29}, {-28, 29}, {-50, 42}, {-39, 42}, {-28, 42}};
   static final int TAP = 26;
   private static final double[][][] TRACKS = {{{0, 37}, {-9, 34}, {-17, 22}, {-33, 2}, {-41, -16}, {-43, -30}, {-35, -38}, {-22, -33}, {0, -26}, {15, -28}, {21, -27}}, {{26, -12}, {38, 2}, {38, 17}, {16, 33}, {4, 37}},
      {{-17, 22}, {-24, 5}, {-16, 0}, {-11, 0}, {-7, -7}, {7, -8}, {11, -11}, {15, -16}, {20, -24}}};

   private Floor16Room() {
   }

   /** Within the walls' outer face, drawn in by {@code in}. */
   static boolean inside(int x, int z, double in) {
      return Math.max(Math.abs(x), Math.abs(z)) <= 64 - in && Math.abs(x) + Math.abs(z) <= 116 - in * 1.414;
   }

   static double middle(double x, double z) {
      return Math.max(Math.max(Math.abs(x), Math.abs(z)), (Math.abs(x) + Math.abs(z)) * 64.0 / 116.0);
   }

   /** The vault's height over a place. */
   static int vault(double x, double z) {
      double m = middle(x, z);
      double h = m > 62 ? 30 : m > 40 ? 30 + (62 - m) / 22 * 12 : m > 26 ? 42 + (40 - m) / 14 * 5 : 47 + (26 - Math.max(m, 12)) / 14 * 5;
      return (int)Math.round(h);
   }

   static boolean bridge(double x, double z) {
      for (double[] b : BRIDGES) {
         Floor16Gold.Piece p = Floor16Gold.nearest(b[0], b[1]);
         double along = (x - b[0]) * p.dx() + (z - b[1]) * p.dz(), over = (x - b[0]) * p.dz() - (z - b[1]) * p.dx();
         if (Math.abs(along) <= 3.1 && Math.abs(over) <= 5.2) {
            return true;
         }
      }
      return false;
   }

   private static void lay(FloorCanvas c, int x, int y, int z, Object what) {
      if (what instanceof Sculpt.Mat m) {
         c.set(x, y, z, m);
      } else {
         c.set(x, y, z, (Block)what);
      }
   }

   private static BlockState lamp(int level) {
      return Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level);
   }

   private static void light(FloorCanvas c, double x, int y, double z, int level) {
      int bx = (int)Math.round(x), bz = (int)Math.round(z);
      if (c.empty(bx, y, bz)) {
         c.set(bx, y, bz, lamp(level));
      }
   }

   static void build(FloorCanvas c) {
      ground(c);
      walls(c);
      island(c);
      machines(c);
      for (int n = 0; n < Floor16Heap.HEAPS.length; n++) {
         heap(c, n);
      }
      beds(c);
      measuringRoom(c);
      lights(c);
      Ways.look(c);
   }

   private static void ground(FloorCanvas c) {
      for (int x = -64; x <= 64; x++) {
         for (int z = -64; z <= 64; z++) {
            if (!inside(x, z, 0)) {
               continue;
            }
            boolean bridge = bridge(x, z);
            if (Floor16Gold.river(x, z, Floor16Gold.HALF)) {
               c.set(x, -2, z, bridge ? Blocks.WAXED_OXIDIZED_CUT_COPPER : Blocks.CUT_RED_SANDSTONE);
               c.set(x, -1, z, bridge ? Blocks.POLISHED_BLACKSTONE : Blocks.CUT_RED_SANDSTONE_SLAB);
               continue;
            }
            c.set(x, -2, z, Blocks.RED_SANDSTONE);
            if (bridge) {
               c.set(x, -1, z, Blocks.POLISHED_BLACKSTONE);
            } else if (Floor16Gold.river(x, z, Floor16Gold.HALF + 1.15)) {
               c.set(x, -1, z, Sculpt.BLACK);
            } else {
               double q = Sculpt.blob(x, z, 11), p = Sculpt.hash(x, 2, z);
               boolean track = false;
               for (double[][] way : TRACKS) {
                  for (int i = 0; i + 1 < way.length && !track; i++) {
                     track = Floor16Gold.away(way[i], way[i + 1], x, z) <= 1.55;
                  }
               }
               c.set(x, -1, z, track ? p < .12 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : Blocks.POLISHED_BLACKSTONE : q < .38 ? Blocks.TERRACOTTA : q < .6 ? p < .2 ? Blocks.TERRACOTTA : Blocks.RED_SANDSTONE
                  : p < .25 ? Blocks.CUT_RED_SANDSTONE : Blocks.SMOOTH_RED_SANDSTONE);
            }
         }
      }
   }

   private static int along(int x, int z) {
      return Math.abs(z) >= 61 ? x : Math.abs(x) >= 61 ? z : (int)Math.round((Math.abs(x) - Math.abs(z)) / 1.414);
   }

   private static void walls(FloorCanvas c) {
      for (int x = -64; x <= 64; x++) {
         for (int z = -64; z <= 64; z++) {
            if (!inside(x, z, 0)) {
               continue;
            }
            int h = vault(x, z), high = h;
            for (int i = 0; i < 4; i++) {
               int nx = x + (i == 0 ? 1 : i == 1 ? -1 : 0), nz = z + (i == 2 ? 1 : i == 3 ? -1 : 0);
               high = Math.max(high, inside(nx, nz, 0) ? vault(nx, nz) : h);
            }
            double m = middle(x, z);
            int a = along(x, z), step = Math.floorMod(a + 1, 13);
            boolean wall = !inside(x, z, 2), pier = step < 3 && !inside(x, z, 4);
            boolean gate = x > 60 && Math.abs(z - 13) <= 4;
            if (wall || pier && !gate) {
               for (int y = 0; y <= h; y++) {
                  lay(c, x, y, z, !pier ? course(a, y, z) : y % 9 == 8 ? Blocks.CHISELED_POLISHED_BLACKSTONE : Sculpt.BLACK);
               }
               // tall niches between the piers
               boolean inner = wall && inside(x, z, 1);
               int n = Math.min(step - 5, 11 - step);
               if (inner && n >= 0 && Math.abs(x) < 64 && Math.abs(z) < 64 && !gate) {
                  c.clear(x, 4, z, x, 15 + Math.min(2, n), z);
               } else if (wall && !inner && n >= 0) {
                  c.fill(x, 4, z, x, 17, z, Blocks.POLISHED_BLACKSTONE);
               }
            }
            // where the outflow leaves
            if (gate && Math.abs(z - 13) <= 3) {
               c.clear(x, 0, z, x, 2, z);
               if (x == 64) {
                  c.fill(x, -1, z, x, 2, z, Blocks.BLACK_CONCRETE);
               }
            }
            if (m < 12) {
               c.set(x, 57, z, Blocks.BLACK_CONCRETE);
            } else {
               int top = m < 13.2 ? 57 : high;
               for (int y = h; y <= top; y++) {
                  lay(c, x, y, z, m < 13.2 ? Sculpt.BLACK : (int)m % 9 == 4 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : Blocks.POLISHED_BLACKSTONE);
               }
               // ribs from every pier to the hood, mitred where two walls' ribs meet
               int side = Math.abs(z) >= Math.abs(x) ? x : z;
               if (!wall && Math.floorMod(side + 1, 13) < 3 && m < 61) {
                  c.fill(x, h - (Math.floorMod(side, 13) == 0 ? 2 : 1), z, x, h - 1, z, Sculpt.BLACK);
               }
            }
         }
      }
   }

   private static Block course(int a, int y, int z) {
      if (y < 4) {
         return Sculpt.hash(a, y, z) < .1 ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.DEEPSLATE_BRICKS;
      }
      if (y == 4 || y == 18) {
         return Blocks.CUT_RED_SANDSTONE;
      }
      double p = Sculpt.hash(a, y, 3) * .5 + Sculpt.hash(Math.floorDiv(a, 5), y / 4, 6) * .8;
      return p < .42 ? Blocks.TERRACOTTA : p < .85 ? Blocks.RED_SANDSTONE : Blocks.CUT_RED_SANDSTONE;
   }

   private static void island(FloorCanvas c) {
      for (int x = -12; x <= 12; x++) {
         for (int z = -12; z <= 12; z++) {
            double d = Math.hypot(x, z);
            if (d < 11.8 && !bridge(x, z)) {
               c.set(x, -1, z, Math.abs(d - 5) < .55 ? Blocks.POLISHED_BLACKSTONE : Math.abs(d - 8.5) < .5 || d > 10.8 ? Blocks.DEEPSLATE_TILES : Blocks.POLISHED_DEEPSLATE);
            }
         }
      }
      for (int x = -2; x <= 2; x++) {
         for (int z = -2; z <= 2; z++) {
            boolean corner = Math.abs(x) == 2 && Math.abs(z) == 2;
            c.set(x, 0, z, corner ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.POLISHED_BASALT);
            c.set(x, 1, z, corner ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.SMOOTH_BASALT);
         }
      }
      // under the crane's post, the king's head and the chute's rim: drawn, not walked through
      c.fill(8, 0, 4, 8, 4, 5, Sculpt.WALL);
      c.fill(0, 0, 9, 0, 4, 9, Sculpt.WALL);
      c.fill(7, 0, -6, 9, 1, -4, Sculpt.WALL);
   }

   private static void machines(FloorCanvas c) {
      // the hammer's legs: two leaning piles of stone with the axle between them
      for (int s = -1; s <= 1; s += 2) {
         for (int y = 0; y <= 19; y++) {
            int wide = y < 5 ? 3 : y < 13 ? 2 : 1;
            for (int z = -36 - wide; z <= -36 + wide; z++) {
               for (int x = 6; x <= (y < 9 ? 8 : 7); x++) {
                  boolean edge = Math.abs(z + 36) == wide;
                  lay(c, s * x, y, z, y == 19 || edge && y % 6 == 3 ? Blocks.CHISELED_POLISHED_BLACKSTONE : Sculpt.BLACK);
               }
            }
         }
         // and the cheeks the wheel turns in
         for (int y = 0; y <= 16; y++) {
            int wide = y < 4 ? 4 : y < 9 ? 3 : y < 14 ? 2 : 1;
            c.fill(s * 5, y, -53 - wide, s * 6, y, -53 + wide, y % 5 == 4 ? Sculpt.OLDBRASS : Sculpt.BLACK);
         }
      }
      // the tower, bound with hoops
      for (int x = -54; x <= -38; x++) {
         for (int z = -62; z <= -53; z++) {
            double d = Math.hypot(x + 46, z + 61);
            if (d > 6.7 || !inside(x, z, 2)) {
               continue;
            }
            for (int y = 0; y < vault(x, z); y++) {
               if (d > 4.6) {
                  boolean hoop = y % 7 == 5;
                  if (!hoop && d > 6.1) {
                     continue;
                  }
                  c.set(x, y, z, hoop ? Blocks.WAXED_EXPOSED_CUT_COPPER : Sculpt.hash(x, y / 2, z) < .3 ? Blocks.BROWN_TERRACOTTA : Blocks.TERRACOTTA);
               }
            }
         }
      }
   }

   /** Only what is under the crowns: a dark core nobody sees, and an unseen fence round its foot. */
   private static void heap(FloorCanvas c, int n) {
      double[] h = Floor16Heap.HEAPS[n];
      int r = (int)h[2] + 1, cx = (int)h[0], cz = (int)h[1];
      for (int x = cx - r; x <= cx + r; x++) {
         for (int z = cz - r; z <= cz + r; z++) {
            if (Floor16Heap.foot(x, z) != n || !inside(x, z, 2)) {
               continue;
            }
            int top = Floor16Heap.core(n, x, z), low = top;
            boolean edge = Math.hypot(x - h[0], z - h[1]) > h[2] - 2.6;
            for (int i = 0; i < 4; i++) {
               int nx = x + (i == 0 ? 1 : i == 1 ? -1 : 0), nz = z + (i == 2 ? 1 : i == 3 ? -1 : 0);
               edge |= Floor16Heap.foot(nx, nz) != n;
               low = Math.min(low, Floor16Heap.core(n, nx, nz));
            }
            for (int y = Math.max(0, Math.min(low, top - 1)); y < top; y++) {
               c.set(x, y, z, Sculpt.hash(x, y, z) < .5 ? Blocks.BROWN_TERRACOTTA : Blocks.BLACK_TERRACOTTA);
            }
            // nobody climbs it
            for (int y = top; edge && y < 9; y++) {
               if (c.empty(x, y, z)) {
                  c.set(x, y, z, Sculpt.WALL);
               }
            }
         }
      }
      // light over its slopes
      for (int i = 0; i < 8; i++) {
         double a = Math.PI / 4 * i, d = h[2] * (i % 2 == 0 ? .8 : .4), x = h[0] + Math.cos(a) * d, z = h[1] + Math.sin(a) * d;
         if (inside((int)Math.round(x), (int)Math.round(z), 4)) {
            light(c, x, (int)Math.ceil(Floor16Heap.mound(n, x, z)) + 2, z, 13);
         }
      }
   }

   private static void beds(FloorCanvas c) {
      for (int[] b : BEDS) {
         for (int x = 0; x <= 8; x++) {
            for (int z = 0; z <= 8; z++) {
               boolean kerb = x == 0 || z == 0 || x == 8 || z == 8;
               c.set(b[0] + x, -1, b[1] + z, kerb ? Blocks.CUT_RED_SANDSTONE : Blocks.RED_SAND);
               if (kerb) {
                  c.set(b[0] + x, 0, b[1] + z, Blocks.CUT_RED_SANDSTONE_SLAB);
               }
            }
         }
      }
      // behind the two who stand in open moulds
      for (int x : new int[] {-17, -13}) {
         c.fill(x - 1, 0, 27, x + 1, 2, 27, Sculpt.WALL);
      }
   }

   private static void measuringRoom(FloorCanvas c) {
      for (int x = -18; x <= 18; x++) {
         for (int z = 46; z <= 62; z++) {
            boolean edge = Math.abs(x) == 18 || z == 62;
            c.set(x, 3, z, Math.abs(x) <= 2 ? Sculpt.RED : edge || z == 46 ? Sculpt.BLACK : Sculpt.OAK);
            if (edge || z == 46) {
               c.fill(x, 0, z, x, 2, z, Sculpt.BLACK);
            }
            if (edge) {
               boolean post = Math.floorMod(z == 62 ? x : z - 46, 4) == (z == 62 ? 2 : 0);
               for (int y = 4; y <= 12; y++) {
                  lay(c, x, y, z, y == 4 ? Sculpt.BLACK : post || y == 9 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_PLANKS);
               }
            }
            if (Math.abs(x) > 1 || Math.abs(z - 57) > 1) {
               c.set(x, 13, z, z == 46 ? Sculpt.OLDBRASS : Sculpt.OAK);
               if (Math.floorMod(x, 6) == 0 && !edge) {
                  c.set(x, 12, z, Blocks.STRIPPED_DARK_OAK_LOG);
               }
            }
         }
      }
      // shelves for ten heads: the last two places stand in the hall's light
      for (int s = -1; s <= 1; s += 2) {
         for (int z = 48; z <= 61; z++) {
            c.set(s * 17, 4, z, Blocks.DARK_OAK_PLANKS);
            c.set(s * 17, 5, z, Blocks.STRIPPED_DARK_OAK_LOG);
         }
         c.set(s * 11, 4, 48, Sculpt.BLACK);
         c.set(s * 11, 5, 48, Blocks.STRIPPED_DARK_OAK_LOG);
         for (int z : new int[] {50, 54, 58}) {
            c.set(s * 17, 6, z, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 3).setValue(CandleBlock.LIT, true));
         }
         for (int z = 48; z <= 60; z += 6) {
            light(c, s * 9, 8, z, 12);
         }
      }
      // the steps, half a block at a time
      for (int z = 38; z <= 45; z++) {
         int half = z - 38;
         for (int x = -7; x <= 7; x++) {
            boolean red = Math.abs(x) <= 2, side = Math.abs(x) == 7;
            int full = half / 2;
            for (int y = side ? 0 : Math.max(0, full - 1); y < full; y++) {
               c.set(x, y, z, side ? Sculpt.BLACK : red ? Sculpt.RED : Sculpt.PALE);
            }
            if (half % 2 == 1) {
               c.set(x, full, z, red ? Blocks.RED_NETHER_BRICK_SLAB : side ? Blocks.POLISHED_BLACKSTONE_BRICK_SLAB : Blocks.POLISHED_TUFF_SLAB);
            }
            if (z == 38 && red) {
               c.set(x, -1, z, Sculpt.RED);
            }
         }
      }
   }

   private static void lights(FloorCanvas c) {
      int n = 0;
      for (Floor16Gold.Piece p : Floor16Gold.PIECES) {
         if (p.far() == Floor16Gold.RING ? n++ % 2 == 0 : true) {
            light(c, p.x(), 1, p.z(), 12);
         }
      }
      for (int y = 1; y <= TAP; y += 4) {
         light(c, -45, y, -51, 15);
      }
      for (double[] f : FIRES) {
         light(c, f[0] + f[2] * 2, 8, f[1] + f[3] * 2, 14);
      }
      light(c, 0, 6, 8, 15);
      light(c, 0, 4, 0, 13);
      for (int x = -56; x <= 56; x += 7) {
         for (int z = -56; z <= 56; z += 7) {
            if (inside(x, z, 5) && !(Math.abs(x) <= 18 && z >= 46)) {
               light(c, x, 4, z, 9);
            }
         }
      }
      // the machines and the vault are seen, not guessed
      for (double[] at : new double[][] {{4, 14, -20}, {-4, 24, -30}, {5, 30, -8}, {-5, 40, -4}, {0, 26, -53}, {-9, 9, -53}, {9, 9, -53}, {0, 48, 0}, {24, 26, -34}, {44, 21, -31}, {30, 14, -20}, {34, 34, 20}, {-34, 34, 20}, {-34, 34, -16},
         {34, 36, -20}, {0, 34, 34}, {0, 34, -44}, {48, 14, 40}, {-52, 12, 8}}) {
         light(c, at[0], (int)at[1], at[2], 11);
      }
   }

   /**
    * The floor as squares, for creatures: where one can walk, and how far each square is from a hunter, with the gold or
    * round it by the bridges. The game's own path finding gives up over long ways; this never does.
    */
   static final class Ways {
      private static final int R = 64, N = 2 * R + 1;
      private static final int[] SX = {1, -1, 0, 0, 1, 1, -1, -1}, SZ = {0, 0, 1, -1, 1, -1, 1, -1};
      private static volatile byte[] ground;
      private static final byte SHUT = 100;

      private static int cell(int x, int z) {
         return (x + R) * N + z + R;
      }

      /** Reads the floor just drawn. */
      static void look(FloorCanvas c) {
         byte[] g = new byte[N * N];
         for (int x = -R; x <= R; x++) {
            for (int z = -R; z <= R; z++) {
               int y = 6;
               while (y > -3 && !solid(c, x, y, z)) {
                  y--;
               }
               g[cell(x, z)] = y > 3 || y < -2 ? SHUT : (byte)(y + 1);
            }
         }
         ground = g;
      }

      private static boolean solid(FloorCanvas c, int x, int y, int z) {
         if (c.empty(x, y, z)) {
            return false;
         }
         BlockState state = c.exact(x, y, z);
         return state == null ? c.blocks.get(Sculpt.key(x, y, z)) != Sculpt.UNSEEN : !state.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty();
      }

      /** Free, and free all round: nobody wide sticks there. */
      private static boolean wide(byte[] g, int x, int z) {
         if (Math.abs(x) >= R || Math.abs(z) >= R || g[cell(x, z)] == SHUT) {
            return false;
         }
         for (int i = 0; i < 8; i++) {
            byte b = g[cell(x + SX[i], z + SZ[i])];
            if (b == SHUT || b - g[cell(x, z)] > 1) {
               return false;
            }
         }
         return true;
      }

      /** Free all round and on the hall's own ground, y 0; the rivers' beds count. True while the floor has not been read. */
      static boolean free(double x, double z) {
         byte[] g = ground;
         int cx = (int)Math.round(x), cz = (int)Math.round(z);
         return g == null || wide(g, cx, cz) && g[cell(cx, cz)] == 0;
      }

      private static boolean gold(int x, int z) {
         return Floor16Gold.river(x, z, Floor16Gold.HALF + 1.0) && !bridge(x, z);
      }

      /** How far every square is from a place, in tenths of a block. {@code round}: gold is not walked on. */
      static int[] from(double tx, double tz, boolean round) {
         byte[] g = ground;
         int[] far = new int[N * N];
         java.util.Arrays.fill(far, Integer.MAX_VALUE);
         if (g == null) {
            return far;
         }
         Map<Integer, Boolean> free = new HashMap<>();
         java.util.ArrayDeque<Integer> next = new java.util.ArrayDeque<>();
         int cx = (int)Math.round(tx), cz = (int)Math.round(tz);
         for (int reach = 0; reach <= 9 && next.isEmpty(); reach++) {
            for (int x = cx - reach; x <= cx + reach; x++) {
               for (int z = cz - reach; z <= cz + reach; z++) {
                  if (Math.max(Math.abs(x - cx), Math.abs(z - cz)) == reach && Math.abs(x) < R && Math.abs(z) < R && wide(g, x, z) && !(round && gold(x, z))) {
                     far[cell(x, z)] = reach * 10;
                     next.add(cell(x, z));
                  }
               }
            }
         }
         while (!next.isEmpty()) {
            int at = next.poll(), x = at / N - R, z = at % N - R;
            for (int i = 0; i < 8; i++) {
               int nx = x + SX[i], nz = z + SZ[i];
               if (Math.abs(nx) >= R || Math.abs(nz) >= R) {
                  continue;
               }
               int to = cell(nx, nz), d = far[at] + (i < 4 ? 10 : 14);
               if (d < far[to] && Math.abs(g[to] - g[at]) <= 1 && free.computeIfAbsent(to, k -> wide(g, nx, nz) && !(round && gold(nx, nz)))) {
                  far[to] = d;
                  next.add(to);
               }
            }
         }
         return far;
      }

      /** Where to walk next from here, some blocks on, or null if there is no way. */
      static double[] step(int[] far, double px, double pz, int blocks) {
         int cx = (int)Math.round(px), cz = (int)Math.round(pz), best = -1;
         for (int reach = 0; reach <= 5 && best < 0; reach++) {
            for (int x = Math.max(-R, cx - reach); x <= Math.min(R, cx + reach); x++) {
               for (int z = Math.max(-R, cz - reach); z <= Math.min(R, cz + reach); z++) {
                  int at = cell(x, z);
                  if (far[at] != Integer.MAX_VALUE && (best < 0 || far[at] < far[best])) {
                     best = at;
                  }
               }
            }
         }
         if (best < 0) {
            return null;
         }
         for (int i = 0; i < blocks; i++) {
            int x = best / N - R, z = best % N - R, on = best;
            for (int k = 0; k < 8; k++) {
               int nx = x + SX[k], nz = z + SZ[k];
               if (Math.abs(nx) <= R && Math.abs(nz) <= R && far[cell(nx, nz)] < far[on]) {
                  on = cell(nx, nz);
               }
            }
            if (on == best) {
               break;
            }
            best = on;
         }
         byte[] g = ground;
         return new double[] {best / N - R, g[best], best % N - R};
      }
   }
}
