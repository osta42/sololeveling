package com.huntercampaign.places;

import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The hole itself: five benches of cut slate, each an eight-sided shape of its own, so that the benches are broad in one place and
 * run out into a sheer wall in another (the north-west, 21 blocks straight into the water). The cart road winds down it once.
 */
final class TollPitShape extends TollPitKit {
   /** How high each bench stands over the floor; the rim is about 35. */
   static final int[] LEVEL = {0, 7, 14, 21, 28};
   /** West, east, north and south side, then what is cut from the corners: NE, SE, SW, NW. */
   private static final int[][] SHAPE = {
      {-24, 20, -24, 17, 13, 10, 10, 12}, {-28, 27, -25, 30, 14, 8, 14, 14}, {-30, 36, -33, 36, 18, 16, 16, 22}, {-38, 42, -40, 41, 20, 18, 20, 20}, {-45, 47, -46, 48, 22, 20, 22, 20}};
   static final int SEA = -7;
   static final BlockState GRAVEL = Blocks.GRAVEL.defaultBlockState(), TUFF = Blocks.TUFF.defaultBlockState(), ANDESITE = Blocks.ANDESITE.defaultBlockState(), STONE = Blocks.STONE.defaultBlockState(), BLACK = Blocks.BLACKSTONE.defaultBlockState(), BASALT = Blocks.SMOOTH_BASALT.defaultBlockState();
   /** The cart road from the land to the floor, and where the smaller stairs begin and end: kept free of rubble. */
   static final double[][] ROAD = {{26, 77}, {10, 74}, {0, 66}, {-4, 58}, {-4, 50}, {-9, 47}, {-24, 47}, {-28, 42}, {-41, 22}, {-37, 10}, {-37, -8}, {-34, -14}, {-24, -26}, {-13, -33}, {-10, -32}, {6, -32}, {14, -29}, {20, -25}, {29, -15}, {29, -9}, {26, -7}, {26, 10}, {24, 14}, {17, 23}, {2, 24}, {-14, 22}, {-20, 18}, {-26, 12}, {-26, -5}, {-20, -4}, {0, -4}};
   private static final double[][] PATHS = {{-9, 43, 20, 43}, {20, 43, 42, 22}, {42, 22, 44, -6}, {42, -6, 42, 2}, {40, 4, 36, 20}, {36, 20, 22, 35}, {22, 35, 14, 36}, {12, 36, 3, 35}, {3, 35, 9, 32}, {9, 30, 18, 30}, {-41, 12, -42, -10}, {-42, -10, -30, -32}, {-30, -32, 0, -43}, {0, -43, 24, -42}, {24, -42, 43, -20}, {43, -20, 42, -6}};

   final int[][] land = new int[W][W], top = new int[W][W];
   final boolean[][] half = new boolean[W][W], wet = new boolean[W][W], keep = new boolean[W][W];
   /** Blocks beyond the edge of the topmost bench; below 0 inside. */
   final double[][] beyond = new double[W][W];

   TollPitShape(int ox, int oz, int floor, int[] ground) {
      super(ox, oz, floor);
      for (int u = -R; u <= R; u++) {
         for (int v = -R; v <= R; v++) {
            this.land[u + R][v + R] = ground[(u + R) * W + v + R] - floor;
         }
      }
   }

   int top(int u, int v) {
      return this.top[Math.clamp(u, -R, R) + R][Math.clamp(v, -R, R) + R];
   }

   int land(int u, int v) {
      return this.land[Math.clamp(u, -R, R) + R][Math.clamp(v, -R, R) + R];
   }

   void level(int u0, int v0, int u1, int v1, int h) {
      for (int u = Math.min(u0, u1); u <= Math.max(u0, u1); u++) {
         for (int v = Math.min(v0, v1); v <= Math.max(v0, v1); v++) {
            this.top[u + R][v + R] = h;
            this.half[u + R][v + R] = false;
            this.wet[u + R][v + R] = false;
            this.keep[u + R][v + R] = true;
         }
      }
   }

