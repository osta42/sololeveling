import java.io.File;
import java.util.Arrays;

/**
 * Concept art for gate s6, The Thousand Swords, and its Lord (docs/gates/s6-thousand-swords.md). Uses GateConcept's ray tracer.
 * Build and run: javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptS6.java
 * java -cp <tmp> GateConceptS6 docs/shots/gates/worlds <scale> <samples> [scene ...]
 */
public class GateConceptS6 extends GateConcept {
   static final Mat
      STRAW = mat(ROCK, 0, .05, 0xc2ab7a, 0xb39c6c, 0xd0ba8a, 0xa8905f), PLUME = mat(CLOTH, .05, .1, 0xe8dcb8, 0xdccda4, 0xf3e9cc), LOAM = mat(ROCK, 0, .05, 0x7a6248, 0x6b553e, 0x897055), PATH = mat(ROCK, 0, .1, 0xa99b86, 0x9a8c78, 0xb8ab97),
      DARKST = mat(METAL, 0, .9, 0x6f747e, 0x626771, 0x7e838d), PALEST = mat(METAL, 0, 1, 0xc4c8cc, 0xb4b9be, 0xd6d9dc), RUSTY = mat(METAL, 0, .4, 0x7d5a45, 0x6b4c3a, 0x8f6a52), GRIPD = mat(CLOTH, 0, .1, 0x2b2422, 0x231d1b), BRASSY = mat(METAL, 0, .8, 0xa88448, 0x98763e, 0xbb9656),
      INKC = mat(CLOTH, 0, .05, 0x23252f, 0x1c1e27, 0x2c2f3a), INKD = mat(CLOTH, 0, .05, 0x15161d, 0x101116), IVORYC = mat(CLOTH, 0, .1, 0xd8cdb6, 0xcbbfa7, 0xe4dac5), WRAP = mat(CLOTH, 0, .05, 0xb9ab92, 0xa99b82, 0xc8bba3), FACE = mat(CLOTH, 0, .15, 0xb88f72, 0xab8367, 0xc49b7e), HAIRW = mat(CLOTH, 0, .2, 0xe2e0dc, 0xd2d0cc, 0xf0eeea),
      NIGHT = mat(METAL, 0, 1, 0x1a1c26, 0x12131b, 0x242735), EDGE = mat(GLOW, 1.5, 0, 0xfff6e0), SUNF = mat(GLOW, 5.2, 0, 0xffe2a8), KVERM = mat(CLOTH, .04, .05, 0xc23a2a, 0xac3022, 0xd24a38), KINDI = mat(CLOTH, .03, .05, 0x34507a, 0x2b4468, 0x40608e), KOCHR = mat(CLOTH, .03, .05, 0xd09a3a, 0xbd8a30, 0xe0ac4c), KTEAL = mat(CLOTH, .03, .05, 0x3e7a70, 0x346a61, 0x4a8c80), KPLUM = mat(CLOTH, .03, .05, 0x6e3a5c, 0x5e304e, 0x80486c), KBONE = mat(CLOTH, .03, .05, 0xd6c8ac, 0xc6b89c);
   static final Mat[] KNOT = {KVERM, KINDI, KOCHR, KTEAL, KPLUM, KBONE};

