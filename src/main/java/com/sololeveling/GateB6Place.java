package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * The back of the giant in blocks (docs/gates/b6-walking-hill.md, sections 2 and 4), in both its arrangements: hips, spine,
 * crofts, orchard, the two panniers, the girth across it and the ground between the shoulder blades. Its head and its
 * limbs, the harness and the land below are drawn ({@link GateB6Shapes}).
 */
final class GateB6Place {
   /** The middle of the Lord's ground and how far it goes; the hawthorn on it. */
   static final int GZ = -28, TREE_X = -8, TREE_Z = -28;
   static final double ROUND = 19;
   /** The girth: the strap across the back, and half the width of its gate. */
   static final int GIRTH = -9, GATE = 3;
   /** The panniers: their middle, half width and half length. */
   static final int PX = 44, PZ = 12, PW = 6, PL = 8;
   /** Knobs of the spine: z, half length, height. */
   private static final double[][] SPINE = {{37, 3.6, 3.4}, {30, 3.8, 4.4}, {22.5, 3.6, 5.0}, {6.5, 3.8, 4.8}, {-1, 3.4, 4.0}};
   private static final double[][] EDGE = {{58, 13}, {52, 25}, {44, 32}, {34, 32}, {22, 30}, {10, 31}, {-5, 36}, {-18, 43}, {-28, 45}, {-38, 41}, {-46, 28}, {-51, 17}, {-60, 14}, {-66, 13}};

   private GateB6Place() {
   }

   record Cell(int x, int y, int z, BlockState state) {
   }

   private static double n(double a, double b, double s, int seed) {
      return Sculpt.blob((int)Math.round((a + 400) * 5 / s), (int)Math.round((b + 400) * 8 / s), seed);
   }

   private static double h(int a, int b, int seed) {
      return Sculpt.hash(a, seed, b);
   }

   /** How far the back goes to either side here; 0 beyond its ends. */
   static double half(double z) {
      for (int i = 0; i + 1 < EDGE.length; i++) {
         if (z <= EDGE[i][0] && z >= EDGE[i + 1][0]) {
            double t = (EDGE[i][0] - z) / (EDGE[i][0] - EDGE[i + 1][0]);
            return EDGE[i][1] + (EDGE[i + 1][1] - EDGE[i][1]) * t * t * (3 - 2 * t);
         }
      }
      return 0;
   }

   private static boolean ground(int x, int z) {
      return Math.hypot(x, z - GZ) < ROUND + 1;
   }

   /** The height of the ground: feet stand here. Below -20 there is none. */
   static int top(int x, int z) {
      double w = half(z) + (z > -46 ? 2.2 * (n(x < 0 ? -30 : 30, z, 7, 3) - 0.5) : 0), in = w - Math.abs(x);
      if (in < 0 || w == 0) {
         return -99;
      }
      double y = 0;
      // the hips, where hunters come in
      if (z >= 45) {
         y = Math.min(5, z - 44);
      }
      // shoulder blades
      double sx = (Math.abs(x) - 34) / 11.5, sz = (z + 25) / 15.0, blade = 1 - sx * sx - sz * sz;
      if (blade > 0 && !ground(x, z)) {
         y = Math.max(y, Math.round(6.4 * Math.sqrt(blade) + n(x, z, 6, 9) - 0.5));
      }
      // small swellings, off every way one walks
      if (y == 0 && z < 42 && z > -6 && Math.abs(x) > 24 && in > 3 && !(Math.abs(z - PZ) < 5) && n(x, z, 7, 21) > 0.63) {
         y = 1;
      }
      if (z < -51) {
         y = Math.round((-51 - z) * 0.45);
      }
      if (in < 3 && z < 53) {
         y = Math.min(y, Math.floor(in) - 3);
      }
      return (int)y;
   }

   // ---------------------------------------------------------------- what a block is

   private static BlockState leaves(Block block) {
      return block.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
   }

