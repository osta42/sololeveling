package com.sololeveling;

import static com.sololeveling.GateA6Shapes.*;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.sub;
import static com.sololeveling.Sculpt.v;

/** What was dropped in the maze and never fetched, and the Bull, in sixteenths of a block, each looking to +z; -x is its right. Sections 7 and 11 of docs/gates/a6-red-thread.md. */
final class GateA6Bodies {
   static final Sculpt.Mat HIDEA = mat(Sculpt.CLOTH, .015, .15, 0x4a352a, 0x402d24, 0x553f33), HIDEB = mat(Sculpt.CLOTH, .012, .2, 0x272329, 0x201d22, 0x302b32), HIDEC = mat(Sculpt.CLOTH, .015, .1, 0x6a5442, 0x5e4a3a, 0x765f4b), HIDED = mat(Sculpt.CLOTH, .015, .1, 0x3f4e45, 0x37453d, 0x485a50),
      WOOLC = mat(Sculpt.CLOTH, .06, 0, 0xd8cdb4, 0xc9bea6, 0xe4dac4), BRASSB = mat(Sculpt.METAL, .03, 1, 0xc89a3c, 0xb0862f), EYEG = mat(Sculpt.GLOW, 2.6, 0, 0xffcf6a), MUZZ = mat(Sculpt.CLOTH, .02, .3, 0x8a7460, 0x7c6855);
   private static final Sculpt.Mat RAG = mat(Sculpt.CLOTH, .03, .05, 0xc8bca2, 0xb9ad94, 0xd4c9b0), RAGD = mat(Sculpt.CLOTH, .015, .05, 0x8d8370, 0x7f7664), DRESS = mat(Sculpt.CLOTH, .015, .1, 0x5b6b6a, 0x506060, 0x667776), HAIRW = mat(Sculpt.CLOTH, .03, 0, 0xa98a54, 0x987b49, 0xb89963),
      BLADE = mat(Sculpt.METAL, .02, 1, 0xb4bcc2, 0xa2abb2, 0xc6ced4), IRONB = mat(Sculpt.METAL, 0, .6, 0x4c5258, 0x41474c, 0x585f66), GRIP = mat(Sculpt.PLANK, 0, .3, 0x54644a, 0x4a5941, 0x5f7054),
      VELVET = mat(Sculpt.CLOTH, .015, .35, 0x7e8a78, 0x727e6c, 0x8b9785), VELVETD = mat(Sculpt.CLOTH, .01, .2, 0x59645a, 0x4f594f), GLASSW = mat(Sculpt.ROCK, .3, 1, 0xe8ecec), GLASSB = mat(Sculpt.ROCK, .25, 1, 0x7fa4b4), GLASSY = mat(Sculpt.ROCK, .25, 1, 0xd8bc6a),
      WITHY = mat(Sculpt.PLANK, .01, .15, 0x6e5a3c, 0x614e33, 0x7c6747), WITHYG = mat(Sculpt.PLANK, .012, .15, 0x5d6b3c, 0x526034, 0x687747), WITHYD = mat(Sculpt.PLANK, 0, .1, 0x43372a, 0x3a2f24), EYEP = mat(Sculpt.GLOW, 2.2, 0, 0xe8f0b0),
      SPIN = mat(Sculpt.PLANK, .01, .4, 0x8f6c44, 0x82613c, 0x9c794f), SPIND = mat(Sculpt.PLANK, 0, .3, 0x4f3a26, 0x44321f), WOOLR = mat(Sculpt.CLOTH, .05, 0, 0xd2cbbb, 0xc4bdad, 0xdfd9ca);
   /** The Bull's barrel from his rump to his chest: z, half as wide, back, belly. */
   private static final double[][] BARREL = {{-66, 9, 82, 60}, {-60, 17, 90, 48}, {-44, 23, 95, 40}, {-24, 25, 93, 35}, {-4, 27, 97, 31}, {16, 30, 110, 29}, {34, 29, 118, 31}, {50, 24, 113, 38}, {62, 18, 103, 46}, {70, 12, 96, 54}};

