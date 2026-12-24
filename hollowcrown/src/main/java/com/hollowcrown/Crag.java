package com.hollowcrown;

import static com.hollowcrown.Citadel.*;
import static com.hollowcrown.CastleMeadow.*;
import static com.hollowcrown.CitadelTowers.*;
import static com.hollowcrown.CitadelKeep.*;
import static com.hollowcrown.Chapel.*;
import static com.hollowcrown.CitadelWings.*;
import static com.hollowcrown.Courtyard.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * The crag the Citadel stands on: its rock, ledges and ledge pines, the waterfall, the causeway, and the lawns and rim
 * wall on top (exterior overhaul 2026-12-23, docs/overhaul/ext-rock.md).
 *
 * The cliff is jointed rock: the plane outside the flat top is cut into cells six or seven blocks across, each with a
 * level top that lies on one of a few beds, so the face steps out and down in broken blocks instead of running round as
 * a drum. Soft beds are worn back a block and hard ones stand out over them. All of it stands outside the old rim: the
 * castle's ground is never cut.
 */
final class Crag {
   // ---- the rock ----

   private static final BlockState BLACKSTONE = Blocks.BLACKSTONE.defaultBlockState(), DEEP = Blocks.DEEPSLATE.defaultBlockState();
   private static final BlockState BASALT = Blocks.SMOOTH_BASALT.defaultBlockState(), TUFF = Blocks.TUFF.defaultBlockState();
   private static final BlockState STONE = Blocks.STONE.defaultBlockState(), ANDESITE = Blocks.ANDESITE.defaultBlockState();
   private static final BlockState RUBBLE = Blocks.COBBLESTONE.defaultBlockState(), MOSSY = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
   private static final BlockState GRAVEL = Blocks.GRAVEL.defaultBlockState(), CARPET = Blocks.MOSS_CARPET.defaultBlockState();
   /** The beds from the foot up, a block of height each: the sound rock, and what it breaks into where it is fractured. */
   private static final BlockState[] BED = {BLACKSTONE, BLACKSTONE, BLACKSTONE, DEEP, DEEP, BASALT, COBBLED, COBBLED, DEEP, DEEP, TUFF, TUFF,
         BASALT, TUFF, TUFF, STONE, STONE, TUFF, TUFF, STONE, ANDESITE, STONE, TUFF, STONE, STONE, STONE};
   private static final BlockState[] BROKEN = {DEEP, COBBLED, DEEP, COBBLED, BLACKSTONE, COBBLED, DEEP, TUFF, COBBLED, TUFF, COBBLED, COBBLED,
         COBBLED, STONE, ANDESITE, TUFF, RUBBLE, RUBBLE, STONE, TUFF, RUBBLE, MOSSY, MOSSY, RUBBLE, MOSSY, MOSSY};

   /** The rock at a spot: dark at the foot, tuff through the middle, pale weathered stone above, in beds that dip and swell together. */
   static BlockState rock(int x, int y, int z) {
      double bed = y - Palace.Y0 + 5.5 * Terrain.noise(x / 31.0, z / 31.0, 411) + 2.6 * Terrain.noise(x / 9.0, z / 9.0, 412) - 0.6;
      double broken = Terrain.noise(x / 6.5 + y * 0.31, z / 6.5 - y * 0.31, 413);
      int i = Math.max(0, Math.min(BED.length - 1, (int) Math.floor(bed)));
      return broken > 0.3 ? BROKEN[i] : BED[i];
   }

   /** How far the rock mass stands out beyond the flat top: bays where it is set back, spurs up to about 7 out. */
   private static double spur(double x, double z) {
      double a = Math.atan2((z - 31) / 100, x / 96), warp = Terrain.noise(Math.cos(a) * 2.2, Math.sin(a) * 2.2, 401);
      // spur and bay follow each other all the way round, no two of one length
      double b = 3.5 + 3.1 * Math.sin(17 * a + 7 * warp) + 3.4 * Terrain.noise(x / 25.0, z / 25.0, 403) + 2.6 * Terrain.noise(x / 11.0, z / 11.0, 404);
      if (x > 84) {
         // the waterfall comes down a cleft between two shoulders
         double dz = Math.abs(z - 19);
         b = Math.max(b, 7.4 - Math.abs(dz - 6.5) * 0.9);
      }
      return Math.max(0.6, Math.min(7.6, b));
   }

