package com.sololeveling;

import static com.sololeveling.GateB8Shapes.ASH;
import static com.sololeveling.GateB8Shapes.BAS;
import static com.sololeveling.GateB8Shapes.COP;
import static com.sololeveling.GateB8Shapes.COPD;
import static com.sololeveling.GateB8Shapes.EMB;
import static com.sololeveling.GateB8Shapes.HOT;
import static com.sololeveling.GateB8Shapes.OBS;
import static com.sololeveling.GateB8Shapes.OBSD;
import static com.sololeveling.GateB8Shapes.OBSL;
import static com.sololeveling.GateB8Shapes.STEM;
import static com.sololeveling.GateB8Shapes.WHITE;
import static com.sololeveling.GateB8Shapes.WOOD;
import static com.sololeveling.GateB8Shapes.ZINC;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/** Who tends the flower. Sixteenths of a block, feet at 0, faces to the south. */
final class GateB8Bodies {
   private static final Mat LINEN = mat(Sculpt.CLOTH, 0, 0, 0x8c8474, 0x7e7667, 0x9a9282), APRON = mat(Sculpt.CLOTH, 0, .15, 0x5a3c28, 0x4e3322, 0x67462f), GREEN = mat(Sculpt.CLOTH, 0, 0, 0x4a5a3a, 0x405032, 0x556644), STRAW = mat(Sculpt.CLOTH, .02, 0, 0xc0a060, 0xae9053, 0xd0b06e), STRAWD = mat(Sculpt.CLOTH, 0, 0, 0x86703e, 0x786436, 0x957d48),
      WING = mat(Sculpt.PANE, .55, .8, 0xffa860), FUR = mat(Sculpt.CLOTH, .03, 0, 0xc8842e, 0xb87626, 0xd89438), FURD = mat(Sculpt.CLOTH, 0, 0, 0x4a3524, 0x3e2c1e, 0x57402c);

