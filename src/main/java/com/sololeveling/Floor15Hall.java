package com.sololeveling;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.core.Direction;

/**
 * The Bleeding Pens in blocks (docs/floors/15-bleeding-pens.md, 2 and 4). What is hollow is said once, in {@link #area};
 * a skin one block thick is laid round it, of whatever that part is built of.
 */
final class Floor15Hall {
   static final int X = 76, LOW = -10, HIGH = 66;
   /** The arena's middle, north of the floor's own. */
   static final int M = -10;
   private static final int SOLID = 0, ARENA = 1, SKY = 2, AISLE = 3, PEN = 4, BROOD = 5, NICHE = 6, GATE = 7, WALK = 8, SOUTH = 9, ARCH = 10, BALCONY = 11, STAIR = 12, SHAFT = 13, GUTTER = 14;
   /** The pens' middles from the north, and between them the partitions' first of two rows. */
   static final double[] PENS = {-47, -28, -9.5, 9, 27.5};
   private static final int[] PARTITIONS = {-38, -19, -1, 18};
   /** Pens with someone hanging in them: west, then east, counted from the north. */
   static final boolean[][] HUNG = {{false, true, true, false, true}, {false, true, false, true, true}};
   static final int[][] BOLLARDS = {{26, -36}, {-26, -36}, {-26, 16}, {26, 16}};

   private Floor15Hall() {
   }

   private static double arc(double far, double wide) {
      double q = far / wide;
      return q >= 1 ? 0 : Math.sqrt(1 - q * q);
   }

   /** What part of the floor this hollow place belongs to, 0 where it is solid. */
   static int area(int x, int y, int z) {
      int a = Math.abs(x);
      double r = Math.hypot(x, z - M);
      if (y >= 26) {
         return r < 46 * arc(y - 26, 36) ? SKY : a <= 14 && z >= 36 && z <= 74 && y < 22 + 8 * arc(a, 15) ? BALCONY : a <= 20 && z >= 32 && z <= 34 && y < 20 + 9.6 * arc(a, 20.6) ? ARCH : SOLID;
      }
      if (y < 0) {
         if (y >= -9 && y <= -2 && r < 3.3) {
            return SHAFT;
         }
         return y == -2 && gutter(x, z) ? GUTTER : SOLID;
      }
      if (a <= 41 && z >= -51 && z <= 31 && a + Math.abs(z - M) <= 71) {
         return ARENA;
      }
      if (z <= -57 && z >= -72 && a <= 56) {
         return y < 11.5 + 6.5 * arc(z + 64.5, 8.2) ? BROOD : SOLID;
      }
      if (a <= 20 && z >= -55 && z <= -53 && y <= 9) {
         return NICHE;
      }
      if (a >= 27 && a <= 37 && z >= -56 && z < -40 && y <= 10) {
         return GATE;
      }
      if (z >= -56 && z <= 36) {
         if (a >= 46 && a <= 56) {
            return y < 16 + 6 * arc(a - 51, 5.6) ? AISLE : SOLID;
         }
         if (a >= 57 && a <= 73 && y <= 11 && z > -56 && z < 36) {
            for (int p : PARTITIONS) {
               if (z == p || z == p + 1) {
                  return SOLID;
               }
            }
            return PEN;
         }
      }
      if (z >= 36 && z <= 48 && a <= 56 && y <= 13 && (a > 15 || y < 6)) {
         return WALK;
      }
      if (a <= 5 && z >= 32 && z <= 35 && y <= 5) {
         return SOUTH;
      }
      if (y >= 8 && (z >= 32 && z <= 34 && a <= 20 || z == 35 && a <= 14) && y < 20 + 9.6 * arc(a, 20.6)) {
         return ARCH;
      }
      if (y >= 8 && a <= 14 && z >= 36 && z <= 74 && y < 22 + 8 * arc(a, 15)) {
         return BALCONY;
      }
      if (a >= 15 && a <= 30 && z >= 52 && z <= 60) {
         double h = 8 - (a - 14) * 0.5;
         return y >= Math.floor(h) && y < h + 7 ? STAIR : SOLID;
      }
      if (a >= 31 && a <= 40 && z >= 49 && z <= 61 && y <= 8) {
         return STAIR;
      }
      return SOLID;
   }

   /** The covered runnels the violet goes along: down each mews, and from every bollard to the drain. */
   private static boolean gutter(int x, int z) {
      int a = Math.abs(x), d = Math.abs(z - M);
      return a == 47 && z >= -55 && z <= 35 || a >= 3 && a <= 24 && (a == d || a == d + 1);
   }

   // ---------------------------------------------------------------- what it is built of

