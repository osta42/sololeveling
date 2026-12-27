import java.io.File;

/**
 * Concept art for gate a6, The Red Thread, and its Lord, the Threadbound Bull (docs/gates/a6-red-thread.md).
 * Build and run: javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptA6.java
 * bash tools/preview-turn.sh java -Xmx1500m -cp <tmp> GateConceptA6 docs/shots/gates/worlds <scale> <samples>
 */
public class GateConceptA6 extends GateConcept {
   static final Mat
      LEAF = mat(CLOTH, .012, .05, 0x2c4a33, 0x26422d, 0x35553a), LEAFL = mat(CLOTH, .015, .05, 0x48693f, 0x3f5f39, 0x527547), LEAFD = mat(CLOTH, .006, .05, 0x1a2f22, 0x15281d, 0x20382a),
      GRASSM = mat(CLOTH, .01, 0, 0x5b7348, 0x536a42, 0x647d50), PATH = mat(ROCK, 0, .05, 0xb4ae9a, 0xa7a18d, 0xc0baa6), PATHD = mat(ROCK, 0, .05, 0x8f8a78, 0x858070),
      STONE = mat(ROCK, 0, .1, 0xa9a69a, 0x9b988c, 0xb6b3a7), RED = mat(GLOW, 1.7, 0, 0xe0182c), REDC = mat(CLOTH, .25, .1, 0xc41a2a, 0xa81424, 0xd82838), NEEDLE = mat(METAL, .03, 1, 0xc9ced2, 0xb8bec4, 0xdadee2),
      HIDEA = mat(CLOTH, .01, .15, 0x3b2a22, 0x33241d, 0x443127), HIDEB = mat(CLOTH, .008, .2, 0x1d1a1e, 0x18161a, 0x242024), HIDEC = mat(CLOTH, .012, .1, 0x5a4636, 0x503e30, 0x644e3d), HIDED = mat(CLOTH, .01, .1, 0x35423a, 0x2e3a33, 0x3d4b42),
      WOOLC = mat(CLOTH, .05, 0, 0xd8cdb4, 0xc9bea6, 0xe4dac4), HORNW = mat(PLANK, .02, .4, 0xd0b98c, 0xc0a97e, 0xdcc69a), HOOFW = mat(PLANK, 0, .2, 0x7a5a38, 0x6c4f30, 0x876542), BRASSB = mat(METAL, .02, 1, 0xc89a3c, 0xb0862f), EYEG = mat(GLOW, 2.6, 0, 0xffcf6a), DARKM = mat(ROCK, 0, .2, 0x0c0a0c), MUZZ = mat(CLOTH, .02, .3, 0x8a7460, 0x7c6855);

   static final double[][] BARREL = {{-66, 9, 82, 60}, {-60, 17, 90, 48}, {-44, 23, 95, 40}, {-24, 25, 93, 35}, {-4, 27, 97, 31}, {16, 30, 110, 29}, {34, 29, 118, 31}, {50, 24, 113, 38}, {62, 18, 103, 46}, {70, 12, 96, 54}};

   static double[] hide(double ring, double a) {
      double f = Math.max(0, Math.min(BARREL.length - 1.001, ring));
      int i = (int) f;
      f -= i;
      double[] p = BARREL[i], q = BARREL[i + 1];
      double r = p[1] + (q[1] - p[1]) * f, up = p[2] + (q[2] - p[2]) * f, lo = p[3] + (q[3] - p[3]) * f, c = Math.cos(a), t = Math.sin(a), m = (up + lo) / 2, h = (up - lo) / 2;
      double e = Math.pow(Math.abs(c), .8) * Math.signum(c), g = Math.pow(Math.abs(t), .85) * Math.signum(t);
      return v(e * r * (t > .5 ? 1 - .3 * (t - .5) : 1), m + g * h, p[0] + (q[0] - p[0]) * f);
   }

