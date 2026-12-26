import java.io.File;

/**
 * Concept art for gate c1, the Moth Observatory, and its Lord, the Pale Astronomer (docs/gates/c1-moth-observatory.md).
 * Build and run: javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptC1.java
 * java -cp <tmp> GateConceptC1 docs/shots/gates/worlds/c1-moth-observatory.png <scale> <samples>
 */
public class GateConceptC1 extends GateConcept {
   static final Mat
      NIGHT = mat(TILE, 0, .3, 0x2a3e78, 0x24366c, 0x304684, 0x283a72), NIGHTD = mat(TILE, 0, .3, 0x1f2e5c, 0x1b2852, 0x253668), RIB = mat(METAL, .02, .9, 0xb0843c, 0x9c7434, 0xc0924a), STARG = mat(GLOW, 1.5, 0, 0xffd890),
      SLATE = mat(TILE, 0, .5, 0x2a2e3c, 0x252936, 0x313646), SLATEL = mat(TILE, 0, .5, 0x3a4052, 0x343a4a, 0x424a5e), WALLB = mat(BRICK, 0, .1, 0x565a6c, 0x4c5060, 0x626678),
      SILK = mat(CLOTH, .05, .3, 0xd8d4d0, 0xc8c4c4, 0xe6e2dc), IVORY = mat(CLOTH, .03, .2, 0xcac4bc, 0xb8b2ac, 0xdad4cc), ROBE = mat(CLOTH, 0, .1, 0x59607c, 0x4d546e, 0x666e8c), ROBED = mat(CLOTH, 0, .1, 0x2a2f48, 0x24283e, 0x323852),
      WINGP = mat(CLOTH, .1, .5, 0xe2dccc, 0xd2ccc0, 0xeee8da), WINGE = mat(CLOTH, .05, .3, 0xa99a86, 0x988a78, 0xb8a894), WINGB = mat(CLOTH, .02, .2, 0x4a4256, 0x40394c, 0x564e64), FUR = mat(CLOTH, .06, .1, 0xe8e2d6, 0xd8d2c6, 0xf4eee2),
      SPOT = mat(GLOW, 1.1, 0, 0x8fb4ff), LENS = mat(GLOW, 2.4, 0, 0xc8dcff), BEAMF = mat(GLOW, .3, 0, 0x9db8f0, 0xa8c2f6, 0x92aeea), TUBEB = mat(METAL, 0, .9, 0x8a6a34, 0x7a5d2c, 0x9a783c), TUBED = mat(METAL, 0, .7, 0x2c3448, 0x262d3e, 0x343d54), MOTH = mat(GLOW, .95, 0, 0xe8ecff, 0xd8e0ff);
   static final double R = 25, WALL = 7, HIGH = 27, SLIT = 6;
   static final double[] MOONWARD = norm(v(.03, .52, -1));

   /** The dome's inside at an angle round and an angle up. */
   static double[] on(double a, double up, double in) {
      return v(Math.sin(a) * Math.cos(up) * (R - in), WALL + Math.sin(up) * (HIGH - in), -Math.cos(a) * Math.cos(up) * (R - in));
   }

