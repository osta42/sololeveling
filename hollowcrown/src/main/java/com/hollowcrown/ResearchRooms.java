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

/** Inside the east, research wing: rooms, corridors, inner walls. */
final class ResearchRooms {
   static final int WARD = 0, TREATMENT = 1, DINING = 2, RECEPTION = 3, LAB = 4, STORAGE = 5, APOTHECARY = 6, STUDY = 7;
   static final int[][] THEMES = {
         {WARD, TREATMENT, TREATMENT, WARD}, // A: main infirmary ward; advanced treatment; surgery; upper ward
         {TREATMENT, WARD, WARD}, // B: examination and treatment; private recovery suites
         {DINING, WARD}, // C: kitchen and dining; guest rooms
         {RECEPTION, LAB, LAB, STUDY}, // D: reception and registration; alchemy laboratory; study
         {STORAGE, LAB, LAB}, // E: storage and medical supplies; research labs, restricted rooms
         {APOTHECARY, STUDY}}; // F: apothecary; study and archives

   /** The inner walls of a wing: skirting, timber posts in line with the rafters, plaster in the infirmary, worn stone elsewhere. */
   static BlockState partition(Citadel.Block b, int x, int ax, int z, int k, int hh, int tall) {
      int theme = THEMES[b.id() - Citadel.A][k];
      if (hh == tall - 1 || hh == 1) {
         return DESK;
      }
      if (ax > 35 && ax != 54 ? Math.floorMod(ax, 4) == 1 : Math.floorMod(z, 4) == 1) {
         return TIMBER;
      }
      if (theme == WARD || theme == TREATMENT) {
         return PLASTER;
      }
      if (theme == LAB) {
         return Citadel.INNER_DARK;
      }
      int p = Palace.hash(x, hh + k * 16, z) % 100;
      return p < 12 ? WORN : p < 19 ? MOSSY : Citadel.INNER;
   }

