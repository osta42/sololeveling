package com.sololeveling;

/**
 * The Hall of Heirs' marble: nine figures of one design, each less of a person than the last. All wear the same mantle
 * with the same clasp, stand with their bodies to the nave and look north. A figure is made 80 units high and put up at
 * its own size, so the eye compares what is in the mantle and not the mantle.
 */
final class Floor17Statues {
   static final Sculpt.Mat MARBLE = Sculpt.mat(Sculpt.ROCK, 0, .2, 0xc9c4cc, 0xc3bdc6, 0xcfcad2), FOLD = Sculpt.mat(Sculpt.CLOTH, 0, .2, 0xcbc6ce, 0xc0bac4, 0xd2cdd5),
      SHADE = Sculpt.mat(Sculpt.ROCK, 0, .1, 0x8d8794, 0x857f8c, 0x96909c), HOLLOW = Sculpt.mat(Sculpt.ROCK, 0, 0, 0x57515f, 0x4f4957);
   private static final double PI = Math.PI;

   private final SculptProps s;

   Floor17Statues(SculptProps s) {
      this.s = s;
   }

   // ---------------------------------------------------------------- tools

   static double[] v(double x, double y, double z) {
      return new double[] {x, y, z};
   }

   private static double[] round(double cx, double y, double cz, double rx, double rz, double a) {
      return v(cx + Math.cos(a) * rx, y, cz + Math.sin(a) * rz);
   }

   /** Cloth that falls from one oval to a wider one, in folds that stand out and lie back by turns, bent once on the way. */
   static void folds(SculptProps s, double y0, double rx0, double rz0, double y1, double rx1, double rz1, double back, double belly, int n, double from, double to, double thick, Sculpt.Mat out, Sculpt.Mat in, int seed) {
      double step = (to - from) / n;
      for (int i = 0; i < n; i++) {
         double a = from + step * (i + .5), h = Sculpt.hash(i, seed, 3) - .5, deep = (i & 1) == 0 ? 1.08 : .84, b = a + h * step * .5;
         double[] top = round(0, y0 + h * 1.2, 0, rx0 * (.5 + deep / 2), rz0 * (.5 + deep / 2), a), low = round(0, y1, -back, rx1 * deep, rz1 * deep, b);
         double[] mid = Sculpt.mix(top, low, .46 + h * .12);
         mid[0] *= 1 + belly;
         mid[2] = mid[2] * (1 + belly) + (Math.sin(a) > 0 ? belly * 3 : 0);
         double[] side = v(-Math.sin(a), 0, Math.cos(a));
         double w0 = step * (rx0 + rz0) / 2, w1 = step * (rx1 + rz1) / 2, wm = (w0 + w1) / 2;
         Sculpt.Mat m = (i & 1) == 0 ? out : in;
         s.bar(top, mid, side, wm * 1.18, thick, m);
         s.bar(mid, low, side, w1 * 1.12, thick * 1.15, m);
         if ((i & 1) == 0) {
            // the ridge of the fold
            double[] q = v(Math.cos(a) * thick * .55, 0, Math.sin(a) * thick * .55);
            s.bar(v(top[0] + q[0], top[1], top[2] + q[2]), v(mid[0] + q[0], mid[1], mid[2] + q[2]), side, wm * .42, thick * .7, out);
            s.bar(v(mid[0] + q[0], mid[1], mid[2] + q[2]), v(low[0] + q[0] * 1.4, low[1], low[2] + q[2] * 1.4), side, w1 * .46, thick * .9, out);
         }
      }
   }

   /** A flat band round an oval. */
   static void band(SculptProps s, double cx, double y, double cz, double rx, double rz, double high, double thick, int n, Sculpt.Mat m) {
      for (int i = 0; i < n; i++) {
         double[] a = round(cx, y, cz, rx, rz, PI * 2 * i / n), b = round(cx, y, cz, rx, rz, PI * 2 * (i + 1) / n);
         s.bar(a, b, v(0, 1, 0), high, thick, m);
      }
   }

   // ---------------------------------------------------------------- the eight

   /** Puts up heir {@code i} (0 to 7) on its plinth. */
   void heir(int i) {
      int[] h = Floor17Room.HEIRS[i];
      double y = Floor17Room.half(h[1]) / 2.0 + h[3], scale = h[4] / 5.0;
      int kind = i / 2;
      boolean woman = (i & 1) == 1;
      double turn = h[0] < 0 ? 90 : -90;
      s.bone("heir" + i + "a", "root", null);
      s.at(h[0], y, h[1], turn, scale);
      this.gown(kind, woman);
      s.bone("heir" + i + "b", "root", null);
      this.trunk(kind, woman);
      s.bone("heir" + i + "c", "root", null);
      double[] neck = kind == 0 ? v(0, 69, .8) : kind == 1 ? v(0, 69, 1.4) : kind == 2 ? v(0, 66.4, 4.6) : v(0, 66, 7);
      this.neck(kind, neck);
      // the head is turned from the nave to the far end
      double[] at = s.w(neck);
      s.at(at[0], at[1], at[2], h[0] < 0 ? 168 : -168, scale);
      switch (kind) {
         case 0 -> this.face(1, 0, woman);
         case 1 -> this.face(.86, 1.6, woman);
         case 2 -> this.muzzle();
         default -> this.drake();
      }
   }

   private static double shoulder(int kind) {
      return kind == 0 ? 62 : kind == 1 ? 60 : kind == 2 ? 57 : 50;
   }

