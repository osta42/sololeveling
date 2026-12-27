import java.io.File;
import java.util.*;

/**
 * Concept art for gate b4, Thornkeep (docs/gates/b4-thornkeep.md). The bodies are those of the game (GateB4Bodies.java).
 * javac -d TMP tools/BossConcept.java tools/GateConcept.java tools/GateConceptB4.java
 * java -cp TMP GateConceptB4 docs/shots/gates/worlds SCALE SAMPLES [b4-thornkeep | crowd]
 */
public class GateConceptB4 extends GateConcept {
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

   static final Mat
      PLATE = mat(METAL, 0, .7, 0x8f969c, 0x7f868d, 0x9da4a9), PLATED = mat(METAL, 0, .4, 0x565c62, 0x4b5157, 0x62686e), RUSTY = mat(METAL, 0, .2, 0x7c5a40, 0x6e4f38, 0x8a664a), PEWTER = mat(METAL, 0, .8, 0xaeb4b2, 0x9fa5a3, 0xbcc2c0), PEWTERD = mat(METAL, 0, .5, 0x7c8280, 0x6f7573),
      SILVER = mat(METAL, 0, 1, 0xd6dce0, 0xc6ccd2, 0xe6ebee), BRASSY = mat(METAL, 0, .9, 0xc49a45, 0xb48a3a, 0xd4ab58), IRONB = mat(METAL, 0, .4, 0x33353a, 0x2b2d32, 0x3d4046), LINEN = mat(CLOTH, 0, .05, 0xe6dfcd, 0xd8d0bc, 0xf0eadb),
      ROSEC = mat(CLOTH, 0, .08, 0x8c4250, 0x7d3946, 0x9a4e5c), ROSED = mat(CLOTH, 0, .05, 0x552a36, 0x4a242f, 0x60323e), WOOL = mat(CLOTH, 0, .05, 0x3e4a5c, 0x364152, 0x485568), DARKV = mat(CLOTH, 0, 0, 0x100f12, 0x0c0b0e), HIDEB = mat(CLOTH, 0, .1, 0x54402e, 0x493727, 0x604a36),
      WAX = mat(CLOTH, .12, .5, 0xeee2c2, 0xe2d5b2, 0xf6ecd2), WAXD = mat(CLOTH, .05, .4, 0xcdbd94, 0xbfae84, 0xd9caa4), CANE = mat(PLANK, 0, .1, 0x5b6b34, 0x4f5e2c, 0x68783e), CANED = mat(PLANK, 0, .1, 0x5a3d2c, 0x4d3425, 0x684835), THORNM = mat(PLANK, 0, .2, 0xc6a37a, 0xb7946c, 0xd4b28a), OAKY = mat(PLANK, 0, .1, 0x7a5a38, 0x6c4f30, 0x886642),
      HIPM = mat(CLOTH, .1, .6, 0xc2382c, 0xae2f24, 0xd24838), PETALM = mat(CLOTH, .1, .05, 0xf8eef0, 0xf2dfe4, 0xfff8f8), PETALR = mat(CLOTH, .1, .05, 0xf2bccb, 0xe9a9bb, 0xf8cdd8), CROSTATA = mat(ROCK, 0, .1, 0xb98848, 0xa8793d, 0xc89856);
   static final Mat[] LEAFB = {mat(CLOTH, 0, .1, 0x44682f, 0x3a5a28, 0x4f7638), mat(CLOTH, 0, .1, 0x5c7f3a, 0x507132, 0x698d45), mat(CLOTH, 0, .1, 0x33533a, 0x2b4731, 0x3c5f44)}, MOSSB = {mat(CLOTH, 0, 0, 0x5b7a34, 0x4f6c2c, 0x68883e), mat(CLOTH, 0, 0, 0x48642c, 0x3e5826, 0x537234)};
   static final Mat FLAME = mat(GLOW, 2.4, 0, 0xffc25a), FLAMEC = mat(GLOW, 3, 0, 0xfff0c0), EMBER = mat(GLOW, 1.4, 0, 0xffa838);

   /** A limb of several pieces, thinner toward its end. */
   void taper(double[] a, double[] b, double wa, double wb, int n, Mat... m) {
      for (int i = 0; i < n; i++) {
         double t = i / (double)n, u = (i + 1.15) / n;
         limb(mix(a, b, t), mix(a, b, Math.min(1.02, u)), wa + (wb - wa) * (i + .5) / n, m[i % m.length]);
      }
   }

   /** A cane of briar through these points: thorns along it, a leaf here and there. */
   void cane(double w, int seed, double[]... p) {
      for (int i = 0; i + 1 < p.length; i++) {
         double k = w * (1 - .35 * i / p.length);
         limb(p[i], p[i + 1], k, (i + seed) % 3 == 0 ? CANED : CANE);
         double[] m = mix(p[i], p[i + 1], .3 + .4 * hash(i, seed, 1)), d = sub(p[i + 1], p[i]);
         double g = hash(i, seed, 2) * 6.28, l = w * 1.9;
         double[] o = v(Math.cos(g) * l, l * .5, Math.sin(g) * l);
         limb(m, v(m[0] + o[0], m[1] + o[1], m[2] + o[2]), w * .34, THORNM);
         if (hash(i, seed, 3) > .45) {
            double[] q = p[i + 1];
            bar(q, v(q[0] - o[2] * 1.5, q[1] + l * .6, q[2] + o[0] * 1.5), v(d[2], .3, -d[0] + .01), w * 2.1, w * .3, LEAFB[(i + seed) % 3]);
         }
      }
   }

