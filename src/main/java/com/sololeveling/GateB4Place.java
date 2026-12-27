package com.sololeveling;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/** The ground of Thornkeep: a lawn, a curtain wall, a court, the hall where they still sit, and the rose court before the keep; briars all round. */
final class GateB4Place {
   /** The curtain wall's south and north face. */
   static final int FRONT = 27, INNER = 24;
   /** The hall inside: this far to each side, from here to there, and as high to the eaves. */
   static final int WIDE = 26, SOUTH = -2, NORTH = -27, EAVES = 13;
   /** Doors of hall and gatehouse are this far to each side of the middle, and so high. */
   static final int DOOR = 3, LINTEL = 8;
   /** The rose court: its middle and how far its paving runs. */
   static final int HEART = -45, COURT = 19;
   /** The tables: off the middle, from here to there. */
   static final int BOARD = 12, BOARD0 = -22, BOARD1 = -6;
   /** The keep's front. */
   static final int KEEP = -60;
   private static final GateB4Place[] BOTH = {new GateB4Place(0), new GateB4Place(1)};

   /** The great briars: thickness at the root, then the points they run through. Block places at their feet cannot be walked through. */
   static final double[][][] BRIARS = {
      {{3.4}, {-27, -2, 33}, {-23, 9, 32}, {-16, 18, 31}, {-7, 20, 31}, {-4, 14, 31.5}, {-9, 10, 32}, {-20, 12, 31}, {-34, 15, 30}, {-48, 20, 28}},
      {{3.0}, {25, -2, 33}, {21, 8, 32}, {14, 17, 31}, {6, 15, 31}, {10, 9, 32}, {24, 12, 31}, {38, 18, 30}, {48, 10, 29}},
      {{4.2}, {-35, -2, 4}, {-31, 12, 3}, {-18, 24, -3}, {0, 31, -11}, {15, 28, -18}, {29, 16, -27}, {32, 6, -36}, {31, -1, -40}},
      {{3.6}, {27, -2, -54}, {20, 10, -54}, {6, 17, -56}, {-10, 23, -57}, {-24, 33, -60}, {-15, 43, -55}, {3, 41, -56}, {20, 48, -59}, {27, 44, -62}},
      {{2.4}, {-49, -2, 7}, {-43, 8, 8}, {-33, 10, 12}, {-25, 6, 15}, {-22, -1, 17}},
      {{2.2}, {47, -2, 16}, {40, 8, 13}, {31, 9, 9}, {24, 5, 6}, {21, -1, 5}},
      {{1.5}, {29, 9, -7}, {20, 8.6, -8}, {11, 11, -11}, {0, 11.6, -14}, {-11, 10.6, -17}, {-21, 8.6, -20}, {-29, 7, -21}},
      {{2.6}, {-44, -1, 46}, {-34, 6, 44}, {-23, 4, 42}, {-16, -1, 40}},
      {{2.6}, {45, -1, 42}, {34, 7, 45}, {24, 4, 47}, {17, -1, 46}},
      {{2.2}, {-36, -1, -38}, {-29, 7, -39}, {-24, 5, -46}, {-28, -1, -52}}};

   /** Which side the kitchen is on: 1 east, -1 west. The rose garden is on the other. */
   final int side;

   private GateB4Place(int arrangement) {
      this.side = arrangement == 0 ? 1 : -1;
   }

   static GateB4Place of(int arrangement) {
      return BOTH[arrangement & 1];
   }

   /** The kitchen's middle. */
   double[] kitchen() {
      return new double[] {40 * this.side, -15};
   }

