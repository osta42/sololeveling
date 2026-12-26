package com.sololeveling;

import static com.sololeveling.Sculpt.CLOTH;
import static com.sololeveling.Sculpt.GLOW;
import static com.sololeveling.Sculpt.METAL;
import static com.sololeveling.Sculpt.PLANK;
import static com.sololeveling.Sculpt.ROCK;
import static com.sololeveling.Sculpt.TILE;
import static com.sololeveling.Sculpt.cross;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.sub;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/**
 * Who is in Rope City, bone by bone: the Ropewalker, the Washing, the Riggers, the Ballasts, and the houses that hang there.
 * The code of the bodies is that of the concept tool (tools/GateConceptC5.java), so the game shows what was drawn there.
 * Units are sixteenths of a block, facing +z, the right hand at -x.
 */
class GateC5Bodies {
   static final Mat
      HEMP = mat(CLOTH, 0, .05, 0xc2a472, 0xb39563, 0xcfb283), HEMPD = mat(CLOTH, 0, .05, 0x8f7448, 0x81683f, 0x9c8052), TAR = mat(CLOTH, 0, .15, 0x4a3826, 0x403021, 0x55412d),
      INDIGO = mat(CLOTH, 0, .08, 0x2c4478, 0x263c6b, 0x344e86), INDIGOD = mat(CLOTH, 0, .08, 0x1b2a4c, 0x172442, 0x203156), MARI = mat(CLOTH, 0, .05, 0xeba22c, 0xdc9424, 0xf4b040), CORAL = mat(CLOTH, 0, .05, 0xd8604a, 0xc95440, 0xe47058),
      LINENW = mat(CLOTH, 0, .05, 0xf0e8d8, 0xe4dac8, 0xf8f2e6), SKYC = mat(CLOTH, 0, .05, 0x6fa8c0, 0x629ab2, 0x7eb6cc), STRAW = mat(PLANK, 0, .1, 0xd6b266, 0xc8a458, 0xe2c076), STRAWD = mat(PLANK, 0, .1, 0xa8853f, 0x997836, 0xb6924a),
      WOODC = mat(PLANK, 0, .1, 0x9a6b3e, 0x8c6036, 0xa87848), WOODD = mat(PLANK, 0, .1, 0x5e3f26, 0x533721, 0x6a482c), PLASTER = mat(CLOTH, 0, .05, 0xe8d6b8, 0xdecaa8, 0xf0e0c6), ADOBE = mat(CLOTH, 0, .05, 0xc88e5e, 0xba8254, 0xd49a6a),
      DOORB = mat(PLANK, 0, .1, 0x2f7f93, 0x287183, 0x388da2), IRONC = mat(METAL, 0, .5, 0x565a62, 0x4b4f57, 0x62666f), STONEW = mat(ROCK, 0, .1, 0x8a857c, 0x7c776f, 0x99938a), STONEW2 = mat(ROCK, 0, .1, 0xa89a86, 0x9a8c79, 0xb5a793),
      TILER = mat(TILE, 0, .1, 0xb5573a, 0xa54d32, 0xc36545), LEAFG = mat(CLOTH, 0, .05, 0x5c8a3c, 0x4e7a33, 0x6b9a48), DARKIN = mat(CLOTH, 0, 0, 0x1a1416, 0x151012), BLADE = mat(METAL, 0, 1, 0xb4bac2, 0xa4aab3, 0xc6ccd3);
   static final Mat LAMPC = mat(GLOW, 1.4, 0, 0xffc46a), VIOLET = mat(GLOW, 1.7, 0, 0xc83cff);

   protected final SculptProps to;

   GateC5Bodies(SculptProps to) {
      this.to = to;
   }

   // ---------------------------------------------------------------- the tools of a shape, by their short names

   void bone(String name, String parent, double[] pivot) {
      this.to.bone(name, parent, pivot);
   }

   void box(double x0, double y0, double z0, double x1, double y1, double z1, Mat m) {
      this.to.box(x0, y0, z0, x1, y1, z1, m);
   }

   void bar(double[] a, double[] b, double[] side, double wide, double thick, Mat m) {
      this.to.bar(a, b, side, wide, thick, m);
   }

   void limb(double[] a, double[] b, double wide, Mat m) {
      this.to.limb(a, b, wide, m);
   }

   void disc(double[] c, double[] n, double r, double thick, int turns, Mat m) {
      this.to.disc(c, n, r, thick, turns, m);
   }

   void ring(double[] c, double[] n, double r, double thick, double deep, int parts, Mat m, double gap) {
      this.to.ring(c, n, r, thick, deep, parts, m, gap);
   }

   void tube(double[] a, double[] b, double sag, double wide, Mat m) {
      this.to.tube(a, b, sag, wide, m);
   }

   void at(double x, double y, double z, double turn, double scale) {
      this.to.at(x, y, z, turn, scale);
   }

