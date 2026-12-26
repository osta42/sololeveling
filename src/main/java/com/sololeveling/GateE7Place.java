package com.sololeveling;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * The Blank Page in real blocks, twice: on paper, as it is found, and in colour, as it is left. Every block is laid through
 * {@link Brush} with both, so that the ending has only to change the one for the other.
 */
final class GateE7Place {
   /** Hunters' feet on the Blot's ground, the middle of it, and how wide it is. */
   static final int TOP = 2, MIDDLE = -15;
   static final double GROUND = 11.5;
   /** The castle's front. */
   static final int CASTLE = -34;
   /** Pools of ink: x, z, how wide. The first is the great one. */
   static final double[][][] POOLS = {{{0, -15, 3.0}, {8, 14, 1.9}, {-13, -7, 1.9}, {13, -9, 1.9}}, {{0, -15, 3.0}, {3, 18, 1.9}, {-13, -9, 1.9}, {12, -7, 1.9}}};
   static final int[][] COTTAGE = {{-17, 16}, {17, 18}}, WELL = {{13, 20}, {-9, 23}};
   static final int[][][] TREES = {{{17, 11}, {21, 1}, {-21, -1}, {22, -11}, {-22, -15}}, {{-19, 18}, {-21, 1}, {20, 2}, {-21, -12}, {22, -12}}};
   static final int[][][] ROCKS = {{{-7, 20}, {11, 0}}, {{10, 12}, {4, 1}}};
   /** Where the bridge stands: its middle. */
   static final int[][] BRIDGE = {{0, 6}, {-11, 8}};
   /** Where the three groups lie: middle x and z. */
   static final double[][][] LAIRS = {{{2, 15}, {-2, -0.5}, {0, -10}}, {{-3, 17.5}, {-7, 0.5}, {0, -10}}};
   /** The child in the empty corner. */
   static final double CHILD_X = 21.0, CHILD_Z = 24.5;
   private static final double[][][] WAY = {{{0, 28}, {1.2, 20}, {-0.8, 12}, {0, 6}, {0, -6}}, {{0, 28}, {-3, 21}, {-9, 15}, {-11, 9}, {-9, 2}, {-3, -4}, {0, -7}}};

   private GateE7Place() {
   }

   /** Lays each block as paper or as what it becomes. */
   private static final class Brush {
      final FloorCanvas c;
      final boolean colour;

      Brush(FloorCanvas c, boolean colour) {
         this.c = c;
         this.colour = colour;
      }

      void set(int x, int y, int z, BlockState paper, BlockState colour) {
         BlockState one = this.colour ? colour : paper;
         if (one == null) {
            return;
         }
         this.c.set(x, y, z, one);
      }

      void set(int x, int y, int z, Block paper, Block colour) {
         this.set(x, y, z, paper == null ? null : paper.defaultBlockState(), colour == null ? null : colour.defaultBlockState());
      }
   }

   // ---------------------------------------------------------------- the lie of the page

