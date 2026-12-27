import com.sololeveling.GateA5Path;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.Locale;

/** Draws the plan of gate a5 from the numbers the game itself uses: docs/gates/a5-serpent-stair.svg and .png. javac -d <tmp> src/main/java/com/sololeveling/GateA5Path.java tools/GatePlanA5.java */
public class GatePlanA5 {
   static StringBuilder svg = new StringBuilder();
   static Graphics2D g;
   static double ox, oz, k = 3.6;
   static double X(double x) { return ox + x * k; }
   static double Z(double z) { return oz + z * k; }
   static void shape(double[][] p, int c) { Path2D q = new Path2D.Double(); StringBuilder s = new StringBuilder(); for (int i = 0; i < p.length; i++) { double x = X(p[i][0]), y = Z(p[i][1]); if (i == 0) q.moveTo(x, y); else q.lineTo(x, y); s.append(String.format(Locale.ROOT, "%.1f,%.1f ", x, y)); } q.closePath(); svg.append(String.format("<polygon points='%s' fill='#%06x'/>%n", s, c)); g.setColor(new Color(c)); g.fill(q); }
   static void round(double x, double z, double r, int c) { svg.append(String.format(Locale.ROOT, "<circle cx='%.1f' cy='%.1f' r='%.1f' fill='#%06x'/>%n", X(x), Z(z), r * k, c)); g.setColor(new Color(c)); g.fill(new Ellipse2D.Double(X(x) - r * k, Z(z) - r * k, 2 * r * k, 2 * r * k)); }
   static void text(double px, double py, int size, String s, int c) { svg.append(String.format(Locale.ROOT, "<text x='%.1f' y='%.1f' font-family='sans-serif' font-size='%d' fill='#%06x'>%s</text>%n", px, py, size, c, s)); g.setColor(new Color(c)); g.setFont(new Font("SansSerif", Font.PLAIN, size)); g.drawString(s, (float) px, (float) py); }
   static void box(double x0, double z0, double x1, double z1, int c) { shape(new double[][] {{x0, z0}, {x1, z0}, {x1, z1}, {x0, z1}}, c); }
   static void band(double from, double to, double in, double out, int a, int c) { int n = Math.max(2, (int) ((to - from) / 2)); double[][] p = new double[2 * n + 2][]; for (int i = 0; i <= n; i++) { double t = from + (to - from) * i / n, h = GateA5Path.half(t) / GateA5Path.HALF; p[i] = new double[] {GateA5Path.x(t, in * h, a), GateA5Path.z(t, in * h)}; p[2 * n + 1 - i] = new double[] {GateA5Path.x(t, out * h, a), GateA5Path.z(t, out * h)}; } shape(p, c); }
   public static void main(String[] args) throws Exception {
      int w = 1480, h = 900; BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB); g = img.createGraphics(); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g.setColor(new Color(0xf4f1e6)); g.fillRect(0, 0, w, h);
      svg.append("<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 " + w + " " + h + "'><rect width='100%' height='100%' fill='#f4f1e6'/>\n");
      String[][] names = {{"A Bell Court, y -32", "B Rest House, y -24", "C The Slough, y -16"}, {"A Bell Court, y -32", "B The Slough, y -24", "C Rest House, y -16"}};
      for (int n = 0; n < 2; n++) {
         ox = 370 + n * 740; oz = 350;
         for (int x = -88; x < 88; x += 2) for (int z = -88; z < 88; z += 2) { double y = GateA5Path.rock(x + 1, z + 1, n); if (y > -50 && Math.hypot(x, z) < 88) { double t = (y + 54) / 54; int c = 200 - (int) (95 * t); box(x, z, x + 2.1, z + 2.1, (c - 4) << 16 | c << 8 | (c - 10)); } }
         box(-14, 74, 14, 112, 0xc9c1a8);
         band(GateA5Path.TAIL, GateA5Path.NECK, -6.5, 6.5, n, 0x4f6f62); band(GateA5Path.FOOT, GateA5Path.TOP + 5, -4.6, 4.6, n, 0xe6dfc8);
         for (int i = 0; i < 3; i++) { double t = GateA5Path.LANDING[i]; band(t - 17, t + 17, i == 0 ? -17 : 6.5, i == 0 ? -6.5 : 17.5, n, i == 0 ? 0xd6ddb8 : names[n][i].contains("Slough") ? 0xe8dcc8 : 0xe0c8b0); }
         round(0, 0, 23, 0x5a6468); round(0, 0, 21, 0x767f82); double s = GateA5Path.side(n);
         box(-s * 38, -3, -s * 22, 3, 0xe6dfc8); box(-s * 24, -4, -s * 22, 4, 0xd08a40);
         for (int i = 0; i < 8; i++) { double a = Math.PI * (i + .5) / 4; round(Math.cos(a) * 17.5, Math.sin(a) * 17.5, 1.3, 0x3fbf98); }
         double c = n == 0 ? 45 : 135; round(GateA5Path.x(c, -27, n), GateA5Path.z(c, -27), 8, 0xc3a8c8);
         round(0, 104, 1.7, 0x2c50a0); round(s * 3, 16, 5, 0x35594c); round(0, 0, 1.4, 0xf4d060);
         for (int i = 0; i < 3; i++) { double t = GateA5Path.LANDING[i], px = X(GateA5Path.x(t, i == 0 ? -20 : 20, n)), pz = Z(GateA5Path.z(t, i == 0 ? -20 : 20)); text(i == 0 ? ox - 62 : t == 180 ? ox - 66 : Math.clamp(px - (s > 0 ? 20 : 110), ox - 352, ox + 215), i == 0 ? Z(46.5) : t == 180 ? Z(-78) : pz + 78, 14, names[n][i], 0x101810); }
         text(ox - 44, oz - 8, 14, "The Summit, y 0", 0xffffff); text(ox + 56, Z(98), 14, "Forecourt, y -40", 0x101810); text(X(GateA5Path.x(c, -27, n)) - 16, Z(GateA5Path.z(c, -27)) + 5, 13, "D cave", 0x101810); text(ox - 340, 32, 20, "Arrangement " + n, 0x202020);
      }
      text(30, 862, 14, "Pale way on dark green: the stair, which is the serpent's back; it goes up from the south-west (arrangement 1: south-east) once round to the gate of the summit (orange). Grey to dark: the mountain, the higher the darker.", 0x202020);
      text(30, 884, 14, "Dark green round: the sleeping head. Green points: bronze fins of the summit. Violet: the side way inside the mountain. Yellow: what a hold defends. Blue: arrival. North is up.", 0x202020); svg.append("</svg>\n");
      try (Writer o = new OutputStreamWriter(new FileOutputStream(args[0] + ".svg"), "UTF-8")) { o.write(svg.toString()); } javax.imageio.ImageIO.write(img, "png", new File(args[0] + ".png"));
   }
}
