import java.io.File;
import java.util.*;

/**
 * Concept art for gate d6, The Iron Carousel, and its Lord, the Ringmaster (docs/gates/d6-iron-carousel.md). The bodies are
 * written bone by bone as the game's own shapes are, so that a pose can be tried here and the code taken over.
 * javac -d TMP tools/BossConcept.java tools/GateConcept.java tools/GateConceptD6.java
 * java -cp TMP GateConceptD6 docs/shots/gates/worlds SCALE SAMPLES [d6-iron-carousel | lord | horse | hoopla]
 */
public class GateConceptD6 extends GateConcept {
   static final Mat
      PETROL = mat(CLOTH, 0, .12, 0x1d4a56, 0x18404b, 0x245866), PETROLD = mat(CLOTH, 0, .15, 0x10272f, 0x0d2027, 0x142f38), CREAM = mat(CLOTH, 0, .12, 0xd8ccac, 0xcabd9b, 0xe4dabd), PLUM = mat(CLOTH, 0, .1, 0x6e2338, 0x5f1d30, 0x7d2a42),
      GILT = mat(METAL, 0, .9, 0xd2a344, 0xbf9138, 0xe4b95c), CAST = mat(METAL, 0, .6, 0x3a4048, 0x31363e, 0x454c55), RUSTY = mat(METAL, 0, .3, 0x7a4a30, 0x693e28, 0x8b573a), INKY = mat(CLOTH, 0, .3, 0x14151a, 0x101116, 0x1b1c22),
      MIRROR = mat(CRYSTAL, .25, 1, 0xb8d4d8, 0xa6c6cc, 0xcfe6e8), BULB = mat(GLOW, 2.1, 0, 0xffd282), BULBO = mat(GLOW, 1.1, 0, 0xffbe60), HOTPINK = mat(GLOW, 2.4, 0, 0xff3c9c), GLOVE = mat(CLOTH, 0, .1, 0xe8e2d2, 0xdcd5c2),
      BOARD = mat(PLANK, 0, .5, 0x6a4a30, 0x5c3f29, 0x785538), BOARDP = mat(PLANK, 0, .5, 0x2c5560, 0x264a54, 0x33626e), MUDW = mat(TILE, 0, .85, 0x2b2622, 0x26211e, 0x322c27), DIRTW = mat(ROCK, 0, .2, 0x44382e, 0x3a3027, 0x4e4136), PLANKS = mat(PLANK, 0, .6, 0x6e5434, 0x60482c, 0x7c603c),
      WOOLC = mat(CLOTH, 0, .05, 0xd6cba8, 0xccc09c), WOOLP = mat(CLOTH, 0, .05, 0x1f5562, 0x1a4a56), WOOLR = mat(CLOTH, 0, .05, 0x7a2a3c, 0x6c2434), DROP = mat(GLOW, .5, 0, 0x9cc4d4), PAPERR = mat(CLOTH, .05, .02, 0xe6dcc0, 0xd8ceb2);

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

