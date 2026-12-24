package com.hollowcrown;

import static com.hollowcrown.WasteUnderKit.FLOOR;
import static com.hollowcrown.WasteUnderKit.ROOF;
import static com.hollowcrown.WasteUnderKit.along;
import static com.hollowcrown.WasteUnderKit.bracket;
import static com.hollowcrown.WasteUnderKit.slab;
import static com.hollowcrown.WasteUnderKit.step;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;

/**
 * under-ruin: the corner of a house stands over the hollow that swallowed the rest of it. Under its floor a cave leads down
 * to where the rock broke into a store of the old works: a vaulted hall of racks, jars and a loading crane, and a strongroom.
 */
final class WasteUnderStore {
   /** The cave's floor and the store's. */
   private static final int C = -12, F = -21;
   private static final int MOUTH = 1, CAVE = 2, HALL = 3, STRONG = 4;
   static final int[][] GUARDS = {{-4, C + 1, -11}, {0, F + 1, 9}, {9, F + 1, 3}, {9, F + 1, -8}};

   private WasteUnderStore() {
   }

   /** How far the mouth's floor has sunk at z. */
   private static int sunk(int z) {
      return z >= 13 ? 0 : z >= -3 ? (int) Math.round((13 - z) * 0.5) : Math.min(12, 8 + (-3 - z));
   }

   static void build(WasteUnderKit k) {
      // the mouth: a hollow that narrows and deepens towards the house, then runs on under its floor
      for (int z = 13; z >= -9; z--) {
         double mid = 1.5 * Math.sin(z / 4.0) - (z < 0 ? 0.35 * -z : 0), half = z > 0 ? 2.6 + 2.6 * Terrain.smooth(-1, 7, z) - 1.6 * Terrain.smooth(9, 14, z) : 2.4;
         half += 0.8 * k.patch(3, 0, z * 3, 7);
         for (int x = -13; x <= 13; x++) {
            double d = Math.abs(x - mid) / half;
            if (d > 1) {
               continue;
            }
            int floor = -sunk(z) + (d > 0.72 ? 1 : 0) + (d > 0.9 ? 1 : 0);
            k.box(MOUTH, x, floor + 1, z, x, z > 0 ? 3 : Math.min(-3, -sunk(z) + (d < 0.6 ? 5 : 4)), z);
         }
      }
      // the cave
      for (int x = -13; x <= 5; x++) {
         for (int z = -17; z <= -5; z++) {
            double e = Math.pow((x + 4) / 9.2, 2) + Math.pow((z + 11) / 6.2, 2) + 0.22 * k.patch(x * 2, 0, z * 2, 6);
            if (e < 1) {
               int rise = (int) Math.round(7.5 * Math.sqrt(1 - e) + 0.9 * k.patch(x * 3, 9, z * 3, 5));
               int lift = e > 0.86 ? 1 : 0;
               if (rise >= 3) {
                  k.box(CAVE, x, C + 1 + lift, z, x, Math.min(C + rise, -4), z);
               }
            }
         }
      }
      // the store: two rows of piers, three vaults side by side
      for (int x = -13; x <= 13; x++) {
         for (int z = -3; z <= 13; z++) {
            int d = Math.min(Math.min(Math.abs(x + 9), Math.abs(x)), Math.abs(x - 9)), up = d <= 1 ? 9 : d == 2 ? 8 : d == 3 ? 7 : 6;
            k.box(HALL, x, F + 1, z, x, F + up - (rib(z) ? 1 : 0), z);
         }
      }
      // where the cave's floor gave way into it
      for (int z = -7; z <= -4; z++) {
         for (int x = -12; x <= -7; x++) {
            double w = Math.abs(x + 9.5) / 2.9 + 0.2 * k.patch(x * 4, 0, z * 4, 5);
            if (w <= 1) {
               int floor = C - (z == -7 ? 0 : z == -6 ? 1 : z == -5 ? 2 : 3);
               k.box(z >= -4 ? HALL : CAVE, x, floor + 1, z, x, floor + (z == -4 ? 4 : 5), z);
            }
         }
      }
      k.box(STRONG, 5, F + 1, -13, 12, F + 5, -6);
      k.box(STRONG, 6, F + 6, -12, 11, F + 6, -7);
      k.box(STRONG, 8, F + 1, -5, 10, F + 4, -4);
      k.line((room, x, y, z, face) -> paint(k, room, x, y, z, face));
      cave(k);
      slope(k);
      hall(k);
      strongroom(k);
      above(k);
   }

