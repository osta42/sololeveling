import java.io.File;

/**
 * Concept picture of gate s8, Where Gates Go (docs/gates/s8-where-gates-go.md), with the tools of GateConcept.
 * javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptS8.java
 * bash tools/preview-turn.sh java -Xmx1500m -cp <tmp> GateConceptS8 docs/shots/gates/worlds <scale> <samples> [ostiary]
 */
public class GateConceptS8 extends GateConcept {
   static final Mat ROBE = mat(CLOTH, 0, .04, 0x211b33, 0x1b162b, 0x29223e), ROBED = mat(CLOTH, 0, .03, 0x15111f, 0x110e1a, 0x1a1527), HEM = mat(CLOTH, .1, .1, 0x7a62b8, 0x6b55a4, 0x8a72c8), GSTONE = mat(BRICK, 0, .2, 0x57506b, 0x4c465f, 0x645c7a), GSTONED = mat(BRICK, 0, .2, 0x3a3548, 0x322d3f, 0x443e54),
      KEYG = mat(METAL, .06, 1, 0xc9a24e, 0xb88f40, 0xdcb765), KEYD = mat(METAL, 0, .6, 0x7c6230, 0x6b5428, 0x8d713a), SHEET = mat(GLOW, 1.5, 0, 0xa888ff, 0xb79cff, 0x9a78f4), SHEETD = mat(GLOW, .8, 0, 0x5a40a8, 0x4e3696), STARG = mat(GLOW, 3.4, 0, 0xb8a0ff), STARW = mat(GLOW, 3.4, 0, 0xffe0b0),
      REDLAC = mat(PLANK, 0, .5, 0x9a2420, 0x861d1a, 0xad2e28), BLUEP = mat(PLANK, 0, .2, 0x3c6f96, 0x336284, 0x487da6), TEALP = mat(PLANK, 0, .2, 0x2c7a74, 0x246a65, 0x368a83), PINKP = mat(PLANK, 0, .1, 0xd898b0, 0xc888a1, 0xe6a9bf), WHITEP = mat(PLANK, 0, .2, 0xc9c4b8, 0xb9b4a8, 0xd7d2c6), AMBERP = mat(CRYSTAL, .3, .9, 0xd98a1c, 0xc57b14, 0xeb9c2c), OAKP = mat(PLANK, 0, .1, 0x7a5a34, 0x6b4e2c, 0x89673e), IRONP = mat(METAL, 0, .5, 0x4a4d55, 0x40434a, 0x565a63),
      WHEAT = mat(CLOTH, .02, 0, 0xc99a3c, 0xb78930, 0xdaab4a), WAVE = mat(CRYSTAL, .3, .9, 0x1c8a90, 0x157a82, 0x2a9ca0), DIRT = mat(ROCK, 0, 0, 0x5a4434, 0x4d3a2c, 0x674f3d), KITER = mat(CLOTH, .08, 0, 0xe05040), KITEY = mat(CLOTH, .08, 0, 0xf0c040), LAMPW = mat(GLOW, 7, 0, 0xffd080), SWORDM = mat(METAL, .04, 1, 0xaab0b8, 0xbcc2c9);

   /** One leaf of a door, hung by its top at (0, 0): w wide, h high, facing +z. Eight kinds, one for each gate he may open. */
   void leaf(double x, double y, double z, double w, double h, int kind) {
      Mat[] boards = {WHITEP, OAKP, BLUEP, TEALP, REDLAC, PINKP, IRONP, AMBERP}, bands = {KEYD, IRON, WHITEP, KEYG, KEYG, WHITEP, RUST, KEYD};
      box(x - w / 2, y - h, z - .9, x + w / 2, y, z + .9, boards[kind]);
      box(x - w / 2 - .4, y - h * .22, z - 1.3, x + w / 2 + .4, y - h * .14, z + 1.3, bands[kind]);
      box(x - w / 2 - .4, y - h * .86, z - 1.3, x + w / 2 + .4, y - h * .78, z + 1.3, bands[kind]);
      if (kind % 2 == 0) { box(x - w * .32, y - h * .72, z - 1.2, x + w * .32, y - h * .3, z + 1.2, bands[kind]); box(x - w * .24, y - h * .69, z - 1.5, x + w * .24, y - h * .33, z + 1.5, boards[kind]); }
      else for (int i = -1; i <= 1; i++) box(x + i * w * .28 - .4, y - h * .76, z - 1.25, x + i * w * .28 + .4, y - h * .24, z + 1.25, bands[kind]);
      disc(v(x + (x > 0 ? -1 : 1) * w * .36, y - h * .52, z + 1.1), v(0, 0, 1), w * .06, .6, 6, KEYG);
   }

