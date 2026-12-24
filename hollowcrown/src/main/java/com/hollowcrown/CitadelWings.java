package com.hollowcrown;

import static com.hollowcrown.Citadel.*;
import static com.hollowcrown.Crag.*;
import static com.hollowcrown.CastleMeadow.*;
import static com.hollowcrown.CitadelTowers.*;
import static com.hollowcrown.CitadelKeep.*;
import static com.hollowcrown.Chapel.*;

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

/** The straight-sided parts: wings, bays, arms, stair hall, gatehouse, south range, rear blocks. Walls, windows, roofs, facades. */
final class CitadelWings {
   static boolean wing(int id) {
      return id <= FF;
   }

   /** The z of the doors of a wing's rooms (each door is two wide, at this z and the next). */
   static int[] doors(int id) {
      return switch (id) {
         case A, D -> new int[] {18, 28, 38};
         case B, E -> new int[] {51, 62, 73};
         case C -> new int[] {87, 99};
         default -> new int[] {85, 95};
      };
   }

   static final int[] CROSS_AD = {23, 33}, CROSS_BE = {57, 68}, CROSS_C = {93}, CROSS_F = {90};

   /** The z of the walls between a wing's rooms. */
   static int[] crosses(int id) {
      return switch (id) {
         case A, D -> CROSS_AD;
         case B, E -> CROSS_BE;
         case C -> CROSS_C;
         default -> CROSS_F;
      };
   }

   static boolean crossWall(int id, int z) {
      for (int c : crosses(id)) {
         if (c == z) {
            return true;
         }
      }
      return false;
   }

   /** True if a wing's corridor runs on through this end wall at this storey: only where the next block has that storey too. */
   static boolean through(Block b, int z, int k) {
      boolean north = z <= b.z1() + 1;
      return switch (b.id()) {
         case A, D -> north ? k == 0 : k < 3;
         case B, E -> north || k < 2;
         default -> north;
      };
   }

   /** The step of a wing's stair at a column and storey (1 to 10), or 0. The stairs are in blocks A and D, in the corridor. */
   static int flight(int id, int ax, int z, int k) {
      if (id != A && id != D) {
         return 0;
      }
      if (ax == 30 || ax == 31) {
         int i = k == 0 ? z - 14 : k == 1 ? z - 26 : 0;
         return i >= 1 && i <= 10 ? i : 0;
      }
      if ((ax == 33 || ax == 34) && k == 2) {
         int i = 37 - z;
         return i >= 1 && i <= 10 ? i : 0;
      }
      return 0;
   }

   /** What the room files lay as the floor of storey k (0: the ground floor), or null for the plain one. */
   static BlockState floorOf(Block b, int x, int z, int ax, int k) {
      return CitadelRooms.floor(b, x, z, ax, k);
   }

   static void block(ChunkAccess chunk, int x, int z, Block b) {
      int ax = Math.abs(x);
      boolean xWall = x <= b.x1() + 1 || x >= b.x2() - 1, zWall = z <= b.z1() + 1 || z >= b.z2() - 1;
      boolean wall = xWall || zWall, outer = x == b.x1() || x == b.x2() || z == b.z1() || z == b.z2();
      // which way is out, and whether open air lies there (for windows)
      int ox = x <= b.x1() + 1 ? -1 : x >= b.x2() - 1 ? 1 : 0, oz = z <= b.z1() + 1 ? -1 : z >= b.z2() - 1 ? 1 : 0;
      boolean corner = xWall && zWall;
      boolean airy = wall && !corner && !built(x + 3 * ox, z + 3 * oz) && !built(x + 5 * ox, z + 5 * oz);
      int along = xWall ? z - b.z1() : x - b.x1();
      boolean bay = Math.floorMod(along, 6) == 3 || Math.floorMod(along, 6) == 4;
      boolean corridor = wing(b.id()) && ax >= 30 && ax <= 34;
      int stair = b.id() == NARTHEX ? grandStair(x, z) : 0;
      BlockState laid = wall ? null : floorOf(b, x, z, ax, 0);
      set(chunk, x, F, z, laid != null ? laid : wall ? stone(x, F, z, 0) : corridor || b.id() == NARTHEX || b.id() >= TRANS_E || b.id() == GATE ? ((x + z & 1) == 0 ? POLISHED : TILE) : PLANKS);
      for (int h = 1; h <= b.eave(); h++) {
         int level = 0, next = b.eave(), k = 0;
         for (int l : b.levels()) {
            if (l < h) {
               level = l;
               k++;
            } else {
               next = l;
               break;
            }
         }
         int hh = h - level, tall = next - level;
         BlockState state = null;
         if (wall) {
            int head = Math.max(7, tall - 4);
            if (opening(b, x, z, ax, k, hh, h, xWall, zWall)) {
               // the gate's portcullis hangs raised in the outer arch
               state = b.id() == GATE && z == b.z2() && ax <= 3 && h >= 5 ? (h == 5 ? TOOTH : BARS) : h == level ? PLANKS : AIR;
            } else if (outer) {
               state = faceOf(b, x, z, h, ox, oz, corner);
            } else if (airy && bay && hh >= 3 && hh <= head && hh < tall) {
               // set back one block, a deep reveal; the colours stay in the entrance hall and the keep's arms
               state = tall > 12 ? stained(x, F + h, z) : Masonry.smoke(0, 9);
            } else {
               state = stone(x, F + h, z, 0);
            }
         } else if (stair > 0) {
            state = h < stair ? stone(x, F + h, z, 0) : h == stair ? STEP.setValue(StairBlock.FACING, Direction.NORTH) : null;
         } else if (wing(b.id())) {
            int step = flight(b.id(), ax, z, k);
            boolean well = hh == tall && flight(b.id(), ax, z, k) > 0;
            if (step > 0) {
               boolean north = k == 2;
               state = hh < step ? INNER : hh == step ? WOOD_STEP.setValue(StairBlock.FACING, north ? Direction.NORTH : Direction.SOUTH) : null;
            } else if (well) {
               state = null;
            } else if (h == next) {
               laid = floorOf(b, x, z, ax, k + 1);
               state = laid != null ? laid : corridor ? ((x + z & 1) == 0 ? POLISHED : TILE) : PLANKS;
            } else if (ax == 35 || crossWall(b.id(), z) && ax > 35 || ax == 54 && (b.id() == B || b.id() == E)) {
               state = CitadelRooms.partition(b, x, ax, z, k, hh, tall);
               if ((ax == 35 || ax == 54) && hh <= 2) {
                  for (int c : doors(b.id())) {
                     if (z == c || z == c + 1) {
                        // double doors, their backs to the corridor
                        boolean east = x < 0;
                        state = DOOR.setValue(DoorBlock.FACING, east ? Direction.EAST : Direction.WEST)
                              .setValue(DoorBlock.HALF, hh == 1 ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER)
                              .setValue(DoorBlock.HINGE, (z == c) == east ? DoorHingeSide.LEFT : DoorHingeSide.RIGHT);
                     }
                  }
               }
            } else {
               state = CitadelRooms.wing(b, x, z, ax, k, hh, tall);
            }
         } else if (h == next && h < b.eave() || h == b.eave() && b.levels()[b.levels().length - 1] == b.eave()) {
            boolean stairWell = b.id() == NARTHEX && Math.abs(x) >= 6;
            laid = floorOf(b, x, z, ax, k + 1);
            state = stairWell ? null : laid != null ? laid : b.id() == NARTHEX || b.id() >= TRANS_E ? DARK_PLANKS : PLANKS;
         } else {
            state = CitadelRooms.hall(b, x, z, k, level, hh, tall);
         }
         if (state != null) {
            set(chunk, x, F + h, z, state);
         }
      }
      roof(chunk, x, z, b);
   }

