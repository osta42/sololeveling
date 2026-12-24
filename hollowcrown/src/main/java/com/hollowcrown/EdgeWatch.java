package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * ember-edge: a broken watchtower. The stump of a square tower, its front corner torn away to the first floor; the hunters
 * set a timber stage and a roof on what was left, propped where the corner is gone, with a hoist over the side. The camp
 * lies at its foot behind a breastwork of the tower's own stones.
 */
final class EdgeWatch {
   static final EdgeRuins.Stone OLD = new EdgeRuins.Stone(EdgeRuins.b(Blocks.STONE_BRICKS), EdgeRuins.b(Blocks.ANDESITE), EdgeRuins.b(Blocks.CRACKED_STONE_BRICKS),
         EdgeRuins.b(Blocks.COBBLED_DEEPSLATE), EdgeRuins.b(Blocks.COBBLESTONE), EdgeRuins.b(Blocks.ANDESITE), EdgeRuins.b(Blocks.POLISHED_ANDESITE),
         EdgeRuins.b(Blocks.STONE_BRICK_STAIRS), EdgeRuins.b(Blocks.STONE_BRICK_SLAB));
   /** The tower's outer faces, its floors, and the timber stage. */
   private static final int U0 = -16, U1 = -8, V0 = -13, V1 = -5, FLOOR = 7, STAGE = 16;

   private EdgeWatch() {
   }

