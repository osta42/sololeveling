package com.hollowcrown;

import java.util.Map;
import java.util.Random;

/**
 * What stands and lies on the open ash: dead trees, wind-cut rock, driftwood and the last walls of the buried land.
 * Flora places them. Unlike Trees' shapes, each one is made for its own spot: it knows which way the wind blows, which
 * way a blast threw it and how the ground runs under it, so nothing is turned by quarters and nothing repeats.
 * Angles are radians from east (+x) towards south (+z). The wind comes from the west. No game classes.
 */
final class WasteShapes {
   /** The ground's height near a shape, counted from the ground at its foot. */
   interface Lie {
      int at(int dx, int dz);
   }

   /** A kind of dead wood: the trunk and the twigs' fence. */
   record Wood(int bark, int twig) {
   }

   static final Wood GREY = new Wood(Mat.ACACIA_WOOD, Mat.DARK_OAK_FENCE), BONE = new Wood(Mat.BONE, Mat.BIRCH_FENCE), DARK = new Wood(Mat.DARK_OAK_WOOD, Mat.DARK_OAK_FENCE);

   /** A kind of rock: the main stone, the bands and seams through it, and the paler or darker face. */
   record Rock(int main, int band, int face) {
   }

   static final Rock PALE = new Rock(Mat.ANDESITE, Mat.TUFF, Mat.STONE), WORN = new Rock(Mat.TUFF, Mat.ANDESITE, Mat.STONE), CINDER = new Rock(Mat.BLACKSTONE, Mat.SMOOTH_BASALT, Mat.COBBLED_DEEPSLATE);
   static final Rock SALT = new Rock(Mat.DIORITE, Mat.CALCITE, Mat.ANDESITE), DEEP = new Rock(Mat.DEEPSLATE, Mat.COBBLED_DEEPSLATE, Mat.TUFF);

   private static final double TURN = Math.PI * 2, UP = Math.PI / 2;
   /** Where the wind blows to: east and a little south, as the dunes lie. */
   static final double WIND = 0.28;

   private WasteShapes() {
   }

   // ---- wood ----

   /** Draws limbs. A limb is a ball of wood drawn along a bending line, then single blocks, then a fence at its end. */
   private static final class Pen {
      final Trees.B b;
      final Wood wood;

      Pen(Random rnd, Wood wood) {
         this.b = new Trees.B(rnd);
         this.wood = wood;
      }

      double r() {
         return this.b.r();
      }

      double r(double from, double to) {
         return from + (to - from) * this.b.r();
      }

      void ball(double x, double y, double z, double r, int axis) {
         int ix = (int) Math.round(x), iy = (int) Math.round(y), iz = (int) Math.round(z), n = (int) Math.ceil(r);
         for (int dx = -n; dx <= n; dx++) {
            for (int dy = -n; dy <= n; dy++) {
               for (int dz = -n; dz <= n; dz++) {
                  double ex = ix + dx - x, ey = iy + dy - y, ez = iz + dz - z;
                  if (ex * ex + ey * ey + ez * ez <= r * r + 0.15) {
                     this.b.hard(ix + dx, iy + dy, iz + dz, Mat.of(this.wood.bark, axis));
                  }
               }
            }
         }
      }

      /**
       * A limb from x, y, z. `az`, `el`: where it sets out to; `lift`: how much its steepness changes in a block;
       * `wander`: how crooked it is; `kids`: how many side limbs it has, themselves with `depth` - 1 further forks.
       * `side`: side limbs keep within this angle of `lee` (TURN / 2 for all round). Returns the end: x, y, z, az, el.
       */
      double[] limb(double x, double y, double z, double az, double el, double len, double r0, double r1, double lift, double wander, int kids, int depth, double lee, double side) {
         int n = Math.max(2, (int) Math.ceil(len * 2)), next = 0;
         int lx = (int) Math.round(x), ly = (int) Math.round(y), lz = (int) Math.round(z);
         double turn = this.r(-1, 1) * wander, from = this.r() * TURN;
         for (int i = 0; i <= n; i++) {
            double t = i / (double) n, r = r0 + (r1 - r0) * t;
            int axis = Math.abs(Math.sin(el)) > 0.7 ? Mat.AXIS_Y : Math.abs(Math.cos(az)) > 0.7 ? Mat.AXIS_X : Mat.AXIS_Z;
            int ix = (int) Math.round(x), iy = (int) Math.round(y), iz = (int) Math.round(z);
            if (r >= 0.8) {
               this.ball(x, y, z, r, axis);
            } else if (r >= (this.wood == BONE ? 0.21 : 0.27)) { // birch fence is yellow beside bone: only the very tips
               if (ix != lx && iy != ly && iz != lz) {
                  this.b.soft(lx, iy, lz, Mat.of(this.wood.bark, Mat.AXIS_Y));
               }
               this.b.hard(ix, iy, iz, Mat.of(this.wood.bark, axis));
            } else {
               // a fence only holds together side by side: step one way at a time
               if (iy != ly) {
                  this.b.soft(lx, iy, lz, this.wood.twig);
               }
               if (ix != lx) {
                  this.b.soft(ix, iy, lz, this.wood.twig);
               }
               this.b.soft(ix, iy, iz, this.wood.twig);
            }
            lx = ix;
            ly = iy;
            lz = iz;
            if (next < kids && t >= 0.3 + 0.6 * (next + 0.5) / kids && depth > 0) {
               double a = side >= Math.PI ? from + next * 2.4 + this.r(-0.3, 0.3) : lee + this.r(-side, side);
               if (depth < 9 && Math.abs(el) < 1.1 && side >= Math.PI) {
                  a = az + (next % 2 == 0 ? 1 : -1) * this.r(0.5, 1.1); // off a lying limb: to left and right
               }
               double kid = len * (1 - 0.55 * t) * (side < 1 && depth > 1 ? this.r(0.6, 0.95) : this.r(0.38, 0.62));
               this.limb(x, y, z, a, side < Math.PI && el > 0 ? this.r(0.05, 0.8) : Math.min(1.2, Math.max(-0.2, el * 0.4 + this.r(0.05, 0.45))), kid, Math.min(r * 0.72, 1.1), 0.16, lift > 0 ? lift : 0.02, 0.12, kid > 3.4 ? 2 : kid > 2 ? 1 : 0, depth - 1, lee, side);
               next++;
            }
            if (i % 5 == 4) {
               turn = 0.6 * turn + this.r(-1, 1) * wander;
            }
            az += turn * 0.5;
            el += lift * 0.5 + this.r(-0.5, 0.5) * wander * 0.6;
            el = Math.max(-1.3, Math.min(1.55, el));
            x += Math.cos(az) * Math.cos(el) * 0.5;
            y += Math.sin(el) * 0.5;
            z += Math.sin(az) * Math.cos(el) * 0.5;
         }
         return new double[] {x, y, z, az, el};
      }

