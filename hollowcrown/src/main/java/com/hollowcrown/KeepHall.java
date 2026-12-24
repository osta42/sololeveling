package com.hollowcrown;

import static com.hollowcrown.RoomKit.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The grand hall, ground floor of the keep: a fan vault on eight pillars, the four stair turrets dressed as gate
 * towers with blind arcades and balconies, and on the axis of the door, in the apse, the stone king under his empty
 * hood. The boss stands at 0, -4: the floor is bare within about ten blocks of it and nothing hangs under 14.
 */
final class KeepHall {
   private static final BlockState PURPLE_CLOTH = Blocks.PURPLE_WOOL.defaultBlockState(), HEM = Blocks.YELLOW_TERRACOTTA.defaultBlockState();

   /** The floor: a compass rose, a gilded ring, a paved way from the door to the king, a lattice under the aisles. */
   static BlockState floor(int x, int z, double rho) {
      int ax = Math.abs(x), az = Math.abs(z);
      double d = Math.hypot(x, z);
      if (d <= 10.3) {
         if (d < 1.2) {
            return Citadel.CARVED;
         }
         // an eight-pointed rose, each point half in light stone and half in dark
         double t = Math.atan2(z, x) / (Math.PI / 4), off = t - Math.round(t);
         boolean main = Math.floorMod(Math.round(t), 2) == 0;
         double edge = (main ? 9.6 : 7.2) * (1 - Math.abs(off) * (main ? 1.45 : 1.3));
         if (d <= edge) {
            return off > 0.02 || off == 0 && (x + z & 1) == 0 ? Blocks.POLISHED_DIORITE.defaultBlockState() : Citadel.TRIM;
         }
         return d > 9.3 ? ((x + z & 1) == 0 ? ONYX : BRONZE) : Citadel.TILE;
      }
      if (d <= 11.4) {
         return Citadel.TRIM;
      }
      if (ax <= 1 && Math.abs(z + 16) <= 1) {
         return Citadel.TRIM; // a frame for the lift's carved stone at 0, -16
      }
      if (ax <= 3) {
         return ax == 3 ? Citadel.TRIM : ax == 2 ? ONYX : Math.floorMod(z, 3) == 0 ? ONYX_BRICK : Citadel.POLISHED;
      }
      if (az <= 3) {
         return az == 3 ? Citadel.TRIM : (x + z & 1) == 0 ? Citadel.POLISHED : ONYX_BRICK;
      }
      return Math.floorMod(x + z, 6) == 0 || Math.floorMod(x - z, 6) == 0 ? Citadel.TRIM : dice(x, 0, z) < 12 ? Blocks.CRACKED_DEEPSLATE_TILES.defaultBlockState() : Citadel.TILE;
   }

