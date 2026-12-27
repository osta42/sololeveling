import java.io.File;
import java.util.*;

/**
 * Concept art for gate b6, the Walking Hill, and its Lord, the Goad (docs/gates/b6-walking-hill.md). The bodies are written
 * bone by bone as the game's own shapes are, so that the code can be taken over.
 * javac -d TMP tools/BossConcept.java tools/GateConcept.java tools/GateConceptB6.java
 * java -cp TMP GateConceptB6 docs/shots/gates/worlds SCALE SAMPLES [b6-walking-hill | lord | crowd | face]
 */
public class GateConceptB6 extends GateConcept {
   static final Mat
      OXBLOOD = mat(CLOTH, 0, .18, 0x8a2a22, 0x7c251e, 0x983228), OXDARK = mat(CLOTH, 0, .15, 0x521a18, 0x481614, 0x5e201c), HIDE = mat(CLOTH, 0, .12, 0x4a3022, 0x40291d, 0x553829), SINEW = mat(PLANK, 0, .1, 0x8c6a50, 0x7e5e46, 0x99765a), SINEWD = mat(PLANK, 0, .1, 0x5e4232, 0x53392b, 0x6a4c3a),
      IRONB = mat(METAL, 0, .5, 0x34363c, 0x2c2e34, 0x3e4047), STEEL = mat(METAL, 0, 1, 0xb4bac2, 0xa4aab3, 0xc6ccd3), BRASS = mat(METAL, 0, .9, 0xc4933c, 0xb48632, 0xd4a650), OAK = mat(PLANK, 0, .1, 0xa58456, 0x97784c, 0xb29162), OAKD = mat(PLANK, 0, .1, 0x6c5030, 0x604629, 0x785b39),
      BONEC = mat(CLOTH, 0, .1, 0xe8dcc0, 0xdccfb0, 0xf2e8d0), DARKV = mat(CLOTH, 0, 0, 0x14100f, 0x100c0c), HUSK = mat(PLANK, 0, .05, 0x9a8a48, 0x8c7c3e, 0xa89856), HUSKD = mat(PLANK, 0, .05, 0x5c4c26, 0x51431f, 0x68572e), THORN = mat(PLANK, 0, .1, 0xc8b478, 0xbaa66a, 0xd6c288), MAW = mat(CLOTH, 0, .2, 0x7a2430, 0x6c1e29),
      STRAWC = mat(PLANK, 0, .1, 0xdcb85c, 0xcea94e, 0xe8c66e), SACK = mat(CLOTH, 0, .05, 0xb09a72, 0xa28c65, 0xbea880), SACKD = mat(CLOTH, 0, .05, 0x8a7654, 0x7d6a4a, 0x968260), GREENE = mat(TILE, .3, .9, 0x3f9a5a, 0x2f8a4e, 0x58b070), GREEND = mat(TILE, .1, .9, 0x1f5a48, 0x194e3e), WING = mat(CLOTH, 0, .6, 0xc8d4cc, 0xb8c6be, 0xd8e2da),
      BARKC = mat(PLANK, 0, .05, 0x5a4632, 0x4e3c2a, 0x66503a), WHITEE = mat(CLOTH, 0, .5, 0xf0e6d0, 0xe8dcc4), NAILC = mat(ROCK, 0, .2, 0xc8bea6, 0xbab098), FLOWERW = mat(CLOTH, 0, .05, 0xf4ece0, 0xf0dce0, 0xfaf6ee);
   static final Mat EYE = mat(GLOW, 1.5, 0, 0xd8f4ff), EYEA = mat(GLOW, 1.2, 0, 0xffb040), IRIS = mat(CLOTH, .3, .4, 0xd88a28, 0xc87a20), GLINT = mat(GLOW, 1.6, 0, 0xfff8e8), VIOLET = mat(GLOW, .9, 0, 0xb42cf0);
   static final Mat[] HIDEG = {mat(ROCK, 0, .05, 0x8a8a78, 0x7d7e6c, 0x979784), mat(ROCK, 0, .05, 0x76776a, 0x6a6c5f, 0x828476), mat(ROCK, 0, .05, 0x9a9682, 0x8c8975, 0xa8a48f)},
      MOSSG = {mat(CLOTH, 0, .05, 0x5f8a3a, 0x537c32, 0x6c9845), mat(CLOTH, 0, .05, 0x4a7434, 0x40672c, 0x56823d), mat(CLOTH, 0, .05, 0x7c9a40, 0x6e8c36, 0x8aa84c)}, LEAFC = {mat(CLOTH, 0, .05, 0x4c7a34, 0x426d2c, 0x58883e), mat(CLOTH, 0, .05, 0x6a9440, 0x5d8637, 0x78a34c), mat(CLOTH, 0, .05, 0x3c6a38, 0x335d2f, 0x477742)};

   // ---------------------------------------------------------------- bones, as the game has them
   static final class Bn { String parent; double[] p; }
   final Map<String, Bn> rig = new HashMap<>();
   Map<String, double[]> pose = new HashMap<>();
   String on = "root";

   void bone(String name, String parent, double[] pivot) {
      if (name.equals("root")) { on = name; return; }
      if (!rig.containsKey(name)) { Bn b = new Bn(); b.parent = parent; b.p = pivot; rig.put(name, b); }
      on = name;
   }

   void fresh(Object... turns) {
      rig.clear(); pose = new HashMap<>(); on = "root";
      for (int i = 0; i < turns.length; i += 2) pose.put((String) turns[i], (double[]) turns[i + 1]);
   }

   static double[] spin(double[] p, double[] r) {
      double x = p[0], y = p[1], z = p[2], a = Math.toRadians(r[2]), c = Math.cos(a), s = Math.sin(a), t = x * c - y * s; y = x * s + y * c; x = t;
      a = Math.toRadians(r[0]); c = Math.cos(a); s = Math.sin(a); t = y * c - z * s; z = y * s + z * c; y = t;
      a = Math.toRadians(r[1]); c = Math.cos(a); s = Math.sin(a); t = x * c + z * s; z = -x * s + z * c; x = t;
      return v(x, y, z);
   }

   /** A point of a bone, turned with it and all it hangs on; still in the model's own units. */
   double[] posed(double[] p, boolean way) {
      for (String b = on; !b.equals("root");) {
         Bn n = rig.get(b); double[] r = pose.get(b);
         if (r != null) { double[] q = spin(way ? p : sub(p, n.p), r); p = way ? q : v(q[0] + n.p[0] + (r.length > 3 ? r[3] : 0), q[1] + n.p[1] + (r.length > 3 ? r[4] : 0), q[2] + n.p[2] + (r.length > 3 ? r[5] : 0)); }
         b = n.parent;
      }
      return p;
   }

   @Override double[] w(double[] p) { return super.w(on.equals("root") ? p : posed(p, false)); }
   @Override double[] dir(double x, double y, double z) { double[] d = on.equals("root") ? v(x, y, z) : posed(v(x, y, z), true); return super.dir(d[0], d[1], d[2]); }

   void turned(double x, double z, double[][] p, int parts, double thick, Mat... m) {
      for (int i = 0; i + 1 < p.length; i++) for (int k = 0; k < parts; k++) {
         double a = Math.PI * 2 * k / parts, c = Math.cos(a), s = Math.sin(a), r = Math.max(p[i][0], p[i + 1][0]);
         bar(v(x + c * p[i][0], p[i][1], z + s * p[i][0]), v(x + c * p[i + 1][0], p[i + 1][1], z + s * p[i + 1][0]), v(-s, 0, c), 2 * Math.PI * r / parts * 1.03, thick, m[k % m.length]);
      }
   }


