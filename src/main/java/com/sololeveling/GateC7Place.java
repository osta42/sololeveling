package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Giant's Table in blocks: two laid tables with a crack between them, and all that stands on them. Everything is an
 * ordinary thing seen by a mouse. Arrangement 0 leads over the cake and down a spoon, arrangement 1 through a loaf's
 * slices and over a knife. (docs/gates/c7-giants-table.md)
 */
final class GateC7Place {
   /** The two table tops: x to either side, and where they begin and end in z. */
   static final int WIDE = 48, NEAR0 = 4, NEAR1 = 56, FAR0 = -63, FAR1 = -9;
   static final int CAKEX = -28, CAKEZ = 22, CAKER = 13, CAKEH = 10;
   static final int DISHZ = -30, DISHR = 16;
   static final int CANDLEZ = -54, CANDLER = 5, SAUCER = 8, CANDLEY = 44;
   /** The board, its bread and the cheese. */
   static final int BX0 = 18, BX1 = 44, BZ0 = 9, BZ1 = 39;
   static final int[] SLICES = {36, 29, 22, 15};
   /** The west end of each slice's door, four wide. */
   static final int[] DOORS = {19, 26, 19, 26};
   static final int CHEESEX = 35, CHEESEZ = 48, CHEESER = 7;
   /** Where the little table for a guest stands. */
   static final int GUESTX = 32, GUESTZ = 47;
   static final int LIMER = 8, HONEYR = 6;

