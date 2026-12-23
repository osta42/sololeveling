import com.hollowcrown.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.stream.IntStream;
import javax.imageio.ImageIO;

/**
 * Draws the region from straight above as the mod builds it, trees and plants included, with light from the
 * north-west, one pixel to a block. Also counts woods and meadows, plant cover and bare steps in the valley.
 *   java -cp <classes> RenderTop.java <out.png> <centre x> <centre z> <half size in blocks> [scale down by] [bare: no trees]
 */
public class RenderTop {
   static final int[] GRASS = {0x8C8C8C, 0xC9A23A, 0x74B844, 0x64AC3C, 0x5CA64C, 0x80B497, 0x6B6456, 0x4FC238, 0x6CB63C};
   static final int[] LEAF = {0x808080, 0xFFC81F, 0x7CBB48, 0x4F9A34, 0x438C46, 0x60A17B, 0x5A5246, 0x2EBB0F, 0x5DAC3A};

   public static void main(String[] a) throws Exception {
      int cx = Integer.parseInt(a[1]) >> 4, cz = Integer.parseInt(a[2]) >> 4, half = Integer.parseInt(a[3]) >> 4, down = a.length > 4 ? Integer.parseInt(a[4]) : 1;
      boolean bare = a.length > 5;
      int n = half * 32;
      int[] y = new int[n * n], mat = new int[n * n], turf = new int[n * n], over = new int[n * n];
      long t0 = System.nanoTime();
      IntStream.range(0, half * 2).parallel().forEach(i -> {
         for (int j = 0; j < half * 2; j++) {
            int x0 = cx - half + i << 4, z0 = cz - half + j << 4, ox = i * 16 - x0, oz = j * 16 - z0;
            Land.build(x0, z0, new Land.Sink() {
               void put(int x, int yy, int z, int m) {
                  int k = (x + ox) * n + z + oz;
                  if (yy >= y[k] && !(Mat.kind(m) == Mat.PLANT && Mat.kind(mat[k]) == Mat.LEAVES)) {
                     y[k] = yy;
                     mat[k] = m;
                  }
               }

               public void fill(int x, int z, int top, int m) {
                  int k = (x + ox) * n + z + oz;
                  y[k] = top;
                  turf[k] = top;
                  mat[k] = m;
               }

               public void set(int x, int yy, int z, int m) {
                  int k = (x + ox) * n + z + oz;
                  if (yy == turf[k] + 1) {
                     over[k] = m;
                  }
                  this.put(x, yy, z, m);
               }

               public void add(int x, int yy, int z, int m) {
                  if (!bare) {
                     this.put(x, yy, z, m);
                  }
               }
            });
         }
      });
      double sec = (System.nanoTime() - t0) / 1e9;
      long wood = 0, open = 0, covered = 0, bareTop = 0, step = 0;
      BufferedImage im = new BufferedImage(n / down, n / down, BufferedImage.TYPE_INT_RGB);
      float[] sum = new float[n / down * (n / down) * 3];
      for (int i = 0; i < n; i++) {
         for (int j = 0; j < n; j++) {
            int k = i * n + j, x = (cx - half) * 16 + i, z = (cz - half) * 16 + j;
            int biome = Land.biome(x & ~3, z & ~3), m = mat[k], rgb = Mat.RGB[Mat.id(m)];
            rgb = Mat.TINT[Mat.id(m)] == Mat.GRASS_TINT ? mul(rgb, GRASS[biome]) : Mat.TINT[Mat.id(m)] == Mat.LEAF_TINT ? mul(rgb, LEAF[biome]) : rgb;
            int nw = i > 0 && j > 0 ? y[k - n - 1] : y[k], w2 = i > 2 && j > 2 ? turf[k - 3 * n - 3] : turf[k];
            double s = 1 + Math.max(-0.35, Math.min(0.3, (y[k] - nw) * 0.07)) + Math.max(-0.3, Math.min(0.3, (turf[k] - w2) * 0.07));
            int p = (i / down + j / down * (n / down)) * 3;
            if (i / down < n / down && j / down < n / down) {
               for (int c = 0; c < 3; c++) {
                  sum[p + c] += (float) Math.min(255, (rgb >> 16 - 8 * c & 255) * s);
               }
            }
            double r = Math.hypot(x, z);
            if (r > 150 && r < 940 && !Valley.locked(x, z)) {
               if (Valley.woods(x, z) > 0) {
                  wood++;
               } else {
                  open++;
                  if (over[k] != 0 || y[k] > turf[k]) {
                     covered++;
                  }
               }
            }
         }
      }
      for (int i = 0; i < n / down; i++) {
         for (int j = 0; j < n / down; j++) {
            int p = (i + j * (n / down)) * 3, d = down * down;
            im.setRGB(i, j, (int) (sum[p] / d) << 16 | (int) (sum[p + 1] / d) << 8 | (int) (sum[p + 2] / d));
         }
      }
      ImageIO.write(im, "png", new File(a[0]));
      System.out.printf("%d chunks in %.1f s; woods %.0f%%, open %.0f%%, cover on open ground %.1f%%%n", half * half * 4, sec, 100.0 * wood / (wood + open), 100.0 * open / (wood + open), 100.0 * covered / Math.max(1, open));
   }

   static int mul(int a, int b) {
      return ((a >> 16 & 255) * (b >> 16 & 255) / 255) << 16 | ((a >> 8 & 255) * (b >> 8 & 255) / 255) << 8 | (a & 255) * (b & 255) / 255;
   }
}