   /** A way down: from h0 at its first row to h1 past its last. Half a block a step when it is long enough for carts, else stairs. */
   void ramp(int u, int v, Direction way, int wide, Direction side, int h0, int h1) {
      int drop = h0 - h1;
      for (int i = 0; i < drop * 2; i++) {
         for (int w = 0; w < wide; w++) {
            int a = u + way.getStepX() * i + side.getStepX() * w, b = v + way.getStepZ() * i + side.getStepZ() * w;
            this.top[a + R][b + R] = h0 - 1 - i / 2;
            this.half[a + R][b + R] = i % 2 == 0;
            this.wet[a + R][b + R] = false;
            this.keep[a + R][b + R] = true;
         }
      }
   }

   /** The cart road from the open land up to the gate, half a block at a step. */
   private void road() {
      double[][] line = {{-4, 58}, {0, 66}, {10, 74}, {26, 77}};
      double end = Math.max(this.land(26, 77), 17), done = 0, all = 0;
      for (int i = 0; i < 3; i++) {
         all += Math.hypot(line[i + 1][0] - line[i][0], line[i + 1][1] - line[i][1]);
      }
      double[][] best = new double[W][W];
      int[][] high = new int[W][W];
      for (double[] row : best) {
         java.util.Arrays.fill(row, 9);
      }
      for (int i = 0; i < 3; i++) {
         double x = line[i + 1][0] - line[i][0], y = line[i + 1][1] - line[i][1], far = Math.hypot(x, y);
         for (double t = 0; t <= far; t += 0.25) {
            double a = line[i][0] + x * t / far, b = line[i][1] + y * t / far;
            int twice = (int)Math.round(2 * (35 + (end - 35) * (done + t) / all));
            for (int u = (int)a - 4; u <= a + 4; u++) {
               for (int v = Math.max(59, (int)b - 4); v <= b + 4; v++) {
                  double d = Math.hypot(u - a, v - b);
                  if (Math.abs(u) <= R && v <= R && d < 2.6 && d < best[u + R][v + R] - 0.01) {
                     best[u + R][v + R] = d;
                     high[u + R][v + R] = twice;
                  }
               }
            }
         }
         done += far;
      }
      for (int u = -R; u <= R; u++) {
         for (int v = 59; v <= R; v++) {
            if (best[u + R][v + R] < 9) {
               this.level(u, v, u, v, Math.floorDiv(high[u + R][v + R], 2));
               this.half[u + R][v + R] = (high[u + R][v + R] & 1) != 0;
            }
         }
      }
   }

   /** The western foot of the Long Crane: steps cut up the slope, as far down as the land goes. */
   private void climb() {
      int m = TollPitWorks.MAST, h = this.land(-56, m), u = -57;
      this.level(-57, m - 1, -56, m + 1, h);
      while (u > -R + 3 && this.land(u - 1, m) < h) {
         u--;
         for (int v = m - 1; v <= m + 1; v++) {
            this.level(u, v, u, v, h - 1);
            this.steps.add(new int[] {u, h, v, E.get2DDataValue()});
         }
         h--;
      }
      this.foot = u - 1;
      this.level(u - 2, m - 1, u - 1, m + 1, h);
   }

   /** Where the climb begins. */
   int foot;

   void stairs(int u, int v, Direction way, int wide, Direction side, int h0, int h1) {
      for (int i = 0; i < h0 - h1; i++) {
         for (int w = 0; w < wide; w++) {
            int a = u + way.getStepX() * i + side.getStepX() * w, b = v + way.getStepZ() * i + side.getStepZ() * w;
            this.level(a, b, a, b, h0 - 1 - i);
            this.steps.add(new int[] {a, h0 - i, b, way.getOpposite().get2DDataValue()});
         }
      }
   }

   private final java.util.List<int[]> steps = new java.util.ArrayList<>();

   static double off(double[][] line, double u, double v) {
      double best = 1e9;
      for (int i = 0; i + 1 < line.length; i++) {
         best = Math.min(best, off(line[i][0], line[i][1], line[i + 1][0], line[i + 1][1], u, v));
      }
      return best;
   }

   static double off(double a, double b, double c, double d, double u, double v) {
      double x = c - a, y = d - b, t = Math.clamp(((u - a) * x + (v - b) * y) / (x * x + y * y), 0.0, 1.0);
      return Math.hypot(u - a - t * x, v - b - t * y);
   }

   static double way(double u, double v) {
      return off(ROAD, u, v);
   }

   static double path(double u, double v) {
      double best = 1e9;
      for (double[] p : PATHS) {
         best = Math.min(best, off(p[0], p[1], p[2], p[3], u, v));
      }
      return best;
   }

