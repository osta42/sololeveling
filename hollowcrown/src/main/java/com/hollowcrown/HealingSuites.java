package com.hollowcrown;

import com.hollowcrown.HealingCanvas.Room;

/**
 * Block B of the healing wing, three storeys of six rooms, each 18 by 10: examination rooms, then the recovery suites,
 * then the upper suites, whose patients were not expected to leave. Every front room is also the way to the one behind
 * it: a door at each end (v 4 and 5), and v 3 to 6 kept clear between them. The rear rooms have the west windows
 * (north v 1-2; middle a bay on the lower two floors; south v 3-4 and 9).
 */
final class HealingSuites {
   private static final int[] NONE = {};

   private HealingSuites() {
   }

   static void draw(HealingCanvas c, int k) {
      Room f1 = c.room(36, 47, 18, 10), r1 = c.room(55, 47, 18, 10), f2 = c.room(36, 58, 18, 10), r2 = c.room(55, 58, 18, 10), f3 = c.room(36, 69, 18, 10), r3 = c.room(55, 69, 18, 10);
      switch (k) {
         case 0 -> {
            HealingRooms.walls(c, "polished_andesite", "stripped_spruce_log", "stripped_spruce_log", "spruce_planks", "calcite");
            examination(f1);
            sight(r1);
            bones(f2);
            consulting(r2);
            leeches(f3);
            midwife(r3);
         }
         case 1 -> {
            HealingRooms.walls(c, "dark_oak_planks", "stripped_oak_log", "stripped_dark_oak_log", "dark_oak_planks", "white_terracotta");
            soldier(f1);
            painter(r1);
            gardener(f2);
            scholar(r2);
            family(f3);
            sailor(r3);
         }
         default -> {
            HealingRooms.walls(c, "polished_blackstone", "dark_oak_planks", "polished_blackstone_bricks", "polished_blackstone", "deepslate_bricks", "deepslate_bricks", "deepslate_bricks", "cracked_deepslate_bricks");
            vigil(f1);
            duchess(r1);
            fallen(f2);
            general(r2);
            bound(f3);
            lastRites(r3);
         }
      }
   }

   // ---- ground floor: examination ----

   /** General examination: the great balance on the north wall, a scale stone in the floor, a couch, a chart of the body. */
   private static void examination(Room r) {
      r.floor("smooth_stone");
      r.checker(1, 1, 16, 8, 2, "smooth_stone", "white_terracotta");
      r.ring(4, 1, 12, 8, 0, "polished_andesite");
      r.f(0, 0, 4, 17, 0, 5, "polished_andesite");
      r.rafters(0, 3, "stripped_spruce_log");
      r.f(0, 8, 0, 17, 8, 0, "spruce_stairs n top");
      r.f(0, 8, 9, 17, 8, 9, "spruce_stairs s top");
      r.lining("n", 1, 7, 1, 4, new int[] {14, 15, 16, 17}, "calcite");
      for (int u : new int[] {3, 13}) {
         r.col(u, 0, 1, 7, "stripped_spruce_log");
      }
      // the balance: a post, an arm, a pan each side, one of them down
      r.f(6, 1, 1, 10, 1, 1, "polished_deepslate");
      r.col(8, 1, 2, 6, "waxed_cut_copper");
      r.f(5, 6, 1, 11, 6, 1, "stripped_dark_oak_log x");
      r.s(8, 7, 1, "waxed_chiseled_copper");
      r.col(5, 1, 4, 5, "chain");
      r.s(5, 3, 1, "waxed_copper_trapdoor");
      r.s(11, 5, 1, "chain");
      r.s(11, 4, 1, "waxed_copper_trapdoor");
      r.s(5, 4, 1, "polished_andesite");
      r.f(6, 1, 1, 10, 1, 1, "polished_andesite_slab");
      r.s(8, 1, 1, "polished_andesite");
      // the measuring post by the door
      r.col(2, 1, 1, 4, "stripped_birch_log");
      r.s(2, 5, 1, "birch_slab");
      r.s(3, 3, 1, "birch_trapdoor top");
      // the couch, a screen at its foot
      r.bed(16, 0, "n", "white");
      r.f(14, 1, 0, 14, 3, 1, "white_stained_glass_pane");
      r.f(14, 4, 0, 14, 4, 1, "birch_slab");
      r.s(17, 1, 0, "barrel up");
      r.candle(17, 2, 0, "white", 2);
      // the south wall: a chart of the body in coloured stone, and the press
      r.f(6, 2, 9, 10, 7, 9, "white_terracotta");
      r.f(8, 3, 9, 8, 5, 9, "pink_terracotta");
      r.s(8, 6, 9, "pink_terracotta");
      r.s(7, 5, 9, "pink_terracotta");
      r.s(9, 5, 9, "pink_terracotta");
      r.s(7, 2, 9, "pink_terracotta");
      r.s(9, 2, 9, "pink_terracotta");
      r.s(8, 2, 9, "white_terracotta");
      r.s(8, 5, 9, "red_terracotta");
      r.f(6, 1, 9, 10, 1, 9, "spruce_planks");
      r.s(5, 2, 9, "stripped_spruce_log");
      r.f(5, 1, 9, 5, 7, 9, "stripped_spruce_log");
      r.f(11, 1, 9, 11, 7, 9, "stripped_spruce_log");
      r.table(13, 8, 15, 8, "spruce");
      r.s(13, 2, 8, "brewing_stand has_bottle_0=true");
      r.s(14, 2, 8, "heavy_weighted_pressure_plate");
      r.s(15, 2, 8, "white_candle 3 lit");
      r.f(13, 4, 9, 16, 4, 9, "spruce_trapdoor top");
      r.pot(13, 5, 9);
      r.s(15, 5, 9, "decorated_pot");
      r.s(16, 1, 9, "water_cauldron 3");
      r.chair(2, 9, "s", "spruce");
      r.chair(3, 9, "s", "spruce");
      r.lamp(4, 4, 6);
      r.lamp(12, 5, 6);
   }

   /** The sight room: dark walls, a white board of letters at the far end, a line of marks to stand on, a chair and its frame of lenses. */
   private static void sight(Room r) {
      r.floor("dark_oak_planks");
      r.f(2, 0, 4, 16, 0, 5, "spruce_planks");
      for (int u = 4; u <= 14; u += 2) {
         r.f(u, 0, 4, u, 0, 5, "calcite");
      }
      r.lining("n", 1, 7, 3, 7, new int[] {9, 10, 15, 16}, "stripped_dark_oak_log", "dark_oak_planks", "dark_oak_planks");
      r.lining("s", 1, 7, 0, 0, NONE, "stripped_dark_oak_log", "dark_oak_planks", "dark_oak_planks");
      r.f(0, 8, 0, 17, 9, 9, "dark_oak_planks");
      r.f(1, 8, 1, 16, 8, 8, "dark_oak_slab top");
      r.f(4, 8, 4, 13, 8, 5, "");
      // curtains drawn over the windows
      for (int u : new int[] {9, 10, 15, 16}) {
         r.f(u, 3, 0, u, 6, 0, "blue_wool");
         r.s(u, 7, 0, "dark_oak_planks");
      }
      r.f(17, 1, 1, 17, 7, 2, "blue_wool");
      // the board: smaller and smaller letters
      r.f(17, 1, 3, 17, 7, 7, "white_concrete");
      r.f(17, 1, 3, 17, 1, 7, "dark_oak_planks");
      r.f(17, 7, 3, 17, 7, 7, "dark_oak_planks");
      r.s(17, 6, 5, "black_concrete");
      r.s(16, 5, 4, "polished_blackstone_button face=wall e");
      r.s(16, 5, 6, "polished_blackstone_button face=wall e");
      for (int v = 3; v <= 7; v++) {
         r.s(16, 4, v, v == 5 ? "" : "polished_blackstone_button face=wall e");
         r.s(16, 3, v, "stone_button face=wall e");
      }
      r.f(16, 6, 3, 16, 6, 7, "dark_oak_slab top");
      r.s(16, 5, 3, "end_rod down");
      r.s(16, 5, 7, "end_rod down");
      // the chair and the lens frame
      r.chair(3, 4, "e", "dark_oak");
      r.s(4, 1, 3, "waxed_cut_copper_slab");
      r.s(4, 1, 3, "lightning_rod up");
      r.s(4, 2, 3, "lightning_rod up");
      r.s(4, 3, 3, "glass_pane");
      r.s(5, 1, 2, "dark_oak_fence");
      r.s(5, 2, 2, "cyan_stained_glass_pane");
      r.s(6, 1, 2, "dark_oak_fence");
      r.s(6, 2, 2, "yellow_stained_glass_pane");
      r.s(7, 1, 2, "dark_oak_fence");
      r.s(7, 2, 2, "red_stained_glass_pane");
      // lens grinder's bench on the south side, and his strongbox
      r.table(6, 8, 11, 8, "dark_oak");
      r.s(6, 2, 8, "grindstone face=floor n");
      r.s(8, 2, 8, "glass_pane");
      r.s(9, 2, 8, "white_candle 2 lit");
      r.s(10, 2, 8, "tinted_glass");
      r.f(6, 4, 8, 11, 4, 8, "dark_oak_trapdoor top");
      for (int u = 6; u <= 11; u++) {
         r.s(u, 5, 8, r.p(u, 5, 8) < 45 ? "glass" : r.p(u, 5, 8) < 70 ? "light_blue_stained_glass" : r.p(u, 5, 8) < 85 ? "decorated_pot" : "");
      }
      r.chair(9, 7, "n", "dark_oak");
      r.s(13, 1, 8, "chest n");
      r.s(14, 1, 8, "barrel up");
      r.s(1, 1, 8, "bookshelf");
      r.s(2, 1, 8, "bookshelf");
      r.s(2, 2, 8, "white_candle 1 lit");
      r.hang(4, 5, 6, "lantern hang");
      r.hang(9, 5, 6, "lantern hang");
   }

