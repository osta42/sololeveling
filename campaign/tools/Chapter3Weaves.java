import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Paints Madder's cloths and dyes in greys (see Chapter3.sh); their colour is put on while drawing. All but the spill repeat without a seam. */
public final class Chapter3Weaves {
   static final int N = 64;

   public static void main(String[] a) throws Exception {
      for (String name : new String[] {"cloth_plain", "cloth_bands", "cloth_rings", "cloth_print", "bolt_stripes", "bolt_rings", "bolt_waves", "dye", "spill"}) {
         BufferedImage img = new BufferedImage(N, N, BufferedImage.TYPE_INT_ARGB);
         for (int y = 0; y < N; y++) {
            for (int x = 0; x < N; x++) {
               img.setRGB(x, y, name.equals("spill") ? spill(x, y) : grey(name.equals("dye") ? dye(x, y) : weave(x, y) * pattern(name, x, y)));
            }
         }
         ImageIO.write(img, "png", new File(a[0], name + ".png"));
      }
   }

   static int grey(double v) {
      int g = (int)Math.max(0, Math.min(255, v * 255));
      return 0xFF000000 | g << 16 | g << 8 | g;
   }

   static double chance(int x, int y) {
      long h = Math.floorMod(x, N) * 73428767L ^ Math.floorMod(y, N) * 912931L;
      h = (h ^ h >>> 15) * 0x2545F4914F6CDD1DL;
      return ((h ^ h >>> 29) >>> 12 & 0xFFFF) / 65536.0;
   }

   /** Soft patches that meet at the edges; size divides 64. */
   static double soft(double x, double y, int size, int salt) {
      double a = x / size, b = y / size;
      int i = (int)Math.floor(a), j = (int)Math.floor(b), n = N / size;
      double u = a - i, v = b - j;
      u = u * u * (3 - 2 * u);
      v = v * v * (3 - 2 * v);
      return lerp(lerp(at(i, j, n, salt), at(i + 1, j, n, salt), u), lerp(at(i, j + 1, n, salt), at(i + 1, j + 1, n, salt), u), v);
   }

   static double at(int i, int j, int n, int salt) {
      return chance(Math.floorMod(i, n) * 5 + salt, Math.floorMod(j, n) * 3 + salt * 7);
   }

   static double lerp(double a, double b, double t) {
      return a + (b - a) * t;
   }

   static double weave(int x, int y) {
      boolean over = (x / 2 + y / 2) % 2 == 0;
      return (over ? 0.97 : 0.93) + 0.05 * (chance(x / 2 * 3, y * 5) - 0.5) + 0.08 * (soft(x, y, 16, 3) - 0.5) + (y % 2 == 0 ? 0.01 : -0.01);
   }

   static double pattern(String name, int x, int y) {
      switch (name) {
         case "cloth_bands" -> {
            int b = y % 32;
            return b >= 20 && b < 24 ? 0.74 : b == 26 || b == 18 ? 0.84 : b >= 2 && b < 4 ? 1.06 : 1.0;
         }
         case "cloth_rings" -> {
            // tied with thread before it went in
            double best = 9;
            int[][] knots = {{14, 16}, {46, 14}, {30, 44}, {62, 48}};
            for (int[] k : knots) {
               double dx = Math.abs(x - k[0]), dy = Math.abs(y - k[1]);
               dx = Math.min(dx, N - dx);
               dy = Math.min(dy, N - dy);
               best = Math.min(best, Math.hypot(dx, dy) * (1 + 0.16 * (soft(x, y, 4, 9) - 0.5)));
            }
            return best < 1.8 ? 0.8 : best < 4.2 ? 1.1 : best < 5.6 ? 0.82 : best < 7.4 ? 1.07 : 1.0;
         }
         case "cloth_print" -> {
            int a = Math.floorMod(x + (y / 16 % 2) * 8, 16) - 8, b = y % 16 - 8;
            int d = Math.abs(a) + Math.abs(b);
            return d == 5 ? 0.78 : d < 2 ? 0.76 : a == 0 && d < 5 || b == 0 && d < 5 ? 1.07 : 1.0;
         }
         // the three of the third loft: dark on pale, to be read from a distance and known again on a wing
         case "bolt_stripes" -> {
            return x % 32 < 11 ? 0.34 : x % 32 == 14 || x % 32 == 28 ? 0.6 : 1.0;
         }
         case "bolt_rings" -> {
            double best = 99;
            for (int[] k : new int[][] {{16, 16}, {48, 48}}) {
               double dx = Math.abs(x - k[0]), dy = Math.abs(y - k[1]);
               best = Math.min(best, Math.hypot(Math.min(dx, N - dx), Math.min(dy, N - dy)));
            }
            return best < 3.5 ? 0.34 : best > 9 && best < 14.5 ? 0.34 : 1.0;
         }
         case "bolt_waves" -> {
            double v = Math.floorMod((int)Math.round(y + 5 * Math.sin(x * Math.PI / 16)), 16);
            return v < 6 ? 0.34 : 1.0;
         }
         default -> {
            return 1.0;
         }
      }
   }

   static double dye(int x, int y) {
      double wx = x + 10 * (soft(x, y, 32, 5) - 0.5), wy = y + 10 * (soft(x, y, 32, 8) - 0.5);
      double n = 0.6 * soft(wx, wy, 16, 2) + 0.4 * soft(wx, wy, 8, 4), line = 1 - Math.min(1, Math.abs(n - 0.5) * 16);
      return 0.72 + 0.26 * n + 0.28 * line * line + (chance(x, y) > 0.985 ? 0.15 : 0);
   }

   static int spill(int x, int y) {
      double dx = (x - 31.5) / 32, dy = (y - 31.5) / 32, a = Math.atan2(dy, dx), r = Math.hypot(dx, dy);
      double edge = 0.66 + 0.1 * Math.sin(a * 3 + 1) + 0.07 * Math.sin(a * 5 + 2.4) + 0.05 * Math.sin(a * 8), in = edge - r;
      // a few drops beside it
      for (double[] d : new double[][] {{0.78, 0.5, 0.1}, {-0.82, 0.38, 0.08}, {-0.3, -0.88, 0.07}, {0.55, -0.74, 0.09}}) {
         in = Math.max(in, d[2] - Math.hypot(dx - d[0], dy - d[1]));
      }
      if (in <= 0) {
         return 0;
      }
      double shine = Math.hypot(dx + 0.2, dy + 0.24) < 0.13 || Math.hypot(dx - 0.05, dy + 0.34) < 0.05 ? 1.0 : in < 0.06 ? 0.68 : 0.82 + 0.08 * soft(x, y, 16, 6);
      int g = (int)(shine * 255);
      return (in < 0.03 ? 150 : 225) << 24 | g << 16 | g << 8 | g;
   }
}