   void hall() {
      for (int x = -30; x <= 30; x++) for (int z = -30; z <= 34; z++) {
         double d = Math.hypot(x + .5, z + .5);
         if (d < 26.5) set(x, -1, z, d > 22 && d < 23 || d > 12 && d < 13 ? OLDBRASS : (Math.floorDiv(x, 2) + Math.floorDiv(z, 2) & 1) == 0 ? SLATE : SLATEL);
         if (d >= R && d < 26.6 && !(Math.abs(x + .5) < SLIT)) for (int y = 0; y < 7; y++) set(x, y, z, y == 0 || y == 6 ? SLATEL : WALLB);
         if (d >= R - 1.2 && d < R && !(Math.abs(x + .5) < SLIT) && (int) (Math.atan2(x, z) / Math.PI * 24 + 100) % 3 == 0) for (int y = 0; y < 6; y++) set(x, y, z, y > 0 && y < 5 ? OAK : SLATEL);
      }
      blocksAt(0, 0, 0, 0);
      // hour lines inlaid in the floor
      for (int i = 0; i < 24; i++) { double a = Math.PI * i / 12; bar(v(Math.sin(a) * 13, .01, Math.cos(a) * 13), v(Math.sin(a) * 22, .01, Math.cos(a) * 22), v(0, 1, 0), .05, i % 6 == 0 ? .4 : .14, RIB); }
      int round = 72, rows = 22;
      for (int i = 0; i < round; i++) for (int j = 0; j < rows; j++) {
         double a = 2 * Math.PI * (i + .5) / round, up = Math.PI / 2 * (j + .5) / rows, step = 2 * Math.PI / round;
         double[] c = on(a, up, 0);
         if (Math.abs(c[0]) < SLIT + .4) continue;
         double[] b = on(a, up - Math.PI / 4 / rows, 0), t = on(a, up + Math.PI / 4 / rows, 0);
         bar(b, t, v(Math.cos(a), 0, Math.sin(a)), step * R * Math.cos(up) * 1.06 + .1, .5, hash(i, j, 4) > .5 ? NIGHT : NIGHTD);
      }
      for (int i = 0; i < 18; i++) for (int j = 0; j < 14; j++) {
         double a = 2 * Math.PI * (i + .5) / 18;
         double[] p = on(a, Math.PI / 2 * j / 14, .5), q = on(a, Math.PI / 2 * (j + 1) / 14, .5);
         if (Math.abs(p[0]) < SLIT + .5 || Math.abs(q[0]) < SLIT + .5) continue;
         bar(p, q, v(Math.cos(a), 0, Math.sin(a)), .55, .7, RIB);
      }
      for (double up : new double[] {.02, .5, .95}) for (int i = 0; i < 96; i++) {
         double[] p = on(2 * Math.PI * i / 96, up, .5), q = on(2 * Math.PI * (i + 1) / 96, up, .5);
         if (Math.abs(p[0]) < SLIT + .3 || Math.abs(q[0]) < SLIT + .3) continue;
         limb(p, q, up < .1 ? .9 : .4, RIB);
      }
      // the two lips of the slit, over the top from wall to wall
      for (int s = -1; s <= 1; s += 2) for (int j = 0; j < 40; j++) {
         double u = Math.PI * j / 40, w = Math.PI * (j + 1) / 40, k = Math.sqrt(1 - SLIT * SLIT / R / R);
         double[] p = v(s * SLIT, WALL + Math.sin(u) * HIGH * k, -Math.cos(u) * R * k), q = v(s * SLIT, WALL + Math.sin(w) * HIGH * k, -Math.cos(w) * R * k);
         bar(p, q, v(1, 0, 0), 1.3, 1.5, RIB); bar(v(p[0] + s * .9, p[1], p[2]), v(q[0] + s * .9, q[1], q[2]), v(1, 0, 0), .5, 2.2, TUBED);
      }
      for (int s = -1; s <= 1; s += 2) for (int e = -1; e <= 1; e += 2) { box(s * SLIT - .8, 0, e * 24.4 - .8, s * SLIT + .8, 8, e * 24.4 + .8, SLATEL); box(s * SLIT - 1, 7.4, e * 24.4 - 1, s * SLIT + 1, 8.2, e * 24.4 + 1, RIB); }
      // painted stars and the lines between them
      double[] last = null;
      for (int i = 0; i < 260; i++) {
         double a = hash(i, 1, 7) * Math.PI * 2, up = .08 + 1.2 * hash(i, 2, 7);
         if (i % 6 != 0 && last != null) { a = last[0] + (hash(i, 3, 7) - .5) * .32; up = Math.max(.08, Math.min(1.35, last[1] + (hash(i, 4, 7) - .5) * .3)); }
         double[] p = on(a, up, .34), q = last == null ? p : on(last[0], last[1], .32);
         boolean in = Math.abs(p[0]) > SLIT + 1.2 && Math.abs(q[0]) > SLIT + 1.2;
         if (in) { double s = .16 + .22 * hash(i, 5, 7); disc(p, v(-p[0], WALL - p[1], -p[2]), s, .08, 4, STARG); if (i % 6 != 0 && last != null) limb(p, q, .06, RIB); }
         last = new double[] {a, up};
      }
   }

