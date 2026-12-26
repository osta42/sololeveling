package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/** The Lantern Night in blocks: a market street up a hill, its houses, the back yard on one side or the other, the loft, the court under the Great Mask. */
final class GateB2Street {
   /** Which way a front looks: a house on the east of the street looks west, and so on round. */
   static final int WEST = 0, EAST = 1, SOUTH = 2, NORTH = 3;
   private static final Direction[] IN = {Direction.EAST, Direction.WEST, Direction.NORTH, Direction.SOUTH};
   /** What a bay of a front is. */
   static final int LIT = 0, SHUT = 1, SHOP = 2;

   /**
    * One house: the way it looks, the line its front stands on, from where to where along that line, the height of its
    * floor and of the lowest ground at its foot, its storeys, how deep it is, a number that makes it itself. A row is a
    * house of which only the top is seen. {@code closed} is the one stall that is shut.
    */
   record House(int way, int front, int from, int to, int base, int foot, int storeys, int depth, int seed, boolean row, boolean closed) {
      int x(int u, int d) {
         return this.way == WEST ? this.front + d : this.way == EAST ? this.front - d : u;
      }

      int z(int u, int d) {
         return this.way == NORTH ? this.front + d : this.way == SOUTH ? this.front - d : u;
      }

      int bays() {
         return this.closed ? 1 : Math.max(1, Math.round((this.to - this.from) / 4.0F));
      }

      /** Where the post before bay k stands. */
      int post(int k) {
         return this.closed ? k == 0 ? this.from : this.to : this.from + Math.round((this.to - this.from) * k / (float)this.bays());
      }

      int bay(int storey, int k) {
         double p = Sculpt.hash(this.seed, storey * 7 + 1, k);
         return this.closed && storey == 0 ? SHOP : storey == 0 && !this.row && p < 0.42 ? SHOP : p < 0.72 ? LIT : SHUT;
      }
   }

   private GateB2Street() {
   }

   // ---------------------------------------------------------------- where the ground is

   /** Where hunters' feet are on the street, the terrace and the court. */
   static int level(int z) {
      return z >= 22 ? 0 : z >= 6 ? (23 - z) / 2 : z >= -12 ? 8 : z >= -24 ? 8 + (-11 - z) / 2 : 14;
   }

   /** Half the width of what can be walked on. */
   static int half(int z) {
      return z >= 6 ? 13 : z >= -12 ? 22 : z >= -28 ? 13 : 20;
   }

   private static int lane(int z) {
      return z >= 26 ? 0 : z >= 18 ? (27 - z) / 2 : 4;
   }

   private static double chance(int x, int y, int z) {
      return Sculpt.hash(x, y, z);
   }

   /** The side the yard is on: -1 west, 1 east. */
   static int side(int arrangement) {
      return arrangement == 0 ? -1 : 1;
   }

   // ---------------------------------------------------------------- the houses

   private static House at(int side, int front, int from, int to, int base, int foot, int storeys, int depth, int seed) {
      return new House(side > 0 ? WEST : EAST, side * front, from, to, base, foot, storeys, depth, seed, false, false);
   }

   private static House row(int side, int front, int from, int to, int base, int storeys, int depth, int seed) {
      return new House(side > 0 ? WEST : EAST, side * front, from, to, base, base, storeys, depth, seed, true, false);
   }

   /** Every house of one arrangement. Those that stand in both are equal in both. */
   static List<House> houses(int arrangement) {
      List<House> all = new ArrayList<>();
      int yard = side(arrangement);
      for (int s = -1; s <= 1; s += 2) {
         int k = s < 0 ? 100 : 200;
         // the Foot Market
         all.add(at(s, 14, 52, 63, 0, 0, s < 0 ? 3 : 2, 11, k + 1));
         all.add(at(s, 14, 41, 51, 0, 0, s < 0 ? 2 : 4, 11, k + 2));
         if (s != yard) {
            all.add(new House(s > 0 ? WEST : EAST, s * 14, 34, 40, 0, 0, arrangement == 0 ? 1 : 3, 11, k + 3, false, arrangement == 0));
         }
         all.add(at(s, 14, 23, 33, 0, 0, s < 0 ? 4 : 3, 11, k + 4));
         // up the Long Steps
         all.add(at(s, 14, 14, 22, 4, 0, s < 0 ? 2 : 3, 11, k + 5));
         all.add(at(s, 14, 6, 13, 8, 4, s < 0 ? 3 : 2, 9, k + 6));
         // the tea houses, with a passage between them on both sides
         int deep = 5;
         all.add(at(s, 23, 0, 5, 8, 4, s < 0 ? arrangement == 1 ? 1 : 2 : 1, deep, k + 7));
         all.add(at(s, 23, -12, -8, 8, 4, s < 0 ? 1 : 2, deep, k + 8));
         // up the Red Steps
         all.add(at(s, 14, -20, -13, 12, 8, s < 0 ? 1 : 2, 11, k + 9));
         all.add(at(s, 14, -28, -21, 14, 12, s < 0 ? 3 : 1, 11, k + 10));
         // the court
         all.add(at(s, 21, -45, -29, 14, 14, s < 0 ? 2 : 3, 11, k + 11));
         all.add(at(s, 21, -61, -46, 14, 14, s < 0 ? 3 : 2, 11, k + 12));
         // what shows over them
         all.add(row(s, 34, 44, 62, 12, 2, 9, k + 21));
         all.add(row(s, 47, 48, 63, 19, 2, 9, k + 22));
         all.add(row(s, 36, -40, -26, 26, 1, 8, k + 23));
         all.add(row(s, 38, -60, -42, 30, 2, 9, k + 24));
         all.add(row(s, 49, -46, -30, 24, 2, 9, k + 25));
         if (s == yard) {
            // the back lane, and the yard's far side
            if (arrangement == 1) {
               all.add(new House(WEST, 39, 29, 35, 0, 0, 1, 9, k + 31, false, true));
               all.add(at(s, 39, 36, 42, 0, 0, 2, 9, k + 32));
            } else {
               all.add(at(s, 39, 29, 42, 0, 0, 2, 9, k + 32));
            }
            all.add(at(s, 39, 20, 28, 2, 0, 2, 9, k + 33));
            all.add(at(s, 39, 12, 19, 4, 4, 1, 9, k + 34));
            all.add(at(s, 59, -18, -8, 4, 4, 2, 5, k + 35));
            all.add(at(s, 59, -7, 2, 4, 4, 1, 5, k + 36));
            all.add(at(s, 59, 3, 11, 4, 4, 2, 5, k + 37));
            all.add(new House(SOUTH, -19, s < 0 ? -57 : 31, s < 0 ? -44 : 44, 4, 4, 2, 6, k + 38, false, false));
            all.add(new House(SOUTH, -19, s < 0 ? -43 : 45, s < 0 ? -31 : 57, 4, 4, 1, 6, k + 39, false, false));
         } else {
            all.add(row(s, 28, 12, 26, 14, 2, 9, k + 41));
            all.add(row(s, 29, 27, 42, 18, 1, 9, k + 42));
            all.add(row(s, 42, 14, 34, 20, 2, 9, k + 43));
            if (arrangement == 0) {
               all.add(row(s, 30, -12, 6, 16, 2, 9, k + 44));
               all.add(row(s, 44, -14, 8, 20, 2, 9, k + 45));
            }
         }
      }
      return all;
   }

