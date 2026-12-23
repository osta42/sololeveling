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

/** Inside the rooms behind the keep, the bays, the transepts and the stair hall. */
final class RearRooms {
   /** Inside the gatehouse, the south range, the rooms behind the keep, the transepts and the stair hall. */
   static BlockState hall(Citadel.Block b, int x, int z, int k, int level, int hh, int tall) {
      int id = b.id(), ax = Math.abs(x), spot = Palace.hash(x, k + 7, z) % 100;
      int dn = z - b.z1() - 2, ds = b.z2() - 2 - z, dw = x - b.x1() - 2, de = b.x2() - 2 - x;
      if (hh == tall - 1 && (dn == 0 || ds == 0) && (dw == 0 || de == 0) && spot < 70) {
         return COBWEB;
      }
      if (tall >= 14) {
         // the stair hall and the transepts: chandeliers, standing lamps, banners
         if (id == Citadel.NARTHEX) {
            if (hh == 1 && ax <= 1 && level == 0) {
               return RUNNER;
            }
            if (hh == 1 && ax == 2 && level == 0) {
               return BLACK_RUG;
            }
            if (ax == 4 && Math.floorMod(z, 5) == 0 && level == 0) {
               return lamp(hh);
            }
            if (ax == 5 && hh == 8 && level == 0 && Math.floorMod(z, 6) == 3) {
               return banner(x > 0 ? Direction.WEST : Direction.EAST, false);
            }
            return x == 0 && (z == 30 || z == 38) ? chandelier(hh, tall, level == 0 ? 14 : 10) : null;
         }
         if (ax >= 26 && ax <= 38 && (ax - 26) % 6 == 0 && Math.abs(z) == 6) {
            return lamp(hh);
         }
         if (level == 24 && Math.abs(z) == 8 && ax >= 26 && ax <= 39 && hh <= 6) {
            return BOOKS;
         }
         if (level == 0 && hh == 1 && z == 0 && ax >= 24 && ax <= 39) {
            return RUNNER;
         }
         return z == 0 && (ax == 28 || ax == 36) ? chandelier(hh, tall, 12) : null;
      }
      if (hh == tall - 1) {
         return Math.floorMod(x, 4) == 1 ? BEAM_Z : null;
      }
      if (hh == tall - 2 && Math.floorMod(x, 8) == 1 && Math.floorMod(z, 6) == 3) {
         return Citadel.HANGING;
      }
      boolean road = (id == Citadel.GATE || id == Citadel.RANGE) && k == 0 && ax <= 4;
      if (road || hh > 5) {
         return null;
      }
      if (id == Citadel.GATE || id == Citadel.RANGE) {
         if (k == 0) {
            // guard room and armoury: anvils, a grindstone and benches along the back wall, a table by the road, kegs
            if (dn == 0 && ax >= 6) {
               int m = Math.floorMod(ax, 5);
               return hh != 1 ? null : m == 0 ? ANVIL : m == 1 ? SMITHING : m == 2 ? GRINDSTONE : m == 3 ? FLETCHING : BARREL;
            }
            if (ds == 1 && ax >= 8 && ax <= 22 && Math.floorMod(ax, 6) <= 2) {
               return hh == 1 ? TABLE : hh == 2 && Math.floorMod(ax, 6) == 1 ? candles(spot, false) : null;
            }
            if (ds == 0 && ax >= 8 && ax <= 22 && Math.floorMod(ax, 6) <= 2 && hh == 1) {
               return seat(Direction.SOUTH);
            }
            return null;
         }
         // barracks: beds down both sides, a barrel at each
         int row = dn <= 1 ? dn : ds <= 1 ? ds : -1;
         if (row >= 0 && Math.min(dw, de) >= 1) {
            int m = Math.floorMod(x, 3);
            Direction head = dn <= 1 ? Direction.NORTH : Direction.SOUTH;
            return hh != 1 ? null : m == 0 ? Blocks.GRAY_BED.defaultBlockState().setValue(BedBlock.FACING, head).setValue(BedBlock.PART, row == 0 ? BedPart.HEAD : BedPart.FOOT)
                  : m == 1 && row == 0 ? BARREL : null;
         }
         return hh == 1 && dn == ds ? GREY : null;
      }
      if (id == Citadel.BAY_W || id == Citadel.BAY_E) {
         return hh == 1 && Math.floorMod(z, 3) == 0 && ax >= 77 ? seat(x > 0 ? Direction.EAST : Direction.WEST) : null;
      }
      // the rooms behind the keep (offices, archives, the physicians' own rooms): shelves, a desk with a ledger, a seat, a rug
      if ((dn == 0 || de == 0 && x > 0 || dw == 0 && x < 0) && hh <= 4 && spot < 80 && Math.floorMod(x + z, 7) != 0) {
         return BOOKS;
      }
      if (dn >= 6 && dn <= 7 && ax >= 36 && ax <= 42) {
         if (dn == 6) {
            return hh == 1 ? DESK : hh == 2 ? (ax == 39 ? lectern(Direction.SOUTH) : ax % 2 == 0 ? candles(spot, false) : null) : null;
         }
         return hh == 1 && ax % 3 == 0 ? seat(Direction.SOUTH) : null;
      }
      if (hh == 1 && dn >= 9 && dn <= 13 && ax >= 35 && ax <= 43) {
         return dn == 9 || dn == 13 || ax == 35 || ax == 43 ? BLACK_RUG : RUNNER;
      }
      return null;
   }


   /** The floor of storey k, or null for the plain one. */
   static BlockState floor(Citadel.Block b, int x, int z, int ax, int k) {
      return null;
   }
}
