package com.sololeveling;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Where feet can go, over the real collision shapes in quarters of a block: stairs and slabs are climbed, a full block is
 * not unless jumping is allowed. Drops of up to three blocks are taken. Water is walked through, not swum.
 */
public final class Walk {
   private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
   private final StageLevel level;
   private final Map<BlockState, double[][]> shapes = new IdentityHashMap<>();
   private final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
   private final LongOpenHashSet seen = new LongOpenHashSet();
   private final LongOpenHashSet columns = new LongOpenHashSet();
   private final double wide, high, up;
   private final int half;
   public int size;

   /** A hunter: {@code up} is 0.6 on foot, 1.25 with jumps. */
   public Walk(StageLevel level, double up) {
      this(level, 0.6, 1.8, up);
   }

   public Walk(StageLevel level, double wide, double high, double up) {
      this.level = level;
      this.wide = wide;
      this.high = high;
      this.up = up;
      // quarters on each side of the middle one that its body reaches over
      this.half = wide <= 1.0 ? 0 : (int)Math.floor(wide + 1.0E-6);
   }

   private double[] solid(int qx, int y, int qz) {
      this.at.set(Math.floorDiv(qx, 2), y, Math.floorDiv(qz, 2));
      BlockState state = this.level.getBlockState(this.at);
      if (state.isAir()) {
         return NONE;
      }
      double[][] shape = this.shapes.computeIfAbsent(state, Walk::quarters);
      return shape[Math.floorMod(qx, 2) * 2 + Math.floorMod(qz, 2)];
   }

   private static final double[] NONE = {};

   private static double[][] quarters(BlockState state) {
      double[][] all = new double[4][];
      var boxes = state.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs();
      for (int i = 0; i < 4; i++) {
         double x = 0.25 + 0.5 * (i / 2), z = 0.25 + 0.5 * (i % 2);
         all[i] = boxes.stream().filter(b -> b.minX <= x && b.maxX >= x && b.minZ <= z && b.maxZ >= z).flatMapToDouble((AABB b) -> java.util.stream.DoubleStream.of(b.minY, b.maxY)).toArray();
      }
      return all;
   }

   private boolean free(int qx, int qz, double from, double to) {
      for (int y = (int)Math.floor(from) - 1; y <= Math.floor(to); y++) {
         double[] s = this.solid(qx, y, qz);
         for (int i = 0; i < s.length; i += 2) {
            if (y + s[i] < to - 0.01 && y + s[i + 1] > from + 0.01) {
               return false;
            }
         }
      }
      return true;
   }

   private double top(int qx, int qz, double most, double least) {
      double best = Double.NaN;
      for (int y = (int)Math.floor(most) + 1; y >= Math.floor(least) - 1; y--) {
         double[] s = this.solid(qx, y, qz);
         for (int i = 0; i < s.length; i += 2) {
            double top = y + s[i + 1];
            if (top <= most + 0.01 && top >= least - 0.01 && !(top <= best)) {
               best = top;
            }
         }
         if (!Double.isNaN(best) && y < best - 1) {
            break;
         }
      }
      return best;
   }

   private boolean bodyFree(int qx, int qz, double from, double to) {
      if (this.half == 0) {
         double low = Math.min(to, from + 0.65);
         return this.free(qx, qz, from, to) && (this.free(qx - 1, qz, low, to) || this.free(qx + 1, qz, low, to)) && (this.free(qx, qz - 1, low, to) || this.free(qx, qz + 1, low, to));
      }
      for (int x = -this.half; x <= this.half; x++) {
         for (int z = -this.half; z <= this.half; z++) {
            // the ground may rise a little under a wide body
            if (!this.free(qx + x, qz + z, from + 0.6, to)) {
               return false;
            }
         }
      }
      return true;
   }

   /** The floor there for one who comes from this height, or NaN. */
   private double floor(int qx, int qz, double from) {
      double most = from + this.up;
      while (true) {
         double top = this.top(qx, qz, most, from - 3.0);
         if (Double.isNaN(top)) {
            return top;
         }
         if (this.bodyFree(qx, qz, top, Math.max(top, from) + this.high)) {
            return top;
         }
         most = top - 0.05;
      }
   }

   private static long key(int qx, int qz, double y) {
      return (qx + 4096L) << 40 | (qz + 4096L) << 20 | (long)Math.round((y + 128) * 16);
   }

   /** Goes everywhere it can from here. False if it cannot even stand there. */
   public boolean from(double x, double y, double z) {
      int step = 1;
      int sx = (int)Math.floor(x * 2), sz = (int)Math.floor(z * 2);
      double start = this.floor(sx, sz, y);
      for (int r = 1; Double.isNaN(start) && r <= 4; r++) {
         for (int i = 0; i < 4 && Double.isNaN(start); i++) {
            start = this.floor(sx + SIDES[i][0] * r, sz + SIDES[i][1] * r, y);
            if (!Double.isNaN(start)) {
               sx += SIDES[i][0] * r;
               sz += SIDES[i][1] * r;
            }
         }
      }
      if (Double.isNaN(start)) {
         return false;
      }
      ArrayDeque<double[]> next = new ArrayDeque<>();
      next.add(new double[] {sx, sz, start});
      this.note(sx, sz, start);
      while (!next.isEmpty()) {
         double[] a = next.poll();
         for (int[] side : SIDES) {
            int qx = (int)a[0] + side[0] * step, qz = (int)a[1] + side[1] * step;
            double to = this.floor(qx, qz, a[2]);
            if (Double.isNaN(to) || to > a[2] + 0.01 && !this.free((int)a[0], (int)a[1], a[2], to + this.high)) {
               continue;
            }
            if (this.note(qx, qz, to)) {
               next.add(new double[] {qx, qz, to});
            }
         }
      }
      return true;
   }

   private boolean note(int qx, int qz, double y) {
      if (!this.seen.add(key(qx, qz, y))) {
         return false;
      }
      if (this.columns.add(BlockPos.asLong(Math.floorDiv(qx, 2), (int)Math.floor(y + 0.01), Math.floorDiv(qz, 2)))) {
         this.size++;
      }
      return true;
   }

   /** The place it reached that is nearest to this one: where its way ends. */
   public String closest(BlockPos to) {
      BlockPos best = null;
      for (long one : this.columns) {
         BlockPos pos = BlockPos.of(one);
         if (best == null || pos.distSqr(to) < best.distSqr(to)) {
            best = pos;
         }
      }
      return best == null ? "nowhere" : "(" + best.toShortString() + ")";
   }

   /** Somewhere this near was reached (height within three). */
   public boolean reached(double x, double y, double z, int near) {
      int bx = (int)Math.floor(x), by = (int)Math.floor(y), bz = (int)Math.floor(z);
      for (BlockPos pos : BlockPos.betweenClosed(bx - near, by - 3, bz - near, bx + near, by + 3, bz + near)) {
         if (this.columns.contains(pos.asLong())) {
            return true;
         }
      }
      return false;
   }
}
