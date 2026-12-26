import java.io.File;

/**
 * Concept picture of gate c7, The Giant's Table (docs/gates/c7-giants-table.md), with the tools of GateConcept.
 * javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptC7.java
 * java -cp <tmp> GateConceptC7 docs/shots/gates/worlds <scale> <samples>
 */
public class GateConceptC7 extends GateConcept {
   static final Mat
      LINENW = mat(CLOTH, 0, .04, 0xe6e0d6, 0xdcd5ca, 0xefe9e0), LINENS = mat(CLOTH, 0, .04, 0xcfc8bf, 0xc5beb5, 0xd8d1c8), STITCH = mat(CLOTH, 0, .05, 0xa8242c, 0x941d26, 0xb93038),
      IVORY = mat(CLOTH, .02, .3, 0xe8d8b0, 0xdfcda2, 0xf0e2be), IVORYL = mat(GLOW, .75, 0, 0xffc878, 0xffd48c), FLAMEO = mat(GLOW, 5, 0, 0xffa838), FLAMEI = mat(GLOW, 9, 0, 0xffe8a8), FLAMEB = mat(GLOW, 2, 0, 0x5a7cff),
      SILVER = mat(TILE, 0, 1, 0xb4bac2, 0xaeb4bc, 0xbac0c8), SILVERD = mat(METAL, 0, .8, 0x8e949a, 0x80868c, 0x9ca2a8),
      SPONGEC = mat(ROCK, 0, .03, 0xe0b868, 0xd2a858, 0xeac67c), ICING = mat(CLOTH, .02, .2, 0xf6e8e6, 0xeeddda, 0xfdf2f0), JAM = mat(ROCK, .03, .6, 0xa01c30, 0x8c1628, 0xb4263c), BERRY = mat(ROCK, .02, .5, 0xc8202c, 0xb01824, 0xdc3038), LEAFG = mat(ROCK, 0, .05, 0x4f8c3a, 0x447a32, 0x5c9c46),
      JELLYG = mat(CRYSTAL, .34, 1, 0x64c848, 0x54b83c, 0x7ad85c), JELLYL = mat(CRYSTAL, .55, 1, 0x9cec78, 0x8ce068), PORCW = mat(CLOTH, .02, .8, 0xf2efe8, 0xe9e5dd), PORCB = mat(CLOTH, 0, .7, 0x3a5a9c, 0x31508e, 0x466aae),
      CHAIRW = mat(PLANK, 0, .3, 0x3a2218, 0x301b13, 0x46291d), VELVET = mat(CLOTH, 0, .06, 0x5a1a2a, 0x4e1524, 0x661f31), DUSK = mat(GLOW, .55, 0, 0x4a78c8, 0x4270be, 0x5482d0), WALLP = mat(BRICK, 0, .02, 0x33363c, 0x2d3036, 0x393c43),
      BREADI = mat(ROCK, 0, .02, 0xe4d2a0, 0xdac694, 0xecdcae), CRUST = mat(ROCK, 0, .08, 0x9a6430, 0x8a5828, 0xaa703a), SUGAR = mat(ROCK, .03, .5, 0xf4f4f6, 0xe8e8ec), GRAPE = mat(ROCK, .02, .6, 0x5a2a6e, 0x4e2460, 0x68347e), WINER = mat(CRYSTAL, .12, 1, 0x7a1022, 0x6a0c1c, 0x8c182c), GLASSC = mat(CRYSTAL, .06, 1, 0x9ab4c0, 0x8aa6b4, 0xaac4ce), BOTTLE = mat(METAL, 0, .8, 0x1e4430, 0x193a28, 0x255038),
      FUR = mat(CLOTH, 0, .04, 0x5c4c40, 0x4e4036, 0x6a584a), FURD = mat(CLOTH, 0, .03, 0x3c312a, 0x332923, 0x483b32), BELLY = mat(CLOTH, 0, .04, 0xb09a80, 0xa28c72, 0xbea88e), PINK = mat(CLOTH, 0, .2, 0xc88478, 0xb8766a, 0xd49488), PINKD = mat(CLOTH, 0, .15, 0x9c5c56, 0x8c504b, 0xac6a62), TOOTH = mat(CLOTH, 0, .3, 0xe0b050, 0xd2a044), EYER = mat(GLOW, 5, 0, 0xff5a30), GEMB = mat(CRYSTAL, .8, 1, 0xd8f0ff, 0xb8e0ff, 0xf0faff),
      CHECKW = mat(CLOTH, 0, .04, 0xe0d8cc, 0xd4ccc0), CHECKR = mat(CLOTH, 0, .04, 0xb02c30, 0x9c2428), CHECKP = mat(CLOTH, 0, .04, 0xc87c78, 0xba706c);

