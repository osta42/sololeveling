import java.io.File;

/**
 * Concept art for gate e2, the Unreaped Field, and its Lord, Old Straw (docs/gates/e2-unreaped-field.md).
 * Build and run: javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptE2.java
 * bash tools/preview-turn.sh java -Xmx1500m -cp <tmp> GateConceptE2 docs/shots/gates/worlds <scale> <samples>
 */
public class GateConceptE2 extends GateConcept {
   static final Mat
      STALK = mat(CLOTH, 0, .1, 0xb98a3a, 0xa87a30, 0xc99a48), EAR = mat(CLOTH, .04, .2, 0xe0b04c, 0xd09c3c, 0xeec468), EARD = mat(CLOTH, 0, .1, 0x94682a, 0x845a22, 0xa47634),
      EARTH = mat(ROCK, 0, .05, 0x6e4e30, 0x5f4229, 0x7c5a38), TRACK = mat(ROCK, 0, .05, 0x8a6840, 0x7a5b37, 0x99764b), STUB = mat(ROCK, 0, .05, 0xa98240, 0x967238, 0xb9924c),
      STRAWM = mat(CLOTH, 0, .1, 0xc79a48, 0xb48838, 0xd8ac5a), STRAWD = mat(CLOTH, 0, .05, 0x8a6830, 0x785a28, 0x9a763a), COATM = mat(CLOTH, 0, .05, 0x3c3a40, 0x333136, 0x47444c), COATD = mat(CLOTH, 0, .05, 0x2a282e, 0x232126, 0x332f38),
      PATCH = mat(CLOTH, 0, .05, 0x7a4638, 0x6b3c30, 0x8a5142), CORD = mat(CLOTH, 0, .05, 0x5c4a30, 0x4e3e28), POLE = mat(PLANK, 0, .1, 0x5a4630, 0x4c3b28, 0x68523a), WICK = mat(PLANK, 0, .1, 0x7a5a30, 0x684c28, 0x8c6a3a),
      BLADE = mat(METAL, 0, 1, 0xa8a49a, 0x98948a, 0xbab6aa), RUST = mat(METAL, 0, .5, 0x7a4c30, 0x6a4028), CROW = mat(CLOTH, 0, .5, 0x17161c, 0x101014, 0x201f28), EYE = mat(GLOW, 3.2, 0, 0xffc050), FACE = mat(CLOTH, 0, 0, 0x0e0b08, 0x0a0806),
      BLUE = mat(CLOTH, 0, .05, 0x4c5a6e, 0x424f61, 0x57677d), STONEW = mat(ROCK, 0, .1, 0x7e776c, 0x6f695f, 0x8d867a), CANVAS = mat(CLOTH, 0, .05, 0xb8a486, 0xa8957a, 0xc6b496);

   static double lane(double x, double z) {
      double m = 2.4 * Math.sin((z + 6) / 9.0) * Math.min(1, Math.max(0, (6 - z) / 10));
      return Math.min(Math.abs(x - m) - (z > -8 ? 5.4 : 4) - .5 * n2(x, z, 3, 4), Math.hypot(x, z + 34) - 11);
   }

   static double hill(int x, int z) {
      double d = Math.max(Math.abs(x) - 30, -z - 52);
      return d <= 0 ? 0 : Math.min(9, Math.floor(d / 6 + 1.5 * n2(x, z, 12, 3)));
   }