   private GateB8Bodies() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "pruner" -> pruner(s);
         case "waterer" -> waterer(s);
         case "bulb" -> bulb(s);
         case "gardener" -> gardener(s);
         case "bee" -> bee(s);
         default -> {
         }
      }
   }

   private static String side(int d) {
      return d < 0 ? "R" : "L";
   }

   /** A gardener the flow went over and left standing: glass within, clothes without. Its height is {@code k} of a man's, its width {@code w}. */
   private static void body(SculptProps s, double w, double k, Mat shirt, Mat over) {
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "root", v(d * 1.9 * w, 12 * k, 0));
         s.limb(v(d * 1.9 * w, 12.4 * k, 0), v(d * 2.1 * w, 6.6 * k, .4), 2.9 * w, over);
         s.bone("shin" + side(d), "leg" + side(d), v(d * 2.1 * w, 6.6 * k, .4));
         s.limb(v(d * 2.1 * w, 6.9 * k, .4), v(d * 2.2 * w, 1.6, 0), 2.2 * w, OBS);
         s.limb(v(d * 2.1 * w, 5 * k, .3), v(d * 2.2 * w, 1.2, 0), 3 * w, BAS);
         s.box(d * 2.2 * w - 1.5 * w, 0, -1.8, d * 2.2 * w + 1.5 * w, 1.8, 3.2, BAS);
      }
      s.bone("body", "root", v(0, 11.6 * k, 0));
      s.box(-3 * w, 11.4 * k, -1.9 * w, 3 * w, 17 * k, 1.9 * w, shirt);
      s.box(-3.6 * w, 16.6 * k, -2.1 * w, 3.6 * w, 22.4 * k, 2.1 * w, shirt);
      // the apron, and what shows through where the cloth burned away
      s.box(-2.7 * w, 8 * k, 1.8 * w, 2.7 * w, 19.6 * k, 2.6 * w, over);
      s.box(-3.3 * w, 12.8 * k, -2.2 * w, 3.3 * w, 14 * k, 2.8 * w, STRAWD);
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(d * 2 * w, 19.4 * k, 2.2 * w), v(d * 2.2 * w, 22.8 * k, 0), .8, over);
         s.shard(v(d * 2.6 * w, 18 * k, -2 * w), v(d * 4.6 * w, 21.6 * k, -4 * w), 1.6 * w, OBSL);
      }
      s.limb(v(-1.6 * w, 21.4 * k, 2.25 * w), v(.4 * w, 20 * k, 2.4 * w), .5, EMB);
      s.limb(v(.4 * w, 20 * k, 2.4 * w), v(1.2 * w, 21.6 * k, 2.25 * w), .4, EMB);
      s.bone("head", "body", v(0, 22.6 * k, 0));
      s.limb(v(0, 22 * k, 0), v(0, 24.4 * k, 0), 2 * w, OBSD);
      // a face of knapped glass: planes, a brow, two embers
      double y = 23.6 * k;
      s.box(-2.2, y, -2.2, 2.2, y + 5, 1.8, OBS);
      s.bar(v(0, y + .4, 1.4), v(0, y + 4.6, 1.9), v(1, 0, 0), 2.6, 1.4, OBSD);
      s.shard(v(0, y + 2.6, 1.6), v(0, y + 1.4, 3.6), 1.2, OBSL);
      s.bar(v(-2, y + 3.7, 2.1), v(2, y + 3.7, 2.1), v(0, 0, 1), 1, .9, OBSL);
      s.bone("eyes", "head", v(0, y + 2.9, 2));
      s.box(-1.6, y + 2.4, 1.7, -.6, y + 3.1, 2.4, HOT);
      s.box(.6, y + 2.4, 1.7, 1.6, y + 3.1, 2.4, HOT);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("arm" + side(d), "body", v(d * 4 * w, 21.4 * k, 0));
         s.limb(v(d * 3.8 * w, 21.8 * k, 0), v(d * 4.7 * w, 16.4 * k, .4), 2.5 * w, shirt);
         s.bone("fore" + side(d), "arm" + side(d), v(d * 4.7 * w, 16.6 * k, .4));
         s.limb(v(d * 4.7 * w, 16.8 * k, .4), v(d * 4.6 * w, 12.6 * k, 3.4), 1.9 * w, OBS);
         s.box(d * 4.6 * w - 1.2 * w, 11.4 * k, 2.6, d * 4.6 * w + 1.2 * w, 13.6 * k, 5, APRON);
      }
   }

   private static void straw(SculptProps s, double y, double r) {
      s.bone("hat", "head", v(0, y, 0));
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12, c = Math.cos(a), q = Math.sin(a);
         s.bar(v(c * 1.8, y + .4, q * 1.8), v(c * r, y - .7 + .7 * hash(i, 1, 4), q * r), v(-q, 0, c), r * .54, .5, i % 2 == 0 ? STRAW : STRAWD);
      }
      s.box(-2.4, y, -2.4, 2.4, y + 2.6, 2.2, STRAW);
      s.box(-2.6, y + .2, -2.6, 2.6, y + 1, 2.4, GREEN);
   }

   /** Bones blades at the hands with bladeA and bladeB: shears as long as itself, held before it in both hands. */
   private static void pruner(SculptProps s) {
      body(s, .86, 1.14, LINEN, APRON);
      straw(s, 31.6, 5.4);
      double y = 14.4, z = 4.2;
      s.bone("shears", "body", v(0, y, z));
      for (int k = -1; k <= 1; k += 2) {
         s.bone(k < 0 ? "bladeA" : "bladeB", "shears", v(0, y + 1, z + 8));
         s.limb(v(k * 4, y - 1.6, z), v(k * 1, y + .6, z + 6), 1.1, WOOD);
         s.limb(v(k * 1, y + .6, z + 6), v(-k * .8, y + 1.2, z + 10), 1, COPD);
         s.bar(v(-k * .8, y + 1.2, z + 10), v(-k * 1.6, y + 1.8, z + 20), v(1, 0, 0), 1.9, .7, OBSL);
         s.shard(v(-k * 1.5, y + 1.8, z + 19.4), v(-k * .4, y + 2.2, z + 27), 1.8, OBSL);
         s.bar(v(-k * .1, y + 1.3, z + 10), v(-k * .8, y + 1.9, z + 20), v(1, 0, 0), .35, .8, EMB);
      }
      s.disc(v(0, y + 1.6, z + 8), v(0, 1, 0), 1.2, 1.4, 7, COP);
      // cuttings stuck in the belt
      for (int i = 0; i < 4; i++) {
         s.limb(v(-2.6 + i * .5, 15, -2.4), v(-3.6 + i * 1.1, 21 + i % 2 * 2, -4), .4, OBSD);
         s.shard(v(-3.6 + i * 1.1, 21 + i % 2 * 2, -4), v(-3.9 + i * 1.2, 23.4 + i % 2 * 2, -4.6), 1.3, OBSL);
      }
   }

   /** Bone can in both hands, the glow in it a bone of its own; a scarf over the head, short and round. */
   private static void waterer(SculptProps s) {
      body(s, 1.16, .92, GREEN, LINEN);
      s.bone("scarf", "head", v(0, 25, 0));
      s.box(-2.8, 22.4, -2.8, 2.8, 27.6, .6, LINEN);
      s.box(-2.8, 26.4, -2.6, 2.8, 28, 2.4, LINEN);
      s.shard(v(0, 23.4, -2.4), v(0, 18.8, -5), 3, LINEN);
      double y = 7.5, z = 7.4;
      s.bone("can", "body", v(0, 13, 4.4));
      GateC1Shapes.tube(s, v(0, y - 3.6, z), v(0, 1, 0), new double[][] {{0, 3.7}, {.8, 4}, {6, 3.8}, {7.6, 3}}, 12, .7, ZINC, ZINC, COPD);
      for (double h : new double[] {y - 2.6, y + 1.4}) {
         s.ring(v(0, h, z), v(0, 1, 0), 4.1, .5, .7, 12, COP, 0);
      }
      s.disc(v(0, y - 3.4, z), v(0, 1, 0), 3.6, .5, 8, ZINC);
      double[] last = null;
      for (int i = 0; i <= 7; i++) {
         double a = Math.PI * i / 7;
         double[] p = v(-4.6 * Math.cos(a), y + 3 + 4 * Math.sin(a), z - 1.6);
         if (last != null) {
            s.limb(last, p, .8, COPD);
         }
         last = p;
      }
      s.limb(v(0, y - 1.6, z + 3.4), v(0, y + 5, z + 10.4), 1.5, ZINC);
      s.disc(v(0, y + 5.6, z + 11), norm(v(0, .8, 1)), 2.5, 1, 9, COP);
      s.bone("ember", "can", v(0, y + 3, z));
      s.disc(v(0, y + 3.6, z), v(0, 1, 0), 2.9, .7, 9, HOT);
      s.disc(v(0, y + 6.1, z + 11.5), norm(v(0, .8, 1)), 1.9, .5, 8, EMB);
      s.bone("drip", "can", v(0, y + 5, z + 11.6));
      for (int i = 0; i < 5; i++) {
         s.shard(v((i - 2) * .8, y + 5.6, z + 11.8), v((i - 2) * 1.3, y - 2 - i % 2 * 2, z + 15.4), .7, i % 2 == 0 ? HOT : EMB);
      }
      // pockets with trowel and twine
      s.box(-3.2, 9.4, 2.6, -.8, 12, 3.6, APRON);
      s.shard(v(-2, 11.8, 3.2), v(-2.2, 15.4, 3.4), 1, ZINC);
   }

   /** Bones body, q0 to q5 (petals that shut over it), core inside with eye, legs f0 to f5 of root. */
   private static void bulb(SculptProps s) {
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * (i + .5) / 6, c = Math.cos(a), q = Math.sin(a);
         s.bone("f" + i, "root", v(c * 4, 5, q * 4));
         s.limb(v(c * 3.4, 5.4, q * 3.4), v(c * 7.6, 5.8, q * 7.6), 1.5, BAS);
         s.shard(v(c * 7.4, 6.2, q * 7.4), v(c * 9.2, 0, q * 9.2), 1.7, OBSD);
      }
      s.bone("body", "root", v(0, 10, 0));
      s.disc(v(0, 5.4, 0), v(0, 1, 0), 5.2, 2.4, 8, BAS);
      s.bone("core", "body", v(0, 7, 0));
      GateC1Shapes.tube(s, v(0, 6, 0), v(0, 1, 0), new double[][] {{0, 3}, {2, 4.4}, {6, 4}, {9, 1.6}}, 9, 1.2, OBSL, OBS, OBSD);
      s.disc(v(0, 10.4, 0), v(0, 1, 0), 3.6, 6, 8, EMB);
      s.bone("eye", "core", v(0, 10.6, 4));
      s.disc(v(0, 10.6, 4.3), v(0, .1, 1), 2.2, 1, 9, HOT);
      s.box(-.5, 8.8, 4.7, .5, 12.4, 5.2, OBSD);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6 + Math.PI / 2, c = Math.cos(a), q = Math.sin(a);
         s.bone("q" + i, "body", v(c * 4.6, 5.6, q * 4.6));
         for (int j = 0; j < 5; j++) {
            double t = j / 5.0, u = (j + 1.25) / 5, r = 5.2 + 3.2 * Math.sin(t * 2.7) - 4.4 * t * t, r2 = 5.2 + 3.2 * Math.sin(u * 2.7) - 4.4 * u * u;
            s.bar(v(c * r, 5 + 14.4 * t, q * r), v(c * r2, 5 + 14.4 * u, q * r2), v(-q, 0, c), 8.4 * Math.sin(.75 + t * 2.0), 1.3, j % 2 == 0 ? OBS : i % 2 == 0 ? OBSD : OBSL);
            if (j < 4) {
               s.limb(v(c * (r + .7), 5 + 14.4 * t, q * (r + .7)), v(c * (r2 + .7), 5 + 14.4 * u, q * (r2 + .7)), .6, i % 2 == 0 ? EMB : OBSL);
            }
         }
         s.shard(v(c * 4.6, 18.4, q * 4.6), v(c * 2.6, 23, q * 2.6), 2.2, OBSL);
      }
   }

   /** Twice a man, a rake over it; a cold frame of glass on its back with one green shoot. Bones rake, frame. */
   private static void gardener(SculptProps s) {
      s.at(0, 0, 0, 0, 1.56);
      body(s, 1.4, 1.06, GREEN, APRON);
      straw(s, 29.8, 8.4);
      s.bone("frame", "body", v(0, 18, -3));
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(d * 4.4, 12, -4), v(d * 4.4, 33, -5), .9, WOOD);
         s.limb(v(d * 4.4, 24, -4.6), v(d * 4.4, 24, -12), .8, WOOD);
         s.limb(v(d * 4.4, 32.6, -5), v(d * 4.4, 28.6, -12), .8, WOOD);
         s.limb(v(d * 4.4, 28.6, -12), v(d * 4.4, 23.6, -12), .8, WOOD);
      }
      s.box(-4.8, 21, -12.4, 4.8, 24, -3.8, WOOD);
      s.box(-4.2, 23.8, -11.8, 4.2, 24.4, -4.4, BAS);
      s.bar(v(0, 32.8, -5), v(0, 28.8, -12.2), v(1, 0, 0), 8.6, .3, GateB8Shapes.GLASS);
      s.limb(v(0, 32.9, -5), v(0, 28.9, -12.2), .5, WOOD);
      s.bone("shoot", "frame", v(0, 24.4, -8));
      s.limb(v(0, 24.4, -8), v(.3, 28, -8), .5, STEM);
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(.2, 27, -8), v(d * 2.2, 28.4, -8), v(0, 0, 1), 1.4, .3, STEM);
      }
      for (int i = 0; i < 9; i++) {
         // a beard of ash-white moss
         s.limb(v(-1.7 + i * .42, 24.6, 2.2), v(-2.2 + i * .55, 18.6 - 1.6 * hash(i, 2, 3), 3.8), .7, i % 2 == 0 ? WHITE : ASH);
      }
      s.bone("body", "", null);
      for (int i = 0; i < 4; i++) {
         s.box(3.2 + i % 2 * 2, 9 + i / 2 * 2.2, 3.4, 4.8 + i % 2 * 2, 10.6 + i / 2 * 2.2, 4.4, i % 2 == 0 ? STEM : COP);
      }
      s.bone("rake", "foreR", v(-6.4, 13.2, 4));
      s.limb(v(-6.4, -1, 4), v(-6.4, 36, 4), 1.2, WOOD);
      s.limb(v(-11.6, 36, 4), v(-1.2, 36, 4), 1.4, COPD);
      for (int i = 0; i < 7; i++) {
         s.shard(v(-11.2 + i * 1.6, 36.2, 4.2), v(-11.4 + i * 1.66, 34, 9.4), 1.2, i % 2 == 0 ? OBSL : OBS);
      }
      s.limb(v(-6.4, 31, 4), v(-10, 36, 4), .7, COP);
      s.limb(v(-6.4, 31, 4), v(-2.8, 36, 4), .7, COP);
   }

   /**
    * Six blocks of bee, reared up as if on a flower. Bones thorax (all hangs from it), abd0 to abd3 and sting, head with jaws and feelers,
    * wings LF RF LB RB, legs six: gL0 to gR2 with shin hL0 to hR2.
    */
   private static void bee(SculptProps s) {
      s.bone("thorax", "root", v(0, 52, -2));
      // a chest of basalt columns under a ruff of ember fur
      GateC1Shapes.tube(s, v(0, 44, -6), v(0, .86, .5), new double[][] {{-6, 8}, {0, 13}, {10, 14.6}, {19, 11}, {23, 7}}, 11, 3.4, BAS, OBSD, BAS, OBS);
      for (int r = 0; r < 4; r++) {
         for (int i = 0; i < 15; i++) {
            double a = Math.PI * 2 * (i + r * .5) / 15, w = 14.2 - Math.abs(r - 1) * 1.1, y = 50 + r * 4.6, z = -2.6 + r * 2.7, c = Math.cos(a), q = Math.sin(a);
            s.shard(v(c * w * .86, y - q * w * .42, z + q * w * .74), v(c * (w + 4.6), y - 3 - q * w * .5, z + q * (w + 2.6)), 3.6, (i + r) % 3 == 0 ? FURD : FUR);
         }
      }
      double[][] p = {v(0, 46, -9), v(0, 36, -16), v(0, 25, -19), v(0, 14.5, -15), v(0, 8, -7)};
      double[] wide = {11, 14, 13, 9.6, 5};
      for (int i = 0; i < 4; i++) {
         s.bone("abd" + i, i == 0 ? "thorax" : "abd" + (i - 1), p[i]);
         double[] d = Sculpt.sub(p[i + 1], p[i]);
         double l = Math.sqrt(d[0] * d[0] + d[1] * d[1] + d[2] * d[2]);
         GateC1Shapes.tube(s, p[i], d, new double[][] {{-1, wide[i] * .9}, {l * .3, (wide[i] * 2 + wide[i + 1]) / 3 * 1.04}, {l * .8, (wide[i] + wide[i + 1] * 2) / 3 * 1.05}, {l + 1.4, wide[i + 1] * .92}}, 12, 2.6, i % 2 == 0 ? OBS : BAS, i % 2 == 0 ? OBSD : OBS, OBSD);
         // between its plates it glows like the inside of a stove
         s.disc(mix(p[i], p[i + 1], .98), norm(d), wide[i + 1] * .93, 1.6, 12, EMB);
         for (int k = 0; k < 12; k++) {
            double a = Math.PI * 2 * k / 12;
            double[] u = v(1, 0, 0), w = norm(Sculpt.cross(d, u)), m = mix(p[i], p[i + 1], .45);
            double r = (wide[i] + wide[i + 1]) / 2 * 1.08;
            double[] o = v(m[0] + u[0] * Math.cos(a) * r + w[0] * Math.sin(a) * r, m[1] + w[1] * Math.sin(a) * r, m[2] + w[2] * Math.sin(a) * r);
            s.shard(o, v(o[0] * 1.12 + d[0] * .5, o[1] + d[1] * .55, o[2] + d[2] * .55 + (o[2] - m[2]) * .12), 3, i % 2 == 0 ? FUR : OBSL);
         }
      }
      s.bone("sting", "abd3", v(0, 9, -8));
      s.limb(v(0, 9.6, -8), v(0, 4.6, 0), 3.8, OBSD);
      s.shard(v(0, 5.4, -1.4), v(0, 1.6, 15), 3.4, OBSL);
      s.limb(v(0, 5.4, 0), v(0, 3, 9), .8, HOT);
      s.bone("head", "thorax", v(0, 66, 6));
      s.disc(v(0, 69, 10), norm(v(0, -.25, 1)), 9, 8, 10, OBS);
      s.bar(v(0, 63, 13), v(0, 75, 12.6), v(1, 0, 0), 9, 4, OBSD);
      s.shard(v(0, 74, 9), v(0, 81, 6), 8, FUR);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * (i + .5) / 9;
         s.shard(v(Math.cos(a) * 7.6, 69 + Math.sin(a) * 7.6, 7), v(Math.cos(a) * 11.6, 69 + Math.sin(a) * 11.6, 2), 3, i % 2 == 0 ? FUR : FURD);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.bone("head", "", null);
         s.disc(v(d * 7.4, 70, 13), norm(v(d, .15, .7)), 4.6, 3, 8, OBSL);
         s.bone("eye" + side(d), "head", v(d * 8, 70, 14));
         for (int i = 0; i < 7; i++) {
            double a = i * 1.047, r = i == 6 ? 0 : 2.3;
            s.disc(v(d * 8.4 - d * .7 * Math.cos(a) * (i == 6 ? 0 : 1), 70 + Math.sin(a) * r, 14.7 + Math.cos(a) * r * .8), norm(v(d, .15, .7)), 1.05, 1, 6, HOT);
         }
         s.bone("feeler" + side(d), "head", v(d * 3, 75, 13));
         s.tube(v(d * 3, 75, 13), v(d * 8, 84, 20), -2, 1.3, OBSD);
         s.tube(v(d * 8, 84, 20), v(d * 12, 80, 29), -2, 1, OBSL);
         s.disc(v(d * 12, 80, 29.4), v(0, 0, 1), 1.2, 1.4, 6, EMB);
         s.bone("jaw" + side(d), "head", v(d * 4, 63, 14));
         s.limb(v(d * 4, 63.6, 13), v(d * 5.4, 59, 18), 2.4, OBSD);
         s.shard(v(d * 5.4, 59.6, 17.4), v(d * .8, 55, 22), 2.4, OBSL);
         for (int b = 0; b < 2; b++) {
            String n = "wing" + side(d) + (b == 0 ? "F" : "B");
            double y = b == 0 ? 62 : 56, len = b == 0 ? 50 : 34;
            double[] o = v(d * 9, y, -9);
            s.bone(n, "thorax", o);
            for (int i = 0; i < 6; i++) {
               double t = i / 6.0, u = (i + 1.05) / 6, chord = (b == 0 ? 17 : 13) * Math.sin(.45 + t * 2.3);
               double[] q0 = v(o[0] + d * len * t * .86, y + len * t * (b == 0 ? .5 : .12), -9 - len * .16 * t), q1 = v(o[0] + d * len * u * .86, y + len * u * (b == 0 ? .5 : .12), -9 - len * .16 * u);
               s.bar(v(q0[0], q0[1] - chord * .45, q0[2]), v(q1[0], q1[1] - chord * .45, q1[2]), v(0, 1, 0), chord, .35, WING);
               s.limb(q0, q1, 1.7 - 1.0 * t, OBSD);
               s.limb(v(q0[0], q0[1], q0[2]), v(q1[0] - d * 2, q1[1] - chord * .95, q1[2]), .6, OBS);
               s.limb(v(q0[0], q0[1] - chord * .5, q0[2]), v(q1[0], q1[1] - chord * .5, q1[2]), .5, COPD);
            }
         }
         for (int i = 0; i < 3; i++) {
            // the front pair is held up like arms; the others stand
            double y = 55 - i * 5, z = 6 - i * 6;
            double[] hip = v(d * 10, y, z), knee = i == 0 ? v(d * 20, 58, 17) : v(d * (25 + i * 2), 47 - i * 5, i == 1 ? 9 : -14), foot = i == 0 ? v(d * 12, 42, 32) : v(d * (21 + i * 3), 3, i == 1 ? 17 : -21);
            s.bone("g" + side(d) + i, "thorax", hip);
            s.limb(hip, knee, 4.2, i == 0 ? OBS : BAS);
            s.shard(knee, v(knee[0] + d * 4, knee[1] + 6, knee[2] - 1), 2.6, OBSL);
            s.bone("h" + side(d) + i, "g" + side(d) + i, knee);
            double[] shin = mix(knee, foot, .62);
            s.limb(knee, shin, 3.4, OBSD);
            s.limb(shin, foot, 2.3, OBS);
            for (int k = 0; k < 4; k++) {
               double[] m = mix(knee, foot, .16 + k * .15);
               s.shard(m, v(m[0] + d * 3.6, m[1] - 2.4, m[2] - 1.6), 1.7, FUR);
            }
            if (i == 2) {
               // baskets of ember pollen
               s.disc(mix(knee, foot, .4), norm(v(d, .1, 0)), 4, 4.4, 8, HOT);
            }
            s.shard(foot, i == 0 ? v(d * 7, 36, 38) : v(foot[0] + d * 1.4, 0, foot[2] + (i == 1 ? 4 : -4)), 2.6, OBSL);
         }
      }
   }
}
