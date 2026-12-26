package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * Rope City in blocks (docs/gates/c5-rope-city.md, sections 2, 3 and 5), in both its arrangements: the canyon, the homes in
 * its cliffs, the hung court, the bridges and the square with its eight leaves. Ropes, cloth and the houses that hang out
 * of reach are drawn over it ({@link GateC5Shapes}).
 */
final class GateC5Town {
   /** The middle of the square. */
   static final int SX = 0, SZ = -19;
   /** The middle that never falls, and the rim of the leaves, from {@link #SX}, {@link #SZ}. */
   static final double HUB = 6.6, RIM = 16.4;
   /** Homes along the two rows: the middle of each front. */
   static final int[] WEST = {-17, -7, 4, 14}, EAST = {8, 17, 26};
   /** Fronts high and low in the cliffs, for looking at: side, z, floor, half width. */
   static final int[][] CLIFF = {{-1, -40, 6, 4}, {-1, -33, -10, 3}, {-1, -30, 14, 3}, {-1, -12, 12, 4}, {-1, 2, 18, 3}, {-1, 12, 11, 4}, {-1, 28, 6, 3}, {-1, 22, 20, 3}, {-1, -20, 24, 4}, {-1, -44, -22, 3}, {-1, 8, -20, 4}, {-1, -14, -18, 3}, {-1, 30, -14, 4},
      {1, -42, 12, 4}, {1, -35, -4, 4}, {1, -26, 6, 3}, {1, -24, 20, 4}, {1, -14, -12, 4}, {1, -12, 9, 4}, {1, -3, 17, 3}, {1, 10, 12, 4}, {1, 22, 16, 3}, {1, 30, 9, 3}, {1, 6, -16, 4}, {1, 22, -14, 3}, {1, -40, -20, 4}, {1, -30, 30, 3}, {1, 14, 26, 3}};

   private GateC5Town() {
   }

   // ---------------------------------------------------------------- what a block is

