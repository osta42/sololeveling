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
      BlockState laid = CitadelRooms.keepFloor(x, z, rho, 0);
      set(chunk, x, F, z, laid != null ? laid : rho < 6 ? ((x + z & 1) == 0 ? POLISHED : TILE) : (int) rho % 6 == 5 ? TRIM : ((int) rho / 2 + lat) % 2 == 0 ? POLISHED : TILE);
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
            boolean clock = southFace && h > TIER1 && h <= TIER2;
            bay &= !clock;
            boolean turretDoor = diagonal && off <= 1 && level == 96 && hh >= 1 && hh <= 3;
            if (h < open) {
               state = h == next || (h == 32 || h == 40) && Math.abs(x) >= 20 && Math.abs(z) <= 9 ? POLISHED : AIR; // the library arms' galleries run on into the keep's
            } else if (turretDoor) {
               state = AIR;
            } else if (outer) {
               state = dress(x, z, h, radius, bay && h >= sill && h <= head && h != level); // the face; the glass sits one block back
            } else if (bay && h >= sill && h <= head && h != level) {
               state = level == 120 ? AIR : stained(x, F + h, z);
            } else {
               state = stone(x, F + h, z, 0); // the room's own side of the wall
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
            laid = CitadelRooms.keepFloor(x, z, rho, next);
            state = stairWell || spiralWell ? null : laid != null ? laid : next == 96 || next == 64 ? ((int) rho % 5 == 4 ? TRIM : (x + z & 1) == 0 ? POLISHED : TILE) : DARK_PLANKS;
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
      boolean corner = hip(x, z, rho);
      if (rho > 19 && rho <= 27) {
         shoulder(chunk, x, z, TIER1 + (27 - rho) * 1.5, corner);
         if (rho <= 22) {
            stand(chunk, x, z, 19, (int) Math.floor(TIER1 + (27 - rho) * 1.5) + 2, TIER2);
         }
         if (rho <= 20.2 && corner) {
            for (int h = 1; h <= 7; h++) {
               set(chunk, x, F + TIER2 + h, z, Masonry.pinnacle(h, 7, Masonry.KEEP));
            }
         }
      } else if (rho > 12 && rho <= 19) {
         shoulder(chunk, x, z, TIER2 + (19 - rho) * 1.5, corner);
         if (rho <= 15) {
            stand(chunk, x, z, 12, (int) Math.floor(TIER2 + (19 - rho) * 1.5) + 2, TIER3);
         }
         if (Math.abs(rho - 18.5) < 0.6 && lat == 0) {
            for (int h = 1; h <= 9; h++) {
               set(chunk, x, F + TIER2 + h, z, Masonry.pinnacle(h, 9, Masonry.KEEP));
            }
         }
      }
      if (rho <= 14.5) {
         greatSpire(chunk, x, z, rho, corner);
      }
   }

   /** The great spire: flared at its foot, a crocketed rib up each edge, a gabled window on four sides, belts of lozenges. */
   private static void greatSpire(ChunkAccess chunk, int x, int z, double rho, boolean corner) {
      double u = 14.5 - rho;
      double rise = u <= 2.5 ? u * 1.2 : 3 + (12 - rho) * 3.8 + Math.pow((12 - rho) / 12, 2) * 14;
      int top = F + TIER3 + (int) Math.round(rise);
      Masonry.Spot side = Masonry.eight(x, z, 0, 12);
      if (corner && rho > 2) {
         set(chunk, x, top + 1, z, Masonry.SMOOTH.full());
         if (rho <= 12 && ((int) rho) % 2 == 0) {
            set(chunk, x, top + 2, z, Masonry.KEEP.shaft().wall());
         }
      }
      lucarne(chunk, x, z, Math.min(Math.abs(x), Math.abs(z)), 14 - Math.max(Math.abs(x), Math.abs(z)), F + TIER3, top);
      for (int y = Math.max(F + TIER3 + 1, top - 5); y <= top; y++) {
         int row = y - F - TIER3;
         set(chunk, x, y, z, rho > 12 && row == 1 ? AMETHYST : corner && rho > 2 ? Masonry.SMOOTH.full() : row < 5 ? Masonry.tiles(x, y, z, row) : loophole(side, row) ? (side.u() == 0 && row < 31 ? DARK : STYLE.frame().full()) : Masonry.spire(x, y, z, row, side.u()));
      }
      // a pinnacle on each of the lantern's eight corners
      if (rho > 12 && rho <= 13.2 && corner) {
         for (int h = 1; h <= 12; h++) {
            set(chunk, x, F + TIER3 + h, z, Masonry.pinnacle(h, 12, Masonry.KEEP));
         }
      }
      if (rho < 0.8) {
         for (int h = 1; h <= 5; h++) {
            set(chunk, x, top + h, z, h == 5 ? ROD : AMETHYST);
         }
      }
   }

   private static final BlockState DARK = Blocks.POLISHED_BLACKSTONE.defaultBlockState();

   /** The spire's upper lights: a blind slit of black stone in a grey frame on each straight side, clear of the lozenge belts. */
   private static boolean loophole(Masonry.Spot side, int row) {
      return side.flat() && (side.u() == 0 && row >= 26 && row <= 32 || side.side() == 1 && row >= 26 && row <= 30);
   }

   // ---- the faces ----

   private static final Masonry.Style STYLE = Masonry.KEEP, QUIET = STYLE.quiet();

   /** The block of the keep's outer layer at a height: what its face is composed of there; an opening stays open whatever the face says. */
   private static BlockState dress(int x, int z, int h, int radius, boolean open) {
      Masonry.Spot s = Masonry.eight(x, z, h, radius);
      BlockState piece = face(s, x, z, radius);
      if (open) {
         // only a window's own tracery may stand in its opening
         return piece == null || !s.flat() ? AIR : piece;
      }
      return piece != null ? piece : Masonry.body(STYLE, x, F + h, z, h, radius == 27 ? TIER1 : radius == 19 ? TIER2 : TIER3);
   }

   /** What stands out from the keep's walls over a column, from one height to another. */
   private static void stand(ChunkAccess chunk, int x, int z, int radius, int from, int to) {
      for (int h = from; h <= to; h++) {
         BlockState piece = face(Masonry.eight(x, z, h, radius), x, z, radius);
         if (piece != null && !piece.isAir()) {
            set(chunk, x, F + h, z, piece);
         }
      }
   }

   private static BlockState face(Masonry.Spot s, int x, int z, int radius) {
      return radius == 27 ? lower(s, x, z) : radius == 19 ? s.flat() ? z > 0 && z > Math.abs(x) ? clock(s, x, z) : middle(s, x, z) : corners(s, x, z, 5, 92, TIER2) : lantern(s, x, z);
   }

   private static BlockState stoneAt(Masonry.Spot s, int x, int z, int top) {
      return Masonry.body(STYLE, x, F + s.h(), z, s.h(), top);
   }

   /** Stepped piers where two sides meet, each side carrying its half, under the cornice. */
   private static BlockState corners(Masonry.Spot s, int x, int z, int edge, int foot, int top) {
      BlockState cornice = Masonry.cornice(s, top, 2, STYLE);
      if (cornice != null) {
         return cornice;
      }
      if (s.side() < edge) {
         return null;
      }
      if (s.out() == 0) {
         return s.h() % 4 < 2 ? Masonry.SMOOTH.full() : null;
      }
      // the pier: two out to half way, then one, with a pale course and a slope at each step
      int end = s.out() == 1 ? top - 4 : s.out() == 2 ? foot + (top - foot) * 5 / 9 : -1;
      int down = end - s.h();
      return down < 0 ? null : down == 0 ? STYLE.band().slab() : down == 1 ? STYLE.band().full() : down == 6 || down == 11 ? Masonry.SMOOTH.full() : stoneAt(s, x, z, top);
   }

   /** The lowest tier: string courses at the floors, framed windows, corner piers; most of it stands behind the arms and turrets. */
   private static BlockState lower(Masonry.Spot s, int x, int z) {
      BlockState piece = s.h() > TIER1 - 4 ? Masonry.cornice(s, TIER1, 1, STYLE) : null;
      int[][] rows = {{3, 16}, {27, 40}, {51, 53}, {59, 61}, {67, 77}};
      for (int[] r : rows) {
         if (piece == null && s.h() >= r[0] - 2 && s.h() <= r[1] + 3) {
            int rich = r[1] - r[0] > 5 ? 1 : 0;
            piece = s.flat() ? Masonry.first(Masonry.window(s, new Masonry.Bay(-1, 3, r[0], r[1]), STYLE, rich), Masonry.window(s, new Masonry.Bay(6, 2, r[0], r[1]), STYLE, rich),
                  Masonry.window(s, new Masonry.Bay(-7, 2, r[0], r[1]), STYLE, rich)) : slit(s, r[0], r[1]);
         }
      }
      return piece != null ? piece : Masonry.first(Masonry.course(s, 24, STYLE.band(), true), Masonry.course(s, 48, STYLE.band(), true), Masonry.course(s, 64, STYLE.band(), false),
            Masonry.plinth(s, 4, 1), Masonry.corner(s, s.flat() ? 11 : 7, Masonry.SMOOTH));
   }

   /** The narrow lights of the lowest tier's slanting sides, five blocks off the middle. */
   private static BlockState slit(Masonry.Spot s, int sill, int head) {
      int off = Math.abs(s.side() - 5);
      return off > 1 || s.h() != sill - 1 && s.h() != head + 1 ? null : s.out() == 1 ? STYLE.band().slabTop() : s.out() == 0 ? STYLE.frame().full() : null;
   }

   /** The middle tier's north, east and west sides: a tall traceried window between two lancets, over a blind arcade. */
   private static BlockState middle(Masonry.Spot s, int x, int z) {
      BlockState piece = Masonry.first(Masonry.window(s, new Masonry.Bay(-1, 3, 99, 112), STYLE, 1), Masonry.window(s, new Masonry.Bay(5, 2, 99, 112), STYLE, 0),
            Masonry.window(s, new Masonry.Bay(-6, 2, 99, 112), STYLE, 0));
      return piece != null ? piece : Masonry.first(Masonry.buttress(s.from(s.u() > 0 ? 3 : -3), 0, 90, 116, 2, STYLE, stoneAt(s, x, z, TIER2)), corners(s, x, z, 7, 92, TIER2),
            
            Masonry.panel(s, new Masonry.Bay(-1, 3, 93, 96), QUIET, 1), Masonry.panel(s, new Masonry.Bay(5, 2, 93, 96), QUIET, 1), Masonry.panel(s, new Masonry.Bay(-6, 2, 93, 96), QUIET, 1));
   }

   /** The south side of the middle tier: the clock in a ring of stone, a blind arcade under it. */
   private static BlockState clock(Masonry.Spot s, int x, int z) {
      double dial = Math.hypot(s.u(), s.h() - 108);
      if (dial <= 6.7 && s.h() < 115) {
         if (s.out() == 0 && dial <= 5.6) {
            boolean hour = s.u() == 0 && Math.abs(s.h() - 108) == 4 || s.h() == 108 && s.side() == 4;
            return dial > 4.5 ? AMETHYST : hour ? Masonry.SMOOTH.full() : CALCITE;
         }
         if (s.out() == 1) {
            // the hands stand clear of the face, at a quarter past twelve
            boolean hand = s.u() == 0 && s.h() >= 108 && s.h() <= 111 || s.h() == 108 && s.u() >= 0 && s.u() <= 2;
            return dial > 5.6 ? STYLE.frame().full() : hand ? Masonry.BLACK.full() : null;
         }
      }
      return Masonry.first(corners(s, x, z, 7, 92, TIER2), Masonry.course(s, 100, STYLE.band(), false), Masonry.arcade(s, -5, 5, 3, 92, 98, STYLE, 1));
   }

   /** The top tier, the lantern: a pier at each of its eight corners, the bell openings low, a tall window over them, a deep cornice under the spire. */
   private static BlockState lantern(Masonry.Spot s, int x, int z) {
      BlockState piece = s.flat() ? Masonry.first(Masonry.window(s, new Masonry.Bay(-1, 3, 139, 149), STYLE, 1), Masonry.window(s, new Masonry.Bay(-1, 3, 123, 133), STYLE, 0))
            : Masonry.first(light(s, 139, 149), light(s, 123, 133));
      return piece != null ? piece : Masonry.first(corners(s, x, z, s.flat() ? 4 : 3, 130, TIER3), Masonry.course(s, 136, STYLE.band(), false));
   }

   /** The single light in each of the lantern's slanting sides. */
   private static BlockState light(Masonry.Spot s, int sill, int head) {
      if (s.side() > 1 || s.h() < sill - 1 || s.h() > head + 1) {
         return null;
      }
      boolean end = s.h() == sill - 1 || s.h() == head + 1;
      return s.out() == 1 ? (end && s.side() == 0 ? STYLE.band().slabTop() : null) : s.out() == 0 && (end || s.side() == 1) ? STYLE.frame().full() : null;
   }

