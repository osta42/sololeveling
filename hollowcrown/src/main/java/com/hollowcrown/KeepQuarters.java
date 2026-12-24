package com.hollowcrown;

import static com.hollowcrown.RoomKit.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The two low floors between library and chapel, nine rooms on each. Below, the physicians: plaster and oak, working
 * rooms. Above, the court: panelled walls, carpets, hearths. The middle room is the only one large enough to fight in.
 * The four side rooms are split in two: north and south one behind the other at 18 out, east and west side by side.
 * Each stair turret opens on a small landing with a door into the room on either side of it.
 */
final class KeepQuarters {
   private static final Block WHITE = Blocks.WHITE_WOOL, CURTAIN = Blocks.LIGHT_GRAY_WOOL;
   private static final BlockState BLACKBOARD = Blocks.BLACK_CONCRETE.defaultBlockState(), QUARTZ = Blocks.SMOOTH_QUARTZ.defaultBlockState();
   private static final BlockState FILE_S = facing(Blocks.BARREL, Direction.SOUTH), PANEL = Blocks.SPRUCE_PLANKS.defaultBlockState();
   private static final BlockState CLOSET = Blocks.STRIPPED_DARK_OAK_WOOD.defaultBlockState(), POT = up(Blocks.DECORATED_POT);
   private static final int MIDDLE = 0, N_IN = 1, N_OUT = 2, S_IN = 3, S_OUT = 4, E_N = 5, E_S = 6, W_N = 7, W_S = 8;

   /** Which of a floor's rooms a column lies in; -1 on a wall, 9 on a stair landing. */
   private static int roomOf(int x, int z) {
      int ax = Math.abs(x), az = Math.abs(z);
      if (ax == 9 && az <= 14 || az == 9 && ax <= 14 || ax <= 9 && az == 18 || az == 0 && ax > 9 || ax == 25 || az == 9 || ax == 9 && az < 18) {
         return -1;
      }
      if (ax < 9 && az < 9) {
         return MIDDLE;
      }
      if (az > 9 && ax < 10) {
         return z < 0 ? az < 18 ? N_IN : N_OUT : az < 18 ? S_IN : S_OUT;
      }
      if (ax > 9 && az < 9) {
         return x > 0 ? z < 0 ? E_N : E_S : z < 0 ? W_N : W_S;
      }
      return az > 18 ? z < 0 ? N_OUT : S_OUT : 9;
   }

   /** The pieces every plan may use: chairs by where their back is, beds by their head, desks, shelves, lamps, rugs. */
   private static RoomPlan plan(int x0, int z0, Block bed, BlockState rug, BlockState border, String... rows) {
      return new RoomPlan(x0, z0, rows).with('T', TABLE).with('D', DESK).with('d', DESK, candles(Blocks.CANDLE, 3, true)).with('p', DESK, up(Blocks.POTTED_FERN)).with('k', DESK, up(Blocks.SKELETON_SKULL))
            .with('q', DESK, lectern(Direction.SOUTH)).with('Q', DESK, lectern(Direction.NORTH)).with('^', seat(Direction.NORTH)).with('v', seat(Direction.SOUTH)).with('<', seat(Direction.WEST)).with('>', seat(Direction.EAST))
            .with('o', slab(Blocks.SPRUCE_SLAB, false)).with('S', BARREL).with('s', BARREL, BARREL).with('C', CAULDRON).with('c', CRAFTING).with('L', RAIL, RAIL, Citadel.LANTERN).with('r', rug).with('w', border)
            .with('U', bed(bed, Direction.NORTH, true)).with('u', bed(bed, Direction.NORTH, false)).with('J', bed(bed, Direction.SOUTH, true)).with('j', bed(bed, Direction.SOUTH, false))
            .with('E', bed(bed, Direction.EAST, true)).with('e', bed(bed, Direction.EAST, false)).with('G', bed(bed, Direction.WEST, true)).with('g', bed(bed, Direction.WEST, false))
            .with('W', CLOSET, CLOSET, CLOSET, slab(Blocks.DARK_OAK_SLAB, false)).with('F', FILE_S, FILE_S, FILE_S, slab(Blocks.SPRUCE_SLAB, false)).with('m', DESK, BLACKBOARD, BLACKBOARD, slab(Blocks.SPRUCE_SLAB, false))
            .with('M', BRICKS, BRICKS, BRICKS, BRICKS, BRICKS, BRICKS, BRICKS).with('f', FIRE, null, null, BRICKS, BRICKS, BRICKS, BRICKS)
            .with('#', CURTAIN.defaultBlockState(), CURTAIN.defaultBlockState(), CURTAIN.defaultBlockState(), slab(Blocks.SPRUCE_SLAB, false)).with('P', BARREL, candles(Blocks.CANDLE, 2, true));
   }

