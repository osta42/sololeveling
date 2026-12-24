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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Inside the east, research wing: which room stands where, its inner walls, floors and corridors. The rooms themselves
 * are in {@link ResearchGround}, {@link ResearchLabs} and {@link ResearchUpper}, one method each; the list with
 * bounds, purpose and chests is docs/overhaul/int-east.md.
 */
final class ResearchRooms {
   /** The blocks a room fills, corner to corner, and its number in the block (0 north; E counts its inner rooms 0 to 2, outer 3 to 5). */
   private static int[] bounds(Citadel.Block b, int x, int z) {
      int x1 = 36, x2 = b.x2() - 2, n = 0;
      if (b.id() == Citadel.E) {
         if (x < 54) {
            x2 = 53;
         } else {
            x1 = 55;
            n = 3;
         }
      }
      int z1 = b.z1() + 2, z2 = b.z2() - 2;
      for (int c : CitadelWings.crosses(b.id())) {
         if (z < c) {
            z2 = c - 1;
            break;
         }
         z1 = c + 1;
         n++;
      }
      return new int[] {x1, x2, z1, z2, n};
   }

   /** One block of a room, before doorways are cleared and iron and fences joined up. */
   private static BlockState room(Spot s, int n) {
      int id = s.b.id();
      if (id == Citadel.D) {
         return switch (s.k * 3 + n) {
            case 0 -> ResearchGround.reception(s);
            case 1 -> ResearchGround.waiting(s);
            case 2 -> ResearchGround.records(s);
            case 3 -> ResearchLabs.stills(s);
            case 4 -> ResearchLabs.laboratory(s);
            case 5 -> ResearchLabs.potions(s);
            case 6 -> ResearchUpper.engine(s);
            case 7 -> ResearchUpper.breach(s);
            case 8 -> ResearchUpper.proving(s);
            case 9 -> ResearchUpper.study(s);
            case 10 -> ResearchUpper.chamber(s);
            default -> ResearchUpper.collection(s);
         };
      }
      if (id == Citadel.E) {
         return switch (s.k * 6 + n) {
            case 0 -> ResearchGround.ingredients(s);
            case 1 -> ResearchGround.equipment(s);
            case 2 -> ResearchGround.cage(s);
            case 3 -> ResearchGround.cold(s);
            case 4 -> ResearchGround.loading(s);
            case 5 -> ResearchGround.broken(s);
            case 6 -> ResearchLabs.energy(s);
            case 7 -> ResearchLabs.minerals(s);
            case 8 -> ResearchLabs.artifacts(s);
            case 9 -> ResearchLabs.bones(s);
            case 10 -> ResearchLabs.enchantment(s);
            case 11 -> ResearchLabs.optics(s);
            case 12 -> ResearchUpper.threshold(s);
            case 13 -> ResearchUpper.sealed(s);
            case 14 -> ResearchUpper.treatment(s);
            case 15 -> ResearchUpper.cells(s);
            case 16 -> ResearchUpper.circle(s);
            default -> ResearchUpper.vaultRoom(s);
         };
      }
      return switch (s.k * 2 + n) {
         case 0 -> ResearchGround.apothecary(s);
         case 1 -> ResearchGround.herbs(s);
         case 2 -> ResearchLabs.archives(s);
         default -> ResearchLabs.scriptorium(s);
      };
   }

   /** Where a room must be walked into: before every door, and before the openings to the bay, the turret and the garden. */
   private static boolean way(Spot s) {
      int id = s.b.id();
      if (s.h > 4) {
         return false;
      }
      if (s.v >= 4 && s.v <= 5 && (s.u <= 2 || id == Citadel.E && s.x <= 53 && s.e <= 2)) {
         return true;
      }
      return id == Citadel.E && s.k < 2 && s.x == 72 && s.z >= 56 && s.z <= 63 || id == Citadel.FF && s.k == 0 && s.x >= 57 && s.z >= 99;
   }

