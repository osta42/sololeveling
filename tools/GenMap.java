import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Draws docs/hollow-crown-map.svg: the concept map of the centre region and a west-to-east height profile.
 * Run: java tools/GenMap.java docs/hollow-crown-map.svg
 * It is a planning picture only; the mod's terrain is not generated from it.
 */
public class GenMap {
   static final StringBuilder S = new StringBuilder();
   static final double CX = 500, CY = 500, PX = 440.0 / 3000.0;
   static final String INK = "#3b3326", HALO = "#f6f2e8";

   static String f(double v) {
      return String.format(Locale.ROOT, "%.1f", v);
   }

   /** A point on the map: r blocks from the centre, deg clockwise from north. */
   static double[] pt(double r, double deg) {
      double a = Math.toRadians(deg);
      return new double[] {CX + r * PX * Math.sin(a), CY - r * PX * Math.cos(a)};
   }

   static double wob(double deg, double seed, double amp) {
      double a = Math.toRadians(deg);
      return amp * (0.5 * Math.sin(3 * a + seed) + 0.3 * Math.sin(7 * a + seed * 2.1) + 0.2 * Math.sin(13 * a + seed * 3.7));
   }

   static double outer(double deg) {
      return 1470 + wob(deg, 1.0, 170) + 90 * Math.sin(2 * Math.toRadians(deg) + 0.6);
   }

   static double inner(double deg) {
      return 800 + wob(deg, 2.0, 120) + 70 * Math.sin(2 * Math.toRadians(deg) + 2.0);
   }

   /** The wavering line between two regions: its bearing at r blocks from the centre. */
   static double bnd(double base, double r) {
      return base + 9 * Math.sin(r / 150.0 + base * 0.05);
   }

   static void sector(double a0, double a1, String fill) {
      StringBuilder d = new StringBuilder();
      double s0 = bnd(a0, 1500), s1 = bnd(a1, 1500), e0 = bnd(a0, 800), e1 = bnd(a1, 800);
      for (double a = s0; a < s1; a += 2) {
         double[] p = pt(outer(a), a);
         d.append(d.length() == 0 ? "M" : "L").append(f(p[0])).append(' ').append(f(p[1]));
      }
      for (int i = 0; i <= 14; i++) {
         double t = i / 14.0, r = 1500 + (800 - 1500) * t, a = bnd(a1, r);
         double[] p = pt(outer(s1) + (inner(e1) - outer(s1)) * t, a);
         d.append('L').append(f(p[0])).append(' ').append(f(p[1]));
      }
      for (double a = e1; a > e0; a -= 2) {
         double[] p = pt(inner(a), a);
         d.append('L').append(f(p[0])).append(' ').append(f(p[1]));
      }
      for (int i = 0; i <= 14; i++) {
         double t = i / 14.0, r = 800 + (1500 - 800) * t, a = bnd(a0, r);
         double[] p = pt(inner(e0) + (outer(s0) - inner(e0)) * t, a);
         d.append('L').append(f(p[0])).append(' ').append(f(p[1]));
      }
      S.append("<path d=\"").append(d).append("Z\" fill=\"").append(fill).append("\"/>\n");
   }

   static String smooth(List<double[]> p) {
      StringBuilder d = new StringBuilder("M" + f(p.get(0)[0]) + " " + f(p.get(0)[1]));
      for (int i = 1; i < p.size() - 1; i++) {
         double mx = (p.get(i)[0] + p.get(i + 1)[0]) / 2, my = (p.get(i)[1] + p.get(i + 1)[1]) / 2;
         d.append(" Q").append(f(p.get(i)[0])).append(' ').append(f(p.get(i)[1])).append(' ').append(f(mx)).append(' ').append(f(my));
      }
      double[] e = p.get(p.size() - 1);
      d.append(" L").append(f(e[0])).append(' ').append(f(e[1]));
      return d.toString();
   }

