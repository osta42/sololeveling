package com.hollowcrown;

import static com.hollowcrown.RoomKit.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The keep's two highest rooms, round the winding stair at 0, -6: the bell chamber, with the great cracked bell in its
 * oak frame and a ringers' walk above, and the observation room, a brass telescope under a painted night sky.
 */
final class KeepTop {
   // ---- the bell chamber (sixteen high, open arches from 3 to 13) ----

   /** The bell's outer half-width at a height above the floor, or 0. */
   private static double bell(int hh) {
      return switch (hh) {
         case 5 -> 3.3;
         case 6 -> 2.8;
         case 7, 8 -> 2.3;
         case 9 -> 1.9;
         case 10 -> 1.2;
         default -> 0;
      };
   }

   static BlockState bellFloor(int x, int z, double rho) {
      double d = Math.hypot(x, z - 3);
      return Math.abs(d - 4.3) < 0.55 ? TIMBER : d < 3.8 ? Blocks.SPRUCE_PLANKS.defaultBlockState() : rho > 8.6 ? Citadel.POLISHED : null;
   }

   static BlockState bells(int x, int z, int ax, int az, double rho, int hh, int tall, int pick) {
      double d = Math.hypot(x, z - 3), stair = Math.hypot(x, z + 6);
      if (stair <= 3.9 && rho <= 10) {
         return null; // the stair winds on up here
      }
      double b = bell(hh);
      if (b > 0 && d <= b) {
         // hollow, with a clapper; a crack runs up its east side
         boolean shell = d > b - 1.05 || hh >= 9;
         if (shell) {
            return z == 3 && x > 0 && hh <= 7 ? null : hh == 5 || hh == 8 ? COPPER : BRONZE;
         }
         return x == 0 && z == 3 ? Citadel.CHAIN : null;
      }
      if (x == 0 && z == 3 && (hh == 3 || hh == 4)) {
         return hh == 3 ? ONYX : Citadel.CHAIN;
      }
      // the frame: two trestles, a headstock, braces
      if (z == 3 && hh == 11 && ax <= 6) {
         return ax <= 1 ? Citadel.POLISHED : BEAM_X;
      }
      if (z == 3 && ax == 6 && hh < 11 || z == 3 && ax == 6 && hh == 12) {
         return hh == 12 ? BEAM_Z : hh == 1 ? Citadel.POLISHED : Blocks.DARK_OAK_LOG.defaultBlockState();
      }
      if (ax == 6 && Math.abs(z - 3) == (12 - hh) / 3 && hh < 11 && z != 3) {
         return Blocks.DARK_OAK_LOG.defaultBlockState();
      }
      // the ringers' walk, eight up, round the south side; ladders at both ends
      boolean walk = rho > 7.6 && z >= 0;
      if (hh == 8 && walk && (ax == 9 && z == 1 || ax == 6 && z == 6)) {
         return Blocks.SPRUCE_PLANKS.defaultBlockState();
      }
      if (hh == 8 && walk && !(z == 0)) {
         return Math.floorMod(x + z, 5) == 0 && pick < 45 ? null : slab(Blocks.SPRUCE_SLAB, true);
      }
      if (hh == 9 && z > 0 && rho > 7.6 && rho <= 8.6) {
         return join(Blocks.SPRUCE_FENCE, x, z, (p, q) -> q > 0 && Citadel.rho(p, q) > 7.6 && Citadel.rho(p, q) <= 8.6);
      }
      if (ax == 10 && z == 0) {
         return null;
      }
      if (ax == 9 && z == 0 && hh <= 8) {
         return ladder(Direction.NORTH);
      }
      if (ax == 9 && z == 1 && hh < 8) {
         return Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
      }
      // three small bells hung in the arches, their ropes tied off on the walls
      if (hh == 12 && (ax == 5 && z == -1 || x == 0 && z == 8)) {
         return Blocks.BELL.defaultBlockState().setValue(net.minecraft.world.level.block.BellBlock.ATTACHMENT, net.minecraft.world.level.block.state.properties.BellAttachType.CEILING);
      }
      if (hh > 12 && hh < 14 && (ax == 5 && z == -1 || x == 0 && z == 8)) {
         return BEAM_X;
      }
      // the roof: a cage of crossing timbers
      if (hh == 14 && (Math.floorMod(x, 5) == 0 || ax == 6)) {
         return BEAM_Z;
      }
      if (hh == 15 && Math.floorMod(z, 4) == 3) {
         return BEAM_X;
      }
      if (hh == 1) {
         // coils of rope, a tool chest, a ringer's bench
         if (x == 7 && z == -6) {
            return chest(Direction.WEST);
         }
         if (x == -7 && (z == -5 || z == -6) || x == 8 && z == -4) {
            return x == 8 ? BARREL : Blocks.HAY_BLOCK.defaultBlockState();
         }
         if (z == 9 && ax <= 3 && ax > 0) {
            return seat(Direction.SOUTH);
         }
      }
      if (hh == 13 && ax == 5 && (z == 5 || z == 0) || hh == 7 && z == 6 && ax == 6) {
         return Citadel.HANGING;
      }
      return hh == 10 && x == 0 && z == 8 ? glow(10) : null;
   }

   // ---- the observation room (sixteen high) ----

   private static final BlockState NIGHT = Blocks.BLUE_CONCRETE.defaultBlockState(), DEEP = Blocks.BLACK_CONCRETE.defaultBlockState(), DUSK = Blocks.BLUE_TERRACOTTA.defaultBlockState();
   /** The hunter's crown: seven stars painted on the dome, and a few lesser ones. */
   private static final int[][] STARS = {{-6, 2}, {-4, 5}, {-2, 3}, {0, 6}, {2, 3}, {4, 5}, {6, 2}, {-7, -3}, {5, -5}, {7, -1}, {-5, -6}, {3, 0}, {-3, -1}, {1, 9}};

