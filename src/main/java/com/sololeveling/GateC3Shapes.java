package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;
import java.util.List;

/** What is carved in the Siege of Nowhere: grille, oil, ram, slings, ladders, cloth and fires. Its people are in {@link GateC3Bodies}. */
final class GateC3Shapes {
   static final Mat IRON = mat(Sculpt.METAL, 0, .6, 0x3c4048, 0x34383f, 0x464a53), DARK = mat(Sculpt.METAL, 0, .4, 0x24262c, 0x1f2126, 0x2b2d34), STEEL = mat(Sculpt.METAL, 0, 1, 0x9aa2ae, 0x8b939f, 0xabb2bd), WOOD = mat(Sculpt.PLANK, 0, .1, 0x6a4a2c, 0x5d4026, 0x775433),
      WOODD = mat(Sculpt.PLANK, 0, .1, 0x46301e, 0x3c2919, 0x513824), ROPE = mat(Sculpt.CLOTH, 0, .1, 0xa08a60, 0x907b54, 0xb0996c), OIL = mat(Sculpt.GLOW, 1.6, 0, 0xff8a24), FLAME = mat(Sculpt.GLOW, 4, 0, 0xffb648), FLAME2 = mat(Sculpt.GLOW, 3, 0, 0xff7a20), COAL = mat(Sculpt.GLOW, 1.2, 0, 0xd8481c),
      BLUE = mat(Sculpt.CLOTH, .04, .1, 0x2c4a8c, 0x264180, 0x345498), BLUED = mat(Sculpt.CLOTH, 0, .1, 0x1c2f5e, 0x182852, 0x22376c), RED = mat(Sculpt.CLOTH, .04, .1, 0x9a2a26, 0x8a2421, 0xaa332d), REDD = mat(Sculpt.CLOTH, 0, .1, 0x5e1a1a, 0x521616, 0x6b2020), PALE = mat(Sculpt.CLOTH, .04, .1, 0xd8d0bc, 0xcac2ae, 0xe4dcca),
      ROCK = mat(Sculpt.ROCK, 0, .05, 0x77746c, 0x6a675f, 0x848178), GILT = mat(Sculpt.METAL, 0, .8, 0xb08a3e, 0x9e7a35, 0xc0994a), FAR = mat(Sculpt.GLOW, 2.4, 0, 0xffa040), FARD = mat(Sculpt.GLOW, 1.2, 0, 0xd8641c), CLAY = mat(Sculpt.ROCK, 0, .1, 0xc8a88a, 0xb8987a, 0xd4b698);
   static final List<String> NAMES = List.of("grille", "pot", "ram", "stone", "supper", "standard", "host", "fire", "flag", "pennon", "sling", "ladders", "ladderman", "pavisier", "pitchman", "castellan");