   /** How far outside a bench's shape: cut in blocks of three by three, as the stone came out. */
   private static double outside(int level, int u, int v, boolean rough) {
      int[] s = SHAPE[level];
      double x = rough ? Math.floorDiv(u, 3) * 3 + 1 : u, y = rough ? Math.floorDiv(v, 3) * 3 + 1 : v;
      double d = Math.max(Math.max(s[0] - x, x - s[1]), Math.max(s[2] - y, y - s[3]));
      d = Math.max(d, (x - s[1] + s[2] - y + s[4]) * 0.707);
      d = Math.max(d, (x - s[1] + y - s[3] + s[5]) * 0.707);
      d = Math.max(d, (s[0] - x + y - s[3] + s[6]) * 0.707);
      d = Math.max(d, (s[0] - x + s[2] - y + s[7]) * 0.707);
      return rough ? d + 1.7 * patch(x, y, 8, 20 + level) : d;
   }

   void plan() {
      for (int u = -R; u <= R; u++) {
         for (int v = -R; v <= R; v++) {
            int at = -1;
            // near the road the sides run straight, elsewhere they are broken by the cutting
            boolean rough = way(u, v) > 5.5;
            for (int k = 0; k < 5 && at < 0; k++) {
               if (outside(k, u, v, rough) <= 0) {
                  at = k;
               }
            }
            double d = outside(4, u, v, rough);
            this.beyond[u + R][v + R] = d;
            int land = this.land(u, v), h;
            if (at >= 0) {
               h = LEVEL[at];
               this.wet[u + R][v + R] = at == 0 && v < -7 + 1.4 * patch(Math.floorDiv(u, 3), 0, 1.6, 31);
            } else {
               // the rim never falls to the topmost bench: where the land is low, what was dug out lies heaped round it
               double heap = 34 - Math.max(0, d - 5) * 0.55 + 1.6 * patch(u, v, 9, 33);
               h = (int)Math.max(land, Math.round(heap));
               if (h > land && d > 30 || d > 4 && u > 44 && v > 4 && v < 24) {
                  h = land; // the hollow east of the pit, where the rain gathers, stays open
               }
               // high ground was cut back in steps of fourteen: the old workings
               for (int k = 0; k < 4; k++) {
                  if (d < 5 * (k + 1) && h > 46 + 14 * k) {
                     h = 42 + 14 * k;
                  }
               }
            }
            this.top[u + R][v + R] = h;
         }
      }
      // the cart road: rim, and five ways down
      this.level(-10, 45, 3, 58, 35);
      this.ramp(-11, 48, O, 3, N, 35, 28);
      this.level(4, 47, 24, 57, 35); // the open place on the rim, above everything
      this.road();
      this.climb();
      // where the water falls, from the edge of the bench straight into the pool
      this.level(-31, -18, -26, -13, 21);
      for (int u = -25; u <= -16; u++) {
         for (int v = -17; v <= -14; v++) {
            this.level(u, v, u, v, 0);
            this.wet[u + R][v + R] = true;
         }
      }
      this.level(-38, 7, -36, 11, 28);
      this.ramp(-38, 6, N, 3, E, 28, 21);
      this.level(-13, -34, -9, -31, 21);
      this.ramp(-8, -33, E, 3, S, 21, 14);
      this.level(25, -10, 27, -5, 14);
      this.ramp(27, -4, S, 3, O, 14, 7);
      this.level(-28, 11, -25, 15, 7);
      this.ramp(-27, 10, N, 3, E, 7, 0);
      this.level(-28, -9, -24, -4, 0);
      // the workers' steps, steeper and out of the way
      this.level(41, -8, 43, -5, 28);
      this.stairs(42, -4, S, 2, O, 28, 21);
      this.level(13, 35, 16, 37, 21);
      this.stairs(12, 36, O, 2, N, 21, 14);
      this.level(37, 10, 42, 18, 21); // the overseer's stage
      this.level(8, 29, 10, 31, 14);
      this.stairs(11, 30, E, 2, N, 14, 7);
      this.level();
   }