      /** A plain tapering stretch between two points. */
      void bar(double x0, double y0, double z0, double x1, double y1, double z1, double r0, double r1) {
         double dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, len = Math.sqrt(dx * dx + dy * dy + dz * dz);
         int n = Math.max(1, (int) Math.ceil(len * 2)), axis = Math.abs(dy) > 0.7 * len ? Mat.AXIS_Y : Math.abs(dx) > Math.abs(dz) ? Mat.AXIS_X : Mat.AXIS_Z;
         for (int i = 0; i <= n; i++) {
            double t = i / (double) n;
            this.ball(x0 + dx * t, y0 + dy * t, z0 + dz * t, Math.max(0.5, r0 + (r1 - r0) * t), axis);
         }
      }

      /** The foot: the trunk carried down into the ground, and roots that run out over it and follow its lie. */
      void roots(Lie lie, double r0, int count, double len) {
         for (int y = 0; y >= -4; y--) {
            this.b.disc(0, y, 0, Math.max(0.5, r0), this.wood.bark);
         }
         double a0 = this.r() * TURN;
         for (int k = 0; k < count; k++) {
            double a = a0 + k * TURN / count + this.r(-0.35, 0.35), l = r0 + len * this.r(0.6, 1.2), bend = this.r(-0.5, 0.5);
            for (double d = r0 * 0.6; d <= l; d += 0.5) {
               double t = (d - r0 * 0.6) / (l - r0 * 0.6), aa = a + bend * t;
               int x = (int) Math.round(Math.cos(aa) * d), z = (int) Math.round(Math.sin(aa) * d);
               int y = lie.at(x, z) + (int) Math.floor((1 - t) * (1 - t) * (r0 + 0.9) + 0.1) - (t > 0.8 ? 1 : 0);
               int axis = Math.abs(Math.cos(aa)) > 0.7 ? Mat.AXIS_X : Mat.AXIS_Z;
               for (int q = y; q >= y - 2; q--) {
                  this.b.soft(x, q, z, Mat.of(this.wood.bark, q == y && t > 0.35 ? axis : Mat.AXIS_Y));
               }
            }
         }
      }

      /** Splinters where a trunk has snapped: high on one side, down to nothing on the other. */
      void splinters(double x, double y, double z, double r, double high) {
         double a = this.r() * TURN;
         int n = (int) Math.ceil(r);
         for (int dx = -n; dx <= n; dx++) {
            for (int dz = -n; dz <= n; dz++) {
               if (dx * dx + dz * dz <= r * r + 0.3) {
                  double side = r < 0.8 ? 1 : (dx * Math.cos(a) + dz * Math.sin(a)) / r;
                  int h = (int) Math.round(high * (0.35 + 0.65 * side) + this.r(-0.6, 0.6));
                  int ix = (int) Math.round(x) + dx, iy = (int) Math.round(y), iz = (int) Math.round(z) + dz;
                  for (int q = 0; q <= h; q++) {
                     this.b.hard(ix, iy + q, iz, q == h && h > 1 ? this.wood.twig : this.wood.bark);
                  }
               }
            }
         }
      }

      Trees.Shape done() {
         tidy(this.b);
         this.b.joinFences();
         return new Trees.Shape(this.b, false);
      }
   }

   /** Takes away single blocks that touch nothing: they would hang in the air. */
   private static void tidy(Trees.B b) {
      for (Integer key : new java.util.ArrayList<>(b.vox.keySet())) {
         int k = key, x = (k & 1023) - 512, z = (k >> 10 & 1023) - 512, y = (k >> 20 & 1023) - 512, near = 0;
         for (int i = 0; i < 27; i++) {
            near += b.empty(x + i % 3 - 1, y + i / 3 % 3 - 1, z + i / 9 - 1) ? 0 : 1;
         }
         if (near < 2) {
            b.vox.remove(key);
         }
      }
   }

   /** 1. The lone tree: a thick short trunk that parts into four great limbs, wide and open. */
   static Trees.Shape spread(Random rnd, Lie lie, Wood wood, double h) {
      Pen p = new Pen(rnd, wood);
      p.roots(lie, 1.5, 6, 4);
      double[] top = p.limb(0, 0, 0, p.r() * TURN, 1.42, h * 0.34, 1.65, 1.25, 0, 0.05, 0, 0, 0, Math.PI);
      double a = p.r() * TURN;
      int limbs = 4;
      for (int i = 0; i < limbs; i++) {
         double el = i == 0 ? 1.25 : p.r(0.55, 0.95);
         p.limb(top[0], top[1] - (i % 2) * 1.5, top[2], a + i * TURN / limbs + p.r(-0.3, 0.3), el, h * p.r(0.58, 0.72), 1.0, 0.18, 0.025, 0.13, 3, 2, 0, Math.PI);
      }
      return p.done();
   }

   /** 2. A tall snag: one straight stem, its side limbs broken to stubs that shorten upwards. */
   static Trees.Shape snag(Random rnd, Lie lie, Wood wood, double h) {
      Pen p = new Pen(rnd, wood);
      double r0 = h > 12 ? 1.35 : 1.0, lean = p.r() * TURN, slant = p.r(0, 0.09), a = p.r() * TURN;
      p.roots(lie, r0, 4, 2.4);
      for (double y = 0; y <= h; y += 0.5) {
         double t = y / h, r = r0 + (0.2 - r0) * Math.pow(t, 0.9), x = Math.cos(lean) * slant * y, z = Math.sin(lean) * slant * y;
         if (r >= 0.8) {
            p.b.disc(x, (int) Math.round(y), z, r, wood.bark);
         } else {
            p.b.hard((int) Math.round(x), (int) Math.round(y), (int) Math.round(z), r > 0.36 ? wood.bark : wood.twig);
         }
      }
      for (double y = h * 0.28; y < h * 0.94; y += p.r(0.9, 1.7)) {
         double t = y / h, len = (0.8 + h * 0.24 * (1 - t)) * (p.r() < 0.35 ? 0.45 : p.r(0.7, 1.1));
         a += 2.4 + p.r(-0.4, 0.4);
         p.limb(Math.cos(lean) * slant * y, y, Math.sin(lean) * slant * y, a, p.r(-0.25, 0.2), len + 0.7, 0.55, 0.2, 0.05, 0.05, len > 3 ? 1 : 0, 1, 0, Math.PI);
      }
      return p.done();
   }

