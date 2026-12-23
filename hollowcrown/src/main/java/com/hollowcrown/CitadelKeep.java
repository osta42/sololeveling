package com.hollowcrown;

import static com.hollowcrown.Citadel.*;
import static com.hollowcrown.Crag.*;
import static com.hollowcrown.CastleMeadow.*;
import static com.hollowcrown.CitadelTowers.*;
import static com.hollowcrown.Chapel.*;
import static com.hollowcrown.CitadelWings.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkAccess;

/** The keep's shell: walls, windows, clock, tiers and great spire. What is in its rooms is KeepRooms. */
final class CitadelKeep {
   /** The step of the grand stair at a column (1 at its foot to 24 at the library's floor), or 0 where it is not. */
   static int grandStair(int x, int z) {
      int ax = Math.abs(x);
      return ax >= 6 && ax <= 11 && z >= 19 && z <= 42 ? 43 - z : 0;
   }

   /** The height up to which the keep's wall is open at a column, because one of its arms joins it there. */
   static int armOpen(int x, int z) {
      int ax = Math.abs(x), az = Math.abs(z);
      if (ax <= 11 && z >= 20) {
         return 46;
      }
      if (ax >= 20 && az <= 9) {
         return 70;
      }
      return rho(x, z + 34) <= 12 ? 86 : 0;
   }

   static boolean keepPillar(int x, int z) {
      int ax = Math.abs(x), az = Math.abs(z);
      return Math.hypot(ax - 18, az - 7) <= 1.5 || Math.hypot(ax - 7, az - 18) <= 1.5;
   }

   /** How far along its face a column of an eight-sided wall is from the face's middle; the diagonal faces count from their own middle. */
   static int lateral(int x, int z) {
      int ax = Math.abs(x), az = Math.abs(z);
      return ax + az > 1.4143 * Math.max(ax, az) - 0.5 && Math.abs(ax - az) < Math.min(ax, az) ? 100 + Math.abs(ax - az) : Math.min(ax, az);
   }

