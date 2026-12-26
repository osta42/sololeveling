package com.sololeveling;

import static com.sololeveling.GateC6Bodies.barrel;
import static com.sololeveling.GateC6Bodies.paper;
import static com.sololeveling.GateC6Bodies.skin;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;
import java.util.List;

/** What is carved on the mountain and is nobody: mist and far mountains, skins, rings, drums, plates. The bodies are in {@link GateC6Bodies}. */
final class GateC6Shapes {
   static final Mat MIST = mat(Sculpt.CLOTH, .10, 0, 0xcfd6d0, 0xc4ccc6, 0xdadfd8), MISTL = mat(Sculpt.CLOTH, .14, 0, 0xe6e4d8, 0xdcdccf, 0xf0ece0), MISTD = mat(Sculpt.CLOTH, .08, 0, 0xa9b8b4, 0x9eafab, 0xb4c1bc), FAR = mat(Sculpt.ROCK, 0, 0, 0x5f7a78, 0x567070, 0x6a8582), FARG = mat(Sculpt.ROCK, 0, 0, 0x5c8068, 0x52745e, 0x688c72), FARD = mat(Sculpt.ROCK, 0, 0, 0x4a6262, 0x425858, 0x546c6b),
      CYAN = mat(Sculpt.GLOW, 2.2, 0, 0x30e4ff, 0x26d2f0), PALE = mat(Sculpt.GLOW, 2.8, 0, 0xe4fcff), DEEPC = mat(Sculpt.GLOW, 1.2, 0, 0x1488b8), GOLD = mat(Sculpt.GLOW, 2.2, 0, 0xffcc66, 0xf6bc50), GOLDW = mat(Sculpt.GLOW, 2.8, 0, 0xfff2cc), GOLDD = mat(Sculpt.GLOW, 1.2, 0, 0xc88a2c), LAMP = mat(Sculpt.GLOW, 3.4, 0, 0xffb860);
   /** Parts of a ring, of a wall, of the ring that comes over the valley. */
   static final int RING = 48, WALL = 40, ANSWER = 36;

   private GateC6Shapes() {
   }

   static final List<String> NAMES = List.of("hall", "ring", "ring_gold", "wall", "answer", "skin", "tassel", "drum", "old", "rattle", "bulge", "plate", "sticks", "clapper", "cymbalist", "thudder", "drummer");

   static void carve(String name, SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      switch (name) {
         case "hall" -> hall(s);
         case "ring" -> ring(s, CYAN, PALE, DEEPC);
         case "ring_gold" -> ring(s, GOLD, GOLDW, GOLDD);
         case "wall" -> wall(s);
         case "answer" -> answer(s);
         case "skin" -> house(s);
         case "tassel" -> tassel(s);
         case "drum" -> drum(s);
         case "old" -> old(s);
         case "rattle" -> rattle(s);
         case "bulge" -> bulge(s);
         case "plate" -> {
            s.bone("plate", "root", v(0, 0, 0));
            GateC6Bodies.cymbal(s, v(0, 0, 0), v(0, 1, 0), 10);
            s.ring(v(0, 0, 0), v(0, 1, 0), 11, .7, .7, 20, CYAN, 0);
         }
         case "sticks" -> sticks(s);
         default -> GateC6Bodies.carve(name, s);
      }
   }

   // ---------------------------------------------------------------- far off

   /** A heap of mist, as clouds are here: flat, one on another, never slanting. */
   private static void mist(SculptProps s, double x, double y, double z, double r, int seed, Mat m) {
      for (int k = 0; k < 4; k++) {
         double w = r * (k == 0 ? 1 : .34 + .34 * hash(seed, k, 71)), l = r * (k == 0 ? .7 : .3 + .3 * hash(seed, k, 76)), px = x + (k == 0 ? 0 : (hash(seed, k, 77) - .5) * r * 1.5), pz = z + (k == 0 ? 0 : (hash(seed, k, 78) - .5) * r * 1.1), h = r * (.10 + .08 * hash(seed, k, 79));
         double low = y + (k == 0 ? 0 : k == 3 ? -h : r * .1);
         s.box(px - w, low, pz - l, px + w, low + h * 1.6, pz + l, m);
      }
   }

