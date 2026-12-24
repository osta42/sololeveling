package com.hollowcrown;

import static com.hollowcrown.RoomKit.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The royal library, second floor of the keep: two galleries round a tall well, an armillary sphere hanging in it, long
 * tables round a floor inlaid like a chart, and in the apse the closed archive behind its grille. A part of the upper
 * north gallery has come down. The boss stands at 2, 2: the floor is bare within ten blocks of the middle.
 */
final class KeepLibrary {
   private static final BlockState SPRUCE = Blocks.SPRUCE_PLANKS.defaultBlockState();

   /** Where the galleries' floors lie: a ring, drawn in toward the well before each stair door so there is room to pass. */
   static boolean gallery(int x, int z) {
      int ax = Math.abs(x), az = Math.abs(z);
      return Citadel.rho(x, z) > 14.5 || Citadel.rho(ax - 17, az - 17) <= 11.2;
   }

   /** Where a part of the upper gallery has fallen in. */
   private static boolean fallen(int x, int z) {
      return Math.hypot((x + 4) / 3.4, (z + 17) / 3.6) + (dice(x, 3, z) % 20) / 100.0 <= 1;
   }

   static BlockState floor(int x, int z, double rho) {
      double d = Math.hypot(x, z);
      if (d <= 11.6) {
         if (d <= 1.2) {
            return COPPER_CARVED;
         }
         if (Math.abs(d - 10.8) < 0.7 || Math.abs(d - 4.5) < 0.55) {
            return TIMBER;
         }
         return spoke(x, z, 8) ? d < 4.5 ? COPPER : TIMBER : spoke(x, z, 16) && d > 4.5 ? Citadel.DARK_PLANKS : SPRUCE;
      }
      return Math.abs(d - 14.5) < 0.6 ? TIMBER : null;
   }

