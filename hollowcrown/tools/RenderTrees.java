import com.hollowcrown.Mat;
import com.hollowcrown.Trees;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Draws the library of tree and rock shapes as a design sheet, without starting the game. Colours are rough.
 * After `gradle :hollowcrown:compileJava`:
 *   java -cp hollowcrown/build/classes/java/main hollowcrown/tools/RenderTrees.java <out.png> [word in the names, ...]
 */
public class RenderTrees {
   static final int S = 5;

   public static void main(String[] args) throws Exception {
      List<Map.Entry<String, Trees.Shape[]>> rows = new ArrayList<>();
      for (Map.Entry<String, Trees.Shape[]> e : Trees.ALL.entrySet()) {
         boolean keep = args.length < 2;
         for (int i = 1; i < args.length; i++) {
            keep |= e.getKey().contains(args[i]);
         }
         if (keep) {
            rows.add(e);
         }
      }
      int width = 0, height = 20;
      int[] rowH = new int[rows.size()];
      for (int r = 0; r < rows.size(); r++) {
         int w = 20, top = 0;
         for (Trees.Shape shape : rows.get(r).getValue()) {
            w += (shape.reach * 2 + 4) * S * 2;
            top = Math.max(top, shape.top);
         }
         rowH[r] = (top + 8) * S + maxReach(rows.get(r).getValue()) * S * 2 + 30;
         width = Math.max(width, w);
         height += rowH[r];
      }
      BufferedImage image = new BufferedImage(Math.max(width, 600), height, BufferedImage.TYPE_INT_RGB);
      Graphics2D g = image.createGraphics();
      g.setColor(new Color(0xBFD0E0));
      g.fillRect(0, 0, image.getWidth(), height);
      int y0 = 10;
      for (int r = 0; r < rows.size(); r++) {
         String name = rows.get(r).getKey();
         Trees.Shape[] shapes = rows.get(r).getValue();
         int baseY = y0 + rowH[r] - maxReach(shapes) * S - 12, x0 = 10;
         g.setColor(new Color(0x203040));
         g.setFont(new Font("SansSerif", Font.BOLD, 15));
         g.drawString(name + "  (" + shapes.length + " shapes)", 12, y0 + 16);
         for (int i = 0; i < shapes.length; i++) {
            Trees.Shape shape = shapes[i];
            int cx = x0 + (shape.reach + 2) * S * 2;
            draw(g, shape, cx, baseY, tint(name, i), ground(name));
            x0 += (shape.reach * 2 + 4) * S * 2;
         }
         y0 += rowH[r];
      }
      ImageIO.write(image, "png", new File(args[0]));
   }

   static int maxReach(Trees.Shape[] shapes) {
      int m = 0;
      for (Trees.Shape s : shapes) {
         m = Math.max(m, s.reach);
      }
      return m + 2;
   }

   static int tint(String name, int i) {
      if (name.contains("aspen") || name.contains("larch")) {
         return 0xFFD21F;
      }
      if (name.contains("maple")) {
         return i % 2 == 0 ? 0xF2401F : 0xFF6A1A;
      }
      if (name.contains("autumn")) {
         return new int[] {0xFF8A1A, 0xFFB01F, 0xF2401F}[i % 3];
      }
      return 0x3FB81C;
   }

   static int ground(String name) {
      return name.contains("autumn") || name.contains("maple") || name.contains("aspen") || name.contains("larch") || name.contains("oak") || name.equals("stump") ? 0xD9A62A
            : name.contains("fir") || name.contains("spruce") || name.contains("snag") || name.contains("krumm") || name.contains("ice") ? 0xF4F8F8
            : name.contains("charred") || name.contains("basalt") ? 0x3A3A40 : name.contains("dead") || name.contains("broken") ? 0x9A9A94 : 0x58A83C;
   }

   static int rock(int id, int ground) {
      boolean snow = ground == 0xF4F8F8, ash = ground == 0x9A9A94, dark = ground == 0x3A3A40;
      if (id == Mat.COVER) {
         return snow ? 0xF9FEFE : ash ? 0x8E8E87 : dark ? -1 : 0x596D2D;
      }
      int a = dark ? 0x49484D : ash ? 0x6C6D66 : 0x7D7D7D, b = dark ? 0x2A2328 : ash ? 0x4D4D50 : 0x6E7660, c = dark ? 0x48484E : 0x888988;
      return id == Mat.ROCK_A ? a : id == Mat.ROCK_B ? b : c;
   }