   void blocksAt(double x, double y, double z, double turn) {
      this.to.blocksAt(x, y, z, turn);
   }

   void turned(double x, double z, double[][] p, int parts, double thick, Mat... m) {
      for (int i = 0; i + 1 < p.length; i++) for (int k = 0; k < parts; k++) {
         double a = Math.PI * 2 * k / parts, c = Math.cos(a), s = Math.sin(a), r = Math.max(p[i][0], p[i + 1][0]);
         bar(v(x + c * p[i][0], p[i][1], z + s * p[i][0]), v(x + c * p[i + 1][0], p[i + 1][1], z + s * p[i + 1][0]), v(-s, 0, c), 2 * Math.PI * r / parts * 1.03, thick, m[k % m.length]);
      }
   }

   // ---------------------------------------------------------------- rope
   /** A rope as it is laid: so many strands wound round each other from a to b. */
   void braid(double[] a, double[] b, double r, int strands, double turns, int segs, Mat... m) {
      double[] d = norm(sub(b, a)), u = norm(cross(Math.abs(d[1]) > .9 ? v(1, 0, 0) : v(0, 1, 0), d)), q = cross(d, u);
      for (int k = 0; k < strands; k++) {
         double[] last = null;
         for (int i = 0; i <= segs; i++) {
            double t = i / (double) segs, g = Math.PI * 2 * (k / (double) strands + turns * t), c = Math.cos(g) * r * .55, s = Math.sin(g) * r * .55;
            double[] p = mix(a, b, t); p = v(p[0] + u[0] * c + q[0] * s, p[1] + u[1] * c + q[1] * s, p[2] + u[2] * c + q[2] * s);
            if (last != null) limb(last, p, r * 1.05, m[k % m.length]);
            last = p;
         }
      }
   }

   /** A monkey's fist: three loops each way round. */
   void knot(double x, double y, double z, double r, double wd, int parts, Mat a, Mat b) {
      for (int i = -1; i <= 1; i++) {
         double o = i * wd * .98, q = r - Math.abs(i) * wd * .22;
         ring(v(x + o, y, z), v(1, 0, 0), q * .96, wd * .9, wd, parts, i == 0 ? b : a, 0);
         ring(v(x, y + o, z), v(0, 1, 0), q, wd * .9, wd, parts, i == 0 ? b : a, 0);
         ring(v(x, y, z + o), v(0, 0, 1), q * 1.04, wd * .9, wd, parts, i == 0 ? b : a, 0);
      }
   }


