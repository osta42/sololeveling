import com.hollowcrown.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

/** The outer lands from above: kinds of land, relief, roads, places and camps, north up; or one square of it close by.
 * java -cp <classes> PlanMap.java <out.png> [x z half-width] */
public class PlanMap {
   static final int[] KIND = {0xC9C3B2, 0x54565C, 0x8B7A66, 0x77706C, 0xDDDCD4, 0x9A8D78};

   public static void main(String[] a) throws Exception {
      int size = 1280, reach = a.length > 3 ? Integer.parseInt(a[3]) : 3100, cx = a.length > 3 ? Integer.parseInt(a[1]) : 0, cz = a.length > 3 ? Integer.parseInt(a[2]) : 0;
      boolean near = a.length > 3;
      double step = 2.0 * reach / size;
      BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
      java.util.stream.IntStream.range(0, size).parallel().forEach(py -> {
         for (int px = 0; px < size; px++) {
            int x = (int) Math.floor(cx - reach + px * step), z = (int) Math.floor(cz - reach + py * step);
            double r = Math.hypot(x, z);
            int c = r > 3000 ? 0x22301F : r < 1500 ? 0x2F4A2C : KIND[Waste.land(x, z)];
            double shade = 1 - (Terrain.exact(x + 4, z + 4) - Terrain.exact(x - 4, z - 4)) / 8 * 1.6;
            shade = Math.max(0.4, Math.min(1.35, shade));
            if (r > 1500 && r < 3000 && Terrain.trail(x, z) < 6) {
               c = 0x3A2A1A;
            }
            int rgb = 0;
            for (int s = 16; s >= 0; s -= 8) {
               rgb |= (int) Math.min(255, (c >> s & 255) * shade) << s;
            }
            img.setRGB(px, py, rgb);
         }
      });
      Graphics2D g = img.createGraphics();
      g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g.setFont(new Font("SansSerif", Font.BOLD, 12));
      Color[] rank = {new Color(0xC03030), new Color(0xE08020), new Color(0x3060C0), new Color(0x8030C0)};
      for (Waste.Site s : Waste.SITES) {
         mark(g, s.x(), s.z(), s.name(), rank[s.rank().ordinal()], reach - cx, reach - cz, step, s.rank().ordinal() == 0 ? 7 : 4);
      }
      for (Camps.Camp c : Camps.ALL) {
         if (Math.hypot(c.x(), c.z()) > 1500) {
            mark(g, c.x(), c.z(), c.name(), new Color(0x107040), reach - cx, reach - cz, step, 5);
         }
      }
      ImageIO.write(img, "png", new java.io.File(a[0]));
   }

   static void mark(Graphics2D g, int x, int z, String name, Color c, int ox, int oz, double step, int r) {
      int px = (int) ((x + ox) / step), py = (int) ((z + oz) / step), w = g.getFontMetrics().stringWidth(name);
      g.setColor(Color.WHITE);
      g.fillOval(px - r - 2, py - r - 2, 2 * r + 4, 2 * r + 4);
      g.setColor(c);
      g.fillOval(px - r, py - r, 2 * r, 2 * r);
      if (px < 0 || py < 0 || px >= 1280 || py >= 1280) {
         return;
      }
      int tx = Math.min(px + r + 4, 1276 - w);
      g.setColor(new Color(255, 255, 255, 190));
      g.fillRect(tx - 1, py - 7, w + 2, 14);
      g.setColor(Color.BLACK);
      g.drawString(name, tx, py + 5);
   }
}
