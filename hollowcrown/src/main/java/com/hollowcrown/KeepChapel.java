package com.hollowcrown;

import static com.hollowcrown.RoomKit.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The chapel, fifth floor of the keep: pale stone and white candles, a high lantern over the crossing, low aisles round
 * it, and the altar in the apse under a stone canopy. Something has grown out of the altar: dark sculk down its steps
 * and along the aisle, lit cold blue. The south-east aisle has fallen in. The boss stands at 0, -16: the pews stop
 * well short of it.
 */
final class KeepChapel {
   private static final BlockState PALE = Blocks.POLISHED_DIORITE.defaultBlockState(), MARBLE = Blocks.CALCITE.defaultBlockState(), SCULK = Blocks.SCULK.defaultBlockState();
   private static final BlockState BLUE = Blocks.BLUE_WOOL.defaultBlockState(), COLUMN = Blocks.QUARTZ_PILLAR.defaultBlockState(), CAP = Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState();

   /** How far the growth reaches: 0 far away, 1 at the altar. `z` is the world's. */
   private static double rot(int x, int z) {
      double along = (z + 40) / 34.0, wander = Terrain.noise(x / 5.0, z / 5.0, 911) * 0.5;
      return 1 - along - Math.abs(x + 2 * Math.sin(z / 4.0)) / 7.0 + wander;
   }

   static BlockState floor(int x, int z, double rho) {
      int ax = Math.abs(x);
      if (z < -8 && rot(x, z) > 0.45) {
         return SCULK;
      }
      double d = Math.hypot(x, z);
      if (ax <= 1) {
         return Math.floorMod(z, 4) == 0 && x == 0 ? Citadel.CARVED : PALE;
      }
      if (ax == 2) {
         return Citadel.TILE;
      }
      if (Math.abs(d - 9) < 0.6 || Math.abs(d - 16) < 0.6) {
         return Citadel.TRIM;
      }
      return d < 9 ? (Math.floorDiv(x, 2) + Math.floorDiv(z, 2) & 1) == 0 ? Citadel.POLISHED : Citadel.TRIM : (x + z & 1) == 0 ? Citadel.POLISHED : Citadel.TILE;
   }

