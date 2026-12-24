package com.hollowcrown;

import com.hollowcrown.HealingCanvas.Room;

/**
 * Block C of the healing wing, two storeys of two rooms: the kitchen (27 by 10) and the dining hall (27 by 11) below, two
 * guest rooms above. The great round tower stands in the south-west corner of the south rooms and its door opens into
 * them at about u 14, v 6: that corner is the tower's own wall.
 */
final class HealingTable {
   private static final int[] NONE = {};

   private HealingTable() {
   }

   static void draw(HealingCanvas c, int k) {
      Room north = c.room(36, 83, 27, 10), south = c.room(36, 94, 27, 11);
      if (k == 0) {
         HealingRooms.walls(c, "cobblestone", "stone_bricks", "stripped_dark_oak_log", "dark_oak_planks", "stone_bricks", "stone_bricks", "stone_bricks", "cracked_stone_bricks");
         kitchen(north);
         dining(south);
      } else {
         HealingRooms.walls(c, "dark_oak_planks", "dark_oak_planks", "stripped_dark_oak_log", "dark_oak_planks", "red_terracotta");
         ambassador(north);
         visitor(south);
      }
   }

   /** Whether the round tower fills this place of a south room. */
   private static boolean tower(int u, int v) {
      int dx = 36 + u - 58, dz = 94 + v - 108;
      return dx * dx + dz * dz <= 144;
   }