   /** 3. Bent by the wind: the trunk leans over to the east and every limb streams that way. */
   static Trees.Shape bent(Random rnd, Lie lie, Wood wood, double h) {
      Pen p = new Pen(rnd, wood);
      p.roots(lie, h > 8 ? 1.1 : 0.8, 4, 3);
      double lee = WIND + p.r(-0.22, 0.22);
      // upright while the ground sheltered it, then laid over
      double thick = h > 8 ? 1.3 : 0.95, up = h * p.r(0.55, 0.68), rest = h * 1.05;
      double[] e = p.limb(0, 0, 0, lee + p.r(-0.6, 0.6), 1.5, up, thick, thick * 0.78, -0.035, 0.05, 1, 1, lee, 0.4);
      p.limb(e[0], e[1], e[2], lee, 1.1, rest, thick * 0.78, 0.18, -0.85 / rest, 0.08, 6, 2, lee, 0.75);
      return p.done();
   }

   /** 4. Crooked: the trunk turns twice on its way up. */
   static Trees.Shape crook(Random rnd, Lie lie, Wood wood, double h) {
      Pen p = new Pen(rnd, wood);
      p.roots(lie, 1.1, 5, 3);
      double a = p.r() * TURN;
      double[] e = p.limb(0, 0, 0, a, 1.35, h * 0.3, 1.25, 1.1, -0.06, 0.05, 0, 0, 0, Math.PI);
      e = p.limb(e[0], e[1], e[2], a + 0.4, 0.55, h * 0.32, 1.1, 0.95, 0.02, 0.1, 1, 2, a, Math.PI);
      double[] f = p.limb(e[0], e[1], e[2], a + p.r(2.2, 3.4), 0.95, h * 0.62, 0.95, 0.2, 0.04, 0.12, 3, 2, 0, Math.PI);
      p.limb(e[0], e[1], e[2], a + p.r(-0.5, 0.5), 0.5, h * 0.42, 0.7, 0.18, 0.05, 0.12, 2, 1, 0, Math.PI);
      return p.done();
   }

   /** 5. Two stems from one foot, leaning apart. */
   static Trees.Shape twin(Random rnd, Lie lie, Wood wood, double h) {
      Pen p = new Pen(rnd, wood);
      p.roots(lie, 1.4, 5, 3);
      double a = p.r() * TURN;
      double[] e = p.limb(0, 0, 0, a, 1.5, h * 0.16, 1.55, 1.35, 0, 0, 0, 0, 0, Math.PI);
      p.limb(e[0], e[1], e[2], a, 1.22, h * 0.86, 1.1, 0.18, 0.01, 0.07, 4, 2, 0, Math.PI);
      p.limb(e[0], e[1], e[2], a + Math.PI + p.r(-0.5, 0.5), 1.1, h * p.r(0.5, 0.72), 0.95, 0.18, 0.02, 0.08, 3, 2, 0, Math.PI);
      return p.done();
   }

   /** 6. Snapped half way up; the head hangs from the break with its tips on the ground, to the east or where a blast went. */
   static Trees.Shape snapped(Random rnd, Lie lie, Wood wood, double h, double az) {
      Pen p = new Pen(rnd, wood);
      p.roots(lie, 1.2, 5, 3);
      double[] e = p.limb(0, 0, 0, az, 1.45, h, 1.4, 1.05, -0.01, 0.03, 1, 1, az + Math.PI, 0.8);
      double out = h * p.r(1.0, 1.3) + 2;
      int fx = (int) Math.round(e[0] + Math.cos(az) * out), fz = (int) Math.round(e[2] + Math.sin(az) * out);
      double fall = lie.at(fx, fz) + 0.4 - e[1], el = Math.atan2(fall, out), len = Math.hypot(fall, out);
      p.limb(e[0], e[1], e[2], az, el, len, 0.95, 0.4, 0, 0, 4, 2, az, 1.0);
      p.splinters(e[0] - Math.cos(az) * 0.4, e[1], e[2] - Math.sin(az) * 0.4, 1.05, 2.6);
      return p.done();
   }

   /** 7. Half fallen and half buried: a long trunk lying up out of the ground, its live side once turned to the sky. */
   static Trees.Shape leaner(Random rnd, Lie lie, Wood wood, double h, double az) {
      Pen p = new Pen(rnd, wood);
      double el = p.r(0.55, 0.85), len = (h + 2.4) / Math.sin(el);
      p.limb(-Math.cos(az) * 3, -2.4, -Math.sin(az) * 3, az, el, len, 1.5, 0.2, 0.012, 0.04, 6, 2, 0, Math.PI);
      // two dead roots still showing behind
      for (int i = -1; i <= 1; i += 2) {
         p.limb(-Math.cos(az) * 2, -1, -Math.sin(az) * 2, az + Math.PI + i * p.r(0.5, 0.9), 0.9, p.r(3, 5), 0.75, 0.3, -0.25, 0.1, 0, 0, 0, Math.PI);
      }
      return p.done();
   }

   /** 8. Drowned in ash: only the crown stands out, limbs springing from the drift. */
   static Trees.Shape drowned(Random rnd, Lie lie, Wood wood, double h) {
      Pen p = new Pen(rnd, wood);
      double a = p.r() * TURN;
      int limbs = 4 + rnd.nextInt(2);
      for (int i = 0; i < limbs; i++) {
         double aa = a + i * TURN / limbs + p.r(-0.3, 0.3), l = i == 0 ? h * 1.08 : h * p.r(0.6, 0.95);
         p.limb(Math.cos(aa) * 0.8, -2, Math.sin(aa) * 0.8, aa, i == 0 ? 1.35 : p.r(0.75, 1.1), l + 2.4, i == 0 ? 1.2 : 0.95, 0.18, 0.015, 0.11, 3, 2, 0, Math.PI);
      }
      return p.done();
   }

