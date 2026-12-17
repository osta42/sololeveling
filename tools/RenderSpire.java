import com.sololeveling.SpireDesign;
import com.sololeveling.SpireDesign.Form;
import com.sololeveling.SpireDesign.Part;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Draws the Spire's design to a picture without starting the game: a sunlit view from the side, straight from
 * SpireDesign.part. Colours are rough stand-ins for the blocks.
 *
 *   gradle --offline compileJava
 *   java -cp build/classes/java/main tools/RenderSpire.java out.png [grand|lesser] [turn] [tilt] [pixels per block] [from] [to] [cut]
 *
 * turn: degrees round the tower (0 looks north at the south face). tilt: degrees the view looks down.
 * from, to: heights above the hall floor to show. cut: 1 slices the tower open down the middle.
 */
public class RenderSpire {
   static Form f;
   static byte[] grid;
   static int n, half, low, tall;
   static boolean cut;

   static int at(int x, int y, int z) {
      int gx = x + half, gy = y - low, gz = z + half;
      if (gx < 0 || gz < 0 || gx >= n || gz >= n || gy < 0 || gy >= tall) {
         return 0;
      }
      return grid[(gy * n + gz) * n + gx];
   }

   static int[] rgb(Part part, int x, int y, int z) {
      int tone = SpireDesign.hash(x, y, z) % 9 - 4;
      int[] c = switch (part) {
         case WALL -> {
            double worn = 1.0 - Math.min(1.0, Math.max(0, y) / (double)f.body());
            int p = SpireDesign.hash(x, y, z) % 100;
            yield p < 30 * worn * worn ? new int[] {206, 207, 208} : p < 30 * worn * worn + 45 * worn ? new int[] {226, 228, 225} : new int[] {238, 234, 226};
         }
         case PLINTH, PODIUM -> new int[] {214, 214, 212};
         case BAND, FRAME, MULLION -> new int[] {231, 226, 216};
         case CORNICE, FIN, PARAPET, ROOF, CEILING -> new int[] {240, 237, 231};
         case PINNACLE, PILLAR, PILLAR_CAP, NEEDLE -> new int[] {234, 230, 221};
         case GOLD, FLOOR_GOLD -> new int[] {246, 208, 62};
         case GOLD_ALT -> new int[] {224, 170, 48};
         case HALO -> new int[] {250, 214, 90};
         case GLASS -> new int[] {58, 104, 190};
         case GLOW, ORB, LIGHT, DAIS_CORE, BEACON -> new int[] {196, 236, 240};
         case ORB_SHELL -> new int[] {110, 170, 235};
         case ROD -> new int[] {255, 255, 240};
         case LAMP -> new int[] {250, 216, 130};
         case FLOOR_A, DAIS -> new int[] {236, 232, 225};
         case FLOOR_C -> new int[] {222, 224, 221};
         case FLOOR_B -> new int[] {52, 48, 56};
         case PLAZA_A, STEP -> new int[] {226, 224, 218};
         case PLAZA_B, FILL -> new int[] {204, 205, 204};
         case PLAZA_LINE -> new int[] {218, 205, 156};
         default -> new int[] {255, 0, 255};
      };
      return new int[] {c[0] + tone, c[1] + tone, c[2] + tone};
   }

   static boolean glows(Part part) {
      return part == Part.GLOW || part == Part.ORB || part == Part.LIGHT || part == Part.BEACON || part == Part.ROD || part == Part.LAMP || part == Part.HALO
         || part == Part.DAIS_CORE;
   }

