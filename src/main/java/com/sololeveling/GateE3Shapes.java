package com.sololeveling;

import java.util.List;

/**
 * What is carved on The Tollbridge (docs/gates/e3-tollbridge.md, section 5). The Toll is drawn as in the concept
 * (tools/GateConceptE3.java), with the same numbers. Sixteenths of a block; everything looks towards +z.
 */
final class GateE3Shapes extends Sculpt {
   static final Mat HEWN = mat(ROCK, 0, .15, 0x9a978a, 0x8d8a7e, 0xa7a496), HEWND = mat(ROCK, 0, .15, 0x77756c, 0x6b6961, 0x838178), HEWNL = mat(ROCK, 0, .15, 0xb4b0a0, 0xa8a495, 0xc0bcac), DARKS = mat(ROCK, 0, .1, 0x3c3c3a, 0x343433, 0x454543),
      MOSS = mat(CLOTH, 0, .02, 0x6b8a3e, 0x5f7d36, 0x789848), MOSSD = mat(CLOTH, 0, .02, 0x4a6630, 0x415a2a, 0x547238), VERM = mat(CLOTH, 0, .1, 0xe2492f, 0xd43f27, 0xec5a3e), CHALK = mat(CLOTH, 0, .1, 0xece6d8, 0xe0d9ca, 0xf5f0e4),
      COIN = mat(METAL, .5, .9, 0xffc83c, 0xf0b42c, 0xffd965), COINL = mat(GLOW, 2.4, 0, 0xffd45c), WOODB = mat(PLANK, 0, .1, 0x5a3f28, 0x4e3622, 0x66492f), WOODL = mat(PLANK, 0, .1, 0x9a7448, 0x8c693f, 0xa88052), BANDI = mat(METAL, 0, .5, 0x3f4247, 0x36393e, 0x494c52),
      NEEDLE = mat(CLOTH, 0, .02, 0x3f6b48, 0x376040, 0x4a7852), GUT = mat(ROCK, 0, .5, 0x565c5e, 0x4c5254, 0x626869), GUTD = mat(ROCK, 0, .5, 0x3a4042, 0x33383a, 0x434a4c), VERDI = mat(CLOTH, 0, .4, 0x5f9a78, 0x54896a, 0x6cab87), WATER = mat(CRYSTAL, .3, .9, 0x9cd4d0, 0xaee0dc),
      QUARTZ = mat(CLOTH, .05, .3, 0xeeeae2, 0xe2ddd4, 0xf6f3ec), SETTA = mat(ROCK, 0, .2, 0x83868a, 0x777a7e, 0x909397), SETTB = mat(ROCK, 0, .2, 0x64676c, 0x595c61, 0x707378), SETTC = mat(ROCK, 0, .2, 0xa19a8c, 0x958e80, 0xaea799), EMBERE = mat(GLOW, 3, 0, 0xffc04a),
      FARS = mat(ROCK, 0, 0, 0x8ea099, 0x86988f, 0x96a8a1), FARM = mat(ROCK, 0, 0, 0x7f9484, 0x778b7b), BIRDW = mat(CLOTH, .1, 0, 0xf0f2ee), BIRDG = mat(CLOTH, .05, 0, 0x5a6468), FLAME = mat(GLOW, 5, 0, 0xffc060), WAXC = mat(CLOTH, .1, .2, 0xf0e4c4), IRONP = mat(METAL, 0, .4, 0x55585e, 0x4b4e54), CLAYP = mat(CLOTH, 0, .1, 0xb0623c, 0xa25834),
      LEATH = mat(CLOTH, 0, .15, 0x6a4126, 0x5e3920, 0x774b2d);
   static final int COLLAR = 14, LUMPS = 15, BIRDS = 7, RAGS = 4;
   static final List<String> NAMES = List.of("hall", "toll", "sett", "gutterling", "bar", "wall", "arch", "horse", "coins", "spot");
   /** Broken bridges up and down the gorge: how far east, how far they reach out from the south and from the north, 0 to 1. */
   static final double[][] BROKEN = {{-74, .62, .34}, {82, .30, .66}, {-128, .24, .5}, {150, .55, .2}};

   private GateE3Shapes() {
   }

   static void shape(String name, Sculpt s) {
      switch (name) {
         case "hall" -> hall(s);
         case "toll" -> toll(s);
         case "sett" -> sett(s);
         case "gutterling" -> gutterling(s);
         case "bar" -> bar(s);
         case "wall" -> wall(s);
         case "arch" -> arch(s);
         case "horse" -> horse(s);
         case "coins" -> coins(s);
         case "spot" -> {
            // a coin on the paving: something is due here
            s.disc(v(0, .5, 0), v(0, 1, 0), 3.4, .8, 8, COIN);
            s.disc(v(0, .8, 0), v(0, 1, 0), 2, .8, 6, COINL);
         }
         default -> {
         }
      }
   }

   private static Mat hewn(int i, int k, int seed) {
      double h = hash(i, k, seed);
      return h > .8 ? HEWNL : h < .24 ? HEWND : HEWN;
   }

   /** One rough stone about a middle: a box a little out of true, with a chipped edge. */
   private static void stone(Sculpt S, double x, double y, double z, double w, double h, double d, double turn, double tilt, Mat m) {
      double c = Math.cos(turn), s = Math.sin(turn), u = Math.sin(tilt) * h / 2, e = Math.cos(tilt) * h / 2;
      S.bar(v(x - s * u, y - e, z - c * u), v(x + s * u, y + e, z + c * u), v(c, 0, -s), w, d, m);
   }

   // ---------------------------------------------------------------- the Toll