   /** The Ostiary, in sixteenths of a block; 152 of them high. */
   void ostiary() {
      // two pillars for legs, and the robe over them, open in front
      for (int d = -1; d <= 1; d += 2) {
         box(d * 9 - 5, 0, -5, d * 9 + 5, 5, 7, GSTONED); box(d * 9 - 3.6, 5, -3.6, d * 9 + 3.6, 46, 3.6, GSTONE); box(d * 9 - 4.4, 24, -4.4, d * 9 + 4.4, 27, 4.4, GSTONED);
         bar(v(d * 7, 84, 7), v(d * 13, 7, 14), v(1, 0, 0), 12, 1.6, ROBE); bar(v(d * 13, 7.6, 14.3), v(d * 13.3, 3.6, 14.7), v(1, 0, 0), 12.6, 2.2, HEM);
         bar(v(d * 11, 84, 0), v(d * 21, 5, 2), v(0, 0, 1), 17, 1.6, ROBED); bar(v(d * 12, 84, -7), v(d * 19, 4, -12), v(1, 0, 0), 15, 1.6, ROBE);
      }
      bar(v(0, 84, -9), v(0, 4, -17), v(1, 0, 0), 24, 1.6, ROBED);
      // the trunk, a stole, and the keyhole in his breast
      box(-11, 80, -7, 11, 112, 7, ROBE); box(-13, 98, -8, 13, 114, 8, ROBED);
      for (int d = -1; d <= 1; d += 2) { bar(v(d * 6.6, 113, 8.6), v(d * 5, 82, 8.4), v(1, 0, 0), 4, 1, HEM); bar(v(d * 5, 82, 8.6), v(d * 5.4, 42, 12.4), v(1, 0, 0), 4, 1, HEM); box(d * 5.4 - 2.6, 38, 11.6, d * 5.4 + 2.6, 42, 13.4, KEYG); }
      disc(v(0, 102, 8.4), v(0, 0, 1), 2.7, 1.2, 8, SHEET); bar(v(0, 101, 8.4), v(0, 92, 8.4), v(1, 0, 0), 2.6, 1.2, SHEET);
      box(-12, 78, -8, 12, 83, 8.6, KEYD); disc(v(0, 80.5, 9), v(0, 0, 1), 3.4, 1.4, 8, KEYG);
      // the lintel he carries over his shoulders
      box(-31, 112, -7, 31, 119, 7, GSTONE); box(-33, 118, -8, 33, 121, 8, GSTONED); for (int d = -1; d <= 1; d += 2) { box(d * 30 - 4, 107, -8, d * 30 + 4, 121.6, 8, GSTONED); disc(v(d * 30, 114, 8.4), v(0, 0, 1), 2.6, 1, 6, KEYG); }
      // the head: an arch with nothing behind it but light
      box(-8, 119, -6, 8, 124, 6, ROBED);
      for (int d = -1; d <= 1; d += 2) { box(d * 11.8 - 2.6, 121, -3.6, d * 11.8 + 2.6, 137, 3.6, GSTONE); box(d * 11.8 - 3.4, 120, -4.2, d * 11.8 + 3.4, 123, 4.2, GSTONED); box(d * 11.8 - 3.2, 135.6, -4, d * 11.8 + 3.2, 138, 4, GSTONED); }
      for (int i = 0; i < 9; i++) { double a = Math.PI * i / 9, b = Math.PI * (i + 1) / 9; bar(v(12 * Math.cos(a), 137.6 + 13.4 * Math.sin(a), 0), v(12 * Math.cos(b), 137.6 + 13.4 * Math.sin(b), 0), v(0, 0, 1), i == 4 ? 9.4 : 7.4, i == 4 ? 6.4 : 4.8, i % 2 == 0 ? GSTONE : GSTONED); }
      box(-9.6, 122, -.8, 9.6, 138, .8, SHEET); for (int i = 0; i < 5; i++) { double w = 9.6 * Math.cos(Math.asin((i + .5) / 5)); box(-w, 138 + i * 2.1, -.8, w, 140.1 + i * 2.1, .8, SHEET); }
      disc(v(0, 136, 1.4), v(0, 0, 1), 2.6, .8, 8, INK); bar(v(0, 135.4, 1.4), v(0, 127, 1.4), v(1, 0, 0), 2.4, .8, INK);
      // the cloak: doors on hinges, five to a side, that open like wings
      int[] kinds = {1, 4, 0, 3, 5, 2, 7, 6, 4, 1};
      for (int d = -1; d <= 1; d += 2) for (int i = 0; i < 5; i++) { double a = Math.toRadians(12 + spread * i), l = 62 + 5 * i; feather(v(d * (20 + 3.4 * i), 116 + i * .8, -10 - 2.4 * i), v(d * Math.sin(a), -Math.cos(a), -.10), l, 16 + i, kinds[i + (d > 0 ? 5 : 0)]); }
      // arms: wide sleeves, and stone hands
      double[] sr = v(-27, 112, 2), er = v(-35, 92, 9), hr = v(-34, 84, 25), sl = v(27, 112, 2), el = v(37, 92, 6), hl = v(38, 80, 21);
      for (double[][] arm : new double[][][] {{sr, er, hr}, {sl, el, hl}}) {
         limb(arm[0], arm[1], 7.4, ROBE); limb(arm[1], mix(arm[1], arm[2], .8), 6.2, ROBED); limb(mix(arm[1], arm[2], .45), mix(arm[1], arm[2], .86), 9, ROBE); limb(mix(arm[1], arm[2], .8), mix(arm[1], arm[2], .87), 9.6, HEM);
         bar(mix(arm[1], arm[2], .5), v(arm[2][0], arm[2][1] - 14, arm[2][2] - 8), v(1, 0, 0), 6, 1.4, ROBE); limb(mix(arm[1], arm[2], .84), arm[2], 5, GSTONE);
         for (int i = 0; i < 4; i++) limb(v(arm[2][0] - 3 + i * 2, arm[2][1], arm[2][2] + 1), v(arm[2][0] - 3 + i * 2, arm[2][1] - 4.6, arm[2][2] + 4.4), 1.7, GSTONED);
      }
      key(hr[0], 0, hr[2] + 3);
      // the ring of all the keys
      ring(v(hl[0], hl[1] - 12, hl[2] + 2), v(0, 0, 1), 9, 1.4, 1.4, 14, KEYG, 0);
      Mat[] lit = {LAMPW, WHEAT, BLUEP, WAVE, REDLAC, PINKP, MOLTEN, AMBERP};
      for (int i = 0; i < 8; i++) { double a = Math.toRadians(-100 + 200 * i / 7.0 - 90), x = hl[0] + 9 * Math.cos(a), y = hl[1] - 12 + 9 * Math.sin(a); limb(v(x, y, hl[2] + 2), v(x + (i - 3.5) * .5, y - 9, hl[2] + 2 + (i % 2)), 1.1, KEYD); box(x + (i - 3.5) * .5 - .4, y - 9.6, hl[2] + 1, x + (i - 3.5) * .5 + 2.6, y - 6.6, hl[2] + 2.6, lit[i]); }
   }

