import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * Concept art for gate e4, The Wishing Well (docs/gates/e4-wishing-well.md): the bottom of a well, a thousand years of coins,
 * and the old purse that swims in them. The figures are those of GateE4Shapes, number for number. Uses BossConcept's ray tracer.
 * Build and run: javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptE4.java
 * java -cp <tmp> GateConceptE4 docs/shots/gates/worlds/e4-wishing-well.png <scale> <samples>
 */
public class GateConceptE4 extends GateConcept {
   static final int WAVES = 14, HEMS = 9, STRANDS = 6;
   static final Mat COIN = mat(METAL, .12, .9, 0xf2b838, 0xe2a62c, 0xffcf5a), COIND = mat(METAL, .05, .8, 0xb8801f, 0xa87218, 0xc8902c), COPPER = mat(METAL, .05, .7, 0xc8744a, 0xb8663f, 0xd88658), VERDI = mat(METAL, .03, .4, 0x5a9c82, 0x4d8c74, 0x6cb094),
      SILVER = mat(METAL, .15, 1, 0xd8dfe6, 0xc6ced6, 0xeef3f7), BRASSY = mat(METAL, .08, .9, 0xd09a3c, 0xbe8a32, 0xe4b050), BRASSD = mat(METAL, 0, .6, 0x7c5a26, 0x6c4e20, 0x8c682e),
      HIDE = mat(CLOTH, 0, .2, 0x5c5a34, 0x52502e, 0x68663c), HIDEL = mat(CLOTH, 0, .2, 0x77744a, 0x6c6943, 0x848254), HIDED = mat(CLOTH, 0, .15, 0x3e3d25, 0x363520, 0x48472c), PATCH = mat(CLOTH, 0, .15, 0x7a4a2c, 0x6c4026, 0x885434),
      THREAD = mat(CLOTH, 0, .1, 0xe0cfa0, 0xd2c090, 0xecdcb2), SILK = mat(CLOTH, .1, .3, 0xa82238, 0x981c30, 0xb82c44), SILKD = mat(CLOTH, .03, .2, 0x6e1424, 0x60101e, 0x7c1a2c), THROAT = mat(CLOTH, 0, 0, 0x1a0a0c, 0x150809),
      EYEG = mat(GLOW, 3.2, 0, 0xffe07a), SLIT = mat(CLOTH, 0, 0, 0x120c06), STAVE = mat(PLANK, 0, .1, 0x7a5834, 0x6c4d2c, 0x88643c), STAVED = mat(PLANK, 0, .1, 0x4c3622, 0x422e1c, 0x563e28), HOOP = mat(METAL, 0, .5, 0x4a5054, 0x40464a, 0x565c60),
      WATERY = mat(CRYSTAL, .35, .9, 0x4fb8c4, 0x62c8d2), WETEYE = mat(GLOW, 3, 0, 0x9cf4ff), ROPE = mat(CLOTH, 0, .1, 0xb89a64, 0xa88a56, 0xc8aa74), DARKS = mat(ROCK, 0, .1, 0x24282a, 0x1e2224),
      CLOAK = mat(CLOTH, .04, .3, 0x3f7f80, 0x377274, 0x4a8e8e), CLOAKD = mat(CLOTH, .02, .2, 0x28585c, 0x224e52, 0x306468), CLOAKL = mat(CLOTH, .08, .4, 0x74b4b0, 0x68a6a2, 0x84c4be), WEED = mat(CLOTH, 0, .1, 0x5c7c36, 0x50702e, 0x6a8c40), WEEDD = mat(CLOTH, 0, .1, 0x3e5a28, 0x365022, 0x48662e),
      PALE = mat(METAL, .5, .6, 0xe8dca8, 0xdccf98, 0xf4eabc), LEG = mat(METAL, 0, .5, 0x8a5a34, 0x7a4e2c, 0x9a683e);
   private static final double[][] BODY = {{-28, 7, 6, 19}, {-22, 17, 13, 18}, {-12, 25, 19, 20.5}, {0, 28, 21, 23}, {9, 26, 18, 25}};
   static final Mat TUFF = mat(BRICK, 0, .15, 0x6b736c, 0x616963, 0x767e76), STONEB = mat(BRICK, 0, .15, 0x777a78, 0x6c6f6d, 0x828583), MOSSB = mat(BRICK, 0, .1, 0x5f6e4c, 0x556343, 0x6a7a55), SLATE = mat(BRICK, 0, .2, 0x3e4147, 0x36393f, 0x474a51), LINE = mat(BRICK, 0, .4, 0x3f6d64, 0x376058, 0x4a7c72), RAW = mat(METAL, .03, .55, 0xb58a2c, 0xa57c26, 0xc89a36), CUTC = mat(METAL, 0, .45, 0xa8623e, 0x985636, 0xb87048), CUTV = mat(METAL, 0, .4, 0x4b8a76, 0x427c69, 0x569a84), FERN = mat(CLOTH, 0, .05, 0x54783a, 0x496a32);

   // ---------------------------------------------------------------- bones, so that the figure here is the game's own

   private final Map<String, double[]> joints = new HashMap<>();
   private final Map<String, String> parents = new HashMap<>();
   final Map<String, double[]> pose = new HashMap<>();
   private String now = "";

   void bone(String name, String parent, double[] pivot) {
      if (!joints.containsKey(name)) { joints.put(name, pivot); parents.put(name, parent); }
      now = name;
   }

   static double[] spin(double[] p, double[] deg) {
      double x = p[0], y = p[1], z = p[2], a = Math.toRadians(deg[0]), b = Math.toRadians(deg[1]), c = Math.toRadians(deg[2]), t;
      t = x * Math.cos(c) - y * Math.sin(c); y = x * Math.sin(c) + y * Math.cos(c); x = t;
      t = y * Math.cos(a) - z * Math.sin(a); z = y * Math.sin(a) + z * Math.cos(a); y = t;
      t = x * Math.cos(b) + z * Math.sin(b); z = -x * Math.sin(b) + z * Math.cos(b); x = t;
      return v(x, y, z);
   }

