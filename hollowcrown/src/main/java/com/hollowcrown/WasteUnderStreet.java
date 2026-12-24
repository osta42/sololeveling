package com.hollowcrown;

import static com.hollowcrown.WasteUnderKit.FLOOR;
import static com.hollowcrown.WasteUnderKit.ROOF;
import static com.hollowcrown.WasteUnderKit.along;
import static com.hollowcrown.WasteUnderKit.bracket;
import static com.hollowcrown.WasteUnderKit.slab;
import static com.hollowcrown.WasteUnderKit.step;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * buried-arch: the crown of a town gate stands out of a dune. The ash has run in under it, and one can slide down to a street the
 * dune covered whole: house fronts on both sides, a dry fountain, a small temple at the end, and one house still open.
 */
final class WasteUnderStreet {
   private static final int F = -13;
   private static final int SLIDE = 1, STREET = 2, HOUSE = 3, UPPER = 4, SHOP = 5, TEMPLE = 6;
   static final int[][] GUARDS = {{0, F + 1, -1}, {-2, F + 1, -8}, {-9, F + 1, -3}, {2, F + 1, -9}};

   private WasteUnderStreet() {
   }

   static void build(WasteUnderKit k) {
      dune(k);
      // the way in: down the ash under the arch
      for (int z = 15; z >= 9; z--) {
         int half = z > 11 ? 3 : 4;
         for (int x = -half; x <= half; x++) {
            int low = slope(x, z);
            k.box(SLIDE, x, low, z, x, z > 11 ? 3 : arch(x), z);
         }
      }
      // the street, under a roof of packed ash that sags in the middle
      for (int z = 8; z >= -12; z--) {
         for (int x = -4; x <= 4; x++) {
            int roof = -2 + (int) Math.round(1.2 * k.patch(x * 3, 0, z * 3, 9)) - (Math.abs(x) == 4 ? 1 : 0);
            k.box(STREET, x, F + 1, z, x, Math.min(-2, roof), z);
         }
      }
      // the open house: a room, a stair, a room above
      k.box(HOUSE, -13, F + 1, -7, -6, F + 4, 1);
      k.box(HOUSE, -5, F + 1, -3, -5, F + 3, -2);
      k.box(UPPER, -13, F + 6, -7, -6, F + 9, 1);
      k.box(UPPER, -5, F + 7, -5, -5, F + 8, -4);
      k.box(UPPER, -5, F + 7, -1, -5, F + 8, 0);
      k.box(UPPER, -13, F + 5, -5, -12, F + 5, -1);
      // the shop across from it
      k.box(SHOP, 5, F + 1, -1, 9, F + 4, 4);
      // the temple at the end
      k.box(TEMPLE, -1, F + 2, -13, 1, F + 5, -13);
      k.box(TEMPLE, -4, F + 2, -17, 4, F + 6, -14);
      k.box(TEMPLE, -3, F + 7, -16, 3, F + 7, -15);
      k.line((room, x, y, z, face) -> paint(k, room, x, y, z, face));
      slide(k);
      fronts(k);
      house(k);
      shop(k);
      temple(k);
      lamps(k);
      gate(k);
      drift(k);
   }

   /** The lowest open block of the slide at x, z. */
   private static int slope(int x, int z) {
      return Math.max(F + 1, z - 14 + (Math.abs(x) >= 3 ? 1 : 0));
   }

   /** The top open block under the gate's arch. */
   private static int arch(int x) {
      return Math.abs(x) <= 1 ? 4 : Math.abs(x) == 2 ? 4 : Math.abs(x) == 3 ? 3 : 1;
   }

