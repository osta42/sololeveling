import java.io.File;

/**
 * Concept art for gate e6, Kite Hill, and its Lord, the Kitemaker (docs/gates/e6-kite-hill.md).
 * Build and run: javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptE6.java
 * bash tools/preview-turn.sh java -Xmx1500m -cp <tmp> GateConceptE6 docs/shots/gates/worlds <scale> <samples>
 */
public class GateConceptE6 extends GateConcept {
   static final Mat
      RED = mat(CLOTH, .06, .05, 0xd8402f, 0xc93728, 0xe44c39), YEL = mat(CLOTH, .08, .05, 0xf4bc2e, 0xe8ae22, 0xfbca45), BLU = mat(CLOTH, .06, .05, 0x2f7fd0, 0x276fbd, 0x3c8fe0), WHI = mat(CLOTH, .1, .05, 0xf4ecd8, 0xe8dfc8, 0xfdf7e8),
      TUR = mat(CLOTH, .06, .05, 0x24a79a, 0x1e968a, 0x30b9ab), PNK = mat(CLOTH, .06, .05, 0xe8709a, 0xdb608b, 0xf284ab), ORA = mat(CLOTH, .07, .05, 0xf08030, 0xe27224, 0xf99044), NAVY = mat(CLOTH, .02, .05, 0x243a70, 0x1e3160, 0x2c4580), VIO = mat(CLOTH, .05, .05, 0x7a55b8, 0x6c49a6, 0x8a64c8),
      BAMB = mat(PLANK, .02, .3, 0xd8b45c, 0xc8a44e, 0xe4c26e), BAMK = mat(PLANK, 0, .2, 0x9a7a34, 0x8a6c2c), LINE = mat(CLOTH, .3, 0, 0xf4f0e4), STRAW = mat(PLANK, .02, .05, 0xe2c273, 0xd2b160, 0xeed088), SKIN = mat(CLOTH, .02, .1, 0xb87850, 0xa96c46, 0xc6865e), BEARD = mat(CLOTH, .1, .1, 0xf6f4ee, 0xe6e4de),
      LEATH = mat(CLOTH, 0, .15, 0x7a4a2a, 0x6c4024, 0x885634), BRASS = mat(METAL, .06, .9, 0xe0ac44, 0xcc9a38), GLASS = mat(CRYSTAL, .3, 1, 0x8fd8f4, 0xa8e4fa), DARKC = mat(CLOTH, 0, .1, 0x33281f, 0x2a2019),
      TURF = mat(ROCK, 0, .02, 0x62a83c, 0x58993a, 0x70b848), TURFL = mat(ROCK, 0, .02, 0x86c44c, 0x7ab644, 0x94d058), SILV = mat(ROCK, .03, .02, 0xc4e08c, 0xb6d480, 0xd2ea9c), PATH = mat(ROCK, 0, .03, 0xc8a878, 0xb8986a, 0xd4b686), STONEG = mat(ROCK, 0, .08, 0x8c9096, 0x7e8288, 0x9ca0a6), STONEL = mat(ROCK, 0, .08, 0xb4b6b2, 0xa6a8a4, 0xc4c6c0),
      WASH = mat(BRICK, 0, .05, 0xf0e8d8, 0xe4dbc8, 0xf8f2e6), TIMBER = mat(PLANK, 0, .1, 0x7a5232, 0x6c472a, 0x885e3c), SHING = mat(BRICK, 0, .1, 0xb84e36, 0xa8442e, 0xc65a40), LEAFY = mat(ROCK, 0, .02, 0x3f8a3a, 0x387c34, 0x4a9a44);
   static final Mat[] GAY = {RED, YEL, BLU, WHI, TUR, PNK, ORA, VIO};
   /** Where the wind goes. */
   static final double[] WIND = norm(v(1, 0, -.35));

   static double[] add(double[] a, double[] b, double k) { return v(a[0] + b[0] * k, a[1] + b[1] * k, a[2] + b[2] * k); }

