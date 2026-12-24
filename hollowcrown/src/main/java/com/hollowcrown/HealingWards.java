package com.hollowcrown;

import com.hollowcrown.HealingCanvas.Room;

/**
 * Block A of the healing wing, four storeys of three rooms, each 25 by 9: from an ordinary hospital on the ground floor
 * to the abandoned long ward under the roof. u 0 is at the corridor door (v 4 and 5), u 24 at the outer wall.
 * Windows: north room u 10-11, 16-17, 22-23 in its north wall; west wall v 7-8 (north), 3-4 (middle), 0 and 5-6 (south).
 */
final class HealingWards {
   private static final int[] NONE = {};

   private HealingWards() {
   }

   static void draw(HealingCanvas c, int k) {
      Room north = c.room(36, 14, 25, 9), middle = c.room(36, 24, 25, 9), south = c.room(36, 34, 25, 9);
      switch (k) {
         case 0 -> {
            HealingRooms.walls(c, "polished_andesite", "calcite", "stripped_dark_oak_log", "dark_oak_planks", "calcite");
            infirmary(north);
            triage(middle);
            laundry(south);
         }
         case 1 -> {
            HealingRooms.walls(c, "polished_deepslate", "dark_prismarine", "polished_tuff", "polished_tuff", "calcite");
            treatment(north);
            baths(middle);
            dispensary(south);
         }
         case 2 -> {
            HealingRooms.walls(c, "polished_deepslate", "polished_andesite", "polished_tuff", "polished_deepslate", "light_gray_concrete");
            theatre(c.room(36, 14, 25, 19));
            instruments(south);
         }
         default -> {
            HealingRooms.walls(c, "deepslate_bricks", "stripped_spruce_log", "stripped_spruce_log", "spruce_planks", "calcite", "calcite", "calcite", "calcite", "calcite", "calcite", "calcite", "diorite", "tuff");
            longWard(north);
            watchRoom(middle);
            belongings(south);
         }
      }
   }

   // ---- ground floor: the public hospital ----

   /** The infirmary ward. Beds in alcoves under a run of arches; the middle bay open round the stove, a mosaic in its floor. */
   private static void infirmary(Room r) {
      r.floor("smooth_stone");
      r.checker(1, 1, 23, 7, 1, "smooth_stone", "polished_andesite");
      r.ring(0, 0, 24, 8, 0, "polished_deepslate");
      // the mosaic: a pale ring with a dark cross, the hospital's own mark
      r.f(13, 0, 1, 19, 0, 7, "calcite");
      r.ring(13, 1, 19, 7, 0, "polished_deepslate");
      r.f(16, 0, 2, 16, 0, 6, "waxed_oxidized_cut_copper");
      r.f(14, 0, 4, 18, 0, 4, "waxed_oxidized_cut_copper");
      r.lining("n", 1, 9, 3, 7, new int[] {10, 11, 16, 17, 22, 23}, "calcite");
      r.lining("s", 1, 9, 0, 0, NONE, "calcite");
      r.lining("w", 1, 9, 3, 7, new int[] {1, 2, 7, 8}, "calcite");
      for (int u : new int[] {6, 12, 20}) {
         r.arch(u, 1, "stone_bricks", "stone_bricks", "stone_brick");
         r.s(u, 1, 0, "chiseled_stone_bricks");
         r.s(u, 1, 8, "chiseled_stone_bricks");
         r.s(u, 6, 0, "chiseled_stone_bricks");
         r.s(u, 6, 8, "chiseled_stone_bricks");
      }
      for (int u = 1; u < 25; u++) {
         if (u % 2 == 1 && u != 6 && u != 12 && u != 20) {
            r.f(u, 9, 1, u, 9, 7, "dark_oak_log z");
         }
      }
      // beds: each in its own arched alcove, a table beside it, a linen screen between neighbours
      for (int u : new int[] {8, 22}) {
         alcove(r, u, "s", u == 22);
      }
      alcove(r, 10, "s", false);
      alcove(r, 8, "n", false);
      alcove(r, 21, "n", false);
      r.bed(11, 1, "n", "light_blue");
      for (int[] at : new int[][] {{9, 1}, {9, 6}, {21, 6}}) {
         // linen screens: two lights wide, a timber foot and head
         r.f(at[0], 1, at[1], at[0], 3, at[1] + 1, "white_stained_glass_pane");
         r.f(at[0], 4, at[1], at[0], 4, at[1] + 1, "stripped_birch_log z");
      }
      r.f(5, 1, 1, 7, 9, 1, "calcite");
      r.f(5, 1, 1, 7, 1, 1, "chiseled_stone_bricks");
      r.f(5, 6, 1, 7, 6, 1, "stone_brick_stairs s top");
      // under the west windows: two beds side by side, one stripped, one still holding its shape
      r.bed(23, 3, "w", "light_blue");
      r.s(23, 1, 4, "barrel up");
      r.candle(23, 2, 4, "white", 2);
      r.bed(23, 5, "w", "white");
      r.s(22, 1, 6, "spruce_trapdoor top");
      r.pot(11, 3, 0);
      r.pot(17, 3, 0);
      r.s(22, 3, 0, "potted_lily_of_the_valley");
      // the stove, its back to the south wall
      r.hearth(16, "s", "bricks", "brick", "polished_andesite", "campfire");
      r.candle(15, 5, 7, "white", 3);
      r.s(17, 5, 7, "potted_azure_bluet");
      r.chair(13, 7, "s", "spruce");
      r.chair(19, 7, "s", "spruce");
      // the sister's desk by the door, the day's list on it, the medicine press behind
      r.table(3, 7, 5, 7, "dark_oak");
      r.s(3, 2, 7, "lectern w");
      r.candle(5, 2, 7, "white", 2);
      r.f(2, 1, 8, 5, 3, 8, "bookshelf", "stripped_birch_log x", "barrel n");
      r.f(1, 4, 8, 5, 4, 8, "dark_oak_slab");
      r.pot(2, 5, 8);
      // three basins and a towel rail across from it
      r.f(1, 1, 0, 4, 1, 0, "polished_andesite");
      r.s(1, 1, 1, "water_cauldron 3");
      r.s(3, 1, 1, "water_cauldron 3");
      r.s(2, 1, 1, "polished_andesite_slab top");
      r.s(4, 1, 1, "polished_andesite_slab top");
      r.s(1, 2, 1, "tripwire_hook s");
      r.s(3, 2, 1, "tripwire_hook s");
      r.s(2, 2, 1, "white_candle 3");
      r.f(1, 3, 1, 4, 3, 1, "birch_trapdoor top");
      r.s(4, 4, 1, "decorated_pot");
      r.lamp(3, 4, 6);
      r.lamp(9, 4, 6);
      r.lamp(16, 4, 7);
      r.lamp(22, 4, 6);
   }

   /** A bed in a niche cut in the wall lining, a rounded head to the niche, a chart board over it. */
   private static void alcove(Room r, int u, String side, boolean empty) {
      int v = side.equals("n") ? 0 : r.d - 1, in = side.equals("n") ? 1 : -1;
      r.f(u, 1, v, u, 2, v, "");
      r.s(u, 3, v, "stone_brick_stairs " + side + " top");
      if (empty) {
         r.cot(u, v, side);
      } else {
         r.bed(u, v, side, "light_blue");
      }
      r.s(u, 5, v + in, "birch_trapdoor open " + (side.equals("n") ? "s" : "n"));
   }

