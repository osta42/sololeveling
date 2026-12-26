import java.io.File;

/**
 * Concept art for gate a7, The Sky Whalers, and its Lord, Thole the Harpooner (docs/gates/a7-sky-whalers.md).
 * Build and run: javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptA7.java
 * bash tools/preview-turn.sh java -Xmx1500m -cp <tmp> GateConceptA7 docs/shots/gates/worlds <scale> <samples>
 */
public class GateConceptA7 extends GateConcept {
   static final Mat
      HULL = mat(PLANK, 0, .25, 0x17161c, 0x121117, 0x1e1c24), HULLT = mat(PLANK, 0, .2, 0x2a2229, 0x241d24, 0x322830), DECK = mat(PLANK, 0, .2, 0x41352f, 0x382d29, 0x4a3d36), DECKD = mat(PLANK, 0, .2, 0x2c2422, 0x251e1d),
      SAIL = mat(CLOTH, .01, .05, 0x1b1c26, 0x161720, 0x22232f), ROPE = mat(CLOTH, .02, .05, 0x8c7a5c, 0x7c6b50, 0x9a886a), ROPED = mat(CLOTH, 0, .05, 0x4c4236, 0x40372d), IRONW = mat(METAL, 0, .7, 0x4a4e58, 0x3e424c, 0x575c68), IRONL = mat(METAL, 0, 1, 0xaab2c0, 0x99a1b0, 0xc0c8d4),
      SKINT = mat(ROCK, .10, .5, 0x1d2c4e, 0x18264a, 0x243659), SKINM = mat(ROCK, .10, .5, 0x2c4470, 0x263c66, 0x34507e), BELLY = mat(ROCK, .14, .3, 0x9db4cc, 0x90a8c2, 0xaac0d6), PLEAT = mat(ROCK, .08, .2, 0x4f6a90, 0x465f84),
      STARG = mat(GLOW, 3.2, 0, 0x9dffd0), GREENL = mat(GLOW, 2.2, 0, 0x46f0a4), VIOL = mat(GLOW, 1.8, 0, 0xb48cff), AMBER = mat(GLOW, 4.4, 0, 0xffb45a), EYEW = mat(GLOW, 1.2, 0, 0xf4e6c0), EYED = mat(ROCK, 0, 1, 0x07080c), HOTC = mat(GLOW, 3.4, 0, 0x5affb0),
      OIL = mat(CLOTH, .012, .7, 0x1a1d24, 0x14171d, 0x22262f), OILE = mat(CLOTH, .02, .4, 0x2b303b, 0x242933), BEARD = mat(CLOTH, .05, .1, 0xd6d2c4, 0xc4bfb0, 0xe4e0d4), HANDC = mat(ROCK, 0, .1, 0x9a7f6a, 0x8b715e), CLOUDS = mat(ROCK, .02, 0, 0x25304a, 0x202a42, 0x2b3856);

   /** Where a whale's own place (x left to right, y up, z towards its nose, a hundred long) is in the picture. */
   record Lie(double x, double y, double z, double yaw, double pitch, double roll, double k, double bend) {
      double[] at(double px, double py, double pz) {
         double a = pz * bend; // the whole back bends
         double y1 = py + pz * pz * bend * .5, z1 = pz;
         double cr = Math.cos(roll), sr = Math.sin(roll), x2 = px * cr - y1 * sr, y2 = px * sr + y1 * cr, cp = Math.cos(pitch), sp = Math.sin(pitch), y3 = y2 * cp + z1 * sp, z3 = -y2 * sp + z1 * cp, cy = Math.cos(yaw), sy = Math.sin(yaw);
         return v(x + (x2 * cy + z3 * sy) * k, y + y3 * k, z + (-x2 * sy + z3 * cy) * k);
      }
   }

   static final double[][] BODY = {{48, 1.6, 1.2, .6}, {46, 4.6, 2.4, 2.8}, {42, 6.6, 3.8, 5}, {36, 8.4, 5.2, 7.4}, {28, 10, 6.6, 9.2}, {18, 10.8, 7.8, 10}, {8, 10.6, 8.2, 9.4}, {-2, 9.4, 7.8, 7.8}, {-12, 7.4, 6.6, 5.8}, {-22, 5.2, 5, 4}, {-31, 3.2, 3.6, 2.6}, {-39, 1.7, 2.6, 1.8}, {-45, 1.1, 1.6, 1.2}};

