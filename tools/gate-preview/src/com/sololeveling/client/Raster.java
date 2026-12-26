package com.sololeveling.client;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/** Draws faces into a picture: depth, perspective, near clipping, fog, and see-through faces last. */
final class Raster {
   /** A picture on faces, with smaller copies for the distance. */
   static final class Tex {
      final int w, h;
      final int[][] levels;
      boolean clear;

      Tex(int w, int h, int[] px, boolean small) {
         this.w = w;
         this.h = h;
         int n = small ? 1 + Math.min(4, 31 - Integer.numberOfLeadingZeros(Math.max(1, Math.min(w, h)))) : 1;
         this.levels = new int[n][];
         this.levels[0] = px;
         for (int l = 1; l < n; l++) {
            int lw = w >> l, lh = h >> l, pw = w >> l - 1;
            int[] from = this.levels[l - 1], to = new int[lw * lh];
            for (int y = 0; y < lh; y++) {
               for (int x = 0; x < lw; x++) {
                  int a = 0, r = 0, g = 0, b = 0, seen = 0;
                  for (int k = 0; k < 4; k++) {
                     int c = from[(y * 2 + k / 2) * pw + x * 2 + k % 2];
                     a += c >>> 24;
                     if (c >>> 24 > 8) {
                        r += c >> 16 & 255;
                        g += c >> 8 & 255;
                        b += c & 255;
                        seen++;
                     }
                  }
                  to[y * lw + x] = seen == 0 ? 0 : a / 4 << 24 | r / seen << 16 | g / seen << 8 | b / seen;
               }
            }
            this.levels[l] = to;
         }
      }
   }

   /** Four corners in the world, the picture's places, the light at each corner. */
   record Face(float[] p, float[] uv, float[] rgb, Tex tex, boolean blend) {
   }

   static final int OVER = 2;
   final int w, h;
   private final int outW, outH;
   private final float[] depth;
   private final int[] px;
   private double ex, ey, ez, rx, rz, ux, uy, uz, fx, fy, fz, focal;
   int fog = 0;
   float near = 1.0E6F, far = 2.0E6F;
   private final List<Face> later = new ArrayList<>();

   Raster(int w, int h) {
      this.outW = w;
      this.outH = h;
      this.w = w * OVER;
      this.h = h * OVER;
      this.depth = new float[this.w * this.h];
      this.px = new int[this.w * this.h];
   }

   void clear(int colour) {
      java.util.Arrays.fill(this.px, colour);
      java.util.Arrays.fill(this.depth, 0);
      this.later.clear();
   }

   /** As the game's camera: yaw 0 looks south, 180 north; pitch down is more. {@code fov} is from bottom to top. */
   void camera(double x, double y, double z, double yaw, double pitch, double fov) {
      this.ex = x;
      this.ey = y;
      this.ez = z;
      double a = Math.toRadians(yaw), e = Math.toRadians(pitch);
      this.fx = -Math.sin(a) * Math.cos(e);
      this.fy = -Math.sin(e);
      this.fz = Math.cos(a) * Math.cos(e);
      this.rx = -Math.cos(a);
      this.rz = -Math.sin(a);
      this.ux = -this.rz * this.fy;
      this.uy = this.rz * this.fx - this.rx * this.fz;
      this.uz = this.rx * this.fy;
      if (this.uy < 0) {
         this.ux = -this.ux;
         this.uy = -this.uy;
         this.uz = -this.uz;
      }
      this.focal = this.h / 2.0 / Math.tan(Math.toRadians(fov) / 2);
   }

   private double[] seen(double x, double y, double z) {
      return new double[] {x * this.rx + z * this.rz, x * this.ux + y * this.uy + z * this.uz, x * this.fx + y * this.fy + z * this.fz};
   }

   /** See-through faces wait for {@link #finish}. {@code cull} leaves out faces turned away. */
   void face(Face f, boolean cull) {
      float[] p = f.p;
      if (cull) {
         double ax = p[3] - p[0], ay = p[4] - p[1], az = p[5] - p[2], bx = p[6] - p[3], by = p[7] - p[4], bz = p[8] - p[5];
         double nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx;
         if (nx * (p[0] - this.ex) + ny * (p[1] - this.ey) + nz * (p[2] - this.ez) >= 0) {
            return;
         }
      }
      if (f.blend) {
         this.later.add(f);
         return;
      }
      this.put(f);
   }

   private void put(Face f) {
      double[][] v = new double[4][];
      int behind = 0;
      for (int i = 0; i < 4; i++) {
         double[] s = this.seen(f.p[i * 3] - this.ex, f.p[i * 3 + 1] - this.ey, f.p[i * 3 + 2] - this.ez);
         v[i] = new double[] {s[0], s[1], s[2], f.uv[i * 2], f.uv[i * 2 + 1], f.rgb[i * 3], f.rgb[i * 3 + 1], f.rgb[i * 3 + 2]};
         if (s[2] < 0.05) {
            behind++;
         }
      }
      if (behind == 4) {
         return;
      }
      List<double[]> poly = List.of(v);
      if (behind > 0) {
         poly = clip(poly);
      }
      for (int i = 2; i < poly.size(); i++) {
         this.triangle(poly.get(0), poly.get(i - 1), poly.get(i), f.tex, f.blend);
      }
   }