   /** Triage. Coloured lines in the floor lead from the grille to three cots, and each cot has its colour. */
   private static void triage(Room r) {
      r.floor("smooth_stone", "smooth_stone", "polished_andesite");
      String[] line = {"lime_terracotta", "yellow_terracotta", "red_terracotta"};
      for (int i = 0; i < 3; i++) {
         r.f(0, 0, 3 + i, 14 + 3 * i, 0, 3 + i, line[i]);
      }
      r.f(14, 0, 1, 14, 0, 3, line[0]);
      r.f(20, 0, 5, 20, 0, 7, line[2]);
      r.f(17, 0, 1, 17, 0, 4, line[1]);
      r.lining("w", 1, 9, 3, 7, new int[] {3, 4}, "calcite");
      // the waiting end: low panelled ceiling, benches along both walls
      r.f(0, 7, 0, 10, 7, 8, "spruce_slab top");
      for (int u = 0; u <= 10; u += 5) {
         r.f(u, 7, 0, u, 7, 8, "stripped_spruce_log z");
      }
      r.f(0, 8, 0, 10, 9, 8, "calcite");
      for (int u = 1; u <= 9; u++) {
         if (u % 4 != 1) {
            r.chair(u, 8, "s", "spruce");
            if (u > 2) {
               r.chair(u, 0, "n", "spruce");
            }
         }
      }
      r.s(5, 1, 0, "barrel up");
      r.pot(5, 2, 0);
      r.s(9, 1, 8, "spruce_trapdoor top");
      r.deadPot(9, 2, 8);
      r.s(1, 1, 0, "composter 5");
      // the notice board
      r.f(3, 3, 0, 7, 5, 0, "stripped_oak_log x");
      for (int u : new int[] {3, 5, 7}) {
         r.s(u, 4, 1, "birch_trapdoor open s");
      }
      // the counter: a grille with a way through the middle
      r.f(10, 1, 0, 10, 1, 2, "polished_andesite");
      r.f(10, 1, 7, 10, 1, 8, "polished_andesite");
      r.f(10, 2, 0, 10, 5, 2, "iron_bars");
      r.f(10, 2, 7, 10, 5, 8, "iron_bars");
      r.f(10, 6, 0, 10, 6, 8, "stripped_spruce_log z");
      r.s(10, 2, 1, "");
      r.s(10, 3, 1, "");
      r.s(10, 2, 8, "");
      r.s(10, 3, 8, "");
      r.s(11, 1, 1, "spruce_slab top");
      r.s(11, 2, 1, "lectern e");
      r.s(11, 1, 0, "bookshelf");
      r.s(11, 2, 0, "bookshelf");
      r.s(11, 1, 8, "cartography_table");
      r.candle(11, 2, 8, "white", 3);
      r.lamp(3, 3, 5);
      r.lamp(8, 6, 5);
      // behind it the room rises: ribs, and a cot for each colour
      r.cove(12, 24, "stone_bricks", "stone_brick", "");
      for (int u : new int[] {12, 18, 23}) {
         r.f(u, 9, 2, u, 9, 6, "dark_oak_log z");
      }
      r.bed(14, 0, "n", "lime");
      r.bed(17, 0, "n", "yellow");
      r.bed(20, 8, "s", "red");
      r.s(14, 4, 0, "green_wall_banner s");
      r.s(17, 4, 0, "yellow_wall_banner s");
      r.s(20, 4, 8, "red_wall_banner n");
      // sand for the floor under the red cot, a pump, a stretcher left on its trestles
      r.s(21, 1, 8, "composter 6");
      r.s(19, 1, 8, "water_cauldron 2");
      r.s(18, 1, 8, "spruce_planks");
      r.s(18, 2, 8, "white_candle 2 lit");
      r.f(13, 1, 7, 16, 1, 7, "birch_trapdoor top");
      r.s(13, 1, 7, "spruce_fence");
      r.s(16, 1, 7, "spruce_fence");
      r.f(13, 2, 7, 16, 2, 7, "white_carpet");
      r.s(15, 1, 0, "spruce_planks");
      r.s(15, 2, 0, "decorated_pot");
      r.s(18, 1, 0, "barrel up");
      r.candle(18, 2, 0, "white", 1);
      // instruments behind glass at the far end
      press(r, 23, 0, 1, "spruce");
      press(r, 23, 7, 8, "spruce");
      r.table(23, 3, 23, 5, "spruce");
      r.s(23, 2, 3, "white_carpet");
      r.s(23, 2, 5, "potted_fern");
      r.lamp(15, 4, 7);
      r.lamp(20, 4, 7);
   }

   /** A glazed press against the west wall: shelves of flasks behind panes. */
   private static void press(Room r, int u, int v1, int v2, String wood) {
      for (int v = v1; v <= v2; v++) {
         r.s(u, 1, v, wood + "_planks");
         for (int h = 2; h <= 4; h++) {
            r.s(u, h, v, r.p(u, h, v) < 45 ? "brewing_stand has_bottle_0=true has_bottle_1=true" : r.p(u, h, v) < 75 ? "decorated_pot" : "potted_fern");
            r.s(u - 1, h, v, "glass_pane");
         }
         r.s(u - 1, 1, v, wood + "_planks");
         r.s(u - 1, 5, v, wood + "_slab");
         r.s(u, 5, v, wood + "_planks");
      }
   }

