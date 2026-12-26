package com.sololeveling;

import java.util.List;

/**
 * What is carved in The Last Lamp (docs/gates/e1-last-lamp.md, section 5). Wick is drawn from the concept
 * (tools/GateConceptE1.java) with the same numbers. Creatures have two shapes: one of fog, grey with pale eyes, and one in
 * the light, in true colours that shine by themselves, so that a hunter sees at a glance which can be hurt.
 */
final class GateE1Shapes extends Sculpt {
   private static final double L = 0.6;
   private static final Mat TALLOW = mat(CLOTH, L, .35, 0xe6d8b4, 0xd8c8a2, 0xf0e4c6), TALLOWD = mat(CLOTH, L, .3, 0xb8a47c, 0xa8946c, 0xc2ae86), OILS = mat(CLOTH, L, .55, 0x2b3f49, 0x24353e, 0x344b56),
      OCHRE = mat(CLOTH, L, .4, 0xc89030, 0xb68028, 0xd8a040), FELT = mat(CLOTH, L, .1, 0x23262b, 0x1d1f24, 0x2a2e34), BRASSL = mat(METAL, L, 1, 0xc99a44, 0xb88a38, 0xdaac54), BRONZEL = mat(METAL, L, .8, 0x8a6430, 0x7a5828, 0x9a723a),
      LEATHERL = mat(CLOTH, L, .15, 0x5b3a26, 0x4e3120, 0x67442e), STEELL = mat(METAL, L, 1, 0xaab0b8, 0x9ba1aa, 0xbcc2c9), TAR = mat(CLOTH, L, .2, 0x2c4464, 0x253a56, 0x365074), KERCHIEF = mat(CLOTH, L, .1, 0xb03428, 0x9c2c22, 0xc04034),
      ROPEL = mat(CLOTH, L, .05, 0xb89a68, 0xa68a5a, 0xc8aa78), GREENP = mat(PLANK, L, .2, 0x3f7a5a, 0x366c4f, 0x4a8a67), WHITEP = mat(PLANK, L, .2, 0xe4e0d0, 0xd6d2c2), WOODL = mat(PLANK, L, .1, 0x8a6840, 0x7a5c38, 0x9a764a), SLICKER = mat(CLOTH, L, .4, 0xe0b030, 0xcc9e28, 0xeec040),
      BOOT = mat(CLOTH, L, .3, 0x30261e, 0x281f18);
   private static final Mat FOG = mat(CLOTH, .1, .1, 0x40515f, 0x384856, 0x4a5c6a);
   private static final Mat GLASSL = mat(GLOW, 2.6, 0, 0xffe2a0), GLASSD = mat(GLOW, 1.3, 0, 0xf0b860), WHITEF = mat(GLOW, 9, 0, 0xfff2cc), FLAMEO = mat(GLOW, 4.5, 0, 0xffae3c), FLAMEY = mat(GLOW, 7, 0, 0xffd060), HOLLOW = mat(GLOW, 5, 0, 0xffb040),
      PALEEYE = mat(GLOW, 3, 0, 0xc4e8ff), REDG = mat(GLOW, 4, 0, 0xff5048), REDD = mat(GLOW, 2, 0, 0xc82838), ICEF = mat(GLOW, 7, 0, 0xbfe4ff);
   private static final Mat LAMPB = mat(METAL, .02, 1, 0xc99a44, 0xb88a38, 0xdaac54), VERD = mat(METAL, 0, .5, 0x4f8a78, 0x457a6a, 0x5c9c88), DULL = mat(PANE, .2, 0, 0x40505c, 0x4a5c68, 0x384650), MASTM = mat(PLANK, 0, 0, 0x2a2018, 0x231a13, 0x32271d),
      RAGS = mat(STAINED, 0, 0, 0x39424c, 0x313942, 0x424c57), SAIL = mat(STAINED, 0, 0, 0xefe6d2, 0xe4dac4, 0xf6efdf), HULL = mat(PLANK, 0, .1, 0x3a2a1c, 0x302216, 0x453324), HULLW = mat(PLANK, 0, .1, 0xd8d0bc, 0xcac2ae), GULL = mat(CLOTH, .1, 0, 0xf2f2ee, 0xe6e6e2), GREY = mat(CLOTH, .1, 0, 0x8a9098),
      FLAGR = mat(CLOTH, .1, 0, 0xa83a30, 0x983228), FLAGB = mat(CLOTH, .1, 0, 0x2f5a8c, 0x284f7e), FLAGY = mat(CLOTH, .1, 0, 0xd8a838, 0xc89a30), OAR = mat(PLANK, 0, .1, 0x7a5c3a, 0x6c5032), GREENB = mat(PLANK, 0, .2, 0x3f7a5a, 0x366c4f), COATM = mat(CLOTH, .1, .1, 0x2b3f49, 0x24353e), ROPEM = mat(CLOTH, 0, .05, 0x9a8258, 0x8a744c);
   static final List<String> NAMES = List.of("hall", "beam", "storm", "wick", "wicklit", "deckhand", "deckhandlit", "rower", "rowerlit", "night", "oil", "sweep", "hat");

   private GateE1Shapes() {
   }

   static void shape(String name, Sculpt s) {
      switch (name) {
         case "hall" -> hall(s);
         case "beam" -> beam(s);
         case "storm" -> storm(s);
         case "wick", "wicklit" -> {
            s.force = name.equals("wick") ? FOG : null;
            wick(s);
         }
         case "deckhand", "deckhandlit" -> {
            s.force = name.equals("deckhand") ? FOG : null;
            deckhand(s, name.equals("deckhand") ? PALEEYE : HOLLOW);
         }
         case "rower", "rowerlit" -> {
            s.force = name.equals("rower") ? FOG : null;
            rower(s, name.equals("rower") ? PALEEYE : HOLLOW);
         }
         case "night" -> night(s);
         case "oil" -> oil(s);
         case "hat" -> hat(s);
         case "sweep" -> s.box(-.5, 0, -.5, .5, .2, .5, GLASSD);
         default -> {
         }
      }
      s.force = null;
   }

   // ---------------------------------------------------------------- Wick