   double spread = 17;

   /** A door of the cloak: from its hinge along a direction, its back to him. */
   void feather(double[] from, double[] way, double l, double w, int kind) {
      way = norm(way); double[] n = v(0, 0, 1), u = norm(cross(way, n)), f = cross(u, way), top = v(from[0] + way[0] * 5, from[1] + way[1] * 5, from[2] + way[2] * 5), low = v(from[0] + way[0] * l, from[1] + way[1] * l, from[2] + way[2] * l);
      Mat[] boards = {WHITEP, OAKP, BLUEP, TEALP, REDLAC, PINKP, IRONP, AMBERP}, bands = {KEYD, IRON, WHITEP, KEYG, KEYG, WHITEP, RUST, KEYD};
      limb(from, top, 3, KEYD); disc(from, n, 3.4, 4, 7, KEYG); bar(top, low, u, w, 1.8, boards[kind]);
      for (double[] q : new double[][] {{.06, .12}, {.88, .94}}) bar(mix(top, low, q[0]), mix(top, low, q[1]), u, w + .8, 2.8, bands[kind]);
      if (kind % 2 == 0) for (double[] q : new double[][] {{.18, .48}, {.54, .82}}) { bar(mix(top, low, q[0]), mix(top, low, q[1]), u, w * .7, 2.5, bands[kind]); bar(mix(top, low, q[0] + .02), mix(top, low, q[1] - .02), u, w * .54, 3.2, boards[kind]); }
      else for (int i = -1; i <= 1; i++) { double o = i * w * .3; double[] p = mix(top, low, .16), q = mix(top, low, .84); bar(v(p[0] + u[0] * o, p[1] + u[1] * o, p[2]), v(q[0] + u[0] * o, q[1] + u[1] * o, q[2]), u, 1.2, 2.7, bands[kind]); }
      double[] kn = mix(top, low, .51); disc(v(kn[0] + u[0] * w * .38, kn[1] + u[1] * w * .38, kn[2] + 1.8), n, 1.4, 1.2, 6, KEYG);
   }

