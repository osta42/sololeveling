package com.sololeveling;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SeaPickleBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * The beach of The Low-Tide Court, block by block (docs/gates/d7-low-tide-court.md, sections 4 and 5): the bar of sand and the
 * gully round it, pools, a wreck, nine seats, the stern of a galleon, and the flats and dunes that are only seen.
 */
final class GateD7Place {
   /** The middle of the bar, and of the court. */
   static final double MZ = -4.0, COURT = -14.0;
   /** Kind, x, z and yaw of the nine seats, for each arrangement; a seat looks at the middle of the court. */
   static final double[][][] SEATS = {
      {{2, -17, -8}, {0, -17.5, -15}, {3, -15.5, -22}, {1, 15.5, -22}, {0, 17.5, -15}, {2, 17, -8}, {3, -13, -1}, {1, 13, -1}, {0, 21, -28}},
      {{1, -17, -8}, {3, -17.5, -15}, {2, -15.5, -22}, {0, 15.5, -22}, {1, 17.5, -15}, {3, 17, -8}, {0, -13, -1}, {2, 13, -1}, {1, -21, -28}}};
   /** Pools: x, z, half width, half depth. */
   static final double[][][] POOLS = {
      {{-22, 11, 5, 3.6}, {21, 7, 5.5, 3.4}, {12, 21, 3.4, 2.6}, {-12, 24, 3, 2.2}, {27, -6, 3, 4}, {-28, -4, 3, 3.6}, {9, -36, 3.4, 1.8}},
      {{12, 16, 4, 3}, {19, 9, 4.4, 3.2}, {13, 2.5, 3.2, 1.8}, {-24, 20, 3.4, 2.6}, {28, -4, 3, 4.4}, {-29, -8, 2.8, 4}, {-9, -36, 3.4, 1.8}}};
   /** Rocks one can stand behind: x, z, half size. */
   static final double[][][] ROCKS = {{{-9, 17, 1.6}, {25, 16, 2.2}, {-29, 5, 2}, {27, -18, 1.8}}, {{8, 23, 1.6}, {-13, 24, 2}, {27, 3, 2}, {-28, -18, 1.8}}};
   /** The smallest seat. */
   static final double[][] CASTLE = {{25.5, -21}, {-26.5, -21}};

   private final FloorCanvas c;
   private final int arr;

   private GateD7Place(FloorCanvas c, int arr) {
      this.c = c;
      this.arr = arr;
   }

   static void build(FloorCanvas c, int arrangement) {
      GateD7Place p = new GateD7Place(c, arrangement);
      p.sand();
      p.dunes();
      p.jetty();
      for (double[] pool : POOLS[arrangement]) {
         p.pool(pool);
      }
      for (double[] rock : ROCKS[arrangement]) {
         p.rock(rock[0], rock[1], rock[2]);
      }
      if (arrangement == 0) {
         p.wreckAcross();
      } else {
         p.wreckAlong();
         p.groyne();
      }
      p.stern();
      for (double[] seat : SEATS[arrangement]) {
         p.seat(seat);
      }
      p.litter();
   }

   private static double hash(int x, int y, int z) {
      return Sculpt.hash(x, y, z);
   }

   /** How far the bar reaches this way. */
   static double shore(double x, double z) {
      double a = Math.atan2(x, z - MZ);
      return 35.0 + 1.3 * Math.sin(a * 3 + 0.7) + 0.9 * Math.sin(a * 7 + 2.1) + 0.5 * Math.sin(a * 13);
   }

   /** Blocks inside the bar's edge; below 0 it is the gully, below {@link #GULLY} the flats. */
   static double inside(double x, double z) {
      return shore(x, z) - Math.hypot(x, z - MZ);
   }

   static final double GULLY = -6.0;

   private boolean pooled(double x, double z, double more) {
      for (double[] p : POOLS[this.arr]) {
         if (GateD7Tide.pool(p, x, z) < 1.0 + more) {
            return true;
         }
      }
      return false;
   }

