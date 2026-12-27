package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;

/** The ground of the Siege of Nowhere: a heath, one castle wall across it, a yard behind, and then nothing. */
final class GateC3Place {
   /** The wall's outer and inner face, the floor of its walk, and how far it runs to each side. */
   static final int OUT = -8, IN = -14, WALK = 12, END = 45;
   /** The gatehouse: half its width, its front and its back. */
   static final int GATE = 11, FRONT = -5, BACK = -17;
   /** The way through the gate is this far to each side of the middle, and this high. */
   static final int WAY = 3, ARCH = 7;
   /** Where the mound's middle lies, its foot and its head. */
   static final int MOUND = 32, FOOT = 18, HEAD = -6;
   /** The stair: from here down to there, off the middle. */
   static final int TOP = 38, LOW = 14;
   private static final GateC3Place[] BOTH = {new GateC3Place(0), new GateC3Place(1)};
   /** Which side the mound is on: -1 west, 1 east. The stair is on the other. */
   final int side;

   private GateC3Place(int arrangement) {
      this.side = arrangement == 0 ? -1 : 1;
   }

   static GateC3Place of(int arrangement) {
      return BOTH[arrangement & 1];
   }

   private static double n(int x, int y, int z) {
      return Sculpt.hash(x, y, z);
   }

   /** Soft noise, 0 to 1. */
   private static double soft(double x, double z, double s, int seed) {
      x /= s;
      z /= s;
      int i = (int)Math.floor(x), j = (int)Math.floor(z);
      double u = x - i, w = z - j;
      u = u * u * (3 - 2 * u);
      w = w * w * (3 - 2 * w);
      return (n(i, seed, j) * (1 - u) + n(i + 1, seed, j) * u) * (1 - w) + (n(i, seed, j + 1) * (1 - u) + n(i + 1, seed, j + 1) * u) * w;
   }

   private static Block pick(int x, int y, int z, Block... from) {
      return from[(int)(n(x, y, z) * from.length)];
   }

   /** How far out on the heath this is: 1 at its edge. */
   static double field(double x, double z) {
      return z < OUT ? 9 : Math.hypot(x / 50.0, (z - 10) / 41.0);
   }

   /** The same for the yard. */
   static double yard(double x, double z) {
      return z > BACK + 8 ? 9 : Math.hypot(x / 43.0, (z + 14) / 31.0);
   }

   /** The height of the mound here, in halves, or NaN beside it. */
   double mound(double x, double z) {
      double off = Math.abs(x - MOUND * this.side);
      return off > 3.6 || z > FOOT || z < OUT ? Double.NaN : rise(z);
   }

   private static double rise(double z) {
      return Math.round(WALK * 2 * Math.clamp((FOOT - z) / (FOOT - HEAD), 0.0, 1.0)) / 2.0;
   }

   /** The stair in the yard, in halves, or NaN. */
   double stair(double x, double z) {
      double along = -x * this.side;
      return z > IN - 1 + 0.5 || z < IN - 4.5 || along < LOW || along > TOP + 4 ? Double.NaN : Math.round(WALK * 2 * Math.clamp((along - LOW) / (TOP - LOW), 0.0, 1.0)) / 2.0;
   }

   // ---------------------------------------------------------------- building

   void build(FloorCanvas c) {
      this.heath(c);
      this.court(c);
      this.wall(c);
      this.gatehouse(c);
      this.lines(c);
      this.earthwork(c);
      this.steps(c);
      this.wear(c);
   }

   /** Rock under a floor at 0, hanging in teeth: {@code k} is 1 in the middle and 0 at the rim. */
   private static void hang(FloorCanvas c, int x, int z, double k, int deep) {
      int low = -3 - (int)(deep * Math.pow(Math.max(0, k), 0.7) * (0.5 + 0.6 * soft(x, z, 5, 3)) + 2 * n(x, 5, z));
      for (int y = low; y <= -3; y++) {
         double band = soft(x + y * 0.6, z - y * 0.4, 6, 21);
         c.set(x, y, z, band > 0.6 ? pick(x, y, z, Blocks.STONE, Blocks.ANDESITE, Blocks.STONE) : band > 0.3 ? pick(x, y, z, Blocks.TUFF, Blocks.STONE) : pick(x, y, z, Blocks.DEEPSLATE, Blocks.COBBLED_DEEPSLATE));
      }
      c.set(x, -2, z, y3(x, z));
   }

   private static Block y3(int x, int z) {
      return n(x, 6, z) > 0.4 ? Blocks.DIRT : Blocks.COARSE_DIRT;
   }