   // ================================================================ the Ringmaster (units of 1/16 block, facing +z)
   void ringmaster() {
      bone("hips", "root", v(0, 30, 0));
      box(-5, 28, -3.6, 5, 32, 3.6, PETROLD); box(-5.4, 30.6, -4, 5.4, 32.2, 4.4, GILT);
      for (int s = -1; s <= 1; s += 2) {
         String k = s < 0 ? "R" : "L";
         bone("leg" + k, "hips", v(s * 3.4, 29, 0));
         limb(v(s * 3.4, 30, 0), v(s * 3.8, 16, .8), 5, PETROLD);
         bar(v(s * 6, 29, .2), v(s * 5.9, 16, .8), v(0, 0, 1), 1.4, .5, GILT);
         for (int i = -1; i <= 1; i += 2) bar(v(s * 3.4 + i * 1.3, 29, 2.6), v(s * 3.8 + i * 1.1, 16, 3.2), v(1, 0, 0), .8, .5, CREAM);
         bone("shin" + k, "leg" + k, v(s * 3.8, 16, .8));
         limb(v(s * 3.8, 16.6, .8), v(s * 4, 5, -.4), 3.9, PETROLD);
         disc(v(s * 3.8, 16, 2.9), v(0, 0, 1), 1.7, .8, 5, GILT);
         for (int i = -1; i <= 1; i += 2) bar(v(s * 3.8 + i, 15, 2.8), v(s * 4 + i * .9, 6, 1.7), v(1, 0, 0), .7, .4, CREAM);
         box(s * 4 - 2.4, 0, -3.4, s * 4 + 2.4, 1.3, 2.6, INKY); box(s * 4 - 2.1, 1.2, -2.8, s * 4 + 2.1, 6.4, 2, CREAM);
         for (int i = 0; i < 3; i++) box(s * 6 - .3, 2 + i * 1.5, -.9, s * 6 + .4, 2.8 + i * 1.5, -.1, GILT);
         bar(v(s * 4, 1.2, 1.6), v(s * 4.6, 1.7, 7.4), v(1, 0, 0), 3.8, 2.4, INKY); bar(v(s * 4.6, 1.7, 7), v(s * 4.8, 4.4, 9.6), v(1, 0, 0), 2, 1.4, INKY); box(s * 4.8 - .7, 4, 9, s * 4.8 + .7, 5.4, 10.4, GILT);
      }
      bone("body", "hips", v(0, 31, 0));
      // the waistcoat is the roll of paper his music is punched on
      bar(v(0, 31, 2), v(0, 51, 3), v(1, 0, 0), 8.4, 4, PAPERR);
      for (int i = 0; i < 9; i++) for (int j = 0; j < 5; j++) if (hash(i, j, 17) > .5) { double y = 33 + i * 1.95, z = 4.05 + (y - 31) * .05; box(-3.4 + j * 1.5, y, z - .1, -2.6 + j * 1.5, y + (hash(j, i, 5) > .6 ? 1.6 : .7), z + .16, INKY); }
      bar(v(0, 31, -1.4), v(0, 45, -1.4), v(1, 0, 0), 11.4, 6.2, PETROL); bar(v(0, 43, -1), v(0, 55, -.8), v(1, 0, 0), 15.4, 7.4, PETROL);
      for (int s = -1; s <= 1; s += 2) {
         bar(v(s * 5.4, 31, 1.4), v(s * 6.4, 45, 1.8), v(0, 0, 1), 5.4, 2.2, PETROL); bar(v(s * 6.2, 44, 2), v(s * 7, 54, 1.4), v(1, 0, 0), 3.6, 5, PETROL);
         bar(v(s * 4.2, 31.6, 4.4), v(s * 4.6, 45, 5), v(1, 0, 0), 1, .8, GILT); bar(v(s * 4.7, 45, 5.2), v(s * 2.2, 54.6, 4.6), v(1, 0, 0), 3.4, .9, PLUM); bar(v(s * 6.1, 45, 4.8), v(s * 3.8, 54.6, 4.2), v(1, 0, 0), .8, 1, GILT);
         for (int i = 0; i < 4; i++) { double y = 33.4 + i * 3; bar(v(s * 4.4, y, 4.9), v(s * 7.6, y + 1.2, 3.8), v(0, 1, 0), .9, .6, GILT); box(s * 4.4 - .7, y - .7, 4.6, s * 4.4 + .7, y + .7, 5.6, GILT); }
         // plates riveted over cloth: he is iron underneath
         for (int i = 0; i < 5; i++) box(s * 7.3 - .4, 45 + i * 2, -3.6, s * 7.3 + .5, 45.7 + i * 2, -2.9, GILT);
         bone("tail" + (s < 0 ? "R" : "L"), "body", v(s * 3, 32, -4));
         double[][] t = {v(s * 3.4, 34, -3.6), v(s * 4, 26, -6), v(s * 4.8, 17, -8.4), v(s * 5.8, 9, -10.6), v(s * 6.8, 4, -13.6)};
         for (int i = 0; i < 4; i++) { bar(t[i], t[i + 1], v(1, 0, .15 * s), 7 - i * .9, 1, PETROL); bar(v(t[i][0], t[i][1], t[i][2] + .9), v(t[i + 1][0], t[i + 1][1], t[i + 1][2] + .9), v(1, 0, .15 * s), 6 - i * .9, .5, CREAM); bar(v(t[i][0] + s * (3.4 - i * .4), t[i][1], t[i][2]), v(t[i + 1][0] + s * (2.9 - i * .4), t[i + 1][1], t[i + 1][2]), v(1, 0, 0), .9, 1.4, GILT); }
         bone("skirt" + (s < 0 ? "R" : "L"), "body", v(s * 6, 32, 0));
         bar(v(s * 5.6, 33, -1), v(s * 9.4, 20, -3), v(0, 0, 1), 8, 1, PETROL); bar(v(s * 5, 32.6, -1), v(s * 8.7, 20.6, -3), v(0, 0, 1), 7, .5, CREAM); bar(v(s * 5.9, 32, 3.4), v(s * 9.7, 20, 1.4), v(0, 0, 1), .9, 1.4, GILT);
         bone("body", "hips", null);
      }
      // the key he was wound with
      bone("key", "body", v(0, 46, -5));
      limb(v(0, 46, -4), v(0, 46, -9.4), 1.7, GILT); disc(v(0, 46, -6), v(0, 0, 1), 2.4, .9, 6, CAST);
      for (int s = -1; s <= 1; s += 2) { ring(v(s * 4.4, 46, -10), v(0, 0, 1), 3.4, 1.5, 1.6, 10, GILT, 0); } box(-1.4, 44.8, -11, 1.4, 47.2, -9, GILT);
      for (int s = -1; s <= 1; s += 2) {
         String k = s < 0 ? "R" : "L";
         bone("arm" + k, "body", v(s * 8.6, 52, -.4));
         limb(v(s * 8.4, 52.6, -.4), v(s * 11.6, 41, -.4), 4.6, PETROL);
         // a shoulder like the edge of a tent
         for (int i = 0; i < 7; i++) { double a = Math.PI * (i / 6.0 - .5), cx = s * 8.4, c = Math.cos(a) * s, q = Math.sin(a); Mat m = i % 2 == 0 ? CREAM : PLUM; bar(v(cx + c * 1, 56.4, -.4 + q * 1.4), v(cx + c * 6.6, 53.4, -.4 + q * 6), v(-q * s, 0, Math.cos(a)), 3, .8, m); bar(v(cx + c * 6.5, 53.6, -.4 + q * 5.9), v(cx + c * 6.8, 51, -.4 + q * 6.2), v(-q * s, 0, Math.cos(a)), 2.4, .7, m); box(cx + c * 6.8 - .5, 50, -.4 + q * 6.2 - .5, cx + c * 6.8 + .5, 51, -.4 + q * 6.2 + .5, GILT); }
         disc(v(s * 8.4, 56.5, -.4), v(0, 1, 0), 1.8, 1, 5, GILT);
         bone("fore" + k, "arm" + k, v(s * 11.6, 41, -.4));
         limb(v(s * 11.6, 42, -.4), v(s * 12.6, 31, 1), 3.9, PETROL); bar(v(s * 12.2, 34.6, .5), v(s * 12.6, 31, 1), v(1, 0, 0), 5.4, 5.4, PLUM); bar(v(s * 12.2, 35.2, .4), v(s * 12.2, 34.2, .5), v(1, 0, 0), 5.8, 5.8, GILT);
         bone("hand" + k, "fore" + k, v(s * 12.7, 30.4, 1.1));
         box(s * 12.7 - 1.7, 27.2, -.6, s * 12.7 + 1.7, 31, 2.8, GLOVE);
         for (int i = 0; i < 3; i++) limb(v(s * 13.4, 27.6, -.1 + i * 1.2), v(s * 12.8, 24.8, .4 + i * 1.2), 1, GLOVE); limb(v(s * 11.4, 29.4, 2.4), v(s * 11, 27, 3.6), 1, GLOVE);
      }
      // the whip: a string of fairground bulbs on a chain
      bone("whip", "handR", v(-12.7, 28, 1.6));
      limb(v(-12.7, 31.4, 1.6), v(-12.7, 23.4, 1.6), 1.7, PLUM); limb(v(-12.7, 32.4, 1.6), v(-12.7, 31, 1.6), 2.3, GILT); limb(v(-12.7, 24.2, 1.6), v(-12.7, 23, 1.6), 2.2, GILT);
      String up = "whip"; double y = 23;
      for (int i = 0; i < 18; i++) {
         bone("w" + i, up, v(-12.7, y, 1.6)); up = "w" + i; double q = 1.15 - i * .035;
         for (int s = -1; s <= 1; s += 2) if (i % 2 == 0) box(-12.7 + s * q * .7 - .22, y - 6.2, 1.6 - .22, -12.7 + s * q * .7 + .22, y, 1.6 + .22, CAST); else box(-12.7 - .22, y - 6.2, 1.6 + s * q * .7 - .22, -12.7 + .22, y, 1.6 + s * q * .7 + .22, CAST);
         box(-12.7 - q, y - .5, 1.6 - q, -12.7 + q, y + .5, 1.6 + q, GILT);
         if (i % 2 == 1) { limb(v(-12.7, y - 3, 1.6), v(-12.7, y - 5, 1.6), 1.5 - i * .02, BULB); }
         y -= 6;
      }
      shard(v(-12.7, y + .4, 1.6), v(-12.7, y - 5, 1.6), 1.4, PLUM);
      // the head: a mirror in a gilt frame, with a moustache painted on it
      bone("head", "body", v(0, 55, 0));
      limb(v(0, 54, -.4), v(0, 58, 0), 4, INKY); turned(0, 0, new double[][] {{6, 57.4}, {3.4, 54.4}}, 12, .7, CREAM, WOOLC);
      for (int s = -1; s <= 1; s += 2) bar(v(s * 3.4, 54, -1.4), v(s * 4.6, 59.4, -2), v(0, 0, 1), 5, 1, PLUM);
      box(-4.2, 56.8, -4.4, 4.2, 68, 2.2, INKY); disc(v(0, 61.2, 2.5), v(0, 0, 1), 4.9, .9, 8, INKY);
      disc(v(0, 60.6, 2.9), v(0, 0, 1), 4, .9, 8, MIRROR); disc(v(0, 63.4, 2.8), v(0, 0, 1), 3.9, .9, 8, MIRROR);
      for (int i = 0; i < 18; i++) { double a = Math.PI * 2 * i / 18, b = Math.PI * 2 * (i + 1) / 18; limb(v(Math.cos(a) * 4.7, 62 + Math.sin(a) * 6, 3.1), v(Math.cos(b) * 4.7, 62 + Math.sin(b) * 6, 3.1), 1.3, GILT); }
      for (int s = -1; s <= 1; s += 2) { limb(v(s * 4.8, 63, 2.8), v(s * 6.8, 64.6, 2), 1.1, GILT); limb(v(s * 6.8, 64.6, 2), v(s * 6.4, 66.6, 2), 1, GILT); limb(v(s * 4.8, 60.6, 2.8), v(s * 6.6, 58.8, 2), 1.1, GILT);
         bar(v(s * 1, 64, 3.7), v(s * 2.9, 64.7, 3.6), v(0, 1, 0), 1, .5, BULB); bar(v(s * .7, 66, 3.6), v(s * 3.2, 66.7, 3.5), v(0, 1, 0), .7, .5, INKY);
         limb(v(0, 60.8, 3.7), v(s * 2.2, 60, 3.8), 1.1, INKY); limb(v(s * 2.1, 60, 3.8), v(s * 4.4, 60.8, 3.9), .9, INKY); limb(v(s * 4.3, 60.7, 3.9), v(s * 5.2, 62.6, 3.8), .7, INKY); limb(v(s * 5.2, 62.5, 3.8), v(s * 4.4, 63.4, 3.8), .5, INKY); }
      // his hat is the ride itself, small, and it turns
      bone("hat", "head", v(0, 67, -.6));
      disc(v(0, 68, -.6), v(0, 1, 0), 9.6, 1.1, 9, PETROLD); ring(v(0, 68, -.6), v(0, 1, 0), 9.6, .8, 1.7, 20, GILT, 0); box(-4.6, 66, -5, 4.6, 68, 3.4, INKY);
      bone("hatring", "hat", v(0, 68, -.6));
      turned(0, -.6, new double[][] {{4.6, 68.4}, {4.6, 76.4}}, 10, .9, PLUM, CREAM);
      turned(0, -.6, new double[][] {{10, 76}, {6.4, 78.4}, {2.8, 82}, {.6, 85.4}}, 12, .8, PETROL, CREAM);
      for (int i = 0; i < 12; i++) { double a = Math.PI * 2 * i / 12, c = Math.cos(a), q = Math.sin(a); bar(v(c * 10, 76.4, -.6 + q * 10), v(c * 10.2, 74.4, -.6 + q * 10.2), v(-q, 0, c), 3.4, .7, i % 2 == 0 ? CREAM : PETROL); box(c * 10.3 - .55, 73.5, -.6 + q * 10.3 - .55, c * 10.3 + .55, 74.6, -.6 + q * 10.3 + .55, i % 2 == 0 ? BULB : GILT); }
      for (int i = 0; i < 6; i++) { double a = Math.PI * 2 * i / 6 + .26, c = Math.cos(a), q = Math.sin(a), h = 70.6 + (i % 2) * 1.5, x = c * 7.4, z = -.6 + q * 7.4, fx = -q, fz = c; limb(v(x, 68.4, z), v(x, 76.6, z), .5, GILT);
         bar(v(x - fx * 1.7, h, z - fz * 1.7), v(x + fx * 1.5, h + .2, z + fz * 1.5), v(0, 1, 0), 1.7, 1.3, i % 2 == 0 ? CREAM : CAST); bar(v(x + fx * 1.2, h + .4, z + fz * 1.2), v(x + fx * 2.4, h + 2.4, z + fz * 2.4), v(c, 0, q), 1, 1.2, i % 2 == 0 ? CREAM : CAST); bar(v(x + fx * 2.1, h + 2.4, z + fz * 2.1), v(x + fx * 3.5, h + 1.7, z + fz * 3.5), v(c, 0, q), .9, .9, i % 2 == 0 ? CREAM : CAST);
         limb(v(x + fx * 1.2, h - .5, z + fz * 1.2), v(x + fx * 2.4, h - 1.8, z + fz * 2.4), .5, CAST); limb(v(x - fx * 1.4, h - .5, z - fz * 1.4), v(x - fx * 2.6, h - 1.8, z - fz * 2.6), .5, CAST); }
      limb(v(0, 85, -.6), v(0, 88, -.6), .8, GILT); box(-1, 87.6, -1.6, 1, 89.6, .4, BULB);
      bone("root", "", null);
   }

