package com.hollowcrown.client;

/**
 * The vast things seen from within the fog, and the pictures its sprites use. No game classes, so the preview tool can
 * draw them too. Every shape is original and stands where its place in the world says, whatever the seed.
 */
final class FogInsideShapes {
   /** Nine floats a corner (x y z, u v, r g b a), four corners a quad. */
   static final class Mesh {
      static final int STRIDE = 9;
      float[] v = new float[4096];
      int corners;

      void clear() {
         this.corners = 0;
      }

      void add(double x, double y, double z, double u, double w, float r, float g, float b, float a) {
         int i = this.corners++ * STRIDE;
         if (i + STRIDE > this.v.length) {
            this.v = java.util.Arrays.copyOf(this.v, this.v.length * 2);
         }
         this.v[i] = (float) x;
         this.v[i + 1] = (float) y;
         this.v[i + 2] = (float) z;
         this.v[i + 3] = (float) u;
         this.v[i + 4] = (float) w;
         this.v[i + 5] = r;
         this.v[i + 6] = g;
         this.v[i + 7] = b;
         this.v[i + 8] = a;
      }
   }

   /** Half the width of the widest shape, for fading one out before the hunter reaches it. */
   static final double REACH = 11.0;
   static final int GATE = 0, RIBS = 1, NEEDLES = 2, WATCHER = 3, RING = 4, STACK = 5, HAND = 6, HANGING = 7, KINDS = 8;
   /** Each shape round its own foot: x y z and how lit the face is, four corners a quad. */
   static final float[][] SHAPE = new float[KINDS][];

   static {
      for (int kind = 0; kind < KINDS; kind++) {
         SHAPE[kind] = new Builder().build(kind);
      }
   }

   private FogInsideShapes() {
   }

   static double hash(long a, long b, long c) {
      long h = a * 0x9E3779B97F4A7C15L ^ b * 0xC2B2AE3D27D4EB4FL ^ c * 0x165667B19E3779F9L;
      h = (h ^ h >>> 32) * 0xD6E8FEB86659FD93L;
      h = (h ^ h >>> 32) * 0xD6E8FEB86659FD93L;
      return ((h ^ h >>> 32) & 0xFFFFFFL) / (double) 0x1000000;
   }

   private static final class Builder {
      private float[] out = new float[1024];
      private int n;

      private void corner(double[] p, double lit) {
         if (this.n + 4 > this.out.length) {
            this.out = java.util.Arrays.copyOf(this.out, this.out.length * 2);
         }
         this.out[this.n++] = (float) p[0];
         this.out[this.n++] = (float) p[1];
         this.out[this.n++] = (float) p[2];
         this.out[this.n++] = (float) lit;
      }

      private void quad(double[] a, double[] b, double[] c, double[] d) {
         double ux = b[0] - a[0], uy = b[1] - a[1], uz = b[2] - a[2], wx = d[0] - a[0], wy = d[1] - a[1], wz = d[2] - a[2];
         double nx = uy * wz - uz * wy, ny = uz * wx - ux * wz, nz = ux * wy - uy * wx, l = Math.sqrt(nx * nx + ny * ny + nz * nz) + 1.0E-6;
         double lit = 0.5 + 0.5 * (nx * 0.55 + ny * 0.5 - nz * 0.35) / l;
         this.corner(a, lit);
         this.corner(b, lit);
         this.corner(c, lit);
         this.corner(d, lit);
      }

      /** A limb with `sides` faces through the points (x y z, half-width across, half-depth). */
      private void limb(int sides, double turn, double[]... points) {
         double[][] last = null;
         for (int i = 0; i < points.length; i++) {
            double[] p = points[i], from = points[Math.max(0, i - 1)], to = points[Math.min(points.length - 1, i + 1)];
            double dx = to[0] - from[0], dy = to[1] - from[1], dz = to[2] - from[2], l = Math.sqrt(dx * dx + dy * dy + dz * dz) + 1.0E-6;
            dx /= l;
            dy /= l;
            dz /= l;
            // two directions square to the limb: the first lies as near to x as it can
            double ax = 1 - dx * dx, ay = -dx * dy, az = -dx * dz, al = Math.sqrt(ax * ax + ay * ay + az * az);
            if (al < 0.2) {
               ax = -dz * dx;
               ay = -dz * dy;
               az = 1 - dz * dz;
               al = Math.sqrt(ax * ax + ay * ay + az * az);
            }
            ax /= al;
            ay /= al;
            az /= al;
            double bx = dy * az - dz * ay, by = dz * ax - dx * az, bz = dx * ay - dy * ax;
            double[][] ring = new double[sides][];
            for (int s = 0; s < sides; s++) {
               double t = Math.PI * 2 * s / sides + turn, c = Math.cos(t) * p[3], q = Math.sin(t) * p[4];
               ring[s] = new double[]{p[0] + ax * c + bx * q, p[1] + ay * c + by * q, p[2] + az * c + bz * q};
            }
            if (last != null) {
               for (int s = 0; s < sides; s++) {
                  int e = (s + 1) % sides;
                  this.quad(last[s], last[e], ring[e], ring[s]);
               }
            }
            last = ring;
         }
         // close the end
         for (int s = 1; s + 2 < sides + 1; s += 2) {
            this.quad(last[0], last[s], last[s + 1], last[Math.min(s + 2, sides) % sides]);
         }
      }

