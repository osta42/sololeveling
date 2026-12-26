package com.sololeveling;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;

/** Kite Hill, laid of real blocks: the round hill, its path, the standing stones, the mill and the bent tree. */
final class GateE6Place {
   /** Hunters' feet on the top, the middle of the hill, and how wide the top is. */
   static final int TOP = 6, MIDDLE = -6;
   static final double CROWN = 12.0;
   static final double MILL_Z = -21.0;
   /** The first floor's ceiling, where the mill's cap turns: its foot. */
   static final int CAP = TOP + 11;
   /** Standing stones: x, z, how tall, how turned (0 broad side south, 1 broad side east). The first ones stand on the top. */
   static final double[][][] STONES = {{{-7, -10, 4, 0}, {7, -10, 3, 1}, {-7, -1, 3, 1}, {7, -1, 4, 0}, {-7, 12, 3, 0}, {8, 11, 3, 1}},
      {{0, -12, 4, 0}, {-8, -4, 3, 1}, {6, 0, 4, 0}, {-11, 12, 3, 0}, {-13, 3, 3, 1}, {12, 9, 3, 0}}};
   /** The bent tree's foot. */
   static final int[][] TREE = {{16, 4}, {15, 1}};
   /** Where the three groups lie: middle x and z. */
   static final double[][][] LAIRS = {{{0, 13}, {0, 5.5}, {0, -5}}, {{-8, 14}, {-17, 1}, {-1.5, -6.5}}};
   private static final double[][] WAY = {{0, 30}, {0, 20}, {-9, 15}, {-16, 8}, {-19, -1}, {-16, -9}, {-11, -12}, {-5, -9}};

   private GateE6Place() {
   }

   /** Whether hunters can get here: beyond, the slope goes on behind an unseen wall. */
   static boolean inside(double x, double z) {
      return Math.hypot(x, z - MIDDLE) < 26.5 || Math.abs(x) < 6.5 && z > 0.0 && z < 28.5;
   }

   private static double noise(double x, double z, double size, int seed) {
      x /= size;
      z /= size;
      int i = (int)Math.floor(x), j = (int)Math.floor(z);
      double u = x - i, w = z - j;
      u = u * u * (3 - 2 * u);
      w = w * w * (3 - 2 * w);
      return (Sculpt.hash(i, j, seed) * (1 - u) + Sculpt.hash(i + 1, j, seed) * u) * (1 - w) + (Sculpt.hash(i, j + 1, seed) * (1 - u) + Sculpt.hash(i + 1, j + 1, seed) * u) * w;
   }

   /** How high the hill is, also far outside the blocks: the country below is carved by the same rule. */
   static double rise(double x, double z) {
      double far = Math.hypot(x, z - MIDDLE), mill = Math.hypot(x, z - MILL_Z);
      double y = far < CROWN ? TOP : far < 27.0 ? TOP - (far - CROWN) * 0.4 : -(far - 27.0) * 0.9;
      if (z > MIDDLE && Math.abs(x) < 11.0) {
         // the foot goes out level to the south, where hunters come in
         double lane = Math.clamp((11.0 - Math.abs(x)) / 4.0, 0.0, 1.0);
         y = Math.max(y, (z < 29.5 ? 0.0 : -(z - 29.5) * 0.9) * lane + y * (1.0 - lane));
      }
      if (mill < 12.0) {
         y = Math.max(y, mill < 7.2 ? TOP : TOP - (mill - 7.2) * 0.9);
      }
      return y;
   }

   /** The ground in halves of a block: where feet stand. */
   static int halves(int x, int z) {
      double y = rise(x, z);
      if (y <= 0.0 || y >= TOP) {
         return (int)Math.floor(y) * 2;
      }
      return (int)Math.round(y * 2.0 + 0.7 * (noise(x, z, 5, 5) - 0.5));
   }

   /** Where feet stand. */
   static double feet(double x, double z) {
      return halves((int)Math.floor(x + 0.5), (int)Math.floor(z + 0.5)) * 0.5;
   }

   /** Where a body this wide stands: on the highest of what is under it. */
   static double stands(double x, double z, double wide) {
      double r = wide * 0.5 + 0.05;
      return Math.max(feet(x, z), Math.max(Math.max(feet(x - r, z - r), feet(x + r, z - r)), Math.max(feet(x - r, z + r), feet(x + r, z + r))));
   }

