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
               state = b.id() == GATE && z == b.z2() && ax <= 3 && h >= 6 ? BARS : h == level ? PLANKS : AIR;
            } else if (airy && bay && outer && (hh == 2 || hh == head + 1) && hh < tall) {
               state = TRIM;
            } else if (airy && bay && hh >= 3 && hh <= Math.max(7, tall - 4) && hh < tall) {
               state = outer ? AIR : tall > 12 ? stained(x, F + h, z) : STAINED[0]; // set back one block: a deep reveal
            } else {
               state = outer && h == next ? TRIM : stone(x, F + h, z, 0);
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
               return zWall && z < 104 && (ax == 18 || ax == 19) && k == 0 && hh <= 3 || xWall && (z == 103 || z == 104) && hh <= 3;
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

   /** A steep gable roof with its end walls, an amethyst-studded ridge and a small window in each gable. */
   static void roof(ChunkAccess chunk, int x, int z, Block b) {
      double mid = b.ridgeZ() ? (b.x1() + b.x2()) / 2.0 : (b.z1() + b.z2()) / 2.0, half = b.ridgeZ() ? (b.x2() - b.x1()) / 2.0 : (b.z2() - b.z1()) / 2.0;
      double off = Math.abs((b.ridgeZ() ? x : z) - mid);
      double rise = (half + 1 - off) * 1.3;
      int top = F + b.eave() + (int) Math.floor(rise);
      int end = b.ridgeZ() ? Math.min(z - b.z1(), b.z2() - z) : Math.min(x - b.x1(), b.x2() - x);
      boolean ridge = off < 0.6;
      if (end <= 1) {
         for (int y = F + b.eave() + 1; y <= top - 2; y++) {
            int up = y - F - b.eave();
            boolean window = off <= 1 && up >= 3 && up <= Math.min(10, (int) (half * 1.3) - 5);
            set(chunk, x, y, z, window ? (end == 0 ? AIR : stained(x, y, z)) : end == 0 && off <= 2 && up == Math.min(11, (int) (half * 1.3) - 4) ? AMETHYST : stone(x, y, z, 0.3));
         }
      }
      for (int y = Math.max(F + b.eave() + 1, top - 1); y <= top; y++) {
         set(chunk, x, y, z, ridge ? TRIM : ROOF);
      }
      if (rise - Math.floor(rise) >= 0.5 && !ridge) {
         set(chunk, x, top + 1, z, ROOF_SLAB);
      }
      if (end == 0) {
         // a raised coping up each gable
         set(chunk, x, top + 1, z, TRIM);
         set(chunk, x, top + 2, z, SLAB);
      }
      dormer(chunk, x, z, b, mid, half, off, top);
      if ((x == b.x1() || x == b.x2()) && (z == b.z1() || z == b.z2()) && towerAt(x, z) == null) {
         for (int h = 1; h <= 8; h++) {
            set(chunk, x, F + b.eave() + h, z, h == 8 ? AMETHYST : h == 1 ? CARVED : PILLAR);
         }
      }
      if (ridge && (end == 0 || Math.floorMod(b.ridgeZ() ? z : x, 8) == 0)) {
         set(chunk, x, top + 1, z, AMETHYST);
         set(chunk, x, top + 2, z, end == 0 ? AMETHYST : ROD);
         if (end == 0) {
            set(chunk, x, top + 3, z, ROD);
         }
      }
   }

   /** One column of the gabled dormers that stand along a roof's eaves, one over every other window bay. */
   static void dormer(ChunkAccess chunk, int x, int z, Block b, double mid, double half, double off, int roofTop) {
      int q = (int) Math.round(half - off), along = b.ridgeZ() ? z - b.z1() : x - b.x1(), len = b.ridgeZ() ? b.z2() - b.z1() : b.x2() - b.x1();
      int m = Math.floorMod(along, 12), start = along - m;
      if (b.id() == GATE || b.id() == BAY_W || b.id() == BAY_E || q > 3 || m < 1 || m > 6 || start + 1 < 4 || start + 6 > len - 4) {
         return;
      }
      int side = (b.ridgeZ() ? x : z) < mid ? -1 : 1;
      int wx = b.ridgeZ() ? (side < 0 ? b.x1() : b.x2()) + 2 * side : x, wz = b.ridgeZ() ? z : (side < 0 ? b.z1() : b.z2()) + 2 * side;
      if (built(wx, wz)) {
         return;
      }
      int e = F + b.eave();
      if (m == 1 || m == 6) {
         if (q <= 2 && e + 4 > roofTop) {
            set(chunk, x, e + 4, z, ROOF_SLAB.setValue(SlabBlock.TYPE, SlabType.TOP));
         }
      } else if (m == 2 || m == 5) {
         for (int y = roofTop + 1; y <= e + 4; y++) {
            set(chunk, x, y, z, stone(x, y, z, 0.3));
         }
         if (e + 5 > roofTop) {
            set(chunk, x, e + 5, z, ROOF);
         }
      } else if (q == 0) {
         for (int y = roofTop + 1; y <= e + 6; y++) {
            set(chunk, x, y, z, y <= e + 4 ? STAINED[0] : y == e + 5 ? TRIM : ROOF);
         }
      } else if (e + 6 > roofTop) {
         set(chunk, x, e + 6, z, ROOF);
      }
   }

   /**
    * If this open column lies against a block's outer wall: {the block's eave, steps out (1 or 2), blocks along the wall,
    * the way out in x, the way out in z}. Two steps out counts only where a buttress stands (every six blocks).
    */
   static int[] face(int x, int z) {
      if (Math.abs(x) <= 28 && z >= 12 && z <= 97) {
         return null;
      }
      for (int out = 1; out <= 2; out++) {
         for (Block b : BLOCKS) {
            if (b.id() == GATE || b.id() == NARTHEX || b.id() == BAY_W || b.id() == BAY_E) {
               continue;
            }
            boolean inZ = z > b.z1() && z < b.z2(), inX = x > b.x1() && x < b.x2();
            int ox = inZ && x == b.x1() - out ? -1 : inZ && x == b.x2() + out ? 1 : 0, oz = inX && z == b.z1() - out ? -1 : inX && z == b.z2() + out ? 1 : 0;
            if (ox == 0 && oz == 0) {
               continue;
            }
            int along = ox != 0 ? z - b.z1() : x - b.x1();
            if (out == 1 || Math.floorMod(along, 6) == 0 && !built(x - ox, z - oz)) {
               return new int[] {b.eave(), out, along, ox, oz};
            }
         }
      }
      return null;
   }

   /** What stands out from an outer wall: stepped buttresses, plinth, sills and hoods, cornice. */
   static void facade(ChunkAccess chunk, int x, int z, int[] face) {
            int eave = face[0], ox = face[3], oz = face[4];
            Direction in = ox < 0 ? Direction.EAST : ox > 0 ? Direction.WEST : oz < 0 ? Direction.SOUTH : Direction.NORTH;
            BlockState slope = STEP.setValue(StairBlock.FACING, in), under = slope.setValue(StairBlock.HALF, net.minecraft.world.level.block.state.properties.Half.TOP);
            boolean pier = Math.floorMod(face[2], 6) == 0;
            if (face[1] == 2) {
               // the lower stage of a buttress, weathered back to the upper one
               int top = Math.max(5, eave / 3);
               for (int h = 0; h < top; h++) {
                  set(chunk, x, F + h, z, stone(x, F + h, z, 0));
               }
               set(chunk, x, F + top, z, slope);
            } else if (pier) {
               int foot = eave - 2;
               for (int h = 0; h <= foot + 5; h++) {
                  set(chunk, x, F + h, z, h > foot ? (h == foot + 5 ? AMETHYST : PILLAR) : h == foot ? CARVED : stone(x, F + h, z, h > foot - 4 ? 0.7 : 0));
               }
            } else {
               set(chunk, x, F, z, stone(x, F, z, 0));
               set(chunk, x, F + 1, z, stone(x, F + 1, z, 0));
               set(chunk, x, F + 2, z, slope);
               set(chunk, x, F + eave, z, under);
               int bay = Math.floorMod(face[2], 6);
               if ((bay == 2 || bay == 5) && !built(x + 2 * ox, z + 2 * oz) && !built(x + 4 * ox, z + 4 * oz)) {
                  // a slim shaft each side of every window, from the plinth to the cornice
                  for (int h = 3; h < eave; h++) {
                     set(chunk, x, F + h, z, SHAFT);
                  }
               }
               if ((bay == 3 || bay == 4) && !built(x + 2 * ox, z + 2 * oz) && !built(x + 4 * ox, z + 4 * oz)) {
                  for (int l = 0; l < eave; l += 10) {
                     if (l > 0) {
                        set(chunk, x, F + l + 2, z, under);
                     }
                     set(chunk, x, F + l + 8, z, slope);
                  }
               }
            }
   }

   /** The gate's porch. */
   static void porch(ChunkAccess chunk, int x, int z) {
      int ax = Math.abs(x);
         // the gate's porch: piers and a deep arch standing out from the gatehouse, a corbelled parapet over it
         set(chunk, x, F, z, Palace.paving(x, z));
         BlockState under = STEP.setValue(StairBlock.FACING, Direction.NORTH).setValue(StairBlock.HALF, net.minecraft.world.level.block.state.properties.Half.TOP);
         if (z == 126) {
            if (ax >= 4) {
               for (int h = 1; h <= 6; h++) {
                  set(chunk, x, F + h, z, h == 6 ? STEP.setValue(StairBlock.FACING, Direction.NORTH) : stone(x, F + h, z, 0));
               }
            }
            return;
         }
         for (int h = ax >= 4 ? 1 : ax == 3 ? 8 : 10; h <= 12; h++) {
            set(chunk, x, F + h, z, h == 12 ? SLAB : ax == 3 && h == 8 || ax < 3 && h == 10 ? (ax == 0 ? AMETHYST : under) : h == 11 ? TRIM : ax == 5 ? PILLAR : stone(x, F + h, z, 0));
         }
         for (int h = 25; h <= 29; h++) {
            if (h < 29 || ax % 2 == 1) {
               set(chunk, x, F + h, z, h == 25 ? under : h == 28 ? TRIM : stone(x, F + h, z, 0.6));
            }
         }
   }
}
