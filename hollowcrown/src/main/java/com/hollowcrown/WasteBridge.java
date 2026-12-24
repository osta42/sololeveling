package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * The channel bridge: three arches on two heavy piers, level from bank to bank. The southern side span has lost its eastern
 * half; the road across is still five wide there and nine elsewhere. Every foot follows the land, so it also stands right
 * where the channel is not cut: then only the deck, its walls and its pylons show.
 */
final class WasteBridge {
   private static final Direction N = Direction.NORTH, E = Direction.EAST, S = Direction.SOUTH, W = Direction.WEST;
   private static final Block[] STONE = {Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.ANDESITE, Blocks.CRACKED_STONE_BRICKS};
   private static final Block[] FOOT = {Blocks.TUFF_BRICKS, Blocks.COBBLESTONE, Blocks.TUFF, Blocks.ANDESITE};
   private static final Block[] WAY = {Blocks.POLISHED_ANDESITE, Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.COBBLESTONE};
   /** The deck's middle line and half its width; from the middle, how far the deck, the main arch and the side arches go. */
   private static final int MID = -2, HALF = 4, LONG = 20;

   private WasteBridge() {
   }

   static void build(WasteMediumA b) {
      int deck = Math.max(b.ground(-6, -24), b.ground(-10, 24));
      for (int z = -LONG; z <= LONG; z++) {
         for (int i = -HALF; i <= HALF; i++) {
            column(b, i, z, deck);
         }
      }
      for (int s = -1; s <= 1; s += 2) {
         for (int z : new int[] {-6, 6}) {
            pier(b, s, z, deck);
         }
         parapet(b, s, deck);
      }
      ends(b, deck);
      // the lost half lies in the channel
      int bed = b.ground(MID + 4, 11);
      if (deck - bed > 3) {
         WasteWatch.rubble(b, MID + 5, 10, 5, 3.2, Blocks.STONE_BRICKS, Blocks.COBBLESTONE, Blocks.ANDESITE, Blocks.CRACKED_STONE_BRICKS);
         WasteWatch.rubble(b, MID + 9, 7, 3, 1.8, Blocks.COBBLESTONE, Blocks.STONE_BRICKS, Blocks.ANDESITE);
         for (int k = 0; k < 4; k++) {
            // a length of the arch ring, whole, where it landed
            int x = MID + 8 + k, z = 12, g = b.ground(x, z) + (k == 0 || k == 3 ? 1 : 2);
            b.put(x, g, z, Blocks.POLISHED_ANDESITE);
            b.put(x, g, z + 1, Blocks.STONE_BRICKS);
            b.put(x, g - 1, z, Blocks.POLISHED_ANDESITE);
         }
         b.chest(MID - 3, b.ground(MID - 3, -12) + 1, -12, S, "cache"); // under the northern side arch
      } else {
         b.chest(MID - 6, deck + 1, -6, E, "cache"); // in the refuge over the northern pier
      }
      b.drift(MID - 8, -6, 6, 4, 4, 2.2);
      b.drift(MID - 8, 6, 6, 4, 4, 2.4);
      b.drift(MID - 8, -15, 6, 4, 4, 1.6);
      b.drift(MID - 8, 16, 7, 4, 5, 1.8);
   }

   /** The underside of the arches at z, counted down from the deck; 0 where there is solid stone to the ground. */
   private static double vault(int z, int deck) {
      int a = Math.abs(z);
      if (a <= 4) {
         return 2 + 5.5 * (1 - Math.sqrt(1 - z * z / 22.0));
      }
      if (a >= 8 && a <= 13) {
         double t = (a - 10.5) / 3.1;
         return 2 + 4 * (1 - Math.sqrt(1 - t * t));
      }
      return 0;
   }

   /** The eastern half of the southern side span is gone, with a ragged edge that never reaches the middle line. */
   private static boolean gone(WasteMediumA b, int i, int z) {
      double edge = 1.4 + 1.5 * Math.abs(z - 10.5) / 3 + 0.7 * b.patch(i, 0, z, 2, 81);
      return z >= 8 && z <= 13 && i > Math.max(0.5, edge);
   }

