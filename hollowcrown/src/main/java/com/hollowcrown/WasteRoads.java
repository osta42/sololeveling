package com.hollowcrown;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * The Greywaste's four stone roads (docs/overhaul/outer/ash-roads.md). Land.road picks the stones; here the road gets
 * its bed, level across and in half steps along, so it can be walked without a jump; then the faint side trails to the
 * places near it and the stubs of older roads. What stands beside it is WasteRoadside's.
 */
final class WasteRoads {
   private static final BlockState AIR = Blocks.AIR.defaultBlockState();
   /** The road's bed may lie this far above or below the land. */
   private static final double CUT = 1;
   /** Beyond the kerbs the ground comes back to the land over this many blocks. */
   private static final double SHOULDER = 2.5;

   private WasteRoads() {
   }

   // ---- the road's bed ----

   /** Each road's middle line and its height, block by block outward from FROM. */
   private static final class Bed {
      static final int FROM = Region.RANGE_INNER + 200, TO = Region.FOG_WALL + 12, REACH = 7;
      static final double[][] X = new double[4][TO - FROM + 1], Z = new double[4][TO - FROM + 1], Y = new double[4][TO - FROM + 1];

      static {
         int n = TO - FROM + 1;
         for (int k = 0; k < 4; k++) {
            double[] land = new double[n];
            for (int i = 0; i < n; i++) {
               double a = Terrain.routeAngle(k, FROM + i);
               X[k][i] = (FROM + i) * Math.cos(a);
               Z[k][i] = (FROM + i) * Math.sin(a);
               land[i] = Terrain.exact((int) Math.round(X[k][i]), (int) Math.round(Z[k][i]));
            }
            for (int i = 0; i < n; i++) {
               double sum = 0, weight = 0;
               for (int j = Math.max(0, i - REACH); j <= Math.min(n - 1, i + REACH); j++) {
                  double w = REACH + 1 - Math.abs(i - j);
                  sum += w * land[j];
                  weight += w;
               }
               Y[k][i] = sum / weight;
            }
         }
      }

      /** The bed's height where the middle line comes nearest. */
      static double at(int x, int z, double r) {
         double best = Double.MAX_VALUE, y = 0;
         int mid = Math.min(TO - FROM, Math.max(0, (int) Math.round(r) - FROM));
         for (int k = 0; k < 4; k++) {
            if (Math.abs(X[k][mid] - x) + Math.abs(Z[k][mid] - z) > 60) {
               continue;
            }
            for (int i = Math.max(0, mid - 12); i <= Math.min(TO - FROM, mid + 12); i++) {
               double dx = X[k][i] - x, dz = Z[k][i] - z, d = dx * dx + dz * dz;
               if (d < best) {
                  best = d;
                  y = Y[k][i];
               }
            }
         }
         return y;
      }
   }

   /** 0 on ground that is another builder's (a place, a camp, the forest), rising to 1 over eight blocks. */
   private static double ours(int x, int z, double r) {
      if (!Range.ash(x, z, r)) {
         return 0;
      }
      double free = Terrain.smooth(0.97, 0.999, Range.blight(x, z));
      for (Waste.Site s : Waste.SITES) {
         if (Math.abs(x - s.x()) < s.reach() + 9 && Math.abs(z - s.z()) < s.reach() + 9) {
            free = Math.min(free, Terrain.smooth(0, 8, Math.hypot(x - s.x(), z - s.z()) - s.reach()));
         }
      }
      for (Camps.Camp c : Camps.ALL) {
         // Land leaves the road out one block, and no more, round a camp's square
         free = Math.min(free, Terrain.smooth(0, 8, Math.max(Math.abs(x - c.x()), Math.abs(z - c.z())) - c.size().reach - 1));
      }
      return free;
   }

   /** The finished ground of a column by the road: `top` is where feet stand, to an eighth; `mat` its stone, 0 for ash. */
   private record Column(double top, int mat) {
      /** The y of its highest whole block. */
      int y() {
         return (int) Math.floor(this.top) - 1;
      }
   }

