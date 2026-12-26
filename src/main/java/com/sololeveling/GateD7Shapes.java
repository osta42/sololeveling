package com.sololeveling;

import java.util.List;

/**
 * What is carved in The Low-Tide Court (docs/gates/d7-low-tide-court.md, section 6). The King and his seats are drawn as in
 * the concept (tools/GateConceptD7.java), with the same numbers.
 */
final class GateD7Shapes extends Sculpt {
   static final Mat DRY = mat(ROCK, 0, .05, 0xe0cba0, 0xd8c296, 0xe8d5ae), DAMP = mat(ROCK, 0, .3, 0xb89c74, 0xae926a, 0xc2a67e), POOLB = mat(ROCK, 0, .5, 0x5f8f8c, 0x54827f, 0x6b9c98),
      PLATE = mat(CLOTH, 0, .25, 0xe6dcd2, 0xd8ccc4, 0xf2eae0), PLATEP = mat(CLOTH, 0, .25, 0xb98a9c, 0xa8788c, 0xc89cac), PLATED = mat(CLOTH, 0, .15, 0x7a5a70, 0x6c4e62, 0x88687e), DARKI = mat(CLOTH, 0, 0, 0x2a1c26, 0x221620),
      SHELLA = mat(CLOTH, .03, .3, 0xf0d4bc, 0xe8c8ae, 0xf8e0ca), SHELLB = mat(CLOTH, .03, .3, 0xe39a7c, 0xd88c70, 0xeca88c), SHELLC = mat(CLOTH, .03, .3, 0xc26a5a, 0xb45e50),
      STALK = mat(CLOTH, 0, .4, 0x4a3038, 0x40282f, 0x563a42), LIP = mat(CLOTH, .25, .3, 0xe0762e, 0xd0681f), FLESH = mat(CLOTH, .12, .5, 0xf0b09c, 0xe6a28e, 0xf8bfae), FEATHER = mat(CLOTH, .22, .3, 0xc0562a, 0xac4a22, 0xd06a38), PEARL = mat(GLOW, 2.6, 0, 0xffc8b0), GOLDE = mat(GLOW, 3, 0, 0xffd060),
      ANCH = mat(METAL, 0, .5, 0x5c3f33, 0x50352a, 0x6a4a3c), RUST = mat(METAL, 0, .3, 0x8f5230, 0x7e4626, 0xa0603a), CLAW = mat(CLOTH, 0, .5, 0x8c4a3c, 0x7c4034, 0x9c5848), KELP = mat(CLOTH, 0, .4, 0x5c6a2c, 0x505e26, 0x6a7834),
      WOODG = mat(PLANK, 0, .1, 0x8a7a68, 0x7c6d5c, 0x988876), WOODD = mat(PLANK, 0, .1, 0x54463a, 0x483b30, 0x605044), WOODT = mat(PLANK, 0, .15, 0x4f7a78, 0x446c6a), GILTW = mat(METAL, 0, .6, 0xa88a4c, 0x8c7848, 0x7f8468, 0xb8964e), PANEW = mat(TILE, 0, .9, 0x35505a, 0x2c444e), GULLW = mat(CLOTH, .15, 0, 0xf4f4f0), GULLG = mat(CLOTH, .1, 0, 0x8c949c),
      FARW = mat(PLANK, 0, 0, 0x5c5a5c, 0x525054), RAGF = mat(STAINED, 0, 0, 0xc8c4b8, 0xbab6aa), FOAMW = mat(CLOTH, .3, .2, 0xf4f8f6, 0xe8f0ee), REDC = mat(CLOTH, 0, .05, 0x9c3038, 0x8a2830, 0xae3c44);
   private static final Mat STONE_S = mat(ROCK, 0, .1, 0x6a6a70, 0x5f5f66, 0x75757b), BELLB = mat(METAL, 0, .9, 0x8a7440, 0x7a6636, 0x9a844c), BELLG = mat(METAL, 0, .6, 0x5c8a78, 0x4e7a6a, 0x6c9a88), CRABR = mat(CLOTH, .05, .5, 0xc4583a, 0xb04c30, 0xd46a48), CRABL = mat(CLOTH, .05, .4, 0xe8b088, 0xdca078, 0xf2c09a),
      BLADE = mat(CLOTH, 0, .6, 0x7a7040, 0x6c6236, 0x8a804c), BLADEL = mat(CLOTH, 0, .6, 0xc8b88a, 0xbaa97a, 0xd6c89c), BLADEI = mat(CLOTH, .08, .6, 0xe6dcea, 0xd8ccdc), SOFT = mat(CLOTH, .1, .4, 0xf2dcc0, 0xe6ceb0, 0xf8e8d2), SANDC = mat(ROCK, 0, .05, 0xd8c296, 0xcfb88a, 0xe0cba0), BUCKET = mat(PLANK, 0, .1, 0x4f7a9a, 0x446c8a), SEAW = mat(CRYSTAL, .25, .9, 0x4c9ca0, 0x5cacb0, 0x408e94);
   /** He is drawn this much larger than his numbers. */
   static final double KING = 1.25;
   static final int PLATES = 8, SHIPS = 5, GULLS = 9, WAVES = 26;
   /** Ships aground, far out: x, z, yaw, size. */
   static final double[][] AFAR = {{52, -118, 58, 1.25}, {-70, -140, -40, 1.4}, {6, -205, 80, 1.5}, {128, -150, 20, 1.6}, {-150, -96, 60, 1.5}};
   static final List<String> NAMES = List.of("hall", "king", "seat0", "seat1", "seat2", "seat3", "bell", "razor", "cone", "anchor", "castle", "crown", "wave");

   private GateD7Shapes() {
   }

   static void shape(String name, Sculpt s) {
      switch (name) {
         case "hall" -> hall(s);
         case "king" -> {
            s.at(0, 0, 0, 0, KING);
            king(s);
         }
         case "seat0", "seat1", "seat2", "seat3" -> seat(s, name.charAt(4) - '0');
         case "bell" -> bell(s);
         case "razor" -> razor(s);
         case "cone" -> cone(s);
         case "anchor" -> thrown(s);
         case "castle" -> castle(s);
         case "crown" -> {
            s.at(0, -50 * KING / 16, 0, 0, KING);
            plates(s, "root");
            s.bone("heart", "root", v(0, 50, 0));
            s.disc(v(0, 50.6, 0), v(0, 1, 0), 8, 1.4, 8, SHELLB);
            for (int i = 0; i < 7; i++) {
               double a = i * .9;
               s.limb(v(Math.cos(a) * 3, 51, Math.sin(a) * 3), v(Math.cos(a) * 13, 51.6, Math.sin(a) * 13), .8, FEATHER);
            }
         }
         case "wave" -> wave(s);
         default -> {
         }
      }
   }

