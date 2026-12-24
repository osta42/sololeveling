package com.hollowcrown;

import static com.hollowcrown.ResearchKit.*;
// the east wing's own version where RoomKit has the same name
import static com.hollowcrown.ResearchKit.chest;
import static com.hollowcrown.ResearchKit.ladder;
import static com.hollowcrown.ResearchKit.log;
import static com.hollowcrown.ResearchKit.slab;
import static com.hollowcrown.RoomKit.*;

import com.hollowcrown.ResearchKit.Spot;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The research wing's ground floor: offices (block D), stores (E), apothecary (F). Orderly work, warm lamps, no purple
 * light. Each method is one room and answers for one block of it.
 */
final class ResearchGround {
   private ResearchGround() {
   }

   // ---- D: 25 by 9, the door in the west wall at v 4 and 5 ----

   /** Reception: the counter where every visitor signed in, the clerks' files behind it. Guarded: clear from u 3 to 14. */
   static BlockState reception(Spot s) {
      BlockState c = coffers(s, Blocks.DARK_OAK_LOG, of(Blocks.CHISELED_TUFF_BRICKS), 6, 0, 4, 0);
      if (c == null) {
         c = wheel(s, 9, 4, 7, Blocks.CANDLE);
      }
      if (c == null) {
         c = lamps(s, 6, 21, 4, 3, 1, 3, 7);
      }
      if (c != null) {
         return c;
      }
      // the counter: a panelled front, a bronze rail at the gap, the open register on it
      if (s.u == 15 && s.v <= 5 || s.v == 5 && s.u > 15 && s.u <= 20) {
         if (s.h == 1) {
            return s.at(15, 5) || s.at(20, 5) || s.at(15, 0) ? of(Blocks.STRIPPED_DARK_OAK_LOG) : DESK;
         }
         if (s.h == 2) {
            return s.at(15, 3) ? lectern(W) : s.at(15, 1) ? cand(Blocks.CANDLE, 3, true) : s.at(18, 5) ? cand(Blocks.CANDLE, 2, true) : s.at(15, 5) ? pot(3) : null;
         }
         return null;
      }
      if (s.h == 1 && (s.at(17, 3) || s.at(18, 3))) {
         return st(Blocks.DARK_OAK_STAIRS, E, false);
      }
      if (s.at(16, 1) && s.h == 1) {
         return chest(E); // the clerks' strongbox, out of sight behind the counter
      }
      // the files: a wall of drawers with books above and a rail for the ladder
      if (s.e == 0) {
         return s.h <= 2 ? barrel(W) : s.h == 3 ? DESK : s.h <= 6 ? book(s, 82) : s.h == 7 ? slab(Blocks.DARK_OAK_SLAB, false) : null;
      }
      if (s.at(23, 5) && s.h <= 6) {
         return ladder(W);
      }
      // benches for those who wait, between the windows; a fern in the corner
      if (s.v == 0) {
         return s.h == 1 ? s.in(2, 5, 0, 0) || s.in(9, 12, 0, 0) ? st(Blocks.DARK_OAK_STAIRS, N, false) : s.u == 1 ? of(Blocks.COMPOSTER) : null
               : s.h == 2 && s.u == 1 ? of(Blocks.FERN) : s.h == 5 && (s.u == 4 || s.u == 11) ? wallBanner(Blocks.BROWN_WALL_BANNER, S) : null;
      }
      // the notice board: framed oak, sheets pinned to it at odd heights
      if (s.s == 0 && s.in(4, 12, 8, 8)) {
         boolean frame = s.u == 4 || s.u == 12 || s.h == 5;
         return s.h > 5 ? null : s.h == 1 ? of(Blocks.STRIPPED_DARK_OAK_LOG) : frame ? DESK : of(Blocks.STRIPPED_OAK_WOOD);
      }
      if (s.s == 1 && s.in(5, 11, 7, 7) && s.h >= 2 && s.h <= 4 && (s.u * 5 + s.h * 3) % 7 < 3) {
         return leaf(Blocks.BIRCH_TRAPDOOR, N);
      }
      if (s.s == 0 && (s.u == 2 || s.u == 14 || s.u == 20)) {
         return s.h <= 6 ? of(Blocks.STRIPPED_DARK_OAK_LOG) : null;
      }
      if (s.s == 0 && s.in(16, 19, 8, 8)) {
         return s.h <= 5 ? book(s, 78) : s.h == 6 ? slab(Blocks.DARK_OAK_SLAB, false) : null;
      }
      return s.h == 1 && s.in(0, 13, 3, 6) ? of(s.v == 3 || s.v == 6 ? Blocks.BLACK_CARPET : Blocks.BROWN_CARPET) : null;
   }