   private static List<double[]> clip(List<double[]> in) {
      List<double[]> out = new ArrayList<>();
      for (int i = 0; i < in.size(); i++) {
         double[] a = in.get(i), b = in.get((i + 1) % in.size());
         if (a[2] >= 0.05) {
            out.add(a);
         }
         if (a[2] >= 0.05 != b[2] >= 0.05) {
            double t = (0.05 - a[2]) / (b[2] - a[2]);
            double[] c = new double[a.length];
            for (int k = 0; k < c.length; k++) {
               c[k] = a[k] + (b[k] - a[k]) * t;
            }
            out.add(c);
         }
      }
      return out;
   }

   private void triangle(double[] a, double[] b, double[] c, Tex tex, boolean blend) {
      double hx = this.w / 2.0, hy = this.h / 2.0, q0 = 1 / a[2], q1 = 1 / b[2], q2 = 1 / c[2];
      double x0 = hx + a[0] * q0 * this.focal, y0 = hy - a[1] * q0 * this.focal, x1 = hx + b[0] * q1 * this.focal, y1 = hy - b[1] * q1 * this.focal, x2 = hx + c[0] * q2 * this.focal,
         y2 = hy - c[1] * q2 * this.focal;
      double area = (x1 - x0) * (y2 - y0) - (x2 - x0) * (y1 - y0);
      if (Math.abs(area) < 1.0E-6) {
         return;
      }
      int left = (int)Math.max(0, Math.ceil(Math.min(x0, Math.min(x1, x2)) - 0.5)), right = (int)Math.min(this.w - 1, Math.floor(Math.max(x0, Math.max(x1, x2)) - 0.5));
      int top = (int)Math.max(0, Math.ceil(Math.min(y0, Math.min(y1, y2)) - 0.5)), low = (int)Math.min(this.h - 1, Math.floor(Math.max(y0, Math.max(y1, y2)) - 0.5));
      if (left > right || top > low) {
         return;
      }
      int level = 0;
      if (tex.levels.length > 1) {
         double texels = Math.abs((b[3] - a[3]) * (c[4] - a[4]) - (c[3] - a[3]) * (b[4] - a[4])) * tex.w * tex.h;
         level = Math.clamp((int)Math.floor(0.5 * Math.log(Math.max(1, texels / Math.abs(area))) / Math.log(2) + 0.3), 0, tex.levels.length - 1);
      }
      int[] map = tex.levels[level];
      int tw = Math.max(1, tex.w >> level), th = Math.max(1, tex.h >> level);
      double inv = 1 / area, d1 = (y2 - y0) * inv, d2 = -(y1 - y0) * inv;
      for (int y = top; y <= low; y++) {
         double Y = y + 0.5, X = left + 0.5;
         double w1 = ((X - x0) * (y2 - y0) - (x2 - x0) * (Y - y0)) * inv, w2 = ((x1 - x0) * (Y - y0) - (X - x0) * (y1 - y0)) * inv;
         for (int x = left; x <= right; x++, w1 += d1, w2 += d2) {
            double w0 = 1 - w1 - w2;
            if (w0 < -1.0E-9 || w1 < -1.0E-9 || w2 < -1.0E-9) {
               continue;
            }
            double q = w0 * q0 + w1 * q1 + w2 * q2;
            int i = y * this.w + x;
            if (q <= this.depth[i]) {
               continue;
            }
            double z = 1 / q, k0 = w0 * q0 * z, k1 = w1 * q1 * z, k2 = w2 * q2 * z;
            int u = Math.clamp((int)Math.floor((k0 * a[3] + k1 * b[3] + k2 * c[3]) * tw), 0, tw - 1), v = Math.clamp((int)Math.floor((k0 * a[4] + k1 * b[4] + k2 * c[4]) * th), 0, th - 1);
            int t = map[v * tw + u], alpha = t >>> 24;
            if (alpha < (blend ? 3 : 110)) {
               continue;
            }
            double r = (t >> 16 & 255) * (k0 * a[5] + k1 * b[5] + k2 * c[5]), g = (t >> 8 & 255) * (k0 * a[6] + k1 * b[6] + k2 * c[6]), l = (t & 255) * (k0 * a[7] + k1 * b[7] + k2 * c[7]);
            double sx = (x + 0.5 - this.w / 2.0) / this.focal, sy = (y + 0.5 - this.h / 2.0) / this.focal, away = z * Math.sqrt(1 + sx * sx + sy * sy);
            if (away > this.near) {
               double f = Math.min(1, (away - this.near) / Math.max(0.01, this.far - this.near));
               f = f * f * (3 - 2 * f);
               r += ((this.fog >> 16 & 255) - r) * f;
               g += ((this.fog >> 8 & 255) - g) * f;
               l += ((this.fog & 255) - l) * f;
            }
            if (blend) {
               int under = this.px[i];
               double s = alpha / 255.0;
               r = r * s + (under >> 16 & 255) * (1 - s);
               g = g * s + (under >> 8 & 255) * (1 - s);
               l = l * s + (under & 255) * (1 - s);
            } else {
               this.depth[i] = (float)q;
            }
            this.px[i] = 0xFF000000 | (int)Math.min(255, r) << 16 | (int)Math.min(255, g) << 8 | (int)Math.min(255, l);
         }
      }
   }

