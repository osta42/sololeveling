import com.huntercampaign.client.FolkParts;
import com.huntercampaign.client.FolkPose;
import com.huntercampaign.client.TessParts.Box;
import com.huntercampaign.client.TessParts.Part;
import com.huntercampaign.people.Look;
import com.huntercampaign.people.Stance;
import java.awt.image.BufferedImage;
import java.io.File;
import com.huntercampaign.chapters.Chapter5Acts;
import com.huntercampaign.chapters.Chapter5Looks;
import com.huntercampaign.client.Chapter5Parts;
import com.huntercampaign.client.Chapter5Pose;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Draws people without a game, as the game would: java FolkView OUT.png CELL_W CELL_H COLUMNS ZOOM who:stance:turn[:age[:walk]] ...
 * "face" as the zoom's second word is not needed: who:stance:turn:age:0:face looks at the head.
 */
public final class Chapter5View {
   private static BufferedImage out;
   private static double[] deep;

   public static void main(String[] a) throws Exception {
      Chapter5Looks.init();
      int cw = Integer.parseInt(a[1]), ch = Integer.parseInt(a[2]), cols = Integer.parseInt(a[3]);
      double zoom = Double.parseDouble(a[4]);
      int n = a.length - 5, rows = (n + cols - 1) / cols;
      out = new BufferedImage(cw * cols, ch * rows, BufferedImage.TYPE_INT_RGB);
      deep = new double[cw * cols * ch * rows];
      java.util.Arrays.fill(deep, 1e9);
      for (int y = 0; y < out.getHeight(); y++) {
         for (int x = 0; x < out.getWidth(); x++) {
            out.setRGB(x, y, y % ch > ch * 0.9 ? 0x7d9a5c : 0xa9c0d4);
         }
      }
      Map<String, BufferedImage> skins = new HashMap<>();
      for (int i = 0; i < n; i++) {
         String[] q = a[5 + i].split(":");
         boolean bird = q[0].equals("bird");
         Look l = bird ? Look.of("folk1") : Look.of(q[0]);
         BufferedImage skin = skins.computeIfAbsent(q[0], w -> bird ? Chapter5Skin.bird() : w.equals("ivo") ? Chapter5Skin.ivo() : FolkSkin.paint(l));
         List<Part> parts = bird ? Chapter5Parts.bird().parts() : q[0].equals("ivo") ? Chapter5Parts.ivo().parts() : FolkParts.of(l).parts();
         int act = 0;
         if (bird) {
            act = Chapter5Acts.class.getField(q[1]).getInt(null);
         }
         draw(l, parts, act, bird, skin, bird ? Stance.STAND : Stance.valueOf(q[1]), Double.parseDouble(q[2]), q.length > 3 ? Float.parseFloat(q[3]) : 40, q.length > 4 ? Float.parseFloat(q[4]) : 0, q.length > 5, (i % cols) * cw, (i / cols) * ch, cw, ch, zoom);
      }
      ImageIO.write(out, "png", new File(a[0]));
   }

   private static final class Node {
      double x, y, z, rx, ry, rz, sx = 1, sy = 1, sz = 1;
      boolean seen = true;
      Part part;
      double[] m;
   }