   private static BlockState log(Block block, Direction.Axis axis) {
      return block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   private static BlockState stair(Block block, Direction facing) {
      return block.defaultBlockState().setValue(StairBlock.FACING, facing);
   }

   private static BlockState slab(Block block, boolean top) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
   }

   private static Block turf(int x, int z) {
      double q = n(x, z, 6, 5), p = path(x, z);
      if (p < 1.3 + h(x, z, 7) * 0.8) {
         return h(x, z, 8) > 0.35 ? Blocks.DIRT_PATH : Blocks.COARSE_DIRT;
      }
      return q > 0.66 ? Blocks.MOSS_BLOCK : h(x, z, 9) > 0.965 ? Blocks.MOSSY_COBBLESTONE : Blocks.GRASS_BLOCK;
   }

   private static Block flesh(int x, int y, int z) {
      double q = n(x + y * 1.7, z - y, 6, 4);
      return q > 0.62 ? Blocks.MOSS_BLOCK : q > 0.5 ? Blocks.MOSSY_COBBLESTONE : q > 0.36 ? Blocks.STONE : q > 0.25 ? Blocks.ANDESITE : Blocks.TUFF;
   }

   private static final double[][][] WAYS = {{{0, 52}, {0, 43}, {-9, 38}, {-15, 28}, {-13, 19}, {0, 14}, {12, 9}, {13, 2}, {7, -4}, {0, -8}, {0, -40}}, {{0, 52}, {0, 43}, {9, 38}, {15, 28}, {13, 19}, {0, 14}, {-12, 9}, {-13, 2}, {-7, -4}, {0, -8}, {0, -40}}};

   /** How far it is to one of the trodden paths: both ways round were walked once. */
   private static double path(double x, double z) {
      double best = 99;
      for (double[][] way : WAYS) {
         for (int i = 0; i + 1 < way.length; i++) {
            double ax = way[i][0], az = way[i][1], dx = way[i + 1][0] - ax, dz = way[i + 1][1] - az, t = Math.clamp(((x - ax) * dx + (z - az) * dz) / (dx * dx + dz * dz), 0, 1);
            best = Math.min(best, Math.hypot(x - ax - dx * t + 0.9 * Math.sin(z * 0.5), z - az - dz * t));
         }
      }
      return best;
   }

   // ---------------------------------------------------------------- building

   static void build(FloorCanvas c, int arr) {
      hull(c);
      steps(c);
      spine(c);
      neck(c);
      crofts(c);
      orchard(c);
      pannier(c, -1, arr == 1);
      pannier(c, 1, arr == 0);
      girth(c);
      closed(c, arr);
      meadow(c);
      trees(c);
      lights(c);
   }