   /** True where a wall is left open: doors, the gate passage, corridors running on from one block to the next, arms joining the keep. */
   static boolean opening(Block b, int x, int z, int ax, int k, int hh, int h, boolean xWall, boolean zWall) {
      switch (b.id()) {
         case GATE, RANGE -> {
            if (ax <= 3 && h <= (ax == 3 ? 7 : 9)) {
               return true;
            }
            if (b.id() == RANGE) {
               // doors to the courtyard and through to the wings
               return zWall && z < 104 && (ax == 18 || ax == 19) && k == 0 && hh <= 3 || xWall && (z == 103 || z == 104) && hh <= 3 && (x < 0 || k == 0); // east there is no upper room beyond
            }
            return xWall && (z == 107 || z == 108) && k == 0 && hh <= 3 && !zWall;
         }
         case NARTHEX -> {
            return z >= 43 && ax <= 3 && h <= (ax == 3 ? 8 : 10) || z <= 23;
         }
         case TRANS_E, TRANS_W -> {
            // open to the keep; a door each side to the wing and the rooms behind
            return ax <= 23 || zWall && ax >= 31 && ax <= 33 && k == 0 && hh <= 4;
         }
         case NW, NE -> {
            return z >= b.z2() - 1 && ax >= 31 && ax <= 33 && k == 0 && hh <= 4;
         }
         case BAY_W, BAY_E -> {
            return ax <= 76 && z >= b.z1() + 2 && z <= b.z2() - 2 && hh < 9;
         }
         default -> {
            if (zWall && ax >= 30 && ax <= 34 && hh <= 4) {
               return through(b, z, k);
            }
            if ((b.id() == B || b.id() == E) && ax >= 73 && k < 2 && hh < 9) {
               Block bay = BLOCKS[b.id() == B ? 13 : 14];
               return z >= bay.z1() + 2 && z <= bay.z2() - 2;
            }
            if ((b.id() == C || b.id() == FF) && xWall && ax <= 29 && (z == 103 || z == 104 || b.id() == FF && (z == 99 || z == 100)) && hh <= 3) {
               return true;
            }
            if (b.id() == FF && x >= 59 && (z == 99 || z == 100) && k == 0 && hh <= 3) {
               return true;
            }
            // doors from the corridor to the courtyard
            return xWall && ax <= 29 && k == 0 && hh <= 3 && (b.id() == B || b.id() == E) && (z == 62 || z == 63);
         }
      }
   }

   // ---- the walls as seen from outside ----

