package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** The roofless hall: a long nave open to the sky between two rows of bone-pale columns, a great arch at its raised west end. */
final class WasteHall {
   /** Columns from west to east, north row then south row: their height, 12 whole; below 0 the column has fallen and lies that way (-1 north or south outwards, -2 along the nave). */
   private static final int[] AT = {-13, -8, -3, 2, 7, 12, 17};
   private static final int[][] HIGH = {{12, 12, 12, 5, 3, 12, 12}, {12, 12, 7, 2, 12, 12, 4}};

   private WasteHall() {
   }

   static void draw(WasteKit k) {
      int f = k.y0 + 1;
      WasteKit.Stuff wall = k.worn(Blocks.TUFF_BRICKS, Blocks.TUFF_BRICKS, Blocks.TUFF, Blocks.COBBLESTONE);
      floor(k, f, wall);
      sides(k, f, wall);
      west(k, f, wall);
      east(k, f, wall);
      for (int row = 0; row < 2; row++) {
         for (int i = 0; i < AT.length; i++) {
            column(k, AT[i], row == 0 ? -5 : 5, f, HIGH[row][i]);
         }
         // the beam they carried, where two whole ones still stand side by side
         for (int i = 0; i + 1 < AT.length; i++) {
            if (HIGH[row][i] == 12 && HIGH[row][i + 1] == 12) {
               lintel(k, AT[i], AT[i + 1], row == 0 ? -5 : 5, f + 13);
            }
         }
      }
      // fallen shafts, drum by drum
      fallen(k, 4, -2, 5, f, 1, -0.12, 9);
      fallen(k, 6, -8, 3, f, -1, 0.1, 6);
      fallen(k, 3, 8, 3, f, 1, -0.1, 7);
      king(k, f);
      k.chest(-22, f + 4, -5, Direction.EAST, "ruin");
      k.chest(8, f + 1, -8, Direction.SOUTH, "cache");
      k.guard(-18, f + 4, 0);
      k.guard(-3, f + 1, 0);
      k.guard(15, f + 1, 1);
      k.guard(14, f + 1, -7);
      k.guard(20, f + 1, 0);
      k.drifts(0.65);
   }

   private static void floor(WasteKit k, int f, WasteKit.Stuff wall) {
      WasteKit.Stuff pale = k.worn(Blocks.SMOOTH_STONE, Blocks.POLISHED_ANDESITE, Blocks.STONE), grey = k.worn(Blocks.POLISHED_ANDESITE, Blocks.POLISHED_TUFF, Blocks.ANDESITE);
      for (int x = -25; x <= 22; x++) {
         for (int z = -11; z <= 11; z++) {
            boolean line = Math.abs(z) == 3 || Math.floorMod(x + 13, 5) == 0;
            double worn = k.noise(x, z, 5, 11);
            // the pavement sinks and breaks up towards the open end
            int y = worn > 0.52 ? f - 1 : f;
            WasteKit.Stuff s = worn > 0.44 ? WasteKit.of(worn > 0.6 ? Blocks.GRAVEL : Blocks.COARSE_DIRT) : Math.abs(z) < 3 != line ? pale : grey;
            k.foot(x, z, y - 1, wall);
            k.set(x, y, z, s);
            k.clear(x, z, y + 1, Math.max(f + 1, k.g(x, z) + 1));
         }
      }
      // the raised end: three steps across the whole nave
      for (int x = -24; x <= -15; x++) {
         int up = Math.min(3, -14 - x);
         for (int z = -9; z <= 9; z++) {
            k.box(x, f, z, x, f + up - 1, z, wall);
            boolean edge = x >= -17;
            k.set(x, f + up, z, edge && k.chance(x, up, z) < 0.9 ? WasteKit.stair(Blocks.POLISHED_ANDESITE_STAIRS, Direction.WEST) : pale.at(x, up, z));
         }
      }
   }

