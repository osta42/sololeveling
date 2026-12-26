import java.io.File;

/**
 * Concept art for gate d1, the Kiln Village, and its Lord, the Potter (docs/gates/d1-kiln-village.md).
 * Build and run: javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptD1.java
 * java -cp <tmp> GateConceptD1 docs/shots/gates/worlds <scale> <samples>
 */
public class GateConceptD1 extends GateConcept {
   static final Mat
      WETM = mat(CLOTH, 0, .9, 0x59616e, 0x4e5562, 0x66707e), WETD = mat(CLOTH, 0, .9, 0x434955, 0x3a404b, 0x4e5562), GLINT = mat(CLOTH, .12, 1, 0x9db0c4, 0x8ea2b8),
      FIREDM = mat(ROCK, 0, .15, 0xc0623a, 0xae5330, 0xd17a4c), CRACK = mat(GLOW, 3, 0, 0xffa838), HEAT = mat(GLOW, 3.4, 0, 0xff8a2c, 0xffa848, 0xff7420), HEATD = mat(GLOW, 1.3, 0, 0xe85a18, 0xf07024),
      KBRICK = mat(BRICK, 0, .08, 0x96503a, 0x844430, 0xa86248, 0x6e3828), SOOT = mat(BRICK, 0, .05, 0x4a3430, 0x3e2b28, 0x583e38), MUDW = mat(CLOTH, 0, .03, 0xc9b596, 0xbaa688, 0xd6c4a6),
      YARD = mat(ROCK, 0, .35, 0x5a4a42, 0x4e4039, 0x67564c), YARDW = mat(TILE, 0, .9, 0x4a4a52, 0x44444c), HEARTH = mat(TILE, 0, .2, 0xa65a3a, 0x984f32, 0xb46a48), THATCH = mat(PLANK, 0, .05, 0x8a5a3e, 0x7c4e35, 0x9a694a),
      BANDA = mat(ROCK, 0, .02, 0x9a5a40, 0x8c4e36, 0xa86a4e), BANDB = mat(ROCK, 0, .02, 0xb98a66, 0xaa7c5a, 0xc89a76), BANDC = mat(ROCK, 0, .02, 0x6e4638, 0x623c30, 0x7c5244), BANDD = mat(ROCK, 0, .02, 0xd0b898, 0xc2aa8a, 0xdcc6a8),
      GLAZEB = mat(METAL, 0, .8, 0x2c549c, 0x264a8c, 0x3a64ac), WIREM = mat(GLOW, 5, 0, 0x9adfff), STONEW = mat(TILE, 0, .4, 0x7c7a78, 0x6e6c6a, 0x8a8886);

   static double pit(int x, int z) {
      double d = Math.hypot(x, z + 14) - 27;
      if (z > -2) d = Math.max(Math.abs(x) - 26, -30);
      if (d <= 0) return 0;
      double n = 3 * n2(x, z, 7, 5) - 1.5;
      return Math.min(15 + 3 * Math.floor(1.6 * n2(x, z, 16, 9)), 3 * Math.floor(1 + (d + n) / 3.4));
   }

   static Mat strata(int y, int x, int z) {
      int b = Math.floorMod((int) Math.floor(y + 1.4 * n2(x, z, 11, 8)), 9);
      return b < 3 ? BANDA : b == 3 ? BANDD : b < 6 ? BANDB : b == 6 ? BANDD : BANDC;
   }