   static BlockState room(int x, int z, int ax, int az, double rho, int hh, int tall, int pick) {
      double turret = Citadel.rho(ax - 17, az - 17), p = Math.min(Math.hypot(ax - 18, az - 7), Math.hypot(ax - 7, az - 18)), d = Math.hypot(x, z);
      boolean ruin = x > 0 && z > 0;
      // the aisles are thirteen high; the crossing runs on up to a lantern of ribs
      if (hh <= 13 && p <= 2.4 && p > 1.5 && !(z >= 20 && hh <= 2)) { // no foot on the south side: the way round the organ
         return hh == 1 ? PALE : hh == 2 ? slab(Blocks.POLISHED_DIORITE_SLAB, false) : hh == 10 ? CAP : null;
      }
      // the wall over the crossing's arches
      if (rho > 16 && rho <= 17.3 && hh > 5 && Math.min(ax, az) <= 9) {
         int a = Math.min(ax, az);
         boolean straight = turret > 7.4;
         if (straight && !arch(a, hh, 5.4, 5, 7)) {
            return archEdge(a, hh, 5.4, 5, 7) ? PALE : hh == 14 || hh == 26 ? PALE : a % 4 == 0 && hh > 14 ? PALE : hh >= 16 && hh <= 23 && a % 4 == 2 ? BLUE : Citadel.INNER;
         }
      }
      if (rho > 17.3 && rho <= 18.3 && hh >= 13 && hh <= 15) {
         return Citadel.INNER_DARK;
      }
      // ribs from the four great turrets to a ring at the top, the web of the vault behind them
      if (rho <= 16.5) {
         double web = 30.6 - 13 * (1 - Math.sqrt(Math.max(0, 1 - Math.pow(Math.max(0, rho - 4) / 14.0, 2))));
         boolean rib = spoke(x, z, 16) || Math.abs(d - 5) < 0.6;
         if (hh >= Math.ceil(web) - (rib ? 1 : 0)) {
            return rib ? PALE : d < 5 ? BLUE : Citadel.INNER;
         }
      }
      // low vaults over the aisles, with a hole where the south-east one has come down
      if (rho > 18.3 && hh >= 9 && hh <= 12) {
         double web = 12.4 - 4 * Math.pow(Math.max(0, 1 - Math.min(p, 25.5 - rho) / 4.5), 2);
         boolean gone = ruin && ax > az && Math.hypot(x - 22, z - 3) < 3.2 + pick / 60.0;
         if (hh >= web && !gone) {
            return Math.min(ax, az) == 0 || Math.floorMod(Math.min(ax, az), 4) == 0 ? PALE : Citadel.INNER;
         }
      }
      if (ruin && ax > az) {
         BlockState heap = heap(x - 21.5, z - 5, hh, 4.2, 3.4, pick);
         if (heap != null) {
            return heap;
         }
      }
      // saints on the turrets' slanting faces, over the stair doors; blue cloths on the straight ones
      if (turret > 7 && turret <= 8.2) {
         int u = 17 - ax, v = 17 - az;
         boolean slant = u + v > 1.4143 * Math.max(Math.abs(u), Math.abs(v));
         int s = slant ? u - v : Math.abs(u) > Math.abs(v) ? v : u;
         if (slant) {
            if (Math.abs(s) <= 2 && hh <= 4) {
               return null;
            }
            if (Math.abs(s) >= 3) {
               return hh == 1 || hh == 17 ? CAP : COLUMN;
            }
            if (Math.abs(s) <= 2 && hh <= 6) {
               return hh == 5 ? PALE : Math.abs(s) == 2 ? slab(Blocks.POLISHED_DIORITE_SLAB, false) : PALE;
            }
            // each saint holds a candle; the one by the fallen aisle has lost its head
            if (s == 0 || Math.abs(s) == 1 && hh >= 7 && hh <= 9) {
               return hh <= 10 ? MARBLE : hh == 11 && !ruin ? CAP : hh == 12 && !ruin ? candles(Blocks.WHITE_CANDLE, 1, true) : null;
            }
            return hh == 15 || hh == 16 && Math.abs(s) <= 1 ? PALE : hh > 16 ? Citadel.INNER : null;
         }
         if (turret <= 8) {
            BlockState cloth = cloth(s, 2, hh - 4, 8, BLUE, MARBLE);
            if (cloth != null && !ruin) {
               return cloth;
            }
         }
         return hh == 1 || hh == 13 || hh == 26 ? PALE : hh > 13 ? Math.abs(s) == 3 ? PALE : Citadel.INNER : hh == 2 || hh == 12 ? Citadel.INNER : null;
      }
      // the pews, in two blocks of six; some shoved aside, one missing
      if (z >= 1 && z <= 14 && ax >= 3 && ax <= 9 && hh <= 2) {
         int row = Math.floorMod(z, 3), n = Math.floorDiv(z, 3);
         boolean lost = x > 0 && (n == 1 || n == 2 && ax > 5) || x < 0 && n == 4 && ax < 6;
         if (row == 0 && !lost) {
            boolean end = ax == 3 || ax == 9;
            return hh == 1 ? end ? DESK : seat(Direction.SOUTH) : end ? slab(Blocks.DARK_OAK_SLAB, false) : null;
         }
         if (lost && hh == 1 && pick < 28 && turret > 9) {
            return pick < 12 ? facing(Blocks.DARK_OAK_STAIRS, pick < 6 ? Direction.EAST : Direction.WEST) : slab(Blocks.DARK_OAK_SLAB, false);
         }
      }
      // in the crawl behind the organ
      if (x == -1 && z == 24 && hh == 1) {
         return chest(Direction.WEST);
      }
      // the organ over the south door wall
      if (z >= 20 && ax <= 6) {
         if (z == 20) {
            return hh == 1 && ax <= 1 ? seat(Direction.NORTH) : null;
         }
         if (z == 21) {
            return hh <= 2 ? DESK : hh == 3 && ax <= 2 ? slab(Blocks.QUARTZ_SLAB, false) : hh == 3 && ax == 4 ? candles(Blocks.WHITE_CANDLE, 3, true) : null;
         }
         int top = 11 - Math.abs(ax - 3) * 2 + (ax == 0 ? 6 : 0) - (ax == 6 ? 0 : 0);
         if (z == 22 || z == 23) {
            return hh <= 3 ? DESK : ax % 2 == 1 && hh > 3 && hh <= 4 ? DESK : hh <= Math.min(10, top) ? z == 22 ? ax % 2 == 0 ? BRONZE : COPPER : DESK : hh == Math.min(10, top) + 1 && z == 22 ? slab(Blocks.DARK_OAK_SLAB, false) : null;
         }
      }
      // tall candle stands down the nave
      if (ax == 11 && (z == 1 || z == 7) || ax == 5 && z == -3) {
         return hh <= 3 ? PIPE_STAND : hh == 4 ? candles(Blocks.WHITE_CANDLE, 4, true) : null;
      }
      BlockState wheel = wheel(x, z, hh, 17, 30, 6, BRONZE);
      if (wheel != null) {
         return wheel;
      }
      // the growth's own lights and stalks, close to the apse only
      if (hh == 1 && z < -19 && ax >= 3 && ax <= 7 && rot(x, z) > 0.45 && pick < 12) {
         return pick < 5 ? Blocks.SOUL_LANTERN.defaultBlockState() : up(Blocks.WITHER_ROSE);
      }
      if ((hh == 9 || hh == 21) && (ax == 8 && az == 8 || ax == 12 && az == 3 || ax == 3 && az == 12) || hh == 26 && ax == 5 && az == 5 || hh == 6 && (ax == 21 && az == 0 || x == 0 && z == -21 || ax == 21 && az == 6)) {
         return glow(15);
      }
      return null;
   }