   static BlockState room(int x, int z, int ax, int az, double rho, int hh, int tall, int pick) {
      if (x == 0 && hh == 6 && (z == -16 || z == -22)) {
         return glow(12); // unseen, for the way to the apse
      }
      double p = Math.min(Math.hypot(ax - 18, az - 7), Math.hypot(ax - 7, az - 18));
      double turret = Citadel.rho(ax - 17, az - 17);
      // the arches into the three arms, two orders deep, so each arm is a room beyond a gateway
      if (ax >= 23 && az <= 12) {
         double half = ax == 23 ? 6.6 : 7.6, rise = ax == 23 ? 10.5 : 11.5;
         if (ax > 23 && !arch(az, hh, half, 9, rise)) {
            return archEdge(az, hh, half, 9, rise) ? Citadel.TRIM : hh == 9 ? Citadel.CARVED : Citadel.INNER_DARK;
         }
         if (ax == 23 && hh > 1 && archEdge(az, hh, half, 9, rise)) {
            return hh == 9 ? Citadel.CARVED : Citadel.TRIM;
         }
      }
      if (z <= -23 && ax <= 12) {
         double half = z == -23 ? 6.6 : 7.6, rise = z == -23 ? 11.5 : 12.5;
         if (z < -23 && !arch(ax, hh, half, 9, rise)) {
            return archEdge(ax, hh, half, 9, rise) ? Citadel.TRIM : hh == 9 ? Citadel.CARVED : Citadel.INNER_DARK;
         }
         if (z == -23 && hh > 1 && archEdge(ax, hh, half, 9, rise)) {
            return hh == 9 ? Citadel.CARVED : Citadel.TRIM;
         }
      }
      // pillars: a stepped foot, a carved collar where the vault springs, lanterns on the collar
      if (p <= 2.9 && (hh <= 2 || hh >= 11 && hh <= 13)) {
         if (p <= 2.3) {
            return hh == 1 ? Citadel.POLISHED : hh == 2 ? Citadel.SLAB : hh == 11 ? Citadel.SLAB_TOP : hh == 12 ? Citadel.CARVED : Citadel.TRIM;
         }
         return hh == 1 ? Citadel.SLAB : hh == 12 ? Citadel.SLAB_TOP : hh == 13 && (ax + az & 1) == 0 ? candles(Blocks.CANDLE, 4, true) : null;
      }
      // royal cloth on each pillar's inner face; the south-east one is torn off short
      boolean ew = ax == 15 && Math.abs(az - 7) <= 1, ns = az == 15 && Math.abs(ax - 7) <= 1;
      if (ew || ns) {
         boolean torn = x > 0 && z > 0 && ns;
         BlockState cloth = hh > (torn ? 7 + pick % 3 : 3) ? cloth(ew ? az - 7 : ax - 7, 1, hh - 4, 8, PURPLE_CLOTH, HEM) : null;
         if (cloth != null || hh == 12) {
            return cloth != null ? cloth : Citadel.SLAB;
         }
      }
      // the fan vault: ribs run out from each pillar to a ring of stone, and inside the ring a coffered timber ceiling
      double d = Math.hypot(x, z), under = fan(p, 9.5, tall - 0.6, 11);
      int from = (int) Math.ceil(under);
      if (hh >= 13) {
         double px = ax - (Math.hypot(ax - 18, az - 7) < Math.hypot(ax - 7, az - 18) ? 18 : 7), pz = az - (Math.hypot(ax - 18, az - 7) < Math.hypot(ax - 7, az - 18) ? 7 : 18);
         boolean rib = spoke(px, pz, 12) && p < 9.5;
         if (hh >= from - (rib ? 1 : 0) && p < 9.5) {
            return rib ? Citadel.TRIM : pick < 25 ? Citadel.TILE : Citadel.INNER_DARK;
         }
         if (d > 8.6 && d <= 10.2 && hh >= tall - 2) {
            return hh == tall - 1 ? Citadel.TRIM : (x + z & 1) == 0 ? TUFF_CARVED : Citadel.TRIM;
         }
         if (d <= 8.6 && hh == tall - 1) {
            return Math.floorMod(x, 3) == 0 && Math.floorMod(z, 3) == 0 ? COPPER_CARVED : Math.floorMod(x, 3) == 0 ? BEAM_Z : Math.floorMod(z, 3) == 0 ? BEAM_X : null;
         }
         if (hh == tall - 1 && d > 10.2 && (x == 0 || z == 0 || ax == az)) {
            return Citadel.TRIM;
         }
      }
      // the stair turrets as gate towers: a plinth, a blind arcade, a string course with a balcony over the door, tall lancets
      if (turret > 7 && turret <= 8.2 && rho <= 23.5) {
         int u = 17 - ax, v = 17 - az;
         boolean slant = u + v > 1.4143 * Math.max(Math.abs(u), Math.abs(v));
         int side = slant ? u - v : Math.abs(u) > Math.abs(v) ? v : u;
         if (slant) {
            // the stair's door in a deep frame with a gable over it
            if (Math.abs(side) <= 2 && hh <= 4) {
               return null;
            }
            if (hh <= 7) {
               return hh > 7 - Math.abs(side) / 2 ? null : hh == 7 - Math.abs(side) / 2 ? Citadel.TRIM : hh == 5 ? Citadel.CARVED : Math.abs(side) <= 4 ? Citadel.POLISHED : ONYX_BRICK;
            }
            if (hh == 8 || hh == 9) {
               return hh == 9 ? Citadel.TRIM : (u + v & 1) == 0 ? Citadel.CARVED : null;
            }
            if (hh >= 10 && Math.abs(side) <= 2) {
               return null;
            }
         }
         boolean lancet = !slant && (arch(Math.abs(side) - 1.5, hh, 0.6, 7, 1) && hh > 2 || arch(Math.abs(side) - 1.5, hh, 0.6, 17, 1.5) && hh > 11);
         return lancet ? null : hh <= 2 ? ONYX_BRICK : hh == 9 || hh == 10 || hh == 20 ? Citadel.TRIM : hh == 21 ? (x + z & 1) == 0 ? Citadel.CARVED : null : hh > 21 ? null
               : !slant && side == 0 ? Citadel.PILLAR : Citadel.POLISHED;
      }
      // the balcony over each turret's door: a ledge on corbels, a balustrade, a lantern at each end
      if (turret > 8.2 && turret <= 9.8 && ax + az <= 23 && Math.abs(ax - az) <= 5) {
         if (hh == 9) {
            return turret > 9 ? Citadel.SLAB_TOP : Citadel.TRIM;
         }
         if (hh == 10 && turret > 8.9) {
            return Math.abs(ax - az) >= 4 ? Citadel.CARVED : join(Blocks.POLISHED_DEEPSLATE_WALL, x, z, (a, b) -> {
               double t = Citadel.rho(Math.abs(a) - 17, Math.abs(b) - 17);
               return t > 8.9 && t <= 9.8 && Math.abs(Math.abs(a) - Math.abs(b)) <= 5;
            });
         }
         if (hh == 11 && turret > 8.9 && Math.abs(ax - az) >= 4) {
            return Citadel.LANTERN;
         }
      }
      // fire bowls either side of every stair door
      for (int k = 0; k < 2; k++) {
         BlockState bowl = brazier(ax - (k == 0 ? 13 : 8), az - (k == 0 ? 8 : 13) + 0, hh, false);
         if (bowl != null && p > 2.9) {
            return bowl;
         }
      }
      // wheels of lamps: the great one over the middle, small ones over the south door and the west arm; in the east
      // arm only the chain is left, and the wheel lies under it
      BlockState great = wheel(x, z, hh, 17, tall - 1, 5, TIMBER);
      if (great != null) {
         return great;
      }
      BlockState small = wheel(x, z - 14, hh, 13, tall, 2, TIMBER);
      small = small == null ? wheel(x + 20, z, hh, 13, tall, 2, TIMBER) : small;
      if (small != null) {
         return small;
      }
      if (x == 18 && z == 0 && hh >= 18) {
         return Citadel.CHAIN;
      }
      double w = Math.hypot(x - 18, z);
      if (hh <= 2 && w <= 2.6) {
         if (w > 1.5 && pick < 80) {
            return hh == 1 ? log(Blocks.STRIPPED_DARK_OAK_LOG, Math.abs(z) >= 2 ? Direction.Axis.X : Direction.Axis.Z) : null;
         }
         if (hh == 1 && (z == 0 && Math.abs(x - 18) <= 1)) {
            return log(Blocks.CHAIN, Direction.Axis.X);
         }
      }
      // unseen light: up among the ribs, and over the open floor
      if (hh == 15 && (Math.abs(ax - 18) == 4 && Math.abs(az - 7) == 3 || Math.abs(ax - 7) == 3 && Math.abs(az - 18) == 4)) {
         return glow(15);
      }
      if (hh == 6 && (ax == 5 && az == 5 || ax == 11 && az == 0 || ax == 0 && az == 11 || x == 0 && z == 0)) {
         return glow(13);
      }
      // the way through under the grand stair: ribs and lanterns along the walls
      if (z >= 18 && ax == 5) {
         return Math.floorMod(z, 4) == 2 ? hh <= 9 ? hh == 1 || hh == 9 ? Citadel.CARVED : Citadel.PILLAR : hh == 10 ? Citadel.LANTERN : null : hh == 1 ? Citadel.SLAB : null;
      }
      return null;
   }