   static Mat patch(int i, int k) {
      int p = (int) (hash(i / 3, k / 3 + (i / 3) % 2, 19) * 4.99);
      return p == 0 ? HIDEB : p == 1 ? HIDEC : p == 2 ? HIDED : p == 3 ? HIDEA : HIDEB;
   }

   /** The Threadbound Bull, in sixteenths, looking to +z: a toy's patches at the size of a barn. */
   void bull() {
      int n = 18, rings = (BARREL.length - 1) * 2;
      for (int i = 0; i < rings; i++) for (int k = 0; k < n; k++) {
         double s0 = i / 2.0, s1 = (i + 1.08) / 2, a = Math.PI * 2 * (k + .5) / n;
         double[] p = hide(s0, a), q = hide(s1, a), e = hide((s0 + s1) / 2, a - Math.PI / n), f = hide((s0 + s1) / 2, a + Math.PI / n), w = sub(f, e);
         bar(p, q, w, Math.sqrt(dot(w, w)) * 1.08, 2.6, patch(i, k));
         // seams: red stitches wherever two patches meet
         if (patch(i, k) != patch(i, (k + 1) % n) && i % 2 == 0) { double[] d = norm(w), o = hide((s0 + s1) / 2, a + Math.PI / n), out = v(o[0] * 1.045, (o[1] - 72) * 1.045 + 72, o[2]); bar(v(out[0] - d[0] * 3, out[1] - d[1] * 3, out[2] - 1.4), v(out[0] + d[0] * 3, out[1] + d[1] * 3, out[2] + 1.4), v(0, 0, 1), 1.3, 1.6, REDC); }
         if (i + 1 < rings && patch(i, k) != patch(i + 1, k)) { double[] o = hide(s1, a), x = v(o[0] * 1.045, (o[1] - 72) * 1.045 + 72, o[2]); for (int s = -1; s <= 1; s += 2) bar(v(x[0] + w[0] * .22 * s, x[1] + w[1] * .22 * s, x[2] - 3), v(x[0] + w[0] * .22 * s, x[1] + w[1] * .22 * s, x[2] + 3), w, 1.3, 1.6, REDC); }
      }
      // where a seam has given way
      for (int i = 0; i < 26; i++) { double s = i % 2 == 0 ? 3.4 : 6.1, a = (i % 2 == 0 ? .35 : 2.5) + .05 * (i / 2 - 6); double[] p = hide(s, a); shard(v(p[0] * .98, p[1], p[2]), v(p[0] * 1.18 + 3 * hash(i, 1, 3), p[1] - 7 * hash(i, 2, 3), p[2] + 5 * (hash(i, 3, 3) - .5)), 3.6, WOOLC); }
      // the thread, round and round him
      for (int j = 0; j < 5; j++) for (int k = 0; k < 24; k++) { double a0 = Math.PI * 2 * k / 24, a1 = Math.PI * 2 * (k + 1.05) / 24, s = 2.1 + j * 1.15; double[] p = hide(s + .35 * Math.sin(a0 + j), a0), q = hide(s + .35 * Math.sin(a1 + j), a1); limb(v(p[0] * 1.07, (p[1] - 72) * 1.07 + 72, p[2]), v(q[0] * 1.07, (q[1] - 72) * 1.07 + 72, q[2]), 1.7, RED); }
      // legs
      for (int s = -1; s <= 1; s += 2) for (int f = 0; f < 2; f++) {
         double z = f == 0 ? 36 : -44, fw = f == 0 ? 6 * s : -7 * s, x = s * (f == 0 ? 18 : 16);
         limb(v(x, 58, z), v(x * 1.12, 28, z + fw), 17, s * f == 0 ? HIDEB : HIDEA); limb(v(x * 1.12, 31, z + fw), v(x * 1.1, 10, z + fw * 1.5 + 2), 11, s > 0 ? HIDEC : HIDED); ring(v(x * 1.11, 30, z + fw), v(0, 1, 0), 7.4, 1.6, 1.8, 10, REDC, 0);
         box(x * 1.1 - 7.4, 0, z + fw * 1.5 - 6, x * 1.1 + 7.4, 11, z + fw * 1.5 + 10, HOOFW); disc(v(x * 1.1 + s * 8.6, 5.4, z + fw * 1.5 + 2), v(1, 0, 0), 2.6, 3, 6, HORNW);
         for (int i = 0; i < 7; i++) { double a = Math.PI * 2 * i / 7; shard(v(x * 1.1 + Math.cos(a) * 6, 14, z + fw * 1.5 + 2 + Math.sin(a) * 6), v(x * 1.1 + Math.cos(a) * 9, 7, z + fw * 1.5 + 2 + Math.sin(a) * 9), 4, WOOLC); }
      }
      // neck and head, carried low
      limb(v(0, 88, 56), v(0, 78, 82), 30, HIDEB);
      bar(v(0, 90, 72), v(0, 62, 112), v(1, 0, 0), 27, 22, HIDEA); bar(v(0, 92, 76), v(0, 74, 101), v(1, 0, 0), 21, 25, HIDEC); bar(v(0, 68, 100), v(0, 56, 118), v(1, 0, 0), 20, 19, MUZZ);
      bar(v(0, 66, 88), v(0, 50, 109), v(1, 0, 0), 15, 7, HIDEB); for (int s = -1; s <= 1; s += 2) { disc(v(s * 5.4, 62.6, 124.4), v(s * .3, .3, 1), 2.4, 1.2, 6, DARKM); }
      ring(v(0, 50, 122), v(1, 0, .1), 8, 1.8, 2, 14, BRASSB, 0);
      for (int i = -4; i <= 4; i++) limb(v(i * 2.6 - 1, 86.4 - Math.abs(i) * .3, 106.4), v(i * 2.6 + 1, 83, 109), 1.1, REDC);
      // one button, one row of stitches where the other was
      double[] on = norm(v(1, .15, .35)); disc(v(14.6, 82, 94), on, 6.4, 2.2, 12, BRASSB); disc(v(15.6, 82.1, 94.4), on, 4.8, 1.6, 10, EYEG); for (int q = 0; q < 4; q++) disc(v(16.8, 82.2 + (q < 2 ? 1.5 : -1.5), 94.6 + (q % 2 == 0 ? 1.4 : -1.4)), on, .8, .8, 5, DARKM);
      disc(v(-14.2, 82, 94), v(-1, .15, .35), 5.4, 1.4, 9, DARKM); for (int q = -1; q <= 1; q += 2) limb(v(-15.6, 82 - 4.6, 94 - 4 * q), v(-15.6, 82 + 4.6, 94 + 4 * q), 1.8, RED);
      // horns, and the thread wound on them
      for (int s = -1; s <= 1; s += 2) {
         double[][] h = {{s * 11, 91, 82}, {s * 28, 95, 82}, {s * 43, 101, 88}, {s * 52, 113, 98}, {s * 54, 128, 108}}; double[] w = {13, 11, 8.6, 6, 0};
         for (int i = 0; i < 3; i++) limb(v(h[i][0], h[i][1], h[i][2]), v(h[i + 1][0], h[i + 1][1], h[i + 1][2]), w[i], HORNW); shard(v(h[3][0], h[3][1], h[3][2]), v(h[4][0], h[4][1], h[4][2]), 7, HORNW);
         for (int i = 0; i < 9; i++) { double t = i / 8.0; double[] a = mix(h[0], h[1], .35 + t * .9 > 1 ? 1 : .35 + t * .9); if (i > 5) a = mix(h[1], h[2], (i - 5) * .22); ring(a, norm(v(s, .25 + .1 * (i % 3), i > 5 ? .4 : 0)), 7.4 - i * .22, 1.4, 1.8, 10, i % 3 == 1 ? REDC : RED, 0); }
         bar(v(s * 13, 87, 72), v(s * 31, 79, 66), v(0, .4, 1), 11, 3, HIDEC);
      }
      for (int i = 0; i < 22; i++) { double x = (hash(i, 1, 5) - .5) * 20, z = 76 + 16 * hash(i, 2, 5); shard(v(x, 93 + 3 * hash(i, 4, 5), z), v(x * 1.25, 84 + 8 * hash(i, 3, 5), z + 11), 5, WOOLC); }
      tube(v(0, 88, -64), v(5, 34, -80), -7, 3.4, REDC); for (int i = 0; i < 9; i++) shard(v(5, 36, -80), v(5 + 9 * (hash(i, 1, 7) - .5), 12 + 6 * hash(i, 2, 7), -80 + 10 * (hash(i, 3, 7) - .5)), 4, REDC);
   }