   /** Wheat: every plant a bent stalk, two leaves and a heavy ear. */
   void wheat(double x0, double x1, double z0, double z1, double step, int seed) {
      int i = 0;
      for (double x = x0; x < x1; x += step) for (double z = z0; z < z1; z += step) {
         i++;
         double px = x + step * hash(i, seed, 1), pz = z + step * hash(i, seed, 2), y = hill((int) Math.floor(px), (int) Math.floor(pz));
         if (lane(px, pz) < .2) continue;
         double h = 2.7 + 1.1 * hash(i, seed, 3) + .5 * n2(px, pz, 6, 8), a = .5 + 1.2 * hash(i, seed, 4), lx = Math.cos(a) * .32, lz = Math.sin(a) * .32, w = step > 1 ? .2 : .05;
         double[] f = v(px, y, pz), k = v(px + lx * .35, y + h * .62, pz + lz * .35), t = v(px + lx, y + h, pz + lz), e = v(px + lx * 2.3, y + h + .22, pz + lz * 2.3);
         if (step <= 1) limb(f, k, w, STALK);
         limb(k, t, w, STALK);
         limb(t, e, step > 1 ? .36 : .13, hash(i, seed, 5) < .22 ? EARD : EAR);
         if (step <= .75) { double b = hash(i, seed, 6) * 6.28; bar(mix(f, k, .5), v(px + Math.cos(b) * .5, y + h * .62, pz + Math.sin(b) * .5), v(-Math.sin(b), 0, Math.cos(b)), .1, .03, STALK); }
      }
   }

   void crow(double x, double y, double z, double turn, double s, boolean flies, int seed) {
      at(x, y, z, turn, s);
      bar(v(0, 5, -4), v(0, 7, 4), v(1, 0, 0), 4, 4, CROW); box(-1.6, 7, 3, 1.6, 10, 6.4, CROW); shard(v(0, 8.4, 6), v(0, 7.8, 9.6), 1.2, CROW); bar(v(0, 5.4, -3), v(0, 3.6, -9), v(1, 0, 0), 3, .8, CROW);
      if (flies) for (int k = -1; k <= 1; k += 2) { double up = 3 + 7 * hash(seed, k, 1); bar(v(k * 1.6, 7, 0), v(k * 8, 7 + up, 0), v(0, 0, 1), 6, .7, CROW); bar(v(k * 8, 7 + up, 0), v(k * 14, 6 + up * .6, -2), v(0, 0, 1), 4.4, .6, CROW); }
      else for (int k = -1; k <= 1; k += 2) { bar(v(k * 2, 7.6, 2), v(k * 2.6, 4.6, -7), v(0, 1, 0), 3.4, .8, CROW); limb(v(k, 4, 0), v(k, 0, .6), .5, CROW); }
      blocksAt(0, 0, 0, 0);
   }

   /** A scarecrow of the field, 1/16 of a block, on its post. */
   void mawkin(int seed, Mat coat, boolean bucket) {
      limb(v(0, 0, -1), v(0, 30, -1.4), 2, POLE);
      limb(v(-17, 25.6, -1), v(17, 24.4, -1), 1.8, POLE);
      bar(v(0, 12, 0), v(0, 26, .4), v(1, 0, 0), 10, 6, coat); bar(v(-1, 13, 0), v(-2, 5, 1), v(1, 0, 0), 11, 5.4, coat); bar(v(0, 24, 3.4), v(1, 11, 3.8), v(1, 0, 0), 2.6, .8, PATCH);
      for (int s = -1; s <= 1; s += 2) {
         limb(v(s * 4, 25, 0), v(s * 14, 24.6 + s, 0), 4.4, coat); bar(v(s * 9, 23.6, 0), v(s * 10, 16, .6), v(1, 0, 0), 8, 1, coat);
         for (int i = 0; i < 7; i++) limb(v(s * 13.6, 24.6 + s, 0), v(s * (17 + 2 * hash(seed, i, s)), 24.6 + s + 5 * (hash(i, seed, 3) - .6), 4 * (hash(i, seed, 4) - .5)), .8, STRAWM);
         for (int i = 0; i < 6; i++) limb(v(s * 2.4, 8, .4), v(s * (2 + 2.4 * hash(i, 5, seed)), 1 + 2 * hash(i, 6, seed), 2 * (hash(i, 7, seed) - .5)), 1, STRAWM);
      }
      limb(v(0, 25, 0), v(0, 29, .4), 3.4, STRAWM); box(-3.8, 27.6, -3.4, 3.8, 35, 3.8, CANVAS); limb(v(-2.4, 30, 4), v(2.6, 30.6, 4), .5, CORD);
      if (bucket) { lathe0(new double[][] {{4.8, 32}, {4.2, 40}, {.4, 40.2}}, 9, .7, RUST); } else { disc(v(0, 35, 0), v(.12, 1, .06), 8, 1, 7, STRAWD); disc(v(0, 37, 0), v(.12, 1, .06), 4.4, 4, 6, STRAWM); }
      for (int i = 0; i < 8; i++) { double a = i * .8; limb(v(Math.cos(a) * 3, 28, Math.sin(a) * 3), v(Math.cos(a) * 5.4, 25, Math.sin(a) * 5.4), .7, STRAWM); }
   }

