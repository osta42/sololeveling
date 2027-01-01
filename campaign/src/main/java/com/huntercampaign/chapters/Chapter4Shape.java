package com.huntercampaign.chapters;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The lie of the Casting Yard: a round floor of swept rock in the hot hills, cliffs in bands of white, grey and rust about it, the
 * road down from the west, a ledge for one house in the north-west, black slag tips in the north-east, and in the eastern hill the
 * old foundry.
 */
class Chapter4Shape extends Chapter4Kit {
   static final int R = 88;
   /** The middle of the round casting floor, and of what stands in the cradle. */
   static final int FU = -16, FV = 0, CU = 12, CV = 0;
   /** The furnaces: Mother, Patience, the Glutton, Thursday. u, v, which way they look (v). */
   static final int[][] FIRES = {{0, -33, 1}, {24, -33, 1}, {24, 33, -1}, {0, 33, -1}};
   private static final double[][] TIPS = {{35, -38, 7, 8}, {45, -33, 9, 10}, {49, -21, 9, 9}, {45, -9, 6, 7}, {33, -12, 3, 4}, {31, -24, 2.5, 3}};
   /** Steps of each column: how high the ground is there now. */
   private final int[] high = new int[this.w * this.w];

   Chapter4Shape(BlockPos zero, int[] land) {
      super(zero, R, -16, 58, land);
      for (int u = -R; u <= R; u++) {
         for (int v = -R; v <= R; v++) {
            this.high[(u + R) * this.w + v + R] = this.plan(u, v);
         }
      }
   }

   int high(int u, int v) {
      return Math.abs(u) > R || Math.abs(v) > R ? this.land(u, v) : this.high[(u + R) * this.w + v + R];
   }

   static int road(int u) {
      return u >= -54 ? 2 : 2 + (int)Math.round(3 * Math.sin((u + 54) / 12.0));
   }

   private double roadHeight(int u) {
      int from = this.land(-R, road(-R));
      return u <= -64 ? from + (9 - from) * Math.clamp((u + R - 2) / 22.0, 0, 1) : 9 * (1 - Math.clamp((u + 63) / 17.0, 0, 1));
   }

   static boolean ledge(int u, int v) {
      return u >= -39 && u <= -22 && v >= -44 && v <= -31;
   }

   /** How far outside the floor's edge, about, in blocks. */
   static double off(int u, int v) {
      return (Math.hypot((u + 4) / 50.0, v / 44.0) + 0.045 * patch(u, v, 13, 1) - 1) * 46;
   }

   static double tip(int u, int v) {
      double most = 0;
      for (double[] t : TIPS) {
         double far = Math.hypot(u - t[0], v - t[1]) / (t[3] + 1.2 * patch(u, v, 5, 7));
         most = Math.max(most, far >= 1 ? 0 : t[2] * (1 - Math.pow(far, 1.7)));
      }
      return most;
   }

   private int plan(int u, int v) {
      double d = off(u, v), n = this.land(u, v), q = R - Math.max(Math.abs(u), Math.abs(v)), b = smooth(13, 1, q);
      double east = smooth(10, 40, u) * smooth(46, 32, Math.abs(v)), west = smooth(-28, -56, u) * smooth(40, 16, Math.abs(v));
      double t = (9 + 13 * east + 2.6 * patch(u, v, 17, 2) + 1.2 * patch(u, v, 6, 3)) * (1 - west) + west * (10.5 + 1.5 * patch(u, v, 9, 4));
      double h = d <= 0 ? 0 : Math.max(t, n) * smooth(0, 6.5, d);
      h = h * (1 - b) + n * b;
      if (ledge(u, v)) {
         h = 7;
      }
      double tip = tip(u, v);
      if (tip > 0) {
         h = Math.max(h, tip);
      }
      if (u <= -45) {
         double side = Math.abs(v - road(u));
         h = h + (this.roadHeight(u) - h) * smooth(8, 3.4, side);
      }
      return (int)Math.round(h);
   }

   /** Rock in bands that dip a little: calcite, diorite, tuff, a rusty vein. */
   static BlockState rock(int u, int h, int v) {
      double at = h + 3.2 * patch(u, v, 22, 11) + 0.05 * u + 0.7 * chance(u, h, v, 12);
      return of(switch (Math.floorMod((int)Math.floor(at / 1.6), 9)) {
         case 0, 1 -> Blocks.CALCITE;
         case 2 -> Blocks.DIORITE;
         case 3 -> Blocks.TUFF;
         case 4 -> Blocks.ANDESITE;
         case 5 -> Blocks.DRIPSTONE_BLOCK;
         case 6 -> Blocks.TUFF;
         case 7 -> Blocks.DIORITE;
         default -> Blocks.STONE;
      });
   }