   static List<double[]> polar(double... rd) {
      List<double[]> l = new ArrayList<>();
      for (int i = 0; i < rd.length; i += 2) {
         l.add(pt(rd[i], rd[i + 1]));
      }
      return l;
   }

   static void line(String d, String stroke, double w, String extra) {
      S.append("<path d=\"").append(d).append("\" fill=\"none\" stroke=\"").append(stroke).append("\" stroke-width=\"").append(f(w))
         .append("\" stroke-linecap=\"round\" stroke-linejoin=\"round\" ").append(extra).append("/>\n");
   }

   static void text(double x, double y, String s, int size, String anchor, int weight, String fill) {
      S.append("<text x=\"").append(f(x)).append("\" y=\"").append(f(y)).append("\" font-size=\"").append(size).append("\" text-anchor=\"").append(anchor)
         .append("\" font-weight=\"").append(weight).append("\" fill=\"").append(fill).append("\" stroke=\"").append(HALO)
         .append("\" stroke-width=\"3.2\" paint-order=\"stroke\" stroke-linejoin=\"round\">").append(s).append("</text>\n");
   }

   static void camp(double r, double deg, boolean edge) {
      double[] p = pt(r, deg);
      S.append("<circle cx=\"").append(f(p[0])).append("\" cy=\"").append(f(p[1])).append("\" r=\"").append(edge ? "5.2" : "3.6").append("\" fill=\"")
         .append(edge ? "#f2b632" : "#fffaf0").append("\" stroke=\"").append(INK).append("\" stroke-width=\"1.5\"/>\n");
   }

   /** One of the four routes, measured from its own bearing: the bends are offsets in degrees. */
   static List<double[]> route(double bearing) {
      return polar(2930, bearing, 2300, bearing - 2, 1800, bearing + 2, 1560, bearing, 1380, bearing + 6, 1220, bearing - 5, 1060, bearing + 5,
         900, bearing - 3, 770, bearing, 550, bearing + 2, 300, bearing);
   }

