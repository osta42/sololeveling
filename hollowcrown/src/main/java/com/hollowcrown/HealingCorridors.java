package com.hollowcrown;

import com.hollowcrown.HealingCanvas.Room;

/**
 * The healing wing's corridors, one for each storey of each block. u 0 to 4 across (0 the courtyard windows, 4 the room
 * doors), v runs south. Blocks B and C keep u 1 to 3 clear; block A keeps everything clear round its stairs, whose shafts
 * get a thin rail that stands in nobody's way.
 */
final class HealingCorridors {
   private HealingCorridors() {
   }

   static void draw(HealingCanvas c, Citadel.Block b, int k) {
      Room r = c.room(30, c.z1, 5, c.z2 - c.z1 + 1);
      if (b.id() == Citadel.A) {
         switch (k) {
            case 0 -> hall(r);
            case 1 -> tiled(r);
            case 2 -> cold(r);
            default -> derelict(r);
         }
      } else if (b.id() == Citadel.B) {
         switch (k) {
            case 0 -> panelled(r);
            case 1 -> carpeted(r);
            default -> mourning(r);
         }
      } else if (k == 0) {
         kitchenPassage(r);
      } else {
         guestPassage(r);
      }
      if (b.id() == Citadel.A) {
         shafts(c, r, k);
      }
   }

   /** Keeps the stairs' own columns and landings empty and rails the open sides of the shaft that comes up from below. */
   private static void shafts(HealingCanvas c, Room r, int k) {
      for (int u = 0; u < 5; u++) {
         for (int v = -1; v <= r.d; v++) {
            int z = c.z1 + v;
            for (int j : new int[] {k, k - 1}) {
               if (j >= 0 && CitadelWings.flight(Citadel.A, 30 + u, z, j) > 0) {
                  r.f(u, 1, v, u, 9, v, "");
                  if (j == k - 1) {
                     r.s(u, 0, v, "");
                     if (u == 1) {
                        r.s(u, 1, v, "dark_oak_trapdoor open e");
                     } else if (u == 3) {
                        r.s(u, 1, v, "dark_oak_trapdoor open w");
                     }
                  }
               }
            }
         }
      }
      // the head and foot of each flight
      int[][] ends = {{0, 13, 25}, {0, 25, 37}, {3, 26, 37}};
      for (int j : new int[] {k, k - 1}) {
         if (j >= 0 && j < 3) {
            for (int e = 1; e <= 2; e++) {
               r.f(ends[j][0], 1, ends[j][e] - c.z1, ends[j][0] + 1, 6, ends[j][e] - c.z1, "");
            }
         }
      }
   }

   /** Corbels and a beam across the passage: nothing stands on the floor. */
   private static void rib(Room r, int v, String body, String stair) {
      r.s(0, 7, v, stair + "_stairs e top");
      r.s(4, 7, v, stair + "_stairs w top");
      r.f(0, 8, v, 0, 9, v, body);
      r.f(4, 8, v, 4, 9, v, body);
      r.s(1, 8, v, stair + "_stairs e top");
      r.s(3, 8, v, stair + "_stairs w top");
      r.f(1, 9, v, 3, 9, v, body);
   }

   private static void vault(Room r, String body, String stair, String field) {
      for (int v = 0; v < r.d; v++) {
         if (r.at(2, 9, v) == null) {
            r.s(0, 9, v, body);
            r.s(4, 9, v, body);
            r.s(0, 8, v, stair + "_stairs e top");
            r.s(4, 8, v, stair + "_stairs w top");
            r.s(1, 9, v, stair + "_stairs e top");
            r.s(3, 9, v, stair + "_stairs w top");
            r.s(2, 9, v, field);
         }
      }
   }

   /** The entrance hall of the hospital: pale vaults, the three coloured lines that lead to triage. */
   private static void hall(Room r) {
      r.checker(0, 0, 4, r.d - 1, 1, "smooth_stone", "polished_andesite");
      String[] line = {"lime_terracotta", "yellow_terracotta", "red_terracotta"};
      for (int i = 0; i < 3; i++) {
         r.f(1 + i, 0, 0, 1 + i, 0, 13 + i, line[i]);
         r.f(1 + i, 0, 13 + i, 4, 0, 13 + i, line[i]);
      }
      for (int v = 1; v < r.d; v += 5) {
         rib(r, v, "stone_bricks", "stone_brick");
      }
      vault(r, "calcite", "diorite", "calcite");
      for (int v : new int[] {3, 13, 23}) {
         r.lamp(2, v, 6);
      }
      r.chair(0, 14, "e", "spruce");
      r.chair(0, 15, "e", "spruce");
      r.chair(0, 17, "e", "spruce");
      r.s(0, 1, 16, "barrel up");
      r.pot(0, 2, 16);
      r.chair(0, 20, "e", "spruce");
      r.chair(0, 21, "e", "spruce");
      r.s(0, 1, 26, "spruce_planks");
      r.pot(0, 2, 26);
   }