   /** The bone-setter's: crutches in a rack, plaster in tubs, a strong frame, and the teacher's skeleton on its stand. */
   private static void bones(Room r) {
      r.floor("stone_bricks", "stone_bricks", "polished_andesite", "smooth_stone");
      r.f(0, 0, 3, 17, 0, 6, "spruce_planks");
      r.cove(0, 17, "calcite", "stone_brick", "");
      for (int u = 2; u < 18; u += 5) {
         r.arch(u, 7, "stripped_oak_log", "stripped_oak_log", "oak");
      }
      // the rack
      r.f(3, 1, 0, 7, 1, 0, "spruce_slab");
      r.f(3, 4, 0, 7, 4, 0, "stripped_spruce_log x");
      for (int u = 3; u <= 7; u++) {
         r.f(u, 2, 0, u, 3, 0, u == 6 ? "" : u % 2 == 1 ? "birch_fence" : "oak_fence");
      }
      // the skeleton: hung from a bracket on a plinth
      r.s(10, 1, 0, "polished_deepslate");
      r.s(10, 2, 0, "bone_block y");
      r.s(10, 3, 0, "bone_block x");
      r.s(9, 3, 0, "end_rod w");
      r.s(11, 3, 0, "end_rod e");
      r.s(10, 4, 0, "skeleton_skull rotation=0");
      r.s(10, 5, 0, "chain");
      r.s(10, 6, 0, "stripped_oak_log x");
      r.f(9, 6, 0, 11, 6, 0, "stripped_oak_log x");
      // the bone-setter's own chest, at its feet
      r.s(11, 1, 0, "chest s");
      // plaster tubs and a sack slumped open
      r.s(13, 1, 0, "powder_snow_cauldron 3");
      r.s(14, 1, 0, "water_cauldron 2");
      r.s(15, 1, 0, "white_concrete_powder");
      r.s(16, 1, 0, "calcite");
      r.s(16, 2, 0, "white_carpet");
      r.s(15, 1, 1, "white_carpet");
      r.f(13, 3, 0, 16, 3, 0, "spruce_trapdoor top");
      r.s(13, 4, 0, "white_wool");
      r.s(14, 4, 0, "decorated_pot");
      r.s(16, 4, 0, "white_wool");
      // the setting table and its frame: a pulley over each end
      r.f(5, 1, 8, 9, 1, 8, "spruce_planks");
      r.f(6, 2, 8, 8, 2, 8, "white_carpet");
      for (int u : new int[] {4, 10}) {
         r.col(u, 8, 1, 4, "stripped_oak_log");
         r.s(u, 5, 8, "stripped_oak_log x");
      }
      r.f(5, 5, 8, 9, 5, 8, "stripped_oak_log x");
      r.s(5, 4, 8, "chain");
      r.s(9, 4, 8, "chain");
      r.s(5, 3, 8, "tripwire_hook s");
      r.s(5, 3, 8, "iron_bars");
      r.s(9, 3, 8, "chain");
      r.f(5, 3, 9, 9, 4, 9, "brown_terracotta");
      r.s(12, 1, 9, "barrel n");
      r.s(13, 1, 9, "barrel n");
      r.s(12, 2, 9, "stripped_birch_log x");
      r.s(13, 2, 9, "stripped_birch_log x");
      r.s(12, 3, 9, "birch_slab");
      r.s(15, 1, 9, "smithing_table");
      r.s(16, 1, 9, "fletching_table");
      r.s(16, 2, 9, "white_candle 2 lit");
      r.chair(2, 9, "s", "oak");
      r.lamp(7, 6, 6);
      r.lamp(12, 3, 6);
   }

   /** The physician's consulting room: books, a carpet, a great desk before the sunny bay, a sofa for bad news. */
   private static void consulting(Room r) {
      for (int u = 0; u < 18; u++) {
         for (int v = 0; v < 10; v++) {
            r.s(u, 0, v, (u + v) % 4 < 2 ? "spruce_planks" : "dark_oak_planks");
         }
      }
      r.rafters(1, 5, "dark_oak_log");
      r.f(0, 9, 4, 17, 9, 5, "dark_oak_planks");
      r.f(0, 8, 0, 17, 8, 0, "dark_oak_stairs n top");
      r.f(0, 8, 9, 17, 8, 9, "dark_oak_stairs s top");
      // books both sides of a hearth, on the south wall
      r.books(1, 1, 9, 13, 5, 9, 88);
      r.f(1, 6, 9, 13, 6, 9, "dark_oak_slab");
      for (int u : new int[] {1, 4, 10, 13}) {
         r.col(u, 9, 1, 6, "stripped_dark_oak_log");
      }
      r.hearth(7, "s", "deepslate_bricks", "deepslate_brick", "dark_oak", "campfire");
      r.candle(6, 5, 8, "", 2);
      r.s(8, 5, 8, "decorated_pot");
      // the desk faces the door, the light of the bay behind it
      r.f(14, 1, 2, 14, 1, 6, "dark_oak_planks");
      r.s(15, 1, 2, "dark_oak_planks");
      r.s(15, 1, 6, "dark_oak_planks");
      r.s(14, 2, 3, "lectern w");
      r.s(14, 2, 5, "white_candle 3 lit");
      r.s(14, 2, 2, "potted_fern");
      r.s(14, 2, 6, "decorated_pot");
      r.chair(16, 4, "w", "dark_oak");
      r.chair(12, 3, "e", "spruce");
      r.chair(12, 5, "e", "spruce");
      // the sofa on the north wall under a tapestry, plants at both ends
      r.s(5, 1, 0, "dark_oak_stairs n");
      r.s(6, 1, 0, "dark_oak_stairs n");
      r.s(7, 1, 0, "dark_oak_stairs n");
      r.s(4, 1, 0, "dark_oak_planks");
      r.s(8, 1, 0, "dark_oak_planks");
      r.pot(4, 2, 0);
      r.pot(8, 2, 0);
      r.f(5, 3, 0, 7, 6, 0, "green_wool");
      r.f(6, 3, 0, 6, 6, 0, "lime_terracotta");
      r.f(4, 7, 0, 8, 7, 0, "stripped_dark_oak_log x");
      r.f(11, 1, 0, 13, 1, 0, "cartography_table", "dark_oak_planks");
      r.f(11, 2, 0, 13, 3, 0, "chiseled_bookshelf s", "bookshelf", "bookshelf");
      r.f(11, 4, 0, 13, 4, 0, "dark_oak_slab");
      r.rug(3, 2, 11, 7, "green", "gray");
      r.hang(6, 4, 7, "lantern hang");
      r.hang(12, 4, 7, "lantern hang");
   }

