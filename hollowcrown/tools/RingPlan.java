package com.hollowcrown;

import java.util.*;

/**
 * Finds the way of the Mourners' Ring over the finished land and writes it down as RingPath.java: past every planned place,
 * across the four roads, round camps, old places and what is planned later, along gentle ground. Run it only to lay the road
 * anew: java -cp <classes;blocks-cp> com.hollowcrown.RingPlan hollowcrown/src/main/java/com/hollowcrown/RingPath.java
 */
public final class RingPlan {
   static final int G = 8, HALF = 2960 / G, W = 2 * HALF + 1, GATE = 10;
   static float[] land = new float[W * W], cost = new float[W * W];

   record Disc(int x, int z, double r) {
   }

   static final List<Disc> KEEP = new ArrayList<>();

   static boolean shut(double x, double z, double more) {
      double r = Math.hypot(x, z);
      if (r < 1660 || r > 2880) {
         return true;
      }
      for (Disc d : KEEP) {
         if (Math.hypot(x - d.x, z - d.z) < d.r + more) {
            return true;
         }
      }
      return x > 440 && x < 650 && z > 1840 && z < 2660; // the Long Cut comes here
   }

   public static void main(String[] a) throws Exception {
      for (Waste.Site s : Waste.SITES) {
         if (Arrays.stream(Places.PLAN).noneMatch(p -> p.name().equals(s.name()))) {
            KEEP.add(new Disc(s.x(), s.z(), s.reach() + 10));
         }
      }
      List<Places.Row> stops = new ArrayList<>();
      for (Places.Row p : Places.PLAN) {
         if (p.area() == Places.Area.ASH) {
            stops.add(p);
            KEEP.add(new Disc(p.x(), p.z(), p.reach() + 7));
         }
      }
      for (Camps.Camp c : Camps.ALL) {
         KEEP.add(new Disc(c.x(), c.z(), c.size().reach * 1.3 + 12));
      }
      KEEP.add(new Disc(-2350, 1000, 150)); // the Black Table comes here
      for (int i = 0; i < W * W; i++) {
         int x = (i % W - HALF) * G, z = (i / W - HALF) * G;
         double r = Math.hypot(x, z);
         if (r < 1600 || r > 2920) {
            cost[i] = -1;
            continue;
         }
         land[i] = (float) Terrain.exact(x, z);
         double way = Terrain.trail(x, z);
         cost[i] = shut(x, z, 2) || !Range.ash(x, z, r) ? -1 : (float) (1 + 0.8 * (1 + Terrain.noise(x / 90.0, z / 90.0, 7701)) + (way < 26 ? 3 : 0));
      }
      stops.sort(Comparator.comparingDouble(p -> Math.atan2(p.z(), p.x())));
      int n = stops.size(), m = 24;
      double[][] gx = new double[n][m], gz = new double[n][m];
      for (int i = 0; i < n; i++) {
         for (int k = 0; k < m; k++) {
            double t = 2 * Math.PI * k / m;
            gx[i][k] = stops.get(i).x() + (stops.get(i).reach() + GATE) * Math.cos(t);
            gz[i][k] = stops.get(i).z() + (stops.get(i).reach() + GATE) * Math.sin(t);
         }
      }
      // which side of each place to pass: the shortest round of gates, for every start
      double best = 1e18;
      int[] pick = null;
      for (int s = 0; s < m; s++) {
         double[] d = new double[m];
         Arrays.fill(d, 1e15);
         d[s] = 0;
         int[][] from = new int[n + 1][m];
         for (int i = 1; i <= n; i++) {
            double[] e = new double[m];
            Arrays.fill(e, 1e15);
            for (int k = 0; k < m; k++) {
               if (cell(gx[i % n][k], gz[i % n][k]) < 0 || shut(gx[i % n][k], gz[i % n][k], 0)) {
                  continue;
               }
               for (int j = 0; j < m; j++) {
                  double c = d[j] + leg(gx[i - 1][j], gz[i - 1][j], gx[i % n][k], gz[i % n][k], stops.get(i - 1), stops.get(i % n));
                  if (c < e[k]) {
                     e[k] = c;
                     from[i][k] = j;
                  }
               }
            }
            d = e;
         }
         if (d[s] < best) {
            best = d[s];
            pick = new int[n];
            for (int i = n, k = s; i > 0; i--) {
               k = from[i][k];
               pick[i - 1] = k;
            }
         }
      }
      List<double[]> way = new ArrayList<>();
      StringBuilder gates = new StringBuilder();
      for (int i = 0; i < n; i++) {
         int j = (i + 1) % n;
         List<double[]> leg = find(gx[i][pick[i]], gz[i][pick[i]], gx[j][pick[j]], gz[j][pick[j]]);
         System.out.printf("%s -> %s: %d cells%n", stops.get(i).name(), stops.get(j).name(), leg.size());
         way.addAll(leg.subList(0, leg.size() - 1));
      }
      // one point a block, smoothed, pushed off what it must keep clear of
      List<double[]> p = fine(way);
      for (int pass = 0; pass < 5; pass++) {
         p = smooth(p, 9);
         for (double[] q : p) {
            for (Disc d : KEEP) {
               double far = Math.hypot(q[0] - d.x, q[1] - d.z);
               if (far < d.r + 1) {
                  q[0] = d.x + (q[0] - d.x) * (d.r + 1) / far;
                  q[1] = d.z + (q[1] - d.z) * (d.r + 1) / far;
               }
            }
         }
         p = fine(p);
      }
      p = fine(smooth(p, 5));
      int step = 12;
      StringBuilder out = new StringBuilder("package com.hollowcrown;\n\n/** The way of the Mourners' Ring, a point every twelve blocks: x z. Written by hollowcrown/tools/RingPlan.java, not by hand. */\nfinal class RingPath {\n   static final String POINTS = \"\"\"\n");
      int count = 0;
      for (int i = 0; i + step / 2 < p.size(); i += step) {
         out.append(count % 14 == 0 ? "         " : " ").append(Math.round(p.get(i)[0])).append(' ').append(Math.round(p.get(i)[1])).append(count % 14 == 13 ? "\n" : "");
         count++;
      }
      out.append(count % 14 == 0 ? "" : "\n").append("         \"\"\";\n\n   private RingPath() {\n   }\n}\n");
      java.nio.file.Files.writeString(java.nio.file.Path.of(a[0]), out);
      System.out.printf("%d blocks, %d points%n", p.size(), count);
   }