   // ================================================================ the Goad
   /** Leather, iron and somebody else's strength: he has sat in the nape of its neck until he grew there. */
   void goad() {
      bone("hips", "root", v(0, 34, 0));
      ring(v(0, 35, 0), v(0, 1, 0), 7, 2, 5, 10, HIDE, 0); ring(v(0, 37.4, 0), v(0, 1, .05), 7.4, 1, 1.6, 12, BRASS, 0); turned(0, 0, new double[][] {{6.4, 40}, {7.4, 34}, {5, 29}, {1.4, 26}}, 9, 2, SINEW, SINEWD, SINEW);
      // six roots, that were once two legs
      for (int i = 0; i < 6; i++) { double a = Math.PI * 2 * (i + .5) / 6, c = Math.cos(a), s = Math.sin(a);
         double[] p = v(c * 5, 33, s * 5), q = v(c * 17, 25, s * 17), e = v(c * 24, 1, s * 24);
         bone("root" + i, "hips", p); taper(p, q, 5.4, 4.2, 4, SINEW, SINEWD); limb(mix(p, q, .3), v(q[0] * .9, q[1] + 3.4, q[2] * .9), 1.4, SINEWD); ring(mix(p, q, .62), sub(q, p), 3.1, .9, 1.6, 7, IRONB, 0);
         bone("shin" + i, "root" + i, q); taper(q, e, 4.4, 1.6, 5, SINEW, SINEWD); limb(q, v(q[0] + c * 4, q[1] + 3, q[2] + s * 4), 2, SINEWD);
         for (int k = -1; k <= 1; k++) limb(v(e[0], 3.6, e[2]), v(e[0] + c * 4 - s * k * 3, .4, e[2] + s * 4 + c * k * 3), 1.2, SINEWD); }
      // the coat, in long tails over the roots
      for (int i = 0; i < 9; i++) { double a = Math.PI * 2 * (i + .5) / 9, c = Math.cos(a), s = Math.sin(a), l = 17 + 4 * hash(i, 2, 5); if (s > .75) continue; bone("tail" + i, "hips", v(c * 7, 38, s * 7));
         bar(v(c * 7, 39, s * 7), v(c * 11.4, 39 - l * .5, s * 11.4), v(-s, 0, c), 6, 1, i % 2 == 0 ? OXBLOOD : OXDARK); bar(v(c * 11.4, 39.4 - l * .5, s * 11.4), v(c * 14.5, 39 - l, s * 14.5), v(-s, 0, c), 6.6, .9, i % 2 == 0 ? OXBLOOD : OXDARK); bar(v(c * 14.4, 39.6 - l, s * 14.4), v(c * 15, 37.8 - l, s * 15), v(-s, 0, c), 6.8, 1.3, HIDE); }
      bone("body", "hips", v(0, 39, 0));
      taper(v(0, 37, 0), v(0, 62, -1.5), 9, 13, 5, OXDARK, OXBLOOD); 
      for (int s = -1; s <= 1; s += 2) { bar(v(s * 3.4, 38, 4.4), v(s * 5.4, 64, 5.4), v(1, 0, 0), 5, 1.4, OXBLOOD); bar(v(s * 6.4, 38, 0), v(s * 8.6, 63, -1), v(0, 0, 1), 9, 1.4, OXBLOOD); bar(v(s * 1.6, 39, 5.4), v(s * 3, 64, 6.6), v(1, 0, 0), .9, 1, BRASS);
         // straps crossed over the chest, and what they are buckled with
         bar(v(s * 6.6, 62, 6.6), v(-s * 5, 43, 6.2), v(1, 0, 0), 2.4, .8, HIDE); }
      bar(v(-5, 40, -5.4), v(-7, 63, -7.4), v(1, 0, 0), 8, 1.2, OXBLOOD); bar(v(5, 40, -5.4), v(7, 63, -7.4), v(1, 0, 0), 8, 1.2, OXBLOOD); bar(v(0, 39, -5.8), v(0, 63, -7.8), v(1, 0, 0), 2, 1, HIDE);
      ring(v(0, 52.4, 7.2), v(0, 0, 1), 2.6, 1, 1.2, 8, BRASS, 0); limb(v(-2, 52.4, 7.4), v(2.4, 52.4, 7.6), .8, BRASS);
      for (int i = 0; i < 4; i++) { bar(v(-6.6, 42 + i * 5, 4.6), v(-7.4, 44 + i * 5, -4), v(0, 1, 0), 1.6, 1.2, HIDE); bar(v(6.6, 42 + i * 5, 4.6), v(7.4, 44 + i * 5, -4), v(0, 1, 0), 1.6, 1.2, HIDE); }
      // a collar that stands up to his cheeks
      for (int i = 0; i < 9; i++) { double a = Math.PI * (i / 8.0) + Math.PI, c = Math.cos(a), s = Math.sin(a); bar(v(c * 6.4, 62, s * 5 - 1), v(c * 8.4, 72 + 2 * hash(i, 1, 1), s * 7.4 - 2), v(-s, 0, c), 3.4, .9, i % 2 == 0 ? OXBLOOD : OXDARK); }
      // the yoke across his shoulders: it was made for two oxen
      bone("yoke", "body", v(0, 65, -3));
      limb(v(-13, 67.4, -3), v(13, 67.4, -3), 5.4, OAK); for (int s = -1; s <= 1; s += 2) { limb(v(s * 12, 67.2, -3), v(s * 25, 70.4, -3), 4.8, OAK); limb(v(s * 24, 70.2, -3), v(s * 36, 67, -3), 4, OAK); limb(v(s * 35, 67.4, -3), v(s * 39, 64, -3), 3, OAKD); ring(v(s * 13, 67.4, -3), v(1, 0, 0), 3.4, .8, 2, 8, IRONB, 0); ring(v(s * 30.6, 68.6, -3), v(1, 0, 0), 3, .8, 2, 8, IRONB, 0);
         // its bows, hanging empty
         double[] l = null; for (int i = 0; i <= 8; i++) { double a = Math.PI * i / 8; double[] p = v(s * 24 + Math.cos(a) * 6.4, 67 - (i == 0 || i == 8 ? 0 : 7) - Math.sin(a) * 10, -3); if (l != null) limb(l, p, 1.7, OAKD); l = p; }
         ring(v(s * 37.4, 62, -3), v(0, 0, 1), 2.6, .9, 1, 9, BRASS, 0); for (int i = 0; i < 4; i++) limb(v(s * 37.4, 59.6 - i * 3, -3), v(s * 37.4, 57 - i * 3, -3), i % 2 == 0 ? 1.6 : 1, IRONB); }
      // no face: a bridle with nobody in it, and blinkers
      bone("head", "body", v(0, 67, 0));
      taper(v(0, 65, -1), v(0, 72, 0), 6, 7, 2, SINEWD, SINEW); box(-4.4, 71, -4.6, 4.4, 83, 3.4, DARKV); bar(v(0, 82.6, -5.6), v(0, 84.4, 3.4), v(1, 0, 0), 9.4, 1.6, OXBLOOD); bar(v(0, 71, -5.2), v(0, 83.4, -5.4), v(1, 0, 0), 9.4, 1.4, OXBLOOD);
      for (int s = -1; s <= 1; s += 2) { bar(v(s * 4.8, 70.6, -.6), v(s * 4.9, 83.6, -.8), v(0, 0, 1), 8.6, 1.2, OXBLOOD); bar(v(s * 5.4, 75.6, 3), v(s * 7.4, 76.4, 11), v(0, 1, 0), 7.6, 1, OXDARK); bar(v(s * 5.6, 79.8, 3), v(s * 7.6, 80.4, 11.2), v(0, 1, 0), 1, 1.3, BRASS); disc(v(s * 6.7, 76, 6.6), v(1, 0, .2), 1.6, 1.3, 4, BRASS); limb(v(s * 4.6, 72, 3), v(s * 3, 68.6, 8.4), 1.1, HIDE); ring(v(s * 3.6, 68.8, 8), v(1, 0, 0), 1.9, .7, .7, 8, BRASS, 0); box(s * 2.2 - .9, 76.4, 3, s * 2.2 + .9, 78, 3.7, EYE); }
      bar(v(0, 83, 3.6), v(0, 70, 7.6), v(1, 0, 0), 1.8, 1, HIDE); bar(v(-4.4, 73.4, 5), v(4.4, 73.4, 5), v(0, 1, 0), 1.6, 1, HIDE); limb(v(-3.8, 68.8, 8), v(3.8, 68.8, 8), 1.2, IRONB); bar(v(-4.8, 81.4, 3.6), v(4.8, 81.4, 3.6), v(0, 1, 0), 1.8, 1, HIDE);
      // a plume, from the days when it was a procession
      bone("plume", "head", v(0, 84, -2)); limb(v(0, 84, -2), v(0, 88, -2), 1.4, BRASS); for (int i = 0; i < 5; i++) { double[] a = v(0, 88, -2), b = v((i - 2) * 1.6, 96 - Math.abs(i - 2), -4 - i % 2), c = v((i - 2) * 2.8, 99 - Math.abs(i - 2) * 2, -10 - i % 2 * 2); bar(a, b, v(1, 0, 0), 1.8, .8, BONEC); bar(b, c, v(1, 0, 0), 2.2, .7, BONEC); }
      for (int s = -1; s <= 1; s += 2) { String k = s < 0 ? "R" : "L";
         bone("arm" + k, "body", v(s * 10, 61, -1)); disc(v(s * 10.4, 61, -1), v(1, 0, 0), 4.4, 5, 6, OXBLOOD); ring(v(s * 13, 61, -1), v(1, 0, 0), 4, .8, 1, 10, BRASS, 0); taper(v(s * 10.6, 61, -1), v(s * 11, 43, -1), 5.4, 4, 4, OXBLOOD, OXDARK); 
         bone("fore" + k, "arm" + k, v(s * 11, 43, -1)); taper(v(s * 11, 44, -1), v(s * 11, 26, -1), 4, 3.4, 4, SINEW, SINEWD); for (int i = 0; i < 4; i++) ring(v(s * 11, 29 + i * 3.4, -1), v(0, 1, i % 2 == 0 ? .16 : -.16), 2.7, 1, 1.8, 7, i == 3 ? BRASS : HIDE, 0);
         bone("hand" + k, "fore" + k, v(s * 11, 25, -1)); box(s * 11 - 2.2, 20.4, -3.2, s * 11 + 2.2, 26, 1.6, HIDE); for (int i = 0; i < 4; i++) { limb(v(s * 11 - 1.7 + i * 1.15, 20.8, 1.4), v(s * 11 - 1.7 + i * 1.15, 18.6, 3.2), 1.1, SINEW); limb(v(s * 11 - 1.7 + i * 1.15, 18.6, 3.2), v(s * 11 - 1.7 + i * 1.15, 21, 4.6), 1, SINEW); }
      }
      // the goad: eight blocks of ash, a thorn of steel, a hook to pull with, and a bell
      bone("goad", "handR", v(-11, 21, 2.6));
      limb(v(-11, 21, -58), v(-11, 21, 62), 2, OAK); for (int i = 0; i < 6; i++) ring(v(-11, 21, -10 + i * 4), v(0, 0, 1), 1.5, .5, 2, 6, i % 2 == 0 ? OXBLOOD : HIDE, 0); ring(v(-11, 21, 60), v(0, 0, 1), 1.6, .8, 5, 7, IRONB, 0);
      double[][] th = {v(-11, 21, 60), v(-11, 21.6, 68), v(-11, 21, 76), v(-11, 19.6, 84)}; for (int i = 0; i < 3; i++) limb(th[i], th[i + 1], 2.6 - i * .8, STEEL); double[][] hk = {v(-11, 21, 62), v(-11, 27, 65), v(-11, 29.6, 60), v(-11, 27.4, 55)}; for (int i = 0; i < 3; i++) limb(hk[i], hk[i + 1], 1.7 - i * .4, STEEL); limb(v(-11, 21, -58), v(-11, 21, -66), 1.3, STEEL);
      bone("bell", "goad", v(-11, 20, 54)); limb(v(-11, 20, 54), v(-11, 17.4, 54), .6, HIDE); turned(-11, 54, new double[][] {{1, 17.6}, {1.9, 16}, {2.8, 13}}, 7, .8, BRASS);
      // reins in the other hand, and the long one he strikes with
      bone("reins", "handL", v(11, 21, 2)); for (int i = 0; i < 4; i++) ring(v(11, 21, 2 + i * .7), v(.2, .1, 1), 3.4 + i * .4, .9, .9, 10, i % 2 == 0 ? HIDE : OXDARK, 0);
      String on = "handL"; for (int i = 0; i < 8; i++) { bone("lash" + i, on, v(11, 21, 4 + i * 11)); bar(v(11, 21, 4 + i * 11), v(11, 21, 15.6 + i * 11), v(1, 0, 0), 1.9 - i * .14, 1.2 - i * .06, i % 2 == 0 ? HIDE : OXDARK); ring(v(11, 21, 15 + i * 11), v(1, 0, 0), 1.2, .5, .6, 6, IRONB, 0); on = "lash" + i; } limb(v(11, 21, 92), v(11, 21, 98), 1.4, STEEL);
      bone("root", "", null);
   }