   static double[] skin(double s, double a) {
      double f = Math.max(0, Math.min(BODY.length - 1.001, s));
      int i = (int) f;
      f -= i;
      double[] p = BODY[i], q = BODY[i + 1];
      double z = p[0] + (q[0] - p[0]) * f, r = p[1] + (q[1] - p[1]) * f, up = p[2] + (q[2] - p[2]) * f, down = p[3] + (q[3] - p[3]) * f, c = Math.cos(a), t = Math.sin(a);
      return v(c * r, t > 0 ? t * up : t * down, z);
   }

   void whale(Lie l, int fine, boolean collar) {
      blocksAt(0, 0, 0, 0);
      int parts = fine > 1 ? 28 : 14, rings = (BODY.length - 1) * fine;
      for (int i = 0; i < rings; i++) for (int k = 0; k < parts; k++) {
         double s0 = i / (double) fine, s1 = (i + 1.04) / fine, a0 = Math.PI * 2 * k / parts, a1 = Math.PI * 2 * (k + 1) / parts, am = (a0 + a1) / 2;
         double[] p = skin(s0, am), q = skin(s1, am), e = skin((s0 + s1) / 2, a0), f = skin((s0 + s1) / 2, a1);
         double w = Math.sqrt(dot(sub(f, e), sub(f, e))) * l.k * 1.06, down = Math.sin(am);
         Mat m = down < -.34 && s0 < 7.6 ? (k & 1) == 0 && s0 > .8 ? PLEAT : BELLY : down < .3 ? SKINM : SKINT;
         double[] pa = l.at(p[0], p[1], p[2]), pb = l.at(q[0], q[1], q[2]);
         bar(pa, pb, sub(l.at(f[0], f[1], f[2]), l.at(e[0], e[1], e[2])), w, .9 * l.k * (m == PLEAT ? .4 : 1), m);
      }
      for (int i = 0; i < 9; i++) { double[] c = skin(.02 * i, 0); }
      disc(l.at(0, .2, 48), sub(l.at(0, 0, 49), l.at(0, 0, 48)), 1.5 * l.k, 1.2 * l.k, 5, SKINT);
      // the mouth, a long line that rises towards the eye
      for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 9; i++) {
         double t = i / 9.0, u = (i + 1.1) / 9.0, a = -.12 - .22 * Math.sin(t * 2.8), b = -.12 - .22 * Math.sin(u * 2.8);
         double[] p = skin(.3 + t * 3.1, s > 0 ? a : Math.PI - a), q = skin(.3 + u * 3.1, s > 0 ? b : Math.PI - b);
         limb(l.at(p[0] * 1.045, p[1] * 1.03, p[2]), l.at(q[0] * 1.045, q[1] * 1.03, q[2]), .55 * l.k, EYED);
      }
      // stars: the knobs on its head, and a road of light along its side
      int n = fine > 1 ? 150 : 40;
      for (int i = 0; i < n; i++) for (int s = -1; s <= 1; s += 2) {
         double along = 11.4 * hash(i, s + 3, 5), a = i % 3 == 0 ? .35 + 1.1 * hash(i, s + 3, 6) : .06 + .24 * Math.sin(along * 1.1) + .16 * (hash(i, s + 3, 7) - .5), size = (i % 3 == 0 ? .16 : .24) * (.6 + hash(i, s + 3, 8)) * l.k;
         double[] p = skin(along, s > 0 ? a : Math.PI - a), o = l.at(p[0] * 1.06, p[1] * 1.06, p[2]), u = l.at(p[0] * 1.06, p[1] * 1.06 + .1, p[2] + .3);
         bar(o, v(o[0] + size, o[1] + size * .4, o[2]), v(0, 1, 0), size, size, i % 7 == 0 ? VIOL : STARG);
      }
      // the eye
      for (int s = -1; s <= 1; s += 2) {
         double a = -.16; double[] p = skin(3.55, s > 0 ? a : Math.PI - a), out = sub(l.at(p[0] + s * 1, p[1] - .1, p[2]), l.at(p[0], p[1], p[2]));
         disc(l.at(p[0] * 1.03, p[1], p[2]), out, 1.35 * l.k, .8 * l.k, 8, SKINT); disc(l.at(p[0] * 1.065, p[1], p[2]), out, .92 * l.k, .7 * l.k, 8, EYEW); disc(l.at(p[0] * 1.10, p[1], p[2]), out, .5 * l.k, .6 * l.k, 6, EYED);
         double[] g = l.at(p[0] * 1.142, p[1] + .22, p[2] + .18); bar(g, v(g[0], g[1] + .22 * l.k, g[2]), v(0, 0, 1), .22 * l.k, .2 * l.k, STARG);
         bar(l.at(p[0] * 1.07, p[1] + 1.1, p[2] - 1.7), l.at(p[0] * 1.07, p[1] + 1.2, p[2] + 1.6), v(0, 1, 0), .7 * l.k, 1.1 * l.k, SKINT);
         // the long arm of a wing
         double[][] fin = {{9.4, -4.5, 25, 6.4}, {17, -8.5, 20, 6.2}, {25, -11, 13, 5}, {32, -11.4, 5, 3.4}, {36, -10, -1, 1.4}};
         for (int i = 0; i + 1 < fin.length; i++) {
            double[] f = fin[i], h = fin[i + 1];
            for (int e = 0; e < 3; e++) {
               double o0 = (e - 1) * f[3] * .5, o1 = (e - 1) * h[3] * .5;
               bar(l.at(s * f[0], f[1], f[2] + o0), l.at(s * h[0] * 1.01, h[1], h[2] + o1), sub(l.at(0, 0, 1), l.at(0, 0, 0)), f[3] * .46 * l.k, (e == 1 ? 1.3 : .8) * l.k, e == 2 ? SKINT : SKINM);
            }
            limb(l.at(s * f[0], f[1], f[2] + f[3] * .78), l.at(s * h[0], h[1], h[2] + h[3] * .78), .3 * l.k, GREENL);
         }
         // the flukes
         double[][] fl = {{0, 0, -44, 4}, {6, .5, -47.5, 6}, {12, 1.2, -52, 4.6}, {17, 2.4, -57, 1.8}};
         for (int i = 0; i + 1 < fl.length; i++) {
            double[] f = fl[i], h = fl[i + 1];
            bar(l.at(s * f[0], f[1], f[2]), l.at(s * h[0], h[1], h[2]), sub(l.at(0, 0, 1), l.at(0, 0, 0)), (f[3] + h[3]) * .55 * l.k, .8 * l.k, SKINT);
            limb(l.at(s * f[0], f[1], f[2] - f[3] * .6), l.at(s * h[0], h[1], h[2] - h[3] * .5), .3 * l.k, GREENL);
         }
      }
      shard(l.at(0, 5.6, -19), l.at(0, 10, -25), 2.4 * l.k, SKINT);
      if (collar) {
         // the iron band and its harness: it is round it, never in it
         for (int j = 0; j < 2; j++) for (int k = 0; k < 24; k++) {
            double s0 = 5.7 + j * 1.2, a0 = Math.PI * 2 * k / 24, a1 = Math.PI * 2 * (k + 1.05) / 24; double[] p = skin(s0, a0), q = skin(s0, a1);
            bar(l.at(p[0] * 1.08, p[1] * 1.08, p[2]), l.at(q[0] * 1.08, q[1] * 1.08, q[2]), sub(l.at(0, 0, 1), l.at(0, 0, 0)), 1.5 * l.k, .7 * l.k, k % 6 == 0 ? IRONL : IRONW);
            if (j == 0 && k % 3 == 0) { double[] u = skin(6.9, a0); bar(l.at(p[0] * 1.08, p[1] * 1.08, p[2]), l.at(u[0] * 1.08, u[1] * 1.08, u[2]), sub(l.at(q[0], q[1], q[2]), l.at(p[0], p[1], p[2])), .9 * l.k, .5 * l.k, IRONW); }
         }
      }
   }

   /** A black ship seen from outside: hull, rail, masts with their sails rolled up, lamps. x, y, z is the middle of its deck; long is along its keel. */
   void blackShip(double x, double y, double z, double turn, double k, int seed, boolean near) {
      at(x, y, z, turn, k * 16);
      double L = 22;
      for (int i = 0; i < 22; i++) {
         double t = i / 21.0, zz = -L + 2 * L * t, wide = 6.2 * Math.pow(Math.sin(Math.PI * (.12 + .8 * Math.min(1, t * 1.02))), .6) * (t > .9 ? .62 : 1), rise = 2.2 * Math.pow(Math.abs(t - .45) * 1.9, 3);
         for (int s = -1; s <= 1; s += 2) {
            bar(v(s * wide, rise - 1, zz), v(s * wide * .82, rise - 4.6, zz), v(0, 0, 1), 2.2, .5, i % 7 == 0 ? HULLT : HULL);
            bar(v(s * wide * .82, rise - 4.4, zz), v(s * .4, rise - 7.8, zz), v(0, 0, 1), 2.2, .5, HULL);
            bar(v(s * wide, rise + 1.1, zz - 1.1), v(s * wide, rise + 1.1, zz + 1.1), v(1, 0, 0), .5, .35, HULLT); limb(v(s * wide, rise - 1, zz), v(s * wide, rise + 1.1, zz), .22, HULLT);
            if (i % 5 == 2) box(s * wide * 1.02 - .16, rise - 2.6, zz - .35, s * wide * 1.02 + .16, rise - 1.8, zz + .35, AMBER);
         }
         box(-wide, rise - 1.1, zz - 1.1, wide, rise - .8, zz + 1.1, DECK);
      }
      limb(v(0, 1.6, L), v(0, 6, L + 9), .5, HULLT);
      for (int m = 0; m < 3; m++) {
         double mz = -13 + m * 12, h = m == 1 ? 34 : 28;
         limb(v(0, -1, mz), v(0, h, mz - .6), .8, HULLT); limb(v(0, h * .7, mz), v(0, h + 5, mz - .7), .45, HULLT);
         for (int q = 0; q < 3; q++) {
            double hy = h * (.42 + q * .25), wd = 11 - q * 2.6; limb(v(-wd, hy, mz + .6), v(wd, hy, mz + .6), .36, HULLT);
            for (int e = 0; e < 8; e++) { double ex = -wd + 1 + e * (2 * wd - 2) / 7.0; disc(v(ex, hy - .5 - .25 * hash(e, q, seed), mz + .7), v(1, 0, .1), .62, wd / 3.6, 4, SAIL); }
         }
         for (int s = -1; s <= 1; s += 2) for (int r = 0; r < 4; r++) limb(v(s * 5.4, 1, mz - 1.6 + r * .9), v(s * .4, h * .72, mz), .07, ROPED);
         box(-.35, h * .42 - 3.4, mz + .8, .35, h * .42 - 2.6, mz + 1.5, AMBER);
      }
      box(-3.4, .6, -L + 1.5, 3.4, 4.2, -L + 8, HULLT); for (int s = -1; s <= 1; s++) box(s * 2 - .5, 2, -L + 8, s * 2 + .5, 3.1, -L + 8.2, AMBER);
   }

   void scene() {
      // the working deck of the Longreach, black and wet
      for (int x = -13; x <= 13; x++) for (int z = -46; z <= 22; z++) {
         double half = z < -30 ? 13 - Math.pow((-30 - z) / 16.0, 2) * 9 : 13;
         if (Math.abs(x) > half) continue;
         set(x, -1, z, Math.abs(x) % 6 == 5 ? DECKD : hash(x, 1, Math.floorDiv(z, 6)) > .8 ? DECKD : DECK);
         if (Math.abs(x) + 1 > half) { for (int y = -9; y < 0; y++) set(x, y, z, HULL); set(x, 0, z, HULLT); if (Math.floorMod(z, 5) == 0 || z < -30) set(x, 1, z, HULLT); }
      }
      blocksAt(0, 0, 0, 0);
      for (int s = -1; s <= 1; s += 2) bar(v(s * 13, 2.25, -30), v(s * 13, 2.25, 22), v(1, 0, 0), 1.2, .5, HULLT);
      // its two masts, and their yards
      for (int m = 1; m < 2; m++) {
         double z = m == 0 ? -13 : -27, h = 62;
         disc(v(-1, h / 2 - 1, z), v(0, 1, 0), 1.35 - m * .1, h, 4, HULLT); for (int i = 0; i < 6; i++) ring(v(-1, 1 + i * 2.6, z), v(0, 1, 0), 1.5, .3, .4, 10, i % 2 == 0 ? IRONW : ROPE, 0);
         for (int q = 0; q < 3; q++) {
            double y = 47 + q * 9, w = 17 - q * 4; limb(v(-1 - w, y, z + 1.6), v(-1 + w, y, z + 1.6), .9, HULLT);
            for (int e = 0; e < 14; e++) { double x = -1 - w + 1.4 + e * (2 * w - 2.8) / 13; disc(v(x, y - 1.3 - .5 * hash(e, q, m + 3), z + 1.8), v(1, .04 * (hash(e, 2, q) - .5), 0), 1.35 + .3 * hash(e, q, 9), w / 6.2, 5, SAIL); ring(v(x + w / 13, y - 1.2, z + 1.8), v(1, 0, 0), 1.5, .16, .24, 8, ROPE, 0); }
         }
         for (int s = -1; s <= 1; s += 2) { for (int r = 0; r < 5; r++) limb(v(s * 13, 2, z - 3 + r * 1.7), v(-1, 44, z), .16, ROPED); for (int r = 1; r < 14; r++) { double t = r / 22.0; double[] a = mix(v(s * 13, 2, z - 3), v(-1, 44, z), t), b = mix(v(s * 13, 2, z + 3.8), v(-1, 44, z), t); limb(a, b, .09, ROPED); } }
      }
      // lamps of whale-boats' crews: the only warm light there is
      double[][] lamps = {{-11.6, 4.6, -4}, {11.6, 4.6, 6}, {-11.6, 4.6, -26}, {1.0, 7.4, -27}, {11.4, 4.6, -24}};
      for (double[] p : lamps) { box((p[0] - .4) * 16, 0, 0, (p[0] - .4) * 16, 0, 0, IRONW); blocksAt(0, 0, 0, 0); box(p[0] - .34, p[1] - .5, p[2] - .34, p[0] + .34, p[1] + .4, p[2] + .34, AMBER); box(p[0] - .46, p[1] + .4, p[2] - .46, p[0] + .46, p[1] + .6, p[2] + .46, IRONW); box(p[0] - .46, p[1] - .7, p[2] - .46, p[0] + .46, p[1] - .5, p[2] + .46, IRONW); limb(v(p[0], 0, p[2]), v(p[0], p[1] - .6, p[2]), .2, IRONW); light(p[0], p[1], p[2] + .6, 0xffa850, 26, .5); }
      // barrels, coils
      for (int i = 0; i < 9; i++) { double x = i < 5 ? -11 + 1.7 * (i % 3) : 10.6 - 1.6 * (i % 2), z = i < 5 ? -13 - 1.7 * (i / 3) : -13 - 1.8 * ((i - 5) / 2.0); disc(v(x, .9, z), v(0, 1, 0), .82, 1.8, 6, HULLT); ring(v(x, .4, z), v(0, 1, 0), .9, .12, .22, 12, IRONW, 0); ring(v(x, 1.4, z), v(0, 1, 0), .9, .12, .22, 12, IRONW, 0); }
      for (int i = 0; i < 4; i++) ring(v(-10.6, .14 + i * .25, 5.6), v(0, 1, 0), 1.3 - .12 * i, .28, .26, 16, ROPE, 0);
      // the windlass with the Mother's chain, and the pin that holds it, green
      double wx = -9.6, wz = -1.6; for (int s = -1; s <= 1; s += 2) box(wx - 1.5, 0, wz + s * 2.4 - .4, wx + 1.5, 3, wz + s * 2.4 + .4, HULLT); disc(v(wx, 2, wz), v(0, 0, 1), 1.15, 4.2, 6, IRONW); for (int i = 0; i < 6; i++) ring(v(wx, 2, wz - 1.6 + i * .6), v(0, 0, 1), 1.35, .3, .34, 12, IRONL, 0);
      limb(v(wx + 1.5, 3.2, wz + 2.9), v(wx + 1.5, .6, wz + 2.9), .42, HOTC); disc(v(wx + 1.5, 3.4, wz + 2.9), v(0, 1, 0), .5, .4, 5, HOTC); light(wx + 2.4, 2.6, wz + 3.4, 0x50ffb0, 22, .5);
      // the Mother, along the rail: her head has come up beside the ship
      Lie mother = new Lie(-38, 25, -45, 1.24, .33, -.16, .98, .0042);
      whale(mother, 2, true);
      light(-16, 40, -8, 0x8fffd2, 2600, 8); light(-40, 10, -26, 0x7f9cff, 900, 8);
      double[] c = skin(5.7, 0), ch = mother.at(c[0] * 1.08, c[1], c[2]); chain(v(wx - 1, 2.8, wz), ch, 1.3, .3, IRONL);
      // her kin, farther out, each on its own ship's chain
      Lie b = new Lie(62, 46, -150, -1.1, .12, .1, .62, .004), d = new Lie(-88, 78, -210, 1.25, .2, -.1, .6, .005), e = new Lie(14, 96, -240, -.7, .3, .2, .42, .005);
      whale(b, 1, true); whale(d, 1, true); whale(e, 1, false);
      blackShip(74, -4, -120, -20, 1.0, 5, false); blackShip(28, 10, -168, 30, 1.0, 7, false); blackShip(-96, 22, -190, 55, 1.05, 9, false); blackShip(126, 30, -230, 10, 1.2, 11, false);
      blocksAt(0, 0, 0, 0);
      chain(v(74, 0, -112), b.at(0, -10, 8), 3, .7, IRONW); chain(v(-96, 26, -184), d.at(0, -10, 8), 3, .7, IRONW);
      // the sea of cloud, far down
      for (int i = 0; i < 120; i++) { double x = (hash(i, 1, 81) - .5) * 620, z = -60 - 330 * hash(i, 2, 81), w = 26 + 30 * hash(i, 3, 81), y = -74 + 12 * hash(i, 4, 81); for (int j = 0; j < 7; j++) { double q = w * (.4 + .5 * hash(i, j, 82)), ox = (hash(i, j, 83) - .5) * w * 2, oz = (hash(i, j, 84) - .5) * w; part(x + ox - q, y - 9, z + oz - q * .7, x + ox + q, y + 8 * hash(i, j, 85), z + oz + q * .7, CLOUDS); } }
      heaven = r -> aurora(r);
   }

   static double[] aurora(double[] d) {
      double t = Math.max(0, d[1]);
      double[] o = v(.012 + .012 * (1 - t), .022 + .03 * (1 - t), .05 + .05 * (1 - t));
      int sx = (int) Math.floor(Math.atan2(d[0], d[2]) * 210), sy = (int) Math.floor(Math.asin(Math.max(-1, Math.min(1, d[1]))) * 210);
      if (d[1] > .02 && hash(sx, sy, 77) > .9955) { double q = .3 + 1.1 * hash(sy, sx, 5); o[0] += q * .8; o[1] += q * .95; o[2] += q; }
      if (d[1] > .015) for (int j = 0; j < 26; j++) {
         double h = 1 + j * .055, x = d[0] / d[1] * h, z = d[2] / d[1] * h, up = j / 25.0;
         for (int k = 0; k < 4; k++) {
            double a = .62 + k * .52, u = x * Math.cos(a) + z * Math.sin(a), w = -x * Math.sin(a) + z * Math.cos(a), mid = new double[] {-1.9, .9, 3.4, -4.6}[k] + .7 * Math.sin(w * .8 + k * 2) + .28 * Math.sin(w * 2.3 + k), q = u - mid;
            double ray = .35 + .65 * n2(w * 34 + 90 * k, k * 9, 3, 31 + k), body = Math.exp(-q * q * 42) * ray * Math.pow(1 - up, .8) * (up < .06 ? up / .06 : 1), far = Math.exp(-.011 * (x * x + z * z));
            double g = body * far * .21;
            o[0] += g * (.10 + 1.15 * up * up + .5 * up); o[1] += g * (1.25 * (1 - up) + .10); o[2] += g * (.48 + .95 * up);
         }
      }
      return o;
   }

   /** Thole, in sixteenths, facing south. He has not let go of the line for so long that his hand has closed round it. */
   void thole() {
      // boots, wide apart, as on a deck that heels
      for (int s = -1; s <= 1; s += 2) { limb(v(s * 9, 40, 0), v(s * 13, 20, 3), 9, OIL); limb(v(s * 13, 21, 3), v(s * 15, 3, 1), 8.4, OILE); box(s * 15 - 5.4, 0, -5, s * 15 + 5.4, 6, 9, OIL); ring(v(s * 14, 19, 2.6), v(0, 1, 0), 5.6, 1.4, 2.4, 10, ROPED, 0); }
      // the oilskin: a bell of stiff black cloth, open in front, its hem torn
      for (int i = 0; i < 18; i++) {
         double a = Math.PI * 2 * i / 18, c = Math.cos(a), t = Math.sin(a); if (t > .82) continue;
         double[] w = v(-t, 0, c); double out = 1 + .22 * hash(i, 1, 9), low = 9 + 11 * hash(i, 2, 9);
         bar(v(c * 13, 66, t * 9 - 1), v(c * 17, 40, t * 13 - 2), w, 6.6, 1.6, OIL); bar(v(c * 17, 41, t * 13 - 2), v(c * 22 * out, low, t * 19 * out - 3), w, 7.6, 1.4, i % 3 == 0 ? OILE : OIL);
      }
      box(-13, 58, -9, 13, 84, 8, OIL); box(-17, 78, -10, 17, 91, 8, OIL); bar(v(0, 88, 9), v(0, 46, 11), v(1, 0, 0), 4, 1.2, OILE);
      for (int i = 0; i < 5; i++) disc(v(3.4, 50 + i * 7.5, 11.4 - i * .4), v(0, 0, 1), 1.3, 1, 5, IRONL);
      // the belt, and the great ring the chain goes to
      ring(v(0, 47, -1), v(0, 1, 0), 18.6, 2, 5, 20, ROPED, 0); ring(v(-15, 46, 10), norm(v(-.8, 0, .6)), 5.4, 2.2, 2.2, 12, IRONL, 0);
      // rope round his chest, wound and wound
      for (int i = 0; i < 5; i++) ring(v(0, 62 + i * 4.4, -1), norm(v(.34, 1, .12)), 16.4 + i * .5, 2, 2.4, 20, i % 2 == 0 ? ROPE : ROPED, 0);
      // cape on the shoulders
      for (int i = 0; i < 14; i++) { double a = Math.PI * 2 * i / 14, c = Math.cos(a), t = Math.sin(a); bar(v(c * 9, 93, t * 6 - 1), v(c * 23, 77 + 3 * hash(i, 4, 4), t * 14 - 1), v(-t, 0, c), 9.4, 1.5, i % 2 == 0 ? OIL : OILE); }
      // irons on his back, a fan of them, taller than any mast near him
      for (int i = 0; i < 7; i++) { double a = Math.toRadians(-54 + i * 18), l = 78 + 10 * Math.cos(a * 2) + 6 * hash(i, 5, 5); double[] p = v(Math.sin(a) * 6, 62, -12 - i % 2 * 2), q = v(Math.sin(a) * l, 62 + Math.cos(a) * l, -20 - i % 2 * 3); limb(p, q, 1.9, HULLT); double[] n = norm(sub(q, p)); shard(q, v(q[0] + n[0] * 13, q[1] + n[1] * 13, q[2] + n[2] * 13), 4.4, IRONL); double[] sd = norm(cross(n, v(0, 0, 1))); for (int s = -1; s <= 1; s += 2) limb(v(q[0] + n[0] * 5, q[1] + n[1] * 5, q[2] + n[2] * 5), v(q[0] + s * sd[0] * 5 - n[0] * 2, q[1] + s * sd[1] * 5 - n[1] * 2, q[2] + n[2]), 1.3, IRONL); ring(mix(p, q, .9), n, 1.7, 1, 3, 6, ROPE, 0); }
      // the head: a wide hat, a lamp hung under it, a beard of rope
      box(-6, 92, -5, 6, 105, 6, HANDC); disc(v(0, 107, -1), norm(v(0, 1, .10)), 16, 1.8, 9, OIL); disc(v(0, 106, -6), norm(v(0, 1, .34)), 17, 1.6, 9, OILE); lathe1(0, 107, -1, new double[][] {{10, 0}, {9.4, 5}, {7.6, 9}, {3.4, 11.4}, {0, 12}}, 12, 1.6, OIL);
      for (int s = -1; s <= 1; s += 2) { box(s * 2.9 - 1.3, 99.6, 5.8, s * 2.9 + 1.3, 101.6, 6.9, HOTC); bar(v(s * 1, 102.2, 7), v(s * 6, 103.6, 6.4), v(0, 1, 0), 1.6, 1.6, BEARD); }
      bar(v(0, 101, 6.4), v(0, 96.4, 8.6), v(1, 0, 0), 2.6, 2.4, HANDC);
      for (int i = 0; i < 9; i++) { double x = -7.2 + i * 1.8, l = 27 - Math.abs(i - 4) * 3.4; tube(v(x * .9, 97 - .2 * Math.abs(i - 4), 6.6), v(x * .62, 97 - l, 12.6 + (i % 2)), -.8, 2.3, i % 3 == 1 ? ROPE : BEARD); if (i % 2 == 0) ring(v(x * .7, 97 - l * .7, 11.4), v(0, 1, 0), 1.7, .7, 1.2, 6, IRONL, 0); }
      // right arm up, and the great iron ready to be thrown
      limb(v(17, 87, -1), v(31, 92, -6), 9, OIL); limb(v(31, 90, -6), v(36, 108, 2), 7.6, OILE); box(32.4, 107, -1.6, 40, 114, 6, HANDC);
      double[] lo = v(33, 118, -52), hi = v(39, 100, 62); limb(lo, hi, 3, HULLT); double[] f = norm(sub(hi, lo)); double[] tip = v(hi[0] + f[0] * 22, hi[1] + f[1] * 22, hi[2] + f[2] * 22); limb(hi, mix(hi, tip, .5), 2.2, IRONL); shard(mix(hi, tip, .3), tip, 6.4, IRONL);
      for (int s = -1; s <= 1; s += 2) limb(v(hi[0] + f[0] * 13, hi[1] + f[1] * 13, hi[2] + f[2] * 13), v(hi[0] + s * 7.4, hi[1] + 1, hi[2] + 1), 2, IRONL); for (int i = 0; i < 5; i++) ring(v(hi[0] - f[0] * i * 2.2, hi[1] - f[1] * i * 2.2, hi[2] - f[2] * i * 2.2), f, 2.5, 1.1, 1.8, 7, ROPE, 0);
      tube(lo, v(-29, 58, 14), 26, 1.5, ROPE);
      // left arm low, and the line that has grown into the fist
      limb(v(-17, 86, -1), v(-27, 70, 5), 9, OIL); limb(v(-27, 72, 5), v(-29, 57, 14), 7.6, OILE); box(-34, 49, 9, -25, 58, 19, HANDC); for (int i = 0; i < 6; i++) ring(v(-29.4, 50 + i * 1.7, 14), norm(v(.1 * (i % 3 - 1), 1, .2)), 6.8, 1.6, 1.8, 10, i % 2 == 0 ? ROPE : BEARD, 0);
      // a lamp at his belt
      box(12, 36, 14, 18, 44, 20, AMBER); box(11, 44, 13, 19, 46, 21, IRONW); box(11, 34, 13, 19, 36, 21, IRONW);
   }

   void lathe1(double x, double y, double z, double[][] p, int parts, double thick, Mat m) {
      for (int i = 0; i + 1 < p.length; i++) for (int k = 0; k < parts; k++) { double a = Math.PI * 2 * k / parts, c = Math.cos(a), s = Math.sin(a), r = Math.max(p[i][0], p[i + 1][0]); bar(v(x + c * p[i][0], y + p[i][1], z + s * p[i][0]), v(x + c * p[i + 1][0], y + p[i + 1][1], z + s * p[i + 1][0]), v(-s, 0, c), 2 * Math.PI * r / parts * 1.06, thick, m); }
   }

   public static void main(String[] args) throws Exception {
      double scale = Double.parseDouble(args[1]);
      GateConceptA7 c = new GateConceptA7();
      c.scene();
      c.at(5.4, 0, .4, -30, 1.3); c.thole();
      c.blocksAt(0, 0, 0, 0);
      c.chain(v(-8.4, 2.9, -1.6), v(3.7, 3.8, .8), .8, .2, IRONL);
      c.light(4.2, 8.2, 3.6, 0x66ffc0, 7, .6); c.light(6.6, 3, 4, 0xffa850, 34, .4); c.light(9, 13, 6, 0xcfe4ff, 150, 2);
      c.hunterAt(-3.6, 0, 9.2, -14);
      c.sun(-60, 150, 60, 0x7ef0c8, .55); c.sun(140, 120, -120, 0xa184ff, .8);
      c.light(1, 9, 12, 0xbfe0ff, 90, 3);
      c.eye = v(-4.6, 2.2, 17.2); c.look = v(-4.4, 12.4, -14); c.fov = 80;
      c.ambient = v(.085, .125, .19); c.fog = v(.022, .05, .085); c.fogDepth = 330; c.exposure = 1.25;
      File dir = new File(args[0]); dir.mkdirs();
      c.render(new File(dir, "a7-sky-whalers.png"), (int) (1600 * scale), (int) (1000 * scale), Integer.parseInt(args[2]));
   }
}