   static BlockState observationFloor(int x, int z, double rho) {
      double d = Math.hypot(x, z - 3);
      return rho > 9 ? TIMBER : d <= 5.4 && d > 4.5 ? COPPER : d <= 4.5 ? spoke(x, z - 3, 12) ? BRONZE : Citadel.POLISHED : null;
   }

   static BlockState observation(int x, int z, int ax, int az, double rho, int hh, int tall, int pick) {
      double d = Math.hypot(x, z - 3), stair = Math.hypot(x, z + 6);
      // the sky: a dome from the window heads to the middle, painted, with small lamps for stars
      double dome = 8.4 + 6.6 * Math.sqrt(Math.max(0, 1 - Math.pow(rho / 10.8, 2)));
      if (hh >= dome) {
         if (hh < dome + 1) {
            return Math.abs(rho - 9.6) < 0.5 ? BRONZE : CitadelTowers.hip(x, z, rho) && rho > 4 ? BRONZE : pick > rho * 14 - 20 ? DEEP : NIGHT;
         }
         return DEEP;
      }
      if (hh >= dome - 1) {
         for (int[] s : STARS) {
            if (x == s[0] && z == s[1]) {
               return facing(Blocks.END_ROD, Direction.DOWN);
            }
         }
      }
      if (stair <= 3.7) {
         return null; // the stair comes up here
      }
      // a rail round the stair, open on the north where its last step lies
      if (stair <= 4.7 && z > -9) {
         return hh == 1 ? join(Blocks.DARK_OAK_FENCE, x, z, (p, q) -> {
            double s = Math.hypot(p, q + 6);
            return s > 3.7 && s <= 4.7 && q > -9;
         }) : null;
      }
      // the telescope: a brass tube on a stone foot, raised toward the south window
      if (x == 0 && z == 4 && hh <= 3) {
         return hh <= 2 ? Citadel.CARVED : ONYX;
      }
      if (ax == 1 && z == 4 && (hh == 2 || hh == 3) || ax == 1 && z == 4 && hh == 4) {
         return hh == 4 ? BRONZE : hh == 3 ? COPPER_CARVED : stairs(Blocks.POLISHED_BLACKSTONE_STAIRS, x > 0 ? Direction.WEST : Direction.EAST, false);
      }
      if (x == 0 && z >= 0 && z <= 9) {
         if (z == 0) {
            return hh == 3 ? Citadel.CHAIN.setValue(net.minecraft.world.level.block.ChainBlock.AXIS, Direction.Axis.Z) : null;
         }
         // it climbs half a block for every block of its length
         int low = 3 + z / 2;
         if (z % 2 == 0 && hh == low) {
            return z <= 2 ? VERDIGRIS : z == 4 ? COPPER_CARVED : BRONZE;
         }
         if (z % 2 == 1 && (hh == low || hh == low + 1)) {
            return z == 9 ? hh == low + 1 ? Blocks.TINTED_GLASS.defaultBlockState() : null : slab(z <= 1 ? Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB : Blocks.WAXED_EXPOSED_CUT_COPPER_SLAB, hh == low);
         }
      }
      // round the wall: desks with charts under the windows, bookcases on the corners between them
      if (rho > 9 && hh <= 7 && !(z < -6 && ax <= 6)) {
         boolean corner = CitadelTowers.hip(x, z, rho);
         int lat = CitadelKeep.lateral(x, z), off = lat >= 100 ? lat - 100 : lat;
         if (corner) {
            return hh <= 6 ? hh == 6 ? Citadel.CARVED : Citadel.PILLAR : null;
         }
         if (lat < 100 && off >= 2) {
            return hh == 1 ? Citadel.DARK_PLANKS : hh <= 5 ? shelf(x, hh, z, 85) : hh == 6 ? slab(Blocks.DARK_OAK_SLAB, false) : null;
         }
         if (lat < 100 && z > -9 && hh <= 2) {
            return hh == 1 ? off == 0 ? CARTOGRAPHY : DESK : off == 1 && pick < 60 ? candles(Blocks.BLUE_CANDLE, 1 + pick % 3, true) : null;
         }
         if (lat >= 100 && off <= 1 && hh == 1 && x == 7 && z == -6) {
            return chest(Direction.WEST);
         }
      }
      // a brass globe of the heavens on the west side, a table with a half-drawn chart on the east
      double globe = Math.sqrt(Math.pow(x + 6, 2) + Math.pow(z - 1, 2) + Math.pow(hh - 3, 2));
      if (globe <= 1.5) {
         return hh == 3 && globe > 0.8 ? BRONZE : LAPIS;
      }
      if (x == -6 && z == 1 && hh == 1) {
         return ONYX;
      }
      if (x >= 5 && x <= 7 && z >= 0 && z <= 2) {
         return hh == 1 ? x == 6 && z == 1 ? up(Blocks.CARTOGRAPHY_TABLE) : TABLE : hh == 2 && x == 7 && z == 0 ? candles(Blocks.CANDLE, 3, true) : hh == 2 && x == 5 && z == 2 ? CLUSTER : null;
      }
      if (hh == 1 && x == 4 && z == 1) {
         return seat(Direction.WEST);
      }
      return hh == 7 && ax == 5 && z == 3 ? glow(8) : null;
   }

   private static final BlockState LAPIS = Blocks.LAPIS_BLOCK.defaultBlockState();
}
