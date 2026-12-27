package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;
import java.util.List;

/** What is carved in the Obsidian Flower: petals, heart and garden. Who tends it is in {@link GateB8Bodies}. */
final class GateB8Shapes {
   static final Mat OBS = mat(Sculpt.CRYSTAL, .02, .8, 0x1d1826, 0x15111d, 0x2a2338), OBSD = mat(Sculpt.CRYSTAL, 0, .7, 0x100d16, 0x0b0910, 0x18141f), OBSL = mat(Sculpt.CRYSTAL, .05, .9, 0x43385a, 0x382e4c, 0x51456c), EMB = mat(Sculpt.GLOW, 2.6, 0, 0xff8a3a), HOT = mat(Sculpt.GLOW, 3.4, 0, 0xffc05a),
      ASH = mat(Sculpt.ROCK, 0, .1, 0x4c4a4e, 0x424044, 0x57555a), BAS = mat(Sculpt.ROCK, 0, .2, 0x35343a, 0x2c2b30, 0x403f46), COP = mat(Sculpt.METAL, 0, .7, 0xb0693f, 0x9c5a34, 0xc47a4c), COPD = mat(Sculpt.METAL, 0, .5, 0x6e4128, 0x603821, 0x7d4b30), ZINC = mat(Sculpt.METAL, 0, .6, 0x8b9498, 0x7c8589, 0x9aa3a7),
      WOOD = mat(Sculpt.PLANK, 0, .1, 0x6b4e30, 0x5e4429, 0x785938), CLAY = mat(Sculpt.ROCK, 0, .1, 0xb4694a, 0xa35c3f, 0xc47856), STEM = mat(Sculpt.CLOTH, .02, 0, 0x5f8a3c, 0x527a33, 0x6d9a47), WHITE = mat(Sculpt.CLOTH, .1, 0, 0xf4f2ea, 0xe8e5da, 0xffffff), YOLK = mat(Sculpt.CLOTH, .1, 0, 0xf2c02e, 0xe2ae22, 0xffd24a), PINK = mat(Sculpt.CLOTH, .08, 0, 0xf0b6c4, 0xe6a4b4, 0xf8c8d4), GLASS = mat(Sculpt.PANE, .05, .9, 0xcfe6e2);
   static final List<String> NAMES = List.of("leaf0", "leaf1", "petal", "bud", "core", "flower", "daisy", "tree", "pruner", "waterer", "bulb", "gardener", "bee");