   private static void column(WasteMediumA b, int i, int z, int deck) {
      int x = MID + i, g = b.ground(x, z), a = Math.abs(z);
      boolean face = Math.abs(i) == HALF;
      if (gone(b, i, z)) {
         return;
      }
      if (a > 14 && g >= deck) {
         // on the bank the land's own road goes on; only the bridge's kerbs mark it
         return;
      }
      double v = vault(z, deck);
      int low = v > 0 ? deck - (int) Math.floor(v) + 1 : g - 2;
      for (int h = Math.min(low, deck); h <= deck; h++) {
         boolean arch = v > 0 && h == low && face, pier = v == 0 && a < 8;
         if (h == deck) {
            b.put(x, h, z, face ? b.mix(x, h, z, STONE) : b.mix(x, h, z, WAY));
         } else if (arch || v > 0 && face && h == low + 1 && a % 2 == 0) {
            b.put(x, h, z, a % 2 == 0 ? Blocks.POLISHED_ANDESITE : Blocks.STONE_BRICKS);
         } else {
            b.put(x, h, z, h < deck - 6 || pier && h < deck - 4 ? b.mix(x, h, z, FOOT) : b.mix(x, h, z, STONE));
         }
      }
      if (v > 0) {
         for (int h = g + 1; h < low; h++) {
            if (Math.abs(i) < HALF) {
               b.put(x, h, z, WastePiece.AIR);
            }
         }
      }
      b.air(x, deck + 1, z, x, deck + 4, z);
   }

   /** A pier's pointed nose and, over it, a refuge at the side of the road. */
   private static void pier(WasteMediumA b, int side, int z, int deck) {
      for (int out = 1; out <= 4; out++) {
         for (int dz = -2; dz <= 2; dz++) {
            int x = MID + side * (HALF + out), a = Math.abs(dz), g = b.ground(x, z + dz);
            if (out + a <= 4 && a <= 1) {
               int top = deck - 4 - (out - 1);
               for (int h = g - 2; h <= top; h++) {
                  b.put(x, h, z + dz, b.mix(x, h, z + dz, FOOT));
               }
               if (top > g) {
                  b.put(x, top + 1, z + dz, WasteMediumA.stair(Blocks.TUFF_BRICK_STAIRS, side > 0 ? W : E, false));
               }
            }
            if (out <= 3 && a <= 1) {
               if (out < 3) {
                  b.put(x, deck, z + dz, b.mix(x, deck, z + dz, WAY));
                  b.air(x, deck + 1, z + dz, x, deck + 3, z + dz);
                  if (deck - 1 > g) {
                     b.put(x, deck - 1, z + dz, out == 1 ? b.mix(x, deck - 1, z + dz, STONE) : WasteMediumA.stair(Blocks.STONE_BRICK_STAIRS, side > 0 ? W : E, true));
                     if (out == 1) {
                        b.put(x, deck - 2, z + dz, WasteMediumA.stair(Blocks.STONE_BRICK_STAIRS, side > 0 ? W : E, true));
                     }
                  }
               } else {
                  b.put(x, deck, z + dz, b.mix(x, deck, z + dz, STONE));
                  b.put(x, deck + 1, z + dz, b.mix(x, deck + 1, z + dz, STONE));
                  if (!(side > 0 && z > 0)) {
                     b.put(x, deck + 2, z + dz, WasteMediumA.slab(Blocks.POLISHED_ANDESITE_SLAB, false));
                  }
                  b.foot(x, Math.min(g, deck - 1), z + dz, FOOT);
               }
            }
            if (out <= 3 && a == 2) {
               b.put(x, deck, z + dz, b.mix(x, deck, z + dz, STONE));
               b.put(x, deck + 1, z + dz, b.mix(x, deck + 1, z + dz, STONE));
               if (deck - 1 > g) {
                  b.put(x, deck - 1, z + dz, WasteMediumA.stair(Blocks.STONE_BRICK_STAIRS, dz > 0 ? N : S, true));
               }
            }
         }
      }
      // a post at the refuge's point
      int x = MID + side * (HALF + 3);
      if (side < 0 || z < 0) {
         b.put(x, deck + 2, z, Blocks.CHISELED_STONE_BRICKS);
         b.put(x, deck + 3, z, Blocks.STONE_BRICK_WALL);
         if (side == z / 6) {
            return;
         }
         b.put(x, deck + 4, z, Blocks.STONE_BRICK_WALL);
      }
   }

