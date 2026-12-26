import java.io.File;

/**
 * Concept art for gate a4, The Long Fall, and its Lord, Ostrand the Architect (docs/gates/a4-long-fall.md).
 * Build and run: javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptA4.java
 * java -cp <tmp> GateConceptA4 docs/shots/gates/worlds <scale> <samples>
 */
public class GateConceptA4 extends GateConcept {
   static final Mat
      RBRICK = mat(BRICK, 0, .06, 0x96604c, 0x8a5545, 0xa26c56, 0x7e4c3e), TRIM = mat(BRICK, 0, .1, 0xb9b2a6, 0xaba497, 0xc6c0b4), FLOORW = mat(PLANK, 0, .15, 0x6b4a30, 0x5e4029, 0x785538),
      VERDI = mat(METAL, 0, .5, 0x5aa58c, 0x4e967f, 0x68b39a), VERDID = mat(METAL, 0, .4, 0x3f7f6c, 0x38735f), SHEET = mat(ROCK, 0, .12, 0xe6e4da, 0xdedccf, 0xecebe3), LINE = mat(ROCK, 0, .1, 0x3f69a8, 0x3a619c),
      CLOUD = mat(ROCK, .34, 0, 0xf6f8fc, 0xf0f4fa, 0xfcfcff), STREAK = mat(GLOW, .95, 0, 0xffffff), DRAWN = mat(GLOW, 2.6, 0, 0x6fd0ff), LITW = mat(GLOW, 3.2, 0, 0xffd48a),
      BLUEP = mat(CLOTH, .06, .05, 0x2c5c9e, 0x275391, 0x3366ac), BLUED = mat(CLOTH, .03, .05, 0x1f4680, 0x1a3d72), WHITEL = mat(CLOTH, .5, 0, 0xdcebfa), PAPERW = mat(CLOTH, .12, .05, 0xf2efe4, 0xe7e3d6, 0xf8f6ee),
      INKC = mat(CLOTH, 0, .1, 0x1b2233, 0x161c2b, 0x222a3e), BRASSB = mat(METAL, 0, .9, 0xc49a48, 0xb28a3e, 0xd6ad5a), NIB = mat(METAL, 0, 1, 0xd8dce4, 0xc6cbd4), RULER = mat(PLANK, 0, .3, 0xc89a5c, 0xbb8d50, 0xd4a86a), MODEL = mat(BRICK, .18, .2, 0xf4efe4, 0xeae4d6, 0xfbf8f0);

   /** One storey of the tower torn out: a broken ring of wall with windows and a floor, its middle at the origin of a turned frame. */
   void storey(double x, double y, double z, double lean, double leanTo, double r, int high, int seed, boolean lit) {
      double[] up = norm(v(Math.sin(Math.toRadians(lean)) * Math.cos(leanTo), Math.cos(Math.toRadians(lean)), Math.sin(Math.toRadians(lean)) * Math.sin(leanTo)));
      double[] ex = norm(cross(v(0, 0, 1), up)), ez = norm(cross(ex, up));
      java.util.function.Function<double[], double[]> at = p -> v(x + ex[0] * p[0] + up[0] * p[1] + ez[0] * p[2], y + ex[1] * p[0] + up[1] * p[1] + ez[1] * p[2], z + ex[2] * p[0] + up[2] * p[1] + ez[2] * p[2]);
      blocksAt(0, 0, 0, 0);
      int n = (int) (r * 3.2);
      for (int k = 0; k < n; k++) {
         double a = Math.PI * 2 * k / n, c = Math.cos(a), s = Math.sin(a), wide = 2 * Math.PI * r / n * 1.05, torn = high * (.45 + .75 * n2(k, seed, 7, seed)) , foot = -2 - 5 * n2(k, seed + 9, 3, seed + 1);
         double[] side = v(-s * ex[0] + c * ez[0], -s * ex[1] + c * ez[1], -s * ex[2] + c * ez[2]);
         boolean window = k % 6 >= 3 && k % 6 <= 4;
         for (int j = (int) foot; j < torn; j += 2) {
            if (window && j >= 3 && j < high * .72) { if (lit && hash(k, j, seed) > .35) bar(at.apply(v(c * (r - .4), j, s * (r - .4))), at.apply(v(c * (r - .4), j + 2, s * (r - .4))), side, wide * .8, .2, LITW); continue; }
            Mat m = j == 0 || j + 2 >= high - 1 || k % 6 == 2 || k % 6 == 5 && hash(k, j, 2) > .5 ? TRIM : RBRICK;
            double out = j == 0 || j + 2 >= high - 1 ? .5 : 0;
            bar(at.apply(v(c * (r + out), j, s * (r + out))), at.apply(v(c * (r + out), j + 2.02, s * (r + out))), side, wide, 1.8, m);
         }
      }
      disc(at.apply(v(0, 0, 0)), up, r - .5, 1.4, 14, FLOORW);
      disc(at.apply(v(0, -1.2, 0)), up, r - 2, 1.2, 12, TRIM);
      for (int k = 0; k < 16; k++) { double a = hash(k, seed, 3) * 6.28, q = r * (.3 + .6 * hash(k, seed, 4)); double[] p = v(Math.cos(a) * q, -1, Math.sin(a) * q), o = v(p[0] * 1.1, -4 - 8 * hash(k, seed, 5), p[2] * 1.1); limb(at.apply(p), at.apply(o), .7 + .6 * hash(k, seed, 6), k % 3 == 0 ? TRIM : FLOORW); }
   }

