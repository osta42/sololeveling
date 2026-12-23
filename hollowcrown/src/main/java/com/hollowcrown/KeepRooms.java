package com.hollowcrown;

import static com.hollowcrown.RoomKit.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.SlabType;

/** Inside the keep and the chapel: hall, library, quarters, chapel, throne room, bell chamber, observation room. */
final class KeepRooms {
   /** Inside the keep: `level` is the floor below, `next` the one above, `hh` the height above the floor. */
   static BlockState keep(int x, int z, double rho, int level, int next, int hh) {
      int ax = Math.abs(x), az = Math.abs(z), tall = next - level;
      int radius = level < Citadel.TIER1 ? 27 : level < Citadel.TIER2 ? 19 : 12;
      int pick = Palace.hash(x, level + 31, z) % 100;
      boolean diagonal = ax + az > 1.4143 * Math.max(ax, az);
      if (level == 48 || level == 56) {
         return quarters(x, z, ax, az, rho, hh, tall, pick);
      }
      if (tall >= 20) {
         // the vault: every pillar flares into the ceiling, ribs run to a boss over the middle
         if (radius == 27) {
            double d = Math.min(Math.hypot(ax - 18, az - 7), Math.hypot(ax - 7, az - 18)) - 1.5;
            if (d <= 4 && hh >= tall - (4.5 - d) * (4.5 - d) / 2.0) {
               return hh == (int) Math.ceil(tall - (4.5 - d) * (4.5 - d) / 2.0) ? Citadel.CARVED : Citadel.INNER_DARK;
            }
            // banners on the pillars, facing the middle of the hall
            if (hh == 8 && level != 24 && (ax == 16 && az == 7 || ax == 7 && az == 16)) {
               return banner(ax == 16 ? (x > 0 ? Direction.WEST : Direction.EAST) : (z > 0 ? Direction.NORTH : Direction.SOUTH), false);
            }
         }
         if (hh == tall - 1 && rho <= radius - 2 && !(level == 96 && Math.hypot(x, z + 6) <= 5)) {
            if (rho <= 1.5) {
               return Citadel.AMETHYST;
            }
            if (x == 0 || z == 0 || ax == az) {
               return Citadel.TRIM;
            }
         }
      }
      // lanterns on brackets round the wall
      if (rho > radius - 3.2 && rho <= radius - 2 && Math.floorMod(x + 2 * z, 5) == 0 && tall >= 8) {
         if (hh == 6) {
            return Citadel.TRIM;
         }
         if (hh == 5) {
            return Citadel.HANGING;
         }
      }
      boolean ringLamp = (ax == 12 && az == 5 || ax == 5 && az == 12) && radius > 12;
      switch (level) {
         case 0 -> {
            // the grand hall: a runner from the door to the dais, lamps on posts, benches under the walls
            if (hh == 1 && ax <= 1 && z >= 7 && z <= 21) {
               return RUNNER;
            }
            if (hh == 1 && ax == 2 && z >= 7 && z <= 21) {
               return BLACK_RUG;
            }
            if (ringLamp || ax == 4 && z >= 9 && z <= 17 && z % 4 == 1) {
               return lamp(hh);
            }
            if (hh == 1 && rho > 23.2 && rho <= 24.4 && !diagonal && Math.min(ax, az) >= 3 && Math.min(ax, az) <= 9 && z < 18) {
               return seat(ax > az ? (x > 0 ? Direction.EAST : Direction.WEST) : Direction.NORTH);
            }
            // two great hearths, east and west of the dais
            if (rho > 22.5 && rho <= 24.5 && diagonal && Math.abs(ax - az) <= 2 && z < 0) {
               boolean mouth = ax == az;
               return mouth ? (hh == 1 && rho <= 23.6 ? FIRE : hh <= 3 ? null : hh <= 10 ? BRICKS : null) : hh <= 4 ? BRICKS : hh == 5 ? MANTLE : hh == 6 && pick < 60 ? candles(pick, false) : null;
            }
            if (ax == 10 && az == 0 || ax == 0 && z == -10 || ax == 7 && az == 7 || ax == 20 && az == 0 || ax == 14 && az == 14 && z < 0 || x == 0 && z == -20) {
               return chandelier(hh, tall, 10);
            }
         }
         case 24 -> {
            // the royal library (owner 2026-12-22: "lacks the grandness of a library"): two galleries, one over the
            // other, round a tall well; book stacks standing out from the wall on all three floors; the four stair
            // turrets clad in books from floor to vault; a great wheel of lamps hanging over the reading tables
            boolean gallery = rho > 14.5;
            boolean stairHead = ax >= 5 && ax <= 12 && z >= 17;
            int tier = hh / 8, th = hh % 8;
            if (gallery && th == 0) {
               return hh == 8 && stairHead && z < 21 ? null : rho <= 15.5 ? TIMBER : Citadel.DARK_PLANKS;
            }
            if (gallery && tier >= 1 && th == 1 && rho <= 15.5) {
               return Math.floorMod(x + z, 4) == 0 ? TIMBER : Citadel.DARK_PLANKS;
            }
            if (gallery && tier >= 1 && th == 2 && rho <= 15.5 && Math.floorMod(x + z, 4) == 0) {
               return Math.floorMod(x + z, 8) == 0 ? Citadel.LANTERN : candles(pick, false);
            }
            // the turrets' drums, shelved all the way up, a timber ring under each gallery
            double drum = Citadel.rho(ax - 17, az - 17);
            if (drum > 7 && drum <= 8.2 && rho <= 24.5 && !(Math.abs(ax - az) <= 2 && ax < 17)) {
               return th == 7 ? TIMBER : pick < 94 ? BOOKS : Citadel.DARK_PLANKS;
            }
            if (gallery && th == 7 && Math.floorMod(x + z, 6) == 0 && rho < 23) {
               return Citadel.HANGING;
            }
            // stacks standing out from the wall, with aisles between them
            boolean north = az > ax + 3 && Math.floorMod(x, 4) == 0 && ax >= 4 && (z < 0 || tier >= 1);
            boolean sides = ax > az + 3 && Math.floorMod(z, 4) == 0 && az >= 4;
            if (rho > 17.5 && rho <= 24 && (north || sides) && !stairHead && th <= 6) {
               return th == 6 ? TABLE : pick < 92 ? BOOKS : null;
            }
            // between the stacks: a beam across the front of every aisle on the galleries, a runner down each aisle,
            // a desk with a lectern, candles or a plant at its far end (owner 2026-12-22: "too much open space")
            boolean ns = az > ax + 3 && (z < 0 || tier >= 1), ew = ax > az + 3;
            if ((ns || ew) && !stairHead && rho > 17.5 && rho <= 24 && th <= 6) {
               int lane = ns ? x : z;
               if (tier == 2 && ns && z < 0 && ax == 6 && rho > 22.5 && rho <= 23.5 && th <= 2) {
                  // a loot chest at the end of two aisles of the upper gallery
                  return th == 1 ? Blocks.CHEST.defaultBlockState().setValue(net.minecraft.world.level.block.ChestBlock.FACING, Direction.SOUTH) : null;
               }
               boolean mid = Math.floorMod(lane, 4) == 2 && Math.abs(lane) >= 6 || lane == 0;
               if (tier >= 1 && rho <= 18.5 && (th == 6 || th == 5 && mid)) {
                  return th == 6 ? TIMBER : Citadel.HANGING;
               }
               if (mid && th == 1 && rho <= 22.5) {
                  return RUNNER;
               }
               if (mid && lane != 0 && rho > 22.5 && th <= 2) {
                  return th == 1 ? DESK : pick < 40 ? lectern(dir(x, z).getOpposite()) : pick < 75 ? candles(pick, false) : POTTED[pick % POTTED.length];
               }
            }
            if (rho > 23.6 && rho <= 24.8 && tier >= 1 && th <= 6 && !diagonal && Math.min(ax, az) > 2) {
               return BOOKS;
            }
            // the wheel: a ring of timber on four chains, lanterns under it and candles on it
            if (rho > 5.3 && rho <= 6.5 && hh >= 14 && hh <= 16) {
               return hh == 15 ? TIMBER : hh == 14 ? ((x + z & 1) == 0 ? Citadel.HANGING : null) : Math.floorMod(x + z, 3) == 0 ? candles(pick, false) : null;
            }
            if ((ax == 6 && az == 0 || ax == 0 && az == 6) && hh > 16 && hh < tall - 1) {
               return Citadel.CHAIN;
            }
            if (rho < 14 && (ax == 6 || az == 6) && Math.min(ax, az) <= 3 && Math.max(ax, az) == 6) {
               int m = Math.min(ax, az);
               return hh == 1 ? TABLE : hh != 2 ? null : m == 3 ? candles(pick, false) : m == 0 ? lectern(dir(x, z)) : m == 2 && pick < 50 ? POTTED[pick % POTTED.length] : null;
            }
            if (hh == 1 && rho < 14 && (ax == 8 || az == 8) && Math.min(ax, az) <= 3 && Math.max(ax, az) == 8 && Math.min(ax, az) != 0) {
               return seat(dir(x, z));
            }
            if (rho <= 1 && hh <= 2) {
               return hh == 1 ? Citadel.CARVED : ENCHANTING;
            }
            if (hh == 1 && rho <= 4.5) {
               return rho > 3.5 ? BLACK_RUG : RUNNER;
            }
            if (ax == 10 && az == 0 || ax == 0 && az == 10 || ax == 7 && az == 7) {
               return chandelier(hh, tall, 14);
            }
         }
         case 64 -> {
            // the chapel: pews either side of an aisle, facing the apse; an organ over the south door
            if (hh == 1 && ax <= 1 && z >= -24 && z <= 18) {
               return RUNNER;
            }
            if (hh == 1 && ax >= 3 && ax <= 13 && z >= -12 && z <= 15 && Math.floorMod(z, 3) == 0) {
               return seat(Direction.SOUTH);
            }
            if (ax <= 6 && z >= 21 && z <= 23) {
               if (z == 21) {
                  return hh == 1 && ax <= 1 ? seat(Direction.NORTH) : null;
               }
               if (z == 22) {
                  return hh <= 2 ? DESK : hh == 3 && ax <= 2 ? TABLE : null;
               }
               return hh <= 2 ? DESK : hh <= 4 + (6 - ax) * 2 - (ax == 0 ? 2 : 0) ? PIPE : null;
            }
            if (ax == 15 && Math.floorMod(z, 6) == 0 && az <= 12) {
               return lamp(hh);
            }
            if (ax == 8 && az == 0 || ax == 0 && az == 8 || ax == 6 && az == 6) {
               return chandelier(hh, tall, 14);
            }
         }
         case 96 -> {
            // the throne room: the throne on a stepped dais before the stair drum, a red runner to it, lamps down the hall
            if (ax <= 5 && z >= -1 && z <= 3) {
               int steps = z <= 1 ? 2 : z == 2 ? 1 : 0;
               if (ax <= 4 && hh <= steps) {
                  return hh == steps && ax <= 1 ? Citadel.AMETHYST : Citadel.POLISHED;
               }
               if (z == -1 && ax <= 1) {
                  // the throne: a seat between carved arms
                  return hh == 3 && x == 0 ? seat(Direction.NORTH) : hh >= 3 && hh <= 4 && ax == 1 ? Citadel.CARVED : null;
               }
               if (z == -1 && (ax == 3 || ax == 4) && hh >= 5 && hh <= 6) {
                  return null;
               }
               if (ax == 5 && (z == -1 || z == 3)) {
                  return hh <= 3 ? Citadel.PILLAR : hh == 4 ? Citadel.LANTERN : null;
               }
            }
            // banners on the drum, either side of the throne
            if (hh == 7 && z == -1 && (ax == 2 || ax == 3)) {
               return banner(Direction.SOUTH, false);
            }
            if (hh == 1 && ax <= 1 && z >= 4 && z <= 16) {
               return RED;
            }
            if (hh == 1 && ax == 2 && z >= 4 && z <= 16) {
               return BLACK_RUG;
            }
            if (ax == 7 && z >= 5 && z <= 14 && z % 4 == 1 || ax == 13 && (z == 0 || z == -8)) {
               return lamp(hh);
            }
            if (ax == 9 && z == 9 || ax == 12 && z == -3 || x == 0 && z == 10) {
               return chandelier(hh, tall, 12);
            }
         }
         case 120 -> {
            // the bell chamber: a great bronze bell on a chain, open arches all round
            double bell = Math.hypot(x, z - 3);
            if (bell <= 1.6 && hh >= 6 && hh <= 9) {
               return hh == 9 && bell > 1.1 ? null : hh == 6 && bell < 1 ? Citadel.PILLAR : BRONZE;
            }
            if (x == 0 && z == 3 && hh >= 10) {
               return Citadel.CHAIN;
            }
            if (ax == 7 && az == 0 || x == 0 && z == 9) {
               return lamp(hh);
            }
         }
         default -> {
            // the observation room: a star table under the spire, charts and a lectern at the windows
            if (ax <= 1 && z >= 2 && z <= 4) {
               return hh == 1 ? TABLE : hh == 2 && x == 0 && z == 3 ? CLUSTER : hh == 2 && ax == 1 && z != 3 ? candles(pick, true) : null;
            }
            if (ax == 6 && az == 6 || ax == 8 && az == 0) {
               return lamp(hh);
            }
            if (hh == 1 && rho > 8.2 && rho <= 9.5 && !diagonal && Math.min(ax, az) >= 3) {
               return Math.min(ax, az) == 3 ? CARTOGRAPHY : Math.min(ax, az) == 4 ? lectern(dir(x, z).getOpposite()) : null;
            }
            if (hh == 1 && rho <= 6 && rho > 2.5 && Math.floorMod(ax + az, 2) == 0) {
               return BLACK_RUG;
            }
         }
      }
      if (hh == tall - 1 && rho > radius - 2.9 && diagonal && Math.abs(ax - az) <= 1 && pick < 60) {
         return COBWEB;
      }
      return null;
   }