   /** A limb of several pieces, thinner toward its end. */
   void taper(double[] a, double[] b, double wa, double wb, int n, Mat... m) {
      for (int i = 0; i < n; i++) { double t = i / (double) n, u = (i + 1.15) / n; limb(mix(a, b, t), mix(a, b, Math.min(1.02, u)), wa + (wb - wa) * (i + .5) / n, m[i % m.length]); }
   }

   // ================================================================ the Burr: a seed with a mouth
   void burr() {
      bone("body", "root", v(0, 9, 0));
      for (int h = 0; h < 2; h++) { double u = h == 0 ? 1 : -1; bone(h == 0 ? "top" : "low", "body", v(0, 9, -6));
         turned(0, 0, h == 0 ? new double[][] {{7.2, 9.4}, {6.6, 12.6}, {4.2, 15.4}, {.6, 16.6}} : new double[][] {{.6, 1.6}, {4.2, 2.8}, {6.6, 5.6}, {7.2, 8.8}}, 9, 1.6, HUSK, HUSKD, HUSK); disc(v(0, 9 + u * .9, 0), v(0, 1, 0), 6.6, 1, 5, MAW);
         for (int i = 0; i < 26; i++) { double y = (i + .5) / 26, a = i * 2.39996, r = Math.sqrt(1 - y * y * .92); double[] n = v(Math.cos(a) * r, u * y, Math.sin(a) * r), p = v(n[0] * 6.8, 9 + n[1] * 6.8, n[2] * 6.8), q = v(n[0] * 11, 9 + n[1] * 11, n[2] * 11); limb(p, q, .85, i % 3 == 0 ? HUSKD : THORN); limb(q, v(q[0] + n[2] * 1.4, q[1] - 1.2, q[2] - n[0] * 1.4), .6, THORN); }
         for (int i = 0; i < 9; i++) { double a = Math.PI * (i / 8.0); double[] p = v(Math.cos(a) * 6, 9 + u * .6, Math.sin(a) * 6); limb(p, v(p[0] * .94, 9 - u * 1.4, p[2] * .94), .9, BONEC); } }
      for (int s = -1; s <= 1; s += 2) { bone("top", "body", null); box(s * 3 - 1.1, 11.4, 5.4, s * 3 + 1.1, 13.4, 7.2, EYEA); }
      bone("root", "", null);
   }