   private static void lathe(Sculpt s, double[][] p, int parts, double t, Mat[] m) {
      for (int i = 0; i + 1 < p.length; i++) {
         for (int k = 0; k < parts; k++) {
            double a = Math.PI * 2 * k / parts, c = Math.cos(a), n = Math.sin(a), r = Math.max(p[i][0], p[i + 1][0]);
            s.bar(v(c * p[i][0], p[i][1], n * p[i][0]), v(c * p[i + 1][0], p[i + 1][1], n * p[i + 1][0]), v(-n, 0, c), 2 * Math.PI * r / parts * 1.05, t, hash(i, k, 21) > .72 ? m[1] : m[0]);
         }
      }
   }

   // ---------------------------------------------------------------- the King

   /** One barnacle: six plates that lean together over a dark mouth. */
   private static void barnacle(Sculpt S, double[] c, double[] n, double r, double h, int seed) {
      n = norm(n);
      double[] u = norm(cross(Math.abs(n[1]) > .9 ? v(1, 0, 0) : v(0, 1, 0), n)), q = cross(n, u);
      int k = r < 1.6 ? 4 : 6;
      for (int i = 0; i < k; i++) {
         double a = Math.PI * 2 * i / k + seed, g = Math.cos(a), s = Math.sin(a), t = .52, hh = h * (.84 + .3 * hash(i, seed, 3));
         double[] o = v(u[0] * g + q[0] * s, u[1] * g + q[1] * s, u[2] * g + q[2] * s), side = cross(n, o);
         S.bar(v(c[0] + o[0] * r, c[1] + o[1] * r, c[2] + o[2] * r), v(c[0] + o[0] * r * t + n[0] * hh, c[1] + o[1] * r * t + n[1] * hh, c[2] + o[2] * r * t + n[2] * hh), side, r * (k == 4 ? 1.35 : 1.02), r * .3, (i + seed) % 3 == 0 ? PLATEP : PLATE);
      }
      S.disc(v(c[0] + n[0] * h * .55, c[1] + n[1] * h * .55, c[2] + n[2] * h * .55), n, r * .66, h * .2, 3, DARKI);
   }

   /** A goose barnacle: a dark stalk with a white bill at its end, edged in orange. */
   private static void goose(Sculpt S, double[] a, double[] b, double s) {
      double[] d = norm(sub(b, a)), e = v(b[0] + d[0] * 4.4 * s, b[1] + d[1] * 4.4 * s, b[2] + d[2] * 4.4 * s);
      S.limb(a, b, 1.3 * s, STALK);
      S.bar(b, e, v(1, 0, 0), 2.7 * s, 1.2 * s, PLATE); S.bar(b, mix(b, e, .8), v(1, 0, 0), 3.1 * s, .7 * s, LIP);
      S.limb(mix(b, e, .7), v(e[0] + d[0] * 1.6 * s, e[1] + d[1] * 1.6 * s, e[2] + d[2] * 1.6 * s), 1.1 * s, PLATE);
   }