   /** 9. A candlestick: long arms that leave the stem flat and then turn up. */
   static Trees.Shape candle(Random rnd, Lie lie, Wood wood, double h) {
      Pen p = new Pen(rnd, wood);
      p.roots(lie, 1.3, 5, 3);
      double[] e = p.limb(0, 0, 0, p.r() * TURN, 1.5, h, 1.45, 0.2, 0, 0.03, 0, 0, 0, Math.PI);
      double a = p.r() * TURN;
      int arms = 5 + rnd.nextInt(2);
      for (int i = 0; i < arms; i++) {
         double t = 0.3 + 0.5 * i / (arms - 1), len = h * (0.86 - 0.62 * t) * p.r(0.85, 1.15);
         a += 2.4 + p.r(-0.25, 0.25);
         p.limb(e[0] * t, h * t, e[2] * t, a, 0.05, len, 0.7, 0.18, 1.45 / len, 0.05, i < 3 ? 2 : 1, 1, 0, Math.PI);
      }
      return p.done();
   }

   /** 10. An orchard tree: low, short in the stem, pruned long ago to an open cup. */
   static Trees.Shape orchard(Random rnd, Lie lie, Wood wood, double h) {
      Pen p = new Pen(rnd, wood);
      boolean old = p.r() < 0.35;
      p.roots(lie, old ? 0.8 : 0.5, 3, 1.6);
      double[] e = p.limb(0, 0, 0, p.r() * TURN, 1.35, 2.2, old ? 0.95 : 0.7, 0.7, 0, 0.05, 0, 0, 0, Math.PI);
      double a = p.r() * TURN;
      int arms = 3 + rnd.nextInt(2);
      for (int i = 0; i < arms; i++) {
         p.limb(e[0], e[1], e[2], a + i * TURN / arms + p.r(-0.25, 0.25), p.r(0.5, 0.85), (h - 2) * p.r(1.0, 1.3), 0.65, 0.2, 0.09, 0.14, 1 + i % 2, 1, 0, Math.PI);
      }
      return p.done();
   }

   /** 11. A salt-white bole: thick, bare, split open down one side, broken off at the top. */
   static Trees.Shape bole(Random rnd, Lie lie, Wood wood, double high) {
      Pen p = new Pen(rnd, wood);
      int h = (int) Math.round(high);
      double r0 = 1.9, open = p.r() * TURN, lean = p.r() * TURN, slant = p.r(0.02, 0.1);
      p.roots(lie, r0, 6, 3.4);
      for (int y = 0; y <= h; y++) {
         p.b.disc(Math.cos(lean) * slant * y, y, Math.sin(lean) * slant * y, r0 - 0.75 * y / h, wood.bark);
      }
      double tx = Math.cos(lean) * slant * h, tz = Math.sin(lean) * slant * h;
      p.splinters(tx, h + 1, tz, 1.15, 3);
      double y = h * p.r(0.55, 0.75), a = open + Math.PI + p.r(-0.7, 0.7);
      p.limb(tx * y / h, y, tz * y / h, a, 0.45, h * 0.55, 0.85, 0.2, 0.06, 0.12, 2, 1, 0, Math.PI);
      int sx = (int) Math.round(Math.cos(open) * 1.45), sz = (int) Math.round(Math.sin(open) * 1.45);
      for (int q = 1; q < h * 0.6; q++) {
         p.b.vox.remove(Trees.B.key(sx, q, sz));
         if (q < h * 0.45) {
            p.b.vox.remove(Trees.B.key(0, q, 0));
         }
      }
      return p.done();
   }

   /** 12. A burnt stump or spike: charcoal outside, hollow, jagged. */
   static Trees.Shape burnt(Random rnd, Lie lie, double high) {
      Pen p = new Pen(rnd, DARK);
      int h = (int) Math.round(high);
      double r0 = h < 4 ? 1.5 : 1.25;
      p.roots(lie, r0, 5, 2.6);
      for (int y = 0; y <= h; y++) {
         p.b.disc(0, y, 0, r0 - 0.4 * y / h, y > h * 0.4 && p.r() < 0.5 ? Mat.COAL : Mat.DARK_OAK_WOOD);
      }
      p.splinters(0, h + 1, 0, r0 - 0.4, Math.min(4, 1.5 + h * 0.4));
      if (r0 > 1.3) {
         for (int y = h; y <= h + 5; y++) {
            p.b.vox.remove(Trees.B.key(0, y, 0)); // hollow at the top
         }
      }
      return p.done();
   }

   /** 13. Thrown down whole, head towards `az`, its plate of roots standing up behind it. */
   static Trees.Shape thrown(Random rnd, Lie lie, Wood wood, double len, double az) {
      Pen p = new Pen(rnd, wood);
      double c = Math.cos(az), s = Math.sin(az), r0 = len > 13 ? 1.35 : 1.0;
      double y0 = r0 * 0.8, y1 = lie.at((int) Math.round(c * len), (int) Math.round(s * len)) + 1.2, el = Math.atan2(y1 - y0, len);
      p.limb(0, y0, 0, az, el, len, r0, 0.25, 0, 0.012, 6, 2, az, 1.05);
      // the roots: a ragged fan across the foot, with the earth still in its middle
      int spokes = 9;
      for (int i = 0; i < spokes; i++) {
         double a = i * TURN / spokes + p.r(-0.25, 0.25), l = (r0 + 1.4) * p.r(0.7, 1.35);
         double sx = -s * Math.cos(a), sz = c * Math.cos(a), up = Math.sin(a), back = p.r(0.3, 1.2);
         p.bar(0, y0 + 0.3, 0, sx * l - c * back, y0 + 0.3 + up * l, sz * l - s * back, 0.75, 0.5);
         p.b.soft((int) Math.round(sx * (l + 0.8) - c * back), (int) Math.round(y0 + 0.3 + up * (l + 0.8)), (int) Math.round(sz * (l + 0.8) - s * back), wood.twig);
      }
      for (int i = -2; i <= 2; i++) {
         for (int q = -2; q <= 2; q++) {
            if (i * i + q * q <= 5) {
               p.b.soft((int) Math.round(-s * i - c), (int) Math.round(y0 + 0.3) + q, (int) Math.round(c * i - s), p.r() < 0.6 ? Mat.ROOTED : Mat.COARSE);
            }
         }
      }
      return p.done();
   }

