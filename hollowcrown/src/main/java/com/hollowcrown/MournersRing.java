package com.hollowcrown;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * The Mourners' Ring (docs/overhaul/WASTELAND.md, section 4): the funeral's own road, seven wide, all the way round the ash
 * and past every new place. Its way is {@link RingPath}; its bed goes level through the land, cut into ridges, heaped over
 * hollows, on piers over the channels, in half steps, so it is walked without a jump. Dark stone with a pale line down the
 * middle, so nobody takes it for one of the four roads. What stands beside it is drawn by WasteRoadside.
 */
final class MournersRing {
   static final double HALF = 2.9;
   /** The bed never rises or falls faster than this, and is a bridge where it lies this far over the land. */
   private static final double STEEP = 0.3, BRIDGE = 3;
   /** Half the widest gap a bridge spans. */
   private static final int SPAN = 24;
   private static final BlockState AIR = Blocks.AIR.defaultBlockState();
   private static final int N = RingLine.N;
   private static final double[] X = RingLine.X, Z = RingLine.Z;

   private MournersRing() {
   }

   // ---- its bed ----

   private static final class Bed {
      static final double[] Y = new double[N];
      static final boolean[] BRIDGED = new boolean[N];

      static {
         double[] land = new double[N];
         boolean[] road = new boolean[N];
         for (int i = 0; i < N; i++) {
            int x = (int) Math.round(X[i]), z = (int) Math.round(Z[i]);
            land[i] = Terrain.exact(x, z);
            if (Terrain.trail(x, z) < 7) { // it meets one of the four roads at that road's own height
               road[i] = true;
               land[i] = WasteRoads.top(x, z) - 1.5;
            }
         }
         // a dip as narrow as a channel is spanned, not walked through
         double[] rim = widest(widest(land, SPAN, 1), SPAN, -1);
         for (int i = 0; i < N; i++) {
            if (rim[i] - land[i] > BRIDGE + 0.6 && !road[i]) {
               land[i] = rim[i];
            }
         }
         int w = 16;
         double[] y = new double[N];
         for (int i = 0; i < N; i++) {
            double sum = 0, weight = 0;
            for (int k = -w; k <= w; k++) {
               double g = w + 1 - Math.abs(k);
               sum += g * land[Math.floorMod(i + k, N)];
               weight += g;
            }
            y[i] = sum / weight;
         }
         for (int i = 0; i < N; i++) {
            if (road[i]) {
               y[i] = land[i];
            }
         }
         // the highest bed that is never steeper than allowed below the wish, and the lowest above it; between the two
         double[] low = y.clone(), high = y.clone();
         for (int turn = 0; turn < 2; turn++) {
            for (int i = 0; i < N; i++) {
               int b = (i + N - 1) % N;
               low[i] = Math.min(low[i], low[b] + STEEP);
               high[i] = Math.max(high[i], high[b] - STEEP);
            }
            for (int i = N - 1; i >= 0; i--) {
               int b = (i + 1) % N;
               low[i] = Math.min(low[i], low[b] + STEEP);
               high[i] = Math.max(high[i], high[b] - STEEP);
            }
         }
         for (int i = 0; i < N; i++) {
            Y[i] = (low[i] + high[i]) / 2;
         }
         // back to the roads' own height where the limit has moved it
         for (int i = 0; i < N; i++) {
            if (road[i] && !road[(i + N - 1) % N]) {
               int m = i;
               while (road[(m + 1) % N]) {
                  m++;
               }
               m = (i + m) / 2;
               double off = land[m % N] - Y[m % N];
               for (int k = -60; k <= 60; k++) {
                  Y[Math.floorMod(m + k, N)] += off * (1 - Terrain.smooth(5, 60, Math.abs(k)));
               }
            }
         }
         boolean[] over = new boolean[N];
         for (int i = 0; i < N; i++) {
            over[i] = !road[i] && Y[i] - Terrain.exact((int) Math.round(X[i]), (int) Math.round(Z[i])) > BRIDGE;
         }
         for (int i = 0; i < N; i++) {
            for (int k = -3; k <= 3; k++) {
               BRIDGED[i] |= over[Math.floorMod(i + k, N)];
            }
         }
      }
   }

   /** The highest (sign 1) or lowest (-1) value within so many blocks along the line. */
   private static double[] widest(double[] of, int reach, int sign) {
      double[] out = new double[N];
      for (int i = 0; i < N; i++) {
         double best = -1e9;
         for (int k = -reach; k <= reach; k++) {
            best = Math.max(best, sign * of[Math.floorMod(i + k, N)]);
         }
         out[i] = sign * best;
      }
      return out;
   }

