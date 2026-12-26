package com.sololeveling;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/** The mountain: a valley, two terraces, and a summit that is a drum's skin. Steps are parts of circles round the summit's middle. */
final class GateC6Place {
   /** The summit's middle, and how far its skin, the second and the first terrace reach from it. */
   static final double MID = -28, SKIN = 20.5, UPPER = 34, LOWER = 50;
   /** What one stands on: valley, first terrace, second, skin. */
   static final int VALLEY = 0, FIRST = 4, SECOND = 9, TOP = 14;
   /** No ground here. */
   static final int NONE = -100;
   private static final int WIDE = 60, X0 = -WIDE, Z0 = -62, Z1 = 56;

   record Area(double x, double z, double r, int level) {
   }

   /** Stairs, 5 wide, going up to the north: middle, the step of the terrace they lead to, how many. */
   record Stair(int x, int top, int high, int steps) {
   }

   /** A drum as large as a house, its skin to the south: middle of its body, the ground it stands on. */
   record House(int x, int z, int level) {
      /** Where its skin is, and where its ring starts. */
      double front() {
         return this.z + 2.62;
      }
   }

   private static final GateC6Place[] BOTH = {new GateC6Place(0), new GateC6Place(1)};
   final int arrangement;
   final Area first, second;
   final Stair[] stairs;
   final House[] houses;
   /** Where the rattle lies. */
   final int[] toy;
   private final double[][] path;
   private final int[] tops;

   private GateC6Place(int arrangement) {
      this.arrangement = arrangement;
      boolean one = arrangement == 1;
      Area west = new Area(-30, 5, 8, FIRST);
      this.first = one ? new Area(31, 28, 8.5, VALLEY) : west;
      this.second = one ? west : new Area(23.5, -15, 6, SECOND);
      this.stairs = new Stair[] {one ? new Stair(20, 16, FIRST, 4) : new Stair(14, 19, FIRST, 4), new Stair(-24, -7, SECOND, 5), new Stair(0, -8, TOP, 5)};
      House a = new House(-13, 7, FIRST), b = new House(14, 7, FIRST), c = new House(-14, -7, SECOND), d = new House(14, -7, SECOND);
      this.houses = one ? new House[] {a, b, c, d, new House(34, 15, VALLEY)} : new House[] {a, b, c, d};
      this.toy = one ? new int[] {40, -14} : new int[] {-44, 10};
      double[][] up = {{-24, 9}, {-24, -1}, {-24, -9}, {-15, 0}, {0, 1}, {0, -3}};
      double[][] way = one ? new double[][] {{0, 44}, {10, 36}, {20, 28}, {20, 19}, {20, 14}, {13, 14.5}, {-12, 14.5}} : new double[][] {{0, 44}, {8, 34}, {14, 28}, {14, 22}, {14, 17}, {5, 15.5}, {-12, 14}};
      this.path = new double[way.length + up.length][];
      System.arraycopy(way, 0, this.path, 0, way.length);
      System.arraycopy(up, 0, this.path, way.length, up.length);
      this.tops = new int[(2 * WIDE + 1) * (Z1 - Z0 + 1)];
      for (int x = X0; x <= WIDE; x++) {
         for (int z = Z0; z <= Z1; z++) {
            this.tops[(x - X0) * (Z1 - Z0 + 1) + z - Z0] = this.height(x, z);
         }
      }
   }

   static GateC6Place of(int arrangement) {
      return BOTH[arrangement & 1];
   }

   // ---------------------------------------------------------------- where things are

   static double noise(double x, double z, double size, int seed) {
      return GateB3Place.noise(x, z, size, seed + 60);
   }

   static double hash(int a, int b, int c) {
      return GateB3Place.hash(a, b, c + 60);
   }

   static double far(double x, double z) {
      return Math.hypot(x, z - MID);
   }

   /** Degrees from due south, 0 to 180. */
   static double turn(double x, double z) {
      return Math.abs(Math.toDegrees(Math.atan2(x, z - MID)));
   }