   /** One planted sword, its point in the ground at the origin: seven kinds. Its knot stands out in a wind that has stopped. */
   void sword(int kind, Mat knot, int seed) {
      Mat st = kind == 6 ? RUSTY : seed % 5 == 0 ? RUSTY : seed % 3 == 0 ? DARKST : PALEST;
      double l = new double[] {20, 32, 19, 24, 13, 17, 9}[kind], w = new double[] {2, 3.4, 2, 1, 2.8, 3, 2.4}[kind], g = new double[] {4, 6.4, 2.6, 2.4, 3, 3.4, 4}[kind], h = new double[] {5, 9, 5.4, 4.6, 4, 4.6, 5}[kind];
      if (kind == 2) { bar(v(1.4, -3, 0), v(.4, l * .5, 0), v(0, 0, 1), .8, w, st); bar(v(.4, l * .48, 0), v(0, l, 0), v(0, 0, 1), .8, w, st); }
      else { bar(v(0, -3, 0), v(0, l, 0), v(1, 0, 0), w, .8, st); if (w > 1.6) bar(v(0, -3, 0), v(0, l - 1, 0), v(1, 0, 0), w * .3, 1.15, DARKST); }
      if (kind == 3) { disc(v(0, l + .4, 0), v(0, 1, 0), 2.2, 1, 5, BRASSY); limb(v(1.8, l, 0), v(1.2, l + 4, 0), .6, BRASSY); }
      bar(v(-g, l + (kind == 5 ? .8 : 0), 0), v(g, l, 0), v(0, 0, 1), 1.3, 1.2, seed % 2 == 0 ? BRASSY : DARKST);
      limb(v(0, l, 0), v(0, l + h, 0), 1.2, GRIPD); disc(v(0, l + h + .7, 0), v(0, 0, 1), 1.2, 1.3, 3, seed % 2 == 0 ? BRASSY : DARKST);
      double y = l + h - .6;
      double[] a = v(.5, y, 0);
      for (int i = 0; i < 3; i++) { double[] b = v(a[0] + 3.2 + hash(seed, i, 3), a[1] + (i == 0 ? .5 : -.9 - .8 * hash(seed, i, 4)), a[2] + (hash(seed, i, 5) - .5) * 1.6); bar(a, b, v(0, 1, 0), 1.5 - .25 * i, .3, knot); a = mix(a, b, .94); }
   }

   static double rise(double x, double z) {
      double r = Math.hypot(x, z);
      if (r < 14) return 0;
      // north of the round the hill goes on to its top; south of it, all the way down
      double t = Math.max(-1, Math.min(1, (-z + .12 * x) / r * 1.5 + .1)), up = 23 * (1 - Math.exp(-(r - 14) / 24)) - Math.max(0, r - 58) * .9;
      return t > 0 ? t * (up + (r > 17 ? 2.4 * n2(x, z, 8, 4) : 0)) : t * (r - 14) * .5;
   }

   void tuft(double x, double y, double z, int i, double s) {
      at(x, y, z, 0, s);
      for (int k = 0; k < 3; k++) { double a = (hash(i, k, 1) - .3) * 5, b = (hash(i, k, 2) - .5) * 6, h = 9 + 7 * hash(i, k, 3); bar(v(a, -1, b), v(a + h * .5, h * .7, b + .4), v(0, 0, 1), .8, .4, STRAW); bar(v(a + h * .5, h * .7, b + .4), v(a + h * 1.2, h * .86, b + .6), v(0, 0, 1), 1.7, .7, PLUME); }
   }

   /** A sword no man ever carried: a giant's, standing in the slope since he lost it. */
   void giants(double x, double y, double z, double lean, double turn, double s, Mat knot) {
      at(x, y, z, turn, s);
      double[] a = v(0, -20, 0), b = v(lean, 150, lean * .3), c = v(lean * 1.34, 206, lean * .4), d = norm(sub(b, a));
      bar(a, b, v(1, 0, 0), 17, 3.4, DARKST); bar(a, mix(a, b, .985), v(1, 0, 0), 5, 4.6, IRON); bar(a, mix(a, b, .8), v(1, 0, 0), 14, 3.9, RUSTY);
      double[] g0 = v(b[0] - 34, b[1] - 4, b[2]), g1 = v(b[0] + 34, b[1] + 9 - lean * .4, b[2]); bar(g0, g1, v(0, 0, 1), 8, 9, DARKST); limb(g0, v(g0[0] - 4, g0[1] - 9, g0[2]), 9, BRASSY); limb(g1, v(g1[0] + 4, g1[1] - 9, g1[2]), 9, BRASSY);
      limb(b, c, 6.4, GRIPD); for (int k = 0; k < 6; k++) limb(mix(b, c, .1 + k * .15), mix(b, c, .13 + k * .15), 7.6, LEATHER); disc(v(c[0] + d[0] * 5, c[1] + 5, c[2]), v(0, 0, 1), 9, 7, 6, BRASSY);
      double[] p = v(c[0] + 2, c[1] - 8, c[2]); for (int i = 0; i < 6; i++) { double[] q = v(p[0] + 15, p[1] + (i == 0 ? 3 : -3 - 2 * hash(i, 4, 4)), p[2] + 6 * (hash(i, 7, 1) - .5)); bar(p, q, v(0, 1, 0), 13 - i, 1, knot); p = mix(p, q, .96); }
   }

