package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/**
 * frost-edge: a collapsed defensive wall. One corner of a great curtain wall, five thick, with buttresses outside, a walk on top and blind
 * arches along its inner face; it fell where the road now goes through and again half way along its long side. The hunters
 * took it as a windbreak: canvas from every arch that was left, a lookout on the corner.
 */
final class EdgeWall {
   static final EdgeRuins.Stone OLD = new EdgeRuins.Stone(EdgeRuins.b(Blocks.DEEPSLATE_BRICKS), EdgeRuins.b(Blocks.COBBLED_DEEPSLATE), EdgeRuins.b(Blocks.CRACKED_DEEPSLATE_BRICKS),
         EdgeRuins.b(Blocks.POLISHED_BLACKSTONE_BRICKS), EdgeRuins.b(Blocks.TUFF), EdgeRuins.b(Blocks.COBBLESTONE), EdgeRuins.b(Blocks.POLISHED_DEEPSLATE),
         EdgeRuins.b(Blocks.COBBLED_DEEPSLATE_STAIRS), EdgeRuins.b(Blocks.COBBLED_DEEPSLATE_SLAB));
   /** The walk's height; the parapet stands two or three above it. */
   private static final int WALK = 8;

   private EdgeWall() {
   }

   /** The blind arches: bays of six, four open, two deep. t runs along the wall, in counts blocks from the inner face. */
   private static boolean bay(int t, int dy, int in) {
      double du = Math.floorMod(t, 6) - 1.5;
      return in < 2 && Math.abs(du) < 2 && dy <= 5 && !(dy == 5 && Math.abs(du) > 1);
   }

   /** The wall's section: {@code in} 0 is the inner face, 4 the outer, 5 the batter and buttresses. */
   private static boolean section(int t, int dy, int in) {
      if (in == 5) {
         return dy <= 2 || Math.floorMod(t, 6) >= 4 && dy <= 6;
      }
      if (dy > WALK) {
         return in == 4 && (dy <= WALK + 1 || dy <= WALK + 3 && Math.floorMod(t, 4) != 3);
      }
      return !bay(t, dy, in);
   }

