package com.sololeveling;

import static com.sololeveling.GateB1Shapes.BRASSY;
import static com.sololeveling.GateB1Shapes.CHITIN;
import static com.sololeveling.GateB1Shapes.CREAM;
import static com.sololeveling.GateB1Shapes.FLAME;
import static com.sololeveling.GateB1Shapes.GILT;
import static com.sololeveling.GateB1Shapes.HONEY;
import static com.sololeveling.GateB1Shapes.HONEYL;
import static com.sololeveling.GateB1Shapes.HOTIRON;
import static com.sololeveling.GateB1Shapes.INK;
import static com.sololeveling.GateB1Shapes.REDSEAL;
import static com.sololeveling.GateB1Shapes.SPARK;
import static com.sololeveling.GateB1Shapes.TALLOW;
import static com.sololeveling.GateB1Shapes.WAX;
import static com.sololeveling.GateB1Shapes.WAXD;
import static com.sololeveling.GateB1Shapes.WHITEHOT;
import static com.sololeveling.GateB1Shapes.WING;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.sub;
import static com.sololeveling.Sculpt.v;

/** The people of the Amber Court: Quessith, her three kinds of courtier and the Sealer. Sixteenths of a block, feet at 0, faces to the south. */
final class GateB1Bodies {
   private GateB1Bodies() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "queen" -> queen(s);
         case "usher" -> usher(s);
         case "cupbearer" -> cupbearer(s);
         case "chandler" -> chandler(s);
         case "sealer" -> sealer(s);
         default -> {
         }
      }
   }

   private static String side(int d) {
      return d < 0 ? "R" : "L";
   }

   // ---------------------------------------------------------------- Quessith

   /** Where her waist is, over the point of her sting. */
   static final double WAIST = 64;

   /**
    * As in the picture. Bones: body; ab0 to ab5 and sting, each hung from the last; head with crown, point and antL/antR;
    * ruff; wL0 to wL3 and wR0 to wR3, the longest above; armL/armR, foreL/foreR with the glaives; foldL/foldR; legL/legR.
    */
   private static void queen(SculptProps s) {
      double b = WAIST;
      s.bone("body", "root", v(0, b + 16, 0));
      s.box(-5, b + 14, -5, 5, b + 26, 5, CHITIN);
      s.box(-7.4, b + 24, -6, 7.4, b + 37, 6, CHITIN);
      s.bar(v(0, b + 36, 6.4), v(0, b + 18, 5.6), v(1, 0, 0), 7, 1.4, GILT);
      for (int i = 0; i < 3; i++) {
         s.bar(v(-5 + i * .6, b + 33 - i * 5, 6.8), v(5 - i * .6, b + 33 - i * 5, 6.8), v(0, 1, 0), 1.2, 1.2, HONEYL);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 7.2, b + 37, 0), v(d * 11, b + 34, 0), v(0, 0, 1), 9, 1.6, GILT);
         s.shard(v(d * 9, b + 36, -1), v(d * 15, b + 41, -4), 2, CHITIN);
         s.box(d * 5.2 - .4, b + 15, 3.4, d * 5.2 + .4, b + 25, 5.4, GILT);
      }
      // the abdomen, ring under ring
      double[][] ab = {{0, b, -12, 11}, {0, b - 9, -17, 16}, {0, b - 20, -18, 18}, {0, b - 31, -14, 15}, {0, b - 40, -7, 10}, {0, b - 46, 0, 5}};
      s.bone("ab0", "body", v(0, b + 16, -1));
      s.limb(v(0, b + 16, 0), v(0, b + 6, -5), 5, CHITIN);
      double[] p = v(0, b + 6, -6);
      for (int i = 0; i < ab.length; i++) {
         double[] q = v(ab[i][0], ab[i][1], ab[i][2]);
         double w = ab[i][3];
         if (i > 0) {
            s.bone("ab" + i, "ab" + (i - 1), p);
         }
         s.limb(mix(p, q, .1), mix(p, q, .72), w, CHITIN);
         s.bar(mix(p, q, .08), mix(p, q, .7), v(1, 0, 1), w * .84, w * .84, CHITIN);
         s.limb(mix(p, q, .02), mix(p, q, .74), w * .86 + 1.6, i % 2 == 0 ? CHITIN : GILT);
         s.limb(mix(p, q, .7), mix(p, q, 1.1), w * .86, HONEYL);
         s.bar(mix(p, q, .78), mix(p, q, 1.02), v(1, 0, 1), w * .72, w * .72, HONEY);
         p = q;
      }
      s.bone("sting", "ab5", p);
      s.shard(p, v(0, b - 62, 12), 3, GILT);
      s.shard(mix(p, v(0, b - 62, 12), .5), v(0, b - 63, 13), 1.2, HONEYL);
      // face and crown
      s.bone("head", "body", v(0, b + 38, 0));
      s.box(-4.4, b + 38, -4, 4.4, b + 49, 4, CHITIN);
      s.bar(v(0, b + 49, 4.6), v(0, b + 37, 5.6), v(1, 0, 0), 6, 1.4, GILT);
      s.bar(v(0, b + 47, 5.4), v(0, b + 38, 6.4), v(1, 0, 0), 1.2, 1, CHITIN);
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(d * 1.4, b + 37.6, 5), v(d * 2.4, b + 33.4, 7), 1, CHITIN);
         s.bar(v(d * 4.5, b + 47, -1), v(d * 4.9, b + 39, 2.6), v(0, 0, 1), 3, .8, GILT);
         s.bone("eye" + side(d), "head", v(d * 3.4, b + 44.4, 4.6));
         s.bar(v(d * 2, b + 42, 5.4), v(d * 5, b + 47, 3.6), v(0, 0, 1), 2.4, 2.4, HONEYL);
         s.bone("ant" + side(d), "head", v(d * 2, b + 49, 3));
         s.limb(v(d * 2, b + 49, 3), v(d * 8, b + 62, 9), 1, CHITIN);
         s.limb(v(d * 8, b + 62, 9), v(d * 14, b + 63, 15), .8, GILT);
         s.box(d * 14 - .7, b + 62.3, 14.3, d * 14 + .7, b + 63.7, 15.7, HONEYL);
      }
      for (int i = -3; i <= 3; i++) {
         if (i == 2) {
            s.bone("point", "head", v(i * 1.5, b + 48, 0));
         } else {
            s.bone("crown", "head", v(0, b + 48, 0));
         }
         s.shard(v(i * 1.5, b + 48, 0), v(i * 4, b + 62 - Math.abs(i) * 2.6, -3), 1.9, i % 2 == 0 ? GILT : HONEYL);
      }
      s.bone("crown", "head", v(0, b + 48, 0));
      s.ring(v(0, b + 48.6, 0), v(0, 1, 0), 5, 1.2, 1.4, 8, GILT, 0);
      // ruff
      s.bone("ruff", "body", v(0, b + 36, -3));
      for (int i = 0; i < 11; i++) {
         double a = Math.PI * (-.1 + 1.2 * i / 10), c = Math.cos(a), z = Math.sin(a);
         s.bar(v(c * 5, b + 36 + z * 3, -3), v(c * 14, b + 38 + z * 14, -7), v(0, 0, 1), 1.2, 3.4, i % 2 == 0 ? GILT : CHITIN);
         s.shard(v(c * 13.4, b + 38 + z * 13.4, -6.8), v(c * 17, b + 38 + z * 17, -8.4), 1.3, i % 2 == 0 ? HONEYL : GILT);
      }
      // wings: panes of glass between gilt ribs
      double[][] w = {{52, 74, 11}, {58, 52, 10}, {44, 26, 8}, {30, 8, 6}};
      for (int d = -1; d <= 1; d += 2) {
         for (int i = 0; i < 4; i++) {
            double[] a = v(d * 5, b + 30 - i * 2, -6), e = v(d * w[i][0], b + w[i][1] - 6, -16 - i * 3), f = norm(sub(e, a)), up = v(-f[1] * d, f[0] * d, 0);
            s.bone("w" + side(d) + i, "body", a);
            for (int k = 0; k < 5; k++) {
               double t = (k - 2) / 2.0;
               double[] q = v(a[0] + (e[0] - a[0]) * (1 - .1 * t * t) + up[0] * t * w[i][2] * .5, a[1] + (e[1] - a[1]) * (1 - .1 * t * t) + up[1] * t * w[i][2] * .5, e[2] - .3 * k);
               s.bar(mix(a, q, .04), q, up, w[i][2] * .24, .35, WING);
               if (k % 2 == 0) {
                  s.limb(a, q, .7, GILT);
               }
            }
            for (int k = 1; k < 5; k++) {
               double[] m = mix(a, e, k / 5.0 + .06);
               double half = w[i][2] * .5 * (k / 5.0);
               s.bar(v(m[0] - up[0] * half, m[1] - up[1] * half, m[2] - .3), v(m[0] + up[0] * half, m[1] + up[1] * half, m[2] - .9), f, .5, .6, GILT);
            }
            s.box(e[0] - .8, e[1] - .8, e[2] - 1.4, e[0] + .8, e[1] + .8, e[2] + .2, HONEYL);
         }
      }
      // arms: two for the glaives, two folded, and what hangs under them
      for (int d = -1; d <= 1; d += 2) {
         String n = side(d);
         double[] shoulder = v(d * 7, b + 34, 0), elbow = v(d * 17, b + 30, 5), hand = v(d * 21, b + 21, 16);
         s.bone("arm" + n, "body", shoulder);
         s.limb(shoulder, elbow, 2.8, CHITIN);
         s.limb(mix(shoulder, elbow, .55), mix(shoulder, elbow, .8), 3.8, GILT);
         s.bone("fore" + n, "arm" + n, elbow);
         s.limb(elbow, hand, 2.4, GILT);
         s.bone("glaive" + n, "fore" + n, hand);
         s.limb(v(hand[0] - d * .8, hand[1] + 7, hand[2] - 4), v(hand[0] + d * .8, hand[1] - 7, hand[2] + 4), 1.8, CHITIN);
         s.shard(hand, v(d * 27, b - 14, 34), 4, GILT);
         s.bar(v(d * 22.4, b + 12, 21.6), v(d * 26.6, b - 11, 33), v(1, 0, 0), .5, 5, HONEYL);
         s.shard(hand, v(d * 19, b + 40, 6), 2.6, CHITIN);
         s.box(hand[0] - 1.8, hand[1] - 1.8, hand[2] - 1.8, hand[0] + 1.8, hand[1] + 1.8, hand[2] + 1.8, CHITIN);
         s.bone("fold" + n, "body", v(d * 6, b + 26, 3));
         s.limb(v(d * 6, b + 26, 3), v(d * 11, b + 20, 9), 2, CHITIN);
         s.limb(v(d * 11, b + 20, 9), v(d * 3, b + 19, 14), 1.6, GILT);
         s.box(d * 2.4 - 1, b + 18, 13, d * 2.4 + 1, b + 20, 15.4, CHITIN);
         s.bone("leg" + n, "body", v(d * 4, b + 15, 0));
         for (int i = 0; i < 2; i++) {
            s.limb(v(d * 4, b + 16 - i * 2, 1), v(d * (12 + i * 3), b + 6, 6 - i * 7), 1.7, CHITIN);
            s.limb(v(d * (12 + i * 3), b + 6, 6 - i * 7), v(d * (9 + i * 4), b - 13, 9 - i * 9), 1.3, CHITIN);
            s.shard(v(d * (9 + i * 4), b - 12, 9 - i * 9), v(d * (8 + i * 4), b - 18, 11 - i * 9), 1.1, GILT);
         }
      }
      // the crumb of light she turns on a glaive's edge
      s.bone("drop", "body", v(0, b + 21, 18));
      s.box(-.9, b + 20, 17, .9, b + 21.8, 18.8, SPARK);
   }

   // ---------------------------------------------------------------- the Usher

   /** A collar and a needle. Bones: hips, torso, abd, collar, head, armL/armR, foreL/foreR, cane, tailL/tailR, legL/legR, shinL/shinR. */
   private static void usher(SculptProps s) {
      s.bone("hips", "root", v(0, 16, 0));
      s.box(-1.6, 14.4, -1.4, 1.6, 17, 1.4, CHITIN);
      for (int d = -1; d <= 1; d += 2) {
         String n = side(d);
         s.bone("leg" + n, "hips", v(d * 1.3, 15.6, 0));
         s.limb(v(d * 1.3, 15.8, 0), v(d * 2.3, 8.6, 2.2), 1.7, CHITIN);
         s.box(d * 2.3 - .9, 7.8, 1.4, d * 2.3 + .9, 9.4, 3.2, GILT);
         s.bone("shin" + n, "leg" + n, v(d * 2.3, 8.6, 2.2));
         s.limb(v(d * 2.3, 8.6, 2.2), v(d * 2, 1, -.8), 1.2, CHITIN);
         s.bar(v(d * 2, .9, -1.4), v(d * 2.2, .4, 2.6), v(1, 0, 0), 1.5, .9, GILT);
      }
      s.bone("abd", "hips", v(0, 16, -1.2));
      s.limb(v(0, 16.4, -1), v(0, 12.4, -4), 2.6, CHITIN);
      s.limb(v(0, 13, -3.6), v(0, 8.6, -5.4), 3.4, GILT);
      s.limb(v(0, 9.2, -5.2), v(0, 5.4, -4.8), 2.8, CHITIN);
      s.limb(v(0, 6, -4.9), v(0, 3.8, -4), 1.8, HONEYL);
      s.shard(v(0, 4.4, -4.3), v(0, 1.8, -2.8), .8, GILT);
      s.bone("torso", "hips", v(0, 17, 0));
      s.limb(v(0, 16.6, 0), v(0, 19.4, 0), 1.5, CHITIN);
      s.bar(v(0, 18.8, 0), v(0, 27.4, .2), v(1, 0, 0), 5.4, 3.4, CHITIN);
      s.bar(v(0, 26.8, 1.9), v(0, 19.6, 1.6), v(1, 0, 0), 2.6, .6, CREAM);
      for (int i = 0; i < 3; i++) {
         s.box(-.4, 20.6 + i * 2.1, 2, .4, 21.4 + i * 2.1, 2.6, HONEYL);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 1.7, 27, 1.8), v(d * 2.7, 19, 1.2), v(1, 0, 0), .7, .8, GILT);
         s.box(d * 3 - 1, 25.6, -1.6, d * 3 + 1, 27.8, 1.8, GILT);
      }
      // a collar as wide as its shoulders
      s.bone("collar", "torso", v(0, 27.4, 0));
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12, c = Math.cos(a), z = Math.sin(a);
         s.bar(v(c * 1.8, 27.4, z * 1.6), v(c * 5.2, 29.2 + (z < 0 ? 1.6 : 0), z * 4.4), v(-z, 0, c), 2.9, .45, i % 2 == 0 ? CREAM : TALLOW);
      }
      s.bone("head", "torso", v(0, 28.4, 0));
      s.limb(v(0, 27.6, 0), v(0, 30, .2), 1.2, CHITIN);
      s.bar(v(0, 34.4, -.2), v(0, 29.8, 1.4), v(1, 0, 0), 3.2, 3, CHITIN);
      s.bar(v(0, 34, 1.4), v(0, 30, 2.9), v(1, 0, 0), 1, .5, GILT);
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 1.5, 33.6, 1), v(d * 1.3, 31.6, 2.2), v(0, 0, 1), 1, .7, HONEYL);
         s.limb(v(d * .8, 34.4, .4), v(d * 2.6, 37.4, -1.6), .4, CHITIN);
         s.limb(v(d * 2.6, 37.4, -1.6), v(d * 3.4, 36.2, -4.4), .34, GILT);
         // two wings like the tails of a coat
         String n = side(d);
         s.bone("tail" + n, "torso", v(d * 1.6, 26, -1.8));
         s.bar(v(d * 1.6, 26.4, -1.9), v(d * 3.6, 6.4, -5), v(1, 0, 0), 3, .24, WING);
         s.limb(v(d * 1.6, 26.4, -2), v(d * 4.8, 7, -5.2), .4, GILT);
         s.limb(v(d * 1.2, 25, -2), v(d * 2.2, 8, -4.8), .34, GILT);
         s.bone("arm" + n, "torso", v(d * 3.5, 26.4, 0));
         s.limb(v(d * 3.5, 26.4, 0), v(d * 5.2, 20.4, -.6), 1.3, CHITIN);
         s.bone("fore" + n, "arm" + n, v(d * 5.2, 20.4, -.6));
         s.limb(v(d * 5.2, 20.4, -.6), v(d * 4.6, 15.4, 2.8), 1.1, CHITIN);
         s.box(d * 4.6 - .9, 14.4, 2.2, d * 4.6 + .9, 16, 3.8, CREAM);
      }
      s.bone("cane", "foreR", v(-4.6, 15.2, 3));
      s.limb(v(-4.6, 18.4, 1.4), v(-4.6, 8, 6.6), .8, CHITIN);
      s.limb(v(-4.6, 18.6, 1.3), v(-4.6, 16.8, 2.2), 1.2, GILT);
      s.shard(v(-4.6, 9, 6.1), v(-4.6, -2.4, 11.8), .8, GILT);
      s.bone("tip", "cane", v(-4.6, -2, 11.6));
      s.box(-5, -2.6, 11.2, -4.2, -1.6, 12.2, SPARK);
   }

   // ---------------------------------------------------------------- the Cupbearer

   /** A walking lamp. Bones: body, honey (how full), cage, head, armL, armR with ladle and cup, leg0 to leg3. */
   private static void cupbearer(SculptProps s) {
      for (int i = 0; i < 4; i++) {
         int d = i % 2 == 0 ? -1 : 1, f = i < 2 ? 1 : -1;
         s.bone("leg" + i, "root", v(d * 5, 8, f * 4));
         s.limb(v(d * 5, 8, f * 4), v(d * 10.4, 9.6, f * 7), 1.7, CHITIN);
         s.limb(v(d * 10.4, 9.8, f * 7), v(d * 9.6, .4, f * 8.4), 1.3, CHITIN);
         s.box(d * 9.6 - 1, 0, f * 8.4 - 1, d * 9.6 + 1, 1, f * 8.4 + 1.4, GILT);
      }
      s.bone("body", "root", v(0, 8, 0));
      s.disc(v(0, 4.4, 0), v(0, 1, 0), 5, 1.4, 4, CHITIN);
      s.bone("honey", "body", v(0, 4.6, 0));
      double[][] round = {{4.4, 4.8}, {8.2, 7.6}, {9.7, 11.6}, {9.1, 15.8}, {6.2, 19.4}, {2.6, 21}};
      GateB1Shapes.lathe(s, 0, 0, round, 10, 1.2, HONEYL);
      s.bone("swim", "body", v(0, 11.6, 0));
      for (int i = 0; i < 9; i++) {
         double a = i * 2.4, y = 7 + 11 * hash(i, 1, 61), r = 10.3 - Math.abs(y - 11.6) * .3;
         s.box(Math.cos(a) * r - .7, y - .7, Math.sin(a) * r - .7, Math.cos(a) * r + .7, y + .7, Math.sin(a) * r + .7, SPARK);
      }
      // the belly's skin where it is empty, and what holds it in
      s.bone("cage", "body", v(0, 12, 0));
      for (int k = 0; k < 8; k++) {
         double a = Math.PI / 4 * k + Math.PI / 8;
         for (int i = 0; i + 1 < round.length; i++) {
            s.limb(v(Math.cos(a) * (round[i][0] + .7), round[i][1], Math.sin(a) * (round[i][0] + .7)), v(Math.cos(a) * (round[i + 1][0] + .7), round[i + 1][1], Math.sin(a) * (round[i + 1][0] + .7)), k % 2 == 0 ? 1.1 : .7, k % 2 == 0 ? CHITIN : GILT);
         }
      }
      s.ring(v(0, 11.6, 0), v(0, 1, 0), 10.2, .8, 1.6, 14, GILT, 0);
      s.disc(v(0, 21.2, 0), v(0, 1, 0), 3.6, 1.4, 4, CHITIN);
      for (int i = 0; i < 8; i++) {
         double a = Math.PI / 4 * i;
         s.bar(v(Math.cos(a) * 1.6, 21.8, Math.sin(a) * 1.6), v(Math.cos(a) * 4.8, 22.8, Math.sin(a) * 4.8), v(-Math.sin(a), 0, Math.cos(a)), 3.2, .5, i % 2 == 0 ? CREAM : TALLOW);
      }
      s.bone("head", "body", v(0, 22, 0));
      s.box(-2, 22.4, -1.6, 2, 26.6, 2, CHITIN);
      s.box(-1.2, 22.8, 1.8, 1.2, 24, 2.6, GILT);
      for (int d = -1; d <= 1; d += 2) {
         // brows that slope: it worries
         s.box(d * 1.2 - .6, 24.4, 1.8, d * 1.2 + .6, 25.8, 2.5, HONEYL);
         s.bar(v(d * .4, 27, 2.2), v(d * 2.2, 26, 2.2), v(0, 0, 1), .6, .5, GILT);
         s.limb(v(d, 26.6, .6), v(d * 3.6, 29.6, 3), .4, CHITIN);
      }
      s.bone("armL", "body", v(6, 19, 1.4));
      s.limb(v(6, 19, 1.4), v(11, 15, 5), 1.4, CHITIN);
      s.limb(v(11, 15, 5), v(8, 13, 10.6), 1.2, CHITIN);
      s.bone("armR", "body", v(-6, 19, 1.4));
      s.limb(v(-6, 19, 1.4), v(-12, 16, 4), 1.4, CHITIN);
      s.limb(v(-12, 16, 4), v(-11.6, 15, 9.6), 1.2, CHITIN);
      s.bone("ladle", "armR", v(-11.6, 15, 9.6));
      s.limb(v(-11.6, 21.6, 6), v(-11.6, 4.6, 15), .9, GILT);
      s.limb(v(-11.6, 22, 5.8), v(-11.6, 23.4, 7.6), .8, GILT);
      s.disc(v(-11.6, 3.4, 16.4), v(0, 1, 0), 2.6, 2, 4, BRASSY);
      s.ring(v(-11.6, 4.6, 16.4), v(0, 1, 0), 2.5, .6, .6, 8, GILT, 0);
      s.bone("cup", "ladle", v(-11.6, 4.4, 16.4));
      s.disc(v(-11.6, 4.6, 16.4), v(0, 1, 0), 2.1, .8, 4, HONEYL);
   }

   // ---------------------------------------------------------------- the Chandler

   /** A lit wall. Bones: body, head, candle0 to candle4 with flame0 to flame4, armL, armR, plate (break0 to break2 fall off it, crack1, crack2), legL, legR. */
   private static void chandler(SculptProps s) {
      for (int d = -1; d <= 1; d += 2) {
         String n = side(d);
         s.bone("leg" + n, "root", v(d * 5, 15, -1));
         s.limb(v(d * 5, 15.6, -1), v(d * 7.4, 8, 1.4), 4.4, CHITIN);
         s.box(d * 7.4 - 2.6, 7, -.6, d * 7.4 + 2.6, 9.6, 3.8, GILT);
         s.limb(v(d * 7.4, 8.4, 1.4), v(d * 7, .8, -.6), 3.6, CHITIN);
         s.box(d * 7 - 2.6, 0, -2.6, d * 7 + 2.6, 1.8, 4, CHITIN);
      }
      s.bone("body", "root", v(0, 15, 0));
      s.box(-7, 13.6, -5, 7, 19, 4.4, CHITIN);
      s.bar(v(0, 17, -.6), v(0, 31, 3), v(1, 0, 0), 17.6, 11, CHITIN);
      s.bar(v(0, 30, 9), v(0, 18, 6), v(1, 0, 0), 9, 1.4, GILT);
      for (int i = 0; i < 3; i++) {
         s.box(-3.2, 20.4 + i * 3.4, 7 + i * .8, 3.2, 21.6 + i * 3.4, 8.2 + i * .8, HONEYL);
      }
      // a hump of run wax with five candles burning along it
      s.bar(v(0, 20, -6), v(0, 34.6, -1), v(1, 0, 0), 14, 6, TALLOW);
      s.bar(v(0, 26, -7), v(0, 34, -4), v(1, 0, 0), 10, 5, CREAM);
      for (int i = 0; i < 12; i++) {
         double x = -7 + i * 1.27;
         s.shard(v(x, 27 - Math.abs(x) * .4, -8.2), v(x, 15 + 7 * hash(i, 1, 71), -8.8 + 1.6 * hash(i, 2, 71)), 1.5, i % 3 == 0 ? CREAM : TALLOW);
      }
      for (int i = 0; i < 5; i++) {
         double x = -6 + i * 3, y = 35.6 - Math.abs(i - 2) * 1.5, h = 3.6 + 1.6 * hash(i, 3, 71), z = -4.4 + (i & 1);
         s.bone("candle" + i, "body", v(x, y, z));
         s.limb(v(x, y - 2, z), v(x, y + h, z), 2.2, CREAM);
         s.shard(v(x + .8, y + h, z + .8), v(x + .9, y + h - 2.8, z + 1), .8, TALLOW);
         s.bone("flame" + i, "candle" + i, v(x, y + h, z));
         s.shard(v(x, y + h, z), v(x, y + h + 3.4, z), 1.5, FLAME);
      }
      s.bone("head", "body", v(0, 28, 7));
      s.bar(v(0, 32, 5.6), v(0, 25, 9.6), v(1, 0, 0), 6, 5, CHITIN);
      s.bar(v(0, 31, 8.4), v(0, 25.4, 12), v(1, 0, 0), 2, .9, GILT);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 2 - .8, 28, 9.4, d * 2 + .8, 29.6, 11, HONEYL);
         s.shard(v(d * 2, 26, 10.6), v(d * 1.2, 22.4, 12.6), 1.4, CHITIN);
      }
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * (-.1 + 1.2 * i / 8);
         s.bar(v(Math.cos(a) * 4, 28 + Math.sin(a) * 3, 4.4), v(Math.cos(a) * 10, 29 + Math.sin(a) * 7.6, 2.4), v(0, 0, 1), .8, 3.4, i % 2 == 0 ? CREAM : TALLOW);
      }
      s.bone("armR", "body", v(-9, 28, 2));
      s.limb(v(-9, 28.6, 2), v(-13, 20, 7), 4.2, CHITIN);
      s.limb(v(-13, 20.4, 7), v(-7, 18, 13), 3.6, GILT);
      s.bone("armL", "body", v(9, 28, 2));
      s.limb(v(9, 28.6, 2), v(13, 20, 7), 4.2, CHITIN);
      s.limb(v(13, 20.4, 7), v(7, 18, 13), 3.6, GILT);
      // the plate, as big as a door
      s.bone("plate", "body", v(0, 18, 13));
      double[] c = v(0, 18, 14.6), n = v(0, .04, 1), u = v(0, 1, 0);
      GateB1Shapes.plate(s, c, n, u, 14.6, 2.2, TALLOW);
      GateB1Shapes.plate(s, v(0, 18, 16), n, u, 12.4, .8, CREAM);
      GateB1Shapes.rim(s, v(0, 18, 14.8), n, u, 14.6, 3.2, 1.7, 0, 6, CREAM);
      GateB1Shapes.seal(s, v(0, 17, 17), n, v(1, 0, 0), 8.4, 1.1, WAXD);
      for (int i = 0; i < 7; i++) {
         double x = -9 + i * 3;
         s.shard(v(x, 9.6 - (9 - Math.abs(x)) * .52, 14.8), v(x, 2.8 - (9 - Math.abs(x)) * .3 + 3 * hash(i, 5, 71), 15), 1.7, TALLOW);
      }
      for (int k = 1; k <= 2; k++) {
         s.bone("crack" + k, "plate", v(0, 18, 16));
         double x = k == 1 ? -7 : 5, y = 29 - k;
         for (int i = 0; i < 5; i++) {
            double x2 = x + (hash(i, k, 72) - .4) * 5 * (k == 1 ? 1 : -1), y2 = y - 4.4;
            s.limb(v(x, y, 17), v(x2, y2, 17), .6, INK);
            if (i % 2 == 1) {
               s.limb(v(x2, y2, 17), v(x2 + (k == 1 ? 4 : -4), y2 + 2, 17), .4, INK);
            }
            x = x2;
            y = y2;
         }
      }
   }

   // ---------------------------------------------------------------- the Sealer

   /** A pale robe and one red square. Bones: robe, hem0 to hem7, body, head, seal, armR with pole and stamp, armL with palm; old, whom the mantle hides. */
   private static void sealer(SculptProps s) {
      // under the mantle, thin and very old: seen only when it runs down
      s.bone("old", "root", v(0, 20, 0));
      s.limb(v(0, 8, -1), v(0, 27, 0), 3, CHITIN);
      s.limb(v(0, 16, -1), v(0, 24, .4), 4.4, CHITIN);
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(d * 1.4, 10, -1), v(d * 2, .4, d), 1.2, CHITIN);
         s.limb(v(d * 2, 23, 0), v(d * 4, 14, 2.6), 1, CHITIN);
      }
      s.box(-2, 27, -1.6, 2, 31.6, 2.4, CHITIN);
      s.box(-1.4, 29, 2.2, -.6, 29.6, 2.7, WAX);
      s.box(.6, 29, 2.2, 1.4, 29.6, 2.7, WAX);
      s.limb(v(-1, 31.4, 0), v(-3, 34, 2.4), .4, GILT);
      s.limb(v(1, 31.4, 0), v(2, 32, 3), .4, GILT);
      s.bone("robe", "root", v(0, 0, 0));
      for (int i = 0; i < 14; i++) {
         double a = Math.PI * 2 * i / 14, c = Math.cos(a), z = Math.sin(a);
         s.bar(v(c * 4.6, 36, z * 3.8), v(c * 9.6, 5, z * 8.6), v(-z, 0, c), 4.7, 1.5, i % 3 == 0 ? TALLOW : CREAM);
         s.bar(v(c * 6.4, 28, z * 5.4), v(c * 10.4, 4 + 3 * hash(i, 1, 81), z * 9.4), v(-z, 0, c), 2, .9, i % 2 == 0 ? CREAM : TALLOW);
      }
      for (int i = 0; i < 8; i++) {
         double a = Math.PI / 4 * i + .2, c = Math.cos(a), z = Math.sin(a);
         s.bone("hem" + i, "robe", v(c * 9.6, 6, z * 8.6));
         for (int k = 0; k < 3; k++) {
            double b = a + (k - 1) * .24, c2 = Math.cos(b), z2 = Math.sin(b);
            s.shard(v(c2 * 9.8, 7, z2 * 8.8), v(c2 * 10.4, .2 + 2.6 * hash(i, k, 82), z2 * 9.4), 1.7, k == 1 ? TALLOW : CREAM);
         }
      }
      s.bone("body", "root", v(0, 30, 0));
      s.bar(v(0, 34, -.4), v(0, 47, 1), v(1, 0, 0), 12, 7.6, CREAM);
      for (int i = 0; i < 11; i++) {
         double a = Math.PI * 2 * i / 11, c = Math.cos(a), z = Math.sin(a), low = 30 + 6 * hash(i, 2, 81);
         s.bar(v(c * 4, 48.4, z * 3.4 + .6), v(c * 9.6, low, z * 7), v(-z, 0, c), 5.2, 1.3, i % 2 == 0 ? TALLOW : CREAM);
         s.shard(v(c * 9.4, low + 1, z * 6.9), v(c * 9.8, low - 4.4, z * 7.2), 1.6, CREAM);
      }
      s.ring(v(0, 47.4, .6), v(0, 1, 0), 5.4, 1.2, 1.2, 10, GILT, 0);
      // no face: a smooth oval, and in it a red seal
      s.bone("head", "body", v(0, 47, 1));
      s.bar(v(0, 47, 1), v(0, 58, 2), v(1, 0, 0), 6, 6.4, CREAM);
      s.bar(v(0, 48.6, 1.4), v(0, 56.6, 2.2), v(1, 0, 0), 7.4, 5, CREAM);
      s.bar(v(0, 48.4, 1.4), v(0, 57, 2.2), v(1, 0, 0), 4.6, 7.8, CREAM);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * (.95 + 1.1 * i / 8);
         s.bar(v(Math.cos(a) * 3.8, 58.4, 1 + Math.sin(a) * 3.4), v(Math.cos(a) * 5.8, 46.6, .6 + Math.sin(a) * 5.4), v(-Math.sin(a), 0, Math.cos(a)), 2.7, .8, TALLOW);
      }
      s.disc(v(0, 58.6, .8), v(0, 1, .1), 4.2, 1, 4, TALLOW);
      s.bone("seal", "head", v(0, 52.4, 5.8));
      GateB1Shapes.plate(s, v(0, 52.4, 5.6), v(0, 0, 1), v(1, 0, 0), 2.5, .7, WAXD);
      GateB1Shapes.seal(s, v(0, 52.2, 6), v(0, 0, 1), v(1, 0, 0), 2.7, .5, REDSEAL);
      s.box(-.7, 51.6, 5.8, .7, 52.9, 6.4, REDSEAL);
      s.bone("armL", "body", v(7, 44, 1));
      s.limb(v(7, 44.6, 1), v(12, 35, 5), 3.8, CREAM);
      s.bar(v(11, 38, 4), v(13, 28, 4.6), v(0, 0, 1), 5, 1.2, TALLOW);
      s.limb(v(12, 35.4, 5), v(10.4, 30, 12), 2.4, CHITIN);
      s.bone("palm", "armL", v(10.4, 30, 12));
      s.box(8.8, 28.6, 11.4, 12, 31.4, 13.6, CHITIN);
      for (int i = 0; i < 4; i++) {
         s.limb(v(9.2 + i * .85, 30, 13.2), v(8.8 + i * 1.1, 28.8, 16.4), .6, CHITIN);
         s.shard(v(9.2 + i * .85, 28.8, 14), v(9.2 + i * .85, 23.4 + 2 * (i & 1), 14.2), .8, CREAM);
      }
      s.bone("armR", "body", v(-7, 44, 1));
      s.limb(v(-7, 44.6, 1), v(-12, 36, 4), 3.8, CREAM);
      s.bar(v(-11, 39, 3), v(-13, 29, 3.6), v(0, 0, 1), 5, 1.2, TALLOW);
      s.limb(v(-12, 36.4, 4), v(-11.6, 31, 10), 2.4, CHITIN);
      s.bone("pole", "armR", v(-11.6, 31, 10.4));
      s.limb(v(-11.6, 57, 10.4), v(-11.6, 6, 10.4), 1.5, CHITIN);
      for (double y : new double[] {55, 43, 31, 19, 9}) {
         s.limb(v(-11.6, y, 10.4), v(-11.6, y + 1.4, 10.4), 2.2, GILT);
      }
      s.box(-13.2, 29.4, 9, -10, 32.4, 12, CHITIN);
      GateB1Shapes.plate(s, v(-11.6, 4.6, 10.4), v(0, 1, 0), v(1, 0, 0), 6.4, 2.4, BRASSY);
      GateB1Shapes.plate(s, v(-11.6, 6.2, 10.4), v(0, 1, 0), v(1, 0, 0), 4, 1.4, GILT);
      s.bone("stamp", "pole", v(-11.6, 3.2, 10.4));
      GateB1Shapes.plate(s, v(-11.6, 3, 10.4), v(0, 1, 0), v(1, 0, 0), 6, 1, HOTIRON);
      GateB1Shapes.seal(s, v(-11.6, 2.4, 10.4), v(0, -1, 0), v(1, 0, 0), 5.4, .9, WHITEHOT);
   }
}