   private static double noise(double x, double y, double z, int seed) {
      int ix = (int)Math.floor(x), iy = (int)Math.floor(y), iz = (int)Math.floor(z);
      double fx = x - ix, fy = y - iy, fz = z - iz, sum = 0;
      fx = fx * fx * (3 - 2 * fx);
      fy = fy * fy * (3 - 2 * fy);
      fz = fz * fz * (3 - 2 * fz);
      for (int i = 0; i < 8; i++) {
         int dx = i & 1, dy = i >> 1 & 1, dz = i >> 2;
         sum += Sculpt.hash(ix + dx + seed * 131, iy + dy, iz + dz - seed * 57) * (dx == 1 ? fx : 1 - fx) * (dy == 1 ? fy : 1 - fy) * (dz == 1 ? fz : 1 - fz);
      }
      return sum;
   }

   /** The painted sky: strong blue overhead, paler down to a warm haze, long flat clouds, all with ragged brush strokes. */
   private static Block sky(int x, int y, int z) {
      double h = (y - 26) / 36.0 + (noise(x / 9.0, y / 2.0, z / 9.0, 1) - 0.5) * 0.13 + (Sculpt.hash(x, y, z) - 0.5) * 0.03;
      double cloud = noise(x / 13.0, y / 3.2, z / 13.0, 2) * 0.7 + noise(x / 5.0, y / 1.6, z / 5.0, 3) * 0.3, high = (y - 26) / 36.0;
      if (high > 0.2 && high < 0.86 && cloud > 0.63) {
         return cloud > 0.69 ? Blocks.WHITE_WOOL : Blocks.CALCITE;
      }
      return h < 0.09 ? Blocks.WHITE_TERRACOTTA : h < 0.17 ? Blocks.CALCITE : h < 0.25 ? Blocks.PACKED_ICE : h < 0.62 ? Blocks.LIGHT_BLUE_WOOL : Blocks.LIGHT_BLUE_CONCRETE;
   }

   /** The column of sky over a place: the lowest block of it. */
   static int top(int x, int z) {
      int y = 40;
      while (area(x, y, z) != SOLID) {
         y++;
      }
      return y;
   }

   static BlockState painted(int x, int z) {
      return sky(x, top(x, z), z).defaultBlockState();
   }

   /** Part of the piece of sky that will fall. */
   static boolean breaks(int x, int z) {
      return Math.hypot(x, z - M) < 6.2 + 2.2 * noise(x / 2.5, 0, z / 2.5, 5);
   }

   private static Block pick(int x, int y, int z, double share, Block a, Block b) {
      return Sculpt.hash(x, y, z) < share ? a : b;
   }

   private static Block floor(int area, int x, int z) {
      int a = Math.abs(x);
      double r = Math.hypot(x, z - M);
      switch (area) {
         case ARENA -> {
            int ring = (int)Math.floor(r);
            return ring % 8 == 7 ? Blocks.DEEPSLATE_TILES : ring / 8 % 2 == 0 ? Blocks.POLISHED_TUFF : pick(x, 0, z, 0.12, Blocks.POLISHED_TUFF, Blocks.TUFF_BRICKS);
         }
         case SKY -> {
            return Blocks.POLISHED_BLACKSTONE;
         }
         case PEN -> {
            double hay = noise(x / 4.0, 0, z / 4.0, 7);
            return hay > 0.58 ? Blocks.HAY_BLOCK : hay > 0.52 ? Blocks.COARSE_DIRT : Blocks.PACKED_MUD;
         }
         case BROOD, NICHE -> {
            return a % 8 == 4 || z == -64 && area == BROOD ? Blocks.CUT_SANDSTONE : Blocks.SMOOTH_SANDSTONE;
         }
         case BALCONY -> {
            return a <= 2 ? Blocks.RED_WOOL : a == 3 ? Blocks.WAXED_WEATHERED_CUT_COPPER : (a + Math.floorMod(z, 6)) % 6 == 0 ? Blocks.DEEPSLATE_TILES : Blocks.POLISHED_ANDESITE;
         }
         case ARCH -> {
            return Blocks.POLISHED_BLACKSTONE;
         }
         case SHAFT, GUTTER -> {
            return Blocks.BLACK_CONCRETE;
         }
         case GATE, SOUTH -> {
            return Blocks.POLISHED_TUFF;
         }
         default -> {
            return Math.floorMod(z, 8) == 4 && area == AISLE || Math.floorMod(x, 8) == 4 && area == WALK ? Blocks.DEEPSLATE_TILES : pick(x, 1, z, 0.1, Blocks.ANDESITE, Blocks.POLISHED_ANDESITE);
         }
      }
   }