   /** The road and its shoulders, or null where the land is left as it is. */
   private static Column column(int x, int z) {
      double way = Terrain.trail(x, z);
      if (way > 7) {
         return null;
      }
      double half = Land.roadHalf(x, z), over = way - half - 1;
      if (over > SHOULDER) {
         return null;
      }
      double r = Math.sqrt((double) x * x + (double) z * z), ours = ours(x, z, r);
      if (ours <= 0) {
         return null;
      }
      double land = Terrain.exact(x, z), bed = Math.max(-CUT, Math.min(CUT, Bed.at(x, z, r) - land));
      double top = land + 1.5 + bed * ours * (over > 0 ? 1 - over / SHOULDER : 1);
      int[] stone = {0};
      if (over <= 0) {
         Land.road(new Land.Sink() {
            @Override
            public void fill(int x, int z, int top, int interior) {
            }

            @Override
            public void set(int x, int y, int z, int mat) {
               stone[0] = mat;
            }

            @Override
            public void add(int x, int y, int z, int mat) {
            }
         }, x, z, 0, way, Land.unit(x, z, 151), true);
      }
      if (way < half - 1 && Land.roadState(x, z) < 0.05 && Terrain.noise(x / 7.0, z / 7.0, 1304) > 0.25) {
         top -= 0.5 * ours; // the paving has sunk here
      }
      if (stone[0] == 0) {
         return new Column(Math.floor(top * 8) / 8, 0);
      }
      // in runs the kerbs still stand half a block proud, so the road's two edges show from far off
      boolean proud = way > half && ours > 0.5 && RingLine.way(x, z) > MournersRing.HALF + 2 && Terrain.noise(x / 8.0, z / 8.0, 1305) + 0.3 * (Land.unit(x, z, 1306) - 0.5) > 0.12;
      return new Column(Math.round(2 * top) / 2.0 + (proud ? 0.5 : 0), stone[0]);
   }

   /** The y of the highest whole block of the finished ground, the road's shoulders counted. */
   static int ground(int x, int z) {
      Column c = column(x, z);
      Integer ring = MournersRing.ground(x, z);
      return ring != null ? ring : c == null ? Terrain.height(x, z) : c.y();
   }

   /** Where feet stand on the finished ground here: the road's, or the land's. */
   static double top(int x, int z) {
      Column c = column(x, z);
      return c == null ? Terrain.exact(x, z) + 1 : c.top;
   }

   private static BlockState half(int mat) {
      if (mat == Mat.GRAVEL) {
         return Fill.state(Mat.of(Mat.CINDER_LAYERS, 5));
      }
      Block slab = mat == Mat.ANDESITE ? Blocks.ANDESITE_SLAB : mat == Mat.COBBLE ? Blocks.COBBLESTONE_SLAB : mat == Mat.TUFF ? Blocks.TUFF_SLAB
            : mat == Mat.COBBLED_DEEPSLATE || mat == Mat.DEEPSLATE ? Blocks.COBBLED_DEEPSLATE_SLAB : Blocks.STONE_BRICK_SLAB;
      return slab.defaultBlockState();
   }

   private static void road(ChunkAccess chunk, int x, int z) {
      Column c = column(x, z);
      int land = Terrain.height(x, z);
      if (c == null || taken(chunk, x, land, z)) {
         return;
      }
      int y = c.y(), eighths = (int) Math.round((c.top - Math.floor(c.top)) * 8);
      BlockState own = chunk.getBlockState(new BlockPos(x, land, z));
      if (own.isAir() || own.getBlock() instanceof SnowLayerBlock) {
         own = Blocks.TUFF.defaultBlockState(); // loose ash carries nobody: it would be a hole in the road
      }
      for (int up = land + 1; up < y; up++) {
         Marks.put(chunk, x, up, z, Blocks.TUFF.defaultBlockState());
      }
      Marks.put(chunk, x, y, z, c.mat != 0 ? Fill.state(c.mat) : own);
      for (int up = y + 1; up <= Math.max(land, y) + 2; up++) {
         Marks.put(chunk, x, up, z, AIR);
      }
      if (eighths > 0) {
         // feet sink an eighth into loose ash, and half a block of it must still be a step
         eighths = eighths == 4 ? 5 : eighths;
         Marks.put(chunk, x, y + 1, z, c.mat != 0 ? half(c.mat) : Fill.state(Mat.of(own.is(Blocks.GRAY_CONCRETE_POWDER) ? Mat.CINDER_LAYERS : Mat.ASH_LAYERS, eighths)));
      }
   }