   /** The wash house. A brick vault, a copper boiler on its fire, sheets on the lines, a drain down the middle. */
   private static void laundry(Room r) {
      r.floor("stone_bricks", "stone_bricks", "stone_bricks", "mossy_stone_bricks", "cracked_stone_bricks", "polished_andesite");
      r.f(2, 0, 4, 20, 0, 4, "waxed_oxidized_copper_grate");
      r.lining("s", 1, 7, 0, 0, NONE, "bricks");
      r.lining("w", 1, 9, 3, 7, new int[] {0, 5, 6}, "bricks");
      r.cove(0, 24, "bricks", "brick", "bricks");
      for (int u = 4; u < 24; u += 6) {
         r.arch(u, 7, "bricks", "polished_andesite", "polished_andesite");
      }
      // the boiler: a copper drum over a grate, its pipe running along the wall
      r.f(19, 1, 6, 22, 1, 7, "bricks");
      r.s(20, 1, 6, "campfire n lit");
      r.s(21, 1, 6, "campfire n lit");
      r.f(19, 2, 6, 22, 4, 7, "waxed_exposed_cut_copper");
      r.f(20, 2, 6, 21, 2, 6, "waxed_copper_grate");
      r.f(19, 5, 6, 22, 5, 7, "waxed_exposed_cut_copper_slab");
      r.f(20, 5, 7, 20, 8, 7, "waxed_weathered_cut_copper");
      r.f(6, 6, 7, 19, 6, 7, "lightning_rod w");
      // the laundress kept her own things in the warm gap behind it
      r.s(23, 1, 7, "chest n");
      for (int u : new int[] {7, 11, 15}) {
         // a tub under each tap
         r.f(u, 3, 7, u, 5, 7, "lightning_rod up");
         r.s(u, 2, 7, "");
         r.s(u, 1, 7, "water_cauldron 3");
         r.s(u + 1, 1, 7, "polished_andesite_slab top");
         r.s(u - 1, 1, 7, "polished_andesite_slab top");
         r.s(u + 1, 2, 7, u == 11 ? "white_carpet" : "light_gray_carpet");
      }
      r.s(12, 2, 7, "white_candle 2 lit");
      // sheets drying on lines slung from the vault, north side
      for (int u : new int[] {8, 9, 10, 13, 14, 15}) {
         r.s(u, 6, 1, "oak_fence");
         r.s(u, 5, 1, "white_wall_banner s");
      }
      r.s(11, 6, 1, "chain x");
      r.s(12, 6, 1, "chain x");
      r.s(7, 6, 1, "chain x");
      r.s(16, 6, 1, "chain x");
      // the linen presses: folded white, grey, and the blue of the ward
      for (int u = 17; u <= 23; u++) {
         for (int h = 1; h <= 5; h++) {
            r.s(u, h, 0, h == 5 || u == 17 || u == 20 || u == 23 ? "spruce_planks" : r.p(u, h, 0) < 45 ? "white_wool" : r.p(u, h, 0) < 65 ? "light_gray_wool" : r.p(u, h, 0) < 80 ? "light_blue_wool" : "spruce_trapdoor top");
         }
      }
      r.f(17, 6, 0, 23, 6, 0, "spruce_slab");
      // the mangle, and baskets waiting
      r.s(3, 1, 7, "polished_andesite");
      r.s(3, 2, 7, "grindstone face=floor n");
      r.s(2, 1, 7, "loom n");
      r.s(3, 1, 0, "composter 8");
      r.s(3, 2, 0, "white_carpet");
      r.s(4, 1, 0, "composter 7");
      r.s(5, 1, 0, "white_wool");
      r.s(5, 2, 0, "white_carpet");
      r.f(22, 1, 2, 23, 1, 3, "oak_slab top");
      r.s(22, 2, 2, "white_wool");
      r.s(23, 2, 3, "white_carpet");
      r.hang(7, 4, 6, "lantern hang");
      r.hang(13, 4, 6, "lantern hang");
      r.hang(19, 3, 6, "lantern hang");
      r.glow(2, 5, 4, 9);
   }

   // ---- first floor: treatment ----

   /** Four treatment bays under a low ceiling, a high aisle beside them. Each bay did one thing. */
   private static void treatment(Room r) {
      r.floor("polished_andesite");
      r.checker(0, 5, 24, 8, 2, "calcite", "polished_andesite");
      r.f(0, 0, 4, 24, 0, 4, "polished_deepslate");
      r.lining("n", 1, 5, 3, 5, new int[] {10, 11, 16, 17, 22, 23}, "calcite");
      r.f(0, 6, 0, 24, 9, 3, "calcite");
      r.f(0, 6, 1, 24, 6, 3, "birch_slab top");
      r.f(0, 6, 4, 24, 6, 4, "stripped_birch_log x");
      r.f(0, 7, 4, 24, 7, 4, "birch_slab");
      for (int u : new int[] {1, 7, 13, 19}) {
         // the screens between the bays: posts, a rail, frosted glass
         r.col(u, 4, 1, 5, "stripped_birch_log");
         r.s(u, 5, 3, "birch_stairs s top");
         r.f(u, 1, 1, u, 1, 3, "birch_planks");
         r.f(u, 2, 1, u, 3, 3, "white_stained_glass_pane");
         r.f(u, 4, 1, u, 4, 3, "stripped_birch_log z");
      }
      r.col(24, 4, 1, 5, "stripped_birch_log");
      // the aisle: a line of shallow vaults with lamps between
      for (int u = 0; u < 25; u++) {
         r.s(u, 8, 8, "calcite");
         r.s(u, 9, 8, "calcite");
         r.s(u, 9, 7, "diorite_stairs s top");
         r.s(u, 9, 5, "diorite_stairs n top");
         if (u % 6 == 1) {
            r.f(u, 9, 5, u, 9, 7, "polished_tuff");
            r.s(u, 8, 7, "polished_tuff_stairs s top");
            r.s(u, 8, 5, "polished_tuff_stairs n top");
         }
      }
      // one: dressings and burns
      r.bed(3, 1, "n", "white");
      r.s(4, 1, 1, "barrel up");
      r.s(4, 2, 1, "white_carpet");
      r.s(5, 1, 1, "water_cauldron 3");
      r.shelf(3, 4, 1, 5, 1, "birch");
      r.s(3, 5, 1, "white_wool");
      r.s(5, 5, 1, "decorated_pot");
      r.s(6, 1, 1, "white_wool");
      // two: the steam bay, a kettle over coals under a hood
      r.s(10, 1, 2, "campfire s lit");
      r.s(10, 2, 2, "");
      r.f(9, 1, 1, 11, 1, 1, "bricks");
      r.s(9, 1, 2, "bricks");
      r.s(11, 1, 2, "bricks");
      r.f(10, 4, 1, 10, 4, 2, "waxed_weathered_cut_copper");
      r.s(9, 4, 2, "waxed_weathered_cut_copper_stairs w top");
      r.s(11, 4, 2, "waxed_weathered_cut_copper_stairs e top");
      r.s(10, 5, 2, "waxed_weathered_cut_copper");
      r.s(10, 3, 2, "waxed_weathered_copper_trapdoor top");
      r.chair(8, 2, "e", "spruce");
      r.chair(12, 2, "w", "spruce");
      r.pot(9, 2, 1);
      r.pot(11, 2, 1);
      // three: traction, ropes and weights over a hard bed
      r.f(16, 1, 1, 16, 1, 3, "spruce_slab top");
      r.s(16, 2, 1, "white_carpet");
      r.f(15, 1, 1, 15, 4, 1, "spruce_fence");
      r.f(17, 1, 1, 17, 4, 1, "spruce_fence");
      r.f(15, 5, 1, 17, 5, 1, "stripped_spruce_log x");
      r.f(16, 5, 2, 16, 5, 3, "stripped_spruce_log z");
      r.s(16, 4, 3, "chain");
      r.s(16, 3, 3, "chain");
      r.s(15, 5, 3, "chain x");
      r.s(14, 4, 3, "chain");
      r.s(14, 5, 3, "stripped_spruce_log x");
      r.s(14, 3, 3, "polished_deepslate_wall");
      r.s(18, 1, 1, "barrel up");
      r.candle(18, 2, 1, "white", 2);
      // four: light and rest, a chair in the window, a mirror
      r.chair(22, 2, "e", "birch");
      r.s(21, 1, 1, "birch_slab top");
      r.s(21, 2, 1, "potted_oxeye_daisy");
      r.f(24, 1, 1, 24, 3, 1, "light_gray_stained_glass");
      r.f(24, 1, 3, 24, 1, 3, "birch_slab top");
      r.s(24, 2, 3, "white_candle 3 lit");
      r.rug(20, 2, 23, 3, "light_gray", "white");
      // along the aisle: trolleys, a bench, the matron's writing shelf
      for (int u : new int[] {4, 12, 20}) {
         r.f(u, 1, 8, u + 2, 1, 8, "polished_andesite_slab top");
         r.s(u, 2, 8, "brewing_stand has_bottle_1=true");
         r.s(u + 1, 2, 8, "heavy_weighted_pressure_plate");
         r.s(u + 2, 2, 8, r.p(u, 2, 8) < 50 ? "white_candle 2 lit" : "decorated_pot");
         r.f(u, 4, 8, u + 2, 4, 8, "birch_trapdoor top");
         r.pot(u + 1, 5, 8);
      }
      r.chair(9, 8, "s", "birch");
      r.chair(10, 8, "s", "birch");
      r.chair(17, 8, "s", "birch");
      r.s(16, 1, 8, "lectern n");
      for (int u : new int[] {4, 10, 16, 22}) {
         r.lamp(u, 6, 7);
      }
      r.s(4, 5, 2, "end_rod down");
      r.s(21, 5, 2, "end_rod down");
   }