   private void gown(int kind, boolean woman) {
      double sh = shoulder(kind), waist = sh - 16;
      s.box(-6.5, 0, -5, 6.5, waist, 4.6, SHADE);
      s.box(-9, 0, -8, 9, 9, 7, SHADE);
      if (kind < 3) {
         folds(s, waist, 6.8, 5, 0, woman ? 13 : 11.4, woman ? 10.4 : 9, 0, .02, 18, 0, PI * 2, 1.5, FOLD, MARBLE, 11 + kind);
         // the knee that carries no weight, and the folds that break over it
         double k = woman ? -1 : 1;
         s.bar(v(k * 3.4, waist - 1, 4.4), v(k * 4.6, 25, 9.2), v(1, 0, 0), 6.4, 2.6, FOLD);
         s.bar(v(k * 3.4, waist - 3, 5.8), v(k * 4.6, 25.5, 10.6), v(1, 0, 0), 3, 1.4, MARBLE);
         s.bar(v(k * 4.6, 26, 9.6), v(k * 5.4, .6, 9.8), v(1, 0, 0), 4, 2, FOLD);
         s.bar(v(k * 6.6, 24, 8.4), v(k * 8.4, .6, 8.2), v(1, 0, .4), 2.4, 1.6, MARBLE);
         s.bar(v(k * 2.6, 23, 8.8), v(k * 1.2, .6, 10.2), v(1, 0, 0), 2, 1.5, MARBLE);
         // a shoe under the hem
         s.bar(v(k * 5, 1, 7), v(k * 5.8, .7, 13), v(1, 0, 0), 3.2, 1.7, MARBLE);
         if (kind == 2) {
            for (int q = -1; q <= 1; q++) {
               s.bar(v(k * 5.6 + q * 1.5, 1, 11.6), v(k * 6 + q * 2.6, .4, 16), v(1, 0, 0), 1, 1.2, MARBLE);
            }
         }
      } else {
         // the mantle is wing skin now: ribs run down in it, and between them it hangs in bows
         for (int i = 0; i < 11; i++) {
            double a = PI * (-.12 + 1.24 * i / 10), b = PI * (-.12 + 1.24 * (i + 1) / 10);
            double[] top = round(0, waist + 2, 0, 7, 5, a), knee = round(0, 24, 0, 13.6, 11, a), low = round(0, 1.5, 0, 16.6, 13.6, a);
            s.limb(top, knee, 1.7, MARBLE);
            s.limb(knee, low, 1.35, MARBLE);
            s.shard(low, v(low[0] * 1.13, .3, low[2] * 1.13), 1.2, MARBLE);
            if (i < 10) {
               double m = (a + b) / 2;
               double[] t = round(0, waist + 1, 0, 6.4, 4.6, m), n = round(0, 24, 0, 12.4, 10, m), l = round(0, 4.6, 0, 14.8, 12, m), side = v(-Math.sin(m), 0, Math.cos(m));
               s.bar(t, n, side, 4, .9, FOLD);
               s.bar(n, l, side, 5.3, .8, FOLD);
               s.bar(Sculpt.mix(n, l, .1), Sculpt.mix(n, l, .8), side, 2.2, 1.6, SHADE);
            }
         }
         // claws where shoes were
         for (int q = -1; q <= 1; q += 2) {
            s.bar(v(q * 5, 3, 9), v(q * 6, 1.6, 17), v(1, 0, 0), 4.4, 3, MARBLE);
            for (int j = -1; j <= 1; j++) {
               s.bar(v(q * 6 + j * 1.6, 2, 16), v(q * 6.4 + j * 3, 2.4, 20.5), v(1, 0, 0), 1.6, 1.8, MARBLE);
               s.shard(v(q * 6.4 + j * 3, 2.6, 20), v(q * 6.6 + j * 3.6, .2, 25), 1.5, SHADE);
            }
         }
      }
      // the mantle behind: from the shoulders to the plinth and a little over it
      folds(s, sh + .5, 9.8, 5.4, .4, 15.5, 11.5, 4, .03, 15, PI * .96, PI * 2.04, 1.9, FOLD, MARBLE, 31 + kind);
      // and across the back it hangs in bows
      for (int j = 0; j < 4; j++) {
         double y = sh - 3 - j * 6.5, w = 8.6 + j * .9, z = -6.4 - j * .9;
         double[][] p = {v(-w, y, z + 1.6), v(-w * .55, y - 4.6 - j, z - 1.6), v(0, y - 6.6 - j * 1.4, z - 2.6), v(w * .55, y - 4.2 - j, z - 1.6), v(w, y + 1, z + 1.6)};
         for (int i = 0; i < 4; i++) {
            s.bar(p[i], Sculpt.mix(p[i], p[i + 1], 1.08), v(0, 1, -.5), 2.6 - j * .2, 1.5, (i + j & 1) == 0 ? FOLD : MARBLE);
         }
      }
      for (int i = 0; i < 9; i++) {
         double a = PI * (1.12 + .76 * i / 8);
         double[] e = round(0, .7, -4, 15, 11.4, a), o = round(0, .5, -6, 18.5 + 2 * Sculpt.hash(i, kind, 9), 15 + 2 * Sculpt.hash(i, kind, 8), a);
         s.bar(e, o, v(-Math.sin(a), 0, Math.cos(a)), 4.6, 1.1, (i & 1) == 0 ? FOLD : MARBLE);
      }
   }

