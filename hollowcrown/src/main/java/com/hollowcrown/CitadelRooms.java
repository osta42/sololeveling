package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * What stands inside the Citadel's rooms: light, furniture and the inner walls. Each method answers for one block
 * inside a part of the building, and returns null to leave it empty.
 *
 * Owner 2026-12-22: warm light (lanterns and candles, dark oak and spruce), purple light only in the alchemy and
 * research rooms, no glowing stones in the floors; whole but abandoned; no loot chests yet. Then: "look up interior
 * design and professional build references ... an environment in each room that's immersive, other than just a
 * blockish plan". What that changed (sources in docs/HOLLOW_CROWN.md): rafters across every ceiling, timber posts
 * and skirting on the inner walls, plaster in the infirmary, a hearth as each room's focus, light in three layers
 * (hanging, on the walls, on the tables), real beds, banners, barrels and lecterns, and clutter that says what the
 * room was for.
 */
final class CitadelRooms {
   private static final BlockState BOOKS = Blocks.BOOKSHELF.defaultBlockState(), COBWEB = Blocks.COBWEB.defaultBlockState();
   private static final BlockState TABLE = Blocks.DARK_OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
   private static final BlockState COUNTER = Blocks.SPRUCE_PLANKS.defaultBlockState(), DESK = Blocks.DARK_OAK_PLANKS.defaultBlockState();
   private static final BlockState SEAT = Blocks.DARK_OAK_STAIRS.defaultBlockState(), LOG = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
   private static final BlockState CAULDRON = Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3);
   private static final BlockState EMPTY_CAULDRON = Blocks.CAULDRON.defaultBlockState(), COMPOSTER = Blocks.COMPOSTER.defaultBlockState();
   private static final BlockState FROG = Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState(), PURPLE = Blocks.PURPLE_STAINED_GLASS.defaultBlockState();
   private static final BlockState CRYING = Blocks.CRYING_OBSIDIAN.defaultBlockState();
   private static final BlockState CLUSTER = Blocks.AMETHYST_CLUSTER.defaultBlockState().setValue(AmethystClusterBlock.FACING, Direction.UP);
   private static final BlockState RUNNER = Blocks.PURPLE_CARPET.defaultBlockState(), RED = Blocks.RED_CARPET.defaultBlockState(), GREY = Blocks.GRAY_CARPET.defaultBlockState();
   private static final BlockState BLACK_RUG = Blocks.BLACK_CARPET.defaultBlockState(), WHITE_RUG = Blocks.WHITE_CARPET.defaultBlockState();
   private static final BlockState POST = Blocks.POLISHED_DEEPSLATE_WALL.defaultBlockState(), BRONZE = Blocks.WAXED_EXPOSED_CUT_COPPER.defaultBlockState();
   private static final BlockState ANVIL = Blocks.ANVIL.defaultBlockState(), GRINDSTONE = Blocks.GRINDSTONE.defaultBlockState();
   private static final BlockState SMITHING = Blocks.SMITHING_TABLE.defaultBlockState(), CRAFTING = Blocks.CRAFTING_TABLE.defaultBlockState();
   private static final BlockState CARTOGRAPHY = Blocks.CARTOGRAPHY_TABLE.defaultBlockState(), FLETCHING = Blocks.FLETCHING_TABLE.defaultBlockState();
   private static final BlockState BRICKS = Blocks.BRICKS.defaultBlockState(), FIRE = Blocks.CAMPFIRE.defaultBlockState();
   private static final BlockState MANTLE = Blocks.STONE_BRICK_SLAB.defaultBlockState(), BREWING = Blocks.BREWING_STAND.defaultBlockState();
   private static final BlockState BARREL = Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP);
   private static final BlockState ENCHANTING = Blocks.ENCHANTING_TABLE.defaultBlockState(), SMOKER = Blocks.SMOKER.defaultBlockState();
   private static final BlockState ROOTS = Blocks.HANGING_ROOTS.defaultBlockState(), CAKE = Blocks.CAKE.defaultBlockState();
   private static final BlockState PIPE = Blocks.LIGHTNING_ROD.defaultBlockState(), HAY = Blocks.HAY_BLOCK.defaultBlockState();
   private static final BlockState BEAM_X = Blocks.DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
   private static final BlockState BEAM_Z = Blocks.DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
   private static final BlockState TIMBER = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState(), PLASTER = Blocks.CALCITE.defaultBlockState();
   private static final BlockState WORN = Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), MOSSY = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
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

   /** One half of a bed whose head lies toward `head`. */
   private static BlockState bed(int id, Direction head, boolean isHead) {
      BlockState bed = (id == Citadel.A ? Blocks.LIGHT_BLUE_BED : id == Citadel.B ? Blocks.PURPLE_BED : id == Citadel.C ? Blocks.RED_BED : Blocks.GRAY_BED).defaultBlockState();
      return bed.setValue(BedBlock.FACING, head).setValue(BedBlock.PART, isHead ? BedPart.HEAD : BedPart.FOOT);
   }

   /** A banner hanging on a wall, facing away from it. */
   private static BlockState banner(Direction facing, boolean white) {
      return (white ? Blocks.WHITE_WALL_BANNER : Blocks.PURPLE_WALL_BANNER).defaultBlockState().setValue(WallBannerBlock.FACING, facing);
   }

   private static BlockState lectern(Direction facing) {
      return Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, facing);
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

   // ---- the rooms at the top of the winding stairs ----

   private static BlockState up(net.minecraft.world.level.block.Block block) {
      return block.defaultBlockState();
   }

   /** For each kind of room: what stands round the wall, what may stand on that, what stands out on the floor, what crowns the newel. */
   private static final BlockState[][][] LOFTS = {
         // 0 a relic shrine
         {{Citadel.POLISHED, Citadel.CARVED, Citadel.POLISHED, Citadel.AMETHYST}, {up(Blocks.DECORATED_POT), CLUSTER, null, up(Blocks.SKELETON_SKULL)}, {Citadel.CARVED}, {Citadel.AMETHYST}},
         // 1 an alchemist's eyrie
         {{DESK, CAULDRON, DESK, CRYING, EMPTY_CAULDRON}, {up(Blocks.BREWING_STAND), null, CLUSTER, null, null}, {CAULDRON}, {up(Blocks.BREWING_STAND)}},
         // 2 an armoury
         {{up(Blocks.SMITHING_TABLE), BARREL, up(Blocks.ANVIL), up(Blocks.BLAST_FURNACE), up(Blocks.TARGET)}, {null, Citadel.LANTERN, null, null, null}, {up(Blocks.ANVIL)}, {Citadel.LANTERN}},
         // 3 a map room
         {{up(Blocks.CARTOGRAPHY_TABLE), DESK, up(Blocks.CARTOGRAPHY_TABLE), BARREL}, {null, up(Blocks.DECORATED_POT), null, Citadel.LANTERN}, {up(Blocks.LOOM)}, {Citadel.LANTERN}},
         // 4 an observatory
         {{Citadel.POLISHED, up(Blocks.CARTOGRAPHY_TABLE), Citadel.CALCITE, DESK}, {Citadel.ROD, null, CLUSTER, null}, {up(Blocks.TINTED_GLASS)}, {Citadel.AMETHYST}},
         // 5 a rookery
         {{up(Blocks.HAY_BLOCK), up(Blocks.BONE_BLOCK), up(Blocks.HAY_BLOCK), BARREL}, {null, null, COBWEB, null}, {up(Blocks.HAY_BLOCK)}, {Citadel.LANTERN}},
         // 6 a herb loft
         {{COMPOSTER, up(Blocks.HAY_BLOCK), DESK, BARREL, up(Blocks.MOSS_BLOCK)}, {null, null, POTTED[0], null, up(Blocks.AZALEA)}, {COMPOSTER}, {Citadel.LANTERN}},
         // 7 a guard room
         {{BARREL, up(Blocks.TARGET), DESK, up(Blocks.SMITHING_TABLE)}, {null, null, Citadel.LANTERN, null}, {up(Blocks.CAMPFIRE)}, {Citadel.LANTERN}}};
   private static final int[] LOFT_OF = {0, 1, 2, 3, 0, 0, 0, 0, 4, 5, 6, 0, 0, 0, 0, 0, 0, 7, 7};

   /** One block of the room at the top of a winding stair: `hh` above its floor, `d` from the newel, `wall` where its wall begins. */
   static BlockState loft(int tower, int dx, int dz, double d, double wall, int hh, int pick) {
      BlockState[][] kind = LOFTS[LOFT_OF[tower]];
      if (d < 1.3) {
         return hh <= 2 ? Citadel.PILLAR : hh == 3 ? (dx == 0 && dz == 0 ? kind[3][0] : Citadel.SLAB) : null;
      }
      int slot = Math.floorMod(dx * 3 + dz * 5, kind[0].length);
      if (d > wall - 1.3) {
         // a gap in the ring now and then, so it reads as furniture and not as a second wall
         return Math.floorMod(dx + 2 * dz, 5) == 0 ? (hh == 1 ? Citadel.LANTERN : null) : hh == 1 ? kind[0][slot] : hh == 2 ? kind[1][slot] : null;
      }
      if (hh == 1 && wall > 6 && d > wall - 4.2 && d <= wall - 3 && Citadel.hip(dx, dz, d)) {
         return kind[2][0];
      }
      if (hh == 1 && d <= 2.8) {
         return RUNNER;
      }
      return null;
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
      if (tall >= 20) {
         // the vault: every pillar flares into the ceiling, ribs run to a boss over the middle
         if (radius == 27) {
            double d = Math.min(Math.hypot(ax - 18, az - 7), Math.hypot(ax - 7, az - 18)) - 1.5;
            if (d <= 4 && hh >= tall - (4.5 - d) * (4.5 - d) / 2.0) {
               return hh == (int) Math.ceil(tall - (4.5 - d) * (4.5 - d) / 2.0) ? Citadel.CARVED : Citadel.INNER_DARK;
            }
            // banners on the pillars, facing the middle of the hall
            if (hh == 8 && level != 24 && (ax == 16 && az == 7 || ax == 7 && az == 16)) {
               return banner(ax == 16 ? (x > 0 ? Direction.WEST : Direction.EAST) : (z > 0 ? Direction.NORTH : Direction.SOUTH), false);
            }
         }
         if (hh == tall - 1 && rho <= radius - 2 && !(level == 96 && Math.hypot(x, z + 6) <= 5)) {
            if (rho <= 1.5) {
               return Citadel.AMETHYST;
            }
            if (x == 0 || z == 0 || ax == az) {
               return Citadel.TRIM;
            }
         }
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
            if (hh == 1 && ax == 2 && z >= 7 && z <= 21) {
               return BLACK_RUG;
            }
            if (ringLamp || ax == 4 && z >= 9 && z <= 17 && z % 4 == 1) {
               return lamp(hh);
            }
            if (hh == 1 && rho > 23.2 && rho <= 24.4 && !diagonal && Math.min(ax, az) >= 3 && Math.min(ax, az) <= 9 && z < 18) {
               return seat(ax > az ? (x > 0 ? Direction.EAST : Direction.WEST) : Direction.NORTH);
            }
            // two great hearths, east and west of the dais
            if (rho > 22.5 && rho <= 24.5 && diagonal && Math.abs(ax - az) <= 2 && z < 0) {
               boolean mouth = ax == az;
               return mouth ? (hh == 1 && rho <= 23.6 ? FIRE : hh <= 3 ? null : hh <= 10 ? BRICKS : null) : hh <= 4 ? BRICKS : hh == 5 ? MANTLE : hh == 6 && pick < 60 ? candles(pick, false) : null;
            }
            if (ax == 10 && az == 0 || ax == 0 && z == -10 || ax == 7 && az == 7 || ax == 20 && az == 0 || ax == 14 && az == 14 && z < 0 || x == 0 && z == -20) {
               return chandelier(hh, tall, 10);
            }
         }
         case 24 -> {
            // the royal library (owner 2026-12-22: "lacks the grandness of a library"): two galleries, one over the
            // other, round a tall well; book stacks standing out from the wall on all three floors; the four stair
            // turrets clad in books from floor to vault; a great wheel of lamps hanging over the reading tables
            boolean gallery = rho > 14.5;
            boolean stairHead = ax >= 5 && ax <= 12 && z >= 17;
            int tier = hh / 8, th = hh % 8;
            if (gallery && th == 0) {
               return hh == 8 && stairHead && z < 21 ? null : rho <= 15.5 ? TIMBER : Citadel.DARK_PLANKS;
            }
            if (gallery && tier >= 1 && th == 1 && rho <= 15.5) {
               return Math.floorMod(x + z, 4) == 0 ? TIMBER : Citadel.DARK_PLANKS;
            }
            if (gallery && tier >= 1 && th == 2 && rho <= 15.5 && Math.floorMod(x + z, 4) == 0) {
               return Math.floorMod(x + z, 8) == 0 ? Citadel.LANTERN : candles(pick, false);
            }
            // the turrets' drums, shelved all the way up, a timber ring under each gallery
            double drum = Citadel.rho(ax - 17, az - 17);
            if (drum > 7 && drum <= 8.2 && rho <= 24.5 && !(Math.abs(ax - az) <= 2 && ax < 17)) {
               return th == 7 ? TIMBER : pick < 94 ? BOOKS : Citadel.DARK_PLANKS;
            }
            if (gallery && th == 7 && Math.floorMod(x + z, 6) == 0 && rho < 23) {
               return Citadel.HANGING;
            }
            // stacks standing out from the wall, with aisles between them
            boolean north = az > ax + 3 && Math.floorMod(x, 4) == 0 && ax >= 4 && (z < 0 || tier >= 1);
            boolean sides = ax > az + 3 && Math.floorMod(z, 4) == 0 && az >= 4;
            if (rho > 17.5 && rho <= 24 && (north || sides) && !stairHead && th <= 6) {
               return th == 6 ? TABLE : pick < 92 ? BOOKS : null;
            }
            // between the stacks: a beam across the front of every aisle on the galleries, a runner down each aisle,
            // a desk with a lectern, candles or a plant at its far end (owner 2026-12-22: "too much open space")
            boolean ns = az > ax + 3 && (z < 0 || tier >= 1), ew = ax > az + 3;
            if ((ns || ew) && !stairHead && rho > 17.5 && rho <= 24 && th <= 6) {
               int lane = ns ? x : z;
               if (tier == 2 && ns && z < 0 && ax == 6 && rho > 22.5 && rho <= 23.5 && th <= 2) {
                  // a loot chest at the end of two aisles of the upper gallery
                  return th == 1 ? Blocks.CHEST.defaultBlockState().setValue(net.minecraft.world.level.block.ChestBlock.FACING, Direction.SOUTH) : null;
               }
               boolean mid = Math.floorMod(lane, 4) == 2 && Math.abs(lane) >= 6 || lane == 0;
               if (tier >= 1 && rho <= 18.5 && (th == 6 || th == 5 && mid)) {
                  return th == 6 ? TIMBER : Citadel.HANGING;
               }
               if (mid && th == 1 && rho <= 22.5) {
                  return RUNNER;
               }
               if (mid && lane != 0 && rho > 22.5 && th <= 2) {
                  return th == 1 ? DESK : pick < 40 ? lectern(dir(x, z).getOpposite()) : pick < 75 ? candles(pick, false) : POTTED[pick % POTTED.length];
               }
            }
            if (rho > 23.6 && rho <= 24.8 && tier >= 1 && th <= 6 && !diagonal && Math.min(ax, az) > 2) {
               return BOOKS;
            }
            // the wheel: a ring of timber on four chains, lanterns under it and candles on it
            if (rho > 5.3 && rho <= 6.5 && hh >= 14 && hh <= 16) {
               return hh == 15 ? TIMBER : hh == 14 ? ((x + z & 1) == 0 ? Citadel.HANGING : null) : Math.floorMod(x + z, 3) == 0 ? candles(pick, false) : null;
            }
            if ((ax == 6 && az == 0 || ax == 0 && az == 6) && hh > 16 && hh < tall - 1) {
               return Citadel.CHAIN;
            }
            if (rho < 14 && (ax == 6 || az == 6) && Math.min(ax, az) <= 3 && Math.max(ax, az) == 6) {
               int m = Math.min(ax, az);
               return hh == 1 ? TABLE : hh != 2 ? null : m == 3 ? candles(pick, false) : m == 0 ? lectern(dir(x, z)) : m == 2 && pick < 50 ? POTTED[pick % POTTED.length] : null;
            }
            if (hh == 1 && rho < 14 && (ax == 8 || az == 8) && Math.min(ax, az) <= 3 && Math.max(ax, az) == 8 && Math.min(ax, az) != 0) {
               return seat(dir(x, z));
            }
            if (rho <= 1 && hh <= 2) {
               return hh == 1 ? Citadel.CARVED : ENCHANTING;
            }
            if (hh == 1 && rho <= 4.5) {
               return rho > 3.5 ? BLACK_RUG : RUNNER;
            }
            if (ax == 10 && az == 0 || ax == 0 && az == 10 || ax == 7 && az == 7) {
               return chandelier(hh, tall, 14);
            }
         }
         case 64 -> {
            // the chapel: pews either side of an aisle, facing the apse; an organ over the south door
            if (hh == 1 && ax <= 1 && z >= -24 && z <= 18) {
               return RUNNER;
            }
            if (hh == 1 && ax >= 3 && ax <= 13 && z >= -12 && z <= 15 && Math.floorMod(z, 3) == 0) {
               return seat(Direction.SOUTH);
            }
            if (ax <= 6 && z >= 21 && z <= 23) {
               if (z == 21) {
                  return hh == 1 && ax <= 1 ? seat(Direction.NORTH) : null;
               }
               if (z == 22) {
                  return hh <= 2 ? DESK : hh == 3 && ax <= 2 ? TABLE : null;
               }
               return hh <= 2 ? DESK : hh <= 4 + (6 - ax) * 2 - (ax == 0 ? 2 : 0) ? PIPE : null;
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
               if (z == -1 && (ax == 3 || ax == 4) && hh >= 5 && hh <= 6) {
                  return null;
               }
               if (ax == 5 && (z == -1 || z == 3)) {
                  return hh <= 3 ? Citadel.PILLAR : hh == 4 ? Citadel.LANTERN : null;
               }
            }
            // banners on the drum, either side of the throne
            if (hh == 7 && z == -1 && (ax == 2 || ax == 3)) {
               return banner(Direction.SOUTH, false);
            }
            if (hh == 1 && ax <= 1 && z >= 4 && z <= 16) {
               return RED;
            }
            if (hh == 1 && ax == 2 && z >= 4 && z <= 16) {
               return BLACK_RUG;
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
            // the observation room: a star table under the spire, charts and a lectern at the windows
            if (ax <= 1 && z >= 2 && z <= 4) {
               return hh == 1 ? TABLE : hh == 2 && x == 0 && z == 3 ? CLUSTER : hh == 2 && ax == 1 && z != 3 ? candles(pick, true) : null;
            }
            if (ax == 6 && az == 6 || ax == 8 && az == 0) {
               return lamp(hh);
            }
            if (hh == 1 && rho > 8.2 && rho <= 9.5 && !diagonal && Math.min(ax, az) >= 3) {
               return Math.min(ax, az) == 3 ? CARTOGRAPHY : Math.min(ax, az) == 4 ? lectern(dir(x, z).getOpposite()) : null;
            }
            if (hh == 1 && rho <= 6 && rho > 2.5 && Math.floorMod(ax + az, 2) == 0) {
               return BLACK_RUG;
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
         return door ? null : hh == 1 ? DESK : Math.floorMod(other, 4) == 3 ? TIMBER : Citadel.INNER;
      }
      if (hh == tall - 1) {
         return Math.floorMod(x, 4) == 2 ? BEAM_Z : null;
      }
      if (hh == tall - 2 && Math.floorMod(x, 8) == 2 && Math.floorMod(z, 6) == 3) {
         return Citadel.HANGING;
      }
      if (ax == 7 && az == 7 || Math.max(ax, az) == 13 && Math.min(ax, az) == 5) {
         return lamp(hh);
      }
      if (ax < 9 && az < 9) {
         // the middle room: a round council table on a rug
         double d = Math.hypot(x, z);
         if (d <= 2.3) {
            return hh == 1 ? TABLE : hh == 2 && d < 1 ? candles(pick, false) : hh == 2 && d > 1.9 && pick < 40 ? POTTED[pick % POTTED.length] : null;
         }
         return hh != 1 ? null : d > 3 && d < 4.2 && (x == 0 || z == 0 || ax == az) ? seat(dir(x, z)) : d <= 5.5 ? (d > 4.6 ? BLACK_RUG : RUNNER) : null;
      }
      // the outer rooms: a bed and a barrel in the side rooms, shelves on the inner walls, a desk under the windows
      int low = Math.min(ax, az), high = Math.max(ax, az);
      if (low <= 7 && high >= 11 && high <= 12 && low >= 5 && low <= 6) {
         Direction head = ax > az ? (x > 0 ? Direction.WEST : Direction.EAST) : (z > 0 ? Direction.NORTH : Direction.SOUTH);
         return hh != 1 ? null : low == 5 ? Blocks.GRAY_BED.defaultBlockState().setValue(BedBlock.FACING, head).setValue(BedBlock.PART, high == 11 ? BedPart.HEAD : BedPart.FOOT)
               : high == 11 ? BARREL : null;
      }
      boolean inner = ax == 10 || az == 10 || ax == 8 || az == 8;
      if (inner && hh <= 4 && high > 13 && low > 2 && low != 15 && low != 16 && low != 9 && pick < 80) {
         return BOOKS;
      }
      if (rho > 21 && rho <= 22.2 && Math.floorMod(x + z, 4) < 2) {
         return hh == 1 ? DESK : hh == 2 && pick < 50 ? candles(pick, false) : null;
      }
      if (hh == 1 && rho > 19.8 && rho <= 21 && Math.floorMod(x + z, 4) == 0) {
         return seat(dir(x, z).getOpposite());
      }
      return null;
   }

   /** Inside the apse: `dz` counts from its own centre. */
   static BlockState apse(int x, int dz, double rho, int level, int hh) {
      int ax = Math.abs(x);
      if (level == 64) {
         if (x == 0 && dz == -10 && hh <= 2) {
            // a loot chest behind the altar
            return hh == 1 ? Blocks.CHEST.defaultBlockState().setValue(net.minecraft.world.level.block.ChestBlock.FACING, Direction.SOUTH) : null;
         }
         // the altar under the great windows, on a step
         if (dz >= -8 && dz <= -4 && ax <= 4) {
            if (hh == 1) {
               return Citadel.POLISHED;
            }
            if (dz >= -7 && dz <= -6 && ax <= 2) {
               return hh == 2 ? Citadel.CARVED : hh == 3 && dz == -6 ? candles(ax + 1, false) : hh == 3 && x == 0 ? Citadel.AMETHYST : null;
            }
            return hh == 2 && ax == 4 && (dz == -8 || dz == -4) ? Citadel.LANTERN : null;
         }
         if (hh == 1 && ax <= 1 && dz > -4) {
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

   /** The inner walls of a wing: skirting, timber posts in line with the rafters, plaster in the infirmary, worn stone elsewhere. */
   static BlockState partition(Citadel.Block b, int x, int ax, int z, int k, int hh, int tall) {
      int theme = THEMES[b.id() - Citadel.A][k];
      if (hh == tall - 1 || hh == 1) {
         return DESK;
      }
      if (ax > 35 && ax != 54 ? Math.floorMod(ax, 4) == 1 : Math.floorMod(z, 4) == 1) {
         return TIMBER;
      }
      if (theme == WARD || theme == TREATMENT) {
         return PLASTER;
      }
      if (theme == LAB) {
         return Citadel.INNER_DARK;
      }
      int p = Palace.hash(x, hh + k * 16, z) % 100;
      return p < 12 ? WORN : p < 19 ? MOSSY : Citadel.INNER;
   }

   /** Inside a wing's rooms and corridor: `k` is the storey, `tall` its height floor to floor. */
   static BlockState wing(Citadel.Block b, int x, int z, int ax, int k, int hh, int tall) {
      int id = b.id();
      if (ax <= 34) {
         return corridor(b, x, z, ax, k, hh, tall);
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
      int da = ax - a1, db = a2 - ax, dn = z - z1, ds = z2 - z, mid = (z1 + z2) / 2, depth = a2 - a1 + 1;
      int pick = Palace.hash(x, k * 16 + hh, z) % 100, spot = Palace.hash(x, k, z) % 100;
      int theme = THEMES[id - Citadel.A][k];
      boolean lab = theme == LAB, beam = Math.floorMod(ax, 4) == 1;
      boolean lit = Math.floorMod(ax, 8) == 1 && (dn == 2 || ds == 2);
      // the ceiling: rafters across the room, lanterns hanging under them
      if (hh == tall - 1) {
         return lab && lit ? FROG : beam ? BEAM_Z : (da == 0 || db == 0) && (dn == 0 || ds == 0) && spot < 70 ? COBWEB : null;
      }
      if (hh == tall - 2) {
         if (lit) {
            return lab ? PURPLE : Citadel.HANGING;
         }
         // herbs drying under the rafters
         return beam && (theme == APOTHECARY || theme == DINING) && spot < 45 ? ROOTS : null;
      }
      // the way in stays clear, and so does the way through to a bay
      boolean doorway = da <= 2 && Math.abs(z - mid) <= 3 || deep && a1 == 36 && db <= 2 && Math.abs(z - mid) <= 3;
      if (doorway || deep && a1 == 55 && db <= 1) {
         return null;
      }
      boolean north = dn == 0, south = ds == 0;
      // the hearth: a brick fireplace in the north wall, a mantle with candles, two seats before it
      if (theme != LAB && theme != STORAGE && depth >= 16) {
         int hx = da - 13;
         if (north && Math.abs(hx) <= 2) {
            if (hx == 0) {
               return hh == 1 ? FIRE : hh == 2 ? null : BRICKS;
            }
            if (Math.abs(hx) == 2) {
               return null;
            }
            return hh <= 3 ? BRICKS : hh == 4 ? MANTLE : hh == 5 && spot < 70 ? (spot < 40 ? candles(spot, false) : POTTED[spot % POTTED.length]) : null;
         }
         if (dn == 2 && Math.abs(hx) == 2 && theme != WARD) {
            return hh == 1 ? seat(Direction.SOUTH) : null;
         }
         if (dn == 1 && Math.abs(hx) <= 1 || dn == 2 && Math.abs(hx) <= 1) {
            return hh == 1 && dn == 2 ? RED : null;
         }
         if (dn <= 2 && Math.abs(hx) <= 3) {
            return null;
         }
      }
      if (hh > 6) {
         return null;
      }
      switch (theme) {
         case WARD -> {
            // beds with their heads to the side walls, a barrel and a candle between them, a banner over every other bed
            int row = dn <= 1 ? dn : ds <= 1 ? ds : -1;
            if (row >= 0 && da >= 2) {
               int m = Math.floorMod(da, 3);
               Direction head = dn <= 1 ? Direction.NORTH : Direction.SOUTH;
               if (m == 0) {
                  return hh == 1 ? bed(id, head, row == 0) : hh == 4 && row == 0 && Math.floorMod(da, 6) == 0 ? banner(head.getOpposite(), true) : null;
               }
               if (m == 1 && row == 0) {
                  return hh == 1 ? BARREL : hh == 2 ? (spot < 55 ? candles(spot, false) : spot < 80 ? POTTED[spot % POTTED.length] : null) : null;
               }
               return null;
            }
            if (hh == 1 && Math.abs(z - mid) <= 1 && da >= 1 && db >= 2) {
               return z == mid ? WHITE_RUG : GREY;
            }
            // a washstand at the far end
            if (db == 0 && Math.abs(z - mid) <= 1) {
               return hh == 1 ? (z == mid ? CAULDRON : COUNTER) : hh == 2 && z != mid ? candles(spot, false) : null;
            }
         }
         case TREATMENT -> {
            // treatment beds down the middle under low lamps, a side table at each, basins and jars on one wall, books on the other
            if (z == mid && da >= 3 && db >= 2) {
               int m = Math.floorMod(da, 6);
               if (m <= 1) {
                  return hh == 1 ? Blocks.WHITE_BED.defaultBlockState().setValue(BedBlock.FACING, x > 0 ? Direction.WEST : Direction.EAST).setValue(BedBlock.PART, m == 0 ? BedPart.HEAD : BedPart.FOOT)
                        : null;
               }
               if (m == 3) {
                  return hh == 1 ? TABLE : hh == 2 ? (spot < 50 ? BREWING : candles(spot, false)) : null;
               }
            }
            if (hh == 1 && Math.abs(z - mid) == 1 && da >= 2 && db >= 2) {
               return GREY;
            }
            if (north && da >= 1) {
               int m = Math.floorMod(da, 4);
               if (hh == 1) {
                  return m == 1 ? CAULDRON : m == 3 ? BARREL : COUNTER;
               }
               return hh != 2 ? null : m == 0 ? POTTED[spot % POTTED.length] : m == 2 && spot < 60 ? candles(spot, false) : m == 2 ? BREWING : null;
            }
            if (south && da >= 1 && hh <= 4 && Math.floorMod(ax, 4) != 1) {
               return hh == 4 ? TABLE : pick < 85 ? BOOKS : null;
            }
            if (db == 0 && hh == 1 && dn >= 2 && ds >= 2) {
               return Math.floorMod(dn, 2) == 0 ? BARREL : COUNTER;
            }
         }
         case DINING -> {
            // one long table laid for a meal that never came, benches, the kitchen's ovens and kegs along the walls
            if (da >= 3 && db >= 3) {
               if (z == mid) {
                  int m = Math.floorMod(da, 8);
                  return hh == 1 ? TABLE : hh != 2 ? null : m == 0 ? candles(spot, false) : m == 4 ? CAKE : m == 2 || m == 6 ? POTTED[spot % POTTED.length] : null;
               }
               if (hh == 1 && Math.abs(z - mid) == 1 && Math.floorMod(da, 5) != 2) {
                  return seat(z < mid ? Direction.NORTH : Direction.SOUTH);
               }
               if (hh == 1 && Math.abs(z - mid) == 2) {
                  return RED;
               }
            }
            if (north && da >= 1) {
               int m = Math.floorMod(da, 5);
               if (hh == 1) {
                  return m == 0 ? CAULDRON : m == 1 ? CRAFTING : m == 2 ? SMOKER : m == 3 ? COUNTER : BARREL;
               }
               return hh == 2 && m == 3 ? POTTED[spot % POTTED.length] : hh == 2 && m == 4 && spot < 50 ? BARREL : hh == 4 ? TABLE : hh == 5 && spot < 40 ? POTTED[spot % POTTED.length] : null;
            }
            if (south && da >= 1 && hh <= 2 && Math.floorMod(da, 4) != 3) {
               return hh == 1 || spot < 55 ? BARREL.setValue(BarrelBlock.FACING, Direction.NORTH) : null;
            }
            if (db == 0 && hh <= 2 && dn >= 2 && ds >= 2) {
               return spot < 60 ? HAY : hh == 1 ? COMPOSTER : null;
            }
         }
         case RECEPTION -> {
            // a long desk across the room with the ledger on it, benches for those who wait, the registers behind
            if (da == 8 && dn >= 2 && ds >= 2) {
               return hh == 1 ? DESK : hh != 2 ? null : z == mid ? lectern(x > 0 ? Direction.WEST : Direction.EAST) : Math.floorMod(dn, 3) == 0 ? candles(spot, false) : null;
            }
            if ((north || south) && da >= 1 && da <= 6 && hh == 1) {
               return seat(north ? Direction.NORTH : Direction.SOUTH);
            }
            if (south && da >= 11 && hh <= 5 && Math.floorMod(ax, 4) != 1) {
               return hh == 5 ? TABLE : pick < 85 ? BOOKS : null;
            }
            if (north && da >= 17 && hh <= 4 && pick < 85) {
               return BOOKS;
            }
            if (db == 0 && dn >= 2 && ds >= 2) {
               return hh == 1 ? (Math.floorMod(dn, 2) == 0 ? BARREL : DESK) : hh == 2 && Math.floorMod(dn, 2) == 1 ? candles(spot, false) : null;
            }
            if (hh == 1 && Math.abs(z - mid) <= 1 && da < 8) {
               return z == mid ? RUNNER : BLACK_RUG;
            }
         }
         case LAB -> {
            // work tables crowded with stills, crystals and purple candles; glowing vats on one wall; an enchanter's table at the end
            boolean bench = (z == mid - 2 || z == mid + 2) && da >= 3 && db >= 5 && Math.floorMod(da, 6) <= 2;
            if (bench) {
               return hh == 1 ? TABLE : hh != 2 ? null : spot < 25 ? CLUSTER : spot < 50 ? candles(spot, true) : spot < 72 ? BREWING : spot < 85 ? POTTED[spot % POTTED.length] : null;
            }
            if (db >= 1 && db <= 3 && Math.abs(z - mid) <= 1) {
               if (db == 2 && z == mid) {
                  return hh == 1 ? ENCHANTING : null;
               }
               return hh == 1 ? RUNNER : null;
            }
            if (db == 0 && Math.abs(z - mid) <= 2) {
               return hh <= 3 ? BOOKS : hh == 4 ? TABLE : hh == 5 && z == mid ? CLUSTER : null;
            }
            if (north && da >= 1) {
               if (Math.floorMod(ax, 4) == 3) {
                  return hh == 1 ? CRYING : hh == 2 ? PURPLE : hh == 3 ? PURPLE : hh == 4 ? Citadel.AMETHYST : null;
               }
               return hh <= 3 && pick < 80 ? BOOKS : hh == 4 ? TABLE : null;
            }
            if (south && da >= 1) {
               int m = Math.floorMod(da, 4);
               if (hh == 1) {
                  return m == 0 ? CAULDRON : m == 1 ? COUNTER : m == 2 ? BARREL : EMPTY_CAULDRON;
               }
               return hh == 2 && m == 1 ? (spot < 40 ? CLUSTER : spot < 70 ? BREWING : candles(spot, true)) : hh == 4 ? TABLE : hh == 5 && spot < 35 ? candles(spot, true) : null;
            }
         }
         case STORAGE -> {
            // barrels and crates stacked in rows with aisles between, sacks of straw at the end
            if (Math.floorMod(dn, 4) <= 1 && da >= 3 && db >= 2) {
               int stack = Palace.hash(x, k + 40, z) % 4;
               if (hh <= stack) {
                  return spot < 45 ? BARREL.setValue(BarrelBlock.FACING, spot < 20 ? Direction.UP : spot < 32 ? Direction.NORTH : Direction.SOUTH) : spot < 65 ? COUNTER : spot < 80 ? LOG
                        : spot < 90 ? COMPOSTER : Citadel.DARK_PLANKS;
               }
               return hh == stack + 1 && stack > 0 ? (spot < 8 ? COBWEB : spot < 14 ? Citadel.LANTERN : null) : null;
            }
            if (db == 0 && hh <= 2) {
               return spot < 70 ? HAY : null;
            }
         }
         case APOTHECARY -> {
            // counters of potted herbs and stills, a shelf of more above, basins in the middle
            if ((north || south) && da >= 1) {
               if (hh == 1) {
                  return Math.floorMod(da, 5) == 4 ? BARREL : COUNTER;
               }
               return hh == 2 ? (spot < 60 ? POTTED[spot % POTTED.length] : spot < 78 ? BREWING : candles(spot, false)) : hh == 4 ? TABLE : hh == 5 && spot % 3 == 0 ? POTTED[(spot + 3) % POTTED.length] : null;
            }
            if (z == mid && da >= 4 && db >= 3) {
               int m = Math.floorMod(da, 4);
               return hh == 1 ? (m == 0 ? CAULDRON : m == 1 ? TABLE : m == 2 ? COMPOSTER : null) : hh == 2 && m == 1 ? candles(spot, false) : null;
            }
            if (hh == 1 && Math.abs(z - mid) == 1 && da >= 3 && db >= 2) {
               return GREY;
            }
         }
         default -> {
            // the study and archives: stacks of books across the far half, a reading corner by the hearth, a desk under the window
            if (Math.floorMod(dn, 3) == 1 && da >= 18 && db >= 3 && hh <= 5) {
               return hh == 5 ? TABLE : pick < 90 ? BOOKS : null;
            }
            if (da >= 5 && da <= 9 && Math.abs(z - mid) <= 1) {
               if (z == mid && da >= 6 && da <= 8) {
                  return hh == 1 ? TABLE : hh == 2 ? (da == 7 ? lectern(Direction.SOUTH) : candles(spot, false)) : null;
               }
               return hh == 1 ? RUNNER : null;
            }
            if (hh == 1 && da >= 6 && da <= 8 && Math.abs(z - mid) == 2) {
               return seat(z < mid ? Direction.NORTH : Direction.SOUTH);
            }
            if (db == 0 && dn >= 1 && ds >= 1) {
               return hh == 1 ? (Math.floorMod(dn, 3) == 0 ? CARTOGRAPHY : DESK) : hh == 2 && Math.floorMod(dn, 3) == 1 ? candles(spot, false) : null;
            }
            if (south && da >= 1 && da <= 16 && hh <= 4 && Math.floorMod(ax, 4) != 1 && pick < 88) {
               return BOOKS;
            }
         }
      }
      return null;
   }

   /** A wing's corridor: rafters, lanterns under them, a runner, banners on the inner wall, benches and potted herbs under the windows. */
   private static BlockState corridor(Citadel.Block b, int x, int z, int ax, int k, int hh, int tall) {
      int id = b.id();
      boolean stairs = (id == Citadel.A || id == Citadel.D) && (Citadel.flight(id, 30, z, k) > 0 || Citadel.flight(id, 33, z, k) > 0
            || k > 0 && (Citadel.flight(id, 30, z, k - 1) > 0 || Citadel.flight(id, 33, z, k - 1) > 0));
      boolean ends = z <= b.z1() + 1 || z >= b.z2() - 1;
      if (stairs || ends) {
         return ax == 32 && hh == 1 && !stairs ? RUNNER : null;
      }
      if (hh == tall - 1) {
         return Math.floorMod(z, 5) == 0 ? BEAM_X : null;
      }
      if (hh == tall - 2) {
         return ax == 32 && Math.floorMod(z, 5) == 0 ? Citadel.HANGING : null;
      }
      if (ax == 34 && hh == 5 && Math.floorMod(z, 10) == (id == Citadel.FF ? 0 : 5)) {
         return banner(x > 0 ? Direction.WEST : Direction.EAST, false);
      }
      if (ax == 30 && id != Citadel.A && id != Citadel.D && z > b.z1() + 3 && z < b.z2() - 3 && Math.abs(z - 62) > 3) {
         int m = Math.floorMod(z, 7);
         return hh != 1 ? null : m == 2 || m == 3 ? seat(x > 0 ? Direction.WEST : Direction.EAST) : m == 5 ? POTTED[Palace.hash(x, k, z) % POTTED.length] : null;
      }
      return hh == 1 && ax == 32 ? RUNNER : hh == 1 && (ax == 31 || ax == 33) ? BLACK_RUG : null;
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
         // the stair hall and the transepts: chandeliers, standing lamps, banners
         if (id == Citadel.NARTHEX) {
            if (hh == 1 && ax <= 1 && level == 0) {
               return RUNNER;
            }
            if (hh == 1 && ax == 2 && level == 0) {
               return BLACK_RUG;
            }
            if (ax == 4 && Math.floorMod(z, 5) == 0 && level == 0) {
               return lamp(hh);
            }
            if (ax == 5 && hh == 8 && level == 0 && Math.floorMod(z, 6) == 3) {
               return banner(x > 0 ? Direction.WEST : Direction.EAST, false);
            }
            return x == 0 && (z == 30 || z == 38) ? chandelier(hh, tall, level == 0 ? 14 : 10) : null;
         }
         if (ax >= 26 && ax <= 38 && (ax - 26) % 6 == 0 && Math.abs(z) == 6) {
            return lamp(hh);
         }
         if (level == 24 && Math.abs(z) == 8 && ax >= 26 && ax <= 39 && hh <= 6) {
            return BOOKS;
         }
         if (level == 0 && hh == 1 && z == 0 && ax >= 24 && ax <= 39) {
            return RUNNER;
         }
         return z == 0 && (ax == 28 || ax == 36) ? chandelier(hh, tall, 12) : null;
      }
      if (hh == tall - 1) {
         return Math.floorMod(x, 4) == 1 ? BEAM_Z : null;
      }
      if (hh == tall - 2 && Math.floorMod(x, 8) == 1 && Math.floorMod(z, 6) == 3) {
         return Citadel.HANGING;
      }
      boolean road = (id == Citadel.GATE || id == Citadel.RANGE) && k == 0 && ax <= 4;
      if (road || hh > 5) {
         return null;
      }
      if (id == Citadel.GATE || id == Citadel.RANGE) {
         if (k == 0) {
            // guard room and armoury: anvils, a grindstone and benches along the back wall, a table by the road, kegs
            if (dn == 0 && ax >= 6) {
               int m = Math.floorMod(ax, 5);
               return hh != 1 ? null : m == 0 ? ANVIL : m == 1 ? SMITHING : m == 2 ? GRINDSTONE : m == 3 ? FLETCHING : BARREL;
            }
            if (ds == 1 && ax >= 8 && ax <= 22 && Math.floorMod(ax, 6) <= 2) {
               return hh == 1 ? TABLE : hh == 2 && Math.floorMod(ax, 6) == 1 ? candles(spot, false) : null;
            }
            if (ds == 0 && ax >= 8 && ax <= 22 && Math.floorMod(ax, 6) <= 2 && hh == 1) {
               return seat(Direction.SOUTH);
            }
            return null;
         }
         // barracks: beds down both sides, a barrel at each
         int row = dn <= 1 ? dn : ds <= 1 ? ds : -1;
         if (row >= 0 && Math.min(dw, de) >= 1) {
            int m = Math.floorMod(x, 3);
            Direction head = dn <= 1 ? Direction.NORTH : Direction.SOUTH;
            return hh != 1 ? null : m == 0 ? Blocks.GRAY_BED.defaultBlockState().setValue(BedBlock.FACING, head).setValue(BedBlock.PART, row == 0 ? BedPart.HEAD : BedPart.FOOT)
                  : m == 1 && row == 0 ? BARREL : null;
         }
         return hh == 1 && dn == ds ? GREY : null;
      }
      if (id == Citadel.BAY_W || id == Citadel.BAY_E) {
         return hh == 1 && Math.floorMod(z, 3) == 0 && ax >= 77 ? seat(x > 0 ? Direction.EAST : Direction.WEST) : null;
      }
      // the rooms behind the keep (offices, archives, the physicians' own rooms): shelves, a desk with a ledger, a seat, a rug
      if ((dn == 0 || de == 0 && x > 0 || dw == 0 && x < 0) && hh <= 4 && spot < 80 && Math.floorMod(x + z, 7) != 0) {
         return BOOKS;
      }
      if (dn >= 6 && dn <= 7 && ax >= 36 && ax <= 42) {
         if (dn == 6) {
            return hh == 1 ? DESK : hh == 2 ? (ax == 39 ? lectern(Direction.SOUTH) : ax % 2 == 0 ? candles(spot, false) : null) : null;
         }
         return hh == 1 && ax % 3 == 0 ? seat(Direction.SOUTH) : null;
      }
      if (hh == 1 && dn >= 9 && dn <= 13 && ax >= 35 && ax <= 43) {
         return dn == 9 || dn == 13 || ax == 35 || ax == 43 ? BLACK_RUG : RUNNER;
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
