package com.hollowcrown;

import static com.hollowcrown.WasteUnderKit.FLOOR;
import static com.hollowcrown.WasteUnderKit.ROOF;
import static com.hollowcrown.WasteUnderKit.WATER;
import static com.hollowcrown.WasteUnderKit.slab;
import static com.hollowcrown.WasteUnderKit.step;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * drowned-stair: a broad stair with half its vault fallen in, down to a flooded crypt. A vaulted nave under water to the
 * knee, a causeway with gaps, a deep basin under the hole where daylight falls in, a tomb in the apse, and a dry bone room.
 */
final class WasteUnderStair {
   /** The dry floor's top block. */
   private static final int F = -14;
   private static final int STAIR = 1, LANDING = 2, NAVE = 3, APSE = 4, BONES = 5, SKY = 6;
   private static final int[] COLUMNS = {-6, -1, 4, 9};
   static final int[][] GUARDS = {{-13, F + 1, -5}, {-3, F + 1, -5}, {11, F + 1, -5}, {0, F + 1, 11}};

   private WasteUnderStair() {
   }

   static void build(WasteUnderKit k) {
      // the stair: 15 steps down to the north, open to the sky for the first nine
      for (int i = 0; i <= 14; i++) {
         k.box(STAIR, -15, -i + 1, 15 - i, -11, i <= 8 ? 3 : -i + 6, 15 - i);
      }
      k.box(LANDING, -16, F + 1, -9, -11, F + 6, 0);
      k.box(LANDING, -13, F + 7, -8, -12, F + 7, -1);
      k.box(NAVE, -10, F + 1, -6, -10, F + 4, -4);
      k.dig(NAVE, -10, F + 5, -5);
      for (int x = -9; x <= 11; x++) {
         for (int z = -13; z <= 3; z++) {
            int d = Math.abs(z + 5), up = d <= 2 ? 10 : d == 3 ? 9 : d == 4 ? 6 : d == 8 ? 5 : 6;
            if (column(x)) {
               up -= d <= 3 ? 1 : d == 4 ? 0 : 1;
            } else if (d == 4) {
               up = column(x - 1) || column(x + 1) ? 6 : 7;
            }
            k.box(NAVE, x, F, z, x, F + up, z);
         }
      }
      // the basin
      for (int x = 3; x <= 9; x++) {
         for (int z = -8; z <= -2; z++) {
            if (Math.abs(x - 6) + Math.abs(z + 5) <= 5) {
               k.box(NAVE, x, F - 3, z, x, F, z);
            }
         }
      }
      // the hole in the vault above it
      for (int y = F + 11; y <= 2; y++) {
         for (int x = 3; x <= 9; x++) {
            for (int z = -8; z <= -2; z++) {
               double r = 2.5 + (y + 4) * 0.12 + 0.7 * k.patch(x * 5, y, z * 5, 4);
               if (Math.hypot(x - 6, z + 5) <= r) {
                  k.dig(SKY, x, y, z);
               }
            }
         }
      }
      for (int x = 12; x <= 17; x++) {
         for (int z = -11; z <= 1; z++) {
            double r = Math.hypot(x - 11, z + 5);
            if (r <= 6.4) {
               k.box(APSE, x, F + 1, z, x, F + (r < 2.5 ? 9 : r < 4.3 ? 8 : r < 5.5 ? 7 : 5), z);
            }
         }
      }
      k.box(BONES, 1, F + 1, 4, 3, F + 3, 6);
      for (int x = -3; x <= 7; x++) {
         for (int z = 7; z <= 15; z++) {
            int edge = Math.min(Math.min(x + 3, 7 - x), Math.min(z - 7, 15 - z));
            k.box(BONES, x, F + 1, z, x, F + (edge == 0 ? 4 : edge == 1 ? 5 : 6), z);
         }
      }
      k.line((room, x, y, z, face) -> paint(k, room, x, y, z, face));
      stairs(k);
      nave(k);
      apse(k);
      bones(k);
      above(k);
   }