   static void keep(ChunkAccess chunk, int x, int z, double rho) {
      int stair = grandStair(x, z), open = armOpen(x, z), lat = lateral(x, z);
      boolean pillar = keepPillar(x, z);
      double hole = Math.hypot(x, z + 6);
      boolean southFace = z > 0 && lat < 100 && Math.abs(z) > Math.abs(x) && Math.abs(x) <= 7;
      set(chunk, x, F, z, rho < 6 ? ((x + z & 1) == 0 ? POLISHED : TILE) : (int) rho % 6 == 5 ? TRIM : ((int) rho / 2 + lat) % 2 == 0 ? POLISHED : TILE);
      BlockState ground = KeepRooms.floor(x, z, rho, 0);
      if (ground != null) {
         set(chunk, x, F, z, ground);
      }
      if (x == 0 && z == Lift.HALL_Z) {
         // the hidden lift: one carved stone in the hall's floor (see Lift)
         set(chunk, x, F, z, CARVED);
      }
      if (rho <= 11) {
         KeepVault.vault(chunk, x, z, rho);
      }
      for (int h = 1; h <= TIER3; h++) {
         int radius = h <= TIER1 ? 27 : h <= TIER2 ? 19 : 12;
         if (rho > radius) {
            break;
         }
         int level = 0, next = TIER3;
         for (int k : KEEP) {
            if (k < h) {
               level = k;
            } else {
               next = k;
               break;
            }
         }
         int hh = h - level;
         boolean outer = rho > radius - 1;
         BlockState state = null;
         if (stair > 0 && h < 48) {
            // the grand stair runs on through the keep's own wall
            state = h < stair ? stone(x, F + h, z, 0) : h == stair ? STEP.setValue(StairBlock.FACING, Direction.NORTH) : AIR;
         } else if (rho > radius - 2) {
            boolean diagonal = lat >= 100;
            int off = diagonal ? lat - 100 : lat;
            boolean bay = h <= TIER1 ? (diagonal ? off == 11 || off == 12 : off <= 1 || off == 6 || off == 7)
                  : h <= TIER2 ? (diagonal ? off == 6 || off == 7 : off <= 1 || off == 5 || off == 6) : off <= 1;
            int sill = level + 3, head = Math.min(next - 3, level + 16);
            double dial = Math.hypot(x, h - 108);
            boolean clock = southFace && h > TIER1 && h <= TIER2;
            bay &= !clock;
            boolean turretDoor = diagonal && off <= 1 && level == 96 && hh >= 1 && hh <= 3;
            if (h < open) {
               state = h == next ? POLISHED : AIR;
            } else if (turretDoor) {
               state = AIR;
            } else if (clock && outer && dial <= 5.6) {
               // the clock: a pale face in an amethyst ring, its hands at a quarter past twelve
               state = dial > 4.5 ? AMETHYST : x == 0 && h >= 108 && h <= 112 || h == 108 && x >= 0 && x <= 3 ? POLISHED : CALCITE;
            } else if (bay && h >= sill && h <= head && h != level) {
               boolean belfry = level == 120;
               state = outer || belfry ? AIR : stained(x, F + h, z); // the glass sits one block back
            } else {
               state = outer && (h == TIER1 || h == TIER2 || h == TIER3) ? TRIM : outer && (h == TIER3 - 3 || h == TIER1 - 4) ? AMETHYST : stone(x, F + h, z, 0);
            }
         } else if (stair > 0 && h < 48) {
            state = h < stair ? stone(x, F + h, z, 0) : h == stair ? STEP.setValue(StairBlock.FACING, Direction.NORTH) : null;
         } else if (pillar && h <= TIER1) {
            state = h == level + 1 || h == next - 1 ? CARVED : PILLAR;
         } else if (h <= TIER1 && h >= 77 && rho > 17) {
            state = stone(x, F + h, z, 0);
         } else if (h == next) {
            boolean stairWell = next == 24 && Math.abs(x) >= 6 && Math.abs(x) <= 11 && z >= 19;
            boolean spiralWell = (next == 120 || next == 136) && hole <= 3.6 && rho <= 10;
            state = stairWell || spiralWell ? null : next == 96 || next == 64 ? ((int) rho % 5 == 4 ? TRIM : (x + z & 1) == 0 ? POLISHED : TILE) : DARK_PLANKS;
            if (state != null) {
               BlockState laid = KeepRooms.floor(x, z, rho, next);
               state = laid != null ? laid : state;
            }
         } else if (level >= 96 && level < 136 && hole <= 3.6 && rho <= 10) {
            state = null;
         } else if (level == 96 && hole <= 4.7) {
            // the stair to the bell chamber climbs inside a drum behind the throne; its door is on the far side
            state = z + 6 < -3 && Math.abs(x) <= 1 && hh <= 3 ? null : hh % 8 == 0 ? AMETHYST : stone(x, F + h, z, 0);
         } else {
            state = CitadelRooms.keep(x, z, rho, level, next, hh);
         }
         if (state != null) {
            set(chunk, x, F + h, z, state);
         }
      }
      // the stair behind the throne, up to the bell chamber and the observation room
      if (hole <= 3.6 && rho <= 10) {
         spiral(chunk, x, z, x, z + 6, hole, -Math.PI / 2, 8, 96, 136, 3.6);
      }
      // the roofs over each step in, and the great spire
      boolean diag = lat >= 100, corner = hip(x, z, rho);
      int across = diag ? lat - 100 : lat;
      if (rho > 19 && rho <= 27) {
         shoulder(chunk, x, z, TIER1 + (27 - rho) * 1.5);
         if (rho <= 20.2) {
            boolean bay = !southFace && (diag ? across == 6 || across == 7 : across <= 1 || across == 5 || across == 6);
            skin(chunk, x, z, (int) Math.floor(TIER1 + (27 - rho) * 1.5) + 2, TIER2, corner || !diag && across == 3 && !southFace, bay, 99, 112);
            if (corner) {
               for (int h = 1; h <= 7; h++) {
                  set(chunk, x, F + TIER2 + h, z, h == 7 ? AMETHYST : h == 1 ? CARVED : PILLAR);
               }
            }
         }
      } else if (rho > 12 && rho <= 19) {
         shoulder(chunk, x, z, TIER2 + (19 - rho) * 1.5);
         if (rho <= 13.2) {
            skin(chunk, x, z, (int) Math.floor(TIER2 + (19 - rho) * 1.5) + 2, TIER3, corner, across <= 1, 139, 149);
         }
         if (Math.abs(rho - 18.5) < 0.6 && lat == 0) {
            for (int h = 1; h <= 9; h++) {
               set(chunk, x, F + TIER2 + h, z, h == 9 ? AMETHYST : PILLAR);
            }
         }
      }
      if (rho <= 14.5) {
         // the great spire flares out at its foot, has a raised rib up each edge and a gabled window on four sides
         double u = 14.5 - rho;
         double rise = u <= 2.5 ? u * 1.2 : 3 + (12 - rho) * 3.8 + Math.pow((12 - rho) / 12, 2) * 14;
         int top = F + TIER3 + (int) Math.round(rise);
         if (corner && rho > 2) {
            set(chunk, x, top + 1, z, POLISHED);
         }
         lucarne(chunk, x, z, Math.min(Math.abs(x), Math.abs(z)), 14 - Math.max(Math.abs(x), Math.abs(z)), F + TIER3, top);
         for (int y = Math.max(F + TIER3 + 1, top - 5); y <= top; y++) {
            set(chunk, x, y, z, rho > 12 && y == F + TIER3 + 1 ? AMETHYST : CONE);
         }
         // a pinnacle on each of the lantern's eight corners
         if (rho > 12 && rho <= 13.2 && corner) {
            for (int h = 1; h <= 12; h++) {
               set(chunk, x, F + TIER3 + h, z, h == 12 ? AMETHYST : PILLAR);
            }
         }
         if (rho < 0.8) {
            for (int h = 1; h <= 5; h++) {
               set(chunk, x, top + h, z, h == 5 ? ROD : AMETHYST);
            }
         }
      }
   }

   /** One column of the skin outside an upper tier's wall: piers, a sill and a hood at each window, a cornice on corbels. */
   static void skin(ChunkAccess chunk, int x, int z, int from, int to, boolean pier, boolean bay, int sill, int head) {
      for (int h = from; h <= to; h++) {
         BlockState state = h == to ? TRIM : h == to - 1 && (x + z & 1) == 0 ? CARVED : pier ? stone(x, F + h, z, h > to - 6 ? 0.7 : 0)
               : bay && h == sill - 1 ? SLAB_TOP : bay && h == head + 1 ? SLAB : null;
         if (state != null) {
            set(chunk, x, F + h, z, state);
         }
      }
   }

   static void shoulder(ChunkAccess chunk, int x, int z, double height) {
      int top = F + (int) Math.floor(height);
      set(chunk, x, top, z, ROOF);
      set(chunk, x, top + 1, z, height - Math.floor(height) >= 0.5 ? ROOF : ROOF_SLAB);
   }

}