   private GateC3Shapes() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "grille" -> grille(s);
         case "pot" -> pot(s);
         case "ram" -> ram(s);
         case "stone" -> stone(s);
         case "supper" -> supper(s);
         case "standard" -> standard(s);
         case "host" -> host(s);
         case "fire" -> fire(s);
         case "flag" -> flag(s);
         case "pennon" -> pennon(s);
         case "sling" -> sling(s);
         case "ladders" -> ladders(s);
         default -> GateC3Bodies.carve(name, s);
      }
   }

   /** A ladder between two points; {@code across} is the way of its rungs. In the units now set. */
   static void ladder(SculptProps s, double[] a, double[] b, double[] across, double half, double thick, double step, Mat rail, Mat rung) {
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(a[0] + across[0] * half * d, a[1] + across[1] * half * d, a[2] + across[2] * half * d), v(b[0] + across[0] * half * d * .86, b[1] + across[1] * half * d * .86, b[2] + across[2] * half * d * .86), thick, rail);
      }
      double l = Math.sqrt(Sculpt.dot(Sculpt.sub(b, a), Sculpt.sub(b, a)));
      for (double t = step * .6; t < l; t += step) {
         double[] p = mix(a, b, t / l);
         double k = half * (1 - .14 * t / l) + thick * .6;
         s.limb(v(p[0] - across[0] * k, p[1] - across[1] * k, p[2] - across[2] * k), v(p[0] + across[0] * k, p[1] + across[1] * k, p[2] + across[2] * k), thick * .72, rung);
      }
   }

   private static void grille(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("grille", "root", v(0, 0, 0));
      for (int i = -6; i <= 6; i++) {
         double x = i * .56, top = Math.abs(x) > 2.5 ? 5.2 : Math.abs(x) > 1.6 ? 6.2 : 7;
         s.box(x - .09, .3, -.09, x + .09, top, .09, i % 3 == 0 ? IRON : DARK);
         s.shard(v(x, .45, 0), v(x, -.02, 0), .16, STEEL);
      }
      for (double y = .8; y < 6.8; y += .86) {
         double w = y > 6 ? 2.4 : y > 5 ? 3 : 3.5;
         s.box(-w, y - .08, -.15, w, y + .08, .15, IRON);
         for (double x = -w + .3; x < w; x += 1.12) {
            s.box(x - .07, y - .07, .1, x + .07, y + .07, .21, STEEL);
         }
      }
   }

   /** A pot of oil on its gallows; it tips to the south (+z). Bones wheel, arm, pot (tips), oil, stream. */
   private static void pot(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("frame", "root", v(0, 0, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(d * 1.15, 0, -.75), v(d * .95, 4.1, 0), .24, WOODD);
         s.limb(v(d * 1.15, 0, .75), v(d * .95, 4.1, 0), .24, WOODD);
         s.limb(v(d * 1.12, .9, -.62), v(d * 1.12, .9, .62), .16, WOOD);
         s.box(d * 1.15 - .22, 0, -.95, d * 1.15 + .22, .2, -.55, IRON);
         s.box(d * 1.15 - .22, 0, .55, d * 1.15 + .22, .2, .95, IRON);
         s.disc(v(d * .97, 4.05, 0), v(1, 0, 0), .26, .34, 6, IRON);
      }
      s.limb(v(-1.15, 4.1, 0), v(1.15, 4.1, 0), .24, WOOD);
      s.bone("wheel", "root", v(1.34, 1.5, 0));
      s.ring(v(1.38, 1.5, 0), v(1, 0, 0), .56, .1, .1, 14, IRON, 0);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI * i / 4;
         s.limb(v(1.38, 1.5 - Math.cos(a) * .72, -Math.sin(a) * .72), v(1.38, 1.5 + Math.cos(a) * .72, Math.sin(a) * .72), .07, WOOD);
      }
      s.bone("chain", "root", v(0, 0, 0));
      for (int i = 0; i < 9; i++) {
         s.ring(v(1.2 - i * .012, 1.75 + i * .27, 0), i % 2 == 0 ? v(1, 0, 0) : v(0, 0, 1), .11, .045, .05, 6, IRON, 0);
      }
      s.bone("pot", "root", v(0, 3.0, 0));
      GateC1Shapes.tube(s, v(0, 2.0, 0), v(0, 1, 0), new double[][] {{0, .22}, {.16, .55}, {.5, .8}, {.95, .82}, {1.2, .7}, {1.32, .82}}, 14, .12, DARK, DARK, IRON, DARK, IRON);
      s.disc(v(0, 2.04, 0), v(0, 1, 0), .5, .12, 7, DARK);
      s.ring(v(0, 2.72, 0), v(0, 1, 0), .84, .07, .16, 16, GILT, 0);
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(d * .82, 2.95, 0), v(d * .5, 4.0, 0), .08, IRON);
         s.disc(v(d * .86, 2.95, 0), v(1, 0, 0), .14, .12, 6, GILT);
      }
      s.box(-.18, 3.2, .62, .18, 3.32, 1.0, IRON);
      s.bone("oil", "pot", v(0, 3.12, 0));
      s.disc(v(0, 3.12, 0), v(0, 1, 0), .7, .06, 8, OIL);
      s.bone("coals", "root", v(0, 0, 0));
      GateC1Shapes.tube(s, v(0, .05, 0), v(0, 1, 0), new double[][] {{0, .3}, {.3, .55}, {.55, .62}}, 10, .06, IRON);
      for (int i = 0; i < 9; i++) {
         double a = i * 2.4, r = .1 + .045 * i;
         s.box(Math.cos(a) * r - .12, .42, Math.sin(a) * r - .12, Math.cos(a) * r + .12, .58 + .1 * hash(i, 1, 2), Math.sin(a) * r + .12, i % 3 == 0 ? WOODD : COAL);
      }
      s.bone("stream", "root", v(0, 0, 0));
      for (int i = 0; i < 7; i++) {
         double z = 1.3 + i * 1.35, w = 1.0 + i * .22;
         s.box(-w, .02, z - .72, w * (.8 + .2 * hash(i, 2, 2)), .05 + .012 * (i % 2), z + .72, i % 2 == 0 ? OIL : FLAME2);
      }
      s.bone("fall", "root", v(0, 0, 0));
      for (int i = 0; i < 6; i++) {
         double t = i / 6.0, u = (i + 1) / 6.0;
         s.bar(v(0, 3 - 3 * t * t, .9 + t * 1.1), v(0, 3 - 3 * u * u, .9 + u * 1.1), v(1, 0, 0), .5 + .5 * t, .12, i % 2 == 0 ? OIL : FLAME);
      }
   }

   /** A ram under a roof of hides, ten long, its head to the north (-z). Bones cart, w0 to w3, beam. */
   private static void ram(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("cart", "root", v(0, 0, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 1.5 - .16, .75, -3.2, d * 1.5 + .16, 1.1, 4.2, WOODD);
         for (double z : new double[] {-3, -.7, 1.7, 4}) {
            s.limb(v(d * 1.5, 1, z), v(d * 1.35, 2.7, z), .2, WOOD);
            s.limb(v(d * 1.35, 2.7, z), v(0, 3.75, z), .18, WOOD);
         }
         s.limb(v(d * 1.35, 2.7, -3.2), v(d * 1.35, 2.7, 4.2), .18, WOODD);
         for (int i = 0; i < 6; i++) {
            double z0 = -3.4 + i * 1.3;
            double[] top = v(0, 3.92, z0 + .65), low = v(d * (1.72 + .1 * hash(i, d, 1)), 2.42 - .2 * hash(i, d, 4), z0 + .65);
            s.bar(top, low, v(0, 0, 1), 1.36, .1, i % 3 == 1 ? REDD : i % 3 == 0 ? mat(Sculpt.CLOTH, 0, .1, 0x5a4636, 0x4e3c2e, 0x665040) : WOODD);
            s.bar(low, v(low[0] + d * .06, low[1] - .3 - .25 * hash(i, d, 7), low[2]), v(0, 0, 1), 1.1, .08, REDD);
         }
      }
      s.limb(v(0, 3.95, -3.5), v(0, 3.95, 4.5), .22, WOODD);
      for (double z : new double[] {-2.4, 3.4}) {
         s.limb(v(-1.9, .7, z), v(1.9, .7, z), .18, IRON);
      }
      int n = 0;
      for (double z : new double[] {-2.4, 3.4}) {
         for (int d = -1; d <= 1; d += 2) {
            double[] c = v(d * 1.88, .7, z);
            s.bone("w" + n++, "cart", c);
            s.ring(c, v(1, 0, 0), .62, .16, .2, 14, WOODD, 0);
            s.ring(c, v(1, 0, 0), .7, .04, .22, 14, IRON, 0);
            for (int i = 0; i < 4; i++) {
               double a = Math.PI * i / 4;
               s.limb(v(c[0], c[1] - Math.cos(a) * .6, c[2] - Math.sin(a) * .6), v(c[0], c[1] + Math.cos(a) * .6, c[2] + Math.sin(a) * .6), .1, WOOD);
            }
            s.disc(c, v(1, 0, 0), .18, .32, 6, IRON);
         }
      }
      s.bone("beam", "cart", v(0, 3.6, 0));
      for (double z : new double[] {-1.8, 2.6}) {
         for (int d = -1; d <= 1; d += 2) {
            s.limb(v(d * .2, 3.6, z), v(d * .45, 1.9, z), .08, ROPE);
         }
         s.ring(v(0, 1.75, z), v(0, 0, 1), .5, .08, .22, 10, ROPE, 0);
      }
      GateC1Shapes.tube(s, v(0, 1.75, 4.4), v(0, 0, -1), new double[][] {{0, .36}, {4, .42}, {7.6, .46}}, 10, .2, WOOD, WOODD);
      for (double z : new double[] {3.8, .4, -2.8}) {
         s.ring(v(0, 1.75, z), v(0, 0, 1), .5, .06, .26, 12, IRON, 0);
      }
      // the head: a mailed fist of iron
      double hz = -3.4;
      GateC1Shapes.tube(s, v(0, 1.75, hz), v(0, 0, -1), new double[][] {{0, .52}, {.4, .66}, {.55, .6}}, 10, .14, IRON, STEEL);
      s.box(-.62, 1.2, hz - 1.5, .62, 2.24, hz - .5, IRON);
      for (int i = 0; i < 4; i++) {
         double x = -.46 + i * .31;
         s.box(x - .14, 1.72, hz - 1.72, x + .14, 2.3, hz - 1.3, STEEL);
         s.box(x - .13, 1.22, hz - 1.66, x + .13, 1.7, hz - 1.36, DARK);
      }
      s.box(-.78, 1.4, hz - 1.45, -.58, 1.72, hz - .7, STEEL);
   }

   private static void stone(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("rock", "root", v(0, .9, 0));
      for (int i = 0; i < 5; i++) {
         double a = i * 1.3, b = i * .9;
         s.shard(v(-Math.cos(a) * .7, .9 - Math.sin(b) * .6, -Math.sin(a) * .7), v(Math.cos(a) * 1.0, .9 + Math.sin(b) * .8, Math.sin(a) * 1.0), 1.25, ROCK);
      }
      for (int i = 0; i < 6; i++) {
         double a = i * 1.05;
         s.box(Math.cos(a) * .8 - .1, .5 + .15 * i - .1, Math.sin(a) * .8 - .1, Math.cos(a) * .8 + .1, .6 + .15 * i, Math.sin(a) * .8 + .1, COAL);
      }
      s.bone("bits", "root", v(0, 0, 0));
      for (int i = 0; i < 9; i++) {
         double a = i * 2.4, r = .6 + .2 * i;
         s.shard(v(Math.cos(a) * r, -.1, Math.sin(a) * r), v(Math.cos(a) * r * 1.2, .5 - .03 * i, Math.sin(a) * r * 1.2), .5 - .03 * i, ROCK);
      }
   }

   /** A table for two: chairs to the east and west of it. Bones "flame" and "steam". */
   private static void supper(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("table", "root", v(0, 0, 0));
      for (int i = 0; i < 4; i++) {
         s.box(-.75 + i * .38, .78, -.5, -.39 + i * .38, .86, .5, i % 2 == 0 ? WOOD : WOODD);
      }
      s.bar(v(-.3, .88, 0), v(.3, .88, 0), v(0, 0, 1), 1.12, .02, PALE);
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(0, .87, d * .55), v(0, .55, d * .58), v(1, 0, 0), .6, .02, PALE);
         s.limb(v(d * .62, 0, -.38), v(d * .62, .8, .38), .09, WOODD);
         s.limb(v(d * .62, 0, .38), v(d * .62, .8, -.38), .09, WOODD);
         // a plate, a cup, a chair pushed back a little on one side
         s.disc(v(d * .45, .9, 0), v(0, 1, 0), .19, .03, 6, STEEL);
         s.disc(v(d * .45, .925, 0), v(0, 1, 0), .11, .04, 5, d > 0 ? CLAY : IRON);
         GateC1Shapes.tube(s, v(d * .34, .89, .3), v(0, 1, 0), new double[][] {{0, .06}, {.14, .07}}, 6, .02, GILT);
         double x = d * (d > 0 ? 1.05 : 1.3);
         s.box(x - .24, .44, -.24, x + .24, .5, .24, WOOD);
         for (int a = -1; a <= 1; a += 2) {
            for (int b = -1; b <= 1; b += 2) {
               s.limb(v(x + a * .2, 0, b * .2), v(x + a * .2, b != 9 && a == d ? 1.15 : .46, b * .2), .06, WOODD);
            }
         }
         s.box(x + d * .17, .82, -.24, x + d * .23, 1.1, .24, WOOD);
      }
      s.limb(v(0, .88, 0), v(0, 1.12, 0), .07, PALE);
      s.disc(v(0, .9, 0), v(0, 1, 0), .1, .03, 5, GILT);
      s.bone("flame", "table", v(0, 1.13, 0));
      s.shard(v(0, 1.13, 0), v(0, 1.3, 0), .06, FLAME);
      s.bone("steam", "table", v(.45, .95, 0));
      for (int i = 0; i < 3; i++) {
         s.box(.45 + .05 * Math.sin(i * 2) - .015, 1.0 + i * .1, -.015, .45 + .05 * Math.sin(i * 2) + .015, 1.07 + i * .1, .015, PALE);
      }
   }

   /** What a hold defends: the colours of a town, on a cart. Bones cloth0 to cloth7. */
   private static void standard(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("cart", "root", v(0, 0, 0));
      s.box(-.9, .5, -1.1, .9, .66, 1.1, WOOD);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * .9 - .05, .6, -1.1, d * .9 + .05, 1.0, 1.1, WOODD);
         s.ring(v(d * 1.05, .5, 0), v(1, 0, 0), .46, .1, .14, 12, WOODD, 0);
         for (int i = 0; i < 3; i++) {
            double a = Math.PI * i / 3;
            s.limb(v(d * 1.05, .5 - Math.cos(a) * .44, -Math.sin(a) * .44), v(d * 1.05, .5 + Math.cos(a) * .44, Math.sin(a) * .44), .07, WOOD);
         }
         s.limb(v(d * .7, .66, .8), v(0, 2.2, 0), .1, WOODD);
         s.limb(v(d * .7, .66, -.8), v(0, 2.2, 0), .1, WOODD);
      }
      s.limb(v(0, .5, 0), v(0, 6.6, 0), .17, WOOD);
      s.limb(v(-1.5, 6.2, .05), v(1.5, 6.2, .05), .11, GILT);
      s.shard(v(0, 6.5, 0), v(0, 7.3, 0), .24, GILT);
      for (int i = 0; i < 8; i++) {
         double x = -1.31 + i * .375;
         s.bone("cloth" + i, "root", v(x, 6.15, .08));
         double len = 3.3 - (i % 2 == 0 ? 0 : .5) - .3 * hash(i, 1, 1);
         s.box(x - .19, 6.15 - len, .06 + .02 * (i & 1), x + .19, 6.15, .1 + .02 * (i & 1), i == 0 || i == 7 ? GILT : BLUE);
         // a gate with nothing in it
         if (i == 2 || i == 5) {
            s.box(x - .14, 4.0, .1, x + .14, 5.3, .15, PALE);
         } else if (i == 3 || i == 4) {
            s.box(x - .2, 5.0, .1, x + .2, 5.3, .15, PALE);
         }
      }
   }

   /** The great host: fires without number, far off below. Bones h0 to h5 go out one after another. */
   private static void host(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 6; i++) {
         s.bone("h" + i, "root", v(0, 0, 0));
      }
      for (int i = 0; i < 230; i++) {
         s.bone("h" + (int)(6 * hash(i, 9, 1)), "root", v(0, 0, 0));
         double z = -30 + 70 * hash(i, 2, 1), x = (hash(i, 1, 1) - .5) * (150 + z), y = -5 + (z + 30) * .1 + 2 * hash(i, 3, 1), r = .16 + .24 * hash(i, 4, 1);
         s.box(x - r, y, z - r, x + r, y + r * 2.4, z + r, i % 3 == 0 ? FARD : FAR);
      }
   }

   private static void fire(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("logs", "root", v(0, 0, 0));
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6 + .2;
         s.limb(v(Math.cos(a) * .8, .08, Math.sin(a) * .8), v(-Math.cos(a) * .1, .62 + .08 * (i % 2), -Math.sin(a) * .1), .2, i % 2 == 0 ? WOODD : WOOD);
      }
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9;
         s.shard(v(Math.cos(a) * 1.05, -.05, Math.sin(a) * 1.05), v(Math.cos(a) * 1.1, .3, Math.sin(a) * 1.1), .34, ROCK);
      }
      s.bone("coals", "root", v(0, 0, 0));
      s.disc(v(0, .1, 0), v(0, 1, 0), .6, .14, 6, COAL);
      for (int i = 0; i < 5; i++) {
         double a = i * 2.4, r = i == 0 ? 0 : .28;
         s.bone("f" + i, "root", v(Math.cos(a) * r, .25, Math.sin(a) * r));
         s.shard(v(Math.cos(a) * r, .25, Math.sin(a) * r), v(Math.cos(a) * r * 1.3, i == 0 ? 2.0 : 1.2 + .3 * hash(i, 1, 1), Math.sin(a) * r * 1.3), i == 0 ? .5 : .32, i % 2 == 0 ? FLAME : FLAME2);
      }
   }

   /** Blue cloth down a wall, its back to the north: strips s0 to s5, each of two halves. */
   private static void flag(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("pole", "root", v(0, 0, 0));
      s.limb(v(-1.5, 0, .25), v(1.5, 0, .25), .13, WOODD);
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(d * 1.2, 0, .25), v(d * 1.2, .1, -.3), .1, IRON);
         s.disc(v(d * 1.55, 0, .25), v(1, 0, 0), .13, .12, 6, GILT);
      }
      for (int i = 0; i < 6; i++) {
         double x = -1.13 + i * .45, z = .27 + .05 * (i & 1), low = -5.6 - (i == 2 || i == 3 ? .8 : 0) - .3 * hash(i, 1, 3);
         s.bone("s" + i, "root", v(x, 0, .25));
         Mat m = i == 0 || i == 5 ? BLUED : BLUE;
         s.box(x - .23, -2.9, z - .025, x + .23, .02, z + .025, m);
         if (i == 1 || i == 4) {
            s.box(x - .16, -2.7, z + .02, x + .16, -1.2, z + .05, PALE);
         } else if (i == 2 || i == 3) {
            s.box(x - .24, -1.55, z + .02, x + .24, -1.2, z + .05, PALE);
         }
         s.bone("t" + i, "s" + i, v(x, -2.9, z));
         s.box(x - .23, low, z - .025, x + .23, -2.88, z + .025, m);
         s.box(x - .23, low, z + .01, x + .23, low + .22, z + .04, GILT);
      }
   }

   /** A red rag on a pole: what the other half is given. */
   private static void pennon(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("pole", "root", v(0, 0, 0));
      s.limb(v(0, -.2, 0), v(.1, 7, 0), .16, WOOD);
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * 2 * i / 3;
         s.limb(v(Math.cos(a) * .7, 0, Math.sin(a) * .7), v(0, 1.3, 0), .1, WOODD);
      }
      String last = "root";
      for (int i = 0; i < 6; i++) {
         double x = .15 + i * .5, h = 1.0 - i * .1;
         s.bone("s" + i, last, v(x, 6.3, 0));
         s.box(x, 6.3 - h, -.03, x + .52, 6.3 + h * .5, .03, i % 2 == 0 ? RED : REDD);
         last = "s" + i;
      }
   }

   /** A great sling, its front to the south (+z). Bones arm, box (the weight), bag. */
   private static void sling(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("frame", "root", v(0, 0, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 1.2 - .2, 0, -3, d * 1.2 + .2, .4, 3, WOODD);
         s.limb(v(d * 1.2, .3, -2.2), v(d * .95, 6, 0), .32, WOOD);
         s.limb(v(d * 1.2, .3, 2.2), v(d * .95, 6, 0), .32, WOOD);
         s.limb(v(d * 1.15, 2.6, -1.3), v(d * 1.15, 2.6, 1.3), .2, WOODD);
         s.disc(v(d * 1.0, 6, 0), v(1, 0, 0), .4, .4, 8, IRON);
      }
      for (double z : new double[] {-2.6, 0, 2.6}) {
         s.box(-1.2, .05, z - .16, 1.2, .35, z + .16, WOOD);
      }
      s.limb(v(-1.2, 6, 0), v(1.2, 6, 0), .24, IRON);
      s.bone("arm", "root", v(0, 6, 0));
      s.limb(v(0, 6, 2.2), v(0, 6, -6.4), .36, WOOD);
      s.limb(v(0, 6.02, 2.4), v(0, 6.02, -1.5), .52, WOODD);
      for (double z : new double[] {1.6, -1, -2.8, -4.6}) {
         s.ring(v(0, 6, z), v(0, 0, 1), .3, .07, .3, 8, ROPE, 0);
      }
      s.bone("box", "arm", v(0, 6, 2.1));
      s.limb(v(-.4, 6, 2.1), v(-.4, 4.9, 2.1), .12, IRON);
      s.limb(v(.4, 6, 2.1), v(.4, 4.9, 2.1), .12, IRON);
      s.box(-.72, 3.3, 1.35, .72, 4.9, 2.85, WOODD);
      for (double y : new double[] {3.5, 4.6}) {
         s.box(-.76, y, 1.31, .76, y + .16, 2.89, IRON);
      }
      s.box(-.6, 4.8, 1.5, .6, 5.1, 2.7, ROCK);
      s.bone("bag", "arm", v(0, 6, -6.4));
      s.tube(v(.05, 6, -6.4), v(.35, 3.6, -5.4), .1, .07, ROPE);
      s.tube(v(-.05, 6, -6.4), v(-.35, 3.6, -5.4), .1, .07, ROPE);
      s.shard(v(-.4, 3.3, -5.4), v(.6, 3.7, -5.4), .8, ROCK);
      s.bar(v(-.6, 3.2, -5.4), v(.6, 3.2, -5.4), v(0, 0, 1), .9, .08, WOODD);
   }

   /** Ladders that stand against the wall's face (its foot is the shape's middle), and two that broke. */
   private static void ladders(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("all", "root", v(0, 0, 0));
      double[][] at = {{-24, 4.2, 14.2, .6}, {-16.6, 3.6, 13.8, -.5}, {24.6, 4.4, 14.1, -.4}, {17, 3.9, 14.4, .5}, {-26.5, 3.8, 9.2, 1.1}, {27, 3.6, 8.4, -1.2}};
      for (double[] p : at) {
         ladder(s, v(p[0], 0, p[1] + 1), v(p[0] + p[3], p[2], 1.4 - (p[2] > 12 ? 1.1 : -.8)), v(1, 0, 0), .52, .17, .72, WOOD, WOODD);
      }
      ladder(s, v(-13, .14, 7), v(-19.5, .2, 10.5), Sculpt.norm(v(.47, 0, .88)), .5, .16, .72, WOOD, WOODD);
      ladder(s, v(21, .14, 11), v(27, .2, 8.5), Sculpt.norm(v(.38, 0, .92)), .5, .16, .72, WOOD, WOODD);
   }
}