   @Override
   double[] w(double[] p) {
      for (String b = now; b != null && joints.containsKey(b); b = parents.get(b)) {
         double[] d = pose.get(b), o = joints.get(b);
         if (d != null) { double[] q = spin(sub(p, o), d); p = v(q[0] + o[0], q[1] + o[1], q[2] + o[2]); }
      }
      return super.w(p);
   }

   @Override
   double[] dir(double x, double y, double z) {
      double[] p = v(x, y, z);
      for (String b = now; b != null && joints.containsKey(b); b = parents.get(b)) if (pose.get(b) != null) p = spin(p, pose.get(b));
      return super.dir(p[0], p[1], p[2]);
   }

   void still() { now = ""; joints.clear(); parents.clear(); pose.clear(); blocksAt(0, 0, 0, 0); }

   void hide(String... names) { for (String n : names) gone.add(n); }

   private final java.util.Set<String> gone = new java.util.HashSet<>();

   private boolean hidden() {
      for (String b = now; b != null; b = parents.get(b)) if (gone.contains(b)) return true;
      return false;
   }

   @Override
   void raw(double[] c, double[] ax, double[] ay, double[] az, double hx, double hy, double hz, Mat m) {
      if (!hidden()) super.raw(c, ax, ay, az, hx, hy, hz, m);
   }

   static Mat metal(double h) {
      return h > .82 ? VERDI : h > .60 ? COPPER : h > .32 ? COIN : h > .27 ? SILVER : COIND;
   }

   static double[] add(double[] a, double[] b, double t) {
      return v(a[0] + b[0] * t, a[1] + b[1] * t, a[2] + b[2] * t);
   }

   void struck(double[] c, double[] n, double r, double thick, Mat m, Mat dark) {
      n = norm(n);
      disc(c, n, r * .9, thick * .72, 8, dark);
      ring(c, n, r * .93, r * .16, thick, 14, m, 0);
      disc(c, n, r * .5, thick * .98, 6, m);
   }

   void small(double[] c, double[] n, double r, double thick, Mat m) {
      disc(c, n, r, thick, 3, m);
   }

   void ball(double x, double y, double z, double r, Mat m) {
      for (int i = 0; i < 3; i++) {
         double[] n = i == 0 ? v(0, 0, 1) : i == 1 ? v(1, 0, 0) : v(0, 1, 0);
         disc(v(x, y, z), n, r, r * .74, 8, m);
         disc(v(x, y, z), n, r * .78, r * 1.26, 8, m);
      }
   }

   static double[] skin(int j, double a) {
      double[] b = BODY[j];
      return v(Math.cos(a) * b[1], Math.max(1.4, b[3] + Math.sin(a) * b[2]), b[0]);
   }

   static double[] clasp(double a, double in) {
      double s = Math.sin(a) * (17 - in);
      return v(Math.cos(a) * (25 - in), 27 + s * .84, 9 + s * .62);
   }

   static double[] lower(double a, double in) {
      double s = Math.sin(a) * (17 - in);
      return v(Math.cos(a) * (25 - in), 24.6 + s * .80, 11.4 + s * .68);
   }

   void gulp() {
      // the wave it pushes when it swims
      bone("wave", null, v(0, 0, 0));
      disc(v(0, 1.5, 0), v(0, 1, 0), 27, 5, 7, COIND); disc(v(0, 5, 1), v(0, 1, 0), 20, 5, 7, COIN); disc(v(0, 9, 2), v(0, 1, 0), 12.5, 4, 6, COIND);
      for (int i = 0; i < 46; i++) {
         double a = i * 2.39996, t = Math.sqrt((i + .5) / 46), r = 31 * t, y = 12 * (1 - t * t) + 1.4;
         small(v(Math.sin(a) * r, y, Math.cos(a) * r + 1), v(Math.sin(a) * t + .5 * (hash(i, 1, 2) - .5), .9, Math.cos(a) * t + .5 * (hash(i, 2, 2) - .5)), 4.4 + 1.6 * hash(i, 3, 2), 1.3, metal(hash(i, 4, 2)));
      }
      for (int i = 0; i < WAVES; i++) {
         double a = Math.PI * 2 * i / WAVES, r = 31;
         bone("w" + i, "wave", v(Math.sin(a) * r, 1, Math.cos(a) * r));
         small(v(Math.sin(a) * r, 2.4, Math.cos(a) * r), v(Math.sin(a), .8, Math.cos(a)), 5, 1.4, metal(hash(i, 5, 2)));
      }

      bone("trunk", null, v(0, 0, 0));
      disc(v(0, 21, -13), v(0, 0, 1), 17.5, 12, 6, HIDED); disc(v(0, 23, -1), v(0, 0, 1), 19.5, 14, 6, HIDED);
      int n = 16;
      for (int j = 0; j + 1 < BODY.length; j++) {
         for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * (i + .5) / n, half = Math.PI / n;
            double[] p = skin(j, a), q = skin(j + 1, a), side = sub(skin(j + 1, a + half), skin(j + 1, a - half));
            double wide = Math.sqrt(dot(side, side)) * 1.12, fold = 1.4 * Math.sin(i * 2.4 + j);
            if (wide < 1) continue;
            Mat m = p[1] < 6 ? HIDED : hash(i, j, 6) > .74 ? HIDEL : hash(i, j, 6) < .22 ? HIDED : HIDE;
            bar(add(p, sub(q, p), -.06), add(q, sub(q, p), .06), side, wide, 3.6 + fold * .5, m);
            // a fold between two of them
            if ((i * 5 + j * 3) % 4 == 0 && p[1] > 8) {
               double[] e = skin(j, a + half), f = skin(j + 1, a + half);
               bar(e, f, side, 2.6, 5.6, HIDEL);
            }
         }
      }
      disc(v(0, 19, -28.6), v(0, 0, 1), 8, 3, 6, HIDE);
      // the seam down its back, sewn long ago with thick thread
      for (int j = 1; j + 1 < BODY.length; j++) {
         for (int k = 0; k < 3; k++) {
            double[] c = mix(skin(j, Math.PI / 2), skin(j + 1, Math.PI / 2), (k + .5) / 3);
            bar(v(c[0] - 2.6, c[1] + 2, c[2] - 1.4), v(c[0] + 2.6, c[1] + 2, c[2] + 1.4), v(0, 0, 1), 1.1, 1.1, THREAD);
            bar(v(c[0] + 2.6, c[1] + 2, c[2] - 1.4), v(c[0] - 2.6, c[1] + 2, c[2] + 1.4), v(0, 0, 1), 1.1, 1.1, THREAD);
         }
      }
      // coins have grown into it, like scales
      for (int i = 0; i < 34; i++) {
         double a = Math.PI * (.12 + .76 * hash(i, 1, 9)), at = .4 + 2.9 * hash(i, 2, 9);
         int j = (int)at;
         double[] p = mix(skin(j, a), skin(j + 1, a), at - j), o = norm(v(Math.cos(a), Math.sin(a), -.25 - .2 * hash(i, 5, 9)));
         if (Math.abs(p[0]) < 4) continue;
         small(add(p, o, 1.9), v(o[0] + .3 * (hash(i, 3, 9) - .5), o[1], o[2] - .35), 3.1 + 1.7 * hash(i, 4, 9), 1.3, metal(hash(i, 6, 9)));
      }
      // a patch on its flank
      double[] pa = mix(skin(2, .35), skin(3, .35), .4), po = norm(v(Math.cos(.35), Math.sin(.35), -.1));
      bar(add(add(pa, po, 1.6), v(0, 0, 1), -6), add(add(pa, po, 1.6), v(0, 0, 1), 6), v(-Math.sin(.35), Math.cos(.35), 0), 11, 1.6, PATCH);
      for (int i = 0; i < 5; i++) for (int s = -1; s <= 1; s += 2) {
         double[] c = add(add(pa, po, 2.6), v(-Math.sin(.35), Math.cos(.35), 0), s * 5.4);
         bar(v(c[0] - s * .8, c[1] - s * 1.4, -4.8 + i * 2.4 + pa[2]), v(c[0] + s * .8, c[1] + s * 1.4, -4.2 + i * 2.4 + pa[2]), v(0, 0, 1), .8, .8, THREAD);
      }