   /** Old Straw, 1/16 of a block: on one post, the beam of a hay cart through his sleeves, for a head a sheaf under a winnowing basket. */
   void straw() {
      limb(v(1, -2, 0), v(0, 30, -1), 4.4, POLE); shard(v(1, 4, 0), v(1.4, -5, 0), 4.4, RUST); for (int i = 0; i < 4; i++) ring(v(.8, 7 + i * 1.4, 0), v(0, 1, 0), 2.6, .8, .9, 8, CORD, 0);
      // the coat hangs open; straw in it, bound in bundles
      for (int i = 0; i < 26; i++) { double a = i * 2.4, r = 6 * Math.sqrt((i + .5) / 26); limb(v(Math.cos(a) * r * .8, 47, Math.sin(a) * r * .5), v(Math.cos(a) * r * 1.3, 16 + 6 * hash(i, 1, 1), Math.sin(a) * r), 2.2, i % 3 == 0 ? STRAWD : STRAWM); }
      ring(v(0, 31, 0), v(0, 1, 0), 7, 1.4, 1.8, 14, CORD, 0); ring(v(0, 41, 0), v(0, 1, .1), 7.4, 1.2, 1.6, 14, CORD, 0);
      for (int s = -1; s <= 1; s += 2) {
         bar(v(s * 5.6, 50, 1), v(s * 9.6, 14, 4), v(.5, 0, s * -.9), 10, 1.2, COATM); bar(v(s * 6, 49, 4.6), v(s * 8.4, 33, 7.4), v(1, 0, 0), 5, 1, COATD); bar(v(s * 5, 48, -4), v(s * 7, 10, -6), v(1, 0, 0), 11, 1.2, COATD);
         for (int i = 0; i < 4; i++) bar(v(s * (4 + i * 2.6), 16 - i, 5.6 - i * 2.6), v(s * (4.4 + i * 3), 6 + 4 * hash(i, s, 9), 6.4 - i * 2.8), v(1, 0, 0), 2.6, .8, i % 2 == 0 ? COATM : COATD);
      }
      box(6.6, 22, 5.6, 12, 28, 7, PATCH); bar(v(-10, 21, 6.2), v(-8, 27, 6), v(1, 0, 0), 5, .8, BLUE);
      // the beam, and the sleeves on it
      limb(v(-37, 46.4, -1), v(36, 50.6, -1), 4, POLE); for (int s = -1; s <= 1; s += 2) { double y = 48.6 + s * 1.4; limb(v(s * 5, 48.5, 0), v(s * 27, y, 0), 9, COATM); limb(v(s * 14, y - .4, 0), v(s * 28, y, 0), 10, COATD); for (int i = 0; i < 5; i++) bar(v(s * (12 + i * 3.4), y - 3, .6), v(s * (12.6 + i * 3.4), y - 12 - 7 * hash(i, s, 4), 1.4), v(1, 0, 0), 3.8, .9, i % 2 == 0 ? COATM : COATD); disc(v(s * 28, y, 0), v(1, 0, 0), 5.8, 2, 6, COATD); }
      // one hand is a hay rake's, the other holds the scythe
      for (int i = 0; i < 9; i++) { double a = (i - 4) * .22; double[] p = v(-29, 47.2, 0), q = v(-37 - 3 * hash(i, 1, 2), 47 - 9 * Math.cos(a) * .6 - i % 2, 14 * Math.sin(a)), r = v(q[0] - 1, q[1] - 7, q[2] * 1.1 + 2); limb(p, q, 1.7, STRAWM); limb(q, r, 1.3, STRAWD); }
      double[] g = v(31, 49, 3), top = v(28, 88, -6), foot = v(35, 8, 10); limb(foot, top, 2.4, POLE); for (int i = 0; i < 6; i++) limb(v(28, 49.6, 0), v(33 + i % 2, 46 + i * 1.6, 5.6), 1.7, STRAWM);
      double[] last = v(28, 87, -6); for (int i = 1; i <= 9; i++) { double k = i / 9.0; double[] q = v(28 - 41 * k, 87 + 9 * Math.sin(k * 2.5) - 14 * k * k, -5 + 5 * k); bar(last, q, v(.1, 1, 0), 6.4 * (1.08 - k), .9, BLADE); bar(v(last[0], last[1] + 2.6 * (1.1 - k), last[2]), v(q[0], q[1] + 2.6 * (1.1 - k), q[2]), v(0, 1, 0), 1.2, 1.5, RUST); last = q; }
      ring(v(28, 86, -6), v(0, 1, .2), 2.6, 1, 2.6, 8, CORD, 0);
      // the head: a sheaf tied at the neck, its ears bent forward over nothing
      for (int i = 0; i < 40; i++) { double a = i * 2.4, r = 5.4 * Math.sqrt((i + .5) / 40), fx = Math.cos(a) * r, fz = Math.sin(a) * r; boolean front = fz > 1.5 && Math.abs(fx) < 3.8; double[] b = v(fx * .5, 50, fz * .5), m = v(fx * 1.15, 62 + (front ? 4 : 0), fz * 1.15), e = v(fx * 1.75, (front ? 64 : 58) - 5 * hash(i, 2, 2), fz * 1.8 + 1); if (!front) limb(b, m, 1.6, STRAWM); limb(m, e, 1.8, i % 4 == 0 ? EARD : EAR); }
      box(-4, 53, -2, 4, 63, 3.6, FACE); for (int s = -1; s <= 1; s += 2) box(s * 1.9 - .5, 58.6, 3.4, s * 1.9 + .5, 60, 4.2, EYE); ring(v(0, 51.6, 0), v(0, 1, 0), 4.4, 1.5, 2.2, 10, CORD, 0);
      // a winnowing basket for a hat, its bottom broken out
      double[][] h = {{15, 63}, {13.4, 65.4}, {9.4, 67}, {8.4, 73}, {7, 76}}; for (int i = 0; i + 1 < h.length; i++) for (int k = 0; k < 16; k++) { double a = Math.PI * 2 * (k + (i & 1) * .5) / 16, c = Math.cos(a), q = Math.sin(a), t = .5 * c; if (i == 3 && k % 5 == 2) continue; bar(v(c * h[i][0], h[i][1] + t * 3, q * h[i][0]), v(c * h[i + 1][0], h[i + 1][1] + t * 3, q * h[i + 1][0]), v(-q, 0, c), 2 * Math.PI * h[i][0] / 16 * 1.1, 1, (k + i) % 3 == 0 ? STRAWD : WICK); }
      for (int i = 0; i < 9; i++) limb(v(3 * Math.cos(i), 72, 3 * Math.sin(i)), v(6.5 * Math.cos(i * 1.3), 79 + 4 * hash(i, 4, 4), 6 * Math.sin(i * 1.3)), .9, STRAWM);
   }