   /** Sand of the bar: dry on its ribs, stone-hard where the sea has beaten it. */
   private static Block bar(int x, int z) {
      double rib = Math.sin((z + 3.2 * Math.sin(x * 0.11) + 1.6 * Math.sin(x * 0.31)) * 1.15), h = hash(x, 1, z), w = Sculpt.blob(x + 90, z + 90, 4);
      return rib < -0.72 && w > 0.42 ? Blocks.SANDSTONE : w > 0.7 && h > 0.45 ? Blocks.SMOOTH_SANDSTONE : FloorBlocks.STILL_SAND.get();
   }

   private void sand() {
      for (int x = -58; x <= 58; x++) {
         for (int z = -61; z <= 58; z++) {
            double in = inside(x, z), far = Math.hypot(x, z - MZ);
            if (in >= 0.0) {
               for (int y = -5; y <= -1; y++) {
                  // its flank is seen from the gully; within it nothing below two is
                  if (y >= -3 || in < 2.5) {
                     this.c.set(x, y, z, y == -1 ? bar(x, z) : y == -2 && hash(x, y, z) > 0.6 ? Blocks.SANDSTONE : FloorBlocks.STILL_SAND.get());
                  }
               }
            } else if (in > GULLY) {
               this.c.set(x, -6, z, hash(x, 6, z) > 0.7 ? Blocks.DARK_PRISMARINE : hash(x, 7, z) > 0.4 ? Blocks.PRISMARINE : Blocks.MUD);
               this.c.set(x, -7, z, Blocks.SANDSTONE);
            } else if (far < 56.5 + 2.5 * hash(x / 3, 2, z / 3)) {
               double rib = Math.sin((z + 2.6 * Math.sin(x * 0.13)) * 0.9);
               this.c.set(x, -2, z, rib < -0.55 ? Blocks.SMOOTH_SANDSTONE : rib < -0.2 ? Blocks.SANDSTONE : FloorBlocks.STILL_SAND.get());
               if (in > GULLY - 2.0) {
                  for (int y = -6; y <= -3; y++) {
                     this.c.set(x, y, z, Blocks.SANDSTONE);
                  }
               } else {
                  this.c.set(x, -3, z, Blocks.SANDSTONE);
               }
            }
         }
      }
      // humps the wind has made, half a block high, clear of the ways and of the court
      for (int i = 0; i < 26; i++) {
         double x = -30 + 60 * hash(i, 31, this.arr), z = -36 + 64 * hash(i, 32, this.arr), a = 2.4 + 3.4 * hash(i, 33, 1), b = 0.9 + 0.9 * hash(i, 34, 1);
         if (inside(x, z) < 4.0 || Math.hypot(x, z - COURT) < 15.5 || Math.hypot(x, z - 28) < 6.0 || this.pooled(x, z, 1.6)) {
            continue;
         }
         for (int px = (int)(x - a); px <= x + a; px++) {
            for (int pz = (int)(z - b); pz <= z + b; pz++) {
               if (Math.pow((px - x) / a, 2) + Math.pow((pz - z) / b, 2) < 1.0 && !this.pooled(px, pz, 0.3) && Math.hypot(px, pz - 28) > 5.0) {
                  this.c.put(px, 0, pz, FloorBlocks.STILL_SAND_SLAB.get());
               }
            }
         }
      }
   }