   /** A kite of a kind: middle, the way its spine goes up, the way it looks, size in blocks. */
   void kite(int kind, double[] c, double[] up, double[] n, double r, int seed, boolean near) {
      n = norm(n);
      double[] s = norm(cross(up, n)), u = cross(n, s), back = v(-n[0], -n[1], -n[2]);
      Mat a = GAY[Math.floorMod(seed * 3 + 1, 8)], b = GAY[Math.floorMod(seed * 5 + 3, 8)], d = GAY[Math.floorMod(seed * 7 + 6, 8)];
      if (a == b) b = WHI;
      double t = near ? .05 : .09;
      if (kind == 0) { // the diamond, in quarters
         int k = near ? 9 : 4;
         for (int i = 0; i < k; i++) for (int e = -1; e <= 1; e += 2) {
            double h0 = -1.5 + 2.5 * i / k, h1 = -1.5 + 2.5 * (i + 1) / k, m = (h0 + h1) / 2, w = m > .1 ? (1 - m) / .9 * .86 : (m + 1.5) / 1.6 * .86;
            bar(add(add(c, u, h0 * r), s, e * w * r * .5), add(add(c, u, h1 * r), s, e * w * r * .5), s, w * r, t, (m > .1) == (e > 0) ? a : b);
         }
         if (near) { limb(add(add(c, u, -1.52 * r), n, .06), add(add(c, u, 1.04 * r), n, .06), .07, BAMB); limb(add(add(add(c, u, .1 * r), s, -.88 * r), n, .06), add(add(add(c, u, .1 * r), s, .88 * r), n, .06), .07, BAMB); }
      } else if (kind == 1) { // the box, in two cells
         for (int e = -1; e <= 1; e += 2) for (int q = 0; q < 4; q++) { double[] o = q < 2 ? s : n, o2 = q < 2 ? n : s; double g = (q & 1) == 0 ? .5 : -.5; bar(add(add(c, u, (e * .62 - .28) * r), o, g * r), add(add(c, u, (e * .62 + .28) * r), o, g * r), o2, r, t, q < 2 ? a : b); }
         for (int i = 0; i < 4; i++) limb(add(add(add(c, u, -r), s, ((i & 1) - .5) * r), n, ((i >> 1) - .5) * r), add(add(add(c, u, r), s, ((i & 1) - .5) * r), n, ((i >> 1) - .5) * r), .07, BAMB);
      } else if (kind == 2) { // the bird: two swept wings, a body and a fork
         for (int e = -1; e <= 1; e += 2) for (int i = 0; i < 5; i++) { double w = (i + .5) / 5; bar(add(add(add(c, u, (.55 - w * w * .55 - (1 - w) * .5) * r), s, e * w * 1.7 * r), back, w * w * .4 * r), add(add(add(c, u, (.62 - w * w * .55) * r), s, e * w * 1.7 * r), back, w * w * .4 * r), s, .36 * r, t, i == 4 ? d : i % 2 == 0 ? a : b); }
         bar(add(c, u, -.9 * r), add(c, u, .9 * r), s, .34 * r, .16 * r, a); for (int e = -1; e <= 1; e += 2) bar(add(c, u, -.8 * r), add(add(c, u, -1.6 * r), s, e * .5 * r), s, .22 * r, t, b);
      } else if (kind == 3) { // the wheel
         disc(c, n, r, t, near ? 9 : 5, a); disc(add(c, n, .05), n, r * .68, t, near ? 8 : 4, b); disc(add(c, n, .1), n, r * .34, t, 5, d);
      } else { // the fish: a mouth of a hoop and a long body
         for (int i = 0; i < 6; i++) { double w = (.62 - i * .07) * r; double[] p = add(add(c, WIND, i * .62 * r), v(0, 1, 0), .16 * r * Math.sin(i * 1.2 + seed)), q = add(add(c, WIND, (i + 1.05) * .62 * r), v(0, 1, 0), .16 * r * Math.sin((i + 1) * 1.2 + seed)); bar(p, q, v(0, 1, 0), w, w * .8, i % 2 == 0 ? a : b); }
         double[] e = add(c, WIND, 6 * .62 * r); for (int k = -1; k <= 1; k += 2) bar(e, add(add(e, WIND, .8 * r), v(0, 1, 0), k * .5 * r), v(0, 1, 0), .4 * r, t, d); ring(c, WIND, .5 * r, .12 * r, .12 * r, 8, WHI, 0);
         return;
      }
      // the tail streams on the wind
      double[] p = add(c, u, kind == 0 ? -1.5 * r : -r); int links = near ? 9 : 4;
      for (int i = 0; i < links; i++) { double[] q = add(add(p, WIND, .42 * r), v(0, 1, 0), (-.22 + .3 * Math.sin(i * 1.3 + seed)) * r); limb(p, q, near ? .05 : .08, LINE); if (kind != 3 || i % 2 == 0) bar(add(q, v(0, 1, 0), -.2 * r), add(q, v(0, 1, 0), .2 * r), WIND, .16 * r, t, GAY[(seed + i) % 8]); p = q; }
   }