   /** The hard beds, whose tops make the ledges. */
   private static final int[] LEDGE = {0, 1, 3, 6, 9, 12, 15, 17, 19, 20, 22};
   private static final int CELL = 7;

   /** Columns already worked out on this thread, as place and top in one number: neighbours, ledges and pines ask for the same ones again. */
   private static final ThreadLocal<long[]> SEEN = ThreadLocal.withInitial(() -> new long[4096]);

   /** The top of the jointed rock at a column, before the soft beds are worn back; 0 beyond its foot. */
   private static int joint(int x, int z) {
      long[] seen = SEEN.get();
      int slot = (x & 63) << 6 | z & 63;
      long place = (long) (x + 4096) << 32 | (long) (z + 4096) << 8 | 0x80; // the 0x80 marks a slot that has been filled
      if ((seen[slot] & ~31L) == place) {
         return (int) (seen[slot] & 31);
      }
      int top = jointAt(x, z);
      seen[slot] = place | top;
      return top;
   }

   private static int jointAt(int x, int z) {
      double t = rim(x, z);
      if (t > 15) {
         return 0;
      }
      int gx = Math.floorDiv(x, CELL), gz = Math.floorDiv(z, CELL), id = 0;
      double near = 1e9, next = 1e9, sx = 0, sz = 0;
      double wx = x + 1.3 * Terrain.noise(x / 5.0, z / 5.0, 414), wz = z + 1.3 * Terrain.noise(x / 5.0, z / 5.0, 415);
      for (int cx = gx - 1; cx <= gx + 1; cx++) {
         for (int cz = gz - 1; cz <= gz + 1; cz++) {
            int h = Palace.hash(cx, 71, cz);
            double px = cx * CELL + (h & 0xFF) / 255.0 * CELL, pz = cz * CELL + (h >> 8 & 0xFF) / 255.0 * CELL;
            double d = Math.hypot(wx - px, wz - pz);
            if (d < near) {
               next = near;
               near = d;
               sx = px;
               sz = pz;
               id = h >> 16;
            } else if (d < next) {
               next = d;
            }
         }
      }
      double u = rim((int) Math.round(sx), (int) Math.round(sz)) - spur(sx, sz), loose = (id & 0xFF) / 255.0;
      double steep = 3.4 + 3.4 * Terrain.noise(sx / 19.0, sz / 19.0, 428); // sheer in one place, a broken slope in the next
      double top = 20.5 - Math.max(0, u + 9.5 / steep) * steep + (loose - 0.5) * 10;
      if (u > 1.5) {
         top = loose > 0.8 ? 0 : Math.min(top, 5); // fallen blocks at the foot
      }
      int level = 0;
      for (int l : LEDGE) {
         if (Math.abs(l - top) < Math.abs(level - top)) {
            level = l;
         }
      }
      // the joints between the blocks are worn, their corners broken off
      double joint = next - near;
      if (level > 1 && joint < 1.3) {
         level -= joint < 0.5 ? loose > 0.55 ? 8 : 3 : 1 + (Palace.hash(x, 72, z) >> 4 & 1);
      }
      if (t < 3 && level < 19) {
         // in the bays thin slabs and ribs still cling to the face, so the old rim never shows as a flat wall
         double wide = Terrain.noise(x / 5.5, z / 5.5, 431), high = Terrain.noise(x / 3.5, z / 3.5, 432);
         if (t < 1.5 + 2.6 * wide) {
            level = Math.max(level, (int) Math.round(13 + 6 * Terrain.noise(x / 8.0, z / 8.0, 433) + 9 * high));
            level = Math.min(level, 19);
         }
      }
      return t > 11 ? 0 : t > 8.5 + 1.5 * loose ? Math.max(0, Math.min(level, 3)) : Math.max(0, level);
   }

