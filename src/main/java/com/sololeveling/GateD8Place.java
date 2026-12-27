package com.sololeveling;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/** The harbour: a landing, the quay, the Turning Deck with a low step round it, a pier with the signal mast, a jetty nobody looks at. All of it on piles in cloud. */
final class GateD8Place {
   /** The Turning Deck's middle, how far it is flat, where the low step begins and ends. */
   static final double MID = -14, FLAT = 12.4, STEP = 15.4, EDGE = 19.4;
   /** Heights here are counted in half blocks: the low step, and no ground. */
   static final int LOW = -4, NONE = -999;
   /** Where the low step is counted from: who stands under this is not the highest. */
   static final double UNDER = -1.2;
   /** The copper masts' height. */
   static final int MAST = 7;
   /** The signal mast. */
   static final int SIGNAL_Z = -40, SIGNAL = 21;
   private static final int WIDE = 44, Z0 = -46, Z1 = 40;
   private static final GateD8Place[] BOTH = {new GateD8Place(0), new GateD8Place(1)};
   final int arrangement;
   /** On which side the quay lies: -1 west, 1 east. */
   final int side;
   /** Copper masts: x, z, height one stands at beside them. The first three on the deck. */
   final int[][] masts;
   /** Boats: x, z, height, yaw. The last is the ferry. */
   final double[][] boats;
   final int[] floor;