   static BlockState slag(int u, int h, int v, boolean top) {
      double c = chance(u, h, v, 21);
      return of(top && c > 0.965 ? Blocks.MAGMA_BLOCK : c > 0.7 ? Blocks.BASALT : c > 0.45 ? Blocks.BLACKSTONE : c > 0.25 ? Blocks.COBBLED_DEEPSLATE : c > 0.1 ? Blocks.SMOOTH_BASALT : Blocks.GRAVEL);
   }

   private static BlockState trodden(int u, int v) {
      double way = Math.min(Math.abs(v - 2) + Math.max(0, u + 30), Math.min(Math.abs(u + 30) + Math.max(0, Math.abs(v) - 24), 99)), c = chance(u, 0, v, 31), p = patch(u, v, 9, 32);
      if (way < 2.4 + p) {
         return of(c > 0.6 ? Blocks.PACKED_MUD : c > 0.3 ? Blocks.COARSE_DIRT : Blocks.GRAVEL);
      }
      return of(p > 0.45 ? c > 0.5 ? Blocks.GRAVEL : Blocks.ANDESITE : p < -0.5 ? c > 0.4 ? Blocks.COARSE_DIRT : Blocks.PACKED_MUD : c > 0.82 ? Blocks.ANDESITE : c > 0.1 ? Blocks.TUFF : Blocks.GRAVEL);
   }

   /** The ground itself: cut, raised, and dressed. */
   void dig() {
      for (int u = -R; u <= R; u++) {
         for (int v = -R; v <= R; v++) {
            int h = this.high(u, v), n = this.land(u, v);
            double d = off(u, v);
            boolean road = u <= -45 && Math.abs(v - road(u)) <= 2, tip = tip(u, v) > 0.5;
            if (h == n && d > 30 && !road) {
               continue; // untouched land
            }
            int steep = 0;
            for (Direction way : Direction.Plane.HORIZONTAL) {
               steep = Math.max(steep, h - this.high(u + way.getStepX(), v + way.getStepZ()));
            }
            for (int at = Math.max(this.down, Math.min(h, n) - Math.max(4, steep + 2)); at <= h; at++) {
               boolean top = at == h;
               BlockState state = tip && (at > 0 || top) ? slag(u, at, v, top) : at < h - 2 && steep < 2 ? of(Blocks.STONE) : rock(u, at, v);
               if (top && !tip) {
                  if (road) {
                     double c = chance(u, 1, v, 33);
                     state = of(c > 0.55 ? Blocks.PACKED_MUD : c > 0.25 ? Blocks.GRAVEL : Blocks.COARSE_DIRT);
                  } else if (d <= 0) {
                     state = trodden(u, v);
                  } else if (steep < 2 && !ledge(u, v)) {
                     double c = chance(u, 2, v, 34), p = patch(u, v, 7, 35);
                     state = p > 0.15 ? of(c > 0.5 ? Blocks.COARSE_DIRT : c > 0.2 ? Blocks.PODZOL : Blocks.GRAVEL) : state;
                  }
               }
               this.set(u, at, v, state);
            }
            for (int at = h + 1; at <= (d < 16 || h < n ? this.up : Math.max(n, h)); at++) {
               this.set(u, at, v, AIR);
            }
         }
      }
      this.pools();
      this.scree();
   }

