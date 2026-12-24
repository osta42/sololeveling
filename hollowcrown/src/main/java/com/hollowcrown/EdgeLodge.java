package com.hollowcrown;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * `frost-ember-edge`: a hunting lodge, low and strong, log on a stone footing under one long slate roof, its chimney at one
 * end. The porch stands out beside the waygate with a great beast's skull on its gable. A palisade shelters the chimney side only.
 */
final class EdgeLodge {
   private static final int U0 = -5, U1 = 11, BACK = -16, FRONT = -11, PORCH = 6;
   private static final Block SLATE = Blocks.DEEPSLATE_TILE_STAIRS, EAVE = Blocks.DARK_OAK_STAIRS;

   private EdgeLodge() {
   }

   static void draw(EdgeCamps c) {
      c.worn(1, 4, 9, 9);
      c.worn(8, -4, 6, 4);
      c.worn(-9, 0, 5, 6);
      c.waygate();
      c.hearth(6);
      int lift = c.lie(PORCH, FRONT + 3);
      lodge(c, lift);
      porch(c, lift);
      chimney(c, lift);
      rooms(c, lift);
      palisade(c);
      yard(c);

      c.guard(0, 9);
      c.guard(6, -5);
      c.guard(-9, -6);
      c.guard(-9, 4);
      c.guard(10, 0);
      c.guard(-6, 8);
      c.guard(6, 8);
      c.guard(-5, -7);
      c.guard(9, 6);
   }

   private static BlockState stone(EdgeCamps c, int u, int dy, int v) {
      int h = c.hash(u, dy, v) % 8;
      return h < 4 ? EdgeCamps.RUBBLE : h < 6 ? EdgeCamps.b(Blocks.COBBLESTONE) : h < 7 ? EdgeCamps.BRICKS : EdgeCamps.CRACKED;
   }

   private static void lodge(EdgeCamps c, int f) {
      for (int u = U0; u <= U1; u++) {
         for (int v = BACK; v <= FRONT; v++) {
            boolean end = u == U0 || u == U1, side = v == BACK || v == FRONT;
            c.footing(u, v, f + 1, stone(c, u, 0, v));
            c.sweep(u, u, v, v);
            c.set(u, f + 1, v, end || side ? stone(c, u, 1, v) : (u & 3) == 0 ? EdgeCamps.PLANKS : EdgeCamps.OLD_PLANKS);
            for (int dy = 2; dy <= 6; dy++) {
               c.set(u, f + dy, v, EdgeCamps.AIR);
            }
            if (end || side) {
               c.set(u, f + 2, v, stone(c, u, 2, v));
               // round logs above, the corners notched past each other
               for (int dy = 3; dy <= 4; dy++) {
                  c.set(u, f + dy, v, end && side ? EdgeCamps.LOG : EdgeCamps.along(dy == 3 ? EdgeCamps.LOG : EdgeCamps.BARE, side));
               }
            }
         }
      }
      for (int v : new int[] {BACK, FRONT}) {
         c.set(U0 - 1, f + 3, v, EdgeCamps.along(EdgeCamps.LOG, true));
         c.set(U1 + 1, f + 3, v, EdgeCamps.along(EdgeCamps.LOG, true));
      }
      // the roof: eaves a block out all round, slate on a timber edge, a mended strip of boards
      for (int u = U0 - 1; u <= U1 + 1; u++) {
         for (int k = 0; k < 4; k++) {
            boolean verge = u == U0 - 1 || u == U1 + 1, mended = k > 0 && (u == 0 && k < 3 || u == 1 && k == 1);
            Block tile = verge || k == 0 ? EAVE : mended ? Blocks.SPRUCE_STAIRS : c.patch(u, k * 3, 2.0, 501) > 0.35 ? Blocks.COBBLED_DEEPSLATE_STAIRS : SLATE;
            c.set(u, f + 4 + k, FRONT + 1 - k, EdgeCamps.stair(tile, 0, -1));
            c.set(u, f + 4 + k, BACK - 1 + k, EdgeCamps.stair(tile, 0, 1));
            if (u == U0 || u == U1) {
               for (int dy = 5; dy < 4 + k; dy++) {
                  c.set(u, f + dy, FRONT + 1 - k, EdgeCamps.along(EdgeCamps.LOG, false));
                  c.set(u, f + dy, BACK - 1 + k, EdgeCamps.along(EdgeCamps.LOG, false));
               }
            }
         }
         // the ridge capped
         if (u % 3 != 0) {
            c.set(u, f + 8, FRONT - 2, EdgeCamps.b(Blocks.DEEPSLATE_TILE_SLAB));
            c.set(u, f + 8, FRONT - 3, EdgeCamps.b(Blocks.DEEPSLATE_TILE_SLAB));
         }
      }
      // tie beams inside, one every four
      for (int u = U0 + 3; u < U1; u += 4) {
         for (int v = BACK + 1; v < FRONT; v++) {
            c.set(u, f + 5, v, EdgeCamps.along(EdgeCamps.BARE, false));
         }
      }
      // windows: a barred slit with its shutters
      for (int u : new int[] {-2, 1}) {
         c.set(u, f + 3, FRONT, EdgeCamps.BARS);
         c.set(u - 1, f + 3, FRONT + 1, EdgeCamps.board(Blocks.SPRUCE_TRAPDOOR, 0, -1));
         c.set(u + 1, f + 3, FRONT + 1, EdgeCamps.board(Blocks.SPRUCE_TRAPDOOR, 0, -1));
      }
      c.set(U1, f + 3, -13, EdgeCamps.BARS);
      c.set(U1, f + 3, -14, EdgeCamps.BARS);
      // the way in under the porch, and a back door that hangs open
      for (int dy = 2; dy <= 3; dy++) {
         for (int u = PORCH - 1; u <= PORCH + 1; u++) {
            c.set(u, f + dy, FRONT, EdgeCamps.AIR);
         }
      }
      c.set(PORCH - 2, f + 2, FRONT, EdgeCamps.LOG);
      c.set(PORCH + 2, f + 2, FRONT, EdgeCamps.LOG);
   }