   /** 14. Driftwood: a bare trunk the water rolled, thick in the middle, stubs worn short, half sunk. */
   static Trees.Shape drift(Random rnd, Lie lie, Wood wood, double len, double az, double raised) {
      Pen p = new Pen(rnd, wood);
      double c = Math.cos(az), s = Math.sin(az), r = len > 11 ? 0.95 : 0.6;
      double ya = lie.at((int) Math.round(-c * len / 2), (int) Math.round(-s * len / 2)) + r * 0.6 - 0.9, yb = lie.at((int) Math.round(c * len / 2), (int) Math.round(s * len / 2)) + r * 0.6 + raised, gap = 9;
      for (int i = -4; i <= 4; i++) {
         double t = i / 8.0;
         gap = Math.min(gap, (ya + yb) / 2 + (yb - ya) * t - Math.min(lie.at((int) Math.floor(c * len * t), (int) Math.floor(s * len * t)), lie.at((int) Math.ceil(c * len * t), (int) Math.ceil(s * len * t))));
      }
      if (gap > -0.4) { // it rests on something, whatever the ground does between its ends
         ya -= gap + 0.4;
         yb -= gap + 0.4;
      }
      p.bar(-c * len / 2, ya, -s * len / 2, 0, (ya + yb) / 2, 0, r * 0.75, r);
      p.bar(0, (ya + yb) / 2, 0, c * len / 2, yb, s * len / 2, r, r * 0.6);
      for (int i = 0; i < 3; i++) {
         double t = p.r(-0.35, 0.42), side = i % 2 == 0 ? 1 : -1;
         p.limb(c * len * t, (ya + yb) / 2 + (yb - ya) * t, s * len * t, az + side * p.r(0.6, 1.2), p.r(0.3, 0.9), p.r(1.5, 3.2), 0.55, 0.3, 0.05, 0.1, 0, 0, 0, Math.PI);
      }
      return p.done();
   }

   /** 15. Roots hanging out of a cut bank towards `az`, under the last of a stump. */
   static Trees.Shape bankRoots(Random rnd, Lie lie, Wood wood, double az) {
      Pen p = new Pen(rnd, wood);
      p.splinters(0, 0, 0, 0.9, 1.8);
      for (int y = -1; y >= -4; y--) {
         p.b.disc(0, y, 0, 1.0, wood.bark);
      }
      for (int i = 0; i < 7; i++) {
         double a = az + (i - 3) * 0.34 + p.r(-0.15, 0.15), l = p.r(4.5, 9), y = 0.2;
         double bend = p.r(-0.12, 0.12);
         for (double d = 0.8; d < l; d += 0.5) {
            a += bend * 0.5;
            int x = (int) Math.round(Math.cos(a) * d), z = (int) Math.round(Math.sin(a) * d), g = lie.at(x, z);
            y = Math.max(g - (d > l - 1 ? 1 : 0), Math.min(g + 1, y - (d < 1.5 ? 0.1 : 0.8))); // out over the edge first, then down it
            boolean thin = d > l * 0.78;
            p.b.soft(x, (int) Math.round(y), z, thin ? wood.twig : wood.bark);
            p.b.soft(x, (int) Math.round(y) - 1, z, thin ? wood.twig : wood.bark);
         }
      }
      return p.done();
   }

   // ---- rock ----

   private static double lump(double x, double y, double z, int salt) {
      int x0 = (int) Math.floor(x), y0 = (int) Math.floor(y), z0 = (int) Math.floor(z);
      double u = x - x0, v = y - y0, w = z - z0, sum = 0;
      u = u * u * (3 - 2 * u);
      v = v * v * (3 - 2 * v);
      w = w * w * (3 - 2 * w);
      for (int i = 0; i < 8; i++) {
         double h = (Terrain.hash(x0 + (i & 1) + 977 * (y0 + (i >> 1 & 1)), z0 + (i >> 2), salt) & 0xFFFF) / 32768.0 - 1;
         sum += h * ((i & 1) == 1 ? u : 1 - u) * ((i >> 1 & 1) == 1 ? v : 1 - v) * (i >> 2 == 1 ? w : 1 - w);
      }
      return sum;
   }

   /** Rock in beds: `s` runs across the beds, so the bands lie at the stone's own tilt. */
   private static int bed(Rock rock, double s, int x, int y, int z, int salt) {
      double n = lump(s / 1.7, x / 13.0, z / 13.0, salt), patch = lump(x / 4.0, y / 4.0, z / 4.0, salt + 9);
      return n > 0.3 ? rock.band : patch > 0.42 ? rock.face : rock.main;
   }

   /**
    * A fin: a thin blade of bedded rock the wind has cut, `half` long to each side along `az`, up to `h` high, leaning
    * a little east. Its crest is broken into two or three teeth, and wind has eaten its foot on the west.
    */
   static Trees.Shape fin(Random rnd, Lie lie, Rock rock, double half, double h, double az) {
      Trees.B b = new Trees.B(rnd);
      int salt = 3000 + rnd.nextInt(5000), n = (int) Math.ceil(half + h * 0.5) + 2;
      double c = Math.cos(az), s = Math.sin(az), peak = (b.r() - 0.5) * 0.7, lean = 0.16 + 0.16 * b.r(), east = -s >= 0 ? 1 : -1, thick = 1.0 + h * 0.07;
      for (int x = -n; x <= n; x++) {
         for (int z = -n; z <= n; z++) {
            double u = (x * c + z * s) / half, v = (-x * s + z * c) * east; // v grows to the east
            if (Math.abs(u) > 1.05) {
               continue;
            }
            double run = Math.abs(u - peak) / (1 + Math.abs(peak) * Math.signum(peak - u) * -1 + 1e-6);
            double crest = h * (1 - Math.pow(Math.min(1, run), 1.5)) * (0.86 + 0.42 * lump(u * half / 2.3, 0, 0, salt + 1)) + 0.6;
            for (int y = -7; y <= crest; y++) {
               double mid = lean * y, w = thick * (1 - 0.62 * Math.max(0, y) / (crest + 1.5)) * (1 - 0.35 * u * u) + 0.4 * lump(x / 3.0, y / 2.0, z / 3.0, salt + 2);
               double notch = y >= 1 && y <= 2 && v < mid ? 0.55 : 0;
               if (Math.abs(v - mid) <= w - notch) {
                  b.hard(x, y, z, bed(rock, y * 0.9 + v * 0.35 + u * half * 0.16, x, y, z, salt));
               }
            }
         }
      }
      return new Trees.Shape(b, false);
   }