   static void draw(EdgeRuins c) {
      c.worn(EdgeRuins.b(Blocks.CRACKED_STONE_BRICKS), EdgeRuins.b(Blocks.COBBLED_DEEPSLATE));
      // the long side, on the left: inner face at u -12
      c.mass(OLD, -17, -12, -11, 17, WALK + 3, (u, dy, v) -> section(v + 12, dy, -12 - u),
            (u, v) -> c.line(v, u, v, 0.9, -11, 11.5, -4, 11.2, -2, 8.6, 0, 5.0, 2, 2.0, 5, 1.6, 7, 4.2, 9, 8.2, 12, 9.4, 14, 6.0, 17, 1.6),
            (u, dy, v) -> dy == WALK && u <= -16 || u >= -13 && dy == 6 && Math.floorMod(v + 12, 6) < 4);
      // the back, broken where the road goes through, a stump beyond it
      c.mass(OLD, -11, 13, -17, -12, WALK + 3, (u, dy, v) -> section(u + 12, dy, -12 - v),
            (u, v) -> c.line(u, u, v, 0.9, -11, 11.4, -9, 8.8, -8, 5.0, -7, 1.6, -6, 0, 0, 0, 1, 2.2, 3, 6.6, 5, 8.6, 7, 7.0, 9, 3.4, 13, 0.8),
            (u, dy, v) -> dy == WALK && v <= -16 || v >= -13 && dy == 6 && Math.floorMod(u + 12, 6) < 4);
      // the corner tower, a storey higher, solid to the walk
      c.mass(OLD, -17, -11, -17, -11, 15, (u, dy, v) -> dy <= WALK || (u <= -16 || v <= -16 || u == -11 || v == -11) && !(dy <= WALK + 3 && (u == -11 && Math.abs(v + 13) <= 1 || v == -11 && Math.abs(u + 13) <= 1))
                  && (dy <= 13 || Math.floorMod(u + v, 3) != 0),
            (u, v) -> c.line(u + v, u, v, 0.8, -34, 15.4, -29, 14.6, -26, 11.0, -22, 9.4), (u, dy, v) -> dy == WALK);
      c.rubble(OLD, -12.5, 3.5, 4.2, 3.2, 2.6);
      c.rubble(OLD, -9.5, -15, 3.0, 2.6, 2.2);
      c.rubble(OLD, 2.2, -15, 2.2, 3.0, 2.0);
      c.rubble(OLD, 11.5, -13, 3.2, 2.2, 1.7);
      c.rubble(OLD, -13, 16, 3.4, 1.6, 1.4);

      // ---- the hunters
      // canvas from the arches
      c.sheet(-12, -6, Direction.EAST, 5, 4, 4, 1, false);
      c.bed(-13, -5, Direction.SOUTH, Blocks.GRAY_CARPET);
      c.bed(-13, -3, Direction.SOUTH, Blocks.BROWN_CARPET);
      c.barrel(-11, -6, 1);
      c.sheet(-12, 8, Direction.EAST, 5, 4, 4, 2, true);
      c.bed(-13, 9, Direction.SOUTH, Blocks.BROWN_CARPET);
      c.barrel(-11, 12, 2);
      c.box(-12, 12, 1);
      c.sheet(3, -12, Direction.SOUTH, 5, 4, 4, 3, false);
      c.bed(4, -13, Direction.EAST, Blocks.GRAY_CARPET);
      c.barrel(7, -12, 1);
      // a tent on the open side, its back to the weather
      c.ridge(13, 3, false, true, 3, false, 4);
      // up to the walk by ladder, to a lookout roofed with planks on the corner
      c.ladder(-10, 1, WALK, -10, Direction.EAST);
      for (int u = -15; u <= -12; u++) {
         for (int v = -15; v <= -12; v++) {
            boolean post = (u == -15 || u == -12) && (v == -15 || v == -12);
            for (int dy = WALK + 1; dy <= 13 || dy < 16 && v == -15; dy++) {
               if (post) {
                  c.set(u, dy, v, EdgeRuins.POLE);
               }
            }
         }
      }
      for (int u = -17; u <= -10; u++) {
         for (int v = -17; v <= -10; v++) {
            int half = 32 - (v + 17); // boards laid to fall towards the camp, half a block a row
            if (!(u >= -11 && v >= -12)) {
               c.set(u, half / 2, v, EdgeRuins.b(Math.floorMod(u, 3) == 0 ? Blocks.DARK_OAK_SLAB : Blocks.SPRUCE_SLAB).setValue(net.minecraft.world.level.block.SlabBlock.TYPE,
                     half % 2 == 0 ? net.minecraft.world.level.block.state.properties.SlabType.BOTTOM : net.minecraft.world.level.block.state.properties.SlabType.TOP));
            }
         }
      }
      c.set(-13, 13, -13, EdgeRuins.HANGING);
      c.set(-13, 14, -13, EdgeRuins.axis(EdgeRuins.BARE, Direction.Axis.X));
      c.set(-14, 14, -13, EdgeRuins.axis(EdgeRuins.BARE, Direction.Axis.X));
      c.box(10, 10, 2);
      c.box(11, 10, 1);
      c.barrel(10, 11, 1);
      c.rack(9, -8, true, 4);
      c.lamp(8, 12, Direction.WEST);
      c.lamp(-8, -8, Direction.EAST);
      c.bannerPole(1, 14);
      c.bannerPole(11, 14);
      c.bannerPole(-8, 6);
      c.stake(0, 17);
      c.stake(12, 16);

      c.post(0, 3);
      c.post(5, 10);
      c.post(-6, 9);
      c.post(-7, -5);
      c.post(-3, -11);
      c.post(6, -7);
      c.post(8, 0);
      c.post(-7, 1);
      c.post(8, 7);
   }

   /** A plank roof of low pitch in rings, over (u0..u1, v0..v1), its eave at dy. */
   static void roof(EdgeRuins c, int u0, int u1, int v0, int v1, int dy) {
      for (int ring = 0; ring * 2 <= u1 - u0; ring++) {
         for (int u = u0 + ring; u <= u1 - ring; u++) {
            for (int v = v0 + ring; v <= v1 - ring; v++) {
               boolean west = u == u0 + ring, east = u == u1 - ring, north = v == v0 + ring, south = v == v1 - ring;
               if (!west && !east && !north && !south) {
                  continue;
               }
               Direction in = west ? Direction.EAST : east ? Direction.WEST : north ? Direction.SOUTH : Direction.NORTH;
               boolean peak = u1 - u0 - 2 * ring <= 1;
               c.set(u, dy + ring, v, peak ? EdgeRuins.PLANK_SLAB : (ring == 0 ? EdgeRuins.PLANK_STAIRS : EdgeRuins.b(Blocks.DARK_OAK_STAIRS)).setValue(net.minecraft.world.level.block.StairBlock.FACING, in));
            }
         }
      }
   }
}
