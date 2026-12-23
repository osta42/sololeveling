import com.hollowcrown.Land;

/**
 * Milliseconds per chunk the land code takes, on one thread and without the game, for whole areas of 14 by 14 chunks.
 * Run it with the old and the new classes, alternating, and compare.   java -cp <classes> LandSpeed.java
 */
public class LandSpeed {
   static long sum;

   public static void main(String[] a) {
      int[][] at = {{-480, 0}, {480, 60}, {0, 600}, {-250, -500}, {0, 270}, {780, 0}, {1200, 0}};
      for (int round = 0; round < 4; round++) {
         StringBuilder line = new StringBuilder();
         for (int[] p : at) {
            // each round takes its own quarter, so nothing remembered from the round before helps
            int ox = (p[0] >> 4) + (round & 1) * 14 - 14, oz = (p[1] >> 4) + (round >> 1) * 14 - 14;
            long t = System.nanoTime();
            for (int i = 0; i < 196; i++) {
               int x0 = (ox + i % 14) * 16, z0 = (oz + i / 14) * 16;
               Land.build(x0, z0, new Land.Sink() {
                  public void fill(int x, int z, int top, int interior) { sum += top; }
                  public void set(int x, int y, int z, int mat) { sum += mat; }
                  public void add(int x, int y, int z, int mat) { sum += mat; }
               });
               for (int b = 0; b < 16; b++) {
                  sum += Land.biome(x0 + (b & 3) * 4, z0 + (b >> 2) * 4);
               }
            }
            line.append(String.format(" %5.2f", (System.nanoTime() - t) / 1e6 / 196));
         }
         System.out.println((round == 0 ? "warm-up" : "ms     ") + line);
      }
   }
}