   public static void main(String[] args) throws Exception {
      S.append("<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 1000 1500\" font-family=\"Segoe UI, Helvetica, Arial, sans-serif\">\n");
      S.append("<defs><radialGradient id=\"gw\" cx=\"50%\" cy=\"50%\" r=\"50%\"><stop offset=\"0\" stop-color=\"#908f8b\"/><stop offset=\"0.87\" stop-color=\"#908f8b\"/>"
         + "<stop offset=\"1\" stop-color=\"#908f8b\" stop-opacity=\"0\"/></radialGradient></defs>\n");
      S.append("<rect width=\"1000\" height=\"1500\" fill=\"#f6f2e8\"/>\n");
      // the seed's world
      S.append("<rect x=\"10\" y=\"10\" width=\"980\" height=\"980\" rx=\"6\" fill=\"#c6d1b2\"/>\n");
      S.append("<path d=\"M10 150 Q120 120 150 10 L10 10Z\" fill=\"#a9bb93\"/><path d=\"M990 180 Q900 150 860 10 L990 10Z\" fill=\"#b4c49d\"/>"
         + "<path d=\"M10 830 Q90 880 130 990 L10 990Z\" fill=\"#d8d2a6\"/>\n");
      S.append("<path d=\"M990 800 Q925 835 900 900 Q880 955 835 990 L990 990Z\" fill=\"#7fa9c4\"/>\n");
      // Greywaste, fading into the seed's terrain
      double gr = 3400 * PX;
      S.append("<circle cx=\"500\" cy=\"500\" r=\"").append(f(gr)).append("\" fill=\"url(#gw)\"/>\n");
      Random rnd = new Random(11);
      for (int i = 0; i < 150; i++) {
         double[] p = pt(1650 + rnd.nextDouble() * 1250, rnd.nextDouble() * 360);
         S.append("<path d=\"M").append(f(p[0])).append(' ').append(f(p[1])).append("v-4m-1.6 1.6l1.6 1.2l1.6-1.6\" stroke=\"#5f5d59\" stroke-width=\"0.8\" fill=\"none\"/>\n");
      }
      // valley floor
      StringBuilder v = new StringBuilder();
      for (double a = 0; a < 360; a += 2) {
         double[] p = pt(inner(a) + 40, a);
         v.append(v.length() == 0 ? "M" : "L").append(f(p[0])).append(' ').append(f(p[1]));
      }
      S.append("<path d=\"").append(v).append("Z\" fill=\"#dcae52\"/>\n");
      rnd = new Random(5);
      for (int i = 0; i < 110; i++) {
         double[] p = pt(330 + rnd.nextDouble() * 430, rnd.nextDouble() * 360);
         S.append("<circle cx=\"").append(f(p[0])).append("\" cy=\"").append(f(p[1])).append("\" r=\"1.7\" fill=\"").append(i % 3 == 0 ? "#b8742a" : "#c98f33").append("\"/>\n");
      }
      // the horseshoe: three regions and the two shoulders of the Royal Pass
      sector(-45, 45, "#c3d2db");
      sector(45, 135, "#7d5244");
      sector(135, 225, "#5d7a50");
      sector(225, 315, "#8a857e");
      // the Royal Pass floor, winding west to east
      List<double[]> pass = polar(1640, 270, 1380, 276, 1220, 265, 1060, 275, 900, 267, 740, 270);
      line(smooth(pass), "#cdbb86", 16, "");
      // peaks, each region with its own silhouette
      rnd = new Random(7);
      List<double[]> peaks = new ArrayList<>();
      for (int i = 0; i < 300; i++) {
         double deg = rnd.nextDouble() * 360 - 45;
         double lo = inner(deg) + 70, hi = outer(deg) - 60;
         double r = lo + rnd.nextDouble() * (hi - lo);
         double[] p = pt(r, deg);
         int kind = deg < bnd(-45, r) ? 3 : deg < bnd(45, r) ? 0 : deg < bnd(135, r) ? 1 : deg < bnd(225, r) ? 2 : 3;
         if (kind == 3 && Math.abs(deg - 270) < 9) {
            continue;
         }
         double off = 99;
         for (double b : new double[] {-45, 45, 135, 225, 315}) {
            off = Math.min(off, Math.abs(deg - bnd(b, r)));
         }
         if (off < 4.5) {
            continue;
         }
         peaks.add(new double[] {p[0], p[1], kind});
      }
      peaks.sort((a, b) -> Double.compare(a[1], b[1]));
      for (double[] p : peaks) {
         String x = f(p[0]), y = f(p[1]);
         switch ((int)p[2]) {
            case 0 -> S.append("<path d=\"M").append(x).append(' ').append(y).append("m-4 5l4-14l4 14z\" fill=\"#f3f7f9\" stroke=\"#647d8c\" stroke-width=\"0.9\"/>\n");
            case 1 -> S.append("<path d=\"M").append(x).append(' ').append(y).append("m-7 4l2.5-8h9l2.5 8z\" fill=\"#a86c5b\" stroke=\"#472821\" stroke-width=\"0.9\"/>\n");
            case 2 -> S.append("<path d=\"M").append(x).append(' ').append(y).append("m-6 3a6 6 0 0 1 12 0z\" fill=\"#83a56f\" stroke=\"#34502c\" stroke-width=\"0.9\"/>\n");
            default -> S.append("<path d=\"M").append(x).append(' ').append(y).append("m-5 4l5-11l5 11z\" fill=\"#b1aba2\" stroke=\"#56514b\" stroke-width=\"0.9\"/>\n");
         }
      }
      // water: the main river from Verdant, meltwater from Frost, none from Ember
      String water = "#4f8db5";
      line(smooth(polar(1080, 172, 880, 182, 700, 196, 470, 206)), water, 2.4, "");
      line(smooth(polar(980, 150, 780, 138, 590, 122)), water, 1.8, "");
      line(smooth(polar(1050, 18, 850, 28, 680, 20, 530, 24)), water, 1.8, "");
      line(smooth(polar(470, 206, 520, 235, 430, 252)), water, 1.6, "");
      double[][] lakes = {{470, 206, 15, 9}, {590, 122, 12, 7}, {530, 24, 11, 7}, {430, 252, 10, 6}, {610, 305, 12, 7}};
      for (double[] l : lakes) {
         double[] p = pt(l[0], l[1]);
         S.append("<ellipse cx=\"").append(f(p[0])).append("\" cy=\"").append(f(p[1])).append("\" rx=\"").append(f(l[2])).append("\" ry=\"").append(f(l[3]))
            .append("\" fill=\"#6ba4c8\" stroke=\"#3f7396\" stroke-width=\"1\"/>\n");
      }
      // the four routes: the Royal Pass road and three trails
      List<double[]> west = polar(2930, 270, 2300, 268, 1800, 272, 1640, 270, 1380, 276, 1220, 265, 1060, 275, 900, 267, 740, 270, 550, 272, 300, 270);
      line(smooth(west), INK, 4.6, "");
      line(smooth(west), "#fff3cf", 2.6, "");
      for (double b : new double[] {0, 90, 180}) {
         line(smooth(route(b)), INK, 3.4, "");
         line(smooth(route(b)), "#fff3cf", 1.6, "stroke-dasharray=\"5 4\"");
      }
      // palace grounds, wall, gates and the Spire
      double pr = 300 * PX;
      S.append("<circle cx=\"500\" cy=\"500\" r=\"").append(f(pr)).append("\" fill=\"#efe2b4\" stroke=\"").append(INK).append("\" stroke-width=\"4\"/>\n");
      S.append("<circle cx=\"500\" cy=\"500\" r=\"").append(f(pr)).append("\" fill=\"none\" stroke=\"#fffaf0\" stroke-width=\"2.2\"/>\n");
      for (double b : new double[] {0, 90, 180, 270}) {
         double[] p = pt(300, b);
         S.append("<rect x=\"").append(f(p[0] - 3.5)).append("\" y=\"").append(f(p[1] - 3.5)).append("\" width=\"7\" height=\"7\" fill=\"#c9962b\" stroke=\"").append(INK).append("\" stroke-width=\"1\"/>\n");
      }
      S.append("<circle cx=\"500\" cy=\"500\" r=\"").append(f(70 * PX)).append("\" fill=\"#ffffff\" stroke=\"#c9962b\" stroke-width=\"2.4\"/>\n");
      S.append("<circle cx=\"500\" cy=\"500\" r=\"2.6\" fill=\"#c9962b\"/>\n");
      // fog wall at the outer edge
      S.append("<circle cx=\"500\" cy=\"500\" r=\"440\" fill=\"none\" stroke=\"#ffffff\" stroke-opacity=\"0.8\" stroke-width=\"7\"/>\n");
      S.append("<circle cx=\"500\" cy=\"500\" r=\"440\" fill=\"none\" stroke=\"#6b6a66\" stroke-width=\"1\" stroke-dasharray=\"3 5\"/>\n");
      // camps: eight on the edge, then four along each route and one at each palace gate
      for (double b : new double[] {0, 90, 180, 270}) {
         for (double r : new double[] {2250, 1560, 1140, 760}) {
            camp(r, b, false);
         }
         camp(345, b, false);
      }
      for (int i = 0; i < 8; i++) {
         camp(2930, i * 45, true);
      }
      // labels
      text(500, 487, "The Spire", 11, "middle", 700, INK);
      text(500, 523, "palace", 10, "middle", 400, INK);
      text(pt(560, 322)[0], pt(560, 322)[1], "Valley", 15, "middle", 600, "#6b4a12");
      text(pt(1170, -22)[0], pt(1170, -22)[1], "Frost", 17, "middle", 700, "#2f4a5a");
      text(pt(1170, 68)[0], pt(1170, 68)[1], "Ember", 17, "middle", 700, "#4a2219");
      text(pt(1180, 150)[0], pt(1180, 150)[1], "Verdant", 17, "middle", 700, "#27401f");
      text(pt(1330, 290)[0], pt(1330, 290)[1] - 4, "Royal Pass", 15, "middle", 700, INK);
      text(pt(2300, 315)[0], pt(2300, 315)[1], "Greywaste", 17, "middle", 600, "#3f3e3b");
      text(pt(2300, 135)[0], pt(2300, 135)[1], "Greywaste", 17, "middle", 600, "#3f3e3b");
      text(pt(3070, 22)[0] + 4, pt(3070, 22)[1] + 2, "fog wall, lifts at level 85", 11, "start", 400, INK);
      text(26, 38, "the seed's own world", 12, "start", 400, "#4a5a3a");
      text(972, 978, "sea cleared back from the edge", 11, "end", 400, "#2f5670");
      // north arrow and scale
      S.append("<path d=\"M950 62l-7 18h14z\" fill=\"").append(INK).append("\"/>\n");
      text(950, 52, "N", 13, "middle", 700, INK);
      S.append("<path d=\"M32 962h").append(f(1000 * PX)).append("m0-5v10M32 957v10\" stroke=\"").append(INK).append("\" stroke-width=\"1.6\" fill=\"none\"/>\n");
      text(32 + 500 * PX, 953, "1,000 blocks", 11, "middle", 400, INK);

      // legend
      text(30, 1024, "Hollow Crown: concept map", 18, "start", 700, INK);
      text(30, 1044, "Placeholder names. Shapes are indicative; the terrain is built by the mod, the same in every seed.", 12, "start", 400, "#5b5140");
      double lx = 30, ly = 1068;
      S.append("<path d=\"M").append(f(lx)).append(' ').append(f(ly)).append("h34\" stroke=\"").append(INK).append("\" stroke-width=\"4.6\"/><path d=\"M").append(f(lx)).append(' ').append(f(ly))
         .append("h34\" stroke=\"#fff3cf\" stroke-width=\"2.6\"/>\n");
      text(lx + 42, ly + 4, "Royal Pass road", 12, "start", 400, INK);
      lx = 190;
      S.append("<path d=\"M").append(f(lx)).append(' ').append(f(ly)).append("h34\" stroke=\"").append(INK).append("\" stroke-width=\"3.4\"/><path d=\"M").append(f(lx)).append(' ').append(f(ly))
         .append("h34\" stroke=\"#fff3cf\" stroke-width=\"1.6\" stroke-dasharray=\"5 4\"/>\n");
      text(lx + 42, ly + 4, "hard trail", 12, "start", 400, INK);
      lx = 320;
      S.append("<circle cx=\"").append(f(lx + 6)).append("\" cy=\"").append(f(ly)).append("\" r=\"5.2\" fill=\"#f2b632\" stroke=\"").append(INK).append("\" stroke-width=\"1.5\"/>\n");
      text(lx + 18, ly + 4, "edge camp (8)", 12, "start", 400, INK);
      lx = 450;
      S.append("<circle cx=\"").append(f(lx + 6)).append("\" cy=\"").append(f(ly)).append("\" r=\"3.6\" fill=\"#fffaf0\" stroke=\"").append(INK).append("\" stroke-width=\"1.5\"/>\n");
      text(lx + 18, ly + 4, "camp (20)", 12, "start", 400, INK);
      lx = 560;
      S.append("<rect x=\"").append(f(lx)).append("\" y=\"").append(f(ly - 4)).append("\" width=\"8\" height=\"8\" fill=\"#c9962b\" stroke=\"").append(INK).append("\" stroke-width=\"1\"/>\n");
      text(lx + 16, ly + 4, "palace gate, level 100", 12, "start", 400, INK);
      lx = 740;
      S.append("<ellipse cx=\"").append(f(lx + 9)).append("\" cy=\"").append(f(ly)).append("\" rx=\"9\" ry=\"5\" fill=\"#6ba4c8\" stroke=\"#3f7396\"/>\n");
      text(lx + 26, ly + 4, "lake", 12, "start", 400, INK);

      profile();
      S.append("</svg>\n");
      Files.writeString(Path.of(args[0]), S.toString());
   }