   // ================================================================ a galloper
   void galloper(boolean pole, int coat) {
      Mat a = coat == 0 ? CREAM : coat == 1 ? CAST : PETROL, cloth = coat == 1 ? PLUM : coat == 0 ? PETROL : PLUM;
      bone("body", "root", v(0, 24, 0));
      bar(v(0, 24, -11), v(0, 24.4, 10), v(1, 0, 0), 10, 9, a); bar(v(0, 22.4, -7), v(0, 21.6, 9), v(1, 0, 0), 8, 9, a); bar(v(0, 24.6, 4), v(0, 25.6, 13), v(1, 0, 0), 9, 10, a); bar(v(0, 25, -13.6), v(0, 25, -4), v(1, 0, 0), 9, 9.6, a); bar(v(0, 26.4, 10), v(0, 25, 14.6), v(1, 0, 0), 6.4, 7.4, a);
      for (int s = -1; s <= 1; s += 2) { disc(v(s * 4.4, 24.6, -9.4), v(1, 0, 0), 4.6, 1.8, 6, a); disc(v(s * 4.1, 24.4, 9), v(1, 0, 0), 4.2, 1.8, 6, a); }
      // seams and rust where the paint has gone
      for (int i = 0; i < 9; i++) { double z = -11 + i * 2.7, q = hash(i, 3, coat + 40); box(-5.2, 20 + 6 * q, z, 5.2, 21.2 + 6 * q, z + .8 + 1.5 * hash(i, 5, coat), i % 3 == 0 ? RUSTY : CAST); }
      // saddle, cloth and breast strap
      bar(v(0, 29.2, -6), v(0, 29.4, 5), v(1, 0, 0), 9.6, .9, cloth); for (int s = -1; s <= 1; s += 2) { bar(v(s * 5.1, 29.6, -.5), v(s * 6, 21.4, -.5), v(0, 0, 1), 10.6, .8, cloth); bar(v(s * 6, 21.8, -.5), v(s * 6.1, 20.6, -.5), v(0, 0, 1), 11, 1, GILT); for (int i = 0; i < 5; i++) box(s * 6.1 - .5, 19.2, -5.2 + i * 2.2, s * 6.1 + .5, 20.8, -4.2 + i * 2.2, GILT); disc(v(s * 6.1, 25.4, -.5), v(1, 0, 0), 1.9, .8, 5, GILT); }
      bar(v(0, 30.2, -5), v(0, 30, 3), v(1, 0, 0), 6, 1.6, PLUM); bar(v(0, 30, -4.2), v(0, 33, -6), v(1, 0, 0), 6, 1.4, PLUM); bar(v(0, 32.6, -6.4), v(0, 33.6, -6), v(1, 0, 0), 6.4, 1.8, GILT); limb(v(0, 30, 3), v(0, 33, 4.2), 1.6, GILT);
      ring(v(0, 24.4, 10.4), v(0, .25, 1), 5.9, .9, 1.6, 12, GILT, 0); for (int i = 0; i < 5; i++) { double g = Math.PI * (1.15 + .7 * i / 4); box(Math.cos(g) * 6 - .7, 24 + Math.sin(g) * 6 - .7, 11, Math.cos(g) * 6 + .7, 24 + Math.sin(g) * 6 + .7, 12.3, BULB); }
      // the stump of its pole, twisted brass
      bone("pole", "body", v(0, 30, 0)); limb(v(0, 30, .4), v(0, pole ? 110 : 40, .4), 1.6, GILT); for (int i = 0; i < (pole ? 40 : 5); i++) { double g = i * 1.1; box(Math.cos(g) * .8 - .5, 30.6 + i * 2, .4 + Math.sin(g) * .8 - .5, Math.cos(g) * .8 + .5, 31.8 + i * 2, .4 + Math.sin(g) * .8 + .5, BRASS); } if (!pole) box(-1.4, 39.6, -1, 1.4, 41, 1.8, CAST);
      bone("neck", "body", v(0, 27, 10));
      bar(v(0, 24.6, 9.4), v(0, 34, 15), v(1, 0, 0), 6.6, 8, a); bar(v(0, 32, 13.4), v(0, 40.4, 17), v(1, 0, 0), 5.2, 6.4, a);
      for (int i = 0; i < 8; i++) { double t = i / 7.0, yy = 28.6 + 13.6 * t, z = 6.4 + 7.2 * t; bar(v((i % 2 - .5) * 1.4, yy + 1, z + 1), v((i % 2 - .5) * 3.4, yy - 2.6, z - 4.6 + 1.4 * hash(i, 2, 2)), v(1, 0, 0), 2.6, 2.2, coat == 1 ? PLUM : CAST); bar(v((i % 2 - .5) * 3.4, yy - 2.2, z - 4.2), v((i % 2 - .5) * 4.6, yy - 2, z - 6.6), v(1, 0, 0), 1.8, 1.5, coat == 1 ? PLUM : CAST); }
      bone("head", "neck", v(0, 40, 16.4));
      bar(v(0, 42.4, 14.2), v(0, 38, 20), v(1, 0, 0), 5.2, 6.2, a); bar(v(0, 39.4, 18.6), v(0, 34, 25.4), v(1, 0, 0), 4, 4.6, a); bar(v(0, 35.4, 23.8), v(0, 32.8, 27), v(1, 0, 0), 3.6, 3.8, a);
      bone("jaw", "head", v(0, 37, 18.6)); bar(v(0, 36.4, 18.4), v(0, 31.6, 24), v(1, 0, 0), 3, 1.6, CAST); for (int i = 0; i < 4; i++) box(-1.5 + i * .85, 32.2, 23, -1 + i * .85, 33.4, 23.8, CREAM);
      bone("head", "neck", null);
      for (int s = -1; s <= 1; s += 2) { shard(v(s * 1.9, 43.4, 14), v(s * 2.8, 48.4, 13), 1.9, a); box(s * 2.5 - .5, 39.4, 17.4, s * 2.5 + .5, 41, 19, BULB); box(s * 2.4 - .4, 41, 16.8, s * 2.4 + .8, 41.7, 19.4, CAST); box(s * 1.4 - .5, 34.2, 26.2, s * 1.4 + .5, 35, 27.2, INKY); limb(v(s * 2.5, 42.6, 16.6), v(s * 2.2, 35, 23.6), .7, PLUM); disc(v(s * 2.6, 38.4, 18.6), v(1, 0, 0), 1.2, .7, 4, GILT); }
      for (int i = 0; i < 3; i++) box(-.7, 43.6 - i * 2.2, 17.8 + i * 1.7, .7, 45 - i * 2.2, 19.2 + i * 1.7, i == 1 ? GILT : BULB); limb(v(0, 45, 14), v(0, 52, 12), 1, GILT); shard(v(0, 49, 13), v(0, 57, 8), 3, PLUM);
      for (int i = 0; i < 4; i++) { boolean f = i < 2; int s = i % 2 == 0 ? -1 : 1; String n = (f ? "f" : "b") + (s < 0 ? "R" : "L"); double z = f ? 9.4 : -9.6;
         bone(n, "body", v(s * 3.4, 22, z));
         if (f) { bar(v(s * 3.4, 23, z), v(s * 3.5, 12, z + .4), v(1, 0, 0), 3.4, 4.2, a); } else { bar(v(s * 3.6, 23.6, z), v(s * 3.6, 13, z - 2.4), v(1, 0, 0), 3.8, 5.6, a); }
         double kz = f ? z + .4 : z - 2.4, fz = f ? z + .2 : z - .6;
         bone(n + "2", n, v(s * 3.5, 12.4, kz));
         limb(v(s * 3.5, 13, kz), v(s * 3.5, 3, fz), 2.5, a); disc(v(s * 3.5, 12.4, kz), v(1, 0, 0), 1.8, 3, 5, CAST); bar(v(s * 3.5, 3.6, fz - .2), v(s * 3.5, 0, fz + .8), v(1, 0, 0), 3.4, 4, CAST); box(s * 3.5 - 1.9, 3, fz - 2.2, s * 3.5 + 1.9, 4, fz + 2, GILT); bar(v(s * 3.5, 6, fz - 1.4), v(s * 3.5, 1.8, fz - 3), v(1, 0, 0), 2.6, 1, coat == 1 ? PLUM : CAST);
      }
      bone("tail", "body", v(0, 27, -14)); double[][] t = {v(0, 27, -13.4), v(0, 29, -17), v(.6, 26, -21), v(-.4, 19, -23.6), v(.6, 12, -23), v(0, 7, -25.4)};
      for (int i = 0; i < 5; i++) for (int s = -1; s <= 1; s += 2) bar(v(t[i][0] + s * .7, t[i][1], t[i][2]), v(t[i + 1][0] + s * (i % 2 == 0 ? 1.5 : .6), t[i + 1][1] - .8, t[i + 1][2]), v(1, 0, 0), 2.2 - i * .1, 3 - i * .3, coat == 1 ? PLUM : CAST);
      bone("root", "", null);
   }

