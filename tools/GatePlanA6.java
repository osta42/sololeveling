import com.sololeveling.GateA6Maze;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import java.util.List;

/** Draws the plan of gate a6 from the maze the game itself uses: docs/gates/a6-red-thread.svg and .png. javac -d <tmp> src/main/java/com/sololeveling/GateA6Maze.java tools/GatePlanA6.java */
public class GatePlanA6 {
   static StringBuilder svg = new StringBuilder();
   static Graphics2D g;
   static double ox, oz, k = 4;
   static void box(double x0, double z0, double x1, double z1, int c) { double x = ox + x0 * k, y = oz + z0 * k, w = (x1 - x0) * k, h = (z1 - z0) * k; svg.append(String.format(Locale.ROOT, "<rect x='%.1f' y='%.1f' width='%.1f' height='%.1f' fill='#%06x'/>%n", x, y, w, h, c)); g.setColor(new Color(c)); g.fill(new java.awt.geom.Rectangle2D.Double(x, y, w, h)); }
   static void round(double x, double z, double r, int c) { svg.append(String.format(Locale.ROOT, "<circle cx='%.1f' cy='%.1f' r='%.1f' fill='#%06x'/>%n", ox + x * k, oz + z * k, r * k, c)); g.setColor(new Color(c)); g.fill(new java.awt.geom.Ellipse2D.Double(ox + (x - r) * k, oz + (z - r) * k, 2 * r * k, 2 * r * k)); }
   static void line(double x0, double z0, double x1, double z1, double w, int c) { svg.append(String.format(Locale.ROOT, "<line x1='%.1f' y1='%.1f' x2='%.1f' y2='%.1f' stroke='#%06x' stroke-width='%.1f' stroke-linecap='round'/>%n", ox + x0 * k, oz + z0 * k, ox + x1 * k, oz + z1 * k, c, w * k)); g.setColor(new Color(c)); g.setStroke(new BasicStroke((float) (w * k), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); g.draw(new java.awt.geom.Line2D.Double(ox + x0 * k, oz + z0 * k, ox + x1 * k, oz + z1 * k)); }
   static void text(double px, double py, int size, String s, int c) { svg.append(String.format(Locale.ROOT, "<text x='%.1f' y='%.1f' font-family='sans-serif' font-size='%d' fill='#%06x'>%s</text>%n", px, py, size, c, s)); g.setColor(new Color(c)); g.setFont(new Font("SansSerif", Font.PLAIN, size)); g.drawString(s, (float) px, (float) py); }
   public static void main(String[] a) throws Exception {
      int w = 1480, h = 850; BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB); g = img.createGraphics(); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g.setColor(new Color(0xf4f1e6)); g.fillRect(0, 0, w, h);
      svg.append("<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 " + w + " " + h + "'><rect width='100%' height='100%' fill='#f4f1e6'/>\n");
      String[] names = {"A Button Court", "B Toy Lawn", "C Patchwork", "D Blind Corner"};
      for (int n = 0; n < 2; n++) {
         ox = 370 + n * 740; oz = 420; GateA6Maze m = new GateA6Maze(n);
         box(-82, -82, 82, 82, 0xdfe3d2); box(-66.5, -66.5, 66.5, 56.5, 0x47663f); box(-14, 57, 14, 81, 0xc9c1a8); box(-3, 53, 3, 57, 0xe6dfc8);
         for (int c = 0; c < GateA6Maze.CELLS; c++) { int p = m.part(c), x = GateA6Maze.x(c), z = GateA6Maze.z(c); box(x - 3.5, z - 3.5, x + 3.5, z + 3.5, p == 0 ? 0xe6dfc8 : p == 5 ? 0xf3ead0 : p == 4 ? 0xc3cfb4 : 0xd6ddb8);
            for (int q = 0; q < 2; q++) { int e = GateA6Maze.edge(c, q); if (e < 0) continue; int[] s = GateA6Maze.ground(e); if (m.open(e)) box(s[0] - .5, s[1] - .5, s[2] + .5, s[3] + .5, m.within(e) ? p == 5 ? 0xf3ead0 : p == 4 ? 0xc3cfb4 : 0xd6ddb8 : e == m.gate() ? 0xe9b9a0 : 0xe6dfc8); else if (m.moves(e)) box(s[0] - .5 + (q == 0 ? 1 : 0), s[1] - .5 + (q == 0 ? 0 : 1), s[2] + .5 - (q == 0 ? 1 : 0), s[3] + .5 - (q == 0 ? 0 : 1), 0x7a9a5e); } }
         for (int p = 1; p <= 5; p++) { double[] r = m.room(p); for (int i = 0; ; i++) { double x = r[0] - r[2] + 5 + i * 10; if (x > r[0] + r[2] - 1) break; for (double z = r[1] - r[3] + 8.5; z < r[1] + r[3] - 5; z += 10) if (x + 3.5 < r[0] + r[2]) box(x + 2, z - 1.6, x + 5, z + 1.6, p == 5 ? 0xf3ead0 : p == 4 ? 0xc3cfb4 : 0xd6ddb8); } }
         List<Integer> t = m.thread(GateA6Maze.DOOR, 1); line(0, 73, 0, 50, 1.1, 0xc81428); for (int i = 0; i + 1 < t.size(); i++) line(GateA6Maze.x(t.get(i)), GateA6Maze.z(t.get(i)), GateA6Maze.x(t.get(i + 1)), GateA6Maze.z(t.get(i + 1)), 1.1, 0xc81428);
         for (int i = 0; i < 4; i++) round(i % 2 == 0 ? -10 : 10, i < 2 ? -10 : 10, 1.6, 0x8b887c); round(0, 0, 1.6, 0x4c5a66); round(0, 73, 1.6, 0x2c50a0);
         for (int c : m.blind()) round(GateA6Maze.x(c), GateA6Maze.z(c), 1.2, 0xc8a23a);
         for (int p = 1; p <= 4; p++) { double[] r = m.room(p); text(ox + (r[0] - r[2]) * k + 6, oz + (r[1] - r[3]) * k + 16, 14, names[p - 1], 0x20301c); }
         text(ox - 60, oz + 18 * k, 14, "The Needle's Eye", 0x20301c); text(ox + 8, oz + 74 * k, 14, "Terrace, y 8", 0x20301c); text(ox - 325, 40, 20, "Arrangement " + n + " (as it first stands)", 0x202020);
         System.out.println("arrangement " + n + ": thread " + t.size() + " cells, blind " + m.blind().size());
      }
      text(30, 805, 14, "Dark green: hedge that never moves.  Light green: hedge that may sink and rise.  Red: the thread, the way as it is now.  Orange: the heart's gate.  Grey: standing stones, blue-grey the great needle.", 0x202020);
      text(30, 828, 14, "Yellow: blind alleys.  Blue: arrival.  One cell is 10 blocks, 7 to walk in. North is up.", 0x202020); svg.append("</svg>\n");
      try (Writer o = new OutputStreamWriter(new FileOutputStream(a[0] + ".svg"), "UTF-8")) { o.write(svg.toString()); } javax.imageio.ImageIO.write(img, "png", new File(a[0] + ".png"));
   }
}