   /** A solid with flat faces: the planes that bound it, as nx, ny, nz, distance. */
   private static double[][] facets(Trees.B b, int sides, double wide, double narrow, double az) {
      double[][] out = new double[sides][];
      for (int i = 0; i < sides; i++) {
         double a = i * TURN / sides + (b.r() - 0.5) * 0.7, d = Math.abs(Math.cos(a - az)) * wide + Math.abs(Math.sin(a - az)) * narrow;
         out[i] = new double[] {Math.cos(a), 0, Math.sin(a), Math.max(narrow * 0.8, d) * (0.8 + 0.4 * b.r())};
      }
      return out;
   }

   /** A shard: a sharp prism of dark rock thrust up and leaning to `az`, cut off by one slanting face. */
   static Trees.Shape shard(Random rnd, Lie lie, Rock rock, double h, double az) {
      Trees.B b = new Trees.B(rnd);
      int salt = 3000 + rnd.nextInt(5000);
      double lean = 0.14 + 0.34 * b.r(), wide = 1.1 + h * 0.13, c = Math.cos(az), s = Math.sin(az), cut = 0.9 + 0.9 * b.r(), ca = az + (b.r() - 0.5) * 2;
      double[][] f = facets(b, 5, wide * 1.25, wide * 0.8, az + UP);
      int n = (int) Math.ceil(wide * 1.7 + h * lean) + 2;
      for (int y = -7; y <= h + 1; y++) {
         double t = Math.max(0, y) / h, size = 1 - 0.58 * t;
         for (int x = -n; x <= n; x++) {
            for (int z = -n; z <= n; z++) {
               double px = x - c * lean * y, pz = z - s * lean * y;
               boolean in = y + (px * Math.cos(ca) + pz * Math.sin(ca)) * cut <= h;
               for (int i = 0; in && i < f.length; i++) {
                  in = px * f[i][0] + pz * f[i][2] <= f[i][3] * size + 0.2 * lump(x / 2.0, y / 3.0, z / 2.0, salt);
               }
               if (in) {
                  b.hard(x, y, z, bed(rock, px * 0.8 + pz * 0.5 + y * 0.12, x, y, z, salt));
               }
            }
         }
      }
      return new Trees.Shape(b, false);
   }

   /** Columns of cooled basalt: packed pillars two blocks across, each broken off at its own height, highest on one side. */
   static Trees.Shape columns(Random rnd, Lie lie, double radius, double h, double az) {
      Trees.B b = new Trees.B(rnd);
      int n = (int) Math.ceil(radius) + 1, salt = 3000 + rnd.nextInt(5000);
      double c = Math.cos(az), s = Math.sin(az);
      for (int x = -n; x <= n; x++) {
         for (int z = -n; z <= n; z++) {
            // which pillar this column belongs to: the nearest of the jittered middles
            int gx = Math.floorDiv(x, 2), gz = Math.floorDiv(z + (gx & 1), 2);
            double mx = gx * 2 + 0.5, mz = gz * 2 - (gx & 1) + 0.5, d = Math.hypot(mx, mz) / radius;
            double u = (Terrain.hash(gx, gz, salt) & 0xFFFF) / 65536.0;
            if (d > 1.05 - 0.25 * u) {
               continue;
            }
            double high = h * (1 - 0.62 * d * d * d) * (0.8 + 0.34 * (mx * c + mz * s) / radius) * (0.74 + 0.4 * u);
            if (u < 0.12) {
               high *= 0.3;
            }
            int top = (int) Math.round(high);
            for (int y = -7; y <= top; y++) {
               b.hard(x, y, z, y == top ? Mat.SMOOTH_BASALT : u > 0.8 ? Mat.DEEPSLATE : Mat.BASALT);
            }
         }
      }
      // one pillar has come down
      double a = az + Math.PI + (b.r() - 0.5);
      for (int i = 0; i < 5; i++) {
         double d = radius + 1.2 + i;
         int x = (int) Math.round(Math.cos(a) * d), z = (int) Math.round(Math.sin(a) * d), g = lie.at(x, z);
         int axis = Math.abs(Math.cos(a)) > 0.7 ? Mat.AXIS_X : Mat.AXIS_Z;
         if (i != 3) {
            b.soft(x, g, z, Mat.of(Mat.BASALT, axis));
            b.soft(x, g - 1, z, Mat.of(Mat.BASALT, axis));
         }
      }
      return new Trees.Shape(b, false);
   }

   /** A boulder the water has rounded: smooth, longer than wide, sunk by a third, a pale band round it. */
   static Trees.Shape washed(Random rnd, Lie lie, Rock rock, double r, double az) {
      Trees.B b = new Trees.B(rnd);
      int n = (int) Math.ceil(r * 1.5) + 1, salt = 3000 + rnd.nextInt(5000);
      double c = Math.cos(az), s = Math.sin(az), tall = r * (0.72 + 0.2 * b.r()), wide = r * (0.75 + 0.15 * b.r()), dip = (b.r() - 0.5) * 0.5, seam = b.r() * tall * 0.7;
      for (int x = -n; x <= n; x++) {
         for (int z = -n; z <= n; z++) {
            for (int y = -n; y <= n; y++) {
               double u = x * c + z * s, v = -x * s + z * c, w = y - tall * 0.28;
               double d = Math.pow(Math.abs(u) / (r * 1.25), 2.3) + Math.pow(Math.abs(v) / wide, 2.3) + Math.pow(Math.abs(w) / tall, 2.3);
               if (d <= 1 + 0.07 * lump(x / 3.5, y / 3.5, z / 3.5, salt)) {
                  double e = w + dip * u;
                  b.hard(x, y, z, r > 1.6 && Math.abs(e - seam) < 0.55 ? rock.band : lump(x / 3.0, y / 2.0, z / 3.0, salt + 5) > 0.45 ? rock.face : rock.main);
               }
            }
         }
      }
      return new Trees.Shape(b, false);
   }

