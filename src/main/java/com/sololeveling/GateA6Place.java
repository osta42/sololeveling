package com.sololeveling;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Gate a6 block by block, as {@link GateA6Maze} draws it: hedges, lanes, the terrace, four clearings and the heart. Section 3 of docs/gates/a6-red-thread.md. */
final class GateA6Place {
   /** How high a hedge stands, not counting its loose twigs. */
   static final int HIGH = 7;
   /** The standing stones: in the heart, and in a clearing in its own numbers (along, across). */
   static final double[][] STONES = {{-10, -10}, {10, -10}, {-10, 10}, {10, 10}}, PAIR = {{-7, 5}, {7, -5}};
   /** Where the needle of a clearing stands, and the middles of its two groups. */
   static final double[] NEEDLE = {11.5, 6.5};
   static final double SPOT = 7;
   /** Hedges that can stand in the heart: x0, z0, x1, z1; north, east, south, west. */
   static final int[][] WINGS = {{-1, -19, 1, -8}, {8, -1, 19, 1}, {-1, 8, 1, 19}, {-19, -1, -8, 1}};
   /** How far north the stairs come down, and where the terrace begins. */
   static final int STAIR = 57, TERRACE = 69;
   /** Where the feet stand on the terrace. */
   static final int UP = 12;
   /** Wooden blocks on the Toy Lawn: along, across, half a side, which wood. Skittles: along, across. */
   private static final int[][] TOYS = {{-1, -5, 2, 0}, {2, 5, 1, 1}, {-11, -1, 1, 2}, {11, 1, 1, 0}};
   static final double[][] SKITTLES = {{-3, 5}, {-4.5, 6.4}, {-5, 4.2}, {5, -6}, {6.6, -6.8}};

   private final FloorCanvas c;
   private final GateA6Maze maze;

   private GateA6Place(FloorCanvas c, GateA6Maze maze) {
      this.c = c;
      this.maze = maze;
   }

   static void build(FloorCanvas c, int arrangement) {
      GateA6Place p = new GateA6Place(c, new GateA6Maze(arrangement));
      p.ground();
      p.hedges();
      p.rooms();
      p.terrace();
   }

   private static double hash(int a, int b, int seed) {
      return HallMath.hash(a, b, seed);
   }

   /** Soft noise from 0 to 1. */
   private static double soft(double x, double z, double wide, int seed) {
      double a = x / wide, b = z / wide;
      int i = (int)Math.floor(a), k = (int)Math.floor(b);
      a -= i;
      b -= k;
      a = a * a * (3 - 2 * a);
      b = b * b * (3 - 2 * b);
      double n = hash(i, k, seed) * (1 - a) + hash(i + 1, k, seed) * a, s = hash(i, k + 1, seed) * (1 - a) + hash(i + 1, k + 1, seed) * a;
      return n * (1 - b) + s * b;
   }

   // ---------------------------------------------------------------- a hedge

   static BlockState leaf(int x, int y, int z) {
      double n = .65 * soft(x + z * .37, y * 1.6 + z * .7, 4.2, 5) + .35 * hash(x * 31 + y, z, 7) + (y - 3) * .025;
      return (n > .60 ? Blocks.AZALEA_LEAVES : Blocks.SPRUCE_LEAVES).defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
   }

   /** How high the hedge is in this column: here and there a twig stands out. */
   static int tall(int x, int z) {
      return hash(x, z, 23) > .78 ? HIGH + 1 : HIGH;
   }

   /** One block of a hedge; its heart is moss, so that the leaves need not be drawn there. */
   static BlockState hedge(int x, int y, int z, boolean core) {
      return core && y < HIGH - 1 ? Blocks.MOSS_BLOCK.defaultBlockState() : leaf(x, y, z);
   }

   static boolean isHedge(Block block) {
      return block == Blocks.SPRUCE_LEAVES || block == Blocks.AZALEA_LEAVES || block == Blocks.MOSS_BLOCK;
   }

   /** The hedge over this ground, one layer, to be laid or taken away. {@code out} gets place and block. */
   static void layer(int[] s, int y, java.util.function.BiConsumer<BlockPos, BlockState> out) {
      for (int x = s[0]; x <= s[2]; x++) {
         for (int z = s[1]; z <= s[3]; z++) {
            if (y < tall(x, z)) {
               boolean along = s[2] - s[0] == 2, ends = s[2] - s[0] + s[3] - s[1] > 8;
               boolean core = along ? x == s[0] + 1 && !(ends && (z == s[1] || z == s[3])) : z == s[1] + 1 && !(ends && (x == s[0] || x == s[2]));
               out.accept(new BlockPos(x, y, z), hedge(x, y, z, core));
            }
         }
      }
   }