   void telescope(double x, double z) {
      blocksAt(0, 0, 0, 0);
      lathe(x, z, new double[][] {{3.2, 0}, {3.2, .7}, {2.6, .8}, {2.2, 2.6}, {1.6, 3}, {1.5, 6}, {2.2, 6.6}, {2.2, 7.2}}, 16, .5, SLATEL);
      for (double y : new double[] {.75, 2.8, 6.6}) ring(v(x, y, z), v(0, 1, 0), y > 5 ? 2.4 : y > 2 ? 2 : 3, .4, .35, 20, RIB, 0);
      // the hand wheel hunters strike
      ring(v(x, 1.7, z), v(0, 1, 0), 3.5, .22, .22, 24, RIB, 0);
      for (int i = 0; i < 12; i++) { double a = Math.PI * i / 6; limb(v(x + Math.sin(a) * 2, 1.7, z + Math.cos(a) * 2), v(x + Math.sin(a) * 4.3, 1.7, z + Math.cos(a) * 4.3), .16, RIB); limb(v(x + Math.sin(a) * 4, 1.7, z + Math.cos(a) * 4), v(x + Math.sin(a) * 4.5, 1.7, z + Math.cos(a) * 4.5), .3, OAK); }
      // fork and tube
      double[] c = v(x, 11, z), d = norm(v(-.18, .62, -1)), side = norm(cross(d, v(0, 1, 0)));
      for (int s = -1; s <= 1; s += 2) { double[] e = v(c[0] + side[0] * 2.7 * s, 11, c[2] + side[2] * 2.7 * s); limb(v(x + side[0] * 1.4 * s, 7, z + side[2] * 1.4 * s), v(e[0], 8.6, e[2]), .9, TUBEB); limb(v(e[0], 8.4, e[2]), e, .9, TUBEB); disc(e, side, 1.1, .7, 8, RIB); }
      double[][] prof = {{-9, 1}, {-7.6, 1}, {-7.6, 1.35}, {-3, 1.35}, {-3, 1.75}, {4, 1.95}, {12, 2.15}, {12, 2.5}, {14, 2.6}};
      double[] up = cross(side, d);
      for (int i = 0; i + 1 < prof.length; i++) for (int k = 0; k < 16; k++) {
         double a = Math.PI * 2 * k / 16, r0 = prof[i][1], r1 = prof[i + 1][1], co = Math.cos(a), si = Math.sin(a);
         double[] p = new double[3], q = new double[3], t = new double[3];
         for (int m = 0; m < 3; m++) { double n = side[m] * co + up[m] * si; p[m] = c[m] + d[m] * prof[i][0] + n * r0; q[m] = c[m] + d[m] * prof[i + 1][0] + n * r1; t[m] = -side[m] * si + up[m] * co; }
         if (prof[i + 1][0] > prof[i][0]) bar(p, q, t, 2 * Math.PI * r1 / 16 * 1.05, .16, i == 4 || i == 5 ? TUBED : TUBEB);
      }
      for (double t : new double[] {-7.6, -3, .2, 4, 8, 12, 14}) ring(v(c[0] + d[0] * t, c[1] + d[1] * t, c[2] + d[2] * t), d, t < -5 ? 1.45 : t < 0 ? 1.8 : 1.95 + t * .05, .34, .5, 20, RIB, 0);
      limb(v(c[0] + d[0] * -6 + up[0] * 2, c[1] + d[1] * -6 + up[1] * 2, c[2] + d[2] * -6 + up[2] * 2), v(c[0] + d[0] * 2 + up[0] * 2.7, c[1] + d[1] * 2 + up[1] * 2.7, c[2] + d[2] * 2 + up[2] * 2.7), .5, RIB);
      double[] eyeEnd = v(c[0] - d[0] * 9.1, c[1] - d[1] * 9.1, c[2] - d[2] * 9.1);
      disc(eyeEnd, d, .8, .1, 8, LENS);
   }

