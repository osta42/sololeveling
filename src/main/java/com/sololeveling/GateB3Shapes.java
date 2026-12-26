package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;
import java.util.List;

/** What is carved at the Mirror Lake and does not walk. Reeds, boats and the lamp have their own lower half: the water lies at -2 sixteenths. The creatures are in {@link GateB3Bodies}. */
final class GateB3Shapes {
   static final Mat REED = mat(Sculpt.CLOTH, .04, .2, 0x9db28a, 0x8ca17b, 0xafc29a), REEDP = mat(Sculpt.CLOTH, .05, .2, 0xc2ccaa, 0xb4bf9b, 0xd0d8ba), CAT = mat(Sculpt.CLOTH, 0, .1, 0x7a6a50, 0x6b5c45), REEDW = mat(Sculpt.CLOTH, .02, .1, 0x5f7f72, 0x557468, 0x6b8c7e), CATW = mat(Sculpt.CLOTH, 0, .1, 0x4b5248, 0x434a41),
      GREY = mat(Sculpt.PLANK, 0, .1, 0x7d8580, 0x6f7772, 0x8b938d), GREYW = mat(Sculpt.PLANK, 0, .1, 0x4d6562, 0x445a57, 0x57706d), POST = mat(Sculpt.PLANK, 0, .1, 0x5a5650, 0x4e4a45, 0x676259), ROPE = mat(Sculpt.CLOTH, 0, .1, 0xa8a48c, 0x98947e), IRON = mat(Sculpt.METAL, 0, .8, 0x4c5654, 0x434c4a, 0x586361),
      LIGHT = mat(Sculpt.GLOW, 4, 0, 0xffe2b0), LIGHTD = mat(Sculpt.GLOW, .12, 0, 0x5c625a), PAPER = mat(Sculpt.GLOW, 1.4, 0, 0xffd89a, 0xffcf8a), FOAM = mat(Sculpt.GLOW, .75, .4, 0xe8fbf2, 0xd8f2e8, 0xf4fffa), FOAMD = mat(Sculpt.CRYSTAL, .4, .8, 0xa8d4c8, 0x9ac8bc, 0xb8e0d4);

   private GateB3Shapes() {
   }

   static final List<String> NAMES = List.of("reeds", "boat", "lamp", "hook", "ripple", "splash", "slip", "fisher", "darter", "double", "heron_pale", "heron_dark");
   /** Bones of a reed bed that can sway; drops in a splash. */
   static final int TUFTS = 4, DROPS = 12;

   static void carve(String name, SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      switch (name) {
         case "reeds" -> reeds(s);
         case "boat" -> boat(s);
         case "lamp" -> lamp(s);
         case "hook" -> hook(s);
         case "ripple" -> ripple(s);
         case "splash" -> splash(s);
         default -> GateB3Bodies.carve(name, s);
      }
   }

   /** The water's face lies two sixteenths under a hunter's feet; what is over it is there again under it. */
   private static double[] under(double[] p) {
      return v(p[0], -4 - p[1], p[2]);
   }

   private static void reeds(SculptProps s) {
      for (int t = 0; t < TUFTS; t++) {
         double q = t * 1.571 + .5, cx = Math.cos(q) * 13, cz = Math.sin(q) * 13;
         for (int low = 0; low < 2; low++) {
            s.bone((low == 0 ? "up" : "low") + t, "root", v(cx, -2, cz));
            for (int i = 0; i < 15; i++) {
               double a = i * 2.4, r = 14 * Math.sqrt(hash(i, t, 1)), x = cx + Math.cos(a) * r, z = cz + Math.sin(a) * r, h = 26 + 30 * hash(i, t, 2);
               double[] foot = v(x, -2, z), top = v(x + 7 * (hash(i, t, 3) - .4), h, z + 6 * (hash(i, t, 4) - .5));
               Mat m = low == 1 ? REEDW : i % 4 == 0 ? REEDP : REED;
               boolean cat = i % 5 == 0;
               double[] f = low == 1 ? under(foot) : foot, e = low == 1 ? under(top) : top;
               if (cat) {
                  s.limb(f, e, .9, m);
                  s.limb(mix(f, e, .80), mix(f, e, .97), 2.6, low == 1 ? CATW : CAT);
               } else {
                  double[] k = mix(f, e, .62);
                  s.bar(f, k, v(Math.cos(a), 0, Math.sin(a)), 1.9, .5, m);
                  s.bar(k, v(e[0] + 4 * Math.cos(a), e[1] - (low == 1 ? -3 : 3), e[2] + 4 * Math.sin(a)), v(Math.cos(a), 0, Math.sin(a)), 1.3, .4, m);
               }
            }
         }
      }
   }