   private void raise(int x, int z, boolean core) {
      for (int y = 0; y < tall(x, z); y++) {
         this.c.set(x, y, z, hedge(x, y, z, core));
      }
   }

   private void hedges() {
      // the rim, but for the way in
      for (int a = -66; a <= 66; a++) {
         for (int d = -1; d <= 1; d++) {
            this.raise(a, -65 + d, d == 0);
            if (Math.abs(a) > 3) {
               this.raise(a, 55 + d, d == 0 && Math.abs(a) > 4);
            }
            if (a < 57) {
               this.raise(-65 + d, a, d == 0);
               this.raise(65 + d, a, d == 0);
            }
         }
      }
      // the posts at the corners of the cells, unless they are inside a clearing
      for (int i = 0; i < GateA6Maze.WIDE - 1; i++) {
         for (int j = 0; j < GateA6Maze.LONG - 1; j++) {
            int c = GateA6Maze.cell(i, j), part = this.maze.part(c);
            boolean inside = part != GateA6Maze.PLAIN && part == this.maze.part(c + 1) && part == this.maze.part(c + GateA6Maze.WIDE) && part == this.maze.part(c + GateA6Maze.WIDE + 1);
            if (!inside) {
               int x = GateA6Maze.x(c) + 5, z = GateA6Maze.z(c) + 5;
               for (int dx = -1; dx <= 1; dx++) {
                  for (int dz = -1; dz <= 1; dz++) {
                     this.raise(x + dx, z + dz, dx == 0 && dz == 0);
                  }
               }
               if (hash(i, j, 61) > .72) {
                  this.ball(x, z);
               }
            }
         }
      }
      for (int e = 0; e < GateA6Maze.CELLS * 2; e++) {
         if (GateA6Maze.other(e) >= 0 && !this.maze.open(e)) {
            for (int y = 0; y <= HIGH; y++) {
               layer(GateA6Maze.ground(e), y, (at, state) -> this.c.set(at.getX(), at.getY(), at.getZ(), state));
            }
         }
      }
      // the heart has eight sides
      for (int x = -23; x <= 23; x++) {
         for (int z = -23; z <= 23; z++) {
            int d = Math.abs(x) + Math.abs(z);
            if (d > 34) {
               this.raise(x, z, d > 35);
            }
         }
      }
   }

   /** A clipped ball of leaves on a post. */
   private void ball(int x, int z) {
      for (int dx = -2; dx <= 2; dx++) {
         for (int dy = 0; dy <= 4; dy++) {
            for (int dz = -2; dz <= 2; dz++) {
               double r = dx * dx + (dy - 2) * (dy - 2) + dz * dz;
               if (r < 6.2) {
                  this.c.set(x + dx, HIGH + 1 + dy, z + dz, r < 2 ? Blocks.MOSS_BLOCK.defaultBlockState() : leaf(x + dx, dy, z + dz));
               }
            }
         }
      }
      this.c.set(x, HIGH, z, Blocks.SPRUCE_LOG);
   }

   // ---------------------------------------------------------------- the ground