   private static void hull(FloorCanvas c) {
      for (int x = -48; x <= 48; x++) {
         for (int z = -66; z <= 58; z++) {
            int t = top(x, z);
            if (t < -20) {
               continue;
            }
            int low = t;
            boolean rim = false;
            for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
               int o = top(x + d[0], z + d[1]);
               rim |= o < -20;
               low = Math.min(low, o < -20 ? t : o);
            }
            for (int y = Math.min(low, t - 2); y <= t; y++) {
               c.set(x, y - 1, z, y == t ? turf(x, z) : t - y < 2 ? Blocks.DIRT : flesh(x, y, z));
            }
            if (rim) {
               // its sides: they bulge, and then draw in under it
               double wide = Math.abs(x), way = z > 50 || z < -58 ? 1 : 0;
               for (int y = t - 2; y > -30; y--) {
                  double d = (-y - 3) / 27.0, out = 2.6 * Math.sin(Math.min(1, d * 1.5) * Math.PI) - 11 * d * d + 1.4 * n(z, y, 5, 8);
                  int px = way == 1 && wide < half(z) - 2 ? x : (int)Math.round(Math.signum(x) * (wide + out)), pz = z + (int)Math.round((z > 50 ? 1 : z < -58 ? -1 : 0) * out * 0.7);
                  for (int k = 0; k < 2; k++) {
                     int qx = px - (int)Math.signum(x) * k;
                     if (c.empty(qx, y, pz)) {
                        c.set(qx, y, pz, flesh(qx, y, pz));
                     }
                  }
                  if (h(x * 3 + y, z, 11) > 0.93 && Math.abs(px) < 50) {
                     c.put(px + (int)Math.signum(x), y, pz, Blocks.MOSS_BLOCK);
                  }
               }
            }
         }
      }
   }

   private static void steps(FloorCanvas c) {
      for (int k = 0; k < 5; k++) {
         for (int x = -2; x <= 2; x++) {
            // z 45 stands at 1 ... z 49 at 5
            c.set(x, k, 45 + k, stair(h(x, k, 3) > 0.4 ? Blocks.MOSSY_COBBLESTONE_STAIRS : Blocks.COBBLESTONE_STAIRS, Direction.SOUTH));
         }
         for (int s = -1; s <= 1; s += 2) {
            c.set(s * 3, k + 1, 45 + k, Blocks.MOSSY_COBBLESTONE_WALL);
         }
      }
      // where somebody used to wait, looking ahead: two stones and a lintel, behind the way in
      for (int s = -1; s <= 1; s += 2) {
         for (int y = 5; y < 10; y++) {
            c.set(s * 3, y, 56, y == 7 ? Blocks.CHISELED_STONE_BRICKS : Blocks.MOSSY_STONE_BRICKS);
            c.set(s * 4, y, 56, y < 7 ? Blocks.MOSSY_STONE_BRICKS : Blocks.AIR);
         }
      }
      for (int x = -4; x <= 4; x++) {
         c.set(x, 10, 56, h(x, 1, 2) > 0.5 ? Blocks.MOSSY_STONE_BRICKS : Blocks.STONE_BRICKS);
      }
   }

   private static void spine(FloorCanvas c) {
      for (double[] k : SPINE) {
         for (int x = -5; x <= 5; x++) {
            for (int z = (int)(k[0] - 6); z <= k[0] + 6; z++) {
               for (int y = 0; y < 7; y++) {
                  double q = x * x / 10.5 + (z - k[0]) * (z - k[0]) / (k[1] * k[1]) + y * y / (k[2] * k[2]);
                  if (q < 1 + 0.16 * h(x * 7 + y, z, 14)) {
                     double r = x * x / 10.5 + (z - k[0]) * (z - k[0]) / (k[1] * k[1]) + (y + 1) * (y + 1) / (k[2] * k[2]);
                     c.set(x, y, z, r >= 1.05 ? h(x, z, 15) > 0.3 ? Blocks.MOSS_BLOCK : Blocks.MOSSY_COBBLESTONE : h(x + y, z, 16) > 0.55 ? Blocks.CALCITE : h(x, z + y, 17) > 0.5 ? Blocks.DIORITE : Blocks.TUFF);
                  }
               }
            }
         }
      }
      // between them, a dry wall that shepherds built: the back has a left and a right
      for (int z = -4; z <= 38; z++) {
         if (z > 11 && z < 18) {
            continue;
         }
         for (int x = 0; x <= 1; x++) {
            for (int y = 0; y < 3; y++) {
               c.put(x, y, z, y == 2 ? Blocks.MOSSY_COBBLESTONE : h(z, y, 18) > 0.5 ? Blocks.COBBLESTONE : Blocks.MOSSY_COBBLESTONE);
            }
         }
      }
      for (int s = -1; s <= 1; s += 2) {
         for (int y = 0; y < 4; y++) {
            c.set(s * 2, y, 11, y == 3 ? Blocks.MOSSY_STONE_BRICK_SLAB : Blocks.MOSSY_STONE_BRICKS);
            c.set(s * 2, y, 18, y == 3 ? Blocks.MOSSY_STONE_BRICK_SLAB : Blocks.MOSSY_STONE_BRICKS);
         }
      }
   }

   /** The collar behind the Lord's seat, and the seat. */
   private static void neck(FloorCanvas c) {
      for (int x = -19; x <= 19; x++) {
         double w = 19 - Math.abs(x);
         int high = (int)Math.round(3 + 4 * Math.sqrt(Math.max(0, 1 - x * x / 361.0)));
         for (int z = -51; z <= -49; z++) {
            for (int y = Math.max(-6, Math.min(0, top(x, z)) - (w < 5 ? 3 : 0)); y <= high - (z == -50 ? 0 : 1); y++) {
               c.set(x, y, z, y >= high - 1 ? Blocks.DARK_OAK_PLANKS : Math.floorMod(x, 6) == 0 ? Blocks.CUT_COPPER : z == -49 && y == 2 ? Blocks.BLACK_TERRACOTTA : h(x, y, 19) > 0.5 ? Blocks.BROWN_TERRACOTTA : Blocks.BROWN_WOOL);
            }
         }
      }
      // the nape: rooted earth and sore ground where he sits
      for (int x = -5; x <= 5; x++) {
         for (int z = -48; z <= -38; z++) {
            double d = Math.hypot(x, z + 43);
            if (d < 5.2) {
               c.set(x, -1, z, h(x, z, 20) > 0.45 ? Blocks.ROOTED_DIRT : h(x, z, 22) > 0.4 ? Blocks.MANGROVE_ROOTS : Blocks.RED_TERRACOTTA);
            }
         }
      }
   }

   // ---------------------------------------------------------------- those who lived on it

   private static void croft(FloorCanvas c, int x0, int z0, int wide, int deep, boolean fallen, boolean opensEast) {
      int x1 = x0 + wide, z1 = z0 + deep;
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            boolean side = x == x0 || x == x1 || z == z0 || z == z1;
            c.set(x, -1, z, side ? Blocks.COBBLESTONE : h(x, z, 23) > 0.5 ? Blocks.SPRUCE_PLANKS : Blocks.PACKED_MUD);
            for (int y = 0; y < 3; y++) {
               if (side && !(fallen && y > (int)(h(x, z, 24) * 4) - (x == x1 ? 1 : 0))) {
                  c.set(x, y, z, h(x + y, z, 25) > 0.62 ? Blocks.MOSSY_COBBLESTONE : h(x, z + y, 26) > 0.6 ? Blocks.STONE : Blocks.COBBLESTONE);
               }
            }
         }
      }
      int door = opensEast ? x1 : x0, mid = (z0 + z1) / 2;
      Direction out = opensEast ? Direction.EAST : Direction.WEST;
      for (int y = 0; y < 2; y++) {
         c.set(door, y, mid, Blocks.SPRUCE_DOOR.defaultBlockState().setValue(DoorBlock.FACING, out.getOpposite()).setValue(DoorBlock.OPEN, true).setValue(DoorBlock.HALF, y == 0 ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER));
      }
      if (fallen) {
         c.air(door, 0, mid);
         c.air(door, 1, mid);
         c.set(x0 + 2, 0, z0 + 2, Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
         c.set(x0 + 1, 0, z1 - 1, log(Blocks.SPRUCE_LOG, Direction.Axis.X));
         c.set(x0 + 2, 0, z1 - 1, log(Blocks.SPRUCE_LOG, Direction.Axis.X));
         return;
      }
      for (int z : new int[] {z0, z1}) {
         c.set((x0 + x1) / 2, 1, z, Blocks.GLASS_PANE);
      }
      // a roof of turf, in steps over the ridge
      int half = (wide + 2) / 2;
      for (int k = 0; k <= half; k++) {
         for (int z = z0 - 1; z <= z1 + 1; z++) {
            for (int x : new int[] {x0 - 1 + k, x1 + 1 - k}) {
               if (k < half || Math.abs(x0 - 1 + k - (x1 + 1 - k)) <= 1) {
                  c.set(x, 3 + k / 2, z, k % 2 == 0 ? slab(Blocks.SPRUCE_SLAB, false) : h(x, z, 27) > 0.35 ? Blocks.MOSS_BLOCK.defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState());
               }
            }
         }
         for (int z : new int[] {z0, z1}) {
            for (int x = x0 + k; x <= x1 - k; x++) {
               c.put(x, 3 + k / 2, z, Blocks.COBBLESTONE);
            }
         }
      }
      for (int y = 0; y < 7; y++) {
         c.set(opensEast ? x0 : x1, y, z0 + 1, y == 6 ? Blocks.COBBLESTONE_WALL : Blocks.COBBLESTONE);
      }
      // what was left indoors
      int in = opensEast ? x0 + 1 : x1 - 1;
      c.set(in, 0, z1 - 1, Blocks.BARREL);
      c.set(in, 0, z0 + 2, Blocks.CRAFTING_TABLE);
      c.set(in, 1, z1 - 1, Blocks.LANTERN.defaultBlockState());
   }

   private static void crofts(FloorCanvas c) {
      croft(c, -28, 30, 6, 6, false, true);
      croft(c, -28, 18, 5, 6, false, true);
      croft(c, -12, 33, 5, 5, true, false);
      // a fold for the sheep, and a kitchen garden
      for (int x = -11; x <= -5; x++) {
         for (int z = 21; z <= 28; z++) {
            if ((x == -11 || x == -5 || z == 21 || z == 28) && !(x == -11 && z > 22 && z < 27)) {
               c.put(x, 0, z, h(x, z, 28) > 0.3 ? Blocks.MOSSY_COBBLESTONE_WALL : Blocks.COBBLESTONE_WALL);
            }
         }
      }
      c.put(-6, 0, 22, Blocks.HAY_BLOCK);
      c.put(-7, 0, 22, Blocks.HAY_BLOCK);
      c.put(-6, 1, 22, Blocks.HAY_BLOCK);
      c.put(-6, 0, 27, Blocks.CAULDRON);
      for (int x = -27; x <= -23; x++) {
         for (int z = 26; z <= 28; z++) {
            c.set(x, -1, z, Blocks.COARSE_DIRT);
            c.put(x, 0, z, z == 27 ? Blocks.SWEET_BERRY_BUSH : h(x, z, 29) > 0.5 ? Blocks.FERN : Blocks.OXEYE_DAISY);
         }
      }
      c.put(-20, 0, 32, Blocks.COMPOSTER);
      c.put(-21, 0, 36, Blocks.BARREL);
      c.put(-22, 0, 23, Blocks.HAY_BLOCK);
   }

   private static void orchard(FloorCanvas c) {
      // seven stones in a ring; who set them up is not known
      for (int i = 0; i < 7; i++) {
         double a = Math.PI * 2 * i / 7 + 0.3;
         int x = 16 + (int)Math.round(Math.cos(a) * 7.2), z = 28 + (int)Math.round(Math.sin(a) * 7.2), high = 3 + (int)(h(i, 1, 31) * 3);
         for (int y = 0; y < high; y++) {
            c.set(x, y, z, y == high - 1 ? Blocks.MOSSY_COBBLESTONE : h(i, y, 32) > 0.5 ? Blocks.STONE : Blocks.ANDESITE);
         }
         c.put(x + (i % 2 == 0 ? 1 : -1), 0, z, h(i, 2, 33) > 0.4 ? Blocks.STONE : Blocks.MOSSY_COBBLESTONE);
      }
      // a well of rain
      for (int x = 23; x <= 28; x++) {
         for (int z = 18; z <= 23; z++) {
            double d = Math.hypot(x - 25.5, z - 20.5);
            if (d < 3.2) {
               c.set(x, -1, z, d < 2.2 ? Blocks.WATER : Blocks.MOSSY_COBBLESTONE);
               c.set(x, -2, z, Blocks.CLAY);
            }
         }
      }
      for (int[] b : new int[][] {{26, 32}, {27, 34}}) {
         c.put(b[0], 0, b[1], Blocks.SPRUCE_FENCE);
         c.set(b[0], 1, b[1], Blocks.BEE_NEST.defaultBlockState().setValue(BeehiveBlock.FACING, Direction.WEST));
      }
   }

   /** One of the two baskets at its sides, as big as a barn, and the gangway to one of them. */
   private static void pannier(FloorCanvas c, int s, boolean bridge) {
      for (int a = -PW; a <= PW; a++) {
         for (int b = -PL; b <= PL; b++) {
            boolean edge = Math.abs(a) == PW || Math.abs(b) == PL;
            int x = s * PX + a, z = PZ + b;
            for (int y = -9; y <= 1; y++) {
               double in = y < -1 ? (-1 - y) * 0.22 : 0;
               if (edge && !(Math.abs(a) == PW && Math.abs(b) == PL)) {
                  int px = Math.abs(a) == PW ? s * PX + (int)Math.round(Math.signum(a) * (PW - in)) : x, pz = Math.abs(b) == PL ? PZ + (int)Math.round(Math.signum(b) * (PL - in)) : z;
                  c.set(px, y, pz, y == 1 ? log(Blocks.STRIPPED_SPRUCE_LOG, Math.abs(a) == PW ? Direction.Axis.Z : Direction.Axis.X) : Math.floorMod(a + b + y, 2) == 0 ? Blocks.BAMBOO_MOSAIC.defaultBlockState() : log(Blocks.STRIPPED_BAMBOO_BLOCK, Direction.Axis.Y));
               }
            }
            if (!edge) {
               c.set(x, -1, z, Math.floorMod(b, 4) == 0 ? Blocks.SPRUCE_PLANKS : Blocks.OAK_PLANKS);
            } else if (Math.abs(a) == PW && Math.abs(b) == PL) {
               for (int y = -9; y <= 2; y++) {
                  c.set(x, y, z, Blocks.SPRUCE_LOG);
               }
            }
         }
      }
      // what it carries: sacks of wool, crates, a roll of cloth, all for a market that is long over
      int out = s;
      for (int[] o : new int[][] {{4, -6, 0}, {4, -5, 0}, {4, -6, 1}, {3, -6, 0}}) {
         c.set(s * PX + out * o[0], o[2], PZ + o[1], o[2] == 1 ? Blocks.WHITE_WOOL : Blocks.LIGHT_GRAY_WOOL);
      }
      for (int[] o : new int[][] {{5, 5, 0}, {4, 6, 0}, {5, 6, 0}, {5, 6, 1}}) {
         c.set(s * PX + out * o[0], o[2], PZ + o[1], o[2] == 1 ? Blocks.BARREL : Blocks.HAY_BLOCK);
      }
      c.set(s * PX - out * 4, 0, PZ + 6, Blocks.RED_WOOL);
      c.set(s * PX - out * 4, 0, PZ - 6, Blocks.CARTOGRAPHY_TABLE);
      if (bridge) {
         for (int x = 27; x <= PX - PW; x++) {
            for (int b = -2; b <= 2; b++) {
               c.set(s * x, -1, PZ + b, x % 4 == 0 ? Blocks.SPRUCE_PLANKS : Blocks.OAK_PLANKS);
               for (int y = 0; y < 4; y++) {
                  c.air(s * x, y, PZ + b);
               }
            }
            if (x > 28) {
               for (int b = -3; b <= 3; b += 6) {
                  if (top(s * x, PZ + b) < 0 && x < PX - PW) {
                     c.set(s * x, -1, PZ + b, log(Blocks.SPRUCE_LOG, Direction.Axis.X));
                     c.set(s * x, 0, PZ + b, Blocks.SPRUCE_FENCE);
                  }
               }
            }
         }
      }
   }

   /** The strap that holds the harness on. It lies across the whole back; its gate is under the spine's end. */
   private static void girth(FloorCanvas c) {
      for (int x = -44; x <= 44; x++) {
         for (int z = GIRTH - 1; z <= GIRTH + 1; z++) {
            int t = top(x, z);
            if (t < -20) {
               continue;
            }
            for (int y = Math.min(t, 0) - 1; y < Math.max(t, 0) + 4; y++) {
               if (Math.abs(x) < GATE + 1 && y >= 0) {
                  continue;
               }
               if (y >= t) {
                  c.set(x, y, z, y == Math.max(t, 0) + 3 ? Blocks.DARK_OAK_PLANKS : Math.floorMod(x, 7) == 0 && z == GIRTH + 1 && y - Math.max(t, 0) == 1 ? Blocks.CUT_COPPER : h(x, y + z, 35) > 0.55 ? Blocks.BROWN_TERRACOTTA : Blocks.BROWN_WOOL);
               }
            }
         }
      }
      // the buckle's frame
      for (int s = -1; s <= 1; s += 2) {
         for (int y = 0; y < 6; y++) {
            for (int z = GIRTH - 1; z <= GIRTH + 1; z++) {
               c.set(s * (GATE + 1), y, z, y % 5 == 0 ? Blocks.WAXED_CUT_COPPER : Blocks.WAXED_COPPER_BLOCK);
            }
         }
      }
      for (int x = -GATE - 1; x <= GATE + 1; x++) {
         c.set(x, 6, GIRTH, Blocks.WAXED_CUT_COPPER);
      }
   }

   /** What bars the gate of the girth until the back is quiet. */
   static List<Cell> bar() {
      List<Cell> all = new ArrayList<>();
      for (int x = -GATE; x <= GATE; x++) {
         for (int y = 0; y < 6; y++) {
            all.add(new Cell(x, y, GIRTH, y == 1 || y == 4 ? Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.X) : Blocks.IRON_BARS.defaultBlockState()));
         }
      }
      return all;
   }

   /** Each arrangement leaves one way open: brambles have closed the other. */
   private static void closed(FloorCanvas c, int arr) {
      int first = arr == 0 ? 1 : -1;
      hedge(c, first, 39);
      hedge(c, -first, 9);
   }

   private static void hedge(FloorCanvas c, int s, int z0) {
      for (int x = 2; x <= 34; x++) {
         int px = s * x;
         for (int d = 0; d < 2; d++) {
            int z = z0 + d + (int)Math.round(1.2 * Math.sin(x * 0.6)), t = top(px, z);
            if (t < -20) {
               continue;
            }
            for (int y = Math.min(t, 0); y < 4; y++) {
               if (y >= t && (y < 3 || h(px, z, 36) > 0.45)) {
                  c.put(px, y, z, h(px + y, z, 37) > 0.66 ? Blocks.MANGROVE_ROOTS : Blocks.OAK_LEAVES);
                  if (c.exact(px, y, z) != null && c.exact(px, y, z).is(Blocks.OAK_LEAVES)) {
                     c.set(px, y, z, leaves(h(px, z + y, 38) > 0.75 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.OAK_LEAVES));
                  }
               }
            }
         }
      }
   }

   private static boolean grows(FloorCanvas c, int x, int y, int z) {
      if (!c.empty(x, y, z)) {
         return false;
      }
      BlockState under = c.exact(x, y - 1, z);
      return under != null && (under.is(Blocks.GRASS_BLOCK) || under.is(Blocks.MOSS_BLOCK));
   }

   private static void meadow(FloorCanvas c) {
      for (int x = -48; x <= 48; x++) {
         for (int z = -50; z <= 58; z++) {
            int y = top(x, z);
            if (y < -20 || !grows(c, x, y, z) || Math.abs(x) < 4 && z > 46 && z < 56) {
               continue;
            }
            double q = h(x, z, 41), f = n(x, z, 5, 42);
            // little on the Lord's ground: what warns there must be seen
            double much = ground(x, z) ? 0.1 : 0.34;
            if (q < much) {
               boolean tall = q < much * 0.12 && !ground(x, z);
               if (tall && c.empty(x, y + 1, z)) {
                  Block two = f > 0.6 ? Blocks.LARGE_FERN : Blocks.TALL_GRASS;
                  c.set(x, y, z, two.defaultBlockState().setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER));
                  c.set(x, y + 1, z, two.defaultBlockState().setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));
               } else {
                  c.set(x, y, z, f > 0.66 ? Blocks.OXEYE_DAISY : f < 0.3 ? Blocks.CORNFLOWER : f > 0.6 ? Blocks.DANDELION : f < 0.36 ? Blocks.FERN : Blocks.SHORT_GRASS);
               }
            }
         }
      }
   }

   private static void trees(FloorCanvas c) {
      hawthorn(c, TREE_X, 0, TREE_Z, 7, true);
      for (int[] t : new int[][] {{-33, -22}, {-37, -31}, {-28, -36}, {34, -20}, {38, -29}, {29, -36}, {30, 0}, {-30, -1}, {8, 22}, {21, 36}, {9, 33}, {28, 26}, {-21, 41}, {21, 45}, {-17, 47}, {26, -3}}) {
         int y = top(t[0], t[1]);
         if (y > -3 && c.empty(t[0], y, t[1])) {
            hawthorn(c, t[0], y, t[1], 3 + (int)(h(t[0], t[1], 51) * 2), false);
         }
      }
   }

   /** Bent by the wind of its own walking: every tree on it leans south. */
   private static void hawthorn(FloorCanvas c, int x, int y, int z, int high, boolean great) {
      int lean = great ? 2 : 1;
      for (int k = 0; k < high; k++) {
         int o = k * lean / high;
         c.set(x, y + k, z + o, Blocks.DARK_OAK_LOG);
         if (great) {
            c.set(x + 1, y + k, z + o, Blocks.DARK_OAK_LOG);
            if (k < 2) {
               c.set(x, y + k, z + 1, Blocks.DARK_OAK_LOG);
               c.set(x + 1, y + k, z + 1, Blocks.DARK_OAK_LOG);
            }
         }
      }
      double r = great ? 5.4 : 2.7, cy = y + high + (great ? 1.4 : 0.6);
      for (int dx = -7; dx <= 7; dx++) {
         for (int dy = -3; dy <= 4; dy++) {
            for (int dz = -7; dz <= 8; dz++) {
               double q = Math.hypot(Math.hypot(dx, dz) / r, dy / (r * 0.52));
               if (q < 0.84 + 0.3 * h(x + dx * 3 + dy, z + dz, 52) && y + high + dy > y + 1) {
                  int py = (int)Math.round(cy + dy), pz = z + lean + (great ? 1 : 0) + dz;
                  if (c.empty(x + dx, py, pz)) {
                     c.set(x + dx, py, pz, leaves(h(x + dx, pz + py * 5, 53) > 0.5 ? Blocks.FLOWERING_AZALEA_LEAVES : h(x + dx, pz - py, 54) > 0.5 ? Blocks.AZALEA_LEAVES : Blocks.OAK_LEAVES));
                  }
               }
            }
         }
      }
   }

   private static void lights(FloorCanvas c) {
      // lamps that somebody still ought to fill, along the ways
      for (int[] at : new int[][] {{-5, 43}, {5, 43}, {-18, 31}, {18, 20}, {-4, 19}, {5, 10}, {17, 5}, {-17, 5}, {-7, -5}, {7, -5}}) {
         int y = top(at[0], at[1]);
         if (c.empty(at[0], y, at[1]) || c.exact(at[0], y, at[1]) != null && !c.exact(at[0], y, at[1]).canOcclude()) {
            c.set(at[0], y, at[1], Blocks.SPRUCE_FENCE);
            c.set(at[0], y + 1, at[1], Blocks.SPRUCE_FENCE);
            c.set(at[0], y + 2, at[1], Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false));
         }
      }
      for (int s = -1; s <= 1; s += 2) {
         c.set(s * (PX - 3), 0, PZ - 6, Blocks.SPRUCE_FENCE);
         c.set(s * (PX - 3), 1, PZ - 6, Blocks.LANTERN);
         for (int[] at : new int[][] {{12, -13}, {17, -40}}) {
            c.set(s * at[0], 0, at[1], Blocks.SPRUCE_FENCE);
            c.set(s * at[0], 1, at[1], Blocks.LANTERN);
         }
      }
   }
}