   /** How far this place is from the middle of the path. */
   static double path(double x, double z, int arrangement) {
      if (arrangement == 0) {
         return z > -1.0 ? Math.abs(x - 0.9 * Math.sin(z * 0.45)) : 99.0;
      }
      double best = 99.0;
      for (int i = 0; i + 1 < WAY.length; i++) {
         double ax = WAY[i][0], az = WAY[i][1], bx = WAY[i + 1][0] - ax, bz = WAY[i + 1][1] - az;
         double t = Math.clamp(((x - ax) * bx + (z - az) * bz) / (bx * bx + bz * bz), 0.0, 1.0);
         best = Math.min(best, Math.hypot(x - ax - bx * t, z - az - bz * t));
      }
      return best;
   }

   /** Room for a creature: nothing stands here. */
   static boolean free(double x, double z, int arrangement) {
      if (!inside(x * 1.05, MIDDLE + (z - MIDDLE) * 1.05) || Math.hypot(x, z - MILL_Z) < 7.5 || Math.hypot(x - TREE[arrangement][0], z - TREE[arrangement][1]) < 3.0) {
         return false;
      }
      for (double[] stone : STONES[arrangement]) {
         if (Math.hypot(x - stone[0], z - stone[1]) < 2.4) {
            return false;
         }
      }
      return true;
   }

   static void build(FloorCanvas c, int arrangement) {
      ground(c, arrangement);
      mill(c);
      yard(c);
      for (double[] stone : STONES[arrangement]) {
         stone(c, (int)stone[0], (int)stone[1], (int)stone[2], stone[3] == 0);
      }
      tree(c, TREE[arrangement][0], TREE[arrangement][1]);
      flowers(c, arrangement);
      wall(c);
   }

   // ---------------------------------------------------------------- the hill

   private static void ground(FloorCanvas c, int arrangement) {
      for (int x = -31; x <= 31; x++) {
         for (int z = -34; z <= 30; z++) {
            int halves = halves(x, z), top = Math.floorDiv(halves, 2);
            boolean half = Math.floorMod(halves, 2) == 1;
            double path = path(x, z, arrangement) - 0.7 * noise(x, z, 3, 31);
            boolean yard = Math.hypot(x, z - MILL_Z) < 6.6;
            Block turf = noise(x, z, 6, 11) > 0.62 && Sculpt.hash(x, 3, z) > 0.3 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK;
            Block on = path < 1.3 || yard && Sculpt.hash(x, 5, z) > 0.35 ? Sculpt.hash(x, 4, z) > 0.55 ? Blocks.PACKED_MUD : Sculpt.hash(x, 6, z) > 0.5 ? Blocks.DIRT_PATH : Blocks.COARSE_DIRT : turf;
            if (on == Blocks.DIRT_PATH) {
               // a path is a little lower than a block: only where it lies flat
               on = half ? Blocks.PACKED_MUD : Blocks.ROOTED_DIRT;
            }
            for (int y = Math.max(-16, top - 4); y < top; y++) {
               c.set(x, y, z, y == top - 1 ? half ? Blocks.DIRT : on : y > top - 3 ? Blocks.DIRT : Blocks.STONE);
            }
            if (half) {
               // half steps: worn earth on the path, mossy stone in the turf
               c.set(x, top, z, slab(path < 1.3 ? Blocks.MUD_BRICK_SLAB : Blocks.MOSSY_COBBLESTONE_SLAB));
            }
         }
      }
   }

   private static void flowers(FloorCanvas c, int arrangement) {
      Block[] kinds = {Blocks.POPPY, Blocks.DANDELION, Blocks.CORNFLOWER, Blocks.OXEYE_DAISY, Blocks.ORANGE_TULIP, Blocks.AZURE_BLUET};
      for (int x = -31; x <= 31; x++) {
         for (int z = -34; z <= 30; z++) {
            int halves = halves(x, z), y = Math.floorDiv(halves, 2);
            if (Math.floorMod(halves, 2) == 1 || !c.empty(x, y, z) || path(x, z, arrangement) < 2.0 || Math.hypot(x, z - MILL_Z) < 6.6 || z > 20 && Math.abs(x) < 4) {
               continue;
            }
            BlockState below = c.exact(x, y - 1, z);
            if (below == null || !below.is(Blocks.GRASS_BLOCK) && !below.is(Blocks.MOSS_BLOCK)) {
               continue;
            }
            double h = Sculpt.hash(x, 17, z), drift = noise(x, z, 5, 23);
            if (h < 0.16) {
               c.set(x, y, z, Blocks.SHORT_GRASS);
            } else if (h < 0.17 + 0.2 * Math.max(0.0, drift - 0.45)) {
               c.set(x, y, z, kinds[(int)(6 * noise(x, z, 9, 41) + 1.4 * Sculpt.hash(x, 18, z)) % 6]);
            }
         }
      }
   }