   /** A round body of blocks: only the skin of it is kept by placeBlocks. */
   void round(double cx, double cy, double cz, double rx, double ry, double rz, Mat m) {
      for (int x = (int) Math.floor(cx - rx); x <= cx + rx; x++) for (int y = (int) Math.floor(cy - ry); y <= cy + ry; y++) for (int z = (int) Math.floor(cz - rz); z <= cz + rz; z++) {
         double a = (x + .5 - cx) / rx, b = (y + .5 - cy) / ry, c = (z + .5 - cz) / rz;
         if (a * a + b * b + c * c <= 1) set(x, y, z, m);
      }
   }

   void drum(double cx, double cz, double r, int y0, int y1, Mat m) {
      for (int x = (int) (cx - r - 1); x <= cx + r; x++) for (int z = (int) (cz - r - 1); z <= cz + r; z++) if (Math.hypot(x + .5 - cx, z + .5 - cz) <= r) for (int y = y0; y <= y1; y++) set(x, y, z, m);
   }

   static final String[] MOTIF = {
      "....R.....R....", "...RRR...RRR...", "..RRRRR.RRRRR..", "..RRRRRRRRRRR..", "...RRRRRRRRR...", "....RRRRRRR....", "R....RRRRR....R", ".R....RRR....R.", "..R....R....R..", "R..R...R...R..R", ".RR.R..R..R.RR.", "....RR.R.RR....", "......RRR......", ".......R......."};

   void table() {
      for (int x = -62; x <= 62; x++) for (int z = -58; z <= 30; z++) {
         Mat m = LINENW;
         if ((Math.floorDiv(x, 2) + Math.floorDiv(z, 2) & 7) == 0 && hash(x / 2, 3, z / 2) > .3) m = LINENS;
         // an embroidered band: stitches as large as a hunter's foot
         int b = z + 29, col = Math.floorMod(x + 7, 19);
         if (b == -2 || b == 15) m = (x & 1) == 0 ? STITCH : LINENW;
         else if (b >= 0 && b < 14 && col < 15 && MOTIF[b].charAt(col) == 'R') m = STITCH;
         set(x, -1, z, m);
      }
   }

