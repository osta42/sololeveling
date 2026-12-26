package com.sololeveling;

import static com.sololeveling.Sculpt.cross;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;
import java.util.List;

/** What is carved in the Moth Observatory: the glasses and their light, the shutter, the painted stars. Its people are in {@link GateC1Bodies}. */
final class GateC1Shapes {
   static final Mat BRASS = mat(Sculpt.METAL, .02, .9, 0xb0843c, 0x9c7434, 0xc0924a), OLD = mat(Sculpt.METAL, 0, .5, 0x6e5228, 0x5f4722, 0x7b5d2f), DARK = mat(Sculpt.METAL, 0, .7, 0x2c3448, 0x262d3e, 0x343d54),
      IRONB = mat(Sculpt.METAL, 0, .6, 0x3c4660, 0x343d55, 0x465070), LENS = mat(Sculpt.GLOW, 3, 0, 0xd8e6ff), COLD = mat(Sculpt.GLOW, 1.4, 0, 0xa9c4ff), STAR = mat(Sculpt.GLOW, 1.8, 0, 0xffdc98), FLAME = mat(Sculpt.GLOW, 4, 0, 0xffc060),
      LANE = mat(Sculpt.GLOW, .62, 0, 0x93abdf), LANE2 = mat(Sculpt.GLOW, .62, 0, 0xa6bcec), EDGE = mat(Sculpt.GLOW, 3, 0, 0xeaf2ff), BURN = mat(Sculpt.GLOW, .8, 0, 0xe8482c), BURN2 = mat(Sculpt.GLOW, .8, 0, 0xf4683a), HOT = mat(Sculpt.GLOW, 4, 0, 0xffe0c0),
      SILK = mat(Sculpt.CLOTH, .08, .3, 0xd8d4d0, 0xc8c4c4, 0xe6e2dc), SILKD = mat(Sculpt.CLOTH, .03, .2, 0xa8a2a8, 0x98929a, 0xb6b0b4), NIGHT = mat(Sculpt.TILE, 0, .3, 0x2a3e78, 0x24366c, 0x304684, 0x283a72), WOOD = mat(Sculpt.PLANK, 0, .1, 0x4a3426, 0x3f2c20, 0x553c2c),
      MOTH = mat(Sculpt.CLOTH, .55, .2, 0xdfe6ff, 0xcfd8f8, 0xeef2ff), MOTHD = mat(Sculpt.CLOTH, .3, .2, 0xa8b0d0, 0x98a0c4), FAR = mat(Sculpt.ROCK, 0, 0, 0x141a2e, 0x10162a, 0x181f36);

   private GateC1Shapes() {
   }