   private GateA6Bodies() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "moppet" -> moppet(s);
         case "snips" -> snips(s);
         case "pincushion" -> pincushion(s);
         case "pleacher" -> pleacher(s);
         case "distaff" -> distaff(s);
         case "bull" -> bull(s);
         default -> {
         }
      }
   }

   private static String side(int d) {
      return d < 0 ? "R" : "L";
   }

   // ---------------------------------------------------------------- Moppet

   /** body with skirt, head (hair), armL, armR (the long one) with foreR, legL, legR. */
   private static void moppet(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "root", v(d * 2.4, 10, 0));
         s.limb(v(d * 2.4, 10.4, 0), v(d * 2.8, 2, 0), 2.8, RAG);
         s.ring(v(d * 2.6, 6.4, 0), v(0, 1, 0), 1.8, .5, .8, 8, RAGD, 0);
         s.box(d * 2.8 - 1.6, 0, -1.6, d * 2.8 + 1.6, 2.6, 3.6, RAGD);
      }
      s.bone("body", "root", v(0, 10, 0));
      s.box(-3.4, 9.6, -2.2, 3.4, 18.4, 2.2, RAG);
      s.bar(v(0, 9, 0), v(0, 18, 0), v(1, 0, 0), 7.2, 4.8, DRESS);
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10, c = Math.cos(a), t = Math.sin(a);
         s.bar(v(c * 3.4, 13, t * 2.4), v(c * 5.8, 6.6 + 1.6 * hash(i, 1, 3), t * 4.8), v(-t, 0, c), 3.2, .6, i % 4 == 0 ? RAGD : DRESS);
      }
      // sewn up the front, with what was at hand
      for (int i = 0; i < 4; i++) {
         s.limb(v(-1.1, 11.4 + i * 1.8, 2.6), v(1.1, 12.2 + i * 1.8, 2.6), .45, WITHYD);
      }
      s.shard(v(3.2, 14, .6), v(6, 12.6, 1.4), 1.8, WOOLC);
      s.bone("head", "body", v(0, 18.4, 0));
      s.box(-4.2, 18, -3.6, 4.2, 26, 3.6, RAG);
      s.box(-3.6, 18.6, -4.2, 3.6, 25.4, 4.2, RAG);
      s.box(-4.8, 19.4, -3, 4.8, 24.8, 3, RAG);
      s.disc(v(1.9, 22.6, 4.3), v(0, 0, 1), 1.2, .6, 6, DARKM);
      for (int q = -1; q <= 1; q += 2) {
         s.limb(v(-2.9, 22.6 - 1.1, 4.4), v(-.9, 22.6 + 1.1, 4.4 + q * .01), .5, WITHYD);
         s.limb(v(-2.9, 22.6 + 1.1 * q, 4.4), v(-.9, 22.6 - 1.1 * q, 4.4), .5, WITHYD);
      }
      for (int i = 0; i < 5; i++) {
         s.limb(v(-2 + i, 20 - .3 * Math.sin(i * 1.6), 4.3), v(-1.5 + i, 20.4 - .3 * Math.sin(i * 1.6), 4.4), .4, WITHYD);
      }
      s.bone("hair", "head", v(0, 25, 0));
      for (int i = 0; i < 40; i++) {
         double a = i * 2.4, r = i < 14 ? 1.4 + 2 * hash(i, 1, 8) : 3.7 + .7 * hash(i, 1, 8), x = Math.cos(a) * r, z = Math.sin(a) * r;
         boolean face = z > 1.4 && Math.abs(x) < 3.4;
         s.tube(v(x * .5, 26.4, z * .5), v(x * 1.5, face ? 24.4 : 17.4 + 4 * hash(i, 2, 8), z * 1.5 + (face ? 1.4 : 0)), -1.1, .9, HAIRW);
      }
      s.bone("armL", "body", v(3.6, 17, 0));
      s.limb(v(3.4, 17.2, 0), v(5.2, 8.8, 1), 2.3, RAG);
      s.disc(v(5.3, 8, 1), v(0, 1, 0), 1.6, 2, 5, RAGD);
      s.bone("armR", "body", v(-3.6, 17, 0));
      s.limb(v(-3.4, 17.2, 0), v(-6, 8.6, 1), 2.3, RAGD);
      s.ring(v(-4.4, 14, .4), norm(v(.3, 1, 0)), 1.7, .4, .5, 7, WITHYD, 0);
      s.bone("foreR", "armR", v(-6, 8.6, 1));
      s.limb(v(-6, 9, 1), v(-6.6, 1.4, 2), 2.1, RAG);
      s.disc(v(-6.7, 1, 2), v(0, 1, 0), 2, 1.9, 5, RAGD);
   }

   // ---------------------------------------------------------------- Snips

   /** body with bladeL, bladeR (its beak), legL (shinL), legR (shinR): the handles are the legs. */
   private static void snips(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("body", "root", v(0, 24, -2));
      s.disc(v(0, 24, 0), v(0, 1, .25), 3.6, 2.6, 8, IRONB);
      s.disc(v(0, 25.4, .3), v(0, 1, .25), 2.1, 1.4, 6, BRASSB);
      s.disc(v(0, 22.6, -.3), v(0, 1, .25), 2.1, 1.2, 6, BRASSB);
      // the bow spring behind, like a tail
      s.ring(v(0, 25, -7), v(0, 1, .2), 4.6, 1, 1.4, 14, IRONB, .26);
      for (int d = -1; d <= 1; d += 2) {
         String w = side(d);
         s.bone("blade" + w, "body", v(0, 24 + d * .7, 0));
         double y = 24 + d * .8;
         s.bar(v(d * 1.2, y, 0), v(d * 1.9, y - 1.4, 12), v(1, 0, 0), 4.6, 1, BLADE);
         s.bar(v(d * 1.9, y - 1.4, 11), v(d * 1, y - 3, 21), v(1, 0, 0), 3.4, .9, BLADE);
         s.shard(v(d * 1, y - 3, 20), v(d * .2, y - 4.2, 27), 2.2, BLADE);
         s.bar(v(d * 3.2, y, 1), v(d * 3, y - 1.5, 13), v(1, 0, 0), .8, 1.5, IRONB);
         s.disc(v(d * 2.4, y + .9 * d + .3, 5), v(0, 1, .1), .9, .8, 6, d > 0 ? EYEG : IRONB);
         s.bone("leg" + w, "root", v(d * 2.4, 23, -2));
         s.limb(v(d * 1.6, 23.6, -1.4), v(d * 5.4, 14, -6), 2.4, GRIP);
         s.ring(v(d * 2.6, 21, -2.6), norm(v(d * .4, -1, -.5)), 1.5, .5, .9, 7, IRONB, 0);
         s.bone("shin" + w, "leg" + w, v(d * 5.4, 14, -6));
         s.limb(v(d * 5.4, 14.6, -6), v(d * 4.4, 1.6, 0), 1.9, GRIP);
         s.limb(v(d * 4.4, 2.4, -.2), v(d * 4.4, .7, 5), 1.4, IRONB);
         s.limb(v(d * 4.4, 1.6, 0), v(d * 7, .7, 3), 1.1, IRONB);
         s.limb(v(d * 4.4, 1.6, 0), v(d * 4.4, .7, -3.4), 1.1, IRONB);
      }
   }

   // ---------------------------------------------------------------- Pincushion

   /** body with pins (p0 to p6 in rows), f0 to f3 its feet, eyes. */
   private static void pincushion(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      for (int i = 0; i < 4; i++) {
         double x = i % 2 == 0 ? 5 : -5, z = i < 2 ? 5 : -5;
         s.bone("f" + i, "root", v(x, 4, z));
         s.limb(v(x * .9, 5, z * .9), v(x * 1.1, 1, z * 1.1), 3.6, VELVETD);
         s.box(x * 1.1 - 2.2, 0, z * 1.1 - 2, x * 1.1 + 2.2, 1.8, z * 1.1 + 2.6, VELVETD);
      }
      s.bone("body", "root", v(0, 4, 0));
      // a cushion in eight gores, drawn in at the top by a button
      for (int k = 0; k < 6; k++) {
         double[][] q = {{3.6, 7.4}, {5.6, 9.6}, {8, 10.4}, {10.8, 10}, {13.2, 8.2}, {15, 5.4}};
         s.disc(v(0, q[k][0], 0), v(0, 1, 0), q[k][1], 2.8, 8, k % 2 == 0 ? VELVET : VELVET);
      }
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * (i + .5) / 8;
         double[] last = v(Math.cos(a) * 1.6, 16.2, Math.sin(a) * 1.6);
         for (double[] q : new double[][]{{15, 5.8}, {12.6, 8.9}, {9.4, 10.7}, {6, 10.2}, {3.4, 7.6}}) {
            double[] p = v(Math.cos(a) * q[1], q[0], Math.sin(a) * q[1]);
            s.limb(last, p, .8, VELVETD);
            last = p;
         }
      }
      s.disc(v(0, 16.4, 0), v(0, 1, 0), 2.6, 1.2, 8, BRASSB);
      s.disc(v(2.9, 9.8, 10.2), v(.25, .05, 1), 1.3, .8, 6, DARKM);
      s.disc(v(-2.9, 9.8, 10.2), v(-.25, .05, 1), 1.3, .8, 6, DARKM);
      s.disc(v(3.2, 10.3, 10.6), v(.25, .05, 1), .45, .6, 4, GLASSW);
      s.disc(v(-2.6, 10.3, 10.6), v(-.25, .05, 1), .45, .6, 4, GLASSW);
      int n = 0;
      for (int row = 0; row < 6; row++) {
         s.bone("p" + row, "body", v(0, 10, 0));
         for (int i = 0; i < 7; i++, n++) {
            double a = i * Math.PI * 2 / 7 + row * .5, e = .25 + row * .19;
            if (row < 2 && Math.sin(a) > .75) {
               continue; // its face
            }
            double[] d = v(Math.cos(a) * Math.cos(e), Math.sin(e), Math.sin(a) * Math.cos(e));
            double l = 14.5 + 4 * hash(n, 1, 4);
            s.limb(v(d[0] * 8, 9 + d[1] * 6, d[2] * 8), v(d[0] * l, 9 + d[1] * l * .86, d[2] * l), .42, BLADE);
            s.disc(v(d[0] * l, 9 + d[1] * l * .86, d[2] * l), v(0, 1, 0), .95, 1.7, 4, n % 3 == 0 ? GLASSW : n % 3 == 1 ? GLASSB : GLASSY);
         }
      }
   }

   // ---------------------------------------------------------------- the Pleacher

   private static void woven(SculptProps s, double[][] line, double strands, double thick, int seed) {
      // withies round each other along a line of places: x, y, z, how wide
      for (int k = 0; k < strands; k++) {
         double[] last = null;
         for (int i = 0; i < line.length; i++) {
            double a = Math.PI * 2 * k / strands + i * .75 * (k % 2 == 0 ? 1 : -1), r = line[i][3];
            double[] p = v(line[i][0] + Math.cos(a) * r, line[i][1], line[i][2] + Math.sin(a) * r * .8);
            if (last != null) {
               s.limb(last, p, thick * (.8 + .4 * hash(k, i, seed)), k % 4 == 0 ? WITHYG : k % 4 == 3 ? WITHYD : WITHY);
            }
            last = p;
         }
      }
   }

   private static void leaves(SculptProps s, double x, double y, double z, double r, int n, int seed) {
      for (int i = 0; i < n; i++) {
         double a = i * 2.4, e = (hash(i, seed, 1) - .3) * 1.6;
         s.shard(v(x + Math.cos(a) * r * .4, y, z + Math.sin(a) * r * .4), v(x + Math.cos(a) * r * (.8 + .4 * hash(i, seed, 2)), y + r * e, z + Math.sin(a) * r * (.8 + .4 * hash(i, seed, 3))), r * .5, i % 3 == 0 ? LEAFL : i % 3 == 1 ? LEAF : MOSSM);
      }
   }

   /** legL, legR; body, head, armL (foreL), armR (foreR with bill). 4.7 blocks bent. */
   private static void pleacher(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "root", v(d * 7, 30, -4));
         woven(s, new double[][]{{d * 6, 32, -4, 3.4}, {d * 8, 24, -2, 3.8}, {d * 9, 16, 0, 2.8}, {d * 9, 8, -2, 2.6}, {d * 9, 1, 0, 3.6}}, 8, 2, 11 + d);
         for (int i = 0; i < 4; i++) {
            s.shard(v(d * 9, 3, 0), v(d * 9 + 7 * Math.cos(i * 1.6 + .6), 0, 8 * Math.sin(i * 1.6 + .6) + 2), 3, WITHYD);
         }
      }
      s.bone("body", "root", v(0, 30, -4));
      woven(s, new double[][]{{0, 29, -4, 7}, {0, 37, -4, 9}, {0, 46, -2, 11.5}, {0, 55, 3, 12.5}, {0, 62, 8, 9}, {0, 66, 11, 5}}, 18, 2.6, 21);
      s.limb(v(0, 32, -4), v(0, 60, 5), 11, WITHYD);
      // round its waist, what it ties hedges with
      for (int i = 0; i < 3; i++) {
         s.ring(v(0, 36 + i * 2, -4), v(.05 * i, 1, .05), 10, 1.1, 1.6, 14, RAGD, 0);
      }
      leaves(s, 9, 57, 0, 12, 14, 31);
      leaves(s, -9, 58, 0, 12, 14, 32);
      leaves(s, 0, 60, -6, 13, 12, 33);
      s.shard(v(-6, 40, -12), v(-12, 58, -22), 3, WITHYG);
      s.shard(v(5, 44, -10), v(9, 66, -19), 3, WITHYG);
      s.bone("head", "body", v(0, 63, 11));
      woven(s, new double[][]{{0, 60, 11, 4}, {0, 65, 14, 6}, {0, 71, 15, 6.4}, {0, 76, 13, 3.4}}, 11, 2.2, 41);
      s.limb(v(0, 62, 13), v(0, 74, 13.6), 7, DARKM);
      for (int d = -1; d <= 1; d += 2) {
         s.disc(v(d * 2.6, 69, 19.4), v(d * .2, 0, 1), 1.2, 1, 5, EYEP);
      }
      leaves(s, 0, 74, 11, 9, 12, 42);
      // a beard of dry twigs
      for (int i = 0; i < 9; i++) {
         s.shard(v(-4 + i, 63.5, 18), v(-6 + i * 1.5, 52 + 4 * hash(i, 1, 43), 21 + 2 * hash(i, 2, 43)), 1.7, i % 2 == 0 ? WITHYG : WITHY);
      }
      s.bone("armL", "body", v(13, 58, 3));
      woven(s, new double[][]{{12, 59, 3, 3.4}, {17, 50, 4, 3.4}, {19, 41, 5, 2.6}}, 7, 2, 51);
      s.bone("foreL", "armL", v(19, 41, 5));
      woven(s, new double[][]{{19, 42, 5, 2.8}, {19, 33, 10, 2.8}, {18, 25, 15, 2.2}}, 7, 1.9, 52);
      for (int i = 0; i < 4; i++) {
         s.shard(v(18, 26, 15), v(15 + i * 2.4, 15 + 2 * hash(i, 1, 53), 20 + 2 * hash(i, 2, 53)), 2, WITHYD);
      }
      s.bone("armR", "body", v(-13, 58, 3));
      woven(s, new double[][]{{-12, 59, 3, 3.6}, {-17, 50, 4, 3.8}, {-19, 41, 6, 3}}, 7, 2.1, 54);
      s.bone("foreR", "armR", v(-19, 41, 6));
      woven(s, new double[][]{{-19, 42, 6, 3}, {-18, 35, 13, 3}, {-17, 31, 20, 2.6}}, 7, 2, 55);
      s.bone("bill", "foreR", v(-17, 31, 20));
      s.limb(v(-17, 31, 8), v(-17, 31, 50), 2.6, SPIN);
      for (int i = 0; i < 4; i++) {
         s.ring(v(-17, 31, 42 + i * 2), v(0, 0, 1), 1.9, .7, 1.2, 8, IRONB, 0);
      }
      s.bar(v(-17, 32, 49), v(-17, 30, 70), v(0, 1, 0), 10, 1.4, BLADE);
      s.bar(v(-17, 27, 68), v(-17, 21, 76), v(0, 1, .4), 6, 1.4, BLADE);
      s.shard(v(-17, 23, 73), v(-17, 14, 72), 4, BLADE);
      s.bar(v(-17, 37.4, 50), v(-17, 35.6, 68), v(0, 1, 0), 2, 2.2, IRONB);
      s.shard(v(-17, 37, 60), v(-17, 46, 63), 3, BLADE);
   }

   // ---------------------------------------------------------------- the Distaff

   /** body (all of it, on its point) with wool, armL (foreL), armR (foreR), yarn; edge for its whirl. */
   private static void distaff(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("body", "root", v(0, 0, 0));
      s.shard(v(0, 9, 0), v(0, -1, 0), 2.6, BLADE);
      double[][] turned = {{7, 1.6}, {10, 2.4}, {12, 4.4}, {14, 8.4}, {16, 9.4}, {18, 8.2}, {20, 4.6}, {23, 2.6}, {27, 2.2}, {31, 3.4}, {34, 4.2}, {37, 3.2}, {40, 2.4}, {44, 3.8}, {46, 3}, {50, 2.6}};
      for (int i = 0; i + 1 < turned.length; i++) {
         double[] p = turned[i], q = turned[i + 1];
         s.disc(v(0, (p[0] + q[0]) / 2, 0), v(0, 1, 0), (p[1] + q[1]) / 2, q[0] - p[0] + .3, 8, i == 4 || i == 9 || i == 12 ? SPIND : SPIN);
      }
      // its own thread, wound on, pale
      for (int i = 0; i < 9; i++) {
         s.ring(v(0, 21.4 + i * 1.3, 0), norm(v(.07 * Math.sin(i), 1, .07 * Math.cos(i * 2))), 3.6 + 1.9 * Math.sin(Math.PI * i / 8), 1.2, 1.5, 11, i % 3 == 0 ? RAGD : WOOLR, 0);
      }
      s.bone("wool", "body", v(0, 48, 0));
      s.limb(v(0, 46, 0), v(0, 66, 0), 9, WOOLR);
      for (int i = 0; i < 64; i++) {
         double t = (i + .5) / 64, a = i * 2.4, y = 45 + 23 * t, r = 8.8 * Math.pow(Math.sin(Math.PI * (.16 + .78 * t)), .7);
         s.shard(v(Math.cos(a) * r * .55, y - 1, Math.sin(a) * r * .55), v(Math.cos(a + .5) * r * 1.08, y + 2.4 * (hash(i, 1, 61) - .4), Math.sin(a + .5) * r * 1.08), 5.4, i % 5 == 0 ? RAG : WOOLR);
      }
      // a ribbon that ties it on: dull
      s.ring(v(0, 53, 0), v(.1, 1, 0), 9, .9, 2, 14, DRESS, 0);
      s.ring(v(0, 60, 0), v(-.1, 1, .1), 8, .9, 1.8, 14, DRESS, 0);
      s.shard(v(0, 53, 9), v(4, 42, 11), 2.4, DRESS);
      s.shard(v(0, 53, 9), v(-3, 40, 10.6), 2.4, DRESS);
      for (int d = -1; d <= 1; d += 2) {
         String w = side(d);
         s.bone("arm" + w, "body", v(d * 3.6, 44, 0));
         s.limb(v(d * 3, 44, 0), v(d * 15, 36, 4), 2, SPIN);
         s.disc(v(d * 15, 36, 4), v(1, 0, 0), 1.9, 2.2, 6, SPIND);
         s.bone("fore" + w, "arm" + w, v(d * 15, 36, 4));
         s.limb(v(d * 15, 36, 4), v(d * 9, 34, 20), 1.7, SPIN);
         for (int i = 0; i < 4; i++) {
            s.shard(v(d * 9, 34, 20), v(d * (6 + i * 1.8), 30 + i % 2, 28 + (i == 1 ? 2 : 0)), 1.1, SPIND);
         }
      }
      s.bone("yarn", "body", v(0, 34, 24));
      s.limb(v(0, 34, 24), v(0, 34, 40), 1, WOOLR);
      s.bone("edge", "root", v(0, 20, 0));
      for (int k = 0; k < 3; k++) {
         s.ring(v(0, 18 + k * 13, 0), v(.05, 1, 0), 27 + k * 3, .7, 1.6, 22, WOOLR, .34);
      }
   }

   // ---------------------------------------------------------------- the Threadbound Bull

   private static double[] hide(double ring, double a) {
      double f = Math.max(0, Math.min(BARREL.length - 1.001, ring));
      int i = (int)f;
      f -= i;
      double[] p = BARREL[i], q = BARREL[i + 1];
      double r = p[1] + (q[1] - p[1]) * f, up = p[2] + (q[2] - p[2]) * f, lo = p[3] + (q[3] - p[3]) * f, c = Math.cos(a), t = Math.sin(a), m = (up + lo) / 2, h = (up - lo) / 2;
      double e = Math.pow(Math.abs(c), .8) * Math.signum(c), g = Math.pow(Math.abs(t), .85) * Math.signum(t);
      return v(e * r * (t > .5 ? 1 - .3 * (t - .5) : 1), m + g * h, p[0] + (q[0] - p[0]) * f);
   }

   /** A little outside of him. */
   private static double[] over(double[] p, double k) {
      return v(p[0] * k, (p[1] - 72) * k + 72, p[2]);
   }

   private static Sculpt.Mat patch(int i, int k) {
      int p = (int)(hash(i / 3, k / 3 + i / 3 % 2, 19) * 4.99);
      return p == 0 ? HIDEB : p == 1 ? HIDEC : p == 2 ? HIDED : p == 3 ? HIDEA : HIDEB;
   }

   /**
    * body with seams (red stitches), thread (round and round him), wool (what comes out at the end), tail (tail2); neck,
    * head with jaw, ring, lead (the thread from it), eye, button; legs FL, FR, BL, BR, each with shin and hoof.
    */
   private static void bull(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("body", "root", v(0, 60, -10));
      int n = 18, rings = (BARREL.length - 1) * 2;
      for (int i = 0; i < rings; i++) {
         for (int k = 0; k < n; k++) {
            double s0 = i / 2.0, s1 = (i + 1.08) / 2, a = Math.PI * 2 * (k + .5) / n;
            double[] p = hide(s0, a), q = hide(s1, a), e = hide((s0 + s1) / 2, a - Math.PI / n), f = hide((s0 + s1) / 2, a + Math.PI / n), w = sub(f, e);
            s.bone("body", "root", null);
            s.bar(p, q, w, Math.sqrt(Sculpt.dot(w, w)) * 1.08, 2.6, patch(i, k));
            s.bone("seams", "body", v(0, 60, -10));
            if (patch(i, k) != patch(i, (k + 1) % n) && i % 2 == 0) {
               double[] d = norm(w), o = over(hide((s0 + s1) / 2, a + Math.PI / n), 1.045);
               s.bar(v(o[0] - d[0] * 3, o[1] - d[1] * 3, o[2] - 1.4), v(o[0] + d[0] * 3, o[1] + d[1] * 3, o[2] + 1.4), v(0, 0, 1), 1.3, 1.6, REDC);
            }
            if (i + 1 < rings && patch(i, k) != patch(i + 1, k)) {
               double[] x = over(hide(s1, a), 1.045);
               for (int j = -1; j <= 1; j += 2) {
                  s.bar(v(x[0] + w[0] * .22 * j, x[1] + w[1] * .22 * j, x[2] - 3), v(x[0] + w[0] * .22 * j, x[1] + w[1] * .22 * j, x[2] + 3), w, 1.3, 1.6, REDC);
               }
            }
         }
      }
      // where a seam has given way long ago
      s.bone("body", "root", null);
      for (int i = 0; i < 26; i++) {
         double at = i % 2 == 0 ? 3.4 : 6.1, a = (i % 2 == 0 ? .35 : 2.5) + .05 * (i / 2 - 6);
         double[] p = hide(at, a);
         s.shard(v(p[0] * .98, p[1], p[2]), v(p[0] * 1.18 + 3 * hash(i, 1, 3), p[1] - 7 * hash(i, 2, 3), p[2] + 5 * (hash(i, 3, 3) - .5)), 3.6, WOOLC);
      }
      // and where they all give way in the end
      s.bone("wool", "body", v(0, 72, -4));
      for (int i = 0; i < 96; i++) {
         double at = .8 + 7.6 * hash(i, 1, 13), a = i * 2.4;
         double[] p = hide(at, a), o = over(p, 1.1 + .16 * hash(i, 2, 13));
         s.shard(over(p, .97), v(o[0] + 6 * (hash(i, 3, 13) - .5), o[1] - 5 * hash(i, 4, 13), o[2] + 8 * (hash(i, 5, 13) - .5)), 5 + 3 * hash(i, 6, 13), WOOLC);
      }
      s.bone("thread", "body", v(0, 72, -4));
      for (int j = 0; j < 5; j++) {
         for (int k = 0; k < 24; k++) {
            double a0 = Math.PI * 2 * k / 24, a1 = Math.PI * 2 * (k + 1.05) / 24, at = 2.1 + j * 1.15;
            s.limb(over(hide(at + .35 * Math.sin(a0 + j), a0), 1.07), over(hide(at + .35 * Math.sin(a1 + j), a1), 1.07), 1.7, RED);
         }
      }
      // legs: cloth down to blocks of wood, an axle's stub on each, and no wheel
      for (int d = -1; d <= 1; d += 2) {
         for (int f = 0; f < 2; f++) {
            String leg = (f == 0 ? "F" : "B") + side(d);
            double z = f == 0 ? 36 : -44, x = d * (f == 0 ? 18 : 16);
            s.bone(leg, "root", v(x, 58, z));
            s.limb(v(x, 60, z), v(x * 1.1, 28, z), 17, d > 0 ? HIDEB : HIDEA);
            s.limb(v(x * 1.02, 50, z - 2), v(x * 1.12, 33, z - 1), 18.4, d > 0 ? HIDEC : HIDEB);
            s.bone(leg + "s", leg, v(x * 1.1, 30, z));
            s.limb(v(x * 1.1, 32, z), v(x * 1.1, 10, z), 11.4, d > 0 ? HIDEC : HIDED);
            s.ring(v(x * 1.1, 30, z), v(0, 1, 0), 7.6, 1.6, 1.8, 10, REDC, 0);
            s.box(x * 1.1 - 7.4, 0, z - 8, x * 1.1 + 7.4, 11, z + 8, WOODD);
            s.box(x * 1.1 - 7.7, 9.6, z - 8.3, x * 1.1 + 7.7, 11.3, z + 8.3, WOODL);
            s.disc(v(x * 1.1 + d * 8.6, 5.4, z), v(1, 0, 0), 2.6, 3, 6, WOODL);
            for (int i = 0; i < 7; i++) {
               double a = Math.PI * 2 * i / 7;
               s.shard(v(x * 1.1 + Math.cos(a) * 5, 15, z + Math.sin(a) * 5), v(x * 1.1 + Math.cos(a) * 9, 8, z + Math.sin(a) * 9), 4, WOOLC);
            }
         }
      }
      s.bone("neck", "body", v(0, 88, 56));
      s.limb(v(0, 90, 52), v(0, 79, 82), 30, HIDEB);
      s.bar(v(0, 98, 50), v(0, 92, 78), v(1, 0, 0), 25, 16, HIDEA);
      s.bone("head", "neck", v(0, 84, 78));
      s.bar(v(0, 90, 72), v(0, 62, 112), v(1, 0, 0), 27, 22, HIDEA);
      s.bar(v(0, 92, 76), v(0, 74, 101), v(1, 0, 0), 21, 25, HIDEC);
      s.bar(v(0, 68, 100), v(0, 56, 118), v(1, 0, 0), 20, 19, MUZZ);
      for (int d = -1; d <= 1; d += 2) {
         s.disc(v(d * 5.4, 62.6, 124.4), v(d * .3, .3, 1), 2.4, 1.2, 6, DARKM);
      }
      for (int i = -4; i <= 4; i++) {
         s.limb(v(i * 2.6 - 1, 86.4 - Math.abs(i) * .3, 106.4), v(i * 2.6 + 1, 83, 109), 1.1, REDC);
      }
      s.bone("jaw", "head", v(0, 66, 88));
      s.bar(v(0, 66, 88), v(0, 50, 109), v(1, 0, 0), 15, 7, HIDEB);
      s.bone("ring", "head", v(0, 57, 123));
      s.ring(v(0, 50, 122), v(1, 0, .1), 8, 1.8, 2, 14, BRASSB, 0);
      s.bone("lead", "ring", v(0, 43, 123));
      s.limb(v(0, 43.5, 123), v(0, 4, 126), 1.9, RED);
      s.tube(v(0, 4, 126), v(9, 1.6, 150), .6, 1.9, RED);
      s.bone("head", "neck", null);
      double[] on = norm(v(1, .15, .35));
      s.disc(v(14.6, 82, 94), on, 6.4, 2.2, 12, BRASSB);
      for (int q = 0; q < 4; q++) {
         s.disc(v(17.4, 82.2 + (q < 2 ? 1.5 : -1.5), 95 + (q % 2 == 0 ? 1.4 : -1.4)), on, .8, .8, 5, DARKM);
      }
      s.bone("eye", "head", v(15.6, 82.1, 94.4));
      s.disc(v(15.6, 82.1, 94.4), on, 4.8, 1.8, 10, EYEG);
      s.bone("head", "neck", null);
      s.disc(v(-14.2, 82, 94), v(-1, .15, .35), 5.4, 1.4, 9, DARKM);
      for (int q = -1; q <= 1; q += 2) {
         s.limb(v(-15.6, 77.4, 94 - 4 * q), v(-15.6, 86.6, 94 + 4 * q), 1.8, RED);
      }
      for (int d = -1; d <= 1; d += 2) {
         double[][] h = {{d * 11, 91, 82}, {d * 28, 95, 82}, {d * 43, 101, 88}, {d * 52, 113, 98}, {d * 54, 128, 108}};
         double[] w = {13, 11, 8.6};
         for (int i = 0; i < 3; i++) {
            s.limb(v(h[i][0], h[i][1], h[i][2]), v(h[i + 1][0], h[i + 1][1], h[i + 1][2]), w[i], WOODL);
         }
         s.shard(h[3], h[4], 7, WOODL);
         for (int i = 0; i < 9; i++) {
            double[] a = i > 5 ? mix(h[1], h[2], (i - 5) * .22) : mix(h[0], h[1], Math.min(1, .35 + i / 8.0 * .9));
            s.ring(a, norm(v(d, .25 + .1 * (i % 3), i > 5 ? .4 : 0)), 7.4 - i * .22, 1.4, 1.8, 10, i % 3 == 1 ? REDC : RED, 0);
         }
         s.bone("ear" + side(d), "head", v(d * 13, 87, 74));
         s.bar(v(d * 13, 87, 72), v(d * 31, 79, 66), v(0, .4, 1), 11, 3, HIDEC);
         s.bone("head", "neck", null);
      }
      for (int i = 0; i < 22; i++) {
         double x = (hash(i, 1, 5) - .5) * 20, z = 76 + 16 * hash(i, 2, 5);
         s.shard(v(x, 93 + 3 * hash(i, 4, 5), z), v(x * 1.25, 84 + 8 * hash(i, 3, 5), z + 11), 5, WOOLC);
      }
      // the thread he swings round himself: one block wide as made
      s.bone("loop", "root", v(0, 16, 0));
      s.ring(v(0, 16, 0), v(0, 1, 0), 16, .5, 3, 40, RED, 0);
      s.bone("tail", "body", v(0, 88, -64));
      s.tube(v(0, 88, -64), v(4, 58, -78), -4, 3.4, REDC);
      s.bone("tail2", "tail", v(4, 58, -78));
      s.tube(v(4, 58, -78), v(5, 34, -80), -1, 3.2, REDC);
      for (int i = 0; i < 9; i++) {
         s.shard(v(5, 36, -80), v(5 + 9 * (hash(i, 1, 7) - .5), 12 + 6 * hash(i, 2, 7), -80 + 10 * (hash(i, 3, 7) - .5)), 4, REDC);
      }
   }
}
