package com.sololeveling;

import static com.sololeveling.GateA4Shapes.BLUED;
import static com.sololeveling.GateA4Shapes.BLUEP;
import static com.sololeveling.GateA4Shapes.BRASSB;
import static com.sololeveling.GateA4Shapes.DARKW;
import static com.sololeveling.GateA4Shapes.DRAWN;
import static com.sololeveling.GateA4Shapes.FLOORW;
import static com.sololeveling.GateA4Shapes.HOT;
import static com.sololeveling.GateA4Shapes.INKC;
import static com.sololeveling.GateA4Shapes.IRONB;
import static com.sololeveling.GateA4Shapes.LATH;
import static com.sololeveling.GateA4Shapes.LITW;
import static com.sololeveling.GateA4Shapes.MODEL;
import static com.sololeveling.GateA4Shapes.NIB;
import static com.sololeveling.GateA4Shapes.PAPERW;
import static com.sololeveling.GateA4Shapes.RBRICK;
import static com.sololeveling.GateA4Shapes.REDC;
import static com.sololeveling.GateA4Shapes.REDD;
import static com.sololeveling.GateA4Shapes.ROPE;
import static com.sololeveling.GateA4Shapes.RULER;
import static com.sololeveling.GateA4Shapes.STONEC;
import static com.sololeveling.GateA4Shapes.TRIM;
import static com.sololeveling.GateA4Shapes.VERDI;
import static com.sololeveling.GateA4Shapes.VERDID;
import static com.sololeveling.GateA4Shapes.WHITEL;
import static com.sololeveling.Sculpt.cross;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.sub;
import static com.sololeveling.Sculpt.v;

/** The household of the Long Fall, and Ostrand. Sixteenths of a block, feet at 0, faces to the south. */
final class GateA4Bodies {
   private static final Sculpt.Mat SKYP = mat(Sculpt.GLOW, 1.2, 0, 0xa9d8f4), SKYL = mat(Sculpt.GLOW, 1.4, 0, 0xffffff), DOOR = mat(Sculpt.PLANK, 0, .1, 0x7a3b2c, 0x6e3427, 0x874434), DOORD = mat(Sculpt.PLANK, 0, .1, 0x59291e, 0x4e2319);
   /** How much larger than drawn he is. */
   static final double LARGE = 1.15;