   /** The gatehouse: the kit's heavy manner with tuff courses, so that only the gate's own arch is pale. */
   private static final Masonry.Style GATEHOUSE = new Masonry.Style(Masonry.SMOOTH, Masonry.WEATHERED, Masonry.SMOOTH, Masonry.DEEP, CARVED, SHAFT);
   /** South range and rear blocks: the kit's plain manner, with weathered window frames, so they do not sink into the dark. */
   private static final Masonry.Style BACK = new Masonry.Style(Masonry.WEATHERED, Masonry.WEATHERED, Masonry.SMOOTH, Masonry.DEEP, CARVED, SHAFT);
   private static final BlockState TOOTH = Blocks.IRON_BARS.defaultBlockState();

   /** Each building's manner: the entrance hall as the keep, the keep's arms as the great towers, the gatehouse heavy and dark, the back parts plain. */
   static Masonry.Style style(int id) {
      return id == NARTHEX ? Masonry.KEEP : id == GATE ? GATEHOUSE : id == TRANS_E || id == TRANS_W ? Masonry.TOWER : wing(id) || id == BAY_W || id == BAY_E ? Masonry.WING : BACK;
   }

   /** True if a wall has a window at this column (the two middle columns of a bay of six), as block() places them. */
   static boolean lit(Block b, int wx, int wz, int ox, int oz) {
      int along = ox != 0 ? wz - b.z1() : wx - b.x1(), len = ox != 0 ? b.z2() - b.z1() : b.x2() - b.x1(), m = Math.floorMod(along, 6);
      return (m == 3 || m == 4) && along >= 2 && along <= len - 2 && !built(wx + 3 * ox, wz + 3 * oz) && !built(wx + 5 * ox, wz + 5 * oz);
   }

   /** As opening(), for any height of an outer wall's column. */
   static boolean open(Block b, int x, int z, int h) {
      if (h < 1 || h > b.eave() || !b.holds(x, z)) {
         return false;
      }
      int level = 0, k = 0;
      for (int l : b.levels()) {
         if (l < h) {
            level = l;
            k++;
         }
      }
      return opening(b, x, z, Math.abs(x), k, h - level, h, x <= b.x1() + 1 || x >= b.x2() - 1, z <= b.z1() + 1 || z >= b.z2() - 1);
   }

   /** The outermost layer of a block's wall. */
   private static BlockState faceOf(Block b, int x, int z, int h, int ox, int oz, boolean corner) {
      Masonry.Style style = style(b.id());
      BlockState body = Masonry.body(style, x, F + h, z, h, b.eave());
      if (corner) {
         // long and short corner stones; the floors' courses run round the corner
         boolean edge = (x == b.x1() || x == b.x2()) && (z == b.z1() || z == b.z2());
         return h == b.eave() || floorAt(b, h) ? style.band().full() : edge || Math.floorMod(h, 4) < 2 ? Masonry.SMOOTH.full() : body;
      }
      BlockState piece = front(b, x, z, h, 0, ox, oz, 0);
      return piece != null ? piece : body;
   }

   private static boolean floorAt(Block b, int h) {
      for (int l : b.levels()) {
         if (l == h) {
            return true;
         }
      }
      return false;
   }

   private static Direction inOf(int ox, int oz) {
      return ox < 0 ? Direction.EAST : ox > 0 ? Direction.WEST : oz < 0 ? Direction.SOUTH : Direction.NORTH;
   }

   /**
    * One block of a front, `out` blocks out from the wall column (wx, wz) at height h. Every front is laid out in bays
    * of six: a pier two wide on columns 0 and 1, a window on 3 and 4, its jambs on 2 and 5. Every second pier is a
    * great one. `from` is the row the piers start at (over the cloister they stand on corbels).
    */
   static BlockState front(Block b, int wx, int wz, int h, int out, int ox, int oz, int from) {
      Masonry.Style style = style(b.id());
      int along = ox != 0 ? wz - b.z1() : wx - b.x1(), len = ox != 0 ? b.z2() - b.z1() : b.x2() - b.x1(), m = Math.floorMod(along, 6), bay = Math.floorDiv(along, 6);
      int eave = b.eave(), x = wx + out * ox, z = wz + out * oz;
      if (open(b, wx, wz, h)) {
         return null;
      }
      if (h > eave) {
         BlockState pier = pier(b, style, m, bay, len, h, out, ox, oz, from, x, z);
         return pier != null ? pier : b.ridgeZ() == (oz == 0) ? verge(b, wx, wz, h - eave, out, ox, oz) : gable(b, wx, wz, h - eave, out, ox, oz);
      }
      Masonry.Spot s = Masonry.straight(m, h, out, inOf(ox, oz));
      BlockState body = Masonry.body(style, x, F + h, z, h, eave);
      BlockState door = doorway(b, s, wx, wz, h, out, ox, oz);
      if (door != null) {
         return door;
      }
      BlockState pier = pier(b, style, m, bay, len, h, out, ox, oz, from, x, z);
      if (pier != null) {
         return pier;
      }
      int level = 0, next = eave, k = 0;
      for (int l : b.levels()) {
         if (l < h) {
            level = l;
            k++;
         } else {
            next = l;
            break;
         }
      }
      int tall = next - level, sill = level + (b.id() == NARTHEX && k == 0 && oz > 0 && wx >= -5 && wx <= 4 ? 14 : 3), head = level + Math.max(7, tall - 4);
      int ax = ox != 0 ? 0 : 1, az = ox != 0 ? 1 : 0, first = along - m + 3;
      boolean two = first + 1 <= len - 2, seen = m >= 2 && first <= len - 2
            && (lit(b, wx + (3 - m) * ax, wz + (3 - m) * az, ox, oz) || two && lit(b, wx + (4 - m) * ax, wz + (4 - m) * az, ox, oz));
      BlockState window = seen ? window(b, s, new Masonry.Bay(3, two ? 2 : 1, sill, head), style, k, next == eave) : null;
      if (window != null) {
         return window;
      }
      return Masonry.first(eaves(s, eave, style), next < eave && h == next ? Masonry.course(s, next, style.band(), false) : null,
            seen ? spandrel(b, s, level, k, bay, style) : out == 0 && h > 24 && next == eave && wing(b.id()) && two ? Masonry.panel(s, new Masonry.Bay(3, 2, eave - 4, eave - 2), style.quiet(), 1) : null, from > 0 ? null : Masonry.plinth(s, 2, 1), out == 0 ? body : null);
   }

