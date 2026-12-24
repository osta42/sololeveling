package com.hollowcrown;

import static com.hollowcrown.ResearchGround.*;
import static com.hollowcrown.ResearchKit.*;
// the east wing's own version where RoomKit has the same name
import static com.hollowcrown.ResearchLabs.COPPER;
import static com.hollowcrown.ResearchKit.chest;
import static com.hollowcrown.ResearchKit.ladder;
import static com.hollowcrown.ResearchKit.log;
import static com.hollowcrown.ResearchKit.slab;
import static com.hollowcrown.ResearchLabs.*;
import static com.hollowcrown.RoomKit.*;

import com.hollowcrown.ResearchKit.Spot;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

/**
 * The top of the research wing. Third storey: the upper laboratory (block D) and the restricted rooms (E), where the
 * forbidden work was done and got out. Fourth storey: the head researcher's own rooms, warm and untouched.
 */
final class ResearchUpper {
   static final BlockState BLACK = of(Blocks.POLISHED_BLACKSTONE_BRICKS), BLACK_WORN = of(Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS);

   private ResearchUpper() {
   }

   /** The hole broken from the containment room into the proving room: ragged, five wide, about u 12. */
   static boolean hole(int u, int h, int p) {
      return Math.hypot((u - 12) / 2.7, (h - 2) / 3.4) + (p - 50) / 300.0 < 1;
   }

   private static BlockState black(Spot s) {
      return s.p < 78 ? BLACK : BLACK_WORN;
   }

   // ---- D, third storey ----

   /** The engine room: a riveted boiler the length of the wall on stone saddles, flues into the ceiling, one eye still lit. Quiet. */
   static BlockState engine(Spot s) {
      // the boiler: axis along the room at v 2, h 3
      if (s.u >= 4 && s.u <= 18 && s.v >= 1 && s.v <= 3 && s.h <= 5) {
         int dv = Math.abs(s.v - 2), dh = Math.abs(s.h - 3);
         boolean band = s.mu(7) == 4;
         if (s.at(13, 2) && s.h <= 2) {
            return s.h == 1 ? chest(S) : GRATE; // pushed under the boiler; the grate over it lets the lid open
         }
         if (s.h == 1) {
            return band ? DARK : s.v == 2 && s.q < 40 ? of(Blocks.BLACK_CARPET) : null;
         }
         if (dv + dh == 0) {
            return s.u == 4 || s.u == 18 ? s.u == 4 ? of(Blocks.PURPLE_STAINED_GLASS) : COPPER : s.u == 5 ? GLOW : COPPER;
         }
         if (dv == 1 && dh == 1) {
            return s.h == 2 ? band ? DARK : st(Blocks.WAXED_WEATHERED_CUT_COPPER_STAIRS, s.v == 1 ? S : N, true) : st(band ? Blocks.POLISHED_DEEPSLATE_STAIRS : Blocks.WAXED_WEATHERED_CUT_COPPER_STAIRS, s.v == 1 ? S : N, false);
         }
         // a plate has blown out of the side
         if (s.v == 3 && s.h == 3 && (s.u == 13 || s.u == 14)) {
            return null;
         }
         if (s.h <= 4) {
            return band ? CUT : s.v == 3 && s.mu(4) == 1 ? GRATE : of(Blocks.WAXED_WEATHERED_COPPER);
         }
      }
      if (s.v == 2 && (s.u == 8 || s.u == 14) && s.h >= 5) {
         return s.h == 7 ? CUT : of(Blocks.WAXED_WEATHERED_COPPER); // flues
      }
      if (s.h == 9) {
         return s.mu(4) == 0 ? log(Blocks.DARK_OAK_LOG, AZ) : s.v == 5 ? chain(AX) : null;
      }
      BlockState c = hang(s, 6, 5, 6, Citadel.HANGING);
      if (c == null) {
         c = hang(s, 18, 5, 6, Citadel.HANGING);
      }
      if (c != null) {
         return c;
      }
      if (s.h == 1 && (s.at(13, 4) || s.at(15, 5))) {
         return flap(Blocks.IRON_TRAPDOOR, false); // the plate
      }
      if (s.s == 0) {
         // the control desk, levers' worth of rods, a bench overturned
         return s.in(6, 10, 8, 8) ? s.h == 1 ? DARK : s.h == 2 ? s.u % 2 == 0 ? of(Blocks.LEVER).setValue(net.minecraft.world.level.block.LeverBlock.FACE, net.minecraft.world.level.block.state.properties.AttachFace.FLOOR) : s.u == 7 ? cand(PC, 2, true) : null : s.h == 4 && s.u % 2 == 0 ? of(Blocks.WAXED_WEATHERED_COPPER_BULB) : s.h == 4 ? CUT : null
               : s.in(14, 17, 8, 8) ? s.h == 1 ? s.u == 14 ? st(Blocks.DARK_OAK_STAIRS, E, true) : slab(Blocks.DARK_OAK_SLAB, false) : null
               : s.u == 2 || s.u == 12 || s.u == 20 ? s.h <= 8 ? of(Blocks.POLISHED_BASALT) : null : null;
      }
      return s.e == 0 && s.v >= 3 ? s.h <= 1 + s.q % 3 ? s.p < 50 ? of(Blocks.COAL_BLOCK) : of(Blocks.BLACKSTONE) : null : null;
   }