   private static boolean rib(int z) {
      return Math.floorMod(z - 1, 4) == 0;
   }

   private static BlockState paint(WasteUnderKit k, int room, int x, int y, int z, int face) {
      double wear = k.patch(x, y, z, 5);
      Block b;
      if (room == MOUTH || room == CAVE) {
         if (y >= -1 && z <= 0 && face != FLOOR) {
            return Blocks.DEEPSLATE_BRICKS.defaultBlockState(); // the house's footings, seen from below
         }
         int band = Math.floorMod(y + (int) Math.round(1.5 * k.patch(x, 0, z, 14)), 7);
         b = face == FLOOR ? (wear > 0.25 ? Blocks.GRAVEL : wear < -0.25 ? Blocks.TUFF : Blocks.COBBLED_DEEPSLATE)
               : band <= 1 ? Blocks.TUFF : band == 2 ? Blocks.SMOOTH_BASALT : band <= 4 ? Blocks.COBBLED_DEEPSLATE : Blocks.DEEPSLATE;
         if (room == MOUTH && face == FLOOR && z > 2) {
            b = wear > 0.3 ? Blocks.GRAVEL : wear < -0.35 ? Blocks.COBBLED_DEEPSLATE : Blocks.TUFF;
         }
      } else if (face == FLOOR) {
         b = Math.floorMod(x, 9) == 0 ? Blocks.POLISHED_ANDESITE : Math.floorMod(z, 4) == 1 ? Blocks.POLISHED_DEEPSLATE : wear > 0.4 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS;
         if (room == STRONG) {
            b = (x + z & 1) == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_TILES;
         }
      } else if (room == STRONG) {
         b = y == F + 3 ? Blocks.CHISELED_DEEPSLATE : Blocks.DEEPSLATE_TILES;
      } else if (face == ROOF) {
         b = rib(z) ? Blocks.POLISHED_ANDESITE : wear > 0.35 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS;
      } else {
         b = y == F + 1 ? Blocks.POLISHED_DEEPSLATE : rib(z) && Math.abs(x) >= 13 ? Blocks.POLISHED_ANDESITE : wear > 0.4 ? Blocks.ANDESITE : wear < -0.45 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS;
      }
      return b.defaultBlockState();
   }

   private static void cave(WasteUnderKit k) {
      // teeth of stone from the roof and floor, in groups
      for (int[] s : new int[][] {{-9, -13, 3}, {-8, -14, 2}, {-10, -13, 1}, {0, -14, 3}, {1, -13, 2}, {-3, -15, 2}, {2, -10, 1}, {-2, -14, 1}}) {
         int roof = C + 1;
         while (roof < 0 && k.dug(s[0], roof, s[1])) {
            roof++;
         }
         spike(k, s[0], roof - 1, s[1], Math.min(s[2], roof - C - 4), false);
      }
      for (int[] s : new int[][] {{-9, -14, 2}, {1, -14, 2}, {2, -13, 1}, {-4, -16, 1}, {-10, -10, 1}}) {
         int floor = C + 1;
         while (floor < C + 3 && !k.dug(s[0], floor, s[1])) {
            floor++;
         }
         if (k.dug(s[0], floor, s[1])) {
            spike(k, s[0], floor, s[1], s[2], true);
         }
      }
      for (int[] s : new int[][] {{-8, -9}, {-11, -12}, {-6, -15}, {3, -10}}) {
         k.stand(s[0], C + 1, s[1], Blocks.COBBLED_DEEPSLATE_WALL.defaultBlockState());
         k.stand(s[0], C + 2, s[1], WasteUnderKit.LAMP);
      }
      // someone kept a fire here: a dead one, a bedroll, a lamp still burning on a stone
      k.set(-4, C + 1, -8, Blocks.SOUL_CAMPFIRE.defaultBlockState().setValue(net.minecraft.world.level.block.CampfireBlock.LIT, false));
      k.stand(-1, C + 1, -9, Blocks.COBBLED_DEEPSLATE.defaultBlockState());
      k.stand(-1, C + 2, -9, WasteUnderKit.LAMP);
      k.stand(-2, C + 1, -7, Blocks.GRAY_CARPET.defaultBlockState());
      k.stand(-3, C + 1, -7, Blocks.GRAY_CARPET.defaultBlockState());
      k.chest(0, C + 1, -12, Direction.WEST, "cache");
      for (int[] s : new int[][] {{-12, C + 3, -11}, {-10, C + 4, -15}, {4, C + 3, -11}, {-3, C + 3, -17}, {3, C + 4, -8}}) {
         for (Direction d : Direction.Plane.HORIZONTAL) {
            for (int out = 0; out < 4; out++) {
               int x = s[0] - d.getStepX() * out, z = s[2] - d.getStepZ() * out;
               if (k.dug(x, s[1], z) && k.solid(x + d.getStepX(), s[1], z + d.getStepZ())) {
                  k.lichen(x, s[1], z, d);
                  k.lichen(x, s[1] + 1, z, d);
                  break;
               }
            }
         }
      }
   }

