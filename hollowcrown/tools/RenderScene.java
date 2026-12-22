import com.hollowcrown.Land;
import com.hollowcrown.Mat;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import javax.imageio.ImageIO;

/**
 * Draws a piece of the region exactly as the mod builds it (ground, plants, trees, rocks), from above and to the
 * side, without starting the game. Colours are rough; the game's own pictures are the final check.
 * After compiling the pure classes:
 *   java -cp <classes> hollowcrown/tools/RenderScene.java <out.png> <centre x> <centre z> [chunks across, default 10] [pixels per block, default 4]
 */
public class RenderScene {
   static final int[] GRASS = {0x8C8C8C, 0xC9A23A, 0xF1B52A, 0xF1B52A, 0xF1B52A, 0x80B497, 0x6B6456, 0x4FC238, 0xE2C45E};
   static final int[] LEAF = {0x808080, 0xFFC81F, 0xFFD21F, 0xFF8A1A, 0xF2401F, 0x60A17B, 0x5A5246, 0x2EBB0F, 0xFFD21F};

   static int S = 4;
   /** View from the other side: args[5] holds x and/or z. */
   static boolean FX, FZ;
   static HashMap<Long, Integer> vox = new HashMap<>();
   static int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;

   static long key(int x, int y, int z) {
      return ((long) (x + 8192) << 40) | ((long) (z + 8192) << 20) | (y + 1024);
   }

   public static void main(String[] args) throws Exception {
      int cx = Integer.parseInt(args[1]), cz = Integer.parseInt(args[2]);
      int chunks = args.length > 3 ? Integer.parseInt(args[3]) : 10;
      S = args.length > 4 ? Integer.parseInt(args[4]) : 4;
      FX = args.length > 5 && args[5].contains("x");
      FZ = args.length > 5 && args[5].contains("z");
      int x0 = (cx >> 4) - chunks / 2 << 4, z0 = (cz >> 4) - chunks / 2 << 4, size = chunks * 16;
      int[] tops = new int[size * size];
      long start = System.nanoTime();
      for (int i = 0; i < chunks; i++) {
         for (int j = 0; j < chunks; j++) {
            Land.build(x0 + i * 16, z0 + j * 16, new Land.Sink() {
               public void fill(int x, int z, int top, int interior) {
                  tops[(x - x0) * size + z - z0] = top;
                  for (int y = top - 50; y <= top; y++) {
                     vox.put(key(x, y, z), interior);
                  }
               }

               public void set(int x, int y, int z, int mat) {
                  vox.put(key(x, y, z), mat);
               }

               public void add(int x, int y, int z, int mat) {
                  Integer old = vox.get(key(x, y, z));
                  if (old == null || !Mat.soft(mat) && (Mat.soft(old) || Mat.kind(old) == Mat.LIQUID)) {
                     vox.put(key(x, y, z), mat);
                  }
               }
            });
         }
      }
      System.out.printf("%.1f ms a chunk%n", (System.nanoTime() - start) / 1e6 / (chunks * chunks));
      for (long k : vox.keySet()) {
         int y = (int) (k & 0xFFFFF) - 1024;
         maxY = Math.max(maxY, y);
      }
      for (int t : tops) {
         minY = Math.min(minY, t);
      }
      minY -= 2;
      int w = size * 2 * S + 40, h = size * S + (maxY - minY) * S + 40;
      BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
      Graphics2D g = image.createGraphics();
      g.setColor(new Color(0xBFD0E0));
      g.fillRect(0, 0, w, h);
      int ox = size * S + 20, oy = (maxY - minY) * S + 20;
      // back to front
      for (int sum = 0; sum <= 2 * (size - 1); sum++) {
         for (int ix = Math.max(0, sum - size + 1); ix <= Math.min(sum, size - 1); ix++) {
            int iz = sum - ix, x = FX ? x0 + size - 1 - ix : x0 + ix, z = FZ ? z0 + size - 1 - iz : z0 + iz;
            int biome = Land.biome(x, z);
            for (int y = minY; y <= maxY; y++) {
               Integer mat = vox.get(key(x, y, z));
               if (mat == null) {
                  continue;
               }
               boolean up = !solid(x, y + 1, z), left = iz == size - 1 || !solid(x, y, z + (FZ ? -1 : 1)), right = ix == size - 1 || !solid(x + (FX ? -1 : 1), y, z);
               int kind = Mat.kind(mat), id = Mat.id(mat);
               boolean thin = Mat.soft(mat) && kind != Mat.LEAVES;
               if (!thin && !up && !left && !right) {
                  continue;
               }
               int rgb = Mat.RGB[id];
               if (Mat.TINT[id] == Mat.GRASS_TINT) {
                  rgb = mul(rgb, GRASS[biome]);
               } else if (Mat.TINT[id] == Mat.LEAF_TINT) {
                  rgb = mul(rgb, LEAF[biome]);
               }
               double jitter = ((x * 31 + y * 17 + z * 57 & 7) - 3) * (kind == Mat.LEAVES ? 0.035 : 0.012);
               double px = ox + (ix - iz) * S, py = oy + (ix + iz) * S / 2.0 - (y - minY) * S;
               double tall = kind == Mat.SNOW_LAYER ? Mat.variant(mat) / 8.0 : kind == Mat.CARPET ? 0.12 : thin ? 0.7 : 1;
               double wide = thin && kind != Mat.SNOW_LAYER && kind != Mat.CARPET ? 0.4 : 1;
               cube(g, px, py, rgb, wide, tall, jitter, up || thin, left || thin, right || thin);
            }
         }
      }
      ImageIO.write(image, "png", new File(args[0]));
   }

   static boolean solid(int x, int y, int z) {
      Integer m = vox.get(key(x, y, z));
      return m != null && !(Mat.soft(m) && Mat.kind(m) != Mat.LEAVES);
   }

   static int mul(int a, int b) {
      return ((a >> 16 & 255) * (b >> 16 & 255) / 255) << 16 | ((a >> 8 & 255) * (b >> 8 & 255) / 255) << 8 | (a & 255) * (b & 255) / 255;
   }

   static Color shade(int rgb, double f) {
      return new Color(clamp((rgb >> 16 & 255) * f), clamp((rgb >> 8 & 255) * f), clamp((rgb & 255) * f));
   }

   static int clamp(double v) {
      return (int) Math.max(0, Math.min(255, v));
   }

   static void cube(Graphics2D g, double px, double py, int rgb, double size, double tall, double jitter, boolean up, boolean left, boolean right) {
      double w = S * size, hh = S * tall;
      int x0 = (int) Math.round(px - w), x1 = (int) Math.round(px), x2 = (int) Math.round(px + w);
      int yt = (int) Math.round(py - hh - w / 2), ym = (int) Math.round(py - hh), yc = (int) Math.round(py - hh + w / 2);
      int yb = (int) Math.round(py + w / 2), ys = (int) Math.round(py);
      if (up) {
         g.setColor(shade(rgb, 1.08 + jitter));
         g.fillPolygon(new int[] {x1, x2, x1, x0}, new int[] {yt, ym, yc, ym}, 4);
      }
      if (left) {
         g.setColor(shade(rgb, 0.82 + jitter));
         g.fillPolygon(new int[] {x0, x1, x1, x0}, new int[] {ym, yc, yb, ys}, 4);
      }
      if (right) {
         g.setColor(shade(rgb, 0.64 + jitter));
         g.fillPolygon(new int[] {x2, x1, x1, x2}, new int[] {ym, yc, yb, ys}, 4);
      }
   }
}