   private GateD8Place(int arrangement) {
      this.arrangement = arrangement;
      this.side = arrangement == 0 ? -1 : 1;
      int s = this.side;
      this.masts = new int[5][];
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * 2 * i / 3 + Math.PI + 0.35 * s;
         this.masts[i] = new int[] {(int)Math.round(Math.sin(a) * 9.5), (int)Math.round(MID + Math.cos(a) * 9.5)};
      }
      this.masts[3] = new int[] {s * 25, 8};
      this.masts[4] = new int[] {s * 13, 17};
      this.boats = new double[][] {
         {s * 9.5, 35.5, -0.5, s * 90}, {-s * 10.5, 27.6, -0.9, -s * 90}, {s * 36.6, 8, -1.8, 180}, {s * 36.6, 19, -1.4, 176}, {-s * 22.6, -10, -1.8, 180}, {-s * 21.5, -24, -1.2, 160 + 20 * s}, {s * 22.8, -19, -1.6, 186}, {s * 19.5, -2.4, -2.4, 180 + s * 38}, {0, -49.5, -1, 90}};
      this.floor = new int[(2 * WIDE + 1) * (Z1 - Z0 + 1)];
      for (int x = -WIDE; x <= WIDE; x++) {
         for (int z = Z0; z <= Z1; z++) {
            this.floor[(x + WIDE) * (Z1 - Z0 + 1) + z - Z0] = this.lies(x, z);
         }
      }
   }

   static GateD8Place of(int arrangement) {
      return BOTH[arrangement & 1];
   }

   static double hash(int a, int b, int c) {
      return Sculpt.hash(a, b, c + 380);
   }

   static double far(double x, double z) {
      return Math.hypot(x, z - MID);
   }

   /** Height of the floor in half blocks. */
   int half(int x, int z) {
      return Math.abs(x) > WIDE || z < Z0 || z > Z1 ? NONE : this.floor[(x + WIDE) * (Z1 - Z0 + 1) + z - Z0];
   }

   /** The height one stands at, or -99. */
   double stand(double x, double z) {
      int h = this.half((int)Math.round(x), (int)Math.round(z));
      return h == NONE ? -99 : h / 2.0;
   }

   boolean safe(double x, double y, double z) {
      double at = this.stand(x, z);
      return at > -50 && y > at - 0.6 && this.stand(x + 1, z) > -50 && this.stand(x - 1, z) > -50 && this.stand(x, z + 1) > -50 && this.stand(x, z - 1) > -50;
   }

   private int lies(int x, int z) {
      double d = far(x, z);
      int s = this.side, q = x * s;
      if (d <= FLAT) {
         return 0;
      }
      if (d <= FLAT + 1) {
         return -1;
      }
      if (d <= FLAT + 2) {
         return -2;
      }
      if (d <= STEP) {
         return -3;
      }
      if (d <= EDGE) {
         return LOW;
      }
      // the landing, and the way from it
      if (Math.hypot(x, z - 31) <= 5.4 || q >= 0 && q <= 16 && z >= 30 && z <= 33 || q >= 13 && q <= 16 && z >= 21 && z <= 33) {
         return 0;
      }
      // the quay, its two steps down and its low side
      if (z >= 5 && z <= 21 && q >= 9 && q <= 33) {
         return q <= 28 ? 0 : q == 29 ? -2 : LOW;
      }
      // from the quay to the deck's low step
      if (q >= 11 && q <= 14 && z >= -1 && z < 5) {
         return Math.max(LOW, z - 4 - 1);
      }
      // the pier
      if (Math.abs(x) <= 3 && z < MID && z >= -43) {
         return LOW;
      }
      // the jetty
      if (-q >= 0 && -q <= 19 && z >= 31 && z <= 33) {
         return 0;
      }
      return NONE;
   }

   // ---------------------------------------------------------------- blocks

   static BlockState slab(Block block) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
   }

   static BlockState stair(Block block, Direction to) {
      return block.defaultBlockState().setValue(StairBlock.FACING, to);
   }

   static BlockState log(Block block, Direction.Axis axis) {
      return block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   void build(FloorCanvas c) {
      this.decks(c);
      this.piles(c);
      this.rails(c);
      for (int[] m : this.masts) {
         mast(c, m[0], m[1]);
      }
      this.signal(c);
      this.office(c);
      this.goods(c);
   }

   private void decks(FloorCanvas c) {
      for (int x = -WIDE; x <= WIDE; x++) {
         for (int z = Z0; z <= Z1; z++) {
            int h = this.half(x, z);
            if (h == NONE) {
               continue;
            }
            double d = far(x, z);
            boolean halved = Math.floorMod(h, 2) == 1;
            int y = Math.floorDiv(h, 2) - (halved ? 0 : 1);
            Block top;
            double k = hash(x, z, 1);
            if (d <= EDGE) {
               // the deck turns: its boards run round, its compass is let in
               double a = Math.atan2(x, z - MID);
               boolean star = d < 7.6 && d > 1.4 && this.compass(x, z - MID, d);
               top = halved ? Blocks.CUT_COPPER_SLAB : star ? Blocks.WAXED_CUT_COPPER : Math.abs(d - 8.4) < 0.5 ? Blocks.STRIPPED_DARK_OAK_WOOD : d <= 1.4 ? Blocks.CHISELED_COPPER : h == -2 ? Blocks.STRIPPED_SPRUCE_WOOD
                  : Math.floorMod((int)Math.floor(a * 18 / Math.PI), 6) == 0 ? Blocks.STRIPPED_SPRUCE_WOOD : h == LOW ? k > 0.6 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS : k > 0.86 ? Blocks.STRIPPED_OAK_WOOD : Blocks.OAK_PLANKS;
               if (top == Blocks.CUT_COPPER_SLAB) {
                  top = Blocks.WAXED_CUT_COPPER_SLAB;
               }
               if (top == Blocks.CHISELED_COPPER) {
                  top = Blocks.WAXED_CHISELED_COPPER;
               }
            } else if (halved) {
               top = Blocks.SPRUCE_SLAB;
            } else {
               boolean edge = this.half(x + 1, z) == NONE || this.half(x - 1, z) == NONE || this.half(x, z + 1) == NONE || this.half(x, z - 1) == NONE;
               top = edge ? Blocks.STRIPPED_SPRUCE_WOOD : h == LOW ? k > 0.5 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS : k > 0.8 ? Blocks.STRIPPED_OAK_WOOD : k > 0.62 ? Blocks.SPRUCE_PLANKS : Blocks.OAK_PLANKS;
            }
            c.set(x, y, z, halved ? slab(top) : top.defaultBlockState());
            // what carries it, down to where the lower floor begins
            for (int[] n : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
               int next = this.half(x + n[0], z + n[1]);
               int low = next == NONE ? y - 1 : Math.floorDiv(next, 2) - 1;
               for (int k2 = y - 1; k2 >= low; k2--) {
                  if (c.empty(x, k2, z)) {
                     c.set(x, k2, z, next == NONE ? log(Blocks.DARK_OAK_LOG, n[0] == 0 ? Direction.Axis.X : Direction.Axis.Z) : Blocks.DARK_OAK_PLANKS.defaultBlockState());
                  }
               }
            }
         }
      }
      // steps from the quay to its low side
      for (int z = 5; z <= 21; z++) {
         c.set(this.side * 29, -1, z, stair(Blocks.SPRUCE_STAIRS, this.side < 0 ? Direction.EAST : Direction.WEST));
         c.set(this.side * 30, -2, z, stair(Blocks.SPRUCE_STAIRS, this.side < 0 ? Direction.EAST : Direction.WEST));
         c.set(this.side * 30, -3, z, Blocks.DARK_OAK_PLANKS);
         c.set(this.side * 29, -2, z, Blocks.DARK_OAK_PLANKS);
      }
   }

   /** A star of eight points, four long. */
   private boolean compass(double x, double z, double d) {
      double a = Math.abs(Math.toDegrees(Math.atan2(x, z))) % 90, off = Math.min(a, 90 - a), off2 = Math.abs(a - 45);
      return off < 15 * (1 - d / 8.4) * 1.6 || d < 5 && off2 < 13 * (1 - d / 5.6);
   }

   private void pile(FloorCanvas c, int x, int z, int top) {
      int deep = -15 - (int)(4 * hash(x, z, 2));
      for (int y = top; y >= deep; y--) {
         if (c.empty(x, y, z)) {
            c.set(x, y, z, y == -7 || y == -8 ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.DARK_OAK_LOG);
         }
      }
   }

   private void piles(FloorCanvas c) {
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * 2 * (i + 0.5) / 16;
         this.pile(c, (int)Math.round(Math.sin(a) * 18), (int)Math.round(MID + Math.cos(a) * 18), -4);
         if (i % 2 == 0) {
            this.pile(c, (int)Math.round(Math.sin(a) * 11), (int)Math.round(MID + Math.cos(a) * 11), -2);
         }
      }
      // a drum it once turned on
      for (int x = -4; x <= 4; x++) {
         for (int z = -4; z <= 4; z++) {
            double d = Math.hypot(x, z);
            for (int y = -2; y >= -14 && d <= 4.2; y--) {
               if (d > 2.6 || y > -4) {
                  c.set(x, y, (int)MID + z, y % 4 == 0 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : Blocks.WAXED_WEATHERED_CUT_COPPER);
               }
            }
         }
      }
      int s = this.side;
      for (int x : new int[] {9, 16, 23, 30, 33}) {
         for (int z : new int[] {5, 13, 21}) {
            this.pile(c, s * x, z, x > 28 ? -4 : -2);
         }
      }
      for (int[] p : new int[][] {{s * 13, 27}, {s * 16, 27}, {s * 9, 30}, {s * 9, 33}, {-s * 9, 31}, {-s * 9, 33}, {-s * 15, 31}, {-s * 15, 33}, {-s * 19, 31}, {-s * 19, 33}, {-3, 28}, {3, 28}, {-3, 34}, {3, 34}, {-3, -36}, {3, -36}, {-3, -43}, {3, -43}, {s * 11, 1}, {s * 14, 1}}) {
         this.pile(c, p[0], p[1], p[1] < 2 ? -4 : -2);
      }
   }

   /** Whether a rail may be left out here: something is moored. */
   private boolean gangway(int x, int z) {
      if (z == 21 && x * this.side >= 20 && x * this.side <= 28) {
         return true;
      }
      for (int i = 0; i < this.boats.length; i++) {
         double[] b = this.boats[i];
         if (Math.hypot(x - b[0], z - b[1]) < (i == this.boats.length - 1 ? 7.4 : 4.4)) {
            return true;
         }
      }
      return false;
   }

   private void rails(FloorCanvas c) {
      for (int x = -WIDE; x <= WIDE; x++) {
         for (int z = Z0; z <= Z1; z++) {
            int h = this.half(x, z);
            if (h == NONE) {
               continue;
            }
            boolean n = this.half(x, z - 1) == NONE, so = this.half(x, z + 1) == NONE, e = this.half(x + 1, z) == NONE, w = this.half(x - 1, z) == NONE;
            if (!n && !so && !e && !w) {
               continue;
            }
            int y = Math.floorDiv(h, 2);
            if (Math.floorMod(h, 2) == 1) {
               continue;
            }
            if (this.gangway(x, z)) {
               // bollards at a mooring
               if (Math.floorMod(x + z, 4) == 0 && z != 21) {
                  c.set(x, y, z, Blocks.POLISHED_BLACKSTONE_BRICK_WALL);
               }
               continue;
            }
            boolean post = Math.floorMod((x + 2) * (n || so ? 1 : 0) + z * (e || w ? 1 : 0), 5) == 0;
            if (post) {
               c.set(x, y, z, Blocks.STRIPPED_SPRUCE_LOG);
               c.set(x, y + 1, z, Math.floorMod(x * 3 + z, 10) == 0 && z < 40 ? Blocks.LANTERN.defaultBlockState() : slab(Blocks.SPRUCE_SLAB));
            } else {
               c.set(x, y, z, Blocks.SPRUCE_FENCE);
            }
         }
      }
      // fences hold hands
      for (int x = -WIDE; x <= WIDE; x++) {
         for (int z = Z0; z <= Z1; z++) {
            int h = this.half(x, z);
            if (h == NONE || Math.floorMod(h, 2) == 1) {
               continue;
            }
            int y = Math.floorDiv(h, 2);
            if (is(c, x, y, z, Blocks.SPRUCE_FENCE)) {
               c.set(x, y, z, Blocks.SPRUCE_FENCE.defaultBlockState().setValue(FenceBlock.NORTH, holds(c, x, y, z - 1)).setValue(FenceBlock.SOUTH, holds(c, x, y, z + 1)).setValue(FenceBlock.EAST, holds(c, x + 1, y, z)).setValue(FenceBlock.WEST, holds(c, x - 1, y, z)));
            }
         }
      }
   }

   private static boolean is(FloorCanvas c, int x, int y, int z, Block block) {
      BlockState s = c.exact(x, y, z);
      return s != null && s.is(block);
   }

   private static boolean holds(FloorCanvas c, int x, int y, int z) {
      return is(c, x, y, z, Blocks.SPRUCE_FENCE) || is(c, x, y, z, Blocks.STRIPPED_SPRUCE_LOG);
   }

   private static void mast(FloorCanvas c, int x, int z) {
      c.set(x, -1, z, Blocks.WAXED_CHISELED_COPPER);
      for (int y = 0; y < MAST; y++) {
         c.set(x, y, z, y == 0 ? Blocks.WAXED_CUT_COPPER : y == 3 ? Blocks.WAXED_COPPER_BLOCK : Blocks.WAXED_CUT_COPPER);
      }
      c.set(x, MAST, z, Blocks.LIGHTNING_ROD);
   }

   /** The signal mast at the end of its pier, a yard near the top. Its cones are carved. */
   private void signal(FloorCanvas c) {
      int z = SIGNAL_Z;
      for (int y = -2; y < SIGNAL; y++) {
         c.set(0, y, z, y < 1 || y == 14 ? Blocks.STRIPPED_DARK_OAK_LOG : y % 5 == 0 ? Blocks.WHITE_CONCRETE : Blocks.STRIPPED_SPRUCE_LOG);
      }
      c.set(0, SIGNAL, z, Blocks.LANTERN);
      for (int d = -1; d <= 1; d += 2) {
         c.set(d, -2, z, stair(Blocks.DARK_OAK_STAIRS, d < 0 ? Direction.EAST : Direction.WEST));
         c.set(0, -2, z + d, stair(Blocks.DARK_OAK_STAIRS, d < 0 ? Direction.SOUTH : Direction.NORTH));
         for (int k = 1; k <= 5; k++) {
            c.set(d * k, 14, z, log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
         }
      }
   }

   /** The harbour office behind the quay: white boards, a low roof, a lamp room on top. Its door is on the quay. */
   private void office(FloorCanvas c) {
      int s = this.side, x0 = 20, x1 = 28, z0 = 22, z1 = 28;
      for (int q = x0; q <= x1; q++) {
         for (int z = z0; z <= z1; z++) {
            int x = s * q;
            boolean wall = q == x0 || q == x1 || z == z0 || z == z1, corner = (q == x0 || q == x1) && (z == z0 || z == z1);
            c.set(x, -1, z, wall ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.SPRUCE_PLANKS);
            c.set(x, -2, z, Blocks.DARK_OAK_PLANKS);
            for (int y = 0; y < 5; y++) {
               if (corner) {
                  c.set(x, y, z, Blocks.STRIPPED_SPRUCE_LOG);
               } else if (wall) {
                  boolean door = z == z0 && q == 22 && y < 2, pane = (y == 1 || y == 2) && (z == z0 || z == z1 ? q >= 24 && q <= 26 : z == 24 || z == 26);
                  c.set(x, y, z, door ? y == 0 ? Blocks.SPRUCE_PLANKS : Blocks.STRIPPED_DARK_OAK_WOOD : pane ? Blocks.OCHRE_FROGLIGHT : y == 4 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.WHITE_TERRACOTTA);
               }
            }
         }
      }
      // roof: copper, gone green
      for (int k = 0; k <= 4; k++) {
         for (int q = x0 - 1; q <= x1 + 1; q++) {
            for (int d = -1; d <= 1; d += 2) {
               int z = 25 + d * (4 - k);
               c.set(s * q, 4 + k + (k == 4 ? 0 : 0), z, k == 4 ? Blocks.WAXED_OXIDIZED_CUT_COPPER.defaultBlockState() : stair(Blocks.WAXED_OXIDIZED_CUT_COPPER_STAIRS, d < 0 ? Direction.SOUTH : Direction.NORTH));
               for (int y = 5; y < 4 + k; y++) {
                  if ((q == x0 || q == x1) && z >= z0 && z <= z1) {
                     c.set(s * q, y, z, Blocks.WHITE_TERRACOTTA);
                  }
               }
            }
         }
      }
      // the lamp room
      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            for (int y = 7; y < 12; y++) {
               boolean corner = dx != 0 && dz != 0, mid = dx == 0 && dz == 0;
               c.set(s * 24 + dx, y, 25 + dz, y < 9 ? Blocks.WHITE_TERRACOTTA : y == 11 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : corner ? Blocks.STRIPPED_SPRUCE_LOG : mid ? Blocks.OCHRE_FROGLIGHT : Blocks.WHITE_STAINED_GLASS);
            }
         }
      }
      c.set(s * 24, 12, 25, Blocks.LIGHTNING_ROD);
      c.set(s * 22, 3, 21, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      c.set(s * 22, 4, 21, slab(Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB));
      for (int[] p : new int[][] {{20, 28}, {28, 28}, {24, 28}}) {
         this.pile(c, s * p[0], p[1], -3);
      }
   }

   private void goods(FloorCanvas c) {
      int s = this.side;
      // what was to be loaded, long ago: at the quay's corners, out of the way
      int[][] crates = {{10, 6, 2}, {11, 6, 1}, {10, 7, 1}, {27, 20, 2}, {26, 20, 1}, {27, 19, 1}, {18, 20, 1}, {19, 20, 1}, {10, 20, 1}, {18, 6, 1}, {19, 6, 2}};
      for (int[] g : crates) {
         for (int y = 0; y < g[2]; y++) {
            double k = hash(g[0] + y, g[1], 5);
            c.set(s * g[0], y, g[1], k > 0.66 ? Blocks.BARREL.defaultBlockState() : k > 0.33 ? log(Blocks.STRIPPED_OAK_WOOD, Direction.Axis.Y) : Blocks.SPRUCE_WOOD.defaultBlockState());
         }
      }
      // the bench at the jetty's end; what is on it is carved
      for (int k = 0; k < 3; k++) {
         c.set(-s * (15 + k), 0, 32, stair(Blocks.DARK_OAK_STAIRS, Direction.SOUTH));
      }
   }

   /** Free air for a body this wide on this floor. */
   static boolean clear(GateStage stage, double x, double z, int wide, int high) {
      GateD8Place p = of(stage.arrangement);
      double level = p.stand(x, z);
      for (int dx = -wide; dx <= wide; dx++) {
         for (int dz = -wide; dz <= wide; dz++) {
            int ax = (int)Math.round(x) + dx, az = (int)Math.round(z) + dz;
            if (level < -50 || p.stand(ax, az) != level) {
               return false;
            }
            for (int y = 0; y < high; y++) {
               BlockPos at = stage.middle.offset(ax, (int)Math.floor(level) + y, az);
               if (!stage.level.getBlockState(at).getCollisionShape(stage.level, at).isEmpty()) {
                  return false;
               }
            }
         }
      }
      return true;
   }
}