      private static double[] p(double x, double y, double z, double w, double d) {
         return new double[]{x, y, z, w, d};
      }

      float[] build(int kind) {
         double q = Math.PI / 4;
         switch (kind) {
            case GATE -> {
               // two leaning piers whose arms reach for each other and do not meet
               this.limb(4, q, p(-9, -6, 0, 5, 6), p(-8.6, 14, 0, 3.9, 4.6), p(-8, 30, 0, 3.4, 4), p(-6.4, 38, 0, 3.2, 3.4), p(-3.2, 43, 0, 2.2, 2.6), p(-1.4, 44, 0, 0.5, 1.2));
               this.limb(4, q, p(9.5, -6, 0, 5, 6), p(8.8, 18, 0.4, 3.8, 4.4), p(8.4, 31, 0.8, 3.0, 3.6), p(7.8, 36, 1.0, 1.6, 2.0));
               this.limb(4, q, p(-13, -6, 1, 1.6, 4), p(-11.4, 17, 0.6, 1.1, 2.6), p(-9.6, 25, 0.2, 0.3, 0.6));
               this.limb(4, q, p(13, -6, -1, 1.6, 4), p(11.6, 12, -0.6, 1.1, 2.6), p(9.8, 20, -0.2, 0.3, 0.6));
            }
            case RIBS -> {
               for (int i = 0; i < 5; i++) {
                  double z = (i - 2) * 6.2, grow = 1 - Math.abs(i - 1.6) * 0.13, h = 25 * grow, w = 11 * grow;
                  for (int side = -1; side <= 1; side += 2) {
                     if (i == 3 && side > 0) {
                        continue;
                     }
                     double[][] bend = new double[8][];
                     for (int k = 0; k < 8; k++) {
                        double t = k / 7.0 * 2.0 - 0.25;
                        bend[k] = p(side * w * Math.cos(t * 0.92), h * Math.sin(Math.max(t, -0.3) * 0.86), z + k * 0.25, 1.25 * (1 - k / 7.6), 0.8 * (1 - k / 7.6));
                     }
                     this.limb(5, 0, bend);
                  }
               }
            }
            case NEEDLES -> {
               for (int i = 0; i < 7; i++) {
                  double a = i * 2.4, r = 1.5 + i * 1.35, h = 58 - i * 6.4, lean = 0.05 + 0.035 * i, w = 3.0 - i * 0.22;
                  double x = Math.cos(a) * r, z = Math.sin(a) * r;
                  this.limb(5, i, p(x, -6, z, w, w), p(x + Math.cos(a) * h * lean * 0.4, h * 0.45, z + Math.sin(a) * h * lean * 0.4, w * 0.62, w * 0.62),
                        p(x + Math.cos(a) * h * lean, h, z + Math.sin(a) * h * lean, 0.08, 0.08));
               }
            }
            case WATCHER -> {
               // something that stands, bowed, with arms too long; it has no face
               this.limb(8, 0, p(0, -6, 0, 7.5, 5.5), p(0, 6, 0, 5.6, 4.2), p(0, 16, -0.4, 4.0, 2.9), p(0, 22, -1.2, 5.4, 3.0), p(0, 25.5, -2.4, 6.2, 2.7), p(0, 28, -3.6, 3.0, 2.0), p(0, 29, -4.4, 1.5, 1.5));
               this.limb(7, 0, p(0, 28, -4.0, 1.4, 1.5), p(0, 30.4, -5.6, 2.1, 2.0), p(0, 31.4, -7.4, 1.7, 1.6), p(0, 30.2, -9.0, 0.4, 0.5));
               for (int side = -1; side <= 1; side += 2) {
                  this.limb(5, 0, p(side * 5.4, 25.5, -2.4, 1.5, 1.4), p(side * 8.4, 17, -3.6, 1.0, 1.0), p(side * 8.0, 8, -6.0, 0.8, 0.8), p(side * 9.0, 1.5, -7.0, 1.1, 0.6), p(side * 9.4, -3, -7.4, 0.2, 0.2));
               }
            }
            case RING -> {
               double[][] bend = new double[17][];
               for (int k = 0; k < 17; k++) {
                  double t = -0.75 + k / 16.0 * 4.55, w = k == 16 ? 0.5 : k == 15 ? 1.5 : 2.1 + 0.25 * (k % 2);
                  bend[k] = p(Math.cos(t) * 14, 9 + Math.sin(t) * 14, 0.7 * Math.sin(t * 2), w, w * 1.25);
               }
               this.limb(4, q, bend);
               this.limb(4, q, p(-13, 11, 0, 0.8, 0.8), p(-5, 9.6, 0, 0.6, 0.6), p(-2, 8.8, 0.3, 0.1, 0.1));
               this.limb(4, q, p(4, 22.4, 0, 0.8, 0.8), p(1.8, 15, 0, 0.6, 0.6), p(1.2, 12, 0.2, 0.1, 0.1));
            }
            case STACK -> {
               double y = -6, x = 0, z = 0;
               for (int i = 0; i < 7; i++) {
                  double w = 7.6 - i * 0.62, h = 5.2 + 2.4 * hash(i, 5, 1), turn = q + (hash(i, 7, 2) - 0.5) * 0.9;
                  this.limb(4, turn, p(x, y, z, w, w), p(x, y + h, z, w * 0.94, w * 0.94));
                  if (i % 2 == 1) {
                     double a = hash(i, 9, 3) * 6.28;
                     this.limb(4, q, p(x, y + h * 0.8, z, 0.7, 0.7), p(x + Math.cos(a) * (w + 5), y + h * 0.7, z + Math.sin(a) * (w + 5), 0.45, 0.45));
                  }
                  this.limb(4, turn * 0.5, p(x, y + h, z, w * 0.55, w * 0.55), p(x + 0.4, y + h + 1.6, z, w * 0.55, w * 0.55));
                  y += h + 1.5;
                  x += 0.75;
                  z += (hash(i, 11, 4) - 0.5) * 1.6;
               }
            }
            case HAND -> {
               for (int i = 0; i < 5; i++) {
                  double a = (i - 2) * 0.42 + (i == 0 ? -0.5 : 0), h = i == 0 ? 15 : 25 - Math.abs(i - 2.4) * 2.8, sx = Math.sin(a), cz = Math.cos(a);
                  this.limb(6, 0, p(sx * 4.5, -6, cz * 3, 1.9, 1.9), p(sx * 9, h * 0.42, cz * 7, 1.5, 1.5), p(sx * 9.4, h * 0.5, cz * 7.4, 1.9, 1.8), p(sx * 9, h * 0.76, cz * 6, 1.2, 1.2),
                        p(sx * 8.4, h * 0.81, cz * 5, 1.5, 1.4), p(sx * 5.6, h, cz * 0.5, 0.8, 0.7), p(sx * 4.4, h * 0.97, cz * -2.0, 0.08, 0.08));
               }
            }
            default -> {
               for (int i = 0; i < 4; i++) {
                  double a = i * 1.9, x = Math.cos(a) * (2.5 + i * 2), z = Math.sin(a) * (2.5 + i * 2), end = 7 + i * 5.5;
                  double[][] rope = new double[9][];
                  for (int k = 0; k < 9; k++) {
                     double t = k / 8.0;
                     rope[k] = p(x + Math.sin(t * 5 + i) * 1.6 * t, 72 + (end - 72) * t, z + Math.cos(t * 4 + i) * 1.6 * t, 1.1 - 0.5 * t + 0.35 * (k % 2), 1.1 - 0.5 * t + 0.35 * (k % 2));
                  }
                  this.limb(5, 0, rope);
                  double[] e = rope[8];
                  this.limb(6, 0, p(e[0], e[1] + 1, e[2], 0.4, 0.4), p(e[0], e[1] - 1.2, e[2], 1.8, 1.8), p(e[0], e[1] - 4.4, e[2], 2.7, 2.7), p(e[0], e[1] - 5.2, e[2], 0.3, 0.3));
               }
            }
         }
         return java.util.Arrays.copyOf(this.out, this.n);
      }
   }