   static final Object[] LEAP = {"body", v(-9, 0, 0), "fR", v(-62, 0, 0), "fR2", v(78, 0, 0), "fL", v(-40, 0, 0), "fL2", v(66, 0, 0), "bR", v(38, 0, 0), "bR2", v(14, 0, 0), "bL", v(28, 0, 0), "bL2", v(22, 0, 0), "neck", v(8, 0, 0), "head", v(10, 0, 0), "jaw", v(14, 0, 0), "tail", v(-26, 0, 0)};

   // ================================================================ the hoopla man
   void hoopla(int hoops) {
      // a stall's peg that got up: a wooden post for a neck, iron hoops lying round it
      bone("body", "root", v(0, 14, 0));
      turned(0, 0, new double[][] {{5, 13}, {6.4, 18}, {5.6, 24}, {3.6, 28.6}, {2, 30}}, 10, 1.2, CREAM, PETROL); disc(v(0, 13.6, 0), v(0, 1, 0), 5, 1.4, 6, CAST); ring(v(0, 21, 0), v(0, 1, 0), 6.8, .9, 1.6, 14, GILT, 0); box(-1.3, 20, 6, 1.3, 22.4, 7.6, GILT);
      for (int i = 0; i < 3; i++) box(-.6, 15 + i * 2.1, 6 - Math.abs(i - 1) * .5, .6, 16.2 + i * 2.1, 7 - Math.abs(i - 1) * .4, GILT);
      bone("neck", "body", v(0, 30, 0)); limb(v(0, 29, 0), v(0, 44, 0), 2.6, BOARD); disc(v(0, 30, 0), v(0, 1, 0), 3, 1, 5, GILT);
      for (int i = 0; i < 4; i++) { bone("hoop" + i, "neck", v(0, 32 + i * 2.4, 0)); if (i < hoops) ring(v(i % 2 * .8 - .4, 32 + i * 2.4, i % 3 * .6 - .4), v(.08 * (i - 1.5), 1, .06), 6.6, 1.2, 1.2, 16, i % 2 == 0 ? CAST : RUSTY, 0); }
      bone("head", "neck", v(0, 44, 0)); turned(0, 0, new double[][] {{2, 43}, {4.4, 45}, {5, 48}, {4.2, 51}, {1.8, 53}}, 10, 1.2, CREAM); disc(v(0, 53, 0), v(0, 1, 0), 2.2, .8, 5, CREAM); disc(v(0, 47.6, 0), v(0, 1, 0), 4.4, 6, 6, CREAM);
      // a number for a face, as the prizes have
      box(-1.6, 45, 4.7, -.5, 50, 5.6, PLUM); limb(v(1.2, 46, 5), v(1.2, 49.6, 5), .9, PLUM); limb(v(2.6, 46, 4.9), v(2.6, 49.6, 4.9), .9, PLUM); box(.8, 49.2, 4.6, 3, 50, 5.6, PLUM); box(.8, 45.2, 4.6, 3, 46, 5.6, PLUM);
      // a straw boater
      disc(v(0, 53.4, -.3), v(.02, 1, -.1), 7.2, .8, 8, WOOLC); turned(0, -.4, new double[][] {{4.6, 53.6}, {4.4, 57}}, 10, .9, WOOLC); disc(v(0, 57, -.4), v(0, 1, 0), 4.6, .8, 7, WOOLC); ring(v(0, 54.8, -.4), v(0, 1, 0), 5, .7, 1.7, 14, PLUM, 0);
      for (int s = -1; s <= 1; s += 2) { String k = s < 0 ? "R" : "L";
         bone("leg" + k, "body", v(s * 2.8, 14, 0)); limb(v(s * 2.8, 14, 0), v(s * 3.4, 7.4, .6), 2.2, CAST); bone("shin" + k, "leg" + k, v(s * 3.4, 7.4, .6)); limb(v(s * 3.4, 7.8, .6), v(s * 3.6, 1.4, 0), 1.9, CAST); disc(v(s * 3.4, 7.4, .6), v(1, 0, 0), 1.4, 2.2, 4, GILT); bar(v(s * 3.6, .9, -2), v(s * 3.8, .9, 4), v(1, 0, 0), 3, 1.8, PLUM);
         bone("arm" + k, "body", v(s * 5.4, 27, 0)); disc(v(s * 5.2, 27, 0), v(1, 0, 0), 2, 2.4, 5, GILT); limb(v(s * 5.6, 27, 0), v(s * 8.6, 18, .6), 2, CAST); bone("fore" + k, "arm" + k, v(s * 8.6, 18, .6)); limb(v(s * 8.6, 18.4, .6), v(s * 9, 8.6, 1.6), 1.7, CAST); disc(v(s * 8.6, 18, .6), v(1, 0, 0), 1.3, 2, 4, GILT); bar(v(s * 9, 10, 1.4), v(s * 9, 7, 1.8), v(1, 0, 0), 3.4, 3.2, CREAM); for (int i = 0; i < 3; i++) limb(v(s * (8 + i), 7.4, 2.4), v(s * (8 + i), 5, 3), .8, CREAM);
      }
      bone("cane", "foreR", v(-9, 7.4, 2)); limb(v(-9, 9, 2), v(-9, -13, 2.4), 1, BOARD); limb(v(-9, -13, 2.4), v(-9, -15.4, 4.4), 1, BOARD); limb(v(-9, -15.4, 4.4), v(-9, -14, 7), 1, BOARD); limb(v(-9, -14, 7), v(-9, -11.4, 7), .9, GILT);
      bone("root", "", null);
   }