   /** The bath hall: a raised pool at the far end behind four columns, blue-green tile, a dry open floor before it. */
   private static void baths(Room r) {
      r.floor("prismarine_bricks", "dark_prismarine", "prismarine_bricks", "waxed_oxidized_cut_copper");
      r.checker(1, 1, 13, 7, 2, "polished_andesite", "smooth_stone");
      r.ring(1, 1, 13, 7, 0, "dark_prismarine");
      r.f(5, 0, 4, 9, 0, 4, "waxed_oxidized_cut_copper");
      r.lining("n", 1, 3, 0, 0, NONE, "dark_prismarine", "prismarine_bricks", "prismarine_bricks");
      r.lining("s", 1, 3, 0, 0, NONE, "dark_prismarine", "prismarine_bricks", "prismarine_bricks");
      r.lining("n", 4, 7, 0, 0, NONE, "calcite");
      r.lining("s", 4, 7, 0, 0, NONE, "calcite");
      r.lining("w", 1, 9, 3, 7, new int[] {3, 4}, "prismarine_bricks");
      r.cove(0, 24, "calcite", "diorite", "");
      for (int u = 2; u < 25; u += 6) {
         r.arch(u, 4, "polished_tuff", "polished_tuff", "polished_tuff");
      }
      for (int u = 0; u < 25; u++) {
         if (r.at(u, 9, 4) == null) {
            r.f(u, 9, 2, u, 9, 6, "smooth_stone");
         }
      }
      // the pool: a rim to step over, one block of water, the floor under it dark
      r.f(15, 0, 1, 23, 0, 7, "dark_prismarine");
      r.f(15, 1, 1, 23, 1, 7, "water");
      r.f(14, 1, 1, 14, 1, 7, "prismarine_bricks");
      r.f(13, 1, 2, 13, 1, 6, "prismarine_brick_stairs w");
      r.s(18, 0, 3, "sea_lantern");
      r.s(21, 0, 5, "sea_lantern");
      r.f(15, 1, 1, 23, 1, 1, "prismarine_bricks");
      r.f(15, 1, 7, 23, 1, 7, "prismarine_bricks");
      for (int u : new int[] {14, 20}) {
         for (int v : new int[] {1, 7}) {
            r.col(u, v, 1, 1, "chiseled_tuff");
            r.col(u, v, 2, 7, "polished_tuff_wall");
            r.s(u, 8, v, "chiseled_tuff");
         }
      }
      // the garden has begun to come in at the window
      r.s(22, 2, 3, "lily_pad");
      r.s(23, 2, 4, "lily_pad");
      r.s(20, 2, 5, "lily_pad");
      // something was sunk under the lilies, behind the last column
      r.s(22, 1, 2, "chest e waterlogged=true");
      r.s(23, 2, 1, "moss_carpet");
      r.s(22, 2, 1, "moss_carpet");
      r.s(23, 2, 7, "moss_carpet");
      r.s(21, 2, 7, "azalea");
      r.col(23, 1, 4, 7, "vine north=true");
      r.col(23, 2, 6, 7, "vine west=true");
      r.col(23, 6, 5, 7, "vine west=true");
      // slipper baths and pegs along the walls; one basin cracked and dry
      r.s(5, 1, 1, "water_cauldron 3");
      r.s(7, 1, 1, "cauldron");
      r.s(9, 1, 1, "water_cauldron 1");
      for (int u : new int[] {5, 7, 9}) {
         r.s(u, 2, 1, "tripwire_hook s");
      }
      r.s(6, 1, 1, "prismarine_brick_slab");
      r.s(8, 1, 1, "prismarine_brick_slab");
      r.s(6, 2, 1, "white_candle 2 lit");
      r.f(5, 1, 7, 9, 1, 7, "birch_slab top");
      r.s(5, 2, 7, "white_wool");
      r.s(6, 2, 7, "white_carpet");
      r.s(9, 2, 7, "light_blue_carpet");
      r.f(5, 4, 7, 9, 4, 7, "birch_trapdoor top");
      r.s(6, 5, 7, "decorated_pot");
      r.pot(8, 5, 7);
      r.hang(5, 4, 6, "lantern hang");
      r.lamp(11, 4, 6);
      r.hang(17, 4, 6, "soul_lantern hang");
      r.hang(22, 4, 6, "soul_lantern hang");
   }

