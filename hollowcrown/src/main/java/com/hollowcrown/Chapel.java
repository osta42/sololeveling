package com.hollowcrown;

import static com.hollowcrown.Citadel.*;
import static com.hollowcrown.Crag.*;
import static com.hollowcrown.CastleMeadow.*;
import static com.hollowcrown.CitadelTowers.*;
import static com.hollowcrown.CitadelKeep.*;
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

/** The chapel's eight-sided end behind the keep, seen from outside: walls, windows, buttresses, roof. */
final class Chapel {
   private static final Masonry.Style STYLE = Masonry.CHAPEL, QUIET = STYLE.quiet();
   /** The lowest and highest rows of its five windows, one over the other: two tall ones, two small ones, and the chapel's own. */
   private static final int[][] LIGHTS = {{3, 20}, {27, 44}, {51, 53}, {59, 61}, {67, 84}};
   private static final int EAVE = 88;

   /** The apse: the chapel's eight-sided end behind the keep, with a tall window in each outer face. */
   static void apse(ChunkAccess chunk, int x, int z, double rho) {
      int dz = z + 34, lat = lateral(x, dz);
      BlockState laid = CitadelRooms.apseFloor(x, dz, rho, 0);
      set(chunk, x, F, z, laid != null ? laid : (x + z & 1) == 0 ? POLISHED : TILE);
      int eave = EAVE, cover = rho > 13 ? cover(x, z) : 0;
      Masonry.Spot foot = Masonry.eight(x, dz, 0, 14);
      for (int h = 1; h <= eave; h++) {
         int level = 0, next = eave;
         for (int k : KEEP) {
            if (k < h && k <= 64) {
               level = k;
            } else if (k >= h && k <= 64) {
               next = k;
               break;
            }
         }
         BlockState state = null;
         if (rho > 12) {
            int off = lat >= 100 ? lat - 100 : lat;
            boolean window = off <= 1 && h >= level + 3 && h <= Math.min(next - 3, level + 20) && dz < 6;
            BlockState piece = foot.out() == 0 && (cover == 0 || h > cover) ? face(foot.at(h), dz < 6) : null;
            if (window) {
               // only the window's own tracery may stand in its opening
               state = rho <= 13 ? stained(x, F + h, z) : piece != null && foot.flat() ? piece : AIR;
            } else if (foot.out() == 0 && (cover == 0 || h > cover)) {
               state = piece != null ? piece : Masonry.body(STYLE, x, F + h, z, h, eave);
            } else {
               state = stone(x, F + h, z, 0);
            }
         } else if (h == next) {
            laid = CitadelRooms.apseFloor(x, dz, rho, next);
            state = laid != null ? laid : next == 64 ? ((x + z & 1) == 0 ? POLISHED : TILE) : DARK_PLANKS;
         } else {
            state = CitadelRooms.apse(x, dz, rho, level, h - level);
         }
         if (state != null) {
            set(chunk, x, F + h, z, state);
         }
      }
      double rise = (15.5 - rho) * 1.7;
      int top = F + eave + (int) Math.round(rise);
      boolean rib = rho > 2 && hip(x, dz, rho);
      for (int y = Math.max(F + eave + 1, top - 2); y <= top; y++) {
         set(chunk, x, y, z, rib ? Masonry.SMOOTH.full() : Masonry.tiles(x, y, z, y - F - eave));
      }
      if (rib) {
         set(chunk, x, top + 1, z, Masonry.FINE.full());
         if (rho < 13 && (int) rho % 3 == 0) {
            set(chunk, x, top + 2, z, Masonry.FINE.wall());
         }
      }
      if (rho < 0.8) {
         set(chunk, x, top + 1, z, AMETHYST);
         set(chunk, x, top + 2, z, ROD);
      }
   }

   /** How high the keep, or what else touches the apse, stands against a wall column of it: below that the wall stays plain. */
   private static int cover(int x, int z) {
      int high = 0;
      for (Direction way : Direction.Plane.HORIZONTAL) {
         int nx = x + way.getStepX(), nz = z + way.getStepZ();
         if (rho(nx, nz) <= 27 || rho(nx, nz + 34) > 14) {
            high = Math.max(high, stands(nx, nz));
         }
      }
      return high;
   }

