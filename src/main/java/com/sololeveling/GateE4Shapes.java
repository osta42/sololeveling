package com.sololeveling;

import java.util.List;

/**
 * What is carved in The Wishing Well (docs/gates/e4-wishing-well.md, sections 4 and 5). Gulp is drawn as in the concept
 * (tools/GateConceptE4.java), with the same numbers. Sixteenths of a block; everything looks towards +z.
 */
final class GateE4Shapes extends Sculpt {
   static final Mat COIN = mat(METAL, .12, .9, 0xf2b838, 0xe2a62c, 0xffcf5a), COIND = mat(METAL, .05, .8, 0xb8801f, 0xa87218, 0xc8902c), COPPER = mat(METAL, .05, .7, 0xc8744a, 0xb8663f, 0xd88658), VERDI = mat(METAL, .03, .4, 0x5a9c82, 0x4d8c74, 0x6cb094),
      SILVER = mat(METAL, .15, 1, 0xd8dfe6, 0xc6ced6, 0xeef3f7), BRASSY = mat(METAL, .08, .9, 0xd09a3c, 0xbe8a32, 0xe4b050), BRASSD = mat(METAL, 0, .6, 0x7c5a26, 0x6c4e20, 0x8c682e),
      HIDE = mat(CLOTH, 0, .2, 0x5c5a34, 0x52502e, 0x68663c), HIDEL = mat(CLOTH, 0, .2, 0x77744a, 0x6c6943, 0x848254), HIDED = mat(CLOTH, 0, .15, 0x3e3d25, 0x363520, 0x48472c), PATCH = mat(CLOTH, 0, .15, 0x7a4a2c, 0x6c4026, 0x885434),
      THREAD = mat(CLOTH, 0, .1, 0xe0cfa0, 0xd2c090, 0xecdcb2), SILK = mat(CLOTH, .1, .3, 0xa82238, 0x981c30, 0xb82c44), SILKD = mat(CLOTH, .03, .2, 0x6e1424, 0x60101e, 0x7c1a2c), THROAT = mat(CLOTH, 0, 0, 0x1a0a0c, 0x150809),
      EYEG = mat(GLOW, 3.2, 0, 0xffe07a), SLIT = mat(CLOTH, 0, 0, 0x120c06), STAVE = mat(PLANK, 0, .1, 0x7a5834, 0x6c4d2c, 0x88643c), STAVED = mat(PLANK, 0, .1, 0x4c3622, 0x422e1c, 0x563e28), HOOP = mat(METAL, 0, .5, 0x4a5054, 0x40464a, 0x565c60),
      WATERY = mat(CRYSTAL, .35, .9, 0x4fb8c4, 0x62c8d2), WETEYE = mat(GLOW, 3, 0, 0x9cf4ff), ROPE = mat(CLOTH, 0, .1, 0xb89a64, 0xa88a56, 0xc8aa74), DARKS = mat(ROCK, 0, .1, 0x24282a, 0x1e2224),
      CLOAK = mat(CLOTH, .04, .3, 0x3f7f80, 0x377274, 0x4a8e8e), CLOAKD = mat(CLOTH, .02, .2, 0x28585c, 0x224e52, 0x306468), CLOAKL = mat(CLOTH, .08, .4, 0x74b4b0, 0x68a6a2, 0x84c4be), WEED = mat(CLOTH, 0, .1, 0x5c7c36, 0x50702e, 0x6a8c40), WEEDD = mat(CLOTH, 0, .1, 0x3e5a28, 0x365022, 0x48662e),
      PALE = mat(METAL, .5, .6, 0xe8dca8, 0xdccf98, 0xf4eabc), LEG = mat(METAL, 0, .5, 0x8a5a34, 0x7a4e2c, 0x9a683e);
   static final int WAVES = 14, HEMS = 9, STRANDS = 6;
   static final List<String> NAMES = List.of("hall", "gulp", "tuppence", "dipper", "wellwisher", "knobs", "great", "falls", "ring", "whirl", "silver");

   private GateE4Shapes() {
   }

   static void shape(String name, Sculpt s) {
      switch (name) {
         case "hall" -> hall(s);
         case "gulp" -> gulp(s);
         case "tuppence" -> tuppence(s);
         case "dipper" -> dipper(s);
         case "wellwisher" -> wellwisher(s);
         case "knobs" -> knobs(s);
         case "great" -> great(s);
         case "falls" -> {
            s.bone("coin", null, v(0, 1, 0));
            struck(s, v(0, 1, 0), v(0, 1, 0), 9, 2, COIN, COIND);
         }
         case "whirl" -> whirl(s);
         case "silver" -> {
            s.bone("coin", null, v(0, 0, 0));
            struck(s, v(0, 5, 0), v(0, 0, 1), 5, 1.2, SILVER, HOOP);
         }
         case "ring" -> {
            s.bone("bit", null, v(0, 0, 0));
            s.box(-.5, 0, -.5, .5, .5, .5, COIN);
         }
         default -> {
         }
      }
   }

   private static Mat metal(double h) {
      return h > .82 ? VERDI : h > .60 ? COPPER : h > .32 ? COIN : h > .27 ? SILVER : COIND;
   }

   private static double[] add(double[] a, double[] b, double t) {
      return v(a[0] + b[0] * t, a[1] + b[1] * t, a[2] + b[2] * t);
   }

   /** A coin with a rim and a boss, to be looked at from near. */
   private static void struck(Sculpt S, double[] c, double[] n, double r, double thick, Mat m, Mat dark) {
      n = norm(n);
      S.disc(c, n, r * .9, thick * .72, 8, dark);
      S.ring(c, n, r * .93, r * .16, thick, 14, m, 0);
      S.disc(c, n, r * .5, thick * .98, 6, m);
   }

   /** One of the thousands. */
   private static void small(Sculpt S, double[] c, double[] n, double r, double thick, Mat m) {
      S.disc(c, n, r, thick, 3, m);
   }