   // ================================================================ the carousel, in blocks from its middle at the deck
   static double tent(double r) { double t = (21 - r) / 21; return 12.6 + 3.2 * t + 12.6 * t * t * t; }

   void carousel(double cx, double cy, double cz, double turn) {
      blocksAt(cx, cy, cz, turn); on = "root";
      int n = 24;
      double[] rr = {21, 17, 13, 9, 5.5, 2.6, .4};
      for (int k = 0; k < n; k++) { double a = Math.PI * 2 * (k + .5) / n, c = Math.cos(a), s = Math.sin(a); Mat m = k % 2 == 0 ? CREAM : PETROL;
         for (int i = 0; i + 1 < rr.length; i++) bar(v(c * rr[i], tent(rr[i]), s * rr[i]), v(c * rr[i + 1], tent(rr[i + 1]), s * rr[i + 1]), v(-s, 0, c), 2 * Math.PI * (rr[i] * .62 + rr[i + 1] * .38) / n * 1.05, .22, m);
         limb(v(Math.cos(a + .131) * 21, tent(21) + .1, Math.sin(a + .131) * 21), v(Math.cos(a + .131) * 9, tent(9) + .2, Math.sin(a + .131) * 9), .16, GILT);
         // rounding boards, each with a looking glass, and a scalloped edge under them
         double w0 = 2 * Math.PI * 21.1 / n; bar(v(c * 21.1, 10.7, s * 21.1), v(c * 21.1, 13.3, s * 21.1), v(-s, 0, c), w0 * 1.01, .3, k % 2 == 0 ? PLUM : PETROLD); bar(v(c * 21.36, 11.2, s * 21.36), v(c * 21.36, 12.8, s * 21.36), v(-s, 0, c), 3, .14, GILT); disc(v(c * 21.46, 12, s * 21.46), v(c, 0, s), .62, .16, 6, MIRROR); for (int q = -1; q <= 1; q += 2) bar(v(c * 21.44 - s * q * .8, 11.6, s * 21.44 + c * q * .8), v(c * 21.44 - s * q * 1.3, 12.4, s * 21.44 + c * q * 1.3), v(-s, 0, c), .3, .16, CREAM);
         for (int q = -1; q <= 1; q++) { double b = a + q * .0873; bar(v(Math.cos(b) * 21, 10.8, Math.sin(b) * 21), v(Math.cos(b) * 21, 9.7 - (q == 0 ? .5 : 0), Math.sin(b) * 21), v(-Math.sin(b), 0, Math.cos(b)), 1.6, .14, (k * 3 + q + 1) % 2 == 0 ? CREAM : PLUM); box(Math.cos(b) * 21.4 - .16, 13.3, Math.sin(b) * 21.4 - .16, Math.cos(b) * 21.4 + .16, 13.65, Math.sin(b) * 21.4 + .16, BULB); box(Math.cos(b) * 21.4 - .14, 10.45, Math.sin(b) * 21.4 - .14, Math.cos(b) * 21.4 + .14, 10.75, Math.sin(b) * 21.4 + .14, BULB); }
         if (k % 2 == 0) { limb(v(c * 4, 11.6, s * 4), v(c * 20.8, 11.2, s * 20.8), .34, CAST); for (int i = 0; i < 6; i++) box(c * (6 + i * 2.6) - .13, 11, s * (6 + i * 2.6) - .13, c * (6 + i * 2.6) + .13, 11.26, s * (6 + i * 2.6) + .13, BULB); }
      }
      turned(0, 0, new double[][] {{2.8, 25}, {2.4, 28.6}}, 12, .2, PLUM, CREAM); turned(0, 0, new double[][] {{3.8, 28.4}, {2, 30}, {.3, 33}}, 12, .2, PETROL, CREAM); for (int i = 0; i < 12; i++) { double a = Math.PI * 2 * i / 12; box(Math.cos(a) * 3.8 - .16, 28, Math.sin(a) * 3.8 - .16, Math.cos(a) * 3.8 + .16, 28.4, Math.sin(a) * 3.8 + .16, BULB); } limb(v(0, 33, 0), v(0, 37, 0), .2, GILT); bar(v(0, 36.6, 0), v(3, 35.6, .8), v(0, 1, 0), 1.6, .1, PLUM); box(-.3, 36.9, -.3, .3, 37.5, .3, BULB);
      // deck: rings of boards, five brass rails
      double[] ring = {4.8, 7, 9.4, 12, 14.4, 17, 20};
      for (int j = 0; j + 1 < ring.length; j++) { double m = (ring[j] + ring[j + 1]) / 2; int b = (int) (2 * Math.PI * m / 1.3); for (int k = 0; k < b; k++) { double a = Math.PI * 2 * k / b, c = Math.cos(a), s = Math.sin(a); bar(v(c * (ring[j] + .06), 0, s * (ring[j] + .06)), v(c * (ring[j + 1] - .06), 0, s * (ring[j + 1] - .06)), v(-s, 0, c), 2 * Math.PI * ring[j + 1] / b * .97, .1, (k + j) % 6 == 0 ? BOARDP : BOARD); } }
      for (double r : new double[] {6, 9.4, 14, 16.4, 18.8}) ring(v(0, .05, 0), v(0, 1, 0), r, .16, .1, 72, GILT, 0);
      // the drum: mirrors, gilt columns, organ pipes
      turned(0, 0, new double[][] {{4.6, 0}, {4.6, 1.4}}, 12, .5, PLUM); turned(0, 0, new double[][] {{4.2, 1.2}, {4.2, 10.4}}, 12, .4, PETROLD); turned(0, 0, new double[][] {{5, 10}, {5.6, 11.6}}, 12, .4, GILT);
      for (int k = 0; k < 12; k++) { double a = Math.PI * 2 * k / 12, c = Math.cos(a), s = Math.sin(a), b = a + Math.PI / 12; bar(v(c * 4.5, 2, s * 4.5), v(c * 4.5, 9.4, s * 4.5), v(-s, 0, c), 1.6, .12, MIRROR); limb(v(Math.cos(b) * 4.7, 1, Math.sin(b) * 4.7), v(Math.cos(b) * 4.7, 10.4, Math.sin(b) * 4.7), .4, GILT); for (int i = 0; i < 6; i++) box(Math.cos(b) * 5 - .12, 2.4 + i * 1.3, Math.sin(b) * 5 - .12, Math.cos(b) * 5 + .12, 2.7 + i * 1.3, Math.sin(b) * 5 + .12, BULB); }
      // the upper row of horses, on their poles
      for (int k = 0; k < 20; k++) { boolean out = k < 12; if (k % 2 == 1 && !out) continue; double a = Math.PI * 2 * (out ? k / 12.0 : k / 8.0) + (out ? .1 : .3), r = out ? 16.4 : 9.4, h = (out ? 4.9 : 4.2) + .8 * Math.sin(k * 2.1), x = Math.cos(a) * r, z = Math.sin(a) * r, tt = Math.toRadians(turn);
         double wx = cx + x * Math.cos(tt) + z * Math.sin(tt), wz = cz - x * Math.sin(tt) + z * Math.cos(tt);
         at(wx, cy + h, wz, turn - Math.toDegrees(a), 1.3); fresh(LEAP); galloper(false, k % 3); on = "root"; blocksAt(cx, cy, cz, turn); limb(v(x, h + .4, z), v(x, 11.4, z), .15, GILT); }
      blocksAt(0, 0, 0, 0);
   }