   /** The long walls: a plinth, piers opposite the columns, tall windows between them, broken down in long sweeps. */
   private static void sides(WasteKit k, int f, WasteKit.Stuff wall) {
      for (int side = -1; side <= 1; side += 2) {
         for (int x = -25; x <= 21; x++) {
            int bay = Math.floorMod(x + 13, 5);
            boolean pier = bay == 0;
            double sweep = 7 + 6.5 * k.noise(x, side * 40, 13, 12) - (side > 0 ? 1.5 : 0) + 5 * Terrain.smooth(-12, -24, x) + 1.2 * (k.chance(x, side, 0) - 0.5);
            int top = (int) Math.max(1, Math.min(13, sweep + (pier ? 1.5 : 0)));
            for (int out = 10; out <= 11; out++) {
               int z = side * out;
               k.foot(x, z, f, wall);
               for (int h = 1; h <= top; h++) {
                  boolean window = (bay == 2 || bay == 3) && h >= 4 && h <= 9 || (bay == 1 || bay == 4) && h >= 5 && h <= 8 && out == 11;
                  if (!window) {
                     k.set(x, f + h, z, h == 1 && out == 11 ? Blocks.CHISELED_TUFF_BRICKS.defaultBlockState() : wall.at(x, f + h, z));
                  }
               }
               if (top > 9 && (bay == 2 || bay == 3)) {
                  k.set(x, f + 9, z, WasteKit.under(Blocks.TUFF_BRICK_STAIRS, bay == 2 ? Direction.WEST : Direction.EAST));
               }
            }
            if ((bay == 2 || bay == 3) && top >= 3) {
               k.set(x, f + 3, side * 11, WasteKit.under(Blocks.POLISHED_TUFF_STAIRS, side > 0 ? Direction.NORTH : Direction.SOUTH));
               k.set(x, f + 3, side * 10, Blocks.POLISHED_TUFF);
            }
            if (pier) {
               int b = Math.min(top - 1, 8);
               for (int o = 12; o <= 13; o++) {
                  k.foot(x, side * o, f + (o == 12 ? b : b / 2), wall);
                  k.set(x, f + (o == 12 ? b : b / 2) + 1, side * o, WasteKit.stair(Blocks.TUFF_BRICK_STAIRS, side > 0 ? Direction.NORTH : Direction.SOUTH));
               }
            }
         }
      }
   }

   /** The west end: a gable with one huge open arch, its peak gone. */
   private static void west(WasteKit k, int f, WasteKit.Stuff wall) {
      WasteKit.Stuff frame = k.worn(Blocks.CALCITE, Blocks.POLISHED_DIORITE, Blocks.CALCITE);
      for (int z = -11; z <= 11; z++) {
         double top = 21 - 0.62 * Math.abs(z) - (z > 2 ? 0.9 * (z - 2) : 0) + 1.4 * k.noise(0, z, 2.3, 13);
         for (int h = 0; h <= top; h++) {
            double r = h > 11 ? Math.hypot(z, (h - 11) * 0.85) : Math.abs(z);
            boolean open = h > 6 && r < 4.6, rim = h > 5 && r < 5.7;
            for (int x = -25; x <= -24; x++) {
               if (h == 0) {
                  k.foot(x, z, f, wall);
               } else if (!open) {
                  k.set(x, f + h, z, rim ? frame.at(x, f + h, z) : wall.at(x, f + h, z));
               }
            }
         }
         if (Math.abs(z) == 7 || Math.abs(z) == 11) {
            int b = z > 0 ? 8 : 12;
            k.foot(-26, z, f + b, wall);
            k.set(-26, f + b + 1, z, WasteKit.stair(Blocks.TUFF_BRICK_STAIRS, Direction.EAST));
         }
      }
      // what is left of the bars of stone in the arch
      for (int h = 7; h <= 10; h++) {
         k.set(-24, f + h, -2, Blocks.DIORITE_WALL);
         if (h < 9) {
            k.set(-24, f + h, 2, Blocks.DIORITE_WALL);
         }
      }
      k.set(-24, f + 11, -2, Blocks.DIORITE_WALL);
   }