   /** The physician's quarters, offices and archives: nine rooms on each of two low floors. */
   static BlockState quarters(int x, int z, int ax, int az, double rho, int hh, int tall, int pick) {
      if (ax == 9 || az == 9) {
         int other = ax == 9 ? az : ax;
         boolean door = hh <= 3 && (other <= 1 || other == 15 || other == 16) && !(ax == 9 && az == 9);
         return door ? null : hh == 1 ? DESK : Math.floorMod(other, 4) == 3 ? TIMBER : Citadel.INNER;
      }
      if (hh == tall - 1) {
         return Math.floorMod(x, 4) == 2 ? BEAM_Z : null;
      }
      if (hh == tall - 2 && Math.floorMod(x, 8) == 2 && Math.floorMod(z, 6) == 3) {
         return Citadel.HANGING;
      }
      if (ax == 7 && az == 7 || Math.max(ax, az) == 13 && Math.min(ax, az) == 5) {
         return lamp(hh);
      }
      if (ax < 9 && az < 9) {
         // the middle room: a round council table on a rug
         double d = Math.hypot(x, z);
         if (d <= 2.3) {
            return hh == 1 ? TABLE : hh == 2 && d < 1 ? candles(pick, false) : hh == 2 && d > 1.9 && pick < 40 ? POTTED[pick % POTTED.length] : null;
         }
         return hh != 1 ? null : d > 3 && d < 4.2 && (x == 0 || z == 0 || ax == az) ? seat(dir(x, z)) : d <= 5.5 ? (d > 4.6 ? BLACK_RUG : RUNNER) : null;
      }
      // the outer rooms: a bed and a barrel in the side rooms, shelves on the inner walls, a desk under the windows
      int low = Math.min(ax, az), high = Math.max(ax, az);
      if (low <= 7 && high >= 11 && high <= 12 && low >= 5 && low <= 6) {
         Direction head = ax > az ? (x > 0 ? Direction.WEST : Direction.EAST) : (z > 0 ? Direction.NORTH : Direction.SOUTH);
         return hh != 1 ? null : low == 5 ? Blocks.GRAY_BED.defaultBlockState().setValue(BedBlock.FACING, head).setValue(BedBlock.PART, high == 11 ? BedPart.HEAD : BedPart.FOOT)
               : high == 11 ? BARREL : null;
      }
      boolean inner = ax == 10 || az == 10 || ax == 8 || az == 8;
      if (inner && hh <= 4 && high > 13 && low > 2 && low != 15 && low != 16 && low != 9 && pick < 80) {
         return BOOKS;
      }
      if (rho > 21 && rho <= 22.2 && Math.floorMod(x + z, 4) < 2) {
         return hh == 1 ? DESK : hh == 2 && pick < 50 ? candles(pick, false) : null;
      }
      if (hh == 1 && rho > 19.8 && rho <= 21 && Math.floorMod(x + z, 4) == 0) {
         return seat(dir(x, z).getOpposite());
      }
      return null;
   }

