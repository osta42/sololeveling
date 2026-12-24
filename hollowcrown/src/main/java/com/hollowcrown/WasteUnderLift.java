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
import net.minecraft.world.level.block.state.BlockState;

/**
 * stone-lift: a great hoist over a square shaft. The platform hangs jammed and tilted halfway down; a stair goes round the
 * shaft behind its wall, with arches to look out of. Below: the hall where the counterweight came down, the winch, a workshop.
 */
final class WasteUnderLift {
   private static final int F = -24;
   private static final int SHAFT = 1, STAIR = 2, HALL = 3, WORK = 4;
   static final int[][] GUARDS = {{-5, F + 1, 0}, {-11, F + 1, -6}, {-9, F + 1, 4}, {-8, F + 1, 13}};

   private WasteUnderLift() {
   }

   static void build(WasteUnderKit k) {
      k.box(SHAFT, -3, F + 1, -3, 3, 3, 3);
      // three flights of eight, each along one side: south, east, north
      k.box(STAIR, -6, 1, 5, -5, 3, 6);
      for (int i = 0; i < 9; i++) {
         int drop = Math.min(8, i);
         k.box(STAIR, -4 + i, -drop + 1, 5, -4 + i, i <= 4 ? 3 : -drop + 5, 6);
         k.box(STAIR, 5, -8 - drop + 1, 4 - i, 6, -8 - drop + 5, 4 - i);
         k.box(STAIR, 4 - i, -16 - drop + 1, -6, 4 - i, -16 - drop + 5, -5);
      }
      k.box(STAIR, 5, -7, 5, 6, -3, 6);
      k.box(STAIR, 5, -15, -6, 6, -11, -5);
      k.box(STAIR, -6, F + 1, -6, -5, F + 5, -5);
      // arches from the stair into the shaft
      for (int c = -2; c <= 2; c += 4) {
         for (int i = c - 1; i <= c + 1; i++) {
            int s = -(Math.min(8, c + 4)), top = i == c ? 4 : 3;
            k.box(STAIR, i, s + 1, 4, i, s + top, 4);
            k.box(STAIR, 4, s - 8 + 1, -i, 4, s - 8 + top, -i);
            k.box(STAIR, -i, s - 16 + 1, -4, -i, s - 16 + top, -4);
         }
      }
      // the way onto the platform, in the middle of the east side
      k.box(STAIR, 4, -12 + 1, 0, 4, -12 + 4, 0);
      // the foot of the shaft and the hall
      k.box(SHAFT, -6, F + 1, -4, -4, F + 5, -3);
      k.box(HALL, -7, F + 1, -2, -4, F + 5, 2);
      k.box(HALL, -7, F + 6, -1, -4, F + 6, 1);
      for (int x = -17; x <= -8; x++) {
         for (int z = -9; z <= 8; z++) {
            int d = Math.min(x + 17, -8 - x);
            k.box(HALL, x, F + 1, z, x, F + (d == 0 ? 7 : d == 1 ? 9 : 10), z);
         }
      }
      // the slot the counterweight ran in
      k.box(HALL, -14, F + 11, -4, -11, F + 15, -2);
      k.box(WORK, -11, F + 1, 9, -9, F + 4, 10);
      for (int x = -14; x <= -3; x++) {
         for (int z = 11; z <= 17; z++) {
            k.box(WORK, x, F + 1, z, x, F + (z == 11 || z == 17 ? 4 : 5), z);
         }
      }
      k.line((room, x, y, z, face) -> paint(k, room, x, y, z, face));
      stair(k);
      shaft(k);
      platform(k);
      hall(k);
      workshop(k);
      above(k);
   }

   private static BlockState paint(WasteUnderKit k, int room, int x, int y, int z, int face) {
      double wear = k.patch(x, y, z, 5);
      Block b;
      if (room == SHAFT) {
         boolean guide = Math.abs(x) == 4 && Math.abs(z) == 0 || Math.abs(z) == 4 && Math.abs(x) == 0;
         int course = Math.floorMod(y - F, 8);
         b = face == FLOOR ? (wear > 0.2 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES) : guide ? Blocks.POLISHED_DEEPSLATE : course == 0 ? Blocks.SMOOTH_BASALT
               : wear > 0.4 ? Blocks.CRACKED_DEEPSLATE_BRICKS : wear < -0.45 ? Blocks.DEEPSLATE : Blocks.DEEPSLATE_BRICKS;
      } else if (room == STAIR) {
         b = face == FLOOR ? Blocks.DEEPSLATE_TILES : face == ROOF ? Blocks.DEEPSLATE_TILES : wear > 0.4 ? Blocks.TUFF : Blocks.TUFF_BRICKS;
      } else if (face == FLOOR) {
         b = room == WORK ? (wear > 0.2 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES)
               : Math.floorMod(x, 5) == 0 || Math.floorMod(z, 5) == 0 ? Blocks.POLISHED_TUFF : wear > 0.35 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES;
      } else if (face == ROOF) {
         b = room == HALL && Math.floorMod(z, 4) == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_TILES;
      } else {
         int h = y - F;
         b = h == 1 ? Blocks.POLISHED_DEEPSLATE : h == 6 && room == HALL ? Blocks.CHISELED_TUFF_BRICKS : wear > 0.4 ? Blocks.TUFF : Blocks.TUFF_BRICKS;
      }
      return b.defaultBlockState();
   }