   // ---- pictures ----------------------------------------------------------------------------------------------------

   /** The sprite picture: where each drawing lies (u0 v0 u1 v1). */
   static final int ATLAS_W = 1024, ATLAS_H = 512;
   static final float[] SHAFT = {0, 0, 0.25F, 0.5F}, BLOOM = {0.25F, 0, 0.5F, 0.5F}, VEIN = {0.5F, 0, 0.75F, 0.5F}, STRIDER = {0.75F, 0, 1, 0.5F}, SWIMMER = {0, 0.5F, 0.5F, 1},
         FLOCK = {0.5F, 0.5F, 0.75F, 1}, SCRAP = {0.75F, 0.5F, 1, 1};

   /** 256 by 256 random values in red, and in green the same picture moved by (37, 17): two slices of a solid noise in one look. */
   static int[] noise() {
      int[] out = new int[65536];
      for (int y = 0; y < 256; y++) {
         for (int x = 0; x < 256; x++) {
            int r = (int) (hash(x, y, 77) * 255.99), g = (int) (hash(x + 37 & 255, y + 17 & 255, 77) * 255.99);
            out[y * 256 + x] = 0xFF000000 | g << 8 | r;
         }
      }
      return out;
   }

   private static double soft(double a, double b, double x) {
      double t = Math.max(0, Math.min(1, (x - a) / (b - a)));
      return t * t * (3 - 2 * t);
   }