   /** The kitchen. A hearth wide enough for an ox, copper over the tables, a hatch through to the hall, a pantry at the back. */
   private static void kitchen(Room r) {
      r.floor("stone_bricks", "cobblestone", "polished_andesite", "stone_bricks", "cracked_stone_bricks");
      r.f(0, 0, 4, 19, 0, 5, "polished_andesite");
      r.rafters(1, 6, "dark_oak_log");
      r.f(0, 8, 9, 26, 8, 9, "stone_brick_stairs s top");
      // the great hearth on the north wall: a brick arch, two fires, a spit, bread ovens beside
      r.f(5, 1, 0, 17, 9, 0, "bricks");
      r.f(6, 0, 0, 12, 0, 1, "polished_deepslate");
      r.f(7, 1, 0, 11, 3, 0, "");
      r.f(6, 1, 1, 6, 4, 1, "bricks");
      r.f(12, 1, 1, 12, 4, 1, "bricks");
      r.s(7, 4, 1, "brick_stairs e top");
      r.s(11, 4, 1, "brick_stairs w top");
      r.f(6, 5, 1, 12, 5, 1, "bricks");
      r.f(6, 6, 1, 12, 6, 1, "polished_andesite_slab");
      r.f(7, 7, 1, 11, 7, 1, "");
      r.s(9, 5, 1, "chiseled_stone_bricks");
      r.s(8, 1, 0, "campfire s lit");
      r.s(10, 1, 0, "campfire s lit");
      r.s(9, 1, 0, "polished_andesite");
      r.f(7, 3, 1, 11, 3, 1, "chain x");
      r.s(9, 2, 1, "");
      r.s(9, 2, 0, "cauldron");
      r.s(7, 6, 1, "decorated_pot");
      r.s(11, 6, 1, "polished_andesite_slab");
      for (int u : new int[] {14, 16}) {
         r.s(u, 1, 0, "polished_andesite");
         r.s(u, 2, 0, "smoker s" + (u == 14 ? " lit" : ""));
         r.s(u, 3, 0, "stone_brick_stairs n top");
      }
      r.s(15, 2, 0, "iron_trapdoor open s");
      r.f(13, 1, 1, 17, 1, 1, "stone_brick_slab");
      // sink and buckets by the door
      r.f(1, 1, 0, 4, 1, 0, "polished_andesite");
      r.s(2, 1, 0, "water_cauldron 3");
      r.s(3, 1, 0, "water_cauldron 2");
      r.s(2, 2, 0, "tripwire_hook s");
      r.f(1, 3, 0, 4, 3, 0, "spruce_trapdoor top");
      for (int u = 1; u <= 4; u++) {
         r.s(u, 4, 0, r.p(u, 4, 0) < 60 ? "decorated_pot" : "potted_fern");
      }
      // the servery: a wide hatch in the south wall, a counter under it
      r.f(7, 1, 10, 17, 1, 10, "polished_andesite");
      r.f(7, 2, 10, 17, 2, 10, "polished_andesite_slab");
      r.f(7, 3, 10, 17, 4, 10, "");
      r.f(7, 5, 10, 17, 6, 10, "stripped_dark_oak_log x");
      for (int u : new int[] {7, 12, 17}) {
         r.f(u, 1, 10, u, 4, 10, "stripped_dark_oak_log");
      }
      for (int u : new int[] {8, 13}) {
         r.s(u, 4, 10, "dark_oak_stairs e top");
         r.s(u + 3, 4, 10, "dark_oak_stairs w top");
      }
      r.f(7, 1, 9, 17, 1, 9, "spruce_planks", "barrel n", "spruce_planks", "stripped_spruce_log x");
      r.s(9, 2, 9, "heavy_weighted_pressure_plate");
      r.s(10, 2, 9, "heavy_weighted_pressure_plate");
      r.s(14, 2, 9, "cake");
      r.s(16, 2, 9, "white_candle 2 lit");
      r.s(8, 2, 9, "decorated_pot");
      // the long preparation table, and its copper overhead
      r.table(12, 4, 17, 5, "spruce");
      r.s(12, 1, 4, "crafting_table");
      r.s(17, 1, 5, "stripped_spruce_log");
      r.s(13, 2, 4, "heavy_weighted_pressure_plate");
      r.s(14, 2, 5, "potted_red_mushroom");
      r.s(15, 2, 4, "white_candle 3 lit");
      r.s(16, 2, 5, "brown_carpet");
      r.s(17, 2, 4, "pumpkin");
      r.f(12, 7, 4, 17, 7, 4, "stripped_dark_oak_log x");
      r.col(12, 4, 8, 9, "chain");
      r.col(17, 4, 8, 9, "chain");
      for (int u = 13; u <= 16; u++) {
         r.s(u, 6, 4, "chain");
         r.s(u, 5, 4, u % 2 == 1 ? "waxed_copper_trapdoor" : "waxed_exposed_copper_trapdoor");
      }
      // firewood and flour by the door on the south side
      for (int u = 1; u <= 4; u++) {
         for (int h = 1; h <= 3; h++) {
            if (h <= 4 - u / 2) {
               r.s(u, h, 9, "spruce_log z");
            }
         }
      }
      r.s(5, 1, 9, "composter 6");
      r.s(5, 1, 8, "hay_block x");
      // the pantry, behind a timber screen with an open doorway: hanging meat hooks, shelves, sacks, the last chest
      r.f(20, 1, 0, 20, 7, 9, "stripped_spruce_log", "spruce_planks", "spruce_planks");
      r.f(20, 8, 0, 20, 8, 9, "stripped_dark_oak_log z");
      r.f(20, 4, 0, 20, 6, 9, "spruce_fence");
      r.f(20, 1, 3, 20, 5, 6, "");
      r.f(20, 5, 3, 20, 5, 6, "stripped_dark_oak_log z");
      for (int v = 0; v <= 9; v++) {
         if (v < 3 || v > 6) {
            r.s(20, 2, v, "spruce_planks");
         }
      }
      r.col(20, 2, 1, 7, "stripped_dark_oak_log");
      r.col(20, 7, 1, 7, "stripped_dark_oak_log");
      for (int u = 21; u <= 25; u++) {
         for (int v : new int[] {0, 9}) {
            for (int h = 1; h <= 5; h++) {
               int q = r.p(u, h, v);
               r.s(u, h, v, h == 2 || h == 4 ? "spruce_trapdoor top" : q < 35 ? "barrel " + (v == 0 ? "s" : "n") : q < 48 ? "melon" : q < 60 ? "pumpkin" : q < 74 ? "hay_block x" : q < 86 ? "decorated_pot" : "");
            }
         }
      }
      r.s(26, 1, 6, "chest e");
      r.s(26, 1, 5, "barrel up");
      r.s(26, 1, 4, "hay_block y");
      r.s(26, 2, 4, "hay_block y");
      r.f(22, 7, 4, 24, 7, 4, "stripped_dark_oak_log x");
      r.col(22, 4, 8, 9, "chain");
      r.col(24, 4, 8, 9, "chain");
      r.s(22, 6, 4, "hanging_roots");
      r.s(23, 6, 4, "chain");
      r.s(24, 6, 4, "hanging_roots");
      r.hang(4, 5, 6, "lantern hang");
      r.hang(10, 5, 6, "lantern hang");
      r.hang(22, 6, 6, "lantern hang");
   }