   void wheel(double cx, double cy, double cz, double R, double yaw, int hex) {
      blocksAt(cx, cy, cz, yaw);
      for (int s = -1; s <= 1; s += 2) { ring(v(0, 0, s * 1.6), v(0, 0, 1), R, .5, .4, 48, CAST, 0); ring(v(0, 0, s * 1.6), v(0, 0, 1), R * .8, .3, .3, 48, CAST, 0); for (int i = 0; i < 16; i++) { double a = Math.PI * 2 * i / 16; limb(v(0, 0, s * 1.4), v(Math.cos(a) * R, Math.sin(a) * R, s * 1.6), .26, CAST); for (int k = 1; k < 9; k++) if (s > 0) box(Math.cos(a) * R * k / 9 - .22, Math.sin(a) * R * k / 9 - .22, 1.8, Math.cos(a) * R * k / 9 + .22, Math.sin(a) * R * k / 9 + .22, 2.2, BULBO); } limb(v(0, 0, s * 2.4), v(-R * .42, -R * 1.16, s * 5), 1, CAST); limb(v(0, 0, s * 2.4), v(R * .42, -R * 1.16, s * 5), 1, CAST); }
      for (int i = 0; i < 96; i++) { double a = Math.PI * 2 * i / 96; box(Math.cos(a) * R - .26, Math.sin(a) * R - .26, 1.8, Math.cos(a) * R + .26, Math.sin(a) * R + .26, 2.3, i % 3 == 0 ? BULB : BULBO); }
      for (int i = 0; i < 16; i++) { double a = Math.PI * 2 * (i + .5) / 16, x = Math.cos(a) * R, y = Math.sin(a) * R - 2.4; limb(v(x, y + 2.4, 0), v(x, y + 1, 0), .3, CAST); turnedAt(x, y, i % 2 == 0 ? CREAM : PLUM); }
      disc(v(0, 0, 0), v(0, 0, 1), 2.6, 5, 8, PLUM); disc(v(0, 0, 0), v(0, 0, 1), 1.4, 5.6, 6, BULB);
      blocksAt(0, 0, 0, 0);
   }

