import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Draws the storm glass of gate d4 (docs/gates/d4-glass-dunes.md): java tools/GateD4Pictures.java. Three plates of one kind: green, clear, a seam round each, light caught inside. */
public final class GateD4Pictures {
   private static final int N = 64;

   private static double hash(int x, int y, int s) {
      long h = x * 374761393L + y * 668265263L + s * 1274126177L;
      h = (h ^ h >>> 13) * 1103515245L;
      return ((h ^ h >>> 16) & 0xFFFFFF) / (double)0xFFFFFF;
   }

   /** Soft noise that meets itself at the edges. */
   private static double soft(double x, double y, int cells, int s) {
      double u = x / N * cells, v = y / N * cells;
      int a = (int)Math.floor(u), b = (int)Math.floor(v);
      double f = u - a, g = v - b;
      f = f * f * (3 - 2 * f);
      g = g * g * (3 - 2 * g);
      int a0 = Math.floorMod(a, cells), a1 = Math.floorMod(a + 1, cells), b0 = Math.floorMod(b, cells), b1 = Math.floorMod(b + 1, cells);
      return (hash(a0, b0, s) * (1 - f) + hash(a1, b0, s) * f) * (1 - g) + (hash(a0, b1, s) * (1 - f) + hash(a1, b1, s) * f) * g;
   }

   public static void main(String[] args) throws Exception {
      for (int k = 0; k < 3; k++) {
         BufferedImage to = new BufferedImage(N, N, BufferedImage.TYPE_INT_ARGB);
         for (int y = 0; y < N; y++) {
            for (int x = 0; x < N; x++) {
               double edge = Math.min(Math.min(x, N - 1 - x), Math.min(y, N - 1 - y));
               double in = Math.min(1, edge / 12.0), n = soft(x, y, 4, 7) * 0.6 + soft(x, y, 8, 8) * 0.4;
               // flow lines: where it ran before it set; they die away towards the seam, so that any plate fits any other
               double run = Math.abs(soft(x + 9 * Math.sin(y * 0.11 + k * 2), y, 4, 20 + k) - 0.5), line = Math.max(0, 1 - run * 22) * in;
               // a slanting light in some of them
               double slant = (x + y * 0.55 + k * 23) % 97, light = k == 2 ? 0 : slant > 38 && slant < 46 || slant > 50 && slant < 52.5 ? in : 0;
               double r = 74 + 34 * n, g = 178 + 34 * n, b = 138 + 30 * n, a = 104 + 26 * n;
               double w = Math.min(1, line * 0.45 + light * 0.4);
               r += (214 - r) * w;
               g += (250 - g) * w;
               b += (228 - b) * w;
               a += 90 * w;
               for (int i = 0; i < 4; i++) {
                  // bubbles
                  double bx = 14 + 36 * hash(i, k, 31), by = 14 + 36 * hash(i, k, 32), br = 0.8 + 1.1 * hash(i, k, 33), d = Math.hypot(x - bx, y - by);
                  if (d < br && d > br - 1.0) {
                     r = 190;
                     g = 240;
                     b = 214;
                     a = 165;
                  }
               }
               if (edge < 1) {
                  r = 176;
                  g = 236;
                  b = 208;
                  a = 150;
               } else if (edge < 3) {
                  r *= 0.72;
                  g *= 0.8;
                  b *= 0.78;
                  a += 24;
               }
               to.setRGB(x, y, (int)Math.min(255, a) << 24 | (int)Math.min(255, r) << 16 | (int)Math.min(255, g) << 8 | (int)Math.min(255, b));
            }
         }
         ImageIO.write(to, "png", new File("src/main/resources/assets/solo_leveling/textures/block/gd4_glass" + k + ".png"));
      }
   }
}