   /** The broken cell: glass and iron across the room, and a hole through it from the inside. Guarded: clear from u 3 to 14, v 1 to 7. A chest inside the cell. */
   static BlockState breach(Spot s) {
      // the screen, one block thick at u 17, two tiers of tinted glass in iron; the hole at v 2 to 6
      if (s.u == 17) {
         double hole = Math.hypot((s.v - 4.2) / 2.6, (s.h - 2.4) / 3.0) + (s.p - 50) / 420.0;
         if (hole < 1) {
            return null;
         }
         return s.side() == 0 || s.h == 1 || s.h == 9 || s.h == 5 ? DARK : hole < 1.25 ? BARS : of(Blocks.TINTED_GLASS);
      }
      if (s.u > 17) {
         if (s.h == 9) {
            return black(s);
         }
         // four stones that held it, two of them cracked open, the chains still on them
         if ((s.u == 19 || s.u == 22) && (s.v == 1 || s.v == 7)) {
            return s.h <= 5 ? s.h == 3 ? CRYING : of(Blocks.OBSIDIAN) : s.h <= 8 ? Citadel.CHAIN : null;
         }
         if (s.at(20, 1) || s.at(21, 1)) {
            return s.h == 3 ? chain(AX) : null;
         }
         if (s.at(23, 5) && s.h == 1) {
            return chest(W);
         }
         return s.h == 1 ? s.q < 30 ? of(Blocks.SCULK_VEIN).setValue(net.minecraft.world.level.block.MultifaceBlock.getFaceProperty(Direction.DOWN), true) : s.q < 36 ? skull(s.q * 5) : s.q < 42 ? gem(Blocks.AMETHYST_CLUSTER, Direction.UP) : null : null;
      }
      BlockState c = vault(s, black(s), Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, DARK, Blocks.POLISHED_DEEPSLATE_STAIRS, 5, 1);
      if (c == null) {
         c = lamps(s, 6, 4, 4, 14, 2, 14, 6);
      }
      if (c == null) {
         c = hang(s, 9, 4, 7, Citadel.HANGING);
      }
      if (c != null) {
         return c;
      }
      // what the glass did when it went: shards and iron on the floor before it
      if (s.h == 1 && s.u >= 14 && s.q < 34) {
         return s.q < 12 ? flap(Blocks.IRON_TRAPDOOR, false) : s.q < 22 ? slab(Blocks.POLISHED_DEEPSLATE_SLAB, false) : gem(Blocks.SMALL_AMETHYST_BUD, Direction.UP);
      }
      if (s.u <= 1 && s.v >= 3 && s.v <= 6) {
         // the door, barricaded from this side: planks, a case, a table on end
         return s.u == 0 ? s.h <= 3 ? s.p < 55 ? DESK : s.p < 80 ? barrel(E) : of(Blocks.STRIPPED_SPRUCE_WOOD) : null : s.h == 1 && s.v != 5 ? s.v == 4 ? DESK : st(Blocks.DARK_OAK_STAIRS, W, false) : s.h == 2 && s.v == 4 ? TABLE : null;
      }
      if (s.s <= 1 && s.u >= 9 && s.u <= 15) {
         return s.s == 0 && s.h == 1 && (s.u == 9 || s.u == 15) ? of(Blocks.COBBLED_DEEPSLATE) : null;
      }
      if (s.side() == 0) {
         int m = s.mu(5);
         if (m == 1) {
            return s.h <= 6 ? of(Blocks.POLISHED_BASALT) : null;
         }
         // watchers' consoles on the north, slate and seats on the south
         return s.v == 0 ? s.h == 1 ? DARK : s.h == 2 ? m == 3 ? cand(PC, 3, true) : m == 4 ? BOOKS : null : s.h == 4 && m != 3 ? GRATE : null
               : s.h == 1 && (m == 3 || m == 4) ? st(Blocks.POLISHED_BLACKSTONE_STAIRS, S, false) : s.h == 5 && m == 3 ? wallBanner(Blocks.BLACK_WALL_BANNER, N) : null;
      }
      return null;
   }

   /** The proving room: butts at the far end, a firing line, everything between them burned. Quiet. */
   static BlockState proving(Spot s) {
      BlockState c = groin(s, black(s), Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, 8, 0);
      if (c == null) {
         c = lamps(s, 6, 3, 4, 12, 1, 12, 7, 19, 1, 19, 7);
      }
      if (c != null) {
         return c;
      }
      if (s.v <= 2 && s.u >= 9 && s.u <= 15) {
         // what came through with it
         return s.h == 1 && s.v == 0 && s.q < 45 && (s.u < 11 || s.u > 13) ? s.q < 22 ? of(Blocks.COBBLED_DEEPSLATE) : slab(Blocks.COBBLED_DEEPSLATE_SLAB, false) : null;
      }
      if (s.side() == 0 && s.mu(8) == 0) {
         return s.h <= 6 ? DARK : null;
      }
      // the butts: earth and stone banked against the east wall, targets set in it, one struck through with crystal
      if (s.e <= 1) {
         if (s.e == 1 && (s.v == 2 || s.v == 4 || s.v == 6) && s.h == 2) {
            return s.v == 4 ? of(Blocks.AMETHYST_BLOCK) : of(Blocks.TARGET);
         }
         if (s.u == 23 && s.v == 4 && s.h == 3) {
            return CLUSTER;
         }
         return s.h <= (s.e == 0 ? 2 : 1) ? s.p < 40 ? of(Blocks.PACKED_MUD) : s.p < 70 ? of(Blocks.COARSE_DIRT) : of(Blocks.BLACKSTONE) : null;
      }
      if (s.e == 2 && s.v == 4 && s.h == 2) {
         return gem(Blocks.AMETHYST_CLUSTER, W);
      }
      // the line: a low wall with two gaps, wards of candles on it
      if (s.u == 6 && s.v != 4 && s.v != 5) {
         return s.h == 1 ? s.v == 3 || s.v == 6 ? of(Blocks.CHISELED_POLISHED_BLACKSTONE) : BLACK : s.h == 2 ? s.v == 3 || s.v == 6 ? cand(PC, 4, true) : s.v == 0 || s.s == 0 ? null : slab(Blocks.POLISHED_BLACKSTONE_SLAB, false) : null;
      }
      if (s.at(17, 7) && s.h == 1) {
         return chest(E); // behind the far shield, out of sight from the firing line
      }
      // the scorch down the middle, and shields that did not hold
      if (s.h == 1 && s.u >= 8 && s.u <= 20 && Math.abs(s.v - 4) <= 1 + (s.u - 8) / 7 && s.q < 62) {
         return s.q < 50 ? of(Blocks.BLACK_CARPET) : slab(Blocks.BLACKSTONE_SLAB, false);
      }
      if ((s.u == 11 && s.in(11, 11, 1, 2) || s.u == 16 && s.in(16, 16, 6, 7)) && s.h <= 3) {
         return s.p < 78 ? s.h == 3 ? slab(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB, false) : BLACK_WORN : null;
      }
      if (s.v == 0 && s.in(2, 5, 0, 0)) {
         return s.h == 1 ? barrel(S) : s.h == 2 && s.u == 3 ? BREWING : s.h == 4 ? TABLE : s.h == 5 ? jar(s.p) : null;
      }
      return s.s == 0 && s.in(2, 4, 8, 8) && s.h == 1 ? st(Blocks.POLISHED_BLACKSTONE_STAIRS, S, false) : null;
   }