   static BlockState room(int x, int z, int ax, int az, double rho, int hh, int tall, int pick) {
      int tier = hh / 8, th = hh % 8;
      boolean diagonal = ax + az > 1.4143 * Math.max(ax, az), gallery = gallery(x, z);
      boolean stairHead = ax >= 5 && ax <= 12 && z >= 17;
      double turret = Citadel.rho(ax - 17, az - 17), p = Math.min(Math.hypot(ax - 18, az - 7), Math.hypot(ax - 7, az - 18));
      boolean down = tier == 2 && fallen(x, z);
      // the galleries' floors, open over the stair's head and where one has come down
      if (th == 0 && hh > 0 && (gallery || Math.hypot(x, z) > 7)) {
         if (!gallery || hh == 8 && stairHead && z < 21) {
            return null;
         }
         if (down && z > -19) { // a ledge along the ends of the bookcases still holds: the only way into the bay behind
            return Math.floorMod(x, 3) == 0 && pick < 50 ? BEAM_Z : null;
         }
         return edge(x, z) ? TIMBER : Citadel.DARK_PLANKS;
      }
      // their railings, a lamp on every fourth post
      if (gallery && tier >= 1 && !down && edge(x, z)) {
         boolean post = Math.floorMod(x - z, 6) == 0 || ax == az;
         if (th == 1) {
            return post ? TIMBER : join(Blocks.DARK_OAK_FENCE, x, z, (a, b) -> gallery(a, b) && edge(a, b) && !(hh > 16 && fallen(a, b)));
         }
         if (th == 2 && post) {
            return Math.floorMod(x - z, 12) == 0 ? Citadel.LANTERN : candles(Blocks.CANDLE, 1 + pick % 3, true);
         }
      }
      // joists under both galleries, brackets on the pillars
      if (gallery && th == 7 && tier < 2 && turret > 7) {
         if (p <= 2.6) {
            return TIMBER;
         }
         if (rho <= 22.5 && (diagonal ? Math.abs(ax - az) == 3 : Math.floorMod(Math.min(ax, az), 4) == 2)) {
            return ax > az ? BEAM_X : BEAM_Z;
         }
         if (edge(x, z)) {
            return slab(Blocks.DARK_OAK_SLAB, true);
         }
      }
      if (gallery && th == 6 && tier < 2 && rho > 15.5 && rho <= 17 && !diagonal && Math.floorMod(Math.min(ax, az), 4) == 2) {
         return Citadel.HANGING.isAir() || th != 6 ? null : Citadel.HANGING;
      }
      if (tier == 0 || tier == 1 || !down) {
         BlockState books = books(x, z, ax, az, rho, hh, tier, th, turret, p, stairHead, diagonal, pick);
         if (books != null) {
            return books == Citadel.AIR ? null : books;
         }
      }
      // what came down: a heap of books and boards on the lower gallery's edge and on the floor before it
      if (tier == 1 && Math.hypot(x + 4, z + 17) < 3.6) {
         BlockState heap = heap(x + 4, z + 17, th, 3.4, 2.6, pick);
         return heap == null ? null : pick < 45 ? BOOKS : pick < 80 ? Citadel.DARK_PLANKS : heap;
      }
      if (tier == 0 && hh <= 2 && Math.hypot(x + 5, z + 12.5) < 2.3) {
         return heap(x + 5, z + 12.5, hh, 2.2, 1.8, pick) == null ? null : pick < 55 ? BOOKS : pick < 80 ? slab(Blocks.DARK_OAK_SLAB, false) : COBWEB;
      }
      // the grille before the archive in the apse; its gate stands open
      if (z == -25 && ax <= 10 && tier == 0) {
         return ax <= 1 && hh <= 4 ? null : ax == 2 || ax == 6 ? hh == 7 ? COPPER_CARVED : ONYX : hh == 5 && ax <= 1 ? ONYX : hh == 7 ? ONYX : joined(Blocks.IRON_BARS, false, true, false, true);
      }
      // four long tables in the ring, a lane left open to each side; lamps, open books, a skull, ink
      int low = Math.min(ax, az), high = Math.max(ax, az);
      if (tier == 0 && high >= 11 && high <= 13 && low >= 2 && low <= 6 && !diagonalSeat(low, high) && !(x < 0 && z < 0 && az > ax)) {
         if (high == 12) {
            return hh == 1 ? low == 2 || low == 6 ? DESK : TABLE : hh != 2 ? null : low == 4 ? Citadel.LANTERN : low == 3 && pick < 60 ? lectern(dir(x, z).getOpposite())
                  : low == 5 ? candles(Blocks.WHITE_CANDLE, 1 + pick % 3, pick < 70) : low == 6 && pick < 40 ? up(Blocks.SKELETON_SKULL) : null;
         }
         boolean ew = ax > az;
         return hh == 1 && low >= 3 && low <= 5 && pick < 85 ? seat(high == 13 ? dir(x, z) : dir(x, z).getOpposite()) : null;
      }
      // the armillary sphere in the well: three copper rings on a gilded heart, a level ring of lamps round it
      double sphere = Math.sqrt(x * x + z * z + (hh - 17) * (hh - 17));
      if (hh >= 13 && hh <= 21 && sphere <= 4.5) {
         double tilt = (hh - 17) * 0.866 - x * 0.5;
         if (Math.abs(sphere - 4) < 0.5 && (x == 0 || z == 0 || hh == 17 || Math.abs(tilt) < 0.5)) {
            return hh == 17 ? VERDIGRIS : x == 0 || z == 0 ? BRONZE : COPPER;
         }
         if (sphere < 1.2) {
            return GOLD;
         }
         if (x == 0 && z == 0) {
            return Citadel.CHAIN;
         }
      }
      if (x == 0 && z == 0 && hh > 21) {
         return Citadel.CHAIN;
      }
      BlockState wheel = wheel(x, z, hh, 11, tall - 1, 6, TIMBER);
      if (wheel != null && Math.hypot(x, z) > 5.4) {
         return wheel;
      }
      // the roof of the well: beams like the spokes of a wheel round a ring
      if (hh >= tall - 2) {
         double d = Math.hypot(x, z);
         if (Math.abs(d - 5) < 0.6 || Math.abs(d - 14) < 0.6) {
            return TIMBER;
         }
         if (spoke(x, z, 16) && (hh == tall - 1 || d > 5 && d < 14)) {
            return hh == tall - 1 ? TIMBER : slab(Blocks.DARK_OAK_SLAB, true);
         }
      }
      if (hh == 5 && (ax == 7 && az == 7 || ax == 0 && az == 8) || hh == 20 && ax == 9 && az == 9 || hh == 20 && low <= 1 && high == 18 || (th == 4 && low == 6 && high == 20) || th == 4 && ax == 11 && az == 11 && tier >= 1) {
         return glow(13);
      }
      return null;
   }

