package com.hollowcrown;

import static com.hollowcrown.ResearchGround.*;
import static com.hollowcrown.ResearchKit.*;
// the east wing's own version where RoomKit has the same name
import static com.hollowcrown.ResearchKit.chest;
import static com.hollowcrown.ResearchKit.ladder;
import static com.hollowcrown.ResearchKit.log;
import static com.hollowcrown.ResearchKit.slab;
import static com.hollowcrown.RoomKit.*;

import com.hollowcrown.ResearchKit.Spot;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The research wing's second storey: the alchemy laboratory (block D, three rooms joined by arches), six laboratories
 * (E), the archives (F). Work that was still allowed. Purple light starts here, always from something in the room.
 */
final class ResearchLabs {
   static final Block PC = Blocks.PURPLE_CANDLE;
   static final BlockState COPPER = of(Blocks.WAXED_EXPOSED_COPPER), CUT = of(Blocks.WAXED_EXPOSED_CUT_COPPER), GRATE = of(Blocks.WAXED_EXPOSED_COPPER_GRATE);
   static final BlockState DARK = of(Blocks.POLISHED_DEEPSLATE), BRICK = of(Blocks.DEEPSLATE_BRICKS), GLOW = of(Blocks.PEARLESCENT_FROGLIGHT);

   private ResearchLabs() {
   }

   /** The arches cut through the laboratory's two cross walls: five wide, at u 10 to 14. */
   static boolean arch(int u, int h) {
      int d = Math.abs(u - 12);
      return d <= 1 && h <= 5 || d == 2 && h <= 4;
   }

   private static boolean archway(Spot s, boolean north, boolean south) {
      return s.u >= 10 && s.u <= 14 && s.h <= 5 && (north && s.v == 0 || south && s.s == 0);
   }

   /** The still house: three copper stills under the windows, one condensing pipe through them all. Quiet. */
   static BlockState stills(Spot s) {
      if (archway(s, false, true)) {
         return null;
      }
      BlockState c = beams(s, Blocks.DARK_OAK_LOG, Blocks.DARK_OAK_STAIRS, 6, 1);
      if (c != null) {
         return c;
      }
      // the pipe over the stills, and its fall to the receivers
      if (s.v == 1 && s.h == 7 && s.u >= 4 && s.u <= 22) {
         return s.u == 22 ? CUT : rod(E);
      }
      if (s.at(22, 1)) {
         return s.h >= 3 && s.h <= 6 ? rod(Direction.DOWN) : s.h == 2 ? null : s.h == 1 ? CAULDRON : null;
      }
      for (int i = 0; i < 3; i++) {
         int du = Math.abs(s.u - (4 + i * 6)), dv = Math.abs(s.v - 1);
         if (du <= 1 && dv <= 1) {
            boolean mid = du == 0 && dv == 0, corner = du == 1 && dv == 1;
            if (s.h == 1) {
               return du == 0 && s.v == 2 ? Blocks.BLAST_FURNACE.defaultBlockState().setValue(AbstractFurnaceBlock.FACING, S).setValue(AbstractFurnaceBlock.LIT, i != 1) : corner ? st(Blocks.POLISHED_DEEPSLATE_STAIRS, N, false) : DARK;
            }
            // the third still has burst its side
            if (i == 2 && s.v == 2 && s.h == 3) {
               return null;
            }
            return s.h == 2 || s.h == 3 ? corner ? null : s.h == 2 ? CUT : COPPER : s.h == 4 ? mid ? COPPER : corner ? null : slab(Blocks.WAXED_EXPOSED_CUT_COPPER_SLAB, false) : mid && s.h <= 6 ? rod(Direction.UP) : null;
         }
      }
      c = hang(s, 7, 5, 6, Citadel.HANGING);
      if (c == null) {
         c = hang(s, 18, 5, 6, Citadel.HANGING);
      }
      if (c != null) {
         return c;
      }
      if (s.s == 0) {
         // the receiving benches, each side of the arch
         boolean bench = s.in(3, 8, 8, 8) || s.in(16, 21, 8, 8);
         return !bench ? s.u == 9 || s.u == 15 ? s.h <= 6 ? of(Blocks.POLISHED_BASALT) : null : null : s.h == 1 ? s.u == 3 || s.u == 8 || s.u == 16 || s.u == 21 ? BRICK : slab(Blocks.POLISHED_DEEPSLATE_SLAB, true)
               : s.h == 2 ? s.u == 5 || s.u == 17 ? BREWING : s.u == 7 ? cand(PC, 3, true) : s.u == 19 ? of(Blocks.FLOWER_POT) : s.u == 20 ? cand(PC, 2, true) : null
               : s.h == 4 ? TABLE : s.h == 5 && s.p < 45 ? jar(s.p * 2) : null;
      }
      if (s.e == 0 && s.v >= 3) {
         return s.h <= 2 ? barrel(W) : s.h == 3 && s.v % 2 == 0 ? of(Blocks.GLASS) : null; // carboys
      }
      return null;
   }