   /** The leech room. Tanks of dark water set in the wall, two reclining chairs with a basin at each, everything rinsed and never quite clean. */
   private static void leeches(Room r) {
      r.floor("polished_deepslate", "polished_deepslate", "deepslate_tiles");
      r.f(0, 0, 3, 17, 0, 6, "smooth_stone", "polished_andesite");
      r.f(0, 8, 0, 17, 9, 2, "tuff_bricks");
      r.f(0, 8, 7, 17, 9, 9, "tuff_bricks");
      r.f(0, 8, 3, 17, 8, 3, "tuff_brick_stairs n top");
      r.f(0, 8, 6, 17, 8, 6, "tuff_brick_stairs s top");
      // three tanks in a stone frame along the north wall
      r.f(2, 1, 0, 15, 5, 1, "tuff_bricks");
      for (int a : new int[] {3, 8, 12}) {
         int e = a == 3 ? 3 : 2;
         r.f(a, 2, 0, a + e, 3, 0, "water");
         r.f(a, 2, 1, a + e, 3, 1, "light_gray_stained_glass");
         r.f(a, 4, 0, a + e, 4, 0, "");
         r.f(a, 4, 1, a + e, 4, 1, "iron_trapdoor");
         r.s(a + 1, 2, 0, "kelp_plant");
         r.s(a + 1, 3, 0, "kelp 25");
         r.s(a + e, 2, 0, "seagrass");
      }
      r.f(2, 6, 0, 15, 6, 1, "polished_andesite_slab");
      r.s(5, 6, 1, "polished_andesite");
      r.s(5, 7, 1, "decorated_pot");
      r.s(10, 6, 1, "polished_andesite");
      r.s(10, 7, 1, "white_candle 3 lit");
      // the chairs, a drain under each
      for (int u : new int[] {4, 11}) {
         r.s(u, 1, 8, "quartz_stairs e");
         r.s(u + 1, 1, 8, "quartz_slab");
         r.s(u + 2, 1, 8, "cauldron");
         r.s(u, 1, 9, "polished_andesite");
         r.s(u, 2, 9, "red_candle 1");
         r.s(u + 1, 0, 7, "waxed_oxidized_copper_grate");
         r.s(u + 1, 3, 9, "spruce_trapdoor top");
         r.s(u + 2, 3, 9, "spruce_trapdoor top");
         r.s(u + 1, 4, 9, "brewing_stand has_bottle_0=true has_bottle_1=true");
         r.s(u + 2, 4, 9, "glass");
      }
      r.s(6, 1, 8, "water_cauldron 1");
      r.f(8, 1, 9, 9, 1, 9, "polished_andesite");
      r.s(8, 2, 9, "red_stained_glass");
      r.s(9, 2, 9, "white_carpet");
      r.f(15, 1, 9, 16, 1, 9, "white_wool", "light_gray_wool");
      r.s(16, 1, 0, "barrel up");
      r.s(16, 1, 0, "polished_deepslate_wall");
      r.lamp(5, 5, 6);
      r.lamp(12, 4, 6);
      r.s(1, 1, 9, "composter 7");
      // round the end of the tanks, where the keeper of the leeches had his locker
      r.s(17, 1, 0, "chest s");
   }

   /** The midwife's room: the warmest in the wing. A hearth, a painted sky, two cradles, a rocking chair. */
   private static void midwife(Room r) {
      r.floor("oak_planks", "oak_planks", "stripped_oak_log x");
      r.lining("n", 1, 7, 0, 0, NONE, "white_terracotta");
      r.f(0, 1, 0, 17, 2, 0, "oak_planks");
      r.f(0, 3, 0, 17, 3, 0, "stripped_oak_log x");
      // the painted sky: blue boards with a few pale stars
      r.f(0, 9, 0, 17, 9, 9, "blue_terracotta");
      for (int u = 0; u < 18; u++) {
         for (int v = 0; v < 10; v++) {
            if (r.p(u, 9, v) < 9) {
               r.s(u, 9, v, "calcite");
            }
         }
      }
      r.f(0, 8, 0, 17, 8, 0, "oak_stairs n top");
      r.f(0, 8, 9, 17, 8, 9, "oak_stairs s top");
      for (int u : new int[] {5, 12}) {
         r.f(u, 9, 0, u, 9, 9, "stripped_oak_log z");
      }
      r.hearth(5, "n", "bricks", "brick", "oak", "campfire");
      r.s(4, 5, 1, "potted_oxeye_daisy");
      r.candle(6, 5, 1, "yellow", 3);
      r.f(5, 6, 1, 5, 6, 1, "");
      // the bed, broad, curtained on one side; a washstand
      r.bed(15, 1, "n", "yellow");
      r.bed(14, 1, "n", "yellow");
      r.s(13, 1, 1, "barrel up");
      r.candle(13, 2, 1, "", 2);
      r.s(16, 1, 1, "oak_planks");
      r.s(16, 2, 1, "potted_allium");
      r.f(13, 5, 1, 16, 5, 1, "oak_stairs n top");
      r.s(14, 4, 1, "yellow_wall_banner s");
      r.s(15, 4, 1, "yellow_wall_banner s");
      // two cradles by the window
      for (int v : new int[] {6, 8}) {
         r.s(15, 1, v, "oak_slab");
         r.s(16, 1, v, "oak_stairs w");
         r.s(14, 1, v, "oak_trapdoor open e");
         r.s(15, 1, v, "white_wool");
         r.s(15, 2, v, v == 6 ? "yellow_carpet" : "light_blue_carpet");
      }
      // the rocking chair, the basket, the row of small shelves
      r.chair(8, 2, "w", "oak");
      r.s(9, 1, 1, "composter 7");
      r.s(9, 2, 1, "yellow_carpet");
      r.f(5, 1, 9, 11, 1, 9, "oak_planks", "oak_planks", "barrel n");
      r.f(5, 2, 9, 11, 2, 9, "oak_slab");
      r.f(5, 4, 9, 11, 4, 9, "oak_trapdoor top");
      for (int u = 5; u <= 11; u++) {
         int q = r.p(u, 5, 9);
         r.s(u, 5, 9, q < 25 ? "white_wool" : q < 45 ? "yellow_wool" : q < 60 ? "potted_oxeye_daisy" : q < 75 ? "decorated_pot" : "");
      }
      r.s(3, 1, 9, "water_cauldron 3");
      r.s(2, 1, 9, "oak_planks");
      r.s(2, 2, 9, "white_wool");
      r.rug(4, 3, 10, 6, "yellow", "white");
      r.hang(9, 5, 7, "lantern hang");
   }

   // ---- first floor: the recovery suites, each as its last patient left it ----