   /** A window in its bay, dressed by its storey and its building. */
   private static BlockState window(Block b, Masonry.Spot s, Masonry.Bay w, Masonry.Style style, int k, boolean top) {
      int tall = w.head() - w.sill();
      if (tall > 12) {
         // a tall light in two tiers: a pointed light, a carved transom, and a second one over it under a hood
         int mid = w.sill() + tall * 9 / 16;
         Masonry.Bay low = new Masonry.Bay(w.from(), w.width(), w.sill(), mid - 1), high = new Masonry.Bay(w.from(), w.width(), mid + 1, w.head());
         if (s.h() == mid && w.in(s.u()) >= 0) {
            return s.out() == 0 ? style.carved() : null;
         }
         BlockState upper = s.h() > mid ? Masonry.window(s, high, style, 1) : null;
         return upper != null ? noLump(s, high, style, upper) : s.out() == 0 && s.h() > mid ? null : s.h() < mid || s.out() == 1 && s.h() == mid ? shaft(s, w, style, Masonry.window(s.h() == mid ? s.at(mid - 2) : s, low, style, s.h() < mid - 1 ? 1 : 0)) : null;
      }
      // one storey is the noble one, with shafts and hoods; the others are framed in the face and lean on the floors' courses
      boolean noble = k == 1 && !top && (wing(b.id()) || b.id() == BAY_W || b.id() == BAY_E || b.id() == GATE);
      if (s.out() == 1 && !noble) {
         return null;
      }
      return noLump(s, w, style, Masonry.window(s, w, b.id() == GATE ? Masonry.WING : k == 0 && b.id() != RANGE ? style.quiet() : style, noble ? 1 : 0));
   }

   /** A shaft that runs down to the sill, without the kit's square foot. */
   private static BlockState noLump(Masonry.Spot s, Masonry.Bay w, Masonry.Style style, BlockState piece) {
      return s.out() == 1 && s.h() == w.sill() && w.in(s.u()) == -1 ? style.shaft().wall() : piece;
   }

   /** Keeps a tall window's shafts running past its transom. */
   private static BlockState shaft(Masonry.Spot s, Masonry.Bay w, Masonry.Style style, BlockState piece) {
      return s.out() == 1 && w.in(s.u()) == -1 && s.h() > w.sill() ? style.shaft().wall() : s.out() == 1 && s.h() >= w.sill() ? null : piece;
   }

   /** What lies between a floor's course and the sill over it: west a pair of carved stones, east a sunk panel, in every other bay. */
   private static BlockState spandrel(Block b, Masonry.Spot s, int level, int k, int bay, Masonry.Style style) {
      if (s.out() != 0 || k == 0 || s.h() != level + 1 || s.u() < 3 || s.u() > 4 || Math.floorMod(bay + k, 2) == 0 || !wing(b.id())) {
         return null;
      }
      return b.id() <= C ? style.carved() : AIR;
   }

   /** The eaves: a double course, the upper one reaching out, on corbels that stand over the window jambs. */
   private static BlockState eaves(Masonry.Spot s, int top, Masonry.Style style) {
      int down = top - s.h();
      if (down < 0 || down > 3) {
         return null;
      }
      if (s.out() == 0) {
         return down == 0 ? style.band().full() : null;
      }
      boolean corbel = s.u() == 2 || s.u() == 5;
      return s.out() != 1 ? null : down == 0 ? style.band().full() : down == 1 ? Masonry.shelf(s, style.frame()) : down == 2 && corbel ? Masonry.SMOOTH.full() : down == 3 && corbel ? Masonry.shelf(s, Masonry.SMOOTH) : null;
   }