   static final List<String> NAMES = List.of("glass", "finder", "shutter", "stars", "orrery", "cocoons", "curtain", "lamp", "spyglass", "window", "grip", "astronomer", "page", "clerk", "swaddler", "moth");
   /** Moths in the light of a great glass and of a small one. */
   static final int DANCE = 20, DANCELET = 9;
   static final int SIGNS = 9;

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "glass" -> glass(s);
         case "finder" -> finder(s);
         case "shutter" -> shutter(s);
         case "stars" -> stars(s);
         case "orrery" -> orrery(s);
         case "cocoons" -> cocoons(s);
         case "curtain" -> curtain(s);
         case "lamp" -> lamp(s);
         case "spyglass" -> spyglass(s);
         case "window" -> window(s);
         case "grip" -> grip(s);
         default -> GateC1Bodies.carve(name, s);
      }
   }

   // ---------------------------------------------------------------- tools

   static double[] add(double[] a, double[] b, double t) {
      return v(a[0] + b[0] * t, a[1] + b[1] * t, a[2] + b[2] * t);
   }

   /** A turned body along {@code d} from {@code c}: pairs of how far along and how wide. */
   static void tube(SculptProps s, double[] c, double[] d, double[][] p, int parts, double thick, Mat... m) {
      d = norm(d);
      double[] u = norm(cross(Math.abs(d[1]) > .9 ? v(1, 0, 0) : v(0, 1, 0), d)), w = cross(d, u);
      for (int i = 0; i + 1 < p.length; i++) {
         if (Math.abs(p[i + 1][0] - p[i][0]) < 1e-6) {
            continue;
         }
         for (int k = 0; k < parts; k++) {
            double a = Math.PI * 2 * k / parts, co = Math.cos(a), si = Math.sin(a);
            double[] out = v(u[0] * co + w[0] * si, u[1] * co + w[1] * si, u[2] * co + w[2] * si), side = v(w[0] * co - u[0] * si, w[1] * co - u[1] * si, w[2] * co - u[2] * si);
            s.bar(add(add(c, d, p[i][0]), out, p[i][1]), add(add(c, d, p[i + 1][0]), out, p[i + 1][1]), side, 2 * Math.PI * Math.max(p[i][1], p[i + 1][1]) / parts * 1.05, thick, m[i % m.length]);
         }
      }
   }

   /** One small moth about a middle: bones {@code name}, {@code nameL}, {@code nameR}. In the units now set; {@code k} is half its width. */
   static void small(SculptProps s, String name, String parent, double[] at, double k, Mat wing, Mat body) {
      s.bone(name, parent, at);
      s.box(at[0] - k * .1, at[1] - k * .1, at[2] - k * .34, at[0] + k * .1, at[1] + k * .1, at[2] + k * .4, body);
      for (int d = -1; d <= 1; d += 2) {
         s.bone(name + (d < 0 ? "R" : "L"), name, at);
         s.bar(v(at[0], at[1] + k * .03, at[2] + k * .12), v(at[0] + d * k, at[1] + k * .03, at[2] + k * .34), v(0, 0, 1), k * .72, k * .05, wing);
         s.bar(v(at[0], at[1], at[2] - k * .14), v(at[0] + d * k * .74, at[1], at[2] - k * .42), v(0, 0, 1), k * .52, k * .05, body);
      }
   }

   /** The light on the floor from {@code r0} to {@code r1}, {@code half} to each side: laneB shines, laneD is dull, laneR burns. */
   private static void lanes(SculptProps s, double r0, double r1, double half, double[] from) {
      double line = half * .05;
      for (int kind = 0; kind < 2; kind++) {
         s.bone(kind == 0 ? "laneB" : "laneR", "root", v(0, 0, 0));
         int across = (int)Math.round(half * 2), along = (int)Math.round(r1 - r0);
         double w = half * 2 / across, l = (r1 - r0) / along;
         for (int i = 0; i < across; i++) {
            for (int j = 0; j < along; j++) {
               boolean one = (i + j & 1) == 0;
               s.box(-half + i * w, .015, r0 + j * l, -half + (i + 1) * w, .035, r0 + (j + 1) * l, kind == 0 ? one ? LANE : LANE2 : one ? BURN : BURN2);
            }
         }
         Mat edge = kind == 0 ? EDGE : HOT;
         s.box(-half - line, .01, r0, -half + line, .08, r1, edge);
         s.box(half - line, .01, r0, half + line, .08, r1, edge);
         s.box(-half, .01, r0 - line, half, .08, r0 + line, edge);
         s.box(-half, .01, r1 - line, half, .08, r1 + line, edge);
         // a few threads of it in the air, from the eye of the glass to the edges
         for (int i = 0; i < 9; i++) {
            double t = i / 8.0;
            for (int d = -1; d <= 1; d += 2) {
               s.limb(v(from[0] + d * .1, from[1], from[2]), v(d * half, .05, r0 + (r1 - r0) * t), .035, kind == 0 ? COLD : BURN2);
            }
         }
      }
      s.bone("laneD", "root", v(0, 0, 0));
      for (int d = -1; d <= 1; d += 2) {
         for (double z = r0; z < r1 - .2; z += 1.5) {
            s.box(d * half - line, .01, z, d * half + line, .04, Math.min(r1, z + .8), IRONB);
         }
      }
   }

   private static void dance(SculptProps s, int count, double r0, double r1, double half, double high, double size) {
      s.bone("dance", "root", v(0, 0, 0));
      for (int i = 0; i < count; i++) {
         double t = hash(i, 1, 21);
         small(s, "m" + i, "dance", v((hash(i, 2, 21) - .5) * half * 1.7, .7 + high * hash(i, 3, 21) * (1.15 - t * .8), r0 + (r1 - r0) * t), size * (.7 + .6 * hash(i, 4, 21)), MOTH, MOTHD);
      }
   }

   // ---------------------------------------------------------------- the glasses

   /** Where the light leaves the great tube, and the small one, with the light falling to the south. */
   private static final double[] EYE = v(0, 7.5, 8.4), EYELET = v(0, 1.55, 1.25);

   private static void glass(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("pier", "root", v(0, 0, 0));
      for (double[] r : new double[][] {{.5, 2.75, .3}, {3.0, 2.62, .25}, {5.75, 2.8, .4}}) {
         s.ring(v(0, r[0], 0), v(0, 1, 0), r[1], .32, r[2], 20, BRASS, 0);
      }
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8 + Math.PI / 8, x = Math.sin(a), z = Math.cos(a);
         s.bone("pier", "root", v(0, 0, 0));
         s.limb(v(x * 2.5, 3.1, z * 2.5), v(x * 2.75, 4.0, z * 2.75), .16, BRASS);
         s.box(x * 2.8 - .3, 3.95, z * 2.8 - .3, x * 2.8 + .3, 4.1, z * 2.8 + .3, BRASS);
         s.box(x * 2.8 - .24, 4.75, z * 2.8 - .24, x * 2.8 + .24, 4.9, z * 2.8 + .24, BRASS);
         s.bone("l" + i, "root", v(x * 2.8, 4.4, z * 2.8));
         s.box(x * 2.8 - .18, 4.1, z * 2.8 - .18, x * 2.8 + .18, 4.75, z * 2.8 + .18, LENS);
      }
      s.bone("wheel", "root", v(0, 1.35, 0));
      s.ring(v(0, 1.35, 0), v(0, 1, 0), 3.15, .2, .2, 28, BRASS, 0);
      s.ring(v(0, 1.35, 0), v(0, 1, 0), 2.95, .08, .1, 28, OLD, 0);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * i / 6, x = Math.sin(a), z = Math.cos(a);
         s.limb(v(x * 2.4, 1.35, z * 2.4), v(x * 3.3, 1.35, z * 3.3), .14, OLD);
         s.limb(v(x * 3.25, 1.35, z * 3.25), v(x * 3.85, 1.35, z * 3.85), .24, WOOD);
         s.limb(v(x * 3.8, 1.35, z * 3.8), v(x * 3.95, 1.35, z * 3.95), .3, BRASS);
      }
      s.bone("yoke", "root", v(0, 6, 0));
      s.ring(v(0, 6.2, 0), v(0, 1, 0), 2.1, .5, .4, 20, OLD, 0);
      tube(s, v(0, 6, 0), v(0, 1, 0), new double[][] {{0, 2}, {.6, 1.9}, {1.2, 1.2}}, 12, .4, DARK);
      s.box(-2.6, 7.0, -.7, 2.6, 7.7, .7, BRASS);
      double[] c = v(0, 11, 0), d = norm(v(0, .41, -1));
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * 2.75 - .4, 7.1, -.6, k * 2.75 + .4, 11.2, .6, BRASS);
         s.box(k * 2.75 - .46, 8.2, -.7, k * 2.75 + .46, 8.6, .7, OLD);
         s.disc(v(k * 2.75, 11, 0), v(1, 0, 0), 1.15, .9, 8, BRASS);
         s.disc(v(k * 3.25, 11, 0), v(1, 0, 0), .55, .3, 6, OLD);
      }
      s.bone("tube", "yoke", c);
      tube(s, c, d, new double[][] {{-9, .95}, {-7.6, 1.0}, {-7.6, 1.3}, {-3.2, 1.35}, {-3.2, 1.7}, {4, 1.9}, {11.5, 2.05}, {11.5, 2.3}, {13, 2.45}}, 16, .16, BRASS, BRASS, DARK, DARK, DARK, DARK, BRASS, BRASS);
      for (double t : new double[] {-9, -7.6, -5.4, -3.2, 0, 4, 8, 11.5, 13}) {
         s.ring(add(c, d, t), d, t < -7 ? 1.2 : t < -3 ? 1.5 : t < 2 ? 1.85 : t > 12 ? 2.5 : 2.05, .3, .42, 18, BRASS, 0);
      }
      // the small glass that rides on the great one, and rods along it
      double[] up = norm(cross(v(1, 0, 0), d));
      if (up[1] < 0) {
         up = v(-up[0], -up[1], -up[2]);
      }
      s.limb(add(add(c, d, -6.5), up, 2), add(add(c, d, 1.5), up, 2.6), .42, OLD);
      s.limb(add(add(c, d, -7.2), up, 1.95), add(add(c, d, -6.5), up, 2), .6, BRASS);
      for (int k = -1; k <= 1; k += 2) {
         s.limb(v(k * 1.7, add(c, d, -3)[1], add(c, d, -3)[2]), v(k * 2.3, add(c, d, 11.4)[1], add(c, d, 11.4)[2]), .14, BRASS);
      }
      s.disc(add(c, d, 12.6), d, 2.2, .1, 10, NIGHT);
      s.bone("eye", "tube", add(c, d, -9));
      s.disc(add(c, d, -9.05), d, .85, .14, 8, LENS);
      lanes(s, GateC1Glass.GREAT_FROM, GateC1Glass.GREAT_TO, GateC1Glass.GREAT_HALF, EYE);
      dance(s, DANCE, 4.5, 20.5, 2.5, 6, .42);
   }

   private static void finder(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("pier", "root", v(0, 0, 0));
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * 2 * i / 3 + .5;
         s.limb(v(Math.sin(a) * .85, 0, Math.cos(a) * .85), v(Math.sin(a) * .12, 1.35, Math.cos(a) * .12), .13, WOOD);
         s.limb(v(Math.sin(a) * .85, 0, Math.cos(a) * .85), v(Math.sin(a) * .8, .16, Math.cos(a) * .8), .19, BRASS);
      }
      s.ring(v(0, .62, 0), v(0, 1, 0), .5, .08, .08, 12, OLD, 0);
      s.box(-.2, 1.3, -.2, .2, 1.5, .2, BRASS);
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8 + Math.PI / 8, x = Math.sin(a) * .5, z = Math.cos(a) * .5;
         s.bone("l" + i, "root", v(x, .72, z));
         s.box(x - .07, .66, z - .07, x + .07, .82, z + .07, LENS);
      }
      s.bone("wheel", "root", v(0, 1.02, 0));
      s.ring(v(0, 1.02, 0), v(0, 1, 0), .72, .09, .09, 16, BRASS, 0);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * i / 3;
         s.limb(v(0, 1.02, 0), v(Math.sin(a) * .9, 1.02, Math.cos(a) * .9), .07, WOOD);
      }
      double[] c = v(0, 1.95, 0), d = norm(v(0, .34, -1));
      s.bone("yoke", "root", v(0, 1.5, 0));
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * .36 - .05, 1.5, -.1, k * .36 + .05, 2.05, .1, BRASS);
      }
      s.box(-.4, 1.48, -.12, .4, 1.58, .12, BRASS);
      s.bone("tube", "yoke", c);
      tube(s, c, d, new double[][] {{-1.25, .16}, {-.6, .18}, {-.6, .24}, {.9, .3}, {1.8, .36}}, 10, .06, BRASS, DARK, DARK, DARK);
      for (double t : new double[] {-1.25, -.6, 0, .9, 1.8}) {
         s.ring(add(c, d, t), d, t < -.5 ? .24 : t > 1 ? .4 : .31, .07, .1, 12, BRASS, 0);
      }
      s.disc(add(c, d, 1.7), d, .33, .04, 6, NIGHT);
      s.bone("eye", "tube", add(c, d, -1.25));
      s.disc(add(c, d, -1.27), d, .15, .04, 5, LENS);
      lanes(s, GateC1Glass.SMALL_FROM, GateC1Glass.SMALL_TO, GateC1Glass.SMALL_HALF, EYELET);
      dance(s, DANCELET, 2.2, 9.5, 1.5, 2.6, .3);
   }

   // ---------------------------------------------------------------- the dome

   /** The two leaves of the slit, shut: their middle is the dome's, at the floor. Bones L (east) and R. */
   private static void shutter(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      double r = GateC1Place.ROUND + 2.7, y0 = GateC1Place.SPRING - GateC1Place.FLOOR, wide = 6.75;
      int n = 36;
      for (int d = -1; d <= 1; d += 2) {
         s.bone(d < 0 ? "R" : "L", "root", v(0, 0, 0));
         double[][] line = new double[n + 3][];
         line[0] = v(0, 1.2, r);
         for (int i = 0; i <= n; i++) {
            double a = Math.PI * i / n;
            line[i + 1] = v(0, y0 + Math.sin(a) * r, Math.cos(a) * r);
         }
         line[n + 2] = v(0, 2.4, -r);
         for (int i = 0; i + 1 < line.length; i++) {
            double[] a = line[i], b = line[i + 1], m = mix(a, b, .5), out = i == 0 ? v(0, 0, 1) : i == line.length - 2 ? v(0, 0, -1) : norm(v(0, m[1] - y0, m[2]));
            for (int k = 0; k < 2; k++) {
               double x0 = d * wide * k / 2, x1 = d * wide * (k + 1) / 2, x = (x0 + x1) / 2;
               s.bar(v(x, a[1], a[2]), v(x, b[1], b[2]), v(1, 0, 0), wide / 2 * .99, .34, hash(i, k, d + 3) > .4 ? IRONB : DARK);
               double[] in = v(-out[0] * .24, -out[1] * .24, -out[2] * .24);
               s.bar(v(x, a[1] + in[1], a[2] + in[2]), v(x, b[1] + in[1], b[2] + in[2]), v(1, 0, 0), wide / 2 * .94, .16, NIGHT);
            }
            for (double x : new double[] {.25, wide - .2}) {
               s.bar(v(d * x, a[1] + out[1] * .1, a[2] + out[2] * .1), v(d * x, b[1] + out[1] * .1, b[2] + out[2] * .1), v(1, 0, 0), .5, .9, BRASS);
            }
            if (i % 3 == 0) {
               s.bar(v(0, a[1] + out[1] * .3, a[2] + out[2] * .3), v(d * wide, a[1] + out[1] * .3, a[2] + out[2] * .3), out, .3, .5, OLD);
            }
         }
      }
   }

   /** The stars painted in the dome, by signs {@code c0} up: the art wakes them one after another. Its middle is the dome's, at the floor. */
   private static void stars(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      double r = GateC1Place.ROUND - .12, y0 = GateC1Place.SPRING - GateC1Place.FLOOR;
      for (int g = 0; g < SIGNS; g++) {
         s.bone("c" + g, "root", v(0, 0, 0));
         // five signs to a side, clear of the slit
         double yaw = (g % 2 == 0 ? 1 : -1) * Math.toRadians(34 + 28 * (g / 2)) + (g == 8 ? Math.PI * .02 : 0), up = Math.toRadians(20 + 34 * hash(g, 2, 8));
         double[] last = null, first = null;
         int count = 6 + (int)(3 * hash(g, 3, 8));
         double a = yaw, b = up;
         for (int i = 0; i < count; i++) {
            double t = hash(g, i, 11) * 6.28;
            a = yaw + Math.sin(i * 2.1 + g) * .16 + .08 * Math.cos(t);
            b = up + (i - count / 2.0) * .085 + .07 * Math.sin(t);
            double[] p = v(Math.sin(a) * Math.cos(b) * r, y0 + Math.sin(b) * r, Math.cos(a) * Math.cos(b) * r), in = v(-Math.sin(a) * Math.cos(b), -Math.sin(b), -Math.cos(a) * Math.cos(b));
            if (Math.abs(p[0]) < GateC1Place.SLIT + 1.8) {
               continue;
            }
            double size = .22 + .3 * hash(g, i, 12);
            s.disc(p, in, size, .1, 4, STAR);
            double[] side = norm(cross(v(0, 1, 0), in)), top = cross(in, side);
            for (double[] q : new double[][] {side, top}) {
               s.bar(add(p, q, -size * 1.9), add(p, q, size * 1.9), cross(q, in), .09, .06, STAR);
            }
            if (last != null) {
               s.limb(last, p, .07, STAR);
            }
            if (i == 2) {
               first = p;
            }
            if (i == count - 1 && first != null) {
               s.limb(first, p, .05, STAR);
            }
            last = p;
         }
      }
   }

   // ---------------------------------------------------------------- the areas

   /** Seven bodies on their arms, hung between the columns of the court. Its middle is the court's floor. */
   private static void orrery(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      double y = 8.6;
      s.bone("frame", "root", v(0, y, 0));
      s.ring(v(0, y, 0), v(0, 1, 0), 8.6, .28, .4, 40, BRASS, 0);
      s.ring(v(0, y, 0), v(0, 1, 0), 8.2, .08, .16, 40, OLD, 0);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI / 2 * i + .33;
         s.limb(v(Math.sin(a) * 8.6, y, Math.cos(a) * 8.6), v(Math.sin(a) * 12.4, y + 1.1, Math.cos(a) * 12.4), .12, OLD);
         s.limb(v(Math.sin(a) * 1.2, y + .3, Math.cos(a) * 1.2), v(Math.sin(a) * 8.6, y, Math.cos(a) * 8.6), .14, OLD);
      }
      tube(s, v(0, y - 1, 0), v(0, 1, 0), new double[][] {{0, .3}, {.5, .6}, {1.4, .6}, {2.4, .25}, {3.2, .1}}, 8, .16, BRASS);
      for (int i = 0; i < 7; i++) {
         double r = 1.7 + i, a = i * 2.4, size = new double[] {.22, .32, .36, .3, .75, .62, .45}[i], x = Math.sin(a) * r, z = Math.cos(a) * r, h = y - .5 - (i % 3) * .25;
         s.bone("b" + i, "root", v(0, y, 0));
         s.limb(v(0, h, 0), v(x, h, z), .09, i % 2 == 0 ? BRASS : OLD);
         s.limb(v(x, h, z), v(x, h - .5 - size, z), .07, BRASS);
         double cy = h - .5 - size;
         Mat m = i == 2 ? COLD : i == 4 ? BRASS : i % 2 == 0 ? NIGHT : SILKD;
         for (int k = 0; k < 3; k++) {
            double q = size * (k == 0 ? 1 : .8), w = size * (k == 0 ? .72 : k == 1 ? 1 : .72), e = size * (k == 2 ? 1 : .72);
            s.box(x - w, cy - (k == 0 ? size : size * .72), z - e, x + w, cy + (k == 0 ? size : size * .72), z + e, m);
         }
         if (i == 5) {
            s.ring(v(x, cy, z), v(.25, 1, .1), size * 1.75, .1, .3, 16, BRASS, 0);
         }
      }
   }

   /** Silk hung in the glasshouse: eight bundles on threads, {@code h0} up, and swags between the ribs. */
   private static void cocoons(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8 + .3, r = 5.2 + 3.6 * hash(i, 1, 6), x = Math.sin(a) * r, z = Math.cos(a) * r, top = 11.4, len = 1.6 + 1.6 * hash(i, 2, 6), low = 4.4 + 2.2 * hash(i, 3, 6), w = .42 + .3 * hash(i, 4, 6);
         s.bone("h" + i, "root", v(x, top, z));
         s.limb(v(x, top, z), v(x, low + len, z), .06, SILK);
         tube(s, v(x, low, z), v(0, 1, 0), new double[][] {{0, w * .25}, {len * .18, w * .8}, {len * .45, w}, {len * .75, w * .7}, {len, w * .15}}, 8, .12, SILK, SILKD);
         for (int k = 0; k < 5; k++) {
            double h = low + len * (.12 + .18 * k), q = w * (k == 0 ? .7 : k == 4 ? .55 : 1.02);
            s.ring(v(x, h, z), v(.2 * Math.sin(k * 2), 1, .2 * Math.cos(k * 3)), q, .07, .1, 10, SILK, 0);
         }
         if (i % 3 == 0) {
            s.box(x - .12, low + len * .45, z + w - .06, x + .12, low + len * .62, z + w + .08, COLD);
         }
      }
      s.bone("swags", "root", v(0, 0, 0));
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10, b = a + Math.PI * 2 / 10 * (1 + (i & 1)), r = 12.1;
         double[] p = v(Math.sin(a) * r, 6.4, Math.cos(a) * r), q = v(Math.sin(b) * r, 6.6, Math.cos(b) * r);
         double[] last = p;
         for (int k = 1; k <= 7; k++) {
            double t = k / 7.0;
            double[] at = mix(p, q, t);
            at[1] -= 1.5 * 4 * t * (1 - t) * (.6 + .5 * hash(i, 5, 6));
            s.limb(last, at, .07, SILK);
            if (k < 7) {
               s.bar(at, v(at[0], at[1] - .5 - 1.3 * hash(i, k, 7), at[2]), v(Math.cos((a + b) / 2), 0, -Math.sin((a + b) / 2)), .55, .03, k % 2 == 0 ? SILK : SILKD);
            }
            last = at;
         }
      }
   }

   /** Silk drawn over the dome's door, seven wide and six high; its front looks out (south). Strips {@code s0} up. */
   private static void curtain(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 11; i++) {
         double x = -3.6 + i * .72, z = (i & 1) * .16;
         s.bone("s" + i, "root", v(x, 6.1, z));
         for (int k = 0; k < 4; k++) {
            s.box(x - .4, 6.1 - (k + 1) * 1.52, z - .05 + .05 * (k & 1), x + .4, 6.1 - k * 1.52 + .04, z + .05 + .05 * (k & 1), hash(i, k, 3) > .45 ? SILK : SILKD);
         }
      }
      s.bone("web", "root", v(0, 3, 0));
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9 + .2;
         s.limb(v(0, 3.1, .3), v(Math.cos(a) * 3.8, 3.1 + Math.sin(a) * 3, .22), .07, SILK);
      }
      for (int k = 1; k < 4; k++) {
         s.ring(v(0, 3.1, .3), v(0, 0, 1), k * .85, .06, .06, 9, SILK, 0);
      }
      s.disc(v(0, 3.1, .4), v(0, 0, 1), .4, .2, 5, SILKD);
      small(s, "seal", "web", v(0, 3.1, .62), .62, MOTH, MOTHD);
   }

   /** What a hold defends: the Keeper's Lamp. The bone "flame" is its light. */
   private static void lamp(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("stand", "root", v(0, 0, 0));
      tube(s, v(0, 0, 0), v(0, 1, 0), new double[][] {{0, .8}, {.25, .75}, {.45, .3}, {.95, .22}, {1.1, .55}, {1.3, .55}}, 10, .14, BRASS, BRASS, OLD, BRASS, BRASS);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI / 3 * i;
         s.limb(v(Math.sin(a) * .55, 1.25, Math.cos(a) * .55), v(Math.sin(a) * .5, 2.35, Math.cos(a) * .5), .08, BRASS);
      }
      tube(s, v(0, 2.3, 0), v(0, 1, 0), new double[][] {{0, .62}, {.16, .6}, {.5, .22}, {.7, .1}}, 10, .1, BRASS);
      s.ring(v(0, 3.15, 0), v(0, 0, 1), .2, .06, .08, 8, BRASS, 0);
      s.bone("flame", "root", v(0, 1.35, 0));
      s.shard(v(0, 1.35, 0), v(0, 2.2, 0), .34, FLAME);
      s.box(-.1, 1.36, -.1, .1, 1.8, .1, LENS);
   }

   /** A child's glass on three sticks, looking to the south. */
   private static void spyglass(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("sticks", "root", v(0, 0, 0));
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * 2 * i / 3 + .4;
         s.limb(v(Math.sin(a) * .42, 0, Math.cos(a) * .42), v(-Math.sin(a) * .08, .95, -Math.cos(a) * .08), .06, WOOD);
      }
      s.ring(v(0, .86, 0), v(0, 1, 0), .08, .06, .1, 6, SILK, 0);
      s.bone("tube", "root", v(0, 1, 0));
      tube(s, v(0, 1, 0), v(0, .16, 1), new double[][] {{-.42, .06}, {-.08, .065}, {-.08, .085}, {.25, .09}, {.25, .11}, {.55, .12}}, 8, .03, BRASS, BRASS, WOOD, WOOD, BRASS);
      s.bone("eye", "tube", v(0, 1, 0));
      s.disc(v(0, 1.087, .54), v(0, .16, 1), .1, .02, 5, STAR);
      // a cushion for one who is not yet tall
      s.bone("cushion", "root", v(0, 0, 0));
      s.box(-.32, 0, -1.05, .32, .16, -.5, mat(Sculpt.CLOTH, 0, .1, 0x6a3a52, 0x5c3247, 0x78445e));
   }

   /** A house on a far crag, a lit window in it. */
   private static void window(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("far", "root", v(0, 0, 0));
      for (int i = 0; i < 9; i++) {
         double x = -9 + i * 2.2, h = 3 + 5 * hash(i, 1, 3);
         s.shard(v(x, 2, 0), v(x + 1, -8 - h * 2, 1), 5, FAR);
      }
      s.box(-3, 1, -2, 3, 6, 2, FAR);
      s.bar(v(-3.6, 5.8, 0), v(0, 9, 0), v(0, 0, 1), 5, .5, FAR);
      s.bar(v(3.6, 5.8, 0), v(0, 9, 0), v(0, 0, 1), 5, .5, FAR);
      s.bone("lit", "root", v(0, 3.6, 0));
      s.box(-.9, 2.6, -2.2, .9, 4.8, -2.05, FLAME);
      s.box(-.1, 2.5, -2.3, .1, 4.9, -2.1, FAR);
      s.box(-1, 3.7, -2.3, 1, 3.85, -2.1, FAR);
   }

   /** What a hand finds on a wheel: never drawn, the wheel is. */
   private static void grip(SculptProps s) {
      s.bone("grip", "root", v(0, 0, 0));
      s.box(-1, 8, -1, 1, 10, 1, WOOD);
   }
}
