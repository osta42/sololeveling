package com.sololeveling;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;

/** The hollow, the wood round it and the wagon let down into a stage: every real block of the Puppet Cart. */
final class GateE5Place {
   /** Hunters' feet in the hollow. */
   static final int LOW = -2;
   /** The ring: its middle and how wide it is. */
   static final int RING_Z = -7;
   static final double RING = 11.0;
   /** The front of the wagon's body: the stage lies before it, down to {@code FRONT + 3}. */
   static final int FRONT = -21;
   /** What hangs over the ring, for each arrangement: 0 a sandbag, 1 a whale, 2 a lamp; where, and where its line is pegged. */
   static final double[][][] WEIGHTS = {{{-6, -3, -11.5, -1}, {6, -7, 12, -7}, {-4, -13, -10.5, -14}}, {{4, -13, 10.5, -14}, {-6, -5, -12, -5}, {6, -3, 11.5, -1}}};
   /** Benches of the first arrangement and washing lines of the second: middle x and z. */
   static final int[][] BENCHES = {{-7, 6}, {7, 6}, {-7, 10}, {7, 10}};
   static final int[] LINES = {9, 5};
   /** The trees of painted board: x, z, how tall, how turned. */
   static final double[][] BOARDS = {{-17, -13, 12, 14}, {-20, -4, 9.5, 24}, {17, -13, 13, -16}, {20, -4, 10, -26}};

   private GateE5Place() {
   }

   /** Whether hunters can get here: the rest is wood behind an unseen wall. */
   static boolean inside(double x, double z) {
      return Math.hypot(x / 27.0, (z + 2.0) / 30.0) < 1.0;
   }

