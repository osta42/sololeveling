import com.hollowcrown.Camps;
import com.hollowcrown.Land;
import com.hollowcrown.Mat;
import com.hollowcrown.Terrain;
import java.io.*;
import java.nio.*;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.util.stream.IntStream;

/**
 * Proof that a change to the valley leaves every locked column (950 or more from the centre, or on the mountains) as
 * it was, block for block, without starting the game. Hashes every block written to a column, in order, and its biome.
 *   java -cp <old classes> LockCheck.java save <file>       (the state to compare with)
 *   java -cp <new classes> LockCheck.java compare <file>    (also counts water on unlocked columns)
 */
public class LockCheck {
   static final int REACH = 188, N = REACH * 2 * 16; // chunks each way: to the fog wall
   static int near = REACH; // a third argument, chunks each way: a quick check of the middle only (80 holds the valley and the inner slopes)

   public static void main(String[] args) throws Exception {
      int[] hash = new int[N * N];
      if (args.length > 2) {
         near = Integer.parseInt(args[2]);
      }
      long t0 = System.nanoTime();
      java.util.concurrent.ConcurrentLinkedQueue<String> water = new java.util.concurrent.ConcurrentLinkedQueue<>();
      IntStream.range(REACH - near, REACH + near).parallel().forEach(i -> {
         for (int j = REACH - near; j < REACH + near; j++) {
            chunk((i - REACH) * 16, (j - REACH) * 16, hash, water);
         }
      });
      System.out.printf("%d chunks, %.0f s%n", near * near * 4, (System.nanoTime() - t0) / 1e9);
      StringBuilder camps = new StringBuilder();
      for (Camps.Camp c : Camps.ALL) {
         camps.append(c).append('\n');
      }
      Path file = Path.of(args[1]), list = Path.of(args[1] + ".camps");
      if (args[0].equals("save")) {
         try (FileChannel out = FileChannel.open(file, StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)) {
            ByteBuffer b = ByteBuffer.allocate(N * 4);
            for (int r = 0; r < N; r++) {
               b.clear();
               b.asIntBuffer().put(hash, r * N, N);
               b.limit(N * 4);
               out.write(b);
            }
         }
         Files.writeString(list, camps);
         return;
      }
      long locked = 0, same = 0, open = 0, changed = 0;
      int shown = 0;
      try (DataInputStream in = new DataInputStream(new BufferedInputStream(Files.newInputStream(file), 1 << 20))) {
         for (int k = 0; k < N * N; k++) {
            int old = in.readInt(), x = k / N - N / 2, z = k % N - N / 2;
            if (x < -near * 16 || x >= near * 16 || z < -near * 16 || z >= near * 16) {
               continue;
            }
            if ((long) x * x + (long) z * z >= 950L * 950 || Terrain.mountain(x, z) > 0) {
               locked++;
               if (old == hash[k]) {
                  same++;
               } else if (shown++ < 20) {
                  System.out.printf("  differs: %d %d (r %.0f, mountain %.2f)%n", x, z, Math.hypot(x, z), Terrain.mountain(x, z));
               }
            } else {
               open++;
               if (old != hash[k]) {
                  changed++;
               }
            }
         }
      }
      System.out.printf("locked columns %d, identical %d, different %d%n", locked, same, locked - same);
      System.out.printf("unlocked columns %d, changed %d%n", open, changed);
      System.out.printf("water on unlocked columns: %d %s%n", water.size(), water.stream().limit(10).toList());
      System.out.println("camps " + (Files.readString(list).equals(camps.toString()) ? "identical" : "CHANGED"));
      if (!Files.readString(list).equals(camps.toString())) {
         String[] a = Files.readString(list).split("\n"), b = camps.toString().split("\n");
         for (int i = 0; i < a.length; i++) {
            if (!a[i].equals(b[i])) {
               System.out.println("  " + a[i] + "\n   -> " + b[i]);
            }
         }
      }
   }

   static void chunk(int x0, int z0, int[] hash, java.util.Collection<String> water) {
      int[] h = new int[256];
      boolean[] w = new boolean[256];
      Land.build(x0, z0, new Land.Sink() {
         void mix(int x, int z, int a, int b, int c) {
            int i = (x & 15) << 4 | z & 15;
            if (x >> 4 != x0 >> 4 || z >> 4 != z0 >> 4) {
               throw new IllegalStateException("outside the chunk");
            }
            h[i] = (((h[i] * 31 + a) * 31 + b) * 0x01000193) + c;
         }

         public void fill(int x, int z, int top, int interior) {
            this.mix(x, z, 1, top, interior);
         }

         public void set(int x, int y, int z, int mat) {
            this.mix(x, z, 2, y, mat);
            if (Mat.id(mat) == Mat.WATER) {
               w[(x & 15) << 4 | z & 15] = true;
            }
         }

         public void add(int x, int y, int z, int mat) {
            this.mix(x, z, 3, y, mat);
         }
      });
      for (int i = 0; i < 256; i++) {
         int x = x0 + (i >> 4), z = z0 + (i & 15);
         h[i] = h[i] * 31 + Land.biome(x & ~3, z & ~3);
         hash[(x + N / 2) * N + z + N / 2] = h[i];
         if (w[i] && (long) x * x + (long) z * z < 950L * 950 && Terrain.mountain(x, z) <= 0) {
            water.add(x + "," + z);
         }
      }
   }
}
