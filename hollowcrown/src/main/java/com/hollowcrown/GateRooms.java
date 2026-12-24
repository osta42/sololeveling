package com.hollowcrown;

import static com.hollowcrown.GroundsKit.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Inside the gatehouse and the south range, the castle's military front. Gatehouse: the vaulted gate passage, the
 * guard hall over it (a landmark room) with the portcullis windlass, the captain's loft under the roof. South range:
 * the arms store, the entry bay and the toll office below; the barracks, the watch walk and the quartermaster's
 * workshop above.
 */
final class GateRooms {
   private static final BlockState BRICK = Citadel.BRICK, BLACK = Citadel.BLACK, CAP = Citadel.CARVED, STONE = Citadel.INNER, TUFF = of(Blocks.TUFF_BRICKS);
   private static final BlockState SPRUCE = Citadel.PLANKS, OAK = Citadel.DARK_PLANKS, POST = of(Blocks.STRIPPED_SPRUCE_LOG), BARS = of(Blocks.IRON_BARS), FENCE = of(Blocks.SPRUCE_FENCE);
   private static final BlockState SPEAR = of(Blocks.LIGHTNING_ROD), LAMP = Citadel.LANTERN, HUNG = Citadel.HANGING, CHAIN = Citadel.CHAIN, TABLE = slabTop(Blocks.SPRUCE_SLAB);
   private static final BlockState BEAM_X = log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X), BEAM_Z = log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z), GREY = of(Blocks.GRAY_CARPET);
   private static final BlockState LIGHT = candle(Blocks.CANDLE, 3), BOOKS = of(Blocks.BOOKSHELF), CRATE = barrel(Direction.UP);
   private static final BlockState SHELF_S = flap(Blocks.SPRUCE_TRAPDOOR, S);

   private static BlockState banner(Block block, Direction facing) {
      return face(block, facing);
   }

   private GateRooms() {
   }

   static BlockState hall(Citadel.Block b, int x, int z, int k, int level, int hh, int tall) {
      Raw room = (px, pz, h) -> !b.inside(px, pz) || h > tall ? SOLID : b.id() == Citadel.GATE
            ? (k == 0 ? passage(px, pz, h) : k == 1 ? guardHall(px, pz, h) : loft(px, pz, h)) : range(b, px, pz, k, h, tall);
      return join(room, x, z, hh);
   }

   // ---- the gatehouse ----

   /** The gate passage: a rib-vaulted road with murder holes in its crown, a guard's bay behind the piers on each side. */
   private static BlockState passage(int x, int z, int hh) {
      int ax = Math.abs(x), dz = z - 106;
      boolean pier = dz % 5 == 0; // z 106, 111, 116, 121
      boolean stairDoor = z >= 115 && z <= 118;
      if (ax <= 5) {
         int soffit = ax <= 1 ? 8 : ax <= 3 ? 7 : ax == 4 ? 6 : 5;
         if (x == 0 && (z == 109 || z == 113 || z == 119)) {
            // a murder hole: a grate let into the crown, with the dark of the guard hall's floor above it
            return hh == 9 ? BARS : null;
         }
         if (ax == 5 && pier && !stairDoor) {
            return hh == 1 || hh == 5 ? CAP : hh < 5 ? BLACK : BRICK;
         }
         if (ax == 4 && pier && z != 116) {
            if (hh == 4) {
               return corbel(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, x > 0 ? E : W);
            }
         }
         if (pier && hh == soffit && ax <= 4) {
            return ax == 0 ? CAP : corbel(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, x > 0 ? E : W);
         }
         if (ax == 4 && z == 122) {
            // the portcullis's counterweights on their chains
            return hh >= 3 && hh <= 4 ? of(Blocks.CHISELED_POLISHED_BLACKSTONE) : hh == 5 ? CHAIN : hh > 5 ? BRICK : null;
         }
         if (ax == 4 && hh == 5 && (z == 108 || z == 114)) {
            return HUNG;
         }
         return hh > soffit ? (hh == soffit + 1 && (dz % 5 == 2 || dz % 5 == 3) ? TUFF : STONE) : null;
      }
      if (hh >= 6) {
         return hh == 6 && z % 2 == 0 ? corbel(Blocks.STONE_BRICK_STAIRS, x > 0 ? E : W) : BRICK;
      }
      if (z <= 108) {
         return null; // the way through to the south range
      }
      if (x < 0) {
         // west: the porter's bay, a bench, a brazier and the bell chain
         return z == 109 && ax >= 7 && hh <= 3 ? (hh == 1 ? CRATE : hh == 2 && ax == 8 ? LAMP : null)
               : ax == 8 && z >= 110 && z <= 113 && hh == 1 ? stair(Blocks.SPRUCE_STAIRS, W)
               : ax == 7 && z == 114 ? (hh == 1 ? of(Blocks.CAULDRON) : null) : ax == 8 && z == 114 ? (hh <= 2 ? SPEAR : null)
               : ax == 8 && z == 111 && hh == 4 ? banner(Blocks.BLACK_WALL_BANNER, E) : null;
      }
      // east: a cell for whoever was turned back at the gate
      if (ax == 6 && z >= 110 && z <= 114) {
         return z == 112 && hh <= 2 ? null : BARS;
      }
      if ((z == 110 || z == 114) && ax >= 7) {
         return BRICK;
      }
      return ax == 8 && z == 111 && hh == 1 ? of(Blocks.HAY_BLOCK) : ax == 8 && z == 113 && hh == 1 ? skull(5) : ax == 7 && z == 111 && hh == 1 ? of(Blocks.BROWN_CARPET)
            : ax == 8 && z == 112 && hh == 5 ? CHAIN : ax == 8 && z == 112 && hh == 4 ? CHAIN : null;
   }

   private static final Plan GUARD_HALL = new Plan(
         "CWBsWKKfffKKWsBWC",
         ".................",
         ".................",
         "<T>...........<Rc",
         "<T>............WR",
         "<L>............rR",
         "<T>............WR",
         "<T>...........<Rb",
         "C...............C",
         "T...............T",
         "TT.............TT",
         "TTT...........TTT",
         "TTT...........TTT",
         "TTT...........TTT",
         "TTT...........TTT",
         "TTTPaodddddoaPTTT",
         "TTTPA.......APTTT")
         .chairs(Blocks.SPRUCE_STAIRS)
         .put('K', pile(9, of(Blocks.DEEPSLATE_BRICKS))).put('f', of(Blocks.CAMPFIRE)).put('C', pile(9, BLACK)).put('P', pile(9, BLACK))
         .put('W', OAK, OAK, null).put('B', SPEAR, SPEAR).put('s', CRATE, CRATE)
         .put('T', TABLE).put('L', TABLE, LIGHT).put('R', SPEAR, SPEAR).put('r', of(Blocks.TARGET), of(Blocks.TARGET))
         .put('c', chest(W)).put('b', of(Blocks.FLETCHING_TABLE), LAMP)
         .put('P', pile(8, POST)).put('a', POST, POST, POST).put('o', POST, log(Blocks.DARK_OAK_LOG, Direction.Axis.X), POST).put('A')
         .put('d', null, log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));

   /** The guard hall: a hammer-beam hall round a great hearth, with the windlass of the portcullis under its south window. */
   private static BlockState guardHall(int x, int z, int hh) {
      int ax = Math.abs(x), row = z - 106, col = x + 8;
      // the hearth's hood, narrowing as it climbs
      if (row <= 2 && ax <= 4) {
         int wide = hh <= 3 ? 4 : hh == 4 ? 4 : hh == 5 ? 3 : hh <= 7 ? 2 : 1, deep = hh == 4 ? 2 : hh == 5 ? 1 : hh <= 3 ? 1 : 0;
         if (hh >= 4 && row <= deep && ax <= wide) {
            return hh == 4 ? (row == 2 ? corbel(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, N) : CAP) : hh == 5 && row == 1 ? stair(Blocks.DEEPSLATE_BRICK_STAIRS, N) : of(Blocks.DEEPSLATE_BRICKS);
         }
         if (row <= 1 && ax >= 3 && hh <= 3) {
            return of(Blocks.DEEPSLATE_BRICKS);
         }
         if (row == 0 && ax <= 2) {
            return hh == 1 && ax <= 1 ? of(Blocks.CAMPFIRE) : null;
         }
      }
      // hammer beams: a tie at every fourth row, carried on brackets and posts at the walls
      if (z == 109 || z == 113 || z == 117) {
         int wall = z == 117 ? 5 : 8;
         if (hh == 9 || hh == 8 && ax >= wall - 2 || hh == 7 && ax >= wall - 1) {
            return hh == 8 && ax == wall - 2 || hh == 7 && ax == wall - 1 ? corbel(Blocks.SPRUCE_STAIRS, x > 0 ? E : W) : BEAM_X;
         }
         if (hh == 6 && ax == wall && z != 117) {
            return corbel(Blocks.SPRUCE_STAIRS, x > 0 ? E : W);
         }
         if (hh == 8 && ax == wall - 3 && z != 117) {
            return HUNG;
         }
      } else if (hh == 9 && ax % 4 == 0) {
         return BEAM_Z;
      }
      BlockState wheel = ring(x, z - 113, hh, 9, 7, 2.4, POST);
      if (wheel != null) {
         return wheel;
      }
      // the windlass: chains from the drum to the pulleys, and down through the floor to the gate
      if (row == 15 && ax == 3 && hh >= 3 && hh <= 8 || row == 16 && ax == 3 && hh <= 8) {
         return hh == 8 ? of(Blocks.GRINDSTONE).setValue(net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock.FACE, net.minecraft.world.level.block.state.properties.AttachFace.CEILING) : CHAIN;
      }
      // shields and colours over the racks
      if (row == 0 && ax == 7 && hh == 4) {
         return banner(Blocks.PURPLE_WALL_BANNER, S);
      }
      if (ax == 8 && (z == 110 || z == 112) && hh == 5) {
         return banner(z == 110 ? Blocks.BLACK_WALL_BANNER : Blocks.GRAY_WALL_BANNER, x > 0 ? W : E);
      }
      if (hh == 1 && ax <= 1 && (z == 113 || z == 119)) {
         return ax == 0 ? leaf(Blocks.IRON_TRAPDOOR, false) : null; // the murder holes' lids
      }
      if (hh == 1 && z >= 108 && z <= 109 && ax <= 2) {
         return of(Blocks.BROWN_CARPET);
      }
      return GUARD_HALL.at(col, row, hh);
   }

   private static final Plan LOFT = new Plan(
         "Bb.whhw..mMMm.bBB",
         "b..wffw........tB",
         "..............<LB",
         "..............<tB",
         "g................",
         "g....rrrrrrr.....",
         "cc...rrrrrrr....s",
         "Pp.p.......p.p.pP",
         "PpppP.....PppppPP",
         "T.x.............T",
         "TT.............TT",
         "TTT...........TTT",
         "TTT...........TTT",
         "TTT...........TTT",
         "TTT...........TTT",
         "TTTa..t.v.t..aTTT",
         "TTTak.......kaTTT")
         .put('B', BOOKS, BOOKS, BOOKS, OAK).put('b', CRATE, LAMP).put('w', of(Blocks.DARK_OAK_FENCE), of(Blocks.DARK_OAK_FENCE), of(Blocks.DARK_OAK_FENCE))
         .put('h', bed(Blocks.RED_BED, N, true)).put('f', bed(Blocks.RED_BED, N, false)).put('m', OAK, OAK, of(Blocks.SKELETON_SKULL)).put('M', of(Blocks.POLISHED_BLACKSTONE), null)
         .put('t', TABLE).put('L', TABLE, face(Blocks.LECTERN, W)).put('g', of(Blocks.ANVIL)).put('c', CRATE).put('s', SPEAR, SPEAR).put('r', of(Blocks.RED_CARPET))
         .put('P', pile(5, POST)).put('p', OAK, OAK, leaf(Blocks.DARK_OAK_TRAPDOOR, false)).put('a', SPEAR, SPEAR).put('k', of(Blocks.TARGET)).put('x', chest(S));

   /** The captain's loft: a private room under sloping boards, screened off from the lookout by the south window. */
   private static BlockState loft(int x, int z, int hh) {
      int ax = Math.abs(x), row = z - 106;
      BlockState roof = slope(8 - ax, hh, 5, Blocks.DARK_OAK_STAIRS, OAK, x > 0 ? E : W);
      if (roof != null) {
         return roof;
      }
      if (row % 4 == 0 && hh == 8 && ax <= 4) {
         return BEAM_X;
      }
      if (x == 0 && hh == 7 && (row == 4 || row == 12)) {
         return HUNG;
      }
      if (row == 7) {
         return null;
      }
      if (row == 8 && hh >= 4 && hh <= 5) {
         return hh == 4 ? BEAM_X : null; // the screen's rail; open over it
      }
      if (row == 8 && (ax == 7 || ax == 6) && hh == 3) {
         return null;
      }
      return LOFT.at(x + 8, row, hh);
   }

   // ---- the south range ----

   private static final Plan BELOW = new Plan(
         "CqqR..__.R..RwR" + "..G...............G.." + "bpp...__.M..MMM",
         "F.............." + "....................." + "...............",
         "a.............." + "....................." + "...............",
         "..............." + "..vvv...........vvv.." + "...............",
         "..............." + "TTTTTTTTTTTTTTTTTTTTT" + "...............",
         "s.............." + "TTTTTTTTTTTTTTTTTTTTT" + "...OOOOOOO.....",
         "CC............." + "TTTTTTTTTTTTTTTTTTTTT" + "...o.....o#####",
         "CCb............" + "TTTTTTTTTTTTTTTTTTTTT" + "....v.v.v......",
         "CCbRc.RWWR..RW." + "TTTTTTTTTTTTTTTTTTTTT" + "...L..LLLL#yCzx")
         .chairs(Blocks.SPRUCE_STAIRS)
         .put('C', CRATE, CRATE, CRATE).put('q', of(Blocks.SMITHING_TABLE)).put('R', SPEAR, SPEAR, SPEAR).put('F', of(Blocks.BLAST_FURNACE), of(Blocks.BRICKS), of(Blocks.BRICKS), of(Blocks.BRICKS), of(Blocks.BRICK_WALL), of(Blocks.BRICK_WALL), of(Blocks.BRICK_WALL))
         .put('a', of(Blocks.ANVIL)).put('s', of(Blocks.GRINDSTONE)).put('b', CRATE)
         .put('w', of(Blocks.TARGET), of(Blocks.TARGET)).put('W', OAK, OAK, OAK, banner(Blocks.BLACK_WALL_BANNER, N))
         .put('G', CAP, of(Blocks.STONE_BRICK_WALL), of(Blocks.POLISHED_ANDESITE), of(Blocks.STONE_BRICK_WALL)).put('n')
         .put('p', stair(Blocks.SPRUCE_STAIRS, N)).put('L', BOOKS, barrel(N), BOOKS, SPRUCE).put('M', BOOKS, barrel(S), BOOKS, SPRUCE).put('O', OAK, null).put('o', OAK, LIGHT)
         .put('c', chest(N), VOID, VOID).put('#', pile(6, BARS)).put('y', CRATE, CRATE).put('z', of(Blocks.DECORATED_POT)).put('x', of(Blocks.HAY_BLOCK), of(Blocks.HAY_BLOCK));

   private static final Plan ABOVE = new Plan(
         "hk.h..h.kh..h.k" + "..tq..kt.....tk..qt.." + "FFe....l.lFF.ce",
         "f..f..f..f..f.." + "....................." + "...............",
         "..............." + "....................." + "...............",
         "..............." + "..vvv.b.......b.vvv.." + "...............",
         "..............." + "TTTTTTTTTTTTTTTTTTTTT" + "...............",
         "..............." + "TTTTTTTTTTTTTTTTTTTTT" + "...............",
         "....tt........." + "TTTTTTTTTTTTTTTTTTTTT" + "...............",
         "g..g..g..g..g.." + "TTTTTTTTTTTTTTTTTTTTT" + "...............",
         "Hk.H..H.CH..H.k" + "TTTTTTTTTTTTTTTTTTTTT" + "Dww9..DwwD..wDe")
         .chairs(Blocks.SPRUCE_STAIRS)
         .put('h', bed(Blocks.GRAY_BED, N, true), null, leaf(Blocks.SPRUCE_TRAPDOOR, true)).put('f', bed(Blocks.GRAY_BED, N, false))
         .put('H', bed(Blocks.GRAY_BED, S, true), null, leaf(Blocks.SPRUCE_TRAPDOOR, true)).put('g', bed(Blocks.GRAY_BED, S, false))
         .put('k', CRATE).put('c', chest(S)).put('C', chest(N)).put('t', TABLE).put('q', of(Blocks.FLETCHING_TABLE), LIGHT).put('b', of(Blocks.TARGET))
         .put('F', of(Blocks.LOOM)).put('l', FENCE, of(Blocks.BROWN_WOOL), FENCE).put('e', CRATE, CRATE).put('D', FENCE, of(Blocks.IRON_BARS), of(Blocks.IRON_BARS)).put('w', of(Blocks.SMITHING_TABLE)).put('9', of(Blocks.GRINDSTONE));

   private static final int CENTRE = 104;

   private static BlockState range(Citadel.Block b, int x, int z, int k, int hh, int tall) {
      int ax = Math.abs(x), row = z - 100;
      if (ax <= 10) {
         return row > 3 ? SOLID : k == 0 ? entry(x, row, hh) : watch(x, row, hh);
      }
      // the ways through: to the wings, the courtyard and the gate
      boolean way = (z == 103 || z == 104) && hh <= 4 || k == 0 && hh <= 4 && ((ax == 18 || ax == 19) && z <= 103 || ax <= 12 && z >= 107);
      Edge edge = edge(b, x, z);
      BlockState set = way ? null : (k == 0 ? BELOW : ABOVE).at(x + 25, row, hh);
      if (k == 0 && x < 0) {
         // the arms store: a low barrel vault of tuff on dark ribs
         double high = 7 + 2.4 * pointed(Math.abs(z - CENTRE) / 4.6);
         boolean rib = Math.floorMod(x + 27, 6) <= 1;
         if (hh > (rib ? high - 1 : high)) {
            return rib ? BRICK : TUFF;
         }
         if (hh == 6 && z == CENTRE + 2 && (x == -21 || x == -15) || hh == 7 && z == CENTRE - 1 && x == -18) {
            return HUNG;
         }
         if (set != null || way) {
            return set;
         }
         return edge.d() == 0 && edge.m() <= 1 && !edge.corner() && row != 3 && row != 4 ? (hh == 1 ? CAP : BRICK) : null;
      }
      if (k == 0) {
         // the toll office: boards, a coffered ceiling, a cage for goods held back
         if (hh == 9 && ((x - 11) % 4 == 0 || row % 4 == 0)) {
            return row % 4 == 0 ? log(Blocks.DARK_OAK_LOG, Direction.Axis.X) : log(Blocks.DARK_OAK_LOG, Direction.Axis.Z);
         }
         if (hh == 8 && row == 4 && (x == 15 || x == 23) || hh == 8 && row == 0 && x == 11) {
            return HUNG;
         }
         if (hh == 7 && row == 6 && x >= 21) {
            return BEAM_X;
         }
         if (row == 6 && x >= 22 && x <= 23 && hh <= 2) {
            return null; // the cage's door stands open
         }
         if (set != null || way) {
            return set;
         }
         return edge.d() == 0 ? panel(edge.m(), hh, tall, OAK, SPRUCE, POST, of(Blocks.CALCITE)) : null;
      }
      if (x < 0) {
         // the barracks: open rafters, a tie beam at every pier
         BlockState roof = slope(Math.min(row, 8 - row), hh, 7, Blocks.SPRUCE_STAIRS, SPRUCE, row < 4 ? N : S);
         if (roof != null && Math.floorMod(x + 27, 6) > 1) {
            return roof;
         }
         if (Math.floorMod(x + 27, 6) == 0 && hh == 7) {
            return BEAM_Z;
         }
         if (hh == 6 && row == 4 && (x == -21 || x == -15)) {
            return HUNG;
         }
         if (Math.floorMod(x + 27, 6) == 0 && hh >= 8 && row == 4) {
            return POST;
         }
         if (set != null || way) {
            return set;
         }
         return edge.d() == 0 && edge.m() <= 1 && row != 3 && row != 4 ? POST : null;
      }
      // the quartermaster's workshop: joists, hides and half-made colours hung to dry
      BlockState beam = beams(x + 27, row, hh, tall, 6, 2, BEAM_Z, log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
      if (beam != null) {
         return beam;
      }
      if (hh == 8 && Math.floorMod(x + 27, 6) == 0) {
         return row == 2 || row == 6 ? HUNG : null;
      }
      if (hh >= 6 && hh <= 8 && row == 4 && (x == 14 || x == 17 || x == 20)) {
         return hh == 8 ? CHAIN : of(x == 14 ? Blocks.PURPLE_WOOL : x == 17 ? Blocks.BLACK_WOOL : Blocks.GRAY_WOOL);
      }
      if (set != null || way) {
         return set;
      }
      return edge.d() == 0 && edge.m() <= 1 && row != 3 && row != 4 ? (hh <= 3 ? STONE : hh == 4 ? POST : of(Blocks.CALCITE)) : null;
   }

   /** The entry bay between the gate and the courtyard: three cross vaults, two stone sentries. */
   private static BlockState entry(int x, int row, int hh) {
      int ax = Math.abs(x);
      BlockState vault = ax <= 5 ? groin(x, row - 1.5, 5.5, 2.5, hh, 7, 9, STONE, BRICK) : groin(ax - 8, row - 1.5, 2.5, 2.5, hh, 6, 9, STONE, BRICK);
      if (vault != null) {
         return vault;
      }
      if (ax == 5 && (row == 0 || row == 3)) {
         return hh == 1 || hh == 6 ? CAP : BLACK;
      }
      if (ax == 8 && row == 1 && hh >= 6) {
         return hh == 6 ? HUNG : CHAIN;
      }
      return ax <= 4 ? null : BELOW.at(x + 25, row, hh);
   }

   /** The watch walk over it: a passage of loopholes, benches and arrow barrels under heavy arches. */
   private static BlockState watch(int x, int row, int hh) {
      int ax = Math.abs(x);
      if (ax % 5 == 0) {
         int soffit = row == 0 || row == 3 ? 5 : 7;
         if (row == 0 && ax > 0 && hh < soffit || hh >= soffit) {
            return hh == soffit ? (row == 1 || row == 2 ? CAP : corbel(Blocks.STONE_BRICK_STAIRS, row == 0 ? N : S)) : STONE;
         }
      }
      if (hh >= 8) {
         return hh == 8 ? of(x % 3 == 0 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS) : STONE;
      }
      if (hh == 7 && row == 2 && (ax == 3 || ax == 8)) {
         return HUNG;
      }
      return ABOVE.at(x + 25, row, hh);
   }

   /** The floor of storey k, or null for the plain one: worn flagstones in the guard hall. */
   static BlockState floor(Citadel.Block b, int x, int z, int ax, int k) {
      return b.id() != Citadel.GATE || k != 1 ? null : hash(x, 91, z) < 70 ? STONE : hash(x, 91, z) < 85 ? of(Blocks.CRACKED_STONE_BRICKS) : of(Blocks.ANDESITE);
   }
}