   /** Inside a wing's rooms and corridor: `k` is the storey, `tall` its height floor to floor. */
   static BlockState wing(Citadel.Block b, int x, int z, int ax, int k, int hh, int tall) {
      int id = b.id();
      if (ax <= 34) {
         return corridor(b, x, z, ax, k, hh, tall);
      }
      int outer = Math.max(Math.abs(b.x1()), Math.abs(b.x2())) - 2;
      int a1 = 36, a2 = outer;
      boolean deep = id == Citadel.B || id == Citadel.E;
      if (deep) {
         if (ax < 54) {
            a2 = 53;
         } else {
            a1 = 55;
         }
      }
      int z1 = b.z1() + 2, z2 = b.z2() - 2;
      for (int c : CitadelWings.crosses(id)) {
         if (z < c) {
            z2 = c - 1;
            break;
         }
         z1 = c + 1;
      }
      int da = ax - a1, db = a2 - ax, dn = z - z1, ds = z2 - z, mid = (z1 + z2) / 2, depth = a2 - a1 + 1;
      int pick = Palace.hash(x, k * 16 + hh, z) % 100, spot = Palace.hash(x, k, z) % 100;
      int theme = THEMES[id - Citadel.A][k];
      boolean lab = theme == LAB, beam = Math.floorMod(ax, 4) == 1;
      boolean lit = Math.floorMod(ax, 8) == 1 && (dn == 2 || ds == 2);
      // the ceiling: rafters across the room, lanterns hanging under them
      if (hh == tall - 1) {
         return lab && lit ? FROG : beam ? BEAM_Z : (da == 0 || db == 0) && (dn == 0 || ds == 0) && spot < 70 ? COBWEB : null;
      }
      if (hh == tall - 2) {
         if (lit) {
            return lab ? PURPLE : Citadel.HANGING;
         }
         // herbs drying under the rafters
         return beam && (theme == APOTHECARY || theme == DINING) && spot < 45 ? ROOTS : null;
      }
      // the way in stays clear, and so does the way through to a bay
      boolean doorway = da <= 2 && Math.abs(z - mid) <= 3 || deep && a1 == 36 && db <= 2 && Math.abs(z - mid) <= 3;
      if (doorway || deep && a1 == 55 && db <= 1) {
         return null;
      }
      boolean north = dn == 0, south = ds == 0;
      // the hearth: a brick fireplace in the north wall, a mantle with candles, two seats before it
      if (theme != LAB && theme != STORAGE && depth >= 16) {
         int hx = da - 13;
         if (north && Math.abs(hx) <= 2) {
            if (hx == 0) {
               return hh == 1 ? FIRE : hh == 2 ? null : BRICKS;
            }
            if (Math.abs(hx) == 2) {
               return null;
            }
            return hh <= 3 ? BRICKS : hh == 4 ? MANTLE : hh == 5 && spot < 70 ? (spot < 40 ? candles(spot, false) : POTTED[spot % POTTED.length]) : null;
         }
         if (dn == 2 && Math.abs(hx) == 2 && theme != WARD) {
            return hh == 1 ? seat(Direction.SOUTH) : null;
         }
         if (dn == 1 && Math.abs(hx) <= 1 || dn == 2 && Math.abs(hx) <= 1) {
            return hh == 1 && dn == 2 ? RED : null;
         }
         if (dn <= 2 && Math.abs(hx) <= 3) {
            return null;
         }
      }
      if (hh > 6) {
         return null;
      }
      switch (theme) {
         case WARD -> {
            // beds with their heads to the side walls, a barrel and a candle between them, a banner over every other bed
            int row = dn <= 1 ? dn : ds <= 1 ? ds : -1;
            if (row >= 0 && da >= 2) {
               int m = Math.floorMod(da, 3);
               Direction head = dn <= 1 ? Direction.NORTH : Direction.SOUTH;
               if (m == 0) {
                  return hh == 1 ? bed(id, head, row == 0) : hh == 4 && row == 0 && Math.floorMod(da, 6) == 0 ? banner(head.getOpposite(), true) : null;
               }
               if (m == 1 && row == 0) {
                  return hh == 1 ? BARREL : hh == 2 ? (spot < 55 ? candles(spot, false) : spot < 80 ? POTTED[spot % POTTED.length] : null) : null;
               }
               return null;
            }
            if (hh == 1 && Math.abs(z - mid) <= 1 && da >= 1 && db >= 2) {
               return z == mid ? WHITE_RUG : GREY;
            }
            // a washstand at the far end
            if (db == 0 && Math.abs(z - mid) <= 1) {
               return hh == 1 ? (z == mid ? CAULDRON : COUNTER) : hh == 2 && z != mid ? candles(spot, false) : null;
            }
         }
         case TREATMENT -> {
            // treatment beds down the middle under low lamps, a side table at each, basins and jars on one wall, books on the other
            if (z == mid && da >= 3 && db >= 2) {
               int m = Math.floorMod(da, 6);
               if (m <= 1) {
                  return hh == 1 ? Blocks.WHITE_BED.defaultBlockState().setValue(BedBlock.FACING, x > 0 ? Direction.WEST : Direction.EAST).setValue(BedBlock.PART, m == 0 ? BedPart.HEAD : BedPart.FOOT)
                        : null;
               }
               if (m == 3) {
                  return hh == 1 ? TABLE : hh == 2 ? (spot < 50 ? BREWING : candles(spot, false)) : null;
               }
            }
            if (hh == 1 && Math.abs(z - mid) == 1 && da >= 2 && db >= 2) {
               return GREY;
            }
            if (north && da >= 1) {
               int m = Math.floorMod(da, 4);
               if (hh == 1) {
                  return m == 1 ? CAULDRON : m == 3 ? BARREL : COUNTER;
               }
               return hh != 2 ? null : m == 0 ? POTTED[spot % POTTED.length] : m == 2 && spot < 60 ? candles(spot, false) : m == 2 ? BREWING : null;
            }
            if (south && da >= 1 && hh <= 4 && Math.floorMod(ax, 4) != 1) {
               return hh == 4 ? TABLE : pick < 85 ? BOOKS : null;
            }
            if (db == 0 && hh == 1 && dn >= 2 && ds >= 2) {
               return Math.floorMod(dn, 2) == 0 ? BARREL : COUNTER;
            }
         }
         case DINING -> {
            // one long table laid for a meal that never came, benches, the kitchen's ovens and kegs along the walls
            if (da >= 3 && db >= 3) {
               if (z == mid) {
                  int m = Math.floorMod(da, 8);
                  return hh == 1 ? TABLE : hh != 2 ? null : m == 0 ? candles(spot, false) : m == 4 ? CAKE : m == 2 || m == 6 ? POTTED[spot % POTTED.length] : null;
               }
               if (hh == 1 && Math.abs(z - mid) == 1 && Math.floorMod(da, 5) != 2) {
                  return seat(z < mid ? Direction.NORTH : Direction.SOUTH);
               }
               if (hh == 1 && Math.abs(z - mid) == 2) {
                  return RED;
               }
            }
            if (north && da >= 1) {
               int m = Math.floorMod(da, 5);
               if (hh == 1) {
                  return m == 0 ? CAULDRON : m == 1 ? CRAFTING : m == 2 ? SMOKER : m == 3 ? COUNTER : BARREL;
               }
               return hh == 2 && m == 3 ? POTTED[spot % POTTED.length] : hh == 2 && m == 4 && spot < 50 ? BARREL : hh == 4 ? TABLE : hh == 5 && spot < 40 ? POTTED[spot % POTTED.length] : null;
            }
            if (south && da >= 1 && hh <= 2 && Math.floorMod(da, 4) != 3) {
               return hh == 1 || spot < 55 ? BARREL.setValue(BarrelBlock.FACING, Direction.NORTH) : null;
            }
            if (db == 0 && hh <= 2 && dn >= 2 && ds >= 2) {
               return spot < 60 ? HAY : hh == 1 ? COMPOSTER : null;
            }
         }
         case RECEPTION -> {
            // a long desk across the room with the ledger on it, benches for those who wait, the registers behind
            if (da == 8 && dn >= 2 && ds >= 2) {
               return hh == 1 ? DESK : hh != 2 ? null : z == mid ? lectern(x > 0 ? Direction.WEST : Direction.EAST) : Math.floorMod(dn, 3) == 0 ? candles(spot, false) : null;
            }
            if ((north || south) && da >= 1 && da <= 6 && hh == 1) {
               return seat(north ? Direction.NORTH : Direction.SOUTH);
            }
            if (south && da >= 11 && hh <= 5 && Math.floorMod(ax, 4) != 1) {
               return hh == 5 ? TABLE : pick < 85 ? BOOKS : null;
            }
            if (north && da >= 17 && hh <= 4 && pick < 85) {
               return BOOKS;
            }
            if (db == 0 && dn >= 2 && ds >= 2) {
               return hh == 1 ? (Math.floorMod(dn, 2) == 0 ? BARREL : DESK) : hh == 2 && Math.floorMod(dn, 2) == 1 ? candles(spot, false) : null;
            }
            if (hh == 1 && Math.abs(z - mid) <= 1 && da < 8) {
               return z == mid ? RUNNER : BLACK_RUG;
            }
         }
         case LAB -> {
            // work tables crowded with stills, crystals and purple candles; glowing vats on one wall; an enchanter's table at the end
            boolean bench = (z == mid - 2 || z == mid + 2) && da >= 3 && db >= 5 && Math.floorMod(da, 6) <= 2;
            if (bench) {
               return hh == 1 ? TABLE : hh != 2 ? null : spot < 25 ? CLUSTER : spot < 50 ? candles(spot, true) : spot < 72 ? BREWING : spot < 85 ? POTTED[spot % POTTED.length] : null;
            }
            if (db >= 1 && db <= 3 && Math.abs(z - mid) <= 1) {
               if (db == 2 && z == mid) {
                  return hh == 1 ? ENCHANTING : null;
               }
               return hh == 1 ? RUNNER : null;
            }
            if (db == 0 && Math.abs(z - mid) <= 2) {
               return hh <= 3 ? BOOKS : hh == 4 ? TABLE : hh == 5 && z == mid ? CLUSTER : null;
            }
            if (north && da >= 1) {
               if (Math.floorMod(ax, 4) == 3) {
                  return hh == 1 ? CRYING : hh == 2 ? PURPLE : hh == 3 ? PURPLE : hh == 4 ? Citadel.AMETHYST : null;
               }
               return hh <= 3 && pick < 80 ? BOOKS : hh == 4 ? TABLE : null;
            }
            if (south && da >= 1) {
               int m = Math.floorMod(da, 4);
               if (hh == 1) {
                  return m == 0 ? CAULDRON : m == 1 ? COUNTER : m == 2 ? BARREL : EMPTY_CAULDRON;
               }
               return hh == 2 && m == 1 ? (spot < 40 ? CLUSTER : spot < 70 ? BREWING : candles(spot, true)) : hh == 4 ? TABLE : hh == 5 && spot < 35 ? candles(spot, true) : null;
            }
         }
         case STORAGE -> {
            // barrels and crates stacked in rows with aisles between, sacks of straw at the end
            if (Math.floorMod(dn, 4) <= 1 && da >= 3 && db >= 2) {
               int stack = Palace.hash(x, k + 40, z) % 4;
               if (hh <= stack) {
                  return spot < 45 ? BARREL.setValue(BarrelBlock.FACING, spot < 20 ? Direction.UP : spot < 32 ? Direction.NORTH : Direction.SOUTH) : spot < 65 ? COUNTER : spot < 80 ? LOG
                        : spot < 90 ? COMPOSTER : Citadel.DARK_PLANKS;
               }
               return hh == stack + 1 && stack > 0 ? (spot < 8 ? COBWEB : spot < 14 ? Citadel.LANTERN : null) : null;
            }
            if (db == 0 && hh <= 2) {
               return spot < 70 ? HAY : null;
            }
         }
         case APOTHECARY -> {
            // counters of potted herbs and stills, a shelf of more above, basins in the middle
            if ((north || south) && da >= 1) {
               if (hh == 1) {
                  return Math.floorMod(da, 5) == 4 ? BARREL : COUNTER;
               }
               return hh == 2 ? (spot < 60 ? POTTED[spot % POTTED.length] : spot < 78 ? BREWING : candles(spot, false)) : hh == 4 ? TABLE : hh == 5 && spot % 3 == 0 ? POTTED[(spot + 3) % POTTED.length] : null;
            }
            if (z == mid && da >= 4 && db >= 3) {
               int m = Math.floorMod(da, 4);
               return hh == 1 ? (m == 0 ? CAULDRON : m == 1 ? TABLE : m == 2 ? COMPOSTER : null) : hh == 2 && m == 1 ? candles(spot, false) : null;
            }
            if (hh == 1 && Math.abs(z - mid) == 1 && da >= 3 && db >= 2) {
               return GREY;
            }
         }
         default -> {
            // the study and archives: stacks of books across the far half, a reading corner by the hearth, a desk under the window
            if (Math.floorMod(dn, 3) == 1 && da >= 18 && db >= 3 && hh <= 5) {
               return hh == 5 ? TABLE : pick < 90 ? BOOKS : null;
            }
            if (da >= 5 && da <= 9 && Math.abs(z - mid) <= 1) {
               if (z == mid && da >= 6 && da <= 8) {
                  return hh == 1 ? TABLE : hh == 2 ? (da == 7 ? lectern(Direction.SOUTH) : candles(spot, false)) : null;
               }
               return hh == 1 ? RUNNER : null;
            }
            if (hh == 1 && da >= 6 && da <= 8 && Math.abs(z - mid) == 2) {
               return seat(z < mid ? Direction.NORTH : Direction.SOUTH);
            }
            if (db == 0 && dn >= 1 && ds >= 1) {
               return hh == 1 ? (Math.floorMod(dn, 3) == 0 ? CARTOGRAPHY : DESK) : hh == 2 && Math.floorMod(dn, 3) == 1 ? candles(spot, false) : null;
            }
            if (south && da >= 1 && da <= 16 && hh <= 4 && Math.floorMod(ax, 4) != 1 && pick < 88) {
               return BOOKS;
            }
         }
      }
      return null;
   }