   void turnedAt(double x, double y, Mat m) { box(x - 1.3, y - 1.6, -1.2, x + 1.3, y - .2, 1.2, m); for (int i = -1; i <= 1; i += 2) for (int j = -1; j <= 1; j += 2) limb(v(x + i * 1.1, y - .3, j), v(x + i * 1.1, y + .9, j), .12, GILT); bar(v(x - 1.6, y + .9, 0), v(x + 1.6, y + .9, 0), v(0, 0, 1), 2.8, .3, PETROL); }

   /** A stall of blocks with a striped awning. */
   void stall(int s, int z, int seed) {
      Mat m = seed % 2 == 0 ? WOOLP : WOOLR; int x0 = s * 14;
      for (int q = -3; q <= 3; q++) { set(x0, 0, z + q, PLANKS); for (int d = 0; d < 5; d++) for (int y = 0; y < 5; y++) if (d == 4 || Math.abs(q) == 3 && (y < 1 || d > 1)) set(x0 + s * d, y, z + q, Math.abs(q) == 3 ? DARKW : SPRUCE); for (int d = 1; d < 5; d++) set(x0 + s * d, 5, z + q, q % 2 == 0 ? WOOLC : m); }
      blocksAt(0, 0, 0, 0); double f = s > 0 ? x0 : x0 + 1;
      for (int q = -4; q <= 4; q++) { bar(v(f + s * 1.6, 5.9, z + .5 + q * .86), v(f - s * 1.7, 4.4, z + .5 + q * .86), v(0, 0, 1), .84, .12, q % 2 == 0 ? WOOLC : m); bar(v(f - s * 1.7, 4.45, z + .5 + q * .86), v(f - s * 1.74, 3.8, z + .5 + q * .86), v(0, 0, 1), .8, .1, q % 2 == 0 ? WOOLC : m); box(f - s * 1.8 - .1, 3.55, z + .4 + q * .86, f - s * 1.8 + .1, 3.8, z + .6 + q * .86, BULB); }
      for (int i = 0; i < 8; i++) { double q = z - 2.2 + i * .75; if (seed % 3 == 0) { limb(v(f + s * 3.2, 1, q), v(f + s * 3.2, 1.8, q), .3, BOARD); ring(v(f + s * 3.2, 1.2, q), v(0, 1, 0), .32, .07, .07, 8, CAST, 0); } else if (seed % 3 == 1) turned(f + s * 3.2, q, new double[][] {{.16, 1}, {.26, 1.4}, {.1, 1.8}, {.16, 2.1}}, 6, .08, CREAM, PLUM); else box(f + s * 3.2 - .28, 1.4 + (i % 2) * 1.2, q - .28, f + s * 3.2 + .28, 1.96 + (i % 2) * 1.2, q + .28, i % 3 == 0 ? GILT : i % 3 == 1 ? PLUM : MIRROR); }
      instance(0xffc878, 26, f + s * 1.6, 3.6, z + .5);
   }

