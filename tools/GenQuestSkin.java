import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import javax.imageio.ImageIO;

/**
 * Draws the quest book's art in the System's look (docs/QUESTS.md, "The System look"): for every node shape a navy
 * fill, a thin edge and a soft glow, and the small line glyphs. Edge, glow and glyphs are white and get their colour in the
 * game. Everything is drawn here; nothing is copied from FTB Quests.
 * Run from the repo root: java tools/GenQuestSkin.java
 */
public class GenQuestSkin {
   static final File OUT = new File("src/main/resources/assets/solo_leveling/textures/gui/quest");
   /** A node picture: the shape takes the middle two thirds, the rest is room for the glow. */
   static final int S = 132;
   static final double C = S / 2.0, R = 42;

   public static void main(String[] args) throws Exception {
      node("circle", new Ellipse2D.Double(C - R, C - R, 2 * R, 2 * R));
      node("hexagon", polygon(6, -90, R + 3));
      node("pentagon", polygon(5, -90, R + 3));
      node("octagon", polygon(8, 22.5, R + 2));
      node("diamond", polygon(4, -90, R + 5));
      node("square", chamfer(R - 3, 9));
      node("rsquare", new RoundRectangle2D.Double(C - R + 3, C - R + 3, 2 * R - 6, 2 * R - 6, 26, 26));
      node("gear", gear());
      node("heart", heart());
      line();
      for (String g : new String[] {"check", "lock", "gift", "pin", "keys", "pencil", "person", "close", "left", "right", "up", "down", "link", "hidden", "list", "gear", "undo", "redo"}) {
         glyph(g);
      }
   }

   static Path2D polygon(int n, double from, double r) {
      Path2D p = new Path2D.Double();
      for (int i = 0; i < n; i++) {
         double a = Math.toRadians(from + 360.0 * i / n);
         if (i == 0) p.moveTo(C + r * Math.cos(a), C + r * Math.sin(a));
         else p.lineTo(C + r * Math.cos(a), C + r * Math.sin(a));
      }
      p.closePath();
      return p;
   }

   /** A square with cut corners, like the brackets on every System panel. */
   static Path2D chamfer(double r, double c) {
      Path2D p = new Path2D.Double();
      double a = C - r, b = C + r;
      p.moveTo(a + c, a); p.lineTo(b - c, a); p.lineTo(b, a + c); p.lineTo(b, b - c); p.lineTo(b - c, b); p.lineTo(a + c, b); p.lineTo(a, b - c); p.lineTo(a, a + c);
      p.closePath();
      return p;
   }

   static Path2D gear() {
      Path2D p = new Path2D.Double();
      int teeth = 8;
      for (int i = 0; i < teeth; i++) {
         double mid = 360.0 * i / teeth;
         double[][] at = {{mid - 15.5, R - 6}, {mid - 10, R + 4}, {mid + 10, R + 4}, {mid + 15.5, R - 6}};
         for (int k = 0; k < 4; k++) {
            double a = Math.toRadians(at[k][0]);
            double x = C + at[k][1] * Math.cos(a), y = C + at[k][1] * Math.sin(a);
            if (i == 0 && k == 0) p.moveTo(x, y); else p.lineTo(x, y);
         }
      }
      p.closePath();
      return p;
   }

   static Path2D heart() {
      Path2D p = new Path2D.Double();
      p.moveTo(C, C + R);
      p.curveTo(C - R * 1.5, C + 2, C - R * 0.95, C - R * 1.25, C, C - R * 0.45);
      p.curveTo(C + R * 0.95, C - R * 1.25, C + R * 1.5, C + 2, C, C + R);
      p.closePath();
      return p;
   }

   /** Distance from every pixel to the outline: negative inside. */
   static double[][] distance(Shape shape) {
      java.util.List<double[]> lines = new java.util.ArrayList<>();
      double[] c = new double[6];
      double sx = 0, sy = 0, x = 0, y = 0;
      for (PathIterator it = shape.getPathIterator(null, 0.05); !it.isDone(); it.next()) {
         switch (it.currentSegment(c)) {
            case PathIterator.SEG_MOVETO -> { sx = x = c[0]; sy = y = c[1]; }
            case PathIterator.SEG_LINETO -> { lines.add(new double[] {x, y, c[0], c[1]}); x = c[0]; y = c[1]; }
            case PathIterator.SEG_CLOSE -> { lines.add(new double[] {x, y, sx, sy}); x = sx; y = sy; }
         }
      }
      double[][] d = new double[S][S];
      for (int py = 0; py < S; py++) {
         for (int px = 0; px < S; px++) {
            double best = 1e9;
            for (double[] l : lines) {
               best = Math.min(best, Line2D.ptSegDist(l[0], l[1], l[2], l[3], px + 0.5, py + 0.5));
            }
            d[py][px] = shape.contains(px + 0.5, py + 0.5) ? -best : best;
         }
      }
      return d;
   }