   private void trunk(int kind, boolean woman) {
      double sh = shoulder(kind), waist = sh - 16, half = kind == 3 ? 7 : woman ? 6 : 7;
      s.box(-half + .4, waist - 1, -4.2, half - .4, waist + 7, 4, MARBLE);
      s.bar(v(0, waist + 5, 0), v(0, sh + 1, .6), v(1, 0, 0), half * 2.1, 8.6, MARBLE);
      s.bar(v(0, waist + 5.5, 3.4), v(0, sh - 1.4, 4.7), v(1, 0, 0), half * 1.45, 2.2, FOLD);
      if (woman && kind < 2) {
         s.bar(v(-3, waist + 10.4, 4.6), v(3, waist + 10.4, 4.6), v(0, 1, 0), 3.4, 2.6, FOLD);
      }
      // the collar of the mantle lies on the shoulders in three turns
      for (int q = -1; q <= 1; q += 2) {
         s.limb(v(q * 1, sh + 1.6, -1.2), v(q * 9.8, sh - 1.2, -.4), 5.4, FOLD);
         s.bar(v(q * 1.6, sh + 3.2, -1.6), v(q * 10.6, sh - .2, -1), v(0, 0, 1), 7, 2.2, MARBLE);
         s.bar(v(q * 2, sh + 2.2, 2.4), v(q * 9.6, sh - 1.6, 3), v(0, .5, 1), 3, 2, FOLD);
      }
      // a corded girdle, its ends hanging
      band(s, 0, waist, .2, half + .3, 5, 1.4, 1, 12, MARBLE);
      band(s, 0, waist - 1.4, .2, half + .5, 5.2, .9, .9, 12, SHADE);
      s.bar(v(1.4, waist - .6, 5.4), v(2, waist - 17, 7.6), v(1, 0, 0), .9, .9, MARBLE);
      s.bar(v(.2, waist - .6, 5.5), v(-.2, waist - 13, 7.4), v(1, 0, 0), .9, .9, MARBLE);
      s.bar(v(2, waist - 17, 7.6), v(2, waist - 20, 7.8), v(1, 0, 0), 1.8, 1.6, SHADE);
      s.bar(v(-.2, waist - 13, 7.4), v(-.2, waist - 16, 7.6), v(1, 0, 0), 1.8, 1.6, SHADE);
      // one side of the mantle drawn across, and held under the other arm
      for (int i = 0; i < 6; i++) {
         double t = i / 5.0;
         double[] a = v(9.4 - t * 2.4, sh - .5 - t * 4, 3.4 + t * 1.2), m = v(1.5 - t * 1.6, waist + 6 - t * 7, 6.6 + t * .7), b = v(-8.6, waist + 2.4 - t * 9, 4.4 + t * 1.2);
         Sculpt.Mat f = (i & 1) == 0 ? FOLD : MARBLE;
         s.bar(a, m, v(.4, 1, 0), 2.7, 1.5 + (i & 1) * .5, f);
         s.bar(m, b, v(.2, 1, 0), 2.9, 1.5 + (i & 1) * .5, f);
      }
      for (int i = 0; i < 5; i++) {
         double x = -9.6 + i * 1.5;
         s.bar(v(x, waist + 1 - i * 1.4, 5 + i * .3), v(x - 1.6, 9 + i * 4.4, 8.4 + i * .5), v(1, 0, .25), 2.1, 1.3 + (i & 1) * .5, (i & 1) == 0 ? FOLD : MARBLE);
      }
      // the clasp, the same on all: a small crown seen from above
      s.disc(v(6.6, sh - 1.4, 5.4), v(.15, .1, 1), 2.3, 1, 6, Sculpt.OLDBRASS);
      s.ring(v(6.6, sh - 1.4, 6), v(.15, .1, 1), 2, .6, .7, 8, Sculpt.GOLD, 0);
      for (int i = 0; i < 8; i++) {
         double a = PI * 2 * i / 8;
         s.limb(v(6.6 + Math.cos(a) * 2, sh - 1.4 + Math.sin(a) * 2, 6), v(6.6 + Math.cos(a) * (i % 2 == 0 ? 3.6 : 2.9), sh - 1.4 + Math.sin(a) * (i % 2 == 0 ? 3.6 : 2.9), 6.2), .6, Sculpt.GOLD);
      }
      s.disc(v(6.6, sh - 1.4, 6.3), v(.15, .1, 1), .8, 1, 4, Sculpt.GOLD);
      // arms: wide sleeves, and hands laid one over the other
      double[] left = v(1.4, waist + 1.4, 11), right = v(-1.4, waist + .2, 11.4);
      for (int q = -1; q <= 1; q += 2) {
         double[] a = v(q * 9.2, sh - 1, 0), e = v(q * (kind == 3 ? 14 : 12), waist + 2, 1.6), h = q > 0 ? left : right;
         double[] w = Sculpt.mix(e, h, .72);
         s.limb(a, e, kind == 3 ? 4.2 : 5.4, FOLD);
         s.bar(v(a[0] + q * 1.6, a[1], 1.6), v(e[0] + q * 1.2, e[1], 2.6), v(0, 0, 1), 3, 1.6, MARBLE);
         s.limb(e, w, kind == 3 ? 3 : 4.4, FOLD);
         s.limb(w, h, kind == 3 ? 2 : 2.5, MARBLE);
         if (kind < 2) {
            // the sleeve's open mouth
            for (int i = 0; i < 4; i++) {
               double[] p = Sculpt.mix(e, w, .15 + i * .28);
               s.bar(v(p[0], p[1] + 1, p[2]), v(p[0] + q * .5, p[1] - 5 - (i == 1 ? 3.4 : i == 2 ? 2 : 0), p[2] - .6), v(h[0] - e[0], 0, h[2] - e[2]), 3, 1.5 + (i & 1) * .7, (i & 1) == 0 ? FOLD : MARBLE);
            }
         } else {
            // the sleeve has grown to the arm: skin from the wrist to the hem, on ribs
            int n = kind == 2 ? 5 : 7;
            for (int i = 0; i < n; i++) {
               double[] p = Sculpt.mix(w, e, i / (n - 1.0)), o = v(q * (8.5 + i * (kind == 2 ? 1.1 : 1.6)), kind == 2 ? 17 - i * 1.5 : 7 - i * .8, 10 - i * 2.6);
               s.bar(p, o, v(e[0] - h[0], 0, e[2] - h[2]), kind == 2 ? 3 : 3.4, .8, FOLD);
               s.limb(p, Sculpt.mix(p, o, 1.04), 1, MARBLE);
               if (kind == 3) {
                  s.shard(o, v(o[0] * 1.06, o[1] - 4, o[2]), .9, MARBLE);
               }
            }
            s.shard(v(e[0], e[1], e[2]), v(e[0] + q * 3, e[1] + 5, e[2] - 4), 1.6, SHADE);
         }
         this.hand(h, q, kind);
      }
   }