   /** A sewing needle as tall as a tower, point down in the ground, thread in its eye. */
   double[] needle(double x, double y, double z, double h, double lean) {
      blocksAt(0, 0, 0, 0);
      double[] a = v(x, y - 2, z), b = v(x + lean, y + h, z), d = norm(sub(b, a)); double w = h / 26;
      limb(a, mix(a, b, .8), .8 * w, NEEDLE); double[] e0 = mix(a, b, .8), e1 = mix(a, b, .97);
      for (int s = -1; s <= 1; s += 2) { bar(v(e0[0], e0[1], e0[2]), v((e0[0] + e1[0]) / 2 + s * .75 * w, (e0[1] + e1[1]) / 2, z), v(0, 0, 1), .8 * w, .45 * w, NEEDLE); bar(v((e0[0] + e1[0]) / 2 + s * .75 * w, (e0[1] + e1[1]) / 2, z), v(e1[0], e1[1], e1[2]), v(0, 0, 1), .8 * w, .45 * w, NEEDLE); }
      disc(b, d, .6 * w, .9 * w, 5, NEEDLE);
      return mix(a, b, .885);
   }

   void hedge(int x0, int x1, int z0, int z1, int h, int seed, boolean fine) {
      for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) for (int y = 0; y < h; y++) {
         boolean rim = x == x0 || x == x1 || z == z0 || z == z1 || y == h - 1;
         if (!rim) continue;
         double q = n2(x * .23 + seed, y * .3 + z * .21, 3, seed);
         set(x, y, z, q > .72 ? LEAFL : q < .34 ? LEAFD : LEAF);
         if (fine && hash(x * 7 + y, z, seed) > .35) { at(0, 0, 0, 0, 1); blocksAt(0, 0, 0, 0); for (int i = 0; i < 2; i++) { double px = x + (hash(x + i, y, z) - .5) * 1.1, py = y + .5 + (hash(x, y + i, z) - .5) * 1.1, pz = z + (hash(x, y, z + i) - .5) * 1.1, r = .16 + .16 * hash(x, i, y + z); part(px - r - .4, py - r, pz - r - .4, px + r + .4, py + r, pz + r + .4, q > .5 ? LEAFL : LEAF); } }
      }
   }

   void scene() {
      for (int x = -26; x <= 26; x++) for (int z = -46; z <= 22; z++) { double r = Math.hypot(x, (z + 8) * .9); boolean path = Math.abs(x) <= 2 || Math.abs(r - 13) < 1.4; set(x, -1, z, path ? hash(x, 3, z) > .8 ? PATHD : PATH : GRASSM); }
      hedge(-26, -17, -46, 14, 8, 3, true); hedge(17, 26, -46, 14, 8, 5, true); hedge(-26, -7, -40, -36, 8, 7, true); hedge(7, 26, -40, -36, 8, 9, true);
      // the maze going on, row behind row
      for (int r = 0; r < 9; r++) { int z = -62 - r * 15 - r * r; for (int k = 0; k < 9; k++) { int x = -150 + k * 34 + (int) (12 * hash(r, k, 4)); part(x, -1, z, x + 26, 7.4, z + 5, r % 2 == 0 ? LEAF : LEAFD); part(x + 26, -1, z - 13, x + 31, 7.4, z + 5, LEAF); } }
      blocksAt(0, 0, 0, 0); part(-400, -2, -420, 400, -1.2, -47, GRASSM);
      // needles, and the thread over the hedges
      double[] a = needle(-9, 0, -31, 34, 2), b = needle(26, 0, -86, 34, -3), c = needle(-46, 0, -120, 36, 3), d = needle(40, 0, -190, 40, -2), e = needle(-20, 0, -260, 44, 1);
      double[][] line = {a, b, c, d, e}; for (int i = 0; i + 1 < line.length; i++) tube(line[i], line[i + 1], 7, .34 + i * .16, RED);
      tube(a, v(-30, 26, 40), 6, .3, RED);
      // standing stones
      for (double[] p : new double[][] {{-12.5, -6, 5.4}, {13.4, -24, 5.8}}) { at(p[0], 0, p[1], 14, 1); bar(v(0, -6, 0), v(4, p[2] * 16, 2), v(1, 0, 0), 32, 19, STONE); bar(v(0, -6, 3), v(3, p[2] * 13, 5), v(1, 0, 0), 26, 20, STONE); ring(v(1, 40, 2), v(.06, 1, 0), 19, 2.6, 3.4, 14, REDC, 0); }
      blocksAt(0, 0, 0, 0);
      // the thread that was laid: from the hunter's hand, round the stone, to him
      double[][] laid = {{.9, 1.2, 8.6}, {1.6, .2, 6.2}, {-3, .16, 3.4}, {-8.4, .16, 1.2}, {-13, .16, -1.4}, {-15.4, .16, -5.4}, {-13.4, .16, -9.6}, {-8.2, .16, -10.2}, {-5, .16, -8}, {-2.4, .16, -5.4}}; for (int i = 0; i + 1 < laid.length; i++) limb(laid[i], laid[i + 1], .2, RED);
      heaven = GateConceptA6::air;
   }

   /** A white sky with no weather in it, and a sun like a coin behind paper. */
   static double[] air(double[] r) {
      double t = Math.max(0, r[1]); double[] sun = norm(v(-.36, .30, -1)); double s = Math.max(0, dot(norm(r), sun));
      double q = .5 + .16 * n2(Math.atan2(r[0], r[2]) * 6 + 40, r[1] * 14, 3, 23); double g = Math.pow(s, 60) * .5 + (s > .9994 ? 1.6 : 0) + Math.pow(s, 7) * .18;
      return v(.74 * q + .17 - .30 * t + g, .74 * q + .17 - .22 * t + g * .95, .60 * q + .14 - .06 * t + g * .76);
   }

   public static void main(String[] args) throws Exception {
      double scale = Double.parseDouble(args[1]);
      GateConceptA6 c = new GateConceptA6();
      c.scene();
      c.at(5.6, 0, -7.6, -62, 1.2); c.bull();
      c.blocksAt(0, 0, 0, 0);
      c.tube(v(-2.4, .16, -5.4), v(-2.6, 3.4, -3.3), -.5, .16, RED);
      c.light(1.4, 1.2, 6, 0xff2a3a, 7, .4); c.light(1, 7, 6, 0xf4efe0, 60, 3); c.light(3.4, 6, -.6, 0xffc060, 5, .3);
      c.hunterAt(0, 0, 9, -8);
      c.sun(-60, 70, -120, 0xfff3dc, 1.25); c.sun(50, 120, 80, 0xb8d0c4, .62);
      c.eye = v(-4.8, 2.3, 15.4); c.look = v(.2, 7.0, -14); c.fov = 78;
      c.ambient = v(.27, .30, .28); c.fog = v(.56, .60, .52); c.fogDepth = 210; c.exposure = 1.12;
      File dir = new File(args[0]); dir.mkdirs();
      c.render(new File(dir, "a6-red-thread.png"), (int) (1600 * scale), (int) (1000 * scale), Integer.parseInt(args[2]));
   }
}