   /** The dining hall: hammer beams, a table laid along the north side and left mid-meal, the other thrown over against the tower. */
   private static void dining(Room r) {
      r.floor("spruce_planks");
      for (int u = 0; u < 27; u++) {
         for (int v = 0; v < 11; v++) {
            r.s(u, 0, v, u % 6 == 2 || v == 0 || v == 10 ? "dark_oak_planks" : u % 2 == 0 ? "spruce_planks" : "stripped_spruce_log x");
         }
      }
      // hammer beams: short beams out from the walls, a post on each, a collar over all
      for (int u = 2; u < 27; u += 6) {
         for (int v : new int[] {0, 10}) {
            int in = v == 0 ? 1 : -1;
            String to = v == 0 ? "n" : "s";
            r.col(u, v, 3, 6, "stripped_dark_oak_log");
            r.s(u, 3, v, "dark_oak_stairs " + to + " top");
            r.f(u, 6, v, u, 6, v + 2 * in, "dark_oak_log z");
            r.s(u, 5, v + in, "dark_oak_stairs " + to + " top");
            r.col(u, v + 2 * in, 7, 8, "dark_oak_fence");
            r.s(u, 8, v + 3 * in, "dark_oak_stairs " + to + " top");
         }
         r.f(u, 9, 0, u, 9, 10, "dark_oak_log z");
      }
      r.f(0, 9, 5, 26, 9, 5, "dark_oak_log x");
      // the table laid along the north wall, mid-meal
      r.table(4, 2, 14, 2, "dark_oak");
      for (int u = 4; u <= 14; u++) {
         int q = r.p(u, 2, 2);
         r.s(u, 2, 2, u % 5 == 1 ? "white_candle 3" + (u == 6 ? " lit" : "") : q < 42 ? "heavy_weighted_pressure_plate" : q < 55 ? "decorated_pot" : q < 65 ? "cake bites=4" : "");
         if (u % 4 != 3) {
            r.chair(u, 1, "n", "spruce");
         }
         if (r.p(u, 1, 3) < 55) {
            r.chair(u, 3, "s", "spruce");
         }
      }
      r.s(9, 1, 4, "spruce_trapdoor open n");
      // the second table on its side: a barricade across the tower's corner, never finished
      r.f(16, 1, 2, 16, 2, 4, "dark_oak_trapdoor open e");
      r.f(17, 1, 2, 17, 2, 3, "dark_oak_planks", "spruce_planks", "barrel up");
      r.s(18, 1, 1, "barrel up");
      r.s(18, 1, 2, "spruce_stairs n");
      r.s(17, 1, 1, "spruce_stairs w top");
      r.s(18, 2, 2, "spruce_trapdoor");
      // the hearth on the south wall between the two windows, the master's chair at it
      r.hearth(3, "s", "stone_bricks", "stone_brick", "dark_oak", "campfire");
      r.f(2, 6, 9, 4, 8, 9, "");
      r.s(3, 6, 9, "red_wall_banner n");
      r.s(2, 5, 9, "decorated_pot");
      r.candle(4, 5, 9, "red", 2);
      r.f(8, 1, 10, 10, 1, 10, "dark_oak_planks");
      r.s(8, 2, 10, "white_candle 2 lit");
      r.s(9, 2, 10, "decorated_pot");
      r.s(10, 2, 10, "potted_fern");
      r.books(9, 4, 10, 10, 4, 10, 0);
      // banners between the beams on the hatch wall
      for (int u : new int[] {5, 19, 23}) {
         r.s(u, 7, 0, "red_wall_banner s");
      }
      // the far strip beyond the barricade: kegs, a serving board under the west window
      r.f(20, 1, 0, 25, 1, 0, "spruce_planks", "barrel s");
      r.s(21, 2, 0, "barrel s");
      r.s(23, 2, 0, "barrel s");
      r.s(26, 1, 0, "hay_block y");
      r.s(26, 1, 2, "spruce_slab top");
      r.s(26, 2, 2, "potted_dead_bush");
      // what the barricade was for
      r.s(26, 1, 1, "chest e");
      // two wheels of lamps
      for (int u : new int[] {5, 11}) {
         r.s(u, 7, 5, "dark_oak_fence");
         r.f(u - 1, 7, 5, u + 1, 7, 5, "dark_oak_fence");
         r.f(u, 7, 4, u, 7, 6, "dark_oak_fence");
         r.s(u, 8, 5, "chain");
         r.s(u - 1, 6, 5, "lantern hang");
         r.s(u + 1, 6, 5, u == 5 ? "lantern hang" : "");
         r.s(u, 6, 4, "lantern hang");
      }
      r.hang(20, 2, 6, "lantern hang");
      r.f(3, 1, 5, 13, 1, 7, "");
   }

