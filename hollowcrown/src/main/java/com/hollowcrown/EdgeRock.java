package com.hollowcrown;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * `ember-verdant-edge`: a camp split by a great tilted rock behind the waygate. The sleepers' half lies on its high side with a
 * ladder up to the lookout, the workers' half on the low side, where the rock's beds come down in ledges.
 */
final class EdgeRock {
   private static final double CU = 1.5, CV = -11, A = 10.6, B = 5.9;
   /** How far each bed of the rock stands out, counted down from the top: a hard cap, a soft band worn back, and so on. */
   private static final double[] BEDS = {-0.9, 0.1, 0.35, 0.2, -0.75, -0.6, 0.3, 0.45, 0.35, -0.35, -0.2, 0.5, 0.8, 1.2, 1.5, 1.7, 1.8};
   private static final int LADDER_U = -9, LADDER_V = -11;

   private EdgeRock() {
   }

   static void draw(EdgeCamps c) {
      c.worn(0, 4, 10, 7.5);
      c.worn(-12, -2, 5, 8);
      c.worn(12, -3, 5, 8);
      rock(c);
      c.boulder(-5, -4, 1.3, 610);
      c.boulder(15, -14, 1.8, 611);
      c.boulder(16, 12, 1.6, 612);
      c.boulder(-15, -15, 1.7, 613);
      c.waygate();
      c.hearth(6);
      lookout(c);

      // the sleepers' half
      c.canvas(-13, 5, 1, 0, 3, 6, true, EdgeCamps.ASHEN, 0, 1);
      c.canvas(-14, -3, 1, 0, 2, 5, false, EdgeCamps.SLATE, 0, 2);
      c.put(-9, 1, 10, EdgeCamps.along(EdgeCamps.SPRUCE, true));
      c.put(-10, 1, 10, EdgeCamps.along(EdgeCamps.SPRUCE, true));
      // the workers' half
      c.leanTo(15, -8, 0, 1, 5, EdgeCamps.BONE, 3);
      c.stores(new int[] {14, -7, 2}, new int[] {13, -7, 1}, new int[] {16, -7, 1});
      c.put(15, 1, -7, EdgeCamps.b(Blocks.SMITHING_TABLE));
      c.canvas(14, 6, -1, 0, 3, 5, true, EdgeCamps.ASHEN, 2, 4);
      table(c, 14, -1);
      c.stores(new int[] {15, 11, 1}, new int[] {14, 11, 2}, new int[] {14, 12, 1});
      c.lamp(-8, 12, 1, 0, 4);
      c.lamp(8, 12, -1, 0, 4);
      c.bannerPole(-6, 14, 4);
      c.bannerPole(6, 14, 4);
      c.trophy(-4, 15, 2);
      c.trophy(4, 15, 2);

      c.guard(0, 9);
      c.guard(-8, -5);
      c.guard(9, -3);
      c.guard(-8, 1);
      c.guard(8, 2);
      c.guard(-6, 9);
      c.guard(6, 9);
      c.guard(-4, 11);
      c.guard(4, 11);
   }

   /** The rock's top at (u, v) before the edges wear it: one tilted bed, high on the left, stepping down to the right. */
   private static double plane(int u, int v) {
      double x = u - CU;
      double joint = x + 0.45 * (v - CV); // the beds broke off along slanting joints
      return 11.3 - 0.16 * (x + 4) - 0.1 * (v - CV) - (joint > 1.5 ? 2.6 : 0) - (joint > 5.5 ? 2.7 : 0);
   }

   private static double reach(EdgeCamps c, int u, int v) {
      // turned a little, so it does not stand square to the camp
      double x = u - CU, z = v - CV, a = x * 0.96 + z * 0.28, b = -x * 0.28 + z * 0.96;
      double d = Math.pow(Math.pow(Math.abs(a) / A, 2.6) + Math.pow(Math.abs(b) / B, 2.6), 1 / 2.6);
      return (1 - d) * B + c.patch(u, v, 4.6, 601) * 1.3;
   }

   private static void rock(EdgeCamps c) {
      for (int u = -13; u <= 14; u++) {
         for (int v = -17; v <= -3; v++) {
            double in = reach(c, u, v), top = plane(u, v) + c.patch(u, v, 5.5, 603) * 0.5;
            int high = 0;
            for (int dy = 1; dy <= 13; dy++) {
               double down = top - dy;
               if (down < 0) {
                  break;
               }
               int bed = (int) down;
               if (in + BEDS[Math.min(bed, BEDS.length - 1)] < 0.6 || Math.abs(u) <= 4 && v > -5) {
                  continue;
               }
               high = dy;
               c.put(u, dy, v, bed(c, u, dy, v, bed));
            }
            if (high > 0) {
               c.put(u, 0, v, EdgeCamps.TUFF);
               c.sweep(u, u, v, v);
               int lies = (int) Math.round(0.4 + c.patch(u, v, 3.6, 604) * 6);
               if (lies > 0) {
                  c.put(u, high + 1, v, EdgeCamps.ash(lies));
               }
            }
         }
      }
   }