   /** True where something stands on the column already: a trunk, a boulder. Loose ash and dry bushes do not count. */
   private static boolean taken(ChunkAccess chunk, int x, int ground, int z) {
      BlockState b = chunk.getBlockState(new BlockPos(x, ground + 1, z));
      return !b.canBeReplaced() && !(b.getBlock() instanceof SnowLayerBlock) && !b.is(Blocks.DEAD_BUSH);
   }

   // ---- side trails and the stubs of older roads ----

   /** A line across the ash. `old`: the stones of an older road, wearing out along it; otherwise a trodden trail. */
   private record Line(double[][] p, double half, boolean old, double x0, double z0, double x1, double z1) {
   }

   /** Older roads that once met this one: route, blocks from the centre, side, length, how far they lean outward. */
   private static final int[][] STUBS = {{0, 2155, -1, 46, 14}, {0, 2478, 1, 34, -10}, {1, 2136, -1, 38, 12}, {1, 2590, 1, 52, 18},
         {2, 1949, 1, 36, -14}, {2, 2512, -1, 48, 10}, {3, 1861, -1, 30, -8}, {3, 2566, 1, 50, 16}};
   /** A side trail runs to every place this near a road. */
   private static final int TRAIL_REACH = 300;

   private static final class Lines {
      static final List<Line> ALL = new ArrayList<>();
      /** The small stones that mark the trails: x, z, a number. */
      static final List<int[]> MARKERS = new ArrayList<>();

      static {
         for (int[] s : STUBS) {
            int[] a = Waste.beside(s[0], s[1], 0), b = Waste.beside(s[0], s[1] + s[4], s[2] * s[3]);
            line(a[0], a[1], b[0], b[1], 5, 1.7, true);
         }
         for (Waste.Site s : Waste.SITES) {
            double best = TRAIL_REACH;
            int[] from = null;
            for (int k = 0; k < 4; k++) {
               for (int r = Region.RANGE_OUTER + 100; r < Region.FOG_WALL - 100; r += 2) {
                  int[] p = Waste.beside(k, r, 0);
                  double d = Math.hypot(p[0] - s.x(), p[1] - s.z());
                  if (d < best) {
                     best = d;
                     from = p;
                  }
               }
            }
            if (from == null || best < s.reach() + 4) {
               continue; // far out on the ash, or on the road itself
            }
            double t = (best - s.reach() + 2) / best;
            int x = (int) Math.round(from[0] + (s.x() - from[0]) * t), z = (int) Math.round(from[1] + (s.z() - from[1]) * t);
            double[][] p = line(from[0], from[1], x, z, Math.min(9, best / 16), 1.1, false);
            for (int i = 4, n = 0; i < p.length - 2; i += 7 + (n * 5 & 3), n++) {
               int mx = (int) Math.round(p[i][0] + (n % 2 == 0 ? 2 : -2)), mz = (int) Math.round(p[i][1] + (n % 2 == 0 ? -2 : 2));
               if (!Waste.near(mx, mz, 2) && column(mx, mz) == null && RingLine.way(mx, mz) > 6) {
                  MARKERS.add(new int[] {mx, mz, n});
               }
            }
         }
      }

      static {
         // from the Mourners' Ring to the edge of each new place
         for (WasteSite s : Places.ALL) {
            if (s.area != Places.Area.ASH) {
               continue;
            }
            double best = s.reach + 50;
            double[] from = null;
            for (int i = 0; i < RingLine.length(); i++) {
               double[] p = RingLine.point(i);
               double d = Math.hypot(p[0] - s.x, p[1] - s.z);
               if (d < best) {
                  best = d;
                  from = p;
               }
            }
            if (from != null && best > s.reach + 6) {
               double t = (best - s.reach + 2) / best;
               line((int) Math.round(from[0]), (int) Math.round(from[1]), (int) Math.round(from[0] + (s.x - from[0]) * t), (int) Math.round(from[1] + (s.z - from[1]) * t), 1.5, 1.6, false);
            }
         }
      }

