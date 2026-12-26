package com.sololeveling;

import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.sub;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/**
 * The bodies of the Kiln Village. Each is carved once and coloured as its clay is: wet, drying, baked, and for the Potter glazed.
 * What only one state has (drops, cracks, a lost hand) is added to the same carving, so the states cannot drift apart.
 */
final class GateD1Bodies {
   static final Mat INK = mat(Sculpt.CLOTH, 0, 0, 0x14110f, 0x0e0c0b), EMBER = mat(Sculpt.GLOW, 4, 0, 0xffa038), CRACK = mat(Sculpt.GLOW, 3, 0, 0xffa838), HEAT = mat(Sculpt.GLOW, 3.4, 0, 0xff8a2c, 0xffa848, 0xff7420),
      KBRICK = mat(Sculpt.BRICK, 0, .08, 0x96503a, 0x844430, 0xa86248, 0x6e3828), SOOT = mat(Sculpt.BRICK, 0, .05, 0x4a3430, 0x3e2b28, 0x583e38), OLDIRON = mat(Sculpt.METAL, 0, .5, 0x4c4642, 0x403a37, 0x58514c),
      DARKW = mat(Sculpt.PLANK, 0, .1, 0x43301f, 0x392819, 0x4d3826), LEATHER = mat(Sculpt.CLOTH, 0, .1, 0x5a3a26, 0x4d3120, 0x67442e), LINEN = mat(Sculpt.STAINED, 0, .05, 0xb8a88c, 0xaa9a7e, 0xc6b69a),
      GLAZE = mat(Sculpt.METAL, 0, .8, 0x2c549c, 0x264a8c, 0x3a64ac), WIRE = mat(Sculpt.GLOW, 5, 0, 0x9adfff), STONEW = mat(Sculpt.TILE, 0, .4, 0x7c7a78, 0x6e6c6a, 0x8a8886), WATER = mat(Sculpt.METAL, .1, 1, 0x4a7088, 0x5a8098),
      JUG = mat(Sculpt.ROCK, 0, .15, 0xc0623a, 0xae5330, 0xd17a4c), BONEW = mat(Sculpt.CLOTH, 0, .1, 0xc4b498, 0xb6a68a);

   /** One state of clay: its colour, the darker of it, and what lies on it (gloss, dust, cracks, painting). */
   record Clay(Mat a, Mat b, Mat on, int state) {
      boolean wet() {
         return this.state == 0;
      }

      boolean dry() {
         return this.state == 1;
      }

      boolean fired() {
         return this.state == 2;
      }

      boolean china() {
         return this.state == 3;
      }
   }

   static final Clay WET = new Clay(mat(Sculpt.CLOTH, 0, .9, 0x59616e, 0x4e5562, 0x66707e), mat(Sculpt.CLOTH, 0, .9, 0x434955, 0x3a404b, 0x4e5562), mat(Sculpt.CLOTH, .12, 1, 0xa8bace, 0x98aac0), 0),
      DRY = new Clay(mat(Sculpt.ROCK, 0, 0, 0xa89a84, 0x9c8e78, 0xb5a791), mat(Sculpt.ROCK, 0, 0, 0x877a67, 0x7b6e5c, 0x938672), mat(Sculpt.ROCK, 0, 0, 0xcabda6, 0xbeb19a), 1),
      FIRED = new Clay(mat(Sculpt.ROCK, 0, .15, 0xc9643a, 0xb65630, 0xdb7d4c), mat(Sculpt.ROCK, 0, .1, 0x8c442c, 0x7c3a25, 0x9b5136), CRACK, 2),
      CHINA = new Clay(mat(Sculpt.METAL, .06, 1, 0xeef2f4, 0xe2e8ec, 0xfafcfd), mat(Sculpt.METAL, .04, 1, 0xd2dce4, 0xc6d0da, 0xdee6ec), mat(Sculpt.METAL, .05, .8, 0x2450a8, 0x1c4294, 0x3060bc), 3);

   private GateD1Bodies() {
   }

   /** The clay a shape's name ends in: nothing is wet, then {@code _dry}, {@code _fired}, {@code _china}. */
   static Clay clay(String name) {
      return name.endsWith("_dry") ? DRY : name.endsWith("_fired") ? FIRED : name.endsWith("_china") ? CHINA : WET;
   }

   // ---------------------------------------------------------------- tools

   /** A vessel: staves between circles, each {radius, height}, about a middle. */
   static void turned(SculptProps s, double x, double z, double[][] p, int staves, double thick, Mat a, Mat b) {
      for (int i = 0; i + 1 < p.length; i++) {
         for (int k = 0; k < staves; k++) {
            double q = Math.PI * 2 * (k + (i & 1) * .5) / staves, c = Math.cos(q), e = Math.sin(q), r = Math.max(p[i][0], p[i + 1][0]);
            s.bar(v(x + c * p[i][0], p[i][1], z + e * p[i][0]), v(x + c * p[i + 1][0], p[i + 1][1], z + e * p[i + 1][0]), v(-e, 0, c), 2 * Math.PI * r / staves * 1.06, thick, (k * 7 + i * 3) % 5 == 0 ? b : a);
         }
      }
   }

   /** A crack that runs zigzag from one place to another, or a painted vine on china. */
   static void crack(SculptProps s, double[] a, double[] b, double wide, int parts, int seed, Mat m) {
      double[] last = a, side = Sculpt.norm(Sculpt.cross(sub(b, a), v(0, 0, 1)));
      for (int i = 1; i <= parts; i++) {
         double k = i == parts ? 0 : (Sculpt.hash(seed, i, 3) - .5) * wide * 7;
         double[] p = mix(a, b, i / (double)parts);
         p = v(p[0] + side[0] * k, p[1] + side[1] * k, p[2]);
         s.limb(last, p, wide, m);
         if (i < parts && Sculpt.hash(seed, i, 4) < .5) {
            double[] to = v(p[0] + side[0] * k * 1.6 + wide * 2, p[1] - wide * 3, p[2]);
            s.limb(p, to, wide * .7, m);
         }
         last = p;
      }
   }

