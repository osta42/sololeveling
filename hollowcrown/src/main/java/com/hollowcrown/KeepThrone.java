package com.hollowcrown;

import static com.hollowcrown.RoomKit.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The throne room, sixth floor of the keep: black marble and gold under a deep crimson ceiling. The throne is made for
 * the stone king of the hall, not for a man, and stands on three steps before a gilded screen with a sunburst; the
 * clock's great wheel fills the south wall. The boss stands at 0, 10: nothing is on the floor there but the carpet.
 */
final class KeepThrone {
   private static final BlockState CRIMSON = Blocks.RED_WOOL.defaultBlockState(), PANEL = Blocks.CRIMSON_PLANKS.defaultBlockState();

   static BlockState floor(int x, int z, double rho) {
      int ax = Math.abs(x);
      double d = Math.hypot(x, z - 10);
      if (d <= 6.4 && d > 5.4 && z > 4) {
         return (x + z & 1) == 0 ? BRONZE : ONYX;
      }
      if (ax == 3 && z > 4 || rho > 15 && rho <= 16) {
         return Citadel.TRIM;
      }
      boolean joint = Math.floorMod(x + 2, 4) == 0 || Math.floorMod(z, 4) == 0;
      return joint ? Math.floorMod(x + 2, 4) == 0 && Math.floorMod(z, 4) == 0 ? BRONZE : ONYX : (Math.floorDiv(x + 2, 4) + Math.floorDiv(z, 4) & 1) == 0 ? Citadel.POLISHED : ONYX_BRICK;
   }

   /** The screen behind the throne: a stepped gable of black stone, four gilded shafts, a sunburst over the seat. */
   private static BlockState screen(int x, int ax, int hh) {
      int top = 19 - ax - (ax > 4 ? (ax - 4) : 0);
      boolean shaft = ax == 3 || ax == 7;
      if (shaft) {
         return hh <= top + 1 ? hh == 4 || hh == 10 ? Citadel.CARVED : Citadel.PILLAR : hh == top + 2 ? GOLD : hh == top + 3 ? candles(Blocks.CANDLE, 1, true) : null;
      }
      if (ax > 7 || hh > top) {
         return null;
      }
      if (hh == top) {
         return ax == 0 ? GOLD : BRONZE;
      }
      double sun = Math.hypot(x, hh - 13);
      if (ax < 3) {
         return sun < 1.5 || sun <= 3.3 && (x == 0 || hh == 13 || Math.abs(hh - 13) == ax) ? GOLD : hh <= 9 && ax < 2 ? CRIMSON : ONYX;
      }
      // side panels: a pointed light of red cloth in each
      return ax == 5 && hh >= 5 && hh <= top - 3 || ax != 5 && hh >= 5 && hh <= top - 4 ? ax == 5 ? CRIMSON : ONYX_BRICK : ONYX_BRICK;
   }