   // ---- the physicians' floor ----

   private static final RoomPlan[] LOWER = {
         // the common room: benches and books round a bare floor
         plan(-8, -8, Blocks.GRAY_BED, Blocks.LIGHT_GRAY_CARPET.defaultBlockState(), Blocks.CYAN_CARPET.defaultBlockState(),
               "BBBL.BB...BB.LBBB", "B...............B", "S...............s", "", "", "L...............L", "<...wwwwwwwww...>", "<...wrrrrrrrw...>", "p...wrrrrrrrw...p", "<...wrrrrrrrw...>",
               "<...wwwwwwwww...>", "L...............L", "", "", "s...............S", "B...............B", "BBBL.BB...BB.LBBB"),
         // the chief physician: a desk to be received at, and his bones and jars along the east wall
         plan(-8, -17, Blocks.GRAY_BED, RED, BLACK_RUG,
               "   BBB.....BBB   ", "Bwwwww......k...a", "BwdDqw.......TT.b", "Bwwvww.......TT.a", "", "", "", "BB.LBBB...BBBL.BB")
               .with('a', DESK, up(Blocks.GLASS), up(Blocks.GLASS), slab(Blocks.DARK_OAK_SLAB, false)).with('b', DESK, up(Blocks.SKELETON_SKULL), null, slab(Blocks.DARK_OAK_SLAB, true)).with('T', QUARTZ, WHITE_RUG),
         // the stillroom, before the winter garden in the apse
         plan(-9, -25, Blocks.GRAY_BED, GREY, GREY,
               "L.................L", "B.................B", "B.................B", "DhD.............DhD", "Dh...............hD", "C.................C", "   Ss.........sS   ").with('h', DESK, BREWING),
         // the royal surgeon: the table under its lamp, instruments, one bed
         plan(-8, 10, Blocks.WHITE_BED, WHITE_RUG, GREY,
               "iC.LiCC...sSiL.BB", "", "", "", "i....tttt......eE", "i....tttt.......P", "C.....o.........k", "   ii.......ii   ")
               .with('i', QUARTZ, up(Blocks.GLASS), slab(Blocks.SMOOTH_QUARTZ_SLAB, false)).with('t', up(Blocks.QUARTZ_BRICKS), WHITE_RUG),
         // the recovery room: four curtained beds under the windows, one of them made up and never used
         plan(-9, 19, Blocks.WHITE_BED, GREY, GREY,
               "   WW.........WW   ", "", "", "", "#...#...#.#...#...#", "#j.o#j..#.#..j#..j#", "#JP.#JP.#p#.PJ#.kJ#"),
         // the senior researcher: a wall of reckoning, books, a desk in the lamplight
         plan(10, -8, Blocks.GRAY_BED, Blocks.GREEN_CARPET.defaultBlockState(), BLACK_RUG,
               "S...BBB...BBBBL", "......B...B...B", "..........B...B", "", "", ".....wwwwww....", ".k...wdDqDw..k.", "BBBLmmmwvwmmmBL"),
         // the assistant: everything on the floor, a cot in the corner
         plan(10, 1, Blocks.BROWN_BED, Blocks.BROWN_CARPET.defaultBlockState(), GREY,
               "LpBBS.SsSxDd.DL", "..x........v...", "......x........", "", ".........x.....", ".............eE", "..x..........oP", "S...SsS...BBS..").with('x', slab(Blocks.SPRUCE_SLAB, false)),
         // the visiting physician: trunks never unpacked, a table of maps
         plan(-24, -8, Blocks.LIGHT_BLUE_BED, Blocks.BLUE_CARPET.defaultBlockState(), GREY,
               "LBBBB...WWS....", "Gg.............", "Pr.............", "", "", "....wwwwww.....", "S...wTtTdw...k.", "sSLBB.v.v.BLssB").with('t', CARTOGRAPHY),
         // the administrator: cabinets to the ceiling, a counter to wait at
         plan(-24, 1, Blocks.GRAY_BED, GREY, GREY,
               "FFFFLFFFFFFLFFF", "", "", "", "....DDdDqDD....", ".........v.....", "B..............", "BBB.L...BDB....")};