   /** Ridges, not cones: tall narrow blocks of rock leaning on each other, green on what is flat. */
   private static void mountain(SculptProps s, double x, double y, double z, double h, double wide, int seed, double thick) {
      int n = 64;
      for (int i = 0; i < n; i++) {
         double q = 2.39996 * i + seed, t = Math.sqrt(i / (double)n), rr = wide * t, px = Math.cos(q) * rr, pz = Math.sin(q) * rr * thick;
         double ridge = 1 - .55 * Math.abs(Math.sin(q * 1.5 + seed)) * t, top = h * Math.pow(1 - t * .92, 1.25) * (.72 + .5 * hash(i, 1, seed)) * ridge + 6, b = wide * (.10 + .07 * hash(i, 2, seed));
         if (i == 0) {
            top = h;
         }
         Mat m = hash(i, 3, seed) > .5 ? FAR : FARD;
         s.box(x + px - b, y, z + pz - b * thick, x + px + b, y + top, z + pz + b * thick, m);
         s.box(x + px - b * 1.04, y + top - 1.6, z + pz - b * 1.04 * thick, x + px + b * 1.04, y + top + .8, z + pz + b * 1.04 * thick, FARG);
         s.box(x + px - b * .66, y + top, z + pz - b * .6 * thick, x + px + b * .5, y + top + 3 + 4 * hash(i, 4, seed), z + pz + b * .7 * thick, hash(i, 5, seed) > .4 ? FARG : m);
      }
   }

