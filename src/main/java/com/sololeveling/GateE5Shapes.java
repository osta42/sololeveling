package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;
import java.util.List;

/** What is carved in the Puppet Cart: its players and their mistress, the cloth and gilding of the wagon, and all that hangs from the cross. */
public final class GateE5Shapes {
   static final Mat TEAL = mat(Sculpt.PLANK, 0, .2, 0x1f6f70, 0x1a6062, 0x267f80), TEALD = mat(Sculpt.PLANK, 0, .15, 0x15484c, 0x113e42, 0x1a5458), CREAM = mat(Sculpt.PLANK, 0, .1, 0xd9c79c, 0xccb98c, 0xe4d4ac),
      GILD = mat(Sculpt.METAL, .1, .9, 0xd8a03a, 0xc48f30, 0xe9b54e), PLUM = mat(Sculpt.CLOTH, .02, .08, 0x8a2454, 0x761d48, 0x9c2c60), PLUMD = mat(Sculpt.CLOTH, 0, .05, 0x4c1836, 0x41142e, 0x581d40),
      OCHRE = mat(Sculpt.CLOTH, 0, .05, 0xc98a2c, 0xb87c24, 0xd99a3a), LACE = mat(Sculpt.CLOTH, .04, .1, 0xe8dcc0, 0xdccfb0, 0xf2e8d0), BIRCH = mat(Sculpt.PLANK, .03, .3, 0xd8b888, 0xcbaa79, 0xe3c698),
      JOINT = mat(Sculpt.PLANK, 0, .2, 0x8a5c34, 0x7a502c, 0x9a6a3e), YARN = mat(Sculpt.CLOTH, .02, .1, 0xa9b0bc, 0x99a0ad, 0xbac1cb), DARKW = mat(Sculpt.PLANK, 0, .2, 0x4a3024, 0x3e281e, 0x583a2c),
      STRING = mat(Sculpt.GLOW, 2.6, 0, 0xffc860, 0xffd27a), STRINGF = mat(Sculpt.GLOW, 1.1, 0, 0xc89448), FOOTL = mat(Sculpt.GLOW, 5, 0, 0xffd080), CORAL = mat(Sculpt.GLOW, 4, 0, 0xff3d5e),
      BOARDG = mat(Sculpt.PLANK, .02, .05, 0x3f7f5c, 0x397452, 0x478c66), PAPER = mat(Sculpt.GLOW, .8, .05, 0xf6e6b4, 0xeedca6, 0xfcefc6), PAPERD = mat(Sculpt.CLOTH, .1, .05, 0x9a6a34, 0x8c602e), ROUGE = mat(Sculpt.CLOTH, .02, .1, 0xc8483a, 0xb83e32, 0xd45446),
      NIGHT = mat(Sculpt.CLOTH, .1, .05, 0x3c5aa0, 0x365294, 0x4464ae), INK = mat(Sculpt.CLOTH, 0, .1, 0x18141a, 0x120f14, 0x201b24), NEEDLE = mat(Sculpt.METAL, .1, 1, 0xc4ccd6, 0xb4bcc8, 0xd6dee6), WHALE = mat(Sculpt.PLANK, 0, .2, 0x3e6ea8, 0x386498, 0x4678b4);
   /** Lamps in the arch, footlights on the stage, stars, clouds. */
   public static final int ARCH = 13, FEET = 9, STARS = 20, CLOUDS = 4, PLEATS = 9;
   /** Where the great cross hangs: its middle. */
   static final double CROSS_Y = 28.0, CROSS_Z = -18.0;
   static final List<String> NAMES = List.of("hall", "curtain", "caper", "major", "mother", "bag", "whale", "lamp", "line0", "line1", "line2", "line3", "line4", "line5", "cord", "bead", "noose", "leash", "child");

   private GateE5Shapes() {
   }

   static void make(String name, SculptProps s) {
      switch (name) {
         case "hall" -> hall(s);
         case "curtain" -> curtain(s);
         case "caper" -> caper(s);
         case "major" -> major(s);
         case "mother" -> mother(s);
         case "bag", "whale", "lamp" -> weight(s, name);
         case "cord" -> cord(s);
         case "bead" -> bead(s);
         case "noose" -> noose(s);
         case "leash" -> leash(s);
         case "child" -> child(s);
         default -> {
            if (name.startsWith("line")) {
               int n = name.charAt(4) - '0';
               line(s, GateE5Place.WEIGHTS[n / 3][n % 3]);
            }
         }
      }
   }

   // ================================================================ the wagon's finery, and the sky

   /** The hall is counted in blocks from the middle of the block at the gate's middle. The wagon's own corner is easier to think from. */
   private static void wagon(SculptProps s, double x, double y, double z, double turn) {
      s.blocksAt(x, y - 3, z - 4.5, turn);
   }