   // ---- the court's floor ----

   private static final RoomPlan[] UPPER = {
         // the antechamber: a great carpet between four stone guards
         plan(-8, -8, Blocks.RED_BED, RUNNER, Blocks.YELLOW_CARPET.defaultBlockState(),
               "", "", "", "", "....wwwwwwwww....", "....wrrrrrrrw....", "^...wrrrrrrrw...^", "<...wrrrrrrrw...>", "p...wrrrrrrrw...p", "<...wrrrrrrrw...>", "....wrrrrrrrw....",
               "....wrrrrrrrw....", "....wwwwwwwww....").with('^'),
         // the queen's women: looms, bolts of cloth, an instrument
         plan(-8, -17, Blocks.PINK_BED, Blocks.PINK_CARPET.defaultBlockState(), Blocks.MAGENTA_CARPET.defaultBlockState(),
               "   WWB.....BWW   ", "Lwwwwww...lllll.L", ".wrrnrw..........", ".wrrvrw...o.o....", ".wwwwww..........", "", "", "BB.LabA...bAaL.BB")
               .with('l', up(Blocks.LOOM)).with('n', up(Blocks.NOTE_BLOCK), slab(Blocks.DARK_OAK_SLAB, false)).with('a', up(Blocks.PURPLE_WOOL), up(Blocks.WHITE_WOOL)).with('b', up(Blocks.RED_WOOL), up(Blocks.YELLOW_WOOL), up(Blocks.BLUE_WOOL))
               .with('A', up(Blocks.WHITE_WOOL)),
         // the royal guest chamber: two hearths; the great bed stands in the apse
         plan(-9, -25, Blocks.RED_BED, RED, Blocks.YELLOW_CARPET.defaultBlockState(),
               "L......wrrrw......L", "W......wrrrw......W", "W......wrrrw......W", ".......wrrrw.......", "M.<....wrrrw....>.M", "f.<....wrrrw....>.f", "M                 M"),
         // the officers of the guard: racks, a grindstone, a long mess table
         plan(-8, 10, Blocks.GRAY_BED, GREY, GREY,
               "aa.LgnG...Hh.L.aa", "", "", "", "a...^.^.^.^.^...a", "a...TTdTTTdTT...a", "S...v.v.v.v.v...s", "")
               .with('a', DESK, joined(Blocks.IRON_BARS, true, true, true, true), joined(Blocks.IRON_BARS, true, true, true, true), slab(Blocks.DARK_OAK_SLAB, false)).with('g', GRINDSTONE).with('n', ANVIL).with('G', SMITHING)
               .with('H', up(Blocks.TARGET), up(Blocks.TARGET)).with('h', FLETCHING),
         // the attendants: six narrow beds in a row, a wash stand, linen
         plan(-9, 19, Blocks.BROWN_BED, GREY, GREY,
               "   aW.........Wa   ", "C.................C", "", "", "", ".j..j..j.....j..j..", "PJ.PJ.PJ.dP.PJ.PJ.P").with('a', up(Blocks.WHITE_WOOL), up(Blocks.WHITE_WOOL), up(Blocks.LIGHT_GRAY_WOOL)),
         // the chancellor: a hearth, deep chairs, a desk with its back to the light
         plan(10, -8, Blocks.RED_BED, Blocks.GREEN_CARPET.defaultBlockState(), Blocks.BROWN_CARPET.defaultBlockState(),
               "B...BBB...BBBBB", "......B...B...B", "..............L", "", "", ".wwwwwww....DD.", ".wr<r>rw....Dd.", "BBMMfMMBBLBB.v.").with('<', seat(Direction.WEST)),
         // the gaming room: a board set out, a game left half played, wine
         plan(10, 1, Blocks.RED_BED, RED, BLACK_RUG,
               "BLsSsS.WW.BpBLB", "", "...wwwwwww.....", "...wr^rrrw.....", "...w<Bb>rw.....", "...wrbBrrw...^.", "...wrvrrrw...Ta", "S...ww........v").with('B', up(Blocks.POLISHED_BLACKSTONE), null).with('b', QUARTZ).with('a', TABLE, CAKE),
         // the noble guest: a bed with a view, a mirror, a wardrobe, everything still in its place
         plan(-24, -8, Blocks.PURPLE_BED, RUNNER, Blocks.WHITE_CARPET.defaultBlockState(),
               "LWWWB...BWp....", "wwww...........", "Ggrw...........", "Ggrw...........", "wwww...........", "", "o..............", "DaDLWWBMfMBLpBB").with('a', DESK, up(Blocks.GLASS), up(Blocks.GLASS)),
         // the collector: things under glass that should have stayed in the east wing
         plan(-24, 1, Blocks.GRAY_BED, GREY, BLACK_RUG,
               "BaLbBaBcBbBLaBB", "", "...www.www.....", "...wAw.wCw.....", "...www.www.....", "", "a.............c", "BLb.B...BcB....")
               .with('a', ONYX, up(Blocks.SKELETON_SKULL), null, slab(Blocks.POLISHED_BLACKSTONE_SLAB, true)).with('b', ONYX, POT).with('c', ONYX, CLUSTER).with('A', ONYX, up(Blocks.CRYING_OBSIDIAN), up(Blocks.GLASS))
               .with('C', ONYX, up(Blocks.DRAGON_HEAD), null)};

