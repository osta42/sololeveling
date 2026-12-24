import com.hollowcrown.Terrain;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Draws the mod's real terrain function as seen from a point on the ground, without starting the game: the way to
 * judge the mountains' outlines from far off (the game's own view stops at 512 blocks). Colours are rough.
 * After `gradle :hollowcrown:compileJava`:
 *   java -cp hollowcrown/build/classes/java/main hollowcrown/tools/RenderView.java <out.png> <x> <z> <up> <lookAtX> <lookAtZ> [tilt]
 * `up` is blocks above the ground at x, z; `tilt` moves the horizon (pixels, + looks down).
 */
public class RenderView {
   public static void main(String[] args) throws Exception {
      int w = 1500, h = 800;
      double cx = Double.parseDouble(args[1]), cz = Double.parseDouble(args[2]);
      double cy = Terrain.height((int) cx, (int) cz) + Double.parseDouble(args[3]);
      double yaw = Math.atan2(Double.parseDouble(args[5]) - cz, Double.parseDouble(args[4]) - cx);
      double focal = w / 2.0 / Math.tan(Math.toRadians(38));
      int horizon = h / 2 - (args.length > 6 ? Integer.parseInt(args[6]) : 0);
      BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
      for (int px = 0; px < w; px++) {
         for (int py = 0; py < h; py++) {
            image.setRGB(px, py, mix(0x9FB6D8, 0xD9E2EC, Math.min(1, Math.max(0, py / (double) (horizon + 120)))));
         }
         double a = yaw + Math.atan((px - w / 2.0) / focal);
         double dx = Math.cos(a), dz = Math.sin(a), cos = Math.cos(a - yaw);
         int lowest = h;
         for (double d = 3; d < 3600 && lowest > 0; d += Math.max(0.5, d * 0.0035)) {
            int x = (int) Math.round(cx + dx * d), z = (int) Math.round(cz + dz * d);
            int water = Terrain.water(x, z);
            double g = water != Terrain.NO_WATER ? water : Terrain.height(x, z);
            int sy = (int) Math.round(horizon - (g - cy) / (d * cos) * focal);
            if (sy < lowest) {
               int colour = colour(x, z, g, water != Terrain.NO_WATER);
               colour = mix(colour, 0xC9D3DE, Math.min(0.8, d / 4200.0));
               for (int py = Math.max(0, sy); py < lowest; py++) {
                  image.setRGB(px, py, colour);
               }
               lowest = Math.max(0, sy);
            }
         }
      }
      ImageIO.write(image, "png", new File(args[0]));
   }

   private static int colour(int x, int z, double g, boolean water) {
      if (water) {
         return 0x3F76C4;
      }
      double r = Math.sqrt((double) x * x + (double) z * z);
      // light from the north-west and above
      double sx = (Terrain.height(x + 2, z) - Terrain.height(x - 2, z)) / 4.0, sz = (Terrain.height(x, z + 2) - Terrain.height(x, z - 2)) / 4.0;
      double shade = Math.max(0.3, Math.min(1.25, (1 + 0.7 * sx + 0.7 * sz) / Math.sqrt(1 + sx * sx + sz * sz) * 0.95 + 0.1));
      int base;
      if (Terrain.mountain(x, z) > 6) {
         double steep = Math.sqrt(sx * sx + sz * sz);
         base = g > 213 && steep < 0.9 ? 0xE8ECEF : steep > 1.5 || g > 200 ? 0x77797B : r > 1400 && steep < 0.5 ? 0x5E5A50 : 0x34492F;
      } else {
         base = r > 3000 ? 0x5E8A4A : r < 300 ? 0xD8CFA8 : r < 1150 ? 0x6CA03C : 0xA9A9A4;
      }
      return shade(base, shade);
   }

   private static int mix(int a, int b, double t) {
      int r = (int) ((a >> 16 & 255) + ((b >> 16 & 255) - (a >> 16 & 255)) * t);
      int g = (int) ((a >> 8 & 255) + ((b >> 8 & 255) - (a >> 8 & 255)) * t);
      int bl = (int) ((a & 255) + ((b & 255) - (a & 255)) * t);
      return r << 16 | g << 8 | bl;
   }

   private static int shade(int c, double s) {
      int r = (int) Math.min(255, (c >> 16 & 255) * s), g = (int) Math.min(255, (c >> 8 & 255) * s), b = (int) Math.min(255, (c & 255) * s);
      return r << 16 | g << 8 | b;
   }
}
