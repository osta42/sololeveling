import com.hollowcrown.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.*;
import java.util.concurrent.*;
import java.util.stream.IntStream;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;

/**
 * The Greywaste's ground from a hunter's eye with the game's textures: blocks, beds of rock and loose ash, no trees and
 * no buildings. Seconds a view and little memory, so it needs no slot.
 *   java -Xmx500m -cp <classes> GroundView.java <the game's resource jar> <view file> <out folder>
 * A view: name x +up z yaw pitch (yaw 0 south, 90 west, 180 north, -90 east).
 */
public class GroundView {
   static final int R = 208, N = 2 * R, DEEP = 24, W = 1280, H = 760;
   static final int[] TOP = new int[N * N], LOOSE = new int[N * N];
   static final short[] ROCK = new short[N * N * DEEP];
   static final int[][] SKIN = new int[1024][];
   static final double SX = -0.56, SY = 0.55, SZ = -0.62;
   static int ox, oz;

   public static void main(String[] a) throws Exception {
      try (ZipFile jar = new ZipFile(a[0])) {
         for (int id = 1; id < Mat.COUNT; id++) {
            String b = Mat.BLOCK[id];
            if (b == null) {
               continue;
            }
            b = b.equals("hollow_crown:ash_layer") ? "light_gray_concrete_powder" : b.equals("hollow_crown:cinder_layer") ? "gray_concrete_powder" : b;
            BufferedImage i = null;
            if (b.startsWith("hollow_crown:pale_ash")) {
               i = ImageIO.read(new File("hollowcrown/src/main/resources/assets/hollow_crown/textures/block/pale_ash_0.png"));
            } else {
               var e = jar.getEntry("assets/minecraft/textures/block/" + b + ".png");
               i = e == null ? null : ImageIO.read(jar.getInputStream(e));
            }
            SKIN[id] = new int[256];
            for (int k = 0; k < 256; k++) {
               int x = k & 15, y = k >> 4;
               SKIN[id][k] = i == null ? Mat.RGB[id] : i.getRaster().getNumBands() == 1 && i.getType() == BufferedImage.TYPE_BYTE_GRAY ? i.getRaster().getSample(x, y, 0) * 0x10101 : i.getRGB(x, y) & 0xFFFFFF;
            }
         }
      }
      new File(a[2]).mkdirs();
      ForkJoinPool few = new ForkJoinPool(3); // others use this PC too
      for (String line : Files.readAllLines(Path.of(a[1]))) {
         String[] p = line.trim().split("\\s+");
         if (p.length >= 6) {
            few.submit(() -> view(new File(a[2], p[0] + ".jpg"), Integer.parseInt(p[1]), Double.parseDouble(p[2]), Integer.parseInt(p[3]), Math.toRadians(Double.parseDouble(p[4])), Math.toRadians(Double.parseDouble(p[5])))).get();
         }
      }
   }

   static int at(int x, int z) {
      return (x - ox) * N + z - oz;
   }