   private static void porch(EdgeCamps c, int f) {
      for (int u = PORCH - 3; u <= PORCH + 3; u++) {
         for (int v = FRONT + 1; v <= FRONT + 3; v++) {
            boolean rim = Math.abs(u - PORCH) == 3 || v == FRONT + 3;
            c.footing(u, v, f + 1, stone(c, u, 0, v));
            c.sweep(u, u, v, v);
            c.set(u, f + 1, v, rim ? stone(c, u, 1, v) : EdgeCamps.OLD_PLANKS);
            for (int dy = 2; dy <= 4; dy++) {
               c.set(u, f + dy, v, EdgeCamps.AIR);
            }
         }
      }
      int face = FRONT + 3;
      for (int du = -1; du <= 1; du++) {
         c.footing(PORCH + du, face + 1, f + 1, stone(c, du, 0, 9));
         c.set(PORCH + du, f + 1, face + 1, EdgeCamps.stair(Blocks.COBBLED_DEEPSLATE_STAIRS, 0, -1));
         c.sweep(PORCH + du, PORCH + du, face + 1, face + 2);
      }
      // two thick posts each side on the stone, a beam, the gable over it
      for (int s = -1; s <= 1; s += 2) {
         for (int dy = 2; dy <= 4; dy++) {
            c.set(PORCH + 3 * s, f + dy, face, EdgeCamps.LOG);
         }
         c.set(PORCH + 2 * s, f + 4, face, EdgeCamps.over(EdgeCamps.stair(EAVE, s, 0)));
         c.set(PORCH + 2 * s, f + 2, face, EdgeCamps.POLE);
         c.stakes.add(c.at(PORCH + 2 * s, f + 3, face));
         c.set(PORCH + 3 * s, f + 2, face - 1, EdgeCamps.POLE);
         c.set(PORCH + 3 * s, f + 2, face - 2, EdgeCamps.POLE);
         c.wallBanners.add(c.at(PORCH + 3 * s, f + 4, face + 1));
      }
      for (int v = FRONT - 2; v <= face + 1; v++) {
         for (int k = 0; k <= 4; k++) {
            boolean verge = v == face + 1;
            for (int s = -1; s <= 1; s += 2) {
               int u = PORCH + s * (4 - k), y = f + 4 + k;
               // behind the wall only what stands clear of the long roof
               if (v <= FRONT + 1 && y <= f + 4 + (FRONT + 1 - v) || k == 0 && v < FRONT + 1) {
                  continue;
               }
               c.set(u, y, v, k == 4 ? EdgeCamps.b(verge ? Blocks.DARK_OAK_SLAB : Blocks.DEEPSLATE_TILE_SLAB) : EdgeCamps.stair(verge ? EAVE : SLATE, -s, 0));
            }
         }
         if (v >= FRONT - 1) {
            c.set(PORCH, f + 7, v, EdgeCamps.along(EdgeCamps.LOG, false));
         }
      }
      for (int du = -2; du <= 2; du++) {
         c.set(PORCH + du, f + 5, face, EdgeCamps.along(EdgeCamps.LOG, true));
         if (Math.abs(du) <= 1) {
            c.set(PORCH + du, f + 6, face, EdgeCamps.OLD_PLANKS);
         }
      }
      c.set(PORCH, f + 5, face - 1, EdgeCamps.along(EdgeCamps.LOG, false));
      c.set(PORCH, f + 4, face - 1, EdgeCamps.HANGING);
      skull(c, f, face + 1);
   }