   /** The great key, bit downwards: (x, z) is where its shaft stands. */
   void key(double x, double y, double z) {
      limb(v(x, y + 4, z), v(x, y + 122, z), 3.2, KEYG); for (double h : new double[] {34, 76, 92, 118}) limb(v(x, y + h, z), v(x, y + h + 2.6, z), 5, KEYD);
      limb(v(x, y, z), v(x, y + 5, z), 4.6, KEYD);
      // the bit: three teeth and a cut between them
      box(x - 1.3, y + 6, z, x + 1.3, y + 30, z + 7, KEYG); box(x - 1.5, y + 6, z + 6, x + 1.5, y + 12, z + 19, KEYG); box(x - 1.5, y + 15, z + 6, x + 1.5, y + 21, z + 15, KEYG); box(x - 1.5, y + 24, z + 6, x + 1.5, y + 30, z + 19, KEYG); box(x - 1.7, y + 5.4, z + 17, x + 1.7, y + 12.6, z + 19.6, KEYD); box(x - 1.7, y + 23.4, z + 17, x + 1.7, y + 30.6, z + 19.6, KEYD);
      // the bow: three rings
      ring(v(x, y + 141, z), v(0, 0, 1), 7.6, 2.4, 2.6, 14, KEYG, 0); ring(v(x - 9.6, y + 128.6, z), v(0, 0, 1), 6, 2.2, 2.4, 12, KEYG, 0); ring(v(x + 9.6, y + 128.6, z), v(0, 0, 1), 6, 2.2, 2.4, 12, KEYG, 0); disc(v(x, y + 131, z), v(0, 0, 1), 4.4, 3, 8, KEYD);
   }

   static final Mat[] WEDGE = {WHITEP, DIRT, MOSS, WAVE, REDLAC, PINKP, BASALT, DUNE};
   /** Which gate each of the eight doors leads to, from the south to the east, north and west. */
   static final int[] KIND = {0, 1, 2, 5, 4, 3, 6, 7};
   static final Mat[] POST = {SPRUCE, HULL, STONE, SEA, LACQ, BARK, FORGEI, SUNSTONE};