   static BlockState floor(int x, int z, double rho, boolean upper) {
      int room = roomOf(x, z);
      boolean check = (x + z & 1) == 0;
      if (!upper) {
         return switch (room) {
            case S_IN -> check ? Citadel.CALCITE : Citadel.POLISHED;
            case N_OUT -> check ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState() : Citadel.INNER;
            case MIDDLE -> check ? Citadel.TRIM : Citadel.POLISHED;
            case S_OUT, W_S -> PANEL;
            default -> null;
         };
      }
      return switch (room) {
         case MIDDLE -> Math.floorMod(x, 4) == 0 || Math.floorMod(z, 4) == 0 ? ONYX : Blocks.POLISHED_DIORITE.defaultBlockState();
         case N_OUT, W_N -> (Math.floorDiv(x, 2) + z & 1) == 0 ? Citadel.DARK_PLANKS : TIMBER;
         case S_IN -> check ? Citadel.INNER : Citadel.POLISHED;
         case W_S -> check ? ONYX : Citadel.TILE;
         default -> null;
      };
   }

   static BlockState room(int x, int z, int ax, int az, double rho, int hh, int tall, int pick, boolean upper) {
      int room = roomOf(x, z);
      if (room < 0) {
         return wall(x, z, ax, az, hh, upper, pick);
      }
      if (hh >= tall - 2) {
         BlockState above = ceiling(room, x, z, ax, az, hh - tall, upper, pick);
         if (above != null) {
            return above;
         }
      }
      if (room == 9) {
         return hh == 1 && ax == 10 && az == 10 ? POT : null;
      }
      if (room == MIDDLE && upper) {
         BlockState guard = guard(ax - 7, z > 0 ? 7 - az : 7 - az, hh, z > 0 ? Direction.NORTH : Direction.SOUTH, Citadel.TRIM, BRONZE);
         if (guard != null) {
            return hh < tall ? guard : null;
         }
      }
      if ((room == N_OUT || room == S_OUT) && rho > 24.3 && ax > 9) {
         return null;
      }
      RoomPlan plan = (upper ? UPPER : LOWER)[room];
      if (plan.letter(x, z) == 'B' && !(upper && room == E_S && z > 1)) {
         return hh == 1 ? Citadel.DARK_PLANKS : hh <= 4 ? shelf(x, hh + (upper ? 9 : 0), z, 88) : hh == 5 ? slab(Blocks.DARK_OAK_SLAB, false) : null;
      }
      // the loot chests, each where its owner would have kept it
      Direction chest = hh != 1 ? null : upper ? upperChest(x, z) : lowerChest(x, z);
      if (chest != null) {
         return chest(chest);
      }
      return plan.at(x, z, hh);
   }