   /** The trophy: a beast's long skull nailed to the gable, weathered grey, its antlers wider than the porch. */
   private static void skull(EdgeCamps c, int f, int v) {
      BlockState bone = EdgeCamps.b(Blocks.DIORITE), pale = EdgeCamps.b(Blocks.CALCITE), horn = EdgeCamps.b(Blocks.BIRCH_FENCE);
      for (int s = -1; s <= 1; s += 2) {
         c.set(PORCH + s, f + 8, v, EdgeCamps.stair(Blocks.DIORITE_STAIRS, -s, 0));
         // the eye is a hole: the dark timber shows through it
         c.set(PORCH + s, f + 7, v, EdgeCamps.AIR);
         c.set(PORCH + 2 * s, f + 7, v, EdgeCamps.over(EdgeCamps.stair(Blocks.DIORITE_STAIRS, -s, 0)));
         c.set(PORCH + 2 * s, f + 8, v, EdgeCamps.b(Blocks.DIORITE_SLAB));
         c.set(PORCH + s, f + 6, v, bone);
         c.set(PORCH + s, f + 5, v, EdgeCamps.over(EdgeCamps.stair(Blocks.DIORITE_STAIRS, -s, 0)));
         int[][] tines = {{2, 9}, {3, 9}, {3, 10}, {4, 10}, {4, 11}, {4, 12}, {5, 10}, {5, 11}, {3, 11}};
         c.set(PORCH + 2 * s, f + 8, v, bone);
         for (int[] t : tines) {
            c.set(PORCH + t[0] * s, f + t[1], v, horn);
         }
      }
      c.set(PORCH, f + 8, v, pale);
      c.set(PORCH, f + 7, v, bone);
      c.set(PORCH, f + 6, v, pale);
      c.set(PORCH, f + 5, v, bone);
      c.set(PORCH, f + 4, v, EdgeCamps.b(Blocks.DIORITE_WALL));
      // the timber behind the eyes
      for (int du = -1; du <= 1; du++) {
         c.set(PORCH + du, f + 7, v - 1, EdgeCamps.LOG);
      }
   }

   private static void chimney(EdgeCamps c, int f) {
      for (int dy = 0; dy <= 11; dy++) {
         for (int v = -15; v <= -12; v++) {
            for (int u = U0 - 2; u <= U0 - 1; u++) {
               boolean outer = v == -15 || v == -12;
               if (dy > 5 && outer) {
                  continue;
               }
               if (dy == 0) {
                  c.footing(u, v, f + 1, stone(c, u, 0, v));
               } else if (dy == 5 && outer) {
                  c.set(u, f + dy, v, EdgeCamps.stair(Blocks.COBBLED_DEEPSLATE_STAIRS, 0, v == -15 ? 1 : -1));
               } else {
                  c.set(u, f + dy, v, dy == 11 ? EdgeCamps.b(Blocks.COBBLED_DEEPSLATE_SLAB) : dy == 10 ? EdgeCamps.BRICKS : stone(c, u, dy, v));
               }
            }
         }
      }
      // the fireplace, let into the end wall
      for (int v = -14; v <= -13; v++) {
         for (int dy = 2; dy <= 3; dy++) {
            c.set(U0, f + dy, v, EdgeCamps.AIR);
         }
         c.set(U0, f + 1, v, EdgeCamps.RUBBLE);
         c.set(U0, f + 2, v, v == -14 ? CampBuild.COLD_HEARTH : EdgeCamps.AIR);
         c.set(U0, f + 4, v, stone(c, U0, 4, v));
      }
      c.set(U0, f + 3, -15, stone(c, U0, 3, -15));
      c.set(U0, f + 3, -12, stone(c, U0, 3, -12));
   }