/**
 * The middle tier's wall and roof over a stair turret that stands in it: the turrets end below the tier's top, and
 * without this the throne room is open to the sky at its corners.
 */
static void overTurret(ChunkAccess chunk, int x, int z, int top) {
   double rho = rho(x, z);
   if (rho > 22) {
      return;
   }
   if (rho > 19) {
      // the cornice and pier, only where the turret's own spire leaves air
      for (int h = top + 1; h <= TIER2; h++) {
         BlockState piece = face(Masonry.eight(x, z, h, 19), x, z, 19);
         if (piece != null && !piece.isAir()) {
            Marks.putInAir(chunk, x, F + h, z, piece);
         }
      }
      return;
   }
   for (int h = top + 1; h <= TIER2; h++) {
      if (rho > 17) {
         set(chunk, x, F + h, z, rho > 18 ? dress(x, z, h, 19, false) : stone(x, F + h, z, 0));
      }
   }
   if (rho > 12) {
      shoulder(chunk, x, z, TIER2 + (19 - rho) * 1.5, hip(x, z, rho));
   }
}

/** What stands out from the lowest tier over the ground and roofs beside it (rho 27 to 30); lays only into air. */
   static void outwork(ChunkAccess chunk, int x, int z, double rho) {
      boolean roofed = blockAt(x, z) != null || rho(x, z + 34) <= 14;
      if (towerAt(x, z) != null) {
         return;
      }
      int from = 0;
      if (roofed) {
         // only over the neighbour's roof, never inside it (the transepts' ridges stand higher than this tier)
         for (from = TIER1 + 40; from > 0 && chunk.getBlockState(new net.minecraft.core.BlockPos(x, F + from - 1, z)).isAir(); from--) {
         }
      } else if (Math.abs(x) <= 27 && z >= 12) {
         from = 14; // the cloister walk keeps its headroom
      }
      for (int h = from; h <= TIER1; h++) {
         BlockState piece = lower(Masonry.eight(x, z, h, 27), x, z);
         if (piece != null && !piece.isAir()) {
            Marks.putInAir(chunk, x, F + h, z, piece);
         }
      }
   }

   /** The steep roof over a step in: coursed tiles, a raised pale rib down each corner. */
   static void shoulder(ChunkAccess chunk, int x, int z, double height, boolean corner) {
      int top = F + (int) Math.floor(height);
      set(chunk, x, top, z, corner ? Masonry.SMOOTH.full() : Masonry.tiles(x, top, z, top - F));
      set(chunk, x, top + 1, z, corner ? Masonry.SMOOTH.full() : height - Math.floor(height) >= 0.5 ? Masonry.tiles(x, top + 1, z, top + 1 - F) : ROOF_SLAB);
   }

}