   private void heath(FloorCanvas c) {
      for (int x = -52; x <= 52; x++) {
         for (int z = OUT + 1; z <= 53; z++) {
            double d = field(x, z) + 0.07 * (soft(x, z, 6, 8) - 0.5);
            if (d > 1) {
               continue;
            }
            hang(c, x, z, 1 - d, 13);
            // the road from the trench to the gate, and everywhere else heath trodden to mud
            double road = Math.abs(x + 2.2 * Math.sin(z * 0.13)), mud = soft(x, z, 6, 12);
            Block top = road < 2.7 ? pick(x, 0, z, Blocks.PACKED_MUD, Blocks.COARSE_DIRT, Blocks.COBBLESTONE) : mud > 0.62 ? pick(x, 0, z, Blocks.COARSE_DIRT, Blocks.PACKED_MUD) : mud < 0.3 ? Blocks.MOSS_BLOCK : Blocks.PODZOL;
            c.set(x, -1, z, top);
            boolean open = road > 4 && z < 40 && z > FRONT + 3;
            if (open && n(x, 9, z) > 0.93) {
               c.set(x, 0, z, mud < 0.3 ? Blocks.MOSS_CARPET : Blocks.DEAD_BUSH);
            } else if (d > 0.9 && n(x, 7, z) > 0.8) {
               c.set(x, 0, z, pick(x, 1, z, Blocks.COBBLESTONE, Blocks.STONE, Blocks.MOSSY_COBBLESTONE));
            }
         }
      }
      // the trench road: two banks of earth held by planks, open to the north
      for (int s = -1; s <= 1; s += 2) {
         for (int z = 38; z <= 49; z++) {
            for (int k = 0; k < 4; k++) {
               int x = s * (6 + k), high = k == 0 ? 1 : k == 3 ? 0 : 1 + (int)(1.4 * n(x, 2, z));
               if (z == 38 && k > 0 || field(x, z) > 0.97) {
                  continue;
               }
               for (int y = 0; y <= high; y++) {
                  c.set(x, y, z, k == 0 ? z % 3 == 0 ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.SPRUCE_PLANKS : pick(x, y, z, Blocks.DIRT, Blocks.COARSE_DIRT, Blocks.PODZOL));
               }
            }
         }
         c.fill(s * 6, 2, 39, s * 6, 3, 39, Blocks.SPRUCE_FENCE);
         c.set(s * 6, 4, 39, Blocks.LANTERN);
      }
   }