   static double hill(int x, int z) {
      double d = Math.hypot(x * .92, z + 12), top = 6;
      double h = d < 11 ? top : d < 33 ? top - (d - 11) * .3 : top - 6.6 - (d - 33) * .55;
      return 1 + h;
   }

   void tufts(double x, double z, int seed) {
      double y = Math.floor(hill((int) Math.floor(x), (int) Math.floor(z)));
      for (int k = 0; k < 4; k++) { double a = x + (hash(seed, k, 3) - .5) * .7, b = z + (hash(seed, k, 4) - .5) * .7, h = .3 + .38 * hash(seed, k, 5); double[] m = v(a + WIND[0] * h * .3, y + h * .6, b + WIND[2] * h * .3); limb(v(a, y, b), m, .055, TURFL); limb(m, v(a + WIND[0] * h * 1.1, y + h * .78, b + WIND[2] * h * 1.1), .045, SILV); }
   }

   void place() {
      land(-62, 62, -70, 34, GateConceptE6::hill, (x, z, y) -> {
         double p = x + 1.5 - 5 * Math.sin((z - 12) * .13);
         if (y == 0 && Math.abs(p) < 1.7 + n2(x, z, 3, 4) && z > -8) return PATH;
         // the gust, running over the grass in silver bars
         double g = x * WIND[0] + z * WIND[2] + 3 * n2(x, z, 9, 3);
         return Math.floorMod((int) Math.floor(g), 13) < 3 ? SILV : n2(x, z, 5, 11) > .55 ? TURFL : TURF;
      });
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 1500; i++) { double x = (hash(i, 1, 31) - .5) * 60, z = 22 - 46 * hash(i, 2, 31); if (Math.abs(x + 1.5 - 5 * Math.sin((z - 12) * .13)) < 2 && z > -8) continue; tufts(x, z, i); if (i % 5 == 0) { double y = Math.floor(hill((int) Math.floor(x), (int) Math.floor(z))); box(x + .3, y + .4, z - .1, x + .55, y + .62, z + .15, new Mat[] {RED, WHI, YEL, BLU}[i / 5 % 4]); } }
      // standing stones, that break the wind
      double[][] st = {{-17.5, 0, 4.4, 12}, {9.6, -20, 5.2, -14}, {-24, -9, 4.4, 30}, {13.5, -7, 3.6, 22}, {17, 4, 3, 40}};
      for (double[] s : st) { blocksAt(s[0], hill((int) s[0], (int) s[1]) - .3, s[1], s[3]); for (int k = 0; k < 5; k++) { double w = 1.35 - k * .13 + .12 * hash(k, (int) s[2] * 7, 3), y = s[2] / 5 * k; box(-w, y, -.6 + .03 * k, w, y + s[2] / 5 + .02, .6 - .03 * k, k % 2 == 0 ? STONEG : STONEL); } box(-1.4, 0, .5, 1.3, .5, .9, LEAFY); disc(v(0, s[2] * .62, .58), v(0, 0, 1), .42, .1, 6, STONEL); ring(v(0, s[2] * .62, .62), v(0, 0, 1), .62, .12, .1, 12, STONEL, 0); for (int k = 0; k < 6; k++) { double q = Math.min(1, k / 5.0); limb(v(-1.2 + 2.4 * q, s[2] * .84 + .2 * Math.abs(q - .5), .66), v(-1.2 + 2.4 * q + .5, s[2] * .84 - .3, .74), .22, GAY[k]); } }
      mill();
      kites();
      far();
   }

   void mill() {
      blocksAt(0, 0, 0, 0);
      double x = -15.5, z = -25, y = hill((int) x, (int) z) - 1;
      for (int k = 0; k < 13; k++) { double r = 5 - k * .17; for (int a = -6; a <= 6; a++) for (int b = -6; b <= 6; b++) { double d = Math.hypot(a, b); if (d < r + .3 && d > r - 1.1) set((int) x + a, (int) y + k, (int) z + b, k < 3 ? STONEG : k == 7 ? TIMBER : WASH); } }
      for (int k = 0; k < 8; k++) { double a = Math.PI * 2 * k / 8 + .3; limb(v(x + 5.1 * Math.cos(a), y + 3, z + 5.1 * Math.sin(a)), v(x + 3.4 * Math.cos(a), y + 13, z + 3.4 * Math.sin(a)), .5, TIMBER); }
      ring(v(x, y + 7, z), v(0, 1, 0), 6, .5, 1.6, 20, TIMBER, 0); ring(v(x, y + 8.2, z), v(0, 1, 0), 6.6, .16, .16, 20, TIMBER, 0);
      for (int k = 0; k < 7; k++) disc(v(x, y + 13.2 + k * .8, z), v(0, 1, 0), 4.6 - k * .62, .82, 8, SHING);
      box(x - .4, y + 3.4, z + 4.2, x + 1.2, y + 6, z + 5, TIMBER); box(x - 1.6, y + 9.6, z + 3, x - .2, y + 11.4, z + 4.3, GLASS);
      // sails of old kites, square to the wind
      double[] n = norm(v(.5, 0, 1)), s = norm(cross(v(0, 1, 0), n)), h = add(v(x, y + 13.6, z), n, 5.6); limb(v(x, y + 13.6, z), add(h, n, .6), .8, TIMBER); disc(add(h, n, .4), n, .9, .6, 6, BRASS);
      for (int q = 0; q < 4; q++) { double a = .42 + Math.PI / 2 * q; double[] o = v(s[0] * Math.cos(a), Math.sin(a), s[2] * Math.cos(a)), e = cross(n, o); limb(h, add(h, o, 11), .34, TIMBER); for (int k = 0; k < 7; k++) { double[] m = add(h, o, 2.4 + k * 1.25); bar(add(m, e, .1), add(m, e, 3), o, 1.2, .1, GAY[(q * 3 + k * 5) % 8]); limb(add(m, o, .62), add(add(m, o, .62), e, 3.1), .13, BAMB); } limb(add(add(h, o, 1.8), e, 3), add(add(h, o, 10.9), e, 3), .16, BAMB); }
   }

   void kites() {
      blocksAt(0, 0, 0, 0);
      double[] face = norm(add(v(0, -.42, 0), WIND, -1)), up = norm(v(WIND[0] * .5, 1, WIND[2] * .5)), toEye = norm(v(-.1, -.35, 1));
      double[][] near = {{-13, 12, -7, 1.9, 0}, {-3.5, 19.5, -14, 2.3, 0}, {-22, 21, -16, 2.1, 4}, {21, 19, -13, 2.2, 2}, {15.5, 27, -22, 2.6, 1}, {-9, 29, -26, 2.8, 2}, {28, 11, -14, 1.9, 0}, {4, 32, -30, 2.4, 3}, {-27, 32, -32, 2.7, 0}, {33, 27, -34, 2.9, 4}, {-1, 13.2, -31, 1.5, 3}, {24, 34, -40, 3, 0}};
      for (int i = 0; i < near.length; i++) {
         double[] k = near[i], c = v(k[0], k[1], k[2]), n = norm(add(face, toEye, .95));
         kite((int) k[4], c, up, n, k[3], i + 2, true);
         double gx = c[0] - (9 + k[1] * .55), gz = c[2] + 4 + k[1] * .15; double[] g = v(gx, Math.max(-14, hill((int) gx, (int) gz)), gz), last = c;
         for (int q = 1; q <= 12; q++) { double t = q / 12.0; double[] p = mix(c, g, t); p[1] -= 2.4 * 4 * t * (1 - t) * .5; limb(last, p, .035, LINE); last = p; }
      }
      for (int i = 0; i < 200; i++) {
         double z = -45 - 170 * Math.pow(hash(i, 2, 61), .8), x = (hash(i, 1, 61) - .5) * 1.75 * -z + 4, y = 9 + (-z) * (.08 + .72 * hash(i, 3, 61)); 
         kite(i % 9 == 4 ? 4 : i % 4 == 3 ? 3 : i % 4 == 2 ? 2 : i % 7 == 1 ? 1 : 0, v(x, y, z), up, norm(add(face, toEye, 1.1)), 2.1 + 2.4 * hash(i, 4, 61), i, false);
      }
   }

   void far() {
      for (int x = -390; x <= 390; x += 5) for (int z = -390; z <= -72; z += 5) {
         double y = -34 + 26 * n2(x, z, 90, 8) + 9 * n2(x, z, 34, 9) - Math.max(0, -z - 200) * .1; int fx = Math.floorDiv(x + (int) (14 * n2(x, z, 60, 5)), 34), fz = Math.floorDiv(z, 26);
         double q = hash(fx, 5, fz); part(x, y - 40, z, x + 5, y, z + 5, q > .82 ? YELF : q > .5 ? TURFL : q > .3 ? TURF : LEAFY);
      }
   }
   static final Mat YELF = mat(ROCK, 0, .02, 0xe0c850, 0xd4bc44, 0xead45e);

   /** The Kitemaker: 60 units to the hat. He wears what he sews, and his great kite for wings. */
   void maker() {
      double[] w = norm(v(1, 0, -.55)); // the wind, as he feels it
      // legs like a heron's: one bent
      for (int s = -1; s <= 1; s += 2) {
         double[] hip = v(s * 2.6, 26, 0), knee = v(s * 4.4, 15.6, s > 0 ? 3.6 : -1), foot = v(s * 5, 2.4, s > 0 ? 1.6 : -3.4);
         limb(hip, knee, 4.2, NAVY); disc(knee, v(1, 0, 0), 2.3, 3.4, 5, LEATH); limb(knee, foot, 2.5, WHI);
         for (int k = 0; k < 5; k++) { double[] p = mix(knee, foot, .16 + k * .19); disc(p, sub(foot, knee), 1.7, .7, 4, k % 2 == 0 ? RED : LEATH); }
         box(foot[0] - 2, 0, foot[2] - 2, foot[0] + 2, 3.4, foot[2] + 4.6, LEATH); box(foot[0] - 2.1, 0, foot[2] - 2.2, foot[0] + 2.1, .9, foot[2] + 4.9, DARKC); box(foot[0] - 1.2, 1.6, foot[2] + 4.4, foot[0] + 1.2, 3.8, foot[2] + 6, LEATH);
      }
      // the coat, its long tails sewn from kites and gone with the wind
      box(-4.6, 25, -3, 4.6, 43, 3, BLU); box(-3.4, 26, 2.8, 3.4, 42.6, 3.7, WHI); box(-4.9, 38, -3.3, 4.9, 43.6, 3.3, BLU);
      for (int s = -1; s <= 1; s += 2) { bar(v(s * 3.2, 43.4, 3.4), v(s * 2.6, 26, 4), v(1, 0, 0), 2.6, 1, RED); for (int k = 0; k < 3; k++) box(s * 2.9 - .5, 30 + k * 4, 4, s * 2.9 + .5, 31 + k * 4, 4.9, BRASS); }
      for (int i = 0; i < 9; i++) { double a = Math.PI * (1.02 + .98 * i / 8); double[] p = v(Math.cos(a) * 4.8, 27, Math.sin(a) * 3.4); Mat m = GAY[(i * 3 + 2) % 8]; double[] last = p; for (int k = 0; k < 5; k++) { double[] q = add(add(last, w, 2.5 + k * .45), v(0, 1, 0), -3.6 + k * .62 + .8 * Math.sin(i * 1.7 + k)); bar(last, q, v(Math.abs(p[2]) > 2 ? 1 : .3, 0, Math.abs(p[2]) > 2 ? .2 : 1), 3.4 - k * .18, .7, k % 2 == 0 ? m : GAY[(i * 3 + k + 3) % 8]); last = q; } }
      // belt with what he works with
      box(-5, 25, -3.4, 5, 27.6, 4, LEATH); box(-1.4, 24.8, 3.8, 1.4, 27.8, 4.9, BRASS); disc(v(-4, 23.4, 4), v(1, 0, .4), 2, 2, 6, YEL); disc(v(-4, 23.4, 4), v(1, 0, .4), 2.5, .6, 6, BAMB); limb(v(3.6, 25, 4), v(4, 19.6, 4.6), 1, BAMB); limb(v(2, 25, 4.2), v(1.8, 20.6, 4.8), .8, BRASS);
      // arms: rolled sleeves, big hands; one with the spar
      double[] sr = v(-6, 41.6, 0), er = v(-12, 35, 2.6), hr = v(-13.6, 29, 9.4);
      limb(sr, er, 4, BLU); limb(er, hr, 2.6, SKIN); disc(mix(er, hr, .12), sub(hr, er), 2.2, 1.6, 5, RED); box(hr[0] - 1.8, hr[1] - 1.8, hr[2] - 1.6, hr[0] + 1.8, hr[1] + 1.8, hr[2] + 2, SKIN);
      limb(v(-16.6, 4, 12), v(-9.8, 61, 6), 1.5, BAMB); for (int k = 0; k < 7; k++) { double[] p = mix(v(-16.6, 4, 12), v(-9.8, 61, 6), .07 + k * .14); disc(p, v(.12, 1, -.1), 1.05, .5, 4, BAMK); }
      bar(v(-9.9, 60, 6), v(-9.2, 67, 5.4), v(1, 0, 0), 2.6, .7, STEEL); shard(v(-9.2, 66, 5.4), v(-5.6, 73, 5), 1.9, STEEL); double[] rb = v(-10, 58.6, 6); for (int r = 0; r < 3; r++) { double[] last = rb; for (int k = 0; k < 7; k++) { double[] q = add(add(last, w, 2.8), v(0, 1, 0), -.7 + 1.2 * Math.sin(k * 1.2 + r * 2)); bar(last, q, v(0, 1, 0), 1.2, .4, r == 0 ? RED : r == 1 ? YEL : WHI); last = q; } }
      double[] sl = v(6, 41.6, 0), el = v(12.4, 44, 3), hl = v(17, 50.6, 5.4);
      limb(sl, el, 4, BLU); limb(el, hl, 2.6, SKIN); disc(mix(el, hl, .12), sub(hl, el), 2.2, 1.6, 5, RED); box(hl[0] - 1.7, hl[1], hl[2] - 1.5, hl[0] + 1.7, hl[1] + 3.4, hl[2] + 1.8, SKIN); for (int k = 0; k < 4; k++) limb(v(hl[0] - 1.4 + k * .95, hl[1] + 3, hl[2]), v(hl[0] - 2 + k * 1.4, hl[1] + 6.4, hl[2] + .6), .8, SKIN); limb(v(hl[0] - 1.4, hl[1] + 1, hl[2] + .6), v(hl[0] - 4, hl[1] + 3, hl[2] + 1), .9, SKIN);
      // scarf
      disc(v(0, 44, 0), v(0, 1, 0), 4.4, 2.4, 6, YEL); double[] sc = v(2.4, 44, -2.4); for (int k = 0; k < 8; k++) { double[] q = add(add(sc, w, 2.8), v(0, 1, 0), .5 * Math.cos(k * .9) + .2); bar(sc, q, v(0, 1, 0), 2.6, .7, k % 2 == 0 ? YEL : ORA); sc = q; }
      // a brown face, goggles, and moustaches that the wind has taken
      box(-3.7, 45, -3.4, 3.7, 53, 3.4, SKIN); box(-4, 46.6, -3.8, 4, 52, 1.4, BEARD); box(-1, 47.6, 3.2, 1, 50, 5.4, SKIN); box(-1.3, 47.4, 3.6, 1.3, 48.4, 5.8, SKIN);
      for (int s = -1; s <= 1; s += 2) { disc(v(s * 1.95, 50.6, 3.7), v(0, 0, 1), 1.75, 1, 6, BRASS); disc(v(s * 1.95, 50.6, 4.2), v(0, 0, 1), 1.25, .7, 6, GLASS); double[] m = v(s * .6, 47.2, 4.6); for (int k = 0; k < 5; k++) { double[] q = add(add(m, w, s > 0 ? 1.9 : .7), v(s < 0 ? -.5 : .2, -.35 + .12 * k, 0), 1); limb(m, q, 1.7 - k * .22, BEARD); m = q; } }
      box(-4, 49.8, -3.9, 4, 51.2, 3.6, LEATH); for (int k = 0; k < 4; k++) { double[] m = v(-2 + k * 1.3, 45.6, 3); double[] q = add(m, w, 2.2); q[1] -= 3.4 - k * .2; limb(m, q, 1.7, BEARD); limb(q, add(add(q, w, 2.6), v(0, 1, 0), -1.4), 1.1, BEARD); }
      // the hat: a round of straw tilted at the wind
      double[] hn = v(-.16, 1, .1); disc(v(0, 53.4, 0), hn, 9, .8, 11, STRAW); disc(v(0, 54.2, 0), hn, 6.6, 1.1, 9, STRAW); disc(v(0, 55.4, 0), hn, 4.3, 1.8, 8, STRAW); disc(v(-.3, 57.2, .2), hn, 2.4, 2, 6, STRAW); ring(v(0, 55.2, 0), hn, 4.5, .5, 1.3, 14, RED, 0); ring(v(0, 53.4, 0), hn, 8.9, .5, .9, 22, BAMK, 0);
      great();
   }

   /** What he is proudest of: red and gold, with a sun on it, twice as wide as he is tall. */
   void great() {
      double cy = 47, z = -7;
      for (int i = 0; i < 26; i++) for (int s = -1; s <= 1; s += 2) {
         double h0 = -46 + i * 3, m = h0 + 1.5, w = m > 6 ? (32 - m) / 26 * 40 : (m + 46) / 52 * 40, b = -.0022 * w * w;
         if (w <= 0) continue;
         bar(v(s * w * .25, cy + h0, z + b * .2), v(s * w * .25, cy + h0 + 3.05, z + b * .2), v(1, 0, 0), w * .5, .6, (m > 6) == (s > 0) ? RED : YEL);
         bar(v(s * w * .75, cy + h0, z + b), v(s * w * .75, cy + h0 + 3.05, z + b), v(1, 0, s * -.12), w * .5 + .4, .6, (m > 6) == (s > 0) ? RED : YEL);
         bar(v(s * (w - 1), cy + h0, z + b - .3), v(s * (w - 1), cy + h0 + 3.05, z + b - .3), v(1, 0, 0), 2, .9, NAVY);
      }
      limb(v(0, cy - 47, z + .9), v(0, cy + 33, z + .9), 1.5, BAMB); limb(v(-41, cy + 6, z - 2.6), v(0, cy + 6, z + 1), 1.4, BAMB); limb(v(41, cy + 6, z - 2.6), v(0, cy + 6, z + 1), 1.4, BAMB);
      disc(v(0, cy + 15, z + .5), v(0, 0, 1), 7.6, .7, 10, WHI); disc(v(0, cy + 15, z + .9), v(0, 0, 1), 5.6, .7, 9, ORA); for (int k = 0; k < 14; k++) { double a = Math.PI * 2 * k / 14; limb(v(Math.cos(a) * 8.6, cy + 15 + Math.sin(a) * 8.6, z + .5), v(Math.cos(a) * 11.6, cy + 15 + Math.sin(a) * 11.6, z + .4), 1.2, WHI); }
      double[] w = norm(v(1, 0, -.55));
      for (int s = -1; s <= 1; s += 2) { double[] last = v(s * 40, cy + 5, z - 2.6); for (int k = 0; k < 9; k++) { double[] q = add(add(last, w, 3.4), v(0, 1, 0), -1.5 + 1.6 * Math.sin(k + s)); bar(last, q, v(0, 1, 0), 2.4, .5, GAY[(k + s + 1) % 8]); last = q; } }
   }

   public static void main(String[] args) throws Exception {
      double scale = Double.parseDouble(args[1]);
      int spp = Integer.parseInt(args[2]);
      boolean place = args.length < 4;
      GateConceptE6 c = new GateConceptE6();
      if (place) {
         c.place();
         c.at(3.4, hill(3, -2), -1.2, -14, 1.75);
         c.maker();
         c.hunterAt(-4.6, hill(-5, 4), 4.4, 34);
         c.sun(-150, 190, 150, 0xfff0d2, 2.5);
         c.heaven = d -> { double q = cloud(d, 2.1, 17), k = Math.max(0, Math.min(1, (q - .5) * 5)) * Math.max(0, Math.min(1, (d[1] - .04) * 9)), sh = Math.max(0, Math.min(1, (q - .62) * 5)); double[] a = grade(d[1], 0xc2e6fa, 0x6cbcf4, 0x3a8ae0, .92); return v(a[0] * (1 - k) + k * (.98 - .22 * sh), a[1] * (1 - k) + k * (1 - .17 * sh), a[2] * (1 - k) + k * (1.02 - .1 * sh)); };
         c.eye = v(-5.2, 8.6, 12.4); c.look = v(1.4, 12.6, -14); c.fov = 76; c.ambient = v(.34, .42, .54); c.fog = v(.6, .78, .92); c.fogDepth = 330; c.exposure = .8;
      } else {
         c.land(-12, 12, -12, 12, (x, z) -> 0, (x, z, y) -> TURF);
         c.at(0, 0, 0, 0, 1); c.maker(); c.light(-5, 7, 9, 0xfff4e0, 160, 1.5); c.eye = v(0, 2.8, 8); c.look = v(0, 2.3, 0); c.fov = 56; c.ambient = v(.4, .42, .46); c.fogDepth = 200;
      }
      c.render(new File(args[0], place ? "e6-kite-hill.png" : "e6-figure.png"), (int) (1600 * scale), (int) (1000 * scale), spp);
   }
}