   private static final BlockState LINEN = Blocks.WHITE_WOOL.defaultBlockState(), DAMASK = Blocks.SNOW_BLOCK.defaultBlockState(), STITCH = Blocks.RED_WOOL.defaultBlockState();
   private static final BlockState CHINA = Blocks.SMOOTH_QUARTZ.defaultBlockState(), GLAZE = Blocks.WHITE_CONCRETE.defaultBlockState(), BLUE = Blocks.BLUE_CONCRETE.defaultBlockState(),
      PALE = Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState();
   private static final BlockState SILVER = Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), IRON = Blocks.IRON_BLOCK.defaultBlockState(), STEEL = Blocks.SMOOTH_STONE.defaultBlockState();
   private static final Block STEELS = Blocks.SMOOTH_STONE_SLAB;

   /** The inside of bread: a mushroom block seen from within, pores and all. */
   private static final BlockState CRUMB = inside();

   private static BlockState inside() {
      BlockState s = Blocks.BROWN_MUSHROOM_BLOCK.defaultBlockState();
      for (var side : net.minecraft.world.level.block.PipeBlock.PROPERTY_BY_DIRECTION.values()) {
         s = s.setValue(side, false);
      }
      return s;
   }

   private static void put(FloorCanvas c, int x, int y, int z, BlockState s) {
      if (c.empty(x, y, z)) {
         c.set(x, y, z, s);
      }
   }

   private static final String[] MOUSE = {
      ".......##...",
      "#.....####..",
      "#...#######.",
      ".##########.",
      "..########..",
      "...#...#....",
   };
   private static final String[] FLOWER = {
      "...##...",
      ".#.##.#.",
      "..#..#..",
      "##.##.##",
      "##.##.##",
      "..#..#..",
      ".#.##.#.",
      "...##...",
   };

   /** The five on the cake: the north-west corner of each, two across. */
   static final int[][] CANDLES = {{-28, 30}, {-37, 25}, {-38, 17}, {-32, 16}, {-23, 13}};

   private GateC7Place() {
   }

   private static double chance(int x, int y, int z) {
      return Sculpt.hash(x * 7 + 3, y * 5 + 1, z * 11 + 5);
   }

   static int limeX(int arr) {
      return arr == 0 ? 30 : -30;
   }

   static int honeyX(int arr) {
      return arr == 0 ? -29 : 29;
   }

   static final int LIMEZ = -24, HONEYZ = -42;

   static int seesawX(int arr) {
      return arr == 0 ? -18 : 18;
   }

   static final int SEESAWZ = -36;

   // ---------------------------------------------------------------- what is underfoot

   /** Whether something can come up here: through linen, icing and cake, not through china, silver, wood, biscuit or bread. */
   static boolean soft(Level level, double x, double y, double z) {
      BlockPos at = BlockPos.containing(x, y - 0.6, z);
      BlockState state = level.getBlockState(at);
      return softBlock(state) || state.isAir() && softBlock(level.getBlockState(at.below()));
   }

   static boolean softBlock(BlockState state) {
      Block b = state.getBlock();
      return b == Blocks.WHITE_WOOL || b == Blocks.RED_WOOL || b == Blocks.PINK_WOOL || b == Blocks.SNOW_BLOCK || b == Blocks.SMOOTH_SANDSTONE;
   }

   static boolean jelly(BlockState state) {
      return state.is(Blocks.SLIME_BLOCK) || state.is(Blocks.HONEY_BLOCK);
   }

   /** True where a hunter may be set back on after a fall. */
   static boolean ground(double x, double y, double z) {
      return y > -0.6 && Math.abs(x) < WIDE - 1.5 && (z > NEAR0 + 1.5 && z < NEAR1 - 1.5 || z < FAR1 - 1.5 && z > FAR0 + 1.5);
   }

   /** What may not be dug: china, the dish, the candle and both ways over the crack. */
   static boolean kept(int arr, int x, int y, int z) {
      if (x * x + (z - DISHZ) * (z - DISHZ) <= (DISHR + 1) * (DISHR + 1) && y < 0 || x * x + (z - CANDLEZ) * (z - CANDLEZ) <= (SAUCER + 1) * (SAUCER + 1)) {
         return true;
      }
      if (x * x + (z - 24) * (z - 24) <= 49 && y <= 0 || Math.abs(x) <= 11 && z >= 40) {
         return true;
      }
      return arr == 0 ? x >= -32 && x <= -24 && z <= 11 && z >= -25 && y >= -2 : x >= 19 && x <= 25 && z <= 15 && z >= -17 && y >= -2 && y <= 3;
   }

   // ---------------------------------------------------------------- the build

   static void build(FloorCanvas c, int arr) {
      cloth(c, NEAR0, NEAR1);
      cloth(c, FAR0, FAR1);
      embroidery(c);
      cup(c);
      disc(c, 0, 24, 6, -1, CHINA, BLUE);
      cake(c, arr);
      board(c, arr);
      cheese(c);
      small(c, arr);
      silverDish(c);
      candle(c);
      jelly(c, limeX(arr), LIMEZ, LIMER, 7, Blocks.SLIME_BLOCK);
      jelly(c, honeyX(arr), HONEYZ, HONEYR, 6, Blocks.HONEY_BLOCK);
      glass(c, 39, -53);
      bottle(c, -38, -55);
      if (arr == 0) {
         spoonOver(c);
         knifeLies(c);
      } else {
         knifeOver(c);
         spoonLies(c);
      }
      chair(c, -1, 28);
      chair(c, 1, 28);
      chair(c, -1, -32);
      chair(c, 1, -32);
      greatChair(c);
      lights(c);
   }

   // ---------------------------------------------------------------- linen

   private static void cloth(FloorCanvas c, int z0, int z1) {
      for (int x = -WIDE; x <= WIDE; x++) {
         for (int z = z0; z <= z1; z++) {
            c.set(x, -1, z, weave(x, z));
            c.set(x, -2, z, LINEN);
         }
      }
      for (int x = -WIDE; x <= WIDE; x++) {
         drape(c, x, z0 - 1, 0, -1, x, 5);
         drape(c, x, z1 + 1, 0, 1, x, 5);
      }
      for (int z = z0; z <= z1; z++) {
         drape(c, -WIDE - 1, z, -1, 0, z, 6);
         drape(c, WIDE + 1, z, 1, 0, z, 6);
      }
      // the corners hang in a point
      for (int sx = -1; sx <= 1; sx += 2) {
         for (int end = 0; end <= 1; end++) {
            int z = end == 0 ? z0 - 1 : z1 + 1, dz = end == 0 ? -1 : 1;
            for (int y = -1; y >= -29; y--) {
               int out = Math.min(3, (-y) / 7);
               for (int k = 0; k <= out; k++) {
                  c.set(sx * (WIDE + 1 + k), y, z + dz * (out - k), hem(y + 3));
               }
            }
         }
      }
   }

   private static BlockState weave(int x, int z) {
      int a = Math.floorMod(x + z, 12), b = Math.floorMod(x - z, 12);
      return a == 0 || b == 0 || a == 6 && b == 6 ? DAMASK : LINEN;
   }

   private static BlockState hem(int y) {
      return y == -23 || y == -25 ? STITCH : LINEN;
   }

   /** One column of cloth that hangs over an edge, in folds that open towards the foot. */
   private static void drape(FloorCanvas c, int x, int z, int dx, int dz, int along, int seed) {
      int last = 0;
      for (int y = -1; y >= -26; y--) {
         double open = Math.min(1.0, -y / 9.0);
         int out = (int)Math.round((1.0 + Math.sin(along * 0.62 + seed) + 0.35 * Math.sin(along * 0.23 + seed * 2)) * 0.9 * open);
         out = Math.max(0, Math.min(2, out));
         for (int k = Math.min(out, last); k <= Math.max(out, last); k++) {
            c.set(x + dx * k, y, z + dz * k, hem(y));
         }
         last = out;
      }
   }

   private static void stitch(FloorCanvas c, String[] what, int x, int z, boolean flip) {
      for (int r = 0; r < what.length; r++) {
         for (int k = 0; k < what[r].length(); k++) {
            if (what[r].charAt(flip ? what[r].length() - 1 - k : k) == '#') {
               c.set(x + k, -1, z + r, STITCH);
            }
         }
      }
   }

   private static void embroidery(FloorCanvas c) {
      for (int t = 0; t < 2; t++) {
         int z0 = t == 0 ? NEAR0 : FAR0, z1 = t == 0 ? NEAR1 : FAR1;
         for (int x = -WIDE + 2; x <= WIDE - 2; x++) {
            if (Math.floorMod(x, 3) != 0) {
               c.set(x, -1, z0 + 2, STITCH);
               c.set(x, -1, z1 - 2, STITCH);
            }
         }
         for (int z = z0 + 2; z <= z1 - 2; z++) {
            if (Math.floorMod(z, 3) != 0) {
               c.set(-WIDE + 2, -1, z, STITCH);
               c.set(WIDE - 2, -1, z, STITCH);
            }
         }
      }
      // somebody liked mice: they run along the edges of the crack, toward the middle
      for (int k = 0; k < 6; k++) {
         stitch(c, MOUSE, -44 + k * 15, 8, k >= 3);
         stitch(c, MOUSE, -44 + k * 15, -20, k >= 3);
      }
      int[][] flowers = {{-14, 34}, {10, 33}, {-13, 8}, {11, 20}, {-45, 34}, {-44, 6}, {-22, -14}, {15, -13}, {-46, -34}, {37, -40}, {-24, -56}, {18, -58}, {21, 47}, {-46, -14}};
      for (int[] at : flowers) {
         stitch(c, FLOWER, at[0], at[1], false);
      }
      // wine somebody spilt, long ago
      for (int x = 18; x <= 44; x++) {
         for (int z = -55; z <= -34; z++) {
            double d = Math.hypot((x - 31) / 1.25, z + 45) + 2.4 * Math.sin(Math.atan2(z + 45, x - 31) * 5) * 0.6;
            if (d < 7.4) {
               c.set(x, -1, z, (d > 6.0 || chance(x, 0, z) > 0.82 ? Blocks.PINK_WOOL : Blocks.RED_WOOL).defaultBlockState());
            }
         }
      }
   }

   private static void disc(FloorCanvas c, int cx, int cz, double r, int y, BlockState in, BlockState rim) {
      int n = (int)Math.ceil(r);
      for (int x = -n; x <= n; x++) {
         for (int z = -n; z <= n; z++) {
            double d = Math.hypot(x, z);
            if (d <= r + 0.3) {
               c.set(cx + x, y, cz + z, d > r - 0.8 ? rim : in);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the cup

   private static void cup(FloorCanvas c) {
      // tea has dried round it
      for (int x = -20; x <= 20; x++) {
         for (int z = 28; z <= NEAR1; z++) {
            double d = Math.hypot(x + 1, (z - 47) * 1.05);
            if (d > 14.2 && d < 15.6 && chance(x, 3, z) < 0.86) {
               c.set(x, -1, z, Blocks.BROWN_TERRACOTTA);
            } else if (d >= 15.6 && d < 16.4 && chance(x, 4, z) < 0.35) {
               c.set(x, -1, z, Blocks.BROWN_TERRACOTTA);
            }
         }
      }
      for (int z = 41; z <= 55; z++) {
         double out = z <= 41 ? 10.2 : z == 42 ? 9.6 : z <= 49 ? 9.0 : 9.0 - (z - 49) * 0.55;
         double in = z >= 54 ? 0 : out - 1.15;
         for (int x = -11; x <= 11; x++) {
            for (int y = -1; y <= 17; y++) {
               double d = Math.hypot(x, y + 0.5 - 6.5);
               if (y == -1) {
                  if (Math.abs(x) <= Math.max(6, out * 0.75)) {
                     c.set(x, y, z, z == 41 ? BLUE : GLAZE);
                  }
               } else if (d <= out && d >= in) {
                  boolean band = z == 41 || z == 45 || z == 46;
                  c.set(x, y, z, band ? (z == 46 && Math.floorMod(x + y, 3) == 0 ? PALE : BLUE) : chance(x, y, z) > 0.9 ? CHINA : GLAZE);
               }
            }
         }
      }
      // tea in the very bottom, and its foot
      disc2(c, 0, 6, 53, 4.4, Blocks.BROWN_TERRACOTTA.defaultBlockState());
      disc2(c, 0, 6, 56, 4.6, PALE);
      // the handle stands out to the east
      for (int x = 7; x <= 17; x++) {
         for (int z = 40; z <= 54; z++) {
            for (int y = 5; y <= 7; y++) {
               double r = Math.hypot(x - 9, z - 47.5) - 5.2;
               if (x > 8 && Math.hypot(r, y - 6) < 1.35) {
                  c.set(x, y, z, Math.abs(r) < 0.5 && y == 7 ? BLUE : GLAZE);
               }
            }
         }
      }
   }

   /** A disc that stands across z. */
   private static void disc2(FloorCanvas c, int cx, int cy, int z, double r, BlockState state) {
      int n = (int)Math.ceil(r);
      for (int x = -n; x <= n; x++) {
         for (int y = -n; y <= n; y++) {
            if (Math.hypot(x, y) <= r && cy + y >= 0) {
               c.set(cx + x, cy + y, z, state);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the cake

   private static boolean cut(int arr, int x, int z) {
      return arr == 0 && x >= CAKEX + 3 && Math.abs(z - CAKEZ) <= 3;
   }

   private static void cake(FloorCanvas c, int arr) {
      BlockState sponge = Blocks.SMOOTH_SANDSTONE.defaultBlockState(), cream = CHINA, jam = Blocks.RED_CONCRETE.defaultBlockState();
      disc(c, CAKEX, CAKEZ, CAKER + 2, -1, CHINA, PALE);
      for (int x = -CAKER; x <= CAKER; x++) {
         for (int z = -CAKER; z <= CAKER; z++) {
            double d = Math.hypot(x, z);
            int wx = CAKEX + x, wz = CAKEZ + z;
            if (d > CAKER + 0.4) {
               continue;
            }
            // icing runs down the side in drips
            double a = Math.atan2(z, x) * CAKER;
            int drip = (int)Math.round(2.2 + 1.6 * Math.sin(a * 0.9) + 1.1 * Math.sin(a * 0.37 + 1));
            for (int y = 0; y < CAKEH; y++) {
               BlockState s = y == 4 ? jam : y == 3 || y == 5 ? (y == 3 ? sponge : cream) : y == 8 ? cream : sponge;
               if (y == CAKEH - 1 || d > CAKER - 0.7 && y >= CAKEH - 1 - drip) {
                  s = DAMASK;
               }
               if (y == 4 && d > CAKER - 0.7 && chance(wx, y, wz) > 0.8) {
                  s = cream;
               }
               if (cut(arr, wx, wz)) {
                  int step = CAKEX + 12 - wx;
                  if (y > step || step < 0) {
                     continue;
                  }
                  if (y == step) {
                     s = Blocks.SMOOTH_SANDSTONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST);
                  }
               }
               c.set(wx, y, wz, s);
            }
            if (d > CAKER - 0.7 && !cut(arr, wx, wz) && chance(wx, 9, wz) > 0.55 && !(arr == 0 && wz < CAKEZ - 8 && Math.abs(wx + 28) <= 4)) {
               // a bead of cream here and there on the rim: half a step
               c.set(wx, CAKEH, wz, Blocks.SMOOTH_QUARTZ_SLAB);
            }
         }
      }
      // strawberries round the rim
      for (int k = 0; k < 9; k++) {
         double a = Math.toRadians(20 + k * 40);
         int x = CAKEX + (int)Math.round(Math.cos(a) * 10.4), z = CAKEZ + (int)Math.round(Math.sin(a) * 10.4);
         boolean way = arr == 0 && (Math.abs(z - CAKEZ) < 6 && x > CAKEX || z < CAKEZ - 6 && Math.abs(x + 28) < 6);
         if (way) {
            continue;
         }
         berry(c, x, CAKEH, z);
      }
      for (int k = 0; k < CANDLES.length; k++) {
         int x = CANDLES[k][0], z = CANDLES[k][1];
         for (int y = CAKEH; y < CAKEH + 8; y++) {
            for (int i = 0; i < 4; i++) {
               int turn = new int[] {0, 1, 3, 2}[i];
               c.set(x + (i & 1), y, z + (i >> 1), Math.floorMod(y + turn, 4) < 2 ? Blocks.PINK_CONCRETE : Blocks.WHITE_CONCRETE);
            }
         }
         c.set(x, CAKEH + 8, z, Blocks.WHITE_CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 2).setValue(CandleBlock.LIT, true));
      }
   }

   private static void berry(FloorCanvas c, int x, int y, int z) {
      for (int k = 0; k < 4; k++) {
         for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
               boolean corner = (i == 0 || i == 3) && (j == 0 || j == 3), edge = i == 0 || i == 3 || j == 0 || j == 3;
               if (k < 2 && corner || k == 2 && corner || k == 3 && edge) {
                  continue;
               }
               c.set(x + i - 1, y + k, z + j - 1, chance(x + i, k, z + j) > 0.9 ? Blocks.YELLOW_CONCRETE : Blocks.RED_CONCRETE);
            }
         }
      }
      for (int i = -2; i <= 3; i++) {
         for (int j = -2; j <= 3; j++) {
            if ((i == -2 || i == 3) != (j == -2 || j == 3) && chance(x + i, 5, z + j) > 0.45) {
               put(c, x + i, y, z + j, Blocks.MOSS_CARPET.defaultBlockState());
            }
         }
      }
   }

   // ---------------------------------------------------------------- bread and board

   private static void board(FloorCanvas c, int arr) {
      for (int x = BX0; x <= BX1; x++) {
         for (int z = BZ0; z <= BZ1; z++) {
            int edge = Math.min(Math.min(x - BX0, BX1 - x), Math.min(z - BZ0, BZ1 - z));
            Direction in = x - BX0 == edge ? Direction.EAST : BX1 - x == edge ? Direction.WEST : z - BZ0 == edge ? Direction.SOUTH : Direction.NORTH;
            BlockState plank = (Math.floorMod(x, 9) == 0 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.STRIPPED_OAK_WOOD).defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
            BlockState stair = Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, in);
            c.set(x, 0, z, edge == 0 ? stair : plank);
            if (edge > 0) {
               c.set(x, 1, z, edge == 1 ? stair : edge == 4 ? Blocks.STRIPPED_DARK_OAK_WOOD.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z) : plank);
            }
         }
      }
      // the loaf lies along its east side, the cut end to the south
      int loafS = 33;
      for (int z = 12; z <= loafS; z++) {
         double round = z < 15 ? (15 - z) * 0.9 : 0;
         loaf(c, 37, 2, z, 6.4 - round, 12 - round, z == loafS, false);
      }
      if (arr == 1) {
         for (int i = 0; i < 4; i++) {
            for (int t = 0; t < 2; t++) {
               slice(c, 24, 2, SLICES[i] + t, DOORS[i], i);
            }
         }
         // what fell off them lies between, and shuts the sides
         for (int i = 0; i < 4; i++) {
            int z0 = i == 0 ? 0 : SLICES[i] + 2, z1 = i == 0 ? -1 : SLICES[i - 1] - 1;
            for (int z = z0; z <= z1; z++) {
               crumb(c, 18, 2, z, 3 + (int)(chance(18, i, z) * 3));
               crumb(c, 19, 2, z, (int)(chance(19, i, z) * 2.6));
               crumb(c, 30, 2, z, 3 + (int)(chance(30, i, z) * 3));
            }
         }
      } else {
         // the slices have toppled one over another: each leans on the one before it
         for (int i = 0; i < 3; i++) {
            int z0 = 34 - i * 6;
            for (int k = 0; k <= 9; k++) {
               for (int x = -6; x <= 6; x++) {
                  double w = 6.4 * Math.sqrt(Math.max(0, 1 - Math.pow((k - 4.5) / 6.4, 4)));
                  if (Math.abs(x) <= w) {
                     int y = i > 0 && k < 4 ? 3 : 2, z = z0 - k + 3;
                     if (z > BZ0 + 2 && z < BZ1 - 1) {
                        c.set(25 + x, y, z, Math.abs(x) > w - 1.2 || k == 0 || k == 9 ? Blocks.BROWN_MUSHROOM_BLOCK.defaultBlockState() : crumbs(25 + x, y, z));
                     }
                  }
               }
            }
         }
      }
   }

   private static BlockState crumbs(int x, int y, int z) {
      double h = chance(x, y, z);
      return h > 0.96 ? Blocks.BROWN_MUSHROOM_BLOCK.defaultBlockState() : CRUMB;
   }

   private static void crumb(FloorCanvas c, int x, int y, int z, int high) {
      for (int k = 0; k < high; k++) {
         put(c, x, y + k, z, k == high - 1 && chance(x, k, z) > 0.6 ? Blocks.BROWN_MUSHROOM_BLOCK.defaultBlockState() : CRUMB);
      }
   }

   /** Whether a place lies in the outline of a loaf cut across, {@code u} from its middle and {@code v} above its foot; how deep, or below 0. */
   private static double bread(double u, double v, double half, double high) {
      double body = v < high * 0.55 ? half - 0.5 - Math.abs(u) : 0;
      if (v >= high * 0.55) {
         double t = (v - high * 0.55) / (high * 0.45);
         body = (half + 0.6) * Math.sqrt(Math.max(0, 1 - t * t)) - Math.abs(u);
      }
      return Math.min(body, high - v);
   }

   private static void loaf(FloorCanvas c, int cx, int y0, int z, double half, double high, boolean open, boolean none) {
      for (int x = -8; x <= 8; x++) {
         for (int v = 0; v < 14; v++) {
            double in = bread(x, v + 0.5, half, high);
            if (in > 0) {
               boolean crust = in < 1.1 || v == 0;
               c.set(cx + x, y0 + v, z, !crust && open ? crumbs(cx + x, y0 + v, z)
                  : v > high * 0.7 && Math.floorMod(z + x / 3, 6) == 0 ? crumbs(cx + x, y0 + v, z) : (v > 4 ? Blocks.BROWN_MUSHROOM_BLOCK : Blocks.TERRACOTTA).defaultBlockState());
            }
         }
      }
   }

   private static void slice(FloorCanvas c, int cx, int y0, int z, int door, int i) {
      for (int x = -8; x <= 8; x++) {
         for (int v = 0; v < 14; v++) {
            double in = bread(x, v + 0.5, 6.4, 12);
            if (in <= 0) {
               continue;
            }
            // bitten through, tooth by tooth
            double du = cx + x - (door + 1.5), dv = v - 1.6;
            double bite = Math.hypot(du, dv * 0.86) + 0.35 * Math.sin(Math.atan2(dv, du) * 9 + i);
            if (Math.abs(du) < 2 && v < 4 || bite < 3.1 && v > 0) {
               continue;
            }
            c.set(cx + x, y0 + v, z, in < 1.1 || v == 0 ? Blocks.BROWN_MUSHROOM_BLOCK.defaultBlockState() : crumbs(cx + x, y0 + v, z));
         }
      }
   }

   // ---------------------------------------------------------------- the cheese, and who is asked to it

   private static void cheese(FloorCanvas c) {
      disc(c, CHEESEX, CHEESEZ, CHEESER + 1, -1, Blocks.STRIPPED_OAK_WOOD.defaultBlockState(), Blocks.STRIPPED_SPRUCE_WOOD.defaultBlockState());
      for (int x = -CHEESER; x <= CHEESER; x++) {
         for (int z = -CHEESER; z <= CHEESER; z++) {
            double d = Math.hypot(x, z);
            if (d > CHEESER + 0.3 || x > 0 && z > 0) {
               continue;
            }
            for (int y = 0; y < 9; y++) {
               boolean rind = d > CHEESER - 0.8 || y == 8 && d > CHEESER - 1.9;
               boolean face = x == 0 && z > 0 || z == 0 && x > 0;
               if (!rind && face && (Math.hypot((x + z) - 4, y - 6) < 1.3 || z == 0 && Math.hypot(x - 2, y - 3) < 1.4)) {
                  continue;
               }
               c.set(CHEESEX + x, y, CHEESEZ + z, rind ? Blocks.RED_CONCRETE : chance(x, y, z) > 0.93 ? Blocks.YELLOW_TERRACOTTA : Blocks.SPONGE);
            }
         }
      }
      // the room inside, and its door on the side turned away
      c.clear(30, 0, 45, 34, 3, 51);
      c.clear(31, 4, 46, 33, 4, 50);
      c.clear(34, 0, 50, 35, 1, 51);
      c.air(35, 2, 50);
      c.fill(30, -1, 45, 34, -1, 51, Blocks.STRIPPED_OAK_WOOD.defaultBlockState());
      c.set(33, 3, 50, light(12));
   }

   // ---------------------------------------------------------------- small things

   private static void small(FloorCanvas c, int arr) {
      // salt and pepper
      shaker(c, -20, 47, Blocks.QUARTZ_BRICKS.defaultBlockState(), CHINA);
      shaker(c, -30, 49, Blocks.DARK_OAK_PLANKS.defaultBlockState(), Blocks.STRIPPED_DARK_OAK_WOOD.defaultBlockState());
      // grapes
      int[][] grapes = {{-42, 0, 45}, {-38, 0, 46}, {-40, 0, 49}, {-44, 0, 49}, {-36, 0, 50}, {-41, 3, 47}, {-38, 3, 49}, {-42, 3, 50}, {-40, 6, 48}};
      for (int[] g : grapes) {
         ball(c, g[0], g[1] + 2, g[2], 2.2, Blocks.PURPLE_CONCRETE, Blocks.MAGENTA_CONCRETE);
      }
      for (int y = 9; y <= 13; y++) {
         c.set(-40 + (y - 9) / 2, y, 48, Blocks.STRIPPED_SPRUCE_WOOD);
      }
      // sugar: cover, and steps
      int[][] sugar = arr == 0 ? new int[][] {{-10, 14, 3}, {8, 22, 3}, {-11, 27, 3}, {6, 11, 3}, {12, 28, 4}, {11, 32, 3}}
         : new int[][] {{-10, 20, 3}, {8, 11, 3}, {-11, 31, 4}, {9, 36, 3}, {-3, 9, 3}};
      for (int[] s : sugar) {
         sugar(c, s[0], 0, s[1], s[2]);
      }
      sugar(c, 13, 0, -22, 4);
      sugar(c, -14, 0, -17, 3);
      sugar(c, arr == 0 ? 26 : -26, 0, -42, 4);
      sugar(c, arr == 0 ? 29 : -29, 0, -45, 3);
      sugar(c, arr == 0 ? 27 : -27, 4, -42, 3);
      // peas that rolled
      int[][] peas = {{13, 45}, {12, 16}, {-13, 36}, {14, 6}, {-18, 6}, {24, -14}, {-23, -19}, {41, -30}, {-42, -28}, {-20, -46}, {21, -50}};
      for (int[] p : peas) {
         pearl(c, p[0], 0, p[1], Blocks.LIME_CONCRETE, Blocks.LIME_TERRACOTTA);
      }
      // biscuits
      int[][] biscuits = arr == 0 ? new int[][] {{-9, 38, 0}, {40, 4 + 3, 0}, {-41, 38, 0}} : new int[][] {{-11, 13, 0}, {-9, 25, 0}, {-12, 24, 1}, {40, 4 + 3, 0}};
      for (int[] b : biscuits) {
         biscuit(c, b[0], b[2], b[1], 4);
      }
      biscuit(c, -34, 0, -13 - 3, 3);
      biscuit(c, 40, 0, -17, 4);
      biscuit(c, 41, 1, -18, 4);
   }

   private static void shaker(FloorCanvas c, int cx, int cz, BlockState body, BlockState edge) {
      for (int y = 0; y < 15; y++) {
         double r = y < 2 ? 4 : y < 10 ? 3.6 - y * 0.06 : y == 10 ? 3.4 : y < 13 ? 3.4 : 13 == y ? 2.6 : 1.5;
         for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
               double d = Math.max(Math.max(Math.abs(x), Math.abs(z)), (Math.abs(x) + Math.abs(z)) * 0.74);
               if (d <= r + 0.2 && d > r - 1.4 || d <= r + 0.2 && y >= 12) {
                  boolean corner = Math.abs(Math.abs(x) - Math.abs(z)) == 2;
                  boolean hole = y >= 13 && (x == 0 && z == 0 || Math.abs(x) == 1 && Math.abs(z) == 1);
                  c.set(cx + x, y, cz + z, hole ? Blocks.BLACK_CONCRETE.defaultBlockState() : y >= 10 ? (y == 10 ? IRON : SILVER) : y == 0 ? SILVER : corner ? edge : body);
               }
            }
         }
      }
   }

   private static void ball(FloorCanvas c, int cx, int cy, int cz, double r, Block body, Block shade) {
      int n = (int)Math.ceil(r);
      for (int x = -n; x <= n; x++) {
         for (int y = -n; y <= n; y++) {
            for (int z = -n; z <= n; z++) {
               if (Math.sqrt(x * x + y * y + z * z) <= r && cy + y >= 0) {
                  c.set(cx + x, cy + y, cz + z, x + y + z > 1 && chance(cx + x, cy + y, cz + z) > 0.4 ? shade : body);
               }
            }
         }
      }
   }

   /** Four across, with its corner here: rounder than anything three or five across. */
   private static void pearl(FloorCanvas c, int x0, int y0, int z0, Block body, Block shade) {
      for (int x = 0; x < 4; x++) {
         for (int y = 0; y < 4; y++) {
            for (int z = 0; z < 4; z++) {
               if (Math.hypot(Math.hypot(x - 1.5, y - 1.5), z - 1.5) < 2.3) {
                  c.set(x0 + x - 1, y0 + y, z0 + z - 1, y == 0 || chance(x0 + x, y0 + y, z0 + z) > 0.85 ? shade : body);
               }
            }
         }
      }
   }

   private static void sugar(FloorCanvas c, int x0, int y0, int z0, int n) {
      for (int x = 0; x < n; x++) {
         for (int y = 0; y < n; y++) {
            for (int z = 0; z < n; z++) {
               int edges = (x == 0 || x == n - 1 ? 1 : 0) + (y == n - 1 ? 1 : 0) + (z == 0 || z == n - 1 ? 1 : 0);
               if (edges == 3 && chance(x0 + x, y0 + y, z0 + z) > 0.5) {
                  continue;
               }
               c.set(x0 + x, y0 + y, z0 + z, chance(x0 + x, y0 + y, z0 + z) > 0.85 ? Blocks.SMOOTH_QUARTZ : Blocks.SNOW_BLOCK);
            }
         }
      }
   }

   private static void biscuit(FloorCanvas c, int cx, int y, int cz, int r) {
      for (int x = -r; x <= r; x++) {
         for (int z = -r; z <= r; z++) {
            double d = Math.hypot(x, z), wave = r + 0.1 + 0.35 * Math.cos(Math.atan2(z, x) * 10);
            if (d <= wave) {
               boolean hole = d > 1 && d < 3 && Math.floorMod(x, 2) == 0 && Math.floorMod(z, 2) == 0;
               c.set(cx + x, y, cz + z, hole ? Blocks.BROWN_TERRACOTTA : d > r - 1 ? Blocks.CUT_SANDSTONE : Blocks.SANDSTONE);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Lord's side

   private static void silverDish(FloorCanvas c) {
      for (int x = -DISHR - 1; x <= DISHR + 1; x++) {
         for (int z = -DISHR - 1; z <= DISHR + 1; z++) {
            double d = Math.hypot(x, z);
            if (d <= DISHR + 0.4) {
               double a = Math.atan2(z, x);
               boolean rib = d > 10.5 && d < 14.6 && Math.abs(Math.sin(a * 12)) < 0.24;
               BlockState s = d > DISHR - 0.7 ? IRON : d > 14.4 ? SILVER : d > 9.4 && d < 10.5 || d < 2.4 && d > 1.3 ? IRON : rib ? STEEL : SILVER;
               c.set(x, -1, DISHZ + z, s);
               c.set(x, -2, DISHZ + z, SILVER);
            }
         }
      }
   }

   private static void candle(FloorCanvas c) {
      BlockState copper = Blocks.WAXED_CUT_COPPER.defaultBlockState(), gold = Blocks.GOLD_BLOCK.defaultBlockState();
      BlockState wax = Blocks.MUSHROOM_STEM.defaultBlockState(), run = Blocks.BONE_BLOCK.defaultBlockState();
      for (int x = -9; x <= 9; x++) {
         for (int z = -9; z <= 9; z++) {
            double d = Math.hypot(x, z);
            if (d <= SAUCER + 0.4) {
               c.set(x, 0, CANDLEZ + z, copper);
               if (d > SAUCER - 0.7) {
                  c.set(x, 1, CANDLEZ + z, gold);
               } else if (d < CANDLER + 2 && chance(x, 1, z) > 0.35) {
                  c.set(x, 1, CANDLEZ + z, wax);
               }
            }
            double a = Math.atan2(z, x);
            // gnawed all round at the foot: he has begun on it already
            for (int y = 1; y < CANDLEY; y++) {
               double r = CANDLER + 0.25 + 0.35 * Math.sin(a * 3 + y * 0.05) + (y < 3 ? 0.8 : 0) + (y > CANDLEY - 3 ? 0.4 : 0);
               if (d <= r && (d > r - 2.2 || y > CANDLEY - 4)) {
                  boolean top = y > CANDLEY - 11;
                  double glow = top ? (y - (CANDLEY - 11)) / 9.0 : 0;
                  BlockState s = chance(x, y / 3, z) > 0.88 ? run : wax;
                  if (y == CANDLEY - 1 && d < 3.3) {
                     s = Blocks.OCHRE_FROGLIGHT.defaultBlockState();
                  } else if (top && chance(x, y, z) < glow * 0.55) {
                     s = Blocks.OCHRE_FROGLIGHT.defaultBlockState();
                  }
                  c.set(x, y, CANDLEZ + z, s);
               }
            }
         }
      }
      // tallow that ran down and stayed
      for (int k = 0; k < 11; k++) {
         double a = k * 0.571 + 0.2;
         int x = (int)Math.round(Math.cos(a) * 6), z = (int)Math.round(Math.sin(a) * 6);
         int from = CANDLEY - (int)(chance(k, 1, 2) * 4), to = from - 6 - (int)(chance(k, 2, 3) * 24);
         for (int y = from; y >= Math.max(1, to); y--) {
            c.put(x, y, CANDLEZ + z, Blocks.MUSHROOM_STEM);
         }
         if (to > 2) {
            int ox = (int)Math.round(Math.cos(a) * 7), oz = (int)Math.round(Math.sin(a) * 7);
            c.put(ox, to, CANDLEZ + oz, Blocks.MUSHROOM_STEM);
            c.put(ox, to + 1, CANDLEZ + oz, Blocks.MUSHROOM_STEM);
         }
      }
      // the rim, higher to one side
      for (int x = -5; x <= 5; x++) {
         for (int z = -5; z <= 5; z++) {
            double d = Math.hypot(x, z);
            if (d <= 5.4 && d > 4.1 && x + z > -3 + (int)(chance(x, 0, z) * 3)) {
               c.set(x, CANDLEY, CANDLEZ + z, Blocks.MUSHROOM_STEM);
            }
         }
      }
   }

   private static void jelly(FloorCanvas c, int cx, int cz, int r, int high, Block what) {
      disc(c, cx, cz, r + 2, -1, CHINA, BLUE);
      for (int y = 0; y < high; y++) {
         double t = y / (double)high;
         double base = r * (1 - 0.32 * t - (y == high - 1 ? 0.18 : 0));
         for (int x = -r - 1; x <= r + 1; x++) {
            for (int z = -r - 1; z <= r + 1; z++) {
               double d = Math.hypot(x, z), flute = base + 0.7 * Math.cos(Math.atan2(z, x) * 8);
               if (d <= flute) {
                  c.set(cx + x, y, cz + z, what);
               }
            }
         }
      }
      if (what == Blocks.SLIME_BLOCK) {
         ball(c, cx, high + 1, cz, 1.5, Blocks.RED_CONCRETE, Blocks.RED_CONCRETE);
      }
   }

   private static void glass(FloorCanvas c, int cx, int cz) {
      Block pane = FloorBlocks.CLEAR_ICE.get();
      for (int x = -6; x <= 6; x++) {
         for (int z = -6; z <= 6; z++) {
            double d = Math.hypot(x, z);
            if (d <= 5.3) {
               c.set(cx + x, 0, cz + z, pane);
            }
            if (d <= 1.5) {
               for (int y = 1; y <= 12; y++) {
                  if (d < 1.2 || y < 3 || y > 10 || y == 7) {
                     c.set(cx + x, y, cz + z, pane);
                  }
               }
            }
            for (int y = 12; y <= 36; y++) {
               double u = (y - 12) / 24.0;
               double r = 6.3 * Math.sqrt(Math.min(1, 0.04 + 2.6 * u)) * (u > 0.55 ? 1 - (u - 0.55) * 0.35 : 1);
               if (d <= r) {
                  boolean wall = d > r - 1.15 || y == 12;
                  if (wall) {
                     c.set(cx + x, y, cz + z, pane);
                  } else if (y <= 23) {
                     // only its skin: nobody sees the rest
                     if (d > r - 2.4 || y >= 23) {
                        c.set(cx + x, y, cz + z, y == 23 ? Blocks.RED_CONCRETE : Blocks.RED_NETHER_BRICKS);
                     }
                  }
               }
            }
         }
      }
   }

   private static void bottle(FloorCanvas c, int cx, int cz) {
      for (int y = 0; y <= 50; y++) {
         double r = y < 27 ? 6.2 : y < 35 ? 6.2 - Math.pow((y - 27) / 8.0, 1.4) * 4 : y < 47 ? 2.2 : 1.6;
         if (y == 45 || y == 46) {
            r = 2.9;
         }
         for (int x = -7; x <= 7; x++) {
            for (int z = -7; z <= 7; z++) {
               double d = Math.hypot(x, z);
               if (d <= r && (d > r - 1.5 || y == 50 || y == 0)) {
                  boolean label = y >= 9 && y <= 21 && x > -5;
                  BlockState s = y >= 47 ? Blocks.STRIPPED_SPRUCE_WOOD.defaultBlockState()
                     : label ? (y == 9 || y == 21 || y == 19 ? Blocks.GOLD_BLOCK.defaultBlockState() : Blocks.CUT_SANDSTONE.defaultBlockState())
                     : (chance(x, y / 2, z) > 0.9 ? Blocks.GREEN_TERRACOTTA : Blocks.GREEN_CONCRETE).defaultBlockState();
                  c.set(cx + x, y, cz + z, s);
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- spoon and knife

   /** Lays the top so that feet stand {@code high} above the cloth, in half steps, two blocks thick. */
   private static void top(FloorCanvas c, int x, int z, double high, BlockState full, Block half) {
      int two = (int)Math.round(high * 2), y = Math.floorDiv(two, 2);
      if (Math.floorMod(two, 2) == 1) {
         c.set(x, y, z, half);
      }
      if (y > 0) {
         c.set(x, y - 1, z, full);
      }
   }

   private static void spoonOver(FloorCanvas c) {
      for (int z = 11; z >= -13; z--) {
         double t = (11 - z) / 24.0, high = Math.max(0.5, 10 - 9.5 * t);
         int half = z > 5 ? 3 : 2;
         for (int x = -half; x <= half; x++) {
            // the rounded end lies on the icing
            if (z == 11 && Math.abs(x) > 1 || z == 10 && Math.abs(x) > 2) {
               continue;
            }
            top(c, -28 + x, z, high, x == 0 ? IRON : STEEL, STEELS);
         }
      }
      bowl(c, -28, -19);
   }

   private static void spoonLies(FloorCanvas c) {
      for (int z = 43; z >= 19; z--) {
         for (int x = -1; x <= 1; x++) {
            c.put(-46 + x, 0, z, STEELS);
         }
      }
      bowl(c, -44, 13);
   }

   /** A spoon's bowl lying on the cloth: a rim of half steps round a hollow, open to the south where the handle comes in. */
   private static void bowl(FloorCanvas c, int cx, int cz) {
      for (int x = -5; x <= 5; x++) {
         for (int z = -7; z <= 6; z++) {
            double d = Math.hypot(x / 4.6, z / 6.6);
            if (d <= 1.0) {
               c.set(cx + x, -1, cz + z, d < 0.45 ? IRON : SILVER);
               if (d > 0.76) {
                  c.set(cx + x, 0, cz + z, STEELS);
               }
            }
         }
      }
   }

   private static void knifeOver(FloorCanvas c) {
      BlockState wood = Blocks.DARK_OAK_PLANKS.defaultBlockState();
      for (int z = 13; z >= -16; z--) {
         double high = z == 13 ? 2.5 : z >= 10 ? 3 : z == 9 ? 2.5 : z >= 3 ? 2 : z >= -2 ? 1.5 : z >= -7 ? 1 : 0.5;
         for (int x = -2; x <= 2; x++) {
            if (z < -12 && x < -2 + (-12 - z)) {
               continue;
            }
            boolean handle = z >= 10;
            top(c, 22 + x, z, high, handle ? (z == 10 ? Blocks.GOLD_BLOCK.defaultBlockState() : wood) : x == 2 ? IRON : STEEL, handle ? Blocks.DARK_OAK_SLAB : STEELS);
         }
      }
      // the handle rests on the board
      for (int z = 10; z <= 13; z++) {
         for (int x = 20; x <= 24; x++) {
            c.put(x, 1, z, Blocks.STRIPPED_OAK_WOOD);
         }
      }
   }

   /** Not used here: it lies along the board's north edge, blade to the west. */
   private static void knifeLies(FloorCanvas c) {
      for (int x = 20; x <= 42; x++) {
         for (int z = 5; z <= 7; z++) {
            if (x < 23 && z < 5 + (23 - x) / 2) {
               continue;
            }
            boolean handle = x > 33;
            if (handle && z == 5) {
               continue;
            }
            c.set(x, 0, z, handle ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : Blocks.SMOOTH_STONE_SLAB.defaultBlockState());
            if (x == 34) {
               c.set(x, 0, z, Blocks.GOLD_BLOCK);
            }
         }
      }
   }

   // ---------------------------------------------------------------- chairs

   private static void chair(FloorCanvas c, int side, int cz) {
      BlockState post = Blocks.STRIPPED_DARK_OAK_WOOD.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y), rail = Blocks.DARK_OAK_PLANKS.defaultBlockState();
      int x0 = side * 66;
      for (int z = -10; z <= 10; z++) {
         if (Math.abs(z) >= 8) {
            c.fill(x0, -30, cz + z, x0 + side * 2, 46, cz + z, post);
         }
         int bow = Math.abs(z) < 4 ? 1 : 0;
         for (int[] slat : new int[][] {{38, 45}, {24, 29}, {10, 15}}) {
            c.fill(x0 + side * (1 + bow), slat[0], cz + z, x0 + side * (1 + bow), slat[1] + bow, cz + z, rail);
         }
      }
      // the seat, half under the cloth
      for (int d = 0; d < 13; d++) {
         for (int z = -10; z <= 10; z++) {
            int x = x0 - side * d;
            c.put(x, -14, cz + z, Math.abs(z) == 10 || d == 12 ? Blocks.DARK_OAK_PLANKS : Blocks.RED_WOOL);
            c.put(x, -15, cz + z, Blocks.DARK_OAK_PLANKS);
         }
      }
   }

   private static void greatChair(FloorCanvas c) {
      BlockState post = Blocks.STRIPPED_DARK_OAK_WOOD.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
      int z = -80;
      for (int x = -24; x <= 24; x++) {
         int a = Math.abs(x);
         int crown = 66 + (int)Math.round(7 * Math.cos(x / 24.0 * Math.PI / 2));
         for (int y = -30; y <= crown; y++) {
            if (a >= 21) {
               if (y <= 68) {
                  c.fill(x, y, z - 1, x, y, z + 1, post);
               }
               continue;
            }
            if (y < 4) {
               continue;
            }
            boolean frame = y > crown - 7 || y < 8 || a >= 19;
            boolean stud = a == 18 || y == crown - 7 || y == 8;
            int deep = stud && !frame ? 0 : frame ? 1 : 0;
            // buttoned velvet
            boolean button = Math.floorMod(y, 10) == 0 && Math.floorMod(x + (Math.floorMod(y, 20) == 0 ? 0 : 5), 10) == 0;
            c.set(x, y, z + deep, frame ? Blocks.DARK_OAK_PLANKS.defaultBlockState()
               : stud && Math.floorMod(x + y, 2) == 0 || button ? Blocks.GOLD_BLOCK.defaultBlockState()
               : (chance(x / 2, y / 3, 7) > 0.8 ? Blocks.RED_CONCRETE_POWDER : Blocks.RED_WOOL).defaultBlockState());
            if (!frame && chance(x / 2, y / 3, 7) > 0.8) {
               c.set(x, y, z + deep, Blocks.RED_WOOL);
            }
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         ball(c, side * 22, 71, z, 2.6, Blocks.GOLD_BLOCK, Blocks.GOLD_BLOCK);
         // arms
         c.fill(side * 21, 6, z + 2, side * 24, 8, z + 12, post.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z));
         c.fill(side * 22, -30, z + 10, side * 23, 5, z + 11, post);
      }
      for (int x = -20; x <= 20; x++) {
         for (int d = 1; d <= 14; d++) {
            c.put(x, -14, z + d, Blocks.RED_WOOL);
         }
      }
   }

   // ---------------------------------------------------------------- light

   private static BlockState light(int level) {
      return Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level);
   }

   private static void glow(FloorCanvas c, int x, int y, int z, int level) {
      if (c.empty(x, y, z)) {
         c.set(x, y, z, light(level));
      }
   }

   private static void lights(FloorCanvas c) {
      for (int x = -44; x <= 44; x += 8) {
         for (int z = NEAR0 + 3; z <= NEAR1; z += 8) {
            glow(c, x, 4, z, 12);
         }
         for (int z = FAR0 + 3; z <= FAR1; z += 8) {
            glow(c, x, 4, z, 12 + (Math.abs(x) < 24 ? 2 : 0));
         }
         for (int z = NEAR1; z >= FAR0; z -= 24) {
            glow(c, x, -9, FAR1 + 4, 7);
         }
      }
      for (int x = -36; x <= -20; x += 8) {
         for (int z = 14; z <= 30; z += 8) {
            glow(c, x, 14, z, 13);
         }
      }
      // round the candle, brighter the higher
      for (int y = 8; y <= CANDLEY + 6; y += 7) {
         for (int k = 0; k < 6; k++) {
            double a = Math.PI / 3 * k + y;
            glow(c, (int)Math.round(Math.cos(a) * 9), y, CANDLEZ + (int)Math.round(Math.sin(a) * 9), Math.min(15, 10 + y / 7));
         }
      }
      for (int k = 0; k < 4; k++) {
         glow(c, 39 + new int[] {8, -8, 0, 0}[k], 26, -53 + new int[] {0, 0, 8, -8}[k], 12);
         glow(c, -38 + new int[] {8, -8, 0, 0}[k], 26, -55 + new int[] {0, 0, 8, -8}[k], 11);
         glow(c, -38 + new int[] {5, -5, 0, 0}[k], 42, -55 + new int[] {0, 0, 5, -5}[k], 11);
      }
      // the chairs catch what is left
      for (int side = -1; side <= 1; side += 2) {
         for (int z : new int[] {28, -32}) {
            for (int y = 6; y <= 46; y += 10) {
               glow(c, side * 62, y, z - 6, 9);
               glow(c, side * 62, y, z + 6, 9);
            }
         }
      }
      for (int y = 6; y <= 74; y += 11) {
         for (int x = -20; x <= 20; x += 10) {
            glow(c, x, y, -74, y > 25 && y < 65 ? 12 : 9);
         }
      }
      // under the hems a little, so that the drop reads
      for (int x = -40; x <= 40; x += 10) {
         glow(c, x, -18, FAR1 + 4, 5);
      }
      glow(c, 0, 5, 44, 12);
      glow(c, 0, 5, 50, 10);
   }

   static List<Block> stone() {
      return List.of(Blocks.SMOOTH_QUARTZ, Blocks.WHITE_CONCRETE, Blocks.BLUE_CONCRETE);
   }
}