   private static BlockState paint(WasteUnderKit k, int room, int x, int y, int z, int face) {
      double wear = k.patch(x, y, z, 5);
      Block b;
      if (room == SLIDE) {
         b = face == FLOOR ? (wear > 0.35 ? Blocks.GRAVEL : null) : wear > 0.2 ? Blocks.ANDESITE : Blocks.TUFF;
         return b == null ? Fill.state(Mat.ASH) : b.defaultBlockState();
      }
      if (room == STREET) {
         if (face == FLOOR) {
            b = x == 0 ? Blocks.POLISHED_DEEPSLATE : Math.abs(x) >= 3 ? Blocks.POLISHED_ANDESITE : wear > 0.35 ? Blocks.COBBLESTONE : wear < -0.35 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS;
         } else if (face == ROOF || y > F + 11) {
            b = wear > 0.3 ? Blocks.ANDESITE : wear < -0.3 ? Blocks.DEAD_BRAIN_CORAL_BLOCK : Blocks.TUFF;
         } else {
            return front(k, x, y, z);
         }
      } else if (room == TEMPLE) {
         b = face == FLOOR ? ((x + z & 1) == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.CALCITE) : face == ROOF ? Blocks.SMOOTH_STONE : y == F + 2 ? Blocks.POLISHED_DEEPSLATE : y == F + 6 ? Blocks.CHISELED_STONE_BRICKS : Blocks.POLISHED_DIORITE;
      } else if (room == SHOP) {
         b = face == FLOOR ? Blocks.STONE_BRICKS : face == ROOF ? Blocks.DARK_OAK_PLANKS : y == F + 1 ? Blocks.STONE_BRICKS : Blocks.CALCITE;
      } else if (face == FLOOR) {
         b = room == HOUSE ? (wear > 0.2 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS) : Blocks.SPRUCE_PLANKS;
      } else if (face == ROOF) {
         b = Math.floorMod(z, 3) == 0 ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.SPRUCE_PLANKS;
      } else {
         b = y == F + 1 ? Blocks.STONE_BRICKS : wear > 0.4 ? Blocks.ANDESITE : Blocks.TUFF_BRICKS;
      }
      return b.defaultBlockState();
   }

   /** The house fronts, one house after another down each side: its own stone, sills, a string course between the floors. */
   private static BlockState front(WasteUnderKit k, int x, int y, int z) {
      int h = y - F;
      if (Math.abs(x) <= 4) {
         // the end wall round the temple's front, and the gate's own wall inside
         return (z > 0 ? h > 8 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_BRICKS : h == 1 ? Blocks.POLISHED_DEEPSLATE : Blocks.POLISHED_DIORITE).defaultBlockState();
      }
      if (h == 6) {
         return Blocks.POLISHED_ANDESITE.defaultBlockState();
      }
      if (h <= 1) {
         return Blocks.STONE_BRICKS.defaultBlockState();
      }
      double wear = k.patch(x, y, z, 4);
      if (x < 0) {
         return (z >= -8 && z <= 2 ? wear > 0.4 ? Blocks.TUFF : Blocks.TUFF_BRICKS : z > 2 ? Blocks.STONE_BRICKS : Blocks.CALCITE).defaultBlockState();
      }
      return (z >= -2 && z <= 5 ? Blocks.CALCITE : z > 5 ? Blocks.TUFF_BRICKS : wear > 0.4 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS).defaultBlockState();
   }

   private static void slide(WasteUnderKit k) {
      // the ash goes on down into the street, one block a step, and spreads at its foot
      for (int z = 8; z >= -2; z--) {
         for (int x = -4; x <= 4; x++) {
            int h = z - 14 - F + (Math.abs(x) >= 3 ? 1 : 0) + (int) Math.round(0.8 * k.patch(x * 3, 3, z * 3, 6) * (z < 7 ? 1 : 0));
            for (int y = 1; y < h; y++) {
               if (k.dug(x, F + y, z)) {
                  k.set(x, F + y, z, y == h - 1 ? Fill.state(Mat.ASH) : Blocks.TUFF.defaultBlockState());
               }
            }
         }
      }
      for (int z = 15; z >= 5; z--) {
         for (int x = -4; x <= 4; x++) {
            int y = F + 1;
            while (y < 4 && !k.open(x, y, z)) {
               y++;
            }
            if (k.dug(x, y, z)) {
               k.ash(x, y, z, z >= 14 ? 2 : 3 + (k.hash(x, 0, z) & 1));
            }
         }
      }
   }