   void moth(double x, double y, double z, double turn, double s, double lift, Mat m) {
      at(x, y, z, turn, s);
      box(-.7, -.7, -2, .7, .7, 2.4, FUR);
      for (int k = -1; k <= 1; k += 2) { bar(v(0, .3, .8), v(k * 6, 6 * lift, 2), v(0, 0, 1), 4.6, .25, m); bar(v(0, .2, -1), v(k * 4.4, 4 * lift, -2.6), v(0, 0, 1), 3.4, .25, m); limb(v(0, .5, 2.2), v(k * 2, 1.4, 4.6), .25, FUR); }
   }

   /** One great wing: a fan of long scales from the shoulder, eye spots on the fore wing. */
   void wing(int s, boolean fore, double[] root, double from, double to, double len, int n) {
      double zb = root[2];
      for (int i = 0; i < n; i++) {
         double t = i / (n - 1.0), a = Math.toRadians(from + (to - from) * t), l = len * (fore ? 1 - .34 * t + .03 * Math.sin(t * 25) : .86 + .16 * Math.sin(t * 3.1)), z = zb - 1 - t * 2.6 - (i & 1) * .4;
         double[] tip = v(root[0] + s * Math.sin(a) * l, root[1] + Math.cos(a) * l, z - 7 - 5 * Math.sin(t * 3)), in = mix(root, tip, .1);
         double wd = Math.toRadians(Math.abs(to - from)) / n * len * 1.05;
         bar(in, mix(root, tip, .5), v(1, 0, 0), wd * 1.02, .7, WINGE);
         bar(mix(root, tip, .42), mix(root, tip, .66), v(1, 0, 0), wd * .92, .8, WINGB);
         bar(mix(root, tip, .62), mix(root, tip, .93), v(1, 0, 0), wd * 1.1, .8, WINGP);
         bar(mix(root, tip, .92), tip, v(1, 0, 0), wd * 1.12, .7, i % 2 == 0 ? WINGB : WINGE);
      }
      double a = Math.toRadians(from + (to - from) * .42);
      double l = len * .62;
      double[] c = v(root[0] + s * Math.sin(a) * l, root[1] + Math.cos(a) * l, zb - 5);
      disc(c, v(0, 0, 1), fore ? 5.6 : 4.4, .8, 8, WINGB); disc(v(c[0], c[1], c[2] + .6), v(0, 0, 1), fore ? 4.4 : 3.4, .8, 8, WINGP); disc(v(c[0], c[1], c[2] + 1.2), v(0, 0, 1), fore ? 3 : 2.3, .8, 8, ROBED); disc(v(c[0] + .6, c[1] + .6, c[2] + 1.8), v(0, 0, 1), fore ? 1.5 : 1.1, .8, 6, SPOT);
   }