   public static void main(String[] args) throws Exception {
      String out = args.length > 0 ? args[0] : "spire.png";
      f = args.length > 1 && args[1].equals("lesser") ? SpireDesign.LESSER : SpireDesign.GRAND;
      double turn = Math.toRadians(args.length > 2 ? Double.parseDouble(args[2]) : 24);
      double tilt = Math.toRadians(args.length > 3 ? Double.parseDouble(args[3]) : 10);
      double scale = args.length > 4 ? Double.parseDouble(args[4]) : 2;
      low = -f.podium() - 1;
      int from = args.length > 5 ? Integer.parseInt(args[5]) : low - 4;
      int to = args.length > 6 ? Integer.parseInt(args[6]) : f.height() + 12;
      cut = args.length > 7 && args[7].equals("1");
      half = f.plaza();
      n = 2 * half + 1;
      tall = f.height() - low;
      grid = new byte[n * n * tall];
      Part[] parts = Part.values();
      for (int y = 0; y < tall; y++) {
         for (int z = -half; z <= half; z++) {
            for (int x = -half; x <= half; x++) {
               Part part = SpireDesign.part(f, x, y + low, z);
               if (part != Part.NONE && part != Part.AIR && !(cut && z > 0 && y + low > -f.podium())) {
                  grid[(y * n + z + half) * n + x + half] = (byte)part.ordinal();
               }
            }
         }
      }
      // the view looks along dir; right and up span the picture
      double[] dir = {-Math.sin(turn) * Math.cos(tilt), -Math.sin(tilt), -Math.cos(turn) * Math.cos(tilt)};
      double[] right = {Math.cos(turn), 0, -Math.sin(turn)};
      double[] up = {-Math.sin(turn) * Math.sin(tilt), Math.cos(tilt), -Math.cos(turn) * Math.sin(tilt)};
      double[] sun = norm(new double[] {0.55 * right[0] + 0.5 * dir[0] * -1 + 0.0, 0.75, 0.55 * right[2] - 0.5 * dir[2]});
      double spanX = (half + 6) * 2.0;
      double centreY = (from + to) / 2.0;
      double spanY = (to - from) / Math.cos(tilt) + spanX * Math.sin(tilt);
      int w = (int)(spanX * scale), hgt = (int)(spanY * scale);
      BufferedImage image = new BufferedImage(w, hgt, BufferedImage.TYPE_INT_RGB);
      double far = half * 3.0 + tall;
      for (int py = 0; py < hgt; py++) {
         for (int px = 0; px < w; px++) {
            double sx = (px + 0.5) / scale - spanX / 2.0, sy = spanY / 2.0 - (py + 0.5) / scale;
            double ox = right[0] * sx + up[0] * sy - dir[0] * far, oy = centreY + up[1] * sy - dir[1] * far, oz = right[2] * sx + up[2] * sy - dir[2] * far;
            int color = sky(py / (double)hgt);
            int lx = Integer.MIN_VALUE, ly = 0, lz = 0;
            for (double t = 0; t < far * 2.2; t += 0.3) {
               double x = ox + dir[0] * t, y = oy + dir[1] * t, z = oz + dir[2] * t;
               int bx = (int)Math.floor(x + 0.5), by = (int)Math.floor(y), bz = (int)Math.floor(z + 0.5);
               if (by < low) {
                  // the valley's turf beyond the plaza
                  int g = SpireDesign.hash(bx, 0, bz) % 14;
                  color = shade(new int[] {196 + g, 150 + g, 44}, 0.55 + 0.45 * sun[1], false);
                  break;
               }
               int v = at(bx, by, bz);
               if (v != 0) {
                  Part part = parts[v];
                  double[] normal = lx == Integer.MIN_VALUE ? new double[] {-dir[0], -dir[1], -dir[2]}
                     : new double[] {lx - bx, ly - by, lz - bz};
                  double lit = Math.max(0.0, dot(norm(normal), sun));
                  if (lit > 0.0 && shadowed(x - dir[0] * 0.4, y - dir[1] * 0.4, z - dir[2] * 0.4, sun)) {
                     lit *= 0.25;
                  }
                  color = shade(rgb(part, bx, by, bz), glows(part) ? 1.05 : 0.5 + 0.55 * lit, false);
                  break;
               }
               lx = bx;
               ly = by;
               lz = bz;
            }
            image.setRGB(px, py, color);
         }
      }
      ImageIO.write(image, "png", new File(out));
      System.out.println(out + " " + w + " x " + hgt);
   }

   static boolean shadowed(double x, double y, double z, double[] sun) {
      for (double t = 0.8; t < 160; t += 0.5) {
         if (at((int)Math.floor(x + sun[0] * t + 0.5), (int)Math.floor(y + sun[1] * t), (int)Math.floor(z + sun[2] * t + 0.5)) != 0) {
            return true;
         }
      }
      return false;
   }

   static int sky(double v) {
      int r = (int)(118 + 70 * v), g = (int)(160 + 50 * v), b = (int)(236 + 10 * v);
      return r << 16 | g << 8 | b;
   }

   static int shade(int[] c, double k, boolean unused) {
      return clamp(c[0] * k) << 16 | clamp(c[1] * k) << 8 | clamp(c[2] * k);
   }

   static int clamp(double v) {
      return (int)Math.max(0, Math.min(255, v));
   }

   static double dot(double[] a, double[] b) {
      return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
   }

   static double[] norm(double[] a) {
      double l = Math.sqrt(dot(a, a));
      return new double[] {a[0] / l, a[1] / l, a[2] / l};
   }
}