   private static boolean column(int x) {
      for (int c : COLUMNS) {
         if (c == x) {
            return true;
         }
      }
      return false;
   }

   private static BlockState paint(WasteUnderKit k, int room, int x, int y, int z, int face) {
      double wear = k.patch(x, y, z, 5);
      Block b;
      if (room == SKY) {
         b = y >= k.top(x, z) - 1 ? Blocks.TUFF : wear > 0.1 ? Blocks.TUFF : Blocks.ANDESITE;
      } else if (room == BONES) {
         b = face == FLOOR ? (wear > 0.2 ? Blocks.TUFF : Blocks.POLISHED_TUFF) : face == ROOF ? Blocks.DEEPSLATE_BRICKS : Blocks.TUFF_BRICKS;
      } else if (face == FLOOR) {
         boolean seam = Math.floorMod(x, 4) == 0 || Math.floorMod(z, 4) == 1;
         b = y < F ? (wear > 0.15 ? Blocks.GRAVEL : wear < -0.3 ? Blocks.CLAY : Blocks.DEEPSLATE_TILES) : seam ? Blocks.POLISHED_DEEPSLATE : wear > 0.35 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES;
      } else if (face == ROOF) {
         b = room == NAVE && column(x) || room == LANDING && (z == -1 || z == -8) ? Blocks.POLISHED_DEEPSLATE : wear > 0.4 ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.DEEPSLATE_BRICKS;
      } else {
         // dark and slimed up to the water's old height, then a pale course, then the bricks
         int h = room == STAIR ? 4 : y - F;
         b = h <= 0 ? Blocks.COBBLED_DEEPSLATE : h == 1 ? (wear > 0 ? Blocks.COBBLED_DEEPSLATE : Blocks.DEEPSLATE_BRICKS) : h == 2 ? Blocks.CHISELED_TUFF_BRICKS
               : wear > 0.38 ? Blocks.TUFF : Blocks.TUFF_BRICKS;
      }
      return b.defaultBlockState();
   }