   /** The great laboratory: a glass vessel three floors of men could not have moved, and room to walk round it. Guarded: clear from u 3 to 14, v 1 to 7. */
   static BlockState laboratory(Spot s) {
      if (archway(s, true, true)) {
         return null;
      }
      // the vessel: a lit core in purple glass, copper at the corners, a crown of pipes into the vault
      int du = Math.abs(s.u - 19), dv = Math.abs(s.v - 4), ring = Math.max(du, dv);
      if (ring <= 1) {
         boolean corner = du == 1 && dv == 1, core = ring == 0;
         return s.h == 1 ? of(Blocks.CHISELED_DEEPSLATE) : s.h == 2 || s.h == 7 ? corner ? CUT : COPPER : s.h <= 6 ? core ? s.h == 4 || s.h == 5 ? GLOW : of(Blocks.PURPLE_STAINED_GLASS) : corner ? rodUp() : of(Blocks.PURPLE_STAINED_GLASS)
               : core ? COPPER : s.h == 8 && !corner ? slab(Blocks.WAXED_EXPOSED_CUT_COPPER_SLAB, false) : null;
      }
      if (ring == 2 && s.h == 1) {
         return du == 2 && dv == 2 ? DARK : du == 2 ? st(Blocks.POLISHED_DEEPSLATE_STAIRS, s.u < 19 ? E : W, false) : st(Blocks.POLISHED_DEEPSLATE_STAIRS, s.v < 4 ? S : N, false);
      }
      if (ring == 2 && du == 2 && dv == 2 && s.h == 2) {
         return cand(PC, 4, true);
      }
      BlockState c = vault(s, BRICK, Blocks.DEEPSLATE_BRICK_STAIRS, CUT, Blocks.WAXED_EXPOSED_CUT_COPPER_STAIRS, 6, 3);
      if (c == null) {
         c = wheel(s, 6, 4, 7, PC);
      }
      if (c != null) {
         return c;
      }
      if (s.side() == 0) {
         Direction out = s.wall().getOpposite();
         if (s.mu(6) == 3) {
            return s.h <= 6 ? of(s.h == 1 || s.h == 6 ? Blocks.CHISELED_DEEPSLATE : Blocks.POLISHED_BASALT) : null;
         }
         if (s.u >= 4 && s.u <= 8 || s.u >= 16 && s.u <= 20 || s.u >= 22) {
            // benches, and over them bottles set before coloured panes
            return s.h == 1 ? s.q < 30 ? barrel(out) : BRICK : s.h == 2 ? ware(s, PC) : s.h == 4 ? slab(Blocks.POLISHED_DEEPSLATE_SLAB, true) : s.h == 5 ? s.mu(2) == 0 ? jar(s.p) : gem(Blocks.LARGE_AMETHYST_BUD, Direction.UP) : null;
         }
         return null;
      }
      if (s.at(24, 5) && s.h == 1) {
         return chest(W); // in the end bench, behind the vessel
      }
      return s.e == 0 && s.h == 1 ? s.v == 3 || s.v == 4 ? EMPTY_CAULDRON : BRICK : s.e == 0 && s.h == 2 && (s.v == 2 || s.v == 6) ? cand(PC, 3, true) : null;
   }

   static BlockState rodUp() {
      return rod(Direction.UP);
   }

