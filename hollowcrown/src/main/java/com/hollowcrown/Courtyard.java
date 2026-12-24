package com.hollowcrown;

import static com.hollowcrown.GroundsKit.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * The Citadel's courtyard, taken back by what was planted in it: the cloister round three sides, four garden quarters
 * each gone its own way (the physic beds, the apple court, the wild quarter, the resting court), the healers'
 * fountain, two working yards beside the stair hall. The paved round at 0, 58 is the Possessed Paladin's: nothing
 * stands on it, nor on the road from the gate to the keep.
 */
final class Courtyard {
   private static final BlockState SLATE = Citadel.POLISHED, TILE = Citadel.TILE, CAP = Citadel.CARVED, PILLAR = Citadel.PILLAR, TUFF = of(Blocks.POLISHED_TUFF), STONE = Citadel.INNER, WORN = of(Blocks.CRACKED_STONE_BRICKS);
   private static final BlockState MOSSY = of(Blocks.MOSSY_STONE_BRICKS), GRASS = Citadel.GRASS, MOSS = Citadel.MOSS, HEDGE = leaves(Blocks.AZALEA_LEAVES), BLOOM = leaves(Blocks.FLOWERING_AZALEA_LEAVES);
   private static final BlockState HUNG = Citadel.HANGING, LAMP = Citadel.LANTERN, SHAFT = Citadel.SHAFT;
   private static final int TOP = 17;
   /** The Paladin's ground: its middle and how far it is kept clear. */
   private static final double ARENA_Z = 58, ARENA = 9;

   private Courtyard() {
   }

   static void column(ChunkAccess chunk, int x, int z) {
      Citadel.set(chunk, x, Citadel.F, z, floor(x, z));
      for (int h = 1; h <= TOP; h++) {
         BlockState state = join(Courtyard::at, x, z, h);
         if (state != null) {
            Citadel.set(chunk, x, Citadel.F + h, z, state);
         }
      }
   }

   private static boolean cloister(int ax, int z) {
      return z >= 45 && (ax >= 23 || z >= 93 || z <= 48);
   }

   private static double fountain(int x, int z) {
      return Math.hypot(x, z - 71);
   }

   private static boolean path(int x, int z) {
      return Math.abs(x) <= 2 || Math.abs(z - 71) <= 2 || fountain(x, z) <= 9.5 || Math.hypot(x, z - ARENA_Z) <= ARENA || z < 45;
   }

   /** Trees: where, how high the trunk, how wide the crown, which kind (0 oak, 1 apple, 2 dead, 3 azalea). */
   private static final int[][] TREES = {{-16, 82, 9, 6, 0}, {-9, 88, 5, 3, 3}, {16, 55, 5, 4, 1}, {18, 63, 5, 3, 1}, {-18, 64, 6, 4, 3}, {17, 84, 8, 4, 2}};

   private static BlockState floor(int x, int z) {
      int ax = Math.abs(x), pick = hash(x, 7, z);
      double wild = Terrain.noise(x / 6.0, z / 6.0, 911);
      if (cloister(ax, z)) {
         if (broken(x, z) && pick < 45) {
            return pick < 25 ? MOSS : of(Blocks.COBBLED_DEEPSLATE);
         }
         boolean edge = ax == 23 && z > 48 && z < 93 || (z == 48 || z == 93) && ax <= 23;
         return edge ? TUFF : (x + z & 1) == 0 ? SLATE : TILE;
      }
      if (fountain(x, z) <= 6.5) {
         return SLATE;
      }
      double ring = Math.hypot(x, z - ARENA_Z);
      if (ring <= ARENA) {
         // the round the Paladin keeps: worn rings of paving, a cross of darker stone
         return ring > ARENA - 1 ? TUFF : ring < 1.5 ? CAP : ax == 0 || z == ARENA_Z ? SLATE : (int) ring % 3 == 2 ? TILE : wild > 0.6 && pick < 40 ? MOSSY : pick < 20 ? WORN : STONE;
      }
      if (x == 18 && z == 39) {
         return chest(S); // sunk in the opened grave
      }
      if (x == 18 && z == 40) {
         return of(Blocks.ROOTED_DIRT); // the opened grave
      }
      if (path(x, z)) {
         if (z >= 45 && (ax == 0 || z == 71)) {
            return TUFF;
         }
         return wild > 0.58 ? (pick < 35 ? MOSS : pick < 60 ? GRASS : MOSSY) : pick < 14 ? MOSSY : pick < 30 ? WORN : pick < 62 ? STONE : of(Blocks.ANDESITE);
      }
      if (x < 0 && z < 71 && Math.floorMod(x, 4) == 2) {
         return of(Blocks.GRAVEL); // the walks between the physic beds
      }
      return x > 0 && z > 71 ? (wild > 0.56 ? of(Blocks.PODZOL) : wild > 0.47 ? of(Blocks.COARSE_DIRT) : GRASS) : pick < (x < 0 && z > 71 ? 45 : 15) ? MOSS : GRASS;
   }