   // ---- E, third storey: the restricted rooms ----

   /** The threshold: basins, hooks and lockers, an iron frame to be searched under before going on. Quiet. */
   static BlockState threshold(Spot s) {
      // the frame across the room, open at the way through
      if (s.u == 9) {
         return (s.v >= 3 && s.v <= 6) && s.h <= 5 ? null : s.h == 6 && s.v >= 3 && s.v <= 6 ? of(Blocks.CHISELED_DEEPSLATE) : s.v == 2 || s.v == 7 ? DARK : s.h == 9 || s.h == 1 ? DARK : BARS;
      }
      if (s.h == 9) {
         return s.side() <= 1 || s.mu(3) == 0 ? DARK : null;
      }
      BlockState c = hang(s, 5, 5, 6, Citadel.HANGING);
      if (c == null) {
         c = hang(s, 13, 5, 6, Citadel.HANGING);
      }
      if (c != null) {
         return c;
      }
      if (s.v == 0) {
         if (s.u == 14 && (s.h == 2 || s.h == 3)) {
            return s.h == 2 ? chest(S) : null; // the one locker left open
         }
         // clean side: basins under a pipe; dark side: lockers
         return s.u < 9 ? s.h == 1 ? s.mu(2) == 0 ? CAULDRON : of(Blocks.POLISHED_TUFF) : s.h == 4 && s.u >= 1 ? rod(E) : s.h == 3 && s.mu(2) == 0 && s.u > 0 ? of(Blocks.TRIPWIRE_HOOK).setValue(net.minecraft.world.level.block.TripWireHookBlock.FACING, S) : null
               : s.h <= 3 ? s.mu(3) == 1 ? DARK : of(Blocks.WAXED_WEATHERED_CUT_COPPER) : s.h == 4 ? slab(Blocks.POLISHED_DEEPSLATE_SLAB, false) : null;
      }
      if (s.v == 1 && s.u > 9 && s.mu(3) != 1 && s.h <= 3 && s.h >= 2) {
         return s.u == 14 ? null : leaf(Blocks.IRON_TRAPDOOR, S);
      }
      if (s.s == 0) {
         // coats left hanging: wool on hooks over a bench; past the frame, nothing but a warning
         return s.u >= 2 && s.u <= 7 ? s.h == 1 ? st(Blocks.POLISHED_DEEPSLATE_STAIRS, S, false) : s.h == 4 && s.u % 2 == 0 ? wallBanner(s.u == 4 ? Blocks.BLACK_WALL_BANNER : Blocks.GRAY_WALL_BANNER, N) : null
               : s.h == 5 && (s.u == 12 || s.u == 15) ? wallBanner(Blocks.PURPLE_WALL_BANNER, N) : s.h == 1 && s.u == 16 ? of(Blocks.CHISELED_DEEPSLATE) : s.h == 2 && s.u == 16 ? cand(PC, 4, true) : null;
      }
      return null;
   }

   /** Creature containment: three cells behind iron, the middle one burst outward. Guarded: clear from u 1 to 15, v 3 to 9. */
   static BlockState cells(Spot s) {
      boolean pier = s.u == 0 || s.u == 6 || s.u == 11 || s.u == 17;
      if (s.v <= 2) {
         if (pier) {
            return s.h == 1 || s.h == 7 ? of(Blocks.CHISELED_DEEPSLATE) : black(s);
         }
         if (s.h >= 7) {
            return s.h == 7 && s.v == 2 ? st(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, N, true) : black(s);
         }
         int cell = s.u < 6 ? 0 : s.u < 11 ? 1 : 2;
         if (s.v == 2) {
            // the fronts: the middle one torn open, its bars bent back at the edges
            if (cell == 1) {
               return s.h == 6 || s.u == 10 && s.h >= 4 || s.u == 7 && s.h >= 5 ? BARS : s.h == 1 && s.u != 8 ? slab(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB, false) : null;
            }
            return s.h == 1 || s.h == 4 ? DARK : BARS;
         }
         if (cell == 0) {
            // straw, a trough, something's bones
            return s.h == 1 ? s.v == 0 && s.u <= 2 ? HAY : s.u == 5 && s.v == 0 ? CAULDRON : s.at(3, 1) ? skull(3) : s.q < 50 ? of(Blocks.YELLOW_CARPET) : null : s.at(3, 0) && s.h >= 5 ? s.h == 5 ? Citadel.HANGING : Citadel.CHAIN : null;
         }
         if (cell == 1) {
            if (s.at(9, 1)) {
               return s.h == 1 ? chest(S) : null; // in the burst cell, for whoever clears the room
            }
            // it lit itself: crystal through the back wall
            return s.v == 0 ? s.h <= 2 + (s.u * 5) % 4 ? s.p < 55 ? of(Blocks.AMETHYST_BLOCK) : s.p < 80 ? of(Blocks.SMOOTH_BASALT) : CRYING : null : s.h == 1 ? s.q < 55 ? CLUSTER : null : s.h <= 3 && s.p < 30 ? gem(Blocks.LARGE_AMETHYST_BUD, S) : null;
         }
         // the last is empty but for four chains and a ring worn into the floor
         return s.at(14, 0) && s.h >= 5 ? s.h == 5 ? Citadel.HANGING : Citadel.CHAIN : (s.u == 13 || s.u == 15) && s.h >= 3 ? s.v == 0 ? Citadel.CHAIN : null : s.h == 1 && s.v == 1 && s.u >= 13 && s.u <= 15 ? of(Blocks.GRAY_CARPET) : null;
      }
      if (s.h == 9) {
         return s.mu(6) == 0 || s.u == 11 || s.v == 6 ? of(Blocks.POLISHED_BLACKSTONE) : null;
      }
      // the hoist that lowered them in: a rail, a hook over the middle cell's door
      if (s.h == 8 && s.v == 6) {
         return s.u >= 3 && s.u <= 14 ? chain(AX) : null;
      }
      if (s.at(9, 6) && s.h >= 5 && s.h <= 7) {
         return s.h == 5 ? of(Blocks.WAXED_WEATHERED_CUT_COPPER) : Citadel.CHAIN;
      }
      BlockState c = lamps(s, 6, 3, 4, 14, 4);
      if (c == null) {
         c = lamps(s, 7, 6, 8, 12, 8);
      }
      if (c != null) {
         return c;
      }
      if (s.h == 1 && (s.v == 3 || s.v == 4) && s.u >= 6 && s.u <= 11) {
         return s.q < 24 ? of(Blocks.BLACK_CARPET) : s.q < 36 ? gem(Blocks.SMALL_AMETHYST_BUD, Direction.UP) : s.q < 60 ? flap(Blocks.IRON_TRAPDOOR, false) : null;
      }
      if (s.s == 0) {
         return s.h == 5 && s.mu(3) == 0 && s.u % 6 != 3 && s.u > 0 ? wallBanner(Blocks.BLACK_WALL_BANNER, N) : s.h == 5 && s.u == 9 ? wallBanner(Blocks.PURPLE_WALL_BANNER, N) : s.h == 5 && (s.u == 3 || s.u == 15) ? Citadel.HANGING : s.h == 6 && (s.u == 3 || s.u == 15) ? slab(Blocks.POLISHED_BLACKSTONE_SLAB, false) : s.h == 1 && (s.u <= 1 || s.u >= 16) ? s.u % 2 == 0 ? barrel(Direction.UP) : of(Blocks.POLISHED_BLACKSTONE) : s.h == 7 ? slab(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB, true) : s.h == 6 && s.mu(6) == 0 ? st(Blocks.POLISHED_BLACKSTONE_STAIRS, S, true) : null;
      }
      return null;
   }