   /** Inside the apse: `dz` counts from its own centre. */
   static BlockState apse(int x, int dz, double rho, int level, int hh) {
      int ax = Math.abs(x);
      if (level == 64) {
         if (x == 0 && dz == -10 && hh <= 2) {
            // a loot chest behind the altar
            return hh == 1 ? Blocks.CHEST.defaultBlockState().setValue(net.minecraft.world.level.block.ChestBlock.FACING, Direction.SOUTH) : null;
         }
         // the altar under the great windows, on a step
         if (dz >= -8 && dz <= -4 && ax <= 4) {
            if (hh == 1) {
               return Citadel.POLISHED;
            }
            if (dz >= -7 && dz <= -6 && ax <= 2) {
               return hh == 2 ? Citadel.CARVED : hh == 3 && dz == -6 ? candles(ax + 1, false) : hh == 3 && x == 0 ? Citadel.AMETHYST : null;
            }
            return hh == 2 && ax == 4 && (dz == -8 || dz == -4) ? Citadel.LANTERN : null;
         }
         if (hh == 1 && ax <= 1 && dz > -4) {
            return RUNNER;
         }
         if (ax == 6 && (dz == -4 || dz == 4)) {
            return lamp(hh);
         }
         return x == 0 && dz == 0 ? chandelier(hh, 24, 12) : null;
      }
      if (ax == 7 && Math.abs(dz) == 3 || x == 0 && dz == -9) {
         return lamp(hh);
      }
      return null;
   }


   /** The floor at this height above the ground floor, or null for the plain one. */
   static BlockState floor(int x, int z, double rho, int level) {
      return null;
   }

   static BlockState apseFloor(int x, int dz, double rho, int level) {
      return null;
   }
}