   /** Lanterns on brackets either side of the door, on the inner end walls of every room but the circle. */
   private static boolean bracket(Spot s, int n) {
      return (s.v == 2 || s.v == 7) && (s.u == 0 || s.b.id() == Citadel.E && s.x == 53) && !(s.b.id() == Citadel.E && s.k == 2 && n == 4);
   }

   private static BlockState raw(Citadel.Block b, int x, int z, int k, int h) {
      if (x < 36 || z < b.z1() + 2 || z > b.z2() - 2 || x > b.x2() - 2 || CitadelWings.crossWall(b.id(), z) || b.id() == Citadel.E && x == 54) {
         return Citadel.INNER; // a wall: something to join to
      }
      if (h < 1 || h > 9) {
         return Citadel.PLANKS;
      }
      int[] r = bounds(b, x, z);
      Spot s = Spot.of(b, x, z, k, h, r[0], r[1], r[2], r[3]);
      BlockState state = room(s, r[4]);
      if (state == null && h >= 7) {
         // whatever hangs is chained right up to the ceiling
         BlockState under = raw(b, x, z, k, h - 1);
         if (under != null && (under.is(Blocks.CHAIN) && under.getValue(net.minecraft.world.level.block.ChainBlock.AXIS) == AY || under.is(Blocks.LANTERN))) {
            return Citadel.CHAIN;
         }
      }
      if (state == null && (h == 5 || h == 6) && bracket(s, r[4]) && room(Spot.of(b, x, z, k, 11 - h, r[0], r[1], r[2], r[3]), r[4]) == null) {
         return h == 5 ? Citadel.HANGING : slab(k == 0 ? Blocks.DARK_OAK_SLAB : k == 1 ? Blocks.POLISHED_DEEPSLATE_SLAB : k == 2 ? Blocks.POLISHED_BLACKSTONE_SLAB : Blocks.DARK_OAK_SLAB, false);
      }
      boolean shut = b.id() == Citadel.D && k == 2 && r[4] == 1; // its door opens on the stair's flank: barricaded, the way in is the hole
      return state != null && !shut && way(s) && !(state.getBlock() instanceof CarpetBlock) ? null : state;
   }

   /** Inside a wing's rooms and corridor: `k` is the storey, `tall` its height floor to floor. */
   static BlockState wing(Citadel.Block b, int x, int z, int ax, int k, int hh, int tall) {
      if (ax <= 34) {
         return corridor(b, x, z, k, hh);
      }
      BlockState state = raw(b, x, z, k, hh);
      if (state == null || !joinable(state)) {
         return state;
      }
      return join(state, new BlockState[] {raw(b, x, z - 1, k, hh), raw(b, x + 1, z, k, hh), raw(b, x, z + 1, k, hh), raw(b, x - 1, z, k, hh)}, raw(b, x, z, k, hh + 1));
   }

   // ---- inner walls ----