   /** The height of the bed at a point, before the paving. */
   static double bed(int i) {
      return Bed.Y[Math.floorMod(i, N)];
   }

   static boolean bridged(int i) {
      return Bed.BRIDGED[Math.floorMod(i, N)];
   }

   /** The finished ground of a column: `top` is where feet stand, `mat` its stone (null: what lies there), and how it is held up. */
   private record Column(double top, Block mat, boolean deck, boolean pier, boolean arch, boolean rail) {
      int y() {
         return (int) Math.floor(this.top) - 1;
      }
   }

   private static Column column(int x, int z) {
      int i = RingLine.nearest(x, z);
      if (i < 0) {
         return null;
      }
      double way = Math.hypot(X[i] - x, Z[i] - z), half = HALF + 0.3 * Terrain.noise(x / 27.0, z / 27.0, 7710), over = way - half - 1;
      if (over > 13) {
         return null;
      }
      double trail = Terrain.trail(x, z), main = Land.roadHalf(x, z) + 1;
      if (trail <= main || Waste.near(x, z, 0) || Camps.pad(x, z)) {
         return null; // the old road runs through; places and camps have their own ground
      }
      double land = Terrain.exact(x, z), bed = Bed.Y[i];
      if (Bed.BRIDGED[i]) {
         if (over > 0) {
            return null;
         }
         int at = i % 15;
         double top = Math.round(2 * bed + 3) / 2.0;
         boolean rail = way > half && Terrain.noise(x / 6.0, z / 6.0, 7715) > -0.35;
         return new Column(rail ? Math.floor(top) : top, way > half ? Blocks.COBBLED_DEEPSLATE : stone(x, z, i, way), true, at < 3, at == 3 || at == 14, rail);
      }
      double diff = bed - land, wide = Math.min(12, 2.5 + 1.6 * Math.abs(diff));
      if (over > wide) {
         return null;
      }
      double t = over <= 0 ? 0 : Terrain.smooth(0, wide, over), top = (bed + 1.5) * (1 - t) + (land + 1) * t;
      double join = Terrain.smooth(0, 5, trail - main);
      if (join < 1) {
         top = WasteRoads.top(x, z) * (1 - join) + top * join;
      }
      Block mat = over > 0 ? null : way > half ? kerb(x, z) : stone(x, z, i, way);
      if (mat == null) {
         return new Column(Math.floor(top * 8) / 8, null, false, false, false, false);
      }
      boolean proud = way > half && Terrain.noise(x / 9.0, z / 9.0, 7711) > 0.1 && join >= 1;
      return new Column(Math.round(2 * top) / 2.0 + (proud ? 0.5 : 0), mat, false, false, false, false);
   }

   private static Block kerb(int x, int z) {
      double run = Terrain.noise(x / 7.0, z / 7.0, 7712) + 0.5 * (Land.unit(x, z, 7713) - 0.5);
      return run < -0.4 ? null : run > 0.3 ? Blocks.POLISHED_BLACKSTONE : Blocks.POLISHED_DEEPSLATE;
   }

   /** Dark paving in patches, the pale line of the procession down the middle, tongues of ash across; null where the ash has it. */
   private static Block stone(int x, int z, int i, double way) {
      double u = Land.unit(x, z, 7714), kept = Terrain.noise(i / 70.0, 3.5, 7716);
      double tongue = Terrain.noise(x / 8.0, z / 8.0, 7717) + 0.35 * (u - 0.5);
      // pale stones, worn and mended, now two abreast and now one: they outlast the rest, so one can always follow them
      if (way < 0.85 + 0.55 * Terrain.noise(x / 11.0, z / 11.0, 7721) && u > 0.14) {
         return tongue > (kept > -0.2 ? 0.8 : 0.5) ? null : u < 0.42 ? Blocks.POLISHED_ANDESITE : u < 0.78 ? Blocks.DIORITE : u < 0.9 ? Blocks.POLISHED_DIORITE : Blocks.ANDESITE;
      }
      if (tongue > (kept > -0.2 ? 0.5 : 0.16)) {
         return null;
      }
      double patch = Terrain.noise(x / 4.0, z / 4.0, 7718) + 0.9 * (u - 0.5);
      return patch > 0.45 ? Blocks.TUFF_BRICKS : patch > -0.12 ? Blocks.DEEPSLATE_BRICKS : patch > -0.4 ? Blocks.COBBLED_DEEPSLATE : patch > -0.62 ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.TUFF;
   }