   /** The ambassador's chamber: red and gold, a four-poster, a table for two, the best the hospital had to give. */
   private static void ambassador(Room r) {
      for (int u = 0; u < 27; u++) {
         for (int v = 0; v < 10; v++) {
            r.s(u, 0, v, v == 1 || v == 8 ? "mangrove_planks" : u % 5 == 1 ? "stripped_dark_oak_log z" : "dark_oak_planks");
         }
      }
      // panelling below, tapestry above, gilded cornice
      r.lining("n", 1, 3, 0, 0, NONE, "dark_oak_planks", "stripped_dark_oak_log x");
      r.lining("s", 1, 3, 0, 0, NONE, "dark_oak_planks", "stripped_dark_oak_log x");
      r.lining("n", 4, 7, 0, 0, NONE, "red_terracotta");
      r.lining("s", 4, 7, 0, 0, NONE, "red_terracotta");
      for (int u = 0; u < 27; u++) {
         for (int v : new int[] {0, 9}) {
            r.s(u, 8, v, "dark_oak_stairs " + (v == 0 ? "n" : "s") + " top");
            if (u % 5 == 1) {
               r.col(u, v, 1, 7, "stripped_dark_oak_log");
               r.s(u, 7, v, "gold_block");
            }
         }
         for (int v = 0; v < 10; v++) {
            boolean beam = u % 5 == 1 || v == 0 || v == 9 || v == 4 && u % 5 != 1 || v == 5;
            r.s(u, 9, v, beam ? "dark_oak_planks" : "");
         }
      }
      r.hearth(9, "s", "polished_blackstone_bricks", "polished_blackstone_brick", "dark_oak", "campfire");
      r.s(9, 6, 9, "gold_block");
      r.candle(8, 5, 8, "red", 3);
      r.s(10, 5, 8, "decorated_pot");
      r.chair(6, 7, "e", "mangrove");
      r.chair(12, 7, "w", "mangrove");
      // a table for two
      r.s(14, 1, 2, "dark_oak_slab top");
      r.s(14, 2, 2, "red_candle 3 lit");
      r.chair(13, 2, "e", "mangrove");
      r.chair(15, 2, "w", "mangrove");
      r.f(3, 1, 1, 6, 1, 1, "dark_oak_planks", "barrel up", "dark_oak_planks");
      r.s(3, 2, 1, "decorated_pot");
      r.s(5, 2, 1, "white_candle 2 lit");
      r.s(6, 2, 1, "potted_red_tulip");
      r.f(8, 1, 1, 10, 4, 1, "bookshelf");
      r.f(8, 5, 1, 10, 5, 1, "dark_oak_slab");
      // the bed at the west end, headboard between the windows
      r.f(23, 1, 3, 26, 1, 6, "dark_oak_slab");
      r.f(24, 1, 4, 26, 1, 5, "dark_oak_planks");
      r.s(25, 2, 4, "red_bed w part=head");
      r.s(24, 2, 4, "red_bed w part=foot");
      r.s(25, 2, 5, "red_bed w part=head");
      r.s(24, 2, 5, "red_bed w part=foot");
      r.f(26, 1, 3, 26, 5, 6, "dark_oak_planks");
      r.f(26, 4, 4, 26, 5, 5, "gold_block", "red_wool", "red_wool");
      for (int v : new int[] {3, 6}) {
         r.col(23, v, 1, 5, "dark_oak_fence");
         r.f(24, 5, v, 25, 5, v, "red_wool");
         r.f(25, 2, v, 25, 4, v, "red_stained_glass_pane");
      }
      r.f(23, 6, 3, 26, 6, 6, "red_wool");
      r.ring(23, 3, 26, 6, 6, "dark_oak_planks");
      r.f(23, 7, 3, 26, 7, 6, "dark_oak_slab");
      // his boxes, half packed
      r.s(22, 1, 1, "chest s");
      r.s(21, 1, 1, "barrel up");
      r.s(20, 1, 1, "barrel s");
      r.s(20, 2, 1, "red_wool");
      r.s(25, 1, 8, "lectern e");
      r.s(24, 1, 8, "dark_oak_planks");
      r.s(24, 2, 8, "white_candle 3 lit");
      r.f(18, 1, 8, 20, 1, 8, "dark_oak_stairs s");
      r.rug(4, 3, 18, 6, "red", "black");
      r.hang(8, 4, 6, "lantern hang");
      r.hang(17, 4, 6, "lantern hang");
   }