   /** The stone king in the apse, on the hall's axis: a robed giant leaning on a sword, a gold crown on an empty hood. */
   static BlockState king(int x, int dz, double rho, int hh) {
      int ax = Math.abs(x);
      double r = Math.hypot(x, dz + 5);
      // three steps, a plinth; at the king's heel, out of sight from the hall, a chest
      if (x == 1 && dz == -9 && hh == 4) {
         return chest(Direction.NORTH);
      }
      if (hh <= 3) {
         double step = Math.max(ax, Math.abs(dz + 5));
         if (step <= 8 - hh) {
            return step > 7 - hh && hh < 3 ? Citadel.POLISHED : hh == 3 && step > 4 ? null : hh == 3 && step == 4 ? TUFF_CARVED : ONYX_BRICK;
         }
         BlockState bowl = brazier(ax - 9, dz - 3, hh, false);
         return bowl;
      }
      int up = hh - 3;
      // the sword, point down on the plinth, before the robe
      if (dz == -2 && x == 0 && up <= 9) {
         return up == 9 ? COPPER_CARVED : up == 8 ? COPPER : Blocks.POLISHED_ANDESITE.defaultBlockState();
      }
      if (dz == -2 && ax <= 2 && up == 8) {
         return COPPER;
      }
      if (dz == -2 && ax == 1 && up == 9) {
         return Citadel.TRIM; // the hands, one over the other
      }
      // the robe: wide at the foot, drawn in at the belt, out again at the shoulders
      if (up <= 13) {
         double rx = up <= 8 ? 3.7 - up * 0.14 : up <= 12 ? 2.7 + (up - 8) * 0.3 : 3.0, rz = up <= 8 ? 2.6 - up * 0.08 : 2.0;
         double e = Math.hypot(x / rx, (dz + 5) / rz);
         if (e <= 1.06) {
            boolean fold = dz > -5 && Math.floorMod(x, 2) == 1 && e > 0.75 && up <= 8;
            if (fold && up >= 2) {
               return up == 8 ? COPPER : TUFF_BRICK;
            }
            return up == 8 && e > 0.7 ? COPPER : up >= 12 ? Citadel.TRIM : dice(x, up, dz) < 12 ? Blocks.TUFF.defaultBlockState() : Citadel.TRIM;
         }
         // the arms come down and in to the hilt
         if (up >= 9 && up <= 12 && dz >= -4 && dz <= -3 && ax <= 3 && ax >= up - 9) {
            return Citadel.TRIM;
         }
         return null;
      }
      // the hood, hollow in front, and the crown it still carries
      if (up <= 18 && ax <= 2 && dz >= -7 && dz <= -3) {
         double e = Math.hypot(Math.hypot(x / 2.4, (dz + 5) / 2.4), (up - 15.4) / 3.4);
         if (e > 1.02) {
            return null;
         }
         if (dz >= -4 && ax <= 1 && up >= 14 && up <= 16) {
            return dz == -3 ? null : Blocks.BLACK_CONCRETE.defaultBlockState();
         }
         if (up == 17 && e > 0.55) {
            return GOLD;
         }
         return up == 18 ? null : Citadel.TRIM;
      }
      if (up == 18 || up == 19) {
         return null;
      }
      return null;
   }