   void thousandSwords() {
      land(-95, 95, -105, 40, (x, z) -> rise(x, z), (x, z, y) -> { double r = Math.hypot(x, z); return y > 0 ? LOAM : r < 12.6 ? n2(x, z, 4, 8) > .66 ? LOAM : PATH : r < 14.4 ? hash(x, 2, z) > .5 ? PALE : PATH : n2(x, z, 6, 3) > .72 ? LOAM : STRAW; });
      blocksAt(0, 0, 0, 0);
      // the empty place: a stone with a slot in it
      disc(v(-1.2, .12, -3.2), v(0, 1, 0), 1.9, .3, 6, PALE); disc(v(-1.2, .34, -3.2), v(0, 1, 0), 1.3, .3, 6, LIMESTONE); box(-1.55, .3, -3.32, -.85, .52, -3.08, INKD);
      int put = 0;
      for (int i = 0; i < 3000 && put < 1000; i++) {
         double a = hash(i, 1, 1) * Math.PI * 2, r = 14.6 + 52 * Math.pow(hash(i, 2, 1), 1.1), x = Math.cos(a) * r, z = Math.sin(a) * r;
         if (z > 8 && r < 24 && x < 6) continue;
         put++;
         at(x, Math.floor(rise(Math.floor(x), Math.floor(z))), z, 360 * hash(i, 3, 1), 1);
         // stands the knots to the east whichever way the blade is turned
         turn = Math.toRadians((hash(i, 3, 1) - .5) * 70);
         int kind = (int) (hash(i, 4, 1) * 7); double big = (r < 22 ? 1.35 : 1.1) + .6 * hash(i, 5, 1); unit *= big;
         double tx = (hash(i, 6, 1) - .5) * .5, tz = (hash(i, 7, 1) - .5) * .5; int from = boxes.size();
         sword(kind, KNOT[(int) (hash(i, 8, 1) * 6)], i);
         lean(from, x, Math.floor(rise(Math.floor(x), Math.floor(z))), z, tx, tz);
      }
      for (int i = 0; i < 3400; i++) { double a = hash(i, 1, 9) * Math.PI * 2, r = 14.6 + 50 * Math.pow(hash(i, 2, 9), 1.1), x = Math.cos(a) * r, z = Math.sin(a) * r; if (z > 9 || n2(x, z, 8, 6) < .38) continue; tuft(x, Math.floor(rise(Math.floor(x), Math.floor(z))), z, i, 1.3 + 1.1 * hash(i, 5, 9)); }
      giants(-23, 5, -23, 30, 14, 1.25, KVERM); giants(31, 7, -34, -34, -18, 1.5, KINDI); giants(-30, 14, -52, -20, 30, 1.3, KOCHR);
      blocksAt(0, 0, 0, 0);
      // hills beyond, sunk in mist
      for (int x = -390; x <= 390; x += 8) for (int z = -380; z <= -190; z += 10) { double q = 34 * n2(x, z, 70, 5) + 14 * n2(x, z, 24, 6) + (z + 190) * .02; if (q > 20) part(x, -60, z, x + 8, -52 + q, z + 10, LOAM); }
      heaven = d -> {
         double sx = d[0] - .16, sy = d[1] - .315, s2 = sx * sx + sy * sy, c = cloud(d, 1.5, 21), streak = Math.pow(c, 1.5);
         double[] a = grade(Math.max(0, d[1]), 0xffc880, 0xd9b79e, 0x3a6a92, .9);
         double g = Math.exp(-16 * s2), g2 = Math.exp(-130 * s2), k = .84 + .42 * streak;
         if (s2 < .0135) return v(5.4, 4.0, 2.2);
         return v(a[0] * k + .55 * g + 1.2 * g2, a[1] * k + .3 * g + .8 * g2, a[2] * k + .08 * g + .34 * g2);
      };
   }