   void place() {
      // his ground: eight wedges round a heart of gate stone
      for (int x = -29; x < 29; x++) for (int z = -29; z < 29; z++) {
         double r = Math.hypot(x + .5, z + .5); if (r > 28.4) continue;
         double a = Math.toDegrees(Math.atan2(x + .5, z + .5)) + 360; int w = KIND[(int)(a / 45) % 8]; boolean seam = Math.abs(a % 45 - 22.5) > 22.5 - 60 / Math.max(r, 6);
         Mat m = r < 8 ? (r > 6.8 ? SHEETD : (x + z & 1) == 0 ? GSTONE : GSTONED) : r > 27 || seam ? GSTONED : WEDGE[w];
         for (int y = 0; y < 2 + (hash(x, 3, z) > .5 ? 1 : 0); y++) set(x, -1 - y, z, y == 0 ? m : GSTONED);
         double deep = (28.4 - r) * .55 * (.6 + .7 * n2(x, z, 5, 7)); if (r > 24 || hash(x, 1, z) > .2) for (int y = 3; y < deep; y++) set(x, -1 - y, z, y % 5 == 0 ? GSTONE : ROCKM);
      }
      for (int i = 0; i < 8; i++) {
         double a = Math.toRadians(22.5 + 45 * i), x = 26.6 * Math.sin(a), z = 26.6 * Math.cos(a);
         
         frame(x, 0, z, 180 + 22.5 + 45 * i, KIND[i], i == 5 ? 100 : 0);
      }
      behind();
      // the great dark gate over all of it, which has never opened
      blocksAt(0, 34, -150, 0);
      for (int i = 0; i < 40; i++) { double a = Math.PI * 2 * i / 40, b = Math.PI * 2 * (i + 1) / 40; if (i == 9 || i == 10 || i == 27) continue; double o = i % 3 * .8; bar(v((72 + o) * Math.cos(a), (72 + o) * Math.sin(a), 0), v((72 + o) * Math.cos(b), (72 + o) * Math.sin(b), 0), v(0, 0, 1), 12, 9 + i % 2 * 2, i % 2 == 0 ? GSTONED : DEEP); if (i % 5 == 0) box(72 * Math.cos(a) - 3, 72 * Math.sin(a) - 3, 5, 72 * Math.cos(a) + 3, 72 * Math.sin(a) + 3, 8, SHEETD); }
      // gates near and far, like stars
      for (int i = 0; i < 1500; i++) {
         double a = (hash(i, 1, 81) - .5) * 3.0, h = Math.pow(hash(i, 2, 81), 1.3) * 1.15 - .16, d = 330 + 260 * hash(i, 3, 81), x = d * Math.sin(a), z = -d * Math.cos(a), y = d * h, s = .7 + 2.6 * Math.pow(hash(i, 4, 81), 4);
         blocksAt(x, y, z, Math.toDegrees(-a) + 50 * (hash(i, 5, 81) - .5)); Mat m = i % 9 == 0 ? STARW : STARG;
         if (s > 1.3) { ring(v(0, 0, 0), v(0, 0, 1), s * 1.5, s * .3, s * .3, 10, GSTONED, 0); disc(v(0, 0, 0), v(0, 0, 1), s * 1.3, .3, 8, i % 9 == 0 ? STARW : SHEET); }
         else box(-s * .55, -s, -.2, s * .55, s, .2, m);
      }
      heaven = d -> {
         double c = cloud(d, 1.0, 31), low = Math.exp(-Math.pow((d[1] + .02) * 5.2, 2)); double[] a = d[1] < 0 ? mix(rgb(0x4a3a86), rgb(0x0b0818), Math.min(1, -d[1] * 2.2)) : grade(d[1], 0x4a3a86, 0x1d1640, 0x090716, 1.0);
         double k = .55 + .7 * c; return v(a[0] * k + .30 * low, a[1] * k + .20 * low, a[2] * k + .42 * low);
      };
   }