   /** The waiting hall: a plastered vault, alcoves with benches, a fire that has been kept for no one. Quiet. */
   static BlockState waiting(Spot s) {
      BlockState hearth = hearth(s, 12, N, of(Blocks.TUFF_BRICKS), Blocks.TUFF_BRICK_STAIRS);
      if (hearth != null) {
         return hearth;
      }
      BlockState c = vault(s, of(Blocks.CALCITE), Blocks.DARK_OAK_STAIRS, DESK, Blocks.DARK_OAK_STAIRS, 6, 0);
      if (c != null) {
         return c;
      }
      c = lamps(s, 5, 4, 4, 8, 4, 16, 4, 20, 4); // low and four of them: with shaders two left the hall black
      if (c != null) {
         return c;
      }
      if (s.v == 0 && Math.abs(s.u - 12) <= 2) {
         return null;
      }
      // the alcoves: timber piers, a bench and a lantern in each
      if (s.side() == 0 && s.mu(6) == 0) {
         return s.h <= 6 ? log(Blocks.STRIPPED_DARK_OAK_LOG, AY) : null;
      }
      if (s.s == 0) {
         int m = s.mu(6);
         return s.h == 1 && m >= 2 && m <= 4 ? st(Blocks.SPRUCE_STAIRS, S, false) : s.h == 1 && m == 1 ? CRATE : s.h == 2 && m == 1 ? Citadel.LANTERN
               : s.h == 6 && (m == 1 || m == 5) ? st(Blocks.DARK_OAK_STAIRS, m == 1 ? W : E, true) : null;
      }
      if (s.v == 0 && (s.in(2, 4, 0, 0) || s.in(20, 22, 0, 0))) {
         return s.h == 1 ? st(Blocks.SPRUCE_STAIRS, N, false) : s.h == 4 && s.u % 10 == 1 ? wallBanner(Blocks.GRAY_WALL_BANNER, S) : null;
      }
      // two armchairs drawn up to the fire, a table between, one cup of cold tea
      if (s.h <= 2 && s.in(9, 15, 3, 4)) {
         if (s.v == 3 && (s.u == 9 || s.u == 15)) {
            return s.h == 1 ? st(Blocks.DARK_OAK_STAIRS, s.u == 9 ? W : E, false) : null;
         }
         if (s.at(12, 4)) {
            return s.h == 1 ? TABLE : of(Blocks.FLOWER_POT);
         }
      }
      if (s.h == 1 && s.in(9, 15, 2, 5)) {
         return of(s.u == 9 || s.u == 15 || s.v == 5 ? Blocks.BLACK_CARPET : Blocks.RED_CARPET);
      }
      // the dead tree in its box, under the east window
      if (s.in(19, 22, 3, 5)) {
         boolean rim = s.u == 19 || s.u == 22 || s.v != 4;
         return s.h == 1 ? of(rim ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.ROOTED_DIRT) : s.h == 2 && !rim ? of(s.u == 20 ? Blocks.DEAD_BUSH : Blocks.AZALEA) : null;
      }
      return s.h == 1 && s.in(0, 8, 4, 5) ? of(Blocks.GRAY_CARPET) : null;
   }