   void place() {
      table();
      // the dish: silver, with a beaded rim
      for (int x = -23; x <= 23; x++) for (int z = -30; z <= 16; z++) {
         double d = Math.hypot(x + .5, z - 2.5);
         if (d < 17.4) set(x, -1, z, d > 16.2 ? SILVERD : d > 13.4 ? SILVER : d > 12.6 ? SILVERD : d > 6 && d < 6.9 ? SILVERD : SILVER);
      }
      blocksAt(0, 0, 3, 0);
      for (int i = 0; i < 54; i++) { double a = Math.PI * 2 * i / 54; box(Math.cos(a) * 16.9 - .5, 0, Math.sin(a) * 16.9 - .5, Math.cos(a) * 16.9 + .5, .55, Math.sin(a) * 16.9 + .5, SILVERD); }
      blocksAt(0, 0, 0, 0);
      // the candle: a tower of tallow in a brass dish
      double cx = -9, cz = -42;
      drum(cx, cz, 11.5, 0, 0, GOLD); drum(cx, cz, 9.6, 1, 1, OLDBRASS); drum(cx, cz, 7.6, 2, 4, GOLD);
      for (int y = 5; y < 43; y++) { double r = 5.6 + .4 * Math.sin(y * .3); for (int x = -18; x <= 0; x++) for (int z = -50; z <= -34; z++) { double d = Math.hypot(x + .5 - cx, z + .5 - cz); if (d <= r && !(y > 40 && d < 3.4)) set(x, y, z, y > 36 ? IVORYL : IVORY); } }
      for (int i = 0; i < 26; i++) {
         double a = Math.PI * 2 * hash(i, 1, 5), r = 6.1, top = 42 - 5 * hash(i, 2, 5), len = 6 + 30 * hash(i, 3, 5) * hash(i, 4, 5);
         double[] p = v(cx + Math.cos(a) * r, top, cz + Math.sin(a) * r), q = v(cx + Math.cos(a) * (r + .25), top - len, cz + Math.sin(a) * (r + .25));
         bar(p, q, v(-Math.sin(a), 0, Math.cos(a)), 1.5, 1, top - len > 33 ? IVORYL : IVORY); box(q[0] - 1, q[1] - .8, q[2] - 1, q[0] + 1, q[1] + 1.2, q[2] + 1, IVORY);
      }
      limb(v(cx, 40, cz), v(cx + .5, 45.5, cz), .9, INK);
      double[][] fl = {{1.7, 44}, {2.7, 46.4}, {2.9, 48.4}, {2.2, 51}, {1.2, 54}, {.3, 57.5}};
      for (int i = 0; i + 1 < fl.length; i++) for (int k = 0; k < 8; k++) { double a = Math.PI * k / 4, c = Math.cos(a), s = Math.sin(a), w = i * .22; bar(v(cx + w + c * fl[i][0], fl[i][1], cz + s * fl[i][0]), v(cx + w + .22 + c * fl[i + 1][0], fl[i + 1][1], cz + s * fl[i + 1][0]), v(-s, 0, c), fl[i][0] * .9, .3, i == 0 ? FLAMEB : i < 3 ? FLAMEI : FLAMEO); }
      light(cx + 1, 50, cz, 0xffc070, 7600, 3); light(cx + 1, 47, cz + 9, 0xffb860, 1500, 3);
      // the cake: a hill with a slice gone
      double kx = -36, kz = -9;
      for (int x = -52; x <= -20; x++) for (int z = -25; z <= 7; z++) {
         double dx = x + .5 - kx, dz = z + .5 - kz, d = Math.hypot(dx, dz), a = Math.toDegrees(Math.atan2(dz, dx));
         if (d > 15) continue;
         int cut = a > 8 && a < 48 ? (int) Math.max(0, 11 - Math.floor((d - 1) * .8)) : 99;
         for (int y = 0; y < 13; y++) { if (y >= cut) break; Mat m = y == 4 || y == 8 ? (y == 4 ? JAM : ICING) : SPONGEC; if (d > 14 || y >= 11) m = ICING; if (y >= 11 && d > 13 && hash(x, 2, z) > .5) m = ICING; set(x, y, z, m); }
      }
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 30; i++) { double a = Math.PI * 2 * i / 30; if (Math.toDegrees(a) > 5 && Math.toDegrees(a) < 52) continue; double x = kx + Math.cos(a) * 13.6, z = kz + Math.sin(a) * 13.6; for (int k = 0; k < 3; k++) box(x - 1.3 + k * .4, 13 + k * .8, z - 1.3 + k * .4, x + 1.3 - k * .4, 13.8 + k * .8, z + 1.3 - k * .4, ICING); double l = 1 + 4 * hash(i, 1, 3); box(kx + Math.cos(a) * 15 - .8, 13 - l, kz + Math.sin(a) * 15 - .8, kx + Math.cos(a) * 15 + .8, 13, kz + Math.sin(a) * 15 + .8, ICING); if (i % 5 == 2) { round(x, 17, z, 2, 2.2, 2, BERRY); } }
      for (int i = 0; i < 6; i++) { double a = .9 + Math.PI * 2 * i / 6, x = kx + Math.cos(a) * 8, z = kz + Math.sin(a) * 8; for (int k = 0; k < 9; k++) { bar(v(x - .55, 13 + k, z), v(x + .55, 14 + k, z), v(0, 0, 1), 1.1, 1.1, (k & 1) == 0 ? ICING : BERRY); } box(x - .1, 22.4, z - .1, x + .1, 23, z + .1, INK); box(x - .3, 23, z - .3, x + .3, 24.4, z + .3, FLAMEO); box(x - .15, 24.4, z - .15, x + .15, 25, z + .15, FLAMEI); instance(0xffb050, 60, x, 24, z + 1); }
      // the spoon: a bridge from the cake
      double[] sa = v(-30, 13.8, -13), sb = v(-17.6, .9, 1.4), across = norm(v(.76, 0, -.65)), sd = norm(v(.65, 0, .76));
      bar(sa, sb, across, 1.7, .6, STEEL); bar(mix(sa, sb, .02), mix(sa, sb, .36), across, 2.9, .5, STEEL); bar(mix(sa, sb, .05), mix(sa, sb, .32), across, 1.2, .9, SILVERD);
      for (int i = 0; i < 9; i++) { double q = (i - 4) / 4.6, w = 4.3 * Math.sqrt(1 - q * q); double[] m = v(sb[0] + sd[0] * (5.2 + q * 6), .32 + .5 * q * q, sb[2] + sd[2] * (5.2 + q * 6)); bar(v(m[0] - across[0] * w, m[1], m[2] - across[2] * w), v(m[0] + across[0] * w, m[1], m[2] + across[2] * w), v(sd[0], 0, sd[2]), 1.5, .3, SILVER); }
      double[] last = null; for (int i = 0; i <= 24; i++) { double a = Math.PI * 2 * i / 24, c = 4.5 * Math.cos(a), s = 6 * Math.sin(a) + 5.2; double[] p = v(sb[0] + across[0] * c + sd[0] * s, 1.1, sb[2] + across[2] * c + sd[2] * s); if (last != null) limb(last, p, .6, STEEL); last = p; }
      // jelly, turned out of its mould
      double jx = 24, jz = -20;
      drum(jx, jz, 12, 0, 0, PORCW); drum(jx, jz, 10.6, 1, 1, PORCW);
      for (int x = 10; x < 38; x++) for (int z = -34; z < -6; z++) { double dx = x + .5 - jx, dz = z + .5 - jz, d = Math.hypot(dx, dz), a = Math.atan2(dz, dx); for (int y = 1; y < 13; y++) { double r = (y < 5 ? 9.2 : y < 9 ? 7.4 : 5) + .9 * Math.cos(a * 10) - (y % 4) * .22; if (d <= r) set(x, y, z, y == 4 || y == 8 || y == 12 ? JELLYL : JELLYG); } }
      light(jx - 3, 8, jz + 13, 0x90ff60, 60, 1);
      // a glass of wine and a dark bottle
      double gx = 46, gz = -36;
      drum(gx, gz, 7, 0, 0, GLASSC); drum(gx, gz, 1.4, 1, 13, GLASSC);
      for (int y = 14; y < 38; y++) { double r = y < 20 ? 3 + (y - 14) * 1.15 : 9.6 - (y - 20) * .1; for (int x = 34; x < 58; x++) for (int z = -48; z < -24; z++) { double d = Math.hypot(x + .5 - gx, z + .5 - gz); if (d <= r && (d > r - 1.2 || y < 28)) set(x, y, z, y < 28 ? WINER : GLASSC); } }
      drum(40, -62, 9, 0, 34, BOTTLE); for (int y = 35; y < 42; y++) drum(40, -62, 9 - (y - 34) * .85, y, y, BOTTLE); drum(40, -62, 3.2, 42, 58, BOTTLE);
      for (int x = 32; x < 48; x++) for (int y = 8; y < 26; y++) { double q = 40 - (x + .5); int z = (int) Math.floor(-62 + Math.sqrt(81 - Math.min(80, q * q))); set(x, y, z, y == 10 || y == 23 ? GOLD : IVORY); }
      // bread
      for (int x = -66; x <= -44; x++) for (int z = -52; z <= -28; z++) for (int y = 0; y < 17; y++) { double a = (z + 40) / 12.0, b = (y - 5) / 11.0, r = Math.pow(Math.abs(a), 3) + Math.pow(Math.abs(b), 3); if (r <= 1) set(x, y, z, r > .74 || x < -64 ? CRUST : BREADI); }
      // grapes, sugar, crumbs, a fork and a knife beside the dish
      double[][] g = {{33, 3}, {38, 1}, {35, -2.6}, {42, 4}, {40, -3.6}, {37, 6.4}}; for (double[] q : g) round(q[0], 2.6, q[1], 2.8, 2.8, 2.8, GRAPE); round(37, 7, 1.6, 2.7, 2.7, 2.7, GRAPE); blocksAt(0, 0, 0, 0); limb(v(37, 9.6, 1.6), v(40, 14, -2), .7, LEAFG);
      int[][] su = {{14, 12, 3}, {17, 11, 3}, {-20, -24, 3}, {15, 15, 2}}; for (int[] q : su) for (int x = 0; x < q[2]; x++) for (int y = 0; y < q[2]; y++) for (int z = 0; z < q[2]; z++) set(q[0] + x, y, q[1] - 3 + z, SUGAR);
      set(15, 3, 9, SUGAR); set(16, 3, 9, SUGAR); set(15, 3, 10, SUGAR);
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 90; i++) { double x = (hash(i, 1, 9) - .5) * 84, z = 16 - 50 * hash(i, 2, 9), s = .15 + .5 * hash(i, 3, 9); at(x, 0, z, 90 * hash(i, 4, 9), 16); box(-s, 0, -s, s, s * 1.4, s * .8, hash(i, 5, 9) > .5 ? CRUST : BREADI); }
      // the great chair, and nobody in it
      blocksAt(0, 0, -78, 0);
      for (int s = -1; s <= 1; s += 2) { box(s * 30 - 3.4, -30, -4, s * 30 + 3.4, 76, 4, CHAIRW); lathe(s * 30, -78, new double[][] {{3.4, 76}, {5, 79}, {5.4, 82}, {4, 86}, {1.4, 89}, {.4, 94}}, 8, 1.4, CHAIRW); blocksAt(0, 0, -78, 0); }
      for (int i = 0; i < 24; i++) { double t = (i + .5) / 12 - 1, h = 70 + 15 * Math.sqrt(1 - t * t); box(t * 27 - 1.2, h - 7, -2, t * 27 + 1.2, h, 3, CHAIRW); box(t * 27 - 1.2, 8, -1, t * 27 + 1.2, h - 6.5, 0, VELVET); }
      for (int i = 0; i < 5; i++) for (int k = 0; k < 7; k++) { double x = -20 + i * 10 + (k & 1) * 5; if (x < 24) disc(v(x, 14 + k * 9, .4), v(0, 0, 1), .9, .9, 4, GOLD); }
      // the window: the only other light there is
      blocksAt(-86, 30, -98, 26);
      box(-24, -24, -1, 24, 58, 0, DUSK); for (int i = -3; i <= 3; i++) box(i * 8 - .8, -24, 0, i * 8 + .8, 58, 2, CHAIRW); for (int k = 0; k < 7; k++) box(-24, -24 + k * 13.4, 0, 24, -22.6 + k * 13.4, 2, CHAIRW); box(-28, -28, -1, 28, -23, 6, CHAIRW); box(-28, 56, -1, 28, 62, 4, CHAIRW);
      for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 6; i++) bar(v(s * (20 + i * 2.6), 60, 5 + (i & 1) * 2), v(s * (25 + i * 1.8), -30, 6 + (i & 1) * 2), v(1, 0, 0), 3.2, 1.4, VELVET);
      blocksAt(0, 0, 0, 0);
      // far off in the dark, a dresser with its plates
      blocksAt(104, 0, -92, -38);
      for (int k = 0; k < 4; k++) { box(-34, -8 + k * 26, -2, 34, -5 + k * 26, 6, CHAIRW); for (int i = 0; i < 4; i++) if (hash(i, k, 6) > .2) { disc(v(-24 + i * 16, 5 + k * 26, 1), v(0, .15, 1), 7.4, 1, 9, PORCW); ring(v(-24 + i * 16, 5 + k * 26, 1.8), v(0, .15, 1), 5.4, .7, .6, 16, PORCB, 0); } }
      for (int s = -1; s <= 1; s += 2) box(s * 34 - 2, -40, -3, s * 34 + 2, 84, 6, CHAIRW); box(-34, -40, -4, 34, 84, -3, CHAIRW);
      heaven = d -> { double g0 = Math.max(0, 1 - Math.hypot(d[0] + .1, d[1] - .5) * 1.3); return v(.012 + .05 * g0, .012 + .026 * g0, .018 + .01 * g0); };
   }

   /** Crumb. The same boxes are in GateC7Bodies.crumb: feet at 0, face to +z, 52 high to the brow. */
   void crumb() {
      // haunches and feet
      for (int s = -1; s <= 1; s += 2) {
         limb(v(s * 7, 17, -4), v(s * 10.5, 9, 3), 10, FUR); limb(v(s * 7.4, 18, -6), v(s * 10, 12, -2), 11.4, FURD); limb(v(s * 10.5, 9, 3), v(s * 10, 2.6, -3.6), 5, FURD); box(s * 10 - 2.6, 0, -5, s * 10 + 2.6, 2.6, 9, PINKD);
         for (int i = -1; i <= 1; i++) { limb(v(s * 10 + i * 1.8, 1.4, 8), v(s * 10 + i * 2.6, .9, 13), 1.4, PINK); shard(v(s * 10 + i * 2.6, .9, 12.6), v(s * 10 + i * 2.9, .4, 15.4), .8, BONEW); }
      }
      // the body, pear-shaped and hunched
      box(-10.5, 10, -9.5, 10.5, 24, 7.5, FUR); box(-8.6, 13, 6, 8.6, 24, 9.4, BELLY); box(-7, 14.6, 9, 7, 22.6, 10.8, BELLY); box(-6.4, 11.4, 6, 6.4, 13.4, 8.8, BELLY); for (int i = 0; i < 6; i++) bar(v(-6 + i * 2.4, 26, 8.2), v(-6.6 + i * 2.6, 21.6 - hash(i, 7, 7), 10.8), v(1, 0, 0), 2, .8, i % 2 == 0 ? BELLY : FUR); for (int s = -1; s <= 1; s += 2) bar(v(s * 9.6, 26, 5), v(s * 9.8, 12, 6.6), v(1, 0, 0), 2.6, 4, FUR); box(-9.4, 23, -10.5, 9.4, 34, 6.4, FUR); box(-7, 24, 5.4, 7, 34, 8.6, BELLY); box(-8.4, 33, -10, 8.4, 42, 5, FURD); box(-5, 33, 4, 5, 41, 7, BELLY); box(-7, 8, -8, 7, 11, 6, FURD);
      for (int r = 0; r < 6; r++) for (int i = 0; i < 7; i++) { double x = -9 + i * 3 + (r & 1) * 1.4, y = 38 - r * 5; bar(v(x, y + 3, -9.6 - Math.min(r, 3) * .5), v(x * 1.08, y - 3.4 - 2 * hash(i, r, 1), -12 - 1.6 * hash(i, r, 2)), v(1, 0, 0), 3.2, 1.2, (i + r) % 3 == 0 ? FUR : FURD); }
      for (int s = -1; s <= 1; s += 2) for (int r = 0; r < 4; r++) for (int i = 0; i < 4; i++) bar(v(s * 10.2, 31 - r * 5, -7 + i * 4), v(s * (11.8 + hash(i, r, 5)), 25 - r * 5 - 2 * hash(i, r, 4), -7.6 + i * 4), v(0, 0, 1), 3.4, 1, (i + r) % 2 == 0 ? FURD : FUR);
      // a napkin for a mantle, knotted at the throat
      for (int k = 0; k < 7; k++) for (int j = 0; j < 8; j++) { double x = (k - 3) * 3.7, w = 1 + j * .11, y = 43 - j * 4.8 + (k == 3 ? 0 : -.6 * Math.abs(k - 3)), z = -10.4 - j * 1.5 - (k & 1) * .8; if (j == 7 && hash(k, 3, 3) > .5) continue; Mat m = (k & 1) == 0 && (j & 1) == 0 ? CHECKR : (k & 1) == 1 && (j & 1) == 1 ? CHECKW : CHECKP; bar(v(x * w, y, z), v(x * (w + .11), y - 5, z - 1.6), v(1, 0, 0), 4.1, .8, m); }
      for (int s = -1; s <= 1; s += 2) for (int j = 0; j < 5; j++) { double t0 = j / 5.0, t1 = (j + 1.1) / 5.0; double[] a = v(s * 11.4, 44, -8), b = v(s * 1.6, 37, 8); for (int q = 0; q < 2; q++) bar(v(a[0] + (b[0] - a[0]) * t0, a[1] - 7 * t0 - q * 3, a[2] + 16 * t0 + 2.4 * Math.sin(t0 * 3)), v(a[0] + (b[0] - a[0]) * t1, a[1] - 7 * t1 - q * 3, a[2] + 16 * t1 + 2.4 * Math.sin(Math.min(1, t1) * 3)), v(0, 1, 0), 3.4, 1.2, (j + q & 1) == 0 ? CHECKR : CHECKW); }
      box(-2.2, 33, 8, 2.2, 37.4, 11.4, CHECKR); bar(v(-1, 34, 10.6), v(-4.4, 25.6, 11.6), v(1, 0, 0), 3.4, .8, CHECKW); bar(v(1, 34, 10.8), v(3.4, 27, 12), v(1, 0, 0), 3.2, .8, CHECKP);
      // the head: long, low, all nose
      box(-6, 40, -4, 6, 52, 8, FUR); box(-6.8, 41, 0, 6.8, 48, 7, FURD); bar(v(0, 47.4, 7), v(0, 43.6, 17), v(1, 0, 0), 8.4, 7.4, FUR); bar(v(0, 46, 16), v(0, 43.4, 21), v(1, 0, 0), 5.6, 5, FUR); bar(v(0, 49.4, 6), v(0, 46.6, 18), v(1, 0, 0), 4.4, 2, FURD); box(-1.7, 42.6, 20.4, 1.7, 45.4, 22.6, PINK);
      bar(v(0, 41.4, 8), v(0, 39.4, 17), v(1, 0, 0), 5, 2.2, BELLY); for (int s = -1; s <= 1; s += 2) box(s * .85 - .75, 37.4, 18.6, s * .85 + .75, 42.4, 19.8, TOOTH);
      for (int s = -1; s <= 1; s += 2) {
         box(s * 4.6 - 1.1, 47.6, 8.4, s * 4.6 + 1.1, 49.8, 10, FURD); box(s * 4.7 - .7, 48, 9.6, s * 4.7 + .7, 49.4, 10.6, EYER);
         disc(v(s * 9, 54.4, .6), v(s * .25, .1, 1), 5.8, 1.2, 7, FURD); disc(v(s * 9, 54.2, 1.3), v(s * .25, .1, 1), 4.3, 1, 7, PINKD); limb(v(s * 5, 50, 1), v(s * 7, 52.4, .8), 3.4, FUR);
         for (int i = 0; i < 4; i++) limb(v(s * 2.4, 43.6 + i * .5, 18.4), v(s * (12 + i), 40.6 + i * 3.2, 17 - i), .3, BONEW);
         for (int i = 0; i < 3; i++) bar(v(s * 5.6, 46 - i * 2, 4 - i * 2), v(s * 8.4, 42 - i * 2.4, 2 - i * 2), v(0, 0, 1), 3, 1, FUR);
      }
      // the crown: somebody's ring
      double[] c = v(0, 53.4, 2), n = norm(v(.12, 1, .16));
      ring(c, n, 5.6, 1.1, 2.6, 16, GOLDM, 0); ring(v(c[0], c[1] + 1.4, c[2] + .2), n, 5.8, .8, .7, 16, GOLD, 0); ring(v(c[0], c[1] - 1.2, c[2] - .2), n, 5.8, .8, .7, 16, GOLD, 0);
      box(-2.4, 52.4, 7.4, 2.4, 56.6, 9, GOLD); for (int i = 0; i < 4; i++) limb(v(i < 2 ? -2.3 : 2.3, i % 2 == 0 ? 52.6 : 57, 8.6), v(i < 2 ? -1.9 : 1.9, i % 2 == 0 ? 53 : 56.6, 10.6), .8, GOLDM); at2(v(0, 54.8, 9.4));
      // arms, a button for a medal, and a fork
      disc(v(-5.6, 30.6, 9), v(0, 0, 1), 2.6, .8, 6, PORCB); for (int i = 0; i < 4; i++) box(-6.2 + (i & 1) * 1.1, 30 + (i >> 1) * 1.1, 9.2, -5.9 + (i & 1) * 1.1, 30.4 + (i >> 1) * 1.1, 9.6, INK);
      for (int s = -1; s <= 1; s += 2) {
         double[] sh = v(s * 9.4, 38, 0), el = s > 0 ? v(15, 28, 4) : v(-15, 28.6, 2), wr = s > 0 ? v(16.6, 33, 12.6) : v(-13, 25, 12);
         limb(sh, el, 6.4, FUR); limb(el, wr, 4.4, FURD); limb(mix(el, wr, .8), wr, 3.2, PINKD);
         for (int i = 0; i < 4; i++) { double[] a = v(wr[0] + (i - 1.5) * .9 * (s > 0 ? .4 : 1), wr[1] + (s > 0 ? (i - 1.5) * 1.1 : -.8), wr[2] + 1), b = s > 0 ? v(19.2, wr[1] + (i - 1.5) * 1.2, 14.6) : v(wr[0] + (i - 1.5) * 1.8, wr[1] - 3, wr[2] + 3.6); limb(wr, a, 1.6, PINK); limb(a, b, 1.2, PINK); shard(b, v(b[0] - (s > 0 ? 2 : 0), b[1] - (s > 0 ? 0 : 2.2), b[2] + 1), .7, BONEW); }
      }
      limb(v(18.4, 2, 9.6), v(18.4, 44, 16.4), 1.9, SILVER); limb(v(18.4, 1, 9.4), v(18.4, 9, 10.8), 3.2, SILVERD); bar(v(18.4, 43, 16.2), v(18.4, 53, 17.8), v(1, 0, 0), 7, 1.4, SILVER); box(14.4, 51, 17, 22.4, 54, 18.8, SILVERD); for (int i = 0; i < 4; i++) { double x = 14.9 + i * 2.33; bar(v(x, 53, 18), v(x, 67, 20.6), v(1, 0, 0), 1.25, 1.2, SILVER); shard(v(x, 66.6, 20.4), v(x, 71, 20.4), 1.3, SILVER); }
      // his tail, and the knot of his court
      double[][] t = {v(0, 11, -9), v(3, 7, -15), v(9, 3.6, -19), v(16, 2.2, -19), v(22, 2, -14), v(26, 2.4, -7)};
      for (int i = 0; i + 1 < t.length; i++) limb(t[i], t[i + 1], 3.8 - i * .42, i % 2 == 0 ? PINK : PINKD);
      knot(27, 2.6, -4);
   }

   void at2(double[] p) {
      bar(v(p[0], p[1] - 2.2, p[2] + .6), v(p[0], p[1] + 2.2, p[2] + .6), v(1, 0, 0), 4.2, 2, GEMB); bar(v(p[0], p[1] - 1.5, p[2] + 1.6), v(p[0], p[1] + 1.5, p[2] + 1.6), v(1, 0, 0), 2.8, 1.4, GEMB);
   }

   void knot(double x, double y, double z) {
      for (int i = 0; i < 9; i++) { double a = i * 2.4, b = a + 1.9; limb(v(x + Math.cos(a) * 2.4, y + (i % 3 - 1) * 1.2, z + Math.sin(a) * 2.4), v(x + Math.cos(b) * 2.4, y + ((i + 1) % 3 - 1) * 1.2, z + Math.sin(b) * 2.4), 1.3, i % 2 == 0 ? PINK : PINKD); }
      double ux = ox, uy = oy, uz = oz, ut = turn, uu = unit;
      for (int i = 0; i < 5; i++) {
         double a = -.9 + i * 1.02, r = 11 + 2 * hash(i, 1, 7);
         double[] p = v(x + Math.cos(a) * r, 0, z + Math.sin(a) * r);
         limb(v(x + Math.cos(a) * 2.4, y, z + Math.sin(a) * 2.4), v(x + Math.cos(a) * (r - 4), 1.6, z + Math.sin(a) * (r - 4)), .9, PINK);
         double[] w = w(p); double q = Math.toDegrees(ut) + 90 - Math.toDegrees(a);
         ox = w[0]; oy = w[1]; oz = w[2]; turn = Math.toRadians(q);
         box(-2.4, .8, -4, 2.4, 5.4, 3, i % 2 == 0 ? FURD : FUR); box(-1.9, 1, 2.6, 1.9, 4.6, 5.6, FUR); bar(v(0, 2.8, 5), v(0, 2.2, 8), v(1, 0, 0), 2, 1.8, FUR); box(-.4, 2, 7.8, .4, 2.8, 8.5, PINK);
         for (int s = -1; s <= 1; s += 2) { box(s * 1.4 - .4, 3.4, 5.4, s * 1.4 + .4, 4.1, 5.9, EYER); disc(v(s * 2, 5.4, 3), v(0, .2, 1), 1.4, .5, 4, PINKD); limb(v(s * 2, 1.4, 1), v(s * 3, 0, 2.6), .9, PINK); limb(v(s * 2, 1.4, -3), v(s * 3.2, 0, -2), 1.1, PINK); }
         ox = ux; oy = uy; oz = uz; turn = ut; unit = uu;
      }
   }

   public static void main(String[] args) throws Exception {
      GateConceptC7 c = new GateConceptC7();
      c.place(); c.at(5.4, 0, 1.6, -24, 2.35); c.crumb(); c.hunterAt(-3.4, 0, 9.6, 16);
      c.light(-10, 12, 16, 0xffd8a8, 110, 2); c.light(-60, 44, -50, 0x6090ff, 9000, 12); c.light(60, 40, -40, 0xffb070, 2600, 8); c.light(30, 34, 24, 0xffc890, 900, 4);
      c.eye = v(-6.6, 3, 17.4); c.look = v(-.4, 14.4, -18); c.fov = 84; c.ambient = v(.075, .07, .082); c.fog = v(.022, .02, .028); c.fogDepth = 210; c.exposure = 1.05; c.gloss = .25;
      if (args.length > 3) { c.eye = v(1, 6, 16); c.look = v(5.6, 6, 1.6); c.fov = 48; }
      double s = Double.parseDouble(args[1]);
      c.render(new File(args[0], "c7-giants-table.png"), (int) (1600 * s), (int) (1000 * s), Integer.parseInt(args[2]));
   }
}