      // the inside: dark, with silk round it, and what it had last
      disc(v(0, 25, 6), v(0, .2, 1), 18, 5, 7, THROAT);
      for (int i = 0; i < 14; i++) {
         double a = Math.PI * 2 * i / 14, b = Math.PI * 2 * (i + 1) / 14, low = Math.sin((a + b) / 2);
         bar(v(Math.cos(a) * 18.6, 25 + Math.sin(a) * 18.2, 8 - 3.6 * Math.sin(a)), v(Math.cos(b) * 18.6, 25 + Math.sin(b) * 18.2, 8 - 3.6 * Math.sin(b)), v(0, 0, 1), 5, 5, low < -.3 ? HIDED : SILKD);
      }
      // under the lining, for when the pouch hangs away from it
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * (1.02 + i * .1067), b = a + Math.PI * .1067;
         bar(v(Math.cos(a) * 21.6, 25 + Math.sin(a) * 21.4, 8.6), v(Math.cos(b) * 21.6, 25 + Math.sin(b) * 21.4, 8.6), v(0, 0, 1), 9, 2, i % 3 == 1 ? HIDE : HIDED);
         if (i > 0 && i < 8) {
            double m = (a + b) / 2;
            bar(v(Math.cos(m) * 22, 25 + Math.sin(m) * 21.8, 11), v(Math.cos(m) * 15, 25 + Math.sin(m) * 14.6, 13.6), v(-Math.sin(m), Math.cos(m), 0), 7.6, 2, i % 3 == 0 ? HIDE : HIDED);
         }
      }
      ring(v(0, 24, 9.4), v(0, .2, 1), 13, 3.4, 3, 12, SILK, 0);
      for (int i = 0; i < 7; i++) small(v(-9 + i * 3, 15.6 + 2 * hash(i, 1, 3), 11 + 2 * hash(i, 2, 3)), v(hash(i, 3, 3) - .5, 1, hash(i, 4, 3) - .5), 3.4, 1.2, metal(hash(i, 5, 3)));
      // the upper lip and its brass
      int parts = 12;
      for (int i = 0; i < parts; i++) {
         double a = Math.PI * (i + .02) / parts, b = Math.PI * (i + 1.0) / parts, m = (a + b) / 2;
         bar(clasp(a, 0), clasp(b, 0), v(0, -.6, .8), 4.2, 3.2, BRASSY);
         bar(clasp(a, 2.2), clasp(b, 2.2), v(0, -.6, .8), 2, 2, BRASSD);
         double[] f = clasp(m, 0), k = skin(3, m), l = sub(clasp(b, 0), clasp(a, 0));
         double[] mid = mix(f, k, .5);
         mid[1] += 1.6 * Math.sin(m);
         bar(f, mid, l, 7.4, 3, i % 3 == 0 ? HIDEL : HIDE); bar(mid, k, l, 8, 3, i % 4 == 1 ? HIDED : HIDE);
         bar(clasp(m, 2.6), v(Math.cos(m) * 15, 25 + Math.sin(m) * 12, 7.4), l, 6.4, 1.2, i % 2 == 0 ? SILK : SILKD);
         if (i > 1 && i < parts - 2 && i % 2 == 0) {
            double[] c = clasp(m, 0);
            box(c[0] - .9, c[1] + .4, c[2] + .8, c[0] + .9, c[1] + 2.2, c[2] + 2.6, BRASSD);
         }
      }
      for (int q = -1; q <= 1; q += 2) {
         disc(v(q * 25.6, 26, 9.6), v(1, 0, 0), 4.6, 4.4, 8, BRASSY); disc(v(q * 27, 26, 9.6), v(1, 0, 0), 2.4, 4, 6, BRASSD);
      }
      bone("eyeL", "trunk", v(5.4, 41.6, 19.4));
      limb(v(3.2, 40.6, 19), v(5.6, 46, 19.4), 3.4, BRASSD);
      eye("L", "eyeL", 5.8, 50, 19.6);
      // the lower half: a pouch
      bone("jaw", "trunk", v(0, 26, 9.6));
      for (int i = 0; i < parts; i++) {
         double a = Math.PI * (i + .02) / parts, b = Math.PI * (i + 1.0) / parts, m = (a + b) / 2, c = Math.cos(m), s = Math.sin(m);
         double[] l = sub(lower(b, 0), lower(a, 0)), f = lower(m, 0), belly = v(c * 28, 17 + 3 * s, 11 + 15 * s), chin = v(c * 21, 6.4, 11 + 11 * s), under = v(c * 15, 4.6, 6 + 3 * s);
         bar(lower(a, 0), lower(b, 0), v(0, -.6, .8), 4.2, 3.2, BRASSY);
         bar(lower(a, 2.2), lower(b, 2.2), v(0, -.6, .8), 2, 2, BRASSD);
         bar(add(f, sub(belly, f), -.02), add(belly, sub(belly, f), .08), l, 8.2, 3, hash(i, 1, 14) > .6 ? HIDEL : HIDE);
         bar(belly, add(chin, sub(chin, belly), .08), v(-s, 0, c), 8.4, 3, hash(i, 2, 14) > .7 ? HIDEL : hash(i, 2, 14) < .3 ? HIDED : HIDE);
         bar(chin, under, v(-s, 0, c), 7, 2.6, HIDED);
         // silk within
         double[] g = lower(m, 3), h = v(c * 24, 16 + 3 * s, 10 + 12.6 * s), k = v(c * 17, 8.6, 10 + 8 * s);
         bar(g, h, l, 7, 1.2, i % 2 == 0 ? SILK : SILKD); bar(h, k, v(-s, 0, c), 6.6, 1.2, i % 2 == 0 ? SILKD : SILK);
         if (i > 0 && i < parts - 1) {
            // teeth: coins, on edge
            double[] t = lower(m, 3.4);
            small(add(t, v(0, .55, -.62), 1.6), v(-s * .3, .7, .6), 2.7, 1, i % 3 == 0 ? COPPER : COIN);
         }
      }
      disc(v(0, 4.4, 8), v(0, 1, 0), 17, 2, 8, HIDED);
      disc(v(0, 8.4, 9), v(0, 1, 0), 11, 2, 6, SILKD);
      for (int i = 0; i < 9; i++) small(v(-10 + 20 * hash(i, 1, 15), 10.2 + hash(i, 2, 15), 6 + 8 * hash(i, 3, 15)), v(.5 * (hash(i, 4, 15) - .5), 1, .5 * (hash(i, 5, 15) - .5)), 3.2, 1.1, metal(hash(i, 6, 15)));
      bar(v(-16, 13.4, 23.6), v(-6, 11.8, 27.4), v(0, 1, 0), 1.2, 1, THREAD); bar(v(15, 15, 24), v(8, 10, 26), v(0, 1, 0), 1.2, 1, THREAD);
      bone("eyeR", "jaw", v(-5.4, 39, 22.4));
      limb(v(-3.2, 38.4, 22), v(-5.6, 44, 22.4), 3.4, BRASSD);
      eye("R", "eyeR", -5.8, 48.4, 22.6);
      // hands to dig with
      for (int q = -1; q <= 1; q += 2) {
         String side = q > 0 ? "L" : "R";
         bone("arm" + side, "trunk", v(q * 22, 17, 2));
         limb(v(q * 21, 18, 2), v(q * 31, 11, 6), 9.4, HIDE); bar(v(q * 27, 16, 2), v(q * 33, 10, 8), v(0, 0, 1), 7, 7, HIDEL);
         bone("hand" + side, "arm" + side, v(q * 32, 8, 8));
         bar(v(q * 32, 5.4, 5), v(q * 33.4, 3.6, 15), v(1, 0, 0), 12, 6, HIDE); bar(v(q * 32, 8, 6), v(q * 33.2, 6.4, 13), v(1, 0, 0), 8, 2, HIDEL);
         for (int i = 0; i < 4; i++) {
            double x = q * 33.4 + (i - 1.5) * 3.3;
            bar(v(x, 4, 13.6), v(x + (i - 1.5) * .7, 2.8, 18.4), v(1, 0, 0), 2.9, 3.4, HIDED);
            shard(v(x + (i - 1.5) * .7, 3, 17.6), v(x + (i - 1.5) * 1.2, .8, 24), 2.6, BRASSY);
         }
         bone("leg" + side, "trunk", v(q * 17, 12, -15));
         limb(v(q * 17, 13, -14), v(q * 23, 6, -16), 9, HIDED); bar(v(q * 23, 3, -19), v(q * 25, 2.4, -9), v(1, 0, 0), 8, 5, HIDE);
         for (int i = -1; i <= 1; i++) shard(v(q * 25 + i * 2.4, 2.2, -9.6), v(q * 25.6 + i * 3, .8, -5.6), 2, BRASSD);
      }
      // a tail with a tassel
      bone("tail", "trunk", v(0, 20, -28));
      tube(v(0, 20, -28), v(0, 25, -41), 2.4, 2.4, ROPE);
      bone("tassel", "tail", v(0, 25, -41));
      ball(0, 24, -41.6, 2.6, BRASSY);
      for (int i = 0; i < 9; i++) { double a = Math.PI * 2 * i / 9; bar(v(Math.sin(a) * 1.4, 22.4, -41.6 + Math.cos(a) * 1.4), v(Math.sin(a) * 3.6, 12.6 - 2 * hash(i, 1, 17), -42 + Math.cos(a) * 3.6), v(Math.cos(a), 0, -Math.sin(a)), 1.7, 1.2, i % 3 == 0 ? THREAD : SILK); }
   }

   void eye(String side, String parent, double x, double y, double z) {
      ball(x, y, z, 6.2, BRASSY);
      bone("look" + side, parent, v(x, y, z));
      disc(v(x, y, z + 5.6), v(0, 0, 1), 3.9, 1.6, 8, EYEG); ring(v(x, y, z + 5.7), v(0, 0, 1), 4.2, 1.1, 2, 10, BRASSD, 0);
      box(x - .75, y - 3.3, z + 5.4, x + .75, y + 3.3, z + 6.7, SLIT);
      bone("lid" + side, parent, v(x, y, z));
      for (int i = 0; i < 5; i++) { double a = Math.toRadians(-52 + i * 26); bar(v(x - 5.4, y + Math.sin(a) * 6.8, z + Math.cos(a) * 6.8), v(x + 5.4, y + Math.sin(a) * 6.8, z + Math.cos(a) * 6.8), v(0, Math.cos(a), -Math.sin(a)), 3.5, 1.2, i % 2 == 0 ? BRASSD : BRASSY); }
   }

   void tuppence() {
      bone("body", null, v(0, 6, 0));
      struck(v(0, 7, 0), v(0, 1, .12), 8, 2.2, COIN, COIND);
      disc(v(0, 5.6, 0), v(0, 1, .12), 5, 2.4, 6, LEG);
      for (int i = 0; i < 12; i++) { double a = Math.PI * 2 * i / 12; box(Math.sin(a) * 5.4 - .45, 7.4 - Math.cos(a) * .6, Math.cos(a) * 5.4 - .45, Math.sin(a) * 5.4 + .45, 8.5 - Math.cos(a) * .6, Math.cos(a) * 5.4 + .45, COPPER); }
      small(v(-3, 8.4, -3), v(.2, 1, .1), 2.2, .8, VERDI);
      for (int q = -1; q <= 1; q += 2) {
         String side = q > 0 ? "L" : "R";
         bone("stalk" + side, "body", v(q * 2.4, 7, 6));
         limb(v(q * 2.4, 6.6, 6), v(q * 3, 11, 8), 1, LEG); ball(q * 3, 12, 8.4, 1.7, PALE); box(q * 3 - .5, 11.2, 9.6, q * 3 + .5, 12.8, 10.4, SLIT);
         bone("claw" + side, "body", v(q * 5, 5.4, 5));
         limb(v(q * 5, 5.4, 5), v(q * 8, 4.6, 8.6), 1.6, LEG); limb(v(q * 8, 4.6, 8.6), v(q * 5.6, 4.2, 12), 1.8, LEG); shard(v(q * 5.6, 4.4, 11.6), v(q * 2.6, 5, 14.4), 1.8, COPPER); shard(v(q * 5.6, 3.8, 11.6), v(q * 3, 3, 14), 1.4, COPPER);
         for (int k = 0; k < 3; k++) {
            double z = -4.4 + k * 3.6;
            bone("leg" + side + k, "body", v(q * 5, 5.4, z));
            limb(v(q * 5, 5.4, z), v(q * 10, 8, z * 1.3), 1.5, LEG); limb(v(q * 10, 8, z * 1.3), v(q * 12, 0, z * 1.6), 1.2, COPPER);
         }
      }
      bone("wheel", null, v(0, 8, 0));
      struck(v(0, 8, 0), v(1, 0, 0), 8, 2.2, COIN, COIND);
      for (int i = 0; i < 6; i++) { double a = Math.PI * 2 * i / 6; limb(v(1.6, 8 + Math.sin(a) * 3, Math.cos(a) * 3), v(1.8, 8 + Math.sin(a + .6) * 5.6, Math.cos(a + .6) * 5.6), .9, LEG); }
      disc(v(1.2, 11, 3), v(1, 0, 0), 1.2, 1.4, 5, PALE);
      bone("flat", null, v(0, 1.2, 0));
      struck(v(0, 1.2, 0), v(0, 1, 0), 8, 2.2, COIN, COIND);
      for (int q = -1; q <= 1; q += 2) disc(v(q * 2.6, 2.4, 4.6), v(0, 1, 0), 1.1, .6, 5, PALE);
   }

   void dipper() {
      bone("line", null, v(0, 34, 0));
      for (int i = 0; i < 9; i++) box(-.8, 34 + i * 112, -.8, .8, 34 + (i + 1) * 112, .8, ROPE);
      for (int i = 0; i < 40; i++) bar(v(-1, 35 + i * 5, .9), v(1, 38 + i * 5, .9), v(0, 1, 0), 1, .7, THREAD);
      bone("body", null, v(0, 34, 0));
      ball(0, 34, 0, 1.8, HOOP);
      int n = 12;
      for (int i = 0; i < n; i++) {
         double a = Math.PI * 2 * i / n, c = Math.cos(a), s = Math.sin(a);
         bone("stave" + i, "body", v(s * 7, 4, c * 7));
         bar(v(s * 7, 3, c * 7), v(s * 9.4, 22 + (i % 3 == 0 ? 1 : 0), c * 9.4), v(c, 0, -s), 4.7, 1.8, i % 4 == 1 ? STAVED : STAVE);
      }
      bone("tub", "body", v(0, 12, 0));
      disc(v(0, 4.4, 0), v(0, 1, 0), 7, 2, 6, STAVED); disc(v(0, 17.4, 0), v(0, 1, 0), 8, 1, 8, WATERY);
      ring(v(0, 6.6, 0), v(0, 1, 0), 7.9, 1.2, 2, 12, HOOP, 0); ring(v(0, 18.6, 0), v(0, 1, 0), 9.5, 1.2, 2, 12, HOOP, 0);
      for (int q = -1; q <= 1; q += 2) {
         // two knots in the wood look at you
         disc(v(q * 3.4, 13, 8.7), v(q * .3, -.15, 1), 2.5, 1, 7, STAVED); disc(v(q * 3.4, 13, 9.3), v(q * .3, -.15, 1), 1.7, .8, 7, WETEYE); box(q * 3.5 - .4, 11.8, 9.4, q * 3.5 + .4, 14.2, 10.2, SLIT);
         bar(v(q * 1.2, 15.4, 9.6), v(q * 6, 17, 8.4), v(0, 1, 0), 1.4, 1.4, STAVED);
         limb(v(q * 9.6, 20, 0), v(q * 8, 28, 0), 1.2, HOOP); limb(v(q * 8, 28, 0), v(0, 33.4, 0), 1.2, HOOP); disc(v(q * 10, 20, 0), v(1, 0, 0), 1.8, 1.4, 6, HOOP);
      }
      for (int i = 0; i < 5; i++) bar(v(-6 + i * 3, 4, i % 2 == 0 ? 6 : -6), v(-6.6 + i * 3.2, -3 - 4 * hash(i, 1, 21), i % 2 == 0 ? 6.4 : -6.4), v(1, 0, 0), 1.8, .8, i % 2 == 0 ? WEED : WEEDD);
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * 2 * i / 3, c = Math.cos(a), s = Math.sin(a);
         bone("hook" + i, "body", v(s * 4, 3, c * 4));
         limb(v(s * 4, 3.4, c * 4), v(s * 7, -2, c * 7), 1.6, HOOP); limb(v(s * 7, -2, c * 7), v(s * 6, -7, c * 6), 1.5, HOOP); shard(v(s * 6.2, -6.6, c * 6.2), v(s * 1.4, -9.4, c * 1.4), 1.8, SILVER);
      }
   }

   void wellwisher() {
      bone("puddle", null, v(0, 0, 0));
      disc(v(0, .3, 0), v(0, 1, 0), 9, .7, 8, WATERY); ring(v(0, .5, 0), v(0, 1, 0), 9, 1, .8, 14, CLOAKL, 0);
      bone("body", null, v(0, 2, 0));
      limb(v(0, 6, 0), v(0, 24, 0), 5.4, CLOAKD);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9, c = Math.cos(a), s = Math.sin(a);
         bar(v(s * 5.4, 13, c * 4.6), v(s * 3.6, 24, c * 3), v(c, 0, -s), 4.2, 1.4, i % 3 == 0 ? CLOAKD : CLOAK);
         bone("hem" + i, "body", v(s * 5.4, 13, c * 4.6));
         bar(v(s * 5.2, 13.6, c * 4.4), v(s * 7.8, 2.4 + 1.6 * hash(i, 1, 24), c * 7), v(c, 0, -s), 5.6, 1.3, i % 3 == 1 ? CLOAKD : i % 3 == 2 ? CLOAKL : CLOAK);
         bone("body", null, null);
      }
      // the shoulders, and weed hung over them
      bar(v(-6.4, 23.4, 0), v(6.4, 23.4, 0), v(0, 0, 1), 6.4, 3.4, CLOAK);
      for (int i = 0; i < STRANDS; i++) {
         double x = -6 + i * 2.4, l = 7 + 7 * hash(i, 1, 25), z = i % 2 == 0 ? 3.4 : -3.6;
         bone("strand" + i, "body", v(x, 24.6, z));
         bar(v(x, 25, z), v(x + .5, 25 - l, z * 1.3), v(1, 0, 0), 1.6, .8, i % 2 == 0 ? WEED : WEEDD);
      }
      bone("head", "body", v(0, 25, 0));
      disc(v(0, 29.4, 1.2), v(0, 0, 1), 4, 2, 6, DARKS);
      small(v(0, 29.2, 2.7), v(0, -.08, 1), 3.4, .8, PALE); ring(v(0, 29.2, 2.9), v(0, -.08, 1), 3.2, .6, 1, 12, COIN, 0);
      for (int q = -1; q <= 1; q += 2) {
         bar(v(q * 5, 25.4, .2), v(q * 4.7, 31.4, .8), v(0, 0, 1), 6.6, 1.6, CLOAK); bar(v(q * 4.8, 30.8, .8), v(q * .2, 36, .2), v(0, 0, 1), 7, 1.7, q > 0 ? CLOAKL : CLOAK);
         bar(v(q * 4.6, 25.6, 4), v(q * 4.4, 31.2, 4.6), v(0, 0, 1), 1.4, 2.2, CLOAKL); bar(v(q * 4.6, 30.8, 4.6), v(q * .2, 35.8, 3.9), v(0, 0, 1), 1.4, 2.2, CLOAKL);
         bar(v(q * 2.4, 25, -3.4), v(q * 1.6, 34.4, -2.6), v(1, 0, 0), 5, 1.8, CLOAK);
      }
      // its tip hangs down behind
      bar(v(0, 35.4, 0), v(0, 33.6, -5), v(1, 0, 0), 5, 3.4, CLOAK); bar(v(0, 34, -4.4), v(0, 29.6, -7), v(1, 0, 0), 3.6, 2.8, CLOAKD); bar(v(0, 30.2, -6.8), v(0, 25.4, -7.2), v(1, 0, 0), 2.2, 2, CLOAKD);
      box(-4.4, 24.6, -2, 4.4, 26.4, 3.4, CLOAKD);
      for (int q = -1; q <= 1; q += 2) {
         String side = q > 0 ? "L" : "R";
         bone("arm" + side, "body", v(q * 6, 23, 0));
         limb(v(q * 6, 23.4, 0), v(q * 7.6, 17, 2), 3, CLOAK);
         bone("fore" + side, "arm" + side, v(q * 7.6, 17, 2));
         limb(v(q * 7.6, 17.4, 1.6), v(q * 3, 15.6, 8), 3.4, CLOAKL); bar(v(q * 6.8, 16.4, 3), v(q * 4.4, 10, 6), v(0, 0, 1), 3.4, 1, CLOAKD);
         limb(v(q * 3.2, 15.6, 7.6), v(q * 1.6, 15.8, 10), 1.5, WATERY);
         for (int k = 0; k < 3; k++) limb(v(q * 1.6, 15.2 + k * .7, 9.8), v(q * .4, 14.6 + k * 1.1, 12), .6, WATERY);
      }
      bone("coin", "foreR", v(0, 16.6, 11.6));
      struck(v(0, 16.6, 11.6), v(0, 1, .2), 3, .9, COIN, COIND);
      bone("drop", null, v(0, 3, 10));
      struck(v(0, 3, 10), v(1, 0, 0), 3, .9, COIN, COIND);
   }

   void great() {
      bone("coin", null, v(0, 0, 0));
      double r = 2.6 * 16;
      disc(v(0, .1, 0), v(0, 1, 0), r * .95, 2, 14, COIN); ring(v(0, .6, 0), v(0, 1, 0), r * .96, r * .09, 2.6, 28, BRASSY, 0); ring(v(0, .5, 0), v(0, 1, 0), r * .74, 1.4, 2.2, 26, COIND, 0);
      for (int i = 0; i < 20; i++) { double a = Math.PI * 2 * i / 20; disc(v(Math.sin(a) * r * .84, .9, Math.cos(a) * r * .84), v(0, 1, 0), 1.6, 1.6, 4, BRASSY); }
      // struck on it: a well, a hand over it, a coin falling
      box(-11, 0, 4, 11, 1.7, 17, COIND); box(-12.6, 0, 1, 12.6, 1.9, 5, BRASSY);
      for (int k = 0; k < 2; k++) for (int i = 0; i < 3; i++) box(-10 + i * 7 + k * 1.5 - (k == 1 && i == 0 ? 0 : 0), 1.2, 6 + k * 5, -5 + i * 7 - k * 1.5, 1.95, 10 + k * 5, COIN);
      disc(v(0, 1, -5), v(0, 1, 0), 3.4, 1.9, 8, BRASSY);
      bar(v(17, 1, -26), v(7, 1, -17), v(1, 0, 1), 10, 1.8, BRASSY); for (int i = 0; i < 4; i++) bar(v(9 - i * 3, 1, -20 + i * 2.2), v(2 - i * 3, 1, -13 + i * 2.2 - (i == 0 ? 3 : 0)), v(1, 0, 1), 2.2, 1.7, BRASSY);
      bone("crack", "coin", v(0, 0, 0));
      double[] at = v(-30, 1.3, 14);
      for (int i = 0; i < 9; i++) {
         double[] to = v(at[0] + 6 + 2 * hash(i, 1, 30), 1.3, at[2] - 3.4 + 8 * (hash(i, 2, 30) - .5));
         bar(at, to, v(0, 0, 1), 1.6 + 1.2 * hash(i, 3, 30), 1.6, SLIT);
         if (i % 3 == 1) bar(at, v(at[0] + 4, 1.3, at[2] + (i > 4 ? -13 : 12)), v(1, 0, 0), 1.2, 1.5, SLIT);
         at = to;
      }
   }

   // ---------------------------------------------------------------- the place: the sums of GateE4Well

   static double smooth(double t) { t = Math.max(0, Math.min(1, t)); return t * t * (3 - 2 * t); }

   static double wide(double y) {
      if (y <= 6) return 26;
      if (y < 30) { double t = (y - 6) / 24; return 9.6 + 16.4 * (.45 * Math.sqrt(Math.max(0, 1 - t * t)) + .55 * (1 - smooth(t))); }
      return 9.6 - 1.6 * Math.min(1, (y - 30) / 42);
   }

   static double ground(double x, double z) { double r = Math.hypot(x, z); return r < 16 ? 0 : Math.round(2 * Math.min(4, (r - 16) * .42 * (.6 + .8 * n2(x + 60, z + 60, 7, 3)))) / 2.0; }

   static double heap(double x, double z) { double r = Math.hypot(x, z + 13) / 5; return r >= 1 ? 0 : 3 * Math.sqrt(1 - r * r); }

   Mat floorOf(int x, int y, int z) { double n = n2(x + 40, z + 40, 7, 9) + .2 * (hash(x, y, z) - .5); return n > .66 ? CUTV : n > .52 ? CUTC : RAW; }

   void well() {
      for (int x = -27; x <= 27; x++) for (int z = -27; z <= 27; z++) {
         if (Math.hypot(x, z) > 27) continue;
         double g = Math.max(ground(x, z), heap(x, z));
         for (int y = (int) Math.floor(g) - 1; y >= Math.max(-1, g - 3); y--) set(x, y, z, floorOf(x, y, z));
         if (g - Math.floor(g) > .3) part(x - .5, Math.floor(g), z - .5, x + .5, Math.floor(g) + .5, z + .5, floorOf(x, 9, z));
      }
      for (int y = 0; y < 72; y++) {
         double in = wide(y), out = Math.max(wide(y - 1), in) + 1.55; int far = (int) out + 1;
         for (int x = -far; x <= far; x++) for (int z = -far; z <= far; z++) {
            double r = Math.hypot(x, z);
            if (r > out || z > 17 || r < in - 1.7) continue;
            double a = ((Math.toDegrees(Math.atan2(x, z)) + 360) % 45) - 22.5, by = Math.toRadians(Math.abs(a)) * r, juts = by < 1.3 ? 1.6 : 0, h = hash(x, y, z);
            if (r < in - juts) continue;
            boolean arch = y >= 1 && y < 9 && Math.toRadians(22.5 - Math.abs(a)) * r < (y < 6 ? 3.4 : 3.4 - (y - 5) * .9);
            if (arch) { continue; }
            set(x, y, z, juts > 0 ? SLATE : y == 4 || y == 5 && h > .6 ? LINE : n2(x + z + 90, y + 20, 5, 6) + .3 * h > .82 ? MOSSB : y % 5 == 2 ? TUFF : h > .5 ? STONEB : TUFF);
            if (y > 9 && h > .93) { double q = (in - .8) / r; for (int i = 0; i < 3; i++) bar(v(x * q, y - .4, z * q), v(x * q + hash(i, y, x) - .5, y - 1.3 - hash(i, y, z), z * q), v(1, 0, 0), .12, .06, i == 0 ? FERN : LEG); }
         }
      }
      for (int x = -30; x <= 30; x++) for (int z = -30; z <= 10; z++) { double r = Math.hypot(x, z); if (r > 28 && r < 30) for (int y = 0; y < 11; y++) set(x, y, z, SLATE); }
      // candles in the arches
      for (int k = 0; k < 8; k++) for (int i = -2; i <= 2; i++) {
         double a = Math.toRadians(k * 45 + i * 2.6), x = Math.sin(a) * 25.8, z = Math.cos(a) * 25.8, y = Math.max(1, ground(x * .96, z * .96)), t = .5 + .6 * hash(k, i, 5);
         if (z > 15) continue;
         part(x - .12, y - .4, z - .12, x + .12, y + t, z + .12, PALE); part(x - .06, y + t + .05, z - .06, x + .06, y + t + .3, z + .06, mat(GLOW, 5, 0, 0xffc870));
         if (i == 0) light(x * .95, y + 1.6, z * .95, 0xffab58, 7, .25);
      }
   }

   void coins() {
      for (int i = 0; i < 5200; i++) {
         double a = i * 2.39996, r = 25 * Math.sqrt((i + .5) / 5200), x = Math.sin(a) * r + hash(i, 1, 40) - .5, z = Math.cos(a) * r + hash(i, 2, 40) - .5, h = heap(x, z), y = Math.max(ground(Math.round(x), Math.round(z)), h), size = (3 + 4 * Math.pow(hash(i, 4, 40), 2)) / 16;
         if (Math.hypot(x - 9.6, z - 3.9) < 2.9) continue;
         boolean up = hash(i, 5, 40) > (r > 15 ? .9 : .975);
         double tilt = r > 16 ? .5 : .24;
         double[] n = up ? v(hash(i, 6, 40) - .5, .35, hash(i, 7, 40) - .5) : v(tilt * (hash(i, 6, 40) - .5) + (h > 0 ? x * .12 : 0), 1, tilt * (hash(i, 7, 40) - .5) + (h > 0 ? (z + 13) * .12 : 0));
         disc(v(x, y + (up ? size * .7 : .05 + .04 * hash(i, 8, 40)), z), n, size, .07, 5, metal(hash(i, 9, 40)));
      }
      for (int i = 0; i < 16; i++) {
         double a = Math.toRadians(i * 22 + 9 * hash(i, 1, 41)), x = Math.sin(a) * 23.6, z = Math.cos(a) * 23.6, size = 14 + 16 * hash(i, 2, 41);
         if (z > 12) continue;
         at(x, ground(x, z), z, 0, 1); struck(v(0, size * .55, 0), v(-Math.sin(a), .5, -Math.cos(a)), size, 3, i % 5 == 2 ? VERDI : i % 3 == 1 ? COPPER : COIN, i % 3 == 1 ? LEG : COIND); blocksAt(0, 0, 0, 0);
      }
      // thrown up by what has just come through them
      for (int i = 0; i < 150; i++) {
         double a = hash(i, 1, 60) * 6.283, r = 2.6 + 3.4 * hash(i, 2, 60), y = 4.6 * hash(i, 3, 60) * (1.2 - (r - 2.6) / 4.6), size = .16 + .16 * hash(i, 4, 60);
         if (Math.sin(a) * .8 + Math.cos(a) * .6 > .35 && y > .8 && hash(i, 9, 60) > .12) continue;
         disc(v(3.2 + Math.sin(a) * r, y + .1, 6.6 + Math.cos(a) * r), v(hash(i, 5, 60) - .5, hash(i, 6, 60) - .5, hash(i, 7, 60) - .5), size, .06, 6, metal(hash(i, 8, 60)));
      }
   }

   /** The shaft of light, seen in the damp air: as bright as the way through it is long. */
   @Override
   void shade(double px, double py, double pz, double dx, double dy, double dz, java.util.SplittableRandom rnd, Hit h, Hit sh, double[] out, int depth) {
      super.shade(px, py, pz, dx, dy, dz, rnd, h, sh, out, depth);
      if (depth != 0) return;
      double end = trace(px, py, pz, dx, dy, dz, 900, false, h) ? h.t : 400;
      for (int k = 0; k < 24; k++) {
         // it leans a little: from the mouth down to the heap
         double t = 4 + (k + rnd.nextDouble()) * 2.0;
         if (t > end) break;
         double x = px + dx * t, y = py + dy * t, z = pz + dz * t, r = Math.hypot(x, z + 13 * (1 - y / 72)) / 6.2;
         if (r > 1 || y < 0) continue;
         double lit = .042 * (1 - r * r * .55) * (.75 + .25 * Math.sin(Math.atan2(x, z + 13 * (1 - y / 72)) * 7)) * Math.min(1, .5 + y / 14);
         out[0] += lit * .80; out[1] += lit * .97; out[2] += lit;
      }
   }

   public static void main(String[] args) throws Exception {
      double scale = Double.parseDouble(args[1]);
      GateConceptE4 c = new GateConceptE4();
      c.blocksAt(0, 0, 0, 0); c.well(); c.coins();
      // it has come up beside a great coin, and looks at who is standing on it
      c.at(3.0, .35, 6.6, 58, 1.42);
      c.pose.put("trunk", v(-9, 0, 4)); c.pose.put("jaw", v(50, 0, 0));
      c.pose.put("armL", v(-46, 0, 34)); c.pose.put("handL", v(30, 0, -10)); c.pose.put("armR", v(-16, 0, -30)); c.pose.put("handR", v(8, 0, 20));
      c.pose.put("lidL", v(-118, 0, 0)); c.pose.put("lidR", v(-118, 0, 0)); c.pose.put("lookL", v(14, 4, 0)); c.pose.put("lookR", v(-34, 8, 0));
      c.hide("wave"); c.gulp(); c.still(); c.gone.clear();
      c.at(9.6, .02, 3.9, 200, 1); c.hide("crack"); c.great(); c.still(); c.gone.clear();
      c.at(3.6, .1, 12.0, 60, 1.15); c.hide("wheel", "flat"); c.tuppence(); c.still(); c.gone.clear();
      c.at(-1.4, .1, 12.6, 100, 1.15); c.hide("body", "flat"); c.pose.put("wheel", v(0, 0, 9)); c.tuppence(); c.still(); c.gone.clear();
      c.at(8.4, 3.2, -3.4, 10, 1.2); c.pose.put("body", v(-20, 0, 8)); c.dipper(); c.still();
      c.at(4.6, .1, .2, 45, 1.3); c.hide("drop"); c.wellwisher(); c.still(); c.gone.clear();
      c.at(0, 13, -5, 0, 1); c.hide("line", "hook0", "hook1", "hook2"); c.blocksAt(0, 0, 0, 0);
      c.gone.clear();
      c.hunterAt(9.7, .14, 3.8, 297);
      c.light(-1, 10, -9, 0xd8f4f4, 30, .6);
      c.light(9, 5, 11, 0xffe2b0, 17, .5); c.light(1.5, 9, 3, 0xe4fbff, 30, .5);
      c.sun(-10, 72, -5, 0xe8f6f4, .9);
      c.heaven = d -> v(.55, .82, .95);
      c.eye = v(12.4, 2.5, 13.6); c.look = v(-1.6, 3.4, -1.4); c.fov = 64; c.ambient = v(.27, .33, .34); c.fog = v(.07, .13, .14); c.fogDepth = 150; c.exposure = 1.12; c.gloss = 0;
      c.render(new File(args[0]), (int) (1600 * scale), (int) (1000 * scale), Integer.parseInt(args[2]));
   }
}