   /** Fingers laid along the other hand. With each pair of heirs they are longer. */
   private void hand(double[] w, int q, int kind) {
      double x = w[0], y = w[1], z = w[2];
      s.bar(v(x + q * 1.4, y + .3, z - .4), v(x - q * 2, y - .8, z + 1.2), v(0, 1, 0), 2.8, 1.5, MARBLE);
      s.bar(v(x + q * .4, y + 1.4, z + .4), v(x - q * 2.4, y + 1.7, z + 1.6), v(0, 1, 0), .8, .8, MARBLE);
      int joints = kind == 0 ? 2 : kind == 1 ? 3 : 3;
      double len = kind == 0 ? 1.7 : kind == 1 ? 2 : 2.5;
      for (int f = 0; f < 4; f++) {
         double[] p = v(x - q * 1.8, y + .5 - f * .75, z + 1.3);
         for (int j = 0; j < joints; j++) {
            double[] n = v(p[0] - q * len * (j == 0 ? .95 : .62), p[1] - len * (.25 + j * .32), p[2] + (j == 0 ? .5 : -.35) + f * .06);
            s.limb(p, n, .74 - j * .09, j % 2 == 0 ? MARBLE : FOLD);
            p = n;
         }
         if (kind > 1) {
            s.shard(p, v(p[0] - q * .6, p[1] - 2.2, p[2] - .3), .6, SHADE);
         }
      }
   }

   private void neck(int kind, double[] to) {
      double sh = shoulder(kind);
      if (kind < 2) {
         s.limb(v(0, sh, -.2), v(to[0], to[1] + 2, to[2]), kind == 0 ? 4.4 : 3.8, MARBLE);
         for (int q = -1; q <= 1; q += 2) {
            s.limb(v(q * .8, sh + 2.4, 2.6), v(q * 2, to[1] + 1.4, .4), .9, FOLD);
         }
         band(s, 0, sh + 3.2, .2, 4, 3.6, 1.6, 1, 10, FOLD);
         if (kind == 1) {
            band(s, 0, sh + 5.4, .5, 2.6, 2.6, .5, .5, 8, SHADE);
         }
         return;
      }
      // a throat like a bird's
      double[][] p = kind == 2 ? new double[][] {v(0, sh - 1, -1), v(0, sh + 4, 1.2), v(0, sh + 7.4, 3.6), to} : new double[][] {v(0, sh - 2, -1), v(0, sh + 5, -4.4), v(0, sh + 11, -3.4), v(0, sh + 15, 1.4), to};
      for (int i = 0; i + 1 < p.length; i++) {
         double w = (kind == 2 ? 5 : 5.6) - i * .6;
         s.bar(p[i], Sculpt.mix(p[i], p[i + 1], 1.12), v(1, 0, 0), w, w, MARBLE);
         double[] d = Sculpt.sub(p[i + 1], p[i]);
         for (int j = 0; j < 3; j++) {
            // plates down the front of the throat, small spines down the back
            double[] c = Sculpt.mix(p[i], p[i + 1], .15 + j * .33), n = Sculpt.norm(v(0, -d[2], d[1]));
            s.bar(v(-w * .36, c[1] + n[1] * w * .5, c[2] + n[2] * w * .5), v(w * .36, c[1] + n[1] * w * .5, c[2] + n[2] * w * .5), d, 1.5, .9, FOLD);
            s.shard(v(0, c[1] - n[1] * w * .4, c[2] - n[2] * w * .4), v(0, c[1] - n[1] * w * .9 + 1, c[2] - n[2] * w * .95), 1, FOLD);
         }
      }
   }

   // ---------------------------------------------------------------- heads: the front is +z, the neck comes in at 0

   private void gold(double y, double rx, double rz, double cz) {
      band(s, 0, y, cz, rx, rz, .55, .5, 14, Sculpt.GOLD);
   }