   /** The top block's height, {@link #NONE} where there is none. */
   int top(int x, int z) {
      return x < X0 || x > WIDE || z < Z0 || z > Z1 ? NONE : this.tops[(x - X0) * (Z1 - Z0 + 1) + z - Z0];
   }

   /** The height a hunter stands at here. */
   int stand(double x, double z) {
      return this.top((int)Math.round(x), (int)Math.round(z)) + 1;
   }

   boolean safe(double x, double y, double z) {
      int top = this.top((int)Math.round(x), (int)Math.round(z));
      return top > NONE && y > top + 0.4 && Math.abs(x) < 50 && z < 46 && (far(x, z) < SKIN - 1.5 || turn(x, z) < 108);
   }

   /** Not where a wall's line must be true: at stairs and great drums. */
   private double loose(double x, double z) {
      double near = 99;
      for (Stair s : this.stairs) {
         near = Math.min(near, Math.max(Math.abs(x - s.x) - 3, Math.abs(z - s.top - 2) - 4));
      }
      for (House h : this.houses) {
         near = Math.min(near, Math.max(Math.abs(x - h.x) - 7, Math.abs(z - h.z) - 5));
      }
      return Math.clamp(near / 4, 0.0, 1.0);
   }

   private int height(int x, int z) {
      double d = far(x, z), a = turn(x, z);
      if (d <= SKIN) {
         return TOP - 1;
      }
      if (Math.abs(x) > 52.5 + 2.5 * noise(x, z, 6, 2) || z > 47.5 + 3 * noise(x, z, 6, 3) || z < -59) {
         return NONE;
      }
      if (a > 130 + 14 * noise(x, z, 9, 4)) {
         return NONE; // in the north it falls away under the skin's rim
      }
      for (Stair s : this.stairs) {
         int dx = Math.abs(x - s.x), up = z - s.top;
         if (dx <= 3 && up >= -5 && up < s.steps) {
            int natural = this.step(d, 0);
            int here = s.high - 1 - Math.max(0, up);
            return dx <= 2 ? here : Math.max(here, natural);
         }
      }
      int top = this.step(d, 2.6 * (noise(x, z, 9, 1) - 0.5) * this.loose(x, z));
      double rock = (a - 106 - 6 * noise(x, z, 5, 5)) * d * 0.0175;
      if (rock > 0) {
         top += (int)Math.min(10 + 6 * noise(x, z, 4, 6), 1 + rock * (0.9 + 0.7 * noise(x, z, 3, 7)));
      }
      return top;
   }

   private int step(double d, double wobble) {
      return (d + wobble < UPPER ? SECOND : d + wobble < LOWER ? FIRST : VALLEY) - 1;
   }

   private boolean rock(int x, int z) {
      return far(x, z) > SKIN && this.top(x, z) > this.step(far(x, z), 0) + 1 && turn(x, z) > 100;
   }

   private double way(double x, double z) {
      double best = 99;
      for (int i = 0; i + 1 < this.path.length; i++) {
         best = Math.min(best, line(x, z, this.path[i], this.path[i + 1]));
      }
      if (this.arrangement == 0) {
         best = Math.min(best, line(x, z, new double[] {0, 1}, new double[] {22, -10}));
      }
      return best;
   }

   private static double line(double x, double z, double[] a, double[] b) {
      double dx = b[0] - a[0], dz = b[1] - a[1], t = Math.clamp(((x - a[0]) * dx + (z - a[1]) * dz) / (dx * dx + dz * dz), 0.0, 1.0);
      return Math.hypot(x - a[0] - t * dx, z - a[1] - t * dz);
   }

