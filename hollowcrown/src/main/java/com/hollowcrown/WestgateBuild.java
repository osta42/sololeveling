package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * What stands of the Westgate ({@link ValeSiteWestgate}). The gate looks west, over the hollow the road's trail comes round by.
 * Its northern tower is whole but for one corner, its southern one was taken down to the third course, the town wall to its
 * footings. Behind it Long Street goes up to the Court with the pump, Crooked Row comes back from there to the market cross, and
 * Quay Street is only kerbs that run out in the grass. Nine cellars under the eastern houses, knocked through into one street.
 *
 * <p>Heights are counted from the ground at the middle. The land is not moved: footings go down to it.
 */
final class WestgateBuild {
   private static final Direction N = Direction.NORTH, E = Direction.EAST, S = Direction.SOUTH, W = Direction.WEST;
   private static final Direction.Axis X = Direction.Axis.X, Y = Direction.Axis.Y, Z = Direction.Axis.Z;
   /** dx, blocks over the ground at the middle, dz. The reader stands north of it, in the arch. */
   static final int[] LECTERN = {-22, -3, -1};
   /** The arch's floor, the top of the third course, the floor of the winch room, the gate's roof, the tower's top. */
   private static final int F = -4, THIRD = -1, WINCH = 2, ROOF = 8, TOP = 14;
   /** The cellars' floor, and the lowest block of their vault. */
   private static final int LOW = -7, VAULT = -2;

   private static final double[][] LONG = {{-15, -4}, {-9, -4}, {-4, -9}, {0, -17}, {6, -20}, {10, -20}};
   private static final double[][] ROW = {{19, -16}, {21, -12}, {22.5, -8}, {22.5, -2}, {20.5, 2.5}, {15, 3.5}, {11, 6}};
   private static final double[][] BACK = {{-10, -3}, {-6, 3}, {-1, 7}, {4, 9}};
   private static final double[][] QUAY = {{4, 16}, {4, 22}, {1.5, 30}, {4, 40}};
   private static final double[][] ROAD = {{-24, -4}, {-32, -4}, {-41, -9}};
   private static final double[] MARKET = {7, 10, 8.6};
   private static final int[] COURT = {9, -25, 20, -14};

   /** The nine rooms below, x and z of their inside, from the way down in the north to the market's. */
   private static final int[][] CELLARS = {{-2, -31, 3, -26}, {5, -33, 11, -28}, {13, -32, 18, -26}, {20, -28, 25, -22}, {24, -20, 30, -15}, {26, -13, 32, -7}, {27, -5, 32, 0}, {25, 2, 31, 8}, {18, 6, 23, 12}};

   private final WasteKit k;
   private final int y0;
   private final Block[][] hues = {
         {Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.POLISHED_ANDESITE, Blocks.CRACKED_STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS},
         {Blocks.CALCITE, Blocks.POLISHED_DIORITE, Blocks.DIORITE, Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS},
         {Blocks.POLISHED_ANDESITE, Blocks.ANDESITE, Blocks.STONE, Blocks.MOSSY_COBBLESTONE},
         {Blocks.TUFF_BRICKS, Blocks.POLISHED_TUFF, Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS},
         {Blocks.SMOOTH_STONE, Blocks.STONE_BRICKS, Blocks.STONE, Blocks.MOSSY_COBBLESTONE}};
   private final WasteKit.Stuff body, rough, setts;

   WestgateBuild(WasteKit k) {
      this.k = k;
      this.y0 = k.y0;
      this.body = k.worn(Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.POLISHED_ANDESITE, Blocks.CRACKED_STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.MOSSY_COBBLESTONE);
      this.rough = k.worn(Blocks.COBBLESTONE, Blocks.STONE_BRICKS, Blocks.ANDESITE, Blocks.MOSSY_COBBLESTONE);
      this.setts = k.worn(Blocks.ANDESITE, Blocks.STONE_BRICKS, Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE, Blocks.MOSS_BLOCK);
   }

   void all() {
      this.streets();
      this.townWall();
      this.houses();
      this.market();
      this.court();
      this.gate();
      this.tower();
      this.stump();
      this.cellars();
      this.posts();
      this.green();
      this.guards();
   }

   // ---- small helpers, heights from the middle's ground

   private void set(int x, int h, int z, BlockState s) {
      this.k.set(x, this.y0 + h, z, s);
   }

   private void set(int x, int h, int z, Block b) {
      this.k.set(x, this.y0 + h, z, b);
   }

   private void set(int x, int h, int z, WasteKit.Stuff s) {
      this.k.set(x, this.y0 + h, z, s);
   }

   private void air(int x, int z, int from, int to) {
      this.k.clear(x, z, this.y0 + from, this.y0 + to);
   }

   /** The land's height, from the middle's. */
   private int g(int x, int z) {
      return this.k.g(x, z) - this.y0;
   }

   private boolean solid(int x, int h, int z) {
      return this.k.solid(x, this.y0 + h, z);
   }

   private static boolean in(double x, double z, double more) {
      return Math.hypot(x, z) <= 41.4 + more;
   }

   private static double line(double[][] way, double x, double z) {
      double best = 99;
      for (int i = 0; i + 1 < way.length; i++) {
         double dx = way[i + 1][0] - way[i][0], dz = way[i + 1][1] - way[i][1], t = Terrain.clamp(((x - way[i][0]) * dx + (z - way[i][1]) * dz) / (dx * dx + dz * dz));
         best = Math.min(best, Math.hypot(x - way[i][0] - t * dx, z - way[i][1] - t * dz));
      }
      return best;
   }

   private static double court(double x, double z) {
      return Math.max(Math.max(COURT[0] - x, x - COURT[2]), Math.max(COURT[1] - z, z - COURT[3]));
   }

   /** Below 0 on a street or a square, growing with every block away from one. */
   private static double street(double x, double z) {
      double d = Math.min(line(LONG, x, z) - 2.6, line(ROW, x, z) - 1.7);
      d = Math.min(d, Math.min(line(BACK, x, z) - 1.6, line(QUAY, x, z) - 1.8));
      d = Math.min(d, Math.min(line(ROAD, x, z) - 2.4, Math.hypot(x - MARKET[0], z - MARKET[1]) - MARKET[2]));
      double place = Math.max(Math.max(-15.4 - x, x + 7.6), Math.max(-10.6 - z, z - 2.6)); // the open ground behind the gate
      return Math.min(d, Math.min(place, court(x, z)));
   }

