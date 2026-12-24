package com.sololeveling;

import java.util.ArrayList;
import java.util.List;

/**
 * The dragon of floor 13 (docs/floors/13-marrow-quarry.md, 5a): every bone is one smooth curve with a width and a depth
 * at each point. The room lays its unseen walls from these curves and the shapes are skinned from them, so what is seen
 * and what is touched always agree. All places are the floor's own, in blocks.
 */
final class Floor13Bones {
   // bone in tones by where it looks, never by chance; brown where it lay in the ground longest
   static final Sculpt.Mat BODY = Sculpt.mat(Sculpt.CLOTH, 0, .1, 0xd6c9aa, 0xcdbf9e, 0xdfd3b6, 0xc6b795), TOP = Sculpt.mat(Sculpt.CLOTH, 0, .1, 0xefe5cb, 0xe7dcc0, 0xf3ead3),
      UNDER = Sculpt.mat(Sculpt.CLOTH, 0, .1, 0xa59478, 0x9a896d, 0xb0a084), OLD = Sculpt.mat(Sculpt.CLOTH, 0, .1, 0xa8977a, 0x9c8a6c, 0xb3a386, 0x93815f),
      EARTH = Sculpt.mat(Sculpt.CLOTH, 0, .05, 0x7d6c58, 0x70604c, 0x8a7862), HOLE = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x1a1511, 0x15110d, 0x201a15),
      TOOTH = Sculpt.mat(Sculpt.CLOTH, 0, .3, 0xeee4c8, 0xe6dabb, 0xf4ecd6), ROOT = Sculpt.mat(Sculpt.CLOTH, 0, .1, 0xb39c70, 0xa58e62, 0xbfa97e),
      HORN = Sculpt.mat(Sculpt.CLOTH, 0, .2, 0x5c5044, 0x4e4338, 0x6a5d4f, 0x453b32), COMB = Sculpt.mat(Sculpt.CLOTH, 0, .1, 0xf0e6cf, 0xe6dabd),
      MARROW = Sculpt.mat(Sculpt.GLOW, .8, 0, 0x8a48e0), DEEPMARROW = Sculpt.mat(Sculpt.GLOW, .55, 0, 0x5b2aa6);
   static final Sculpt.Mat CARBIDE = Sculpt.mat(Sculpt.GLOW, 6, 0, 0xf4f7c8), HALO = Sculpt.mat(Sculpt.GLOW, 3, 0, 0xd5e59a);

   /** Where each pair of ribs stands, from the shoulders to the loins. */
   static final int[] PAIRS = {-12, -19, -26, -33, -40, -47, -54};
   /** Missing: the fourth on the east side, the sixth on the west. The fifth on the east will fall. */
   static final int GONE_EAST = 3, GONE_WEST = 5, FALLS = 4;
   /** How high the fifth has been sawn, and how much of it comes down. */
   static final double SAWN = 10, FALLING = 34;

   private Floor13Bones() {
   }

   // ---------------------------------------------------------------- a bone's line

   /** A place on a bone: its middle, the way it runs, the way its flat side looks, its width along that and its depth. */
   record At(double[] p, double[] d, double[] side, double wide, double deep) {
   }

   /** One bone: rows of x, y, z, width, depth, and the way its width lies. Catmull-Rom between them, measured by length. */
   static final class Line {
      private final double[][] rows;
      private final double[] far;
      private static final int FINE = 24;
      final double length;

      Line(double[]... rows) {
         this.rows = rows;
         int n = (rows.length - 1) * FINE;
         this.far = new double[n + 1];
         double[] last = this.raw(0);
         for (int i = 1; i <= n; i++) {
            double[] p = this.raw(i / (double)FINE);
            this.far[i] = this.far[i - 1] + Math.sqrt(Math.pow(p[0] - last[0], 2) + Math.pow(p[1] - last[1], 2) + Math.pow(p[2] - last[2], 2));
            last = p;
         }
         this.length = this.far[n];
      }

      private double[] raw(double t) {
         int i = Math.min(this.rows.length - 2, Math.max(0, (int)Math.floor(t)));
         double f = t - i;
         double[] b = this.rows[i], c = this.rows[i + 1], a = i == 0 ? null : this.rows[i - 1], e = i + 2 >= this.rows.length ? null : this.rows[i + 2], out = new double[8];
         for (int k = 0; k < 8; k++) {
            double p1 = b[k], p2 = c[k], p0 = a == null ? 2 * p1 - p2 : a[k], p3 = e == null ? 2 * p2 - p1 : e[k];
            out[k] = .5 * (2 * p1 + (p2 - p0) * f + (2 * p0 - 5 * p1 + 4 * p2 - p3) * f * f + (3 * p1 - p0 - 3 * p2 + p3) * f * f * f);
         }
         return out;
      }

      /** This many blocks along it. */
      At at(double s) {
         s = Math.clamp(s, 0, this.length);
         int lo = 0, hi = this.far.length - 1;
         while (hi - lo > 1) {
            int mid = (lo + hi) / 2;
            if (this.far[mid] <= s) {
               lo = mid;
            } else {
               hi = mid;
            }
         }
         double t = (lo + (s - this.far[lo]) / Math.max(1e-9, this.far[hi] - this.far[lo])) / FINE;
         double[] p = this.raw(t), a = this.raw(Math.max(0, t - .02)), b = this.raw(Math.min(this.rows.length - 1.0, t + .02));
         double[] d = Sculpt.norm(new double[] {b[0] - a[0], b[1] - a[1], b[2] - a[2]}), w = {p[5], p[6], p[7]};
         double k = Sculpt.dot(w, d);
         double[] side = Sculpt.norm(new double[] {w[0] - d[0] * k, w[1] - d[1] * k, w[2] - d[2] * k});
         return new At(new double[] {p[0], p[1], p[2]}, d, side, p[3], p[4]);
      }
   }

   static double[] row(double x, double y, double z, double wide, double deep, double sx, double sy, double sz) {
      return new double[] {x, y, z, wide, deep, sx, sy, sz};
   }

   static double[] off(double[] p, double[] d, double by) {
      return new double[] {p[0] + d[0] * by, p[1] + d[1] * by, p[2] + d[2] * by};
   }

   static double[] turned(double[] side, double[] d, double degrees) {
      double a = Math.toRadians(degrees), c = Math.cos(a), s = Math.sin(a);
      double[] n = Sculpt.cross(d, side);
      return new double[] {side[0] * c + n[0] * s, side[1] * c + n[1] * s, side[2] * c + n[2] * s};
   }

   private static double chance(double x, double y, double z, int salt) {
      return Sculpt.hash((int)Math.round(x * 7) + salt * 131, (int)Math.round(y * 7), (int)Math.round(z * 7) - salt * 17);
   }

   // ---------------------------------------------------------------- the animal's lines

   /** The height of the back's middle over the ribs. */
   static double back(double z) {
      double q = (z + 33) / 22;
      return 54 - 5.2 * q * q;
   }

   /** A rib from its foot up to the spine: a blade that turns a quarter on its way. */
   static Line rib(int i, int side) {
      double z = PAIRS[i], grow = new double[] {.9, .965, 1, 1, 1, .975, .91}[i], y = back(z), lean = (z + 33) * .05;
      return new Line(row(side * 33, -1.5, z, 2.9, 2.1, 0, 0, 1), row(side * (33.4 + 1.2 * grow), 7, z + .5, 2.5, 1.7, 0, 0, 1), row(side * 36.6 * grow, 24, z + 1.4 + lean, 3.1, 1.8, 0, .15, 1),
         row(side * 32 * grow, y - 15, z + .8 + lean, 3.5, 2.0, 0, .5, .9), row(side * 18 * grow, y - 3.6, z - 1 + lean * .5, 3.9, 2.3, .15, 1, .5), row(side * 7.4, y + 1.0, z - 1, 4.2, 2.8, .1, 1, .12),
         row(side * 2.4, y - .6, z - .4, 4.0, 3.2, 0, 1, 0));
   }

   static boolean stands(int i, int side) {
      return !(side > 0 && (i == GONE_EAST || i == FALLS) || side < 0 && i == GONE_WEST);
   }

   /** The neck, out of the back of the skull and up to the shoulders. */
   static final Line NECK = new Line(row(0, 18.5, 11.5, 6, 6, 1, 0, 0), row(0, 22.5, 5, 6, 6, 1, 0, 0), row(0, 30, .6, 5.6, 5.6, 1, 0, 0), row(0, 39.5, -3.4, 5.8, 5.8, 1, 0, 0), row(0, 48.6, -9.6, 6.6, 6.4, 1, 0, 0));
   /** From the loins to the end of the tail. */
   static final Line TAIL = new Line(row(0, 45, -58, 8, 8, 1, 0, 0), row(1, 31, -68, 8.4, 8, 1, 0, 0), row(16, 20.5, -71.5, 7.6, 7.4, 0, 0, 1), row(34, 14.6, -71, 6.8, 6.6, 0, 0, 1), row(50, 10, -65, 6, 5.8, .4, 0, 1),
      row(61.5, 7.2, -52, 5.2, 5, 1, 0, .6), row(69, 6.5, -34, 4.6, 4.4, 1, 0, 0), row(72, 6.2, -12, 4, 3.8, 1, 0, 0), row(70, 6, 9, 3.4, 3.2, 1, 0, 0), row(63, 5.6, 30, 2.7, 2.5, 1, 0, .4),
      row(52, 5.2, 45.5, 2, 1.9, .7, 0, .7), row(41.5, 4.8, 54, 1.5, 1.4, .5, 0, 1), row(35.4, 1.1, 57.6, .9, .9, 0, 0, 1));
   static final Line HUMERUS = new Line(row(-37.4, 26, -12.6, 6.4, 6, 0, 1, 0), row(-41.5, 23, -14.5, 4.6, 4.2, 0, 1, 0), row(-47.5, 18, -16.6, 4, 3.8, 0, 1, 0), row(-54, 12.8, -17.4, 5, 4.6, 0, 1, 0), row(-59, 9.8, -17, 7, 5.6, 0, 1, 0));
   /** The two bones of the forearm: the road lies on the first. */
   static final Line RADIUS = new Line(row(-56.4, 10.2, -13, 6, 5.2, 1, 0, 0), row(-55.8, 9.6, -4, 4.2, 3.8, 1, 0, 0), row(-54.4, 6.8, 8, 3.8, 3.6, 1, 0, 0), row(-52.6, 3.6, 21, 4.2, 3.6, 1, 0, 0), row(-51, 1.0, 30.5, 6, 4, 1, 0, 0));
   static final Line ULNA = new Line(row(-62, 13.4, -19.5, 4, 5.2, 1, 0, 0), row(-61.6, 9.6, -12, 4.4, 4.4, 1, 0, 0), row(-62, 6.8, 2, 3, 3, 1, 0, 0), row(-60, 4.2, 16, 2.8, 2.8, 1, 0, 0), row(-56, 1.4, 29.5, 4, 3.4, 1, 0, 0));
   /** The shoulder blade, over the first ribs. */
   static final Line BLADE = new Line(row(-38, 28, -13, 6, 4.5, 0, 0, 1), row(-40, 33.5, -16.5, 5, 2.4, 0, 0, 1), row(-37.6, 41, -21.5, 9, 1.8, 0, .3, 1), row(-30, 49, -27, 13, 1.5, 0, .4, 1));

   /** One of the hip's two great rings, from the loins round and back to them. */
   static Line hip(int side) {
      return new Line(row(side * 4.6, 31, -67, 6, 5, 0, 0, 1), row(side * 12.5, 36, -61.5, 6.4, 3.4, 0, .3, 1), row(side * 23.5, 33.5, -60, 6, 3.4, 0, .5, 1), row(side * 30, 22, -62, 5.4, 3.8, 0, 0, 1),
         row(side * 29.6, 9, -66, 5, 4, 0, 0, 1), row(side * 25.6, .4, -70, 7, 5, .3, 0, 1), row(side * 18.6, 6.5, -73, 4.6, 3.6, 0, 1, .4), row(side * 11.6, 17, -73, 4.8, 3.4, 0, 0, 1), row(side * 6.4, 25.5, -71, 5.4, 4.2, 0, 0, 1), row(side * 2.4, 31.5, -68, 5.6, 4.6, 0, 0, 1));
   }

   /** The lower jaw's side: a road's kerb three to five high. */
   static Line jaw(int side) {
      return new Line(row(side * 7.6, 1.2, 46.8, 3.6, 3.4, 1, 0, 0), row(side * 8.6, 1.5, 42, 3.3, 3.4, 1, 0, 0), row(side * 9.4, 1.6, 34, 2.9, 3.8, 1, 0, 0), row(side * 10.2, 2.0, 25, 2.9, 4.4, 1, 0, 0),
         row(side * 11.4, 3.4, 17, 3, 6.6, 1, 0, 0), row(side * 13, 7.6, 11, 3.4, 5, 1, 0, 0));
   }

   static Line horn(int side) {
      return new Line(row(side * 10.6, 27.4, 17, 5.2, 5, 1, 0, 0), row(side * 13, 32.5, 12, 4.4, 4.2, 1, 0, 0), row(side * 16.4, 37.6, 5.4, 3.3, 3.1, 1, 0, 0), row(side * 19, 42.6, -1, 1.9, 1.8, 1, 0, 0), row(side * 19.4, 48, -6, .5, .5, 1, 0, 0));
   }

   /** A finger of the folded wings, from the side wall up over the cave. {@code k} from 0 at the north to 2. */
   static Line finger(int side, int k) {
      double[][] ends = {{-2, -58}, {-3, -6}, {-1, 38}};
      double ex = ends[k][0], ez = ends[k][1], bx = -73, bz = -20 + (k - 1) * 5;
      double[][] rows = new double[6][];
      for (int i = 0; i < 6; i++) {
         double t = i / 5.0, bow = Math.sin(t * Math.PI) * (k - 1) * 5;
         double x = bx + (ex - bx) * t, z = bz + (ez - bz) * t + bow;
         double joint = 1 + .35 * Math.pow(Math.abs(Math.cos(t * Math.PI * 2.5)), 4);
         rows[i] = row(-side * x, Floor13Ground.roofBase(x, z) - 1.2 - (i == 5 ? -.6 : 0), z, (3.7 - 2.3 * t) * joint, (3.5 - 2.2 * t) * joint, 0, 0, 1);
      }
      return new Line(rows);
   }

   // ---------------------------------------------------------------- how bone is skinned

   private static Sculpt.Mat tone(Sculpt.Mat m, double y, double ground) {
      double up = y - ground;
      return m == HORN ? m : up < 2.2 ? EARTH : up < 6 ? OLD : m;
   }

   /** Three boxes turned about the bone's line: six to eight faces, none of them level with its neighbour's. */
   static void round(Sculpt s, double[] a, double[] b, double[] side, double wide, double deep, Sculpt.Mat m) {
      if (deep > wide) {
         double[] d = Sculpt.norm(Sculpt.sub(b, a));
         round(s, a, b, Sculpt.cross(d, side), deep, wide, m);
         return;
      }
      double[] d = Sculpt.norm(Sculpt.sub(b, a));
      double r = Math.clamp(deep / wide, .35, 1), k = Math.clamp((r - .6) / .4, 0, 1), turn = 13 + 47 * k, w = .84 + .16 * k;
      s.bar(a, b, side, wide * (.98 + .02 * k), deep * (.42 + .157 * k), m);
      s.bar(a, b, turned(side, d, turn), wide * w, deep * .577, m);
      s.bar(a, b, turned(side, d, -turn), wide * w * .99, deep * .583, m);
   }

   /**
    * Skins a stretch of a bone. {@code up} is the way its ridge looks: a thin light line runs there and a dark one
    * opposite. {@code ground} is where it goes into the earth.
    */
   static void skin(Sculpt s, Line line, double from, double to, double piece, Sculpt.Mat body, double[] up, double ground) {
      int n = Math.max(1, (int)Math.round((to - from) / piece));
      double step = (to - from) / n;
      for (int i = 0; i < n; i++) {
         At a = line.at(from + i * step), b = line.at(from + (i + 1) * step), mid = line.at(from + (i + .5) * step);
         double[] d = Sculpt.norm(Sculpt.sub(b.p, a.p)), p = off(a.p, d, i == 0 ? 0 : -.18), q = off(b.p, d, i == n - 1 ? 0 : .18);
         double grow = .985 + .035 * chance(mid.p[0], mid.p[1], mid.p[2], 1);
         round(s, p, q, mid.side, mid.wide * grow, mid.deep * grow, tone(body, mid.p[1], ground));
         if (up != null) {
            double k = Sculpt.dot(up, d);
            double[] u = Sculpt.norm(new double[] {up[0] - d[0] * k, up[1] - d[1] * k, up[2] - d[2] * k}), v = Sculpt.cross(d, u);
            double high = reach(mid, u, d);
            if (mid.p[1] - ground > 3) {
               s.bar(off(p, u, high * .93), off(q, u, high * .93), v, mid.wide * .24, high * .2, body == HORN ? HORN : TOP);
            }
            s.bar(off(p, u, -high * .9), off(q, u, -high * .9), v, mid.wide * .4, high * .22, mid.p[1] - ground < 3 ? EARTH : body == HORN ? HOLE : UNDER);
         }
      }
   }

   /** How far the bone's skin is from its middle this way. */
   private static double reach(At at, double[] u, double[] d) {
      double[] n = Sculpt.cross(d, at.side);
      double a = Sculpt.dot(u, at.side), b = Sculpt.dot(u, n);
      return 1 / Math.sqrt(Math.pow(a / (at.wide / 2), 2) + Math.pow(b / (at.deep / 2), 2));
   }

   /** A knob: where a muscle sat, or the end of a long bone. */
   static void knob(Sculpt s, double[] c, double[] d, double[] side, double long_, double wide, double deep, Sculpt.Mat m) {
      round(s, off(c, d, -long_ / 2), off(c, d, long_ / 2), side, wide, deep, m);
      round(s, off(c, d, -long_ * .68), off(c, d, long_ * .68), turned(side, d, 24), wide * .8, deep * .8, m);
   }

   /** Holes for vessels, a hand to a door wide. */
   static void hole(Sculpt s, double[] at, double[] out, double r) {
      s.disc(at, out, r, .12, 3, HOLE);
      s.ring(at, out, r * 1.18, r * .34, .2, 6, UNDER, 0);
   }

   /** A sawn face: a smooth rind, a lattice, and the violet behind it. The only flat thing on the animal. */
   static void cut(Sculpt s, double[] c, double[] out, double[] side, double wide, double deep) {
      double[] n = Sculpt.norm(Sculpt.cross(out, side)), sd = Sculpt.norm(Sculpt.cross(n, out));
      double w = wide * .39, h = deep * .39;
      flat(s, off(c, out, .03), out, sd, wide * .8, deep * .56, .1, DEEPMARROW);
      flat(s, off(c, out, .03), out, sd, wide * .56, deep * .8, .11, DEEPMARROW);
      flat(s, off(c, out, .08), out, sd, wide * .4, deep * .4, .1, MARROW);
      int cells = Math.max(3, (int)Math.round(wide / .8));
      for (int i = 0; i <= cells; i++) {
         double u = -1 + 2.0 * i / cells, end = Math.sqrt(Math.max(.12, 1 - u * u * .8));
         double lean = .35 * (chance(c[0] + i, c[1], c[2], 3) - .5);
         double[] a = add(c, sd, u * w, n, -h * end, out, .14), b = add(c, sd, (u + lean) * w, n, h * end, out, .14);
         s.bar(a, b, sd, .1 + .08 * chance(i, c[1], c[2], 4), .1, COMB);
         double[] e = add(c, sd, -w * end, n, (u + lean * .8) * h, out, .16), f = add(c, sd, w * end, n, u * h, out, .16);
         s.bar(e, f, n, .09 + .08 * chance(i, c[2], c[1], 5), .1, COMB);
      }
      // the rind, worked smooth by the saw
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8, b = Math.PI * 2 * (i + 1) / 8;
         double[] p = add(c, sd, Math.cos(a) * wide * .455, n, Math.sin(a) * deep * .455, out, .05), q = add(c, sd, Math.cos(b) * wide * .455, n, Math.sin(b) * deep * .455, out, .05);
         s.bar(p, q, out, .26, Math.min(wide, deep) * .14, TOP);
      }
   }

   static void flat(Sculpt s, double[] c, double[] out, double[] side, double wide, double high, double thick, Sculpt.Mat m) {
      double[] n = Sculpt.norm(Sculpt.cross(out, side));
      s.bar(off(c, n, -high / 2), off(c, n, high / 2), side, wide, thick, m);
   }

   static double[] add(double[] c, double[] a, double u, double[] b, double v, double[] o, double w) {
      return new double[] {c[0] + a[0] * u + b[0] * v + o[0] * w, c[1] + a[1] * u + b[1] * v + o[1] * w, c[2] + a[2] * u + b[2] * v + o[2] * w};
   }

   /** A plate over four corners, its outer face through them, {@code out} the side it is seen from. */
   static void plate(Sculpt s, double[] a, double[] b, double[] c, double[] d, double[] inside, double thick, Sculpt.Mat m) {
      double[] mid = new double[3], du = new double[3], dv = new double[3];
      for (int i = 0; i < 3; i++) {
         mid[i] = (a[i] + b[i] + c[i] + d[i]) / 4;
         du[i] = (b[i] + c[i] - a[i] - d[i]) / 2;
         dv[i] = (d[i] + c[i] - a[i] - b[i]) / 2;
      }
      double lu = Math.sqrt(Sculpt.dot(du, du)), lv = Math.sqrt(Sculpt.dot(dv, dv));
      if (lu < .05 || lv < .05) {
         return;
      }
      double[] n = Sculpt.norm(Sculpt.cross(du, dv));
      if (Sculpt.dot(n, Sculpt.sub(inside, mid)) > 0) {
         n = new double[] {-n[0], -n[1], -n[2]};
      }
      double[] u = Sculpt.norm(du), c0 = off(mid, n, -thick / 2 + .06 * (chance(mid[0], mid[1], mid[2], 8) - .5));
      double over = Math.min(lu, .5) * .5 + lu * .02;
      s.bar(off(c0, u, -lu / 2 - over / 2), off(c0, u, lu / 2 + over / 2), dv, lv + Math.min(lv, .5) * .5 + .04 * lv, thick, m);
   }

   // ---------------------------------------------------------------- the vertebrae

   /** One of the back's bones: a spool with a sail above and a wing to each side. */
   static void vertebra(Sculpt s, double[] c, double[] axis, double[] up, double wide, double length, double sail, double wing, boolean near, Sculpt.Mat m) {
      double[] x = Sculpt.norm(Sculpt.cross(up, axis)), u = Sculpt.norm(Sculpt.cross(axis, x));
      double h = length / 2;
      round(s, off(c, axis, -h * .72), off(c, axis, h * .72), x, wide * .74, wide * .7, m);
      for (int k = -1; k <= 1; k += 2) {
         round(s, off(c, axis, k * h * .56), off(c, axis, k * h * .93), x, wide, wide * .94, m);
      }
      double[] low = off(c, u, -wide * .42);
      s.bar(off(low, axis, -h * .8), off(low, axis, h * .8), x, wide * .3, wide * .16, UNDER);
      // the sail leans back
      double[] root = add(c, u, wide * .34, axis, -h * .05, x, 0), top = add(c, u, wide * .46 + sail, axis, -h * .75 - sail * .22, x, 0), half = Sculpt.mix(root, top, .55);
      s.bar(root, half, axis, length * .56, wide * .15, m);
      s.bar(Sculpt.mix(root, top, .4), Sculpt.mix(root, top, .8), axis, length * .42, wide * .12, m);
      s.bar(Sculpt.mix(root, top, .7), top, axis, length * .3, wide * .1, m);
      s.bar(off(root, axis, h * .1), Sculpt.mix(root, top, .3), axis, length * .8, wide * .3, m);
      s.bar(Sculpt.mix(root, top, .93), Sculpt.mix(root, top, 1.04), axis, length * .34, wide * .14, TOP);
      for (int k = -1; k <= 1; k += 2) {
         double[] a = add(c, x, k * wide * .3, u, wide * .2, axis, 0), b = add(c, x, k * (wide * .5 + wing), u, wide * .34 + wing * .12, axis, -h * .3);
         s.bar(a, b, axis, length * .42, wide * .17, m);
         if (near) {
            s.bar(Sculpt.mix(a, b, .8), off(b, x, k * wide * .04), axis, length * .5, wide * .22, TOP);
            double[] j = add(c, x, k * wide * .3, u, wide * .42, axis, h * .85);
            round(s, off(j, axis, -h * .5), off(j, axis, h * .4), x, wide * .24, wide * .26, m);
         }
      }
      if (near) {
         hole(s, add(c, x, wide * .375, u, -wide * .04, axis, 0), x, wide * .06);
         hole(s, add(c, x, -wide * .375, u, wide * .03, axis, h * .1), new double[] {-x[0], -x[1], -x[2]}, wide * .05);
      }
   }

   // ---------------------------------------------------------------- shapes, each round its own place

   static final double[] SKULL_AT = {0, 14, 28}, NECK_AT = {0, 30, -4}, HIP_AT = {0, 24, -67};

   static double[] pairAt(int i) {
      return new double[] {0, 27, PAIRS[i]};
   }

   /** One pair of ribs with the back's bone over them, and what the quarry has left of it. */
   static void pair(SculptProps s, int i) {
      double[] at = pairAt(i);
      s.blocksAt(-at[0], -at[1], -at[2], 0);
      double z = PAIRS[i], slope = (back(z + 1) - back(z - 1)) / 2;
      double[] axis = Sculpt.norm(new double[] {0, slope, 1}), up = {0, 1, 0};
      vertebra(s, new double[] {0, back(z), z}, axis, up, 8, 6.3, 5.2 - Math.abs(i - 3) * .35, 1.4, true, BODY);
      // gristle turned to stone between two of them
      s.disc(new double[] {0, back(z - 3.5), z - 3.5}, axis, 3.1, .9, 5, UNDER);
      for (int side = -1; side <= 1; side += 2) {
         Line rib = rib(i, side);
         double[] out = {side, .1, 0};
         if (stands(i, side)) {
            skin(s, rib, 0, rib.length, 3.6, BODY, out, 0);
         } else {
            boolean falls = side > 0 && i == FALLS;
            double low = falls ? along(rib, SAWN) : along(rib, 2.6), high = falls ? low + FALLING : rib.length - 7;
            skin(s, rib, 0, low, 3, BODY, out, 0);
            stub(s, rib.at(low), 1);
            skin(s, rib, high, rib.length, 3.4, BODY, out, 0);
            stub(s, rib.at(high), -1);
         }
         // the collar where it meets the back, and the scar of a muscle
         At top = rib.at(rib.length - 3.4), scar = rib.at(rib.length * .46);
         knob(s, top.p, top.d, top.side, 2.2, top.wide * 1.12, top.deep * 1.25, BODY);
         if (stands(i, side)) {
            knob(s, scar.p, scar.d, scar.side, 2.6, scar.wide * 1.07, scar.deep * 1.16, BODY);
            for (int k = 0; k < 3; k++) {
               At h = rib.at(rib.length * (.16 + .27 * k + .05 * chance(i, side, k, 9)));
               double[] n = Sculpt.cross(h.d, h.side);
               double f = n[0] * side < 0 ? 1 : -1;
               hole(s, off(h.p, n, f * h.deep * .5), new double[] {n[0] * f, n[1] * f, n[2] * f}, .16 + .14 * chance(k, i, side, 10));
            }
         }
      }
      tidy(s);
   }

   private static void stub(Sculpt s, At at, int way) {
      double[] out = {at.d[0] * way, at.d[1] * way, at.d[2] * way};
      cut(s, at.p, out, at.side, at.wide, at.deep);
   }

   /** How far along a rib this height is. */
   static double along(Line rib, double y) {
      for (double l = 0; l < rib.length; l += .1) {
         if (rib.at(l).p[1] >= y) {
            return l;
         }
      }
      return rib.length;
   }

   /** Where the three pieces of the falling rib begin and end along it, with the two that go to dust between them. */
   static final double[] BREAKS = {0, 8, 13, 21, 26, 34};

   static final double[] FALL_AT = {36, SAWN, -40};

   /** The middle of one of the five pieces while it still stands. */
   static double[] piece(int k) {
      Line rib = rib(FALLS, 1);
      return rib.at(along(rib, SAWN) + (BREAKS[k] + BREAKS[k + 1]) / 2).p;
   }

   /** The way that piece runs while it stands: degrees over the level, towards the east. */
   static double pieceTurn(int k) {
      Line rib = rib(FALLS, 1);
      double low = along(rib, SAWN);
      double[] a = rib.at(low + BREAKS[k]).p, b = rib.at(low + BREAKS[k + 1]).p;
      return Math.toDegrees(Math.atan2(b[1] - a[1], b[0] - a[0]));
   }

   static void falling(SculptProps s) {
      s.blocksAt(-FALL_AT[0], -FALL_AT[1], -FALL_AT[2], 0);
      Line rib = rib(FALLS, 1);
      double low = along(rib, SAWN);
      for (int k = 0; k < 5; k++) {
         s.bone("p" + k, "root", piece(k));
         double from = low + BREAKS[k], to = low + BREAKS[k + 1];
         skin(s, rib, from, to, 2.7, BODY, new double[] {1, .1, 0}, 0);
         if (k % 2 == 0) {
            stub(s, rib.at(from), -1);
            stub(s, rib.at(to), 1);
            for (int j = 0; j < 5; j++) {
               At e = rib.at(j < 2 ? from + .2 : to - .2);
               double[] n = turned(e.side, e.d, j * 72 + 20);
               s.shard(off(off(e.p, n, .7), e.d, 0), add(e.p, n, .9 + .3 * (j & 1), e.d, (j < 2 ? -1 : 1) * (.7 + .4 * (j & 1)), e.side, 0), .5, COMB);
            }
         }
      }
      tidy(s);
   }

   static void neck(SculptProps s) {
      s.blocksAt(-NECK_AT[0], -NECK_AT[1], -NECK_AT[2], 0);
      for (int i = 0; i < 7; i++) {
         At a = NECK.at(NECK.length * (i + .5) / 7);
         double[] up = {0, -a.d[2], a.d[1]};
         double[] back = {-a.d[0], -a.d[1], -a.d[2]};
         vertebra(s, a.p, back, up[1] < 0 ? new double[] {0, -up[1], -up[2]} : up, a.wide, NECK.length / 7 * .9, 2.6 + i * .3, 1.2, true, BODY);
         At b = NECK.at(NECK.length * (i + 1) / 7);
         s.disc(b.p, b.d, a.wide * .37, .8, 4, UNDER);
      }
      tidy(s);
   }

   static void hips(SculptProps s) {
      s.blocksAt(-HIP_AT[0], -HIP_AT[1], -HIP_AT[2], 0);
      for (int side = -1; side <= 1; side += 2) {
         Line ring = hip(side);
         skin(s, ring, 0, ring.length, 3.8, BODY, new double[] {side * .55, .6, .6}, 0);
         // the crest, and the cup the leg stood in
         At crest = ring.at(ring.length * .17);
         for (int i = 0; i < 6; i++) {
            At a = ring.at(ring.length * (.08 + .045 * i)), b = ring.at(ring.length * (.08 + .045 * (i + 1)));
            double[] n = {side * .25, 1, .35};
            s.bar(off(a.p, n, 1.5), off(b.p, n, 1.6), n, 2.6 - Math.abs(i - 2.5) * .35, 1.5, i % 2 == 0 ? TOP : BODY);
         }
         At cup = ring.at(ring.length * .47);
         double[] out = Sculpt.norm(new double[] {side, .1, .55});
         double[] c = off(cup.p, out, 1.5);
         s.ring(c, out, 3.1, 1.1, 1.6, 12, BODY, 0);
         s.ring(off(c, out, .5), out, 3.0, .5, 1, 12, TOP, 0);
         s.disc(off(c, out, .1), out, 2.7, .4, 6, OLD);
         s.disc(off(c, out, .35), out, 1.3, .3, 5, HOLE);
         At foot = ring.at(ring.length * .605);
         knob(s, off(foot.p, new double[] {0, 1, 0}, .4), new double[] {side * .4, 0, -.9}, new double[] {1, 0, 0}, 5, 5.4, 3.6, EARTH);
         hole(s, off(crest.p, new double[] {0, -.3, .95}, crest.wide * .3), new double[] {0, -.3, .95}, .5);
      }
      // the bones of the back that run through it
      for (int i = 0; i < 3; i++) {
         At a = TAIL.at(3.4 + i * 6.2);
         vertebra(s, a.p, new double[] {-a.d[0], -a.d[1], -a.d[2]}, Sculpt.norm(new double[] {0, .75, -.6}), 7.8, 5.6, 3.4 - i * .6, 1.6, true, BODY);
      }
      double y = back(-61);
      vertebra(s, new double[] {0, y - 1.6, -58.6}, Sculpt.norm(new double[] {0, .5, 1}), new double[] {0, 1, 0}, 7.8, 5.4, 3.4, 1.4, true, BODY);
      tidy(s);
   }

   /** The tail, in the hall's shape: parts of five bones, each lit by its own place. */
   static void tail(SculptProps s) {
      double at = 21;
      for (int i = 0; at < TAIL.length - 1; i++) {
         At a = TAIL.at(at);
         double length = Math.max(1.5, a.wide * .86);
         a = TAIL.at(at + length / 2);
         if (i % 4 == 0) {
            s.bone("tail" + i / 4, "root", a.p);
         }
         double[] back = {-a.d[0], -a.d[1], -a.d[2]};
         vertebra(s, a.p, back, new double[] {0, 1, 0}, a.wide, length * .95, a.wide * .5, a.wide * .24, a.wide > 4.8, a.p[1] < 6.8 && a.p[0] > 60 || a.p[2] > 0 ? OLD : BODY);
         at += length;
      }
   }

   static void arm(SculptProps s) {
      double[] up = {0, 1, 0};
      s.bone("armA", "root", null);
      skin(s, HUMERUS, 0, HUMERUS.length, 3.4, BODY, up, 0);
      At e = HUMERUS.at(HUMERUS.length - 1.6), h = HUMERUS.at(1.4);
      knob(s, e.p, new double[] {0, 0, 1}, up, 4.4, 5.6, 4.6, BODY);
      knob(s, h.p, h.d, h.side, 3.4, 7.6, 6.8, BODY);
      s.bone("armB", "root", null);
      skin(s, BLADE, 0, BLADE.length, 3.2, BODY, new double[] {-1, 0, 0}, 0);
      At spine = BLADE.at(6), spine2 = BLADE.at(BLADE.length - 2);
      s.bar(off(spine.p, new double[] {-1, 0, 0}, 1.3), off(spine2.p, new double[] {-1, .3, 0}, 1.4), new double[] {-1, 0, 0}, 2, .8, TOP);
      s.bone("armC", "root", null);
      skin(s, RADIUS, 0, RADIUS.length / 2, 3.4, BODY, up, 0);
      s.bone("armD", "root", null);
      skin(s, RADIUS, RADIUS.length / 2, RADIUS.length, 3.4, BODY, up, -1);
      s.bone("armE", "root", null);
      skin(s, ULNA, 0, ULNA.length / 2, 3.4, BODY, up, 0);
      s.bone("armF", "root", null);
      skin(s, ULNA, ULNA.length / 2, ULNA.length, 3.4, BODY, up, -1);
      // the wrist's pebbles, and five fingers with a claw to each
      s.bone("hand", "root", null);
      double[][] wrist = {{-54.5, 1.2, 32.4, 3.2}, {-51, 1.3, 33, 3.4}, {-47.8, 1, 32, 2.8}, {-53, .9, 35, 2.6}, {-49.4, 1, 35.2, 2.7}};
      for (double[] w : wrist) {
         knob(s, new double[] {w[0], w[1], w[2]}, Sculpt.norm(new double[] {.4, .1, 1}), new double[] {1, 0, 0}, w[3] * .8, w[3], w[3] * .8, OLD);
      }
      double[][] tips = {{-66, 51}, {-59.5, 57}, {-51.5, 58.5}, {-43.5, 54.5}, {-37.5, 40}};
      for (int f = 0; f < 5; f++) {
         double sx = -54.6 + f * 1.9, sz = 36 - (f == 4 ? 2.5 : 0), ex = tips[f][0], ez = tips[f][1];
         Line line = finger(sx, sz, ex, ez, f);
         s.bone("finger" + f, "root", null);
         skin(s, line, 0, line.length * .66, 3, OLD, up, -1.4);
         for (double k : new double[] {.02, .34, .64}) {
            At j = line.at(line.length * k);
            knob(s, j.p, j.d, j.side, 1.6, j.wide * 1.3, j.deep * 1.3, OLD);
         }
         skin(s, line, line.length * .66, line.length, 2.2, HORN, up, -8);
      }
   }

   static Line finger(double sx, double sz, double ex, double ez, int f) {
      double mx = sx + (ex - sx) * .34, mz = sz + (ez - sz) * .34, nx = sx + (ex - sx) * .64, nz = sz + (ez - sz) * .64;
      return new Line(row(sx, .9, sz, 2.4, 2.2, 1, 0, 0), row(mx, 2.6 + (f % 2) * .3, mz, 1.8, 1.7, 1, 0, 0), row(nx, 2.3, nz, 2, 2, 1, 0, 0), row(sx + (ex - sx) * .82, 2.5, sz + (ez - sz) * .82, 1.5, 1.7, 1, 0, 0), row(ex, .1, ez, .3, .3, 1, 0, 0));
   }

   static void wings(SculptProps s) {
      for (int side = -1; side <= 1; side += 2) {
         for (int k = 0; k < 3; k++) {
            Line line = finger(side, k);
            for (int i = 0; i < 4; i++) {
               s.bone("wing" + side + k + i, "root", null);
               skin(s, line, line.length * i / 4, line.length * (i + 1) / 4, 5.2, OLD, new double[] {0, 1, 0}, -40);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the skull

   /** Half of the skull from above the nose round to the edge of the upper jaw, at places from the snout back. */
   private static final double[] SKULL_Z = {48, 46, 42, 37, 32, 28, 24, 19, 14, 9.5};
   private static final double[][][] SKULL = {{{0, 15.4}, {1, 15.3}, {1.9, 14.8}, {2.6, 14}, {2.8, 13.1}, {2.4, 12.3}}, {{0, 17}, {1.6, 16.9}, {3, 16.2}, {4.2, 14.9}, {4.7, 13.4}, {4.4, 11.9}},
      {{0, 18.5}, {2, 18.3}, {3.9, 17.2}, {5.2, 15.4}, {5.7, 13.6}, {5.3, 11.7}}, {{0, 17.8}, {2, 17.5}, {3.8, 16.6}, {5.4, 15.2}, {6.2, 13.6}, {5.9, 11.6}},
      {{0, 19.4}, {2.2, 19.1}, {4.2, 18}, {6.2, 16.2}, {7.6, 14.2}, {7.2, 11.6}}, {{0, 23.4}, {2.6, 23.4}, {4.8, 22.4}, {7.6, 17.6}, {10, 15}, {9.2, 11.6}},
      {{0, 27.4}, {3.4, 28}, {7.4, 28.9}, {13.6, 19.4}, {13.4, 15.6}, {11.4, 11.2}}, {{0, 29.4}, {4.4, 29.7}, {9, 29.2}, {15.4, 22}, {16.6, 17}, {13.4, 11}},
      {{0, 28.8}, {4.4, 28.8}, {8.8, 27.6}, {13.6, 23}, {15.4, 17}, {13, 10.4}}, {{0, 26}, {4, 25.8}, {7.8, 24.4}, {11.4, 20.6}, {12.4, 15.6}, {10.8, 11}}};
   /** The middle of an eye socket, the way it looks, and its size. */
   static final double[] SOCKET = {11, 23.4, 26.4}, LOOKS = Sculpt.norm(new double[] {.58, .04, .81});

   private static double[] skull(int st, int i, int side) {
      return new double[] {side * SKULL[st][i][0], SKULL[st][i][1], SKULL_Z[st]};
   }

   static void skull(SculptProps s) {
      s.blocksAt(-SKULL_AT[0], -SKULL_AT[1], -SKULL_AT[2], 0);
      for (int side = -1; side <= 1; side += 2) {
         for (int st = 0; st + 1 < SKULL_Z.length; st++) {
            for (int i = 0; i + 1 < 6; i++) {
               // the sockets stay open
               if (i == 2 && (st == 4 || st == 5 || st == 6) || i == 3 && st == 5) {
                  continue;
               }
               double[] a = skull(st, i, side), b = skull(st + 1, i, side), c = skull(st + 1, i + 1, side), d = skull(st, i + 1, side);
               double[] in = {0, 15.5, (SKULL_Z[st] + SKULL_Z[st + 1]) / 2};
               double long_ = Math.abs(SKULL_Z[st + 1] - SKULL_Z[st]);
               Sculpt.Mat m = i == 0 ? TOP : i == 4 ? OLD : BODY;
               if (long_ > 4.4) {
                  double[] ab = Sculpt.mix(a, b, .5), dc = Sculpt.mix(d, c, .5);
                  double bulge = .18;
                  double[] out = Sculpt.norm(Sculpt.sub(Sculpt.mix(ab, dc, .5), in));
                  ab = off(ab, out, bulge);
                  dc = off(dc, out, bulge);
                  plate(s, a, ab, dc, d, in, 1.5, m);
                  plate(s, ab, b, c, dc, in, 1.6, m);
               } else {
                  plate(s, a, b, c, d, in, 1.55, m);
               }
            }
         }
         this_side(s, side);
      }
      // the seam along the crown, wandering, and the ridge of the nose
      double[] last = null;
      for (int i = 0; i < 26; i++) {
         double z = 45.4 - i * 1.4, x = .5 * Math.sin(i * 1.9) + .25 * Math.sin(i * 4.1);
         double[] p = {x, crown(z) + .04, z};
         if (last != null) {
            s.bar(last, p, new double[] {1, 0, 0}, .22, .16, HOLE);
         }
         last = p;
      }
      for (int side = -1; side <= 1; side += 2) {
         last = null;
         for (int i = 0; i < 11; i++) {
            double x = side * (.6 + i * .92), z = 23.4 + .7 * Math.sin(i * 2.3) - i * .25;
            double[] p = {x, 28.72 + .012 * i + (i > 7 ? -.1 * (i - 7) : 0), z};
            if (last != null) {
               s.bar(last, p, new double[] {0, 0, 1}, .2, .4, HOLE);
            }
            last = p;
         }
      }
      // knobs down the nose
      double[][] boss = {{41.5, 1.5}, {37.4, 1.2}, {33.6, 1.5}, {30.2, 1.9}, {27, 2.2}};
      for (double[] b : boss) {
         double y = crown(b[0]);
         s.shard(new double[] {0, y - .5, b[0] + b[1] * .5}, new double[] {0, y + b[1] * .95, b[0] - b[1] * .55}, b[1] * .95, BODY);
      }
      // the end of the nose: two bones that meet in a cleft, the lip turned over their teeth
      for (int k = -1; k <= 1; k += 2) {
         knob(s, new double[] {k * 1.35, 13.9, 47.6}, Sculpt.norm(new double[] {k * .25, .15, 1}), new double[] {1, 0, 0}, 1.5, 2.5, 2.7, BODY);
         round(s, new double[] {k * .3, 12.5, 48.5}, new double[] {k * 3.3, 12.4, 47.2}, new double[] {0, 0, 1}, 1.1, 1, OLD);
         s.bar(new double[] {k * .5, 15.2, 48.2}, new double[] {k * 1.2, 16.9, 46.4}, new double[] {1, 0, 0}, .9, .7, TOP);
         hole(s, new double[] {k * 1.7, 13.5, 48.62}, new double[] {k * .25, .15, 1}, .2);
      }
      // the back of the head: where the neck went in
      double[] hole = {0, 19, 9.6}, north = {0, -.05, -1};
      s.disc(new double[] {0, 20.4, 10.8}, north, 7.6, 1.4, 8, OLD);
      s.disc(new double[] {0, 20, 10.4}, north, 5.6, 1.8, 7, BODY);
      s.ring(hole, north, 3.6, 1, 1.4, 10, TOP, 0);
      s.disc(off(hole, north, .1), north, 3.2, .3, 6, HOLE);
      palate(s);
      upperTeeth(s);
      eye(s);
      human(s);
      tidy(s);
   }

   /** The height of the skull's middle line. */
   static double crown(double z) {
      for (int i = 0; i + 1 < SKULL_Z.length; i++) {
         if (z <= SKULL_Z[i] && z >= SKULL_Z[i + 1]) {
            return SKULL[i][0][1] + (SKULL[i + 1][0][1] - SKULL[i][0][1]) * (SKULL_Z[i] - z) / (SKULL_Z[i] - SKULL_Z[i + 1]);
         }
      }
      return z > SKULL_Z[0] ? SKULL[0][0][1] : SKULL[SKULL_Z.length - 1][0][1];
   }

   private static void this_side(SculptProps s, int k) {
      double[] c = {k * SOCKET[0], SOCKET[1], SOCKET[2]}, out = {k * LOOKS[0], LOOKS[1], LOOKS[2]};
      // the socket: a deep dark bowl, a thick rim, the brow over it
      double[] x = Sculpt.norm(Sculpt.cross(new double[] {0, 1, 0}, out)), u = Sculpt.cross(out, x);
      s.disc(off(c, out, -3.4), out, 4.6, .5, 7, HOLE);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12, b = Math.PI * 2 * (i + 1) / 12;
         double[] p = add(c, x, Math.cos(a) * 4.7, u, Math.sin(a) * 4.2, out, .2), q = add(c, x, Math.cos(b) * 4.7, u, Math.sin(b) * 4.2, out, .2);
         double brow = Math.max(0, Math.sin((a + b) / 2));
         s.bar(p, q, out, 2 + brow * 1.5, 1.5 + brow * .7, brow > .5 ? TOP : BODY);
         double[] m = Sculpt.mix(p, q, .5), in = Sculpt.norm(Sculpt.sub(c, m));
         double[] deep = add(m, in, .5, out, -1.8, out, 0);
         s.bar(off(deep, Sculpt.norm(Sculpt.sub(q, p)), -1.5), off(deep, Sculpt.norm(Sculpt.sub(q, p)), 1.5), out, 3.8, .5, i > 6 ? UNDER : HOLE);
      }
      // the brow runs back to the horn, the cheek runs back to the jaw's joint
      Line brow = new Line(row(k * 4.6, 25.4, 31.6, 1.6, 1.4, 1, 0, 0), row(k * 8.6, 28.5, 28.8, 2.6, 2.4, 1, 0, 0), row(k * 13.6, 28.8, 25, 3.2, 2.6, 1, 0, 0), row(k * 15.4, 27, 20.6, 2.8, 2.6, 1, 0, 0), row(k * 13.4, 27, 16, 3, 3, 1, 0, 0));
      skin(s, brow, 0, brow.length, 2.6, BODY, new double[] {0, 1, .3}, -20);
      for (int i = 0; i < 4; i++) {
         At b = brow.at(brow.length * (.3 + .16 * i));
         s.shard(off(b.p, new double[] {0, 1, 0}, .4), add(b.p, new double[] {0, 1, 0}, 2.6 - i * .2, new double[] {k, 0, 0}, .5, new double[] {0, 0, -1}, 1.5), 1.2, HORN);
      }
      Line cheek = new Line(row(k * 10.4, 16.4, 31, 2.2, 1.8, 0, 1, 0), row(k * 13.8, 17.4, 27, 3, 2, 0, 1, 0), row(k * 16.9, 17.2, 21, 3.4, 2.2, 0, 1, 0), row(k * 17, 15, 15, 3.6, 2.4, 0, 1, 0), row(k * 14.4, 10.8, 10.8, 4, 3.4, 0, 1, 0));
      skin(s, cheek, 0, cheek.length, 2.8, BODY, new double[] {k, .5, 0}, -20);
      // the window behind the eye
      double[] w = {k * 15.6, 21.6, 16.4}, wo = Sculpt.norm(new double[] {k, .35, 0});
      s.disc(w, wo, 1.9, .9, 5, HOLE);
      s.ring(off(w, wo, .2), wo, 2.3, .8, 1.1, 9, BODY, 0);
      // nostril and the hollow before the eye
      double[] n = {k * 2.75, 16.35, 45.6}, no = Sculpt.norm(new double[] {k * .5, .5, .72});
      s.disc(n, no, 1.15, .7, 5, HOLE);
      s.disc(add(n, no, .02, new double[] {k * .5, -.8, 0}, .9, no, 0), no, .95, .7, 4, HOLE);
      s.ring(off(n, no, .1), no, 1.5, .55, .9, 8, TOP, 0);
      double[] f = {k * 5.6, 17.3, 33.2}, fo = Sculpt.norm(new double[] {k * .8, .55, .1});
      s.disc(f, fo, 1.35, .5, 5, HOLE);
      s.disc(off(f, new double[] {0, .2, -1}, 1.2), fo, .95, .5, 4, HOLE);
      s.ring(f, fo, 1.7, .5, .7, 8, UNDER, .15);
      for (int i = 0; i < 6; i++) {
         double z = 43.6 - i * 2.3;
         hole(s, new double[] {k * (5.75 + i * .2), 13.4 + .4 * (i & 1), z}, new double[] {k, .1, 0}, .2 + .07 * (i % 3));
      }
      Line horn = horn(k);
      skin(s, horn, 0, horn.length, 2.4, HORN, new double[] {0, 1, .4}, -50);
      for (int i = 0; i < 7; i++) {
         At a = horn.at(1.6 + i * 2.4);
         s.ring(a.p, a.d, a.wide * .47, .5, .7, 8, i % 2 == 0 ? HORN : HOLE, 0);
      }
      At foot = horn.at(.6);
      s.ring(foot.p, foot.d, 2.9, 1.1, 1.6, 10, BODY, 0);
   }

   /** The roof of the mouth, twelve above the track: an arch with the ridges across it that a tongue knew. */
   private static void palate(SculptProps s) {
      for (int i = 0; i < 12; i++) {
         double z0 = 46 - i * 3, z1 = z0 - 3, w0 = palateHalf(z0), w1 = palateHalf(z1);
         double[] up = {0, 40, (z0 + z1) / 2};
         for (int k = -1; k <= 1; k += 2) {
            plate(s, new double[] {0, 13.4, z0}, new double[] {0, 13.4, z1}, new double[] {k * w1 * .5, 13, z1}, new double[] {k * w0 * .5, 13, z0}, up, .8, UNDER);
            plate(s, new double[] {k * w0 * .5, 13, z0}, new double[] {k * w1 * .5, 13, z1}, new double[] {k * w1, 11.9, z1}, new double[] {k * w0, 11.9, z0}, up, .8, i % 3 == 1 ? OLD : UNDER);
            if (i < 11) {
               double z = z0 - 1.2;
               s.bar(new double[] {k * .5, 13.1, z}, new double[] {k * w0 * .48, 12.72, z - 1.1}, new double[] {0, 0, 1}, .7, .5, OLD);
               s.bar(new double[] {k * w0 * .46, 12.75, z - 1.05}, new double[] {k * w0 * .86, 12.0, z - 1.5}, new double[] {0, 0, 1}, .6, .5, OLD);
            }
         }
      }
      s.bar(new double[] {0, 13.05, 45}, new double[] {0, 13.05, 12}, new double[] {1, 0, 0}, .5, .5, OLD);
      for (int k = -1; k <= 1; k += 2) {
         // the two holes at the back of the palate, and the gum's edge
         s.disc(new double[] {k * 2.7, 12.72, 17.5}, new double[] {k * -.2, -1, 0}, 1.4, .3, 5, HOLE);
         s.ring(new double[] {k * 2.7, 12.66, 17.5}, new double[] {k * -.2, -1, 0}, 1.6, .4, .5, 8, BODY, 0);
         for (int i = 0; i < 8; i++) {
            double z0 = 45 - i * 4, z1 = z0 - 4.2;
            s.bar(new double[] {k * (palateHalf(z0) + .3), 11.8, z0}, new double[] {k * (palateHalf(z1) + .3), 11.7, z1}, new double[] {1, 0, 0}, 1.9, 1.3, i % 2 == 0 ? OLD : BODY);
         }
      }
   }

   private static double palateHalf(double z) {
      return z > 44 ? 4.1 : z > 30 ? 5 + (44 - z) * .15 : 7.1 + Math.min(3, (30 - z) * .2);
   }

   /** Where the teeth are, counted from the front: z, length, thickness. */
   private static final double[][] UPPER = {{45.4, 4.4, 1.3}, {42.4, 6.6, 1.9}, {39, 4, 1.4}, {35.6, 5.2, 1.6}, {32, 3.7, 1.3}, {28.6, 4.3, 1.4}, {25.4, 3.1, 1.2}, {22.4, 2.8, 1.1}},
      LOWER = {{44, 3.6, 1.3}, {40.6, 4.8, 1.6}, {37.2, 3.1, 1.2}, {33.8, 3.7, 1.3}, {30.2, 2.8, 1.1}, {27, 3, 1.1}, {23.8, 2.2, 1}, {21, 2, .9}};

   private static void upperTeeth(SculptProps s) {
      for (int k = -1; k <= 1; k += 2) {
         for (int i = 0; i < UPPER.length; i++) {
            double z = UPPER[i][0], x = k * (palateHalf(z) + .15);
            s.bone("tooth" + (k < 0 ? "a" : "b") + i, "root", new double[] {x, 11.6, z});
            if (i == (k < 0 ? 4 : 2)) {
               // gone: an empty socket, and in one of them somebody keeps a lamp
               s.ring(new double[] {x, 11, z}, new double[] {0, 1, 0}, .9, .5, .7, 7, UNDER, 0);
               s.disc(new double[] {x, 11.05, z}, new double[] {0, 1, 0}, .75, .3, 4, HOLE);
               if (k < 0) {
                  lamp(s, new double[] {x, 10.6, z}, .8);
               }
               continue;
            }
            tooth(s, new double[] {x, 11.7, z}, new double[] {k * (Math.abs(x) - .5), 11.4 - UPPER[i][1], z - UPPER[i][1] * .2}, UPPER[i][2]);
         }
      }
      s.bone("root", "", null);
   }

   static void tooth(Sculpt s, double[] root, double[] tip, double wide) {
      double[] d = Sculpt.norm(Sculpt.sub(tip, root)), last = off(root, d, -.4);
      s.ring(off(root, d, .1), d, wide * .6, wide * .26, wide * .42, 8, BODY, 0);
      int n = 6;
      for (int i = 1; i <= n; i++) {
         double t = i / (double)n, bow = Math.sin(t * Math.PI) * wide * .2;
         double[] p = Sculpt.mix(root, tip, t);
         p = new double[] {p[0] + Math.signum(root[0]) * bow * .7, p[1], p[2] + bow};
         double w = wide * (i == 1 ? 1.02 : Math.pow(1 - (t - .5 / n) * .93, .72));
         round(s, off(last, d, -.06 * wide), p, new double[] {0, 0, 1}, w, w * .84, i == 1 ? ROOT : TOOTH);
         last = p;
      }
   }

   /** What is in the west eye at the very end: a light as wide as a cart, and a slit. Hidden until then. */
   private static void eye(SculptProps s) {
      for (int k = -1; k <= 1; k += 2) {
         String n = k < 0 ? "W" : "E";
         double[] out = {k * LOOKS[0], LOOKS[1], LOOKS[2]}, c = off(new double[] {k * SOCKET[0], SOCKET[1], SOCKET[2]}, out, -2.2);
         double[] x = Sculpt.norm(Sculpt.cross(new double[] {0, 1, 0}, out)), u = Sculpt.cross(out, x);
         s.bone("eye" + n, "root", c);
         s.disc(c, out, 2.5, .5, 9, DEEPMARROW);
         s.disc(off(c, out, .2), out, 2.0, .5, 8, MARROW);
         s.disc(off(c, out, .36), out, 1.25, .4, 7, Sculpt.EYE);
         for (int i = 0; i < 14; i++) {
            double a = Math.PI * 2 * (i + .4 * chance(i, k, 0, 2)) / 14;
            s.bar(add(c, x, Math.cos(a) * 1.0, u, Math.sin(a) * 1.0, out, .52), add(c, x, Math.cos(a) * 2.2, u, Math.sin(a) * 2.2, out, .42), out, .1, .13, i % 2 == 0 ? DEEPMARROW : Sculpt.VIAL);
         }
         s.bone("slit" + n, "eye" + n, off(c, out, .6));
         s.bar(add(c, u, -2.1, out, .62, x, 0), add(c, u, 2.1, out, .62, x, 0), x, .62, .2, HOLE);
         s.bar(add(c, u, -1.5, out, .64, x, 0), add(c, u, 1.5, out, .64, x, 0), x, 1.05, .2, HOLE);
         // the dark that comes down over it: six slats, each hung from the last
         s.bone("lid" + n, "root", add(c, u, 3.4, out, 1.1, x, 0));
         for (int i = 0; i < 6; i++) {
            s.bar(add(c, x, -3.6, u, 3.0 - i * 1.05, out, 1.05 + .06 * i), add(c, x, 3.6, u, 3.0 - i * 1.05, out, 1.05 + .06 * i), u, 1.2, .3, HOLE);
         }
      }
      s.bone("root", "", null);
   }

   /** Small true things, to measure it by: a chair and a cup on the snout, a ladder to them, a jacket on a tooth, a brass one. */
   private static void human(SculptProps s) {
      double y = crown(41.6) + .02;
      double cx = 1.5, cz = 41.6;
      y -= .25;
      for (int i = 0; i < 4; i++) {
         double x = cx + (i < 2 ? -.24 : .24), z = cz + (i % 2 == 0 ? -.24 : .24);
         s.bar(new double[] {x, y, z}, new double[] {x, y + (i % 2 == 0 ? 1.1 : .5), z}, new double[] {1, 0, 0}, .07, .07, Sculpt.OAK);
      }
      s.part(cx - .3 - SKULL_AT[0], y + .46 - SKULL_AT[1], cz - .3 - SKULL_AT[2], cx + .3 - SKULL_AT[0], y + .54 - SKULL_AT[1], cz + .3 - SKULL_AT[2], Sculpt.SPRUCE);
      for (int i = 0; i < 2; i++) {
         s.bar(new double[] {cx - .25, y + .8 + i * .24, cz - .24}, new double[] {cx + .25, y + .8 + i * .24, cz - .24}, new double[] {0, 1, 0}, .12, .05, Sculpt.SPRUCE);
      }
      s.disc(new double[] {cx + .7, y + .1, cz + .1}, new double[] {0, 1, 0}, .1, .2, 4, Sculpt.STEEL);
      lamp(s, new double[] {cx - .8, y + .5, cz - .3}, .7);
      ladder(s, new double[] {9.4, 0, 43.2}, new double[] {6.3, 14, 43.2}, new double[] {0, 0, 1});
      ladder(s, new double[] {6.2, 13.9, 43.2}, new double[] {2.6, 18.4, 42.6}, new double[] {0, 0, 1});
      // number one of the stock list
      s.bar(new double[] {-.6, 12.95, 49.2}, new double[] {.6, 12.95, 49.2}, new double[] {0, 1, 0}, .6, .1, Sculpt.BRASS);
      s.bar(new double[] {0, 12.78, 49.28}, new double[] {0, 13.12, 49.28}, new double[] {1, 0, 0}, .08, .06, Sculpt.OLDBRASS);
      // somebody's jacket
      double[] h = {6.6, 9.2, 35.4};
      for (int i = 0; i < 5; i++) {
         s.bar(new double[] {h[0] + .1 * i - .3, h[1], h[2] + .5 + .06 * i}, new double[] {h[0] + .16 * i - .45, h[1] - .95 - .1 * (i & 1), h[2] + .62 + .07 * i}, new double[] {1, 0, 0}, .24, .1, Sculpt.LEATHER);
      }
   }

   static void lowerJaw(SculptProps s) {
      s.blocksAt(0, -2, -28, 0);
      for (int k = -1; k <= 1; k += 2) {
         Line jaw = jaw(k);
         skin(s, jaw, 0, jaw.length, 3, BODY, new double[] {0, 1, 0}, -2.4);
         // its end at the chin was cut long ago, and has healed round
         At chin = jaw.at(.2);
         double[] fore = {-chin.d[0], -chin.d[1], -chin.d[2]};
         for (int i = 0; i < 4; i++) {
            double q = Math.sqrt(1 - Math.pow((i + .6) / 4.4, 2));
            round(s, off(chin.p, fore, i * .42 - .3), off(chin.p, fore, i * .42 + .3), turned(chin.side, chin.d, i * 9), 3.8 * q, 3.6 * q, i == 3 ? BODY : OLD);
         }
         // the fork at the back, up beside the cheek
         Line fork = new Line(row(k * 12, 4, 17, 2.4, 3.4, 1, 0, 0), row(k * 13.2, 9.4, 15.4, 1.8, 3, 1, 0, 0), row(k * 14, 14.6, 15.8, 1.1, 1.8, 1, 0, 0));
         skin(s, fork, 0, fork.length, 2.6, BODY, new double[] {k, 0, 0}, -10);
         for (int i = 0; i < LOWER.length; i++) {
            double z = LOWER[i][0];
            At a = nearest(jaw, z);
            double top = a.p[1] + a.deep * .46, x = a.p[0];
            s.bone("low" + (k < 0 ? "a" : "b") + i, "root", new double[] {x, top, z});
            if (i == (k < 0 ? 5 : 3)) {
               s.ring(new double[] {x, top + .05, z}, new double[] {0, 1, 0}, .8, .5, .6, 7, UNDER, 0);
               s.disc(new double[] {x, top + .1, z}, new double[] {0, 1, 0}, .65, .3, 4, HOLE);
               continue;
            }
            tooth(s, new double[] {x, top - .2, z}, new double[] {x - k * .4, top + LOWER[i][1], z - LOWER[i][1] * .18}, LOWER[i][2]);
         }
         s.bone("root", "", null);
      }
      // the saw cuts in the west side, from one grown almost shut to one with an edge like a knife
      double[] zs = {30, 26.6, 23.4, 20.6, 18, 15.6, 13.4};
      Line jaw = jaw(-1);
      for (int i = 0; i < 7; i++) {
         At a = nearest(jaw, zs[i]);
         double face = a.p[0] + a.wide * .49, y = i == 0 ? 2.1 : a.p[1] + .3, heal = 1 - i / 6.0, high = i == 0 ? 1.7 : Math.min(2.6, a.deep * .6);
         double[] east = {1, .1, 0};
         s.bar(new double[] {face - .02, y - high * .5, zs[i] + .5}, new double[] {face - .02, y + high * .5, zs[i] - .6}, new double[] {0, 0, 1}, .2 + .26 * (1 - heal), .3, HOLE);
         if (i > 2) {
            s.bar(new double[] {face + .02, y - high * .4, zs[i] + .42}, new double[] {face + .02, y + high * .36, zs[i] - .46}, new double[] {0, 0, 1}, .07 + .05 * i, .3, i > 4 ? MARROW : DEEPMARROW);
         }
         for (int side = -1; side <= 1; side += 2) {
            // the lips: swollen where it lived longest
            for (int j = 0; j < 4; j++) {
               double t = -.5 + j / 4.0, wide = .12 + .3 * heal * (.7 + .5 * chance(i, j, side, 6));
               double[] p = {face + .04, y + high * t, zs[i] - 1.1 * t + side * (.2 + wide * .55)}, q = {face + .04, y + high * (t + .27), zs[i] - 1.1 * (t + .27) + side * (.2 + wide * .5)};
               s.bar(p, q, east, wide, .16 + .34 * heal, heal > .7 ? BODY : OLD);
            }
         }
      }
      // an iron wedge left in the oldest, half swallowed
      At w = nearest(jaw, 30);
      double f = w.p[0] + w.wide * .49;
      s.bar(new double[] {f - .3, 2.3, 30}, new double[] {f + .5, 2.42, 29.9}, new double[] {0, 1, 0}, .55, .2, Sculpt.IRON);
      s.bar(new double[] {f + .42, 2.42, 29.9}, new double[] {f + .58, 2.44, 29.88}, new double[] {0, 1, 0}, .68, .34, Sculpt.IRON);
      s.bar(new double[] {f + .05, 2.0, 30.3}, new double[] {f + .22, 2.75, 29.75}, new double[] {1, 0, 0}, .34, .4, TOP);
      tidy(s);
   }

   private static At nearest(Line line, double z) {
      At best = line.at(0);
      for (double l = 0; l < line.length; l += .15) {
         At a = line.at(l);
         if (Math.abs(a.p[2] - z) < Math.abs(best.p[2] - z)) {
            best = a;
         }
      }
      return best;
   }

   // ---------------------------------------------------------------- small things used everywhere

   /** A carbide lamp: a brass pot, a dish behind, one hard star of flame. In blocks, about half a block high at size 1. */
   static void lamp(Sculpt s, double[] at, double size) {
      double x = at[0], y = at[1], z = at[2];
      s.disc(new double[] {x, y - .28 * size, z}, new double[] {0, 1, 0}, .2 * size, .34 * size, 5, Sculpt.BRASS);
      s.disc(new double[] {x, y - .06 * size, z}, new double[] {0, 1, 0}, .13 * size, .16 * size, 4, Sculpt.OLDBRASS);
      flame(s, new double[] {x, y + .16 * size, z}, size);
   }

   static void flame(Sculpt s, double[] at, double size) {
      double x = at[0], y = at[1], z = at[2];
      s.bar(new double[] {x, y - .14 * size, z}, new double[] {x, y + .24 * size, z}, new double[] {1, 0, 0}, .13 * size, .13 * size, CARBIDE);
      s.bar(new double[] {x - .17 * size, y, z}, new double[] {x + .17 * size, y, z}, new double[] {0, 1, 0}, .07 * size, .07 * size, HALO);
      s.bar(new double[] {x, y, z - .17 * size}, new double[] {x, y, z + .17 * size}, new double[] {0, 1, 0}, .07 * size, .07 * size, HALO);
   }

   static void ladder(Sculpt s, double[] a, double[] b, double[] side) {
      double[] l = Sculpt.sub(b, a);
      double length = Math.sqrt(Sculpt.dot(l, l));
      for (int k = -1; k <= 1; k += 2) {
         s.bar(off(a, side, k * .3), off(b, side, k * .3), side, .09, .12, Sculpt.SPRUCE);
      }
      int n = (int)(length / .5);
      for (int i = 1; i < n; i++) {
         double[] p = Sculpt.mix(a, b, i / (double)n);
         s.bar(off(p, side, -.32), off(p, side, .32), new double[] {0, 1, 0}, .07, .07, Sculpt.OAK);
      }
   }

   /**
    * Bone is big and its boxes are many: their sizes are brought to quarters of a block, less a hair, so that they can
    * share their pictures, and no two lie in one plane.
    */
   static void tidy(Sculpt s) {
      for (Sculpt.Bone bone : s.bones) {
         for (Sculpt.Box b : bone.boxes) {
            int id = b.id;
            b.hx = tidy(b.hx, id);
            b.hy = tidy(b.hy, id + 1);
            b.hz = tidy(b.hz, id + 2);
            b.id = id % 3;
         }
      }
   }

   private static double tidy(double half, int id) {
      double full = half * 2;
      if (full < .9) {
         return half;
      }
      double step = full > 3 ? .5 : .25;
      return (Math.round(full / step) * step - .05 * Sculpt.hash(id, 3, 1)) / 2;
   }

   // ---------------------------------------------------------------- what stops feet

   /** Lays unseen walls inside a bone wherever it is wide enough, up to a height. */
   static void core(FloorCanvas c, Line line, double from, double to, double top, double in) {
      for (double l = from; l <= to; l += .4) {
         At a = line.at(l);
         if (a.p[1] - Math.max(a.wide, a.deep) > top) {
            continue;
         }
         double[] n = Sculpt.cross(a.d, a.side);
         int r = (int)Math.ceil(Math.max(a.wide, a.deep) / 2);
         int x0 = (int)Math.round(a.p[0]), y0 = (int)Math.floor(a.p[1]), z0 = (int)Math.round(a.p[2]);
         for (int x = x0 - r; x <= x0 + r; x++) {
            for (int y = y0 - r; y <= y0 + r; y++) {
               for (int z = z0 - r; z <= z0 + r; z++) {
                  double[] v = {x - a.p[0], y + .5 - a.p[1], z - a.p[2]};
                  double u = Sculpt.dot(v, a.side) / Math.max(.3, a.wide / 2 - in), w = Sculpt.dot(v, n) / Math.max(.3, a.deep / 2 - in);
                  if (y <= top && u * u + w * w <= 1 && Math.abs(Sculpt.dot(v, a.d)) < .9 && c.empty(x, y, z)) {
                     c.set(x, y, z, Sculpt.WALL);
                  }
               }
            }
         }
      }
   }

   static List<int[]> cells(Line line, double from, double to) {
      List<int[]> all = new ArrayList<>();
      for (double l = from; l < to; l += 1) {
         At a = line.at(l);
         all.add(new int[] {(int)Math.round(a.p[0]), (int)Math.floor(a.p[1]), (int)Math.round(a.p[2])});
      }
      return all;
   }
}