   /** The east end: wide steps up from the ash and two broken door piers. */
   private static void east(WasteKit k, int f, WasteKit.Stuff wall) {
      for (int z = -11; z <= 11; z++) {
         for (int x = 23; x <= 25; x++) {
            int y = f - (x - 22);
            if (Math.abs(z) <= 7 && y >= k.g(x, z) - 1) {
               k.foot(x, z, y, wall);
               k.set(x, y + 1, z, WasteKit.stair(Blocks.TUFF_BRICK_STAIRS, Direction.WEST));
            }
         }
         int top = Math.abs(z) < 4 ? 0 : z < 0 ? Math.max(3, 14 - 2 * Math.abs(-5 - z)) : Math.max(1, 6 - Math.abs(z - 6));
         for (int x = 20; x <= 22; x++) {
            for (int h = 1; h <= top - (x == 20 ? 2 : 0); h++) {
               k.set(x, f + h, z, wall);
            }
         }
      }
      // the spring of the lost door arch
      for (int x = 20; x <= 22; x++) {
         k.set(x, f + 10, -3, WasteKit.under(Blocks.TUFF_BRICK_STAIRS, Direction.NORTH));
         k.set(x, f + 11, -3, wall);
         k.set(x, f + 11, -2, WasteKit.under(Blocks.TUFF_BRICK_STAIRS, Direction.NORTH));
         k.set(x, f + 12, -3, wall);
         k.set(x, f + 12, -2, x == 21 ? WasteKit.AIR : wall.at(x, f + 12, -2));
      }
   }

   private static void column(WasteKit k, int cx, int cz, int f, int high) {
      WasteKit.Stuff foot = k.worn(Blocks.CALCITE, Blocks.POLISHED_DIORITE, Blocks.DIORITE);
      for (int x = -1; x <= 1; x++) {
         for (int z = -1; z <= 1; z++) {
            boolean corner = x != 0 && z != 0;
            k.foot(cx + x, cz + z, f + 1, foot);
            if (!corner) {
               for (int h = 2; h <= high - (high < 12 ? (int) (2.4 * k.chance(cx + x, 5, cz + z)) : 0); h++) {
                  k.set(cx + x, f + h, cz + z, h % 4 == 1 ? foot.at(cx + x, f + h, cz + z) : WasteKit.log(Blocks.BONE_BLOCK, Direction.Axis.Y));
               }
            }
            if (high == 12) {
               if (corner) {
                  k.set(cx + x, f + 11, cz + z, WasteKit.under(Blocks.DIORITE_STAIRS, x > 0 ? Direction.WEST : Direction.EAST));
               }
               k.set(cx + x, f + 12, cz + z, foot);
            }
         }
      }
      if (high == 12) {
         for (Direction d : Direction.Plane.HORIZONTAL) {
            k.set(cx + 2 * d.getStepX(), f + 12, cz + 2 * d.getStepZ(), WasteKit.under(Blocks.DIORITE_STAIRS, d.getOpposite()));
         }
      }
   }

   private static void lintel(WasteKit k, int x0, int x1, int z, int y) {
      WasteKit.Stuff s = k.worn(Blocks.TUFF_BRICKS, Blocks.POLISHED_TUFF, Blocks.TUFF);
      int in = z > 0 ? -1 : 1;
      for (int x = x0 - 1; x <= x1 + 1; x++) {
         for (int d = -1; d <= 1; d++) {
            k.set(x, y, z + d, s);
            if (d != in || k.noise(x, z, 4, 14) < 0.2) {
               k.set(x, y + 1, z + d, d == 0 ? Blocks.CHISELED_TUFF_BRICKS.defaultBlockState() : s.at(x, y + 1, z + d));
            }
         }
         if (k.noise(x, z, 5, 15) > -0.1) {
            k.set(x, y + 2, z, WasteKit.slab(Blocks.TUFF_BRICK_SLAB, false));
         }
      }
   }