   /** The piers: two wide, a gabled head over the eaves. Great ones stand two out in their lower storeys, the lesser only at the foot. */
   private static BlockState pier(Block b, Masonry.Style style, int m, int bay, int len, int h, int out, int ox, int oz, int from, int x, int z) {
      int first = bay * 6;
      if (m > 1 || out < 1 || out > 2 || h < from || first + 1 > len) {
         return null;
      }
      boolean great = Math.floorMod(bay, 2) == 0, tall = b.eave() >= 48;
      Masonry.Stone head = b.id() == GATE || b.id() == RANGE || b.id() == NW || b.id() == NE ? Masonry.SMOOTH : style.band();
      Masonry.Spot s = Masonry.straight(m, h, out, inOf(ox, oz));
      int eave = b.eave(), top = eave + (great ? 3 : 2);
      if (out == 2) {
         if (from > 0 && !tall && b.id() != FF) {
            return null;
         }
         int end = !great ? 5 : tall ? eave / 2 + 4 : (eave / 20) * 10 + 4;
         int down = end - h;
         return down < 0 ? null : h == from && from > 0 ? Masonry.shelf(s, Masonry.SMOOTH) : down == 0 ? Masonry.lean(s, great ? style.band() : Masonry.SMOOTH) : down == 1 && great ? style.band().full() : down == 6 ? Masonry.SMOOTH.full() : Masonry.body(style, x, F + h, z, h, 999);
      }
      int down = top - h;
      if (down < 0) {
         return null;
      }
      if (h == from && from > 0) {
         return Masonry.shelf(s, Masonry.SMOOTH);
      }
      if (down == 0) {
         return head.slope(s.along(m == 0)); // the two halves lean together into a small gable
      }
      return down == 2 && great ? style.carved() : down == 1 ? head.full() : h < eave && floorAt(b, h) || h == eave ? style.band().full() : Masonry.body(style, x, F + h, z, h, 999);
   }

   /** The dressed stone round a doorway: jambs and lintel in the face, a drip course over it. */
   private static BlockState doorway(Block b, Masonry.Spot s, int wx, int wz, int h, int out, int ox, int oz) {
      if (b.id() == NARTHEX || b.id() == GATE && ox == 0) {
         return null;
      }
      int ax = ox != 0 ? 0 : 1, az = ox != 0 ? 1 : 0;
      boolean below = open(b, wx, wz, h - 1), left = open(b, wx - ax, wz - az, h), right = open(b, wx + ax, wz + az, h);
      boolean near = left || right || open(b, wx - ax, wz - az, h - 1) || open(b, wx + ax, wz + az, h - 1);
      if (out == 0) {
         return below || left || right ? Masonry.GREY.full() : near ? Masonry.GREY.full() : null;
      }
      if (out == 1 && (below || near && !left && !right)) {
         return Masonry.shelf(s, Masonry.WEATHERED);
      }
      return null;
   }

   // ---- the entrance hall ----

   /** The portal over the cloister's roof: the door's pointed arch in two orders under a steep solid gable, coped and crowned. */
   private static BlockState portal(int x, int h, int out) {
      int ax = Math.abs(x), edge = 15 - ax, crown = ax == 0 ? 11 : ax == 1 ? 10 : ax == 2 ? 9 : ax == 3 ? 8 : 0;
      Direction to = x > 0 ? Direction.WEST : Direction.EAST;
      if (ax > 6 || h > edge + (ax == 0 ? 2 : 0)) {
         return null;
      }
      if (h >= edge) {
         // the coping and its finial
         return ax == 0 ? (h == edge ? Masonry.FINE.full() : out == 2 ? null : h == edge + 1 ? Masonry.KEEP.carved() : AMETHYST) : Masonry.FINE.slope(to);
      }
      if (h <= crown) {
         return null;
      }
      if (out == 2) {
         return h == crown + 1 && ax <= 3 ? (ax == 0 ? Masonry.KEEP.carved() : Masonry.GREY.corbel(to.getOpposite())) : ax <= 3 && h == crown + 2 && h < edge - 1 ? Masonry.GREY.full() : ax >= 4 && h == edge - 1 ? Masonry.FINE.corbel(to) : ax == 4 && h <= 9 ? Masonry.GREY.full() : null;
      }
      return Masonry.SMOOTH.full();
   }

   // ---- where a front stands out over open ground ----

   /** An open column beside a wall: its block, the wall's own column, how far out it lies, which way. `turn` marks the column off a corner. */
   record Side(Block b, int wx, int wz, int out, int ox, int oz, boolean turn) {
   }

   static Side side(int x, int z, boolean court) {
      for (int out = 1; out <= 2; out++) {
         for (Block b : BLOCKS) {
            boolean inZ = z >= b.z1() && z <= b.z2(), inX = x >= b.x1() && x <= b.x2();
            int ox = x == b.x1() - out ? -1 : x == b.x2() + out ? 1 : 0, oz = z == b.z1() - out ? -1 : z == b.z2() + out ? 1 : 0;
            if (ox != 0 && inZ || oz != 0 && inX) {
               if (inZ) {
                  oz = 0;
               } else {
                  ox = 0;
               }
               int wx = x - out * ox, wz = z - out * oz;
               if (blockAt(wx, wz) == b && towerAt(wx, wz) == null) {
                  return new Side(b, wx, wz, out, ox, oz, false);
               }
            } else if (out == 1 && ox != 0 && oz != 0 && blockAt(x - ox, z - oz) == b && towerAt(x - ox, z - oz) == null) {
               return new Side(b, x - ox, z - oz, 1, ox, oz, true);
            }
         }
      }
      return null;
   }

   /** Kept for {@link Crag}: something other than null where this open column carries masonry from its foot up. */
   static int[] face(int x, int z) {
      if (Math.abs(x) <= 27 && z >= 12 && z <= 97) {
         return null;
      }
      if (GlassHouse.stands(x, z)) {
         return new int[] {-1};
      }
      if (z >= 125 && z <= 126 && Math.abs(x) <= 7) {
         return new int[] {-2};
      }
      Side side = side(x, z, false);
      if (side == null) {
         return null;
      }
      return side.turn || side.out == 1 || pier(side, 1) != null ? new int[] {side.b.eave()} : null;
   }

