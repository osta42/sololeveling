import java.io.File;

/**
 * Concept art for gate e7, The Blank Page, and its Lord, the Blot (docs/gates/e7-blank-page.md).
 * Build and run: javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptE7.java
 * bash tools/preview-turn.sh java -Xmx1500m -cp <tmp> GateConceptE7 docs/shots/gates/worlds <scale> <samples> [figure]
 */
public class GateConceptE7 extends GateConcept {
   /** Paper, ink that has dried, ink that is wet, what shines on it, and the grey of thinned ink. */
   static final Mat SHEET = mat(CLOTH, .16, 0, 0xf6f1e4, 0xf3eee0, 0xf9f5ea), FILL = mat(CLOTH, .2, 0, 0xfaf7ee), DRY = mat(CLOTH, 0, 0, 0x26242a, 0x201e24), WET = mat(METAL, 0, 1, 0x08080c, 0x0b0b10), GLINT = mat(GLOW, 1.1, 0, 0xffffff), THIN = mat(CLOTH, .02, 0, 0x8d8a8c), NIB = mat(METAL, .05, 1, 0xc8c8cc, 0xb4b4ba), CHALK = mat(GLOW, .9, 0, 0xf8f6f0);

   // ---------------------------------------------------------------- drawing by hand

   static double[] add(double[] a, double[] b, double k) { return v(a[0] + b[0] * k, a[1] + b[1] * k, a[2] + b[2] * k); }

   /** One stroke: it wavers, swells in its middle and goes a little past its end. */
   void stroke(double[] a, double[] b, double w, int seed, Mat m) {
      double[] d = sub(b, a); double far = Math.sqrt(dot(d, d)); if (far < 1e-6) return;
      double[] n = norm(cross(Math.abs(d[1]) > .8 * far ? v(1, 0, 0) : v(0, 1, 0), d)), u = norm(cross(d, n));
      int k = far < w * 14 ? 1 : far < w * 45 ? 2 : 4; double over = Math.min(w * 1.8, far * .06), wob = Math.min(w * .9, far * .03);
      double[] p = add(a, d, -over / far * hash(seed, 1, 5));
      for (int i = 1; i <= k; i++) {
         double t = i / (double) k; double[] q = i == k ? add(b, d, over / far * hash(seed, 2, 5)) : add(add(add(a, d, t), n, wob * (2 * hash(seed, i, 6) - 1)), u, wob * (2 * hash(seed, i, 7) - 1));
         limb(p, q, w * (k == 1 ? 1 : .72 + .5 * Math.sin(Math.PI * (t - .5 / k)) + .2 * hash(seed, i, 8)), m); p = q;
      }
   }