   /** A shaft lying on the floor, broken into drums that have rolled a little apart. */
   private static void fallen(WasteKit k, int x, int z, int first, int f, int way, double drift, int length) {
      for (int i = 0; i < length; i++) {
         if (i == first || i == first + 1 && k.chance(x, 6, z) < 0.5) {
            continue;
         }
         int cx = x + way * i, cz = (int) Math.round(z + drift * i + (i > first ? 0.8 : 0));
         for (int a = -1; a <= 1; a++) {
            for (int b = 0; b <= 2; b++) {
               if ((a == 0 || b == 1) && !(i == length - 1 && a == 0 && b == 2)) {
                  k.set(cx, f + 1 + b, cz + a, i % 4 == 0 ? Blocks.CALCITE.defaultBlockState() : WasteKit.log(Blocks.BONE_BLOCK, Direction.Axis.X));
               }
            }
         }
      }
   }

   /** The king who sat here: on the raised end his seat and shins, down in the nave his fallen head, crown and all. */
   private static void king(WasteKit k, int f) {
      WasteKit.Stuff s = k.worn(Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.ANDESITE, Blocks.CRACKED_STONE_BRICKS), smooth = k.worn(Blocks.SMOOTH_STONE, Blocks.STONE, Blocks.ANDESITE);
      int d = f + 3;
      k.box(-23, d + 1, -3, -19, d + 1, 3, s);
      k.box(-23, d + 2, -3, -21, d + 4, 3, s);
      k.box(-23, d + 5, -3, -22, d + 5, 3, s);
      for (int side = -1; side <= 1; side += 2) {
         // the seat's arms, his feet and shins, broken at the knee
         k.box(-23, d + 5, side * 3, -20, d + 6, side * 3, s);
         k.set(-20, d + 7, side * 3, WasteKit.stair(Blocks.STONE_BRICK_STAIRS, Direction.WEST));
         k.box(-20, d + 2, side * 2 - (side > 0 ? 1 : 0), -20, d + (side > 0 ? 3 : 5), side * 2 + (side > 0 ? 0 : 1), smooth);
         k.box(-19, d + 2, side * 2 - (side > 0 ? 1 : 0), -19, d + 2, side * 2 + (side > 0 ? 0 : 1), smooth);
      }
      // the head stands where it came down, sunk to the lip in the floor, looking at the door; a piece of its crown is gone
      double hx = -10, hy = f + 3;
      for (int x = -15; x <= -5; x++) {
         for (int y = f; y <= f + 11; y++) {
            for (int z = -4; z <= 4; z++) {
               double u = x - hx, w = y - hy, side = Math.abs(z);
               boolean skull = Math.pow(Math.abs(u) / 3.6, 2.6) + Math.pow(side / 3.7, 2.6) + Math.pow(Math.abs(w) / 5.2, 2.6) < 1;
               boolean brow = x == -6 && w == 2 && side <= 3 && side >= 1, nose = x == -6 && z == 0 && w <= 2 && w >= 0 || x == -5 && z == 0 && w == 0;
               boolean eye = x >= -7 && w == 1 && (side == 1 || side == 2), mouth = x >= -7 && w == -2 && side <= 1;
               boolean band = w >= 3 && w <= 4 && Math.hypot(u, z) < 4.4, point = w > 4 && w <= 6 + (side == 0 || u == 0 ? 1 : 0) && Math.hypot(u, z) < 4.4 && Math.hypot(u, z) > 3.2 && Math.floorMod((int) Math.floor(Math.atan2(z, u) * 3.2), 2) == 0;
               boolean lost = w >= 3 && z > 1 && u < 2.5 - 0.6 * (w - 3) && u > -3;
               if (lost && w > 3 || eye || mouth) {
                  if (eye && x == -7) {
                     k.set(x, y, z, Blocks.COBBLED_DEEPSLATE);
                  }
                  continue;
               }
               if (band || point) {
                  k.set(x, y, z, w == 3 ? Blocks.CHISELED_TUFF_BRICKS.defaultBlockState() : s.at(x, y, z));
               } else if (skull || brow || nose) {
                  k.set(x, y, z, smooth);
               }
            }
         }
      }
      k.box(-12, f + 1, 6, -10, f + 1, 7, s);
      k.set(-11, f + 2, 6, WasteKit.stair(Blocks.STONE_BRICK_STAIRS, Direction.SOUTH));
   }
}
