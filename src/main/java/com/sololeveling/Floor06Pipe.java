package com.sololeveling;

/**
 * The violet fluid in its glass, as every floor of the descent shows it (docs/floors/06-pump-house.md, 5a): round, brass
 * bound, one hard light along the glass. Made on floor 6 for floors 9, 13 and 15 too. Drawn in whatever units the shape is
 * in: 1/16 of a block, or blocks after {@code blocksAt}.
 *
 * <p>The fluid always runs from the first end to the second. To see it run, add {@link #slug} as a bone of its own and
 * move it along ({@code client.Floor06Art.flow}).
 */
public final class Floor06Pipe {
   /** The fluid behind glass; its dark foot; the light on the glass; a slug of bright fluid; glass with nothing in it. */
   public static final Sculpt.Mat FLUID = Sculpt.mat(Sculpt.CRYSTAL, .6, 0, 0x8a48e0, 0x7a3ccc, 0x9a5cf0, 0x6f36bc), FOOT = Sculpt.mat(Sculpt.GLOW, .6, 0, 0x4a2486),
      SHINE = Sculpt.mat(Sculpt.GLOW, .9, 0, 0xe6d6ff), SLUG = Sculpt.mat(Sculpt.GLOW, .9, 0, 0xc9a2ff), EMPTY = Sculpt.mat(Sculpt.CRYSTAL, 0, .8, 0x1c1828, 0x241e34, 0x17131f);

   private Floor06Pipe() {
   }

   /** A straight tube. {@code thick} is the glass across: 0.3, 0.8 or 2 blocks. */
   public static void pipe(Sculpt s, double[] from, double[] to, double thick) {
      pipe(s, from, to, thick, 0, true);
   }

   /** A tube that hangs {@code sag} below the straight line at its middle; empty and dark if it is not {@code fed}. */
   public static void pipe(Sculpt s, double[] from, double[] to, double thick, double sag, boolean fed) {
      double length = length(from, to);
      if (length < 1e-6) {
         return;
      }
      int parts = sag == 0 ? 1 : 8;
      double[] last = from;
      for (int i = 1; i <= parts; i++) {
         double[] next = along(from, to, sag, i / (double)parts), d = Sculpt.norm(Sculpt.sub(next, last)), side = side(d), up = Sculpt.cross(d, side);
         if (up[1] < 0 || Math.abs(up[1]) < 1e-6 && up[2] < 0) {
            up = Sculpt.v(-up[0], -up[1], -up[2]);
         }
         // a hair over, so a bend shows no gap
         double[] a = i == 1 ? last : off(last, d, -thick * .06), b = i == parts ? next : off(next, d, thick * .06);
         round(s, a, b, thick * .9, fed ? FLUID : EMPTY);
         double[] corner = Sculpt.norm(Sculpt.v(up[0] * .8 - side[0] * .6, up[1] * .8 - side[1] * .6, up[2] * .8 - side[2] * .6));
         double[] ha = off(a, corner, thick * .455), hb = off(b, corner, thick * .455);
         s.bar(ha, hb, Sculpt.cross(d, corner), thick * .085, thick * .06, fed ? SHINE : Sculpt.IRON);
         s.bar(off(a, up, -thick * .44), off(b, up, -thick * .44), side, thick * .4, thick * .07, FOOT);
         last = next;
      }
      // bands: the usual one a quarter as long as the glass is thick, every third double, and a collar at both ends
      double blocks = thick * s.unit, step = (blocks < .5 ? 1.5 : blocks < 1.4 ? 3 : 4) / s.unit, band = thick * .25;
      int n = Math.max(1, (int)Math.round(length / step));
      for (int i = 1; i < n; i++) {
         double t = i / (double)n;
         band(s, from, to, sag, t, length, thick, band, blocks > .5);
         if (i % 3 == 0) {
            band(s, from, to, sag, t + band * 1.7 / length, length, thick, band, false);
            double[] at = along(from, to, sag, t + band * .85 / length);
            s.disc(off(at, Sculpt.v(0, 1, 0), thick * .62), Sculpt.v(0, 1, 0), thick * .16, thick * .2, 4, Sculpt.BRASS);
         }
      }
      collar(s, from, along(from, to, sag, .02), thick);
      collar(s, to, along(from, to, sag, .98), thick);
   }

   private static void band(Sculpt s, double[] from, double[] to, double sag, double t, double length, double thick, double band, boolean bolts) {
      double[] a = along(from, to, sag, Math.max(0, t - band / 2 / length)), b = along(from, to, sag, Math.min(1, t + band / 2 / length));
      round(s, a, b, thick * 1.12, Sculpt.BRASS);
      if (bolts) {
         double[] d = Sculpt.norm(Sculpt.sub(b, a)), side = side(d), mid = Sculpt.mix(a, b, .5);
         for (int k = -1; k <= 1; k += 2) {
            s.bar(off(mid, side, k * thick * .54), off(mid, side, k * thick * .66), d, band * .5, band * .5, Sculpt.OLDBRASS);
         }
      }
   }

   private static void collar(Sculpt s, double[] end, double[] in, double thick) {
      double[] d = Sculpt.norm(Sculpt.sub(in, end));
      round(s, end, off(end, d, thick * .38), thick * 1.24, Sculpt.BRASS);
      round(s, off(end, d, thick * .1), off(end, d, thick * .22), thick * 1.42, Sculpt.OLDBRASS);
   }

   /** A slug of bright fluid at the start of a tube, as a bone of its own: a swelling with soft ends. */
   public static void slug(SculptProps s, String bone, String parent, double[] from, double[] to, double thick) {
      double[] d = Sculpt.norm(Sculpt.sub(to, from));
      s.bone(bone, parent, from);
      round(s, off(from, d, -thick * .9), off(from, d, thick * .9), thick * .965, SLUG);
      round(s, off(from, d, -thick * 1.5), off(from, d, thick * 1.5), thick * .94, Floor06Shapes.PALEFLUID);
   }

   /** Where a hanging tube is, a share of the way along. */
   public static double[] along(double[] from, double[] to, double sag, double t) {
      double[] p = Sculpt.mix(from, to, t);
      p[1] -= sag * 4 * t * (1 - t);
      return p;
   }

   /** Two bars turned an eighth against each other: round enough. */
   static void round(Sculpt s, double[] a, double[] b, double wide, Sculpt.Mat m) {
      double[] d = Sculpt.norm(Sculpt.sub(b, a)), side = side(d), n = Sculpt.cross(d, side);
      double flat = wide * .765;
      s.bar(a, b, side, wide, flat * .56, m);
      s.bar(a, b, n, wide, flat * .56, m);
      s.bar(a, b, Sculpt.v(side[0] + n[0], side[1] + n[1], side[2] + n[2]), flat, flat, m);
      s.bar(a, b, side, flat, flat, m);
   }

   static double[] side(double[] d) {
      return Sculpt.norm(Sculpt.cross(Math.abs(d[1]) > .9 ? Sculpt.v(0, 0, 1) : Sculpt.v(0, 1, 0), d));
   }

   static double[] off(double[] p, double[] d, double by) {
      return Sculpt.v(p[0] + d[0] * by, p[1] + d[1] * by, p[2] + d[2] * by);
   }

   private static double length(double[] a, double[] b) {
      double[] l = Sculpt.sub(b, a);
      return Math.sqrt(Sculpt.dot(l, l));
   }
}
