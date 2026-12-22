package com.hollowcrown;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * The palace grounds (within Region.PALACE of 0,0), abandoned: pale stone, dark slate roofs, gold kept for the
 * crown. From outside in: the curtain wall with drum towers and four gatehouses; the outer ward with four
 * avenues, overgrown gardens with fountains, and ruined service buildings; a ring of columns with an arch on
 * each avenue; the inner court with four great halls. In the middle a terraced hill, 70 blocks high, carries the Spire: the halls stand on its middle tier.
 *
 * Everything is a pure function of the block's place, the same in every world. Look approved by the owner on
 * 2026-12-17 ("Pale, slate roofs"); layout as in docs/hollow-crown-palace-plan.svg.
 */
public final class Palace {
   private static final BlockState AIR = Blocks.AIR.defaultBlockState();
   private static final BlockState BRICKS = Blocks.STONE_BRICKS.defaultBlockState(), CRACKED = Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
   private static final BlockState MOSSY = Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), TUFF_BRICKS = Blocks.TUFF_BRICKS.defaultBlockState();
   private static final BlockState ANDESITE = Blocks.ANDESITE.defaultBlockState(), DIORITE = Blocks.TUFF.defaultBlockState();
   private static final BlockState POLISHED_DIORITE = Blocks.POLISHED_DEEPSLATE.defaultBlockState(), CALCITE = Blocks.TUFF_BRICKS.defaultBlockState();
   private static final BlockState QUARTZ_BRICKS = Blocks.POLISHED_TUFF.defaultBlockState(), CARVED = Blocks.CHISELED_DEEPSLATE.defaultBlockState();
   private static final BlockState PILLAR = Blocks.POLISHED_BASALT.defaultBlockState(), QUARTZ_SLAB = Blocks.TUFF_BRICK_SLAB.defaultBlockState();
   private static final BlockState COBBLE = Blocks.COBBLESTONE.defaultBlockState(), MOSSY_COBBLE = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
   private static final BlockState GRAVEL = Blocks.GRAVEL.defaultBlockState(), COARSE = Blocks.COARSE_DIRT.defaultBlockState();
   private static final BlockState MOSS = Blocks.MOSS_BLOCK.defaultBlockState(), MOSS_CARPET = Blocks.MOSS_CARPET.defaultBlockState();
   private static final BlockState DARK_TILE = Blocks.POLISHED_TUFF.defaultBlockState(), WATER = Blocks.WATER.defaultBlockState();
   private static final BlockState GOLD = Blocks.AMETHYST_BLOCK.defaultBlockState(), ROD = Blocks.LIGHTNING_ROD.defaultBlockState();
   private static final BlockState BARS = Blocks.IRON_BARS.defaultBlockState(), SOUL_LANTERN = Blocks.SOUL_LANTERN.defaultBlockState();
   private static final BlockState ROOF = Blocks.DEEPSLATE_TILES.defaultBlockState(), ROOF_WORN = Blocks.CRACKED_DEEPSLATE_TILES.defaultBlockState();
   private static final BlockState ROOF_STAIRS = Blocks.DEEPSLATE_TILE_STAIRS.defaultBlockState(), QUARTZ_STAIRS = Blocks.TUFF_BRICK_STAIRS.defaultBlockState();
   private static final BlockState HEDGE = Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
   private static final BlockState FILL = Blocks.STONE.defaultBlockState(), STEP = Blocks.POLISHED_DEEPSLATE_STAIRS.defaultBlockState();
   private static final BlockState FERN = Blocks.FERN.defaultBlockState(), DEAD_BUSH = Blocks.DEAD_BUSH.defaultBlockState();
   private static final BlockState[] SPRITE = {
         Blocks.OAK_LOG.defaultBlockState(), Blocks.OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X),
         Blocks.OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z),
         Blocks.DARK_OAK_LOG.defaultBlockState(), Blocks.DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X),
         Blocks.DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z),
         Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true),
         Blocks.DARK_OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true)};

   /** The castle's wall stone from the footing (blackest) up to the weathered upper courses. */
   private static final BlockState BLACKSTONE = Blocks.BLACKSTONE.defaultBlockState(), COBBLED_DEEP = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
   private static final BlockState DEEP_BRICKS = Blocks.DEEPSLATE_BRICKS.defaultBlockState(), DEEP_CRACKED = Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState();
   private static final BlockState BLACK_BRICKS = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), TRIM = Blocks.POLISHED_TUFF.defaultBlockState();
   private static final BlockState DARK_CARVED = Blocks.CHISELED_DEEPSLATE.defaultBlockState(), TUFF = Blocks.TUFF.defaultBlockState();
   private static final BlockState[] DARK = {BLACKSTONE, COBBLED_DEEP, BLACK_BRICKS, DEEP_BRICKS, DEEP_BRICKS, TUFF_BRICKS, DEEP_BRICKS, TUFF_BRICKS,
         TUFF_BRICKS, BRICKS, TUFF_BRICKS, BRICKS, ANDESITE};
   /**
    * Inside the wall the old palace's shapes still stand, in the castle's stone (owner 2026-12-22: "change the spire and
    * stuff to match") until the wards and keep replace them: the names above that say quartz, diorite and calcite now
    * hold dark stone.
    */
   private static final BlockState[] RAMP = {BLACKSTONE, COBBLED_DEEP, DEEP_BRICKS, DEEP_BRICKS, TUFF_BRICKS, DEEP_BRICKS, TUFF_BRICKS, TUFF_BRICKS,
         BRICKS, TUFF_BRICKS, BRICKS, TUFF_BRICKS};
   private static final BlockState[] ROUGH = {COBBLE, MOSSY_COBBLE, BRICKS, ANDESITE, BRICKS, CRACKED, BRICKS, DIORITE};
   private static final BlockState[] PAVING = {POLISHED_DIORITE, CALCITE, POLISHED_DIORITE, DIORITE, POLISHED_DIORITE, BRICKS};

   /** The outer face of the curtain wall, its thickness, and the height of its wall walk above the ground. */
   public static final int R = Region.PALACE, THICK = 7, WALK = 44;
   /** The Spire claims everything within this of 0,0 (its plaza is 52 in radius); the palace only makes the ground there. */
   public static final int SPIRE = 53;
   /**
    * The terraced hill the Spire stands on: three tiers. Tier i reaches out to EDGE[i] blocks from 0,0 and stands
    * LEVEL[i] blocks above the palace ground; the stair up to it starts FOOT[i] blocks out on each axis.
    */
   public static final int[] EDGE = {62, 126, 162}, LEVEL = {0, 0, 0}, FOOT = {88, 136, 168};
   /** The palace ground: dead flat (Terrain). Every level of the build is measured from it. */
   static final int Y0 = Terrain.height(R - 20, 0);
   /** Columns further out than this hold nothing of the palace. */
   private static final int REACH = R + 22;
   /** The ring of columns stands here, round the hill.s foot. */
   private static final int COLONNADE = 185;
   /** The four great halls, on the middle tier: centre (HALL_X, HALL_Z) in each quarter, half length (along x) and half width. */
   private static final int HALL_X = 72, HALL_Z = 64, HY = Y0 + LEVEL[1], HALL_LONG = 22, HALL_WIDE = 13, HALL_WALL = 14;
   /** The four gardens: centre (GARDEN, GARDEN) in each quarter. */
   private static final int GARDEN = 171, GARDEN_HALF = 30;

   private static final int ROOFED = 0, BROKEN = 1, OPEN = 2;

   /** A round tower: centre, radius, height of its fighting platform, what is left of its roof. */
   private record Tower(int x, int z, int radius, int top, int roof, boolean grand, int gate) {
   }

   private static final Tower[] TOWERS = new Tower[28];

   /**
    * True where the palace's own walls stand: the curtain wall and its battered foot, the gatehouses and every
    * tower. The palace-gate camps are built against the wall and leave these columns alone.
    */
   public static boolean claims(int x, int z) {
      double r = Math.sqrt((double) x * x + (double) z * z);
      if (Citadel.ENABLED) {
         return r < Citadel.REACH;
      }
      if (r < R + 6) {
         return true;
      }
      int g = Math.abs(x) >= Math.abs(z) ? (x > 0 ? 0 : 2) : (z > 0 ? 1 : 3);
      int u = x * AX[g] + z * AZ[g], v = -x * AZ[g] + z * AX[g];
      if (Math.abs(v) <= GATE_HALF && u >= GATE_BACK - 1 && u <= GATE_FRONT + 1) {
         return true;
      }
      for (Tower tower : TOWERS) {
         if (tower != null && Math.hypot(x - tower.x, z - tower.z) <= tower.radius + 1) {
            return true;
         }
      }
      return false;
   }
   // gate g stands on the axis (AX[g], AZ[g]): east, south, west, north
   private static final int[] AX = {1, 0, -1, 0}, AZ = {0, 1, 0, -1};
   private static final Direction[] OUT = {Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.NORTH};
   /** The gatehouse: its drums stand DRUM_V either side of the axis, DRUM_U out; the block between is GATE_HALF wide. */
   private static final int DRUM_U = 303, DRUM_V = 21, GATE_HALF = 9, GATE_BACK = 288, GATE_FRONT = 304, GATE_TOP = 58;
   private static final int[] ARCH = {24, 24, 24, 23, 21, 17}, ORDER = {26, 26, 26, 25, 23, 20, 14};
   private static final int[] INNER_ARCH = {15, 15, 15, 14, 13, 11};
   private static final String[] CROWN = {"X..X..X", "XX.X.XX", "XXXXXXX", "XXXXXXX"};

   /** Garden trees, made once: chunk -> blocks packed as x, y, z and an index into SPRITE. */
   private static final Map<Long, List<int[]>> TREES = new HashMap<>();

   static {
      int n = 0;
      int[] between = {ROOFED, ROOFED, BROKEN, ROOFED, OPEN, ROOFED};
      for (int k = 0; k < 24; k++) {
         if (k % 6 == 0) {
            continue;
         }
         double a = Math.toRadians(k * 15);
         boolean corner = k % 6 == 3;
         TOWERS[n++] = new Tower((int) Math.round((R - 4) * Math.cos(a)), (int) Math.round((R - 4) * Math.sin(a)), corner ? 14 : 11, corner ? 66 : 56,
               between[k % 6], corner, -1);
      }
      for (int g = 0; g < 4; g++) {
         for (int side = -1; side <= 1; side += 2) {
            TOWERS[n++] = new Tower(DRUM_U * AX[g] - side * DRUM_V * AZ[g], DRUM_U * AZ[g] + side * DRUM_V * AX[g], 13, 70, ROOFED, true, g);
         }
      }
      // trees: in each quarter, old ones in the open ward and smaller ones at the garden's corners
      int[][] ward = {{212, 38, 2}, {262, 40, 1}, {205, 75, 1}, {222, 120, 2}, {38, 212, 1}, {40, 262, 2}, {75, 205, 2}, {120, 222, 1},
            {GARDEN - 21, GARDEN - 21, 1}, {GARDEN + 21, GARDEN + 21, 1}, {GARDEN - 21, GARDEN + 21, 0}, {GARDEN + 21, GARDEN - 21, 0}};
      for (int sx = -1; sx <= 1; sx += 2) {
         for (int sz = -1; sz <= 1; sz += 2) {
            for (int[] t : ward) {
               tree(sx * t[0], sz * t[1], t[2], Y0);
            }
            for (int i = 0; i < 3; i++) {
               double a = Math.toRadians(i == 1 ? 12 : 25 + 20 * i);
               tree(sx * (int) Math.round(144 * Math.cos(a)), sz * (int) Math.round(144 * Math.sin(a)), i == 1 ? 2 : 1, Y0 + LEVEL[2]);
            }
         }
      }
   }

   private Palace() {
   }

   static void place(ChunkAccess chunk) {
      if (Citadel.ENABLED) {
         // owner 2026-12-22: the centre is cleared for the Citadel; the wall, the old palace and the square keep
         // below are kept, switched off, in case the wall is wanted again
         Citadel.place(chunk);
         return;
      }
      int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
      long nearX = x0 <= 0 && x0 + 15 >= 0 ? 0 : Math.min(Math.abs(x0), Math.abs(x0 + 15));
      long nearZ = z0 <= 0 && z0 + 15 >= 0 ? 0 : Math.min(Math.abs(z0), Math.abs(z0 + 15));
      if (nearX * nearX + nearZ * nearZ > (long) REACH * REACH) {
         return;
      }
      for (int x = x0; x < x0 + 16; x++) {
         for (int z = z0; z < z0 + 16; z++) {
            double r = Math.sqrt((double) x * x + (double) z * z);
            if (r > REACH) {
               continue;
            }
            int ground = Terrain.height(x, z);
            // which gate's axis this column lies along, and where on it
            int g = Math.abs(x) >= Math.abs(z) ? (x > 0 ? 0 : 2) : (z > 0 ? 1 : 3);
            int u = x * AX[g] + z * AZ[g], v = -x * AZ[g] + z * AX[g];
            double deg = Math.toDegrees(Math.atan2(z, x)) + 360;
            if (Math.abs(v) <= GATE_HALF && u >= GATE_BACK - 1) {
               gate(chunk, x, z, g, u, v, ground);
            } else if (r < R - THICK - 1) {
               interior(chunk, x, z, r, deg, g, u, v);
            } else {
               wall(chunk, x, z, r, deg, ground);
            }
            if (r > R - 30) {
               for (Tower tower : TOWERS) {
                  if (Math.abs(x - tower.x) <= tower.radius + 5 && Math.abs(z - tower.z) <= tower.radius + 5) {
                     tower(chunk, tower, x, z, r, ground, tower.gate >= 0 && Math.abs(v) <= 6);
                  }
               }
            }
         }
      }
      List<int[]> trees = TREES.get(chunk.getPos().toLong());
      if (trees != null) {
         for (int[] b : trees) {
            if (b[3] < 6) {
               Marks.put(chunk, b[0], b[1], b[2], SPRITE[b[3]]);
            } else {
               Marks.putInAir(chunk, b[0], b[1], b[2], SPRITE[b[3]]);
            }
         }
      }
   }

   // ---- the curtain wall ----

   /**
    * One column of the curtain wall. From outside in: a battered (sloping) footing, the wall face with arrow
    * loops, buttress piers that carry a parapet standing one block proud on corbels, the wall walk, and on the
    * inside an arcade of blind arches that carries the walk's inner edge.
    */
   private static void wall(ChunkAccess chunk, int x, int z, double r, double deg, int ground) {
      int ring = (int) Math.floor(r);
      double bay = deg % 15;                       // towers stand every 15 degrees
      int step = (int) Math.floor(Math.toRadians(deg) * R);
      double pier = Math.min(Math.abs(bay - 5), Math.abs(bay - 10)) * Math.PI / 180 * R;
      double loop = Math.min(Math.min(Math.abs(bay - 2.5), Math.abs(bay - 7.5)), Math.abs(bay - 12.5)) * Math.PI / 180 * R;
      if (ring == R - THICK - 1) {
         int from = pier < 1.6 ? 1 : WALK - 1 - (int) Math.round(Math.max(0, 5.2 - pier) * 2.6);
         for (int h = Math.max(1, from); h <= WALK; h++) {
            fill(chunk, x, ground, Y0 + h, z, h == WALK - 1 && pier >= 1.6 ? TRIM : dark(x, Y0 + h, z, 0), h == 1);
         }
         if (Terrain.noise(x / 6.0, z / 6.0, 311) < 0.5) {
            Marks.put(chunk, x, Y0 + WALK + 1, z, dark(x, Y0 + WALK + 1, z, 0));
         }
      } else if (ring >= R - THICK && ring < R) {
         boolean face = ring == R - 1;
         for (int h = 1; h <= WALK; h++) {
            BlockState state = dark(x, Y0 + h, z, face ? Terrain.smooth(WALK - 14, WALK - 2, h) : 0);
            if (face && (h == WALK / 3 || h == 2 * WALK / 3 || h == WALK - 1)) {
               state = TRIM;
            } else if (face && loop < 0.5 && (h >= WALK / 3 + 3 && h <= WALK / 3 + 6 || h >= 2 * WALK / 3 + 3 && h <= 2 * WALK / 3 + 6)) {
               state = AIR;
            }
            fill(chunk, x, ground, Y0 + h, z, state, h == 1);
         }
         if (Terrain.noise(x / 4.0, z / 4.0, 312) > 0.45) {
            Marks.put(chunk, x, Y0 + WALK + 1, z, MOSS_CARPET);
         }
      } else if (ring >= R && ring < R + 5) {
         int k = ring - R;
         int top = 18 - 3 * k;
         if (pier < 1.6 && k < 3) {
            top = Math.max(top, WALK - 3 - 9 * k);
         }
         for (int h = 1; h <= top; h++) {
            fill(chunk, x, ground, Y0 + h, z, dark(x, Y0 + h, z, 0), h == 1);
         }
         if (k == 0) {
            // the parapet stands proud of the face, on corbels
            if (Math.floorMod(step, 2) == 0 || pier < 1.6) {
               Marks.put(chunk, x, Y0 + WALK - 2, z, dark(x, Y0 + WALK - 2, z, 0));
            }
            Marks.put(chunk, x, Y0 + WALK - 1, z, TRIM);
            Marks.put(chunk, x, Y0 + WALK, z, dark(x, Y0 + WALK, z, 0));
            Marks.put(chunk, x, Y0 + WALK + 1, z, dark(x, Y0 + WALK + 1, z, 0));
            boolean fallen = Terrain.noise(x / 5.0, z / 5.0, 313) > 0.5;
            if (Math.floorMod(step, 4) < 2 && !fallen) {
               Marks.put(chunk, x, Y0 + WALK + 2, z, dark(x, Y0 + WALK + 2, z, 0));
               Marks.put(chunk, x, Y0 + WALK + 3, z, dark(x, Y0 + WALK + 3, z, 0));
            }
         }
      }
   }

   // ---- towers ----

   /** One column of a round tower and its footing; `passage` keeps the footing out of a gate's roadway. */
   private static void tower(ChunkAccess chunk, Tower t, int x, int z, double r, int ground, boolean passage) {
      int dx = x - t.x, dz = z - t.z;
      double d = Math.sqrt(dx * dx + dz * dz);
      int top = t.top, rad = t.radius;
      double around = Math.atan2(dz, dx);
      int step = (int) Math.floor((around + Math.PI) * (rad + 1));
      if (d <= rad) {
         boolean face = d > rad - 1;
         double slitArc = Math.abs(around / (Math.PI / 4) - Math.rint(around / (Math.PI / 4))) * (Math.PI / 4) * rad;
         for (int h = 1; h <= top; h++) {
            BlockState state = dark(x, Y0 + h, z, face ? Terrain.smooth(top - 16, top - 3, h) : 0);
            if (face) {
               if (h == top / 4 || h == top / 2 || h == top - 5) {
                  state = TRIM;
               } else if (t.grand && h == top - 4) {
                  state = Math.floorMod(step, 4) == 0 ? GOLD : DARK_CARVED;
               } else if (slitArc < 0.6 && (h >= top / 4 + 4 && h <= top / 4 + 7 || h >= top / 2 + 4 && h <= top / 2 + 7 || h >= top - 13 && h <= top - 10)) {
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
                  Marks.put(chunk, x, Y0 + h, z, dark(x, Y0 + h, z, 0));
               }
            }
         }
      } else if (d <= rad + 5) {
         int k = (int) Math.ceil(d - rad);
         if (!passage) {
            for (int h = 1; h <= 20 - 3 * k; h++) {
               fill(chunk, x, ground, Y0 + h, z, dark(x, Y0 + h, z, 0), h == 1);
            }
         }
         if (k == 1) {
            if (Math.floorMod(step, 2) == 0) {
               Marks.put(chunk, x, Y0 + top - 2, z, dark(x, Y0 + top - 2, z, 0));
            }
            Marks.put(chunk, x, Y0 + top - 1, z, TRIM);
            Marks.put(chunk, x, Y0 + top, z, dark(x, Y0 + top, z, 0));
            Marks.put(chunk, x, Y0 + top + 1, z, dark(x, Y0 + top + 1, z, 0));
            boolean fallen = t.roof == OPEN && Terrain.noise(x / 4.0, z / 4.0, 314) > 0.35;
            if (Math.floorMod(step, 4) < 2 && !fallen) {
               Marks.put(chunk, x, Y0 + top + 2, z, dark(x, Y0 + top + 2, z, 0));
               Marks.put(chunk, x, Y0 + top + 3, z, dark(x, Y0 + top + 3, z, 0));
            }
         }
      }
      if (t.roof == OPEN) {
         return;
      }
      // a steep cone with eaves that overhang the parapet; a broken one has lost its top and most of one side
      double eave = rad + 2.6;
      int rise = (int) Math.round(2.3 * eave);
      if (d <= eave) {
         int base = Y0 + top + 4;
         int peak = base + (int) (rise * (1 - d / eave));
         double lean = Math.cos(t.x * 0.7 + t.z * 1.3), tilt = Math.sin(t.x * 0.7 + t.z * 1.3);
         for (int y = Math.max(base, peak - 2); y <= peak; y++) {
            if (t.roof == BROKEN && y - base > rise * 0.38 + 5 * (dx * lean + dz * tilt) / eave + 2.5 * Terrain.noise(x / 2.5, z / 2.5, 315)) {
               continue;
            }
            Marks.put(chunk, x, y, z, (hash(x, y, z) & 15) < 3 ? ROOF_WORN : ROOF);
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
      int side = Math.abs(v);
      if (side <= 7 && u <= R + 14) {
         Marks.put(chunk, x, ground, z, side == 7 ? BRICKS : paving(x, z));
      }
      if (u < GATE_BACK - 1 || u > GATE_FRONT + 1) {
         return;
      }
      int top = Y0 + GATE_TOP;
      if (u == GATE_BACK - 1 || u == GATE_FRONT + 1) {
         // the parapets, proud of the wall on corbels
         if (v % 2 == 0) {
            Marks.put(chunk, x, top - 2, z, dark(x, top - 2, z, 0));
         }
         Marks.put(chunk, x, top - 1, z, TRIM);
         Marks.put(chunk, x, top, z, dark(x, top, z, 0));
         Marks.put(chunk, x, top + 1, z, dark(x, top + 1, z, 0));
         if ((side + 1) / 2 % 2 == 0) {
            Marks.put(chunk, x, top + 2, z, dark(x, top + 2, z, 0));
            Marks.put(chunk, x, top + 3, z, dark(x, top + 3, z, 0));
         }
         return;
      }
      boolean front = u == GATE_FRONT, back = u == GATE_BACK;
      boolean order = u >= GATE_FRONT - 1 || u <= GATE_BACK + 1;
      for (int h = 1; h <= GATE_TOP; h++) {
         int y = Y0 + h;
         boolean open = side <= 5 && h <= ARCH[side] || order && side <= 6 && h <= ORDER[side];
         BlockState state;
         if (open) {
            state = u == GATE_FRONT - 5 && h >= 15 ? bars(g) : AIR;
         } else {
            state = dark(x, y, z, front || back ? Terrain.smooth(GATE_TOP - 14, GATE_TOP - 2, h) : 0);
            if (front || back) {
               boolean rim = side <= 6 ? h == ORDER[side] + 1 : side == 7 && h <= 15;
               if (rim || h == 30 || h == GATE_TOP - 10) {
                  state = TRIM;
               }
               if (front && side <= 4 && h >= 33 && h <= 40) {
                  state = AIR; // the sunk panel
               }
            } else if (u == GATE_FRONT - 1 && side <= 4 && h >= 33 && h <= 40) {
               int row = 39 - h;
               state = row >= 0 && row < CROWN.length && side <= 3 && CROWN[row].charAt(v + 3) == 'X' ? GOLD : DARK_CARVED;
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
      if (off <= 7) {
         int y = top + 1 + (7 - off);
         if (off == 0) {
            Marks.put(chunk, x, y, z, ROOF);
         } else {
            Direction up = u < mid ? OUT[g] : OUT[g].getOpposite();
            Marks.put(chunk, x, y, z, ROOF_STAIRS.setValue(StairBlock.FACING, up));
            Marks.put(chunk, x, y - 1, z, (hash(x, y, z) & 15) < 3 ? ROOF_WORN : ROOF);
         }
      }
   }

   private static BlockState bars(int g) {
      return AX[g] != 0 ? BARS.setValue(CrossCollisionBlock.NORTH, true).setValue(CrossCollisionBlock.SOUTH, true)
            : BARS.setValue(CrossCollisionBlock.EAST, true).setValue(CrossCollisionBlock.WEST, true);
   }

   // ---- inside the wall ----

   /** The level (blocks above the palace ground) of the tier a spot stands on; a retaining wall counts as the tier below it. */
   private static int level(int ring) {
      return ring < EDGE[0] ? LEVEL[0] : ring < EDGE[1] ? LEVEL[1] : ring < EDGE[2] ? LEVEL[2] : 0;
   }

   /**
    * One column inside the curtain wall: first the terraced hill (solid tiers behind sloping retaining walls),
    * then the stairs on the four axes, then each tier's surface and whatever stands on it.
    */
   private static void interior(ChunkAccess chunk, int x, int z, double r, double deg, int g, int u, int v) {
      int side = Math.abs(v), ax = Math.abs(x), az = Math.abs(z), ring = (int) Math.floor(r);
      if (u <= Keep.REACH) {
         // the keep and its plinth (owner 2026-12-22): the terraced hill is gone, LEVEL is flat
         Keep.column(chunk, x, z, g, u, v);
         return;
      }
      int lvl = level(ring), base = Y0 + lvl;
      // the hill: `high` is how far this column is solid; on a retaining wall `k` counts rings out from its top edge
      int high = lvl, k = -1, tier = -1;
      double span = deg % 7.5;
      boolean pier = Math.min(span, 7.5 - span) * Math.PI / 180 * r < 1.6;
      for (int i = 0; i < 3; i++) {
         if (ring < EDGE[i]) {
            tier = i;
            break;
         }
         int out = ring - EDGE[i];
         int h = pier ? LEVEL[i] - 5 * Math.max(0, out - 1) - (out > 0 ? 2 : 0) : LEVEL[i] - 5 * out;
         if (h > (i < 2 ? LEVEL[i + 1] : 0)) {
            high = h;
            k = out;
            tier = i;
            break;
         }
      }
      boolean flat = k < 0;
      if (high > 0) {
         terrace(chunk, x, z, ring, deg, high, k, tier, side);
      }
      if (side <= 9 && stair(chunk, x, z, g, u, side, high)) {
         return;
      }
      if (!flat) {
         return;
      }
      int hx = ax - HALL_X, hz = az - HALL_Z, fx = ax - GARDEN, fz = az - GARDEN;
      boolean avenue = side <= 7 && ring >= EDGE[0];
      boolean inHall = Math.abs(hx) <= HALL_LONG + 6 && Math.abs(hz) <= HALL_WIDE + 3;
      boolean inGarden = Math.abs(fx) <= GARDEN_HALF && Math.abs(fz) <= GARDEN_HALF;
      double wild = Terrain.noise(x / 7.0, z / 7.0, 320);

      // the surface
      if (ring < EDGE[0]) {
         // the summit: the Spire's plaza (it paves its own) inside a ring of carved stone and gold studs
         BlockState state = ring < SPIRE ? paving(x, z) : ring == SPIRE || ring == EDGE[0] - 2 ? CARVED
               : ring == SPIRE + 4 ? (Math.floorMod((int) (deg * 2), 8) == 0 ? GOLD : QUARTZ_BRICKS) : paving(x, z);
         Marks.put(chunk, x, base, z, state);
      } else if (avenue) {
         boolean worn = r > COLONNADE + 8 && wild > 0.55;
         if (!worn) {
            Marks.put(chunk, x, base, z, side == 7 ? BRICKS : side == 0 || u % 10 == 0 ? QUARTZ_BRICKS : paving(x, z));
         } else if (wild > 0.7) {
            Marks.put(chunk, x, base, z, MOSS);
         }
      } else if (ring < EDGE[1] || ring >= EDGE[2] && r < COLONNADE - 7) {
         // the hall tier and the court at the hill's foot: pale flags with spokes of grey, moss in the joints
         double spoke = Math.abs(deg % 15 - 7.5) * Math.PI / 180 * r;
         BlockState state = wild > 0.62 ? MOSS : spoke < 0.6 || ring == 94 ? ANDESITE : paving(x, z);
         Marks.put(chunk, x, base, z, state);
         if (wild > 0.74 && !inHall) {
            Marks.put(chunk, x, base + 1, z, MOSS_CARPET);
         }
      } else if (ring < EDGE[2]) {
         // the lowest tier: a walk either side of a band of garden between two hedges
         if (ring >= 136 && ring <= 152) {
            double grown = Terrain.noise(x / 5.0, z / 5.0, 351);
            Marks.put(chunk, x, base, z, wild > 0.4 ? Blocks.PODZOL.defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState());
            if (ring == 136 || ring == 152) {
               if (side > 12 && grown > -0.5) {
                  Marks.put(chunk, x, base + 1, z, HEDGE);
                  Marks.put(chunk, x, base + 2, z, HEDGE);
                  if (grown > 0.3) {
                     Marks.put(chunk, x, base + 3, z, HEDGE);
                  }
               }
            } else {
               int pick = hash(x, 4, z) % 30;
               if (pick < 4) {
                  Marks.put(chunk, x, base + 1, z, pick == 0 ? DEAD_BUSH : FERN);
               }
            }
         } else {
            Marks.put(chunk, x, base, z, wild > 0.66 ? MOSS : paving(x, z));
         }
      } else if (r <= COLONNADE + 7) {
         colonnadeFloor(chunk, x, z, ring);
      } else if (!inGarden && Math.abs(r - 240) < 2.6 && wild < 0.5) {
         Marks.put(chunk, x, Y0, z, wild < -0.3 ? COARSE : (hash(x, 3, z) & 3) == 0 ? COBBLE : GRAVEL);
      }

      // what stands on it
      if (ring < EDGE[0]) {
         return;
      }
      if (side == 10 && u >= 90 && u <= 270 && u % 20 == 10 && (u < COLONNADE - 12 || u > COLONNADE + 12)) {
         lamp(chunk, x, z, base);
      } else if (ring < EDGE[1]) {
         if (inHall) {
            hall(chunk, x, z, hx, hz);
         }
      } else if (ring < EDGE[2]) {
         return;
      } else if (side <= 13 && u >= COLONNADE - 10 && u <= COLONNADE + 10) {
         innerArch(chunk, x, z, u, v);
      } else if (r >= COLONNADE - 5 && r <= COLONNADE + 6) {
         colonnade(chunk, x, z, r, deg);
      } else if (inGarden) {
         garden(chunk, x, z, fx, fz, wild);
      } else if (Math.abs(ax - 245) <= 7 && Math.abs(az - 95) <= 11 || Math.abs(ax - 95) <= 11 && Math.abs(az - 245) <= 7) {
         boolean alongZ = Math.abs(ax - 245) <= 7 && Math.abs(az - 95) <= 11;
         ruin(chunk, x, z, alongZ ? ax - 245 : az - 245, alongZ ? az - 95 : ax - 95);
      }
   }

   /**
    * One column of the terraced hill. Each tier is held by a retaining wall that leans back as it rises, one
    * block in every five, with piers; rows of small dark windows run under its cornice and a parapet stands on
    * its edge. The summit's parapet is crenellated and studded with gold.
    */
   private static void terrace(ChunkAccess chunk, int x, int z, int ring, double deg, int high, int k, int tier, int side) {
      int edge = EDGE[tier], top = LEVEL[tier];
      int step = (int) Math.floor(Math.toRadians(deg) * edge);
      boolean window = Math.floorMod(step, 4) == 0 && tier < 2;
      boolean behind = k < 0 && ring == edge - 1;
      for (int h = 1; h <= high; h++) {
         BlockState state;
         if (k < 0) {
            // inside a tier: only the ring behind the wall's face is ever seen, through the windows
            state = behind && window && (h == top - 3 || h == top - 4) ? DARK_TILE : behind ? stone(x, Y0 + h, z, 0) : FILL;
         } else {
            state = stone(x, Y0 + h, z, Terrain.smooth(high - 9, high - 1, h));
            if (k == 0 && (h == top || h == top - 6)) {
               state = QUARTZ_BRICKS;
            } else if (window && k == 0 && (h == top - 3 || h == top - 4)) {
               state = AIR;
            } else if (window && tier == 0 && (k == 1 && (h == top - 8 || h == top - 9))) {
               state = AIR;
            } else if (window && tier == 0 && k == 0 && (h == top - 8 || h == top - 9)) {
               state = DARK_TILE;
            }
         }
         Marks.put(chunk, x, Y0 + h, z, state);
      }
      if (k == 0 && side > 7) {
         Marks.put(chunk, x, Y0 + top + 1, z, QUARTZ_BRICKS);
         if (tier == 0) {
            if (Math.floorMod(step, 4) < 2) {
               Marks.put(chunk, x, Y0 + top + 2, z, stone(x, Y0 + top + 2, z, 0));
               Marks.put(chunk, x, Y0 + top + 3, z, Math.floorMod(step, 16) == 0 ? GOLD : QUARTZ_BRICKS);
            }
         } else if (Math.floorMod(step, 6) == 0) {
            Marks.put(chunk, x, Y0 + top + 2, z, CARVED);
         }
      }
   }

   /**
    * The stair on a gate's axis, one flight through each retaining wall: fifteen wide, between cheek walls, a
    * landing on every tier. Returns true where this column belongs to a flight.
    */
   private static boolean stair(ChunkAccess chunk, int x, int z, int g, int u, int side, int high) {
      for (int i = 0; i < 3; i++) {
         int below = i < 2 ? LEVEL[i + 1] : 0, foot = FOOT[i];
         if (u >= foot || u < foot - (LEVEL[i] - below)) {
            continue;
         }
         int s = below + (foot - u);
         if (side <= 7) {
            for (int h = high + 1; h < s; h++) {
               Marks.put(chunk, x, Y0 + h, z, stone(x, Y0 + h, z, 0));
            }
            Marks.put(chunk, x, Y0 + s, z, STEP.setValue(StairBlock.FACING, OUT[g].getOpposite()));
            for (int h = s + 1; h <= Math.max(high, s) + 5; h++) {
               Marks.put(chunk, x, Y0 + h, z, AIR);
            }
         } else if (s + 1 <= high) {
            return false;
         } else {
            for (int h = high + 1; h <= s; h++) {
               Marks.put(chunk, x, Y0 + h, z, stone(x, Y0 + h, z, 0));
            }
            Marks.put(chunk, x, Y0 + s + 1, z, QUARTZ_BRICKS);
            if (side == 9 && (foot - u) % 6 == 0) {
               Marks.put(chunk, x, Y0 + s + 2, z, CARVED);
            }
         }
         return true;
      }
      return false;
   }

   /** A pillar with a soul lantern beside an avenue; one in five has fallen and left its stump. */
   private static void lamp(ChunkAccess chunk, int x, int z, int base) {
      boolean fallen = hash(x, 5, z) % 5 == 0;
      Marks.put(chunk, x, base, z, QUARTZ_BRICKS);
      Marks.put(chunk, x, base + 1, z, QUARTZ_BRICKS);
      Marks.put(chunk, x, base + 2, z, PILLAR);
      if (!fallen) {
         Marks.put(chunk, x, base + 3, z, PILLAR);
         Marks.put(chunk, x, base + 4, z, PILLAR);
         Marks.put(chunk, x, base + 5, z, CARVED);
         Marks.put(chunk, x, base + 6, z, SOUL_LANTERN);
      }
   }

   // ---- the ring of columns ----

   /** Whether the pair of columns at this whole angle (degrees, even) still stands. */
   private static boolean stands(int deg) {
      double a = Math.toRadians(deg);
      return Terrain.noise(Math.cos(a) * 5.5, Math.sin(a) * 5.5, 340) < 0.3;
   }

   /** The low platform the columns stand on, with a step down on each side. */
   private static void colonnadeFloor(ChunkAccess chunk, int x, int z, int ring) {
      int off = Math.abs(ring - COLONNADE);
      Marks.put(chunk, x, Y0, z, paving(x, z));
      if (off <= 6) {
         Marks.put(chunk, x, Y0 + 1, z, off == 6 ? QUARTZ_BRICKS : (hash(x, 9, z) & 7) == 0 ? CALCITE : POLISHED_DIORITE);
      } else {
         Marks.put(chunk, x, Y0 + 1, z, QUARTZ_SLAB);
      }
   }

   /**
    * Two rings of columns under a flat stone roof, a pair every two degrees. Long stretches still stand; in
    * others the roof is gone and the columns are stumps of different heights.
    */
   private static void colonnade(ChunkAccess chunk, int x, int z, double r, double deg) {
      int near = (int) Math.round(deg / 2) * 2, from = (int) Math.floor(deg / 2) * 2;
      double a = Math.toRadians(near);
      boolean roofed = stands(from) && stands(from + 2);
      for (int row = COLONNADE - 4; row <= COLONNADE + 4; row += 8) {
         if (x == (int) Math.round(row * Math.cos(a)) && z == (int) Math.round(row * Math.sin(a))) {
            int height = stands(near) ? 7 : hash(x, 11, z) % 6;
            for (int h = 2; h <= height; h++) {
               Marks.put(chunk, x, Y0 + h, z, h == 2 ? QUARTZ_BRICKS : PILLAR);
            }
            if (height == 7) {
               Marks.put(chunk, x, Y0 + 8, z, CARVED);
            }
         }
      }
      if (roofed && r >= COLONNADE - 5 && r < COLONNADE + 6) {
         boolean edge = r < COLONNADE - 4 || r >= COLONNADE + 5;
         Marks.put(chunk, x, Y0 + 9, z, edge ? QUARTZ_BRICKS : (hash(x, 13, z) & 3) == 0 ? POLISHED_DIORITE : CALCITE);
         if (edge) {
            Marks.put(chunk, x, Y0 + 10, z, QUARTZ_SLAB);
         } else if (Terrain.noise(x / 4.0, z / 4.0, 341) > 0.5) {
            Marks.put(chunk, x, Y0 + 10, z, MOSS_CARPET);
         }
      }
   }

   /** The arch where an avenue passes the ring of columns: two piers with empty niches, the crown on both faces. */
   private static void innerArch(ChunkAccess chunk, int x, int z, int u, int v) {
      int side = Math.abs(v), off = Math.abs(u - COLONNADE);
      if (off == 10 || side == 13) {
         // the cornice oversails the block by one
         if (off <= 10) {
            Marks.put(chunk, x, Y0 + 22, z, QUARTZ_SLAB);
         }
         return;
      }
      boolean face = off == 9;
      for (int h = 1; h <= 22; h++) {
         if (side <= 5 && h <= INNER_ARCH[side]) {
            continue;
         }
         BlockState state = stone(x, Y0 + h, z, 0);
         if (h == 22 || h == 17 || face && side <= 6 && (side == 6 ? h <= 11 : h == INNER_ARCH[side] + 1)) {
            state = QUARTZ_BRICKS;
         } else if (face && side <= 3 && h >= 18 && h <= 21) {
            state = CROWN[21 - h].charAt(v + 3) == 'X' ? GOLD : CARVED;
         } else if (face && side >= 8 && side <= 10 && h >= 3 && h <= 9 && (h < 9 || side == 9)) {
            state = AIR; // a niche; its statue is gone
         }
         if (state != AIR) {
            Marks.put(chunk, x, Y0 + h, z, state);
         }
      }
   }

   // ---- the great halls ----

   /**
    * One column of a great hall and its porch. The hall runs along x: the porch and door at the end nearer the
    * north-south avenue, the dais at the far end. Buttressed walls with lancet windows, two rows of columns, a
    * steep slate roof. North-east keeps its roof and its throne; south-west keeps its roof; the other two are open
    * to the sky in part or in whole.
    */
   private static void hall(ChunkAccess chunk, int x, int z, int hx, int hz) {
      int sx = x > 0 ? 1 : -1, sz = z > 0 ? 1 : -1;
      int wide = Math.abs(hz), bay = Math.floorMod(hx, 6);
      Direction inward = sx > 0 ? Direction.WEST : Direction.EAST;
      // the porch: four columns under a flat roof, in front of the door
      if (hx < -HALL_LONG) {
         if (hx >= -HALL_LONG - 5 && wide <= 10) {
            Marks.put(chunk, x, HY + 1, z, hx == -HALL_LONG - 5 ? QUARTZ_SLAB : POLISHED_DIORITE);
            if (hx >= -HALL_LONG - 4) {
               if (hx == -HALL_LONG - 4 && (wide == 3 || wide == 9)) {
                  for (int h = 2; h <= 10; h++) {
                     Marks.put(chunk, x, HY + h, z, h == 2 ? QUARTZ_BRICKS : h == 10 ? CARVED : PILLAR);
                  }
               }
               Marks.put(chunk, x, HY + 11, z, QUARTZ_BRICKS);
               Marks.put(chunk, x, HY + 12, z, hx == -HALL_LONG - 4 || wide == 10 ? QUARTZ_SLAB : CALCITE);
            }
         }
         if (hx < -HALL_LONG - 1) {
            return;
         }
      }
      if (hx > HALL_LONG + 1 || wide > HALL_WIDE + 2) {
         return;
      }
      // how much of the roof is left
      double hole = Terrain.noise(x / 9.0, z / 9.0, 331);
      boolean roofHere;
      // north-east (x > 0, z < 0) and south-west are whole; south-east has holes; north-west has lost most of it
      if (sx > 0 && sz > 0) {
         roofHere = hole < 0.2;
      } else if (sx < 0 && sz < 0) {
         roofHere = hole < -0.15;
      } else {
         roofHere = true;
      }
      // buttresses outside the long walls
      if (wide > HALL_WIDE) {
         if (Math.abs(hx) <= HALL_LONG && (bay == 0 || Math.abs(hx) == HALL_LONG)) {
            int top = wide == HALL_WIDE + 1 ? 11 : 5;
            for (int h = 1; h <= top; h++) {
               Marks.put(chunk, x, HY + h, z, h == top ? QUARTZ_BRICKS : stone(x, HY + h, z, 0));
            }
         }
      } else if (Math.abs(hx) <= HALL_LONG) {
         boolean end = Math.abs(hx) == HALL_LONG, longWall = wide == HALL_WIDE;
         Marks.put(chunk, x, HY, z, floor(hx, hz));
         if (end) {
            int gable = HALL_WALL + (HALL_WIDE + 1 - wide);
            for (int h = 1; h <= gable; h++) {
               boolean open;
               if (hx < 0) {
                  // the door, and a round window over it
                  int dh = h - 20;
                  open = wide <= 3 && h <= new int[] {10, 10, 9, 7}[wide] || hz * hz + dh * dh <= 10 && hz != 0 && dh != 0;
               } else {
                  open = wide <= 1 && h >= 5 && h <= 21 - wide || (wide == 4 || wide == 5) && h >= 5 && h <= 15 - (wide - 4);
               }
               if (!open) {
                  boolean trim = h == 3 || h == HALL_WALL || h == gable || hx < 0 && (wide == 4 && h <= 8 || wide <= 3 && h == new int[] {11, 11, 10, 8}[wide]);
                  Marks.put(chunk, x, HY + h, z, trim ? QUARTZ_BRICKS : stone(x, HY + h, z, 0));
               }
            }
         } else if (longWall) {
            for (int h = 1; h <= HALL_WALL; h++) {
               boolean window = bay >= 2 && bay <= 4 && h >= 5 && h <= (bay == 3 ? 12 : 11);
               if (!window) {
                  Marks.put(chunk, x, HY + h, z, h == 4 || h == HALL_WALL ? QUARTZ_BRICKS : stone(x, HY + h, z, Terrain.smooth(6, 13, h)));
               }
            }
         } else {
            // inside
            if (wide == 7 && bay == 0 && Math.abs(hx) <= 18) {
               for (int h = 1; h <= 13; h++) {
                  Marks.put(chunk, x, HY + h, z, h == 1 || h == 13 ? CARVED : PILLAR);
               }
            }
            if (wide == 7) {
               Marks.put(chunk, x, HY + 14, z, QUARTZ_BRICKS);
            }
            if (hx >= 16 && wide <= 6) {
               Marks.put(chunk, x, HY + 1, z, hx == 16 ? QUARTZ_SLAB : QUARTZ_BRICKS);
               if (hx >= 19) {
                  Marks.put(chunk, x, HY + 2, z, hx == 19 ? QUARTZ_SLAB : CARVED);
               }
               if (sx > 0 && sz < 0) {
                  // the empty throne
                  if (hx == 20 && wide == 0) {
                     Marks.put(chunk, x, HY + 3, z, QUARTZ_STAIRS.setValue(StairBlock.FACING, inward.getOpposite()));
                  } else if (hx == 20 && wide == 1) {
                     Marks.put(chunk, x, HY + 3, z, QUARTZ_BRICKS);
                     Marks.put(chunk, x, HY + 4, z, QUARTZ_SLAB);
                  } else if (hx == 21 && wide <= 1) {
                     for (int h = 3; h <= 7 - wide; h++) {
                        Marks.put(chunk, x, HY + h, z, h == 7 - wide ? GOLD : CARVED);
                     }
                  }
               }
            } else if (!roofHere && wide != 7) {
               // what came down lies where it fell
               int pile = (int) Math.round(2.2 * Terrain.noise(x / 3.0, z / 3.0, 332));
               for (int h = 1; h <= pile; h++) {
                  Marks.put(chunk, x, HY + h, z, (hash(x, h, z) & 3) == 0 ? COBBLE : (hash(x, h, z) & 3) == 1 ? ROOF_WORN : ROOF);
               }
               if (pile <= 0 && hole > 0.5) {
                  Marks.put(chunk, x, HY + 1, z, MOSS_CARPET);
               }
            }
         }
      }
      // the roof, with eaves one block past the walls and the gables
      if (wide <= HALL_WIDE + 1 && roofHere) {
         int y = HY + HALL_WALL + 1 + (HALL_WIDE + 1 - wide);
         if (wide == 0) {
            Marks.put(chunk, x, y, z, ROOF);
            if (Math.abs(hx) == HALL_LONG + 1) {
               Marks.put(chunk, x, y + 1, z, GOLD);
               Marks.put(chunk, x, y + 2, z, ROD);
            }
         } else {
            Direction up = (z - sz * HALL_Z > 0) ? Direction.NORTH : Direction.SOUTH;
            Marks.put(chunk, x, y, z, ROOF_STAIRS.setValue(StairBlock.FACING, up));
            if (wide <= HALL_WIDE) {
               Marks.put(chunk, x, y - 1, z, (hash(x, y, z) & 15) < 3 ? ROOF_WORN : ROOF);
            }
         }
      }
   }

   /** The hall floor: a chequer of white and dark squares, two blocks each. */
   private static BlockState floor(int hx, int hz) {
      return (Math.floorDiv(hx, 2) + Math.floorDiv(hz, 2)) % 2 == 0 ? POLISHED_DIORITE : DARK_TILE;
   }

   // ---- gardens and ruins ----

   /**
    * One column of a formal garden gone wild: a round fountain (only the south-east one still holds water), two
    * squares of evergreen hedge with gaps and overgrowth, gravel walks along the two axes, ferns in the beds.
    */
   private static void garden(ChunkAccess chunk, int x, int z, int fx, int fz, double wild) {
      double d = Math.sqrt(fx * fx + fz * fz);
      int m = Math.max(Math.abs(fx), Math.abs(fz)), cross = Math.min(Math.abs(fx), Math.abs(fz));
      if (d <= 9.5) {
         Marks.put(chunk, x, Y0, z, (hash(x, 2, z) & 3) == 0 ? MOSSY : BRICKS);
         if (d > 8) {
            Marks.put(chunk, x, Y0 + 1, z, QUARTZ_BRICKS);
            if (wild < 0.35) {
               Marks.put(chunk, x, Y0 + 2, z, QUARTZ_SLAB);
            }
         } else if (d <= 1.5) {
            for (int h = 1; h <= 6; h++) {
               Marks.put(chunk, x, Y0 + h, z, h <= 2 ? CALCITE : fx == 0 && fz == 0 ? (h == 6 ? GOLD : PILLAR) : h == 5 ? QUARTZ_SLAB : AIR);
            }
         } else if (d <= 3) {
            Marks.put(chunk, x, Y0 + 1, z, CALCITE);
            Marks.put(chunk, x, Y0 + 2, z, QUARTZ_SLAB);
         } else if (x > 0 && z > 0) {
            Marks.put(chunk, x, Y0 + 1, z, WATER);
         } else if (wild > 0.3) {
            Marks.put(chunk, x, Y0 + 1, z, MOSS_CARPET);
         }
         return;
      }
      if (cross <= 2 || d <= 12) {
         if (wild < 0.5) {
            Marks.put(chunk, x, Y0, z, (hash(x, 3, z) & 7) == 0 ? COARSE : GRAVEL);
         }
         return;
      }
      double grown = Terrain.noise(x / 5.0, z / 5.0, 351);
      if (m == 26 || m == 15) {
         if (grown > -0.5) {
            int top = grown > 0.25 ? 3 : 2;
            for (int h = 1; h <= top; h++) {
               Marks.put(chunk, x, Y0 + h, z, HEDGE);
            }
         }
      } else if ((m == 25 || m == 27 || m == 14 || m == 16) && grown > 0.4) {
         Marks.put(chunk, x, Y0 + 1, z, HEDGE); // the hedge has spread
      } else {
         int pick = hash(x, 4, z) % 40;
         if (pick < 4) {
            Marks.put(chunk, x, Y0 + 1, z, FERN);
         } else if (pick == 4) {
            Marks.put(chunk, x, Y0 + 1, z, DEAD_BUSH);
         }
      }
   }

   /**
    * One column of a ruined service building (barracks, stables) near the wall: rough walls broken down to
    * different heights, a cross wall, rubble and moss on the floor. `a` runs across it (-7..7), `b` along (-11..11).
    */
   private static void ruin(ChunkAccess chunk, int x, int z, int a, int b) {
      boolean wall = Math.abs(a) == 7 || Math.abs(b) == 11 || b == 2 && Math.abs(a) > 1;
      boolean door = Math.abs(b) == 11 && Math.abs(a) <= 1 || Math.abs(a) == 7 && Math.abs(b - 6) <= 1;
      double n = Terrain.noise(x / 4.5, z / 4.5, 361);
      Marks.put(chunk, x, Y0, z, n > 0.3 ? MOSS : (hash(x, 6, z) & 3) == 0 ? GRAVEL : COBBLE);
      if (wall && !door) {
         int top = (int) Math.round(4 + 5 * n);
         for (int h = 1; h <= top; h++) {
            boolean window = h >= 3 && h <= 4 && Math.floorMod(a + b, 5) == 0 && Math.abs(a) + Math.abs(b) < 17;
            if (!window) {
               Marks.put(chunk, x, Y0 + h, z, ROUGH[(hash(x, h, z) >>> 3) % ROUGH.length]);
            }
         }
      } else if (!wall) {
         int pile = (int) Math.round(1.6 * Terrain.noise(x / 2.5, z / 2.5, 362) - 0.3);
         for (int h = 1; h <= pile; h++) {
            Marks.put(chunk, x, Y0 + h, z, ROUGH[(hash(x, h, z) >>> 3) % ROUGH.length]);
         }
         if (pile <= 0 && n > 0.45) {
            Marks.put(chunk, x, Y0 + 1, z, MOSS_CARPET);
         }
      }
   }

   // ---- trees ----

   /**
    * A garden tree made by hand rather than the game's: a trunk with flared roots, boughs that reach out and
    * up, and a crown built from several uneven clumps of leaves. `size` 0 to 2. Its shape comes from its place.
    */
   private static void tree(int x, int z, int size, int base) {
      int s = hash(x, 77, z);
      int log = s % 3 == 0 ? 3 : 0, leaves = log == 3 ? 7 : 6;
      int trunk = 5 + 2 * size + (s >>> 4) % 3;
      for (int h = 1; h <= trunk; h++) {
         sprite(x, base + h, z, log);
      }
      if (size > 0) {
         for (int i = 0; i < 4; i++) {
            int rx = x + (i == 0 ? 1 : i == 1 ? -1 : 0), rz = z + (i == 2 ? 1 : i == 3 ? -1 : 0);
            for (int h = 1; h <= (hash(rx, 78, rz) % (size + 1)); h++) {
               sprite(rx, base + h, rz, log);
            }
         }
      }
      clump(x, base + trunk + 1, z, 3.0 + 0.8 * size, leaves);
      int boughs = 3 + size + (s >>> 8) % 2;
      double turn = (s >>> 10) % 628 / 100.0;
      for (int i = 0; i < boughs; i++) {
         double a = turn + i * 2 * Math.PI / boughs + ((hash(x + i, 79, z) % 100) - 50) / 120.0;
         int length = 3 + size + hash(x, 80 + i, z) % 2;
         int from = base + trunk - 1 - (i % 2) * (1 + size);
         int bx = x, by = from, bz = z;
         for (int j = 1; j <= length; j++) {
            bx = x + (int) Math.round(Math.cos(a) * j);
            bz = z + (int) Math.round(Math.sin(a) * j);
            by = from + j / 2;
            sprite(bx, by, bz, log + (Math.abs(Math.cos(a)) > Math.abs(Math.sin(a)) ? 1 : 2));
         }
         clump(bx, by + 1, bz, 2.4 + 0.5 * size, leaves);
      }
   }

   /** An uneven, slightly flattened ball of leaves. */
   private static void clump(int cx, int cy, int cz, double radius, int leaves) {
      int reach = (int) Math.ceil(radius);
      for (int dx = -reach; dx <= reach; dx++) {
         for (int dy = -reach; dy <= reach; dy++) {
            for (int dz = -reach; dz <= reach; dz++) {
               double d2 = dx * dx + dy * dy / 0.6 + dz * dz;
               if (d2 <= radius * radius * (0.7 + 0.4 * (hash(cx + dx, cy + dy, cz + dz) & 255) / 255.0)) {
                  sprite(cx + dx, cy + dy, cz + dz, leaves);
               }
            }
         }
      }
   }

   private static void sprite(int x, int y, int z, int kind) {
      TREES.computeIfAbsent(ChunkPos.asLong(x >> 4, z >> 4), key -> new ArrayList<>()).add(new int[] {x, y, z, kind});
   }

   // ---- stone ----

   /**
    * Wall stone: darkest and mossiest at the footing, white above, in soft clumps so no course is a flat band
    * and no single block repeats over a long run. `wet` (0 to 1) is how strongly rain streaks the spot: set just
    * under parapets and eaves, where water runs down the face.
    */
   private static BlockState stone(int x, int y, int z, double wet) {
      int h = y - Y0 - level((int) Math.sqrt((double) x * x + (double) z * z)), bits = hash(x, y, z);
      double v = 0.10 + 0.66 * Terrain.smooth(0, 11, h) + 0.18 * Terrain.noise(x / 8.0 + y / 11.0, z / 8.0 - y / 11.0, 301)
            + 0.06 * ((bits & 255) / 255.0 - 0.5) - 0.3 * wet * Math.max(0, Terrain.noise(x / 1.7, z / 1.7, 302));
      BlockState state = RAMP[Math.max(0, Math.min(RAMP.length - 1, (int) (v * RAMP.length)))];
      if (state == BRICKS) {
         int k = (bits >>> 8) % 12;
         return k == 0 ? CRACKED : k < 5 && h < 8 ? MOSSY : state;
      }
      return state;
   }

   /**
    * The castle's wall stone: black at the footing, dark brick through the body, weathered grey-green tuff in the
    * upper courses, in soft clumps; `wet` (0 to 1) darkens the streaks under parapets and eaves.
    */
   static BlockState dark(int x, int y, int z, double wet) {
      return dark(x, y, z, wet, y - Y0);
   }

   /** The same stone, as dark as it would be `h` blocks up the curtain wall. */
   static BlockState dark(int x, int y, int z, double wet, int h) {
      int bits = hash(x, y, z);
      double v = 0.04 + 0.66 * Terrain.smooth(0, 30, h) + 0.24 * Terrain.noise(x / 9.0 + y / 13.0, z / 9.0 - y / 13.0, 321)
            + 0.08 * ((bits & 255) / 255.0 - 0.5) - 0.34 * wet * Math.max(0, Terrain.noise(x / 1.7, z / 1.7, 322));
      BlockState state = DARK[Math.max(0, Math.min(DARK.length - 1, (int) (v * DARK.length)))];
      if (state == DEEP_BRICKS && (bits >>> 8) % 9 == 0) {
         return DEEP_CRACKED;
      }
      return state == TUFF_BRICKS && h < 10 && (bits >>> 8) % 3 == 0 ? MOSSY : state;
   }

   /** Paving flags: pale, with worn grey patches. */
   static BlockState paving(int x, int z) {
      if (Terrain.noise(x / 5.0, z / 5.0, 303) > 0.5) {
         return (hash(x, 8, z) & 1) == 0 ? ANDESITE : CRACKED;
      }
      return PAVING[(hash(x, 7, z) >>> 4) % PAVING.length];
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

   static int hash(int x, int y, int z) {
      int h = x * 0x27D4EB2D ^ y * 0x9E3779B1 ^ z * 0x165667B1;
      h ^= h >>> 15;
      h *= 0x85EBCA6B;
      return (h ^ h >>> 13) & 0x7FFFFFFF;
   }
}
