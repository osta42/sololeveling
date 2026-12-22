package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * What stands inside the Citadel's rooms: light and furniture. Each method answers for one block of air inside a
 * part of the building, and returns null to leave it empty.
 *
 * Owner 2026-12-22: warm light (lanterns and candles, dark oak and spruce), purple light only in the alchemy and
 * research rooms, no glowing stones in the floors; whole but abandoned; no loot chests yet. Nothing here has a block
 * entity (so no real beds, chests or bells): the land is written straight into the chunk, where those would not be made.
 */
final class CitadelRooms {
   private static final BlockState BOOKS = Blocks.BOOKSHELF.defaultBlockState(), COBWEB = Blocks.COBWEB.defaultBlockState();
   private static final BlockState PILLOW = Blocks.SMOOTH_QUARTZ_SLAB.defaultBlockState(), BLANKET = Blocks.PURPUR_SLAB.defaultBlockState();
   private static final BlockState COT = Blocks.SMOOTH_QUARTZ_SLAB.defaultBlockState(), BLUE_BLANKET = Blocks.DARK_PRISMARINE_SLAB.defaultBlockState();
   private static final BlockState TABLE = Blocks.DARK_OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
   private static final BlockState COUNTER = Blocks.SPRUCE_PLANKS.defaultBlockState(), DESK = Blocks.DARK_OAK_PLANKS.defaultBlockState();
   private static final BlockState SEAT = Blocks.DARK_OAK_STAIRS.defaultBlockState(), LOG = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
   private static final BlockState CAULDRON = Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3);
   private static final BlockState EMPTY_CAULDRON = Blocks.CAULDRON.defaultBlockState(), COMPOSTER = Blocks.COMPOSTER.defaultBlockState();
   private static final BlockState FROG = Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState(), PURPLE = Blocks.PURPLE_STAINED_GLASS.defaultBlockState();
   private static final BlockState CRYING = Blocks.CRYING_OBSIDIAN.defaultBlockState();
   private static final BlockState CLUSTER = Blocks.AMETHYST_CLUSTER.defaultBlockState().setValue(AmethystClusterBlock.FACING, Direction.UP);
   private static final BlockState RUNNER = Blocks.PURPLE_CARPET.defaultBlockState(), RED = Blocks.RED_CARPET.defaultBlockState(), GREY = Blocks.GRAY_CARPET.defaultBlockState();
   private static final BlockState POST = Blocks.POLISHED_DEEPSLATE_WALL.defaultBlockState(), BRONZE = Blocks.WAXED_EXPOSED_CUT_COPPER.defaultBlockState();
   private static final BlockState ANVIL = Blocks.ANVIL.defaultBlockState(), GRINDSTONE = Blocks.GRINDSTONE.defaultBlockState();
   private static final BlockState SMITHING = Blocks.SMITHING_TABLE.defaultBlockState(), CRAFTING = Blocks.CRAFTING_TABLE.defaultBlockState();
   private static final BlockState CARTOGRAPHY = Blocks.CARTOGRAPHY_TABLE.defaultBlockState(), FLETCHING = Blocks.FLETCHING_TABLE.defaultBlockState();
   private static final BlockState OVEN = Blocks.BRICKS.defaultBlockState();
   private static final BlockState[] POTTED = {Blocks.POTTED_ALLIUM.defaultBlockState(), Blocks.POTTED_AZURE_BLUET.defaultBlockState(), Blocks.POTTED_FERN.defaultBlockState(),
         Blocks.POTTED_LILY_OF_THE_VALLEY.defaultBlockState(), Blocks.POTTED_BLUE_ORCHID.defaultBlockState(), Blocks.POTTED_RED_MUSHROOM.defaultBlockState(),
         Blocks.POTTED_BROWN_MUSHROOM.defaultBlockState(), Blocks.POTTED_CORNFLOWER.defaultBlockState(), Blocks.POTTED_DEAD_BUSH.defaultBlockState()};
   private static final BlockState[] HERBS = {Blocks.ALLIUM.defaultBlockState(), Blocks.LILY_OF_THE_VALLEY.defaultBlockState(), Blocks.CORNFLOWER.defaultBlockState(),
         Blocks.AZURE_BLUET.defaultBlockState(), Blocks.FERN.defaultBlockState(), Blocks.AZALEA.defaultBlockState(), Blocks.FLOWERING_AZALEA.defaultBlockState(),
         Blocks.PINK_TULIP.defaultBlockState(), Blocks.BLUE_ORCHID.defaultBlockState()};

   private static final int WARD = 0, TREATMENT = 1, DINING = 2, RECEPTION = 3, LAB = 4, STORAGE = 5, APOTHECARY = 6, STUDY = 7;
   private static final int[][] THEMES = {
         {WARD, TREATMENT, TREATMENT, WARD}, // A: main infirmary ward; advanced treatment; surgery; upper ward
         {TREATMENT, WARD, WARD}, // B: examination and treatment; private recovery suites
         {DINING, WARD}, // C: kitchen and dining; guest rooms
         {RECEPTION, LAB, LAB, STUDY}, // D: reception and registration; alchemy laboratory; study
         {STORAGE, LAB, LAB}, // E: storage and medical supplies; research labs, restricted rooms
         {APOTHECARY, STUDY}}; // F: apothecary; study and archives

   private CitadelRooms() {
   }

   private static BlockState candles(int pick, boolean purple) {
      return (purple ? Blocks.PURPLE_CANDLE : Blocks.CANDLE).defaultBlockState().setValue(CandleBlock.CANDLES, 1 + pick % 4).setValue(CandleBlock.LIT, true);
   }

   private static BlockState seat(Direction back) {
      return SEAT.setValue(StairBlock.FACING, back);
   }

   /** A chandelier hangs on a chain at this column of a tall room: the lantern at `drop` above the floor. */
   private static BlockState chandelier(int hh, int tall, int drop) {
      return hh == drop ? Citadel.HANGING : hh > drop && hh < tall ? Citadel.CHAIN : null;
   }

   /** A lantern on a post, standing on the floor. */
   private static BlockState lamp(int hh) {
      return hh <= 2 ? POST : hh == 3 ? Citadel.LANTERN : null;
   }

   private static Direction dir(int x, int z) {
      return Math.abs(x) > Math.abs(z) ? (x > 0 ? Direction.EAST : Direction.WEST) : (z > 0 ? Direction.SOUTH : Direction.NORTH);
   }

   // ---- the keep ----

   /** Inside the keep: `level` is the floor below, `next` the one above, `hh` the height above the floor. */
   static BlockState keep(int x, int z, double rho, int level, int next, int hh) {
      int ax = Math.abs(x), az = Math.abs(z), tall = next - level;
      int radius = level < Citadel.TIER1 ? 27 : level < Citadel.TIER2 ? 19 : 12;
      int pick = Palace.hash(x, level + 31, z) % 100;
      boolean diagonal = ax + az > 1.4143 * Math.max(ax, az);
      if (level == 48 || level == 56) {
         return quarters(x, z, ax, az, rho, hh, tall, pick);
      }
      // lanterns on brackets round the wall
      if (rho > radius - 3.2 && rho <= radius - 2 && Math.floorMod(x + 2 * z, 5) == 0 && tall >= 8) {
         if (hh == 6) {
            return Citadel.TRIM;
         }
         if (hh == 5) {
            return Citadel.HANGING;
         }
      }
      boolean ringLamp = (ax == 12 && az == 5 || ax == 5 && az == 12) && radius > 12;
      switch (level) {
         case 0 -> {
            // the grand hall: a runner from the door to the dais, lamps on posts, benches under the walls
            if (hh == 1 && ax <= 1 && z >= 7 && z <= 21) {
               return RUNNER;
            }
            if (ringLamp || ax == 4 && z >= 9 && z <= 17 && z % 4 == 1) {
               return lamp(hh);
            }
            if (hh == 1 && rho > 23.2 && rho <= 24.4 && !diagonal && Math.min(ax, az) >= 3 && Math.min(ax, az) <= 9 && z < 18) {
               return seat(ax > az ? (x > 0 ? Direction.EAST : Direction.WEST) : Direction.NORTH);
            }
            if (ax == 10 && az == 0 || ax == 0 && z == -10 || ax == 7 && az == 7 || ax == 20 && az == 0 || ax == 14 && az == 14 && z < 0 || x == 0 && z == -20) {
               return chandelier(hh, tall, 10);
            }
         }
         case 24 -> {
            // the royal library: a gallery round a well, shelves under it and on it, reading tables in the middle
            boolean gallery = rho > 15.5;
            boolean stairHead = ax >= 5 && ax <= 12 && z >= 17;
            if (gallery && hh == 8) {
               return stairHead && z < 21 ? null : Citadel.DARK_PLANKS;
            }
            if (gallery && hh == 9 && rho <= 16.5) {
               return Citadel.DARK_PLANKS;
            }
            if (gallery && hh == 7 && Math.floorMod(x + z, 6) == 0 && rho < 23) {
               return Citadel.HANGING;
            }
            boolean rack = rho > 17.5 && rho <= 24 && (az > ax ? Math.floorMod(x, 4) == 0 && ax >= 4 && az > ax + 3 : Math.floorMod(z, 4) == 0 && az >= 12 && ax > az + 3);
            if (rack && !stairHead && z < 17 && hh <= 5) {
               return BOOKS;
            }
            if (rho > 23.6 && rho <= 24.8 && hh >= 9 && hh <= 14 && !diagonal && Math.min(ax, az) > 2) {
               return BOOKS;
            }
            if (rho < 14 && (ax == 6 || az == 6) && Math.min(ax, az) <= 3 && Math.max(ax, az) == 6) {
               return hh == 1 ? TABLE : hh == 2 && Math.min(ax, az) % 2 == 1 ? candles(pick, false) : null;
            }
            if (hh == 1 && rho < 14 && (ax == 8 || az == 8) && Math.min(ax, az) <= 3 && Math.max(ax, az) == 8 && Math.min(ax, az) != 0) {
               return seat(dir(x, z));
            }
            if (hh == 1 && rho <= 3.5) {
               return RUNNER;
            }
            if (ax == 10 && az == 0 || ax == 0 && az == 10 || ax == 7 && az == 7) {
               return chandelier(hh, tall, 14);
            }
         }
         case 64 -> {
            // the chapel: pews either side of an aisle, facing the apse
            if (hh == 1 && ax <= 1 && z >= -24 && z <= 18) {
               return RUNNER;
            }
            if (hh == 1 && ax >= 3 && ax <= 13 && z >= -12 && z <= 15 && Math.floorMod(z, 3) == 0) {
               return seat(Direction.SOUTH);
            }
            if (ax == 15 && Math.floorMod(z, 6) == 0 && az <= 12) {
               return lamp(hh);
            }
            if (ax == 8 && az == 0 || ax == 0 && az == 8 || ax == 6 && az == 6) {
               return chandelier(hh, tall, 14);
            }
         }
         case 96 -> {
            // the throne room: the throne on a stepped dais before the stair drum, a red runner to it, lamps down the hall
            if (ax <= 5 && z >= -1 && z <= 3) {
               int steps = z <= 1 ? 2 : z == 2 ? 1 : 0;
               if (ax <= 4 && hh <= steps) {
                  return hh == steps && ax <= 1 ? Citadel.AMETHYST : Citadel.POLISHED;
               }
               if (z == -1 && ax <= 1) {
                  // the throne: a seat between carved arms
                  return hh == 3 && x == 0 ? seat(Direction.NORTH) : hh >= 3 && hh <= 4 && ax == 1 ? Citadel.CARVED : null;
               }
               if (ax == 5 && (z == -1 || z == 3)) {
                  return hh <= 3 ? Citadel.PILLAR : hh == 4 ? Citadel.LANTERN : null;
               }
            }
            if (hh == 1 && ax <= 1 && z >= 4 && z <= 16) {
               return RED;
            }
            if (ax == 7 && z >= 5 && z <= 14 && z % 4 == 1 || ax == 13 && (z == 0 || z == -8)) {
               return lamp(hh);
            }
            if (ax == 9 && z == 9 || ax == 12 && z == -3 || x == 0 && z == 10) {
               return chandelier(hh, tall, 12);
            }
         }
         case 120 -> {
            // the bell chamber: a great bronze bell on a chain, open arches all round
            double bell = Math.hypot(x, z - 3);
            if (bell <= 1.6 && hh >= 6 && hh <= 9) {
               return hh == 9 && bell > 1.1 ? null : hh == 6 && bell < 1 ? Citadel.PILLAR : BRONZE;
            }
            if (x == 0 && z == 3 && hh >= 10) {
               return Citadel.CHAIN;
            }
            if (ax == 7 && az == 0 || x == 0 && z == 9) {
               return lamp(hh);
            }
         }
         default -> {
            // the observation room: a star table under the spire
            if (ax <= 1 && z >= 2 && z <= 4) {
               return hh == 1 ? TABLE : hh == 2 && x == 0 && z == 3 ? CLUSTER : null;
            }
            if (ax == 6 && az == 6 || ax == 8 && az == 0) {
               return lamp(hh);
            }
         }
      }
      if (hh == tall - 1 && rho > radius - 2.9 && diagonal && Math.abs(ax - az) <= 1 && pick < 60) {
         return COBWEB;
      }
      return null;
   }

   /** The physician's quarters, offices and archives: nine rooms on each of two low floors. */
   private static BlockState quarters(int x, int z, int ax, int az, double rho, int hh, int tall, int pick) {
      if (ax == 9 || az == 9) {
         int other = ax == 9 ? az : ax;
         boolean door = hh <= 3 && (other <= 1 || other == 15 || other == 16) && !(ax == 9 && az == 9);
         return door ? null : Citadel.INNER;
      }
      if (hh == tall - 1 && Math.floorMod(x, 6) == 3 && Math.floorMod(z, 6) == 3) {
         return Citadel.HANGING;
      }
      if (ax == 7 && az == 7 || Math.max(ax, az) == 13 && Math.min(ax, az) == 5) {
         return lamp(hh);
      }
      if (ax < 9 && az < 9) {
         // the middle room: a round table
         double d = Math.hypot(x, z);
         return d <= 2.3 && hh == 1 ? TABLE : d < 1 && hh == 2 ? candles(pick, false) : hh == 1 && d > 3 && d < 4.2 && (x == 0 || z == 0) ? seat(dir(x, z)) : null;
      }
      // the outer rooms: shelves on the inner walls, a desk under the windows
      int low = Math.min(ax, az), high = Math.max(ax, az);
      boolean inner = ax == 10 || az == 10 || ax == 8 || az == 8;
      if (inner && hh <= 4 && high > 11 && low > 2 && low != 15 && low != 16 && low != 9 && pick < 80) {
         return BOOKS;
      }
      if (rho > 21 && rho <= 22.2 && Math.floorMod(x + z, 4) < 2) {
         return hh == 1 ? DESK : hh == 2 && pick < 50 ? candles(pick, false) : null;
      }
      return null;
   }

   /** Inside the apse: `dz` counts from its own centre. */
   static BlockState apse(int x, int dz, double rho, int level, int hh) {
      int ax = Math.abs(x);
      if (level == 64) {
         // the altar under the great windows
         if (dz >= -7 && dz <= -6 && ax <= 2) {
            return hh == 1 ? Citadel.CARVED : hh == 2 && dz == -6 ? candles(ax + 1, false) : hh == 2 && x == 0 ? Citadel.AMETHYST : null;
         }
         if (hh == 1 && ax <= 1 && dz > -5) {
            return RUNNER;
         }
         if (ax == 6 && (dz == -4 || dz == 4)) {
            return lamp(hh);
         }
         return x == 0 && dz == 0 ? chandelier(hh, 24, 12) : null;
      }
      if (ax == 7 && Math.abs(dz) == 3 || x == 0 && dz == -9) {
         return lamp(hh);
      }
      return null;
   }

   // ---- the wings ----

   /** Inside a wing's rooms and corridor: `k` is the storey, `tall` its height floor to floor. */
   static BlockState wing(Citadel.Block b, int x, int z, int ax, int k, int hh, int tall) {
      int id = b.id();
      if (ax <= 34) {
         // the corridor: a runner down the middle lane, lanterns over it
         if (ax == 30 && id != Citadel.A && id != Citadel.D && z > b.z1() + 3 && z < b.z2() - 3 && Math.abs(z - 62) > 3) {
            // benches and potted herbs under the courtyard windows
            int m = Math.floorMod(z, 7);
            return hh != 1 ? null : m == 2 || m == 3 ? seat(x > 0 ? Direction.WEST : Direction.EAST) : m == 5 ? POTTED[Palace.hash(x, k, z) % POTTED.length] : null;
         }
         if (ax != 32 || z <= b.z1() + 1 || z >= b.z2() - 1) {
            return null;
         }
         return hh == 1 ? RUNNER : hh == tall - 1 && Math.floorMod(z, 5) == 0 ? Citadel.HANGING : null;
      }
      int outer = Math.max(Math.abs(b.x1()), Math.abs(b.x2())) - 2;
      int a1 = 36, a2 = outer;
      boolean deep = id == Citadel.B || id == Citadel.E;
      if (deep) {
         if (ax < 54) {
            a2 = 53;
         } else {
            a1 = 55;
         }
      }
      int z1 = b.z1() + 2, z2 = b.z2() - 2;
      for (int c : Citadel.crosses(id)) {
         if (z < c) {
            z2 = c - 1;
            break;
         }
         z1 = c + 1;
      }
      int da = ax - a1, db = a2 - ax, dn = z - z1, ds = z2 - z, mid = (z1 + z2) / 2;
      int pick = Palace.hash(x, k * 16 + hh, z) % 100, spot = Palace.hash(x, k, z) % 100;
      int theme = THEMES[id - Citadel.A][k];
      boolean lab = theme == LAB;
      // light: a lantern grid under the ceiling
      if (Math.floorMod(da, 6) == 3 && Math.floorMod(dn, 5) == 2) {
         if (hh == tall - 1) {
            return lab ? FROG : Citadel.HANGING;
         }
         if (lab && hh == tall - 2) {
            return PURPLE;
         }
      }
      if (hh == tall - 1 && (da == 0 || db == 0) && (dn == 0 || ds == 0) && spot < 70) {
         return COBWEB;
      }
      // the way in stays clear, and so does the way through to a bay
      boolean doorway = da <= 2 && Math.abs(z - mid) <= 3 || deep && a1 == 36 && db <= 2 && Math.abs(z - mid) <= 3;
      if (doorway || hh > 6 || deep && a1 == 55 && db <= 1) {
         return null;
      }
      boolean north = dn == 0, south = ds == 0;
      // lanterns on brackets down the side walls
      if ((north || south) && Math.floorMod(da, 6) == 0 && da > 0 && theme != STUDY && theme != STORAGE) {
         if (hh == 5) {
            return lab ? Citadel.AMETHYST : Citadel.TRIM;
         }
         if (hh == 4) {
            return lab ? FROG : Citadel.HANGING;
         }
      }
      switch (theme) {
         case WARD -> {
            // beds with their heads to the side walls, a stand and a candle between them, a runner down the middle
            int row = dn <= 1 ? dn : ds <= 1 ? ds : -1;
            if (row >= 0 && da >= 2) {
               int m = Math.floorMod(da, 3);
               if (m == 0) {
                  return hh == 1 ? (row == 0 ? PILLOW : id == Citadel.A ? BLUE_BLANKET : BLANKET) : null;
               }
               if (m == 1 && row == 0) {
                  return hh == 1 ? COUNTER : hh == 2 && spot < 65 ? candles(spot, false) : null;
               }
               return null;
            }
            if (hh == 1 && z == mid && da >= 1) {
               return GREY;
            }
         }
         case TREATMENT -> {
            // treatment tables down the middle, a counter of basins and jars on one wall, books on the other
            if (z == mid && da >= 3 && db >= 2 && Math.floorMod(da, 5) <= 1) {
               return hh == 1 ? COT : null;
            }
            if (z == mid && da >= 3 && db >= 2 && Math.floorMod(da, 5) == 3) {
               return hh == 1 ? TABLE : hh == 2 ? candles(spot, false) : null;
            }
            if (north && da >= 1) {
               int m = Math.floorMod(da, 4);
               if (hh == 1) {
                  return m == 1 ? CAULDRON : m == 3 ? BOOKS : COUNTER;
               }
               return hh != 2 ? null : m == 0 ? POTTED[spot % POTTED.length] : m == 2 && spot < 60 ? candles(spot, false) : m == 3 ? BOOKS : null;
            }
            if (south && da >= 1 && hh <= 3 && Math.floorMod(da, 6) != 0 && pick < 85) {
               return BOOKS;
            }
         }
         case DINING -> {
            // one long table with benches, the kitchen's counters and ovens along the wall
            if (da >= 3 && db >= 3) {
               if (z == mid) {
                  return hh == 1 ? TABLE : hh == 2 && Math.floorMod(da, 4) == 0 ? candles(spot, false) : null;
               }
               if (hh == 1 && Math.abs(z - mid) == 1 && Math.floorMod(da, 5) != 2) {
                  return seat(z < mid ? Direction.NORTH : Direction.SOUTH);
               }
            }
            if (north && da >= 1) {
               int m = Math.floorMod(da, 5);
               if (hh == 1) {
                  return m == 0 ? CAULDRON : m == 1 ? CRAFTING : m == 2 ? COMPOSTER : m == 3 ? COUNTER : OVEN;
               }
               return hh == 2 && m == 3 ? POTTED[spot % POTTED.length] : hh <= 3 && m == 4 ? OVEN : null;
            }
            if (south && da >= 1 && hh == 1 && Math.floorMod(da, 3) != 2) {
               return LOG;
            }
         }
         case RECEPTION -> {
            // a long desk across the room, benches for those who wait, the registers behind
            if (da == 8 && dn >= 2 && ds >= 2) {
               return hh == 1 ? DESK : hh == 2 && Math.floorMod(dn, 3) == 0 ? candles(spot, false) : null;
            }
            if ((north || south) && da >= 1 && da <= 6 && hh == 1) {
               return seat(north ? Direction.NORTH : Direction.SOUTH);
            }
            if ((north || south) && da >= 11 && hh <= 4 && pick < 85) {
               return BOOKS;
            }
            if (hh == 1 && z == mid && da < 8) {
               return RUNNER;
            }
         }
         case LAB -> {
            // work tables with crystals and purple candles, glowing vats on one wall, basins and books on the other
            boolean bench = (z == mid - 2 || z == mid + 2) && da >= 3 && db >= 2 && Math.floorMod(da, 6) <= 2;
            if (bench) {
               return hh == 1 ? TABLE : hh != 2 ? null : spot < 30 ? CLUSTER : spot < 65 ? candles(spot, true) : spot < 80 ? POTTED[spot % POTTED.length] : null;
            }
            if (north && da >= 1) {
               if (Math.floorMod(da, 4) == 0) {
                  return hh == 1 ? CRYING : hh == 2 ? PURPLE : hh == 3 ? Citadel.AMETHYST : null;
               }
               return hh <= 3 && pick < 80 ? BOOKS : null;
            }
            if (south && da >= 1) {
               int m = Math.floorMod(da, 3);
               if (hh == 1) {
                  return m == 0 ? CAULDRON : m == 1 ? COUNTER : EMPTY_CAULDRON;
               }
               return hh == 2 && m == 1 ? (spot < 50 ? CLUSTER : candles(spot, true)) : null;
            }
            if (db == 0 && hh == 1 && Math.floorMod(dn, 3) == 1) {
               return CRYING;
            }
         }
         case STORAGE -> {
            // stacked crates and timber in rows
            if (Math.floorMod(dn, 4) <= 1 && da >= 3 && db >= 1) {
               int stack = Palace.hash(x, k + 40, z) % 4;
               return hh <= stack ? (spot < 45 ? COUNTER : spot < 75 ? LOG : spot < 88 ? COMPOSTER : Citadel.DARK_PLANKS) : hh == stack + 1 && spot < 8 ? COBWEB : null;
            }
         }
         case APOTHECARY -> {
            // counters of potted herbs, a shelf of more above, basins in the middle
            if ((north || south) && da >= 1) {
               if (hh == 1) {
                  return COUNTER;
               }
               return hh == 2 ? (spot < 75 ? POTTED[spot % POTTED.length] : candles(spot, false)) : hh == 4 ? TABLE : hh == 5 && spot % 3 == 0 ? POTTED[(spot + 3) % POTTED.length] : null;
            }
            if (z == mid && da >= 4 && db >= 3) {
               int m = Math.floorMod(da, 4);
               return hh == 1 ? (m == 0 ? CAULDRON : m == 1 ? TABLE : m == 2 ? COMPOSTER : null) : hh == 2 && m == 1 ? candles(spot, false) : null;
            }
         }
         default -> {
            // the study and archives: stacks of books across the room, a desk under the window
            if (Math.floorMod(dn, 3) == 1 && da >= 4 && db >= 3 && hh <= 5) {
               return pick < 90 ? BOOKS : null;
            }
            if (db == 0 && dn >= 1 && ds >= 1) {
               return hh == 1 ? (Math.floorMod(dn, 3) == 0 ? CARTOGRAPHY : DESK) : hh == 2 && Math.floorMod(dn, 3) == 1 ? candles(spot, false) : null;
            }
            if (da == 1 && (dn == 0 || ds == 0)) {
               return lamp(hh);
            }
         }
      }
      return null;
   }

   // ---- the other straight-sided parts ----

   /** Inside the gatehouse, the south range, the rooms behind the keep, the transepts and the stair hall. */
   static BlockState hall(Citadel.Block b, int x, int z, int k, int level, int hh, int tall) {
      int id = b.id(), ax = Math.abs(x), spot = Palace.hash(x, k + 7, z) % 100;
      int dn = z - b.z1() - 2, ds = b.z2() - 2 - z, dw = x - b.x1() - 2, de = b.x2() - 2 - x;
      if (hh == tall - 1 && (dn == 0 || ds == 0) && (dw == 0 || de == 0) && spot < 70) {
         return COBWEB;
      }
      if (tall >= 14) {
         // the stair hall and the transepts: chandeliers and standing lamps
         if (id == Citadel.NARTHEX) {
            if (hh == 1 && ax <= 1 && level == 0) {
               return RUNNER;
            }
            if (ax == 4 && Math.floorMod(z, 5) == 0 && level == 0) {
               return lamp(hh);
            }
            return x == 0 && (z == 30 || z == 38) ? chandelier(hh, tall, level == 0 ? 14 : 10) : null;
         }
         if (ax >= 26 && ax <= 38 && (ax - 26) % 6 == 0 && Math.abs(z) == 6) {
            return lamp(hh);
         }
         if (level == 24 && Math.abs(z) == 8 && ax >= 26 && ax <= 39 && hh <= 6) {
            return BOOKS;
         }
         return z == 0 && (ax == 28 || ax == 36) ? chandelier(hh, tall, 12) : null;
      }
      if (hh == tall - 1 && Math.floorMod(x, 6) == 3 && Math.floorMod(z, 6) == 3) {
         return Citadel.HANGING;
      }
      boolean road = (id == Citadel.GATE || id == Citadel.RANGE) && k == 0 && ax <= 4;
      if (road || hh > 5) {
         return null;
      }
      if (id == Citadel.GATE || id == Citadel.RANGE) {
         if (k == 0) {
            // guard room and armoury: anvils, a grindstone and benches along the back wall, a table by the road
            if (dn == 0 && ax >= 6) {
               int m = Math.floorMod(ax, 5);
               return hh != 1 ? null : m == 0 ? ANVIL : m == 1 ? SMITHING : m == 2 ? GRINDSTONE : m == 3 ? FLETCHING : COUNTER;
            }
            if (ds == 1 && ax >= 8 && ax <= 22 && Math.floorMod(ax, 6) <= 2) {
               return hh == 1 ? TABLE : hh == 2 && Math.floorMod(ax, 6) == 1 ? candles(spot, false) : null;
            }
            return null;
         }
         // barracks: bunks down both sides
         int row = dn <= 1 ? dn : ds <= 1 ? ds : -1;
         if (row >= 0 && Math.floorMod(x, 3) == 0 && Math.min(dw, de) >= 1) {
            return hh == 1 ? (row == 0 ? PILLOW : BLUE_BLANKET) : hh == 3 ? TABLE : null;
         }
         return null;
      }
      if (id == Citadel.BAY_W || id == Citadel.BAY_E) {
         return hh == 1 && Math.floorMod(z, 3) == 0 && ax >= 77 ? seat(x > 0 ? Direction.EAST : Direction.WEST) : null;
      }
      // the rooms behind the keep (offices, archives, the physicians' own rooms): shelves, a desk, a seat
      if ((dn == 0 || de == 0 && x > 0 || dw == 0 && x < 0) && hh <= 4 && spot < 80 && Math.floorMod(x + z, 7) != 0) {
         return BOOKS;
      }
      if (dn >= 6 && dn <= 7 && ax >= 36 && ax <= 42) {
         return hh == 1 ? (dn == 6 ? DESK : ax % 3 == 0 ? seat(Direction.SOUTH) : null) : hh == 2 && dn == 6 && ax % 2 == 0 ? candles(spot, false) : null;
      }
      return null;
   }

   // ---- the conservatory ----

   static BlockState gardenFloor(int dx, int dz, double rho) {
      boolean path = Math.abs(dx) <= 1 || Math.abs(dz) <= 1 || rho > 9.5 || rho < 3.5;
      return rho < 2.2 ? Citadel.WATER : path ? Palace.paving(dx, dz) : Math.floorMod(dx + dz, 5) == 0 ? Citadel.MOSS : Citadel.GRASS;
   }

   static BlockState gardenPlant(int x, int z, int dx, int dz, double rho) {
      boolean path = Math.abs(dx) <= 1 || Math.abs(dz) <= 1 || rho > 9.5 || rho < 3.5;
      if (path) {
         return rho >= 2.2 && rho < 3.5 ? Citadel.TRIM : null;
      }
      int pick = Palace.hash(x, 13, z) % 100;
      return pick < 78 ? HERBS[pick % HERBS.length] : null;
   }
}