   /** The records office: stacks standing out from both walls, one of them down, the registrar's desk at the window. Quiet, a chest. */
   static BlockState records(Spot s) {
      BlockState c = beams(s, Blocks.SPRUCE_LOG, Blocks.SPRUCE_STAIRS, 3, 2);
      if (c == null) {
         c = hang(s, 5, 4, 5, Citadel.HANGING);
      }
      if (c == null) {
         c = hang(s, 11, 4, 5, Citadel.HANGING);
      }
      if (c == null) {
         c = hang(s, 21, 3, 5, Citadel.HANGING);
      }
      if (c != null) {
         return c;
      }
      boolean north = s.v <= 2, south = s.s <= 2;
      if ((north || south) && s.mu(3) == 1 && s.u >= 4 && s.u <= 16) {
         // the stack at u 13 on the south side has gone over
         if (south && s.u == 13) {
            return s.h == 1 ? s.s == 0 ? BOOKS : slab(Blocks.SPRUCE_SLAB, false) : s.h <= 3 && s.s == 0 ? BOOKS : null;
         }
         boolean end = s.side() == 2;
         return s.h <= 6 ? end && (s.h == 1 || s.h == 6) ? of(Blocks.STRIPPED_SPRUCE_LOG) : book(s, end ? 100 : 88) : s.h == 7 ? slab(Blocks.SPRUCE_SLAB, false) : null;
      }
      if (south && s.in(14, 15, 6, 8)) {
         // what fell out of it
         return s.h == 1 ? s.q < 55 ? BOOKS : s.q < 80 ? slab(Blocks.SPRUCE_SLAB, false) : null : s.h == 2 && s.u == 14 && s.q < 25 ? COBWEB : null;
      }
      if (s.at(8, 2) && s.h <= 6) {
         return ladder(E);
      }
      if (s.at(8, 0) || s.at(8, 1)) {
         return s.h == 1 ? barrel(S) : null;
      }
      // the desk
      if (s.in(19, 19, 2, 6)) {
         return s.h == 1 ? s.v == 2 || s.v == 6 ? of(Blocks.STRIPPED_SPRUCE_LOG) : TABLE : s.h == 2 ? s.v == 4 ? lectern(E) : s.v == 2 ? cand(Blocks.CANDLE, 4, true) : s.v == 6 ? BOOKS : null : null;
      }
      if (s.h == 1 && s.at(21, 4)) {
         return st(Blocks.DARK_OAK_STAIRS, E, false);
      }
      if (s.at(23, 7) && s.h == 1) {
         return chest(N);
      }
      if (s.e == 0) {
         return s.h <= 2 ? barrel(W) : s.h == 3 && (s.v == 2 || s.v == 7) ? cand(Blocks.CANDLE, 2, true) : null;
      }
      if (s.side() == 0 && s.u >= 18 && s.u <= 22 && s.h <= 7) {
         return s.h == 7 ? slab(Blocks.SPRUCE_SLAB, false) : s.h == 1 ? of(Blocks.SPRUCE_PLANKS) : book(s, 80);
      }
      return s.h == 1 && s.in(20, 22, 2, 6) ? of(Blocks.GREEN_CARPET) : s.h == 1 && s.v == 4 && s.u < 18 ? of(Blocks.GRAY_CARPET) : null;
   }

   static final BlockState CRATE = of(Blocks.SPRUCE_PLANKS);

   static BlockState wallBanner(net.minecraft.world.level.block.Block banner, Direction out) {
      return banner.defaultBlockState().setValue(net.minecraft.world.level.block.WallBannerBlock.FACING, out);
   }

   // ---- E: 18 by 10 (the south pair 18 by 8), doors at v 4 and 5; the inner rooms are walked through ----

   /** Ingredients: bins and drawers, bundles drying on racks overhead, a sorting table. Quiet. */
   static BlockState ingredients(Spot s) {
      if (s.h == 9) {
         return s.mu(4) == 1 ? log(Blocks.SPRUCE_LOG, AZ) : null;
      }
      // drying racks: poles across the beams, roots and vines hanging from them
      if (s.h == 8 && (s.v == 2 || s.v == 7)) {
         return log(Blocks.STRIPPED_SPRUCE_LOG, AX);
      }
      if (s.h == 7 && (s.v == 2 || s.v == 7) && s.q < 62) {
         return s.q < 40 ? ROOTS : s.q < 50 ? of(Blocks.WEEPING_VINES_PLANT) : ROOTS;
      }
      BlockState c = hang(s, 5, 5, 6, Citadel.HANGING);
      if (c == null) {
         c = hang(s, 13, 5, 6, Citadel.HANGING);
      }
      if (c != null) {
         return c;
      }
      if (s.v == 0) {
         // the bins: slanted fronts with what is left in them, drawers above
         int m = s.u / 3;
         BlockState[] bulk = {of(Blocks.HAY_BLOCK), of(Blocks.DRIED_KELP_BLOCK), of(Blocks.MOSS_BLOCK), of(Blocks.RED_MUSHROOM_BLOCK), of(Blocks.HONEYCOMB_BLOCK), of(Blocks.NETHER_WART_BLOCK)};
         return s.mu(3) == 0 && s.h <= 5 ? of(Blocks.STRIPPED_SPRUCE_LOG) : s.h == 1 ? bulk[m % 6] : s.h == 3 ? TABLE : s.h == 4 ? s.q < 60 ? pot(s.q) : s.q < 80 ? of(Blocks.FLOWER_POT) : null
               : s.h == 5 ? TABLE : null;
      }
      if (s.v == 1 && s.h == 1 && s.mu(3) != 0) {
         return leaf(Blocks.SPRUCE_TRAPDOOR, S);
      }
      if (s.s == 0) {
         return s.h <= 4 ? s.mu(4) == 3 ? of(Blocks.STRIPPED_SPRUCE_LOG) : s.h % 2 == 1 ? barrel(N) : of(Blocks.SPRUCE_PLANKS) : s.h == 5 ? s.q < 30 ? pot(s.q / 3) : s.q < 45 ? of(Blocks.DECORATED_POT) : null : null;
      }
      // the sorting table, with its scales
      if (s.in(6, 11, 7, 7)) {
         return s.h == 1 ? s.u == 6 || s.u == 11 ? of(Blocks.SPRUCE_PLANKS) : slab(Blocks.SPRUCE_SLAB, true) : s.h == 2 ? s.u == 7 ? pot(2) : s.u == 9 ? cand(Blocks.CANDLE, 2, true) : s.u == 10 ? pot(6) : null : null;
      }
      return s.h == 1 && s.at(3, 2) ? of(Blocks.COMPOSTER) : s.h == 1 && s.at(14, 2) ? barrel(Direction.UP) : null;
   }