   /** The Barnacle King. Sixteenths of a block at scale 1; his crown closed ends at 72, his shell behind him at 84. */
   private static void king(Sculpt S) {
      // the robe: a hill of barnacles that has grown down to the sand
      S.bone("skirt", null, v(0, 0, 0));
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * 2 * i / 16, c = Math.cos(a), s = Math.sin(a), r = 17 + 2.4 * hash(i, 1, 2);
         S.bar(v(c * r, .4, s * r * .9), v(c * 10.4, 33, s * 8.6), v(-s, 0, c), 6.6, 1.8, i % 3 == 0 ? PLATED : i % 2 == 0 ? PLATEP : PLATE);
         S.bar(v(c * (r + .8), 0, s * (r + .8) * .9), v(c * (r - 2), 9 + 5 * hash(i, 3, 2), s * (r - 2) * .9), v(-s, 0, c), 4.6, 1.6, i % 2 == 0 ? PLATE : PLATEP);
      }
      for (int i = 0; i < 46; i++) {
         double a = i * 2.39996, y = 1.5 + 27 * hash(i, 5, 2), c = Math.cos(a), s = Math.sin(a), r = 18.4 - y * .25, k = 1.5 + 2.6 * hash(i, 6, 2) * (1.15 - y / 45);
         barnacle(S, v(c * r, y, s * r * .88), v(c, .34, s), k, k * 1.25, i);
      }
      for (int i = 0; i < 9; i++) { double a = Math.PI * (1.08 + .84 * i / 8), c = Math.cos(a), s = Math.sin(a); S.tube(v(c * 13, 18, s * 11), v(c * (24 + 7 * hash(i, 1, 8)), .8, s * (26 + 8 * hash(i, 2, 8))), 1, 1.3, i % 2 == 0 ? KELP : STALK); }
      // the trunk, in great plates, and the ship's chain he wears for a belt
      S.bone("trunk", null, v(0, 30, 0));
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * (i + .5) / 10, c = Math.cos(a), s = Math.sin(a);
         S.bar(v(c * 11, 29, s * 8.8), v(c * 9.4, 50, s * 7.4), v(-s, 0, c), 6.8, 2.2, i % 2 == 0 ? PLATE : PLATEP);
         S.bar(v(c * 11.8, 29, s * 9.6), v(c * 10.4, 46 - 5 * hash(i, 2, 5), s * 8.3), v(-s, 0, c), 1.6, 1.4, PLATED);
      }
      for (int i = 0; i < 22; i++) { double a = Math.PI * 2 * i / 22, c = Math.cos(a), s = Math.sin(a); S.ring(v(c * 12.6, 31.4 - 1.6 * Math.max(0, s), s * 10.6), i % 2 == 0 ? v(0, 1, 0) : v(c, 0, s), 1.5, .6, .6, 6, i % 5 == 0 ? RUST : ANCH, 0); }
      S.disc(v(0, 29.4, 11.8), v(0, 0, 1), 3.2, 1.2, 8, GILTW); S.disc(v(0, 29.4, 12.6), v(0, 0, 1), 1.9, .8, 6, PLATED);
      for (int i = 0; i < 12; i++) { double a = i * 2.39996 + 1, y = 34 + 13 * hash(i, 4, 4), c = Math.cos(a), s = Math.sin(a); if (s < -.4) continue; double k = 1.2 + 1.6 * hash(i, 5, 4); barnacle(S, v(c * 11.4, y, s * 9.2), v(c, .2, s), k, k * 1.2, i + 3); }
      // the fan of a giant scallop, grown to his back when he sat against it
      S.bone("fan", "trunk", v(0, 38, -9));
      for (int i = -8; i <= 8; i++) {
         double a = Math.toRadians(i * 11.6), r = 43 - Math.abs(i) * .9 + (i % 2 == 0 ? 1.4 : 0), g = Math.sin(a), c = Math.cos(a);
         double[] p0 = v(g * 5, 38 + c * 5, -10), p1 = v(g * r * .5, 38 + c * r * .5, -14.5), p2 = v(g * r * .84, 38 + c * r * .84, -14), p3 = v(g * r, 38 + c * r, -11.6);
         Mat m = i % 2 == 0 ? SHELLA : SHELLB;
         S.bar(p0, p1, v(c, -g, 0), 5.4, 1.5, m); S.bar(p1, p2, v(c, -g, 0), 7.8, 1.5, m); S.bar(p2, p3, v(c, -g, 0), 9.1, 1.4, m);
         if (i % 2 == 0) { S.bar(v(p0[0], p0[1], p0[2] + 1), v(p1[0], p1[1], p1[2] + 1.1), v(c, -g, 0), 1.6, 1, SHELLB); S.bar(v(p1[0], p1[1], p1[2] + 1.1), v(p2[0], p2[1], p2[2] + 1.1), v(c, -g, 0), 2.2, 1, SHELLB); S.bar(v(p2[0], p2[1], p2[2] + 1.1), v(p3[0], p3[1], p3[2] + 1), v(c, -g, 0), 2.6, 1, SHELLA); }
         for (double t : new double[] {.34, .66, .9}) { double q = r * t; S.bar(v(g * q - c * 4 * t, 38 + c * q + g * 4 * t, -13.2 + (t > .8 ? 1 : 0)), v(g * q + c * 4 * t, 38 + c * q - g * 4 * t, -13.2 + (t > .8 ? 1 : 0)), v(g, c, 0), .9, 1, SHELLC); }
      }
      for (int s = -1; s <= 1; s += 2) S.bar(v(s * 2, 38, -11), v(s * 12, 36, -11.4), v(0, 1, 0), 6, 1.8, SHELLB);
      for (int i = 0; i < 9; i++) { double a = Math.toRadians(-80 + 160 * hash(i, 1, 30)), r = 26 + 14 * hash(i, 2, 30), k = 1.3 + 1.7 * hash(i, 3, 30); barnacle(S, v(Math.sin(a) * r, 38 + Math.cos(a) * r, -12.4), v(0, .1, 1), k, k, i); }
      // the mantle: goose barnacles where a king wears ermine
      S.bone("mantle", "trunk", v(0, 50, 0));
      S.ring(v(0, 49.6, 0), v(0, 1, 0), 9.6, 4, 3.4, 14, STALK, 0);
      for (int t = 0; t < 2; t++) for (int i = 0; i < 21; i++) {
         double a = Math.PI * 2 * (i + t * .5) / 21, c = Math.cos(a), s = Math.sin(a), r = 14 + t * 1.6 + 1.6 * hash(i, t, 40), y = 41.5 - t * 4.4 - 4.5 * hash(i, t, 41);
         goose(S, v(c * 9.6, 50.4 - t, s * 8.6), v(c * r, y, s * (r - 2.4)), .95 + .3 * hash(i, t, 42));
      }
      // what is inside: a soft pale head that the light hurts
      S.bone("head", "trunk", v(0, 51, 0));
      S.disc(v(0, 53, 0), v(0, 1, 0), 6.8, 5, 7, FLESH); S.disc(v(0, 58.4, .4), v(0, 1, 0), 7, 8, 7, FLESH); S.disc(v(0, 63.4, 0), v(0, 1, 0), 5, 3, 6, FLESH);
      for (int s = -1; s <= 1; s += 2) { S.disc(v(s * 3, 59, 6.6), v(s * .3, .05, 1), 2.6, 1.2, 7, DARKI); S.disc(v(s * 3, 59.1, 7.3), v(s * .3, .05, 1), 1.8, .8, 6, GOLDE); S.disc(v(s * 3, 59.1, 7.9), v(s * .3, .05, 1), .7, .6, 4, DARKI); S.bar(v(s * .3, 60.3, 8.2), v(s * 6.4, 63, 5.8), v(0, 1, 0), 2, 1.8, PLATED); }
      for (int i = -2; i <= 2; i++) S.limb(v(i * 1.3, 55.6, 6.8), v(i * 2.1, 49.6 - (i & 1), 9.2), 1.1, i % 2 == 0 ? FLESH : FEATHER);
      S.disc(v(0, 53, 0), v(0, 1, 0), 7.4, 1, 8, PEARL);
      // his feathers: the feet a barnacle fishes with, a crown of them
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12 + .13, c = Math.cos(a), s = Math.sin(a), l = i % 2 == 0 ? 1 : .78;
         String b = "feather" + i;
         S.bone(b, "head", v(c * 3.4, 62, s * 3.4));
         double[] last = v(c * 3.4, 62, s * 3.4);
         for (int k = 1; k <= 6; k++) {
            double t = k / 6.0, r = 3.4 + 14 * l * Math.sin(t * 1.9), y = 62 + 27 * l * Math.sin(t * 2.05) * .98;
            double[] p = v(c * r, y, s * r);
            S.limb(last, p, 1.9 - t * .9, FEATHER);
            if (k > 1) for (int q = -1; q <= 1; q += 2) for (double f : new double[] {.25, .75}) { double[] m = mix(last, p, f); S.limb(m, v(m[0] - s * q * (4.6 - 2.6 * t) + c * 1.8, m[1] + 2.8, m[2] + c * q * (4.6 - 2.6 * t) + s * 1.8), .6, t > .5 ? LIP : FEATHER); }
            last = p;
         }
      }
      plates(S, "head");
      // arms of an old crab, and the anchor
      for (int s = -1; s <= 1; s += 2) {
         String n = s > 0 ? "right" : "left";
         S.bone(n + "arm", "trunk", v(s * 11, 46, 1));
         double[] sh = v(s * 11, 46, 1), el = v(s * 20, 34, 3), wr = v(s * 19, 25, 15);
         barnacle(S, v(s * 12, 47, 1), v(s, .5, .1), 5.4, 5, 7 + s);
         S.limb(sh, el, 5.4, CLAW); S.limb(mix(sh, el, .25), mix(sh, el, .8), 6.4, PLATEP); S.disc(el, v(0, 0, 1), 3.4, 5, 6, PLATED);
         S.bone(n + "fore", n + "arm", el);
         S.limb(el, wr, 4.8, CLAW); S.bar(mix(el, wr, .1), mix(el, wr, .72), v(1, 0, 0), 6.8, 5.6, PLATE); for (int k = 0; k < 3; k++) S.shard(mix(el, wr, .2 + k * .24), v(el[0] + s * 5, mix(el, wr, .2 + k * .24)[1] + 1, mix(el, wr, .1 + k * .24)[2]), 2, PLATEP);
         S.bone(n + "hand", n + "fore", wr);
         S.disc(wr, sub(wr, el), 3.4, 3.4, 6, CLAW);
         for (int k = 0; k < 3; k++) { double[] o = v(wr[0] + (k - 1) * 2.4, wr[1] - 1.4, wr[2] + 3.4), e = v(o[0] - s * 1.4, o[1] - (s > 0 ? 3.4 : 1.6), o[2] + (s > 0 ? -1.2 : 5)); S.limb(wr, o, 2.2, CLAW); S.shard(o, e, 2, STALK); }
         S.limb(wr, v(wr[0] - s * 4, wr[1] + 1.4, wr[2] + 2.6), 2, CLAW);
      }
      S.bone("anchor", "righthand", v(19, 23.4, 17));
      anchor(S, 19, 17);
   }

   /** Eight plates that shut over all of him. */
   private static void plates(Sculpt S, String parent) {
      // the crown: eight plates that shut over all of it
      for (int i = 0; i < PLATES; i++) {
         double a = Math.PI * 2 * (i + .5) / PLATES, c = Math.cos(a), s = Math.sin(a), h = 74 + 4 * hash(i, 1, 50) + (i % 2 == 0 ? 3 : 0);
         S.bone("plate" + i, parent, v(c * 9.4, 51, s * 9.4));
         double[] f = v(c * 9.8, 50, s * 9.8), m = v(c * 8.4, 62, s * 8.4), t = v(c * 3.4, h, s * 3.4), side = v(-s, 0, c);
         S.bar(f, m, side, 8, 1.8, i % 2 == 0 ? PLATE : PLATEP); S.bar(m, mix(m, t, .62), side, 6.2, 1.6, i % 2 == 0 ? PLATE : PLATEP); S.bar(mix(m, t, .5), t, side, 3.4, 1.4, i % 2 == 0 ? PLATE : PLATEP);
         for (int q = -1; q <= 1; q++) S.bar(v(f[0] * 1.08 - s * q * 2.4, 50.4, f[2] * 1.08 + c * q * 2.4), v(m[0] * 1.09 - s * q * 1.7, 62 + 3 * hash(i, q + 2, 6), m[2] * 1.09 + c * q * 1.7), side, .9, 1, q == 0 ? PLATE : PLATED);
         S.bar(v(c * 8.6, 51, s * 8.6), v(c * 7.2, 62, s * 7.2), side, 6.6, .6, SHELLB); S.bar(v(c * 7.3, 62, s * 7.3), v(c * 3.2, h - 4, s * 3.2), side, 3.6, .6, SHELLB);
         if (i % 2 == 0) { double k = 1.6 + hash(i, 3, 9); barnacle(S, v(c * 9.7, 56, s * 9.7), v(c, .1, s), k, k * 1.1, i); }
      }
   }

   /** The anchor, its ring at the sand and its flukes high. */
   private static void anchor(Sculpt S, double x, double z) {
      S.limb(v(x, 1, z), v(x, 84, z), 2.7, ANCH); for (int i = 0; i < 6; i++) S.limb(v(x, 8 + i * 13, z), v(x, 11 + i * 13, z), 3.5, i % 2 == 0 ? RUST : ANCH);
      S.limb(v(x - 11, 9, z), v(x + 11, 9, z), 2.6, WOODD); for (int s = -1; s <= 1; s += 2) S.disc(v(x + s * 11, 9, z), v(1, 0, 0), 1.9, 1.4, 5, RUST);
      S.ring(v(x, -1, z), v(0, 0, 1), 2.6, .9, .9, 9, RUST, 0);
      for (int s = -1; s <= 1; s += 2) { double[] last = v(x, 84, z); for (int k = 1; k <= 5; k++) { double a = k / 5.0 * 1.25; double[] p = v(x + s * 19 * Math.sin(a), 84 - 15 * (1 - Math.cos(a)) - 1.5 * k, z); S.limb(last, p, 3.6 - k * .22, ANCH); last = p; } S.shard(v(last[0] - s * 3.4, last[1] - 5, z), v(last[0] + s * 4.6, last[1] + 5.5, z), 4.4, ANCH); S.shard(v(last[0] - s * 1, last[1] - 5, z + .4), v(last[0] + s * 1.6, last[1] + 9, z + .4), 5.2, RUST); }
      S.shard(v(x, 82, z), v(x, 93, z), 4.6, ANCH);
      for (int i = 0; i < 6; i++) { double k = 1.1 + 1.2 * hash(i, 8, 8), a = i * 2.1; barnacle(S, v(x + Math.cos(a) * 1.4, 30 + i * 8.6, z + Math.sin(a) * 1.4), v(Math.cos(a), .2, Math.sin(a)), k, k * 1.2, i); }
   }

   /** A seat of this court: 0 a scallop on ribs of a ship, 1 the bow of a boat on end, 2 a giant spiral, 3 a chair of ships' wheels. */
   private static void seat(Sculpt S, int kind) {
      S.blocksAt(0, 1, 0, 0);
      int g = kind * 7 + 5;
      for (int i = 0; i < 6; i++) young(S, v((hash(i, g, 1) - .5) * 5, .1, (hash(i, g, 2) - .5) * 3.4), .3 + .3 * hash(i, g, 3), i);
      if (kind == 0) {
         for (int s = -1; s <= 1; s += 2) { S.limb(v(s * 1.7, 0, 1.2), v(s * 1.9, 1.9, 1), .46, WOODD); S.limb(v(s * 1.9, 1.9, 1.4), v(s * 1.8, 2, -1.2), .4, WOODG); S.limb(v(s * 1.6, 0, -1.2), v(s * 2.1, 5, -1.8), .5, WOODD); }
         S.bar(v(0, 1.2, 1.4), v(0, 1.2, -1.4), v(1, 0, 0), 3.4, .36, WOODG);
         for (int i = -5; i <= 5; i++) { double a = Math.toRadians(i * 15), r = 5 - Math.abs(i) * .12; double[] p = v(0, 1.4, -1.2), m = v(Math.sin(a) * r * .6, 1.4 + Math.cos(a) * r * .6, -1.75), e = v(Math.sin(a) * r, 1.4 + Math.cos(a) * r, -1.5); S.bar(p, m, v(Math.cos(a), -Math.sin(a), 0), .92, .22, i % 2 == 0 ? SHELLA : SHELLB); S.bar(m, e, v(Math.cos(a), -Math.sin(a), 0), 1.36, .22, i % 2 == 0 ? SHELLA : SHELLB); }
      } else if (kind == 1) {
         for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 8; i++) { double y = .3 + i * .85, w = 2.1 * Math.sqrt(Math.max(.02, 1 - Math.pow(i / 8.4, 2))); S.bar(v(s * w, y, 1 - i * .06), v(0, y + .1, -1.9 - .3 * Math.sin(i * .4)), v(0, 1, 0), .82, .2, i % 4 == 1 ? WOODT : i % 2 == 0 ? WOODG : WOODD); }
         S.limb(v(0, 0, -2), v(0, 8, -1.6), .42, WOODD); S.bar(v(-1.8, 1.5, -.2), v(1.8, 1.5, -.2), v(0, 0, 1), 2, .3, WOODG);
      } else if (kind == 2) {
         for (int i = 0; i < 26; i++) { double a = i * .5 - .6, r = 3 * Math.pow(.925, i), y = 3 + Math.sin(a) * r * 1.1; S.disc(v(Math.cos(a) * r, y, -1.4 + i * .05), v(-Math.sin(a), Math.cos(a), .1), 1.35 * Math.pow(.925, i), 1.7 * Math.pow(.93, i), 6, i % 3 == 0 ? PLATEP : i % 3 == 1 ? SHELLA : PLATE); }
         S.bar(v(-1.7, 1.3, .3), v(1.7, 1.3, .3), v(0, 0, 1), 2.2, .5, PLATE); for (int s = -1; s <= 1; s += 2) S.limb(v(s * 1.5, 0, 1), v(s * 1.5, 1.2, .8), .5, PLATEP);
      } else {
         S.ring(v(0, 4, -1.4), v(0, 0, 1), 2, .34, .34, 14, WOODD, 0); S.ring(v(0, 4, -1.4), v(0, 0, 1), 1.9, .12, .5, 14, GILTW, 0); S.disc(v(0, 4, -1.3), v(0, 0, 1), .5, .5, 6, GILTW);
         for (int i = 0; i < 8; i++) { double a = Math.PI * i / 4; S.limb(v(0, 4, -1.4), v(Math.cos(a) * 2.8, 4 + Math.sin(a) * 2.8, -1.4), .22, WOODG); }
         for (int s = -1; s <= 1; s += 2) { S.disc(v(s * 1.7, .9, 0), v(1, 0, 0), .95, 1.5, 7, WOODG); for (double q : new double[] {-.5, .5}) S.ring(v(s * 1.7 + q, .9, 0), v(1, 0, 0), .98, .14, .2, 10, RUST, 0); }
         S.bar(v(-2, 1.9, 0), v(2, 1.9, 0), v(0, 0, 1), 2, .24, REDC); S.limb(v(-1.5, 0, -1.5), v(-1.5, 3, -1.5), .4, WOODD); S.limb(v(1.5, 0, -1.5), v(1.5, 3, -1.5), .4, WOODD);
      }
   }

   private static void young(Sculpt S, double[] c, double r, int i) {
      barnacle(S, c, v((hash(i, 1, 1) - .5) * .6, 1, (hash(i, 2, 1) - .5) * .6), r, r * 1.2, i);
   }

   // ---------------------------------------------------------------- creatures

   /** A bell and who lives in it. It looks to +z; the bell stands over it, mouth down, when it is shut. */
   private static void bell(Sculpt s) {
      s.bone("body", "root", v(0, 6, 0));
      s.disc(v(0, 8, 2), v(0, 1, -.1), 8, 5, 7, CRABR);
      s.disc(v(0, 10.6, 2), v(0, 1, -.1), 6.4, 1.6, 7, CRABL);
      s.box(-5, 5, 5, 5, 8, 10, CRABR);
      for (int i = 0; i < 5; i++) {
         s.limb(v(-3 + i * 1.5, 6, 9.6), v(-3.4 + i * 1.7, 3.4, 11), .8, CRABL);
      }
      for (int q = -1; q <= 1; q += 2) {
         s.bone(q < 0 ? "eyeL" : "eyeR", "body", v(q * 2.6, 10, 8));
         s.limb(v(q * 2.6, 10, 8), v(q * 3.4, 15, 9.6), 1.1, CRABL);
         s.disc(v(q * 3.4, 15.8, 9.7), v(0, 1, .4), 1.5, 2, 5, DARKI);
         s.disc(v(q * 3.4, 16.2, 10.6), v(0, .3, 1), .7, .6, 4, GOLDE);
         s.limb(v(q * 1.4, 9, 9.4), v(q * 5, 12, 19), .4, CRABL);
      }
      for (int i = 0; i < 6; i++) {
         int q = i < 3 ? -1 : 1, k = i % 3;
         double a = Math.toRadians(-34 + k * 34), c = Math.cos(a), n = Math.sin(a);
         s.bone("leg" + i, "body", v(q * 6, 7, 2 + n * 4));
         double[] hip = v(q * 6, 7, 2 + n * 4), knee = v(q * (6 + c * 8), 11.5, 2 + n * 11), foot = v(q * (6 + c * 13), 0, 2 + n * 16);
         s.limb(hip, knee, 2.6, CRABR);
         s.limb(knee, mix(knee, foot, .55), 2, CRABL);
         s.shard(mix(knee, foot, .5), foot, 1.7, CRABR);
      }
      // the small claw, and the great one, as large as the rest of it
      for (int q = -1; q <= 1; q += 2) {
         String side = q < 0 ? "L" : "R";
         double k = q < 0 ? .62 : 1.15;
         s.bone("arm" + side, "body", v(q * 6, 8, 8));
         s.limb(v(q * 6, 8, 8), v(q * 11, 7.6, 13), 3 * k, CRABR);
         s.bone("claw" + side, "arm" + side, v(q * 11, 7.6, 13));
         double x = q * 11, y = 7.6, z = 13;
         s.disc(v(x, y, z + 4 * k), v(1, 0, 0), 5 * k, 5 * k, 6, CRABR);
         s.disc(v(x, y, z + 4 * k), v(1, 0, 0), 3.6 * k, 5.6 * k, 5, CRABL);
         s.bar(v(x, y - 1.6 * k, z + 7 * k), v(x, y - 2 * k, z + 15 * k), v(1, 0, 0), 3 * k, 2.8 * k, CRABR);
         s.shard(v(x, y - 2 * k, z + 14 * k), v(x, y + .4 * k, z + 19 * k), 2.4 * k, STALK);
         s.bone("nip" + side, "claw" + side, v(x, y + 2.4 * k, z + 7 * k));
         s.bar(v(x, y + 2.4 * k, z + 6 * k), v(x, y + 5 * k, z + 14 * k), v(1, 0, 0), 2.8 * k, 3 * k, CRABR);
         s.shard(v(x, y + 5 * k, z + 13 * k), v(x, y + 1.6 * k, z + 19 * k), 2.4 * k, STALK);
         for (int i = 0; i < 3; i++) {
            s.box(x - .6, y + 1.8 * k + i * .6, z + (8.6 + i * 2) * k, x + .6, y + 3.4 * k + i * .6, z + (9.8 + i * 2) * k, CRABL);
         }
      }
      s.bone("bell", "root", v(0, 11, -3));
      lathe(s, new double[][] {{13.6, 0}, {12.6, 1.6}, {10.6, 5}, {9.4, 10}, {8.6, 15}, {7, 18.4}, {3.4, 20.4}}, 14, 1.5, new Mat[] {BELLB, BELLG});
      s.ring(v(0, .8, 0), v(0, 1, 0), 13.7, 1.4, 1.6, 16, BELLB, 0);
      s.ring(v(0, 6.6, 0), v(0, 1, 0), 10.9, .8, .9, 16, BELLG, 0);
      s.ring(v(0, 14.6, 0), v(0, 1, 0), 9.3, .8, .9, 14, BELLG, 0);
      s.disc(v(0, 20.4, 0), v(0, 1, 0), 3.8, 1.4, 6, BELLB);
      s.ring(v(0, 23, 0), v(0, 0, 1), 2.4, 1.3, 1.6, 8, BELLG, 0);
      s.disc(v(0, 16.5, 0), v(0, 1, 0), 7, 1, 6, DARKI);
      for (int i = 0; i < 13; i++) {
         double a = i * 2.39996, y = 1.5 + 13 * hash(i, 3, 22), r = 13 - y * .3, k = 1.1 + 1.3 * hash(i, 4, 22);
         barnacle(s, v(Math.cos(a) * r, y, Math.sin(a) * r), v(Math.cos(a), .25, Math.sin(a)), k, k * 1.2, i);
      }
      for (int i = 0; i < 4; i++) {
         double a = i * 1.7 + .4;
         s.bar(v(Math.cos(a) * 8, 18, Math.sin(a) * 8), v(Math.cos(a) * 12.4, 5 + 3 * hash(i, 5, 22), Math.sin(a) * 12.4), v(-Math.sin(a), 0, Math.cos(a)), 1.8, .5, KELP);
      }
   }

   /** Two long blades, hinged at the back, and the pale foot between them. */
   private static void razor(Sculpt s) {
      s.bone("soft", "root", v(0, 0, 0));
      s.limb(v(0, 0, 0), v(0, 28, 0), 3.4, SOFT);
      s.disc(v(0, 29, .4), v(0, 1, .2), 2.6, 4, 6, SOFT);
      s.bone("neck", "soft", v(0, 30, 0));
      for (int q = -1; q <= 1; q += 2) {
         s.limb(v(q * 1.3, 30, 0), v(q * 1.7, 37, 1.6), 1.9, SOFT);
         s.ring(v(q * 1.75, 37.4, 1.7), v(0, 1, .25), 1.2, .6, .7, 7, FEATHER, 0);
         s.disc(v(q * 2.3, 32, 2), v(q * .3, 0, 1), .9, .6, 4, DARKI);
      }
      for (int q = -1; q <= 1; q += 2) {
         s.bone(q < 0 ? "bladeL" : "bladeR", "root", v(0, 0, -3.4));
         double[] last = v(q * 2.6, -4, 0);
         for (int i = 1; i <= 8; i++) {
            double t = i / 8.0;
            double[] p = v(q * (2.6 + .7 * Math.sin(t * 3)), -4 + 41 * t, 2.6 * Math.sin(t * 2.9) - .4);
            s.bar(last, p, v(0, 0, 1), 8.6 - (i == 8 ? 1.6 : 0), 1.3, i % 3 == 0 ? BLADEL : BLADE);
            s.bar(v(last[0] - q * .8, last[1], last[2]), v(p[0] - q * .8, p[1], p[2]), v(0, 0, 1), 7.4, .5, BLADEI);
            s.bar(v(last[0] + q * .7, last[1], last[2] + 1.4), v(p[0] + q * .7, p[1], p[2] + 1.4), v(0, 0, 1), 1.2, .5, BLADEL);
            last = p;
         }
         for (int i = 0; i < 3; i++) {
            double y = 6 + 20 * hash(i, q + 2, 23), k = .9 + .7 * hash(i, q + 4, 23);
            barnacle(s, v(q * 4, y, 1.5), v(q, .1, .1), k, k * 1.2, i);
         }
      }
   }

   private static void cone(Sculpt s) {
      s.bone("cone", "root", v(0, 0, 0));
      barnacle(s, v(0, 0, 0), v(.06, 1, .04), 7.5, 11, 3);
      s.disc(v(0, 7, 0), v(0, 1, 0), 2.6, 1, 5, PEARL);
      for (int i = 0; i < 6; i++) {
         double a = i * 1.05 + .3, r = 8.5 + 3 * hash(i, 1, 24), k = 2.4 + 2.2 * hash(i, 2, 24);
         barnacle(s, v(Math.cos(a) * r, 0, Math.sin(a) * r), v(Math.cos(a) * .35, 1, Math.sin(a) * .35), k, k * 1.4, i);
      }
   }

   /** The anchor lying in the sand, one fluke deep, and fourteen links of its chain. */
   private static void thrown(Sculpt s) {
      s.at(0, 0, 0, 0, KING);
      s.bone("anchor", "root", v(0, 74, 0));
      anchor(s, 0, 0);
      for (int i = 0; i < 28; i++) {
         s.bone("link" + i, "root", v(0, 0, 0));
         s.ring(v(0, 0, 0), i % 2 == 0 ? v(1, 0, 0) : v(0, 1, 0), 2.2, .9, .9, 6, i % 4 == 0 ? RUST : ANCH, 0);
      }
   }

   /** The smallest seat of the court. */
   private static void castle(Sculpt s) {
      s.box(-9, 0, -7, 9, 5, 7, SANDC);
      for (int i = 0; i < 4; i++) {
         double x = i % 2 == 0 ? -9 : 9, z = i < 2 ? -7 : 7;
         s.disc(v(x, 5, z), v(0, 1, 0), 3.2, 10, 7, SANDC);
         s.disc(v(x, 10.6, z), v(0, 1, 0), 3.8, 1.6, 7, SANDC);
         s.shard(v(x, 11, z), v(x, 15.6, z), 3, SHELLA);
      }
      for (int i = -3; i <= 3; i++) {
         s.box(i * 2.2 - .6, 5, 6, i * 2.2 + .6, 6.4, 7.4, SANDC);
      }
      s.disc(v(0, 2.2, 7.4), v(0, 0, 1), 2.4, .8, 7, SHELLB);
      // the throne: a bucket turned over, with a cushion of weed
      s.disc(v(0, 9.6, -2), v(0, 1, 0), 4.4, 9, 9, BUCKET);
      s.ring(v(0, 6, -2), v(0, 1, 0), 4.7, .7, .9, 10, RUST, 0);
      s.disc(v(0, 14.4, -2), v(0, 1, 0), 3.4, .7, 6, KELP);
      s.disc(v(0, 18, -5), v(0, .1, 1), 4, .8, 7, SHELLA);
      s.bone("flag", "root", v(9, 14, 7));
      s.limb(v(9, 12, 7), v(9, 25, 7), .5, WOODG);
      s.bar(v(9, 24.6, 7), v(15.4, 21.6, 7), v(0, 1, 0), 3, .4, GULLW);
      s.bar(v(9, 24.6, 7), v(16, 21.2, 7), v(0, 1, 0), .5, .6, GULLG);
      s.bone("crab", "root", v(0, 1.4, 5));
      s.disc(v(0, 1.4, 5), v(0, 1, 0), 1.7, 1.4, 5, CRABR);
      for (int q = -1; q <= 1; q += 2) {
         s.limb(v(q * 1.2, 1.6, 6), v(q * 2.4, 1.8, 7.6), .8, CRABR);
         s.limb(v(q * .6, 2, 6), v(q * .7, 3, 6.4), .4, DARKI);
         for (int k = 0; k < 3; k++) {
            s.limb(v(q * 1.4, 1.2, 4.2 + k * .8), v(q * 3.2, 0, 3.6 + k * 1.2), .4, CRABR);
         }
      }
   }

   /** A wave, in pieces three blocks wide that run beside each other: a slope of water behind, a curl of foam before. It goes to +z. */
   private static void wave(Sculpt s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < WAVES; i++) {
         s.bone("w" + i, "root", v((i - WAVES / 2 + .5) * 3, 0, 0));
         for (int j = 0; j < 3; j++) {
            int n = i * 3 + j;
            double x = (n - WAVES * 1.5 + .5), k = 1 + .13 * Math.sin(n * .7) + .09 * Math.sin(n * 1.9 + 1), g = .16 * Math.sin(n * .9 + 2), w = 1.04;
            // the back, long and smooth; the face, hollow under the lip
            double[][] line = {{-.25, -4.2}, {.16, -2.6}, {.56 * k, -1.3}, {.92 * k, -.35}, {1.06 * k, .28}, {.94 * k, .74}};
            for (int m = 0; m + 1 < line.length; m++) {
               s.bar(v(x, line[m][0], line[m][1] + g), v(x, line[m + 1][0], line[m + 1][1] + g), v(1, 0, 0), w, .2, m < 3 ? SEAW : m == 3 && hash(n, 1, 25) > .5 ? SEAW : FOAMW);
            }
            s.bar(v(x, -.1, .1 + g), v(x, .5 * k, -.12 + g), v(1, 0, 0), w, .2, SEAW);
            s.bar(v(x, .45 * k, -.12 + g), v(x, .98 * k, .22 + g), v(1, 0, 0), w, .2, SEAW);
            // the lip breaks up as it falls, and boils along the sand
            for (int q = 0; q < 2; q++) {
               double px = x - .5 + hash(n, q, 26), r = .11 + .16 * hash(n, q, 27);
               s.shard(v(px, .98 * k, .6 + g), v(px + .2 * (hash(n, q, 28) - .5), .42 + .3 * hash(n, q, 29), 1.02 + g + .2 * hash(n, q, 30)), r * 1.5, FOAMW);
               px = x - .5 + hash(n, q, 31);
               s.disc(v(px, r * .5, .45 + g + .75 * hash(n, q, 32)), v(hash(n, q, 33) - .5, 1, hash(n, q, 34) - .5), r * 1.5, r * 1.3, 5, FOAMW);
            }
            if (hash(n, 5, 25) > .35) {
               s.bar(v(x, .3 * k, -2.1 - hash(n, 6, 25)), v(x + .3, .5 * k, -1.4), v(1, 0, 0), .3 + .4 * hash(n, 7, 25), .14, FOAMW);
            }
         }
      }
   }

   // ---------------------------------------------------------------- all that stands still

   private static void ship(Sculpt S, int n) {
      double[] at = AFAR[n];
      S.blocksAt(at[0], -1.4, at[1], at[2]);
      S.unit = at[3];
      S.bone("ship" + n, "root", v(0, 0, 0));
      for (int i = 0; i < 9; i++) { double l = 11 + i * .8, w = 2 + i * .35; for (int s = -1; s <= 1; s += 2) { S.bar(v(s * w, i * .8, -l), v(s * w * 1.1, i * .8, l * .7), v(0, 1, 0), .9, .4, FARW); S.bar(v(s * w * 1.1, i * .8, l * .7), v(0, i * .8 + .4, l * 1.05), v(0, 1, 0), .9, .4, FARW); } S.box(-w, i * .8, -l - .3, w, i * .8 + .8, -l, FARW); }
      for (int m = -1; m <= 1; m++) { double t = m == 0 ? 25 : 20; S.limb(v(0, 4, m * 7), v(.6, t, m * 7), .6, FARW); for (int j = 0; j < 3; j++) { double y = 11 + j * 4.6, w = 5.4 - j * 1.2; if (y > t) break; S.limb(v(-w, y, m * 7), v(w, y + .4, m * 7), .34, FARW); if (hash(m + 3, j, 67) > .4) for (int q = -1; q <= 1; q++) S.bar(v(q * w * .6, y, m * 7), v(q * w * .6, y - 3.4 * hash(q + 2, j, m + 70), m * 7 + .5), v(1, 0, 0), w * .58, .14, RAGF); } }
      S.limb(v(0, 7, 10), v(0, 11, 19), .44, FARW);
   }

   private static void gull(Sculpt S, int n) {
      double[] at = GateD7Tide.gull(n);
      S.at(at[0], at[1], at[2], 0, 1.1);
      S.bone("gull" + n, "root", v(0, 0, 0));
      S.limb(v(0, 0, -4), v(0, .6, 4), 3, GULLW); S.disc(v(0, 1.4, 5.4), v(0, 0, 1), 1.5, 2.6, 4, GULLW); S.limb(v(0, 1.2, 6.4), v(0, .8, 8.4), .7, LIP); S.bar(v(0, 0, -4), v(0, .2, -8), v(1, 0, 0), 2.6, .5, GULLW);
      for (int s = -1; s <= 1; s += 2) {
         S.bone("gull" + n + (s < 0 ? "L" : "R"), "gull" + n, v(s, .8, 0));
         S.bar(v(s * 1, .8, 1), v(s * 9, 3.6, 0), v(0, 0, 1), 4, .5, GULLG);
         S.bone("tip" + n + (s < 0 ? "L" : "R"), "gull" + n + (s < 0 ? "L" : "R"), v(s * 9, 3.6, 0));
         S.bar(v(s * 9, 3.6, 0), v(s * 18, 2, -3), v(0, 0, 1), 2.6, .4, GULLG);
      }
   }

   private static void hall(Sculpt S) {
      for (int i = 0; i < SHIPS; i++) {
         ship(S, i);
      }
      for (int i = 0; i < GULLS; i++) {
         gull(S, i);
      }
      S.blocksAt(0, 0, 0, 0);
      S.bone("still", "root", v(0, 0, 0));
      // the stern's crest: a shell between two scrolls, and the horn over the door
      double x = -3, z = -29.9;
      for (int i = -6; i <= 6; i++) {
         double a = Math.toRadians(i * 14), r = 3.3 - Math.abs(i) * .05, g = Math.sin(a), c = Math.cos(a);
         S.bar(v(x + g * .4, 17.2 + c * .4, z), v(x + g * r * .7, 17.2 + c * r * .7, z + .35), v(c, -g, 0), .62, .22, i % 2 == 0 ? SHELLA : SHELLB);
         S.bar(v(x + g * r * .7, 17.2 + c * r * .7, z + .35), v(x + g * r, 17.2 + c * r, z + .2), v(c, -g, 0), .84, .22, i % 2 == 0 ? SHELLA : SHELLB);
      }
      for (int s = -1; s <= 1; s += 2) {
         for (int i = 0; i < 15; i++) {
            double a = i * .5, r = 1.7 * Math.pow(.88, i);
            S.disc(v(x + s * (5.2 - Math.cos(a) * r), 17.6 + Math.sin(a) * r, z + .1), v(0, 0, 1), .42 * Math.pow(.94, i), .4, 4, GILTW);
         }
         for (int i = 0; i < 6; i++) {
            S.limb(v(s * (3.1 + .1 * Math.sin(i * 2)) - .3, 1.8 + i * .95, -30.1), v(s * (3.1 + .1 * Math.sin(i * 2 + 2)) - .3, 2.8 + i * .95, -30.1), .5, i % 2 == 0 ? GILTW : WOODD);
         }
         S.disc(v(s * 3.1 - .3, 7.9, -30), v(0, 0, 1), .6, .6, 7, GILTW);
      }
      S.limb(v(-1.6, 8.2, -29.7), v(.6, 8.4, -29.5), .34, GILTW);
      S.limb(v(.6, 8.4, -29.5), v(1.5, 9, -29.2), .56, GILTW);
      S.disc(v(1.7, 9.2, -29.1), v(1, .6, .3), .6, .3, 7, GILTW);
      // what has grown on her: barnacles low down, weed where the water stood
      for (int i = 0; i < 46; i++) {
         double px = -8 + 16 * hash(i, 1, 64), y = 2 + 4.6 * Math.pow(hash(i, 2, 64), 1.4), k = .2 + .36 * hash(i, 3, 64);
         if (Math.abs(px) > 3.6) {
            barnacle(S, v(px - y / 6, y, -30.45), v(0, .1, 1), k, k * 1.2, i);
         }
      }
      for (int i = 0; i < 22; i++) {
         double px = -8 + 16 * hash(i, 4, 64), y = 4.5 + 2.6 * hash(i, 5, 64);
         if (Math.abs(px) > 3.8) {
            S.bar(v(px, y, -30.4), v(px + .15, y - 1.4 - 2 * hash(i, 6, 64), -30.3), v(1, 0, 0), .4, .1, KELP);
         }
      }
      // rags on the yard of the stump
      for (int i = 0; i < 5; i++) {
         S.bone("rag" + i, "root", v(-8 + i * 2.4, 23.1, -35.5));
         S.bar(v(-8 + i * 2.4, 23.2, -35.5), v(-7.8 + i * 2.4, 20.4 - 2.4 * hash(i, 1, 63), -35.4), v(1, 0, 0), 2.1, .1, RAGF);
      }
      S.bone("still", "root", null);
      // what the last tide left: weed, shells, pebbles
      for (int i = 0; i < 230; i++) {
         double px = -33 + 66 * hash(i, 1, 93), pz = -38 + 66 * hash(i, 2, 93), k = .12 + .2 * hash(i, 3, 93);
         if (GateD7Place.inside(px, pz) < 2 || GateD7Tide.wet(px, pz)) {
            continue;
         }
         switch (i % 4) {
            case 0 -> {
               for (int j = 0; j < 4; j++) {
                  S.limb(v(px, .03, pz), v(px + Math.cos(j * 1.6 + i) * k * 2.4, .04 + .06 * hash(i, j, 5), pz + Math.sin(j * 1.6 + i) * k * 2.4), .07, KELP);
               }
            }
            case 1 -> S.disc(v(px, .05, pz), v(.3, 1, .2), k * .7, .1, 5, SHELLB);
            case 2 -> S.disc(v(px, .05, pz), v(-.2, 1, .3), k * .6, .1, 5, SHELLA);
            default -> S.disc(v(px, .03, pz), v(.1, 1, 0), k * .5, .12, 6, STONE_S);
         }
      }
   }
}