   private static void rooms(EdgeCamps c, int f) {
      // bunks against the back wall, a long table, the smith's corner, hides on the floor
      for (int u : new int[] {-3, 0}) {
         c.set(u, f + 2, -15, EdgeCamps.b(Blocks.SPRUCE_SLAB));
         c.set(u + 1, f + 2, -15, EdgeCamps.b(Blocks.SPRUCE_SLAB));
         c.set(u, f + 3, -15, EdgeCamps.b(Blocks.LIGHT_GRAY_CARPET));
         c.set(u + 1, f + 3, -15, EdgeCamps.b(Blocks.BROWN_CARPET));
      }
      for (int u = -3; u <= 0; u++) {
         c.set(u, f + 2, -12, u == -3 || u == 0 ? EdgeCamps.over(EdgeCamps.stair(Blocks.SPRUCE_STAIRS, u == 0 ? -1 : 1, 0)) : EdgeCamps.topSlab(Blocks.SPRUCE_SLAB));
      }
      c.set(-2, f + 3, -12, EdgeCamps.b(Blocks.WHITE_CANDLE));
      c.set(10, f + 2, -15, EdgeCamps.b(Blocks.SMITHING_TABLE));
      c.set(9, f + 2, -15, EdgeCamps.b(Blocks.FLETCHING_TABLE));
      c.set(10, f + 2, -12, EdgeCamps.BARREL);
      c.set(10, f + 3, -12, EdgeCamps.BARREL);
      c.set(9, f + 2, -12, EdgeCamps.BARREL);
      for (int u = 3; u <= 5; u++) {
         c.set(u, f + 2, -14, EdgeCamps.b(u == 4 ? Blocks.BROWN_CARPET : Blocks.GRAY_CARPET));
         c.set(u, f + 2, -13, EdgeCamps.b(Blocks.BROWN_CARPET));
      }
      c.set(6, f + 4, -13, EdgeCamps.HANGING);
      c.set(-2, f + 4, -14, EdgeCamps.HANGING);
   }

