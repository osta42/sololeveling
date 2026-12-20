import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Draws the System's skill particles (owner's quiz, 2026-12-20) into assets/solo_leveling/textures/particle/ and writes
 * their particle definitions. All white with soft alpha, so the game tints each one with the skill's colour. Every
 * stroke is a distance field: a crisp anti-aliased core and a faint glow round it.
 *
 * Run from the repo root: java tools/GenParticles.java
 */
public class GenParticles {
   static final Path ASSETS = Path.of("src/main/resources/assets/solo_leveling");

   /** A stroke: a segment, or a circle arc (a0..a1 in radians) with optional dashes. */
   record Stroke(boolean arc, double x0, double y0, double x1, double y1, double r, double a0, double a1, int dashes, double width) {
      static Stroke line(double x0, double y0, double x1, double y1, double width) {
         return new Stroke(false, x0, y0, x1, y1, 0, 0, 0, 0, width);
      }

      static Stroke circle(double cx, double cy, double r, double width) {
         return new Stroke(true, cx, cy, 0, 0, r, 0, Math.PI * 2, 0, width);
      }

      static Stroke dashed(double cx, double cy, double r, int dashes, double width) {
         return new Stroke(true, cx, cy, 0, 0, r, 0, Math.PI * 2, dashes, width);
      }

      double distance(double px, double py) {
         if (!this.arc) {
            double dx = this.x1 - this.x0, dy = this.y1 - this.y0;
            double t = Math.max(0, Math.min(1, ((px - this.x0) * dx + (py - this.y0) * dy) / (dx * dx + dy * dy + 1e-9)));
            return Math.hypot(px - (this.x0 + t * dx), py - (this.y0 + t * dy));
         }
         double ax = px - this.x0, ay = py - this.y0;
         if (this.dashes > 0) {
            double a = Math.atan2(ay, ax) + Math.PI;
            double step = Math.PI * 2 / this.dashes;
            double into = (a % step) / step;
            if (into > 0.62) {
               // in a gap: distance to the nearer dash end
               double end0 = a - (into - 0.62) * step, end1 = a + (1 - into) * step;
               double e = Math.abs(a - end0) < Math.abs(end1 - a) ? end0 : end1;
               e -= Math.PI;
               return Math.hypot(px - (this.x0 + Math.cos(e) * this.r), py - (this.y0 + Math.sin(e) * this.r));
            }
         }
         return Math.abs(Math.hypot(ax, ay) - this.r);
      }
   }

   /** Original System glyphs on a [-1, 1] box: (x0, y0, x1, y1) per stroke. */
   static final double[][][] GLYPHS = {
      {{0, -1, 0, 1}, {-0.6, -0.5, 0.6, -0.5}, {-0.6, 0.3, 0, 0.9}},
      {{-0.6, -1, 0.6, -1}, {0.6, -1, -0.2, 0}, {-0.2, 0, 0.6, 1}, {-0.6, 0.2, -0.6, 1}},
      {{-0.7, -0.6, 0, -1}, {0, -1, 0.7, -0.6}, {0, -1, 0, 1}, {-0.4, 0.4, 0.4, 0.4}},
      {{-0.6, -1, 0.6, -1}, {0, -1, 0, 1}, {-0.6, 1, 0.6, 1}, {0.6, -1, 0.6, -0.2}},
      {{-0.6, -0.6, 0.6, 0.6}, {0.6, -0.6, -0.6, 0.6}, {0, -1, 0, -0.6}, {0, 0.6, 0, 1}},
      {{0, -1, 0, 1}, {-0.6, -0.2, 0, -0.8}, {0.6, -0.2, 0, -0.8}, {-0.6, 0.6, 0.6, 0.6}}
   };

   static void glyph(List<Stroke> out, int which, double cx, double cy, double size, double turn, double width) {
      double c = Math.cos(turn), s = Math.sin(turn);
      for (double[] g : GLYPHS[which]) {
         out.add(Stroke.line(cx + (g[0] * c - g[1] * s) * size, cy + (g[0] * s + g[1] * c) * size,
            cx + (g[2] * c - g[3] * s) * size, cy + (g[2] * s + g[3] * c) * size, width));
      }
   }