   private static void tiled(Room r) {
      r.checker(0, 0, 4, r.d - 1, 2, "calcite", "smooth_stone");
      r.f(4, 0, 0, 4, 0, r.d - 1, "dark_prismarine");
      r.f(0, 0, 0, 0, 0, r.d - 1, "dark_prismarine");
      for (int v = 3; v < r.d; v += 7) {
         r.f(0, 9, v, 4, 9, v, "stripped_birch_log x");
         r.s(0, 8, v, "birch_stairs e top");
         r.s(4, 8, v, "birch_stairs w top");
      }
      r.lamp(2, 2, 6);
      r.lamp(3, 13, 6);
      r.lamp(2, 27, 6);
      // a trolley by the wall
      r.s(4, 1, 9, "polished_andesite_slab top");
      r.s(4, 2, 9, "white_carpet");
      r.s(4, 1, 20, "polished_andesite_slab top");
      r.s(4, 2, 20, "brewing_stand has_bottle_0=true");
      r.s(0, 1, 26, "birch_planks");
      r.pot(0, 2, 26);
   }

   private static void cold(Room r) {
      r.f(0, 0, 0, 4, 0, r.d - 1, "polished_deepslate", "tuff_bricks", "polished_deepslate");
      r.f(2, 0, 0, 2, 0, r.d - 1, "polished_andesite");
      for (int v = 2; v < r.d; v += 6) {
         rib(r, v, "polished_deepslate", "polished_deepslate");
      }
      // two stretchers left in a line; the sheet has been drawn right up on one
      r.f(4, 1, 7, 4, 1, 9, "iron_trapdoor top");
      r.f(4, 2, 7, 4, 2, 9, "white_carpet");
      r.f(0, 1, 26, 0, 1, 27, "iron_trapdoor top");
      r.hang(2, 5, 6, "soul_lantern hang");
      r.hang(1, 26, 6, "soul_lantern hang");
      r.s(0, 1, 2, "polished_andesite");
      r.s(0, 2, 2, "white_candle 2 lit");
   }

   private static void derelict(Room r) {
      r.f(0, 0, 0, 4, 0, r.d - 1, "spruce_planks", "stripped_spruce_log x", "spruce_planks", "stripped_oak_log x");
      for (int v = 1; v < r.d; v += 4) {
         r.f(0, 9, v, v == 9 ? 1 : 4, 9, v, "stripped_spruce_log x");
      }
      r.s(0, 1, 3, "spruce_planks");
      r.s(0, 1, 4, "spruce_slab");
      r.s(4, 1, 1, "iron_trapdoor open n");
      r.s(4, 1, 0, "chest e"); // pushed into the dead end, a cot frame stood up in front of it
      r.s(0, 2, 3, "white_candle 1 lit");
      r.s(4, 8, 9, "cobweb");
      r.s(0, 8, 5, "cobweb");
      r.s(0, 8, 22, "cobweb");
      r.s(2, 1, 9, "light_gray_carpet");
      r.s(0, 1, 14, "oak_stairs s");
      r.s(0, 1, 20, "cobweb");
      r.hang(1, 13, 6, "soul_lantern hang");
      r.s(0, 1, 27, "potted_dead_bush");
      r.glow(1, 5, 25, 7);
   }

   private static void panelled(Room r) {
      r.f(0, 0, 0, 4, 0, r.d - 1, "smooth_stone");
      r.f(1, 0, 0, 3, 0, r.d - 1, "spruce_planks");
      for (int v = 3; v < r.d; v += 7) {
         r.f(0, 9, v, 4, 9, v, "stripped_spruce_log x");
         r.f(0, 8, v, 4, 8, v, "");
         r.s(0, 8, v, "spruce_stairs e top");
         r.s(4, 8, v, "spruce_stairs w top");
         r.hang(2, v, 6, "lantern hang");
      }
      for (int v : new int[] {1, 2, 9, 10, 22, 23, 29, 30}) {
         r.chair(0, v, "e", "spruce");
      }
      for (int v : new int[] {3, 11, 24}) {
         r.s(0, 1, v, "spruce_planks");
         r.pot(0, 2, v);
      }
      // a signboard hung over each pair of doors
      for (int v : new int[] {4, 15, 26}) {
         r.s(4, 5, v, "birch_trapdoor open e");
         r.s(4, 5, v + 1, "birch_trapdoor open e");
      }
   }