   private static Block wall(int area, int x, int y, int z) {
      switch (area) {
         case ARENA -> {
            return y >= 24 ? Blocks.POLISHED_BLACKSTONE : y == 23 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : y == 0 ? Blocks.POLISHED_DEEPSLATE : pick(x, y, z, 0.07, Blocks.CRACKED_DEEPSLATE_BRICKS, Blocks.DEEPSLATE_BRICKS);
         }
         case SKY -> {
            return sky(x, y, z);
         }
         case BROOD, NICHE -> {
            return y == 0 || y == 10 ? Blocks.TERRACOTTA : y > 10 ? pick(x, y, z, 0.2, Blocks.PACKED_MUD, Blocks.MUD_BRICKS) : Blocks.MUD_BRICKS;
         }
         case GATE, SOUTH, ARCH -> {
            return Blocks.POLISHED_DEEPSLATE;
         }
         case SHAFT, GUTTER -> {
            return Blocks.BLACK_CONCRETE;
         }
         default -> {
            int foot = area == BALCONY ? y - 8 : y;
            return foot == 0 || foot == 6 ? Blocks.POLISHED_DEEPSLATE : foot < 6 && foot > 0 ? pick(x, y, z, 0.05, Blocks.DIORITE, Blocks.CALCITE) : Blocks.DEEPSLATE_TILES;
         }
      }
   }

   private static Block roof(int area, int x, int y, int z) {
      return switch (area) {
         case SKY -> sky(x, y, z);
         case ARENA -> Blocks.POLISHED_BLACKSTONE;
         case AISLE -> Math.floorMod(z, 6) == 1 ? Blocks.POLISHED_DEEPSLATE : Blocks.TUFF_BRICKS;
         case BALCONY -> Math.floorMod(z, 8) == 4 ? Blocks.POLISHED_DEEPSLATE : Blocks.TUFF_BRICKS;
         case WALK, STAIR -> Math.floorMod(x, 8) == 4 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.TUFF_BRICKS;
         case PEN -> Math.floorMod(x, 5) == 0 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_PLANKS;
         case BROOD -> Math.floorMod(x, 8) == 4 ? Blocks.TERRACOTTA : Blocks.MUD_BRICKS;
         default -> wall(area, x, y, z);
      };
   }

   // ---------------------------------------------------------------- laying it

