package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.sub;
import static com.sololeveling.Sculpt.v;

/** What blocks cannot show in gate a6: needles as tall as towers and the thread between them, the maze beyond the maze, stones, ball and thread. In blocks; whoever walks is in {@link GateA6Bodies}. */
final class GateA6Shapes {
   static final Sculpt.Mat LEAF = mat(Sculpt.CLOTH, .03, .05, 0x2c4a33, 0x26422d, 0x35553a), LEAFL = mat(Sculpt.CLOTH, .035, .05, 0x48693f, 0x3f5f39, 0x527547), LEAFD = mat(Sculpt.CLOTH, .02, .05, 0x1f3627, 0x1a2f22, 0x263f2e), GRASSM = mat(Sculpt.CLOTH, .03, 0, 0x5b7348, 0x536a42, 0x647d50),
      STONE = mat(Sculpt.ROCK, 0, .1, 0xa9a69a, 0x9b988c, 0xb6b3a7), STONED = mat(Sculpt.ROCK, 0, .1, 0x7f7c72, 0x757268), MOSSM = mat(Sculpt.CLOTH, .01, 0, 0x5f7a3e, 0x546d37), RED = mat(Sculpt.GLOW, 2.2, 0, 0xe0182c), HANG = mat(Sculpt.GLOW, 3.0, 0, 0xff3848), REDC = mat(Sculpt.CLOTH, .25, .1, 0xc41a2a, 0xa81424, 0xd82838),
      NEEDLE = mat(Sculpt.METAL, .04, 1, 0xc9ced2, 0xb8bec4, 0xdadee2), NEEDLED = mat(Sculpt.METAL, 0, .5, 0x8a7c70, 0x7a6c60, 0x968a7e), WOODL = mat(Sculpt.PLANK, .01, .3, 0xd0b98c, 0xc0a97e, 0xdcc69a), WOODD = mat(Sculpt.PLANK, 0, .2, 0x7a5a38, 0x6c4f30, 0x876542),
      BUTTONW = mat(Sculpt.PLANK, .01, .5, 0xc8b490, 0xbca884, 0xd2c09c), BUTTONG = mat(Sculpt.ROCK, .01, .6, 0x5e6e74, 0x54646a, 0x68787e), LINEN = mat(Sculpt.CLOTH, .03, .05, 0xd8d0bc, 0xcac2ae, 0xe2dac8), LINEND = mat(Sculpt.CLOTH, .02, .05, 0x8f9a94, 0x848f89, 0x9aa59f), PEGM = mat(Sculpt.PLANK, 0, .1, 0x9a7c54, 0x8a6e4a), DARKM = mat(Sculpt.ROCK, 0, .2, 0x0c0a0c), HOTM = mat(Sculpt.GLOW, 3.0, 0, 0xffd040);
   /** Hedges out there: in how many groups they sink, from near to far. */
   static final int FAR = 8;

   private GateA6Shapes() {
   }

   static void shape(String name, SculptProps s) {
      switch (name) {
         case "hall" -> hall(s);
         case "way" -> {
            s.blocksAt(0, 0, 0, 0);
            for (int i = 0; i < GateA6Thread.CELLS; i++) {
               s.bone("s" + i, "root", v(0, 0, 0));
               strand(s, 10, 7, .24, .17, .5, i);
            }
         }
         case "strand" -> {
            s.blocksAt(0, 0, 0, 0);
            for (int i = 0; i < GateA6Thread.PIECE; i++) {
               s.bone("k" + i, "root", v(0, 0, 0));
               strand(s, GateA6Thread.STEP, 3, .3, .2, .1, i);
            }
         }
         case "ball" -> ball(s);
         case "stone" -> stone(s);
         case "line" -> {
            s.blocksAt(0, 0, 0, 0);
            s.bone("line", "root", v(0, 0, 0));
            s.limb(v(0, .09, 0), v(0, .09, 1), .17, RED);
         }
         case "straight" -> {
            s.blocksAt(0, 0, 0, 0);
            s.bone("line", "root", v(0, 0, 0));
            s.limb(v(0, .1, 0), v(0, .1, 1), .2, RED);
         }
         case "root" -> root(s);
         case "ground" -> ground(s);
         case "toy" -> toy(s);
         case "wheel" -> {
            s.at(0, 0, 0, 0, 1);
            s.bone("wheel", "root", v(0, 5, 0));
            wheel(s, v(0, 5, 0), 5);
         }
         default -> GateA6Bodies.carve(name, s);
      }
   }