   private static void spike(WasteUnderKit k, int x, int y, int z, int long_, boolean up) {
      for (int i = 0; i < long_; i++) {
         var part = i == long_ - 1 ? net.minecraft.world.level.block.state.properties.DripstoneThickness.TIP
               : i == long_ - 2 ? net.minecraft.world.level.block.state.properties.DripstoneThickness.FRUSTUM : net.minecraft.world.level.block.state.properties.DripstoneThickness.BASE;
         if (!k.dug(x, up ? y + i : y - i, z)) {
            return;
         }
         k.set(x, up ? y + i : y - i, z, Blocks.POINTED_DRIPSTONE.defaultBlockState().setValue(net.minecraft.world.level.block.PointedDripstoneBlock.TIP_DIRECTION, up ? Direction.UP : Direction.DOWN)
               .setValue(net.minecraft.world.level.block.PointedDripstoneBlock.THICKNESS, part));
      }
      // it grows out of its own stone
      k.set(x, up ? y - 1 : y + 1, z, Blocks.DRIPSTONE_BLOCK);
   }

   /** The heap of broken wall and rock down into the store: one block a step, wider at the foot. */
   private static void slope(WasteUnderKit k) {
      for (int z = -4; z <= 4; z++) {
         int mid = C - 3 - (z + 4);
         for (int x = -13; x <= -5; x++) {
            double off = Math.abs(x + 9.5) - 1.6 - 0.18 * (z + 4);
            int h = off <= 0 ? mid : mid - (int) Math.ceil(off * 1.3);
            for (int y = F + 1; y <= h; y++) {
               if (k.dug(x, y, z)) {
                  int n = k.hash(x, y, z) % 7;
                  k.set(x, y, z, y == h && n < 2 ? Blocks.GRAVEL : n < 4 ? Blocks.COBBLED_DEEPSLATE : n < 6 ? Blocks.TUFF : Blocks.STONE_BRICKS);
               }
            }
            if (h > F && k.hash(x, 1, z) % 4 == 0 && h < mid) {
               k.stand(x, h + 1, z, slab(Blocks.COBBLED_DEEPSLATE_SLAB, false));
            }
         }
      }
   }