   private static void boat(SculptProps s) {
      for (int low = 0; low < 2; low++) {
         boolean w = low == 1;
         Mat m = w ? GREYW : GREY;
         s.bone(w ? "low" : "up", "root", v(0, 0, 0));
         for (int i = 0; i < 12; i++) {
            double t0 = i / 12.0 * 2 - 1, t1 = (i + 1.04) / 12.0 * 2 - 1, w0 = 11 * Math.sqrt(1.03 - t0 * t0), w1 = 11 * Math.sqrt(Math.max(.03, 1.03 - t1 * t1));
            for (int d = -1; d <= 1; d += 2) {
               for (int row = 0; row < 2; row++) {
                  double k = .7 + .2 * row, y0 = -2 + row * 4.4 + 5 * t0 * t0 * row, y1 = -2 + row * 4.4 + 5 * t1 * t1 * row;
                  double[] a = v(d * w0 * k, y0 + 2.2, t0 * 38), b = v(d * w1 * k, y1 + 2.2, t1 * 38);
                  s.bar(w ? under(a) : a, w ? under(b) : b, v(0, 1, 0), 5, 1.1, m);
               }
            }
         }
         double[][] bits = {{-7, 0, -30, 7, 1, 30}, {-9, 6, -13, 9, 7.2, -8}, {-9, 6, 9, 9, 7.2, 14}};
         for (double[] b : bits) {
            s.box(b[0], w ? -4 - b[4] : b[1], b[2], b[3], w ? -4 - b[1] : b[4], b[5], m);
         }
         double[] p0 = v(0, 6, 33), p1 = v(0, 30, 35), p2 = v(0, 30, 28);
         s.limb(w ? under(p0) : p0, w ? under(p1) : p1, 1.6, POST);
         s.limb(w ? under(p1) : p1, w ? under(p2) : p2, 1.3, POST);
         // the lamp on it burns only below
         s.box(-2.4, w ? -30 : 21, 26, 2.4, w ? -25 : 26, 30.8, w ? LIGHT : LIGHTD);
         s.box(-3, w ? -31 : 26, 25.4, 3, w ? -30 : 27, 31.4, IRON);
         s.box(-3, w ? -25 : 20, 25.4, 3, w ? -24 : 21, 31.4, IRON);
         double[] o0 = v(5, 8, -26), o1 = v(12, 9, 24);
         s.limb(w ? under(o0) : o0, w ? under(o1) : o1, 1.2, POST);
      }
   }

   /** The ferry lamp: a raft, a post, and the one light above the water. */
   private static void lamp(SculptProps s) {
      s.bone("raft", "root", v(0, 0, 0));
      for (int i = 0; i < 7; i++) {
         s.limb(v(-15 + i * 5, 0, -17 + 2 * hash(i, 1, 5)), v(-15 + i * 5, 0, 17 - 2 * hash(i, 2, 5)), 4.8, i % 2 == 0 ? GREY : POST);
         s.limb(v(-15 + i * 5, -5, -16), v(-15 + i * 5, -5, 16), 4.4, GREYW);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.box(-18, 2, d * 11 - 1.4, 18, 3.6, d * 11 + 1.4, ROPE);
      }
      s.limb(v(0, 2, 0), v(0, 34, 0), 3, POST);
      for (int k = 0; k < 4; k++) {
         double q = k * 1.571 + .785;
         s.limb(v(Math.cos(q) * 11, 2, Math.sin(q) * 11), v(0, 17, 0), 1.6, POST);
      }
      s.bone("lamp", "raft", v(0, 40, 0));
      s.box(-6.4, 33, -6.4, 6.4, 34.6, 6.4, IRON);
      for (int k = 0; k < 4; k++) {
         int a = k % 2 * 2 - 1, b = k / 2 * 2 - 1;
         s.box(a * 5.4 - .7, 34, b * 5.4 - .7, a * 5.4 + .7, 47, b * 5.4 + .7, IRON);
         s.bar(v(0, 53, 0), v(a * 8, 46.6, b * 8), v(b, 0, -a), 9.6, 1, IRON);
      }
      s.box(-7, 46.4, -7, 7, 47.6, 7, IRON);
      s.ring(v(0, 55, 0), v(0, 0, 1), 2.4, .9, .9, 8, IRON, 0);
      s.bone("glass", "lamp", v(0, 40, 0));
      s.box(-4.9, 34.6, -4.9, 4.9, 46.4, 4.9, PAPER);
      s.bone("flame", "lamp", v(0, 40, 0));
      s.box(-5.3, 37, -3, 5.3, 43, 3, LIGHT);
      s.box(-3, 37, -5.3, 3, 43, 5.3, LIGHT);
      s.bone("ember", "lamp", v(0, 36, 0));
      s.box(-5.2, 34.6, -5.2, 5.2, 46.2, 5.2, LIGHTD);
   }