   /** The Pale Astronomer: 80 units to the crown. Front is +z. */
   void astronomer() {
      for (int s = -1; s <= 1; s += 2) {
         wing(s, false, v(s * 4, 52, -6), 100, 168, 47, 19);
         wing(s, true, v(s * 5, 60, -7), 30, 104, 60, 25);
      }
      // the robe, long and narrow, in folds
      for (int i = 0; i < 18; i++) {
         double a = Math.PI * 2 * i / 18, c = Math.cos(a), si = Math.sin(a), lo = 1.6 * hash(i, 1, 3);
         bar(v(c * 6.4, 45, si * 5), v(c * 9, 22, si * 8), v(-si, 0, c), 3.6, 1, i % 3 == 0 ? IVORY : ROBE);
         bar(v(c * 9, 23, si * 8), v(c * 13.4, lo, si * 13), v(-si, 0, c), 5, 1, i % 3 == 0 ? IVORY : i % 3 == 1 ? ROBE : ROBED);
         bar(v(c * 13, lo + 2.4, si * 12.6), v(c * 13.7, lo, si * 13.3), v(-si, 0, c), 5, 1.2, RIB);
      }
      bar(v(0, 46, 6), v(0, 5, 13), v(1, 0, 0), 5.6, 1, IVORY); for (int i = 0; i < 6; i++) disc(v(0, 41 - i * 6.4, 7.2 + i * 1.05), v(0, .1, 1), i % 2 == 0 ? 1.9 : 1.2, .8, 6, i % 2 == 0 ? RIB : SPOT);
      box(-7, 43.6, -5.6, 7, 47, 6.4, RIB); box(-6.6, 46, -5, 6.6, 60, 5, ROBE); bar(v(0, 60, 5.4), v(0, 47, 6), v(1, 0, 0), 6, 1, IVORY); bar(v(-6, 60, 0), v(-7.4, 46, 1), v(0, 0, 1), 9, 1, ROBED); bar(v(6, 60, 0), v(7.4, 46, 1), v(0, 0, 1), 9, 1, ROBED);
      // the ruff: a moth's fur
      for (int r = 0; r < 3; r++) for (int i = 0; i < 16; i++) { double a = Math.PI * 2 * (i + r * .5) / 16, c = Math.cos(a), si = Math.sin(a); bar(v(c * 3, 64 - r * .8, si * 3), v(c * (10.6 - r * .6), 61 - r * 3.2 + hash(i, r, 2), si * (8.4 - r * .4)), v(-si, 0, c), 3.2, 1.5, FUR); }
      // the head: a pale oval, one great lens and two small
      box(-3.8, 65, -3.6, 3.8, 77, 3.6, SILK); box(-3, 63.4, -2, 3, 66, 4.2, SILK); box(-3, 76, -3, 3, 79.4, 2.6, SILK); bar(v(0, 78, 3.6), v(0, 65, 4.6), v(1, 0, 0), 4.4, 1, IVORY);
      disc(v(1.6, 72.4, 4.6), v(0, 0, 1), 2.9, 1.8, 8, RIB); disc(v(1.6, 72.4, 5.5), v(0, 0, 1), 2.1, 1, 8, LENS); disc(v(-2.4, 73, 4.2), v(0, 0, 1), 1.2, 1, 6, RIB); disc(v(-2.4, 73, 4.8), v(0, 0, 1), .7, .8, 5, LENS); box(-1.6, 67, 4.8, 1.6, 67.5, 5.4, ROBED);
      ring(v(0, 73.4, 0), v(0, 1, .06), 4.8, .7, 1, 14, RIB, 0);
      // feathered antennae
      for (int s = -1; s <= 1; s += 2) { double[] p = v(s * 2, 78.6, 2); for (int i = 0; i < 9; i++) { double[] q = v(s * (2 + (i + 1) * 1.9), 79 + (i + 1) * 2.1 - i * i * .12, 3 + i * .5); limb(p, q, .7, FUR); double b = 3.6 * Math.sin((i + 1) / 10.0 * 3.1); limb(q, v(q[0] + s * b * .8, q[1] - b * .8, q[2] + .8), .5, FUR); limb(q, v(q[0] - s * b * .7, q[1] + b * .9, q[2] - .4), .5, FUR); p = q; } }
      // the rings of the sky, turning behind his head
      ring(v(0, 73, -4), v(.1, .1, 1), 15, .8, .8, 30, RIB, 0); ring(v(0, 73, -4), v(.75, .2, 1), 13, .6, .6, 28, RIB, 0); ring(v(0, 73, -4), v(-.6, .75, 1), 13.6, .5, .5, 28, OLDBRASS, 0);
      for (int i = 0; i < 5; i++) { double a = i * 1.27 + .4; disc(v(Math.cos(a) * 15, 73 + Math.sin(a) * 15, -4), v(0, 0, 1), i == 1 ? 1.9 : 1.2, 1.6, 6, i == 1 ? LENS : RIB); }
      // right hand holds the great dividers, point down
      limb(v(-6.5, 59, 0), v(-14, 49, 5), 4.6, ROBE); limb(v(-14, 49, 5), v(-19, 47, 14), 6, ROBED); bar(v(-15, 47, 8), v(-17, 34, 11), v(0, 0, 1), 8, 1, IVORY); limb(v(-19, 47, 14), v(-21, 47, 17), 2.8, SILK); for (int f = 0; f < 4; f++) limb(v(-21, 45.4 + f, 16.4), v(-23, 45.2 + f, 18.6), .8, SILK);
      double[] head = v(-24, 87, 17); limb(v(-20.6, 0, 18), v(-20.8, 22, 18), 1, STEEL); limb(v(-20.8, 20, 18), head, 2.2, RIB); limb(head, v(-37, 30, 20), 2, RIB); limb(v(-37, 31, 20), v(-41, 12, 21), .9, STEEL); disc(head, v(0, 0, 1), 3.6, 2.4, 8, RIB); disc(v(-24, 87, 18.6), v(0, 0, 1), 2, 1, 6, SPOT); limb(v(-24, 90, 17), v(-24.6, 97, 17), 1.3, RIB);
      double[] arc = null; for (int i = 0; i <= 8; i++) { double a = Math.toRadians(-94 - i * 2.7), l = 33; double[] p = v(-24 + Math.cos(a) * l, 87 + Math.sin(a) * l, 18); if (arc != null) limb(arc, p, 1.1, RIB); arc = p; }
      // the left hand lifts a small moon-white moth
      limb(v(6.5, 59, 0), v(14, 50, 5), 4.6, ROBE); limb(v(14, 50, 5), v(18, 57, 14), 5.6, ROBED); bar(v(15, 51, 8), v(17, 37, 11), v(0, 0, 1), 8, 1, IVORY); limb(v(18, 57, 14), v(18.6, 60, 16), 2.8, SILK); for (int f = 0; f < 4; f++) limb(v(17 + f * 1.1, 60, 16), v(16.4 + f * 1.6, 63.6, 17.4), .8, SILK);
   }