   static double X(double x) {
      return 60 + (x + 3300) * (880.0 / 6600.0);
   }

   static double Y(double y) {
      return 1440 - (y + 64) * (300.0 / 800.0);
   }

   static String poly(double... xy) {
      StringBuilder d = new StringBuilder();
      for (int i = 0; i < xy.length; i += 2) {
         d.append(i == 0 ? "M" : "L").append(f(X(xy[i]))).append(' ').append(f(Y(xy[i + 1])));
      }
      return d.toString();
   }

   static void profile() {
      text(30, 1112, "Height profile, west to east through the Spire", 18, "start", 700, INK);
      text(30, 1130, "Heights are stretched about 2.8 times so they can be read.", 12, "start", 400, "#5b5140");
      S.append("<rect x=\"60\" y=\"").append(f(Y(736))).append("\" width=\"880\" height=\"").append(f(Y(-64) - Y(736))).append("\" fill=\"#e9eef2\"/>\n");
      // the shoulders of the Royal Pass, seen behind the pass floor
      S.append("<path d=\"").append(poly(-1500, 100, -1420, 300, -1300, 440, -1200, 470, -1080, 455, -950, 380, -860, 240, -800, 100))
         .append("Z\" fill=\"#b9b4ab\"/>\n");
      // ground
      S.append("<path d=\"").append(poly(-3300, 74, -3150, 68, -3000, 72, -2500, 78, -2000, 88, -1500, 100, -1400, 112, -1150, 130, -950, 116, -800, 100, -650, 98,
         -600, 92, -520, 92, -470, 98, -300, 100, 300, 100, 800, 100, 1500, 105, 2000, 88, 2500, 78, 3000, 72, 3150, 80, 3300, 70, 3300, -64, -3300, -64))
         .append("Z\" fill=\"#908f8b\"/>\n");
      S.append("<path d=\"").append(poly(-3300, 74, -3150, 68, -3000, 72, -3000, -64, -3300, -64)).append("Z\" fill=\"#a9bb93\"/>\n");
      S.append("<path d=\"").append(poly(3000, 72, 3150, 80, 3300, 70, 3300, -64, 3000, -64)).append("Z\" fill=\"#a9bb93\"/>\n");
      // Ember: plateaus split by ravines
      S.append("<path d=\"").append(poly(800, 100, 860, 180, 900, 400, 1000, 410, 1010, 150, 1040, 150, 1050, 430, 1180, 445, 1190, 170, 1230, 170, 1240, 420,
         1380, 400, 1440, 220, 1500, 105)).append("Z\" fill=\"#7d5244\"/>\n");
      // lake and the valley's surface
      S.append("<path d=\"").append(poly(-600, 96, -470, 96, -520, 92, -600, 92)).append("Z\" fill=\"#6ba4c8\"/>\n");
      S.append("<path d=\"").append(poly(-800, 100, -650, 98, -600, 96)).append("\" fill=\"none\" stroke=\"#dcae52\" stroke-width=\"3\"/>\n");
      S.append("<path d=\"").append(poly(-470, 97, -300, 100, 300, 100, 800, 100)).append("\" fill=\"none\" stroke=\"#dcae52\" stroke-width=\"3\"/>\n");
      // the cavern's reserved space and its bedrock roof
      S.append("<path d=\"").append(poly(-760, 70, 760, 70, 700, -30, 500, -52, -500, -52, -700, -30)).append("Z\" fill=\"#35343a\" fill-opacity=\"0.6\" stroke=\"#1d1c20\" stroke-dasharray=\"4 3\"/>\n");
      S.append("<path d=\"").append(poly(-800, 79, 800, 79)).append("\" stroke=\"#1d1c20\" stroke-width=\"2.6\"/>\n");
      // the Spire and the palace wall
      S.append("<path d=\"").append(poly(-70, 100, -28, 640, 0, 700, 28, 640, 70, 100)).append("Z\" fill=\"#fdfaf2\" stroke=\"#c9962b\" stroke-width=\"1.6\"/>\n");
      for (double x : new double[] {-300, 300}) {
         S.append("<path d=\"").append(poly(x, 100, x, 130)).append("\" stroke=\"").append(INK).append("\" stroke-width=\"4.4\"/><path d=\"").append(poly(x, 100, x, 130))
            .append("\" stroke=\"#fffaf0\" stroke-width=\"2.4\"/>\n");
      }
      // fog wall
      for (double x : new double[] {-3000, 3000}) {
         S.append("<rect x=\"").append(f(X(x) - 3)).append("\" y=\"").append(f(Y(736))).append("\" width=\"6\" height=\"").append(f(Y(72) - Y(736))).append("\" fill=\"#ffffff\" fill-opacity=\"0.75\"/>\n");
      }
      // reference heights
      S.append("<path d=\"M60 ").append(f(Y(320))).append("H940\" stroke=\"").append(INK).append("\" stroke-width=\"1\" stroke-dasharray=\"6 4\"/>\n");
      S.append("<path d=\"M60 ").append(f(Y(736))).append("H940\" stroke=\"").append(INK).append("\" stroke-width=\"1.2\"/>\n");
      S.append("<path d=\"M60 ").append(f(Y(500))).append("H940\" stroke=\"#647d8c\" stroke-width=\"1\" stroke-dasharray=\"2 4\"/>\n");
      text(934, Y(736) - 5, "build limit y 736", 11, "end", 400, INK);
      text(934, Y(320) - 5, "normal world's ceiling y 320", 11, "end", 400, INK);
      text(934, Y(500) - 5, "Frost's peaks reach about y 500 (north, not on this line)", 11, "end", 400, "#2f4a5a");
      text(X(0) + 26, Y(690), "Spire top about y 700", 11, "start", 600, INK);
      text(X(1150), Y(465), "Ember plateaus", 11, "middle", 600, "#4a2219");
      text(X(-1160), Y(490), "Royal Pass shoulders", 11, "middle", 600, INK);
      text(X(-1160), Y(150), "pass floor", 10, "middle", 400, INK);
      text(X(-2250), Y(130), "Greywaste", 12, "middle", 600, "#3f3e3b");
      text(X(2250), Y(130), "Greywaste", 12, "middle", 600, "#3f3e3b");
      text(X(520), Y(190), "valley floor y 100", 11, "middle", 400, "#6b4a12");
      text(X(-300), Y(150), "palace wall", 10, "middle", 400, INK);
      text(X(0), Y(0), "space kept for the cavern", 11, "middle", 600, INK);
      text(X(-840), Y(30), "bedrock roof, 20 down", 10, "end", 400, INK);
      text(X(-2940), Y(600), "fog wall", 10, "start", 400, INK);
      text(X(2940), Y(600), "fog wall", 10, "end", 400, INK);
      // distance axis
      double[] ticks = {-3000, -1500, -800, 0, 800, 1500, 3000};
      String[] names = {"3,000", "1,500", "800", "centre", "800", "1,500", "3,000"};
      for (int i = 0; i < ticks.length; i++) {
         S.append("<path d=\"M").append(f(X(ticks[i]))).append(" 1440v6\" stroke=\"").append(INK).append("\" stroke-width=\"1.2\"/>\n");
         text(X(ticks[i]), 1460, names[i], 11, "middle", 400, INK);
      }
      text(60, 1482, "west", 11, "start", 600, INK);
      text(940, 1482, "east", 11, "end", 600, INK);
      text(500, 1482, "blocks from the centre", 11, "middle", 400, "#5b5140");
   }
}