   /** The sealed archive: books behind iron, chained shut; a gap where two cases do not quite meet. Quiet, a chest. */
   static BlockState sealed(Spot s) {
      if (s.h == 9) {
         return s.side() <= 1 ? DARK : s.mu(4) == 1 ? log(Blocks.DARK_OAK_LOG, AZ) : null;
      }
      BlockState c = lamps(s, 6, 4, 4, 13, 4);
      if (c != null) {
         return c;
      }
      // north: a false case a block and a half forward of the wall, entered from its east end
      if (s.v == 2 && s.u >= 2 && s.u <= 13) {
         return s.h == 8 ? DESK : s.mu(4) == 1 ? of(Blocks.STRIPPED_DARK_OAK_LOG) : s.h == 1 ? DESK : BOOKS;
      }
      if (s.v == 2 && s.u < 2) {
         return s.h <= 8 ? DESK : null;
      }
      if (s.v <= 1 && s.u <= 13) {
         return s.at(1, 1) && s.h == 1 ? chest(E) : s.at(1, 0) ? s.h == 1 ? DESK : s.h == 2 ? cand(PC, 2, true) : null : s.v == 0 && s.u >= 4 && s.h <= 4 ? book(s, 70) : s.h == 8 ? DARK : null;
      }
      if (s.v == 0 && s.u >= 14) {
         return s.h <= 7 ? s.h == 1 ? DESK : BOOKS : DESK;
      }
      if (s.s == 0) {
         return s.h == 8 ? DESK : s.mu(5) == 2 ? of(Blocks.STRIPPED_DARK_OAK_LOG) : s.h == 1 ? DESK : book(s, 94);
      }
      if (s.s == 1 && s.u >= 1 && s.u <= 16) {
         return s.mu(5) == 2 ? s.h <= 8 ? DARK : null : s.h == 4 ? chain(AX) : s.h >= 2 && s.h <= 7 ? BARS : null;
      }
      return s.h == 1 && s.at(15, 2) ? st(Blocks.DARK_OAK_STAIRS, E, false) : s.h == 1 && s.u >= 1 && s.u <= 16 && (s.v == 4 || s.v == 5) ? of(Blocks.BLACK_CARPET) : null;
   }

   /** The circle: a working that was finished, and answered. Candles in a ring, the north wall driven in. Guarded: clear from u 5 to 12, v 1 to 8 inside the ring. */
   static BlockState circle(Spot s) {
      double r = Math.hypot(s.u - 8.5, s.v - 4.5);
      if (s.h == 9) {
         return s.u % 3 == 1 ? of(Blocks.POLISHED_BLACKSTONE) : null;
      }
      // four horns of black stone leaning in from the corners of the ring
      int du = s.u < 9 ? s.u - 3 : 14 - s.u, dv = s.side();
      if (du >= 0 && du <= 1 && dv <= 1) {
         int foot = du + dv;
         return s.h <= 7 && (foot == 0 ? s.h <= 5 : foot == 1 && s.h >= 4 && s.h <= 7) ? s.h == 7 ? of(Blocks.OBSIDIAN) : s.h == 5 ? CRYING : black(s) : foot == 2 && s.h == 7 ? of(Blocks.OBSIDIAN) : null;
      }
      BlockState c = lamps(s, 6, 1, 2, 16, 7);
      if (c == null) {
         c = lamps(s, 7, 1, 7, 16, 2, 9, 7);
      }
      if (c != null) {
         return c;
      }
      // the north side: stone burst inward, crystal behind it
      if (s.v == 0 && s.u >= 6 && s.u <= 11) {
         int d = Math.abs(2 * s.u - 17) / 2;
         return s.h <= 7 - d * 2 ? s.p < 50 ? of(Blocks.AMETHYST_BLOCK) : s.p < 85 ? of(Blocks.SMOOTH_BASALT) : CRYING : null;
      }
      if (s.h == 1 && s.v == 1 && s.u >= 5 && s.u <= 12 && s.q < 50) {
         return s.q < 25 ? CLUSTER : slab(Blocks.BLACKSTONE_SLAB, false);
      }
      if (s.h == 1) {
         if (Math.abs(r - 4.4) < 0.45 && s.v >= 1) {
            return (s.u + s.v) % 3 == 0 ? cand(PC, 1 + s.q % 4, s.q < 70) : of(Blocks.BLACK_CARPET);
         }
         if (r > 1.6 && r < 2.4) {
            return of(Blocks.PURPLE_CARPET);
         }
         if (r < 4 && (Math.abs(s.u - 8.5) < 1 || Math.abs(s.v - 4.5) < 1) && r > 2.4) {
            return of(Blocks.BLACK_CARPET);
         }
      }
      if (s.s == 0 && s.h <= 3 && (s.u <= 1 || s.u >= 15)) {
         return s.h == 1 ? DESK : s.h == 2 ? s.q < 50 ? BOOKS : cand(PC, 2, true) : null;
      }
      if (s.s == 0 && s.u >= 5 && s.u <= 12) {
         return s.h == 5 && (s.u == 7 || s.u == 10) ? wallBanner(Blocks.BLACK_WALL_BANNER, N) : s.h == 7 ? slab(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB, true) : null;
      }
      return null;
   }