   /** Paints strokes: alpha 1 at the core, an anti-aliased edge, and a soft glow out to {@code glow} pixels. */
   static BufferedImage paint(int size, List<Stroke> strokes, double glow, double glowAlpha) {
      BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
      for (int y = 0; y < size; y++) {
         for (int x = 0; x < size; x++) {
            double px = x + 0.5, py = y + 0.5;
            double a = 0;
            for (Stroke st : strokes) {
               double d = st.distance(px, py) - st.width() * 0.5;
               double core = Math.max(0, Math.min(1, 0.5 - d));
               double halo = d > 0 ? glowAlpha * Math.exp(-(d * d) / (2 * glow * glow)) : glowAlpha;
               a = Math.max(a, Math.max(core, halo));
            }
            // fade to nothing at the very edge so no square shows
            double ex = Math.min(px, size - px), ey = Math.min(py, size - py);
            a *= Math.min(1, Math.min(ex, ey) / 1.5);
            img.setRGB(x, y, ((int)Math.round(a * 255) << 24) | 0xFFFFFF);
         }
      }
      return img;
   }

   static BufferedImage shard() {
      // a slim lozenge of light, brightest down its spine
      BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
      for (int y = 0; y < 16; y++) {
         for (int x = 0; x < 16; x++) {
            double u = Math.abs(x + 0.5 - 8) / 2.6, v = Math.abs(y + 0.5 - 8) / 7.2;
            double d = u + v;
            double a = d < 1 ? Math.min(1, (1 - d) * 2.2) : 0;
            a = Math.max(a, 0.28 * Math.exp(-Math.pow(Math.hypot((x + 0.5 - 8) / 3.0, (y + 0.5 - 8) / 6.5), 2) * 1.5));
            img.setRGB(x, y, ((int)Math.round(Math.min(1, a) * 255) << 24) | 0xFFFFFF);
         }
      }
      return img;
   }

   static BufferedImage mote() {
      BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
      for (int y = 0; y < 16; y++) {
         for (int x = 0; x < 16; x++) {
            double r = Math.hypot(x + 0.5 - 8, y + 0.5 - 8);
            double a = Math.max(Math.max(0, Math.min(1, 2.2 - r)), 0.55 * Math.exp(-r * r / 14.0));
            img.setRGB(x, y, ((int)Math.round(a * 255) << 24) | 0xFFFFFF);
         }
      }
      return img;
   }

   static BufferedImage ring() {
      List<Stroke> s = new ArrayList<>();
      s.add(Stroke.circle(32, 32, 27, 2.4));
      s.add(Stroke.dashed(32, 32, 22, 16, 1.0));
      return paint(64, s, 2.6, 0.35);
   }

   static BufferedImage slash() {
      // a crescent: the space between two offset circles, tapering to points
      BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
      for (int y = 0; y < 64; y++) {
         for (int x = 0; x < 64; x++) {
            double px = x + 0.5, py = y + 0.5;
            double outer = 27 - Math.hypot(px - 32, py - 32);
            double inner = Math.hypot(px - 38, py - 32) - 24;
            double d = Math.min(outer, inner);
            double a = Math.max(0, Math.min(1, d + 0.5));
            if (d < 0) {
               a = Math.max(a, 0.3 * Math.exp(-(d * d) / 8.0));
            }
            // the blade's edge is brighter than its trailing side
            double lead = Math.max(0, Math.min(1, (40 - px) / 30.0));
            a *= 0.35 + 0.65 * lead;
            img.setRGB(x, y, ((int)Math.round(a * 255) << 24) | 0xFFFFFF);
         }
      }
      return img;
   }

