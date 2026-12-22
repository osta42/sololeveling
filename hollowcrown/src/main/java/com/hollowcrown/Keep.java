package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * The keep: the great castle in the middle of the grounds, where the terraced hill stood (owner 2026-12-22: "a huge
 * multiroom castle in the same style there instead" of the big Spire; whole and abandoned; accents amethyst, Claude's
 * pick).
 *
 * A square of four ranges, 201 blocks a side, on a stepped plinth, round an open court where the small Spire
 * stands. Each range is three storeys under a steep roof: a corridor on the court side, and off it three rooms
 * with a great corner room at each end, sixteen rooms to a storey. The middle room of each range is an entrance
 * hall on the ground and one great room two storeys high above it. Stairs climb in the corridors. A round tower
 * stands on each corner and a gatehouse before each door.
 *
 * Everything is one function of a column, like the rest of the palace: `u` is how far out the column lies along
 * its gate's axis (the larger of |x| and |z|), `v` how far to the side.
 */
final class Keep {
   /** Half the keep's side, half the plinth's, and the last ring of the plinth's steps. */
   static final int HALF = 100, PLINTH = 112, REACH = 120;
   /** The plinth's height, a storey's height (floor to floor) and the height of the eaves above the ground floor. */
   static final int RISE = 8, S = 12, TOP = 3 * S;
   private static final int COURT = 40, TOWER = 96, TOWER_R = 15, TOWER_TOP = 64, GATE_OUT = 108, GATE_HALF = 12, GATE_TOP = 50;

   private static final BlockState FILL = Blocks.DEEPSLATE.defaultBlockState(), TRIM = Blocks.POLISHED_TUFF.defaultBlockState();
   private static final BlockState FLOOR_A = Blocks.POLISHED_DEEPSLATE.defaultBlockState(), FLOOR_B = Blocks.DEEPSLATE_TILES.defaultBlockState();
   private static final BlockState PILLAR = Blocks.POLISHED_BASALT.defaultBlockState(), CARVED = Blocks.CHISELED_DEEPSLATE.defaultBlockState();
   private static final BlockState GLASS = Blocks.PURPLE_STAINED_GLASS.defaultBlockState(), AMETHYST = Blocks.AMETHYST_BLOCK.defaultBlockState();
   private static final BlockState ROOF = Blocks.DEEPSLATE_TILES.defaultBlockState(), ROOF_SLAB = Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState();
   private static final BlockState STEP = Blocks.POLISHED_DEEPSLATE_STAIRS.defaultBlockState(), AIR = Blocks.AIR.defaultBlockState();
   private static final BlockState HANGING = Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
   private static final BlockState GLOW = Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState();
   private static final BlockState LANTERN = Blocks.SOUL_LANTERN.defaultBlockState(), ROD = Blocks.LIGHTNING_ROD.defaultBlockState();
   private static final Direction[] OUT = {Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.NORTH};
   /** The way `v` grows at each gate. */
   private static final Direction[] ALONG = {Direction.SOUTH, Direction.WEST, Direction.NORTH, Direction.EAST};

   private Keep() {
   }