   /** The potion gallery: cases on one side, and at the far end the experiment that ended the work: a burst cauldron, scorched stone, crystal grown out of it. Quiet, a chest. */
   static BlockState potions(Spot s) {
      if (archway(s, true, false)) {
         return null;
      }
      // the burst: crystal and char thinning out from u 20, v 5
      double far = Math.hypot(s.u - 20.5, (s.v - 5) * 1.15) + s.q / 90.0;
      if (s.u >= 15) {
         if (s.at(20, 5)) {
            return s.h == 1 ? EMPTY_CAULDRON : null;
         }
         int height = far < 2.1 ? 1 : 0;
         if (s.e == 0 && (s.v <= 3 || s.v >= 7)) {
            height = 5 - s.q % 3;
         }
         if (s.side() == 0 && s.u >= 18) {
            height = Math.max(height, 4 - Math.abs(s.u - 21) + s.q % 2);
         }
         if (s.h <= height) {
            return s.p < 45 ? of(Blocks.AMETHYST_BLOCK) : s.p < 72 ? of(Blocks.SMOOTH_BASALT) : s.p < 86 ? of(Blocks.CALCITE) : CRYING;
         }
         if (s.h == height + 1 && height > 0) {
            return s.q < 45 ? CLUSTER : s.q < 65 ? gem(Blocks.LARGE_AMETHYST_BUD, Direction.UP) : null;
         }
         if (height == 0 && s.h == 1 && far < 4.6) {
            return s.q < 14 ? gem(Blocks.MEDIUM_AMETHYST_BUD, Direction.UP) : s.q < 44 ? of(Blocks.BLACK_CARPET) : null;
         }
      }
      BlockState c = coffers(s, Blocks.DARK_OAK_LOG, CUT, 4, 1, 8, 0);
      if (c != null) {
         return s.u >= 19 && s.v >= 3 && s.q < 60 ? of(Blocks.SMOOTH_BASALT) : c;
      }
      c = hang(s, 5, 4, 6, Citadel.HANGING);
      if (c == null) {
         c = hang(s, 13, 5, 6, Citadel.HANGING);
      }
      if (c != null) {
         return c;
      }
      if (s.v == 0 && s.u <= 8 && s.u >= 1 || s.s == 0 && s.u >= 1 && s.u <= 14) {
         // the cases: dark timber frames, three lit shelves of bottles
         int m = s.mu(4);
         if (m == 1) {
            return s.h <= 6 ? of(Blocks.STRIPPED_DARK_OAK_LOG) : null;
         }
         if (s.at(11, 8) && s.h == 1) {
            return chest(N);
         }
         return s.h == 1 ? DESK : s.h == 2 || s.h == 5 ? s.p < 22 ? cand(PC, 1 + s.p % 3, true) : s.p < 50 ? BREWING : jar(s.p) : s.h == 4 ? TABLE : s.h == 7 ? slab(Blocks.DARK_OAK_SLAB, false) : null;
      }
      // three single bottles worth a stand of their own
      if (s.v == 6 && (s.u == 5 || s.u == 8)) {
         return s.h == 1 ? of(Blocks.CHISELED_DEEPSLATE) : s.h == 2 ? s.u == 5 ? BREWING : cand(PC, 1, true) : null;
      }
      return s.h == 1 && s.in(0, 12, 4, 5) ? of(s.u > 9 && s.q < 40 ? Blocks.BLACK_CARPET : Blocks.PURPLE_CARPET) : null;
   }

   // ---- E: 18 wide ----

   /** Magical energy: a copper coil round a charged stone, cables to banks of cells. Quiet. */
   static BlockState energy(Spot s) {
      int du = Math.abs(s.u - 9), dv = Math.abs(s.v - 1);
      if (du <= 1 && s.v <= 2) {
         boolean mid = du == 0 && dv == 0, corner = du == 1 && dv == 1;
         return s.h == 1 ? of(Blocks.CHISELED_DEEPSLATE) : s.h == 5 ? mid ? CRYING : null : s.h == 2 || s.h == 8 ? CUT : s.h == 9 ? COPPER : mid ? s.h == 4 || s.h == 6 ? rod(s.h == 4 ? Direction.UP : Direction.DOWN) : COPPER
               : corner ? rod(Direction.UP) : s.h == 3 || s.h == 7 ? GRATE : null;
      }
      if (s.h == 9) {
         return s.mu(4) == 2 ? log(Blocks.DARK_OAK_LOG, AZ) : null;
      }
      // the cables, slung under the ceiling and down to the banks
      if (s.h == 8 && (s.v == 1 && s.u >= 2 && s.u <= 15 || (s.u == 3 || s.u == 14) && s.v >= 2)) {
         return s.v == 1 ? chain(AX) : chain(AZ);
      }
      if (s.s == 0 && (Math.abs(s.u - 3) <= 1 || Math.abs(s.u - 14) <= 1 || Math.abs(s.u - 8) <= 2)) {
         if (Math.abs(s.u - 8) <= 2) {
            // the observer's desk between the banks
            return s.h == 1 ? s.u == 6 || s.u == 10 ? DESK : TABLE : s.h == 2 ? s.u == 8 ? lectern(N) : s.u == 6 ? cand(PC, 3, true) : s.u == 10 ? BOOKS : null : s.h >= 3 && s.h <= 5 ? shelf(s, 4, s.q < 45 ? BOOKS : s.q < 70 ? jar(s.p) : null) : null;
         }
         boolean mid = s.u == 3 || s.u == 14;
         return s.h == 1 ? DARK : s.h <= 4 ? mid ? s.h == 3 ? of(Blocks.WAXED_EXPOSED_COPPER_BULB) : GRATE : CUT : s.h == 5 ? mid ? rodUp() : slab(Blocks.WAXED_EXPOSED_CUT_COPPER_SLAB, false) : mid && s.h <= 7 ? Citadel.CHAIN : null;
      }
      BlockState c = hang(s, 5, 6, 6, Citadel.HANGING);
      if (c == null) {
         c = hang(s, 12, 6, 6, Citadel.HANGING);
      }
      if (c != null) {
         return c;
      }
      if (s.at(11, 0) && s.h == 1) {
         return chest(S); // in the corner between the coil and the spare parts
      }
      if (s.v == 0) {
         // spare coils and rods against the wall
         return s.in(2, 5, 0, 0) ? s.h == 1 ? BRICK : s.h == 2 ? s.u % 2 == 0 ? COPPER : rodUp() : s.h == 4 ? TABLE : s.h == 5 ? book(s, 40) : null
               : s.in(13, 16, 0, 0) ? s.h <= 3 && s.p < 80 ? s.p < 40 ? COPPER : GRATE : null : null;
      }
      // a rail of chain round the coil: three steps too close was enough
      return s.v == 3 && s.in(6, 12, 3, 3) && s.h <= 1 ? s.u % 2 == 0 ? of(Blocks.POLISHED_DEEPSLATE_WALL) : null : null;
   }