   private static BlockState bed(EdgeCamps c, int u, int dy, int v, int bed) {
      double n = c.patch(u + dy, v - dy, 2.2, 605);
      return switch (bed) {
         case 0, 1 -> n > 0.4 ? EdgeCamps.TUFF : EdgeCamps.b(Blocks.SMOOTH_BASALT);
         case 2, 3 -> n > 0.3 ? EdgeCamps.b(Blocks.DEEPSLATE) : EdgeCamps.b(Blocks.SMOOTH_BASALT);
         case 4, 5 -> n > 0.45 ? EdgeCamps.b(Blocks.ANDESITE) : EdgeCamps.TUFF;
         case 6, 7, 8 -> n > 0.35 ? EdgeCamps.RUBBLE : EdgeCamps.b(Blocks.DEEPSLATE);
         case 9, 10 -> EdgeCamps.TUFF;
         default -> n > 0.2 ? EdgeCamps.RUBBLE : EdgeCamps.b(Blocks.DEEPSLATE);
      };
   }

   /** A plank floor pegged to the rock's crown, a rail, a scrap of sailcloth against the wind, and the ladder up its high side. */
   private static void lookout(EdgeCamps c) {
      int y0 = c.lie(LADDER_U, LADDER_V), p = 12, u1 = -4, v0 = -13, v1 = -9;
      for (int u = LADDER_U + 1; u <= u1; u++) {
         for (int v = v0; v <= v1; v++) {
            boolean rim = u == LADDER_U + 1 || u == u1 || v == v0 || v == v1;
            c.set(u, y0 + p, v, rim ? EdgeCamps.PLANKS : EdgeCamps.OLD_PLANKS);
            for (int dy = 1; dy <= 5; dy++) {
               c.set(u, y0 + p + dy, v, rim && dy == 1 && !(u == LADDER_U + 1 && v == LADDER_V) ? EdgeCamps.POLE : EdgeCamps.AIR);
            }
            // short posts let down to the rock under the rim
            if (rim && (u - LADDER_U) % 2 == 1 && (v - v0) % 2 == 0) {
               for (int y = y0 + p - 1; y > c.lie(u, v) && !stone(c.get(u, y, v)); y--) {
                  c.set(u, y, v, EdgeCamps.LOG);
               }
            }
         }
      }
      // the windbreak along the back, a slanting roof half over the floor
      for (int u = LADDER_U + 2; u <= u1; u++) {
         c.set(u, y0 + p + 1, v0, EdgeCamps.ASHEN.wall());
         c.set(u, y0 + p + 2, v0, EdgeCamps.ASHEN.wall());
         c.set(u, y0 + p + 3, v0, EdgeCamps.b(EdgeCamps.ASHEN.slab()));
         c.set(u, y0 + p + 3, v0 + 1, EdgeCamps.topSlab(u == -6 ? EdgeCamps.ASHEN.wornSlab() : EdgeCamps.ASHEN.slab()));
         if (u != -5) {
            c.set(u, y0 + p + 4, v0 + 2, EdgeCamps.b(u == -6 ? EdgeCamps.ASHEN.wornSlab() : EdgeCamps.ASHEN.slab()));
         }
      }
      for (int u : new int[] {LADDER_U + 2, u1}) {
         for (int dy = 1; dy <= 3; dy++) {
            c.set(u, y0 + p + dy, v0 + 2, EdgeCamps.POLE);
         }
      }
      c.set(-5, y0 + p + 1, v0 + 1, EdgeCamps.BARREL);
      // a mast on the front corner with the watch's lantern
      for (int dy = 1; dy <= 5; dy++) {
         c.set(u1, y0 + p + dy, v1, EdgeCamps.POLE);
      }
      c.set(u1 - 1, y0 + p + 5, v1, EdgeCamps.POLE);
      c.set(u1 - 1, y0 + p + 4, v1, EdgeCamps.HANGING);
      // the ladder, on a timber laid up against the rock from the ground to the floor
      for (int dy = 1; dy <= p + 3; dy++) {
         for (int v = LADDER_V - 1; v <= LADDER_V + 1; v++) {
            for (int u = LADDER_U - 3; u <= LADDER_U; u++) {
               c.set(u, y0 + dy, v, EdgeCamps.AIR);
            }
         }
         if (dy < p) {
            c.set(LADDER_U + 1, y0 + dy, LADDER_V, EdgeCamps.LOG);
         }
         if (dy <= p) {
            c.set(LADDER_U, y0 + dy, LADDER_V, EdgeCamps.ladder(1, 0));
         }
      }
      // the garrison's colours hang from the lookout's front, seen from the whole camp
      for (int u : new int[] {-7, -5}) {
         c.set(u, y0 + p, v1 + 1, EdgeCamps.AIR);
         c.set(u, y0 + p - 1, v1 + 1, EdgeCamps.AIR);
         c.wallBanners.add(c.at(u, y0 + p, v1 + 1));
      }
   }

   private static boolean stone(BlockState s) {
      return s != null && !s.isAir() && s.isSolidRender(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO);
   }

   private static void table(EdgeCamps c, int u, int v) {
      int y = c.lie(u, v);
      for (int k = -1; k <= 1; k++) {
         c.set(u, y + 1, v + k, k == 0 ? EdgeCamps.topSlab(Blocks.SPRUCE_SLAB) : EdgeCamps.over(EdgeCamps.stair(Blocks.SPRUCE_STAIRS, 0, -k)));
      }
      c.set(u, y + 2, v, EdgeCamps.b(Blocks.WHITE_CANDLE));
      c.set(u + 2, y + 1, v, EdgeCamps.stair(Blocks.SPRUCE_STAIRS, 1, 0));
   }
}