   private static void wick(Sculpt s) {
      // the pool he stands in, and the wax that runs down to it
      s.bone("pool", "root", v(0, 0, 0));
      s.disc(v(0, .5, 0), v(0, 1, 0), 9, 1, 8, TALLOWD);
      s.disc(v(2, .9, 2), v(0, 1, 0), 6, 1.2, 7, TALLOW);
      s.bone("body", "root", v(0, 2, 0));
      for (int i = 0; i < 14; i++) {
         double a = Math.PI * 2 * i / 14, r = 4 + 3 * hash(i, 1, 4);
         s.limb(v(Math.cos(a) * 3, 16, Math.sin(a) * 3), v(Math.cos(a) * r, .6, Math.sin(a) * r), 2 + 1.4 * hash(i, 2, 4), i % 3 == 0 ? TALLOWD : TALLOW);
      }
      s.box(-3.6, 12, -3.2, 3.6, 34, 3.2, TALLOW);
      // the skirts of the coat, open before, in four parts that swing
      for (int i = 0; i < 18; i++) {
         double a = Math.PI * (.5 + .16) + Math.PI * 2 * (1 - .16) * i / 17, c = Math.cos(a), n = Math.sin(a), low = 3 + 4 * hash(i, 7, 4), r = 11.4 + 2 * hash(i, 8, 4);
         int part = i * 4 / 18;
         s.bone("skirt" + part, "body", v(Math.cos(Math.PI * (.5 + .16 + .42 * part + .2)) * 4, 33, Math.sin(Math.PI * (.5 + .16 + .42 * part + .2)) * 4));
         s.bar(v(c * 5, 33, n * 4.4), v(c * r, low, n * r), v(-n, 0, c), 4.2, 1, OILS);
         s.bar(v(c * (r - .9), low + 3.4, n * (r - .9)), v(c * (r + .1), low - .1, n * (r + .1)), v(-n, 0, c), 4.3, 1.3, OCHRE);
      }
      s.bone("chest", "body", v(0, 32, 0));
      s.box(-3.6, 34, -3.2, 3.6, 47, 3.2, TALLOW);
      for (int i = 0; i < 9; i++) {
         double x = -3.2 + .8 * i, l = 6 + 12 * hash(i, 3, 4);
         s.limb(v(x, 44, 3.4), v(x + .3, 44 - l, 3.8 + .3 * (i & 1)), 1 + .5 * hash(i, 5, 4), i % 2 == 0 ? TALLOW : TALLOWD);
         s.disc(v(x + .3, 44 - l, 3.9), v(0, 1, 0), .8, 1.3, 4, TALLOW);
      }
      for (int i = 0; i < 18; i++) {
         double a = Math.PI * (.5 + .16) + Math.PI * 2 * (1 - .16) * i / 17, c = Math.cos(a), n = Math.sin(a);
         s.bar(v(c * 5.2, 47, n * 4.4), v(c * 5.1, 32, n * 4.5), v(-n, 0, c), 2.2, 1.2, OILS);
      }
      for (int q = -1; q <= 1; q += 2) {
         s.bar(v(q * 5.4, 47, 3.6), v(q * 4.6, 31, 5), v(1, 0, 0), 2.6, .8, OCHRE);
         for (int i = 0; i < 4; i++) {
            s.disc(v(q * 5.2, 44 - i * 3.6, 5), v(0, 0, 1), .8, .8, 5, BRASSL);
         }
      }
      s.box(-6, 31, -5.4, 6, 33.4, 5.6, LEATHERL);
      s.box(-1.6, 30.6, 5.4, 1.6, 33.8, 6.6, BRASSL);
      // three capes on the shoulders
      for (int t = 0; t < 3; t++) {
         for (int i = 0; i < 14; i++) {
            double a = Math.PI * (.5 + .1) + Math.PI * 2 * .9 * i / 13, c = Math.cos(a), n = Math.sin(a), r = 7.6 + t * 1.6 + .5 * hash(i, t, 9);
            s.bar(v(c * 3.6, 50.4 - t * .5, n * 3), v(c * r * 1.18, 46 - t * 3.6 - 1.4 * hash(i, t, 4), n * r * .8), v(-n, 0, c), 4, .9, t == 1 ? OCHRE : OILS);
         }
      }
      // shears for wicks, keys, an oil can on his back
      s.bone("shears", "chest", v(-7, 32, 6));
      for (int q = -1; q <= 1; q += 2) {
         s.limb(v(-7.4 + q * .7, 31, 6), v(-8.4 - q * 1.2, 17, 8), 1, STEELL);
         s.ring(v(-7 + q * 1.7, 33, 6), v(0, 0, 1), 1.7, .7, .7, 8, BRASSL, 0);
      }
      s.bone("keys", "chest", v(7.4, 31, 5.6));
      s.ring(v(7.4, 28.6, 5.6), v(.3, 0, 1), 2.4, .4, .4, 10, BRASSL, 0);
      for (int i = 0; i < 4; i++) {
         s.limb(v(5.8 + i * 1.1, 26.6, 5.8), v(5.6 + i * 1.3, 22.6 - (i & 1), 6.2), .5, i % 2 == 0 ? BRASSL : BRONZEL);
      }
      s.bone("chest", "body", null);
      s.limb(v(3, 28, -8), v(3, 40, -8.6), 6, BRASSL);
      s.limb(v(3, 40, -8.6), v(9, 50, -9), 1, BRASSL);
      // the head: a candle burnt low, two hollows, a beard of wax
      s.bone("head", "chest", v(0, 49, 0));
      s.disc(v(0, 50, 0), v(0, 1, 0), 3.4, 5, 6, TALLOW);
      s.disc(v(0, 56, 0), v(0, 1, 0), 4.7, 10, 8, TALLOW);
      s.disc(v(0, 60.6, 0), v(0, 1, 0), 5.1, 1.6, 8, TALLOW);
      for (int q = -1; q <= 1; q += 2) {
         s.disc(v(q * 2, 56.6, 4.2), v(q * .2, 0, 1), 1.2, 1.2, 5, HOLLOW);
         s.bar(v(q * .7, 58.4, 5), v(q * 4, 57.6, 4), v(0, 1, 0), 1.3, 1.4, TALLOWD);
         s.limb(v(q * 2.2, 55.6, 4.7), v(q * 2.4, 51 - q, 5), .8, TALLOW);
      }
      s.bar(v(0, 57.6, 4.8), v(0, 53.4, 6.6), v(1, 0, 0), 1.5, 1.5, TALLOW);
      for (int i = 0; i < 13; i++) {
         double x = -4.2 + i * .7, l = 7 + (6 - Math.abs(i - 6)) * 1.7 + 3 * hash(i, 6, 6), z = 4.7 - Math.abs(i - 6) * .22;
         s.limb(v(x, 53.6, z), v(x * .8, 53 - l, z + 1.6), 1.1 + .4 * hash(i, 9, 6), i % 3 == 1 ? TALLOWD : TALLOW);
      }
      brim(s, 0);
      s.limb(v(0, 60, 0), v(.6, 65, 0), 1.1, FELT);
      s.bone("flame", "head", v(0, 62, 0));
      s.shard(v(0, 62, 0), v(.5, 82, -1), 5.2, FLAMEO);
      s.shard(v(-1.6, 63, 0), v(-3.6, 72, 1), 1.8, FLAMEO);
      s.shard(v(1.8, 63, 0), v(3.8, 74, -1), 1.8, FLAMEO);
      s.bone("core", "flame", v(0, 62, 0));
      s.shard(v(.2, 62.6, .4), v(1, 79, .4), 4.6, FLAMEY);
      s.shard(v(0, 63, .6), v(.4, 71, .8), 2.2, WHITEF);
      // the white flame of a red gate
      s.bone("white", "head", v(0, 62, 0));
      s.shard(v(0, 61.6, 0), v(.4, 92, -.6), 5.6, ICEF);
      s.shard(v(0, 62, .4), v(.2, 80, .4), 3.4, WHITEF);
      for (int q = -1; q <= 1; q += 2) {
         s.shard(v(q * 2, 63, 0), v(q * 5, 80, -1), 2, ICEF);
      }
      // the arms: shoulder, elbow, hand; the pole turns in his hand
      double[] hr = v(17, 35, 12), hl = v(-15, 42, 13);
      for (int q = -1; q <= 1; q += 2) {
         String side = q > 0 ? "R" : "L";
         double[] sh = v(q * 7, 47, 0), el = q > 0 ? v(15, 38, 2) : v(-14, 36, 4), h = q > 0 ? hr : hl;
         s.bone("arm" + side, "chest", sh);
         s.limb(sh, el, 5, OILS);
         s.bone("fore" + side, "arm" + side, el);
         s.limb(el, mix(el, h, .75), 4.4, OILS);
         s.limb(mix(el, h, .62), mix(el, h, .84), 5.8, OCHRE);
         s.limb(mix(el, h, .8), h, 2.6, TALLOW);
         for (int f = 0; f < 4; f++) {
            double[] k = v(h[0] + (f - 1.5) * 1.1, h[1] + (q < 0 ? 3 : -.6), h[2] + 1.8);
            s.limb(h, k, 1, TALLOW);
            s.limb(k, v(k[0] + (f - 1.5) * .4, k[1] + (q < 0 ? 2.4 : -2.4), k[2] + (q < 0 ? 1.8 : -1)), .8, TALLOWD);
         }
      }
      s.bone("pole", "foreR", v(17, 35, 12.5));
      double[] low = v(19, 0, 14), top = v(13.4, 92, 9);
      s.limb(low, top, 1.5, BRASSL);
      for (double t : new double[]{.1, .37, .41, .7, .95}) {
         s.disc(mix(low, top, t), sub(top, low), 1.4, 1.4, 5, BRONZEL);
      }
      double[] last = top;
      for (int i = 1; i <= 7; i++) {
         double a = Math.PI * i / 7;
         double[] p = v(top[0] - 6 + 6 * Math.cos(a), top[1] + 6 * Math.sin(a), top[2]);
         s.limb(last, p, 1.4, BRASSL);
         last = p;
      }
      s.bone("bell", "pole", last);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12, c = Math.cos(a), n = Math.sin(a);
         s.bar(v(last[0] + c * .8, last[1] - 1, last[2] + n * .8), v(last[0] + c * 5, last[1] - 13, last[2] + n * 5), v(-n, 0, c), 2.8, .8, i % 2 == 0 ? BRONZEL : BRASSL);
      }
      s.ring(v(last[0], last[1] - 13, last[2]), v(0, 1, 0), 5, .9, 1.2, 14, BRASSL, 0);
      s.limb(last, v(last[0], last[1] - 2, last[2]), 1.8, BRASSL);
   }

   /** The hat, burnt through; {@code down} is how far under its place on his head it is drawn. */
   private static void brim(Sculpt s, double down) {
      s.ring(v(0, 60.4 - down, 0), v(-.08, 1, .1), 7.6, 5.4, .9, 16, FELT, 0);
      s.ring(v(0, 60 - down, 0), v(-.08, 1, .1), 10.4, .7, 1.1, 18, OILS, 0);
      for (int i = 0; i < 11; i++) {
         double a = Math.PI * 2 * i / 11, high = 62.6 - down + 4 * hash(i, 1, 13);
         s.bar(v(Math.cos(a) * 5.2, 60 - down, Math.sin(a) * 5.2), v(Math.cos(a) * 4.7, high, Math.sin(a) * 4.7), v(-Math.sin(a), 0, Math.cos(a)), 2.8, .8, FELT);
         if (down == 0) {
            s.disc(v(Math.cos(a) * 4.7, high, Math.sin(a) * 4.7), v(0, 1, 0), .5, .6, 3, FLAMEO);
         }
      }
   }

   private static void hat(Sculpt s) {
      s.disc(v(0, .5, 0), v(0, 1, 0), 12, 1, 9, mat(CLOTH, 0, .35, 0xe6d8b4, 0xd8c8a2, 0xf0e4c6));
      s.disc(v(-3, 1.1, 3), v(0, 1, 0), 7, 1.2, 7, mat(CLOTH, 0, .3, 0xd0c098, 0xc4b48c));
      s.force = mat(CLOTH, 0, .1, 0x23262b, 0x1d1f24, 0x2a2e34);
      brim(s, 57.6);
      s.force = null;
      double[] low = v(-34, 1.4, 14), top = v(40, 1.6, 6);
      s.limb(low, top, 1.5, LAMPB);
      s.limb(top, v(47, 1.6, 11), 1.4, LAMPB);
      s.limb(v(47, 1.6, 11), v(43, 1.6, 17), 1.4, LAMPB);
      s.disc(v(41, 4, 22), v(-.3, .1, 1), 5, 9, 7, LAMPB);
   }

   // ---------------------------------------------------------------- the fog's hands

   private static void deckhand(Sculpt s, Mat eye) {
      s.bone("body", "root", v(0, 15, 0));
      s.box(-4, 15, -2.6, 4, 28, 2.6, TAR);
      s.box(-4.6, 25, -3.2, 4.6, 29, 3.2, TAR);
      s.box(-4.3, 15.4, -3, 4.3, 17, 3, LEATHERL);
      for (int i = 0; i < 4; i++) {
         s.box(-1.9 + (i & 1) * 2.8, 19 + i / 2 * 4, 2.5, -1 + (i & 1) * 2.8, 19.9 + i / 2 * 4, 3.1, BRASSL);
      }
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9;
         s.bone(i < 5 ? "tailF" : "tailB", "body", v(0, 17, i < 5 ? 1.5 : -1.5));
         s.bar(v(Math.cos(a) * 3.8, 17, Math.sin(a) * 2.8), v(Math.cos(a) * 5.6, 5 + 4 * hash(i, 2, 3), Math.sin(a) * 4.6), v(-Math.sin(a), 0, Math.cos(a)), 3.4, .7, TAR);
      }
      s.bone("coil", "body", v(-3, 27, 0));
      for (int i = 0; i < 3; i++) {
         s.ring(v(-1 + i * .5, 21.5 - i * .4, 0), v(.3 + i * .1, .25, 1), 7.2 - i * .5, 1.1, 1.1, 14, ROPEL, 0);
      }
      s.bone("head", "body", v(0, 29, 0));
      s.box(-3.4, 28, -3, 3.4, 30, 3.4, KERCHIEF);
      s.bar(v(-1.5, 29, 3.4), v(-2.6, 24, 4), v(1, 0, 0), 2, .6, KERCHIEF);
      s.box(-2.8, 30, -2.8, 2.8, 35, 2.8, TALLOWD);
      s.bar(v(0, 33, 2.8), v(0, 31.6, 4.2), v(1, 0, 0), 1.2, 1.1, TALLOWD);
      s.disc(v(0, 34.8, 0), v(0, 1, .15), 6.8, .9, 8, FELT);
      s.disc(v(0, 36.4, 0), v(0, 1, .1), 3.7, 2.8, 6, FELT);
      s.ring(v(0, 35.6, 0), v(0, 1, .1), 3.8, .5, .8, 10, KERCHIEF, 0);
      for (int q = -1; q <= 1; q += 2) {
         s.bone("head", "body", null);
         s.box(q * 1.4 - .65, 32.4, 2.6, q * 1.4 + .65, 33.6, 3.2, eye);
         String side = q > 0 ? "R" : "L";
         s.bone("leg" + side, "root", v(q * 2.2, 15, 0));
         s.limb(v(q * 2.2, 15, 0), v(q * 2.4, 5, 0), 3.4, TAR);
         s.box(q * 2.4 - 1.9, 0, -2, q * 2.4 + 1.9, 6, 2, BOOT);
         s.box(q * 2.4 - 1.9, 0, 2, q * 2.4 + 1.9, 2.4, 4, BOOT);
         // arms that reach the knees
         s.bone("arm" + side, "body", v(q * 5.4, 27, 0));
         s.limb(v(q * 5.4, 27, 0), v(q * 6.6, 18, .6), 3, TAR);
         s.bone("fore" + side, "arm" + side, v(q * 6.6, 18, .6));
         s.limb(v(q * 6.6, 18.6, .6), v(q * 6.8, 12.4, 2), 2.8, TAR);
         s.limb(v(q * 6.8, 13, 2), v(q * 6.8, 8.6, 3), 2, TALLOWD);
         for (int f = -1; f <= 1; f++) {
            s.limb(v(q * 6.8 + f * .9, 8.6, 3), v(q * 6.8 + f * 1.4, 5.4, 4.2), .9, TALLOWD);
            s.limb(v(q * 6.8 + f * 1.4, 5.4, 4.2), v(q * 6.8 + f * 1.3, 3.6, 5.6), .7, TALLOWD);
         }
         s.limb(v(q * 5.6, 9, 3), v(q * 4.8, 6.6, 4.4), .9, TALLOWD);
      }
      // the line as it flies: 1 block long, stretched to its length
      s.bone("line", "root", v(6, 20, 6));
      s.limb(v(6, 20, 6), v(6, 20, 22), .8, ROPEL);
      s.bone("hook", "root", v(6, 20, 6));
      s.limb(v(6, 20, 5), v(6, 20, 9), 1, STEELL);
      for (int q = -1; q <= 1; q += 2) {
         s.limb(v(6, 20, 9), v(6 + q * 2.6, 20, 7.4), .8, STEELL);
         s.limb(v(6, 20, 9), v(6, 20 + q * 2.6, 7.4), .8, STEELL);
      }
   }

   /** A clinker boat along z, its keel at {@code y}: 64 long, 24 wide. */
   private static void boat(Sculpt s, double y, Mat side, Mat line, Mat wood) {
      int parts = 8;
      for (int k = 0; k < 4; k++) {
         for (int i = 0; i < parts; i++) {
            double z0 = -30 + 60.0 * i / parts, z1 = -30 + 60.0 * (i + 1) / parts, w0 = wide(z0, k), w1 = wide(z1, k), h0 = y + 1.6 + k * 3.1 + lift(z0), h1 = y + 1.6 + k * 3.1 + lift(z1);
            for (int q = -1; q <= 1; q += 2) {
               s.bar(v(q * w0, h0, z0), v(q * w1, h1, z1), v(-q * .25 * (3 - k), 1, 0), 3.5, 1, k == 3 ? line : k == 2 && i % 8 == 0 ? line : side);
            }
         }
      }
      for (int i = 0; i < parts; i++) {
         double z = -26 + 52.0 * i / (parts - 1);
         s.box(-wide(z, 0) - .6, y + .8 + lift(z), z - 3.8, wide(z, 0) + .6, y + 1.8 + lift(z), z + 3.8, wood);
      }
      for (double z : new double[]{-16, 0, 16}) {
         s.box(-wide(z, 2.4) + .4, y + 8.6 + lift(z), z - 2, wide(z, 2.4) - .4, y + 9.8 + lift(z), z + 2, wood);
      }
      s.limb(v(0, y - .6, -25), v(0, y - .6, 25), 1.6, wood);
      s.limb(v(0, y - .4, 25), v(0, y + 8, 31), 1.8, wood);
      s.limb(v(0, y + 7, 31), v(0, y + 18, 33.4), 1.8, wood);
      s.limb(v(0, y - .4, -25), v(0, y + 15, -31), 1.8, wood);
   }

   private static double wide(double z, double k) {
      return Math.max(.3, (5 + k * 2.4) * Math.sqrt(Math.max(0, 1 - Math.pow(Math.abs(z) / 31.5, 2.6))));
   }

   private static double lift(double z) {
      return 4.4 * Math.pow(Math.abs(z) / 30, 2.6);
   }

   private static void rower(Sculpt s, Mat eye) {
      s.bone("boat", "root", v(0, 6, 0));
      boat(s, 1, GREENP, WHITEP, WOODL);
      s.limb(v(0, 18, 33), v(0, 25, 33.6), .9, BRASSL);
      s.bone("lamp", "boat", v(0, 25, 34));
      s.disc(v(0, 23, 35), v(0, 1, 0), 1.6, 3, 5, eye == PALEEYE ? PALEEYE : GLASSL);
      s.disc(v(0, 25, 35), v(0, 1, 0), 2, .8, 5, BRASSL);
      // the man: grey to the waist, and boat below it
      s.bone("man", "boat", v(0, 10, 0));
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8;
         s.limb(v(Math.cos(a) * 3, 16, Math.sin(a) * 2.4), v(Math.cos(a) * 6.5, 9 + 2 * hash(i, 3, 8), Math.sin(a) * 7), 2.4, SLICKER);
      }
      s.box(-4.4, 14, -3, 4.4, 27, 3, SLICKER);
      s.box(-5.2, 24, -3.6, 5.2, 28.6, 3.6, SLICKER);
      s.box(-.5, 15, 2.9, .5, 27, 3.5, FELT);
      s.bone("head", "man", v(0, 28, 0));
      s.box(-2.8, 28.4, -2.8, 2.8, 34, 2.8, TALLOWD);
      s.bar(v(0, 29.6, 3), v(0, 25.4, 4), v(1, 0, 0), 4.6, 1.4, WHITEP);
      s.disc(v(0, 33.6, -.6), v(0, 1, .25), 5.6, 1, 8, SLICKER);
      s.disc(v(0, 35.4, -.2), v(0, 1, .15), 3.6, 3, 6, SLICKER);
      s.bar(v(0, 33.4, -4), v(0, 27, -7), v(1, 0, 0), 7, .8, SLICKER);
      for (int q = -1; q <= 1; q += 2) {
         s.bone("head", "man", null);
         s.box(q * 1.4 - .6, 31.4, 2.6, q * 1.4 + .6, 32.6, 3.2, eye);
         String side = q > 0 ? "R" : "L";
         s.bone("arm" + side, "man", v(q * 5.6, 26, 0));
         s.limb(v(q * 5.6, 26, 0), v(q * 8, 20, 4), 3.4, SLICKER);
         s.limb(v(q * 8, 20, 4), v(q * 7, 17.4, 9), 3, SLICKER);
         s.limb(v(q * 7, 17.4, 9), v(q * 6.6, 17, 11.4), 2.2, TALLOWD);
         s.bone("oar" + side, "boat", v(q * 11.6, 15.6, 8));
         s.limb(v(q * 5, 17.4, 10.4), v(q * 36, 8.6, 0), 1.3, WOODL);
         s.bar(v(q * 34, 9.2, .6), v(q * 46, 5.8, -3), v(0, 0, 1), 5, .8, WHITEP);
         s.ring(v(q * 11.6, 15.6, 8), v(1, 0, 0), 1.4, .6, .8, 7, BRASSL, 0);
      }
   }

   // ---------------------------------------------------------------- things

   /** The lens, in blocks, from the balcony's floor: two great eyes back to back, in brass. It looks along z. */
   private static void beam(Sculpt s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("stand", "root", v(0, 0, 0));
      s.disc(v(0, .3, 0), v(0, 1, 0), 2.9, .6, 10, VERD);
      s.disc(v(0, .8, 0), v(0, 1, 0), 2.4, .5, 10, LAMPB);
      s.bone("lens", "root", v(0, 5, 0));
      for (int q = -1; q <= 1; q += 2) {
         // the bull's eye and its prisms, whole and red
         for (int red = 0; red < 2; red++) {
            s.bone(red == 0 ? "glass" : "red", "lens", v(0, 5, 0));
            s.disc(v(0, 5, q * 2.55), v(0, 0, 1), .95, .55, 8, red == 0 ? WHITEF : REDG);
            for (int k = 0; k < 4; k++) {
               s.ring(v(0, 5, q * (2.42 - k * .24)), v(0, 0, 1), 1.25 + k * .5, .3, .4, 18, red == 0 ? k % 2 == 0 ? GLASSL : GLASSD : k % 2 == 0 ? REDG : REDD, 0);
            }
         }
         s.bone("lens", "root", null);
         for (int k = 0; k < 4; k++) {
            s.ring(v(0, 5, q * (2.5 - k * .24)), v(0, 0, 1), 1.02 + k * .5, .1, .3, 18, LAMPB, 0);
         }
         s.ring(v(0, 5, q * 1.55), v(0, 0, 1), 3.1, .24, .5, 20, LAMPB, 0);
         for (int i = 0; i < 8; i++) {
            double a = Math.PI * 2 * i / 8 + .2;
            s.limb(v(Math.cos(a) * 1, 5 + Math.sin(a) * 1, q * 2.56), v(Math.cos(a) * 3, 5 + Math.sin(a) * 3, q * 1.7), .1, LAMPB);
         }
         // the blind sides: prisms over prisms
         for (int k = 0; k < 9; k++) {
            double y = 1.6 + k * .85, r = 2.75 - .1 * Math.pow(Math.abs(k - 4), 1.6);
            for (int i = -2; i <= 2; i++) {
               double a = Math.toRadians(90 * q + i * 13), b = Math.toRadians(90 * q + (i + 1) * 13 - 1);
               s.bar(v(Math.sin(a) * r, y, Math.cos(a) * r), v(Math.sin(b) * r, y, Math.cos(b) * r), v(0, 1, 0), .5, .22, k % 2 == 0 ? VERD : LAMPB);
            }
         }
      }
      for (int i = 0; i < 4; i++) {
         double a = Math.PI / 4 + Math.PI / 2 * i;
         s.limb(v(Math.cos(a) * 2.5, 1, Math.sin(a) * 2.2), v(Math.cos(a) * 2.5, 9, Math.sin(a) * 2.2), .2, LAMPB);
      }
      s.disc(v(0, 1.2, 0), v(0, 1, 0), 2.7, .25, 10, LAMPB);
      s.disc(v(0, 9.1, 0), v(0, 1, 0), 2.7, .3, 10, LAMPB);
      s.disc(v(0, 9.5, 0), v(0, 1, 0), 1.4, .6, 8, VERD);
      s.bone("fire", "root", v(0, 3.4, 0));
      s.shard(v(0, 3.2, 0), v(0, 7.4, 0), 1.1, FLAMEY);
      s.shard(v(0, 3.4, 0), v(0, 6, 0), .7, WHITEF);
   }


   private static void storm(Sculpt s) {
      // stands on a post two blocks high
      s.bone("cage", "root", v(0, 32, 0));
      s.disc(v(0, 32.6, 0), v(0, 1, 0), 4.4, 1.4, 8, LAMPB);
      s.disc(v(0, 34, 0), v(0, 1, 0), 3.4, 1.6, 8, VERD);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6;
         s.limb(v(Math.cos(a) * 3.8, 34, Math.sin(a) * 3.8), v(Math.cos(a) * 3.8, 43, Math.sin(a) * 3.8), .7, LAMPB);
      }
      s.ring(v(0, 38.4, 0), v(0, 1, 0), 3.9, .6, .6, 12, LAMPB, 0);
      s.disc(v(0, 43.4, 0), v(0, 1, 0), 4.6, 1.2, 8, VERD);
      s.disc(v(0, 44.8, 0), v(0, 1, 0), 3.2, 1.8, 8, VERD);
      s.disc(v(0, 46.4, 0), v(0, 1, 0), 1.6, 1.8, 6, LAMPB);
      s.ring(v(0, 49, 0), v(0, 0, 1), 2.2, .6, .6, 10, LAMPB, 0);
      s.bone("dark", "root", v(0, 34, 0));
      s.disc(v(0, 38.6, 0), v(0, 1, 0), 3, 8.4, 7, DULL);
      s.bone("fire", "root", v(0, 34, 0));
      s.disc(v(0, 38.6, 0), v(0, 1, 0), 3.1, 8.6, 7, GLASSD);
      s.disc(v(0, 38.2, 0), v(0, 1, 0), 3.3, 3.4, 7, WHITEF);
      s.bone("ember", "root", v(0, 34, 0));
      s.disc(v(0, 35.2, 0), v(0, 1, 0), 3.15, 1, 7, REDD);
   }

   private static void night(Sculpt s) {
      // a folded coat, a bag, and a very small lamp on them
      for (int i = 0; i < 4; i++) {
         s.box(-9 + i * .4, i * 1.4, -6 + i * .3, 5 - i * .5, 1.4 + i * 1.4, 6 - i * .4, i % 2 == 0 ? COATM : mat(CLOTH, .1, .1, 0xa87a28, 0x9a6e22));
      }
      s.disc(v(11, 4, 1), v(1, 0, .2), 4.4, 11, 8, LEATHER);
      s.ring(v(11, 4, 1), v(1, 0, .2), 4.6, .7, 1, 12, ROPEM, 0);
      s.disc(v(-2, 6.2, 0), v(0, 1, 0), 2, .8, 7, LAMPB);
      s.disc(v(-2, 11, 0), v(0, 1, 0), 2, .8, 7, LAMPB);
      s.ring(v(-2, 12.6, 0), v(0, 0, 1), 1.2, .4, .4, 8, LAMPB, 0);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI / 2 * i + .7;
         s.limb(v(-2 + Math.cos(a) * 1.7, 6.4, Math.sin(a) * 1.7), v(-2 + Math.cos(a) * 1.7, 11, Math.sin(a) * 1.7), .4, LAMPB);
      }
      s.bone("fire", "root", v(-2, 7, 0));
      s.shard(v(-2, 6.8, 0), v(-2, 10.4, 0), 1.3, FLAMEY);
   }

   private static void oil(Sculpt s) {
      s.disc(v(0, .3, 0), v(0, 1, 0), 30, .6, 10, mat(CLOTH, .2, 1, 0x1a1410, 0x241a12, 0x14100c));
      for (int i = 0; i < 26; i++) {
         double a = hash(i, 1, 40) * Math.PI * 2, r = 30 * Math.sqrt(hash(i, 2, 40)), h = 9 + 12 * hash(i, 3, 40);
         double[] at = v(Math.cos(a) * r, .4, Math.sin(a) * r);
         s.bone("f" + i % 5, "root", v(0, 0, 0));
         s.shard(at, v(at[0] + 2 * (hash(i, 4, 40) - .5), h, at[2] + 2 * (hash(i, 5, 40) - .5)), 2.4 + 2 * hash(i, 6, 40), i % 3 == 0 ? FLAMEY : FLAMEO);
      }
   }

   // ---------------------------------------------------------------- the fittings, in blocks

   private static void hall(Sculpt s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("fit", "root", v(0, 0, 0));
      // under the keeper's balcony, and round the lens
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * 2 * (i + .5) / 16, c = Math.cos(a), n = Math.sin(a);
         s.limb(v(c * 4.6, 6.8, n * 4.6), v(c * 6.3, 8.8, n * 6.3), .28, LAMPB);
         s.limb(v(c * 4.6, 8.7, n * 4.6), v(c * 6.4, 8.8, n * 6.4), .24, LAMPB);
         s.disc(v(c * 6.45, 8.6, n * 6.45), v(0, 1, 0), .2, .5, 4, LAMPB);
      }
      s.ring(v(0, 11.1, 0), v(0, 1, 0), 6.3, .16, .16, 28, LAMPB, 0);
      s.ring(v(0, 19.9, 0), v(0, 1, 0), 6.9, .4, .5, 28, LAMPB, 0);
      s.ring(v(0, 9.5, 0), v(0, 1, 0), 6.95, .2, .5, 28, LAMPB, 0);
      s.ring(v(0, 7.6, 0), v(0, 1, 0), 4.75, .16, .3, 22, LAMPB, 0);
      // brass along the tops of both rails
      s.ring(v(0, 1.12, 0), v(0, 1, 0), 25.72, .16, .2, 72, LAMPB, 0);
      // the names of ships, on brass plates round the drum
      for (int i = 0; i < 8; i++) {
         double a = Math.PI / 4 * i, c = Math.cos(a), n = Math.sin(a);
         if (i != 6) {
            s.bar(v(c * 4.62, 5.6, n * 4.62), v(c * 4.62, 6.8, n * 4.62), v(-n, 0, c), 1.1, .1, LAMPB);
            for (int k = 0; k < 3; k++) {
               s.bar(v(c * 4.7 - n * -.35, 5.9 + k * .3, n * 4.7 + c * -.35), v(c * 4.7 - n * .35, 5.9 + k * .3, n * 4.7 + c * .35), v(0, 1, 0), .06, .04, OLDBRASS);
            }
         }
      }
      // coils of rope on the landing and by the bell
      for (double[] at : new double[][]{{4.6, 23.6}, {-4.8, 23.4}, {-22.5, 5}, {22.5, 5}, {3.4, -23.6}}) {
         for (int k = 0; k < 3; k++) {
            s.ring(v(at[0], .1 + k * .17, at[1]), v(0, 1, 0), .62 - k * .1, .18, .18, 12, ROPEM, 0);
         }
      }
      // the vane
      s.bone("vane", "root", v(0, 31, 0));
      s.bar(v(-1.6, 31.6, 0), v(1.6, 31.6, 0), v(0, 1, 0), .16, .1, LAMPB);
      s.bar(v(-1.5, 31.6, 0), v(-.6, 31.6, 0), v(0, 1, 0), .8, .08, LAMPB);
      s.bar(v(1.3, 31.6, 0), v(1.9, 31.6, 0), v(0, 1, 0), .4, .08, LAMPB);
      s.disc(v(0, 32.1, 0), v(0, 1, 0), .24, .5, 6, LAMPB);
      // for each arrangement what stands on its own side
      for (int arr = 0; arr < 2; arr++) {
         double q = arr == 0 ? -1 : 1;
         String own = "side" + arr;
         s.bone(own, "root", v(0, 0, 0));
         s.limb(v(q * 24, 4, 0), v(q * 24, 3.4, 0), .3, LAMPB);
         s.bone("fogbell" + arr, own, v(q * 24, 3.5, 0));
         for (int i = 0; i < 12; i++) {
            double a = Math.PI * 2 * i / 12, b = a + Math.PI / 12, c = Math.cos(b), n = Math.sin(b);
            double[][] out = {{.18, 3.5}, {.62, 3.2}, {.74, 2.5}, {.86, 1.9}, {1.16, 1.45}};
            for (int k = 0; k + 1 < out.length; k++) {
               s.bar(v(q * 24 + c * out[k][0], out[k][1], n * out[k][0]), v(q * 24 + c * out[k + 1][0], out[k + 1][1], n * out[k + 1][0]), v(-n, 0, c), out[k + 1][0] * .56, .1, k == 1 ? OLDBRASS : LAMPB);
            }
         }
         s.limb(v(q * 24, 3, 0), v(q * 24, 1.4, 0), .12, IRON);
         s.disc(v(q * 24, 1.35, 0), v(0, 1, 0), .24, .34, 6, IRON);
         // signal flags
         for (int f = 0; f < 5; f++) {
            s.bone("flag" + arr + f, own, v(q * 17 + (f - 2) * .95, 8.7 - (f % 2) * .1, -17));
            double x = q * 17 + (f - 2) * .95;
            Mat m = f % 3 == 0 ? FLAGR : f % 3 == 1 ? FLAGB : FLAGY;
            s.box(x - .42, 7.6, -17.05, x + .42, 8.7, -16.95, m);
            s.box(x - .43, 7.95, -17.07, x + .43, 8.3, -16.93, f % 2 == 0 ? HULLW : m == FLAGY ? FLAGB : FLAGY);
         }
         // the davits
         s.bone(own, "root", null);
         for (double z : new double[]{-3, 1}) {
            double x = -q * 31.4;
            s.limb(v(x, -5, z), v(x, -1.6, z), .24, VERD);
            s.limb(v(x, -1.6, z), v(x - q * 2, -.8, z), .22, VERD);
            s.tube(v(x - q * 2, -.8, z), v(x - q * 2, -3.4, z), 0, .08, ROPEM);
         }
         s.bone("boat" + arr, own, v(-q * 33.4, -.8, -1));
         s.at(-q * 33.4, -4.6, -1, 0, 1.15);
         boat(s, 0, GREENB, HULLW, OAR);
         s.limb(v(5, 11, -20), v(-2, 11.6, 22), 1.2, OAR);
         s.limb(v(-4, 11, -20), v(2, 11.8, 22), 1.2, OAR);
         s.box(-6, 9, 12, 5, 14, 20, LEATHER);
         s.blocksAt(0, 0, 0, 0);
      }
      // the same boat on its way home, at the end: empty, with a small sail
      s.bone("home", "root", v(48, -36, 30));
      s.at(48, -36.6, 30, 200, 1.5);
      boat(s, 0, GREENB, HULLW, OAR);
      s.limb(v(0, 2, 6), v(0, 56, 4), 1.4, OAR);
      s.bar(v(0, 54, 4), v(0, 14, -10), v(0, 0, 1), 16, .6, SAIL);
      s.blocksAt(0, 0, 0, 0);
      double[][] ships = {{74, -58, 1.0, 40}, {-52, -86, 1.15, -30}, {16, -128, 1.35, 10}, {108, 34, 1.2, 100}, {-104, 20, 1.1, -80}, {44, 104, 1.0, 150}, {-60, 92, 1.2, 210}};
      for (int i = 0; i < ships.length; i++) {
         ship(s, i, ships[i]);
      }
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 7; i++) {
         s.bone("gull" + i, "root", v(0, 0, 0));
         s.box(-.13, -.12, -.5, .13, .14, .4, GULL);
         s.box(-.1, 0, .38, .1, .2, .64, GULL);
         s.box(-.04, .04, .62, .04, .1, .8, FLAGY);
         for (int q = -1; q <= 1; q += 2) {
            s.bone("wing" + i + (q < 0 ? "L" : "R"), "gull" + i, v(q * .1, .1, 0));
            s.bar(v(q * .1, .1, 0), v(q * .75, .16, -.05), v(0, 0, 1), .36, .06, GULL);
            s.bar(v(q * .75, .16, -.05), v(q * 1.35, .06, -.25), v(0, 0, 1), .26, .05, GREY);
         }
      }
   }

   /** Where the ships ride: x, z, size, turn. The art moves them. */
   private static void ship(Sculpt s, int i, double[] at) {
      double k = at[2];
      String own = "ship" + i;
      s.blocksAt(at[0], -36, at[1], at[3]);
      s.bone(own, "root", v(0, 0, 0));
      // the hull, along z
      int parts = 9;
      for (int p = 0; p < parts; p++) {
         double z0 = (-22 + 44.0 * p / parts) * k, z1 = (-22 + 44.0 * (p + 1) / parts) * k, t0 = Math.abs(z0) / (22 * k), t1 = Math.abs(z1) / (22 * k);
         double w0 = 4.6 * k * Math.sqrt(1 - Math.min(.97, Math.pow(t0, 3))), w1 = 4.6 * k * Math.sqrt(1 - Math.min(.97, Math.pow(t1, 3))), h0 = (4 + 1.8 * t0 * t0) * k, h1 = (4 + 1.8 * t1 * t1) * k;
         for (int q = -1; q <= 1; q += 2) {
            s.bar(v(q * w0 * .8, h0 * .25, z0), v(q * w1 * .8, h1 * .25, z1), v(-q * .2, 1, 0), 3.4 * k, .5 * k, HULL);
            s.bar(v(q * w0, h0 * .75, z0), v(q * w1, h1 * .75, z1), v(0, 1, 0), 2.4 * k, .5 * k, HULL);
            s.bar(v(q * w0 * 1.02, h0 * .82, z0), v(q * w1 * 1.02, h1 * .82, z1), v(0, 1, 0), .6 * k, .5 * k, HULLW);
         }
         s.bar(v(0, h0 * .85, z0), v(0, h1 * .85, z1), v(1, 0, 0), (w0 + w1), .4 * k, HULL);
      }
      s.box(-3 * k, 4 * k, -20 * k, 3 * k, 7 * k, -14 * k, HULL);
      for (int w = -1; w <= 1; w++) {
         s.box(w * 1.8 * k - .5 * k, 5 * k, -20.2 * k, w * 1.8 * k + .5 * k, 6.2 * k, -20 * k, GLASSD);
      }
      s.limb(v(0, 5.4 * k, 20 * k), v(0, 10 * k, 32 * k), .6 * k, MASTM);
      for (int m = -1; m <= 1; m++) {
         double z = m * 12 * k, top = (m == 0 ? 46 : m > 0 ? 42 : 36) * k;
         s.bone(own, "root", null);
         s.limb(v(0, 0, z), v(0, top * .6, z), .9 * k, MASTM);
         s.limb(v(0, top * .55, z), v(0, top, z - .4 * k), .6 * k, MASTM);
         for (int q = -1; q <= 1; q += 2) {
            s.limb(v(q * 4.4 * k, 4 * k, z - 2 * k), v(0, top * .62, z), .14 * k, ROPEM);
            s.limb(v(q * 4.4 * k, 4 * k, z + .5 * k), v(0, top * .62, z), .14 * k, ROPEM);
         }
         for (int y = 0; y < 4; y++) {
            double high = top * (.34 + .19 * y), wide = (9.4 - y * 1.7) * k * (m < 0 ? .85 : 1);
            s.bone(own, "root", null);
            s.limb(v(-wide, high, z + .7 * k), v(wide, high, z + .7 * k), .42 * k, MASTM);
            s.bone("rags" + i, own, v(0, 0, 0));
            for (int j = -2; j <= 2; j++) {
               if (hash(j + 9, y + m * 5, i) > .38) {
                  s.bar(v(j * wide * .36, high, z + k), v(j * wide * .36 + .4, high - (2.6 + 3.4 * hash(j, y, m + 3 + i)) * k, z + 1.5 * k), v(1, 0, 0), wide * .34, .2, RAGS);
               }
            }
            if (y > 0) {
               double under = top * (.34 + .19 * (y - 1)), w1 = (9.4 - (y - 1) * 1.7) * k * (m < 0 ? .85 : 1);
               s.bone("sail" + i + y, own, v(0, high, z));
               for (int j = -2; j <= 2; j++) {
                  double b0 = 1.6 - .28 * j * j;
                  s.bar(v(j * wide * .38, high - .2 * k, z + k), v(j * (wide + w1) * .19, (high + under) / 2, z + (1.2 + b0) * k), v(1, 0, 0), wide * .42, .2 * k, SAIL);
                  s.bar(v(j * (wide + w1) * .19, (high + under) / 2 + .1, z + (1.2 + b0) * k), v(j * w1 * .38, under + .5 * k, z + k), v(1, 0, 0), w1 * .41, .2 * k, SAIL);
               }
            }
         }
      }
      s.bone("sail" + i + "1", own, null);
      for (int j = 0; j < 3; j++) {
         s.bar(v(0, (32 - j * 7) * k, (13.5 + j * 3) * k), v(0, (9.5 - j * .4) * k, (30 - j * 4) * k), v(0, 1, .6), 3.6 * k, .2, SAIL);
      }
      s.bone("shiplamp" + i, own, v(0, 0, 0));
      s.disc(v(0, 47 * k, 0), v(0, 1, 0), .6 * k, 1.1 * k, 4, GLASSD);
      s.disc(v(0, 8.4 * k, -20 * k), v(0, 1, 0), .7 * k, 1.2 * k, 4, GLASSL);
   }
}