   void flameAt(double x, double y, double z, double s) {
      limb(v(x, y, z), v(x, y + s * 1.5, z), s, FLAME);
      limb(v(x, y + s * 1.2, z), v(x + s * .15, y + s * 2.8, z), s * .55, FLAME);
      limb(v(x, y + s * .1, z), v(x, y + s * 1.3, z), s * .6, FLAMEC);
   }

   // ================================================================ the Trencherman: a knight who never got up from table
   void trencherman(boolean armed) {
      bone("hips", "root", v(0, 15, 0));
      taper(v(0, 13.4, 0), v(0, 18, 0), 8, 8.6, 2, PLATED, PLATE);
      ring(v(0, 16.6, 0), v(0, 1, 0), 5.2, 1.1, 1.8, 10, HIDEB, 0);
      for (int s = -1; s <= 1; s += 2) {
         String k = s < 0 ? "R" : "L";
         bar(v(s * 2.6, 16, 4), v(s * 3.4, 9.4, 5.4), v(1, 0, 0), 4.4, 1, PLATE);
         bar(v(s * 4.6, 16, 0), v(s * 6, 10, .2), v(0, 0, 1), 5.4, 1, PLATED);
         bone("leg" + k, "hips", v(s * 2.8, 14.4, 0));
         taper(v(s * 2.8, 14.6, 0), v(s * 3, 8.2, 0), 4.6, 4, 2, PLATED, PLATE);
         bone("shin" + k, "leg" + k, v(s * 3, 8, 0));
         disc(v(s * 3, 8, 2), v(0, .2, 1), 1.9, 1.2, 5, PLATE);
         taper(v(s * 3, 8, 0), v(s * 3, 2.2, -.2), 3.8, 3.4, 2, PLATE, PLATED);
         bar(v(s * 3, 1.1, -2), v(s * 3.2, .9, 4.6), v(1, 0, 0), 3.4, 2, PLATED);
         limb(v(s * 3.2, .8, 4), v(s * 3.4, .7, 6.6), 1.5, PLATE);
      }
      // the tabard: rose, and the moths have been at it
      for (int f = -1; f <= 1; f += 2) {
         bone(f > 0 ? "apron" : "train", "hips", v(0, 17, f * 4.6));
         for (int i = -1; i <= 1; i++) {
            double l = 10.5 - 2.4 * hash(i + 2, f + 2, 4);
            bar(v(i * 2.5, 17.4, f * 4.8), v(i * 2.8, 17 - l, f * 6.2), v(1, 0, 0), 2.7, .6, i == 0 ? LINEN : ROSEC);
         }
      }
      bone("body", "hips", v(0, 18, 0));
      taper(v(0, 17.4, 0), v(0, 29, -.4), 8.4, 11.4, 3, PLATED, PLATE, PLATE);
      bar(v(0, 18, 4.2), v(0, 28.4, 5.6), v(1, 0, 0), 7, 1.4, PLATE);
      bar(v(-2.7, 18, 5.2), v(-2.7, 28, 6.4), v(1, 0, 0), 2.5, .6, ROSEC);
      bar(v(0, 18, 5.3), v(0, 28, 6.5), v(1, 0, 0), 2.9, .6, LINEN);
      bar(v(2.7, 18, 5.2), v(2.7, 28, 6.4), v(1, 0, 0), 2.5, .6, ROSEC);
      bar(v(0, 18, -4.6), v(0, 28.6, -6), v(1, 0, 0), 7.4, 1.1, ROSED);
      // what sits in the armour now
      cane(1.1, 3, v(-3, 19, 6), v(-5.8, 22, 4.6), v(-5.6, 26, 3), v(-2.4, 28.8, 5.4), v(1.6, 30.4, 5.2));
      cane(.9, 7, v(4, 20, -5), v(6.4, 24, -3), v(5.6, 28, 2.6), v(3, 30, 5));
      // his napkin is still tucked in
      bone("napkin", "body", v(0, 29.4, 4.4));
      bar(v(0, 30, 4.2), v(0, 25.6, 7.6), v(1, 0, 0), 5, .5, LINEN);
      bar(v(0, 25.8, 7.5), v(.4, 22.6, 7.9), v(1, 0, 0), 3.4, .45, LINEN);
      bone("head", "body", v(0, 30, 0));
      taper(v(0, 28.6, 0), v(0, 31.6, 0), 5, 5.6, 2, PLATED);
      box(-3.4, 31.2, -3.8, 3.4, 37, 3, DARKV);
      disc(v(0, 37.4, -.4), v(0, 1, 0), 3.7, 1.8, 6, PLATE);
      disc(v(0, 38.7, -.5), v(0, 1, 0), 2.3, 1.1, 5, PLATED);
      for (int s = -1; s <= 1; s += 2) {
         bar(v(s * 3.6, 31, -.2), v(s * 3.8, 37.2, -.4), v(0, 0, 1), 6.6, 1, PLATE);
         box(s * 1.6 - .7, 34.5, 2.7, s * 1.6 + .7, 35.1, 3.3, EMBER);
         disc(v(s * 4.3, 34.8, 0), v(1, 0, 0), 1.2, .8, 5, BRASSY);
      }
      bar(v(0, 31, -4), v(0, 37.2, -4.2), v(1, 0, 0), 7, 1, PLATE);
      bone("visor", "head", v(0, 35, 0));
      bar(v(0, 36.2, 3.6), v(0, 37.6, 2.8), v(1, 0, 0), 7, 1, PLATE);
      for (int i = 0; i < 5; i++) {
         double x = -2.8 + i * 1.4;
         limb(v(x, 31.2, 3.6 - Math.abs(x) * .12), v(x * .9, 34.2, 4.6 - Math.abs(x) * .3), .9, i % 2 == 0 ? PLATE : PLATED);
      }
      bar(v(-3.3, 31.6, 3.6), v(3.3, 31.6, 3.6), v(0, 1, 0), 1.3, .9, PLATED);
      bone("crest", "head", v(0, 39, 0));
      for (int i = 0; i < 4; i++) {
         double[] a = v(0, 38.6, 1 - i * 1.5), b = v((i % 2 - .5) * 1.6, 42.6 - i * .8, .4 - i * 2.4);
         bar(a, b, v(1, 0, .3), 1.8, .5, LEAFB[i % 3]);
      }
      box(-.8, 39, .4, .8, 40.6, 2, HIPM);
      for (int s = -1; s <= 1; s += 2) {
         String k = s < 0 ? "R" : "L";
         bone("arm" + k, "body", v(s * 6.6, 27.6, 0));
         disc(v(s * 7, 28, 0), v(s, .5, 0), 3.4, 2.2, 6, PLATE);
         disc(v(s * 7.6, 26.4, 0), v(s, .3, 0), 2.9, 1.6, 6, PLATED);
         taper(v(s * 7, 27.6, 0), v(s * 7.8, 20.4, 0), 3.6, 3.2, 2, PLATED, PLATE);
         bone("fore" + k, "arm" + k, v(s * 7.8, 20.4, 0));
         disc(v(s * 8.4, 20.4, 0), v(1, 0, 0), 1.9, 1.4, 5, PLATE);
         taper(v(s * 7.8, 20.6, 0), v(s * 7.8, 13.6, .2), 3, 3.4, 2, PLATE, PLATED);
         box(s * 7.8 - 1.6, 10.8, -1.5, s * 7.8 + 1.6, 14, 1.7, PLATED);
         for (int i = 0; i < 3; i++) {
            limb(v(s * 7.8 - 1.1 + i * 1.1, 11.2, 1.4), v(s * 7.8 - 1.1 + i * 1.1, 10.4, 3), .8, PLATE);
         }
      }
      if (armed) {
         bone("sword", "foreR", v(-7.8, 12, 1));
         limb(v(-7.8, 12, -3.6), v(-7.8, 12, 4), 1.2, HIDEB);
         disc(v(-7.8, 12, -4.2), v(0, 0, 1), 1.2, 1, 5, BRASSY);
         limb(v(-11.6, 12, 4.2), v(-4, 12, 4.2), 1.3, BRASSY);
         bar(v(-7.8, 12, 4.4), v(-7.8, 12, 23), v(0, 1, 0), 2.6, .7, PLATE);
         bar(v(-7.8, 12, 22.6), v(-7.8, 11.6, 28.4), v(0, 1, 0), 1.7, .6, PLATE);
         bar(v(-7.8, 12, 5), v(-7.8, 12, 20), v(0, 1, 0), .8, 1, RUSTY);
         cane(.7, 5, v(-8.6, 13, 5), v(-6.8, 11, 9), v(-8.8, 11.4, 13), v(-7, 13.2, 16));
         // his shield is a platter as wide as he is, with what was on it
         bone("platter", "foreL", v(8.4, 14, 1.4));
         disc(v(10, 14.4, 1.4), v(1, 0, 0), 7.2, .9, 9, PEWTER);
         ring(v(10.4, 14.4, 1.4), v(1, 0, 0), 7.4, 1.5, 1, 16, PEWTER, 0);
         ring(v(10.7, 14.4, 1.4), v(1, 0, 0), 5, .5, .5, 14, PEWTERD, 0);
         for (int i = 0; i < 5; i++) {
            double a = i * 1.3 + .4;
            limb(v(10.6, 14.4 + Math.cos(a) * 2.6, 1.4 + Math.sin(a) * 2.8), v(11.6, 14.4 + Math.cos(a) * 1.9, 1.4 + Math.sin(a) * 2.1), 1.9, i % 2 == 0 ? CROSTATA : MOSSB[0]);
         }
         limb(v(8.2, 14.4, -2), v(8.2, 14.4, 4.8), 1, HIDEB);
      }
      bone("root", "", null);
   }