   void mill(double x, double y, double z, double turn) {
      blocksAt(x, y, z, turn); double[][] p = {{6, 0}, {5.4, 6}, {4.6, 13}, {4, 18}};
      lathe(x, z, new double[][] {{6, y}, {5.4, y + 6}, {4.6, y + 13}, {4, y + 18}}, 12, .8, STONEW); lathe(x, z, new double[][] {{4.8, y + 18}, {3.6, y + 21}, {.4, y + 23}}, 10, .7, POLE);
      blocksAt(x, y, z, turn); for (int i = 0; i < 4; i++) { double a = .5 + i * Math.PI / 2, c = Math.cos(a), q = Math.sin(a); limb(v(0, 18, 5), v(c * 13, 18 + q * 13, 5.4), .5, POLE); for (int k = 2; k < 12; k++) { if (hash(i, k, 5) < .3) continue; double r = k; bar(v(c * r, 18 + q * r, 5.4), v(c * r - q * 2.8, 18 + q * r + c * 2.8, 5.6), v(c, q, 0), .8, .12, CANVAS); } }
      blocksAt(0, 0, 0, 0);
   }

   void field() {
      land(-80, 80, -110, 24, GateConceptE2::hill, (x, z, y) -> { double l = lane(x + .5, z + .5); return l < .4 ? n2(x, z, 4, 6) > .6 ? STUB : TRACK : EARTH; });
      blocksAt(0, 0, 0, 0);
      wheat(-14, 14, -10, 17, .42, 1); wheat(-28, -14, -20, 12, .8, 2); wheat(14, 28, -20, 12, .8, 3); wheat(-14, 14, -26, -10, .6, 4); wheat(-46, 48, -56, -20, 1.7, 5); wheat(-78, 78, -108, -56, 2.6, 6);
      mill(-31, 5, -62, 18);
      // the threshing floor: its great pole, and the coats round it
      disc(v(0, .05, -34), v(0, 1, 0), 10.6, .14, 9, STONEW);
      limb(v(0, 0, -42), v(0, 15, -42), .55, POLE); limb(v(-3.4, 12.6, -42), v(3.4, 12.9, -42), .4, POLE);
      for (int i = 0; i < 4; i++) crow(-3 + i * 1.7, 12.9, -42, 40 * i, .1, false, i);
      heaven = d -> { double c = cloud(d, 1.1, 23); double[] a = grade(d[1], 0xffc26a, 0xd89060, 0x6a6684, 1.05); double low = Math.exp(-Math.pow((d[1] - .04) / .11, 2)); double k = .82 + .7 * c * c; return v(a[0] * k + low * .5, a[1] * k + low * .3, a[2] * k + low * .06); };
   }