   /** The dispensary: drawers to the ceiling, a long counter, a still, herbs drying on the beams. */
   private static void dispensary(Room r) {
      r.floor("spruce_planks");
      for (int u = 0; u < 25; u++) {
         r.f(u, 0, 0, u, 0, 8, u % 3 == 0 ? "dark_oak_planks" : "spruce_planks");
      }
      // the wall of drawers, a gallery shelf half way, ladders on a rail
      for (int u = 3; u <= 22; u++) {
         boolean post = (u - 3) % 5 == 4 || u == 3;
         for (int h = 1; h <= 7; h++) {
            r.s(u, h, 0, post ? "stripped_dark_oak_log" : h == 4 ? "dark_oak_slab top" : r.p(u, h, 0) < 30 ? "barrel s" : r.p(u, h, 0) < 66 ? "stripped_spruce_log z" : r.p(u, h, 0) < 84 ? "chiseled_bookshelf s" : "spruce_planks");
         }
         r.s(u, 8, 0, "dark_oak_stairs n top");
         if (!post && r.p(u, 5, 1) < 60) {
            r.s(u, 5, 0, r.p(u, 5, 2) < 50 ? "decorated_pot" : "potted_fern");
         }
      }
      r.col(6, 1, 1, 6, "ladder s");
      r.col(16, 1, 1, 6, "ladder s");
      // the counter with its scales; the way round it at the far end
      r.f(5, 1, 3, 18, 1, 3, "dark_oak_planks");
      r.f(5, 2, 3, 18, 2, 3, "polished_andesite_slab");
      r.f(4, 1, 1, 4, 1, 3, "dark_oak_planks");
      r.f(4, 2, 1, 4, 2, 3, "polished_andesite_slab");
      r.s(9, 2, 3, "dark_oak_planks");
      r.s(9, 3, 3, "lightning_rod up");
      r.s(9, 4, 3, "lightning_rod w");
      r.s(8, 4, 3, "chain");
      r.s(10, 4, 3, "chain");
      r.s(8, 3, 3, "heavy_weighted_pressure_plate");
      r.s(10, 3, 3, "heavy_weighted_pressure_plate");
      r.s(9, 4, 3, "waxed_copper_trapdoor");
      r.s(8, 4, 3, "waxed_copper_trapdoor");
      r.s(10, 4, 3, "waxed_copper_trapdoor");
      r.s(13, 2, 3, "dark_oak_planks");
      r.s(13, 3, 3, "brewing_stand has_bottle_0=true has_bottle_2=true");
      r.s(16, 2, 3, "dark_oak_planks");
      r.s(16, 3, 3, "lantern");
      r.s(6, 2, 3, "dark_oak_planks");
      r.s(6, 3, 3, "white_candle 3 lit");
      // a customer's bench and the ledger, then the hearth
      r.hearth(8, "s", "bricks", "brick", "dark_oak", "campfire");
      r.pot(7, 5, 7);
      r.s(9, 5, 7, "decorated_pot");
      r.chair(12, 8, "s", "spruce");
      r.chair(13, 8, "s", "spruce");
      r.s(4, 1, 8, "lectern n");
      r.s(3, 1, 8, "barrel up");
      r.candle(3, 2, 8, "", 2);
      // the still room under the window: copper pot, coil, receiving jar
      r.f(20, 1, 7, 22, 1, 8, "bricks");
      r.s(21, 1, 7, "campfire n lit");
      r.f(21, 2, 7, 21, 3, 8, "waxed_copper_block");
      r.s(21, 4, 7, "waxed_cut_copper_slab");
      r.s(21, 4, 8, "waxed_cut_copper");
      r.s(21, 5, 8, "lightning_rod up");
      r.s(22, 5, 8, "lightning_rod w");
      r.s(23, 5, 8, "waxed_copper_grate");
      r.s(23, 4, 8, "chain");
      r.s(23, 3, 8, "chain");
      r.s(23, 1, 8, "water_cauldron 2");
      r.s(20, 2, 8, "decorated_pot");
      r.table(23, 3, 23, 5, "dark_oak");
      r.s(23, 2, 3, "brewing_stand has_bottle_0=true");
      r.s(23, 2, 5, "potted_allium");
      r.s(23, 2, 4, "heavy_weighted_pressure_plate");
      // the store under the counter's end: the one chest that was still locked away
      r.s(20, 1, 1, "chest s");
      r.s(19, 1, 1, "barrel up");
      r.s(21, 1, 1, "barrel up");
      r.s(21, 2, 1, "barrel up");
      r.s(16, 1, 8, "composter 8");
      r.s(17, 1, 8, "hay_block x");
      r.s(16, 2, 8, "azalea");
      for (int u = 1; u < 25; u += 4) {
         r.f(u, 9, 0, u, 9, 8, "dark_oak_log z");
         r.f(u, 7, 2, u, 7, 7, "");
         for (int v = 2; v <= 6; v++) {
            if (r.p(u, 8, v) < 60) {
               r.s(u, 8, v, r.p(u, 8, v) < 30 ? "hanging_roots" : "cave_vines 25");
            }
            if (r.p(u, 8, v) >= 24 && r.p(u, 8, v) < 60) {
               r.s(u, 8, v, "cave_vines age=25");
            }
         }
      }
      r.hang(11, 5, 6, "lantern hang");
      r.hang(19, 5, 6, "lantern hang");
      r.hang(3, 5, 6, "lantern hang");
   }

   // ---- second floor: surgery ----

   /**
    * The operating theatre, two of the three surgery rooms thrown into one (25 by 19, v 0 to 18): standing tiers round three
    * sides, the table under a crown of lamps, an open floor between the door and the table.
    */
   private static void theatre(Room r) {
      for (int u = 0; u < 25; u++) {
         r.f(u, 1, 9, u, 9, 9, "");
      }
      r.f(-1, 1, 9, -1, 9, 9, "polished_tuff");
      r.floor("smooth_stone");
      r.checker(0, 5, 19, 13, 1, "calcite", "polished_andesite");
      r.f(0, 0, 0, 5, 0, 18, "polished_andesite");
      r.ring(0, 5, 19, 13, 0, "polished_deepslate");
      // the middle of the floor: rings round the table, and the drain
      for (int u = 7; u <= 19; u++) {
         for (int v = 5; v <= 13; v++) {
            double q = Math.hypot(u - 13, v - 9);
            if (q < 4.4) {
               r.s(u, 0, v, q > 3.5 ? "polished_deepslate" : q > 2.4 ? "smooth_quartz" : "white_concrete");
            }
         }
      }
      r.f(13, 0, 10, 13, 0, 12, "red_terracotta");
      r.f(12, 0, 9, 14, 0, 9, "white_terracotta");
      r.s(13, 0, 10, "waxed_oxidized_copper_grate");
      r.s(13, 0, 11, "smooth_stone");
      r.s(13, 0, 12, "smooth_stone");
      // the tiers
      for (int u = 5; u < 25; u++) {
         for (int v = 0; v < 19; v++) {
            int side = Math.min(v, 18 - v), q = Math.min(side, 24 - u);
            if (q > 4) {
               continue;
            }
            String back = q == 24 - u && q < side ? "w" : v < 9 ? "n" : "s";
            if (u == 5) {
               // steps up to the lower tier
               if (q == 1 || q == 3) {
                  r.s(u, 1, v, "polished_andesite_stairs w");
               } else if (q == 4) {
                  r.s(u, 1, v, "polished_deepslate");
                  r.s(u, 2, v, "polished_deepslate_wall");
                  r.s(u, 3, v, "white_candle 3 lit");
               }
               continue;
            }
            r.s(u, 1, v, q == 4 ? "polished_deepslate" : "stripped_dark_oak_log x");
            if (q == 4) {
               r.s(u, 2, v, "iron_bars");
            } else if (q == 3) {
               r.s(u, 1, v, "dark_oak_planks");
            } else if (q == 2) {
               r.s(u, 2, v, "dark_oak_stairs " + back);
            } else if (u == 6) {
               r.s(u, 2, v, q == 1 ? "polished_andesite_stairs w" : "polished_andesite");
            } else {
               r.s(u, 2, v, "dark_oak_planks");
               if (q == 0) {
                  r.s(u, 3, v, "dark_oak_stairs " + back);
               }
            }
         }
      }
      // one seat broken out of the front row, its wood on the floor below; a cloak left on another
      r.s(20, 2, 4, "iron_bars");
      r.s(15, 2, 16, "");
      r.s(16, 2, 15, "spruce_trapdoor");
      // the best seat, right opposite the door: the surgeon's case stands on it, in sight of the whole floor
      r.s(23, 3, 9, "chest e");
      // the walls above the tiers: pale panels, piers between the windows carrying the roof
      r.lining("s", 4, 9, 0, 0, NONE, "light_gray_concrete");
      for (int u : new int[] {7, 13, 19}) {
         for (int v : new int[] {0, 18}) {
            r.col(u, v, 3, 7, "polished_tuff");
            r.s(u, 7, v, "chiseled_tuff_bricks");
            r.f(u, 8, v, u, 9, v, "polished_tuff");
            r.s(u, 8, v == 0 ? 1 : 17, "polished_tuff_stairs " + (v == 0 ? "n" : "s") + " top");
         }
         r.f(u, 9, 1, u, 9, 17, "polished_tuff");
         r.s(u, 8, 0, "polished_tuff");
      }
      r.f(20, 9, 9, 24, 9, 9, "polished_tuff");
      // the lantern roof over the table: a pale ring stepping up
      for (int u = 7; u <= 19; u++) {
         for (int v = 3; v <= 15; v++) {
            double q = Math.hypot(u - 13, v - 9);
            if (q < 6.2) {
               r.s(u, 9, v, q > 5.1 ? "polished_deepslate" : q > 3.9 ? "white_concrete" : "");
            }
         }
      }
      // the crown of lamps, hung on four chains
      for (int u = 11; u <= 15; u++) {
         for (int v = 7; v <= 11; v++) {
            int q = Math.max(Math.abs(u - 13), Math.abs(v - 9));
            boolean corner = Math.abs(u - 13) == 2 && Math.abs(v - 9) == 2;
            if (q == 2 && !corner) {
               r.s(u, 7, v, "waxed_cut_copper_slab");
               r.s(u, 6, v, (u + v) % 2 == 0 ? "end_rod down" : "");
            }
         }
      }
      for (int[] at : new int[][] {{11, 8}, {15, 10}, {12, 11}, {14, 7}}) {
         r.col(at[0], at[1], 8, 9, "chain");
      }
      // the table, made ready: straps, a stool for the feet, trays laid out in order; one stand gone over
      r.f(12, 1, 9, 14, 1, 9, "smooth_quartz_slab top");
      r.s(12, 2, 9, "white_carpet");
      r.s(14, 1, 9, "smooth_quartz_stairs w top");
      r.s(13, 1, 8, "iron_trapdoor open n");
      r.s(12, 1, 8, "iron_trapdoor open n");
      r.s(12, 1, 10, "iron_trapdoor open s");
      r.f(11, 1, 6, 13, 1, 6, "polished_andesite_slab top");
      r.s(11, 2, 6, "heavy_weighted_pressure_plate");
      r.s(12, 2, 6, "heavy_weighted_pressure_plate");
      r.s(13, 2, 6, "brewing_stand has_bottle_0=true");
      r.s(16, 1, 9, "water_cauldron 1");
      r.s(16, 1, 11, "grindstone face=floor w");
      r.s(15, 1, 12, "iron_trapdoor");
      // the lecturer's desk by the entrance, turned to the seats; the door behind the stair is bricked up
      r.f(1, 1, 7, 1, 1, 8, "dark_oak_planks");
      r.s(1, 2, 7, "lectern w");
      r.s(1, 2, 8, "white_candle 4 lit");
      r.f(0, 1, 13, 0, 5, 16, "deepslate_bricks", "deepslate_bricks", "cracked_deepslate_bricks");
      r.f(0, 1, 17, 2, 1, 18, "dark_oak_planks");
      r.s(0, 2, 18, "decorated_pot");
      r.s(2, 2, 18, "white_wool");
      r.s(1, 2, 18, "brewing_stand has_bottle_1=true");
      // a black slate with the last case still chalked on it
      r.f(0, 2, 9, 0, 5, 12, "black_concrete");
      r.ring(0, 9, 0, 12, 6, "dark_oak_slab");
      r.f(0, 1, 9, 0, 1, 12, "dark_oak_planks");
      r.s(1, 4, 10, "birch_button face=wall w");
      r.s(1, 4, 11, "birch_button face=wall w");
      r.s(1, 3, 10, "birch_button face=wall w");
      r.f(0, 1, 0, 3, 1, 0, "polished_andesite");
      r.s(1, 1, 0, "water_cauldron 3");
      r.s(3, 1, 0, "water_cauldron 2");
      r.s(0, 2, 0, "white_wool");
      r.lamp(3, 3, 6);
      r.lamp(3, 14, 6);
      r.hang(22, 9, 7, "soul_lantern hang");
      r.hang(10, 2, 7, "soul_lantern hang");
      r.hang(16, 16, 7, "soul_lantern hang");
   }