   private static BlockState pier(Side s, int h) {
      return front(s.b, s.wx, s.wz, h, s.out, s.ox, s.oz, 0);
   }

   /** What stands out from an outer wall, from the ground up. */
   static void facade(ChunkAccess chunk, int x, int z, int[] face) {
      if (face[0] == -1) {
         GlassHouse.outwork(chunk, x, z);
         return;
      }
      if (z >= 125 && z <= 126 && Math.abs(x) <= 7) {
         set(chunk, x, F, z, Masonry.BLACK.full());
         gateFront(chunk, x, z);
         return;
      }
      Side side = side(x, z, false);
      // the south range's east door opens along this wall: the pier over it stands on a corbel
      boolean porch = x >= 28 && x <= 30 && (z == 103 || z == 104), step = porch || !side.turn && open(side.b, side.wx, side.wz, 1);
      set(chunk, x, F, z, step ? Palace.paving(x, z) : Masonry.BLACK.full());
      lay(chunk, x, z, side, 1, porch ? 5 : 0);
   }

   /** The same over the courtyard: from the ground beside the stair hall, above the cloister's roof round the garden. */
   static void courtFace(ChunkAccess chunk, int x, int z) {
      Side side = side(x, z, true);
      if (side != null) {
         int from = z >= 45 ? 9 : 0;
         lay(chunk, x, z, side, Math.max(1, from - 1), from);
      }
   }

   private static void lay(ChunkAccess chunk, int x, int z, Side s, int start, int from) {
      int top = s.b.eave() + (s.turn ? 0 : 24);
      for (int h = start; h <= top; h++) {
         BlockState state = s.turn ? turn(s, h, from) : s.b.id() == NARTHEX && s.oz > 0 ? portal(x, h, s.out) : null;
         if (state == null && !s.turn && h >= from) {
            state = front(s.b, s.wx, s.wz, h, s.out, s.ox, s.oz, from > 0 && s.b.id() == NARTHEX && Math.abs(x) <= 7 ? 14 : from);
         }
         if (state != null && !state.isAir()) {
            Marks.putInAir(chunk, x, F + h, z, state);
         }
      }
   }

   /** The one column off a building's corner: plinth, courses and eaves turn it with mitred stones. */
   private static BlockState turn(Side s, int h, int from) {
      Masonry.Style style = style(s.b.id());
      Direction in = s.oz > 0 ? Direction.NORTH : Direction.SOUTH, side = s.ox > 0 ? Direction.WEST : Direction.EAST;
      var shape = in.getCounterClockWise() == side ? net.minecraft.world.level.block.state.properties.StairsShape.OUTER_LEFT : net.minecraft.world.level.block.state.properties.StairsShape.OUTER_RIGHT;
      int eave = s.b.eave();
      if (h < from || h > eave) {
         return null;
      }
      if (from == 0 && h <= 2) {
         return h < 2 ? Masonry.BLACK.full() : Masonry.SMOOTH.slope(in).setValue(StairBlock.SHAPE, shape);
      }
      return h == eave ? style.band().full() : h == eave - 1 ? style.frame().corbel(in).setValue(StairBlock.SHAPE, shape)
            : floorAt(s.b, h) ? style.band().corbel(in).setValue(StairBlock.SHAPE, shape) : null;
   }

   // ---- roofs ----

   /** The roof's middle line and half its width. */
   private static double mid(Block b) {
      return b.ridgeZ() ? (b.x1() + b.x2()) / 2.0 : (b.z1() + b.z2()) / 2.0;
   }

   private static double half(Block b) {
      return b.ridgeZ() ? (b.x2() - b.x1()) / 2.0 : (b.z2() - b.z1()) / 2.0;
   }

   /** The height of a gable's window, or 0 where the gable is too low for one. */
   private static int gableHead(double half) {
      return Math.min(10, (int) (half * 1.3) - 5);
   }

   /** One block of a gable, `up` rows over the eaves: a mullioned light between two blind ones, a carved stone over it. */
   private static BlockState gable(Block b, int wx, int wz, int up, int out, int ox, int oz) {
      if (b.ridgeZ() == (oz == 0) || out > 1) {
         return null;
      }
      double half = half(b);
      int u = (int) Math.round((b.ridgeZ() ? wx : wz) - mid(b)), head = gableHead(half), edge = (int) Math.floor((half + 1 - Math.abs(u)) * 1.3);
      Masonry.Style style = style(b.id());
      if (head < 3 || up > edge - 1) {
         return null;
      }
      Masonry.Spot s = Masonry.straight(u, up, out, inOf(ox, oz));
      BlockState light = Masonry.window(s, new Masonry.Bay(-1, 3, 3, head), style, half > 9 ? 1 : 0);
      if (light != null) {
         return light;
      }
      int wide = half >= 14 ? 6 : 5, low = Math.min(head - 3, 7);
      BlockState blind = half > 9 && low >= 5 && up < edge - 3 ? Masonry.first(Masonry.panel(s, new Masonry.Bay(wide - 1, 2, 3, low), style.quiet(), 1), Masonry.panel(s, new Masonry.Bay(-wide, 2, 3, low), style.quiet(), 1)) : null;
      return blind != null ? blind : out == 0 && up == head + 5 && u == 0 && up < edge - 2 ? (b.id() == NARTHEX || b.id() == GATE ? AMETHYST : style.carved())
            : out == 0 && up == head + 5 && Math.abs(u) == 1 && up < edge - 2 ? style.frame().full() : null;
   }

