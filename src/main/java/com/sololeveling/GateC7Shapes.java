package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/** What is carved at the Giant's Table: the room round it, the flame, the cover, and the few things that move alone. */
final class GateC7Shapes {
   static final Mat SILVER = mat(Sculpt.TILE, .03, 1, 0xb4bac2, 0xaeb4bc, 0xbac0c8), SILVERD = mat(Sculpt.TILE, 0, .8, 0x8e949a, 0x80868c, 0x9ca2a8), SILVERL = mat(Sculpt.TILE, .1, 1, 0xdce2ea, 0xd2d8e0, 0xe8eef4),
      GOLDM = mat(Sculpt.METAL, .1, 1, 0xf0c050, 0xe0ae40, 0xffd46a), GOLDD = mat(Sculpt.METAL, 0, .8, 0xb8862c, 0xa87824, 0xc89438), INK = mat(Sculpt.CLOTH, 0, .1, 0x18141a, 0x120f14),
      SPONGEC = mat(Sculpt.ROCK, 0, .03, 0xe0b868, 0xd2a858, 0xeac67c), ICING = mat(Sculpt.CLOTH, .02, .2, 0xf6ece6, 0xeee2da, 0xfdf6f0), JAM = mat(Sculpt.ROCK, .03, .6, 0xa01c30, 0x8c1628, 0xb4263c), BERRY = mat(Sculpt.ROCK, .02, .5, 0xc8202c, 0xb01824, 0xdc3038),
      LEAFG = mat(Sculpt.ROCK, 0, .05, 0x4f8c3a, 0x447a32, 0x5c9c46), PORCW = mat(Sculpt.CLOTH, .02, .8, 0xf2efe8, 0xe9e5dd), PORCB = mat(Sculpt.CLOTH, 0, .7, 0x3a5a9c, 0x31508e, 0x466aae),
      IVORY = mat(Sculpt.CLOTH, .02, .3, 0xe8d8b0, 0xdfcda2, 0xf0e2be), IVORYH = mat(Sculpt.GLOW, .75, 0, 0xffc878, 0xffd48c), BONEW = mat(Sculpt.CLOTH, 0, .2, 0xe6ddc8, 0xdad0ba),
      FLAMEO = mat(Sculpt.GLOW, 5, 0, 0xffa838), FLAMEI = mat(Sculpt.GLOW, 9, 0, 0xffeeb8), FLAMEB = mat(Sculpt.GLOW, 2, 0, 0x5a7cff), FLAMER = mat(Sculpt.GLOW, 4, 0, 0xff4a22), FLAMERI = mat(Sculpt.GLOW, 6, 0, 0xffb070), EMBER = mat(Sculpt.GLOW, 4, 0, 0xff5a1c),
      SMOKE = mat(Sculpt.CLOTH, .1, 0, 0x8c8a94, 0x7e7c88), WALNUT = mat(Sculpt.ROCK, 0, .1, 0x8a5a32, 0x7a4e2a, 0x9a683c), WALNUTD = mat(Sculpt.ROCK, 0, .05, 0x5e3a20, 0x523219), WOOD = mat(Sculpt.PLANK, 0, .2, 0x9c7040, 0x8c6236, 0xac7e4a),
      CIDER = mat(Sculpt.GLOW, .5, .8, 0xe0963a, 0xd48a30), REDL = mat(Sculpt.CLOTH, 0, .05, 0xa8242c, 0x941d26, 0xb93038), LINENW = mat(Sculpt.CLOTH, 0, .04, 0xe6e0d6, 0xdcd5ca, 0xefe9e0);
   // the room is far from any lamp of ours: what there is of it has a little light of its own
   private static final Mat FLOORW = mat(Sculpt.PLANK, .07, 0, 0x3a2a20, 0x33241b, 0x423026), DRESS = mat(Sculpt.PLANK, .13, .2, 0x3e281c, 0x352217, 0x473022), DRESSD = mat(Sculpt.PLANK, .09, .1, 0x2c1c14, 0x261811), PLATEF = mat(Sculpt.CLOTH, .28, .6, 0x9c948c, 0x928a82),
      PLATEB = mat(Sculpt.CLOTH, .22, .5, 0x3c4c74, 0x34446a), COPPERF = mat(Sculpt.METAL, .22, .8, 0xa86a3c, 0x985e34), WALLP = mat(Sculpt.CLOTH, .1, 0, 0x2c2a2e, 0x28262a, 0x312f33), CURT = mat(Sculpt.CLOTH, .16, 0, 0x3c1c26, 0x341820, 0x46222c),
      DUSK0 = mat(Sculpt.GLOW, .5, 0, 0x5a5c94, 0x565890), DUSK1 = mat(Sculpt.GLOW, .55, 0, 0x4468ac, 0x4064a8), DUSK2 = mat(Sculpt.GLOW, .5, 0, 0x2e4c8c, 0x2a4886), STARL = mat(Sculpt.GLOW, 3, 0, 0xe8f0ff), FRAME = mat(Sculpt.PLANK, .1, .1, 0x241812, 0x1f140f), EYES = mat(Sculpt.GLOW, 4, 0, 0xffc060);