   /** The cold store: a stone vault, ice in alcoves behind bars, hooks on a rail. Opens on the bay. Quiet. */
   static BlockState cold(Spot s) {
      BlockState c = vault(s, of(Blocks.TUFF_BRICKS), Blocks.TUFF_BRICK_STAIRS, of(Blocks.POLISHED_TUFF), Blocks.POLISHED_TUFF_STAIRS, 5, 1);
      if (c != null) {
         return c;
      }
      // the hook rail down the middle
      if (s.v == 5 && s.in(3, 14, 5, 5)) {
         if (s.h == 8) {
            return chain(AX);
         }
         if (s.mu(3) == 0 && s.h >= 6) {
            return s.u == 9 ? s.h == 6 ? Citadel.HANGING : Citadel.CHAIN : Citadel.CHAIN;
         }
      }
      if (s.at(8, 0) && s.h <= 2) {
         return s.h == 1 ? chest(S) : null; // frozen in between the blocks of ice
      }
      if (s.v == 0) {
         int m = s.mu(5);
         return s.h > 6 ? null : m == 1 ? of(Blocks.POLISHED_TUFF) : s.h <= 1 + (s.u * 7 % 4) ? s.p < 65 ? of(Blocks.PACKED_ICE) : of(Blocks.BLUE_ICE) : s.h == 6 && (m == 2 || m == 0) ? st(Blocks.TUFF_BRICK_STAIRS, m == 2 ? W : E, true) : null;
      }
      if (s.v == 1 && s.mu(5) == 1) {
         return s.h == 1 ? st(Blocks.POLISHED_TUFF_STAIRS, N, false) : null;
      }
      if (s.v == 1 && s.h == 1 && s.mu(5) != 1) {
         return s.q < 35 ? slab(Blocks.SMOOTH_STONE_SLAB, false) : s.q < 60 ? of(Blocks.WHITE_CARPET) : null; // meltwater slabs and frost
      }
      if (s.s == 0 && s.u <= 11) {
         if (s.h >= 3) {
            return s.u >= 1 && s.h <= 5 ? s.h == 3 && s.mu(4) != 1 ? null : shelf(s, 4, s.q < 30 ? of(Blocks.PACKED_ICE) : s.q < 60 ? of(Blocks.DECORATED_POT) : s.q < 75 ? of(Blocks.FLOWER_POT) : null) : null;
         }
         // slabs of a butcher's kind, a drain board, covered casks
         return s.h == 1 ? s.mu(4) <= 1 ? of(Blocks.POLISHED_TUFF) : s.mu(4) == 2 ? barrel(Direction.UP) : CAULDRON : s.h == 2 && s.mu(4) == 0 ? of(Blocks.WHITE_CARPET) : null;
      }
      if (s.e == 0 && s.v >= 2 && s.v <= 5) {
         return s.h <= 3 ? of(Blocks.IRON_BARS) : s.h == 4 ? slab(Blocks.POLISHED_TUFF_SLAB, false) : null;
      }
      return null;
   }