   /** A person's face. {@code thin} narrows it and {@code jaw} draws it down: on the second pair both are a little wrong. */
   private void face(double thin, double jaw, boolean woman) {
      double t = thin * (woman ? .92 : 1), d = -jaw;
      s.box(-3.6 * t, 3, -4, 3.6 * t, 10, 3, MARBLE);
      s.box(-3 * t, 9.6, -3.4, 3 * t, 11, 2.2, MARBLE);
      s.box(-3 * t, 3.2, -4.9, 3 * t, 9.4, -3.8, MARBLE);
      // a mask of a few large planes: brow, the hollow of the eyes, cheeks, a jaw that narrows
      s.bar(v(0, 9.9, 2.7), v(0, 6.3, 3.9), v(1, 0, 0), 6 * t, 1.5, MARBLE);
      s.box(-2.9 * t, 3.6 + d * .3, .6, 2.9 * t, 6.4, 3.55, SHADE);
      s.bar(v(0, 4.9, 3.15), v(0, .4 + d, 3.3), v(1, 0, 0), 4.3 * t, 1.7, MARBLE);
      s.bar(v(0, 1.6 + d, 3.1), v(0, -.7 + d, 3.5), v(1, 0, 0), 2.7 * t, 1.9, MARBLE);
      for (int q = -1; q <= 1; q += 2) {
         s.bar(v(q * .35 * t, 6.35, 4.5), v(q * 3.2 * t, 6.5, 3.5), v(0, 1, 0), .75, 1, MARBLE);
         // the lids are down
         s.bar(v(q * .8 * t, 5.35, 3.75), v(q * 2.75 * t, 5.3, 3.25), v(0, 1, 0), 1.05, .7, FOLD);
         s.bar(v(q * .85 * t, 4.78, 3.95), v(q * 2.7 * t, 4.8, 3.45), v(0, 1, 0), .22, .6, HOLLOW);
         s.bar(v(q * 2.35 * t, 4.7, 3), v(q * 1.75 * t, .8 + d, 2.8), v(1, 0, -q * .9), 1.9, 1.3, MARBLE);
         s.bar(v(q * 3.15 * t, 5.2, .9), v(q * 1.9 * t, .5 + d, 1.7), v(0, 0, 1), 3.4, 1.1, MARBLE);
         s.box(q * 3.7 * t - .4, 3.9, -.9, q * 3.7 * t + .4, 6.6, .7, FOLD);
      }
      s.bar(v(0, 6.7, 4.1), v(0, 3.7 + d * .3, 5.3), v(1, 0, 0), .95 * t, 1.1, MARBLE);
      s.box(-.85 * t, 3.3 + d * .3, 3.8, .85 * t, 4 + d * .3, 5.2, MARBLE);
      s.bar(v(-1.15 * t, 2.45 + d * .7, 4.1), v(1.15 * t, 2.45 + d * .7, 4.1), v(0, 1, 0), .5, .6, FOLD);
      s.box(-1.4 * t, 2 + d * .7, 3.7, 1.4 * t, 2.2 + d * .7, 4.2, HOLLOW);
      s.bar(v(-.85 * t, 1.7 + d * .7, 4.05), v(.85 * t, 1.7 + d * .7, 4.05), v(0, 1, 0), .5, .6, FOLD);
      gold(8.1, 4.7 * t, 5.2, -.55);
      // hair: carved locks, each a little out of line
      for (int i = 0; i < 15; i++) {
         double a = PI * (.86 + 1.28 * i / 14) + PI * .0, h = Sculpt.hash(i, 7, woman ? 2 : 1);
         double[] top = v(Math.cos(a) * 1.2, 11.2, -.8 + Math.sin(a) * 1.2), rim = v(Math.cos(a) * 4.1 * t, 8.6 + h, -.6 + Math.sin(a) * 4.7);
         s.bar(top, rim, v(-Math.sin(a), 0, Math.cos(a)), 1.8, 1, (i & 1) == 0 ? FOLD : MARBLE);
         double len = woman ? 5.5 + h * 1.6 : 3.4 + h * 3.2;
         s.bar(rim, v(rim[0] * 1.03, rim[1] - len, rim[2] * 1.02 - .2), v(-Math.sin(a), 0, Math.cos(a)), 1.7, 1.1, (i & 1) == 0 ? MARBLE : FOLD);
      }
      for (int q = -1; q <= 1; q += 2) {
         s.bar(v(q * .3, 11.1, 1.6), v(q * 2.7 * t, 9, 3.5), v(1, 0, 0), 2, .9, FOLD);
         s.bar(v(q * 2.4 * t, 9.4, 3.2), v(q * 3.8 * t, 6.2, 1.6), v(0, 0, 1), 1.8, .9, MARBLE);
      }
      if (woman) {
         // plaits wound at the back, and one that falls
         s.disc(v(0, 7.4, -5.6), v(0, .2, 1), 2.6, 1.6, 6, FOLD);
         s.disc(v(0, 7.4, -6.3), v(0, .2, 1), 1.5, 1.4, 5, MARBLE);
         for (int i = 0; i < 9; i++) {
            double y = 5 - i * 2;
            s.bar(v((i & 1) == 0 ? -.9 : .9, y, -5.8 - i * .18), v((i & 1) == 0 ? .7 : -.7, y - 2.2, -6 - i * .18), v(1, 0, 0), 1.5, 1.4, (i & 1) == 0 ? FOLD : MARBLE);
         }
      }
   }

   /** The third pair: a person's eyelids over a muzzle. */
   private void muzzle() {
      s.box(-3.3, 3, -4.4, 3.3, 9, 3, MARBLE);
      s.box(-2.6, 8.4, -4.6, 2.6, 10, 1.8, MARBLE);
      s.bar(v(0, 9, 2), v(0, 6, 5), v(1, 0, 0), 5.2, 1.8, MARBLE);
      s.bar(v(0, 5.4, 3), v(0, 3.4, 10.4), v(1, 0, 0), 4.4, 3, MARBLE);
      s.bar(v(0, 6.2, 4), v(0, 4.6, 10.8), v(1, 0, 0), 2, 1.4, FOLD);
      s.bar(v(0, 1.9, 1.5), v(0, 1.2, 9.4), v(1, 0, 0), 3.4, 1.5, MARBLE);
      s.bar(v(0, 2.65, 2.5), v(0, 2.1, 9.9), v(1, 0, 0), 4, .5, HOLLOW);
      s.box(-1.6, 3.1, 9.6, 1.6, 4.9, 11.2, MARBLE);
      for (int q = -1; q <= 1; q += 2) {
         s.box(q * 1 - .35, 3.9, 11, q * 1 + .35, 4.4, 11.4, HOLLOW);
         s.bar(v(q * 1, 7, 4.8), v(q * 3.5, 7.2, 2.6), v(0, 1, 0), 1.1, 1.3, MARBLE);
         s.bar(v(q * 1.5, 5.9, 4.5), v(q * 3.3, 6, 2.9), v(0, 1, 0), 1.5, .5, HOLLOW);
         s.bar(v(q * 1.6, 5.5, 4.75), v(q * 3.3, 5.6, 3.15), v(0, 1, 0), .9, .6, FOLD);
         s.bar(v(q * 3, 5.4, 1.6), v(q * 2.1, 1.6, 5), v(0, 0, 1), 3.6, 1.4, MARBLE);
         // the crest, still low: it could be hair
         for (int i = 0; i < 4; i++) {
            double[] a = v(q * (.5 + i * .9), 9.4 - i * .7, -2.6), b = v(q * (2 + i * 1.9), 12.4 - i * 1.5, -9.4 + i * .5);
            s.limb(a, b, 1.1, MARBLE);
            s.bar(Sculpt.mix(a, b, .1), Sculpt.mix(a, b, .8), v(1, .4, 0), 2, .6, FOLD);
         }
         s.shard(v(q * 3.2, 3.6, -1.6), v(q * 5, 1.4, -6), 1.3, MARBLE);
      }
      s.limb(v(0, 9.8, -2), v(0, 13.4, -9.8), 1.2, MARBLE);
      gold(7.8, 3.9, 4.9, -.2);
   }