   /** From the paving up: 60 to the lamp. What is below nobody knows; a little of it is there for when he rises. */
   static void toll(Sculpt S) {
      // the setts he has pushed up round himself
      for (int i = 0; i < COLLAR; i++) {
         double a = Math.PI * 2 * i / COLLAR, c = Math.cos(a), s = Math.sin(a), r = 21.5 + 2.2 * hash(i, 1, 3);
         S.bone("sett" + i, null, v(s * r, 0, c * r));
         stone(S, s * r, 1.6, c * r, 8.4, 6.4, 3.6, a, -.75 + .3 * hash(i, 2, 3), i % 3 == 0 ? SETTC : i % 3 == 1 ? SETTA : SETTB);
         stone(S, s * (r + 4.6), .6, c * (r + 4.6), 6, 4, 3, a + .3, -1.15, i % 2 == 0 ? SETTB : SETTA);
      }
      S.bone("trunk", null, v(0, 4, 0));
      // his body: seven courses of masonry, like a pier that has been leaned on
      double[][] girth = {{15.4, -14}, {16.6, -6}, {17.6, 2}, {18, 10}, {17.6, 18}, {16.6, 26}, {14.4, 33}, {10, 39}};
      S.disc(v(0, 8, 0), v(0, 1, 0), 14.4, 44, 6, DARKS);
      S.disc(v(0, 34, -1), v(0, 1, 0), 11.5, 8, 6, DARKS);
      for (int k = 0; k + 1 < girth.length; k++) {
         int n = 11;
         for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * (i + (k & 1) * .5) / n, c = Math.cos(a), s = Math.sin(a), out = .8 * hash(i, k, 5) - .3, r0 = girth[k][0] + out, r1 = girth[k + 1][0] + out;
            S.bar(v(s * r0, girth[k][1] + .3, c * r0 * .8), v(s * r1, girth[k + 1][1] - .3, c * r1 * .8), v(c, 0, -s), 2 * Math.PI * Math.max(r0, r1) / n * .9, 5, hewn(i, k, 6));
         }
      }
      for (int i = 0; i < 13; i++) {
         // moss runs down from his shoulders
         double a = i * 2.39996, c = Math.cos(a), s = Math.sin(a), y = 34 - 5 * hash(i, 1, 8), l = 6 + 11 * hash(i, 2, 8);
         S.bar(v(s * 16.6, y, c * 13.6), v(s * 19, y - l, c * 15.8), v(c, 0, -s), 3.4 + 2.4 * hash(i, 3, 8), 1.4, i % 3 == 0 ? MOSSD : MOSS);
      }
      // the shoulders, two worn capitals
      for (int q = -1; q <= 1; q += 2) {
         stone(S, q * 16, 36, -1, 13, 11, 15, .1 * q, .1, HEWN);
         stone(S, q * 16.6, 42.6, -1.4, 11, 3, 13, .2 * q, .06, HEWNL);
         stone(S, q * 12, 30, 9, 8, 7, 6, .3 * q, .2, HEWND);
      }
      // what has grown on his back: a piece of the bridge itself
      S.bone("back", "trunk", v(0, 36, -8));
      for (int i = -3; i <= 3; i++) {
         double y = 46.6 - i * i * .85;
         stone(S, i * 6.4, y, -9, 6.2, 5, 13, 0, 0, hewn(i, 1, 9));
         stone(S, i * 6.4, y + 3.2, -9, 6, 1.6, 12.4, 0, 0, i % 2 == 0 ? SETTA : SETTC);
         stone(S, i * 6.4, y - 5, -9.6, 6, 5.4, 10, 0, .06 * i, hewn(i, 2, 9));
         stone(S, i * 6.2, y - 11.4, -11, 6, 7.4, 7, 0, .12, hewn(i, 3, 9));
         if (i != 1) {
            stone(S, i * 6.4, y + 6.4, -14.6, 6, 5.4, 2.8, 0, -.05, hewn(i, 4, 9));
            stone(S, i * 6.4, y + 9.6, -14.6, 6.4, 1.6, 4, 0, -.05, HEWNL);
         }
      }
      for (int q = -1; q <= 1; q += 2) {
         stone(S, q * 21, 45, -13.6, 5.6, 15, 5.6, .12 * q, 0, HEWNL);
         stone(S, q * 21, 53, -13.6, 7, 1.8, 7, .12 * q, 0, HEWN);
      }
      for (int i = 0; i < 9; i++) S.bar(v(-19 + i * 4.8, 48.6 - 5 * hash(i, 1, 12), -15.8), v(-19 + i * 4.8, 36 - 8 * hash(i, 2, 12), -17), v(1, 0, 0), 2.6, 1, i % 2 == 0 ? MOSS : MOSSD);
      // a crooked lamp, still burning
      S.limb(v(21, 53, -13.6), v(18.6, 62, -12.4), 1.6, BANDI); S.limb(v(18.6, 62, -12.4), v(14.4, 63, -9.6), 1.4, BANDI);
      S.bone("lamp", "back", v(14.4, 62.6, -9.6));
      S.box(12.4, 56, -11.6, 16.4, 61, -7.6, COINL); S.box(12, 61, -12, 16.8, 62.2, -7.2, BANDI); S.box(12, 55, -12, 16.8, 56, -7.2, BANDI);
      for (int k = 0; k < 4; k++) { double x = k < 2 ? 12.3 : 16.5, z = k % 2 == 0 ? -11.7 : -7.5; S.box(x - .5, 56, z - .5, x + .5, 61, z + .5, BANDI); }
      // and a small pine
      S.bone("pine", "back", v(-15, 48, -8));
      S.limb(v(-15, 46, -8), v(-16, 60, -8.6), 1.6, WOODB);
      for (int k = 0; k < 4; k++) for (int i = 0; i < 6; i++) { double a = Math.PI * 2 * (i + k * .5) / 6, r = 7.4 - k * 1.6, y = 52 + k * 3.6; S.bar(v(-15.6 - k * .15, y + 1.6, -8.4), v(-15.6 + Math.sin(a) * r, y - 1.6, -8.4 + Math.cos(a) * r), v(Math.cos(a), 0, -Math.sin(a)), 4.2 - k * .7, 1.1, k % 2 == 0 ? NEEDLE : MOSSD); }
      S.shard(v(-16, 62, -8.6), v(-16.2, 68, -8.8), 2, NEEDLE);
      // the toll box on its chain
      S.bone("box", "trunk", v(0, 32, 13));
      for (int q = -1; q <= 1; q += 2) for (int i = 0; i < 5; i++) { double t = i / 5.0; S.limb(v(q * (12 - 7.4 * t), 38 - 13 * t, 9 + 7 * t), v(q * (12 - 7.4 * (t + .17)), 38 - 13 * (t + .17), 9 + 7 * (t + .17)), i % 2 == 0 ? 1.7 : 1.2, BANDI); }
      S.box(-6, 14, 14.4, 6, 24, 21, WOODB); S.box(-6.6, 23.4, 14, 6.6, 25.6, 21.6, WOODL);
      for (int q = -1; q <= 1; q++) S.box(q * 4.6 - .9, 13.6, 14, q * 4.6 + .9, 24, 21.6, BANDI);
      S.box(-2.6, 25.5, 17, 2.6, 25.9, 18.4, DARKS); S.disc(v(0, 19, 21.6), v(0, 0, 1), 2, 1, 6, COIN);
      // the head, sunk between the shoulders
      S.bone("head", "trunk", v(0, 36, 7));
      stone(S, 0, 40, 11, 17, 13, 13, 0, .04, HEWN);
      stone(S, 0, 46.8, 10.4, 15, 3.4, 12, 0, .08, HEWNL);
      stone(S, 0, 49, 9, 11, 2.2, 9, .1, .1, MOSS); stone(S, -5, 47.6, 15, 6, 2, 4, .2, .3, MOSS);
      for (int q = -1; q <= 1; q += 2) {
         stone(S, q * 4.9, 45.2, 17.8, 8.6, 3.6, 4.6, 0, .25, HEWND);
         S.disc(v(q * 4.6, 41.4, 17.7), v(q * .08, 0, 1), 3.4, 1, 7, DARKS);
         S.disc(v(q * 4.6, 41.4, 18.3), v(q * .08, 0, 1), 2.7, 1, 7, COIN); S.disc(v(q * 4.6, 41.4, 18.8), v(q * .08, 0, 1), 1.6, .6, 6, COINL);
         stone(S, q * 9.8, 41, 9, 3.4, 8, 6, .5 * q, .2, HEWND);
         S.bar(v(q * 8.6, 36, 16), v(q * 9.4, 27 - q, 17), v(1, 0, 0), 3, 1.4, MOSS);
      }
      // a corbel for a nose
      stone(S, 0, 39.4, 19.4, 5, 4, 5.4, 0, .1, HEWNL); stone(S, 0, 37.4, 18.8, 4, 2.4, 3.6, 0, 0, HEWN);
      S.box(-6.8, 33.8, 13, 6.8, 36, 17.7, DARKS);
      S.bone("jaw", "head", v(0, 34.6, 9));
      stone(S, 0, 31.6, 12, 15.4, 4.6, 12.4, 0, 0, HEWND);
      for (int i = -2; i <= 2; i++) stone(S, i * 2.9, 34.4 + (i & 1), 17, 2.3, 3, 2, 0, 0, i == 1 ? COIN : HEWNL);
      for (int i = -3; i <= 3; i++) S.bar(v(i * 2, 30, 17.2), v(i * 2.2, 23 - 3 * hash(i, 1, 13) + Math.abs(i), 19.4), v(1, 0, 0), 2, 1.2, i % 2 == 0 ? MOSS : MOSSD);
      arm(S, 1);
      arm(S, -1);
   }

   /** Upper arm, forearm and a hand like a door. Left is +x. */
   private static void arm(Sculpt S, int q) {
      String side = q > 0 ? "L" : "R";
      S.bone("arm" + side, "trunk", v(q * 19, 36, 0));
      for (int i = 0; i < 3; i++) {
         double t = i / 3.0;
         stone(S, q * (21 + 7 * t), 32.6 - 13.5 * t, -.6 - 1.2 * t, 10.6 - i * .4, 6, 11 - i * .4, .15 * q * i, .1 * i, hewn(i, q, 15));
      }
      S.bone("fore" + side, "arm" + side, v(q * 27, 19, -2));
      double[] e = v(q * 27, 18, -2), w = v(q * 26, 8.4, 13);
      for (int i = 0; i < 4; i++) {
         double[] a = mix(e, w, i / 4.0 + .01), b = mix(e, w, (i + 1) / 4.0 - .01);
         S.bar(a, b, v(1, 0, 0), 11.4 + i * .5, 11 + i * .4, q < 0 && i == 1 ? VERM : q < 0 && i == 2 ? CHALK : hewn(i, q, 16));
      }
      S.bar(v(q * 30, 21, -5), v(q * 31, 11, 8), v(0, 0, 1), 5, 1.4, MOSS);
      if (q < 0) {
         // the stump of an older bar, chained to him
         for (int i = 0; i < 3; i++) S.bar(v(-33.4, 25 - i * 5.4, -9 + i * 5.6), v(-33.4, 20 - i * 5.4, -3.6 + i * 5.6), v(1, 0, 0), 2.8, 2.8, i % 2 == 0 ? VERM : CHALK);
      }
      S.bone("hand" + side, "fore" + side, w);
      stone(S, q * 26, 5.4, 18, 14.4, 6, 11.4, 0, .1, HEWN);
      stone(S, q * 26, 8.8, 17.4, 11, 1.8, 8.4, 0, .1, HEWNL);
      for (int i = 0; i < 4; i++) {
         double x = q * 26 + (i - 1.5) * 3.7;
         stone(S, x, 4.8, 25.4, 3.3, 4, 5.4, (i - 1.5) * .06, .1, hewn(i, q, 17));
         stone(S, x + (i - 1.5) * .5, 3, 30, 3, 3.4, 4.8, (i - 1.5) * .1, .3, i % 2 == 0 ? HEWND : HEWN);
      }
      stone(S, q * 17.6, 4.4, 20, 4, 4, 7.6, -.5 * q, .1, HEWND);
   }

   // ---------------------------------------------------------------- the creatures

   /** A badger of paving stones; the ball it rolls in; the heap it sleeps as. */
   private static void sett(Sculpt S) {
      S.bone("body", null, v(0, 8, 0));
      S.box(-5, 4.4, -8, 5, 10, 7, DARKS);
      for (int row = 0; row < 5; row++) for (int i = -1; i <= 1; i++) {
         double z = -8.4 + row * 3.7, rise = 1.2 * Math.sin((row + .6) * .62);
         stone(S, i * 4.5, 10.4 + rise - Math.abs(i) * 1.6, z, 4.2, 2.6, 4.1, 0, 0, (row + i & 1) == 0 ? SETTA : (row * 3 + i) % 4 == 0 ? SETTC : SETTB);
         if (i != 0) S.box(i * 6.4 - 1.2, 4 + .6 * hash(row, i, 21), z - 1.9, i * 6.4 + 1.2, 8.8 + rise * .6, z + 1.9, (row + i & 1) == 0 ? SETTB : SETTA);
      }
      stone(S, 2.6, 12.9, -1.2, 5.4, 1, 5.2, .2, 0, MOSS); stone(S, -2, 12.6, 3.2, 4, 1, 3.4, -.3, 0, MOSSD);
      S.bone("tail", "body", v(0, 9, -9));
      stone(S, 0, 8.6, -12, 3.6, 2, 5.6, 0, 0, SETTB); stone(S, 0, 8.4, -15.6, 2.4, 1.6, 3, 0, 0, SETTC);
      S.bone("head", "body", v(0, 8.4, 6));
      S.box(-4, 4.8, 6, 4, 11.4, 12, SETTB); S.box(-3, 4.6, 12, 3, 9, 16, SETTB); S.box(-1.4, 9, 5.8, 1.4, 11.8, 12.4, QUARTZ); S.box(-1.2, 7, 12, 1.2, 9.4, 16.4, QUARTZ);
      S.box(-1.4, 6.4, 16, 1.4, 8.6, 17.4, DARKS);
      for (int q = -1; q <= 1; q += 2) { S.box(q * 3.4 - .8, 8.4, 11.4, q * 3.4 + .8, 9.8, 12.5, EMBERE); S.box(q * 3.8 - 1.2, 11, 7, q * 3.8 + 1.2, 13.2, 9, SETTC); S.box(q * 4.1 - .3, 6, 7, q * 4.1 + .3, 8, 14, QUARTZ); }
      S.bone("jaw", "head", v(0, 5, 8));
      S.box(-2.6, 3.4, 9, 2.6, 4.7, 15.4, DARKS); for (int q = -1; q <= 1; q += 2) S.box(q * 1.9 - .4, 4.6, 14.4, q * 1.9 + .4, 5.8, 15.3, QUARTZ);
      for (int i = 0; i < 4; i++) {
         double x = i % 2 == 0 ? 4.6 : -4.6, z = i < 2 ? 4.6 : -5.6;
         S.bone("leg" + i, "body", v(x, 5.4, z));
         S.box(x - 1.8, 1.4, z - 1.8, x + 1.8, 5.8, z + 1.8, SETTB); S.box(x - 2.1, 0, z - 1.8, x + 2.1, 1.6, z + 2.8, DARKS);
         for (int k = -1; k <= 1; k++) S.box(x + k * 1.3 - .4, 0, z + 2.8, x + k * 1.3 + .4, .9, z + 4.4, QUARTZ);
      }
      S.bone("ball", null, v(0, 8.4, 0));
      S.disc(v(0, 8.4, 0), v(1, 0, 0), 6.2, 10, 6, DARKS);
      for (int i = 0; i < 9; i++) for (int k = -1; k <= 1; k++) {
         double a = Math.PI * 2 * (i + (k & 1) * .5) / 9, c = Math.cos(a), s = Math.sin(a), r = k == 0 ? 7.2 : 6;
         S.bar(v(k * 5 - 2.4, 8.4 + c * r, s * r), v(k * 5 + 2.4, 8.4 + c * (k == 0 ? r : r - k), s * (k == 0 ? r : r - k)), v(0, -s, c), 4.7, 2.4, k == 0 && i % 9 < 2 ? QUARTZ : (i + k & 1) == 0 ? SETTA : (i * 5 + k) % 7 == 0 ? MOSS : SETTB);
      }
      S.bone("heap", null, v(0, 0, 0));
      for (int i = 0; i < 17; i++) {
         double a = i * 2.39996, r = i < 9 ? 8.4 : i < 14 ? 4.6 : 1.4, y = i < 9 ? 1.4 : i < 14 ? 4 : 6.4;
         stone(S, Math.sin(a) * r, y, Math.cos(a) * r, 5, 2.8, 4.6, a, .25 * hash(i, 1, 23), i % 5 == 4 ? SETTC : i % 2 == 0 ? SETTA : SETTB);
      }
      stone(S, 1, 8, 0, 4.4, 1, 4, .3, .1, MOSS);
   }

   /** A rain spout with wings. It sits; its feet are at 0. */
   private static void gutterling(Sculpt S) {
      S.bone("body", null, v(0, 6, -1));
      S.limb(v(0, 5, -3), v(0, 14, 1.6), 7.4, GUT); S.box(-4.6, 2.6, -6, 4.6, 8, 1, GUT); S.bar(v(0, 6, 1), v(0, 14.6, 4.6), v(1, 0, 0), 6, 2, GUTD);
      for (int i = 0; i < 5; i++) stone(S, 0, 6 + i * 2.5, -6.2 + i * 1.3, 2.2, 2.6, 2.4, 0, .5, GUTD);
      for (int q = -1; q <= 1; q += 2) {
         String side = q > 0 ? "L" : "R";
         S.bone("leg" + side, "body", v(q * 4, 5, -2));
         S.limb(v(q * 4.6, 5, -3.4), v(q * 5.6, 6.4, 3), 3.8, GUT); S.limb(v(q * 5.6, 6.2, 3), v(q * 5, 1, .6), 2.6, GUTD);
         for (int k = -1; k <= 1; k++) S.limb(v(q * 5 + k * 1.2, .7, .8), v(q * 5 + k * 1.9, .6, 4.6), 1.2, GUTD);
         S.bone("arm" + side, "body", v(q * 3.6, 12.6, 2.4));
         S.limb(v(q * 3.8, 12.6, 2.4), v(q * 4.6, 7, 4), 2.4, GUT); S.limb(v(q * 4.6, 7, 4), v(q * 2.6, 1.2, 5.6), 2, GUTD);
         for (int k = -1; k <= 1; k++) S.limb(v(q * 2.6 + k, 1, 5.8), v(q * 2.6 + k * 1.5, .5, 8.6), 1, GUTD);
         S.bone("wing" + side, "body", v(q * 2.6, 13.4, -1.4));
         double[] sh = v(q * 2.6, 13.4, -1.4), el = v(q * 10, 21, -4.4);
         S.limb(sh, el, 2, GUTD);
         double[][] tips = {{16, 26}, {19, 18}, {16, 10}};
         S.bar(mix(sh, el, .15), v(q * 7.4, 7.4, -4.6), v(1, 0, 0), 5.4, .9, GUT); S.bar(mix(sh, el, .62), v(q * 11, 9.4, -5), v(1, 0, 0), 5.2, .9, GUT);
         S.bone("tip" + side, "wing" + side, el);
         for (int k = 0; k < 3; k++) {
            double[] t = v(q * tips[k][0], tips[k][1], -5.4);
            S.limb(el, t, 1.3, GUTD);
            if (k < 2) { double[] n = v(q * tips[k + 1][0], tips[k + 1][1], -5.4); for (int j = 1; j <= 3; j++) { double[] a = mix(el, t, j / 3.2), b = mix(el, n, j / 3.2); S.bar(a, b, norm(sub(t, el)), 3.7, .8, j == 3 ? VERDI : GUT); } }
         }
         S.shard(el, v(q * 10.6, 24.6, -4.6), 1.4, GUTD);
      }
      S.bone("tail", "body", v(0, 5, -6));
      S.limb(v(0, 5, -5), v(1, 3, -10), 2.6, GUT); S.limb(v(1, 3, -10), v(4, 4, -13.6), 2, GUTD); S.shard(v(4, 4, -13.6), v(7.6, 8, -14.6), 2.6, GUTD);
      S.bone("neck", "body", v(0, 14, 2));
      S.limb(v(0, 13.4, 1.6), v(0, 18, 5.4), 4.6, GUT); S.limb(v(0, 17.6, 5), v(0, 19.4, 9.6), 4.4, GUTD);
      S.bar(v(0, 15.4, 6.8), v(0, 18, 10), v(1, 0, 0), 2.6, 1.2, VERDI); S.bar(v(0, 11, 5.6), v(0, 15.6, 6.8), v(1, 0, 0), 2.2, 1, VERDI);
      S.bone("head", "neck", v(0, 19.4, 9));
      S.box(-3.4, 17.4, 8.6, 3.4, 22.8, 13.4, GUT); S.ring(v(0, 19.4, 14.6), v(0, 0, 1), 2.7, 1.6, 3.4, 8, GUTD, 0); S.disc(v(0, 19.4, 13.6), v(0, 0, 1), 2.2, .8, 5, DARKS);
      for (int q = -1; q <= 1; q += 2) { S.disc(v(q * 2.2, 22.2, 12.8), v(q * .5, .25, 1), 1.2, 1, 5, EMBERE); S.shard(v(q * 2.8, 22, 10), v(q * 5.6, 27, 6.4), 2, GUTD); S.box(q * 2.2 - 1.5, 23, 11.8, q * 2.2 + 1.5, 24, 14.2, GUTD); }
      S.bone("drip", "head", v(0, 17, 15.4));
      S.box(-.5, 15.4, 15, .5, 17, 16, WATER);
   }

   // ---------------------------------------------------------------- the fight's things

   /** The toll bar: from its post on the east it lies over the way, west. */
   private static void bar(Sculpt S) {
      S.box(-3, 0, -3, 3, 22, 3, WOODB); S.box(-3.6, 21, -3.6, 3.6, 23, 3.6, BANDI); S.box(-3.6, 8, -3.6, 3.6, 10, 3.6, BANDI);
      S.bone("pole", null, v(0, 17, 0));
      for (int i = 0; i < 12; i++) S.box(-6 - i * 14, 15.4, 3.4, -6 - (i + 1) * 14, 18.8, 6.8, i % 2 == 0 ? VERM : CHALK);
      S.box(-6, 15.4, 3.4, 16, 18.8, 6.8, WOODB); S.box(13, 11, 1, 23, 22, 9, DARKS); S.box(12.6, 15.8, .8, 23.4, 17.8, 9.4, BANDI);
      S.disc(v(0, 17, 7), v(0, 0, 1), 3, 1.4, 6, BANDI);
      for (int i = 0; i < 9; i++) S.limb(v(-24 - i * 16, 15.4, 5), v(-24 - i * 16, 10.6, 5), .8, BANDI);
   }

   /** A piece of parapet, four stones long; it lies along x and falls towards +z. */
   private static void wall(Sculpt S) {
      for (int i = 0; i < 4; i++) {
         double x = (i - 1.5) * 16;
         S.bone("s" + i, null, v(x, 0, 5));
         for (int row = 0; row < 3; row++) for (int k = 0; k < 2; k++) S.box(x - 8 + k * 8 + .2, row * 4.7, -5, x - 8 + k * 8 + 7.8, row * 4.7 + 4.5, 5, (row + k + i) % 4 == 0 ? HEWNL : (row * 2 + k + i) % 3 == 0 ? MOSSD : HEWND);
      }
   }

   /** An arch as it lets go: three lumps across, five along, 15 long. Its south end is at +7.5, its road at 0. */
   private static void arch(Sculpt S) {
      for (int k = 0; k < 5; k++) for (int i = 0; i < 3; i++) {
         int n = k * 3 + i;
         double x = (i - 1) * 69, z = (k - 2) * 48, deep = k == 2 ? 44 : k % 4 == 0 ? 96 : 58;
         S.bone("lump" + n, null, v(x, -deep / 2, z));
         S.box(x - 31, -deep + 6, z - 20, x + 31, -8, z + 20, DARKS);
         for (int a = 0; a < 4; a++) for (int b = 0; b < 3; b++) {
            double px = x - 34 + a * 17, pz = z - 24 + b * 16;
            S.box(px + .4, -9 + 1.6 * hash(a + n, b, 31), pz + .4, px + 16.6, 0, pz + 15.6, hash(a, b, n) > .7 ? MOSS : hash(a, b, n + 9) > .5 ? SETTA : SETTB);
         }
         int rows = (int)Math.round((deep - 10) / 11);
         for (int r = 0; r < rows; r++) for (int s = -1; s <= 1; s += 2) {
            double y = -10 - r * 11;
            S.box(x - 34 + 3 * hash(r, s, n), y - 10.4, s * 21 + z - 3.4, x + 34 - 3 * hash(r, s, n + 4), y, s * 21 + z + 3.4, hewn(r, s, n));
            if (i - 1 == s) S.box(x + s * 32 - 3.4, y - 10.4, z - 22, x + s * 32 + 3.4, y, z + 22, hewn(r, s, n + 2));
         }
         S.box(x - 28, -deep, z - 18 , x + 28, -deep + 8, z + 18, HEWNL);
      }
   }

   private static void coins(Sculpt S) {
      for (int q = -1; q <= 1; q += 2) {
         S.bone(q < 0 ? "one" : "two", null, v(0, 0, 0));
         S.disc(v(0, 4, 0), v(0, 0, 1), 4, 1.2, 8, COIN); S.disc(v(0, 4, 0), v(0, 0, 1), 2.4, 1.8, 6, COINL);
      }
   }

   private static void horse(Sculpt S) {
      S.bone("rock", null, v(0, 0, 0));
      for (int q = -1; q <= 1; q += 2) for (int i = -3; i <= 2; i++) S.limb(v(q * 1.4, .4 + i * i * .13, i * 1.2), v(q * 1.4, .4 + (i + 1) * (i + 1) * .13, (i + 1) * 1.2), .6, VERM);
      S.box(-1.3, 3.2, -2.4, 1.3, 5.4, 2.2, WOODL);
      for (int i = 0; i < 4; i++) S.limb(v(i % 2 == 0 ? 1 : -1, 3.6, i < 2 ? 1.6 : -1.9), v(i % 2 == 0 ? 1.4 : -1.4, .8, i < 2 ? 2.3 : -2.5), .8, WOODL);
      S.limb(v(0, 4.8, 1.8), v(0, 7.4, 3.2), 1.7, WOODL); S.bar(v(0, 7.8, 2.8), v(0, 6.6, 5.2), v(1, 0, 0), 1.5, 1.5, WOODL); S.limb(v(0, 5, -2.2), v(0, 3.2, -3.8), .8, CHALK);
      for (int i = 0; i < 4; i++) S.box(-.4, 5.4 + i * .8, 1 + i * .4, .4, 6.5 + i * .8, 2 + i * .4, CHALK);
      S.box(-1.5, 5.2, -1.2, 1.5, 5.7, 1, VERM); for (int q = -1; q <= 1; q += 2) S.box(q * .8 - .2, 7.2, 3.8, q * .8 + .2, 7.6, 4.2, DARKS);
   }

   // ---------------------------------------------------------------- what always stands there

   private static void hall(Sculpt S) {
      // over the door of the tower: an open hand of stone, and a coin in it
      S.bone("root", null, null);
      S.blocksAt(0, 0, 0, 0);
      double y = 9.2, z = -34.35;
      S.at(0, y, z, 0, 1.6);
      stone(S, 0, 3, 1, 26, 3, 8, 0, 0, HEWNL); stone(S, 0, 0, 0, 20, 3, 6, 0, 0, HEWND);
      stone(S, 0, 11, 2, 16, 14, 6, 0, .1, HEWNL);
      for (int i = 0; i < 4; i++) { double x = (i - 1.5) * 4.2, l = i == 0 || i == 3 ? 8 : 10.4; S.bar(v(x, 17.6, 2.6), v(x * 1.18, 17.6 + l * .6, 4), v(1, 0, 0), 3.6, 4, HEWN); S.bar(v(x * 1.18, 17.6 + l * .6, 4), v(x * 1.26, 17.6 + l, 7), v(1, 0, 0), 3.3, 3.6, HEWNL); }
      S.bar(v(-8, 8, 3), v(-13.6, 14, 6), v(0, 0, 1), 4.6, 4.4, HEWN); S.bar(v(-13.6, 14, 6), v(-13.8, 19, 7.4), v(1, 0, 0), 3.8, 3.8, HEWNL);
      S.disc(v(0, 11.6, 6.4), v(0, .1, 1), 5.4, 1.6, 10, COIN); S.disc(v(0, 11.6, 7), v(0, .1, 1), 3.2, 1.6, 8, COINL);
      S.at(0, 0, 0, 0, 1);
      // banners: two long ones on the tower, two where the bridge begins
      double[][] rags = {{-5.6, 17, -34.3, 9, 1.5}, {5.6, 17, -34.3, 9, 1.5}, {-6, 3.6, 28.66, 2.6, .8}, {6, 3.6, 28.66, 2.6, .8}};
      for (int i = 0; i < RAGS; i++) {
         double[] r = rags[i];
         S.at(r[0], r[1], r[2], i < 2 ? 0 : 180, 1);
         double w = r[4] * 16, l = r[3] * 16;
         S.bone("root", null, null);
         S.limb(v(-w * .62, 1, 1), v(w * .62, 1, 1), 1.8, BANDI);
         S.bone("rag" + i, null, v(0, 0, 1));
         int parts = i < 2 ? 6 : 3;
         for (int k = 0; k < parts; k++) {
            if (k > 0) S.bone("rag" + i + k, k == 1 ? "rag" + i : "rag" + i + (k - 1), v(0, -l * k / parts, 1));
            double a = -l * k / parts, b = -l * (k + 1) / parts;
            S.box(-w / 2, b, .5, w / 2, a, 1.5, VERM); S.box(-w / 2 - .1, b, .4, -w / 2 + w * .1, a, 1.6, CHALK); S.box(w / 2 - w * .1, b, .4, w / 2 + .1, a, 1.6, CHALK);
            if (k == (i < 2 ? 2 : 1)) S.disc(v(0, (a + b) / 2, 1.4), v(0, 0, 1), w * .3, .8, 8, COIN);
            if (k == parts - 1) for (int t = -1; t <= 1; t++) S.shard(v(t * w * .32, b + 1, 1), v(t * w * .32, b - w * .28, 1), w * .22, VERM);
         }
      }
      // the sign on the south bank: a hand, and a coin
      S.bone("root", null, null);
      S.at(4.2, 0, 31.4, 172, 1);
      S.limb(v(0, 0, 0), v(1, 34, 0), 3, WOODB); S.box(-10, 20, 1.4, 12, 34, 3.4, WOODL); S.box(-11, 33, 1, 13, 35, 3.8, WOODB); S.disc(v(5.6, 27, 3.6), v(0, 0, 1), 3.6, 1, 8, COIN);
      S.box(-7.6, 22.6, 3.3, -2.4, 27, 4, VERM); for (int i = 0; i < 4; i++) S.box(-7.6 + i * 1.4, 27, 3.3, -6.6 + i * 1.4, 30.4 - (i % 3 == 0 ? 1 : 0), 4, VERM); S.box(-2.6, 24, 3.3, -.8, 27.4, 4, VERM);
      cart(S, 0, -3.4, 20.2, 24);
      cart(S, 1, 3.4, -7.6, 160);
      shelf(S, 0);
      shelf(S, 1);
      broken(S);
      for (int i = 0; i < BIRDS; i++) {
         S.at(0, -30, 0, 0, 1);
         S.bone("bird" + i, null, v(0, 0, 0));
         S.limb(v(0, 0, -5), v(0, .6, 5), 2.4, BIRDW); S.box(-1.2, 0, 4.6, 1.2, 2, 7.6, BIRDW); S.box(-.4, .5, 7.6, .4, 1.2, 9.6, COIN); S.box(-2, 0, -8, 2, .7, -4.6, BIRDG);
         for (int q = -1; q <= 1; q += 2) {
            S.bone("bird" + i + (q < 0 ? "R" : "L"), "bird" + i, v(q, .8, 0));
            S.box(q, .4, -2, q * 9, 1.1, 3, BIRDW); S.box(q * 9, .4, -2, q * 16, 1.1, 1.6, BIRDG);
         }
      }
   }

   /** A cart on its side; its wheel still turns when the wind blows. */
   private static void cart(Sculpt S, int n, double x, double z, double turn) {
      S.at(x, 0, z, turn, 1);
      S.bone("cart" + n, null, v(0, 0, 0));
      for (int i = 0; i < 6; i++) { S.box(-9.6, i * 4, -18, -8, i * 4 + 3.6, 18, i % 2 == 0 ? WOODB : WOODL); S.box(-8, .4, -17 + i * 6, 8, 2, -12 + i * 6, WOODB); }
      for (int q = -1; q <= 1; q += 2) { S.box(-8, 0, q * 17 - 1, 8, 22, q * 17 + 1, WOODB); S.limb(v(-9, 8 + q * 6, 18), v(-10, 5 + q * 7, 42), 2.4, WOODL); }
      S.limb(v(-9, 12, -4), v(-17, 12, -4), 2, BANDI);
      for (int i = 0; i < 5; i++) stone(S, 14 + 7 * hash(i, n, 41), 2.4, -14 + i * 7, 6, 4.8, 6, i, .2, i % 2 == 0 ? SETTC : CLAYP);
      S.bone("wheel" + n, "cart" + n, v(-15, 12, -4));
      S.ring(v(-15, 12, -4), v(1, 0, 0), 10.6, 2, 2.4, 12, WOODB, 0); S.ring(v(-15, 12, -4), v(1, 0, 0), 11.8, .8, 2, 12, BANDI, 0); S.disc(v(-15, 12, -4), v(1, 0, 0), 2.6, 3.4, 6, BANDI);
      for (int i = 0; i < 4; i++) { double a = Math.PI * i / 4; S.limb(v(-15, 12 + Math.cos(a) * 10, -4 + Math.sin(a) * 10), v(-15, 12 - Math.cos(a) * 10, -4 - Math.sin(a) * 10), 1.4, WOODL); }
   }

   /** Everything he was ever given by those who had no coin. */
   private static void shelf(Sculpt S, int arrangement) {
      int s = GateE3Bridge.stair(arrangement);
      S.bone("shelf" + arrangement, null, v(0, 0, 0));
      double y = -4.5, z = GateE3Bridge.PIERS[1] - 1;
      // a boot
      S.at(-s * 4, y, z, 20, 1); S.box(-2, 0, -3, 2, 9, 1, LEATH); S.box(-2, 0, 1, 2, 3.4, 5, LEATH); S.box(-2.3, 8, -3.3, 2.3, 10, 1.3, WOODL);
      // a kettle
      S.at(-s * 3.1, y, z, -30, 1); S.disc(v(0, 3.4, 0), v(0, 1, 0), 4.2, 6, 7, IRONP); S.disc(v(0, 6.8, 0), v(0, 1, 0), 2.6, 1.2, 6, BANDI); S.limb(v(4, 3, 0), v(7, 6.4, 0), 1.3, IRONP); S.ring(v(0, 7, 0), v(0, 0, 1), 4, .7, .7, 10, BANDI, 0);
      // a crown
      S.at(-s * 2.2, y, z, 10, 1); S.ring(v(0, 1.4, 0), v(0, 1, 0), 3.8, .8, 2.6, 10, COIN, 0); for (int i = 0; i < 5; i++) { double a = Math.PI * 2 * i / 5; S.shard(v(Math.sin(a) * 3.8, 2.4, Math.cos(a) * 3.8), v(Math.sin(a) * 4.2, 6, Math.cos(a) * 4.2), 1.3, COIN); }
      // spectacles, a flute, a jug
      S.at(-s * 1.4, y, z, 0, 1); for (int q = -1; q <= 1; q += 2) { S.ring(v(q * 2.2, 2, 2), v(0, 0, 1), 1.7, .5, .5, 8, BANDI, 0); S.limb(v(q * 3.8, 2.4, 2), v(q * 3.6, 1.2, -2.4), .5, BANDI); } S.limb(v(-.6, 2.2, 2), v(.6, 2.2, 2), .5, BANDI);
      S.at(-s * .75, y, z, 60, 1); S.limb(v(0, .7, -6), v(0, .7, 6), 1.4, WOODL);
      S.at(s * 1.25, y, z, 0, 1); S.disc(v(0, 3, 0), v(0, 1, 0), 3.2, 6, 6, CLAYP); S.disc(v(0, 7, 0), v(0, 1, 0), 1.8, 2.4, 6, CLAYP); S.ring(v(3.4, 4, 0), v(0, 0, 1), 1.9, .8, .8, 7, CLAYP, 0);
      // the candle beside the best place
      S.at(s * .7, y, z, 0, 1); S.disc(v(0, .4, 0), v(0, 1, 0), 2.4, .8, 6, COIN); S.box(-1, .8, -1, 1, 5, 1, WAXC); S.limb(v(0, 5, 0), v(0, 5.6, 0), .3, DARKS); S.shard(v(0, 5.4, 0), v(0, 8, 0), 1.2, FLAME);
   }

   /** Other bridges that have let go already: they go paler the farther they are. */
   private static void broken(Sculpt S) {
      S.at(0, 0, 0, 0, 16);
      S.bone("broken", null, v(0, 0, 0));
      for (int n = 0; n < BROKEN.length; n++) {
         double x = BROKEN[n][0], lift = n * 2.5 - 1;
         for (int side = 1; side >= -1; side -= 2) {
            double from = side > 0 ? 33 : -40, reach = 72 * BROKEN[n][side > 0 ? 1 : 2];
            for (double at = 0; at < reach; at += 6) {
               double z = from - side * at, thick = 4 + 5 * Math.abs(Math.sin(at / 18.0 * Math.PI)) * (at + 6 < reach ? 1 : .5);
               S.box(x - 5, lift - (9 - thick), z - 3, x + 5, lift, z + 3, at + 6 < reach ? FARS : FARM);
               for (int q = -1; q <= 1; q += 2) if (hash((int)at, n, q) > .3) S.box(x + q * 5 - .5, lift, z - 3, x + q * 5 + .5, lift + 1.2, z + 3, FARS);
            }
            if (reach > 20) S.box(x - 5.5, lift - 60, from - side * 18 - 3, x + 5.5, lift - 3, from - side * 18 + 3, FARS);
            if (reach > 36) S.box(x - 5.5, lift - 60, from - side * 36 - 3, x + 5.5, lift - 3, from - side * 36 + 3, FARS);
         }
      }
   }
}