   /** A soldier learning to stand again: rails to walk between, a straw man, his kit squared away. */
   private static void soldier(Room r) {
      r.floor("spruce_planks");
      r.f(3, 0, 1, 13, 0, 1, "stripped_spruce_log x");
      r.rafters(1, 4, "dark_oak_log");
      // the walking rails
      for (int u = 4; u <= 12; u++) {
         r.s(u, 1, 0, u % 4 == 0 ? "dark_oak_fence" : "");
      }
      for (int u = 3; u <= 11; u++) {
         r.s(u, 1, 8, u == 3 || u == 7 || u == 11 ? "spruce_fence" : "");
         r.s(u, 2, 8, "spruce_trapdoor");
      }
      r.f(3, 3, 9, 12, 5, 9, "brown_terracotta");
      // his last campaign, painted on the boards: a river, two woods, the road, the place it ended
      for (int u = 3; u <= 12; u++) {
         r.s(u, u < 6 ? 3 : u < 10 ? 4 : 5, 9, "cyan_terracotta");
      }
      r.f(4, 5, 9, 5, 5, 9, "green_terracotta");
      r.f(8, 3, 9, 9, 3, 9, "green_terracotta");
      r.s(6, 5, 9, "yellow_terracotta");
      r.s(7, 5, 9, "yellow_terracotta");
      r.s(11, 4, 9, "red_terracotta");
      r.s(11, 3, 9, "yellow_terracotta");
      r.f(3, 6, 9, 12, 6, 9, "dark_oak_slab");
      // the bunk, made to be inspected
      r.f(4, 1, 0, 12, 1, 0, "");
      r.bed(5, 0, "e", "gray");
      r.s(4, 1, 0, "barrel s");
      r.s(4, 2, 0, "white_candle 1 lit");
      r.f(4, 4, 0, 7, 4, 0, "spruce_trapdoor top");
      r.s(5, 5, 0, "decorated_pot");
      r.s(6, 5, 0, "gray_wool");
      r.s(9, 1, 0, "stripped_spruce_log");
      r.f(9, 2, 0, 12, 4, 0, "red_terracotta");
      r.f(9, 1, 0, 12, 1, 0, "smithing_table", "dark_oak_planks", "fletching_table");
      r.f(9, 5, 0, 12, 5, 0, "dark_oak_slab");
      r.s(10, 3, 1, "tripwire_hook s");
      r.s(10, 2, 1, "");
      r.s(11, 3, 1, "tripwire_hook s");
      r.s(9, 3, 1, "red_wall_banner s");
      r.s(12, 3, 1, "red_wall_banner s");
      // the straw man in the corner
      r.s(15, 1, 1, "dark_oak_fence");
      r.s(15, 2, 1, "hay_block y");
      r.s(15, 3, 1, "carved_pumpkin s");
      r.s(14, 2, 1, "end_rod w");
      r.s(14, 2, 1, "spruce_trapdoor open w");
      r.s(16, 2, 1, "spruce_trapdoor open e");
      r.s(15, 1, 8, "hay_block x");
      r.s(16, 1, 8, "hay_block z");
      r.s(16, 2, 8, "hay_block x");
      // his war chest, behind the bales
      r.s(16, 1, 9, "chest w");
      r.s(14, 1, 9, "barrel n");
      r.s(13, 1, 9, "grindstone face=floor n");
      r.hang(5, 4, 6, "lantern hang");
      r.hang(13, 5, 6, "lantern hang");
   }

   /** The painter: pale north light, canvases against every wall, the last one still on the easel. */
   private static void painter(Room r) {
      r.floor("birch_planks", "birch_planks", "stripped_birch_log x");
      for (int i = 0; i < 34; i++) {
         int u = Palace.hash(i, 1, 77) % 14 + 2, v = Palace.hash(i, 2, 77) % 8 + 1;
         r.s(u, 0, v, new String[] {"light_blue_terracotta", "white_terracotta", "orange_terracotta", "birch_planks", "birch_planks", "yellow_terracotta"}[i % 6]);
      }
      r.cove(0, 17, "calcite", "birch", "calcite");
      for (int u = 5; u < 18; u += 6) {
         r.f(u, 9, 1, u, 9, 8, "stripped_birch_log z");
      }
      r.lining("n", 1, 7, 3, 7, new int[] {9, 10, 15, 16}, "calcite");
      // tried on the wall between the windows: a sea, and a face never finished
      r.f(4, 3, 0, 7, 6, 0, "stripped_birch_log y");
      r.f(5, 5, 0, 6, 5, 0, "light_blue_terracotta");
      r.s(5, 4, 0, "cyan_terracotta");
      r.s(6, 4, 0, "blue_terracotta");
      r.f(12, 4, 0, 13, 5, 0, "white_terracotta");
      r.s(12, 5, 0, "pink_terracotta");
      // the easel, its picture turned to the window: the courtyard in summer
      r.s(9, 1, 5, "spruce_fence");
      r.s(9, 2, 4, "light_blue_terracotta");
      r.s(9, 2, 5, "green_terracotta");
      r.s(9, 3, 4, "light_blue_terracotta");
      r.s(9, 3, 5, "light_blue_terracotta");
      r.s(9, 2, 6, "yellow_terracotta");
      r.s(9, 3, 6, "white_terracotta");
      r.s(9, 1, 4, "spruce_fence");
      r.s(9, 1, 6, "spruce_fence");
      r.s(12, 1, 5, "spruce_stairs w");
      r.s(11, 1, 7, "barrel up");
      r.s(11, 2, 7, "decorated_pot");
      // finished ones on the south wall, in frames
      int[][] art = {{1, 4}, {6, 9}, {11, 15}};
      String[][] paint = {{"orange_terracotta", "red_terracotta", "yellow_terracotta"}, {"cyan_terracotta", "light_blue_terracotta", "blue_terracotta"}, {"green_terracotta", "lime_terracotta", "light_blue_terracotta"}};
      for (int i = 0; i < 3; i++) {
         r.f(art[i][0], 2, 9, art[i][1], 6, 9, "dark_oak_planks");
         for (int h = 3; h <= 5; h++) {
            r.f(art[i][0] + 1, h, 9, art[i][1] - 1, h, 9, paint[i][5 - h]);
         }
      }
      // others stacked with their faces to the wall
      for (int u : new int[] {3, 4, 6}) {
         r.s(u, 1, 8, "spruce_trapdoor open n");
         r.s(u, 2, 8, u == 4 ? "" : "spruce_trapdoor open n");
      }
      r.bed(3, 1, "n", "orange");
      r.s(4, 1, 1, "birch_planks");
      r.s(4, 2, 1, "potted_oxeye_daisy");
      r.s(4, 1, 0, "birch_planks");
      r.s(2, 1, 1, "white_wool");
      r.table(12, 1, 15, 1, "birch");
      r.s(12, 2, 1, "red_candle 2");
      r.s(13, 2, 1, "yellow_candle 3");
      r.s(14, 2, 1, "blue_candle 1");
      r.s(15, 2, 1, "potted_cornflower");
      r.s(16, 1, 8, "loom w");
      r.s(16, 1, 7, "white_wool");
      r.s(16, 2, 8, "white_carpet");
      r.hang(7, 4, 7, "lantern hang");
      r.lamp(13, 5, 7);
   }

   /** The gardener asked for one plant. The path between the doors is all that is left of the floor. */
   private static void gardener(Room r) {
      r.floor("moss_block", "moss_block", "rooted_dirt", "spruce_planks", "coarse_dirt");
      r.f(0, 0, 3, 17, 0, 6, "spruce_planks", "spruce_planks", "spruce_planks", "moss_block");
      r.rafters(0, 4, "stripped_oak_log");
      // beds of earth in timber along both walls, stepped up at the back
      for (int v : new int[] {0, 1, 8, 9}) {
         for (int u = 2; u <= 15; u++) {
            boolean back = v == 0 || v == 9;
            r.s(u, 1, v, u == 2 || u == 15 || !back && r.p(u, 1, v) < 35 ? "stripped_spruce_log x" : "rooted_dirt");
            if (back) {
               r.s(u, 1, v, "stripped_spruce_log x");
               r.s(u, 2, v, "grass_block");
            } else {
               r.s(u, 1, v, "grass_block");
            }
            int q = r.p(u, 3, v), top = back ? 3 : 2;
            r.s(u, top, v, q < 18 ? "fern" : q < 32 ? "azalea" : q < 42 ? "flowering_azalea" : q < 52 ? "cornflower" : q < 60 ? "allium" : q < 66 ? "oxeye_daisy" : q < 74 ? "lily_of_the_valley" : q < 84 ? "short_grass" : "");
         }
      }
      // his bed is still in there
      r.f(7, 1, 0, 9, 4, 1, "");
      r.bed(8, 0, "n", "green");
      r.s(7, 1, 0, "barrel up");
      r.s(7, 2, 0, "potted_fern");
      r.s(9, 1, 0, "azalea_leaves persistent=true");
      r.s(9, 2, 0, "flowering_azalea_leaves persistent=true");
      r.f(6, 1, 0, 6, 3, 0, "azalea_leaves persistent=true");
      r.f(10, 1, 0, 10, 2, 0, "azalea_leaves persistent=true");
      // a small tree has found the beam
      r.col(13, 8, 2, 8, "oak_log");
      r.s(12, 5, 8, "oak_log x");
      // and behind its trunk, half dug in, what the gardener planted there: the hole shows only on the way back
      r.s(13, 2, 9, "chest w");
      r.f(14, 2, 9, 14, 3, 9, "");
      r.s(13, 3, 9, "");
      for (int u = 10; u <= 16; u++) {
         for (int v = 5; v <= 9; v++) {
            for (int h = 6; h <= 9; h++) {
               double q = Math.hypot(Math.hypot(u - 13, (v - 8) * 1.1), (h - 8) * 1.4);
               if (q < 3.1 && r.p(u, h, v) < 82) {
                  r.add(u, h, v, r.p(u, h, v) < 20 ? "flowering_azalea_leaves persistent=true" : "azalea_leaves persistent=true");
               }
            }
         }
      }
      for (int u = 1; u < 17; u++) {
         for (int v = 1; v < 9; v++) {
            if (r.p(u, 8, v) < 13 && r.at(u, 8, v) == null) {
               r.s(u, 8, v, "hanging_roots");
               if (u % 4 != 0) {
                  r.s(u, 8, v, "");
               }
            }
         }
      }
      for (int u : new int[] {4, 12}) {
         r.col(u, 2, 7, 8, "cave_vines_plant");
         r.s(u, 6, 2, "cave_vines 25 berries=true");
      }
      r.col(8, 7, 8, 8, "cave_vines 25");
      for (int u = 0; u < 18; u++) {
         for (int h = 4; h <= 7; h++) {
            if (r.p(u, h, 20) < 34) {
               r.add(u, h, 0, "vine north=true");
            }
            if (r.p(u, h, 21) < 34) {
               r.add(u, h, 9, "vine south=true");
            }
         }
      }
      r.s(1, 1, 8, "composter 8");
      r.s(16, 1, 1, "water_cauldron 2");
      r.s(16, 1, 8, "flower_pot");
      r.hang(8, 4, 6, "lantern hang");
   }