   /** Which way a chest on the physicians' floor faces, or null where there is none. */
   private static Direction lowerChest(int x, int z) {
      return x == 8 && z == -15 ? Direction.WEST // the chief physician's, among the jars
            : x == -4 && z == -8 ? Direction.SOUTH // the common room's, in a gap of the shelves
            : x == 8 && z == 13 ? Direction.WEST // the surgeon's, by the patient's bed
            : x == 21 && z == -7 ? Direction.SOUTH : null; // the senior researcher's, in the nook behind a bookcase
   }

   /** The same for the court's floor. */
   private static Direction upperChest(int x, int z) {
      return x == -24 && z == 7 ? Direction.EAST // the collector's
            : x == 8 && z == 2 ? Direction.WEST // the antechamber's, at the end of the bench
            : x == 4 && z == 10 ? Direction.SOUTH : null; // the officers', beside the target
   }

   /** The partitions: a doorway from each landing into both its neighbours, and from the middle room into all four sides. */
   private static BlockState wall(int x, int z, int ax, int az, int hh, boolean upper, int pick) {
      int other = ax == 9 && az != 9 || ax == 25 ? az : ax;
      if (upper && z == 0 && (x >= 12 && x <= 16 || x >= -17 && x <= -15)) {
         return BRICKS; // the backs of the two hearths
      }
      boolean door = ax == 25 ? az == 3 || az == 4 : ax == 9 && az != 9 ? az == 4 || az == 5 || az == 11 || az == 12 : az == 0 ? false : az == 18 ? ax <= 1 : ax <= 1 || ax == 11 || ax == 12;
      if (door && hh <= 3) {
         return null;
      }
      boolean beside = ax == 25 ? az == 2 || az == 5 : ax == 9 && az != 9 ? az == 3 || az == 6 || az == 10 || az == 13 : az == 0 ? false : az == 18 ? ax == 2 : ax == 2 || ax == 10 || ax == 13;
      if (hh == 4 && (door || beside) || beside && hh < 4 || hh == 7) {
         return upper ? Citadel.DARK_PLANKS : TIMBER;
      }
      if (Math.floorMod(other, 4) == 0 && other > 0 && other != 4 && other != 12) {
         return TIMBER;
      }
      return hh <= (upper ? 3 : 1) ? hh == 1 ? DESK : PANEL : upper ? hh == 4 ? TIMBER : Citadel.INNER : pick < 6 ? Blocks.DIORITE.defaultBlockState() : PLASTER;
   }

