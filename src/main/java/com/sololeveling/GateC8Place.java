package com.sololeveling;

import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * The Night Train in blocks. It stands still: the night goes past it ({@link GateC8Shapes}). From the south: the van on whose
 * roof hunters arrive, two carriages, the saloon, the tender, the engine. (docs/gates/c8-night-train.md)
 */
final class GateC8Place {
   /** Feet on the roofs. */
   static final int ROOF = 9;
   /** First and last block of each vehicle, from the north: saloon, second carriage, first carriage, van. */
   static final int SALOON0 = -14, SALOON1 = 21, SECOND0 = 24, SECOND1 = 49, FIRST0 = 52, FIRST1 = 77, VAN0 = 80, VAN1 = 106;
   static final int DECK = 89, LAMPZ = 11;
   /** The cords: x, z. The first hangs in the second carriage, the others in the saloon. */
   static final int[][] CORDS = {{-6, 31}, {-6, 13}, {6, -5}};
   /** Where the armchairs of the saloon begin, on both sides. */
   private static final int[] BAYS = {-11, -2, 7, 16};

   private static final BlockState TEAL = Blocks.WARPED_PLANKS.defaultBlockState(), COPPER = Blocks.WAXED_CUT_COPPER.defaultBlockState(), DARK = Blocks.DARK_OAK_PLANKS.defaultBlockState(), POST = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState(),
      ROOFING = Blocks.DEEPSLATE_TILES.defaultBlockState(), UNDER = Blocks.POLISHED_BLACKSTONE.defaultBlockState(), BLACK = Blocks.BLACK_WOOL.defaultBlockState(), PANE = Blocks.ORANGE_STAINED_GLASS_PANE.defaultBlockState(), IRON = Blocks.IRON_BLOCK.defaultBlockState(),
      BOILER = Blocks.BLACK_CONCRETE.defaultBlockState(), BRICKS = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), COAL = Blocks.COAL_BLOCK.defaultBlockState(), CARPET = Blocks.RED_CARPET.defaultBlockState();

   private GateC8Place() {
   }

   private static double chance(int x, int y, int z) {
      return Sculpt.hash(x * 7 + 3, y * 5 + 1, z * 11 + 5);
   }

   static void build(FloorCanvas c, int arr) {
      van(c, arr);
      if (arr == 0) {
         third(c);
         dining(c);
      } else {
         mail(c);
         goods(c);
      }
      saloon(c);
      gangway(c, SECOND0 - 2);
      gangway(c, FIRST0 - 2);
      gangway(c, VAN0 - 2);
      gangway(c, SALOON0 - 2);
      if (arr == 1) {
         // from the ledge of the van over to the mail car, and from its roof to the crates
         for (int z = FIRST1 + 1; z < VAN0; z++) {
            for (int x = 3; x <= 7; x++) {
               c.set(x, ROOF - 1, z, Blocks.SPRUCE_PLANKS);
            }
         }
         for (int z = SECOND1 + 1; z < FIRST0; z++) {
            for (int x = -3; x <= 3; x++) {
               c.set(x, ROOF - 1, z, Blocks.SPRUCE_PLANKS);
            }
         }
      }
      tender(c);
      engine(c);
   }

   // ---------------------------------------------------------------- what every carriage has

   private static BlockState stair(Block block, Direction to, boolean top) {
      return block.defaultBlockState().setValue(StairBlock.FACING, to).setValue(StairBlock.HALF, top ? Half.TOP : Half.BOTTOM);
   }

   private static BlockState slab(Block block, boolean top) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
   }

   private static BlockState along(Block block, Direction.Axis axis) {
      return block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   private static void light(FloorCanvas c, int x, int y, int z, int level) {
      if (c.empty(x, y, z)) {
         c.set(x, y, z, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level));
      }
   }

   private static void lamp(FloorCanvas c, int x, int y, int z) {
      c.set(x, y, z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
   }

   /** What it runs on: floor, sills, and two bogies. The wheels are carved. */
   private static void frame(FloorCanvas c, int z0, int z1, BlockState floor) {
      for (int z = z0; z <= z1; z++) {
         for (int x = -7; x <= 7; x++) {
            c.set(x, -1, z, Math.abs(x) == 7 ? COPPER : floor);
            if (Math.abs(x) == 6 || Math.abs(x) == 2 || z == z0 || z == z1) {
               c.set(x, -2, z, Math.abs(x) == 7 ? DARK : UNDER);
            }
         }
      }
      for (int end = 0; end < 2; end++) {
         int b = end == 0 ? z0 + 2 : z1 - 7;
         for (int z = b; z < b + 6; z++) {
            for (int s = -1; s <= 1; s += 2) {
               c.set(s * 5, -3, z, UNDER);
               c.set(s * 4, -3, z, z == b + 2 || z == b + 3 ? IRON : UNDER);
            }
            if (z == b + 2 || z == b + 3) {
               for (int x = -3; x <= 3; x++) {
                  c.set(x, -3, z, UNDER);
               }
            }
         }
      }
   }

   /** One block of a side: teal below, a copper waist, windows between posts, teal and copper above. */
   private static BlockState side(int y, int z, int z0, int z1, boolean windows) {
      boolean post = Math.floorMod(z - z0, 4) == 0 || z == z1;
      return y == 2 || y == 7 ? COPPER : y < 2 ? post ? DARK : TEAL : y == 6 ? TEAL : post || !windows ? POST : PANE;
   }

   /** Sides, ends and roof. The doorways in the ends are 5 wide and 6 high. */
   private static void shell(FloorCanvas c, int z0, int z1, boolean windows, boolean doors) {
      for (int z = z0; z <= z1; z++) {
         for (int y = 0; y < 8; y++) {
            BlockState at = side(y, z, z0, z1, windows);
            c.set(-7, y, z, at);
            c.set(7, y, z, at);
         }
         for (int x = -7; x <= 7; x++) {
            c.set(x, 8, z, Math.abs(x) == 7 ? COPPER : ROOFING);
         }
      }
      for (int z : new int[] {z0, z1}) {
         for (int x = -6; x <= 6; x++) {
            for (int y = 0; y < 8; y++) {
               if (doors && Math.abs(x) <= 2 && y < 6) {
                  continue;
               }
               c.set(x, y, z, y == 7 || y == 2 && Math.abs(x) > 3 ? COPPER : Math.abs(x) == 3 && y < 7 ? POST : y < 2 ? TEAL : DARK);
            }
         }
      }
   }

   /** The bellows between two vehicles. */
   private static void gangway(FloorCanvas c, int z0) {
      for (int z = z0; z < z0 + 2; z++) {
         for (int x = -3; x <= 3; x++) {
            c.set(x, -1, z, Math.abs(x) == 3 ? BLACK : IRON);
            c.set(x, 6, z, BLACK);
         }
         for (int y = 0; y < 6; y++) {
            c.set(-3, y, z, BLACK);
            c.set(3, y, z, BLACK);
         }
         light(c, 0, 4, z, 10);
      }
   }

   /** Lids of copper over the lamps inside. */
   private static void vents(FloorCanvas c, int z0, int z1) {
      for (int z = z0 + 4; z < z1 - 3; z += 8) {
         for (int s = -1; s <= 1; s += 2) {
            for (int k = 0; k < 2; k++) {
               c.set(s * 5, ROOF, z + k, Blocks.OCHRE_FROGLIGHT);
               c.set(s * 5, ROOF + 1, z + k, slab(Blocks.WAXED_CUT_COPPER_SLAB, false));
            }
         }
      }
   }

   private static void roofLights(FloorCanvas c, int z0, int z1) {
      for (int z = z0 + 2; z <= z1; z += 6) {
         light(c, -3, ROOF + 3, z, 7);
         light(c, 3, ROOF + 3, z, 7);
      }
   }

   private static void inside(FloorCanvas c, int z0, int z1) {
      for (int z = z0 + 3; z < z1; z += 5) {
         light(c, -4, 5, z, 13);
         light(c, 4, 5, z, 13);
         light(c, 0, 3, z, 11);
      }
   }

   // ---------------------------------------------------------------- the van

   private static void van(FloorCanvas c, int arr) {
      frame(c, VAN0, VAN1, Blocks.SPRUCE_PLANKS.defaultBlockState());
      shell(c, VAN0, VAN1, false, true);
      // no way out at its tail
      for (int x = -2; x <= 2; x++) {
         for (int y = 0; y < 6; y++) {
            c.set(x, y, VAN1, y == 2 ? COPPER : y < 2 ? TEAL : DARK);
         }
      }
      // two windows for the guard, a wall between his room and the stairs
      for (int z = 93; z <= 101; z += 4) {
         for (int y = 3; y < 6; y++) {
            c.set(-7, y, z, PANE);
            c.set(7, y, z, PANE);
         }
      }
      for (int x = -6; x <= 6; x++) {
         for (int y = 0; y < 8; y++) {
            if (Math.abs(x) >= 4 && Math.abs(x) <= 5 && y < 3) {
               continue;
            }
            c.set(x, y, DECK, y == 2 ? COPPER : DARK);
         }
      }
      // the well, and stairs down to the north: feet are at z - 80
      for (int z = VAN0; z < DECK; z++) {
         for (int x = -3; x <= 3; x++) {
            c.air(x, 8, z);
            int feet = z - VAN0;
            if (feet > 0) {
               for (int y = 0; y < feet - 1; y++) {
                  c.set(x, y, z, y == feet - 2 || Math.abs(x) == 3 ? DARK : Blocks.SPRUCE_PLANKS.defaultBlockState());
               }
               c.set(x, feet - 1, z, stair(Blocks.DARK_OAK_STAIRS, Direction.SOUTH, false));
            }
         }
         for (int s = -1; s <= 1; s += 2) {
            if (z > VAN0) {
               c.set(s * 3, ROOF, z, Blocks.DARK_OAK_FENCE);
            }
         }
      }
      for (int y = 6; y < 9; y++) {
         for (int x = -3; x <= 3; x++) {
            // the end wall over the door stays; above it the well is open
            if (y == 8) {
               c.set(x, y, VAN0, COPPER);
            }
         }
      }
      // the deck: boards, a rail with copper on it, two lamps at the tail
      for (int z = DECK; z <= VAN1; z++) {
         for (int x = -6; x <= 6; x++) {
            c.set(x, 8, z, Math.abs(x) == 6 ? DARK : Blocks.SPRUCE_PLANKS.defaultBlockState());
         }
      }
      for (int z = VAN0; z <= VAN1; z++) {
         for (int s = -1; s <= 1; s += 2) {
            c.set(s * 7, ROOF, z, Blocks.DARK_OAK_FENCE);
         }
      }
      for (int x = -6; x <= 6; x++) {
         c.set(x, ROOF, VAN1, Blocks.DARK_OAK_FENCE);
         // nobody walks on along the ledges but where the plank is
         if (Math.abs(x) > 3 && (arr == 0 || x < 0)) {
            c.set(x, ROOF, VAN0, Blocks.DARK_OAK_FENCE);
         }
      }
      c.set(-7, ROOF + 1, VAN1, Blocks.REDSTONE_LAMP);
      c.set(7, ROOF + 1, VAN1, Blocks.REDSTONE_LAMP);
      c.set(-7, ROOF + 1, DECK, Blocks.LANTERN);
      c.set(7, ROOF + 1, DECK, Blocks.LANTERN);
      roofLights(c, DECK, VAN1);
      light(c, 0, 6, 84, 12);
      light(c, -5, 4, 85, 11);
      light(c, 5, 4, 85, 11);
      // the guard's room
      inside(c, DECK, VAN1);
      for (int y = 0; y < 3; y++) {
         c.set(6, y, 104, Blocks.BRICKS);
         c.set(6, y, 105, Blocks.BRICKS);
      }
      c.set(5, 0, 104, Blocks.FURNACE.defaultBlockState().setValue(net.minecraft.world.level.block.FurnaceBlock.FACING, Direction.WEST).setValue(net.minecraft.world.level.block.FurnaceBlock.LIT, true));
      for (int y = 1; y < 8; y++) {
         c.set(5, y, 105, Blocks.POLISHED_BLACKSTONE_WALL);
      }
      c.set(5, 0, 105, Blocks.BRICKS);
      for (int z = 92; z <= 95; z++) {
         c.set(6, 0, z, stair(Blocks.SPRUCE_STAIRS, Direction.EAST, false));
      }
      for (int z = 98; z <= 101; z++) {
         c.set(6, 0, z, z % 2 == 0 ? Blocks.BARREL.defaultBlockState() : Blocks.BOOKSHELF.defaultBlockState());
      }
      c.set(6, 1, 98, Blocks.LANTERN);
      c.set(-6, 0, 92, Blocks.BARREL);
      c.set(-6, 1, 92, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
      c.set(-6, 0, 93, Blocks.HAY_BLOCK);
      for (int x = -4; x <= -2; x++) {
         for (int z = 100; z <= 102; z++) {
            c.set(x, 0, z, Blocks.BROWN_CARPET);
         }
      }
      lamp(c, 0, 7, 96);
      lamp(c, 0, 7, 102);
   }

   // ---------------------------------------------------------------- arrangement 0: through the carriages

   private static void third(FloorCanvas c) {
      frame(c, FIRST0, FIRST1, Blocks.SPRUCE_PLANKS.defaultBlockState());
      shell(c, FIRST0, FIRST1, true, true);
      vents(c, FIRST0, FIRST1);
      roofLights(c, FIRST0, FIRST1);
      inside(c, FIRST0, FIRST1);
      for (int z = 55; z <= 73; z += 6) {
         for (int s = -1; s <= 1; s += 2) {
            for (int x = 4; x <= 6; x++) {
               // two benches, back to back
               c.set(s * x, 0, z, stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, false));
               c.set(s * x, 0, z + 1, stair(Blocks.SPRUCE_STAIRS, Direction.NORTH, false));
            }
            // the net over them hangs on a bracket
            c.set(s * 6, 6, z, stair(Blocks.DARK_OAK_STAIRS, s < 0 ? Direction.WEST : Direction.EAST, true));
         }
      }
      for (int z = 56; z <= 76; z += 7) {
         lamp(c, 0, 7, z);
      }
   }

   private static void dining(FloorCanvas c) {
      frame(c, SECOND0, SECOND1, DARK);
      shell(c, SECOND0, SECOND1, true, true);
      vents(c, SECOND0, SECOND1);
      roofLights(c, SECOND0, SECOND1);
      inside(c, SECOND0, SECOND1);
      for (int z = SECOND0 + 1; z < SECOND1; z++) {
         for (int x = -1; x <= 1; x++) {
            c.set(x, 0, z, CARPET);
         }
      }
      for (int z : new int[] {27, 33, 39, 45}) {
         for (int s = -1; s <= 1; s += 2) {
            if (s < 0 && z == 33) {
               continue; // the red cord hangs here
            }
            for (int x = 5; x <= 6; x++) {
               c.set(s * x, 0, z, slab(Blocks.DARK_OAK_SLAB, true));
               c.set(s * x, 1, z, Blocks.WHITE_CARPET);
               c.set(s * x, 0, z - 1, stair(Blocks.MANGROVE_STAIRS, Direction.NORTH, false));
               c.set(s * x, 0, z + 1, stair(Blocks.MANGROVE_STAIRS, Direction.SOUTH, false));
            }
         }
      }
      for (int z = 28; z <= 46; z += 6) {
         c.set(0, 7, z, Blocks.DARK_OAK_FENCE);
         c.set(-1, 7, z, Blocks.DARK_OAK_FENCE);
         c.set(1, 7, z, Blocks.DARK_OAK_FENCE);
         lamp(c, -1, 6, z);
         lamp(c, 1, 6, z);
      }
   }

   // ---------------------------------------------------------------- arrangement 1: over the roofs

   private static void mail(FloorCanvas c) {
      frame(c, FIRST0, FIRST1, Blocks.SPRUCE_PLANKS.defaultBlockState());
      shell(c, FIRST0, FIRST1, false, false);
      // two sliding doors in each side
      for (int z0 : new int[] {57, 68}) {
         for (int z = z0; z < z0 + 5; z++) {
            for (int y = 0; y < 6; y++) {
               for (int s = -1; s <= 1; s += 2) {
                  c.set(s * 7, y, z, y == 2 && z % 2 == 0 ? COPPER : Blocks.DARK_OAK_PLANKS.defaultBlockState());
               }
            }
         }
      }
      vents(c, FIRST0, FIRST1);
      roofLights(c, FIRST0, FIRST1);
      // what did not fit inside is lashed to the roof
      for (int x = 3; x <= 5; x++) {
         c.set(x, ROOF, 72, along(Blocks.STRIPPED_SPRUCE_WOOD, Direction.Axis.X));
      }
      c.set(4, ROOF + 1, 72, Blocks.BARREL);
      for (int x = -5; x <= -3; x++) {
         c.set(x, ROOF, 63, along(Blocks.STRIPPED_SPRUCE_WOOD, Direction.Axis.X));
         c.set(x, ROOF, 64, Blocks.BROWN_WOOL);
      }
      c.set(5, ROOF + 1, 54, Blocks.LANTERN);
      c.set(4, ROOF, 54, Blocks.HAY_BLOCK);
      c.set(5, ROOF, 54, Blocks.HAY_BLOCK);
   }

   /** An open wagon with a hill of luggage that nobody came for. */
   private static void goods(FloorCanvas c) {
      frame(c, SECOND0, SECOND1, Blocks.SPRUCE_PLANKS.defaultBlockState());
      for (int z = SECOND0; z <= SECOND1; z++) {
         for (int y = 0; y < 3; y++) {
            c.set(-7, y, z, y == 2 ? COPPER : z % 4 == 0 ? POST : TEAL);
            c.set(7, y, z, y == 2 ? COPPER : z % 4 == 0 ? POST : TEAL);
         }
      }
      for (int x = -6; x <= 6; x++) {
         for (int y = 0; y < 3; y++) {
            if (Math.abs(x) > 2) {
               c.set(x, y, SECOND0, y == 2 ? COPPER : TEAL);
            }
            c.set(x, y, SECOND1, y == 2 ? COPPER : TEAL);
         }
      }
      // crates for steps: feet are at z - 41
      for (int z = 42; z <= SECOND1; z++) {
         int feet = z - 41;
         for (int x = -3; x <= 3; x++) {
            for (int y = 0; y < feet; y++) {
               boolean top = y == feet - 1;
               c.set(x, y, z, top ? stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, false) : Math.floorMod(x + y * 3, 5) == 0 ? Blocks.BARREL.defaultBlockState() : Math.floorMod(x + y, 3) == 0 ? along(Blocks.STRIPPED_SPRUCE_WOOD, Direction.Axis.X) : Blocks.SPRUCE_PLANKS.defaultBlockState());
            }
         }
      }
      // piles: x, z, wide, deep, high. Between them a hunter always gets through
      int[][] piles = {{4, 26, 3, 3, 3}, {-6, 25, 2, 3, 2}, {-6, 35, 3, 3, 4}, {4, 33, 3, 3, 2}, {4, 40, 3, 4, 5}, {-6, 41, 3, 4, 3}, {5, 46, 2, 3, 6}, {-6, 47, 3, 2, 6}};
      Block[] stuff = {Blocks.BARREL, Blocks.BROWN_WOOL, Blocks.STRIPPED_SPRUCE_WOOD, Blocks.COMPOSTER, Blocks.HAY_BLOCK, Blocks.GREEN_WOOL, Blocks.STRIPPED_DARK_OAK_WOOD, Blocks.RED_WOOL, Blocks.BOOKSHELF};
      for (int[] p : piles) {
         for (int x = p[0]; x < p[0] + p[2]; x++) {
            for (int z = p[1]; z < p[1] + p[3]; z++) {
               int high = p[4] - (int)(2.2 * chance(x, 3, z));
               for (int y = 0; y < Math.max(1, high); y++) {
                  c.set(x, y, z, stuff[(int)(chance(x / 2, y, z / 2 + p[1]) * stuff.length)]);
               }
            }
         }
      }
      c.set(-5, 4, 36, Blocks.LANTERN);
      c.set(-5, 3, 36, Blocks.BARREL);
      for (int z = 27; z < 42; z += 5) {
         light(c, 0, 5, z, 10);
         light(c, -5, 5, z, 9);
         light(c, 5, 6, z, 9);
      }
   }

   // ---------------------------------------------------------------- the saloon

   private static void saloon(FloorCanvas c) {
      frame(c, SALOON0, SALOON1, DARK);
      shell(c, SALOON0, SALOON1, true, true);
      vents(c, SALOON0, SALOON1);
      inside(c, SALOON0, SALOON1);
      roofLights(c, SALOON0, SALOON1);
      for (int z = SALOON0 + 1; z < SALOON1; z++) {
         for (int x = -3; x <= 3; x++) {
            // the carpet is let into the floor
            c.set(x, -1, z, Math.abs(x) == 3 ? Blocks.STRIPPED_MANGROVE_WOOD.defaultBlockState() : Math.floorMod(z, 6) == 0 && Math.abs(x) < 2 ? Blocks.YELLOW_TERRACOTTA.defaultBlockState() : Blocks.RED_WOOL.defaultBlockState());
         }
      }
      for (int b : BAYS) {
         for (int s = -1; s <= 1; s += 2) {
            Direction out = s < 0 ? Direction.WEST : Direction.EAST;
            c.set(s * 6, 0, b, stair(Blocks.MANGROVE_STAIRS, out, false));
            c.set(s * 6, 0, b + 1, slab(Blocks.DARK_OAK_SLAB, true));
            c.set(s * 6, 0, b + 2, stair(Blocks.MANGROVE_STAIRS, out, false));
            // a pillar beside each group of chairs
            for (int y = 0; y < 8; y++) {
               c.set(s * 6, y, b - 1, y == 0 || y == 7 ? COPPER : POST);
            }
         }
      }
      for (int z = -9; z <= 18; z += 9) {
         c.set(0, 7, z, COPPER);
         for (int s = -1; s <= 1; s += 2) {
            c.set(s, 7, z, Blocks.DARK_OAK_FENCE);
            c.set(s * 2, 7, z, Blocks.DARK_OAK_FENCE);
            lamp(c, s * 2, 6, z);
         }
      }
   }

   /** What is left of the saloon after the tunnel: floor, chairs, the lower walls. */
   static boolean torn(int x, int y, int z) {
      if (z < SALOON0 || z > SALOON1 || y < 2) {
         return false;
      }
      if (y > 9) {
         return true;
      }
      boolean post = Math.abs(x) == 7 && (Math.floorMod(z - SALOON0, 4) == 0 || z == SALOON1);
      if (post) {
         return y > 2 + (int)(3.4 * chance(x, 9, z));
      }
      if ((z == SALOON0 || z == SALOON1) && Math.abs(x) >= 3) {
         return y > (Math.abs(x) == 3 ? 5 : 3 - (int)(1.6 * chance(x, 4, z)));
      }
      return Math.abs(x) != 7 || y > 2;
   }

   /** A red gate's last phase: two stretches of each side go as well. */
   static boolean breach(int x, int y, int z) {
      return Math.abs(x) == 7 && y >= 0 && (z >= 0 && z <= 4 || z >= 10 && z <= 13 && x < 0 || z >= -9 && z <= -6 && x > 0);
   }

   // ---------------------------------------------------------------- tender and engine

   private static void tender(FloorCanvas c) {
      frame(c, -36, -17, UNDER);
      for (int z = -36; z <= -17; z++) {
         for (int s = -1; s <= 1; s += 2) {
            for (int y = 0; y < 6; y++) {
               c.set(s * 7, y, z, y == 2 || y == 5 ? COPPER : z % 5 == 0 ? BRICKS : TEAL);
               if (y < 4) {
                  // the coal lies up to the way and over it here and there
                  c.set(s * 3, y, z, y == 0 ? BRICKS : y == 1 ? TEAL : y == 2 ? COPPER : Math.floorMod(z, 5) == 0 ? POST : COAL);
               }
               if (y == 4 && Math.floorMod(z, 5) == 0) {
                  c.set(s * 3, y, z, Blocks.LANTERN);
               }
            }
            for (int x = 4; x <= 6; x++) {
               for (int y = 0; y < 4 + (int)(2.6 * chance(s * x, 2, z)); y++) {
                  c.set(s * x, y, z, COAL);
               }
            }
         }
         if (z % 6 == 0) {
            light(c, 0, 4, z, 9);
         }
      }
      for (int s = -1; s <= 1; s += 2) {
         for (int x = 3; x <= 6; x++) {
            for (int y = 0; y < 5; y++) {
               c.set(s * x, y, -17, y == 2 || y == 4 ? COPPER : BRICKS);
               c.set(s * x, y, -36, y == 2 || y == 4 ? COPPER : BRICKS);
            }
         }
      }
      light(c, 0, 9, -26, 9);
   }

   private static void engine(FloorCanvas c) {
      // the frames
      for (int z = -82; z <= -37; z++) {
         for (int s = -1; s <= 1; s += 2) {
            for (int y = -3; y < 0; y++) {
               c.set(s * 3, y, z, UNDER);
            }
         }
         for (int x = -2; x <= 2; x++) {
            c.set(x, -1, z, UNDER);
         }
      }
      // the cab
      for (int z = -46; z <= -37; z++) {
         for (int x = -7; x <= 7; x++) {
            c.set(x, -1, z, Math.abs(x) == 7 ? COPPER : UNDER);
            if (Math.abs(x) < 7) {
               c.set(x, 10, z, Math.abs(x) == 6 ? COPPER : BRICKS);
            }
            if (Math.abs(x) < 5) {
               c.set(x, 11, z, BRICKS);
            }
         }
         for (int s = -1; s <= 1; s += 2) {
            for (int y = 0; y < 10; y++) {
               boolean window = y > 3 && y < 7 && z > -45 && z < -40, open = z >= -40 && y > 2;
               if (!window && !open) {
                  c.set(s * 7, y, z, y == 3 || y == 9 ? COPPER : TEAL);
               }
            }
         }
      }
      for (int s = -1; s <= 1; s += 2) {
         for (int y = 0; y < 10; y++) {
            c.set(s * 7, y, -37, POST);
         }
         c.set(s * 5, 0, -44, stair(Blocks.MANGROVE_STAIRS, Direction.SOUTH, false));
      }
      for (int x = -6; x <= 6; x++) {
         for (int y = 0; y < 10; y++) {
            boolean fire = Math.abs(x) < 2 && y > 0 && y < 4;
            c.set(x, y, -46, fire ? Blocks.SHROOMLIGHT.defaultBlockState() : Math.abs(x) == 2 && y > 0 && y < 5 || y == 4 && Math.abs(x) < 3 ? IRON : y == 7 && Math.abs(x) % 2 == 1 ? COPPER : BRICKS);
         }
      }
      light(c, 0, 5, -42, 14);
      light(c, 0, 2, -44, 14);
      light(c, 0, 1, -38, 12);
      // the boiler, with bands; the smokebox; a funnel, a dome, a lamp
      for (int z = -80; z <= -47; z++) {
         boolean box = z <= -73;
         double r = box ? 5.9 : 5.4;
         for (int x = -6; x <= 6; x++) {
            for (int y = 0; y <= 12; y++) {
               double d = Math.hypot(x, y - 6);
               if (d <= r && (d > r - 1.6 || z == -80)) {
                  c.set(x, y, z, z == -80 ? d < 1.2 ? IRON : d > 4.6 ? BRICKS : BOILER : box ? BRICKS : Math.floorMod(z, 7) == 0 ? COPPER : BOILER);
               }
            }
         }
         if (z > -79) {
            for (int s = -1; s <= 1; s += 2) {
               c.set(s * 6, 1, z, UNDER);
               c.set(s * 7, 1, z, COPPER);
            }
         }
      }
      for (int x = -2; x <= 2; x++) {
         for (int z = -2; z <= 2; z++) {
            double d = Math.hypot(x, z);
            for (int y = 11; y <= 19; y++) {
               if (d < 2.3 && d > 1.2) {
                  c.set(x, y, -76 + z, y == 19 ? COPPER : BOILER);
               }
            }
            for (int y = 11; y <= 14; y++) {
               if (d < (y == 14 ? 1.5 : 2.3)) {
                  c.set(x, y, -60 + z, COPPER);
               }
            }
            if (d < 1.5) {
               c.set(x, 11, -52 + z, BRICKS);
               c.set(x, 12, -52 + z, COPPER);
            }
         }
      }
      for (int x = -7; x <= 7; x++) {
         c.set(x, -1, -82, Blocks.RED_TERRACOTTA);
         c.set(x, 0, -82, Blocks.RED_TERRACOTTA);
         c.set(x, -1, -81, UNDER);
      }
      for (int x = -1; x <= 1; x++) {
         c.set(x, 1, -82, Blocks.SEA_LANTERN);
      }
      for (int z = -80; z < -46; z += 8) {
         light(c, 0, 15, z, 9);
         light(c, -9, 3, z, 9);
         light(c, 9, 3, z, 9);
      }
   }

   // ---------------------------------------------------------------- what the fight asks of the place

   /** What must not be dug: whatever carries somebody. */
   static boolean kept(int x, int y, int z) {
      return y < 0 || y == 8 && z >= FIRST0 && z <= FIRST1 || z < SALOON0 && z > -83 && Math.abs(x) < 8 && y < 7 || z >= VAN0 && z <= VAN1;
   }

   /** The platform of the station, laid when the train has stopped: everything but what is carved. */
   static BlockState platform(int x, int z) {
      return x == 9 ? Blocks.SMOOTH_QUARTZ.defaultBlockState() : x == 11 ? Blocks.YELLOW_TERRACOTTA.defaultBlockState() : Math.floorMod(x + z, 2) == 0 ? Blocks.POLISHED_ANDESITE.defaultBlockState() : Blocks.SMOOTH_STONE.defaultBlockState();
   }

   static List<Block> stone() {
      return List.of(Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.WAXED_CUT_COPPER, Blocks.WARPED_PLANKS, Blocks.DEEPSLATE_TILES);
   }
}