   // ================================================================ the Gadfly
   void gadfly() {
      bone("body", "root", v(0, 8, 0));
      taper(v(0, 8, -4), v(0, 9, 4), 6, 6.4, 3, HIDE, HUSKD); for (int i = 0; i < 9; i++) limb(v((hash(i, 1, 2) - .5) * 5, 11, -3 + i * .8), v((hash(i, 1, 2) - .5) * 7, 13, -4 + i * .8), .5, HUSK);
      bone("tail", "body", v(0, 8, -4)); for (int i = 0; i < 5; i++) ring(v(0, 7.8 - i * .5, -5 - i * 2.4), v(0, .1, 1), 3.4 - i * .42, 1.4, 2.6, 8, i % 2 == 0 ? HUSKD : STRAWC, 0); limb(v(0, 8, -4), v(0, 5.4, -16), 4, HIDE); limb(v(0, 5.4, -16), v(0, 5, -20), 1.4, HUSKD);
      bone("head", "body", v(0, 9, 4)); box(-2.4, 6.6, 3.6, 2.4, 11, 7.6, HIDE); for (int s = -1; s <= 1; s += 2) { for (int i = 0; i < 3; i++) ring(v(s * 2.7, 9.6, 6), v(s, .2, .5), 2.6 - i, 1.1, 1.6 + i * .6, 8, i % 2 == 0 ? GREENE : GREEND, 0); limb(v(s * 1, 11, 7), v(s * 2.6, 13.6, 9.4), .5, HIDE); }
      bone("sting", "head", v(0, 7.4, 7)); limb(v(0, 7.4, 6.6), v(0, 6.4, 12), 1.8, IRONB); limb(v(0, 6.5, 11.6), v(0, 5.4, 19), 1.1, STEEL); limb(v(0, 5.5, 18.6), v(0, 5, 22.4), .6, STEEL);
      for (int s = -1; s <= 1; s += 2) { String k = s < 0 ? "R" : "L"; for (int w = 0; w < 2; w++) { bone((w == 0 ? "wing" : "hind") + k, "body", v(s * 2.4, 11.4, 1 - w * 3)); double z = 1 - w * 3, l = w == 0 ? 17 : 11; bar(v(s * 2.4, 11.6, z), v(s * (2.4 + l), 12.6, z - 3 - w * 2), v(0, 0, 1), w == 0 ? 6 : 5, .3, WING); limb(v(s * 2.4, 11.8, z + 2.4), v(s * (2.4 + l), 12.9, z - .6 - w * 2), .6, HIDE); for (int i = 1; i < 4; i++) limb(v(s * (2.4 + l * i / 5.0), 12, z + 1.6), v(s * (2.4 + l * (i + 1) / 5.0), 12.4, z - 5 - w), .35, HIDE); }
         for (int i = 0; i < 3; i++) { bone("leg" + k + i, "body", v(s * 2, 6.6, 3 - i * 3)); limb(v(s * 2, 6.6, 3 - i * 3), v(s * 5.6, 4.6, 3.6 - i * 3.6), .8, HIDE); limb(v(s * 5.6, 4.6, 3.6 - i * 3.6), v(s * 5, -.4, 2.8 - i * 4), .6, HUSKD); } }
      bone("root", "", null);
   }

   // ================================================================ the Hobbler: a horse collar on a sack of straw, chained at the ankles
   void hobbler() {
      bone("hips", "root", v(0, 16, 0)); taper(v(0, 14, 0), v(0, 20, 0), 11, 12, 2, SACK, SACKD); ring(v(0, 17.6, 0), v(0, 1, 0), 7.4, 1, 2.4, 10, HIDE, 0);
      for (int s = -1; s <= 1; s += 2) { String k = s < 0 ? "R" : "L"; bone("leg" + k, "hips", v(s * 3.6, 15, 0)); taper(v(s * 3.6, 16, 0), v(s * 4, 5, 0), 5, 4.4, 3, SACK, SACKD); bar(v(s * 4, 1.8, -3), v(s * 4.4, 1.6, 5.4), v(1, 0, 0), 5, 3.4, HIDE); ring(v(s * 4, 5.4, 0), v(0, 1, 0), 3.2, 1.2, 2.4, 8, IRONB, 0); for (int i = 0; i < 4; i++) limb(v(s * 4 + (i - 1.5), 3.4, 2), v(s * 4 + (i - 1.5) * 1.6, 1.4, 6.6), .5, STRAWC); }
      bone("hobble", "hips", v(0, 5, 0)); for (int i = -2; i <= 2; i++) limb(v(i * 1.5 - .8, 4 + Math.abs(i) * .5, 3), v(i * 1.5 + .8, 4 + Math.abs(i) * .5, 3), i % 2 == 0 ? 1.5 : .9, IRONB);
      bone("body", "hips", v(0, 19, 0)); turned(0, 0, new double[][] {{6.4, 18}, {8.6, 23}, {8.4, 29}, {5, 33}}, 9, 2.4, SACK, SACKD, SACK); for (int i = 0; i < 5; i++) bar(v(-.2, 20 + i * 2.4, 8.2 + (i < 3 ? .5 : .2)), v(1.6, 21 + i * 2.4, 8.2 + (i < 3 ? .5 : .2)), v(0, 1, 0), .6, .6, HIDE); for (int s = -1; s <= 1; s += 2) bar(v(s * 4, 32, 5.4), v(-s * 5, 19.6, 7.4), v(1, 0, 0), 2, .8, HIDE);
      for (int i = 0; i < 12; i++) { double a = i * 2.4, r = 3.6; limb(v(Math.cos(a) * r, 32, Math.sin(a) * r), v(Math.cos(a) * 6.4, 35.4 + 2 * hash(i, 1, 4), Math.sin(a) * 6), .5, STRAWC); }
      // the collar: where a neck should be, and a face
      bone("head", "body", v(0, 33, 0)); double[] l = null; for (int i = 0; i <= 14; i++) { double a = Math.PI * 2 * i / 14, x = Math.sin(a) * (5.6 + 1.2 * Math.cos(a)), y = 42 - Math.cos(a) * 9.4; double[] p = v(x * -1, y, .6 + Math.cos(a) * 1.4); if (l != null) { limb(l, p, 4.6, i % 7 == 0 ? OXDARK : OXBLOOD); } l = p; } 
      for (int s = -1; s <= 1; s += 2) { limb(v(s * 5.4, 34.6, 3.6), v(s * 7.6, 43, 3.4), 1.3, BRASS); limb(v(s * 7.6, 43, 3.4), v(s * 3.4, 53.6, 3), 1.3, BRASS); disc(v(s * 3.2, 55, 3), v(0, 0, 1), 1.3, 1.2, 4, BRASS); } box(-3, 36.4, -.4, 3, 47, .4, DARKV); for (int s = -1; s <= 1; s += 2) box(s * 1.7 - .6, 42.6, .4, s * 1.7 + .6, 43.8, .9, EYE);
      for (int s = -1; s <= 1; s += 2) { String k = s < 0 ? "R" : "L"; bone("arm" + k, "body", v(s * 8, 29.6, 0)); taper(v(s * 8, 30, 0), v(s * 10, 19, 0), 4.6, 4, 3, SACK, SACKD); bone("fore" + k, "arm" + k, v(s * 10, 19, 0)); taper(v(s * 10, 19.6, 0), v(s * 10, 9, 0), 4, 3.6, 3, SACKD, SACK); ring(v(s * 10, 11, 0), v(0, 1, 0), 2.6, .8, 1.6, 7, HIDE, 0); box(s * 10 - 2, 5.6, -2, s * 10 + 2, 9.6, 2, HIDE); for (int i = 0; i < 3; i++) limb(v(s * 10 - 1.4 + i * 1.4, 7, 1.6), v(s * 10 - 1.8 + i * 1.8, 4, 3), .6, STRAWC); }
      // a maul to drive spikes with
      bone("maul", "foreR", v(-10, 7.4, 0)); limb(v(-10, 7.4, -9), v(-10, 7.4, 22), 1.8, OAK); limb(v(-10, 13.4, 22), v(-10, 1.4, 22), 7, OAKD); for (int i = -1; i <= 1; i += 2) ring(v(-10, 7.4 + i * 4.4, 22), v(0, 1, 0), 4.4, 1.1, 1.8, 8, IRONB, 0);
      bone("root", "", null);
   }

