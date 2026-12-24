package com.sololeveling;

/**
 * The crown of floors 16, 17 and 20: always one size, the king's ({@code SculptBodies.crown} at the size he wears it in
 * his bed). Eight sides, eight points, tall and short in turn, and six ways to be wrong (docs/floors/16-crown-foundry.md,
 * section 5a). A refused crown has a notch filed in its front (+z); one that was passed has none.
 */
public final class Floor16Crown {
   public static final int PLAIN = 1, THORNED = 2, CLOSED = 3, SLUMPED = 4, BLIND = 5, ROOTED = 6, KINDS = 6;
   /** Its radius to the middle of the band, in units of 1/16 block: 0.95 blocks across, whoever wears it. */
   public static final double RADIUS = 7.6;
   /** From the band's foot to the tall points' ends at that radius, in units. */
   public static final double HIGH = 10.45;

   private Floor16Crown() {
   }

   /** The crown in gold. {@code foot} is the middle of the band's lower edge, in the shape's own units; about 40 boxes. */
   public static void draw(SculptProps s, double[] foot, double radius, int kind, boolean notch) {
      draw(s, foot, radius, kind, notch, Sculpt.GOLD, Sculpt.OLDBRASS);
   }

   /** The same in other metals: white-hot from the mould, or dull. */
   public static void draw(SculptProps s, double[] foot, double radius, int kind, boolean notch, Sculpt.Mat metal, Sculpt.Mat inside) {
      double k = radius / 4;
      double[] up = Sculpt.v(0, 1, 0);
      for (int i = 0; i < 8; i++) {
         double a = i * 45, b = a + 45;
         double[] p = at(foot, a, radius, .9 * k), q = at(foot, b, radius, .9 * k), p1 = at(foot, a, radius - .58 * k, .9 * k), q1 = at(foot, b, radius - .58 * k, .9 * k);
         // the sides run a little past each other, so the corners are closed; the filed ones stop short
         double from = notch && i == 0 ? .15 : -.05, to = notch && i == 7 ? .85 : 1.05;
         s.bar(Sculpt.mix(p, q, from), Sculpt.mix(p, q, to), up, (1.8 + (i & 1) * .03) * k, .8 * k, metal);
         s.bar(Sculpt.mix(p1, q1, from), Sculpt.mix(p1, q1, to), up, (1.56 + (i & 1) * .03) * k, .36 * k, inside);
      }
      for (int i = 0; i < 8; i++) {
         double a = (i + .5) * 45;
         boolean tall = i % 2 == 0;
         switch (kind) {
            case THORNED -> {
               double h = tall ? 5.5 : 4.1;
               s.bar(at(foot, a, radius, 1.3 * k), at(foot, a, radius * 1.05, 2.9 * k), side(a), 1.6 * k, .62 * k, metal);
               for (int j = -1; j <= 1; j += 2) {
                  s.bar(at(foot, a + j * 4, radius * 1.04, 2.4 * k), at(foot, a + j * 15, radius * (1.2 + .05 * j), h * k), side(a), .62 * k, .5 * k, metal);
               }
            }
            case CLOSED -> {
               double h = tall ? 1 : .94;
               s.bar(at(foot, a, radius, 1.3 * k), at(foot, a, radius * 1.1, 3.4 * h * k), side(a), 1.4 * k, .56 * k, metal);
               s.bar(at(foot, a, radius * 1.1, 3.2 * h * k), at(foot, a, radius * .74, 5.1 * h * k), side(a), 1 * k, .5 * k, metal);
               s.bar(at(foot, a, radius * .78, 4.95 * h * k), at(foot, a, radius * .04, 5.9 * h * k), side(a), .66 * k, .44 * k, metal);
            }
            case SLUMPED -> {
               // one side has run down like wax
               double run = (1 + Math.sin(Math.toRadians(a))) / 2, h = (tall ? 5.5 : 3.9) * (1 - .62 * run * run);
               s.bar(at(foot, a, radius, 1.2 * k), at(foot, a, radius * (1.06 + .16 * run), (1.2 + (h - 1.2) * .55) * k), side(a), 1.7 * k, .66 * k, metal);
               s.bar(at(foot, a, radius * (1.05 + .15 * run), (1.2 + (h - 1.2) * .5) * k), at(foot, a + run * 9, radius * (1.12 + .44 * run), (h - run * .9) * k), side(a), .9 * k, .56 * k, metal);
               if (run > .5) {
                  s.shard(at(foot, a - 6, radius * 1.05, .9 * k), at(foot, a - 4, radius * 1.09, (-1.1 - 1.3 * run * (i % 3 == 0 ? 1.4 : .7)) * k), .62 * k, metal);
               }
            }
            case BLIND -> {
               double[] p = at(foot, a, radius * Math.cos(Math.PI / 8), 3.5 * k), t = side(a);
               for (int j = -1; j <= 1; j += 2) {
                  double[] c = Sculpt.v(p[0] + t[0] * j * .98 * k, p[1], p[2] + t[2] * j * .98 * k);
                  s.bar(Sculpt.v(c[0], c[1] - 1.9 * k, c[2]), Sculpt.v(c[0], c[1] + (1.9 + (i % 2) * .07) * k, c[2]), t, 1.32 * k, .6 * k, metal);
               }
               s.bar(Sculpt.v(p[0], p[1] + 1.35 * k, p[2]), Sculpt.v(p[0], p[1] + 2.05 * k, p[2]), t, 3 * k, .74 * k, metal);
            }
            default -> {
               double h = tall ? 5.5 : 3.9;
               s.bar(at(foot, a, radius, 1.2 * k), at(foot, a, radius * 1.065, (1.2 + (h - 1.2) * .58) * k), side(a), 1.7 * k, .64 * k, metal);
               s.bar(at(foot, a, radius * 1.06, (1.2 + (h - 1.2) * .52) * k), at(foot, a, radius * 1.12, h * k), side(a), .86 * k, .5 * k, metal);
               if (kind == ROOTED) {
                  double low = tall ? -4.4 : -2.6;
                  s.bar(at(foot, a, radius, .5 * k), at(foot, a, radius * .99, low * .58 * k), side(a), 1.35 * k, .58 * k, metal);
                  s.bar(at(foot, a, radius * .99, low * .5 * k), at(foot, a, radius * .93, low * k), side(a), .6 * k, .44 * k, metal);
               } else if (tall) {
                  // where the king's stones sit: a claw with nothing in it
                  for (int j = -1; j <= 1; j += 2) {
                     s.bar(at(foot, a + j * 5, radius * 1.1, 1.3 * k), at(foot, a + j * 3.4, radius * 1.17, 2.7 * k), side(a), .3 * k, .3 * k, inside);
                  }
               }
            }
         }
      }
      if (kind == CLOSED) {
         s.disc(Sculpt.v(foot[0], foot[1] + 5.95 * k, foot[2]), Sculpt.v(0, 1, 0), .8 * k, .7 * k, 3, metal);
      }
   }