   /** The last pair: nothing of a person but the gold line. */
   private void drake() {
      s.bar(v(0, 4.4, -4.4), v(0, 4, 4), v(1, 0, 0), 6.2, 5.4, MARBLE);
      s.bar(v(0, 4.6, 3), v(0, 2.4, 11), v(1, 0, 0), 4.6, 3.4, MARBLE);
      s.bar(v(0, 3, 10), v(0, 1.4, 15.4), v(1, 0, 0), 3.2, 2.4, MARBLE);
      s.bar(v(0, 6.4, 1), v(0, 3.4, 14), v(1, 0, 0), 1.7, 1.3, FOLD);
      s.bar(v(0, .4, -1), v(0, -1.6, 13.4), v(1, 0, 0), 3, 1.5, MARBLE);
      s.bar(v(0, 1.4, 1), v(0, -.4, 14), v(1, 0, 0), 3.7, .6, HOLLOW);
      s.shard(v(0, 2.4, 14.6), v(0, -1.6, 16.6), 1.8, MARBLE);
      for (int q = -1; q <= 1; q += 2) {
         s.bar(v(q * 1.6, 6.6, 5.4), v(q * 3.6, 7, .4), v(0, 1, 0), 1.4, 1.4, MARBLE);
         s.bar(v(q * 1.9, 5.3, 4.9), v(q * 3.2, 5.4, 1.6), v(0, 1, 0), 1.4, .6, HOLLOW);
         s.bar(v(q * 3.1, 4, -2), v(q * 2.2, .4, 4), v(0, 0, 1), 4, 1.3, MARBLE);
         s.shard(v(q * 3, 6.8, -.6), v(q * 6.4, 9.6, -9), 1.9, MARBLE);
         s.shard(v(q * 3, 2.6, -2.6), v(q * 6.6, .6, -8.4), 1.5, MARBLE);
         for (int i = 0; i < 5; i++) {
            s.shard(v(q * (1.4 - i * .1), .7 - i * .22, 5 + i * 2), v(q * (1.6 - i * .1), 2.3 - i * .22, 5.6 + i * 2), .5, FOLD);
         }
      }
      // the crest stands open like a fan
      for (int i = 0; i < 9; i++) {
         double a = PI * (.1 + .8 * i / 8), r = 11 + (i & 1) * 1.4;
         double[] foot = v(Math.cos(a) * 2, 5 + Math.sin(a) * 2, -3.6), tip = v(Math.cos(a) * r, 5 + Math.sin(a) * r * .88, -7.6);
         s.limb(foot, Sculpt.mix(foot, tip, .6), 1.1, MARBLE);
         s.shard(Sculpt.mix(foot, tip, .5), tip, 1, MARBLE);
         if (i < 8) {
            double b = a + PI * .05;
            double[] e = v(Math.cos(b) * 2, 5 + Math.sin(b) * 2, -4), m = v(Math.cos(b) * 5.6, 5 + Math.sin(b) * 5.4, -5.5), o = v(Math.cos(b) * 9.4, 5 + Math.sin(b) * 8.2, -7);
            s.bar(e, m, v(-Math.sin(b), Math.cos(b), 0), 1.7, .5, FOLD);
            s.bar(m, o, v(-Math.sin(b), Math.cos(b), 0), 2.9, .5, FOLD);
         }
      }
      gold(6, 3.7, 5, -1);
   }

   // ---------------------------------------------------------------- the ninth

