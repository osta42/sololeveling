package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * The lighthouse of The Last Lamp, block by block (docs/gates/e1-last-lamp.md, sections 3 and 4): the gallery, the lamp deck
 * and its stairs, the drum and the dome, the ledge nobody is shown, and all that the fog hides until the end.
 */
final class GateE1Place {
   private final FloorCanvas c;
   private final int arr;

   private GateE1Place(FloorCanvas c, int arr) {
      this.c = c;
      this.arr = arr;
   }

   static void build(FloorCanvas c, int arrangement) {
      GateE1Place p = new GateE1Place(c, arrangement);
      p.rocks();
      p.shaft();
      p.gallery();
      p.deck();
      p.lamp();
      p.stairs();
      p.dressing();
      p.ledge();
   }

   private static double hash(int x, int y, int z) {
      return Sculpt.hash(x, y, z);
   }

   /** Inside a round of this radius, with a neighbour outside: a ring no one can slip through. */
   private static boolean rim(int x, int z, double r) {
      if (Math.hypot(x, z) > r) {
         return false;
      }
      for (int i = -1; i <= 1; i++) {
         for (int k = -1; k <= 1; k++) {
            if (Math.hypot(x + i, z + k) > r) {
               return true;
            }
         }
      }
      return false;
   }

   private static Block white(int x, int y, int z) {
      double h = hash(x, y, z), w = Sculpt.blob(x * 2 + z * 3, y, 11);
      return w > 0.74 ? Blocks.DIORITE : h > 0.62 ? Blocks.SMOOTH_QUARTZ : h > 0.56 ? Blocks.POLISHED_DIORITE : Blocks.CALCITE;
   }

   private static Block copper(int x, int y, int z) {
      return hash(x, y, z + 5) > 0.45 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : Blocks.WAXED_WEATHERED_CUT_COPPER;
   }

   // ---------------------------------------------------------------- below the fog

   private static double top(int x, int z) {
      double d = Math.hypot(x, z), a = Math.atan2(x, z);
      return -28.5 - (d - 13.0) * 0.52 + 3.2 * Math.sin(a * 3 + 0.8) * (d - 12) / 16.0 + 2.4 * (Sculpt.blob(x + 40, z + 40, 5) - 0.5) + hash(x, 9, z);
   }

   private void rocks() {
      for (int x = -31; x <= 31; x++) {
         for (int z = -31; z <= 31; z++) {
            double d = Math.hypot(x, z);
            if (d < 12.0 || d > 31.4) {
               continue;
            }
            int top = (int)Math.floor(top(x, z));
            // level ground for the cottage
            if (x >= -26 && x <= -15 && z >= 10 && z <= 20) {
               top = -34;
            }
            if (d > 29.5) {
               top = Math.min(top, -38);
            }
            for (int y = Math.max(-42, top - 3); y <= top; y++) {
               double h = hash(x, y, z);
               Block b = y <= -36 ? h > 0.6 ? Blocks.MOSSY_COBBLESTONE : h > 0.3 ? Blocks.STONE : Blocks.TUFF : h > 0.7 ? Blocks.ANDESITE : h > 0.4 ? Blocks.STONE : Blocks.TUFF;
               this.c.set(x, y, z, y == top && y > -35 && Sculpt.blob(x, z, 21) > 0.52 ? Blocks.MOSS_BLOCK : b);
            }
            if (top > -35 && top > -42 && Sculpt.blob(x, z, 21) > 0.55 && hash(x, 77, z) > 0.55) {
               this.c.set(x, top + 1, z, hash(x, 78, z) > 0.8 ? Blocks.OXEYE_DAISY : hash(x, 79, z) > 0.5 ? Blocks.SHORT_GRASS : Blocks.MOSS_CARPET);
            }
         }
      }
      this.cottage();
      // the jetty, to the north-east, and its lamp
      for (int i = 0; i < 9; i++) {
         for (int w = 0; w < 2; w++) {
            this.c.set(21 + i, -35, -13 - i + w, Blocks.SPRUCE_PLANKS);
            this.c.set(22 + i, -35, -13 - i + w, Blocks.SPRUCE_PLANKS);
         }
         if (i % 3 == 2) {
            for (int y = -42; y <= -34; y++) {
               this.c.set(23 + i, y, -13 - i, Blocks.SPRUCE_FENCE);
            }
         }
      }
      this.c.set(31, -33, -21, Blocks.LANTERN);
   }