   /** The last treatment: one bed with straps, a frame of glass and copper over it, screens. Quiet. */
   static BlockState treatment(Spot s) {
      BlockState c = coffers(s, Blocks.STRIPPED_DARK_OAK_LOG, DARK, 5, 1, 7, 0);
      if (c == null) {
         c = hang(s, 3, 5, 6, Citadel.HANGING);
      }
      if (c == null) {
         c = hang(s, 14, 5, 6, Citadel.HANGING);
      }
      if (c != null) {
         return c;
      }
      // the bed, head to the wall, on a stone step; the frame's four posts
      if (s.in(7, 10, 0, 2)) {
         boolean bed = s.u == 8 || s.u == 9;
         if (bed) {
            return s.h == 1 ? s.v == 2 ? st(Blocks.POLISHED_TUFF_STAIRS, N, false) : s.u == 8 ? Blocks.WHITE_BED.defaultBlockState().setValue(BedBlock.FACING, N).setValue(BedBlock.PART, s.v == 0 ? BedPart.HEAD : BedPart.FOOT) : of(Blocks.POLISHED_TUFF)
                  : s.h == 6 ? s.v == 1 ? s.u == 8 ? of(Blocks.PURPLE_STAINED_GLASS) : GRATE : s.v == 0 ? CUT : null : s.h == 5 && s.at(8, 1) ? gem(Blocks.AMETHYST_CLUSTER, Direction.DOWN) : s.h == 7 && s.at(8, 1) ? of(Blocks.WAXED_EXPOSED_COPPER_BULB).setValue(net.minecraft.world.level.block.CopperBulbBlock.LIT, true) : s.h == 2 && s.at(9, 0) ? BREWING : s.h == 2 && s.at(9, 1) ? cand(PC, 2, true) : null;
         }
         return s.v == 1 ? null : s.h <= 5 ? s.v == 0 ? rodUp() : s.h == 1 ? of(Blocks.POLISHED_DEEPSLATE_WALL) : s.h <= 5 ? of(Blocks.IRON_BARS) : null : s.h == 6 ? CUT : null;
      }
      // screens either side: pale wool on frames, one torn
      if ((s.u == 5 || s.u == 12) && s.v <= 2) {
         return s.h == 4 ? TABLE : s.h <= 3 ? s.u == 12 && s.v == 2 ? null : of(Blocks.WHITE_STAINED_GLASS_PANE) : null;
      }
      if (s.at(13, 0) && s.h == 1) {
         return chest(S); // behind the screen
      }
      if (s.v == 0) {
         return s.h == 1 ? s.u < 5 ? s.u == 2 ? CAULDRON : of(Blocks.POLISHED_TUFF) : barrel(S) : s.h == 2 ? s.u == 1 ? of(Blocks.GRINDSTONE).setValue(net.minecraft.world.level.block.GrindstoneBlock.FACE, net.minecraft.world.level.block.state.properties.AttachFace.FLOOR) : s.u == 14 ? cand(PC, 3, true) : s.u > 13 ? jar(s.p) : null
               : s.h == 4 && s.u != 5 ? TABLE : s.h == 5 ? jar(s.p) : null;
      }
      if (s.s == 0) {
         // the row of chairs for those who came to watch
         return s.h == 1 && s.u >= 5 && s.u <= 12 && s.u != 10 ? st(Blocks.DARK_OAK_STAIRS, S, false) : s.h == 1 && s.u == 15 ? DESK : s.h == 2 && s.u == 15 ? lectern(N) : s.h == 5 && s.mu(5) == 1 && s.u > 1 && s.u < 16 ? wallBanner(Blocks.GRAY_WALL_BANNER, N) : bays(s, 5, 3, DARK, Blocks.POLISHED_DEEPSLATE_STAIRS);
      }
      return null;
   }

   /** The artifact vault: iron-fronted recesses, each with one thing in it; the worst hangs in the turret. Quiet, a chest. */
   static BlockState vaultRoom(Spot s) {
      if (s.h == 9) {
         return s.v <= 1 ? black(s) : of(s.mu(4) == 0 ? Blocks.POLISHED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICKS);
      }
      BlockState c = lamps(s, 6, 1, 3, 12, 2);
      if (c != null) {
         return c;
      }
      if (s.v == 0) {
         // recesses three wide between black piers
         int m = s.mu(4), n = s.u / 4;
         if (m == 0 || s.h >= 6 || s.h == 1) {
            return s.h == 6 && m != 0 ? st(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, N, true) : black(s);
         }
         if (m == 2 && s.h == 2) {
            return n == 0 ? of(Blocks.HEAVY_CORE) : n == 1 ? skull(8) : n == 2 ? CLUSTER : BREWING;
         }
         return s.h == 2 && m != 2 ? cand(PC, 4, n != 1) : null;
      }
      if (s.v == 1) {
         int m = s.mu(4), n = s.u / 4;
         // the third grille stands open, and its chest was dragged half out
         return m == 0 ? s.h == 1 || s.h == 7 ? of(Blocks.CHISELED_POLISHED_BLACKSTONE) : BLACK : n == 2 && s.h <= 5 ? null : s.h >= 2 && s.h <= 5 ? BARS : s.h == 1 ? slab(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB, false) : s.h <= 8 ? black(s) : null;
      }
      if (s.at(11, 2) && s.h == 1) {
         return chest(S);
      }
      if (s.u <= 1 && s.s <= 1) {
         return s.h <= 2 - s.u ? of(Blocks.BLACKSTONE) : null;
      }
      return null;
   }