   /** Every room has its own ceiling: `up` is -1 for the block under the floor above, -2 for the one below that. */
   private static BlockState ceiling(int room, int x, int z, int ax, int az, int up, boolean upper, int pick) {
      int style = (room + (upper ? 4 : 0)) % 9;
      boolean top = up == -1;
      switch (style) {
         case 0, 5 -> { // coffers
            boolean a = Math.floorMod(x, 4) == 0, b = Math.floorMod(z, 4) == 0;
            return top ? a && b ? BRONZE : a ? BEAM_Z : b ? BEAM_X : null : a && b && (ax + az) % 8 == 0 && ax + az > 0 ? Citadel.HANGING : null;
         }
         case 1, 6 -> { // close joists running south
            return top ? Math.floorMod(x, 2) == 0 ? BEAM_Z : null : Math.floorMod(x, 6) == 0 && Math.floorMod(z, 5) == 2 ? Citadel.HANGING : null;
         }
         case 2 -> { // plaster between two cross beams
            return top ? Math.floorMod(z, 5) == 1 ? BEAM_X : PLASTER : Math.floorMod(z, 5) == 1 && Math.floorMod(x, 7) == 0 ? Citadel.HANGING : null;
         }
         case 3 -> { // boards with one heavy beam and bright lamps
            return top ? Math.floorMod(x, 5) == 2 ? BEAM_Z : PANEL : Math.floorMod(x, 5) == 2 && Math.floorMod(z, 3) == 2 ? Citadel.HANGING : null;
         }
         case 4 -> { // cloth drawn across the beams
            return top ? Math.floorMod(x, 4) == 1 ? BEAM_Z : null : Math.floorMod(x, 4) == 1 ? Math.floorMod(z, 4) == 3 ? Citadel.HANGING : null : null;
         }
         case 7 -> { // beams both ways, wide
            return top ? Math.floorMod(x, 6) == 0 ? BEAM_Z : Math.floorMod(z, 4) == 0 ? BEAM_X : null : Math.floorMod(x, 6) == 0 && Math.floorMod(z, 4) == 2 ? Citadel.HANGING : null;
         }
         default -> { // panels in a dark frame
            return top ? Math.floorMod(x, 3) == 0 || Math.floorMod(z, 4) == 0 ? Citadel.DARK_PLANKS : TIMBER : Math.floorMod(x, 6) == 0 && Math.floorMod(z, 8) == 4 ? Citadel.HANGING : null;
         }
      }
   }