   /** The inner walls, one block thick and seen from both sides: each storey its own stone and timber. */
   static BlockState partition(Citadel.Block b, int x, int ax, int z, int k, int hh, int tall) {
      int id = b.id(), along = ax == 35 || ax == 54 ? z : ax, p = Palace.hash(x, hh + k * 16, z) % 100;
      if (id == Citadel.D && k == 1 && ax > 35) {
         // the laboratory's arches
         int u = ax - 36, d = Math.abs(u - 12);
         if (ResearchLabs.arch(u, hh)) {
            return null;
         }
         if (d <= 3 && hh <= 6) {
            return d == 3 ? of(Blocks.POLISHED_DEEPSLATE) : d == 0 ? of(Blocks.CHISELED_DEEPSLATE) : of(Blocks.WAXED_EXPOSED_CUT_COPPER);
         }
      }
      if (id == Citadel.FF && k == 1 && z == 90 && ax == 57 && hh <= 2) {
         return null; // the gap behind the archives' last stack
      }
      if (id == Citadel.D && ax > 35 && (k == 2 && z == 33 && ResearchUpper.hole(ax - 36, hh, p) || k == 3 && z == 23 && (ax == 37 || ax == 38) && hh <= 3)) {
         return null; // the way the thing went; the study's arch to the private chamber
      }
      // a stone frame round every door
      if (ax == 35 || ax == 54) {
         for (int c : CitadelWings.doors(id)) {
            if (z >= c - 1 && z <= c + 2 && hh <= 3) {
               return k >= 2 && id == Citadel.E ? of(Blocks.CHISELED_POLISHED_BLACKSTONE) : hh == 3 && (z == c || z == c + 1) ? of(Blocks.STRIPPED_DARK_OAK_WOOD) : of(k == 1 ? Blocks.POLISHED_DEEPSLATE : Blocks.POLISHED_TUFF);
            }
         }
      }
      if (k == 0) {
         return id == Citadel.D ? hh <= 2 ? DESK : hh == 3 || hh == 9 ? TIMBER : Math.floorMod(along, 6) == 0 ? TIMBER : PLASTER
               : id == Citadel.E ? hh == 1 || hh == 7 ? of(Blocks.POLISHED_TUFF) : Math.floorMod(along, 6) == 0 ? TIMBER : p < 12 ? WORN : p < 17 ? MOSSY : Citadel.INNER
               : hh == 1 || hh == 7 ? DESK : Math.floorMod(along, 4) == 2 ? TIMBER : p < 8 ? MOSSY : of(Blocks.STONE_BRICKS);
      }
      if (k == 1) {
         return id == Citadel.FF ? hh == 1 || hh == 6 ? DESK : of(Blocks.TUFF_BRICKS) : hh == 1 || hh == 7 || Math.floorMod(along, 6) == 0 ? of(Blocks.POLISHED_DEEPSLATE) : hh < 7 && Math.floorMod(along, 6) != 1 && Math.floorMod(along, 6) != 5 ? of(Blocks.TUFF_BRICKS) : p < 8 ? of(Blocks.CRACKED_DEEPSLATE_BRICKS) : Citadel.INNER_DARK;
      }
      if (k == 2) {
         return hh == 1 || hh == 7 || Math.floorMod(along, 6) == 0 ? of(Blocks.POLISHED_BLACKSTONE) : hh == 4 && Math.floorMod(along, 6) == 3 ? of(Blocks.CHISELED_DEEPSLATE) : hh < 7 && Math.floorMod(along, 6) >= 2 && Math.floorMod(along, 6) <= 4 ? of(p < 20 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES) : p < 16 ? ResearchUpper.BLACK_WORN : p < 40 && id == Citadel.D ? Citadel.INNER_DARK : ResearchUpper.BLACK;
      }
      return hh <= 3 ? hh == 3 ? TIMBER : DESK : Math.floorMod(along, 5) == 0 || hh == 9 ? TIMBER : of(Blocks.TUFF_BRICKS);
   }

   // ---- floors ----

