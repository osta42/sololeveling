import com.hollowcrown.Terrain;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Draws the mod's real terrain function as a shaded height map (north up), so the land can be judged without
 * starting the game. After `gradle :hollowcrown:compileJava`:
 *   java -cp hollowcrown/build/classes/java/main hollowcrown/tools/RenderMap.java docs/hollow-crown-terrain.png
 */
public class RenderMap {
   public static void main(String[] args) throws Exception {
      int size = 1600, reach = 3200;
      double step = 2.0 * reach / size;
      BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
      int[] highest = new int[4];
      for (int py = 0; py < size; py++) {
         for (int px = 0; px < size; px++) {
            int x = (int) Math.round(-reach + px * step), z = (int) Math.round(-reach + py * step);
            int h = Terrain.height(x, z);
            // light from the north-west
            double slope = (Terrain.height(x + 4, z + 4) - Terrain.height(x - 4, z - 4)) / 8.0;
            double shade = Math.max(0.35, Math.min(1.35, 1.0 - slope * 0.55));
            image.setRGB(px, py, shade(colour(h, x, z), shade));
            double r = Math.sqrt((double) x * x + (double) z * z);
            if (r > 800 && r < 1500) {
               int sector = Math.abs(x) > Math.abs(z) ? (x > 0 ? 1 : 3) : (z < 0 ? 0 : 2);
               highest[sector] = Math.max(highest[sector], h);
            }
         }
      }
      ImageIO.write(image, "png", new File(args[0]));
      System.out.println("highest: Frost (north) " + highest[0] + ", Ember (east) " + highest[1] + ", Verdant (south) " + highest[2] + ", west shoulders " + highest[3]);
   }

   private static int colour(int h, int x, int z) {
      double r = Math.sqrt((double) x * x + (double) z * z);
      if (r > 3000) {
         return 0x2B3A2E; // the seed's own world, not ours
      }
      for (var camp : com.hollowcrown.Camps.ALL) {
         if (Math.abs(x - camp.x()) < 14 && Math.abs(z - camp.z()) < 14) {
            return camp.edge() ? 0x35D0E0 : 0xE03030; // camps: edge blue, inner red
         }
      }
      if (Terrain.water(x, z) != Terrain.NO_WATER) {
         return 0x3F76C4;
      }
      if (r >= 295 && r < 300 && Math.min(Math.abs(x), Math.abs(z)) >= 7) {
         return 0x4A4A4A; // palace wall
      }
      if (Terrain.mountain(x, z) <= 6) {
         return r < 300 ? 0xD8CFA8 : r < 1150 ? 0xC98A2B : 0x8C8C88; // palace, autumn valley, grey ash
      }
      int[] stops = {100, 0x77736B, 220, 0x8A8378, 340, 0xA39C92, 430, 0xC9C5BE, 500, 0xFFFFFF};
      for (int i = 2; i < stops.length; i += 2) {
         if (h <= stops[i]) {
            double t = Math.max(0, (h - stops[i - 2]) / (double) (stops[i] - stops[i - 2]));
            return mix(stops[i - 1], stops[i + 1], t);
         }
      }
      return 0xFFFFFF;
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