   private static void hall(WasteUnderKit k) {
      for (int px : new int[] {-5, 4}) {
         for (int z : new int[] {1, 5, 9}) {
            if (px == -5 && z == 1) {
               continue; // broken off by the fall; its stump lies in the heap
            }
            for (int x = px; x <= px + 1; x++) {
               k.fill(x, F + 1, z, x, F + 1, z, Blocks.POLISHED_DEEPSLATE);
               k.fill(x, F + 2, z, x, F + 4, z, Blocks.POLISHED_ANDESITE);
               k.set(x, F + 5, z, Blocks.CHISELED_STONE_BRICKS);
            }
            k.set(px - 1, F + 5, z, bracket(Blocks.STONE_BRICK_STAIRS, Direction.EAST));
            k.set(px + 2, F + 5, z, bracket(Blocks.STONE_BRICK_STAIRS, Direction.WEST));
         }
      }
      // racks along the east wall and between the eastern piers: stone uprights, dark shelves, what is left on them
      for (int z = -1; z <= 11; z++) {
         boolean post = Math.floorMod(z + 1, 4) == 0;
         rack(k, 13, z, post, Direction.WEST);
      }
      for (int z : new int[] {2, 3, 4, 6, 7, 8}) {
         rack(k, 4, z, false, Direction.WEST);
         rack(k, 5, z, false, Direction.EAST);
      }
      // the great jars, along the south wall and in the west aisle; one has burst
      jar(k, -11, 11, false);
      jar(k, -11, 7, true);
      jar(k, 9, 12, false);
      // rails from the crane to the gate of the strongroom; the cart's load still on them
      for (int z = -2; z <= 10; z++) {
         k.stand(9, F + 1, z, Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, RailShape.NORTH_SOUTH));
      }
      // the crane in the middle vault: a beam on two posts, a hook, a stone on it
      for (int x : new int[] {-2, 2}) {
         k.fill(x, F + 1, 10, x, F + 6, 10, along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Y));
      }
      k.fill(-3, F + 7, 10, 3, F + 7, 10, along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
      k.set(-1, F + 6, 10, bracket(Blocks.DARK_OAK_STAIRS, Direction.WEST));
      k.set(1, F + 6, 10, bracket(Blocks.DARK_OAK_STAIRS, Direction.EAST));
      k.fill(0, F + 4, 10, 0, F + 6, 10, WasteUnderKit.CHAIN);
      k.set(0, F + 3, 10, Blocks.POLISHED_DEEPSLATE);
      k.set(0, F + 2, 10, Blocks.CHISELED_DEEPSLATE);
      // blocks waiting to be lifted
      k.fill(-2, F + 1, 12, -1, F + 1, 13, Blocks.POLISHED_DEEPSLATE);
      k.set(-2, F + 2, 13, Blocks.POLISHED_DEEPSLATE);
      k.set(1, F + 1, 13, Blocks.POLISHED_ANDESITE);
      k.chest(3, F + 1, 13, Direction.NORTH, "ruin");
      k.set(2, F + 1, 13, barrel(Direction.UP));
      // the foreman's desk by the north wall
      k.fill(-2, F + 1, -3, 1, F + 1, -3, slab(Blocks.DARK_OAK_SLAB, true));
      k.set(-2, F + 2, -3, Blocks.CANDLE);
      k.set(1, F + 2, -3, WasteUnderKit.LAMP);
      k.set(0, F + 1, -1, step(Blocks.DARK_OAK_STAIRS, Direction.SOUTH));
      // lamps: three alight of six
      k.hang(0, F + 9, 3, 2, true);
      k.hang(0, F + 9, 7, 2, true);
      k.hang(9, F + 9, 7, 2, true);
      k.hang(9, F + 9, 0, 2, true);
      k.hang(9, F + 9, 11, 2, false);
      k.hang(-9, F + 9, 7, 4, true);
      k.hang(0, F + 9, -1, 2, true);
      k.set(-13, F + 3, 10, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.EAST));
      k.set(6, F + 4, 13, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.NORTH));
      k.set(5, F + 4, -3, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.SOUTH));
      k.set(-6, F + 4, 6, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.NORTH));
      k.hang(-9, F + 9, 11, 3, true);
      k.set(-13, F + 3, 5, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.EAST));
   }

   private static BlockState barrel(Direction d) {
      return Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, d);
   }

   private static void rack(WasteUnderKit k, int x, int z, boolean post, Direction front) {
      if (!k.open(x, F + 1, z) || !k.open(x, F + 4, z)) {
         return;
      }
      if (post) {
         k.fill(x, F + 1, z, x, F + 5, z, Blocks.POLISHED_DEEPSLATE);
         return;
      }
      int n = k.hash(x, 0, z) % 8;
      BlockState shelf = slab(Blocks.DEEPSLATE_TILE_SLAB, true);
      k.set(x, F + 1, z, n < 3 ? barrel(front) : n < 5 ? along(Blocks.POLISHED_BASALT, front.getAxis()) : n == 5 ? Blocks.DECORATED_POT.defaultBlockState() : Blocks.POLISHED_ANDESITE.defaultBlockState());
      k.set(x, F + 2, z, shelf);
      int m = k.hash(x, 3, z) % 8;
      if (m < 6) {
         k.set(x, F + 3, z, m < 2 ? barrel(front) : m < 4 ? Blocks.DECORATED_POT.defaultBlockState() : m == 4 ? along(Blocks.POLISHED_BASALT, front.getAxis()) : slab(Blocks.POLISHED_ANDESITE_SLAB, false));
      }
      k.set(x, F + 4, z, shelf);
   }

   /** A clay jar 3 wide and 4 high. */
   private static void jar(WasteUnderKit k, int x, int z, boolean burst) {
      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            boolean corner = dx != 0 && dz != 0, middle = dx == 0 && dz == 0;
            if (corner) {
               if (!burst || dx < 0) {
                  k.set(x + dx, F + 2, z + dz, WasteUnderKit.slab(Blocks.MUD_BRICK_SLAB, true));
               }
               continue;
            }
            boolean gone = burst && (dx > 0 || dz < 0);
            k.set(x + dx, F + 1, z + dz, gone ? slab(Blocks.MUD_BRICK_SLAB, false) : Blocks.MUD_BRICKS.defaultBlockState());
            if (!gone && !(burst && middle)) {
               k.set(x + dx, F + 2, z + dz, Blocks.BROWN_TERRACOTTA);
               k.set(x + dx, F + 3, z + dz, middle ? Blocks.MUD_BRICKS.defaultBlockState()
                     : bracketUp(dx, dz));
            }
         }
      }
      if (!burst) {
         k.set(x, F + 4, z, Blocks.MUD_BRICK_WALL);
      } else {
         k.stand(x + 2, F + 1, z, Fill.state(Mat.of(Mat.CINDER_LAYERS, 3)));
         k.stand(x + 2, F + 1, z - 1, Fill.state(Mat.of(Mat.CINDER_LAYERS, 2)));
      }
   }

   private static BlockState bracketUp(int dx, int dz) {
      return step(Blocks.MUD_BRICK_STAIRS, dx < 0 ? Direction.EAST : dx > 0 ? Direction.WEST : dz < 0 ? Direction.SOUTH : Direction.NORTH);
   }

   private static void strongroom(WasteUnderKit k) {
      // a grille across the way in, one leaf torn off
      for (int y = F + 1; y <= F + 4; y++) {
         k.set(8, y, -4, Blocks.IRON_BARS);
         if (y >= F + 4) {
            k.set(9, y, -4, Blocks.IRON_BARS);
            k.set(10, y, -4, Blocks.IRON_BARS);
         }
      }
      k.set(10, F + 1, -6, Blocks.IRON_BARS); // the other leaf, bent back
      k.set(11, F + 1, -6, Blocks.IRON_BARS);
      // stacked bars of metal either side, on low plinths, and the chest at the end
      for (int z = -12; z <= -8; z += 2) {
         for (int x : new int[] {5, 12}) {
            k.set(x, F + 1, z, slab(Blocks.POLISHED_DEEPSLATE_SLAB, true));
            k.set(x, F + 2, z, z == -10 && x == 12 ? Blocks.RAW_IRON_BLOCK.defaultBlockState() : along(Blocks.POLISHED_BASALT, Direction.Axis.X));
            if (z != -12) {
               k.set(x, F + 3, z, slab(Blocks.POLISHED_ANDESITE_SLAB, false));
            }
         }
      }
      k.fill(7, F + 1, -13, 10, F + 1, -13, Blocks.CHISELED_DEEPSLATE);
      k.fill(7, F + 1, -12, 10, F + 1, -12, step(Blocks.POLISHED_DEEPSLATE_STAIRS, Direction.NORTH));
      k.chest(8, F + 2, -13, Direction.SOUTH, "vault");
      k.set(10, F + 2, -13, WasteUnderKit.LAMP);
      k.set(7, F + 2, -13, Blocks.DECORATED_POT);
      k.hang(8, F + 7, -9, 1, true);
      k.set(5, F + 3, -7, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.EAST));
      k.set(12, F + 3, -7, WasteUnderKit.facing(Blocks.SOUL_WALL_TORCH, Direction.WEST));
   }

   private static void above(WasteUnderKit k) {
      // the house: its floor over the cave, two walls meeting in the north-west corner, the rest gone into the hollow
      for (int x = -9; x <= 9; x++) {
         for (int z = -14; z <= 0; z++) {
            int g = k.top(x, z);
            double broken = k.patch(x * 2, 4, z * 2, 7);
            boolean edge = z >= -1 && Math.abs(x) < 5;
            if (x > 3 + 3 * broken - (z + 7) * 0.5 && z > -11) {
               continue; // the ash has it
            }
            k.set(x, g, z, edge ? Blocks.CRACKED_DEEPSLATE_TILES : (x + z) % 5 == 0 ? Blocks.POLISHED_DEEPSLATE : broken > 0.25 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES);
            if (k.open(x, g + 1, z)) {
               k.set(x, g + 1, z, broken < -0.2 && !edge ? Fill.state(Mat.of(Mat.ASH_LAYERS, 1 + (int) (-broken * 6))) : WastePiece.AIR);
            }
         }
      }
      for (int x = -9; x <= 9; x++) {
         int h = x <= -6 ? 9 : x <= -3 ? 8 : x <= -1 ? 6 : x <= 3 ? 5 - (x + 1) / 2 : x == 8 || x == 9 ? 3 : 1;
         wall(k, x, -15, h, x == -5 || x == -4 || x == 1);
         wall(k, x, -14, Math.min(h, x <= -3 ? h - 1 : 1), x == -5 || x == -4 || x == 1);
      }
      for (int z = -13; z <= 0; z++) {
         int h = z <= -11 ? 9 : z <= -8 ? 7 : z <= -5 ? 6 : z <= -2 ? 3 : 1;
         wall(k, -10, z, h, z == -8 || z == -7);
         wall(k, -9, z, Math.min(h, z <= -8 ? h - 1 : 1), z == -8 || z == -7);
      }
      // corbels where the upper floor was, and one beam left of it
      int g = k.top(-8, -13);
      for (int z = -11; z <= -5; z += 3) {
         k.set(-8, g + 5, z, bracket(Blocks.POLISHED_DEEPSLATE_STAIRS, Direction.WEST));
      }
      k.fill(-7, g + 5, -13, -3, g + 5, -13, slab(Blocks.POLISHED_DEEPSLATE_SLAB, true));
      k.fill(-8, g + 6, -11, -2, g + 6, -11, along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
      // the lip of the floor over the mouth, and blocks of the south wall fallen down the hollow
      for (int x = -4; x <= 4; x++) {
         if (k.dug(x, 0, 1)) {
            k.set(x, -1, 0, k.hash(x, 0, 0) % 3 == 0 ? Blocks.COBBLED_DEEPSLATE : Blocks.DEEPSLATE_BRICKS);
            k.set(x, -2, 0, bracket(Blocks.COBBLED_DEEPSLATE_STAIRS, Direction.NORTH));
         }
      }
      for (int[] s : new int[][] {{-3, 4, 2}, {-2, 4, 1}, {-3, 5, 1}, {4, 7, 1}, {3, 2, 1}, {-1, 9, 1}, {4, 3, 2}}) {
         int y = 2;
         while (y > -9 && k.open(s[0], y - 1, s[1])) {
            y--;
         }
         for (int i = 0; i < s[2]; i++) {
            k.set(s[0], y + i, s[1], i == s[2] - 1 && s[2] == 1 ? Blocks.COBBLED_DEEPSLATE : Blocks.DEEPSLATE_BRICKS);
         }
      }
   }

   /** One column of the house wall, two courses of footing under the ground; `window` leaves it open from 3 to 5. */
   private static void wall(WasteUnderKit k, int x, int z, int h, boolean window) {
      int g = k.top(x, z);
      for (int y = -2; y <= h; y++) {
         if (window && y >= 3 && y <= 5) {
            if (y == 3 && h > 3) {
               k.set(x, g + y, z, slab(Blocks.POLISHED_DEEPSLATE_SLAB, false));
            }
            continue;
         }
         k.set(x, g + y, z, y == 1 || y == 7 ? Blocks.POLISHED_DEEPSLATE : y == h && k.hash(x, y, z) % 3 == 0 ? Blocks.COBBLED_DEEPSLATE : k.patch(x, y, z, 4) > 0.35 ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.DEEPSLATE_BRICKS);
      }
   }
}
