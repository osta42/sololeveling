import com.hollowcrown.*;
import java.awt.image.BufferedImage;
import java.util.stream.IntStream;
import javax.imageio.ImageIO;

/**
 * The Greywaste's bare land seen from a hunter's eye, 700 blocks far: whole blocks with the thin ash on top, coloured by
 * the parts of the land WasteLand names. No plants, roads or buildings; a second or two a view, so shapes can be tuned.
 *   java -cp <classes> AshView.java <out folder> <name x up z yaw pitch> ...      (yaw 0 south, 90 west, 180 north, -90 east)
 */
public class AshView {
   static final int R = 700, N = 2 * R, W = 1280, H = 640;

   public static void main(String[] a) throws Exception {
      for (int v = 1; v < a.length; v++) {
         String[] p = a[v].trim().split("\\s+");
         view(a[0] + "/" + p[0] + ".png", Integer.parseInt(p[1]), Double.parseDouble(p[2]), Integer.parseInt(p[3]), Math.toRadians(Double.parseDouble(p[4])), Math.toRadians(Double.parseDouble(p[5])));
      }
   }

   static void view(String out, int ex, double up, int ez, double yaw, double pitch) throws Exception {
      float[] top = new float[N * N];
      IntStream.range(0, N).parallel().forEach(i -> {
         for (int j = 0; j < N; j++) {
            top[i * N + j] = (float) (Math.floor((Terrain.exact(ex - R + i, ez - R + j) + 0.5) * 8) / 8);
         }
      });
      double eye = top[R * N + R] + up, fx = -Math.sin(yaw), fz = Math.cos(yaw);
      BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
      double lx = -0.62, ly = 0.5, lz = -0.6;
      IntStream.range(0, W).parallel().forEach(px -> {
         for (int py = 0; py < H; py++) {
            double sx = (px - W / 2.0) / (W / 2.0) * 0.95, sy = (H / 2.0 - py) / (W / 2.0) * 0.95;
            double cy = sy * Math.cos(pitch) - Math.sin(pitch), cf = Math.cos(pitch) + sy * Math.sin(pitch);
            double dx = fx * cf - fz * sx, dz = fz * cf + fx * sx, dy = cy, len = Math.sqrt(dx * dx + dy * dy + dz * dz);
            dx /= len;
            dy /= len;
            dz /= len;
            double[] sky = {176 - 40 * Math.max(0, dy), 174 - 36 * Math.max(0, dy), 172 - 28 * Math.max(0, dy)}, c = sky;
            double was = 0;
            for (double t = 0.5; t < R - 3; t += Math.max(0.15, t * 0.0022)) {
               double x = R + dx * t, y = eye + dy * t, z = R + dz * t;
               if (y > 140 && dy > 0) {
                  break;
               }
               if (y < top[(int) x * N + (int) z]) {
                  for (int k = 0; k < 6; k++) {
                     double m = (was + t) / 2;
                     if (eye + dy * m < top[(int) (R + dx * m) * N + (int) (R + dz * m)]) {
                        t = m;
                     } else {
                        was = m;
                     }
                  }
                  c = ground(top, (int) (R + dx * t), (int) (R + dz * t), ex, ez, lx, ly, lz);
                  double haze = 1 - Math.exp(-t * t / 330000);
                  for (int k = 0; k < 3; k++) {
                     c[k] += (sky[k] - c[k]) * haze;
                  }
                  break;
               }
               was = t;
            }
            img.setRGB(px, py, (int) Math.max(0, Math.min(255, c[0])) << 16 | (int) Math.max(0, Math.min(255, c[1])) << 8 | (int) Math.max(0, Math.min(255, c[2])));
         }
      });
      ImageIO.write(img, "png", new java.io.File(out));
   }

   static double[] ground(float[] top, int i, int j, int ex, int ez, double lx, double ly, double lz) {
      i = Math.max(2, Math.min(N - 3, i));
      j = Math.max(2, Math.min(N - 3, j));
      int x = ex - R + i, z = ez - R + j;
      double y = top[i * N + j], gx = (top[(i + 2) * N + j] - top[(i - 2) * N + j]) / 4, gz = (top[i * N + j + 2] - top[i * N + j - 2]) / 4;
      double light = Math.max(0, (-gx * lx + ly - gz * lz) / Math.sqrt(1 + gx * gx + gz * gz));
      for (int k = 2; k < 40; k++) {
         int a = (int) (i + lx * k * 1.5), b = (int) (j + lz * k * 1.5);
         if (a < 0 || b < 0 || a >= N || b >= N) {
            break;
         }
         if (top[a * N + b] > y + 0.6 + ly * k * 1.5) {
            light *= 0.45;
            break;
         }
      }
      double[] c = {188, 184, 174};
      mix(c, 92, 90, 90, 0.7 * WasteLand.trough(x, z));
      mix(c, 58, 58, 64, WasteLand.spine(x, z) * 1.3);
      mix(c, 118, 106, 92, WasteLand.floor(x, z));
      mix(c, 104, 98, 92, WasteLand.bank(x, z));
      mix(c, 88, 82, 82, WasteLand.rim(x, z));
      mix(c, 72, 66, 66, WasteLand.bowl(x, z));
      mix(c, 208, 205, 196, WasteLand.flat(x, z));
      double shade = 0.42 + 0.95 * light + 0.05 * ((x * 7919 ^ z * 104729) & 7) / 7.0;
      for (int k = 0; k < 3; k++) {
         c[k] *= shade;
      }
      return c;
   }

   static void mix(double[] c, double r, double g, double b, double k) {
      k = Math.max(0, Math.min(1, k));
      c[0] += (r - c[0]) * k;
      c[1] += (g - c[1]) * k;
      c[2] += (b - c[2]) * k;
   }
}