   void lean(int from, double x, double y, double z, double tx, double tz) {
      double[] up = norm(v(tx, 1, tz)), e = norm(cross(up, v(0, 0, 1))), f = cross(e, up);
      for (int i = from; i < boxes.size(); i++) {
         Box b = boxes.get(i);
         double[] c = v(b.cx - x, b.cy - y, b.cz - z);
         double[][] ax = {v(b.r[0], b.r[1], b.r[2]), v(b.r[3], b.r[4], b.r[5]), v(b.r[6], b.r[7], b.r[8])};
         double[] n = turned(c, e, up, f); b.cx = x + n[0]; b.cy = y + n[1]; b.cz = z + n[2];
         for (int k = 0; k < 3; k++) { double[] q = turned(ax[k], e, up, f); System.arraycopy(q, 0, b.r, k * 3, 3); }
         double[] cc = {b.cx, b.cy, b.cz};
         for (int k = 0; k < 3; k++) { double h = Math.abs(b.r[k]) * b.hx + Math.abs(b.r[3 + k]) * b.hy + Math.abs(b.r[6 + k]) * b.hz; b.lo[k] = cc[k] - h; b.hi[k] = cc[k] + h; }
      }
   }

   static double[] turned(double[] c, double[] e, double[] up, double[] f) {
      return v(c[0] * e[0] + c[1] * up[0] + c[2] * f[0], c[0] * e[1] + c[1] * up[1] + c[2] * f[1], c[0] * e[2] + c[1] * up[2] + c[2] * f[2]);
   }