   /** The middle of the way down. */
   static double way(int z, int arrangement) {
      if (arrangement == 0) {
         return 0.0;
      }
      return z >= 13 ? -9.0 * Math.clamp((20.0 - z) / 7.0, 0.0, 1.0) : -9.0 * Math.clamp((z - 1.0) / 6.0, 0.0, 1.0);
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

   /** Where feet stand on the grass. */
   static int feet(int x, int z) {
      double out = Math.hypot(x * 0.85, z + 7.0), rise = Math.max(0.0, out - 20.0) * 0.36, hill = z <= 11 ? 0.0 : Math.min(2.0, (z - 11) * 0.27);
      if (rise > 0.0 && z < 14) {
         rise += 1.3 * noise(x, z, 7, 5) * Math.min(1.0, rise);
      }
      if (Math.abs(x) < 9 && z < -26) {
         rise = 0.0;
      }
      return LOW + (int)Math.round(z > 11 ? Math.max(hill, Math.min(rise, 2.0 + Math.max(0.0, Math.abs(x) - 14) * 0.3)) : rise);
   }

   /** The way down goes half a block at a time: feet, in halves. */
   private static int halves(int z) {
      return z >= 19 ? 0 : z >= 17 ? -1 : z >= 15 ? -2 : z >= 13 ? -3 : -4;
   }

   static void build(FloorCanvas c, int arrangement) {
      ground(c, arrangement);
      wood(c);
      // no branch hangs where the lift comes down
      c.clear(-4, 2, 20, 4, 7, 28);
      cart(c);
      if (arrangement == 0) {
         benches(c);
      } else {
         washing(c);
      }
      lamps(c, arrangement);
      wall(c);
   }

   // ---------------------------------------------------------------- the meadow

   private static void ground(FloorCanvas c, int arrangement) {
      for (int x = -31; x <= 31; x++) {
         for (int z = -34; z <= 30; z++) {
            double from = Math.hypot(x, z - RING_Z), off = Math.abs(x - way(z, arrangement));
            boolean way = off <= 2.5 && z <= 21 && z > RING_Z + 6;
            if (way && z >= 11) {
               int h = halves(z), top = Math.floorDiv(h, 2);
               boolean half = Math.floorMod(h, 2) == 1;
               c.fill(x, top - 3, z, x, top - 1, z, Blocks.DIRT);
               if (half) {
                  c.set(x, top, z, slab(off > 2 ? Blocks.DARK_OAK_SLAB : Blocks.SPRUCE_SLAB, SlabType.BOTTOM));
               } else {
                  c.set(x, top - 1, z, off > 2 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS);
               }
               // nothing of the slope may overhang the boards
               continue;
            }
            int y = feet(x, z);
            if (z >= 11 && off <= 3.6 && z <= 21) {
               y = Math.min(y, Math.floorDiv(halves(z) + 1, 2));
            }
            c.fill(x, y - 4, z, x, y - 2, z, Blocks.DIRT);
            Block top;
            if (from < RING - 0.6 + 1.6 * noise(x, z, 3, 7) || way) {
               double h = Sculpt.hash(x, 3, z);
               top = h > 0.66 ? Blocks.COARSE_DIRT : h > 0.3 ? Blocks.PACKED_MUD : h > 0.16 ? Blocks.ROOTED_DIRT : Blocks.PODZOL;
            } else if (z < FRONT - 7 && Math.abs(x) < 7) {
               top = Sculpt.hash(x, 5, z) > 0.4 ? Blocks.PODZOL : Blocks.COARSE_DIRT;
            } else {
               top = noise(x, z, 5, 11) > 0.62 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK;
            }
            c.set(x, y - 1, z, top);
            if (top == Blocks.GRASS_BLOCK && inside(x, z) && from > 13 && !(z >= 18 && Math.abs(x) < 4)) {
               double h = Sculpt.hash(x, 17, z), kind = noise(x, z, 6, 23);
               if (h < 0.34) {
                  c.set(x, y, z, Blocks.SHORT_GRASS);
               } else if (h < 0.40) {
                  c.set(x, y, z, Blocks.FERN);
               } else if (h < 0.49) {
                  c.set(x, y, z, kind > 0.6 ? Blocks.OXEYE_DAISY : kind > 0.4 ? Blocks.CORNFLOWER : Blocks.ORANGE_TULIP);
               }
            }
         }
      }
      // chalk under everything that hangs
      for (double[] w : WEIGHTS[arrangement]) {
         for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
               double d = Math.hypot(x, z);
               if (d > 2.05 && d < 2.95 || d < 0.5) {
                  c.set((int)w[0] + x, LOW - 1, (int)w[1] + z, Blocks.CALCITE);
               }
            }
         }
      }
   }

   /** An unseen wall runs through the first trees, so that the wood is the end of the world. */
   private static void wall(FloorCanvas c) {
      for (int x = -30; x <= 30; x++) {
         for (int z = -33; z <= 29; z++) {
            if (inside(x, z) || !(inside(x + 1, z) || inside(x - 1, z) || inside(x, z + 1) || inside(x, z - 1))) {
               continue;
            }
            int y = feet(x, z);
            for (int k = 0; k < 14; k++) {
               if (c.empty(x, y + k, z)) {
                  c.set(x, y + k, z, Sculpt.WALL);
               }
            }
         }
      }
   }

   private static void wood(FloorCanvas c) {
      for (int gx = -31; gx <= 31; gx += 4) {
         for (int gz = -34; gz <= 30; gz += 4) {
            int x = gx + (int)(3.4 * Sculpt.hash(gx, 1, gz)), z = gz + (int)(3.4 * Sculpt.hash(gx, 2, gz));
            double r = Math.hypot(x / 27.0, (z + 2.0) / 30.0);
            if (Math.abs(x) > 30 || z < -33 || z > 29 || r < 0.94 && !(r > 0.84 && Math.abs(x) > 17 && z < 14 && Sculpt.hash(gx, 7, gz) > 0.6)) {
               continue;
            }
            spruce(c, x, feet(x, z), z, 11 + (int)(8 * Sculpt.hash(gx, 3, gz)), Sculpt.hash(gx, 4, gz) > 0.75);
         }
      }
   }

   private static void spruce(FloorCanvas c, int x, int y, int z, int high, boolean dark) {
      BlockState leaf = (dark ? Blocks.DARK_OAK_LEAVES : Blocks.SPRUCE_LEAVES).defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
      for (int k = 4; k <= high; k++) {
         double r = (high - k) * 0.27 + ((k & 1) == 0 ? 0.9 : 0.1) + 0.3;
         for (int a = -5; a <= 5; a++) {
            for (int b = -5; b <= 5; b++) {
               if (Math.abs(x + a) <= 31 && z + b >= -34 && z + b <= 30 && a * a + b * b <= r * r + 0.3 && Sculpt.hash(x + a, y + k, z + b) > 0.1 && c.empty(x + a, y + k, z + b)) {
                  c.set(x + a, y + k, z + b, leaf);
               }
            }
         }
      }
      for (int k = 0; k < high - 1; k++) {
         c.set(x, y + k, z, dark ? Blocks.DARK_OAK_LOG : Blocks.SPRUCE_LOG);
      }
   }

   // ---------------------------------------------------------------- the wagon

   private static void cart(FloorCanvas c) {
      int f = FRONT, back = FRONT - 7;
      c.clear(-13, LOW, back - 2, 13, 20, f + 5);
      for (int x = -9; x <= 9; x++) {
         for (int z = back; z <= f; z++) {
            c.set(x, -2, z, Blocks.DARK_OAK_PLANKS);
            c.set(x, -1, z, z == back || Math.abs(x) == 9 ? Blocks.STRIPPED_BIRCH_LOG : Blocks.OAK_PLANKS);
         }
         for (int z = f + 1; z <= f + 3; z++) {
            c.set(x, -1, z, Math.floorMod(x, 3) == 0 ? Blocks.OAK_PLANKS : Blocks.SPRUCE_PLANKS);
            c.set(x, -2, z, z < f + 3 ? Blocks.DARK_OAK_PLANKS : Math.floorMod(x, 3) == 0 ? Blocks.STRIPPED_BIRCH_LOG : Blocks.WARPED_PLANKS);
         }
         // the back wall, and a rail along it
         for (int y = 0; y <= 9; y++) {
            c.set(x, y, back, y == 4 ? Blocks.STRIPPED_BIRCH_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X)
               : Math.floorMod(x, 3) == 0 ? Blocks.STRIPPED_WARPED_STEM.defaultBlockState() : Blocks.WARPED_PLANKS.defaultBlockState());
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         for (int z = back; z <= f; z++) {
            for (int y = 0; y <= 9; y++) {
               boolean post = z == back || z == f;
               c.set(side * 9, y, z, post ? Blocks.STRIPPED_BIRCH_LOG.defaultBlockState() : y == 4 ? Blocks.STRIPPED_BIRCH_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z)
                  : (z & 1) == 0 ? Blocks.WARPED_PLANKS.defaultBlockState() : Blocks.STRIPPED_WARPED_STEM.defaultBlockState());
            }
            // a window with a light in it
            if (z == back + 3 || z == back + 4) {
               c.set(side * 9, 6, z, Blocks.YELLOW_STAINED_GLASS_PANE);
               c.set(side * 9, 7, z, Blocks.YELLOW_STAINED_GLASS_PANE);
               c.set(side * 10, 5, z, Blocks.SPRUCE_TRAPDOOR);
            }
         }
         // steps up to the stage
         for (int w = 6; w <= 8; w++) {
            c.set(side * w, -2, f + 4, Blocks.SPRUCE_PLANKS);
            c.set(side * w, -1, f + 4, step(Direction.NORTH));
            c.set(side * w, -2, f + 5, step(Direction.NORTH));
         }
         // what stands beside the wagon: unseen walls in the great wheels
         for (int w = 10; w <= 12; w++) {
            for (int y = -2; y <= 1; y++) {
               c.set(side * w, y, f - 1, Sculpt.WALL);
            }
         }
         // the painted wings
         for (int k = 0; k <= 5; k++) {
            int x = side * (10 + (int)Math.round(k * 0.83)), z = f + 1 + (int)Math.round(k * 0.56);
            for (int y = -2; y <= 5 - k; y++) {
               c.put(x, y, z, Blocks.BARRIER);
            }
         }
      }
      // the round roof, in stripes
      for (int x = -11; x <= 11; x++) {
         double high = 5.4 * Math.sqrt(Math.max(0.0, 1.0 - Math.pow(x / 11.7, 2)));
         int top = (int)Math.floor(high);
         boolean half = high - top >= 0.5, teal = Math.floorDiv(x + 12, 2) % 2 == 0;
         int thick = Math.abs(x) > 8 ? 2 : 1;
         for (int z = back - 1; z <= f + 1; z++) {
            for (int y = Math.max(-1, top - thick); y <= top; y++) {
               c.set(x, 9 + y, z, teal ? Blocks.WARPED_PLANKS : Blocks.BIRCH_PLANKS);
            }
            if (half) {
               c.set(x, 10 + top, z, slab(teal ? Blocks.WARPED_SLAB : Blocks.BIRCH_SLAB, SlabType.BOTTOM));
            }
         }
         // the gable at the back
         for (int y = 9; y < 9 + top - thick + 1; y++) {
            if (Math.abs(x) <= 9 && y > 9) {
               c.set(x, y, back, Blocks.WARPED_PLANKS);
            }
         }
      }
      // light behind the pelmet, over the stage and under the roof
      for (int x = -6; x <= 6; x += 3) {
         c.set(x, 9, f - 2, Sculpt.UNSEEN);
         c.set(x, 2, f - 3, Sculpt.UNSEEN);
      }
      for (int x = -8; x <= 8; x += 4) {
         c.set(x, 0, f + 4, Sculpt.UNSEEN);
      }
      for (int side = -1; side <= 1; side += 2) {
         c.set(side * 7, 8, f - 4, lantern(true));
         c.set(side * 7, 9, f - 4, Blocks.OAK_FENCE);
      }
      // the stove's chimney
      for (int y = 13; y <= 16; y++) {
         c.set(-6, y, back + 3, Blocks.BRICK_WALL);
      }
      c.set(-6, 17, back + 3, Blocks.BRICKS);
      c.set(-6, 18, back + 3, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true));
      // behind it: a door, a step, somebody's things
      BlockState door = Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH);
      c.set(3, 0, back, door);
      c.set(3, 1, back, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
      for (int x = 2; x <= 4; x++) {
         c.set(x, -2, back - 1, Blocks.SPRUCE_PLANKS);
         c.set(x, -2, back - 2, slab(Blocks.SPRUCE_SLAB, SlabType.BOTTOM));
      }
      c.set(5, -2, back - 1, Blocks.BARREL);
      c.set(5, -1, back - 1, lantern(false));
      c.set(6, -2, back - 1, Blocks.HAY_BLOCK);
      c.set(-3, -2, back - 1, Blocks.BARREL);
      c.set(-4, -2, back - 1, Blocks.COMPOSTER);
      c.set(-5, -2, back - 1, Blocks.BARREL);
      c.set(-5, -1, back - 1, Blocks.FLOWER_POT);
      // luggage before the wheels
      c.set(-13, -2, f + 2, Blocks.HAY_BLOCK);
      c.set(-14, -2, f + 2, Blocks.BARREL);
      c.set(13, -2, f + 2, Blocks.BARREL);
      c.set(14, -2, f + 1, Blocks.HAY_BLOCK);
      c.set(14, -1, f + 1, candles(3));
   }

   // ---------------------------------------------------------------- before the ring

   private static void benches(FloorCanvas c) {
      for (int[] b : BENCHES) {
         for (int x = -3; x <= 3; x++) {
            c.set(b[0] + x, LOW, b[1], slab(Math.abs(x) == 3 ? Blocks.DARK_OAK_SLAB : Blocks.SPRUCE_SLAB, SlabType.BOTTOM));
         }
      }
      // supper for nobody
      for (int x = 14; x <= 17; x++) {
         c.set(x, LOW, 8, slab(Blocks.SPRUCE_SLAB, SlabType.TOP));
         c.air(x, LOW + 1, 8);
         for (int z = 6; z <= 10; z += 2) {
            if (z != 8) {
               c.air(x, LOW, z);
            }
         }
      }
      c.set(14, LOW, 6, step(Direction.NORTH));
      c.set(16, LOW, 6, step(Direction.NORTH));
      c.set(15, LOW, 10, step(Direction.SOUTH));
      c.set(17, LOW, 10, step(Direction.SOUTH));
      c.set(15, LOW + 1, 8, Blocks.CAKE);
      c.set(16, LOW + 1, 8, candles(3));
      c.set(17, LOW + 1, 8, Blocks.FLOWER_POT);
   }

   private static void washing(FloorCanvas c) {
      for (int z : LINES) {
         for (int x = -2; x <= 10; x += 12) {
            for (int y = 0; y < 6; y++) {
               c.set(x, LOW + y, z, Blocks.SPRUCE_FENCE);
            }
            c.set(x, LOW + 6, z, lantern(false));
         }
      }
      // a small wagon full of properties
      for (int x = 14; x <= 18; x++) {
         for (int z = 6; z <= 8; z++) {
            c.set(x, LOW, z, Blocks.DARK_OAK_PLANKS);
            for (int y = 1; y <= 3; y++) {
               if (x == 18 || z == 8 || y == 1 && z == 6) {
                  c.set(x, LOW + y, z, (x & 1) == 0 ? Blocks.WARPED_PLANKS : Blocks.STRIPPED_WARPED_STEM);
               }
            }
            c.set(x, LOW + 4, z, z == 7 ? Blocks.BIRCH_PLANKS.defaultBlockState() : slab(Blocks.BIRCH_SLAB, SlabType.BOTTOM));
            if (z == 7) {
               c.set(x, LOW + 5, z, slab(Blocks.WARPED_SLAB, SlabType.BOTTOM));
            }
         }
      }
      c.set(15, LOW + 1, 7, Blocks.BARREL);
      c.set(17, LOW + 1, 7, Blocks.RED_WOOL);
      c.set(17, LOW + 2, 7, Blocks.YELLOW_WOOL);
      c.set(16, LOW + 3, 7, lantern(true));
      c.set(13, LOW, 5, Blocks.HAY_BLOCK);
      c.set(13, LOW, 9, Blocks.BARREL);
   }

   /** Lanterns on posts round the ring and along the way. */
   private static void lamps(FloorCanvas c, int arrangement) {
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * (i + 0.5) / 10;
         int x = (int)Math.round(Math.cos(a) * 13.4), z = RING_Z + (int)Math.round(Math.sin(a) * 13.4);
         if (z > -17) {
            post(c, x, z, arrangement);
         }
      }
      for (int z = 12; z <= 20; z += 4) {
         int x = (int)Math.round(way(z, arrangement));
         post(c, x - 4, z, arrangement);
         post(c, x + 4, z, arrangement);
      }
   }

   private static void post(FloorCanvas c, int x, int z, int arrangement) {
      if (Math.abs(x - way(z, arrangement)) < 3.2 && z > 0) {
         return;
      }
      int y = LOW;
      for (int k = 2; k >= LOW; k--) {
         if (!c.empty(x, k - 1, z) && c.exact(x, k - 1, z) != null && c.exact(x, k - 1, z).isSolidRender(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO)) {
            y = k;
            break;
         }
      }
      c.set(x, y, z, Blocks.SPRUCE_FENCE);
      c.set(x, y + 1, z, Blocks.SPRUCE_FENCE);
      c.set(x, y + 2, z, lantern(false));
   }

   private static BlockState slab(Block block, SlabType type) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, type);
   }

   private static BlockState step(Direction up) {
      return Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, up);
   }

   private static BlockState lantern(boolean hanging) {
      return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, hanging);
   }

   private static BlockState candles(int n) {
      return Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, n).setValue(CandleBlock.LIT, true);
   }
}