   /** A bottle kiln, its mouth turned: 0 is to the south. */
   void kiln(double x, double z, double k, double turn, boolean great) {
      double[][] p = {{6.2, 0}, {6.4, 3}, {6.2, 7}, {5.4, 11}, {4.0, 15}, {2.7, 19}, {2.1, 24}, {2.0, 27}, {2.6, 28.6}};
      for (double[] q : p) { q[0] *= k; q[1] *= k; }
      lathe(x, z, p, 18, .7, KBRICK);
      for (int i : new int[] {1, 2, 3, 5}) { blocksAt(0, 0, 0, 0); ring(v(x, p[i][1], z), v(0, 1, 0), p[i][0] + .12, .5, .8, 18, i == 2 ? OLDIRON : SOOT, 0); }
      blocksAt(x, 0, z, turn);
      // the mouth: an arch of brick with the fire behind bars
      double w = 1.9 * k, h = 3.4 * k, f = 6.5 * k;
      box(-w - .8, 0, f - 2, -w, h, f + .9, SOOT); box(w, 0, f - 2, w + .8, h, f + .9, SOOT);
      for (int i = 0; i < 9; i++) { double a = Math.PI * (i + .5) / 9, b = Math.PI * i / 9, c = Math.PI * (i + 1) / 9, r = w + .4; bar(v(Math.cos(b) * r, h + Math.sin(b) * r, f - .4), v(Math.cos(c) * r, h + Math.sin(c) * r, f - .4), v(0, 0, 1), 2.6, .9, i % 2 == 0 ? KBRICK : SOOT); }
      for (int i = 0; i < 9; i++) { double q = -w + 2 * w * i / 8.0, top = h + Math.sqrt(Math.max(0, w * w - q * q)) * .95; box(q - w / 8, 0, f - .9, q + w / 8, top, f - .6, HEAT); }
      for (int i = 1; i < 5; i++) { double q = -w + 2 * w * i / 5.0; box(q - .1, 0, f + .1, q + .1, h + Math.sqrt(w * w - q * q), f + .3, OLDIRON); }
      box(-w, h * .55, f + .1, w, h * .55 + .25, f + .35, OLDIRON);
      double a = Math.toRadians(turn), lx = x + Math.sin(a) * (f + 2.5), lz = z + Math.cos(a) * (f + 2.5);
      light(lx, h * .8, lz, 0xff8030, great ? 900 : 260, 1.4);
      for (int i = 0; i < 9; i++) { double b = Math.PI * 2 * i / 9; box(Math.cos(b) * 2.3 * k - .4, 28.5 * k, Math.sin(b) * 2.3 * k - .4, Math.cos(b) * 2.3 * k + .4, 28.5 * k + .4 + hash(i, 3, 3), Math.sin(b) * 2.3 * k + .4, i % 2 == 0 ? SOOT : HEATD); }
      blocksAt(0, 0, 0, 0);
      disc(v(x, 28.1 * k, z), v(0, 1, 0), 2.2 * k, .3, 6, HEAT);
      light(x, 30 * k, z, 0xff7a30, great ? 220 : 70, 1);
   }

   /** Someone of clay, waiting. */
   void waiter(double x, double y, double z, double turn, int seed, Mat a, Mat b) {
      at(x, y, z, turn, 1.5 + .3 * hash(seed, 1, 1));
      double lean = (hash(seed, 2, 1) - .5) * 3;
      bar(v(0, 0, 0), v(lean * .3, 12, 0), v(1, 0, 0), 7.6, 5.4, b); bar(v(lean * .3, 11, 0), v(lean, 23, .4), v(1, 0, 0), 8.4, 5, a);
      limb(v(lean, 22, 0), v(lean, 26, .5), 3, b); box(lean - 3, 25, -2.6, lean + 3, 31.5, 3.2, a);
      for (int s = -1; s <= 1; s += 2) { limb(v(lean + s * 4.6, 22, 0), v(lean + s * 5.4, 9 + 3 * hash(seed, s, 4), 1.6), 2.6, a); box(lean + s * 1.4 - .8, 27.6, 3, lean + s * 1.4 + .8, 29.2, 3.4, INK); }
      blocksAt(0, 0, 0, 0);
   }

   void pot(double x, double y, double z, double s, int seed) {
      Mat m = new Mat[] {FIREDM, FIREDM, WETM, GLAZEB, MUDW}[(int) (hash(seed, 1, 9) * 5)];
      double[][] p = hash(seed, 2, 9) > .5 ? new double[][] {{.25, 0}, {.52, .4}, {.5, .75}, {.22, 1.05}, {.32, 1.25}} : new double[][] {{.3, 0}, {.4, .2}, {.62, .8}, {.55, 1.2}, {.4, 1.3}};
      for (double[] q : p) { q[0] *= s; q[1] = y + q[1] * s; }
      lathe(x, z, p, 7, .1 * s, m);
   }