   void scene() {
      hall();
      telescope(8.6, -4);
      at(-1.5, 0, 7.4, -6, 1.45); astronomer();
      double[] h = w(v(18, 67, 17)); moth(h[0], h[1], h[2], 30, 1.6, .8, MOTH);
      // the moonbeam across the floor, and what follows it
      blocksAt(0, 0, 0, 0);
      double[] a = v(8.4, .03, .4), b = v(9.4, .03, 21);
      bar(a, b, v(0, 1, 0), .04, 5, BEAMF); double[] n = norm(v(20, 0, -1)); for (int s = -1; s <= 1; s += 2) bar(v(a[0] + n[0] * 2.6 * s, .05, a[2] + n[2] * 2.6 * s), v(b[0] + n[0] * 2.6 * s, .05, b[2] + n[2] * 2.6 * s), v(0, 1, 0), .06, .18, LENS);
      for (int i = 0; i < 120; i++) { double t = hash(i, 1, 21), k = (hash(i, 2, 21) - .5) * 4.4; moth(a[0] + (b[0] - a[0]) * t + n[0] * k, .6 + 7 * Math.pow(hash(i, 3, 21), 1.4) * (1.1 - t * .6), a[2] + (b[2] - a[2]) * t + n[2] * k, hash(i, 4, 21) * 360, .5 + .7 * hash(i, 5, 21), hash(i, 6, 21) * 1.6 - .4, MOTH); }
      for (int i = 0; i < 90; i++) moth(-12 + 26 * hash(i, 1, 5), 7 + 20 * hash(i, 2, 5), -22 + 26 * hash(i, 3, 5), hash(i, 4, 5) * 360, .5 + .7 * hash(i, 5, 5), hash(i, 6, 5) * 1.6 - .4, MOTH);
      hunterAt(3.7, 0, 15.6, 22);
      // lamps along the wall
      for (int i = 0; i < 10; i++) { double q = Math.PI * 2 * (i + .5) / 10; double x = Math.sin(q) * 23.4, z = Math.cos(q) * 23.4; if (Math.abs(x) < 8) continue; blocksAt(x, 3.4, z, 0); box(-.3, -.4, -.3, .3, .4, .3, CANDLE); box(-.45, .4, -.45, .45, .6, .45, RIB); instance(0xffa050, 26, x * .96, 3.6, z * .96); }
      double[] l = w(v(0, 0, 0));
      double m = 150; sun(MOONWARD[0] * m, MOONWARD[1] * m, MOONWARD[2] * m, 0xa8c4ff, 2.6);
      spot(9.6, 5.8, 4, 9, 0, 12, 34, 0xb8d0ff, 70, .6, true);
      light(-14, 13, 22, 0x8ea2e0, 330, 6); light(4, 8, 21, 0xffd8b0, 60, 1);
   }