   private static boolean diagonalSeat(int low, int high) {
      return low + high > 18;
   }

   /** The well's side of a gallery. */
   private static boolean edge(int x, int z) {
      return gallery(x, z) && !(gallery(x - 1, z) && gallery(x + 1, z) && gallery(x, z - 1) && gallery(x, z + 1));
   }

   /** Shelves on all three storeys; AIR where a place in a row is left open on purpose. */
   private static BlockState books(int x, int z, int ax, int az, double rho, int hh, int tier, int th, double turret, double p, boolean stairHead, boolean diagonal, int pick) {
      // the turrets' straight faces, cased in oak
      if (turret > 7 && turret <= 8.1 && rho <= 24.5) {
         int u = 17 - ax, v = 17 - az;
         if (u + v <= 1.4143 * Math.max(Math.abs(u), Math.abs(v)) && !stairHead) {
            int s = Math.abs(u) > Math.abs(v) ? v : u;
            return p <= 1.6 ? null : th == 7 || Math.abs(s) >= 3 || s == 0 ? TIMBER : th == 1 ? Citadel.DARK_PLANKS : shelf(x, hh, z, 92);
         }
         // the stair doors: an oak frame
         int s = Math.abs(ax - az);
         return s == 3 && th <= 5 || s == 6 ? TIMBER : s <= 2 && th <= 4 ? null : s <= 3 && th == 5 || th == 7 ? TIMBER : shelf(x, hh, z, 92);
      }
      if (stairHead || diagonal) {
         return null;
      }
      // the lower gallery: behind a pillar in the west arm, against the stack
      if (x == -21 && z == 7 && tier == 1 && th == 1) {
         return chest(Direction.NORTH);
      }
      boolean ns = az > ax;
      int lane = ns ? x : z, low = Math.min(ax, az);
      // shelves on the walls between the windows
      if (rho > 23.8 && low > 2 && low != 6 && low != 7) {
         return th == 7 ? stairs(Blocks.DARK_OAK_STAIRS, dir(x, z), true) : th == 1 ? Citadel.DARK_PLANKS : low == 3 || low == 5 || low == 8 ? TIMBER : shelf(x, hh, z, 90);
      }
      // stacks standing out from the wall. The upper north gallery hides one closed bay, reached through a gap in its side
      boolean closed = tier == 2 && z < 0 && x >= 4 && x <= 8;
      if (closed && rho > 17.5 && rho <= 18.5 && x > 4 && x < 8) {
         return th == 6 ? TIMBER : th < 6 ? shelf(x, hh, z, 96) : null;
      }
      if (closed && x == 6 && z == -23 && th == 1) {
         return chest(Direction.SOUTH);
      }
      if (closed && x == 6 && z == -23 && th == 2) {
         return Citadel.AIR;
      }
      if (rho > 17.5 && rho <= 23.8 && low >= 4 && Math.floorMod(lane, 4) == 0 && (ns ? z < 0 || tier >= 1 : true)) {
         if (closed && x == 4 && z == -21 && th <= 2) {
            return Citadel.AIR;
         }
         int along = (int) rho;
         boolean end = along == 21;
         return th == 7 ? null : th == 6 ? slab(Blocks.DARK_OAK_SLAB, false) : end ? TIMBER : th == 1 ? Citadel.DARK_PLANKS : shelf(x, hh, z, 90);
      }
      // the lanes between: a desk under each window, a runner, a ladder left against the shelves
      boolean mid = Math.floorMod(lane, 4) == 2 && low >= 6;
      if (rho > 22.8 && mid && (ns ? z < 0 || tier >= 1 : true)) {
         return th == 1 ? DESK : th == 2 ? pick < 35 ? lectern(dir(x, z).getOpposite()) : pick < 70 ? candles(Blocks.CANDLE, 1 + pick % 4, true) : POTTED[pick % POTTED.length] : null;
      }
      if (mid && th == 1 && rho > 17.5) {
         return GREY;
      }
      return null;
   }