   /** Drops that hang from a line: only wet clay has them. */
   static void drops(SculptProps s, double[] a, double[] b, int many, double wide, double most, int seed, Mat m) {
      for (int i = 0; i < many; i++) {
         double[] p = mix(a, b, (i + .5) / many);
         double l = most * (.35 + .65 * Sculpt.hash(i, seed, 8));
         s.limb(p, v(p[0], p[1] - l, p[2]), wide, m);
         s.box(p[0] - wide * .75, p[1] - l - wide * 1.2, p[2] - wide * .75, p[0] + wide * .75, p[1] - l + wide * .3, p[2] + wide * .75, m);
      }
   }

   private static String side(int s) {
      return s < 0 ? "L" : "R";
   }

   // ---------------------------------------------------------------- the neighbour

   /** A person as thumbs make one. Bones: pool, legL/R, body, head, armL/R, foreL/R, apron, shawl, drip. */
   static void neighbour(SculptProps s, Clay c, boolean sitting) {
      if (!sitting) {
         s.bone("pool", "root", v(0, 0, 0));
         s.disc(v(0, .5, 0), v(0, 1, 0), 11, 1, 7, c.b);
         s.disc(v(-1, 1.2, 1), v(0, 1, 0), 8, 1, 6, c.a);
         s.disc(v(1, 1.8, -1), v(0, 1, 0), 4, 1, 5, c.wet() ? c.on : c.b);
      }
      for (int k = -1; k <= 1; k += 2) {
         s.bone("leg" + side(k), "root", v(k * 2.4, 13, 0));
         s.limb(v(k * 2.4, 13.5, 0), v(k * 2.8, 6, .4), 4.6, c.b);
         s.limb(v(k * 2.8, 7, .4), v(k * 3, 1, 0), c.wet() ? 5.4 : 4.6, c.a);
         s.box(k * 3 - 2.7, 0, -2.4, k * 3 + 2.7, 2.4, 4.6, c.b);
         if (c.wet()) {
            s.box(k * 3 - 3.4, 0, -3.2, k * 3 + 3.4, 1.1, 5.4, c.a);
         } else if (c.fired()) {
            crack(s, v(k * 3, 10, 2.9), v(k * 3.2, 2, 2.6), .5, 4, 5 + k, c.on);
         }
      }
      s.bone("body", "root", v(0, 13, 0));
      s.bar(v(0, 12, 0), v(0, 18, .3), v(1, 0, 0), 9, 6, c.b);
      s.bar(v(0, 16.5, 0), v(0, 25.4, .5), v(1, 0, 0), 11, 6.4, c.a);
      s.bar(v(0, 17, 3), v(0, 24, 4), v(1, 0, 0), 7, 1.2, c.a);
      // the seam where its two halves were pressed together, and the marks of the thumbs that did it
      s.limb(v(0, 13, 3.6), v(0, 25, 4.8), .7, c.b);
      for (int i = 0; i < 6; i++) {
         int k = (i & 1) * 2 - 1;
         s.box(k * 2.6 - 1, 14.4 + i * 1.7, 3.3 + i * .18, k * 2.6 + 1, 15.6 + i * 1.7, 4 + i * .2, c.b);
      }
      for (int k = -1; k <= 1; k += 2) {
         s.limb(v(k * 3.6, 24.6, 0), v(k * 6.8, 23, .3), 5, c.a);
         if (c.wet()) {
            s.bar(v(k * 4, 26.6, .8), v(k * 6.6, 25.4, .8), v(0, 0, 1), 3, .5, c.on);
         }
      }
      if (c.fired()) {
         crack(s, v(-3.4, 25, 4.8), v(1.8, 14, 4.2), .6, 7, 11, c.on);
         crack(s, v(3.8, 22, 4.4), v(2, 12.6, 3.6), .5, 5, 23, c.on);
         crack(s, v(2.6, 25, -3.6), v(-2.4, 13, -3.4), .6, 7, 31, c.on);
      }
      s.bone("apron", "body", v(0, 17, 4));
      s.bar(v(0, 22, 4.7), v(0, 16, 4.6), v(1, 0, 0), 6.4, .7, c.dry() ? DRY.on : c.fired() ? FIRED.b : LINEN);
      s.bar(v(0, 16.5, 4.5), v(0, 6.4, 5.2), v(1, 0, 0), 9, .7, c.dry() ? DRY.on : c.fired() ? FIRED.b : LINEN);
      s.box(-5.6, 15.6, -3.6, 5.6, 16.8, 4.9, c.fired() ? SOOT : LEATHER);
      s.bone("shawl", "body", v(0, 24, 0));
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(k * 1, 26.8, 0), v(k * 8.4, 20.6, 0), v(0, 0, 1), 9.4, 1.1, c.dry() ? DRY.b : c.fired() ? FIRED.b : LEATHER);
         s.bar(v(k * 4.2, 25, 4.6), v(k * 1.2, 16.6, 5.2), v(1, 0, 0), 4.4, .8, c.dry() ? DRY.b : c.fired() ? FIRED.b : LEATHER);
      }
      s.bone("head", "body", v(0, 25.4, .4));
      s.limb(v(0, 24.6, .3), v(0, 27.6, .6), 3.6, c.b);
      s.box(-3.5, 26.8, -3, 3.5, 34, 3.6, c.a);
      s.box(-2.9, 33.6, -2.4, 2.9, 35.2, 2.8, c.a);
      s.box(-3.9, 30.6, -3.2, 3.9, 32.4, 3.2, c.a);
      s.limb(v(0, 27.4, 3.8), v(0, 34.6, 3.2), .55, c.b);
      for (int k = -1; k <= 1; k += 2) {
         // no face but two marks of a thumb
         s.box(k * 1.75 - 1.1, 29.8, 3.3, k * 1.75 + 1.1, 32.2, 3.9, INK);
         s.box(k * 1.75 - 1.4, 32, 3.4, k * 1.75 + 1.4, 32.9, 4.2, c.b);
         s.box(k * 1.75 - .45, 30.4, 3.6, k * 1.75 + .45, 31.3, 4.15, c.wet() ? c.on : c.dry() ? DRY.b : EMBER);
         if (c.wet()) {
            s.limb(v(k * 1.75, 30, 4), v(k * 2, 27.6, 3.9), .45, c.on);
         }
      }
      if (c.fired()) {
         crack(s, v(3.2, 34.6, 3.5), v(-.6, 27.4, 4), .45, 4, 7, c.on);
      } else if (c.wet()) {
         s.box(-2.6, 34.7, -1.6, 1, 35.5, 1.6, c.on);
      }
      for (int k = -1; k <= 1; k += 2) {
         s.bone("arm" + side(k), "body", v(k * 6.6, 23.4, 0));
         s.limb(v(k * 6.6, 24, 0), v(k * 7.6, 17, 0), 3.8, c.a);
         s.bone("fore" + side(k), "arm" + side(k), v(k * 7.6, 17.4, 0));
         boolean lost = c.fired() && k < 0;
         s.limb(v(k * 7.6, 18, 0), v(k * 8, lost ? 13.4 : 10.6, 1), 5, c.a);
         s.limb(v(k * 7.7, 16.6, .2), v(k * 8, 12.4, .8), 5.6, c.b);
         if (lost) {
            // it broke off in the heat
            s.disc(v(-8, 12.8, .9), v(.2, 1, 0), 2.3, .8, 4, c.on);
            s.shard(v(-8.8, 13, 1), v(-9.4, 10.6, 1.4), 1.6, c.b);
         } else if (c.fired()) {
            // and this one it snaps to an edge
            s.shard(v(8, 11.6, 1), v(8.6, 1.6, 2), 3.2, c.a);
            s.limb(v(8.1, 10.4, 2.4), v(8.5, 3.4, 2.7), .5, c.on);
         } else {
            s.box(k * 8 - 3, 6.6, -1.4, k * 8 + 3, 11.2, 3.6, c.a);
            for (int f = 0; f < 4; f++) {
               s.limb(v(k * 8 - 2.1 + f * 1.4, 7, 2.6), v(k * 8 - 2.1 + f * 1.5, 3.6 + (f == 0 || f == 3 ? .8 : 0), 3.6), 1.35, c.b);
            }
            s.limb(v(k * 8 - k * 2.6, 9.4, 3), v(k * 8 - k * 3.6, 6.4, 4.4), 1.6, c.b);
         }
         if (c.wet()) {
            drops(s, v(k * 7.2, 15, -1), v(k * 8.6, 14, 2), 3, .7, 4.5, 3 + k, c.a);
            s.bar(v(k * 9.6, 19, 1), v(k * 10.2, 12, 1.4), v(0, 0, 1), 1.4, .5, c.on);
         } else if (c.dry()) {
            crack(s, v(k * 7.6, 22, 2), v(k * 8, 12, 3.5), .35, 4, 17 + k, c.b);
         }
      }
   }

   // ---------------------------------------------------------------- the crock

   /** A storage jar with somebody in it. Bones: roll (the middle), lid, eyes, legL/R, armL/R, coals. */
   static void crock(SculptProps s, Clay c) {
      for (int k = -1; k <= 1; k += 2) {
         s.bone("leg" + side(k), "root", v(k * 4, 7, 0));
         s.limb(v(k * 4, 8, 0), v(k * 4.6, 2.4, .4), 4.4, c.b);
         s.box(k * 4.6 - 2.8, 0, -2.6, k * 4.6 + 2.8, 2.6, 5, c.a);
      }
      s.bone("roll", "root", v(0, 16, 0));
      double[][] p = {{6.2, 5}, {9.2, 8.4}, {11.2, 13}, {11.6, 17.4}, {10.4, 21.6}, {8, 24.6}, {7.4, 26}, {8.6, 27.6}};
      turned(s, 0, 0, p, 12, 1.6, c.a, c.b);
      s.disc(v(0, 5.4, 0), v(0, 1, 0), 6.4, 1.4, 6, c.b);
      s.ring(v(0, 15.2, 0), v(0, 1, 0), 12.2, .9, 1.4, 14, c.b, 0);
      s.ring(v(0, 21, 0), v(0, 1, 0), 11.2, .9, 1.1, 14, c.china() ? c.on : c.b, 0);
      // a pattern someone combed in once
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12, b = a + .26;
         s.limb(v(Math.cos(a) * 12, 16.6, Math.sin(a) * 12), v(Math.cos(b) * 11.8, 19.8, Math.sin(b) * 11.8), .7, c.b);
      }
      for (int k = -1; k <= 1; k += 2) {
         s.ring(v(k * 11.6, 20, 0), v(0, 0, 1), 2.8, 1.3, 1.5, 7, c.b, 0);
      }
      // inside: the dark, and knees drawn up in it
      s.disc(v(0, 23.4, 0), v(0, 1, 0), 7, .8, 6, INK);
      s.box(-4.4, 22.8, 1, -.8, 25.4, 5, c.b);
      s.box(.8, 22.8, 1, 4.4, 25.4, 5, c.b);
      s.bone("eyes", "roll", v(0, 26, 0));
      s.box(-3.4, 24, -4, 3.4, 27.6, 1.4, c.b);
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * 1.8 - 1, 25.2, 1, k * 1.8 + 1, 27, 1.8, c.fired() ? EMBER : c.wet() ? c.on : LINEN);
      }
      s.bone("coals", "roll", v(0, 22, 0));
      if (c.fired()) {
         for (int i = 0; i < 9; i++) {
            double a = i * 2.4, r = 1.6 * Math.sqrt(i);
            s.box(Math.cos(a) * r - 1, 23.6, Math.sin(a) * r - 1, Math.cos(a) * r + 1, 25 + Sculpt.hash(i, 1, 1), Math.sin(a) * r + 1, i % 3 == 0 ? SOOT : HEAT);
         }
      }
      s.bone("lid", "roll", v(0, 28, -8));
      s.disc(v(0, 28.6, 0), v(0, 1, 0), 9.6, 1.8, 8, c.a);
      s.disc(v(0, 30, 0), v(0, 1, 0), 6.6, 1.6, 6, c.b);
      s.disc(v(0, 31.4, 0), v(0, 1, 0), 2.6, 2.4, 4, c.a);
      s.ring(v(0, 28.6, 0), v(0, 1, 0), 9.4, 1, 1, 12, c.b, 0);
      for (int k = -1; k <= 1; k += 2) {
         s.bone("arm" + side(k), "roll", v(k * 10.6, 22, 2));
         s.limb(v(k * 10, 22.4, 1), v(k * 14, 16, 4), 3.4, c.a);
         s.limb(v(k * 14, 16.6, 4), v(k * 12.6, 10.4, 8), 4, c.a);
         s.box(k * 12.6 - 2.4, 7.4, 6.4, k * 12.6 + 2.4, 11, 10.6, c.b);
         for (int f = 0; f < 3; f++) {
            s.limb(v(k * 12.6 - 1.5 + f * 1.5, 8, 10), v(k * 12.6 - 1.5 + f * 1.6, 5, 10.8), 1.3, c.a);
         }
      }
      s.bone("drip", "roll", v(0, 16, 0));
      if (c.wet()) {
         for (int i = 0; i < 9; i++) {
            double a = i * .7 + .2, r = 11.4;
            double[] at = v(Math.cos(a) * r, 13 - 3 * Sculpt.hash(i, 2, 5), Math.sin(a) * r);
            s.limb(v(at[0], 22 - 5 * Sculpt.hash(i, 1, 5), at[2]), at, 1.2, c.a);
            s.box(at[0] - .9, at[1] - 1.4, at[2] - .9, at[0] + .9, at[1] + .4, at[2] + .9, c.on);
         }
         s.bar(v(-5, 20, 10.6), v(-6.4, 13, 10.6), v(1, 0, .5), 1.6, .8, c.on);
      } else if (c.fired()) {
         for (int i = 0; i < 6; i++) {
            double a = i * 1.05 + .35, b = a + .5 * (Sculpt.hash(i, 5, 5) - .5);
            double[] from = v(Math.cos(a) * 10, 23, Math.sin(a) * 10), mid = v(Math.cos(b) * 12.3, 16.6, Math.sin(b) * 12.3), to = v(Math.cos(a) * 9.6, 7.6, Math.sin(a) * 9.6);
            s.limb(from, mid, .7, c.on);
            s.limb(mid, to, .7, c.on);
            s.limb(mid, v(Math.cos(b + .3) * 12.1, 13.6, Math.sin(b + .3) * 12.1), .55, c.on);
         }
      } else if (c.dry()) {
         for (int i = 0; i < 5; i++) {
            double a = i * 1.25;
            s.limb(v(Math.cos(a) * 10.4, 22.4, Math.sin(a) * 10.4), v(Math.cos(a + .15) * 12.2, 15.6, Math.sin(a + .15) * 12.2), .5, c.b);
         }
      }
   }

   // ---------------------------------------------------------------- the Water Carrier

   /** Bones: legL/R, body, head, armL/R, yoke, jarL/R, waterL/R. */
   static void carrier(SculptProps s, Clay c) {
      for (int k = -1; k <= 1; k += 2) {
         s.bone("leg" + side(k), "root", v(k * 3.8, 18, 0));
         s.limb(v(k * 3.8, 19, 0), v(k * 4.6, 9, .8), 7, c.b);
         s.limb(v(k * 4.6, 10, .8), v(k * 4.8, 1.6, 0), 7.6, c.a);
         s.box(k * 4.8 - 4, 0, -3.6, k * 4.8 + 4, 3.2, 6.6, c.b);
         if (c.wet()) {
            drops(s, v(k * 4 - 2, 9, 4), v(k * 4 + 3, 9, 4), 3, .9, 5, 2 + k, c.a);
         }
      }
      s.bone("body", "root", v(0, 18, 0));
      s.bar(v(0, 17, 0), v(0, 26, .5), v(1, 0, 0), 14, 9, c.b);
      s.bar(v(0, 24, 0), v(0, 37, 2), v(1, 0, 0), 18, 10.6, c.a);
      s.bar(v(0, 25, 5.4), v(0, 35, 7.2), v(1, 0, 0), 12, 1.8, c.a);
      s.limb(v(0, 19, 5), v(0, 36, 8), 1, c.b);
      s.box(-7.8, 22, -5, 7.8, 24, 6, LEATHER);
      s.bar(v(0, 22.6, 6), v(0, 9, 7.4), v(1, 0, 0), 11, 1, c.fired() ? FIRED.b : LINEN);
      for (int k = -1; k <= 1; k += 2) {
         s.limb(v(k * 6, 35.6, 1.4), v(k * 11, 33.6, 1.4), 7.6, c.a);
         if (c.fired()) {
            crack(s, v(k * 7, 35, 6.4), v(k * 2, 24, 6), .8, 6, 40 + k, c.on);
            crack(s, v(k * 6, 34, -4.8), v(k * 1, 20, -4.8), .8, 6, 45 + k, c.on);
         } else if (c.wet()) {
            s.bar(v(k * 6, 39.4, 2), v(k * 11, 37.2, 2), v(0, 0, 1), 4, .7, c.on);
         }
      }
      s.bone("head", "body", v(0, 36, 3));
      s.limb(v(0, 35, 2.6), v(0, 39, 4.4), 6, c.b);
      s.box(-4.6, 37.6, .6, 4.6, 46.4, 8.6, c.a);
      s.box(-4, 45.8, 1.2, 4, 48, 7.6, c.b);
      s.limb(v(0, 38.2, 8.8), v(0, 47.6, 8), .8, c.b);
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * 2.3 - 1.3, 41, 8.3, k * 2.3 + 1.3, 44, 9, INK);
         s.box(k * 2.3 - .6, 41.8, 8.7, k * 2.3 + .6, 43, 9.3, c.fired() ? EMBER : c.wet() ? c.on : DRY.b);
         s.bone("arm" + side(k), "body", v(k * 11, 34, 1));
         s.limb(v(k * 11, 34.6, 1), v(k * 16.4, 37, 2), 5.6, c.a);
         s.limb(v(k * 16.4, 36, 2), v(k * 15.4, 44.4, 1), 6, c.a);
         s.box(k * 15.4 - 3.4, 43.4, -3, k * 15.4 + 3.4, 47.6, 4, c.b);
         if (c.wet()) {
            drops(s, v(k * 12, 33, 2), v(k * 17, 34, 2), 3, .9, 5, 9 + k, c.a);
         }
      }
      s.bone("yoke", "body", v(0, 42, -1));
      s.limb(v(-29, 41.6, -1), v(29, 41.6, -1), 3, DARKW);
      s.limb(v(-14, 42.4, -1), v(14, 42.4, -1), 4, DARKW);
      for (int k = -1; k <= 1; k += 2) {
         s.ring(v(k * 27, 41.6, -1), v(1, 0, 0), 2.4, .8, 1.6, 7, OLDIRON, 0);
         String jar = "jar" + side(k);
         s.bone(jar, "yoke", v(k * 27, 40, -1));
         for (int f = 0; f < 3; f++) {
            double a = f * 2.094 + .5;
            s.limb(v(k * 27, 40.4, -1), v(k * 27 + Math.cos(a) * 6.6, 29, -1 + Math.sin(a) * 6.6), .8, LINEN);
         }
         turned(s, k * 27, -1, new double[][] {{4.2, 11}, {7.8, 14.6}, {9.2, 19.4}, {8.4, 24}, {5.8, 27.4}, {7, 29.6}}, 10, 1.3, c.fired() ? FIRED.a : JUG, c.fired() ? FIRED.b : FIRED.b);
         s.disc(v(k * 27, 11.4, -1), v(0, 1, 0), 4.6, 1.4, 5, FIRED.b);
         s.ring(v(k * 27, 21, -1), v(0, 1, 0), 9.6, .8, 2, 12, GLAZE, 0);
         s.bone("water" + side(k), jar, v(k * 27, 28, -1));
         if (!c.fired()) {
            s.disc(v(k * 27, 28.4, -1), v(0, 1, 0), 5.8, .8, 6, WATER);
         }
      }
   }

   // ---------------------------------------------------------------- the Likeness

   /** A hunter, thrown well and quickly. Bones: legL/R, shinL/R, body, head, armL/R, foreL/R, sword, cape, cape2. */
   static void likeness(SculptProps s, Clay c) {
      for (int k = -1; k <= 1; k += 2) {
         s.bone("leg" + side(k), "root", v(k * 1.9, 12, 0));
         s.limb(v(k * 1.9, 12.4, 0), v(k * 2, 6, .2), 3.6, c.b);
         s.bone("shin" + side(k), "leg" + side(k), v(k * 2, 6.2, .2));
         s.limb(v(k * 2, 6.6, .2), v(k * 2, .8, 0), 3.2, c.a);
         s.box(k * 2 - 1.8, 0, -1.8, k * 2 + 1.8, 1.6, 3, c.b);
         s.box(k * 2 - 2, 4, -1.8, k * 2 + 2, 6.4, 2.2, c.b);
      }
      s.bone("body", "root", v(0, 12, 0));
      s.bar(v(0, 11.6, 0), v(0, 17, 0), v(1, 0, 0), 6.6, 3.8, c.b);
      s.bar(v(0, 16.4, 0), v(0, 24, 0), v(1, 0, 0), 8.4, 4.4, c.a);
      s.bar(v(0, 17, 2), v(0, 23, 2.4), v(1, 0, 0), 6.4, 1, c.a);
      s.box(-4, 12.6, -2.3, 4, 14, 2.4, c.b);
      s.limb(v(-3.6, 23.4, 2.6), v(3.4, 14, 2.6), 1.1, c.b);
      s.box(-1, 12.4, 2, 1, 14.2, 2.8, c.on);
      s.bone("head", "body", v(0, 24, 0));
      s.box(-2.8, 25, -2.8, 2.8, 31, 2.6, c.a);
      s.box(-3.6, 24.4, -3.6, 3.6, 32, 1.6, c.b);
      s.box(-3.6, 30.6, 1, 3.6, 32.2, 3.8, c.b);
      s.box(-3.7, 25, 1, -2.7, 31, 3.4, c.b);
      s.box(2.7, 25, 1, 3.7, 31, 3.4, c.b);
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * 1.3 - .7, 27.6, 2.5, k * 1.3 + .7, 28.8, 3, c.fired() ? EMBER : c.on);
         s.bone("arm" + side(k), "body", v(k * 5.4, 23, 0));
         s.limb(v(k * 5.4, 23.6, 0), v(k * 6, 17.6, 0), 3, c.a);
         s.box(k * 5.6 - 2.2, 21.4, -2.2, k * 5.6 + 2.2, 25, 2.2, c.b);
         s.bone("fore" + side(k), "arm" + side(k), v(k * 6, 17.8, 0));
         s.limb(v(k * 6, 18, 0), v(k * 6.2, 12.6, .6), 2.8, c.a);
         s.box(k * 6.2 - 1.6, 10.8, -1, k * 6.2 + 1.6, 13.4, 2.2, c.b);
      }
      s.bone("sword", "foreR", v(6.2, 12, .6));
      s.limb(v(6.2, 12, -1.6), v(6.2, 12, 4), 1.1, c.b);
      s.box(3.8, 11.2, 3.6, 8.6, 12.8, 4.8, c.b);
      s.box(5.7, 11, 4.6, 6.7, 13, 19, c.a);
      s.box(5.9, 11.4, 19, 6.5, 12.6, 21, c.a);
      s.box(5.6, 11.8, 4.8, 6.8, 12.2, 18, c.on);
      s.bone("cape", "body", v(0, 24, -2.4));
      s.bar(v(0, 24.6, -2.6), v(0, 13.6, -4.4), v(1, 0, 0), 8.6, .8, c.b);
      s.bone("cape2", "cape", v(0, 14, -4.3));
      s.bar(v(0, 14.4, -4.3), v(0, 4, -5.6), v(1, 0, 0), 9.6, .8, c.a);
      for (int i = 0; i < 4; i++) {
         s.box(-4.6 + i * 2.5, 2.6 - (i & 1), -6.1, -2.9 + i * 2.5, 5, -5.2, c.a);
      }
      if (c.fired()) {
         crack(s, v(-3, 23, 2.9), v(2, 14.6, 2.9), .5, 5, 61, c.on);
         crack(s, v(2.6, 31.6, 3.9), v(-1.4, 25.6, 3), .4, 3, 62, c.on);
         crack(s, v(2, 22, -3.6), v(-1.6, 14, -4.9), .5, 5, 63, c.on);
      } else if (c.wet()) {
         s.box(-2.4, 32, -2, 1.6, 32.7, .8, c.on);
         drops(s, v(-4, 13, -5), v(4, 13, -5), 4, .6, 3, 64, c.a);
      }
   }

   // ---------------------------------------------------------------- the Potter

   private static final double[][] SKIRT = {{16, 8}, {17.6, 11}, {18, 14}, {17, 17}, {15, 20}, {12.6, 23}, {10.4, 26}, {8.8, 29}, {8.2, 32}};
   private static final double[][] HOOD = {{10.6, 63}, {11.4, 66}, {11, 70}, {9.4, 74}, {7.2, 78}, {5.4, 82}, {4.4, 87}, {4.2, 92}, {5.6, 95}};

   /**
    * The Potter (tools/GateConceptD1.java). Bones: lean (all but the wheel's point), wheel, skirt0 to skirt2, body, apron, head,
    * hood, flue, armL/R, foreL/R, handL/R, fingL/R, wire, thinL/R, holdL/R, jug, bowl, drip.
    */
   static void potter(SculptProps s, Clay c) {
      boolean china = c.china();
      Mat trim = china ? c.on : GLAZE;
      s.bone("wheel", "root", v(0, 0, 0));
      s.shard(v(0, 5, 0), v(0, -1, 0), 6, OLDIRON);
      s.disc(v(0, 4.6, 0), v(0, 1, 0), 21, 3.4, 9, STONEW);
      s.ring(v(0, 4.6, 0), v(0, 1, 0), 21, 1.6, 4.4, 18, OLDIRON, 0);
      s.disc(v(0, 6.8, 0), v(0, 1, 0), 18, 1.6, 8, c.b);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * i / 3;
         s.limb(v(Math.cos(a) * 9, 2.4, Math.sin(a) * 9), v(Math.cos(a) * 19, 2.6, Math.sin(a) * 19), 2, OLDIRON);
      }
      if (c.wet()) {
         for (int i = 0; i < 15; i++) {
            double a = Math.PI * 2 * i / 15 + .2 * Sculpt.hash(i, 2, 2), r = 19.4 + Sculpt.hash(i, 1, 2) * 1.6;
            s.limb(v(Math.cos(a) * r, 7, Math.sin(a) * r), v(Math.cos(a) * (r + 2), 5 - 4 * Sculpt.hash(i, 3, 2), Math.sin(a) * (r + 2)), 1.6, c.a);
         }
      }
      s.bone("lean", "root", v(0, 7, 0));
      for (int i = 0; i < SKIRT.length; i++) {
         if (i % 3 == 0) {
            s.bone("skirt" + i / 3, i == 0 ? "lean" : "skirt" + (i / 3 - 1), v(0, SKIRT[i][1] - 1.6, 0));
         }
         s.disc(v(0, SKIRT[i][1], 0), v(.02 * (i % 3 - 1), 1, 0), SKIRT[i][0], 3.4, 8, i % 2 == 0 ? c.a : c.b);
         if (i % 2 == 1) {
            if (c.wet()) {
               s.ring(v(0, SKIRT[i][1] + 1, 0), v(0, 1, 0), SKIRT[i][0] - .1, .7, .7, 16, c.on, .55);
            } else if (china) {
               s.ring(v(0, SKIRT[i][1], 0), v(0, 1, 0), SKIRT[i][0] + .1, .6, 1.4, 18, c.on, 0);
            } else {
               for (int k = 0; k < 7; k++) {
                  double a = k * .9 + i, r = SKIRT[i][0] + .15, up = SKIRT[i][1];
                  if (c.fired()) {
                     double rr = SKIRT[Math.max(0, i - 1)][0] + .2, b = a + .16;
                     s.limb(v(Math.cos(a) * r, up + 1.6, Math.sin(a) * r), v(Math.cos(b) * rr, up - 4, Math.sin(b) * rr), .8, c.on);
                  }
               }
            }
         }
      }
      s.bone("body", "skirt2", v(0, 32, 0));
      s.bar(v(0, 32, 0), v(0, 47, 1), v(1, 0, 0), 17, 11, c.a);
      s.bar(v(0, 40, 0), v(0, 51, 0), v(1, 0, 0), 23, 12, c.a);
      s.bar(v(0, 34, 5.6), v(0, 49, 6.8), v(1, 0, 0), 13, 2, c.b);
      for (int k = -1; k <= 1; k += 2) {
         s.limb(v(k * 7, 51, 0), v(k * 14, 47, 0), 9, c.a);
         if (c.wet()) {
            s.bar(v(k * 11, 52, 1), v(k * 16, 49, 1), v(0, 0, 1), 7, 1.2, c.on);
         } else if (c.fired()) {
            crack(s, v(k * 9, 51, 7), v(k * 3, 36, 7.8), .8, 6, 70 + k, c.on);
            crack(s, v(k * 9, 50, -6.4), v(k * 2, 34, -6), .9, 7, 72 + k, c.on);
         } else if (china) {
            crack(s, v(k * 10, 50, 6.8), v(k * 7, 37, 6.4), .7, 6, 74 + k, c.on);
            crack(s, v(k * 9, 50, -6.4), v(k * 3, 34, -6), .8, 7, 76 + k, c.on);
            s.disc(v(k * 14, 48, 5), v(0, 0, 1), 2.6, .8, 4, c.on);
         }
      }
      s.box(-9.4, 31, -7, 9.4, 33.2, 9.6, china ? c.on : LEATHER);
      s.bone("apron", "body", v(0, 32, 8));
      s.bar(v(0, 46, 8), v(0, 31, 8.6), v(1, 0, 0), 12, .9, LEATHER);
      s.bar(v(0, 32, 9), v(0, 11, 18.6), v(1, 0, 0), 14.6, .9, LEATHER);
      s.bar(v(0, 14, 17.7), v(0, 10.4, 19), v(1, 0, 0), 15, 1.2, GLAZE);
      for (int i = -2; i <= 2; i++) {
         double x = i * 3.2;
         s.limb(v(x, 33, 10.4), v(x + .4, 25 - (i & 1) * 3, 13.4), .7, i % 2 == 0 ? OLDIRON : DARKW);
         if (i % 2 == 0) {
            s.box(x - 1, 23.6, 12.6, x + 1.6, 25.6, 14.4, i == 0 ? GLAZE : BONEW);
         }
      }
      // the head: no mouth, two thumb marks and the fire behind them
      s.bone("head", "body", v(0, 52, 1));
      s.limb(v(0, 50, 1), v(0, 57, 2), 6.4, c.b);
      s.box(-5.4, 55, -3, 5.4, 65, 6.4, c.a);
      s.bar(v(0, 64.6, 7), v(0, 55, 7.6), v(1, 0, 0), 8.6, 1.4, c.a);
      s.bar(v(0, 63, 8), v(0, 58.6, 8.8), v(1, 0, 0), 1.6, 1.2, c.b);
      s.bar(v(-2.6, 57, 8), v(2.6, 57, 8), v(0, 1, 0), .5, .5, c.b);
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * 2.9 - 1.5, 59.4, 7.2, k * 2.9 + 1.5, 62.4, 8, INK);
         s.box(k * 2.9 - .8, 60, 7.6, k * 2.9 + .8, 61.6, 8.4, HEAT);
         if (c.wet()) {
            s.limb(v(k * 2.9, 59.6, 8.2), v(k * 3.4, 55.6, 7.8), .6, c.on);
         } else if (c.fired()) {
            crack(s, v(k * 2.9, 59.4, 8.2), v(k * 4, 55, 7.9), .5, 3, 80 + k, c.on);
         } else if (china) {
            s.limb(v(k * 2.9, 59.2, 8.2), v(k * 2.9, 55.2, 8.2), .7, c.on);
            s.limb(v(k * 1.4, 63.4, 8), v(k * 4.4, 63.8, 7.8), .7, c.on);
         }
      }
      s.bone("hood", "head", v(0, 63, 0));
      turned(s, 0, 0, HOOD, 12, 1.4, china ? c.a : KBRICK, china ? c.on : SOOT);
      s.ring(v(0, 64, 0), v(0, 1, 0), 11.6, 1.2, 2, 14, china ? c.on : SOOT, 0);
      s.ring(v(0, 73, 0), v(0, 1, 0), 10.2, .8, 1.4, 14, OLDIRON, 0);
      s.ring(v(0, 84, 0), v(0, 1, 0), 5.4, .8, 1.2, 12, OLDIRON, 0);
      s.bone("flue", "hood", v(0, 93, 0));
      s.disc(v(0, 94, 0), v(0, 1, 0), 4.6, .8, 5, HEAT);
      for (int i = -1; i <= 1; i++) {
         s.box(i * 3 - .8, 67, 10.6, i * 3 + .8, 71 - Math.abs(i), 11.9, HEAT);
      }
      arms(s, c, trim);
      thin(s, c);
   }

   private static void arms(SculptProps s, Clay c, Mat trim) {
      for (int k = -1; k <= 1; k += 2) {
         double[] sh = v(k * 14, 48, 0), el = v(k * 27, 39, 3), wr = v(k * 27, 27, 19);
         s.bone("arm" + side(k), "body", sh);
         s.limb(sh, el, 7.4, c.a);
         s.limb(mix(sh, el, .2), mix(sh, el, .9), 8, c.b);
         s.bone("fore" + side(k), "arm" + side(k), el);
         s.disc(el, v(1, 0, 0), 4.8, 7.4, 5, c.b);
         s.limb(el, wr, 6.6, c.a);
         s.ring(mix(el, wr, .72), sub(wr, el), 4.8, 1, 1.8, 9, trim, 0);
         if (c.wet()) {
            s.bar(v(k * 27, 40, 7), v(k * 27, 33.6, 15.4), v(1, 0, 0), 2, 1.2, c.on);
            drops(s, v(k * 27, 34, 6), v(k * 27, 26, 16), 4, 1.3, 8, 90 + k, c.a);
         } else if (c.fired()) {
            for (int e = -1; e <= 1; e += 2) {
               double[] a = v(k * 27 + e * 3.6, 39, 5), b = v(k * 27 + e * 3.5, 29, 17);
               s.limb(a, mix(a, b, .4), .8, c.on);
               s.limb(mix(a, b, .4), v(k * 27 + e * 3.6, 33.4, 9), .8, c.on);
               s.limb(v(k * 27 + e * 3.6, 33.4, 9), b, .8, c.on);
            }
         } else if (c.china()) {
            for (int i = 0; i < 3; i++) {
               s.ring(mix(el, wr, .2 + i * .16), sub(wr, el), 4.7, .6, .8, 9, c.on, 0);
            }
         }
         double[] h = v(k * 27, 24, 22);
         s.bone("hand" + side(k), "fore" + side(k), wr);
         s.limb(wr, h, 8, c.a);
         s.box(k * 27 - 4.6, 20.6, 19, k * 27 + 4.6, 26, 26, c.a);
         s.limb(v(k * 27 - k * 4, 24, 21), v(k * 27 - k * 8, 20.6, 24.4), 3, c.b);
         s.limb(v(k * 27 - k * 8, 21, 24.4), v(k * 27 - k * 8.4, 17, 26.4), 2.6, c.a);
         s.bone("fing" + side(k), "hand" + side(k), v(k * 27, 22, 25));
         for (int f = 0; f < 4; f++) {
            double x = k * 27 + (f - 1.5) * 2.5, far = f == 0 || f == 3 ? .8 : 0;
            s.limb(v(x, 22.6, 25), v(x, 17 + far, 28.4), 2.3, c.a);
            s.limb(v(x, 17.6 + far, 28.2), v(x, 12.6 + far, 26.4), 2, c.b);
            if (c.china()) {
               s.box(x - .8, 12 + far, 25.6, x + .8, 13.6 + far, 27.8, c.on);
            }
         }
      }
      // between the two hands, when both are before it
      // it hangs from the line of the shoulders, so it goes up and down with the arms
      s.bone("wire", "body", v(0, 48, 0));
      s.limb(v(-26, 21, 27), v(26, 21, 27), .6, WIRE);
      for (int k = -1; k <= 1; k += 2) {
         s.limb(v(k * 26, 18, 27), v(k * 26, 24, 27), 1.7, DARKW);
      }
   }

   private static void thin(SculptProps s, Clay c) {
      for (int k = -1; k <= 1; k += 2) {
         double[] h = v(k * 25.6, 68, -4);
         s.bone("thin" + side(k), "body", v(k * 9, 41, -3));
         s.limb(v(k * 9, 41, -3), v(k * 18, 52, -9), 4.6, c.b);
         s.bone("hold" + side(k), "thin" + side(k), v(k * 18, 52, -9));
         s.disc(v(k * 18, 52, -9), v(0, 0, 1), 3, 4, 4, c.b);
         s.limb(v(k * 18, 52, -9), v(k * 25, 66, -5), 4, c.a);
         s.limb(v(k * 25, 65, -5), h, 5.4, c.a);
         for (int f = 0; f < 4; f++) {
            s.limb(v(h[0] + (f - 1.5) * 1.8, h[1], h[2]), v(h[0] + (f - 1.5) * 3, h[1] + 6, h[2] + 1.6), 1.4, c.a);
         }
         s.bone(k < 0 ? "jug" : "bowl", "hold" + side(k), v(h[0], 74, h[2]));
         if (k < 0) {
            turned(s, h[0], h[2], new double[][] {{2, 74}, {5.4, 78}, {5, 82}, {2.4, 85}, {3.4, 87.4}}, 9, .9, JUG, FIRED.b);
            s.disc(v(h[0], 74.4, h[2]), v(0, 1, 0), 2.6, .8, 4, FIRED.b);
            s.ring(v(h[0] - 5, 82, h[2]), v(0, 0, 1), 2.8, .8, 1, 7, JUG, 0);
         } else {
            turned(s, h[0], h[2], new double[][] {{2.4, 74}, {6.4, 77}, {7, 80}, {6.6, 80.6}}, 9, .9, GLAZE, BONEW);
            s.disc(v(h[0], 74.6, h[2]), v(0, 1, 0), 3, .8, 4, GLAZE);
         }
      }
   }
}