   /**
    * A side of the apse, in its face and one block out: a pale traceried window in each storey between two dark blind
    * lancets, courses at the floors, a cornice on small arches. `lit` false where a side has no windows.
    */
   private static BlockState face(Masonry.Spot s, boolean lit) {
      boolean flat = s.flat();
      if (lit) {
         if (s.out() == 1 && s.h() >= 49 && s.h() <= 63) {
            // the two small storeys: one level sill and one level drip stone each, wide enough to tie to the wall
            return s.side() > (flat ? 2 : 1) ? null : s.h() == 50 || s.h() == 58 ? Masonry.shelf(s, STYLE.band()) : s.h() == 54 || s.h() == 62 ? STYLE.band().slab() : null;
         }
         for (int[] r : LIGHTS) {
            if (s.h() >= r[0] - 2 && s.h() <= r[1] + 4) {
               BlockState window = Masonry.window(s, flat ? new Masonry.Bay(-1, 3, r[0], r[1]) : new Masonry.Bay(0, 1, r[0], r[1]), STYLE, r[1] - r[0] > 5 ? 1 : 0);
               if (window != null) {
                  return window;
               }
            }
         }
      }
      BlockState course = Masonry.first(Masonry.cornice(s, EAVE, 1, STYLE), Masonry.course(s, 24, STYLE.band(), false), Masonry.course(s, 48, STYLE.band(), false),
            Masonry.course(s, 64, STYLE.band(), true), Masonry.plinth(s, 4, 1));
      if (course != null || s.out() != 0) {
         return course;
      }
      // the blind lancets beside the windows; the two small storeys share one pair
      int[][] rows = {{5, 19}, {28, 43}, {51, 61}, {68, 82}};
      for (int[] r : rows) {
         if (s.h() >= r[0] - 1 && s.h() <= r[1] + 1) {
            int side = s.u() < 0 ? -1 : 1;
            Masonry.Bay bay = flat ? new Masonry.Bay(side < 0 ? -4 : 3, 2, r[0], r[1]) : new Masonry.Bay(2 * side, 1, r[0], r[1]);
            BlockState panel = s.side() < (flat ? 3 : 2) ? null : Masonry.panel(s, bay, QUIET, 1);
            if (panel != null) {
               return panel;
            }
         }
      }
      return null;
   }

   /**
    * The buttress at a corner of the apse, in three stages: a broad foot two blocks out under a gablet and a small pinnacle,
    * a middle stage up to the chapel's floor, and a slim one that ends in a tall pinnacle over the eaves.
    */
   private static BlockState pier(int x, int dz, int h, Masonry.Spot s) {
      boolean flat = s.flat(), core = hip(x, dz, rho(x, dz));
      if (s.side() < (flat ? 5 : 3) || s.out() < 1 || s.out() > 2) {
         return null;
      }
      if (s.out() == 2) {
         if (!core) {
            // its cheeks stop at the first floor
            return s.side() < (flat ? 6 : 4) || h > 24 ? null : h == 24 ? Masonry.lean(s, STYLE.band()) : h == 23 ? STYLE.band().full() : wall(x, dz, h);
         }
         return h > 52 ? null : h >= 46 ? h == 52 ? STYLE.band().wall() : Masonry.pinnacle(h - 45, 7, STYLE) : h == 45 || h == 24 ? STYLE.band().full() : h == 38 ? Masonry.SMOOTH.full() : wall(x, dz, h);
      }
      if (!core) {
         return h > 66 ? null : h == 66 ? STYLE.band().slab() : h == 65 || h == 48 || h == 24 ? STYLE.band().full() : wall(x, dz, h);
      }
      return h > 93 ? null : h > 84 ? Masonry.pinnacle(h - 84, 9, STYLE) : h == 84 || h == 65 || h == 48 || h == 24 ? STYLE.band().full() : h == 74 ? STYLE.carved() : wall(x, dz, h);
   }

   private static BlockState wall(int x, int dz, int h) {
      return Masonry.body(STYLE, x, F + h, dz - 34, h, EAVE);
   }

   /** What stands out from the apse over the ground and the roofs beside it: laid last, only into air. */
   static void against(ChunkAccess chunk, int x, int z) {
      int dz = z + 34;
      Masonry.Spot s = Masonry.eight(x, dz, 0, 14);
      if (s.out() < 1 || s.out() > 2 || rho(x, z) <= 27 || built(x, z) && stands(x, z) > 92) {
         return;
      }
      for (int h = built(x, z) ? roofTop(chunk, x, z, 94) : 0; h <= 93; h++) {
         BlockState piece = pier(x, dz, h, s);
         if (piece == null) {
            piece = face(s.at(h), dz < 6);
         }
         if (piece != null && !piece.isAir()) {
            lay(chunk, x, h, z, piece);
         }
      }
   }

   /** The columns the ground's builder (Crag) leaves to the buttresses. */
   static void buttress(ChunkAccess chunk, int x, int z, double ap) {
      int dz = z + 34;
      Masonry.Spot s = Masonry.eight(x, dz, 0, 14);
      for (int h = 0; h <= 93; h++) {
         BlockState piece = pier(x, dz, h, s);
         if (piece != null) {
            set(chunk, x, F + h, z, piece);
         }
      }
   }
}