   private static final BlockState PIPE_STAND = Blocks.POLISHED_BLACKSTONE_WALL.defaultBlockState();

   /** The altar: three steps, a stone canopy on four columns, a broken gilded ring hung over it, the growth coming out from under the slab. */
   static BlockState apse(int x, int dz, double rho, int hh) {
      int ax = Math.abs(x), pick = dice(x, hh + 90, dz);
      if (x == 0 && dz == -10 && hh <= 2) {
         return hh == 1 ? chest(Direction.SOUTH) : null;
      }
      boolean sculk = rot(x, dz - 34) > 0.55 && pick < 80;
      int step = Math.max(ax - 3, Math.max(dz + 1, -dz - 7));
      if (dz >= -7 && dz <= 2 && ax <= 6) {
         for (int t = 1; t <= 3; t++) {
            int half = 7 - t, front = 3 - t;
            if (hh == t && ax <= half && dz <= front && dz >= -7) {
               return sculk ? SCULK : dz == front ? stairs(Blocks.POLISHED_DIORITE_STAIRS, Direction.NORTH, false) : t == 3 ? MARBLE : PALE;
            }
         }
         // the altar, split across the middle
         if (dz >= -6 && dz <= -5 && ax <= 2 && hh >= 4 && hh <= 5) {
            return x == 0 ? hh == 4 ? SCULK : null : hh == 4 ? CAP : slab(Blocks.QUARTZ_SLAB, false);
         }
         if (dz == -6 && ax == 2 && hh == 6) {
            return null;
         }
         if (dz == -4 && hh == 4 && ax >= 1 && ax <= 3) {
            return ax == 3 ? Blocks.SOUL_LANTERN.defaultBlockState() : candles(ax == 1 ? Blocks.BLACK_CANDLE : Blocks.WHITE_CANDLE, 3, ax != 1);
         }
         // the canopy
         boolean post = ax == 4 && (dz == -3 || dz == -7);
         if (post && hh >= 4 && hh <= 11) {
            return hh == 4 || hh == 11 ? CAP : COLUMN;
         }
         if (ax <= 4 && (dz == -3 || dz == -7) && hh > 8 && hh <= 14 && !arch(x, hh, 3.4, 9, 3)) {
            return hh <= 14 - ax ? hh == 14 - ax ? PALE : MARBLE : null;
         }
         if (ax == 4 && dz > -7 && dz < -3 && hh > 9 && hh <= 11) {
            return hh == 11 || Math.abs(dz + 5) > 1 ? MARBLE : null;
         }
         if (post && hh == 12) {
            return candles(Blocks.WHITE_CANDLE, 1, true);
         }
         if (ax < 4 && dz > -7 && dz < -3 && hh == 14 - ax) {
            return Citadel.TILE;
         }
         if (x == 0 && (dz == -3 || dz == -7) && (hh == 15 || hh == 16)) {
            return hh == 15 ? GOLD : null;
         }
      }
      // ribs into a star, as in the ground-floor apse but pale, the webs dark blue
      double under = 23.4 - 10 * (1 - Math.sqrt(Math.max(0, 1 - Math.pow(Math.max(0, rho - 2) / 10.6, 2))));
      boolean rib = spoke(x, dz, 8) || CitadelTowers.hip(x, dz, rho);
      if (hh >= Math.ceil(under) - (rib ? 1 : 0) && hh > 14) {
         return rib ? PALE : BLUE;
      }
      if (rho > 10.8 && CitadelTowers.hip(x, dz, rho)) {
         return hh == 1 || hh == 14 ? CAP : COLUMN;
      }
      // two kneeling-high candle racks, thick with wax
      if (dz == 1 && ax >= 8 && ax <= 9 && hh <= 2) {
         return hh == 1 ? ONYX : candles(Blocks.WHITE_CANDLE, 2 + pick % 3, true);
      }
      if (hh == 1 && rho < 10 && sculk && pick < 7) {
         return up(Blocks.WITHER_ROSE);
      }
      return ax == 8 && dz == -5 && hh == 10 || x == 0 && dz == 4 && hh == 14 ? glow(13) : null;
   }
}