   static BlockState light(int level) {
      return Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level);
   }

   static void build(FloorCanvas c) {
      int wide = 2 * X + 1, tall = HIGH - LOW + 1;
      byte[][][] is = new byte[wide][tall][wide];
      for (int x = 0; x < wide; x++) {
         for (int y = 0; y < tall; y++) {
            for (int z = 0; z < wide; z++) {
               is[x][y][z] = (byte)area(x - X, y + LOW, z - X);
            }
         }
      }
      for (int x = 0; x < wide; x++) {
         for (int y = 0; y < tall; y++) {
            for (int z = 0; z < wide; z++) {
               if (is[x][y][z] != SOLID) {
                  continue;
               }
               // over it: a floor. Beside it: a wall. Under it: a roof. Else only a corner.
               int over = y + 1 < tall ? is[x][y + 1][z] : 0, under = y > 0 ? is[x][y - 1][z] : 0, beside = 0, corner = 0;
               for (int i = 0; i < 27; i++) {
                  int dx = i % 3 - 1, dy = i / 3 % 3 - 1, dz = i / 9 - 1, nx = x + dx, ny = y + dy, nz = z + dz;
                  if (nx < 0 || ny < 0 || nz < 0 || nx >= wide || ny >= tall || nz >= wide || is[nx][ny][nz] == SOLID) {
                     continue;
                  }
                  if (dy == 0 && Math.abs(dx) + Math.abs(dz) == 1) {
                     beside = Math.max(beside, is[nx][ny][nz]);
                  } else {
                     corner = Math.max(corner, is[nx][ny][nz]);
                  }
               }
               int px = x - X, py = y + LOW, pz = z - X;
               Block block = over != 0 && over != GUTTER && over != SHAFT ? floor(over, px, pz) : beside != 0 ? wall(beside, px, py, pz) : under != 0 ? roof(under, px, py, pz) : corner != 0 ? wall(corner, px, py, pz) : null;
               if (block != null) {
                  c.set(px, py, pz, block);
               }
            }
         }
      }
      sky(c);
      arena(c);
      stairs(c);
      mews(c);
      brood(c);
      lights(c);
   }

   private static void sky(FloorCanvas c) {
      // behind the piece that falls: lath, and rock
      for (int x = -12; x <= 12; x++) {
         for (int z = M - 12; z <= M + 12; z++) {
            if (Math.hypot(x, z - M) > 12) {
               continue;
            }
            int y = top(x, z);
            boolean lath = Math.floorMod(x, 3) != 0;
            c.set(x, y + 1, z, lath ? Blocks.DARK_OAK_PLANKS : Blocks.DEEPSLATE);
            c.set(x, y + 2, z, Blocks.DEEPSLATE);
         }
      }
      // the ledge the lamps lie on, and the lip that hides them
      for (int i = -30; i <= 30; i++) {
         for (int side = -1; side <= 1; side += 2) {
            lip(c, side * 42, M + i);
            lip(c, i, M + side * 42);
            if (Math.floorMod(i, 4) == 0 && Math.hypot(44, i) < 45.8) {
               c.set(side * 44, 26, M + i, Blocks.SEA_LANTERN);
               c.set(i, 26, M + side * 44, Blocks.SEA_LANTERN);
            }
         }
      }
   }

   private static void lip(FloorCanvas c, int x, int z) {
      if (area(x, 26, z) == SKY) {
         c.set(x, 26, z, Blocks.POLISHED_BLACKSTONE);
         if (area(x, 27, z) == SKY) {
            c.set(x, 27, z, Blocks.WAXED_OXIDIZED_CUT_COPPER);
         }
      }
   }

   /** The cove lamps that go out when the sky breaks, and the light over the arena that dims: every place, by turns. */
   static boolean goesOut(int x, int z) {
      return z < M - 14 && x > -36 || x > 36 && z < M + 6;
   }

   private static void arena(FloorCanvas c) {
      for (int x = -24; x <= 24; x++) {
         for (int z = M - 24; z <= M + 24; z++) {
            if (gutter(x, z) || Math.hypot(x, z - M) < 3.3) {
               c.set(x, -1, z, Blocks.WAXED_OXIDIZED_COPPER_GRATE);
            }
         }
      }
      for (int y = 0; y <= 25; y++) {
         Block rib = y == 23 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : y == 0 || y == 22 || y == 24 ? Blocks.CHISELED_DEEPSLATE : Blocks.POLISHED_DEEPSLATE;
         for (int k = -1; k <= 1; k++) {
            for (int side = -1; side <= 1; side += 2) {
               c.set(41, y, M + side * 24 + k, rib);
               c.set(-41, y, M + side * 24 + k, rib);
               c.set(side * 24 + k, y, M - 41, rib);
               c.set(side * 24 + k, y, M + 41, rib);
               // the southern corners
               c.set(side * (33 + k), y, M + 38 - k, rib);
               c.set(side * (38 + k), y, M + 33 - k, rib);
            }
         }
      }
      // the great arch: nobody shoots in from the balcony
      for (int x = -20; x <= 20; x++) {
         for (int y = 8; y < 30; y++) {
            if (area(x, y, 33) == ARCH) {
               c.set(x, y, 33, Sculpt.WALL);
            }
         }
      }
      // the balcony's rail
      for (int x = -14; x <= 14; x++) {
         c.set(x, 8, 36, Sculpt.WALL);
      }
      for (int[] b : BOLLARDS) {
         for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
               if (Math.hypot(dx, dz) < 2.1) {
                  for (int y = 0; y < 4; y++) {
                     c.set(b[0] + dx, y, b[1] + dz, Sculpt.WALL);
                  }
               }
            }
         }
      }
   }

   private static void stairs(FloorCanvas c) {
      BlockState slab = Blocks.POLISHED_ANDESITE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
      for (int a = 15; a <= 30; a++) {
         double h = 8 - (a - 14) * 0.5;
         for (int z = 52; z <= 60; z++) {
            for (int side = -1; side <= 1; side += 2) {
               Block under = Math.abs(z - 56) <= 2 ? Blocks.RED_WOOL : Blocks.POLISHED_ANDESITE;
               if (h != Math.floor(h)) {
                  c.set(side * a, (int)Math.floor(h), z, slab);
                  c.set(side * a, (int)Math.floor(h) - 1, z, Blocks.POLISHED_ANDESITE);
               } else {
                  c.set(side * a, (int)h - 1, z, under == Blocks.RED_WOOL ? Blocks.POLISHED_ANDESITE : under);
               }
            }
         }
      }
      // the balcony's sides beside the stairs' heads stay shut to a height of one
      for (int side = -1; side <= 1; side += 2) {
         for (int z = 49; z <= 51; z++) {
            c.set(side * 14, 8, z, Blocks.POLISHED_DEEPSLATE);
         }
         for (int z = 61; z <= 63; z++) {
            c.set(side * 14, 8, z, Blocks.POLISHED_DEEPSLATE);
         }
      }
   }

   private static void mews(FloorCanvas c) {
      BlockState beam = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
      for (int side = -1; side <= 1; side += 2) {
         for (int z = -55; z <= 35; z++) {
            c.set(side * 47, -1, z, Blocks.WAXED_OXIDIZED_COPPER_GRATE);
            // the beam over the pens' fronts
            c.set(side * 57, 11, z, beam);
         }
         for (int p : PARTITIONS) {
            for (int y = 0; y <= 13; y++) {
               c.set(side * 57, y, p, Blocks.STRIPPED_DARK_OAK_LOG);
               c.set(side * 57, y, p + 1, Blocks.STRIPPED_DARK_OAK_LOG);
            }
         }
         for (int i = 0; i < 5; i++) {
            if (HUNG[side < 0 ? 0 : 1][i]) {
               int from = i == 0 ? -55 : PARTITIONS[i - 1] + 2, to = i == 4 ? 35 : PARTITIONS[i] - 1;
               for (int z = from; z <= to; z++) {
                  for (int y = 0; y <= 10; y++) {
                     c.set(side * 57, y, z, Sculpt.WALL);
                  }
               }
            }
         }
      }
      // the casks for the way up, in the first pen of the east
      for (int x = 62; x <= 70; x++) {
         for (int z = -54; z <= -51; z++) {
            for (int y = 0; y < 3; y++) {
               c.set(x, y, z, Sculpt.WALL);
            }
         }
      }
      // the keeper's bench
      for (int z = 21; z <= 24; z++) {
         c.set(46, 0, z, Sculpt.WALL);
      }
   }

   private static void brood(FloorCanvas c) {
      BlockState glass = FloorBlocks.CLEAR_ICE.get().defaultBlockState();
      for (int x = -20; x <= 20; x++) {
         for (int y = 0; y <= 9; y++) {
            c.set(x, y, -52, glass);
            c.set(x, y, -56, glass);
         }
      }
      for (int x = -19; x <= 19; x += 2) {
         c.set(x, 0, -54, light(9));
      }
   }

   private static void lights(FloorCanvas c) {
      for (int x = -42; x <= 42; x += 7) {
         for (int z = M - 42; z <= M + 42; z += 7) {
            if (area(x, 5, z) == ARENA && Math.hypot(x, z - M) < 48) {
               c.set(x, 5, z, light(11));
            }
         }
      }
      // under the sky, so that it is day up there
      for (int x = -48; x <= 48; x += 8) {
         for (int z = M - 48; z <= M + 48; z += 8) {
            for (int y = 59; y >= 29; y--) {
               if (area(x, y, z) == SKY && area(x, y + 1, z) == SKY && area(x, y + 2, z) == SKY && area(x, y + 3, z) != SKY) {
                  c.set(x, y, z, Sculpt.UNSEEN);
               }
            }
         }
      }
      for (int k = 0; k < 24; k++) {
         double a = Math.PI * 2 * k / 24;
         for (int y = 31; y <= 46; y += 7) {
            double r = 46 * arc(y - 26, 36) - 3;
            c.set((int)Math.round(Math.cos(a) * r), y, M + (int)Math.round(Math.sin(a) * r), Sculpt.UNSEEN);
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         // copper hand lamps on the posts: the east has one in two
         for (int i = 0; i < 10; i++) {
            if (side < 0 || i % 2 == 0) {
               int z = LAMPS[i];
               c.set(side * 55, 5, z, light(13));
            }
         }
         for (int i = 0; i < 5; i++) {
            c.set(side * 65, 8, (int)PENS[i], light(HUNG[side < 0 ? 0 : 1][i] ? 10 : 7));
         }
         for (int x = 22; x <= 54; x += 8) {
            c.set(side * x, 7, 42, light(11));
         }
         c.set(side * 36, 6, 55, light(12));
         c.set(side * 22, 9, 56, light(12));
         c.set(side * 32, 4, -54, light(9));
         for (int x = 8; x <= 56; x += 12) {
            c.set(side * (x - 2), 7, -66, light(11));
         }
         for (int z = 40; z <= 72; z += 8) {
            c.set(side * 8, 14, z, light(11));
            c.set(side * 6, 23, z, light(9));
         }
         c.set(side * 8, 3, 42, light(10));
      }
      c.set(0, 3, 34, light(8));
      c.set(0, 9, -64, light(12));
   }

   /** Where the mews' lamps hang, from the north. */
   static final int[] LAMPS = {-53, -40, -35, -21, -16, -3, 2, 16, 21, 33};
}