   private static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      double mid = GateC6Place.MID;
      s.bone("far", "root", v(0, 0, 0));
      mountain(s, GateC6.FARX, -34, GateC6.FARZ - 8, 74, 56, 7, .6);
      mountain(s, -92, -34, -176, 62, 60, 8, .6);
      mountain(s, 122, -34, -178, 84, 62, 9, .6);
      mountain(s, -38, -40, -206, 92, 56, 10, .6);
      mountain(s, -168, -40, -60, 70, 60, 11, 1);
      mountain(s, 172, -40, -40, 78, 62, 12, 1);
      mountain(s, -120, -44, 120, 60, 58, 13, 1);
      mountain(s, 96, -44, 150, 66, 56, 14, 1);
      // the other drum, and its light
      double x = GateC6.FARX, y = 53, z = GateC6.FARZ;
      s.at(x, y - 14, z, 0, 16 * 14 / 17.0);
      barrel(s, 0, 17, -16, 8, 17, 22, GateC6Bodies.LACQ, GateC6Bodies.LACQD, GateC6Bodies.IRON);
      s.bone("farskin", "root", v(0, 17, 8));
      skin(s, 0, 17, 8.6, 1, 17, 24);
      s.bone("farglow", "root", v(0, 17, 8));
      s.ring(v(0, 17, 10), v(0, 0, 1), 13.6, 1.5, .8, 30, GOLD, 0);
      s.disc(v(0, 17, 10), v(0, 0, 1), 4, .8, 7, GOLD);
      s.bone("farframe", "root", v(0, 0, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(d * 21, -3, 4), v(d * 21, 41, 4), 2.6, GateC6Bodies.WOODD);
         s.limb(v(d * 21, -3, -12), v(d * 21, 41, -12), 2.6, GateC6Bodies.WOODD);
         s.limb(v(d * 21, 4, 4), v(d * 11, 1, 2), 2.2, GateC6Bodies.WOODD);
      }
      s.limb(v(-26, 41, -4), v(26, 41, -4), 3, GateC6Bodies.WOOD);
      for (int d = -1; d <= 1; d += 2) {
         for (int i = 0; i < 9; i++) {
            double q = -26.6 + i * 6.65, up = Math.pow(Math.abs(i - 4) / 4.0, 3) * 4;
            s.bar(v(q, 50, -4), v(q, 41 + up, -4 + d * 19), v(1, 0, 0), 6.7, 1.6, FARD);
         }
      }
      s.box(-26, -5, -18, 26, -2, 16, FARD);
      s.bone("lamp", "root", v(27, 8, 6));
      s.box(25, 4, 4, 29, 11, 8, LAMP);
      s.box(24, 11, 3, 30, 12.6, 9, FARD);
      s.at(0, 0, 0, 0, 16);
      // the sea of mist, in three layers that drift against each other
      for (int layer = 0; layer < 3; layer++) {
         s.bone("mist" + layer, "root", v(0, 0, mid));
         int n = 150;
         for (int i = 0; i < n; i++) {
            double t = Math.pow(hash(i, layer, 72), 1.4), a = 2.39996 * i + layer, r = 66 + layer * 14 + 90 * t, size = 6 + 7 * hash(i, layer, 73) + 8 * t;
            double px = Math.sin(a) * r, pz = mid + Math.cos(a) * r * (Math.cos(a) > 0 ? 1.28 : .72);
            if (Math.abs(px) < 58 + size && pz > -52 - size && pz < 54 + size) {
               continue;
            }
            mist(s, px, -15 + layer * 3.4 + 4 * hash(i, layer, 74) - 6 * t, pz, size, i + layer * 200, t < .3 && layer == 2 ? MISTL : layer == 0 ? MISTD : MIST);
         }
      }
      // the summit's lacing, and folded paper round it
      s.bone("lacing", "root", v(0, 0, 0));
      int n = 54;
      for (int i = 0; i < n; i++) {
         double a = Math.PI * 2 * i / n, b = Math.PI * 2 * (i + .5) / n, c = Math.PI * 2 * (i + 1) / n, r = 21.3;
         s.limb(v(Math.sin(a) * r, 13.1, mid + Math.cos(a) * r), v(Math.sin(b) * r, 9.4, mid + Math.cos(b) * r), .22, GateC6Bodies.ROPE);
         s.limb(v(Math.sin(b) * r, 9.4, mid + Math.cos(b) * r), v(Math.sin(c) * r, 13.1, mid + Math.cos(c) * r), .22, GateC6Bodies.ROPE);
         s.bar(v(Math.sin(a) * r, 13.3, mid + Math.cos(a) * r), v(Math.sin(c) * r, 13.3, mid + Math.cos(c) * r), v(0, 1, 0), .5, .5, GateC6Bodies.IRON);
      }
   }

   // ---------------------------------------------------------------- what runs over the ground

   /** Each part one block wide at its own middle; its art puts them round and makes them as wide as they must be. */
   private static void ring(SculptProps s, Mat m, Mat pale, Mat deep) {
      for (int i = 0; i < RING; i++) {
         s.bone("s" + i, "root", v(0, 0, 0));
         s.bar(v(-8, 4, 0), v(8, 4, 0), v(0, 1, 0), 5, 1.6, m);
         s.bar(v(-8, 1.6, -3), v(8, 1.6, -3), v(0, 1, 0), 1.6, 5, deep);
         if (i % 4 == 0) {
            s.bar(v(-8, 6.6, .6), v(8, 6.6, .6), v(0, 1, 0), 1.6, 2.4, pale);
         }
      }
   }

   /** Staves of light, as high as a man and more: one sees through, but nobody jumps it. */
   private static void wall(SculptProps s) {
      for (int i = 0; i < WALL; i++) {
         s.bone("s" + i, "root", v(0, 0, 0));
         for (int k = 0; k < 2; k++) {
            s.box(-7 + k * 8, 0, -1, -4.4 + k * 8, 34 + 6 * hash(i, k, 75), 1, CYAN);
         }
         s.box(-8, 1, -1.6, 8, 4, 1.6, DEEPC);
         s.box(-8, 30, -1.6, 8, 32.6, 1.6, PALE);
         s.box(-8, 17, -1.2, 8, 18.4, 1.2, DEEPC);
      }
   }

   /** Out of the north, over everything. */
   private static void answer(SculptProps s) {
      for (int i = 0; i < ANSWER; i++) {
         s.bone("s" + i, "root", v(0, 0, 0));
         s.bar(v(-8, 0, 0), v(8, 0, 0), v(0, 1, 0), 16, 4, GOLD);
         s.bar(v(-8, 9, 0), v(8, 9, 0), v(0, 1, 0), 3, 5, GOLDW);
         s.bar(v(-8, -4, -5), v(8, -4, -5), v(0, 1, 0), 2, 9, GOLDD);
      }
   }

   private static void bulge(SculptProps s) {
      s.bone("dome", "root", v(0, 0, 0));
      for (int i = 0; i < 6; i++) {
         s.disc(v(0, 1 + i * 1.9, 0), v(0, 1, 0), 28 * Math.sqrt(1 - i / 6.3), 2.1, 12, GateC6Bodies.HIDE);
      }
      s.ring(v(0, 2.6, 0), v(0, 1, 0), 29, 2.4, 2.4, 26, CYAN, 0);
   }

   // ---------------------------------------------------------------- drums

   /** What hangs in front of a great drum's barrel: its skin. Origin at the ground under it. */
   private static void house(SculptProps s) {
      s.bone("skin", "root", v(0, 72, 0));
      skin(s, 0, 72, .6, 1, 57, 30);
      s.bone("lit", "root", v(0, 72, 0));
      s.ring(v(0, 72, 4), v(0, 0, 1), 46, 2.4, 1.2, 36, GOLD, 0);
      s.disc(v(0, 72, 4), v(0, 0, 1), 12, 1.2, 8, GOLD);
      s.bone("nails", "root", v(0, 72, 0));
      s.ring(v(0, 72, -1), v(0, 0, 1), 59, 5, 6, 30, GateC6Bodies.IRON, 0);
      // the bough that is swung against it hangs above
      s.bone("rope", "root", v(0, 142, 9));
      double[] last = null;
      for (int i = 0; i <= 14; i++) {
         double x = -76 + i * 152 / 14.0, y = 134 - 9 * Math.sin(Math.PI * i / 14) - 2 * Math.sin(Math.PI * i / 3.5);
         double[] p = v(x, y, 9);
         if (last != null) {
            s.limb(last, p, 5.4, i % 2 == 0 ? GateC6Bodies.ROPE : GateC6Bodies.HIDED);
         }
         last = p;
      }
      for (int i = 0; i < 6; i++) {
         s.bone("paper" + i, "rope", v(-62 + i * 24.8, 126, 9));
         paper(s, -62 + i * 24.8, 124, 10, 26, 8, i % 3 == 0 ? GateC6Bodies.PAPERR : GateC6Bodies.PAPER);
      }
   }

   /** Ropes at its sides; one may strike here too. */
   private static void tassel(SculptProps s) {
      s.bone("cord", "root", v(0, 22, 4));
      s.limb(v(0, 24, 3), v(0, 12, 4), 2, GateC6Bodies.ROPE);
      s.disc(v(0, 11, 4), v(0, 1, 0), 2.6, 3, 5, GateC6Bodies.LACQ);
      for (int i = 0; i < 5; i++) {
         s.limb(v(-1.6 + i * .8, 10, 4), v(-2.4 + i * 1.2, 2, 4), 1, i % 2 == 0 ? GateC6Bodies.PAPERR : GateC6Bodies.ROPE);
      }
   }

   /** One of the four round his ground: on crossed legs, its skin turned to the middle. */
   private static void drum(SculptProps s) {
      s.bone("drum", "root", v(0, 26, 0));
      barrel(s, 0, 27, -12, 12, 16, 16, GateC6Bodies.LACQ, GateC6Bodies.LACQD, GateC6Bodies.IRON);
      skin(s, 0, 27, -12.6, -1, 16, 14);
      s.bone("skin", "drum", v(0, 27, 12));
      skin(s, 0, 27, 12.6, 1, 16, 18);
      s.bone("lit", "drum", v(0, 27, 12));
      s.ring(v(0, 27, 13.8), v(0, 0, 1), 12.8, 1, .7, 24, GOLD, 0);
      s.disc(v(0, 27, 13.8), v(0, 0, 1), 3.6, .7, 6, GOLD);
      s.bone("legs", "root", v(0, 0, 0));
      for (int d = -1; d <= 1; d += 2) {
         for (int k = -1; k <= 1; k += 2) {
            s.limb(v(d * 17, 0, k * 11), v(-d * 6, 17, k * 9), 3.4, GateC6Bodies.WOODD);
         }
         s.limb(v(d * 14, 3, -12), v(d * 14, 3, 12), 2.6, GateC6Bodies.WOOD);
         paper(s, d * 13, 44, 13, 14, 4, GateC6Bodies.PAPER);
      }
   }

   /** The oldest of them. Its skin tears further the worse it stands. */
   private static void old(SculptProps s) {
      Mat a = mat(Sculpt.PLANK, 0, .1, 0x7a4a34, 0x6c402c, 0x88563c), b = mat(Sculpt.PLANK, 0, .1, 0x4c3024, 0x42281e);
      s.bone("foot", "root", v(0, 0, 0));
      s.disc(v(0, 2, 0), v(0, 1, 0), 22, 4, 9, mat(Sculpt.ROCK, 0, .05, 0x74756e, 0x686a63, 0x7e8a70));
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(d * 17, 4, 0), v(d * 17, 40, 0), 4, b);
         s.limb(v(d * 17, 5, -12), v(d * 17, 5, 12), 4, b);
         s.limb(v(d * 17, 14, 0), v(d * 13, 24, 0), 3, b);
      }
      s.limb(v(-22, 40, 0), v(22, 40, 0), 4, b);
      s.bone("drum", "root", v(0, 40, 0));
      s.limb(v(-9, 40, 0), v(-9, 33, 0), 2, GateC6Bodies.ROPE);
      s.limb(v(9, 40, 0), v(9, 33, 0), 2, GateC6Bodies.ROPE);
      barrel(s, 0, 22, -9, 9, 13, 14, a, b, GateC6Bodies.BRASS);
      skin(s, 0, 22, -9.6, -1, 13, 12);
      s.bone("skin", "drum", v(0, 22, 9));
      skin(s, 0, 22, 9.6, 1, 13, 16);
      s.bone("lit", "drum", v(0, 22, 9));
      s.ring(v(0, 22, 10.9), v(0, 0, 1), 10.4, 1, .7, 20, GOLD, 0);
      s.disc(v(0, 22, 10.9), v(0, 0, 1), 3, .7, 6, GOLD);
      // four tears, each worse than the last
      double[][][] lines = {{{-9, 29}, {-4, 26}, {-1, 27}}, {{9, 14}, {5, 18}, {3, 17}, {1, 21}}, {{-10, 16}, {-5, 17}, {-3, 21}, {1, 20}}, {{2, 33}, {3, 27}, {0, 24}, {4, 20}, {2, 12}}};
      for (int i = 0; i < 4; i++) {
         s.bone("tear" + i, "drum", v(0, 22, 9));
         for (int k = 0; k + 1 < lines[i].length; k++) {
            s.bar(v(lines[i][k][0], lines[i][k][1], 11.2), v(lines[i][k + 1][0], lines[i][k + 1][1], 11.2), v(0, 0, 1), .8, .9 + i * .25, GateC6Bodies.VOID);
         }
      }
      for (int i = 0; i < 4; i++) {
         s.bone("paper" + i, "root", v(-15 + i * 10, 39, 2));
         paper(s, -15 + i * 10, 39, 3, 9, 3, i % 2 == 0 ? GateC6Bodies.PAPER : GateC6Bodies.PAPERR);
      }
   }

   private static void rattle(SculptProps s) {
      s.bone("toy", "root", v(0, 1, 0));
      s.limb(v(0, 1, -9), v(0, 1, 1), 1, GateC6Bodies.PALEW);
      s.disc(v(0, 1.8, 4), v(0, 1, 0), 3.6, 2.4, 6, GateC6Bodies.LACQ);
      s.disc(v(0, 3.1, 4), v(0, 1, 0), 3.2, .4, 6, GateC6Bodies.HIDE);
      s.ring(v(0, 3.3, 4), v(0, 1, 0), 1.9, .5, .2, 10, GateC6Bodies.INK, .2);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("bead" + d, "toy", v(d * 3.4, 1.8, 4));
         s.limb(v(d * 3.4, 1.8, 4), v(d * 7, .8, 5), .4, GateC6Bodies.ROPE);
         s.disc(v(d * 7.4, .9, 5.2), v(0, 1, 0), 1, 1.6, 4, GOLD);
      }
   }

   private static void sticks(SculptProps s) {
      for (int d = -1; d <= 1; d += 2) {
         s.bone("stick" + d, "root", v(d * 22, 8, 0));
         s.limb(v(d * 18, 8, -20), v(d * 26, 8, 26), 3.6, GateC6Bodies.WOOD);
         double[] a = v(d * 26 - 10, 8, 28), b = v(d * 26 + 10, 8, 24);
         s.limb(Sculpt.mix(a, b, .1), Sculpt.mix(a, b, .9), 12, GateC6Bodies.ROPE);
         s.disc(a, v(1, 0, -.2), 6.8, 2.4, 6, GateC6Bodies.LACQ);
         s.disc(b, v(1, 0, -.2), 6.8, 2.4, 6, GateC6Bodies.LACQ);
      }
      // the cloth he wore round his ears
      double[] last = null;
      for (int i = 0; i <= 9; i++) {
         double[] p = v(-12 + i * 2.7, .7, 4 + 5 * Math.sin(i * 1.1));
         if (last != null) {
            s.bar(last, p, v(0, 0, 1), 3.4, .6, i % 3 == 0 ? GateC6Bodies.HIDE : GateC6Bodies.LINEN);
         }
         last = p;
      }
   }
}