   private void ground() {
      for (int x = -66; x <= 66; x++) {
         for (int z = -66; z <= 56; z++) {
            this.c.set(x, -2, z, Blocks.DIRT);
            this.c.set(x, -3, z, Blocks.STONE);
            this.c.set(x, -1, z, Blocks.GRASS_BLOCK);
         }
      }
      for (int c = 0; c < GateA6Maze.CELLS; c++) {
         int x = GateA6Maze.x(c), z = GateA6Maze.z(c), part = this.maze.part(c);
         for (int w = 0; w < 2; w++) {
            int e = GateA6Maze.edge(c, w);
            if (e >= 0 && this.maze.moves(e)) {
               // what can move stands on bare earth
               int[] s = GateA6Maze.ground(e);
               for (int a = s[0]; a <= s[2]; a++) {
                  for (int b = s[1]; b <= s[3]; b++) {
                     this.c.set(a, -1, b, hash(a, b, 13) > .45 ? Blocks.ROOTED_DIRT : Blocks.COARSE_DIRT);
                  }
               }
            }
         }
         if (part != GateA6Maze.PLAIN) {
            continue;
         }
         for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
               if (Math.min(Math.abs(dx), Math.abs(dz)) <= 1 && hash(x + dx, z + dz, 17) > .12) {
                  this.c.set(x + dx, -1, z + dz, path(x + dx, z + dz));
               } else if (hash(x + dx, z + dz, 19) > .86) {
                  this.c.set(x + dx, 0, z + dz, hash(x + dx, z + dz, 20) > .8 ? Blocks.OXEYE_DAISY : hash(x + dx, z + dz, 20) > .35 ? Blocks.SHORT_GRASS : Blocks.FERN);
               }
            }
         }
      }
      // the heart: short grass, a round path, and a way to it from the gate
      for (int x = -23; x <= 23; x++) {
         for (int z = -23; z <= 23; z++) {
            double r = Math.hypot(x, z);
            boolean way = this.maze.arrangement == 0 ? Math.abs(x) <= 2 && z < -14 : Math.abs(z) <= 2 && x < -14;
            if (Math.abs(r - 14.2) < 1.6 || way || r < 4.2) {
               this.c.set(x, -1, z, path(x, z));
            } else if (soft(x, z, 5, 29) > .72) {
               this.c.set(x, -1, z, Blocks.MOSS_BLOCK);
            }
         }
      }
      for (int[] s : WINGS) {
         for (int x = s[0]; x <= s[2]; x++) {
            for (int z = s[1]; z <= s[3]; z++) {
               this.c.set(x, -1, z, hash(x, z, 13) > .45 ? Blocks.ROOTED_DIRT : Blocks.COARSE_DIRT);
            }
         }
      }
   }

   private static Block path(int x, int z) {
      double h = hash(x, z, 11);
      return h > .8 ? Blocks.CALCITE : h > .62 ? Blocks.CUT_SANDSTONE : h > .55 ? Blocks.DIORITE : Blocks.SMOOTH_SANDSTONE;
   }

   // ---------------------------------------------------------------- the clearings

   /** From a clearing's own numbers (along its long side, across) to the gate's. */
   static double[] out(GateA6Maze maze, int part, double along, double across) {
      double[] r = maze.room(part);
      return r[2] > r[3] ? new double[]{r[0] + along, r[1] + across} : new double[]{r[0] + across, r[1] + along};
   }

   private int[] at(int part, double along, double across) {
      double[] p = out(this.maze, part, along, across);
      return new int[]{(int)Math.round(p[0]), (int)Math.round(p[1])};
   }

   private void rooms() {
      for (int part = 1; part <= 4; part++) {
         for (int along = -13; along <= 13; along++) {
            for (int across = -8; across <= 8; across++) {
               int[] p = this.at(part, along, across);
               this.floor(part, along, across, p[0], p[1]);
            }
         }
         int[] n = this.at(part, NEEDLE[0], NEEDLE[1]);
         for (int y = 0; y < 3; y++) {
            this.c.set(n[0], y, n[1], Blocks.BARRIER);
         }
      }
      this.court();
      this.lawn();
      this.blind();
   }

   private void floor(int part, int along, int across, int x, int z) {
      double h = hash(x, z, 37);
      switch (part) {
         case GateA6Maze.FIRST -> {
            // round it goes a path
            boolean rim = Math.abs(along) > 10 || Math.abs(across) > 6;
            if (rim && h > .06) {
               this.c.set(x, -1, z, path(x, z));
            } else if (h > .93) {
               this.c.set(x, 0, z, Blocks.OXEYE_DAISY);
            }
         }
         case GateA6Maze.SECOND -> {
            if (h > .82) {
               this.c.set(x, 0, z, h > .97 ? Blocks.DANDELION : Blocks.SHORT_GRASS);
            }
         }
         case GateA6Maze.THIRD -> {
            // a quilt: patches of three and four blocks
            int a = Math.floorDiv(along + 13, 4), b = Math.floorDiv(across + 8, 4);
            Block[] cloth = {Blocks.MOSS_BLOCK, Blocks.GREEN_TERRACOTTA, Blocks.LIGHT_GRAY_WOOL, Blocks.CYAN_TERRACOTTA, Blocks.BROWN_WOOL, Blocks.WHITE_TERRACOTTA, Blocks.GRAY_WOOL};
            this.c.set(x, -1, z, cloth[(int)(hash(a, b, 41) * 6.99)]);
         }
         default -> {
            double s = soft(x, z, 4, 43);
            this.c.set(x, -1, z, s > .6 ? Blocks.PODZOL : s > .35 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK);
            if (h > .74) {
               this.c.set(x, 0, z, h > .9 ? Blocks.FERN : Blocks.SHORT_GRASS);
            }
         }
      }
   }

   /** The Button Court: a dry basin, and flowers in the holes of the great buttons (the buttons are drawn). */
   private void court() {
      for (double[] b : BUTTONS) {
         for (int k = 0; k < 4; k++) {
            int[] p = this.at(GateA6Maze.FIRST, b[0] + (k < 2 ? 1 : -1), b[1] + (k % 2 == 0 ? 1 : -1));
            this.c.set(p[0], 0, p[1], k % 2 == 0 ? Blocks.CORNFLOWER : Blocks.OXEYE_DAISY);
         }
      }
      for (int a = -2; a <= 2; a++) {
         for (int b = -1; b <= 1; b++) {
            int[] p = this.at(GateA6Maze.FIRST, a, -6 + b);
            boolean rim = Math.abs(a) == 2 || b != 0;
            this.c.set(p[0], 0, p[1], rim ? Blocks.CUT_SANDSTONE.defaultBlockState() : Blocks.AIR.defaultBlockState());
            this.c.set(p[0], -1, p[1], Blocks.SMOOTH_SANDSTONE);
         }
      }
      int[] p = this.at(GateA6Maze.FIRST, 0, -6);
      this.c.set(p[0], 0, p[1], Blocks.CUT_SANDSTONE);
      this.c.set(p[0], 1, p[1], Blocks.SANDSTONE_WALL);
   }

   static final double[][] BUTTONS = {{-9, -2}, {3, 3}, {9, 3.4}};

   /** The Toy Lawn: wooden blocks as large as sheds. */
   private void lawn() {
      Block[][] wood = {{Blocks.STRIPPED_SPRUCE_LOG, Blocks.BIRCH_PLANKS}, {Blocks.STRIPPED_OAK_LOG, Blocks.OAK_PLANKS}, {Blocks.STRIPPED_DARK_OAK_LOG, Blocks.SPRUCE_PLANKS}};
      for (int[] t : TOYS) {
         int[] p = this.at(GateA6Maze.SECOND, t[0], t[1]);
         int h = t[2], top = h * 2 + 1;
         for (int x = -h; x <= h; x++) {
            for (int z = -h; z <= h; z++) {
               for (int y = 0; y < top; y++) {
                  int rims = (Math.abs(x) == h ? 1 : 0) + (Math.abs(z) == h ? 1 : 0) + (y == 0 || y == top - 1 ? 1 : 0);
                  if (rims == 0) {
                     continue;
                  }
                  BlockState state = wood[t[3]][1].defaultBlockState();
                  if (rims >= 2) {
                     Direction.Axis axis = Math.abs(x) == h && Math.abs(z) == h ? Direction.Axis.Y : Math.abs(x) == h ? Direction.Axis.Z : Direction.Axis.X;
                     state = wood[t[3]][0].defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
                  }
                  this.c.set(p[0] + x, y, p[1] + z, state);
               }
            }
         }
      }
      for (double[] s : SKITTLES) {
         int[] p = this.at(GateA6Maze.SECOND, s[0], s[1]);
         this.c.air(p[0], 0, p[1]);
         this.c.set(p[0], 0, p[1], Blocks.BARRIER);
         this.c.set(p[0], 1, p[1], Blocks.BARRIER);
      }
   }

   /** The Blind Corner: what was clipped once and has not been for long. */
   private void blind() {
      double[][] bushes = {{-12, -7, 2.4}, {-12.5, 7, 2.8}, {0, 8, 2.2}, {4, -8, 2.6}, {12, -7, 2.4}};
      for (double[] b : bushes) {
         int r = (int)Math.ceil(b[2]);
         for (int a = -r; a <= r; a++) {
            for (int k = -r; k <= r; k++) {
               double[] w = out(this.maze, GateA6Maze.SIDE, b[0] + a, b[1] + k), room = this.maze.room(GateA6Maze.SIDE);
               if (Math.abs(w[0] - room[0]) > room[2] - .5 || Math.abs(w[1] - room[1]) > room[3] - .5) {
                  continue;
               }
               int x = (int)Math.round(w[0]), z = (int)Math.round(w[1]);
               for (int y = 0; y <= r + 1; y++) {
                  if (a * a + k * k + y * y * .8 < b[2] * b[2] + hash(x, z, 47)) {
                     this.c.set(x, y, z, leaf(x, y, z));
                  }
               }
            }
         }
      }
      for (double[] s : new double[][]{{-6, -6}, {6, 7}, {9, -2}}) {
         int[] p = this.at(GateA6Maze.SIDE, s[0], s[1]);
         this.c.set(p[0], 0, p[1], Blocks.AZALEA);
      }
   }

   // ---------------------------------------------------------------- the terrace

   /** What is laid into the terrace floor: a maze as a child would draw it, ring in ring, and one way through. */
   private static Block inlay(int x, int z) {
      int r = Math.max(Math.abs(x) - 6, Math.abs(z));
      boolean way = r % 2 == 1 && !(r % 4 == 1 ? x == -3 && z < 0 : x == 3 && z > 0);
      return way ? hash(x, z, 59) > .85 ? Blocks.MOSS_BLOCK : Blocks.TUFF : hash(x, z, 11) > .84 ? Blocks.CALCITE : Blocks.SMOOTH_SANDSTONE;
   }

   private void terrace() {
      for (int x = -14; x <= 14; x++) {
         for (int z = TERRACE; z <= 81; z++) {
            boolean rim = Math.abs(x) == 14 || z == TERRACE || z == 81;
            for (int y = -3; y < UP - 1; y++) {
               if (rim) {
                  this.c.set(x, y, z, hash(x * 7 + y, z, 53) > .8 ? Blocks.MOSSY_STONE_BRICKS : y == UP - 2 ? Blocks.CUT_SANDSTONE : Blocks.STONE_BRICKS);
               }
            }
            this.c.set(x, UP - 1, z, rim ? Blocks.CUT_SANDSTONE : inlay(x, z - 75));
            if (rim && !(z == TERRACE && Math.abs(x) <= 3) && z < 81) {
               this.c.set(x, UP, z, Math.abs(x) % 5 == 4 || Math.abs(x) == 14 && z % 5 == 0 ? Blocks.CUT_SANDSTONE : Blocks.SANDSTONE_WALL);
            }
         }
      }
      // the stairs, seven wide, between two low walls
      for (int k = 0; k < UP; k++) {
         int z = STAIR + k;
         for (int x = -4; x <= 4; x++) {
            boolean side = Math.abs(x) == 4;
            for (int y = -3; y < k; y++) {
               this.c.set(x, y, z, Blocks.STONE_BRICKS);
            }
            this.c.set(x, k, z, side ? Blocks.CUT_SANDSTONE.defaultBlockState() : Blocks.SMOOTH_SANDSTONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH));
            if (side) {
               this.c.set(x, k + 1, z, Blocks.SANDSTONE_WALL);
            }
         }
      }
      // urns with something green in them
      for (int[] u : new int[][]{{-5, 71}, {5, 71}, {-12, 71}, {12, 71}, {-12, 78}, {12, 78}}) {
         this.c.set(u[0], UP, u[1], Blocks.CUT_SANDSTONE);
         this.c.set(u[0], UP + 1, u[1], leaf(u[0], 2, u[1]));
      }
      // the garden gate, shut
      for (int x = -14; x <= 14; x++) {
         int d = Math.abs(x);
         if (d <= 2) {
            for (int y = UP; y < UP + 5 - d / 2; y++) {
               this.c.set(x, y, 81, Blocks.IRON_BARS);
            }
         } else {
            for (int y = UP; y < UP + (d <= 4 ? 7 : 4); y++) {
               this.c.set(x, y, 81, d <= 4 ? hash(x, y, 57) > .8 ? Blocks.CUT_SANDSTONE : Blocks.CUT_SANDSTONE : hash(x * 5 + y, 81, 53) > .75 ? Blocks.MOSSY_STONE_BRICKS : Blocks.STONE_BRICKS);
            }
         }
      }
      for (int s = -1; s <= 1; s += 2) {
         for (int dx = 3; dx <= 4; dx++) {
            this.c.set(s * dx, UP + 7, 81, Blocks.SMOOTH_SANDSTONE_SLAB);
         }
         for (int dx = 5; dx <= 14; dx++) {
            this.c.set(s * dx, UP + 4, 81, leaf(dx, 3, 81));
         }
      }
      // a bench of stone on each side
      for (int s = -1; s <= 1; s += 2) {
         for (int z = 74; z <= 77; z++) {
            this.c.set(s * 11, UP, z, Blocks.SMOOTH_SANDSTONE_SLAB);
         }
      }
   }
}