   void fair() {
      // a wet avenue of duckboards through the mud
      for (int x = -34; x <= 34; x++) for (int z = -70; z <= 26; z++) { boolean way = Math.abs(x) <= 6; double q = n2(x, z, 4, 6); set(x, -1, z, q > .62 ? MUDW : way ? z % 7 == 0 ? DARKW : PLANKS : q < .3 ? DIRTW : MUDW); }
      for (int i = 0; i < 2; i++) { stall(1, 7 - i * 9, i); stall(-1, 5 - i * 9, i + 4); }
      // the still rim, and two steps up to it
      double cz = -29;
      for (int x = -25; x <= 25; x++) for (int z = -25; z <= 25; z++) { double d = Math.hypot(x + .5, z + .5); if (d < 24.6) { set(x, 0, (int) cz + z, d < 20 ? BLACK : d > 23.6 ? DTILE : (x + z & 1) == 0 ? DTILE : PALE); } }
      carousel(.5, 1.05, cz + .5, 11);
      // three run on the lit rail
      blocksAt(.5, 1.05, cz + .5, 0); ring(v(0, .16, 0), v(0, 1, 0), 18.8, .3, .16, 72, HOTPINK, 0);
      for (int i = 0; i < 3; i++) { double a = Math.toRadians(100 + i * 27); at(.5 + Math.cos(a) * 18.8, 1.1, cz + .5 + Math.sin(a) * 18.8, -Math.toDegrees(a), 1.5); fresh(LEAP); galloper(false, (i + 1) % 3); on = "root"; }
      wheel(-50, 34, -80, 32, 20, 0); wheel(66, 20, -110, 20, -28, 0);
      // strings of bulbs over the way
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 7; i++) { double z = 14 - i * 5.2, y = 9.5 + 1.6 * hash(i, 4, 4); double[] a = v(-13, y + 3.5, z), b = v(13, y + 4.3, z - 1); tube(a, b, 1.7, .07, INKY); for (int k = 1; k < 15; k++) { double q = k / 15.0; double[] p = mix(a, b, q); p[1] -= 1.7 * 4 * q * (1 - q) + .18; box(p[0] - .13, p[1] - .2, p[2] - .13, p[0] + .13, p[1] + .1, p[2] + .13, k % 4 == 1 ? HOTPINKS : BULB); } instance(0xffc070, 14, 0, y, z); }
      for (int s = -1; s <= 1; s += 2) for (int z = 14; z > -10; z -= 8) { limb(v(s * 13, 0, z - 3), v(s * 13, 14.6, z - 3), .4, DARKW); }
      for (int i = 0; i < 10; i++) { double a = Math.PI * 2 * i / 10; instance(0xffcc80, 60, .5 + Math.cos(a) * 14.5, 8, cz + Math.sin(a) * 13); instance(0xffd090, 40, .5 + Math.cos(a) * 24, 12, cz + Math.sin(a) * 24); }
      instance(0xffb060, 900, -40, 28, -80); light(-14, 52, 8, 0x9cc8d8, 2600, 6);
      // rain, but none under the tent
      for (int i = 0; i < 2600; i++) { double x = (hash(i, 1, 71) - .5) * 70, y = 26 * hash(i, 2, 71), z = 9 - 80 * hash(i, 3, 71), l = .5 + .7 * hash(i, 4, 71); if (Math.hypot(x, z - cz) < 22.4) continue; limb(v(x, y, z), v(x + .07 * l, y + l, z), .022, DROP); }
      heaven = d -> { double[] a = grade(d[1], 0x3a5a5c, 0x16303a, 0x081018, .42); double c = cloud(d, 1.3, 61); return v(a[0] * (.45 + 1.1 * c), a[1] * (.45 + 1.1 * c), a[2] * (.45 + 1.1 * c)); };
   }
   static final Mat HOTPINKS = mat(GLOW, 3, 0, 0xffb060);

   /** The whip as a wave: turns for its eighteen links. */
   static void lash(List<Object> o, double... at) { for (int i = 0; i < 18; i++) { double t = i / 17.0 * (at.length - 1); int k = Math.min(at.length - 2, (int) t); o.add("w" + i); o.add(v(at[k] + (at[k + 1] - at[k]) * (t - k), 0, 0)); } }

   Object[] showman() {
      List<Object> o = new ArrayList<>(List.of("hips", v(0, 0, 0), "body", v(-4, 10, 0), "head", v(4, -14, 6), "legR", v(-7, 6, 0), "legL", v(9, -4, 0), "shinL", v(8, 0, 0), "armR", v(-20, 0, -78), "foreR", v(-52, 0, -34), "armL", v(-28, 0, 38), "foreL", v(-46, 0, 10), "handL", v(-20, 0, 0), "tailR", v(14, 0, 6), "tailL", v(20, 0, -10), "hatring", v(0, 20, 0)));
      o.add("whip"); o.add(v(-70, 0, 0)); lash(o, -30, -22, -4, 14, 22, 16, 2, -10); return o.toArray();
   }

   interface Go6 { void go(GateConceptD6 c); }

   public static void main(String[] args) throws Exception {
      File dir = new File(args[0]); dir.mkdirs();
      double scale = Double.parseDouble(args[1]); int spp = Integer.parseInt(args[2]);
      Map<String, Go6> all = new LinkedHashMap<>();
      all.put("d6-iron-carousel", c -> { c.fair(); c.at(4.4, 0, 2.6, -22, 1.75); c.fresh(c.showman()); c.ringmaster(); c.on = "root"; c.hunterAt(-3.2, 0, 9.4, 16); c.light(-7, 9, 14, 0xffe8c8, 190, 2); c.light(9, 7, 6, 0xffc070, 60, 1); c.light(0, 60, 10, 0x5088a0, 1500, 8); c.eye = v(-5.4, 2.5, 16.6); c.look = v(.4, 9.4, -12); c.fov = 80; c.gloss = .32; c.ambient = v(.045, .07, .085); c.fog = v(.03, .062, .072); c.fogDepth = 150; c.exposure = 1; });
      Go6 lit = c -> { c.blocksAt(0, 0, 0, 0); for (int x = -8; x < 8; x++) for (int z = -8; z < 8; z++) c.set(x, -1, z, BLACK); c.light(-5, 7, 9, 0xfff0e0, 130, 1); c.light(7, 5, 4, 0x80b0d0, 50, 1); c.light(0, 6, -7, 0xffc080, 50, 1); c.ambient = v(.12, .13, .15); c.exposure = 1.1; c.sky = v(.05, .07, .08); c.fogDepth = 900; };
      all.put("lord", c -> { lit.go(c); c.at(0, 0, 0, 0, 1); c.fresh(c.showman()); c.ringmaster(); c.on = "root"; c.at(-6, 0, -1, 180, 1); c.fresh(c.showman()); c.ringmaster(); c.on = "root"; c.eye = v(-3, 3.4, 13); c.look = v(-3, 2.9, 0); c.fov = 46; });
      all.put("horse", c -> { lit.go(c); c.at(-2.4, 0, 0, 62, 1); c.fresh(LEAP); c.galloper(false, 0); c.on = "root"; c.at(2.2, 0, 0, 40, 1); c.fresh(); c.galloper(false, 1); c.on = "root"; c.eye = v(0, 2.4, 9); c.look = v(0, 1.5, 0); c.fov = 46; });
      all.put("hoopla", c -> { lit.go(c); c.at(-1.6, 0, 0, 20, 1); c.fresh("armR", v(-20, 0, -30), "armL", v(-70, 0, 20)); c.hoopla(4); c.on = "root"; c.at(1.8, 0, 0, 160, 1); c.fresh(); c.hoopla(2); c.on = "root"; c.eye = v(0, 2.4, 8); c.look = v(0, 1.7, 0); c.fov = 42; });
      for (Map.Entry<String, Go6> e : all.entrySet()) {
         if (args.length > 3 ? !Arrays.asList(args).subList(3, args.length).contains(e.getKey()) : !e.getKey().startsWith("d6")) continue;
         GateConceptD6 c = new GateConceptD6(); e.getValue().go(c);
         c.render(new File(dir, e.getKey() + ".png"), (int) (1600 * scale), (int) (1000 * scale), spp);
      }
   }
}