   static void draw(Graphics2D g, Trees.Shape shape, int cx, int baseY, int tint, int ground) {
      int n = shape.x.length;
      // the ground it stands on
      int reach = shape.reach + 2;
      for (int x = -reach; x <= reach; x++) {
         for (int z = -reach; z <= reach; z++) {
            cube(g, cx, baseY, x, -1, z, ground, 1, (x * 7 + z * 13 & 3) * 0.02);
         }
      }
      Integer[] order = new Integer[n];
      for (int i = 0; i < n; i++) {
         order[i] = i;
      }
      java.util.Arrays.sort(order, (p, q) -> Integer.compare(shape.x[p] + shape.z[p] + shape.y[p] * 2, shape.x[q] + shape.z[q] + shape.y[q] * 2));
      for (int i : order) {
         if (shape.y[i] < 0) {
            continue; // in the ground
         }
         int mat = shape.mat[i], id = Mat.id(mat), kind = Mat.kind(mat);
         int rgb = Mat.RGB[id];
         if (id == Mat.ROCK_A || id == Mat.ROCK_B || id == Mat.ROCK_C || id == Mat.COVER) {
            rgb = rock(id, ground);
            if (rgb < 0) {
               continue;
            }
         }
         if (Mat.TINT[id] == Mat.LEAF_TINT) {
            rgb = mul(rgb, tint);
         } else if (Mat.TINT[id] == Mat.GRASS_TINT) {
            rgb = mul(rgb, ground);
         }
         double jitter = ((shape.x[i] * 31 + shape.y[i] * 17 + shape.z[i] * 57 & 7) - 3) * (kind == Mat.LEAVES ? 0.035 : 0.012);
         double size = kind == Mat.FENCE || kind == Mat.VINE || kind == Mat.PLANT || id == Mat.BAMBOO ? 0.35 : 1;
         double tall = kind == Mat.SNOW_LAYER ? Mat.variant(mat) / 8.0 : kind == Mat.CARPET ? 0.12 : 1;
         cubeSized(g, cx, baseY, shape.x[i], shape.y[i], shape.z[i], rgb, size, tall, jitter);
      }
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

   static void cube(Graphics2D g, int cx, int baseY, int x, int y, int z, int rgb, double size, double jitter) {
      cubeSized(g, cx, baseY, x, y, z, rgb, size, 1, jitter);
   }

   static void cubeSized(Graphics2D g, int cx, int baseY, int x, int y, int z, int rgb, double size, double tall, double jitter) {
      double px = cx + (x - z) * S, py = baseY + (x + z) * S / 2.0 - y * S;
      double w = S * size, hh = S * tall;
      // top
      Polygon top = new Polygon();
      top.addPoint((int) Math.round(px), (int) Math.round(py - hh - w / 2));
      top.addPoint((int) Math.round(px + w), (int) Math.round(py - hh));
      top.addPoint((int) Math.round(px), (int) Math.round(py - hh + w / 2));
      top.addPoint((int) Math.round(px - w), (int) Math.round(py - hh));
      Polygon left = new Polygon();
      left.addPoint((int) Math.round(px - w), (int) Math.round(py - hh));
      left.addPoint((int) Math.round(px), (int) Math.round(py - hh + w / 2));
      left.addPoint((int) Math.round(px), (int) Math.round(py + w / 2));
      left.addPoint((int) Math.round(px - w), (int) Math.round(py));
      Polygon right = new Polygon();
      right.addPoint((int) Math.round(px + w), (int) Math.round(py - hh));
      right.addPoint((int) Math.round(px), (int) Math.round(py - hh + w / 2));
      right.addPoint((int) Math.round(px), (int) Math.round(py + w / 2));
      right.addPoint((int) Math.round(px + w), (int) Math.round(py));
      g.setColor(shade(rgb, 1.08 + jitter));
      g.fillPolygon(top);
      g.setColor(shade(rgb, 0.82 + jitter));
      g.fillPolygon(left);
      g.setColor(shade(rgb, 0.64 + jitter));
      g.fillPolygon(right);
   }
}