   /** A plain coloured four-corner patch of sky, blended over what is there, each corner its own ARGB. Directions from the eye. */
   void sky(float[] p, int[] argb) {
      List<double[]> poly = new ArrayList<>();
      for (int i = 0; i < 4; i++) {
         double[] s = this.seen(p[i * 3], p[i * 3 + 1], p[i * 3 + 2]);
         int c = argb[i];
         poly.add(new double[] {s[0], s[1], s[2], c >>> 24, c >> 16 & 255, c >> 8 & 255, c & 255});
      }
      poly = clip(poly);
      for (int n = 2; n < poly.size(); n++) {
         double[] a = poly.get(0), b = poly.get(n - 1), c = poly.get(n);
         double x0 = this.w / 2.0 + a[0] / a[2] * this.focal, y0 = this.h / 2.0 - a[1] / a[2] * this.focal, x1 = this.w / 2.0 + b[0] / b[2] * this.focal, y1 = this.h / 2.0 - b[1] / b[2] * this.focal,
            x2 = this.w / 2.0 + c[0] / c[2] * this.focal, y2 = this.h / 2.0 - c[1] / c[2] * this.focal, area = (x1 - x0) * (y2 - y0) - (x2 - x0) * (y1 - y0);
         if (Math.abs(area) < 1.0E-6) {
            continue;
         }
         int left = (int)Math.max(0, Math.ceil(Math.min(x0, Math.min(x1, x2)) - 0.5)), right = (int)Math.min(this.w - 1, Math.floor(Math.max(x0, Math.max(x1, x2)) - 0.5));
         int top = (int)Math.max(0, Math.ceil(Math.min(y0, Math.min(y1, y2)) - 0.5)), low = (int)Math.min(this.h - 1, Math.floor(Math.max(y0, Math.max(y1, y2)) - 0.5));
         for (int y = top; y <= low; y++) {
            for (int x = left; x <= right; x++) {
               double X = x + 0.5, Y = y + 0.5, w1 = ((X - x0) * (y2 - y0) - (x2 - x0) * (Y - y0)) / area, w2 = ((x1 - x0) * (Y - y0) - (X - x0) * (y1 - y0)) / area, w0 = 1 - w1 - w2;
               if (w0 < 0 || w1 < 0 || w2 < 0) {
                  continue;
               }
               double q = w0 / a[2] + w1 / b[2] + w2 / c[2], k0 = w0 / a[2] / q, k1 = w1 / b[2] / q, k2 = w2 / c[2] / q;
               double s = (k0 * a[3] + k1 * b[3] + k2 * c[3]) / 255;
               int i = y * this.w + x, under = this.px[i], out = 0xFF000000;
               for (int k = 0; k < 3; k++) {
                  int shift = 16 - k * 8;
                  double to = k0 * a[4 + k] + k1 * b[4 + k] + k2 * c[4 + k];
                  out |= (int)Math.clamp((under >> shift & 255) * (1 - s) + to * s + 0.5, 0, 255) << shift;
               }
               this.px[i] = out;
            }
         }
      }
   }

   private double away(Face f) {
      double x = 0, y = 0, z = 0;
      for (int i = 0; i < 4; i++) {
         x += f.p[i * 3] / 4;
         y += f.p[i * 3 + 1] / 4;
         z += f.p[i * 3 + 2] / 4;
      }
      return (x - this.ex) * (x - this.ex) + (y - this.ey) * (y - this.ey) + (z - this.ez) * (z - this.ez);
   }

   BufferedImage finish() {
      this.later.sort(java.util.Comparator.comparingDouble((Face f) -> -this.away(f)));
      for (Face f : this.later) {
         this.put(f);
      }
      BufferedImage out = new BufferedImage(this.outW, this.outH, BufferedImage.TYPE_INT_RGB);
      int[] line = new int[this.outW];
      for (int y = 0; y < this.outH; y++) {
         for (int x = 0; x < this.outW; x++) {
            int r = 0, g = 0, b = 0;
            for (int j = 0; j < OVER; j++) {
               for (int i = 0; i < OVER; i++) {
                  int c = this.px[(y * OVER + j) * this.w + x * OVER + i];
                  r += c >> 16 & 255;
                  g += c >> 8 & 255;
                  b += c & 255;
               }
            }
            int n = OVER * OVER;
            line[x] = r / n << 16 | g / n << 8 | b / n;
         }
         out.setRGB(0, y, this.outW, 1, line, 0, this.outW);
      }
      return out;
   }
}