   /** The rough cutting leaves small holes nobody could climb out of: they are filled to the height of their lowest side. */
   private void level() {
      boolean again = true;
      for (int round = 0; round < 12 && again; round++) {
         again = false;
         boolean[][] seen = new boolean[W][W];
         for (int u = -R + 1; u < R; u++) {
            for (int v = -R + 1; v < R; v++) {
               if (seen[u + R][v + R] || this.beyond[u + R][v + R] > 0 && this.top(u, v) >= this.land(u, v)) {
                  continue;
               }
               int h = this.top(u, v), side = 999;
               java.util.List<int[]> flat = new java.util.ArrayList<>(List.of(new int[] {u, v}));
               seen[u + R][v + R] = true;
               boolean shut = true;
               for (int i = 0; i < flat.size(); i++) {
                  int[] c = flat.get(i);
                  shut &= !this.keep[c[0] + R][c[1] + R] && !this.wet[c[0] + R][c[1] + R];
                  for (Direction way : Direction.Plane.HORIZONTAL) {
                     int x = Math.clamp(c[0] + way.getStepX(), -R, R), z = Math.clamp(c[1] + way.getStepZ(), -R, R), there = this.top(x, z);
                     if (there == h && !seen[x + R][z + R]) {
                        seen[x + R][z + R] = true;
                        flat.add(new int[] {x, z});
                     } else if (there < h) {
                        shut = false;
                     } else if (there > h) {
                        side = Math.min(side, there);
                     }
                  }
               }
               if (shut && flat.size() < 60 && side < 999) {
                  again = true;
                  for (int[] c : flat) {
                     this.top[c[0] + R][c[1] + R] = side;
                  }
               }
            }
         }
      }
   }

   /** What the rock is made of at a height: light and broken above, slate in bands below, black at the water. */
   static BlockState rock(int u, int h, int v) {
      double dip = h + 0.05 * u - 0.03 * v + 1.2 * patch(u, v, 19, 41);
      int band = (int)Math.floor(dip);
      double a = chance(0, band, 0, 42), c = chance(u, h, v, 43);
      if (dip > 31) {
         return c < 0.12 ? ANDESITE : a < 0.3 ? ANDESITE : a < 0.42 ? TUFF : STONE;
      }
      if (dip > 22) {
         return c < 0.1 ? COBBLE : a < 0.35 ? TUFF : a < 0.5 ? STONE : a < 0.62 ? ANDESITE : DEEP;
      }
      if (dip < 3) {
         return c < 0.25 ? BLACK : a < 0.4 ? DEEP : c < 0.5 ? COBBLE : DEEP;
      }
      return c < 0.09 ? COBBLE : a < 0.1 ? SLATE : a < 0.17 ? SAWN : a < 0.32 ? COBBLE : a < 0.42 ? TUFF : a < 0.56 ? BASALT : DEEP;
   }

   private static BlockState trodden(int u, int v, int h) {
      double c = chance(u, h, v, 51), p = patch(u, v, 4, 52);
      if (v > 58 || u < -55) { // out on the land: what the wheels have left of it
         return p > 0.3 ? Blocks.COARSE_DIRT.defaultBlockState() : c < 0.6 ? GRAVEL : c < 0.85 ? ANDESITE : STONE;
      }
      return p > 0.35 ? c < 0.6 ? GRAVEL : TUFF : p < -0.4 ? c < 0.6 ? COBBLE : TUFF : c < 0.35 ? GRAVEL : c < 0.7 ? TUFF : c < 0.85 ? COBBLE : ANDESITE;
   }