   /** The scholar in the bay room: books in drifts and towers, a low wall of them round the bed, a clear floor kept for pacing. */
   private static void scholar(Room r) {
      r.floor("dark_oak_planks", "dark_oak_planks", "spruce_planks");
      r.rafters(3, 6, "dark_oak_log");
      r.f(0, 9, 1, 17, 9, 1, "dark_oak_log x");
      r.f(0, 9, 8, 17, 9, 8, "dark_oak_log x");
      r.books(0, 1, 0, 9, 6, 0, 90);
      r.f(0, 7, 0, 9, 7, 0, "dark_oak_slab");
      for (int u : new int[] {0, 5, 9}) {
         r.col(u, 0, 1, 7, "stripped_dark_oak_log");
      }
      r.col(7, 1, 1, 6, "ladder s");
      // the wall round the bed
      r.bed(13, 0, "n", "brown");
      for (int u = 11; u <= 15; u++) {
         r.f(u, 1, 2, u, u == 12 ? 1 : 2, 2, "bookshelf");
      }
      r.s(13, 1, 2, "");
      r.s(13, 2, 2, "");
      r.f(11, 1, 0, 11, 3, 1, "bookshelf");
      r.s(15, 1, 1, "bookshelf");
      r.s(15, 1, 0, "bookshelf");
      r.s(15, 2, 0, "white_candle 3 lit");
      r.s(12, 1, 0, "spruce_slab top");
      r.s(12, 2, 0, "white_candle 1 lit");
      // towers of them on the south side, and one that fell
      int[][] pile = {{2, 9, 3}, {3, 9, 5}, {4, 9, 2}, {6, 9, 4}, {7, 9, 1}, {5, 8, 1}, {2, 8, 1}, {15, 9, 3}, {16, 9, 5}, {16, 8, 2}};
      for (int[] t : pile) {
         r.f(t[0], 1, t[1], t[0], t[2], t[1], "bookshelf");
         r.add(t[0], t[2] + 1, t[1], r.p(t[0], 9, t[1]) < 50 ? "spruce_trapdoor" : "brown_carpet");
      }
      // the desk, and the diagram he was drawing on the boards
      r.table(9, 8, 12, 8, "dark_oak");
      r.s(9, 2, 8, "lectern n");
      r.s(11, 2, 8, "white_candle 2 lit");
      r.s(12, 2, 8, "heavy_weighted_pressure_plate");
      r.chair(10, 7, "n", "dark_oak");
      for (int u = 3; u <= 10; u++) {
         for (int v = 1; v <= 7; v++) {
            double q = Math.hypot(u - 6.5, v - 4.5);
            if (Math.abs(q - 3) < 0.45) {
               r.s(u, 0, v, "calcite");
            }
         }
      }
      r.s(6, 0, 4, "calcite");
      r.s(7, 0, 5, "calcite");
      r.hang(7, 4, 7, "lantern hang");
      r.hang(14, 5, 7, "lantern hang");
   }

   /** A family stayed with their child: a big bed and a small one, a table laid for four, the hearth banked. */
   private static void family(Room r) {
      r.floor("oak_planks", "oak_planks", "oak_planks", "spruce_planks");
      r.rafters(2, 4, "stripped_dark_oak_log");
      r.f(0, 8, 0, 17, 8, 0, "dark_oak_slab top");
      r.f(0, 8, 9, 17, 8, 9, "dark_oak_slab top");
      r.hearth(5, "n", "cobblestone", "cobblestone", "spruce", "campfire");
      r.s(4, 5, 1, "decorated_pot");
      r.candle(6, 5, 1, "red", 2);
      r.s(5, 6, 1, "red_wall_banner s");
      r.bed(12, 0, "n", "red");
      r.bed(13, 0, "n", "red");
      r.bed(16, 0, "n", "light_blue");
      r.s(14, 1, 0, "chest s");
      r.s(11, 1, 0, "barrel up");
      r.candle(11, 2, 0, "", 2);
      r.s(15, 1, 0, "oak_planks");
      r.s(15, 2, 0, "potted_cornflower");
      r.f(11, 4, 0, 14, 4, 0, "spruce_trapdoor top");
      r.pot(12, 5, 0);
      r.s(14, 5, 0, "red_wool");
      // the table: four places, one bowl still full, one chair on its side
      r.table(5, 8, 8, 8, "spruce");
      r.s(5, 2, 8, "heavy_weighted_pressure_plate");
      r.s(6, 2, 8, "cake bites=3");
      r.s(7, 2, 8, "white_candle 3 lit");
      r.s(8, 2, 8, "heavy_weighted_pressure_plate");
      r.f(5, 1, 9, 8, 1, 9, "spruce_stairs s");
      r.s(9, 1, 8, "spruce_stairs w");
      r.s(4, 1, 8, "spruce_stairs e");
      r.s(7, 1, 7, "spruce_trapdoor open n");
      // toys: a wall of blocks, a wooden horse
      r.s(13, 1, 8, "yellow_wool");
      r.s(14, 1, 8, "light_blue_wool");
      r.s(13, 2, 8, "red_wool");
      r.s(13, 1, 9, "red_wool");
      r.s(16, 1, 8, "oak_fence");
      r.s(16, 2, 8, "stripped_oak_log x");
      r.s(16, 1, 9, "note_block");
      r.f(11, 3, 9, 15, 4, 9, "yellow_terracotta", "white_terracotta", "light_blue_terracotta");
      r.f(1, 1, 9, 2, 3, 9, "spruce_planks", "barrel n");
      r.s(1, 4, 9, "spruce_slab");
      r.s(2, 4, 9, "spruce_slab");
      r.rug(3, 2, 10, 6, "red", "brown");
      r.rug(12, 2, 16, 6, "light_blue", "white");
      r.hang(7, 5, 6, "lantern hang");
      r.hang(14, 4, 7, "lantern hang");
   }