   void cottage(double x, double z, double w, double d, double turn, int seed) {
      blocksAt(x, 0, z, turn);
      box(-w / 2, 0, -d / 2, w / 2, 5, d / 2, MUDW); box(-w / 2 - .2, 0, -d / 2 - .2, w / 2 + .2, 1, d / 2 + .2, SOOT);
      for (int i = 0; i <= 3; i++) { double q = -w / 2 + w * i / 3; box(q - .3, 0, d / 2 - .1, q + .3, 5.2, d / 2 + .35, DARKW); box(q - .3, 0, -d / 2 - .35, q + .3, 5.2, -d / 2 + .1, DARKW); }
      box(-w / 2, 4.6, d / 2, w / 2, 5.2, d / 2 + .4, DARKW);
      for (int i = 0; i < 7; i++) { double y = 5 + i * .8, o = d / 2 + 1.2 - i * (d / 2 + 1.2) / 7; box(-w / 2 - 1, y, -o, w / 2 + 1, y + .85, o, i % 2 == 0 ? THATCH : KBRICK); }
      box(-1, 0, d / 2 + .02, .9, 3.2, d / 2 + .3, DARKW); box(w / 2 - 2.6, 1.7, d / 2 + .02, w / 2 - 1.2, 3.3, d / 2 + .3, HEATD); box(-w / 2 + 1.2, 1.7, d / 2 + .02, -w / 2 + 2.6, 3.3, d / 2 + .3, HEATD);
      box(w / 2 - 2, 6, -1, w / 2 - .4, 13, .6, SOOT);
      blocksAt(0, 0, 0, 0);
   }

   void village() {
      land(-70, 70, -90, 30, GateConceptD1::pit, (x, z, y) -> {
         double h = pit(x, z);
         if (h > 0) return strata((int) h - y, x, z);
         double near = Math.min(Math.min(Math.hypot(x - 1, z + 26), Math.hypot(x + 14, z + 12)), Math.hypot(x - 19, z + 8));
         if (near < 7 + hash(x, 5, z) * 1.4) return HEARTH;
         return n2(x, z, 5, 31) > .7 ? YARDW : YARD;
      });
      kiln(1, -42, 1.55, 0, true);
      kiln(-21, -19, .82, 38, false);
      kiln(25, -15, .9, -44, false);
      kiln(-40, -58, .8, 0, false);
      kiln(37, -62, .95, 0, false);
      cottage(-25, 3, 11, 8, 78, 1);
      cottage(29, 4, 11, 8, -74, 2);
      // everyone the Potter could not let go of, on the steps of the pit
      int n = 0;
      for (int row = 1; row <= 4; row++) {
         double r = 27.8 + (row - 1) * 3.4;
         for (int i = 0; i < 26 + row * 3; i++) {
            double a = Math.PI * (1.02 + .96 * i / (25 + row * 3)), x = Math.cos(a) * r, z = -14 + Math.sin(a) * r;
            int bx = (int) Math.floor(x), bz = (int) Math.floor(z);
            double y = pit(bx, bz);
            if (y < 1 || Math.hypot(x - 1, z + 42) < 11.5 || Math.hypot(x + 21, z + 19) < 6 || Math.hypot(x - 25, z + 15) < 6.5 || hash(i, row, 77) > .8) continue;
            waiter(bx + .5, y, bz + .5, Math.toDegrees(Math.atan2(-x, -10 - z)), n++, hash(i, row, 6) > .82 ? FIREDM : WETM, hash(i, row, 6) > .82 ? BANDC : WETD);
         }
      }
      // shelves of ware, and ware on the ground
      for (int s = -1; s <= 1; s += 2) for (int b = 0; b < 2; b++) {
         double x = s * (15.5 + b * 4.5), z = 1.5 - b * 5.6 - (s > 0 ? 1.5 : 0);
         if (s < 0 && b == 1) continue;
         blocksAt(x, 0, z, s * -28);
         for (int e = -1; e <= 1; e += 2) for (int f = -1; f <= 1; f += 2) limb(v(e * 2.4, 0, f * .5), v(e * 2.4, 4.4, f * .5), .24, DARKW);
         for (int f = 0; f < 3; f++) box(-2.7, .8 + f * 1.6, -.7, 2.7, 1 + f * 1.6, .7, DARKW);
         for (int f = 0; f < 3; f++) for (int k = 0; k < 4; k++) { double q = -2 + k * 1.33; double[] c = w(v(q * 16 / 16, 0, 0)); pot(c[0], 1 + f * 1.6, c[2], .85 + .2 * hash(k, f, b), k * 7 + f * 31 + b * 5 + s); blocksAt(x, 0, z, s * -28); }
      }
      for (int i = 0; i < 60; i++) { double a = hash(i, 1, 55) * Math.PI * 2, r = 17 + 8 * hash(i, 2, 55), x = Math.cos(a) * r, z = -13 + Math.sin(a) * r; if (z > 1 || Math.abs(x) < 6 && z > -8 || Math.hypot(x - 1, z + 28) < 6 || Math.hypot(x + 15, z + 12) < 5) continue; pot(x, 0, z, .7 + .9 * hash(i, 3, 55), i + 100); }
      blocksAt(0, 0, 0, 0);
      heaven = d -> {
         double c = cloud(d, 1.0, 41), slit = Math.exp(-Math.pow((d[1] - .2) / .1, 2)) * (.55 + .9 * n2(Math.atan2(d[0], -d[2]) * 40, d[1] * 260, 5, 44));
         double[] a = grade(d[1], 0xb08a70, 0x5a6c7a, 0x2e3a48, .8);
         double k = .45 + 1.25 * c * c * 1.5;
         return v(a[0] * k + slit * .75, a[1] * k + slit * .43, a[2] * k + slit * .17);
      };
   }