   /** Creature research: the skeleton of something long, mounted on a plinth; its parts in jars. Opens on the bay. Quiet. */
   static BlockState bones(Spot s) {
      BlockState c = beams(s, Blocks.DARK_OAK_LOG, Blocks.DARK_OAK_STAIRS, 5, 1);
      if (c != null) {
         return c;
      }
      // the plinth and the skeleton: a skull to the west, a spine at 6, ribs of narrow stone, a tail running down
      if (s.in(3, 15, 2, 6)) {
         int dv = Math.abs(s.v - 4);
         if (s.h == 1) {
            return slab(s.u == 3 || s.u == 15 || dv == 2 ? Blocks.POLISHED_DEEPSLATE_SLAB : Blocks.DEEPSLATE_TILE_SLAB, false);
         }
         if (s.u <= 5 && dv <= 1) {
            // the skull, three wide: brow, eyes, a long jaw
            return s.h == 6 ? s.u == 3 ? null : dv == 0 ? log(Blocks.BONE_BLOCK, AX) : st(Blocks.QUARTZ_STAIRS, s.v < 4 ? S : N, false) : s.h == 5 ? s.u == 3 ? dv == 0 ? st(Blocks.QUARTZ_STAIRS, E, false) : null : s.u == 4 && dv == 1 ? of(Blocks.BLACK_CONCRETE) : log(Blocks.BONE_BLOCK, AX)
                  : s.h == 4 ? s.u == 5 && dv == 1 ? st(Blocks.QUARTZ_STAIRS, E, true) : dv == 0 && s.u == 5 ? null : slab(Blocks.QUARTZ_SLAB, true) : null;
         }
         int line = s.u <= 11 ? 6 : s.u == 12 ? 5 : s.u == 13 ? 4 : s.u == 14 ? 3 : 0;
         if (dv == 0 && s.u >= 6) {
            return s.h == line ? s.u >= 13 ? of(Blocks.DIORITE_WALL) : log(Blocks.BONE_BLOCK, AX) : (s.u == 7 || s.u == 11 || s.u >= 13) && s.h < line ? of(Blocks.IRON_BARS) : null;
         }
         if (s.u >= 6 && s.u <= 11 && s.u % 2 == 0) {
            int foot = s.u == 10 ? 4 : 3;
            return dv == 1 ? s.h == 6 ? slab(Blocks.QUARTZ_SLAB, true) : null : s.h == 6 ? null : s.h == 5 ? st(Blocks.QUARTZ_STAIRS, s.v < 4 ? S : N, false) : s.h >= foot ? of(Blocks.DIORITE_WALL) : null;
         }
         return null;
      }
      c = lamps(s, 6, 1, 2, 16, 3);
      if (c == null) {
         c = lamps(s, 7, 5, 7, 12, 8);
      }
      if (c != null) {
         return c;
      }
      if (s.v == 0) {
         // the jars: small things under glass, one lit from behind
         int m = s.mu(4);
         if (s.h > 6) {
            return null;
         }
         if (m == 1) {
            return of(Blocks.POLISHED_BASALT);
         }
         if (s.u == 12 && (s.h == 2 || s.h == 3)) {
            return s.h == 2 ? chest(S) : null; // one shelf holds no jars
         }
         return s.h == 1 || s.h == 4 ? BRICK : s.h == 2 || s.h == 5 ? m == 3 ? of(s.p < 34 ? Blocks.SLIME_BLOCK : s.p < 67 ? Blocks.HONEY_BLOCK : Blocks.PURPLE_STAINED_GLASS) : s.p < 40 ? skull(s.p) : s.p < 60 ? of(Blocks.TURTLE_EGG) : null : null;
      }
      if (s.s == 0 && s.u <= 13) {
         // the dissecting bench and its drain
         return s.h == 1 ? s.in(3, 6, 9, 9) ? of(Blocks.POLISHED_TUFF) : s.u == 7 ? CAULDRON : s.u >= 9 && s.u <= 12 ? DESK : null : s.h == 2 ? s.u == 3 ? skull(8) : s.u == 6 ? cand(PC, 3, true) : s.u == 10 ? of(Blocks.FLOWER_POT) : s.u == 12 ? cand(PC, 2, true) : null
               : s.h >= 3 && s.h <= 5 && s.u >= 1 ? shelf(s, 4, s.q < 25 ? skull(s.q) : s.q < 45 ? BOOKS : s.q < 60 ? cand(PC, 2, true) : jar(s.p)) : null;
      }
      return null;
   }

