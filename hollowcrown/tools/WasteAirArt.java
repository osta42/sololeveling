import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Draws the Greywaste's ash: four flakes, the storm's streak and its soft swathes. java hollowcrown/tools/WasteAirArt.java */
public class WasteAirArt {
   static final String OUT = "hollowcrown/src/main/resources/assets/hollow_crown/textures/";

   public static void main(String[] a) throws Exception {
      new File(OUT + "particle").mkdirs();
      new File(OUT + "environment").mkdirs();
      // flakes: small torn flecks, lit from above
      String[][] flakes = {{"........", "...##...", "..#+##..", ".##++#..", "..#++##.", "...+#...", "....-...", "........"}, {"........", "........", "..##....", ".#++#...", "..-++#..", "....-...", "........", "........"},
            {"........", "....#...", "...##...", "..#+#...", ".#++-...", ".-+-....", "..-.....", "........"}, {"........", "........", "...#....", "..#+#...", "...+-...", "........", "........", "........"}};
      for (int i = 0; i < 4; i++) {
         BufferedImage image = new BufferedImage(8, 8, BufferedImage.TYPE_INT_ARGB);
         for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 8; x++) {
               char c = flakes[i][y].charAt(x);
               if (c != '.') {
                  int v = c == '#' ? 255 : c == '+' ? 226 : 182, alpha = c == '-' ? 170 : 255;
                  image.setRGB(x, y, alpha << 24 | v << 16 | v << 8 | v);
               }
            }
         }
         ImageIO.write(image, "png", new File(OUT + "particle/ash_flake_" + i + ".png"));
      }
      // the streak: a bright head to the right, a tail that wears away
      BufferedImage streak = new BufferedImage(16, 4, BufferedImage.TYPE_INT_ARGB);
      for (int x = 0; x < 16; x++) {
         double t = (x + 0.5) / 16, along = Math.pow(t, 1.3) * Math.min(1, (1 - t) * 6);
         for (int y = 0; y < 4; y++) {
            streak.setRGB(x, y, (int) (255 * along * (y == 1 || y == 2 ? 1 : 0.45)) << 24 | 0xFFFFFF);
         }
      }
      ImageIO.write(streak, "png", new File(OUT + "particle/ash_streak.png"));
      // the swathes: four on one sheet, each torn cloud that is empty at its rim
      int n = 256, half = n / 2;
      BufferedImage veil = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
      for (int part = 0; part < 4; part++) {
         for (int y = 0; y < half; y++) {
            for (int x = 0; x < half; x++) {
               double u = (x + 0.5) / half * 2 - 1, v = (y + 0.5) / half * 2 - 1;
               double bend = 0.35 * (noise(u * 2, v * 2, 90 + part) - 0.5), d = Math.sqrt(u * u + Math.pow(v + bend * (1 - v * v), 2) * 1.25);
               double cloud = 0, amp = 0.5, f = 2.2;
               for (int o = 0; o < 5; o++, amp *= 0.55, f *= 2) {
                  cloud += amp * noise(u * f * 0.55 + v * 0.4 * f, v * f * 1.35, part * 10 + o); // drawn out along the wind
               }
               double body = smooth(1.0, 0.12, d), alpha = body * smooth(0.28, 0.78, cloud + 0.22 * body) * smooth(1, 0.86, Math.max(Math.abs(u), Math.abs(v)));
               int shade = (int) (214 + 41 * smooth(0.3, 0.8, cloud));
               veil.setRGB(x + (part & 1) * half, y + (part >> 1) * half, (int) (255 * alpha) << 24 | shade << 16 | shade << 8 | shade);
            }
         }
      }
      ImageIO.write(veil, "png", new File(OUT + "environment/ash_veil.png"));
   }

   static double smooth(double from, double to, double v) {
      double t = Math.max(0, Math.min(1, (v - from) / (to - from)));
      return t * t * (3 - 2 * t);
   }

   static double noise(double x, double y, int salt) {
      int i = (int) Math.floor(x), j = (int) Math.floor(y);
      double s = x - i, t = y - j;
      s = s * s * (3 - 2 * s);
      t = t * t * (3 - 2 * t);
      double a = hash(i, j, salt), b = hash(i + 1, j, salt), c = hash(i, j + 1, salt), d = hash(i + 1, j + 1, salt);
      return a + (b - a) * s + (c - a + (a - b - c + d) * s) * t;
   }

   static double hash(int x, int y, int salt) {
      int h = x * 374761393 + y * 668265263 + salt * 1274126177;
      h = (h ^ h >>> 13) * 1274126177;
      return ((h ^ h >>> 16) & 0xFFFF) / 65535.0;
   }
}