   /** Thread that lies on the ground from here to +z, never quite straight, its ends where they should be. */
   private static void strand(SculptProps s, double l, int parts, double thick, double y, double sway, int seed) {
      double[] last = v(0, y, 0);
      for (int k = 1; k <= parts; k++) {
         double t = k / (double)parts;
         double[] p = v(sway * Math.sin(Math.PI * t) * Math.sin(Math.PI * 2 * t + seed * 2), y, l * t);
         double[] d = norm(sub(p, last));
         s.limb(last, v(p[0] + d[0] * .06, p[1], p[2] + d[2] * .06), thick, RED);
         last = p;
      }
   }

   private static void ball(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("ball", "root", v(0, 11, 0));
      s.disc(v(0, 11, 0), v(0, 1, 0), 6.6, 7, 6, REDC);
      s.disc(v(0, 11, 0), v(1, 0, 0), 6.6, 7, 6, REDC);
      for (int i = 0; i < 9; i++) {
         double a = i * 2.4, e = Math.acos(1 - 2 * (i + .5) / 9);
         s.ring(v(0, 11, 0), v(Math.sin(e) * Math.cos(a), Math.cos(e), Math.sin(e) * Math.sin(a)), 7.4, 1.2, 1.4, 14, i % 3 == 0 ? REDC : RED, 0);
      }
      s.bone("end", "ball", v(6, 7, 3));
      s.tube(v(6, 7, 3), v(16, 1, 9), 1.4, 1.3, RED);
      s.bone("mark", "root", v(0, 0, 0));
      s.ring(v(0, .7, 0), v(0, 1, 0), 18, 1, .7, 24, HOTM, .3);
   }

   /** A standing stone, taller than a man on a man, a turn of thread worn into it; and what is left when he has met it. */
   private static void stone(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("stone", "root", v(0, 0, 0));
      s.bar(v(0, -6, 0), v(4, 88, 2), v(1, 0, 0), 32, 21, STONE);
      s.bar(v(0, -6, 3), v(3, 72, 5), v(1, 0, 0), 25, 22, STONE);
      s.bar(v(-2, -6, -2), v(1, 60, -3), v(1, 0, .2), 34, 17, STONED);
      s.bar(v(4, 80, 2), v(5, 97, 1), v(1, 0, 0), 20, 15, STONE);
      s.ring(v(1.6, 38, 1.5), v(.06, 1, 0), 18.6, 2, 3.4, 14, REDC, 0);
      s.ring(v(1.8, 42, 1.5), v(-.05, 1, .04), 18.4, 1.6, 2.6, 14, REDC, 0);
      for (int i = 0; i < 9; i++) {
         double a = i * 2.4;
         s.disc(v(Math.cos(a) * 15, 2 + 3 * hash(i, 1, 3), Math.sin(a) * 11), v(.2 * Math.cos(a), 1, 0), 5 + 3 * hash(i, 2, 3), 3, 4, MOSSM);
      }
      for (int i = 0; i < 9; i++) {
         double a = i * 2.4, r = 9 + 17 * hash(i, 1, 9), h = 6 + 8 * hash(i, 2, 9);
         s.bone("r" + i, "root", v(Math.cos(a) * r, h * .4, Math.sin(a) * r));
         s.bar(v(Math.cos(a) * r - h * .5, h * .4, Math.sin(a) * r), v(Math.cos(a) * r + h * .7, h * .55, Math.sin(a) * r + 3), v(0, .3, 1), h * 1.1, h * .8, i % 3 == 0 ? STONED : STONE);
      }
   }