   private void cottage() {
      BlockState roofN = Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH), roofS = roofN.setValue(StairBlock.FACING, Direction.NORTH);
      for (int x = -25; x <= -17; x++) {
         for (int z = 12; z <= 18; z++) {
            boolean wall = x == -25 || x == -17 || z == 12 || z == 18;
            this.c.set(x, -34, z, Blocks.COBBLESTONE);
            if (wall) {
               boolean corner = (x == -25 || x == -17) && (z == 12 || z == 18);
               for (int y = -33; y <= -31; y++) {
                  this.c.set(x, y, z, corner ? Blocks.DARK_OAK_LOG : y == -33 ? Blocks.STONE_BRICKS : Blocks.CALCITE);
               }
            }
         }
      }
      for (int i = 0; i <= 4; i++) {
         for (int x = -26; x <= -16; x++) {
            this.c.set(x, -31 + i, 11 + i, roofN);
            this.c.set(x, -31 + i, 19 - i, roofS);
            if (i > 0 && (x == -25 || x == -17)) {
               for (int z = 11 + i + 1; z < 19 - i; z++) {
                  this.c.set(x, -31 + i, z, Blocks.CALCITE);
               }
            }
         }
      }
      for (int x = -26; x <= -16; x++) {
         this.c.set(x, -26, 15, Blocks.DARK_OAK_SLAB);
      }
      // the lit windows, the door, the chimney
      for (int[] w : new int[][]{{-17, 14}, {-17, 16}, {-22, 12}, {-20, 18}}) {
         this.c.set(w[0], -32, w[1], Blocks.SHROOMLIGHT);
      }
      this.door(-19, -33, 12, Direction.NORTH, Blocks.SPRUCE_DOOR);
      for (int y = -33; y <= -24; y++) {
         this.c.set(-23, y, 17, Blocks.BRICKS);
      }
      this.c.set(-23, -23, 17, Blocks.BRICK_WALL);
      for (int x = -27; x <= -15; x += 2) {
         this.c.put(x, -33, 9, Blocks.SPRUCE_FENCE);
      }
   }

   private void door(int x, int y, int z, Direction out, Block door) {
      BlockState low = door.defaultBlockState().setValue(DoorBlock.FACING, out.getOpposite());
      this.c.set(x, y, z, low);
      this.c.set(x, y + 1, z, low.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
   }

   private void shaft() {
      for (int y = -34; y <= -9; y++) {
         double r = 12.4 + 2.2 * Math.pow((-9 - y) / 25.0, 1.6);
         for (int x = -16; x <= 16; x++) {
            for (int z = -16; z <= 16; z++) {
               double d = Math.hypot(x, z);
               if (d <= r && d > r - 2.0) {
                  this.c.set(x, y, z, y >= -23 && y <= -20 ? hash(x, y, z) > 0.8 ? Blocks.NETHER_BRICKS : Blocks.RED_NETHER_BRICKS : y < -31 ? Blocks.STONE_BRICKS : white(x, y, z));
               }
            }
         }
      }
      for (int i = 0; i < 6; i++) {
         double a = Math.toRadians(i * 60 + 20);
         int y = -28 + i * 3;
         int x = (int)Math.round(Math.sin(a) * 12.6), z = (int)Math.round(Math.cos(a) * 12.6);
         for (int k = 0; k < 2; k++) {
            this.c.set(x, y + k, z, Blocks.SHROOMLIGHT);
         }
      }
   }

   // ---------------------------------------------------------------- the gallery

   private void gallery() {
      double[] steps = {14.5, 14.5, 17.5, 17.5, 20.5, 23.0, 25.4};
      for (int x = -27; x <= 27; x++) {
         for (int z = -27; z <= 27; z++) {
            double d = Math.hypot(x, z), a = Math.toDegrees(Math.atan2(x, z));
            for (int i = 0; i < steps.length; i++) {
               double inner = i == 0 ? 11.0 : steps[i - 1] - 1.5;
               if (d <= steps[i] && d > inner) {
                  boolean rib = Math.abs(((a % 15) + 22.5) % 15 - 7.5) * d * 0.0175 < 0.6;
                  this.c.set(x, -8 + i, z, i % 2 == 1 && d > steps[i] - 1.0 && i > 3 ? copper(x, i, z) : rib ? Blocks.POLISHED_DIORITE : white(x, -8 + i, z));
               }
            }
            if (d > 26.6 || d < 14.5) {
               continue;
            }
            this.c.set(x, -1, z, this.paving(x, z, d, a));
            if (rim(x, z, GateE1Light.RAIL)) {
               this.rail(x, 0, z, d, 26);
            }
         }
      }
   }

   private Block paving(int x, int z, double d, double a) {
      if (d > 25.4) {
         return copper(x, 0, z);
      }
      if (d > 24.3 || d < 17.8) {
         return Blocks.POLISHED_DEEPSLATE;
      }
      if (d > 23.3 || d < 18.8) {
         return hash(x, 1, z) > 0.7 ? Blocks.TUFF_BRICKS : Blocks.POLISHED_TUFF;
      }
      // a band of waves, laid in two stones
      double wave = 21.0 + 1.1 * Math.sin(Math.toRadians(a) * 16);
      if (Math.abs(d - wave) < 0.62) {
         return Blocks.CALCITE;
      }
      double h = hash(x, 2, z);
      return d > wave ? h > 0.8 ? Blocks.CRACKED_STONE_BRICKS : h > 0.4 ? Blocks.STONE_BRICKS : Blocks.POLISHED_ANDESITE : h > 0.75 ? Blocks.DEEPSLATE_BRICKS : h > 0.35 ? Blocks.TUFF_BRICKS : Blocks.POLISHED_TUFF;
   }

   /** One piece of a rail: every so often a post with a candle. */
   private void rail(int x, int y, int z, double d, int posts) {
      double turn = Math.toDegrees(Math.atan2(x, z)) / 360.0 * posts, off = Math.abs(turn - Math.round(turn)) * 360.0 / posts * 0.0175 * d;
      if (off < 0.5) {
         this.c.set(x, y, z, Blocks.POLISHED_BLACKSTONE_WALL);
         if (Math.floorMod(Math.round(turn), 2) == 0) {
            this.c.set(x, y + 1, z, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 3).setValue(CandleBlock.LIT, true));
         }
      } else {
         this.c.set(x, y, z, Blocks.DARK_OAK_FENCE);
      }
   }

   // ---------------------------------------------------------------- the deck and the lamp

   private void deck() {
      for (int x = -17; x <= 17; x++) {
         for (int z = -17; z <= 17; z++) {
            double d = Math.hypot(x, z), a = Math.toDegrees(Math.atan2(x, z));
            if (d > GateE1Light.DECK) {
               continue;
            }
            boolean rim = rim(x, z, GateE1Light.DECK);
            if (rim) {
               boolean pillar = Math.abs(((a % 30) + 45) % 30 - 15) * d * 0.0175 < 0.7;
               for (int y = 0; y < 3; y++) {
                  this.c.set(x, y, z, y == 0 ? Blocks.POLISHED_DEEPSLATE : pillar ? Blocks.RED_NETHER_BRICKS : white(x, y, z));
               }
               this.rail(x, 4, z, d, 16);
            }
            double e = Math.abs(((a % 45) + 67.5) % 45 - 22.5);
            boolean main = Math.abs(((a % 90) + 135) % 90 - 45) < 22.5;
            double tip = main ? 13.6 : 11.2;
            Block b = d > 15.0 ? copper(x, 3, z) : d > 13.8 ? Blocks.POLISHED_DEEPSLATE : e < (tip - d) * 1.9 && e < 15 ? e < 1.6 && d > 7 ? Blocks.DIORITE : Blocks.CALCITE
               : Math.abs(d - 9.6) < 0.62 ? Blocks.WAXED_EXPOSED_CUT_COPPER : hash(x, 4, z) > 0.75 ? Blocks.POLISHED_DEEPSLATE : hash(x, 6, z) > 0.8 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES;
            this.c.set(x, 3, z, b);
         }
      }
      // the keeper's store under the deck: a door that is locked
      this.door(0, 0, 17, Direction.SOUTH, Blocks.IRON_DOOR);
      for (int s = -1; s <= 1; s += 2) {
         this.c.set(s * 2, 0, 17, Blocks.POLISHED_BLACKSTONE_WALL);
         this.c.set(s * 2, 1, 17, Blocks.LANTERN);
      }
   }

   private void lamp() {
      for (int x = -7; x <= 7; x++) {
         for (int z = -7; z <= 7; z++) {
            double d = Math.hypot(x, z), a = Math.toDegrees(Math.atan2(x, z));
            boolean pillar = Math.abs(((a % 45) + 67.5) % 45 - 22.5) > 14;
            if (d <= 4.3) {
               for (int y = 4; y < 9; y++) {
                  this.c.set(x, y, z, y == 4 ? Blocks.POLISHED_DEEPSLATE : y == 8 ? Blocks.WAXED_WEATHERED_CUT_COPPER : pillar ? Blocks.RED_NETHER_BRICKS : white(x, y, z));
               }
            }
            if (d <= 6.5) {
               this.c.set(x, 9, z, d > 5.4 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : Blocks.WAXED_WEATHERED_CUT_COPPER);
               if (rim(x, z, 6.5)) {
                  this.c.set(x, 10, z, Blocks.IRON_BARS);
               }
               this.c.set(x, 20, z, copper(x, 20, z));
            }
            double[] dome = {6.5, 6.1, 5.4, 4.4, 3.2, 2.1, 1.0};
            for (int i = 0; i < dome.length; i++) {
               if (d <= dome[i] && (i + 1 == dome.length || d > dome[i + 1] - 1.2)) {
                  boolean seam = Math.abs(((a % 45) + 67.5) % 45 - 22.5) * d * 0.0175 < 0.5;
                  this.c.set(x, 21 + i, z, seam ? Blocks.WAXED_EXPOSED_CUT_COPPER : copper(x, 21 + i, z));
               }
            }
         }
      }
      // eight posts bear the dome
      for (int[] p : new int[][]{{2, 5}, {5, 2}, {5, -2}, {2, -5}, {-2, -5}, {-5, -2}, {-5, 2}, {-2, 5}}) {
         for (int y = 10; y < 20; y++) {
            this.c.set(p[0], y, p[1], y == 10 || y == 19 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : Blocks.WAXED_OXIDIZED_COPPER);
         }
      }
      this.c.set(0, 28, 0, Blocks.WAXED_EXPOSED_CUT_COPPER);
      this.c.set(0, 29, 0, Blocks.LIGHTNING_ROD);
      this.c.set(0, 30, 0, Blocks.LIGHTNING_ROD);
      for (BlockPos at : lights()) {
         this.c.set(at.getX(), at.getY(), at.getZ(), Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 13));
      }
      this.door(0, 4, -5, Direction.NORTH, Blocks.IRON_DOOR);
   }

   /** The unseen lights round the lens, which go out with it. */
   static List<BlockPos> lights() {
      return List.of(new BlockPos(0, 14, 4), new BlockPos(4, 14, 0), new BlockPos(0, 14, -4), new BlockPos(-4, 14, 0), new BlockPos(7, 11, 0), new BlockPos(-7, 11, 0), new BlockPos(0, 11, 7), new BlockPos(0, 11, -7));
   }

   /** Every candle of the rails, for the end: found in the plan of the place. */
   static boolean candle(BlockState state) {
      return state.is(Blocks.CANDLE);
   }

   // ---------------------------------------------------------------- the stairs

   /** The ways up: where they lead out (x, z) and half their width. */
   static int[][] ways(int arrangement) {
      return arrangement == 0 ? new int[][]{{0, -1, 2}} : new int[][]{{-1, 0, 1}, {1, 0, 1}};
   }

   /** Where the gratings stand until the gallery is quiet. */
   static List<BlockPos> bars(int arrangement) {
      List<BlockPos> all = new ArrayList<>();
      for (int[] w : ways(arrangement)) {
         for (int s = -w[2]; s <= w[2]; s++) {
            for (int y = 4; y < 7; y++) {
               all.add(new BlockPos(w[0] * 13 + w[1] * s, y, w[1] * 13 + w[0] * s));
            }
         }
      }
      return all;
   }

   private void stairs() {
      for (int[] w : ways(this.arr)) {
         BlockState stair = Blocks.POLISHED_DIORITE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.getNearest(-w[0], 0, -w[1]));
         for (int s = -w[2] - 1; s <= w[2] + 1; s++) {
            boolean side = Math.abs(s) > w[2];
            for (int r = 13; r <= 17; r++) {
               int x = w[0] * r + w[1] * s, z = w[1] * r + w[0] * s;
               if (side) {
                  for (int y = 0; y < 3 && r < 17; y++) {
                     this.c.set(x, y, z, white(x, y, z));
                  }
                  if (r < 17) {
                     this.c.set(x, 3, z, copper(x, 3, z));
                     this.c.set(x, 4, z, r == 13 ? Blocks.POLISHED_BLACKSTONE_WALL : Blocks.DARK_OAK_FENCE);
                     this.c.air(x, 5, z);
                     if (r == 13) {
                        this.c.set(x, 5, z, Blocks.POLISHED_BLACKSTONE_WALL);
                        this.c.set(x, 6, z, Blocks.LANTERN);
                     }
                  }
                  continue;
               }
               int step = 17 - r;
               for (int y = 0; y < 7; y++) {
                  if (r == 13) {
                     if (y < 3) {
                        this.c.set(x, y, z, Blocks.CALCITE);
                     }
                  } else if (y < step) {
                     this.c.set(x, y, z, Blocks.CALCITE);
                  } else if (y == step) {
                     this.c.set(x, y, z, stair);
                  } else {
                     this.c.air(x, y, z);
                  }
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- what stands about

   private void dressing() {
      for (double[] lamp : GateE1Light.lamps(this.arr)) {
         int x = (int)lamp[0], y = (int)lamp[1], z = (int)lamp[2];
         this.c.set(x, y, z, Blocks.POLISHED_BLACKSTONE_WALL);
         this.c.set(x, y + 1, z, Blocks.DARK_OAK_FENCE);
      }
      int side = this.arr == 0 ? -1 : 1;
      // the fog bell, in its frame of dark oak
      for (int s = -1; s <= 1; s += 2) {
         for (int y = 0; y < 4; y++) {
            this.c.set(side * 24, y, s * 2, Blocks.STRIPPED_DARK_OAK_LOG);
         }
         this.c.set(side * 23, 0, s * 2, Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, side < 0 ? Direction.WEST : Direction.EAST));
      }
      for (int z = -3; z <= 3; z++) {
         this.c.set(side * 24, 4, z, Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z));
         this.c.set(side * 24, 5, z, Blocks.WAXED_WEATHERED_CUT_COPPER_SLAB);
      }
      // the bell itself is carved: see "hall"
      // the signal mast
      int mx = side * 17, mz = -17;
      for (int y = 0; y < 12; y++) {
         this.c.set(mx, y, mz, y < 3 ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.SPRUCE_FENCE);
      }
      this.c.set(mx, 12, mz, Blocks.LANTERN);
      for (int s = -2; s <= 2; s++) {
         this.c.set(mx + s, 9, mz, Blocks.SPRUCE_FENCE);
      }
      for (int[] f : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
         this.c.set(mx + f[0], 0, mz + f[1], Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.getNearest(-f[0], 0, -f[1])));
      }
      // the landing: barrels, a chest of flags, a hoist
      BlockState up = Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP);
      for (int[] b : new int[][]{{6, 0, 23}, {7, 0, 23}, {7, 1, 23}, {7, 0, 22}, {-6, 0, 24}, {-8, 0, 23}}) {
         this.c.set(b[0], b[1], b[2], up);
      }
      this.c.set(-7, 0, 23, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.NORTH));
      this.c.set(-7, 0, 24, Blocks.SPRUCE_PLANKS);
      this.c.set(-7, 1, 24, Blocks.LANTERN);
      for (int y = 0; y < 6; y++) {
         this.c.set(9, y, 23, Blocks.STRIPPED_SPRUCE_LOG);
      }
      for (int i = 0; i < 4; i++) {
         this.c.set(9 + i, 6, 23 + i, Blocks.SPRUCE_FENCE);
         this.c.set(10 + i, 6, 23 + i, Blocks.SPRUCE_FENCE);
      }
      for (int y = 3; y < 6; y++) {
         this.c.set(12, y, 26, Blocks.CHAIN);
      }
      this.c.set(12, 2, 26, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
   }

   // ---------------------------------------------------------------- the ledge

   /** On which side the boat hangs: 1 east, -1 west. */
   static int ledgeSide(int arrangement) {
      return arrangement == 0 ? 1 : -1;
   }

   private void ledge() {
      int s = ledgeSide(this.arr);
      // the gap in the rail
      for (int z = 6; z <= 7; z++) {
         for (int x = 24; x <= 28; x++) {
            this.c.air(s * x, 0, z);
            this.c.air(s * x, 1, z);
            if (x > 25) {
               this.c.set(s * x, -1, z, Blocks.SPRUCE_PLANKS);
            }
         }
      }
      BlockState stair = Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH);
      for (int i = 0; i < 3; i++) {
         for (int x = 27; x <= 28; x++) {
            this.c.set(s * x, -2 - i, 5 - i, stair);
         }
         this.c.set(s * 29, -2 - i, 5 - i, Blocks.DARK_OAK_PLANKS);
         this.c.set(s * 29, -1 - i, 5 - i, Blocks.DARK_OAK_FENCE);
      }
      for (int z = 6; z <= 8; z++) {
         this.c.set(s * 29, -1, z, Blocks.DARK_OAK_PLANKS);
         this.c.set(s * 29, 0, z, Blocks.DARK_OAK_FENCE);
      }
      for (int x = 25; x <= 28; x++) {
         this.c.set(s * x, -1, 8, Blocks.DARK_OAK_PLANKS);
         this.c.set(s * x, 0, 8, Blocks.DARK_OAK_FENCE);
      }
      for (int x = 26; x <= 31; x++) {
         for (int z = -4; z <= 2; z++) {
            this.c.set(s * x, -5, z, x == 31 || z == -4 || z == 2 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS);
         }
      }
      for (int x = 27; x <= 31; x++) {
         this.c.set(s * x, -4, -4, Blocks.DARK_OAK_FENCE);
      }
      for (int x = 29; x <= 31; x++) {
         this.c.set(s * x, -4, 2, Blocks.DARK_OAK_FENCE);
      }
      for (int z = -3; z <= 1; z += 4) {
         for (int i = 0; i < 3; i++) {
            this.c.set(s * (28 - i * 2), -6 - i, z, Blocks.DARK_OAK_LOG);
            this.c.set(s * (27 - i * 2), -6 - i, z, Blocks.DARK_OAK_LOG);
         }
      }
      this.c.set(s * 27, -4, -3, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
      this.c.set(s * 28, -4, -3, Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
   }
}
