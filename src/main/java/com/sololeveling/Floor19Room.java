package com.sololeveling;

import static com.sololeveling.Floor19Map.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/** Floor 19 in blocks: floor 2's ward in pieces, floor 1's desk, the great doors, and the lobby twice. */
final class Floor19Room {
   private Floor19Room() {
   }

   static BlockState light(int level) {
      return Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level);
   }

   private static void any(FloorCanvas c, int x, int y, int z, Object what) {
      if (what instanceof Block block) {
         c.set(x, y, z, block);
      } else {
         c.set(x, y, z, (Sculpt.Mat)what);
      }
   }

   private static BlockState slab(Block block) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
   }

   static void build(FloorCanvas c) {
      ground(c);
      whole(c);
      split(c);
      crossing(c);
      turned(c);
      desk(c);
      front(c);
      lobby(c, 1);
      lobby(c, -1);
      for (int x = -21; x <= 16; x++) {
         for (int z = -56; z <= 94; z++) {
            if (bed(x, z) && height(x, z) != NONE) {
               c.set(x, (int)height(x, z), z, Sculpt.WALL);
            }
         }
      }
      lights(c);
   }

   // ---------------------------------------------------------------- floors, and the stone they tore out with them

   private static int block(double feet) {
      return (int)Math.ceil(feet) - 1;
   }

   /** How many blocks of stone hang under this place, its tile counted. */
   private static int deep(int x, int z) {
      int piece = piece(x, z);
      if (height(x, z) == NONE) {
         return 0;
      }
      if (piece == RIBBON) {
         return 1;
      }
      if (piece == STONE) {
         return 2 + (int)(2.4 * Sculpt.hash(x, 3, z));
      }
      double in = Math.min(7, Math.max(0, margin(piece, x, z)));
      return 2 + (int)(in * (0.45 + 0.75 * noise(x * 0.8, z * 0.8, 21)) + 1.8 * Sculpt.hash(x, 3, z));
   }

   private static void ground(FloorCanvas c) {
      for (int x = -35; x <= 35; x++) {
         for (int z = -110; z <= 110; z++) {
            double feet = height(x, z);
            if (feet == NONE) {
               continue;
            }
            int top = block(feet), deep = deep(x, z);
            if (feet != Math.floor(feet)) {
               // a half step: the drawn cloth lies on it
               c.set(x, (int)Math.floor(feet), z, slab(Blocks.MANGROVE_SLAB));
               continue;
            }
            for (int d = 0; d < deep; d++) {
               boolean seen = d < 2 || d >= deep - 2 || deep(x + 1, z) <= d || deep(x - 1, z) <= d || deep(x, z + 1) <= d || deep(x, z - 1) <= d;
               if (seen && !(d == 0 && chipped(x, z))) {
                  c.set(x, top - d, z, d == 0 ? null : Sculpt.hash(x, d, z) < 0.2 ? Sculpt.TUFF : d == 1 ? Sculpt.DEEP : Sculpt.ROCKM);
                  if (d == 0) {
                     tile(c, x, top, z);
                  }
               }
            }
         }
      }
   }

   private static void tile(FloorCanvas c, int x, int y, int z) {
      int ax = Math.abs(x), piece = piece(x, z);
      if (ax <= 2 && piece != STONE && piece != LOBBY && (piece != FRONT || z >= -94)) {
         c.set(x, y, z, Sculpt.RED);
      } else if (ax == 3 && piece != STONE && piece != STRIP && piece != LOBBY && piece != FRONT) {
         c.set(x, y, z, Sculpt.BRASS);
      } else {
         switch (piece) {
            case CROSSING -> c.set(x, y, z, (Math.floorDiv(x, 3) + Math.floorDiv(z, 3) & 1) == 0 ? Sculpt.PALE : Sculpt.DTILE);
            case DESK -> c.set(x, y, z, (Math.floorDiv(x, 2) + Math.floorDiv(z, 2) & 1) == 0 ? Sculpt.PALE : Sculpt.DTILE);
            case LAST -> {
               if (ax == 15 && z < -58 && z > -90 || ax < 15 && (z == -59 || z == -89)) {
                  c.set(x, y, z, Sculpt.BRASS);
               } else {
                  c.set(x, y, z, Blocks.POLISHED_DEEPSLATE);
               }
            }
            case FRONT -> c.set(x, y, z, Sculpt.BLACK);
            default -> {
               int k = piece == WHOLE ? Math.floorMod(z - 70, 12) : piece == TURNED ? Math.floorMod(z + 32, 12) : Math.floorMod(z - 38, 12);
               c.set(x, y, z, (k == 0 || k == 11) && piece != STONE ? Sculpt.PALE : Sculpt.DTILE);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the ward's walls and vault, as on floor 2

   /** The underside of the vault this far from the middle, in blocks over the floor. */
   static double vault(double x) {
      double t = Math.min(1, Math.abs(x) / 14.2);
      return 17 + 8.6 * Math.sqrt(1 - t * t) + 1.4 * (1 - t);
   }

   /** One slice of the ward's long wall; {@code top} is the first row that is missing. */
   private static void slice(FloorCanvas c, int z, int k, int s, int top) {
      boolean pier = k == 0 || k == 11, door = k == 5 || k == 6;
      BlockState post = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState(), beam = post.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
      for (int h = 0; h < Math.min(top, 18); h++) {
         boolean arch = h >= 9 && h <= 14 && k >= 1 && k <= 10 && !(h == 14 && (k < 3 || k > 8)) && !(h == 13 && (k < 2 || k > 9));
         for (int x = 14; x <= 16; x++) {
            if (arch && x < 16 || door && h < 4 && x == 14) {
               continue;
            }
            if (h == 8 || h == 17) {
               c.set(s * x, h, z, Sculpt.OLDBRASS);
            } else if (pier) {
               c.set(s * x, h, z, h == 7 || h == 15 ? Blocks.CHISELED_TUFF_BRICKS : Blocks.POLISHED_TUFF);
            } else if (x == 16) {
               c.set(s * x, h, z, Sculpt.DEEP);
            } else if (h < 5) {
               boolean frame = k == 1 || k == 4 || k == 7 || k == 10;
               if (door && h < 4) {
                  c.set(s * x, h, z, h == 3 ? Sculpt.OLDBRASS : Sculpt.SPRUCE);
               } else {
                  c.set(s * x, h, z, h == 4 ? beam : frame ? post : Blocks.DARK_OAK_PLANKS.defaultBlockState());
               }
            } else {
               c.set(s * x, h, z, Sculpt.TUFF);
            }
         }
      }
      if (pier) {
         for (int h = 0; h < Math.min(top, 20); h++) {
            c.set(s * 13, h, z, h == 0 || h == 16 ? Blocks.CHISELED_TUFF_BRICKS : Blocks.POLISHED_TUFF);
            if (h < 14) {
               // a buttress on the outside, where nobody ever painted anything
               c.set(s * 17, h, z, Sculpt.DEEP);
            }
         }
      }
      if ((k == 5) && top > 14) {
         c.set(s * 14, 9, z, light(9));
      }
   }

   private static void whole(FloorCanvas c) {
      for (int z = 70; z <= 93; z++) {
         int k = (z - 70) % 12, lo = z < 82 ? 70 : 82;
         for (int s = -1; s <= 1; s += 2) {
            // the wall steps down to the torn edge
            int top = z >= 76 ? 30 : 5 + (z - 70) * 4 + (int)(5 * noise(z * 2.5, s * 9, 31));
            slice(c, z, k, s, top);
         }
         double cross = 14.5 * Math.abs(2 * (z - lo - 5.5) / 11);
         for (int x = -16; x <= 16; x++) {
            int ax = Math.abs(x);
            // the crown reaches out farthest, ribs before the fields between them
            boolean end = k == 0 || k == 11, rib = end || Math.abs(ax - cross) < 0.9 || ax == 0;
            double tear = 71 + 6.5 * noise(x * 1.3, 5, 33) + (ax > 9 ? 1.5 : 0) - (rib ? 2.5 : 0);
            if (z < tear) {
               continue;
            }
            int low = (int)Math.floor(vault(ax)), top = Math.min(29, (int)Math.floor(vault(Math.max(0, ax - 1))) + 3);
            int from = ax >= 15 ? 17 : low + (rib ? 0 : ax > 11 ? 1 : 2);
            for (int h = from; h <= Math.max(from, top); h++) {
               c.set(x, h, z, rib && h < from + 2 ? Sculpt.PALE : Sculpt.DEEP);
            }
         }
      }
      // joists that stick out where floor and roof broke off
      for (int x : new int[] {-12, -7, 6, 11}) {
         for (int z = 67 + (int)(3 * Sculpt.hash(x, 1, 4)); z < 72; z++) {
            c.set(x, -2, z, Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z));
         }
      }
   }

   private static void split(FloorCanvas c) {
      for (int z = 38; z <= 61; z++) {
         int k = (z - 38) % 12;
         boolean pier = k == 0 || k == 11;
         int top = (int)Math.min(23, (pier ? 21 : 15) + 7 * noise(z * 1.6, 3, 41) - (z < 41 ? 7 : z > 58 ? 5 : 0));
         slice(c, z, k, 1, top);
         for (int h = 18; h < top; h++) {
            c.set(15, h, z, pier ? Sculpt.PALE : Sculpt.DEEP);
            c.set(16, h, z, Sculpt.DEEP);
         }
         if (pier) {
            // broken ribs reach for a roof that is not there
            int reach = 13 - (int)(5 * Sculpt.hash(z, 2, 8));
            for (int ax = 14; ax >= reach && top > 17; ax--) {
               int low = (int)Math.floor(vault(ax));
               for (int h = low; h <= low + 2 && h < 25; h++) {
                  c.set(ax, h, z, Sculpt.PALE);
               }
            }
         }
         // the strip kept a hand's breadth of its wall
         int left = height(-21, z) == NONE ? 0 : (int)(1.5 + 5 * noise(z * 1.8, 1, 43));
         for (int h = 0; h < left; h++) {
            c.set(-21, 1 + h, z, pier ? Blocks.POLISHED_TUFF : h == 4 ? Blocks.STRIPPED_DARK_OAK_LOG : h > 4 ? Blocks.TUFF_BRICKS : Blocks.DARK_OAK_PLANKS);
         }
      }
   }

   private static void crossing(FloorCanvas c) {
      for (int side = -1; side <= 1; side += 2) {
         for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
               if (station(side, x, z)) {
                  c.set(side * 10 + x, -2, 16 + z, Blocks.DARK_OAK_PLANKS);
                  c.set(side * 10 + x, -1, 16 + z, slab(Blocks.WAXED_CUT_COPPER_SLAB));
               } else if (Math.hypot(x, z) <= 3.9 && x * side >= 0) {
                  c.set(side * 10 + x, -3, 16 + z, Sculpt.OAK);
               }
            }
         }
         // what stands of the two great blind windows
         for (int z = 8; z <= 24; z++) {
            int x = 21 * side;
            if (height(x, z) == NONE) {
               continue;
            }
            int top = (int)((side < 0 ? 15 : 9) - Math.abs(z - (side < 0 ? 14 : 19)) * 0.9 + 4 * noise(z * 1.7, side * 4, 47));
            for (int y = -2; y < top - 2; y++) {
               double w = Math.hypot((z - 16) / 6.5, Math.max(0, y - 7) / 5.5);
               boolean frame = y >= 0 && w > 0.86 && w < 1.12 || y == 0 && Math.abs(z - 16) < 7;
               if (y > 0 && w <= 0.86 && Math.abs(z - 16) > 0 && y != 7) {
                  continue;
               }
               c.set(x, y, z, y < 0 ? Sculpt.OAK : frame || w <= 0.86 ? Sculpt.PALE : Sculpt.TUFF);
            }
         }
      }
   }

   private static void turned(FloorCanvas c) {
      int[][] stumps = {{13, -9, 5}, {-13, -9, 9}, {13, -20, 8}, {-13, -21, 4}, {13, -32, 6}, {-13, -32, 11}};
      for (int[] s : stumps) {
         for (int dz = 0; dz < 2; dz++) {
            int z = s[1] + (s[1] == -9 ? -dz : dz), top = s[2] - dz * 2;
            for (int y = -3; y < top; y++) {
               c.set(s[0], y, z, y == 0 ? Blocks.CHISELED_TUFF_BRICKS : y < 0 ? Blocks.DEEPSLATE_BRICKS : Blocks.POLISHED_TUFF);
            }
         }
      }
   }

   // ---------------------------------------------------------------- floor 1's desk

   /** Pigeonholes: some full, some not. */
   private static BlockState shelf(int x, int y, int z, Direction face) {
      BlockState state = Blocks.CHISELED_BOOKSHELF.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, face);
      for (int i = 0; i < 6; i++) {
         state = state.setValue(ChiseledBookShelfBlock.SLOT_OCCUPIED_PROPERTIES.get(i), Sculpt.hash(x * 7 + i, y, z) < 0.45);
      }
      return state;
   }

   private static BlockState stair(Block block, Direction up) {
      return block.defaultBlockState().setValue(StairBlock.FACING, up).setValue(StairBlock.HALF, Half.BOTTOM);
   }

   private static void desk(FloorCanvas c) {
      for (int x = -18; x <= -5; x++) {
         for (int z = -53; z <= -49; z++) {
            boolean edge = x == -5 || x == -18 || z == -53 || z == -49;
            for (int y = 0; y <= 6; y++) {
               if (!edge && y < 6) {
                  continue;
               }
               boolean post = (x == -5 || x == -18 || x == -11 || x == -12) && (z == -49 || z == -53);
               if (y == 0) {
                  c.set(x, y, z, Sculpt.BLACK);
               } else if (y == 6) {
                  c.set(x, y, z, Sculpt.OLDBRASS);
               } else if (post) {
                  c.set(x, y, z, Blocks.STRIPPED_DARK_OAK_LOG);
               } else if (z == -53 && y >= 2 && y <= 4) {
                  c.set(x, y, z, shelf(x, y, z, Direction.NORTH));
               } else {
                  c.set(x, y, z, y == 1 || y == 5 ? Sculpt.SPRUCE : Sculpt.OAK);
               }
            }
         }
         c.set(x, 7, -49, stair(Blocks.DARK_OAK_STAIRS, Direction.NORTH));
         c.set(x, 7, -53, stair(Blocks.DARK_OAK_STAIRS, Direction.SOUTH));
      }
      for (int x = -4; x <= 4; x++) {
         c.set(x, 0, -50, Sculpt.WALL);
         c.set(x, 0, -51, Sculpt.WALL);
      }
      // two posts carry the board
      for (int x : new int[] {-20, -12}) {
         for (int y = 0; y <= 8; y++) {
            c.set(x, y, -55, y == 0 || y == 8 ? Sculpt.OLDBRASS : Sculpt.OAK);
         }
      }
   }

   // ---------------------------------------------------------------- the great doors

   /** The arch of the red curtain: 19 wide, 22 high. */
   static boolean arch(int x, int y) {
      return y >= 0 && Math.abs(x) <= 9 && (y <= 13 || Math.hypot(x, y - 13) < 9.5);
   }

   /** The way through once the curtain has parted. */
   static boolean way(int x, int y) {
      return y >= 0 && y <= 9 && Math.abs(x) <= 4 && !(y == 9 && Math.abs(x) == 4);
   }

   private static void front(FloorCanvas c) {
      for (int x = -16; x <= 16; x++) {
         int ax = Math.abs(x);
         // a gable in steps, a tower at each end
         int top = ax >= 13 ? ax == 16 ? 27 : 33 : 34 - Math.max(0, ax - 2) * 2 / 3 - (ax > 8 ? 1 : 0);
         for (int y = 0; y < top; y++) {
            boolean arch = arch(x, y), pier = ax >= 13 && ax <= 15, line = !arch && (y <= 13 ? ax == 10 : Math.abs(Math.hypot(x, y - 13) - 10) < 0.55), out = !arch && !line && (y <= 13 ? ax == 11 : Math.abs(Math.hypot(x, y - 13) - 11.1) < 0.6);
            double eye = Math.hypot(x, (y - 28) * 1.25);
            if (!arch) {
               boolean course = y == 0 || y == 13 && ax > 11 || y == 25 && ax > 6 || y == top - 1;
               any(c, x, y, -92, line ? Sculpt.GOLD : course || out ? Blocks.CHISELED_TUFF_BRICKS : Sculpt.BLACK);
               if (pier || out && y > 0 || y == 0) {
                  any(c, x, y, -91, y % 8 == 7 && pier ? Blocks.CHISELED_TUFF_BRICKS : out ? Sculpt.PALE : Sculpt.BLACK);
               }
               if (eye > 3.4 && eye < 4.6 && y < top - 1) {
                  c.set(x, y, -92, Sculpt.PALE);
               } else if (eye <= 3.4) {
                  c.set(x, y, -92, Sculpt.ROCKM);
               }
            } else {
               c.set(x, y, -91, Sculpt.WALL);
            }
            // behind the cloth: two leaves of dark wood, and between them the way
            if (way(x, y)) {
               c.set(x, y, -93, Sculpt.WALL);
            } else {
               any(c, x, y, -93, arch ? (ax == 5 || y == 10 && ax < 6) ? Sculpt.OLDBRASS : y % 6 == 5 ? Blocks.STRIPPED_DARK_OAK_LOG : Sculpt.OAK : Sculpt.DEEP);
            }
         }
         if (ax == 14) {
            for (int y = 33; y < 38; y++) {
               any(c, x, y, -92, y == 37 ? Blocks.POLISHED_BLACKSTONE_BRICK_WALL : Sculpt.BLACK);
            }
         }
      }
      for (int x = -8; x <= 8; x += 4) {
         c.set(x, 0, -90, light(13));
         c.set(x, 2, -92, light(12));
      }
      c.set(0, 24, -90, light(11));
      c.set(-12, 12, -90, light(10));
      c.set(12, 12, -90, light(10));
   }

   // ---------------------------------------------------------------- the ward door, and the same turned half round

   private static void lobby(FloorCanvas c, int s) {
      for (int z = 95; z <= 109; z++) {
         for (int x = -10; x <= 10; x++) {
            int ax = Math.abs(x);
            double r = Math.hypot(x, z - 102);
            c.set(s * x, -1, s * z, r < 3.9 ? Sculpt.OLDBRASS : ax <= 2 && z < 99 ? Sculpt.RED : (x + z & 1) == 0 ? Sculpt.PALE : Sculpt.DTILE);
            if (r >= 2.6) {
               c.set(s * x, 11, s * z, Sculpt.SPRUCE);
               if ((z % 4 == 2 || ax == 5) && r > 3.4) {
                  c.set(s * x, 10, s * z, Sculpt.OAK);
               }
            }
         }
         for (int side = -1; side <= 1; side += 2) {
            for (int y = 0; y <= 11; y++) {
               c.set(side * 11, y, s * z, z % 4 == 2 ? Sculpt.PALE : y < 4 ? Sculpt.OAK : y == 4 ? Sculpt.OLDBRASS : Sculpt.TUFF);
            }
         }
      }
      // the shaft goes up into the sky and ends there
      for (int x = -4; x <= 4; x++) {
         for (int z = 98; z <= 106; z++) {
            double r = Math.hypot(x, z - 102);
            for (int y = 12; y <= 34; y++) {
               if (r >= 2.6 && r < 4.1 && (y < 30 || y < 30 + 5 * Sculpt.hash(x, 6, z))) {
                  c.set(s * x, y, s * z, y % 5 == 0 ? Sculpt.OLDBRASS : Sculpt.BLACK);
               }
            }
            if (r >= 2.6 && r < 4.1) {
               c.set(s * x, 11, s * z, Sculpt.BLACK);
            }
         }
      }
      for (int x = -11; x <= 11; x++) {
         for (int y = 0; y <= 11; y++) {
            c.set(s * x, y, s * 110, y < 4 ? Sculpt.OAK : y == 4 ? Sculpt.OLDBRASS : Sculpt.TUFF);
         }
      }
      c.set(0, 1, s * 107, light(13));
      // the wall between, its doorway 9 wide and 10 high; at the north end it hides behind the great front
      int wide = s > 0 ? 16 : 11;
      for (int x = -wide; x <= wide; x++) {
         int ax = Math.abs(x), top = s < 0 ? 11 : (int)Math.min(29, ax >= 15 ? 17 : vault(ax) + 3);
         c.set(s * x, -1, s * 94, ax <= 2 ? Sculpt.RED : ax <= 4 ? Sculpt.BRASS : Sculpt.PALE);
         for (int y = 0; y <= top; y++) {
            if (way(x, y)) {
               continue;
            }
            boolean frame = ax <= 6 && y <= 11;
            c.set(s * x, y, s * 94, frame ? ax == 5 || y >= 10 && ax < 6 ? Sculpt.OLDBRASS : Sculpt.PALE : y < 4 ? Sculpt.OAK : y == 4 ? Sculpt.OLDBRASS : Sculpt.TUFF);
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         for (int z : new int[] {99, 105}) {
            c.set(side * 10, 6, s * z, Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, side > 0 ? Direction.WEST : Direction.EAST));
            c.set(side * 7, 1, s * z, light(13));
         }
         c.set(side * 3, 1, s * 97, light(11));
         c.set(side * 4, 1, s * 102, light(13));
         c.set(side * 9, 1, s * 102, light(12));
         c.set(side * 9, 1, s * 96, light(11));
         c.set(side * 9, 1, s * 108, light(11));
      }
   }

   // ---------------------------------------------------------------- light

   /** Where a lamp's light stands: x, y, z, level. */
   static int[][] lampLights(int lamp) {
      double[] l = LAMPS[lamp];
      int x = (int)l[0], y = (int)l[1], z = (int)l[2];
      if (lamp == BELL_LAMP) {
         return new int[][] {{0, 3, -50, 15}, {0, 2, -47, 14}, {5, 2, -47, 12}, {5, 2, -53, 13}};
      }
      return new int[][] {{x, y + 3, z, 15}, {x, y + 10, z, 14}, {x + 4, y + 2, z + 3, 13}, {x + 4, y + 2, z - 3, 13}, {x - 4, y + 2, z + 3, 13}, {x - 4, y + 2, z - 3, 13}};
   }

   private static void put(FloorCanvas c, int x, int y, int z, int level) {
      if (c.empty(x, y, z)) {
         c.set(x, y, z, light(level));
      }
   }

   /** Lights in the border and in the floor never go out: nowhere to walk is darker than 7. */
   private static void lights(FloorCanvas c) {
      for (int i = 0; i < LAMPS.length; i++) {
         if ((DEAD & 1 << i) == 0) {
            for (int[] l : lampLights(i)) {
               put(c, l[0], l[1], l[2], l[3]);
            }
         }
      }
      for (int z = -90; z <= 93; z += 3) {
         double feet = height(0, z);
         for (int side = -1; side <= 1; side += 2) {
            put(c, side * 3, (int)Math.ceil(feet), z, 11);
         }
      }
      for (int x = -30; x <= 25; x += 5) {
         for (int z = -90; z <= 90; z += 5) {
            // the ground here, or the nearest beside it
            double feet = height(x, z);
            for (int r = 1; r <= 2 && feet == NONE; r++) {
               for (int side = 0; side < 4 && feet == NONE; side++) {
                  feet = height(x + (side == 0 ? r : side == 1 ? -r : 0), z + (side == 2 ? r : side == 3 ? -r : 0));
               }
            }
            if (feet == NONE) {
               continue;
            }
            int y = (int)Math.ceil(feet);
            for (int[] d : new int[][] {{0, 0, 0}, {0, 1, 0}, {1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}, {0, 2, 0}}) {
               if (c.empty(x + d[0], y + d[1], z + d[2])) {
                  c.set(x + d[0], y + d[1], z + d[2], light(11));
                  break;
               }
            }
         }
      }
      for (double[] s : STONES) {
         put(c, (int)s[0], (int)s[1], (int)s[2], 12);
      }
   }
}