   /** The stalls: their middle, and the side of the street the seller stands on. */
   static double[][] stalls() {
      return new double[][] {{-12, 0, 58}, {-12, 0, 43}, {-12, 0, 27}, {12, 0, 59}, {12, 0, 43}, {12, 0, 27}, {-20, 8, -9}, {20, 8, 3}};
   }

   /** The low tables of the terrace. */
   static final int[][] TABLES = {{-15, -3}, {-12, 3}, {14, -9}, {12, 2}, {-5, -9}};

   static final int[][] RACKS = {{41, -14}, {41, -5}, {41, 4}, {48, -14}, {48, -5}, {48, 4}, {55, -14}, {55, -5}, {55, 4}};
   static final int[][] VATS = {{41, -14}, {49, -14}, {55, -8}, {55, 0}, {51, 6}, {44, 6}};

   /** Where a creature stands at first: its group, what it is (R reveller, S seller, T tumbler, D doorkeeper), its place, the way it looks. */
   record Spot(int group, char kind, double x, double y, double z, float yaw) {
   }

   /** The first four groups, and the fifth on the side way. */
   static List<Spot> spots(int arrangement) {
      List<Spot> all = new ArrayList<>(List.of(new Spot(1, 'R', -10, 0, 44, 90), new Spot(1, 'R', -10, 0, 41.5, 90), new Spot(1, 'R', 10, 0, 43, -90), new Spot(1, 'S', 2, 0, 33, 0)));
      if (arrangement == 0) {
         all.addAll(List.of(new Spot(2, 'T', -5, 0, 26, 0), new Spot(2, 'T', 5, 0, 25, 0), new Spot(2, 'R', -10, 0, 28, 90), new Spot(2, 'R', 10, 0, 26.5, -90)));
         all.addAll(List.of(new Spot(3, 'S', -16, 8, -8, 0), new Spot(3, 'S', 17, 8, -1, 40), new Spot(3, 'R', -12, 8, 5, 180), new Spot(3, 'R', 12, 8, 4, 180)));
         all.addAll(List.of(new Spot(5, 'T', -38, 4, -9, -90), new Spot(5, 'T', -38, 4, 0, -90), new Spot(5, 'S', -52, 4, 0, -90), new Spot(5, 'R', -50, 4, -9, 90)));
      } else {
         all.addAll(List.of(new Spot(2, 'T', 33, 0, 30, 45), new Spot(2, 'T', 36, 1, 24, 0), new Spot(2, 'R', 32, 3, 20, 180), new Spot(2, 'R', 35, 4, 15, 180)));
         all.addAll(List.of(new Spot(3, 'S', 52, 4, -11, 45), new Spot(3, 'S', 48, 4, 1, 45), new Spot(3, 'R', 39, 4, -10, 180), new Spot(3, 'R', 41, 4, 2, 180)));
         all.addAll(List.of(new Spot(5, 'T', -41, 15, -5, -90), new Spot(5, 'T', -41, 15, 1, -90), new Spot(5, 'S', -49, 15, 1, -90), new Spot(5, 'R', -53, 15, -3, 90)));
      }
      all.addAll(List.of(new Spot(4, 'D', 0, 14, -26, 0), new Spot(4, 'S', -9, 14, -26, 0), new Spot(4, 'T', 8, 8, -9, 0)));
      return all;
   }

   /** What a hold is about: the Morning Lamp. */
   static int[] lamp(int arrangement) {
      return arrangement == 0 ? new int[] {0, 8, -3} : new int[] {0, 0, 36};
   }

   /** Ways a wave of a hold comes: 0 and 1 the first two, 2 the third. */
   static double[][] ways(int arrangement) {
      return arrangement == 0 ? new double[][] {{0, 0, 24}, {-21, 8, -4}, {21, 8, -4}, {0, 14, -26}} : new double[][] {{-11, 0, 49}, {11, 0, 50}, {24, 0, 37}, {24, 0, 37}};
   }

   // ---------------------------------------------------------------- laying it

   static void build(FloorCanvas c, int arrangement) {
      GateB2Street.street(c);
      GateB2Street.south(c);
      for (House h : houses(arrangement)) {
         house(c, h);
      }
      for (double[] s : stalls()) {
         stall(c, s);
      }
      terrace(c, arrangement);
      court(c);
      yard(c, arrangement);
      if (arrangement == 1) {
         loft(c);
         carp(c);
      } else {
         passage(c, -side(arrangement));
      }
      lights(c, arrangement);
   }

   private static BlockState stair(Block block, Direction up) {
      return block.defaultBlockState().setValue(StairBlock.FACING, up);
   }