   private void court(FloorCanvas c) {
      for (int x = -45; x <= 45; x++) {
         for (int z = -48; z <= OUT; z++) {
            double d = yard(x, z) + 0.05 * (soft(x, z, 5, 18) - 0.5);
            if (d > 1) {
               continue;
            }
            hang(c, x, z, 1 - d, 11);
            boolean lane = Math.abs(x) <= 2, edge = Math.abs(x) == 3, seam = Math.floorMod(x, 9) == 0 || Math.floorMod(z, 9) == 0;
            // it breaks up towards the drop
            boolean gone = d > 0.86 && soft(x, z, 3, 40) > 0.45;
            Block b = lane && z > -43 ? pick(x, 0, z, Blocks.POLISHED_DEEPSLATE, Blocks.DEEPSLATE_BRICKS, Blocks.DEEPSLATE_BRICKS) : edge && z > -43 ? Blocks.CHISELED_DEEPSLATE : gone ? pick(x, 0, z, Blocks.MOSS_BLOCK, Blocks.COARSE_DIRT) : seam ? Blocks.POLISHED_ANDESITE
               : pick(x, 0, z, Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.COBBLESTONE);
            c.set(x, -1, z, b);
            // what is left of a kerb: one can see over it and fall off beside it
            if (d > 0.945 && z < BACK - 3 && n(x, 3, z) > 0.42 && Math.abs(x) > 5) {
               c.set(x, 0, z, pick(x, 2, z, Blocks.STONE_BRICK_WALL, Blocks.MOSSY_STONE_BRICK_WALL, Blocks.STONE_BRICK_SLAB));
            }
         }
      }
      // two doorsteps of houses that are not there
      for (int s = -1; s <= 1; s += 2) {
         int x = 11 * s, z = -41;
         if (yard(x, z) < 0.95) {
            c.fill(x - 1, -1, z, x + 1, -1, z, Blocks.SMOOTH_STONE);
            c.set(x - 2, 0, z, Blocks.STRIPPED_OAK_LOG);
            c.set(x + 2, 0, z, Blocks.STRIPPED_OAK_LOG);
            c.set(x - 2, 1, z, Blocks.STRIPPED_OAK_LOG);
            if (s > 0) {
               c.set(x - 2, 2, z, Blocks.STRIPPED_OAK_LOG);
               c.set(x + 2, 1, z, Blocks.STRIPPED_OAK_LOG);
               c.set(x + 2, 2, z, Blocks.STRIPPED_OAK_LOG);
               c.fill(x - 2, 3, z, x + 2, 3, z, Blocks.STRIPPED_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
            }
         }
      }
   }

   /** The stone of the wall: larger and darker below, patched where it was struck. */
   private static Block stone(int x, int y, int z) {
      double w = soft(x, y * 1.4 + z, 4, 51);
      return y < 2 ? pick(x, y, z, Blocks.POLISHED_ANDESITE, Blocks.STONE_BRICKS, Blocks.COBBLESTONE) : w > 0.72 ? pick(x, y, z, Blocks.COBBLESTONE, Blocks.CRACKED_STONE_BRICKS) : w < 0.2 ? pick(x, y, z, Blocks.MOSSY_STONE_BRICKS, Blocks.STONE_BRICKS)
         : pick(x, y, z, Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.STONE, Blocks.CRACKED_STONE_BRICKS);
   }

   /** How high the wall still stands: at its two ends it breaks off in the air. */
   private static int high(int x, int z) {
      double out = Math.abs(x) + 2.5 * (soft(z, x, 3, 5) - 0.5);
      return out > END ? -99 : out > END - 3 ? (int)(WALK - 2 - (out - END + 3) * 3.4) : WALK - 1;
   }

   private void wall(FloorCanvas c) {
      for (int x = -END - 1; x <= END + 1; x++) {
         for (int z = IN; z <= OUT; z++) {
            int top = high(x, z);
            if (top < 0) {
               continue;
            }
            boolean ground = field(x, OUT + 1) <= 1 || yard(x, IN) <= 1;
            int low = ground ? -2 : -5 - (int)(5 * soft(x, z, 4, 61));
            for (int y = low; y <= top; y++) {
               boolean face = z == IN || z == OUT || Math.abs(x) > END - 4;
               c.set(x, y, z, y == WALK - 1 && !face ? pick(x, y, z, Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.STRIPPED_SPRUCE_WOOD) : y == WALK - 1 ? Blocks.POLISHED_ANDESITE : stone(x, y, z));
            }
            if (top < WALK - 1) {
               continue;
            }
            if (z == OUT) {
               // merlons two wide and gaps of two
               int k = Math.floorMod(x, 4);
               c.set(x, WALK, z, Blocks.STONE_BRICKS);
               if (k < 2) {
                  c.set(x, WALK + 1, z, stone(x, WALK + 1, z));
                  c.set(x, WALK + 2, z, k == 0 ? Blocks.STONE_BRICK_SLAB : Blocks.COBBLESTONE_SLAB);
               }
            } else if (z == IN) {
               c.set(x, WALK, z, Math.floorMod(x, 6) == 0 ? Blocks.POLISHED_ANDESITE : Blocks.STONE_BRICK_WALL);
               if (Math.floorMod(x, 12) == 6 && Math.abs(x) > GATE + 2) {
                  c.set(x, WALK + 1, z, Blocks.LANTERN);
               }
            }
         }
         // buttresses on the field side, a corbel under the merlons
         if (high(x, OUT) >= WALK - 1 && Math.abs(x) > GATE + 6) {
            c.put(x, WALK - 2, OUT + 1, Blocks.STONE_BRICKS);
            c.put(x, WALK - 1, OUT + 1, Blocks.POLISHED_ANDESITE);
            if (Math.floorMod(x, 9) < 2 && field(x, OUT + 2) < 0.96) {
               for (int y = -1; y < WALK - 2; y++) {
                  c.set(x, y, OUT + 1, stone(x, y, OUT + 1));
                  if (y < 7) {
                     c.set(x, y, OUT + 2, stone(x, y, OUT + 2));
                  }
               }
               c.set(x, 7, OUT + 2, Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
            } else if (Math.floorMod(x, 9) == 5) {
               // an arrow slit with light behind
               c.set(x, 6, OUT, Blocks.IRON_BARS);
               c.set(x, 5, OUT, Blocks.IRON_BARS);
               c.set(x, 6, OUT - 1, Blocks.SHROOMLIGHT);
               c.set(x, 5, OUT - 1, Blocks.SHROOMLIGHT);
            }
         }
      }
   }

   private void gatehouse(FloorCanvas c) {
      for (int x = -GATE; x <= GATE; x++) {
         for (int z = BACK; z <= FRONT; z++) {
            for (int y = -2; y < WALK; y++) {
               boolean face = Math.abs(x) == GATE || z == BACK || z == FRONT;
               c.set(x, y, z, y == WALK - 1 ? face ? Blocks.POLISHED_ANDESITE : (Math.floorDiv(x, 2) + Math.floorDiv(z, 2) & 1) == 0 ? Blocks.STONE_BRICKS : Blocks.POLISHED_ANDESITE : y == WALK - 3 && face ? Blocks.CHISELED_STONE_BRICKS : stone(x, y, z));
            }
            boolean walk = z > IN && z < OUT;
            boolean rim = z == BACK || z == FRONT || Math.abs(x) == GATE && !walk;
            if (rim) {
               c.set(x, WALK, z, Blocks.STONE_BRICKS);
               if (z != BACK && Math.floorMod(x + z, 4) < 2) {
                  c.set(x, WALK + 1, z, Blocks.STONE_BRICKS);
                  c.set(x, WALK + 2, z, Blocks.STONE_BRICK_SLAB);
               } else if (z != BACK) {
                  c.air(x, WALK + 1, z);
                  c.air(x, WALK + 2, z);
               }
            } else {
               c.clear(x, WALK, z, x, WALK + 3, z);
            }
         }
      }
      // the way through: an arch, paved like the lane
      for (int z = BACK; z <= FRONT; z++) {
         for (int x = -WAY; x <= WAY; x++) {
            int top = Math.abs(x) == WAY ? ARCH - 3 : Math.abs(x) == WAY - 1 ? ARCH - 2 : ARCH - 1;
            c.clear(x, 0, z, x, top, z);
            c.set(x, -1, z, Math.abs(x) == WAY ? Blocks.CHISELED_DEEPSLATE : pick(x, 0, z, Blocks.POLISHED_DEEPSLATE, Blocks.DEEPSLATE_BRICKS));
            c.set(x, top + 1, z, Blocks.POLISHED_DEEPSLATE);
         }
         if (z == -8 || z == -14) {
            c.set(0, ARCH - 1, z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
         }
      }
      for (int s = -1; s <= 1; s += 2) {
         for (int z : new int[] {FRONT, BACK}) {
            c.fill(s * (WAY + 1), 0, z, s * (WAY + 1), ARCH - 2, z, Blocks.POLISHED_DEEPSLATE);
            c.set(s * WAY, ARCH - 2, z, Blocks.POLISHED_DEEPSLATE);
         }
      }
      // two round towers before it, higher than all the rest
      for (int s = -1; s <= 1; s += 2) {
         int tx = s * (GATE + 1), tz = -3;
         for (int x = tx - 6; x <= tx + 6; x++) {
            for (int z = tz - 5; z <= tz + 6; z++) {
               double d = Math.hypot(x - tx, z - tz);
               if (z <= OUT || Math.abs(x) <= WAY + 1) {
                  continue;
               }
               double wide = 4.6;
               for (int y = -2; y <= 22; y++) {
                  double r = y < 3 ? wide + 0.7 : y > 17 ? wide + 0.9 : wide;
                  boolean shell = d <= r && d > r - 1.35;
                  if (y > 19 ? shell && (y == 20 || Math.floorMod((int)Math.round(Math.atan2(x - tx, z - tz) * 5), 3) != 0) : d <= r) {
                     c.set(x, y, z, y == 18 || y == 9 ? Blocks.POLISHED_ANDESITE : stone(x, y, z));
                  }
               }
            }
         }
         for (int y : new int[] {5, 13}) {
            c.set(tx, y, tz + 4, Blocks.IRON_BARS);
            c.set(tx, y + 1, tz + 4, Blocks.IRON_BARS);
            c.set(tx, y, tz + 3, Blocks.SHROOMLIGHT);
            c.set(tx, y + 1, tz + 3, Blocks.SHROOMLIGHT);
         }
         c.set(tx, 20, tz, Sculpt.UNSEEN);
      }
      for (int x = -GATE + 2; x <= GATE - 2; x += 3 * GATE - 15) {
         c.set(x, WALK, BACK + 1, Blocks.POLISHED_ANDESITE);
         c.set(x, WALK + 1, BACK + 1, Blocks.LANTERN);
      }
   }

   /** The besiegers' lines: tents in the west, the great slings' ground in the east, stakes before both. */
   private void lines(FloorCanvas c) {
      int[][] tents = {{-40, 24, 0}, {-37, 34, 1}, {-27, 41, 0}, {-14, 34, 2}, {-43, 13, 1}};
      for (int[] t : tents) {
         tent(c, t[0], t[1], t[2] == 1 ? Blocks.GRAY_WOOL : t[2] == 2 ? Blocks.WHITE_WOOL : Blocks.RED_WOOL, t[2] == 1 ? Blocks.LIGHT_GRAY_WOOL : t[2] == 2 ? Blocks.LIGHT_GRAY_WOOL : Blocks.BROWN_WOOL);
      }
      for (int s = -1; s <= 1; s += 2) {
         for (int x = 9; x <= 22; x += 2) {
            if (n(x * s, 4, 1) > 0.25) {
               int z = 12 + (int)(2 * n(x * s, 5, 1));
               c.set(x * s, 0, z, Blocks.STRIPPED_SPRUCE_LOG);
               c.set(x * s, 1, z, Blocks.SPRUCE_FENCE);
               c.set(x * s, 0, z - 1, Blocks.SPRUCE_FENCE);
            }
         }
      }
      // stones ready for the slings, crates and kegs
      for (int[] p : new int[][] {{41, 26}, {36, 38}, {22, 37}}) {
         for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
               c.set(p[0] + dx, 0, p[1] + dz, pick(p[0] + dx, 0, p[1] + dz, Blocks.COBBLESTONE, Blocks.ANDESITE, Blocks.STONE));
            }
         }
         c.set(p[0], 1, p[1], Blocks.COBBLESTONE);
      }
      for (int[] p : new int[][] {{-20, 38}, {-34, 26}, {19, 39}, {31, 41}}) {
         c.set(p[0], 0, p[1], Blocks.BARREL);
         c.set(p[0] + 1, 0, p[1], Blocks.BARREL);
         c.set(p[0], 1, p[1], n(p[0], 1, 1) > 0.5 ? Blocks.LANTERN : Blocks.BARREL);
         c.set(p[0], 0, p[1] + 1, Blocks.HAY_BLOCK);
      }
      // what the great slings stand on cannot be walked through
      for (int[] p : SLINGS) {
         for (int s = -1; s <= 1; s += 2) {
            c.fill(p[0] + s, 0, p[1] - 2, p[0] + s, 1, p[1] + 2, Sculpt.WALL);
         }
         c.fill(p[0], 0, p[1], p[0], 1, p[1], Sculpt.WALL);
      }
      for (int s = -1; s <= 1; s += 2) {
         c.fill(POT_X * s, 0, POT_Z, POT_X * s, 1, POT_Z, Sculpt.WALL);
      }
      // light where the carved fires stand
      for (double[] f : FIRES) {
         c.set((int)f[0], 2, (int)f[1], Sculpt.UNSEEN);
      }
   }

   static final int[][] SLINGS = {{37, 30}, {13, 35}};
   /** The two gallows with oil in the yard. */
   static final int POT_X = 15, POT_Z = -26;

   /** Watch fires on the field and in the yard. */
   static final double[][] FIRES = {{-29, 33}, {-19, 22}, {19, 22}, {29, 32}, {-31, -27}, {31, -27}};

   private static void tent(FloorCanvas c, int x, int z, Block one, Block two) {
      for (int dz = -3; dz <= 3; dz++) {
         for (int dx = -3; dx <= 3; dx++) {
            int y = 3 - Math.abs(dx);
            Block b = Math.floorMod(dz, 3) == 0 ? two : one;
            c.set(x + dx, y, z + dz, b);
            if (y > 0 && Math.abs(dx) == 3) {
               c.set(x + dx, y - 1, z + dz, b);
            }
            if (dz == -3) {
               // closed at the back
               for (int k = 0; k < y; k++) {
                  c.set(x + dx, k, z + dz, two);
               }
            }
         }
      }
      c.set(x, 4, z + 3, Blocks.SPRUCE_FENCE);
      c.set(x, 4, z - 3, Blocks.SPRUCE_FENCE);
      c.set(x, 2, z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
   }

   /** The mound: earth, wicker and planks, thrown up against the wall until it could be walked. */
   private void earthwork(FloorCanvas c) {
      int mid = MOUND * this.side;
      for (int z = OUT; z <= FOOT + 1; z++) {
         double h = rise(z);
         int y = (int)Math.floor(h);
         for (int dx = -11; dx <= 11; dx++) {
            int x = mid + dx, off = Math.abs(dx);
            if (off <= 3) {
               for (int k = 0; k < y; k++) {
                  if (z > OUT || k >= WALK - 1) {
                     c.set(x, k, z, k == y - 1 ? Math.floorMod(z, 4) == 0 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.SPRUCE_PLANKS : Blocks.DIRT);
                  }
               }
               if (h > y) {
                  c.set(x, y, z, Blocks.SPRUCE_SLAB);
               } else {
                  c.air(x, y, z);
               }
               c.clear(x, h > y ? y + 1 : y, z, x, y + 5, z);
            } else if (z > OUT) {
               double top = h - (off - 3) * 1.35 - 1.6 * n(x, 3, z);
               for (int k = 0; k < top && field(x, z) < 0.99; k++) {
                  c.set(x, k, z, pick(x, k, z, Blocks.DIRT, Blocks.COARSE_DIRT, Blocks.PODZOL, Blocks.ROOTED_DIRT));
               }
               if (off == 4 && h > 1 && Math.floorMod(z, 5) == 0) {
                  c.set(x, y, z, Blocks.STRIPPED_SPRUCE_LOG);
                  c.set(x, y + 1, z, Blocks.SPRUCE_FENCE);
                  if (Math.floorMod(z, 10) == 0) {
                     c.set(x, y + 2, z, Blocks.LANTERN);
                  }
               }
            }
         }
      }
   }

   /** The stair down into the yard, on arches along the inner face. */
   private void steps(FloorCanvas c) {
      for (int along = LOW; along <= TOP + 4; along++) {
         int x = -along * this.side;
         for (int z = IN - 1; z >= IN - 4; z--) {
            double h = this.stair(x, z);
            int y = (int)Math.floor(h);
            boolean arch = Math.floorMod(along, 7) > 1 && y > 4 && along < TOP;
            for (int k = arch ? y - 3 : 0; k < y; k++) {
               c.set(x, k, z, k == y - 1 ? Blocks.STONE_BRICKS : stone(x, k, z));
            }
            if (yard(x, z) > 1 && y > 0) {
               for (int k = -4; k < y; k++) {
                  c.set(x, k, z, stone(x, k, z));
               }
            }
            if (h > y) {
               c.set(x, y, z, Blocks.STONE_BRICK_SLAB);
            }
            c.clear(x, h > y ? y + 1 : y, z, x, y + 5, z);
         }
         double h = this.stair(x, IN - 4);
         int y = (int)Math.ceil(h);
         if (y > 1) {
            c.set(x, y - 1, IN - 5, Blocks.STONE_BRICKS);
            c.set(x, y, IN - 5, Blocks.STONE_BRICK_WALL);
         }
         if (along >= TOP) {
            // off the walk and on to the landing
            c.clear(x, WALK, IN, x, WALK + 3, IN);
         }
         if (along == TOP + 4) {
            for (int z = IN - 1; z >= IN - 4; z--) {
               c.set(x, WALK, z, Blocks.STONE_BRICK_WALL);
            }
         }
      }
   }

   /** The hidden table's end of the wall, and where stones have struck. */
   private void wear(FloorCanvas c) {
      for (int[] p : new int[][] {{-22, 8}, {23, 5}, {17, 9}, {-41, 7}, {40, 4}}) {
         for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
               if (Math.hypot(dx, dy) < 1.6 + n(dx + p[0], dy, 3) && !c.empty(p[0] + dx, p[1] + dy, OUT) && Math.abs(p[0] + dx - MOUND * this.side) > 5) {
                  c.air(p[0] + dx, p[1] + dy, OUT);
                  c.set(p[0] + dx, p[1] + dy, OUT - 1, pick(p[0] + dx, dy, 7, Blocks.COBBLESTONE, Blocks.ANDESITE, Blocks.TUFF));
               }
            }
         }
      }
   }

   /** The table laid for two: on the wall's walk, beyond the mound, where no way leads on. */
   double[] table() {
      return new double[] {40.5 * this.side, WALK, -11};
   }

   /** What bars the way through the gate while its grille is down. */
   static List<BlockPos> grille() {
      List<BlockPos> all = new ArrayList<>();
      for (int x = -WAY; x <= WAY; x++) {
         for (int y = 0; y < ARCH; y++) {
            all.add(new BlockPos(x, y, -11));
         }
      }
      return all;
   }
}