   /** Equipment: open racks of glass and copper in ranks, retorts packed in straw. Quiet. */
   static BlockState equipment(Spot s) {
      if (s.h == 9) {
         return s.v == 1 || s.s == 1 ? log(Blocks.DARK_OAK_LOG, AX) : s.mu(6) == 5 ? log(Blocks.DARK_OAK_LOG, AZ) : null;
      }
      BlockState c = lamps(s, 7, 5, 2, 14, 2);
      if (c == null) {
         c = hang(s, 11, 7, 7, Citadel.HANGING);
      }
      if (c != null) {
         return c;
      }
      // four racks, each two deep: posts, three shelves
      boolean rack = (s.v <= 1 || s.s <= 1) && (s.in(2, 7, 0, 9) || s.in(10, 15, 0, 9));
      if (rack) {
         boolean post = (s.u == 2 || s.u == 7 || s.u == 10 || s.u == 15) && s.side() == 1;
         if (s.h > 6) {
            return null;
         }
         if (post) {
            return of(Blocks.DARK_OAK_FENCE);
         }
         if (s.h == 1 || s.h == 3 || s.h == 5) {
            return TABLE;
         }
         boolean west = s.u <= 7, north = s.v <= 1;
         if (s.p >= 58 || s.h == 6 && s.p >= 30) {
            return null;
         }
         return west && north ? s.p < 20 ? of(Blocks.GLASS) : s.p < 40 ? of(Blocks.FLOWER_POT) : of(Blocks.DECORATED_POT)
               : north ? s.p < 25 ? of(Blocks.WAXED_EXPOSED_COPPER) : s.p < 42 ? rod(Direction.UP) : of(Blocks.WAXED_COPPER_GRATE)
               : west ? s.p < 30 ? EMPTY_CAULDRON : s.p < 44 ? of(Blocks.HOPPER) : of(Blocks.HEAVY_CORE)
               : s.p < 30 ? HAY : s.p < 45 ? of(Blocks.GLASS) : of(Blocks.SPRUCE_PLANKS);
      }
      if (s.at(8, 0) || s.at(9, 0)) {
         return s.h == 1 ? s.u == 8 ? of(Blocks.CARTOGRAPHY_TABLE) : of(Blocks.DARK_OAK_PLANKS) : s.h == 2 && s.u == 9 ? cand(Blocks.CANDLE, 3, true) : null;
      }
      return s.at(8, 9) && s.h <= 6 ? ladder(N) : null;
   }

   /** The loading hall: the hoist, crates in the corners, straw. Opens on the bay. Guarded: clear from u 5 to 14, v 1 to 7. */
   static BlockState loading(Spot s) {
      // the hoist: a rail on brackets, a trolley, a crate left hanging over the bay side
      if (s.h == 9) {
         return s.v == 4 || s.v == 5 ? log(Blocks.STRIPPED_DARK_OAK_LOG, AX) : s.mu(5) == 2 ? log(Blocks.DARK_OAK_LOG, AZ) : null;
      }
      if (s.h == 8) {
         return s.mu(5) == 2 && s.side() == 0 ? st(Blocks.DARK_OAK_STAIRS, s.wall(), true) : s.in(11, 12, 4, 5) ? of(Blocks.WAXED_EXPOSED_CUT_COPPER) : null;
      }
      if (s.h >= 5 && s.in(11, 12, 4, 5)) {
         return s.h == 7 ? s.at(11, 4) || s.at(12, 5) ? Citadel.CHAIN : null : of(s.h == 5 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.SPRUCE_PLANKS);
      }
      BlockState c = lamps(s, 6, 7, 1, 15, 1, 15, 8);
      if (c == null) {
         c = hang(s, 7, 8, 6, Citadel.HANGING);
      }
      if (c != null) {
         return c;
      }
      // the crates: built up from the corners, bound at the edges
      
      int pile = s.v <= 1 && s.u >= 1 ? Math.max(0, 4 - s.u / 2 - s.v) : s.s <= 1 && s.u >= 1 ? Math.max(0, 4 - s.u % 2 - s.u / 3 - s.s) : 0;
      if (s.v == 0 && s.u >= 12 && s.u <= 16) {
         pile = 1 + (s.u * 3 + 1) % 3;
      }
      if (s.h <= pile) {
         int kind = Palace.hash(s.x / 2, s.h + 90, s.z / 2) % 5;
         return kind == 0 ? barrel(s.wall().getOpposite()) : kind == 1 ? of(Blocks.STRIPPED_SPRUCE_WOOD) : kind == 2 ? barrel(Direction.UP) : of(Blocks.SPRUCE_PLANKS);
      }
      if (s.h == pile + 1 && pile >= 2 && s.q < 22) {
         return s.q < 10 ? of(Blocks.BROWN_CARPET) : flap(Blocks.SPRUCE_TRAPDOOR, false);
      }
      if (s.s == 0 && s.in(7, 13, 9, 9)) {
         // the tally desk
         return s.h == 1 ? s.u == 9 || s.u == 10 ? DESK : s.u == 8 ? barrel(N) : s.u >= 12 ? HAY : null : s.h == 2 ? s.u == 9 ? cand(Blocks.CANDLE, 2, true) : s.u == 10 ? of(Blocks.FLOWER_POT) : null
               : s.h >= 3 && s.h <= 5 && s.in(7, 13, 9, 9) ? shelf(s, 4, s.q < 40 ? BOOKS : s.q < 70 ? of(Blocks.DECORATED_POT) : null) : null;
      }
      return s.h == 1 && s.e == 0 && s.v == 7 ? HAY : null;
   }

