package com.sololeveling;

import static com.sololeveling.Sculpt.cross;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.sub;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;
import java.util.List;

/** What is carved on the Serpent Stair: its head and tail, bronze, bells and ribs. Who lives there is in {@link GateA5Bodies}. */
final class GateA5Shapes {
   static final Mat ST = mat(Sculpt.ROCK, 0, .15, 0x6d746c, 0x626962, 0x7a8178), STD = mat(Sculpt.ROCK, 0, .15, 0x4a514d, 0x414844, 0x545b56), STL = mat(Sculpt.ROCK, 0, .1, 0xaaa690, 0x9c9984, 0xb8b49e), COP = mat(Sculpt.METAL, .03, .4, 0x4f9a83, 0x458a75, 0x5aab92), COPD = mat(Sculpt.METAL, 0, .3, 0x35695b, 0x2d5a4e, 0x3d7667),
      BRZ = mat(Sculpt.METAL, 0, .7, 0x9a7440, 0x896638, 0xac844a), BRZD = mat(Sculpt.METAL, 0, .5, 0x5e4728, 0x523d22, 0x6b522f), MOSS = mat(Sculpt.CLOTH, 0, 0, 0x55683a, 0x4b5d33, 0x607442), RED = mat(Sculpt.PLANK, .02, .4, 0x8a2f2a, 0x792723, 0x9a3a32), EYE = mat(Sculpt.GLOW, 3.4, 0, 0x7dffd0), LAMP = mat(Sculpt.GLOW, 3, 0, 0xffb765),
      TOOTH = mat(Sculpt.ROCK, 0, .3, 0xcfc9b2, 0xc2bca5, 0xdad4bd), MAW = mat(Sculpt.CLOTH, 0, 0, 0x14181a, 0x101415), PAPER = mat(Sculpt.CLOTH, .1, 0, 0xe0d6bc, 0xd2c8ae, 0xeae2ca), ROPE = mat(Sculpt.CLOTH, 0, .1, 0xa08a60, 0x907b54, 0xb0996c), WOOL = mat(Sculpt.CLOTH, .02, 0, 0xb8583c, 0xa84e35, 0xc46548), WOOLB = mat(Sculpt.CLOTH, .02, 0, 0x4a7a88, 0x426d7a, 0x558795);
   static final List<String> NAMES = List.of("head0", "head1", "tail", "ribs", "fin", "post", "cords", "bell", "sleeper", "lamp", "scale", "broom", "toller", "scaleling", "porter", "castskin", "ormoro");