   void puff(double x, double y, double z, double size, int seed) {
      for (int i = 0; i < 26; i++) {
         double a = hash(i, seed, 1) * 6.28, q = size * Math.sqrt(hash(i, seed, 2)), h = size * .34 * (1.15 - q / size) * (.5 + hash(i, seed, 3)), w = size * (.16 + .2 * hash(i, seed, 4));
         part(x + Math.cos(a) * q * 1.5 - w, y - h * .45, z + Math.sin(a) * q - w, x + Math.cos(a) * q * 1.5 + w, y + h, z + Math.sin(a) * q + w, CLOUD);
      }
   }

   void longFall() {
      // the drawing floor: pale as a sheet, the tower's own plan laid into it in blue
      for (int x = -27; x <= 27; x++) for (int z = -34; z <= 20; z++) {
         double d = Math.hypot(x, z + 7), a = Math.toDegrees(Math.atan2(z + 7, x)), sector = Math.floorMod((int) Math.floor((a + 30) / 60), 6);
         double seam = Math.abs(Math.IEEEremainder(a + 30, 60)) * d * Math.PI / 180;
         if (d > 27.4 || d > 13.4 && sector == 1 && x < -30) continue;
         if (d > 25 && hash(x, 3, z) > .62 - (d - 25) * .2) continue;
         if (d > 13.4 && sector == 0) continue; // this piece has gone
         if (d > 13.4 && seam < .7) continue;
         Mat m = Math.abs(d - 13) < .6 || Math.abs(d - 5) < .55 || Math.abs(d - 21) < .5 || d < 13 && d > 5 && Math.abs(Math.IEEEremainder(a, 30)) * d * Math.PI / 180 < .5 || d > 13.4 && Math.abs(Math.IEEEremainder(a, 60)) * d * Math.PI / 180 < .5 ? LINE : d > 24.4 ? TRIM : SHEET;
         set(x, -1, z, m);
         int deep = 2 + (int) (4 * n2(x, z, 4, 6));
         for (int y = 2; y <= deep; y++) if (d > 24 || d > 11 && d < 16 || hash(x, y, z) > .8) set(x, -y, z, y == 2 ? FLOORW : hash(x, y, z) > .4 ? RBRICK : TRIM);
      }
      // what is left of the wall round it
      for (int k = 0; k < 70; k++) {
         double a = Math.PI * 2 * k / 70, x = Math.cos(a) * 25.6, z = -7 + Math.sin(a) * 25.6, h = 1 + 15 * Math.pow(n2(k, 1, 7, 12), 2.4) * (z < -8 ? 1.7 : .5);
         double deg = Math.toDegrees(a); if (deg < 30 || deg > 330 || deg > 40 && deg < 150) continue;
         for (int y = 0; y < h; y++) { boolean win = k % 7 > 2 && k % 7 < 5 && y > 1 && y < 7; if (!win) set((int) Math.round(x), y, (int) Math.round(z), k % 7 == 2 || k % 7 == 5 || y == 0 ? TRIM : RBRICK); }
      }
      // the piece that is being set: its lines first, then the piece itself, coming in
      blocksAt(0, 0, 0, 0);
      double[] c0 = v(0, .1, -7);
      for (int i = 0; i < 12; i++) { double a = Math.toRadians(-28 + i * 56 / 12.0), b = Math.toRadians(-28 + (i + 1) * 56 / 12.0); for (double r : new double[] {14, 27}) limb(v(Math.cos(a) * r, .1, -7 + Math.sin(a) * r), v(Math.cos(b) * r, .1, -7 + Math.sin(b) * r), .16, DRAWN); }
      for (int s = -1; s <= 1; s += 2) { double a = Math.toRadians(28 * s); limb(v(Math.cos(a) * 14, .1, -7 + Math.sin(a) * 14), v(Math.cos(a) * 27, .1, -7 + Math.sin(a) * 27), .16, DRAWN); limb(v(Math.cos(a) * 27, .1, -7 + Math.sin(a) * 27), v(Math.cos(a) * 27 + 6, 13, -7 + Math.sin(a) * 27 - 3), .08, DRAWN); limb(v(Math.cos(a) * 14, .1, -7 + Math.sin(a) * 14), v(Math.cos(a) * 14 + 6, 13, -7 + Math.sin(a) * 14 - 3), .08, DRAWN); }
      for (double q = 14; q < 27; q += 1.5) for (double d = -27; d < 27; d += 57.3 * 1.5 / q) { double a = Math.toRadians(d); double[] p = v(Math.cos(a) * q + 6, 13 + q * .06, -10 + Math.sin(a) * q); bar(p, v(p[0], p[1] + 1.4, p[2]), v(Math.cos(a), 0, Math.sin(a)), 1.5, 1.5, q > 24.4 ? TRIM : SHEET); if (hash((int) q, (int) d, 7) > .3) limb(p, v(p[0], p[1] - 1 - 3.4 * hash((int) q, (int) d, 8), p[2]), 1.3, hash((int) q, (int) d, 9) > .5 ? RBRICK : FLOORW); }
      // the tower above, storey by storey, as in a drawing where everything is pulled apart
      storey(6, 43, -66, 7, 1.0, 20, 15, 3, true);
      storey(-4, 72, -72, 9, 3.4, 17.5, 14, 8, true);
      storey(8, 98, -78, 12, 5.4, 15, 12, 14, true);
      // its roof, green with age, still pointing where it has always pointed
      double[] base = v(1, 119, -84), tip = v(-9, 171, -90);
      for (int i = 0; i < 26; i++) { double t = i / 26.0, r = 14.5 * Math.pow(1 - t, 1.15) + .5; disc(mix(base, tip, t), norm(sub(tip, base)), r + (i % 5 == 0 ? .7 : 0), 2.1, 9, i % 5 == 0 ? VERDID : VERDI); }
      limb(tip, mix(base, tip, 1.13), .5, BRASSB);
      // rooms that have wandered off on their own
      storey(-52, 14, -52, 10, 2, 13, 11, 21, true); storey(56, 22, -64, 14, .6, 12, 12, 27, true); storey(-62, 58, -104, 24, 4, 14, 13, 31, true); storey(66, 76, -120, 20, 2.2, 13, 12, 35, false); storey(-30, -24, -60, 12, 1, 16, 12, 41, true); storey(38, -34, -48, 9, 5, 15, 12, 44, true);
      // flights of stairs from nowhere to nowhere
      for (int f = 0; f < 5; f++) { double fx = new double[] {-30, 31, -21, 40, -40}[f], fy = new double[] {27, 40, 62, 9, 3}[f], fz = new double[] {-44, -50, -58, -34, -30}[f], dir = f % 2 == 0 ? 1 : -1; for (int i = 0; i < 11; i++) { bar(v(fx + dir * i * 1.1, fy + i * .75, fz + i * .3), v(fx + dir * i * 1.1, fy + i * .75 + .8, fz + i * .3), v(1, 0, .2), 1.4, 5, TRIM); if (i % 2 == 0) limb(v(fx + dir * i * 1.1, fy + i * .75, fz + i * .3), v(fx + dir * i * 1.1, fy + i * .75 - 2 - hash(f, i, 2) * 2, fz + i * .3), 1.2, RBRICK); } }
      // what is light goes up past everything: paper, shingles, books, laths
      for (int i = 0; i < 520; i++) {
         double x = (hash(i, 1, 51) - .5) * 116, z = 8 - 92 * hash(i, 2, 51), y = -12 + 96 * hash(i, 3, 51), s = .22 + .5 * hash(i, 4, 51);
         if (Math.hypot(x - 1, z - 2) < 8 && y < 24 || z > -2 && Math.abs(x) < 14 && y < 10) continue;
         double[] a = norm(v(hash(i, 5, 51) - .5, hash(i, 6, 51) - .3, hash(i, 7, 51) - .5)), b = norm(cross(a, v(hash(i, 8, 51), .3, hash(i, 9, 51))));
         Mat m = i % 3 != 0 ? PAPERW : i % 9 == 0 ? RBRICK : i % 9 == 3 ? FLOORW : BLUEP;
         bar(v(x, y, z), v(x + a[0] * s * 2, y + a[1] * s * 2, z + a[2] * s * 2), b, s * (m == FLOORW ? .5 : 1.3), m == PAPERW || m == BLUEP ? .05 : s * .6, m);
      }
      // the air itself
      for (int i = 0; i < 420; i++) { double x = (hash(i, 1, 61) - .5) * 150, z = 4 - 110 * hash(i, 2, 61), y = -30 + 150 * hash(i, 3, 61), l = 5 + 16 * hash(i, 4, 61); if (Math.hypot(x, z + 7) < 29 && y < 30) continue; limb(v(x, y, z), v(x, y + l, z), .05 + .0007 * -z, STREAK); }
      // cloud, on every side and below
      for (int i = 0; i < 52; i++) { double a = hash(i, 1, 71) * 6.28, q = 105 + 230 * hash(i, 2, 71), x = Math.cos(a) * q, z = -Math.abs(Math.sin(a)) * q - 40; puff(x, -60 + 210 * hash(i, 3, 71) * hash(i, 3, 71), z, 12 + 22 * hash(i, 4, 71), i); }
      for (int i = 0; i < 70; i++) { double x = (hash(i, 1, 81) - .5) * 700, z = -100 - 330 * hash(i, 2, 81); puff(x, -50 + 36 * hash(i, 3, 81), z, 38 + 26 * hash(i, 4, 81), 100 + i); }
      heaven = d -> {
         double k = cloud(d, 1.5, 21), s = Math.exp(-26 * (Math.pow(d[0] + .55, 2) + Math.pow(d[1] - .42, 2)));
         double[] a = grade(d[1], 0xf4f2f0, 0x9cc8ea, 0x2c6cb6, .88);
         return v(a[0] * (.86 + .24 * k) + 1.5 * s, a[1] * (.88 + .2 * k) + 1.3 * s, a[2] * (.9 + .16 * k) + .95 * s);
      };
   }