   static void column(ChunkAccess chunk, int x, int z, int g, int u, int v) {
      int side = Math.abs(v), y0 = Palace.Y0, k0 = y0 + RISE;
      int ax = Math.abs(x), az = Math.abs(z);
      if (u > PLINTH) {
         // the plinth's steps, all the way round; on the four axes they are a proper stair
         int top = RISE - (u - PLINTH);
         for (int h = 1; h < top; h++) {
            Marks.put(chunk, x, y0 + h, z, stone(x, y0 + h, z, 0));
         }
         if (top >= 1) {
            Marks.put(chunk, x, y0 + top, z, side <= 7 ? STEP.setValue(StairBlock.FACING, OUT[g].getOpposite()) : side == 8 ? TRIM : stone(x, y0 + top, z, 0));
         }
         return;
      }
      for (int h = 1; h < RISE; h++) {
         Marks.put(chunk, x, y0 + h, z, u >= PLINTH - 1 ? stone(x, y0 + h, z, 0) : FILL);
      }
      double td = Math.hypot(ax - TOWER, az - TOWER);
      if (td <= TOWER_R + 2.5) {
         towerRoof(chunk, x, z, k0, td);
      }
      if (td <= TOWER_R + 0.5) {
         tower(chunk, x, z, k0, ax, az, td);
         return;
      }
      if (u > HALF) {
         Marks.put(chunk, x, k0, z, u == PLINTH || side <= 7 && side >= 6 ? TRIM : Palace.paving(x, z));
         if (side <= GATE_HALF && u <= GATE_OUT) {
            gatehouse(chunk, x, z, k0, u, side);
         } else if (u <= HALF + 2 && side % 11 == 0 && side < 80) {
            // a buttress between every pair of windows, stepping back as it rises
            int top = u == HALF + 1 ? TOP - 2 : TOP - 14;
            for (int h = 1; h <= top; h++) {
               Marks.put(chunk, x, k0 + h, z, h == top ? TRIM : stone(x, k0 + h, z, h > top - 3 ? 0.7 : 0));
            }
         } else if (u == PLINTH - 2 && side % 16 == 12 && side < PLINTH - 6) {
            lamp(chunk, x, z, k0);
         }
         return;
      }
      if (u <= COURT) {
         // the court: the Spire lays its own plaza over the middle
         Marks.put(chunk, x, k0, z, side == 0 || u == COURT || u == COURT - 4 ? TRIM : Palace.paving(x, z));
         return;
      }
      Marks.put(chunk, x, k0, z, floor(u, side));
      body(chunk, x, z, g, u, v, side, k0);
      roof(chunk, x, z, u, side, k0);
   }

   /** The keep is darker than the curtain wall: its stone only lightens to weathered brick near the eaves. */
   private static BlockState stone(int x, int y, int z, double wet) {
      return Palace.dark(x, y, z, wet, (y - Palace.Y0) * 2 / 5);
   }

   private static BlockState floor(int u, int side) {
      if (u % 7 == 5 && side % 7 == 3) {
         // glowing stones set in every floor: big rooms stay dim, never black
         return GLOW;
      }
      return u >= 44 && u <= 51 ? ((u + side) / 2 % 2 == 0 ? FLOOR_A : FLOOR_B) : (u / 3 + side / 3) % 2 == 0 ? FLOOR_A : FLOOR_B;
   }

   /** A door's opening: five wide, under a stepped head. `off` is how far the column is from the door's middle. */
   private static boolean door(int off, int hh) {
      return off <= 2 && hh <= (off == 2 ? 5 : off == 1 ? 6 : 7);
   }