   private boolean busy(double x, double z, double more) {
      if (Math.hypot(x, z - 42) < 7 + more || Math.hypot(x - this.first.x, z - this.first.z) < this.first.r + 1 + more || Math.hypot(x - this.second.x, z - this.second.z) < this.second.r + 1 + more
         || Math.hypot(x - this.toy[0], z - this.toy[1]) < 4 + more || this.way(x, z) < 2.4 + more) {
         return true;
      }
      for (House h : this.houses) {
         if (Math.abs(x - h.x) < 7 + more && z - h.z > -5 - more && z - h.z < 7 + more) {
            return true;
         }
      }
      return false;
   }

   /** Water fields: shallow, square, with grass between them. */
   private boolean field(int x, int z) {
      double d = far(x, z);
      int top = this.top(x, z);
      if (d < SKIN + 2 || top == NONE || turn(x, z) > 98 || this.busy(x, z, 0.4)) {
         return false;
      }
      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            if (this.top(x + dx, z + dz) != top) {
               return false;
            }
         }
      }
      double a = Math.toDegrees(Math.atan2(x, z - MID));
      if (d > LOWER) {
         return Math.floorMod(x, 9) != 0 && Math.floorMod(z + x / 9, 6) != 0;
      }
      return Math.floorMod((int)Math.round(d), 5) != 0 && Math.floorMod((int)Math.floor(a * d * 0.0175), 11) != 0;
   }

   // ---------------------------------------------------------------- blocks

   static BlockState slab(Block block, boolean top) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
   }

   static BlockState stair(Block block, Direction to) {
      return block.defaultBlockState().setValue(StairBlock.FACING, to);
   }

   static BlockState log(Block block, Direction.Axis axis) {
      return block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   private static BlockState leaves(Block block) {
      return block.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
   }

   void build(FloorCanvas c) {
      this.ground(c);
      this.steps(c);
      for (House h : this.houses) {
         house(c, h);
      }
      this.trees(c);
      this.lamps(c);
      this.green(c);
      this.creepers(c);
      this.rim(c);
   }

   private void ground(FloorCanvas c) {
      int[][] round = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
      for (int x = X0; x <= WIDE; x++) {
         for (int z = Z0; z <= Z1; z++) {
            int top = this.top(x, z);
            if (top == NONE) {
               continue;
            }
            double d = far(x, z);
            int low = top - 1;
            boolean open = false;
            for (int[] r : round) {
               int next = this.top(x + r[0], z + r[1]);
               open |= next == NONE;
               low = Math.min(low, next == NONE ? -9 : next);
            }
            boolean water = this.field(x, z), rock = this.rock(x, z);
            for (int y = low; y < top; y++) {
               c.set(x, y, z, d <= SKIN ? this.stave(x, y, z) : rock || y < -1 ? this.stone(x, y, z) : y >= top - 1 && !this.edge(x, z, y) ? Blocks.DIRT : this.wall(x, y, z));
            }
            if (d <= SKIN) {
               c.set(x, top, z, this.hide(x, z, d));
               if (d > SKIN - 1) {
                  c.set(x, top + 1, z, d > SKIN - 1 && (int)Math.round(Math.toDegrees(Math.atan2(x, z - MID)) + 360) % 15 < 3 ? Blocks.WAXED_CUT_COPPER_SLAB : Blocks.MANGROVE_SLAB);
               }
            } else if (water) {
               c.set(x, top - 1, z, Blocks.MUD);
               c.set(x, top, z, Blocks.WATER);
            } else if (rock) {
               c.set(x, top, z, hash(x, z, 10) > 0.62 ? Blocks.MOSS_BLOCK : this.stone(x, top, z));
            } else {
               c.set(x, top, z, this.turf(x, z, open));
            }
         }
      }
   }

   /** Whether this block of a column can be seen from the side. */
   private boolean edge(int x, int z, int y) {
      return this.top(x + 1, z) < y || this.top(x - 1, z) < y || this.top(x, z + 1) < y || this.top(x, z - 1) < y;
   }

   private Block turf(int x, int z, boolean open) {
      double w = this.way(x, z), h = hash(x, z, 11), n = noise(x, z, 6, 12);
      if (w < 1.2 + 0.7 * h) {
         return h > 0.8 ? Blocks.COBBLESTONE : h > 0.55 ? Blocks.TUFF : h > 0.42 ? Blocks.MOSSY_COBBLESTONE : n > 0.6 ? Blocks.STONE : Blocks.ANDESITE;
      }
      if (open || w < 2.5 && h > 0.6) {
         return h > 0.5 ? Blocks.MOSSY_COBBLESTONE : Blocks.MOSS_BLOCK;
      }
      if (this.edge(x, z, this.top(x, z))) {
         return h > 0.55 ? Blocks.MOSSY_STONE_BRICKS : Blocks.STONE_BRICKS;
      }
      return n > 0.74 ? Blocks.MOSS_BLOCK : n < 0.16 && h > 0.5 ? Blocks.ROOTED_DIRT : Blocks.GRASS_BLOCK;
   }

   private Block wall(int x, int y, int z) {
      double h = hash(x + y * 31, z, 13), n = noise(x + y * 0.8, z - y * 0.6, 5, 14);
      return n > 0.62 ? h > 0.5 ? Blocks.MOSSY_STONE_BRICKS : Blocks.MOSSY_COBBLESTONE : h > 0.9 ? Blocks.CRACKED_STONE_BRICKS : h > 0.7 ? Blocks.ANDESITE : h > 0.55 ? Blocks.COBBLESTONE : Blocks.STONE_BRICKS;
   }

   private Block stone(int x, int y, int z) {
      double n = noise(x + y * 0.5, z - y * 0.9, 6, 15), h = hash(x + y * 17, z, 16);
      return n > 0.66 ? h > 0.5 ? Blocks.MOSSY_COBBLESTONE : Blocks.TUFF : n < 0.34 ? Blocks.ANDESITE : h > 0.8 ? Blocks.COBBLESTONE : Blocks.STONE;
   }

   /** The summit's side: staves between two hoops. */
   private Block stave(int x, int y, int z) {
      if (y < 6) {
         return this.stone(x, y, z);
      }
      if (y == 6 || y == 9 || y == 12) {
         return y == 9 ? Blocks.DARK_OAK_PLANKS : Blocks.POLISHED_BLACKSTONE;
      }
      return Math.floorMod((int)Math.floor(Math.toDegrees(Math.atan2(x, z - MID)) / 5.6), 3) == 0 ? Blocks.STRIPPED_MANGROVE_WOOD : Blocks.MANGROVE_PLANKS;
   }

   /** The skin: pale, sewn together from three hides, and on it the ring that does not close. */
   private Block hide(int x, int z, double d) {
      if (d > SKIN - 1) {
         return Blocks.MANGROVE_PLANKS;
      }
      double a = Math.toDegrees(Math.atan2(x, z - MID));
      if (d >= 10.6 && d < 13.2 && !(a > 100 && a < 165)) {
         return hash(x, z, 17) > 0.86 ? Blocks.GRAY_TERRACOTTA : Blocks.BLACK_TERRACOTTA;
      }
      if (d < 3.4) {
         return hash(x, z, 18) > 0.8 ? Blocks.TERRACOTTA : Blocks.RED_TERRACOTTA;
      }
      // seams
      double seam = Math.min(Math.abs(x * 0.94 + (z - MID) * 0.34 - 6.5), Math.abs(x * 0.94 + (z - MID) * 0.34 + 7.5));
      if (seam < 0.5 && Math.floorMod(z, 3) != 0) {
         return Blocks.STRIPPED_BIRCH_WOOD;
      }
      return noise(x, z, 8, 19) > 0.66 && hash(x, z, 20) > 0.4 ? Blocks.BIRCH_PLANKS : Blocks.SMOOTH_SANDSTONE;
   }

   private void steps(FloorCanvas c) {
      for (Stair s : this.stairs) {
         for (int k = 0; k < s.steps; k++) {
            int y = s.high - 1 - k, z = s.top + k;
            for (int x = s.x - 2; x <= s.x + 2; x++) {
               double h = hash(x, z, 21);
               c.set(x, y, z, stair(h > 0.75 ? Blocks.MOSSY_STONE_BRICK_STAIRS : h > 0.5 ? Blocks.ANDESITE_STAIRS : Blocks.STONE_BRICK_STAIRS, Direction.NORTH));
               c.set(x, y + 1, z, Blocks.AIR);
            }
            for (int side = -3; side <= 3; side += 6) {
               if (this.top(s.x + side, z) == y) {
                  c.set(s.x + side, y, z, Blocks.STONE_BRICKS);
                  c.set(s.x + side, y + 1, z, slab(Blocks.STONE_BRICK_SLAB, false));
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- the great drums

   /** Barrel, frame and roof; the skin in front of it is carved. 13 wide with its eaves, 13 high. */
   private static void house(FloorCanvas c, House h) {
      int x = h.x, z = h.z, y = h.level;
      for (int dx = -6; dx <= 6; dx++) {
         for (int dz = -4; dz <= 4; dz++) {
            c.set(x + dx, y - 1, z + dz, Math.abs(dx) == 6 || Math.abs(dz) == 4 ? Blocks.POLISHED_ANDESITE : hash(x + dx, z + dz, 22) > 0.8 ? Blocks.MOSSY_STONE_BRICKS : Blocks.STONE_BRICKS);
         }
      }
      int mid = y + 4;
      for (int dz = -2; dz <= 2; dz++) {
         for (int dx = -4; dx <= 4; dx++) {
            for (int dy = -4; dy <= 4; dy++) {
               double d = Math.hypot(dx, dy);
               if (d > 3.7) {
                  continue;
               }
               if (d > 2.7) {
                  c.set(x + dx, mid + dy, z + dz, Math.abs(dz) == 1 ? log(Blocks.STRIPPED_MANGROVE_WOOD, Direction.Axis.Z) : dz == 0 ? Blocks.MANGROVE_PLANKS.defaultBlockState() : Blocks.DARK_OAK_PLANKS.defaultBlockState());
               } else if (Math.abs(dz) == 2) {
                  c.set(x + dx, mid + dy, z + dz, Blocks.SMOOTH_SANDSTONE);
               }
            }
         }
      }
      for (int dz = -1; dz <= 1; dz += 2) {
         for (int dx = -5; dx <= 5; dx++) {
            c.set(x + dx, y, z + dz, log(Blocks.DARK_OAK_LOG, Direction.Axis.X));
         }
         c.set(x - 3, y + 1, z + dz, stair(Blocks.DARK_OAK_STAIRS, Direction.WEST));
         c.set(x + 3, y + 1, z + dz, stair(Blocks.DARK_OAK_STAIRS, Direction.EAST));
      }
      for (int sx = -1; sx <= 1; sx += 2) {
         for (int dz = -2; dz <= 2; dz += 4) {
            for (int dy = 0; dy < 9; dy++) {
               c.set(x + sx * 5, y + dy, z + dz, dy == 0 ? Blocks.POLISHED_BLACKSTONE : Blocks.DARK_OAK_LOG);
            }
         }
         for (int dz = -1; dz <= 1; dz++) {
            c.set(x + sx * 5, y + 8, z + dz, log(Blocks.STRIPPED_MANGROVE_LOG, Direction.Axis.Z));
         }
         c.set(x + sx * 5, y + 8, z + 3, Blocks.SPRUCE_FENCE);
         c.set(x + sx * 5, y + 7, z + 3, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      }
      for (int dz = -2; dz <= 2; dz += 4) {
         for (int dx = -6; dx <= 6; dx++) {
            c.set(x + dx, y + 8, z + dz, log(Blocks.STRIPPED_MANGROVE_LOG, Direction.Axis.X));
         }
      }
      // the roof: long eaves, a steep middle, corners that turn up
      for (int dx = -7; dx <= 7; dx++) {
         int lift = Math.abs(dx) == 7 ? 1 : 0;
         for (int side = -1; side <= 1; side += 2) {
            Direction in = side > 0 ? Direction.NORTH : Direction.SOUTH;
            c.set(x + dx, y + 9, z + side * 5, slab(Blocks.DEEPSLATE_TILE_SLAB, lift == 1));
            c.set(x + dx, y + 9, z + side * 4, lift == 1 ? Blocks.DEEPSLATE_TILES.defaultBlockState() : slab(Blocks.DEEPSLATE_TILE_SLAB, true));
            c.set(x + dx, y + 10, z + side * 3, stair(Blocks.DEEPSLATE_TILE_STAIRS, in));
            c.set(x + dx, y + 9, z + side * 3, Math.abs(dx) < 7 ? Blocks.DARK_OAK_PLANKS : Blocks.DEEPSLATE_TILES);
            c.set(x + dx, y + 11, z + side * 2, stair(Blocks.DEEPSLATE_TILE_STAIRS, in));
            c.set(x + dx, y + 12, z + side, stair(Blocks.DEEPSLATE_TILE_STAIRS, in));
            c.put(x + dx, y + 10, z + side * 2, Blocks.DARK_OAK_PLANKS);
            c.put(x + dx, y + 11, z + side, Blocks.DARK_OAK_PLANKS);
         }
         c.set(x + dx, y + 12, z, Blocks.DEEPSLATE_TILES);
         c.set(x + dx, y + 13, z, Math.abs(dx) == 7 ? Blocks.CHISELED_DEEPSLATE.defaultBlockState() : slab(Blocks.POLISHED_BLACKSTONE_SLAB, false));
      }
   }

   // ---------------------------------------------------------------- what grows

   private void trees(FloorCanvas c) {
      boolean one = this.arrangement == 1;
      int[][] red = one ? new int[][] {{42, -17}, {-43, -8}, {-27, -22}, {28, -22}, {-41, 16}, {-20, 34}, {43, 36}, {33, 2}} : new int[][] {{-46, 13}, {-43, -8}, {-27, -22}, {29, -24}, {43, -8}, {38, 22}, {-22, 33}, {30, 38}};
      for (int i = 0; i < red.length; i++) {
         this.maple(c, red[i][0], red[i][1], 5 + i % 3, i);
      }
      // pines on the rocks
      for (int x = -50; x <= 50; x += 1) {
         for (int z = -56; z <= 0; z += 1) {
            if (hash(x, z, 23) > 0.984 && this.rock(x, z) && turn(x, z) > 112) {
               this.pine(c, x, z, 6 + (int)(4 * hash(x, z, 24)));
            }
         }
      }
   }

   private void maple(FloorCanvas c, int x, int z, int high, int seed) {
      int y = this.top(x, z) + 1;
      if (y < 0) {
         return;
      }
      c.set(x, y - 1, z, Blocks.ROOTED_DIRT);
      for (int i = 0; i < high; i++) {
         c.set(x, y + i, z, Blocks.DARK_OAK_LOG);
      }
      int lx = hash(seed, 1, 25) > 0.5 ? 1 : -1, lz = hash(seed, 2, 25) > 0.5 ? 1 : -1;
      c.set(x + lx, y + high - 2, z, log(Blocks.DARK_OAK_LOG, Direction.Axis.X));
      c.set(x, y + high - 1, z + lz, log(Blocks.DARK_OAK_LOG, Direction.Axis.Z));
      double[][] heaps = {{0, high + 0.6, 0, 3.4, 1.9}, {lx * 2.6, high - 0.6, 0.4, 2.6, 1.4}, {-lx * 1.4, high - 0.2, lz * 2.6, 2.6, 1.4}, {-lx * 0.6, high + 2, -lz * 0.8, 2, 1.2}};
      for (double[] p : heaps) {
         for (int dx = -7; dx <= 7; dx++) {
            for (int dy = -1; dy <= high + 5; dy++) {
               for (int dz = -7; dz <= 7; dz++) {
                  double q = Math.pow((dx - p[0]) / p[3], 2) + Math.pow((dy - p[1]) / p[4], 2) + Math.pow((dz - p[2]) / p[3], 2);
                  if (q < 0.72 + 0.4 * hash(x + dx, z + dz + dy * 13, 26) && dy >= 3 && c.empty(x + dx, y + dy, z + dz)) {
                     c.set(x + dx, y + dy, z + dz, leaves(Blocks.OAK_LEAVES));
                  }
               }
            }
         }
      }
   }

   private void pine(FloorCanvas c, int x, int z, int high) {
      int y = this.top(x, z) + 1;
      for (int i = 0; i < high; i++) {
         c.set(x, y + i, z, Blocks.SPRUCE_LOG);
      }
      for (int i = 2; i <= high + 1; i++) {
         double r = i > high ? 0.5 : (i % 2 == 0 ? 2.5 : 1.6) * (1.15 - i / (high + 3.0));
         for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
               if (Math.hypot(dx, dz) <= r + 0.3 && Math.abs(x + dx) < 58 && c.empty(x + dx, y + i, z + dz)) {
                  c.set(x + dx, y + i, z + dz, leaves(Blocks.SPRUCE_LEAVES));
               }
            }
         }
      }
   }

   private void lamps(FloorCanvas c) {
      for (Stair s : this.stairs) {
         for (int side = -1; side <= 1; side += 2) {
            this.lamp(c, s.x + side * 4, s.top + s.steps);
            if (s.high != TOP) {
               this.lamp(c, s.x + side * 4, s.top - 2);
            }
         }
      }
      for (int i = 0; i + 1 < this.path.length; i++) {
         double[] a = this.path[i], b = this.path[i + 1];
         double l = Math.hypot(b[0] - a[0], b[1] - a[1]);
         if (l > 7) {
            double nx = -(b[1] - a[1]) / l, nz = (b[0] - a[0]) / l, k = i % 2 == 0 ? 3.2 : -3.2;
            this.lamp(c, (int)Math.round((a[0] + b[0]) / 2 + nx * k), (int)Math.round((a[1] + b[1]) / 2 + nz * k));
         }
      }
   }

   /** A stone lamp: foot, light, a little roof. */
   private void lamp(FloorCanvas c, int x, int z) {
      int y = this.top(x, z) + 1;
      if (y < 0 || !c.empty(x, y, z) || !c.empty(x, y + 1, z) || Math.hypot(x, z - 42) < 5) {
         return;
      }
      c.set(x, y - 1, z, Blocks.STONE_BRICKS);
      c.set(x, y, z, Blocks.STONE_BRICK_WALL);
      c.set(x, y + 1, z, Blocks.LANTERN);
      c.set(x, y + 2, z, slab(Blocks.DEEPSLATE_TILE_SLAB, false));
   }

   private void green(FloorCanvas c) {
      for (int x = X0; x <= WIDE; x++) {
         for (int z = Z0; z <= Z1; z++) {
            int top = this.top(x, z), y = top + 1;
            if (top == NONE || far(x, z) <= SKIN + 1 || !c.empty(x, y, z)) {
               continue;
            }
            double h = hash(x, z, 27), n = noise(x, z, 7, 28);
            if (this.field(x, z)) {
               if (h > 0.93) {
                  c.set(x, y, z, Blocks.LILY_PAD);
               }
               continue;
            }
            if (this.way(x, z) < 2.2 || Math.hypot(x, z - 42) < 4 || this.edge(x, z, top) && !this.rock(x, z)) {
               continue;
            }
            for (House o : this.houses) {
               if (Math.abs(x - o.x) < 7 && Math.abs(z - o.z) < 5) {
                  h = 1;
               }
            }
            boolean fight = this.busy(x, z, 0);
            if (h < (fight ? 0.10 : 0.16 + 0.34 * n)) {
               double k = hash(x, z, 29);
               c.set(x, y, z, k > 0.95 ? Blocks.AZURE_BLUET : k > 0.7 ? Blocks.FERN : Blocks.SHORT_GRASS);
            } else if (!fight && h > 0.985) {
               c.set(x, y, z, hash(x, z, 30) > 0.5 ? Blocks.MOSS_CARPET : Blocks.AZALEA);
            } else if (!fight && n > 0.55 && h > 0.6 && h < 0.72) {
               c.set(x, y, z, Blocks.MOSS_CARPET);
            }
         }
      }
   }

   /** Creepers hang down the terrace walls; they are red, as the oaks are. */
   private void creepers(FloorCanvas c) {
      for (int x = X0 + 1; x < WIDE; x++) {
         for (int z = Z0 + 1; z < Z1; z++) {
            int top = this.top(x, z);
            if (top == NONE || far(x, z) <= SKIN + 1) {
               continue;
            }
            for (Direction to : Direction.Plane.HORIZONTAL) {
               int high = this.top(x + to.getStepX(), z + to.getStepZ());
               if (high < top + 3 || far(x + to.getStepX(), z + to.getStepZ()) <= SKIN || noise(x, z, 5, 31) + 0.35 * hash(x, z, 32) < 0.78) {
                  continue;
               }
               int low = Math.max(top + 1, high - 1 - (int)(5 * hash(x, z, 33)));
               for (int y = high; y >= low; y--) {
                  if (c.empty(x, y, z)) {
                     c.set(x, y, z, Blocks.VINE.defaultBlockState().setValue(VineBlock.getPropertyForFace(to), true));
                  }
               }
               break;
            }
         }
      }
   }

   /** Nobody falls off the mountain by a step to the side. */
   private void rim(FloorCanvas c) {
      for (int x = X0 + 2; x <= WIDE - 2; x++) {
         for (int z = Z0 + 2; z <= Z1 - 2; z++) {
            if (this.top(x, z) != NONE) {
               continue;
            }
            int high = NONE;
            for (int dx = -1; dx <= 1; dx++) {
               for (int dz = -1; dz <= 1; dz++) {
                  high = Math.max(high, this.top(x + dx, z + dz));
               }
            }
            if (high != NONE) {
               for (int y = high; y < high + 10; y++) {
                  if (c.empty(x, y, z)) {
                     c.set(x, y, z, Blocks.BARRIER);
                  }
               }
            }
         }
      }
      // a low wall along the valley's edge, broken here and there
      for (int x = X0; x <= WIDE; x++) {
         for (int z = 0; z <= Z1; z++) {
            int top = this.top(x, z);
            if (top != NONE && (this.top(x + 1, z) == NONE || this.top(x - 1, z) == NONE || this.top(x, z + 1) == NONE) && noise(x, z, 4, 34) > 0.3 && Math.hypot(x, z - 42) > 4.5) {
               c.set(x, top + 1, z, hash(x, z, 35) > 0.4 ? Blocks.MOSSY_COBBLESTONE_WALL : Blocks.COBBLESTONE_WALL);
            }
         }
      }
   }

   /** Free air for a body this wide on this step. */
   static boolean clear(GateStage stage, double x, int level, double z, int wide, int high) {
      GateC6Place p = of(stage.arrangement);
      for (int dx = -wide; dx <= wide; dx++) {
         for (int dz = -wide; dz <= wide; dz++) {
            int ax = (int)Math.round(x) + dx, az = (int)Math.round(z) + dz;
            if (p.top(ax, az) != level - 1 || p.field(ax, az)) {
               return false;
            }
            for (int y = 0; y < high; y++) {
               BlockPos at = stage.middle.offset(ax, level + y, az);
               if (!stage.level.getBlockState(at).getCollisionShape(stage.level, at).isEmpty()) {
                  return false;
               }
            }
         }
      }
      return true;
   }
}