   /** Minerals: a geode let into the wall and lit, samples on plinths, the saw and the wheel. Quiet. */
   static BlockState minerals(Spot s) {
      BlockState c = coffers(s, Blocks.STRIPPED_DARK_OAK_LOG, DESK, 6, 2, 5, 2);
      if (c == null) {
         c = hang(s, 5, 6, 6, Citadel.HANGING);
      }
      if (c == null) {
         c = hang(s, 13, 6, 6, Citadel.HANGING);
      }
      if (c != null) {
         return c;
      }
      // the geode: a rough shell two blocks deep against the north wall, its heart toward the room
      double r = Math.hypot(s.u - 9, (s.h - 4) * 1.1);
      if (s.v <= 1 && r < 4.3 - s.v * 0.5) {
         if (r > 3.1 - s.v * 0.3) {
            return of(s.p < 55 ? Blocks.SMOOTH_BASALT : Blocks.CALCITE);
         }
         return s.v == 0 ? r < 1.2 ? GLOW : of(Blocks.AMETHYST_BLOCK) : r < 1.5 ? of(Blocks.PURPLE_STAINED_GLASS) : s.p < 62 ? gem(s.p < 34 ? Blocks.AMETHYST_CLUSTER : Blocks.LARGE_AMETHYST_BUD, S) : null;
      }
      // plinths of samples, each a different rock
      Block[] ore = {Blocks.RAW_IRON_BLOCK, Blocks.RAW_COPPER_BLOCK, Blocks.LAPIS_ORE, Blocks.DEEPSLATE_GOLD_ORE, Blocks.OBSIDIAN, Blocks.DRIPSTONE_BLOCK, Blocks.DEEPSLATE_EMERALD_ORE, Blocks.GILDED_BLACKSTONE};
      if (s.v == 0 && (s.u <= 3 && s.u >= 1 || s.u >= 14 && s.u <= 16)) {
         return s.h == 1 ? DARK : s.h == 2 ? of(ore[s.u % 8]) : s.h == 4 ? slab(Blocks.POLISHED_DEEPSLATE_SLAB, true) : s.h == 5 ? of(ore[(s.u + 3) % 8]) : null;
      }
      if (s.s == 0) {
         return s.h == 1 ? s.u == 3 ? of(Blocks.STONECUTTER) : s.u == 5 ? of(Blocks.GRINDSTONE).setValue(net.minecraft.world.level.block.GrindstoneBlock.FACE, net.minecraft.world.level.block.state.properties.AttachFace.FLOOR) : s.u == 4 || s.u >= 7 && s.u <= 9 ? BRICK
               : s.u >= 11 && s.u <= 15 ? barrel(N) : null : s.h == 2 ? s.u == 7 ? cand(PC, 2, true) : s.u == 8 ? gem(Blocks.AMETHYST_CLUSTER, Direction.UP) : s.u >= 11 && s.u <= 15 ? barrel(N) : null
               : s.h == 3 && s.u >= 11 && s.u <= 15 ? s.u % 2 == 0 ? of(ore[s.u % 8]) : null
               : s.h >= 3 && s.h <= 5 && s.u >= 1 && s.u <= 9 ? shelf(s, 4, s.q < 45 ? of(ore[s.q % 8]) : s.q < 65 ? gem(Blocks.LARGE_AMETHYST_BUD, Direction.UP) : null) : null;
      }
      // rubble swept to the side of the saw
      return s.s == 1 && s.h == 1 && s.in(2, 5, 8, 8) && s.q < 45 ? slab(Blocks.COBBLED_DEEPSLATE_SLAB, false) : null;
   }