   private static BlockState slab(Block block, SlabType type) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, type);
   }

   private static BlockState log(Direction.Axis axis) {
      return Blocks.STRIPPED_MANGROVE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   private static void light(FloorCanvas c, int x, int y, int z, int level) {
      if (c.empty(x, y, z)) {
         c.set(x, y, z, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level));
      }
   }

   private static Block paving(int x, int z) {
      double p = chance(x, 3, z);
      if (Math.abs(x) < 2 || x == 2 || x == -2 && p < 0.7) {
         return p < 0.5 ? Blocks.POLISHED_DIORITE : Blocks.POLISHED_ANDESITE;
      }
      return p < 0.17 ? Blocks.DEEPSLATE_TILES : p < 0.62 ? Blocks.POLISHED_DEEPSLATE : Blocks.POLISHED_TUFF;
   }

   /** Rain that has not run off: flush with the stones, never on a step. */
   private static boolean puddle(int x, int z) {
      return Sculpt.blob(x * 2, z * 2, 77) > 0.765 && Math.abs(x) != 13;
   }

   private static void street(FloorCanvas c) {
      for (int z = 64; z >= -28; z--) {
         int top = level(z) - 1, half = half(z);
         boolean steps = z >= 6 && z < 22 || z >= -24 && z < -12, rise = steps && (z & 1) != 0;
         for (int x = -half; x <= half; x++) {
            if (rise) {
               c.set(x, top, z, Math.abs(x) == half ? Blocks.DEEPSLATE_BRICKS.defaultBlockState() : stair(Math.abs(x) <= 2 ? Blocks.POLISHED_ANDESITE_STAIRS : Blocks.POLISHED_DEEPSLATE_STAIRS, Direction.NORTH));
            } else if (!steps && puddle(x, z)) {
               c.set(x, top, z, FloorBlocks.BLACK_ICE.get());
            } else {
               c.set(x, top, z, Math.abs(x) == half ? Blocks.DEEPSLATE_BRICKS : paving(x, z));
            }
            c.fill(x, top - 2, z, x, top - 1, z, Blocks.DEEPSLATE_BRICKS);
         }
      }
      // a rail of red lacquer down both sides of the steps, a post every fourth
      for (int z = 20; z >= -24; z--) {
         if (z < 7 && z > -13) {
            continue;
         }
         for (int s = -1; s <= 1; s += 2) {
            boolean post = Math.floorMod(z, 4) == 0;
            c.set(s * 13, level(z), z, post ? log(Direction.Axis.Y) : Blocks.MANGROVE_FENCE.defaultBlockState());
            if (post) {
               c.set(s * 13, level(z) + 1, z, slab(Blocks.MANGROVE_SLAB, SlabType.BOTTOM));
            }
         }
      }
   }

   /** Behind the way in: the market's own gate, shut for the night. */
   private static void south(FloorCanvas c) {
      for (int x = -13; x <= 13; x++) {
         boolean post = Math.abs(x) == 13 || Math.abs(x) == 7 || Math.abs(x) == 6;
         for (int y = 0; y <= 9; y++) {
            c.set(x, y, 64, post ? log(Direction.Axis.Y) : y == 0 ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState() : Math.abs(x) < 6 && y < 8 ? Blocks.MANGROVE_PLANKS.defaultBlockState()
               : y == 8 ? log(Direction.Axis.X) : Blocks.DARK_OAK_PLANKS.defaultBlockState());
         }
      }
      for (int s = -1; s <= 1; s += 2) {
         c.fill(s * 7, 0, 63, s * 7, 10, 63, log(Direction.Axis.Y));
         c.set(s * 7, 0, 63, Blocks.POLISHED_BLACKSTONE);
      }
      c.fill(-9, 9, 63, 9, 9, 63, log(Direction.Axis.X));
      for (int x = -14; x <= 14; x++) {
         c.set(x, 10, 62, stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.SOUTH));
         c.set(x, 11, 63, stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.SOUTH));
         c.set(x, 10, 64, Blocks.DARK_OAK_PLANKS);
         c.set(x, 11, 64, Blocks.DARK_OAK_PLANKS);
         c.set(x, 12, 64, Blocks.WAXED_CUT_COPPER);
         c.set(x, 10, 63, Blocks.DEEPSLATE_TILES);
      }
   }

   private static void house(FloorCanvas c, House h) {
      Direction in = IN[h.way], out = in.getOpposite();
      Direction.Axis along = h.way <= EAST ? Direction.Axis.Z : Direction.Axis.X;
      Block wall = h.seed % 3 == 0 ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.DARK_OAK_PLANKS;
      int from = h.from, to = h.to, bays = h.bays();
      // the plinth it stands on where the street falls away
      for (int y = h.foot - 1; y < h.base; y++) {
         for (int u = from; u <= to; u++) {
            c.set(h.x(u, 0), y, h.z(u, 0), y == h.base - 1 ? Blocks.POLISHED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICKS);
         }
         for (int d = 1; d <= h.depth && !h.row; d++) {
            c.set(h.x(from, d), y, h.z(from, d), Blocks.POLISHED_BLACKSTONE_BRICKS);
            c.set(h.x(to, d), y, h.z(to, d), Blocks.POLISHED_BLACKSTONE_BRICKS);
         }
      }
      for (int f = 0; f < h.storeys; f++) {
         int w = f, y0 = h.base + 7 * f;
         for (int k = 0; k < bays; k++) {
            int p = h.post(k), q = h.post(k + 1), kind = h.bay(f, k);
            for (int u = p + 1; u < q; u++) {
               int x = h.x(u, w), z = h.z(u, w);
               if (kind == SHOP) {
                  // three deep, with a back wall for the wares
                  for (int d = 0; d <= 3; d++) {
                     c.set(h.x(u, d), y0 - 1, h.z(u, d), Blocks.SPRUCE_PLANKS);
                     c.set(h.x(u, d), y0 + 5, h.z(u, d), Blocks.MANGROVE_PLANKS);
                  }
                  c.fill(h.x(u, 3), y0, h.z(u, 3), h.x(u, 3), y0 + 4, h.z(u, 3), Blocks.DARK_OAK_PLANKS);
                  if (!h.closed) {
                     c.set(h.x(u, 2), y0, h.z(u, 2), chance(u, h.seed, 4) < 0.4 ? Blocks.BARREL.defaultBlockState() : slab(Blocks.MANGROVE_SLAB, SlabType.TOP));
                  }
               } else if (kind == LIT) {
                  c.set(x, y0, z, f == 0 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.MANGROVE_PLANKS);
                  for (int y = y0 + 1; y < y0 + 5; y++) {
                     c.set(x, y, z, Blocks.YELLOW_STAINED_GLASS_PANE);
                  }
               } else {
                  c.set(h.x(u, w + 1), y0, h.z(u, w + 1), Blocks.DARK_OAK_PLANKS);
                  c.fill(h.x(u, w + 1), y0, h.z(u, w + 1), h.x(u, w + 1), y0 + 4, h.z(u, w + 1), Blocks.DARK_OAK_PLANKS);
                  for (int y = y0; y < y0 + 5; y++) {
                     c.set(x, y, z, Blocks.MANGROVE_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.FACING, in).setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.HALF, (y - y0) % 2 == 0 ? Half.BOTTOM : Half.TOP));
                  }
               }
            }
            if (kind == SHOP) {
               for (int d = 1; d <= 3; d++) {
                  for (int u : new int[] {p, q}) {
                     c.fill(h.x(u, d), y0, h.z(u, d), h.x(u, d), y0 + 5, h.z(u, d), Blocks.DARK_OAK_PLANKS);
                  }
               }
               light(c, h.x((p + q) / 2, 1), y0 + 4, h.z((p + q) / 2, 1), h.closed ? 4 : 13);
            }
         }
         for (int k = 0; k <= bays; k++) {
            int u = h.post(k);
            c.fill(h.x(u, w), y0, h.z(u, w), h.x(u, w), y0 + 5, h.z(u, w), log(Direction.Axis.Y));
         }
         for (int u = from; u <= to; u++) {
            c.set(h.x(u, w), y0 + 5, h.z(u, w), log(along));
            c.set(h.x(u, w), y0 + 6, h.z(u, w), wall);
         }
         // the two ends
         for (int d = w + 1; d <= h.depth; d++) {
            boolean post = d == h.depth || (d - w) % 4 == 0;
            for (int u : new int[] {from, to}) {
               for (int y = y0; y <= y0 + 6; y++) {
                  c.set(h.x(u, d), y, h.z(u, d), post ? log(Direction.Axis.Y) : y == y0 + 5 ? log(h.way <= EAST ? Direction.Axis.X : Direction.Axis.Z) : y == y0 && f == 0 ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState()
                     : wall.defaultBlockState());
               }
            }
         }
         if (f + 1 < h.storeys) {
            // an eave, then a gallery with a rail before the next front
            for (int u = from - 1; u <= to + 1; u++) {
               put(c, h.x(u, w - 2), y0 + 5, h.z(u, w - 2), stair(Blocks.DEEPSLATE_TILE_STAIRS, in));
               put(c, h.x(u, w - 1), y0 + 6, h.z(u, w - 1), stair(Blocks.DEEPSLATE_TILE_STAIRS, in));
            }
            for (int u = from; u <= to; u++) {
               put(c, h.x(u, w), y0 + 7, h.z(u, w), Blocks.MANGROVE_FENCE.defaultBlockState());
            }
         } else {
            roof(c, h, w - 2, y0 + 5, wall);
         }
      }
      // the back, where it can be seen
      if (h.depth < 8 || h.way == SOUTH) {
         for (int u = from; u <= to; u++) {
            c.fill(h.x(u, h.depth), h.foot, h.z(u, h.depth), h.x(u, h.depth), h.base + 7 * h.storeys - 1, h.z(u, h.depth), (u - from) % 4 == 0 || u == to ? log(Direction.Axis.Y) : wall.defaultBlockState());
         }
      }
   }

   private static void put(FloorCanvas c, int x, int y, int z, BlockState state) {
      if (c.empty(x, y, z)) {
         c.set(x, y, z, state);
      }
   }

   /** Tiles from both sides up to a ridge of copper; steeper at the top. */
   private static void roof(FloorCanvas c, House h, int d0, int y, Block wall) {
      Direction in = IN[h.way], out = in.getOpposite();
      int d1 = h.depth + 1, run = d1 - d0;
      for (int u = h.from - 1; u <= h.to + 1; u++) {
         boolean end = u < h.from || u > h.to;
         for (int i = 0; i * 2 <= run; i++) {
            int a = d0 + i, b = d1 - i, top = y + i;
            if (a == b) {
               put(c, h.x(u, a), top, h.z(u, a), Blocks.WAXED_CUT_COPPER.defaultBlockState());
               continue;
            }
            put(c, h.x(u, a), top, h.z(u, a), stair(Blocks.DEEPSLATE_TILE_STAIRS, in));
            put(c, h.x(u, b), top, h.z(u, b), stair(Blocks.DEEPSLATE_TILE_STAIRS, out));
            if (b - a == 1) {
               put(c, h.x(u, a), top + 1, h.z(u, a), slab(Blocks.WAXED_CUT_COPPER_SLAB, SlabType.BOTTOM));
               put(c, h.x(u, b), top + 1, h.z(u, b), slab(Blocks.WAXED_CUT_COPPER_SLAB, SlabType.BOTTOM));
            }
         }
         if (u == h.from || u == h.to) {
            // the gable under the tiles
            for (int d = d0 + 2; d < d1; d++) {
               int top = y + Math.min(d - d0, d1 - d);
               for (int yy = y + 1; yy < top; yy++) {
                  put(c, h.x(u, d), yy, h.z(u, d), wall.defaultBlockState());
               }
            }
         } else if (!end) {
            // one course under the eaves, so that no daylight shows from below
            put(c, h.x(u, d0 + 1), y, h.z(u, d0 + 1), slab(Blocks.DARK_OAK_SLAB, SlabType.TOP));
         }
      }
   }

   private static void stall(FloorCanvas c, double[] s) {
      int x = (int)s[0], y = (int)s[1], z = (int)s[2], out = x < 0 ? 1 : -1;
      for (int k = -2; k <= 2; k++) {
         c.set(x, y, z + k, Math.abs(k) == 2 ? Blocks.BARREL.defaultBlockState() : Blocks.STRIPPED_MANGROVE_WOOD.defaultBlockState());
         put(c, x, y + 1, z + k, slab(Blocks.DARK_OAK_SLAB, SlabType.BOTTOM));
      }
      for (int k = -3; k <= 3; k += 6) {
         c.fill(x, y, z + k, x, y + 3, z + k, Blocks.MANGROVE_FENCE);
      }
      light(c, x + out, y + 3, z, 13);
   }

   private static void terrace(FloorCanvas c, int arrangement) {
      // the edge of the terrace where the street is narrower than it
      for (int s = -1; s <= 1; s += 2) {
         for (int x = 14; x <= 22; x++) {
            for (int z : new int[] {5, -12}) {
               c.set(s * x, 7, z, Blocks.POLISHED_DEEPSLATE);
            }
         }
      }
      for (int[] t : TABLES) {
         for (int dx = -1; dx <= 1; dx++) {
            c.set(t[0] + dx, 8, t[1], slab(Blocks.MANGROVE_SLAB, SlabType.TOP));
            c.set(t[0] + dx, 8, t[1] + 1, slab(Blocks.MANGROVE_SLAB, SlabType.TOP));
            c.set(t[0] + dx, 8, t[1] - 1, dx == 0 ? Blocks.ORANGE_CARPET : Blocks.RED_CARPET);
            c.set(t[0] + dx, 8, t[1] + 2, dx == 0 ? Blocks.RED_CARPET : Blocks.ORANGE_CARPET);
         }
         // a paper screen to put one's back against
         int back = t[0] < 0 ? -2 : 2;
         for (int dz = -1; dz <= 2; dz++) {
            for (int y = 8; y <= 9; y++) {
               c.set(t[0] + back, y, t[1] + dz, Blocks.BIRCH_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.FACING, back > 0 ? Direction.EAST : Direction.WEST).setValue(TrapDoorBlock.OPEN, true));
            }
         }
      }
      // four lacquer posts that carry the terrace's strings
      for (int s = -1; s <= 1; s += 2) {
         for (int z : new int[] {4, -11}) {
            c.set(s * 21, 8, z, Blocks.POLISHED_BLACKSTONE);
            c.fill(s * 21, 9, z, s * 21, 13, z, log(Direction.Axis.Y));
            c.set(s * 21, 14, z, slab(Blocks.MANGROVE_SLAB, SlabType.BOTTOM));
         }
      }
   }

   private static void court(FloorCanvas c) {
      for (int x = -20; x <= 20; x++) {
         for (int z = -62; z <= -29; z++) {
            double r = Math.hypot(x, z + 45);
            int ring = (int)(r / 3.0);
            double joint = r - ring * 3.0;
            Block b = r < 2.2 ? Blocks.CHISELED_POLISHED_BLACKSTONE : joint < 0.9 ? ring % 4 == 0 && ring > 0 ? Blocks.WAXED_CUT_COPPER : Blocks.POLISHED_BLACKSTONE : ring % 2 == 0 ? Blocks.POLISHED_ANDESITE
               : chance(x, 5, z) < 0.3 ? Blocks.POLISHED_TUFF : Blocks.POLISHED_DEEPSLATE;
            c.set(x, 13, z, Math.abs(x) < 20 && r > 9 && puddle(x + 40, z) ? FloorBlocks.BLACK_ICE.get() : b);
            c.set(x, 12, z, Blocks.DEEPSLATE_BRICKS);
         }
      }
      // four posts to rest against
      for (int s = -1; s <= 1; s += 2) {
         for (int z : new int[] {-33, -57}) {
            c.fill(s * 16, 14, z, s * 16, 14, z, Blocks.CHISELED_POLISHED_BLACKSTONE);
            c.fill(s * 16, 15, z, s * 16, 22, z, log(Direction.Axis.Y));
            c.set(s * 16, 23, z, Blocks.WAXED_CUT_COPPER);
            c.set(s * 16, 24, z, slab(Blocks.WAXED_CUT_COPPER_SLAB, SlabType.BOTTOM));
         }
      }
      // the gate of the Great Mask: two posts, a beam, a wide roof
      for (int s = -1; s <= 1; s += 2) {
         c.fill(s * 15, 14, -65, s * 19, 52, -61, log(Direction.Axis.Y));
         c.clear(s * 16, 16, -64, s * 18, 50, -62);
         c.fill(s * 14, 14, -65, s * 20, 16, -60, Blocks.POLISHED_BLACKSTONE_BRICKS);
         c.fill(s * 14, 17, -65, s * 20, 17, -60, slab(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB, SlabType.BOTTOM));
         c.fill(s * 15, 17, -65, s * 19, 17, -61, log(Direction.Axis.Y));
         for (int y : new int[] {24, 40, 46}) {
            c.fill(s * 15, y, -65, s * 19, y, -61, Blocks.WAXED_CUT_COPPER);
         }
         // to the houses of the court
         c.fill(s * 20, 14, -65, s * 21, 26, -62, Blocks.POLISHED_BLACKSTONE_BRICKS);
      }
      c.fill(-24, 48, -65, 24, 51, -62, log(Direction.Axis.X));
      c.fill(-22, 49, -61, 22, 49, -61, Blocks.WAXED_CUT_COPPER);
      c.fill(-20, 44, -64, 20, 45, -63, log(Direction.Axis.X));
      for (int i = 0; i < 6; i++) {
         int wide = 29 - i * 2 - (i > 3 ? 2 : 0), y = 52 + i + (i > 3 ? 1 : 0);
         for (int x = -wide; x <= wide; x++) {
            c.set(x, y, -59 - i, stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.NORTH));
            if (i < 5) {
               put(c, x, y, -60 - i, Blocks.DEEPSLATE_TILES.defaultBlockState());
            }
            c.fill(x, y, -65, x, y, -65, Blocks.DEEPSLATE_TILES);
         }
      }
      c.fill(-17, 58, -65, 17, 58, -64, Blocks.WAXED_CUT_COPPER);
      c.fill(-15, 59, -65, 15, 59, -65, Blocks.WAXED_CUT_COPPER_SLAB);
      // nobody walks out behind the mask: what is there is for looking at
      c.fill(-14, 14, -64, 14, 43, -64, Sculpt.WALL);
   }

   /** A passage between the tea houses that leads nowhere: a wall with a painted screen. */
   private static void passage(FloorCanvas c, int s) {
      for (int z = -7; z <= -1; z++) {
         for (int y = 7; y <= 14; y++) {
            c.set(s * 24, y, z, y == 7 ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState() : z == -7 || z == -1 || z == -4 ? log(Direction.Axis.Y) : y > 8 && y < 13 ? Blocks.YELLOW_STAINED_GLASS_PANE.defaultBlockState()
               : Blocks.MANGROVE_PLANKS.defaultBlockState());
         }
         c.set(s * 25, 9, z, Blocks.DARK_OAK_PLANKS);
         c.fill(s * 25, 8, z, s * 25, 14, z, Blocks.DARK_OAK_PLANKS);
         c.set(s * 23, 7, z, Blocks.POLISHED_DEEPSLATE);
         c.set(s * 23, 15, z, stair(Blocks.DEEPSLATE_TILE_STAIRS, s > 0 ? Direction.EAST : Direction.WEST));
         c.set(s * 24, 16, z, stair(Blocks.DEEPSLATE_TILE_STAIRS, s > 0 ? Direction.EAST : Direction.WEST));
         c.set(s * 24, 15, z, Blocks.DARK_OAK_PLANKS);
      }
   }

   private static void tall(FloorCanvas c, int x0, int z0, int x1, int z1, int y0, int y1, boolean lit) {
      boolean alongX = z0 == z1;
      for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) {
         for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) {
            int u = alongX ? x : z;
            boolean post = Math.floorMod(u, 4) == 0, pane = lit && Math.floorMod(Math.floorDiv(u, 4), 3) == 1;
            for (int y = y0; y <= y1; y++) {
               put(c, x, y, z, post ? log(Direction.Axis.Y) : y < y0 + 2 ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState() : y == y1 ? log(alongX ? Direction.Axis.X : Direction.Axis.Z)
                  : pane && y > y0 + 2 && y < y0 + 6 ? Blocks.SHROOMLIGHT.defaultBlockState() : Blocks.DARK_OAK_PLANKS.defaultBlockState());
            }
            put(c, x, y1 + 1, z, slab(Blocks.DEEPSLATE_TILE_SLAB, SlabType.BOTTOM));
         }
      }
   }

   private static void yard(FloorCanvas c, int arrangement) {
      int s = side(arrangement);
      // the alley
      for (int x = 14; x <= 38; x++) {
         for (int z = 34; z <= 40; z++) {
            ground(c, s * x, -1, z, false);
         }
      }
      tall(c, s * 26, 33, s * 29, 33, 0, 7, false);
      tall(c, s * 26, 41, s * 38, 41, 0, 8, true);
      c.fill(s * 14, 5, 34, s * 14, 5, 40, log(Direction.Axis.Z));
      for (int z = 34; z <= 40; z++) {
         c.set(s * 14, 6, z, stair(Blocks.DEEPSLATE_TILE_STAIRS, s > 0 ? Direction.EAST : Direction.WEST));
         c.set(s * 15, 6, z, stair(Blocks.DEEPSLATE_TILE_STAIRS, s > 0 ? Direction.WEST : Direction.EAST));
      }
      // the back lane, up to the yard
      for (int z = 33; z >= 10; z--) {
         int top = lane(z) - 1;
         for (int x = 30; x <= 38; x++) {
            if (z >= 18 && z < 26 && (z & 1) != 0) {
               c.set(s * x, top, z, stair(Blocks.POLISHED_DEEPSLATE_STAIRS, Direction.NORTH));
               c.fill(s * x, top - 2, z, s * x, top - 1, z, Blocks.DEEPSLATE_BRICKS);
            } else {
               ground(c, s * x, top, z, false);
            }
         }
      }
      tall(c, s * 29, 11, s * 29, 32, 0, 10, true);
      // the yard itself
      for (int x = 29; x <= 58; x++) {
         for (int z = -18; z <= 10; z++) {
            ground(c, s * x, 3, z, true);
         }
      }
      tall(c, s * 29, 0, s * 29, 10, 4, 12, true);
      tall(c, s * 29, -8, s * 29, -18, 4, 12, true);
      tall(c, s * 39, 11, s * 58, 11, 4, 10, true);
      // steps to the terrace
      for (int z = -7; z <= -1; z++) {
         for (int x = 23; x <= 28; x++) {
            int feet = 8 - (x - 21) / 2;
            boolean rise = (x & 1) == 0;
            if (rise) {
               c.set(s * x, feet - 1, z, stair(Blocks.POLISHED_DEEPSLATE_STAIRS, s > 0 ? Direction.WEST : Direction.EAST));
            } else {
               c.set(s * x, feet - 1, z, Blocks.POLISHED_DEEPSLATE);
            }
            c.fill(s * x, 2, z, s * x, feet - 2, z, Blocks.DEEPSLATE_BRICKS);
         }
      }
      for (int x = 23; x <= 29; x++) {
         c.fill(s * x, 14, -7, s * x, 14, -1, Blocks.DARK_OAK_PLANKS);
         c.set(s * x, 13, -7, log(Direction.Axis.X));
         c.set(s * x, 13, -1, log(Direction.Axis.X));
      }
      for (int z = -8; z <= 0; z++) {
         for (int x : new int[] {22, 30}) {
            put(c, s * x, 14, z, stair(Blocks.DEEPSLATE_TILE_STAIRS, s * (x == 22 ? 1 : -1) > 0 ? Direction.EAST : Direction.WEST));
         }
      }
      if (arrangement == 0) {
         for (int[] r : RACKS) {
            for (int k = -2; k <= 2; k += 4) {
               c.fill(s * r[0], 4, r[1] + k, s * r[0], 6, r[1] + k, Blocks.MANGROVE_FENCE);
            }
            c.fill(s * r[0], 4, r[1] - 1, s * r[0], 5, r[1] + 1, Sculpt.WALL);
         }
         c.fill(-53, 4, -10, -53, 4, -8, slab(Blocks.MANGROVE_SLAB, SlabType.TOP));
      } else {
         for (int i = 0; i < VATS.length; i++) {
            int[] v = VATS[i];
            Block dye = i % 3 == 1 ? Blocks.YELLOW_CONCRETE : i % 3 == 2 ? Blocks.ORANGE_CONCRETE : Blocks.RED_CONCRETE;
            for (int dx = -2; dx <= 2; dx++) {
               for (int dz = -2; dz <= 2; dz++) {
                  double r = Math.hypot(dx, dz);
                  if (r > 2.5) {
                     continue;
                  }
                  c.set(v[0] + dx, 4, v[1] + dz, r > 1.5 ? Blocks.STRIPPED_DARK_OAK_WOOD : dye);
                  if (r > 1.5) {
                     c.set(v[0] + dx, 5, v[1] + dz, slab(Blocks.DARK_OAK_SLAB, SlabType.BOTTOM));
                  }
               }
            }
         }
         for (int x : new int[] {39, 46, 53}) {
            for (int z : new int[] {-17, 9}) {
               c.fill(x, 4, z, x, 11, z, log(Direction.Axis.Y));
            }
         }
      }
      // the yard's four lamp posts
      for (int[] p : new int[][] {{38, -17}, {57, -17}, {57, 9}, {38, 9}}) {
         put(c, s * p[0], 4, p[1], log(Direction.Axis.Y));
         put(c, s * p[0], 5, p[1], Blocks.MANGROVE_FENCE.defaultBlockState());
         put(c, s * p[0], 6, p[1], Blocks.MANGROVE_FENCE.defaultBlockState());
         light(c, s * p[0], 7, p[1], 14);
      }
   }

   private static void ground(FloorCanvas c, int x, int y, int z, boolean yard) {
      double p = chance(x, 9, z);
      Block b;
      if (yard) {
         int ax = Math.abs(x);
         boolean path = ax >= 32 && ax <= 35 || z >= -6 && z <= -2 && ax < 53;
         b = path ? p < 0.8 ? Blocks.TUFF_BRICKS : Blocks.POLISHED_TUFF : p < 0.72 ? Blocks.PACKED_MUD : p < 0.9 ? Blocks.MUD_BRICKS : Blocks.TUFF;
      } else {
         b = p < 0.3 ? Blocks.DEEPSLATE_TILES : p < 0.65 ? Blocks.COBBLED_DEEPSLATE : p < 0.72 ? Blocks.POLISHED_DEEPSLATE : Blocks.TUFF_BRICKS;
         if (puddle(x + 11, z)) {
            b = FloorBlocks.BLACK_ICE.get();
         }
      }
      c.set(x, y, z, b);
      c.set(x, y - 1, z, Blocks.DEEPSLATE_BRICKS);
   }

   /** The Tea Loft, on the west in the second arrangement, with its stair, its balcony and the awning under it. */
   private static void loft(FloorCanvas c) {
      // the stair well
      for (int z = -7; z <= -1; z++) {
         for (int x = -23; x >= -38; x--) {
            boolean edge = z == -7 || z == -1;
            int feet = x > -24 ? 8 : Math.min(15, 8 + (-23 - x) / 2);
            boolean rise = x <= -25 && x >= -37 && (x & 1) != 0;
            if (edge) {
               for (int y = feet - 1; y <= 19; y++) {
                  c.set(x, y, z, Math.floorMod(x, 4) == 0 ? log(Direction.Axis.Y) : y == feet - 1 ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState() : Blocks.DARK_OAK_PLANKS.defaultBlockState());
               }
            } else {
               c.set(x, feet - 1, z, rise ? stair(Blocks.MANGROVE_STAIRS, Direction.WEST) : Blocks.MANGROVE_PLANKS.defaultBlockState());
               c.set(x, feet - 2, z, Blocks.DARK_OAK_PLANKS);
               if (x == -23) {
                  c.fill(x, 13, z, x, 19, z, Blocks.DARK_OAK_PLANKS);
               }
            }
            c.set(x, 20, z, Blocks.DARK_OAK_PLANKS);
            if (z == -4 && x % 5 == 0) {
               light(c, x, feet + 3, z, 12);
            }
         }
      }
      // the room
      for (int x = -58; x <= -38; x++) {
         for (int z = -14; z <= 8; z++) {
            c.set(x, 14, z, Blocks.BAMBOO_MOSAIC);
            c.set(x, 13, z, Blocks.DARK_OAK_PLANKS);
            boolean westWall = x == -58, eastWall = x == -38, open = z == -14 || z == 8;
            if (westWall || eastWall) {
               boolean door = eastWall && (z > -7 && z < -1 || z >= 1 && z <= 5);
               for (int y = 15; y <= 21; y++) {
                  if (!door || y > 18) {
                     c.set(x, y, z, Math.floorMod(z, 4) == 0 ? log(Direction.Axis.Y) : westWall && y > 15 && y < 19 && Math.floorMod(z, 4) != 2 ? Blocks.YELLOW_STAINED_GLASS_PANE.defaultBlockState()
                        : y == 19 ? log(Direction.Axis.Z) : Blocks.MANGROVE_PLANKS.defaultBlockState());
                  }
               }
               if (westWall) {
                  c.fill(-59, 15, z, -59, 21, z, Blocks.DARK_OAK_PLANKS);
               }
            } else if (open) {
               // paper screens pushed aside, a low rail in the gaps
               int k = Math.floorMod(x + 58, 5);
               if (k == 0) {
                  c.fill(x, 15, z, x, 21, z, log(Direction.Axis.Y));
               } else {
                  c.set(x, 15, z, k <= 2 ? Blocks.BIRCH_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.FACING, z > 0 ? Direction.NORTH : Direction.SOUTH).setValue(TrapDoorBlock.OPEN, true)
                     : Blocks.MANGROVE_FENCE.defaultBlockState());
                  if (k <= 2) {
                     for (int y = 16; y <= 18; y++) {
                        c.set(x, y, z, Blocks.BIRCH_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.FACING, z > 0 ? Direction.NORTH : Direction.SOUTH).setValue(TrapDoorBlock.OPEN, true));
                     }
                  }
                  c.set(x, 20, z, log(Direction.Axis.X));
                  c.set(x, 21, z, Blocks.DARK_OAK_PLANKS);
               }
            }
            // beams, six up
            if (z == -8 || z == 2) {
               c.set(x, 21, z, log(Direction.Axis.X));
            }
         }
      }
      // tiles below both open sides, and the roof
      for (int x = -60; x <= -36; x++) {
         for (int i = 0; i < 4; i++) {
            c.set(x, 13 - i, 9 + i, stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.NORTH));
            c.set(x, 13 - i, -15 - i, stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.SOUTH));
         }
         for (int i = 0; i <= 13; i++) {
            int y = 21 + (i + 1) / 2 + (i > 9 ? i - 9 : 0);
            put(c, x, y, 11 - i, stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.NORTH));
            put(c, x, y, -17 + i, stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.SOUTH));
            if (i > 0) {
               put(c, x, y - 1, 11 - i, Blocks.DARK_OAK_PLANKS.defaultBlockState());
               put(c, x, y - 1, -17 + i, Blocks.DARK_OAK_PLANKS.defaultBlockState());
            }
         }
         put(c, x, 33, -3, Blocks.WAXED_CUT_COPPER.defaultBlockState());
      }
      for (int x : new int[] {-58, -38}) {
         for (int z = -13; z <= 7; z++) {
            int i = Math.min(11 - z, z + 17), top = 21 + (i + 1) / 2 + (i > 9 ? i - 9 : 0);
            for (int y = 22; y < top; y++) {
               put(c, x, y, z, Blocks.DARK_OAK_PLANKS.defaultBlockState());
            }
         }
      }
      for (int[] t : new int[][] {{-45, -9}, {-52, 3}, {-44, 4}}) {
         c.fill(t[0] - 1, 15, t[1], t[0] + 1, 15, t[1] + 1, slab(Blocks.MANGROVE_SLAB, SlabType.TOP));
         c.fill(t[0] - 1, 15, t[1] - 1, t[0] + 1, 15, t[1] - 1, Blocks.RED_CARPET);
         c.fill(t[0] - 1, 15, t[1] + 2, t[0] + 1, 15, t[1] + 2, Blocks.ORANGE_CARPET);
      }
      c.fill(-56, 15, -4, -56, 15, -2, slab(Blocks.MANGROVE_SLAB, SlabType.TOP));
      // the gallery to the balcony
      for (int x = -37; x <= -20; x++) {
         for (int z = 0; z <= 6; z++) {
            boolean edge = z == 0 || z == 6;
            boolean out = x >= -22;
            if (out) {
               if (z >= 1 && z <= 5) {
                  c.set(x, 14, z, Blocks.MANGROVE_PLANKS);
               }
               continue;
            }
            c.set(x, 14, z, Blocks.BAMBOO_MOSAIC);
            c.set(x, 13, z, Blocks.DARK_OAK_PLANKS);
            if (edge) {
               for (int y = 15; y <= 19; y++) {
                  c.set(x, y, z, Math.floorMod(x, 4) == 0 ? log(Direction.Axis.Y) : y == 19 ? log(Direction.Axis.X) : Blocks.DARK_OAK_PLANKS.defaultBlockState());
               }
            } else {
               c.clear(x, 15, z, x, 18, z);
            }
            c.set(x, 20, z, Blocks.DARK_OAK_PLANKS);
            c.set(x, 21, z, z < 3 ? stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.SOUTH) : z > 3 ? stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.NORTH) : Blocks.WAXED_CUT_COPPER.defaultBlockState());
         }
         light(c, x, 18, 3, 12);
      }
      // rail with a gap to jump through; an awning below, then the terrace
      for (int z = 1; z <= 5; z++) {
         if (z != 3 && z != 4) {
            c.set(-20, 15, z, Blocks.MANGROVE_FENCE);
         }
      }
      for (int x = -19; x <= -16; x++) {
         c.fill(x, 11, 1, x, 11, 5, x % 2 == 0 ? Blocks.RED_WOOL : Blocks.WHITE_WOOL);
      }
      for (int z : new int[] {1, 5}) {
         c.fill(-16, 8, z, -16, 10, z, Blocks.MANGROVE_FENCE);
      }
      for (int x = -55; x <= -41; x += 7) {
         for (int z = -11; z <= 5; z += 8) {
            light(c, x, 18, z, 14);
         }
      }
   }

   /** The parade float across the Long Steps: nobody gets over it. */
   private static void carp(FloorCanvas c) {
      c.fill(-13, 4, 14, 13, 16, 14, Sculpt.WALL);
      for (int s = -1; s <= 1; s += 2) {
         for (int x = 10; x <= 13; x++) {
            int h = 1 + (int)(2.4 * chance(x, s, 14));
            for (int y = 0; y < h; y++) {
               c.set(s * x, 4 + y, 14, chance(x, y, s) < 0.5 ? Blocks.BARREL : Blocks.MANGROVE_PLANKS);
            }
         }
      }
      light(c, 0, 7, 17, 13);
      light(c, -7, 7, 17, 12);
      light(c, 7, 7, 17, 12);
   }

   private static void lights(FloorCanvas c, int arrangement) {
      int s = side(arrangement);
      // never less than this over all that is walked on: shaders darken it
      for (int z = 60; z >= -60; z -= 6) {
         int half = half(z);
         for (int x = -half + half % 6; x <= half; x += 6) {
            light(c, x, level(z) + 3, z, 13);
         }
      }
      // under each string of lanterns
      for (double[] line : GateB2Shapes.STRINGS) {
         int z = (int)Math.round(line[0]);
         for (int x = -8; x <= 8; x += 8) {
            light(c, x, level(z) + 6, z, 13);
         }
      }
      for (int x = 17; x <= 35; x += 6) {
         light(c, s * x, 3, 37, 13);
      }
      for (int z = 32; z >= 12; z -= 5) {
         light(c, s * 34, lane(z) + 3, z, 13);
      }
      for (int x = 33; x <= 57; x += 6) {
         for (int z = -15; z <= 9; z += 6) {
            light(c, s * x, 7, z, 13);
         }
      }
      light(c, s * 26, 9, -4, 12);
      // under every eave, on the gallery before the front
      for (House h : houses(arrangement)) {
         for (int f = 0; f < h.storeys; f++) {
            int span = h.to - h.from, n = Math.max(1, span / 6);
            for (int k = 0; k < n; k++) {
               int u = h.from + (int)((k + 0.5) * span / n);
               light(c, h.x(u, f - 2), h.base + 7 * f + 3, h.z(u, f - 2), 12);
            }
         }
      }
      // on the face of the Great Mask
      for (int x = -10; x <= 10; x += 10) {
         for (int y = 22; y <= 44; y += 7) {
            light(c, x, y, -57, 14);
         }
      }
   }
}
