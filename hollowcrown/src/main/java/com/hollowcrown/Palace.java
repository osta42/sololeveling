package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * The palace grounds (within Region.PALACE of 0,0): the curtain wall with its drum towers and four gatehouses.
 * Everything is a pure function of the block's place, the same in every world. The centre is left alone for
 * the Spire.
 *
 * SAMPLE STAGE (2026-12-17): only the outer ring is built, in two candidate looks side by side for the owner
 * to choose between: PALE (north-west half) and GREY (south-east half). The interior follows the approved look.
 */
public final class Palace {
   private static final BlockState AIR = Blocks.AIR.defaultBlockState();
   private static final BlockState BRICKS = Blocks.STONE_BRICKS.defaultBlockState(), CRACKED = Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
   private static final BlockState MOSSY = Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), TUFF_BRICKS = Blocks.TUFF_BRICKS.defaultBlockState();
   private static final BlockState ANDESITE = Blocks.ANDESITE.defaultBlockState(), DIORITE = Blocks.DIORITE.defaultBlockState();
   private static final BlockState POLISHED_DIORITE = Blocks.POLISHED_DIORITE.defaultBlockState(), CALCITE = Blocks.CALCITE.defaultBlockState();
   private static final BlockState QUARTZ_BRICKS = Blocks.QUARTZ_BRICKS.defaultBlockState(), CHISELED_QUARTZ = Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState();
   private static final BlockState DEEP_BRICKS = Blocks.DEEPSLATE_BRICKS.defaultBlockState(), COBBLED_DEEP = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
   private static final BlockState CHISELED = Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), COBBLE = Blocks.COBBLESTONE.defaultBlockState();
   private static final BlockState GOLD = Blocks.GOLD_BLOCK.defaultBlockState(), ROD = Blocks.LIGHTNING_ROD.defaultBlockState();
   private static final BlockState MOSS_CARPET = Blocks.MOSS_CARPET.defaultBlockState(), BARS = Blocks.IRON_BARS.defaultBlockState();

   /** One candidate look: wall stone from dark (index 0, the footing) to light (the upper courses), trim, roof. */
   private record Look(BlockState[] ramp, BlockState trim, BlockState carved, BlockState[] paving, BlockState roof, BlockState roofWorn,
         BlockState roofStairs) {
   }

   private static final Look PALE = new Look(
         new BlockState[] {TUFF_BRICKS, BRICKS, BRICKS, ANDESITE, DIORITE, POLISHED_DIORITE, CALCITE, POLISHED_DIORITE, CALCITE, QUARTZ_BRICKS},
         QUARTZ_BRICKS, CHISELED_QUARTZ, new BlockState[] {POLISHED_DIORITE, CALCITE, BRICKS, POLISHED_DIORITE, ANDESITE},
         Blocks.DEEPSLATE_TILES.defaultBlockState(), Blocks.CRACKED_DEEPSLATE_TILES.defaultBlockState(), Blocks.DEEPSLATE_TILE_STAIRS.defaultBlockState());
   private static final Look GREY = new Look(
         new BlockState[] {DEEP_BRICKS, COBBLED_DEEP, TUFF_BRICKS, TUFF_BRICKS, BRICKS, ANDESITE, BRICKS, BRICKS, ANDESITE, BRICKS},
         POLISHED_DIORITE, CHISELED, new BlockState[] {BRICKS, ANDESITE, COBBLE, BRICKS, TUFF_BRICKS},
         Blocks.DARK_PRISMARINE.defaultBlockState(), Blocks.PRISMARINE_BRICKS.defaultBlockState(), Blocks.DARK_PRISMARINE_STAIRS.defaultBlockState());

   /** The outer face of the curtain wall, its thickness, and the height of its wall walk above the ground. */
   public static final int R = Region.PALACE, THICK = 7, WALK = 20;
   /** The palace ground: dead flat (Terrain). Every level of the build is measured from it. */
   private static final int Y0 = Terrain.height(R - 20, 0);
   /** Columns further out than this hold nothing of the palace. */
   private static final int REACH = R + 22;
   /** Nothing is built yet inside this (the interior comes after the look is approved). */
   private static final int INNER = R - 20;

   private static final int ROOFED = 0, BROKEN = 1, OPEN = 2;

   /** A round tower: centre, radius, height of its fighting platform, what is left of its roof. */
   private record Tower(int x, int z, int radius, int top, int roof, boolean grand, int gate) {
   }

   private static final Tower[] TOWERS = new Tower[28];
   // gate g stands on the axis (AX[g], AZ[g]): east, south, west, north
   private static final int[] AX = {1, 0, -1, 0}, AZ = {0, 1, 0, -1};
   private static final Direction[] OUT = {Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.NORTH};
   /** The gatehouse: its drums stand DRUM_V either side of the axis, DRUM_U out; the block between is GATE_HALF wide. */
   private static final int DRUM_U = 303, DRUM_V = 17, GATE_HALF = 9, GATE_BACK = 288, GATE_FRONT = 304, GATE_TOP = 28;
   private static final int[] ARCH = {14, 14, 13, 12, 10}, ORDER = {15, 15, 14, 13, 12, 9};
   private static final String[] CROWN = {"X..X..X", "XX.X.XX", "XXXXXXX", "XXXXXXX"};

   static {
      int n = 0;
      int[] between = {ROOFED, ROOFED, BROKEN, ROOFED, OPEN, ROOFED};
      for (int k = 0; k < 24; k++) {
         if (k % 6 == 0) {
            continue;
         }
         double a = Math.toRadians(k * 15);
         boolean corner = k % 6 == 3;
         TOWERS[n++] = new Tower((int) Math.round((R - 4) * Math.cos(a)), (int) Math.round((R - 4) * Math.sin(a)), corner ? 11 : 9, corner ? 38 : 31,
               between[k % 6], corner, -1);
      }
      for (int g = 0; g < 4; g++) {
         for (int side = -1; side <= 1; side += 2) {
            TOWERS[n++] = new Tower(DRUM_U * AX[g] - side * DRUM_V * AZ[g], DRUM_U * AZ[g] + side * DRUM_V * AX[g], 10, 36, ROOFED, true, g);
         }
      }
   }

   private Palace() {
   }

   static void place(ChunkAccess chunk) {
      int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
      long nearX = x0 <= 0 && x0 + 15 >= 0 ? 0 : Math.min(Math.abs(x0), Math.abs(x0 + 15));
      long nearZ = z0 <= 0 && z0 + 15 >= 0 ? 0 : Math.min(Math.abs(z0), Math.abs(z0 + 15));
      long farX = Math.max(Math.abs(x0), Math.abs(x0 + 15)), farZ = Math.max(Math.abs(z0), Math.abs(z0 + 15));
      if (nearX * nearX + nearZ * nearZ > (long) REACH * REACH || farX * farX + farZ * farZ < (long) INNER * INNER) {
         return;
      }
      for (int x = x0; x < x0 + 16; x++) {
         for (int z = z0; z < z0 + 16; z++) {
            double r = Math.sqrt((double) x * x + (double) z * z);
            if (r > REACH || r < INNER) {
               continue;
            }
            int ground = Terrain.height(x, z);
            // which gate's axis this column lies along, and where on it
            int g = Math.abs(x) >= Math.abs(z) ? (x > 0 ? 0 : 2) : (z > 0 ? 1 : 3);
            int u = x * AX[g] + z * AZ[g], v = -x * AZ[g] + z * AX[g];
            boolean atGate = Math.abs(v) <= GATE_HALF;
            if (!atGate) {
               wall(chunk, x, z, r, ground);
            } else {
               gate(chunk, x, z, g, u, v, ground);
            }
            for (Tower tower : TOWERS) {
               if (Math.abs(x - tower.x) <= tower.radius + 5 && Math.abs(z - tower.z) <= tower.radius + 5) {
                  tower(chunk, tower, x, z, r, ground, tower.gate >= 0 && Math.abs(v) <= 5);
               }
            }
         }
      }
   }

   // ---- the curtain wall ----

   /**
    * One column of the curtain wall. From outside in: a battered (sloping) footing, the wall face with arrow
    * loops, buttress piers that carry a parapet standing one block proud on corbels, the wall walk, a low inner kerb.
    */
   private static void wall(ChunkAccess chunk, int x, int z, double r, int ground) {
      Look look = look(x, z);
      int ring = (int) Math.floor(r);
      double deg = Math.toDegrees(Math.atan2(z, x)) + 360;
      double bay = deg % 15;                       // towers stand every 15 degrees
      double arc = Math.toRadians(deg) * R;        // blocks along the wall
      int step = (int) Math.floor(arc);
      double pier = Math.min(Math.abs(bay - 5), Math.abs(bay - 10)) * Math.PI / 180 * R;
      double loop = Math.min(Math.min(Math.abs(bay - 2.5), Math.abs(bay - 7.5)), Math.abs(bay - 12.5)) * Math.PI / 180 * R;
      if (ring >= R - THICK && ring < R) {
         boolean face = ring == R - 1;
         for (int h = 1; h <= WALK; h++) {
            BlockState state = stone(look, x, Y0 + h, z);
            if (face && (h == 10 || h == WALK - 1)) {
               state = look.trim;
            } else if (face && loop < 0.5 && h >= 12 && h <= 14) {
               state = AIR;
            }
            fill(chunk, x, ground, Y0 + h, z, state, h == 1);
         }
         if (ring == R - THICK) {
            if (Terrain.noise(x / 6.0, z / 6.0, 311) < 0.5) {
               Marks.put(chunk, x, Y0 + WALK + 1, z, stone(look, x, Y0 + WALK + 1, z));
            }
         } else if (Terrain.noise(x / 4.0, z / 4.0, 312) > 0.45) {
            Marks.put(chunk, x, Y0 + WALK + 1, z, MOSS_CARPET);
         }
      } else if (ring >= R && ring < R + 5) {
         int k = ring - R;
         int top = 10 - 2 * k;
         if (pier < 1.6 && k < 3) {
            top = Math.max(top, WALK - 3 - 3 * k);
         }
         for (int h = 1; h <= top; h++) {
            fill(chunk, x, ground, Y0 + h, z, stone(look, x, Y0 + h, z), h == 1);
         }
         if (k == 0) {
            // the parapet stands proud of the face, on corbels
            if (Math.floorMod(step, 2) == 0 || pier < 1.6) {
               Marks.put(chunk, x, Y0 + WALK - 2, z, stone(look, x, Y0 + WALK - 2, z));
            }
            Marks.put(chunk, x, Y0 + WALK - 1, z, look.trim);
            Marks.put(chunk, x, Y0 + WALK, z, stone(look, x, Y0 + WALK, z));
            Marks.put(chunk, x, Y0 + WALK + 1, z, stone(look, x, Y0 + WALK + 1, z));
            boolean fallen = Terrain.noise(x / 5.0, z / 5.0, 313) > 0.5;
            if (Math.floorMod(step, 4) < 2 && !fallen) {
               Marks.put(chunk, x, Y0 + WALK + 2, z, stone(look, x, Y0 + WALK + 2, z));
               Marks.put(chunk, x, Y0 + WALK + 3, z, stone(look, x, Y0 + WALK + 3, z));
            }
         }
      }
   }

   // ---- towers ----

   /** One column of a round tower and its footing; `passage` keeps the footing out of a gate's roadway. */
   private static void tower(ChunkAccess chunk, Tower t, int x, int z, double r, int ground, boolean passage) {
      int dx = x - t.x, dz = z - t.z;
      double d = Math.sqrt(dx * dx + dz * dz);
      Look look = look(t.x, t.z);
      int top = t.top, rad = t.radius;
      double around = Math.atan2(dz, dx);
      int step = (int) Math.floor((around + Math.PI) * (rad + 1));
      if (d <= rad) {
         boolean face = d > rad - 1;
         double slitArc = Math.abs(around / (Math.PI / 4) - Math.rint(around / (Math.PI / 4))) * (Math.PI / 4) * rad;
         for (int h = 1; h <= top; h++) {
            BlockState state = stone(look, x, Y0 + h, z);
            if (face) {
               if (h == 10 || h == top - 5) {
                  state = look.trim;
               } else if (t.grand && h == top - 4) {
                  state = Math.floorMod(step, 4) == 0 ? GOLD : look.carved;
               } else if (slitArc < 0.6 && (h >= 14 && h <= 16 || h >= top - 12 && h <= top - 10)) {
                  state = AIR;
               }
            }
            // the wall walk passes through the tower
            boolean door = t.gate < 0 ? r >= R - 5 && r < R - 2 : d > rad - 2 && r >= R - 5 && r < R - 2;
            if (door && h > WALK && h <= WALK + 3) {
               state = AIR;
            }
            fill(chunk, x, ground, Y0 + h, z, state, h == 1);
         }
         if (face && t.roof != OPEN) {
            // a gallery under the eaves, open between its piers
            for (int h = top + 1; h <= top + 3; h++) {
               if (h == top + 1 || Math.floorMod(step, 4) < 2) {
                  Marks.put(chunk, x, Y0 + h, z, stone(look, x, Y0 + h, z));
               }
            }
         }
      } else if (d <= rad + 5) {
         int k = (int) Math.ceil(d - rad);
         if (!passage) {
            for (int h = 1; h <= 12 - 2 * k; h++) {
               fill(chunk, x, ground, Y0 + h, z, stone(look, x, Y0 + h, z), h == 1);
            }
         }
         if (k == 1) {
            if (Math.floorMod(step, 2) == 0) {
               Marks.put(chunk, x, Y0 + top - 2, z, stone(look, x, Y0 + top - 2, z));
            }
            Marks.put(chunk, x, Y0 + top - 1, z, look.trim);
            Marks.put(chunk, x, Y0 + top, z, stone(look, x, Y0 + top, z));
            Marks.put(chunk, x, Y0 + top + 1, z, stone(look, x, Y0 + top + 1, z));
            boolean fallen = t.roof == OPEN && Terrain.noise(x / 4.0, z / 4.0, 314) > 0.35;
            if (Math.floorMod(step, 4) < 2 && !fallen) {
               Marks.put(chunk, x, Y0 + top + 2, z, stone(look, x, Y0 + top + 2, z));
               Marks.put(chunk, x, Y0 + top + 3, z, stone(look, x, Y0 + top + 3, z));
            }
         }
      }
      if (t.roof == OPEN) {
         return;
      }
      // a steep cone with eaves that overhang the parapet; a broken one has lost its top and one side
      double eave = rad + 2.6;
      int rise = (int) Math.round(1.7 * eave);
      if (d <= eave) {
         int base = Y0 + top + 4;
         int peak = base + (int) (rise * (1 - d / eave));
         double lean = Math.cos(t.x * 0.7 + t.z * 1.3), tilt = Math.sin(t.x * 0.7 + t.z * 1.3);
         for (int y = Math.max(base, peak - 2); y <= peak; y++) {
            if (t.roof == BROKEN && dx * lean + dz * tilt + (y - base) * 1.1 + 3 * Terrain.noise(x / 3.0 + y / 4.0, z / 3.0, 315) > 3) {
               continue;
            }
            Marks.put(chunk, x, y, z, (hash(x, y, z) & 15) < 3 ? look.roofWorn : look.roof);
         }
         if (dx == 0 && dz == 0 && t.roof == ROOFED) {
            Marks.put(chunk, x, peak + 1, z, GOLD);
            Marks.put(chunk, x, peak + 2, z, ROD);
         }
      }
   }

   // ---- gatehouses ----

   /**
    * One column of the block between a gate's two drums: the roadway under an arch in two stepped orders, a
    * portcullis hauled half up, the crown in gold in a sunk panel over the arch, a parapet on corbels front
    * and back, and a pitched roof. `u` runs outwards along the gate's axis, `v` across it.
    */
   private static void gate(ChunkAccess chunk, int x, int z, int g, int u, int v, int ground) {
      Look look = look(AX[g] * R, AZ[g] * R);
      int side = Math.abs(v);
      if (side <= 5 && u >= GATE_BACK - 4 && u <= R + 14) {
         BlockState[] paving = look.paving;
         Marks.put(chunk, x, ground, z, paving[(hash(x, 7, z) >>> 4) % paving.length]);
      }
      if (u < GATE_BACK - 1 || u > GATE_FRONT + 1) {
         return;
      }
      int top = Y0 + GATE_TOP;
      if (u == GATE_BACK - 1 || u == GATE_FRONT + 1) {
         // the parapets, proud of the wall on corbels
         if (v % 2 == 0) {
            Marks.put(chunk, x, top - 2, z, stone(look, x, top - 2, z));
         }
         Marks.put(chunk, x, top - 1, z, look.trim);
         Marks.put(chunk, x, top, z, stone(look, x, top, z));
         Marks.put(chunk, x, top + 1, z, stone(look, x, top + 1, z));
         if ((side + 1) / 2 % 2 == 0) {
            Marks.put(chunk, x, top + 2, z, stone(look, x, top + 2, z));
            Marks.put(chunk, x, top + 3, z, stone(look, x, top + 3, z));
         }
         return;
      }
      boolean front = u == GATE_FRONT, back = u == GATE_BACK;
      boolean order = u >= GATE_FRONT - 1 || u <= GATE_BACK + 1;
      for (int h = 1; h <= GATE_TOP; h++) {
         int y = Y0 + h;
         boolean open = side <= 4 && h <= ARCH[side] || order && side <= 5 && h <= ORDER[side];
         BlockState state;
         if (open) {
            state = u == GATE_FRONT - 5 && h >= 8 ? bars(g) : AIR;
         } else {
            state = stone(look, x, y, z);
            if (front || back) {
               boolean rim = side <= 5 ? h == ORDER[side] + 1 : side == 6 && h <= 10;
               if (rim || h == 17) {
                  state = look.trim;
               }
               if (front && side <= 4 && h >= 18 && h <= 25) {
                  state = AIR; // the sunk panel
               }
            } else if (u == GATE_FRONT - 1 && side <= 4 && h >= 18 && h <= 25) {
               int row = 24 - h;
               state = row >= 0 && row < CROWN.length && side <= 3 && CROWN[row].charAt(v + 3) == 'X' ? GOLD : look.carved;
            }
         }
         if (state == AIR) {
            Marks.put(chunk, x, y, z, AIR);
         } else {
            fill(chunk, x, ground, y, z, state, h == 1);
         }
      }
      // the roof: a ridge across the gate, between the drums
      int mid = (GATE_BACK + GATE_FRONT) / 2, off = Math.abs(u - mid);
      if (off <= 6) {
         int y = top + 1 + (6 - off);
         if (off == 0) {
            Marks.put(chunk, x, y, z, look.roof);
         } else {
            Direction up = u < mid ? OUT[g] : OUT[g].getOpposite();
            Marks.put(chunk, x, y, z, look.roofStairs.setValue(StairBlock.FACING, up));
            Marks.put(chunk, x, y - 1, z, (hash(x, y, z) & 15) < 3 ? look.roofWorn : look.roof);
         }
      }
   }

   private static BlockState bars(int g) {
      return AX[g] != 0 ? BARS.setValue(CrossCollisionBlock.NORTH, true).setValue(CrossCollisionBlock.SOUTH, true)
            : BARS.setValue(CrossCollisionBlock.EAST, true).setValue(CrossCollisionBlock.WEST, true);
   }

   // ---- stone ----

   /** Which candidate look a spot is built in (sample stage: the two halves either side of the NE-SW diagonal). */
   private static Look look(int x, int z) {
      return x + z < 0 ? PALE : GREY;
   }

   /**
    * Wall stone: darkest and mossiest at the footing, lightening up the wall, in soft clumps with streaks
    * running down the face, so no course is a flat band and no single block repeats over a long run.
    */
   private static BlockState stone(Look look, int x, int y, int z) {
      int h = y - Y0, bits = hash(x, y, z);
      double v = 0.12 + 0.62 * Terrain.smooth(0, 16, h) + 0.20 * Terrain.noise(x / 8.0 + y / 11.0, z / 8.0 - y / 11.0, 301)
            + 0.10 * Terrain.noise(x / 1.9, z / 1.9, 302) + 0.07 * ((bits & 255) / 255.0 - 0.5);
      BlockState[] ramp = look.ramp;
      BlockState state = ramp[Math.max(0, Math.min(ramp.length - 1, (int) (v * ramp.length)))];
      if (state == BRICKS) {
         int k = (bits >>> 8) % 12;
         return k == 0 ? CRACKED : k < 5 && h < 8 ? MOSSY : state;
      }
      return state;
   }

   /** Sets a block; the lowest one of a column is carried down to the ground wherever that lies lower. */
   private static void fill(ChunkAccess chunk, int x, int ground, int y, int z, BlockState state, boolean lowest) {
      Marks.put(chunk, x, y, z, state);
      if (lowest) {
         for (int below = y - 1; below > ground; below--) {
            Marks.put(chunk, x, below, z, state);
         }
      }
   }

   private static int hash(int x, int y, int z) {
      int h = x * 0x27D4EB2D ^ y * 0x9E3779B1 ^ z * 0x165667B1;
      h ^= h >>> 15;
      h *= 0x85EBCA6B;
      return (h ^ h >>> 13) & 0x7FFFFFFF;
   }
}