   static void view(File out, int ex, double up, int ez, double yaw, double pitch) {
      double fx = -Math.sin(yaw), fz = Math.cos(yaw);
      ox = (int) (ex + fx * 165) - R >> 4 << 4;
      oz = (int) (ez + fz * 165) - R >> 4 << 4;
      IntStream.range(0, N / 16 * (N / 16)).parallel().forEach(c -> Land.build(ox + c / (N / 16) * 16, oz + c % (N / 16) * 16, new Land.Sink() {
         public void fill(int x, int z, int top, int m) {
            TOP[at(x, z)] = top;
            LOOSE[at(x, z)] = 0;
            java.util.Arrays.fill(ROCK, at(x, z) * DEEP, at(x, z) * DEEP + DEEP, (short) m);
         }

         public void set(int x, int y, int z, int m) {
            int d = TOP[at(x, z)] - y;
            if (d >= 0 && d < DEEP) {
               ROCK[at(x, z) * DEEP + d] = (short) Mat.id(m);
            }
         }

         public void add(int x, int y, int z, int m) {
            if (y == TOP[at(x, z)] + 1 && Mat.kind(m) == Mat.SNOW_LAYER) {
               LOOSE[at(x, z)] = m;
            }
         }
      }));
      double eye = height(ex, ez) + up, cp = Math.cos(pitch), sp = Math.sin(pitch), f = H / 2.0 / Math.tan(Math.toRadians(33));
      BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
      IntStream.range(0, H).parallel().forEach(py -> {
         int[] row = new int[W];
         double[] c = new double[3], hit = new double[8];
         for (int px = 0; px < W; px++) {
            double r = 0, g = 0, b = 0;
            for (int s = 0; s < 4; s++) {
               double u = (px + 0.25 + (s & 1) * 0.5 - W / 2.0) / f, v = (H / 2.0 - py - 0.25 - (s >> 1) * 0.5) / f;
               double h = cp + v * sp, dy = -sp + v * cp, dx = fx * h - fz * u, dz = fz * h + fx * u, l = Math.sqrt(dx * dx + dy * dy + dz * dz);
               shade(c, hit, ex + 0.5, eye, ez + 0.5, dx / l, dy / l, dz / l);
               r += c[0];
               g += c[1];
               b += c[2];
            }
            row[px] = b8(r / 4) << 16 | b8(g / 4) << 8 | b8(b / 4);
         }
         synchronized (img) {
            img.setRGB(0, py, W, 1, row, 0, W);
         }
      });
      try {
         var w = ImageIO.getImageWritersByFormatName("jpg").next();
         var q = w.getDefaultWriteParam();
         q.setCompressionMode(javax.imageio.ImageWriteParam.MODE_EXPLICIT);
         q.setCompressionQuality(0.86F);
         out.delete();
         try (var o = ImageIO.createImageOutputStream(out)) {
            w.setOutput(o);
            w.write(null, new javax.imageio.IIOImage(img, null, null), q);
         }
      } catch (java.io.IOException e) {
         throw new java.io.UncheckedIOException(e);
      }
      System.out.println(out);
   }

   static double height(int x, int z) {
      int i = at(x, z);
      return TOP[i] + 1 + (LOOSE[i] == 0 ? 0 : Mat.variant(LOOSE[i]) / 8.0);
   }

   static int b8(double v) {
      return (int) Math.max(0, Math.min(255, 255 * Math.pow(Math.max(0, v), 1 / 2.2)));
   }

   /** Walks a ray over the columns. hit: distance, x, y, z of the point, the normal. */
   static boolean cast(double x, double y, double z, double dx, double dy, double dz, double max, double[] hit) {
      int cx = (int) Math.floor(x), cz = (int) Math.floor(z), ix = dx > 0 ? 1 : -1, iz = dz > 0 ? 1 : -1, side = 0;
      double tx = dx == 0 ? 1e30 : (cx + (ix > 0 ? 1 : 0) - x) / dx, tz = dz == 0 ? 1e30 : (cz + (iz > 0 ? 1 : 0) - z) / dz, t = 0;
      while (t < max && cx >= ox && cz >= oz && cx < ox + N && cz < oz + N) {
         double h = height(cx, cz), in = y + dy * t, next = Math.min(tx, tz);
         if (in < h - 1e-6 && t > 0) {
            put(hit, t, x + dx * t, in, z + dz * t, side == 0 ? -ix : 0, 0, side == 0 ? 0 : -iz, cx, cz);
            return true;
         }
         if (y + dy * next < h) {
            double at = (h - y) / dy;
            put(hit, at, x + dx * at, h, z + dz * at, 0, 1, 0, cx, cz);
            return true;
         }
         t = next;
         if (tx < tz) {
            cx += ix;
            tx += ix / dx;
            side = 0;
         } else {
            cz += iz;
            tz += iz / dz;
            side = 1;
         }
      }
      return false;
   }