   private static double[] mul(double[] a, double[] b) {
      double[] r = new double[12];
      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 4; j++) {
            r[i * 4 + j] = a[i * 4] * b[j] + a[i * 4 + 1] * b[4 + j] + a[i * 4 + 2] * b[8 + j] + (j == 3 ? a[i * 4 + 3] : 0);
         }
      }
      return r;
   }

   private static double[] local(Node n) {
      double cx = Math.cos(n.rx), sx = Math.sin(n.rx), cy = Math.cos(n.ry), sy = Math.sin(n.ry), cz = Math.cos(n.rz), sz = Math.sin(n.rz);
      double[] x = {1, 0, 0, 0, 0, cx, -sx, 0, 0, sx, cx, 0}, y = {cy, 0, sy, 0, 0, 1, 0, 0, -sy, 0, cy, 0}, z = {cz, -sz, 0, 0, sz, cz, 0, 0, 0, 0, 1, 0};
      double[] r = mul(z, mul(y, x));
      for (int i = 0; i < 3; i++) {
         r[i * 4] *= n.sx;
         r[i * 4 + 1] *= n.sy;
         r[i * 4 + 2] *= n.sz;
      }
      r[3] = n.x;
      r[7] = n.y;
      r[11] = n.z;
      return r;
   }

   private static void draw(Look l, List<Part> parts, int act, boolean bird, BufferedImage skin, Stance s, double turn, float age, float walk, boolean face, int ox, int oy, int cw, int ch, double zoom) {
      Map<String, Node> all = new java.util.LinkedHashMap<>();
      for (Part p : parts) {
         Node n = new Node();
         n.part = p;
         n.x = p.x();
         n.y = p.y();
         n.z = p.z();
         all.put(p.name(), n);
      }
      FolkPose.Body body = new FolkPose.Body() {
         public void turn(String part, float x, float y, float z) {
            Node n = all.get(part);
            if (n != null) {
               n.rx = x;
               n.ry = y;
               n.rz = z;
            }
         }

         public void move(String part, float x, float y, float z) {
            Node n = all.get(part);
            n.x += x;
            n.y += y;
            n.z += z;
         }

         public void size(String part, float x, float y, float z) {
            Node n = all.get(part);
            if (n != null) {
               n.sx = x;
               n.sy = y;
               n.sz = z;
            }
         }

         public void show(String part, boolean seen) {
            if (all.containsKey(part)) {
               all.get(part).seen = seen;
            }
         }
      };
      if (bird) {
         Chapter5Pose.pose(act, age, age, walk, walk != 0 ? 1 : 0, act == Chapter5Acts.SPEAK ? 1 : 0, true, body);
      } else {
         FolkPose.pose(l, s, s, 100, age, walk, walk != 0 ? 0.8F : 0, 0, 0, body);
      }
      // the camera: turned by this much, a little from above
      double t = Math.toRadians(turn), k = bird ? 1.0 : l.tall * 0.9375;
      double[] cam = mul(new double[] {1, 0, 0, 0, 0, 0.985, -0.17, 0, 0, 0.17, 0.985, 0}, new double[] {Math.cos(t), 0, Math.sin(t), 0, 0, 1, 0, 0, -Math.sin(t), 0, Math.cos(t), 0});
      double headY = 24 - (24 + 4) * k; // in units from the ground up
      for (Node n : all.values()) {
         Node up = all.get(n.part.parent());
         n.m = up == null ? local(n) : mul(up.m, local(n));
         n.seen &= up == null || up.seen;
         Box b = n.part.box();
         if (b == null || !n.seen) {
            continue;
         }
         double g = b.grow(), x0 = b.x() - g, y0 = b.y() - g, z0 = b.z() - g, x1 = b.x() + b.w() + g, y1 = b.y() + b.h() + g, z1 = b.z() + b.d() + g;
         int w = b.w(), h = b.h(), d = b.d(), u = b.u(), v = b.v();
         double[][][] faces = {
            {{x0, y0, z1}, {x1, y0, z1}, {x0, y0, z0}, {u + d, v, w, d}, {0, -1, 0}},
            {{x0, y1, z1}, {x1, y1, z1}, {x0, y1, z0}, {u + d + w, v, w, d}, {0, 1, 0}},
            {{x0, y0, z1}, {x0, y0, z0}, {x0, y1, z1}, {u, v + d, d, h}, {-1, 0, 0}},
            {{x0, y0, z0}, {x1, y0, z0}, {x0, y1, z0}, {u + d, v + d, w, h}, {0, 0, -1}},
            {{x1, y0, z0}, {x1, y0, z1}, {x1, y1, z0}, {u + d + w, v + d, d, h}, {1, 0, 0}},
            {{x1, y0, z1}, {x0, y0, z1}, {x1, y1, z1}, {u + d + w + d, v + d, w, h}, {0, 0, 1}}};
         for (double[][] f : faces) {
            double[] a = place(n.m, f[0], k, cam), q = place(n.m, f[1], k, cam), r = place(n.m, f[2], k, cam);
            double[] nn = normal(n.m, f[4]);
            double lit = 0.62 + 0.38 * Math.clamp(0.55 * -nn[1] + 0.45 * Math.abs(nn[2]) + 0.25 * Math.abs(nn[0]), 0, 1);
            quad(skin, a, q, r, f[3], lit, face, headY, ox, oy, cw, ch, face ? zoom * 2.6 : zoom);
         }
      }
   }

   private static double[] place(double[] m, double[] p, double k, double[] cam) {
      double x = m[0] * p[0] + m[1] * p[1] + m[2] * p[2] + m[3], y = m[4] * p[0] + m[5] * p[1] + m[6] * p[2] + m[7], z = m[8] * p[0] + m[9] * p[1] + m[10] * p[2] + m[11];
      x *= k;
      y = (y - 24) * k;
      z *= k;
      return new double[] {cam[0] * x + cam[1] * y + cam[2] * z, cam[4] * x + cam[5] * y + cam[6] * z, cam[8] * x + cam[9] * y + cam[10] * z};
   }

   private static double[] normal(double[] m, double[] n) {
      double x = m[0] * n[0] + m[1] * n[1] + m[2] * n[2], y = m[4] * n[0] + m[5] * n[1] + m[6] * n[2], z = m[8] * n[0] + m[9] * n[1] + m[10] * n[2], r = Math.sqrt(x * x + y * y + z * z);
      return new double[] {x / r, y / r, z / r};
   }

   private static void quad(BufferedImage skin, double[] a, double[] q, double[] r, double[] uv, double lit, boolean face, double headY, int ox, int oy, int cw, int ch, double zoom) {
      double midY = face ? oy + ch * 0.5 - (-headY + 0) * 0 : oy + ch * 0.93;
      double lift = face ? (24 - headY) : 0; // the head's middle to the cell's middle
      double[] A = {ox + cw / 2.0 + a[0] * zoom, midY + (a[1] + lift) * zoom, a[2]}, Q = {ox + cw / 2.0 + q[0] * zoom, midY + (q[1] + lift) * zoom, q[2]}, R = {ox + cw / 2.0 + r[0] * zoom, midY + (r[1] + lift) * zoom, r[2]};
      double ux = Q[0] - A[0], uy = Q[1] - A[1], vx = R[0] - A[0], vy = R[1] - A[1], det = ux * vy - uy * vx;
      if (Math.abs(det) < 1e-6) {
         return;
      }
      double lx = Math.min(A[0], Math.min(Q[0], Math.min(R[0], Q[0] + vx))), hx = Math.max(A[0], Math.max(Q[0], Math.max(R[0], Q[0] + vx)));
      double ly = Math.min(A[1], Math.min(Q[1], Math.min(R[1], Q[1] + vy))), hy = Math.max(A[1], Math.max(Q[1], Math.max(R[1], Q[1] + vy)));
      for (int y = Math.max(oy, (int)ly); y <= Math.min(oy + ch - 1, (int)hy); y++) {
         for (int x = Math.max(ox, (int)lx); x <= Math.min(ox + cw - 1, (int)hx); x++) {
            double dx = x + 0.5 - A[0], dy = y + 0.5 - A[1], s = (dx * vy - dy * vx) / det, t = (ux * dy - uy * dx) / det;
            if (s < 0 || t < 0 || s >= 1 || t >= 1) {
               continue;
            }
            double z = A[2] + s * (Q[2] - A[2]) + t * (R[2] - A[2]);
            int i = y * out.getWidth() + x;
            if (z >= deep[i]) {
               continue;
            }
            int c = skin.getRGB(Math.min(skin.getWidth() - 1, (int)((uv[0] + s * uv[2]) * 4)), Math.min(skin.getHeight() - 1, (int)((uv[1] + t * uv[3]) * 4)));
            if (c >>> 24 == 0) {
               continue;
            }
            deep[i] = z;
            out.setRGB(x, y, TessSkin.shade(c & 0xFFFFFF, lit));
         }
      }
   }
}