   private static void fronts(WasteUnderKit k) {
      BlockState dark = along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Y);
      // west: the open house has its door and two windows above; the two beside it are shut for good
      doorway(k, -5, -3, true, Direction.EAST);
      window(k, -5, 5, 2, false);
      window(k, -5, 5, 8, true);
      window(k, -5, -10, 2, false);
      window(k, -5, -10, 8, false);
      window(k, 5, 7, 2, false);
      window(k, 5, 7, 8, false);
      window(k, 5, 0, 8, true);
      window(k, 5, 3, 8, false);
      window(k, 5, -5, 2, false);
      window(k, 5, -5, 8, true);
      window(k, 5, -9, 2, true);
      window(k, 5, -9, 8, false);
      // corner posts between the houses, and brackets under the upper floors
      for (int[] s : new int[][] {{-4, 3}, {-4, -8}, {4, 5}, {4, -3}, {4, -12}, {-4, -12}}) {
         int foot = F + 1;
         for (int y = foot; y <= F + 5; y++) {
            if (k.open(s[0], y, s[1])) {
               k.set(s[0], y, s[1], Math.abs(s[1]) > 10 ? Blocks.POLISHED_DIORITE.defaultBlockState() : y == foot ? Blocks.POLISHED_ANDESITE.defaultBlockState() : dark);
            }
         }
         if (k.open(s[0], F + 6, s[1])) {
            k.set(s[0], F + 6, s[1], bracket(Blocks.POLISHED_ANDESITE_STAIRS, s[0] < 0 ? Direction.WEST : Direction.EAST));
         }
      }
      // a balcony on the open house, its rail half gone
      for (int z = -6; z <= 1; z++) {
         k.set(-4, F + 6, z, slab(Blocks.DARK_OAK_SLAB, true));
         if (z % 2 == 0) {
            k.set(-4, F + 5, z, bracket(Blocks.DARK_OAK_STAIRS, Direction.WEST));
         }
         if (z < -3 || z == 1) {
            k.set(-4, F + 7, z, Blocks.DARK_OAK_FENCE);
         }
      }
      // sign boards without words, and one awning
      k.set(4, F + 4, 5, Blocks.CHAIN.defaultBlockState());
      for (int z = -1; z <= 4; z++) {
         k.set(4, F + 5, z, k.hash(0, 0, z) % 5 == 0 ? WastePiece.AIR : step(Blocks.SPRUCE_STAIRS, Direction.EAST));
      }
   }

   private static void doorway(WasteUnderKit k, int x, int z, boolean ajar, Direction out) {
      k.set(x, F + 4, z, Blocks.POLISHED_ANDESITE);
      k.set(x, F + 4, z + 1, Blocks.POLISHED_ANDESITE);
      k.set(x, F + 1, z + 1, Blocks.SPRUCE_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.WEST).setValue(DoorBlock.OPEN, true).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
      k.set(x, F + 2, z + 1, Blocks.SPRUCE_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.WEST).setValue(DoorBlock.OPEN, true).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
   }

   /** A window in a front, 2 wide and 2 high, set in by its depth: a cold lamp behind it if `lit`, else the ash that filled the house. */
   private static void window(WasteUnderKit k, int x, int z, int up, boolean lit) {
      int in = x < 0 ? -1 : 1;
      for (int dz = 0; dz <= 1; dz++) {
         if (k.dug(x, F + up, z + dz)) {
            continue; // the open house's own
         }
         for (int y = up; y <= up + 1; y++) {
            k.set(x, F + y, z + dz, lit ? Blocks.IRON_BARS : y == up ? Blocks.DEAD_BRAIN_CORAL_BLOCK : Blocks.SPRUCE_PLANKS);
            k.set(x + in, F + y, z + dz, lit ? WastePiece.AIR : Blocks.TUFF.defaultBlockState());
            if (lit) {
               k.set(x + 2 * in, F + y, z + dz, Blocks.STRIPPED_DARK_OAK_WOOD);
            }
         }
         if (lit) {
            k.set(x + in, F + up - 1, z + dz, Blocks.POLISHED_ANDESITE);
            k.set(x + in, F + up + 2, z + dz, Blocks.POLISHED_ANDESITE);
            k.set(x + in, F + up, z - 1 + 3 * dz, Blocks.STRIPPED_DARK_OAK_WOOD);
            k.set(x + in, F + up + 1, z - 1 + 3 * dz, Blocks.STRIPPED_DARK_OAK_WOOD);
         }
         if (k.open(x - in, F + up - 1, z + dz)) {
            k.set(x - in, F + up - 1, z + dz, slab(Blocks.POLISHED_ANDESITE_SLAB, true));
         }
         if (k.open(x - in, F + up + 2, z + dz)) {
            k.set(x - in, F + up + 2, z + dz, bracket(Blocks.STONE_BRICK_STAIRS, x < 0 ? Direction.WEST : Direction.EAST));
         }
      }
      if (lit) {
         k.set(x + in, F + up, z, WasteUnderKit.LAMP);
      }
   }

   private static void house(WasteUnderKit k) {
      // the floor between, with the stairwell in the back wall's corner
      for (int i = 0; i < 5; i++) {
         for (int x = -13; x <= -12; x++) {
            k.set(x, F + 1 + i, -1 - i, step(Blocks.SPRUCE_STAIRS, Direction.NORTH));
            if (i > 0) {
               k.fill(x, F + 1, -1 - i, x, F + i, -1 - i, Blocks.TUFF_BRICKS);
            }
         }
      }
      for (int z = -4; z <= 0; z++) {
         k.set(-11, F + 6, z, Blocks.SPRUCE_FENCE);
      }
      k.set(-12, F + 6, 0, Blocks.SPRUCE_FENCE);
      k.set(-13, F + 6, 0, Blocks.SPRUCE_FENCE);
      // below: the hearth, a table laid for no one, shelves
      k.fill(-10, F + 1, -7, -8, F + 1, -7, Blocks.STONE_BRICKS);
      k.set(-9, F + 1, -7, Blocks.SOUL_CAMPFIRE);
      k.set(-10, F + 2, -7, Blocks.STONE_BRICKS);
      k.set(-8, F + 2, -7, Blocks.STONE_BRICKS);
      k.fill(-10, F + 3, -7, -8, F + 3, -7, Blocks.POLISHED_ANDESITE);
      k.fill(-10, F + 4, -7, -8, F + 4, -7, Blocks.STONE_BRICKS);
      k.fill(-9, F + 1, 0, -8, F + 1, 0, Blocks.SPRUCE_FENCE);
      k.fill(-9, F + 2, 0, -8, F + 2, 0, Blocks.GRAY_CARPET);
      k.set(-10, F + 1, 0, step(Blocks.SPRUCE_STAIRS, Direction.WEST));
      k.set(-7, F + 1, 0, step(Blocks.SPRUCE_STAIRS, Direction.EAST));
      k.set(-6, F + 1, -6, Blocks.BARREL);
      k.set(-6, F + 1, -7, Blocks.DECORATED_POT);
      k.chest(-9, F + 1, 1, Direction.NORTH, "cache");
      k.hang(-9, F + 5, -2, 0, true);
      k.set(-13, F + 3, 1, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.EAST));
      k.set(-6, F + 3, -5, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.WEST));
      // above: a bed's frame, a desk by the window, the chest nobody came back for
      k.set(-6, F + 6, 1, Blocks.BOOKSHELF);
      k.set(-6, F + 7, 1, Blocks.BOOKSHELF);
      k.set(-7, F + 6, 1, Blocks.BOOKSHELF);
      k.fill(-10, F + 6, -7, -9, F + 6, -7, slab(Blocks.SPRUCE_SLAB, false));
      k.fill(-10, F + 6, -6, -9, F + 6, -6, slab(Blocks.SPRUCE_SLAB, false));
      k.set(-8, F + 6, -7, WasteUnderKit.LAMP);
      k.chest(-6, F + 6, -7, Direction.WEST, "ruin");
      k.set(-6, F + 6, -3, slab(Blocks.SPRUCE_SLAB, true));
      k.set(-6, F + 6, -2, slab(Blocks.SPRUCE_SLAB, true));
      k.set(-6, F + 7, -2, Blocks.CANDLE);
      k.set(-7, F + 6, -2, step(Blocks.SPRUCE_STAIRS, Direction.WEST));
      k.hang(-9, F + 10, -1, 0, true);
      for (int x = -12; x <= -9; x++) {
         k.set(x, F + 6, 1, k.hash(x, 0, 0) % 2 == 0 ? Blocks.DECORATED_POT : Blocks.BARREL);
      }
   }

   private static void shop(WasteUnderKit k) {
      for (int z = -1; z <= 4; z++) {
         if (z == 1 || z == 2) {
            k.set(5, F + 1, z, WastePiece.AIR);
            continue;
         }
         k.set(5, F + 1, z, slab(Blocks.POLISHED_ANDESITE_SLAB, true));
      }
      k.set(5, F + 2, -1, Blocks.DECORATED_POT);
      k.set(5, F + 2, 4, Blocks.FLOWER_POT);
      for (int z = -1; z <= 4; z++) {
         k.set(9, F + 1, z, z % 2 == 0 ? Blocks.BARREL.defaultBlockState() : Blocks.DECORATED_POT.defaultBlockState());
         k.set(9, F + 2, z, slab(Blocks.SPRUCE_SLAB, true));
         if (z != 2) {
            k.set(9, F + 3, z, Blocks.DECORATED_POT);
         }
      }
      k.set(8, F + 1, 4, Blocks.CAULDRON);
      k.hang(7, F + 5, 1, 0, true);
      for (int x = 6; x <= 8; x++) {
         k.ash(x, F + 1, 3, 9 - x + 1);
         k.ash(x, F + 1, -1, x - 4);
      }
   }

   private static void temple(WasteUnderKit k) {
      // two steps, four columns, a plain gable
      for (int x = -4; x <= 4; x++) {
         k.set(x, F + 1, -12, Math.abs(x) <= 2 ? step(Blocks.POLISHED_DIORITE_STAIRS, Direction.NORTH) : Blocks.POLISHED_DIORITE.defaultBlockState());
         if (Math.abs(x) == 4 || Math.abs(x) == 2) {
            k.set(x, F + 2, -12, Blocks.POLISHED_DIORITE);
            k.fill(x, F + 3, -12, x, F + 5, -12, along(Blocks.QUARTZ_PILLAR, Direction.Axis.Y));
            if (Math.abs(x) == 2) {
               k.set(x, F + 1, -12, Blocks.POLISHED_DIORITE);
            }
         }
         k.set(x, F + 6, -12, Blocks.POLISHED_DIORITE);
         if (Math.abs(x) <= 3) {
            k.set(x, F + 7, -12, x == 0 ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState() : Math.abs(x) == 3 ? step(Blocks.POLISHED_DIORITE_STAIRS, x < 0 ? Direction.EAST : Direction.WEST) : Blocks.POLISHED_DIORITE.defaultBlockState());
         }
         if (Math.abs(x) <= 1) {
            k.set(x, F + 8, -12, x == 0 ? Blocks.POLISHED_DIORITE.defaultBlockState() : step(Blocks.POLISHED_DIORITE_STAIRS, x < 0 ? Direction.EAST : Direction.WEST));
         }
      }
      // inside: a figure without a face between two bowls of cold fire, the chest at its feet
      k.fill(-1, F + 2, -17, 1, F + 2, -17, Blocks.POLISHED_DEEPSLATE);
      k.set(0, F + 3, -17, Blocks.POLISHED_DIORITE);
      k.set(0, F + 4, -17, Blocks.POLISHED_DIORITE);
      k.set(0, F + 5, -17, Blocks.CHISELED_STONE_BRICKS);
      k.set(-1, F + 4, -17, Blocks.DIORITE_WALL);
      k.set(1, F + 4, -17, Blocks.DIORITE_WALL);
      k.chest(0, F + 2, -16, Direction.SOUTH, "vault");
      for (int s = -1; s <= 1; s += 2) {
         k.set(3 * s, F + 2, -16, Blocks.CHISELED_STONE_BRICKS);
         k.set(3 * s, F + 3, -16, Blocks.SOUL_CAMPFIRE);
         k.set(4 * s, F + 2, -14, slab(Blocks.POLISHED_DIORITE_SLAB, false));
         k.set(4 * s, F + 2, -15, slab(Blocks.POLISHED_DIORITE_SLAB, false));
      }
      // the fountain before it, dry, its bowl cracked
      for (int x = -1; x <= 1; x++) {
         for (int z = -7; z <= -5; z++) {
            boolean middle = x == 0 && z == -6, corner = x != 0 && z != -6;
            k.set(x, F + 1, z, middle ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState() : corner ? slab(Blocks.POLISHED_ANDESITE_SLAB, false)
                  : step(Blocks.POLISHED_ANDESITE_STAIRS, x < 0 ? Direction.EAST : x > 0 ? Direction.WEST : z == -7 ? Direction.SOUTH : Direction.NORTH));
         }
      }
      k.set(0, F + 2, -6, Blocks.ANDESITE_WALL);
      k.set(0, F + 3, -6, slab(Blocks.POLISHED_ANDESITE_SLAB, false));
   }

   private static void lamps(WasteUnderKit k) {
      int n = 0;
      for (int[] s : new int[][] {{-3, 3}, {3, -3}, {-3, -9}, {3, -10}, {-3, 7}}) {
         int y = F + 1;
         while (!k.open(s[0], y, s[1])) {
            y++;
         }
         k.set(s[0], y, s[1], Blocks.POLISHED_DEEPSLATE);
         k.fill(s[0], y + 1, s[1], s[0], y + 3, s[1], Blocks.POLISHED_DEEPSLATE_WALL);
         k.set(s[0], y + 4, s[1], n++ == 9 ? slab(Blocks.POLISHED_DEEPSLATE_SLAB, false) : WasteUnderKit.LAMP);
      }
   }

   private static void gate(WasteUnderKit k) {
      // the gate's crown: a ring of cut stones 3 deep, dark, with a paler outer course; its east shoulder has slipped
      for (int z = 9; z <= 11; z++) {
         for (int x = -9; x <= 9; x++) {
            for (int y = -6; y <= 10; y++) {
               double r = Math.hypot(x, y + 1);
               boolean ring = r >= 5.6 && r < 8.7, mouth = r < 5.6 && y > -2 || Math.abs(x) <= 4 && y < 0;
               if (mouth || !ring || k.dug(x, y, z)) {
                  if (r < 5.6 && y >= 1 && !k.dug(x, y, z)) {
                     k.set(x, y, z, WastePiece.AIR);
                  }
                  continue;
               }
               if (x > 5 && y > 3 + (z & 1)) {
                  continue;
               }
               boolean outer = r >= 7.7, key = Math.abs(x) <= 1 && y > 3;
               if (outer && z == 10) {
                  k.set(x, y, z, Blocks.TUFF_BRICKS);
               } else if (outer && k.patch(x * 2, y, z, 4) < 0.45) {
                  k.set(x, y, z, Blocks.POLISHED_TUFF);
               } else if (!outer) {
                  int stone = (int) Math.floor((Math.atan2(y + 1, x) / Math.PI + 1) * 13);
                  k.set(x, y, z, key ? Blocks.CHISELED_DEEPSLATE : (stone & 1) == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_BRICKS);
               }
            }
         }
      }
      k.fill(-1, 8, 9, 1, 8, 11, Blocks.CHISELED_DEEPSLATE);
      k.set(0, 9, 10, slab(Blocks.POLISHED_DEEPSLATE_SLAB, false));
      // the slipped stones, sunk where they fell
      for (int[] s : new int[][] {{9, 13, 2}, {10, 13, 1}, {11, 15, 1}, {8, 15, 1}, {13, 12, 2}, {13, 13, 1}}) {
         int t = k.top(s[0], s[1]);
         k.fill(s[0], t, s[1], s[0], t + s[2], s[1], s[2] == 2 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_BRICKS);
      }
      // the tops of two gate towers, only their merlons out of the ash
      for (int s = -1; s <= 1; s += 2) {
         for (int x = 11; x <= 15; x++) {
            for (int z = 7; z <= 11; z++) {
               boolean rim = x == 11 || x == 15 || z == 7 || z == 11;
               if (!rim || s > 0 && x + z > 22) {
                  continue;
               }
               int t = k.top(s * x, z);
               for (int y = t - 1; y <= t + ((x + z & 1) == 0 ? 3 : 2); y++) {
                  k.set(s * x, y, z, y == t + 3 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_BRICKS);
               }
            }
         }
      }
   }

   private static double height(WasteUnderKit k, int x, int z) {
      double across = 1 - Terrain.smooth(6, 16.5, Math.abs(x + 1.0)), back = Terrain.smooth(-17.5, -4, z);
      return 5.4 * across * back * (1 - Terrain.smooth(8.5, 9.5, z)) + 0.0 * k.y0;
   }

   /** The dune the arch stands out of: it covers the street, steep at the gate, long and low to the north. */
   private static void dune(WasteUnderKit k) {
      for (int x = -17; x <= 17; x++) {
         for (int z = -18; z <= 10; z++) {
            double h = height(k, x, Math.min(z, 8));
            int g = k.top(x, z), whole = (int) h;
            if (h < 0.12) {
               continue;
            }
            for (int y = 1; y <= whole; y++) {
               k.set(x, g + y, z, y < whole ? Blocks.TUFF.defaultBlockState() : Fill.state(Mat.ASH));
            }
            int thin = (int) ((h - whole) * 8);
            k.set(x, g + whole + 1, z, thin > 0 ? Fill.state(Mat.of(Mat.ASH_LAYERS, thin)) : WastePiece.AIR);
         }
      }
   }

   private static void drift(WasteUnderKit k) {
      // ash along the east kerb, deepest against the walls
      for (int z = 4; z >= -11; z--) {
         for (int x = 2; x <= 4; x++) {
            double d = (x - 1.4) * 2.1 + 2.5 * k.patch(0, 0, z * 2, 6);
            k.ash(x, F + 1, z, Math.min(7, (int) d));
         }
         k.ash(-4, F + 1, z, (int) (2.5 + 2 * k.patch(5, 0, z * 2, 6)));
      }
   }
}