   /** Low walls along the deck, corbelled out over the face, worn through in places. */
   private static void parapet(WasteMediumA b, int side, int deck) {
      int x = MID + side * (HALF + 1);
      for (int z = -16; z <= 16; z++) {
         int a = Math.abs(z);
         if (a >= 4 && a <= 8 || gone(b, side * HALF, z) || b.trail(x, z) < 3) {
            continue;
         }
         double worn = b.patch(side * 3, 0, z, 3.6, 82);
         int g = b.ground(x, z);
         if (deck - 1 > g) {
            b.put(x, deck - 1, z, WasteMediumA.stair(Blocks.STONE_BRICK_STAIRS, side > 0 ? W : E, true));
         } else {
            b.foot(x, deck - 1, z, FOOT);
         }
         b.put(x, deck, z, b.mix(x, deck, z, STONE));
         if (worn < 0.42) {
            b.put(x, deck + 1, z, b.mix(x, deck + 1, z, STONE));
            if (worn < 0.15) {
               b.put(x, deck + 2, z, WasteMediumA.slab(Blocks.POLISHED_ANDESITE_SLAB, false));
            }
         }
      }
   }

   /** A pair of pylons at each end, beside the road wherever it bends; one keeps its height and its stone ring. */
   private static void ends(WasteMediumA b, int deck) {
      for (int end = -1; end <= 1; end += 2) {
         int z = end * 19;
         int way = 0;
         for (int x = -14; x <= 10; x++) {
            way = b.trail(x, z) < b.trail(way, z) ? x : way;
         }
         for (int side = -1; side <= 1; side += 2) {
            int cx = way + side * 7, top = deck + (end < 0 ? side < 0 ? 10 : 5 : side < 0 ? 7 : 2);
            for (int dx = -2; dx <= 2; dx++) {
               for (int dz = -2; dz <= 2; dz++) {
                  int m = Math.max(Math.abs(dx), Math.abs(dz)), x = cx + dx, pz = z + dz;
                  if (m == 2) {
                     b.foot(x, deck, pz, FOOT);
                     b.put(x, deck + 1, pz, WasteMediumA.stair(Blocks.STONE_BRICK_STAIRS, Math.abs(dx) == 2 ? dx < 0 ? E : W : dz < 0 ? S : N, false));
                  } else {
                     int t = top - (top < deck + 10 ? (int) Math.round(1.5 + 1.5 * b.patch(dx, 0, dz, 1.7, 83)) : 0);
                     b.foot(x, m == 1 && Math.abs(dx * dz) == 1 ? t - (top == deck + 10 ? 1 : 0) : t, pz, STONE);
                     if (t > deck + 4) {
                        b.put(x, deck + 3, pz, b.mix(x, deck + 3, pz, Blocks.POLISHED_ANDESITE));
                     }
                  }
               }
            }
            if (top == deck + 10) {
               for (int r = -2; r <= 2; r++) {
                  for (int h = 0; h <= 4; h++) {
                     if (Math.max(Math.abs(r), Math.abs(h - 2)) == 2 && Math.abs(r) + Math.abs(h - 2) < 4) {
                        b.put(cx + r, top + 1 + h, z, Blocks.POLISHED_DEEPSLATE);
                     }
                  }
               }
            }
         }
      }
   }
}