   private static void root(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("stake", "root", v(0, 0, 0));
      for (int i = 0; i < 5; i++) {
         double a = i * 2.4, r = i == 0 ? 0 : 8 + 5 * hash(i, 1, 5), h = i == 0 ? 42 : 20 + 14 * hash(i, 2, 5);
         s.shard(v(Math.cos(a) * r * .5, -6, Math.sin(a) * r * .5), v(Math.cos(a) * r, h, Math.sin(a) * r), i == 0 ? 7 : 4.6, i % 2 == 0 ? WOODD : LEAFL);
         s.shard(v(Math.cos(a) * r, h * .4, Math.sin(a) * r), v(Math.cos(a) * r + 7, h * .7, Math.sin(a) * r + 3), 4, LEAFL);
      }
      // a low hedge of bent withies, across
      s.bone("withy", "root", v(0, 0, 0));
      for (int i = -3; i <= 3; i++) {
         s.limb(v(0, -4, i * 5), v(2 * (i % 2), 22 + 4 * hash(i + 9, 1, 6), i * 5.4), 1.9, WOODD);
         s.shard(v(0, 14, i * 5), v(4 - 8 * hash(i + 9, 3, 6), 27, i * 5 + 4), 5, i % 2 == 0 ? LEAF : LEAFL);
      }
      for (int k = 0; k < 3; k++) {
         s.tube(v(1.6, 5 + k * 6, -17), v(-1.6, 7 + k * 6, 17), -1.4, 1.9, k == 1 ? LEAFL : WOODD);
      }
      s.bone("bobbin", "root", v(0, 10, 0));
      s.limb(v(0, 2, 0), v(0, 20, 0), 7, LINEN);
      for (int k = 0; k < 6; k++) {
         s.ring(v(0, 5.4 + k * 2.2, 0), norm(v(.06, 1, .03 * k)), 5.4, 1.4, 1.9, 9, k % 2 == 0 ? LINEN : LINEND, 0);
      }
      for (int k = 0; k < 2; k++) {
         s.disc(v(0, 2 + k * 18, 0), v(0, 1, 0), 9, 2.6, 8, WOODL);
      }
   }

   /** The foot of the great needle in a hold: thread wound round it, turn over turn, and where it is being cut. */
   private static void ground(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("coil", "root", v(0, 0, 0));
      for (int i = 0; i < 6; i++) {
         s.bone("c" + i, "coil", v(0, 0, 0));
         s.ring(v(0, .5 + i * .52, 0), norm(v(.05 * Math.sin(i * 2), 1, .05 * Math.cos(i * 3))), 1.75 + .12 * Math.sin(i * 1.7), .42, .5, 18, i % 2 == 0 ? RED : REDC, 0);
      }
      s.bone("mark", "root", v(0, 0, 0));
      s.ring(v(0, .06, 0), v(0, 1, 0), 3.6, .12, .06, 32, HOTM, .35);
   }

