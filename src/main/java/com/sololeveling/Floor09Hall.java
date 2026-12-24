package com.sololeveling;

import static com.sololeveling.Floor09Shapes.*;
import static com.sololeveling.Sculpt.v;

import java.util.List;

/** The Root Chapel's fittings ({@link Floor09}), counted in blocks from the floor's middle: bark, twigs, leaves, coats, pews, candles and pipes; the altar; and what shows in the trunk when the tree drinks. */
final class Floor09Hall {
   static final double TZ = Floor09Tree.TZ;
   /** How many flames, leaves in the air, pews and slugs the art moves. */
   static final int FLAMES = 22, FALLING = 26, PEWS = 12, FIGURES = 41;
   private static final Sculpt.Mat EDGE = Sculpt.mat(Sculpt.CLOTH, .1, .5, 0x2a2040, 0x332850), FLUID = Sculpt.mat(Sculpt.GLOW, .6, 0, 0x8a48e0), LOWFLUID = Sculpt.mat(Sculpt.GLOW, .55, 0, 0x5f2fa8), SHEEN = Sculpt.mat(Sculpt.GLOW, .8, 0, 0xe6d6ff),
      SLUG = Sculpt.mat(Sculpt.GLOW, 3, 0, 0xc9a2ff), TILEW = Sculpt.mat(Sculpt.TILE, 0, .4, 0xc9c9c4, 0xbdbdb8, 0xd3d3ce), TILEB = Sculpt.mat(Sculpt.TILE, 0, .4, 0x2a2a30, 0x232328, 0x303037),
      CLOTHW = Sculpt.mat(Sculpt.CLOTH, 0, .03, 0x9b9682, 0x8d8875, 0xa8a390), COATA = Sculpt.mat(Sculpt.CLOTH, 0, .03, 0x4a4a4c, 0x424244, 0x535356), COATB = Sculpt.mat(Sculpt.CLOTH, 0, .03, 0x5b564e, 0x514d46, 0x656057),
      COATC = Sculpt.mat(Sculpt.CLOTH, 0, .03, 0x3a3d42, 0x33363b, 0x43464c), VIOLET = Sculpt.mat(Sculpt.GLOW, 2, 0, 0x9a58f0), EMBER = Sculpt.mat(Sculpt.GLOW, 2, 0, 0xd8503a), EMBERLOW = Sculpt.mat(Sculpt.GLOW, 1, 0, 0x8a2f2a), FIGURE = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x1a0a0c, 0x140809),
      INK = Sculpt.mat(Sculpt.CLOTH, 0, .4, 0x14120f, 0x1b1815);

   private Floor09Hall() {
   }

   static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      trunk(s);
      boughs(s);
      roots(s);
      pews(s);
      coats(s);
      lights(s);
      nave(s);
      pipes(s);
      sewn(s);
      falling(s);
      aim(s);
   }

   // ---------------------------------------------------------------- bark

   private static double[] plus(double[] a, double[] d, double k) {
      return v(a[0] + d[0] * k, a[1] + d[1] * k, a[2] + d[2] * k);
   }

   private static boolean hollow(double[] p) {
      return Math.abs(p[0]) < 6.2 && p[1] < 18.5 && p[2] > TZ + 3;
   }

   private static void trunk(SculptProps s) {
      for (int i = 0; i < Floor09Tree.TRUNKS; i++) {
         Floor09Tree.Strand strand = Floor09Tree.TRUNK.get(i);
         for (int k = 0; k < 8; k++) {
            double t0 = .06 + k * .115, t1 = t0 + .15;
            double[] a = strand.at(t0), b = strand.at(t1);
            double r = Math.hypot(a[0], a[2] - TZ);
            double[] out = v(a[0] / r, 0, (a[2] - TZ) / r), side = v(-out[2], 0, out[0]);
            if (hollow(a)) {
               continue;
            }
            s.bone("bark" + (int)Math.floorMod(Math.round(Math.atan2(out[2], out[0]) / (Math.PI / 3)), 6L) + (k < 4 ? "l" : "h"), "root", v(0, 0, TZ));
            for (int j = -1; j <= 1; j++) {
               double q = j * .78 + (h(i * 8 + k, j + 3) - .5) * .3;
               double[] n = v(out[0] * Math.cos(q) + side[0] * Math.sin(q), .06, out[2] * Math.cos(q) + side[2] * Math.sin(q)), w = v(-n[2], 0, n[0]);
               double f = .92 + .12 * h(i * 8 + k, j + 7);
               plate(s, plus(a, n, a[3] * f), plus(b, n, b[3] * (f - .05)), w, 1.15 + .5 * h(i + k * 11, j + 9), .55, h(i, k * 3 + j + 13) < .16 ? PEEL : h(i, k * 3 + j + 13) > .8 ? FOLD : BARK);
            }
            // the green it weeps, in the folds
            if (h(i, k + 77) < .55) {
               double q = 1.16;
               double[] n = v(out[0] * Math.cos(q) + side[0] * Math.sin(q), 0, out[2] * Math.cos(q) + side[2] * Math.sin(q));
               double[] c = Sculpt.mix(plus(a, n, a[3] * .86), plus(b, n, b[3] * .86), .3), e = Sculpt.mix(plus(a, n, a[3] * .86), plus(b, n, b[3] * .86), .3 + .55 * h(i, k + 5));
               s.limb(c, e, .3, SAP);
               s.disc(v(c[0], c[1] - .1, c[2]), v(0, 1, 0), .26, .4, 4, SAP);
            }
         }
      }
      // the lip of the hollow: two roots pressed together over it, and what was left there, half grown in
      s.bone("lip", "root", v(0, 4, -47));
      for (int q = -1; q <= 1; q += 2) {
         root(s, 1.7, .8, PEEL, v(q * 6.4, 3.6, -43.6), v(q * 6.2, 9, -44.6), v(q * 4.6, 14.4, -45.6), v(q * 1.2, 17.8, -46.4), v(q * -1.8, 18.8, -46.8));
         root(s, 1, .4, FOLD, v(q * 5.4, 3.8, -44), v(q * 5.3, 9, -45.2), v(q * 3.6, 14, -46.2), v(0, 16.8, -47));
         root(s, .8, .3, ROOT, v(q * 7.4, 3.8, -43), v(q * 7.2, 7.4, -43.8), v(q * 5.8, 10.6, -44.2), v(q * 6.8, 13.6, -45));
      }
      double[] at = v(6.6, 6.2, -43.3);
      s.ring(at, v(-.1, 0, 1), .2, .07, .08, 8, Sculpt.STEEL, 0);
      s.ring(v(at[0] + .5, at[1], at[2] - .1), v(-.1, 0, 1), .2, .07, .08, 8, Sculpt.STEEL, 0);
      s.limb(v(at[0] + .2, at[1] + .04, at[2]), v(at[0] + .3, at[1] + .04, at[2]), .06, Sculpt.STEEL);
      s.disc(v(-6.5, 7, -43.2), v(.1, 0, 1), .26, .12, 6, Sculpt.GOLD);
      s.disc(v(-6.5, 7, -43.14), v(.1, 0, 1), .19, .12, 6, WAX);
      s.limb(v(-6.5, 7.2, -43.2), v(-6.2, 8.4, -43.6), .05, Sculpt.GOLD);
      for (int i = 0; i < 3; i++) {
         s.limb(v(-6.9 + i * .09, 5.6, -42.9), v(-7 + i * .16, 5, -42.8), .09, i == 1 ? Sculpt.BRASS : Sculpt.IRON);
      }
      s.ring(v(-6.85, 5.7, -42.9), v(0, 0, 1), .13, .04, .05, 7, Sculpt.IRON, 0);
   }

   /** Plates along a round strand, at these angles from its top. */
   private static void sheath(SculptProps s, Floor09Tree.Strand strand, double from, double to, double step, double[] angles, double low) {
      int n = Math.max(1, (int)Math.round(strand.length() * (to - from) / step));
      for (int k = 0; k < n; k++) {
         double[] a = strand.at(from + (to - from) * k / n), b = strand.at(from + (to - from) * (k + 1.22) / n);
         double floor = a[2] <= -34 ? 4 : 0;
         if (low > -90 && (a[1] + a[3] < floor + .25 && b[1] + b[3] < floor + .25)) {
            continue;
         }
         double[] d = Sculpt.norm(Sculpt.sub(b, a)), side = Sculpt.norm(Sculpt.cross(d, Math.abs(d[1]) > .92 ? v(1, 0, 0) : v(0, 1, 0))), up = Sculpt.cross(side, d);
         for (int j = 0; j < angles.length; j++) {
            double q = angles[j] + (h(k * 7 + j, strand.name.length() + (int)a[0]) - .5) * .35, c = Math.cos(q), e = Math.sin(q);
            double[] o = v(up[0] * c + side[0] * e, up[1] * c + side[1] * e, up[2] * c + side[2] * e), w = Sculpt.norm(Sculpt.cross(o, d));
            double p = h(k * 5 + j, 17 + (int)a[2]);
            plate(s, plus(a, o, a[3] * .95), plus(b, o, b[3] * .92), w, Math.max(.35, a[3] * (.74 + .34 * p)), Math.max(.2, a[3] * .24), p < .14 ? PEEL : p > .8 ? FOLD : BARK);
         }
      }
   }

   private static final double[] ROUND = {.3, 1.87, 3.44, 5.01}, UP = {-1.05, 0, 1.05};

   private static void boughs(SculptProps s) {
      for (int i = 0; i < Floor09Tree.BOUGHS.size(); i++) {
         Floor09Tree.Strand bough = Floor09Tree.BOUGHS.get(i);
         double[] foot = bough.at(0);
         s.bone("bough" + i, "root", v(0, 0, 0));
         sheath(s, bough, .1, .97, 5.4, ROUND, -99);
         s.bone("twigs" + i, "root", foot);
         int n = 7;
         for (int k = 0; k <= n; k++) {
            double t = .42 + .58 * k / n;
            double[] a = bough.at(t), b = bough.at(Math.min(1, t + .03)), d = k == n ? Sculpt.norm(Sculpt.sub(bough.at(1), bough.at(.95))) : Sculpt.norm(Sculpt.sub(b, bough.at(t - .03)));
            double[] side = Sculpt.norm(Sculpt.cross(d, v(0, 1, 0)));
            double q = k == n ? 0 : (k % 2 == 0 ? 1 : -1) * (.7 + .5 * h(i, k)), lift = .25 + .7 * h(i, k + 9), far = 4.6 + 4.2 * h(i, k + 19);
            double[] go = Sculpt.norm(v(d[0] * Math.cos(q) + side[0] * Math.sin(q), d[1] * .4 + lift * .6, d[2] * Math.cos(q) + side[2] * Math.sin(q)));
            double[] p1 = plus(a, go, far * .4), p2 = plus(p1, Sculpt.norm(v(go[0] + side[0] * .3, go[1] + .35, go[2] + side[2] * .3)), far * .34), p3 = plus(p2, Sculpt.norm(v(go[0], go[1] - .5, go[2])), far * .36);
            // a twig may not leave the hollow in the rock
            if (Math.abs(p3[0]) > 41 || p3[1] > 53 || p3[2] < -72) {
               continue;
            }
            root(s, Math.max(.45, a[3] * .55), .14, k % 3 == 0 ? FOLD : BARK, a, p1, p2, p3);
            spray(s, i * 10 + k, p2, p3, 7);
            spray(s, i * 10 + k + 100, p3, plus(p3, Sculpt.norm(v(go[0], -.35, go[2])), 3.4), 8);
            if (h(i, k + 29) < .7) {
               s.disc(v(p2[0], p2[1] - .5, p2[2]), v(0, 1, 0), .17, .34, 4, SAP);
               s.limb(v(p2[0], p2[1] - .3, p2[2]), v(p2[0], p2[1] + .2, p2[2]), .08, SAP);
            }
         }
      }
   }

   /** Long copper leaves on both sides of a twig, hanging a little, with wood between them. */
   private static void spray(SculptProps s, int seed, double[] a, double[] b, int leaves) {
      double[] d = Sculpt.norm(Sculpt.sub(b, a)), side = Sculpt.norm(Sculpt.cross(d, v(0, 1, .01)));
      s.limb(a, b, .13, ROOT);
      for (int i = 0; i < leaves; i++) {
         double t = (i + .4) / leaves, q = i % 2 == 0 ? 1 : -1, l = 1.7 + 1.5 * h(seed, i), droop = -.15 - .75 * h(seed, i + 20);
         double[] p = Sculpt.mix(a, b, t), go = Sculpt.norm(v(d[0] * .55 + side[0] * q, droop, d[2] * .55 + side[2] * q)), w = Sculpt.norm(v(d[0], (h(seed, i + 40) - .5) * 1.4, d[2]));
         double[] m = plus(p, go, l * .55), e = plus(m, Sculpt.norm(v(go[0], go[1] - .5, go[2])), l * .5);
         s.bar(p, m, w, .6 + .24 * h(seed, i + 60), .06, LEAF);
         s.bar(plus(m, go, -.06), e, w, .4, .05, LEAF);
      }
   }

   private static void roots(SculptProps s) {
      for (int i = 0; i < Floor09Tree.ROOTS.size(); i++) {
         Floor09Tree.Strand r = Floor09Tree.ROOTS.get(i);
         int parts = Math.max(1, (int)Math.round(r.length() / 22));
         for (int k = 0; k < parts; k++) {
            s.bone("rt" + i + "_" + k, "root", v(0, 0, 0));
            sheath(s, r, k / (double)parts, (k + 1) / (double)parts, 4.2, UP, 0);
         }
         // fine ones creep away from it over the boards
         int n = (int)(r.length() / 7);
         for (int k = 1; k < n; k++) {
            double t = k / (double)n;
            double[] a = r.at(t), b = r.at(Math.min(1, t + .02)), d = Sculpt.norm(Sculpt.sub(b, a)), side = Sculpt.norm(Sculpt.cross(d, v(0, 1, 0)));
            double floor = a[2] <= -34 ? 4 : 0, q = k % 2 == 0 ? 1 : -1;
            if (a[1] < floor - .9 || a[1] > floor + 1.6 || a[2] < -26 && a[2] > -36) {
               continue;
            }
            s.bone("rt" + i + "_" + Math.min(parts - 1, (int)(t * parts)), "root", null);
            double g = floor + .06, l = 2.4 + 2.4 * h(i, k + 33);
            root(s, .55, .12, ROOT, plus(a, side, q * a[3] * .7), v(a[0] + side[0] * q * (a[3] + l * .3) + d[0], g + .2, a[2] + side[2] * q * (a[3] + l * .3) + d[2]), v(a[0] + side[0] * q * (a[3] + l * .75) + d[0] * 2.4, g + .06, a[2] + side[2] * q * (a[3] + l * .75) + d[2] * 2.4),
               v(a[0] + side[0] * q * (a[3] + l) + d[0] * 4.4, g, a[2] + side[2] * q * (a[3] + l) + d[2] * 4.4));
         }
      }
      for (int i = 0; i < 2; i++) {
         Floor09Tree.Strand r = Floor09Tree.ARCH.get(i);
         for (int k = 0; k < 3; k++) {
            s.bone("arch" + k, "root", v(0, 0, 0));
            sheath(s, r, k / 3.0, (k + 1) / 3.0, 3.6, ROUND, -99);
         }
      }
      s.bone("arch1", "root", null);
      for (int i = 0; i < 13; i++) {
         double x = -9 + i * 1.5, y = 9.4 - Math.abs(x) * .13, l = 1.2 + 2 * h(i, 3);
         root(s, .22, .06, ROOT, v(x, y - .6, 7.6 + h(i, 4)), v(x + .2, y - .6 - l * .5, 7.8 + h(i, 4)), v(x - .1, y - .8 - l, 7.7 + h(i, 5)));
      }
      for (int i = 0; i < Floor09Tree.BELOW.size(); i++) {
         s.bone("below" + (i == 0 ? 0 : 1 + i % 3), "root", v(0, 0, 0));
         sheath(s, Floor09Tree.BELOW.get(i), i == 0 ? .3 : .42, .96, 3, ROUND, -99);
      }
   }

   // ---------------------------------------------------------------- pews and coats

   private static void pews(SculptProps s) {
      int n = 0;
      for (int z : Floor09Tree.PEWS) {
         for (int q = -1; q <= 1; q += 2, n++) {
            s.bone("pew" + n, "root", v(q * 8, 0, z));
            int parts = 6;
            for (int i = 0; i < parts; i++) {
               double x0 = 3.7 + i * 1.4, x1 = x0 + 1.52, b0 = z - Math.pow(x0 / 12, 3) * 1.1, b1 = z - Math.pow(x1 / 12, 3) * 1.1, j = .04 * (h(n, i) - .5);
               // seat, its rolled front, two rails of the back and what holds them, all of one root
               s.bar(v(q * x0, .56 + j, b0 - .08), v(q * x1, .56, b1 - .08), v(0, 0, 1), .92, .15, i % 2 == 0 ? BARK : PEEL);
               s.limb(v(q * x0, .52, b0 - .52), v(q * x1, .52 + j, b1 - .52), .23, PEEL);
               s.limb(v(q * x0, 1.42 + j, b0 + .5), v(q * x1, 1.4, b1 + .5), .26, i % 2 == 0 ? PEEL : BARK);
               s.limb(v(q * x0, 1.02, b0 + .45), v(q * x1, 1.05 + j, b1 + .45), .17, BARK);
               root(s, .24, .13, ROOT, v(q * (x0 + .5), .1, b0 + .36), v(q * (x0 + .7), .7, b0 + .4), v(q * (x0 + 1.1), 1.4, b0 + .5));
               if (i % 2 == 0) {
                  root(s, .3, .16, FOLD, v(q * (x0 + .6), .54, b0 - .3), v(q * (x0 + .5), .25, b0 - .42), v(q * (x0 + .7), .02, b0 - .6));
               }
            }
            // the ends curl like a fern
            for (int end = 0; end < 2; end++) {
               double x = q * (end == 0 ? 3.6 : 12.1), zz = z - (end == 0 ? .03 : 1.1);
               double[][] c = new double[9][];
               for (int k = 0; k < 9; k++) {
                  double a = -1.9 + k * .74, r = .74 - k * .068;
                  c[k] = v(x + .02 * k, 1.06 - Math.cos(a) * r * 1.05 + .1, zz + Math.sin(a) * r);
               }
               root(s, .38, .16, PEEL, c);
               root(s, .4, .3, BARK, v(x, 0, zz + .5), v(x, .5, zz + .55), v(x, 1.1, zz + .5));
               root(s, .32, .26, BARK, v(x, 0, zz - .5), v(x, .4, zz - .52), v(x, .7, zz - .4));
            }
         }
      }
   }

   private static void coat(SculptProps s, int n, double x, double z, double turn) {
      s.at(x, 0, z, turn, 1);
      Sculpt.Mat m = new Sculpt.Mat[] {COATA, COATB, COATC}[n % 3];
      double l = 7 + 5 * h(n, 1), t = (h(n, 2) - .5) * 2.4, f = 4.6 + 1.2 * h(n, 3);
      s.limb(v(0, 31, -.8), v(0, 32.4, 3), 1, Sculpt.OLDBRASS);
      s.disc(v(0, 32.6, 3.3), v(0, .4, 1), 1, .8, 4, Sculpt.OLDBRASS);
      s.box(-1.7, 34, -.4, 1.7, 35.4, .2, Sculpt.BRASS);
      s.bar(v(0, 31.4, 2), v(t * .3, 20, 2.3), v(1, 0, 0), f * 1.8, 2.6, m);
      s.bar(v(t * .3, 21, 2.2), v(t, l, 2.8), v(1, 0, .1), f * 2.15, 3, m);
      s.bar(v(t * .3 - f * .7, 19, 2.6), v(t - f * .85, l - .8, 3.3), v(1, 0, .4), f * .9, 2.8, m);
      s.box(-2.4, 29.6, .8, 2.4, 32, 3.9, HOLLOW);
      s.bar(v(-2.6, 32, 2.2), v(-.6, 27.4, 4.1), v(1, 0, .3), 1.9, .7, m);
      s.bar(v(2.6, 32, 2.2), v(.6, 27.4, 4.1), v(1, 0, -.3), 1.9, .7, m);
      for (int q = -1; q <= 1; q += 2) {
         s.bar(v(q * f * .84, 30.4, 2), v(q * (f + .9), 21.4, 2.4), v(1, 0, 0), 2.7, 2.8, m);
         s.bar(v(q * (f + .9), 22, 2.4), v(q * (f + .5), 13.6 + 2 * h(n, q + 5), 3.6), v(1, 0, 0), 2.4, 2.4, m);
      }
      if (n % 3 == 1) {
         s.disc(v(.4, 34.2, 3), v(.2, 1, .3), 2.7, 1.6, 5, COATC);
         s.box(-1.7, 33, 4.6, 2.3, 33.5, 7, INK);
      }
      if (n % 5 == 2) {
         s.box(5.4, 11, 1.4, 10.4, 16.6, 4, Sculpt.LEATHER);
         s.tube(v(5.8, 16, 2.6), v(0, 31, 3.4), 1, .5, Sculpt.LEATHER);
      }
      if (n % 4 != 3) {
         for (int q = -1; q <= 1; q += 2) {
            double o = q * (1.9 + h(n, 8)), y = (h(n, q + 12) - .5) * 1.4;
            s.box(o - 1.3, 0, 2 + y, o + 1.3, 5.6, 5 + y, Sculpt.LEATHER);
            s.box(o - 1.4, 0, 3 + y, o + 1.4, 2.1, 8.4 + y, INK);
         }
      }
      s.blocksAt(0, 0, 0, 0);
   }

   private static void coats(SculptProps s) {
      int n = 0;
      for (int side = -1; side <= 1; side += 2) {
         s.bone("coats" + (side < 0 ? "W" : "E"), "root", v(side * 24, 0, 49));
         for (int i = 0; i < 9; i++) {
            coat(s, n++, side * 24.35, 44 + i / 3 * 4 + (i % 3) * 1.0 + .02, side < 0 ? 90 : -90);
         }
         for (int bay = 0; bay < 3; bay++) {
            s.box(side * 24.44 - .06, 1.86, 43.5 + bay * 4, side * 24.44 + .06, 2.2, 46.5 + bay * 4, Sculpt.OAK);
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         s.bone("coatsS" + (side < 0 ? "W" : "E"), "root", v(side * 16, 0, 55));
         int many = side < 0 ? 12 : 11;
         for (int i = 0; i < many; i++) {
            coat(s, n++, side * (10.4 + i * 1.08), 54.36, 180);
         }
         s.box(side < 0 ? -22.8 : 9.8, 1.86, 54.32, side < 0 ? -9.8 : 22, 2.2, 54.48, Sculpt.OAK);
         // the bench under them
         s.box(side < 0 ? -22.8 : 9.8, .42, 52.7, side < 0 ? -9.8 : 22, .54, 53.3, Sculpt.SPRUCE);
         for (int i = 0; i < 4; i++) {
            s.box(side * (11 + i * 3.4) - .08, 0, 52.8, side * (11 + i * 3.4) + .08, .43, 53.2, Sculpt.OAK);
         }
      }
      // the forty-second peg: brass, twice as high, and empty
      s.bone("peg", "root", v(-12, 4, 41));
      s.box(-12.5, 4, 40.5, -11.5, 4.5, 40.62, Sculpt.OAK);
      s.limb(v(-12, 4.24, 40.5), v(-12, 4.44, 41.1), .16, Sculpt.BRASS);
      s.disc(v(-12, 4.47, 41.15), v(0, .4, 1), .17, .12, 6, Sculpt.GOLD);
      s.box(-12.24, 4.62, 40.5, -11.76, 4.82, 40.58, Sculpt.BRASS);
   }

   // ---------------------------------------------------------------- lights, posts, gable

   private static int flames;

   private static void row(SculptProps s, String bone, double x, double y, double z, double dx, double dz, int n, double w) {
      int f = flames++;
      double[] mid = v(x + dx * (n - 1) / 2, y + .4, z + dz * (n - 1) / 2);
      for (int i = 0; i < n; i++) {
         double px = x + dx * i + (h(f, i) - .5) * w * .8, pz = z + dz * i + (h(f, i + 9) - .5) * w * .8, l = w * (1.6 + 2.6 * h(f, i + 19));
         s.bone(bone, "root", mid);
         candle(s, px, y, pz, l, w, false);
         s.limb(v(px + w * .4, y + l * .7, pz), v(px + w * .44, y - w * .8 * h(f, i + 3), pz), w * .34, WAX);
         s.bone("fl" + f, "root", mid);
         flame(s, px, y + l, pz, w, FLAME);
         s.bone("bl" + f, "root", mid);
         s.bar(v(px, y + l, pz), v(px, y + l + w * .6, pz - w * 1.5), v(1, 0, 0), w * .4, w * .4, BLUE);
      }
   }

   private static void lights(SculptProps s) {
      flames = 0;
      for (int z : new int[] {36, 24, 12, 0}) {
         for (int q = -1; q <= 1; q += 2) {
            String b = "bar" + flames;
            s.bone(b, "root", v(q * 10, 24, z));
            s.limb(v(q * 10 - 1.7, 16, z), v(q * 10 + 1.7, 16, z), .2, Sculpt.BRASS);
            for (int k = -1; k <= 1; k += 2) {
               for (int i = 0; i < 11; i++) {
                  s.bar(v(q * 10 + k * 1.3, 16.1 + i * .7, z), v(q * 10 + k * 1.3, 16.7 + i * .7, z), (i & 1) == 0 ? v(1, 0, 0) : v(0, 0, 1), .17, .06, Sculpt.IRON);
               }
               s.disc(v(q * 10 + k * 1.75, 16, z), v(1, 0, 0), .2, .16, 5, Sculpt.OLDBRASS);
            }
            for (int i = 0; i < 6; i++) {
               s.disc(v(q * 10 - 1.5 + i * .6, 16.13, z), v(0, 1, 0), .24, .07, 5, Sculpt.OLDBRASS);
            }
            row(s, b, q * 10 - 1.5, 16.16, z, .6, 0, 6, .22);
         }
      }
      // ledges on posts, and on the arch's feet, grown over the older ones
      double[][] at = {{-16.4, 3.2, 36.4}, {16.4, 3.2, 24.4}, {-16.4, 3.6, 24.4}, {16.4, 3.3, 12.4}, {-16.3, 3.1, .4}, {16.2, 3.4, -10.6}, {-16.2, 3.2, -10.6}, {-12.9, 5.4, 8.2}, {12.9, 5.6, 8.4}};
      for (double[] p : at) {
         String b = "ledge" + flames;
         s.bone(b, "root", v(p[0], p[1], p[2]));
         s.box(p[0] - .42, p[1] - .2, p[2] - .9, p[0] + .42, p[1], p[2] + .9, Sculpt.OAK);
         s.bar(v(p[0] * 1.03, p[1] - .9, p[2]), v(p[0], p[1] - .15, p[2]), v(0, 0, 1), .5, .3, BARK);
         row(s, b, p[0], p[1], p[2] - .65, 0, .32, 5, .2);
      }
      // the lantern of the coat room
      s.bone("lantern", "root", v(-14, 11, 48));
      s.limb(v(-14, 8.4, 48), v(-14, 11, 48), .09, Sculpt.IRON);
      s.disc(v(-14, 8.3, 48), v(0, 1, 0), .5, .2, 6, Sculpt.BRASS);
      s.disc(v(-14, 7.6, 48), v(0, 1, 0), .32, 1, 5, Sculpt.LAMP);
      s.disc(v(-14, 7, 48), v(0, 1, 0), .46, .16, 6, Sculpt.BRASS);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6;
         s.limb(v(-14 + Math.cos(a) * .4, 7, 48 + Math.sin(a) * .4), v(-14 + Math.cos(a) * .4, 8.3, 48 + Math.sin(a) * .4), .07, Sculpt.OLDBRASS);
      }
   }

   private static void nave(SculptProps s) {
      int[] rows = {36, 24, 12, 0, -11};
      for (int i = 0; i < 5; i++) {
         for (int q = -1; q <= 1; q += 2) {
            s.bone("post" + i + (q < 0 ? "W" : "E"), "root", v(q * 18, 0, rows[i]));
            double lean = .028 * i, z = rows[i] + .5;
            for (double y : new double[] {2.3, 14.6, 18.2}) {
               double x = q * (18.5 + lean * y);
               s.ring(v(x, y, z), v(-q * lean, 1, 0), 1.5, .16, .5, 8, y == 14.6 ? Sculpt.BRASS : Sculpt.OLDBRASS, 0);
               s.disc(v(x, y + .5, z), v(-q * lean, 1, 0), 1.62, .2, 4, Sculpt.OAK);
            }
            // chamfers on the edges take the block look away
            for (int c = 0; c < 4; c++) {
               double cx = (c & 1) == 0 ? -1 : 1, cz = (c & 2) == 0 ? -1 : 1;
               s.bar(v(q * (18.5 + lean * 3) + cx * .98, 3, z + cz * .98), v(q * (18.5 + lean * 14) + cx * .98, 14, z + cz * .98), v(1, 0, cz * cx), .34, .3, Sculpt.OAK);
            }
            if (i > 1) {
               // a root has taken this one
               double[][] p = new double[9][];
               for (int k = 0; k < 9; k++) {
                  double a = k * .95 + i, y = k * 1.55;
                  p[k] = v(q * (18.5 + lean * y) + Math.cos(a) * 1.5, y, z + Math.sin(a) * 1.5);
               }
               root(s, .75, .2, BARK, p);
            }
         }
      }
      // their sign, over the way in: a brass ring with one hanging drop
      s.bone("gable", "root", v(0, 20, 38));
      sign(s, 0, 20, 38.2, 3.4);
      for (int q = -1; q <= 1; q += 2) {
         for (int i = 0; i < 5; i++) {
            s.box(q * (9.9 + i * 4) - .9, 6.6, 38.3, q * (9.9 + i * 4) + .9, 7, 38.5, Sculpt.OAK);
            s.box(q * (9.9 + i * 4) - .8, 11.8, 38.3, q * (9.9 + i * 4) + .8, 12.2, 38.5, Sculpt.OAK);
         }
         s.bar(v(q * 8.1, 9.4, 39.3), v(q * 6.2, 12.2, 39.3), v(1, 0, 0), .9, .7, Sculpt.OAK);
         s.box(q * 8 - .36, 0, 38.35, q * 8 + .36, 12.4, 38.8, Sculpt.SPRUCE);
      }
      s.box(-8.6, 12.2, 38.2, 8.6, 12.8, 38.8, Sculpt.SPRUCE);
      s.box(-9, 12.8, 38, 9, 13, 38.9, Sculpt.OAK);
      // a loose lace of roots holds the torn roof's edge
      s.bone("eaves", "root", v(0, 34, -8));
      for (int i = 0; i < 17; i++) {
         double x = -26 + i * 3.25, y = Floor09Tree.roof(x) + .4, l = 2.6 + 4 * h(i, 91);
         s.bar(v(x, y + 1, -6), v(x + (h(i, 92) - .5), y + 2.4 + 2 * h(i, 93), -11.5 - 2.4 * h(i, 94)), v(1, 0, 0), .5, .24, i % 3 == 0 ? Sculpt.SPRUCE : Sculpt.OAK);
         root(s, .3, .06, ROOT, v(x + 1, y + .6, -6.5), v(x + 1.3, y - l * .4, -7.2), v(x + .8, y - l, -7));
      }
   }

   private static void sign(SculptProps s, double x, double y, double z, double r) {
      s.ring(v(x, y, z), v(0, 0, 1), r, r * .09, r * .12, 26, Sculpt.BRASS, 0);
      s.ring(v(x, y, z - r * .05), v(0, 0, 1), r * .84, r * .035, r * .06, 26, Sculpt.OLDBRASS, 0);
      s.limb(v(x, y + r, z), v(x, y + r * .42, z), r * .04, Sculpt.BRASS);
      s.shard(v(x, y - r * .12, z), v(x, y + r * .5, z), r * .27, Sculpt.BRASS);
      s.disc(v(x, y - r * .14, z), v(0, 1, 0), r * .17, r * .22, 5, Sculpt.GOLD);
      s.disc(v(x, y - r * .3, z), v(0, 1, 0), r * .1, r * .12, 4, Sculpt.GOLD);
   }

   // ---------------------------------------------------------------- the pipes: measures of docs/floors/06-pump-house.md, 5a

   private static void pipe(SculptProps s, double[] a, double[] b, double w, double every) {
      double[] d = Sculpt.norm(Sculpt.sub(b, a)), side = Sculpt.norm(Sculpt.cross(d, Math.abs(d[1]) > .9 ? v(0, 0, 1) : v(0, 1, 0))), up = Sculpt.cross(side, d), k = v(side[0] + up[0], side[1] + up[1], side[2] + up[2]), len = Sculpt.sub(b, a);
      double l = Math.sqrt(Sculpt.dot(len, len));
      s.bar(a, b, side, w, w * .7, EDGE);
      s.bar(a, b, up, w, w * .7, EDGE);
      s.bar(a, b, k, w * .74, w * .985, FLUID);
      s.bar(plus(a, up, -w * .06), plus(b, up, -w * .06), side, w * .72, w * .93, LOWFLUID);
      s.bar(plus(plus(a, up, w * .4), side, -w * .32), plus(plus(b, up, w * .4), side, -w * .32), k, Math.max(.05, w * .08), w * .1, SHEEN);
      int n = (int)(l / every);
      for (int i = 0; i <= n; i++) {
         double at = i == 0 ? w * .2 : i == n ? l - w * .2 : i * l / n;
         double[] c = plus(a, d, at);
         boolean end = i == 0 || i == n;
         for (int two = 0; two < (i % 3 == 0 && !end ? 2 : 1); two++) {
            s.disc(plus(c, d, two * w * .42), d, w * .62, end ? w * .4 : w * .25, 6, Sculpt.BRASS);
         }
         for (int q = -1; q <= 1; q += 2) {
            s.disc(plus(plus(c, side, q * w * .62), up, w * .12), d, w * .09, w * .36, 3, Sculpt.OLDBRASS);
         }
         if (i % 3 == 0) {
            s.disc(plus(c, up, w * .68), up, w * .2, w * .24, 4, Sculpt.BRASS);
         }
      }
   }

   /** The light that runs: laid at every twelfth block, moved one stretch on each beat by the art. */
   private static void slugs(SculptProps s, String bone, double[] a, double[] b, double w, double every) {
      s.bone(bone, "root", a);
      double[] d = Sculpt.norm(Sculpt.sub(b, a)), len = Sculpt.sub(b, a), side = Math.abs(d[1]) > .9 ? v(1, 0, 0) : v(0, 1, 0);
      double l = Math.sqrt(Sculpt.dot(len, len));
      for (double at = 0; at + every <= l + .01; at += every) {
         double[] c = plus(a, d, at);
         s.bar(plus(c, d, w * .3), plus(c, d, w * 2.4), side, w * 1.02, w * .76, SLUG);
         s.bar(plus(c, d, w * .3), plus(c, d, w * 2.4), side, w * .76, w * 1.02, SLUG);
         s.bar(c, plus(c, d, w * 3), v(1, 1, 0), w * .8, w * .8, SLUG);
      }
   }

   static final double[] PIPE_A = {0, -5.7, 24}, PIPE_B = {0, -7.2, -39.6};

   private static void pipes(SculptProps s) {
      // the main comes down behind the lift
      s.bone("main", "root", v(0, 4, 71));
      pipe(s, v(0, 9, 71.2), v(0, .1, 71.2), 2, 4);
      s.box(-1.7, 0, 70, 1.7, .5, 72.4, Sculpt.OLDBRASS);
      s.box(-1.4, 8.5, 70.2, 1.4, 9, 72.4, Sculpt.OLDBRASS);
      for (int q = -1; q <= 1; q += 2) {
         s.box(q * 1.5 - .14, 0, 70, q * 1.5 + .14, 1.3, 70.3, Sculpt.BRASS);
         s.disc(v(q * 1.3, .55, 70.3), v(0, 1, 0), .18, .2, 5, Sculpt.BRASS);
      }
      slugs(s, "slugM", v(0, 9, 71.2), v(0, 0, 71.2), 2, 9);
      // one becomes three
      s.bone("box", "root", v(0, -6, 25));
      s.box(-3.6, -6.9, 24.4, 3.6, -4.7, 26.4, Sculpt.OLDBRASS);
      s.box(-3.8, -6.5, 24.2, 3.8, -6.2, 26.5, Sculpt.BRASS);
      s.box(-3.8, -5.3, 24.2, 3.8, -5, 26.5, Sculpt.BRASS);
      for (int i = 0; i < 7; i++) {
         s.disc(v(-3 + i, -4.85, 24.3), v(0, 0, 1), .12, .2, 4, Sculpt.GOLD);
         s.disc(v(-3 + i, -6.72, 24.3), v(0, 0, 1), .12, .2, 4, Sculpt.GOLD);
      }
      for (int i = -1; i <= 1; i++) {
         double x = i * 2.6;
         double[] a = v(x, PIPE_A[1], PIPE_A[2]), b = v(x, PIPE_B[1], PIPE_B[2]);
         for (int k = 0; k < 3; k++) {
            s.bone("pipe" + (i + 1) + "_" + k, "root", v(x, -6, 0));
            pipe(s, Sculpt.mix(a, b, k / 3.0), Sculpt.mix(a, b, (k + 1) / 3.0), .8, 3);
            for (int j = 0; j < 2; j++) {
               double[] c = Sculpt.mix(a, b, (k + .25 + j * .5) / 3);
               s.ring(c, v(0, 0, 1), .62, .08, .16, 10, Sculpt.OLDBRASS, 0);
               s.limb(v(c[0], c[1] + .6, c[2]), v(c[0], -4.1, c[2]), .1, Sculpt.IRON);
            }
         }
         slugs(s, "slug" + (i + 1), a, b, .8, 12);
         s.bone("collar", "root", v(0, -7.2, -40));
         s.disc(v(x, -7.25, -40), v(0, .1, 1), 1.15, .9, 7, Sculpt.BRASS);
         s.ring(v(x, -7.25, -40.5), v(0, .1, 1), 1.15, .3, .3, 10, Sculpt.OLDBRASS, 0);
         for (int k = 0; k < 6; k++) {
            double c = Math.cos(Math.PI * k / 3), q = Math.sin(Math.PI * k / 3);
            s.limb(v(x + c * 1.05, -7.25 + q * 1.05, -40.3), v(x + c * .95, -7 + q * .95, -42), .13, Sculpt.BRASS);
            root(s, .4, .12, BARK, v(x + c * 1, -7 + q * 1, -42.4), v(x + c * 1.35, -7.2 + q * 1.35, -40.8), v(x + c * 1.1, -7.2 + q * 1.1, -39.2));
         }
      }
      // what is clean goes on, down the well
      s.bone("tap", "root", v(0, -12, TZ));
      for (int i = 0; i < 4; i++) {
         double y = -6.6 - i * 1.9, r = 3.7 - i * .42;
         s.ring(v(0, y, TZ), v(.05, 1, .04), r, .24, .55, 16, Sculpt.BRASS, 0);
         for (int k = 0; k < 5; k++) {
            double a = Math.PI * 2 * k / 5 + i;
            s.limb(v(Math.cos(a) * r, y - .5, TZ + Math.sin(a) * r), v(Math.cos(a + .1) * r, y + .5, TZ + Math.sin(a + .1) * r), .2, Sculpt.STEEL);
         }
      }
      s.disc(v(0, -13.6, TZ), v(0, 1, 0), 2.6, .7, 9, Sculpt.OLDBRASS);
      s.ring(v(0, -13.15, TZ), v(0, 1, 0), 2.5, .4, .4, 18, Sculpt.BRASS, 0);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9;
         s.disc(v(Math.cos(a) * 2.5, -12.9, TZ + Math.sin(a) * 2.5), v(0, 1, 0), .17, .3, 4, Sculpt.GOLD);
      }
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * 2 * i / 3 + .4;
         s.limb(v(Math.cos(a) * 2.1, -13.3, TZ + Math.sin(a) * 2.1), v(Math.cos(a) * 1.5, -11.2, TZ + Math.sin(a) * 1.5), .5, FLUID);
      }
   }

   // ---------------------------------------------------------------- the side somebody has sewn up

   private static void sewn(SculptProps s) {
      s.bone("sewn", "root", v(5, 4, -66));
      double[] c = v(2.6, 0, 0);
      // the wound's line on the north side of the trunk
      double[] last = null;
      for (int i = 0; i < 14; i++) {
         double y = 5 + i * 1.05, a = -Math.PI / 2 + .34 + .1 * Math.sin(i * .8), r = Floor09Tree.ring(y) + Floor09Tree.thick(y) + .25, x = Math.cos(a) * r, z = TZ + Math.sin(a) * r;
         double[] p = v(x, y, z), side = v(-Math.sin(a), 0, Math.cos(a));
         double t = (h(i, 95) - .5) * .5;
         s.bar(v(p[0] - side[0] * 1.2, p[1] - t, p[2] - side[2] * 1.2), v(p[0] + side[0] * 1.2, p[1] + t, p[2] + side[2] * 1.2), v(0, 1, 0), .32, .28, Sculpt.BRASS);
         for (int q = -1; q <= 1; q += 2) {
            s.limb(v(p[0] + side[0] * 1.15 * q, p[1] + t * q, p[2] + side[2] * 1.15 * q), v(p[0] + side[0] * 1.05 * q - Math.cos(a), p[1] + t * q, p[2] + side[2] * 1.05 * q - Math.sin(a)), .26, Sculpt.BRASS);
         }
         if (last != null) {
            s.bar(v(last[0] - Math.cos(a) * .2, last[1], last[2] - Math.sin(a) * .2), v(p[0] - Math.cos(a) * .2, p[1], p[2] - Math.sin(a) * .2), side, .7, .3, SAP);
            for (int q = -1; q <= 1; q += 2) {
               s.bar(v(last[0] + side[0] * .55 * q, last[1], last[2] + side[2] * .55 * q), v(p[0] + side[0] * .6 * q, p[1] + .1, p[2] + side[2] * .6 * q), side, .5, .5, PEEL);
            }
         }
         last = p;
      }
      // a bough sawn off clean, the cut painted black, and its label
      double[] n = Sculpt.norm(v(-.7, .15, -1)), at = v(-6.4, 9.6, -62.4);
      root(s, 4.4, 3.6, BARK, v(-4.6, 9, -60), at);
      s.disc(plus(at, n, .5), n, 1.75, .8, 8, BARK);
      s.disc(plus(at, n, .8), n, 1.55, .5, 8, INK);
      s.disc(plus(at, n, 1.02), n, .3, .12, 5, FOLD);
      s.limb(plus(at, n, 1), v(at[0] - 1.1, at[1] - 1.3, at[2] - 1.7), .05, Sculpt.BRASS);
      s.bar(v(at[0] - 1.1, at[1] - 1.3, at[2] - 1.7), v(at[0] - 1.1, at[1] - 1.8, at[2] - 1.7), v(1, 0, -.7), .8, .06, Sculpt.BRASS);
      // the ladder
      for (int q = -1; q <= 1; q += 2) {
         s.limb(v(9.6 + q * .5, 4, -69.4), v(6 + q * .5, 17.6, -64), .2, Sculpt.SPRUCE);
      }
      for (int i = 0; i < 15; i++) {
         double t = (i + .6) / 15.4;
         double[] p = Sculpt.mix(v(9.6, 4, -69.4), v(6, 17.6, -64), t);
         s.limb(v(p[0] - .55, p[1], p[2]), v(p[0] + .55, p[1], p[2]), .13, Sculpt.OAK);
      }
      // the roll of tools: five places, four tools
      s.box(9.9, 4, -72.4, 14.5, 4.09, -70, Sculpt.LEATHER);
      s.disc(v(14.7, 4.25, -71.2), v(0, 0, 1), .32, 2.4, 6, Sculpt.LEATHER);
      s.box(9.9, 4.05, -71.5, 14.5, 4.14, -71.3, Sculpt.OLDBRASS);
      s.limb(v(10.5, 4.18, -72.2), v(10.5, 4.18, -70.6), .15, Sculpt.STEEL);
      s.limb(v(10.5, 4.18, -70.7), v(10.5, 4.18, -70.2), .26, Sculpt.OAK);
      s.bar(v(11.3, 4.18, -72.1), v(11.35, 4.18, -70.9), v(1, 0, 0), .34, .07, Sculpt.STEEL);
      s.limb(v(11.35, 4.18, -70.9), v(11.35, 4.18, -70.2), .2, Sculpt.OAK);
      // where the saw lies there is only its shape
      s.bar(v(12.3, 4.11, -72.2), v(12.3, 4.11, -70.9), v(1, 0, 0), .56, .03, INK);
      s.bar(v(12.3, 4.11, -70.9), v(12.4, 4.11, -70.2), v(1, 0, 0), .34, .03, INK);
      s.disc(v(13.2, 4.18, -71.8), v(0, 1, 0), .28, .08, 6, Sculpt.STEEL);
      s.limb(v(13.2, 4.18, -71.6), v(13.2, 4.18, -70.3), .14, Sculpt.BRASS);
      s.shard(v(14, 4.2, -70.4), v(14, 4.2, -72.2), .16, Sculpt.STEEL);
      // the frame the Graft was strapped in
      s.bone("frame", "root", v(5, 4, -71.6));
      for (int q = -1; q <= 1; q += 2) {
         s.limb(v(5 + q * 2.3, 4, -71.7), v(5 + q * 2.2, 9.2, -72), .3, Sculpt.OLDBRASS);
         s.limb(v(5 + q * 2.3, 4.1, -71.7), v(5 + q * 2.7, 4.1, -70), .28, Sculpt.OLDBRASS);
         s.disc(v(5 + q * 2.2, 9.3, -72), v(0, 1, 0), .3, .3, 5, Sculpt.BRASS);
         for (int i = 0; i < 3; i++) {
            s.bar(v(5 + q * 2.2, 5.4 + i * 1.5, -71.8), v(5 + q * 1.8, 5 + i * 1.5, -70.6), v(0, 1, 0), .36, .08, Sculpt.LEATHER);
            s.bar(v(5 + q * 1.8, 5 + i * 1.5, -70.6), v(5 + q * 1.9, 4.2 + i * 1.5, -70.5), v(1, 0, 0), .34, .08, Sculpt.LEATHER);
         }
      }
      for (double y : new double[] {5.2, 9}) {
         s.limb(v(2.8, y, -71.9), v(7.2, y, -71.9), .24, Sculpt.OLDBRASS);
      }
      // brass gutters bring him the green
      for (int q = -1; q <= 1; q += 2) {
         s.bone("gutter" + (q < 0 ? "W" : "E"), "root", v(q * 20, 4, -56));
         double[][] p = {v(q * 24, 4.05, -48), v(q * 24.6, 4.05, -52), v(q * 23.4, 4.05, -58.6), v(q * 18, 4.05, -67.6), v(q * 10, 4.05, -72.4)};
         for (int i = 0; i + 1 < p.length; i++) {
            double[] d = Sculpt.norm(Sculpt.sub(p[i + 1], p[i])), side = v(-d[2], 0, d[0]);
            s.bar(p[i], plus(p[i + 1], d, .2), side, .62, .1, Sculpt.OLDBRASS);
            s.bar(v(p[i][0], 4.12, p[i][2]), v(p[i + 1][0], 4.12, p[i + 1][2]), side, .3, .06, SAPPOOL);
            for (int e = -1; e <= 1; e += 2) {
               s.bar(plus(v(p[i][0], 4.16, p[i][2]), side, e * .32), plus(v(p[i + 1][0], 4.16, p[i + 1][2]), side, e * .32), side, .09, .26, Sculpt.BRASS);
            }
         }
         s.disc(v(q * 10, 4.08, -72.4), v(0, 1, 0), .8, .16, 7, Sculpt.OLDBRASS);
         s.disc(v(q * 10, 4.14, -72.4), v(0, 1, 0), .56, .14, 6, INK);
      }
   }

   /** Leaves in the air, each by itself, on their way to the tree. */
   private static void falling(SculptProps s) {
      for (int i = 0; i < FALLING; i++) {
         double x = -30 + 60 * h(i, 101), z = -46 + 74 * h(i, 102);
         s.bone("leaf" + i, "root", v(x, 8, z));
         s.bar(v(x, 8, z - .3), v(x, 8.05, z + .16), v(1, 0, 0), .26, .035, LEAF);
         s.bar(v(x, 8.04, z + .12), v(x, 7.96, z + .44), v(1, 0, 0), .15, .03, LEAF);
      }
   }

   /**
    * The hall is lit part by part, each by the light at its own middle, which for a root or a post lies inside a block.
    * Two specks move that middle to the nearest place that has light.
    */
   private static void aim(SculptProps s) {
      List<int[]> lamps = Floor09Tree.get().lamps;
      for (Sculpt.Bone bone : s.bones) {
         if (bone.boxes.isEmpty()) {
            continue;
         }
         double[] lo = {1e9, 1e9, 1e9}, hi = {-1e9, -1e9, -1e9};
         for (Sculpt.Box b : bone.boxes) {
            double[] c = {b.cx, b.cy, b.cz};
            for (int i = 0; i < 3; i++) {
               double e = Math.abs(b.r[i]) * b.hx + Math.abs(b.r[3 + i]) * b.hy + Math.abs(b.r[6 + i]) * b.hz;
               lo[i] = Math.min(lo[i], c[i] - e);
               hi[i] = Math.max(hi[i], c[i] + e);
            }
         }
         double best = 1e9;
         double[] to = null;
         for (int[] lamp : lamps) {
            double d = Math.pow(lamp[0] - (lo[0] + hi[0]) / 2, 2) + 1.5 * Math.pow(lamp[1] + .5 - (lo[1] + hi[1]) / 2, 2) + Math.pow(lamp[2] - (lo[2] + hi[2]) / 2, 2);
            if (d < best) {
               best = d;
               to = v(lamp[0], lamp[1] + .5, lamp[2]);
            }
         }
         double[] half = new double[3];
         for (int i = 0; i < 3; i++) {
            half[i] = Math.max(hi[i] - to[i], to[i] - lo[i]) + .01;
         }
         s.bone(bone.name, "root", null);
         for (int q = -1; q <= 1; q += 2) {
            double x = to[0] + q * half[0], y = to[1] + q * half[1], z = to[2] + q * half[2];
            s.box(x - .001, y - .001, z - .001, x + .001, y + .001, z + .001, FOLD);
         }
      }
   }

   // ---------------------------------------------------------------- the altar that was never one

   static void altar(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      // under everything: the tile of the floor below, and the table
      s.bone("tile", "root", v(0, 0, 0));
      for (int x = -4; x <= 4; x++) {
         for (int z = -3; z <= 3; z++) {
            if (h(x + 9, z + 9) > .1) {
               s.box(x - .485, -.05, z - .485, x + .485, .05 + .008 * h(x, z), z + .485, (x + z & 1) == 0 ? TILEW : TILEB);
            }
         }
      }
      s.bone("table", "root", v(0, 0, -.5));
      s.box(-2.5, .92, -1.1, 2.5, 1.04, .1, Sculpt.STEEL);
      s.box(-2.6, .84, -1.2, 2.6, .94, .2, Sculpt.IRON);
      s.box(-.5, 0, -.9, .5, .86, -.1, Sculpt.IRON);
      s.box(-1.6, 0, -1, 1.6, .12, 0, Sculpt.STEEL);
      s.disc(v(1.9, 1.05, -.5), v(0, 1, 0), .13, .03, 5, INK);
      s.limb(v(1.9, .9, -.5), v(1.7, .1, -.5), .14, Sculpt.STEEL);
      for (double x : new double[] {-1.7, -.5, .8, 1.7}) {
         s.bar(v(x, .98, .16), v(x + .05, .3, .26), v(1, 0, 0), .24, .06, Sculpt.LEATHER);
         s.box(x - .07, .28, .22, x + .15, .4, .34, Sculpt.BRASS);
      }
      // the cloth over it
      s.bone("cloth", "root", v(0, 1.1, .3));
      s.box(-2.8, 1.05, -1.3, 2.8, 1.17, .36, CLOTHW);
      for (int i = 0; i < 12; i++) {
         double x = -2.6 + i * .473, d = .06 * (i % 3) + .05 * h(i, 5);
         s.bar(v(x, 1.14, .34), v(x + .03, .05 + .1 * h(i, 6), .44 + d), v(1, 0, .15 * (i % 2 == 0 ? 1 : -1)), .52, .1, CLOTHW);
      }
      for (int q = -1; q <= 1; q += 2) {
         for (int i = 0; i < 4; i++) {
            s.bar(v(q * 2.78, 1.14, -1.1 + i * .4), v(q * (2.9 + .05 * (i % 2)), .1, -1.1 + i * .42), v(0, 0, 1), .44, .1, CLOTHW);
         }
      }
      s.bar(v(-2.6, 1.13, .39), v(2.6, 1.13, .39), v(0, 1, 0), .1, .06, Sculpt.OLDBRASS);
      // things left on it: a bowl, two sprigs
      s.bone("gifts", "cloth", v(0, 1.2, -.4));
      s.disc(v(0, 1.3, -.45), v(0, 1, 0), .42, .16, 7, Sculpt.BRASS);
      s.disc(v(0, 1.4, -.45), v(0, 1, 0), .34, .06, 6, SAP);
      for (int q = -1; q <= 1; q += 2) {
         s.limb(v(q * .9, 1.2, -.2), v(q * 1.8, 1.24, -.6), .06, ROOT);
         for (int i = 0; i < 5; i++) {
            s.bar(v(q * (1 + i * .17), 1.21, -.24 - i * .07), v(q * (1.16 + i * .17), 1.25, .06 - i * .07 - (i % 2) * .5), v(1, 0, 0), .15, .03, LEAF);
         }
      }
      // two banks of candles
      for (int q = -1; q <= 1; q += 2) {
         String b = q < 0 ? "W" : "E";
         for (int i = 0; i < 9; i++) {
            int row = i / 3;
            double x = q * 4 + (i % 3 - 1) * .5, z = 3.6 - row * .5, y = .35 + row * .4, l = .3 + .5 * h(i, q + 7);
            s.bone("bank" + b, "root", v(q * 4, 0, 3));
            if (i % 3 == 0) {
               s.box(q * 4 - .85, 0, z - .26, q * 4 + .85, y, z + .24, row == 1 ? Sculpt.OAK : BARK);
               s.box(q * 4 - .9, y - .06, z - .3, q * 4 + .9, y + .03, z + .28, Sculpt.OLDBRASS);
            }
            candle(s, x, y, z, l, .2, false);
            s.bone("fire" + b, "root", v(q * 4, 1, 3));
            flame(s, x, y + l, z, .21, FLAME);
            s.bone("cold" + b, "root", v(q * 4, 1, 3));
            s.bar(v(x, y + l, z), v(x, y + l + .12, z - .32), v(1, 0, 0), .09, .09, BLUE);
         }
      }
      // the ring with one hanging drop, over the table
      s.bone("ring", "root", v(0, 8.4, -.5));
      sign(s, 0, 8.4, -.5, 1.9);
      s.bone("chain", "root", v(0, 11, -.5));
      for (int i = 0; i < 7; i++) {
         s.bar(v(0, 10.2 + i * .4, -.5), v(0, 10.55 + i * .4, -.5), (i & 1) == 0 ? v(1, 0, 0) : v(0, 0, 1), .16, .05, Sculpt.OLDBRASS);
      }
      // the lamp of five glasses that comes down
      s.bone("lamp", "root", v(0, 6, -.5));
      s.disc(v(0, 6.4, -.5), v(0, 1, 0), 1.6, .24, 10, Sculpt.STEEL);
      s.disc(v(0, 6.6, -.5), v(0, 1, 0), 1.1, .3, 8, Sculpt.IRON);
      s.ring(v(0, 6.3, -.5), v(0, 1, 0), 1.6, .1, .3, 18, Sculpt.BRASS, 0);
      s.limb(v(0, 6.6, -.5), v(0, 13, -.5), .16, Sculpt.STEEL);
      for (int i = 0; i < 5; i++) {
         double a = Math.PI * 2 * i / 5 + .3, r = i == 0 ? 0 : .98;
         double x = Math.cos(a) * r, z = -.5 + Math.sin(a) * r;
         s.bone("lamp", "root", null);
         s.disc(v(x, 6.24, z), v(0, 1, 0), .46, .16, 7, Sculpt.STEEL);
         s.disc(v(x, 6.18, z), v(0, 1, 0), .4, .1, 7, INK);
         s.bone("lit", "lamp", v(0, 6, -.5));
         s.disc(v(x, 6.13, z), v(0, 1, 0), .37, .1, 7, WHITE);
      }
      lain(s, "wood", false);
      lain(s, "dead", true);
   }

   /** What lies on the table at the end, strapped down: once in its own colours, once grey. */
   private static void lain(SculptProps s, String bone, boolean grey) {
      s.bone(bone, "root", v(0, 1.1, -.5));
      Sculpt.Mat a = grey ? GREY : BARK, b = grey ? GREY : PEEL, c = grey ? GREY : FOLD;
      for (int i = 0; i < 7; i++) {
         double q = Math.PI * 2 * i / 7, y = 1.62 + Math.sin(q) * .5, z = -.5 + Math.cos(q) * .58;
         root(s, .5, .42, i % 3 == 0 ? c : i % 3 == 1 ? b : a, v(-1.5, y, z), v(-.4, y + .06, z * 1.04), v(1, y - .02, z));
      }
      s.limb(v(-1.4, 1.62, -.5), v(1, 1.62, -.5), .8, c);
      for (int i = 0; i < 4; i++) {
         s.ring(v(-1 + i * .5, 1.62, -.5), v(1, .1 * (i % 2), .05), .84, .08, .26, 12, Sculpt.BANDAGE, 0);
      }
      root(s, .56, .6, a, v(-1.5, 1.6, -.5), v(-1.95, 1.62, -.5), v(-2.2, 1.74, -.5));
      s.disc(v(-2.28, 1.8, -.5), v(-.5, 1, 0), .46, .2, 7, c);
      s.disc(v(-2.32, 1.88, -.5), v(-.5, 1, 0), .4, .16, 7, grey ? GREY : RINGS);
      for (int q = -1; q <= 1; q += 2) {
         root(s, .62, .44, a, v(.9, 1.5, -.5 + q * .34), v(1.7, 1.42, -.5 + q * .4), v(2.5, 1.36, -.5 + q * .42));
         for (int i = 0; i < 4; i++) {
            root(s, .2, .06, c, v(2.5, 1.36, -.5 + q * .42), v(2.75, 1.4 + (i - 1) * .16, -.5 + q * .42 + (i - 1.5) * .14), v(2.95, 1.2 + (i - 1) * .12, -.5 + q * .42 + (i - 1.5) * .24));
         }
         s.disc(v(-1 + (q < 0 ? .1 : 0), 1.7, -.5 + q * .74), v(0, .1, q), .3, .16, 5, b);
      }
      for (double x : new double[] {-1.7, -.5, .8, 1.7}) {
         double top = x > 1.4 ? 1.72 : 2.24;
         s.bar(v(x, 1.02, .16), v(x, top - .2, .2), v(1, 0, 0), .24, .07, Sculpt.LEATHER);
         s.bar(v(x, top - .24, .2), v(x, top, -.5), v(1, 0, 0), .24, .07, Sculpt.LEATHER);
         s.bar(v(x, top, -.5), v(x, top - .24, -1.2), v(1, 0, 0), .24, .07, Sculpt.LEATHER);
         s.bar(v(x, top - .2, -1.2), v(x, 1.02, -1.14), v(1, 0, 0), .24, .07, Sculpt.LEATHER);
         s.box(x - .16, top - .06, -.62, x + .16, top + .07, -.38, Sculpt.BRASS);
      }
      if (!grey) {
         s.limb(v(1.9, 1.06, -.5), v(1.9, .2, .3), .1, FLUID);
      }
   }

   // ---------------------------------------------------------------- what shows when the tree drinks

   /** How far from its middle the tree's wood ends, this way and at this height: the outermost of a figure's own width. */
   private static double skin(double c, double q, double y) {
      Floor09Tree tree = Floor09Tree.get();
      double least = Floor09Tree.ring(y + 1.5) + Floor09Tree.thick(y + 1.5) - .5, most = least + 3.5, r = least;
      for (int up = 0; up < 5; up++) {
         for (int side = -1; side <= 1; side++) {
            for (double d = most; d > r; d -= .25) {
               byte m = tree.get((int)Math.floor(c * d - q * side * 1.4 + .5), (int)Math.floor(y + up), (int)Math.floor(TZ + q * d + c * side * 1.4 + .5));
               if (m == Floor09Tree.BARK || m == Floor09Tree.FOLD) {
                  r = d;
                  break;
               }
            }
         }
      }
      return r;
   }

   /** Counted from the foot of the trunk's middle, (0, 0, -54). */
   static void glow(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      int[] many = {10, 9, 8, 7, 7};
      double[] high = {7, 11, 15, 19, 23};
      int n = 0;
      for (int ring = 0; ring < 5; ring++) {
         double y = high[ring];
         // the hollow with the altar stays free on the lower rows
         double open = ring < 2 ? .62 : 0, span = Math.PI * 2 - open * 2;
         for (int i = 0; i < many[ring]; i++, n++) {
            double a = Math.PI / 2 + open + span * (i + .5) / many[ring], c = Math.cos(a), q = Math.sin(a), size = 1.36 - ring * .07, r = skin(c, q, y) + .8;
            double[] out = v(c, 0, q), side = v(-q, 0, c);
            s.bone("sheet" + ring, "root", v(0, y, 0));
            Sculpt.Mat m = ring < 1 ? VIOLET : EMBER;
            for (int k = 0; k < 5; k++) {
               double o = (k - 2) * .72 * size, l = (3.5 - Math.abs(k - 2) * .75 + .5 * h(n, k)) * size;
               double[] foot = plus(plus(v(c * r, y - .5 + .3 * h(n, k + 5), q * r), side, o), out, -.05 - Math.abs(k - 2) * .05);
               s.bar(foot, v(foot[0] * .985, foot[1] + l, foot[2] * .985), side, .82 * size, .12, k == 0 || k == 4 ? EMBERLOW : m);
            }
            s.bone("who" + ring, "root", v(0, y, 0));
            person(s, plus(v(c * r, y - .1, q * r), out, .1), side, size, n);
         }
      }
      for (int i = 0; i < Floor09Tree.BOUGHS.size(); i++) {
         Floor09Tree.Strand b = Floor09Tree.BOUGHS.get(i);
         for (int k = 0; k < 9; k++) {
            double[] p = b.at(.04 + k * .105), e = b.at(.04 + (k + .8) * .105), d = Sculpt.norm(Sculpt.sub(e, p)), side = Sculpt.norm(Sculpt.cross(d, v(0, 1, 0))), down = Sculpt.cross(d, side);
            if (down[1] > 0) {
               down = v(-down[0], -down[1], -down[2]);
            }
            for (int q = -1; q <= 1; q++) {
               double[] o = Sculpt.norm(v(down[0] + side[0] * q * .9, down[1] + side[1] * q * .9, down[2] + side[2] * q * .9));
               s.bone("vein" + k / 3, "root", v(0, 20, 0));
               double[] a0 = plus(p, o, p[3] * 1.14), a1 = plus(e, o, e[3] * 1.14);
               s.limb(v(a0[0], a0[1], a0[2] - TZ), v(a1[0], a1[1], a1[2] - TZ), .34 - k * .02, k > 6 ? VIOLET : EMBER);
               if (k > 4) {
                  s.bone("green", "root", v(0, 20, 0));
                  s.limb(v(a0[0], a0[1], a0[2] - TZ), v(a1[0], a1[1], a1[2] - TZ), .4, SAP);
                  s.disc(v(a1[0], a1[1] - .4, a1[2] - TZ), v(0, 1, 0), .24, .5, 4, SAP);
               }
            }
         }
      }
      // it comes along the roots first
      for (int i = 0; i < 4; i++) {
         Floor09Tree.Strand b = Floor09Tree.ROOTS.get(i);
         for (int k = 0; k < 16; k++) {
            double[] p = b.at(1 - k / 16.0), e = b.at(1 - (k + .7) / 16.0);
            double floor = p[2] <= -34 ? 4 : 0;
            if (p[1] + p[3] < floor + .3) {
               continue;
            }
            s.bone("way" + k / 4, "root", v(0, 0, 0));
            s.limb(v(p[0], p[1] + p[3] * 1.04, p[2] - TZ), v(e[0], e[1] + e[3] * 1.04, e[2] - TZ), .34, VIOLET);
         }
      }
   }

   /** Somebody kneeling, seen from the side against the light: head bowed, hands joined. */
   private static void person(SculptProps s, double[] at, double[] side, double z, int n) {
      double q = n % 2 == 0 ? 1 : -1, b = .1 * (h(n, 71) - .5);
      java.util.function.BiFunction<Double, Double, double[]> p = (x, y) -> v(at[0] + side[0] * x * q * z, at[1] + y * z, at[2] + side[2] * x * q * z);
      double[] flat = side;
      s.bar(p.apply(-.75, .12), p.apply(.42, .16), v(0, 1, 0), .26 * z, .1, FIGURE);
      s.bar(p.apply(.38, .12), p.apply(-.12, .86), flat, .38 * z, .11, FIGURE);
      s.bar(p.apply(-.2, .74), p.apply(.06 + b, 1.72), flat, .56 * z, .12, FIGURE);
      s.bar(p.apply(.02 + b, 1.5), p.apply(.26 + b, 1.98), flat, .34 * z, .13, FIGURE);
      s.bar(p.apply(.18 + b, 1.86), p.apply(.42 + b, 2.24), flat, .38 * z, .14, FIGURE);
      s.bar(p.apply(.08 + b, 1.58), p.apply(.42, 1.06), flat, .2 * z, .14, FIGURE);
      s.bar(p.apply(.38, 1.04), p.apply(.66, 1.56), flat, .17 * z, .14, FIGURE);
   }
}
