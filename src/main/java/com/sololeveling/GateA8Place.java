package com.sololeveling;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;

/** What the temple of gate a8 is laid of ({@link GateA8Ground} has its shape), and its paving in the sun and in the shade. */
final class GateA8Place {
   private static final Map<Character, BlockState[]> OF = new HashMap<>();
   /** Paving and its lines: in the sun, in the shade. */
   static final BlockState LIT = Blocks.SMOOTH_SANDSTONE.defaultBlockState(), DIM = Blocks.LIGHT_BLUE_TERRACOTTA.defaultBlockState(), LITLINE = Blocks.YELLOW_TERRACOTTA.defaultBlockState(),
      DIMLINE = Blocks.BLUE_TERRACOTTA.defaultBlockState();

   static {
      of('f', Blocks.SMOOTH_SANDSTONE);
      of('F', Blocks.YELLOW_TERRACOTTA);
      of('b', Blocks.SANDSTONE);
      OF.put('s', new BlockState[]{FloorBlocks.STILL_SAND.get().defaultBlockState()});
      of('w', Blocks.SANDSTONE, Blocks.SMOOTH_SANDSTONE, Blocks.CUT_SANDSTONE, Blocks.CUT_SANDSTONE, Blocks.SANDSTONE);
      of('c', Blocks.CUT_SANDSTONE);
      of('C', Blocks.CUT_RED_SANDSTONE, Blocks.CUT_RED_SANDSTONE, Blocks.SMOOTH_RED_SANDSTONE);
      of('B', Blocks.POLISHED_GRANITE);
      of('T', Blocks.DARK_PRISMARINE, Blocks.WARPED_WART_BLOCK, Blocks.OXIDIZED_CUT_COPPER);
      of('t', Blocks.LAPIS_BLOCK);
      of('n', Blocks.CHISELED_SANDSTONE);
      of('G', Blocks.WAXED_CUT_COPPER);
      of('P', Blocks.SMOOTH_SANDSTONE);
      of('r', Blocks.CUT_SANDSTONE);
      of('a', Blocks.TERRACOTTA, Blocks.TERRACOTTA, Blocks.POLISHED_GRANITE);
      of('A', Blocks.POLISHED_GRANITE, Blocks.GRANITE);
   }

   private GateA8Place() {
   }

   private static void of(char c, Block... blocks) {
      BlockState[] all = new BlockState[blocks.length];
      for (int i = 0; i < blocks.length; i++) {
         all[i] = blocks[i].defaultBlockState();
      }
      OF.put(c, all);
   }

   static BlockState state(char c, int x, int y, int z) {
      BlockState[] all = OF.get(c);
      return all[(int)(all.length * GateA8Ground.hash(x, y, z + 900))];
   }

   static void build(FloorCanvas canvas, int arrangement) {
      GateA8Ground.temple(arrangement, (x, y, z, c) -> canvas.set(x, y, z, state(c, x, y, z)));
      // light over the heads: bright under the open sky, less in the hall
      for (int z = 68; z >= GateA8Ground.HZ - 24; z -= 6) {
         for (int x = -44; x <= 44; x += 6) {
            if (GateA8Ground.paved(x, z, arrangement)) {
               boolean hall = GateA8Ground.roofed(x, z, arrangement);
               light(canvas, x, hall ? 5 : 6, z, hall ? 11 : 15);
            }
         }
      }
      // and over the dunes, which would lie there grey
      for (int z = GateA8Ground.Z0 + 3; z <= GateA8Ground.Z1; z += 7) {
         for (int x = -56; x <= 56; x += 7) {
            if (!GateA8Ground.paved(x, z, arrangement) && !canvas.empty(x, GateA8Ground.dune(x, z), z)) {
               light(canvas, x, GateA8Ground.dune(x, z) + 4, z, 15);
            }
         }
      }
      for (int k = 0; k < 8; k++) {
         double a = Math.toRadians(k * 45);
         for (int up = 6; up <= 34; up += 9) {
            light(canvas, (int)Math.round(Math.sin(a) * 31), up, (int)Math.round(GateA8Ground.HZ - Math.cos(a) * 31), 15);
         }
      }
      for (int k = -1; k <= 1; k += 2) {
         for (int up = 5; up < 26; up += 7) {
            light(canvas, k * 14, up, 64, 13);
            light(canvas, k * 22, up, 64, 13);
            light(canvas, k * 12, up, 50, 13);
         }
         light(canvas, k * 14, 4, 67, 14);
      }
   }

   private static void light(FloorCanvas canvas, int x, int y, int z, int level) {
      if (canvas.empty(x, y, z)) {
         canvas.set(x, y, z, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level));
      }
   }

   /** The paving there as it looks in this light, or null if what lies there now is no paving. */
   static BlockState paving(BlockState now, boolean dim) {
      if (now == LIT || now == DIM) {
         return dim ? DIM : LIT;
      }
      return now == LITLINE || now == DIMLINE ? dim ? DIMLINE : LITLINE : null;
   }
}