   /** A door's frame of its own gate's stuff, its two leaves, and the light in it when it stands open. */
   void frame(double x, double y, double z, double turn, int kind, double open) {
      blocksAt(x, y, z, turn);
      Mat m = POST[kind];
      for (int s = -1; s <= 1; s += 2) { box(s * 4.7 - .9, 0, -1, s * 4.7 + .9, 10.5, 1, m); box(s * 4.7 - 1.3, 0, -1.4, s * 4.7 + 1.3, 1.4, 1.4, GSTONED); box(s * 4.7 - 1.2, 9.6, -1.3, s * 4.7 + 1.2, 10.8, 1.3, GSTONED); }
      for (int i = 0; i < 9; i++) { double a = Math.PI * i / 9, b = Math.PI * (i + 1) / 9; bar(v(4.7 * Math.cos(a), 10.6 + 4.2 * Math.sin(a), 0), v(4.7 * Math.cos(b), 10.6 + 4.2 * Math.sin(b), 0), v(0, 0, 1), i == 4 ? 2.8 : 2, i == 4 ? 2.4 : 1.7, i % 2 == 0 ? m : GSTONED); }
      if (open > 0) { box(-3.8, .1, -.1, 3.8, 10.6, .1, kind == 3 ? SEAL : SHEET); for (int i = 0; i < 4; i++) { double w = 3.8 * Math.cos(Math.asin((i + .5) / 4)); box(-w, 10.6 + i * .85, -.1, w, 11.45 + i * .85, .1, kind == 3 ? SEAL : SHEET); } }
      for (int s = -1; s <= 1; s += 2) {
         double t = Math.toRadians(turn), o = Math.toRadians(open) * s, hx = s * 3.8, c = Math.cos(t), q = Math.sin(t);
         at(x + hx * c + .3 * q, y, z - hx * q + .3 * c, turn + s * open, 16);
         leaf(-s * 1.9, 12, 0, 3.7, 12, kind);
      }
   }

   /** What stands behind the doors: a piece of the gate each of them led to. */
   void behind() {
      // 2: the hill of kites, 5: the held blossom, 3: the sea, 4: the carousel, 6: the anvil, 1: the field, 0: the lamp
      isle(58, 0, -30, 13, 5, GRASS); isle(24, -2, -62, 14, 9, MOSS); tree(24, -2, -64, 30, 3, true); isle(-26, 2, -64, 13, 3, STONE); isle(-66, 4, -46, 13, 3, STONE); isle(0, 8, -110, 15, 8, DUNE);
      // the lighthouse's head, askew
      blocksAt(-66, 4, -46, 0); lathe(-66, -46, new double[][] {{5, 6}, {4.2, 22}}, 14, .8, WHITEP); lathe(-66, -46, new double[][] {{4.7, 12}, {4.5, 16}}, 14, .9, REDLAC); lathe(-66, -46, new double[][] {{6, 22}, {6, 23}}, 12, .6, IRON); lathe(-66, -46, new double[][] {{3, 23}, {3, 28}}, 8, .3, LAMPW); lathe(-66, -46, new double[][] {{4.4, 28}, {.3, 33}}, 10, .5, REDLAC);
      // the carousel
      lathe(-26, -64, new double[][] {{9, 2}, {9, 3}}, 16, .8, LACQ); lathe(-26, -64, new double[][] {{1.4, 3}, {1.4, 14}}, 8, .5, KEYG); for (int i = 0; i < 16; i++) { double b = Math.PI * i / 8, e = b + Math.PI / 8; bar(v(-26, 19, -64), v(-26 + 10 * Math.cos(b), 13, -64 + 10 * Math.sin(b)), v(-Math.sin(b), 0, Math.cos(b)), 4, .4, i % 2 == 0 ? REDLAC : WHITEP); if (i % 2 == 0) { double px = -26 + 7 * Math.cos(b), pz = -64 + 7 * Math.sin(b); limb(v(px, 3, pz), v(px, 14, pz), .3, KEYG); limb(v(px + 1, 6 + i % 4, pz), v(px - 1, 6 + i % 4, pz), 1.1, WHITEP); limb(v(px + 1, 6 + i % 4, pz), v(px + 1.8, 8 + i % 4, pz), .7, WHITEP); } }
      // kites
      for (int i = 0; i < 6; i++) { double x = 50 + i * 4, y = 14 + 5 * hash(i, 4, 4), z = -30 - 6 * hash(i, 5, 4); blocksAt(x, y, z, 30 * hash(i, 1, 2)); bar(v(0, 3, 0), v(0, -3, .6), v(1, 0, 0), 3.4, .2, i % 2 == 0 ? KITER : KITEY); tube(v(0, -3, .6), v(4, -12, 6), 1.5, .16, WHITEP); }
      // swords on their dune
      for (int i = 0; i < 60; i++) { double a = hash(i, 1, 19) * 6.28, r = 13 * Math.sqrt(hash(i, 2, 19)), x = r * Math.cos(a), z = -110 + r * Math.sin(a), h = 2 + 3 * hash(i, 3, 19) + (i == 0 ? 16 : i == 1 ? 11 : 0), w = h * .09; blocksAt(x, 8, z, 360 * hash(i, 4, 19)); box(-w, 0, -w * .3, w, h, w * .3, SWORDM); box(-w * 3, h, -w * .7, w * 3, h + w * 1.4, w * .7, KEYD); box(-w * .6, h, -w * .6, w * .6, h * 1.3, w * .6, INK); }
      // the hammer that comes from above
      blocksAt(-38, 36, -36, 34); box(-13, 0, -8, 13, 15, 8, FORGEI); box(-14, 2, -9, -9, 13, 9, IRON); box(9, 2, -9, 14, 13, 9, IRON); limb(v(0, 15, 0), v(4, 70, -8), 5, HULL); box(-13.2, -.6, -7, 13.2, .4, 7, MOLTEN);
      // the sea, coming through its door
      double a = Math.toRadians(22.5 + 45 * 5);
      for (int i = 0; i < 90; i++) { double t = i / 90.0, s = (hash(i, 1, 33) - .5) * 2, r = 25.5 - 13 * t, w = 3.4 + 5 * t, h = (1 - t * t) * 6 + 2.4 * Math.sin(t * 9), x = r * Math.sin(a) + s * w * Math.cos(a), z = r * Math.cos(a) - s * w * Math.sin(a); blocksAt(x, 0, z, Math.toDegrees(a)); shard(v(0, 0, 0), v((hash(i, 2, 33) - .5) * 2, Math.max(.6, h * (.5 + .5 * hash(i, 3, 33))), -2.4), 1.8 + 1.4 * hash(i, 4, 33), i % 4 == 0 ? FOAM : i % 2 == 0 ? WAVE : SEAL); }
   }

