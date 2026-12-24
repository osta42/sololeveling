package com.hollowcrown;

import static com.hollowcrown.GroundsKit.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Inside the two blocks behind the keep, where the castle was governed. North-west: the hall of petitions, the
 * personnel records, the war room, the cabinet of relics, the sealed council. North-east: the medical registry, the
 * senior researchers' offices, the restricted records, the inquest. The stair hall and the side arms are
 * {@link ArmRooms}; the bays at the wings' ends are here.
 */
final class RearRooms {
   private static final BlockState CAP = Citadel.CARVED, SLATE = Citadel.POLISHED, STONE = Citadel.INNER, WORN = of(Blocks.CRACKED_STONE_BRICKS);
   private static final BlockState SPRUCE = Citadel.PLANKS, OAK = Citadel.DARK_PLANKS, TIMBER = of(Blocks.STRIPPED_DARK_OAK_LOG), LIGHTWOOD = of(Blocks.STRIPPED_SPRUCE_LOG);
   private static final BlockState BOOKS = of(Blocks.BOOKSHELF), CRATE = barrel(Direction.UP), LIGHT = candle(Blocks.CANDLE, 3), LAMP = Citadel.LANTERN, HUNG = Citadel.HANGING, CHAIN = Citadel.CHAIN;
   private static final BlockState PLASTER = Citadel.CALCITE, BARS = of(Blocks.IRON_BARS), TABLE = slabTop(Blocks.DARK_OAK_SLAB), CASE = of(Blocks.GLASS);
   private static final BlockState OAK_X = log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X), OAK_Z = log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Z);
   private static final BlockState SPRUCE_X = log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X), SPRUCE_Z = log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z);

   private RearRooms() {
   }

   static BlockState hall(Citadel.Block b, int x, int z, int k, int level, int hh, int tall) {
      Raw room = (px, pz, h) -> !b.inside(px, pz) || h > tall ? SOLID : switch (b.id()) {
         case Citadel.NARTHEX -> ArmRooms.stairHall(px, pz, k, h);
         case Citadel.TRANS_E, Citadel.TRANS_W -> ArmRooms.arm(b.id() == Citadel.TRANS_W, px, pz, level, h, tall);
         case Citadel.NW -> northWest(b, px, pz, k, h, tall);
         case Citadel.NE -> northEast(b, px, pz, k, h, tall);
         default -> bay(b, px, pz, k, h, tall);
      };
      return join(room, x, z, hh);
   }

   /** The stair tower's door and the ground floor's south door: nothing stands before them. */
   private static boolean way(int x, int z, int k, int hh, double tx, double tz) {
      int ax = Math.abs(x);
      return hh <= 5 && (k == 0 && ax >= 31 && ax <= 33 && z >= -17 || Math.hypot(x - tx, z - tz) <= 2.4);
   }

   // ---- north-west: the castle's government ----

   private static final Plan PETITIONS = new Plan(
         "TTTTTTTTTTT.SSSS.S.",
         "TTTTTTTTTT.........",
         "TTTTTTTTT..^..^..^.",
         "TTTTTTT....OOOOOOOo",
         "...................",
         "...................",
         "...................",
         ".......#...........",
         "ddddde.#...........",
         "dddjde.#..^^^..^^^.",
         "hdhjde.#...........",
         "hddjde.............",
         "Hddlderrrrrrrrrrrr.",
         "hddjde.............",
         "hdhjde.#...........",
         "dddjde.#..vvv..vvv.",
         "ddddde.#...........",
         ".......#...........",
         "...................",
         "...................",
         "...................",
         "...................",
         "c..................",
         "cb.................",
         "SSS.S...SSS.L......")
         .put('S', BOOKS, BOOKS, barrel(S), BOOKS).put('O', OAK, null).put('o', OAK, LIGHT).put('#', of(Blocks.DARK_OAK_FENCE))
         .put('d', SLATE).put('e', stair(Blocks.POLISHED_DEEPSLATE_STAIRS, W)).put('j', SLATE, OAK, LIGHT).put('l', SLATE, OAK, face(Blocks.LECTERN, E))
         .put('h', SLATE, stair(Blocks.DARK_OAK_STAIRS, W), OAK, TABLE).put('H', SLATE, stair(Blocks.DARK_OAK_STAIRS, W), TIMBER, of(Blocks.GILDED_BLACKSTONE), CAP)
         .put('r', of(Blocks.BLUE_CARPET)).put('c', CRATE, CRATE).put('b', CRATE).put('L', face(Blocks.LECTERN, N));

   private static final Plan PERSONNEL = new Plan(
         "TTTTTTTTTTT.BBBBBBB",
         "TTTTTTTTTT........B",
         "TTTTTTTTT.........B",
         "TTTTTTT....t^tt...B",
         "...................",
         "...................",
         "...................",
         ".......FBBFBBFBBF..",
         "B......G..G..G..G..",
         "B..................",
         "B..................",
         "B..FBBFBBFBBFBBF...",
         "...G..G..G..G..G...",
         "...................",
         "...................",
         ".......FBBFBBFBBF..",
         "B......G..G..G..G..",
         "B..................",
         "B...........p......",
         "B..FBBFBBF.pbbp.p..",
         "...G..G..G...pb....",
         "..............p....",
         "...................",
         "..t................",
         "BBBB.tv.BBBB..BBBBB")
         .put('B', BOOKS, BOOKS, BOOKS, OAK).put('F', TIMBER, barrel(S), TIMBER, TIMBER).put('G', null, null, null, face(Blocks.WALL_TORCH, S)).put('t', TABLE, LIGHT)
         .put('b', BOOKS).put('p', of(Blocks.WHITE_CARPET));

   private static final Plan WAR = new Plan(
         "TTTTTTTTTTT.mMMm...",
         "TTTTTTTTTT.........",
         "TTTTTTTTT..........",
         "TTTTTTT............",
         "..................m",
         "..................M",
         "......^.^.^........",
         "..................m",
         "m...............c..",
         "M..<.HhhhhH.>......",
         "M....hhhhhh........",
         "m..<.hhhhhh.>.....m",
         ".....hhhhhh.......M",
         "...<.hhhhhh.>.....M",
         ".....hhhhhh.......m",
         "m....HhhhhH........",
         "M..................",
         "M.....v.v.v........",
         "m..................",
         "..................s",
         "..................s",
         "...................",
         "q..................",
         "q..................",
         "qq..mMMmxmMMm......")
         .put('m', OAK, OAK, OAK, OAK).put('M', of(Blocks.CARTOGRAPHY_TABLE), of(Blocks.LIGHT_BLUE_TERRACOTTA), of(Blocks.GREEN_TERRACOTTA), of(Blocks.LIGHT_BLUE_TERRACOTTA), OAK)
         .put('h', OAK, null).put('H', TIMBER, TIMBER, LIGHT).put('c', of(Blocks.DECORATED_POT)).put('s', of(Blocks.LIGHTNING_ROD), of(Blocks.LIGHTNING_ROD), of(Blocks.LIGHTNING_ROD)).put('q', CRATE, LAMP).put('x', chest(N));

   private static final Plan RELICS = new Plan(
         "TTTTTTTTTTT........",
         "TTTTTTTTTT...x.....",
         "TTTTTTTTT....K.....",
         "TTTTTTT............",
         "...................",
         "...................",
         "...............1...",
         "...................",
         "...................",
         ".2..............2..",
         "......sssssss......",
         "......sPPPPPs......",
         "......sPdddPs......",
         "......sPdWdPs......",
         "......sPdddPs......",
         "......sPPPPPs......",
         "......sssssss......",
         ".3..............4..",
         "...................",
         "...................",
         "...g..........e....",
         "..gBg..........5...",
         "...gg..............",
         "...................",
         "...................")
         .put('s', slab(Blocks.POLISHED_TUFF_SLAB)).put('P', of(Blocks.POLISHED_TUFF)).put('d', of(Blocks.POLISHED_TUFF)).put('W').put('x', chest(E))
         .put('K', CAP, SLATE, of(Blocks.STONE_BRICK_WALL), of(Blocks.POLISHED_ANDESITE), of(Blocks.STONE_BRICK_WALL))
         .put('1', SLATE, of(Blocks.CHISELED_TUFF), of(Blocks.DECORATED_POT)).put('2', SLATE, CAP, skull(12)).put('3', SLATE, CAP, of(Blocks.POTTED_WITHER_ROSE))
         .put('4', SLATE, CAP, of(Blocks.AMETHYST_CLUSTER)).put('5', SLATE, CAP, of(Blocks.BREWING_STAND)).put('B', SLATE, CAP).put('e', SLATE, CAP, CASE).put('g', of(Blocks.LIGHT_GRAY_CARPET));

   private static final Plan COUNCIL = new Plan(
         "TTTTTTTTTTT.BBBxBBB",
         "TTTTTTTTTT.....R..B",
         "TTTTTTTTT.........B",
         "TTTTTTT............",
         "...................",
         "...................",
         "...................",
         "B.....rrrrrrr.....B",
         "B....rrr.^.rrr....B",
         "B...rr.^ttt^.rr...B",
         "....r.<ttttt>.r....",
         "....r.ttt.ttt.r....",
         "....r<tt.G.tt>r....",
         "....r.ttt.ttt.r....",
         "....r.<ttttt>.r....",
         "B...rr.vtttv.rr...B",
         "B....rrr.v.rrr....B",
         "B.....rrrrrrr.....B",
         "...................",
         "...................",
         "...................",
         "K.................K",
         "..........o........",
         "...................",
         "BBBB..f###f..BBBB.B")
         .put('B', BOOKS, BOOKS, BOOKS).put('r', of(Blocks.BLUE_CARPET)).put('t', TABLE).put('G', CAP, candle(Blocks.CANDLE, 4))
         .put('x', chest(S), VOID, BOOKS).put('R', BOOKS, BOOKS, BOOKS).put('K', CAP, SLATE, LAMP).put('o')
         .put('#', of(Blocks.CAMPFIRE)).put('f', pile(3, of(Blocks.DEEPSLATE_BRICKS)));

   private static BlockState northWest(Citadel.Block b, int x, int z, int k, int hh, int tall) {
      int col = x + 48, row = z + 38;
      Edge edge = edge(b, x, z);
      boolean way = way(x, z, k, hh, -42.4, -33.4), wall = edge.d() == 0;
      int dn = row, ds = 24 - row, dw = col, de = 18 - col;
      switch (k) {
         case 0 -> {
            // the hall of petitions: a bench of judges on a dais, a bar, a floor for those who waited
            if (hh == 9 && (row % 6 == 0 || col % 6 == 0) || hh == 8 && row % 6 == 0 && (col == 1 || col == 17)) {
               return hh == 8 ? corbel(Blocks.DARK_OAK_STAIRS, col == 1 ? W : E) : row % 6 == 0 ? OAK_X : OAK_Z;
            }
            if (hh == 8 && row % 6 == 0 && (col == 6 || col == 12)) {
               return HUNG;
            }
            if (col == 0 && row >= 9 && row <= 15) {
               // the canopy over the high seat
               if (hh == 7) {
                  return OAK;
               }
               if (row == 10 || row == 14) {
                  return hh >= 5 ? face(Blocks.BLUE_WALL_BANNER, E) : PETITIONS.at(col, row, hh);
               }
               return row == 9 || row == 15 ? (hh == 1 ? SLATE : TIMBER) : hh <= 4 ? PETITIONS.at(col, row, hh) : hh == 5 && row == 12 ? CAP : OAK;
            }
            if (col == 1 && row >= 9 && row <= 15 && hh == 7) {
               return corbel(Blocks.DARK_OAK_STAIRS, W);
            }
            BlockState set = way ? null : PETITIONS.at(col, row, hh);
            return set != null || !wall ? set : arcade(way(x, z, k, 1, -42.4, -33.4) ? 3 : edge.m(), hh, tall, edge.run(), STONE, CAP, Blocks.STONE_BRICK_STAIRS, STONE);
         }
         case 1 -> {
            // the personnel records: stacks of drawers under a low boarded vault, one row fallen
            double high = 7.2 + 2.2 * pointed(Math.abs(col - 9) / 10.0);
            boolean rib = Math.floorMod(row, 4) == 3;
            if (hh > (rib ? high - 1 : high)) {
               return rib ? OAK_X : SPRUCE;
            }
            if (hh == 6 && col == 1 && (row == 6 || row == 14 || row == 22) || hh == 7 && col == 11 && (row == 5 || row == 13 || row == 21)) {
               return HUNG;
            }
            return way ? null : PERSONNEL.at(col, row, hh);
         }
         case 2 -> {
            // the war room: the valley in relief on a great table, beams running to one post over it
            if (hh == 9 && (Math.abs(col - 8.5) < 1 || Math.abs(row - 12) < 1 || Math.abs(Math.abs(col - 8.5) - Math.abs(row - 12)) < 0.6)) {
               return Math.abs(col - 8.5) < 1 ? OAK_Z : OAK_X;
            }
            if (row == 12 && (col == 5 || col == 11) && hh >= 6 && hh <= 8) {
               return hh == 6 ? HUNG : CHAIN;
            }
            if (row >= 9 && row <= 15 && col >= 5 && col <= 10 && hh == 2) {
               return relief(col, row);
            }
            if (row >= 11 && row <= 12 && col >= 7 && col <= 8 && hh == 3) {
               return row == 11 && col == 8 ? of(Blocks.POLISHED_BLACKSTONE_BRICK_WALL) : row == 12 ? of(Blocks.STONE_BUTTON).setValue(net.minecraft.world.level.block.ButtonBlock.FACE, net.minecraft.world.level.block.state.properties.AttachFace.FLOOR) : null;
            }
            BlockState set = way ? null : WAR.at(col, row, hh);
            if (set == null && hh == 1 && row >= 7 && row <= 17 && col >= 3 && col <= 12) {
               return row == 7 || row == 17 || col == 3 || col == 12 ? of(Blocks.BLACK_CARPET) : of(Blocks.GRAY_CARPET);
            }
            if (set != null || !wall) {
               return set;
            }
            if (hh == 7 && edge.m() == 5 && !edge.corner()) {
               return face(row % 2 == 0 ? Blocks.BLACK_WALL_BANNER : Blocks.PURPLE_WALL_BANNER, edge.in());
            }
            return way || edge.m() > 1 ? null : hh <= 3 || hh >= 8 ? STONE : hh == 4 ? CAP : of(Blocks.STONE_BRICK_WALL);
         }
         case 3 -> {
            // the cabinet of relics: a light stone vault over a stepped plinth whose relic is gone
            BlockState vault = groin((col < 9 ? col - 4 : col - 14), (row < 12 ? row - 6 : row - 18), 5.2, 6.2, hh, 6, 9, of(Blocks.TUFF_BRICKS), of(Blocks.POLISHED_TUFF));
            if (vault != null) {
               return vault;
            }
            if (col == 9 && row == 13) {
               // a claw of broken chains over an empty cushion
               return hh == 1 ? of(Blocks.CHISELED_TUFF) : hh == 2 ? of(Blocks.PURPLE_WOOL) : hh >= 6 ? CHAIN : null;
            }
            if (row == 13 && (col == 5 || col == 13) && hh == 6 || hh == 5 && col == 1 && row == 13) {
               return row == 13 && hh == 6 ? HUNG : null;
            }
            BlockState set = way ? null : RELICS.at(col, row, hh);
            if (set != null || !wall || way) {
               return set;
            }
            return edge.m() <= 1 ? (hh == 1 || hh == 6 ? of(Blocks.CHISELED_TUFF) : of(Blocks.POLISHED_TUFF)) : (edge.m() == 2 || edge.m() == 5) && hh == 1 ? of(Blocks.POLISHED_TUFF) : null;
         }
         default -> {
            // the sealed council: a round table in the roof, a circle no light was meant to leave
            BlockState roof = slope(Math.min(dw, de), hh, 5, Blocks.DARK_OAK_STAIRS, OAK, dw < de ? W : E);
            if (roof != null) {
               return edge.m() == 0 && edge.d() == dw || row % 6 == 4 ? (hh == 5 + Math.min(dw, de) ? OAK_X : roof) : roof;
            }
            if (row % 6 == 4 && hh == 8) {
               return OAK_X;
            }
            if (row >= 23 && col >= 6 && col <= 10 && (hh == 4 || hh > 4 && row == 24 && col >= 7 && col <= 9)) {
               return hh == 4 ? CAP : of(Blocks.DEEPSLATE_BRICKS);
            }
            BlockState crown = ring(col - 9, row - 12, hh, 8, 6, 2.6, of(Blocks.GOLD_BLOCK));
            if (crown != null) {
               return crown.is(Blocks.GOLD_BLOCK) ? of(Blocks.WAXED_CUT_COPPER) : crown;
            }
            BlockState set = way ? null : COUNCIL.at(col, row, hh);
            return set != null || way ? set : wall && hh <= 4 && edge.m() <= 1 ? TIMBER : null;
         }
      }
   }

   /** The model of the valley on the war room's table: a ring of peaks, green ground, the castle's rock in the middle, four roads. */
   private static BlockState relief(int col, int row) {
      if (col == 10 && (row == 9 || row == 15)) {
         return of(Blocks.ANDESITE); // the two peaks that carry candles
      }
      double dx = col - 7.5, dz = row - 12, r = Math.max(Math.abs(dx), Math.abs(dz) * 0.85);
      if (r >= 2.4) {
         return Math.abs(dx) < 1 || Math.abs(dz) < 0.6 ? slab(Blocks.POLISHED_ANDESITE_SLAB) : (col + row & 1) == 0 ? of(Blocks.STONE_BRICK_WALL) : of(Blocks.ANDESITE_SLAB);
      }
      return r < 1 ? of(Blocks.COBBLED_DEEPSLATE_SLAB) : Math.abs(dx) < 1 || Math.abs(dz) < 0.6 ? of(Blocks.BROWN_CARPET) : of(Blocks.MOSS_CARPET);
   }

   // ---- north-east: the medical administration ----

   private static final Plan REGISTRY = new Plan(
         ".PPPPP..TTTTTTTTTTT",
         "........TTTTTTTTTTT",
         ".v.v.v...TTTTTTTTT.",
         "COCOCOC...TTTTTT...",
         "...................",
         "...................",
         "...................",
         "<................P.",
         "<................PP",
         "...................",
         "<..................",
         "<...........CCOCC..",
         "............O...O..",
         "............C.v.C..",
         "<...........C...C..",
         "<...........COCOC..",
         "...................",
         "...................",
         "................w..",
         "...............www.",
         "................w..",
         "...................",
         "......PPP..PP.....P")
         .chairs(Blocks.SPRUCE_STAIRS)
         .put('P', barrel(S), BOOKS, BOOKS, SPRUCE).put('C', SPRUCE).put('O', SPRUCE, LIGHT).put('w', of(Blocks.POTTED_FERN));

   private static final Plan OFFICES = new Plan(
         "BtLt.|..TTTTTTTTTTT",
         "B.v..|..TTTTTTTTTTT",
         "B....|...TTTTTTTTT.",
         "...........TTTTT...",
         "c....|.............",
         "|||.||.............",
         "...................",
         "............|||.|||",
         "............|.....B",
         "|||.||......|....tB",
         "m....|......|...<tL",
         "m.gg.............tB",
         "a.gg.|......|.....B",
         "att^.|......|c...xx",
         "||||||......||||||.",
         "............|......",
         "k....|......|bB..Bb",
         "k.........r........",
         "k.hH.|......|.tv...",
         "k....|......|.t...s",
         "ktt..|......|.....s",
         ".v...|......|....ss",
         "BBBBB|......|BB.BBB")
         .put('B', BOOKS, BOOKS, BOOKS).put('t', TABLE).put('L', TABLE, LIGHT).put('|', SPRUCE, SPRUCE, of(Blocks.SPRUCE_FENCE), SPRUCE).put('c', CRATE, of(Blocks.POTTED_AZALEA)).put('m', of(Blocks.STONE), of(Blocks.COPPER_ORE), of(Blocks.STONE))
         .put('g', of(Blocks.GREEN_CARPET)).put('a', CRATE, of(Blocks.BREWING_STAND)).put('x', of(Blocks.CAULDRON)).put('b', CRATE).put('k', BOOKS, BOOKS).put('h', bed(Blocks.CYAN_BED, W, true)).put('H', bed(Blocks.CYAN_BED, W, false))
         .put('s', of(Blocks.DECORATED_POT)).put('r');

   private static final Plan RESTRICTED = new Plan(
         "BBBBB...TTTTTTTTTTT",
         "B...B...TTTTTTTTTTT",
         "B.L.#....TTTTTTTTT.",
         "B...#......TTTTT...",
         "##.##..............",
         "...................",
         "...................",
         ".............##.##.",
         "............#....BB",
         "##.##.......#.....B",
         "B...#.......#..l..B",
         "B...#.......#.....B",
         "B.l.#.......#....BB",
         "B...#.......#######",
         "#####..............",
         "...........p.......",
         "..........pp.......",
         "#.....#.....##.##..",
         "B....p#p....#...#BB",
         "Bbp.pp......#.L.#BB",
         "Bbb.l.#.....#...#BB",
         "BBx...#.....#...#..",
         "BBBBBB#..q..#BBB#q.")
         .put('B', BOOKS, BOOKS, BOOKS, BOOKS, OAK).put('b', BOOKS).put('#', pile(6, BARS)).put('L', face(Blocks.LECTERN, S)).put('l', TABLE, stub(Blocks.CANDLE, 2)).put('p', of(Blocks.WHITE_CARPET)).put('q', CRATE, LAMP).put('x', chest(E));

   private static BlockState northEast(Citadel.Block b, int x, int z, int k, int hh, int tall) {
      int col = x - 30, row = z + 36;
      Edge edge = edge(b, x, z);
      boolean way = way(x, z, k, hh, 41.2, -29.4), wall = edge.d() == 0;
      switch (k) {
         case 0 -> {
            // the medical registry: a white room of counters and pigeon-holes under spruce joists
            BlockState beam = beams(row, col, hh, tall, 5, 3, SPRUCE_X, SPRUCE_Z);
            if (beam != null) {
               return beam;
            }
            if (hh == 8 && row % 5 == 0 && row > 0 && (col == 4 || col == 10 || col == 16)) {
               return HUNG;
            }
            BlockState set = way ? null : REGISTRY.at(col, row, hh);
            return set != null || !wall || way ? set : panel(edge.m(), hh, tall, SPRUCE, of(Blocks.POLISHED_DIORITE), LIGHTWOOD, PLASTER);
         }
         case 1 -> {
            // four senior researchers' offices off one passage, each its owner's
            if (hh == 9 && col >= 5 && col <= 12 && row % 3 == 0) {
               return SPRUCE_X;
            }
            if (hh == 8 && (col == 9 && (row == 6 || row == 12 || row == 18)) || hh == 7 && (col == 2 && (row == 2 || row == 18) || col == 15 && (row == 10 || row == 19))) {
               return hh == 8 ? HUNG : HUNG;
            }
            if (hh == 8 && (col == 2 && (row == 2 || row == 18) || col == 15 && (row == 10 || row == 19)) || hh == 9 && col == 9 && row % 3 != 0) {
               return CHAIN;
            }
            BlockState set = way ? null : OFFICES.at(col, row, hh);
            if (set == null && hh == 4 && (OFFICES.letter(col - 1, row) == '|' && OFFICES.letter(col + 1, row) == '|' || OFFICES.letter(col, row - 1) == '|' && OFFICES.letter(col, row + 1) == '|')) {
               return SPRUCE; // the lintel over an office door
            }
            return set != null || !wall || way ? set : edge.m() <= 1 && !edge.corner() ? LIGHTWOOD : null;
         }
         case 2 -> {
            // the restricted records: four cages of chained books under a dark brick vault, one forced
            double u = Math.abs(col - 9);
            BlockState vault = u <= 3 ? (hh >= (row % 6 == 2 ? 8 : 9) ? (row % 6 == 2 ? CAP : of(Blocks.DEEPSLATE_TILES)) : null) : hh >= 8 - (row % 6 == 2 ? 1 : 0) ? of(Blocks.DEEPSLATE_BRICKS) : null;
            if (vault != null) {
               return vault;
            }
            if (col == 9 && (row == 7 || row == 13 || row == 19) && hh >= 6) {
               return hh == 6 ? of(Blocks.SOUL_LANTERN).setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true) : CHAIN;
            }
            BlockState set = way ? null : RESTRICTED.at(col, row, hh);
            if (row == 18 && col == 6 && hh > 3) {
               return BARS; // the forced gate
            }
            return set;
         }
         default -> {
            return inquest(col, row, hh, way, wall, edge);
         }
      }
   }

   /** The inquest: three rings of benches in the roof round a covered table, and one empty chair that faces them. */
   private static BlockState inquest(int col, int row, int hh, boolean way, boolean wall, Edge edge) {
      int in = Math.min(col, 18 - col);
      BlockState roof = slope(in, hh, 6, Blocks.SPRUCE_STAIRS, SPRUCE, col < 9 ? W : E);
      if (roof != null) {
         return row % 5 == 2 && hh == 6 + in ? SPRUCE_X : roof;
      }
      if (row % 5 == 2 && hh == 9) {
         return SPRUCE_X;
      }
      double r = Math.hypot(col - 9, row - 12);
      int dx = col - 9, dz = row - 12;
      if (dx == 0 && dz == 0 || dx == 0 && dz == 1) {
         return hh == 1 ? of(Blocks.POLISHED_DIORITE) : hh == 2 ? of(Blocks.WHITE_CARPET) : hh >= 6 ? (hh == 6 ? HUNG : CHAIN) : null;
      }
      if (way) {
         return null;
      }
      if (dz >= 2 && r > 5.2 && r <= 9.4 && Math.abs(dx) > 1) {
         // the tiers rise to the south, an aisle up the middle
         int tier = r > 8 ? 3 : r > 6.6 ? 2 : 1;
         Direction back = Math.abs(dx) > dz ? (dx > 0 ? E : W) : S;
         return hh < tier ? OAK : hh == tier ? stair(Blocks.DARK_OAK_STAIRS, back) : null;
      }
      if (dx == 0 && dz == -4) {
         return hh == 1 ? stair(Blocks.SPRUCE_STAIRS, N) : null; // whoever was asked the questions
      }
      if (r > 3.4 && r < 4.4 && dz > 0) {
         return hh == 1 ? of(Blocks.DARK_OAK_FENCE) : null;
      }
      if (dz == -7 && Math.abs(dx) >= 6 && Math.abs(dx) <= 8 && dx < 0) {
         return hh == 1 ? SPRUCE : hh == 2 && dx == -7 ? LIGHT : null;
      }
      if (dx == 0 && row == 22) {
         return hh == 1 ? chest(N) : null; // what was taken in evidence, at the head of the aisle
      }
      if (row == 0 && col <= 5) {
         return hh <= 3 ? (col % 3 == 0 ? barrel(S) : BOOKS) : null;
      }
      return wall && edge.m() <= 1 && hh <= 5 ? LIGHTWOOD : null;
   }

   // ---- the bays ----

   /** The four bay windows at the wings' far ends, each two deep and eleven long. */
   private static BlockState bay(Citadel.Block b, int x, int z, int k, int hh, int tall) {
      boolean west = x < 0, back = Math.abs(x) == 78; // against the window
      int v = z - (b.z1() + 7), av = Math.abs(v);
      Direction out = west ? W : E, in = west ? E : W;
      if (hh == 9 || hh == 8 && av == 5) {
         return hh == 8 ? corbel(west ? Blocks.STONE_BRICK_STAIRS : Blocks.DEEPSLATE_BRICK_STAIRS, v < 0 ? N : S) : av % 2 == 1 ? log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X) : null;
      }
      if (hh == 8 && av == 3 && back) {
         return HUNG;
      }
      if (west && k == 0) {
         // where the ward's nurses washed and set out their pots
         return back ? (hh == 1 ? (av == 1 || av == 4 ? of(Blocks.WATER_CAULDRON).setValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL, 3) : of(Blocks.POLISHED_DIORITE))
               : hh == 2 ? (av == 0 ? of(Blocks.POTTED_LILY_OF_THE_VALLEY) : av == 3 ? of(Blocks.POTTED_FERN) : av == 5 ? LIGHT : null) : null) : null;
      }
      if (west) {
         // the convalescents' window seat, still made up
         return back ? (hh == 1 ? (av == 5 ? BOOKS : slab(Blocks.SPRUCE_SLAB)) : hh == 2 ? (av == 5 ? LAMP : null) : null)
               : hh == 1 && av == 4 ? of(Blocks.LIGHT_BLUE_CARPET) : hh == 1 && v == 0 ? TABLE : hh == 2 && v == 0 ? of(Blocks.POTTED_BLUE_ORCHID) : null;
      }
      if (k == 0) {
         // the weighing bay: a hoist, a scale and what never went into store
         if (back && v == 0) {
            return hh >= 4 && hh <= 8 ? CHAIN : hh == 3 ? of(Blocks.GRINDSTONE).setValue(net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock.FACE, net.minecraft.world.level.block.state.properties.AttachFace.CEILING) : hh == 1 ? leaf(Blocks.IRON_TRAPDOOR, false) : null;
         }
         return back ? (hh == 1 && av >= 3 ? CRATE : hh == 2 && (v == 5 || v == -4) ? CRATE : hh == 1 && av == 2 ? of(Blocks.HAY_BLOCK) : null) : hh == 1 && v == -5 ? CRATE : null;
      }
      // the specimen sill: things kept under glass, turned to the light
      if (back) {
         return hh == 1 ? of(Blocks.POLISHED_DEEPSLATE) : hh == 2 ? (av == 1 || av == 5 ? of(Blocks.TINTED_GLASS) : av == 3 ? skull(west ? 4 : 12) : av == 0 ? of(Blocks.AMETHYST_CLUSTER) : null) : null;
      }
      return hh == 1 && av == 2 ? stair(Blocks.DARK_OAK_STAIRS, in) : null;
   }

   /** The floor of storey k, or null for the plain one: tiles in the cabinet of relics, the bath house and the reliquary. */
   static BlockState floor(Citadel.Block b, int x, int z, int ax, int k) {
      boolean odd = (x + z & 1) == 0;
      if (b.id() == Citadel.NW && k == 3 || b.id() == Citadel.TRANS_W && k == 4) {
         return odd ? Citadel.POLISHED : Citadel.TILE;
      }
      return b.id() == Citadel.TRANS_E && k == 2 ? odd ? of(Blocks.POLISHED_TUFF) : of(Blocks.TUFF_BRICKS) : null;
   }
}