   private static double cloud(double x, double y, int seed) {
      double sum = 0, amp = 0.5;
      for (int o = 0; o < 4; o++) {
         long ix = (long) Math.floor(x), iy = (long) Math.floor(y);
         double fx = x - ix, fy = y - iy;
         fx = fx * fx * (3 - 2 * fx);
         fy = fy * fy * (3 - 2 * fy);
         double a = hash(ix, iy, seed + o), b = hash(ix + 1, iy, seed + o), c = hash(ix, iy + 1, seed + o), d = hash(ix + 1, iy + 1, seed + o);
         sum += amp * (a + (b - a) * fx + (c - a) * fy + (a - b - c + d) * fx * fy);
         amp *= 0.5;
         x = x * 2 + 3.1;
         y = y * 2 + 1.7;
      }
      return sum / 0.9375;
   }

   /** How far inside a chain of round segments (x y radius each) a point lies; above 0 is inside. */
   private static double chain(double x, double y, double[] c) {
      double best = -9;
      for (int i = 0; i + 5 < c.length; i += 3) {
         double dx = c[i + 3] - c[i], dy = c[i + 4] - c[i + 1], t = Math.max(0, Math.min(1, ((x - c[i]) * dx + (y - c[i + 1]) * dy) / (dx * dx + dy * dy + 1.0E-9)));
         double ex = x - c[i] - dx * t, ey = y - c[i + 1] - dy * t;
         best = Math.max(best, c[i + 2] + (c[i + 5] - c[i + 2]) * t - Math.sqrt(ex * ex + ey * ey));
      }
      return best;
   }