   private static void carpeted(Room r) {
      r.f(0, 0, 0, 4, 0, r.d - 1, "dark_oak_planks");
      for (int v = 0; v < r.d; v += 6) {
         rib(r, v, "dark_oak_planks", "dark_oak");
      }
      r.f(1, 1, 0, 1, 1, r.d - 1, "gray_carpet");
      r.f(2, 1, 0, 2, 1, r.d - 1, "light_blue_carpet");
      r.f(3, 1, 0, 3, 1, r.d - 1, "gray_carpet");
      for (int v : new int[] {3, 15, 27}) {
         r.hang(2, v, 6, "lantern hang");
      }
      for (int v : new int[] {2, 9, 22, 29}) {
         r.s(0, 1, v, "dark_oak_slab top");
         r.deadPot(0, 2, v);
      }
      r.chair(0, 10, "e", "dark_oak");
      r.chair(0, 23, "e", "dark_oak");
      r.f(4, 3, 9, 4, 5, 10, "light_blue_terracotta", "white_terracotta");
      r.f(4, 3, 20, 4, 5, 21, "yellow_terracotta", "orange_terracotta");
      r.f(4, 6, 9, 4, 6, 10, "dark_oak_slab");
      r.f(4, 6, 20, 4, 6, 21, "dark_oak_slab");
      r.f(4, 2, 9, 4, 2, 10, "dark_oak_slab top");
      r.f(4, 2, 20, 4, 2, 21, "dark_oak_slab top");
   }

   private static void mourning(Room r) {
      r.f(0, 0, 0, 4, 0, r.d - 1, "polished_blackstone", "polished_blackstone", "polished_deepslate");
      for (int v = 2; v < r.d; v += 7) {
         rib(r, v, "polished_blackstone_bricks", "polished_blackstone_brick");
      }
      // black cloth on the inner wall between the doors
      for (int a : new int[] {8, 11, 19, 22}) {
         r.f(4, 4, a, 4, 7, a, "black_wool");
         r.s(4, 3, a, "black_stained_glass_pane");
      }
      r.f(2, 1, 0, 2, 1, r.d - 1, "black_carpet");
      r.hang(2, 5, 6, "lantern hang");
      r.hang(2, 26, 6, "soul_lantern hang");
      r.s(0, 1, 9, "polished_blackstone");
      r.s(0, 2, 9, "white_candle 3 lit");
      r.s(0, 1, 16, "polished_blackstone");
      r.s(0, 2, 16, "potted_wither_rose");
      r.s(0, 1, 22, "polished_blackstone");
      r.s(0, 2, 22, "white_candle 2");
      r.s(0, 8, 13, "cobweb");
      r.s(4, 8, 30, "cobweb");
   }

   private static void kitchenPassage(Room r) {
      r.f(0, 0, 0, 4, 0, r.d - 1, "stone_bricks", "cobblestone", "polished_andesite", "stone_bricks");
      for (int v = 1; v < r.d; v += 5) {
         r.f(0, 9, v, 4, 9, v, "dark_oak_log x");
         r.s(0, 8, v, "dark_oak_stairs e top");
         r.s(4, 8, v, "dark_oak_stairs w top");
      }
      r.hang(2, 6, 6, "lantern hang");
      r.hang(2, 16, 6, "lantern hang");
      r.s(0, 1, 2, "composter 7");
      r.s(0, 1, 3, "barrel up");
      r.s(0, 1, 8, "hay_block z");
      r.s(0, 1, 9, "pumpkin");
      r.s(0, 1, 12, "spruce_planks");
      r.s(0, 2, 12, "decorated_pot");
      r.s(0, 1, 13, "spruce_stairs e");
      r.s(0, 1, 14, "spruce_stairs e");
      for (int v : new int[] {8, 9, 11, 12}) {
         r.s(4, 3, v, "tripwire_hook e");
      }
   }

   private static void guestPassage(Room r) {
      r.f(0, 0, 0, 4, 0, r.d - 1, "dark_oak_planks");
      for (int v = 1; v < r.d; v += 5) {
         rib(r, v, "stripped_dark_oak_log", "dark_oak");
         r.s(2, 9, v, "gold_block");
      }
      vault(r, "dark_oak_planks", "dark_oak", "red_terracotta");
      r.f(1, 1, 0, 3, 1, r.d - 1, "red_carpet");
      r.hang(2, 4, 6, "lantern hang");
      r.hang(2, 14, 6, "lantern hang");
      for (int v : new int[] {2, 9, 18}) {
         r.s(0, 1, v, "dark_oak_planks");
         r.pot(0, 2, v);
      }
      r.s(4, 1, 10, "dark_oak_planks");
      r.s(4, 2, 10, "decorated_pot");
      r.s(4, 5, 10, "red_wall_banner e");
   }
}