   private GateB8Shapes() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "leaf0" -> leaf(s, 0);
         case "leaf1" -> leaf(s, 1);
         case "petal" -> petal(s);
         case "bud" -> bud(s);
         case "core" -> core(s);
         case "flower" -> flower(s);
         case "daisy" -> daisy(s);
         case "tree" -> tree(s);
         default -> GateB8Bodies.carve(name, s);
      }
   }

   /** Along a petal: up, then out and over. {@code t} 0 to 1. */
   private static double[] spine(double t, double high, double out) {
      return v(0, high * Math.sin(t * 1.9) / Math.sin(1.5), out * Math.pow(t, 2.1));
   }

   /**
    * One great petal of the flower, 25 high, leaning out to +z. Bone leaf at its foot, tip above; splinters p0 to p6 along it, so it can
    * come to pieces.
    */
   private static void leaf(SculptProps s, int kind) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("leaf", "root", v(0, 0, 0));
      double high = kind == 0 ? 25 : 20, out = kind == 0 ? 15 : 18, wide = kind == 0 ? 9.6 : 10.8;
      int rows = 13, across = 9;
      for (int i = 0; i < rows; i++) {
         double t = i / (double)rows, u = (i + 1.18) / rows, w = wide * Math.pow(Math.sin(Math.PI * Math.min(1, .16 + .84 * t)), .72) * (t > .8 ? 1 - (t - .8) * 1.5 : 1);
         double w2 = wide * Math.pow(Math.max(0, Math.sin(Math.PI * Math.min(1, .16 + .84 * u))), .72) * (u > .8 ? 1 - (u - .8) * 1.5 : 1);
         double[] a = spine(t, high, out), b = spine(Math.min(1.04, u), high, out);
         if (i % 2 == 0) {
            s.bone("p" + i / 2, "leaf", a);
         }
         for (int k = 0; k < across; k++) {
            double q = (k - (across - 1) / 2.0) / ((across - 1) / 2.0), cup = 3.4 * q * q * (1 - .3 * t), jag = .5 * hash(i, k, kind + 3);
            // the sides stand forward towards the heart: a cupped petal
            double[] p0 = v(q * w, a[1] + jag * .4, a[2] - cup * .8 + jag * .5), p1 = v(q * w2, b[1] + jag * .4, b[2] - cup * .8 + jag * .4);
            Mat m = Math.abs(q) > .9 ? OBSL : hash(i, k, 5 + kind) > .72 ? OBSL : hash(i, k, 6 + kind) > .4 ? OBS : OBSD;
            s.bar(p0, p1, Sculpt.norm(v(1, 0, -q * .7)), 2.5 * Math.max(w, w2) / across, .5 + .5 * (1 - t), m);
            if (Math.abs(q) > .95 && i > 1 && i < rows - 1) {
               // edges like knapped glass
               s.shard(p0, v(p0[0] + q * (1.3 + hash(i, k, 8)), p0[1] + 1.3, p0[2] - .4), .9, OBSL);
            }
         }
         // the veins: still hot inside, towards the heart
         double glow = 1 - t;
         if (glow > .12) {
            s.limb(v(0, a[1], a[2] - .5), v(0, b[1], b[2] - .5), .34 * glow + .1, EMB);
            for (int k = -1; k <= 1; k += 2) {
               if (i % 2 == 0 && i < rows - 3) {
                  s.limb(v(0, a[1], a[2] - .5), v(k * w * .62, b[1] + 1.2, b[2] - 3.4 * .38 * .8 - .45), .2 * glow + .06, EMB);
               }
            }
         }
      }
      double[] tip = spine(1, high, out);
      s.shard(tip, v(0, tip[1] - .6, tip[2] + 4), 2, OBS);
      for (int k = -1; k <= 1; k += 2) {
         s.shard(v(k * wide * .3, tip[1] - .6, tip[2] - 1), v(k * wide * .42, tip[1] + 1.2, tip[2] + 2.4), 1.5, OBSD);
      }
      // where it breaks out of the cup
      s.bone("foot", "root", v(0, 0, 0));
      for (int i = 0; i < 9; i++) {
         double x = (i - 4) * 2.1;
         s.shard(v(x, -1, .6 * (i % 2)), v(x * 1.15, 2 + 2.4 * hash(i, kind, 9), 1.6 + hash(i, kind, 10)), 2, i % 3 == 0 ? BAS : OBSD);
      }
   }

   /** An inner petal: three wide, nearly five high, hollow side to the heart (+z). Bones body, half0, half1, cracks; shards d0 to d7 for when it breaks. */
   private static void petal(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("foot", "root", v(0, 0, 0));
      for (int i = 0; i < 9; i++) {
         double a = i * .7;
         s.shard(v(Math.cos(a) * 1.1, -.1, Math.sin(a) * .7), v(Math.cos(a) * 1.8, .5 + .5 * hash(i, 1, 2), Math.sin(a) * 1.2), .7, i % 2 == 0 ? OBSD : BAS);
      }
      s.bone("body", "root", v(0, 0, 0));
      for (int h = 0; h < 2; h++) {
         s.bone("half" + h, "body", v(h == 0 ? -.8 : .8, 1.6, 0));
         for (int i = 0; i < 7; i++) {
            double t = i / 7.0, u = (i + 1.2) / 7, w = 1.75 * Math.pow(Math.sin(Math.PI * (.22 + .74 * t)), .7), w2 = 1.75 * Math.pow(Math.sin(Math.PI * Math.min(.98, .22 + .74 * u)), .7);
            for (int k = 0; k < 3; k++) {
               double q = (k + .5) / 3 * (h == 0 ? -1 : 1), z = .8 * q * q - .9 * t * t, z2 = .8 * q * q - .9 * u * u;
               s.bar(v(q * w, 4.7 * t, z), v(q * w2, 4.7 * u, z2), Sculpt.norm(v(1, 0, q * .8)), .82 * Math.max(w, w2) / 1.6, .42 - .16 * t, k == 2 ? OBSL : hash(i, k, h) > .5 ? OBS : OBSD);
            }
            if (i > 0 && i < 6) {
               s.shard(v((h == 0 ? -1 : 1) * w, 4.7 * t, .8 - .9 * t * t), v((h == 0 ? -1 : 1) * (w + .5), 4.7 * t + .5, .9 - .9 * t * t), .34, OBSL);
            }
         }
      }
      s.bone("vein", "body", v(0, 0, .3));
      double[] last = v(0, .1, .3);
      for (int i = 1; i <= 7; i++) {
         double t = i / 7.0 * .86;
         double[] p = v(.12 * Math.sin(i * 2.2), 4.7 * t, .3 - .9 * t * t);
         s.limb(last, p, .16 - .012 * i, EMB);
         last = p;
      }
      s.bone("cracks", "body", v(0, 2, .3));
      double[][] c = {{0, 1.4, -1.3, 2.1}, {-1.3, 2.1, -1.5, 3}, {0, 1.4, 1.1, .9}, {.05, 2.6, 1.3, 3.2}, {1.3, 3.2, 1.0, 3.9}, {0, 2.6, -.7, 3.6}, {-.7, 3.6, -.5, 4.3}};
      for (double[] l : c) {
         s.limb(v(l[0], l[1], .62 - .04 * l[1] * l[1]), v(l[2], l[3], .8 - .04 * l[3] * l[3]), .13, HOT);
         s.limb(v(l[0], l[1], -.25 - .04 * l[1] * l[1]), v(l[2], l[3], .2 - .04 * l[3] * l[3]), .13, HOT);
      }
      for (int i = 0; i < 8; i++) {
         double x = (hash(i, 2, 7) - .5) * 2.4, y = .8 + 3.2 * hash(i, 3, 7);
         s.bone("d" + i, "root", v(x, y, 0));
         s.shard(v(x - .3, y - .5, 0), v(x + .4, y + .8, .2), .7 + .3 * hash(i, 4, 7), i % 2 == 0 ? OBS : OBSL);
      }
   }

   /** What closes the cup: five narrow leaves of glass, folded over each other. Bones b0 to b4. Seven wide, nine high; feet of the way at 2. */
   private static void bud(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int b = 0; b < 5; b++) {
         double x = (b - 2) * 1.75;
         s.bone("b" + b, "root", v(x, -1, 0));
         for (int i = 0; i < 7; i++) {
            double t = i / 7.0, u = (i + 1.2) / 7, w = 1.5 * Math.pow(Math.sin(Math.PI * (.25 + .72 * t)), .6), lean = -x * .55;
            double z = (b % 2 == 0 ? .45 : -.1) + .9 * Math.sin(t * 2.6);
            s.bar(v(x + lean * t * t, -1 + 9.6 * t, z), v(x + lean * u * u, -1 + 9.6 * u, (b % 2 == 0 ? .45 : -.1) + .9 * Math.sin(u * 2.6)), v(1, 0, 0), w * 1.7, .5, hash(i, b, 3) > .6 ? OBSL : b % 2 == 0 ? OBS : OBSD);
            if (i < 5) {
               s.limb(v(x + lean * t * t, -1 + 9.6 * t, z + .3), v(x + lean * u * u, -1 + 9.6 * u, z + .34), .16 - .02 * i, EMB);
            }
         }
      }
   }

   /** The heart: a low boss of basalt with stamens of glowing glass. Bones glow, s0 to s8. */
   private static void core(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12;
         s.shard(v(Math.cos(a) * 2.2, -.2, Math.sin(a) * 2.2), v(Math.cos(a) * 3.1, .4 + .25 * (i % 2), Math.sin(a) * 3.1), .9, i % 2 == 0 ? BAS : OBSD);
      }
      s.bone("glow", "root", v(0, 0, 0));
      s.disc(v(0, .05, 0), v(0, 1, 0), 2.1, .2, 10, EMB);
      s.disc(v(0, .16, 0), v(0, 1, 0), 1.2, .2, 8, HOT);
      for (int i = 0; i < 9; i++) {
         double a = i * 2.39996, r = .3 + .17 * i, x = Math.cos(a) * r, z = Math.sin(a) * r, h = 1.5 - .09 * i + .3 * hash(i, 1, 5);
         s.bone("s" + i, "root", v(x, .1, z));
         s.limb(v(x, 0, z), v(x * 1.25, h, z * 1.25), .13, OBSL);
         s.disc(v(x * 1.25, h + .08, z * 1.25), v(x * .3, 1, z * .3), .2, .26, 6, HOT);
      }
   }

   /** A flower of black glass in the garden beds. Bones head, q0 to q6. When all is over it opens in white. */
   private static void flower(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("stalk", "root", v(0, 0, 0));
      s.tube(v(0, 0, 0), v(.1, 1.5, .05), .1, .1, OBS);
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(0, .3 + .2 * k, 0), v(k * .5, .75 + .2 * k, .1), v(0, 0, 1), .26, .05, OBSL);
      }
      s.bone("head", "stalk", v(.1, 1.5, .05));
      s.disc(v(.1, 1.52, .05), v(0, 1, 0), .15, .14, 7, HOT);
      for (int i = 0; i < 7; i++) {
         double a = Math.PI * 2 * i / 7, c = Math.cos(a), q = Math.sin(a);
         s.bone("q" + i, "head", v(.1 + c * .12, 1.5, .05 + q * .12));
         s.bar(v(.1 + c * .1, 1.5, .05 + q * .1), v(.1 + c * .42, 1.72, .05 + q * .42), v(-q, 0, c), .3, .05, OBS);
         s.shard(v(.1 + c * .4, 1.7, .05 + q * .4), v(.1 + c * .7, 1.98, .05 + q * .7), .28, OBSL);
      }
      s.bone("white", "stalk", v(.1, 1.5, .05));
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9, c = Math.cos(a), q = Math.sin(a);
         s.bar(v(.1 + c * .1, 1.5, .05 + q * .1), v(.1 + c * .6, 1.6, .05 + q * .6), v(-q, 0, c), .26, .05, WHITE);
      }
      s.disc(v(.1, 1.56, .05), v(0, 1, 0), .18, .14, 7, YOLK);
   }

   /** One real daisy in a clay pot, on an upturned crate under a bell glass. */
   private static void daisy(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.box(-.5, 0, -.5, .5, .5, .5, WOOD);
      for (int i = 0; i < 4; i++) {
         s.box(-.54, .06 + i * .12, -.54, .54, .12 + i * .12, .54, i % 2 == 0 ? COPD : WOOD);
      }
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8;
         s.bar(v(Math.cos(a) * .15, .5, Math.sin(a) * .15), v(Math.cos(a) * .22, .8, Math.sin(a) * .22), v(-Math.sin(a), 0, Math.cos(a)), .19, .05, CLAY);
      }
      s.disc(v(0, .76, 0), v(0, 1, 0), .19, .05, 8, BAS);
      s.bone("daisy", "root", v(0, .78, 0));
      s.tube(v(0, .78, 0), v(.03, 1.26, .04), .03, .035, STEM);
      s.bar(v(0, .82, 0), v(.18, .96, .05), v(0, 0, 1), .1, .02, STEM);
      s.bar(v(0, .8, 0), v(-.17, .92, -.04), v(0, 0, 1), .1, .02, STEM);
      s.bone("face", "daisy", v(.03, 1.26, .04));
      for (int i = 0; i < 11; i++) {
         double a = Math.PI * 2 * i / 11, c = Math.cos(a), q = Math.sin(a);
         s.bar(v(.03 + c * .05, 1.27 + q * .03, .06 + q * .04), v(.03 + c * .2, 1.27 + q * .17, .1 - q * .09), v(-q, c, 0), .085, .02, WHITE);
      }
      s.disc(v(.03, 1.27, .1), v(0, .45, 1), .07, .05, 8, YOLK);
      s.bone("dome", "root", v(-.5, .5, 0));
      s.ring(v(0, .54, 0), v(0, 1, 0), .42, .05, .06, 14, COP, 0);
      for (int k = 0; k < 4; k++) {
         double a = Math.PI * k / 4;
         double[] last = null;
         for (int i = 0; i <= 10; i++) {
            double u = Math.PI * i / 10;
            double[] p = v(Math.cos(a) * .42 * Math.cos(u), .56 + .95 * Math.sin(u), Math.sin(a) * .42 * Math.cos(u));
            if (last != null) {
               s.limb(last, p, .022, COP);
            }
            last = p;
         }
      }
      s.ring(v(0, 1.1, 0), v(0, 1, 0), .36, .025, .03, 14, COP, 0);
      s.disc(v(0, 1.55, 0), v(0, 1, 0), .06, .1, 6, COP);
   }

   /** What a hold defends: a young apple tree in blossom that came up through the floor. Twenty sprays, l0 to l19. */
   private static void tree(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 10; i++) {
         double a = i * .63;
         s.shard(v(Math.cos(a) * .8, -.1, Math.sin(a) * .8), v(Math.cos(a) * 1.5, .35 + .4 * hash(i, 1, 1), Math.sin(a) * 1.5), .6, i % 2 == 0 ? OBS : OBSD);
      }
      s.disc(v(0, .06, 0), v(0, 1, 0), .95, .16, 9, STEM);
      s.tube(v(0, 0, 0), v(.15, 1.9, .1), .12, .34, WOOD);
      double[][] arms = {{1.2, 3.1, .3}, {-1.1, 3.0, .5}, {.2, 3.3, -1.1}, {-.3, 3.9, .1}, {.5, 2.7, 1.2}};
      for (double[] arm : arms) {
         s.tube(v(.15, 1.8, .1), arm, -.15, .17, WOOD);
      }
      for (int i = 0; i < 20; i++) {
         double[] arm = arms[i % 5];
         double a = i * 2.4, r = .35 + .3 * hash(i, 5, 1);
         double[] p = v(arm[0] + Math.cos(a) * r, arm[1] + (hash(i, 6, 1) - .35) * .9, arm[2] + Math.sin(a) * r);
         s.bone("l" + i, "root", mix(v(.15, 1.9, .1), p, .85));
         for (int k = 0; k < 5; k++) {
            double b = k * 1.26 + i, e = .28;
            s.disc(v(p[0] + Math.cos(b) * e, p[1] + .14 * Math.sin(b * 2), p[2] + Math.sin(b) * e), v(Math.cos(b), 1, Math.sin(b)), .24, .1, 6, k % 3 == 0 ? STEM : k % 3 == 1 ? PINK : WHITE);
         }
      }
      s.limb(v(-.7, 0, -.4), v(-.7, 2.2, -.4), .1, WOOD);
      s.tube(v(-.7, 1.6, -.4), v(.1, 1.5, .05), .1, .06, CLAY);
   }
}