   public static void main(String[] args) throws Exception {
      File dir = new File(args[0]); dir.mkdirs();
      double scale = Double.parseDouble(args[1]); int spp = Integer.parseInt(args[2]);
      GateConceptE2 c = new GateConceptE2();
      c.field();
      c.at(2.5, 0, -1.6, -16, 2); c.straw(); c.blocksAt(0, 0, 0, 0);
      c.at(-4.6, 0, 1.6, 34, 1.25); c.mawkin(1, BLUE, true); c.at(5, 0, -17, -40, 1.25); c.mawkin(2, PATCH, false); c.at(-3.6, 0, -20, 175, 1.25); c.mawkin(3, COATM, false); c.blocksAt(0, 0, 0, 0);
      c.crow(-5.3, 2.03, 1.9, 120, .09, false, 1); for (int i = 0; i < 15; i++) c.crow(-13 + 22 * hash(i, 1, 7), 11 + 10 * hash(i, 2, 7), -16 - 22 * hash(i, 3, 7), 360 * hash(i, 4, 7), .17, true, i);
      for (int i = 0; i < 260; i++) c.box(-9 + 18 * hash(i, 1, 9), .3 + 7 * hash(i, 2, 9), -12 + 20 * hash(i, 3, 9), -8.95 + 18 * hash(i, 1, 9), .34 + 7 * hash(i, 2, 9), -11.9 + 20 * hash(i, 3, 9), EAR);
      c.hunterAt(-1.5, 0, 9.4, 12);
      c.sun(-60, 62, -210, 0xffb458, 2.5); c.sun(60, 110, 90, 0xffd8b0, .5); c.light(-6, 9, 14, 0xffe4c0, 210, 2);
      c.eye = v(-2.6, 2.5, 15.4); c.look = v(.6, 11.5, -20); c.fov = 74; c.ambient = v(.27, .22, .2); c.fog = v(.9, .62, .32); c.fogDepth = 250; c.exposure = 1.02;
      c.render(new File(dir, "e2-unreaped-field.png"), (int) (1600 * scale), (int) (1000 * scale), spp);
   }
}