   // ---- D, fourth storey: the head researcher's own rooms ----

   /** The study: a great desk with its back to a wall of books, the hearth, the globe, the north windows. Quiet, a chest. */
   static BlockState study(Spot s) {
      BlockState c = hearth(s, 12, S, BRICKS, Blocks.BRICK_STAIRS);
      if (c == null) {
         c = coffers(s, Blocks.DARK_OAK_LOG, of(Blocks.STRIPPED_DARK_OAK_WOOD), 4, 0, 4, 0);
      }
      if (c == null) {
         c = wheel(s, 6, 4, 7, Blocks.CANDLE);
      }
      if (c == null) {
         c = hang(s, 18, 3, 6, Citadel.HANGING);
      }
      if (c != null) {
         return c;
      }
      if (s.s == 0 && (s.u == 1 || s.u == 2) && s.h <= 3) {
         return null; // the arch to the chamber
      }
      if (s.s == 0 && Math.abs(s.u - 12) > 2) {
         return s.mu(4) == 0 ? of(Blocks.STRIPPED_DARK_OAK_LOG) : s.h == 1 ? DESK : s.h <= 8 ? book(s, 88) : null;
      }
      if (s.at(8, 7) && s.h <= 7) {
         return ladder(N);
      }
      // the desk, broad, papers and a skull on it, the chair behind
      if (s.in(17, 19, 3, 6)) {
         boolean foot = s.u == 17 && (s.v == 3 || s.v == 6);
         if (s.u == 17) {
            return s.h == 1 ? foot ? of(Blocks.STRIPPED_DARK_OAK_LOG) : DESK : s.h == 2 ? s.v == 3 ? cand(Blocks.CANDLE, 4, true) : s.v == 4 ? lectern(E) : s.v == 6 ? skull(4) : null : null;
         }
         if (s.u == 18 && (s.v == 3 || s.v == 6)) {
            return s.h == 1 ? TABLE : s.h == 2 ? s.v == 3 ? BOOKS : of(Blocks.FLOWER_POT) : null;
         }
      }
      if (s.at(19, 5) && s.h == 1) {
         return st(Blocks.DARK_OAK_STAIRS, E, false);
      }
      if (s.e <= 1 && s.v == 7) {
         return s.h == 1 ? s.e == 1 ? chest(W) : DESK : s.h == 2 && s.e == 0 ? pot(3) : null;
      }
      if (s.e == 0 && s.v == 5) {
         return s.h == 1 ? of(Blocks.CARTOGRAPHY_TABLE) : null;
      }
      // the globe on its stand
      if (s.at(3, 1)) {
         return s.h == 1 ? of(Blocks.DARK_OAK_FENCE) : s.h == 2 ? of(Blocks.WAXED_OXIDIZED_COPPER) : s.h == 3 ? rodUp() : null;
      }
      // window seats
      if (s.v == 0 && s.h == 1 && (s.in(6, 9, 0, 0) || s.in(12, 15, 0, 0) || s.in(18, 21, 0, 0))) {
         return st(Blocks.SPRUCE_STAIRS, N, false);
      }
      if (s.v == 0 && (s.u == 10 || s.u == 11 || s.u == 16 || s.u == 17 || s.u == 4 || s.u == 5)) {
         return s.h == 1 ? DESK : s.h <= 6 ? book(s, 80) : s.h == 7 ? slab(Blocks.DARK_OAK_SLAB, false) : null;
      }
      if (s.h == 1 && s.v == 5 && (s.u == 10 || s.u == 14)) {
         return st(Blocks.DARK_OAK_STAIRS, s.u == 10 ? W : E, false);
      }
      return s.h == 1 && s.in(9, 22, 2, 6) ? of(s.v == 2 || s.v == 6 || s.u == 9 || s.u == 22 ? Blocks.BLACK_CARPET : Blocks.RED_CARPET) : s.h == 1 && s.in(0, 8, 4, 5) ? of(Blocks.BROWN_CARPET) : null;
   }