   private void dunes() {
      for (int x = -46; x <= 46; x++) {
         for (int z = 41; z <= 58; z++) {
            double far = Math.hypot(x, z - MZ);
            if (inside(x, z) > GULLY - 1.5 || far > 60.0) {
               continue;
            }
            double high = Math.min(8.0, (z - 41 - 0.006 * x * x) * 0.62) * (0.55 + 0.9 * Sculpt.blob(x + 50, z + 20, 8)) + 0.5 * Math.sin(x * 0.4 + z * 0.2);
            int top = -2 + (int)Math.floor(high);
            for (int y = Math.max(-1, top - 3); y <= top; y++) {
               this.c.set(x, y, z, FloorBlocks.STILL_SAND.get());
            }
            if (top >= -1 && high % 1.0 > 0.5) {
               this.c.set(x, top + 1, z, FloorBlocks.STILL_SAND_SLAB.get());
            } else if (top > 1 && hash(x, 41, z) > 0.8) {
               // grass needs earth under it
               this.c.set(x, top, z, hash(x, 43, z) > 0.5 ? Blocks.ROOTED_DIRT : Blocks.COARSE_DIRT);
               this.c.set(x, top + 1, z, hash(x, 42, z) > 0.8 ? Blocks.DEAD_BUSH : Blocks.SHORT_GRASS);
            }
            // a fence, half blown under
            if (z == 49 + (int)(2 * Math.sin(x * 0.15)) && Math.floorMod(x, 9) < 6 && Math.abs(x) > 5 && top > 0) {
               this.c.set(x, top + 1, z, hash(x, 44, 3) > 0.25 ? Blocks.SPRUCE_FENCE : Blocks.AIR);
            }
         }
      }
   }

   /** The jetty hunters came along, broken off over the gully. */
   private void jetty() {
      BlockState slab = Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
      for (int z = 31; z <= 56; z++) {
         boolean gone = z >= 34 && z <= 39;
         for (int x = -1; x <= 1; x++) {
            if (gone ? hash(x, 51, z) > 0.86 && z != 36 && z != 37 : hash(x, 51, z) > 0.1) {
               this.c.set(x, z < 40 ? 0 : 1, z, z < 40 ? Blocks.SPRUCE_SLAB.defaultBlockState() : slab);
            }
         }
         if (z % 4 == 1) {
            for (int s = -2; s <= 2; s += 4) {
               int top = 1 + (int)(3 * hash(s, 52, z));
               for (int y = z > 33 && z < 41 ? -6 : -1; y <= top; y++) {
                  this.c.set(s, y, z, y < 0 ? Blocks.MOSSY_COBBLESTONE_WALL : Blocks.STRIPPED_SPRUCE_LOG);
               }
            }
         }
      }
      this.c.set(-2, 3, 33, Blocks.SPRUCE_FENCE);
      this.c.set(-2, 4, 33, Blocks.SPRUCE_FENCE);
   }

