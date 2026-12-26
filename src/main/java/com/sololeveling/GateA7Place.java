package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * The fleet of gate a7, block by block, in both arrangements: section 3 of docs/gates/a7-sky-whalers.md. Every ship is
 * still, and every way between two of them is a bridge of real blocks, four wide, without a step over half a block.
 */
final class GateA7Place {
   /** Which ship lies in which slot. */
   static final int PATIENCE = 0, STILLROOM = 1, ROPEWALK = 2;
   static final int[][] SHIPS = {{PATIENCE, STILLROOM, ROPEWALK}, {STILLROOM, ROPEWALK, PATIENCE}};
   /** Middles of the slots: x, feet, z, and 1 if the ship lies from west to east. x is mirrored in the second arrangement. */
   static final int[][] SLOTS = {{-50, 2, 36, 0}, {-50, 0, -20, 0}, {4, 0, -62, 1}};
   /** The Quiet One in both arrangements. */
   static final int[][] QUIET = {{50, 3, 26, 0}, {50, 3, -28, 0}};
   /** How low the hulls go: under the cloud's top. */
   private static final int KEEL = -11;
   /** The bridges: x, z, feet, in turn; mirrored in the second arrangement. */
   static final double[][][] BRIDGES = {
      {{-7, 68, -2, -28, 62, -1, -44, 57, 1.5, -50, 52, 2}, {-50, 19, 2, -50, -3, 0}, {-50, -37, 0, -45, -49, 0, -31, -59, 0, -16, -62, 0}, {7, 68, -2, 26, 60, 0, 42, 50, 3, 49, 42, 3},
         {50, 10, 3, 52, -10, -4, 53, -20, -4, 46, -42, -4, 36, -52, -1.5, 24, -61, 0}},
      {{-7, 68, -2, -28, 62, -1, -44, 57, 1.5, -50, 52, 2}, {-50, 19, 2, -50, -3, 0}, {-50, -37, 0, -45, -49, 0, -31, -59, 0, -16, -62, 0}, {7, 68, -2, 27, 57, -4, 46, 36, -4, 53, 10, -4, 50, -12, 3},
         {50, -44, 3, 38, -56, 1, 24, -61, 0}}
   };
   /** The boats, moored nose to tail under the side way: x, z, and how they are turned. */
   private static final double[][][] BOATS = {{{52, -8, .1}, {53, -21, 0}, {49, -34, -.35}, {42, -46, -.75}}, {{29, 55, .9}, {39, 44, .75}, {48, 30, .3}, {52, 15, .15}}};
   /** The Last Boards: rows from the ship in slot 3 up to the Longreach's stern. */
   static final int ROWS = 17, FIRST_ROW = -53;

   private final FloorCanvas c;
   private final int arrangement;
   private int ox, oy, oz, quarter;

   private GateA7Place(FloorCanvas c, int arrangement) {
      this.c = c;
      this.arrangement = arrangement;
   }

   static void build(FloorCanvas c, int arrangement) {
      GateA7Place p = new GateA7Place(c, arrangement);
      p.tender();
      for (int slot = 0; slot < 3; slot++) {
         int[] s = SLOTS[slot];
         p.at(s[0], s[1], s[2], s[3]).ship(SHIPS[arrangement][slot]);
      }
      int[] q = QUIET[arrangement];
      p.at(q[0], q[1], q[2], q[3]).quiet();
      p.longreach();
      for (double[] boat : BOATS[arrangement]) {
         p.boat(boat);
      }
      for (double[] bridge : BRIDGES[arrangement]) {
         p.bridge(bridge);
      }
      p.beams();
   }

   // ---------------------------------------------------------------- setting blocks

   private GateA7Place at(int x, int y, int z, int quarter) {
      this.ox = x;
      this.oy = y;
      this.oz = z;
      this.quarter = quarter;
      return this;
   }

   /** From a ship's own numbers (x across, z along her keel, her bow at -z) to the gate's. */
   static double[] out(int[] place, int arrangement, double x, double y, double z) {
      double wx = place[0] + (place[3] == 1 ? -z : x), wz = place[2] + (place[3] == 1 ? x : z);
      return new double[]{arrangement == 1 ? -wx : wx, place[1] + y, wz};
   }

   private int[] to(int x, int y, int z) {
      int wx = this.ox + (this.quarter == 1 ? -z : x), wz = this.oz + (this.quarter == 1 ? x : z);
      return new int[]{this.arrangement == 1 ? -wx : wx, this.oy + y, wz};
   }