   /** A block thrown out of a crater: square-edged, landed on a corner, split in two or three with daylight in the cracks. */
   static Trees.Shape shattered(Random rnd, Lie lie, Rock rock, double r) {
      Trees.B b = new Trees.B(rnd);
      int salt = 3000 + rnd.nextInt(5000), n = (int) Math.ceil(r * 1.9) + 1;
      double a = b.r() * TURN, tilt = 0.25 + 0.4 * b.r(), ca = Math.cos(a), sa = Math.sin(a), ct = Math.cos(tilt), st = Math.sin(tilt);
      double kx = 0.9 + 0.35 * b.r(), ky = 0.7 + 0.3 * b.r(), kz = 0.8 + 0.3 * b.r(), split = (b.r() - 0.5) * 0.6 * r, split2 = (b.r() - 0.5) * 0.8 * r;
      for (int x = -n; x <= n; x++) {
         for (int z = -n; z <= n; z++) {
            for (int y = -n; y <= n; y++) {
               double u = x * ca + z * sa, v = -x * sa + z * ca, w = y - r * 0.22, q = u * ct + w * st, t = -u * st + w * ct;
               double rough = 0.16 * lump(x / 2.0, y / 2.0, z / 2.0, salt);
               double crack = q - split - 0.35 * v;
               if (r > 1.8 && crack > 0) {
                  t += 0.8; // the far half has slipped down
                  v += 0.5;
               }
               boolean gap = r > 1.8 && Math.abs(crack) < 0.5 + 0.1 * (w + r) || r > 2.6 && q > split && Math.abs(v - split2 + 0.4 * t) < 0.5;
               if (!gap && Math.abs(q) <= r * kx + rough && Math.abs(t) <= r * ky + rough && Math.abs(v) <= r * kz + rough) {
                  b.hard(x, y, z, bed(rock, t * 1.1, x, y, z, salt));
               }
            }
         }
      }
      tidy(b);
      return new Trees.Shape(b, false);
   }

   /** A plate: a sheet of the crust pushed up at one edge, lying at a slant towards `az`, its rim broken in angles. */
   static Trees.Shape plate(Random rnd, Lie lie, Rock rock, double r, double rise, double az) {
      Trees.B b = new Trees.B(rnd);
      int n = (int) Math.ceil(r * 1.4) + 1, salt = 3000 + rnd.nextInt(5000);
      double c = Math.cos(az), s = Math.sin(az);
      double[][] f = facets(b, 6, r * 1.2, r * 0.8, az + UP);
      for (int x = -n; x <= n; x++) {
         for (int z = -n; z <= n; z++) {
            boolean in = true;
            for (int i = 0; in && i < f.length; i++) {
               in = x * f[i][0] + z * f[i][2] <= f[i][3];
            }
            if (!in) {
               continue;
            }
            double u = x * c + z * s; // rises towards az
            double y = (u + r * 0.5) / (1.5 * r) * rise - 0.5;
            int top = (int) Math.round(y + 0.6 * lump(x / 2.5, 0, z / 2.5, salt + 7));
            // broken rock holds it up; only the lip stands free
            for (int q = top; q > (u < r * 0.45 ? -3 : top - 2); q--) {
               b.hard(x, q, z, lump(x / 3.0, 0, z / 3.0, salt) > 0.25 ? rock.band : lump(x / 4.0, 0, z / 4.0, salt + 3) > 0.35 ? rock.face : rock.main);
            }
         }
      }
      return new Trees.Shape(b, false);
   }

   /** Broken stone lying round something: a few single and double blocks that sit on the ground. */
   static Trees.Shape rubble(Random rnd, Lie lie, int[] of, double radius, int count) {
      Trees.B b = new Trees.B(rnd);
      for (int i = 0; i < count; i++) {
         double a = b.r() * TURN, d = radius * Math.sqrt(b.r());
         int x = (int) Math.round(Math.cos(a) * d), z = (int) Math.round(Math.sin(a) * d), g = lie.at(x, z), mat = of[rnd.nextInt(of.length)];
         b.soft(x, g, z, mat);
         b.soft(x, g - 1, z, mat);
         if (b.r() < 0.4) {
            int x2 = x + (rnd.nextBoolean() ? 1 : -1);
            b.soft(x2, lie.at(x2, z), z, mat);
         }
      }
      return new Trees.Shape(b, false);
   }

   // ---- the buried land ----

   private static int masonry(Trees.B b, int x, int y, int z, int salt) {
      double n = lump(x / 3.5, y / 2.5, z / 3.5, salt);
      return y <= 0 ? Mat.COBBLE : n > 0.34 ? Mat.CRACKED_BRICKS : n < -0.42 ? Mat.ANDESITE : b.r() < 0.07 ? Mat.CRACKED_BRICKS : Mat.STONE_BRICKS;
   }

   /**
    * What is left of a house: walls along the edges of a `w` by `d` room turned by `az` (quarters only, so the courses
    * lie true). `keep` says how much of each side still stands, and `h` how high the best corner is. The tops step
    * down from that corner in courses, never in single teeth. The west side stands lowest.
    */
   static Trees.Shape house(Random rnd, Lie lie, int w, int d, double h, boolean whole) {
      Trees.B b = new Trees.B(rnd);
      int salt = 3000 + rnd.nextInt(5000), cx = rnd.nextInt(2) == 0 ? 0 : w, cz = rnd.nextInt(2) == 0 ? 0 : d;
      int door = 2 + rnd.nextInt(Math.max(1, w - 4));
      double fall = whole ? 0.32 + 0.12 * b.r() : 0.5 + 0.25 * b.r();
      for (int x = 0; x <= w; x++) {
         for (int z = 0; z <= d; z++) {
            if (x > 0 && x < w && z > 0 && z < d) {
               continue;
            }
            int away = Math.abs(x - cx) + Math.abs(z - cz), px = x - w / 2, pz = z - d / 2, g = lie.at(px, pz);
            if (!whole && x != cx && z != cz) {
               continue; // only the two sides that meet in the best corner
            }
            // courses come away in runs of two or three blocks
            int top = (int) Math.floor(h - fall * (away / 2 * 2) + 1.3 * lump(away / 2.6, 0, 0, salt + (x == cx ? 1 : 2)));
            if (z == (cz == 0 ? d : 0) && x >= door && x <= door + 1 || z == cz && x == door + 1 && cx == 0 && away > 3) {
               top = Math.min(top, 0);
            }
            if (top < 0 && b.r() < 0.35) {
               continue;
            }
            top = Math.max(0, top);
            for (int y = Math.min(g, 0) - 3; y <= Math.max(top, g); y++) {
               b.hard(px, y, pz, masonry(b, px, y, pz, salt));
            }
         }
      }
      return new Trees.Shape(b, false);
   }