   /** The old sailor's room, and the leak he complained of: a hammock, a half-built hull, green water creeping along the boards. */
   private static void sailor(Room r) {
      r.floor("spruce_planks", "stripped_spruce_log x");
      r.f(9, 0, 6, 17, 0, 9, "spruce_planks", "moss_block", "warped_planks", "dark_prismarine", "stripped_spruce_log x");
      // ship's ribs: timbers curving up both walls to a keel beam
      for (int u = 1; u < 18; u += 4) {
         r.arch(u, 1, "stripped_dark_oak_log", "stripped_dark_oak_log", "dark_oak");
      }
      r.f(0, 9, 4, 17, 9, 5, "dark_oak_log x");
      for (int v : new int[] {0, 9}) {
         for (int u = 0; u < 18; u++) {
            if (u % 4 != 1) {
               r.s(u, 1, v, "spruce_planks");
               r.s(u, 2, v, "spruce_slab");
            }
         }
      }
      // the hammock between two ribs
      r.s(5, 3, 1, "tripwire_hook s");
      r.s(6, 3, 1, "oak_fence");
      r.s(5, 3, 1, "oak_fence");
      r.s(9, 3, 1, "oak_fence");
      r.s(8, 3, 1, "oak_fence");
      r.s(6, 3, 1, "white_carpet");
      r.f(6, 2, 1, 8, 2, 1, "white_wool");
      r.s(7, 2, 1, "white_carpet");
      r.f(6, 2, 1, 8, 2, 1, "birch_trapdoor top");
      r.f(6, 3, 1, 8, 3, 1, "light_gray_carpet");
      r.s(6, 3, 1, "blue_carpet");
      // the hull on its stocks
      r.f(6, 1, 7, 6, 1, 7, "spruce_fence");
      r.s(10, 1, 7, "spruce_fence");
      r.f(6, 2, 7, 10, 2, 7, "stripped_oak_log x");
      r.s(5, 2, 7, "oak_stairs w top");
      r.s(11, 2, 7, "oak_stairs e top");
      r.f(6, 3, 7, 10, 3, 7, "oak_slab");
      r.col(8, 7, 3, 5, "oak_fence");
      r.s(8, 6, 7, "white_wall_banner s");
      r.s(8, 6, 7, "");
      r.f(8, 4, 6, 8, 5, 6, "");
      r.s(9, 4, 7, "white_wool");
      r.s(9, 5, 7, "white_wool");
      // the leak: water standing in the corner, weed, a tide line; the sea chest set up on barrels out of the wet
      r.s(15, 1, 8, "moss_carpet");
      r.s(16, 1, 7, "moss_carpet");
      r.s(14, 1, 7, "moss_carpet");
      r.s(16, 1, 8, "water_cauldron 3");
      r.s(16, 8, 8, "hanging_roots");
      r.f(14, 3, 9, 16, 7, 9, "mossy_stone_bricks", "mossy_cobblestone", "prismarine", "stone_bricks");
      r.s(14, 3, 9, "vine south=true");
      r.s(15, 1, 1, "barrel up");
      r.s(14, 1, 1, "barrel up");
      r.s(15, 2, 1, "chest s");
      r.s(14, 2, 1, "lantern");
      r.s(16, 1, 1, "decorated_pot");
      r.s(3, 1, 8, "cartography_table");
      r.s(2, 1, 8, "spruce_slab top");
      r.s(2, 2, 8, "white_candle 2 lit");
      r.s(3, 2, 8, "lectern n");
      r.s(3, 2, 8, "heavy_weighted_pressure_plate");
      r.rug(3, 3, 8, 5, "blue", "light_gray");
      r.hang(7, 4, 6, "lantern hang");
      r.hang(14, 4, 6, "soul_lantern hang");
   }

   // ---- second floor: the upper suites ----

   /** The watch before the great lady's door: two rows of chairs turned to it, black drapes, wreaths, one lamp. */
   private static void vigil(Room r) {
      r.floor("polished_blackstone");
      r.checker(1, 1, 16, 8, 1, "polished_blackstone", "polished_deepslate");
      r.cove(0, 17, "polished_blackstone_bricks", "polished_blackstone_brick", "dark_oak_planks");
      for (int u : new int[] {2, 7, 12}) {
         r.arch(u, 1, "polished_blackstone_bricks", "polished_blackstone_bricks", "polished_blackstone_brick");
      }
      for (int a : new int[] {3, 8, 13}) {
         r.f(a, 3, 0, a + 3, 7, 0, "gray_wool");
         r.f(a, 3, 9, a + 3, 7, 9, "gray_wool");
         r.f(a, 7, 0, a + 3, 7, 0, "black_wool");
         r.f(a, 7, 9, a + 3, 7, 9, "black_wool");
         r.f(a, 1, 0, a + 3, 2, 0, "dark_oak_planks");
         r.f(a, 1, 9, a + 3, 2, 9, "dark_oak_planks");
      }
      for (int u : new int[] {4, 5, 9, 10, 14}) {
         r.chair(u, 1, "e", "dark_oak");
         r.chair(u, 8, "e", "dark_oak");
      }
      r.s(10, 1, 8, "");
      r.s(10, 1, 7, "dark_oak_trapdoor open n");
      // the door itself: gold in the stone, flowers laid either side
      r.f(17, 1, 1, 17, 6, 3, "polished_blackstone_bricks");
      r.f(17, 1, 6, 17, 6, 8, "polished_blackstone_bricks");
      r.f(17, 6, 1, 17, 6, 8, "gilded_blackstone", "polished_blackstone_bricks", "gilded_blackstone");
      r.f(17, 5, 4, 17, 5, 5, "chiseled_polished_blackstone");
      for (int v : new int[] {2, 7}) {
         r.s(16, 1, v, "polished_blackstone");
         r.s(16, 2, v, v == 2 ? "potted_wither_rose" : "potted_dead_bush");
         r.s(16, 1, v == 2 ? 1 : 8, "potted_white_tulip");
         r.s(17, 4, v, "chiseled_polished_blackstone");
      }
      r.s(15, 1, 2, "white_candle 3 lit");
      r.s(15, 1, 7, "white_candle 2 lit");
      r.rug(0, 4, 16, 5, "black", "black");
      r.hang(4, 4, 6, "lantern hang");
      r.hang(10, 5, 6, "lantern hang");
      r.hang(15, 4, 6, "lantern hang");
      r.s(1, 1, 1, "soul_lantern");
      r.glow(7, 5, 2, 11);
      r.glow(7, 5, 7, 11);
      r.glow(13, 4, 3, 11);
   }

   /** Her chamber, kept as it was: pale walls, gold, a canopied bed on a step, not a thing out of place. */
   private static void duchess(Room r) {
      r.floor("dark_oak_planks");
      for (int u = 0; u < 18; u++) {
         for (int v = 0; v < 10; v++) {
            r.s(u, 0, v, (u / 2 + v / 2) % 2 == 0 ? "birch_planks" : "dark_oak_planks");
         }
      }
      r.lining("n", 1, 8, 3, 7, new int[] {9, 10, 15, 16}, "smooth_quartz");
      r.lining("s", 1, 8, 0, 0, NONE, "smooth_quartz");
      r.lining("e", 1, 8, 1, 5, new int[] {3, 4, 5, 6}, "smooth_quartz");
      for (int u : new int[] {0, 4, 8, 11, 14, 17}) {
         r.col(u, 0, 1, 8, "quartz_pillar");
         r.col(u, 9, 1, 8, "quartz_pillar");
      }
      for (int v : new int[] {0, 9}) {
         for (int a : new int[] {1, 5, 12}) {
            r.f(a, 3, v, a + (a == 12 ? 1 : 2), 6, v, a == 12 && v == 0 ? "smooth_quartz" : "blue_terracotta", a == 12 && v == 0 ? "smooth_quartz" : "light_blue_terracotta");
         }
      }
      // a coffered ceiling, white with gold bosses
      for (int u = 0; u < 18; u++) {
         for (int v = 0; v < 10; v++) {
            boolean beam = u % 4 == 0 || u == 17 || v % 3 == 0;
            r.s(u, 9, v, beam ? (u % 4 == 0 && v % 3 == 0 ? "gold_block" : "smooth_quartz") : "");
         }
      }
      r.f(0, 8, 1, 17, 8, 1, "quartz_stairs n top");
      r.f(0, 8, 8, 17, 8, 8, "quartz_stairs s top");
      // the bed on its step against the south wall, four posts, blue hangings
      r.f(8, 1, 6, 12, 1, 8, "quartz_slab");
      r.f(8, 1, 7, 12, 1, 8, "smooth_quartz");
      r.s(9, 2, 8, "blue_bed s part=head");
      r.s(9, 2, 7, "blue_bed s part=foot");
      r.s(10, 2, 8, "blue_bed s part=head");
      r.s(10, 2, 7, "blue_bed s part=foot");
      r.s(11, 2, 8, "smooth_quartz");
      r.s(11, 3, 8, "white_candle 4 lit");
      for (int u : new int[] {8, 12}) {
         for (int v : new int[] {7, 8}) {
            r.col(u, v, 2, 5, v == 7 ? "birch_fence" : "blue_stained_glass_pane");
         }
      }
      r.f(8, 6, 7, 12, 6, 8, "blue_wool");
      r.f(8, 6, 7, 12, 6, 7, "blue_wool", "gold_block", "blue_wool");
      r.f(8, 7, 7, 12, 7, 8, "quartz_slab");
      r.f(8, 7, 9, 12, 7, 9, "smooth_quartz");
      // hearth, cold and swept; a dressing table and mirror; the window seat
      r.hearth(6, "n", "smooth_quartz", "quartz", "smooth_quartz", "");
      r.s(7, 1, 0, "");
      r.s(5, 5, 1, "potted_white_tulip");
      r.s(7, 5, 1, "potted_white_tulip");
      r.s(6, 5, 1, "lantern");
      r.f(12, 1, 1, 13, 1, 1, "birch_planks");
      r.f(12, 2, 0, 13, 5, 0, "light_blue_stained_glass");
      r.s(12, 2, 1, "white_candle 2 lit");
      r.s(13, 2, 1, "decorated_pot");
      r.chair(12, 2, "s", "birch");
      r.f(16, 1, 1, 16, 1, 3, "quartz_stairs w");
      r.s(16, 1, 5, "birch_planks");
      r.s(16, 2, 5, "potted_blue_orchid");
      r.rug(4, 3, 13, 5, "light_blue", "white");
      // her jewel chest stands behind the bed curtain
      r.s(13, 1, 8, "chest n");
      r.s(7, 1, 8, "birch_planks");
      r.s(7, 2, 8, "potted_white_tulip");
      r.hang(8, 4, 6, "lantern hang");
      r.hang(12, 4, 7, "lantern hang");
   }