   static void put(double[] hit, double... v) {
      if (hit != null) {
         hit[0] = v[0];
         hit[1] = v[1];
         hit[2] = v[2];
         hit[3] = v[3];
         hit[4] = v[4];
         hit[5] = v[5];
         hit[6] = v[7];
         hit[7] = v[8];
      }
   }

   static void shade(double[] c, double[] hit, double x, double y, double z, double dx, double dy, double dz) {
      double k = Math.max(0, dy), hr = 0.5 - 0.17 * k, hg = 0.485 - 0.15 * k, hb = 0.44 - 0.1 * k; // the biome's haze and sky
      if (!cast(x, y, z, dx, dy, dz, 420, hit)) {
         c[0] = hr;
         c[1] = hg;
         c[2] = hb;
         return;
      }
      int cx = (int) hit[6], cz = (int) hit[7], i = at(cx, cz), turn = Terrain0.hash(cx, cz) & 3;
      boolean flat = hit[5] == 1;
      double py = hit[2];
      int by = (int) Math.floor(flat ? py - 1e-4 : py), loose = LOOSE[i];
      int id = loose != 0 && by > TOP[i] ? Mat.id(loose) : ROCK[i * DEEP + Math.max(0, Math.min(DEEP - 1, TOP[i] - by))];
      int u = (int) ((flat || hit[4] == 0 ? hit[1] - Math.floor(hit[1]) : hit[3] - Math.floor(hit[3])) * 16) & 15, v = (int) ((flat ? hit[3] - Math.floor(hit[3]) : 1 - (py - Math.floor(py))) * 16) & 15;
      String name = Mat.BLOCK[id];
      if (flat && name != null && (name.contains("powder") || name.contains("ash") || name.contains("cinder"))) {
         for (int q = 0; q < turn; q++) {
            int o = u;
            u = 15 - v;
            v = o;
         }
      }
      int rgb = SKIN[id][v << 4 | u];
      double nx = hit[4], nz = flat || nx != 0 ? 0 : dz > 0 ? -1 : 1, lit = nx * SX + (flat ? SY : 0) + nz * SZ;
      double sx = hit[1] + nx * 1e-3, sy = py + (flat ? 1e-3 : 0), sz = hit[3] + nz * 1e-3;
      double sun = lit > 0 && !cast(sx, sy, sz, SX, SY, SZ, 90, null) ? lit : 0;
      // the corners at the foot of a step are darker
      double open = 1;
      if (flat) {
         double fx = hit[1] - cx, fz = hit[3] - cz;
         open -= 0.35 * (dark(cx - 1, cz, py) * (1 - fx) + dark(cx + 1, cz, py) * fx + dark(cx, cz - 1, py) * (1 - fz) + dark(cx, cz + 1, py) * fz) / 1.6;
      }
      double amb = 0.42 * open * (flat ? 1 : nx != 0 ? 0.72 : 0.84), fog = 1 - Math.exp(-Math.pow(hit[0] / 330, 1.6));
      c[0] = lin(rgb >> 16) * (amb + 1.05 * sun) * (1 - fog) + hr * fog;
      c[1] = lin(rgb >> 8) * (amb * 1.02 + 0.99 * sun) * (1 - fog) + hg * fog;
      c[2] = lin(rgb) * (amb * 1.08 + 0.88 * sun) * (1 - fog) + hb * fog;
   }

   static double dark(int x, int z, double y) {
      return x < ox || z < oz || x >= ox + N || z >= oz + N ? 0 : Math.max(0, Math.min(1, height(x, z) - y));
   }

   static double lin(int v) {
      return Math.pow((v & 255) / 255.0, 2.2);
   }

   /** A steady number for a column, as the game picks a block's turn. */
   static final class Terrain0 {
      static int hash(int x, int z) {
         int h = x * 0x27D4EB2D ^ z * 0x165667B1;
         h ^= h >>> 15;
         return h * 0x85EBCA6B >>> 12;
      }
   }
}