   /** One side only: from the chimney out round the yard's left edge, ending where it was broken off. */
   private static void palisade(EdgeCamps c) {
      int[][] line = {{-8, -16}, {-12, -14}, {-15, -10}, {-16, -4}, {-16, 3}, {-14, 9}};
      for (int i = 1; i < line.length; i++) {
         int[] a = line[i - 1], b = line[i];
         int n = Math.max(Math.abs(b[0] - a[0]), Math.abs(b[1] - a[1]));
         for (int k = 0; k < n; k++) {
            int u = (int) Math.round(a[0] + (b[0] - a[0]) * k / (double) n), v = (int) Math.round(a[1] + (b[1] - a[1]) * k / (double) n);
            boolean last = i == line.length - 1;
            int h = c.hash(u, 0, v), high = last ? Math.max(1, 4 - k * 2 / 3 - h % 2) : 4 + (h % 5 == 0 ? 1 : h % 5 == 1 ? -1 : 0);
            BlockState log = c.patch(u, v, 4.0, 520) > 0.25 ? EdgeCamps.BARE : h % 6 == 0 ? EdgeCamps.SPRUCE : EdgeCamps.LOG;
            for (int dy = 0; dy <= high; dy++) {
               c.put(u, dy, v, log);
            }
            if (!last || k < 2) {
               c.put(u, high + 1, v, EdgeCamps.POLE);
            }
         }
      }
      // a fighting step behind it, stores and firewood in its shelter
      int y = c.lie(-14, -3);
      for (int v = -6; v <= 1; v++) {
         c.set(-15, y + 2, v, EdgeCamps.topSlab(Blocks.SPRUCE_SLAB));
         c.set(-14, y + 2, v, EdgeCamps.topSlab(Blocks.SPRUCE_SLAB));
         if (v == -6 || v == -2 || v == 1) {
            for (int dy = c.lie(-14, v) + 1; dy <= y + 1; dy++) {
               c.set(-14, dy, v, EdgeCamps.POLE);
            }
         }
      }
      c.set(-14, y + 1, 3, EdgeCamps.stair(Blocks.SPRUCE_STAIRS, 0, -1));
      c.set(-15, y + 1, 3, EdgeCamps.stair(Blocks.SPRUCE_STAIRS, 0, -1));
      c.set(-14, y + 1, 2, EdgeCamps.OLD_PLANKS);
      c.set(-15, y + 1, 2, EdgeCamps.OLD_PLANKS);
      c.set(-14, y + 2, 2, EdgeCamps.stair(Blocks.SPRUCE_STAIRS, 0, -1));
      c.set(-15, y + 2, 2, EdgeCamps.stair(Blocks.SPRUCE_STAIRS, 0, -1));
      c.stores(new int[] {-13, -10, 2}, new int[] {-12, -11, 1}, new int[] {-13, -9, 1});
   }

   private static void yard(EdgeCamps c) {
      // the woodpile under its own low roof at the lodge's other end
      int f = c.lie(14, -13);
      for (int v = -15; v <= -11; v++) {
         for (int u = 14; u <= 15; u++) {
            c.footing(u, v, f + 1, EdgeCamps.RUBBLE);
            for (int dy = 1; dy <= (v == -11 ? 1 : 2); dy++) {
               c.set(u, f + dy, v, EdgeCamps.along((c.hash(u, dy, v) & 1) == 0 ? EdgeCamps.SPRUCE : EdgeCamps.LOG, true));
            }
         }
         c.set(14, f + 4, v, EdgeCamps.topSlab(Blocks.DARK_OAK_SLAB));
         c.set(15, f + 4, v, EdgeCamps.b(Blocks.DARK_OAK_SLAB));
         c.set(16, f + 3, v, EdgeCamps.topSlab(Blocks.DARK_OAK_SLAB));
      }
      for (int v : new int[] {-15, -11}) {
         for (int dy = c.lie(16, v) + 1; dy <= f + 2; dy++) {
            c.set(16, dy, v, EdgeCamps.POLE);
         }
         for (int dy = 2; dy <= 3; dy++) {
            c.set(14, f + dy, v, dy == 2 && v == -15 ? EdgeCamps.LOG : EdgeCamps.POLE);
         }
      }
      // hides stretched on frames
      frame(c, 14, -4, false, Blocks.SANDSTONE_WALL);
      frame(c, 15, 3, false, Blocks.GRANITE_WALL);
      // the chopping block
      c.put(11, 1, -6, EdgeCamps.SPRUCE);
      c.put(12, 1, -7, EdgeCamps.along(EdgeCamps.SPRUCE, true));
      c.cart(11, 13, 1, 0);
      c.lamp(-5, 13, 1, 0, 4);
      c.bannerPole(-9, 13, 4);
      c.boulder(16, 11, 1.4, 530);
   }

   private static void frame(EdgeCamps c, int u, int v, boolean along, Block hide) {
      int y = c.lie(u, v);
      for (int k = 0; k <= 3; k++) {
         for (int dy = 1; dy <= 4; dy++) {
            int x = u + (along ? k : 0), z = v + (along ? 0 : k);
            boolean post = k == 0 || k == 3;
            BlockState s = post ? EdgeCamps.POLE : dy == 4 ? EdgeCamps.POLE : dy == 1 ? null : EdgeCamps.sheet(hide, along);
            c.set(x, y + dy, z, s);
         }
         if (k == 0 || k == 3) {
            c.footing(u + (along ? k : 0), v + (along ? 0 : k), y + 1, EdgeCamps.TUFF);
         }
      }
   }
}