   static void draw(EdgeRuins c) {
      c.worn(EdgeRuins.b(Blocks.CRACKED_STONE_BRICKS), EdgeRuins.b(Blocks.COBBLESTONE));
      int mu = (U0 + U1) / 2, mv = (V0 + V1) / 2;
      c.mass(OLD, U0 - 1, U1 + 1, V0 - 1, V1 + 1, 19, (u, dy, v) -> {
         int out = Math.max(Math.abs(u - mu), Math.abs(v - mv));
         if (out == 5) {
            return dy <= 2 || dy <= 9 && (Math.abs(u - mu) >= 4 && Math.abs(v - mv) >= 4) && dy <= 6; // batter, and clasping buttresses
         }
         if (out <= 2) {
            return false;
         }
         if (dy <= 3 && v > mv && Math.abs(u - mu) <= 1 && !(dy == 3 && u != mu)) {
            return false; // the door, towards the camp's front
         }
         return !((dy == 9 || dy == 10) && (u == mu || v == mv)) && !((dy == 5) && v == mv && u < mu); // windows
      }, (u, v) -> c.line((mu - u) * 0.8 + (mv - v) * 0.6, u, v, 0.9, -6, 4.0, -3.5, 5.4, -1.5, 9.6, 0, 13.6, 2, 15.4, 6, 18.6),
            (u, dy, v) -> dy == 8 || dy == 4 && v > mv && Math.abs(u - mu) <= 1);
      // inside: a floor at the first storey, the ladder up, and the stage above
      for (int u = mu - 2; u <= mu + 2; u++) {
         for (int v = mv - 2; v <= mv + 2; v++) {
            c.floor(u, v, EdgeRuins.b(Blocks.COBBLESTONE));
            c.keep(u, v);
            boolean hatch = u == mu - 2 && v == mv;
            c.set(u, FLOOR, v, hatch ? EdgeRuins.AIR : EdgeRuins.PLANK);
         }
      }
      // the stage: beams across what stands, posts from the floor where the corner fell
      for (int[] p : new int[][] {{mu + 3, mv + 3}, {mu + 3, mv - 2}, {mu - 2, mv + 3}}) {
         int from = p[0] == mu + 3 || p[1] == mv + 3 ? 1 : FLOOR;
         for (int dy = STAGE - 1; dy >= from && c.free(p[0], dy, p[1]); dy--) {
            c.set(p[0], dy, p[1], EdgeRuins.DARK);
         }
      }
      for (int u = mu - 4; u <= mu + 4; u++) {
         for (int v = mv - 4; v <= mv + 4; v++) {
            boolean rim = Math.abs(u - mu) == 4 || Math.abs(v - mv) == 4;
            boolean hatch = u == mu - 2 && v == mv;
            c.set(u, STAGE, v, hatch ? EdgeRuins.AIR : EdgeRuins.PLANK);
            for (int dy = STAGE + 1; dy <= STAGE + 4; dy++) {
               c.set(u, dy, v, EdgeRuins.AIR);
            }
            if (rim) {
               c.set(u, STAGE + 1, v, EdgeRuins.POLE);
               if ((Math.abs(u - mu) == 4) && (Math.abs(v - mv) == 4)) {
                  for (int dy = STAGE + 1; dy <= STAGE + 5; dy++) {
                     c.set(u, dy, v, EdgeRuins.LOG);
                  }
               }
            }
            if (!rim && (Math.abs(u - mu) == 3 || v == mv) && c.free(u, STAGE - 1, v) && !hatch) {
               c.set(u, STAGE - 1, v, EdgeRuins.axis(EdgeRuins.BARE, Math.abs(u - mu) == 3 ? Direction.Axis.Z : Direction.Axis.X));
            }
         }
      }
      EdgeWall.roof(c, mu - 5, mu + 5, mv - 5, mv + 5, STAGE + 5);
      // the roof has lost its boards over the broken corner
      for (int[] gone : new int[][] {{5, 3, 0}, {5, 2, 0}, {5, 4, 0}, {4, 3, 1}, {4, 2, 1}, {3, 2, 2}}) {
         c.set(mu + gone[0], STAGE + 5 + gone[2], mv + gone[1], EdgeRuins.AIR);
      }
      c.ladder(mu - 2, 1, STAGE, mv, Direction.EAST);
      for (int dy = 1; dy <= STAGE; dy++) {
         if (c.free(mu - 3, dy, mv)) {
            c.set(mu - 3, dy, mv, EdgeRuins.DARK);
         }
      }
      
      for (int u = mu - 4; u <= mu + 4; u++) {
         c.set(u, STAGE + 5, mv, EdgeRuins.axis(EdgeRuins.BARE, Direction.Axis.X)); // the tie beam
      }
      c.set(mu, STAGE + 4, mv, EdgeRuins.HANGING);
      c.set(mu + 3, STAGE + 1, mv - 3, EdgeRuins.BARREL);
      // the hoist: a beam over the camp side with a chain and its load
      for (int u = mu + 4; u <= mu + 7; u++) {
         c.set(u, STAGE + 3, mv + 1, EdgeRuins.axis(EdgeRuins.LOG, Direction.Axis.X));
      }
      c.set(mu + 4, STAGE + 2, mv + 1, EdgeRuins.POLE);
      for (int dy = 8; dy <= STAGE + 2; dy++) {
         c.set(mu + 7, dy, mv + 1, EdgeRuins.CHAIN);
      }
      c.set(mu + 7, 7, mv + 1, EdgeRuins.BARREL);

      // the corner lies where it fell
      c.rubble(OLD, -7.5, -3.2, 2.6, 2.2, 2.2);
      c.rubble(OLD, -12, 0.2, 4.6, 2.8, 1.9);
      c.rubble(OLD, -16, 4, 1.6, 3.0, 1.4);
      // a piece of wall that came down whole
      c.mass(OLD, -13, -8, 2, 4, 3, (u, dy, v) -> dy <= 2 || v == 3, (u, v) -> c.line(u, u, v, 0.5, -13, 1.2, -11, 3, -9, 2.6, -8, 1.4));
      // the breastwork across the front, of the tower's stones with stakes set in it, open where the road comes in
      c.mass(OLD, -15, 3, 13, 14, 3, (u, dy, v) -> Math.abs(u + 6) > 1, (u, v) -> v == 13 ? 1.2 + 0.7 * c.patch(u, v, 3, 531) : 1.9 + 0.8 * c.patch(u, v, 3, 531));
      for (int u = -14; u <= 2; u += 2) {
         if (Math.abs(u + 6) > 1) {
            int from = c.free(u, 1, 15) ? 1 : 2;
            for (int dy = from; dy <= 2; dy++) {
               c.set(u, dy, 15, EdgeRuins.DARK);
            }
            c.set(u, 3, 15, EdgeRuins.POLE);
         }
      }

      // ---- the hunters
      c.ridge(-12, 9, true, true, 3, false, 1);
      c.ridge(12, -1, false, true, 3, true, 2);
      c.box(10, -10, 2);
      c.box(11, -10, 1);
      c.barrel(10, -11, 1);
      c.barrel(-5, 12, 2);
      c.rack(-6, -13, true, 4);
      c.lamp(4, 13, Direction.EAST);
      c.lamp(-5, -9, Direction.EAST);
      c.bannerPole(5, 15);
      c.bannerPole(-4, 15);
      c.wallBanner(mu, 6, V1 + 1);
      c.stake(16, 10);
      c.stake(15, 6);

      c.post(0, 3);
      c.post(6, 9);
      c.post(-3, 10);
      c.post(-6, 6);
      c.post(7, 3);
      c.post(7, -4);
      c.post(1, -10);
      c.post(-4, -6);
      c.post(6, -9);
   }
}