   private void pool(double[] p) {
      for (int x = (int)(p[0] - p[2] - 2); x <= p[0] + p[2] + 2; x++) {
         for (int z = (int)(p[1] - p[3] - 2); z <= p[1] + p[3] + 2; z++) {
            double q = GateD7Tide.pool(p, x, z);
            if (q >= 1.0 || inside(x, z) < 2.0) {
               continue;
            }
            boolean rim = GateD7Tide.pool(p, x + 1, z) >= 1.0 || GateD7Tide.pool(p, x - 1, z) >= 1.0 || GateD7Tide.pool(p, x, z + 1) >= 1.0 || GateD7Tide.pool(p, x, z - 1) >= 1.0;
            double h = hash(x, 61, z);
            if (rim) {
               this.c.set(x, -2, z, Blocks.SANDSTONE);
               this.c.set(x, -1, z, h > 0.75 ? Blocks.PRISMARINE_SLAB : FloorBlocks.STILL_SAND_SLAB.get());
               continue;
            }
            this.c.air(x, -1, z);
            this.c.set(x, -2, z, h > 0.8 ? Blocks.DEAD_BRAIN_CORAL_BLOCK : h > 0.62 ? Blocks.PRISMARINE : h > 0.5 ? Blocks.DEAD_TUBE_CORAL_BLOCK : h > 0.4 ? Blocks.SMOOTH_SANDSTONE : FloorBlocks.STILL_SAND.get());
            this.c.set(x, -3, z, Blocks.SANDSTONE);
            double g = hash(x, 62, z);
            if (g > 0.8) {
               this.c.set(x, -1, z, g > 0.95 ? Blocks.SEA_PICKLE.defaultBlockState().setValue(SeaPickleBlock.WATERLOGGED, false).setValue(SeaPickleBlock.PICKLES, 3)
                  : (g > 0.9 ? Blocks.DEAD_FIRE_CORAL_FAN : g > 0.85 ? Blocks.DEAD_HORN_CORAL : Blocks.DEAD_BUBBLE_CORAL_FAN).defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, false));
            }
         }
      }
   }

   private void rock(double x, double z, double r) {
      for (int px = (int)(x - r - 1); px <= x + r + 1; px++) {
         for (int pz = (int)(z - r - 1); pz <= z + r + 1; pz++) {
            double d = Math.hypot(px - x, pz - z) / (r + 0.5 * hash(px, 71, pz));
            int top = (int)Math.floor((1.0 - d) * r * 1.9 + 0.6);
            for (int y = 0; y <= Math.min(top, 3); y++) {
               double h = hash(px, y + 72, pz);
               this.c.set(px, y, pz, y == 0 && h > 0.5 ? Blocks.MOSSY_COBBLESTONE : h > 0.75 ? Blocks.CALCITE : h > 0.4 ? Blocks.ANDESITE : Blocks.TUFF);
            }
         }
      }
   }

   // ---------------------------------------------------------------- wrecks

   private static Block timber(int x, int y, int z) {
      double h = hash(x, y, z);
      return h > 0.72 ? Blocks.STRIPPED_SPRUCE_LOG : h > 0.4 ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS;
   }

   private static BlockState along(Block log, Direction.Axis axis) {
      return log.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   /** One rib of a ship: from the keel out and up, to this height. {@code along} is the ship's own axis x or z. */
   private void rib(int at, int mid, double half, int high, boolean alongX) {
      for (int s = -1; s <= 1; s += 2) {
         int last = 0;
         for (int y = 0; y <= high; y++) {
            double t = (y + 1.0) / 9.0;
            int out = (int)Math.round(half * Math.pow(Math.min(1.0, t * 1.25), 0.55));
            for (int o = Math.max(1, Math.min(last, out)); o <= Math.max(1, out); o++) {
               if (y == 0 || o >= last) {
                  int x = alongX ? at : mid + s * o, z = alongX ? mid + s * o : at;
                  this.c.set(x, y, z, y > 0 && o == out && last == out ? along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Y) : along(Blocks.DARK_OAK_LOG, alongX ? Direction.Axis.Z : Direction.Axis.X));
               }
            }
            last = Math.max(1, out);
         }
      }
   }

   private static double hull(double t) {
      return Math.sqrt(Math.max(0.0, 1.0 - t * t));
   }

   /** Arrangement 0: a ship lies across the way, broken in two, and the way goes through between the halves. */
   private void wreckAcross() {
      int z = 9;
      for (int x = -27; x <= 27; x++) {
         if (Math.abs(x) < 5) {
            continue;
         }
         double t = Math.abs(x) / 29.0, half = 5.2 * hull(t);
         this.c.set(x, 0, z, along(Blocks.DARK_OAK_LOG, Direction.Axis.X));
         if (Math.floorMod(x, 3) == 0 && half > 1.4) {
            int high = 2 + (int)(5.6 * hash(x, 81, 2)) + (Math.abs(x) > 19 ? 2 : 0);
            this.rib(x, z, half, Math.min(8, high), true);
         }
         // what is left of her planks, more towards the ends
         for (int s = -1; s <= 1; s += 2) {
            for (int y = 0; y <= 5; y++) {
               int out = (int)Math.round(half * Math.pow(Math.min(1.0, (y + 1) / 9.0 * 1.25), 0.55));
               if (out > 1 && hash(x / 4, y + 82, s) < (Math.abs(x) - 7) / 20.0 && !(s > 0 && Math.abs(x) > 9 && Math.abs(x) < 14)) {
                  this.c.put(x, y, z + s * (out + 1), timber(x, y, z + s));
               }
            }
         }
      }
      for (int s = -1; s <= 1; s += 2) {
         // stem and stern post
         for (int y = 0; y <= 8; y++) {
            this.c.set(s * (28 + y / 4), y, z, Blocks.STRIPPED_DARK_OAK_LOG);
         }
      }
      // her mast lies towards the court
      for (int i = 0; i < 13; i++) {
         this.c.set(-8 - i / 3, 0, 3 - i / 2, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z));
         this.c.set(-8 - i / 3, 0, 2 - i / 2, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z));
      }
      this.barrels(7, 12);
      this.barrels(-16, 9);
   }

   /** Arrangement 1: she lies in the west, open at both ends; one may walk through her. */
   private void wreckAlong() {
      int x = -12;
      for (int z = -2; z <= 24; z++) {
         double t = (z - 10.0) / 17.0, half = 5.0 * hull(t);
         if (Math.floorMod(z, 3) == 0 && half > 1.6) {
            int high = 3 + (int)(5.4 * hash(z, 83, 2));
            this.rib(z, x, half, Math.min(8, high), false);
            // a floor of hers is a way through: no beam across it
            for (int o = -2; o <= 2; o++) {
               this.c.air(x + o, 0, z);
            }
         }
         for (int s = -1; s <= 1; s += 2) {
            for (int y = 0; y <= 6; y++) {
               int out = (int)Math.round(half * Math.pow(Math.min(1.0, (y + 1) / 9.0 * 1.25), 0.55));
               if (out > 3 && hash(z / 4, y + 84, s) < 0.62 - y * 0.07 && !(z > 8 && z < 13 && s > 0)) {
                  this.c.put(x + s * (out + 1), y, z, timber(x + s, y, z));
               }
            }
         }
      }
      // two of her deck beams still hold, with a scrap of deck
      for (int z : new int[]{6, 15}) {
         for (int o = -5; o <= 5; o++) {
            this.c.set(x + o, 6, z, along(Blocks.DARK_OAK_LOG, Direction.Axis.X));
            if (hash(o, 85, z) > 0.3) {
               this.c.set(x + o, 7, z + 1, Blocks.SPRUCE_SLAB);
               this.c.set(x + o, 7, z, Blocks.SPRUCE_SLAB);
            }
         }
      }
      this.c.set(x, 5, 6, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      this.barrels(-15, 17);
      this.barrels(-9, 3);
   }

   private void barrels(int x, int z) {
      this.c.set(x, 0, z, Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP));
      this.c.set(x + 1, 0, z, Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.EAST));
      this.c.set(x, 0, z + 1, Blocks.COMPOSTER);
   }

   /** A row of old posts out from the shore, lower and lower, with boards between some. */
   private void groyne() {
      for (int i = 0; i < 24; i++) {
         int x = 6 + i, z = 22 - (int)(i * 0.42);
         if (inside(x, z) < 1.0) {
            break;
         }
         int top = i % 2 == 0 ? 2 - i / 12 + (hash(i, 86, 1) > 0.6 ? 1 : 0) : 0;
         if (i == 7 || i == 8 || i == 16 || i == 17) {
            continue;
         }
         for (int y = 0; y <= top; y++) {
            this.c.set(x, y, z, y == 0 ? hash(i, 87, 1) > 0.5 ? Blocks.MOSSY_COBBLESTONE_WALL : Blocks.STRIPPED_SPRUCE_LOG : Blocks.STRIPPED_SPRUCE_LOG);
         }
      }
   }

   // ---------------------------------------------------------------- the court

   /** The stern of a galleon, aground and leaning to the west: his high seat. */
   private void stern() {
      // the dais, two half circles of beaten sand edged with calcite
      for (int x = -11; x <= 11; x++) {
         for (int z = -31; z <= -22; z++) {
            double far = Math.hypot(x, (z + 30.5) * 1.35);
            if (far < 11.2) {
               boolean edge = far > 9.9;
               this.c.set(x, 0, z, edge ? hash(x, 91, z) > 0.4 ? Blocks.SMOOTH_SANDSTONE_SLAB : Blocks.SMOOTH_QUARTZ_SLAB : hash(x, 91, z) > 0.8 ? Blocks.CALCITE : Blocks.SMOOTH_SANDSTONE);
               if (far < 8.4) {
                  this.c.set(x, 1, z, far > 7.2 ? hash(x, 92, z) > 0.4 ? Blocks.SMOOTH_SANDSTONE_SLAB : Blocks.SMOOTH_QUARTZ_SLAB : hash(x, 92, z) > 0.75 ? Blocks.CALCITE : Blocks.CUT_SANDSTONE);
               }
            }
         }
      }
      for (int y = 0; y <= 19; y++) {
         int lean = -y / 6;
         double wide = 7.6 + 1.9 * Math.sin(Math.min(1.0, y / 13.0) * 1.9) - Math.max(0, y - 14) * 0.5;
         int w = (int)Math.round(wide);
         for (int x = -w; x <= w; x++) {
            boolean corner = Math.abs(x) == w, sill = y == 6 || y == 11 || y == 16;
            boolean door = Math.abs(x) <= 2 && y >= 2 && y <= 6, arch = y > 16 && Math.hypot(x / (double)w, (y - 16) / 3.6) > 1.0;
            if (door || arch) {
               continue;
            }
            int row = y >= 7 && y <= 9 ? 0 : y >= 12 && y <= 14 ? 1 : -1;
            boolean glass = row >= 0 && Math.floorMod(x + 7, 3) != 0 && Math.abs(x) < w - 1 && !(row == 0 && Math.abs(x) <= 1);
            boolean gone = hash(x / 2, y + 93, 5) > 0.93 && y > 4 && !sill;
            if (gone) {
               continue;
            }
            Block b = corner ? y % 4 == 3 ? Blocks.WAXED_WEATHERED_CUT_COPPER : Blocks.STRIPPED_DARK_OAK_LOG : sill ? Blocks.DARK_OAK_PLANKS : glass ? hash(x, y, 95) > 0.82 ? null : hash(x, y, 96) > 0.6 ? Blocks.LIGHT_GRAY_STAINED_GLASS : Blocks.LIGHT_BLUE_STAINED_GLASS
               : Math.abs(x) == 3 && y < 7 ? Blocks.WAXED_EXPOSED_CUT_COPPER : row >= 0 ? Blocks.WAXED_EXPOSED_CUT_COPPER : y < 3 && hash(x, y, 97) > 0.45 ? Blocks.CALCITE : timber(x, y + 1, 0);
            if (b != null) {
               this.c.set(x + lean, y, -31, b);
            }
            if (sill) {
               // the galleries stand out by half a block
               this.c.set(x + lean, y, -30, Blocks.DARK_OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
            }
         }
         // her sides run away behind, more broken the farther they go
         for (int s = -1; s <= 1; s += 2) {
            for (int k = 1; k <= 6; k++) {
               if (y < 16 - k && hash(s * 3 + k / 2, y + 98, 4) > 0.1 + k * 0.1) {
                  this.c.set(s * w + lean, y, -31 - k, timber(s, y, k + 40));
               }
            }
         }
      }
      // the room behind the door, dark
      for (int x = -3; x <= 3; x++) {
         for (int z = -34; z <= -32; z++) {
            this.c.set(x, 0, z, Blocks.DARK_OAK_PLANKS);
            this.c.set(x, 1, z, Blocks.DARK_OAK_PLANKS);
            this.c.set(x - 1, 7, z, Blocks.DARK_OAK_PLANKS);
            for (int y = 2; y <= 6; y++) {
               if (Math.abs(x) == 3 || z == -34) {
                  this.c.set(x, y, z, Blocks.BLACK_TERRACOTTA);
               }
            }
         }
      }
      // the stump of a mast, lanterns at the corners
      for (int y = 8; y <= 27; y++) {
         this.c.set(-1 - y / 9, y, -36, y % 7 == 0 ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.SPRUCE_LOG);
      }
      for (int x = -6; x <= 5; x++) {
         this.c.set(x - 3, 23, -36, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X));
      }
      for (int y = 2; y <= 8; y++) {
         this.c.set(-1, y, -36, Blocks.SPRUCE_LOG);
      }
      for (int s = -1; s <= 1; s += 2) {
         this.c.set(s * 8 - 3, 17, -30, Blocks.LANTERN);
         this.c.set(s * 8 - 3, 16, -30, Blocks.DARK_OAK_PLANKS);
      }
   }

   /** What of a seat is real: a plinth to stand on, stones and wood about it, and an unseen back where the carving is. */
   private void seat(double[] seat) {
      int kind = (int)seat[0], x = (int)Math.round(seat[1]), z = (int)Math.round(seat[2]);
      Block low = kind == 0 ? Blocks.CALCITE : kind == 1 ? Blocks.SPRUCE_PLANKS : kind == 2 ? Blocks.BONE_BLOCK : Blocks.DARK_OAK_PLANKS, edge = kind == 1 || kind == 3 ? Blocks.SPRUCE_SLAB : Blocks.SMOOTH_SANDSTONE_SLAB;
      double a = Math.toRadians(yaw(seat[1], seat[2])), dx = -Math.sin(a), dz = Math.cos(a);
      for (int px = -3; px <= 3; px++) {
         for (int pz = -3; pz <= 3; pz++) {
            // how far before the seat, and to its side
            double on = px * dx + pz * dz, off = Math.abs(px * dz - pz * dx);
            if (off < 2.3 && on > -2.0 && on < 1.6) {
               this.c.set(x + px, 0, z + pz, low);
               if (on < -0.7 && off < 1.9) {
                  for (int y = 1; y <= 4; y++) {
                     this.c.set(x + px, y, z + pz, Sculpt.WALL);
                  }
               }
            } else if (off < 2.3 && on >= 1.6 && on < 2.7) {
               this.c.set(x + px, 0, z + pz, edge);
            }
         }
      }
   }

   /** A seat looks at the middle of the court. */
   static float yaw(double x, double z) {
      return (float)Math.toDegrees(Math.atan2(x, COURT - z));
   }

   /** Weed, shells, stones and lost things. */
   private void litter() {
      for (int x = -36; x <= 36; x++) {
         for (int z = -40; z <= 32; z++) {
            if (inside(x, z) < 1.5 || !this.c.empty(x, 0, z) || this.c.empty(x, -1, z) || this.pooled(x, z, 0.4) || Math.hypot(x, z - 28) < 4.5) {
               continue;
            }
            double h = hash(x, 101, z), court = Math.hypot(x, z - COURT);
            if (court < 13.0) {
               continue;
            }
            Block b = h > 0.9965 ? Blocks.DEAD_TUBE_CORAL : h > 0.993 ? Blocks.DEAD_BRAIN_CORAL_FAN : h > 0.987 ? Blocks.MOSS_CARPET : h > 0.984 ? Blocks.ANDESITE_SLAB : h > 0.982 ? Blocks.DEAD_FIRE_CORAL : null;
            if (b != null) {
               BlockState s = b.defaultBlockState();
               this.c.set(x, 0, z, s.hasProperty(BlockStateProperties.WATERLOGGED) ? s.setValue(BlockStateProperties.WATERLOGGED, false) : s);
            }
         }
      }
   }
}