   /** The small gable of a dormer, standing one block out over its window. */
   private static BlockState verge(Block b, int wx, int wz, int up, int out, int ox, int oz) {
      int m = out == 1 && (up == 5 || up == 6) ? dormerAt(b, wx, wz, ox + oz) : 0;
      if (up == 5 && (m == 2 || m == 5) || up == 6 && (m == 3 || m == 4)) {
         return Masonry.TILES.slope(Masonry.straight(0, up, out, inOf(ox, oz)).along(m <= 3));
      }
      return null;
   }

   /** A steep gable roof with its end walls: coursed tiles, a crested ridge, coped gables with a finial. */
   static void roof(ChunkAccess chunk, int x, int z, Block b) {
      Masonry.Style style = style(b.id());
      double mid = mid(b), half = half(b), off = Math.abs((b.ridgeZ() ? x : z) - mid), rise = (half + 1 - off) * 1.3;
      int eave = b.eave(), top = F + eave + (int) Math.floor(rise), along = b.ridgeZ() ? z - b.z1() : x - b.x1();
      int end = Math.min(along, (b.ridgeZ() ? b.z2() - b.z1() : b.x2() - b.x1()) - along);
      boolean ridge = off < 0.6;
      if (end <= 1) {
         int ox = b.ridgeZ() ? 0 : x - b.x1() <= 1 ? -1 : 1, oz = b.ridgeZ() ? z - b.z1() <= 1 ? -1 : 1 : 0, head = gableHead(half);
         for (int y = F + eave + 1; y <= top - 2; y++) {
            int up = y - F - eave;
            BlockState piece = end == 0 ? gable(b, x, z, up, 0, ox, oz) : null;
            boolean glass = end == 1 && off <= 1 && up >= 3 && up <= head;
            set(chunk, x, y, z, glass ? (b.id() == NARTHEX || b.id() == TRANS_E || b.id() == TRANS_W ? stained(x, y, z) : Masonry.smoke(0, 9)) : piece != null ? piece
                  : Masonry.body(style, x, y, z, up + eave, 999));
         }
      }
      for (int y = Math.max(F + eave + 1, top - 1); y <= top; y++) {
         set(chunk, x, y, z, ridge ? style.band().full() : Masonry.tiles(x, y, z, y - F - eave));
      }
      if (rise - Math.floor(rise) >= 0.5 && !ridge) {
         set(chunk, x, top + 1, z, ROOF_SLAB);
      }
      if (end == 0) {
         // a raised coping up each gable
         set(chunk, x, top + 1, z, style.band().full());
         set(chunk, x, top + 2, z, style.band().slab());
      }
      dormer(chunk, x, z, b, mid, half, off, top);
      if ((x == b.x1() || x == b.x2()) && (z == b.z1() || z == b.z2()) && towerAt(x, z) == null) {
         for (int h = 1; h <= 8; h++) {
            set(chunk, x, F + eave + h, z, Masonry.pinnacle(h, 8, style));
         }
      }
      if (ridge && end == 0) {
         set(chunk, x, top + 1, z, style.carved());
         set(chunk, x, top + 2, z, b.id() == NARTHEX || b.id() == GATE ? AMETHYST : style.frame().wall());
         set(chunk, x, top + 3, z, ROD);
      } else if (ridge) {
         BlockState crest = Masonry.ridge(1, along, style), tip = Masonry.ridge(2, along, style);
         set(chunk, x, top + 1, z, crest);
         if (tip != null) {
            set(chunk, x, top + 2, z, tip == AMETHYST ? ROD : tip);
         }
      }
   }

   /** The bay of the dormer a column along the eaves belongs to (1 to 6, the window on 3 and 4), or 0. */
   private static int dormerAt(Block b, int x, int z, int side) {
      int along = b.ridgeZ() ? z - b.z1() : x - b.x1(), len = b.ridgeZ() ? b.z2() - b.z1() : b.x2() - b.x1();
      int m = Math.floorMod(along, 12), start = along - m;
      if (b.id() == GATE || b.id() == BAY_W || b.id() == BAY_E || m < 1 || m > 6 || start + 1 < 4 || start + 6 > len - 4) {
         return 0;
      }
      int wx = b.ridgeZ() ? (side < 0 ? b.x1() : b.x2()) + 2 * side : x, wz = b.ridgeZ() ? z : (side < 0 ? b.z1() : b.z2()) + 2 * side;
      return built(wx, wz) ? 0 : m;
   }