   /** Hung at 0. The lantern is there twice: under this hook, and under the other one, eleven blocks lower, which is a hook upside down. */
   private static void hook(SculptProps s) {
      s.bone("hook", "root", v(0, 0, 0));
      s.limb(v(0, 0, 0), v(0, -8, 0), .9, IRON);
      for (int i = 0; i < 7; i++) {
         double a = Math.PI * (.5 + i * .2), b = Math.PI * (.5 + (i + 1.1) * .2);
         s.limb(v(Math.cos(a) * 2.4, -10.4 + Math.sin(a) * 2.4, 0), v(Math.cos(b) * 2.4, -10.4 + Math.sin(b) * 2.4, 0), 1, IRON);
      }
      s.bone("lit", "root", v(0, -10, 0));
      lantern(s, 0, 1);
      double foot = -2 * 16 * 5 - 4;
      s.bone("hookw", "root", v(0, foot, 0));
      s.limb(v(0, foot, 0), v(0, foot + 8, 0), .9, IRON);
      s.bone("litw", "root", v(0, foot + 10, 0));
      lantern(s, foot, -1);
   }

   private static void lantern(SculptProps s, double y, int up) {
      double[][] b = {{2.6, -13, -12}, {4.6, -15, -13}, {3.8, -24, -15}, {4.6, -26, -24}};
      for (int i = 0; i < b.length; i++) {
         double r = b[i][0], lo = y + b[i][1] * up, hi = y + b[i][2] * up;
         s.box(-r, Math.min(lo, hi), -r, r, Math.max(lo, hi), r, i == 2 ? LIGHT : IRON);
      }
      for (int k = 0; k < 4; k++) {
         int a = k % 2 * 2 - 1, c = k / 2 * 2 - 1;
         s.box(a * 3.8 - .5, Math.min(y - 24 * up, y - 15 * up), c * 3.8 - .5, a * 3.8 + .5, Math.max(y - 24 * up, y - 15 * up), c * 3.8 + .5, IRON);
      }
   }

   /** One block in reach; its art draws it as wide as it has got. */
   private static void ripple(SculptProps s) {
      s.bone("ring", "root", v(0, 0, 0));
      int n = 56;
      for (int i = 0; i < n; i++) {
         double a = Math.PI * 2 * i / n, b = Math.PI * 2 * (i + 1.05) / n;
         s.bar(v(Math.cos(a) * 16, 3, Math.sin(a) * 16), v(Math.cos(b) * 16, 3, Math.sin(b) * 16), v(0, 1, 0), 8, .55, i % 3 == 0 ? FOAMD : FOAM);
      }
      s.bone("inner", "root", v(0, 0, 0));
      for (int i = 0; i < n; i++) {
         double a = Math.PI * 2 * i / n, b = Math.PI * 2 * (i + .8) / n;
         s.bar(v(Math.cos(a) * 16, -1, Math.sin(a) * 16), v(Math.cos(b) * 16, -1, Math.sin(b) * 16), v(0, 1, 0), 1.4, .4, FOAM);
      }
   }

   private static void splash(SculptProps s) {
      for (int i = 0; i < DROPS; i++) {
         double a = Math.PI * 2 * i / DROPS, c = Math.cos(a), w = Math.sin(a), h = 20 + 16 * hash(i, 1, 61);
         s.bone("drop" + i, "root", v(c * 9, -2, w * 9));
         s.bar(v(c * 9, -3, w * 9), v(c * 14, h * .6, w * 14), v(-w, 0, c), 5.4, 1.2, FOAMD);
         s.shard(v(c * 13.4, h * .5, w * 13.4), v(c * 19, h, w * 19), 3.6, FOAM);
         s.box(c * 21 - 1, h + 2, w * 21 - 1, c * 21 + 1, h + 4, w * 21 + 1, FOAM);
      }
   }
}