   /** An unseen wall where the slope steepens. */
   private static void wall(FloorCanvas c) {
      for (int x = -31; x <= 31; x++) {
         for (int z = -34; z <= 30; z++) {
            if (inside(x, z)) {
               continue;
            }
            boolean edge = false;
            for (int a = -1; a <= 1; a++) {
               for (int b = -1; b <= 1; b++) {
                  edge |= inside(x + a, z + b);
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

   // ---------------------------------------------------------------- what stands on it

   private static void stone(FloorCanvas c, int x, int z, int high, boolean south) {
      int y = halves(x, z) / 2;
      for (int i = 0; i < 2; i++) {
         int px = south ? x - i : x, pz = south ? z : z - i, base = Math.min(y, halves(px, pz) / 2);
         for (int k = base - 1; k < y + high - (i == 1 ? 1 : 0); k++) {
            double h = Sculpt.hash(px, k, pz);
            c.set(px, k, pz, k <= y && h > 0.3 ? Blocks.MOSSY_COBBLESTONE : h > 0.75 ? Blocks.STONE : h > 0.35 ? Blocks.ANDESITE : h > 0.12 ? Blocks.TUFF : Blocks.COBBLESTONE);
         }
      }
      // a shoulder of slab on the lower half
      c.set(south ? x - 1 : x, y + high - 1, south ? z : z - 1, slab(Blocks.ANDESITE_SLAB));
   }

   private static void mill(FloorCanvas c) {
      int mz = (int)MILL_Z, wall = CAP;
      c.clear(-6, TOP, mz - 6, 6, wall + 1, mz + 6);
      for (int y = TOP - 2; y < wall; y++) {
         double r = 4.45 - Math.max(0, y - TOP - 2) * 0.13;
         for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
               double d = Math.hypot(x, z);
               if (d > r + 0.35) {
                  continue;
               }
               boolean shell = d > r - 0.75;
               if (!shell) {
                  if (y == TOP - 1 || y == TOP + 4 || y == TOP + 8) {
                     c.set(x, y, mz + z, Blocks.SPRUCE_PLANKS);
                  }
                  continue;
               }
               double h = Sculpt.hash(x, y, z);
               boolean beam = y == TOP + 4 || y == wall - 1;
               c.set(x, y, mz + z, y < TOP + 2 ? h > 0.6 ? Blocks.MOSSY_COBBLESTONE : h > 0.3 ? Blocks.COBBLESTONE : Blocks.STONE_BRICKS
                  : beam ? Blocks.STRIPPED_SPRUCE_WOOD : (x == 0 || z == 0) && y > TOP + 4 ? Blocks.SPRUCE_WOOD : h > 0.72 ? Blocks.CALCITE : Blocks.WHITE_TERRACOTTA);
            }
         }
      }
      // the gallery round it, on struts
      for (int x = -6; x <= 6; x++) {
         for (int z = -6; z <= 6; z++) {
            double d = Math.hypot(x, z);
            if (d > 4.3 && d < 6.4) {
               c.set(x, TOP + 4, mz + z, slab(Blocks.SPRUCE_SLAB, SlabType.TOP));
               if (d > 5.45) {
                  c.set(x, TOP + 5, mz + z, Blocks.SPRUCE_FENCE);
               }
            }
         }
      }
      for (int[] s : new int[][]{{4, 4}, {-4, 4}, {4, -4}, {-4, -4}}) {
         for (int y = TOP; y < TOP + 4; y++) {
            c.set(s[0], y, mz + s[1], y == TOP + 3 ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.SPRUCE_FENCE);
         }
      }
      // door to the south, with a step and a lantern; round windows of yellow glass
      BlockState door = Blocks.SPRUCE_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH);
      for (int z = 3; z <= 5; z++) {
         c.air(0, TOP, mz + z);
         c.air(0, TOP + 1, mz + z);
      }
      c.set(0, TOP, mz + 4, door);
      c.set(0, TOP + 1, mz + 4, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
      c.set(0, TOP + 3, mz + 5, lantern(true));
      for (int[] w : new int[][]{{0, 4}, {4, 0}, {-4, 0}, {0, -4}}) {
         c.set(w[0], TOP + 6, mz + w[1], Blocks.YELLOW_STAINED_GLASS);
         c.set(w[0], TOP + 7, mz + w[1], Blocks.YELLOW_STAINED_GLASS);
      }
      c.set(3, TOP + 2, mz + 3, Blocks.SPRUCE_WOOD);
      c.set(-3, TOP + 2, mz + 3, Blocks.SPRUCE_WOOD);
      // inside: a lamp, a ladder, bolts of cloth
      c.set(0, TOP + 3, mz, lantern(true));
      c.set(0, TOP + 7, mz, lantern(true));
      for (int y = TOP; y < TOP + 4; y++) {
         c.set(3, y, mz, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.WEST));
      }
      Block[] bolts = {Blocks.RED_WOOL, Blocks.YELLOW_WOOL, Blocks.LIGHT_BLUE_WOOL, Blocks.WHITE_WOOL};
      for (int i = 0; i < 4; i++) {
         c.set(-2 + i % 2, TOP + i / 2, mz - 3, bolts[i]);
      }
      c.set(-3, TOP, mz - 1, Blocks.LOOM);
   }

   /** What he works with, behind and beside the mill. */
   private static void yard(FloorCanvas c) {
      int z = (int)MILL_Z;
      put(c, 6, z + 1, Blocks.BARREL);
      put(c, 6, z, Blocks.COMPOSTER);
      put(c, -6, z + 2, Blocks.HAY_BLOCK);
      put(c, -6, z + 1, Blocks.HAY_BLOCK);
      put(c, -7, z + 1, Blocks.HAY_BLOCK);
      put(c, 3, z - 6, Blocks.CARTOGRAPHY_TABLE);
      put(c, 4, z - 6, Blocks.CRAFTING_TABLE);
      put(c, 5, z - 5, Blocks.BARREL);
      for (int side = -1; side <= 1; side += 2) {
         int y = halves(side * 7, z - 3) / 2;
         c.set(side * 7, y, z - 3, Blocks.SPRUCE_FENCE);
         c.set(side * 7, y + 1, z - 3, lantern(false));
      }
      // bamboo for spars, growing where the mill keeps the wind off
      for (int[] b : new int[][]{{-4, -7}, {-3, -8}, {-5, -8}, {-2, -7}}) {
         int y = halves(b[0], z + b[1]) / 2;
         for (int k = 0; k < 4 + (b[0] & 1); k++) {
            c.set(b[0], y + k, z + b[1], Blocks.BAMBOO_BLOCK);
         }
      }
   }

   private static void put(FloorCanvas c, int x, int z, Block block) {
      int halves = halves(x, z), y = Math.floorDiv(halves, 2);
      if (Math.floorMod(halves, 2) == 1) {
         c.set(x, y, z, Blocks.PACKED_MUD);
         y++;
      }
      c.set(x, y, z, block);
   }

   /** One old thorn that has grown the way the wind blows most: eastwards. */
   private static void tree(FloorCanvas c, int x, int z) {
      int y = halves(x, z) / 2;
      BlockState bark = Blocks.OAK_WOOD.defaultBlockState(), lying = Blocks.OAK_WOOD.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
      int[][] trunk = {{0, -1, 0}, {0, 0, 0}, {0, 1, 0}, {0, 2, 0}, {1, 2, 0}, {1, 3, 0}, {2, 3, 0}, {2, 4, 0}, {3, 4, 0}, {3, 5, 0}, {4, 5, 0}, {4, 5, 1}, {2, 5, 0}, {2, 5, -1}, {3, 6, 0}, {2, 6, -1}};
      for (int[] t : trunk) {
         c.set(x + t[0], y + t[1], z + t[2], t[1] < 3 ? bark : lying);
      }
      double[][] crowns = {{4.2, 6.2, 0.6, 2.5}, {2.6, 6.6, -1.8, 2.0}, {6.6, 6.4, 0.2, 1.8}};
      for (double[] k : crowns) {
         for (int a = -4; a <= 4; a++) {
            for (int b = -2; b <= 2; b++) {
               for (int d = -4; d <= 4; d++) {
                  int px = x + (int)Math.round(k[0]) + a, py = y + (int)Math.round(k[1]) + b, pz = z + (int)Math.round(k[2]) + d;
                  if (px <= 31 && Math.sqrt(a * a * 0.8 + b * b * 2.4 + d * d) < k[3] + 0.4 * Sculpt.hash(px, py, pz) && c.empty(px, py, pz)) {
                     c.set(px, py, pz, (Sculpt.hash(px, py + 9, pz) > 0.72 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.OAK_LEAVES).defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
                  }
               }
            }
         }
      }
   }

   private static BlockState slab(Block block) {
      return slab(block, SlabType.BOTTOM);
   }

   private static BlockState slab(Block block, SlabType type) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, type);
   }

   private static BlockState lantern(boolean hanging) {
      return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, hanging);
   }
}