   /** One column of the ranges, from the ground floor to the eaves. */
   private static void body(ChunkAccess chunk, int x, int z, int g, int u, int v, int side, int k0) {
      boolean outer = u >= 97, court = u <= 43, corridorWall = u == 52 || u == 53, room = u >= 54 && u <= 96;
      boolean cross = room && (side == 17 || side == 18 || side == 52 || side == 53);
      boolean lane = u >= 44 && u <= 46, centre = room && side <= 16;
      boolean pillar = room && (u == 64 || u == 86) && (side == 8 || side == 27 || side == 43 || side == 64 || side == 86);
      int nearDoor = Math.min(side, Math.abs(side - 35));
      boolean windowed = (side % 11 == 5 || side % 11 == 6) && !(side >= 13 && side <= 22) && !(side >= 48 && side <= 57) && side < 80;
      for (int h = 1; h <= TOP; h++) {
         int k = (h - 1) / S, hh = h - k * S, y = k0 + h;
         BlockState state = null;
         if (pillar) {
            state = hh == 11 ? GLOW : hh == 1 || hh == 10 ? CARVED : hh == 12 && !(centre && k == 1) ? FLOOR_A : PILLAR;
         } else if (outer) {
            if (k == 0 && side <= 3 && hh <= (side == 3 ? 6 : 8) || k >= 1 && side <= 1 && hh <= 5) {
               state = AIR;
            } else if (windowed && hh >= (k == 0 ? 6 : 3) && hh <= 9) {
               state = u == 99 ? GLASS : AIR;
            } else {
               state = u == HALF && hh == 12 ? TRIM : u == HALF && k == 0 && side == 4 && hh <= 8 ? PILLAR : stone(x, y, z, 0);
            }
         } else if (court) {
            int bay = side % 8;
            if (k == 0 && (side <= 2 && hh <= 7 || bay >= 3 && bay <= 5 && hh <= (bay == 4 ? 7 : 6))) {
               state = AIR;
            } else if (k >= 1 && bay == 4 && hh >= 3 && hh <= 8) {
               state = u == 42 ? GLASS : AIR;
            } else {
               state = u == 41 && hh == 12 ? TRIM : stone(x, y, z, 0);
            }
         } else if (corridorWall) {
            boolean opens = door(nearDoor, hh) && !(k == 2 && side <= 2);
            state = opens ? AIR : hh == 12 ? FLOOR_A : stone(x, y, z, 0);
         } else if (cross) {
            boolean opens = door(Math.abs(u - 75), hh) && !(k == 2 && side < 20);
            state = opens ? AIR : hh == 12 ? FLOOR_A : stone(x, y, z, 0);
         } else if (lane && k == 0 && v >= 8 && v <= 19 || lane && k == 1 && v >= 22 && v <= 33) {
            // a flight of the stair: twelve steps up to the next storey, solid beneath
            int i = v - (k == 0 ? 8 : 22);
            state = hh <= i ? stone(x, y, z, 0) : hh == i + 1 ? STEP.setValue(StairBlock.FACING, ALONG[g]) : null;
         } else if (hh == 12) {
            boolean well = lane && (k == 0 && v >= 8 && v <= 19 || k == 1 && v >= 22 && v <= 33);
            boolean tall = centre && k == 1;
            state = well || tall ? null : u == 48 && side % 12 == 6 ? GLOW : floor(u, side);
         } else if (hh == 11) {
            boolean corridorLight = u == 49 && side % 6 == 0;
            boolean roomLight = room && u % 9 == 3 && (side % 9 == 8 || side == 0) && !(centre && k == 1);
            state = corridorLight || roomLight ? HANGING : null;
         } else if (hh == 1 && centre && k == 1 && u % 9 == 3 && (side == 15 || side == 7)) {
            state = LANTERN;
         }
         if (state != null) {
            Marks.put(chunk, x, y, z, state);
         }
      }
   }

   /** The parapets on the outer wall and round the court, and between them the steep roof with its ridge down the middle. */
   private static void roof(ChunkAccess chunk, int x, int z, int u, int side, int k0) {
      int eave = k0 + TOP;
      if (u >= 97) {
         for (int h = 1; h <= 3; h++) {
            Marks.put(chunk, x, eave + h, z, h == 3 && u < HALF ? Palace.paving(x, z) : stone(x, eave + h, z, h == 3 ? 0.6 : 0));
         }
         if (u == HALF) {
            Marks.put(chunk, x, eave + 4, z, stone(x, eave + 4, z, 0.8));
            if (side % 4 < 2) {
               Marks.put(chunk, x, eave + 5, z, stone(x, eave + 5, z, 1));
            }
         }
         return;
      }
      if (u <= 43) {
         for (int h = 1; h <= 2; h++) {
            Marks.put(chunk, x, eave + h, z, stone(x, eave + h, z, h == 2 ? 0.6 : 0));
         }
         if (u == 41 && side % 4 < 2) {
            Marks.put(chunk, x, eave + 3, z, stone(x, eave + 3, z, 1));
         }
         return;
      }
      double rise = (26.5 - Math.abs(u - 70)) * 0.8;
      int top = eave + 1 + (int) Math.floor(rise);
      for (int y = Math.max(eave + 1, top - 1); y <= top; y++) {
         Marks.put(chunk, x, y, z, u == 70 ? TRIM : ROOF);
      }
      if (rise - Math.floor(rise) >= 0.5 && u != 70) {
         Marks.put(chunk, x, top + 1, z, ROOF_SLAB);
      }
      if (u == 70 && side % 12 == 0) {
         Marks.put(chunk, x, top + 1, z, AMETHYST);
         Marks.put(chunk, x, top + 2, z, ROD);
      }
   }