   /** The closed archive: shelves round eight walls on two storeys, a narrow ledge with ladders, a chained book under a ring of lamps. */
   static BlockState apse(int x, int dz, double rho, int hh) {
      int ax = Math.abs(x), pick = dice(x, hh + 60, dz), lat = CitadelKeep.lateral(x, dz), off = lat >= 100 ? lat - 100 : lat;
      boolean corner = CitadelTowers.hip(x, dz, rho), mouth = dz >= 7 && ax <= 9;
      if (rho > 10.8 && !mouth) {
         if (corner) {
            return TIMBER;
         }
         if (off > 1 && hh <= 20) {
            return hh % 9 == 8 ? TIMBER : hh % 9 == 0 || hh == 1 ? Citadel.DARK_PLANKS : shelf(x, hh, dz, 82);
         }
         if (off <= 1 && hh == 1 && dz < 6) {
            return DESK;
         }
      }
      // the ledge at nine up, its rail, and a ladder each side
      if (rho > 8.4 && !mouth && hh == 9) {
         return ax == 9 && dz == 0 ? ladder(x > 0 ? Direction.WEST : Direction.EAST) : rho <= 9.4 ? TIMBER : Citadel.DARK_PLANKS;
      }
      if (ax == 9 && dz == 0 && hh < 9) {
         return ladder(x > 0 ? Direction.WEST : Direction.EAST);
      }
      if (ax == 10 && dz == 0 && hh < 9) {
         return TIMBER;
      }
      if (hh == 10 && rho > 8.4 && rho <= 9.4 && !mouth && !(ax == 9 && Math.abs(dz) <= 0)) {
         return join(Blocks.DARK_OAK_FENCE, x, dz, (a, b) -> {
            double r = Citadel.rho(a, b);
            return r > 8.4 && r <= 9.4 && !(b >= 7 && Math.abs(a) <= 9) && !(Math.abs(a) == 9 && b == 0);
         });
      }
      // a case that has fallen across the room; what it hid is behind it
      if (x >= -8 && x <= -3 && dz >= -6 && dz <= -4 && hh <= 2) {
         return dz == -5 || hh == 1 ? pick < 80 ? BOOKS : pick < 92 ? Citadel.DARK_PLANKS : null : pick < 30 ? slab(Blocks.DARK_OAK_SLAB, false) : null;
      }
      if (x == -4 && dz == -8 && hh == 1) {
         return chest(Direction.EAST);
      }
      double d = Math.hypot(x, dz);
      if (hh <= 2 && d <= 3.4) {
         return hh == 1 ? d > 2.5 ? stairs(Blocks.POLISHED_BLACKSTONE_STAIRS, dir(-x, -dz), false) : ONYX : x == 0 && dz == 0 ? lectern(Direction.SOUTH) : ax == 2 && Math.abs(dz) == 0 ? candles(Blocks.BLACK_CANDLE, 3, true) : null;
      }
      if (hh > 3 && ax + Math.abs(dz) == 1 && hh >= 14) {
         return Citadel.CHAIN;
      }
      BlockState wheel = wheel(x, dz, hh, 13, 24, 4, ONYX);
      if (wheel != null) {
         return wheel;
      }
      if (hh >= 22 && (spoke(x, dz, 8) || Math.abs(rho - 6) < 0.6)) {
         return TIMBER;
      }
      return x == 0 && dz == 5 && hh == 6 || ax == 6 && dz == -4 && hh == 14 ? glow(11) : null;
   }
}