   /** The block a room stands on, or null for the wing's plain boards. `k` is the storey that stands on it; above the last one it is the ceiling, left plain. */
   static BlockState floor(Citadel.Block b, int x, int z, int ax, int k) {
      int id = b.id(), odd = x + z & 1;
      if (k >= (id == Citadel.D ? 4 : id == Citadel.E ? 3 : 2)) {
         return null;
      }
      if (x <= 34) {
         // corridors: a border and a pattern of their own on each storey
         boolean edge = x == 30 || x == 34;
         return k == 0 ? of(edge ? Blocks.POLISHED_TUFF : odd == 0 ? Blocks.POLISHED_ANDESITE : Blocks.POLISHED_DEEPSLATE)
               : k == 1 ? of(edge ? Blocks.POLISHED_DEEPSLATE : x == 32 && Math.floorMod(z, 4) == 0 ? Blocks.WAXED_EXPOSED_CUT_COPPER : Blocks.DEEPSLATE_TILES)
               : k == 2 ? of(edge ? Blocks.POLISHED_BLACKSTONE : Palace.hash(x, 7, z) % 100 < 22 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : Blocks.POLISHED_BLACKSTONE_BRICKS)
               : of(edge ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS);
      }
      if (id == Citadel.D && x > 35 && x <= b.x2() - 2 && k > 0 && CitadelWings.crossWall(id, z)) {
         return of(k == 1 ? Blocks.POLISHED_DEEPSLATE : k == 2 ? Blocks.DEEPSLATE_TILES : Blocks.DARK_OAK_PLANKS); // the sills of the openings between rooms
      }
      if (x == 35 || x > b.x2() - 2 || CitadelWings.crossWall(id, z) || id == Citadel.E && x == 54) {
         return null;
      }
      int[] r = bounds(b, x, z);
      int u = x - r[0], v = z - r[2], side = Math.min(Math.min(u, r[1] - x), Math.min(v, r[3] - z)), n = r[4], p = Palace.hash(x, k + 60, z) % 100;
      boolean lattice = Math.floorMod(u + v, 4) == 0 || Math.floorMod(u - v, 4) == 0;
      if (id == Citadel.D) {
         return switch (k) {
            case 0 -> n == 0 ? of(side == 0 ? Blocks.POLISHED_DEEPSLATE : lattice ? Blocks.POLISHED_TUFF : Blocks.POLISHED_ANDESITE)
                  : n == 1 ? of(side == 0 ? Blocks.DARK_OAK_PLANKS : (u / 2 + v / 2 & 1) == 0 ? Blocks.SPRUCE_PLANKS : Blocks.STRIPPED_SPRUCE_WOOD) : of(side == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS);
            case 1 -> n == 1 && Math.max(Math.abs(u - 19), Math.abs(v - 4)) == 3 ? of(Blocks.WAXED_EXPOSED_CUT_COPPER) : n == 2 && Math.hypot(u - 20.5, v - 5) + p / 90.0 < 4.6 ? of(p < 50 ? Blocks.SMOOTH_BASALT : Blocks.BLACKSTONE)
                  : of(side == 0 ? Blocks.POLISHED_DEEPSLATE : odd == 0 ? Blocks.DEEPSLATE_TILES : Blocks.POLISHED_TUFF);
            case 2 -> n == 0 ? of(v <= 4 && Math.floorMod(u, 7) != 4 ? Blocks.WAXED_WEATHERED_CUT_COPPER : Blocks.POLISHED_DEEPSLATE) : n == 1 && u > 17 ? of(p < 45 ? Blocks.SCULK : p < 70 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : Blocks.BLACKSTONE)
                  : of(n == 2 && Math.abs(v - 4) <= 2 && u > 7 && p < 45 ? Blocks.BASALT : p < 20 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES);
            default -> n == 2 ? of(side == 0 ? Blocks.POLISHED_DEEPSLATE : lattice ? Blocks.DARK_OAK_PLANKS : Blocks.POLISHED_TUFF) : of(side == 0 || n == 0 && lattice ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS);
         };
      }
      if (id == Citadel.E) {
         return switch (k * 6 + n) {
            case 0, 5 -> null; // boards
            case 1 -> of(p < 25 ? Blocks.COBBLED_DEEPSLATE : Blocks.DEEPSLATE_BRICKS);
            case 2 -> of(v <= 2 ? Blocks.POLISHED_DEEPSLATE : Blocks.TUFF_BRICKS);
            case 3 -> of(side == 0 ? Blocks.POLISHED_TUFF : v == 5 ? Blocks.POLISHED_DEEPSLATE : Blocks.TUFF_BRICKS);
            case 4 -> of(p < 30 ? Blocks.CRACKED_STONE_BRICKS : p < 40 ? Blocks.COBBLESTONE : Blocks.STONE_BRICKS);
            case 6 -> of(Math.abs(Math.hypot(u - 9, v - 1) - 4) < 0.6 ? Blocks.WAXED_EXPOSED_CUT_COPPER : Blocks.DEEPSLATE_TILES);
            case 7 -> of(side == 0 ? Blocks.POLISHED_DEEPSLATE : lattice ? Blocks.POLISHED_DEEPSLATE : Blocks.TUFF_BRICKS);
            case 8 -> of(odd == 0 ? Blocks.POLISHED_TUFF : Blocks.DARK_OAK_PLANKS);
            case 9 -> of(side <= 1 ? Blocks.POLISHED_DEEPSLATE : odd == 0 ? Blocks.POLISHED_TUFF : Blocks.POLISHED_ANDESITE);
            case 10 -> of(Math.abs(Math.hypot(u - 9, v - 4) - 5) < 0.6 ? Blocks.POLISHED_BLACKSTONE : Blocks.DEEPSLATE_TILES);
            case 11 -> of(v == 2 && u >= 4 ? Blocks.WAXED_EXPOSED_CUT_COPPER : Blocks.DARK_OAK_PLANKS);
            case 12 -> of(u == 9 ? Blocks.CHISELED_POLISHED_BLACKSTONE : odd == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.POLISHED_TUFF);
            case 13 -> of(side <= 1 ? Blocks.POLISHED_BLACKSTONE : Blocks.DARK_OAK_PLANKS);
            case 14 -> of(Math.abs(u - 8.5) < 4 && v <= 3 ? Blocks.POLISHED_TUFF : Blocks.POLISHED_DEEPSLATE);
            case 15 -> of(v == 2 ? Blocks.POLISHED_DEEPSLATE : v < 2 ? p < 40 ? Blocks.COBBLED_DEEPSLATE : Blocks.BLACKSTONE : p < 24 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : Blocks.POLISHED_BLACKSTONE_BRICKS);
            case 16 -> of(Math.hypot(u - 8.5, v - 4.5) < 4.9 ? p < 30 ? Blocks.BLACKSTONE : Blocks.POLISHED_BLACKSTONE : p < 30 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES);
            default -> of(Math.floorMod(u, 4) == 0 ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE);
         };
      }
      return switch (k * 2 + n) {
         case 0 -> of(side == 0 ? Blocks.DARK_OAK_PLANKS : odd == 0 ? Blocks.POLISHED_ANDESITE : Blocks.STONE_BRICKS);
         case 1 -> u + v > 24 && p < 75 - 0 ? of(p < 45 ? Blocks.MOSS_BLOCK : Blocks.MOSSY_STONE_BRICKS) : of(p < 18 ? Blocks.MOSSY_COBBLESTONE : Blocks.STONE_BRICKS);
         case 2 -> of(side == 0 || Math.floorMod(u, 5) == 2 ? Blocks.DARK_OAK_PLANKS : odd == 0 ? Blocks.POLISHED_TUFF : Blocks.POLISHED_DEEPSLATE);
         default -> of(side == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS);
      };
   }