   /** The cliff at a column as bits: bit h is set where rock stands h above the meadow. An overhang must bear on a neighbour that stands on the ground. */
   static int cliff(int x, int z, double t) {
      int bits = beds(x, z, t), stands = grounded(bits), hung = bits & ~stands;
      if (hung == 0) {
         return bits;
      }
      int held = 0;
      for (Direction d : Direction.Plane.HORIZONTAL) {
         int nx = x + d.getStepX(), nz = z + d.getStepZ();
         double nt = rim(nx, nz);
         held |= nt <= 0 ? (1 << RISE) - 1 : grounded(beds(nx, nz, nt));
      }
      for (int h = 1; h <= 22; h++) {
         if ((hung >> h & 1) != 0) {
            int run = 0; // the blocks of this overhang, up to the next gap
            while ((hung >> h & 1) != 0) {
               run |= 1 << h++;
            }
            if ((run & held) == 0) {
               bits &= ~run;
            }
         }
      }
      return bits;
   }

   /** The part of a column's rock that stands on the ground without a gap. */
   private static int grounded(int bits) {
      return bits & (Integer.lowestOneBit(~(bits | 1)) - 1);
   }

   private static int beds(int x, int z, double t) {
      if (t > 14) {
         return 0;
      }
      double nx = Math.pow(x / 96.0, 3) / 96, nz = Math.pow((z - 31) / 100.0, 3) / 100, n = Math.hypot(nx, nz);
      nx /= n;
      nz /= n;
      int here = joint(x, z), out = -1, in = -1;
      double wear = Terrain.noise(x / 9.0, z / 9.0, 416), swell = Terrain.noise(x / 37.0, z / 37.0, 411);
      int bits = 0;
      for (int h = 1; h <= 22; h++) {
         int bed = Math.floorMod((int) Math.floor(h + 2.4 * swell + 60), 6);
         int top = here;
         if (bed == 0 && wear > -0.15) { // a soft bed, worn back
            out = out < 0 ? joint((int) Math.round(x + nx * 1.5), (int) Math.round(z + nz * 1.5)) : out;
            top = Math.min(here, out);
         } else if ((bed == 1 || bed == 2) && wear > 0 && t > 1.2) { // the hard bed over it stands out
            in = in < 0 ? joint((int) Math.round(x - nx * 1.4), (int) Math.round(z - nz * 1.4)) : in;
            top = Math.max(here, in);
         }
         if (h <= top) {
            bits |= 1 << h;
         }
      }
      if (deck(x, 140) >= 0 && z > 100 || Math.abs(x) <= 8 && z > 100) {
         bits &= (1 << Math.max(1, Math.min(18, deck(0, Math.max(z, 125)) - 1))) - 1; // never up through the causeway or over its sides
      }
      return bits;
   }

   /** How high the crag's rock stands above the meadow at a column outside its flat top. */
   static int cragTop(int x, int z, double t) {
      int bits = cliff(x, z, t);
      return bits == 0 ? 0 : 31 - Integer.numberOfLeadingZeros(bits);
   }

   // ---- what grows on it ----