   /** Where the instruments were boiled and the living were made ready: copper, green tile, gowns on their pegs, no window light to speak of. */
   private static void instruments(Room r) {
      r.floor("polished_deepslate", "deepslate_tiles");
      r.checker(1, 1, 23, 7, 1, "polished_deepslate", "tuff_bricks");
      r.lining("n", 1, 4, 0, 0, NONE, "dark_prismarine", "green_terracotta", "green_terracotta");
      r.lining("n", 5, 9, 0, 0, NONE, "tuff_bricks");
      r.lining("w", 1, 9, 3, 7, new int[] {0, 5, 6}, "tuff_bricks");
      for (int u = 0; u < 25; u++) {
         r.f(u, 8, 0, u, 9, 8, u % 6 == 2 ? "polished_deepslate" : "deepslate_tiles");
         if (u % 6 != 2) {
            r.f(u, 8, 2, u, 8, 6, "");
            r.s(u, 8, 1, "deepslate_tile_stairs n top");
            r.s(u, 8, 7, "deepslate_tile_stairs s top");
         }
      }
      // the scrub trough and its taps; gowns above the bench opposite
      r.f(4, 1, 1, 10, 1, 1, "polished_andesite");
      for (int u : new int[] {5, 7, 9}) {
         r.s(u, 1, 1, "water_cauldron " + (u == 7 ? 1 : 3));
         r.s(u, 2, 1, "tripwire_hook s");
      }
      r.f(4, 4, 1, 10, 4, 1, "waxed_weathered_copper_trapdoor top");
      r.s(4, 5, 1, "white_candle 2 lit");
      r.f(4, 5, 8, 10, 5, 8, "stripped_dark_oak_log x");
      for (int u : new int[] {4, 6, 8, 10}) {
         r.s(u, 4, 7, u == 8 ? "tripwire_hook n" : (u == 6 ? "green" : "light_gray") + "_wall_banner n");
      }
      r.f(4, 1, 8, 10, 1, 8, "dark_oak_slab");
      r.s(9, 1, 7, "light_gray_carpet");
      // the steriliser: a long copper chest over coals, lid propped, pipes to the ceiling
      r.f(13, 1, 0, 18, 1, 2, "deepslate_bricks");
      r.s(14, 1, 2, "soul_campfire s lit");
      r.s(17, 1, 2, "soul_campfire s lit");
      r.f(13, 2, 0, 18, 3, 1, "waxed_weathered_cut_copper");
      r.f(13, 2, 2, 18, 2, 2, "waxed_weathered_copper_grate");
      r.f(13, 4, 1, 18, 4, 1, "waxed_weathered_copper_trapdoor open s");
      for (int u : new int[] {13, 18}) {
         r.col(u, 0, 4, 9, "waxed_oxidized_cut_copper");
      }
      r.f(14, 6, 0, 17, 6, 0, "waxed_oxidized_cut_copper");
      // the glass cases: each blade had its place, and most are gone
      for (int u = 13; u <= 20; u++) {
         boolean post = u == 13 || u == 20;
         r.f(u, 1, 8, u, 1, 8, "dark_oak_planks");
         for (int h = 2; h <= 5; h++) {
            r.s(u, h, 8, post ? "dark_oak_planks" : r.p(u, h, 8) < 28 ? "end_rod n" : r.p(u, h, 8) < 45 ? "lightning_rod n" : r.p(u, h, 8) < 55 ? "tripwire_hook n" : "");
            r.s(u, h, 7, post ? "dark_oak_planks" : u == 17 && h < 5 ? "" : "glass_pane");
         }
         r.s(u, 1, 7, "dark_oak_planks");
         r.f(u, 6, 7, u, 6, 8, "dark_oak_slab");
      }
      // a trolley waits at the end with a sheet drawn up over it, and beside it the box nobody came back for
      r.f(21, 1, 3, 23, 1, 3, "iron_trapdoor top");
      r.f(21, 2, 3, 23, 2, 3, "white_carpet");
      r.s(23, 2, 3, "white_wool");
      r.s(23, 1, 1, "chest e");
      r.s(22, 1, 1, "barrel up");
      r.candle(22, 2, 1, "white", 1);
      r.s(23, 1, 6, "dark_oak_slab top");
      r.s(23, 2, 6, "brewing_stand");
      r.hang(7, 4, 6, "soul_lantern hang");
      r.hang(15, 5, 6, "lantern hang");
      r.hang(21, 5, 6, "soul_lantern hang");
      r.glow(2, 5, 4, 8);
   }