   /** Thole: forty units tall, the wind that stopped still in his coat and hair. He faces +z; his right hand is at -x. */
   void duelist() {
      // legs, one before the other
      for (int s = -1; s <= 1; s += 2) { double f = s < 0 ? 4 : -2.6; limb(v(s * 2, 20, 0), v(s * 2.8, 11, f * .7 + 1), 3.6, INKD); limb(v(s * 2.8, 11.4, f * .7 + 1), v(s * 3.1, 2, f), 2.8, WRAP); for (int k = 0; k < 3; k++) limb(v(s * 2.85, 9 - k * 2.4, f * .8 + .6), v(s * 2.9, 8.2 - k * 2.4, f * .85 + .5), 3.2, INKD); box(s * 3.1 - 1.5, 0, f - 1.8, s * 3.1 + 1.5, 2.6, f + 3.4, GRIPD); }
      // the coat
      bar(v(0, 19, 0), v(0, 25, 0), v(1, 0, 0), 7, 4.6, INKC); bar(v(0, 24.6, 0), v(0, 33.6, .2), v(1, 0, 0), 9.6, 5.2, INKC); bar(v(-1.9, 33, 2.4), v(-.4, 21, 3), v(1, 0, 0), 2.4, .7, IVORYC); bar(v(1.9, 33, 2.4), v(.5, 21, 3), v(1, 0, 0), 2.4, .8, INKD);
      box(-4, 20.4, -2.9, 4, 23, 3.1, KVERM); box(-4.2, 21, -3, 4.2, 21.7, 3.3, GRIPD);
      // its tails, blown to the east and never fallen back
      for (int i = 0; i < 9; i++) { double a = Math.PI * (.62 + 1.76 * i / 8), x = Math.sin(a) * 3.8, z = Math.cos(a) * 2.8 - .3, l = 14 + 4 * hash(i, 1, 1), dx = 3.6 + 2 * hash(i, 2, 1); double[] p = v(x, 21, z), q = v(x * 1.35 + dx * .5, 21 - l * .55, z * 1.7 - 1), t = v(x * 1.5 + dx * 1.7, 21 - l * (.96 - .12 * hash(i, 3, 1)), z * 2.1 - 1.6); bar(p, q, v(Math.cos(a), 0, -Math.sin(a)), 3.7, .7, i % 3 == 1 ? INKD : INKC); bar(q, t, v(Math.cos(a), 0, -Math.sin(a)), 3.3, .6, i % 3 == 1 ? INKD : INKC); bar(mix(q, t, .84), t, v(Math.cos(a), 0, -Math.sin(a)), 3.4, .75, IVORYC); }
      // high collar, open at the throat
      for (int i = 0; i < 6; i++) { double a = Math.PI * (.36 + 1.28 * i / 5), x = Math.sin(a), z = Math.cos(a); bar(v(x * 3, 32.6, z * 2.4), v(x * 4.4, 37.4 + (i == 2 || i == 3 ? 1 : 0), z * 3.8), v(z, 0, -x), 3, .7, i % 2 == 0 ? INKC : INKD); }
      // head
      box(-1.4, 32.6, -1.2, 1.4, 35, 1.4, FACE); box(-2.5, 34.4, -2.4, 2.5, 40.4, 2.4, FACE); box(-2.1, 34, .6, 2.1, 36, 2.8, HAIRW); box(-1.7, 33, 1.4, 1.7, 34.4, 2.6, HAIRW); box(-.5, 36.6, 2.2, .5, 38.2, 3.1, FACE); box(-2.2, 38.4, 2.2, -.7, 39, 2.75, HAIRW); box(.7, 38.4, 2.2, 2.2, 39, 2.75, HAIRW); box(-2, 37.6, 2.3, -.9, 38.2, 2.7, EDGE); box(.9, 37.6, 2.3, 2, 38.2, 2.7, EDGE);
      box(-2.8, 39.8, -2.8, 2.8, 41.6, 2.3, HAIRW); box(-2.9, 35.6, -2.9, 2.9, 40.4, -.6, HAIRW); bar(v(-2.7, 40.6, 1.6), v(-2.9, 35.4, 1.9), v(0, 0, 1), 1.6, .6, HAIRW); bar(v(1.6, 41.3, 2.2), v(3.2, 38.2, 2.7), v(0, 0, 1), .7, 1.5, HAIRW);
      limb(v(0, 40, -2.6), v(1.4, 40.6, -5), 2.2, GRIPD); double[] p = v(1.2, 40.6, -4.6); for (int i = 0; i < 5; i++) { double[] q = v(p[0] + 4 - .3 * i, p[1] - .6 - i * .8, p[2] - .9 + .8 * (i & 1)); bar(p, q, v(0, 1, 0), 2.8 - .42 * i, 1.8 - .25 * i, HAIRW); p = mix(p, q, .93); }
      // the mantle: a knot from the sword of everyone he beat, all on the left shoulder
      box(3.4, 31.4, -3.4, 7.6, 34.4, 3.4, GRIPD); disc(v(5.6, 34.4, 0), v(.25, 1, 0), 3.7, 1, 5, BRASSY);
      for (int i = 0; i < 46; i++) { double a = -1.5 + 3.4 * hash(i, 1, 5), lay = i % 3, r = 3.3 + .7 * lay, x = 4.9 + Math.cos(a) * r * .8, z = Math.sin(a) * r, l = 11 + 14 * hash(i, 2, 5) - 2 * lay, dx = 1.5 + 4.5 * hash(i, 3, 5); double[] b = v(x, 33.6 - lay * .8, z), c = v(x + 1.4 + dx * .3, 33 - l * .5, z * 1.25), d = v(x + 1.8 + dx, 33 - l, z * 1.4 + hash(i, 4, 5) - .5); Mat m = KNOT[i * 7 % 6]; bar(b, c, v(Math.sin(a), 0, -Math.cos(a)), 1.3, .4, m); bar(c, d, v(Math.sin(a), 0, -Math.cos(a)), 1.2, .4, m); if (i % 4 == 0) limb(d, v(d[0] + .3, d[1] - 1.2, d[2]), 1, BRASSY); }
      // right arm, bound to the shoulder; it holds what he has borrowed today
      box(-7.4, 30.4, -2, -4.6, 33.8, 2, INKC); limb(v(-6, 32, 0), v(-8.2, 24.6, -.6), 2.9, WRAP); limb(v(-8.2, 25, -.6), v(-9.4, 18.4, 2.6), 2.5, WRAP); for (int k = 0; k < 4; k++) limb(mix(v(-6, 32, 0), v(-8.2, 24.6, -.6), .2 + k * .22), mix(v(-6, 32, 0), v(-8.2, 24.6, -.6), .28 + k * .22), 3.1, IVORYC); box(-10.6, 16.6, 1.6, -8.4, 18.8, 4, FACE);
      double[] h = v(-9.5, 17.6, 2.9), t = v(-20, 1.6, 14.5), n = norm(sub(t, h)); bar(h, v(h[0] - n[0] * 5, h[1] - n[1] * 5, h[2] - n[2] * 5), v(0, 0, 1), 1.1, 1.1, GRIPD); bar(v(h[0] + n[0] * 1.6 - 2.4, h[1] + n[1] * 1.6 + 2.4, h[2] + n[2] * 1.6), v(h[0] + n[0] * 1.6 + 2.4, h[1] + n[1] * 1.6 - 2.4, h[2] + n[2] * 1.6), n, 1.1, 1.2, BRASSY); bar(mix(h, t, .08), t, v(1, 1, 0), 1.9, .7, PALEST); shard(mix(h, t, .96), mix(h, t, 1.09), 1.6, PALEST);
      // left hand on the hilt of his own, that he has not drawn; it lies across the small of his back, white as a bone
      limb(v(5.6, 32, 0), v(8, 25, -1.6), 2.9, INKC); limb(v(8, 25.4, -1.6), v(7.2, 20.8, 1.8), 2.4, INKC); box(6.1, 19.6, 1, 8.3, 21.8, 3.4, FACE);
      double[] a = v(9.4, 22.4, 4.6), b = v(-14, 12.4, -17.5); bar(mix(a, b, .2), b, v(0, 1, 0), 2.2, 1.2, IVORYC); for (int k = 0; k < 3; k++) bar(mix(a, b, .26 + k * .3), mix(a, b, .29 + k * .3), v(0, 1, 0), 2.6, 1.6, BRASSY); limb(mix(a, b, -.06), mix(a, b, .18), 1.3, INKD); disc(mix(a, b, .19), sub(b, a), 2.1, .7, 5, BRASSY); limb(mix(a, b, -.09), mix(a, b, -.05), 1.7, BRASSY);
      for (int i = 0; i < 2; i++) bar(mix(a, b, -.06), v(a[0] + 6 + i * 2, a[1] - 3 - 3 * i, a[2] + 1 + i), v(0, 1, 0), 1.1, .3, IVORYC);
   }