   /** White with the drawing in its transparency. */
   static int[] atlas() {
      int[] out = new int[ATLAS_W * ATLAS_H];
      double[][] vein = vein();
      double[][] swimmer = new double[9][];
      swimmer[0] = new double[]{0.06, 0.46, 0.012, 0.13, 0.43, 0.05, 0.25, 0.42, 0.085, 0.42, 0.45, 0.075, 0.60, 0.49, 0.045, 0.80, 0.47, 0.02, 0.97, 0.43, 0.002};
      for (int i = 1; i < 9; i++) {
         double x = 0.18 + i * 0.055, len = 0.16 + 0.11 * hash(i, 3, 3), dir = i % 3 == 0 ? -0.55 : 1;
         swimmer[i] = new double[]{x, 0.45, 0.022, x + len * 0.45, 0.45 + dir * 0.16, 0.012, x + len * 1.2, 0.45 + dir * (0.24 + 0.1 * hash(i, 4, 4)), 0.002};
      }
      double[][] strider = {{0.5, 0.08, 0.035, 0.49, 0.14, 0.03, 0.5, 0.2, 0.06, 0.5, 0.42, 0.045, 0.5, 0.6, 0.06, 0.48, 0.97, 0.10}, {0.45, 0.19, 0.03, 0.36, 0.36, 0.018, 0.34, 0.56, 0.013, 0.28, 0.76, 0.003},
            {0.55, 0.19, 0.03, 0.63, 0.38, 0.018, 0.61, 0.6, 0.013, 0.68, 0.82, 0.003}};
      for (int py = 0; py < ATLAS_H; py++) {
         for (int px = 0; px < ATLAS_W; px++) {
            int cell = px / 256 + (py / 256) * 4;
            double u = (px % 256 + 0.5) / 256, v = (py % 256 + 0.5) / 256, a = 0;
            double rim = soft(0, 0.10, Math.min(Math.min(u, 1 - u), Math.min(v, 1 - v)));
            double cx = u - 0.5, cy = v - 0.5, r = Math.sqrt(cx * cx + cy * cy) * 2;
            if (cell == 0) {
               double w = Math.abs(cx) * 2, wisp = 0.72 + 0.56 * cloud(u * 5, v * 2.2, 5);
               a = (0.45 * Math.exp(-w * w * 9) + 0.55 * Math.exp(-w * w * 90)) * soft(0, 0.3, v) * soft(1, 0.7, v) * wisp * soft(1, 0.75, w);
            } else if (cell == 1) {
               a = Math.pow(Math.max(0, 1 - r), 1.7) * (0.55 + 0.8 * cloud(u * 4, v * 4, 9));
            } else if (cell == 2) {
               double best = -9;
               for (double[] line : vein) {
                  best = Math.max(best, chain(u, v, line));
               }
               a = (0.75 * soft(-0.004, 0.003, best) + 0.40 * soft(-0.05, 0.0, best) * soft(-0.05, 0.0, best)) * rim;
            } else if (cell == 3) {
               double best = -9;
               for (double[] line : strider) {
                  best = Math.max(best, chain(u, v, line));
               }
               a = soft(-0.034, 0.03, best + (cloud(u * 9, v * 9, 21) - 0.5) * (0.05 + 0.12 * soft(0.45, 1, v))) * soft(1.0, 0.62, v) * soft(0.0, 0.2, v);
            } else if (cell == 4 || cell == 5) {
               double x = (px + 0.5) / 512, best = -9;
               for (double[] line : swimmer) {
                  best = Math.max(best, chain(x, v, line));
               }
               a = soft(-0.02, 0.02, best + (cloud(x * 14, v * 9, 31) - 0.5) * (0.02 + 0.09 * soft(0.3, 1, x))) * soft(0, 0.04, x) * soft(1, 0.7, x) * soft(0, 0.06, v) * soft(1, 0.9, v);
            } else if (cell == 6) {
               for (int i = 0; i < 9; i++) {
                  double bx = 0.16 + 0.68 * hash(i, 1, 41), by = 0.2 + 0.6 * hash(i, 2, 41), s = 0.05 + 0.05 * hash(i, 3, 41), dx = (u - bx) / s, dy = (v - by) / s;
                  double wing = 0.30 * Math.abs(dx) - 0.15 * dx * dx, d = 0.20 * (1 - Math.abs(dx) / 1.6) - Math.abs(dy + wing);
                  a = Math.max(a, Math.abs(dx) < 1.6 ? soft(-0.10, 0.12, d) : 0);
               }
               a *= rim;
            } else {
               a = soft(0.42, 0.85, cloud(u * 4, v * 6, 61)) * soft(1, 0.35, r);
            }
            out[py * ATLAS_W + px] = (int) (Math.max(0, Math.min(1, a)) * 255) << 24 | 0xFFFFFF;
         }
      }
      return out;
   }

   /** A slow branching line, upwards. */
   private static double[][] vein() {
      java.util.List<double[]> lines = new java.util.ArrayList<>();
      grow(lines, 0.5, 0.95, -Math.PI / 2, 0.012, 9, 1);
      return lines.toArray(double[][]::new);
   }

   private static void grow(java.util.List<double[]> lines, double x, double y, double a, double w, int steps, int seed) {
      double[] line = new double[(steps + 1) * 3];
      for (int i = 0; i <= steps; i++) {
         line[i * 3] = x;
         line[i * 3 + 1] = y;
         line[i * 3 + 2] = w * (1 - 0.8 * i / steps);
         if (seed < 40 && i > 0 && i < steps && hash(seed, i, 8) > 0.45) {
            grow(lines, x, y, a + (hash(seed, i, 9) > 0.5 ? 0.7 : -0.7), w * 0.6 * (1 - 0.6 * i / steps), Math.max(2, steps - i - 1), seed * 3 + i);
         }
         a += (hash(seed, i, 10) - 0.5) * 1.1 + (-Math.PI / 2 - a) * 0.12;
         x += Math.cos(a) * 0.085;
         y += Math.sin(a) * 0.085;
      }
      lines.add(line);
   }
}