   /** The bay of the west walk whose roof fell in. */
   private static boolean broken(int x, int z) {
      return x <= -22 && Math.hypot((x + 24) * 0.9, z - 83) < 4.3 + Terrain.noise(x / 2.0, z / 2.0, 33) * 1.5;
   }

   private static BlockState at(int x, int z, int h) {
      int ax = Math.abs(x);
      if (ax > 27 || z > 97 || z < 12) {
         return h <= 8 ? SOLID : null;
      }
      if (h > TOP) {
         return null;
      }
      BlockState state = cloister(ax, z) ? walk(x, ax, z, h) : fountain(x, z) <= 6.5 ? basin(x, z, h) : path(x, z) ? paved(x, ax, z, h) : bed(x, ax, z, h);
      return state != null ? state : tree(x, z, h);
   }

   // ---- the cloister ----

   private static BlockState walk(int x, int ax, int z, int h) {
      boolean side = ax == 23 && z > 48 && z < 93, front = (z == 48 || z == 93) && ax <= 23, row = side || front;
      boolean post = side && z % 4 == 1 || front && ax % 4 == 3;
      int out = Math.min(Math.min(27 - ax, z - 45), 97 - z), roof = 6 + (3 - Math.min(3, out)) / 2;
      boolean fallen = broken(x, z);
      // ways through: the road, the cross walk, the doors of the two wings
      boolean way = front && ax <= 6 || side && (z >= 69 && z <= 73 || z >= 61 && z <= 65);
      if (post) {
         if (fallen) {
            return z == 81 ? h <= 3 ? (h == 1 ? CAP : PILLAR) : null : h <= 1 ? CAP : null;
         }
         if (h <= 6) {
            return h == 1 || h == 5 ? CAP : h == 6 ? TUFF : PILLAR;
         }
      } else if (row && !fallen) {
         if (h == 5 || h == 6) {
            // pointed openings between the posts
            int m = side ? Math.floorMod(z, 4) : Math.floorMod(ax, 4);
            boolean haunch = side ? m != 3 : m != 1;
            Direction to = side ? (m == 2 ? N : S) : (m == 0) == x > 0 ? W : E;
            if (h == 6) {
               return TUFF;
            }
            return haunch ? corbel(Blocks.POLISHED_TUFF_STAIRS, to) : null;
         }
         if (h == 1 && !way) {
            return hash(x, 31, z) < 88 ? SHAFT : null;
         }
      }
      if (x == -27 && z == 81) {
         return h == 1 ? chest(N) : null; // half under the roof that fell in
      }
      if (fallen) {
         int heap = 2 - (int) (Math.hypot(x + 25, z - 83) / 1.8);
         return h <= heap ? (hash(x, h, z) < 60 ? of(Blocks.COBBLED_DEEPSLATE) : TILE) : h == heap + 1 && hash(x, 8, z) < 40 ? (heap > 0 ? of(Blocks.MOSS_CARPET) : slab(Blocks.DEEPSLATE_TILE_SLAB)) : null;
      }
      if (h == roof || h == roof - 1 && out == 1) {
         return h == roof ? Citadel.ROOF : corbel(Blocks.DEEPSLATE_TILE_STAIRS, ax >= 24 && z > 48 && z < 93 ? x > 0 ? E : W : z <= 48 ? N : S);
      }
      if (h == roof + 1) {
         // the roof's edge, and what has rooted on it
         return row && !post ? Citadel.ROOF_SLAB : hash(x, 3, z) < 9 && out > 1 ? of(Blocks.MOSS_CARPET) : null;
      }
      if (out == 2 && (side || ax >= 23) && z % 8 == 3 && h == 5 || out == 2 && ax < 23 && ax % 8 == 5 && h == 5) {
         return HUNG;
      }
      // seats against the wall, clear of the doors
      if (h == 1 && out == 0 && (ax == 27 && (z >= 52 && z <= 55 || z >= 75 && z <= 78 || x > 0 && z >= 85 && z <= 88) || z == 97 && ax >= 8 && ax <= 11)) {
         return stair(Blocks.STONE_BRICK_STAIRS, ax == 27 ? x > 0 ? E : W : S);
      }
      if (h <= 3 && ax == 27 && (z == 57 || z == 90)) {
         return h == 1 ? TUFF : h == 2 ? (x * z % 2 == 0 ? of(Blocks.POTTED_FERN) : of(Blocks.POTTED_AZALEA)) : null;
      }
      return null;
   }