   private static void stairs(WasteUnderKit k) {
      for (int i = 0; i <= 14; i++) {
         int z = 15 - i;
         for (int x = -15; x <= -11; x++) {
            boolean worn = k.hash(x, -i, z) % 9 == 0;
            k.set(x, -i, z, worn ? slab(Blocks.COBBLED_DEEPSLATE_SLAB, false) : step(x == -15 || x == -11 ? Blocks.POLISHED_DEEPSLATE_STAIRS : Blocks.DEEPSLATE_BRICK_STAIRS, Direction.SOUTH));
            k.set(x, -i - 1, z, Blocks.COBBLED_DEEPSLATE);
         }
      }
      // the fallen vault: a heap on the west side, with a way past on the east
      int[][] heap = {{5, 2, 1, 0}, {6, 3, 2, 0}, {7, 4, 3, 1}, {8, 4, 3, 2}, {9, 3, 2, 1}, {10, 2, 1, 0}, {11, 1, 0, 0}};
      for (int[] row : heap) {
         int i = row[0], z = 15 - i;
         for (int c = 0; c < 3; c++) {
            for (int h = 1; h <= row[c + 1]; h++) {
               int x = -15 + c, y = -i + h;
               Block b = k.hash(x, y, z) % 3 == 0 ? Blocks.TUFF_BRICKS : k.hash(x, y, z) % 3 == 1 ? Blocks.COBBLED_DEEPSLATE : Blocks.DEEPSLATE_BRICKS;
               k.set(x, y, z, h == row[c + 1] && c > 0 ? slab(Blocks.COBBLED_DEEPSLATE_SLAB, false) : b.defaultBlockState());
            }
         }
      }
      k.set(-11, F + 4, 1, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.WEST));
      // the landing: a dead brazier, a lit lamp, benches of stone, a jar or two left with the dead
      k.hang(-13, F + 8, -5, 2, true);
      k.set(-16, F + 4, -2, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.EAST));
      k.set(-14, F + 4, -9, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.SOUTH));
      k.set(-15, -1, 7, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.EAST));
      k.fill(-16, F + 1, -8, -16, F + 1, -3, slab(Blocks.POLISHED_DEEPSLATE_SLAB, false));
      k.set(-16, F + 1, -9, Blocks.CHISELED_DEEPSLATE);
      k.set(-16, F + 2, -9, Blocks.SKELETON_SKULL);
      k.chest(-14, F + 1, -9, Direction.SOUTH, "cache");
      k.set(-13, F + 1, -9, Blocks.DECORATED_POT);
      k.set(-11, F + 1, -9, Blocks.DECORATED_POT);
      for (int s = -1; s <= 1; s += 2) {
         k.fill(-11, F + 1, -5 + 2 * s, -11, F + 4, -5 + 2 * s, WasteUnderKit.along(Blocks.POLISHED_BASALT, Direction.Axis.Y));
         k.set(-11, F + 5, -5 + 2 * s, WasteUnderKit.bracket(Blocks.POLISHED_DEEPSLATE_STAIRS, s < 0 ? Direction.NORTH : Direction.SOUTH));
      }
      k.set(-11, F + 5, -5, Blocks.CHISELED_DEEPSLATE);
   }

   private static void nave(WasteUnderKit k) {
      for (int x = -9; x <= 11; x++) {
         for (int z = -13; z <= 3; z++) {
            for (int y = F - 3; y <= F; y++) {
               if (k.dug(x, y, z)) {
                  k.set(x, y, z, WATER);
               }
            }
         }
      }
      for (int c : COLUMNS) {
         for (int z : new int[] {-9, -1}) {
            k.set(c, F, z, Blocks.POLISHED_DEEPSLATE);
            k.set(c, F + 1, z, Blocks.CHISELED_DEEPSLATE);
            k.fill(c, F + 2, z, c, F + 5, z, WasteUnderKit.along(Blocks.POLISHED_BASALT, Direction.Axis.Y));
            k.set(c, F + 6, z, Blocks.CHISELED_DEEPSLATE);
            // feet and spreading heads
            k.set(c - 1, F, z, Blocks.POLISHED_DEEPSLATE);
            k.set(c + 1, F, z, Blocks.POLISHED_DEEPSLATE);
            k.set(c - 1, F + 6, z, WasteUnderKit.bracket(Blocks.POLISHED_DEEPSLATE_STAIRS, Direction.EAST));
            k.set(c + 1, F + 6, z, WasteUnderKit.bracket(Blocks.POLISHED_DEEPSLATE_STAIRS, Direction.WEST));
            int in = z == -9 ? 1 : -1;
            k.set(c, F + 7, z + in, WasteUnderKit.bracket(Blocks.POLISHED_DEEPSLATE_STAIRS, z == -9 ? Direction.NORTH : Direction.SOUTH));
         }
      }
      // the causeway: whole at the door, then broken stones, round both sides of the basin
      for (int x = -9; x <= 11; x++) {
         for (int z = -6; z <= -4; z++) {
            boolean gap = x >= -5 && x <= -4 && z != -6 || x == 0 && z == -6 || x == 1;
            if (x <= 2 && !gap || x >= 10) {
               k.set(x, F, z, z == -5 ? Blocks.POLISHED_TUFF : Blocks.TUFF_BRICKS);
            }
         }
      }
      for (int[] s : new int[][] {{4, -5}, {6, -5}, {8, -5}}) {
         k.fill(s[0], F - 3, s[1], s[0], F - 1, s[1], Blocks.TUFF_BRICKS);
         k.set(s[0], F, s[1], Blocks.CHISELED_TUFF);
      }
      k.pickles(5, F - 3, -7, 4);
      k.pickles(7, F - 3, -3, 4);
      k.pickles(8, F - 3, -6, 3);
      k.pickles(4, F - 3, -4, 3);
      // what fell from the vault lies in the basin and at its edge
      k.fill(6, F - 3, -8, 7, F - 3, -7, Blocks.TUFF_BRICKS);
      k.set(9, F, -2, Blocks.COBBLED_DEEPSLATE);
      k.set(10, F, -3, slab(Blocks.COBBLED_DEEPSLATE_SLAB, false).setValue(net.minecraft.world.level.block.SlabBlock.WATERLOGGED, true));
      k.set(2, F, -8, Blocks.TUFF_BRICKS);
      // tombs in the aisles, between the columns
      tomb(k, -4, -12, false);
      tomb(k, 1, -12, true);
      tomb(k, 6, -12, false);
      tomb(k, -4, 2, true);
      tomb(k, 6, 2, false);
      // a lamp under every other rib; the rest are bare chains
      k.hang(-6, F + 10, -5, 2, true);
      k.hang(-1, F + 10, -5, 3, true);
      for (int x : new int[] {-3, 2, 7}) {
         k.set(x, F + 4, -13, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.SOUTH));
         if (x != 2) {
            k.set(x, F + 4, 3, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.NORTH));
         }
      }
      k.hang(9, F + 10, -5, 1, true);
      k.set(-9, F + 3, -12, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.EAST));
      k.set(11, F + 4, -13, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.SOUTH));
      k.set(-8, F + 3, 3, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.NORTH));
      k.set(4, F + 4, 3, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.NORTH));
   }

   /** A stone coffin on a plinth out of the water, 3 long; an open one has its lid slid off and a skull in it. */
   private static void tomb(WasteUnderKit k, int x, int z, boolean open) {
      for (int dx = -1; dx <= 1; dx++) {
         k.set(x + dx, F, z, Blocks.POLISHED_DEEPSLATE);
         k.set(x + dx, F + 1, z, dx == 0 ? Blocks.CHISELED_TUFF_BRICKS : Blocks.POLISHED_TUFF);
         if (!open || dx == 1) {
            k.set(x + dx, F + 2, z, slab(Blocks.POLISHED_TUFF_SLAB, false));
         }
      }
      if (open) {
         k.set(x - 1, F + 1, z, step(Blocks.POLISHED_TUFF_STAIRS, Direction.WEST));
         k.set(x, F + 1, z, slab(Blocks.POLISHED_TUFF_SLAB, false));
         int in = z < -5 ? 1 : -1;
         k.set(x, F, z + in, Blocks.POLISHED_TUFF);
         k.set(x - 1, F, z + in, slab(Blocks.POLISHED_TUFF_SLAB, false).setValue(net.minecraft.world.level.block.SlabBlock.WATERLOGGED, true));
      }
   }

   private static void apse(WasteUnderKit k) {
      // two steps up to the great tomb
      for (int x = 13; x <= 17; x++) {
         for (int z = -10; z <= 0; z++) {
            if (!k.dug(x, F + 1, z)) {
               continue;
            }
            boolean front = x == 13;
            k.set(x, F + 1, z, front && Math.abs(z + 5) <= 2 ? step(Blocks.POLISHED_DEEPSLATE_STAIRS, Direction.EAST) : Blocks.POLISHED_DEEPSLATE.defaultBlockState());
         }
      }
      for (int z = -6; z <= -4; z++) {
         k.set(15, F + 2, z, z == -5 ? Blocks.CHISELED_TUFF_BRICKS : Blocks.POLISHED_TUFF);
         k.set(15, F + 3, z, slab(Blocks.POLISHED_TUFF_SLAB, false));
      }
      k.hang(14, F + 9, -5, 1, true);
      // the figure on the lid, and a broken guardian either side
      k.chest(17, F + 2, -5, Direction.WEST, "vault");
      for (int s = -1; s <= 1; s += 2) {
         int z = -5 + 3 * s;
         k.set(16, F + 2, z, Blocks.CHISELED_DEEPSLATE);
         k.set(16, F + 3, z, Blocks.POLISHED_TUFF);
         k.set(16, F + 4, z, s < 0 ? Blocks.TUFF_BRICK_WALL : Blocks.POLISHED_TUFF);
         if (s > 0) {
            k.set(16, F + 5, z, WasteUnderKit.LAMP);
         } else {
            k.set(14, F + 2, z, WasteUnderKit.LAMP);
         }
      }
   }

   private static void bones(WasteUnderKit k) {
      // the dead stacked to the roof along the long sides, skulls in the gaps
      for (int x = -3; x <= 7; x++) {
         for (int z = 8; z <= 15; z++) {
            boolean stack = x == -3 || x == 7 || z == 15 && (x <= 0 || x >= 4);
            if (!stack) {
               continue;
            }
            for (int h = 1; h <= 4; h++) {
               boolean shelf = Math.floorMod(x + z, 3) == 0 && h == 2;
               if (!k.dug(x, F + h, z)) {
                  continue;
               }
               if (shelf) {
                  int turn = x == -3 ? 12 : x == 7 ? 4 : 0;
                  k.set(x, F + h, z, Blocks.SKELETON_SKULL.defaultBlockState().setValue(net.minecraft.world.level.block.SkullBlock.ROTATION, turn));
               } else {
                  k.set(x, F + h, z, h == 4 ? Blocks.TUFF_BRICKS.defaultBlockState() : WasteUnderKit.along(Blocks.BONE_BLOCK, x == -3 || x == 7 ? Direction.Axis.X : Direction.Axis.Z));
               }
            }
         }
      }
      k.fill(2, F + 1, 11, 2, F + 5, 11, WasteUnderKit.along(Blocks.BONE_BLOCK, Direction.Axis.Y));
      k.set(2, F + 6, 11, Blocks.CHISELED_TUFF);
      k.set(2, F + 1, 11, Blocks.CHISELED_TUFF);
      k.hang(4, F + 7, 11, 1, true);
      k.hang(0, F + 7, 9, 1, true);
      k.hang(4, F + 7, 14, 0, true);
      k.set(1, F + 3, 5, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.EAST));
      k.chest(2, F + 1, 15, Direction.NORTH, "ruin");
      k.set(1, F + 1, 15, Blocks.DECORATED_POT);
      k.set(3, F + 1, 15, slab(Blocks.POLISHED_TUFF_SLAB, false));
   }

   private static void above(WasteUnderKit k) {
      // low walls round the stair, highest over the vault's broken mouth, worn away to the west where the wind comes from
      for (int z = 5; z <= 16; z++) {
         for (int x : new int[] {-16, -10}) {
            int g = k.top(x, z), h = x == -10 ? (z > 12 ? 1 : z > 8 ? 2 : 3) : z > 11 ? 0 : z > 8 ? 1 : 3;
            for (int i = 1; i <= h; i++) {
               k.set(x, g + i, z, i == h && z % 3 != 0 ? slab(Blocks.POLISHED_DEEPSLATE_SLAB, false) : (i == 1 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_BRICKS).defaultBlockState());
            }
            k.set(x, g, z, Blocks.POLISHED_DEEPSLATE);
            k.set(x, g - 1, z, Blocks.DEEPSLATE_BRICKS);
         }
      }
      // the front of the vault: one side of its arch still stands
      int g = k.top(-13, 6);
      for (int x = -17; x <= -9; x++) {
         int h = x <= -16 ? 6 : x == -15 ? 7 : x == -14 ? 7 : x == -13 ? 6 : x >= -10 ? 3 : 1;
         for (int y = Math.min(k.top(x, 5), k.top(x, 6)) + 1; y <= g + h; y++) {
            boolean mouth = y - g <= (x == -13 ? 4 : x == -14 || x == -12 ? 3 : x == -15 || x == -11 ? 1 : 0);
            for (int z = 5; z <= 6; z++) {
               if (!mouth || x == -12 || x == -11) {
                  k.set(x, y, z, x <= -14 && y == g + h ? Blocks.CRACKED_DEEPSLATE_BRICKS : y - g == 5 ? Blocks.CHISELED_DEEPSLATE : Blocks.DEEPSLATE_BRICKS);
               }
            }
         }
      }
      k.set(-14, g + 4, 6, WasteUnderKit.bracket(Blocks.POLISHED_DEEPSLATE_STAIRS, Direction.WEST));
      k.set(-15, g + 2, 6, WasteUnderKit.bracket(Blocks.POLISHED_DEEPSLATE_STAIRS, Direction.WEST));
      // gate piers: one whole, one thrown down towards the graves
      int a = k.top(-16, 17);
      k.fill(-17, a - 1, 16, -16, a + 5, 17, Blocks.DEEPSLATE_BRICKS);
      k.fill(-17, a + 1, 16, -16, a + 1, 17, Blocks.POLISHED_DEEPSLATE);
      k.fill(-17, a + 6, 16, -16, a + 6, 17, Blocks.CHISELED_DEEPSLATE);
      k.fill(-17, a + 7, 16, -16, a + 7, 17, slab(Blocks.POLISHED_DEEPSLATE_SLAB, false));
      int b = k.top(-10, 17);
      k.fill(-10, b - 1, 16, -9, b + 1, 17, Blocks.DEEPSLATE_BRICKS);
      k.set(-10, b + 2, 17, Blocks.DEEPSLATE_BRICKS);
      for (int x = -6; x <= -3; x++) {
         for (int z = 14; z <= 15; z++) {
            int gy = k.top(x, z);
            k.set(x, gy, z, Blocks.DEEPSLATE_BRICKS);
            k.set(x, gy + 1, z, x == -3 ? Blocks.CHISELED_DEEPSLATE : Blocks.DEEPSLATE_BRICKS);
         }
      }
      // graves, all facing the stair, some leaning, some only stumps
      for (int[] s : new int[][] {{-4, 9, 2}, {0, 9, 1}, {4, 10, 2}, {-1, 13, 2}, {4, 14, 1}, {9, 9, 2}, {9, 13, 0}, {12, 3, 1}, {-3, 4, 2}, {1, 4, 0}}) {
         int gy = k.top(s[0], s[1]);
         k.set(s[0], gy, s[1], Blocks.COBBLED_DEEPSLATE);
         if (s[2] == 2) {
            k.set(s[0], gy + 1, s[1], Blocks.POLISHED_DEEPSLATE);
            k.set(s[0], gy + 2, s[1], step(Blocks.POLISHED_DEEPSLATE_STAIRS, Direction.NORTH));
         } else if (s[2] == 1) {
            k.set(s[0], gy + 1, s[1], step(Blocks.COBBLED_DEEPSLATE_STAIRS, Direction.SOUTH));
         } else {
            k.set(s[0], gy + 1, s[1], slab(Blocks.COBBLED_DEEPSLATE_SLAB, false));
         }
         k.set(s[0], gy, s[1] + 1, Blocks.COARSE_DIRT);
         k.set(s[0], gy, s[1] + 2, Blocks.GRAVEL);
      }
      // the rim of the hole over the basin
      for (int x = 2; x <= 10; x++) {
         for (int z = -9; z <= -1; z++) {
            double r = Math.hypot(x - 6, z + 5);
            if (r <= 4.4 && !k.dug(x, k.top(x, z), z)) {
               k.set(x, k.top(x, z), z, r < 3.2 ? Blocks.DEEPSLATE_BRICKS : k.hash(x, 0, z) % 2 == 0 ? Blocks.TUFF : Blocks.GRAVEL);
            }
         }
      }
   }
}
