package com.sololeveling;

import static com.sololeveling.Floor13Bones.add;
import static com.sololeveling.Floor13Bones.off;
import static com.sololeveling.Floor13Bones.round;
import static com.sololeveling.Floor13Bones.row;

/**
 * The bodies of the drakes of floor 13: diggers, long and low, white with bone dust, heads lower than their shoulders. In
 * blocks, feet at 0, looking south. Side +1 is their left. Bones every drake has: body, chest, neck, head, jaw, tail0-2,
 * and for each foot f and side L or R arm, fore, thigh, shin; the collar's lamp is lamp, and rage while it is furious.
 */
final class Floor13Drakes {
   static final Sculpt.Mat HIDE = Sculpt.mat(Sculpt.CLOTH, 0, .05, 0x9a968e, 0x8e8a83, 0xa6a299, 0x838079), DUST = Sculpt.mat(Sculpt.CLOTH, 0, .02, 0xd6d0c1, 0xc9c3b4, 0xe2dccd), BELLY = Sculpt.mat(Sculpt.CLOTH, 0, .05, 0x5c5854, 0x524e4b, 0x67635e),
      FOLD = Sculpt.mat(Sculpt.CLOTH, 0, .03, 0x6b6762, 0x605c58, 0x76726c), IVORY = Sculpt.mat(Sculpt.CLOTH, 0, .3, 0xeadfc2, 0xddd0af, 0xf3ebd4), EDGE = Sculpt.mat(Sculpt.CLOTH, 0, .4, 0xfaf5e4, 0xf1e9d2),
      CLAW = Sculpt.mat(Sculpt.CLOTH, 0, .3, 0xb9aa88, 0xa99a78, 0xc8ba98), GUM = Sculpt.mat(Sculpt.CLOTH, 0, .1, 0x5a3a3c, 0x4e3234), EYE = Sculpt.mat(Sculpt.GLOW, .9, 0, 0xe8ecd8), PIT = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x1d1a18, 0x171513),
      RAGE = Sculpt.mat(Sculpt.GLOW, 7, 0, 0xff8a70), REDHALO = Sculpt.mat(Sculpt.GLOW, 4, 0, 0xff4a38);
   static final Sculpt.Mat SWOLLEN = Sculpt.mat(Sculpt.CRYSTAL, .62, 0, 0x5a2c9e, 0x4f268c, 0x6836b2, 0x47217e), THIN = Sculpt.mat(Sculpt.CRYSTAL, .8, 0, 0x7a44cc, 0x6e3bbc, 0x8a52de), BLACKBONE = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x160e20, 0x120b1a, 0x1c1228),
      PALLID = Sculpt.mat(Sculpt.CLOTH, 0, .1, 0xcdc3cc, 0xbfb4c0, 0xd9d0d8), WAVE = Sculpt.mat(Sculpt.GLOW, 3, 0, 0xe2caff), WET = Sculpt.mat(Sculpt.GLOW, .95, 0, 0x9a58f0);

   private static final double[] UP = {0, 1, 0}, X = {1, 0, 0}, Z = {0, 0, 1};

   private Floor13Drakes() {
   }

   private static double[] v(double x, double y, double z) {
      return new double[] {x, y, z};
   }

   /** Flesh along a line, dusted on its back and dark beneath, with a fold of skin here and there. */
   private static void flesh(SculptProps s, Floor13Bones.Line line, int parts, Sculpt.Mat hide, Sculpt.Mat back, Sculpt.Mat under, double folds) {
      double step = line.length / parts;
      for (int i = 0; i < parts; i++) {
         Floor13Bones.At a = line.at(i * step), b = line.at((i + 1) * step), m = line.at((i + .5) * step);
         double[] d = Sculpt.norm(Sculpt.sub(b.p(), a.p())), p = off(a.p(), d, -step * .14), q = off(b.p(), d, step * .14), side = X;
         double[] u = Sculpt.norm(Sculpt.cross(d, side));
         if (u[1] < 0) {
            u = v(-u[0], -u[1], -u[2]);
         }
         double w = m.wide(), h = m.deep();
         round(s, p, q, side, w, h, hide);
         if (back != null) {
            s.bar(off(p, u, h * .46), off(q, u, h * .46), side, w * .46, h * .12, back);
            for (int k = -1; k <= 1; k += 2) {
               s.bar(add(p, u, h * .33, side, k * w * .33, X, 0), add(q, u, h * .33, side, k * w * .33, X, 0), Sculpt.norm(add(side, u, -k * .9, X, 0, X, 0)), w * .2, h * .08, back);
            }
         }
         if (under != null) {
            s.bar(off(p, u, -h * .44), off(q, u, -h * .44), side, w * .5, h * .16, under);
         }
         if (folds > 0 && i % 2 == 1) {
            round(s, off(a.p(), d, -folds), off(a.p(), d, folds), side, a.wide() * 1.05, a.deep() * 1.04, FOLD);
         }
      }
   }

   /** Plates down the back, each leaning over the next. */
   private static void scutes(SculptProps s, Floor13Bones.Line line, double from, double to, int count, double size, Sculpt.Mat m) {
      for (int i = 0; i < count; i++) {
         Floor13Bones.At a = line.at(from + (to - from) * i / Math.max(1, count - 1));
         double[] top = add(a.p(), UP, a.deep() * .48, X, 0, X, 0), back = Sculpt.norm(v(0, .55, -1));
         double z = size * (.85 + .3 * Sculpt.hash(i, count, 3));
         s.bar(add(top, Z, z * .3, UP, -z * .1, X, 0), off(top, back, z), X, z * .9, z * .22, m);
         s.bar(add(top, Z, z * .2, UP, 0, X, 0), off(top, back, z * 1.15), X, z * .42, z * .3, m);
      }
   }

   /** One leg of two bones with toes. {@code thick}: at the shoulder, at the joint, at the foot. */
   private static void leg(SculptProps s, String upper, String lower, String parent, double[] a, double[] b, double[] c, double[] thick, int toes, double toe, Sculpt.Mat hide) {
      s.bone(upper, parent, a);
      double[] m = Sculpt.mix(a, b, .5), out = v(Math.signum(a[0]), 0, 0);
      round(s, add(a, UP, thick[0] * .3, X, 0, X, 0), off(m, Sculpt.norm(Sculpt.sub(b, a)), thick[0] * .1), Z, thick[0] * 1.12, thick[0] * .9, hide);
      round(s, m, off(b, Sculpt.norm(Sculpt.sub(b, a)), thick[1] * .2), Z, thick[1] * 1.15, thick[1], hide);
      s.bar(add(a, UP, thick[0] * .3, out, thick[0] * .4, X, 0), add(m, out, thick[1] * .46, X, 0, X, 0), Z, thick[0] * .6, thick[0] * .14, DUST);
      s.bone(lower, upper, b);
      round(s, off(b, Sculpt.norm(Sculpt.sub(b, c)), thick[1] * .3), Sculpt.mix(b, c, .55), Z, thick[1] * .96, thick[1] * .88, hide);
      round(s, Sculpt.mix(b, c, .4), v(c[0], c[1] + thick[2] * .2, c[2]), Z, thick[2] * .95, thick[2] * .9, hide);
      s.bar(off(b, out, thick[1] * .42), add(Sculpt.mix(b, c, .8), out, thick[2] * .42, X, 0, X, 0), Z, thick[2] * .5, thick[2] * .16, FOLD);
      // the foot
      double[] f = v(c[0], thick[2] * .2, c[2] + thick[2] * .12);
      s.box(f[0] - thick[2] * .62, 0, f[2] - thick[2] * .6, f[0] + thick[2] * .62, thick[2] * .36, f[2] + thick[2] * .7, hide);
      s.box(f[0] - thick[2] * .5, thick[2] * .3, f[2] - thick[2] * .45, f[0] + thick[2] * .5, thick[2] * .52, f[2] + thick[2] * .4, DUST);
      for (int i = 0; i < toes; i++) {
         double q = toes == 1 ? 0 : -1 + 2.0 * i / (toes - 1);
         double[] r = v(f[0] + q * thick[2] * .5, thick[2] * .2, f[2] + thick[2] * .55), t = v(f[0] + q * thick[2] * .72, .02, f[2] + thick[2] * .7 + toe);
         s.bar(r, Sculpt.mix(r, t, .55), X, thick[2] * .32, thick[2] * .3, CLAW);
         s.bar(Sculpt.mix(r, t, .45), t, X, thick[2] * .2, thick[2] * .16, IVORY);
      }
   }

   /** The leather collar with its brass and its lamp, hung under the neck or on the brow. */
   private static void collar(SculptProps s, String on, double[] c, double[] along, double wide, double thick, double[] at, double flame) {
      s.bone(on, "", null);
      s.ring(c, along, wide, thick * .5, thick * 1.7, 12, Sculpt.LEATHER, 0);
      s.ring(c, along, wide + thick * .3, thick * .3, thick * .4, 12, Sculpt.BRASS, 0);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI * (i + .5) / 2;
         s.disc(add(c, X, Math.cos(a) * (wide + thick * .3), UP, Math.sin(a) * (wide + thick * .3), X, 0), v(Math.cos(a), Math.sin(a), 0), thick * .5, thick * .5, 4, Sculpt.OLDBRASS);
      }
      hung(s, on, at, flame);
   }

   private static void hung(SculptProps s, String on, double[] at, double flame) {
      s.bone(on, "", null);
      s.disc(add(at, UP, -.34 * flame, X, 0, X, 0), UP, .22 * flame, .3 * flame, 5, Sculpt.BRASS);
      s.disc(add(at, Z, -.3 * flame, UP, .02, X, 0), v(0, .1, 1), .34 * flame, .07 * flame, 6, Sculpt.STEEL);
      s.limb(add(at, Z, -.3 * flame, UP, -.3 * flame, X, 0), add(at, Z, -.7 * flame, UP, .1 * flame, X, 0), .1 * flame, Sculpt.IRON);
      s.bone("lamp", on, at);
      Floor13Bones.flame(s, at, flame);
      s.bone("rage", on, at);
      s.bar(add(at, UP, -.16 * flame, X, 0, X, 0), add(at, UP, .4 * flame, X, 0, X, 0), X, .16 * flame, .16 * flame, RAGE);
      s.bar(add(at, X, -.24 * flame, UP, 0, X, 0), add(at, X, .24 * flame, UP, 0, X, 0), UP, .1 * flame, .1 * flame, REDHALO);
      s.bar(add(at, UP, .1 * flame, X, -.16 * flame, X, 0), add(at, UP, .1 * flame, X, .16 * flame, X, 0), Z, .1 * flame, .2 * flame, REDHALO);
   }

   private static void eyes(SculptProps s, double x, double y, double z, double r, double[] look) {
      for (int k = -1; k <= 1; k += 2) {
         double[] n = Sculpt.norm(v(k * look[0], look[1], look[2])), c = v(k * x, y, z);
         s.disc(off(c, n, -r * .1), n, r * 1.7, r * .7, 5, PIT);
         s.disc(off(c, n, r * .22), n, r * .8, r * .6, 4, EYE);
         s.bar(add(c, UP, r * 1.4, Z, -r * 1.4, X, 0), add(c, UP, r * 1.1, Z, r * 1.6, X, 0), X, r * 1.6, r * .7, HIDE);
      }
   }

   private static void tail(SculptProps s, double y, double z, double wide, double long_, Sculpt.Mat hide, Sculpt.Mat back) {
      String parent = "body";
      double x = wide, from = z;
      for (int i = 0; i < 3; i++) {
         double len = long_ * (.36 - i * .02), y1 = y * (1 - (i + 1) * .3) + .06, y0 = y * (1 - i * .3) + .06;
         s.bone("tail" + i, parent, v(0, y0, from));
         for (int j = 0; j < 2; j++) {
            double t0 = j * .5, t1 = t0 + .56, w = x * (1 - j * .16);
            round(s, v(0, y0 + (y1 - y0) * t0, from - len * t0 + .04), v(0, y0 + (y1 - y0) * t1, from - len * t1), X, w, w * .84, hide);
            if (back != null) {
               s.bar(v(0, y0 + (y1 - y0) * t0 + w * .4, from - len * t0), v(0, y0 + (y1 - y0) * t1 + w * .36, from - len * t1), X, w * .42, w * .14, back);
               s.bar(v(0, y0 + (y1 - y0) * t0 + w * .3, from - len * t0), v(0, y0 + (y1 - y0) * t0 + w * .72, from - len * (t0 + .2)), X, w * .22, w * .18, FOLD);
            }
         }
         parent = "tail" + i;
         from -= len;
         x *= .68;
      }
      s.shard(v(0, y * .1 + .08, from + .05), v(0, .05, from - long_ * .1), x * .8, hide);
   }

   // ---------------------------------------------------------------- the Gnawer: a file with feet

   static void gnawer(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("body", "root", v(0, .52, -.45));
      Floor13Bones.Line hind = new Floor13Bones.Line(row(0, .5, -.95, .34, .34, 1, 0, 0), row(0, .55, -.6, .52, .46, 1, 0, 0), row(0, .55, -.1, .5, .42, 1, 0, 0));
      flesh(s, hind, 4, HIDE, DUST, BELLY, .03);
      scutes(s, hind, .1, hind.length * .95, 5, .15, FOLD);
      s.bone("chest", "body", v(0, .55, -.1));
      Floor13Bones.Line front = new Floor13Bones.Line(row(0, .55, -.15, .52, .43, 1, 0, 0), row(0, .58, .25, .72, .54, 1, 0, 0), row(0, .56, .66, .54, .46, 1, 0, 0));
      flesh(s, front, 4, HIDE, DUST, BELLY, .03);
      scutes(s, front, .05, front.length * .85, 5, .18, FOLD);
      s.bone("neck", "chest", v(0, .56, .6));
      Floor13Bones.Line neck = new Floor13Bones.Line(row(0, .56, .55, .5, .42, 1, 0, 0), row(0, .5, .95, .46, .38, 1, 0, 0));
      flesh(s, neck, 2, HIDE, DUST, BELLY, .02);
      // the upper head: short, flat, a wedge of worn bone over it
      s.bone("head", "neck", v(0, .48, .92));
      round(s, v(0, .5, .84), v(0, .48, 1.16), X, .5, .32, HIDE);
      round(s, v(0, .47, 1.1), v(0, .42, 1.42), X, .38, .22, HIDE);
      s.bar(v(0, .65, .84), v(0, .56, 1.24), X, .36, .08, IVORY);
      s.bar(v(0, .6, 1.12), v(0, .49, 1.46), X, .24, .08, IVORY);
      s.bar(v(0, .67, .9), v(0, .58, 1.34), X, .09, .09, EDGE);
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(k * .2, .6, .86), v(k * .33, .66, .62), UP, .14, .07, FOLD);
         s.bar(v(k * .24, .52, .9), v(k * .37, .5, .68), UP, .12, .06, FOLD);
         s.box(k * .08 - .03, .46, 1.42, k * .08 + .03, .5, 1.47, PIT);
         for (int i = 0; i < 3; i++) {
            s.bar(v(k * (.18 - i * .03), .38, 1.12 + i * .12), v(k * (.17 - i * .03), .28, 1.13 + i * .12), X, .05, .05, IVORY);
         }
      }
      eyes(s, .2, .55, 1.12, .045, v(.8, .3, .5));
      collar(s, "neck", v(0, .52, .8), v(0, -.1, 1), .27, .06, v(0, .82, 1.05), .55);
      // the jaw: a spade of bare bone, longer than the head
      s.bone("jaw", "head", v(0, .36, .94));
      round(s, v(0, .3, .88), v(0, .24, 1.2), X, .44, .16, HIDE);
      s.bar(v(0, .3, 1.0), v(0, .19, 1.55), X, .42, .07, IVORY);
      s.bar(v(0, .25, 1.36), v(0, .17, 1.72), X, .54, .06, IVORY);
      s.bar(v(0, .18, 1.66), v(0, .15, 1.82), X, .6, .035, EDGE);
      s.bar(v(0, .27, 1.05), v(0, .2, 1.6), X, .1, .12, CLAW);
      for (int i = 0; i < 5; i++) {
         s.box(-.27 + i * .12, .13, 1.76, -.21 + i * .12, .18, 1.86 + .03 * (i % 2), EDGE);
      }
      for (int k = -1; k <= 1; k += 2) {
         s.bone("jaw", "head", null);
         s.bar(v(k * .23, .3, .95), v(k * .28, .24, 1.62), UP, .13, .05, IVORY);
         s.bar(v(k * .2, .36, .9), v(k * .22, .33, 1.2), UP, .1, .07, GUM);
         String side = k > 0 ? "L" : "R";
         leg(s, "arm" + side, "fore" + side, "chest", v(k * .3, .5, .34), v(k * .55, .36, .2), v(k * .54, .08, .42), new double[] {.32, .25, .22}, 4, .16, HIDE);
         leg(s, "thigh" + side, "shin" + side, "body", v(k * .22, .48, -.62), v(k * .42, .36, -.46), v(k * .42, .07, -.68), new double[] {.24, .17, .14}, 3, .08, HIDE);
      }
      tail(s, .48, -.92, .3, 1.15, HIDE, DUST);
   }

   // ---------------------------------------------------------------- the Hewer: an axe on two picks

   static void hewer(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("body", "root", v(0, 1.05, -.9));
      Floor13Bones.Line hind = new Floor13Bones.Line(row(0, .95, -1.55, .5, .55, 1, 0, 0), row(0, 1.05, -1.1, .72, .76, 1, 0, 0), row(0, 1.2, -.3, .84, .84, 1, 0, 0));
      flesh(s, hind, 4, HIDE, DUST, BELLY, .05);
      scutes(s, hind, .1, hind.length * .95, 5, .24, FOLD);
      s.bone("chest", "body", v(0, 1.22, -.3));
      Floor13Bones.Line front = new Floor13Bones.Line(row(0, 1.18, -.4, .86, .86, 1, 0, 0), row(0, 1.42, .2, 1.5, 1.14, 1, 0, 0), row(0, 1.42, .75, 1.36, 1.0, 1, 0, 0), row(0, 1.34, 1.1, .8, .74, 1, 0, 0));
      flesh(s, front, 6, HIDE, DUST, BELLY, .05);
      scutes(s, front, .1, front.length * .55, 4, .32, FOLD);
      for (int k = -1; k <= 1; k += 2) {
         // the shoulders: two slabs of muscle under old scars
         round(s, v(k * .56, 1.72, .1), v(k * .78, 1.2, .72), Z, .74, .5, HIDE);
         s.bar(v(k * .7, 1.84, .12), v(k * .98, 1.34, .62), Z, .5, .12, DUST);
         for (int i = 0; i < 3; i++) {
            s.bar(v(k * (.83 + i * .05), 1.72 - i * .14, .1 + i * .1), v(k * (.87 + i * .05), 1.6 - i * .14, .42 + i * .1), UP, .05, .05, FOLD);
         }
      }
      s.bone("neck", "chest", v(0, 1.4, 1.0));
      Floor13Bones.Line neck = new Floor13Bones.Line(row(0, 1.42, .85, .86, .82, 1, 0, 0), row(0, 1.4, 1.45, .62, .66, 1, 0, 0));
      flesh(s, neck, 3, HIDE, null, BELLY, .04);
      // bare throat, soft and dark red: it is seen when the plate is thrown up
      s.bar(v(0, 1.02, .98), v(0, 1.05, 1.46), X, .4, .1, GUM);
      s.bone("head", "neck", v(0, 1.4, 1.4));
      round(s, v(0, 1.36, 1.24), v(0, 1.24, 1.72), X, .62, .56, HIDE);
      round(s, v(0, 1.26, 1.62), v(0, 1.08, 2.2), X, .42, .4, HIDE);
      // the plate: one thick keel of ivory from the nose over the brow, hung with two cheeks, worn to an edge in front
      double[][] keel = {{1.0, 2.34}, {1.34, 2.26}, {1.56, 2.02}, {1.8, 1.82}, {2.42, .92}};
      double[][] top = {{.72, 1.86}, {1.0, 2.36}, {1.36, 2.36}, {1.74, 2.08}, {2.1, 1.66}, {2.4, 1.14}, {2.48, .8}};
      for (int i = 0; i + 1 < top.length; i++) {
         double[] a = v(0, top[i][1], top[i][0]), b = v(0, top[i + 1][1], top[i + 1][0]);
         double w = .5 - i * .035;
         double[] d = Sculpt.norm(Sculpt.sub(b, a)), n = Sculpt.norm(Sculpt.cross(d, X)), in = n[1] + n[2] > 0 ? v(-n[0], -n[1], -n[2]) : n;
         s.bar(add(a, in, .2, d, -.05, X, 0), add(b, in, .2, d, .05, X, 0), X, w, .3, IVORY);
         s.bar(add(a, in, .1, d, -.04, X, 0), add(b, in, .1, d, .04, X, 0), X, w * .56, .26, IVORY);
         s.bar(add(a, in, .02, d, -.04, X, 0), add(b, in, .02, d, .04, X, 0), X, w * .22, .2, EDGE);
         for (int k = -1; k <= 1; k += 2) {
            double[] p = add(a, in, .34, X, k * w * .42, X, 0), q = add(b, in, .34, X, k * w * .42, X, 0);
            s.bar(p, q, Sculpt.norm(add(v(k * .5, 0, 0), in, 1, X, 0, X, 0)), .42, .1, i % 2 == 0 ? IVORY : CLAW);
         }
      }
      for (int k = -1; k <= 1; k += 2) {
         // the plate's back corners and notches old blows left
         s.shard(v(k * .22, 2.0, .98), v(k * .52, 2.22, .5), .22, IVORY);
         s.shard(v(k * .26, 1.7, 1.02), v(k * .56, 1.72, .62), .18, CLAW);
         s.bar(v(k * .13, 2.12, 1.62), v(k * .2, 1.9, 1.7), Z, .04, .05, PIT);
         s.bar(v(k * .1, 1.6, 2.13), v(k * .18, 1.46, 2.12), Z, .04, .05, PIT);
      }
      eyes(s, .31, 1.42, 1.62, .06, v(1, .05, .5));
      s.bone("jaw", "head", v(0, 1.12, 1.5));
      round(s, v(0, 1.04, 1.42), v(0, .92, 1.9), X, .42, .22, HIDE);
      round(s, v(0, .94, 1.82), v(0, .84, 2.22), X, .3, .18, HIDE);
      for (int k = -1; k <= 1; k += 2) {
         for (int i = 0; i < 4; i++) {
            s.bar(v(k * (.18 - i * .02), 1.0 - i * .03, 1.72 + i * .13), v(k * (.17 - i * .02), 1.13 - i * .03, 1.73 + i * .13), X, .06, .06, IVORY);
         }
      }
      collar(s, "neck", v(0, 1.4, 1.2), v(0, -.05, 1), .44, .09, v(0, .78, 1.3), .85);
      for (int k = -1; k <= 1; k += 2) {
         String side = k > 0 ? "L" : "R";
         double[] sh = v(k * .72, 1.4, .5), el = v(k * 1.02, .84, .3), pa = v(k * .98, .2, .82);
         leg(s, "arm" + side, "fore" + side, "chest", sh, el, pa, new double[] {.66, .52, .4}, 0, 0, HIDE);
         // two picks to each hand, long as a sword, worn to a point
         for (int i = -1; i <= 1; i += 2) {
            double[] r = v(pa[0] + i * .15, .26, pa[2] + .22), m = v(pa[0] + i * .19, .3, pa[2] + .62), t = v(pa[0] + i * .2, .05, pa[2] + 1.12);
            s.bar(v(r[0], r[1], r[2] - .16), m, X, .17, .2, CLAW);
            s.bar(Sculpt.mix(r, m, .3), off(m, Sculpt.norm(Sculpt.sub(m, r)), .06), X, .12, .26, IVORY);
            s.bar(m, Sculpt.mix(m, t, .62), X, .12, .17, IVORY);
            s.bar(Sculpt.mix(m, t, .5), t, X, .07, .09, EDGE);
         }
         // what it breaks out of the ground to throw: only seen while it has it
         s.bone("rock" + side, "fore" + side, v(pa[0], .42, pa[2] + .72));
         lump(s, pa[0], .42, pa[2] + .72, .86, k);
         s.bone("fore" + side, "", null);
         leg(s, "thigh" + side, "shin" + side, "body", v(k * .34, 1.0, -1.05), v(k * .52, .7, -.72), v(k * .5, .1, -1.12), new double[] {.46, .32, .26}, 3, .14, HIDE);
      }
      tail(s, .92, -1.5, .46, 1.35, HIDE, DUST);
   }

   /** A broken lump of the great bone, violet where it broke. */
   private static void lump(SculptProps s, double x, double y, double z, double size, int salt) {
      double h = size / 2, t = .12 * salt * size;
      s.bar(v(x - h * .9, y - t, z), v(x + h * .9, y + t, z), Z, size * .8, size * .74, Floor13Bones.BODY);
      s.bar(v(x - h * .5, y + h * .3, z - h * .2), v(x + h * .62, y + h * .42 + t, z + h * .1), Z, size * .6, size * .4, Floor13Bones.TOP);
      s.bar(v(x - h * .4 * salt, y - h * .4, z - h * .7), v(x + h * .3, y + h * .1, z + h * .84), X, size * .56, size * .5, Floor13Bones.OLD);
      s.shard(v(x + h * .5, y + h * .2, z + h * .3), v(x + h * 1.2, y + h * .8, z + h * .5 * salt), size * .3, IVORY);
      s.shard(v(x - h * .5, y - h * .1, z + h * .2), v(x - h * 1.15, y + h * .3, z - h * .5 * salt), size * .3, CLAW);
      s.disc(v(x + h * .1, y - t, z + h * .9), Z, size * .24, size * .06, 6, SWOLLEN);
   }

   // ---------------------------------------------------------------- the Hauler: a bridge with legs

   static void hauler(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("body", "root", v(0, 2.0, -1.2));
      Floor13Bones.Line hind = new Floor13Bones.Line(row(0, 1.5, -2.4, 1.1, 1.2, 1, 0, 0), row(0, 1.9, -1.8, 1.9, 1.9, 1, 0, 0), row(0, 2.35, -.6, 2.4, 2.3, 1, 0, 0));
      flesh(s, hind, 5, HIDE, DUST, BELLY, .09);
      scutes(s, hind, .4, hind.length * .95, 4, .5, FOLD);
      s.bone("chest", "body", v(0, 2.4, -.5));
      Floor13Bones.Line front = new Floor13Bones.Line(row(0, 2.35, -.8, 2.42, 2.35, 1, 0, 0), row(0, 2.5, .1, 2.6, 2.6, 1, 0, 0), row(0, 2.2, 1.1, 2.2, 2.1, 1, 0, 0), row(0, 1.8, 1.8, 1.4, 1.4, 1, 0, 0));
      flesh(s, front, 6, HIDE, DUST, BELLY, .09);
      scutes(s, front, .1, front.length * .62, 4, .6, FOLD);
      // skin hanging in folds down the flanks
      for (int k = -1; k <= 1; k += 2) {
         for (int i = 0; i < 6; i++) {
            double z = -1.0 + i * .42, w = 1.24 - Math.abs(i - 2.6) * .09;
            s.bar(v(k * (w - .16), 3.05 - Math.abs(i - 2) * .12, z), v(k * w, 2.2, z + .06), Z, .26, .16, i % 2 == 0 ? FOLD : HIDE);
            s.bar(v(k * w, 2.3, z + .06), v(k * (w - .3), 1.3, z + .02), Z, .22, .16, i % 2 == 0 ? FOLD : HIDE);
         }
      }
      // the yoke: a leather saddle over the hump, three straps, copper rings
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * (i - .5) / 8, b = Math.PI * (i + .5) / 8;
         double[] p = v(Math.cos(a) * 1.38, 2.42 + Math.sin(a) * 1.36, .5), q = v(Math.cos(b) * 1.38, 2.42 + Math.sin(b) * 1.36, .5);
         s.bar(p, q, Z, .62, .14, Sculpt.LEATHER);
         s.bar(v(p[0] * 1.03, 2.42 + (p[1] - 2.42) * 1.03, .5), v(q[0] * 1.03, 2.42 + (q[1] - 2.42) * 1.03, .5), Z, .16, .14, Floor13Works.COPPER);
         if (i % 2 == 0) {
            s.disc(v(p[0] * 1.06, 2.42 + (p[1] - 2.42) * 1.06, .7), v(Math.cos(a), Math.sin(a), 0), .09, .12, 4, Sculpt.BRASS);
         }
      }
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(k * 1.4, 2.4, .5), v(k * 1.36, 2.1, -1.0), UP, .34, .14, Sculpt.LEATHER);
         s.bar(v(k * 1.36, 2.1, -.9), v(k * 1.16, 1.8, -1.9), UP, .3, .14, Sculpt.LEATHER);
         s.ring(v(k * 1.46, 2.3, .4), X, .28, .1, .12, 9, Floor13Works.COPPER, 0);
         s.ring(v(k * 1.2, 1.78, -1.95), v(1, 0, k * .4), .24, .1, .12, 9, Floor13Works.COPPER, 0);
         s.limb(v(k * 1.3, 2.36, .5), v(k * .4, 1.42, 1.3), .2, Sculpt.LEATHER);
      }
      s.bone("neck", "chest", v(0, 1.8, 1.6));
      Floor13Bones.Line neck = new Floor13Bones.Line(row(0, 1.85, 1.4, 1.36, 1.3, 1, 0, 0), row(0, 1.5, 2.3, .82, .84, 1, 0, 0));
      flesh(s, neck, 3, HIDE, DUST, BELLY, .07);
      s.bone("head", "neck", v(0, 1.5, 2.2));
      round(s, v(0, 1.52, 2.05), v(0, 1.38, 2.6), X, .78, .68, HIDE);
      round(s, v(0, 1.36, 2.5), v(0, 1.2, 3.05), X, .58, .46, HIDE);
      s.bar(v(0, 1.88, 2.1), v(0, 1.62, 2.68), X, .58, .14, IVORY);
      s.bar(v(0, 1.64, 2.6), v(0, 1.4, 3.04), X, .4, .12, IVORY);
      s.bar(v(0, 1.95, 2.16), v(0, 1.5, 2.96), X, .14, .14, DUST);
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(k * .3, 1.78, 2.12), v(k * .52, 1.86, 1.78), UP, .24, .12, FOLD);
         s.bar(v(k * .36, 1.54, 2.14), v(k * .56, 1.5, 1.8), UP, .22, .12, FOLD);
         s.box(k * .14 - .06, 1.24, 3.0, k * .14 + .06, 1.32, 3.1, PIT);
      }
      eyes(s, .36, 1.6, 2.5, .055, v(1, .1, .45));
      s.bone("jaw", "head", v(0, 1.2, 2.3));
      round(s, v(0, 1.14, 2.2), v(0, 1.0, 2.94), X, .56, .26, HIDE);
      for (int i = 0; i < 6; i++) {
         s.box(-.22 + i * .075, 1.1, 2.86, -.17 + i * .075, 1.2, 2.94, IVORY);
      }
      collar(s, "neck", v(0, 1.66, 1.9), v(0, -.35, 1), .66, .12, v(0, .84, 2.2), 1.1);
      for (int k = -1; k <= 1; k += 2) {
         String side = k > 0 ? "L" : "R";
         leg(s, "arm" + side, "fore" + side, "chest", v(k * .98, 1.9, .9), v(k * 1.12, 1.05, .74), v(k * 1.08, .2, 1.0), new double[] {1.06, .88, .8}, 4, .12, HIDE);
         leg(s, "thigh" + side, "shin" + side, "body", v(k * .78, 1.6, -1.5), v(k * .92, .95, -1.26), v(k * .9, .16, -1.6), new double[] {.84, .64, .56}, 3, .1, HIDE);
         // what pulls: from the ring at the hip back to the sled
         s.bone("trace" + side, "root", v(k * 1.2, 1.78, -1.95));
         Floor13Works.chain(s, v(k * 1.2, 1.78, -1.95), v(k * 1.2, 1.78, -2.95), .15);
      }
      tail(s, 1.4, -2.3, .72, 1.3, HIDE, DUST);
      s.bone("sled", "root", v(0, 0, 0));
      sled(s);
   }

   /** The sled on its runners, a sawn block chained to it. Its middle is the origin and its front looks south. */
   static void sled(SculptProps s) {
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(k * 1.02, .13, -1.3), v(k * 1.02, .13, 1.1), X, .26, .24, Sculpt.OAK);
         s.bar(v(k * 1.02, .1, 1.0), v(k * 1.02, .52, 1.62), X, .26, .22, Sculpt.OAK);
         s.bar(v(k * 1.02, .02, -1.32), v(k * 1.02, .02, 1.12), X, .2, .05, Sculpt.IRON);
         s.ring(v(k * 1.02, .52, 1.6), X, .17, .08, .1, 7, Floor13Works.COPPER, 0);
      }
      for (int i = 0; i < 5; i++) {
         s.box(-1.24, .24, -1.24 + i * .52, 1.24, .4 + .03 * (i & 1), -.84 + i * .52, i % 2 == 0 ? Sculpt.SPRUCE : Sculpt.OAK);
      }
      // each thing on it is a part of its own: a Hauler throws them, one after the other
      s.bone("cargo", "sled", v(0, .4, -.1));
      Floor13Works.sawn(s, 0, .4, -.1, 2, 2, 2.8, 0, true);
      for (int i = -1; i <= 1; i += 2) {
         double z = -.1 + i * .74;
         Floor13Works.chain(s, v(-1.1, .4, z), v(-1.04, 2.46, z), .14);
         Floor13Works.chain(s, v(-1.04, 2.48, z), v(1.04, 2.48, z), .14);
         Floor13Works.chain(s, v(1.04, 2.46, z), v(1.1, .4, z), .14);
      }
      double[][] lumps = {{-.42, 2.8, -.12, .78}, {.46, 2.76, .1, .66}, {.05, 2.78, -1.12, .72}};
      for (int i = 0; i < lumps.length; i++) {
         double[] l = lumps[i];
         s.bone("cut" + i, "sled", v(l[0], l[1], l[2]));
         lump(s, l[0], l[1], l[2], l[3], i % 2 == 0 ? 1 : -1);
      }
   }

   // ---------------------------------------------------------------- the Glut: a lantern with bars

   /** Where along the Glut's body each wave of light stands: 0 at the rump, 7 at the throat. */
   static final int WAVES = 8;

   /** {@code fat} from 1, as it is found, down to .6. */
   static void glut(SculptProps s, double fat) {
      s.blocksAt(0, 0, 0, 0);
      double w = .55 + .45 * fat, h = .62 + .38 * fat;
      s.bone("body", "root", v(0, 1.7 * h, -.9));
      Floor13Bones.Line hind = new Floor13Bones.Line(row(0, 1.25 * h, -2.5, 1.0 * w, 1.2 * h, 1, 0, 0), row(0, 1.7 * h, -1.9, 2.2 * w, 2.4 * h, 1, 0, 0), row(0, 2.0 * h, -.8, 3.1 * w, 3.3 * h, 1, 0, 0), row(0, 2.05 * h, .1, 3.2 * w, 3.5 * h, 1, 0, 0));
      swollen(s, hind, 6, 0, w);
      s.bone("chest", "body", v(0, 2.0 * h, .0));
      Floor13Bones.Line front = new Floor13Bones.Line(row(0, 2.05 * h, 0, 3.18 * w, 3.45 * h, 1, 0, 0), row(0, 1.95 * h, .9, 2.8 * w, 3.0 * h, 1, 0, 0), row(0, 1.75 * h, 1.7, 1.7 * w, 1.9 * h, 1, 0, 0));
      swollen(s, front, 4, 6, w);
      s.bone("neck", "chest", v(0, 1.75 * h, 1.6));
      Floor13Bones.Line neck = new Floor13Bones.Line(row(0, 1.78 * h, 1.4, 1.5 * w, 1.6 * h, 1, 0, 0), row(0, 1.45 * h, 2.2, .86 * w + .1, .9 * h, 1, 0, 0), row(0, 1.3 * h, 2.75, .62, .62, 1, 0, 0));
      swollen(s, neck, 3, 10, w);
      // folds where the head sinks in
      for (int i = 0; i < 3; i++) {
         Floor13Bones.At a = neck.at(neck.length * (.5 + i * .17));
         round(s, add(a.p(), Z, -.07, UP, 0, X, 0), add(a.p(), Z, .07, UP, 0, X, 0), X, a.wide() * 1.14, a.deep() * 1.12, PALLID);
      }
      // the head: pale, blind, too small
      double y = 1.3 * h;
      s.bone("head", "neck", v(0, y, 2.65));
      round(s, v(0, y + .02, 2.55), v(0, y - .06, 3.0), X, .6, .54, PALLID);
      round(s, v(0, y - .04, 2.92), v(0, y - .16, 3.5), X, .44, .36, PALLID);
      s.bar(v(0, y + .26, 2.6), v(0, y + .08, 3.36), X, .16, .08, DUST);
      for (int k = -1; k <= 1; k += 2) {
         // eyes grown over
         s.disc(v(k * .25, y + .08, 2.96), v(k, .2, .5), .12, .08, 5, FOLD);
         s.bar(v(k * .27, y + .07, 2.88), v(k * .24, y + .04, 3.06), UP, .03, .06, PIT);
         s.box(k * .1 - .04, y - .1, 3.46, k * .1 + .04, y - .04, 3.54, PIT);
         s.shard(v(k * .26, y + .06, 2.6), v(k * .42, y + .1, 2.3), .14, PALLID);
      }
      s.bone("jaw", "head", v(0, y - .24, 2.75));
      round(s, v(0, y - .26, 2.68), v(0, y - .36, 3.4), X, .4, .2, PALLID);
      s.bar(v(0, y - .2, 2.9), v(0, y - .28, 3.38), X, .26, .06, WET);
      for (int k = -1; k <= 1; k += 2) {
         for (int i = 0; i < 4; i++) {
            s.bar(v(k * (.17 - i * .02), y - .24, 3.0 + i * .12), v(k * (.17 - i * .02), y - .13, 3.01 + i * .12), X, .05, .05, CLAW);
         }
      }
      // it runs from the jaw
      s.bone("drip", "jaw", v(0, y - .36, 3.3));
      s.bar(v(.06, y - .36, 3.32), v(.06, y - .74, 3.32), X, .07, .07, WET);
      s.bar(v(-.1, y - .36, 3.2), v(-.1, y - .58, 3.2), X, .06, .06, WET);
      s.bar(v(.06, y - .7, 3.32), v(.06, y - .84, 3.32), v(1, 0, 1), .11, .11, WET);
      for (int k = -1; k <= 1; k += 2) {
         String side = k > 0 ? "L" : "R";
         double a = 1.18 * w, b = .74 * w;
         leg(s, "arm" + side, "fore" + side, "chest", v(k * a, 1.4 * h, 1.0), v(k * (a + .3), .84, .8), v(k * (a + .26), .15, 1.14), new double[] {.8 * w + .1, .56, .5}, 4, .2, PALLID);
         leg(s, "thigh" + side, "shin" + side, "body", v(k * b * 1.3, 1.1 * h, -1.5), v(k * (b * 1.3 + .3), .74, -1.2), v(k * (b * 1.3 + .28), .12, -1.56), new double[] {.7 * w + .06, .44, .38}, 3, .14, PALLID);
      }
      tail(s, 1.12 * h, -2.45, .74 * w, 1.7, SWOLLEN, null);
      if (fat < .95) {
         // the seams it split
         s.bone("body", "", null);
         for (int k = -1; k <= (fat < .75 ? 1 : -1); k += 2) {
            for (int i = 0; i < 4; i++) {
               double z = -1.2 + i * .34;
               s.bar(v(k * 1.36 * w, 2.5 * h - .1 * (i & 1), z), v(k * 1.42 * w, 2.5 * h - .1 * (i + 1 & 1), z + .36), UP, .16, .16, WET);
               s.bar(v(k * 1.5 * w, 2.4 * h, z + .1), v(k * 1.5 * w, 1.5 * h - .2 * (i & 1), z + .1), Z, .08, .12, WET);
            }
         }
      }
   }

   /** Hide so thin that the light in it shows, and black against that its own ribs and spine. */
   private static void swollen(SculptProps s, Floor13Bones.Line line, int parts, int first, double w) {
      String on = first == 0 ? "body" : first == 6 ? "chest" : "neck";
      double step = line.length / parts;
      for (int i = 0; i < parts; i++) {
         Floor13Bones.At a = line.at(i * step), b = line.at((i + 1) * step), m = line.at((i + .5) * step);
         double[] d = Sculpt.norm(Sculpt.sub(b.p(), a.p()));
         s.bone(on, "", null);
         round(s, off(a.p(), d, -step * .12), off(b.p(), d, step * .12), X, m.wide(), m.deep(), i % 2 == 0 ? SWOLLEN : THIN);
         // a rib on each side, from the spine down and round, thinner as it goes
         double[] c = m.p();
         double rw = m.wide() * .55 + .03, rh = m.deep() * .55 + .03;
         if (first < 10) {
            for (int k = -1; k <= 1; k += 2) {
               double[] last = v(k * rw * .1, c[1] + rh * 1.0, c[2]);
               for (int j = 1; j <= 5; j++) {
                  double q = Math.toRadians(90 - j * 31);
                  double cut = Math.abs(Math.sin(2 * q)) * .015;
                  double[] p = v(k * rw * Math.cos(q) * (1 - cut), c[1] + rh * Math.sin(q) * (1 - cut), c[2] - j * .05);
                  s.bar(last, p, Z, .24 - j * .024, .16, BLACKBONE);
                  last = p;
               }
            }
         }
         double[] spine = v(0, c[1] + rh, c[2]);
         s.box(-.14, spine[1] - .12, c[2] - step * .36, .14, spine[1] + .1, c[2] + step * .36, BLACKBONE);
         s.bar(v(0, spine[1], c[2] + .06), v(0, spine[1] + .3 * w + .06, c[2] - .14), X, .1, .16, BLACKBONE);
         // the wave of light, unseen until it runs
         int n = first == 0 ? i : first == 6 ? 5 + (i + 1) / 2 : 7;
         if (first < 10 || i == 1) {
            s.bone("wave" + Math.min(WAVES - 1, n), on, v(0, c[1], c[2]));
            round(s, v(0, c[1], c[2] - step * .16), v(0, c[1], c[2] + step * .16), X, m.wide() * 1.035, m.deep() * 1.035, WAVE);
         }
      }
   }

   /** What is left of it: small, grey, as if asleep. */
   static void husk(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("body", "root", v(0, 0, 0));
      Floor13Bones.Line line = new Floor13Bones.Line(row(.5, .36, -1.5, .3, .34, 1, 0, 0), row(.1, .5, -.9, .7, .8, 1, 0, 0), row(0, .52, 0, .86, .92, 1, 0, 0), row(.1, .46, .8, .66, .7, 1, 0, 0), row(.42, .3, 1.4, .4, .4, 1, 0, 0));
      flesh(s, line, 9, FOLD, HIDE, BELLY, .05);
      for (int i = 0; i < 6; i++) {
         for (int k = -1; k <= 1; k += 2) {
            double z = -.8 + i * .3;
            s.bar(v(k * .16, 1.0, z), v(k * .47, .66, z - .06), Z, .08, .08, DUST);
            s.bar(v(k * .47, .66, z - .06), v(k * .4, .2, z - .1), Z, .07, .07, DUST);
         }
      }
      round(s, v(.44, .26, 1.3), v(.74, .16, 1.95), X, .36, .28, PALLID);
      s.bar(v(.5, .4, 1.4), v(.72, .28, 1.86), X, .1, .06, DUST);
      for (int k = -1; k <= 1; k += 2) {
         round(s, v(k * .3, .4, .7), v(k * .72, .14, .98), UP, .2, .2, FOLD);
         round(s, v(k * .72, .12, .9), v(k * .6, .08, 1.4), UP, .18, .14, FOLD);
         round(s, v(k * .3, .36, -.9), v(k * .66, .12, -.6), UP, .18, .18, FOLD);
      }
      for (int i = 0; i < 7; i++) {
         double a = 2.2 + i * .28, b = a + .3, r = 1.0;
         round(s, v(.9 + Math.cos(a) * r - .1, .16, -1.5 + Math.sin(a) * r - .7), v(.9 + Math.cos(b) * r - .1, .15, -1.5 + Math.sin(b) * r - .7), UP, .26 - i * .025, .24 - i * .022, FOLD);
      }
   }
}