   static BlockState room(int x, int z, int ax, int az, double rho, int hh, int tall, int pick) {
      double turret = Citadel.rho(ax - 17, az - 17);
      // three steps across the whole front, stairs on every edge that faces the room
      if (ax <= 9 && z >= -2 && z <= 4) {
         for (int t = 3; t >= 1; t--) {
            int front = 5 - t, half = 10 - t;
            if (hh == t && z <= front && ax <= half) {
               return z == front ? stairs(ax <= 1 ? Blocks.RED_NETHER_BRICK_STAIRS : Blocks.POLISHED_TUFF_STAIRS, Direction.NORTH, false) : ax == half ? BRONZE : ax <= 1 ? CRIMSON : Citadel.TRIM;
            }
         }
         if (z == -1 && hh > 3) {
            BlockState screen = screen(x, ax, hh);
            if (screen != null) {
               return screen;
            }
         }
         if (hh > 3 && (z == 0 || z == 1)) {
            // the seat between lion-high arms
            if (ax <= 1 && hh == 4) {
               return z == 0 ? CRIMSON : stairs(Blocks.POLISHED_BLACKSTONE_STAIRS, Direction.NORTH, false);
            }
            if (ax == 2 && hh <= 6) {
               return hh == 6 ? z == 1 ? GOLD : null : hh == 5 ? COPPER_CARVED : ONYX;
            }
            if (ax == 2 && z == 0 && hh <= 9) {
               return hh == 9 ? GOLD : Citadel.PILLAR;
            }
         }
      }
      // behind the throne's screen, against the stair drum
      if (x == 5 && z == -7 && hh == 1) {
         return chest(Direction.EAST);
      }
      // two guards on the dais's corners, fire bowls before them
      BlockState guard = guard(ax - 12, z - 1, hh, Direction.SOUTH, Citadel.TRIM, BRONZE);
      if (guard != null) {
         return guard;
      }
      BlockState bowl = brazier(ax - 8, z - 6, hh, false);
      if (bowl != null) {
         return bowl;
      }
      // four columns in the side arms and two behind the drum, arched to the wall behind
      boolean side = Math.abs(ax - 13) + Math.abs(az - 4) <= 1, back = z < 0 && Math.abs(ax - 4) + Math.abs(z + 14) <= 1;
      if ((side || back) && !(side && z > 0 && guard != null)) {
         return hh == 1 || hh == 17 ? Citadel.CARVED : hh == 2 || hh == 16 ? ONYX : Citadel.PILLAR;
      }
      if (ax >= 14 && az == 4 && !arch(17 - ax, hh, 3, 13, 4) && hh <= 20) {
         return archEdge(17 - ax, hh, 3, 13, 4) ? BRONZE : ONYX_BRICK;
      }
      if (ax == 13 && az <= 3 && hh > 12 && hh <= 20 && !arch(z, hh, 3.2, 13, 4.5)) {
         return archEdge(z, hh, 3.2, 13, 4.5) ? BRONZE : ONYX_BRICK;
      }
      // the clock's wheel on the south wall, stopped
      if (z == 17 || z == 16) {
         double wheel = Math.hypot(x, hh - 12), a = Math.atan2(hh - 12, x) / (Math.PI * 2) * 16;
         if (z == 17 && wheel <= 6.6) {
            boolean spokes = Math.abs(x) < 1 || hh == 12 || Math.abs(ax - Math.abs(hh - 12)) < 1;
            return wheel > 5.6 ? Math.floorMod((int) Math.floor(a), 2) == 0 ? BRONZE : null : wheel > 4.4 ? BRONZE : wheel < 1.6 ? COPPER_CARVED : spokes && wheel < 4.6 ? VERDIGRIS : null;
         }
         double small = Math.hypot(x - 6, hh - 5);
         if (z == 16 && small <= 2.6) {
            return small > 1.4 ? VERDIGRIS : small < 0.6 ? COPPER_CARVED : null;
         }
         if (z == 16 && wheel < 0.6) {
            return Citadel.PILLAR;
         }
      }
      // the turrets: a wainscot, long crimson cloths on their straight faces, a gilded gable over each stair door
      if (turret > 7 && turret <= 8.2) {
         int u = 17 - ax, v = 17 - az;
         boolean slant = u + v > 1.4143 * Math.max(Math.abs(u), Math.abs(v));
         int s = slant ? u - v : Math.abs(u) > Math.abs(v) ? v : u;
         if (slant) {
            if (Math.abs(s) <= 2 && hh <= 4) {
               return null;
            }
            int gable = 9 - Math.abs(s);
            return hh > gable + 1 ? null : hh == gable + 1 ? Citadel.SLAB : hh == gable ? BRONZE : Math.abs(s) >= 3 ? hh == 4 ? Citadel.CARVED : Citadel.PILLAR : hh == 7 && s == 0 ? GOLD : ONYX;
         }
         BlockState cloth = turret <= 8 ? cloth(s, 2, hh - 3, 9, CRIMSON, Blocks.BLACK_WOOL.defaultBlockState()) : null;
         return cloth != null ? cloth : hh == 1 ? ONYX_BRICK : hh == 2 ? Citadel.SLAB : hh == 12 ? BRONZE : null;
      }
      // the walls between the windows: a wainscot
      if (rho > 16 && hh <= 2 && z < 16) {
         return hh == 1 ? ONYX_BRICK : Citadel.SLAB;
      }
      // the ceiling: deep crimson coffers between black beams, a gilded boss at every crossing
      if ((x == 0 && Math.abs(z - 8) == 4 || ax == 4 && z == 8) && hh >= 19 && hh <= tall - 2) {
         return Citadel.CHAIN; // of the crown below, up through the coffers
      }
      if (hh >= tall - 3 && !(Math.hypot(x, z + 6) <= 5.2)) {
         boolean bx = Math.floorMod(x, 5) == 0, bz = Math.floorMod(z, 5) == 0;
         if (bx && bz) {
            return hh == tall - 3 ? GOLD : ONYX;
         }
         if (bx || bz) {
            return hh == tall - 3 ? null : hh == tall - 2 ? slab(Blocks.POLISHED_BLACKSTONE_SLAB, true) : ONYX;
         }
         return hh == tall - 1 ? Math.floorMod(x, 5) == 2 && Math.floorMod(z, 5) == 2 ? BRONZE : PANEL : null;
      }
      // the crown that lights the room, hung before the throne, its points up
      double c = Math.hypot(x, z - 8);
      if (hh >= 15 && c <= 4.6) {
         boolean rim = c > 3.5, axis = x == 0 || z == 8, diagonal = ax == Math.abs(z - 8);
         if (hh == 15) {
            return rim && (axis || diagonal) ? Citadel.HANGING : null;
         }
         if (hh == 16) {
            return rim ? (axis || diagonal ? GOLD : BRONZE) : null;
         }
         if (rim && axis && hh >= 19) {
            return Citadel.CHAIN;
         }
         return rim && (axis || diagonal) && hh <= 18 ? hh == 17 ? BRONZE : axis ? GOLD : null : null;
      }
      // unseen light on the throne, in the arms and against the ceiling
      if (x == 0 && z == 3 && hh == 10 || ax == 6 && z == 2 && hh == 12 || ax == 12 && z == 0 && hh == 9 || ax == 0 && z == -14 && hh == 9 || (ax == 8 || ax == 2) && Math.abs(z - 8) == 4 && hh == 19 || ax == 4 && z == 13 && hh == 6 || ax == 14 && az == 0 && hh == 18 || ax == 9 && z == 12 && hh == 13 || ax == 12 && z == -9 && hh == 6) {
         return glow(14);
      }
      if (hh == 1 && z >= 5 && z <= 15 && ax <= 2) {
         return ax == 2 ? BLACK_RUG : RED;
      }
      return null;
   }
}