   static final BlockState TRUNK = Blocks.SPRUCE_LOG.defaultBlockState();
   static final BlockState NEEDLES = Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true);
   private static final BlockState FERN = Blocks.FERN.defaultBlockState(), TUFT = Blocks.SHORT_GRASS.defaultBlockState();
   private static final BlockState AZALEA = Blocks.AZALEA.defaultBlockState();
   private static final double[] LAYER = {0, 1, 1.5, 1, 2.3, 1.5, 2.9, 1.5, 2.3};

   /** Small wind-bent pines on the crag's broad ledges, none at its foot (owner 2026-12-22). Writes this column's share; true if a trunk stands here. */
   static boolean tree(ChunkAccess chunk, int x, int z) {
      if (rim(x, z) > 14) {
         return false;
      }
      boolean trunk = false;
      for (int cx = Math.floorDiv(x - 5, 9); cx <= Math.floorDiv(x + 5, 9); cx++) {
         for (int cz = Math.floorDiv(z - 5, 9); cz <= Math.floorDiv(z + 5, 9); cz++) {
            int seed = Palace.hash(cx, 77, cz), px = cx * 9 + seed % 9, pz = cz * 9 + seed / 9 % 9;
            double tp = rim(px, pz);
            if (seed / 81 % 100 >= 62 || tp < 2.4 || tp > 9 || Math.abs(px) <= 13 && pz > 100 || px > 86 && Math.abs(pz - 19) <= 11) {
               continue;
            }
            int g = cragTop(px, pz, tp);
            if (g < 6 || g > 17 || flat(px, pz, g) < 3) {
               continue;
            }
            int tall = 5 + seed / 8100 % 4, bend = 2 + tall / 3;
            int lx = Math.abs(px) / 96.0 > Math.abs(pz - 31) / 100.0 ? Integer.signum(px) : 0, lz = lx == 0 ? Integer.signum(pz - 31) : 0;
            for (int dy = 1; dy <= tall + 1; dy++) {
               int dx = x - px - (dy > bend ? lx : 0), dz = z - pz - (dy > bend ? lz : 0), y = Palace.Y0 + g + dy;
               if (dx == 0 && dz == 0 && dy <= tall) {
                  set(chunk, x, y, z, TRUNK);
                  trunk |= dy == 1;
                  continue;
               }
               double r = dy < 3 ? 0 : LAYER[Math.min(LAYER.length - 1, tall + 1 - dy)], d = Math.hypot(dx, dz);
               if (dy >= 3 && d <= r && (d < r - 0.8 || Palace.hash(x, y, z) % 5 > 0)) {
                  Marks.putInAir(chunk, x, y, z, NEEDLES);
               }
            }
         }
      }
      return trunk;
   }

   /** How many of a column's four neighbours stand as high as it does. */
   private static int flat(int x, int z, int top) {
      int n = 0;
      for (Direction d : Direction.Plane.HORIZONTAL) {
         int nx = x + d.getStepX(), nz = z + d.getStepZ();
         double t = rim(nx, nz);
         if (t <= 0 || cragTop(nx, nz, t) >= top) {
            n++;
         }
      }
      return n;
   }

   /** Moss, turf and small plants on a ledge: turf only where the ledge is wide, so no bare earth shows down the face. */
   private static void ledge(ChunkAccess chunk, int x, int z, int top) {
      int y = Palace.Y0 + top, pick = Palace.hash(x, 73, z) % 100;
      double green = Terrain.noise(x / 8.0, z / 8.0, 417) + (top - 9) / 28.0;
      if (green < -0.12) {
         return;
      }
      boolean inner = flat(x, z, top) == 4;
      if (!inner) {
         if (green > 0.12) {
            set(chunk, x, y, z, top < 4 ? rock(x, y, z) : MOSS);
         } else if (top > 2 && pick < 55) {
            Marks.putInAir(chunk, x, y + 1, z, CARPET);
         }
         return;
      }
      set(chunk, x, y, z, green > 0.3 ? GRASS : MOSS);
      if (pick < 34) {
         Marks.putInAir(chunk, x, y + 1, z, pick < 5 && top > 5 ? AZALEA : pick < 18 ? FERN : TUFT);
      }
   }

   /** The sheltered ground in the bays at the cliff's foot: gravel under the drip of the rock, moss, fern. */
   private static void foot(ChunkAccess chunk, int x, int z) {
      double n = Terrain.noise(x / 5.0, z / 5.0, 429);
      int pick = Palace.hash(x, 76, z) % 100;
      if (n > 0.3) {
         set(chunk, x, Palace.Y0, z, GRAVEL);
      } else if (n < -0.25) {
         set(chunk, x, Palace.Y0, z, MOSS);
      }
      if (n <= 0.3 && pick < 46) {
         Marks.putInAir(chunk, x, Palace.Y0 + 1, z, pick < 24 ? FERN : TUFT);
      }
   }

   // ---- the waterfall ----

   private static final BlockState FALLING = WATER.setValue(LiquidBlock.LEVEL, 8), SPILL = WATER.setValue(LiquidBlock.LEVEL, 1);
   /** The upper fall's basin, blocks above the meadow. */
   private static final int BASIN = 8;

   /**
    * The waterfall on the east face: over the rim, down into a basin worn in a ledge, over that ledge into the pool.
    * True where the column is the fall's own. Falling water under a source, so the game leaves it as it stands.
    */
   private static boolean fall(ChunkAccess chunk, int x, int z) {
      int dz = Math.abs(z - 19), y0 = Palace.Y0;
      if (x < 90 || dz > 3 || x > 103) {
         return false;
      }
      boolean lip = x <= 96, drop = x <= 98, basin = x <= 101;
      int rock = lip ? dz <= 1 ? RISE - 1 : dz == 2 ? RISE : RISE + 1
            : drop ? dz <= 1 ? BASIN - 1 : 16 + (Palace.hash(x, 74, z) & 3)
            : basin ? dz <= 2 ? BASIN - 1 : BASIN + 2 + (x + z & 1) * (102 - x)
            : dz <= 1 ? 0 : dz == 2 ? BASIN - (x - 102) * 3 : BASIN - 2 - (x - 102) * 2;
      for (int h = 1; h <= rock; h++) {
         set(chunk, x, y0 + h, z, h == rock && dz >= 2 && h > 2 ? (x + z) % 3 == 0 ? MOSS : MOSSY : wet(x, y0 + h, z));
      }
      if (dz <= 1) {
         if (lip) {
            set(chunk, x, y0 + RISE, z, WATER);
         } else if (drop) {
            for (int h = BASIN + 1; h <= RISE; h++) {
               set(chunk, x, y0 + h, z, h == RISE ? SPILL : FALLING);
            }
         }
      }
      if (!lip && basin && rock == BASIN - 1) {
         set(chunk, x, y0 + BASIN, z, WATER);
      } else if (!basin && dz <= 1) {
         if (x == 102) {
            for (int h = 1; h <= BASIN; h++) {
               set(chunk, x, y0 + h, z, h == BASIN ? SPILL : FALLING);
            }
         }
         water(chunk, x, z);
      }
      return true;
   }

   /** The rock beside the water, always wet: no pale stone. */
   private static BlockState wet(int x, int y, int z) {
      BlockState state = rock(x, y, z);
      return state == STONE || state == ANDESITE ? TUFF : state == RUBBLE ? MOSSY : state;
   }

   private static void water(ChunkAccess chunk, int x, int z) {
      double r = Math.hypot(x - 108, z - 19);
      int deep = r < 4 ? 3 : 2;
      for (int h = 0; h < deep; h++) {
         set(chunk, x, Palace.Y0 - h, z, WATER);
      }
      set(chunk, x, Palace.Y0 - deep, z, Terrain.noise(x / 4.0, z / 4.0, 418) > 0 ? GRAVEL : TUFF);
   }

   /** The pool under the fall, closed all round (the valley has no brook): a ragged shore of gravel, moss and wet boulders. */
   private static boolean pool(ChunkAccess chunk, int x, int z, int high) {
      double r = Math.hypot(x - 108, z - 19), shore = 5.9 + 0.9 * Terrain.noise(x / 4.0, z / 4.0, 419);
      if (r > 8.4 || high > 2) {
         return false;
      }
      int y0 = Palace.Y0;
      for (int h = 1; h <= high; h++) {
         set(chunk, x, y0 + h, z, AIR);
      }
      if (r <= shore) {
         water(chunk, x, z);
         return true;
      }
      double stones = Terrain.noise(x / 3.2, z / 3.2, 420);
      for (int h = 1; h <= 3; h++) {
         set(chunk, x, y0 - h, z, TUFF);
      }
      set(chunk, x, y0, z, stones > 0.05 ? wet(x, y0 + 7, z) : r < shore + 1.2 ? GRAVEL : MOSS);
      if (stones > 0.05) {
         int tall = stones > 0.45 && r > shore + 0.7 ? 2 : 1;
         for (int h = 1; h <= tall; h++) {
            set(chunk, x, y0 + h, z, h == tall && stones > 0.25 ? MOSSY : wet(x, y0 + 7, z));
         }
      } else if (Palace.hash(x, 75, z) % 3 == 0 && r > shore + 0.6) {
         set(chunk, x, y0 + 1, z, FERN);
      }
      return true;
   }

   // ---- the causeway ----

   private static final BlockState TUFF_STEP = Blocks.POLISHED_TUFF_STAIRS.defaultBlockState(), TILE_SLAB = Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState();
   private static final BlockState BRICK_STEP = Blocks.DEEPSLATE_BRICK_STAIRS.defaultBlockState();
   /** How thick the causeway is over its arches, by blocks from the arch's point: a pointed arch 11 wide. */
   private static final int[] VAULT = {3, 3, 4, 5, 7, 10};

   /** The causeway's deck above the meadow at a column, or -1 where there is none: level from the gate, then a long ramp down south. */
   static int deck(int x, int z) {
      if (Math.abs(x) > 5 || z < 125 || z > 214) {
         return -1;
      }
      return z <= 134 ? RISE : RISE - (z - 134) / 4;
   }

   /** Cut masonry in courses: black at the foot, brick above it, worn in patches and not by the single stone. */
   private static BlockState ashlar(int x, int y, int z) {
      int h = y - Palace.Y0;
      double worn = Terrain.noise((x + z) / 5.0, y / 3.0, 422);
      if (h <= 3) {
         return worn > 0.3 ? BLACK_CRACKED : BLACK;
      }
      return h % 6 == 0 ? POLISHED : worn > 0.36 ? CRACKED : worn < -0.5 ? COBBLED : BRICK;
   }

   /** One column of the causeway between its faces: deck, arches, piers, and the parapet on its edge. */
   private static void bridge(ChunkAccess chunk, int x, int z, int deck, int high) {
      int y0 = Palace.Y0, a = Math.floorMod(z, 14), ax = Math.abs(x), off = Math.abs(a - 8);
      boolean pier = a < 3, face = ax == 5;
      int from = pier ? 1 : Math.max(1, Math.min(deck - 1, deck(0, Math.min(214, z - a + 8)) - VAULT[off] + 1));
      if (high == 0 && from > 1) {
         double floor = Terrain.noise(x / 5.0, z / 5.0, 423);
         set(chunk, x, y0, z, floor > 0.2 ? GRAVEL : floor > -0.25 ? MOSS : Blocks.COARSE_DIRT.defaultBlockState());
      }
      Direction in = a < 8 ? Direction.NORTH : Direction.SOUTH;
      for (int h = from; h <= deck; h++) {
         boolean ring = !pier && face && h <= from + 1 && h < deck && from > 1;
         BlockState state = ring ? TRIM : ashlar(x, y0 + h, z);
         if (h == from && from > 1 && off > 0 && off < 5 && h > high) {
            state = (face ? TUFF_STEP : BRICK_STEP).setValue(StairBlock.FACING, in).setValue(StairBlock.HALF, Half.TOP);
         } else if (h == deck) {
            // where the ramp drops a block the edge is a stair, so it is walked and not jumped
            boolean edge = z < 214 && deck(0, z + 1) < deck && !face;
            state = edge ? (ax == 4 ? TUFF_STEP : STEP).setValue(StairBlock.FACING, Direction.NORTH) : ax == 0 || ax == 4 ? TRIM : Palace.paving(x, z);
         }
         set(chunk, x, y0 + h, z, state);
      }
      for (int h = deck + 1; h <= Math.max(deck + 6, 24); h++) {
         set(chunk, x, y0 + h, z, AIR);
      }
      if (off == 0 && ax == 0 && from > 9 && high < from - 5) {
         // a lamp hangs in the point of each tall arch
         set(chunk, x, y0 + from - 1, z, CHAIN);
         set(chunk, x, y0 + from - 2, z, HANGING);
      }
      if (face && deck > 0) {
         boolean post = a == 1;
         set(chunk, x, y0 + deck + 1, z, pier ? POLISHED : off == 0 ? CARVED : BRICK);
         set(chunk, x, y0 + deck + 2, z, post ? CARVED : pier ? POLISHED : SLAB);
         if (post) {
            set(chunk, x, y0 + deck + 3, z, TRIM);
            set(chunk, x, y0 + deck + 4, z, LANTERN);
         } else if (pier) {
            set(chunk, x, y0 + deck + 3, z, SLAB);
         }
      }
   }

   /** What stands out from the causeway's sides, up to two blocks: pier buttresses on battered feet, a corbelled course under the parapet, the end posts. */
   private static void flank(ChunkAccess chunk, int x, int z) {
      int y0 = Palace.Y0, a = Math.floorMod(z, 14), ax = Math.abs(x), deck = deck(0, z);
      Direction in = x > 0 ? Direction.WEST : Direction.EAST;
      if (z >= 211) {
         // the south end: a pair of stout posts where the road meets the ramp
         if (z <= 215) {
            boolean core = ax == 6 && z == 213, corner = ax == 7 && (z == 211 || z == 215);
            int tall = core ? 6 : corner ? 1 : z == 211 || z == 215 ? 3 : 4;
            for (int h = 0; h <= tall; h++) {
               set(chunk, x, y0 + h, z, h == 4 ? POLISHED : core && h == 5 ? CARVED : core && h == 6 ? TRIM : ashlar(x, y0 + h, z));
            }
            set(chunk, x, y0 + tall + 1, z, core ? LANTERN : SLAB);
         }
         return;
      }
      if (deck < 1) {
         return;
      }
      if (a < 3) {
         int tall = ax == 6 ? deck + 1 : a == 1 ? deck - 6 : 0, foot = Math.min(ax == 6 ? 4 : 3, deck - 2);
         tall = ax == 6 && a != 1 ? deck - 2 : tall;
         tall = Math.max(tall, foot);
         for (int h = 0; h <= tall; h++) {
            set(chunk, x, y0 + h, z, h == tall && h > 0 ? BRICK_STEP.setValue(StairBlock.FACING, in) : ashlar(x, y0 + h, z));
         }
         if (ax == 6 && a == 1) {
            set(chunk, x, y0 + deck, z, TRIM);
            return;
         }
      }
      if (ax == 6 && deck >= 2) {
         if ((z & 1) == 0 || a < 3) {
            set(chunk, x, y0 + deck - 1, z, STEP.setValue(StairBlock.FACING, in).setValue(StairBlock.HALF, Half.TOP));
         }
         set(chunk, x, y0 + deck, z, TILE_SLAB);
      }
   }

   static void outside(ChunkAccess chunk, int x, int z, double t) {
      if (fall(chunk, x, z)) {
         return;
      }
      int y0 = Palace.Y0, bits = cliff(x, z, t), high = bits == 0 ? 0 : 31 - Integer.numberOfLeadingZeros(bits);
      if (pool(chunk, x, z, high)) {
         return;
      }
      for (int h = 1; h <= high; h++) {
         if ((bits >> h & 1) != 0) {
            set(chunk, x, y0 + h, z, rock(x, y0 + h, z));
         }
      }
      int deck = deck(x, z);
      if (deck >= 0) {
         bridge(chunk, x, z, deck, high);
         return;
      }
      if (high > 0) {
         set(chunk, x, y0, z, rock(x, y0, z));
         tree(chunk, x, z);
         ledge(chunk, x, z, high);
      } else {
         CastleMeadow.column(chunk, x, z, t, high);
         tree(chunk, x, z); // a ledge pine's branches reach out over the meadow
         if (t < 6) {
            foot(chunk, x, z);
         }
      }
      if (z >= 125 && z <= 215 && Math.abs(x) <= 7) {
         flank(chunk, x, z);
      }
   }

   // ---- the top ----

   /** The low wall on the rim: an outer parapet with merlons, a step behind it, a pier now and then; in places the rock itself comes up through its foot. */
   private static void rimWall(ChunkAccess chunk, int x, int z, double t) {
      boolean side = Math.pow(Math.abs(x) / 96.0, 3) > Math.pow(Math.abs(z - 31) / 100.0, 3);
      int along = side ? z : x, m = Math.floorMod(along, 16), ax = Math.abs(x);
      boolean head = z > 120 && ax <= 7, pier = m < 3 || head; // the two piers where the causeway comes in
      boolean outer = t > -1.1;
      int bare = Terrain.noise(x / 9.0, z / 9.0, 424) > 0.22 ? 1 : 0;
      for (int h = 0; h <= 2; h++) {
         BlockState state = h == 0 && bare == 1 || h == 1 && outer && Terrain.noise(x / 9.0, z / 9.0, 424) > 0.42 ? rock(x, F + h, z)
               : h == 0 ? BLACK : pier ? POLISHED : Terrain.noise(along / 5.0, (F + h) / 2.0, 425) > 0.3 ? CRACKED : BRICK;
         if (h < 2 || outer || pier) {
            set(chunk, x, F + h, z, state);
         } else {
            set(chunk, x, F + h, z, SLAB);
         }
      }
      if (head) {
         set(chunk, x, F + 3, z, BRICK);
         set(chunk, x, F + 4, z, ax == 6 && outer ? CARVED : SLAB);
         if (ax == 6 && outer) {
            set(chunk, x, F + 5, z, LANTERN);
         }
      } else if (pier) {
         set(chunk, x, F + 3, z, m == 1 ? CARVED : SLAB);
      } else if (outer && Math.floorMod(along, 4) >= 2) {
         set(chunk, x, F + 3, z, PALE);
      } else if (outer) {
         set(chunk, x, F + 3, z, TILE_SLAB);
      }
   }

   /** The top of the crag where nothing stands: the lawns, the rim wall, the path inside it, the stream to the fall. */
   static void grounds(ChunkAccess chunk, int x, int z, double t) {
      int ax = Math.abs(x);
      if (t > -2.2 && !(ax <= 5 && z > 100) && !(x > 90 && Math.abs(z - 19) <= 2)) {
         rimWall(chunk, x, z, t);
         return;
      }
      boolean ring = Math.abs(t + 6) < 1.5;
      if (x > 84 && Math.abs(z - 19) <= 1) {
         // the path steps over the stream on slabs that stand in it
         set(chunk, x, F, z, ring ? TILE_SLAB.setValue(SlabBlock.TYPE, SlabType.TOP).setValue(SlabBlock.WATERLOGGED, true) : WATER);
         return;
      }
      boolean court = ax <= 27 && z >= 12 && z <= 97;
      if ((z == 125 || z == 126) && ax <= 5) {
         porch(chunk, x, z);
         return;
      }
      double ap = rho(x, z + 34);
      if (ap > 14 && ap <= 16.2 && z + 34 < 4 && hip(x, z + 34, ap) && blockAt(x, z) == null) {
         buttress(chunk, x, z, ap);
         return;
      }
      if (!court) {
         int[] face = face(x, z);
         if (face != null) {
            facade(chunk, x, z, face);
            return;
         }
         lawn(chunk, x, z, t, ring);
         return;
      }
      Courtyard.column(chunk, x, z);
      CitadelWings.courtFace(chunk, x, z);
   }

   private static void lawn(ChunkAccess chunk, int x, int z, double t, boolean ring) {
      int ax = Math.abs(x), pick = Palace.hash(x, 6, z) % 100;
      if (z >= 127 && ax <= 5) {
         set(chunk, x, F, z, ax == 0 || ax >= 4 ? TRIM : Palace.paving(x, z)); // the causeway's paving runs on to the gate
         return;
      }
      if (ax <= 4 && z > 110 || ring) {
         set(chunk, x, F, z, Palace.paving(x, z));
         return;
      }
      boolean clear = !built(x + 1, z) && !built(x - 1, z) && !built(x, z + 1) && !built(x, z - 1);
      if (x > 82 && Math.abs(z - 19) <= 3) {
         set(chunk, x, F, z, Math.abs(z - 19) == 2 || x <= 84 ? MOSSY : MOSS); // the stream's stone edge
         return;
      }
      double crop = Terrain.noise(x / 5.0, z / 5.0, 426), green = Terrain.noise(x / 9.0, z / 9.0, 427);
      if (t > -4.4 && crop > 0.24 && clear && ax > 9) {
         // the crag's own rock shows through the turf along the wall
         int tall = crop > 0.52 ? 2 : 1;
         for (int h = 0; h <= tall; h++) {
            set(chunk, x, F + h, z, h == tall && crop < 0.62 ? MOSSY : rock(x, F + h, z));
         }
         return;
      }
      set(chunk, x, F, z, green > 0.34 ? MOSS : GRASS);
      if (clear && pick >= 70) {
         set(chunk, x, F + 1, z, WILD[pick % 4]);
      }
   }
}