   /** Where he sat: it goes over as he gets up. */
   void stool() {
      bone("stool", "root", v(0, 0, -4.5));
      disc(v(0, 8.4, -1.5), v(0, 1, 0), 5, 1.4, 8, OAKY);
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * 2 * i / 3 + .5;
         taper(v(Math.cos(a) * 3, 8, Math.sin(a) * 3 - 1.5), v(Math.cos(a) * 4.8, 0, Math.sin(a) * 4.8 - 1.5), 1.5, 1.1, 2, OAKY);
      }
      bone("root", "", null);
   }

   // ================================================================ the Pricket: a candlestick that learned to walk
   void pricket() {
      bone("body", "root", v(0, 8, 0));
      // three iron feet, that end in thorns
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * 2 * i / 3 + Math.PI / 2, c = Math.cos(a), s = Math.sin(a);
         bone("leg" + i, "body", v(c * 1.4, 7.4, s * 1.4));
         limb(v(c, 7.4, s), v(c * 5, 9.4, s * 5), 1.5, IRONB);
         limb(v(c * 5, 9.4, s * 5), v(c * 7.2, 4.6, s * 7.2), 1.3, IRONB);
         limb(v(c * 7.2, 4.6, s * 7.2), v(c * 6, 0, s * 6), .9, IRONB);
         ring(v(c * 5.2, 8, s * 5.2), v(-s, 0, c), 1.5, .6, .7, 7, IRONB, .8);
      }
      disc(v(0, 7.4, 0), v(0, 1, 0), 2.6, 1.6, 6, BRASSY);
      taper(v(0, 7, 0), v(0, 13, 0), 2, 1.5, 2, IRONB);
      disc(v(0, 10.4, 0), v(0, 1, 0), 2, 1.2, 6, BRASSY);
      cane(.7, 2, v(1, 6, 2), v(2.2, 9, 0), v(0, 11, -2), v(-2, 13, 0), v(0, 14, 2.4));
      disc(v(0, 13.4, 0), v(0, 1, 0), 4.6, .8, 8, BRASSY);
      ring(v(0, 14, 0), v(0, 1, 0), 4.8, .7, 1, 12, BRASSY, 0);
      // the candle, and what ran down it has made a face
      bone("head", "body", v(0, 14, 0));
      taper(v(0, 13.8, 0), v(0, 24, 0), 6, 5, 3, WAX, WAX, WAXD);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9 + .3, c = Math.cos(a), s = Math.sin(a), h = 14.4 + 6 * hash(i, 1, 6);
         taper(v(c * 2.5, 24, s * 2.5), v(c * 3.1, h, s * 3.1), 1.2, 1.7, 2, i % 3 == 0 ? WAXD : WAX);
      }
      for (int s = -1; s <= 1; s += 2) {
         bar(v(s * .5, 21.4, 2.9), v(s * 2.3, 20.7, 2.6), v(0, 1, 0), 1, 1, WAXD);
         box(s * 1.35 - .65, 19, 2.3, s * 1.35 + .65, 20.3, 2.9, DARKV);
         box(s * 1.35 - .25, 19.2, 2.7, s * 1.35 + .25, 19.8, 3.1, EMBER);
      }
      bar(v(-1.5, 16.8, 2.9), v(1.5, 16.8, 2.9), v(0, 1, 0), 1, .6, DARKV);
      limb(v(0, 18.8, 3), v(0, 17.8, 3.5), 1, WAX);
      limb(v(0, 24, 0), v(.3, 25.6, 0), .45, DARKV);
      bone("flame", "head", v(0, 25, 0));
      flameAt(0, 25, 0, 1.9);
      for (int s = -1; s <= 1; s += 2) {
         String k = s < 0 ? "R" : "L";
         bone("arm" + k, "body", v(s * 3.6, 13.6, 0));
         limb(v(s * 3.4, 13.6, 0), v(s * 7.4, 12.4, 0), 1.1, BRASSY);
         limb(v(s * 7.4, 12.4, 0), v(s * 8.8, 15.6, 0), 1, BRASSY);
         disc(v(s * 8.8, 15.8, 0), v(0, 1, 0), 1.8, .6, 6, BRASSY);
         taper(v(s * 8.8, 16, 0), v(s * 8.8, 20, 0), 2, 1.7, 2, WAX, WAXD);
         bone("fire" + k, "arm" + k, v(s * 8.8, 20, 0));
         flameAt(s * 8.8, 20, 0, 1.1);
      }
      bone("root", "", null);
   }

   // ================================================================ the Rambler: a knot of cane on five stems
   void rambler() {
      bone("body", "root", v(0, 11, 0));
      for (int i = 0; i < 7; i++) {
         double a = i * .9, b = i * 1.7;
         double[] n = v(Math.sin(a) * Math.cos(b), Math.cos(a), Math.sin(a) * Math.sin(b));
         ring(v(Math.sin(b) * .7, 11 + Math.cos(b) * .6, 0), n, 4.4 + .8 * hash(i, 1, 7), 1.3, 1.3, 10, i % 3 == 0 ? CANED : CANE, 0);
      }
      box(-2.6, 8.6, -2.6, 2.6, 13.4, 2.6, DARKV);
      for (int i = 0; i < 22; i++) {
         double y = 1 - 2 * (i + .5) / 22, a = i * 2.39996, r = Math.sqrt(1 - y * y);
         double[] p = v(Math.cos(a) * r * 5, 11 + y * 5, Math.sin(a) * r * 5), q = v(Math.cos(a) * r * 7.8, 11.4 + y * 7.4, Math.sin(a) * r * 7.8);
         if (i % 2 == 0) {
            limb(p, q, .6, THORNM);
         } else {
            bar(p, q, v(-Math.sin(a), .2, Math.cos(a)), 2.6, .4, LEAFB[i % 3]);
         }
      }
      // two hips for eyes, and between them what it bites with
      bone("jaw", "body", v(0, 9.6, 3));
      for (int i = 0; i < 6; i++) {
         double x = -2.5 + i;
         limb(v(x, 8.4, 5), v(x * .8, 10.4, 6.6), .55, THORNM);
      }
      limb(v(-3, 8.2, 4.8), v(3, 8.2, 4.8), 1.3, CANED);
      bone("body", "root", null);
      for (int s = -1; s <= 1; s += 2) {
         disc(v(s * 2.4, 13.2, 5.6), v(s * .3, .2, 1), 1.35, 1.6, 5, HIPM);
         box(s * 2.4 - .4, 13, 6.3, s * 2.4 + .4, 13.8, 6.9, EMBER);
         limb(v(s * 2.4, 14.4, 5.4), v(s * 3.2, 15.8, 5.6), .5, CANED);
      }
      for (int i = 0; i < 5; i++) {
         double a = Math.PI * 2 * (i + .5) / 5 + Math.PI / 2, c = Math.cos(a), s = Math.sin(a);
         double[] p = v(c * 4, 11, s * 4), q = v(c * 10.4, 15.4 + (i % 2), s * 10.4), e = v(c * 14.6, 0, s * 14.6);
         bone("leg" + i, "body", p);
         cane(1.7, i, p, mix(p, v(q[0], q[1] + 1.4, q[2]), .55), q);
         bone("shin" + i, "leg" + i, q);
         cane(1.5, i + 9, q, mix(q, v(e[0] + c * 1.6, e[1], e[2] + s * 1.6), .5), e);
      }
      // the long one, carried rolled over its back
      String on = "body";
      for (int i = 0; i < 4; i++) {
         bone("whip" + i, on, v(0, 15, 2 + i * 5.5));
         cane(1.5 - i * .2, 20 + i, v(0, 15, 2 + i * 5.5), v(i % 2 == 0 ? .5 : -.5, 15.3, 4.8 + i * 5.5), v(0, 15, 7.8 + i * 5.5));
         on = "whip" + i;
      }
      for (int s = -1; s <= 1; s++) {
         limb(v(0, 15, 23.6), v(s * 1.8, 14.4 - Math.abs(s), 26.4), .7, THORNM);
      }
      bone("root", "", null);
   }

   // ================================================================ the Seneschal: he said the feast should go on
   void seneschal() {
      bone("hips", "root", v(0, 24, 0));
      taper(v(0, 22, 0), v(0, 29, 0), 12, 11, 2, ROSED, ROSEC);
      // a gown to the ground, and the briars that hold its hem
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * (i + .5) / 12, c = Math.cos(a), s = Math.sin(a), out = 11 + 1.6 * hash(i, 4, 8);
         bone("skirt" + i, "hips", v(c * 6, 27, s * 5.4));
         bar(v(c * 5.8, 28, s * 5.2), v(c * 8.6, 14, s * 8), v(-s, 0, c), 4.4, 1.1, i % 2 == 0 ? ROSEC : ROSED);
         bar(v(c * 8.5, 14.6, s * 7.9), v(c * out, 1.6, s * out), v(-s, 0, c), 5.9, 1, i % 2 == 0 ? ROSEC : ROSED);
         bar(v(c * out, 2.6, s * out), v(c * (out + .4), .6, s * (out + .4)), v(-s, 0, c), 6.1, 1.4, i % 3 == 0 ? MOSSB[1] : LINEN);
         if (i % 3 == 1) {
            cane(1, i, v(c * 13, 0, s * 13), v(c * 11.6 - s * 2, 6, s * 11.6 + c * 2), v(c * 9.6 + s * 2, 12, s * 9.6 - c * 2), v(c * 7.6, 18, s * 7.4));
         }
      }
      bone("body", "hips", v(0, 28, 0));
      ring(v(0, 28.6, 0), v(0, 1, 0), 6.4, 1.4, 2.4, 12, HIDEB, 0);
      disc(v(0, 28.6, 6.8), v(0, 0, 1), 1.9, 1, 6, BRASSY);
      taper(v(0, 28, 0), v(0, 48, -1.4), 11, 14, 4, ROSEC, ROSEC, ROSED, ROSEC);
      bar(v(0, 29, 5.4), v(0, 47, 5.8), v(1, 0, 0), 3.6, 1, LINEN);
      for (int i = 0; i < 5; i++) {
         disc(v(0, 31 + i * 3.4, 6.3), v(0, 0, 1), .7, .6, 4, BRASSY);
      }
      // fur, moss by now, and his chain of office with the keys to everything
      for (int s = -1; s <= 1; s += 2) {
         taper(v(s * 1.6, 30, 6.2), v(s * 6.6, 48.6, 4), 3, 4, 4, MOSSB[0], MOSSB[1]);
         taper(v(s * 6.4, 48.8, 4), v(s * 3, 50, -6), 4, 4, 2, MOSSB[1], MOSSB[0]);
      }
      for (int i = 0; i <= 8; i++) {
         double a = Math.PI * i / 8, x = Math.cos(a) * 6.8, y = 46 - Math.sin(a) * 8.6;
         ring(v(x, y, 7.6 - Math.abs(x) * .22), v(0, .2, 1), 1.2, .5, .6, 6, BRASSY, 0);
      }
      bone("keys", "body", v(0, 37, 8));
      ring(v(0, 35.6, 8), v(0, 0, 1), 1.9, .5, .6, 9, IRONB, 0);
      for (int i = -1; i <= 1; i++) {
         limb(v(i, 34, 8), v(i * 2.2, 28.8 - Math.abs(i), 8.2), .7, i == 0 ? BRASSY : IRONB);
         box(i * 2.2 - .1, 28.8 - Math.abs(i), 7.9, i * 2.2 + 1.5, 30.2 - Math.abs(i), 8.5, i == 0 ? BRASSY : IRONB);
      }
      // his head: wax has run over the face until there was none
      bone("head", "body", v(0, 49, 0));
      taper(v(0, 47, -.6), v(0, 51.6, .4), 5, 4.6, 2, WAXD);
      taper(v(0, 51, .2), v(0, 60, 0), 6.6, 7.4, 3, WAXD, WAX, WAX);
      for (int s = -1; s <= 1; s += 2) {
         box(s * 1.8 - .9, 55.6, 3, s * 1.8 + .9, 56.8, 3.9, DARKV);
         box(s * 1.8 - .4, 55.8, 3.6, s * 1.8 + .4, 56.4, 4.2, EMBER);
         bar(v(s * .6, 58, 4), v(s * 3.4, 57, 3.4), v(0, 1, 0), 1.2, 1.1, WAXD);
      }
      limb(v(0, 57.4, 3.8), v(0, 54, 5.2), 1.3, WAX);
      for (int i = 0; i < 11; i++) {
         double x = -3.6 + i * .72, l = 5 + 5 * hash(i, 2, 9) + 2 * Math.cos(x * .5);
         taper(v(x, 53.6, 3.4 - Math.abs(x) * .2), v(x * .8, 53 - l, 5.4 - Math.abs(x) * .3), 1.3, .7, 2, i % 3 == 0 ? WAXD : WAX);
      }
      // his hat has become a candlestick, and all seven are lit
      disc(v(0, 60.4, 0), v(0, 1, 0), 6.4, 1.4, 9, ROSED);
      ring(v(0, 61.4, 0), v(0, 1, 0), 5, 1, 1.6, 12, BRASSY, 0);
      for (int i = 0; i < 7; i++) {
         double x = (i - 3) * 4.3, y = 66 - Math.abs(i - 3) * .9, e = i == 3 ? 69 : y;
         if (i != 3) {
            double[] a = v(0, 62, -.6), b = v(x * .55, 60.6 - Math.abs(i - 3) * .7, -.6), c = v(x, e - 3.6, -.6);
            limb(a, b, 1.1, BRASSY);
            limb(b, c, 1, BRASSY);
            limb(c, v(x, e, -.6), 1, BRASSY);
         } else {
            limb(v(0, 61, -.6), v(0, e, -.6), 1.5, BRASSY);
         }
         disc(v(x, e, -.6), v(0, 1, 0), 1.9, .7, 6, BRASSY);
         taper(v(x, e, -.6), v(x, e + 5, -.6), 2.3, 1.9, 2, WAX, WAXD);
         limb(v(x + 1, e, .2), v(x + 1.1, e - 2.6, .3), .8, WAX);
         bone("flame" + i, "head", v(x, e + 5.4, -.6));
         flameAt(x, e + 5.4, -.6, 1.3);
         bone("head", "body", null);
      }
      for (int s = -1; s <= 1; s += 2) {
         String k = s < 0 ? "R" : "L";
         bone("arm" + k, "body", v(s * 8, 46, -.6));
         disc(v(s * 8.4, 46.4, -.6), v(s, .4, 0), 4.4, 3, 7, ROSEC);
         taper(v(s * 8.6, 46, -.6), v(s * 10.4, 33.6, -.6), 5.4, 5, 3, ROSEC, ROSED);
         bone("fore" + k, "arm" + k, v(s * 10.4, 33.6, -.6));
         // sleeves one could hide a goose in
         taper(v(s * 10.4, 34.4, -.6), v(s * 10.4, 25, -.6), 5.4, 7.2, 3, ROSEC);
         ring(v(s * 10.4, 24.6, -.6), v(0, 1, 0), 3.7, 1, 1.8, 10, MOSSB[1], 0);
         bar(v(s * 10.4, 25.4, -3.4), v(s * 10.4, 17.6, -5), v(1, 0, 0), 5.6, 1, ROSED);
         taper(v(s * 10.4, 26, -.4), v(s * 10.4, 20, 0), 2.6, 2.4, 2, WAXD, WAX);
         box(s * 10.4 - 1.7, 16.6, -1.4, s * 10.4 + 1.7, 20.4, 1.6, WAX);
         for (int i = 0; i < 4; i++) {
            limb(v(s * 10.4 - 1.4 + i * .95, 17, 1.2), v(s * 10.4 - 1.4 + i * .95, 15.4, 3.2), .7, WAXD);
         }
      }
      // the carving knife: as long as a man
      bone("knife", "foreR", v(-10.4, 18, 1));
      limb(v(-10.4, 18, -7), v(-10.4, 18, 5), 2, OAKY);
      for (int i = 0; i < 3; i++) {
         disc(v(-10.4, 18, -5 + i * 4), v(1, 0, 0), .6, 2.4, 4, BRASSY);
      }
      disc(v(-10.4, 18, 5.6), v(0, 0, 1), 2, 1.4, 6, BRASSY);
      double[][] e = {v(-10.4, 18.4, 6), v(-10.4, 18.8, 20), v(-10.4, 18.6, 34), v(-10.4, 17.4, 44), v(-10.4, 15.6, 51)};
      double[] w = {4.4, 5, 4.6, 3.4, 1.4};
      for (int i = 0; i + 1 < e.length; i++) {
         bar(e[i], e[i + 1], v(0, 1, 0), (w[i] + w[i + 1]) / 2, .8, SILVER);
         bar(v(e[i][0], e[i][1] + w[i] * .5, e[i][2]), v(e[i + 1][0], e[i + 1][1] + w[i + 1] * .5, e[i + 1][2]), v(0, 1, 0), .9, 1.3, PEWTERD);
      }
      // and the cover of the great dish
      bone("cover", "foreL", v(10.4, 17, 2));
      double[][] d = {{9.6, 0}, {9.2, 2.6}, {7.6, 5.6}, {4.6, 7.9}, {1, 8.8}};
      for (int i = 0; i + 1 < d.length; i++) {
         for (int n = 0; n < 12; n++) {
            double a = Math.PI * 2 * n / 12, c = Math.cos(a), s = Math.sin(a), r = Math.max(d[i][0], d[i + 1][0]);
            bar(v(10.4 + c * d[i][0], 17 + s * d[i][0], 12 - d[i][1]), v(10.4 + c * d[i + 1][0], 17 + s * d[i + 1][0], 12 - d[i + 1][1]), v(-s, c, 0), Math.PI * 2 * r / 12 * 1.04, .8, n % 4 == 0 ? PEWTER : SILVER);
         }
      }
      ring(v(10.4, 17, 12), v(0, 0, 1), 9.8, 1.2, 1.2, 18, SILVER, 0);
      ring(v(10.4, 17, 9.4), v(0, 0, 1), 9.4, .6, .5, 16, BRASSY, 0);
      ring(v(10.4, 17, 1.6), v(1, 0, 0), 1.7, .8, .9, 8, BRASSY, 0);
      bone("root", "", null);
   }

   // ================================================================ the castle, for the picture
   static final Mat WALLA = mat(ROCK, 0, .05, 0x6d6f74, 0x62646a, 0x787a80, 0x585b60), WALLB = mat(ROCK, 0, .05, 0x5b6a4c, 0x515f43, 0x657556), SLATE = mat(ROCK, 0, .15, 0x39424f, 0x323a46, 0x424c5a), LIT = mat(GLOW, 2.6, 0, 0xffb950), DIM = mat(GLOW, .8, 0, 0xc98a3c), PATHY = mat(ROCK, 0, 0, 0x6a6458, 0x5e594e, 0x767064), GRASSD = mat(CLOTH, 0, 0, 0x3f5a34, 0x37502d, 0x48653c), WOODD = mat(PLANK, 0, .05, 0x4a3524, 0x3f2d1e, 0x563f2c);

   void wall(int x0, int x1, int y0, int y1, int z0, int z1) {
      for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) if (x == x0 || x == x1 || z == z0 || z == z1 || y == y1) set(x, y, z, blob(x + z + 400, y * 2 + 60, 5) > .62 ? WALLB : WALLA);
      for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) if ((x == x0 || x == x1 || z == z0 || z == z1) && ((x + z) & 1) == 0) set(x, y1 + 1, z, WALLA);
   }

   void tower(int cx, int cz, int r, int high, int cone) {
      for (int x = -r - 1; x <= r + 1; x++) for (int z = -r - 1; z <= r + 1; z++) { double d = Math.hypot(x, z); for (int y = 0; y < high; y++) if (d < r + .4 && d > r - 1.2) set(cx + x, y, cz + z, blob(x + cx + z + 400, y * 2 + 60, 7) > .62 ? WALLB : WALLA); if (d < r + 1.3 && d > r - .8) set(cx + x, high, cz + z, WALLA); for (int y = 0; y < cone; y++) if (d < (r + 1.4) * (1 - y / (double) cone)) set(cx + x, high + 1 + y, cz + z, SLATE); }
   }

   /** One of the great briars: as thick as a cart, through these points. */
   void briar(double w, int seed, double[]... p) {
      blocksAt(0, 0, 0, 0);
      List<double[]> q = new ArrayList<>();
      for (int i = 0; i + 1 < p.length; i++) { double[] a = p[Math.max(0, i - 1)], b = p[i], c = p[i + 1], d = p[Math.min(p.length - 1, i + 2)]; for (int k = 0; k < 6; k++) { double t = k / 6.0; double[] o = new double[3]; for (int j = 0; j < 3; j++) o[j] = .5 * (2 * b[j] + (c[j] - a[j]) * t + (2 * a[j] - 5 * b[j] + 4 * c[j] - d[j]) * t * t + (3 * b[j] - a[j] - 3 * c[j] + d[j]) * t * t * t); q.add(o); } }
      for (int i = 0; i + 1 < q.size(); i++) {
         double k = w * (1 - .55 * i / q.size()); limb(q.get(i), q.get(i + 1), k, i % 3 == 0 ? CANED : CANE);
         for (int n = 0; n < 2; n++) { double g = hash(i, seed, n) * 6.28; double[] m = q.get(i); double[] tip = v(m[0] + Math.cos(g) * k * 1.05, m[1] + k * .75, m[2] + Math.sin(g) * k * 1.05); taper(m, tip, k * .24, k * .05, 4, THORNM); }
         for (int n = 0; n < 5; n++) { double g = hash(i, seed, n + 5) * 6.28, l = k * .8 + .9 * hash(i, seed, n + 11); double[] m = q.get(i); bar(m, v(m[0] + Math.cos(g) * l, m[1] + .5 * l, m[2] + Math.sin(g) * l), v(-Math.sin(g), .3, Math.cos(g)), .8, .1, LEAFB[n % 3]); }
      }
   }

   void castle() {
      for (int x = -60; x <= 60; x++) for (int z = -80; z <= 24; z++) set(x, -1, z, Math.abs(x) < 3 + hash(x, z, 1) ? PATHY : GRASSD);
      wall(-46, -9, 0, 9, -6, -3); wall(9, 46, 0, 9, -6, -3);
      tower(-9, -4, 4, 11, 8); tower(9, -4, 4, 11, 8); tower(-40, -4, 5, 14, 10); tower(40, -4, 5, 14, 10);
      for (int x = -5; x <= 5; x++) for (int y = 0; y < 9; y++) for (int z = -7; z <= -3; z++) if (!(Math.abs(x) < 3 && y < 5 + (Math.abs(x) < 2 ? 1 : 0))) set(x, y, z, WALLA);
      for (int y = 3; y < 7; y++) for (int x = -2; x <= 2; x++) if (y > 4) set(x, y, -4, IRONB);
      // the hall, its windows lit
      wall(-30, 30, 0, 12, -44, -28); for (int k = 0; k < 9; k++) for (int x = -31; x <= 31; x++) for (int s = -1; s <= 1; s += 2) set(x, 12 + k, -36 + s * (9 - k), SLATE);
      for (int i = -3; i <= 3; i++) for (int y = 4; y < 10; y++) for (int k = 0; k < 2; k++) set(i * 8 + k, y, -28, LIT);
      // the keep
      wall(-12, 12, 0, 40, -84, -62); tower(-12, -62, 4, 45, 14); tower(12, -62, 4, 45, 14); tower(-12, -84, 4, 45, 14); tower(12, -84, 4, 45, 14);
      for (int k = 0; k < 14; k++) for (int x = -10 + k * 3 / 4; x <= 10 - k * 3 / 4; x++) for (int z = -82 + k * 3 / 4; z <= -64 - k * 3 / 4; z++) set(x, 41 + k, z, SLATE);
      for (int y : new int[] {14, 24, 33}) for (int s = -1; s <= 1; s++) for (int k = 0; k < 3; k++) set(s * 6, y + k, -62, y == 33 && s == 0 ? LIT : DIM);
      briar(5.4, 1, v(-34, -2, -50), v(-24, 9, -54), v(-10, 17, -56), v(8, 24, -57), v(19, 31, -68), v(8, 39, -90), v(-15, 42, -80), v(-14, 49, -58), v(2, 54, -57), v(12, 60, -66));
      briar(3.6, 5, v(30, -2, -52), v(22, 12, -54), v(6, 14, -56), v(-14, 21, -57), v(-20, 32, -68), v(-16, 44, -60), v(-22, 50, -52));
      briar(3, 9, v(-22, -2, 2), v(-20, 8, 0), v(-14, 15, 1), v(-7, 18, 1), v(-3, 14, 0), v(-6, 9, 1), v(-16, 11, 0), v(-30, 13, -2), v(-41, 20, 2));
      briar(2.6, 13, v(20, -2, 3), v(17, 8, 1), v(12, 16, 1), v(5, 13, 1), v(10, 7, 1), v(24, 11, 0), v(37, 17, 2), v(46, 10, 0));
      briar(1.9, 17, v(-60, -1, 6), v(-44, 6, 4), v(-30, 3, 3), v(-18, 1, 6), v(-9, 4, 5), v(-6, 0, 8)); briar(2, 21, v(60, -1, 8), v(42, 7, 5), v(28, 3, 5), v(14, 5, 6), v(8, 1, 9));
      for (int i = 0; i < 700; i++) { double x = (hash(i, 1, 6) - .5) * 60, z = 20 - 22 * hash(i, 2, 6), h = .3 + .6 * hash(i, 3, 6); if (Math.abs(x) < 3.4) continue; for (int q = 0; q < 3; q++) limb(v(x + q * .15, 0, z), v(x + q * .2, h, z + .1), .06, LEAFB[(i + q) % 3]); }
      heaven = d -> { double[] a = grade(d[1], 0xe09a80, 0x6a6a9c, 0x26305c, .5); double c = Math.max(0, cloud(d, 1.6, 21) - .5); return v(a[0] + c * .5, a[1] + c * .3, a[2] + c * .42); };
   }

   interface GoB { void go(GateConceptB4 c); }

   public static void main(String[] args) throws Exception {
      File dir = new File(args[0]); dir.mkdirs();
      double scale = Double.parseDouble(args[1]); int spp = Integer.parseInt(args[2]);
      Map<String, GoB> all = new LinkedHashMap<>();
      all.put("b4-thornkeep", c -> { c.castle();
         c.at(-4.6, 0, 9, 24, 1); c.fresh("armL", v(-60, 0, 10), "foreL", v(-40, 0, 0), "armR", v(-20, 0, -30), "foreR", v(-40, 0, 0), "legR", v(-14, 0, 0), "legL", v(14, 0, 0)); c.trencherman(true); c.on = "root";
         c.at(5, 0, 8.6, -20, 1); c.fresh(); c.rambler(); c.on = "root"; c.at(3.1, 0, 5.4, -10, 1); c.fresh(); c.pricket(); c.on = "root";
         c.light(5, 2, 7, 0xffb050, 18, .3); c.light(0, 4, -10, 0xffb050, 60, .5);
         c.hunterAt(.4, 0, 12.2, 176); c.sun(-320, 90, -60, 0xffa890, 1.5); c.eye = v(3.4, 7.2, 27); c.look = v(-.6, 17, -40); c.fov = 72; c.ambient = v(.36, .40, .58); c.fog = v(.42, .36, .46); c.fogDepth = 420; c.exposure = 1.05; });
      GoB lit = c -> { c.blocksAt(0, 0, 0, 0); for (int x = -12; x < 12; x++) for (int z = -9; z < 9; z++) c.set(x, -1, z, GRASS); c.sun(-60, 90, 80, 0xffe8c8, 1.7); c.ambient = v(.42, .44, .5); c.exposure = .95; c.sky = v(.3, .42, .5); };
      all.put("crowd", c -> { lit.go(c);
         c.at(-5.6, 0, 0, 24, 1); c.fresh("armL", v(-30, 0, 14), "foreL", v(-50, 0, 0), "foreR", v(-40, 0, 0)); c.trencherman(true); c.on = "root";
         c.at(-2.9, 0, .4, 10, 1); c.fresh(); c.pricket(); c.on = "root"; c.at(-.2, 0, 1, 10, 1); c.fresh("whip0", v(-60, 0, 0), "whip1", v(-60, 0, 0), "whip2", v(-60, 0, 0)); c.rambler(); c.on = "root";
         c.at(3.6, 0, -.4, -14, 1); c.fresh("armR", v(-24, 0, -14), "foreR", v(-44, 0, 0), "armL", v(-40, 0, 8), "foreL", v(-46, 0, 0)); c.seneschal(); c.on = "root"; c.eye = v(-.8, 2.8, 9.6); c.look = v(-.8, 1.9, 0); c.fov = 62; });
      for (Map.Entry<String, GoB> e : all.entrySet()) {
         if (args.length > 3 ? !Arrays.asList(args).subList(3, args.length).contains(e.getKey()) : !e.getKey().startsWith("b4")) continue;
         GateConceptB4 c = new GateConceptB4(); e.getValue().go(c);
         c.render(new File(dir, e.getKey() + ".png"), (int) (1600 * scale), (int) (1000 * scale), spp);
      }
   }
}
