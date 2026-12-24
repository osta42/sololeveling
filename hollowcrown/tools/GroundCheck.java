import com.hollowcrown.*;
import java.util.*;

/**
 * The Greywaste's ground in numbers, without the game: milliseconds a chunk, what each land is made of, how much of it
 * lies in patches of fewer than four blocks (speckle), and the longest dead straight edge of loose ash on it.
 *   java -cp <classes> GroundCheck.java
 */
public class GroundCheck {
   static final String[] LAND = {"dunes", "ridges", "channels", "craters", "flats", "buried"};
   static final int[][] AT = {{-2350, -520}, {-2380, 900}, {-520, -2250}, {900, 2350}, {1180, -1700}, {1800, 780}};
   static final int N = 160;

   public static void main(String[] a) {
      var clock = java.lang.management.ManagementFactory.getThreadMXBean();
      double[] best = {99, 99, 99, 99, 99, 99};
      for (int round = 0; round < 9; round++) {
         for (int k = 0; k < 6; k++) {
            int[][] top = new int[N][N], mat = new int[N][N], loose = new int[N][N];
            // a new stretch each round, so nothing remembered from the last one helps
            int x0 = AT[k][0] - N / 2 + (round % 4) * 48 >> 4 << 4, z0 = AT[k][1] - N / 2 >> 4 << 4;
            long t = clock.getCurrentThreadCpuTime();
            for (int cx = 0; cx < N; cx += 16) {
               for (int cz = 0; cz < N; cz += 16) {
                  Land.build(x0 + cx, z0 + cz, new Land.Sink() {
                     public void fill(int x, int z, int y, int m) { top[x - x0][z - z0] = y; }
                     public void set(int x, int y, int z, int m) { if (y == top[x - x0][z - z0]) mat[x - x0][z - z0] = Mat.id(m); }
                     public void add(int x, int y, int z, int m) { if (y == top[x - x0][z - z0] + 1 && Mat.kind(m) == Mat.SNOW_LAYER) loose[x - x0][z - z0] = Mat.variant(m); }
                  });
               }
            }
            best[k] = Math.min(best[k], (clock.getCurrentThreadCpuTime() - t) / 1e6 / (N * N / 256));
            if (round == 2) {
               report(LAND[k], top, mat, loose);
            }
         }
      }
      StringBuilder line = new StringBuilder("ms a chunk (this thread's own time, best of 9):");
      for (int k = 0; k < 6; k++) {
         line.append(String.format(" %s %.2f", LAND[k], best[k]));
      }
      System.out.println(line);
   }

   static void report(String land, int[][] top, int[][] mat, int[][] loose) {
      Map<Integer, Integer> much = new HashMap<>();
      boolean[][] seen = new boolean[N][N];
      int small = 0, run = 0, bare = 0;
      for (int i = 0; i < N; i++) {
         for (int j = 0; j < N; j++) {
            much.merge(mat[i][j], 1, Integer::sum);
            bare += loose[i][j] == 0 ? 1 : 0;
            if (!seen[i][j]) {
               int size = 0;
               ArrayDeque<int[]> q = new ArrayDeque<>(List.of(new int[] {i, j}));
               seen[i][j] = true;
               while (!q.isEmpty()) {
                  int[] p = q.poll();
                  size++;
                  for (int dx = -1; dx <= 1; dx++) {
                     for (int dz = -1; dz <= 1; dz++) {
                        int x = p[0] + dx, z = p[1] + dz;
                        if (x >= 0 && z >= 0 && x < N && z < N && !seen[x][z] && mat[x][z] == mat[i][j]) {
                           seen[x][z] = true;
                           q.add(new int[] {x, z});
                        }
                     }
                  }
               }
               small += size < 4 ? size : 0;
            }
         }
      }
      for (int turn = 0; turn < 2; turn++) {
         for (int i = 1; i + 2 < N; i++) {
            int now = 0;
            for (int j = 0; j < N; j++) {
               int[] y = new int[4];
               for (int k = 0; k < 4; k++) {
                  int u = turn == 0 ? i - 1 + k : j, v = turn == 0 ? j : i - 1 + k;
                  y[k] = 8 * top[u][v] + loose[u][v];
               }
               // a step with level ground on both sides of it
               now = y[0] == y[1] && y[1] != y[2] && y[2] == y[3] ? now + 1 : 0;
               run = Math.max(run, now);
            }
         }
      }
      StringBuilder s = new StringBuilder();
      much.entrySet().stream().sorted((p, q) -> q.getValue() - p.getValue()).limit(9).forEach(e -> s.append(' ').append(String.valueOf(Mat.BLOCK[e.getKey()]).replace("hollow_crown:", "")).append(' ').append(Math.round(100.0 * e.getValue() / N / N)).append('%'));
      System.out.printf("%-9s speckle %.1f%%, nothing loose %d%%, longest straight edge %d:%s%n", land, 100.0 * small / N / N, 100 * bare / N / N, run, s);
   }
}