   void dig() {
      for (int u = -R; u <= R; u++) {
         for (int v = -R; v <= R; v++) {
            int h = this.top(u, v), land = this.land(u, v), low = h;
            double d = this.beyond[u + R][v + R];
            for (int a = -3; a <= 3; a++) {
               for (int b = -3; b <= 3; b++) {
                  low = Math.min(low, this.wet[Math.clamp(u + a, -R, R) + R][Math.clamp(v + b, -R, R) + R] ? SEA : this.top(u + a, v + b));
               }
            }
            boolean worked = d <= 0 || this.keep[u + R][v + R];
            boolean raised = h > land, cut = !worked && h < land;
            if (!worked && !raised && !cut && low > h - 3) {
               continue; // the land as it is
            }
            if (this.wet[u + R][v + R]) {
               for (int y = SEA - 4; y <= 0; y++) {
                  this.set(u, y, v, y > SEA ? WATER : chance(u, y, v, 53) < 0.6 ? BLACK : DEEP);
               }
            } else {
               int skin = worked || raised || cut ? 0 : 4; // grass and earth stay on the land's own edge
               for (int y = Math.max(DOWN, Math.min(low, raised ? land : h) - 4); y <= h - skin; y++) {
                  boolean heap = raised && !worked && y > land - 1;
                  double c = chance(u, y, v, 54);
                  this.set(u, y, v, heap ? y == h ? this.tip(u, v, h, d) : c < 0.6 ? COBBLE : TUFF : rock(u, y, v));
               }
               if (worked) {
                  double way = Math.min(way(u, v), path(u, v) + 0.8);
                  if (way < 2.3 + 0.8 * patch(u, v, 3, 55) || this.keep[u + R][v + R]) {
                     this.set(u, h, v, trodden(u, v, h));
                     if (!this.solidBelow(u, h, v)) {
                        this.set(u, h - 1, v, COBBLE);
                     }
                  }
               }
               if (this.half[u + R][v + R]) {
                  this.set(u, h + 1, v, v > 58 ? chance(u, h, v, 56) < 0.6 ? Blocks.ANDESITE_SLAB.defaultBlockState() : Blocks.COBBLESTONE_SLAB.defaultBlockState() : chance(u, h, v, 56) < 0.7 ? COBBLE_SLAB : SLATE_SLAB);
               }
            }
            if (worked || raised || cut) {
               for (int y = h + 1 + (this.half[u + R][v + R] ? 1 : 0); y <= UP; y++) {
                  this.set(u, y, v, AIR);
               }
            }
         }
      }
      for (int[] s : this.steps) {
         // the tread: a stair whose low side looks down the way
         this.set(s[0], s[1], s[2], stair(chance(s[0], s[1], s[2], 57) < 0.6 ? COBBLE_STAIR : SLATE_STAIR, Direction.from2DDataValue(s[3])));
      }
   }

   /** The skin of a spoil heap: waste of one sort where one cart after the other was tipped, grass creeping up from below. */
   private BlockState tip(int u, int v, int h, double d) {
      double c = chance(u, h, v, 58), p = patch(u, v, 7, 59), q = patch(u, v, 3.5, 60);
      if (d > 11 + 7 * q + 3 * p) {
         return q < 0.45 ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState();
      }
      if (c < 0.1) {
         return TUFF;
      }
      return p > 0.25 ? GRAVEL : p < -0.35 ? q > 0 ? TUFF : ANDESITE : COBBLE;
   }

   private boolean solidBelow(int u, int h, int v) {
      BlockState below = this.get(u, h - 1, v);
      return below == null || !below.isAir();
   }

   /** No rubble here or beside it. */
   void hold(int u, int v) {
      for (int a = -1; a <= 1; a++) {
         for (int b = -1; b <= 1; b++) {
            this.keep[u + a + R][v + b + R] = true;
         }
      }
   }

   boolean free(int u, int v) {
      return Math.abs(u) < R && Math.abs(v) < R && !this.keep[u + R][v + R] && !this.wet[u + R][v + R] && !this.half[u + R][v + R] && way(u, v) > 2.2 && path(u, v) > 1.7;
   }

   /** Broken stone at the foot of the walls, a rough kerb along the edges. */
   void dress() {
      for (int u = -R + 1; u < R; u++) {
         for (int v = -R + 1; v < R; v++) {
            if (this.beyond[u + R][v + R] > 0 || !this.free(u, v)) {
               continue;
            }
            int h = this.top(u, v), up = 0, down = 0;
            for (Direction way : Direction.Plane.HORIZONTAL) {
               int there = this.top(u + way.getStepX(), v + way.getStepZ());
               up = Math.max(up, there - h);
               down = Math.max(down, h - there);
            }
            double c = chance(u, h, v, 61), p = patch(u, v, 5, 62);
            if (up >= 4 && p > -0.1) {
               this.put(u, h + 1, v, c < 0.3 ? COBBLE : c < 0.6 ? COBBLE_SLAB : c < 0.75 ? SLATE_SLAB : c < 0.9 ? stair(COBBLE_STAIR, Direction.from2DDataValue((int)(c * 97) % 4)) : AIR);
               if (c < 0.1) {
                  this.put(u, h + 2, v, COBBLE_SLAB);
               }
            } else if (down >= 4 && p > 0.05) {
               this.put(u, h + 1, v, c < 0.35 ? COBBLE_SLAB : c < 0.5 ? COBBLE_WALL : c < 0.6 ? SAWN : AIR);
            }
         }
      }
   }
}
