package com.sololeveling;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;

/** The Glass Dunes, block by block (docs/gates/d4-glass-dunes.md, section 3): two pans of glass with a hollow under them, and the dunes the storm froze round them. */
final class GateD4Place {
   static final int SIDE = 62, LOW = -5, HIGH = 54, NORTH = -76, SOUTH = 56;
   /** Under which wave the kit sleeps, for arrangement 0. */
   static final double[] KIT = {17.5, 27};

   private GateD4Place() {
   }

   private static double hash(int x, int y, int z) {
      return Sculpt.hash(x, y, z);
   }

   /** The highest block here, off the glass. */
   static int top(int arrangement, int x, int z) {
      return (int)Math.floor(GateD4Pan.dune(arrangement, x, z)) - 1;
   }

   static void build(FloorCanvas c, int arr) {
      for (int x = -SIDE; x <= SIDE; x++) {
         for (int z = NORTH; z <= SOUTH; z++) {
            double out = GateD4Pan.out(arr, x, z);
            if (out < -1.0) {
               pan(c, arr, x, z);
            } else if (out <= 0) {
               c.set(x, -1, z, hash(x, 1, z) > 0.55 ? FloorBlocks.STILL_SAND.get() : hash(x, 2, z) > 0.4 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : Blocks.PRISMARINE);
               c.set(x, -2, z, FloorBlocks.STILL_SAND.get());
            } else {
               dune(c, arr, x, z, out);
            }
         }
      }
      kit(c, arr);
      lights(c, arr);
   }

   /** A plate of clear glass, a hollow a block high, and what the storm melted under it. */
   private static void pan(FloorCanvas c, int arr, int x, int z) {
      double n = Sculpt.blob(x + 400, z + 400, 14), h = hash(x, 5, z);
      if (GateD4Pan.pane(arr, x, z) >= 0) {
         c.set(x, -1, z, FloorBlocks.BLACK_ICE.get());
         c.set(x, -2, z, h > 0.3 ? Blocks.DARK_PRISMARINE : Blocks.BLACK_CONCRETE);
         return;
      }
      c.set(x, -1, z, GateD4.glass.get());
      // dark under it, so that the glass shines and what is alive down there shows; and the roads the lightning took, still bright
      double road = Math.abs(Sculpt.blob(x + 900, z + 700, 31) - 0.5);
      Block low = road < 0.014 ? Blocks.VERDANT_FROGLIGHT : n > 0.72 ? FloorBlocks.STILL_SAND.get() : n > 0.6 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : h > 0.86 ? Blocks.WAXED_OXIDIZED_COPPER : Blocks.DARK_PRISMARINE;
      c.set(x, -3, z, low);
   }

   private static void dune(FloorCanvas c, int arr, int x, int z, double out) {
      double high = GateD4Pan.dune(arr, x, z);
      int top = top(arr, x, z), low = top;
      for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
         low = Math.min(low, GateD4Pan.out(arr, x + d[0], z + d[1]) <= 0 ? -1 : top(arr, x + d[0], z + d[1]));
      }
      double crust = Sculpt.blob(x + 300, z + 300, 21), h = hash(x, 3, z);
      boolean glass = crust > 0.52;
      for (int y = Math.max(LOW, low); y <= top; y++) {
         c.set(x, y, z, glass && y >= top - 1 ? h > 0.7 ? Blocks.PRISMARINE : h > 0.6 ? Blocks.PRISMARINE_BRICKS : Blocks.WAXED_OXIDIZED_COPPER : hash(x, y, z) > 0.94 ? Blocks.SANDSTONE : FloorBlocks.STILL_SAND.get());
      }
      if (!glass && high - Math.floor(high) > 0.5) {
         c.set(x, top + 1, z, FloorBlocks.STILL_SAND_SLAB.get());
      }
      // nobody walks away over the dunes
      if (out > 5.0 && out < 6.6) {
         for (int y = top + 1; y <= 28; y++) {
            c.put(x, y, z, Blocks.BARRIER);
         }
      }
   }

   /** A hollow at the foot of a dune, roofed with glass, where something small sleeps. */
   private static void kit(FloorCanvas c, int arr) {
      int s = GateD4Pan.side(arr), kx = (int)Math.round(s * KIT[0]), kz = (int)KIT[1];
      for (int dx = -2; dx <= 3; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            int x = kx + s * dx, z = kz + dz;
            boolean in = Math.abs(dz) < 2 && dx < 2;
            c.set(x, -1, z, in ? hash(x, 8, z) > 0.4 ? FloorBlocks.STILL_SAND.get() : Blocks.WAXED_OXIDIZED_COPPER : FloorBlocks.STILL_SAND.get());
            for (int y = 0; y <= 2; y++) {
               if (in) {
                  c.air(x, y, z);
               } else if (GateD4Pan.out(arr, x, z) > 0) {
                  c.set(x, y, z, y == 2 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : FloorBlocks.STILL_SAND.get());
               }
            }
            if (GateD4Pan.out(arr, x, z) > 0) {
               c.set(x, 3, z, in ? GateD4.glass.get() : Blocks.WAXED_OXIDIZED_COPPER);
            }
         }
      }
      c.set(kx + s, 1, kz + 1, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 11));
   }

   private static void lights(FloorCanvas c, int arr) {
      for (int[] at : new int[][]{{0, -12}, {-14, -12}, {14, -12}, {0, -28}, {0, 4}, {0, 26}}) {
         if (c.empty(at[0], 6, at[1])) {
            c.set(at[0], 6, at[1], Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 10));
         }
      }
   }
}