   /** The suite whose ceiling came down on it: a hole to the rafters, a slope of stone, a bed's end showing. */
   private static void fallen(Room r) {
      r.floor("dark_oak_planks", "dark_oak_planks", "cracked_deepslate_bricks", "cobbled_deepslate");
      r.f(0, 9, 0, 17, 9, 9, "polished_blackstone_bricks", "deepslate_bricks", "cracked_polished_blackstone_bricks");
      for (int u = 0; u < 18; u += 4) {
         r.f(u, 8, 0, u, 8, 9, "dark_oak_log z");
      }
      // the hole, ragged at its edge
      for (int u = 5; u < 18; u++) {
         for (int v = 0; v < 10; v++) {
            double q = Math.hypot((u - 12) * 0.8, (v - 1.5) * 1.05) + r.p(u, 9, v) / 90.0;
            if (q < 4.1) {
               r.s(u, 9, v, "");
               r.s(u, 8, v, "");
               r.s(u, 10, v, q < 3.3 ? "air" : "dark_oak_slab top");
            } else if (q < 5 && r.p(u, 8, v) < 28) {
               r.add(u, 8, v, r.p(u, 8, v) < 14 ? "hanging_roots" : "cobweb");
            }
         }
      }
      // what came through: a slope against the north wall, leaving the way to the far door
      for (int u = 7; u <= 16; u++) {
         for (int v = 0; v <= 2; v++) {
            int top = (int) Math.round(4.2 - Math.abs(u - 12) * 0.75 - v * 1.35 + r.p(u, 1, v) / 80.0 - 0.5);
            for (int h = 1; h <= top; h++) {
               int q = r.p(u, h, v);
               r.s(u, h, v, h == top && q < 45 ? "cobbled_deepslate_slab" : q < 35 ? "cobbled_deepslate" : q < 60 ? "deepslate_bricks" : q < 75 ? "deepslate_tiles" : q < 88 ? "dark_oak_planks" : "gravel");
            }
         }
      }
      r.f(9, 1, 3, 9, 1, 3, "cobbled_deepslate_slab");
      r.s(14, 1, 3, "deepslate_tile_slab");
      // a rafter standing where it fell
      r.f(10, 1, 1, 10, 7, 1, "dark_oak_log y");
      r.s(10, 8, 1, "dark_oak_log y");
      r.s(13, 4, 0, "dark_oak_log x");
      r.s(14, 4, 0, "dark_oak_log x");
      // a chest from the attic came down with it and landed on top
      r.s(13, 3, 1, "chest s");
      r.s(13, 4, 1, "");
      // the bed's foot, sticking out of the heap
      r.s(6, 1, 0, "red_bed n part=head");
      r.s(6, 1, 1, "red_bed n part=foot");
      r.s(5, 1, 0, "dark_oak_slab top");
      r.s(5, 2, 0, "white_candle 2");
      // the south side is as it was: a wardrobe, a writing table, dust
      r.f(3, 1, 9, 5, 4, 9, "dark_oak_planks");
      r.s(4, 2, 9, "barrel n");
      r.s(4, 3, 9, "barrel n");
      r.f(3, 5, 9, 5, 5, 9, "dark_oak_slab");
      r.table(9, 9, 11, 9, "dark_oak");
      r.s(9, 2, 9, "white_candle 1 lit");
      r.s(11, 2, 9, "light_gray_carpet");
      r.chair(10, 8, "n", "dark_oak");
      r.s(15, 1, 9, "decorated_pot");
      r.s(16, 1, 9, "cobweb");
      r.s(7, 4, 9, "gray_wall_banner n");
      r.s(13, 4, 9, "gray_wall_banner n");
      r.hang(4, 5, 6, "lantern hang");
      r.s(15, 2, 9, "lantern");
      r.glow(12, 7, 3, 13);
      r.glow(8, 6, 6, 9);
   }

   /** The general lay in state before he died: bier for a bed, his banners up, the last campaign on the table. */
   private static void general(Room r) {
      r.floor("polished_deepslate");
      r.checker(0, 0, 17, 9, 3, "polished_deepslate", "polished_blackstone");
      r.rafters(0, 17, "dark_oak_log");
      for (int u : new int[] {3, 9, 15}) {
         r.arch(u, 1, "polished_blackstone_bricks", "polished_blackstone_bricks", "polished_blackstone_brick");
      }
      for (int u : new int[] {6, 12}) {
         r.f(u, 9, 0, u, 9, 9, "dark_oak_log z");
         r.s(u, 7, 0, "red_wall_banner s");
         r.s(u, 7, 9, "red_wall_banner n");
      }
      // the bier under the west windows, a step round it, candles at the corners
      r.f(12, 1, 7, 16, 1, 9, "polished_blackstone_slab");
      r.f(12, 1, 0, 16, 1, 2, "polished_blackstone_slab");
      r.f(12, 1, 7, 16, 1, 9, "");
      r.f(13, 1, 1, 15, 1, 1, "polished_blackstone");
      r.f(13, 2, 1, 15, 2, 1, "red_carpet");
      r.s(15, 2, 1, "white_wool");
      r.s(14, 2, 1, "red_carpet");
      r.f(13, 2, 0, 15, 5, 0, "red_wool", "red_wool", "red_terracotta");
      r.s(14, 4, 0, "gold_block");
      r.s(12, 1, 0, "polished_blackstone");
      r.s(12, 2, 0, "red_candle 3 lit");
      r.s(16, 1, 0, "polished_blackstone");
      r.s(16, 2, 0, "red_candle 2 lit");
      r.s(12, 1, 2, "polished_blackstone");
      r.s(12, 2, 2, "red_candle 4 lit");
      r.s(16, 1, 2, "polished_blackstone");
      r.s(16, 2, 2, "red_candle 1");
      // his field chest at the foot of the bier, between the candles
      r.s(14, 1, 2, "chest s");
      // the campaign table on the south side: a valley in small, a causeway, a tower
      r.f(4, 1, 7, 8, 1, 8, "dark_oak_planks");
      r.f(4, 2, 7, 8, 2, 8, "green_carpet", "lime_carpet", "brown_carpet", "green_carpet");
      r.s(6, 2, 7, "deepslate_brick_wall");
      r.s(6, 3, 7, "polished_blackstone_button face=floor n");
      r.s(8, 2, 8, "red_candle 1 lit");
      r.s(4, 2, 7, "stone_button face=floor n");
      r.chair(5, 9, "s", "dark_oak");
      r.chair(7, 9, "s", "dark_oak");
      // armour bench, racks on the wall
      r.f(4, 1, 0, 8, 1, 0, "dark_oak_planks");
      r.s(5, 2, 0, "lightning_rod up");
      r.s(7, 2, 0, "decorated_pot");
      r.s(4, 1, 0, "smithing_table");
      r.s(8, 1, 0, "anvil n");
      r.f(10, 1, 9, 11, 3, 9, "bookshelf", "dark_oak_planks");
      r.f(10, 4, 9, 11, 4, 9, "dark_oak_slab");
      r.s(16, 1, 9, "polished_blackstone");
      r.s(16, 2, 9, "skeleton_skull rotation=6");
      r.s(16, 2, 9, "red_candle 2 lit");
      r.hang(6, 4, 7, "lantern hang");
      r.hang(12, 5, 7, "lantern hang");
      r.glow(9, 5, 4, 9);
   }