   /** Restricted supplies: the back half caged in iron, the store-keeper's stool outside the grille. Quiet, a chest. */
   static BlockState cage(Spot s) {
      if (s.h == 9) {
         return s.mu(3) == 1 ? log(Blocks.STRIPPED_DARK_OAK_LOG, AZ) : s.v <= 2 ? of(Blocks.POLISHED_DEEPSLATE) : null;
      }
      BlockState c = hang(s, 4, 1, 6, Citadel.HANGING);
      if (c == null) {
         c = lamps(s, 6, 4, 5, 13, 5);
      }
      if (c != null) {
         return c;
      }
      // the grille: iron between dark piers, the gate at u 8 and 9 left ajar
      if (s.v == 2) {
         return s.mu(6) == 5 || s.u == 0 ? of(s.h == 1 || s.h == 8 ? Blocks.CHISELED_DEEPSLATE : Blocks.POLISHED_DEEPSLATE) : (s.u == 8 || s.u == 9) && s.h <= 3 ? null
               : s.h == 1 ? slab(Blocks.POLISHED_DEEPSLATE_SLAB, false) : s.h == 4 && (s.u == 8 || s.u == 9) ? TILE_BAND : BARS;
      }
      if (s.v < 2) {
         if (s.at(15, 0) && s.h == 1) {
            return chest(W);
         }
         if (s.at(14, 0)) {
            return null;
         }
         if (s.v == 0) {
            // glazed cabinets: bottles behind glass, sealed drawers below
            return s.h == 1 ? s.mu(2) == 0 ? of(Blocks.DARK_OAK_PLANKS) : barrel(S) : s.h == 2 || s.h == 5 ? TABLE : s.h == 3 ? s.p < 45 ? of(Blocks.FLOWER_POT) : s.p < 62 ? BREWING : s.p < 75 ? pot(s.q) : null
                  : s.h == 6 && s.q < 30 ? of(Blocks.WAXED_EXPOSED_COPPER) : null;
         }
         return s.h == 1 && s.u == 1 ? of(Blocks.HEAVY_CORE) : null;
      }
      if (s.in(11, 12, 3, 3)) {
         return s.h == 1 ? s.u == 11 ? DESK : TABLE : s.h == 2 ? s.u == 11 ? lectern(S) : cand(Blocks.CANDLE, 3, true) : null;
      }
      if (s.s == 0) {
         return s.h == 1 ? s.in(4, 6, 7, 7) || s.in(11, 14, 7, 7) ? of(Blocks.SPRUCE_PLANKS) : s.u == 7 ? barrel(Direction.UP) : null : s.h == 2 && s.in(11, 13, 7, 7) ? of(Blocks.SPRUCE_PLANKS)
               : s.h == 2 && s.u == 5 ? pot(8) : s.u == 0 || s.u == 9 || s.u == 17 ? s.h <= 8 ? of(Blocks.STRIPPED_DARK_OAK_LOG) : null : s.h >= 3 && s.h <= 5 ? shelf(s, 4, book(s, 55)) : null;
      }
      return null;
   }

   static final BlockState BARS = of(Blocks.IRON_BARS), TILE_BAND = of(Blocks.POLISHED_DEEPSLATE);