   /** A solid of paper with its edges drawn round it. */
   void drawn(double x0, double y0, double z0, double x1, double y1, double z1, double w, int seed) {
      double e = w * .35; box(x0 + e, y0, z0 + e, x1 - e, y1 - e, z1 - e, FILL);
      double[] xs = {x0, x1}, ys = {y0, y1}, zs = {z0, z1};
      for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) { int s = seed * 13 + i * 2 + j; stroke(v(x0, ys[i], zs[j]), v(x1, ys[i], zs[j]), w, s, DRY); stroke(v(xs[i], y0, zs[j]), v(xs[i], y1, zs[j]), w, s + 4, DRY); stroke(v(xs[i], ys[j], z0), v(xs[i], ys[j], z1), w, s + 8, DRY); }
   }

   /** Shading: strokes side by side from a, each going along d, spread along e. */
   void hatch(double[] a, double[] d, double[] e, int n, double w, int seed) {
      for (int i = 0; i < n; i++) { double t = (i + .5) / n; double[] p = add(add(a, e, t), d, .12 * hash(seed, i, 9)); stroke(p, add(p, d, .7 + .3 * hash(seed, i, 10)), w, seed + i, DRY); }
   }

   /** Bricks here and there on a wall that runs along d. */
   void bricks(double[] a, double[] d, double high, double wide, int n, double w, int seed) {
      for (int i = 0; i < n; i++) { double u = hash(seed, i, 11), y = Math.floor(hash(seed, i, 12) * high / .8) * .8 + .3; double[] p = add(v(a[0], a[1] + y, a[2]), d, u * (wide - 1)); double[] q = add(p, d, .9); stroke(p, q, w, i, DRY); stroke(p, v(p[0], p[1] + .5, p[2]), w, i + 3, DRY); if (i % 2 == 0) stroke(v(p[0], p[1] + .5, p[2]), v(q[0], q[1] + .5, q[2]), w, i + 5, DRY); }
   }

   static double level(int x, int z) { return z < -4 ? 2 : z < -1 ? 1 : 0; }

   void place() {
      land(-46, 46, -58, 30, (x, z) -> level(x, z), (x, z, y) -> {
         double pool = Math.hypot(x + .5 - 2, z + .5 + 15) - 1.2 * Math.sin(Math.atan2(z + 15, x - 2) * 5);
         return y == 0 && pool < 3.4 && z < -4 ? WET : SHEET; });
      blocksAt(0, 0, 0, 0);
      // steps in the ground, drawn along
      for (int z : new int[] {-1, -4}) for (int x = -46; x < 46; x += 5) stroke(v(x, level(0, z - 1) + .02, z + .02), v(x + 5, level(0, z - 1) + .02, z + .02), .11, x * 3 + z, DRY);
      for (int i = 0; i < 40; i++) { double x = -44 + i * 2.3; hatch(v(x, 0 + .95, -.96), v(.35, -.8, 0), v(1.1, 0, 0), 3, .045, i * 5); hatch(v(x, 1.95, -3.96), v(.35, -.8, 0), v(1.1, 0, 0), 3, .045, i * 7); }
      // the path: two lines that do not quite agree, and stones between them
      double[] l = null, r = null; for (int i = 0; i <= 14; i++) { double z = 24 - i * 2.1, x = 1.5 + 2.2 * Math.sin(z * .2), y = level(0, (int) Math.floor(z)) + .04; double[] a = v(x - 1.7, y, z), b = v(x + 1.6 + .3 * Math.sin(i), y, z); if (l != null) { stroke(l, a, .1, i, DRY); stroke(r, b, .09, i + 40, DRY); } l = a; r = b; for (int k = 0; k < 2; k++) ringed(v(x - 1 + 2 * hash(i, k, 3), y, z + 1.5 * hash(i, k, 4)), .22 + .16 * hash(i, k, 5), i * 3 + k); }
      // tufts, where the page has got that far
      for (int i = 0; i < 420; i++) { double x = (hash(i, 1, 31) - .5) * 70, z = 16 - 52 * hash(i, 2, 31); if (Math.abs(x - 1.5) < 3.4 || z < -30 || Math.hypot(x - 2, z + 15) < 6.5) continue; double y = level(0, (int) Math.floor(z)); for (int k = 0; k < 3; k++) stroke(v(x + k * .16, y, z), v(x + (k - 1) * .28 + .16, y + .42 + .2 * hash(i, k, 6), z), .045, i + k, DRY); }
      castle(); cottage(-19, 0, -1.6 + 0); tree(17, 0, 1.5, 1); tree(-26, 2, -13, 3); tree(28, 2, -12, 5); bottle(); hills(); up();
      // the line he is drawing: at its old end a wall, at his pen still running
      wall();
   }

   void ringed(double[] c, double r, int seed) { int n = 7; for (int i = 0; i < n; i++) { double a = Math.PI * 2 * i / n, b = Math.PI * 2 * (i + 1.1) / n, q = r * (.85 + .3 * hash(seed, i, 2)); limb(v(c[0] + Math.cos(a) * q, c[1], c[2] + Math.sin(a) * q * .8), v(c[0] + Math.cos(b) * r, c[1], c[2] + Math.sin(b) * r * .8), .06, DRY); } }

   void castle() {
      double z = -42, y = 2;
      // the half that was finished
      box(-14, y, z - 5, 1, y + 12, z, FILL); box(-20, y, z - 7, -11, y + 22, z + 2, FILL); box(-9, y, z - 6, -4, y + 17, z + 1, FILL);
      drawn(-20, y, z - 7, -11, y + 22, z + 2, .3, 1); drawn(-9, y, z - 6, -3, y + 17, z + 1, .26, 2); drawn(-14, y, z - 5, 2, y + 12, z, .24, 3);
      for (int i = 0; i < 5; i++) drawn(-20.4 + i * 2.2, y + 22, z + .6, -19 + i * 2.2, y + 23.8, z + 2.4, .18, 20 + i); for (int i = 0; i < 4; i++) drawn(-9.3 + i * 1.8, y + 17, z - .2, -8.2 + i * 1.8, y + 18.4, z + 1.4, .16, 30 + i); for (int i = 0; i < 6; i++) drawn(-10.6 + i * 2.2 + 8, y + 12, z - 1, -9.4 + i * 2.2 + 8, y + 13.4, z + .2, .16, 40 + i);
      // a roof with its slates
      for (int k = 0; k < 11; k++) { double w = 5.4 * (1 - k / 11.0); box(-15.5 - w, y + 23.6 + k, z - 2.5 - w, -15.5 + w, y + 24.7 + k, z - 2.5 + w, FILL); stroke(v(-15.5 - w, y + 23.6 + k, z - 2.5 + w + .05), v(-15.5 + w, y + 23.6 + k, z - 2.5 + w + .05), .13, 60 + k, DRY); for (int q = 0; q < 8 - k * .7; q++) stroke(v(-15.5 - w + (q + .5 * (k % 2)) * 1.3, y + 23.6 + k, z - 2.4 + w), v(-15.5 - w + (q + .5 * (k % 2)) * 1.3, y + 24.5 + k, z - 2.5 + w), .08, q + k * 9, DRY); }
      stroke(v(-21, y + 23.4, z + 3), v(-15.5, y + 36, z - 2.5), .3, 71, DRY); stroke(v(-10, y + 23.4, z + 3), v(-15.5, y + 36, z - 2.5), .3, 72, DRY); stroke(v(-15.5, y + 35, z - 2.5), v(-15.5, y + 40, z - 2.5), .16, 73, DRY); box(-15.4, y + 37.6, z - 2.6, -11.6, y + 39.6, z - 2.4, DRY);
      bricks(v(-19.8, y, z + 2.12), v(1, 0, 0), 21, 8.6, 34, .09, 5); bricks(v(-8.8, y, z + 1.12), v(1, 0, 0), 16, 5.6, 16, .09, 6); bricks(v(-2.8, y, z + .12), v(1, 0, 0), 11, 4.6, 14, .09, 7);
      for (double[] w : new double[][] {{-17, 14, 2.1}, {-14, 14, 2.1}, {-15.5, 6, 2.1}, {-6, 11, 1.1}, {-6, 5, 1.1}}) { box(w[0] - .6, y + w[1], z + w[2] - .3, w[0] + .6, y + w[1] + 2.6, z + w[2] + .1, DRY); stroke(v(w[0] - .9, y + w[1] - .1, z + w[2] + .1), v(w[0] + .9, y + w[1] - .1, z + w[2] + .1), .14, (int) w[0], DRY); }
      hatch(v(-12.6, y + 1, z + 2.14), v(1.4, 1.8, 0), v(0, 19, 0), 38, .08, 8); hatch(v(-4.4, y + 1, z + 1.14), v(1.2, 1.5, 0), v(0, 14, 0), 28, .08, 9);
      // the gate in the middle, black, and then the half that is only thought of
      box(-1.8, y, z + .02, 3.4, y + 5.6, z + .2, DRY); disc(v(.8, y + 5.6, z + .1), v(0, 0, 1), 2.6, .2, 10, DRY); for (int i = 0; i < 9; i++) { double a = Math.PI * i / 8; stroke(v(.8 + 2.9 * Math.cos(a), y + 5.6 + 2.9 * Math.sin(a), z + .24), v(.8 + 3.8 * Math.cos(a), y + 5.6 + 3.8 * Math.sin(a), z + .24), .1, i, DRY); }
      for (int i = 0; i < 5; i++) { double x = 2 + i * 2.1, h = 11 - i * 2.3; if (h > 1) { box(x, y, z - 4, x + 2.1, y + h, z - .1, FILL); stroke(v(x, y + h, z), v(x + 2.1, y + h, z), .15, i, DRY); stroke(v(x + 2.1, y + h, z), v(x + 2.1, y + h - 2.3, z), .15, i + 9, DRY); } }
      double g = .1; stroke(v(2, y + 12, z), v(30, y + 12, z), g, 81, THIN); stroke(v(2, y, z), v(30, y, z), g, 82, THIN); for (double x : new double[] {12, 14, 22, 24}) stroke(v(x, y - 1, z), v(x, y + 27 + x * .2, z), g, (int) x, THIN); stroke(v(10, y + 22, z), v(27, y + 22, z), g, 84, THIN); stroke(v(11, y + 21, z), v(18.5, y + 38, z), g, 85, THIN); stroke(v(25.5, y + 21, z), v(17.5, y + 38, z), g, 86, THIN); stroke(v(14, y, z), v(24, y + 22, z), g * .7, 87, THIN); stroke(v(22, y, z), v(12, y + 22, z), g * .7, 88, THIN); stroke(v(-26, y + 23.6, z), v(34, y + 23.6, z), g * .8, 89, THIN);
      ring(v(18, y + 14, z), v(0, 0, 1), 3, .1, .1, 22, THIN, 0);
   }

   void cottage(double x, double y, double z) {
      drawn(x - 4, y, z - 3.4, x + 3.4, y + 4.4, z + 3, .17, 101);
      for (int k = 0; k < 6; k++) { double w = 3.8 * (1 - k / 6.0) + .3; box(x - 4.6, y + 4.3 + k * .7, z - .2 - w, x + 4, y + 5.05 + k * .7, z - .2 + w, FILL); stroke(v(x - 4.6, y + 4.3 + k * .7, z - .2 + w + .04), v(x + 4, y + 4.3 + k * .7, z - .2 + w + .04), .1, 110 + k, DRY); for (int q = 0; q < 9; q++) stroke(v(x - 4.4 + (q + .5 * (k % 2)) * .95, y + 4.3 + k * .7, z - .15 + w), v(x - 4.4 + (q + .5 * (k % 2)) * .95, y + 4.9 + k * .7, z - .2 + w), .06, q * 7 + k, DRY); for (int e = -1; e <= 1; e += 2) stroke(v(x + (e < 0 ? -4.62 : 4.02), y + 4.2 + k * .7, z - .2 + w), v(x + (e < 0 ? -4.62 : 4.02), y + 4.9 + k * .7, z - .2 + w * .85), .14, k + e, DRY); }
      stroke(v(x - 4.7, y + 8.6, z - .2), v(x + 4.1, y + 8.6, z - .2), .16, 120, DRY); drawn(x + 1.4, y + 6.4, z - 2, x + 2.6, y + 9.8, z - 1, .12, 121);
      double sx = x + 2, sy = y + 10; double[] p = v(sx, sy, z - 1.5); for (int i = 1; i < 16; i++) { double a = i * .8; double[] q = v(sx + .5 * i * .35 + (.4 + i * .06) * Math.cos(a), sy + i * .42 + (.4 + i * .05) * Math.sin(a), z - 1.5); limb(p, q, .1, DRY); p = q; }
      box(x + 1, y, z + 2.9, x + 2.5, y + 2.6, z + 3.1, DRY); box(x + 1.14, y, z + 3.02, x + 2.36, y + 2.45, z + 3.16, FILL); for (int i = 0; i < 3; i++) stroke(v(x + 1.4 + i * .35, y + .1, z + 3.18), v(x + 1.4 + i * .35, y + 2.4, z + 3.18), .05, i, DRY); disc(v(x + 2.15, y + 1.2, z + 3.2), v(0, 0, 1), .1, .1, 4, DRY);
      drawn(x - 2.6, y + 1.5, z + 2.95, x - .8, y + 3.1, z + 3.12, .1, 125); stroke(v(x - 1.7, y + 1.5, z + 3.2), v(x - 1.7, y + 3.1, z + 3.2), .08, 1, DRY); stroke(v(x - 2.6, y + 2.3, z + 3.2), v(x - .8, y + 2.3, z + 3.2), .08, 2, DRY);
      hatch(v(x + 3.46, y + .4, z + 2.6), v(0, 1.5, -1), v(0, 0, -5), 18, .05, 7); bricks(v(x - 3.8, y, z + 3.08), v(1, 0, 0), 3.6, 4.6, 7, .05, 8);
      for (int i = 0; i < 9; i++) { double fx = x + 5 + i * 1.05, h = 1.3 + .12 * Math.sin(i * 2); drawn(fx, y, z + 3.6, fx + .4, y + h, z + 3.75, .07, 140 + i); limb(v(fx, y + h, z + 3.7), v(fx + .2, y + h + .28, z + 3.7), .07, DRY); limb(v(fx + .4, y + h, z + 3.7), v(fx + .2, y + h + .28, z + 3.7), .07, DRY); } for (double h : new double[] {.45, .95}) stroke(v(x + 4.6, y + h, z + 3.85), v(x + 14.6, y + h, z + 3.85), .1, (int) (h * 9), DRY);
   }

   void tree(double x, double y, double z, int seed) {
      double[] f = v(x, y, z); for (int e = -1; e <= 1; e += 2) { stroke(v(x + e * .9, y, z + .3), v(x + e * .45, y + 2.4, z + .2), .16, seed + e, DRY); stroke(v(x + e * .45, y + 2.4, z + .2), v(x + e * .6, y + 5, z), .16, seed + e + 3, DRY); } box(x - .5, y, z - .5, x + .5, y + 5, z + .1, FILL); hatch(v(x + .05, y + .3, z + .16), v(.35, .5, 0), v(0, 4, 0), 12, .06, seed);
      double[][] c = {{0, 6.6, 0, 3.2}, {-2.6, 6, .3, 2.2}, {2.7, 6.2, .2, 2.3}, {-1.2, 8.8, 0, 2.4}, {1.6, 8.9, .1, 2.2}};
      for (int q = 0; q < c.length; q++) { double[] m = v(x + c[q][0], y + c[q][1], z + c[q][2]); double r = c[q][3]; for (int k = -3; k <= 3; k++) { double h = k / 3.4 * r, w = Math.sqrt(r * r - h * h) * .93; disc(v(m[0], m[1] + h, m[2]), v(0, 1, 0), w, r / 3.4, 6, FILL); }
         // a crown is one restless line, looped round and round
         int n = 15; double[] p = null; for (int i = 0; i <= n; i++) { double a = Math.PI * 2 * i / n; double[] o = v(m[0] + r * 1.02 * Math.cos(a), m[1] + r * 1.02 * Math.sin(a), m[2] + r * .28); if (p != null) { double[] mid = add(mix(p, o, .5), v(Math.cos(a - .2), Math.sin(a - .2), 0), r * .2); limb(p, mid, .13, DRY); limb(mid, o, .13, DRY); } p = o; }
         for (int i = 0; i < 5; i++) { double a = -.9 + .32 * i, rr = r * .62; double[] s = v(m[0] + rr * Math.cos(a), m[1] + rr * Math.sin(a), m[2] + r * .82); limb(s, v(s[0] - .35, s[1] + .34, s[2] + .06), .08, DRY); limb(v(s[0] - .35, s[1] + .34, s[2] + .06), v(s[0] + .05, s[1] + .6, s[2]), .08, DRY); } }
   }

   /** The bottle he came out of, on its side. */
   void bottle() {
      double x = 18, y = 5.2, z = -21; double[] d = norm(v(-1, -.12, .28));
      for (int i = 0; i < 6; i++) { double[] c = add(v(x, y, z), d, -1.4 + i * 1.05); disc(c, d, 3.4, 1.06, 10, i < 3 ? FILL : WET); ring(add(c, d, .5), d, 3.45, .13, .13, 26, DRY, 0); }
      double[] n = add(v(x, y, z), d, 4.6); disc(n, d, 2, 1.4, 9, FILL); ring(add(n, d, -.6), d, 2.05, .2, .2, 18, DRY, 0); disc(add(n, d, 1), d, 2.4, .7, 9, FILL); ring(add(n, d, 1.4), d, 2.45, .16, .16, 20, DRY, 0); ring(add(n, d, .7), d, 2.45, .16, .16, 20, DRY, 0); disc(add(n, d, 1.42), d, 1.6, .1, 9, WET);
      double[] s = add(n, d, 1.5), p = v(s[0], s[1] - .9, s[2]); for (int i = 1; i <= 8; i++) { double t = i / 8.0; double[] q = v(s[0] - 1.6 * t, s[1] - .9 - (s[1] - 3) * t * t, s[2] + .5 * t); bar(p, q, v(0, 0, 1), 1.9 + .5 * t, .7, WET); p = q; } for (int i = 0; i < 3; i++) limb(v(s[0] - .3 - i * .4, s[1] - 1 - i * .6, s[2] + 1.1), v(s[0] - .8 - i * .4, s[1] - 1.9 - i * .6, s[2] + 1.2), .1, GLINT);
      box(p[0] - 5, 2, p[2] - 1.4, p[0] + .6, 2.1, p[2] + 1.4, WET);
   }

   void hills() {
      for (int q = 0; q < 4; q++) { double z = -66 - q * 20, base = 4 + q * 6; double[] p = null; for (int i = 0; i <= 76; i++) { double x = -170 + i * 4.5, h = base + (13 + q * 4) * n2(x, 3, 24 + q * 6, 50 + q) + 9 * n2(x, 9, 9, 70 + q); double[] o = v(x, h, z); part(x - 2.3, -8, z - 1.4, x + 2.3, h - .1, z - 1, FILL); if (p != null) { limb(p, o, .34 - q * .05, q < 2 ? DRY : THIN); if (hash(i, q, 4) > .35) stroke(v(o[0], o[1] - .8, o[2] + .1), v(o[0] + 1.6, o[1] - 5 - 4 * hash(i, q, 5), o[2] + .1), .14, i + q, q < 2 ? DRY : THIN); if (hash(i, q, 6) > .6) stroke(v(o[0] + 1.6, o[1] - 1.8, o[2] + .1), v(o[0] + 3, o[1] - 6, o[2] + .1), .12, i + q, q < 2 ? DRY : THIN); } p = o; } }
   }

   void up() {
      // a sun like a child draws it, and clouds in three goes
      double[] c = v(44, 62, -118); double[] p = null; for (int i = 0; i < 64; i++) { double a = i * .42, r = 9.4 + .5 * Math.sin(i) - (i > 40 ? (i - 40) * .34 : 0); double[] q = v(c[0] + r * Math.cos(a), c[1] + r * Math.sin(a), c[2]); if (p != null) limb(p, q, .42, DRY); p = q; } for (int i = 0; i < 16; i++) { double a = Math.PI * 2 * i / 16, o = 16 + 3 * (i & 1); stroke(v(c[0] + 12 * Math.cos(a), c[1] + 12 * Math.sin(a), c[2]), v(c[0] + o * Math.cos(a), c[1] + o * Math.sin(a), c[2]), .5, i, DRY); }
      double[][] cl = {{-58, 60, -120, 1.5}, {-8, 82, -130, 1.8}, {-92, 40, -125, 1.2}, {86, 38, -128, 1.3}}; for (double[] k : cl) { double[] q0 = null; double[] bumps = {5, 7, 8, 6, 5}; double x = k[0] - 14 * k[3]; for (int b = 0; b < 5; b++) { double r = bumps[b] * k[3] * .62; for (int i = 0; i <= 9; i++) { double a = Math.PI * (1 - i / 9.0); double[] q = v(x + r + r * Math.cos(a), k[1] + r * .9 * Math.sin(a), k[2]); if (q0 != null) limb(q0, q, .42, DRY); q0 = q; } x += r * 1.75; } stroke(v(k[0] - 14 * k[3], k[1], k[2]), v(x, k[1] - .4, k[2]), .4, 3, DRY); stroke(v(k[0] - 9 * k[3], k[1] - 2.2, k[2]), v(x - 8, k[1] - 2.4, k[2]), .28, 4, THIN); }
      for (int i = 0; i < 9; i++) { double x = -34 + 9 * i + 6 * hash(i, 1, 9), y = 46 + 12 * hash(i, 2, 9), z = -100; for (int e = -1; e <= 1; e += 2) { limb(v(x, y, z), v(x + e * 1.4, y + 1.1, z), .24, DRY); limb(v(x + e * 1.4, y + 1.1, z), v(x + e * 2.9, y + .5, z), .2, DRY); } }
   }

   void wall() {
      for (int i = 0; i < 9; i++) { double a = Math.toRadians(198 - i * 15), x = 2.4 + 8.4 * Math.cos(a), z = -13.4 + 6.4 * Math.sin(a) + 1.4; at(x, 2, z, -Math.toDegrees(a) + 90, 1); if (i < 5) dryWall(i); else wetWall(i, 1 - (i - 5) * .16); }
   }

   /** Finished: stones, neatly drawn, that nothing cuts. */
   void dryWall(int seed) { box(-8.6, 0, -2.4, 8.6, 38, 2.4, FILL); for (int k = 0; k < 6; k++) { double y = k * 6.4; for (int f = -1; f <= 1; f += 2) { stroke(v(-8.6, y, f * 2.6), v(8.6, y, f * 2.6), .8, seed * 7 + k, DRY); double o = k % 2 == 0 ? -1 : 4; stroke(v(o, y, f * 2.6), v(o, y + 6.4, f * 2.6), .7, seed + k * 3, DRY); if (k % 3 == seed % 3) hatch(v(o + 1, y + 1, f * 2.65), v(2, 3.6, 0), v(3.4, 0, 0), 3, .35, seed + k); } } for (int f = -1; f <= 1; f += 2) stroke(v(-8.6, 38.4, f * 2.4), v(8.6, 38.4, f * 2.4), 1.2, seed + 50, DRY); }

   /** Still running: one broad, shining stroke, that a blade goes through. */
   void wetWall(int seed, double high) { double h = 40 * high; for (int k = 0; k < 5; k++) { double x = -7 + k * 3.5, y = h * (.86 + .2 * hash(seed, k, 3)); bar(v(x, 0, 0), v(x + .8, y, .6 * Math.sin(k)), v(1, 0, 0), 4.4, 5.6 + 1.6 * hash(seed, k, 4), WET); disc(v(x + .8, y, 0), v(0, 0, 1), 2.4, 5.6, 5, WET); if (k % 2 == 0) { limb(v(x - .6, y * .82, 3.7), v(x - .6, y * (.4 + .2 * hash(seed, k, 5)), 3.8), .9, GLINT); limb(v(x + .6, y * .8, 3.7), v(x + .6, y * .7, 3.8), .6, GLINT); } limb(v(x, y * .5, 3.4), v(x, y * .22, 3.8), 1.5, WET); disc(v(x, y * .2, 3.8), v(0, 0, 1), 1.3, 1.6, 4, WET); } disc(v(0, .3, 1), v(0, 1, 0), 12, .7, 8, WET); }

   // ---------------------------------------------------------------- the Blot: sixty units to the tip

   void blot() {
      double[][] pr = {{0, 13.5}, {1.6, 14.5}, {3, 12}, {6, 10.6}, {10, 11}, {15, 12}, {20, 12.2}, {25, 11.6}, {30, 10.4}, {35, 9}, {40, 7.5}, {45, 6}, {50, 4.5}, {55, 3}, {60, 1.7}};
      for (int i = 0; i + 1 < pr.length; i++) { double h = pr[i + 1][0] - pr[i][0], y = (pr[i][0] + pr[i + 1][0]) / 2, sw = y > 38 ? (y - 38) * (y - 38) * .013 : 0; int cut = Math.max(1, (int) Math.round(h / 2.5)); for (int k = 0; k < cut; k++) { double t = (k + .5) / cut; disc(v(sw, pr[i][0] + h * t, -sw * .2), v(sw * .06, 1, 0), pr[i][1] + (pr[i + 1][1] - pr[i][1]) * t, h / cut * 1.05, 9, WET); } }
      double[] p = v(5.8, 59, -1.2); for (int k = 0; k < 3; k++) { double[] q = v(p[0] + 1.6, p[1] + 1.8 - k * 1.2, p[2]); limb(p, q, 2.8 - k * .7, WET); p = q; }
      for (int i = 0; i < 9; i++) { double a = i * .7 + .2, r = 13 + 4.5 * hash(i, 1, 81); disc(v(Math.cos(a) * r, .6, Math.sin(a) * r), v(0, 1, 0), 2 + 2.2 * hash(i, 2, 81), 1.2, 5, WET); }
      for (int i = 0; i < 12; i++) { double a = i * .53, r = 12.2, y = 17 + 7 * hash(i, 3, 81); limb(v(Math.cos(a) * r, y, Math.sin(a) * r), v(Math.cos(a) * 12.4, y - 5 - 5 * hash(i, 4, 81), Math.sin(a) * 12.4), 1.5, WET); disc(v(Math.cos(a) * 12.5, y - 5.6 - 5 * hash(i, 4, 81), Math.sin(a) * 12.5), v(Math.cos(a), 0, Math.sin(a)), 1.25, 1.8, 4, WET); }
      // two holes in him where the paper shows: that is his face
      disc(v(-3.6, 33.4, 9), v(-.2, .12, 1), 2.7, 1.4, 8, CHALK); bar(v(-3.8, 31.4, 9.3), v(-3.5, 36.6, 8.6), v(1, 0, 0), 3.4, 1.4, CHALK); disc(v(3.9, 32.6, 9), v(.2, .12, 1), 2.1, 1.4, 8, CHALK); disc(v(-3.1, 32.8, 9.9), v(-.2, .1, 1), .9, 1, 5, WET); disc(v(3.5, 32.2, 9.8), v(.2, .1, 1), .8, 1, 5, WET);
      double[][] m = {{-6.4, 24.6}, {-4.6, 22}, {-3, 24}, {-1.3, 21}, {.4, 23.4}, {2.2, 20.8}, {3.8, 23.4}, {5.6, 21.8}, {7, 25}}; for (int i = 0; i + 1 < m.length; i++) limb(face(m[i]), face(m[i + 1]), 1, CHALK);
      // what he has gone over, scratched white on his skin: a house, a fish, a flower
      for (double[][] w : new double[][][] {{{-6, 9}, {-6, 14}, {-3.4, 17}, {-1, 14}, {-1, 9}, {-6, 9}}, {{3, 12}, {5, 14}, {8, 13}, {9.6, 14.6}, {9.6, 10.8}, {8, 12.4}, {5, 10.6}, {3, 12}}}) for (int i = 0; i + 1 < w.length; i++) limb(face(w[i]), face(w[i + 1]), .5, CHALK);
      limb(v(-7.6, 40.5, 1), v(-10.6, 29, 1.6), 1.3, GLINT); limb(v(-11.2, 26, 2), v(-12, 21, 2.4), 1.1, GLINT); limb(v(6.6, 12, 10.6), v(5, 8, 10.2), 1, GLINT);
      arm(v(-9.6, 28, 3), v(-18, 23, 6), v(-22, 32, 11)); arm(v(10, 29, 2), v(19, 33, 4), v(23, 43, 8));
      pen(v(-19.4, 72, 7), v(-24.6, 2, 13.4));
      for (int i = 0; i < 9; i++) { double y = 6 + i * 3.4, w = y > 30 ? 10 : 12; limb(v(-w * .86, y, w * .52), v(-w * .88 + .4, y + 2.1, w * .5), .9 - .05 * i, GLINT); } for (int i = 0; i < 4; i++) disc(v(-6 + i * 4.6, 2.4, 13.2), v(0, .8, 1), .8, .4, 4, GLINT);
   }

   static double[] face(double[] p) { double r = p[1] > 30 ? 10.4 : p[1] > 15 ? 12.4 : 11.6; return v(p[0], p[1], Math.sqrt(Math.max(1, r * r - p[0] * p[0])) + .1); }

   void arm(double[] a, double[] b, double[] c) { limb(a, b, 3.2, WET); disc(b, sub(c, a), 1.9, 2.6, 5, WET); limb(b, c, 2.5, WET); disc(c, v(0, 0, 1), 2.6, 4, 6, WET); for (int i = 0; i < 4; i++) limb(c, v(c[0] - 2.4 + i * 1.6, c[1] + 2.4 - (i % 2) * 5, c[2] + 2), 1.2, WET); for (int i = 0; i < 3; i++) { double[] p = mix(a, c, .25 + i * .22); limb(p, v(p[0], p[1] - 4 - i, p[2]), .9, WET); } }

   /** The dip pen he will not put down: its nib is at b. */
   void pen(double[] a, double[] b) {
      double[] d = norm(sub(b, a)), s = norm(cross(v(0, 1, 0), d)), u = norm(cross(d, s)); double far = Math.sqrt(dot(sub(b, a), sub(b, a)));
      for (int i = 0; i < 9; i++) { double t0 = i / 9.0 * (far - 17), t1 = (i + 1.02) / 9 * (far - 17); limb(add(a, d, t0), add(a, d, t1), 1.5 + 1.5 * Math.sin(Math.PI * (.12 + .74 * (i + .5) / 9)), i % 2 == 0 ? FILL : DRY); }
      double[] h = add(a, d, far - 17); disc(h, d, 1.9, 2.6, 7, NIB); disc(add(h, d, 1.8), d, 2.2, .6, 7, DRY);
      for (int i = 0; i < 7; i++) { double w = new double[] {3, 4.4, 5.2, 5, 3.8, 2.4, 1}[i]; bar(add(h, d, 2 + i * 2.15), add(h, d, 4.2 + i * 2.15), s, w, 1.1, i < 4 ? NIB : WET); } bar(add(add(h, d, 7), u, -.62), add(add(h, d, 16), u, -.62), s, .4, .2, WET); disc(add(add(h, d, 7), u, -.4), u, .9, .6, 5, WET); disc(add(add(h, d, 7), u, .4), u, .9, .6, 5, WET);
      disc(b, v(0, 0, 1), 1.5, 2.2, 5, WET); limb(b, v(b[0], b[1] - 4, b[2]), 1, WET);
   }

   // ---------------------------------------------------------------- the same beast twice

   void hound(boolean wet) {
      double[][][] legs = {{{-3, 12, 8}, {-4, 6, 10}, {-3.6, 0, 8.6}}, {{3, 12, 8}, {4.4, 7, 12.6}, {4, 1, 14}}, {{-3, 12, -8}, {-4.2, 7, -11}, {-4, 0, -9}}, {{3, 12, -8}, {4.4, 6, -6}, {4.4, 0, -9.6}}};
      if (wet) {
         for (int i = 0; i < 9; i++) { double z = -9 + i * 2.3, r = 4.2 + 1.4 * Math.sin(i * .55 + .4); disc(v(0, 14 + .4 * Math.sin(i), z), v(0, 0, 1), r, 2.5, 6, WET); }
         for (double[][] l : legs) { limb(l[0], l[1], 3, WET); limb(l[1], l[2], 2.1, WET); disc(v(l[2][0], .4, l[2][2] + .6), v(0, 1, 0), 2.2, .9, 5, WET); }
         for (int i = 0; i < 4; i++) disc(v(0, 19 + i * .5, 11 + i * 2.6), v(0, .1, 1), 4 - i * .55, 2.8, 6, WET); limb(v(0, 17, 17), v(0, 16.4, 23), 2.8, WET); for (int e = -1; e <= 1; e += 2) { shard(v(e * 2.6, 21, 12), v(e * 4.6, 28, 9), 2.4, WET); disc(v(e * 1.9, 20.6, 18.8), v(e * .3, .2, 1), 1, .8, 5, CHALK); }
         double[] p = v(0, 16, -11); for (int i = 0; i < 9; i++) { double a = i * 1.1; double[] q = v(2.4 * Math.sin(a), 16 + i * 1.4 + 2 * Math.cos(a), -12 - i * 1.3); limb(p, q, 1.2, WET); p = q; }
         for (int i = 0; i < 6; i++) limb(v(-4.6 + i * 1.8, 10.6, -6 + i * 2.6), v(-4.6 + i * 1.8, 6 + 2 * hash(i, 3, 3), -6 + i * 2.6), .8, WET); for (int e = -1; e <= 1; e += 2) { limb(v(e * 3.9, 17.6, -7), v(e * 3.8, 18.2, 5), 1, GLINT); limb(v(e * 5.2, 14.4, -2), v(e * 5.4, 14.8, 4), .7, GLINT); limb(v(e * 2.8, 22.2, 12.4), v(e * 2.2, 21.6, 17.4), .8, GLINT); } limb(v(-2.6, 22, 13), v(-2.2, 21.6, 17), .7, GLINT);
         // loops of the hurried line that made him
         for (int i = 0; i < 5; i++) ring(v(0, 14, -7 + i * 3.6), norm(v(.3 * Math.sin(i), .25 * Math.cos(i), 1)), 6.3 + .5 * (i % 2), .5, .5, 14, DRY, .3);
      } else {
         drawn(-4, 9.6, -10, 4, 18, 10, .75, 3); drawn(-3, 15.4, 10, 3, 22.6, 17, .7, 5); drawn(-1.9, 15.4, 17, 1.9, 18.8, 23, .6, 6);
         for (double[][] l : legs) { drawn(l[0][0] - 1.5, 5.6, Math.min(l[0][2], l[1][2]) - .6, l[0][0] + 1.5, 11, Math.max(l[0][2], l[1][2]) + 1.4, .6, 8); drawn(l[2][0] - 1.2, 0, l[2][2] - 1.2, l[2][0] + 1.2, 6, l[2][2] + 1.6, .6, 9); }
         for (int e = -1; e <= 1; e += 2) { stroke(v(e * 1.2, 22.4, 11.4), v(e * 3.6, 28, 9.6), .7, 3, DRY); stroke(v(e * 3, 22.4, 11.4), v(e * 3.6, 28, 9.6), .7, 4, DRY); disc(v(e * 1.6, 20.4, 17.2), v(0, 0, 1), .8, .5, 5, DRY); hatch(v(e * 4.1, 10.4, -9), v(0, 5, 3), v(0, 0, 14), 14, .4, 6); hatch(v(e * 4.12, 12, -9), v(0, 4, -3), v(0, 0, 9), 7, .3, 16); hatch(v(e * 3.1, 16, 10.6), v(0, 3, 1.6), v(0, 0, 4.6), 5, .35, 26); }
         double[] p = v(0, 16.4, -10); for (int i = 0; i < 6; i++) { double[] q = v(0, 17 + i * 1.7, -11.6 - i * 1.3 + i * i * .1); limb(p, q, .9, DRY); p = q; }
      }
   }

   public static void main(String[] args) throws Exception {
      double scale = Double.parseDouble(args[1]); int spp = Integer.parseInt(args[2]); boolean place = args.length < 4;
      GateConceptE7 c = new GateConceptE7();
      if (place) {
         c.place(); c.at(3.6, 2, -8.6, -4, 2.1); c.blot(); c.at(-7.4, 0, 3.4, 52, 1.5); c.hound(true); c.at(9.4, 0, 3.4, -52, 1.5); c.hound(false); c.hunterAt(-.6, 0, 6.4, 14);
         c.sun(-110, 170, 150, 0xfffaf0, 1.75);
         c.heaven = d -> { double q = .5 + .5 * n2(d[0] * 40, d[1] * 90, 1, 3), g = 1.2 + .03 * q - .1 * Math.max(0, d[1]); return v(g, g * .985, g * .945); };
         c.eye = v(-2.6, 3.7, 13.6); c.look = v(1.4, 8.6, -14); c.fov = 74; c.ambient = v(.52, .51, .49); c.fog = v(1.2, 1.18, 1.13); c.fogDepth = 520; c.exposure = .82;
      } else {
         c.land(-14, 14, -14, 14, (x, z) -> 0, (x, z, y) -> SHEET);
         c.at(0, 0, 0, 0, 1); c.blot(); c.at(-3.6, 0, 1.4, 30, 1); c.hound(true); c.at(3.7, 0, 1.6, -30, 1); c.hound(false);
         c.sun(-90, 150, 130, 0xfffaf0, 1.75); c.heaven = d -> v(.93, .915, .88); c.eye = v(0, 2.8, 8.6); c.look = v(0, 1.9, 0); c.fov = 60; c.ambient = v(.52, .51, .49); c.fogDepth = 400; c.exposure = .82;
      }
      c.render(new File(args[0], place ? "e7-blank-page.png" : "e7-figure.png"), (int) (1600 * scale), (int) (1000 * scale), spp);
   }
}