   static double clamp(double v) {
      return Math.max(0, Math.min(1, v));
   }

   static void node(String name, Shape shape) throws Exception {
      double[][] d = distance(shape);
      BufferedImage fill = new BufferedImage(S, S, BufferedImage.TYPE_INT_ARGB), edge = new BufferedImage(S, S, BufferedImage.TYPE_INT_ARGB),
         glow = new BufferedImage(S, S, BufferedImage.TYPE_INT_ARGB);
      for (int y = 0; y < S; y++) {
         for (int x = 0; x < S; x++) {
            double v = d[y][x];
            // deep navy, lighter at the top, with a quiet light just inside the edge
            double t = clamp((y - (C - R)) / (2 * R));
            double rim = clamp(1 + v / 14) * 0.55 + 0.25 * clamp(1 - t * 2.2);
            int r = mix(0x12, 0x05, t, rim, 0x2A), g = mix(0x2A, 0x0E, t, rim, 0x5C), b = mix(0x50, 0x20, t, rim, 0x92);
            fill.setRGB(x, y, argb(clamp(0.5 - v) * 0.97, r, g, b));
            // the edge: one bright line, a second faint one inside
            double line = clamp(2.4 - Math.abs(v + 1.6)), inner = 0.30 * clamp(1.2 - Math.abs(v + 8));
            edge.setRGB(x, y, argb(Math.max(line, inner), 255, 255, 255));
            double out = v > 0 ? Math.pow(clamp(1 - v / 20), 2.4) * 0.75 : Math.pow(clamp(1 + v / 16), 2) * 0.45;
            glow.setRGB(x, y, argb(out, 255, 255, 255));
         }
      }
      write("node_" + name + "_fill", fill);
      write("node_" + name + "_edge", edge);
      write("node_" + name + "_glow", glow);
   }

   static int mix(int top, int bottom, double t, double rim, int light) {
      double v = top + (bottom - top) * t;
      return (int)Math.round(v + (light - v) * clamp(rim) * 0.6);
   }

   static int argb(double a, int r, int g, int b) {
      return (int)Math.round(clamp(a) * 255) << 24 | r << 16 | g << 8 | b;
   }

   /** The thread between two pages: a thin core in a soft light, with a brighter pulse that can travel along it. */
   static void line() throws Exception {
      BufferedImage img = new BufferedImage(64, 32, BufferedImage.TYPE_INT_ARGB);
      for (int y = 0; y < 32; y++) {
         for (int x = 0; x < 64; x++) {
            double off = Math.abs(y + 0.5 - 16);
            double pulse = 0.5 + 0.5 * Math.cos((x + 0.5) / 64 * 2 * Math.PI);
            double core = clamp(4.5 - off) * (0.62 + 0.38 * pulse), halo = Math.pow(clamp(1 - off / 15), 2) * (0.16 + 0.24 * pulse);
            img.setRGB(x, y, argb(Math.max(core, halo), 255, 255, 255));
         }
      }
      write("line", img);
   }