   /** The broken store: a ceiling beam came down through the shelves; nobody cleared it. Opens on the round turret. Quiet. */
   static BlockState broken(Spot s) {
      // the fallen beam, leaning from the north wall to the floor
      if (s.v == 1 && s.u >= 2 && s.u <= 15 && s.h == 1 + (15 - s.u) / 2) {
         return log(Blocks.DARK_OAK_LOG, AX);
      }
      if (s.h == 9) {
         return s.mu(4) == 1 && s.u != 5 ? log(Blocks.DARK_OAK_LOG, AZ) : s.v <= 2 && s.in(3, 7, 0, 2) && s.q < 50 ? COBWEB : null;
      }
      if (s.h == 8 && s.u == 5 && s.v == 0) {
         return log(Blocks.DARK_OAK_LOG, AZ); // its stump
      }
      BlockState c = lamps(s, 6, 15, 2, 1, 3);
      if (c != null) {
         return c;
      }
      if (s.v == 0) {
         // shelves: whole in the east, collapsed under the beam
         boolean down = s.in(3, 11, 0, 0);
         if (down) {
            int heap = 2 - Math.abs(s.u - 8) / 3;
            return s.h <= heap ? s.p < 40 ? of(Blocks.SPRUCE_PLANKS) : s.p < 70 ? barrel(s.p < 55 ? E : W) : slab(Blocks.SPRUCE_SLAB, false) : s.h == 5 && (s.u == 3 || s.u == 11) ? TABLE : null;
         }
         return s.h > 6 ? null : s.u == 12 || s.u == 17 || s.u == 2 ? of(Blocks.DARK_OAK_FENCE) : s.h % 2 == 1 ? TABLE : s.p < 40 ? barrel(S) : s.p < 55 ? of(Blocks.DECORATED_POT) : s.p < 62 ? COBWEB : null;
      }
      if (s.v == 2 && s.in(5, 11, 2, 2) && s.h == 1) {
         return s.q < 25 ? slab(Blocks.SPRUCE_SLAB, false) : s.q < 40 ? st(Blocks.SPRUCE_STAIRS, s.q % 2 == 0 ? E : N, false) : s.q < 50 ? of(Blocks.BROWN_CARPET) : null;
      }
      if (s.s <= 1 && s.u <= 2) {
         return s.h == 1 ? barrel(Direction.UP) : s.h == 2 && s.s == 0 ? of(Blocks.SPRUCE_PLANKS) : null;
      }
      return null;
   }

   // ---- F: 23 wide, the north room 9 deep, the south one 10 ----

   /** The apothecary's shop: a long counter, a wall of jars to the ceiling, the still behind. Opens on the turret, where herbs dry. Quiet. */
   static BlockState apothecary(Spot s) {
      if (s.h == 9) {
         return s.mu(4) == 2 ? log(Blocks.DARK_OAK_LOG, AZ) : null;
      }
      if (s.h == 8) {
         return s.mu(4) == 2 && s.side() == 0 ? st(Blocks.DARK_OAK_STAIRS, s.wall(), true) : s.mu(4) == 2 && s.v >= 2 && s.q < 45 ? ROOTS : null;
      }
      BlockState c = null;
      for (int u = 6; u <= 14; u += 4) {
         c = c == null ? hang(s, u, 4, 6, Citadel.HANGING) : c;
      }
      if (c != null) {
         return c;
      }
      // the jar wall
      if (s.v == 0 && s.u >= 1 && s.u <= 17) {
         if (s.h > 7) {
            return null;
         }
         if (s.mu(4) == 2 || s.h == 7) {
            return s.h == 7 ? slab(Blocks.DARK_OAK_SLAB, false) : of(Blocks.STRIPPED_DARK_OAK_LOG);
         }
         return s.h == 1 ? barrel(S) : s.h % 2 == 0 ? TABLE : jar(s.p);
      }
      if (s.at(10, 1) && s.h <= 6) {
         return ladder(S);
      }
      // the counter, its end turned back to the wall
      if (s.v == 3 && s.u >= 5 && s.u <= 16) {
         return s.h == 1 ? s.mu(4) == 0 ? of(Blocks.STRIPPED_DARK_OAK_LOG) : DESK : s.h == 2 ? s.u == 6 || s.u == 13 ? pot(s.u) : s.u == 9 ? cand(Blocks.CANDLE, 3, true) : s.u == 11 ? BREWING : s.u == 15 ? of(Blocks.FLOWER_POT) : null : null;
      }
      if (s.at(15, 2) && s.h == 1) {
         return chest(N); // what was not for every customer, pushed under the back of the counter
      }
      // the customers' side: a bench, a scale table, a tub of lavender
      if (s.s == 0) {
         return s.h == 1 ? s.in(4, 7, 8, 8) ? st(Blocks.DARK_OAK_STAIRS, S, false) : s.u == 9 || s.u == 3 ? of(Blocks.COMPOSTER) : s.in(12, 15, 8, 8) ? s.u == 13 ? CAULDRON : COUNTER : null
               : s.h == 2 ? s.u == 9 ? of(Blocks.ALLIUM) : s.u == 3 ? of(Blocks.FERN) : s.u == 12 ? pot(0) : s.u == 15 ? cand(Blocks.CANDLE, 2, true) : null
               : s.h == 4 && s.in(12, 15, 8, 8) ? TABLE : s.h == 5 && s.in(12, 15, 8, 8) ? s.u % 2 == 0 ? jar(s.p) : null : s.h == 5 && s.u == 6 ? wallBanner(Blocks.GREEN_WALL_BANNER, N) : null;
      }
      return s.h == 1 && s.in(3, 17, 5, 6) ? of(s.u == 3 || s.u == 17 ? Blocks.BLACK_CARPET : Blocks.GREEN_CARPET) : null;
   }

