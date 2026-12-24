package com.hollowcrown;

import static com.hollowcrown.GroundsKit.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The keep's own arms: the stair hall between the courtyard and the grand hall, and the side arms on each of the
 * keep's floors. West arm, from the ground up: the healer's shrine, the globe room, the solar, the parlour, the
 * reliquary. East: the great balance, the reading bay, the bath house, the music room, the vestry.
 */
final class ArmRooms {
   private static final BlockState CAP = Citadel.CARVED, PIER = Citadel.PILLAR, WEB = Citadel.INNER_DARK, RIB = of(Blocks.POLISHED_TUFF), STONE = Citadel.INNER, SLATE = Citadel.POLISHED;
   private static final BlockState SPRUCE = Citadel.PLANKS, OAK = Citadel.DARK_PLANKS, TIMBER = of(Blocks.STRIPPED_DARK_OAK_LOG), BOOKS = of(Blocks.BOOKSHELF), TABLE = slabTop(Blocks.DARK_OAK_SLAB);
   private static final BlockState HUNG = Citadel.HANGING, CHAIN = Citadel.CHAIN, LAMP = Citadel.LANTERN, LIGHT = candle(Blocks.CANDLE, 3), CRATE = barrel(Direction.UP), RAIL = of(Blocks.DARK_OAK_FENCE);
   private static final BlockState COPPER = of(Blocks.WAXED_CUT_COPPER), DULL = of(Blocks.WAXED_EXPOSED_CUT_COPPER);
   private static final BlockState OAK_X = log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X), OAK_Z = log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Z);

   private ArmRooms() {
   }

   // ---- the stair hall ----

   /**
    * The stair hall, 11 wide between the two flights of the grand stair (which are the shell's): an arcade on each side
    * carries a cross vault, a balustrade climbs between its piers. Above it, at the library's floor, the founders' gallery.
    */
   static BlockState stairHall(int x, int z, int k, int hh) {
      int ax = Math.abs(x);
      if (z < 28 || ax > 5) {
         return ax <= 11 ? null : SOLID; // the keep and the stairs are drawn elsewhere
      }
      int bay = Math.floorMod(z - 30, 4); // piers at z 30, 34, 38, 42
      double v = bay == 0 ? 2 : bay - 2;
      if (ax == 5) {
         if (bay == 0) {
            return hh == 1 || hh == 13 ? CAP : hh == 2 ? SLATE : hh > 13 ? WEB : PIER;
         }
         // the arch between two piers
         int soffit = bay == 2 ? 17 : 15;
         if (hh >= soffit) {
            return hh == soffit && bay != 2 ? corbel(Blocks.POLISHED_TUFF_STAIRS, bay == 1 ? N : S) : hh == soffit ? RIB : WEB;
         }
         if (k == 0) {
            int step = 43 - z;
            return hh == step ? SLATE : hh == step + 1 ? of(Blocks.POLISHED_DEEPSLATE_WALL) : hh == step - 1 ? corbel(Blocks.POLISHED_DEEPSLATE_STAIRS, x > 0 ? E : W) : null;
         }
         return hh == 1 ? of(Blocks.POLISHED_DEEPSLATE_WALL) : null;
      }
      BlockState vault = groin(x, v, 5, 2.2, hh, 14, 22, WEB, RIB);
      if (vault != null) {
         return vault;
      }
      if (bay == 0 && ax == 4 && hh >= 11 && hh <= 14) {
         // the shafts the ribs spring from
         return hh == 11 ? corbel(Blocks.POLISHED_TUFF_STAIRS, x > 0 ? E : W) : RIB;
      }
      if (x == 0 && (z == 32 || z == 40) && hh >= 11) {
         return hh == 11 ? HUNG : CHAIN;
      }
      if (ax == 4 && bay == 0 && hh == 5) {
         return LAMP.setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true);
      }
      if (ax == 4 && bay == 0 && hh == 6) {
         return corbel(Blocks.POLISHED_TUFF_STAIRS, x > 0 ? E : W);
      }
      if (k == 0) {
         if (hh == 1 && ax <= 2) {
            // the carpet to the grand hall, worn through where most feet fell
            return hash(x, 41, z) < 12 ? null : ax == 2 ? of(Blocks.BLACK_CARPET) : of(Blocks.RED_CARPET);
         }
         // the founders' busts under the balustrade
         return ax == 4 && bay == 2 && z != 40 ? (hh == 1 ? CAP : hh == 2 || hh == 4 ? of(Blocks.STONE_BRICK_WALL) : hh == 3 ? of(Blocks.POLISHED_ANDESITE) : null) : null;
      }
      // the founders' gallery
      if (z == 42) {
         return ax == 0 ? (hh == 1 ? SLATE : hh == 2 ? face(Blocks.LECTERN, N) : null) : ax == 2 ? (hh == 1 ? SLATE : hh == 2 ? LIGHT : null) : null;
      }
      if (hh == 1 && ax <= 1 && z <= 40) {
         return of(Blocks.BLUE_CARPET);
      }
      return ax == 3 && bay == 2 && hh == 1 ? stair(Blocks.DARK_OAK_STAIRS, x > 0 ? E : W) : ax == 4 && bay == 2 && z == 32 && hh == 1 ? of(Blocks.POTTED_FERN) : null;
   }

   // ---- the side arms ----

   /** Inside a side arm: `u` runs from the keep (0) to the end window (12), z from -9 to 9; the west arm is the east one's mirror. */
   static BlockState arm(boolean west, int x, int z, int level, int hh, int tall) {
      int u = Math.abs(x) - 28;
      if (u < 0) {
         return null;
      }
      BlockState state = level == 0 ? hallArm(west, u, z, hh) : level == 24 ? libraryArm(west, u, z, hh) : lowArm(west, u, z, level, hh, tall);
      return state != null && west ? state.mirror(Mirror.FRONT_BACK) : state;
   }

   /** The two-bay vault both tall arms have, on shafts against the side walls. */
   private static BlockState armVault(int u, int z, int hh, int spring) {
      BlockState vault = groin(u <= 6 ? u - 3 : u - 10, z, 3.7, 10, hh, spring, 23, WEB, RIB);
      if (vault != null) {
         return vault;
      }
      boolean shaft = Math.abs(z) == 9 && (u == 0 || u == 1 || u == 7 || u == 8);
      return shaft ? (hh == 1 || hh == spring - 1 ? CAP : hh == 2 ? SLATE : PIER) : null;
   }

   private static BlockState hallArm(boolean west, int u, int z, int hh) {
      int az = Math.abs(z);
      if (u >= 3 && u <= 5 && az >= 7 && hh <= 5) {
         return null; // the doors to the wing and to the rooms behind
      }
      BlockState shell = armVault(u, z, hh, 14);
      if (shell != null) {
         return shell;
      }
      if (az == 9 && u >= 3 && u <= 5 && hh == 6) {
         return u == 4 ? CAP : RIB;
      }
      if (az == 6 && (u == 1 || u == 7) && hh >= 9) {
         return hh == 9 ? HUNG : CHAIN;
      }
      return west ? shrine(u, z, hh) : balance(u, z, hh);
   }

   /** The healer's shrine: the first physician in stone, a bowl held out, and three hundred years of thanks burnt down at the foot. */
   private static BlockState shrine(int u, int z, int hh) {
      int az = Math.abs(z);
      BlockState robe = of(Blocks.POLISHED_ANDESITE), fold = of(Blocks.ANDESITE), pale = Citadel.CALCITE;
      if (u >= 9 && az <= 4 && hh <= 3) {
         // three steps up to the figure
         int step = u == 9 || az == 4 ? 1 : az == 3 ? 2 : 3;
         return hh < step ? SLATE : hh > step ? null : hh == 3 ? CAP : stair(Blocks.POLISHED_DEEPSLATE_STAIRS, az > 2 ? z < 0 ? S : N : E);
      }
      if (hh >= 4 && hh <= 19 && u >= 9 && az <= 4) {
         int up = hh - 3; // 1 at the hem, 15 at the hood's peak
         if (z == 3 && u == 11) {
            return up <= 13 ? of(up % 4 == 0 ? Blocks.WAXED_CUT_COPPER : Blocks.WAXED_EXPOSED_COPPER) : up == 14 ? of(Blocks.GOLD_BLOCK) : up == 15 ? candle(Blocks.CANDLE, 1) : null;
         }
         if (up <= 8) {
            // the robe, wide at the hem, its folds a shade darker
            int half = up <= 3 ? 2 : 1;
            boolean front = u == 10 && az <= (up <= 2 ? 2 : up <= 6 ? 1 : 0);
            if (up == 4 && az == 2 && u >= 11) {
               return stair(Blocks.POLISHED_ANDESITE_STAIRS, z < 0 ? S : N);
            }
            if (up == 3 && az == 2 && u == 10) {
               return stair(Blocks.POLISHED_ANDESITE_STAIRS, E);
            }
            if (up == 7 && u == 9 && az <= 1) {
               return az == 0 ? of(Blocks.WAXED_CUT_COPPER) : of(Blocks.WAXED_CUT_COPPER_SLAB); // the bowl
            }
            if (up == 8 && u == 9 && az == 0) {
               return LIGHT;
            }
            if (up >= 7 && u == 10 && az == 1) {
               return up == 7 ? pale : robe; // the hands, and the sleeves over them
            }
            return front || u >= 11 && az <= half ? (az == 1 && u <= 10 && up <= 6 ? fold : robe) : null;
         }
         if (up <= 10) {
            return u >= 11 && az <= (up == 9 ? 2 : 1) ? robe : up == 10 && az == 2 && u >= 11 ? stair(Blocks.POLISHED_ANDESITE_STAIRS, z < 0 ? S : N) : up == 9 && u == 10 && az == 1 ? stair(Blocks.POLISHED_ANDESITE_STAIRS, E) : null;
         }
         // the head, bowed in its hood
         if (up <= 13 && u >= 11 && az <= 1) {
            return u == 11 && az == 0 ? (up == 13 ? corbel(Blocks.POLISHED_ANDESITE_STAIRS, E) : up == 11 ? fold : pale) : up == 13 && az == 1 ? stair(Blocks.POLISHED_ANDESITE_STAIRS, z < 0 ? S : N) : robe;
         }
         return up == 14 && az == 0 && u >= 11 ? slab(Blocks.POLISHED_ANDESITE_SLAB) : null;
      }
      if (u >= 10 && az >= 5 && az <= 7) {
         // tiers of votive lights at each side
         int tier = u - 9;
         return hh < tier ? SLATE : hh == tier && tier > 0 ? (hash(u, 6, z) < 55 ? candle(Blocks.CANDLE, 1 + hash(u, 7, z) % 4) : stub(Blocks.WHITE_CANDLE, 1 + hash(u, 7, z) % 4)) : null;
      }
      if (hh == 1 && u == 8 && az <= 4) {
         return hash(u, 5, z) < 70 ? hash(u, 6, z) < 35 ? candle(Blocks.CANDLE, 1 + hash(u, 7, z) % 4) : stub(Blocks.WHITE_CANDLE, 1 + hash(u, 7, z) % 4) : null;
      }
      return hh == 1 && u == 6 && az >= 2 && az <= 6 ? stair(Blocks.DARK_OAK_STAIRS, W) : null;
   }

   /** The great balance: a pair of scales four men high, one pan down under a heap of bones, one up with a lamp in it. */
   private static BlockState balance(int u, int z, int hh) {
      int az = Math.abs(z);
      if (u == 10 && az == 0) {
         return hh <= 2 ? CAP : hh <= 14 ? (hh % 4 == 2 ? DULL : PIER) : hh == 15 ? of(Blocks.GOLD_BLOCK) : null;
      }
      if (u >= 9 && u <= 11 && az <= 1 && hh <= 2) {
         return hh == 1 ? SLATE : stair(Blocks.POLISHED_DEEPSLATE_STAIRS, u == 9 ? E : u == 11 ? W : z < 0 ? S : N);
      }
      // the beam, dipping to the south
      if (u == 10 && az <= 6 && hh == 13 - Math.round(z / 3.0f)) {
         return az == 6 ? of(Blocks.GOLD_BLOCK) : COPPER;
      }
      int pan = z > 0 ? 3 : 7, beam = 13 - Math.round((z > 0 ? 5 : -5) / 3.0f), pz = az - 5;
      if (u >= 9 && u <= 11 && Math.abs(pz) <= 1) {
         if (hh == pan) {
            return pz == 0 && u == 10 ? COPPER : u == 10 || pz == 0 ? of(Blocks.WAXED_CUT_COPPER_SLAB).setValue(net.minecraft.world.level.block.SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.TOP) : slabTop(Blocks.WAXED_EXPOSED_CUT_COPPER_SLAB);
         }
         if (u == 10 && pz == 0 && hh > pan && hh < beam) {
            return hh == pan + 1 ? (z > 0 ? of(Blocks.BONE_BLOCK) : LAMP) : CHAIN;
         }
         if (z > 0 && hh == pan + 1) {
            return u == 9 && pz == 0 ? skull(4) : u == 10 ? skull(z) : u == 11 && pz == 0 ? of(Blocks.BONE_BLOCK) : null;
         }
      }
      if (u == 12 && az >= 6 && az <= 7 && hh <= 4) {
         return BOOKS;
      }
      if (u == 7 && az >= 3 && az <= 6) {
         return hh == 1 ? of(Blocks.POLISHED_DEEPSLATE_WALL) : null; // a low rail, open in the middle
      }
      return hh == 1 && az == 9 && u >= 9 && u <= 10 ? CRATE : null;
   }

   /** The library's arms: two galleries round a well, shelves on three walls. */
   private static BlockState libraryArm(boolean west, int u, int z, int hh) {
      int az = Math.abs(z), th = hh % 8;
      BlockState vault = groin(u <= 6 ? u - 3 : u - 10, z, 3.7, 10, hh, 19, 23, WEB, RIB);
      if (vault != null) {
         return vault;
      }
      boolean walk = u <= 1 || az >= 7 || u >= 10, rim = walk && (u == 1 && az <= 7 || az == 7 && u >= 1 && u <= 10 || u == 10 && az <= 7);
      if (hh == 8 || hh == 16) {
         return walk ? (rim ? TIMBER : OAK) : null;
      }
      if (rim && hh > 8 && th == 1) {
         return RAIL;
      }
      if (rim && hh > 8 && th == 2 && (u == 1 || u == 10) && az == 7) {
         return LAMP;
      }
      if (hh < 8 && rim && (u == 1 || u == 10) && az == 7 || hh > 8 && hh < 16 && rim && (u == 1 || u == 10) && az == 7 && th > 2) {
         return th == 7 ? CAP : TIMBER; // the posts that carry the galleries
      }
      boolean fallen = !west && z >= 5 && u >= 6 && hh < 8;
      if (az == 9 && u >= 1) {
         return th == 7 ? TIMBER : u % 4 == 1 ? TIMBER : fallen && hash(u, hh, z) < 70 ? null : hash(u, hh, 3) < 90 ? BOOKS : null;
      }
      if (u == 12 && z != -7 && z != -2 && z != -1 && z != 4 && z != 5 && th <= 7) {
         return th == 7 || z == 0 || z == -3 || z == 3 || z == 6 ? TIMBER : BOOKS;
      }
      if (th == 7 && az == 8 && (u == 3 || u == 9)) {
         return HUNG;
      }
      if (fallen) {
         // one press came down here, long ago, and nobody picked the books up
         int heap = 3 - Math.abs(u - 9) - Math.max(0, 7 - z);
         return hh <= heap ? (hash(u, hh + 9, z) < 65 ? BOOKS : slab(Blocks.DARK_OAK_SLAB)) : hh == 1 && hash(u, 11, z) < 30 ? of(Blocks.WHITE_CARPET) : null;
      }
      if (west) {
         // the globe: the known world, two storeys high, in a copper meridian
         double dy = hh - 8.5, d = Math.sqrt((u - 5.5) * (u - 5.5) + z * z + dy * dy);
         if (d <= 3.9) {
            double land = Terrain.noise((u + hh * 0.7) / 2.6, (z + hh * 0.4) / 2.6, 77);
            return dy > 3 || dy < -3 ? of(Blocks.WHITE_TERRACOTTA) : land > 0.52 ? (land > 0.66 ? of(Blocks.BROWN_TERRACOTTA) : of(Blocks.GREEN_TERRACOTTA)) : land > 0.46 ? of(Blocks.SANDSTONE) : of(Blocks.CYAN_TERRACOTTA);
         }
         double hoop = Math.hypot(z, dy);
         if ((u == 5 || u == 6) && hoop > 4.2 && hoop <= 5.2) {
            return u == 5 ? COPPER : null;
         }
         if (u >= 5 && u <= 6 && az <= 1 && hh <= 4) {
            return hh == 1 ? SLATE : az == 0 ? CAP : null;
         }
         if (hh == 1 && u >= 3 && u <= 8 && az >= 3 && az <= 4 || hh == 1 && (u == 3 || u == 8) && az <= 2) {
            return of(Blocks.BLUE_CARPET);
         }
         return u == 11 && hh <= 2 && az <= 6 ? (hh == 1 ? (az % 3 == 0 ? of(Blocks.CARTOGRAPHY_TABLE) : TABLE) : az == 1 ? LIGHT : null) : null;
      }
      // the reading bay: three long tables under a hoop of candles
      BlockState hoop = ring(u - 5, z, hh, 23, 12, 2.5, TIMBER);
      if (hoop != null) {
         return hoop;
      }
      if (u >= 3 && u <= 8 && (z == -4 || z == 0)) {
         return hh == 1 ? TABLE : hh == 2 ? (u == 4 || u == 7 ? LIGHT : u == 6 && z == 0 ? BOOKS : null) : null;
      }
      return hh == 1 && u >= 3 && u <= 8 && u != 5 && (z == -5 || z == -3 || z == -1 || z == 1) ? stair(Blocks.DARK_OAK_STAIRS, z == -5 || z == -1 ? N : S) : hh == 1 && u == 12 ? TABLE : null;
   }

   // the low rooms: thirteen from the screen (left) to the end window (right), nineteen from north to south, drawn for the east arm

   private static final Plan SOLAR = new Plan(
         "|B.cFFFc.B.TT",
         "|...f.f....TT",
         "|...........g",
         "|..>.rrr.<...",
         "...rrrrrrr...",
         "...rr.trr....",
         "...rrrrrrr..>",
         "|..>.rrr.<..>",
         "|............",
         "|...........p",
         "|........<t>.",
         "|........<L>.",
         "|............",
         "...........g.",
         "..........gG.",
         "..........gg.",
         "|...........p",
         "|m.......s.TT",
         "|MMm..BBBB.TT")
         .put('B', BOOKS, BOOKS, BOOKS, OAK).put('F', of(Blocks.CAMPFIRE), null, of(Blocks.STONE_BRICKS), of(Blocks.CHISELED_STONE_BRICKS), STONE, STONE, STONE).put('c', pile(7, STONE)).put('f')
         .put('r', of(Blocks.ORANGE_CARPET)).put('t', TABLE, of(Blocks.POTTED_AZURE_BLUET)).put('L', TABLE, LIGHT).put('p', of(Blocks.POTTED_FERN)).put('g', of(Blocks.MOSS_CARPET)).put('G', of(Blocks.DECORATED_POT), leaves(Blocks.AZALEA_LEAVES))
         .put('m', slab(Blocks.SPRUCE_SLAB)).put('M', slab(Blocks.SPRUCE_SLAB), of(Blocks.WHITE_CARPET)).put('s', CRATE);
   private static final Plan BATH = new Plan(
         "|kk.kk.kk..TT",
         "|..........TT",
         "|............",
         "|...eeeeee...",
         "....ewwwwe...",
         "....ewwwwe..p",
         "....ewwwwe...",
         "|...ewwwwe...",
         "|...ewwwwe..j",
         "|...ewwwwe..j",
         "|...ewwwwe...",
         "|...ewwwwe...",
         "|...ewwwwe..p",
         "....eeeeee...",
         ".............",
         ".............",
         "|............",
         "|b..b..b...TT",
         "|h..h..h...TT")
         .put('k', SPRUCE, null, SPRUCE).put('e', of(Blocks.POLISHED_TUFF)).put('w', Citadel.WATER).put('p', of(Blocks.POTTED_BAMBOO)).put('j', of(Blocks.DECORATED_POT))
         .put('b', slab(Blocks.SPRUCE_SLAB)).put('h', slab(Blocks.SPRUCE_SLAB), of(Blocks.WHITE_CARPET));
   private static final Plan PARLOUR = new Plan(
         "|SSS...SSS.TT",
         "|..........TT",
         "|............",
         "|....^^^.....",
         ".....ttt.....",
         "....<tLt>....",
         "....<ttt>....",
         "|...<tct>...C",
         "|...<ttt>...C",
         "|...<tLt>...C",
         "|...<ttt>...C",
         "|....tct>....",
         "|...<ttt>....",
         "....<tLt>....",
         ".....ttt.....",
         ".....vvv.....",
         "|............",
         "|........<.TT",
         "|SSS.kk....TT")
         .put('S', OAK, of(Blocks.DECORATED_POT), BOOKS, OAK).put('t', TABLE).put('L', TABLE, candle(Blocks.CANDLE, 4)).put('c', TABLE, of(Blocks.CAKE)).put('C', OAK, LIGHT).put('k', CRATE, CRATE);
   private static final Plan MUSIC = new Plan(
         "|OOOOOOOOO.TT",
         "|OOnOnOnOO.TT",
         "|ooooooooo...",
         "|............",
         "....^.^.^....",
         ".............",
         "....^.^.^....",
         "|............",
         "|.........<.p",
         "|........tt..",
         "|........tt>.",
         "|.........v..",
         "|............",
         ".............",
         "...........<.",
         "..........gt>",
         "|.........gg.",
         "|j........gTT",
         "|jJxBBBBBB.TT")
         .put('O', OAK).put('o', stair(Blocks.DARK_OAK_STAIRS, N)).put('n', OAK, of(Blocks.NOTE_BLOCK), face(Blocks.LECTERN, S)).put('t', TABLE, LIGHT).put('g', of(Blocks.GREEN_CARPET)).put('p', of(Blocks.POTTED_FERN))
         .put('j', BOOKS, BOOKS).put('J', of(Blocks.JUKEBOX)).put('x', chest(N)).put('B', BOOKS, BOOKS, BOOKS);
   private static final Plan RELIQUARY = new Plan(
         "|NqNqNqNqN.TT",
         "|..........TT",
         "|...........N",
         "|...........q",
         ".............",
         "......sss....",
         "......sss....",
         "|..l..sss..l.",
         "|.....sss....",
         "|.....SSSx...",
         "|.....sss....",
         "|..l..sss..l.",
         "|.....sss....",
         "......sss....",
         ".............",
         ".............",
         "|...........N",
         "|..........TT",
         "|NqNqNqNqN.TT")
         .put('N', pile(6, STONE)).put('q', SLATE, skull(0), slabTop(Blocks.POLISHED_DEEPSLATE_SLAB), of(Blocks.DECORATED_POT), STONE, STONE).put('s', of(Blocks.POLISHED_ANDESITE), slab(Blocks.POLISHED_ANDESITE_SLAB))
         .put('S', of(Blocks.POLISHED_ANDESITE), of(Blocks.CHISELED_TUFF)).put('l', SLATE, of(Blocks.SOUL_LANTERN)).put('x', chest(E));
   private static final Plan VESTRY = new Plan(
         "|WVWVWVWVW.TT",
         "|..........TT",
         "|...........C",
         "|...........C",
         ".............",
         ".............",
         "....r^^^r....",
         "|...rtttr....",
         "|...rtLtr....",
         "|...rtttr....",
         "|...rtttr....",
         "|...rrrrr....",
         "|...........C",
         "............C",
         "....vvvvv....",
         ".............",
         "|...........c",
         "|..........TT",
         "|WVWMWVWCC.TT")
         .put('W', pile(5, TIMBER)).put('V', OAK, of(Blocks.PURPLE_WOOL), of(Blocks.PURPLE_WOOL), of(Blocks.BLACK_WOOL), OAK).put('M', OAK, of(Blocks.WHITE_WOOL), of(Blocks.WHITE_WOOL), of(Blocks.YELLOW_WOOL), OAK)
         .put('t', TABLE).put('L', TABLE, LIGHT).put('C', CRATE, stub(Blocks.WHITE_CANDLE, 4)).put('c', CRATE).put('r', of(Blocks.RED_CARPET));

   /** What the plan leaves bare of the side and end walls is panelled between the windows. */
   private static BlockState dressed(BlockState set, int u, int z, int hh, BlockState skirting, BlockState board, BlockState post, BlockState upper) {
      int az = Math.abs(z);
      if (set != null || az != 9 && (u != 12 || az >= 8)) {
         return set;
      }
      return panel(az == 9 ? Math.floorMod(u, 6) : Math.floorMod(z + 11, 6), hh, 8, skirting, board, post, upper);
   }

   private static BlockState lowArm(boolean west, int u, int z, int level, int hh, int tall) {
      int az = Math.abs(z);
      boolean attic = level == 64;
      if (u == 0 && !(az >= 4 && az <= 6 && hh <= 4)) {
         // the screen between the arm and the keep's own room, a doorway toward each end of it
         boolean post = az == 0 || az == 3 || az == 7 || az == 9;
         return attic ? (post ? SLATE : hh >= 2 && hh <= 4 && az <= 2 ? of(Blocks.IRON_BARS) : hh == 5 ? CAP : STONE) : post ? TIMBER : hh == 1 ? OAK : hh <= 3 ? SPRUCE : hh == 4 || hh >= tall - 1 ? TIMBER : Citadel.CALCITE;
      }
      if (level == 48) {
         if (west) {
            // the solar: low boards between deep beams, a hearth at the cold end
            BlockState beam = beams(z, u, hh, 8, 3, 0, OAK_X, null);
            return beam != null ? beam : hh == 6 && z == 0 && u == 6 ? HUNG : hh == 7 && u == 6 && z == 0 ? OAK_X : dressed(SOLAR.at(u, z + 9, hh), u, z, hh, OAK, SPRUCE, TIMBER, Citadel.CALCITE);
         }
         // the bath house: a tiled barrel vault, a long tepid pool
         double high = 5 + 2.6 * pointed(Math.abs(u - 6) / 6.6);
         if (hh > high) {
            return (z & 3) == 0 ? of(Blocks.POLISHED_TUFF) : of(Blocks.TUFF_BRICKS);
         }
         return hh == 5 && (u == 2 || u == 11) && (az == 3 || az == 7) ? HUNG : hh == 2 && u == 4 && az == 4 ? LIGHT : dressed(BATH.at(u, z + 9, hh), u, z, hh, SLATE, of(Blocks.POLISHED_TUFF), of(Blocks.CHISELED_TUFF), of(Blocks.TUFF_BRICKS));
      }
      if (level == 56) {
         if (west) {
            // the parlour: a coffered ceiling, a table laid and left
            if (hh == 7 && (u % 4 == 0 || z % 3 == 0) || hh == 6 && u == 6 && az == 4) {
               return hh == 6 ? HUNG : z % 3 == 0 ? OAK_X : OAK_Z;
            }
            return dressed(PARLOUR.at(u, z + 9, hh), u, z, hh, OAK, OAK, TIMBER, of(Blocks.GREEN_TERRACOTTA));
         }
         // the music room: panelled in book cloth, a shallow stage
         if (hh == 7) {
            return z < -6 ? OAK : (u + az) % 3 == 0 ? OAK_X : null;
         }
         if (hh == 6 && ((u == 4 || u == 9) && (z == -3 || z == 5) || u == 6 && z == 1)) {
            return HUNG;
         }
         if (z == -9 && u >= 1 && u <= 9 && hh >= 4) {
            return of(u % 4 == 1 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.RED_WOOL);
         }
         return dressed(MUSIC.at(u, z + 9, hh), u, z, hh, OAK, SPRUCE, TIMBER, of(Blocks.BROWN_TERRACOTTA));
      }
      if (hh >= 7) {
         return hh == 7 && (z % 3 == 0 || u % 6 == 0) ? (z % 3 == 0 ? OAK_X : OAK_Z) : hh == 8 ? OAK : null;
      }
      if (hh == 6 && (u == 4 || !west && u == 9) && (az == 0 || az == 6)) {
         return west ? CHAIN : HUNG;
      }
      BlockState set = (west ? RELIQUARY : VESTRY).at(u, z + 9, hh);
      return west ? dressed(set, u, z, hh, SLATE, STONE, CAP, STONE) : dressed(set, u, z, hh, OAK, SPRUCE, TIMBER, of(Blocks.LIGHT_GRAY_TERRACOTTA));
   }
}