   /** The turret in the garden, and what stands in it. */
   double[] turret() {
      return new double[] {-46 * this.side, -20};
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

   private static BlockState leaf(int x, int y, int z) {
      double k = n(x, y + 40, z);
      return (k > 0.5 ? Blocks.AZALEA_LEAVES : k > 0.2 ? Blocks.SPRUCE_LEAVES : Blocks.DARK_OAK_LEAVES).defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
   }

   /** How far out this is: 1 at the end of the place. */
   static double edge(double x, double z) {
      return Math.hypot(x / 61.0, (z + 3) / 63.0);
   }

   // ---------------------------------------------------------------- building

   void build(FloorCanvas c) {
      this.ground(c);
      this.curtain(c);
      this.hall(c);
      this.wings(c);
      this.kitchen(c);
      this.garden(c);
      this.keep(c);
      this.rim(c);
      this.feet(c);
   }

   private void ground(FloorCanvas c) {
      for (int x = -64; x <= 64; x++) {
         for (int z = -70; z <= 64; z++) {
            double d = edge(x, z);
            if (d > 1.05) {
               continue;
            }
            c.set(x, -3, z, n(x, 3, z) > 0.5 ? Blocks.STONE : Blocks.COBBLED_DEEPSLATE);
            c.set(x, -2, z, Blocks.DIRT);
            double wear = soft(x, z, 6, 12), off = Math.abs(x + 1.6 * Math.sin(z * 0.15) * (z > FRONT + 4 ? 1 : 0));
            boolean way = off < 3.4 - 0.7 * n(x, 8, z) && z > SOUTH, court = z > SOUTH && z < INNER;
            Block top = wear > 0.66 ? pick(x, 0, z, Blocks.PODZOL, Blocks.ROOTED_DIRT) : wear < 0.25 ? pick(x, 0, z, Blocks.MOSS_BLOCK, Blocks.PODZOL) : Blocks.MOSS_BLOCK;
            if (way) {
               top = pick(x, 0, z, Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE, Blocks.PACKED_MUD, Blocks.STONE_BRICKS);
            } else if (court && soft(x, z, 5, 33) > 0.4) {
               top = pick(x, 0, z, Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.MOSSY_COBBLESTONE);
            }
            c.set(x, -1, z, top);
            if (!way && top == Blocks.MOSS_BLOCK && d < 0.93 && n(x, 9, z) > 0.72) {
               c.set(x, 0, z, n(x, 10, z) > 0.55 ? Blocks.MOSS_CARPET : n(x, 10, z) > 0.2 ? Blocks.FERN : Blocks.AZALEA);
               if (n(x, 10, z) <= 0.2 && n(x, 11, z) > 0.12) {
                  c.air(x, 0, z);
               }
            }
         }
      }
      // yews along the drive, that nobody has clipped
      for (int s = -1; s <= 1; s += 2) {
         for (int z = 34; z <= 52; z += 9) {
            int x = 9 * s;
            c.set(x, 0, z, Blocks.SPRUCE_LOG);
            for (int dx = -2; dx <= 2; dx++) {
               for (int dz = -2; dz <= 2; dz++) {
                  for (int y = 1; y <= 6; y++) {
                     if (Math.hypot(dx, dz) < 2.5 - 0.36 * y + 0.5 * n(x + dx, y, z + dz)) {
                        c.set(x + dx, y, z + dz, leaf(x + dx, y, z + dz));
                     }
                  }
               }
            }
         }
      }
      c.clear(-4, 0, 40, 4, 2, 56);
      // the rose court: rings of old paving round a rose
      for (int x = -COURT; x <= COURT; x++) {
         for (int z = -COURT; z <= COURT; z++) {
            double r = Math.hypot(x, z);
            if (r > COURT + 0.3) {
               continue;
            }
            double petal = Math.abs(Math.cos(Math.atan2(z, x) * 2.5)) * 6 + 3;
            Block b = r > COURT - 1 ? Blocks.CHISELED_STONE_BRICKS : Math.abs(r - 13) < 0.6 ? Blocks.POLISHED_GRANITE : r < petal ? pick(x, 1, z, Blocks.PINK_TERRACOTTA, Blocks.PINK_TERRACOTTA, Blocks.GRANITE)
               : r > 13 && soft(x + 90, z, 4, 71) > 0.66 ? Blocks.MOSS_BLOCK : pick(x, 0, z, Blocks.SMOOTH_STONE, Blocks.ANDESITE, Blocks.POLISHED_ANDESITE);
            c.set(x, -1, z + HEART, r < 1.6 ? Blocks.CHISELED_STONE_BRICKS : b);
            c.air(x, 0, z + HEART);
         }
      }
      c.fill(-DOOR, -1, NORTH - 6, DOOR, -1, NORTH, Blocks.POLISHED_ANDESITE);
      c.clear(-DOOR, 0, NORTH - 6, DOOR, 0, NORTH - 3);
   }

   /** Old stone, green where the wet runs down. */
   private static Block stone(int x, int y, int z) {
      double w = soft(x + z * 0.7, y * 1.6 + 60, 5, 51);
      return w > 0.62 ? pick(x, y, z, Blocks.MOSSY_STONE_BRICKS, Blocks.MOSSY_COBBLESTONE, Blocks.MOSSY_STONE_BRICKS) : y < 1 ? pick(x, y, z, Blocks.COBBLESTONE, Blocks.STONE_BRICKS, Blocks.ANDESITE)
         : pick(x, y, z, Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.STONE);
   }

   /** A wall between these, hollow if it is thicker than three; merlons if it is open above. */
   private static void wall(FloorCanvas c, int x0, int x1, int z0, int z1, int high, boolean merlons) {
      for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) {
         for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) {
            if (edge(x, z) > 1.04) {
               continue;
            }
            for (int y = -2; y < high; y++) {
               c.set(x, y, z, y == high - 1 ? Blocks.POLISHED_ANDESITE : stone(x, y, z));
            }
            boolean out = z == Math.min(z0, z1) || z == Math.max(z0, z1);
            if (merlons && out && Math.floorMod(x, 4) < 2) {
               c.set(x, high, z, stone(x, high, z));
               c.set(x, high + 1, z, Blocks.STONE_BRICK_SLAB);
            }
         }
      }
   }

   private static void tower(FloorCanvas c, int cx, int cz, double r, int high, int cone, boolean lit) {
      for (int x = (int)-r - 3; x <= r + 3; x++) {
         for (int z = (int)-r - 3; z <= r + 3; z++) {
            double d = Math.hypot(x, z);
            for (int y = -2; y <= high; y++) {
               double w = y < 2 ? r + 0.8 : y >= high - 2 ? r + 1.1 : r;
               if (d <= w && (d > w - 1.6 || y == high || y == 0)) {
                  c.set(cx + x, y, cz + z, y == high - 3 || y == high / 2 ? Blocks.POLISHED_ANDESITE : stone(cx + x, y, cz + z));
               }
            }
            for (int y = 0; y <= cone; y++) {
               double w = (r + 1.9) * (1 - y / (cone + 0.6));
               if (d <= w && d > w - 1.7) {
                  c.set(cx + x, high + 1 + y, cz + z, n(cx + x, y, cz + z) > 0.8 ? Blocks.COBBLED_DEEPSLATE : Blocks.DEEPSLATE_TILES);
               }
            }
         }
      }
      c.set(cx, high + cone + 2, cz, Blocks.LIGHTNING_ROD);
      if (lit) {
         for (int y : new int[] {high / 2 + 2, high - 6}) {
            window(c, cx, y, cz + (int)Math.round(r), 0);
         }
      }
   }

   /** Two high, one wide, warm behind: {@code way} 0 faces south, 1 north. */
   private static void window(FloorCanvas c, int x, int y, int z, int way) {
      for (int k = 0; k < 2; k++) {
         c.set(x, y + k, z, Blocks.YELLOW_STAINED_GLASS_PANE);
         c.set(x, y + k, z + (way == 0 ? -1 : 1), Blocks.SHROOMLIGHT);
      }
   }

   private static void arch(FloorCanvas c, int z0, int z1, int half, int high, Block floor) {
      for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) {
         for (int x = -half; x <= half; x++) {
            int top = Math.abs(x) == half ? high - 3 : Math.abs(x) == half - 1 ? high - 2 : high - 1;
            c.clear(x, 0, z, x, top, z);
            c.set(x, -1, z, floor);
            c.set(x, top + 1, z, Blocks.POLISHED_ANDESITE);
         }
      }
   }

   private void curtain(FloorCanvas c) {
      wall(c, -60, 60, INNER, FRONT, 9, true);
      for (int s = -1; s <= 1; s += 2) {
         tower(c, 9 * s, 26, 4, 14, 9, true);
         tower(c, 41 * s, 25, 5, 16, 10, true);
      }
      for (int x = -5; x <= 5; x++) {
         for (int z = INNER - 1; z <= FRONT + 1; z++) {
            for (int y = -2; y < 12; y++) {
               c.set(x, y, z, y == 10 ? Blocks.POLISHED_ANDESITE : stone(x, y, z));
            }
            if ((z == INNER - 1 || z == FRONT + 1) && Math.floorMod(x, 3) != 1) {
               c.set(x, 12, z, Blocks.STONE_BRICKS);
            }
         }
      }
      arch(c, INNER - 1, FRONT + 1, DOOR, LINTEL - 1, Blocks.COBBLESTONE);
      // the portcullis hangs where it was drawn up
      for (int x = -DOOR + 1; x < DOOR; x++) {
         c.set(x, LINTEL - 2 - (Math.abs(x) == DOOR - 1 ? 1 : 0), FRONT, Blocks.IRON_BARS);
      }
      c.set(0, LINTEL - 2, INNER, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
   }

   private void hall(FloorCanvas c) {
      int s0 = SOUTH + 1, s1 = SOUTH + 2, n0 = NORTH - 2, n1 = NORTH - 1, w = WIDE + 2;
      for (int x = -w; x <= w; x++) {
         for (int z = n0; z <= s1; z++) {
            boolean shell = Math.abs(x) > WIDE || z >= s0 || z <= n1;
            boolean aisle = Math.abs(x) <= 3;
            c.clear(x, 0, z, x, 1, z);
            c.set(x, -1, z, aisle ? Math.abs(x) == 3 ? Blocks.POLISHED_GRANITE : pick(x, 0, z, Blocks.PINK_TERRACOTTA, Blocks.TERRACOTTA) : (Math.floorDiv(x, 2) + Math.floorDiv(z, 2) & 1) == 0 ? Blocks.POLISHED_ANDESITE : Blocks.STONE_BRICKS);
            if (shell) {
               for (int y = -1; y < EAVES; y++) {
                  c.set(x, y, z, y == EAVES - 1 ? Blocks.POLISHED_ANDESITE : stone(x, y, z));
               }
            }
         }
      }
      // the roof: steep, slate, its ridge from west to east
      int middle = (s1 + n0) / 2, half = s1 - middle + 2;
      for (int x = -w - 1; x <= w + 1; x++) {
         for (int k = 0; k <= half; k++) {
            int y = EAVES + k;
            for (int s = -1; s <= 1; s += 2) {
               int z = middle + s * (half - k);
               c.set(x, y - 1, z, Blocks.DEEPSLATE_TILES);
               c.set(x, y, z, n(x, y, z) > 0.86 ? Blocks.MOSSY_COBBLESTONE : pick(x, y, z, Blocks.DEEPSLATE_TILES, Blocks.DEEPSLATE_TILES, Blocks.CRACKED_DEEPSLATE_TILES));
            }
            if (Math.abs(x) == w || Math.abs(x) == w - 1) {
               for (int z = middle - (half - k) + 1; z < middle + (half - k); z++) {
                  c.set(x, y, z, stone(x, y, z));
               }
            }
         }
      }
      // beams, posts and what light there is
      for (int x = -20; x <= 20; x += 10) {
         for (int z = NORTH; z <= SOUTH; z++) {
            c.set(x, EAVES - 1, z, Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z));
         }
         if (Math.abs(x) == 20) {
            for (int z : new int[] {-6, -14, -22}) {
               c.fill(x, 0, z, x, EAVES - 2, z, Blocks.STRIPPED_DARK_OAK_LOG);
               c.set(x, 0, z, Blocks.POLISHED_ANDESITE);
               c.set(x - Integer.signum(x), 6, z, Blocks.LANTERN);
               c.set(x - Integer.signum(x), 5, z, Blocks.DARK_OAK_FENCE);
            }
         }
      }
      for (int x : new int[] {-12, 0, 12}) {
         c.set(x, 7, -9, Sculpt.UNSEEN);
         c.set(x, 7, -19, Sculpt.UNSEEN);
      }
      // tall windows to the court and to the roses
      for (int k = 0; k < 2; k++) {
         int face = k == 0 ? s1 : n0, in = k == 0 ? s0 : n1;
         for (int x = -23; x <= 23; x++) {
            int m = Math.floorMod(x + 23, 6);
            if (Math.abs(x) < 7 || m > 1) {
               continue;
            }
            for (int y = 3; y <= 9; y++) {
               c.set(x, y, face, y == 6 ? Blocks.POLISHED_ANDESITE : y > 7 ? Blocks.PINK_STAINED_GLASS : m == 0 ? Blocks.YELLOW_STAINED_GLASS : Blocks.ORANGE_STAINED_GLASS);
               c.air(x, y, in);
            }
            c.set(x, 3, in, Sculpt.UNSEEN);
         }
      }
      arch(c, s0, s1 + 1, DOOR, LINTEL, Blocks.POLISHED_GRANITE);
      arch(c, n0 - 1, n1, DOOR, LINTEL, Blocks.POLISHED_GRANITE);
      for (int s = -1; s <= 1; s += 2) {
         // a porch post beside each door, a lantern on it
         for (int z : new int[] {s1 + 1, n0 - 1}) {
            c.fill(s * (DOOR + 1), 0, z, s * (DOOR + 1), LINTEL, z, Blocks.POLISHED_ANDESITE);
            c.set(s * (DOOR + 2), 4, z, Blocks.STONE_BRICK_WALL);
            c.set(s * (DOOR + 2), 5, z, Blocks.LANTERN);
         }
         // hearths in the two ends, gone to embers
         int x = s * (WIDE + 1);
         if (s != this.side) {
            c.clear(x, 0, -16, x, 3, -12);
            c.fill(x + s, 0, -16, x + s, 3, -12, Blocks.BLACKSTONE);
            for (int z = -16; z <= -12; z++) {
               c.set(x, -1, z, Blocks.MAGMA_BLOCK);
               c.set(x, 4, z, Blocks.POLISHED_BLACKSTONE);
            }
            c.fill(x, 0, -16, x, 0, -12, Sculpt.WALL);
            c.set(x, 1, -14, Sculpt.UNSEEN);
         }
         // the tables: carved, so only their room is taken here
         c.fill(s * BOARD - 1, 0, BOARD0, s * BOARD + 1, 1, BOARD1, Sculpt.WALL);
      }
   }

   /** The walls that part the court from what lies north of it. */
   private void wings(FloorCanvas c) {
      for (int s = -1; s <= 1; s += 2) {
         wall(c, s * 29, s * 60, -6, -4, 8, true);
         wall(c, s * 29, s * 60, -29, -27, 8, true);
      }
   }

   private void kitchen(FloorCanvas c) {
      int s = this.side;
      for (int k = 29; k <= 51; k++) {
         for (int z = -28; z <= -4; z++) {
            int x = k * s;
            boolean shell = k < 31 || k > 49 || z > -7 || z < -26;
            c.clear(x, 0, z, x, 9, z);
            c.set(x, -1, z, (x + z & 1) == 0 ? Blocks.BRICKS : pick(x, 0, z, Blocks.TERRACOTTA, Blocks.GRANITE));
            if (shell) {
               for (int y = -1; y < 7; y++) {
                  c.set(x, y, z, stone(x, y, z));
               }
            }
            // a low roof, green with age
            int up = Math.min(z + 28, -4 - z) / 2;
            c.set(x, 7 + Math.min(up, 4), z, n(x, 5, z) > 0.6 ? Blocks.MOSSY_COBBLESTONE : Blocks.DEEPSLATE_TILES);
            if (up < 5 && (k == 29 || k == 51)) {
               for (int y = 7; y < 7 + up; y++) {
                  c.set(x, y, z, stone(x, y, z));
               }
            }
         }
      }
      // from the court, and from the hall
      c.clear(38 * s, 0, -6, 42 * s, 4, -4);
      c.fill(37 * s, 5, -4, 43 * s, 5, -4, Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
      c.clear(27 * s, 0, -16, 30 * s, 3, -13);
      c.fill(27 * s, -1, -16, 30 * s, -1, -13, Blocks.BRICKS);
      // the great hearth in the far wall
      for (int z = -20; z <= -12; z++) {
         c.fill(49 * s, 0, z, 50 * s, 6, z, Blocks.BRICKS);
         if (z > -20 && z < -12) {
            c.clear(49 * s, 0, z, 49 * s, 3, z);
            c.set(49 * s, -1, z, Blocks.MAGMA_BLOCK);
            c.set(49 * s, 0, z, Sculpt.WALL);
         }
      }
      c.fill(49 * s, 7, -18, 50 * s, 15, -14, Blocks.BRICKS);
      c.set(49 * s, 1, -16, Sculpt.UNSEEN);
      // blocks, barrels and shelves
      for (int z = -24; z <= -20; z++) {
         c.set(32 * s, 0, z, Blocks.BARREL);
         if (n(z, 1, 1) > 0.4) {
            c.set(32 * s, 1, z, pick(z, 0, 2, Blocks.BARREL, Blocks.PUMPKIN, Blocks.HAY_BLOCK));
         }
      }
      c.fill(37 * s, 0, -25, 44 * s, 0, -25, Blocks.SMOKER);
      c.set(40 * s, 1, -25, Blocks.CAKE);
      c.set(43 * s, 1, -25, Blocks.LANTERN);
      c.fill(39 * s, 0, -12, 42 * s, 0, -12, Blocks.STRIPPED_OAK_WOOD);
      c.set(39 * s, 1, -12, Blocks.CAKE);
      for (int[] p : new int[][] {{35, -10}, {45, -10}, {35, -21}, {44, -20}}) {
         c.set(p[0] * s, 6, p[1], Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
         for (int y = 7; y < 11 && c.empty(p[0] * s, y, p[1]); y++) {
            c.set(p[0] * s, y, p[1], Blocks.CHAIN);
         }
      }
   }

   private void garden(FloorCanvas c) {
      int s = -this.side;
      c.clear(38 * s, 0, -6, 41 * s, 3, -4);
      // rows of roses, with ways between them
      for (int k = 33; k <= 50; k += 4) {
         for (int z = -24; z <= -9; z++) {
            int x = k * s;
            if (Math.hypot(x - 46 * s, z + 20) < 5.5 || Math.floorMod(z + k, 8) < 3 || edge(x, z) > 0.92) {
               c.air(x, 0, z);
               continue;
            }
            for (int y = 0; y < 2; y++) {
               c.set(x, y, z, n(x, y, z) > 0.72 ? Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true) : leaf(x, y, z));
            }
         }
      }
      // a turret that is on no plan
      int tx = 46 * s, tz = -20;
      tower(c, tx, tz, 3.4, 7, 6, false);
      c.clear(tx - 1, 0, tz - 1, tx + 1, 5, tz + 1);
      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            if (Math.hypot(dx, dz) < 2.3) {
               c.clear(tx + dx, 0, tz + dz, tx + dx, 5, tz + dz);
               c.set(tx + dx, -1, tz + dz, Blocks.DARK_OAK_PLANKS);
            }
         }
      }
      c.clear(tx, 0, tz + 2, tx, 2, tz + 5);
      c.set(tx, 5, tz, Sculpt.UNSEEN);
      c.set(tx + 1, 4, tz - 1, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
   }

   private void keep(FloorCanvas c) {
      for (int x = -17; x <= 17; x++) {
         for (int z = KEEP - 7; z <= KEEP; z++) {
            boolean shell = Math.abs(x) > 15 || z > KEEP - 2;
            for (int y = -2; y <= 30; y++) {
               if (shell || y == 30) {
                  c.set(x, y, z, y == 12 || y == 24 || y == 29 ? Blocks.POLISHED_ANDESITE : stone(x, y, z));
               }
            }
            if (z == KEEP && Math.floorMod(x, 3) != 0) {
               c.set(x, 31, z, Blocks.STONE_BRICKS);
            }
         }
      }
      for (int k = 0; k <= 8; k++) {
         c.fill(-14 + k, 31 + k, KEEP - 7 + k / 2, 14 - k, 31 + k, KEEP - 1 - k / 3, Blocks.DEEPSLATE_TILES);
      }
      for (int s = -1; s <= 1; s += 2) {
         tower(c, 18 * s, KEEP - 1, 4.4, 35, 12, true);
      }
      // all dark but one: up there somebody left a candle
      for (int y : new int[] {8, 16, 26}) {
         for (int x : new int[] {-9, 0, 9}) {
            for (int k = 0; k < 3; k++) {
               boolean lit = y == 26 && x == 0;
               c.set(x, y + k, KEEP, lit ? Blocks.YELLOW_STAINED_GLASS : Blocks.GRAY_STAINED_GLASS);
               c.set(x + 1, y + k, KEEP, lit ? Blocks.YELLOW_STAINED_GLASS : Blocks.GRAY_STAINED_GLASS);
               c.set(x, y + k, KEEP - 1, lit ? Blocks.SHROOMLIGHT : Blocks.BLACK_CONCRETE);
               c.set(x + 1, y + k, KEEP - 1, lit ? Blocks.SHROOMLIGHT : Blocks.BLACK_CONCRETE);
            }
         }
      }
      // its door has been shut for longer than anything here
      for (int x = -3; x <= 3; x++) {
         for (int y = 0; y < 6 - Math.max(0, Math.abs(x) - 1); y++) {
            c.set(x, y, KEEP, Math.abs(x) == 3 ? Blocks.POLISHED_ANDESITE : Blocks.DARK_OAK_PLANKS);
         }
      }
      c.fill(-3, 0, KEEP + 1, 3, 0, KEEP + 1, Blocks.STONE_BRICK_SLAB);
   }

   /** What closed round it all: a wood of thorns with no way through. */
   private void rim(FloorCanvas c) {
      for (int x = -65; x <= 65; x++) {
         for (int z = -70; z <= 65; z++) {
            double d = edge(x, z) + 0.03 * (soft(x, z, 5, 91) - 0.5);
            if (d < 0.955 || d > 1.045) {
               continue;
            }
            int high = 6 + (int)(9 * soft(x, z, 7, 92) * Math.min(1, (d - 0.94) * 20));
            for (int y = 0; y <= high; y++) {
               if (!c.empty(x, y, z)) {
                  continue;
               }
               double k = n(x, y, z);
               if (d > 0.975 && d < 1.02 || k > 0.3) {
                  c.set(x, y, z, k > 0.86 ? Blocks.MANGROVE_ROOTS.defaultBlockState() : k < 0.08 ? Blocks.STRIPPED_MANGROVE_LOG.defaultBlockState() : leaf(x, y, z));
               } else {
                  c.set(x, y, z, Sculpt.WALL);
               }
            }
            if (d > 0.975 && d < 1.0) {
               for (int y = high + 1; y <= 22; y++) {
                  c.put(x, y, z, Blocks.BARRIER);
               }
            }
         }
      }
   }

   /** Where a great briar comes down to the ground, its room is taken, as it is for the candelabra. */
   private void feet(FloorCanvas c) {
      for (double[][] briar : BRIARS) {
         double[][] line = line(briar);
         for (int i = 0; i < line.length; i++) {
            double w = thick(briar, i, line.length) * 0.5;
            double[] p = line[i];
            for (int x = (int)Math.round(p[0] - w); x <= Math.round(p[0] + w); x++) {
               for (int z = (int)Math.round(p[2] - w); z <= Math.round(p[2] + w); z++) {
                  for (int y = Math.max(0, (int)Math.round(p[1] - w)); y <= Math.min(3, p[1] + w); y++) {
                     if (p[1] - w < 2 && c.empty(x, y, z) && Math.hypot(x - p[0], z - p[2]) <= w + 0.4) {
                        c.set(x, y, z, Sculpt.WALL);
                     }
                  }
               }
            }
         }
      }
      for (double[] at : STANDS) {
         c.clear((int)at[0], 0, (int)at[1], (int)at[0], 1, (int)at[1]);
         c.fill((int)at[0], 0, (int)at[1], (int)at[0], 1, (int)at[1], Sculpt.WALL);
         c.set((int)at[0], 4, (int)at[1], Sculpt.UNSEEN);
      }
   }

   /** The tall candelabra: x, z, and the way they fall. */
   static final double[][] STANDS = {{-9, 9, -90}, {10, 16, 90}, {-6, -10, 180}, {6, -20, 0}, {-13, -37, 0}, {13, -37, 0}, {-13, -53, 180}, {13, -53, 180}};

   /** The smooth line through a briar's points. */
   static double[][] line(double[][] briar) {
      int n = briar.length - 1, steps = 5;
      double[][] out = new double[(n - 1) * steps + 1][];
      for (int i = 0; i + 1 < n; i++) {
         double[] a = briar[1 + Math.max(0, i - 1)], b = briar[1 + i], c = briar[2 + i], d = briar[1 + Math.min(n - 1, i + 2)];
         for (int k = 0; k <= steps; k++) {
            double t = k / (double)steps;
            double[] o = new double[3];
            for (int j = 0; j < 3; j++) {
               o[j] = 0.5 * (2 * b[j] + (c[j] - a[j]) * t + (2 * a[j] - 5 * b[j] + 4 * c[j] - d[j]) * t * t + (3 * b[j] - a[j] - 3 * c[j] + d[j]) * t * t * t);
            }
            out[i * steps + k] = o;
         }
      }
      return out;
   }

   static double thick(double[][] briar, int i, int of) {
      return briar[0][0] * (1 - 0.5 * i / of);
   }

   /** What the hedge in the hall's north door fills. */
   static java.util.List<net.minecraft.core.BlockPos> hedge() {
      java.util.List<net.minecraft.core.BlockPos> all = new java.util.ArrayList<>();
      for (int x = -DOOR; x <= DOOR; x++) {
         for (int y = 0; y < LINTEL; y++) {
            all.add(new net.minecraft.core.BlockPos(x, y, NORTH - 2));
         }
      }
      return all;
   }

   /** Where they sit at table: x, z and which way they look. */
   static double[] seat(int i) {
      int row = i / 4, k = i % 4, s = (k & 1) == 0 ? -1 : 1, in = k < 2 ? -1 : 1;
      return new double[] {s * (BOARD + in * 2.6), -8 - row * 3.2, s * in > 0 ? 90 : -90};
   }

   static final int SEATS = 20;
}