   static void glyph(String name) throws Exception {
      int n = 48;
      BufferedImage big = new BufferedImage(n * 4, n * 4, BufferedImage.TYPE_INT_ARGB);
      Graphics2D g = big.createGraphics();
      g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
      g.scale(n * 4 / 16.0, n * 4 / 16.0); // drawn on a 16 by 16 sheet
      g.setColor(Color.WHITE);
      g.setStroke(new BasicStroke(1.35F, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
      switch (name) {
         case "check" -> { heavy(g); path(g, 3, 8.6, 6.6, 12, 13, 4.6); }
         case "close" -> { path(g, 4, 4, 12, 12); path(g, 12, 4, 4, 12); }
         case "left" -> path(g, 10, 3.5, 5.5, 8, 10, 12.5);
         case "right" -> path(g, 6, 3.5, 10.5, 8, 6, 12.5);
         case "up" -> path(g, 3.5, 10, 8, 5.5, 12.5, 10);
         case "down" -> path(g, 3.5, 6, 8, 10.5, 12.5, 6);
         case "lock" -> {
            g.fill(new RoundRectangle2D.Double(3.2, 7, 9.6, 7, 1.6, 1.6));
            g.draw(new Arc2D.Double(5, 2.2, 6, 7, 0, 180, Arc2D.OPEN)); path(g, 5, 5.7, 5, 7.4); path(g, 11, 5.7, 11, 7.4);
            hole(g, new Ellipse2D.Double(7, 9, 2, 2)); hole(g, new Rectangle2D.Double(7.5, 10, 1, 2.2));
         }
         case "gift" -> {
            g.draw(new RoundRectangle2D.Double(2, 5.4, 12, 3, 0.8, 0.8)); g.draw(new RoundRectangle2D.Double(3, 8.4, 10, 5.4, 0.8, 0.8)); path(g, 8, 5.6, 8, 13.6);
            g.draw(new Ellipse2D.Double(4, 2, 3.9, 3.2)); g.draw(new Ellipse2D.Double(8.1, 2, 3.9, 3.2));
         }
         case "pin" -> { path(g, 5.4, 2.4, 10.6, 2.4); path(g, 6.4, 2.6, 6.0, 7, 4, 9.6, 12, 9.6, 10, 7, 9.6, 2.6); path(g, 8, 9.8, 8, 14); }
         case "keys" -> {
            g.draw(new RoundRectangle2D.Double(1.4, 4, 13.2, 8.4, 1.6, 1.6));
            for (double x = 3.9; x < 13; x += 2.7) { path(g, x, 6.6, x + 0.1, 6.6); }
            path(g, 5, 9.8, 11, 9.8);
         }
         case "pencil" -> { path(g, 2.8, 13.2, 3.6, 10, 11, 2.6, 13.4, 5, 6, 12.4, 2.8, 13.2); path(g, 9.2, 4.4, 11.6, 6.8); }
         case "person" -> { g.draw(new Ellipse2D.Double(5.2, 2.2, 5.6, 5.6)); g.draw(new Arc2D.Double(2.6, 9.6, 10.8, 9, 0, 180, Arc2D.OPEN)); path(g, 2.6, 14, 13.4, 14); }
         case "link" -> {
            AffineTransform t = g.getTransform(); g.rotate(-Math.PI / 4, 8, 8);
            g.draw(new RoundRectangle2D.Double(1.2, 5.8, 7.4, 4.4, 4.4, 4.4)); g.draw(new RoundRectangle2D.Double(7.4, 5.8, 7.4, 4.4, 4.4, 4.4)); g.setTransform(t);
         }
         case "hidden" -> { g.draw(new Arc2D.Double(1.5, 3.2, 13, 13, 35, 110, Arc2D.OPEN)); g.draw(new Arc2D.Double(1.5, -0.2, 13, 13, 215, 110, Arc2D.OPEN)); g.fill(new Ellipse2D.Double(6.2, 6.2, 3.6, 3.6)); path(g, 3, 13.4, 13, 2.6); }
         case "list" -> { for (double y = 4; y < 13; y += 4) { path(g, 2.6, y, 2.7, y); path(g, 5.6, y, 13.4, y); } }
         case "gear" -> {
            g.draw(new Ellipse2D.Double(5.9, 5.9, 4.2, 4.2)); g.draw(new Ellipse2D.Double(3.5, 3.5, 9, 9));
            for (int i = 0; i < 8; i++) { double a = Math.PI * i / 4; path(g, 8 + 4.7 * Math.cos(a), 8 + 4.7 * Math.sin(a), 8 + 6.3 * Math.cos(a), 8 + 6.3 * Math.sin(a)); }
         }
         case "undo" -> { path(g, 6, 2.6, 2.8, 5.8, 6, 9); path(g, 3, 5.8, 9.6, 5.8); g.draw(new Arc2D.Double(6, 5.8, 7.2, 7.2, 90, -180, Arc2D.OPEN)); path(g, 9.6, 13, 5.6, 13); }
         case "redo" -> { path(g, 10, 2.6, 13.2, 5.8, 10, 9); path(g, 13, 5.8, 6.4, 5.8); g.draw(new Arc2D.Double(2.8, 5.8, 7.2, 7.2, 90, 180, Arc2D.OPEN)); path(g, 6.4, 13, 10.4, 13); }
         default -> throw new IllegalArgumentException(name);
      }
      g.dispose();
      // averaged down four to one, the white kept white where it is see-through, so the edges take a tint cleanly
      BufferedImage img = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
      for (int y = 0; y < n; y++) {
         for (int x = 0; x < n; x++) {
            int a = 0;
            for (int i = 0; i < 16; i++) a += big.getRGB(x * 4 + i % 4, y * 4 + i / 4) >>> 24;
            img.setRGB(x, y, (a / 16) << 24 | 0xFFFFFF);
         }
      }
      write("glyph_" + name, img);
   }

   static void heavy(Graphics2D g) {
      g.setStroke(new BasicStroke(2.1F, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
   }

   static void hole(Graphics2D g, Shape s) {
      g.setComposite(java.awt.AlphaComposite.Clear);
      g.fill(s);
      g.setComposite(java.awt.AlphaComposite.SrcOver);
   }

   static void path(Graphics2D g, double... p) {
      Path2D l = new Path2D.Double();
      l.moveTo(p[0], p[1]);
      for (int i = 2; i < p.length; i += 2) l.lineTo(p[i], p[i + 1]);
      g.draw(l);
   }

   static void write(String name, BufferedImage img) throws Exception {
      OUT.mkdirs();
      ImageIO.write(img, "png", new File(OUT, name + ".png"));
      Files.writeString(new File(OUT, name + ".png.mcmeta").toPath(), "{\n  \"texture\": {\n    \"blur\": true" + (name.equals("line") ? "" : ",\n    \"clamp\": true") + "\n  }\n}\n");
   }
}