   /** One column of the gabled dormers that stand along a roof's eaves, one over every other window bay. */
   static void dormer(ChunkAccess chunk, int x, int z, Block b, double mid, double half, double off, int roofTop) {
      int q = (int) Math.round(half - off), m = q > 3 ? 0 : dormerAt(b, x, z, (b.ridgeZ() ? x : z) < mid ? -1 : 1), e = F + b.eave();
      if (m == 0) {
         return;
      }
      Masonry.Style style = style(b.id());
      if (m == 1 || m == 6) {
         if (q <= 2 && e + 4 > roofTop) {
            set(chunk, x, e + 4, z, ROOF_SLAB.setValue(SlabBlock.TYPE, SlabType.TOP));
         }
      } else if (m == 2 || m == 5) {
         for (int y = roofTop + 1; y <= e + 4; y++) {
            set(chunk, x, y, z, q == 0 ? style.frame().full() : Masonry.DEEP.full());
         }
         if (e + 5 > roofTop) {
            set(chunk, x, e + 5, z, ROOF);
         }
      } else if (q == 0) {
         for (int y = roofTop + 1; y <= e + 6; y++) {
            set(chunk, x, y, z, y <= e + 4 ? Masonry.smoke(0, 9) : y == e + 5 ? style.carved() : ROOF);
         }
      } else if (e + 6 > roofTop) {
         set(chunk, x, e + 6, z, ROOF);
      }
   }

   // ---- the gate ----

   /** The gate's porch and the fighting gallery high over it, on the two columns before the gatehouse's front. */
   static void porch(ChunkAccess chunk, int x, int z) {
      set(chunk, x, F, z, Palace.paving(x, z));
      gateFront(chunk, x, z);
   }

   private static void gateFront(ChunkAccess chunk, int x, int z) {
      Block gate = BLOCKS[0];
      int out = z - gate.z2();
      for (int h = 1; h <= 31; h++) {
         BlockState state = h <= 14 ? porchAt(x, h, out) : h >= 23 ? gallery(x, h, out) : null;
         if (state == null && h > 12 && h < 25) {
            state = front(gate, x, gate.z2(), h, out, 0, 1, 13);
         }
         if (state != null && !state.isAir()) {
            set(chunk, x, F + h, z, state);
         }
      }
   }

   /** The porch: stepped piers, a pointed arch in two orders, a battlement. The way through stays 7 wide and 9 high. */
   private static BlockState porchAt(int x, int h, int out) {
      int ax = Math.abs(x);
      Masonry.Style style = GATEHOUSE;
      Direction to = x > 0 ? Direction.WEST : Direction.EAST;
      BlockState body = Masonry.body(style, x, F + h, 124 + out, h, 999);
      if (ax >= 6) {
         // a sloping buttress on each side of it, up to the tower
         int top = ax == 6 ? 9 - out : 7 - 2 * out;
         if (ax == 6 && out == 2 && h >= 6) {
            return h == 6 ? Masonry.SMOOTH.full() : h == 7 ? LANTERN : null; // the gate's two lamps
         }
         return h > top ? null : h == top ? Masonry.SMOOTH.slope(Direction.NORTH) : body;
      }
      if (h > 14 || h == 14 && out == 1) {
         return null;
      }
      if (h == 14) {
         return Math.floorMod(ax, 3) == 1 ? null : style.band().slab();
      }
      if (h == 13) {
         return out == 1 ? null : Math.floorMod(ax, 3) == 1 ? style.band().slab() : style.frame().full();
      }
      if (h == 12) {
         return out == 2 ? style.band().full() : Masonry.SMOOTH.full();
      }
      int crown = out == 2 ? (ax == 0 ? 11 : ax == 1 ? 10 : ax == 2 ? 9 : ax == 3 ? 7 : 0) : ax <= 2 ? 9 : ax == 3 ? 7 : 0;
      if (h <= crown) {
         return null;
      }
      if (out == 1) {
         return ax == 4 && h < 8 ? Masonry.BLACK.full() : Masonry.SMOOTH.full();
      }
      if (ax >= 4) {
         return h <= 2 ? Masonry.BLACK.full() : h == 3 ? Masonry.SMOOTH.full() : h == 8 ? Masonry.GREY.full() : h == 11 ? style.carved() : ax == 5 ? body : Masonry.SMOOTH.full();
      }
      return h == crown + 1 ? (ax == 0 ? AMETHYST : ax == 3 ? Masonry.GREY.full() : Masonry.GREY.corbel(to.getOpposite())) : h == crown + 2 ? Masonry.GREY.full() : Masonry.SMOOTH.full();
   }

   /** The gallery between the towers: corbels, a wall with loops, battlements. It leaves the upper window its light. */
   private static BlockState gallery(int x, int h, int out) {
      Masonry.Style style = GATEHOUSE;
      Masonry.Spot s = Masonry.straight(x, h, out, Direction.NORTH);
      boolean corbel = Math.floorMod(x + 1, 3) != 2;
      boolean light = x == -1 || x == 0;
      if (h <= 25) {
         int foot = out == 1 ? 23 : 25;
         return light && h < 25 ? null : h < foot || !corbel ? (h == 25 && out == 1 ? Masonry.SMOOTH.full() : null) : h == foot ? Masonry.shelf(s, Masonry.SMOOTH) : Masonry.SMOOTH.full();
      }
      if (h <= 28) {
         boolean loop = (x == 4 || x == -5) && h > 26 || light && h > 25;
         return loop && (light || out == 2) ? null : h == 28 ? (out == 2 ? style.band().full() : Masonry.SMOOTH.full()) : out == 2 ? Masonry.body(style, x, F + h, 126, h, 999) : Masonry.BLACK.full();
      }
      return Masonry.battlement(s.from(-1), 29, 2, style);
   }
}