   // ---- third floor: the upper ward ----

   /** The long ward, almost empty: bare iron frames, boards up, the roof come through at one end, and one bed still made. */
   private static void longWard(Room r) {
      r.floor("spruce_planks", "spruce_planks", "stripped_spruce_log x", "stripped_spruce_log x", "stripped_oak_log x");
      r.lining("n", 1, 2, 0, 0, NONE, "stripped_spruce_log x");
      r.lining("n", 3, 8, 3, 7, new int[] {10, 11, 16, 17, 22, 23}, "calcite", "calcite", "calcite", "calcite", "calcite", "diorite", "tuff");
      r.rafters(0, 4, "stripped_spruce_log");
      for (int u = 2; u < 25; u += 4) {
         r.s(u, 9, 4, "spruce_slab top");
      }
      r.f(0, 8, 4, 24, 8, 4, "stripped_dark_oak_log x");
      for (int u : new int[] {4, 12, 20}) {
         r.s(u, 7, 4, "dark_oak_fence");
         r.s(u, 8, 3, "dark_oak_stairs s top");
         r.s(u, 8, 5, "dark_oak_stairs n top");
      }
      r.s(4, 7, 4, "");
      // the frames
      r.cot(4, 8, "s");
      r.cot(8, 1, "n");
      r.cot(9, 8, "s");
      r.cot(20, 8, "s");
      r.s(9, 2, 8, "white_carpet");
      r.s(9, 1, 6, "iron_trapdoor open n");
      // the bed that was kept, by the window, a chair drawn up to it, the flowers dead
      r.bed(23, 4, "w", "white");
      r.s(23, 1, 3, "spruce_slab top");
      r.s(23, 2, 3, "potted_dead_bush");
      r.s(23, 1, 5, "spruce_slab top");
      r.s(23, 2, 5, "white_candle 1 lit");
      r.chair(21, 6, "s", "spruce");
      r.rug(21, 3, 22, 5, "light_gray", "light_gray");
      // days counted on the wall over the third frame
      for (int v = 0; v < 1; v++) {
         for (int u = 13; u <= 18; u++) {
            r.s(u, 3, 7, r.p(u, 3, 7) < 80 ? "polished_blackstone_button face=wall n" : "");
            r.s(u, 4, 7, r.p(u, 4, 7) < 60 ? "polished_blackstone_button face=wall n" : "");
         }
      }
      r.f(13, 2, 8, 18, 5, 8, "calcite");
      r.f(13, 1, 8, 18, 1, 8, "stripped_spruce_log x");
      r.f(13, 6, 8, 18, 6, 8, "spruce_slab");
      // where the ceiling came down
      r.s(5, 1, 1, "spruce_planks");
      r.s(6, 1, 1, "stripped_spruce_log x");
      r.s(5, 1, 2, "spruce_slab");
      r.s(4, 1, 1, "tuff_brick_slab");
      r.s(6, 2, 1, "spruce_slab");
      r.f(4, 9, 0, 4, 9, 2, "");
      r.s(4, 9, 3, "stripped_spruce_log z");
      r.s(5, 10, 1, "deepslate_tiles");
      r.s(5, 10, 2, "");
      r.s(6, 9, 1, "hanging_roots");
      r.s(5, 9, 2, "cobweb");
      r.s(3, 1, 0, "cobweb");
      // torn linen on a rail between two frames that stand no more
      for (int v : new int[] {6, 7, 8}) {
         r.s(11, 4, v, "iron_bars");
         r.s(11, 3, v, v == 7 ? "" : "white_stained_glass_pane");
      }
      r.s(11, 2, 8, "white_stained_glass_pane");
      r.s(11, 1, 8, "white_stained_glass_pane");
      // and what one of them hid behind it
      r.s(12, 1, 8, "chest n");
      r.hang(8, 4, 6, "soul_lantern hang");
      r.s(14, 1, 1, "spruce_slab top");
      r.s(14, 2, 1, "white_candle 2 lit");
      r.s(13, 1, 1, "spruce_stairs e");
      r.glow(17, 5, 4, 7);
      r.webs(70);
   }

