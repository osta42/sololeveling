package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/** What the city of gate s7 is laid of ({@link GateS7Ground} has its shape), and the blocks that come and go in it. */
final class GateS7Place {
   /** One block of a part that comes or goes. */
   record Cell(int x, int y, int z, BlockState state) {
   }

   private static final Map<Character, BlockState[]> OF = new HashMap<>();

   static {
      of('c', Blocks.TUFF_BRICKS, Blocks.POLISHED_TUFF, Blocks.TUFF_BRICKS, Blocks.COBBLED_DEEPSLATE, Blocks.STONE_BRICKS, Blocks.TUFF_BRICKS);
      of('h', Blocks.TUFF_BRICK_SLAB);
      of('C', Blocks.POLISHED_ANDESITE);
      of('f', Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.COBBLESTONE);
      of('P', Blocks.POLISHED_TUFF, Blocks.POLISHED_TUFF, Blocks.TUFF_BRICKS);
      of('Q', Blocks.POLISHED_DIORITE, Blocks.SMOOTH_STONE);
      of('p', Blocks.CALCITE);
      of('q', Blocks.SMOOTH_SANDSTONE);
      of('r', Blocks.WHITE_TERRACOTTA);
      of('t', Blocks.DARK_OAK_LOG);
      OF.put('b', new BlockState[]{Blocks.DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X)});
      OF.put('B', new BlockState[]{Blocks.DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z)});
      of('w', Blocks.GRAY_STAINED_GLASS);
      of('z', Blocks.BLACK_CONCRETE);
      of('W', Blocks.ORANGE_STAINED_GLASS, Blocks.ORANGE_STAINED_GLASS, Blocks.YELLOW_STAINED_GLASS);
      of('S', Blocks.SHROOMLIGHT);
      of('R', Blocks.DEEPSLATE_TILES, Blocks.DEEPSLATE_TILES, Blocks.CRACKED_DEEPSLATE_TILES);
      of('e', Blocks.DEEPSLATE_TILE_SLAB);
      of('k', Blocks.BLACKSTONE, Blocks.COAL_BLOCK, Blocks.SMOOTH_BASALT, Blocks.BLACKSTONE);
      of('K', Blocks.BASALT);
      of('m', Blocks.MAGMA_BLOCK);
      of('T', Blocks.POLISHED_ANDESITE, Blocks.STONE_BRICKS);
      of('a', Blocks.CALCITE, Blocks.POLISHED_DIORITE, Blocks.QUARTZ_BRICKS, Blocks.CALCITE);
      of('o', Blocks.ORANGE_STAINED_GLASS);
      of('y', Blocks.YELLOW_STAINED_GLASS);
      of('v', Blocks.LIGHT_BLUE_STAINED_GLASS);
      of('x', Blocks.SPRUCE_PLANKS);
      of('n', Blocks.STRIPPED_SPRUCE_WOOD);
      of('i', Blocks.SPRUCE_FENCE);
      of('1', Blocks.RED_WOOL);
      of('2', Blocks.BLUE_WOOL);
      of('3', Blocks.YELLOW_WOOL);
      of('4', Blocks.WHITE_WOOL);
   }

   private GateS7Place() {
   }

   private static void of(char c, Block... blocks) {
      BlockState[] all = new BlockState[blocks.length];
      for (int i = 0; i < blocks.length; i++) {
         all[i] = blocks[i].defaultBlockState();
      }
      OF.put(c, all);
   }

   private static BlockState state(char c, int x, int y, int z) {
      BlockState[] all = OF.get(c);
      return all[(int)(all.length * GateS7Ground.hash(x, y, z + 900))];
   }

   static void build(FloorCanvas canvas, int arrangement) {
      GateS7Ground.city(arrangement, (x, y, z, c) -> canvas.set(x, y, z, state(c, x, y, z)));
      // the light of all that fire, high over the heads
      BlockState light = Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 14);
      for (int z = 100; z >= -60; z -= 7) {
         for (int x = -48; x <= 48; x += 8) {
            int at = x + (z & 3), y = (int)GateS7Ground.level(z) + 6;
            if (GateS7Ground.open(at, z) && canvas.empty(at, y, z)) {
               canvas.set(at, y, z, light);
            }
         }
      }
      for (GateS7Ground.Flame f : GateS7Ground.flames(GateS7Shapes.FLAMES)) {
         int x = (int)f.x(), y = (int)f.y() + 3, z = (int)f.z();
         if (canvas.empty(x, y, z)) {
            canvas.set(x, y, z, light);
         }
      }
      for (int up = 14; up < 60; up += 9) {
         for (int k = -1; k <= 1; k += 2) {
            canvas.set(k * 12, GateS7Ground.HIGH + up, GateS7Ground.TZ + 11, light);
         }
      }
   }

   // ---------------------------------------------------------------- walls of fire across the way

   /** Where each of the four stands: middle x and z, how far to each side, and whether it runs along x. */
   static double[] wall(int wall, int arrangement) {
      int side = GateS7Ground.side(arrangement);
      return switch (wall) {
         case 0 -> new double[]{0, 61, 9, 1};
         case 1 -> new double[]{side * 12, 38.5, 4, 0};
         case 2 -> new double[]{side * 12, 18.5, 4, 0};
         default -> new double[]{0, -10, 9, 1};
      };
   }

   static List<Cell> glass(int wall, int arrangement) {
      List<Cell> all = new ArrayList<>();
      double[] w = wall(wall, arrangement);
      for (int i = (int)-w[2] - 1; i <= w[2] + 1; i++) {
         for (int deep = 0; deep < 2; deep++) {
            int x = (int)Math.floor(w[0]) + (w[3] == 1 ? i : deep), z = (int)Math.floor(w[1]) + (w[3] == 1 ? deep : i);
            if (!GateS7Ground.open(x, z)) {
               continue;
            }
            int foot = (int)Math.floor(GateS7Ground.level(z)), high = 4 + (int)(3 * GateS7Ground.hash(i, wall, 52 + deep));
            for (int y = 0; y < high; y++) {
               all.add(new Cell(x, foot + y, z, (y + i & 3) == 0 ? Blocks.YELLOW_STAINED_GLASS.defaultBlockState() : y > high - 2 ? Blocks.RED_STAINED_GLASS.defaultBlockState() : Blocks.ORANGE_STAINED_GLASS.defaultBlockState()));
            }
         }
      }
      return all;
   }

   /** What stands there when the wall is gone: nothing, or the half step it stood on. */
   static BlockState bare(int x, int y, int z) {
      double level = GateS7Ground.level(z);
      return GateS7Ground.open(x, z) && level > y && level < y + 1 ? Blocks.TUFF_BRICK_SLAB.defaultBlockState() : Blocks.AIR.defaultBlockState();
   }

   // ---------------------------------------------------------------- fire on the square, and what falls on it

   static List<Cell> still(int second) {
      List<Cell> all = new ArrayList<>();
      for (double[] f : GateS7Ground.STILLS[second]) {
         for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
               int far = Math.abs(x) + Math.abs(z), high = far == 0 ? (int)(f[2] * 0.7) : far == 1 ? 2 : 1;
               for (int y = 0; y < high; y++) {
                  all.add(new Cell((int)f[0] + x, GateS7Ground.HIGH + y, (int)f[1] + z, far == 0 ? Blocks.YELLOW_STAINED_GLASS.defaultBlockState() : Blocks.ORANGE_STAINED_GLASS.defaultBlockState()));
               }
            }
         }
      }
      return all;
   }

   static List<Cell> fallen() {
      List<Cell> all = new ArrayList<>();
      for (int x = -14; x <= 14; x++) {
         for (int z = -62; z <= -49; z++) {
            for (int y = 0; y < GateS7Ground.fallen(x, z); y++) {
               double k = GateS7Ground.hash(x, y, z);
               all.add(new Cell(x, GateS7Ground.HIGH + y, z, state(k < 0.16 ? 'T' : k < 0.24 ? 'R' : k < 0.3 ? 'k' : 'a', x, y, z)));
            }
         }
      }
      return all;
   }

   // ---------------------------------------------------------------- ash

   private static final Block[] ASH = {Blocks.LIGHT_GRAY_CONCRETE, Blocks.DEAD_BRAIN_CORAL_BLOCK, Blocks.DEAD_FIRE_CORAL_BLOCK, Blocks.ANDESITE, Blocks.DEAD_BRAIN_CORAL_BLOCK, Blocks.DEAD_HORN_CORAL_BLOCK};

   static BlockState ash(int x, int z) {
      // patches, not a sprinkle
      double k = 0.5 + 0.25 * Math.sin(x * 0.31 + Math.sin(z * 0.2) * 1.7) + 0.25 * Math.sin(z * 0.27 - x * 0.09);
      return ASH[(int)Math.clamp(k * ASH.length * 0.8 + GateS7Ground.hash(x, 3, z) * 1.6, 0, ASH.length - 1)].defaultBlockState();
   }

   /** The highest full block of the ash field there. Where hunters could walk it is as high as before. */
   static int field(int x, int z) {
      int foot = (int)Math.floor(GateS7Ground.level(z)) - 1;
      if (GateS7Ground.open(x, z)) {
         return foot;
      }
      int in = Math.min(GateS7Ground.far(x, z), 6);
      return foot + (int)Math.round(in * 0.35 * (0.6 + 0.5 * Math.sin(x * 0.21) + 0.5 * Math.sin(z * 0.17 + x * 0.05)));
   }
}