   public static void main(String[] args) throws Exception {
      File dir = new File(args[0]); dir.mkdirs();
      double scale = Double.parseDouble(args[1]); int spp = Integer.parseInt(args[2]);
      for (String name : new String[] {"s6-thousand-swords", "s6-duelist"}) {
         if (args.length > 3 && !Arrays.asList(args).subList(3, args.length).contains(name)) continue;
         GateConceptS6 c = new GateConceptS6();
         c.thousandSwords();
         boolean near = name.endsWith("duelist");
         c.at(1.35, 0, 3.4, -20, 1.14); c.duelist();
         c.hunterAt(-1.95, 0, 6.3, 34);
         c.sun(44, 116, -320, 0xffd9a0, 2.4); c.light(-9, 9, 15, 0xffe6cc, 150, 3);
         c.eye = near ? v(.2, 1.4, 8.4) : v(-1.0, .95, 9.6); c.look = near ? v(1.4, 1.4, 3.4) : v(.75, 2.9, 0); c.fov = near ? 40 : 66;
         c.ambient = v(.34, .32, .33); c.fog = v(.8, .52, .3); c.fogDepth = 210; c.exposure = .86;
         c.render(new File(dir, name + ".png"), (int) (1600 * scale), (int) (1000 * scale), spp);
      }
   }
}