   void ropewalker() {
      bone("hips", "root", v(0, 40, 0));
      braid(v(-4.4, 41, 0), v(4.4, 41, 0), 4.2, 3, .8, 4, HEMP, HEMPD);
      // wide short trousers, dyed and faded
      for (int s = -1; s <= 1; s += 2) { String k = s < 0 ? "R" : "L";
         bone("leg" + k, "hips", v(s * 3.6, 40, 0));
         braid(v(s * 3.6, 41, 0), v(s * 3.6, 21, 0), 3, 3, 1.2, 6, HEMP, HEMPD, HEMP);
         for (int i = 0; i < 8; i++) { double a = Math.PI * 2 * i / 8, c = Math.cos(a), q = Math.sin(a); bar(v(s * 3.6 + c * 3.2, 42.4, q * 3.2), v(s * 3.9 + c * 4.9, 26 - (i % 3) * .9, q * 4.9), v(-q, 0, c), 3.5, .7, i % 4 == 3 ? INDIGOD : INDIGO); }
         ring(v(s * 3.8, 27.4, 0), v(0, 1, 0), 4.6, .5, .8, 8, LINENW, .3);
         bone("shin" + k, "leg" + k, v(s * 3.6, 21, 0));
         braid(v(s * 3.6, 22, 0), v(s * 3.6, 4, 0), 2.4, 3, 1.4, 6, HEMP, HEMPD, HEMP);
         for (int i = 0; i < 4; i++) ring(v(s * 3.6, 6 + i * 2.1, 0), v(.14 * s, 1, .1), 2.5, .6, 1.5, 7, i % 2 == 0 ? INDIGO : LINENW, 0);
         knot(s * 3.6, 21.4, 0, 2.5, 1.5, 7, HEMPD, HEMP);
         // bare feet of rope, split at the toe, to hold a line
         bone("foot" + k, "shin" + k, v(s * 3.6, 3.4, 0));
         bar(v(s * 3.6, 1.5, -2.8), v(s * 3.6, 1.2, 3.4), v(1, 0, 0), 3.6, 2.2, HEMP); limb(v(s * 2.7, 1.1, 3), v(s * 2.2, .7, 7), 1.5, HEMP); limb(v(s * 4.5, 1.1, 3), v(s * 5.2, .7, 6.6), 1.5, HEMPD);
      }
      // a marigold sash, its ends in the wind
      ring(v(0, 42.6, 0), v(0, 1, .06), 4.9, 1.2, 3.4, 10, MARI, 0); ring(v(0, 44.4, 0), v(.1, 1, 0), 5.1, .9, 1, 10, CORAL, 0);
      bone("sash", "hips", v(5, 42, 1)); for (int i = 0; i < 2; i++) { double[] a = v(5 + i * .6, 43 - i, 1.6 - i * 1.6), b = v(7 + i * 1.4, 33, 1 - i * 2.4), c = v(8 + i * 2.6, 24 - i * 3, -1 - i * 3); bar(a, b, v(0, 0, 1), 2.8, .5, MARI); bar(b, c, v(0, 0, 1), 3.2, .5, i == 0 ? MARI : CORAL); for (int q = -1; q <= 1; q++) limb(v(c[0], c[1], c[2] + q), v(c[0] + .4, c[1] - 2, c[2] + q * 1.3), .4, MARI); }
      // what a rigger wears at his belt
      bone("belt", "hips", v(-5, 42, 0)); limb(v(-5, 42, 1), v(-6.4, 36, 1.4), .5, TAR); disc(v(-6.6, 34, 1.4), v(1, 0, 0), 2.2, 1.6, 5, WOODC); disc(v(-6.6, 34, 1.4), v(1, 0, 0), .8, 2.2, 4, IRONC); limb(v(-4.4, 42, -3), v(-5.4, 34, -3.6), .7, IRONC); limb(v(-5.4, 34, -3.6), v(-7, 33, -2.4), .7, IRONC);
      bone("body", "hips", v(0, 43, 0));
      for (int s = -1; s <= 1; s += 2) { braid(v(s * 2.4, 43, -.4), v(s * 4.4, 62, -.6), 3.6, 3, 1.1, 6, s < 0 ? HEMP : HEMPD, HEMP, HEMPD); }
      braid(v(0, 43, 1.4), v(0, 60, 2), 3, 3, 1, 5, HEMP, HEMPD, HEMP); braid(v(-7, 62, -.6), v(7, 62, -.6), 3.2, 3, 1, 5, HEMP, HEMPD, HEMP);
      // an open waistcoat
      for (int s = -1; s <= 1; s += 2) { bar(v(s * 5.2, 44, 2.6), v(s * 5.6, 64, 2.6), v(1, 0, .4 * s), 4, .8, INDIGO); bar(v(s * 3.2, 44, 4), v(s * 3.4, 63.6, 3.8), v(1, 0, 0), .8, .9, LINENW); bar(v(s * 6.8, 44.6, -.6), v(s * 7.4, 63, -.6), v(0, 0, 1), 6.4, .8, INDIGOD); bar(v(s * 4.6, 64.4, 2.4), v(s * 5.4, 64.8, -3.6), v(1, 0, 0), 6, .9, INDIGO); }
      bar(v(0, 43.4, -3.8), v(0, 64, -4), v(1, 0, 0), 12.6, .8, INDIGO); for (int i = 0; i < 3; i++) bar(v(-5.4, 48 + i * 5, -4.3), v(5.4, 48 + i * 5, -4.3), v(0, 1, 0), .7, .3, LINENW);
      // the rope he saves for last, over one shoulder
      for (int i = 0; i < 4; i++) ring(v(.6 - i * .5, 53 + i * .5, .3), v(.62, .5, .12 - i * .05), 10.4 + i * .55, 1.5, 1.5, 18, i % 2 == 0 ? HEMP : HEMPD, 0);
      bone("tail", "body", v(-5, 45, -5)); double[] z0 = v(-5, 46, -5); for (int i = 0; i < 5; i++) { double[] z1 = v(-5 - i * .5, 40 - i * 7, -6 - i * 1.5); limb(z0, z1, 1.3, HEMP); z0 = z1; } for (int i = 0; i < 4; i++) limb(z0, v(z0[0] - 1.5 + i, z0[1] - 3.4, z0[2] - .5 + (i % 2)), .45, HEMPD);
      // the head is a knot, and it has a frayed beard; the hat shades all of it
      bone("head", "body", v(0, 65, 0));
      braid(v(0, 63, 0), v(0, 68, .4), 2.6, 3, .7, 3, HEMPD, HEMP); knot(0, 71.6, .6, 4.5, 2.7, 12, HEMP, HEMPD);
      for (int i = 0; i < 11; i++) { double a = Math.PI * (i / 10.0), x = Math.cos(a) * 3.6, l = 5.5 + 3.5 * Math.sin(a) + 1.4 * hash(i, 3, 9); limb(v(x, 68.6, 3.6 + Math.sin(a) * 1.2), v(x * .8, 68.6 - l, 5.2 + Math.sin(a) * 1.4), .75, i % 3 == 0 ? HEMPD : i % 3 == 1 ? HEMP : LINENW); }
      bone("hat", "head", v(0, 75, 0));
      turned(0, 0, new double[][] {{15, 74.6}, {10.5, 76.4}, {5.4, 78.4}, {1, 82.4}}, 16, .8, STRAW, STRAW, STRAWD); ring(v(0, 74.5, 0), v(0, 1, 0), 15, .8, 1.1, 20, STRAWD, 0); ring(v(0, 78.6, 0), v(0, 1, 0), 5.4, .7, 1.5, 12, CORAL, 0); disc(v(0, 82.4, 0), v(0, 1, 0), 1.3, 1, 4, TAR);
      for (int s = -1; s <= 1; s += 2) limb(v(s * 6, 75.6, 0), v(s * 3, 66.6, 2.4), .5, CORAL);
      for (int s = -1; s <= 1; s += 2) { String k = s < 0 ? "R" : "L";
         bone("arm" + k, "body", v(s * 9, 62, -.4)); knot(s * 9, 62, -.4, 2.9, 1.8, 8, HEMPD, HEMP);
         braid(v(s * 9, 62, -.4), v(s * 9, 46, -.4), 2.5, 3, 1.2, 6, HEMP, HEMPD, HEMP); ring(v(s * 9, 55, -.4), v(0, 1, .1), 2.9, .7, 2.4, 7, INDIGO, 0);
         bone("fore" + k, "arm" + k, v(s * 9, 46, -.4));
         braid(v(s * 9, 46.6, -.4), v(s * 9, 31, -.4), 2.2, 3, 1.3, 6, HEMP, HEMPD, HEMP); for (int i = 0; i < 3; i++) ring(v(s * 9, 33.6 + i * 1.9, -.4), v(.1, 1, .1), 2.4, .6, 1.5, 7, i == 1 ? MARI : LINENW, 0);
         bone("hand" + k, "fore" + k, v(s * 9, 30.4, -.4));
         box(s * 9 - 1.7, 26.8, -1.9, s * 9 + 1.7, 30.8, 1.1, HEMP); for (int i = 0; i < 4; i++) { limb(v(s * 9 - 1.3 + i * .9, 27, 1), v(s * 9 - 1.3 + i * .9, 25.6, 2.4), .85, HEMPD); limb(v(s * 9 - 1.3 + i * .9, 25.6, 2.4), v(s * 9 - 1.3 + i * .9, 27.6, 3.4), .8, HEMP); }
      }
      // the pole: as long as he is tall and half again, a hook of steel at each end and a plumb stone under it
      bone("pole", "body", v(0, 46, 12));
      limb(v(-22, 46, 12), v(22, 46, 12), 2, WOODC); for (int s = -1; s <= 1; s += 2) {
         limb(v(s * 21, 46, 12), v(s * 42, 45, 12), 1.7, WOODC); limb(v(s * 41, 45.1, 12), v(s * 60, 42.4, 12), 1.4, WOODC); for (int i = 0; i < 4; i++) ring(v(s * (7 + i * 1.5), 46, 12), v(1, 0, 0), 1.3, .5, 1.1, 6, i % 2 == 0 ? CORAL : INDIGO, 0); ring(v(s * 41.5, 45, 12), v(1, 0, 0), 1.2, .7, 2.6, 6, IRONC, 0); ring(v(s * 58, 42.7, 12), v(1, 0, 0), 1.1, .7, 3, 6, IRONC, 0);
         double[][] h = {v(s * 59, 42.6, 12), v(s * 65, 43, 12), v(s * 69.5, 40, 12), v(s * 70.4, 35, 12), v(s * 67.6, 31.4, 12)}; for (int i = 0; i < 4; i++) bar(h[i], h[i + 1], v(0, 0, 1), .7, 2.9 - i * .55, BLADE);
         bone("plumb" + (s < 0 ? "R" : "L"), "pole", v(s * 54, 43.2, 12)); limb(v(s * 54, 43, 12), v(s * 54, 32, 12), .5, TAR); turned(s * 54, 12, new double[][] {{.6, 32.4}, {2.4, 30}, {2.6, 26.4}, {.3, 22.6}}, 7, 1, STONEW, STONEW2); ring(v(s * 54, 29, 12), v(0, 1, 0), 2.7, .5, .7, 7, HEMP, 0);
         bar(v(s * 50, 43.6, 12), v(s * 49, 35, 11), v(0, 0, 1), 2.2, .4, MARI); bar(v(s * 49, 35, 11), v(s * 47.6, 28, 9.4), v(0, 0, 1), 1.8, .4, MARI);
         bone("pole", "body", null); }
      bone("root", "", null);
   }