   static BufferedImage rune(boolean grand) {
      int size = grand ? 256 : 128;
      double c = size / 2.0, k = size / 128.0;
      List<Stroke> s = new ArrayList<>();
      s.add(Stroke.circle(c, c, 60 * k, 2.2 * k));
      s.add(Stroke.circle(c, c, 54 * k, 1.0 * k));
      // ticks between the outer rings, longer every 30 degrees
      for (int i = 0; i < 36; i++) {
         double a = Math.PI * 2 * i / 36;
         double r0 = (i % 3 == 0 ? 54 : 56) * k, r1 = 60 * k;
         s.add(Stroke.line(c + Math.cos(a) * r0, c + Math.sin(a) * r0, c + Math.cos(a) * r1, c + Math.sin(a) * r1, 0.9 * k));
      }
      s.add(Stroke.circle(c, c, 40 * k, 1.5 * k));
      // six glyphs in the band between the inner and outer rings, upright to the centre
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6 - Math.PI / 2;
         glyph(s, i, c + Math.cos(a) * 47 * k, c + Math.sin(a) * 47 * k, 4.2 * k, a + Math.PI / 2, 1.1 * k);
      }
      // two crossed triangles inside the inner ring
      for (int t = 0; t < 2; t++) {
         for (int i = 0; i < 3; i++) {
            double a0 = Math.PI * 2 * i / 3 - Math.PI / 2 + t * Math.PI / 3;
            double a1 = Math.PI * 2 * (i + 1) / 3 - Math.PI / 2 + t * Math.PI / 3;
            s.add(Stroke.line(c + Math.cos(a0) * 40 * k, c + Math.sin(a0) * 40 * k, c + Math.cos(a1) * 40 * k, c + Math.sin(a1) * 40 * k, 1.1 * k));
         }
      }
      s.add(Stroke.circle(c, c, 20 * k, 1.0 * k));
      s.add(Stroke.circle(c, c, 7 * k, 1.6 * k));
      if (grand) {
         // the grand circle: a dashed outer ring and twelve more glyphs between it and the main ring
         s.add(Stroke.dashed(c, c, 118, 48, 1.4));
         s.add(Stroke.circle(c, c, 100, 1.0));
         for (int i = 0; i < 12; i++) {
            double a = Math.PI * 2 * (i + 0.5) / 12 - Math.PI / 2;
            glyph(s, (i * 5) % 6, c + Math.cos(a) * 109, c + Math.sin(a) * 109, 4.0, a + Math.PI / 2, 1.3);
         }
         for (int i = 0; i < 12; i++) {
            double a = Math.PI * 2 * i / 12 - Math.PI / 2;
            s.add(Stroke.line(c + Math.cos(a) * 100, c + Math.sin(a) * 100, c + Math.cos(a) * 117, c + Math.sin(a) * 117, 1.2));
         }
      }
      return paint(size, s, 2.2 * k, 0.28);
   }

   /** A column of light: a bright core, a soft glow either side, thin bands drifting up, fading out at the top. */
   static BufferedImage pillar() {
      BufferedImage img = new BufferedImage(32, 128, BufferedImage.TYPE_INT_ARGB);
      for (int y = 0; y < 128; y++) {
         double up = 1.0 - (y + 0.5) / 128.0;
         double fade = Math.pow(1.0 - up, 0.8) * Math.min(1.0, (128 - y) / 6.0);
         double band = 0.85 + 0.15 * Math.sin(up * 40.0);
         for (int x = 0; x < 32; x++) {
            double d = Math.abs(x + 0.5 - 16) / 16.0;
            double core = Math.exp(-d * d * 60.0);
            double glow = Math.exp(-d * d * 6.0) * 0.55;
            double edge = Math.min(1.0, (16 - Math.abs(x + 0.5 - 16)) / 2.0);
            double a = Math.min(1.0, (core + glow) * band) * fade * edge;
            img.setRGB(x, y, ((int)Math.round(Math.max(0, a) * 255) << 24) | 0xFFFFFF);
         }
      }
      return img;
   }

   static BufferedImage glyphImage(int which) {
      List<Stroke> s = new ArrayList<>();
      glyph(s, which, 8, 8, 5.2, 0, 1.3);
      return paint(16, s, 1.4, 0.4);
   }

   static void write(String name, BufferedImage img) throws Exception {
      File f = ASSETS.resolve("textures/particle/" + name + ".png").toFile();
      f.getParentFile().mkdirs();
      ImageIO.write(img, "png", f);
   }

   static void particle(String name, String... textures) throws Exception {
      StringBuilder sb = new StringBuilder("{\n  \"textures\": [");
      for (int i = 0; i < textures.length; i++) {
         sb.append(i == 0 ? "" : ", ").append("\"solo_leveling:").append(textures[i]).append('"');
      }
      sb.append("]\n}\n");
      Path p = ASSETS.resolve("particles/" + name + ".json");
      Files.createDirectories(p.getParent());
      Files.writeString(p, sb.toString());
   }

   public static void main(String[] args) throws Exception {
      write("shard", shard());
      write("mote", mote());
      write("ring", ring());
      write("slash", slash());
      write("rune_circle", rune(false));
      write("grand_rune_circle", rune(true));
      write("pillar", pillar());
      String[] glyphs = new String[GLYPHS.length];
      for (int i = 0; i < GLYPHS.length; i++) {
         glyphs[i] = "glyph_" + i;
         write(glyphs[i], glyphImage(i));
      }
      particle("shard", "shard");
      particle("mote", "mote");
      particle("ring", "ring");
      particle("slash", "slash");
      particle("rune_circle", "rune_circle");
      particle("grand_rune_circle", "grand_rune_circle");
      particle("pillar", "pillar");
      particle("grand_pillar", "pillar");
      particle("glyph", glyphs);
      System.out.println("particles drawn");
   }
}
