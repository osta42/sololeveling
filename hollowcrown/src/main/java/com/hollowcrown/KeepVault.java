package com.hollowcrown;

import static com.hollowcrown.Citadel.*;
import static com.hollowcrown.RoomKit.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * The hidden vault under the grand hall, reached by the lift. It is older than the castle and unlike it: a round
 * corbelled chamber of dark sea-stone and worn bronze, twelve leaning stones in a ring, no lamps, a cold light from
 * slots behind the stones. The floor-menu dais is laid by Solo Leveling, six blocks out from the middle: the floor
 * is left level and bare to seven.
 */
final class KeepVault {
   private static final BlockState SEA = Blocks.DARK_PRISMARINE.defaultBlockState(), SEA_BRICK = Blocks.PRISMARINE_BRICKS.defaultBlockState();
   private static final BlockState OLD = Blocks.SMOOTH_BASALT.defaultBlockState(), DARK = Blocks.BLACKSTONE.defaultBlockState();
   private static final BlockState COLD = Blocks.SEA_LANTERN.defaultBlockState(), BULB = Blocks.WAXED_OXIDIZED_CHISELED_COPPER.defaultBlockState();
   private static final int CROWN = 11;

   /**
    * One column, from under its floor to over its crown (owner 2026-12-22: "a hidden basement elevator" with the Spire's
    * floor menu). The marker Solo Leveling looks for is under the lift car now, one storey down: see {@link Basement}.
    */
   static void vault(ChunkAccess chunk, int x, int z, double rho) {
      int floor = Lift.VAULT_FLOOR;
      double d = Math.hypot(x, z);
      set(chunk, x, floor, z, ground(x, z, d));
      for (int h = 1; h <= CROWN; h++) {
         set(chunk, x, floor + h, z, at(x, z, d, h));
      }
   }

   static BlockState ground(int x, int z, double d) {
      if (x == 0 && (z == Lift.VAULT_Z || z == 0)) {
         return CARVED;
      }
      if (d <= 7.4) {
         return d > 6.6 ? BULB : spoke(x, z, 12) ? OLD : SEA;
      }
      // a channel cut round the ring, dry now, and twelve more running out from it
      return Math.abs(d - 8.2) < 0.5 ? DARK : spoke(x, z, 12) ? VERDIGRIS : OLD;
   }

   /** What fills the chamber `h` above its floor: the wall steps inward ring by ring until it closes over the middle. */
   private static BlockState at(int x, int z, double d, int h) {
      double wall = h <= 4 ? 10.6 : 10.6 - Math.pow((h - 4) / 6.0, 1.8) * 8.0;
      double turn = Math.atan2(z, x) / (Math.PI / 6), off = Math.abs(turn - Math.round(turn));
      if (d > wall || h == CROWN) {
         // the cold light stands in slots between the stones, one block back
         if (h >= 2 && h <= 3 && off > 0.36 && d > wall && d <= wall + 1.1 && !lift(x, z)) {
            return h == 2 ? COLD : SEA_BRICK;
         }
         return h == CROWN && d < 2.2 ? BULB : h == 5 ? VERDIGRIS : h == 1 ? DARK : dice(x, h + 800, z) < 14 ? SEA_BRICK : SEA;
      }
      if (d <= 7.2) {
         return h >= 9 && d < 0.8 ? h == 9 ? BULB : CHAIN : h == 6 && (Math.abs(x) == 4 && z == 0 || x == 0 && Math.abs(z) == 4) ? glow(9) : AIR;
      }
      // the ring of stones: twelve, leaning in, joined at the top in pairs
      double lean = 8.9 - Math.max(0, h - 3) * 0.28;
      if (off < 0.17 && Math.abs(d - lean) < 0.75 && h <= 7 && !lift(x, z)) {
         return h == 4 ? BULB : h <= 1 ? DARK : OLD;
      }
      // what was left here: two stone coffers on the cross axis, urns, bones
      if (h == 1 && z == 0 && Math.abs(x) == 8) { // at the foot of two of the stones, which stand at 9
         return chest(x > 0 ? Direction.WEST : Direction.EAST);
      }
      if (h == 1 && d > 9.2 && off > 0.3 && !lift(x, z)) {
         int p = dice(x, 700, z);
         return p < 18 ? DARK : p < 30 ? up(Blocks.DECORATED_POT) : p < 42 ? Blocks.BONE_BLOCK.defaultBlockState() : p < 60 ? slab(Blocks.BLACKSTONE_SLAB, false) : AIR;
      }
      return AIR;
   }

   /** Lights two of the twelve stones for each boss that has fallen, and the middle of the floor when all six have. */
   static void show(net.minecraft.server.level.ServerLevel level, int bits) {
      net.minecraft.core.BlockPos.MutableBlockPos pos = new net.minecraft.core.BlockPos.MutableBlockPos();
      for (int x = -11; x <= 11; x++) {
         for (int z = -11; z <= 11; z++) {
            double d = Math.hypot(x, z);
            if (d > 7.2 && d <= 11 && at(x, z, d, 4) == BULB) {
               int stone = Math.floorMod(Math.round((float) (Math.atan2(z, x) / (Math.PI / 6))), 12);
               put(level, pos.set(x, Lift.VAULT_FLOOR + 4, z), (bits >> stone / 2 & 1) != 0 ? FROG : BULB);
            } else if (d > 0 && d <= 1.5) {
               put(level, pos.set(x, Lift.VAULT_FLOOR, z), bits == Clears.ALL ? CRYING : ground(x, z, d));
            }
         }
      }
   }

   private static void put(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos, BlockState state) {
      if (level.getBlockState(pos) != state) {
         level.setBlock(pos, state, 2);
      }
   }

   /** The lift's stone and the way from it to the dais. */
   private static boolean lift(int x, int z) {
      return Math.abs(x) <= 2 && z < 0;
   }
}