   private GateA5Shapes() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "head0" -> head(s, 1);
         case "head1" -> head(s, -1);
         case "tail" -> tail(s);
         case "ribs" -> ribs(s);
         case "fin" -> fin(s);
         case "post" -> post(s);
         case "cords" -> cords(s);
         case "bell" -> bell(s);
         case "sleeper" -> sleeper(s);
         case "lamp" -> lamp(s);
         case "scale" -> scale(s);
         default -> GateA5Bodies.carve(name, s);
      }
   }

   /** One drum of a serpent's body, eight-sided: hide, belly plate towards {@code front}. */
   static void drum(SculptProps s, double[] a, double[] b, double w, double[] front, Mat hide, Mat belly) {
      double[] d = norm(sub(b, a)), n = norm(cross(cross(d, front), d)), u = norm(cross(n, d)), k = norm(v(u[0] + n[0], u[1] + n[1], u[2] + n[2]));
      s.bar(a, b, u, w, w * .46, hide);
      s.bar(a, b, n, w * .98, w * .46, hide);
      s.bar(a, b, k, w * .92, w * .64, hide);
      if (belly != null) {
         double[] p = v(a[0] + n[0] * w * .42, a[1] + n[1] * w * .42, a[2] + n[2] * w * .42), q = v(b[0] + n[0] * w * .42, b[1] + n[1] * w * .42, b[2] + n[2] * w * .42);
         s.bar(p, q, u, w * .62, w * .26, belly);
      }
   }

   static double[] curve(double[] a, double[] b, double[] c, double[] d, double t) {
      double u = 1 - t;
      double[] o = new double[3];
      for (int i = 0; i < 3; i++) {
         o[i] = u * u * u * a[i] + 3 * u * u * t * b[i] + 3 * u * t * t * c[i] + t * t * t * d[i];
      }
      return o;
   }

   /** Bones neck0 to neck3, skull with jaw, lids, eyes, mane0 to mane9 and whiskers; {@code m} mirrors the neck. */
   private static void head(SculptProps s, int m) {
      s.blocksAt(0, 0, 0, 0);
      double[] a = v(26.6 * m, 1, 8.6), b = v(25 * m, 21, 0), c = v(6 * m, 28, -2), d = v(3 * m, 17.5, 14);
      int parts = 28;
      for (int i = 0; i < parts; i++) {
         double[] p = curve(a, b, c, d, i / (double)parts), q = curve(a, b, c, d, (i + 1.35) / parts);
         if (i % 7 == 0) {
            s.bone("neck" + i / 7, i == 0 ? "root" : "neck" + (i / 7 - 1), p);
         }
         double w = 9.4 - 2 * (double)i / parts;
         double[] way = norm(sub(q, p)), down = Math.abs(way[1]) > .75 ? v(-m, 0, .3) : v(0, -1, 0);
         drum(s, p, q, w * (i % 2 == 0 ? 1 : .955), down, i % 2 == 0 ? ST : STD, STL);
         double[] n = norm(cross(cross(way, down), way)), t = v(p[0] - n[0] * w * .46, p[1] - n[1] * w * .46, p[2] - n[2] * w * .46);
         s.shard(t, v(t[0] - n[0] * (2.6 + i % 3) - way[0] * 1.6, t[1] - n[1] * (2.6 + i % 3) - way[1] * 1.6, t[2] - n[2] * (2.6 + i % 3) - way[2] * 1.6), 1.7, i % 2 == 0 ? COP : COPD);
         if (hash(i, 7, 3) > .45) {
            s.disc(v(p[0] - n[0] * w * .44 + (hash(i, 8, 3) - .5) * 3, p[1] - n[1] * w * .44, p[2] - n[2] * w * .44), v(-n[0], -n[1], -n[2]), 1.5 + hash(i, 9, 3), .7, 6, MOSS);
         }
      }
      s.bone("skull", "neck3", d);
      s.at(d[0], d[1] - 3.2, d[2] - .5, 0, 1.4);
      skull(s);
   }

   /** The head, sixteenths, its neck at the origin, looking to +z. */
   private static void skull(SculptProps s) {
      s.bar(v(0, 44, -14), v(0, 40, 118), v(1, 0, 0), 150, 74, ST);
      s.bar(v(0, 82, -8), v(0, 74, 106), v(1, 0, 0), 104, 20, STD);
      s.bar(v(0, 34, 110), v(0, 27, 196), v(1, 0, 0), 112, 58, ST);
      s.bar(v(0, 26, 190), v(0, 22, 250), v(1, 0, 0), 84, 46, ST);
      s.bar(v(0, 60, 104), v(0, 47, 228), v(1, 0, 0), 46, 16, STD);
      s.bar(v(0, 28, 246), v(0, 20, 258), v(1, 0, 0), 62, 34, STD);
      s.bar(v(0, 4, 20), v(0, 6, 236), v(1, 0, 0), 72, 6, MAW);
      for (int i = 0; i < 6; i++) {
         s.bar(v(0, 86 - i * 4.6, 14 + i * 19), v(0, 92 - i * 5, 26 + i * 19), v(1, 0, 0), 92 - i * 9, 7, i % 2 == 0 ? ST : STD);
      }
      for (int i = 0; i < 26; i++) {
         double x = (hash(i, 3, 2) - .5) * 120, z = 10 + 110 * hash(i, 4, 2);
         s.disc(v(x, 80 + 8 * hash(i, 5, 2), z), v(0, 1, 0), 9 + 8 * hash(i, 6, 2), 5, 7, MOSS);
      }
      for (int k = -1; k <= 1; k += 2) {
         String side = k < 0 ? "R" : "L";
         s.bone("skull", "", null);
         s.bar(v(k * 66, 74, 40), v(k * 50, 66, 128), v(k * .4, 1, 0), 26, 24, STD);
         s.disc(v(k * 66, 46, 98), norm(v(k, .1, .55)), 19, 10, 10, MAW);
         s.bar(v(k * 60, 26, 60), v(k * 54, 12, 180), v(0, 1, 0), 20, 12, STL);
         s.disc(v(k * 20, 48, 246), norm(v(k * .4, .5, 1)), 8, 8, 7, MAW);
         for (int i = 0; i < 9; i++) {
            s.shard(v(k * (58 - i * 2.4), 8 - i * .5, 96 + i * 17), v(k * (57 - i * 2.4), -14 - (i % 3 == 0 ? 14 : 0), 99 + i * 17), 11, TOOTH);
         }
         s.bone("eye" + side, "skull", v(k * 68, 46, 99));
         s.disc(v(k * 70, 46, 101), norm(v(k, .1, .55)), 13, 8, 8, EYE);
         s.bar(v(k * 74.5, 55, 103), v(k * 74.5, 37, 103), v(-.5, 0, k), 4, 5, MAW);
         s.bone("lid" + side, "skull", v(k * 70, 60, 101));
         s.disc(v(k * 72.5, 47, 102.4), norm(v(k, .1, .55)), 17, 8, 9, STD);
         s.bar(v(k * 77, 46, 84), v(k * 65, 46, 122), v(0, 1, 0), 4, 7, ST);
         for (int i = 0; i < 5; i++) {
            double a = .35 + i * .3;
            s.bone("mane" + side + i, "skull", v(k * 60 * Math.cos(a), 44 + 40 * Math.sin(a), 6));
            s.bar(v(k * 60 * Math.cos(a), 44 + 40 * Math.sin(a), 6), v(k * (118 + 14 * (i % 2)) * Math.cos(a * .9), 52 + 118 * Math.sin(a), -62 - i * 5), v(0, 0, 1), 34, 5, COP);
            s.limb(v(k * 58 * Math.cos(a), 44 + 40 * Math.sin(a), 8), v(k * 134 * Math.cos(a * .9), 54 + 132 * Math.sin(a), -76 - i * 5), 7, COPD);
         }
         s.bone("beard" + side, "skull", v(k * 40, 22, 238));
         s.tube(v(k * 40, 22, 238), v(k * 118, -52, 214), -24, 6, COPD);
         s.tube(v(k * 118, -52, 214), v(k * 140, -110, 176), 10, 4, COPD);
      }
      s.bone("jaw", "skull", v(0, 6, 20));
      s.bar(v(0, -8, 20), v(0, -14, 150), v(1, 0, 0), 118, 26, STL);
      s.bar(v(0, -14, 144), v(0, -10, 236), v(1, 0, 0), 84, 22, STL);
      s.bar(v(0, 4, 30), v(0, 0, 210), v(1, 0, 0), 60, 6, RED);
      for (int i = 0; i < 7; i++) {
         for (int k = -1; k <= 1; k += 2) {
            s.shard(v(k * (46 - i * 1.6), 0, 116 + i * 18), v(k * (45 - i * 1.6), 17 + (i % 3 == 1 ? 8 : 0), 118 + i * 18), 9, TOOTH);
         }
      }
      for (int i = 0; i < 16; i++) {
         double x = (hash(i, 1, 2) - .5) * 90;
         s.tube(v(x, -20, 70 + 9 * i), v(x * 1.06, -58 - 40 * hash(i, 2, 2), 66 + 9 * i), -4, 7, MOSS);
      }
   }

   /** The end of its tail, lying to +z from the rim; bones t0 to t3. */
   private static void tail(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 24; i++) {
         double z = -5 + i * 1.65, w = 5.6 - i * .185;
         if (i % 6 == 0) {
            s.bone("t" + i / 6, i == 0 ? "root" : "t" + (i / 6 - 1), v(0, w * .45, z));
         }
         drum(s, v(0, w * .45, z), v(0, (w - .185) * .45, z + 1.95), w * (i % 2 == 0 ? 1 : .94), v(0, -1, 0), i % 2 == 0 ? ST : STD, STL);
         s.shard(v(0, w * .85, z + .4), v(0, w * .9 + 1.8 + .6 * (i % 3), z - 1.2), 1.2, i % 2 == 0 ? COP : COPD);
      }
      for (int k = -1; k <= 1; k++) {
         s.bar(v(0, .7, 33.5), v(k * 2.4, .8, 38.6 - Math.abs(k)), v(1, 0, 0), 1.6, .25, k == 0 ? COPD : COP);
      }
   }

   /** Bronze ribs that close the way to the summit; they fold down to both sides. */
   private static void ribs(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int k = -1; k <= 1; k += 2) {
         for (int i = 0; i < 4; i++) {
            double z = -.55 + i * .36, high = 6.2 - i * .7, y = .5 + i * .2;
            s.bone("rib" + (k < 0 ? "R" : "L") + i, "root", v(k * 4.3, y, z));
            double[] last = v(k * 4.3, y, z);
            for (int j = 1; j <= 7; j++) {
               double t = j / 7.0;
               double[] p = v(k * (4.3 - 4.5 * Math.sin(t * 1.5) * (.72 + .09 * i)), y + high * Math.pow(t, .8) * (1 - .12 * i), z);
               s.limb(last, p, .56 - .05 * j, j % 2 == 0 ? COPD : COP);
               last = p;
            }
            s.shard(last, v(last[0] - k * .5, last[1] + .9, z), .3, BRZ);
         }
      }
   }

   /** One of the summit's plates: four blocks of curved bronze on a stone foot. Bone plate rings. */
   private static void fin(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      GateC1Shapes.tube(s, v(0, 0, 0), v(0, 1, 0), new double[][] {{0, 1.15}, {.35, 1.1}, {.5, .8}, {.8, .72}}, 8, .3, STD, ST, STD);
      s.bone("plate", "root", v(0, .6, 0));
      for (int j = 0; j < 7; j++) {
         double t = j / 7.0, u = (j + 1.2) / 7, w = 2.5 * Math.sqrt(Math.max(.05, 1 - Math.pow(t * .96, 2.2)));
         s.bar(v(0, .6 + 3.7 * t, -.35 * t * t), v(0, .6 + 3.7 * u, -.35 * u * u), v(1, 0, 0), w, .24 - .015 * j, j % 2 == 0 ? COP : COPD);
         for (int k = -1; k <= 1; k += 2) {
            s.bar(v(k * w * .47, .6 + 3.7 * t, -.35 * t * t), v(k * w * .45, .6 + 3.7 * u, -.35 * u * u), v(1, 0, 0), .2, .36, BRZD);
         }
      }
      s.shard(v(0, 4.4, -.35), v(0, 5.5, -.8), .5, BRZ);
      s.limb(v(0, .7, .1), v(0, 4.4, -.2), .24, BRZD);
      s.disc(v(0, 2.3, .13), v(0, 0, 1), .62, .16, 8, BRZ);
      s.disc(v(0, 2.3, .2), v(0, 0, 1), .32, .16, 6, BRZD);
      s.ring(v(0, 2.3, .16), v(0, 0, 1), .95, .1, .1, 16, BRZ, 0);
      s.bone("glow", "plate", v(0, 2.3, .2));
      s.ring(v(0, 2.3, .24), v(0, 0, 1), .47, .05, .06, 16, EYE, 0);
   }

   /** A back plate stood up as a post, eleven blocks high, with its lantern out to +z. */
   private static void post(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      double h = 11;
      s.box(-1.2, 1, -1.2, 1.2, 1.6, 1.2, COPD);
      for (int i = 0; i < 7; i++) {
         double t = i / 7.0, u = t + .16, p = -1.6 * t * t, q = -1.6 * u * u;
         s.bar(v(0, 1.4 + h * t, p), v(0, 1.4 + h * u, q), v(1, 0, 0), 2.5 - 2.1 * t, .75 - .5 * t, i % 2 == 0 ? COP : COPD);
         s.bar(v(0, 1.4 + h * t, p + .3), v(0, 1.4 + h * u, q + .22), v(1, 0, 0), .4 - .2 * t, .4, BRZD);
      }
      s.limb(v(0, 1.4 + h * .74, -1), v(0, 1.4 + h * .72, 2.4), .2, BRZD);
      s.bone("lantern", "root", v(0, 1.4 + h * .72, 2.4));
      s.limb(v(0, 1.4 + h * .72, 2.4), v(0, .5 + h * .72, 2.4), .09, BRZD);
      double y = h * .72 - 1.3;
      GateC1Shapes.tube(s, v(0, y, 2.4), v(0, 1, 0), new double[][] {{0, .4}, {.35, .68}, {1.05, .72}, {1.5, .42}}, 8, .12, PAPER, LAMP, PAPER);
      s.disc(v(0, y - .02, 2.4), v(0, 1, 0), .46, .14, 6, RED);
      s.disc(v(0, y + 1.55, 2.4), v(0, 1, 0), .5, .18, 6, RED);
      s.box(-.3, y + .3, 2.1, .3, y + 1.2, 2.7, LAMP);
      s.limb(v(0, y, 2.4), v(0, y - .9, 2.4), .1, RED);
   }

   /** Prayer cords between the posts: bones c0 to c5 each a rag's row. */
   private static void cords(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      double[][] p = {{-7, 9.6, 96}, {7, 9.6, 96}, {-8, 11.4, 82}, {8, 11.4, 82}};
      int[][] pairs = {{0, 1}, {2, 3}, {0, 2}, {1, 3}};
      int n = 0;
      for (int[] q : pairs) {
         double[] a = p[q[0]], b = p[q[1]];
         s.bone("cord" + n, "root", v(0, 0, 0));
         s.tube(a, b, 1.5, .1, ROPE);
         for (int i = 1; i < 11; i++) {
            double t = i / 11.0;
            double[] c = mix(a, b, t);
            c[1] -= 1.5 * 4 * t * (1 - t);
            s.bone("rag" + n + "_" + i, "cord" + n, c);
            double len = .7 + .6 * hash(i, n, 5);
            s.bar(c, v(c[0], c[1] - len, c[2]), n < 2 ? v(1, 0, 0) : v(0, 0, 1), .55, .05, i % 3 == 0 ? RED : i % 3 == 1 ? PAPER : COP);
         }
         n++;
      }
   }

   /** The great bell of the court; bone bell swings, striker beside it. */
   private static void bell(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.limb(v(-3.2, 5.6, 0), v(3.2, 5.6, 0), .4, RED);
      s.bone("bell", "root", v(0, 5.5, 0));
      s.ring(v(0, 5.0, 0), v(0, 0, 1), .32, .14, .2, 10, BRZD, 0);
      GateC1Shapes.tube(s, v(0, 1.3, 0), v(0, 1, 0), new double[][] {{0, 1.28}, {.3, 1.16}, {1.2, 1.02}, {2.6, .92}, {3.2, .6}, {3.45, .25}}, 16, .16, BRZD, COPD, COP, COPD, BRZ);
      for (double y : new double[] {1.75, 2.5, 3.7}) {
         s.ring(v(0, y, 0), v(0, 1, 0), 1.16 - (y - 1.5) * .06, .1, .12, 18, BRZ, 0);
      }
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12;
         s.disc(v(Math.cos(a) * 1.0, 4.1, Math.sin(a) * 1.0), v(Math.cos(a), 0, Math.sin(a)), .12, .16, 5, BRZ);
      }
      // a serpent round it, its tail in its mouth
      double[] last = null;
      for (int i = 0; i <= 26; i++) {
         double a = i * .28;
         double[] p = v(Math.cos(a) * 1.12, 2.7 + .34 * Math.sin(a * 3), Math.sin(a) * 1.12);
         if (last != null) {
            s.limb(last, p, .22 - .004 * i, i % 2 == 0 ? BRZ : BRZD);
         }
         last = p;
      }
      s.bone("beam", "root", v(-2.7, 5.4, 0));
      s.limb(v(-3.6, 3.0, 0), v(-1.75, 3.0, 0), .36, RED);
      for (double x : new double[] {-3.3, -2.1}) {
         s.limb(v(x, 3.0, 0), v(x, 5.5, 0), .07, ROPE);
      }
   }

   /** Curled asleep in a straw sandal, under a knitted blanket. */
   private static void sleeper(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.disc(v(0, .05, 0), v(0, 1, 0), 1.05, .14, 8, STL);
      for (int i = 0; i < 9; i++) {
         double z = -.8 + i * .2, w = .42 + .12 * Math.sin((i + 1) / 10.0 * Math.PI);
         s.box(-w, .12, z - .11, w, .24 + .02 * (i % 2), z + .11, ROPE);
      }
      for (int k = -1; k <= 1; k += 2) {
         s.tube(v(k * .5, .22, -.7), v(k * .5, .22, .75), -.2, .12, ROPE);
      }
      double[] last = null;
      for (int i = 0; i < 20; i++) {
         double a = i * .46, r = .42 - i * .012;
         double[] p = v(Math.cos(a) * r, .36 + i * .011, Math.sin(a) * r * 1.2);
         if (last != null) {
            s.limb(last, p, .1 + .008 * i, i % 2 == 0 ? COP : COPD);
         }
         last = p;
      }
      s.bone("breath", "root", v(0, .3, 0));
      for (int i = 0; i < 7; i++) {
         s.bar(v(-.52 + i * .02, .46 + .1 * Math.sin((i + .5) / 7 * Math.PI), -.62 + i * .13), v(.52, .5 + .1 * Math.sin((i + .5) / 7 * Math.PI), -.6 + i * .13), v(0, 0, 1), .135, .09, i % 3 == 0 ? WOOL : i % 3 == 1 ? PAPER : WOOLB);
      }
      s.bone("nose", "root", v(.05, .5, .45));
      s.box(-.12, .44, .3, .24, .66, .62, COP);
      s.box(-.06, .44, .6, .18, .58, .8, COP);
      for (int k = -1; k <= 1; k += 2) {
         s.shard(v(.06 + k * .12, .62, .36), v(.06 + k * .24, .8, .2), .08, COPD);
      }
      s.box(-.14, .56, .5, -.1, .59, .6, MAW);
      s.box(.22, .56, .5, .26, .59, .6, MAW);
      s.bone("eye", "nose", v(.24, .57, .54));
      s.box(.22, .53, .49, .275, .63, .61, EYE);
   }

   /** What a hold defends: the light one leaves on for somebody asleep. Twenty small flames, bones f0 to f19. */
   private static void lamp(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      GateC1Shapes.tube(s, v(0, 0, 0), v(0, 1, 0), new double[][] {{0, 1.1}, {.25, 1.05}, {.45, .4}, {1.5, .32}, {1.9, .8}, {2.15, 1.15}}, 12, .2, STD, COPD, COP, COPD, COP);
      s.disc(v(0, 1.95, 0), v(0, 1, 0), .95, .16, 8, BRZD);
      double[] last = null;
      for (int i = 0; i < 22; i++) {
         double a = i * .5;
         double[] p = v(Math.cos(a) * (.5 - i * .006), .4 + i * .055, Math.sin(a) * (.5 - i * .006));
         if (last != null) {
            s.limb(last, p, .16, i % 2 == 0 ? BRZ : BRZD);
         }
         last = p;
      }
      for (int i = 0; i < 20; i++) {
         double a = i * 2.39996, r = .2 + .038 * i;
         s.bone("f" + i, "root", v(Math.cos(a) * r, 2.0, Math.sin(a) * r));
         s.limb(v(Math.cos(a) * r, 1.98, Math.sin(a) * r), v(Math.cos(a) * r, 2.2 + .15 * hash(i, 1, 1), Math.sin(a) * r), .1, PAPER);
         s.shard(v(Math.cos(a) * r, 2.2, Math.sin(a) * r), v(Math.cos(a) * r, 2.75, Math.sin(a) * r), .13, LAMP);
      }
   }

   /** A scale as large as a door, that falls and stays stuck for a moment. */
   private static void scale(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("scale", "root", v(0, 0, 0));
      for (int i = 0; i < 6; i++) {
         double y = -.4 + i * .52, w = 1.7 * Math.sin((i + .9) / 6.8 * Math.PI) + .15;
         s.bar(v(.06 * i, y, .05 * i * i * .4), v(.06 * i + .06, y + .6, .05 * (i + 1) * (i + 1) * .4), v(1, 0, 0), w, .2, i % 2 == 0 ? COP : COPD);
      }
      s.limb(v(0, -.4, .16), v(.34, 2.7, .8), .2, BRZD);
      s.bone("dust", "root", v(0, 0, 0));
      for (int i = 0; i < 9; i++) {
         double a = i * .7;
         s.shard(v(Math.cos(a) * .5, 0, Math.sin(a) * .5), v(Math.cos(a) * (1 + .5 * hash(i, 1, 4)), .4 + .5 * hash(i, 2, 4), Math.sin(a) * (1 + .5 * hash(i, 1, 4))), .34, i % 2 == 0 ? ST : STD);
      }
   }
}