   private static void stair(WasteUnderKit k) {
      BlockState east = step(Blocks.DEEPSLATE_TILE_STAIRS, Direction.WEST), north = step(Blocks.DEEPSLATE_TILE_STAIRS, Direction.SOUTH),
            west = step(Blocks.DEEPSLATE_TILE_STAIRS, Direction.EAST);
      for (int i = 1; i <= 8; i++) {
         for (int w = 5; w <= 6; w++) {
            // each tread stands on the block that carries it; the last of a flight lies flush with the landing
            k.set(-5 + i, -i + 1, w, east);
            k.set(w, -8 - i + 1, 5 - i, north);
            k.set(5 - i, -16 - i + 1, -w, west);
         }
      }
      // sills to lean on in the arches
      for (int c = -2; c <= 2; c += 4) {
         for (int i = c - 1; i <= c + 1; i++) {
            int s = -(c + 4);
            sill(k, i, s + 1, 4);
            if (i != 0) {
               sill(k, 4, s - 7, -i);
            }
            sill(k, -i, s - 15, -4);
         }
      }
      // lamps at the turns: burning, dead, burning
      k.set(6, -5, 6, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.WEST));
      k.set(6, -13, -6, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.WEST));
      k.set(6, -11, 0, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.WEST));
      k.set(-6, F + 3, -6, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.EAST));
   }

   private static void sill(WasteUnderKit k, int x, int y, int z) {
      if (k.dug(x, y, z)) {
         k.set(x, y, z, Blocks.POLISHED_DEEPSLATE_WALL);
      }
   }

   private static void shaft(WasteUnderKit k) {
      // the ropes: two still hold the platform, one has parted, one is gone
      k.fill(-2, -10, -2, -2, 9, -2, WasteUnderKit.CHAIN);
      k.fill(2, -10, 2, 2, 9, 2, WasteUnderKit.CHAIN);
      k.fill(-2, -3, 2, -2, 9, 2, WasteUnderKit.CHAIN);
      // what broke off the platform lies at the bottom, in the ash that has blown in
      for (int x = -3; x <= 3; x++) {
         for (int z = -3; z <= 3; z++) {
            double d = Math.hypot(x - 1.5, z - 1.5) + 0.8 * k.patch(x * 3, 1, z * 3, 5);
            if (d < 1.6) {
               k.set(x, F + 1, z, Blocks.POLISHED_DEEPSLATE);
            }
            k.ash(x, k.open(x, F + 1, z) ? F + 1 : F + 2, z, (int) Math.round(6 - 1.7 * d));
         }
      }
      k.set(2, F + 2, 2, slab(Blocks.POLISHED_DEEPSLATE_SLAB, false));
      k.set(3, F + 1, 0, step(Blocks.POLISHED_DEEPSLATE_STAIRS, Direction.EAST));
      k.set(3, F + 4, -3, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.WEST));
   }

   private static void platform(WasteUnderKit k) {
      // it leans to the north-west corner's missing rope: one corner a block lower, one broken away
      for (int x = -2; x <= 2; x++) {
         for (int z = -2; z <= 2; z++) {
            if (x + z >= 3 && x < 2 || x == -2 && z == 2) {
               continue;
            }
            boolean rim = Math.abs(x) == 2 || Math.abs(z) == 2;
            k.set(x, -12, z, rim ? Blocks.POLISHED_DEEPSLATE : x == 0 && z == 0 ? Blocks.CHISELED_DEEPSLATE : Blocks.DEEPSLATE_TILES);
            k.set(x, -13, z, rim ? bracket(Blocks.POLISHED_DEEPSLATE_STAIRS, x == -2 ? Direction.EAST : x == 2 ? Direction.WEST : z == -2 ? Direction.SOUTH : Direction.NORTH)
                  : Blocks.POLISHED_DEEPSLATE.defaultBlockState());
         }
      }
      k.set(-2, -11, -2, Blocks.CHISELED_DEEPSLATE);
      k.set(2, -11, 2, Blocks.CHISELED_DEEPSLATE);
      k.set(2, -12, 2, Blocks.POLISHED_DEEPSLATE);
      // it has jammed against the landing: two stones to step across
      k.set(3, -12, 0, Blocks.POLISHED_DEEPSLATE);
      k.set(3, -12, -1, Blocks.POLISHED_DEEPSLATE);
      k.set(3, -13, 0, bracket(Blocks.POLISHED_DEEPSLATE_STAIRS, Direction.EAST));
      k.set(4, -12, 0, Blocks.DEEPSLATE_TILES);
      k.chest(-1, -11, -1, Direction.EAST, "ruin");
      k.set(-1, -11, 0, Blocks.BARREL.defaultBlockState().setValue(net.minecraft.world.level.block.BarrelBlock.FACING, Direction.UP));
      k.set(0, -11, -2, WasteUnderKit.LAMP);
   }

   private static void hall(WasteUnderKit k) {
      // the counterweight: it came down through its slot and broke the floor
      k.fill(-14, F + 1, -4, -11, F + 5, -2, Blocks.POLISHED_ANDESITE);
      k.fill(-14, F + 3, -4, -11, F + 3, -2, Blocks.CHISELED_STONE_BRICKS);
      k.set(-11, F + 5, -2, step(Blocks.POLISHED_ANDESITE_STAIRS, Direction.WEST));
      k.set(-14, F + 1, -2, step(Blocks.COBBLED_DEEPSLATE_STAIRS, Direction.EAST));
      k.fill(-13, F + 6, -3, -13, F + 8, -3, WasteUnderKit.CHAIN);
      k.fill(-12, F + 6, -3, -12, F + 6, -3, WasteUnderKit.CHAIN);
      k.fill(-12, F + 12, -3, -12, F + 15, -3, WasteUnderKit.CHAIN);
      for (int x = -16; x <= -9; x++) {
         for (int z = -7; z <= 1; z++) {
            double d = Math.max(Math.abs(x + 12.5) - 2, Math.abs(z + 3) - 1.5) + 1.2 * k.patch(x * 3, 2, z * 3, 4);
            if (d < 0.9) {
               k.set(x, F, z, k.hash(x, 0, z) % 2 == 0 ? Blocks.COBBLED_DEEPSLATE : Blocks.CRACKED_DEEPSLATE_TILES);
               if (k.hash(x, 1, z) % 3 == 0) {
                  k.stand(x, F + 1, z, slab(Blocks.COBBLED_DEEPSLATE_SLAB, false));
               }
            }
         }
      }
      // the winch: a drum of stone between two cheeks, its chain run out over the floor
      for (int x : new int[] {-16, -12}) {
         for (int z = 4; z <= 8; z++) {
            int h = z == 4 || z == 8 ? 2 : 4;
            k.fill(x, F + 1, z, x, F + h, z, Blocks.POLISHED_DEEPSLATE);
            k.set(x, F + h + 1, z, z == 4 || z == 8 ? step(Blocks.POLISHED_DEEPSLATE_STAIRS, z == 4 ? Direction.SOUTH : Direction.NORTH) : slab(Blocks.POLISHED_DEEPSLATE_SLAB, false));
         }
      }
      for (int x = -15; x <= -13; x++) {
         for (int y = 2; y <= 4; y++) {
            for (int z = 5; z <= 7; z++) {
               if (y != 3 || z != 6) {
                  k.set(x, F + y, z, x == -14 && (y == 4 || z == 5) ? along(Blocks.CHAIN, Direction.Axis.X) : along(Blocks.POLISHED_BASALT, Direction.Axis.X));
               } else {
                  k.set(x, F + y, z, along(Blocks.POLISHED_BASALT, Direction.Axis.X));
               }
            }
         }
      }
      for (int z = 1; z <= 4; z++) {
         k.stand(-14, F + 1, z, along(Blocks.CHAIN, Direction.Axis.Z));
      }
      // the keeper's place against the north wall, behind the fallen weight: the best of the store
      k.fill(-14, F + 1, -9, -11, F + 1, -9, Blocks.POLISHED_DEEPSLATE);
      k.chest(-13, F + 2, -9, Direction.SOUTH, "vault");
      k.set(-12, F + 2, -9, Blocks.DECORATED_POT);
      k.set(-14, F + 2, -9, WasteUnderKit.LAMP);
      k.set(-11, F + 2, -9, Blocks.CHISELED_DEEPSLATE);
      k.fill(-13, F + 1, -8, -12, F + 1, -8, step(Blocks.POLISHED_DEEPSLATE_STAIRS, Direction.NORTH));
      // half columns and lamps
      for (int z : new int[] {-8, 0, 4}) {
         k.fill(-8, F + 1, z == 0 ? 3 : z, -8, F + 6, z == 0 ? 3 : z, along(Blocks.POLISHED_BASALT, Direction.Axis.Y));
      }
      k.hang(-10, F + 11, 2, 4, true);
      k.hang(-15, F + 11, 1, 3, true);
      k.hang(-10, F + 11, -7, 3, true);
      k.hang(-15, F + 8, -7, 2, false);
      k.set(-17, F + 4, -1, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.EAST));
      k.set(-17, F + 4, 6, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.EAST));
      k.set(-8, F + 4, 7, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.WEST));
   }

   private static void workshop(WasteUnderKit k) {
      k.set(-14, F + 1, 13, Blocks.BLAST_FURNACE.defaultBlockState().setValue(net.minecraft.world.level.block.AbstractFurnaceBlock.FACING, Direction.EAST));
      k.set(-14, F + 1, 14, Blocks.CHISELED_TUFF_BRICKS);
      k.set(-14, F + 2, 13, Blocks.TUFF_BRICKS);
      k.fill(-14, F + 3, 13, -14, F + 4, 13, Blocks.TUFF_BRICK_WALL);
      k.set(-14, F + 1, 12, Blocks.CAULDRON);
      k.set(-11, F + 1, 14, Blocks.SMITHING_TABLE);
      k.set(-12, F + 1, 16, WasteUnderKit.facing(Blocks.DAMAGED_ANVIL, Direction.NORTH));
      k.set(-10, F + 1, 17, WasteUnderKit.facing(Blocks.GRINDSTONE, Direction.NORTH).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.ATTACH_FACE, net.minecraft.world.level.block.state.properties.AttachFace.FLOOR));
      // a new link for the chain, never finished: a bench down the middle
      k.fill(-8, F + 1, 14, -6, F + 1, 14, slab(Blocks.POLISHED_DEEPSLATE_SLAB, true));
      k.set(-7, F + 2, 14, along(Blocks.CHAIN, Direction.Axis.X));
      k.set(-6, F + 2, 14, WasteUnderKit.LAMP);
      k.chest(-3, F + 1, 16, Direction.WEST, "cache");
      k.set(-3, F + 1, 17, Blocks.BARREL);
      k.set(-3, F + 2, 17, Blocks.BARREL);
      k.set(-4, F + 1, 17, Blocks.BARREL);
      k.set(-3, F + 1, 11, Blocks.POLISHED_DEEPSLATE);
      k.set(-4, F + 1, 11, slab(Blocks.POLISHED_DEEPSLATE_SLAB, false));
      k.hang(-10, F + 6, 13, 1, true);
      k.set(-14, F + 3, 16, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.EAST));
      k.set(-3, F + 3, 13, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.WEST));
      for (int x = -9; x <= -5; x += 2) {
         k.set(x, F + 3, 17, WasteUnderKit.CHAIN);
         k.set(x, F + 4, 17, WasteUnderKit.CHAIN);
      }
   }

   private static void above(WasteUnderKit k) {
      int g = Math.max(k.top(-8, 0), Math.max(k.top(8, 0), 0));
      // paving that the ash has half taken
      for (int x = -11; x <= 11; x++) {
         for (int z = -10; z <= 10; z++) {
            int t = k.top(x, z);
            if (k.dug(x, t, z)) {
               continue;
            }
            double r = Math.max(Math.abs(x), Math.abs(z)) + 3.2 * k.patch(x * 2, 5, z * 2, 9);
            if (r < 8.5 || Math.abs(z) <= 7 && Math.abs(x) <= 7) {
               k.set(x, t, z, Math.max(Math.abs(x), Math.abs(z)) == 4 ? Blocks.POLISHED_DEEPSLATE : k.patch(x, 6, z, 4) > 0.3 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES);
               if (r < 7 || Math.abs(z) <= 7 && Math.abs(x) <= 7) {
                  k.set(x, t + 1, z, WastePiece.AIR);
               }
            }
         }
      }
      // a kerb round the shaft and the stair's well, broken on the north side
      for (int i = -4; i <= 4; i++) {
         kerb(k, 4, i, i == 0 || i == 1 ? 0 : 1);
         kerb(k, -4, i, 1);
         kerb(k, i, -4, i > -1 && i < 3 ? 0 : 1);
         kerb(k, i, 4, 1);
      }
      for (int x = -3; x <= 2; x++) {
         kerb(k, x, 7, 1);
      }
      kerb(k, 1, 5, 1);
      kerb(k, 1, 6, 1);
      // the hoist: two great piers, battered, and the beam across; its east end has broken off and lies below
      for (int s = -1; s <= 1; s += 2) {
         int cx = 8 * s, h = s < 0 ? 15 : 13;
         for (int y = -3; y <= h; y++) {
            int wide = y <= 2 ? 2 : 1, deep = y <= 2 ? 3 : y <= 8 ? 2 : 1;
            for (int x = -wide; x <= wide; x++) {
               for (int z = -deep; z <= deep; z++) {
                  if (cx + x * s == 0 || Math.abs(cx + x) <= 6 && y <= 0) {
                     continue; // the stair passes under
                  }
                  boolean corner = Math.abs(x) == wide && Math.abs(z) == deep;
                  if (s > 0 && y > 10 && x + z + k.hash(x, 0, z) % 2 > 12 - y + 1) {
                     continue;
                  }
                  k.set(cx + x, g + y, z, y == 2 || y == 8 ? Blocks.POLISHED_DEEPSLATE : corner ? Blocks.POLISHED_BASALT.defaultBlockState().getBlock() : k.patch(cx + x, y, z, 4) > 0.35 ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.DEEPSLATE_BRICKS);
               }
            }
         }
      }
      for (int x = -11; x <= 5; x++) {
         for (int z = -1; z <= 1; z++) {
            int end = 5 - (z == 0 ? 0 : z < 0 ? 2 : 1);
            if (x <= end) {
               k.set(x, g + 14, z, Math.floorMod(x, 4) == 0 ? Blocks.CHISELED_DEEPSLATE : Blocks.POLISHED_DEEPSLATE);
               if (x <= end - 1) {
                  k.set(x, g + 15, z, Blocks.DEEPSLATE_BRICKS);
               }
               if (z == 0 && x < end - 2) {
                  k.set(x, g + 16, z, slab(Blocks.DEEPSLATE_BRICK_SLAB, false));
               }
            }
         }
      }
      k.set(-6, g + 13, 0, bracket(Blocks.POLISHED_DEEPSLATE_STAIRS, Direction.WEST));
      // the wheel in the beam's middle, over the shaft
      for (int x = -4; x <= 4; x++) {
         for (int y = -4; y <= 4; y++) {
            double r = Math.hypot(x, y);
            boolean spoke = r < 3.4 && (x == 0 || y == 0), rim = r >= 3.3 && r < 4.3;
            if ((rim || spoke || r < 1.3) && !(x > 1 && y < -1 && x - y > 5)) {
               k.set(x, g + 10 + y, 0, rim ? Blocks.POLISHED_TUFF.defaultBlockState() : r < 1.3 ? Blocks.CHISELED_DEEPSLATE.defaultBlockState() : along(Blocks.POLISHED_BASALT, x == 0 ? Direction.Axis.Y : Direction.Axis.X));
            }
         }
      }
      // the ropes come down from the beam itself
      for (int[] s : new int[][] {{-2, -2}, {2, 2}, {-2, 2}}) {
         k.set(s[0], g + 14, s[1], Blocks.POLISHED_DEEPSLATE);
         k.fill(s[0], 10, s[1], s[0], g + 13, s[1], WasteUnderKit.CHAIN);
      }
      // the fallen end of the beam
      for (int i = 0; i <= 5; i++) {
         int x = 11 + i, z = 5 + i / 3, t = k.top(x, z);
         k.fill(x, t, z, x, t + (i < 4 ? 2 : 1), z + 1, i == 0 ? Blocks.CHISELED_DEEPSLATE : Blocks.POLISHED_DEEPSLATE);
      }
   }

   private static void kerb(WasteUnderKit k, int x, int z, int h) {
      int t = k.top(x, z);
      if (!k.dug(x, t, z)) {
         k.set(x, t, z, Blocks.POLISHED_DEEPSLATE);
         k.set(x, t + 1, z, h > 0 ? (k.patch(x * 3, 1, z * 3, 5) > 0.3 ? slab(Blocks.POLISHED_DEEPSLATE_SLAB, false) : Blocks.POLISHED_DEEPSLATE.defaultBlockState()) : WastePiece.AIR);
      }
   }
}
