package com.sololeveling;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * The wood of the Fox Wedding in real blocks. The sun stands low in the west-north-west: where a cedar's shadow falls the
 * ground is dark moss, and every carved shadow lies the same way ({@link #AWAY}).
 */
final class GateE8Place {
   /** Hunters' feet on the dancing floor, the middle of it, and how wide it is. */
   static final int TOP = 2, MIDDLE = -14;
   static final double FLOOR = 10.0;
   /** The way shadows fall, in degrees from south to east: +z turned by this. */
   static final double AWAY = 60.0;
   static final double AX = Math.sin(Math.toRadians(AWAY)), AZ = Math.cos(Math.toRadians(AWAY));
   static final double LITTER_X = -3.6, LITTER_Z = -25.4;
   static final int[] WEDDING = {4, -30};
   private static final double[][][] WAY = {{{0, 31}, {1.4, 21}, {-1.2, 13}, {0, 7}, {0, -5}}, {{0, 31}, {3, 22}, {9, 15}, {11, 7}, {8, 0}, {2.4, -5}}};
   /** Cedars by the road: x, z, how thick, how high. The first two carry the rope. */
   static final double[][][] TREES = {{{-9, 16, 1.8, 30}, {10, 14, 1.8, 28}, {-15, 3, 1.9, 32}, {15, 1, 1.7, 29}, {-15, -8, 1.8, 33}, {10, 26, 1.7, 30}, {-11, 25, 1.7, 31}},
      {{-6, 15, 1.8, 30}, {18, 14, 1.8, 29}, {-4, 1, 1.7, 30}, {17, -1, 1.7, 30}, {-15, -7, 1.9, 33}, {11, 26, 1.7, 30}, {-11, 25, 1.7, 31}}};
   /** Those that are always there. */
   static final double[][] OUT = {{-25, -2, 1.9, 35}, {-26, 10, 1.8, 33}, {-23, 20, 1.8, 32}, {22, 20, 1.6, 28}, {-14, -29, 1.9, 35}, {-25, -14, 1.8, 36}, {15, -27, 1.7, 31}, {-10, -34, 1.9, 36}, {13, -36, 1.8, 34}, {-21, -36, 1.8, 36}, {-28, -34, 1.7, 36}, {-2, -39, 1.8, 36}, {0, 34, 1.7, 30}};
   static final int[] BRIDGE = {0, 11};
   /** Umbrellas stuck in the ground round the floor: x, z, how high, how wide. */
   static final double[][] UMBRELLAS = {{-9.4, -4.6, 3.9, 1.7}, {11.2, -9.6, 3.5, 1.5}, {-12.0, -17.6, 3.6, 1.6}, {9.6, -22.6, 4.2, 1.8}};
   /** Lanterns on poles: x, z. The first six stand round the floor, four more by each road. */
   static final double[][] LAMPS = {{9.0, -4.4}, {-11.6, -11.0}, {11.8, -15.4}, {-9.4, -22.8}, {8.0, -25.0}, {-3.2, -3.0}};
   static final double[][][] WAYLAMPS = {{{-3.6, 18}, {3.6, 10.6}, {-3.4, 2.6}, {3.8, -.6}}, {{.6, 17.6}, {13.6, 13.4}, {7.2, 11.4}, {12.0, 1.4}}};
   /** Stone foxes: x, z, the way they look (yaw). The first throws the wrong shadow. */
   static final double[][][] STONES = {{{-17, 13, 250}, {-4.6, 21, 300}, {5.4, 3.4, 60}, {-6.4, 10.6, 300}, {6.8, 20, 70}}, {{-13, 14.6, 250}, {6.2, 23.4, 60}, {15, 9.8, 60}, {6.4, 3.4, 300}, {-4.4, 21, 300}}};
   /** Where the three groups stand in file, and which way the road goes there (yaw). */
   static final double[][][] FILES = {{{-0.4, 13.4, 180}, {0, 0.2, 180}, {0, -9.4, 180}}, {{7.4, 17.0, 222}, {8.6, 1.0, 145}, {0, -9.4, 180}}};

   private GateE8Place() {
   }

   // ---------------------------------------------------------------- the lie of the land

   static boolean inside(double x, double z) {
      double dx = Math.abs(x + 1.5) - 14.5, dz = z > 0 ? z - 22.5 : -23.0 - z;
      return dx <= 0 ? dz < 6.5 : dz <= 0 ? dx < 6.5 : Math.hypot(dx, dz) < 6.5;
   }

   static double noise(double x, double z, double size, int seed) {
      x /= size;
      z /= size;
      int i = (int)Math.floor(x), j = (int)Math.floor(z);
      double u = x - i, w = z - j;
      u = u * u * (3 - 2 * u);
      w = w * w * (3 - 2 * w);
      return (Sculpt.hash(i, j, seed) * (1 - u) + Sculpt.hash(i + 1, j, seed) * u) * (1 - w) + (Sculpt.hash(i, j + 1, seed) * (1 - u) + Sculpt.hash(i + 1, j + 1, seed) * u) * w;
   }

   static double path(double x, double z, int arrangement) {
      double[][] way = WAY[arrangement];
      double best = 99.0;
      for (int i = 0; i + 1 < way.length; i++) {
         double ax = way[i][0], az = way[i][1], bx = way[i + 1][0] - ax, bz = way[i + 1][1] - az;
         double t = Math.clamp(((x - ax) * bx + (z - az) * bz) / (bx * bx + bz * bz), 0.0, 1.0);
         best = Math.min(best, Math.hypot(x - ax - bx * t, z - az - bz * t));
      }
      return best;
   }

   static double brook(double x) {
      return 7.0 + 1.4 * Math.sin(x * 0.2);
   }

   static boolean wet(int x, int z) {
      return x < 24 && Math.abs(z - brook(x)) < 1.6;
   }

   /** The ground in halves of a block: where feet stand. Half steps only in the road. */
   static int halves(int x, int z, int arrangement) {
      double y = TOP * Math.clamp((3.2 - z + 0.5 * Math.sin(x * 0.5)) / 5.6, 0.0, 1.0);
      int road = (int)Math.round(y * 2.0);
      if (path(x, z, arrangement) < 2.3 && Math.abs(x) < 20) {
         return road;
      }
      double west = Math.max(0.0, -x - 20.0) * 0.55, north = Math.max(0.0, -z - 28.5) * 0.4, south = Math.max(0.0, z - 28.0) * 0.6, east = Math.max(0.0, x - 20.0) * 0.95;
      double wild = west + north + south;
      y += wild * (0.6 + 0.8 * noise(x, z, 5, 3)) - (z > 24 ? Math.max(0.0, east - 1.0) : east) * (0.8 + 0.4 * noise(x, z, 4, 5));
      return 2 * (int)Math.floor(y + 0.5);
   }

   static double feet(double x, double z, int arrangement) {
      return halves((int)Math.floor(x + 0.5), (int)Math.floor(z + 0.5), arrangement) * 0.5;
   }

   /** Where a body this wide stands: on the highest of what is under it. */
   static double stands(double x, double z, double wide, int arrangement) {
      double r = wide * 0.5 + 0.05, y = Math.max(feet(x, z, arrangement), Math.max(Math.max(feet(x - r, z - r, arrangement), feet(x + r, z - r, arrangement)), Math.max(feet(x - r, z + r, arrangement), feet(x + r, z + r, arrangement))));
      double cx = x - BRIDGE[arrangement], cz = z - 7;
      return Math.abs(cx) < 2.0 && Math.abs(cz) < 4.6 ? Math.max(y, 1.0) : y;
   }

   /** Room for a creature: nothing stands here. */
   static boolean free(double x, double z, int arrangement) {
      if (!inside(x * 1.05, z * 1.03) || x > 19.0 || Math.hypot(x - WEDDING[0], z - WEDDING[1]) < 4.0 || Math.abs(x - LITTER_X) < 2.6 && Math.abs(z - LITTER_Z) < 3.4) {
         return false;
      }
      for (double[][] all : new double[][][]{TREES[arrangement], OUT}) {
         for (double[] t : all) {
            if (Math.hypot(x - t[0], z - t[1]) < t[2] + 2.0) {
               return false;
            }
         }
      }
      for (double[] s : STONES[arrangement]) {
         if (Math.hypot(x - s[0], z - s[1]) < 1.7) {
            return false;
         }
      }
      return true;
   }

   /** In the shadow of a cedar. */
   private static boolean shaded(double x, double z, int arrangement) {
      for (double[][] all : new double[][][]{TREES[arrangement], OUT}) {
         for (double[] t : all) {
            double dx = x - t[0], dz = z - t[1], along = dx * AX + dz * AZ, off = Math.abs(dx * AZ - dz * AX);
            if (along > -1 && along < 17 && off < t[2] * 0.8 + 0.4 || Math.hypot(dx - 19 * AX, dz - 19 * AZ) < 4.4) {
               return true;
            }
         }
      }
      return false;
   }

   // ---------------------------------------------------------------- laying it

   static void build(FloorCanvas c, int arrangement) {
      ground(c, arrangement);
      for (double[] t : TREES[arrangement]) {
         cedar(c, t, arrangement);
      }
      for (double[] t : OUT) {
         cedar(c, t, arrangement);
      }
      wedding(c, arrangement);
      bridge(c, BRIDGE[arrangement]);
      green(c, arrangement);
      wall(c, arrangement);
   }

   private static void ground(FloorCanvas c, int arrangement) {
      for (int x = -31; x <= 31; x++) {
         for (int z = -42; z <= 31; z++) {
            int halves = halves(x, z, arrangement), top = Math.floorDiv(halves, 2);
            boolean half = Math.floorMod(halves, 2) == 1, wet = halves == 0 && wet(x, z);
            double far = Math.hypot(x, z - MIDDLE), way = path(x, z, arrangement) + 0.5 * noise(x, z, 2, 7), h = Sculpt.hash(x, 4, z);
            Block on;
            if (far < FLOOR) {
               on = far > FLOOR - 1.2 ? h > 0.6 ? Blocks.MOSSY_COBBLESTONE : h > 0.25 ? Blocks.COBBLESTONE : Blocks.ANDESITE : h > 0.95 ? Blocks.MOSSY_COBBLESTONE : Math.floorMod(x + z, 2) == 0 ? Blocks.SMOOTH_SANDSTONE : Blocks.POLISHED_DIORITE;
            } else if (way < 2.0) {
               on = h > 0.86 ? Blocks.MOSS_BLOCK : h > 0.55 ? Blocks.PACKED_MUD : h > 0.3 ? Blocks.SMOOTH_SANDSTONE : Blocks.MUD_BRICKS;
            } else {
               on = shaded(x, z, arrangement) ? Blocks.MOSS_BLOCK : noise(x, z, 3, 21) < 0.3 ? h > 0.5 ? Blocks.MOSS_BLOCK : Blocks.PODZOL : Blocks.GRASS_BLOCK;
            }
            for (int y = top - 4; y < top; y++) {
               if (y == top - 1 && !half) {
                  c.set(x, y, z, wet ? Blocks.WATER : on);
               } else {
                  c.set(x, y, z, y == top - 1 ? half ? Blocks.PACKED_MUD : Blocks.DIRT : y == top - 2 && wet ? h > 0.6 ? Blocks.GRAVEL : h > 0.3 ? Blocks.CLAY : Blocks.MOSSY_COBBLESTONE : y > top - 4 ? Blocks.DIRT : Blocks.STONE);
               }
            }
            if (half) {
               c.set(x, top, z, slab(h > 0.6 ? Blocks.MUD_BRICK_SLAB : h > 0.3 ? Blocks.SMOOTH_SANDSTONE_SLAB : Blocks.MOSSY_COBBLESTONE_SLAB, SlabType.BOTTOM));
            }
         }
      }
   }

   private static BlockState leaf(Block block) {
      return block.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
   }

   private static void leaves(FloorCanvas c, int x, int y, int z, Block block) {
      if (Math.abs(x) <= 31 && z >= -42 && z <= 31 && c.empty(x, y, z)) {
         c.set(x, y, z, leaf(block));
      }
   }

   /** A cedar: roots, a trunk that grows thinner, and tiers of boughs. The side to the sun is bright. */
   private static void cedar(FloorCanvas c, double[] t, int arrangement) {
      int cx = (int)t[0], cz = (int)t[1], seed = cx * 7 + cz, high = (int)t[3];
      int foot = halves(cx, cz, arrangement) / 2;
      for (int x = -4; x <= 4; x++) {
         for (int z = -4; z <= 4; z++) {
            if (Math.abs(cx + x) > 31 || cz + z > 31 || cz + z < -42) {
               continue;
            }
            double d = Math.hypot(x, z), a = Math.atan2(z, x), roots = 0.5 + 0.5 * Math.sin(a * 5 + seed);
            int ground = halves(cx + x, cz + z, arrangement) / 2;
            for (int y = Math.min(foot, ground); y < foot + high; y++) {
               double up = y - foot, r = t[2] * (1.0 - 0.72 * Math.max(0, up) / high) + roots * 1.5 * Math.exp(-Math.max(0, up) * 0.8);
               if (d < r + 0.15 && y >= ground) {
                  c.set(cx + x, y, cz + z, Sculpt.hash(cx + x, y / 3, cz + z) > 0.86 && up < 6 ? Blocks.DARK_OAK_WOOD : Blocks.SPRUCE_WOOD);
               }
            }
         }
      }
      int tiers = 7, low = foot + 11;
      for (int k = 0; k < tiers; k++) {
         double level = low + k * (high + foot + 3.0 - low) / tiers, wide = 5.6 * (1.0 - k * 0.115);
         for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
               double d = Math.hypot(x, z), a = Math.atan2(z, x), r = wide * (0.8 + 0.2 * Math.sin(a * 4 + seed + k * 1.9));
               if (d > r || Sculpt.hash(cx + x, k + 50, cz + z) < 0.12 * d / r) {
                  continue;
               }
               int y = (int)Math.floor(level - d * 0.45 + 0.8 * Sculpt.hash(cx + x, k, cz + z));
               boolean sun = -(x * AX + z * AZ) > 1.2 && Sculpt.hash(cx + x, y, cz + z) > 0.3 || k == tiers - 1;
               leaves(c, cx + x, y, cz + z, sun ? Blocks.AZALEA_LEAVES : Blocks.SPRUCE_LEAVES);
               if (d < r - 1.6) {
                  leaves(c, cx + x, y + 1, cz + z, sun ? Blocks.AZALEA_LEAVES : Blocks.SPRUCE_LEAVES);
               }
            }
         }
      }
   }

   private static void log(FloorCanvas c, double[] a, double[] b, double wide) {
      double far = Math.sqrt(Math.pow(b[0] - a[0], 2) + Math.pow(b[1] - a[1], 2) + Math.pow(b[2] - a[2], 2));
      for (double t = 0; t <= 1.0; t += 0.4 / far) {
         double x = a[0] + (b[0] - a[0]) * t, y = a[1] + (b[1] - a[1]) * t, z = a[2] + (b[2] - a[2]) * t, r = wide * (1 - 0.45 * t);
         for (int i = (int)Math.floor(x - r); i <= x + r; i++) {
            for (int j = (int)Math.floor(y - r); j <= y + r; j++) {
               for (int k = (int)Math.floor(z - r); k <= z + r; k++) {
                  if (Math.sqrt((i - x) * (i - x) + (j - y) * (j - y) + (k - z) * (k - z)) <= r) {
                     c.set(i, j, k, Blocks.DARK_OAK_WOOD);
                  }
               }
            }
         }
      }
   }

   /** The rounds of the wedding tree's crown: x, y, z from its foot, and how wide. */
   private static final double[][] CROWN = {{-8, 12.6, 1.6, 3.8}, {-3.6, 13, 1.6, 4.2}, {0.4, 14.6, 0, 4.6}, {5, 12.6, 1, 4.2}, {9, 12.8, 0.6, 3.6}, {-5.4, 10.4, 4.4, 2.9}, {4.6, 10.4, 4.6, 3.1}, {-0.4, 11.6, 5.4, 3.0}, {0, 13, -4.4, 3.8}};

   private static void wedding(FloorCanvas c, int arrangement) {
      double x = WEDDING[0], z = WEDDING[1], y = halves(WEDDING[0], WEDDING[1], arrangement) / 2;
      log(c, new double[]{x, y - 1, z}, new double[]{x - 0.4, y + 7, z}, 2.0);
      for (int k = 0; k < 7; k++) {
         double a = k * 0.9;
         log(c, new double[]{x + 0.8 * Math.cos(a), y + 1.2, z + 0.8 * Math.sin(a)}, new double[]{x + 3.6 * Math.cos(a), y - 0.8, z + 3.6 * Math.sin(a)}, 1.0);
      }
      for (double[] to : CROWN) {
         log(c, new double[]{x - 0.4, y + 6, z}, new double[]{x + to[0] * 0.8, y + to[1] - 1.0, z + to[2] * 0.8}, 1.2);
      }
      for (double[] to : CROWN) {
         for (int i = -5; i <= 5; i++) {
            for (int j = -4; j <= 4; j++) {
               for (int k = -5; k <= 5; k++) {
                  double d = Math.sqrt(i * i + j * j * 1.9 + k * k);
                  int bx = (int)Math.round(x + to[0]) + i, by = (int)Math.round(y + to[1]) + j, bz = (int)Math.round(z + to[2]) + k;
                  if (d < to[3] + 0.4 * Sculpt.hash(bx, by, bz) && d > to[3] - 2.2) {
                     leaves(c, bx, by, bz, noise(bx + by * 0.7, bz + by * 1.3, 1.7, 31) > 0.56 ? Blocks.CHERRY_LEAVES : Sculpt.hash(bx, by + 9, bz) > 0.42 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES);
                  }
               }
            }
         }
      }
   }

   private static void bridge(FloorCanvas c, int cx) {
      for (int x = -1; x <= 1; x++) {
         for (int z = -4; z <= 4; z++) {
            boolean foot = Math.abs(z) > 3;
            c.set(cx + x, 0, 7 + z, slab(Math.abs(x) == 1 ? Blocks.DARK_OAK_SLAB : Blocks.SPRUCE_SLAB, foot ? SlabType.BOTTOM : SlabType.TOP));
         }
      }
      for (int e = -1; e <= 1; e += 2) {
         for (int z : new int[]{-3, 3}) {
            c.set(cx + e * 2, 0, 7 + z, Blocks.DARK_OAK_FENCE);
            c.set(cx + e * 2, -1, 7 + z, Blocks.MOSSY_COBBLESTONE);
         }
      }
   }

   private static void green(FloorCanvas c, int arrangement) {
      for (int x = -31; x <= 31; x++) {
         for (int z = -42; z <= 31; z++) {
            int halves = halves(x, z, arrangement), y = halves / 2;
            BlockState below = c.exact(x, y - 1, z);
            if (Math.floorMod(halves, 2) == 1 || !c.empty(x, y, z) || below == null || !(below.is(Blocks.GRASS_BLOCK) || below.is(Blocks.MOSS_BLOCK) || below.is(Blocks.PODZOL)) || path(x, z, arrangement) < 2.4 || Math.hypot(x, z - MIDDLE) < FLOOR + 0.6
               || Math.abs(x - LITTER_X) < 2 && Math.abs(z - LITTER_Z) < 3) {
               continue;
            }
            boolean stone = false;
            for (double[] s : STONES[arrangement]) {
               stone |= Math.hypot(x - s[0], z - s[1]) < 1.2 || Math.abs((x - s[0]) * AZ - (z - s[1]) * AX) < 1.0 && (x - s[0]) * AX + (z - s[1]) * AZ > 0 && Math.hypot(x - s[0], z - s[1]) < 4;
            }
            if (stone) {
               continue;
            }
            double h = Sculpt.hash(x, 17, z), wild = noise(x, z, 5, 23) + (inside(x, z) ? 0 : 0.35);
            if (h < 0.05 * wild + (inside(x, z) ? 0 : 0.12)) {
               c.set(x, y, z, Sculpt.hash(x, 19, z) > 0.75 ? Blocks.FLOWERING_AZALEA : Blocks.AZALEA);
            } else if (h < 0.3 * wild) {
               BlockState tall = Blocks.LARGE_FERN.defaultBlockState();
               if (h < 0.1 * wild && c.empty(x, y + 1, z)) {
                  c.set(x, y, z, tall.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER));
                  c.set(x, y + 1, z, tall.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER));
               } else {
                  c.set(x, y, z, Blocks.FERN);
               }
            } else if (h < 0.42 * wild) {
               c.set(x, y, z, Blocks.SHORT_GRASS);
            } else if (h > 0.985) {
               c.set(x, y, z, slab(Blocks.MOSSY_COBBLESTONE_SLAB, SlabType.BOTTOM));
            }
         }
      }
   }

   /** An unseen wall round what hunters may walk on. */
   private static void wall(FloorCanvas c, int arrangement) {
      for (int x = -31; x <= 31; x++) {
         for (int z = -42; z <= 31; z++) {
            if (inside(x, z)) {
               continue;
            }
            boolean edge = false;
            for (int a = -1; a <= 1; a++) {
               for (int d = -1; d <= 1; d++) {
                  edge |= inside(x + a, z + d);
               }
            }
            if (edge) {
               for (int y = Math.floorDiv(halves(x, z, arrangement), 2); y < TOP + 14; y++) {
                  if (c.empty(x, y, z)) {
                     c.set(x, y, z, Sculpt.WALL);
                  }
               }
            }
         }
      }
   }

   private static BlockState slab(Block block, SlabType type) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, type);
   }
}