   // ================================================================ the Farrier: who shod the giant
   void farrier() {
      bone("hips", "root", v(0, 22, 0)); taper(v(0, 20, 0), v(0, 28, 0), 13, 15, 2, HIDE, OXDARK); ring(v(0, 26, 0), v(0, 1, 0), 9.4, 1.4, 3, 12, IRONB, 0); disc(v(0, 26, 9.4), v(0, 0, 1), 2.6, 1.4, 5, BRASS);
      bone("apron", "hips", v(0, 25, 8)); for (int i = -2; i <= 2; i++) { bar(v(i * 3, 25, 9), v(i * 3.4, 14, 10.4), v(1, 0, 0), 3.2, 1, i % 2 == 0 ? OXBLOOD : OXDARK); bar(v(i * 3.4, 14.4, 10.4), v(i * 3.7, 5.4 + Math.abs(i), 10.8), v(1, 0, 0), 3.5, .9, i % 2 == 0 ? OXBLOOD : OXDARK); }
      for (int s = -1; s <= 1; s += 2) { String k = s < 0 ? "R" : "L"; bone("leg" + k, "hips", v(s * 5, 21, 0)); taper(v(s * 5, 22, 0), v(s * 5.4, 11, 0), 7, 6.4, 3, HIDE, OXDARK); bone("shin" + k, "leg" + k, v(s * 5.4, 11, 0)); taper(v(s * 5.4, 11.6, 0), v(s * 5.6, 3, 0), 6, 7, 2, SINEWD, HIDE); shoe(s * 5.6, 1, 1.4, 5.4, 2); }
      bone("body", "hips", v(0, 27, 0)); taper(v(0, 26, 0), v(0, 46, -1), 14, 19, 4, HIDE, OXDARK, HIDE);
      // an anvil, worn as a breastplate
      box(-9, 35, 8, 9, 41, 13, IRONB); bar(v(-9, 39.4, 10.4), v(-18, 40.4, 10.4), v(0, 0, 1), 3.6, 3, IRONB); box(-5, 31, 8.4, 5, 35.4, 12, IRONB); box(-7.4, 28.6, 8, 7.4, 31.4, 12.6, IRONB); box(-9.2, 40.6, 7.8, 9.2, 41.6, 13.2, STEEL); for (int s = -1; s <= 1; s += 2) bar(v(s * 7, 40, 8), v(s * 9, 47, -6), v(1, 0, 0), 3, 1.2, HIDE);
      for (int s = -1; s <= 1; s += 2) disc(v(s * 11, 45, -1), v(1, .2, 0), 6.4, 7, 7, OXBLOOD);
      // nails on its back, as long as swords
      bone("nails", "body", v(0, 40, -11)); taper(v(0, 26, -12), v(0, 44, -12), 9, 11, 3, HIDE, OXBLOOD); for (int i = 0; i < 7; i++) { double x = -3.9 + i * 1.3, h = 52 + 5 * hash(i, 3, 3); limb(v(x, 40, -12 + i % 3), v(x * 1.3, h, -13 + i % 3), 1.2, STEEL); box(x * 1.3 - 1.2, h, -14.2 + i % 3, x * 1.3 + 1.2, h + 1.2, -11.8 + i % 3, IRONB); }
      // a horseshoe for a head, open end up; nails for teeth
      bone("head", "body", v(0, 47, 0)); taper(v(0, 45, 0), v(0, 50, 1), 7, 6, 2, SINEWD, SINEW); double[] l = null; for (int i = 0; i <= 12; i++) { double a = -2.5 + 5.0 * i / 12; double[] p = v(Math.sin(a) * 8, 58.6 - Math.cos(a) * 8.6, 1); if (l != null) bar(l, p, v(0, 0, 1), 5, 3.4, IRONB); if (i % 2 == 1) limb(v(p[0], p[1], 3), v(p[0] * .93, p[1], 5), .9, STEEL); l = p; } box(-5, 52, -.6, 5, 62, .4, DARKV); for (int s = -1; s <= 1; s += 2) { box(s * 2.4 - .9, 57.6, .4, s * 2.4 + .9, 59.2, 1.2, EYE); box(s * 5.2 - 2, 65, -1.6, s * 5.2 + 2, 67.4, 3.6, IRONB); }
      for (int s = -1; s <= 1; s += 2) { String k = s < 0 ? "R" : "L"; bone("arm" + k, "body", v(s * 14, 44, -1)); taper(v(s * 14, 44, -1), v(s * 16, 29, -1), 7.4, 6.4, 3, SINEW, SINEWD); bone("fore" + k, "arm" + k, v(s * 16, 29, -1)); taper(v(s * 16, 30, -1), v(s * 16, 14, 0), 6.4, 7, 3, SINEWD, SINEW); ring(v(s * 16, 21, -.6), v(0, 1, 0), 4.4, 1.4, 5, 9, HIDE, 0); box(s * 16 - 3.2, 8.6, -3.4, s * 16 + 3.2, 14.6, 3.2, HIDE); }
      bone("hammer", "foreR", v(-16, 11, 0)); limb(v(-16, 11, -8), v(-16, 11, 24), 2.2, OAK); limb(v(-16, 18, 24), v(-16, 6, 24), 7, IRONB); limb(v(-16, 6.4, 24), v(-16, 1.6, 24), 4.4, STEEL);
      bone("tongs", "foreL", v(16, 11, 0)); bone("jawA", "tongs", v(16, 11, 10)); bone("jawB", "tongs", v(16, 11, 10)); for (int s = -1; s <= 1; s += 2) { bone(s < 0 ? "jawA" : "jawB", "tongs", null); limb(v(16 - s * 2.6, 11, -8), v(16, 11, 11), 1.6, IRONB); limb(v(16, 11, 10), v(16 + s * 5, 11, 18), 1.8, IRONB); limb(v(16 + s * 5, 11, 18), v(16 + s * 4, 11, 27), 1.7, IRONB); limb(v(16 + s * 4, 11, 27), v(16 + s * .8, 11, 31), 1.7, STEEL); }
      bone("root", "", null);
   }

   void shoe(double x, double y, double z, double r, double deep) { double[] l = null; for (int i = 0; i <= 8; i++) { double a = -2.4 + 4.8 * i / 8; double[] p = v(x + Math.sin(a) * r, y, z + Math.cos(a) * r); if (l != null) bar(l, p, v(0, 1, 0), deep, 2.6, IRONB); l = p; } }

