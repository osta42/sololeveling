package com.sololeveling;

import static com.sololeveling.Sculpt.cross;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.v;

import java.util.ArrayList;
import java.util.List;

/**
 * The great tree of the Crows' Assize, worked out once: its thick boughs are laid in blocks, its twigs are carved, and the
 * crows know where to sit. A thousand years of one wind have bent it to the east. (docs/gates/d5-crows-assize.md)
 */
final class GateD5Tree {
   static final int X = 0, Z = -27;

   /** A piece of a bough: from, to, how thick at either end, and how often it has forked. */
   record Bough(double[] a, double[] b, double w0, double w1, int deep) {
      double thick() {
         return (this.w0 + this.w1) / 2;
      }
   }

   private static List<Bough> made;

   private GateD5Tree() {
   }

   static synchronized List<Bough> boughs() {
      if (made == null) {
         List<Bough> all = new ArrayList<>();
         grow(all, v(X, -1, Z), norm(v(-.05, 1, .05)), 33, 7.4, 0, 9);
         made = List.copyOf(all);
      }
      return made;
   }

   private static void grow(List<Bough> all, double[] from, double[] way, double length, double wide, int deep, int seed) {
      double[] at = from, dir = way;
      int n = deep == 0 ? 7 : deep == 1 ? 6 : 4;
      for (int i = 0; i < n; i++) {
         double k = deep == 0 ? .12 : .3;
         dir = norm(v(dir[0] + k * (hash(seed, i, 1) - .5) * 1.6 + (deep > 0 ? .085 : .03), dir[1] + k * (hash(seed, i, 2) - .46) * 1.1 + (deep > 1 ? .05 : 0), dir[2] + k * (hash(seed, i, 3) - .5) * 1.6));
         double[] to = v(at[0] + dir[0] * length / n, at[1] + dir[1] * length / n, at[2] + dir[2] * length / n);
         double w0 = wide * (1 - .62 * i / n), w1 = wide * (1 - .62 * (i + 1) / n);
         all.add(new Bough(at, to, w0, w1, deep));
         if (deep < 4 && (deep > 0 ? i > 0 : i > 2) && w1 > .12) {
            int kids = deep == 0 ? i > 4 ? 3 : 2 : 1 + (hash(seed, i, 7) > .55 ? 1 : 0);
            for (int c = 0; c < kids; c++) {
               double a = Math.PI * 2 * (hash(seed, i, 11 + c) * .4 + c / (double)kids + i * .29), s = deep == 0 ? 1.15 : .95;
               double[] side = norm(cross(dir, Math.abs(dir[1]) > .8 ? v(1, 0, 0) : v(0, 1, 0))), up = cross(dir, side);
               double co = Math.cos(a) * s, si = Math.sin(a) * s;
               double[] next = norm(v(dir[0] + side[0] * co + up[0] * si, dir[1] * .9 + side[1] * co + up[1] * si + (deep == 0 ? .1 : .06), dir[2] + side[2] * co + up[2] * si));
               grow(all, to, next, length * (deep == 0 ? .62 : .6) * (.75 + .5 * hash(seed, i, 21 + c)), w1 * (deep == 0 ? .62 : .66), deep + 1, seed * 31 + i * 7 + c * 3 + 1);
            }
         }
         at = to;
      }
   }
}