   private static void ball(Sculpt S, double x, double y, double z, double r, Mat m) {
      for (int i = 0; i < 3; i++) {
         double[] n = i == 0 ? v(0, 0, 1) : i == 1 ? v(1, 0, 0) : v(0, 1, 0);
         S.disc(v(x, y, z), n, r, r * .74, 8, m);
         S.disc(v(x, y, z), n, r * .78, r * 1.26, 8, m);
      }
   }

   // ---------------------------------------------------------------- Gulp

   private static final double[][] BODY = {{-28, 7, 6, 19}, {-22, 17, 13, 18}, {-12, 25, 19, 20.5}, {0, 28, 21, 23}, {9, 26, 18, 25}};

   private static double[] skin(int j, double a) {
      double[] b = BODY[j];
      return v(Math.cos(a) * b[1], Math.max(1.4, b[3] + Math.sin(a) * b[2]), b[0]);
   }

   /** The upper half of the clasp, from one hinge over the top to the other; {@code in} is how far within it. */
   private static double[] clasp(double a, double in) {
      double s = Math.sin(a) * (17 - in);
      return v(Math.cos(a) * (25 - in), 27 + s * .84, 9 + s * .62);
   }

   private static double[] lower(double a, double in) {
      double s = Math.sin(a) * (17 - in);
      return v(Math.cos(a) * (25 - in), 24.6 + s * .80, 11.4 + s * .68);
   }

   static void gulp(Sculpt S) {
      // the wave it pushes when it swims
      S.bone("wave", null, v(0, 0, 0));
      S.disc(v(0, 1.5, 0), v(0, 1, 0), 27, 5, 7, COIND); S.disc(v(0, 5, 1), v(0, 1, 0), 20, 5, 7, COIN); S.disc(v(0, 9, 2), v(0, 1, 0), 12.5, 4, 6, COIND);
      for (int i = 0; i < 46; i++) {
         double a = i * 2.39996, t = Math.sqrt((i + .5) / 46), r = 31 * t, y = 12 * (1 - t * t) + 1.4;
         small(S, v(Math.sin(a) * r, y, Math.cos(a) * r + 1), v(Math.sin(a) * t + .5 * (hash(i, 1, 2) - .5), .9, Math.cos(a) * t + .5 * (hash(i, 2, 2) - .5)), 4.4 + 1.6 * hash(i, 3, 2), 1.3, metal(hash(i, 4, 2)));
      }
      for (int i = 0; i < WAVES; i++) {
         double a = Math.PI * 2 * i / WAVES, r = 31;
         S.bone("w" + i, "wave", v(Math.sin(a) * r, 1, Math.cos(a) * r));
         small(S, v(Math.sin(a) * r, 2.4, Math.cos(a) * r), v(Math.sin(a), .8, Math.cos(a)), 5, 1.4, metal(hash(i, 5, 2)));
      }

      S.bone("trunk", null, v(0, 0, 0));
      S.disc(v(0, 21, -13), v(0, 0, 1), 17.5, 12, 6, HIDED); S.disc(v(0, 23, -1), v(0, 0, 1), 19.5, 14, 6, HIDED);
      int n = 16;
      for (int j = 0; j + 1 < BODY.length; j++) {
         for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * (i + .5) / n, half = Math.PI / n;
            double[] p = skin(j, a), q = skin(j + 1, a), side = sub(skin(j + 1, a + half), skin(j + 1, a - half));
            double wide = Math.sqrt(dot(side, side)) * 1.12, fold = 1.4 * Math.sin(i * 2.4 + j);
            if (wide < 1) continue;
            Mat m = p[1] < 6 ? HIDED : hash(i, j, 6) > .74 ? HIDEL : hash(i, j, 6) < .22 ? HIDED : HIDE;
            S.bar(add(p, sub(q, p), -.06), add(q, sub(q, p), .06), side, wide, 3.6 + fold * .5, m);
            // a fold between two of them
            if ((i * 5 + j * 3) % 4 == 0 && p[1] > 8) {
               double[] e = skin(j, a + half), f = skin(j + 1, a + half);
               S.bar(e, f, side, 2.6, 5.6, HIDEL);
            }
         }
      }
      S.disc(v(0, 19, -28.6), v(0, 0, 1), 8, 3, 6, HIDE);
      // the seam down its back, sewn long ago with thick thread
      for (int j = 1; j + 1 < BODY.length; j++) {
         for (int k = 0; k < 3; k++) {
            double[] c = mix(skin(j, Math.PI / 2), skin(j + 1, Math.PI / 2), (k + .5) / 3);
            S.bar(v(c[0] - 2.6, c[1] + 2, c[2] - 1.4), v(c[0] + 2.6, c[1] + 2, c[2] + 1.4), v(0, 0, 1), 1.1, 1.1, THREAD);
            S.bar(v(c[0] + 2.6, c[1] + 2, c[2] - 1.4), v(c[0] - 2.6, c[1] + 2, c[2] + 1.4), v(0, 0, 1), 1.1, 1.1, THREAD);
         }
      }
      // coins have grown into it, like scales
      for (int i = 0; i < 34; i++) {
         double a = Math.PI * (.12 + .76 * hash(i, 1, 9)), at = .4 + 2.9 * hash(i, 2, 9);
         int j = (int)at;
         double[] p = mix(skin(j, a), skin(j + 1, a), at - j), o = norm(v(Math.cos(a), Math.sin(a), -.25 - .2 * hash(i, 5, 9)));
         if (Math.abs(p[0]) < 4) continue;
         small(S, add(p, o, 1.9), v(o[0] + .3 * (hash(i, 3, 9) - .5), o[1], o[2] - .35), 3.1 + 1.7 * hash(i, 4, 9), 1.3, metal(hash(i, 6, 9)));
      }
      // a patch on its flank
      double[] pa = mix(skin(2, .35), skin(3, .35), .4), po = norm(v(Math.cos(.35), Math.sin(.35), -.1));
      S.bar(add(add(pa, po, 1.6), v(0, 0, 1), -6), add(add(pa, po, 1.6), v(0, 0, 1), 6), v(-Math.sin(.35), Math.cos(.35), 0), 11, 1.6, PATCH);
      for (int i = 0; i < 5; i++) for (int s = -1; s <= 1; s += 2) {
         double[] c = add(add(pa, po, 2.6), v(-Math.sin(.35), Math.cos(.35), 0), s * 5.4);
         S.bar(v(c[0] - s * .8, c[1] - s * 1.4, -4.8 + i * 2.4 + pa[2]), v(c[0] + s * .8, c[1] + s * 1.4, -4.2 + i * 2.4 + pa[2]), v(0, 0, 1), .8, .8, THREAD);
      }