   private static void hall(SculptProps s) {
      int f = -17;
      double z = f + 1.2;
      wagon(s, 0, 0, 0, 0);
      s.bone("cloth", "root", v(0, 12.4, f - 6));
      s.box(-8.4, 3, f - 5.9, 8.4, 12.4, f - 5.7, NIGHT);
      for (int i = 0; i < 17; i++) {
         double h = 2.2 + 1.5 * Math.sin(i * .55) + .5 * Math.sin(i * 1.7);
         s.box(-8.4 + i, 3, f - 5.7, -7.4 + i, 3 + h, f - 5.6, BOARDG);
         s.box(-8.4 + i, 3, f - 5.6, -7.4 + i, 3 + h * .5 + .6 * Math.sin(i), f - 5.5, TEAL);
      }
      for (int k = 0; k < 7; k++) {
         s.box(-1.4 + .5 * Math.sin(k * .9), 3 + k * .42, f - 5.5, -.2 + .5 * Math.sin(k * .9) - k * .09, 3.44 + k * .42, f - 5.44, CREAM);
      }
      s.box(2.6, 5, f - 5.5, 5, 6.8, f - 5.4, CREAM);
      for (int k = 0; k < 4; k++) {
         s.box(2.2 + k * .4, 6.8 + k * .35, f - 5.5, 5.4 - k * .4, 7.2 + k * .35, f - 5.38, ROUGE);
      }
      s.box(3.5, 5.4, f - 5.4, 4.1, 6.2, f - 5.32, FOOTL);
      s.disc(v(-4, 10, f - 5.5), v(0, 0, 1), 1, .1, 8, PAPER);
      for (int k = 0; k < 9; k++) {
         double x = -7.4 + 15 * hash(k, 1, 91), y = 8.4 + 3.4 * hash(k, 2, 91);
         s.box(x - .09, y - .09, f - 5.7, x + .09, y + .09, f - 5.62, PAPER);
      }
      s.bone("root", "", null);
      // the pelmet, in points
      for (int i = 0; i < 12; i++) {
         double x = -8.3 + i * 1.5;
         for (int k = 0; k < 4; k++) {
            s.box(x - .75 + k * .19, 11.8 - k * .5, z - .2 + k * .01, x + .75 - k * .19, 13 - k * .5, z + .12 - k * .03, i % 2 == 0 ? PLUM : OCHRE);
         }
         s.box(x - .12, 9.8, z - .15, x + .12, 10.1, z + .09, GILD);
      }
      // the arch and its crescent
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 9.3 - .6, 2, z - .5, side * 9.3 + .6, 13.4, z + .5, GILD);
         for (int k = 0; k < 7; k++) {
            s.box(side * 9.3 - .74, 3 + k * 1.5, z - .6, side * 9.3 + .74, 3.4 + k * 1.5, z + .64, ROUGE);
         }
         s.disc(v(side * 9.3, 14, z), v(0, 0, 1), 1, 1, 7, GILD);
      }
      s.ring(v(0, 6.4, z + .2), v(0, 0, 1), 11.6, .7, .8, 56, GILD, 0);
      s.disc(v(0, 19.6, z + .3), v(0, 0, 1), 1.9, .5, 10, TEALD);
      s.ring(v(0, 19.6, z + .4), v(0, 0, 1), 1.9, .3, .7, 20, GILD, 0);
      s.box(-.5, 19.4, z + .5, .5, 20.6, z + .8, BIRCH);
      for (int k = 0; k < 4; k++) {
         s.box(-.5 + k * .27, 18.7, z + .5, -.32 + k * .27, 19.4, z + .76, BIRCH);
         s.box(-.45 + k * .27, 18.1, z + .55, -.39 + k * .27, 18.7, z + .7, STRING);
      }
      for (int k = 0; k < ARCH; k++) {
         double a = Math.PI * (.16 + .68 * k / (ARCH - 1)), x = Math.cos(a) * 11.6, y = 6.4 + Math.sin(a) * 11.6;
         s.bone("arch" + k, "root", v(x, y, z + .8));
         s.box(x - .22, y - .22, z + .6, x + .22, y + .22, z + .96, FOOTL);
      }
      s.bone("root", "", null);
      // the painted wings
      for (int side = -1; side <= 1; side += 2) {
         wagon(s, side * 9.8, 2, z + .3, side * -34);
         for (int k = 0; k < 5; k++) {
            s.box(side > 0 ? k * 1.1 : -(k + 1) * 1.1, -.6, -.1, side > 0 ? (k + 1) * 1.1 : -k * 1.1, 9 - k * .8 - (k == 4 ? .8 : 0), .1, k % 2 == 0 ? TEAL : CREAM);
         }
         for (int k = 0; k < 4; k++) {
            double q = side * (.9 + k * 1.1);
            for (int p = 0; p < 5; p++) {
               double a = Math.PI * 2 * p / 5 + k;
               s.box(q + Math.cos(a) * .34 - .17, 5.8 - k * .6 + Math.sin(a) * .34 - .17, .1 + p * .004, q + Math.cos(a) * .34 + .17, 5.8 - k * .6 + Math.sin(a) * .34 + .17, .18 + p * .004, k % 2 == 0 ? OCHRE : ROUGE);
            }
            s.box(q - .13, 5.67 - k * .6, .12, q + .13, 5.93 - k * .6, .24, LACE);
            s.limb(v(q, 5.4 - k * .6, .14), v(q, 1, .14), .1, BOARDG);
            s.limb(v(q, 3, .14), v(q + .4, 3.6, .14), .16, BOARDG);
         }
         s.box(side > 0 ? 0 : -5.6, -.7, -.2, side > 0 ? 5.6 : 0, -.2, .24, GILD);
      }
      wagon(s, 0, 0, 0, 0);
      for (int i = 0; i < FEET; i++) {
         double x = -7.6 + i * 1.9;
         s.disc(v(x, 3.3, f + 3.75), v(0, .2, 1), .42, .16, 5, GILD);
         s.bone("foot" + i, "root", v(x, 3.2, f + 3.5));
         s.box(x - .16, 3.02, f + 3.3, x + .16, 3.5, f + 3.6, FOOTL);
         s.bone("root", "", null);
      }
      for (int side = -1; side <= 1; side += 2) {
         wheel(s, side * 4.4, 1.9, f + 4.3, 1.75);
         wheel(s, side * 11.4, 2.4, f - 1, 2.4);
         // cloth gathered over the eaves
         for (int k = 0; k < 9; k++) {
            double q = f + .4 - k * .95;
            s.box(side * 11.6 - .1, 10.6 - .5 * (k & 1), q - .95, side * 11.6 + .1, 12.3, q, k % 2 == 0 ? PLUM : OCHRE);
         }
      }
      sky(s);
      washing(s);
   }

   private static void wheel(SculptProps s, double x, double y, double z, double r) {
      s.ring(v(x, y, z), v(0, 0, 1), r, .28, .34, 18, GILD, 0);
      s.ring(v(x, y, z), v(0, 0, 1), r - .26, .16, .26, 18, ROUGE, 0);
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10;
         s.limb(v(x, y, z), v(x + Math.cos(a) * r * .95, y + Math.sin(a) * r * .95, z), .15, i % 2 == 0 ? CREAM : ROUGE);
      }
      s.disc(v(x, y, z + .1), v(0, 0, 1), .45, .4, 5, GILD);
   }

   private static void sky(SculptProps s) {
      // the cross, high over ring and wagon
      s.blocksAt(0, CROSS_Y, CROSS_Z, 24);
      s.bone("cross", "root", v(0, 0, 0));
      s.box(-15, 0, -.9, 15, 1.2, .9, DARKW);
      s.box(-.9, -.1, -10, .9, 1.3, 10, DARKW);
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 14 - .7, -.3, -1.2, side * 14 + .7, 1.5, 1.2, GILD);
         s.box(-1.2, -.3, side * 9.2 - .7, 1.2, 1.5, side * 9.2 + .7, GILD);
         s.box(side * 7 - .3, -.2, -1.1, side * 7 + .3, 1.4, 1.1, GILD);
      }
      s.disc(v(0, .6, 0), v(0, 1, 0), 2.2, 1.8, 7, GILD);
      s.disc(v(0, .6, 0), v(0, 1, 0), 1.2, 2.2, 6, ROUGE);
      for (double[] e : new double[][] {{-14, 0}, {14, 0}, {0, -9}, {0, 9}}) {
         s.limb(v(e[0], 1, e[1]), v(e[0] * .5, 52, e[1] * .5), .2, STRING);
      }
      // the paper moon, on a string of its own
      s.blocksAt(-15, 20, -31, 14);
      s.bone("moon", "root", v(0, 8, 0));
      s.disc(v(0, 0, 0), v(0, 0, 1), 6.2, .5, 16, PAPER);
      s.ring(v(0, 0, .1), v(0, 0, 1), 6.2, .4, .8, 36, PAPERD, 0);
      for (int k = 0; k < 5; k++) {
         double x = -4.6 + k * 2.3, h = 5.6 - Math.abs(k - 2) * .9;
         s.box(x - .04, -h, .3, x + .04, h, .34, PAPERD);
      }
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 2 - .65, .6, .3, side * 2 + .65, 1.1, .5, PAPERD);
         s.box(side * 2.2 - .75, 1.9, .3, side * 2.2 + .75, 2.2, .45, PAPERD);
      }
      s.bar(v(-.1, .8, .4), v(-.5, -1.4, .5), v(1, 0, 0), .7, .3, PAPERD);
      s.limb(v(0, 6, 0), v(4, 34, 4), .16, STRING);
      s.bone("smile", "moon", v(0, -2.6, .3));
      for (int k = -3; k <= 3; k++) {
         s.box(k * .62 - .33, -3.2 + k * k * .11, .3, k * .62 + .33, -2.75 + k * k * .11, .5, PAPERD);
      }
      s.bone("frown", "moon", v(0, -2.6, .3));
      for (int k = -3; k <= 3; k++) {
         s.box(k * .62 - .33, -2.6 - k * k * .11, .3, k * .62 + .33, -2.15 - k * k * .11, .5, PAPERD);
      }
      // stars and clouds of paper
      for (int i = 0, n = 0; n < STARS; i++) {
         double x = (hash(i, 1, 51) - .5) * 58, z = -14 - 24 * hash(i, 2, 51), y = 17 + 15 * hash(i, 3, 51), r = .55 + .6 * hash(i, 4, 51);
         if (Math.abs(x) < 13 && y < 23 || Math.hypot(x + 15, y - 20) < 8.5) {
            continue;
         }
         s.blocksAt(x, y, z, 30 * (hash(i, 5, 51) - .5));
         s.bone("star" + n++, "root", v(0, 10, 0));
         for (int k = 0; k < 5; k++) {
            double t = Math.PI * 2 * k / 5 + Math.PI / 2;
            s.shard(v(0, 0, .01 * k), v(Math.cos(t) * r * 1.5, Math.sin(t) * r * 1.5, .01 * k), r * .62, PAPER);
         }
         s.limb(v(0, r, 0), v(0, 34, 0), .06, STRINGF);
      }
      double[][] clouds = {{13, 21, -33, 1.15}, {-27, 14, -29, .9}, {25, 15, -29, .9}, {-2, 25, -36, 1}};
      for (int i = 0; i < CLOUDS; i++) {
         double[] q = clouds[i];
         s.blocksAt(q[0], q[1], q[2], q[0] * -.8);
         s.bone("cloud" + i, "root", v(0, 10, 0));
         for (int k = 0; k < 5; k++) {
            s.disc(v((k - 2) * 2.1 * q[3], k % 2 == 0 ? 0 : .9, k * .06), v(0, 0, 1), (1.6 + .7 * hash(k, i, 5)) * q[3], .3, 7, NIGHT);
         }
         s.box(-5.6 * q[3], -1.7 * q[3], -.2, 5.6 * q[3], -.5, .5, NIGHT);
         for (int side = -1; side <= 1; side += 2) {
            s.limb(v(side * 3, 1.4, 0), v(side * 3, 34, 0), .08, STRINGF);
         }
      }
      // trees of painted board
      int n = 0;
      for (double[] b : GateE5Place.BOARDS) {
         double h = b[2];
         s.blocksAt(b[0], GateE5Place.feet((int)b[0], (int)b[1]) + .15, b[1], b[3]);
         s.bone("board" + n++, "root", v(0, h, 0));
         s.box(-.6, 0, -.1, .6, h * .4, .12, JOINT);
         for (int i = 0; i < 4; i++) {
            double w = h * (.42 - i * .085), base = h * (.24 + i * .19);
            for (int k = 0; k < 6; k++) {
               s.box(-w * (1 - k / 6.0) + .06 * i, base + k * h * .055, -.16 + i * .07, w * (1 - k / 6.0) + .06 * i, base + (k + 1) * h * .055, .14 + i * .07, i % 2 == 0 ? BOARDG : TEAL);
            }
            for (int k = -2; k <= 2; k++) {
               s.box(k * w * .34 - .16, base + .12, .16 + i * .07, k * w * .34 + .16, base + .4, .2 + i * .07, CREAM);
            }
         }
         s.limb(v(0, h * .98, 0), v(0, 44, 0), .11, STRING);
      }
      s.bone("root", "", null);
   }

   /** The two lines of the second arrangement, and pegs on them. */
   private static void washing(SculptProps s) {
      s.blocksAt(0, GateE5Place.LOW, 0, 0);
      s.bone("washing", "root", v(4, 5, 7));
      for (int z : GateE5Place.LINES) {
         s.tube(v(-2, 5.8, z), v(10, 5.8, z), .7, .12, STRING);
      }
      s.bone("root", "", null);
   }

   /** Two halves of velvet, pleat by pleat, made shut. Its foot stands on the stage, its middle at the origin. */
   private static void curtain(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int side = -1; side <= 1; side += 2) {
         for (int k = 0; k < PLEATS; k++) {
            double x = side * (.48 + k * .955), deep = .16 * (k & 1);
            s.bone((side < 0 ? "left" : "right") + k, "root", v(x, 0, 0));
            s.box(x - .5, .12, -.2 + deep, x + .5, 10, .1 + deep, k % 2 == 0 ? PLUM : PLUMD);
            s.box(x - .16, .14, .1 + deep, x + .16, 9.9, .22 + deep, k % 2 == 0 ? PLUMD : PLUM);
            s.box(x - .52, .02, -.22 + deep, x + .52, .5, .13 + deep, GILD);
            for (int t = -1; t <= 1; t++) {
               s.box(x + t * .32 - .08, -.0 + .01, .12 + deep, x + t * .32 + .08, .34, .2 + deep, OCHRE);
            }
            if (k < 6) {
               // half a crescent of gold thread on each side, one moon when it is shut
               double a = 3.1 * Math.sqrt(Math.max(0, 1 - Math.pow((k + .5) / 3.3, 2)));
               if (a > 0) {
                  s.box(x - .48, 5.4 + a - .3, .23 + deep, x + .48, 5.4 + a + .1, .27 + deep, GILD);
                  s.box(x - .48, 5.4 - a - .1, .23 + deep, x + .48, 5.4 - a + .3, .27 + deep, GILD);
               }
            }
         }
      }
   }

   // ================================================================ what hangs over the ring

   /** Its foot at the origin; the art hangs it {@link GateE5#HIGH} blocks up. Bone "all" is the thing, "rope" what holds it. */
   private static void weight(SculptProps s, String name) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("all", "root", v(0, 1.4, 0));
      double top;
      if (name.equals("bag")) {
         double[][] p = {{.35, .05}, {1.15, .3}, {1.4, 1.1}, {1.2, 1.95}, {.5, 2.5}, {.6, 2.95}};
         for (int i = 0; i + 1 < p.length; i++) {
            for (int k = 0; k < 9; k++) {
               double a = Math.PI * 2 * k / 9, b = Math.max(p[i][0], p[i + 1][0]);
               s.bar(v(Math.cos(a) * p[i][0], p[i][1], Math.sin(a) * p[i][0]), v(Math.cos(a) * p[i + 1][0], p[i + 1][1], Math.sin(a) * p[i + 1][0]), v(-Math.sin(a), 0, Math.cos(a)), Math.PI * 2 * b / 9 * 1.05, .22, k % 3 == 0 ? CREAM : LACE);
            }
         }
         s.box(-1, .3, -1, 1, 1.9, 1, LACE);
         s.ring(v(0, 2.5, 0), v(0, 1, 0), .6, .2, .26, 8, ROUGE, 0);
         s.box(-.55, .8, 1.2, .5, 1.7, 1.48, OCHRE);
         for (int k = 0; k < 4; k++) {
            s.box(-.75 + k * .42, .7 + .9 * (k & 1), 1.3, -.6 + k * .42, .95 + .9 * (k & 1), 1.54, INK);
         }
         top = 2.9;
      } else if (name.equals("whale")) {
         for (int i = 0; i < 9; i++) {
            double x = -2.6 + i * .56, h = 1.25 * Math.sqrt(Math.max(.05, 1 - Math.pow((x + .5) / 2.75, 2)));
            s.box(x - .29, 1.3 - h * .85, -.62 + .04 * (i & 1), x + .29, 1.3 + h, .62 - .04 * (i & 1), WHALE);
            s.box(x - .27, 1.3 - h * .85 - .06, -.5, x + .27, 1.3 - h * .3, .69 - .03 * (i & 1), LACE);
         }
         s.bar(v(1.7, 1.5, 0), v(2.7, 2.2, 0), v(0, 0, 1), .5, .6, WHALE);
         for (int side = -1; side <= 1; side += 2) {
            s.bar(v(2.6, 2.1, side * .1), v(3.2, 2.7, side * 1), v(0, 1, 0), .7, .24, WHALE);
            s.bar(v(-1, .7, side * .6), v(-.2, .2, side * 1.3), v(1, 0, 0), .7, .2, WHALE);
            s.disc(v(-2, 1.5, side * .68), v(0, 0, 1), .22, .1, 6, LACE);
            s.box(-2.08, 1.42, side * .72 - .06, -1.92, 1.58, side * .72 + .06, INK);
         }
         for (int k = 0; k < 4; k++) {
            double a = Math.PI * (.2 + .2 * k);
            s.tube(v(-.8, 2.4, 0), v(-.8 + Math.cos(a) * 1, 3 + .3 * Math.sin(a), 0), -.35, .13, k % 2 == 0 ? NIGHT : LACE);
         }
         s.ring(v(0, 2.55, 0), v(1, 0, 0), .24, .1, .1, 8, GILD, 0);
         top = 2.75;
      } else {
         s.ring(v(0, .9, 0), v(0, 1, 0), 1.6, .26, .34, 16, GILD, 0);
         s.ring(v(0, 1.7, 0), v(0, 1, 0), .9, .2, .26, 12, GILD, 0);
         for (int k = 0; k < 8; k++) {
            double a = Math.PI * 2 * k / 8, x = Math.cos(a), y = Math.sin(a);
            s.limb(v(x * 1.6, .9, y * 1.6), v(x * .9, 1.7, y * .9), .12, GILD);
            s.box(x * 1.6 - .13, 1, y * 1.6 - .13, x * 1.6 + .13, 1.5, y * 1.6 + .13, LACE);
            s.shard(v(x * 1.6, 1.48, y * 1.6), v(x * 1.6, 1.95, y * 1.6), .17, FOOTL);
            s.shard(v(x * 1.6, .8, y * 1.6), v(x * 1.6, .25, y * 1.6), .2, PAPER);
            if (k % 2 == 0) {
               s.limb(v(x * .9, 1.7, y * .9), v(0, 2.9, 0), .1, GILD);
            }
         }
         s.disc(v(0, .7, 0), v(0, 1, 0), .5, .5, 6, GILD);
         s.shard(v(0, .6, 0), v(0, 0, 0), .4, PAPER);
         top = 2.9;
      }
      s.bone("rope", "all", v(0, top, 0));
      s.limb(v(0, top, 0), v(0, top + 19, 0), .17, STRING);
   }

   /** From a peg in the ground up to the cross, where it goes over and down to its weight. The peg is the origin. */
   private static void line(SculptProps s, double[] w) {
      s.blocksAt(0, 0, 0, 0);
      double dx = w[0] - w[2], dz = w[1] - w[3], up = CROSS_Y - GateE5Place.LOW;
      s.limb(v(0, -.3, 0), v(-dx * .03, .8, -dz * .03), .34, JOINT);
      s.box(-.42, .5, -.12, .42, .72, .12, JOINT);
      s.disc(v(0, .06, 0), v(0, 1, 0), .5, .14, 6, GILD);
      s.bone("cord", "root", v(0, .6, 0));
      s.limb(v(0, .6, 0), v(dx, up, dz), .2, STRING);
      for (int k = 0; k < 3; k++) {
         s.ring(v(0, .5 + k * .14, 0), v(0, 1, 0), .2, .1, .12, 7, STRING, 0);
      }
      // a ribbon on it, to be seen from across the ring
      double l = Math.sqrt(dx * dx + up * up + dz * dz), q = 2.6 / l;
      s.bone("ribbon", "cord", v(dx * q, .6 + up * q, dz * q));
      for (int side = -1; side <= 1; side += 2) {
         s.bar(v(dx * q, .6 + up * q, dz * q), v(dx * q + side * .55, .6 + up * q + .3, dz * q), v(0, 1, 0), .34, .1, ROUGE);
         s.bar(v(dx * q, .6 + up * q, dz * q), v(dx * q + side * .3, .6 + up * q - .8, dz * q + .05), v(0, 0, 1), .1, .24, ROUGE);
      }
   }

   /** A thread across the ring, 24 long from east to west, at knee height: "warn" is how it is seen before it is pulled tight. */
   private static void cord(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("warn", "root", v(0, .06, 0));
      for (int k = -12; k < 12; k++) {
         s.box(k + .1, .03, -.09, k + .82, .1, .09, CORAL);
      }
      s.bone("taut", "root", v(0, .55, 0));
      s.box(-12, .46, -.09, 12, .64, .09, STRING);
      s.box(-12, .5, -.13, 12, .6, .13, STRINGF);
      for (int side = -1; side <= 1; side += 2) {
         s.bone("pin" + (side < 0 ? 0 : 1), "root", v(side * 12, 0, 0));
         s.limb(v(side * 12.1, -.3, 0), v(side * 12, .9, 0), .26, GILD);
      }
   }

   private static void bead(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("bead", "root", v(0, .55, 0));
      s.disc(v(0, .55, 0), v(0, 1, 0), .4, .5, 7, GILD);
      s.disc(v(0, .55, 0), v(0, 1, 0), .28, .74, 6, FOOTL);
      s.disc(v(0, .98, 0), v(0, 1, 0), .24, .14, 6, STRING);
      s.disc(v(0, .12, 0), v(0, 1, 0), .24, .14, 6, STRING);
   }

   private static void noose(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("loop", "root", v(0, .2, 0));
      s.ring(v(0, .12, 0), v(0, 1, 0), 1.4, .14, .14, 24, CORAL, 0);
      s.ring(v(0, .5, 0), v(.1, 1, 0), 1.25, .1, .12, 20, STRING, 0);
      for (int k = 0; k < 3; k++) {
         double a = Math.PI * 2 * k / 3;
         s.limb(v(Math.cos(a) * 1.25, .5, Math.sin(a) * 1.25), v(0, 4.4, 0), .1, STRING);
      }
      s.limb(v(0, 4.4, 0), v(0, 26, 0), .16, STRING);
   }

   /** What a caught hunter hangs from: its foot is over their head. */
   private static void leash(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("leash", "root", v(0, 0, 0));
      s.box(-.75, .55, -.08, .75, .72, .08, DARKW);
      s.box(-.08, .54, -.5, .08, .73, .5, DARKW);
      for (int side = -1; side <= 1; side += 2) {
         s.limb(v(side * .68, .55, 0), v(side * .42, -1.1, 0), .07, STRING);
         s.box(side * .7 - .1, .5, -.12, side * .7 + .1, .77, .12, GILD);
      }
      s.limb(v(0, .7, 0), v(0, 22, 0), .2, STRING);
      s.disc(v(0, 1.15, 0), v(0, 1, 0), .24, .3, 6, FOOTL);
   }

   /** The one that has no strings: it sits on a step, its feet over the edge. The seat is the origin. */
   private static void child(SculptProps s) {
      s.at(0, 0, 0, 0, .72);
      s.bone("body", "root", v(0, 0, 0));
      s.box(-3.4, 0, -2.4, 3.4, 8.4, 2.4, TEAL);
      s.box(-3.7, 0, -2.7, 3.7, 1.6, 2.7, LACE);
      s.box(-1, 1.6, 2.2, 1, 7.4, 2.8, OCHRE);
      for (int side = -1; side <= 1; side += 2) {
         String q = side < 0 ? "L" : "R";
         s.bone("leg" + q, "body", v(side * 1.9, 1, 1));
         s.limb(v(side * 1.9, 1, 0), v(side * 2, 1.2, 6), 2.4, BIRCH);
         s.disc(v(side * 2, 1.2, 6), v(1, 0, 0), 1.4, 2.6, 4, JOINT);
         s.bone("shin" + q, "leg" + q, v(side * 2, 1.2, 6));
         s.limb(v(side * 2, 1.2, 6), v(side * 2, -4, 6.6), 2.1, BIRCH);
         s.box(side * 2 - 1.4, -6, 5.4, side * 2 + 1.4, -3.6, 9.6, INK);
         s.bone("arm" + q, "body", v(side * 4, 7.6, 0));
         s.limb(v(side * 4, 7.6, 0), v(side * 5, 3.4, 1.4), 2, TEAL);
         s.disc(v(side * 5, 3.4, 1.4), v(0, 0, 1), 1.2, 2.2, 4, JOINT);
         s.bone("fore" + q, "arm" + q, v(side * 5, 3.4, 1.4));
         s.limb(v(side * 5, 3.4, 1.4), v(side * 3, 2.6, 5), 1.7, BIRCH);
         s.box(side * 3 - 1, 1.7, 4.6, side * 3 + 1, 3.6, 6.4, BIRCH);
         // the end of a string that was cut
         s.limb(v(side * 3, 3.4, 5.4), v(side * 3.6, 5, 5.6), .5, STRING);
         s.limb(v(side * 3.6, 5, 5.6), v(side * 4.4, 4.6, 6.2), .45, STRING);
      }
      s.bone("scissors", "body", v(0, 2.4, 5));
      for (int side = -1; side <= 1; side += 2) {
         s.shard(v(side * .3, 2.5, 4.6), v(side * 1.6, 2.5, 10), .9, NEEDLE);
         s.ring(v(side * 1.2, 2.5, 3.4), v(0, 1, 0), 1, .4, .5, 8, ROUGE, 0);
      }
      s.disc(v(0, 2.6, 5), v(0, 1, 0), .6, .7, 5, GILD);
      s.bone("head", "body", v(0, 8.6, 0));
      s.box(-3.6, 9, -3.4, 3.6, 16, 3.2, BIRCH);
      s.box(-3, 9.8, 3, 3, 15.4, 3.8, BIRCH);
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 1.6 - .7, 12.4, 3.6, side * 1.6 + .7, 14, 4.1, INK);
         s.box(side * 1.6 - .1, 13.2, 4, side * 1.6 + .5, 13.8, 4.25, FOOTL);
         s.disc(v(side * 2.4, 11.4, 3.7), v(0, 0, 1), .8, .4, 5, ROUGE);
      }
      s.box(-1, 10.6, 3.6, 1, 11.1, 4.1, ROUGE);
      s.box(-4, 14.4, -3.8, 4, 17, 2.8, YARN);
      for (int i = 0; i < 6; i++) {
         s.bar(v(-3 + i * 1.2, 17, 1), v(-3.4 + i * 1.35, 13.8 + (i % 2), 4), v(1, 0, 0), 1.4, .9, YARN);
      }
      s.limb(v(0, 16.6, -1), v(1.4, 19.4, -1.6), .9, YARN);
   }

   // ================================================================ the players: units of 1/16 block

   private static final double HIGH = 170;

   private static void string(SculptProps s, String bone, String parent, double x, double y, double z, double lean) {
      s.bone(bone, parent, v(x, y, z));
      s.limb(v(x, y, z), v(x + lean, HIGH, 0), 1.5, STRING);
      s.disc(v(x, y + .5, z), v(0, 1, 0), 1.2, 1.2, 5, GILD);
      s.bone(bone + "end", parent, v(x, y, z));
      s.limb(v(x, y, z), v(x + 1.4, y + 5, z), 1.1, STRING);
      s.limb(v(x + 1.4, y + 5, z), v(x + 4.4, y + 5.6, z + 1.4), 1, STRING);
      s.limb(v(x + 4.4, y + 5.6, z + 1.4), v(x + 5.4, y + 2.4, z + 1.6), .9, STRING);
   }

   private static void caper(SculptProps s) {
      s.bone("body", "root", v(0, 13.5, 0));
      double y = 13;
      for (int k = 0; k < 4; k++) {
         double in = k == 1 ? .5 : 0;
         s.box(-4.4 + in, y + k * 3, -2.4 - .02 * k, 4.4 - in, y + 3 + k * 3, 2.4 + .02 * k, k % 2 == 0 ? PLUM : OCHRE);
      }
      for (int k = 0; k < 5; k++) {
         for (int side = -1; side <= 1; side += 2) {
            double x = side * (1.1 + 2 * (k & 1));
            s.box(x - .8, y + .6 + k * 2.2, 2.3, x + .8, y + 2.2 + k * 2.2, 2.8, k % 2 == 0 ? OCHRE : LACE);
         }
      }
      for (int k = 0; k < 8; k++) {
         double a = Math.PI * 2 * k / 8, c = Math.cos(a), q = Math.sin(a);
         s.bar(v(c * 4, y + .8, q * 2.4), v(c * 6.6, y - 3.6 - (k & 1), q * 4.6), v(-q, 0, c), 3.6, .7, k % 2 == 0 ? PLUM : OCHRE);
         s.box(c * 6.6 - .5, y - 4.9 - (k & 1), q * 4.6 - .5, c * 6.6 + .5, y - 3.8 - (k & 1), q * 4.6 + .5, GILD);
      }
      for (int side = -1; side <= 1; side += 2) {
         String q = side < 0 ? "L" : "R";
         Mat one = side > 0 ? PLUM : OCHRE, two = side > 0 ? OCHRE : PLUM;
         s.bone("leg" + q, "body", v(side * 2.4, 14, 0));
         s.limb(v(side * 2.4, 14, 0), v(side * 2.8, 7.4, .4), 3.2, one);
         s.disc(v(side * 2.8, 7.4, .4), v(1, 0, 0), 1.6, 3.4, 4, JOINT);
         s.bone("shin" + q, "leg" + q, v(side * 2.8, 7.4, .4));
         s.limb(v(side * 2.8, 7.4, .4), v(side * 2.8, 2, .4), 2.6, two);
         s.box(side * 2.8 - 1.6, 0, -1.4, side * 2.8 + 1.6, 2.4, 4, BIRCH);
         s.shard(v(side * 2.8, 1.4, 3.6), v(side * 2.8, 4.6, 6.6), 1.6, GILD);
         s.bone("arm" + q, "body", v(side * 5, 24, 0));
         s.limb(v(side * 5, 24, 0), v(side * 7.6, 18, .6), 2.6, two);
         s.disc(v(side * 7.6, 18, .6), v(0, 0, 1), 1.5, 2.8, 4, JOINT);
         s.bone("fore" + q, "arm" + q, v(side * 7.6, 18, .6));
         s.limb(v(side * 7.6, 18, .6), v(side * 8.4, 12, 2), 2.2, one);
         s.ring(v(side * 8.3, 13, 1.8), v(0, 1, 0), 1.5, .8, .9, 6, LACE, 0);
         s.box(side * 8.5 - 1.3, 9.6, .8, side * 8.5 + 1.3, 12.4, 3.4, BIRCH);
         string(s, "string" + q, "fore" + q, side * 8.4, 12, 2, side * -4);
      }
      s.bone("head", "body", v(0, 25.6, 0));
      for (int k = 0; k < 9; k++) {
         double a = Math.PI * 2 * k / 9;
         s.bar(v(Math.cos(a) * 2, y + 12.6, Math.sin(a) * 2), v(Math.cos(a) * 6.2, y + 10.8, Math.sin(a) * 5.4), v(-Math.sin(a), 0, Math.cos(a)), 4, .7, k % 2 == 0 ? LACE : ROUGE);
      }
      s.box(-3.8, y + 13, -3.6, 3.8, y + 21, 3.4, BIRCH);
      s.box(-3, y + 14.6, 3.2, 3, y + 20.2, 4.2, BIRCH);
      s.shard(v(0, y + 17.6, 4), v(0, y + 16, 10.6), 1.7, BIRCH);
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 1.9 - .8, y + 17.8, 4, side * 1.9 + .8, y + 19.4, 4.4, INK);
         s.box(side * 1.9 - .45, y + 18.1, 4.3, side * 1.9 + .45, y + 19, 4.7, FOOTL);
         s.disc(v(side * 2.4, y + 16, 4.1), v(0, 0, 1), .8, .4, 5, ROUGE);
         s.limb(v(side * 2, y + 21, -1), v(side * 7, y + 26, -1), 4, side > 0 ? PLUM : OCHRE);
         s.limb(v(side * 7, y + 26, -1), v(side * 11, y + 22, 0), 2.6, side > 0 ? PLUM : OCHRE);
         s.disc(v(side * 11.4, y + 20.6, 0), v(0, 0, 1), 1.4, 2.4, 4, GILD);
      }
      s.bar(v(-2, y + 15.4, 4.3), v(0, y + 14.8, 4.4), v(0, 0, 1), .4, .7, ROUGE);
      s.bar(v(2, y + 15.4, 4.3), v(0, y + 14.8, 4.4), v(0, 0, 1), .4, .7, ROUGE);
      s.box(-4.2, y + 19.8, -4, 4.2, y + 22.4, 3.8, PLUMD);
      string(s, "stringM", "head", 0, y + 22.4, 0, 0);
   }

   private static void major(SculptProps s) {
      s.bone("body", "root", v(0, 14, 0));
      s.box(-5.4, 13, -3, 5.4, 26, 3, TEAL);
      s.box(-5.8, 12, -3.4, 5.8, 14.4, 3.4, LACE);
      s.box(-1.4, 11.8, 3.2, 1.4, 14.6, 4, GILD);
      s.bar(v(-5, 25.6, 3.2), v(5, 14.6, 3.4), v(0, 0, 1), .8, 2, LACE);
      for (int side = -1; side <= 1; side += 2) {
         for (int k = 0; k < 2; k++) {
            s.bar(v(side * (2 + k * 2.4), 13, -3.2), v(side * (2.6 + k * 2.4), 5.4, -4.6), v(1, 0, 0), 2.6, .8, TEAL);
         }
         for (int k = 0; k < 4; k++) {
            s.box(side * 3.4 - .6, 16 + k * 2.5, 3, side * 3.4 + .6, 17.2 + k * 2.5, 3.9, GILD);
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         String q = side < 0 ? "L" : "R";
         s.bone("leg" + q, "body", v(side * 2.8, 14.6, 0));
         s.limb(v(side * 2.8, 14.6, 0), v(side * 3, 7.6, .4), 4, LACE);
         s.disc(v(side * 3, 7.6, .4), v(1, 0, 0), 1.8, 4.2, 4, JOINT);
         s.bone("shin" + q, "leg" + q, v(side * 3, 7.6, .4));
         s.limb(v(side * 3, 7.6, .4), v(side * 3, 2, .4), 3.6, INK);
         s.box(side * 3 - 2, 0, -1.6, side * 3 + 2, 2.6, 4, INK);
         s.box(side * 3 - 2.1, 5.4, -1.8, side * 3 + 2.1, 6.4, 2.6, GILD);
         s.bone("arm" + q, "body", v(side * 6.6, 24.6, 0));
         s.box(side * 7 - 2.4, 24.4, -2.8, side * 7 + 2.4, 26.6, 2.8, GILD);
         for (int k = 0; k < 4; k++) {
            s.box(side * 7 - 2.2 + k * 1.2, 22.6, 2.4, side * 7 - 1.4 + k * 1.2, 24.6, 3, GILD);
         }
         s.limb(v(side * 6.6, 24.4, 0), v(side * 8.4, 18, .6), 3, TEAL);
         s.disc(v(side * 8.4, 18, .6), v(0, 0, 1), 1.7, 3.2, 4, JOINT);
         s.bone("fore" + q, "arm" + q, v(side * 8.4, 18, .6));
         s.limb(v(side * 8.4, 18, .6), v(side * 8.8, 12.4, 2), 2.7, TEAL);
         s.box(side * 8.8 - 1.6, 12.6, .4, side * 8.8 + 1.6, 14.2, 3.6, LACE);
         s.box(side * 8.8 - 1.4, 9.8, .8, side * 8.8 + 1.4, 12.6, 3.6, BIRCH);
         string(s, "string" + q, "fore" + q, side * 8.8, 13, 2, side * -4);
      }
      // the sabre, in the right hand, along the arm's own front
      s.bone("sabre", "foreR", v(8.8, 11.2, 2.2));
      s.limb(v(8.8, 11.2, .6), v(8.8, 11.2, 4.6), 1.2, JOINT);
      s.bar(v(6.8, 11.2, 5), v(10.8, 11.2, 5), v(0, 1, 0), 2.6, .9, GILD);
      s.bar(v(8.8, 11.2, 5), v(8.8, 12, 14), v(1, 0, 0), 1, 2, NEEDLE);
      s.shard(v(8.8, 12, 13), v(8.8, 14, 23), 1.6, NEEDLE);
      // the drum, on the left
      s.bone("drum", "foreL", v(-8.8, 13, 3));
      double[] n = v(0, 0, 1);
      s.disc(v(-7.4, 13.4, 5.6), n, 7.2, 3.8, 9, ROUGE);
      for (int k = 0; k < 9; k++) {
         double a = Math.PI * 2 * k / 9, b = a + Math.PI / 9;
         s.limb(v(-7.4 + Math.cos(a) * 7.4, 13.4 + Math.sin(a) * 7.4, 3.6), v(-7.4 + Math.cos(b) * 7.4, 13.4 + Math.sin(b) * 7.4, 7.6), .7, LACE);
      }
      s.disc(v(-7.4, 13.4, 7.2), n, 6.6, 1.4, 9, LACE);
      s.ring(v(-7.4, 13.4, 7.6), n, 7.2, 1, 1.5, 18, GILD, 0);
      s.ring(v(-7.4, 13.4, 3.6), n, 7.2, 1, 1.5, 18, GILD, 0);
      for (int k = 0; k < 4; k++) {
         double a = Math.PI / 2 * k;
         s.shard(v(-7.4, 13.4, 8), v(-7.4 + Math.cos(a) * 4.6, 13.4 + Math.sin(a) * 4.6, 8.1), 1.8, k % 2 == 0 ? TEAL : PLUM);
      }
      s.bone("head", "body", v(0, 26.4, 0));
      s.box(-3.8, 26.6, -3.6, 3.8, 34, 3.6, BIRCH);
      s.box(-3.4, 28.4, 3.4, 3.4, 33, 4.2, BIRCH);
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 1.9 - .8, 30.6, 4, side * 1.9 + .8, 32.2, 4.4, INK);
         s.box(side * 1.9 - .45, 30.9, 4.3, side * 1.9 + .45, 31.8, 4.7, FOOTL);
         s.disc(v(side * 2.7, 29.4, 4), v(0, 0, 1), .8, .5, 5, ROUGE);
         s.bar(v(side * 3.4, 30, 4.6), v(0, 29.6, 4.9), v(0, 0, 1), 1, 1.3, INK);
      }
      s.bone("jaw", "head", v(0, 28.4, 0));
      s.box(-3.5, 26.4, 1.8, 3.5, 28.5, 4.5, BIRCH);
      s.box(-3.95, 26.8, 1, 3.95, 27.6, 2.2, JOINT);
      s.bone("head", "body", null);
      s.box(-4.6, 33.4, -4.6, 4.6, 35, 5.8, INK);
      s.box(-4.2, 35, -4, 4.2, 43, 4, ROUGE);
      s.box(-4.6, 42, -4.4, 4.6, 43.4, 4.4, GILD);
      s.disc(v(0, 38.6, 4.2), v(0, 0, 1), 2, .8, 5, GILD);
      for (int side = -1; side <= 1; side += 2) {
         s.tube(v(side * 4.4, 41, 3), v(0, 37, 4.8), 1, .6, LACE);
      }
      for (int k = 0; k < 4; k++) {
         s.limb(v(0, 43 + k * 2, -k * .5), v(0, 45.4 + k * 2, -k * .5 - .6), 2.6 - k * .4, LACE);
      }
      string(s, "stringM", "head", 0, 43.4, -2.6, 0);
   }

   /** Mother Strings: 72 units to the top of her hair, drawn at {@link GateE5Mother#scale}. */
   private static void mother(SculptProps s) {
      Mat[] patch = {PLUM, TEAL, OCHRE, PLUMD, TEALD};
      s.bone("hover", "root", v(0, 31, 0));
      for (int side = -1; side <= 1; side += 2) {
         String q = side < 0 ? "L" : "R";
         s.bone("boot" + q, "hover", v(side * 3, 16, 0));
         s.limb(v(side * 3, 20, 0), v(side * 3.4, 6, 1), 2, BIRCH);
         s.disc(v(side * 3.4, 6, 1), v(1, 0, 0), 1.5, 2.4, 4, JOINT);
         s.box(side * 3.4 - 1.8, 1.4, -1, side * 3.4 + 1.8, 5, 5.4, INK);
         s.box(side * 3.4 - 1.9, 4, -1.2, side * 3.4 + 1.9, 5.2, 2, GILD);
      }
      // three skirts, one over another: the widest first
      double[][] tier = {{31, 5.4, 9, 15.4}, {31.6, 5.2, 16, 12.6}, {32.2, 5, 22.6, 9.6}};
      for (int t = 0; t < 3; t++) {
         s.bone("skirt" + t, "hover", v(0, 31, 0));
         for (int i = 0; i < 16; i++) {
            double a = Math.PI * 2 * (i + t * .5) / 16, c = Math.cos(a), q = Math.sin(a), low = tier[t][2] + 1.4 * (i & 1), r = tier[t][3], top = tier[t][0], in = tier[t][1];
            double[] m = v(c * (in + r) * .56, (top + low) * .56, q * (in + r) * .56);
            Mat k = patch[(i * 3 + t * 2) % 5];
            s.bar(v(c * in, top, q * in), m, v(-q, 0, c), 4.4, 1 + .02 * (i & 1), k);
            s.bar(m, v(c * r, low, q * r), v(-q, 0, c), 6, 1 + .02 * (i & 1), k);
            s.bar(v(c * (r - .4), low + 1.8, q * (r - .4)), v(c * (r + .5), low - .6, q * (r + .5)), v(-q, 0, c), 6.2, 1.3 + .02 * (i & 1), LACE);
            if ((i + t) % 3 == 0) {
               double[] p = mix(m, v(c * r, low, q * r), .35);
               s.bar(v(p[0] + c * .5, p[1] + 1.4, p[2] + q * .5), v(p[0] + c * .9, p[1] - 1.4, p[2] + q * .9), v(-q, 0, c), 2.4, .9, patch[(i + t + 2) % 5]);
            }
         }
      }
      s.bone("body", "hover", v(0, 32, 0));
      s.box(-6, 31, -4.6, 6, 33.6, 4.8, INK);
      s.box(-1.6, 30.8, 4.6, 1.6, 33.8, 5.8, GILD);
      for (int i = 0; i < 4; i++) {
         double x = -7.6 + i * 5 + (i > 1 ? .4 : 0), z = i == 0 || i == 3 ? 6 : 8.6;
         s.bone("reel" + i, "body", v(x, 31.6, z - 1));
         s.limb(v(x, 31.6, z - 1.6), v(x, 29, z), .5, INK);
         s.disc(v(x, 29, z), v(0, 1, 0), 1.9, .7, 5, JOINT);
         s.disc(v(x, 27, z), v(0, 1, 0), 1.5, 3.4, 5, i % 2 == 0 ? STRING : CORAL);
         s.disc(v(x, 25, z), v(0, 1, 0), 1.9, .7, 5, JOINT);
      }
      s.bone("chest", "body", v(0, 34, 0));
      s.box(-5.4, 33, -3.6, 5.4, 46, 3.8, PLUMD);
      s.box(-3, 33.8, 3.6, 3, 44, 4.6, LACE);
      for (int i = 0; i < 4; i++) {
         s.bar(v(-2.6, 35 + i * 2.4, 4.9), v(2.6, 37 + i * 2.4, 4.9), v(0, 0, 1), .6, .6, ROUGE);
         s.bar(v(2.6, 35 + i * 2.4, 5), v(-2.6, 37 + i * 2.4, 5), v(0, 0, 1), .6, .6, ROUGE);
      }
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 5; i++) {
            double z = -5 + i * 2.6;
            s.bar(v(side * 1.6, 48.4, z * .6), v(side * 9.6, 44 - (i == 2 ? 0 : .6), z), v(0, 0, 1), 3, 1.4 + .04 * (i & 1), i % 2 == 0 ? OCHRE : TEAL);
            s.limb(v(side * 9.4, 44, z), v(side * 10.4, 39.6, z + .2), .8, LACE);
         }
      }
      for (int i = 0; i < 5; i++) {
         s.bar(v(-4 + i * 2, 47.6, 3.6), v((-4 + i * 2) * .5, 40 + Math.abs(i - 2) * 1.6, 5.6), v(1, 0, 0), 2.2, 1 + .04 * (i & 1), i % 2 == 0 ? OCHRE : TEAL);
         s.bar(v(-4.4 + i * 2.2, 47.6, -3.4), v(-6 + i * 3, 34 - 3 * (2 - Math.abs(i - 2)), -6.4), v(1, 0, 0), 3.2, 1 + .04 * (i & 1), i % 2 == 0 ? TEAL : OCHRE);
      }
      s.disc(v(0, 45.4, 5.8), v(0, 0, 1), 1.8, 1, 5, GILD);
      for (int side = -1; side <= 1; side += 2) {
         String q = side < 0 ? "L" : "R";
         // the upper arms: each works a cross of its own
         double[] sh = v(side * 7, 45, 0), el = v(side * 16, 43, 3), wr = v(side * 21, 53, 7);
         s.bone("arm" + q, "chest", sh);
         s.limb(sh, el, 3, PLUM);
         s.disc(el, v(0, 0, 1), 2.1, 3.4, 5, JOINT);
         for (int i = 0; i < 3; i++) {
            double[] p = mix(sh, el, .3 + i * .3);
            s.bar(p, v(p[0] + side * .6, p[1] - 5 - i, p[2] - .6), v(1, 0, 0), 3, .8 + .03 * i, i % 2 == 0 ? OCHRE : PLUM);
         }
         s.bone("fore" + q, "arm" + q, el);
         s.limb(el, wr, 2.4, BIRCH);
         s.disc(wr, v(0, 0, 1), 1.7, 2.8, 5, JOINT);
         s.box(wr[0] - 1.8, wr[1], wr[2] - 1.4, wr[0] + 1.8, wr[1] + 3.4, wr[2] + 1.6, BIRCH);
         for (int i = 0; i < 4; i++) {
            double x = wr[0] - 2.4 + i * 1.6;
            s.limb(v(x, wr[1] + 3, wr[2] + 1), v(x, wr[1] + 5.6, wr[2] + 3.4), .8, BIRCH);
            s.limb(v(x, wr[1] + 5.6, wr[2] + 3.4), v(x, wr[1] + 3.4, wr[2] + 5.8), .8, BIRCH);
         }
         s.bone("cross" + q, "fore" + q, v(wr[0], wr[1] + 4, wr[2] + 4.4));
         s.bar(v(wr[0] - 9, wr[1] + 4, wr[2] + 4.4), v(wr[0] + 9, wr[1] + 4, wr[2] + 4.4), v(0, 1, 0), 1.6, 1.8, DARKW);
         s.bar(v(wr[0], wr[1] + 4.02, wr[2] - 3), v(wr[0], wr[1] + 4.02, wr[2] + 12), v(0, 1, 0), 1.6, 1.8, DARKW);
         for (int e = -1; e <= 1; e += 2) {
            s.box(wr[0] + e * 8.4 - .8, wr[1] + 2.9, wr[2] + 3.2, wr[0] + e * 8.4 + .8, wr[1] + 5.2, wr[2] + 5.6, GILD);
         }
         for (int k = 0; k < 3; k++) {
            double x = wr[0] + (k - 1) * 8.4, z = wr[2] + (k == 1 ? 11 : 4.4);
            s.bone("thread" + q + k, "cross" + q, v(x, wr[1] + 3.4, z));
            s.limb(v(x, wr[1] + 3.4, z), v(x, 33 + 5 * k, z), .6, STRING);
         }
         // what holds that arm up
         s.bone("hold" + q, "fore" + q, v(wr[0], wr[1] + 3, wr[2]));
         s.limb(v(wr[0], wr[1] + 3, wr[2]), v(wr[0] - side * 9, 330, -10), 1.9, STRING);
         s.bone("hold" + q + "end", "fore" + q, v(wr[0], wr[1] + 3, wr[2]));
         s.limb(v(wr[0], wr[1] + 3, wr[2]), v(wr[0] + side * 4, wr[1] + 8, wr[2]), 1.4, STRING);
         s.limb(v(wr[0] + side * 4, wr[1] + 8, wr[2]), v(wr[0] + side * 7, wr[1] + 1, wr[2] + 1), 1.2, STRING);
         s.bone("back" + q, "chest", v(side * 7, 46, -2));
         s.limb(v(side * 7, 46, -2), v(side * 4, 330, -12), 1.9, STRING);
         s.bone("back" + q + "end", "chest", v(side * 7, 46, -2));
         s.limb(v(side * 7, 46, -2), v(side * 10, 50, -5), 1.4, STRING);
         s.limb(v(side * 10, 50, -5), v(side * 11, 42, -7), 1.2, STRING);
         // the lower arms
         double[] el2 = v(side * 12, 33, 5), wr2 = v(side * 13, 36, 13);
         s.bone("low" + q, "chest", v(side * 6, 40, 1));
         s.limb(v(side * 6, 40, 1), el2, 2.8, PLUM);
         s.disc(el2, v(0, 0, 1), 2, 3.2, 5, JOINT);
         s.bone("lowf" + q, "low" + q, el2);
         s.limb(el2, wr2, 2.2, BIRCH);
         s.ring(v(side * 12.9, 35.6, 12), v(0, .3, 1), 1.7, .8, 1, 6, LACE, 0);
         s.box(side * 13 - 1.7, 34.4, 12, side * 13 + 1.7, 37.8, 15, BIRCH);
      }
      s.bone("needle", "lowfR", v(13, 36, 14));
      s.limb(v(22, 43, 12.8), v(1, 27, 16), 1.6, NEEDLE);
      s.shard(v(2, 27.8, 15.9), v(-15, 14.8, 18.4), 1.9, NEEDLE);
      s.ring(v(23.6, 44.2, 12.6), v(.3, -.4, 1), 1.7, .7, .9, 8, NEEDLE, 0);
      s.bone("thread", "needle", v(23.6, 44.2, 12.6));
      s.tube(v(23.6, 44.2, 12.8), v(17, 12, 9), 5, .7, STRING);
      for (int i = 0; i < 4; i++) {
         s.bone("finger" + i, "lowfL", v(-14.4 + i, 37, 14.6));
         double x = -14.6 + i * 1.05;
         s.limb(v(x, 37, 14.6), v(x - 2 + i * 1, 40.4, 17), .8, BIRCH);
         s.limb(v(x - 2 + i * 1, 40.4, 17), v(x - 3 + i * 1.6, 39, 20), .7, BIRCH);
         s.limb(v(x - 3 + i * 1.6, 39, 20), v(x - 3.4 + i * 1.8, 14 + 4 * hash(i, 2, 2), 21), .5, STRING);
      }
      // the head: a turned face with a jaw on a hinge
      s.bone("head", "chest", v(0, 47.6, 0));
      s.limb(v(0, 46, 0), v(0, 50, .4), 3, JOINT);
      s.box(-4.8, 51.4, -4, 4.8, 60, 3.8, BIRCH);
      s.box(-4.2, 52, 3.6, 4.2, 59.6, 5, BIRCH);
      s.box(-3.4, 52.8, 4.8, 3.4, 58.8, 5.7, BIRCH);
      s.box(-2.6, 51.4, 4, 2.6, 52.6, 5.4, INK);
      for (int side = -1; side <= 1; side += 2) {
         s.disc(v(side * 3.1, 54.4, 5.6), v(0, 0, 1), 1.2, .8, 5, ROUGE);
         s.disc(v(side * 2.1, 56.6, 5.8), v(0, 0, 1), 1.5, .5, 5, INK);
         s.disc(v(side * 2.1, 56.6, 6), v(0, 0, 1), .9, .6, 5, FOOTL);
         s.ring(v(side * 2.1, 56.6, 6.4), v(0, 0, 1), 1.8, .4, .5, 10, GILD, 0);
         s.bar(v(side * 1, 59.2, 5.9), v(side * 3.8, 58.7, 5.8), v(0, 0, 1), .7, .6, YARN);
         s.limb(v(side * 5.4, 58, 1), v(side * 5.6, 50, 2.4), 1.7, YARN);
      }
      s.shard(v(0, 56.4, 5.6), v(0, 54, 9.4), 1.7, BIRCH);
      for (int i = 0; i < 9; i++) {
         double x = -4.8 + i * 1.2;
         s.bar(v(x * .5, 62, 1), v(x * 1.12, 59.4 - Math.abs(x) * .5, 4.5 - Math.abs(x) * .2), v(1, 0, 0), 1.7, 1.3 + .04 * (i & 1), YARN);
      }
      s.box(-5.4, 55, -5, 5.4, 62, 2, YARN);
      s.disc(v(0, 65, -2.6), v(0, 1, .2), 5, 5, 8, YARN);
      s.disc(v(0, 68.4, -3), v(0, 1, .2), 3.6, 2.4, 7, YARN);
      s.ring(v(0, 63.2, -2), v(0, 1, .2), 5, 1.2, 1.2, 12, OCHRE, 0);
      s.limb(v(-9, 71.6, -1), v(8, 60.6, -3), .9, GILD);
      s.disc(v(-9.4, 72, -1), v(1, -.6, 0), 1.3, 1.6, 5, ROUGE);
      s.limb(v(9, 71.6, -4), v(-8, 60.6, -2), .9, GILD);
      s.disc(v(9.4, 72, -4), v(1, .6, 0), 1.3, 1.6, 5, ROUGE);
      s.bone("jaw", "head", v(0, 52, 1));
      s.box(-3.4, 48.8, 1.4, 3.4, 51.8, 5.9, BIRCH);
      s.box(-2.6, 51.6, 2, 2.6, 52, 5.5, ROUGE);
      s.box(-5, 50.6, .8, 5, 51.8, 2.4, JOINT);
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 3.5 - .3, 48.9, 4.6, side * 3.5 + .3, 52, 6.1, JOINT);
      }
   }
}