   /** The apse at ground level round the king: ribs up its corners into a star, windows left free. */
   static BlockState apse(int x, int dz, double rho, int hh) {
      BlockState king = king(x, dz, rho, hh);
      if (king != null) {
         return king;
      }
      int ax = Math.abs(x);
      if (ax == 5 && dz == 0 && hh == 9 || x == 0 && dz == 1 && hh == 15 || ax == 7 && dz == -4 && hh == 15) {
         return glow(14);
      }
      // the crown's points
      if (hh == 21 && ax <= 2 && dz >= -7 && dz <= -3 && Math.max(ax, Math.abs(dz + 5)) == 2 && (ax + Math.abs(dz + 5) & 1) == 0) {
         return ax + Math.abs(dz + 5) == 4 ? null : GOLD;
      }
      double under = 23.4 - 9 * (1 - Math.sqrt(Math.max(0, 1 - Math.pow(Math.max(0, rho - 3) / 9.6, 2))));
      boolean rib = spoke(x, dz, 8) || CitadelTowers.hip(x, dz, rho);
      if (hh >= Math.ceil(under) - (rib ? 1 : 0) && hh > 14) {
         return rib ? Citadel.TRIM : Citadel.INNER_DARK;
      }
      if (rho > 10.8 && CitadelTowers.hip(x, dz, rho)) {
         return hh == 1 || hh == 14 ? Citadel.CARVED : Citadel.PILLAR;
      }
      return null;
   }
}