   /** The guest who had to be held: an iron room inside the room, four chains, a door barred from this side. */
   private static void bound(Room r) {
      r.floor("deepslate_tiles", "cracked_deepslate_tiles", "polished_deepslate");
      r.f(0, 8, 0, 17, 9, 9, "deepslate_bricks", "cracked_deepslate_bricks");
      for (int u = 0; u < 18; u += 3) {
         r.f(u, 7, 0, u, 7, 9, "deepslate_brick_slab top");
      }
      // the cage along the north side
      r.f(5, 1, 2, 13, 5, 2, "iron_bars");
      r.f(5, 1, 0, 5, 5, 1, "iron_bars");
      r.f(13, 1, 0, 13, 5, 1, "iron_bars");
      r.f(5, 6, 0, 13, 6, 2, "polished_blackstone_slab top");
      for (int u : new int[] {5, 9, 13}) {
         r.col(u, 2, 1, 5, "polished_blackstone_wall");
      }
      r.f(6, 0, 0, 12, 0, 1, "polished_blackstone", "blackstone");
      r.f(11, 1, 2, 12, 3, 2, "");
      r.s(11, 1, 3, "iron_trapdoor open s");
      r.s(9, 1, 0, "gray_bed w part=head");
      r.s(8, 1, 0, "gray_bed w part=foot");
      r.s(10, 1, 0, "chain x");
      r.s(7, 1, 0, "chain x");
      r.col(10, 0, 2, 5, "chain");
      r.col(7, 0, 2, 5, "chain");
      r.s(11, 1, 0, "cauldron");
      r.s(6, 1, 1, "gray_carpet");
      for (int u = 6; u <= 12; u++) {
         for (int h = 2; h <= 4; h++) {
            if (r.p(u, h, 0) < 40) {
               r.add(u, h, 0, "polished_blackstone_button face=wall s");
            }
         }
      }
      // the keeper's side: a stool, the ledger, hooks, a brazier gone blue
      r.s(8, 1, 9, "lectern n");
      r.s(9, 1, 9, "polished_blackstone");
      r.s(9, 2, 9, "white_candle 2 lit");
      r.chair(8, 7, "n", "dark_oak");
      r.f(4, 4, 9, 12, 4, 9, "stripped_dark_oak_log x");
      for (int u : new int[] {5, 6, 10, 11}) {
         r.s(u, 3, 9, u % 2 == 0 ? "chain" : "tripwire_hook n");
      }
      r.s(14, 1, 8, "polished_blackstone_wall");
      r.s(14, 2, 8, "soul_campfire n lit");
      r.s(3, 1, 9, "barrel n");
      r.s(2, 1, 9, "water_cauldron 1");
      // the bar that held the far door, thrown aside
      r.f(15, 1, 1, 15, 1, 1, "stripped_dark_oak_log z");
      r.s(15, 1, 2, "stripped_dark_oak_log z");
      r.f(17, 1, 2, 17, 5, 2, "polished_blackstone_wall");
      r.f(17, 1, 7, 17, 5, 7, "polished_blackstone_wall");
      r.hang(3, 5, 5, "lantern hang");
      r.hang(15, 5, 5, "soul_lantern hang");
      r.s(9, 5, 1, "soul_lantern hang");
      r.glow(9, 6, 5, 10);
      r.webs(60);
   }

   /** Last rites: a narrow altar, rows of candles, coffins made to measure and waiting. One is open, and its lid lies across the room. */
   private static void lastRites(Room r) {
      r.floor("polished_blackstone_bricks", "polished_blackstone_bricks", "cracked_polished_blackstone_bricks", "polished_deepslate");
      r.f(2, 0, 4, 14, 0, 5, "polished_andesite");
      r.cove(0, 17, "polished_blackstone_bricks", "polished_blackstone_brick", "deepslate_bricks");
      for (int u : new int[] {1, 6, 11}) {
         r.arch(u, 1, "polished_deepslate", "polished_deepslate", "polished_deepslate");
      }
      // the altar before the west wall
      r.f(15, 1, 2, 17, 1, 7, "polished_blackstone_slab");
      r.f(16, 1, 3, 16, 2, 6, "polished_blackstone");
      r.f(16, 3, 3, 16, 3, 6, "smooth_quartz_slab");
      r.f(16, 1, 2, 17, 1, 7, "polished_blackstone");
      r.f(17, 2, 6, 17, 6, 8, "black_wool");
      r.f(16, 2, 3, 16, 2, 6, "smooth_quartz");
      r.f(16, 3, 3, 16, 3, 6, "");
      r.s(16, 3, 3, "white_candle 4 lit");
      r.s(16, 3, 6, "white_candle 3 lit");
      r.s(16, 3, 4, "potted_wither_rose");
      r.s(17, 2, 5, "chiseled_polished_blackstone");
      // coffins along both walls: long boxes of dark wood with a pale strip on each lid
      for (int[] at : new int[][] {{3, 1}, {8, 1}, {3, 8}, {8, 8}}) {
         boolean open = at[0] == 8 && at[1] == 8;
         r.s(at[0] - 1, 1, at[1], "dark_oak_stairs w top");
         for (int i = 0; i < 3; i++) {
            r.s(at[0] - 1 + i, 1, at[1], open ? "dark_oak_slab" : "dark_oak_planks");
            if (!open) {
               r.s(at[0] - 1 + i, 2, at[1], i == 1 ? "light_gray_carpet" : "black_carpet");
            }
         }
         if (open) {
            r.f(at[0] - 1, 1, 9, at[0] + 1, 1, 9, "dark_oak_planks");
            r.f(at[0] - 1, 1, 7, at[0] + 1, 1, 7, "dark_oak_trapdoor open n");
            r.s(at[0] + 2, 1, 8, "dark_oak_trapdoor open w");
         }
      }
      r.s(12, 1, 6, "dark_oak_trapdoor");
      r.s(13, 1, 6, "dark_oak_trapdoor");
      r.s(12, 1, 7, "dark_oak_trapdoor open n");
      // nobody lies in the open one
      r.s(8, 1, 8, "chest n");
      // the carpenter's corner: planks to length, a rule, the next one begun
      r.f(13, 1, 0, 15, 1, 0, "stripped_dark_oak_log x");
      r.f(13, 2, 0, 14, 2, 0, "stripped_dark_oak_log x");
      r.s(13, 1, 1, "crafting_table");
      r.s(12, 1, 0, "barrel up");
      // candles in the wall niches between the ribs
      for (int a : new int[] {2, 7}) {
         for (int v : new int[] {0, 9}) {
            for (int i = 0; i < 4; i++) {
               r.add(a + i, 3, v, "polished_blackstone_brick_slab top");
               int q = r.p(a + i, 4, v);
               r.s(a + i, 4, v, q < 40 ? "white_candle " + (1 + q % 4) + " lit" : "white_candle " + (1 + q % 4));
            }
         }
      }
      r.hang(4, 4, 6, "lantern hang");
      r.hang(10, 4, 6, "soul_lantern hang");
      r.webs(50);
   }
}