   // ================================================================ the giant, in blocks: its head, the way it looks being +z
   /** Its middle at the origin. Hair of grass, a brow of rock, and the kindest face for a hundred miles. */
   void giantHead() {
      bone("skull", "root", v(0, 0, -14));
      // the skull, in rough courses
      double[][] c = {{-11, 7, 9}, {-6, 10.6, 13}, {-1, 13, 15.4}, {4, 14, 16}, {9, 13.2, 15}, {13, 10.6, 12}, {16, 6.4, 7.4}};
      for (int i = 0; i < c.length; i++) { double y = c[i][0], rx = c[i][1], rz = c[i][2]; int n = 14; for (int k = 0; k < n; k++) { double a = Math.PI * 2 * (k + (i % 2) * .5) / n, b = a + Math.PI * 2 / n, j = .96 + .1 * hash(i, k, 31); double[] p = v(Math.cos(a) * rx * j, y, Math.sin(a) * rz * j), q = v(Math.cos(b) * rx * j, y, Math.sin(b) * rz * j); bar(p, q, v(0, 1, 0), 5.8, 4.4, i > 3 && Math.sin(a + .2) < .55 ? MOSSG[k % 3] : HIDEG[(i + k) % 3]); } }
      box(-9, -8, -11, 9, 14, 11, HIDEG[1]);
      // brow, nose, cheeks
      for (int s = -1; s <= 1; s += 2) { bar(v(s * 1.4, 7.6, 17), v(s * 11.8, 8.2, 12.6), v(0, 1, 0), 3.6, 6, HIDEG[0]); bar(v(s * 2, 10, 17), v(s * 11.8, 10.6, 12.6), v(0, 1, 0), 2, 7, MOSSG[1]); for (int i = 0; i < 6; i++) limb(v(s * (2.6 + i * 1.6), 10, 19.6 - i * .8), v(s * (3 + i * 1.8), 7.8 - i % 2, 21.4 - i * .9), .8, MOSSG[i % 3]);
         bar(v(s * 5, -2.6, 14.6), v(s * 11, -1, 10.4), v(0, 1, 0), 5.4, 4, HIDEG[2]); 
         // an eye as wide as a door: amber, and wet
         bar(v(s * 2.4, 3.4, 17.6), v(s * 11.6, 3.4, 13.2), v(0, 1, 0), 5.6, 1, DARKV); bar(v(s * 3, 3.3, 18), v(s * 11, 3.3, 14.2), v(0, 1, 0), 4.4, 1, WHITEE); bar(v(s * 4.9, 3.4, 17.8), v(s * 8.7, 3.4, 16), v(0, 1, 0), 4.2, 1, IRIS); bar(v(s * 5.9, 3.4, 17.8), v(s * 7.7, 3.4, 16.95), v(0, 1, 0), 2.6, 1.3, DARKV); box(s * 6 + .1, 4, 17.4, s * 6 + 1, 4.9, 18.5, GLINT);
         bone("lid" + (s < 0 ? "R" : "L"), "skull", v(s * 6, 6, 12)); bar(v(s * 2, 5.2, 18.6), v(s * 11.8, 5.2, 13.9), v(0, 1, 0), 2.6, 1.4, HIDEG[1]); bone("skull", "root", null);
         bar(v(s * 2.2, .4, 18), v(s * 11.4, .6, 13.8), v(0, 1, 0), 1.6, 2.4, HIDEG[0]);
         // ears one could sleep in
         bone("ear" + (s < 0 ? "R" : "L"), "skull", v(s * 13, 2, -1)); for (int i = 0; i < 5; i++) { double a = -1.1 + i * .62; bar(v(s * 13, 2, -1), v(s * (13.6 + 7.4 * Math.cos(a * .5)), 2 + 7.4 * Math.sin(a), -4 - 2 * Math.cos(a)), v(0, 0, 1), 3, 4, i % 2 == 0 ? HIDEG[1] : HIDEG[2]); } for (int i = 0; i < 5; i++) limb(v(s * 17, 8 - i, -4), v(s * (19 + i % 2), 4.6 - i * 1.3, -5), .7, MOSSG[i % 3]); bone("skull", "root", null); }
      taper(v(0, 7, 16.6), v(0, -3, 20.4), 4, 7.4, 4, HIDEG[0], HIDEG[2]); for (int s = -1; s <= 1; s += 2) box(s * 2.4 - 1, -5, 18.6, s * 2.4 + 1, -3.4, 23.8, DARKV); bar(v(-4, -3.4, 19), v(4, -3.4, 19), v(0, 1, 0), 3.4, 5, HIDEG[1]);
      // the bit it has been made to bite on
      bone("jaw", "skull", v(0, -6, 2)); bar(v(-9, -9, 12), v(9, -9, 12), v(0, 1, 0), 5, 6, HIDEG[2]); for (int s = -1; s <= 1; s += 2) bar(v(s * 9, -9, 12), v(s * 10.6, -7, -2), v(0, 1, 0), 5.6, 4, HIDEG[1]); bar(v(0, -13, 4), v(0, -9, 14), v(1, 0, 0), 16, 4, HIDEG[0]);
      for (int i = 0; i < 26; i++) { double a = Math.PI * (i + .5) / 26, x = Math.cos(a) * 9.6, z = 4 + Math.sin(a) * 10.4, l = 7 + 7 * Math.sin(a) + 3 * hash(i, 2, 3); double[] p = v(x, -9.6, z), q = v(x * .96, -9.6 - l * .6, z + 1), e = v(x * .8, -9.6 - l, z - .6 + 2 * hash(i, 4, 3)); limb(p, q, 1.9, MOSSG[i % 3]); limb(q, e, 1.3, i % 4 == 0 ? FLOWERW : MOSSG[(i + 1) % 3]); }
      bone("bit", "skull", v(0, -5.6, 14)); limb(v(-12.4, -5.6, 14.4), v(12.4, -5.6, 14.4), 1.6, IRONB); for (int s = -1; s <= 1; s += 2) { ring(v(s * 12.6, -5.6, 13.6), v(1, 0, 0), 2.6, .8, .9, 10, IRONB, 0); bar(v(s * 12.8, -4, 12.4), v(s * 14, 9, -3), v(0, 0, 1), 2, .8, OXDARK); }
      // grass for hair, and small trees
      bone("skull", "root", null); for (int i = 0; i < 46; i++) { double a = Math.PI * 2 * hash(i, 1, 9), r = 11.5 * Math.sqrt(hash(i, 2, 9)), x = Math.cos(a) * r, z = Math.sin(a) * r * 1.1 - 1, y = 18.4 - r * r * .042; limb(v(x, y - 1.4, z), v(x * 1.14, y + 1.6 + hash(i, 3, 9), z * 1.14 - 1), 1.3, MOSSG[i % 3]); }
      for (int i = 0; i < 9; i++) { double a = i * 2.4, r = 2.5 + i * .95, x = Math.cos(a) * r, z = Math.sin(a) * r - 1, y = 18 - r * r * .042, h = 4 + 3 * hash(i, 5, 9); limb(v(x, y - 1, z), v(x, y + h, z), .7, BARKC); for (int k = 0; k < 3; k++) { double g = (2.7 - k * .5) * (.8 + .4 * hash(i, k, 8)); bar(v(x, y + h - 1 + k * 1.7, z), v(x + .2, y + h + 1.2 + k * 1.7, z), v(1, 0, k * .6), g * 2, g * 2, LEAFC[(i + k) % 3]); } }
      bone("root", "", null);
   }

   /** Its hand, in blocks, the wrist at the origin and the fingers along +z, the palm down. */
   void giantHand(String in, int side) {
      bone(in, null, null); bar(v(0, -.4, -1), v(0, -.8, 10), v(1, 0, 0), 11, 4.6, HIDEG[0]); bar(v(0, 1.8, 0), v(0, 1.6, 8.6), v(1, 0, 0), 9, 1.4, MOSSG[1]); for (int i = 0; i < 9; i++) limb(v(-3.6 + i % 3 * 3.6, 2, 1 + i / 3 * 3), v(-3.4 + i % 3 * 3.6, 3.4, i / 3 * 3), .7, MOSSG[i % 3]);
      for (int f = 0; f < 4; f++) { double x = -4.3 + f * 2.85, l = f == 0 || f == 3 ? 3.4 : 4.4; String a = in + "f" + f, b = in + "g" + f; bone(a, in, v(x, -.6, 9.4)); bar(v(x, -.6, 9), v(x * 1.1, -.7, 9.4 + l), v(1, 0, 0), 2.6, 3, HIDEG[f % 3]); bar(v(x, 1, 9.2), v(x * 1.1, .9, 8.4 + l), v(1, 0, 0), 1.6, .6, MOSSG[f % 3]); bone(b, a, v(x * 1.1, -.7, 9.4 + l)); bar(v(x * 1.1, -.7, 9 + l), v(x * 1.14, -.9, 9.4 + l * 1.95), v(1, 0, 0), 2.4, 2.6, HIDEG[(f + 1) % 3]); bar(v(x * 1.14, .3, 9.4 + l * 1.5), v(x * 1.14, .2, 9.9 + l * 1.95), v(1, 0, 0), 1.7, .5, NAILC); }
      bone(in + "t", in, v(side * 5, -.8, 3)); bar(v(side * 4.6, -.8, 2.6), v(side * 8.4, -1, 7), v(0, 0, 1), 3, 3, HIDEG[2]); bar(v(side * 8.2, -1, 6.6), v(side * 8.6, -1.2, 11), v(1, 0, 0), 2.6, 2.6, HIDEG[1]);
   }