   /** A straight run of thick wall along x or z, broken down to both ends, one arrow slit or window still in it. */
   static Trees.Shape wall(Random rnd, Lie lie, int len, double h, boolean alongX) {
      Trees.B b = new Trees.B(rnd);
      int salt = 3000 + rnd.nextInt(5000);
      double peak = len * (0.3 + 0.4 * b.r());
      int slit = (int) Math.round(peak) + 1;
      for (int i = 0; i <= len; i++) {
         double t = i < peak ? i / peak : (len - i) / (len - peak);
         int top = (int) Math.round(h * Math.min(1, 0.12 + 1.25 * t) + 0.9 * lump(i / 2.4, 0, 0, salt));
         for (int j = 0; j < 2; j++) {
            int x = alongX ? i - len / 2 : j, z = alongX ? j : i - len / 2, g = lie.at(x, z);
            int up = top - (j == 0 && top > 2 ? 1 : 0);
            for (int y = Math.min(0, g) - 3; y <= Math.max(up, g); y++) {
               if (i == slit && h > 4 && (y == 2 || y == 3) && y < up) {
                  continue;
               }
               b.hard(x, y, z, masonry(b, x, y, z, salt));
            }
         }
      }
      return new Trees.Shape(b, false);
   }

   /** The end of a column out of the ash: a drum on a square foot, broken at a slant; or one lying in its drums. */
   static Trees.Shape column(Random rnd, Lie lie, int h, boolean down) {
      Trees.B b = new Trees.B(rnd);
      int salt = 3000 + rnd.nextInt(5000), sx = rnd.nextBoolean() ? 1 : -1;
      if (down) {
         boolean alongX = rnd.nextBoolean();
         for (int i = 0; i < h; i++) {
            if (i % 4 == 3) {
               continue; // the joints have opened
            }
            int off = i / 4 % 2;
            for (int j = -1; j <= 1; j++) {
               for (int y = -1; y <= 1; y++) {
                  if (Math.abs(j) + Math.abs(y) < 2) {
                     int x = alongX ? i - h / 2 : j + off, z = alongX ? j + off : i - h / 2, g = lie.at(alongX ? i - h / 2 : off, alongX ? off : i - h / 2);
                     b.hard(x, g + y, z, i % 4 == 0 ? Mat.ANDESITE : Mat.STONE_BRICKS);
                  }
               }
            }
         }
         return new Trees.Shape(b, false);
      }
      for (int x = -2; x <= 2; x++) {
         for (int z = -2; z <= 2; z++) {
            int out = Math.max(Math.abs(x), Math.abs(z));
            boolean drum = Math.abs(x) + Math.abs(z) < 2;
            int top = out == 2 ? -1 : drum ? h + (x * sx + z > 0 ? 1 : x * sx + z < 0 ? -1 : 0) : 0;
            for (int y = -4; y <= top; y++) {
               b.hard(x, y, z, drum && y > 0 ? y % 4 == 0 ? Mat.ANDESITE : lump(x / 2.0, y / 2.0, z / 2.0, salt) > 0.4 ? Mat.CRACKED_BRICKS : Mat.STONE_BRICKS : Mat.STONE_BRICKS);
            }
         }
      }
      return new Trees.Shape(b, false);
   }

   // ---- the design sheet ----

   /** A few of every kind on level ground, for the tools' design sheet. */
   static Map<String, Trees.Shape[]> samples() {
      Map<String, Trees.Shape[]> out = new java.util.LinkedHashMap<>();
      Lie flat = (x, z) -> 0;
      out.put("01 lone tree", row(k -> spread(k, flat, BONE, 14 + 2 * k.nextDouble())));
      out.put("02 snag", row(k -> snag(k, flat, GREY, 9 + 8 * k.nextDouble())));
      out.put("03 bent by the wind", row(k -> bent(k, flat, DARK, 6 + 6 * k.nextDouble())));
      out.put("04 crook", row(k -> crook(k, flat, GREY, 9 + 4 * k.nextDouble())));
      out.put("05 twin", row(k -> twin(k, flat, GREY, 11 + 5 * k.nextDouble())));
      out.put("06 snapped", row(k -> snapped(k, flat, DARK, 6 + 2 * k.nextDouble(), 0)));
      out.put("07 leaner", row(k -> leaner(k, flat, BONE, 7 + 3 * k.nextDouble(), 0)));
      out.put("08 drowned", row(k -> drowned(k, flat, GREY, 6 + 3 * k.nextDouble())));
      out.put("09 candle", row(k -> candle(k, flat, GREY, 11 + 5 * k.nextDouble())));
      out.put("10 orchard", row(k -> orchard(k, flat, GREY, 6 + k.nextDouble())));
      out.put("11 bole", row(k -> bole(k, flat, BONE, 7 + 3 * k.nextDouble())));
      out.put("12 burnt", row(k -> burnt(k, flat, 2 + 5 * k.nextDouble())));
      out.put("13 thrown", row(k -> thrown(k, flat, DARK, 12 + 5 * k.nextDouble(), 0)));
      out.put("14 driftwood", row(k -> drift(k, flat, BONE, 7 + 6 * k.nextDouble(), 0, 1)));
      out.put("20 fin", row(k -> fin(k, flat, PALE, 6 + 4 * k.nextDouble(), 6 + 5 * k.nextDouble(), 1.4)));
      out.put("21 shard", row(k -> shard(k, flat, CINDER, 6 + 7 * k.nextDouble(), 0.3)));
      out.put("22 columns", row(k -> columns(k, flat, 3.5 + 2 * k.nextDouble(), 7 + 4 * k.nextDouble(), 0)));
      out.put("23 washed", row(k -> washed(k, flat, PALE, 1.5 + 2 * k.nextDouble(), 0.4)));
      out.put("24 shattered", row(k -> shattered(k, flat, DEEP, 1.6 + 2 * k.nextDouble())));
      out.put("25 plate", row(k -> plate(k, flat, SALT, 3.5 + 2 * k.nextDouble(), 2.5, 0.3)));
      out.put("30 house", row(k -> house(k, flat, 8, 6, 5, k.nextBoolean())));
      out.put("31 wall", row(k -> wall(k, flat, 9, 5, true)));
      out.put("32 column", row(k -> column(k, flat, 5, k.nextBoolean())));
      return out;
   }

   private static Trees.Shape[] row(java.util.function.Function<Random, Trees.Shape> maker) {
      Trees.Shape[] out = new Trees.Shape[4];
      for (int i = 0; i < out.length; i++) {
         out[i] = maker.apply(new Random(91 + i * 7919L));
      }
      return out;
   }
}