   /** For heaps and pillars, 14 boxes: the band and six of its points. */
   public static void drawFar(SculptProps s, double[] foot, double radius, int kind) {
      drawFar(s, foot, radius, kind, Sculpt.GOLD);
   }

   static void drawFar(SculptProps s, double[] foot, double radius, int kind, Sculpt.Mat metal) {
      double k = radius / 4;
      double[] up = Sculpt.v(0, 1, 0);
      for (int i = 0; i < 8; i++) {
         s.bar(at(foot, i * 45 - 1.5, radius, .9 * k), at(foot, i * 45 + 46.5, radius, .9 * k), up, (1.8 + (i & 1) * .04) * k, .8 * k, metal);
      }
      for (int i = 0; i < 6; i++) {
         int n = i < 4 ? i * 2 : (i - 4) * 4 + 1;
         double a = (n + .5) * 45;
         boolean tall = i < 4;
         switch (kind) {
            case CLOSED -> s.bar(at(foot, a, radius * 1.02, 1.3 * k), at(foot, a, radius * .1, 5.8 * k), side(a), 1.1 * k, .5 * k, metal);
            case BLIND -> s.bar(at(foot, a, radius * .93, 1.5 * k), at(foot, a, radius * .93, 5.45 * k), side(a), 2.7 * k, .6 * k, metal);
            case SLUMPED -> {
               double run = (1 + Math.sin(Math.toRadians(a))) / 2;
               s.bar(at(foot, a, radius, 1.2 * k), at(foot, a, radius * (1.12 + .5 * run), (tall ? 5.5 : 3.9) * (1 - .7 * run) * k), side(a), 1.2 * k, .6 * k, metal);
            }
            case THORNED -> s.bar(at(foot, a, radius, 1.2 * k), at(foot, a + (n % 4 == 0 ? 13 : -13), radius * 1.2, (tall ? 5.5 : 4.1) * k), side(a), .8 * k, .55 * k, metal);
            case ROOTED -> s.bar(at(foot, a, radius * .96, (tall ? -4 : -2.6) * k), at(foot, a, radius * 1.1, (tall ? 5.4 : 3.8) * k), side(a), 1 * k, .5 * k, metal);
            default -> s.bar(at(foot, a, radius, 1.2 * k), at(foot, a, radius * 1.12, (tall ? 5.5 : 3.9) * k), side(a), 1.2 * k, .56 * k, metal);
         }
      }
   }