   /** A jar on an apothecary's shelf. */
   static BlockState jar(int p) {
      return p < 24 ? of(Blocks.FLOWER_POT) : p < 58 ? pot(p) : p < 66 ? BREWING : p < 74 ? of(Blocks.DECORATED_POT) : p < 82 ? cand(Blocks.CANDLE, 1, false) : null;
   }

   /** The herb room: benches under the south windows, troughs, plants overhead; the garden has begun to come in at the door. Guarded: clear from u 4 to 18, v 1 to 7. */
   static BlockState herbs(Spot s) {
      BlockState c = groin(s, of(Blocks.STONE_BRICKS), Blocks.STONE_BRICK_STAIRS, 6, 2);
      if (c == null) {
         c = hang(s, 5, 4, 6, Citadel.HANGING);
      }
      if (c == null) {
         c = hang(s, 17, 4, 6, Citadel.HANGING);
      }
      if (c != null) {
         return c;
      }
      boolean garden = s.u >= 21 && s.v >= 7; // the way out to the glass garden
      if (garden && s.h <= 4) {
         return s.h == 1 && s.q < 60 ? of(Blocks.MOSS_CARPET) : null;
      }
      // hanging baskets: moss in a cradle of chains
      if (s.v == 4 && (s.u == 8 || s.u == 11 || s.u == 14)) {
         return s.h == 9 ? Citadel.CHAIN : s.h == 8 ? Citadel.CHAIN : s.h == 7 ? of(Blocks.MOSS_BLOCK) : s.h == 6 ? of(s.u == 11 ? Blocks.SPORE_BLOSSOM : Blocks.HANGING_ROOTS) : null;
      }
      if (s.s == 0) {
         // the benches: potted cuttings, clear of the glass
         return s.h == 1 ? s.mu(5) == 0 ? of(Blocks.STRIPPED_SPRUCE_LOG) : slab(Blocks.SPRUCE_SLAB, true) : s.h == 2 && s.q < 68 ? s.q < 8 ? cand(Blocks.CANDLE, 2, true) : pot(s.q) : null;
      }
      if (s.v == 0) {
         int m = Math.floorMod(s.u - 2, 6);
         if (m == 0) {
            return s.h <= 6 ? of(s.h == 1 ? Blocks.CHISELED_STONE_BRICKS : Blocks.STONE_BRICKS) : null;
         }
         // between the piers, in turn: a planted trough, a wash place, a press and mortar
         int part = Math.floorMod((s.u - 2) / 6, 3);
         return s.u < 2 ? null : part == 0 ? s.h == 1 ? of(Blocks.MOSS_BLOCK) : s.h == 2 ? HERBS[s.q % HERBS.length] : s.h >= 4 && s.h <= 6 && s.q < 60 ? vine(N) : null
               : part == 1 ? s.h == 1 ? m == 3 ? CAULDRON : COUNTER : s.h == 2 && m != 3 ? jar(s.p) : s.h == 4 ? TABLE : s.h == 5 ? jar(s.p) : null
               : s.h == 1 ? m == 3 ? of(Blocks.GRINDSTONE).setValue(net.minecraft.world.level.block.GrindstoneBlock.FACE, net.minecraft.world.level.block.state.properties.AttachFace.FLOOR) : m == 1 ? CRAFTING : barrel(Direction.UP)
               : s.h == 2 && m == 5 ? pot(4) : null;
      }
      // the garden creeping in along the floor from its door
      if (s.h == 1 && s.e + (s.s) < 9 && s.q < 70 - 7 * (s.e + s.s)) {
         return of(Blocks.MOSS_CARPET);
      }
      if (s.at(22, 3) && s.h <= 2) {
         return s.h == 1 ? chest(W) : null; // in the bench between tub and pot, past the guards
      }
      if (s.e == 0 && s.v <= 5) {
         return s.h == 1 ? of(s.v == 2 ? Blocks.COMPOSTER : Blocks.SPRUCE_PLANKS) : s.h == 2 ? s.v == 2 ? of(Blocks.FLOWERING_AZALEA) : s.v == 4 ? pot(1) : null : s.h >= 3 && s.h <= 7 && s.v > 3 && s.p < 70 ? vine(E) : null;
      }
      return null;
   }

   static BlockState vine(Direction wall) {
      return Blocks.VINE.defaultBlockState().setValue(net.minecraft.world.level.block.VineBlock.getPropertyForFace(wall), true);
   }
}