   private static BlockState slab(Block block, boolean top) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
   }

   private static BlockState log(Block block, Direction.Axis axis) {
      return block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   private static BlockState leaves(Block block) {
      return block.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
   }

   private static BlockState stair(Block block, Direction facing) {
      return block.defaultBlockState().setValue(StairBlock.FACING, facing);
   }

   private static BlockState shutter(Direction facing) {
      return Blocks.WARPED_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.FACING, facing).setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.HALF, Half.BOTTOM);
   }

   private static BlockState lamp(boolean hangs) {
      return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, hangs);
   }

   private static double n(double a, double b, double s, int seed) {
      return Sculpt.blob((int)Math.round((a + 400) * 5 / s), (int)Math.round((b + 400) * 8 / s), seed);
   }

   private static final Block[] BANDS = {Blocks.TERRACOTTA, Blocks.ORANGE_TERRACOTTA, Blocks.SMOOTH_SANDSTONE, Blocks.RED_TERRACOTTA, Blocks.SMOOTH_RED_SANDSTONE, Blocks.WHITE_TERRACOTTA, Blocks.ORANGE_TERRACOTTA, Blocks.TERRACOTTA, Blocks.CUT_RED_SANDSTONE, Blocks.BROWN_TERRACOTTA,
      Blocks.SMOOTH_RED_SANDSTONE, Blocks.ORANGE_TERRACOTTA, Blocks.SMOOTH_SANDSTONE, Blocks.TERRACOTTA, Blocks.RED_TERRACOTTA, Blocks.SMOOTH_RED_SANDSTONE, Blocks.WHITE_TERRACOTTA, Blocks.ORANGE_TERRACOTTA, Blocks.TERRACOTTA, Blocks.SMOOTH_SANDSTONE, Blocks.RED_TERRACOTTA, Blocks.ORANGE_TERRACOTTA, Blocks.SMOOTH_RED_SANDSTONE, Blocks.TERRACOTTA};

   /** The rock's colour goes by its height, in bands that are none of them level. */
   private static Block rock(int x, int y, int z) {
      double q = (y + 50 + 3.4 * n(x + z * 0.7, z - x * 0.3, 26, 5) + 0.9 * Sculpt.hash(x, y, z)) / 4.1;
      return BANDS[Math.floorMod((int)Math.floor(q), BANDS.length)];
   }

   // ---------------------------------------------------------------- the canyon

   /** How far the wall stands from the middle here: in steps that lean back, with buttresses. */
   static double wall(int s, int y, int z) {
      double w = 34.4 + 4.2 * n(z, s * 40, 24, 7) + 2.6 * n(z, s * 9, 9, 8), step = Math.floor((y + 46 + 5 * n(z, s * 5, 30, 12)) / 12.5);
      w += (step - 3) * 1.15 + 1.3 * n(z, y, 6, 13 + s);
      if (y < -30) {
         w -= (-30 - y) * 0.4;
      }
      if (row(s, z, 2) && y >= -1 && y <= 9) {
         // homes and a street want room
         w = Math.max(w, 41);
      }
      return Math.min(w, 47);
   }

   private static double back(int x, int y) {
      double w = 45.6 + 2.0 * n(x, 77, 14, 9) + 1.2 * n(x, y, 6, 15) - (y > 9 ? 1.5 * n(x, y, 18, 16) : 0) - (y < -20 ? (-20 - y) * 0.3 : 0);
      return y >= -1 && y <= 9 && x > -12 ? Math.max(w, 46) : w;
   }

   /** Whether a row's street runs past here. */
   private static boolean row(int s, int z, int more) {
      return s < 0 ? z >= -23 - more && z <= 23 + more : z >= 3 - more && z <= 45;
   }

   private static boolean solid(int x, int y, int z) {
      if (y <= -45) {
         return true;
      }
      int s = x < 0 ? -1 : 1;
      if (Math.abs(x) >= wall(s, y, z) || z >= back(x, y)) {
         return true;
      }
      if (y > -1) {
         return false;
      }
      // what the streets stand on: shelves that draw in below
      double in = (-1 - y) * 0.85 + (y < -1 ? 1.6 * n(x + z, y, 5, 21) : 0);
      if (row(s, z, 0) && Math.abs(x) >= 31 + in && (s > 0 ? z >= 3 + in * 0.7 : Math.abs(z) <= 23 - in * 0.7)) {
         return true;
      }
      return z >= 37 + in && Math.abs(x) <= 9 - in * 0.5 || z >= 38 + in && x > 0 && x < 40;
   }

   private static void canyon(FloorCanvas c) {
      int wide = 101, high = 87;
      boolean[] there = new boolean[wide * wide * high];
      for (int y = 0; y < high; y++) {
         for (int x = 0; x < wide; x++) {
            for (int z = 0; z < wide; z++) {
               there[(y * wide + x) * wide + z] = solid(x - 50, y - 46, z - 50);
            }
         }
      }
      for (int y = 1; y < high; y++) {
         for (int x = 0; x < wide; x++) {
            for (int z = 0; z < wide; z++) {
               int i = (y * wide + x) * wide + z;
               if (!there[i]) {
                  continue;
               }
               boolean top = y + 1 >= high || !there[i + wide * wide];
               if (top || !there[i - wide * wide] || x > 0 && !there[i - wide] || x + 1 < wide && !there[i + wide] || z > 0 && !there[i - 1] || z + 1 < wide && !there[i + 1]) {
                  int bx = x - 50, by = y - 46, bz = z - 50;
                  if (by == -45) {
                     valley(c, bx, bz);
                  } else {
                     double h = Sculpt.hash(bx, by, bz);
                     boolean street = by == -1 && (Math.abs(bx) >= 31 && Math.abs(bx) <= 41 && row(bx < 0 ? -1 : 1, bz, 0) || bz >= 37);
                     c.set(bx, by, bz, street ? h > 0.55 ? Blocks.SMOOTH_SANDSTONE : h > 0.2 ? Blocks.CUT_SANDSTONE : Blocks.PACKED_MUD : top && n(bx, bz, 7, 31) > 0.5 && by > -34 ? Blocks.MOSS_BLOCK : rock(bx, by, bz));
                     if (top && !street && y + 1 < high && by > -36) {
                        green(c, bx, by + 1, bz);
                     }
                  }
               }
            }
         }
      }
   }

   private static void green(FloorCanvas c, int x, int y, int z) {
      double h = Sculpt.hash(x, y + 90, z);
      if (h > 0.93) {
         c.put(x, y, z, Blocks.AZALEA);
      } else if (h > 0.84) {
         c.set(x, y, z, leaves(h > 0.89 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES));
      } else if (h > 0.6) {
         c.put(x, y, z, h > 0.72 ? Blocks.SHORT_GRASS : Blocks.FERN);
      }
   }

   static double river(double z) {
      return 7 * Math.sin(z * 0.07) + 2;
   }

   private static void valley(FloorCanvas c, int x, int z) {
      double r = Math.abs(x - river(z));
      if (r < 3.2) {
         c.set(x, -45, z, Blocks.WATER);
         c.set(x, -46, z, r < 2 ? Blocks.CLAY : Blocks.SAND);
         return;
      }
      double f = n(x, z, 20, 41);
      boolean field = f > 0.56 && r > 6;
      c.set(x, -45, z, r < 4.2 ? Blocks.COARSE_DIRT : field ? (x + 60) / 3 % 2 == 0 ? Blocks.HAY_BLOCK : Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK);
      if (!field && r > 5 && Sculpt.hash(x, 7, z) > 0.988) {
         int big = 2 + (int)(Sculpt.hash(x, 8, z) * 2);
         for (int y = -44; y < -41; y++) {
            c.set(x, y, z, Blocks.OAK_LOG);
         }
         for (int a = -big; a <= big; a++) {
            for (int b = -big; b <= big; b++) {
               for (int d = -big; d <= big; d++) {
                  int q = a * a + b * b + d * d;
                  if (q <= big * big + 1 && q > (big - 2) * (big - 2) && Math.abs(x + a) < 50 && Math.abs(z + d) < 50 && c.empty(x + a, -40 + b, z + d)) {
                     c.set(x + a, -40 + b, z + d, leaves(Blocks.OAK_LEAVES));
                  }
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- homes

   private static Block plaster(int seed, int a, int b) {
      double h = Sculpt.hash(a, b, seed);
      return switch (Math.floorMod(seed, 3)) {
         case 0 -> h > 0.86 ? Blocks.CALCITE : Blocks.WHITE_TERRACOTTA;
         case 1 -> h > 0.7 ? Blocks.PACKED_MUD : Blocks.MUD_BRICKS;
         default -> h > 0.8 ? Blocks.SMOOTH_SANDSTONE : Blocks.CALCITE;
      };
   }

   private static Block pot(double h) {
      return h > 0.8 ? Blocks.POTTED_RED_TULIP : h > 0.6 ? Blocks.POTTED_ORANGE_TULIP : h > 0.4 ? Blocks.POTTED_AZALEA : h > 0.2 ? Blocks.POTTED_DANDELION : Blocks.POTTED_FERN;
   }

   /** A home cut into the cliff: its front at {@code f} from the middle, its door in the middle of it. {@code open} ones can be gone into. */
   private static void home(FloorCanvas c, int s, int f, int floor, int z, int half, int high, int seed, boolean open) {
      Direction out = s < 0 ? Direction.EAST : Direction.WEST;
      int deep = open ? 3 : 1;
      for (int q = -half; q <= half; q++) {
         for (int d = 0; d <= deep + 1; d++) {
            int x = s * (f + d);
            for (int y = -1; y <= high; y++) {
               boolean shell = d == 0 || d == deep + 1 || Math.abs(q) == half || y == high || y < 0;
               if (Math.abs(x) > 50) {
                  continue;
               }
               if (y < 0) {
                  c.set(x, floor + y, z + q, Blocks.SPRUCE_PLANKS);
               } else if (shell) {
                  c.set(x, floor + y, z + q, y == high ? Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState() : (d == 0 && Math.abs(q) == half ? Blocks.STRIPPED_SPRUCE_LOG : d == deep + 1 && !open ? Blocks.BROWN_CONCRETE : plaster(seed, q + d * 5, y)).defaultBlockState());
               } else {
                  c.air(x, floor + y, z + q);
               }
            }
         }
      }
      // door
      boolean ajar = open && seed % 2 == 0;
      for (int y = 0; y < 2; y++) {
         if (ajar) {
            c.air(s * f, floor + y, z);
         } else {
            c.set(s * f, floor + y, z, Blocks.WARPED_DOOR.defaultBlockState().setValue(DoorBlock.FACING, out.getOpposite()).setValue(DoorBlock.HALF, y == 0 ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER));
         }
      }
      // windows, their shutters, a pot on the sill
      for (int side = -1; side <= 1; side += 2) {
         int q = side * 2;
         if (half < 3) {
            continue;
         }
         c.air(s * f, floor + 1, z + q);
         c.set(s * f, floor + 1, z + q, pot(Sculpt.hash(seed, q, 5)));
         c.set(s * (f - 1), floor + 1, z + q + side, shutter(out));
      }
      if (open) {
         c.set(s * (f + 2), floor + high - 1, z, lamp(true));
         c.set(s * (f + deep), floor, z + half - 1, seed % 2 == 0 ? Blocks.BARREL : Blocks.LOOM);
         c.set(s * (f + deep), floor, z - half + 1, seed % 3 == 0 ? Blocks.CRAFTING_TABLE : Blocks.DECORATED_POT);
         c.set(s * (f + deep), floor, z, seed % 2 == 0 ? Blocks.ORANGE_CARPET : Blocks.CYAN_CARPET);
      } else {
         c.set(s * (f + 1), floor, z + half - 1, lamp(false));
      }
   }

   /** How far from the middle the front of a home high in the cliff stands. */
   static int front(int[] one) {
      int f = 50;
      for (int q = -one[3]; q <= one[3]; q++) {
         for (int k = 0; k <= 4; k++) {
            f = Math.min(f, (int)Math.ceil(wall(one[0], one[2] + k, one[1] + q)));
         }
      }
      return Math.min(f - 1, 45);
   }

   private static void rows(FloorCanvas c) {
      for (int s = -1; s <= 1; s += 2) {
         int[] all = s < 0 ? WEST : EAST;
         for (int i = 0; i < all.length; i++) {
            int z = all[i], seed = i + (s < 0 ? 0 : 5);
            home(c, s, 41, 0, z, 3, 4, seed, true);
            // an upper floor, set back, with a balcony on beams
            home(c, s, 41, 5, z, 3, 4, seed + 1, false);
            for (int q = -3; q <= 3; q++) {
               c.set(s * 40, 4, z + q, slab(Blocks.SPRUCE_SLAB, true));
               c.set(s * 39, 4, z + q, slab(Blocks.SPRUCE_SLAB, true));
               c.set(s * 39, 5, z + q, Blocks.SPRUCE_FENCE);
               if (Math.abs(q) == 3) {
                  c.set(s * 40, 4, z + q, log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X));
                  c.set(s * 39, 4, z + q, log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X));
                  c.set(s * 40, 5, z + q, Blocks.SPRUCE_FENCE);
               }
               c.set(s * 40, 10, z + q, slab(Blocks.BRICK_SLAB, false));
               c.set(s * 41, 10, z + q, Blocks.BRICKS);
            }
            c.set(s * 39, 3, z + (i % 2 == 0 ? 2 : -2), lamp(true));
            // by the door
            c.set(s * 40, 0, z - 3, Blocks.DECORATED_POT);
            c.set(s * 40, 0, z + 3, i % 2 == 0 ? Blocks.BARREL : Blocks.COMPOSTER);
            c.set(s * 40, 1, z + 3, pot(Sculpt.hash(seed, 9, 9)));
         }
         // a low wall with gaps at the street's edge, broken where a bridge comes
         for (int z = s < 0 ? -23 : 3; z <= (s < 0 ? 23 : 36); z++) {
            boolean bridge = s < 0 ? Math.abs(z - 17) <= 2 || Math.abs(z + 19) <= 2 : Math.abs(z - 17) <= 2;
            if (!bridge) {
               c.set(s * 31, 0, z, Math.floorMod(z, 4) == 0 ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.SPRUCE_FENCE);
            }
         }
      }
      for (int[] line : STREET) {
         for (int y = 0; y < 3; y++) {
            c.set(line[0] * 31, y, line[1], y == 0 ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.SPRUCE_FENCE);
         }
      }
      for (int[] one : CLIFF) {
         int s = one[0], z = one[1], y = one[2], half = one[3], f = front(one);
         home(c, s, f, y, z, half, 4, Math.abs(z * 7 + y), false);
         for (int q = -half; q <= half; q++) {
            // what lies behind the front, up to the rock
            for (int k = -1; k <= 4; k++) {
               for (int d = 2; f + d < 48 && f + d <= wall(s, y + k, z + q) + 1; d++) {
                  if ((k == 4 || k == -1 || Math.abs(q) == half) && c.empty(s * (f + d), y + k, z + q)) {
                     c.set(s * (f + d), y + k, z + q, k == 4 ? Blocks.BRICKS : plaster(z, q, k));
                  }
               }
            }
            c.set(s * (f - 1), y - 1, z + q, slab(Blocks.SPRUCE_SLAB, true));
            c.set(s * (f - 2), y - 1, z + q, Math.abs(q) == half ? log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X) : slab(Blocks.SPRUCE_SLAB, true));
            c.set(s * (f - 2), y, z + q, Sculpt.hash(z, q, y) > 0.75 ? leaves(Blocks.FLOWERING_AZALEA_LEAVES) : Blocks.SPRUCE_FENCE.defaultBlockState());
            c.set(s * (f - 1), y + 5, z + q, slab(Blocks.BRICK_SLAB, false));
         }
      }
   }

   // ---------------------------------------------------------------- the landing

   private static void landing(FloorCanvas c, int arr) {
      // the winch house, west; behind it is a corner nobody looks into
      for (int x = -8; x <= -5; x++) {
         for (int y = 0; y < 4; y++) {
            c.set(x, y, 42, x == -8 || x == -5 ? Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState() : (y == 3 ? Blocks.SPRUCE_PLANKS : plaster(2, x, y)).defaultBlockState());
         }
         for (int z = 40; z <= 42; z++) {
            c.set(x, 4, z, slab(Blocks.BRICK_SLAB, false));
         }
      }
      for (int y = 0; y < 4; y++) {
         c.set(-8, y, 40, Blocks.STRIPPED_SPRUCE_LOG);
      }
      c.set(-5, 3, 40, Blocks.SPRUCE_FENCE);
      c.set(-7, 0, 41, log(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X));
      c.set(-7, 1, 41, Blocks.GRINDSTONE);
      c.set(-6, 3, 41, lamp(true));
      c.set(6, 0, 44, Blocks.HAY_BLOCK);
      c.set(7, 0, 44, Blocks.HAY_BLOCK);
      c.set(7, 1, 44, Blocks.ORANGE_CARPET);
      c.set(7, 0, 43, Blocks.BARREL);
      c.set(5, 0, 45, Blocks.DECORATED_POT);
      c.set(-4, 0, 45, Blocks.DECORATED_POT);
      for (int x = -9; x <= 31; x++) {
         int z = x <= 9 ? 37 : 38;
         if (Math.abs(x) > 2 && (x < 31)) {
            c.set(x, 0, z, Math.floorMod(x, 4) == 0 ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.SPRUCE_FENCE);
         } else if (arr == 1 && Math.abs(x) <= 2) {
            c.set(x, 0, z, Blocks.SPRUCE_FENCE);
         }
      }
      for (int z = 37; z <= 44; z++) {
         c.set(-9, 0, z, Blocks.SPRUCE_FENCE);
      }
      for (int side = -1; side <= 1; side += 2) {
         c.set(side * 3, 0, 37, Blocks.STRIPPED_SPRUCE_LOG);
         c.set(side * 3, 1, 37, Blocks.STRIPPED_SPRUCE_LOG);
         c.set(side * 3, 2, 37, lamp(false));
      }
      c.set(20, 0, 43, Blocks.BEEHIVE);
      c.set(24, 0, 43, Blocks.POTTED_AZALEA);
      c.set(15, 0, 43, Blocks.HAY_BLOCK);
   }

   // ---------------------------------------------------------------- bridges

   /** How far a bridge hangs through at {@code t} of its length, in half blocks. */
   static double sag(double t, int length) {
      return Math.round(length * 0.055 * 4 * t * (1 - t) * 2) / 2.0;
   }

   /** The boards of a bridge, 5 wide, along x or z; {@code from} and {@code to} are its first and last rows. */
   static List<Cell> bridge(boolean alongX, int from, int to, int middle) {
      List<Cell> all = new ArrayList<>();
      int length = to - from;
      for (int i = 0; i <= length; i++) {
         double low = sag((i + 0.5) / (length + 1.0), length);
         Block whole = i % 4 == 3 ? Blocks.SPRUCE_PLANKS : i % 2 == 0 ? Blocks.OAK_PLANKS : Blocks.BAMBOO_PLANKS, half = i % 4 == 3 ? Blocks.SPRUCE_SLAB : i % 2 == 0 ? Blocks.OAK_SLAB : Blocks.BAMBOO_SLAB;
         int y = -1 - (int)Math.floor(low);
         BlockState state = low != Math.floor(low) ? slab(half, false) : whole.defaultBlockState();
         for (int o = -2; o <= 2; o++) {
            all.add(alongX ? new Cell(from + i, y, middle + o, state) : new Cell(middle + o, y, from + i, state));
         }
         if (i % 3 == 1) {
            // the uprights that carry its hand ropes stand outside the boards
            for (int o = -3; o <= 3; o += 6) {
               for (int k = 0; k < 2; k++) {
                  all.add(alongX ? new Cell(from + i, y + k, middle + o, Blocks.SPRUCE_FENCE.defaultBlockState()) : new Cell(middle + o, y + k, from + i, Blocks.SPRUCE_FENCE.defaultBlockState()));
               }
            }
         }
      }
      return all;
   }

   record Cell(int x, int y, int z, BlockState state) {
   }

   /** The bridge that is the last of the way: up only when the city's groups are down (a purge). */
   static List<Cell> last(int arr) {
      return arr == 0 ? bridge(true, -30, -17, SZ) : bridge(false, -2, 8, 0);
   }

   private static void lay(FloorCanvas c, List<Cell> cells) {
      for (Cell one : cells) {
         c.set(one.x, one.y, one.z, one.state);
      }
   }

   // ---------------------------------------------------------------- the court

   private static void court(FloorCanvas c, int arr) {
      for (int x = -13; x <= 13; x++) {
         for (int z = 9; z <= 26; z++) {
            double h = Sculpt.hash(x, 3, z);
            c.set(x, -1, z, Math.floorMod(z, 6) == 3 ? Blocks.SPRUCE_PLANKS : h > 0.94 ? Blocks.STRIPPED_OAK_WOOD : z % 2 == 0 ? Blocks.OAK_PLANKS : Blocks.BAMBOO_PLANKS);
            if (Math.floorMod(x, 6) == 1 || z == 9 || z == 26) {
               c.set(x, -2, z, log(Blocks.STRIPPED_SPRUCE_LOG, z == 9 || z == 26 ? Direction.Axis.X : Direction.Axis.Z));
            }
            boolean gap = arr == 0 ? z == 26 && Math.abs(x) <= 2 || x == -13 && Math.abs(z - 17) <= 2 : x == 13 && Math.abs(z - 17) <= 2 || z == 9 && Math.abs(x) <= 2;
            if ((Math.abs(x) == 13 || z == 9 || z == 26) && !gap) {
               c.set(x, 0, z, Math.abs(x) == 13 && (z == 9 || z == 26) ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.SPRUCE_FENCE);
            }
         }
      }
      hut(c, 6, 10, 12, 15, 0, Direction.SOUTH);
      hut(c, -12, 20, -7, 25, 1, Direction.NORTH);
      for (int[] line : LINES) {
         for (int end = 0; end < 2; end++) {
            for (int y = 0; y < 3; y++) {
               c.set(line[end * 2], y, line[end * 2 + 1], Blocks.SPRUCE_FENCE);
            }
         }
      }
      BlockState tub = Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3);
      c.set(-9, 0, 13, tub);
      c.set(-8, 0, 13, tub);
      c.set(5, 0, 24, tub);
      c.set(-10, 0, 13, Blocks.COMPOSTER);
      c.set(6, 0, 24, Blocks.BARREL);
      c.set(6, 1, 24, Blocks.WHITE_CARPET);
      c.set(12, 0, 25, Blocks.HAY_BLOCK);
      c.set(4, 0, 10, Blocks.BARREL);
   }

   /** The two ends of the children's telephone, by arrangement. */
   static final double[][][] TINS = {{{11, 0, 24}, {39, 0, 12}}, {{11, 0, 24}, {-7, 0, 44}}};

   /** Where washing hangs in the court: the posts of each line. */
   static final int[][] LINES = {{-12, 11, 3, 12}, {-11, 16, 1, 15}, {-4, 21, 11, 20}};

   /** And over the two streets: the side, and where along it. */
   static final int[][] STREET = {{-1, 9}, {-1, 1}, {-1, -10}, {-1, -16}, {1, 12}, {1, 22}, {1, 30}};

   /** One of the two huts on the court: a room of blocks with a roof of tiles. */
   private static void hut(FloorCanvas c, int x0, int z0, int x1, int z1, int seed, Direction door) {
      int mid = (x0 + x1) / 2, front = door == Direction.SOUTH ? z1 : z0;
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            boolean edge = x == x0 || x == x1 || z == z0 || z == z1, corner = (x == x0 || x == x1) && (z == z0 || z == z1);
            for (int y = 0; y < 4; y++) {
               if (corner) {
                  c.set(x, y, z, Blocks.STRIPPED_SPRUCE_LOG);
               } else if (edge && !(x == mid && z == front && y < 2)) {
                  boolean window = y == 1 && (z == front ? Math.abs(x - mid) == 2 : x == x0 || x == x1 ? z == (z0 + z1) / 2 : false);
                  if (window) {
                     c.set(x, y, z, pot(Sculpt.hash(x, seed, z)));
                  } else {
                     c.set(x, y, z, y == 3 ? Blocks.SPRUCE_PLANKS : plaster(seed, x + z * 3, y));
                  }
               }
            }
            // the roof: two slopes of tiles over the long side
            int up = Math.min(z - z0, z1 - z);
            c.set(x, 4 + up, z, up == 2 ? Blocks.BRICKS.defaultBlockState() : stair(Blocks.BRICK_STAIRS, z - z0 < z1 - z ? Direction.SOUTH : Direction.NORTH));
            if ((x == x0 || x == x1) && up > 0) {
               for (int y = 4; y < 4 + up; y++) {
                  c.set(x, y, z, plaster(seed, z, y));
               }
            }
         }
         c.set(x, 4, door == Direction.SOUTH ? z1 + 1 : z0 - 1, slab(Blocks.BRICK_SLAB, false));
      }
      c.set(mid, 3, (z0 + z1) / 2, lamp(true));
      c.set(x0 + 1, 0, door == Direction.SOUTH ? z0 + 1 : z1 - 1, Blocks.LOOM);
      c.set(x1 - 1, 0, door == Direction.SOUTH ? z0 + 1 : z1 - 1, Blocks.DECORATED_POT);
      c.set(mid, 0, (z0 + z1) / 2, seed == 0 ? Blocks.ORANGE_CARPET : Blocks.CYAN_CARPET);
   }

   // ---------------------------------------------------------------- the square

   /** Which leaf this place belongs to, from 0 (east) by way of 2 (south), 4 (west) and 6 (north); -1 for the middle, -2 for none. */
   static int leaf(double x, double z) {
      double dx = x - SX, dz = z - SZ, r = Math.hypot(dx, dz);
      return r <= HUB ? -1 : r > RIM + 0.6 ? -2 : (int)Math.round(Math.toDegrees(Math.atan2(dz, dx)) / 45.0) & 7;
   }

   /** Every block of a leaf: boards, the beams under them, the fence at the rim. */
   static List<Cell> leafCells(int leaf, int arr) {
      List<Cell> all = new ArrayList<>();
      double a = Math.toRadians(leaf * 45), cos = Math.cos(a), sin = Math.sin(a);
      for (int dx = -17; dx <= 17; dx++) {
         for (int dz = -17; dz <= 17; dz++) {
            double r = Math.hypot(dx, dz);
            if (r > RIM || leaf(SX + dx, SZ + dz) != leaf) {
               continue;
            }
            double out = dx * cos + dz * sin, side = dz * cos - dx * sin;
            int k = (int)Math.floor(out);
            all.add(new Cell(SX + dx, -1, SZ + dz, (k % 5 == 4 ? Blocks.SPRUCE_PLANKS : k % 2 == 0 ? Blocks.OAK_PLANKS : Blocks.BAMBOO_PLANKS).defaultBlockState()));
            if (Math.abs(Math.abs(side) - 2.6) < 0.5) {
               all.add(new Cell(SX + dx, -2, SZ + dz, log(Blocks.STRIPPED_SPRUCE_LOG, Math.abs(cos) >= Math.abs(sin) ? Direction.Axis.X : Direction.Axis.Z)));
            }
            boolean way = (arr == 0 && leaf == 4 || arr == 1 && leaf == 2) && Math.abs(side) <= 2.5;
            if (r > 15.4 && !way) {
               all.add(new Cell(SX + dx, 0, SZ + dz, Blocks.SPRUCE_FENCE.defaultBlockState()));
            }
         }
      }
      return all;
   }

   private static void square(FloorCanvas c, int arr) {
      for (int dx = -7; dx <= 7; dx++) {
         for (int dz = -7; dz <= 7; dz++) {
            double r = Math.hypot(dx, dz);
            if (r > HUB) {
               continue;
            }
            int j = (int)Math.round(r);
            c.set(SX + dx, -1, SZ + dz, j >= 6 ? Blocks.STRIPPED_SPRUCE_WOOD : j % 3 == 2 ? Blocks.SPRUCE_PLANKS : j % 2 == 0 ? Blocks.BAMBOO_MOSAIC : Blocks.OAK_PLANKS);
            c.set(SX + dx, -2, SZ + dz, j >= 6 || dx == 0 || dz == 0 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.SPRUCE_PLANKS);
            if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) {
               // the Windlass is drawn; this is its body
               for (int y = 0; y < 3; y++) {
                  c.set(SX + dx, y, SZ + dz, Sculpt.WALL);
               }
            }
         }
      }
      for (int i = 0; i < 8; i++) {
         lay(c, leafCells(i, arr));
      }
   }

   // ---------------------------------------------------------------- sunlight

   /** The sun stands in the south-west: it reaches the decks, the east wall and the valley, never the west wall. */
   private static void sun(FloorCanvas c) {
      for (int x = -12; x <= 12; x += 6) {
         for (int z = 11; z <= 25; z += 7) {
            shine(c, x, 6, z);
         }
      }
      for (int dx = -14; dx <= 14; dx += 7) {
         for (int dz = -14; dz <= 14; dz += 7) {
            if (Math.hypot(dx, dz) < 16) {
               shine(c, SX + dx, 5, SZ + dz);
            }
         }
      }
      for (int z = -46; z <= 42; z += 8) {
         for (int y = -38; y <= 38; y += 8) {
            shine(c, (int)wall(1, y, z) - 3, y + (z / 8 & 1) * 4 - 2, z);
         }
      }
      for (int x = -4; x <= 30; x += 8) {
         shine(c, x, 5, 40);
         for (int z = -46; z <= 42; z += 9) {
            shine(c, x - 6, -41, z);
         }
      }
      for (int z = 6; z <= 36; z += 8) {
         shine(c, 35, 3, z);
      }
      for (int z = -20; z <= 20; z += 13) {
         shine(c, -33, 4, z);
      }
   }

   private static void shine(FloorCanvas c, int x, int y, int z) {
      if (Math.abs(x) <= 49 && y <= 40 && c.empty(x, y, z)) {
         c.set(x, y, z, Sculpt.UNSEEN);
      }
   }

   static void build(FloorCanvas c, int arr) {
      canyon(c);
      rows(c);
      landing(c, arr);
      court(c, arr);
      square(c, arr);
      if (arr == 0) {
         lay(c, bridge(false, 27, 36, 0));
         lay(c, bridge(true, -30, -14, 17));
      } else {
         lay(c, bridge(true, 14, 30, 17));
      }
      lay(c, last(arr));
      sun(c);
   }
}