   // ---- corridors ----

   private static boolean stairs(int id, int z, int k) {
      return CitadelWings.flight(id, 30, z, k) > 0 || CitadelWings.flight(id, 33, z, k) > 0 || k > 0 && (CitadelWings.flight(id, 30, z, k - 1) > 0 || CitadelWings.flight(id, 33, z, k - 1) > 0);
   }

   /** True a step either side of a room's door, and at the courtyard's door. */
   private static boolean byDoor(int id, int z) {
      for (int c : CitadelWings.doors(id)) {
         if (z >= c - 1 && z <= c + 2) {
            return true;
         }
      }
      return id == Citadel.E && z >= 61 && z <= 64 || id == Citadel.FF && z >= 98;
   }

   /**
    * The corridor, five wide with the courtyard's windows on its west: offices' panelling below, copper pipe and iron
    * above, black arches on the third storey, a quiet carpeted landing at the top. The middle three stay clear.
    */
   static BlockState corridor(Citadel.Block b, int x, int z, int k, int hh) {
      int id = b.id();
      boolean stair = stairs(id, z, k), end = z <= b.z1() + 1 || z >= b.z2() - 1;
      if (end) {
         return null;
      }
      int m = Math.floorMod(z, 6);
      boolean rib = m == 3 && !stair;
      Direction wall = x == 30 ? W : E;
      boolean side = x == 30 || x == 34;
      if (hh >= 8 && !stair) {
         // a different ceiling on every storey, all to the same six-block beat
         if (k == 0) {
            return hh == 9 ? rib ? BEAM_X : x == 32 ? BEAM_Z : null : rib && side ? st(Blocks.DARK_OAK_STAIRS, wall, true) : rib && x == 32 ? Citadel.HANGING : null;
         }
         if (k == 1) {
            return hh == 9 ? rib ? of(Blocks.WAXED_EXPOSED_CUT_COPPER) : x == 31 ? rod(S) : null : rib ? side ? st(Blocks.WAXED_EXPOSED_CUT_COPPER_STAIRS, wall, true) : x == 32 ? Citadel.HANGING : null : null;
         }
         if (k == 2) {
            return hh == 9 ? side ? ResearchUpper.BLACK : rib ? ResearchUpper.BLACK : x != 32 ? st(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, x == 31 ? W : E, true) : null
                  : side ? rib ? ResearchUpper.BLACK : st(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, wall, true) : rib && x != 32 ? st(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, x == 31 ? W : E, true) : rib ? Citadel.CHAIN : null;
         }
         return hh == 9 ? rib ? log(Blocks.STRIPPED_DARK_OAK_LOG, AX) : null : rib && x == 32 ? Citadel.HANGING : null;
      }
      if (stair && m == 0 && x == (k < 2 ? 34 : 30) && !byDoor(id, z)) {
         // brackets light the flights from the wall across from them
         return hh == 6 ? slab(k < 2 ? Blocks.POLISHED_DEEPSLATE_SLAB : Blocks.POLISHED_BLACKSTONE_SLAB, false) : hh == 5 ? Citadel.HANGING : null;
      }
      if (k == 2 && rib && x == 32 && hh == 7) {
         return Math.floorMod(z, 12) == 3 ? Citadel.HANGING : Citadel.CHAIN;
      }
      if (!stair && x == 34 && !byDoor(id, z)) {
         // along the inner wall
         if (k == 0) {
            return hh == 5 && m == 3 ? null : hh == 1 && m == 0 && id != Citadel.D ? barrel(W) : hh == 2 && m == 0 && id != Citadel.D ? pot(z) : hh == 4 && m == 5 ? wallBanner(z, k) : null;
         }
         if (k == 1) {
            return m == 0 && hh <= 7 ? rod(Direction.UP) : m == 5 && hh == 4 ? wallBanner(z, k) : null;
         }
         if (k == 2) {
            return m == 5 && hh == 1 ? of(Blocks.CHISELED_POLISHED_BLACKSTONE) : m == 5 && hh == 2 ? cand(Blocks.PURPLE_CANDLE, 1 + Math.floorMod(z, 4), Math.floorMod(z, 12) < 6) : null;
         }
         return m == 0 ? hh == 1 ? DESK : hh == 2 ? cand(Blocks.CANDLE, 3, true) : null : null;
      }
      if (!stair && x == 30 && hh == 1 && !byDoor(id, z) && id != Citadel.D) {
         // under the courtyard windows
         return k == 0 ? m == 0 || m == 5 ? seat(W) : null : k == 1 ? m == 0 ? DESK : null : k == 2 && Palace.hash(x, 9, z) % 100 < 18 ? of(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB) : null;
      }
      if (!stair && x == 30 && hh == 2 && k == 1 && !byDoor(id, z) && id == Citadel.E && m == 0) {
         return ResearchGround.jar(Palace.hash(x, 5, z) % 60);
      }
      if (hh == 1 && !stair) {
         Block rug = k == 0 ? Blocks.GRAY_CARPET : k == 3 ? Blocks.RED_CARPET : null;
         return rug != null && x >= 31 && x <= 33 ? of(x == 32 ? rug : Blocks.BLACK_CARPET) : null;
      }
      return null;
   }

   private static BlockState wallBanner(int z, int k) {
      return ResearchGround.wallBanner(k == 0 ? Blocks.BROWN_WALL_BANNER : Blocks.PURPLE_WALL_BANNER, W);
   }

   /** The round turret at 64, 80: storey k, hh blocks above its floor (0: the floor), or null. */
   static BlockState turret(int dx, int dz, double d, double wall, int k, int hh) {
      return ResearchUpper.turret(64 + dx, 80 + dz, dx, dz, d, k, hh);
   }
}