   static boolean inside(double x, double z) {
      double dx = Math.abs(x) - 17.5, dz = z > 0 ? z - 21.7 : -22.0 - z;
      return dx <= 0 ? dz < 7 : dz <= 0 ? dx < 7 : Math.hypot(dx, dz) < 7;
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

   /** The ground in halves of a block: where feet stand. */
   static int halves(int x, int z) {
      double wave = 0.7 * Math.sin(x * 0.21) + 0.4 * Math.sin(x * 0.53 + 1.0);
      double y = TOP * Math.clamp((2.4 - z + wave) / 5.4, 0.0, 1.0), side = Math.max(0.0, Math.abs(x) - 25.0);
      if (side > 0.0) {
         y += side * 0.55 + 0.8 * noise(x, z, 6, 5);
      }
      return (int)Math.round(y * 2.0);
   }

   static double feet(double x, double z) {
      return halves((int)Math.floor(x + 0.5), (int)Math.floor(z + 0.5)) * 0.5;
   }

   /** Where a body this wide stands: on the highest of what is under it. */
   static double stands(double x, double z, double wide) {
      double r = wide * 0.5 + 0.05;
      return Math.max(feet(x, z), Math.max(Math.max(feet(x - r, z - r), feet(x + r, z - r)), Math.max(feet(x - r, z + r), feet(x + r, z + r))));
   }

   /** The middle of the river at this x. */
   static double river(double x, int arrangement) {
      return arrangement == 0 ? 6.0 + 1.4 * Math.sin(x * 0.17) : 9.0 + 1.8 * Math.sin(x * 0.15 + 1.0);
   }

   static boolean wet(int x, int z, int arrangement) {
      return Math.abs(x) < 26 && Math.abs(z - river(x, arrangement)) < 1.7;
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

   static double[][] way(int arrangement) {
      return WAY[arrangement];
   }

   /** How far inside a pool this is: above 0 is in it. */
   static double pool(double x, double z, int arrangement) {
      double best = -99.0;
      for (double[] p : POOLS[arrangement]) {
         double a = Math.atan2(z - p[1], x - p[0]);
         best = Math.max(best, p[2] * (1.0 + 0.09 * Math.sin(a * 5 + p[0])) - Math.hypot(x - p[0], z - p[1]));
      }
      return best;
   }

   /** The black tongue from the bottle to the great pool. */
   static boolean tongue(double x, double z) {
      double line = -15.6 - (x - 2.0) * 0.44;
      return x > 1.0 && x < 12.0 && Math.abs(z - line) < 0.95 + 0.25 * Math.sin(x * 1.3);
   }

   private static boolean by(int[] at, double x, double z, double wide, double deep) {
      return Math.abs(x - at[0]) < wide && Math.abs(z - at[1]) < deep;
   }

   /** Room for a creature, and for a wall the Blot draws: nothing stands here. */
   static boolean free(double x, double z, int arrangement) {
      if (!inside(x * 1.05, z * 1.04) || by(COTTAGE[arrangement], x, z, 6.2, 5.4) || by(WELL[arrangement], x, z, 3.0, 3.0) || by(BRIDGE[arrangement], x, z, 3.2, 4.6) || x > 9.6 && z < -15.0 && z > -25.5) {
         return false;
      }
      for (int[] t : TREES[arrangement]) {
         if (Math.hypot(x - t[0], z - t[1]) < 2.4) {
            return false;
         }
      }
      for (int[] r : ROCKS[arrangement]) {
         if (Math.hypot(x - r[0], z - r[1]) < 2.8) {
            return false;
         }
      }
      return true;
   }

   // ---------------------------------------------------------------- laying it

   static void build(FloorCanvas canvas, int arrangement, boolean colour) {
      Brush b = new Brush(canvas, colour);
      ground(b, arrangement);
      cottage(b, COTTAGE[arrangement][0], COTTAGE[arrangement][1]);
      well(b, WELL[arrangement][0], WELL[arrangement][1]);
      bridge(b, BRIDGE[arrangement][0], BRIDGE[arrangement][1]);
      for (int[] t : TREES[arrangement]) {
         tree(b, t[0], t[1]);
      }
      for (int[] r : ROCKS[arrangement]) {
         rock(b, r[0], r[1]);
      }
      bottle(b);
      castle(b);
      if (colour) {
         flowers(b, arrangement);
      }
      wall(canvas);
   }

   private static void ground(Brush b, int arrangement) {
      for (int x = -31; x <= 31; x++) {
         for (int z = -42; z <= 30; z++) {
            int halves = halves(x, z), top = Math.floorDiv(halves, 2);
            boolean half = Math.floorMod(halves, 2) == 1, way = path(x, z, arrangement) < 1.5, ink = halves == 0 && pool(x, z, arrangement) > 0 || z < -3 && (pool(x, z, arrangement) > 0 || tongue(x, z));
            for (int y = top - 3; y < top; y++) {
               boolean on = y == top - 1;
               if (on && !half && ink) {
                  b.set(x, y, z, Blocks.BLACK_CONCRETE, Blocks.GRASS_BLOCK);
               } else if (on && halves == 0 && wet(x, z, arrangement)) {
                  b.set(x, y, z, Blocks.WHITE_CONCRETE, Blocks.WATER);
               } else if (on && way) {
                  b.set(x, y, z, Blocks.QUARTZ_BRICKS, half ? Blocks.DIRT : Sculpt.hash(x, 4, z) > 0.5 ? Blocks.PACKED_MUD : Blocks.COARSE_DIRT);
               } else {
                  b.set(x, y, z, Blocks.SMOOTH_QUARTZ, on ? half ? Blocks.DIRT : Blocks.GRASS_BLOCK : halves == 0 && wet(x, z, arrangement) ? Blocks.CLAY : Blocks.DIRT);
               }
            }
            if (half) {
               b.set(x, top, z, slab(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM), slab(way ? Blocks.MUD_BRICK_SLAB : Blocks.MOSSY_COBBLESTONE_SLAB, SlabType.BOTTOM));
            }
         }
      }
   }

   private static void flowers(Brush b, int arrangement) {
      Block[] kinds = {Blocks.POPPY, Blocks.DANDELION, Blocks.CORNFLOWER, Blocks.OXEYE_DAISY, Blocks.PINK_TULIP, Blocks.AZURE_BLUET, Blocks.ALLIUM};
      for (int x = -31; x <= 31; x++) {
         for (int z = -42; z <= 30; z++) {
            int halves = halves(x, z), y = Math.floorDiv(halves, 2);
            BlockState below = b.c.exact(x, y - 1, z);
            if (Math.floorMod(halves, 2) == 1 || !b.c.empty(x, y, z) || below == null || !below.is(Blocks.GRASS_BLOCK) || Math.hypot(x, z - MIDDLE) < 1.6) {
               continue;
            }
            double h = Sculpt.hash(x, 17, z), drift = noise(x, z, 5, 23), was = pool(x, z, arrangement);
            // where ink lay, flowers stand thickest
            if (was > 0 && h < 0.75 || h < 0.02 + 0.28 * Math.max(0.0, drift - 0.5)) {
               b.c.set(x, y, z, kinds[(int)(7 * noise(x, z, 7, 41) + 2.2 * Sculpt.hash(x, 18, z)) % 7]);
            } else if (h < 0.2) {
               b.c.set(x, y, z, Blocks.SHORT_GRASS);
            }
         }
      }
   }

   /** An unseen wall round what hunters may walk on. */
   private static void wall(FloorCanvas c) {
      for (int x = -31; x <= 31; x++) {
         for (int z = -42; z <= 30; z++) {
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
               for (int y = Math.floorDiv(halves(x, z), 2); y < TOP + 14; y++) {
                  if (c.empty(x, y, z)) {
                     c.set(x, y, z, Sculpt.WALL);
                  }
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- what was drawn on it

   private static void cottage(Brush b, int cx, int cz) {
      for (int x = -4; x <= 3; x++) {
         for (int z = -3; z <= 3; z++) {
            boolean ew = x == -4 || x == 3, ns = z == -3 || z == 3;
            if (!ew && !ns) {
               b.set(cx + x, -1, cz + z, Blocks.SMOOTH_QUARTZ, Blocks.SPRUCE_PLANKS);
               continue;
            }
            for (int y = 0; y < 4; y++) {
               if (ew && ns) {
                  b.set(cx + x, y, cz + z, Blocks.QUARTZ_PILLAR, Blocks.SPRUCE_LOG);
               } else {
                  b.set(cx + x, y, cz + z, Blocks.WHITE_CONCRETE, y == 0 ? Blocks.COBBLESTONE : Blocks.WHITE_TERRACOTTA);
               }
            }
         }
      }
      // the gable, and a roof of steps from east to west
      for (int k = 0; k < 4; k++) {
         for (int x = -5; x <= 4; x++) {
            for (int e = -1; e <= 1; e += 2) {
               Direction up = e > 0 ? Direction.NORTH : Direction.SOUTH;
               b.set(cx + x, 4 + k, cz + e * (4 - k), stair(Blocks.SMOOTH_QUARTZ_STAIRS, up), stair(Blocks.BRICK_STAIRS, up));
               if (k > 0) {
                  b.set(cx + x, 3 + k, cz + e * (4 - k), turned(Blocks.SMOOTH_QUARTZ_STAIRS, up.getOpposite()), turned(Blocks.BRICK_STAIRS, up.getOpposite()));
               }
            }
            if (x == -4 || x == 3) {
               for (int z = -(3 - k); z <= 3 - k; z++) {
                  b.set(cx + x, 4 + k, cz + z, Blocks.WHITE_CONCRETE, Blocks.WHITE_TERRACOTTA);
               }
            }
         }
      }
      for (int x = -5; x <= 4; x++) {
         b.set(cx + x, 8, cz, slab(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM), slab(Blocks.BRICK_SLAB, SlabType.BOTTOM));
         b.set(cx + x, 7, cz, Blocks.SMOOTH_QUARTZ, Blocks.BRICKS);
      }
      for (int y = 6; y < 11; y++) {
         b.set(cx + 2, y, cz - 2, Blocks.QUARTZ_BRICKS, Blocks.BRICKS);
      }
      BlockState door = Blocks.IRON_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH), wood = Blocks.SPRUCE_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH);
      b.set(cx + 1, 0, cz + 3, door, wood);
      b.set(cx + 1, 1, cz + 3, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), wood.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
      for (int[] w : new int[][]{{-2, 3}, {-1, 3}, {-4, 0}, {3, 0}, {-4, -1}, {3, -1}}) {
         b.set(cx + w[0], 1, cz + w[1], Blocks.WHITE_STAINED_GLASS, Blocks.YELLOW_STAINED_GLASS);
         b.set(cx + w[0], 2, cz + w[1], Blocks.WHITE_STAINED_GLASS, Blocks.YELLOW_STAINED_GLASS);
      }
   }

   private static void well(Brush b, int cx, int cz) {
      for (int x = -1; x <= 1; x++) {
         for (int z = -1; z <= 1; z++) {
            if (x == 0 && z == 0) {
               b.set(cx, -1, cz, Blocks.BLACK_CONCRETE, Blocks.CLAY);
               b.set(cx, 0, cz, Blocks.BLACK_CONCRETE, Blocks.WATER);
            } else {
               b.set(cx + x, 0, cz + z, Blocks.QUARTZ_BRICKS, Sculpt.hash(x, 1, z) > 0.5 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE);
            }
            b.set(cx + x, 3, cz + z, slab(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM), slab(Blocks.SPRUCE_SLAB, SlabType.BOTTOM));
         }
      }
      for (int e = -1; e <= 1; e += 2) {
         for (int y = 1; y < 3; y++) {
            b.set(cx + e, y, cz, Blocks.QUARTZ_PILLAR, Blocks.STRIPPED_SPRUCE_LOG);
         }
      }
   }

   /** A bridge over a river that is only lines, for now. */
   private static void bridge(Brush b, int cx, int cz) {
      for (int x = -1; x <= 1; x++) {
         for (int z = -4; z <= 4; z++) {
            boolean foot = Math.abs(z) > 3;
            b.set(cx + x, 0, cz + z, slab(Blocks.QUARTZ_SLAB, foot ? SlabType.BOTTOM : SlabType.TOP), slab(Blocks.SPRUCE_SLAB, foot ? SlabType.BOTTOM : SlabType.TOP));
         }
      }
   }

   private static void tree(Brush b, int cx, int cz) {
      int foot = halves(cx, cz) / 2;
      for (int y = foot; y < foot + 6; y++) {
         b.set(cx, y, cz, Blocks.BONE_BLOCK, Blocks.OAK_LOG);
      }
      for (int[] r : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
         if (Sculpt.hash(cx + r[0], 5, cz + r[1]) > 0.4) {
            int y = halves(cx + r[0], cz + r[1]) / 2;
            b.set(cx + r[0], y, cz + r[1], Blocks.BONE_BLOCK, Blocks.OAK_WOOD);
         }
      }
      BlockState leaf = Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true), bloom = Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
      for (int x = -5; x <= 5; x++) {
         for (int z = -5; z <= 5; z++) {
            for (int y = 2; y <= 11; y++) {
               boolean in = false;
               for (double[] c : crown(cx)) {
                  in |= Math.hypot(Math.hypot(x - c[0], z - c[2]), y - c[1]) < c[3];
               }
               if (in && Math.abs(cx + x) <= 31 && b.c.empty(cx + x, foot + y, cz + z)) {
                  b.set(cx + x, foot + y, cz + z, Blocks.WHITE_WOOL.defaultBlockState(), Sculpt.hash(cx + x, y, cz + z) > 0.9 ? bloom : leaf);
               }
            }
         }
      }
   }

   /** The rounds a tree's crown is made of: x, y, z from its foot, and how wide. */
   static double[][] crown(int seed) {
      double s = seed % 2 == 0 ? 1 : -1;
      return new double[][]{{0, 6.4, 0, 2.7}, {-2.2 * s, 5.6, 0.4, 1.9}, {2.3 * s, 5.8, -0.3, 2.0}, {-0.9 * s, 8.4, 0, 2.1}, {0.2, 6.0, 2.0, 1.9}, {0.2, 6.2, -2.0, 1.8}};
   }

   private static void rock(Brush b, int cx, int cz) {
      for (int x = -1; x <= 1; x++) {
         for (int z = -1; z <= 0; z++) {
            int foot = halves(cx + x, cz + z) / 2;
            b.set(cx + x, foot, cz + z, Blocks.CALCITE, Sculpt.hash(x, 2, cz) > 0.5 ? Blocks.ANDESITE : Blocks.STONE);
            if (x == 0) {
               b.set(cx, foot + 1, cz + z, slab(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM), slab(Blocks.ANDESITE_SLAB, SlabType.BOTTOM));
            }
         }
      }
   }

   /** The bottle on its side, its neck to the west. What is still in it lies along the bottom. */
   private static void bottle(Brush b) {
      for (int x = 11; x <= 22; x++) {
         double r = x == 11 ? 2.4 : x < 14 ? 1.6 : x == 14 || x == 22 ? 3.0 : 3.6;
         for (int y = -4; y <= 4; y++) {
            for (int z = -4; z <= 4; z++) {
               double d = Math.hypot(y, z);
               if (d > r || y + 5 < TOP) {
                  continue;
               }
               boolean shell = d > r - 1.0 || x == 22 || x == 14 && d > 1.4, ink = y < 0;
               if (x == 11 && d < 1.2) {
                  b.set(x, y + 5, z - 20, ink || y == 0 ? Blocks.BLACK_CONCRETE : null, null);
               } else if (ink) {
                  b.set(x, y + 5, z - 20, Blocks.BLACK_CONCRETE, shell ? Blocks.LIGHT_BLUE_STAINED_GLASS : null);
               } else if (shell) {
                  b.set(x, y + 5, z - 20, x < 14 ? Blocks.SMOOTH_QUARTZ : Blocks.WHITE_STAINED_GLASS, Blocks.LIGHT_BLUE_STAINED_GLASS);
               }
            }
         }
      }
      // its label, which somebody meant to write on
      for (int x = 16; x <= 20; x++) {
         for (int y = 4; y <= 6; y++) {
            b.set(x, y, -17, Blocks.CALCITE, Blocks.CALCITE);
         }
      }
   }

   // ---------------------------------------------------------------- the castle: half of it is there

   private static void castle(Brush b) {
      tower(b, -22, -13, 24, true);
      turret(b, -10, -4);
      curtain(b, -12, 2, 14, true);
      for (int i = 0; i < 4; i++) {
         curtain(b, 3 + i * 2, 4 + i * 2, 11 - i * 3, false);
      }
      gate(b);
      if (b.colour) {
         // what was only thought of
         curtain(b, 3, 13, 14, true);
         tower(b, 12, 21, 24, true);
         turret(b, 5, 10);
      }
   }

   private static void stone(Brush b, int x, int y, int z) {
      double h = Sculpt.hash(x, y, z);
      b.set(x, y, z, Blocks.QUARTZ_BRICKS, y < TOP + 3 && h > 0.6 ? Blocks.MOSSY_STONE_BRICKS : h > 0.92 ? Blocks.CRACKED_STONE_BRICKS : h > 0.75 ? Blocks.POLISHED_ANDESITE : Blocks.STONE_BRICKS);
   }

   private static void shell(Brush b, int x0, int x1, int z0, int z1, int high) {
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            for (int y = TOP; y < TOP + high; y++) {
               if (x == x0 || x == x1 || z == z0 || z == z1 || y == TOP + high - 1) {
                  stone(b, x, y, z);
               }
            }
            boolean rim = x == x0 || x == x1 || z == z0 || z == z1;
            if (rim && Math.floorMod(x + z, 2) == 0) {
               stone(b, x, TOP + high, z);
            }
         }
      }
   }

   private static void window(Brush b, int x, int y, int z) {
      b.set(x, y, z, Blocks.BLACK_CONCRETE, Blocks.YELLOW_STAINED_GLASS);
      b.set(x, y + 1, z, Blocks.BLACK_CONCRETE, Blocks.YELLOW_STAINED_GLASS);
   }

   private static void tower(Brush b, int x0, int x1, int high, boolean roof) {
      int z0 = -41, z1 = -32;
      shell(b, x0, x1, z0, z1, high);
      for (int[] w : new int[][]{{x0 + 2, 15}, {x1 - 2, 15}, {x0 + 4, 7}, {x0 + 5, 7}}) {
         window(b, w[0], TOP + w[1], z1);
      }
      window(b, x0 < 0 ? x1 : x0, TOP + 11, -36);
      // a hat of slates, coming to a point
      for (int k = 0; k < 11; k++) {
         int in = k / 2;
         for (int x = x0 + in; x <= x1 - in; x++) {
            for (int z = z0 + in; z <= z1 - in; z++) {
               boolean rim = x == x0 + in || x == x1 - in || z == z0 + in || z == z1 - in;
               if (rim && k > 0) {
                  b.set(x, TOP + high + k, z, Blocks.SNOW_BLOCK, Sculpt.hash(x, k, z) > 0.4 ? Blocks.RED_TERRACOTTA : Blocks.BRICKS);
               }
            }
         }
      }
   }

   private static void turret(Brush b, int x0, int x1) {
      shell(b, x0, x1, -40, CASTLE + 1, 18);
      window(b, x0 + 3, TOP + 12, CASTLE + 1);
      window(b, x0 + 3, TOP + 6, CASTLE + 1);
   }

   private static void curtain(Brush b, int x0, int x1, int high, boolean crown) {
      for (int x = x0; x <= x1; x++) {
         for (int z = -38; z <= CASTLE; z++) {
            for (int y = TOP; y < TOP + high; y++) {
               if ((z == CASTLE || z == -38 || y == TOP + high - 1 || x == x1 || x == x0) && b.c.empty(x, y, z)) {
                  stone(b, x, y, z);
               }
            }
         }
         if (crown && Math.floorMod(x, 2) == 0 && b.c.empty(x, TOP + high, CASTLE)) {
            stone(b, x, TOP + high, CASTLE);
         }
      }
   }

   private static void gate(Brush b) {
      for (int x = -2; x <= 2; x++) {
         for (int y = 0; y < 7; y++) {
            if (Math.abs(x) < 2 || y < 6) {
               if (y == 6 && Math.abs(x) > 1) {
                  continue;
               }
               b.set(x, TOP + y, CASTLE, Blocks.BLACK_CONCRETE.defaultBlockState(), Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y));
            }
         }
      }
   }

   private static BlockState slab(Block block, SlabType type) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, type);
   }

   private static BlockState stair(Block block, Direction up) {
      return block.defaultBlockState().setValue(StairBlock.FACING, up);
   }

   private static BlockState turned(Block block, Direction up) {
      return stair(block, up).setValue(StairBlock.HALF, Half.TOP);
   }
}