      private static double[][] line(int ax, int az, int bx, int bz, double bow, double half, boolean old) {
         double len = Math.hypot(bx - ax, bz - az), ux = (bx - ax) / len, uz = (bz - az) / len;
         int n = Math.max(3, (int) (len / 3));
         double[][] p = new double[n + 1][];
         double x0 = 1e9, z0 = 1e9, x1 = -1e9, z1 = -1e9;
         for (int i = 0; i <= n; i++) {
            double f = i / (double) n, along = len * f, mid = Math.sin(Math.PI * f);
            double out = ((Terrain.hash(bx, bz, 1310) & 1) == 0 ? bow : -bow) * mid + 6 * mid * Terrain.noise(along / 24.0, (ax + bz) * 0.37, 1311);
            p[i] = new double[] {ax + ux * along - uz * out, az + uz * along + ux * out};
            x0 = Math.min(x0, p[i][0] - 3);
            z0 = Math.min(z0, p[i][1] - 3);
            x1 = Math.max(x1, p[i][0] + 3);
            z1 = Math.max(z1, p[i][1] + 3);
         }
         ALL.add(new Line(p, half, old, x0, z0, x1, z1));
         return p;
      }
   }

   static List<int[]> markers() {
      return Lines.MARKERS;
   }

   /** Blocks to the line, and how far along it that is, 0 to 1. */
   private static double[] on(Line line, int x, int z) {
      double best = 1e9, far = 0;
      for (int i = 0; i + 1 < line.p.length; i++) {
         double ax = line.p[i][0], az = line.p[i][1], bx = line.p[i + 1][0] - ax, bz = line.p[i + 1][1] - az;
         double f = Terrain.clamp(((x - ax) * bx + (z - az) * bz) / (bx * bx + bz * bz)), d = Math.hypot(x - ax - bx * f, z - az - bz * f);
         if (d < best) {
            best = d;
            far = (i + f) / (line.p.length - 1);
         }
      }
      return new double[] {best, far};
   }

   private static void trail(ChunkAccess chunk, Line line, int x, int z) {
      double[] on = on(line, x, z);
      if (on[0] > line.half + 0.5 * Terrain.noise(x / 7.0, z / 7.0, 1313) || RingLine.way(x, z) < 5 || Terrain.trail(x, z) < Land.roadHalf(x, z) + 1 || Waste.near(x, z, 0) || Camps.pad(x, z)
            || !Range.ash(x, z, Math.sqrt((double) x * x + (double) z * z))) {
         return;
      }
      int land = ground(x, z);
      if (taken(chunk, x, land, z)) {
         return;
      }
      double u = Land.unit(x, z, 1312);
      BlockState loose = chunk.getBlockState(new BlockPos(x, land + 1, z));
      int layers = loose.getBlock() instanceof SnowLayerBlock ? loose.getValue(SnowLayerBlock.LAYERS) : 0;
      if (!line.old) {
         // trodden dark into the ash, thinner where fewer feet have gone
         if (Terrain.noise(x / 5.0, z / 5.0, 1314) + 0.5 * (u - 0.5) < 0.42) {
            Marks.put(chunk, x, land, z, Fill.state(u < 0.55 ? Mat.GRAVEL : u < 0.8 ? Mat.COARSE : Mat.CINDER));
            Marks.put(chunk, x, land + 1, z, layers > 0 ? Fill.state(Mat.of(Mat.CINDER_LAYERS, layers)) : AIR);
         }
      } else if (Terrain.noise(x / 6.0, z / 6.0, 1315) + 0.5 * (u - 0.5) < 0.75 - 1.15 * on[1]) {
         int mat = u < 0.35 ? Mat.COBBLE : u < 0.6 ? Mat.TUFF : u < 0.85 ? Mat.CRACKED_BRICKS : Mat.COBBLED_DEEPSLATE;
         Marks.put(chunk, x, land, z, Fill.state(mat));
         Marks.put(chunk, x, land + 1, z, layers > 6 ? Fill.state(mat) : layers > 2 ? half(mat) : AIR);
      }
   }

   static void place(ChunkAccess chunk) {
      int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
      if (Terrain.trail(x0 + 8, z0 + 8) < 32) {
         for (int i = 0; i < 256; i++) {
            road(chunk, x0 + (i >> 4), z0 + (i & 15));
         }
      }
      MournersRing.place(chunk);
      for (Line line : Lines.ALL) {
         if (line.x1 >= x0 && line.x0 <= x0 + 15 && line.z1 >= z0 && line.z0 <= z0 + 15 && on(line, x0 + 8, z0 + 8)[0] < 16) {
            for (int i = 0; i < 256; i++) {
               trail(chunk, line, x0 + (i >> 4), z0 + (i & 15));
            }
         }
      }
      WasteRoadside.place(chunk);
   }
}