   // ================================================================ the back of the giant
   static double half(double z) { double[][] p = {{58, 14}, {50, 30}, {40, 33}, {25, 30}, {10, 31}, {-5, 36}, {-20, 44}, {-30, 46}, {-40, 42}, {-48, 30}, {-54, 17}, {-64, 13}, {-90, 11}}; for (int i = 0; i + 1 < p.length; i++) if (z <= p[i][0] && z >= p[i + 1][0]) { double t = (p[i][0] - z) / (p[i][0] - p[i + 1][0]); return p[i][1] + (p[i + 1][1] - p[i][1]) * (t * t * (3 - 2 * t)); } return 0; }

   double back(int x, int z) { double w = half(z) + 2.4 * (n2(x, z, 7, 3) - .5); if (Math.abs(x) > w || z < -66) return Double.NaN; double in = w - Math.abs(x), y = in < 4 ? -(4 - in) * (4 - in) * .45 : 0; double sx = (Math.abs(x) - 33) / 10.0, sz = (z + 24) / 13.0, sh = 1 - sx * sx - sz * sz; if (sh > 0) y += 6 * Math.sqrt(sh); if (z < -52) y += (-52 - z) * .28; return y; }

   void hill() {
      Stuff m = (x, z, d) -> d == 0 ? n2(x, z, 6, 5) > .64 ? MOSS : GRASS : d < 3 ? EARTH : STONE;
      land(-60, 60, -66, 20, this::back, m);
      for (int s = -1; s <= 1; s += 2) for (int z = -52; z <= 14; z++) for (int y = -34; y < -2; y++) { double w = half(z) - 1.6 + 1.5 * n2(z, y, 5, 8) - (y < -12 ? (-12 - y) * .5 : 0); for (int k = 0; k < 2; k++) set((int) Math.round(s * (w - k)), y, z, n2(z, y, 6, 4 + s) > .56 ? MOSS : STONE); }
      // its spine
      double[][] k = {{5, 3.4, 4}, {-6, 3.6, 4.6}}; for (double[] o : k) for (int x = -5; x <= 5; x++) for (int y = 0; y < 7; y++) for (int z = -5; z <= 5; z++) if (x * x / 9.0 + y * y / (o[2] * o[2]) + z * z / 14.0 < 1 + .3 * hash(x, y, z)) set(x + 10, y, (int) o[0] + z, y > o[2] - 1.6 ? MOSS : STONE);
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 900; i++) { double x = (hash(i, 1, 6) - .5) * 80, z = 8 - 68 * hash(i, 2, 6), y = back((int) Math.round(x), (int) Math.round(z)); if (Double.isNaN(y) || y < -.5) continue; y = Math.floor(y); double h = .35 + .55 * hash(i, 3, 6); Mat g = MOSSG[i % 3]; for (int q = 0; q < 3; q++) limb(v(x + q * .16, y, z), v(x + q * .16 + .2 * (hash(i, q, 7) - .5), y + h, z + .2 * (hash(i, q, 8) - .5)), .07, g); if (i % 5 == 0) box(x - .11, y + h - .05, z - .11, x + .11, y + h + .15, z + .11, i % 3 == 0 ? FLOWERW : i % 3 == 1 ? STRAWC : GOLD); }
      // stones that somebody set up, and a hawthorn
      for (int i = 0; i < 7; i++) { double a = .5 + i * .74, x = -26 + Math.cos(a) * 6, z = -12 + Math.sin(a) * 6; bar(v(x, -.4, z), v(x + .3 * hash(i, 1, 1), 2.6 + 1.4 * hash(i, 2, 1), z), v(1, 0, .4), 1.5, .9, HIDEG[i % 3]); }
      thorn(-13, 0, -25, 9, 5); thorn(27, 5, -20, 6, 9); thorn(-34, 5.6, -28, 7, 3); thorn(35, 5, -32, 5, 7);
   }

   void thorn(double x, double y, double z, double h, int seed) { blocksAt(x, y, z, 0); double[] a = v(0, -.5, 0); for (int i = 0; i < 5; i++) { double[] b = v(.7 * Math.sin(i * 1.3 + seed), h * .5 * (i + 1) / 5, .5 * Math.cos(i * 1.7 + seed)); limb(a, b, h * (.12 - i * .012), BARKC); a = b; } for (int i = 0; i < 6; i++) { double q = i * 2.4 + seed; double[] e = v(a[0] + Math.cos(q) * h * .34, h * (.6 + .24 * hash(i, seed, 1)), a[2] + Math.sin(q) * h * .34); limb(v(a[0] * .7, h * .36, a[2] * .7), e, h * .04, BARKC); for (int k = 0; k < 70; k++) { double u = hash(i, k, seed) * 2 - 1, g = hash(i, k, seed + 1) * 6.283, s = Math.sqrt(1 - u * u), r = h * .2 * (.7 + .4 * hash(i, k, seed + 2)), c = .4 + .5 * hash(i, k, seed + 3), px = e[0] + s * Math.cos(g) * r * 1.3, py = e[1] + u * r * .7, pz = e[2] + s * Math.sin(g) * r * 1.3; box(px - c / 2, py - c / 2, pz - c / 2, px + c / 2, py + c / 2, pz + c / 2, hash(i, k, 77) > .45 ? FLOWERW : LEAFC[k % 3]); } } blocksAt(0, 0, 0, 0); }

   /** The land it walks over: fields, woods, a river and mountains, as it all looks from fifty blocks up. */
   void country() {
      blocksAt(0, 0, 0, 0); Mat[] f = {MOSSG[0], MOSSG[2], STRAWC, LEAFC[1], MOSSG[1], HUSK};
      for (int i = -16; i < 16; i++) for (int j = 0; j < 22; j++) { double x = i * 14 + 5 * hash(j, 3, 3), z = 10 - j * 16; box(x, -47, z - 16, x + 14.2, -46 + .3 * hash(i, j, 2), z, f[(int) (hash(i, j, 4) * 6)]); box(x, -46.4, z - .8, x + 14, -44.9, z, LEAFC[2]); }
      for (int j = 0; j < 44; j++) { double z = 10 - j * 8, x = 26 * Math.sin(z * .021) + 22; box(x - 5, -46, z - 8.4, x + 5, -45.6, z, RIVERB); }
      for (int i = 0; i < 420; i++) { double x = (hash(i, 1, 31) - .5) * 380, z = 10 - 330 * hash(i, 2, 31), h = 4 + 4 * hash(i, 3, 31); if (Math.abs(x - 26 * Math.sin(z * .021) - 22) < 8) continue; box(x - h * .4, -45.6, z - h * .4, x + h * .4, -45.6 + h, z + h * .4, LEAFC[i % 3]); box(x - h * .28, -44.6, z - h * .5, x + h * .28, -45 + h, z + h * .5, LEAFC[(i + 1) % 3]); }
      for (int i = 0; i < 26; i++) { int s = i % 2 == 0 ? 1 : -1; double x = s * (110 + 100 * hash(i, 1, 41)), z = -40 - 290 * hash(i, 2, 41), h = 40 + 62 * hash(i, 3, 41), r = 20 + 22 * hash(i, 4, 41); for (int k = 0; k < 7; k++) { double t = k / 7.0, q = r * (1 - t * .86) * (.9 + .2 * hash(i, k, 42)); bar(v(x + 5 * hash(i, k, 43), -47 + h * t, z), v(x + 5 * hash(i, k, 43), -47 + h * (t + .16), z), v(1, 0, hash(i, k, 44) - .5), q * 2, q * 1.7, k < 3 ? LEAFC[k % 3] : k == 6 && h > 80 ? FLOWERW : HIDEG[k % 3]); } }
      heaven = d -> { double[] a = grade(d[1], 0xf4dcc0, 0xa8cfe0, 0x3f86c4, .5); double c = Math.max(0, cloud(d, 1.3, 21) - .42); return v(a[0] + c * 1.3, a[1] + c * 1.2, a[2] + c * 1.05); };
   }
   static final Mat RIVERB = mat(TILE, .05, .9, 0x6fb0c8, 0x62a4bd, 0x7cbcd2);

   void spur(double x, double y, double z, double lean, double turn) { blocksAt(x, y, z, turn); double[] a = v(0, -.6, 0), b = v(lean, 3.6, 0); taper(a, b, .5, .34, 3, IRONB); for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 2; i++) limb(v(lean * .3 * (i + 1), 1 + i * .9, 0), v(lean * .3 * (i + 1) + s * .7, 1.7 + i * .9, 0), .2, STEEL); ring(v(lean, 3.9, 0), v(0, 0, 1), .5, .18, .2, 9, IRONB, 0); for (int i = 0; i < 6; i++) { double g = i * 1.05; bar(v(Math.cos(g) * .7, .08, Math.sin(g) * .7), v(Math.cos(g) * 1.8, .02, Math.sin(g) * 1.8), v(0, 1, 0), .1, .34, MAW); } blocksAt(0, 0, 0, 0); }

   Object[] riding() { return new Object[] {"body", v(10, -12, 0), "head", v(8, -16, 0), "armR", v(-62, 0, -16), "foreR", v(-34, 0, 0), "handR", v(16, 0, 0), "goad", v(14, 0, 0), "armL", v(-34, 0, 30), "foreL", v(-52, 0, 0), "lash0", v(50, 0, 0), "lash1", v(-10, 14, 0), "lash2", v(-28, 20, 0), "lash3", v(-34, 20, 0), "lash4", v(-20, -24, 0), "lash5", v(16, -30, 0), "lash6", v(24, -20, 0), "lash7", v(20, 0, 0), "plume", v(-10, 0, 0)}; }

   interface GoB { void go(GateConceptB6 c); }

   public static void main(String[] args) throws Exception {
      File dir = new File(args[0]); dir.mkdirs();
      double scale = Double.parseDouble(args[1]); int spp = Integer.parseInt(args[2]);
      Map<String, GoB> all = new LinkedHashMap<>();
      all.put("b6-walking-hill", c -> { c.hill(); c.country();
         c.blocksAt(7, 16, -74, 42); c.fresh("jaw", v(5, 0, 0)); c.giantHead(); c.on = "root"; c.blocksAt(0, 0, 0, 0);
         c.taper(v(0, -2, -58), v(3, 8, -70), 24, 20, 3, HIDEG[0], MOSSG[1], HIDEG[1]);
         for (int s = -1; s <= 1; s += 2) c.chain(v(s * 2.6, 4.4, -28), v(s * 12, 11, -72), 1.5, .28, IRONB);
         c.at(.6, .4, -25.5, 4, 1.15); c.fresh(c.riding()); c.goad(); c.on = "root";
         c.spur(-9, 0, -20, -.8, 20); c.spur(10.5, 0, -17, .9, -10); c.chain(v(-9.8, 3.9, -20), v(-1.6, 5, -25), .9, .16, IRONB); c.chain(v(11.4, 3.9, -17), v(3, 5, -25), .9, .16, IRONB);
         c.at(7.4, 0, -21.5, -30, 1); c.fresh("top", v(-34, 0, 0), "low", v(16, 0, 0), "body", v(-14, 0, 12)); c.burr(); c.on = "root"; c.at(9.6, 0, -19.4, -40, 1); c.fresh("body", v(40, 0, 0)); c.burr(); c.on = "root"; c.at(5.6, 5.2, -19.5, -20, 1); c.fresh("wingR", v(0, 0, -24), "wingL", v(0, 0, 24), "hindR", v(0, 0, 10), "hindL", v(0, 0, -10)); c.gadfly(); c.on = "root";
         c.at(-6.6, 0, -23, 30, 1); c.fresh("armR", v(-130, 0, -20), "foreR", v(-30, 0, 0), "armL", v(-30, 0, 30), "legR", v(20, 0, 0), "legL", v(-20, 0, 0)); c.hobbler(); c.on = "root";
         c.hunterAt(-3.4, 0, -17.4, -24); c.sun(260, 120, -60, 0xffdca8, 2.6); c.eye = v(-7.5, 8.6, -8.5); c.look = v(2.2, 4.6, -32); c.fov = 80; c.ambient = v(.46, .54, .62); c.fog = v(.80, .80, .78); c.fogDepth = 520; c.exposure = .85; });
      GoB lit = c -> { c.blocksAt(0, 0, 0, 0); for (int x = -12; x < 12; x++) for (int z = -9; z < 9; z++) c.set(x, -1, z, GRASS); c.sun(-60, 90, 80, 0xffe8c8, 1.7); c.ambient = v(.42, .44, .5); c.exposure = .95; c.sky = v(.3, .42, .5); };
      all.put("lord", c -> { lit.go(c); c.at(1.5, 0, 0, 12, 1); c.fresh(c.riding()); c.goad(); c.on = "root"; c.at(-7, 0, -2, 160, 1); c.fresh(c.riding()); c.goad(); c.on = "root"; c.eye = v(-2.6, 4, 14); c.look = v(-2.4, 3, 0); c.fov = 56; });
      all.put("crowd", c -> { lit.go(c); c.at(-6, 0, 0, 20, 1); c.fresh("top", v(-40, 0, 0)); c.burr(); c.on = "root"; c.at(-3.6, .6, 0, 30, 1); c.fresh("wingR", v(0, 0, -20), "wingL", v(0, 0, 20)); c.gadfly(); c.on = "root"; c.at(0, 0, 0, 20, 1); c.fresh("armL", v(-30, 0, 20)); c.hobbler(); c.on = "root"; c.at(5, 0, 0, -14, 1); c.fresh("armR", v(-20, 0, -14), "armL", v(-50, 0, 20)); c.farrier(); c.on = "root"; c.eye = v(-.4, 2.8, 10.6); c.look = v(-.4, 1.8, 0); c.fov = 58; });
      all.put("face", c -> { c.sun(60, 90, 80, 0xffe8c8, 1.7); c.ambient = v(.42, .46, .5); c.exposure = .95; c.sky = v(.4, .55, .68); c.blocksAt(0, 0, 0, 25); c.fresh(); c.giantHead(); c.bone("hand", "root", v(28, -6, 0)); c.on = "root"; c.blocksAt(26, -8, 6, 0); c.giantHand("hand", 1); c.on = "root"; c.eye = v(6, 4, 58); c.look = v(7, 0, 0); c.fov = 52; });
      for (Map.Entry<String, GoB> e : all.entrySet()) {
         if (args.length > 3 ? !Arrays.asList(args).subList(3, args.length).contains(e.getKey()) : !e.getKey().startsWith("b6")) continue;
         GateConceptB6 c = new GateConceptB6(); e.getValue().go(c);
         c.render(new File(dir, e.getKey() + ".png"), (int) (1600 * scale), (int) (1000 * scale), spp);
      }
   }
}