   // ================================================================ the Washing: clothes somebody pegged out, and never came back for
   void washing(int kind) {
      Mat shirt = kind == 0 ? LINENW : kind == 1 ? MARI : CORAL, cuff = kind == 0 ? SKYC : kind == 1 ? LINENW : INDIGO, legs = kind == 0 ? INDIGO : kind == 1 ? CORAL : LINENW;
      bone("body", "root", v(0, 26, 0));
      // the line it hung on is still in its shoulders
      bone("line", "body", v(0, 34, 0)); double[] q0 = null; for (int i = -6; i <= 6; i++) { double[] q = v(i * 2.7, 34.6 - i * i * .02 + (Math.abs(i) > 4 ? -(Math.abs(i) - 4) * 2.2 : 0), Math.abs(i) > 4 ? -(Math.abs(i) - 4) * 1.4 : 0); if (q0 != null) limb(q0, q, .6, HEMPD); q0 = q; }
      for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 2; i++) box(s * (3 + i * 3.4) - .5, 32.4, -.8, s * (3 + i * 3.4) + .5, 36.4, .8, WOODC);
      bone("body", "root", null);
      for (int f = -1; f <= 1; f += 2) for (int i = -1; i <= 1; i++) bar(v(i * 3.4, 33.6 - Math.abs(i) * .4, f * 1.3), v(i * 3.7, 24, f * 2.1), v(1, 0, 0), 3.7, .6, shirt);
      for (int s = -1; s <= 1; s += 2) { bar(v(s * 5.2, 33, 0), v(s * 5.6, 24, 0), v(0, 0, 1), 3.4, .6, shirt); bar(v(s * 1.4, 34, 1.8), v(s * .5, 28, 2.6), v(1, 0, 0), 1.8, .5, cuff); }
      box(-2.4, 31.4, -1.2, 2.4, 33.9, 1.3, DARKIN); for (int i = 0; i < 3; i++) box(-.5, 24.6 + i * 2.2, 2.3, .4, 25.5 + i * 2.2, 2.8, WOODD);
      bone("hem", "body", v(0, 24.4, 0)); for (int f = -1; f <= 1; f += 2) for (int i = -1; i <= 1; i++) { bar(v(i * 3.7, 24.6, f * 2.1), v(i * 4.1, 17 + (i + f + 2) % 3 * .8, f * 2.9), v(1, 0, 0), 4, .6, shirt); } for (int s = -1; s <= 1; s += 2) bar(v(s * 5.6, 24.4, 0), v(s * 6.1, 17.6, 0), v(0, 0, 1), 5, .6, shirt);
      for (int s = -1; s <= 1; s += 2) { String k = s < 0 ? "R" : "L";
         bone("arm" + k, "body", v(s * 6, 32.4, 0)); for (int f = -1; f <= 1; f += 2) bar(v(s * 6, 32.4, f), v(s * 7.4, 23.6, f * 1.2), v(1, 0, 0), 3.6, .6, shirt); bar(v(s * 7.6, 32, 0), v(s * 9, 23.6, 0), v(0, 0, 1), 2.4, .6, shirt);
         bone("fore" + k, "arm" + k, v(s * 7.5, 24, 0)); for (int f = -1; f <= 1; f += 2) bar(v(s * 7.4, 24.2, f * 1.1), v(s * 7.6, 14.6, f * 1.5), v(1, 0, 0), 3.8, .6, shirt); for (int f = -1; f <= 1; f += 2) { bar(v(s * 7.5 + f * 1.8, 24, 0), v(s * 7.6 + f * 2, 14.6, 0), v(0, 0, 1), 2.8, .6, shirt); bar(v(s * 7.6, 15.4, f * 1.8), v(s * 7.6, 13, f * 1.9), v(1, 0, 0), 4.6, .7, cuff); }
         bone("leg" + k, "hem", v(s * 2.4, 19, 0)); for (int f = -1; f <= 1; f += 2) bar(v(s * 2.4, 21, f * 1.3), v(s * 2.8, 10.4, f * 1.6), v(1, 0, 0), 4.2, .6, legs); for (int f = -1; f <= 1; f += 2) bar(v(s * 2.4 + f * 2, 21, 0), v(s * 2.8 + f * 2.1, 10.4, 0), v(0, 0, 1), 2.8, .6, legs);
         bone("shin" + k, "leg" + k, v(s * 2.8, 10.6, 0)); for (int f = -1; f <= 1; f += 2) { bar(v(s * 2.8, 11, f * 1.5), v(s * 3.1, 1.6 + s * .6, f * 2), v(1, 0, 0), 4.4, .6, legs); bar(v(s * 2.8 + f * 2.1, 11, 0), v(s * 3.1 + f * 2.2, 1.6 + s * .6, 0), v(0, 0, 1), 3.4, .6, legs); } if (hash(kind, s, 5) > .4) box(s * 2.8 - 1.4, 4, 1.7, s * 2.8 + 1.4, 7, 2.5, cuff);
      }
      bone("root", "", null);
   }

   // ================================================================ the Rigger: a pulley for a head
   void rigger() {
      bone("hips", "root", v(0, 15, 0)); braid(v(-2, 15.4, 0), v(2, 15.4, 0), 2.2, 2, .5, 3, HEMP, HEMPD); ring(v(0, 16.4, 0), v(0, 1, 0), 2.9, .8, 1.6, 8, TAR, 0); bar(v(0, 16.4, 2.4), v(0, 9.6, 3.2), v(1, 0, 0), 5, .6, CORAL); bar(v(0, 9.7, 3.3), v(0, 8.8, 3.3), v(1, 0, 0), 5.2, .7, LINENW);
      for (int s = -1; s <= 1; s += 2) { String k = s < 0 ? "R" : "L";
         bone("leg" + k, "hips", v(s * 2, 15, 0)); braid(v(s * 2, 15, 0), v(s * 2, 8, 0), 1.6, 3, .8, 3, HEMP, HEMPD); bone("shin" + k, "leg" + k, v(s * 2, 8, 0)); braid(v(s * 2, 8.4, 0), v(s * 2, 1.4, 0), 1.4, 3, .8, 3, HEMP, HEMPD); knot(s * 2, 8, 0, 1.3, .9, 6, HEMPD, HEMP); bar(v(s * 2, .8, -1.4), v(s * 2, .8, 3), v(1, 0, 0), 2.2, 1.4, WOODD); }
      bone("body", "hips", v(0, 17, 0)); braid(v(0, 16, 0), v(0, 27, .6), 3, 3, .9, 4, HEMP, HEMPD, HEMP); bar(v(0, 18, 1.8), v(0, 26, 2.4), v(1, 0, 0), 5, .8, INDIGO); for (int s = -1; s <= 1; s += 2) bar(v(s * 2, 18, 2.4), v(s * 2.4, 27, -1), v(0, 0, 1), 1, .7, TAR); braid(v(-4, 26.4, .4), v(4, 26.4, .4), 1.8, 3, .6, 3, HEMP, HEMPD);
      // a drum of rope on its back
      bone("drum", "body", v(0, 22, -4.4)); for (int s = -1; s <= 1; s += 2) disc(v(s * 4, 22, -4.6), v(1, 0, 0), 4.2, .8, 6, WOODC); for (int i = -3; i <= 3; i++) ring(v(i * .95, 22, -4.6), v(1, 0, 0), 3 - Math.abs(i % 2) * .2, .9, 1, 10, i % 2 == 0 ? HEMP : HEMPD, 0);
      bone("head", "body", v(0, 28, .6)); limb(v(0, 27, .6), v(0, 30, .8), 1.4, IRONC);
      for (int s = -1; s <= 1; s += 2) { bar(v(s * 2.2, 29.4, .8), v(s * 2.2, 40, .8), v(0, 0, 1), 7.4, 1.1, WOODC); bar(v(s * 2.6, 30.4, .8), v(s * 2.6, 39, .8), v(0, 0, 1), 2, .9, IRONC); disc(v(s * 2.9, 35, .8), v(1, 0, 0), 1.3, .8, 4, IRONC); }
      bone("wheel", "head", v(0, 35, .8)); disc(v(0, 35, .8), v(1, 0, 0), 4.1, 1.2, 7, STRAW); for (int s = -1; s <= 1; s += 2) ring(v(s * .9, 35, .8), v(1, 0, 0), 4.3, .7, .7, 12, WOODD, 0); limb(v(0, 33, .8), v(0, 37, .8), 1.9, DARKIN);
      bone("head", "body", null); ring(v(0, 41.6, .8), v(0, 0, 1), 1.7, .8, .8, 8, IRONC, 0);
      for (int s = -1; s <= 1; s += 2) { String k = s < 0 ? "R" : "L";
         bone("arm" + k, "body", v(s * 4.6, 26.2, .4)); knot(s * 4.6, 26.2, .4, 1.5, 1, 6, HEMPD, HEMP); braid(v(s * 4.6, 26, .4), v(s * 4.6, 17, .4), 1.5, 3, .9, 4, HEMP, HEMPD); bone("fore" + k, "arm" + k, v(s * 4.6, 17, .4)); braid(v(s * 4.6, 17.4, .4), v(s * 4.6, 8, .4), 1.4, 3, .9, 4, HEMP, HEMPD); ring(v(s * 4.6, 9, .4), v(0, 1, 0), 1.6, .6, 2, 7, IRONC, 0);
         bone("hook" + k, "fore" + k, v(s * 4.6, 8, .4)); double[][] h = {v(s * 4.6, 8.4, .4), v(s * 4.6, 4.4, -.6), v(s * 4.6, 1.8, 1), v(s * 4.6, 2, 3.6), v(s * 4.6, 4.6, 4.8)}; for (int i = 0; i < 4; i++) limb(h[i], h[i + 1], 1.2 - i * .16, i > 1 ? BLADE : IRONC); }
      bone("root", "", null);
   }

   // ================================================================ the Ballast: what held a house up
   void ballast() {
      bone("body", "root", v(0, 16, 0));
      double[][] st = {{0, 20, 0, 9}, {-6.4, 15, 2, 7}, {6.6, 15.6, 1, 7.2}, {0, 13, 6, 7}, {.6, 13.4, -6, 7}, {-5.4, 25, -1, 7}, {5.2, 26, .6, 6.8}, {0, 28, 3.4, 6}, {0, 29, -3, 6}, {-3, 20, 7.6, 5}, {4, 21, 7, 5}};
      for (int i = 0; i < st.length; i++) { double[] o = st[i]; double r = o[3] / 2, a = hash(i, 2, 3) * 3, b = hash(i, 4, 3) - .5; double[] n = norm(v(Math.cos(a), b, Math.sin(a))); bar(v(o[0], o[1] - r, o[2]), v(o[0] + b * 1.4, o[1] + r, o[2] + b), n, r * 2, r * 1.8, i % 3 == 1 ? STONEW2 : STONEW); bar(v(o[0] - r * .7, o[1], o[2]), v(o[0] + r * .7, o[1] + b, o[2]), v(n[2], 0, -n[0]), r * 1.7, r * 1.7, i % 3 == 2 ? STONEW2 : STONEW); }
      // the net it hangs in
      for (int k = 0; k < 10; k++) for (int i = 0; i < 4; i++) { double[][] p = {{7, 8.6}, {11.4, 13.4}, {11.2, 21}, {8, 28.6}, {2.4, 34.4}}; for (int s = -1; s <= 1; s += 2) { double a = Math.PI * 2 * (k + s * i * .5) / 10, b = Math.PI * 2 * (k + s * (i + 1) * .5) / 10; limb(v(Math.cos(a) * p[i][0], p[i][1], Math.sin(a) * p[i][0]), v(Math.cos(b) * p[i + 1][0], p[i + 1][1], Math.sin(b) * p[i + 1][0]), .95, s < 0 ? HEMP : HEMPD); } }
      bone("head", "body", v(0, 34, 0)); knot(0, 35.6, 0, 2.6, 1.7, 8, HEMP, HEMPD); ring(v(0, 40.4, 0), v(0, 0, 1), 2.8, 1.2, 1.3, 10, IRONC, 0); braid(v(0, 42.6, 0), v(1.4, 49, -1.4), 1.4, 3, .8, 3, HEMP, HEMPD); for (int i = 0; i < 5; i++) limb(v(1.4, 48.6, -1.4), v(-.4 + i * .9, 52 - i % 2, -3 + i % 3), .45, HEMPD);
      for (int s = -1; s <= 1; s += 2) { String k = s < 0 ? "R" : "L";
         bone("leg" + k, "root", v(s * 5, 10, 0)); turned(s * 5, 0, new double[][] {{3.6, 11}, {2.7, 6}, {3.2, 2.4}, {4.2, 0}}, 8, 1.4, WOODD); disc(v(s * 5, .5, 0), v(0, 1, 0), 3.9, 1, 5, WOODD); ring(v(s * 5, 5, 0), v(0, 1, 0), 3.1, .8, 1.4, 9, HEMP, 0);
         bone("arm" + k, "body", v(s * 11, 26, 0)); disc(v(s * 11, 26, 0), v(1, 0, 0), 2.8, 2.6, 5, WOODC); braid(v(s * 11.6, 26, 0), v(s * 12.4, 17, .6), 2.2, 3, .8, 3, HEMP, HEMPD);
         bone("weight" + k, "arm" + k, v(s * 12.4, 17, .6)); ring(v(s * 12.4, 16, .6), v(0, 0, 1), 1.7, .9, 1, 8, IRONC, 0); turned(s * 12.4, .6, new double[][] {{1.2, 14.6}, {4.4, 12.4}, {4.8, 6}, {3.4, 3.4}, {.4, 2.6}}, 8, 1.8, IRONC); ring(v(s * 12.4, 9.4, .6), v(0, 1, 0), 4.9, .7, 1.4, 10, CORAL, 0); }
      bone("root", "", null);
   }


   void hut(int seed, double w, double d, double h, double rope) {
      Mat wall = seed % 3 == 0 ? PLASTER : seed % 3 == 1 ? ADOBE : WOODC, roof = seed % 2 == 0 ? TILER : STRAW, cloth = seed % 4 == 0 ? MARI : seed % 4 == 1 ? CORAL : seed % 4 == 2 ? SKYC : INDIGO;
      double x = w / 2, z = d / 2;
      box(-x - .9, -.3, -z - .9, x + .9, 0, z + 1.5, WOODC); for (int i = 0; i < 4; i++) { double q = -x - .5 + i * (w + 1) / 3; box(q - .13, -.62, -z - 1, q + .13, -.3, z + 1.6, WOODD); }
      box(-x, 0, -z, x, h, z, wall); for (int s = -1; s <= 1; s += 2) for (int t = -1; t <= 1; t += 2) box(s * x - .16, 0, t * z - .16, s * x + .16, h, t * z + .16, WOODD); box(-x - .1, h * .52, -z - .1, x + .1, h * .52 + .16, z + .1, WOODD);
      // roof in three courses, each a little over the last
      for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 3; i++) { double a = i / 3.0, b = (i + 1.25) / 3.0; bar(v(0, h + 1.7 - a * 1.9, s * (a * (z + 1))), v(0, h + 1.7 - Math.min(1.06, b) * 1.9, s * (Math.min(1.06, b) * (z + 1))), v(1, 0, 0), w + 1.5 - i * .12, .16, roof); }
      limb(v(-x - .9, h + 1.78, 0), v(x + .9, h + 1.78, 0), .3, WOODD); for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 3; i++) { double q = z * (1 - i / 3.0) - .2, y = h + i * .55; box(s * x - .1, y, -q, s * x + .1, y + .57, q, wall); }
      // door, windows with shutters, awning, pots, washing
      box(-.5, 0, z, .5, 1.9, z + .1, DOORB); box(-.62, 1.9, z, .62, 2.06, z + .16, WOODD); box(.28, .9, z + .1, .4, 1.02, z + .17, IRONC);
      for (int s = -1; s <= 1; s += 2) if (w > 3.4) { double q = s * (x - .85); box(q - .36, 1.1, z, q + .36, 1.95, z + .05, DARKIN); box(q - .72, 1.05, z + .02, q - .38, 2, z + .12, DOORB); box(q + .38, 1.05, z + .02, q + .72, 2, z + .12, DOORB); box(q - .5, .84, z, q + .5, 1.04, z + .34, WOODC); for (int i = 0; i < 4; i++) box(q - .45 + i * .24, 1.04, z + .08, q - .27 + i * .24, 1.2 + .14 * hash(i, seed, s + 3), z + .28, i % 2 == 0 ? LEAFG : CORAL); }
      for (int s = -1; s <= 1; s += 2) { box(s * x, 1.1, -.4, s * (x + .05), 1.95, .4, DARKIN); box(s * x, 1, -.52, s * (x + .12), 1.1, .52, WOODD); }
      for (int i = 0; i < 6; i++) bar(v(-1.25 + i * .5, 2.6, z), v(-1.25 + i * .5, 2.1, z + 1.25), v(1, 0, 0), .49, .06, i % 2 == 0 ? cloth : LINENW);
      for (int s = -1; s <= 1; s += 2) { box(s * (x + .7) - .07, 0, z + 1.2, s * (x + .7) + .07, 1.05, z + 1.34, WOODD); limb(v(s * (x + .7), 1, z + 1.27), v(s * .7, .95, z + 1.27), .08, HEMP); turned(s * (x + .2), z + .9, new double[][] {{.14, 0}, {.26, .42}}, 6, .06, TILER); box(s * (x + .2) - .24, .4, z + .66, s * (x + .2) + .24, .85, z + 1.14, LEAFG); }
      // four ropes to one knot
      for (int s = -1; s <= 1; s += 2) for (int t = -1; t <= 1; t += 2) limb(v(s * (x + .8), -.3, t * (z + .85)), v(0, rope, 0), .13, HEMP);
      ring(v(0, rope, 0), v(1, 0, 0), .34, .16, .16, 8, IRONC, 0); ring(v(0, rope - .5, 0), v(0, 1, 0), .24, .2, .5, 7, HEMPD, 0);
   }

   /** Things on a line between two points. */
   void washline(double[] a, double[] b, double sag, int n, int seed) {
      tube(a, b, sag, .07, HEMP); double[] d = norm(sub(b, a)); Mat[] m = {LINENW, CORAL, SKYC, MARI, LINENW, INDIGO};
      for (int i = 0; i < n; i++) { double t = (i + .6) / (n + .2); double[] p = mix(a, b, t); p[1] -= sag * 4 * t * (1 - t); double l = .8 + .9 * hash(i, seed, 3), wd = .55 + .6 * hash(i, seed, 8), blow = .25 + .3 * hash(i, seed, 5); Mat k = m[(int) (hash(i, seed, 12) * 6)]; double[] q = v(p[0] - d[2] * blow, p[1] - l * .55, p[2] + d[0] * blow), r = v(p[0] - d[2] * blow * 2.4, p[1] - l, p[2] + d[0] * blow * 2.4); bar(p, q, d, wd, .05, k); bar(q, r, d, wd * 1.06, .05, k); }
   }

}