   private GateA4Bodies() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "foldling" -> foldling(s);
         case "lintel" -> lintel(s);
         case "hod" -> hod(s);
         case "scaffold" -> scaffold(s);
         case "stair" -> stair(s);
         case "ostrand" -> ostrand(s);
         default -> {
         }
      }
   }

   private static String side(int d) {
      return d < 0 ? "R" : "L";
   }

   // ---------------------------------------------------------------- Foldling

   /** body with wL, wR (tips tL, tR), tail, head; and flat with q0 to q3: the sheet it is while it sleeps, and in the end. */
   private static void foldling(SculptProps s) {
      s.bone("body", "root", v(0, 6, 0));
      // a keel of folded paper: two leaves that meet below
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 1.1, 6.8, -7), v(d * .5, 7.2, 7), v(d * .5, 1, 0), 3.6, .3, PAPERW);
         s.bar(v(d * .9, 6.4, -6.4), v(d * .4, 6.8, 6), v(d * .5, 1, 0), 2.4, .3, BLUEP);
      }
      s.bone("head", "body", v(0, 7.6, 6));
      s.bar(v(0, 7.8, 5.6), v(0, 8.6, 10), v(1, 0, 0), 2.2, 1.6, PAPERW);
      s.shard(v(0, 8.4, 9), v(0, 7.4, 14), 1.4, BLUEP);
      s.bone("tail", "body", v(0, 7, -6));
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * .4, 7, -6), v(d * 4, 7.6, -14), v(1, 0, .4 * d), 2.6, .3, d < 0 ? PAPERW : BLUEP);
         s.bar(v(d * .4, 7.2, -7), v(d * 3.4, 7.8, -13), v(1, 0, .4 * d), .4, .5, WHITEL);
      }
      for (int d = -1; d <= 1; d += 2) {
         String w = side(d);
         s.bone("w" + w, "body", v(d * .8, 8, 1));
         // top side paper, under side blue with its lines
         s.bar(v(d * .8, 8, .8), v(d * 8, 9.4, 1.4), v(0, 0, 1), 9.6, .25, PAPERW);
         s.bar(v(d * .8, 7.7, .8), v(d * 8, 9.1, 1.4), v(0, 0, 1), 9.2, .2, BLUEP);
         for (int k = 0; k < 3; k++) {
            s.bar(v(d * 1.4, 7.6, 3.6 - k * 2.8), v(d * 7.6, 8.9, 3.8 - k * 2.6), v(0, 0, 1), .35, .3, WHITEL);
         }
         s.bar(v(d * .9, 8.15, 4.6), v(d * 8, 9.6, 5), v(0, 0, 1), .8, .3, PAPERW);
         s.bone("t" + w, "w" + w, v(d * 8, 9.4, 1.4));
         s.bar(v(d * 8, 9.4, 2), v(d * 13, 9, -1), v(0, 0, 1), 6.2, .22, PAPERW);
         s.bar(v(d * 8, 9.15, 2), v(d * 13, 8.75, -1), v(0, 0, 1), 5.8, .2, BLUEP);
         s.bar(v(d * 12, 9.1, -.2), v(d * 17, 8.4, -5), v(0, 0, 1), 3, .2, PAPERW);
      }
      s.bone("flat", "root", v(0, .4, 0));
      for (int k = 0; k < 4; k++) {
         int dx = k % 2 == 0 ? -1 : 1, dz = k < 2 ? -1 : 1;
         s.bone("q" + k, "flat", v(0, .4, 0));
         s.box(Math.min(0, dx * 10), .2, Math.min(0, dz * 7), Math.max(0, dx * 10), .45, Math.max(0, dz * 7), PAPERW);
         s.box(Math.min(dx, dx * 9), .4, Math.min(dz, dz * 6), Math.max(dx, dx * 9), .55, Math.max(dz, dz * 6), BLUEP);
         s.box(Math.min(dx * 2, dx * 8), .5, dz * 3 - .2, Math.max(dx * 2, dx * 8), .65, dz * 3 + .2, WHITEL);
         s.box(dx * 5 - .2, .5, Math.min(dz * 1.6, dz * 5.4), dx * 5 + .2, .65, Math.max(dz * 1.6, dz * 5.4), WHITEL);
      }
   }

   // ---------------------------------------------------------------- Lintel

   /** body (all), top with key, jL and jR (jambs, turning at the top), door (hinged at its right), sky behind it, mat. */
   private static void lintel(SculptProps s) {
      s.bone("body", "root", v(0, 0, 0));
      s.bone("top", "body", v(0, 38, 0));
      s.box(-12.4, 38, -3.4, 12.4, 43, 3.4, TRIM);
      s.box(-13.4, 42.6, -4.2, 13.4, 44.6, 4.2, STONEC);
      s.bar(v(-11, 45.4, 0), v(0, 48.6, 0), v(0, 0, 1), 6, 1.8, STONEC);
      s.bar(v(11, 45.4, 0), v(0, 48.6, 0), v(0, 0, 1), 6, 1.8, STONEC);
      s.box(-8, 44, -2, 8, 47, 2, RBRICK);
      s.bone("key", "top", v(0, 40, 3));
      s.bar(v(0, 37.4, 3.6), v(0, 44, 3.6), v(1, 0, 0), 4.4, 2, STONEC);
      s.box(-1.2, 39.4, 4.4, 1.2, 41.8, 5.2, BRASSB);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("j" + side(d), "body", v(d * 10, 38, 0));
         s.box(d * 10 - 2.4, 2, -2.8, d * 10 + 2.4, 38, 2.8, TRIM);
         for (int k = 0; k < 4; k++) {
            double y = 5 + k * 9;
            s.box(d * 11 - 2.4, y, -3.3, d * 11 + 2.4, y + 4.4, 3.3, k % 2 == 0 ? STONEC : RBRICK);
         }
         // a foot that steps
         s.box(d * 10.4 - 3.4, 0, -3.8, d * 10.4 + 3.4, 3, 5, STONEC);
         // a wisp of ivy, growing upward
         s.limb(v(d * 13.4, 6, 2), v(d * 13.8, 26, 2.4), .6, VERDID);
         for (int k = 0; k < 6; k++) {
            s.box(d * 13.6 - 1, 8 + k * 3.4, 1.6 - k % 2, d * 13.6 + 1, 9.8 + k * 3.4, 3 - k % 2, VERDI);
         }
      }
      s.bone("sky", "body", v(0, 20, -1));
      s.box(-7.6, 2, -1.6, 7.6, 38, -1.0, SKYP);
      s.box(-7.2, 6, -1.1, -1, 9, -.7, SKYL);
      s.box(-4, 8, -1.1, 3.6, 11.6, -.7, SKYL);
      s.box(1, 22, -1.1, 7.2, 25, -.7, SKYL);
      s.box(3, 24.6, -1.1, 6, 27, -.7, SKYL);
      s.box(-6.8, 31, -1.1, -3, 33, -.7, SKYL);
      s.bone("wind", "sky", v(0, 20, 0));
      for (int k = 0; k < 7; k++) {
         double x = -6 + k * 2, y = 5 + 28 * hash(k, 1, 31);
         s.box(x - .15, y, -.6, x + .15, y + 5, -.4, SKYL);
      }
      s.bone("door", "body", v(-7.6, 20, 1.2));
      s.box(-7.4, 2, .4, 7.4, 37.6, 2, DOOR);
      for (int k = 0; k < 2; k++) {
         for (int d = -1; d <= 1; d += 2) {
            s.box(d * 3.6 - 2.6, 5 + k * 16, 1.8, d * 3.6 + 2.6, 18 + k * 16 - k * 2, 2.5, DOORD);
            s.box(d * 3.6 - 1.7, 6 + k * 16, 2.3, d * 3.6 + 1.7, 17 + k * 16 - k * 2, 2.8, DOOR);
         }
      }
      s.disc(v(5.8, 19, 3.2), v(0, 0, 1), 1.1, 1.6, 5, BRASSB);
      s.box(4.9, 16, 2, 6.7, 22, 2.4, BRASSB);
      s.box(-1.6, 27, 2.6, 1.6, 28.2, 3.6, BRASSB);
      s.ring(v(0, 25.4, 3.4), v(0, 0, 1), 1.5, .5, .5, 9, BRASSB, 0);
   }

   // ---------------------------------------------------------------- Hod

   /** body; legL, legR (lowL, lowR): stilts; pole; trough with load and rags. */
   private static void hod(SculptProps s) {
      s.bone("body", "root", v(0, 20, 0));
      s.limb(v(0, 17, 0), v(0, 28, -1), 2, FLOORW);
      s.box(-4.6, 18.6, -1.6, 4.6, 21, 1.6, IRONB);
      s.ring(v(0, 21.6, -.2), v(0, 1, 0), 1.6, .8, 1.4, 8, ROPE, 0);
      for (int d = -1; d <= 1; d += 2) {
         String w = side(d);
         s.bone("leg" + w, "body", v(d * 4, 19.6, 0));
         s.limb(v(d * 4, 20.6, 0), v(d * 4.6, 10, 1.4), 1.5, IRONB);
         s.limb(v(d * 4.2, 16.4, .5), v(d * 4.4, 14, .8), 2.3, BRASSB);
         s.bone("low" + w, "leg" + w, v(d * 4.6, 10, 1.4));
         s.limb(v(d * 4.6, 10.8, 1.4), v(d * 5, .8, -.4), 1.2, IRONB);
         s.disc(v(d * 4.6, 10, 1.4), v(1, 0, 0), 1.3, 2.2, 5, BRASSB);
         s.box(d * 5 - 1.6, 0, -2, d * 5 + 1.6, 1, 2.2, DARKW);
      }
      s.bone("trough", "body", v(0, 28, -1));
      // three boards, open in front and above
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 4, 27.6, .6), v(d * 6.6, 36, .6), v(0, 0, 1), 12, 1.1, LATH);
         s.bar(v(d * 4.4, 28.4, 6.4), v(d * 6.9, 36, 6.4), v(0, 0, 1), 1.2, 1.7, DARKW);
      }
      s.box(-4.4, 26.6, -5.4, 4.4, 28, 6.6, LATH);
      s.box(-6, 27, -6.2, 6, 36.4, -5, LATH);
      s.box(-6.8, 33, -6.5, 6.8, 34.4, -4.8, IRONB);
      s.bone("load", "trough", v(0, 29, 0));
      for (int y = 0; y < 3; y++) {
         for (int k = 0; k < 6; k++) {
            double x = -2.6 + k % 2 * 5 + (hash(k, y, 7) - .5), z = -3 + k / 2 * 3.6 + (hash(k, y, 8) - .5) * .8;
            s.bar(v(x - 2.1, 29.2 + y * 2.3, z), v(x + 2.1, 29.2 + y * 2.3 + (hash(k, y, 9) - .5) * .8, z), v(0, 0, 1), 2.8, 2, RBRICK);
         }
      }
      s.bar(v(-2, 36.4, 1), v(2.2, 37.2, 2), v(0, .2, 1), 2.8, 2, RBRICK);
      String was = "body";
      for (int k = 0; k < 4; k++) {
         s.bone("rag" + k, was, v(1.6 + k * .6, 23 + k * 4, -2.6));
         s.box(.4 + k * .6, 23 + k * 4, -2.8, 3 + k * .6 - k * .3, 27.2 + k * 4, -2.4, k % 2 == 0 ? REDC : REDD);
         was = "rag" + k;
      }
      s.bone("knot", "body", v(0, 23, 0));
      s.ring(v(0, 23, -.6), v(0, 1, 0), 1.8, .8, 1.6, 8, REDC, 0);
   }

   // ---------------------------------------------------------------- Old Scaffold

   /** body; decks d0, d1, d2; lA..lD with kA..kD; bridge and fold; ladder; b0..b2 buckets on ropes that hang upward; lamp. */
   private static void scaffold(SculptProps s) {
      double w = 24, high = 54;
      s.bone("body", "root", v(0, high, 0));
      for (int j = 0; j < 3; j++) {
         double y = high + j * 17, r = w - j * 2.5;
         s.bone("d" + j, "body", v(0, y, 0));
         for (int k = -3; k <= 3; k++) {
            s.box(k * r * .29 - r * .135, y, -r + 2 * hash(k + 4, j, 3), k * r * .29 + r * .135, y + 1.6, r - 2 * hash(k + 4, j, 4), hash(k + 4, j, 5) < .3 ? FLOORW : LATH);
         }
         for (int d = -1; d <= 1; d += 2) {
            s.limb(v(-r - 3, y - 1, d * r * .8), v(r + 3, y - 1, d * r * .8), 2, FLOORW);
            s.limb(v(d * r * .8, y - 2.4, -r - 3), v(d * r * .8, y - 2.4, r + 3), 2, FLOORW);
         }
         if (j < 2) {
            for (int k = 0; k < 4; k++) {
               int sx = k % 2 == 0 ? -1 : 1, sz = k < 2 ? 1 : -1;
               s.limb(v(sx * r * .8, y - 3, sz * r * .8), v(sx * (r - 2.5) * .8, y + 19, sz * (r - 2.5) * .8), 2.2, DARKW);
               s.ring(v(sx * r * .8, y + 1, sz * r * .8), v(0, 1, 0), 1.7, .8, 2.4, 7, ROPE, 0);
            }
            // braces crosswise
            int side = j % 2 == 0 ? 1 : -1;
            s.limb(v(-r * .8, y + 1, -r * .84 * side), v(r * .72, y + 16, -r * .8 * side), 1.4, LATH);
            s.limb(v(-r * .84 * side, y + 1, r * .8), v(-r * .8 * side, y + 16, -r * .72), 1.4, LATH);
         } else {
            // on the uppermost deck: a rail, a pot, a trestle
            for (int d = -1; d <= 1; d += 2) {
               s.limb(v(d * r * .8, y + 1, -r * .8), v(d * r * .8, y + 13, -r * .8), 1.4, DARKW);
               s.limb(v(d * r * .8, y + 1, r * .8), v(d * r * .8, y + 13, r * .8), 1.4, DARKW);
               s.limb(v(d * r * .8, y + 12, -r * .9), v(d * r * .8, y + 11.4, r * .9), 1.2, LATH);
            }
            s.limb(v(-r * .9, y + 12.4, -r * .8), v(r * .9, y + 12, -r * .8), 1.2, LATH);
            s.disc(v(-6, y + 4, -6), v(0, 1, 0), 3, 5, 6, IRONB);
            s.disc(v(-6, y + 6.6, -6), v(0, 1, 0), 2.6, .5, 6, PAPERW);
         }
      }
      String[] names = {"A", "B", "C", "D"};
      for (int k = 0; k < 4; k++) {
         int sx = k % 2 == 0 ? -1 : 1, sz = k < 2 ? 1 : -1;
         double x = sx * w * .84, z = sz * w * .84;
         s.bone("l" + names[k], "body", v(x, high, z));
         s.limb(v(x, high + 3, z), v(x + sx * 7, 27, z + sz * 7), 3.4, DARKW);
         s.limb(v(x - sx * 2.6, high + 2, z), v(x + sx * 5, 29, z + sz * 7), 2, LATH);
         s.ring(v(x + sx * 1.6, high - 5, z + sz * 1.6), v(sx * .25, -1, sz * .25), 2.6, 1, 4, 8, ROPE, 0);
         s.ring(v(x + sx * 6, 30.4, z + sz * 6), v(sx * .25, -1, sz * .25), 2.6, 1, 4, 8, ROPE, 0);
         s.bone("k" + names[k], "l" + names[k], v(x + sx * 7, 28, z + sz * 7));
         s.limb(v(x + sx * 7, 30, z + sz * 7), v(x + sx * 5, 2, z + sz * 5), 3, DARKW);
         s.box(x + sx * 5 - 3.4, 0, z + sz * 5 - 3.4, x + sx * 5 + 3.4, 2.4, z + sz * 5 + 3.4, IRONB);
         s.limb(v(x + sx * 6.4, 20, z + sz * 6.4), v(x + sx * 6.2, 16, z + sz * 6.2), 4, IRONB);
      }
      // the gangway, folded up before it: two halves
      double by = high + 2, bz = w + 2;
      s.bone("bridge", "body", v(0, by, bz));
      gangway(s, by, bz, 60);
      s.bone("fold", "bridge", v(0, by + 60, bz + 1.6));
      gangway(s, by + 60, bz + 3.4, 62);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("chain" + side(d), "body", v(d * 14, high + 36, w - 4));
         s.tube(v(d * 14, high + 36, w - 4), v(d * 15, high + 40, w + 3), 3, .9, IRONB);
      }
      s.bone("ladder", "body", v(-w - 4, high, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(-w - 4, high - 14, d * 4), v(-w + 1, high + 38, d * 4), 1.3, LATH);
      }
      for (int k = 0; k < 10; k++) {
         double[] p = mix(v(-w - 4, high - 12, 0), v(-w + 1, high + 36, 0), k / 9.0);
         s.limb(v(p[0], p[1], -4), v(p[0], p[1], 4), .9, FLOORW);
      }
      double[][] ropes = {{w - 2, 12, 26}, {-12, -w + 1, 20}, {14, -w + 3, 32}};
      for (int k = 0; k < 3; k++) {
         double x = ropes[k][0], z = ropes[k][1], l = ropes[k][2], y = high + 37;
         s.bone("b" + k, "body", v(x, y, z));
         s.limb(v(x, y, z), v(x, y + l, z), .6, ROPE);
         s.disc(v(x, y + l + 3, z), v(0, 1, 0), 2.6, 5, 6, k == 1 ? IRONB : FLOORW);
         s.ring(v(x, y + l + 5, z), v(0, 1, 0), 2.7, .5, .8, 9, IRONB, 0);
         s.ring(v(x, y + l + 1.6, z), v(0, 1, 0), 2.7, .5, .8, 9, IRONB, 0);
      }
      s.bone("lamp", "body", v(0, high - 3, 6));
      s.limb(v(0, high - 3, 6), v(0, high - 7, 6), .6, IRONB);
      s.box(-2.4, high - 14, 3.6, 2.4, high - 13, 8.4, IRONB);
      s.box(-2.4, high - 8, 3.6, 2.4, high - 7, 8.4, IRONB);
      s.box(-1.6, high - 13, 4.4, 1.6, high - 8, 7.6, LITW);
      for (int k = 0; k < 4; k++) {
         s.box(k % 2 * 4 - 2.3, high - 13, 3.8 + k / 2 * 4, k % 2 * 4 - 1.7, high - 8, 4.4 + k / 2 * 4, IRONB);
      }
   }

   private static void gangway(SculptProps s, double y, double z, double l) {
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 11.4 - 1.2, y, z, d * 11.4 + 1.2, y + l, z + 1.6, DARKW);
         s.box(d * 4 - 1, y, z, d * 4 + 1, y + l, z + 1.4, DARKW);
      }
      for (int k = 0; k * 5.2 < l - 2; k++) {
         if (hash(k, (int)y, 6) > .12) {
            s.box(-13 + hash(k, 1, 5) * 1.6, y + k * 5.2 + .3, z + 1.4, 13 - hash(k, 2, 5) * 1.6, y + k * 5.2 + 4.8, z + 2.8, hash(k, 3, 5) < .3 ? FLOORW : LATH);
         }
      }
   }

   // ---------------------------------------------------------------- the Winding Stair

   static final int STEPS = 14;
   static final double RISE = 5.6;

   /** screw; newel; s0 to s13, each step with its piece of rail; curl, hung from the topmost. */
   private static void stair(SculptProps s) {
      s.bone("screw", "root", v(0, 0, 0));
      s.bone("newel", "screw", v(0, 0, 0));
      s.disc(v(0, 46, 0), v(0, 1, 0), 2.6, 76, 6, IRONB);
      s.shard(v(0, 9, 0), v(0, -1, 0), 6, NIB);
      for (int k = 0; k < 6; k++) {
         s.ring(v(0, 12 + k * 13, 0), v(0, 1, 0), 2.9, 1, 2, 10, BRASSB, 0);
      }
      s.disc(v(0, 86, 0), v(0, 1, 0), 3.8, 3, 7, BRASSB);
      s.shard(v(0, 87, 0), v(0, 95, 0), 3.6, BRASSB);
      for (int i = 0; i < STEPS; i++) {
         double y = 6 + i * RISE, far = 21 - Math.abs(i - 5) * .35;
         s.bone("s" + i, "screw", v(0, y, 0));
         // a wedge of stone: narrow at the newel, wide outside; all look along +z, the art fans them out
         s.box(-2.6, y, 2, 2.6, y + 3.4, 9, STONEC);
         s.box(-4.2, y, 8.6, 4.2, y + 3.4, 15, i % 3 == 0 ? TRIM : STONEC);
         s.box(-5.4, y, 14.6, 5.4, y + 3.4, far, i % 3 == 1 ? TRIM : STONEC);
         s.box(-5.7, y + 2.6, 14.4, 5.7, y + 3.8, far + .6, TRIM);
         s.box(-2.2, y - 1.6, 4, 2.2, y, far - 5, TRIM);
         for (int d = -1; d <= 1; d += 2) {
            s.limb(v(d * 2.6, y + 3, far - 1.6), v(d * 2.6, y + 15, far - 1.6), .8, IRONB);
         }
         s.bar(v(-5.4, y + 15 - RISE * .4, far - 1.6), v(5.4, y + 15 + RISE * .4, far - 1.6), v(0, 0, 1), 1.6, 1.4, BRASSB);
      }
      double y = 6 + (STEPS - 1) * RISE + 15;
      s.bone("curl", "s" + (STEPS - 1), v(5.4, y, 17));
      double[] last = v(5.4, y, 17);
      for (int k = 1; k <= 12; k++) {
         double a = k * .55, r = 7.5 - k * .5;
         double[] to = v(5.4 + 7.5 - Math.cos(a) * r, y + Math.sin(a) * r, 17 + k * .3);
         s.limb(last, to, 1.5 - k * .04, BRASSB);
         last = to;
      }
      s.bone("lash", "root", v(0, 44, 0));
      // the rail uncurled: a long hook that sweeps
      last = v(0, 44, 10);
      for (int k = 1; k <= 12; k++) {
         double[] to = v(1.5 * Math.sin(k * .8), 44 - k * 1.6, 10 + k * 6.6);
         s.limb(last, to, 1.9 - k * .06, BRASSB);
         last = to;
      }
      s.shard(last, v(9, 25, 88), 1.8, BRASSB);
   }

   // ---------------------------------------------------------------- Ostrand

   /** The tower as he drew it: his head, and what stays of him. Its foot is at {@code y}. Bones of its lights: lit0 to lit3 under {@code from}. */
   static void tower(SculptProps s, double y, boolean head, String from) {
      s.disc(v(0, y + 1, 0), v(0, 1, 0), 4.6, 2, 7, BRASSB);
      for (int f = 0; f < 4; f++) {
         double r = 4.3 - f * .28, y0 = y + 2 + f * 5.4;
         s.bone(from, "root", null);
         s.disc(v(0, y0 + 2.6, 0), v(0, 1, 0), r, 5.2, 8, MODEL);
         s.ring(v(0, y0 + 5.2, 0), v(0, 1, 0), r + .4, .7, .7, 14, TRIM, 0);
         if (head) {
            s.bone("lit" + f, from, v(0, y0, 0));
         }
         for (int k = 0; k < 8; k++) {
            double a = Math.PI * 2 * (k + .5) / 8;
            if (head && f == 2 && (k == 1 || k == 2)) {
               continue;
            }
            double[] p = v(Math.cos(a) * (r + .12), y0 + 1.4, Math.sin(a) * (r + .12));
            s.bar(p, v(p[0], p[1] + 2.4, p[2]), v(-Math.sin(a), 0, Math.cos(a)), 1, .4, head ? LITW : INKC);
         }
      }
      if (head) {
         s.bone("lit2", from, null);
         for (int d = -1; d <= 1; d += 2) {
            s.bar(v(d * 1.7, y + 13.6, 3.7), v(d * 1.7, y + 17.2, 3.6), v(1, 0, .2 * -d), 1.7, .9, HOT);
         }
      }
      s.bone(from, "root", null);
      for (int i = 0; i < 8; i++) {
         s.disc(v(0, y + 24.4 + i * 1.5, 0), v(0, 1, 0), 4.6 - i * .56, 1.6, 7, i % 3 == 0 ? VERDID : VERDI);
      }
      s.limb(v(0, y + 36, 0), v(0, y + 41, 0), .5, BRASSB);
      s.bar(v(.2, y + 40, 0), v(2.4, y + 45, -.8), v(.4, 0, 1), 2, .25, BLUEP);
   }

   /**
    * As in the picture. Bones: body, pen under it; head with lit0 to lit3; cL0..5 and cR0..5 with their outer halves eL, eR;
    * hL0..2, hR0..2 the tails; rolls; armS, foreS, square: the side of the T-square; armP, foreP, line, bob: the plumb's.
    * Roots of their own: swing (the bob on its round), sheet (what closes round a hunter), sky (the line he cuts), draft.
    */
   private static void ostrand(SculptProps s) {
      s.at(0, 0, 0, 0, LARGE);
      s.bone("body", "root", v(0, 38, 0));
      s.box(-5.4, 38, -3.6, 5.4, 52, 3.6, INKC);
      s.box(-7, 51, -4.2, 7, 68, 4.2, INKC);
      s.box(-8.4, 65, -4.6, 8.4, 70, 4.4, INKC);
      s.bar(v(0, 69, 4.6), v(0, 39, 4), v(1, 0, 0), 5.4, .7, PAPERW);
      for (int i = 0; i < 6; i++) {
         s.disc(v(1.2, 42 + i * 4.4, 5), v(0, 0, 1), .8, .6, 4, BRASSB);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 5.6, 69, 4.7), v(d * 2.8, 44, 4.6), v(1, 0, 0), 4, .8, BLUED);
         s.bar(v(d * 5.8, 68.6, 5.2), v(d * 3.6, 47, 5.1), v(1, 0, 0), .5, .3, WHITEL);
         s.bar(v(d * 3, 69, 3.4), v(d * 7.4, 78, 4.4), v(.5, 0, d * -.6), 6, .6, PAPERW);
         // the rolls he carries
         for (int i = 0; i < 3; i++) {
            s.limb(v(d * (2 + i * 2.4), 62 - i * 3, -6.4 - i), v(d * (6 + i * 6), 90 - i * 5, -10 - i), 2.3, i == 1 ? BLUEP : PAPERW);
            s.disc(v(d * (6 + i * 6), 90.2 - i * 5, -10 - i), v(d * .2, 1, -.1), 1.5, .5, 5, BLUED);
         }
      }
      s.tube(v(-4.6, 50, 4.6), v(3.2, 47, 5), 3, .6, BRASSB);
      // the pen he stands on
      s.bone("pen", "body", v(0, 38, 0));
      s.shard(v(0, 12, 0), v(0, 0, 0), 3.4, NIB);
      s.bar(v(0, 13, .9), v(0, 4, .4), v(1, 0, 0), .5, 1.8, INKC);
      double[][] cone = {{2.2, 11}, {4.4, 20}, {5.6, 30}, {5.2, 38}};
      for (int i = 0; i + 1 < cone.length; i++) {
         s.disc(v(0, (cone[i][1] + cone[i + 1][1]) / 2, 0), v(0, 1, 0), (cone[i][0] + cone[i + 1][0]) / 2, cone[i + 1][1] - cone[i][1], 7, i == 0 ? BRASSB : INKC);
      }
      s.ring(v(0, 20.4, 0), v(0, 1, 0), 4.9, .8, 1.4, 14, BRASSB, 0);
      s.ring(v(0, 38, 0), v(0, 1, 0), 5.8, 1, 2.4, 14, BRASSB, 0);
      // the coat: sheets that the wind has been lifting for a hundred years
      for (int d = -1; d <= 1; d += 2) {
         String w = side(d);
         for (int i = 0; i < 6; i++) {
            double[] a = v(d * (6 + i * .7), 69 - i * 2.6, -3 - i * .5), b = v(d * (14 + i * 3.4), 84 - i * 3.6 + 4 * hash(i, d + 2, 1), -10 - i * 1.4), c = v(d * (16 + i * 5.2 + 4 * hash(i, d + 2, 2)), 116 - i * 9 + 9 * hash(i, d + 2, 3), -13 - i * 2.2);
            double[] wide = norm(v(.86 * d, -.34 + i * .1, .42));
            double wd = 9 - i * .5;
            s.bone("c" + w + i, "body", a);
            s.bar(a, b, wide, wd, .5, i % 2 == 0 ? BLUEP : BLUED);
            s.bone("e" + w + i, "c" + w + i, b);
            s.bar(b, c, wide, wd * .92, .45, i % 2 == 0 ? BLUEP : BLUED);
            // what is drawn on them
            double[] n = norm(cross(wide, norm(sub(c, b))));
            double o = .34;
            for (int q = -1; q <= 1; q += 2) {
               for (int j = 0; j < 4; j++) {
                  double[] p = mix(b, c, .12 + j * .23);
                  s.bar(off(p, wide, -wd * .36, n, o * q), off(p, wide, wd * .36, n, o * q), norm(sub(c, b)), .45, .16, WHITEL);
               }
               for (int e = -1; e <= 1; e += 2) {
                  s.bar(off(mix(b, c, .08), wide, wd * .3 * e, n, o * q), off(mix(b, c, .88), wide, wd * .3 * e, n, o * q), wide, .45, .16, WHITEL);
               }
            }
         }
         for (int i = 0; i < 3; i++) {
            double[] a = v(d * 5, 42 - i, -2 - i * 1.4), b = v(d * (13 + i * 3), 34 - i * 4, -7 - i * 3), c = v(d * (24 + i * 4), 47 - i * 6 + 5 * hash(i, d + 2, 8), -11 - i * 4), wide = norm(v(.55 * d, .5, .7));
            s.bone("h" + w + i, "body", a);
            s.bar(a, b, wide, 6, .5, BLUED);
            s.bar(b, c, wide, 5.4, .45, i == 1 ? BLUED : BLUEP);
            s.bar(mix(b, c, .1), mix(b, c, .9), wide, .5, .9, WHITEL);
         }
      }
      s.bone("head", "body", v(0, 70, 0));
      // its parts hang from the bone that is made already
      tower(s, 70, true, "head");
      // the arm with the great square
      s.bone("armS", "body", v(9, 67, 0));
      s.limb(v(9, 67, 0), v(17, 53, 5), 3.6, INKC);
      s.bone("foreS", "armS", v(17, 53, 5));
      s.limb(v(16.6, 54, 4.6), v(18.4, 49, 8), 4.6, PAPERW);
      s.limb(v(17, 52.6, 5.6), v(23, 58, 17), 2.6, INKC);
      s.disc(v(23.4, 58.4, 17.6), v(.3, .4, 1), 2, 2, 5, BRASSB);
      s.bone("square", "foreS", v(23, 58, 17));
      double[] lo = v(29, 12, 25), hi = v(15.6, 116, 8);
      s.bar(lo, hi, v(1, .1, .4), 5, 1.2, RULER);
      s.bar(mix(lo, hi, .01), mix(lo, hi, .99), v(1, .1, .4), .5, 1.6, BRASSB);
      for (int i = 1; i < 34; i++) {
         double[] p = mix(lo, hi, i / 34.0);
         s.bar(v(p[0] + 1.2, p[1], p[2] + .7), v(p[0] + (i % 5 == 0 ? 2.5 : 1.9), p[1], p[2] + 1.4), v(0, 1, 0), .35, 1.6, INKC);
      }
      double[] tq = norm(v(1, .1, .4));
      s.bar(v(hi[0] - tq[0] * 13, hi[1] - tq[1] * 13, hi[2] - tq[2] * 13), v(hi[0] + tq[0] * 13, hi[1] + tq[1] * 13, hi[2] + tq[2] * 13), v(0, 1, .1), 4.6, 2.4, RULER);
      for (int d = -1; d <= 1; d += 2) {
         double[] p = v(hi[0] + tq[0] * 13 * d, hi[1] + tq[1] * 13 * d, hi[2] + tq[2] * 13 * d);
         s.bar(v(p[0], p[1] - 3, p[2]), v(p[0], p[1] + 3, p[2]), tq, 1.4, 3, NIB);
      }
      s.bone("edge", "square", v(23, 58, 17));
      s.bar(v(lo[0] - 2.6, lo[1], lo[2] - 1), v(hi[0] - 2.6, hi[1] - 3, hi[2] - 1), v(1, .1, .4), .5, .5, HOT);
      // the arm with the plumb line
      s.bone("armP", "body", v(-9, 67, 0));
      s.limb(v(-9, 67, 0), v(-18, 57, 5), 3.6, INKC);
      s.bone("foreP", "armP", v(-18, 57, 5));
      s.limb(v(-17.6, 58, 4.6), v(-20.4, 55, 7.6), 4.6, PAPERW);
      s.limb(v(-18.6, 56.4, 5.6), v(-27, 64, 15), 2.6, INKC);
      s.disc(v(-27.6, 64.6, 15.6), v(-.3, .3, 1), 2, 2, 5, BRASSB);
      s.bone("line", "foreP", v(-28, 63, 16));
      s.limb(v(-28, 63, 16), v(-28, 26, 16), .4, WHITEL);
      s.disc(v(-28, 26, 16), v(0, 1, 0), 2, 1.4, 6, BRASSB);
      s.disc(v(-28, 23, 16), v(0, 1, 0), 3.2, 5, 7, BRASSB);
      s.shard(v(-28, 21, 16), v(-28, 12, 16), 4.4, BRASSB);
      // ---- what he does with them, in blocks
      s.blocksAt(0, 0, 0, 0);
      s.bone("swing", "root", v(0, 4.6, 0));
      s.limb(v(0, 4.6, 0), v(0, 1.6, 8.2), .07, WHITEL);
      s.disc(v(0, 1.55, 8.5), v(0, -.3, 1), .5, .6, 7, BRASSB);
      s.shard(v(0, 1.5, 8.7), v(0, 1.2, 9.6), .6, BRASSB);
      s.bone("trail", "swing", v(0, 1.5, 0));
      for (int k = 1; k <= 7; k++) {
         // where it has just been
         double a = Math.toRadians(k * 5), b = Math.toRadians(k * 5 + 5);
         s.limb(v(Math.sin(a) * 8.7, 1.5, Math.cos(a) * 8.7), v(Math.sin(b) * 8.7, 1.5, Math.cos(b) * 8.7), .26 - k * .03, HOT);
      }
      s.bone("sheet", "root", v(0, 2.4, 3));
      for (int k = 0; k < 9; k++) {
         // a sheet in nine strips, each hung from the last, so that it can be rolled
         double x = -3.6 + k * .8;
         s.bone("p" + k, k == 0 ? "sheet" : "p" + (k - 1), v(x, 2.4, 3));
         s.box(x, .5, 2.96, x + .82, 4.6, 3.04, k % 2 == 0 ? BLUEP : BLUED);
         s.box(x + .1, 1.1, 2.92, x + .74, 1.2, 3.08, WHITEL);
         s.box(x + .1, 3.9, 2.92, x + .74, 4.0, 3.08, WHITEL);
         if (k % 3 == 1) {
            s.box(x + .3, 1.6, 2.92, x + .4, 3.6, 3.08, WHITEL);
         }
      }
      s.bone("sky", "root", v(0, 8, 0));
      s.limb(v(0, 7.6, 0), v(0, 60, 0), .1, DRAWN);
      s.bone("draft", "root", v(0, 0, 0));
      draft(s);
      s.bone("inks", "root", v(0, 0, 0));
      s.disc(v(0, .03, 0), v(0, 1, 0), .26, .04, 6, INKC);
   }

   /** Himself in blue lines, before he is there. */
   private static void draft(SculptProps s) {
      double[][] outline = {{0, 0}, {.35, 1.4}, {.4, 2.7}, {.6, 3.7}, {.75, 5.0}, {2.2, 6.0}, {3.4, 6.6}, {1.6, 6.2}, {2.4, 7.8}, {1.1, 6.6}, {.36, 5.1}, {.36, 7.0}, {0, 7.8}};
      for (int d = -1; d <= 1; d += 2) {
         for (int i = 0; i + 1 < outline.length; i++) {
            s.limb(v(outline[i][0] * d, outline[i][1], 0), v(outline[i + 1][0] * d, outline[i + 1][1], 0), .07, DRAWN);
         }
      }
      for (double y : new double[]{2.75, 3.7, 5.05, 5.6, 6.0, 6.4, 6.8}) {
         double w = y < 5 ? .5 : .34;
         s.limb(v(-w, y, 0), v(w, y, 0), .05, DRAWN);
      }
      s.limb(v(1.4, .6, .4), v(1.1, 8.3, .4), .07, DRAWN);
      s.limb(v(.1, 8.2, .4), v(2.1, 8.4, .4), .07, DRAWN);
      s.limb(v(.7, 4.7, .2), v(1.3, 4.1, .4), .07, DRAWN);
      s.limb(v(-.7, 4.7, .2), v(-2.0, 4.4, .4), .07, DRAWN);
      s.limb(v(-2.0, 4.4, .4), v(-2.0, 1.2, .4), .04, DRAWN);
   }

   private static double[] off(double[] p, double[] a, double x, double[] b, double y) {
      return v(p[0] + a[0] * x + b[0] * y, p[1] + a[1] * x + b[1] * y, p[2] + a[2] * x + b[2] * y);
   }
}
