package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/** The staff of the Night Train, carved: the Clipper, the Porter, the Signalman and the Conductor. Feet at 0, faces to +z, sixteen units to a block. */
final class GateC8Bodies {
   static final Mat NAVY = mat(Sculpt.CLOTH, 0, .08, 0x1d2740, 0x182138, 0x232e4a), NAVYD = mat(Sculpt.CLOTH, 0, .06, 0x131a2c, 0x0f1524, 0x182035), TROUSER = mat(Sculpt.CLOTH, 0, .05, 0x16181f, 0x111319, 0x1c1f27), PIPING = mat(Sculpt.CLOTH, 0, .06, 0x8c1f28, 0x7b1a22, 0x9c2831),
      BRASS = mat(Sculpt.METAL, .12, .9, 0xc99a45, 0xb68a3b, 0xdcae58), BRASSD = mat(Sculpt.METAL, 0, .5, 0x7a5c2c, 0x6a4f25, 0x8a6934), STEEL = mat(Sculpt.METAL, .05, 1, 0xa4aab2, 0x949aa3, 0xb6bcc4), IRON = mat(Sculpt.METAL, 0, .4, 0x3a3d44, 0x32353b, 0x44474f),
      ENAMEL = mat(Sculpt.TILE, .16, .7, 0xe9e6dc, 0xe2dfd4, 0xf0ede4), SCRATCH = mat(Sculpt.CLOTH, 0, .1, 0x4a4440, 0x3d3835, 0x57504b), INK = mat(Sculpt.CLOTH, 0, .5, 0x111118, 0x0c0c12), GLOVE = mat(Sculpt.CLOTH, .04, .05, 0xd9d5cb, 0xcbc7bd, 0xe5e2d9), SHOE = mat(Sculpt.CLOTH, 0, .8, 0x15151a, 0x101014, 0x1c1c22),
      ASH = mat(Sculpt.PLANK, 0, .1, 0x9a7a4c, 0x8a6c42, 0xab8a58), LAMPA = mat(Sculpt.GLOW, 6, 0, 0xffbe5c), LAMPR = mat(Sculpt.GLOW, 6, 0, 0xff3428), LAMPG = mat(Sculpt.GLOW, 5, 0, 0x54e08a), LENS = mat(Sculpt.CLOTH, 0, .7, 0x3a1614, 0x31110f), LENSG = mat(Sculpt.CLOTH, 0, .7, 0x14301f, 0x102819),
      GREEN = mat(Sculpt.CLOTH, 0, .06, 0x2c4238, 0x25392f, 0x344c41), GREEND = mat(Sculpt.CLOTH, 0, .05, 0x1e2f27, 0x192821, 0x24372e), SKIN = mat(Sculpt.CLOTH, 0, .1, 0x8d8780, 0x7f7a73, 0x9b958d), TRUNK = mat(Sculpt.PLANK, 0, .1, 0x6d4326, 0x5e3a20, 0x7c4e2d), STRAP = mat(Sculpt.CLOTH, 0, .15, 0x2f2118, 0x281c14, 0x37281d),
      CASE = mat(Sculpt.CLOTH, 0, .15, 0x7a2f2c, 0x6b2826, 0x893834), HATBOX = mat(Sculpt.CLOTH, 0, .05, 0xb9a98a, 0xa99a7c, 0xc8b998), WICKER = mat(Sculpt.PLANK, 0, .05, 0xa6854f, 0x947645, 0xb7955c), PAPER = mat(Sculpt.CLOTH, .05, .04, 0xe7d9b0, 0xdacca3, 0xf1e5c0),
      POST = mat(Sculpt.PLANK, 0, .05, 0x5a4a3c, 0x4d3f33, 0x665445), SIGNAL = mat(Sculpt.CLOTH, 0, .3, 0xb4261f, 0xa3211a, 0xc42e27);

   private GateC8Bodies() {
   }

   static boolean carve(String name, SculptProps s) {
      switch (name) {
         case "clipper" -> clipper(s);
         case "porter" -> porter(s);
         case "signalman" -> signalman(s);
         case "conductor" -> conductor(s);
         default -> {
            return false;
         }
      }
      return true;
   }