   static double[] sky(double[] d) {
      double c = cloud(v(d[0], Math.abs(d[1]), d[2]), 1.4, 11), y = Math.max(0, d[1]);
      double[] low = rgb(0x5a78c0), high = rgb(0x0e1638), o = mix(low, high, Math.min(1, y * 1.5));
      double[] q = MOONWARD;
      double dot = dot(d, q), ang = Math.toDegrees(Math.acos(Math.min(1, dot)));
      double halo = Math.exp(-ang / 9) * 1.1, k = .5 + .8 * c;
      double r = o[0] * k + halo * .30, g = o[1] * k + halo * .38, b = o[2] * k + halo * .62;
      int s = (int) Math.floor(Math.atan2(d[0], d[2]) * 200), e = (int) Math.floor(Math.asin(d[1]) * 200);
      if (hash(s, e, 77) > .99) { double z = hash(e, s, 5) * 1.2; r += z; g += z; b += z * 1.2; }
      double big = 9.4;
      if (ang < big) {
         double[] u = norm(cross(v(0, 1, 0), q)), w = cross(q, u);
         double x = Math.toDegrees(dot(d, u)) / big, z = Math.toDegrees(dot(d, w)) / big, sea = n2(x * 10 + 40, z * 10 + 40, 4, 31) * .6 + n2(x * 10 + 40, z * 10 + 40, 1.7, 32) * .4, spot = 0;
         for (int i = 0; i < 26; i++) { double cx = hash(i, 1, 90) * 1.7 - .85, cz = hash(i, 2, 90) * 1.7 - .85, cr = .04 + .13 * Math.pow(hash(i, 3, 90), 2.4), f = Math.hypot(x - cx, z - cz) / cr; if (f < 1.2) spot += f > .8 ? .22 : -.14; }
         double lit = 1.55 * (sea > .52 ? .72 : 1) * (1 + spot) * (1 - .35 * Math.pow(ang / big, 4));
         r = lit * .92; g = lit * .95; b = lit * 1.02;
      }
      return v(r, g, b);
   }

   public static void main(String[] a) throws Exception {
      double k = Double.parseDouble(a[1]);
      GateConceptC1 c = new GateConceptC1();
      c.scene();
      c.heaven = GateConceptC1::sky;
      c.eye = v(.4, 1.5, 23.6); c.look = v(1.4, 9.6, 0); c.fov = 62;
      c.ambient = rgb(0x4a5688); for (int i = 0; i < 3; i++) c.ambient[i] *= .55;
      c.fog = v(.05, .07, .14); c.fogDepth = 150; c.exposure = 1.15; c.gloss = .2;
      c.render(new File(a[0]), (int) (1600 * k), (int) (1000 * k), Integer.parseInt(a[2]));
   }
}