   /** Mineral pools on the rim, as the land here has them: rust round teal. */
   private void pools() {
      int[][] pools = {{-58, 24, 6}, {-50, -30, 5}, {-66, -14, 4}, {4, -58, 6}, {30, 58, 6}};
      for (int[] p : pools) {
         int low = 99;
         for (int u = -p[2] - 2; u <= p[2] + 2; u++) {
            for (int v = -p[2] - 2; v <= p[2] + 2; v++) {
               low = Math.min(low, this.high(p[0] + u, p[1] + v));
            }
         }
         for (int u = -p[2] - 2; u <= p[2] + 2; u++) {
            for (int v = -p[2] - 2; v <= p[2] + 2; v++) {
               int x = p[0] + u, z = p[1] + v;
               double far = Math.hypot(u, v) + 1.1 * patch(x, z, 3, 41) - p[2];
               if (far > 1.6 || this.high(x, z) > low + 3) {
                  continue;
               }
               for (int h = low + 1; h <= low + 5; h++) {
                  this.set(x, h, z, AIR);
               }
               this.set(x, low, z, far < -0.4 ? of(Blocks.WATER) : of(far < 0.5 ? Blocks.ORANGE_TERRACOTTA : chance(x, 0, z, 42) > 0.5 ? Blocks.TERRACOTTA : Blocks.WHITE_TERRACOTTA));
               this.set(x, low - 1, z, of(far < -2.4 ? Blocks.WARPED_WART_BLOCK : far < -1.2 ? Blocks.CYAN_TERRACOTTA : far < -0.4 ? Blocks.YELLOW_TERRACOTTA : Blocks.ORANGE_TERRACOTTA));
               this.set(x, low - 2, z, of(Blocks.STONE));
               this.high[(x + R) * this.w + z + R] = low;
            }
         }
      }
   }

   /** Fallen rock at the foot of the cliffs, and pines with singed feet above them. */
   private void scree() {
      for (int u = -R + 4; u <= R - 4; u++) {
         for (int v = -R + 4; v <= R - 4; v++) {
            double d = off(u, v), c = chance(u, 5, v, 51);
            int h = this.high(u, v);
            if (d > -3.5 && d < -0.5 && c > 0.8 && tip(u, v) == 0 && !ledge(u, v) && !(u < -40 && Math.abs(v - 2) < 7) && !(u > 38 && v > 8 && v < 20)) {
               this.set(u, h + 1, v, c > 0.93 ? rock(u, h, v) : of(c > 0.87 ? Blocks.TUFF_SLAB : Blocks.ANDESITE_SLAB));
            }
            if (d > 11 && c > 0.988 && this.get(u, h, v) != null && !this.get(u, h, v).is(Blocks.WATER) && Math.abs(v - road(u)) > 6 && this.level(u, v, 2)) {
               this.pine(u, h, v, 7 + (int)(chance(u, 6, v, 52) * 6));
            }
         }
      }
   }

   private boolean level(int u, int v, int by) {
      for (int a = -by; a <= by; a++) {
         for (int b = -by; b <= by; b++) {
            BlockState top = this.get(u + a, this.high(u + a, v + b), v + b);
            if (Math.abs(this.high(u + a, v + b) - this.high(u, v)) > 2 || top != null && top.is(Blocks.WATER)) {
               return false;
            }
         }
      }
      return true;
   }

   void pine(int u, int h, int v, int tall) {
      BlockState leaf = of(Blocks.SPRUCE_LEAVES).setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true);
      boolean dead = chance(u, 7, v, 53) > 0.6;
      for (int i = 1; i <= tall; i++) {
         this.set(u, h + i, v, along(i < 3 ? Blocks.BASALT : Blocks.SPRUCE_LOG, Direction.Axis.Y));
      }
      for (int i = 3; i <= tall + 1 && !dead; i++) {
         double wide = i > tall ? 0.5 : (tall + 1 - i) * 0.42 * (i % 2 == 0 ? 1 : 0.6) + 0.6;
         for (int a = -3; a <= 3; a++) {
            for (int b = -3; b <= 3; b++) {
               if (Math.hypot(a, b) <= wide && (a != 0 || b != 0 || i > tall)) {
                  this.put(u + a, h + i, v + b, leaf);
               }
            }
         }
      }
      for (int i = 4; i < tall && dead; i += 2) {
         Direction way = Direction.from2DDataValue(i / 2 % 4);
         this.put(u + way.getStepX(), h + i, v + way.getStepZ(), along(Blocks.SPRUCE_LOG, way.getAxis()));
      }
   }

   void fill(int u0, int h0, int v0, int u1, int h1, int v1, int seed, Block... of) {
      for (int u = Math.min(u0, u1); u <= Math.max(u0, u1); u++) {
         for (int v = Math.min(v0, v1); v <= Math.max(v0, v1); v++) {
            for (int h = Math.min(h0, h1); h <= Math.max(h0, h1); h++) {
               this.set(u, h, v, pick(chance(u, h, v, seed), of));
            }
         }
      }
   }
}