   /** One column of a corner tower: a round shell with a floor at every storey, open to the keep's corner room. */
   private static void tower(ChunkAccess chunk, int x, int z, int k0, int ax, int az, double td) {
      boolean inside = ax <= TOWER && az <= TOWER;
      if (td > TOWER_R - 2.5) {
         for (int h = 0; h <= TOWER_TOP; h++) {
            int hh = h % S, y = k0 + h;
            boolean slit = !inside && (ax == TOWER || az == TOWER) && h > S && hh >= 4 && hh <= 8;
            boolean opens = inside && Math.abs(ax - az) <= 2 && h >= 1 && h <= TOP && hh >= 1 && hh <= (Math.abs(ax - az) == 2 ? 5 : 6);
            BlockState state = slit || opens ? AIR : h == TOWER_TOP - 6 && td > TOWER_R - 0.5 ? AMETHYST
                  : (h == TOP || h == TOWER_TOP - 4 || h == TOWER_TOP - 8) && td > TOWER_R - 0.5 ? TRIM : stone(x, y, z, h > TOWER_TOP - 4 ? 0.7 : 0);
            Marks.put(chunk, x, y, z, state);
         }
         return;
      }
      for (int h = 0; h <= TOWER_TOP - S; h++) {
         BlockState state = h % S == 0 ? ((ax + az) / 2 % 2 == 0 ? FLOOR_A : FLOOR_B) : h % S == 11 && td < 0.8 ? HANGING : AIR;
         Marks.put(chunk, x, k0 + h, z, state);
      }
   }

   /** The cone on a corner tower: a tiled shell with overhanging eaves, an amethyst finial and a rod. */
   private static void towerRoof(ChunkAccess chunk, int x, int z, int k0, double td) {
      double reach = TOWER_R + 2.5;
      int base = k0 + TOWER_TOP, top = base + (int) Math.round((reach - td) * 2.1);
      for (int y = Math.max(base + (td > TOWER_R + 0.5 ? -1 : 1), top - 3); y <= top; y++) {
         Marks.put(chunk, x, y, z, ROOF);
      }
      if (td < 0.8) {
         Marks.put(chunk, x, top + 1, z, AMETHYST);
         Marks.put(chunk, x, top + 2, z, AMETHYST);
         Marks.put(chunk, x, top + 3, z, ROD);
      }
   }

   /** One column of a gatehouse: a tall block standing out before the door, the way through under a great window. */
   private static void gatehouse(ChunkAccess chunk, int x, int z, int k0, int u, int side) {
      boolean wall = side >= GATE_HALF - 2 || u >= GATE_OUT - 2, face = u == GATE_OUT || side == GATE_HALF;
      for (int h = 1; h <= GATE_TOP; h++) {
         int y = k0 + h;
         BlockState state;
         if (side <= 3 && h <= (side == 3 ? 6 : 8)) {
            state = AIR;
         } else if (wall) {
            if (u >= GATE_OUT - 2 && side <= 1 && h >= 16 && h <= 32) {
               state = u == GATE_OUT - 1 ? GLASS : AIR;
            } else if (u == GATE_OUT && (side == 2 && h >= 15 && h <= 33 || side <= 2 && (h == 15 || h == 33) || side == 0 && (h == 9 || h == 10))) {
               state = AMETHYST;
            } else if (u == GATE_OUT && side == 4 && h <= 8) {
               state = PILLAR;
            } else {
               state = face && (h % S == 0 || h == GATE_TOP) ? TRIM : stone(x, y, z, h > GATE_TOP - 4 ? 0.7 : 0);
            }
         } else {
            state = h % S == 0 || h == GATE_TOP - 2 ? FLOOR_A : h == 11 && side == 0 && u == 103 ? HANGING : AIR;
         }
         Marks.put(chunk, x, y, z, state);
      }
      if (face) {
         Marks.put(chunk, x, k0 + GATE_TOP + 1, z, stone(x, k0 + GATE_TOP + 1, z, 0.8));
         if ((side + u) % 4 < 2) {
            Marks.put(chunk, x, k0 + GATE_TOP + 2, z, stone(x, k0 + GATE_TOP + 2, z, 1));
         }
      }
   }

   /** A lamp post on the plinth's edge. */
   private static void lamp(ChunkAccess chunk, int x, int z, int k0) {
      Marks.put(chunk, x, k0 + 1, z, TRIM);
      Marks.put(chunk, x, k0 + 2, z, PILLAR);
      Marks.put(chunk, x, k0 + 3, z, PILLAR);
      Marks.put(chunk, x, k0 + 4, z, CARVED);
      Marks.put(chunk, x, k0 + 5, z, LANTERN);
   }
}