   public static void main(String[] args) throws Exception {
      GateConceptS8 c = new GateConceptS8();
      boolean near = args.length > 3;
      c.place(); c.at(2, 0, -1, -14, 1.02); c.ostiary(); c.hunterAt(-1.2, 0, 11.5, 196);
      c.sun(-160, 150, 120, 0xc8b8ff, 1.0); c.light(1.5, 9, 5, 0xa888ff, 80, 1); c.light(0, 1.5, 0, 0x9070ff, 70, 5);
      double a = Math.toRadians(247.5); c.light(20 * Math.sin(a), 6, 20 * Math.cos(a), 0x48e0d4, 420, 3); a = Math.toRadians(247.5); c.light(21 * Math.sin(a), 7, 21 * Math.cos(a), 0xffb0c8, 260, 3);
      c.light(-66, 28, -40, 0xffc870, 900, 4); c.light(-34, 33, -30, 0xff7a28, 1200, 6); c.light(-10, 12, 26, 0xffd8a0, 210, 6);
      c.eye = v(-7.6, 3.2, 19.5); c.look = v(-.6, 7.4, -3); c.fov = 71; c.ambient = v(.16, .14, .25); c.fog = v(.20, .15, .36); c.fogDepth = 520; c.exposure = 1.12; c.gloss = .14;
      if (near) { c.eye = v(-3, 7, 18); c.look = v(2, 5.4, 0); c.fov = 52; }
      double s = Double.parseDouble(args[1]);
      c.render(new File(args[0], near ? "s8-ostiary.png" : "s8-where-gates-go.png"), (int)(1600 * s), (int)(1000 * s), Integer.parseInt(args[2]));
   }
}