      // the inside: dark, with silk round it, and what it had last
      S.disc(v(0, 25, 6), v(0, .2, 1), 18, 5, 7, THROAT);
      for (int i = 0; i < 14; i++) {
         double a = Math.PI * 2 * i / 14, b = Math.PI * 2 * (i + 1) / 14, low = Math.sin((a + b) / 2);
         S.bar(v(Math.cos(a) * 18.6, 25 + Math.sin(a) * 18.2, 8 - 3.6 * Math.sin(a)), v(Math.cos(b) * 18.6, 25 + Math.sin(b) * 18.2, 8 - 3.6 * Math.sin(b)), v(0, 0, 1), 5, 5, low < -.3 ? HIDED : SILKD);
      }
      // under the lining, for when the pouch hangs away from it
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * (1.02 + i * .1067), b = a + Math.PI * .1067;
         S.bar(v(Math.cos(a) * 21.6, 25 + Math.sin(a) * 21.4, 8.6), v(Math.cos(b) * 21.6, 25 + Math.sin(b) * 21.4, 8.6), v(0, 0, 1), 9, 2, i % 3 == 1 ? HIDE : HIDED);
         if (i > 0 && i < 8) {
            double m = (a + b) / 2;
            S.bar(v(Math.cos(m) * 22, 25 + Math.sin(m) * 21.8, 11), v(Math.cos(m) * 15, 25 + Math.sin(m) * 14.6, 13.6), v(-Math.sin(m), Math.cos(m), 0), 7.6, 2, i % 3 == 0 ? HIDE : HIDED);
         }
      }
      S.ring(v(0, 24, 9.4), v(0, .2, 1), 13, 3.4, 3, 12, SILK, 0);
      for (int i = 0; i < 7; i++) small(S, v(-9 + i * 3, 15.6 + 2 * hash(i, 1, 3), 11 + 2 * hash(i, 2, 3)), v(hash(i, 3, 3) - .5, 1, hash(i, 4, 3) - .5), 3.4, 1.2, metal(hash(i, 5, 3)));
      // the upper lip and its brass
      int parts = 12;
      for (int i = 0; i < parts; i++) {
         double a = Math.PI * (i + .02) / parts, b = Math.PI * (i + 1.0) / parts, m = (a + b) / 2;
         S.bar(clasp(a, 0), clasp(b, 0), v(0, -.6, .8), 4.2, 3.2, BRASSY);
         S.bar(clasp(a, 2.2), clasp(b, 2.2), v(0, -.6, .8), 2, 2, BRASSD);
         double[] f = clasp(m, 0), k = skin(3, m), l = sub(clasp(b, 0), clasp(a, 0));
         double[] mid = mix(f, k, .5);
         mid[1] += 1.6 * Math.sin(m);
         S.bar(f, mid, l, 7.4, 3, i % 3 == 0 ? HIDEL : HIDE); S.bar(mid, k, l, 8, 3, i % 4 == 1 ? HIDED : HIDE);
         S.bar(clasp(m, 2.6), v(Math.cos(m) * 15, 25 + Math.sin(m) * 12, 7.4), l, 6.4, 1.2, i % 2 == 0 ? SILK : SILKD);
         if (i > 1 && i < parts - 2 && i % 2 == 0) {
            double[] c = clasp(m, 0);
            S.box(c[0] - .9, c[1] + .4, c[2] + .8, c[0] + .9, c[1] + 2.2, c[2] + 2.6, BRASSD);
         }
      }
      for (int q = -1; q <= 1; q += 2) {
         S.disc(v(q * 25.6, 26, 9.6), v(1, 0, 0), 4.6, 4.4, 8, BRASSY); S.disc(v(q * 27, 26, 9.6), v(1, 0, 0), 2.4, 4, 6, BRASSD);
      }
      S.bone("eyeL", "trunk", v(5.4, 41.6, 19.4));
      S.limb(v(3.2, 40.6, 19), v(5.6, 46, 19.4), 3.4, BRASSD);
      eye(S, "L", "eyeL", 5.8, 50, 19.6);
      // the lower half: a pouch
      S.bone("jaw", "trunk", v(0, 26, 9.6));
      for (int i = 0; i < parts; i++) {
         double a = Math.PI * (i + .02) / parts, b = Math.PI * (i + 1.0) / parts, m = (a + b) / 2, c = Math.cos(m), s = Math.sin(m);
         double[] l = sub(lower(b, 0), lower(a, 0)), f = lower(m, 0), belly = v(c * 28, 17 + 3 * s, 11 + 15 * s), chin = v(c * 21, 6.4, 11 + 11 * s), under = v(c * 15, 4.6, 6 + 3 * s);
         S.bar(lower(a, 0), lower(b, 0), v(0, -.6, .8), 4.2, 3.2, BRASSY);
         S.bar(lower(a, 2.2), lower(b, 2.2), v(0, -.6, .8), 2, 2, BRASSD);
         S.bar(add(f, sub(belly, f), -.02), add(belly, sub(belly, f), .08), l, 8.2, 3, hash(i, 1, 14) > .6 ? HIDEL : HIDE);
         S.bar(belly, add(chin, sub(chin, belly), .08), v(-s, 0, c), 8.4, 3, hash(i, 2, 14) > .7 ? HIDEL : hash(i, 2, 14) < .3 ? HIDED : HIDE);
         S.bar(chin, under, v(-s, 0, c), 7, 2.6, HIDED);
         // silk within
         double[] g = lower(m, 3), h = v(c * 24, 16 + 3 * s, 10 + 12.6 * s), k = v(c * 17, 8.6, 10 + 8 * s);
         S.bar(g, h, l, 7, 1.2, i % 2 == 0 ? SILK : SILKD); S.bar(h, k, v(-s, 0, c), 6.6, 1.2, i % 2 == 0 ? SILKD : SILK);
         if (i > 0 && i < parts - 1) {
            // teeth: coins, on edge
            double[] t = lower(m, 3.4);
            small(S, add(t, v(0, .55, -.62), 1.6), v(-s * .3, .7, .6), 2.7, 1, i % 3 == 0 ? COPPER : COIN);
         }
      }
      S.disc(v(0, 4.4, 8), v(0, 1, 0), 17, 2, 8, HIDED);
      S.disc(v(0, 8.4, 9), v(0, 1, 0), 11, 2, 6, SILKD);
      for (int i = 0; i < 9; i++) small(S, v(-10 + 20 * hash(i, 1, 15), 10.2 + hash(i, 2, 15), 6 + 8 * hash(i, 3, 15)), v(.5 * (hash(i, 4, 15) - .5), 1, .5 * (hash(i, 5, 15) - .5)), 3.2, 1.1, metal(hash(i, 6, 15)));
      S.bar(v(-16, 13.4, 23.6), v(-6, 11.8, 27.4), v(0, 1, 0), 1.2, 1, THREAD); S.bar(v(15, 15, 24), v(8, 10, 26), v(0, 1, 0), 1.2, 1, THREAD);
      S.bone("eyeR", "jaw", v(-5.4, 39, 22.4));
      S.limb(v(-3.2, 38.4, 22), v(-5.6, 44, 22.4), 3.4, BRASSD);
      eye(S, "R", "eyeR", -5.8, 48.4, 22.6);
      // hands to dig with
      for (int q = -1; q <= 1; q += 2) {
         String side = q > 0 ? "L" : "R";
         S.bone("arm" + side, "trunk", v(q * 22, 17, 2));
         S.limb(v(q * 21, 18, 2), v(q * 31, 11, 6), 9.4, HIDE); S.bar(v(q * 27, 16, 2), v(q * 33, 10, 8), v(0, 0, 1), 7, 7, HIDEL);
         S.bone("hand" + side, "arm" + side, v(q * 32, 8, 8));
         S.bar(v(q * 32, 5.4, 5), v(q * 33.4, 3.6, 15), v(1, 0, 0), 12, 6, HIDE); S.bar(v(q * 32, 8, 6), v(q * 33.2, 6.4, 13), v(1, 0, 0), 8, 2, HIDEL);
         for (int i = 0; i < 4; i++) {
            double x = q * 33.4 + (i - 1.5) * 3.3;
            S.bar(v(x, 4, 13.6), v(x + (i - 1.5) * .7, 2.8, 18.4), v(1, 0, 0), 2.9, 3.4, HIDED);
            S.shard(v(x + (i - 1.5) * .7, 3, 17.6), v(x + (i - 1.5) * 1.2, .8, 24), 2.6, BRASSY);
         }
         S.bone("leg" + side, "trunk", v(q * 17, 12, -15));
         S.limb(v(q * 17, 13, -14), v(q * 23, 6, -16), 9, HIDED); S.bar(v(q * 23, 3, -19), v(q * 25, 2.4, -9), v(1, 0, 0), 8, 5, HIDE);
         for (int i = -1; i <= 1; i++) S.shard(v(q * 25 + i * 2.4, 2.2, -9.6), v(q * 25.6 + i * 3, .8, -5.6), 2, BRASSD);
      }
      // a tail with a tassel
      S.bone("tail", "trunk", v(0, 20, -28));
      S.tube(v(0, 20, -28), v(0, 25, -41), 2.4, 2.4, ROPE);
      S.bone("tassel", "tail", v(0, 25, -41));
      ball(S, 0, 24, -41.6, 2.6, BRASSY);
      for (int i = 0; i < 9; i++) { double a = Math.PI * 2 * i / 9; S.bar(v(Math.sin(a) * 1.4, 22.4, -41.6 + Math.cos(a) * 1.4), v(Math.sin(a) * 3.6, 12.6 - 2 * hash(i, 1, 17), -42 + Math.cos(a) * 3.6), v(Math.cos(a), 0, -Math.sin(a)), 1.7, 1.2, i % 3 == 0 ? THREAD : SILK); }
   }

   /** A brass ball that looks at you, and the lid it shuts. */
   private static void eye(Sculpt S, String side, String parent, double x, double y, double z) {
      ball(S, x, y, z, 6.2, BRASSY);
      S.bone("look" + side, parent, v(x, y, z));
      S.disc(v(x, y, z + 5.6), v(0, 0, 1), 3.9, 1.6, 8, EYEG); S.ring(v(x, y, z + 5.7), v(0, 0, 1), 4.2, 1.1, 2, 10, BRASSD, 0);
      S.box(x - .75, y - 3.3, z + 5.4, x + .75, y + 3.3, z + 6.7, SLIT);
      S.bone("lid" + side, parent, v(x, y, z));
      for (int i = 0; i < 5; i++) { double a = Math.toRadians(-52 + i * 26); S.bar(v(x - 5.4, y + Math.sin(a) * 6.8, z + Math.cos(a) * 6.8), v(x + 5.4, y + Math.sin(a) * 6.8, z + Math.cos(a) * 6.8), v(0, Math.cos(a), -Math.sin(a)), 3.5, 1.2, i % 2 == 0 ? BRASSD : BRASSY); }
   }

   /** All that shows of it on the heap: its two eyes and the top of its clasp. */
   private static void knobs(Sculpt S) {
      S.bone("up", null, v(0, 0, 0));
      for (int q = -1; q <= 1; q += 2) {
         String side = q > 0 ? "L" : "R";
         S.limb(v(q * 2, -1, 0), v(q * 5.8, 4.6, 0), 3.4, BRASSD);
         S.limb(v(q * 2, 0, 0), v(-q * 13, -3.4, -3), 3.8, BRASSY);
         eye(S, side, "up", q * 5.8, 8, q * -.8);
      }
   }

   // ---------------------------------------------------------------- the others

   /** A coin with six legs, and the same coin on its edge. */
   private static void tuppence(Sculpt S) {
      S.bone("body", null, v(0, 6, 0));
      struck(S, v(0, 7, 0), v(0, 1, .12), 8, 2.2, COIN, COIND);
      S.disc(v(0, 5.6, 0), v(0, 1, .12), 5, 2.4, 6, LEG);
      for (int i = 0; i < 12; i++) { double a = Math.PI * 2 * i / 12; S.box(Math.sin(a) * 5.4 - .45, 7.4 - Math.cos(a) * .6, Math.cos(a) * 5.4 - .45, Math.sin(a) * 5.4 + .45, 8.5 - Math.cos(a) * .6, Math.cos(a) * 5.4 + .45, COPPER); }
      small(S, v(-3, 8.4, -3), v(.2, 1, .1), 2.2, .8, VERDI);
      for (int q = -1; q <= 1; q += 2) {
         String side = q > 0 ? "L" : "R";
         S.bone("stalk" + side, "body", v(q * 2.4, 7, 6));
         S.limb(v(q * 2.4, 6.6, 6), v(q * 3, 11, 8), 1, LEG); ball(S, q * 3, 12, 8.4, 1.7, PALE); S.box(q * 3 - .5, 11.2, 9.6, q * 3 + .5, 12.8, 10.4, SLIT);
         S.bone("claw" + side, "body", v(q * 5, 5.4, 5));
         S.limb(v(q * 5, 5.4, 5), v(q * 8, 4.6, 8.6), 1.6, LEG); S.limb(v(q * 8, 4.6, 8.6), v(q * 5.6, 4.2, 12), 1.8, LEG); S.shard(v(q * 5.6, 4.4, 11.6), v(q * 2.6, 5, 14.4), 1.8, COPPER); S.shard(v(q * 5.6, 3.8, 11.6), v(q * 3, 3, 14), 1.4, COPPER);
         for (int k = 0; k < 3; k++) {
            double z = -4.4 + k * 3.6;
            S.bone("leg" + side + k, "body", v(q * 5, 5.4, z));
            S.limb(v(q * 5, 5.4, z), v(q * 10, 8, z * 1.3), 1.5, LEG); S.limb(v(q * 10, 8, z * 1.3), v(q * 12, 0, z * 1.6), 1.2, COPPER);
         }
      }
      S.bone("wheel", null, v(0, 8, 0));
      struck(S, v(0, 8, 0), v(1, 0, 0), 8, 2.2, COIN, COIND);
      for (int i = 0; i < 6; i++) { double a = Math.PI * 2 * i / 6; S.limb(v(1.6, 8 + Math.sin(a) * 3, Math.cos(a) * 3), v(1.8, 8 + Math.sin(a + .6) * 5.6, Math.cos(a + .6) * 5.6), .9, LEG); }
      S.disc(v(1.2, 11, 3), v(1, 0, 0), 1.2, 1.4, 5, PALE);
      S.bone("flat", null, v(0, 1.2, 0));
      struck(S, v(0, 1.2, 0), v(0, 1, 0), 8, 2.2, COIN, COIND);
      for (int q = -1; q <= 1; q += 2) S.disc(v(q * 2.6, 2.4, 4.6), v(0, 1, 0), 1.1, .6, 5, PALE);
   }

   /** A bucket on a rope. Its lip is at 22; the rope goes up out of sight. */
   private static void dipper(Sculpt S) {
      S.bone("line", null, v(0, 34, 0));
      for (int i = 0; i < 9; i++) S.box(-.8, 34 + i * 112, -.8, .8, 34 + (i + 1) * 112, .8, ROPE);
      for (int i = 0; i < 40; i++) S.bar(v(-1, 35 + i * 5, .9), v(1, 38 + i * 5, .9), v(0, 1, 0), 1, .7, THREAD);
      S.bone("body", null, v(0, 34, 0));
      ball(S, 0, 34, 0, 1.8, HOOP);
      int n = 12;
      for (int i = 0; i < n; i++) {
         double a = Math.PI * 2 * i / n, c = Math.cos(a), s = Math.sin(a);
         S.bone("stave" + i, "body", v(s * 7, 4, c * 7));
         S.bar(v(s * 7, 3, c * 7), v(s * 9.4, 22 + (i % 3 == 0 ? 1 : 0), c * 9.4), v(c, 0, -s), 4.7, 1.8, i % 4 == 1 ? STAVED : STAVE);
      }
      S.bone("tub", "body", v(0, 12, 0));
      S.disc(v(0, 4.4, 0), v(0, 1, 0), 7, 2, 6, STAVED); S.disc(v(0, 17.4, 0), v(0, 1, 0), 8, 1, 8, WATERY);
      S.ring(v(0, 6.6, 0), v(0, 1, 0), 7.9, 1.2, 2, 12, HOOP, 0); S.ring(v(0, 18.6, 0), v(0, 1, 0), 9.5, 1.2, 2, 12, HOOP, 0);
      for (int q = -1; q <= 1; q += 2) {
         // two knots in the wood look at you
         S.disc(v(q * 3.4, 13, 8.7), v(q * .3, -.15, 1), 2.5, 1, 7, STAVED); S.disc(v(q * 3.4, 13, 9.3), v(q * .3, -.15, 1), 1.7, .8, 7, WETEYE); S.box(q * 3.5 - .4, 11.8, 9.4, q * 3.5 + .4, 14.2, 10.2, SLIT);
         S.bar(v(q * 1.2, 15.4, 9.6), v(q * 6, 17, 8.4), v(0, 1, 0), 1.4, 1.4, STAVED);
         S.limb(v(q * 9.6, 20, 0), v(q * 8, 28, 0), 1.2, HOOP); S.limb(v(q * 8, 28, 0), v(0, 33.4, 0), 1.2, HOOP); S.disc(v(q * 10, 20, 0), v(1, 0, 0), 1.8, 1.4, 6, HOOP);
      }
      for (int i = 0; i < 5; i++) S.bar(v(-6 + i * 3, 4, i % 2 == 0 ? 6 : -6), v(-6.6 + i * 3.2, -3 - 4 * hash(i, 1, 21), i % 2 == 0 ? 6.4 : -6.4), v(1, 0, 0), 1.8, .8, i % 2 == 0 ? WEED : WEEDD);
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * 2 * i / 3, c = Math.cos(a), s = Math.sin(a);
         S.bone("hook" + i, "body", v(s * 4, 3, c * 4));
         S.limb(v(s * 4, 3.4, c * 4), v(s * 7, -2, c * 7), 1.6, HOOP); S.limb(v(s * 7, -2, c * 7), v(s * 6, -7, c * 6), 1.5, HOOP); S.shard(v(s * 6.2, -6.6, c * 6.2), v(s * 1.4, -9.4, c * 1.4), 1.8, SILVER);
      }
   }

   /** A wish nobody granted: a hooded cloak of well water, a blank coin for a face. */
   private static void wellwisher(Sculpt S) {
      S.bone("puddle", null, v(0, 0, 0));
      S.disc(v(0, .3, 0), v(0, 1, 0), 9, .7, 8, WATERY); S.ring(v(0, .5, 0), v(0, 1, 0), 9, 1, .8, 14, CLOAKL, 0);
      S.bone("body", null, v(0, 2, 0));
      S.limb(v(0, 6, 0), v(0, 24, 0), 5.4, CLOAKD);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9, c = Math.cos(a), s = Math.sin(a);
         S.bar(v(s * 5.4, 13, c * 4.6), v(s * 3.6, 24, c * 3), v(c, 0, -s), 4.2, 1.4, i % 3 == 0 ? CLOAKD : CLOAK);
         S.bone("hem" + i, "body", v(s * 5.4, 13, c * 4.6));
         S.bar(v(s * 5.2, 13.6, c * 4.4), v(s * 7.8, 2.4 + 1.6 * hash(i, 1, 24), c * 7), v(c, 0, -s), 5.6, 1.3, i % 3 == 1 ? CLOAKD : i % 3 == 2 ? CLOAKL : CLOAK);
         S.bone("body", null, null);
      }
      // the shoulders, and weed hung over them
      S.bar(v(-6.4, 23.4, 0), v(6.4, 23.4, 0), v(0, 0, 1), 6.4, 3.4, CLOAK);
      for (int i = 0; i < STRANDS; i++) {
         double x = -6 + i * 2.4, l = 7 + 7 * hash(i, 1, 25), z = i % 2 == 0 ? 3.4 : -3.6;
         S.bone("strand" + i, "body", v(x, 24.6, z));
         S.bar(v(x, 25, z), v(x + .5, 25 - l, z * 1.3), v(1, 0, 0), 1.6, .8, i % 2 == 0 ? WEED : WEEDD);
      }
      S.bone("head", "body", v(0, 25, 0));
      S.disc(v(0, 29.4, 1.2), v(0, 0, 1), 4, 2, 6, DARKS);
      small(S, v(0, 29.2, 2.7), v(0, -.08, 1), 3.4, .8, PALE); S.ring(v(0, 29.2, 2.9), v(0, -.08, 1), 3.2, .6, 1, 12, COIN, 0);
      for (int q = -1; q <= 1; q += 2) {
         S.bar(v(q * 5, 25.4, .2), v(q * 4.7, 31.4, .8), v(0, 0, 1), 6.6, 1.6, CLOAK); S.bar(v(q * 4.8, 30.8, .8), v(q * .2, 36, .2), v(0, 0, 1), 7, 1.7, q > 0 ? CLOAKL : CLOAK);
         S.bar(v(q * 4.6, 25.6, 4), v(q * 4.4, 31.2, 4.6), v(0, 0, 1), 1.4, 2.2, CLOAKL); S.bar(v(q * 4.6, 30.8, 4.6), v(q * .2, 35.8, 3.9), v(0, 0, 1), 1.4, 2.2, CLOAKL);
         S.bar(v(q * 2.4, 25, -3.4), v(q * 1.6, 34.4, -2.6), v(1, 0, 0), 5, 1.8, CLOAK);
      }
      // its tip hangs down behind
      S.bar(v(0, 35.4, 0), v(0, 33.6, -5), v(1, 0, 0), 5, 3.4, CLOAK); S.bar(v(0, 34, -4.4), v(0, 29.6, -7), v(1, 0, 0), 3.6, 2.8, CLOAKD); S.bar(v(0, 30.2, -6.8), v(0, 25.4, -7.2), v(1, 0, 0), 2.2, 2, CLOAKD);
      S.box(-4.4, 24.6, -2, 4.4, 26.4, 3.4, CLOAKD);
      for (int q = -1; q <= 1; q += 2) {
         String side = q > 0 ? "L" : "R";
         S.bone("arm" + side, "body", v(q * 6, 23, 0));
         S.limb(v(q * 6, 23.4, 0), v(q * 7.6, 17, 2), 3, CLOAK);
         S.bone("fore" + side, "arm" + side, v(q * 7.6, 17, 2));
         S.limb(v(q * 7.6, 17.4, 1.6), v(q * 3, 15.6, 8), 3.4, CLOAKL); S.bar(v(q * 6.8, 16.4, 3), v(q * 4.4, 10, 6), v(0, 0, 1), 3.4, 1, CLOAKD);
         S.limb(v(q * 3.2, 15.6, 7.6), v(q * 1.6, 15.8, 10), 1.5, WATERY);
         for (int k = 0; k < 3; k++) S.limb(v(q * 1.6, 15.2 + k * .7, 9.8), v(q * .4, 14.6 + k * 1.1, 12), .6, WATERY);
      }
      S.bone("coin", "foreR", v(0, 16.6, 11.6));
      struck(S, v(0, 16.6, 11.6), v(0, 1, .2), 3, .9, COIN, COIND);
      S.bone("drop", null, v(0, 3, 10));
      struck(S, v(0, 3, 10), v(1, 0, 0), 3, .9, COIN, COIND);
   }

   // ---------------------------------------------------------------- the fight's things

   /** A great coin: 5.2 across. It lies so flat that nobody stumbles. */
   private static void great(Sculpt S) {
      S.bone("coin", null, v(0, 0, 0));
      double r = GateE4Well.GREAT * 16;
      S.disc(v(0, .1, 0), v(0, 1, 0), r * .95, 2, 14, COIN); S.ring(v(0, .6, 0), v(0, 1, 0), r * .96, r * .09, 2.6, 28, BRASSY, 0); S.ring(v(0, .5, 0), v(0, 1, 0), r * .74, 1.4, 2.2, 26, COIND, 0);
      for (int i = 0; i < 20; i++) { double a = Math.PI * 2 * i / 20; S.disc(v(Math.sin(a) * r * .84, .9, Math.cos(a) * r * .84), v(0, 1, 0), 1.6, 1.6, 4, BRASSY); }
      // struck on it: a well, a hand over it, a coin falling
      S.box(-11, 0, 4, 11, 1.7, 17, COIND); S.box(-12.6, 0, 1, 12.6, 1.9, 5, BRASSY);
      for (int k = 0; k < 2; k++) for (int i = 0; i < 3; i++) S.box(-10 + i * 7 + k * 1.5 - (k == 1 && i == 0 ? 0 : 0), 1.2, 6 + k * 5, -5 + i * 7 - k * 1.5, 1.95, 10 + k * 5, COIN);
      S.disc(v(0, 1, -5), v(0, 1, 0), 3.4, 1.9, 8, BRASSY);
      S.bar(v(17, 1, -26), v(7, 1, -17), v(1, 0, 1), 10, 1.8, BRASSY); for (int i = 0; i < 4; i++) S.bar(v(9 - i * 3, 1, -20 + i * 2.2), v(2 - i * 3, 1, -13 + i * 2.2 - (i == 0 ? 3 : 0)), v(1, 0, 1), 2.2, 1.7, BRASSY);
      S.bone("crack", "coin", v(0, 0, 0));
      double[] at = v(-30, 1.3, 14);
      for (int i = 0; i < 9; i++) {
         double[] to = v(at[0] + 6 + 2 * hash(i, 1, 30), 1.3, at[2] - 3.4 + 8 * (hash(i, 2, 30) - .5));
         S.bar(at, to, v(0, 0, 1), 1.6 + 1.2 * hash(i, 3, 30), 1.6, SLIT);
         if (i % 3 == 1) S.bar(at, v(at[0] + 4, 1.3, at[2] + (i > 4 ? -13 : 12)), v(1, 0, 0), 1.2, 1.5, SLIT);
         at = to;
      }
   }

   /** Coins that run round with the floor, in four rings. */
   private static void whirl(Sculpt S) {
      for (int k = 0; k < 4; k++) {
         S.bone("r" + k, null, v(0, 0, 0));
         double r = (3.4 + k * 3.7) * 16;
         int n = 12 + k * 9;
         for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * (i + .7 * hash(i, k, 31)) / n, q = r + 26 * (hash(i, k, 32) - .5);
            small(S, v(Math.sin(a) * q, 1.8 + 1.6 * hash(i, k, 33), Math.cos(a) * q), v(.7 * (hash(i, k, 34) - .5), 1, .7 * (hash(i, k, 35) - .5)), 4 + 3 * hash(i, k, 36), 1.3, metal(hash(i, k, 37)));
         }
      }
   }

   // ---------------------------------------------------------------- what always lies there

   private static void hall(Sculpt S) {
      for (int arr = 0; arr < 2; arr++) {
         S.bone("all" + arr, null, v(0, 0, 0));
         S.at(0, 0, 0, 0, 1);
         strewn(S, arr);
         leaning(S, arr);
      }
      heap(S);
      rope(S);
      S.bone("all0", null, null);
      crank(S);
      S.bone("root", null, null);
      ladder(S);
      S.at(0, 0, 0, 0, 1);
   }

   /** Coins over coins, wherever hunters walk. */
   private static void strewn(Sculpt S, int arr) {
      int side = GateE4Well.side(arr);
      for (int i = 0; i < 1500; i++) {
         double a = i * 2.39996, r = 25.4 * Math.sqrt((i + .5) / 1500), x = Math.sin(a) * r + hash(i, 1, 40) - .5, z = Math.cos(a) * r + hash(i, 2, 40) - .5;
         if (Math.hypot(x, z) > 25.4 || Math.hypot(x, z - GateE4Well.HEAPZ) < GateE4Well.HEAP || GateE4Well.landing(x, z) && hash(i, 3, 40) > .12 || Math.hypot(x - GateE4Well.WRECK[arr][0], z - GateE4Well.WRECK[arr][1]) < 5.4) {
            continue;
         }
         boolean covered = false;
         for (double[] g : GateE4Well.GREATS[arr]) covered |= Math.hypot(x - g[0], z - g[1]) < GateE4Well.GREAT + .5;
         if (covered) continue;
         double y = GateE4Well.ground(arr, Math.round(x), Math.round(z)), size = 4 + 4 * Math.pow(hash(i, 4, 40), 2), tilt = r > 17 ? .5 : .12;
         boolean stands = r > 15 && hash(i, 5, 40) > .93;
         double[] n = stands ? v(hash(i, 6, 40) - .5, .35, hash(i, 7, 40) - .5) : v(tilt * (hash(i, 6, 40) - .5), 1, tilt * (hash(i, 7, 40) - .5));
         small(S, v(x * 16, y * 16 + (stands ? size * .7 : .5 + .7 * hash(i, 8, 40)), z * 16), n, size, 1.1, metal(hash(i, 9, 40)));
      }
   }

   /** Large old ones against the wall. */
   private static void leaning(Sculpt S, int arr) {
      for (int i = 0; i < 18; i++) {
         double a = Math.toRadians(i * 20 + 9 + 7 * hash(i, 1, 41)), r = 24.2, x = Math.sin(a) * r, z = Math.cos(a) * r, size = 14 + 16 * hash(i, 2, 41);
         if (GateE4Well.landing(x, z) || x * GateE4Well.side(arr) > 18 && Math.abs(z - GateE4Well.DRAIN) < 5) continue;
         double y = GateE4Well.ground(arr, Math.round(x), Math.round(z)) * 16;
         struck(S, v(x * 16, y + size * .55, z * 16), v(-Math.sin(a), .5 + .3 * hash(i, 3, 41), -Math.cos(a)), size, 3, i % 5 == 2 ? VERDI : i % 3 == 1 ? COPPER : COIN, i % 3 == 1 ? LEG : COIND);
      }
   }

   /** The coins on the heap: they go with it. */
   private static void heap(Sculpt S) {
      S.bone("heap", null, v(0, 0, 0));
      for (int i = 0; i < 150; i++) {
         double a = i * 2.39996, t = Math.sqrt((i + .5) / 150), r = 5.2 * t, x = Math.sin(a) * r, z = GateE4Well.HEAPZ + Math.cos(a) * r;
         double y = GateE4Well.heap(Math.round(x), Math.round(z));
         if (i < 4) continue;
         small(S, v(x * 16, y * 16 + 1 + 1.4 * hash(i, 1, 42), z * 16), v(Math.sin(a) * t * .7, 1, Math.cos(a) * t * .7), 4.6 + 3 * hash(i, 2, 42), 1.3, metal(hash(i, 3, 42)));
      }
      for (int i = 0; i < 5; i++) {
         double a = i * 1.3 + .4;
         struck(S, v(Math.sin(a) * 50, 22 + 5 * hash(i, 1, 43), GateE4Well.HEAPZ * 16 + Math.cos(a) * 50), v(Math.sin(a), 1.1, Math.cos(a)), 9 + 4 * hash(i, 2, 43), 2, i % 2 == 0 ? COIN : COPPER, COIND);
      }
   }

   /** The rope, all the way up, and a bucket on its end. */
   private static void rope(Sculpt S) {
      S.bone("rope", null, v(0, 0, 0));
      double foot = 11.6 * 16, top = (GateE4Well.TOP + 6) * 16;
      for (int i = 0; i < 10; i++) S.box(-1.3, foot + (top - foot) * i / 10, -1.3, 1.3, foot + (top - foot) * (i + 1) / 10, 1.3, ROPE);
      S.bone("bucket", null, v(0, foot, 0));
      double b = foot - 36;
      for (int i = 0; i < 14; i++) { double a = Math.PI * 2 * i / 14, c = Math.cos(a), s = Math.sin(a); S.bar(v(s * 8.6, b, c * 8.6), v(s * 11.6, b + 22, c * 11.6), v(c, 0, -s), 5, 1.8, i % 5 == 1 ? STAVED : STAVE); }
      S.disc(v(0, b + 1, 0), v(0, 1, 0), 9, 2, 6, STAVED); S.ring(v(0, b + 4, 0), v(0, 1, 0), 9.8, 1.2, 2.4, 12, HOOP, 0); S.ring(v(0, b + 18, 0), v(0, 1, 0), 11.8, 1.2, 2.4, 12, HOOP, 0);
      for (int q = -1; q <= 1; q += 2) { S.limb(v(q * 11.6, b + 20, 0), v(q * 9, b + 30, 0), 1.4, HOOP); S.limb(v(q * 9, b + 30, 0), v(0, foot, 0), 1.4, HOOP); }
   }

   /** The iron crank of the winch that has fallen in. */
   private static void crank(Sculpt S) {
      S.at(GateE4Well.WRECK[0][0] - 4.6, .6, GateE4Well.WRECK[0][1], 0, 1);
      S.disc(v(-2, 6, 0), v(1, 0, 0), 7, 4, 8, HOOP);
      S.limb(v(-4, 6, 0), v(-7, 44, 16), 4, HOOP); S.limb(v(-6, 44, 16), v(-24, 45, 17), 4, HOOP); S.limb(v(-11, 44.4, 16.4), v(-24, 45, 17), 6, STAVE);
      S.ring(v(30, 0, 0), v(1, 0, 0), 36, 5, 5, 20, ROPE, 0); S.ring(v(74, 0, 0), v(1, 0, 0), 35.5, 5, 5, 20, ROPE, .1);
      S.tube(v(60, 34, 14), v(40, -4, 74), 6, 3, ROPE); S.tube(v(40, -4, 74), v(4, -6, 96), 3, 3, ROPE);
   }

   /** Somebody had a ladder once. */
   private static void ladder(Sculpt S) {
      S.at(-9.6, 1.2, 22.2, -24, 1);
      for (int q = -1; q <= 1; q += 2) S.limb(v(q * 8, 0, -10), v(q * 8, 150 - (q > 0 ? 34 : 0), 34 - (q > 0 ? 10 : 0)), 2.8, STAVED);
      for (int i = 0; i < 9; i++) if (i != 3 && i != 6) S.limb(v(-9, 12 + i * 13, -6.4 + i * 3.8), v(9, 12 + i * 13 - (i == 5 ? 6 : 0), -6.4 + i * 3.8), 2, STAVE);
   }
}