   /** The Potter, wet. Sixteenths of a block, feet at 0, face to the south. */
   void potter() {
      // the wheel: a stone disc that runs on its rim's point, slip thrown off it
      shard(v(0, 5, 0), v(0, -1, 0), 6, OLDIRON);
      disc(v(0, 4.6, 0), v(0, 1, 0), 21, 3.4, 9, STONEW); ring(v(0, 4.6, 0), v(0, 1, 0), 21, 1.6, 4.4, 18, OLDIRON, 0); disc(v(0, 6.8, 0), v(0, 1, 0), 18, 1.6, 8, WETD);
      for (int i = 0; i < 15; i++) { double a = Math.PI * 2 * i / 15 + .2 * hash(i, 2, 2), r = 19.4 + hash(i, 1, 2) * 1.6; limb(v(Math.cos(a) * r, 7, Math.sin(a) * r), v(Math.cos(a) * (r + 2), 5 - 4 * hash(i, 3, 2), Math.sin(a) * (r + 2)), 1.6, WETM); }
      // from the waist down it is thrown: ring on ring, as a vessel is
      double[][] sk = {{16, 8}, {17.6, 11}, {18, 14}, {17, 17}, {15, 20}, {12.6, 23}, {10.4, 26}, {8.8, 29}, {8.2, 32}};
      for (int i = 0; i < sk.length; i++) { disc(v(0, sk[i][1], 0), v(.02 * (i % 3 - 1), 1, 0), sk[i][0], 3.4, 8, i % 2 == 0 ? WETM : WETD); if (i % 2 == 1) ring(v(0, sk[i][1] + 1, 0), v(0, 1, 0), sk[i][0] - .1, .7, .7, 16, GLINT, .55); }
      // the body: slabs pressed on with the thumb
      bar(v(0, 32, 0), v(0, 47, 1), v(1, 0, 0), 17, 11, WETM); bar(v(0, 40, 0), v(0, 51, 0), v(1, 0, 0), 23, 12, WETM); bar(v(0, 34, 5.6), v(0, 49, 6.8), v(1, 0, 0), 13, 2, WETD);
      for (int s = -1; s <= 1; s += 2) { limb(v(s * 7, 51, 0), v(s * 14, 47, 0), 9, WETM); bar(v(s * 11, 52, 1), v(s * 16, 49, 1), v(0, 0, 1), 7, 1.2, GLINT); }
      // the apron and its tools
      bar(v(0, 46, 8), v(0, 31, 8.6), v(1, 0, 0), 12, .9, LEATHER); bar(v(0, 32, 9), v(0, 11, 18.6), v(1, 0, 0), 14.6, .9, LEATHER); bar(v(0, 14, 17.7), v(0, 10.4, 19), v(1, 0, 0), 15, 1.2, GLAZEB);
      box(-9.4, 31, -7, 9.4, 33.2, 9.6, HOOD); for (int i = -2; i <= 2; i++) { double x = i * 3.2; limb(v(x, 33, 10.4), v(x + .4, 25 - (i & 1) * 3, 12.6), .7, i % 2 == 0 ? OLDIRON : DARKW); if (i % 2 == 0) box(x - 1, 23.6, 11.6, x + 1.6, 25.6, 13.4, i == 0 ? GLAZEB : BONEW); }
      // the head: a face with no mouth, two thumb marks for eyes and the fire behind them
      limb(v(0, 50, 1), v(0, 57, 2), 6.4, WETD); box(-5.4, 55, -3, 5.4, 65, 6.4, WETM); bar(v(0, 64.6, 7), v(0, 55, 7.6), v(1, 0, 0), 8.6, 1.4, WETM); bar(v(0, 63, 8), v(0, 58.6, 8.8), v(1, 0, 0), 1.6, 1.2, WETD); bar(v(-2.6, 57, 8), v(2.6, 57, 8), v(0, 1, 0), .5, .5, WETD);
      for (int s = -1; s <= 1; s += 2) { box(s * 2.9 - 1.5, 59.4, 7.2, s * 2.9 + 1.5, 62.4, 8, INK); box(s * 2.9 - .8, 60, 7.6, s * 2.9 + .8, 61.6, 8.4, HEAT); limb(v(s * 2.9, 59.6, 8.2), v(s * 3.4, 55.6, 7.8), .6, GLINT); }
      // for a hood, the chimney of a kiln
      double[][] ch = {{10.6, 63}, {11.4, 66}, {11, 70}, {9.4, 74}, {7.2, 78}, {5.4, 82}, {4.4, 87}, {4.2, 92}, {5.6, 95}};
      for (int i = 0; i + 1 < ch.length; i++) for (int k = 0; k < 12; k++) { double a = Math.PI * 2 * k / 12, c = Math.cos(a), q = Math.sin(a), r = Math.max(ch[i][0], ch[i + 1][0]); bar(v(c * ch[i][0], ch[i][1], q * ch[i][0]), v(c * ch[i + 1][0], ch[i + 1][1], q * ch[i + 1][0]), v(-q, 0, c), 2 * Math.PI * r / 12 * 1.05, 1.4, (k + i) % 5 == 0 ? SOOT : KBRICK); }
      ring(v(0, 64, 0), v(0, 1, 0), 11.6, 1.2, 2, 14, SOOT, 0); ring(v(0, 73, 0), v(0, 1, 0), 10.2, .8, 1.4, 14, OLDIRON, 0); ring(v(0, 84, 0), v(0, 1, 0), 5.4, .8, 1.2, 12, OLDIRON, 0);
      disc(v(0, 94, 0), v(0, 1, 0), 4.6, .8, 5, HEAT); for (int i = -1; i <= 1; i++) box(i * 3 - .8, 67, 10.6, i * 3 + .8, 71 - Math.abs(i), 11.9, HEAT);
      // the great arms, and a wire between the hands
      double[][] sh = {{-14, 48, 0}, {14, 48, 0}}, el = {{-28, 38, 4}, {27, 42, 4}}, wr = {{-25, 25, 19}, {30, 31, 20}};
      for (int i = 0; i < 2; i++) {
         int s = i * 2 - 1;
         limb(sh[i], el[i], 7.4, WETM); limb(mix(sh[i], el[i], .2), mix(sh[i], el[i], .9), 5.6, WETD); limb(el[i], wr[i], 6.4, WETM); disc(el[i], v(1, 1, 0), 4.6, 5, 5, WETD); ring(mix(el[i], wr[i], .7), sub(wr[i], el[i]), 4.6, 1, 1.6, 9, GLAZEB, 0);
         bar(mix(el[i], wr[i], .1), mix(el[i], wr[i], .6), v(1, 0, 0), 2, 7, GLINT);
         double[] h = v(wr[i][0], wr[i][1] - 3, wr[i][2] + 3); limb(wr[i], h, 8, WETM);
         for (int f = 0; f < 4; f++) { double[] a = v(h[0] - s * 1 + (f - 1.5) * 2.4, h[1] - 2, h[2] + 2.6), b = v(a[0] - s * 1.2, a[1] - 5, a[2] + 3.4), c = v(b[0] - s * 2.4, b[1] - 3.6, b[2] - 1.4); limb(a, b, 2.2, WETM); limb(b, c, 1.8, WETD); }
         for (int f = 0; f < 4; f++) { double[] p = mix(el[i], wr[i], .15 + .24 * f); limb(p, v(p[0] + .4, p[1] - 4 - 5 * hash(f, i, 8), p[2]), 1.3, WETM); }
      }
      limb(v(-28, 16.4, 24), v(33, 22, 26), .55, WIREM); for (int s = -1; s <= 1; s += 2) limb(v(s < 0 ? -28 : 33, s < 0 ? 14 : 19.6, s < 0 ? 24 : 26), v(s < 0 ? -28 : 33, s < 0 ? 19 : 25, s < 0 ? 24 : 26), 1.6, DARKW);
      // two arms more, that never leave the work
      for (int s = -1; s <= 1; s += 2) { limb(v(s * 9, 41, -3), v(s * 18, 52, -9), 4.6, WETD); limb(v(s * 18, 52, -9), v(s * 25, 66, -5), 4, WETM); double[] h = v(s * 25.6, 68, -4); limb(v(s * 25, 65, -5), h, 5.4, WETM); for (int f = 0; f < 4; f++) limb(v(h[0] + (f - 1.5) * 1.8, h[1], h[2]), v(h[0] + (f - 1.5) * 3, h[1] + 6, h[2] + 1.6), 1.4, WETM); double[][] q = s < 0 ? new double[][] {{2, 74}, {5.4, 78}, {5, 82}, {2.4, 85}, {3.4, 87.4}} : new double[][] {{2.4, 74}, {6.4, 77}, {7, 80}, {6.6, 80.6}}; for (int i = 0; i + 1 < q.length; i++) for (int k = 0; k < 9; k++) { double a = Math.PI * 2 * k / 9, c = Math.cos(a), e = Math.sin(a); bar(v(h[0] + c * q[i][0], q[i][1], h[2] + e * q[i][0]), v(h[0] + c * q[i + 1][0], q[i + 1][1], h[2] + e * q[i + 1][0]), v(-e, 0, c), 2 * Math.PI * Math.max(q[i][0], q[i + 1][0]) / 9 * 1.05, .9, s < 0 ? FIREDM : GLAZEB); } }
   }