   /** The private chamber: a curtained bed, a bath behind a screen, a trunk packed and left. Quiet. */
   static BlockState chamber(Spot s) {
      if (s.v == 0 && (s.u == 1 || s.u == 2) && s.h <= 3) {
         return null; // the arch from the study
      }
      // the bed under its canopy, head to the north wall
      if (s.in(15, 18, 0, 3)) {
         boolean post = (s.u == 15 || s.u == 18) && (s.v == 0 || s.v == 3);
         if (s.h == 6) {
            return s.v == 3 || s.u == 15 || s.u == 18 ? st(Blocks.DARK_OAK_STAIRS, s.v == 3 ? N : s.u == 15 ? E : W, false) : DESK;
         }
         if (post) {
            return s.h < 6 ? of(Blocks.DARK_OAK_FENCE) : null;
         }
         if (s.h == 1 && (s.u == 16 || s.u == 17) && s.v <= 2) {
            return s.v == 0 ? DESK : bedAt(Blocks.RED_BED, N, s.v == 1);
         }
         return s.v == 0 && s.h <= 5 && s.u > 15 && s.u < 18 ? s.h <= 3 ? DESK : of(Blocks.RED_WOOL) : (s.u == 15 || s.u == 18) && s.h == 5 ? of(Blocks.RED_WOOL) : null;
      }
      BlockState c = beams(s, Blocks.DARK_OAK_LOG, Blocks.DARK_OAK_STAIRS, 4, 2);
      if (c == null && s.h == 9) {
         return s.v == 4 ? log(Blocks.DARK_OAK_LOG, AX) : null;
      }
      if (c == null) {
         c = hang(s, 8, 4, 6, Citadel.HANGING);
      }
      if (c == null) {
         c = hang(s, 21, 5, 6, Citadel.HANGING);
      }
      if (c == null) {
         c = hearth(s, 8, S, of(Blocks.STONE_BRICKS), Blocks.STONE_BRICK_STAIRS);
      }
      if (c != null) {
         return c;
      }
      // the bath: a sunk tub of tile behind a screen, in the north-west
      if (s.v <= 2 && s.u >= 3 && s.u <= 8) {
         if (s.u == 8 || s.v == 2 && s.u >= 6) {
            return s.h <= 3 ? s.u == 8 && s.v == 2 ? of(Blocks.STRIPPED_DARK_OAK_LOG) : of(Blocks.SPRUCE_FENCE) : null;
         }
         return s.h == 1 ? s.v == 0 && s.u >= 4 && s.u <= 6 ? CAULDRON : s.at(7, 0) ? of(Blocks.SMOOTH_STONE) : s.v == 1 ? of(Blocks.WHITE_CARPET) : null : s.h == 2 && s.at(7, 0) ? cand(Blocks.CANDLE, 3, true) : null;
      }
      if (s.u == 12 && s.v <= 1 && s.h <= 3) {
         return s.v == 0 && s.h == 1 ? chest(S) : null; // the wardrobe's right door is gone; a chest at the bottom of it
      }
      if (s.v == 0 && s.u >= 10 && s.u <= 13) {
         // the wardrobe
         return s.h <= 5 ? s.u == 10 || s.u == 13 ? of(Blocks.STRIPPED_DARK_OAK_LOG) : DESK : s.h == 6 ? slab(Blocks.DARK_OAK_SLAB, false) : null;
      }
      if (s.v == 1 && (s.u == 11 || s.u == 12) && s.h <= 4) {
         return leaf(Blocks.DARK_OAK_TRAPDOOR, S);
      }
      if (s.v == 0 && (s.u == 20 || s.u == 14 || s.u == 19)) {
         return s.h == 1 ? s.u == 20 ? null : barrel(S) : s.h == 2 && s.u != 20 ? s.u == 14 ? cand(Blocks.CANDLE, 2, true) : pot(5) : null;
      }
      if (s.s == 0 && s.u >= 13) {
         return s.h == 1 ? DESK : s.h <= 5 ? s.u % 5 == 0 ? of(Blocks.STRIPPED_DARK_OAK_LOG) : book(s, 72) : s.h == 6 ? slab(Blocks.DARK_OAK_SLAB, false) : null;
      }
      // the trunk by the door side of the bed, and what would not fit in it
      if (s.in(20, 22, 6, 6)) {
         return s.h == 1 ? s.u == 22 ? of(Blocks.STRIPPED_SPRUCE_WOOD) : barrel(W) : s.h == 2 && s.u == 21 ? of(Blocks.RED_CARPET) : null;
      }
      if (s.e == 0) {
         return s.h == 1 ? s.v == 2 ? of(Blocks.DARK_OAK_FENCE) : s.v >= 3 && s.v <= 5 ? st(Blocks.DARK_OAK_STAIRS, E, false) : null : null;
      }
      if (s.h == 1 && s.v == 5 && (s.u == 6 || s.u == 10)) {
         return st(Blocks.SPRUCE_STAIRS, s.u == 6 ? W : E, false);
      }
      return s.h == 1 && s.in(12, 21, 3, 5) ? of(s.v == 4 && s.u > 12 && s.u < 21 ? Blocks.BROWN_CARPET : Blocks.RED_CARPET) : s.h == 1 && s.in(7, 9, 4, 5) ? of(Blocks.BLACK_CARPET) : null;
   }

   static BlockState bedAt(Block bed, Direction head, boolean isHead) {
      return bed.defaultBlockState().setValue(BedBlock.FACING, head).setValue(BedBlock.PART, isHead ? BedPart.HEAD : BedPart.FOOT);
   }

   /** The collection: glass cases down both walls, and over the floor a flying machine that never flew. Guarded: clear from u 2 to 21, v 1 to 7. */
   static BlockState collection(Spot s) {
      // the machine: a spine of poles, ribbed wings of cloth, a tail, hung on four chains at 7
      int du = s.u - 11, dv = Math.abs(s.v - 4);
      if (s.h == 7 && dv <= 3) {
         if (dv == 0 && du >= -5 && du <= 7) {
            return log(Blocks.STRIPPED_SPRUCE_LOG, AX);
         }
         if (dv >= 1 && du >= -3 + dv / 2 && du <= 2 - dv / 2) {
            return du == -3 + dv / 2 ? log(Blocks.STRIPPED_SPRUCE_LOG, AZ) : dv < 3 && (du + dv) % 4 == 3 && s.q < 50 ? null : flap(Blocks.BIRCH_TRAPDOOR, true);
         }
         if (dv == 1 && (du == 6 || du == 7)) {
            return flap(Blocks.BIRCH_TRAPDOOR, true);
         }
      }
      if (s.h == 8 && (dv == 0 && du == 7 || dv == 0 && (du == -4 || du == 4))) {
         return du == 7 ? of(Blocks.SPRUCE_FENCE) : Citadel.CHAIN;
      }
      if (s.h == 6 && dv == 0 && (du == -1 || du == 0)) {
         return flap(Blocks.SPRUCE_TRAPDOOR, true); // the pilot's cradle
      }
      if (s.h == 9) {
         return dv == 0 && (du == -4 || du == 4) ? Citadel.CHAIN : s.side() == 0 || s.mu(6) == 5 ? log(Blocks.STRIPPED_DARK_OAK_LOG, s.side() == 0 ? AX : AZ) : null;
      }
      if (s.side() == 0) {
         Direction out = s.wall().getOpposite();
         int m = s.mu(4), n = s.u / 4 + (s.v == 0 ? 0 : 6);
         if (m == 0) {
            return s.h <= 5 ? of(Blocks.STRIPPED_DARK_OAK_LOG) : s.h == 6 ? Citadel.LANTERN : null;
         }
         // the cases: one thing in each, no two alike
         Block[] things = {Blocks.DRIPSTONE_BLOCK, Blocks.SKELETON_SKULL, Blocks.TUBE_CORAL_BLOCK, Blocks.HEAVY_CORE, Blocks.CHISELED_COPPER, Blocks.TURTLE_EGG,
               Blocks.DEAD_BRAIN_CORAL_BLOCK, Blocks.DECORATED_POT, Blocks.BONE_BLOCK, Blocks.CARVED_PUMPKIN, Blocks.LODESTONE, Blocks.SNIFFER_EGG};
         return s.h == 1 ? s.e == 1 && s.v == 0 ? DESK : s.q < 40 ? barrel(out) : DESK : s.h == 2 ? m == 2 ? of(things[Math.floorMod(n, 12)]) : of(Blocks.GLASS_PANE) : s.h == 5 ? slab(Blocks.DARK_OAK_SLAB, false)
               : s.h == 3 ? TABLE : s.h == 4 ? m == 2 ? cand(Blocks.CANDLE, 2, true) : s.q < 70 ? jar(s.q) : null : null;
      }
      if (s.e == 0) {
         return s.h == 1 ? s.v == 4 ? chest(W) : st(Blocks.DARK_OAK_STAIRS, E, false) : null; // the carpet leads straight to it
      }
      return s.h == 1 && s.in(0, 22, 4, 4) ? of(Blocks.RED_CARPET) : null;
   }

