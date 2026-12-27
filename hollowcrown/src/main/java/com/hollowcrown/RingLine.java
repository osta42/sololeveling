package com.hollowcrown;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The middle line of the Mourners' Ring ({@link RingPath}), a point for every block. Knows nothing of blocks or worlds, so anybody may ask how far the road is. */
final class RingLine {
   static final int N;
   static final double[] X, Z;
   /** Points of the line by the 16 by 16 square they lie in. */
   private static final Map<Long, int[]> NEAR = new HashMap<>();

   static {
      String[] w = RingPath.POINTS.trim().split("\\s+");
      int n = w.length / 2;
      double[][] p = new double[n][];
      for (int i = 0; i < n; i++) {
         p[i] = new double[] {Double.parseDouble(w[2 * i]), Double.parseDouble(w[2 * i + 1])};
      }
      List<double[]> line = new ArrayList<>();
      for (int i = 0; i < n; i++) {
         double[] a = p[(i + n - 1) % n], b = p[i], c = p[(i + 1) % n], d = p[(i + 2) % n];
         int steps = (int) Math.max(1, Math.round(Math.hypot(c[0] - b[0], c[1] - b[1])));
         for (int k = 0; k < steps; k++) {
            double t = k / (double) steps;
            line.add(new double[] {bend(a[0], b[0], c[0], d[0], t), bend(a[1], b[1], c[1], d[1], t)});
         }
      }
      N = line.size();
      X = new double[N];
      Z = new double[N];
      Map<Long, List<Integer>> near = new HashMap<>();
      for (int i = 0; i < N; i++) {
         X[i] = line.get(i)[0];
         Z[i] = line.get(i)[1];
         near.computeIfAbsent(key((int) Math.floor(X[i]) >> 4, (int) Math.floor(Z[i]) >> 4), k -> new ArrayList<>()).add(i);
      }
      near.forEach((k, v) -> NEAR.put(k, v.stream().mapToInt(Integer::intValue).toArray()));
   }

   private RingLine() {
   }

   private static double bend(double a, double b, double c, double d, double t) {
      return 0.5 * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t * t + (3 * b - a - 3 * c + d) * t * t * t);
   }

   private static long key(int cx, int cz) {
      return (long) cx << 32 | cz & 0xFFFFFFFFL;
   }

   // ---- the line ----

   static int length() {
      return N;
   }

   static double[] point(int i) {
      int k = Math.floorMod(i, N);
      return new double[] {X[k], Z[k]};
   }

   /** The index of the point nearest to a column, or -1 if the line is more than 32 blocks away. */
   static int nearest(double x, double z) {
      int cx = (int) Math.floor(x) >> 4, cz = (int) Math.floor(z) >> 4, best = -1;
      double least = 1024;
      for (int i = -2; i <= 2; i++) {
         for (int j = -2; j <= 2; j++) {
            int[] some = NEAR.get(key(cx + i, cz + j));
            if (some != null) {
               for (int k : some) {
                  double dx = X[k] - x, dz = Z[k] - z, d = dx * dx + dz * dz;
                  if (d < least) {
                     least = d;
                     best = k;
                  }
               }
            }
         }
      }
      return best;
   }

   /** Blocks to the middle of the road; 99 where it is far. */
   static double way(double x, double z) {
      int i = nearest(x, z);
      return i < 0 ? 99 : Math.hypot(X[i] - x, Z[i] - z);
   }
}