   public static void main(String[] args) throws Exception {
      File dir = new File(args[0]); dir.mkdirs();
      double scale = Double.parseDouble(args[1]); int spp = Integer.parseInt(args[2]);
      GateConceptD1 c = new GateConceptD1();
      c.village();
      c.at(4.4, 0, -1.4, -18, 2.15); c.potter(); c.blocksAt(0, 0, 0, 0);
      // one baked and one still wet, before the fire that does it
      c.waiter(-9.2, 0, 2.4, 62, 501, FIREDM, BANDC); c.waiter(-5.4, 0, -4.4, 40, 502, WETM, WETD);
      for (int i = 0; i < 7; i++) { double y = .5 + i * .28; double y0 = y * 1.2, q = Math.toRadians(62); c.limb(v(-9.2 + Math.sin(q) * .33 + .3 * (hash(i, 1, 3) - .5), y0, 2.4 + Math.cos(q) * .33), v(-9.2 + Math.sin(q) * .33 + .4 * (hash(i, 2, 3) - .5), y0 + .36, 2.4 + Math.cos(q) * .33 - .4 * (hash(i, 4, 3) - .5)), .09, CRACK); }
      c.hunterAt(-4.4, 0, 9.6, 16);
      c.sun(-160, 60, -190, 0xffb070, .55); c.sun(60, 120, 90, 0x8ea6c4, .5); c.light(-12, 11, 15, 0xd8e4ff, 330, 2); c.light(10, 34, 26, 0x90a8c8, 1700, 6);
      c.eye = v(-6.2, 2.8, 17.2); c.look = v(1, 13.5, -20); c.fov = 80; c.ambient = v(.12, .13, .16); c.fog = v(.17, .13, .12); c.fogDepth = 330; c.exposure = 1.1;
      c.render(new File(dir, "d1-kiln-village.png"), (int) (1600 * scale), (int) (1000 * scale), spp);
   }
}