   /** A wing's corridor: rafters, lanterns under them, a runner, banners on the inner wall, benches and potted herbs under the windows. */
   static BlockState corridor(Citadel.Block b, int x, int z, int ax, int k, int hh, int tall) {
      int id = b.id();
      boolean stairs = (id == Citadel.A || id == Citadel.D) && (CitadelWings.flight(id, 30, z, k) > 0 || CitadelWings.flight(id, 33, z, k) > 0
            || k > 0 && (CitadelWings.flight(id, 30, z, k - 1) > 0 || CitadelWings.flight(id, 33, z, k - 1) > 0));
      boolean ends = z <= b.z1() + 1 || z >= b.z2() - 1;
      if (stairs || ends) {
         return ax == 32 && hh == 1 && !stairs ? RUNNER : null;
      }
      if (hh == tall - 1) {
         return Math.floorMod(z, 5) == 0 ? BEAM_X : null;
      }
      if (hh == tall - 2) {
         return ax == 32 && Math.floorMod(z, 5) == 0 ? Citadel.HANGING : null;
      }
      if (ax == 34 && hh == 5 && Math.floorMod(z, 10) == (id == Citadel.FF ? 0 : 5)) {
         return banner(x > 0 ? Direction.WEST : Direction.EAST, false);
      }
      if (ax == 30 && id != Citadel.A && id != Citadel.D && z > b.z1() + 3 && z < b.z2() - 3 && Math.abs(z - 62) > 3) {
         int m = Math.floorMod(z, 7);
         return hh != 1 ? null : m == 2 || m == 3 ? seat(x > 0 ? Direction.WEST : Direction.EAST) : m == 5 ? POTTED[Palace.hash(x, k, z) % POTTED.length] : null;
      }
      return hh == 1 && ax == 32 ? RUNNER : hh == 1 && (ax == 31 || ax == 33) ? BLACK_RUG : null;
   }


   /** The floor of storey k, or null for the plain one. */
   static BlockState floor(Citadel.Block b, int x, int z, int ax, int k) {
      return null;
   }

   /** The round turret at 64, 80: storey k, hh blocks above its floor (0: the floor), or null. */
   static BlockState turret(int dx, int dz, double d, double wall, int k, int hh) {
      return null;
   }
}