   /** A pull-along bull, knee high, three wheels and one more. Told nothing, it leans. */
   private static void toy(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("toy", "root", v(4, 3, -5));
      s.box(-3.4, 7, -7, 3.4, 13, 5, GateA6Bodies.HIDEA);
      s.box(-3.6, 9, -3, 3.6, 13.4, 1.4, GateA6Bodies.HIDEC);
      s.box(-3.55, 7.4, -7.2, .4, 11, -3.4, GateA6Bodies.HIDED);
      s.box(-2.6, 9.6, 4.6, 2.6, 14, 9, GateA6Bodies.HIDEB);
      s.box(-1.9, 9.2, 8.6, 1.9, 12, 10.6, GateA6Bodies.MUZZ);
      s.disc(v(2.8, 12.2, 7), v(1, .1, .2), 1.1, .5, 6, GateA6Bodies.BRASSB);
      s.disc(v(-2.8, 12.2, 7), v(-1, .1, .2), .9, .4, 5, DARKM);
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(d * 2, 14, 7), v(d * 5, 14.6, 7), 1.2, WOODL);
         s.shard(v(d * 4.8, 14.4, 7), v(d * 6, 18, 8), 1.3, WOODL);
         s.limb(v(d * 3.6, 9.4, -1.4), v(d * 3.62, 11.6, -1.4), .6, REDC);
         for (int f = 0; f < 2; f++) {
            s.box(d * 2.2 - 1.2, 2.4, f == 0 ? 2 : -6, d * 2.2 + 1.2, 8, f == 0 ? 4.4 : -3.6, f == 0 ? GateA6Bodies.HIDEB : GateA6Bodies.HIDEA);
         }
      }
      s.limb(v(-5, 3, 3.2), v(5, 3, 3.2), .8, WOODD);
      s.limb(v(-5, 3, -4.8), v(5, 3, -4.8), .8, WOODD);
      wheel(s, v(4.6, 3, 3.2), 3);
      wheel(s, v(-4.6, 3, 3.2), 3);
      wheel(s, v(-4.6, 3, -4.8), 3);
      s.bone("fourth", "toy", v(4.6, 3, -4.8));
      wheel(s, v(4.6, 3, -4.8), 3);
   }

   private static void wheel(SculptProps s, double[] c, double r) {
      s.disc(c, v(1, 0, 0), r * .82, r * .3, 8, WOODL);
      s.ring(c, v(1, 0, 0), r * .92, r * .2, r * .42, 14, REDC, 0);
      s.disc(c, v(1, 0, 0), r * .24, r * .56, 5, WOODD);
   }

   // ================================================================ what stands about

   /** A sewing needle as tall as a tower, point down; gives the middle of its eye. */
   private static double[] needle(SculptProps s, double x, double z, double h, double lx, double lz) {
      double[] a = v(x, -2, z), b = v(x + lx, h, z + lz), d = norm(sub(b, a)), side = Math.abs(lx) > Math.abs(lz) ? v(0, 0, 1) : v(1, 0, 0);
      double w = h / 26;
      s.limb(a, mix(a, b, .8), .8 * w, NEEDLE);
      s.bar(a, mix(a, b, .8), v(1, 0, 1), .8 * w, .8 * w, NEEDLE);
      double[] e0 = mix(a, b, .8), e1 = mix(a, b, .97), m = mix(a, b, .885);
      for (int k = -1; k <= 1; k += 2) {
         double[] o = v(m[0] + side[0] * k * .75 * w, m[1], m[2] + side[2] * k * .75 * w);
         s.bar(e0, o, Sculpt.cross(d, side), .8 * w, .45 * w, NEEDLE);
         s.bar(o, e1, Sculpt.cross(d, side), .8 * w, .45 * w, NEEDLE);
      }
      s.disc(mix(a, b, .985), d, .62 * w, h * .05, 5, NEEDLE);
      // where it is stuck in the ground
      for (int i = 0; i < 7; i++) {
         double q = i * .9;
         s.disc(v(x + Math.cos(q) * w * .9, .1, z + Math.sin(q) * w * .9), v(Math.cos(q) * .3, 1, Math.sin(q) * .3), w * .5, .4, 4, i % 2 == 0 ? GRASSM : MOSSM);
      }
      return m;
   }

   /** Thread from eye to eye, hanging. */
   private static void hangs(SculptProps s, String bone, String parent, double[] a, double[] b, double sag, double thick) {
      s.bone(bone, parent, mix(a, b, .5));
      double[] last = a;
      int n = 14;
      for (int i = 1; i <= n; i++) {
         double t = i / (double)n;
         double[] p = mix(a, b, t);
         p[1] -= sag * 4 * t * (1 - t);
         double[] d = norm(sub(p, last));
         s.limb(last, v(p[0] + d[0] * .1, p[1] + d[1] * .1, p[2] + d[2] * .1), thick, HANG);
         last = p;
      }
   }

   /**
    * land; f0 to f7 the maze beyond, sinking from near to far; n0 the terrace's needle, n5 the great one; "a" and "b" what
    * belongs to one arrangement: an1 to an3 needles, at0 to at4 the thread overhead, and what else lies about.
    */
   private static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("land", "root", v(0, 0, 0));
      double far = 380;
      s.box(-far, -1.4, -far, far, -.04, -66.5, GRASSM);
      s.box(-far, -1.4, 57.5, far, -.04, far, GRASSM);
      s.box(-far, -1.4, -66.5, -66.5, -.04, 57.5, GRASSM);
      s.box(66.5, -1.4, -66.5, far, -.04, 57.5, GRASSM);
      beyond(s);
      s.bone("n0", "root", v(-20, 0, 70));
      double[] t0 = needle(s, -20, 70, 34, 1.5, -1);
      s.bone("n5", "root", v(0, 0, 0));
      double[] t5 = needle(s, 0, 0, 35, 0, 0);
      for (int arrangement = 0; arrangement < 2; arrangement++) {
         String on = arrangement == 0 ? "a" : "b";
         GateA6Maze maze = new GateA6Maze(arrangement);
         s.bone(on, "root", v(0, 0, 0));
         double[][] eyes = new double[5][];
         eyes[0] = t0;
         eyes[4] = t5;
         for (int part = 1; part <= 3; part++) {
            double[] p = GateA6Place.out(maze, part, GateA6Place.NEEDLE[0], GateA6Place.NEEDLE[1]);
            double x = Math.round(p[0]), z = Math.round(p[1]);
            s.bone(on + "n" + part, on, v(x, 0, z));
            eyes[part] = needle(s, x, z, 25 + part, x > 0 ? -1.4 : 1.4, .6);
         }
         for (int i = 0; i < 4; i++) {
            hangs(s, on + "t" + i, on, eyes[i], eyes[i + 1], 3 + i, .62);
         }
         // its end hangs down from the great needle, to him
         hangs(s, on + "t4", on, t5, arrangement == 0 ? v(1.4, 8, 8) : v(8, 8, 1.4), 1, .4);
         s.bone(on + "o", on, v(0, 0, 0));
         buttons(s, maze);
         skittles(s, maze);
         washing(s, maze);
         broken(s, maze);
      }
   }

   private static void beyond(SculptProps s) {
      // the maze goes on, as far as one can see
      for (int i = -17; i <= 17; i++) {
         for (int j = -17; j <= 17; j++) {
            double x = i * 14 + 5, z = j * 14 + 3, r = Math.max(Math.abs(x), Math.abs(z));
            if (Math.abs(x) < 78 && z > -78 && z < 66 || Math.abs(x) < 34 && z > 50 && z < 104 || r > 235) {
               continue;
            }
            int group = Math.min(FAR - 1, (int)((r - 66) / 22));
            s.bone("f" + Math.max(0, group), "root", v(0, 0, 0));
            double h = 6.6 + 1.2 * hash(i, j, 81);
            Sculpt.Mat m = hash(i, j, 82) > .6 ? LEAFL : hash(i, j, 82) > .3 ? LEAF : LEAFD;
            if (hash(i, j, 83) > .34) {
               s.box(x - 7, -1, z - 1.6, x + 7.1, h, z + 1.6, m);
            }
            if (hash(i, j, 84) > .34) {
               s.box(x - 1.6, -1, z - 7, x + 1.6, h - .1, z + 7.1, m);
            }
            if (hash(i, j, 85) > .86) {
               s.disc(v(x, h + 2, z), v(0, 1, 0), 2.6, 3.6, 5, LEAFL);
            }
         }
      }
      // and there are needles there too, and a thread that nobody will ever see the end of
      double[][] n = {{104, -96, 34}, {168, -150, 40}, {-116, -120, 38}, {-170, -40, 36}, {128, 30, 32}, {-120, 90, 34}};
      for (int i = 0; i < n.length; i++) {
         s.bone("f" + Math.min(FAR - 1, (int)((Math.max(Math.abs(n[i][0]), Math.abs(n[i][1])) - 66) / 22)), "root", null);
         needle(s, n[i][0], n[i][1], n[i][2], 2 - i, 1);
      }
   }

   /** Buttons as large as carts, four holes each, flowers in them; the real ones stand in the blocks. */
   private static void buttons(SculptProps s, GateA6Maze maze) {
      for (int i = 0; i < GateA6Place.BUTTONS.length; i++) {
         double[] b = GateA6Place.BUTTONS[i], p = GateA6Place.out(maze, GateA6Maze.FIRST, b[0], b[1]);
         Sculpt.Mat m = i == 1 ? BUTTONG : BUTTONW;
         double x = Math.round(p[0]), z = Math.round(p[1]);
         s.ring(v(x, .2, z), v(0, 1, 0), 2.9, .55, .42, 24, m, 0);
         s.ring(v(x, .1, z), v(0, 1, 0), 2.2, .9, .26, 20, m, 0);
         s.bar(v(x - 1.9, .1, z), v(x + 1.9, .1, z), v(0, 0, 1), .8, .24, m);
         s.bar(v(x, .11, z - 1.9), v(x, .11, z + 1.9), v(1, 0, 0), .8, .24, m);
         s.limb(v(x - 1, .3, z - 1), v(x + 1, .3, z + 1), .13, REDC);
      }
   }

   private static void skittles(SculptProps s, GateA6Maze maze) {
      for (int i = 0; i < GateA6Place.SKITTLES.length; i++) {
         double[] k = GateA6Place.SKITTLES[i], p = GateA6Place.out(maze, GateA6Maze.SECOND, k[0], k[1]);
         double x = Math.round(p[0]), z = Math.round(p[1]);
         double[][] r = {{0, .3}, {.4, .44}, {.9, .5}, {1.4, .4}, {1.8, .22}, {2.05, .2}, {2.3, .32}, {2.6, .3}, {2.8, .14}};
         for (int q = 0; q + 1 < r.length; q++) {
            s.disc(v(x, (r[q][0] + r[q + 1][0]) / 2, z), v(0, 1, 0), (r[q][1] + r[q + 1][1]) / 2, r[q + 1][0] - r[q][0] + .03, 6, q == 3 ? BUTTONG : WOODL);
         }
      }
   }

   /** Two lines of washing over the Patchwork: cloth that has hung there for a very long time. */
   private static void washing(SculptProps s, GateA6Maze maze) {
      for (int l = 0; l < 2; l++) {
         double across = l == 0 ? -7.4 : 7.4;
         double[] a = GateA6Place.out(maze, GateA6Maze.THIRD, -9, across), b = GateA6Place.out(maze, GateA6Maze.THIRD, 5, across);
         for (double[] p : new double[][]{a, b}) {
            s.limb(v(p[0], -.4, p[1]), v(p[0], 6.6, p[1]), .3, PEGM);
         }
         double dx = b[0] - a[0], dz = b[1] - a[1], len = Math.hypot(dx, dz);
         double[] d = v(dx / len, 0, dz / len);
         s.tube(v(a[0], 6.4, a[1]), v(b[0], 6.4, b[1]), .5, .08, PEGM);
         for (int i = 0; i < 5; i++) {
            double t = (i + .6) / 5.4 * len, y = 6.4 - 2 * t / len * (1 - t / len), w = 1.5 + .7 * hash(i, l, 91), h = 1.6 + 1.6 * hash(i, l, 92);
            double x = a[0] + d[0] * t, z = a[1] + d[2] * t;
            s.bar(v(x, y, z), v(x + .15 * Math.sin(i), y - h, z + .15 * Math.cos(i)), d, w, .07, i % 3 == 1 ? LINEND : i % 3 == 2 ? GateA6Bodies.HIDED : LINEN);
            for (int e = -1; e <= 1; e += 2) {
               s.box(x + d[0] * e * w * .4 - .06, y - .16, z + d[2] * e * w * .4 - .06, x + d[0] * e * w * .4 + .06, y + .2, z + d[2] * e * w * .4 + .06, PEGM);
            }
         }
      }
   }

   /** The side way's needle: broken off, rusted, no thread in it. */
   private static void broken(SculptProps s, GateA6Maze maze) {
      double[] p = GateA6Place.out(maze, GateA6Maze.SIDE, GateA6Place.NEEDLE[0], GateA6Place.NEEDLE[1]), q = GateA6Place.out(maze, GateA6Maze.SIDE, -7, -6.4), r = GateA6Place.out(maze, GateA6Maze.SIDE, 4, -6.8);
      s.limb(v(p[0], -2, p[1]), v(p[0] + .8, 9, p[1] - .5), .95, NEEDLED);
      s.shard(v(p[0] + .7, 8.4, p[1] - .45), v(p[0] + 1.1, 10.6, p[1] - .5), .8, NEEDLED);
      s.limb(v(q[0], .4, q[1]), v(r[0], .9, r[1]), .9, NEEDLED);
      s.ring(v(r[0], 1.1, r[1]), v(0, 1, .2), .9, .4, .5, 10, NEEDLED, .25);
   }
}