   /** The visiting physician's room, built round the tower: a curved wall of books, a narrow bed, a trunk that never got unpacked. */
   private static void visitor(Room r) {
      r.floor("spruce_planks", "spruce_planks", "stripped_spruce_log x");
      r.rafters(4, 5, "stripped_dark_oak_log");
      r.f(0, 9, 5, 26, 9, 5, "stripped_dark_oak_log x");
      // books follow the tower's curve, but for its door
      for (int u = 0; u < 27; u++) {
         for (int v = 0; v < 11; v++) {
            boolean by = !tower(u, v) && (tower(u + 1, v) || tower(u, v + 1) || tower(u - 1, v));
            if (by && v >= 1 && !(u >= 11 && u <= 16 && v >= 3)) {
               r.f(u, 1, v, u, 5, v, "bookshelf", "bookshelf", "bookshelf", "chiseled_bookshelf n", "spruce_planks");
               r.s(u, 6, v, "dark_oak_slab");
            }
            if (by && u >= 11 && u <= 16 && v >= 3) {
               r.s(u, 7, v, "dark_oak_stairs s top");
            }
         }
      }
      // the bed along the north wall under a shelf
      r.bed(6, 0, "e", "cyan");
      r.s(5, 1, 0, "barrel s");
      r.s(5, 2, 0, "white_candle 2 lit");
      r.f(5, 4, 0, 9, 4, 0, "spruce_trapdoor top");
      r.s(6, 5, 0, "decorated_pot");
      r.pot(8, 5, 0);
      r.s(9, 5, 0, "cyan_wool");
      r.f(5, 3, 0, 5, 3, 0, "");
      // travelling trunks still strapped, one open
      r.s(9, 1, 0, "barrel up");
      r.s(10, 1, 0, "stripped_dark_oak_log x");
      r.s(10, 2, 0, "cyan_carpet");
      r.s(11, 1, 0, "chest s");
      // the desk in the south windows, a cold cup, a sample case
      r.f(5, 1, 10, 9, 1, 10, "dark_oak_slab top");
      r.s(5, 2, 10, "lectern n");
      r.s(7, 2, 10, "white_candle 3 lit");
      r.s(8, 2, 10, "brewing_stand has_bottle_0=true");
      r.s(9, 2, 10, "potted_allium");
      r.chair(7, 9, "n", "spruce");
      r.f(1, 1, 10, 3, 1, 10, "dark_oak_planks");
      r.f(1, 2, 10, 3, 2, 10, "glass");
      r.s(2, 2, 10, "light_blue_stained_glass");
      r.f(1, 3, 10, 3, 3, 10, "dark_oak_slab");
      // a small stove against the north wall, two chairs and a chess table
      r.f(14, 2, 0, 14, 8, 0, "andesite_wall");
      r.s(14, 1, 0, "smoker s lit");
      r.s(13, 1, 0, "polished_andesite_slab");
      r.s(15, 1, 0, "polished_andesite_slab");
      r.s(18, 1, 1, "dark_oak_slab top");
      r.s(18, 2, 1, "light_gray_carpet");
      r.chair(17, 1, "e", "spruce");
      r.chair(19, 1, "w", "spruce");
      // the far strip: a washstand under the west window, a wardrobe
      r.s(26, 1, 2, "water_cauldron 2");
      r.s(26, 1, 1, "spruce_planks");
      r.s(26, 2, 1, "white_wool");
      r.f(24, 1, 0, 25, 3, 0, "spruce_planks", "barrel s");
      r.f(24, 4, 0, 25, 4, 0, "spruce_slab");
      r.rug(3, 3, 9, 7, "cyan", "light_gray");
      r.hang(6, 4, 6, "lantern hang");
      r.hang(13, 3, 6, "lantern hang");
      r.hang(21, 1, 6, "lantern hang");
   }
}