   /** Enchantment: the table in a niche of books at the south, lecterns in an arc, banners. Opens on the bay. Guarded: clear from u 5 to 13, v 1 to 7. */
   static BlockState enchantment(Spot s) {
      BlockState c = groin(s, BRICK, Blocks.DEEPSLATE_BRICK_STAIRS, 6, 0);
      if (c == null) {
         c = wheel(s, 9, 4, 7, PC);
      }
      if (c != null) {
         return c;
      }
      if (s.s <= 1 && s.in(5, 13, 8, 9)) {
         int d = Math.abs(s.u - 9);
         if (d == 0) {
            return s.s == 1 ? s.h == 1 ? ENCHANTING : null : s.h <= 4 ? BOOKS : s.h == 5 ? CRYING : s.h == 6 ? slab(Blocks.POLISHED_DEEPSLATE_SLAB, false) : null;
         }
         if (s.s == 0) {
            return s.h <= 6 - d / 2 ? d == 4 ? of(Blocks.POLISHED_BASALT) : BOOKS : s.h == 7 - d / 2 && d % 2 == 0 ? cand(PC, 3, true) : null;
         }
         return s.s == 1 && d >= 3 && s.h <= 2 ? BOOKS : s.s == 1 && d == 3 && s.h == 3 ? cand(PC, 2, true) : null;
      }
      if (s.v == 0) {
         int m = s.mu(6);
         return m == 0 ? s.h <= 6 ? of(Blocks.POLISHED_BASALT) : null : m == 3 && s.h == 6 ? wallBanner(Blocks.PURPLE_WALL_BANNER, S) : s.h == 1 ? m == 1 || m == 5 ? BRICK : null
               : s.h == 2 && (m == 1 || m == 5) ? m == 1 ? cand(PC, 4, true) : gem(Blocks.AMETHYST_CLUSTER, Direction.UP) : null;
      }
      if (s.h == 1 && (s.at(3, 7) || s.at(15, 7))) {
         return lectern(s.u == 3 ? E : W);
      }
      if (s.s == 0 && (s.u <= 3 || s.u >= 15)) {
         return s.h <= 3 && s.u >= 1 ? book(s, 70) : null;
      }
      return s.h == 1 && s.in(6, 12, 2, 7) && Math.abs(s.u - 9) + Math.abs(s.v - 4) <= 5 ? of(Math.abs(s.u - 9) + Math.abs(s.v - 4) >= 4 ? Blocks.BLACK_CARPET : Blocks.PURPLE_CARPET) : null;
   }

   /** Artifacts: one thing on a stone table under a lens, and everyone's chairs pushed back from it. Quiet, a chest. */
   static BlockState artifacts(Spot s) {
      BlockState c = vault(s, of(Blocks.TUFF_BRICKS), Blocks.TUFF_BRICK_STAIRS, DESK, Blocks.DARK_OAK_STAIRS, 4, 1);
      if (c != null) {
         return c;
      }
      // the lens rig over the table
      if (s.in(7, 9, 1, 3)) {
         boolean mid = s.at(8, 2);
         if (s.h <= 1) {
            return mid ? of(Blocks.LODESTONE) : slab(Blocks.POLISHED_DEEPSLATE_SLAB, true);
         }
         if (s.h == 2) {
            return mid ? of(Blocks.HEAVY_CORE) : s.at(7, 1) || s.at(9, 3) ? cand(PC, 2, true) : null;
         }
         return s.h == 5 ? mid ? of(Blocks.PURPLE_STAINED_GLASS) : s.u == 8 || s.v == 2 ? flap(Blocks.IRON_TRAPDOOR, false) : null : mid && s.h >= 6 ? s.h == 6 ? of(Blocks.WAXED_EXPOSED_COPPER_BULB).setValue(net.minecraft.world.level.block.CopperBulbBlock.LIT, true) : Citadel.CHAIN : null;
      }
      if (s.h == 1 && (s.at(5, 1) || s.at(11, 2) || s.at(10, 0))) {
         return st(Blocks.DARK_OAK_STAIRS, s.u == 5 ? W : s.u == 11 ? E : N, false);
      }
      c = hang(s, 13, 5, 6, Citadel.HANGING);
      if (c == null) {
         c = hang(s, 3, 5, 6, Citadel.HANGING);
      }
      if (c != null) {
         return c;
      }
      if (s.v == 0) {
         return s.in(1, 4, 0, 0) || s.in(12, 16, 0, 0) ? s.h == 1 ? barrel(S) : s.h <= 4 ? book(s, 72) : s.h == 5 ? slab(Blocks.DARK_OAK_SLAB, false) : null : null;
      }
      if (s.s == 0) {
         // packing cases: one opened, straw on the floor
         return s.h == 1 ? s.u == 3 ? chest(N) : s.in(4, 6, 7, 7) ? s.u == 5 ? HAY : CRATE : s.in(10, 12, 7, 7) ? CRATE : null : s.h == 2 ? s.u == 6 || s.u == 11 ? CRATE : s.u == 10 ? of(Blocks.DECORATED_POT) : null
               : s.h >= 3 && s.h <= 5 && s.u >= 1 ? shelf(s, 4, s.q < 40 ? of(Blocks.DECORATED_POT) : s.q < 60 ? BOOKS : s.q < 75 ? cand(PC, 2, true) : null) : null;
      }
      return s.s == 1 && s.h == 1 && s.in(4, 6, 6, 6) && s.q < 60 ? of(Blocks.YELLOW_CARPET) : null;
   }