   // ---- the fountain ----

   /** The healers' fountain: a worn basin, a bowl on a stem, a hooded figure over it with its hands broken off. */
   private static BlockState basin(int x, int z, int h) {
      double d = fountain(x, z);
      int dx = x, dz = z - 71, pick = hash(x, 17, z);
      if (d > 5.3) {
         return h == 1 ? (pick < 30 ? MOSSY : TUFF) : h == 2 ? ((Math.abs(dx) == Math.abs(dz) || dx == 0 || dz == 0) ? slab(Blocks.POLISHED_TUFF_SLAB) : pick < 12 ? of(Blocks.MOSS_CARPET) : null) : null;
      }
      if (d < 0.9) {
         return h <= 3 ? CAP : h == 4 ? TUFF : h <= 7 ? of(Blocks.POLISHED_ANDESITE) : h == 8 ? of(Blocks.ANDESITE) : h == 9 ? slab(Blocks.POLISHED_ANDESITE_SLAB) : null;
      }
      if (d < 1.2) {
         return h <= 2 ? TUFF : h == 3 ? corbel(Blocks.POLISHED_TUFF_STAIRS, toward(dx, dz)) : h == 4 ? Citadel.WATER : h == 5 ? stair(Blocks.POLISHED_ANDESITE_STAIRS, toward(dx, dz)) : h == 7 && dz == 0 ? corbel(Blocks.POLISHED_ANDESITE_STAIRS, toward(dx, dz)) : null;
      }
      if (d < 2.6) {
         boolean rim = d >= 1.9;
         return h == 1 ? (rim ? Citadel.WATER : TUFF) : h == 3 && !rim ? slabTop(Blocks.POLISHED_TUFF_SLAB) : h == 4 ? (rim ? SHAFT : Citadel.WATER) : h == 3 ? corbel(Blocks.POLISHED_TUFF_STAIRS, toward(dx, dz)) : null;
      }
      return h == 1 ? Citadel.WATER : h == 2 && pick < 14 ? of(Blocks.LILY_PAD) : null;
   }

   private static Direction toward(int dx, int dz) {
      return Math.abs(dx) > Math.abs(dz) ? (dx > 0 ? W : E) : dz > 0 ? N : S;
   }

   // ---- paving and yards ----

   private static BlockState paved(int x, int ax, int z, int h) {
      if (z < 45) {
         return yard(x, ax, z, h);
      }
      // lamps where the walks leave the fountain's round, never on the Paladin's ground
      if ((ax == 12 || ax == 20) && (z == 69 || z == 73)) {
         return h <= 3 ? SHAFT : h == 4 ? LAMP : null;
      }
      return null;
   }