   /** A place on the crown: degrees round from the front, how far out, how high over its foot. */
   private static double[] at(double[] foot, double degrees, double out, double up) {
      double a = Math.toRadians(degrees);
      return Sculpt.v(foot[0] + Math.sin(a) * out, foot[1] + up, foot[2] + Math.cos(a) * out);
   }

   /** Along the band there. */
   private static double[] side(double degrees) {
      double a = Math.toRadians(degrees);
      return Sculpt.v(Math.cos(a), 0, -Math.sin(a));
   }

   /**
    * Puts a copy of all of {@code from} into {@code s}, in the bone being drawn: its own up turned to {@code up}, spun
    * about it, its origin at {@code at} (in blocks). For things that lie every way.
    */
   static void stamp(SculptProps s, SculptProps from, double[] at, double[] up, double spin, double size) {
      double[] y = Sculpt.norm(up), x0 = Sculpt.norm(Sculpt.cross(Math.abs(y[0]) > .9 ? Sculpt.v(0, 0, 1) : Sculpt.v(1, 0, 0), y)), z0 = Sculpt.cross(x0, y);
      double c = Math.cos(spin), q = Math.sin(spin);
      double[] x = Sculpt.v(x0[0] * c + z0[0] * q, x0[1] * c + z0[1] * q, x0[2] * c + z0[2] * q), z = Sculpt.cross(x, y);
      for (Sculpt.Bone bone : from.bones) {
         for (Sculpt.Box b : bone.boxes) {
            double[] m = turn(x, y, z, b.cx * size, b.cy * size, b.cz * size);
            s.raw(Sculpt.v(at[0] + m[0], at[1] + m[1], at[2] + m[2]), turn(x, y, z, b.r[0], b.r[1], b.r[2]), turn(x, y, z, b.r[3], b.r[4], b.r[5]),
               turn(x, y, z, b.r[6], b.r[7], b.r[8]), b.hx * size, b.hy * size, b.hz * size, b.m);
         }
      }
   }

   private static double[] turn(double[] x, double[] y, double[] z, double a, double b, double c) {
      return Sculpt.v(x[0] * a + y[0] * b + z[0] * c, x[1] * a + y[1] * b + z[1] * c, x[2] * a + y[2] * b + z[2] * c);
   }
}