   /** Optics: lenses on stands in a line toward the turret, where the brass heavens hang. Quiet. */
   static BlockState optics(Spot s) {
      if (s.h == 9) {
         return s.v <= 2 && s.mu(3) == 0 ? log(Blocks.DARK_OAK_LOG, AZ) : null;
      }
      BlockState c = lamps(s, 6, 4, 2, 12, 1);
      if (c != null) {
         return c;
      }
      if (s.v == 0) {
         // charts pinned over a long shelf of ground glass
         int m = s.mu(5);
         return s.h == 1 ? m == 0 ? DESK : TABLE : s.h == 2 ? s.q < 25 ? of(Blocks.GLASS) : s.q < 40 ? cand(PC, 2, true) : s.q < 55 ? of(Blocks.TINTED_GLASS) : s.q < 65 ? of(Blocks.FLOWER_POT) : null
               : s.h == 6 && m == 2 ? wallBanner(s.u % 2 == 0 ? Blocks.LIGHT_GRAY_WALL_BANNER : Blocks.PURPLE_WALL_BANNER, S) : s.h >= 4 && s.h <= 7 && m == 0 ? s.h == 7 ? slab(Blocks.DARK_OAK_SLAB, false) : book(s, 80) : null;
      }
      // three standing lenses, each a ring of iron round a coloured pane
      if (s.v == 2 && (s.u == 8 || s.u == 11 || s.u == 14)) {
         Block pane = s.u == 8 ? Blocks.PURPLE_STAINED_GLASS_PANE : s.u == 11 ? Blocks.MAGENTA_STAINED_GLASS_PANE : Blocks.GLASS_PANE;
         return s.h == 1 ? of(Blocks.POLISHED_DEEPSLATE_WALL) : s.h == 2 || s.h == 3 ? of(pane) : null;
      }
      if (s.u <= 1 && s.s <= 1) {
         return s.h == 1 ? barrel(Direction.UP) : s.h == 2 && s.at(0, 7) ? of(Blocks.GLASS) : null;
      }
      return null;
   }

   // ---- F: 23 wide ----