   /**
    * Nothing stands upright any more: hind feet on the east plinth, two human hands on the west one, the back in the
    * vault, and between them the neck bent down in the middle and turned to the last plinth, as if it bowed. In blocks.
    */
   void ninth() {
      s.bone("ninthE", "root", null);
      s.blocksAt(0, 14, -64, 0);
      double[][] spine = {v(26, 17.5, 0), v(23, 22, 0), v(17.5, 25.4, 0), v(10.5, 27.4, 0), v(3, 28, 0), v(-4.5, 27.2, 0), v(-11.5, 25, 0), v(-17.5, 21.6, 0), v(-21.4, 17.4, 0)};
      double[] thick = {3.2, 4.8, 5.2, 4.4, 3.9, 4, 4.6, 5, 4.2};
      for (int i = 0; i + 1 < spine.length; i++) {
         if (i == 3) {
            s.bone("ninthM", "root", null);
         } else if (i == 5) {
            s.bone("ninthW", "root", null);
         }
         double[] a = spine[i], b = spine[i + 1], d = Sculpt.norm(Sculpt.sub(b, a)), up = d[0] < 0 ? v(d[1], -d[0], 0) : v(-d[1], d[0], 0);
         double w = (thick[i] + thick[i + 1]) / 2;
         s.bar(a, Sculpt.mix(a, b, 1.1), v(0, 0, 1), w, w * .86, MARBLE);
         s.bar(v(a[0] + up[0] * w * .3, a[1] + up[1] * w * .3, 0), v(b[0] + up[0] * w * .3, b[1] + up[1] * w * .3, 0), v(0, 0, 1), w * .62, w * .72, FOLD);
         for (int j = 0; j < 3; j++) {
            double[] c = Sculpt.mix(a, b, (j + .5) / 3);
            // spines along the back
            double tall = 1.9 + Math.sin((i + j / 3.0) * .7) * .7;
            s.shard(v(c[0] + up[0] * w * .55, c[1] + up[1] * w * .55, 0), v(c[0] + up[0] * (w * .6 + tall) + d[0] * .5, c[1] + up[1] * (w * .6 + tall), 0), .62, MARBLE);
            for (int q = -1; q <= 1; q += 2) {
               // ribs under the skin, and the old mantle, still hanging from him
               double[] r0 = v(c[0] + up[0] * w * .3, c[1] + up[1] * w * .3, q * w * .48), r1 = v(c[0] - up[0] * w * .42, c[1] - up[1] * w * .42, q * w * .44);
               s.bar(r0, r1, d, .75, .5, FOLD);
               double hang = 5.5 + 4.6 * Math.sin((i + j / 3.0) / 8 * PI) + 2 * Sculpt.hash(i * 3 + j, q, 5);
               double[] m = v(r1[0] + .3, r1[1] - hang * .5, q * (w * .5 + .5)), l = v(r1[0] + .5 * (j - 1), r1[1] - hang, q * (w * .5 + .2));
               Sculpt.Mat f = (j & 1) == 0 ? FOLD : MARBLE;
               s.bar(r0, m, v(1, 0, 0), 1.9, .42, f);
               s.bar(m, l, v(1, 0, 0), 1.7 - .4 * (j & 1), .4 + .2 * (j & 1), f);
               s.bar(v(l[0] - .8, l[1], l[2]), v(l[0] + .8, l[1] + .25 * (j - 1), l[2]), v(0, 1, 0), .34, .5, Sculpt.OLDBRASS);
            }
         }
      }
      // hind legs
      s.bone("ninthE", "", null);
      for (int q = -1; q <= 1; q += 2) {
         double[] hip = v(22, 20.5, q * 1.9), knee = v(18.6, 12.4, q * 3.5), hock = v(26.2, 6.6, q * 3.4), foot = v(24.4, 1, q * 3.3);
         s.limb(hip, knee, 3.3, MARBLE);
         s.limb(Sculpt.mix(hip, knee, .1), Sculpt.mix(hip, knee, .7), 3.9, FOLD);
         s.limb(knee, hock, 2.1, MARBLE);
         s.limb(hock, foot, 1.6, MARBLE);
         s.shard(knee, v(knee[0] - 1.8, knee[1] + 1.4, knee[2] + q * .5), 1.2, SHADE);
         s.shard(hock, v(hock[0] + 2.4, hock[1] + 1.6, hock[2]), 1, SHADE);
         s.bar(foot, v(21.6, .7, q * 3.4), v(0, 0, 1), 2.4, 1.4, MARBLE);
         for (int j = -1; j <= 1; j++) {
            s.limb(v(22, .8, q * 3.4 + j * .7), v(20.4, .8, q * 3.4 + j * 1.2), .8, MARBLE);
            s.shard(v(20.6, 1, q * 3.4 + j * 1.2), v(18.9, -.5, q * 3.4 + j * 1.35), .7, SHADE);
         }
      }
      // the tail goes over the plinth's edge and lies along the wall
      double[][] tail = {v(26, 17.5, 0), v(29.6, 13, .6), v(31.8, 7, 1.6), v(32.4, 1, 3), v(31.6, -3.4, 5.6), v(29, -5, 8.6), v(25, -5.3, 10), v(21.6, -5.3, 9)};
      for (int i = 0; i + 1 < tail.length; i++) {
         s.limb(tail[i], Sculpt.mix(tail[i], tail[i + 1], 1.08), 2.7 - i * .33, i % 2 == 0 ? MARBLE : FOLD);
         double[] c = Sculpt.mix(tail[i], tail[i + 1], .5);
         s.shard(c, v(c[0] + (i < 4 ? 1.7 : 0), c[1] + 1.2, c[2] + (i < 4 ? 0 : 1)), .5, MARBLE);
      }
      // the arms: long, thin, a person's, and he leans on them
      s.bone("ninthW", "", null);
      for (int q = -1; q <= 1; q += 2) {
         double[] sh = v(-18.6, 20.6, q * 2.4), el = v(-27.6, 11.6, q * 4.4), wr = v(-25.4, 1.9, q * 3);
         s.limb(sh, el, 2.1, MARBLE);
         s.limb(Sculpt.mix(sh, el, -.08), Sculpt.mix(sh, el, .55), 2.8, FOLD);
         s.limb(el, wr, 1.45, MARBLE);
         s.limb(Sculpt.mix(el, wr, .05), Sculpt.mix(el, wr, .5), 1.8, MARBLE);
         // the sleeve that is a wing: skin from the wrist back to the side
         for (int i = 0; i < 6; i++) {
            double[] p = Sculpt.mix(wr, el, .12 + i * .17), o = v(-20.6 + i * 1.1, 6.4 + i * 2, q * (4.6 - i * .1));
            s.bar(p, o, v(.3, 1, 0), 2.1, .3, FOLD);
            s.limb(p, Sculpt.mix(p, o, 1.06), .42, MARBLE);
         }
         // the hand, flat on the stone, its fingers spread
         s.bar(v(-25.6, 1.7, q * 3), v(-23.4, .7, q * 3.1), v(0, 0, 1), 2.3, 1, MARBLE);
         for (int f = 0; f < 4; f++) {
            double o = f - 1.5, z = q * 3.1 + o * .62;
            double[] k = v(-23.6, .8, z), m = v(-22, 1.05 - Math.abs(o) * .1, z + o * .22), e = v(-20.5 + Math.abs(o) * .3, .28, z + o * .4);
            s.limb(k, m, .56, MARBLE);
            s.limb(m, e, .47, MARBLE);
            s.box(e[0] - .3, e[1] + .1, e[2] - .17, e[0] + .32, e[1] + .3, e[2] + .17, FOLD);
         }
         s.limb(v(-25, 1.1, q * 1.9), v(-23.4, .5, q * .7), .6, MARBLE);
      }
      // the neck: out of the shoulders, to the middle, and down
      s.bone("ninthN", "root", null);
      double[][] neck = {v(-13, 24, -1), v(-9.6, 23.8, -3.6), v(-6, 22.2, -6), v(-3, 19.2, -7.8), v(-1, 15.8, -8.8), v(0, 13.2, -10)};
      for (int i = 0; i + 1 < neck.length; i++) {
         double w = 3.5 - i * .34;
         double[] a = neck[i], b = neck[i + 1];
         s.bar(a, Sculpt.mix(a, b, 1.12), v(.6, 0, .6), w, w, MARBLE);
         for (int j = 0; j < 3; j++) {
            double[] c = Sculpt.mix(a, b, .1 + j * .33);
            s.shard(v(c[0] - .3, c[1] + w * .3, c[2] + w * .3), v(c[0] - 1, c[1] + w * .55 + 1.5, c[2] + w * .4 + 1.1), .55, FOLD);
            for (int q = -1; q <= 1; q += 2) {
               s.bar(v(c[0] + q * w * .5, c[1] + .5, c[2] + q * w * .2), v(c[0] + q * w * .42, c[1] - w * .5, c[2] - .2), v(1, 0, -1), .5, .4, FOLD);
            }
         }
      }
      // the head hangs, long and heavy, and the crest behind it is torn
      s.at(0, 27, -74.2, 180, 5.6);
      s.bar(v(0, 1, -5), v(0, -1.6, 3.4), v(1, 0, 0), 6.8, 6, MARBLE);
      s.bar(v(0, 0, 2), v(0, -5.6, 9.4), v(1, 0, 0), 5, 3.8, MARBLE);
      s.bar(v(0, -4.6, 8.4), v(0, -9.6, 13), v(1, 0, 0), 3.5, 2.8, MARBLE);
      s.bar(v(0, 2, 1.6), v(0, -7.4, 12.2), v(1, 0, 0), 1.8, 2, FOLD);
      s.bar(v(0, -4.4, -.6), v(0, -11.2, 9), v(1, 0, 0), 3.4, 1.7, MARBLE);
      s.bar(v(0, -3.2, 1), v(0, -10, 10.4), v(1, 0, 0), 4, .7, HOLLOW);
      for (int q = -1; q <= 1; q += 2) {
         s.bar(v(q * 1.8, 1.4, 4.6), v(q * 3.8, 1.6, .2), v(0, 1, 0), 1.6, 1.6, MARBLE);
         s.bar(v(q * 2.1, -.4, 5), v(q * 3.5, 0, 1.4), v(0, 1, 0), 1.7, .8, HOLLOW);
         s.bar(v(q * 2.3, -.9, 5.2), v(q * 3.6, -.5, 1.8), v(0, 1, 0), 1, .9, FOLD);
         s.bar(v(q * 3.3, -1, -2), v(q * 2.4, -6.4, 4), v(0, 0, 1), 4.4, 1.5, MARBLE);
         s.shard(v(q * 3, 2.4, -2), v(q * 7.4, 4.8, -10), 2, MARBLE);
         s.shard(v(q * 3.2, -2.4, -2.6), v(q * 7.4, -3.4, -8), 1.6, MARBLE);
      }
      for (int i = 0; i < 9; i++) {
         double a = PI * (.06 + .88 * i / 8), r = 14 + (i & 1) * 2 - (i == 5 ? 6 : 0);
         double[] foot = v(Math.cos(a) * 2, Math.sin(a) * 2, -4), tip = v(Math.cos(a) * r, Math.sin(a) * r, -9);
         s.limb(foot, Sculpt.mix(foot, tip, .6), 1.3, MARBLE);
         s.shard(Sculpt.mix(foot, tip, .5), tip, 1.2, MARBLE);
         if (i < 8 && i != 5) {
            double b = a + PI * .055, l = i == 4 || i == 2 ? 7 : 11.4;
            s.bar(v(Math.cos(b) * 2, Math.sin(b) * 2, -4.4), v(Math.cos(b) * 6.6, Math.sin(b) * 6.6, -6), v(-Math.sin(b), Math.cos(b), 0), 2, .6, FOLD);
            s.bar(v(Math.cos(b) * 6.4, Math.sin(b) * 6.4, -6), v(Math.cos(b) * l, Math.sin(b) * l, -7.8), v(-Math.sin(b), Math.cos(b), 0), 3.6, .6, FOLD);
         }
      }
      band(s, 0, 2.2, -1, 4.1, 5, .8, .7, 14, Sculpt.GOLD);
   }
}