   private static String side(int d) {
      return d > 0 ? "L" : "R";
   }

   // ---------------------------------------------------------------- the Conductor

   /** Very tall, very thin, in a long blue coat. Where a face would be is the enamel plate of a station, and the name on it has been scratched out. */
   static void conductor(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("hips", "root", v(0, 38, 0));
      for (int d = -1; d <= 1; d += 2) {
         String q = side(d);
         s.bone("leg" + q, "hips", v(d * 3.4, 38, 0));
         s.limb(v(d * 3.4, 39, 0), v(d * 3.9, 20, .8), 5, TROUSER);
         s.box(d * 6 - .5, 20, -.6, d * 6 + .5, 38, 1.8, PIPING);
         s.bone("shin" + q, "leg" + q, v(d * 3.9, 20, .8));
         s.limb(v(d * 3.9, 21, .8), v(d * 4.2, 3, -.4), 4.2, TROUSER);
         s.box(d * 6 - .4, 4, -1.2, d * 6 + .4, 20, 1, PIPING);
         s.box(d * 4.2 - 2.5, 0, -3.4, d * 4.2 + 2.5, 3.4, 3.4, SHOE);
         s.box(d * 4.2 - 2.1, 0, 3, d * 4.2 + 2.1, 2.2, 7.4, SHOE);
      }
      // the coat: a long trunk, two rows of buttons, skirts before and two long tails behind
      s.bone("body", "hips", v(0, 39, 0));
      s.box(-7, 38, -4.4, 7, 63, 4.4, NAVY);
      s.box(-7.7, 52, -4.8, 7.7, 63.6, 4.7, NAVY);
      s.box(-6.4, 63, -3.8, 6.4, 65.4, 3.6, NAVYD);
      s.box(-7.5, 43, -4.9, 7.5, 45.6, 4.9, STRAP);
      s.box(-1.7, 42.6, 4.7, 1.7, 46, 5.7, BRASS);
      s.bar(v(-3.2, 62.6, 4.9), v(-1.6, 46, 5), v(1, 0, 0), .8, .6, PIPING);
      s.bar(v(3.2, 62.6, 4.9), v(1.6, 46, 5), v(1, 0, 0), .8, .6, PIPING);
      for (int i = 0; i < 5; i++) {
         for (int d = -1; d <= 1; d += 2) {
            double x = d * (4.6 - i * .22), y = 60.4 - i * 3.3;
            s.box(x - .85, y - .85, 4.5, x + .85, y + .85, 5.7, BRASS);
         }
      }
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 8.6 - 3, 62.8, -3.4, d * 8.6 + 3, 64.4, 3.4, BRASSD);
         for (int i = 0; i < 5; i++) {
            s.box(d * 11 - .5, 60.4, -3 + i * 1.3, d * 11 + .5, 63, -2.1 + i * 1.3, BRASS);
         }
         s.box(d * 4.8 - 2.2, 40.6, 4.5, d * 4.8 + 2.2, 42.4, 5.2, NAVYD);
      }
      // his chain, and the punch at his belt
      for (int i = 0; i < 6; i++) {
         double a = i / 6.0, b = (i + 1) / 6.0;
         s.limb(v(6 - 10 * a, 50 - 5 * Math.sin(Math.PI * a), 5.2), v(6 - 10 * b, 50 - 5 * Math.sin(Math.PI * b), 5.2), .55, BRASS);
      }
      for (int d = -1; d <= 1; d += 2) {
         String q = side(d);
         s.bone("skirt" + q, "body", v(d * 3.6, 42, 3.4));
         s.bar(v(d * 3.7, 42.6, 3.6), v(d * 5, 29, 6), v(1, 0, 0), 6.6, 1.2, NAVY);
         s.bar(v(d * 7, 42.6, 0), v(d * 8.4, 28, .4), v(0, 0, 1), 7, 1.2, NAVYD);
         s.bone("tail" + q, "body", v(d * 3.6, 43, -4));
         s.bar(v(d * 3.6, 43.4, -4.2), v(d * 4.2, 26, -6.2), v(1, 0, 0), 7, 1.2, NAVY);
         s.bone("tip" + q, "tail" + q, v(d * 4.2, 26, -6.2));
         s.bar(v(d * 4.2, 26.6, -6.2), v(d * 5, 8, -8.4), v(1, 0, 0), 6.6, 1, NAVY);
         s.bar(v(d * 4.9, 11, -7.4), v(d * 5, 7.4, -7.9), v(1, 0, 0), 6.8, .8, PIPING);
      }
      // the collar, and a scarf that the wind has
      s.bone("neck", "body", v(0, 64, 0));
      s.limb(v(0, 64, -.4), v(0, 69, .6), 4.6, NAVYD);
      s.box(-4.8, 64.4, -4, 4.8, 67.6, 3.9, PIPING);
      s.box(-5.2, 65.4, -3.6, 5.2, 66.8, 4.4, PIPING);
      double[] at = v(-2.6, 66, -4);
      String above = "neck";
      for (int i = 0; i < 5; i++) {
         double[] to = v(-3 - i * .5, 64.4 - i * 1.6, -11 - i * 7);
         s.bone("scarf" + i, above, at);
         s.bar(at, to, v(0, 1, 0), 5 - i * .2, .9, PIPING);
         if (i == 4) {
            for (int f = -1; f <= 1; f++) {
               s.limb(v(to[0], to[1] + f * 1.7, to[2] + .4), v(to[0], to[1] + f * 2, to[2] - 3), .6, BRASSD);
            }
         }
         above = "scarf" + i;
         at = to;
      }
      // the plate: white enamel with a black rim, two bolts, and what is left of a name
      s.bone("head", "neck", v(0, 69, .6));
      s.box(-3.6, 68.6, -4.4, 3.6, 80, 2.6, INK);
      s.disc(v(0, 74, 3.1), v(0, 0, 1), 6.5, 1.4, 9, INK);
      s.disc(v(0, 74, 3.9), v(0, 0, 1), 5.7, 1.2, 9, ENAMEL);
      for (int r = 0; r < 2; r++) {
         for (int i = 0; i < 7; i++) {
            double x = -3.9 + i * 1.2 + r * .3, y = 75.4 - r * 2.7 + 1.1 * (hash(i, r, 5) - .5);
            s.bar(v(x - .5, y - 1, 4.6), v(x + .9 * hash(i, r, 6), y + 1, 4.6), v(0, 0, 1), .3, .5, SCRATCH);
         }
      }
      s.bar(v(-4.8, 73, 4.7), v(4.6, 76, 4.7), v(0, 0, 1), .4, .5, SCRATCH);
      s.bar(v(-4.6, 75.6, 4.7), v(4.9, 72, 4.7), v(0, 0, 1), .4, .5, SCRATCH);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 4.9 - .4, 73.6, 4.3, d * 4.9 + .4, 74.4, 5, BRASSD);
      }
      // the cap
      s.bone("cap", "head", v(0, 79, 0));
      s.box(-6, 78.4, -6, 6, 81.6, 4.6, NAVYD);
      s.box(-6.2, 79, -6.2, 6.2, 80.4, 4.9, PIPING);
      s.disc(v(0, 82.4, -.6), v(0, 1, .06), 7.8, 1.7, 8, NAVY);
      s.bar(v(0, 79, 4), v(0, 77.4, 9), v(1, 0, 0), 11, .8, SHOE);
      s.disc(v(0, 81.8, 5), v(0, 0, 1), 1.7, .8, 6, BRASS);
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 1.4, 81.8, 5), v(d * 4.8, 82.8, 4.4), v(0, 0, 1), 1.2, .5, BRASS);
      }
      for (int d = -1; d <= 1; d += 2) {
         String q = side(d);
         double[] sh = v(d * 9, 61.6, 0), el = v(d * 11.8, 47.6, -.6), ha = v(d * 11.4, 36, 6.4);
         s.bone("arm" + q, "body", sh);
         s.limb(sh, el, 5, NAVY);
         s.bone("fore" + q, "arm" + q, el);
         s.limb(el, mix(el, ha, .82), 4.2, NAVY);
         s.limb(mix(el, ha, .62), mix(el, ha, .84), 5, NAVYD);
         s.limb(mix(el, ha, .72), mix(el, ha, .76), 5.4, BRASS);
         s.bone("hand" + q, "fore" + q, mix(el, ha, .86));
         s.limb(mix(el, ha, .8), ha, 3.4, GLOVE);
         for (int i = 0; i < 4; i++) {
            double x = ha[0] - 1.8 + i * 1.2;
            s.limb(v(x, ha[1] + .4, ha[2] + .4), v(x - d * .4, ha[1] - 3.4, ha[2] + 1.8), .95, GLOVE);
         }
         s.limb(v(ha[0] - d * 2, ha[1] + 1, ha[2] - .2), v(ha[0] - d * 3, ha[1] - 1.6, ha[2] + 2), 1, GLOVE);
      }
      // the shunter's pole: ash, a brass collar, an iron hook, and a lamp under it. It is drawn upright through the right hand
      double px = -11.4, pz = 7.4;
      s.bone("pole", "handR", v(px, 35, pz));
      s.limb(v(px, 1, pz), v(px, 86, pz), 1.7, ASH);
      s.limb(v(px, 0, pz), v(px, 4, pz), 2.4, BRASSD);
      s.limb(v(px, 31, pz), v(px, 39, pz), 2.1, STRAP);
      s.limb(v(px, 80, pz), v(px, 87.6, pz), 2.9, BRASS);
      double[] last = v(px, 87, pz);
      for (int i = 1; i <= 9; i++) {
         double a = Math.PI * (-.05 + 1.35 * i / 9), r = 4.6;
         double[] p = v(px, 90 + r * Math.sin(a) * 1.25, pz + r - r * Math.cos(a));
         s.limb(last, p, 2.3 - i * .1, IRON);
         last = p;
      }
      s.shard(last, v(px, last[1] - 2.4, last[2] - 2.6), 1.6, STEEL);
      s.bone("lamp", "pole", v(px, 80, pz + 2));
      s.limb(v(px, 80, pz + 1), v(px, 79, pz + 5), .7, IRON);
      s.limb(v(px, 79, pz + 5), v(px, 77, pz + 5), .5, IRON);
      s.box(px - 1.9, 71.4, pz + 3.1, px + 1.9, 72.6, pz + 6.9, IRON);
      s.box(px - 1.9, 76.2, pz + 3.1, px + 1.9, 77.4, pz + 6.9, IRON);
      s.box(px - 1.4, 72.6, pz + 3.6, px + 1.4, 76.2, pz + 6.4, LAMPA);
      // the watch in the other
      s.bone("watch", "handL", v(11.2, 33.4, 8));
      s.limb(v(11.2, 34, 8), v(11.2, 27.6, 8), .5, BRASS);
      s.disc(v(11.2, 25, 8), v(0, 0, 1), 2.8, 1.4, 7, BRASS);
      s.disc(v(11.2, 25, 8.8), v(0, 0, 1), 2.2, .5, 7, ENAMEL);
      s.limb(v(11.2, 25, 9.2), v(11.2, 26.7, 9.2), .35, INK);
      s.limb(v(11.2, 25, 9.2), v(12.3, 25.2, 9.2), .35, INK);
      // the big punch: only there when he takes a hunter with it
      s.bone("punch", "handL", v(11.4, 34, 8));
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(11.4, 34 + d * 2.2, 4), v(11.4, 34 + d * .9, 12), 1.6, STEEL);
      }
      s.limb(v(9.8, 34, 12), v(13, 34, 12), 2.6, BRASS);
      s.bone("jawU", "punch", v(11.4, 34.6, 12));
      s.bar(v(11.4, 35, 12), v(11.4, 38.4, 20), v(1, 0, 0), 4.6, 2, STEEL);
      s.bar(v(11.4, 38.4, 19.4), v(11.4, 36.6, 27), v(1, 0, 0), 4, 1.8, STEEL);
      s.limb(v(11.4, 37.4, 25), v(11.4, 34.6, 25.4), 1.8, BRASS);
      s.bone("jawD", "punch", v(11.4, 33.4, 12));
      s.bar(v(11.4, 33, 12), v(11.4, 29.6, 20), v(1, 0, 0), 4.6, 2, STEEL);
      s.bar(v(11.4, 29.6, 19.4), v(11.4, 31.6, 27), v(1, 0, 0), 4, 1.8, STEEL);
   }

   // ---------------------------------------------------------------- the Clipper

   /** A ticket punch that has got up: its handles are its hind legs, its jaws are all the face it has. */
   private static void clipper(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("body", "root", v(0, 9, -1));
      s.limb(v(-3.6, 9, 0), v(3.6, 9, 0), 5.2, BRASSD);
      for (int d = -1; d <= 1; d += 2) {
         s.disc(v(d * 3.8, 9, 0), v(1, 0, 0), 3, 1, 7, BRASS);
         s.disc(v(d * 4.3, 9, 0), v(1, 0, 0), 1.5, .8, 5, IRON);
      }
      s.box(-2.2, 6.6, -5, 2.2, 11.6, 1, STEEL);
      // a spring between the handles
      for (int i = 0; i < 5; i++) {
         s.ring(v(0, 9.2, -4 - i * 1.1), v(0, 0, 1), 1.7, .5, .5, 7, IRON, 0);
      }
      s.bone("jawU", "body", v(0, 10, 1));
      s.bar(v(0, 10.6, 0), v(0, 14.4, 7), v(1, 0, 0), 5.4, 2.6, STEEL);
      s.bar(v(0, 14.4, 6.4), v(0, 12.6, 14), v(1, 0, 0), 5, 2.2, STEEL);
      s.limb(v(0, 13, 12.4), v(0, 9.8, 12.8), 2.2, BRASS);
      s.box(-2.6, 11.4, 9, 2.6, 12.4, 11, IRON);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 2.4 - .7, 13.8, 5.4, d * 2.4 + .7, 15.6, 7.2, BRASS);
         s.box(d * 2.7 - .6, 14.2, 6.6, d * 2.7 + .6, 15.2, 7.6, LAMPA);
      }
      s.bone("jawD", "body", v(0, 8, 1));
      s.bar(v(0, 7.4, 0), v(0, 5, 7), v(1, 0, 0), 5.4, 2.4, STEEL);
      s.bar(v(0, 5, 6.4), v(0, 7, 13.6), v(1, 0, 0), 5, 2, STEEL);
      s.ring(v(0, 7.8, 12.8), v(0, 1, 0), 1.7, .7, .7, 7, BRASSD, 0);
      // a strip of tickets it has not let go of
      s.bone("strip", "jawD", v(0, 5.4, 8));
      for (int i = 0; i < 3; i++) {
         s.bar(v(1.2, 5 - i * 1.5, 8 - i * .5), v(1.2, 3.7 - i * 1.5, 7.6 - i * .5), v(1, 0, 0), 2.2, .25, PAPER);
      }
      for (int d = -1; d <= 1; d += 2) {
         String q = side(d);
         s.bone("thigh" + q, "body", v(d * 2.8, 9.4, -4));
         s.bar(v(d * 2.8, 9.2, -3.6), v(d * 5, 14.8, -9.6), v(1, 0, 0), 2, 2.4, STEEL);
         s.limb(v(d * 5, 14.8, -9.6), v(d * 5.1, 15, -9.8), 3, BRASS);
         s.bone("shank" + q, "thigh" + q, v(d * 5, 14.8, -9.6));
         s.bar(v(d * 5, 15, -9.4), v(d * 5.6, 1.2, -5.6), v(1, 0, 0), 1.6, 2, STEEL);
         s.bar(v(d * 5.6, .8, -6.6), v(d * 5.8, .6, -1.6), v(1, 0, 0), 2, 1.2, IRON);
         s.bone("claw" + q, "body", v(d * 3.4, 7.6, 1.4));
         s.limb(v(d * 3.4, 7.6, 1.4), v(d * 5.4, 4.6, 3.4), 1.1, IRON);
         s.limb(v(d * 5.4, 4.6, 3.4), v(d * 5, 0, 4.6), .9, IRON);
      }
   }

   // ---------------------------------------------------------------- the Porter

   private static void trunk(Sculpt s, double x0, double y0, double z0, double x1, double y1, double z1, Mat m) {
      s.box(x0, y0, z0, x1, y1, z1, m);
      for (double t : new double[] {.2, .8}) {
         double x = x0 + (x1 - x0) * t;
         s.box(x - .8, y0 - .3, z0 - .3, x + .8, y1 + .3, z1 + .3, STRAP);
      }
      double my = y0 + (y1 - y0) * .64;
      s.box(x0 - .15, my - .3, z0 - .15, x1 + .15, my + .3, z1 + .15, STRAP);
      for (int i = 0; i < 8; i++) {
         double x = (i & 1) == 0 ? x0 : x1, y = (i & 2) == 0 ? y0 : y1, z = (i & 4) == 0 ? z0 : z1;
         s.box(x - .8, y - .8, z - .8, x + .8, y + .8, z + .8, BRASSD);
      }
      s.box((x0 + x1) / 2 - 1, my - 1.3, z0 - .6, (x0 + x1) / 2 + 1, my + .6, z0, BRASS);
   }

   /** Bent double under other people's luggage: a trunk, a case, a hatbox, a cage with nothing in it. */
   private static void porter(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      for (int d = -1; d <= 1; d += 2) {
         String q = side(d);
         s.bone("leg" + q, "root", v(d * 4.6, 15, -2));
         s.limb(v(d * 4.6, 16, -2), v(d * 5.6, 7.6, 1.4), 5.6, GREEND);
         s.bone("shin" + q, "leg" + q, v(d * 5.6, 7.6, 1.4));
         s.limb(v(d * 5.6, 8.4, 1.4), v(d * 5.8, 1.6, -1), 4.6, GREEND);
         s.box(d * 5.8 - 2.8, 0, -3.4, d * 5.8 + 2.8, 3, 4.6, SHOE);
      }
      s.bone("body", "root", v(0, 15, -2));
      s.bar(v(0, 14, -3), v(0, 30, 5), v(1, 0, 0), 15, 10, GREEN);
      s.bar(v(0, 24, 1), v(0, 32, 6), v(1, 0, 0), 18, 9.6, GREEN);
      s.bar(v(0, 14.6, -2.2), v(0, 17.4, -.8), v(1, 0, 0), 15.8, 10.8, STRAP);
      for (int i = 0; i < 4; i++) {
         double t = i / 3.0;
         double[] p = mix(v(0, 19, 4.6), v(0, 28.4, 9.4), t);
         s.box(-1, p[1] - 1, p[2] - .6, 1, p[1] + 1, p[2] + 1.2, BRASS);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 5.4, 17.6, 4), v(d * 5.4, 34, 9), v(1, 0, 0), 2, .9, STRAP);
      }
      // the head hangs forward between the shoulders, the cap over what eyes there are
      s.bone("head", "body", v(0, 30, 8));
      s.box(-4, 25.4, 8, 4, 33, 15.4, SKIN);
      s.box(-3.4, 24.4, 11, 3.4, 27.4, 16, SKIN);
      s.bar(v(-4.6, 28.2, 15.6), v(0, 29.2, 16.4), v(0, 0, 1), 1.8, 1.8, STRAP);
      s.bar(v(4.6, 28.2, 15.6), v(0, 29.2, 16.4), v(0, 0, 1), 1.8, 1.8, STRAP);
      s.box(-4.6, 31.4, 7.4, 4.6, 35.4, 15.8, PIPING);
      s.box(-4.9, 31.2, 7.2, 4.9, 32.4, 16.2, BRASSD);
      s.bar(v(0, 32, 15), v(0, 30.4, 18.8), v(1, 0, 0), 8.4, .8, SHOE);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 1.9 - .6, 30, 15.2, d * 1.9 + .6, 31, 15.9, LAMPA);
      }
      // the load, on a wooden frame; the upper things are a part of their own
      s.bone("load", "body", v(0, 26, -4));
      s.box(-9, 19, -8, 9, 21, -3.4, TRUNK);
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 7.4, 19, -4.4), v(d * 7.4, 44, -2), v(1, 0, 0), 1.6, 1.6, TRUNK);
      }
      trunk(s, -11, 21, -16, 11, 33, -5, TRUNK);
      s.box(-9.4, 33.2, -15, 6, 38, -5.4, CASE);
      s.box(-3, 38, -10.6, 0, 39.2, -9.6, STRAP);
      s.box(-9.6, 35.4, -15.2, 6.2, 36, -5.2, BRASSD);
      s.bone("top", "load", v(0, 38, -10));
      s.disc(v(-4, 41, -10), v(0, 1, 0), 4.6, 5.6, 8, HATBOX);
      s.disc(v(-4, 43.6, -10), v(0, 1, 0), 5, 1.6, 8, PIPING);
      // the empty cage
      s.box(2, 38, -13.4, 9, 39, -6.4, WICKER);
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10, x = 5.5 + Math.cos(a) * 3, z = -9.9 + Math.sin(a) * 3;
         s.limb(v(x, 39, z), v(x, 44, z), .5, BRASS);
         s.limb(v(x, 44, z), v(5.5, 47, -9.9), .5, BRASS);
      }
      s.ring(v(5.5, 48, -9.9), v(1, 0, 0), 1, .5, .5, 6, BRASS, 0);
      // an umbrella through it all
      s.bone("load", "body", null);
      s.limb(v(-13, 30, -4), v(13, 35, -9), 1.6, INK);
      s.limb(v(13, 35, -9), v(15.6, 35.6, -9.4), .8, ASH);
      for (int d = -1; d <= 1; d += 2) {
         String q = side(d);
         double[] sh = v(d * 9.6, 29.6, 5), el = v(d * 13.4, 18.4, 5.6), ha = v(d * 11.6, 7.4, 10);
         s.bone("arm" + q, "body", sh);
         s.limb(v(sh[0] - d, sh[1] + .6, sh[2]), el, 6.4, GREEN);
         s.bone("fore" + q, "arm" + q, el);
         s.limb(el, ha, 5.6, GREEN);
         s.limb(mix(el, ha, .74), mix(el, ha, .84), 6.4, BRASSD);
         s.box(ha[0] - 3.2, ha[1] - 4.6, ha[2] - 2.6, ha[0] + 3.2, ha[1] + 1, ha[2] + 3.4, GLOVE);
         for (int i = 0; i < 4; i++) {
            s.box(ha[0] - 3 + i * 1.6, ha[1] - 6.6, ha[2] + 1, ha[0] - 1.8 + i * 1.6, ha[1] - 2, ha[2] + 4.4, GLOVE);
         }
      }
   }

   // ---------------------------------------------------------------- the Signalman

   /** Half a man, half a signal: a post for a spine, a lamp with two eyes for a head, and one arm that is only for telling others what to do. */
   private static void signalman(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      for (int d = -1; d <= 1; d += 2) {
         String q = side(d);
         s.bone("leg" + q, "root", v(d * 2.6, 18, 0));
         s.limb(v(d * 2.6, 19, 0), v(d * 3, 9.6, .8), 3.2, TROUSER);
         s.bone("shin" + q, "leg" + q, v(d * 3, 9.6, .8));
         s.limb(v(d * 3, 10.2, .8), v(d * 3.2, 1.6, -.4), 2.8, TROUSER);
         s.box(d * 3.2 - 1.8, 0, -2, d * 3.2 + 1.8, 2.4, 4.2, SHOE);
      }
      s.bone("body", "root", v(0, 18, 0));
      s.box(-4.6, 17, -3, 4.6, 34, 3, NAVYD);
      s.box(-5.4, 11, -3.6, 5.4, 19, 3.4, NAVYD);
      s.box(-5.1, 19, -3.4, 5.1, 20.6, 3.4, STRAP);
      // a sash of pale oilcloth that is seen at night
      s.bar(v(-4.6, 33.6, 3.2), v(4.4, 20.6, 3.4), v(0, 0, 1), 2, .6, PAPER);
      s.box(-1.2, 16, -4.6, 1.2, 44, -2.6, POST);
      for (int i = 0; i < 4; i++) {
         s.box(-2.8, 20 + i * 5, -4.4, 2.8, 20.8 + i * 5, -3.6, IRON);
      }
      // the lamp: two eyes one over the other. Each is made lit and dark
      s.bone("head", "body", v(0, 34, 0));
      s.limb(v(0, 33.6, 0), v(0, 36.4, 0), 2.6, IRON);
      s.box(-3.4, 36, -3.4, 3.4, 47, 2.8, IRON);
      s.box(-4, 46.6, -4, 4, 47.8, 3.4, BRASSD);
      s.bar(v(0, 47.6, -3.6), v(0, 50.4, 0), v(1, 0, 0), 6.4, 1, IRON);
      s.bar(v(0, 50.4, 0), v(0, 47.6, 3), v(1, 0, 0), 6.4, 1, IRON);
      s.limb(v(0, 50, 0), v(0, 52.4, 0), 1.4, BRASS);
      for (int i = 0; i < 2; i++) {
         double y = i == 0 ? 44 : 39.2;
         s.bone("head", "body", null);
         s.ring(v(0, y, 3.4), v(0, 0, 1), 2.3, .8, 1.8, 8, BRASS, 0);
         s.box(-2.9, y + 2, 2.8, 2.9, y + 2.7, 5.6, IRON);
         s.bone(i == 0 ? "red" : "green", "head", v(0, y, 3));
         s.disc(v(0, y, 3.4), v(0, 0, 1), 2, .8, 6, i == 0 ? LAMPR : LAMPG);
         s.bone(i == 0 ? "redoff" : "greenoff", "head", v(0, y, 3));
         s.disc(v(0, y, 3.4), v(0, 0, 1), 2, .7, 6, i == 0 ? LENS : LENSG);
      }
      // the arm that tells: a blade, red with a white bar. At rest it hangs beside the leg
      double[] sh = v(-6, 32, 0);
      s.bone("blade", "body", sh);
      s.disc(v(-6, 32, 0), v(1, 0, 0), 2.6, 1.8, 6, BRASSD);
      s.box(-7.2, 9, -2.2, -6, 32, 2.2, SIGNAL);
      s.box(-7.4, 13, -2.4, -5.8, 16, 2.4, ENAMEL);
      s.bar(v(-6.6, 9.4, -2.2), v(-6.6, 7.4, 0), v(1, 0, 0), 1.2, 2, SIGNAL);
      s.bar(v(-6.6, 9.4, 2.2), v(-6.6, 7.4, 0), v(1, 0, 0), 1.2, 2, SIGNAL);
      // the other arm: a man's, with a bag of fog signals
      double[] sl = v(5.6, 32, 0), el = v(7.6, 24, .4), ha = v(7, 17.6, 4);
      s.bone("arm", "body", sl);
      s.limb(sl, el, 3.4, NAVYD);
      s.bone("fore", "arm", el);
      s.limb(el, ha, 3, NAVYD);
      s.box(ha[0] - 1.5, ha[1] - 2.2, ha[2] - 1.4, ha[0] + 1.5, ha[1] + .8, ha[2] + 1.6, GLOVE);
      s.bone("cap", "fore", ha);
      s.disc(v(ha[0], ha[1] - 2, ha[2] + 1.6), v(0, 1, 0), 1.9, 1, 6, SIGNAL);
      s.bone("body", "root", null);
      s.box(3.8, 13, 2, 7.6, 18, 4.6, STRAP);
      s.box(4.8, 15, 4.5, 6.6, 16.4, 5, BRASS);
   }
}