   /**
    * The watch room. Its glass looks north into the long ward and south into three cells. The stair to this floor comes up
    * against its door, so a way in from the ward was opened beside the glass.
    */
   private static void watchRoom(Room r) {
      r.floor("deepslate_tiles", "polished_deepslate");
      r.f(0, 0, 2, 24, 0, 2, "polished_andesite");
      // the wall to the ward: a long observation window and an open doorway
      r.f(5, 3, -1, 18, 5, -1, "light_gray_stained_glass_pane");
      r.f(5, 2, -1, 18, 2, -1, "stripped_spruce_log x");
      r.f(5, 6, -1, 18, 6, -1, "stripped_spruce_log x");
      r.s(9, 4, -1, "");
      r.s(10, 4, -1, "");
      r.s(9, 3, -1, "");
      r.f(1, 1, -1, 3, 3, -1, "");
      r.f(0, 1, -1, 0, 4, -1, "stripped_spruce_log");
      r.f(4, 1, -1, 4, 6, -1, "stripped_spruce_log");
      r.s(1, 4, -1, "spruce_stairs e top");
      r.s(3, 4, -1, "spruce_stairs w top");
      r.s(2, 4, -1, "spruce_slab top");
      r.f(1, 5, -1, 3, 5, -1, "stripped_spruce_log x");
      // a low dark ceiling; the cells beyond are higher and paler
      r.f(0, 6, 0, 24, 9, 4, "deepslate_bricks");
      r.f(0, 6, 1, 24, 6, 3, "deepslate_tile_slab top");
      // the watchers' long desk under the ward window, and their chairs, all turned the other way now
      r.f(6, 1, 0, 17, 1, 0, "spruce_slab top");
      for (int u : new int[] {7, 11, 15}) {
         r.s(u, 1, 1, u == 11 ? "spruce_stairs n" : "spruce_stairs s");
      }
      r.s(7, 2, 0, "white_candle 1 lit");
      r.s(9, 2, 0, "light_gray_carpet");
      r.s(12, 2, 0, "lectern s");
      r.s(15, 2, 0, "white_candle 3");
      r.f(20, 1, 0, 23, 3, 0, "bookshelf", "bookshelf", "chiseled_bookshelf s", "spruce_planks");
      r.f(20, 4, 0, 23, 4, 0, "spruce_slab");
      // the cells
      r.f(0, 1, 5, 24, 1, 5, "polished_deepslate");
      r.f(0, 2, 5, 24, 4, 5, "glass_pane");
      r.f(0, 5, 5, 24, 9, 5, "deepslate_bricks");
      for (int u : new int[] {0, 1, 8, 9, 16, 17, 24}) {
         r.f(u, 1, 5, u, 9, 5, "polished_deepslate");
         if (u != 1 && u != 9 && u != 17) {
            r.f(u, 1, 6, u, 9, 8, "deepslate_bricks");
         }
      }
      r.f(1, 8, 6, 23, 9, 8, "deepslate_bricks");
      for (int u : new int[] {8, 16}) {
         r.f(u, 1, 6, u, 9, 8, "deepslate_bricks");
      }
      for (int a : new int[] {1, 9, 17}) {
         r.f(a, 1, 6, a + 6, 7, 8, "");
         r.f(a, 0, 6, a + 6, 0, 8, "calcite");
         r.f(a, 1, 8, a + 6, 7, 8, "calcite");
         r.f(a + 1, 1, 5, a + 1, 3, 5, "");
         r.s(a + 1, 1, 5, "iron_door s half=lower open");
         r.s(a + 1, 2, 5, "iron_door s half=upper open");
         r.s(a + 1, 3, 5, "polished_deepslate");
         r.s(a + 3, 7, 6, "end_rod down");
         r.s(a + 3, 7, 6, a == 9 ? "end_rod down" : "");
      }
      // the first: tidy, a child's
      r.bed(6, 7, "w", "light_blue");
      r.rug(3, 6, 4, 7, "yellow", "yellow");
      r.s(3, 2, 7, "");
      r.s(2, 1, 7, "note_block");
      r.s(2, 2, 7, "white_candle 1 lit");
      r.s(4, 3, 7, "yellow_wall_banner n");
      r.s(7, 1, 6, "flower_pot");
      // the toy chest, in the corner the watchers could not see
      r.s(1, 1, 7, "chest n");
      // the second: every wall marked, the bed stood on end against the door side
      for (int u = 9; u <= 15; u++) {
         for (int h = 1; h <= 5; h++) {
            if (r.p(u, h, 7) < 62) {
               r.s(u, h, 7, "polished_blackstone_button face=wall n");
            }
         }
      }
      r.s(15, 1, 6, "iron_trapdoor open e");
      r.s(15, 2, 6, "iron_trapdoor open e");
      r.s(13, 1, 6, "cauldron");
      // the third: opened from the inside
      r.f(19, 2, 5, 22, 4, 5, "");
      r.s(19, 4, 5, "glass_pane");
      r.s(22, 2, 5, "glass_pane");
      r.s(20, 1, 5, "polished_deepslate_slab");
      r.s(21, 1, 5, "");
      r.s(18, 1, 5, "");
      r.s(18, 2, 5, "");
      r.s(18, 1, 5, "iron_door s half=lower open");
      r.s(18, 2, 5, "iron_door s half=upper open");
      r.s(20, 1, 4, "cobbled_deepslate_slab");
      r.s(21, 1, 3, "glass_pane");
      r.s(21, 1, 3, "light_gray_carpet");
      r.f(18, 0, 6, 23, 0, 8, "calcite", "tuff", "coal_block", "tuff");
      r.f(17, 1, 8, 23, 5, 8, "calcite", "tuff", "blackstone", "deepslate_bricks");
      r.s(22, 1, 7, "soul_campfire n lit=false");
      r.s(23, 1, 7, "chain x");
      r.s(23, 1, 6, "chain x");
      r.s(21, 7, 7, "soul_lantern hang");
      r.s(12, 5, 2, "soul_lantern hang");
      r.s(3, 5, 2, "lantern hang");
      r.s(22, 5, 2, "soul_lantern hang");
   }

   /** The belongings of those who never came back for them, shelf upon shelf, and a candle for each name. */
   private static void belongings(Room r) {
      r.floor("dark_oak_planks", "dark_oak_planks", "dark_oak_planks", "spruce_planks");
      r.rafters(2, 5, "dark_oak_log");
      // shelves on the north wall, posts every five
      for (int u = 3; u <= 22; u++) {
         boolean post = (u - 2) % 5 == 0;
         for (int h = 1; h <= 7; h++) {
            int q = r.p(u, h, 0);
            r.s(u, h, 0, post ? "stripped_dark_oak_log" : h % 2 == 1 ? (q < 22 ? "barrel s" : q < 38 ? "brown_wool" : q < 50 ? "decorated_pot" : q < 60 ? "gray_wool" : q < 70 ? "stripped_oak_log x" : q < 78 ? "bookshelf" : "")
                  : "dark_oak_trapdoor top");
         }
         r.s(u, 8, 0, "dark_oak_slab");
      }
      // under the dormer side: the same, lower, and the things that did not fit
      for (int u : new int[] {5, 6, 7, 10, 11, 12}) {
         r.s(u, 1, 8, r.p(u, 1, 8) < 50 ? "barrel n" : "stripped_oak_log x");
         r.s(u, 2, 8, r.p(u, 2, 8) < 40 ? "brown_wool" : "dark_oak_trapdoor");
         r.s(u, 3, 8, r.p(u, 3, 8) < 40 ? "decorated_pot" : "");
      }
      r.s(8, 1, 8, "loom n");
      r.s(9, 1, 8, "note_block");
      r.s(9, 2, 8, "potted_dead_bush");
      // two boots and a stick, a birdcage, a cradle
      r.s(13, 1, 8, "spruce_fence");
      r.s(3, 1, 8, "jukebox");
      r.f(3, 2, 8, 3, 3, 8, "iron_bars");
      r.s(3, 4, 8, "smooth_stone_slab");
      r.s(4, 1, 8, "oak_stairs w");
      // the clerk's table in the middle, the register open, his chair pushed back
      r.table(9, 4, 12, 4, "dark_oak");
      r.s(10, 2, 4, "lectern s");
      r.s(12, 2, 4, "white_candle 2 lit");
      r.s(9, 2, 4, "brown_carpet");
      r.s(10, 1, 6, "spruce_stairs s");
      r.rug(8, 3, 13, 5, "gray", "gray");
      // the candles: a stepped stand under the west window, most burned out
      for (int step = 0; step < 3; step++) {
         for (int v = 2; v <= 7; v++) {
            int u = 21 + step;
            if (step > 0) {
               r.f(u, 1, v, u, step, v, "polished_blackstone_bricks");
            }
            r.s(u, step + 1, v, "polished_blackstone_brick_slab");
            r.s(u, step + 1, v, step == 0 ? "polished_blackstone_brick_stairs w" : "polished_blackstone_bricks");
            int q = r.p(u, step + 2, v);
            if (step > 0) {
               r.s(u, step + 2, v, q < 30 ? "white_candle " + (1 + q % 4) + " lit" : q < 90 ? "white_candle " + (1 + q % 4) : "");
            }
         }
      }
      r.s(22, 1, 1, "chest s");
      r.s(23, 1, 1, "barrel up");
      r.s(21, 1, 1, "brown_wool");
      r.hang(6, 4, 6, "lantern hang");
      r.hang(17, 4, 6, "soul_lantern hang");
      r.glow(12, 6, 6, 6);
      r.webs(80);
   }
}