   /** Where small eyes look out from, at the edge of the light: x, z, and which way. */
   static final double[][] WATCHERS = {{-44, -14, 120}, {44, -13, 240}, {-46, -40, 80}, {46, -36, 280}, {-20, -60, 20}, {20, -61, 340}, {-31, -57, 40}, {31, -61, 330}, {-15, 7, 0}, {17, 5, 0}, {-46, 28, 90}, {46, 30, 270}, {-12, 54, 200}, {26, 54, 170}};

   private GateC7Shapes() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "hall" -> hall(s);
         case "flame" -> flame(s, FLAMEB, FLAMEI, FLAMEO);
         case "redflame" -> flame(s, FLAMERI, FLAMERI, FLAMER);
         case "cloche" -> cloche(s);
         case "slice" -> slice(s);
         case "seesaw" -> seesaw(s);
         case "ring" -> ring(s);
         case "kingfork" -> {
            s.bone("fork", "root", v(0, 0, 0));
            s.at(0, 0, 0, 0, 1.45);
            GateC7Bodies.fork(s, 0, 0, true);
         }
         case "gob" -> gob(s);
         case "lump" -> lump(s);
         case "grip" -> grip(s);
         case "setting" -> setting(s);
         default -> GateC7Bodies.carve(name, s);
      }
   }

   // ---------------------------------------------------------------- the room

   private static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("room", "root", v(0, 0, 0));
      // boards, very far down
      for (int k = 0; k < 11; k++) {
         double x = -110 + k * 22;
         s.box(x - 10.7, -58, -110, x + 10.7, -57, 100 - 30 * hash(k, 1, 1), FLOORW);
      }
      for (int side = -1; side <= 1; side += 2) {
         for (double z : new double[] {-56, -16, 11, 49}) {
            s.box(side * 38 - 3, -57, z - 3, side * 38 + 3, -3, z + 3, FRAME);
         }
      }
      window(s);
      dresser(s);
      // the wall behind the great chair
      for (int k = 0; k < 10; k++) {
         double x = -108 + k * 24;
         s.box(x - 11.9, -57, -112, x + 11.9, 112, -111, WALLP);
      }
      s.box(-120, -20, -111, 120, -16, -109.6, FRAME);
      for (int k = 0; k < 7; k++) {
         s.box(117, -57, -110 + k * 30, 118, 112, -80.4 + k * 30, WALLP);
      }
      s.bone("dish", "root", v(0, 0, -30));
      for (int i = 0; i < 52; i++) {
         double a = Math.PI * 2 * i / 52;
         s.blocksAt(Math.cos(a) * 16.1, 0, -30 + Math.sin(a) * 16.1, -Math.toDegrees(a));
         s.box(-.34, 0, -.6, .34, .42, .6, i % 4 == 0 ? SILVERL : SILVERD);
      }
      s.blocksAt(0, 0, 0, 0);
      // tallow that ran, finer than blocks can
      s.bone("tallow", "root", v(0, 20, -54));
      for (int i = 0; i < 22; i++) {
         double a = Math.PI * 2 * hash(i, 1, 5), r = 5.9, top = 43 - 4 * hash(i, 2, 5), len = 5 + 26 * hash(i, 3, 5) * hash(i, 4, 5);
         double x = Math.cos(a) * r, z = -54 + Math.sin(a) * r;
         s.bar(v(x, top, z), v(x * 1.03, top - len, z), v(-Math.sin(a), 0, Math.cos(a)), 1.1, .9, top - len > 33 ? IVORYH : IVORY);
         s.box(x * 1.03 - .75, top - len - .9, z - .75, x * 1.03 + .75, top - len + .7, z + .75, IVORY);
      }
      // the cake's own five candles
      int[][] small = GateC7Place.CANDLES;
      for (int i = 0; i < 5; i++) {
         double x = small[i][0] + .5, z = small[i][1] + .5;
         s.bone("lit" + i, "root", v(x, 18.4, z));
         s.box(x - .34, 18.5, z - .34, x + .34, 19.5, z + .34, FLAMEO);
         s.box(x - .2, 19.3, z - .2, x + .2, 20.3, z + .2, FLAMEI);
         s.box(x - .09, 20.2, z - .09, x + .09, 20.8, z + .09, FLAMEO);
      }
      s.bone("small", "root", v(0, 0, 20));
      // brass knobs of the four chairs
      for (int side = -1; side <= 1; side += 2) {
         for (int z : new int[] {28, -32}) {
            for (int e = -1; e <= 1; e += 2) {
               s.disc(v(side * 67.5 + .5, 47.6, z + e * 9 + .5), v(0, 1, 0), 1.7, 2.6, 4, GOLDD);
               s.box(side * 67.5 - .3, 48.9, z + e * 9 - .3, side * 67.5 + 1.3, 50, z + e * 9 + 1.3, GOLDD);
            }
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         s.disc(v(side * 22.5 + .5, 74.4, -79.5), v(0, 1, 0), 1, 1.6, 4, GOLDM);
      }
      // the great chair's back: a mouse asleep, carved by whoever loved mice
      s.disc(v(.5, 63.5, -77.9), v(0, 0, 1), 3.6, .7, 6, GOLDD);
      s.disc(v(3.6, 62.4, -77.6), v(0, 0, 1), 2.1, .7, 5, GOLDD);
      s.disc(v(3.2, 65, -77.4), v(0, 0, 1), 1.3, .5, 5, GOLDM);
      s.ring(v(-.2, 62.4, -77.4), v(0, 0, 1), 4.3, .4, .4, 11, GOLDM, 0);
      // biscuit crumbs, and grains of salt
      for (int i = 0; i < 70; i++) {
         double x = (hash(i, 3, 3) - .5) * 90, z = i % 2 == 0 ? 7 + 46 * hash(i, 4, 3) : -60 + 48 * hash(i, 4, 3), q = .12 + .22 * hash(i, 5, 3);
         if (Math.hypot(x + 28, z - 22) < 16 || Math.hypot(x, z + 54) < 9 || x > 16 && z > 7 && z < 57 || Math.abs(x) < 12 && z > 38) {
            continue;
         }
         s.blocksAt(x, 0, z, 90 * hash(i, 6, 3));
         s.box(-q, 0, -q * .8, q, q * 1.2, q * .8, i % 3 == 0 ? ICING : i % 3 == 1 ? WALNUT : SPONGEC);
      }
      s.blocksAt(0, 0, 0, 0);
      // stalks: a cherry on the lime jelly, of one arrangement or the other
      for (int a = 0; a < 2; a++) {
         double x = GateC7Place.limeX(a) + .5, z = GateC7Place.LIMEZ + .5;
         s.bone("a" + a + "_stalk", "root", v(x, 8, z));
         s.limb(v(x, 9.4, z), v(x + .7, 12, z + .3), .3, LEAFG);
         s.limb(v(x + .7, 12, z + .3), v(x + 2.3, 13.8, z + .6), .26, LEAFG);
      }
      for (int i = 0; i < WATCHERS.length; i++) {
         double[] w = WATCHERS[i];
         s.bone("eyes" + i, "root", v(w[0] + .5, .8, w[1] + .5));
         s.blocksAt(w[0] + .5, 0, w[1] + .5, w[2]);
         for (int k = 0; k < 2; k++) {
            double x = k * 1.3 - .5, y = .55 + .3 * hash(i, k, 8);
            s.box(x - .2, y, 0, x - .06, y + .13, .08, EYES);
            s.box(x + .06, y, 0, x + .2, y + .13, .08, EYES);
         }
      }
      s.blocksAt(0, 0, 0, 0);
   }

   private static void window(SculptProps s) {
      double x = -113;
      // dusk, darker the higher
      for (int r = 0; r < 5; r++) {
         for (int c = 0; c < 4; c++) {
            double z = -52 + c * 15, y = 4 + r * 17;
            s.box(x - .6, y, z, x, y + 16, z + 14, r == 0 ? DUSK0 : r < 3 ? DUSK1 : DUSK2);
         }
      }
      for (int c = 0; c <= 4; c++) {
         s.box(x - .4, 2, -53.4 + c * 15, x + 1.6, 90, -51.6 + c * 15 - .2, FRAME);
      }
      for (int r = 0; r <= 5; r++) {
         s.box(x - .4, 2.2 + r * 17, -53, x + 1.4, 3.8 + r * 17, 8, FRAME);
      }
      s.box(x - 1, -2, -58, x + 7, 1, 13, FRAME);
      s.box(x - 1, 90, -60, x + 3, 96, 15, FRAME);
      for (int i = 0; i < 9; i++) {
         double z = -50 + 56 * hash(i, 1, 9), y = 50 + 36 * hash(i, 2, 9);
         s.box(x + .05, y, z, x + .2, y + .5, z + .5, STARL);
      }
      for (int k = 0; k < 4; k++) {
         s.box(x - 1, -57, -110 + k * 13, x, 110, -98 + k * 13, WALLP);
         s.box(x - 1, -57, 14 + k * 20, x, 110, 33 + k * 20, WALLP);
      }
      for (int side = -1; side <= 1; side += 2) {
         String n = side < 0 ? "curtainL" : "curtainR";
         double at = side < 0 ? -58 : 13;
         s.bone(n, "root", v(x + 3, 94, at));
         for (int k = 0; k < 6; k++) {
            double z = at - side * k * 2.6, foot = -30 + k * 4;
            s.box(x + 1.4 + (k & 1) * 1.6, foot, z - 1.6, x + 3.4 + (k & 1) * 1.6, 94, z + 1.6, CURT);
         }
         s.box(x + 1, 28, at - side * 14, x + 6, 31, at + side * 2, GOLDD);
      }
      s.bone("room", "root", null);
   }

   private static void dresser(SculptProps s) {
      double x = 113;
      s.box(x + 3, -57, -66, x + 4, 100, 46, DRESSD);
      for (int e = 0; e < 5; e++) {
         double z = -66 + e * 28;
         s.box(x - 5, -57, z - 1.6, x + 3, 96, z + 1.6, DRESS);
      }
      s.box(x - 14, -2, -70, x + 3, 2, 50, DRESS);
      s.box(x - 7, 96, -70, x + 3, 102, 50, DRESS);
      for (int r = 0; r < 3; r++) {
         double y = 28 + r * 23;
         s.box(x - 5, y, -66, x + 3, y + 1.8, 46, DRESS);
         s.box(x - 5, y + 4, -66, x - 4.4, y + 5, 46, DRESSD);
      }
      for (int r = 0; r < 4; r++) {
         double y = r == 0 ? 2 : 6.8 + r * 23;
         for (int c = 0; c < 4; c++) {
            double z = -52 + c * 28 + 3 * (hash(r, c, 2) - .5), q = 8.4;
            if (hash(r, c, 7) < .2) {
               // a jug
               s.box(x - 3, y, z - 4, x + 2, y + 9, z + 4, COPPERF);
               s.box(x - 2.4, y + 9, z - 3, x + 1.4, y + 13, z + 3, COPPERF);
               s.box(x - 1.4, y + 3, z + 4, x + .4, y + 4.4, z + 7, COPPERF);
               s.box(x - 1.4, y + 9, z + 4, x + .4, y + 10.4, z + 7, COPPERF);
               s.box(x - 1.4, y + 3, z + 6, x + .4, y + 10.4, z + 7.2, COPPERF);
               continue;
            }
            double[] mid = v(x - .5, y + q, z), n = v(-1, .18, 0);
            s.disc(mid, n, q, .7, 8, PLATEF);
            s.ring(v(mid[0] - .5, mid[1], z), n, q - .7, .8, .5, 16, PLATEB, 0);
            s.disc(v(mid[0] - .5, mid[1], z), n, 2.2, .5, 5, PLATEB);
         }
      }
      // cups on hooks, over the board
      for (int c = 0; c < 8; c++) {
         double z = -58 + c * 13.6;
         s.box(x - 7, 19, z - 2.6, x - 2.4, 23.6, z + 2.6, c % 3 == 0 ? PLATEB : PLATEF);
         s.box(x - 5.2, 23.6, z - .6, x - 4, 27, z + .6, COPPERF);
      }
   }

   // ---------------------------------------------------------------- the flame

   /** Half the width of the flame and its height, ring over ring. */
   private static final double[][] FLAME = {{1.5, 1.6}, {2.7, 3.6}, {3.1, 5.6}, {2.7, 8.0}, {1.8, 10.6}, {.35, 14.2}};

   /** Bones: wick, ember; f0 to f4, each on the one below, so that it can bend; core, inside; smoke0 to smoke5. */
   private static void flame(SculptProps s, Mat foot, Mat mid, Mat tip) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("wick", "root", v(0, 0, 0));
      s.limb(v(0, -.6, 0), v(.1, 1.8, 0), .75, INK);
      s.limb(v(.1, 1.7, 0), v(.6, 3, .1), .6, INK);
      s.bone("ember", "wick", v(.6, 3, .1));
      s.box(.25, 2.4, -.25, .95, 3.2, .45, EMBER);
      s.bone("fire", "root", v(0, .4, 0));
      String last = "fire";
      for (int i = 0; i < 5; i++) {
         String n = "f" + i;
         s.bone(n, last, v(0, FLAME[i][1], 0));
         last = n;
         Mat m = i == 0 ? foot : i < 3 ? mid : tip;
         for (int k = 0; k < 8; k++) {
            double a = Math.PI * k / 4 + i * .2, c = Math.cos(a), z = Math.sin(a), r0 = FLAME[i][0], r1 = FLAME[i + 1][0];
            s.bar(v(c * r0, FLAME[i][1] - .15, z * r0), v(c * r1, FLAME[i + 1][1] + .15, z * r1), v(-z, 0, c), Math.max(r0, r1) * .88, .4, m);
         }
         double w = Math.min(FLAME[i][0], FLAME[i + 1][0]) * .72;
         s.box(-w, FLAME[i][1], -w, w, FLAME[i + 1][1], w, i < 4 ? mid : tip);
      }
      for (int i = 0; i < 8; i++) {
         s.bone("smoke" + i, "root", v(.6, 3, 0));
         s.box(.3, 2.8, -.3, .9, 5.2, .3, SMOKE);
      }
   }

   // ---------------------------------------------------------------- the cover

   private static void cloche(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("cover", "root", v(0, 0, 0));
      double[][] out = {{8, .2}, {8, 2.6}, {7.6, 5}, {6.6, 7.2}, {4.8, 9}, {2.4, 10.1}, {0, 10.4}};
      for (int i = 0; i + 1 < out.length; i++) {
         int n = i < 4 ? 24 : 14;
         for (int k = 0; k < n; k++) {
            double a = Math.PI * 2 * k / n, c = Math.cos(a), z = Math.sin(a), wide = Math.PI * 2 * Math.max(out[i][0], out[i + 1][0]) / n * 1.06;
            Mat m = i == 1 ? (k % 2 == 0 ? SILVERL : SILVER) : (k + i) % 7 == 0 ? SILVERL : SILVER;
            s.bar(v(c * out[i][0], out[i][1], z * out[i][0]), v(c * out[i + 1][0], out[i + 1][1], z * out[i + 1][0]), v(-z, 0, c), wide, .4, m);
         }
      }
      s.ring(v(0, .35, 0), v(0, 1, 0), 8.4, .9, .7, 28, SILVERD, 0);
      s.ring(v(0, 2.7, 0), v(0, 1, 0), 8.2, .5, .5, 28, GOLDM, 0);
      s.ring(v(0, 7.2, 0), v(0, 1, 0), 6.9, .4, .4, 24, SILVERD, 0);
      s.disc(v(0, 10.7, 0), v(0, 1, 0), 1.5, .6, 5, GOLDM);
      s.limb(v(0, 10.8, 0), v(0, 12, 0), .7, GOLDD);
      s.disc(v(0, 12.7, 0), v(0, 1, 0), 1.1, 1.5, 4, GOLDM);
      s.bone("line", "root", v(0, 0, 0));
      s.ring(v(0, .12, 0), v(0, 1, 0), 8.9, .25, .2, 28, FLAMEO, 0);
   }

   // ---------------------------------------------------------------- the last slice

   /** Four parts: q0 goes first. Its point looks to the way in. */
   private static void slice(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      double[] cut = {1.9, .7, -.5, -1.7, -2.9};
      for (int q = 0; q < 4; q++) {
         double z1 = cut[q], z0 = cut[q + 1], w1 = .25 + (1.9 - z1) * .42, w0 = .25 + (1.9 - z0) * .42;
         s.bone("q" + q, "root", v(0, 0, (z0 + z1) / 2));
         for (int h = 0; h < 2; h++) {
            double a = z1 + (z0 - z1) * h / 2, b = z1 + (z0 - z1) * (h + 1) / 2, w = w1 + (w0 - w1) * (h + 1) / 2;
            s.box(-w, .05, b, w, .95, a, SPONGEC);
            s.box(-w - .03, .95, b, w + .03, 1.15, a, JAM);
            s.box(-w, 1.15, b, w, 1.95, a, SPONGEC);
            s.box(-w - .03, 1.95, b, w + .03, 2.12, a, ICING);
            s.box(-w - .06, 2.12, b, w + .06, 2.4, a, ICING);
         }
         // bitten edge under the next part's skin: seen when this one is gone
         if (q > 0) {
            for (int k = 0; k < 3; k++) {
               s.box(-w1 + k * w1 * .7, .3 + .7 * hash(q, k, 1), z1 - .02, -w1 + k * w1 * .7 + .5, .8 + .7 * hash(q, k, 1), z1 + .16, k == 1 ? JAM : SPONGEC);
            }
         }
      }
      s.bone("q3", "root", null);
      s.box(-2.2, .05, -3.2, 2.2, 2.4, -2.9, ICING);
      s.bone("q2", "root", null);
      // one strawberry, whole
      s.disc(v(0, 2.7, -1.1), v(0, 1, 0), .55, .5, 4, BERRY);
      s.disc(v(0, 3.1, -1.1), v(0, 1, 0), .42, .4, 4, BERRY);
      s.box(-.15, 3.3, -1.25, .15, 3.5, -.95, BERRY);
      for (int k = 0; k < 4; k++) {
         double a = k * Math.PI / 2 + .4;
         s.shard(v(0, 2.5, -1.1), v(Math.cos(a) * .8, 2.6, -1.1 + Math.sin(a) * .8), .24, LEAFG);
      }
      // a paper flag, as for somebody's name; there is none on it
      s.limb(v(.5, 2.3, -2), v(.5, 4.1, -2), .07, WOOD);
      s.box(.5, 3.3, -2.03, 1.6, 4, -1.97, LINENW);
   }

   // ---------------------------------------------------------------- the tilting spoon

   /** Its bowl to -z, its handle to +z: pivot on the nut, 1.7 up. */
   private static void seesaw(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("nut", "root", v(0, 0, 0));
      s.disc(v(0, .5, 0), v(0, 1, 0), 1.5, 1, 6, WALNUT);
      s.disc(v(0, 1.15, 0), v(0, 1, 0), 1.15, .6, 6, WALNUT);
      s.box(-.14, .05, -1.6, .14, 1.62, 1.6, WALNUTD);
      s.bone("spoon", "root", v(0, 1.7, 0));
      for (int i = 0; i < 6; i++) {
         double z = -1.2 + i * 1.25, w = i < 1 ? .8 : i > 4 ? 1.1 : .62 + i * .06;
         s.box(-w / 2, 1.6, z, w / 2, 1.86, z + 1.27, i % 2 == 0 ? SILVER : SILVERL);
      }
      s.box(-.7, 1.58, 6.2, .7, 1.9, 7.1, SILVER);
      s.box(-.3, 1.88, 5.4, .3, 1.98, 6.7, GOLDM);
      s.box(-1.2, 1.2, -4.6, 1.2, 1.36, -2, SILVERD);
      s.box(-.8, 1.22, -5.2, .8, 1.38, -1.6, SILVERD);
      for (int k = 0; k < 14; k++) {
         double a = Math.PI * 2 * k / 14, b = a + .47, x0 = Math.cos(a) * 1.75, z0 = -3.3 + Math.sin(a) * 2.3, x1 = Math.cos(b) * 1.75, z1 = -3.3 + Math.sin(b) * 2.3;
         s.bar(v(x0, 1.62, z0), v(x1, 1.62, z1), v(0, 1, 0), .62, .22, SILVER);
      }
   }

   // ---------------------------------------------------------------- a ring

   /** Somebody's ring: stands on its rim, axis along z, its middle at .95. */
   private static void ring(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("ring", "root", v(0, .82, 0));
      band(s, v(0, .82, 0), v(0, 0, 1), .8, 1);
      stone(s, v(0, 1.74, 0));
   }

   static void band(Sculpt s, double[] c, double[] n, double r, double k) {
      s.ring(c, n, r, .16 * k, .36 * k, 18, GOLDM, 0);
      double[] d = Sculpt.norm(n);
      for (int e = -1; e <= 1; e += 2) {
         s.ring(v(c[0] + d[0] * e * .19 * k, c[1] + d[1] * e * .19 * k, c[2] + d[2] * e * .19 * k), n, r + .03 * k, .12 * k, .1 * k, 18, GOLDD, 0);
      }
   }

   private static void stone(Sculpt s, double[] c) {
      s.box(c[0] - .3, c[1] - .16, c[2] - .3, c[0] + .3, c[1] + .06, c[2] + .3, GOLDM);
      s.box(c[0] - .24, c[1] + .04, c[2] - .24, c[0] + .24, c[1] + .3, c[2] + .24, GateC7Bodies.GEMB);
      s.box(c[0] - .15, c[1] + .28, c[2] - .15, c[0] + .15, c[1] + .4, c[2] + .15, GateC7Bodies.GEMB);
   }

   // ---------------------------------------------------------------- tallow

   private static void gob(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("drop", "root", v(0, .6, 0));
      s.box(-.6, .1, -.6, .6, 1.2, .6, IVORYH);
      s.box(-.42, 1.1, -.42, .42, 1.8, .42, IVORYH);
      s.box(-.2, 1.7, -.2, .2, 2.5, .2, IVORY);
      s.bone("pat", "root", v(0, 0, 0));
      for (int k = 0; k < 5; k++) {
         double a = k * 1.256, r = 1 + .4 * hash(k, 1, 4);
         s.blocksAt(Math.cos(a) * r * .6, 0, Math.sin(a) * r * .6, -Math.toDegrees(a));
         s.box(-.8, 0, -.55, .8, .22 + .16 * hash(k, 2, 4), .55, IVORY);
      }
      s.blocksAt(0, 0, 0, 0);
      s.box(-.9, 0, -.9, .9, .6, .9, IVORY);
      s.box(-.55, .5, -.5, .5, .95, .5, IVORY);
      s.bone("hot", "pat", v(0, 0, 0));
      s.box(-.92, .05, -.92, .92, .5, .92, IVORYH);
      s.box(-.57, .5, -.52, .52, .97, .52, IVORYH);
   }

   /** A lump of sugar, thrown; and what is left of it. */
   private static void lump(SculptProps s) {
      Mat sugar = mat(Sculpt.ROCK, .06, .5, 0xf4f0ea, 0xe6e0d8, 0xfcf8f2);
      s.blocksAt(0, 0, 0, 0);
      s.bone("drop", "root", v(0, .8, 0));
      s.box(-.8, 0, -.8, .8, 1.6, .8, sugar);
      s.box(-.86, .3, -.5, .86, 1.2, .6, sugar);
      s.bone("bits", "root", v(0, 0, 0));
      for (int k = 0; k < 8; k++) {
         double a = k * .785, r = .5 + 1.1 * hash(k, 1, 9), q = .16 + .22 * hash(k, 2, 9);
         s.blocksAt(Math.cos(a) * r, 0, Math.sin(a) * r, 90 * hash(k, 3, 9));
         s.box(-q, 0, -q, q, q * 1.5, q, sugar);
      }
      s.blocksAt(0, 0, 0, 0);
   }

   /** A bow on the end of the tilting spoon: there is something to pull there. Its place is the end when the spoon lies level. */
   private static void grip(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("bow", "root", v(0, 1.8, 0));
      s.box(-.85, 1.5, -.3, .85, 2, .3, REDL);
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * .1, 2.1, 0), v(d * 1.1, 2.7, 0), v(0, 0, 1), .6, .28, REDL);
         s.bar(v(d * 1.1, 2.7, 0), v(d * .95, 2, .1), v(0, 0, 1), .6, .2, REDL);
         s.bar(v(d * .3, 1.6, .3), v(d * .8, .5, .5), v(1, 0, 0), .4, .12, REDL);
      }
      s.box(-.25, 1.95, -.34, .25, 2.4, .34, GOLDM);
   }

   // ---------------------------------------------------------------- a table for a guest

   private static void setting(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("table", "root", v(0, 0, 0));
      // half a matchbox with a stitched napkin on it
      s.box(-1, 0, -.65, 1, .72, .65, WOOD);
      s.box(-1.04, .1, -.69, 1.04, .5, .69, PORCB);
      s.box(-1.08, .7, -.6, 1.08, .77, .6, LINENW);
      s.box(-1.1, .42, -.45, -1.07, .77, .45, LINENW);
      s.box(1.07, .5, -.4, 1.1, .77, .4, LINENW);
      for (int e = -1; e <= 1; e += 2) {
         for (int k = 0; k < 6; k++) {
            s.box(-.95 + k * .34, .77, e * .52 - .02, -.78 + k * .34, .785, e * .52 + .02, REDL);
         }
      }
      // a button for a plate, pins for cutlery
      for (int e = -1; e <= 1; e += 2) {
         double x = e * .55;
         s.disc(v(x, .8, .05), v(0, 1, 0), .3, .05, 6, e < 0 ? PORCW : PORCB);
         s.ring(v(x, .83, .05), v(0, 1, 0), .27, .05, .05, 10, e < 0 ? PORCB : PORCW, 0);
         for (int k = 0; k < 4; k++) {
            s.box(x - .07 + (k & 1) * .1, .82, 0 + (k >> 1) * .1, x - .03 + (k & 1) * .1, .835, .04 + (k >> 1) * .1, INK);
         }
         s.limb(v(x - .37, .8, -.15), v(x - .37, .8, .3), .025, SILVERL);
         s.box(x - .4, .78, .28, x - .34, .84, .34, BERRY);
         s.limb(v(x + .37, .8, -.15), v(x + .37, .8, .3), .025, SILVERL);
         s.box(x + .34, .78, .28, x + .4, .84, .34, LEAFG);
      }
      // a crumb of the cake for each
      s.box(-.66, .83, -.05, -.46, 1.0, .14, SPONGEC);
      s.box(-.66, 1.0, -.05, -.46, 1.05, .14, ICING);
      s.box(.46, .83, -.05, .64, .98, .12, SPONGEC);
      // the thimble, with cider in it
      s.bone("thimble", "table", v(0, .77, -.3));
      s.disc(v(0, .97, -.32), v(0, 1, 0), .19, .4, 6, SILVER);
      s.ring(v(0, 1.17, -.32), v(0, 1, 0), .2, .05, .05, 10, SILVERL, 0);
      s.ring(v(0, .8, -.32), v(0, 1, 0), .2, .05, .05, 10, SILVERD, 0);
      s.bone("cider", "thimble", v(0, 1.17, -.32));
      s.disc(v(0, 1.17, -.32), v(0, 1, 0), .15, .03, 5, CIDER);
      s.bone("table", "root", null);
      // a stub of birthday candle
      s.box(.12, .77, .28, .28, 1.2, .44, ICING);
      s.box(.11, .9, .27, .29, .98, .45, BERRY);
      s.box(.11, 1.08, .27, .29, 1.14, .45, BERRY);
      s.bone("light", "table", v(.2, 1.2, .36));
      s.box(.16, 1.24, .32, .24, 1.42, .4, FLAMEO);
      s.box(.18, 1.36, .34, .22, 1.5, .38, FLAMEI);
      s.bone("table", "root", null);
      // two walnut shells to sit on, lined with moss
      for (int e = -1; e <= 1; e += 2) {
         s.disc(v(e * 1.75, .22, .05), v(0, 1, 0), .5, .42, 6, WALNUT);
         s.disc(v(e * 1.75, .43, .05), v(0, 1, 0), .38, .06, 6, LEAFG);
         for (int k = -1; k <= 1; k++) {
            s.limb(v(e * 2.15, .2, .05 + k * .26), v(e * 2.3, 1.05 - Math.abs(k) * .16, .05 + k * .2), .16, k == 0 ? WALNUTD : WALNUT);
         }
      }
      // a picture on the wall: a mouse, in red thread
      s.box(-1, 2.1, -1.62, 1, 3.3, -1.54, LINENW);
      s.box(-1.08, 2.02, -1.64, 1.08, 2.1, -1.5, WOOD);
      s.box(-1.08, 3.3, -1.64, 1.08, 3.38, -1.5, WOOD);
      s.box(-.45, 2.4, -1.54, .35, 2.75, -1.52, REDL);
      s.box(.25, 2.45, -1.54, .65, 2.65, -1.52, REDL);
      s.box(.15, 2.72, -1.54, .4, 2.98, -1.52, REDL);
      s.box(-.8, 2.45, -1.54, -.45, 2.5, -1.52, REDL);
   }
}