   private static BlockState chain(Direction.Axis axis) {
      return Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, axis);
   }

   private static BlockState hanging() {
      return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
   }

   private static BlockState leaves(Block b) {
      return b.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
   }

   private static BlockState flap(Block b, Direction facing) {
      return b.defaultBlockState().setValue(TrapDoorBlock.FACING, facing).setValue(TrapDoorBlock.OPEN, true);
   }

   private void vine(int x, int top, int z, Direction on, int most) {
      for (int h = top; h > top - most && h > this.g(x, z) && this.solid(x + on.getStepX(), h, z + on.getStepZ()) && !this.solid(x, h, z); h--) {
         this.set(x, h, z, Blocks.VINE.defaultBlockState().setValue(VineBlock.getPropertyForFace(on), true));
      }
   }

   // ---- the ground

   /** Paving that was good once: whole down the middle, moss and earth from the sides, thinner the farther from the gate. */
   private void streets() {
      for (int x = -41; x <= 41; x++) {
         for (int z = -41; z <= 41; z++) {
            double d = street(x, z);
            if (!in(x, z, 0) || d > 1.2) {
               continue;
            }
            int g = this.g(x, z);
            double wild = this.k.noise(x, z, 5, 2), fine = this.k.noise(x, z, 2.6, 3), far = Math.max(0, Math.hypot(x, z) - 26) / 16;
            boolean quay = line(QUAY, x, z) < 3.1 && z > 19;
            double good = 0.62 - 0.55 * wild - (quay ? 0.55 : 0.5 * far) - (d > -0.6 ? 0.25 : 0);
            this.air(x, z, g + 1, g + 3);
            if (d > 0) {
               // the kerb, with stones gone from it
               if (this.k.chance(x, 3, z) < (quay ? 0.55 : 0.72) - 0.3 * wild) {
                  this.set(x, g, z, this.k.chance(x, 4, z) < 0.7 ? Blocks.SMOOTH_STONE : Blocks.POLISHED_ANDESITE);
               } else {
                  this.set(x, g, z, fine > 0 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK);
               }
               continue;
            }
            Block bare = fine > 0.3 ? Blocks.GRAVEL : fine > -0.1 ? Blocks.COARSE_DIRT : wild > 0 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK;
            if (good > 0.12) {
               this.set(x, g, z, this.setts);
            } else {
               this.set(x, g, z, bare);
            }
            // half a step wherever the street climbs a block
            boolean climbs = false;
            for (Direction to : Direction.Plane.HORIZONTAL) {
               climbs |= this.g(x + to.getStepX(), z + to.getStepZ()) == g + 1 && street(x + to.getStepX(), z + to.getStepZ()) <= 0;
            }
            if (climbs && good > -0.1) {
               this.set(x, g + 1, z, WasteKit.slab(fine > 0.1 ? Blocks.COBBLESTONE_SLAB : fine > -0.35 ? Blocks.ANDESITE_SLAB : Blocks.STONE_BRICK_SLAB, false));
            }
         }
      }
      // two stones where the road comes up to the gate
      for (int z = -8; z <= 0; z += 8) {
         int g = this.g(-33, z);
         this.k.foot(-33, z, this.y0 + g + 1, WasteKit.of(Blocks.CHISELED_STONE_BRICKS));
         this.set(-33, g + 2, z, z < 0 ? WasteKit.slab(Blocks.SMOOTH_STONE_SLAB, false) : Blocks.MOSS_CARPET.defaultBlockState());
      }
   }

   /** The last thing to go: a strip of footings, a course or two where the carters were still at it, and stones left lying. */
   private void townWall() {
      for (int z = -36; z <= 36; z++) {
         if (z >= -17 && z <= 9) {
            continue;
         }
         double near = z < 0 ? -17 - z : z - 9;
         for (int x = -23; x <= -20; x++) {
            if (!in(x, z, 0)) {
               continue;
            }
            int g = this.g(x, z);
            boolean face = x == -23 || x == -20;
            double left = this.k.noise(x * 0.4, z, 5, 5) + (face ? 0.12 : -0.05) - near / 40;
            int high = near < 2 ? 3 - (int)near : left > 0.34 ? 2 : left > 0.05 ? 1 : 0;
            if (high == 0 && this.k.noise(x, z, 3, 6) > 0.42) {
               continue; // turf has closed over it
            }
            this.k.foot(x, z, this.y0 + g + high, face ? this.body : this.rough);
            this.air(x, z, g + high + 1, g + 4);
            if (high > 0 && this.k.chance(x, high, z) < 0.3) {
               this.set(x, g + high + 1, z, this.k.chance(x, 9, z) < 0.5 ? Blocks.MOSS_CARPET.defaultBlockState() : WasteKit.slab(Blocks.MOSSY_STONE_BRICK_SLAB, false));
            }
         }
      }
      for (int[] b : new int[][] {{-26, -21}, {-27, -24}, {-18, -23}, {-25, 14}, {-18, 16}, {-26, 20}, {-17, 21}, {-25, 27}}) {
         int g = this.g(b[0], b[1]);
         this.k.foot(b[0], b[1], this.y0 + g + 1, WasteKit.of(this.k.chance(b[0], 1, b[1]) < 0.5 ? Blocks.POLISHED_ANDESITE : Blocks.STONE_BRICKS));
         if (this.k.chance(b[0], 2, b[1]) < 0.5) {
            this.set(b[0], g + 2, b[1], Blocks.MOSS_CARPET);
         }
      }
   }

   // ---- the houses

   /**
    * A house as they left it: the footing, a step at the door, a hole where the hearth was. `high` is the most that stands, at one
    * corner (0 north-west, 1 north-east, 2 south-east, 3 south-west); the rest falls away from there. Its doorway still has jambs
    * if `door` is over 1, and a lintel if it is over 2. There is no door in any of them.
    */
   private void house(int x0, int z0, int x1, int z1, Direction front, int at, int hue, int high, int corner, int door) {
      int sum = 0, n = 0;
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            if (x == x0 || x == x1 || z == z0 || z == z1) {
               sum += this.g(x, z);
               n++;
            }
         }
      }
      int base = Math.round(sum / (float)n);
      WasteKit.Stuff wall = this.k.worn(this.hues[hue]);
      boolean ns = front == N || front == S;
      int dx = ns ? at : front == W ? x0 : x1, dz = ns ? front == N ? z0 : z1 : at;
      double cx = corner == 0 || corner == 3 ? x0 : x1, cz = corner < 2 ? z0 : z1;
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            if (!in(x, z, 0)) {
               continue;
            }
            int g = this.g(x, z);
            boolean ring = x == x0 || x == x1 || z == z0 || z == z1;
            this.air(x, z, Math.min(g, base) + 1, Math.max(g, base) + 5);
            if (!ring) {
               // what is left of the floor, and what has come up through it
               double floor = this.k.noise(x, z, 3.4, 20 + hue), wet = this.k.noise(x, z, 5, 9);
               this.k.foot(x, z, this.y0 + base, WasteKit.of(floor > 0.25 ? Blocks.STONE_BRICKS : floor > 0.02 ? Blocks.PACKED_MUD : wet > 0 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK));
               continue;
            }
            double away = Math.hypot(x - cx, z - cz) / Math.hypot(x1 - x0, z1 - z0);
            double left = high * (1 - 1.75 * away) + 0.9 * this.k.noise(x * 1.3, z * 1.3, 3, 30 + hue) + 0.35;
            int h = Math.max(0, Math.min(high, (int)Math.round(left)));
            this.k.foot(x, z, this.y0 + base + h, wall);
            if (h > 0 && h < high && this.k.chance(x, 7, z) < 0.35) {
               this.set(x, base + h + 1, z, this.k.chance(x, 8, z) < 0.55 ? Blocks.MOSS_CARPET.defaultBlockState() : WasteKit.slab(Blocks.STONE_BRICK_SLAB, false));
            }
         }
      }
      // the corner that stands best has its quoins and a window beside it, if there is wall enough for one
      if (high >= 4) {
         int sx = cx == x0 ? 1 : -1, sz = cz == z0 ? 1 : -1;
         for (int h = 1; h <= high; h++) {
            this.set((int)cx, base + h, (int)cz, h % 2 == 0 ? Blocks.POLISHED_DIORITE : Blocks.CALCITE);
         }
         for (int[] w : new int[][] {{(int)cx + 2 * sx, (int)cz}, {(int)cx, (int)cz + 2 * sz}}) {
            if (this.solid(w[0], base + 2, w[1])) {
               this.set(w[0], base + 2, w[1], WasteKit.AIR);
               if (this.solid(w[0], base + 3, w[1])) {
                  this.set(w[0], base + 3, w[1], WasteKit.AIR);
               }
               this.set(w[0], base + 1, w[1], Blocks.SMOOTH_STONE);
            }
         }
      }
      this.door(dx, dz, front, base, hue, door);
      // the hearth, against the wall across from the door
      Direction back = front.getOpposite();
      int hx = ns ? Math.max(x0 + 2, Math.min(x1 - 2, x0 + x1 - at)) : back == W ? x0 + 1 : x1 - 1, hz = ns ? back == N ? z0 + 1 : z1 - 1 : Math.max(z0 + 2, Math.min(z1 - 2, z0 + z1 - at));
      if (high > 0) {
         Direction side = front.getClockWise();
         for (int i = -1; i <= 1; i++) {
            int ax = hx + i * side.getStepX(), az = hz + i * side.getStepZ();
            if (i == 0) {
               this.set(ax, base, az, Blocks.DEEPSLATE_TILES);
               this.air(ax, az, base + 1, base + 2);
               this.set(ax + back.getStepX(), base + 1, az + back.getStepZ(), Blocks.COBBLED_DEEPSLATE);
            } else {
               this.set(ax, base + 1, az, Blocks.MUD_BRICKS);
               if (high > 2 || i > 0) {
                  this.set(ax, base + 2, az, i > 0 && high > 3 ? Blocks.MUD_BRICKS.defaultBlockState() : WasteKit.slab(Blocks.MUD_BRICK_SLAB, false));
               }
            }
         }
      }
   }

   /** The doorway: a threshold, jambs, sometimes a lintel, and always the step before it, worn hollow. */
   private void door(int x, int z, Direction front, int base, int hue, int door) {
      Direction side = front.getClockWise();
      this.k.foot(x, z, this.y0 + base, WasteKit.of(Blocks.SMOOTH_STONE));
      this.air(x, z, base + 1, base + 4);
      for (int i = -1; i <= 1; i += 2) {
         int jx = x + i * side.getStepX(), jz = z + i * side.getStepZ();
         int up = door > 2 ? 3 : door == 2 ? i < 0 ? 3 : 1 : door;
         this.air(jx, jz, base + 1, base + 4);
         for (int h = 1; h <= up; h++) {
            this.set(jx, base + h, jz, h == 3 ? Blocks.CHISELED_STONE_BRICKS : hue == 1 ? Blocks.CALCITE : Blocks.POLISHED_DIORITE);
         }
         if (door > 2) {
            this.set(jx, base + 4, jz, WasteKit.stair(Blocks.POLISHED_DIORITE_STAIRS, i < 0 ? side : side.getOpposite()));
         }
      }
      if (door > 2) {
         this.set(x, base + 3, z, WasteKit.slab(Blocks.POLISHED_DIORITE_SLAB, true));
         this.set(x, base + 4, z, Blocks.POLISHED_DIORITE);
      }
      int sx = x + front.getStepX(), sz = z + front.getStepZ(), g = Math.max(this.g(sx, sz), base - 1);
      this.k.foot(sx, sz, this.y0 + g, WasteKit.of(Blocks.STONE_BRICKS));
      this.air(sx, sz, g + 1, base + 4);
      if (g < base) {
         this.set(sx, g + 1, sz, WasteKit.stair(hue == 3 ? Blocks.ANDESITE_STAIRS : Blocks.STONE_STAIRS, front.getOpposite()));
      } else if (g == base) {
         this.set(sx, g, sz, Blocks.SMOOTH_STONE); // level with the street
      }
   }

   private void houses() {
      // Long Street, its western side, then the inner one
      this.house(-13, -20, -7, -13, E, -15, 0, 4, 0, 2);
      this.house(-11, -30, -5, -23, E, -25, 2, 2, 3, 2);
      this.house(2, -12, 8, -5, W, -9, 1, 5, 1, 3);
      this.house(-1, -4, 6, 0, W, -2, 3, 1, 2, 1);
      // over the cellars: behind the Court and along Crooked Row
      this.house(-3, -32, 4, -25, S, -2, 2, 3, 1, 3);
      this.house(4, -34, 12, -27, S, 9, 0, 3, 0, 1);
      this.house(12, -33, 19, -26, S, 15, 1, 4, 1, 1);
      this.house(19, -29, 26, -21, W, -23, 4, 2, 1, 2);
      this.house(23, -21, 31, -14, W, -17, 3, 3, 1, 2);
      this.house(25, -14, 33, -6, W, -10, 0, 5, 2, 3);
      this.house(26, -6, 33, 1, W, -3, 2, 2, 1, 1);
      this.house(24, 1, 32, 9, W, 3, 1, 4, 2, 2);
      this.house(17, 5, 24, 13, N, 21, 4, 3, 2, 2);
      // the blocks between
      this.house(11, -12, 18, -6, E, -9, 4, 3, 0, 2);
      this.house(12, -4, 19, 0, E, -2, 0, 1, 3, 1);
      // round the market and down to the south
      this.house(-13, 5, -7, 12, E, 8, 3, 4, 3, 3);
      this.house(-6, 18, 1, 25, E, 21, 1, 3, 3, 1);
      this.house(8, 21, 15, 28, W, 24, 2, 3, 2, 1);
      this.house(18, 16, 25, 23, N, 21, 0, 2, 2, 1);
      // out here only the plans of them are left in the grass
      this.house(-14, 16, -9, 23, E, 19, 4, 0, 0, 0);
      this.house(-7, 29, -1, 35, E, 32, 0, 1, 3, 1);
      this.house(7, 31, 13, 37, W, 34, 3, 0, 0, 0);
      this.house(20, 27, 26, 32, N, 23, 2, 1, 1, 0);
      this.house(34, -20, 37, -15, W, -18, 4, 0, 0, 0);
   }

   // ---- the squares

   /** The market cross on its three steps: one arm has been broken off. Benches of stone where stalls stood. */
   private void market() {
      int cx = 5, cz = 11, b = Integer.MIN_VALUE;
      for (int x = -3; x <= 3; x++) {
         for (int z = -3; z <= 3; z++) {
            b = Math.max(b, this.g(cx + x, cz + z));
         }
      }
      b--; // it stands into the slope
      for (int tier = 0; tier < 3; tier++) {
         int r = 3 - tier;
         for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
               if (r > 1 && Math.abs(x) == r && Math.abs(z) == r) {
                  continue;
               }
               boolean edge = Math.abs(x) == r || Math.abs(z) == r || r > 1 && Math.abs(x) + Math.abs(z) == 2 * r - 1;
               if (tier == 0) {
                  this.k.foot(cx + x, cz + z, this.y0 + b, this.setts);
                  this.air(cx + x, cz + z, b + 1, b + 6);
               }
               Direction up = Math.abs(x) >= Math.abs(z) ? x > 0 ? W : E : z > 0 ? N : S;
               boolean worn = this.k.chance(cx + x, 60 + tier, cz + z) < 0.16;
               this.set(cx + x, b + 1 + tier, cz + z, !edge ? Blocks.STONE_BRICKS.defaultBlockState() : worn ? WasteKit.slab(Blocks.MOSSY_STONE_BRICK_SLAB, false)
                     : WasteKit.stair(tier == 1 ? Blocks.STONE_BRICK_STAIRS : Blocks.STONE_STAIRS, up));
            }
         }
      }
      this.set(cx, b + 3, cz, Blocks.POLISHED_DIORITE);
      this.set(cx, b + 4, cz, Blocks.CHISELED_STONE_BRICKS);
      for (int h = 5; h <= 8; h++) {
         this.set(cx, b + h, cz, h == 5 || h == 8 ? Blocks.POLISHED_DIORITE.defaultBlockState() : Blocks.DIORITE_WALL.defaultBlockState());
      }
      this.set(cx, b + 9, cz, Blocks.CHISELED_STONE_BRICKS);
      this.set(cx, b + 9, cz - 1, WasteKit.under(Blocks.POLISHED_DIORITE_STAIRS, S));
      this.set(cx, b + 10, cz, WasteKit.slab(Blocks.POLISHED_DIORITE_SLAB, false));
      this.set(cx - 2, b + 3, cz + 1, WasteKit.slab(Blocks.POLISHED_DIORITE_SLAB, false)); // the arm, where it fell
      this.set(cx + 1, b + 3, cz + 1, Blocks.LANTERN);
      // stalls: two feet of stone and a board of it between them
      for (int[] s : new int[][] {{0, 5, 0}, {-1, 13, 1}, {9, 17, 0}, {13, 13, 1}, {8, 3, 0}}) {
         int g = this.g(s[0], s[1]);
         for (int i = -1; i <= 1; i++) {
            int x = s[0] + (s[2] == 0 ? i : 0), z = s[1] + (s[2] == 0 ? 0 : i);
            this.k.foot(x, z, this.y0 + g, this.rough);
            this.air(x, z, g + 1, g + 3);
            if (i > 0 && this.k.chance(x, 5, z) < 0.4) {
               continue;
            }
            this.set(x, g + 1, z, i == 0 ? WasteKit.slab(Blocks.SMOOTH_STONE_SLAB, true) : WasteKit.under(Blocks.STONE_BRICK_STAIRS, s[2] == 0 ? i < 0 ? W : E : i < 0 ? N : S));
         }
      }
   }

   /** The Court. All of it was taken except the pump, and the paving round that is as good as new. */
   private void court() {
      int cx = 14, cz = -19, g = this.g(cx, cz);
      for (int x = -3; x <= 3; x++) {
         for (int z = -3; z <= 3; z++) {
            if (Math.hypot(x, z) < 3.5) {
               this.k.foot(cx + x, cz + z, this.y0 + g, WasteKit.of(Math.hypot(x, z) > 2.6 ? Blocks.SMOOTH_STONE : (x + z & 1) == 0 ? Blocks.POLISHED_ANDESITE : Blocks.STONE_BRICKS));
               this.air(cx + x, cz + z, g + 1, g + 5);
            }
         }
      }
      this.set(cx, g + 1, cz, Blocks.CHISELED_STONE_BRICKS);
      this.set(cx, g + 2, cz, Blocks.POLISHED_DEEPSLATE_WALL);
      this.set(cx, g + 3, cz, Blocks.POLISHED_DEEPSLATE);
      this.set(cx, g + 4, cz, WasteKit.slab(Blocks.POLISHED_DEEPSLATE_SLAB, false));
      // the spout over its trough, the handle at the back
      this.set(cx, g + 3, cz + 1, Blocks.LIGHTNING_ROD.defaultBlockState().setValue(net.minecraft.world.level.block.LightningRodBlock.FACING, S));
      this.set(cx, g + 1, cz + 1, Blocks.CAULDRON);
      this.set(cx, g + 3, cz - 1, Blocks.LEVER.defaultBlockState().setValue(LeverBlock.FACE, AttachFace.WALL).setValue(HorizontalDirectionalBlock.FACING, N));
      this.set(cx - 1, g + 1, cz + 1, WasteKit.stair(Blocks.STONE_BRICK_STAIRS, E));
      this.set(cx + 1, g + 1, cz + 1, WasteKit.stair(Blocks.STONE_BRICK_STAIRS, W));
      this.set(cx + 2, g + 1, cz - 1, Blocks.LANTERN);
      // where the washing hung: two posts, one with its hook
      for (int[] p : new int[][] {{10, -23, 4}, {10, -15, 2}}) {
         int h = this.g(p[0], p[1]);
         this.k.foot(p[0], p[1], this.y0 + h + 1, WasteKit.of(Blocks.STONE_BRICKS));
         for (int i = 2; i <= p[2]; i++) {
            this.set(p[0], h + i, p[1], Blocks.STONE_BRICK_WALL);
         }
      }
   }

   // ---- the gate

   private boolean slot(int x, int z) {
      return x == ValeSiteWestgate.LINE && z >= ValeSiteWestgate.NORTH && z <= ValeSiteWestgate.SOUTH;
   }

   /** The arch, the chamber of the portcullis over it, and its roof walk. To the south it is torn open where the other tower was. */
   private void gate() {
      for (int x = -25; x <= -16; x++) {
         for (int z = -7; z <= 1; z++) {
            boolean pier = z == -7 || z >= -1, front = x == -25 || x == -16;
            // how high it still stands at its torn end
            int most = z <= -1 ? ROOF : z == 0 ? 6 - Math.abs(x + 21) / 2 : 2 - Math.abs(x + 20) / 2;
            this.k.foot(x, z, this.y0 + F, pier ? this.body : this.setts);
            this.air(x, z, F + 1, ROOF + 6);
            for (int h = F + 1; h <= most; h++) {
               boolean slot = this.slot(x, z);
               if (slot && h >= ValeSiteWestgate.FOOT && h < ValeSiteWestgate.FOOT + 2 * ValeSiteWestgate.ROWS) {
                  if (h >= ValeSiteWestgate.FOOT + ValeSiteWestgate.ROWS) {
                     this.k.p.set(x, this.y0 + h, z, ValeSiteWestgate.bar(z));
                  }
                  continue;
               }
               if (pier) {
                  this.set(x, h, z, front && z == -1 && h < WINCH ? Blocks.POLISHED_DIORITE.defaultBlockState() : this.body.at(x, this.y0 + h, z));
               } else if (h == WINCH || h == ROOF || front && h > WINCH) {
                  this.set(x, h, z, h == ROOF ? this.setts : this.body); // vault, roof and the two fronts
               } else if (h == WINCH - 1 && (z == -6 || z == -2)) {
                  this.set(x, h, z, WasteKit.under(front ? Blocks.POLISHED_DIORITE_STAIRS : Blocks.STONE_BRICK_STAIRS, z == -6 ? N : S)); // the arch's shoulders
               }
            }
         }
      }
      for (int x : new int[] {-25, -16}) {
         int out = x < -20 ? -1 : 1;
         Direction face = x < -20 ? W : E;
         // pale stones round the opening
         for (int z = -7; z <= -1; z++) {
            this.set(x, WINCH, z, z == -4 ? Blocks.CHISELED_STONE_BRICKS : Blocks.POLISHED_DIORITE);
            if (z == -7 || z == -1) {
               for (int h = F + 1; h < WINCH; h++) {
                  this.set(x, h, z, h % 2 == 0 ? Blocks.CALCITE : Blocks.POLISHED_DIORITE);
               }
            }
         }
         // two slits, and between them a smooth field where something carved was taken out
         this.set(x, 5, -6, WasteKit.AIR);
         this.set(x, 5, -2, WasteKit.AIR);
         this.set(x, 4, -6, WasteKit.AIR);
         this.set(x, 4, -2, WasteKit.AIR);
         for (int z = -5; z <= -3; z++) {
            for (int h = 4; h <= 6; h++) {
               this.set(x, h, z, h == 6 ? Blocks.SMOOTH_STONE : z == -4 ? Blocks.STONE : Blocks.SMOOTH_STONE);
            }
         }
         // the walk juts out on corbels, with teeth on it, some gone
         for (int z = -7; z <= -1; z++) {
            this.set(x + out, ROOF - 1, z, (z & 1) != 0 ? WasteKit.under(Blocks.STONE_BRICK_STAIRS, face.getOpposite()) : WasteKit.slab(Blocks.STONE_BRICK_SLAB, true));
            this.set(x + out, ROOF, z, this.body);
            if (z < -1) {
               this.set(x + out, ROOF + 1, z, this.body);
               if ((z & 1) != 0 && !(out > 0 && z == -3)) {
                  this.set(x + out, ROOF + 2, z, z == -5 ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState() : this.body.at(x + out, this.y0 + ROOF + 2, z));
                  this.set(x + out, ROOF + 3, z, WasteKit.slab(Blocks.SMOOTH_STONE_SLAB, false));
               }
            }
         }
      }
      // the torn end of the walk: a stone or two of its parapet
      this.set(-23, ROOF + 1, -1, this.body);
      this.set(-22, ROOF + 1, -1, WasteKit.slab(Blocks.STONE_BRICK_SLAB, false));
      this.set(-18, ROOF + 1, -1, this.body);
      // the chamber: a sheave for each chain, seen through the hole in its southern wall
      for (int x = -22; x <= -20; x++) {
         this.air(x, -1, WINCH + 1, WINCH + 2 + (x == -21 ? 1 : 0));
         this.air(x, 0, WINCH + 1, 6);
      }
      this.k.beam(-19, this.y0 + ROOF - 1, -6, -19, this.y0 + ROOF - 1, -2, Blocks.STRIPPED_DARK_OAK_LOG);
      for (int z : new int[] {-5, -3}) {
         this.set(-17, ROOF - 1, z, WasteKit.log(Blocks.STRIPPED_DARK_OAK_LOG, X));
         this.set(-19, ROOF - 2, z, chain(Y));
         this.set(-19, ROOF - 3, z, chain(Y));
      }
      // in the arch: the lectern in a niche, bills pasted over bills beside it, a lamp
      int lx = LECTERN[0], lz = LECTERN[2];
      this.air(lx, lz, LECTERN[1], LECTERN[1] + 1);
      this.set(lx, LECTERN[1] + 2, lz, WasteKit.under(Blocks.STONE_BRICK_STAIRS, S));
      this.set(lx, LECTERN[1], lz, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, N));
      for (int[] b : new int[][] {{-24, -1}, {-23, 0}, {-21, 0}, {-20, -1}}) {
         this.bill(b[0], b[1], -2, N, b[0] == -23 ? Blocks.LIGHT_GRAY_WALL_BANNER : Blocks.WHITE_WALL_BANNER);
      }
      this.bill(-23, 0, -6, S, Blocks.WHITE_WALL_BANNER);
      this.bill(-22, -1, -6, S, Blocks.LIGHT_GRAY_WALL_BANNER);
      // under them what is left of older ones, two and three deep
      for (int[] b : new int[][] {{-24, 0, -1}, {-24, -1, -1}, {-23, -2, -1}, {-21, -1, -1}, {-21, -2, -1}, {-20, 0, -1}, {-23, -1, -7}, {-22, 0, -7}, {-22, -2, -7}}) {
         this.set(b[0], b[1], b[2], this.k.chance(b[0], b[1], b[2]) < 0.5 ? Blocks.MUSHROOM_STEM : Blocks.CALCITE);
      }
      this.set(-21, WINCH - 1, -4, hanging());
      // the ground behind is higher: three broad steps up into the town, between low cheeks
      for (int i = 0; i < 3; i++) {
         int x = -15 + i, h = F + 1 + i;
         for (int z = -7; z <= -1; z++) {
            int g = this.g(x, z);
            if (z == -7 || z == -1) {
               this.k.foot(x, z, this.y0 + Math.max(g, h), this.body);
               continue;
            }
            this.k.foot(x, z, this.y0 + h - 1, this.rough);
            this.air(x, z, h, Math.max(g, h) + 4);
            this.set(x, h, z, WasteKit.stair(this.k.chance(x, h, z) < 0.25 ? Blocks.MOSSY_STONE_BRICK_STAIRS : Blocks.STONE_BRICK_STAIRS, E));
         }
      }
      // creeper over the front
      for (int z = -7; z <= -1; z++) {
         if (z != -4 && this.k.noise(z, 4, 2, 14) > 0.1) {
            this.vine(-26, ROOF - 2, z, E, z <= -6 || z >= -2 ? 7 : 2);
         }
      }
   }

   /** A long bill, already coming off the wall a little at its foot, with nothing on it that can still be read. */
   private void bill(int x, int h, int z, Direction face, Block cloth) {
      CompoundTag tag = new CompoundTag();
      tag.putString("id", "minecraft:banner");
      this.k.p.set(x, this.y0 + h, z, cloth.defaultBlockState().setValue(WallBannerBlock.FACING, face), tag);
   }

   /** The northern tower, ten by ten: a guardroom, the winch, a room without a roof, and the top, from which one sees the town's plan and the castle. */
   private void tower() {
      int x0 = -25, x1 = -16, z0 = -16, z1 = -7;
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            boolean ex = x == x0 || x == x1, ez = z == z0 || z == z1, wall = x <= x0 + 1 || x >= x1 - 1 || z <= z0 + 1 || z >= z1 - 1, quoin = ex && ez;
            // the corner to the north-west has come down
            double gone = Math.hypot(x - x0, z - z0);
            int most = gone < 5 ? (int)Math.round(TOP - 5 + gone + this.k.chance(x, 1, z)) : TOP;
            this.k.foot(x, z, this.y0 + F, wall ? this.body : this.rough);
            this.air(x, z, F + 1, TOP + 5);
            for (int h = F + 1; h <= most; h++) {
               boolean course = h == WINCH || h == ROOF;
               if (wall) {
                  this.set(x, h, z, quoin ? h % 2 == 0 ? Blocks.CALCITE.defaultBlockState() : Blocks.POLISHED_DIORITE.defaultBlockState() : course && (ex || ez) ? Blocks.SMOOTH_STONE.defaultBlockState() : this.body.at(x, this.y0 + h, z));
               } else if (h == WINCH || h == ROOF || h == TOP) {
                  this.set(x, h, z, h == TOP ? this.setts.at(x, this.y0 + h, z) : (x + z & 3) == 0 ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : Blocks.SPRUCE_PLANKS.defaultBlockState());
               }
            }
         }
      }
      // a foot that spreads
      for (int i = x0; i <= x1; i++) {
         for (int[] p : new int[][] {{i, z0 - 1}}) {
            int g = this.g(p[0], p[1]);
            this.k.foot(p[0], p[1], this.y0 + Math.max(F, g), this.body);
            this.set(p[0], Math.max(F, g) + 1, p[1], WasteKit.stair(this.k.chance(i, 1, 0) < 0.3 ? Blocks.MOSSY_STONE_BRICK_STAIRS : Blocks.STONE_BRICK_STAIRS, S));
         }
      }
      for (int z = z0; z <= z1; z++) {
         int g = Math.max(F, this.g(x0 - 1, z));
         this.k.foot(x0 - 1, z, this.y0 + g, this.body);
         this.set(x0 - 1, g + 1, z, WasteKit.stair(this.k.chance(0, 1, z) < 0.3 ? Blocks.MOSSY_STONE_BRICK_STAIRS : Blocks.STONE_BRICK_STAIRS, E));
      }
      // the way in from the town, no door in it
      for (int x = x1 - 1; x <= x1 + 1; x++) {
         int g = this.g(x, -12);
         this.k.foot(x, -12, this.y0 + F, WasteKit.of(Blocks.SMOOTH_STONE));
         this.air(x, -12, F + 1, x > x1 ? g + 3 : F + 2);
      }
      this.set(x1, F + 3, -12, Blocks.CHISELED_STONE_BRICKS);
      for (int z = -13; z <= -11; z++) { // the ground is higher there: two steps down to the threshold
         for (int x = x1 + 1; x <= x1 + 2; x++) {
            int step = F + (x - x1);
            this.k.foot(x, z, this.y0 + step - 1, this.rough);
            this.air(x, z, step, step + 3);
            this.set(x, step, z, WasteKit.stair(Blocks.STONE_BRICK_STAIRS, E));
         }
      }
      // slits
      for (int[] s : new int[][] {{0, -12, -2}, {0, -12, 4}, {0, -9, 10}, {0, -13, 10}, {1, -21, -2}, {1, -21, 4}, {1, -19, 10}, {2, -11, 4}, {2, -12, 11}}) {
         for (int d = 0; d < 2; d++) {
            int x = s[0] == 0 ? x0 + d : s[0] == 2 ? x1 - d : s[1], z = s[0] == 1 ? z0 + d : s[1];
            this.air(x, z, s[2], s[2] + 1);
         }
      }
      this.stairs(F, new int[][] {{-18, -9}, {-19, -9}, {-20, -9}, {-21, -9}, {-22, -9}, {-23, -9}});
      this.stairs(WINCH, new int[][] {{-23, -11}, {-23, -12}, {-23, -13}, {-23, -14}, {-22, -14}, {-21, -14}});
      this.stairs(ROOF, new int[][] {{-19, -14}, {-18, -14}, {-18, -13}, {-18, -12}, {-18, -11}, {-18, -10}});
      // guardroom: what nobody carried up again
      this.set(-23, F + 1, -14, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
      this.set(-22, F + 1, -14, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, E));
      this.set(-23, F + 2, -14, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 2).setValue(CandleBlock.LIT, true));
      this.set(-20, F + 1, -14, WasteKit.stair(Blocks.SPRUCE_STAIRS, N));
      this.set(-23, F + 1, -12, Blocks.GRINDSTONE.defaultBlockState().setValue(net.minecraft.world.level.block.GrindstoneBlock.FACE, AttachFace.FLOOR).setValue(net.minecraft.world.level.block.GrindstoneBlock.FACING, E));
      // the winch, before the hole through which it pulls
      for (int x = -21; x <= -19; x++) {
         this.air(x, -7, WINCH + 1, WINCH + 3);
         this.air(x, -8, WINCH + 1, WINCH + 3);
      }
      this.set(-22, WINCH + 1, -8, this.body);
      this.set(-18, WINCH + 1, -8, this.body);
      this.winch(-20, WINCH + 1, -8);
      this.set(-20, WINCH + 1, -7, chain(Z));
      this.set(-20, WINCH + 1, -6, chain(Z));
      this.k.chest(-19, this.y0 + WINCH + 1, -14, S, "ruin");
      this.set(-18, WINCH + 1, -14, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, W));
      this.set(-20, ROOF - 1, -11, hanging());
      // out to the walk over the gate
      this.air(-21, -7, ROOF + 1, ROOF + 2);
      this.air(-21, -8, ROOF + 1, ROOF + 2);
      this.set(-22, ROOF + 1, -11, Blocks.MOSS_CARPET);
      // the top: teeth, a corner gone, a lamp for the road that somebody still fills
      for (int i = 0; i <= 9; i++) {
         for (int[] p : new int[][] {{x0 + i, z0}, {x0 + i, z1}, {x0, z0 + i}, {x1, z0 + i}}) {
            if (Math.hypot(p[0] - x0, p[1] - z0) < 5.4) {
               continue;
            }
            this.set(p[0], TOP + 1, p[1], this.body);
            if (i % 3 != 1) {
               this.set(p[0], TOP + 2, p[1], this.k.chance(p[0], 2, p[1]) < 0.18 ? WasteKit.slab(Blocks.STONE_BRICK_SLAB, false) : this.body.at(p[0], this.y0 + TOP + 2, p[1]));
            }
         }
      }
      // corbels under it, on the three sides one sees
      for (int i = 1; i <= 8; i += 2) {
         this.set(x0 - 1, TOP - 1, z0 + i, i > 3 ? WasteKit.under(Blocks.STONE_BRICK_STAIRS, E) : WasteKit.AIR);
         this.set(x1 + 1, TOP - 1, z0 + i, WasteKit.under(Blocks.STONE_BRICK_STAIRS, W));
         this.set(x0 + i, TOP - 1, z1 + 1, WasteKit.under(Blocks.STONE_BRICK_STAIRS, N));
      }
      this.set(-24, TOP + 3, -8, Blocks.CHISELED_STONE_BRICKS);
      this.set(-24, TOP + 2, -8, this.body);
      this.set(-24, TOP + 1, -8, this.body);
      this.set(-24, TOP + 4, -8, Blocks.LANTERN);
      // what fell from the corner
      for (int[] b : new int[][] {{-28, -17, 1}, {-27, -18, 2}, {-28, -19, 1}, {-26, -19, 1}, {-29, -15, 1}, {-25, -19, 1}}) {
         if (in(b[0], b[1], 0)) {
            int g = this.g(b[0], b[1]);
            this.k.foot(b[0], b[1], this.y0 + g + b[2], this.body);
            this.set(b[0], g + b[2] + 1, b[1], this.k.chance(b[0], 3, b[1]) < 0.5 ? Blocks.MOSS_CARPET.defaultBlockState() : WasteKit.slab(Blocks.STONE_BRICK_SLAB, false));
         }
      }
      // green up its walls
      for (int z = z0; z <= z1; z++) {
         double n = this.k.noise(z, 1, 3, 15);
         if (n > 0.18) {
            this.vine(x0 - 1, (int)(6 + 8 * n), z, E, 5 + (int)(8 * n));
         }
         if (this.k.noise(z, 2, 3, 16) > 0.1) {
            this.vine(x1 + 1, 7, z, W, 6);
         }
      }
      for (int x = x0; x <= x1; x++) {
         double n = this.k.noise(x, 3, 3, 17);
         if (n > -0.15) {
            this.vine(x, (int)(5 + 8 * n), z0 - 1, S, 7);
         }
      }
   }

   /** One flight round the inside of a room, from the floor `from`: each step carried by the one below, the floor above cut open over its last ones. */
   private void stairs(int from, int[][] steps) {
      for (int i = 0; i < steps.length; i++) {
         int x = steps[i][0], z = steps[i][1], h = from + 1 + i;
         Direction up = i + 1 < steps.length ? Direction.getNearest(steps[i + 1][0] - x, 0, steps[i + 1][1] - z) : Direction.getNearest(x - steps[i - 1][0], 0, z - steps[i - 1][1]);
         boolean turn = i > 0 && i + 1 < steps.length && Direction.getNearest(x - steps[i - 1][0], 0, z - steps[i - 1][1]) != up;
         this.air(x, z, h + 1, h + 3);
         this.set(x, h, z, turn ? Blocks.STONE_BRICKS.defaultBlockState() : WasteKit.stair(Blocks.STONE_BRICK_STAIRS, up));
         if (i > 0) {
            this.set(x, h - 1, z, turn ? Blocks.STONE_BRICKS.defaultBlockState() : WasteKit.under(Blocks.STONE_BRICK_STAIRS, up.getOpposite()));
         }
      }
   }

   /** A drum with its chain on it between two cheeks, a handle at each end. */
   private void winch(int x, int h, int z) {
      this.set(x, h, z, WasteKit.log(Blocks.STRIPPED_DARK_OAK_LOG, X));
      this.set(x - 1, h, z, Blocks.GRINDSTONE.defaultBlockState().setValue(net.minecraft.world.level.block.GrindstoneBlock.FACE, AttachFace.FLOOR).setValue(net.minecraft.world.level.block.GrindstoneBlock.FACING, E));
      this.set(x + 1, h, z, Blocks.GRINDSTONE.defaultBlockState().setValue(net.minecraft.world.level.block.GrindstoneBlock.FACE, AttachFace.FLOOR).setValue(net.minecraft.world.level.block.GrindstoneBlock.FACING, E));
   }

   /** The southern tower: three courses, then sky. Its winch stands where it stood, in the open. */
   private void stump() {
      int x0 = -25, x1 = -16, z0 = 1, z1 = 9;
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            boolean edge = x == x0 || x == x1 || z == z1, quoin = (x == x0 || x == x1) && z == z1;
            int g = this.g(x, z), top = THIRD;
            if (z == z0 && this.solid(x, THIRD + 1, z)) {
               continue; // the torn end of the gate
            }
            this.k.foot(x, z, this.y0 + top, edge ? this.body : this.rough);
            this.air(x, z, top + 1, Math.max(g, top) + 6);
            if (quoin) {
               for (int h = F; h <= top; h++) {
                  this.set(x, h, z, h % 2 == 0 ? Blocks.CALCITE : Blocks.POLISHED_DIORITE);
               }
            } else if (!edge) {
               this.set(x, top, z, this.k.noise(x, z, 3, 18) > 0.2 ? Blocks.MOSS_BLOCK.defaultBlockState() : this.setts.at(x, this.y0 + top, z));
            }
         }
      }
      // a fourth course had been begun on, from the other end
      for (int[] b : new int[][] {{-25, 9}, {-24, 9}, {-25, 8}, {-22, 9}, {-25, 5}}) {
         this.set(b[0], THIRD + 1, b[1], this.k.chance(b[0], 4, b[1]) < 0.4 ? WasteKit.slab(Blocks.STONE_BRICK_SLAB, false) : this.body.at(b[0], this.y0 + THIRD + 1, b[1]));
      }
      this.winch(-20, THIRD + 1, 3);
      // its chain, up through the broken wall to the chamber
      this.set(-20, THIRD + 1, 2, chain(Z));
      this.set(-20, THIRD + 1, 1, chain(Y));
      for (int h = THIRD + 2; h <= WINCH + 1; h++) {
         if (!this.solid(-20, h, 1)) {
            this.set(-20, h, 1, chain(Y));
         } else {
            this.set(-20, h, 1, chain(Y));
         }
      }
      this.set(-20, WINCH + 1, 0, chain(Z));
      this.set(-20, WINCH + 1, -1, chain(Z));
      this.set(-20, WINCH + 1, -2, chain(Z));
      // up to it from the town
      for (int z = 5; z <= 7; z++) {
         for (int x = x1 + 1; x <= x1 + 3; x++) {
            int h = THIRD - (x - x1 - 1);
            if (h > this.g(x, z)) {
               this.k.foot(x, z, this.y0 + h - 1, this.rough);
               this.air(x, z, h + 1, h + 4);
               this.set(x, h, z, WasteKit.stair(Blocks.STONE_BRICK_STAIRS, W));
            }
         }
      }
      // stones numbered for the cart and never sent
      for (int[] b : new int[][] {{-14, 9, 2}, {-13, 9, 1}, {-14, 10, 1}, {-27, 4, 1}, {-27, 5, 2}, {-28, 5, 1}, {-27, 9, 1}}) {
         int g = this.g(b[0], b[1]);
         this.k.foot(b[0], b[1], this.y0 + g + b[2], WasteKit.of(this.k.chance(b[0], 2, b[1]) < 0.6 ? Blocks.POLISHED_ANDESITE : Blocks.STONE_BRICKS));
      }
      this.number(-15, this.g(-14, 9) + 2, 9, W, "3");
      this.number(-27, this.g(-27, 5) + 2, 6, S, "4");
      for (int z = 2; z <= 9; z++) {
         if (this.k.noise(z, 5, 3, 19) > 0) {
            this.vine(x0 - 1, THIRD, z, E, 3);
         }
      }
      this.set(-18, THIRD + 1, 7, Blocks.LANTERN);
   }

   // ---- below

   private static boolean inRoom(int[] c, int x, int z) {
      return x >= c[0] && x <= c[2] && z >= c[1] && z <= c[3];
   }

   private void cellars() {
      WasteKit.Stuff wall = this.k.worn(Blocks.COBBLESTONE, Blocks.STONE_BRICKS, Blocks.ANDESITE, Blocks.MOSSY_COBBLESTONE, Blocks.MOSSY_STONE_BRICKS), floor = this.k.worn(Blocks.STONE, Blocks.COBBLESTONE, Blocks.PACKED_MUD, Blocks.COBBLESTONE, Blocks.GRAVEL);
      // shells first, or one room's wall would stand in the next
      for (int[] c : CELLARS) {
         for (int x = c[0] - 1; x <= c[2] + 1; x++) {
            for (int z = c[1] - 1; z <= c[3] + 1; z++) {
               for (int h = LOW - 1; h <= VAULT; h++) {
                  this.set(x, h, z, h <= LOW ? this.rough : wall);
               }
               if (!inRoom(c, x, z) || this.g(x, z) > VAULT + 1) {
                  this.set(x, VAULT + 1, z, this.rough); // over the vault, under the house
               }
            }
         }
      }
      for (int i = 0; i < CELLARS.length; i++) {
         int[] c = CELLARS[i];
         boolean alongX = c[2] - c[0] >= c[3] - c[1];
         for (int x = c[0]; x <= c[2]; x++) {
            for (int z = c[1]; z <= c[3]; z++) {
               this.set(x, LOW, z, floor);
               this.air(x, z, LOW + 1, VAULT - 1);
               // a low barrel vault along the longer side, a rib now and then
               int side = alongX ? Math.min(z - c[1], c[3] - z) : Math.min(x - c[0], c[2] - x), run = alongX ? x - c[0] : z - c[1];
               boolean lower = alongX ? z - c[1] < c[3] - z : x - c[0] < c[2] - x;
               Direction out = alongX ? lower ? N : S : lower ? W : E;
               if (side == 0) {
                  this.set(x, VAULT - 1, z, WasteKit.under(run % 3 == 1 ? Blocks.STONE_BRICK_STAIRS : Blocks.COBBLESTONE_STAIRS, out));
               }
               this.set(x, VAULT, z, run % 3 == 1 ? Blocks.STONE_BRICKS.defaultBlockState() : wall.at(x, this.y0 + VAULT, z));
            }
         }
      }
      // knocked through from one to the next, never quite in line
      this.through(4, -30, 4, -29);
      this.through(12, -31, 12, -30);
      this.through(19, -28, 19, -27);
      this.through(24, -21, 25, -21);
      this.through(28, -14, 29, -14);
      this.through(30, -6, 31, -6);
      this.through(28, 1, 29, 1);
      this.through(24, 7, 24, 8);

      this.openCellar();
      this.hatch();
      this.marketStair();
      this.fittings();
   }

   /** A hole a mason makes who is in a hurry, with a beam over it. */
   private void through(int x0, int z0, int x1, int z1) {
      boolean acrossX = x0 == x1;
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            this.set(x, LOW, z, Blocks.COBBLESTONE);
            this.air(x, z, LOW + 1, LOW + 3);
            this.set(x, LOW + 4, z, WasteKit.log(Blocks.STRIPPED_DARK_OAK_LOG, acrossX ? Z : X));
            // the vaults' feet on both sides of it are cut away as well
            for (int d = -1; d <= 1; d += 2) {
               this.air(acrossX ? x + d : x, acrossX ? z : z + d, LOW + 1, LOW + 3);
            }
         }
      }
   }

   /** The first way down: a cellar whose floor above has fallen in, open to the sky, its own stair still good. */
   private void openCellar() {
      int[] c = CELLARS[0];
      for (int x = c[0]; x <= c[2]; x++) {
         for (int z = c[1]; z <= c[3]; z++) {
            this.air(x, z, VAULT - 1, 6);
         }
      }
      // two joists still lie across
      this.k.beam(-2, this.y0, -29, 3, this.y0, -29, Blocks.STRIPPED_DARK_OAK_LOG);
      this.k.beam(-2, this.y0, -31, 1, this.y0 - 2, -31, Blocks.DARK_OAK_LOG);
      int[][] steps = {{-1, -26}, {0, -26}, {1, -26}, {2, -26}, {3, -26}, {3, -27}, {3, -28}};
      this.down(-2, -26, steps);
      for (int[] b : new int[][] {{0, -30, 1}, {-1, -29, 1}, {-2, -30, 2}, {-2, -31, 1}, {1, -29, 1}}) {
         for (int h = 1; h <= b[2]; h++) {
            this.set(b[0], LOW + h, b[1], this.rough);
         }
         this.set(b[0], LOW + b[2] + 1, b[1], this.k.chance(b[0], 5, b[1]) < 0.5 ? Blocks.MOSS_CARPET : Blocks.FERN);
         if (this.k.chance(b[0], 5, b[1]) >= 0.5) {
            this.set(b[0], LOW + b[2], b[1], Blocks.MOSS_BLOCK);
         }
      }
   }

   /** Steps down from a landing level with the middle's ground, solid below, each half a block at a time. */
   private void down(int lx, int lz, int[][] steps) {
      for (int h = LOW; h <= 0; h++) {
         this.set(lx, h, lz, this.rough);
      }
      this.air(lx, lz, 1, 4);
      int px = lx, pz = lz;
      for (int i = 0; i < steps.length; i++) {
         int x = steps[i][0], z = steps[i][1], h = -i;
         for (int y = LOW; y < h; y++) {
            this.set(x, y, z, this.rough);
         }
         this.set(x, h, z, WasteKit.stair(this.k.chance(x, h, z) < 0.25 ? Blocks.MOSSY_COBBLESTONE_STAIRS : Blocks.COBBLESTONE_STAIRS, Direction.getNearest(px - x, 0, pz - z)));
         px = x;
         pz = z;
      }
   }

   /** The second: a hatch in a kitchen floor, and a ladder. */
   private void hatch() {
      int x = 24, z = -18, top = 0;
      for (int h = 3; h > -3; h--) {
         if (this.solid(x, h, z)) {
            top = h;
            break;
         }
      }
      for (int h = LOW + 1; h <= top; h++) {
         this.set(x - 1, h, z, this.solid(x - 1, h, z) ? this.k.p.get(x - 1, this.y0 + h, z) : this.rough.at(x - 1, this.y0 + h, z));
         this.set(x, h, z, WasteKit.ladder(E));
      }
      this.air(x, z, top + 1, top + 3);
      this.set(x + 1, top, z, Blocks.STONE_BRICKS);
      this.set(x, top, z - 1, Blocks.STONE_BRICKS);
      this.set(x, top, z + 1, Blocks.STONE_BRICKS);
      this.air(x + 1, z, top + 1, top + 3);
      this.set(x, top + 1, z - 1, flap(Blocks.SPRUCE_TRAPDOOR, S));
   }

   /** The third: broad steps down from the market, where the barrels were rolled. */
   private void marketStair() {
      for (int z = 8; z <= 9; z++) {
         int[][] steps = new int[7][];
         for (int i = 0; i < 7; i++) {
            steps[i] = new int[] {11 + i, z};
         }
         for (int x = 11; x <= 17; x++) {
            this.air(x, z, LOW + 1, x < 16 ? 3 : -2);
         }
         this.down(10, z, steps);
         this.air(17, z, LOW + 2, LOW + 4);
      }
      for (int x = 10; x <= 17; x++) {
         for (int z = 7; z <= 10; z += 3) {
            for (int h = LOW; h <= Math.max(0, this.g(x, z)); h++) {
               this.set(x, h, z, this.rough);
            }
            if (x > 10 && x < 17) {
               int h = Math.max(0, this.g(x, z)) + 1;
               this.set(x, h, z, this.k.chance(x, 6, z) < 0.75 ? WasteKit.slab(Blocks.SMOOTH_STONE_SLAB, false) : Blocks.MOSS_CARPET.defaultBlockState());
            }
         }
      }
      for (int z = 8; z <= 9; z++) { // the ground over its foot
         for (int x = 16; x <= 17; x++) {
            this.set(x, -1, z, Blocks.STONE_BRICKS);
            this.set(x, 0, z, Blocks.STONE_BRICKS);
         }
         this.set(15, 0, z, WasteKit.AIR);
      }
      this.set(16, -2, 8, WasteKit.AIR);
      this.set(16, -2, 9, WasteKit.AIR);
   }

   private void barrel(int x, int h, int z, Direction face) {
      this.set(x, h, z, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, face));
   }

   /** What was in them. Each cellar was another house's. */
   private void fittings() {
      int f = LOW + 1;
      // 2: coal and kindling
      for (int[] b : new int[][] {{5, -33, 2}, {6, -33, 1}, {5, -32, 1}, {7, -33, 1}}) {
         for (int h = 0; h < b[2]; h++) {
            this.set(b[0], f + h, b[1], Blocks.COAL_BLOCK);
         }
      }
      this.set(10, f, -33, WasteKit.log(Blocks.SPRUCE_LOG, X));
      this.set(11, f, -33, WasteKit.log(Blocks.SPRUCE_LOG, X));
      this.set(11, f + 1, -33, WasteKit.log(Blocks.SPRUCE_LOG, X));
      this.set(11, f, -28, Blocks.MOSS_CARPET);
      this.set(10, f + 1, -33, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 2).setValue(CandleBlock.LIT, true));
      // 3: casks along the wall, on their racks
      for (int x = 13; x <= 17; x++) {
         this.set(x, f, -32, (x & 1) != 0 ? WasteKit.log(Blocks.STRIPPED_SPRUCE_LOG, Y) : WasteKit.slab(Blocks.SPRUCE_SLAB, true));
         if (x != 15) {
            this.barrel(x, f + 1, -32, S);
         }
      }
      this.k.chest(18, this.y0 + f, -26, W, "ruin");
      this.set(15, VAULT - 1, -29, hanging());
      // 4: a larder: shelves and jars, a table
      for (int z = -28; z <= -26; z++) {
         this.set(25, f + 1, z, WasteKit.slab(Blocks.SPRUCE_SLAB, true));
      }
      this.set(25, f + 2, -28, Blocks.FLOWER_POT);
      this.set(25, f + 2, -26, Blocks.DECORATED_POT);
      this.set(25, f, -28, Blocks.DECORATED_POT);
      this.set(20, f, -22, Blocks.DECORATED_POT);
      this.set(21, f, -22, Blocks.COMPOSTER);
      // 5: a cooper's bench under the hatch
      this.set(30, f, -20, Blocks.CRAFTING_TABLE);
      this.set(29, f, -20, WasteKit.slab(Blocks.DARK_OAK_SLAB, true));
      this.set(28, f, -20, WasteKit.slab(Blocks.DARK_OAK_SLAB, true));
      this.set(29, f + 1, -20, Blocks.LANTERN);
      this.barrel(30, f, -15, Direction.UP);
      this.barrel(30, f, -16, W);
      // 6: two looms and wool that has gone grey
      this.set(26, f, -13, Blocks.LOOM.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, S));
      this.set(27, f, -13, Blocks.LOOM.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, S));
      this.set(32, f, -7, Blocks.LIGHT_GRAY_WOOL);
      this.set(32, f + 1, -7, Blocks.WHITE_CARPET);
      this.set(31, f, -7, Blocks.LIGHT_GRAY_CARPET);
      this.set(26, f, -7, Blocks.COBWEB);
      this.set(29, VAULT - 1, -10, hanging());
      this.set(26, VAULT - 2, -12, Blocks.COBWEB);
      // 7: somebody's strongroom, with a grille that is not locked any more
      this.k.chest(32, this.y0 + f, -2, W, "vault");
      this.set(32, f, -4, Blocks.POLISHED_ANDESITE);
      this.set(32, f + 1, -4, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 3).setValue(CandleBlock.LIT, true));
      this.set(32, f, 0, Blocks.POLISHED_ANDESITE);
      for (int h = f; h <= VAULT - 2; h++) {
         this.set(30, h, -4, Blocks.IRON_BARS);
         this.set(30, h, -5, Blocks.IRON_BARS);
         this.set(30, h, 0, Blocks.IRON_BARS);
         this.set(30, h, -1, Blocks.IRON_BARS);
      }
      // the way in from 6 comes out in the strongroom's own corner: the grille stands open there
      for (int h = f; h <= VAULT - 2; h++) {
         this.set(30, h, -5, WasteKit.AIR);
      }
      // 8: half the vault has come down
      for (int x = 25; x <= 31; x++) {
         for (int z = 5; z <= 8; z++) {
            double heap = 2.9 - 0.9 * Math.hypot(x - 30.5, z - 7.6) + 0.6 * this.k.noise(x, z, 2, 21);
            for (int h = 0; h < Math.min(3, (int)Math.round(heap)); h++) {
               this.set(x, f + h, z, this.rough);
            }
         }
      }
      this.set(25, f, 2, Blocks.DECORATED_POT);
      this.set(31, f, 2, Blocks.LANTERN);
      this.set(26, VAULT - 1, 5, Blocks.HANGING_ROOTS);
      this.set(28, VAULT - 1, 6, Blocks.HANGING_ROOTS);
      // 9: the inn's, if there was one: casks both sides of the steps' foot
      for (int z = 11; z <= 12; z++) {
         this.barrel(18, f, z, E);
      }
      this.barrel(18, f + 1, 12, E);
      this.barrel(19, f, 12, N);
      this.k.chest(23, this.y0 + f, 12, W, "cache");
      this.set(21, VAULT - 1, 9, hanging());
      this.set(22, f, 6, WasteKit.stair(Blocks.SPRUCE_STAIRS, N));
      // up in the town: in what is left of a hearth
      int b = 0;
      while (this.solid(16, b, -8)) {
         b++;
      }
      this.k.chest(16, this.y0 + b, -8, W, "cache");
   }

   // ---- words

   /** Three posts older than the wooden ones, of stone: the name of the street, and the way it runs. */
   private void posts() {
      this.post(-7, -1, "Long Street", 4, -18, N);
      this.post(17, -13, "Crooked Row", 22, -6, W);
      this.post(1, 16, "Quay Street", 4, 40, E);
   }

   private void post(int x, int z, String street, int tx, int tz, Direction face) {
      int g = this.g(x, z);
      this.k.foot(x, z, this.y0 + g + 1, WasteKit.of(Blocks.CHISELED_STONE_BRICKS));
      this.set(x, g + 2, z, Blocks.POLISHED_DIORITE);
      this.set(x, g + 3, z, WasteKit.slab(Blocks.SMOOTH_STONE_SLAB, false));
      Direction right = face.getCounterClockWise();
      double r = (tx - x) * right.getStepX() + (tz - z) * right.getStepZ(), ahead = -((tx - x) * face.getStepX() + (tz - z) * face.getStepZ());
      String arrow = Math.abs(r) >= Math.abs(ahead) ? r > 0 ? "-->" : "<--" : ahead > 0 ? "^" : "v";
      int bx = x + face.getStepX(), bz = z + face.getStepZ();
      this.air(bx, bz, Math.max(this.g(bx, bz), g) + 1, g + 3);
      this.sign(bx, g + 2, bz, face, "", street, arrow, "");
   }

   private void number(int x, int h, int z, Direction face, String text) {
      if (this.solid(x - face.getStepX(), h, z - face.getStepZ())) {
         this.sign(x, h, z, face, "", text, "", "");
      }
   }

   private void sign(int x, int h, int z, Direction face, String... lines) {
      CompoundTag tag = new CompoundTag();
      tag.putString("id", "minecraft:sign");
      tag.put("front_text", text(lines));
      tag.put("back_text", text("", "", "", ""));
      tag.putBoolean("is_waxed", true);
      this.k.p.set(x, this.y0 + h, z, Blocks.BIRCH_WALL_SIGN.defaultBlockState().setValue(WallSignBlock.FACING, face), tag);
   }

   private static CompoundTag text(String... lines) {
      CompoundTag tag = new CompoundTag();
      ListTag list = new ListTag();
      for (String s : lines) {
         list.add(StringTag.valueOf("\"" + s + "\""));
      }
      tag.put("messages", list);
      tag.putString("color", "black");
      tag.putBoolean("has_glowing_text", false);
      return tag;
   }

   // ---- what has grown since

   private void green() {
      this.birch(-9, -26, 9);
      this.birch(12, 25, 8);
      this.birch(29, 5, 7);
      this.birch(-11, 19, 9);
      for (int[] b : new int[][] {{-8, -18}, {6, -10}, {1, -2}, {8, -31}, {17, -29}, {22, -25}, {29, -16}, {31, -11}, {29, -3}, {22, 11}, {13, -10}, {-11, 7}, {-3, 23}, {24, 18}, {-4, 33}, {10, 34}, {23, 30}, {-14, -24}, {-29, 8},
            {-31, -14}, {35, -10}, {36, 6}, {30, 14}, {15, 31}, {-17, 26}, {-19, -28}, {-28, -26}, {0, -36}, {22, -33}, {-36, 3}}) {
         this.bush(b[0], b[1]);
      }
      for (int x = -41; x <= 41; x++) {
         for (int z = -41; z <= 41; z++) {
            if (!in(x, z, 0)) {
               continue;
            }
            int h = 6;
            while (h > -7 && this.k.p.get(x, this.y0 + h, z) != null && this.k.p.get(x, this.y0 + h, z).isAir()) {
               h--;
            }
            if (h == 6) {
               continue; // nothing of ours, or something tall
            }
            BlockState on = this.k.p.get(x, this.y0 + h, z), here = this.k.p.get(x, this.y0 + h + 1, z);
            if (on == null || here == null || !here.isAir()) {
               continue;
            }
            double u = this.k.chance(x, 41, z), lush = this.k.noise(x, z, 6, 11);
            boolean soil = on.is(Blocks.MOSS_BLOCK) || on.is(Blocks.GRASS_BLOCK), poor = on.is(Blocks.COARSE_DIRT) || on.is(Blocks.GRAVEL) || on.is(Blocks.PACKED_MUD), way = street(x, z) < -0.7;
            if (soil && u < (way ? 0.3 : 0.62 + 0.2 * lush)) {
               BlockState over = this.k.p.get(x, this.y0 + h + 2, z);
               if (!way && u < 0.1 && lush > 0 && over != null && over.isAir()) {
                  Block tall = u < 0.06 ? Blocks.LARGE_FERN : Blocks.TALL_GRASS;
                  this.set(x, h + 1, z, tall);
                  this.set(x, h + 2, z, tall.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER));
               } else if (way) {
                  this.set(x, h + 1, z, u < 0.18 ? Blocks.SHORT_GRASS : Blocks.MOSS_CARPET);
               } else {
                  this.set(x, h + 1, z, u < 0.3 ? Blocks.SHORT_GRASS : u < 0.42 ? Blocks.FERN : u < 0.46 ? Blocks.OXEYE_DAISY : u < 0.5 ? Blocks.CORNFLOWER : u < 0.53 ? Blocks.AZURE_BLUET : u < 0.55 ? Blocks.FLOWERING_AZALEA : Blocks.MOSS_CARPET);
               }
            } else if (poor && u < 0.1 && !on.is(Blocks.GRAVEL)) {
               this.set(x, h + 1, z, Blocks.MOSS_CARPET);
            } else if (on.is(Blocks.MOSSY_COBBLESTONE) && u < 0.22) {
               this.set(x, h + 1, z, Blocks.MOSS_CARPET);
            }
         }
      }
   }

   /** A birch that came up through somebody's floor. */
   private void birch(int x, int z, int high) {
      int g = this.floor(x, z);
      for (int h = 0; h <= high; h++) {
         this.set(x, g + h, z, h == 0 ? Blocks.ROOTED_DIRT.defaultBlockState() : WasteKit.log(Blocks.BIRCH_LOG, Y));
      }
      for (int dx = -3; dx <= 3; dx++) {
         for (int dz = -3; dz <= 3; dz++) {
            for (int h = high - 3; h <= high + 2; h++) {
               double d = Math.sqrt(dx * dx + dz * dz + 0.9 * (h - high + 0.4) * (h - high + 0.4));
               if (d < 2.9 - 0.8 * this.k.chance(x + dx, h, z + dz) && in(x + dx, z + dz, 0) && !this.solid(x + dx, g + h, z + dz)) {
                  this.set(x + dx, g + h, z + dz, leaves(Blocks.BIRCH_LEAVES));
               }
            }
         }
      }
   }

   /** The highest thing of ours or the land's that one can stand on, below any roof. */
   private int floor(int x, int z) {
      int h = 7;
      while (h > -8 && !this.solid(x, h, z)) {
         h--;
      }
      return h;
   }

   private void bush(int x, int z) {
      int c = this.floor(x, z);
      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            int h = this.floor(x + dx, z + dz);
            if (Math.abs(dx) + Math.abs(dz) < 2 && Math.abs(h - c) < 2 && in(x + dx, z + dz, 0) && street(x + dx, z + dz) > 0) {
               this.set(x + dx, h + 1, z + dz, leaves(this.k.chance(x + dx, 5, z + dz) < 0.3 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES));
            }
         }
      }
      if (this.solid(x, c + 1, z) && street(x, z) > 0) {
         this.set(x, c + 2, z, leaves(Blocks.AZALEA_LEAVES));
      }
   }

   // ---- who is there

   private void guards() {
      this.guard(0, -13, -1, 0);
      this.guard(0, -13, -1, -9);
      this.guard(0, -23, ROOF + 1, -4);
      this.guard(0, -21, TOP + 1, -11);
      this.guard(1, 9, 2, 13);
      this.guard(1, 1, 2, 9);
      this.guard(1, 6, 2, 6);
      this.guard(1, 12, 2, -16);
      this.guard(2, 15, LOW + 1, -28);
      this.guard(2, 8, LOW + 1, -30);
      this.guard(2, 23, LOW + 1, -25);
      this.guard(3, 28, LOW + 1, -2);
      this.guard(3, 29, LOW + 1, -10);
      this.guard(3, 27, LOW + 1, 4);
   }

   private void guard(int company, int x, int h, int z) {
      this.k.guard(company, x, this.y0 + h, z);
   }
}