   /** The apse on both floors: the winter garden below, the royal guest's bed above. */
   static BlockState apse(int x, int dz, double rho, int hh, boolean upper) {
      int ax = Math.abs(x), pick = dice(x, hh + (upper ? 140 : 120), dz), lat = CitadelKeep.lateral(x, dz), off = lat >= 100 ? lat - 100 : lat;
      boolean corner = CitadelTowers.hip(x, dz, rho) && rho > 10.8, mouth = dz >= 7 && ax <= 9;
      if (corner && !mouth) {
         return upper ? TIMBER : Citadel.PILLAR;
      }
      if (!upper) {
         // stone troughs under every window, a bed in the middle round a copper still, herbs drying from the beams
         if (hh == 7) {
            return spoke(x, dz, 8) || Math.abs(rho - 6) < 0.6 ? TIMBER : null;
         }
         if (hh == 6 || hh == 5) {
            boolean beam = spoke(x, dz, 8) || Math.abs(rho - 6) < 0.6;
            return hh == 6 && beam ? ax == 0 && Math.abs(dz) == 6 || ax == 6 && dz == 0 ? Citadel.HANGING : pick < 45 ? ROOTS : null : null;
         }
         if (!mouth && rho > 9.4) {
            boolean soil = rho > 10.4;
            return hh == 1 ? soil ? Blocks.ROOTED_DIRT.defaultBlockState() : Citadel.SLAB.setValue(net.minecraft.world.level.block.SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.DOUBLE)
                  : hh == 2 && soil && pick < 80 ? HERBS[pick % HERBS.length] : null;
         }
         double d = Math.hypot(x, dz + 1);
         if (d <= 1.5) {
            return hh == 1 ? ONYX_BRICK : hh <= 3 ? d < 0.5 ? COPPER : hh == 2 && d < 1.2 ? BRONZE : null : hh == 4 && d < 0.5 ? COPPER_CARVED : hh == 5 && d < 0.5 ? ROD_UP : null;
         }
         if (hh == 1 && (ax == 3 || ax == 4) && Math.abs(dz + 1) <= 2) {
            return ax == 3 ? CAULDRON.setValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL, 1 + Math.floorMod(dz, 3)) : COMPOSTER;
         }
         if (hh == 1 && x == 0 && dz == -4) {
            return chest(Direction.NORTH); // behind the copper still, clear of the guarded floor before it
         }
         return hh == 1 && dz == 5 && ax >= 4 && ax <= 7 ? DESK : hh == 2 && dz == 5 && ax >= 4 && ax <= 7 ? ax == 5 ? BREWING : POTTED[pick % POTTED.length] : null;
      }
      if (hh == 7) {
         return Math.abs(rho - 6) < 0.6 || spoke(x, dz, 8) ? BRONZE : Blocks.CRIMSON_PLANKS.defaultBlockState();
      }
      // the bed on its step, four posts and a tester over it
      if (ax <= 3 && dz >= -10 && dz <= -5) {
         if (ax == 3 && (dz == -10 || dz == -6)) {
            return hh <= 5 ? CLOSET : hh == 6 ? GOLD : null;
         }
         if (hh == 5) {
            return dz >= -10 && dz <= -6 ? Blocks.RED_WOOL.defaultBlockState() : null;
         }
         if (dz == -10 && hh < 5) {
            return hh <= 3 ? Blocks.RED_WOOL.defaultBlockState() : Citadel.DARK_PLANKS;
         }
         if (hh == 1 && (x == 0 || x == 1) && (dz == -9 || dz == -8)) {
            return bed(Blocks.RED_BED, Direction.NORTH, dz == -9);
         }
         if (hh == 4 && ax == 3) {
            return Blocks.RED_WOOL.defaultBlockState();
         }
         if (hh == 1 && dz == -9 && x == 2) {
            return chest(Direction.EAST); // the royal guest's, between the bed and the window
         }
         if (hh <= 2 && dz == -9 && (x == -2 || x == 3 - 0 && false)) {
            return hh == 1 ? BARREL : candles(Blocks.CANDLE, 3, true);
         }
         if (hh == 1 && dz >= -8) {
            return RED;
         }
      }
      // a writing table west, a bath east, closets between the windows
      if (!mouth && rho > 9.9 && off >= 3 && hh <= 4) {
         return hh == 4 ? slab(Blocks.DARK_OAK_SLAB, false) : CLOSET;
      }
      if (x >= -8 && x <= -6 && dz >= -1 && dz <= 0) {
         return dz == -1 ? hh == 1 ? DESK : hh == 2 && x == -7 ? lectern(Direction.SOUTH) : hh == 2 ? candles(Blocks.CANDLE, 2, true) : null : hh == 1 && x == -7 ? seat(Direction.SOUTH) : null;
      }
      if (x >= 6 && x <= 8 && dz >= -2 && dz <= 1 && hh == 1) {
         return x == 7 && (dz == -1 || dz == 0) ? CAULDRON : slab(Blocks.SMOOTH_QUARTZ_SLAB, true);
      }
      if (hh == 6 && ax == 6 && dz == 0 || hh == 6 && x == 0 && dz == 6) {
         return Citadel.HANGING;
      }
      return hh == 1 && ax <= 2 && dz > -5 ? ax == 2 ? Blocks.YELLOW_CARPET.defaultBlockState() : RED : null;
   }

   private static final BlockState ROD_UP = Blocks.LIGHTNING_ROD.defaultBlockState();
}