   /** The archives: a timber vault over walls of books, stacks across the far end, and behind the last stack a gap in the wall. Guarded: clear from u 3 to 13, v 1 to 7. */
   static BlockState archives(Spot s) {
      BlockState c = vault(s, of(Blocks.SPRUCE_PLANKS), Blocks.SPRUCE_STAIRS, DESK, Blocks.DARK_OAK_STAIRS, 5, 2);
      if (c == null) {
         c = wheel(s, 5, 4, 7, Blocks.CANDLE);
      }
      if (c == null) {
         c = wheel(s, 11, 4, 7, Blocks.CANDLE);
      }
      if (c == null) {
         c = lamps(s, 6, 16, 4, 21, 6);
      }
      if (c != null) {
         return c;
      }
      if (s.s == 0 && s.u >= 20) {
         return null; // the way round behind the last stack
      }
      if (s.side() == 0) {
         int m = s.mu(5);
         return s.h > 6 ? null : m == 2 ? s.h == 1 || s.h == 6 ? DESK : of(Blocks.STRIPPED_DARK_OAK_LOG)
               : s.h == 1 ? barrel(s.wall().getOpposite()) : book(s, 90);
      }
      if ((s.at(7, 1) || s.at(12, 7)) && s.h <= 6) {
         return ladder(s.v == 1 ? S : N);
      }
      // the stacks
      if ((s.u == 15 || s.u == 18 || s.u == 19 && s.s <= 2) && s.side() <= 2) {
         return s.h <= 6 ? s.side() == 2 ? s.h == 6 ? DESK : of(Blocks.STRIPPED_DARK_OAK_LOG) : book(s, 92) : s.h == 7 ? slab(Blocks.DARK_OAK_SLAB, false) : null;
      }
      if (s.at(17, 1) || s.at(17, 7)) {
         return s.h == 1 ? s.v == 1 ? chest(S) : of(Blocks.CARTOGRAPHY_TABLE) : null; // the chest at the dead end between two stacks
      }
      return s.h == 1 && s.in(0, 14, 3, 6) ? of(s.v == 3 || s.v == 6 ? Blocks.BLACK_CARPET : Blocks.RED_CARPET) : null;
   }

   /** The scriptorium: copyists' desks turned to the south windows, maps on the wall; in its corner a closet with no door on this side. Quiet, a chest. */
   static BlockState scriptorium(Spot s) {
      // the closet, reached only from the archives
      if (s.u >= 17 && s.v <= 3) {
         if (s.u == 17 || s.v == 3) {
            return s.h == 9 ? DESK : s.u == 17 && s.v == 3 ? of(Blocks.STRIPPED_DARK_OAK_LOG) : s.h == 1 || s.h == 8 ? DESK : BOOKS;
         }
         return s.h == 9 ? DESK : s.h == 1 ? s.at(18, 0) ? chest(E) : s.at(18, 2) ? DESK : s.at(22, 2) ? of(Blocks.LODESTONE) : s.in(19, 21, 1, 1) ? of(Blocks.PURPLE_CARPET) : null
               : s.h == 2 ? s.at(18, 2) ? cand(PC, 3, true) : s.at(22, 2) ? skull(6) : null : null;
      }
      BlockState c = beams(s, Blocks.STRIPPED_DARK_OAK_LOG, Blocks.DARK_OAK_STAIRS, 4, 3);
      if (c == null) {
         c = hang(s, 5, 3, 6, Citadel.HANGING);
      }
      if (c == null) {
         c = hang(s, 13, 3, 6, Citadel.HANGING);
      }
      if (c != null) {
         return c;
      }
      // six desks facing the light, a stool at each, some still with work on them
      int m = s.mu(6);
      if (s.u >= 1 && s.u <= 20 && (m == 1 || m == 2)) {
         if (s.v == 8) {
            return s.h == 1 ? m == 1 ? DESK : TABLE : s.h == 2 ? m == 1 ? lectern(N) : s.u == 8 || s.u == 20 ? cand(Blocks.CANDLE, 2, true) : s.u == 14 ? of(Blocks.FLOWER_POT) : null : null;
         }
         if (s.v == 7 && m == 1) {
            return s.h == 1 && s.u != 13 ? st(Blocks.SPRUCE_STAIRS, N, false) : null;
         }
      }
      if (s.at(14, 6) && s.h == 1) {
         return st(Blocks.SPRUCE_STAIRS, E, false); // the stool from u 13, knocked away
      }
      if (s.v == 0) {
         // the great map: land, water, a road, framed
         if (s.in(4, 12, 0, 0) && s.h >= 2 && s.h <= 7) {
            boolean frame = s.u == 4 || s.u == 12 || s.h == 2 || s.h == 7;
            double land = Math.sin(s.u * 0.9) + Math.cos(s.h * 1.3 + s.u * 0.4);
            return frame ? DESK : land > 0.7 ? of(Blocks.STRIPPED_JUNGLE_WOOD) : land > -0.5 ? of(Blocks.STRIPPED_OAK_WOOD) : of(Blocks.STRIPPED_BIRCH_WOOD);
         }
         return s.in(4, 12, 0, 0) ? s.h == 1 ? barrel(S) : null : s.u >= 13 || s.u >= 1 && s.u <= 3 ? s.h <= 5 ? book(s, 74) : s.h == 6 ? slab(Blocks.DARK_OAK_SLAB, false) : null : null;
      }
      return s.h == 1 && s.in(3, 15, 3, 5) ? of(s.v == 4 ? Blocks.GRAY_CARPET : Blocks.BLACK_CARPET) : null;
   }
}