   static double leg(double ax, double az, double bx, double bz, Places.Row a, Places.Row b) {
      return Math.hypot(bx - ax, bz - az) + 3 * (inside(ax, az, bx, bz, a) + inside(ax, az, bx, bz, b));
   }

   /** Blocks of a straight line that lie in a place. */
   static double inside(double ax, double az, double bx, double bz, Places.Row p) {
      double len = Math.hypot(bx - ax, bz - az), n = 0;
      for (double d = 0; d < len; d += 6) {
         n += Math.hypot(ax + (bx - ax) * d / len - p.x(), az + (bz - az) * d / len - p.z()) < p.reach() + 6 ? 6 : 0;
      }
      return n;
   }

   static int cell(double x, double z) {
      int i = (int) Math.round(x / G) + HALF, j = (int) Math.round(z / G) + HALF;
      return i < 0 || j < 0 || i >= W || j >= W || cost[j * W + i] < 0 ? -1 : j * W + i;
   }

   static final int[][] TO = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}, {2, 1}, {2, -1}, {-2, 1}, {-2, -1}, {1, 2}, {1, -2}, {-1, 2}, {-1, -2}};

   static List<double[]> find(double ax, double az, double bx, double bz) {
      int s = cell(ax, az), t = cell(bx, bz);
      double[] g = new double[W * W];
      int[] from = new int[W * W];
      Arrays.fill(g, 1e18);
      PriorityQueue<double[]> q = new PriorityQueue<>(Comparator.comparingDouble(e -> e[0]));
      g[s] = 0;
      from[s] = -1;
      q.add(new double[] {0, s});
      while (!q.isEmpty()) {
         double[] e = q.poll();
         int c = (int) e[1];
         if (c == t) {
            break;
         }
         for (int[] d : TO) {
            int k = c + d[1] * W + d[0];
            if (k < 0 || k >= W * W || cost[k] < 0) {
               continue;
            }
            double len = Math.hypot(d[0], d[1]) * G, up = Math.abs(land[k] - land[c]) / len;
            double v = g[c] + len * (cost[k] + 45 * up * up + (up > 0.3 ? 5 * up : 0));
            if (v < g[k]) {
               g[k] = v;
               from[k] = c;
               q.add(new double[] {v + 1.0 * G * Math.hypot(k % W - t % W, k / W - t / W), k});
            }
         }
      }
      LinkedList<double[]> out = new LinkedList<>();
      for (int c = t; c != -1; c = from[c]) {
         out.addFirst(new double[] {(c % W - HALF) * G, (c / W - HALF) * G});
      }
      return out;
   }

   /** The closed line again with a point every block. */
   static List<double[]> fine(List<double[]> p) {
      List<double[]> out = new ArrayList<>();
      double left = 0;
      for (int i = 0; i < p.size(); i++) {
         double[] a = p.get(i), b = p.get((i + 1) % p.size());
         double len = Math.hypot(b[0] - a[0], b[1] - a[1]);
         for (; left < len; left++) {
            out.add(new double[] {a[0] + (b[0] - a[0]) * left / len, a[1] + (b[1] - a[1]) * left / len});
         }
         left -= len;
      }
      return out;
   }

   static List<double[]> smooth(List<double[]> p, int w) {
      List<double[]> out = new ArrayList<>();
      int n = p.size();
      for (int i = 0; i < n; i++) {
         double x = 0, z = 0, sum = 0;
         for (int k = -2 * w; k <= 2 * w; k++) {
            double g = Math.exp(-k * k / (2.0 * w * w));
            x += g * p.get(Math.floorMod(i + k, n))[0];
            z += g * p.get(Math.floorMod(i + k, n))[1];
            sum += g;
         }
         out.add(new double[] {x / sum, z / sum});
      }
      return out;
   }
}