   /** Ostrand, in sixteenths, facing south: he stands on the nib of a pen, his coat is his own drawings, and his head is the tower as he drew it. */
   void architect() {
      // the pen he stands on
      shard(v(0, 12, 0), v(0, 0, 0), 3.4, NIB); bar(v(0, 13, .9), v(0, 4, .4), v(1, 0, 0), .5, 1.8, INKC);
      double[][] cone = {{2.2, 11}, {4.4, 20}, {5.6, 30}, {5.2, 38}};
      for (int i = 0; i + 1 < cone.length; i++) disc(v(0, (cone[i][1] + cone[i + 1][1]) / 2, 0), v(0, 1, 0), (cone[i][0] + cone[i + 1][0]) / 2, cone[i + 1][1] - cone[i][1], 7, i == 0 ? BRASSB : INKC);
      ring(v(0, 20.4, 0), v(0, 1, 0), 4.9, .8, 1.4, 14, BRASSB, 0); ring(v(0, 38, 0), v(0, 1, 0), 5.8, 1, 2.4, 14, BRASSB, 0);
      // body: a long narrow waistcoat
      box(-5.4, 38, -3.6, 5.4, 52, 3.6, INKC); box(-7, 51, -4.2, 7, 68, 4.2, INKC); box(-8.4, 65, -4.6, 8.4, 70, 4.4, INKC);
      bar(v(0, 69, 4.6), v(0, 39, 4), v(1, 0, 0), 5.4, .7, PAPERW); for (int i = 0; i < 6; i++) disc(v(1.2, 42 + i * 4.4, 5), v(0, 0, 1), .8, .6, 4, BRASSB);
      for (int s = -1; s <= 1; s += 2) { bar(v(s * 5.6, 69, 4.7), v(s * 2.8, 44, 4.6), v(1, 0, 0), 4, .8, BLUED); bar(v(s * 5.8, 68.6, 5.2), v(s * 3.6, 47, 5.1), v(1, 0, 0), .5, .3, WHITEL); }
      tube(v(-4.6, 50, 4.6), v(3.2, 47, 5), 3, .6, BRASSB);
      // the coat: sheets that the wind has been lifting for a hundred years
      for (int s = -1; s <= 1; s += 2) {
         for (int i = 0; i < 6; i++) {
            double[] a = v(s * (6 + i * .7), 69 - i * 2.6, -3 - i * .5), b = v(s * (14 + i * 3.4), 84 - i * 3.6 + 4 * hash(i, s + 2, 1), -10 - i * 1.4), c = v(s * (16 + i * 5.2 + 4 * hash(i, s + 2, 2)), 116 - i * 9 + 9 * hash(i, s + 2, 3), -13 - i * 2.2);
            double[] w = norm(v(.86 * s, -.34 + i * .1, .42)); double wd = 9 - i * .5;
            bar(a, b, w, wd, .5, i % 2 == 0 ? BLUEP : BLUED); bar(b, c, w, wd * .92, .45, i % 2 == 0 ? BLUEP : BLUED);
            // what is drawn on them
            double[] n = norm(cross(w, norm(sub(c, b)))); double o = .34;
            for (int j = 0; j < 4; j++) { double t = .12 + j * .23; double[] p = mix(b, c, t); for (int q = -1; q <= 1; q += 2) bar(v(p[0] - w[0] * wd * .36 + n[0] * o * q, p[1] - w[1] * wd * .36 + n[1] * o * q, p[2] - w[2] * wd * .36 + n[2] * o * q), v(p[0] + w[0] * wd * .36 + n[0] * o * q, p[1] + w[1] * wd * .36 + n[1] * o * q, p[2] + w[2] * wd * .36 + n[2] * o * q), norm(sub(c, b)), .45, .16, WHITEL); }
            for (int q = -1; q <= 1; q += 2) for (int e = -1; e <= 1; e += 2) { double[] p = mix(b, c, .08), r = mix(b, c, .88); bar(v(p[0] + w[0] * wd * .3 * e + n[0] * o * q, p[1] + w[1] * wd * .3 * e + n[1] * o * q, p[2] + w[2] * wd * .3 * e + n[2] * o * q), v(r[0] + w[0] * wd * .3 * e + n[0] * o * q, r[1] + w[1] * wd * .3 * e + n[1] * o * q, r[2] + w[2] * wd * .3 * e + n[2] * o * q), w, .45, .16, WHITEL); }
         }
         // tails, from the hips, out and up again
         for (int i = 0; i < 3; i++) { double[] a = v(s * 5, 42 - i, -2 - i * 1.4), b = v(s * (13 + i * 3), 34 - i * 4, -7 - i * 3), c = v(s * (24 + i * 4), 47 - i * 6 + 5 * hash(i, s + 2, 8), -11 - i * 4); double[] w = norm(v(.55 * s, .5, .7)); bar(a, b, w, 6, .5, BLUED); bar(b, c, w, 5.4, .45, i == 1 ? BLUED : BLUEP); bar(mix(b, c, .1), mix(b, c, .9), w, .5, .9, WHITEL); }
         // collar
         bar(v(s * 3, 69, 3.4), v(s * 7.4, 78, 4.4), v(.5, 0, s * -.6), 6, .6, PAPERW);
         // the rolls he carries
         for (int i = 0; i < 3; i++) { limb(v(s * (2 + i * 2.4), 62 - i * 3, -6.4 - i), v(s * (6 + i * 6), 90 - i * 5, -10 - i), 2.3, i == 1 ? BLUEP : PAPERW); disc(v(s * (6 + i * 6), 90.2 - i * 5, -10 - i), v(s * .2, 1, -.1), 1.5, .5, 5, BLUED); }
      }
      // the head: the tower, whole, with its lights on
      double y = 70;
      disc(v(0, y + 1, 0), v(0, 1, 0), 4.6, 2, 7, BRASSB);
      for (int f = 0; f < 4; f++) { double r = 4.3 - f * .28, y0 = y + 2 + f * 5.4; disc(v(0, y0 + 2.6, 0), v(0, 1, 0), r, 5.2, 8, MODEL); ring(v(0, y0 + 5.2, 0), v(0, 1, 0), r + .4, .7, .7, 14, TRIM, 0); for (int k = 0; k < 8; k++) { double a = Math.PI * 2 * (k + .5) / 8; if (f == 2 && (k == 1 || k == 2)) continue; double[] p = v(Math.cos(a) * (r + .12), y0 + 1.4, Math.sin(a) * (r + .12)); bar(p, v(p[0], p[1] + 2.4, p[2]), v(-Math.sin(a), 0, Math.cos(a)), 1, .4, LITW); } }
      // two of its windows are larger than the rest
      for (int s = -1; s <= 1; s += 2) bar(v(s * 1.7, y + 13.6, 3.6), v(s * 1.7, y + 17.2, 3.5), v(1, 0, .2 * -s), 1.7, .9, HOT);
      for (int i = 0; i < 8; i++) disc(v(0, y + 24.4 + i * 1.5, 0), v(0, 1, 0), 4.6 - i * .56, 1.6, 7, i % 3 == 0 ? VERDID : VERDI);
      limb(v(0, y + 36, 0), v(0, y + 41, 0), .5, BRASSB); bar(v(.2, y + 40, 0), v(2.4, y + 45, -.8), v(.4, 0, 1), 2, .25, BLUEP);
      // right arm, and the great square
      limb(v(9, 67, 0), v(17, 53, 5), 3.6, INKC); limb(v(16.6, 54, 4.6), v(18.4, 49, 8), 4.6, PAPERW); limb(v(17, 52.6, 5.6), v(23, 58, 17), 2.6, INKC); disc(v(23.4, 58.4, 17.6), v(.3, .4, 1), 2, 2, 5, BRASSB);
      double[] lo = v(29, 12, 25), hi = v(15.6, 116, 8);
      bar(lo, hi, v(1, .1, .4), 5, 1.2, RULER); bar(mix(lo, hi, .01), mix(lo, hi, .99), v(1, .1, .4), .5, 1.6, BRASSB);
      for (int i = 1; i < 34; i++) { double[] p = mix(lo, hi, i / 34.0); bar(v(p[0] + 1.2, p[1], p[2] + .7), v(p[0] + (i % 5 == 0 ? 2.5 : 1.9), p[1], p[2] + 1.4), v(0, 1, 0), .35, 1.6, INKC); }
      double[] tq = norm(v(1, .1, .4)); bar(v(hi[0] - tq[0] * 13, hi[1] - tq[1] * 13, hi[2] - tq[2] * 13), v(hi[0] + tq[0] * 13, hi[1] + tq[1] * 13, hi[2] + tq[2] * 13), v(0, 1, .1), 4.6, 2.4, RULER);
      for (int s = -1; s <= 1; s += 2) { double[] p = v(hi[0] + tq[0] * 13 * s, hi[1] + tq[1] * 13 * s, hi[2] + tq[2] * 13 * s); bar(v(p[0], p[1] - 3, p[2]), v(p[0], p[1] + 3, p[2]), tq, 1.4, 3, NIB); }
      // left arm, and the plumb line
      limb(v(-9, 67, 0), v(-18, 57, 5), 3.6, INKC); limb(v(-17.6, 58, 4.6), v(-20.4, 55, 7.6), 4.6, PAPERW); limb(v(-18.6, 56.4, 5.6), v(-27, 64, 15), 2.6, INKC); disc(v(-27.6, 64.6, 15.6), v(-.3, .3, 1), 2, 2, 5, BRASSB);
      limb(v(-28, 63, 16), v(-28, 26, 16), .4, WHITEL); disc(v(-28, 26, 16), v(0, 1, 0), 2, 1.4, 6, BRASSB); disc(v(-28, 23, 16), v(0, 1, 0), 3.2, 5, 7, BRASSB); shard(v(-28, 21, 16), v(-28, 12, 16), 4.4, BRASSB);
   }

   public static void main(String[] args) throws Exception {
      double scale = Double.parseDouble(args[1]);
      GateConceptA4 c = new GateConceptA4();
      c.longFall();
      c.at(3.6, 0, 1.6, -16, 1.75); c.architect();
      c.hunterAt(-4.6, 0, 9.4, 16);
      c.sun(-190, 170, 90, 0xffe6c4, 1.75);
      c.eye = v(-6.4, 2.6, 17.4); c.look = v(2.6, 15.6, -20); c.fov = 84;
      c.ambient = v(.34, .38, .45); c.fog = v(.72, .82, .93); c.fogDepth = 330; c.exposure = .86;
      File dir = new File(args[0]); dir.mkdirs();
      c.render(new File(dir, "a4-long-fall.png"), (int) (1600 * scale), (int) (1000 * scale), Integer.parseInt(args[2]));
   }
}