   private static Block slab(Block mat) {
      return mat == Blocks.POLISHED_DIORITE ? Blocks.POLISHED_DIORITE_SLAB : mat == Blocks.DIORITE ? Blocks.DIORITE_SLAB : mat == Blocks.POLISHED_ANDESITE ? Blocks.POLISHED_ANDESITE_SLAB
            : mat == Blocks.ANDESITE ? Blocks.ANDESITE_SLAB : mat == Blocks.TUFF_BRICKS ? Blocks.TUFF_BRICK_SLAB : mat == Blocks.TUFF ? Blocks.TUFF_SLAB : mat == Blocks.COBBLED_DEEPSLATE ? Blocks.COBBLED_DEEPSLATE_SLAB
            : mat == Blocks.POLISHED_BLACKSTONE ? Blocks.POLISHED_BLACKSTONE_SLAB : mat == Blocks.POLISHED_DEEPSLATE ? Blocks.POLISHED_DEEPSLATE_SLAB : Blocks.DEEPSLATE_BRICK_SLAB;
   }

   /** The y of the highest whole block of the finished ground by the road, or null where the road changes nothing. */
   static Integer ground(int x, int z) {
      Column c = column(x, z);
      return c == null ? null : c.y();
   }

   // ---- into the chunk ----

   static void place(ChunkAccess chunk) {
      int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
      if (RingLine.way(x0 + 8, z0 + 8) > 29) {
         return;
      }
      for (int i = 0; i < 256; i++) {
         int x = x0 + (i >> 4), z = z0 + (i & 15);
         Column c = column(x, z);
         if (c != null) {
            place(chunk, x, z, c);
         }
      }
   }

   private static void place(ChunkAccess chunk, int x, int z, Column c) {
      int land = Terrain.height(x, z), y = c.y(), eighths = (int) Math.round((c.top - Math.floor(c.top)) * 8);
      BlockState own = chunk.getBlockState(new BlockPos(x, land, z));
      if (own.isAir() || own.getBlock() instanceof SnowLayerBlock) {
         own = Blocks.TUFF.defaultBlockState();
      }
      if (c.deck) {
         // a whole course under the paving, and piers that spread under it
         for (int up = y + 1; up <= y + 4; up++) {
            Marks.put(chunk, x, up, z, AIR);
         }
         Marks.put(chunk, x, y, z, (c.mat == null ? Blocks.COBBLED_DEEPSLATE : c.mat).defaultBlockState());
         if (eighths > 0 && !c.rail) {
            Marks.put(chunk, x, y + 1, z, slab(c.mat).defaultBlockState());
         }
         if (c.rail) {
            Marks.put(chunk, x, y + 1, z, Blocks.COBBLED_DEEPSLATE_WALL.defaultBlockState());
         }
         if (y - 1 > land) {
            Marks.put(chunk, x, y - 1, z, Blocks.DEEPSLATE_BRICKS.defaultBlockState());
         }
         if (c.arch && y - 2 > land) {
            Marks.put(chunk, x, y - 2, z, Blocks.DEEPSLATE_BRICKS.defaultBlockState());
         }
         for (int up = land - 1; c.pier && up < y - 1; up++) {
            double u = Land.unit(x * 31 + up, z, 7719);
            Marks.put(chunk, x, up, z, (u < 0.6 ? Blocks.DEEPSLATE_BRICKS : u < 0.8 ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.COBBLED_DEEPSLATE).defaultBlockState());
         }
         return;
      }
      for (int up = land; up < y; up++) {
         Marks.put(chunk, x, up, z, up < y - 1 ? Blocks.TUFF.defaultBlockState() : own);
      }
      Marks.put(chunk, x, y, z, c.mat != null ? c.mat.defaultBlockState() : own);
      for (int up = y + 1; up <= Math.max(land, y) + 3; up++) {
         Marks.put(chunk, x, up, z, AIR);
      }
      if (eighths > 0) {
         eighths = eighths == 4 ? 5 : eighths; // feet sink an eighth into loose ash, and half a block of it must still be a step
         Marks.put(chunk, x, y + 1, z, c.mat != null ? slab(c.mat).defaultBlockState() : Fill.state(Mat.of(own.is(Blocks.GRAY_CONCRETE_POWDER) ? Mat.CINDER_LAYERS : Mat.ASH_LAYERS, eighths)));
      }
   }
}