   /** The yards each side of the stair hall: west the wash yard with its well, east the healers' graves. */
   private static BlockState yard(int x, int ax, int z, int h) {
      int pick = hash(x, 61, z);
      if (ax < 15) {
         return null;
      }
      if (x < 0) {
         int wx = x + 20, wz = z - 36;
         if (Math.abs(wx) <= 1 && Math.abs(wz) <= 1) {
            // the well
            return h == 1 ? (wx == 0 && wz == 0 ? Citadel.WATER : MOSSY) : wz == 0 && wx != 0 ? (h <= 3 ? of(Blocks.SPRUCE_FENCE) : h == 4 ? slab(Blocks.SPRUCE_SLAB) : null)
                  : h == 4 ? slab(Blocks.SPRUCE_SLAB) : wx == 0 && wz == 0 && h == 3 ? Citadel.CHAIN : null;
         }
         if (z == 41 && x >= -26 && x <= -17) {
            // a washing line, bare
            return x == -26 || x == -17 ? (h <= 3 ? of(Blocks.SPRUCE_FENCE) : null) : h == 3 ? chain(Direction.Axis.X) : null;
         }
         if (x == -27 && z >= 33 && z <= 39) {
            return h == 1 ? (z % 3 == 0 ? of(Blocks.WATER_CAULDRON).setValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL, 2) : z % 3 == 1 ? barrel(Direction.UP) : slab(Blocks.SPRUCE_SLAB)) : null;
         }
         return h == 1 && pick < 7 ? of(Blocks.SHORT_GRASS) : null;
      }
      // graves in two rows, a yew-dark hedge behind, one opened
      if (x == 27 && z >= 27) {
         return h <= (pick < 50 ? 2 : 3) ? HEDGE : null;
      }
      if (z >= 28 && z <= 42 && (x == 18 || x == 23)) {
         int m = Math.floorMod(z - 28, 5);
         boolean open = x == 18 && z >= 38;
         return m == 0 ? (h == 1 ? STONE : h == 2 ? (pick < 50 ? of(Blocks.STONE_BRICK_WALL) : of(Blocks.CHISELED_STONE_BRICKS)) : null) : m <= 2 ? (h == 1 ? (open ? null : slab(Blocks.STONE_BRICK_SLAB)) : null)
               : m == 3 && h == 1 ? (pick < 50 ? stub(Blocks.WHITE_CANDLE, 1 + pick % 4) : of(Blocks.POTTED_LILY_OF_THE_VALLEY)) : null;
      }
      if (x == 19 && z >= 39 && z <= 40 && h == 1) {
         return slab(Blocks.STONE_BRICK_SLAB); // the lid, pushed off
      }
      return h == 1 && pick < 9 ? of(Blocks.MOSS_CARPET) : null;
   }

   // ---- the four quarters ----

   private static BlockState bed(int x, int ax, int z, int h) {
      int pick = hash(x, 7, z);
      boolean north = z < 71;
      boolean kerb = path(x + 1, z) || path(x - 1, z) || path(x, z + 1) || path(x, z - 1);
      if (h > 6) {
         return null;
      }
      if (kerb) {
         // a stone kerb with a broken hedge behind it
         return h == 1 ? (pick < 10 ? null : pick < 35 ? slab(Blocks.MOSSY_STONE_BRICK_SLAB) : slab(Blocks.POLISHED_TUFF_SLAB)) : null;
      }
      if (x < 0 && north) {
         // north-west, the physic beds: long rows, each its own herb, a sundial where they meet
         int dx = x + 13, dz = z - 60;
         if (dx == 0 && dz == 0) {
            return h == 1 ? CAP : h == 2 ? of(Blocks.POLISHED_TUFF_WALL) : h == 3 ? slab(Blocks.WAXED_CUT_COPPER_SLAB) : null;
         }
         int lane = Math.floorMod(x, 4);
         if (lane == 2 || h > 1) {
            return null;
         }
         BlockState herb = Citadel.HERBS[Math.floorMod(Math.floorDiv(x, 4) * 3 + (z < 60 ? 1 : 0), 6)];
         return lane == 0 ? (pick < 80 ? herb : of(Blocks.SHORT_GRASS)) : pick < 55 ? herb : pick < 75 ? of(Blocks.SHORT_GRASS) : null;
      }
      if (north) {
         // north-east, the apple court: a mown square gone to flowers, a plinth whose statue is gone
         if (x >= 13 && x <= 14 && z >= 58 && z <= 59) {
            return h == 1 ? CAP : h == 2 ? (pick < 50 ? slab(Blocks.POLISHED_ANDESITE_SLAB) : of(Blocks.MOSS_CARPET)) : null;
         }
         return h > 1 ? null : pick < 26 ? of(Blocks.SHORT_GRASS) : pick < 38 ? of(Blocks.OXEYE_DAISY) : pick < 46 ? of(Blocks.POPPY) : pick < 56 ? of(Blocks.PINK_PETALS) : null;
      }
      if (x < 0) {
         // south-west, the wild quarter: nobody has cut anything here since
         if (h == 1 && ax >= 20 && pick < 60 || h == 2 && ax >= 21 && pick < 30) {
            return pick % 4 == 0 ? BLOOM : HEDGE;
         }
         if (pick < 12) {
            return h <= 2 ? of(pick < 6 ? Blocks.LARGE_FERN : Blocks.TALL_GRASS).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF,
                  h == 1 ? net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER : net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER) : null;
         }
         return h > 1 ? null : pick < 40 ? of(Blocks.FERN) : pick < 62 ? of(Blocks.SHORT_GRASS) : pick < 68 ? of(Blocks.BLUE_ORCHID) : null;
      }
      // south-east, the resting court: a ring of seats under a dead tree, planters cracked by frost
      double r = Math.hypot(x - 13, z - 82);
      if (r < 5.6) {
         if (r > 3.6 && r < 4.6) {
            return h == 1 && (x - 13 == 0 || z == 82 || Math.abs(x - 13) <= 1 || Math.abs(z - 82) <= 1) && z != 78 ? stair(Blocks.STONE_BRICK_STAIRS, toward(x - 13, z - 82).getOpposite()) : null;
         }
         return r < 0.9 ? (h == 1 ? of(Blocks.BRICKS) : h == 2 ? of(Blocks.CAMPFIRE).setValue(net.minecraft.world.level.block.CampfireBlock.LIT, false) : null) : null;
      }
      if ((x == 7 || x == 19) && (z == 77 || z == 88)) {
         return h == 1 ? TUFF : h == 2 ? (pick < 50 ? HEDGE : slab(Blocks.POLISHED_TUFF_SLAB)) : null;
      }
      return h > 1 ? null : pick < 12 ? of(Blocks.FERN) : pick < 16 ? of(Blocks.BROWN_MUSHROOM) : pick < 26 ? of(Blocks.SHORT_GRASS) : null;
   }

   // ---- trees ----

   private static BlockState tree(int x, int z, int h) {
      for (int[] t : TREES) {
         int dx = x - t[0], dz = z - t[1];
         double d = Math.hypot(dx, dz);
         if (d > t[3] + 1.5) {
            continue;
         }
         int high = t[2], kind = t[4];
         Block log = kind == 0 || kind == 2 ? Blocks.DARK_OAK_WOOD : Blocks.OAK_WOOD;
         if (d < (kind == 0 ? h <= 1 ? 1.5 : h < high - 1 ? 1.1 : 0.6 : 0.6) && h <= high + (kind == 2 ? 2 : 0)) {
            return of(log);
         }
         // limbs: along the four sides, one higher each step out
         int out = Math.abs(dx) + Math.abs(dz);
         if ((dx == 0 || dz == 0) && out > 0 && out <= t[3] - 1) {
            int from = high - 3 + (dx > 0 ? 1 : dz > 0 ? 2 : dx < 0 ? 0 : -1);
            if (h == from + (out + 1) / 2 || kind == 2 && out > 2 && out % 2 == 1 && h == from + out / 2) {
               return kind == 2 && out > 1 ? of(Blocks.DARK_OAK_FENCE) : log(log, dx != 0 ? Direction.Axis.X : Direction.Axis.Z);
            }
         }
         if (kind == 2 || h < 4) {
            continue;
         }
         double up = (h - high - 0.5) / (t[3] * 0.55), blob = Math.sqrt(d * d / (t[3] * t[3]) + up * up) + (Terrain.noise(x / 2.3 + h, z / 2.3 - h, 57) - 0.5) * 0.5;
         if (blob < 0.95) {
            int pick = Palace.hash(x, h + 7, z) % 100;
            return kind == 0 ? leaves(Blocks.DARK_OAK_LEAVES) : kind == 1 ? (pick < 12 ? BLOOM : leaves(Blocks.OAK_LEAVES)) : pick < 40 ? BLOOM : HEDGE;
         }
      }
      return null;
   }
}