   private void set(int x, int y, int z, BlockState state) {
      int[] w = this.to(x, y, z);
      if (this.quarter == 1) {
         state = state.rotate(Rotation.CLOCKWISE_90);
      }
      if (this.arrangement == 1) {
         state = state.mirror(Mirror.FRONT_BACK);
      }
      this.c.set(w[0], w[1], w[2], state);
   }

   private void set(int x, int y, int z, Block block) {
      this.set(x, y, z, block.defaultBlockState());
   }

   private void put(int x, int y, int z, Block block) {
      if (this.empty(x, y, z)) {
         this.set(x, y, z, block);
      }
   }

   private void air(int x, int y, int z) {
      int[] w = this.to(x, y, z);
      this.c.air(w[0], w[1], w[2]);
   }

   private boolean empty(int x, int y, int z) {
      int[] w = this.to(x, y, z);
      return this.c.empty(w[0], w[1], w[2]);
   }

   private static double hash(int x, int y, int z) {
      return Sculpt.hash(x, y, z);
   }

   private static BlockState beam(Block block, Direction.Axis axis) {
      return block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   private static BlockState stair(Block block, Direction facing) {
      return block.defaultBlockState().setValue(StairBlock.FACING, facing);
   }

   private static BlockState slab(Block block, SlabType type) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, type);
   }

   private static BlockState hung() {
      return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
   }

   // ---------------------------------------------------------------- what every ship has

   /** Half the width of a ship at a place along her: blunt at the bow, a little drawn in at the stern. */
   private static double wide(double z, double l, double b) {
      double t = z / l;
      return t < -.45 ? Math.max(3.4, b * Math.sqrt(Math.max(0, 1 - Math.pow((-t - .45) / .6, 2)))) : t > .7 ? b * (1 - (t - .7) * .5) : b;
   }

   private static Block side(int x, int d, int z, int y) {
      if (d == 4) {
         return Blocks.STRIPPED_DARK_OAK_LOG;
      }
      double h = hash(Math.floorDiv(z + y * 7, 5) * 2 + (x < 0 ? 1 : 0), y, 11);
      return y < -7 ? h < .5 ? Blocks.POLISHED_BASALT : Blocks.BLACKSTONE : h < .24 ? Blocks.POLISHED_BLACKSTONE : h < .40 ? Blocks.BLACK_TERRACOTTA : Blocks.BLACK_CONCRETE;
   }

   private static Block deck(int x, int z, boolean frost) {
      if (frost) {
         double snow = lies(x, z, 5) + .10 * hash(x, 6, z);
         return snow > .66 ? Blocks.SNOW_BLOCK : lies(x, z, 15) > .74 ? Blocks.PACKED_ICE : Math.floorMod(x, 5) == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS;
      }
      return Math.floorMod(x, 6) == 3 ? Blocks.DARK_OAK_PLANKS : hash(x, 7, Math.floorDiv(z + x * 3, 5)) < .13 ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.SPRUCE_PLANKS;
   }

   /** Where the snow has drifted to: whole patches with soft edges, not single squares. */
   private static double lies(int x, int z, int seed) {
      double fx = x / 4.5 + 40, fz = z / 6.0 + 40;
      int ix = (int)Math.floor(fx), iz = (int)Math.floor(fz);
      double u = fx - ix, w = fz - iz;
      u = u * u * (3 - 2 * u);
      w = w * w * (3 - 2 * w);
      return (hash(ix, seed, iz) * (1 - u) + hash(ix + 1, seed, iz) * u) * (1 - w) + (hash(ix, seed, iz + 1) * (1 - u) + hash(ix + 1, seed, iz + 1) * u) * w;
   }

   private BlockState plank(int x, int z, boolean frost) {
      Block block = deck(x, z, frost);
      return block == Blocks.STRIPPED_SPRUCE_LOG ? beam(block, Direction.Axis.Z) : block.defaultBlockState();
   }

   /** Hull, deck and bulwark. */
   private void hull(int l, double b, boolean frost) {
      int deep = this.oy - KEEL;
      for (int z = -l; z <= l; z++) {
         for (int d = 0; d <= deep; d++) {
            double k = d / (double)deep, w = wide(z, l, b) * (1 - .34 * k * k);
            // the bow rakes in under itself
            if (z + l < k * k * 5 || l - z < k * 1.5) {
               continue;
            }
            int n = (int)Math.floor(w);
            for (int x = -n; x <= n; x++) {
               boolean shell = Math.abs(x) > w - 1.7 || z + l < k * k * 5 + 1.6 || l - z < k * 1.5 + 1.3;
               if (d == 0) {
                  this.set(x, -1, z, shell ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : this.plank(x, z, frost));
               } else if (shell) {
                  boolean lamp = !frost && d == 3 && Math.abs(x) == n && Math.floorMod(z, 7) == 3 && Math.abs(z) < l - 3;
                  Block block = lamp ? Blocks.SHROOMLIGHT : side(x, d, z, this.oy - 1 - d);
                  this.set(x, -1 - d, z, block == Blocks.STRIPPED_DARK_OAK_LOG ? beam(block, Direction.Axis.Z) : block.defaultBlockState());
               }
            }
         }
         int n = (int)Math.floor(wide(z, l, b));
         int before = z == -l ? 0 : (int)Math.floor(wide(z - 1, l, b)), after = z == l ? 0 : (int)Math.floor(wide(z + 1, l, b));
         for (int x = -n; x <= n; x++) {
            if (Math.abs(x) == n || Math.abs(x) > Math.min(before, after) || Math.abs(z) == l) {
               this.set(x, 0, z, Blocks.DARK_OAK_PLANKS);
               this.set(x, 1, z, frost && hash(x, 8, z) < .5 ? Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 2) : slab(Blocks.DARK_OAK_SLAB, SlabType.BOTTOM));
            }
         }
      }
   }

   /** A mast with its yards, and on them the sails, rolled up. */
   private void mast(int x, int y, int z, int high, double[] at, int[] reach, boolean great) {
      for (int k = 0; k < high; k++) {
         this.set(x, y + k, z, k < high * .6 ? Blocks.DARK_OAK_LOG : Blocks.STRIPPED_DARK_OAK_LOG);
         if (great && k < high * .55 || k < high * .16) {
            for (int s = -1; s <= 1; s += 2) {
               this.set(x + s, y + k, z, Blocks.DARK_OAK_LOG);
               this.set(x, y + k, z + s, Blocks.DARK_OAK_LOG);
            }
            if (great && k < 9) {
               for (int s = 0; s < 4; s++) {
                  this.set(x + (s < 2 ? 1 : -1), y + k, z + (s % 2 == 0 ? 1 : -1), k % 4 == 3 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_LOG);
               }
            }
         }
      }
      for (int i = 0; i < at.length; i++) {
         int h = y + (int)(high * at[i]), n = reach[i];
         for (int k = -n; k <= n; k++) {
            this.set(x + k, h, z + 1, beam(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
            if (Math.abs(k) < n) {
               boolean band = Math.floorMod(k, 4) == 2;
               Block cloth = band ? Blocks.BROWN_WOOL : hash(k, h, 3) < .4 ? Blocks.GRAY_WOOL : Blocks.BLACK_WOOL;
               this.set(x + k, h - 1, z + 1, cloth);
               this.set(x + k, h - 1, z + 2, cloth);
               if (!band && great && Math.abs(k) < n - 1) {
                  this.set(x + k, h - 2, z + 1, cloth);
                  this.set(x + k, h - 2, z + 2, cloth);
               }
            }
         }
      }
   }

   /** A post with a lantern on it. */
   private void lamp(int x, int y, int z, int high) {
      for (int k = 0; k < high; k++) {
         this.set(x, y + k, z, Blocks.DARK_OAK_FENCE);
      }
      this.set(x, y + high, z, Blocks.LANTERN);
   }

   /** The windlass a whale's chain comes to, by the rail at -x. */
   private void windlass(int x, int y, int z) {
      for (int s = -1; s <= 1; s += 2) {
         for (int k = -1; k <= 0; k++) {
            this.set(x + k, y, z + s * 2, Blocks.POLISHED_BLACKSTONE_BRICKS);
            this.set(x + k, y + 1, z + s * 2, k == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.POLISHED_BLACKSTONE_BRICKS);
         }
      }
      for (int k = -1; k <= 1; k++) {
         this.set(x, y + 1, z + k, beam(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Z));
      }
   }

   private void barrels(int x, int y, int z, int seed) {
      this.set(x, y, z, Blocks.BARREL.defaultBlockState().setValue(net.minecraft.world.level.block.BarrelBlock.FACING, Direction.UP));
      if (hash(x, seed, z) < .6) {
         this.set(x, y + 1, z, Blocks.BARREL.defaultBlockState().setValue(net.minecraft.world.level.block.BarrelBlock.FACING, Direction.UP));
      }
      this.set(x, y, z + 1, Blocks.BARREL.defaultBlockState().setValue(net.minecraft.world.level.block.BarrelBlock.FACING, Direction.EAST));
   }

   // ---------------------------------------------------------------- the Tender

   private void tender() {
      this.at(0, -2, 70, 0);
      for (int x = -9; x <= 9; x++) {
         for (int z = -8; z <= 8; z++) {
            int edge = Math.min(9 - Math.abs(x), 8 - Math.abs(z));
            if (Math.abs(x) + Math.abs(z) > 15) {
               continue;
            }
            this.set(x, -1, z, edge == 0 ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : this.plank(x, z, false));
            if (edge < 2 || Math.abs(x) + Math.abs(z) > 13) {
               for (int d = 2; d < 9 - (edge == 0 ? 3 : 0); d++) {
                  this.set(x, -d, z, side(x, d, z, -2 - d));
               }
            }
            if (edge == 0 || Math.abs(x) + Math.abs(z) == 15) {
               this.set(x, 0, z, slab(Blocks.DARK_OAK_SLAB, SlabType.BOTTOM));
            }
         }
      }
      // the lamp on its pole, with an arm
      for (int k = 0; k < 7; k++) {
         this.set(-6, k, 3, k < 2 ? Blocks.DARK_OAK_LOG : Blocks.DARK_OAK_FENCE);
      }
      this.set(-5, 6, 3, Blocks.DARK_OAK_FENCE);
      this.set(-4, 6, 3, Blocks.DARK_OAK_FENCE);
      this.set(-4, 5, 3, hung());
      this.set(-6, 7, 3, Blocks.LANTERN);
      this.barrels(5, 0, 4, 3);
      this.barrels(6, 0, 1, 4);
      this.set(6, 0, 5, Blocks.BARREL.defaultBlockState().setValue(net.minecraft.world.level.block.BarrelBlock.FACING, Direction.UP));
      this.set(5, 1, 5, Blocks.LECTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LecternBlock.FACING, Direction.WEST));
      this.set(-7, 0, -3, beam(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X));
      this.set(-7, 0, -4, beam(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X));
      this.lamp(8, 0, -6, 2);
      this.lamp(-8, 0, -6, 2);
   }

   // ---------------------------------------------------------------- the three ships

   private void ship(int kind) {
      int l = this.quarter == 1 ? 22 : 20;
      this.hull(l, 8.5, false);
      this.mast(kind == ROPEWALK ? 3 : -3, 0, 11, 30, new double[]{.45, .72, .92}, new int[]{9, 7, 5}, false);
      this.mast(kind == ROPEWALK ? 3 : -3, 0, -9, 26, new double[]{.5, .84}, new int[]{8, 5}, false);
      this.windlass(-6, 0, 0);
      for (int s = -1; s <= 1; s += 2) {
         for (int z : new int[]{-13, -4, 5, 14}) {
            if (s < 0 && z == 5 && kind == STILLROOM) {
               continue;
            }
            this.lamp(s * 7, 0, z, 2);
         }
      }
      switch (kind) {
         case PATIENCE -> {
            for (int[] b : new int[][]{{5, 10}, {5, 1}, {5, -8}, {-5, 6}, {-5, -7}}) {
               this.keelUp(b[0], b[1]);
            }
            this.barrels(-6, 0, 11, 1);
            this.barrels(6, 0, -14, 2);
         }
         case STILLROOM -> {
            for (int[] b : new int[][]{{4, 7}, {-5, 7}, {4, -3}, {-5, -7}, {4, -12}}) {
               this.rack(b[0], b[1]);
            }
            for (int[] b : new int[][]{{6, 1}, {-6, 14}}) {
               for (int k = 0; k < 9; k++) {
                  this.set(b[0] + k / 3 % 2, k % 3, b[1] + k % 2, k % 3 == 2 ? Blocks.WAXED_EXPOSED_CUT_COPPER : Blocks.WAXED_COPPER_BLOCK);
               }
               this.set(b[0], 3, b[1], Blocks.LIGHTNING_ROD);
            }
         }
         default -> {
            this.sail(1, 7, 9, 5);
            this.sail(-7, -2, 6, 5);
            this.sail(1, 7, -3, 5);
            this.sail(-7, -2, -8, 5);
            for (int[] b : new int[][]{{-5, 13}, {5, 14}, {5, -11}, {-5, -13}}) {
               for (int k = 0; k < 4; k++) {
                  this.set(b[0] + k % 2, 0, b[1] + k / 2, Blocks.STRIPPED_OAK_WOOD);
               }
               this.set(b[0], 1, b[1], slab(Blocks.OAK_SLAB, SlabType.BOTTOM));
            }
         }
      }
   }

   /** A whale-boat, keel up on the deck. */
   private void keelUp(int x, int z) {
      for (int k = -3; k <= 3; k++) {
         for (int i = -1; i <= 1; i++) {
            if (Math.abs(k) < 3 || i == 0) {
               this.set(x + i, 0, z + k, i == 0 ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : stair(Blocks.DARK_OAK_STAIRS, i < 0 ? Direction.EAST : Direction.WEST));
            }
         }
         if (Math.abs(k) < 3) {
            this.set(x, 1, z + k, slab(Blocks.SPRUCE_SLAB, SlabType.BOTTOM));
         }
      }
   }

   /** Bottled songs, three shelves high. */
   private void rack(int x, int z) {
      for (int k = -2; k <= 2; k++) {
         boolean end = Math.abs(k) == 2;
         this.set(x, 0, z + k, end ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_PLANKS);
         for (int y = 1; y <= 2; y++) {
            this.set(x, y, z + k, end ? Blocks.STRIPPED_DARK_OAK_LOG : (k + y & 1) == 0 ? hash(x, y, z + k) < .6 ? Blocks.VERDANT_FROGLIGHT : Blocks.PEARLESCENT_FROGLIGHT : hash(x, y, z + k) < .6 ? Blocks.GREEN_STAINED_GLASS : Blocks.PURPLE_STAINED_GLASS);
         }
         this.set(x, 3, z + k, slab(Blocks.DARK_OAK_SLAB, SlabType.BOTTOM));
      }
   }

   /** A sail hung up to dry: one goes round it. */
   private void sail(int x0, int x1, int z, int high) {
      for (int x = x0; x <= x1; x++) {
         for (int y = 0; y < high; y++) {
            this.set(x, y, z, hash(x, 4, z) < .3 ? Blocks.BLACK_WOOL : hash(x, y, z) < .2 ? Blocks.LIGHT_GRAY_WOOL : Blocks.GRAY_WOOL);
         }
         this.set(x, high, z, beam(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
      }
   }

   // ---------------------------------------------------------------- the Quiet One

   private void quiet() {
      this.hull(17, 7.5, true);
      // masts broken off short
      for (int k = 0; k < 8; k++) {
         this.set(-3, k, 9, k > 5 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_LOG);
         if (k < 6) {
            this.set(-3, k, -9, Blocks.DARK_OAK_LOG);
         }
      }
      for (int k = 0; k < 9; k++) {
         this.put(-4 - k / 3, 0, 4 - k, Blocks.DARK_OAK_LOG);
      }
      // the cabin; its door looks inboard
      for (int x = 2; x <= 6; x++) {
         for (int z = -4; z <= 3; z++) {
            boolean wall = x == 2 || x == 6 || z == -4 || z == 3;
            for (int y = 0; y < 4; y++) {
               if (wall && !(x == 2 && z >= -1 && z <= 0 && y < 3)) {
                  this.set(x, y, z, y == 1 && (x + z & 3) == 1 && x != 2 ? Blocks.LIGHT_BLUE_STAINED_GLASS : hash(x, y, z) < .25 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_PLANKS);
               }
            }
            this.set(x, 4, z, x == 6 || x == 2 && z < 1 ? Blocks.DARK_OAK_PLANKS : Blocks.SNOW_BLOCK);
         }
      }
      this.set(5, 0, 2, Blocks.CHISELED_BOOKSHELF.defaultBlockState());
      this.set(4, 0, 2, Blocks.DARK_OAK_PLANKS);
      this.set(5, 0, -3, Blocks.BLUE_ICE);
      for (int z = -15; z <= 15; z++) {
         for (int x = -7; x <= 7; x++) {
            if (this.empty(x, 0, z) && !this.empty(x, -1, z) && Math.abs(x) > 2 && lies(x, z, 5) + .02 * Math.abs(x) > .62) {
               this.set(x, 0, z, Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, Math.clamp((int)((lies(x, z, 5) + .02 * Math.abs(x) - .56) * 14), 1, 3)));
            }
         }
      }
      for (int[] i : new int[][]{{-6, 12}, {6, 9}, {-6, -13}, {6, -9}, {5, -12}}) {
         this.set(i[0], 0, i[1], Blocks.PACKED_ICE);
         this.set(i[0], 1, i[1], Blocks.BLUE_ICE);
      }
   }

   // ---------------------------------------------------------------- the Longreach

   /** Half the width of the Longreach's deck. */
   static double breadth(double z) {
      return z <= 24 ? 14.5 : 14.5 * Math.sqrt(Math.max(0, 1 - Math.pow((z - 24) / 13.2, 2)));
   }

   /** Whether this is her main deck, where he walks and where marks may lie. */
   static boolean main(double x, double z) {
      return z > -21.6 && z < 34 && Math.abs(x) < breadth(z) - 1.4;
   }

   private void longreach() {
      this.at(0, 0, 0, 0);
      int deep = -KEEL;
      for (int z = -36; z <= 36; z++) {
         int top = z < -24 ? 2 : -1;
         for (int y = top; y >= KEEL; y--) {
            double k = Math.max(0, -1 - y) / (double)deep, w = breadth(z + k * k * 7) * (1 - .3 * k * k);
            if (z < -36 + k * 3) {
               continue;
            }
            int n = (int)Math.floor(w);
            for (int x = -n; x <= n; x++) {
               boolean shell = Math.abs(x) > w - 1.7 || z < -34 + k * 3 || breadth(z + 1.7 + k * k * 7) * (1 - .3 * k * k) < Math.abs(x);
               if (y == top) {
                  this.set(x, y, z, shell ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : this.plank(x, z, false));
               } else if (shell) {
                  boolean lamp = y == -4 && Math.abs(x) == n && Math.floorMod(z, 7) == 3 || z == -36 && y == 0 && Math.abs(x) < 12 && Math.floorMod(x, 4) < 2;
                  Block block = lamp ? Blocks.SHROOMLIGHT : side(x, -1 - y, z, y);
                  this.set(x, y, z, block == Blocks.STRIPPED_DARK_OAK_LOG ? beam(block, Direction.Axis.Z) : block.defaultBlockState());
               }
            }
         }
         int n = (int)Math.floor(breadth(z)), next = (int)Math.floor(breadth(z + 1));
         for (int x = -n; x <= n; x++) {
            if (Math.abs(x) == n || Math.abs(x) > next || z == -36) {
               this.set(x, top + 1, z, Blocks.DARK_OAK_PLANKS);
               this.set(x, top + 2, z, slab(Blocks.DARK_OAK_SLAB, SlabType.BOTTOM));
            }
         }
      }
      // the front of the great cabin, and the stairs up to the quarterdeck
      for (int x = -13; x <= 13; x++) {
         for (int y = 0; y < 3; y++) {
            boolean window = y == 1 && Math.abs(x) > 8 && Math.abs(x) % 2 == 0;
            this.set(x, y, -25, window ? Blocks.SHROOMLIGHT : Math.abs(x) % 5 == 0 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_PLANKS);
         }
         if (Math.abs(x) <= 7) {
            for (int k = 0; k < 3; k++) {
               for (int y = 0; y < 2 - k; y++) {
                  this.set(x, y, -24 + k, Blocks.DARK_OAK_PLANKS);
               }
               this.set(x, 2 - k, -24 + k, stair(Math.abs(x) == 7 ? Blocks.DARK_OAK_STAIRS : Blocks.SPRUCE_STAIRS, Direction.NORTH));
            }
         } else {
            this.set(x, 3, -25, Blocks.DARK_OAK_FENCE);
         }
      }
      // the wheel, and nobody at it
      this.set(0, 3, -32, Blocks.STRIPPED_DARK_OAK_LOG);
      this.set(4, 3, -34, Blocks.BARREL);
      this.mast(0, 0, -14, 52, new double[]{.46, .66, .84}, new int[]{17, 13, 9}, true);
      this.mast(0, 0, 14, 48, new double[]{.46, .67, .85}, new int[]{16, 12, 8}, true);
      this.mast(0, 3, -29, 28, new double[]{.55, .85}, new int[]{9, 6}, false);
      // bowsprit
      for (int k = 0; k < 13; k++) {
         this.set(0, 1 + k / 2, 37 + k, beam(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Z));
         if (k < 3) {
            this.set(0, k / 2, 37 + k, beam(Blocks.DARK_OAK_LOG, Direction.Axis.Z));
         }
      }
      this.set(0, 6, 49, hung());
      // the windlass of the Mother's chain, at the rail to the east
      for (int s = -1; s <= 1; s += 2) {
         for (int x = 10; x <= 12; x++) {
            for (int y = 0; y < 3; y++) {
               if (y < 2 || x == 11) {
                  this.set(x, y, s * 3, x == 11 && y == 1 ? Blocks.CHISELED_POLISHED_BLACKSTONE : y == 2 ? Blocks.POLISHED_BLACKSTONE_SLAB : Blocks.POLISHED_BLACKSTONE_BRICKS);
               }
            }
         }
      }
      for (int z = -2; z <= 2; z++) {
         this.set(11, 1, z, beam(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Z));
      }
      for (int s = -1; s <= 1; s += 2) {
         for (int z : new int[]{-20, -9, 9, 20}) {
            this.lamp(s * 13, 0, z, 2);
         }
         this.lamp(s * 13, 3, -35, 2);
         this.lamp(s * 13, 3, -26, 2);
         this.lamp(s * 8, 0, 30, 2);
      }
      this.set(1, 5, 16, Blocks.DARK_OAK_FENCE);
      this.set(1, 4, 16, hung());
      this.set(1, 5, -12, Blocks.DARK_OAK_FENCE);
      this.set(1, 4, -12, hung());
      this.barrels(-12, 0, -23, 5);
      this.barrels(-10, 0, -23, 6);
      this.barrels(11, 0, -23, 7);
      this.barrels(-4, 0, 32, 8);
      this.barrels(3, 0, 31, 9);
   }

   // ---------------------------------------------------------------- boats and bridges

   private void boat(double[] b) {
      this.at(0, 0, 0, 0);
      double c = Math.cos(b[2]), s = Math.sin(b[2]);
      for (int x = (int)b[0] - 9; x <= b[0] + 9; x++) {
         for (int z = (int)b[1] - 9; z <= b[1] + 9; z++) {
            double dx = x - b[0], dz = z - b[1], along = dx * s + dz * c, across = dx * c - dz * s;
            for (int d = 0; d < 4; d++) {
               double e = Math.pow(along / (7.4 - d * .7), 2) + Math.pow(across / (3.9 - d * .8), 2);
               if (e > 1) {
                  continue;
               }
               double in = Math.pow(along / (6.3 - d * .7), 2) + Math.pow(across / (2.9 - d * .8), 2);
               if (d == 0 && in > 1) {
                  this.set(x, -5, z, Blocks.DARK_OAK_PLANKS);
                  this.set(x, -4, z, slab(Blocks.DARK_OAK_SLAB, SlabType.BOTTOM));
               } else if (d == 0) {
                  this.set(x, -5, z, Blocks.SPRUCE_PLANKS);
               } else {
                  this.set(x, -5 - d, z, d == 1 ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.BLACK_TERRACOTTA);
               }
            }
         }
      }
   }

   /** Boards on two beams, four wide, posts and rope at both sides; it clears its own way through a bulwark. */
   private void bridge(double[] p) {
      this.at(0, 0, 0, 0);
      double total = 0;
      for (int leg = 0; leg + 3 < p.length; leg += 3) {
         total += Math.hypot(p[leg + 3] - p[leg], p[leg + 4] - p[leg + 1]);
      }
      // first what one walks on, then the posts beside it, so that no post stands in a bend
      for (int pass = 0; pass < 2; pass++) {
         double before = 0;
         for (int leg = 0; leg + 3 < p.length; leg += 3) {
            double x0 = p[leg], z0 = p[leg + 1], y0 = p[leg + 2], dx = p[leg + 3] - x0, dz = p[leg + 4] - z0, dy = p[leg + 5] - y0, l = Math.hypot(dx, dz);
            for (int x = (int)(Math.min(x0, x0 + dx) - 4); x <= Math.max(x0, x0 + dx) + 4; x++) {
               for (int z = (int)(Math.min(z0, z0 + dz) - 4); z <= Math.max(z0, z0 + dz) + 4; z++) {
                  double raw = ((x - x0) * dx + (z - z0) * dz) / (l * l), t = Math.clamp(raw, 0, 1), off = Math.hypot(x - x0 - dx * t, z - z0 - dz * t), far = before + l * t;
                  int whole = (int)Math.floor(Math.round((y0 + dy * t) * 2) / 2.0);
                  boolean half = Math.round((y0 + dy * t) * 2) / 2.0 - whole > .4;
                  if (pass == 0 && off <= 2.05) {
                     for (int y = whole; y <= whole + 5; y++) {
                        this.air(x, y, z);
                     }
                     Block plank = Math.floorMod((int)(far + .3), 5) == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS;
                     if (this.empty(x, whole - 1, z)) {
                        this.set(x, whole - 1, z, plank);
                        if (Math.abs(off - 1.2) < .55) {
                           this.put(x, whole - 2, z, Blocks.STRIPPED_DARK_OAK_WOOD);
                        }
                     }
                     if (half && this.empty(x, whole, z)) {
                        this.set(x, whole, z, slab(plank == Blocks.DARK_OAK_PLANKS ? Blocks.DARK_OAK_SLAB : Blocks.SPRUCE_SLAB, SlabType.BOTTOM));
                     }
                  } else if (pass == 1 && off > 2.05 && off <= 2.9 && raw > 0 && raw < 1 && far > 2 && far < total - 2 && this.empty(x, whole - 1, z) && this.empty(x, whole, z) && this.empty(x, whole - 2, z)) {
                     this.set(x, whole - 1, z, Blocks.DARK_OAK_PLANKS);
                     this.set(x, whole, z, Blocks.DARK_OAK_FENCE);
                     int post = Math.floorMod((int)far, 7);
                     if (post == 0) {
                        this.set(x, whole + 1, z, Blocks.DARK_OAK_FENCE);
                        if (Math.floorMod((int)far, 14) == 0 && this.empty(x, whole + 2, z)) {
                           this.set(x, whole + 2, z, Blocks.LANTERN);
                        }
                     }
                  }
               }
            }
            before += l;
         }
      }
   }

   /** What a row of the Last Boards is: places in the gate's own numbers and what is laid there. */
   static List<Row> row(int row) {
      List<Row> all = new ArrayList<>();
      int z = FIRST_ROW + row;
      double feet = Math.round(Math.min(3, row * 3.0 / (ROWS - 3)) * 2) / 2.0;
      int whole = (int)Math.floor(feet);
      for (int x = -3; x <= 3; x++) {
         if (Math.abs(x) == 3) {
            all.add(new Row(new BlockPos(x, whole - 1, z), Blocks.DARK_OAK_PLANKS.defaultBlockState()));
            all.add(new Row(new BlockPos(x, whole, z), Blocks.DARK_OAK_FENCE.defaultBlockState().setValue(net.minecraft.world.level.block.FenceBlock.NORTH, row > 0).setValue(net.minecraft.world.level.block.FenceBlock.SOUTH, row < ROWS - 1)));
            continue;
         }
         boolean dark = row % 5 == 0;
         all.add(new Row(new BlockPos(x, whole - 1, z), (dark ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS).defaultBlockState()));
         if (feet > whole) {
            all.add(new Row(new BlockPos(x, whole, z), slab(dark ? Blocks.DARK_OAK_SLAB : Blocks.SPRUCE_SLAB, SlabType.BOTTOM)));
         }
      }
      return all;
   }

   record Row(BlockPos at, BlockState state) {
   }

   /** Before the boards are laid only two beams go across; and both bulwarks are open there. */
   private void beams() {
      this.at(0, 0, 0, 0);
      for (int x = -2; x <= 2; x++) {
         for (int y = 0; y <= 4; y++) {
            this.air(x, y, FIRST_ROW - 1);
            this.air(x, y, FIRST_ROW - 2);
            this.air(x, y + 3, -36);
            this.air(x, y + 3, -35);
         }
         // a rope across, until then
      }
      for (int row = 0; row < ROWS; row++) {
         int whole = (int)Math.floor(Math.round(Math.min(3, row * 3.0 / (ROWS - 3)) * 2) / 2.0);
         for (int s = -1; s <= 1; s += 2) {
            this.put(s, whole - 2, FIRST_ROW + row, Blocks.STRIPPED_DARK_OAK_WOOD);
         }
      }
   }
}