   // ---- the round turret at 64, 80, off the south-east rooms ----

   /** `h` counts from the storey's floor; `d` is the eight-sided distance from the middle, 6.4 at the wall. */
   static BlockState turret(int x, int z, int dx, int dz, double d, int k, int h) {
      int p = Palace.hash(x, k * 16 + h, z) % 100, q = Palace.hash(x, k + 300, z) % 100;
      boolean south = dz >= 3; // away from both rooms' openings
      if (h == 0) {
         boolean star = dx == 0 || dz == 0 || Math.abs(dx) == Math.abs(dz);
         return k == 0 ? of(Math.abs(d - 4) < 0.5 ? Blocks.POLISHED_TUFF : Blocks.STONE_BRICKS) : k == 1 ? of(Math.abs(d - 4) < 0.5 || star && d < 4 ? Blocks.WAXED_EXPOSED_CUT_COPPER : Blocks.DARK_OAK_PLANKS)
               : k == 2 ? of(star && d < 4 ? Blocks.CHISELED_POLISHED_BLACKSTONE : p < 25 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : Blocks.POLISHED_BLACKSTONE_BRICKS) : null;
      }
      if (k == 0) {
         // the drying tower: rings of poles hung with bundles, a stair of pots round the wall
         if (h == 7 || h == 9) {
            return Math.abs(d - (h == 9 ? 4 : 2.6)) < 0.6 ? log(Blocks.STRIPPED_SPRUCE_LOG, Math.abs(dx) > Math.abs(dz) ? AZ : AX) : null;
         }
         if (h == 8 || h == 6) {
            return Math.abs(d - (h == 8 ? 4 : 2.6)) < 0.6 && q < 60 ? ROOTS : null;
         }
         if (dx == 0 && dz == 0) {
            return h == 1 ? of(Blocks.STRIPPED_SPRUCE_LOG) : h == 2 ? cand(Blocks.CANDLE, 4, true) : null;
         }
         return d > 5.2 && (south || dx >= 4) ? h == 1 ? q < 50 ? of(Blocks.SPRUCE_PLANKS) : of(Blocks.COMPOSTER) : h == 2 ? q < 50 ? pot(q) : HERBS[q % HERBS.length] : null : null;
      }
      if (k == 1) {
         // the brass heavens: a sun of amber glass, worlds on arms of rod about it
         if (dx == 0 && dz == 0) {
            return h == 5 ? of(Blocks.WAXED_COPPER_BLOCK) : h >= 6 ? Citadel.CHAIN : h == 1 ? of(Blocks.CHISELED_DEEPSLATE) : h == 2 ? cand(PC, 4, true) : null;
         }
         if (h == 5 && dz == 0 && Math.abs(dx) <= 3) {
            return dx == 3 ? of(Blocks.WAXED_OXIDIZED_COPPER) : dx == -3 ? of(Blocks.WAXED_WEATHERED_COPPER) : rod(dx > 0 ? E : W);
         }
         if (h == 6 && dx == 0 && Math.abs(dz) <= 4 && dz != 0) {
            return dz == 4 ? of(Blocks.AMETHYST_BLOCK) : dz == -4 ? null : dz > 0 ? rod(S) : null;
         }
         if (dx == 0 && dz == 6 && h <= 2) {
            return h == 1 ? chest(N) : null; // a gap in the books, behind the candle's plinth
         }
         return d > 5.2 && (south || dx >= 4) ? h <= 5 ? h == 1 ? DESK : p < 88 ? BOOKS : TABLE : h == 6 ? slab(Blocks.DARK_OAK_SLAB, false) : null : null;
      }
      if (k == 2) {
         // the worst of it: a black heart in chains over a ring of wards
         if (d < 1.5) {
            return h == 4 || h == 5 ? p < 40 ? CRYING : of(Blocks.OBSIDIAN) : h == 6 && d < 0.5 ? of(Blocks.OBSIDIAN) : h > 6 && d < 0.5 ? Citadel.CHAIN : h == 3 && d < 0.5 ? gem(Blocks.AMETHYST_CLUSTER, Direction.DOWN) : null;
         }
         if (h == 5 && (dx == 0 || dz == 0)) {
            return dz < -4 || dx < -4 ? null : chain(dx == 0 ? AZ : AX);
         }
         if (h == 1 && Math.abs(d - 4) < 0.5) {
            return (dx + dz & 1) == 0 ? cand(PC, 3 + q % 2, q < 88) : of(Blocks.BLACK_CARPET);
         }
      }
      return null;
   }
}
