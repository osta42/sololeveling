import java.io.File;

/**
 * Concept art for gate e5, The Puppet Cart, and its Lord, Mother Strings (docs/gates/e5-puppet-cart.md).
 * Build and run: javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptE5.java
 * java -cp <tmp> GateConceptE5 docs/shots/gates/worlds <scale> <samples>
 */
public class GateConceptE5 extends GateConcept {
   static final Mat
      TEAL = mat(PLANK, 0, .2, 0x1f6f70, 0x1a6062, 0x267f80), TEALD = mat(PLANK, 0, .15, 0x15484c, 0x113e42, 0x1a5458), CREAM = mat(PLANK, 0, .1, 0xd9c79c, 0xccb98c, 0xe4d4ac), GILD = mat(METAL, .1, .9, 0xd8a03a, 0xc48f30, 0xe9b54e),
      PLUMV = mat(CLOTH, .02, .08, 0x7a1f4a, 0x691a40, 0x8b2656), PLUMD = mat(CLOTH, 0, .05, 0x43142f, 0x391127, 0x4e1938), OCHRE = mat(CLOTH, 0, .05, 0xc98a2c, 0xb87c24, 0xd99a3a), LACE = mat(CLOTH, .04, .1, 0xe8dcc0, 0xdccfb0, 0xf2e8d0),
      BIRCH = mat(PLANK, .03, .3, 0xd8b888, 0xcbaa79, 0xe3c698), JOINT = mat(PLANK, 0, .2, 0x8a5c34, 0x7a502c, 0x9a6a3e), YARN = mat(CLOTH, .02, .1, 0xa9b0bc, 0x99a0ad, 0xbac1cb), STRING = mat(GLOW, 1.25, 0, 0xffc860), STRINGF = mat(GLOW, .55, 0, 0xe0a850),
      MEADOW = mat(ROCK, 0, .03, 0x3c6a48, 0x345e40, 0x467852), MEADOWL = mat(ROCK, 0, .03, 0x4c7c50, 0x437048, 0x588a5a), TRODDEN = mat(ROCK, 0, .05, 0x6e5a40, 0x625038, 0x7a664a), LEAF = mat(ROCK, 0, .02, 0x1c3a34, 0x18322e, 0x22443c), TRUNK = mat(PLANK, 0, .03, 0x2e2520, 0x26201c, 0x372d26),
      FLATG = mat(PLANK, .02, .05, 0x3f7f5c, 0x397452, 0x478c66), PAPERM = mat(CLOTH, .42, .05, 0xf6e6b4, 0xeedca6, 0xfcefc6), PAPERD = mat(CLOTH, .03, .05, 0x9a6a34, 0x8c602e), ROUGE = mat(CLOTH, .02, .1, 0xc8483a, 0xb83e32), FOOTL = mat(GLOW, 5, 0, 0xffc060), DROPV = mat(CLOTH, .1, .05, 0x2f4a86, 0x2a4279, 0x365496), FIREFLY = mat(GLOW, 5, 0, 0xc8ff70);

   void bone(String name, String parent, double[] pivot) {
   }

   double ground(int x, int z) {
      double d = Math.hypot(x * .85, z + 10), bowl = Math.max(0, d - 21) * .32;
      return 1 + bowl + (d > 22 ? 1.6 * n2(x, z, 9, 5) : 0);
   }

   void place() {
      land(-70, 70, -78, 34, this::ground, (x, z, y) -> {
         double path = x - 1.6 * Math.sin(z * .2);
         if (Math.abs(path) < 2.4 + n2(x, z, 3, 2) && z > -14 || Math.hypot(x, z + 6) < 9.5 + 2 * n2(x, z, 4, 7)) return hash(x, 3, z) > .4 ? TRODDEN : MEADOWL;
         return n2(x, z, 5, 11) > .55 ? MEADOWL : MEADOW;
      });
      cart();
      blocksAt(0, 0, 0, 0);
      // the wood round the hollow
      for (int i = 0; i < 150; i++) {
         double a = Math.PI * 2 * hash(i, 1, 21), r = 36 + 30 * hash(i, 2, 21), x = Math.cos(a) * r, z = -14 + Math.sin(a) * r;
         if (z > 8 || Math.abs(x) < 15 && z > -30) continue;
         tree((int) x, (int) ground((int) x, (int) z), (int) z, 9 + (int) (9 * hash(i, 3, 21)), i);
      }
      blocksAt(0, 0, 0, 0);
      // trees of painted board, each on its own string
      double[][] flats = {{-17, -13, 12, 14}, {-21, -5, 9.5, 24}, {17.5, -14, 13, -16}, {22, -6, 10, -26}};
      for (double[] f : flats) flat(f[0], ground((int) f[0], (int) f[1]) - .2, f[1], f[2], f[3]);
      // flowers and lights in the grass
      for (int i = 0; i < 900; i++) {
         double x = (hash(i, 1, 31) - .5) * 70, z = 22 - 46 * hash(i, 2, 31), y = Math.floor(ground((int) Math.floor(x), (int) Math.floor(z)));
         if (Math.hypot(x, z + 6) < 11 || Math.abs(x) < 4 && z > 0 || Math.abs(x) < 13 && z < -13) continue;
         for (int k = 0; k < 3; k++) limb(v(x + .16 * k, y, z), v(x + .16 * k + .2 * (hash(i, k, 32) - .5), y + .5 + .5 * hash(i, k, 33), z + .2 * (hash(i, k, 34) - .5)), .06, MEADOWL);
         if (i % 3 == 0) box(x - .11, y + .75, z - .11, x + .11, y + .92, z + .11, i % 2 == 0 ? LACE : OCHRE);
      }
      for (int i = 0; i < 60; i++) {
         double x = (hash(i, 1, 41) - .5) * 60, z = 8 - 40 * hash(i, 2, 41), y = ground((int) x, (int) z) + .6 + 4 * hash(i, 3, 41);
         if (Math.abs(x) > 8) box(x, y, z, x + .09, y + .09, z + .09, FIREFLY);
      }
      benches();
      cross();
   }

   void tree(int x, int y, int z, int h, int seed) {
      for (int k = 0; k < h - 2; k++) set(x, y + k, z, TRUNK);
      for (int k = 3; k <= h; k++) {
         double r = (h - k) * .34 + .8 * ((k & 1)) + .4;
         for (int a = -5; a <= 5; a++) for (int b = -5; b <= 5; b++) if (a * a + b * b <= r * r + .4 && hash(x + a, y + k, z + b) > .12) set(x + a, y + k, z + b, LEAF);
      }
   }

   void flat(double x, double y, double z, double h, double turn) {
      blocksAt(x, y, z, turn);
      box(-.6, 0, -.1, .6, h * .4, .12, JOINT);
      for (int i = 0; i < 4; i++) {
         double w = h * (.42 - i * .085), b = h * (.24 + i * .19);
         for (int k = 0; k < 6; k++) box(-w * (1 - k / 6.0) + .06 * i, b + k * h * .055, -.16 + i * .07, w * (1 - k / 6.0) + .06 * i, b + (k + 1) * h * .055 + .02, .14 + i * .07, i % 2 == 0 ? FLATG : TEAL);
         for (int k = -2; k <= 2; k++) box(k * w * .34 - .16, b + .12, .16 + i * .07, k * w * .34 + .16, b + .4, .2 + i * .07, CREAM);
      }
      limb(v(0, h * .98, 0), v(-x * .3, 40, 4), .1, STRINGF);
      blocksAt(0, 0, 0, 0);
   }

   void wheel(double x, double y, double z, double r) {
      blocksAt(0, 0, 0, 0);
      ring(v(x, y, z), v(0, 0, 1), r, .28, .34, 18, GILD, 0);
      ring(v(x, y, z), v(0, 0, 1), r - .26, .16, .26, 18, ROUGE, 0);
      for (int i = 0; i < 10; i++) { double a = Math.PI * 2 * i / 10; limb(v(x, y, z), v(x + Math.cos(a) * r * .95, y + Math.sin(a) * r * .95, z), .15, i % 2 == 0 ? CREAM : ROUGE); }
      disc(v(x, y, z + .1), v(0, 0, 1), .45, .4, 5, GILD);
   }

   void cart() {
      int f = -17; // the front of the body
      // body: floor, back, ends
      for (int x = -9; x <= 9; x++) for (int z = f - 7; z <= f; z++) { set(x, 1, z, DARKW); set(x, 2, z, CREAM); }
      for (int x = -9; x <= 9; x++) for (int y = 3; y <= 12; y++) set(x, y, f - 7, TEALD);
      for (int s = -1; s <= 1; s += 2) for (int z = f - 7; z <= f; z++) for (int y = 1; y <= 12; y++) set(s * 9, y, z, y % 5 == 1 ? CREAM : (z & 1) == 0 ? TEAL : TEALD);
      // the round roof, striped
      for (int x = -11; x <= 11; x++) { int h = (int) Math.round(5.4 * Math.sqrt(Math.max(0, 1 - Math.pow(x / 11.6, 2)))); for (int z = f - 8; z <= f + 1; z++) for (int y = h - (Math.abs(x) > 8 ? 2 : 1); y <= h; y++) if (y >= -1) set(x, 12 + y, z, Math.floorDiv(x + 12, 2) % 2 == 0 ? TEAL : CREAM); }
      // the lid let down for a stage, and its steps
      for (int x = -9; x <= 9; x++) for (int z = f + 1; z <= f + 4; z++) set(x, 2, z, (x + 20) % 3 == 0 ? OAK : SPRUCE);
      for (int x = -9; x <= 9; x++) { set(x, 1, f + 4, x % 3 == 0 ? CREAM : TEAL); }
      for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 2; k++) for (int w = 6; w <= 8; w++) for (int y = 1; y <= 2 - k; y++) set(s * w, y, f + 5 + k, SPRUCE);
      blocksAt(0, 0, 0, 0);
      double z = f + 1.2;
      // the painted cloth at the back of the stage: hills, a little house, a road
      box(-8.4, 3, f - 6, 8.4, 12.4, f - 5.8, DROPV);
      for (int i = 0; i < 17; i++) { double h = 2.2 + 1.5 * Math.sin(i * .55) + .5 * Math.sin(i * 1.7); box(-8.4 + i, 3, f - 5.8, -7.4 + i, 3 + h, f - 5.7, FLATG); box(-8.4 + i, 3, f - 5.7, -7.4 + i, 3 + h * .5 + .6 * Math.sin(i), f - 5.6, TEAL); }
      box(2.6, 5, f - 5.6, 5, 6.8, f - 5.5, CREAM); for (int k = 0; k < 4; k++) box(2.2 + k * .4, 6.8 + k * .35, f - 5.6, 5.4 - k * .4, 7.2 + k * .35, f - 5.48, ROUGE); box(3.5, 5.4, f - 5.5, 4.1, 6.2, f - 5.42, FOOTL);
      disc(v(-4, 10, f - 5.6), v(0, 0, 1), 1, .1, 8, PAPERM);
      // curtains, gathered at the sides
      for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 8; k++) { double x = s * (8.6 - k * .42), low = 3 + k * .1; bar(v(x, 13, z - .8 + .22 * (k & 1)), v(x + s * (.1 + k * .11), 7, z - .7 + .22 * (k & 1)), v(1, 0, 0), .5, .4, k % 2 == 0 ? PLUMV : PLUMD); bar(v(x + s * (.1 + k * .11), 7, z - .7 + .22 * (k & 1)), v(x + s * .1, low, z - .8 + .22 * (k & 1)), v(1, 0, 0), .5, .4, k % 2 == 0 ? PLUMV : PLUMD); }
      for (int s = -1; s <= 1; s += 2) box(s * 7.4 - 1.5, 6.7, z - 1, s * 7.4 + 1.5, 7.2, z - .1, GILD);
      // the pelmet, in points
      for (int i = 0; i < 12; i++) { double x = -8.3 + i * 1.5; for (int k = 0; k < 4; k++) box(x - .75 + k * .19, 11.8 - k * .5, z - .2, x + .75 - k * .19, 13 - k * .5, z + .1 - k * .03, i % 2 == 0 ? PLUMV : OCHRE); box(x - .12, 9.8, z - .15, x + .12, 10.1, z + .09, GILD); }
      // arch and crescent
      for (int s = -1; s <= 1; s += 2) { box(s * 9.3 - .6, 2, z - .5, s * 9.3 + .6, 13.4, z + .5, GILD); for (int k = 0; k < 7; k++) box(s * 9.3 - .74, 3 + k * 1.5, z - .6, s * 9.3 + .74, 3.4 + k * 1.5, z + .64, ROUGE); disc(v(s * 9.3, 14, z), v(0, 0, 1), 1, 1, 7, GILD); }
      ring(v(0, 6.4, z + .2), v(0, 0, 1), 11.6, .7, .8, 56, GILD, 0);
      for (int k = 0; k < 13; k++) { double a = Math.PI * (.16 + .68 * k / 12); box(Math.cos(a) * 11.6 - .22, 6.4 + Math.sin(a) * 11.6 - .22, z + .6, Math.cos(a) * 11.6 + .22, 6.4 + Math.sin(a) * 11.6 + .22, z + .96, FOOTL); }
      // a sign: a hand with threads
      disc(v(0, 19.6, z + .3), v(0, 0, 1), 1.9, .5, 10, TEALD); ring(v(0, 19.6, z + .4), v(0, 0, 1), 1.9, .3, .7, 20, GILD, 0); box(-.5, 19.4, z + .5, .5, 20.6, z + .8, BIRCH); for (int k = 0; k < 4; k++) { box(-.5 + k * .27, 18.7, z + .5, -.32 + k * .27, 19.4, z + .76, BIRCH); box(-.45 + k * .27, 18.1, z + .55, -.39 + k * .27, 18.7, z + .7, STRING); }
      // folded-out wings, painted
      for (int s = -1; s <= 1; s += 2) { blocksAt(s * 9.8, 2, z + .3, s * -34); for (int k = 0; k < 5; k++) box(s > 0 ? k * 1.1 : -(k + 1) * 1.1, 0, -.1, s > 0 ? (k + 1) * 1.1 : -k * 1.1, 9 - k * .8 - (k == 4 ? .8 : 0), .1, k % 2 == 0 ? TEAL : CREAM); for (int k = 0; k < 4; k++) { double q = s * (.9 + k * 1.1); disc(v(q, 5.8 - k * .6, .16), v(0, 0, 1), .42, .1, 5, k % 2 == 0 ? OCHRE : ROUGE); limb(v(q, 5.4 - k * .6, .14), v(q, 2, .14), .1, FLATG); } box(s > 0 ? 0 : -5.6, -.1, -.2, s > 0 ? 5.6 : 0, .3, .24, GILD); blocksAt(0, 0, 0, 0); }
      // footlights
      for (int i = 0; i < 9; i++) { double x = -7.6 + i * 1.9; disc(v(x, 3.3, f + 4.7), v(0, .2, 1), .42, .16, 5, GILD); box(x - .16, 3.02, f + 4.3, x + .16, 3.5, f + 4.55, FOOTL); }
      for (int s = -1; s <= 1; s += 2) { wheel(s * 5.6, 1.9, f + 5.2 - .3, 1.9); wheel(s * 11.4, 2.4, f - 1, 2.4); }
      // chimney, trunk, ladder
      box(-6.8, 16, f - 5, -5.8, 20, f - 4, OLDIRON); box(-7.1, 20, f - 5.3, -5.5, 20.4, f - 3.7, OLDIRON);
      instance(0xffb060, 150, 0, 8, f + 1); instance(0xffa850, 90, -6, 4.6, f + 6); instance(0xffa850, 90, 6, 4.6, f + 6);
      // two players waiting at the back
      at(-3.4, 3, f - 2, 12, 1.05); caper(1); at(3.8, 3, f - 2.5, -14, 1.05); major(0);
   }

   void benches() {
      double[][] rows = {{-7.4, 2.4, 11}, {8.2, 1.6, -9}, {-9.6, 6.4, 13}};
      int n = 0;
      for (double[] b : rows) {
         blocksAt(b[0], ground((int) b[0], (int) b[1]) * 0 + 1, b[1], b[2]);
         box(-3, .7, -.45, 3, .95, .45, SPRUCE); for (int s = -1; s <= 1; s += 2) box(s * 2.4 - .15, 0, -.35, s * 2.4 + .15, .7, .35, OAK);
         for (int k = -1; k <= 1; k++, n++) {
            if (n == 4) continue;
            blocksAt(b[0], 1, b[1], b[2]);
            double[] p = w(v(k * 1.8, .15, .1));
            at(p[0], p[1], p[2], 180 + b[2] + 16 * (hash(n, 3, 3) - .5), 1);
            if (n % 2 == 0) caper(2); else major(2);
         }
      }
      blocksAt(0, 0, 0, 0);
   }

   /** The cross all is hung from, high in the night, and what hangs on it. */
   void cross() {
      blocksAt(1, 31, -20, 24);
      box(-15, 0, -.9, 15, 1.2, .9, DARKW); box(-.9, -.1, -10, .9, 1.3, 10, DARKW);
      for (int s = -1; s <= 1; s += 2) { box(s * 14 - .7, -.3, -1.2, s * 14 + .7, 1.5, 1.2, GILD); box(-1.2, -.3, s * 9.2 - .7, 1.2, 1.5, s * 9.2 + .7, GILD); }
      disc(v(0, .6, 0), v(0, 1, 0), 2.2, 1.8, 7, GILD);
      for (double[] e : new double[][] {{-14, 0}, {14, 0}, {0, -9}, {0, 9}}) limb(v(e[0], 1, e[1]), v(e[0] * .3, 60, e[1] * .3), .16, STRING);
      double[] a = w(v(-14, 0, 0)), b = w(v(14, 0, 0)), c = w(v(0, 0, 9)), d = w(v(0, 0, -9));
      blocksAt(0, 0, 0, 0);
      limb(a, v(-16, 27.4, -26), .14, STRING); limb(b, v(9.3, 14.6, -16), .14, STRING); limb(a, v(-9.3, 14.6, -16), .14, STRING); limb(b, v(17.5, 13, -14), .1, STRING);
      // the paper moon
      blocksAt(-16, 21, -26, 12);
      disc(v(0, 0, 0), v(0, 0, 1), 6.2, .5, 16, PAPERM); ring(v(0, 0, .1), v(0, 0, 1), 6.2, .4, .8, 36, PAPERD, 0);
      box(-2.6, .6, .3, -1.4, 1.1, .45, PAPERD); box(1.2, .6, .3, 2.4, 1.1, .45, PAPERD); bar(v(-.1, .8, .4), v(-.5, -1.4, .5), v(1, 0, 0), .7, .3, PAPERD); for (int k = -3; k <= 3; k++) box(k * .62 - .33, -3 + k * k * .11, .3, k * .62 + .33, -2.6 + k * k * .11, .46, PAPERD);
      for (int k = 0; k < 5; k++) { double x = -4.6 + k * 2.3; box(x - .03, -5.6 + Math.abs(k - 2) * .9, .3, x + .03, 5.6 - Math.abs(k - 2) * .9, .34, PAPERD); }
      blocksAt(0, 0, 0, 0);
      // paper stars and clouds
      for (int i = 0; i < 26; i++) {
         double x = (hash(i, 1, 51) - .5) * 74, z = -20 - 34 * hash(i, 2, 51), y = 20 + 17 * hash(i, 3, 51), r = .5 + .6 * hash(i, 4, 51);
         if (Math.abs(x) < 13 && y < 26 || Math.hypot(x + 16, y - 21) < 8) continue;
         for (int k = 0; k < 5; k++) { double t = Math.PI * 2 * k / 5 + Math.PI / 2; shard(v(x, y, z), v(x + Math.cos(t) * r * 1.5, y + Math.sin(t) * r * 1.5, z), r * .62, PAPERM); }
         limb(v(x, y + r, z), v(x, y + 40, z), .05, STRINGF);
      }
      double[][] cl = {{13, 24, -30, 1.15}, {-31, 17, -30, 1}, {27, 18, -26, .9}, {-4, 28, -36, 1}};
      for (double[] q : cl) { for (int k = 0; k < 5; k++) disc(v(q[0] + (k - 2) * 2.1 * q[3], q[1] + (k % 2 == 0 ? 0 : .9), q[2] + k * .06), v(0, 0, 1), (1.6 + .7 * hash(k, (int) q[0], 5)) * q[3], .3, 7, DROPV); box(q[0] - 5.6 * q[3], q[1] - 1.7 * q[3], q[2] - .2, q[0] + 5.6 * q[3], q[1] - .5, q[2] + .5, DROPV); for (int s = -1; s <= 1; s += 2) limb(v(q[0] + s * 3, q[1] + 1.4, q[2]), v(q[0] + s * 3, q[1] + 40, q[2]), .07, STRINGF); }
      // sandbags drawn up over the ring, each with its line to a peg
      for (double[] g : new double[][] {{-14.5, -2, 8.6, 0}, {9.6, -7, 10, 1}}) { bag(g[0], g[2], g[1]); limb(v(g[0], g[2] + 2.2, g[1]), v(g[0] * .5, 32, -12), .14, STRING); }
   }

   void bag(double x, double y, double z) {
      blocksAt(x, y, z, 20);
      lathe0(new double[][] {{.3, -1.2}, {1, -.9}, {1.2, -.1}, {1, .7}, {.4, 1.2}, {.5, 1.6}}, 8, .2, LACE); box(-.9, -.9, -.9, .9, .7, .9, LACE); box(-.4, 1, -.4, .4, 1.5, .4, ROUGE); box(-.5, -.5, 1, .4, .3, 1.25, OCHRE);
      blocksAt(0, 0, 0, 0);
   }

   // ================================================================ the players: units of 1/16 block
   static final int STAND = 0;

   void strings(double high, double... x) {
      for (int i = 0; i + 1 < x.length; i += 2) limb(v(x[i], x[i + 1], 0), v(x[i] * .4, high, 0), .8, STRING);
   }

   void caper(int how) {
      boolean sit = how == 2;
      double q = sit ? -6 : 0;
      for (int s = -1; s <= 1; s += 2) { double kx = s * 4, ky = sit ? 12 : 7.4, kz = sit ? 8 : 1; limb(v(s * 2.4, 14 + q * .3, 0), v(kx, ky, kz), 3.2, s > 0 ? PLUMV : OCHRE); disc(v(kx, ky, kz), v(1, 0, 0), 1.6, 3, 4, JOINT); limb(v(kx, ky, kz), v(kx, sit ? 4 : 2, kz + 1), 2.6, s > 0 ? OCHRE : PLUMV); box(kx - 1.6, sit ? 2 : 0, kz - 1, kx + 1.6, sit ? 4.4 : 2.4, kz + 4.4, BIRCH); shard(v(kx, sit ? 3 : 1.4, kz + 4), v(kx, sit ? 6 : 4.6, kz + 7), 1.6, GILD); }
      double y = 13;
      for (int k = 0; k < 4; k++) box(-4.4 + (k == 1 ? .5 : 0), y + k * 3, -2.4, 4.4 - (k == 1 ? .5 : 0), y + 3 + k * 3, 2.4, k % 2 == 0 ? PLUMV : OCHRE);
      for (int k = 0; k < 5; k++) for (int s = -1; s <= 1; s += 2) box(s * (1.1 + 2 * (k & 1)) - .8, y + .6 + k * 2.2, 2.3, s * (1.1 + 2 * (k & 1)) + .8, y + 2.2 + k * 2.2, 2.8, k % 2 == 0 ? OCHRE : LACE);
      for (int k = 0; k < 9; k++) { double a = Math.PI * 2 * k / 9; bar(v(Math.cos(a) * 2, y + 12.6, Math.sin(a) * 2), v(Math.cos(a) * 6.2, y + 10.6, Math.sin(a) * 5.4), v(-Math.sin(a), 0, Math.cos(a)), 4, .7, k % 2 == 0 ? LACE : ROUGE); }
      for (int s = -1; s <= 1; s += 2) { double ex = s * 8.5, ey = y + (how == 1 ? 13 : 5), hx = s * 10, hy = y + (how == 1 ? 21 : -1); limb(v(s * 5, y + 11, 0), v(ex, ey, 2), 2.6, s > 0 ? OCHRE : PLUMV); disc(v(ex, ey, 2), v(0, 0, 1), 1.5, 2.8, 4, JOINT); limb(v(ex, ey, 2), v(hx, hy, 4), 2.2, s > 0 ? PLUMV : OCHRE); box(hx - 1.3, hy - 1.3, 3, hx + 1.3, hy + 1.3, 5.6, BIRCH); }
      box(-3.8, y + 13, -3.6, 3.8, y + 21, 3.4, BIRCH); box(-3, y + 14.6, 3.2, 3, y + 20.2, 4.2, BIRCH); shard(v(0, y + 17.6, 4), v(0, y + 16, 10.6), 1.7, BIRCH); box(-2.6, y + 18, 4, -1.2, y + 19.4, 4.5, FOOTL); box(1.2, y + 18, 4, 2.6, y + 19.4, 4.5, FOOTL); box(-2, y + 14.7, 4, 2, y + 15.4, 4.5, ROUGE);
      for (int s = -1; s <= 1; s += 2) { limb(v(s * 2, y + 21, -1), v(s * 7, y + 26, -1), 4, s > 0 ? PLUMV : OCHRE); limb(v(s * 7, y + 26, -1), v(s * 11, y + 22, 0), 2.6, s > 0 ? PLUMV : OCHRE); disc(v(s * 11.4, y + 20.6, 0), v(0, 0, 1), 1.4, 2.4, 4, GILD); } box(-4.2, y + 19.8, -4, 4.2, y + 22.4, 3.8, PLUMD);
      if (sit) strings(300, 0, y + 22); else strings(170, -10, y + (how == 1 ? 22 : 0), 10, y + (how == 1 ? 22 : 0), 0, y + 22);
   }

   void major(int how) {
      boolean sit = how == 2;
      for (int s = -1; s <= 1; s += 2) { double kx = s * 3.2, ky = sit ? 13 : 7.6, kz = sit ? 8 : .6; limb(v(s * 2.8, 14.6, 0), v(kx, ky, kz), 4, LACE); disc(v(kx, ky, kz), v(1, 0, 0), 1.8, 3.4, 4, JOINT); limb(v(kx, ky, kz), v(kx, sit ? 4 : 2, kz + .6), 3.6, INK); box(kx - 2, sit ? 2 : 0, kz - 1.4, kx + 2, sit ? 4.4 : 2.6, kz + 4, INK); }
      box(-5.4, 13, -3, 5.4, 26, 3, TEAL); box(-5.8, 12, -3.4, 5.8, 14.4, 3.4, LACE); bar(v(-5, 25.6, 3.2), v(5, 14.6, 3.4), v(0, 0, 1), .8, 2, LACE); for (int k = 0; k < 4; k++) for (int s = -1; s <= 1; s += 2) box(s * 2.4 - .6, 16 + k * 2.5, 3, s * 2.4 + .6, 17.2 + k * 2.5, 3.8, GILD);
      for (int s = -1; s <= 1; s += 2) { box(s * 7 - 2.4, 24.4, -2.8, s * 7 + 2.4, 26.6, 2.8, GILD); for (int k = 0; k < 4; k++) box(s * 7 - 2.2 + k * 1.2, 22.6, 2.4, s * 7 - 1.4 + k * 1.2, 24.6, 3, GILD); }
      limb(v(6.6, 24.4, 0), v(9, 17, 2), 3, TEAL); limb(v(9, 17, 2), v(9.6, 12, 7), 2.6, TEAL); box(8.2, 10.6, 6, 11, 13.2, 9, BIRCH); limb(v(9.6, 11.6, 7), v(10.6, 27, 14), 1, STEEL); bar(v(8, 12.4, 8.2), v(11.6, 12.4, 8.2), v(0, 1, 0), 2, 1, GILD);
      limb(v(-6.6, 24.4, 0), v(-8.4, 17, 4), 3, TEAL); limb(v(-8.4, 17, 4), v(-5, 15, 8), 2.6, TEAL);
      // the drum he carries before him
      disc(v(-4.6, 14.6, 10), v(-.25, 0, 1), 6.6, 3.6, 9, ROUGE); disc(v(-4.9, 14.6, 11.4), v(-.25, 0, 1), 5.9, 2, 9, LACE); ring(v(-4.9, 14.6, 11.6), v(-.25, 0, 1), 6.5, 1, 1.6, 18, GILD, 0); shard(v(-5.2, 14.6, 12.4), v(-5.2, 18.6, 12.6), 1.6, TEAL); shard(v(-5.2, 14.6, 12.4), v(-5.2, 10.6, 12.6), 1.6, TEAL);
      box(-3.8, 26.6, -3.6, 3.8, 34, 3.6, BIRCH); box(-3.4, 28, 3.4, 3.4, 33, 4.2, BIRCH); box(-2.6, 30.6, 4, -1.2, 32, 4.5, FOOTL); box(1.2, 30.6, 4, 2.6, 32, 4.5, FOOTL); bar(v(-3, 29.4, 4.6), v(0, 30, 4.8), v(0, 0, 1), 1, 1.3, INK); bar(v(3, 29.4, 4.6), v(0, 30, 4.8), v(0, 0, 1), 1, 1.3, INK); box(-3.9, 27.4, 1, 3.9, 27.9, 4.4, JOINT);
      box(-4.6, 33.4, -4.6, 4.6, 35, 5.6, INK); box(-4.2, 35, -4, 4.2, 43, 4, ROUGE); box(-4.6, 42, -4.4, 4.6, 43.4, 4.4, GILD); disc(v(0, 38.6, 4.2), v(0, 0, 1), 2, .8, 5, GILD); for (int k = 0; k < 4; k++) limb(v(0, 43 + k * 2, -k * .5), v(0, 45.4 + k * 2, -k * .5 - .6), 2.6 - k * .4, LACE);
      if (sit) strings(300, 0, 43); else strings(170, -8.4, 18, 9.6, 14, 0, 43);
   }

   /** Mother Strings: 62 units tall, hung a hand above the ground. */
   void mother() {
      Mat[] patch = {PLUMV, TEAL, OCHRE, PLUMD, TEALD};
      // small feet that do not reach the ground
      for (int s = -1; s <= 1; s += 2) { limb(v(s * 3, 16, 0), v(s * 3.4, 6, 1), 2, BIRCH); disc(v(s * 3.4, 6, 1), v(1, 0, 0), 1.5, 2.4, 4, JOINT); box(s * 3.4 - 1.8, 1.4, -1, s * 3.4 + 1.8, 5, 5.4, INK); box(s * 3.4 - 1.9, 4, -1.2, s * 3.4 + 1.9, 5.2, 2, GILD); }
      // three skirts, one over another
      double[][] tier = {{31, 5.4, 9, 15.4, 0}, {31.6, 5.2, 16, 12.6, 1}, {32.2, 5, 22.6, 9.6, 2}};
      for (double[] t : tier) for (int i = 0; i < 16; i++) {
         double a = Math.PI * 2 * (i + t[4] * .5) / 16, c = Math.cos(a), s = Math.sin(a), low = t[2] + 1.4 * ((i & 1)), r = t[3];
         double[] m = v(c * (t[1] + r) * .56, (t[0] + low) * .56, s * (t[1] + r) * .56);
         Mat k = patch[(i * 3 + (int) t[4] * 2) % 5];
         bar(v(c * t[1], t[0], s * t[1]), m, v(-s, 0, c), 4.4, 1, k); bar(m, v(c * r, low, s * r), v(-s, 0, c), 6, 1, k);
         bar(v(c * (r - .4), low + 1.8, s * (r - .4)), v(c * (r + .5), low - .6, s * (r + .5)), v(-s, 0, c), 6.2, 1.3, LACE);
         if ((i + (int) t[4]) % 3 == 0) box(m[0] + c * 1 - .8, m[1] - .8, m[2] + s * 1 - .8, m[0] + c * 1 + .8, m[1] + .8, m[2] + s * 1 + .8, OCHRE);
      }
      // belt with its reels
      box(-6, 31, -4.6, 6, 33.6, 4.8, INK); box(-1.6, 30.8, 4.6, 1.6, 33.8, 5.8, GILD);
      for (int i = 0; i < 4; i++) { double x = -7.6 + i * 5 + (i > 1 ? .4 : 0), z = i == 0 || i == 3 ? 4.6 : 7.4; limb(v(x, 31.6, z - 1), v(x, 29, z), .5, INK); disc(v(x, 29, z), v(0, 1, 0), 1.9, .7, 5, JOINT); disc(v(x, 27, z), v(0, 1, 0), 1.5, 3.4, 5, STRING); disc(v(x, 25, z), v(0, 1, 0), 1.9, .7, 5, JOINT); }
      // bodice and shawl
      box(-5.4, 33, -3.6, 5.4, 46, 3.8, PLUMD); box(-3, 33.6, 3.6, 3, 44, 4.6, LACE); for (int i = 0; i < 4; i++) { bar(v(-2.6, 35 + i * 2.4, 4.9), v(2.6, 37 + i * 2.4, 4.9), v(0, 0, 1), .6, .6, ROUGE); bar(v(2.6, 35 + i * 2.4, 5), v(-2.6, 37 + i * 2.4, 5), v(0, 0, 1), .6, .6, ROUGE); }
      for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 5; i++) { double z = -5 + i * 2.6; bar(v(s * 1.6, 48.4, z * .6), v(s * 9.6, 44 - (i == 2 ? 0 : .6), z), v(0, 0, 1), 3, 1.4, i % 2 == 0 ? OCHRE : TEAL); limb(v(s * 9.4, 44, z), v(s * 10.4, 39.6, z + .2), .8, LACE); }
      for (int i = 0; i < 5; i++) bar(v(-4 + i * 2, 47.6, 3.6), v((-4 + i * 2) * .5, 40 + Math.abs(i - 2) * 1.6, 5.6), v(1, 0, 0), 2.2, 1, i % 2 == 0 ? OCHRE : TEAL);
      disc(v(0, 45.4, 5.8), v(0, 0, 1), 1.8, 1, 5, GILD);
      // upper arms: each works a cross of its own
      for (int s = -1; s <= 1; s += 2) {
         double[] sh = v(s * 7, 45, 0), el = v(s * 16, 43, 3), wr = v(s * 21, 53, 7);
         limb(sh, el, 3, PLUMV); disc(el, v(0, 0, 1), 2.1, 3.4, 5, JOINT); limb(el, wr, 2.4, BIRCH); disc(wr, v(0, 0, 1), 1.7, 2.8, 5, JOINT);
         box(wr[0] - 1.8, wr[1], wr[2] - 1.4, wr[0] + 1.8, wr[1] + 3.4, wr[2] + 1.6, BIRCH);
         for (int i = 0; i < 4; i++) { double x = wr[0] - 2.4 + i * 1.6; limb(v(x, wr[1] + 3, wr[2] + 1), v(x, wr[1] + 5.4, wr[2] + 3.4), .8, BIRCH); limb(v(x, wr[1] + 5.4, wr[2] + 3.4), v(x, wr[1] + 3.6, wr[2] + 5.4), .8, BIRCH); }
         bar(v(wr[0] - 9, wr[1] + 4, wr[2] + 4.4), v(wr[0] + 9, wr[1] + 4, wr[2] + 4.4), v(0, 1, 0), 1.6, 1.8, DARKW); bar(v(wr[0], wr[1] + 4, wr[2] - 3), v(wr[0], wr[1] + 4, wr[2] + 12), v(0, 1, 0), 1.6, 1.8, DARKW); for (int e = -1; e <= 1; e += 2) box(wr[0] + e * 8.4 - .8, wr[1] + 2.9, wr[2] + 3.2, wr[0] + e * 8.4 + .8, wr[1] + 5.2, wr[2] + 5.6, GILD);
         for (int k = 0; k < 3; k++) { double x = wr[0] + (k - 1) * 8.4, z = wr[2] + (k == 1 ? 11 : 4.4); tube(v(x, wr[1] + 3.4, z), v(x + s * 2, 30 + 6 * k, z + 1.5), 0, .45, STRING); }
      }
      // lower arms: the needle, and an open hand
      limb(v(6, 40, 1), v(12, 33, 5), 2.8, PLUMV); disc(v(12, 33, 5), v(0, 0, 1), 2, 3.2, 5, JOINT); limb(v(12, 33, 5), v(12, 36, 13), 2.2, BIRCH); box(10.4, 34.6, 12, 13.8, 38, 15.4, BIRCH);
      limb(v(3, 30, 16), v(21, 44, 12), 1.5, STEEL); shard(v(3, 30, 16), v(-15, 16, 20), 1.8, STEEL); ring(v(22.6, 45.2, 11.6), v(.3, -.4, 1), 1.7, .7, .9, 8, STEEL, 0); tube(v(22.6, 45.2, 11.8), v(17, 12, 9), 5, .7, STRING);
      limb(v(-6, 40, 1), v(-12, 34, 5), 2.8, PLUMV); disc(v(-12, 34, 5), v(0, 0, 1), 2, 3.2, 5, JOINT); limb(v(-12, 34, 5), v(-15, 36, 13), 2.2, BIRCH); box(-16.8, 34.8, 12, -13.4, 38, 14.4, BIRCH); for (int i = 0; i < 4; i++) { limb(v(-16.4 + i * 1, 37, 14), v(-19 + i * 2.2, 40.4, 17), .8, BIRCH); limb(v(-19 + i * 2.2, 40.4, 17), v(-20 + i * 2.8, 39, 20), .7, BIRCH); limb(v(-20 + i * 2.8, 39, 20), v(-21 + i * 3.2, 8 + 6 * hash(i, 2, 2), 22), .5, STRING); }
      // head: a turned face with a jaw on a hinge
      limb(v(0, 46, 0), v(0, 50, .4), 3, JOINT);
      box(-4.8, 49.6, -4, 4.8, 60, 3.8, BIRCH); box(-4.2, 51.4, 3.6, 4.2, 59.6, 5, BIRCH); box(-3.4, 52.4, 4.8, 3.4, 58.8, 5.7, BIRCH);
      box(-3.2, 48.8, 1.4, 3.2, 51.8, 5.8, BIRCH); box(-5, 49.4, 1.2, 5, 50.2, 2.6, JOINT); for (int s = -1; s <= 1; s += 2) box(s * 3.3 - .3, 48.6, 4.6, s * 3.3 + .3, 53, 6.1, JOINT);
      box(-2.6, 51.9, 5.4, 2.6, 52.8, 6.2, INK); bar(v(-3.2, 53.6, 6), v(0, 52.6, 6.3), v(0, 0, 1), .5, .7, ROUGE); bar(v(3.2, 53.6, 6), v(0, 52.6, 6.3), v(0, 0, 1), .5, .7, ROUGE);
      for (int s = -1; s <= 1; s += 2) { disc(v(s * 3.1, 54.4, 5.6), v(0, 0, 1), 1.2, .8, 5, ROUGE); disc(v(s * 2.1, 56.6, 5.8), v(0, 0, 1), 1.1, .7, 5, FOOTL); ring(v(s * 2.1, 56.6, 6.3), v(0, 0, 1), 1.7, .4, .5, 10, GILD, 0); bar(v(s * 1, 59, 5.9), v(s * 3.8, 58.4, 5.8), v(0, 0, 1), .7, .6, YARN); }
      shard(v(0, 56.4, 5.6), v(0, 54, 9.4), 1.7, BIRCH);
      // hair of yarn, a great bun, two pins
      for (int i = 0; i < 9; i++) { double x = -4.8 + i * 1.2; bar(v(x * .5, 62, 1), v(x * 1.12, 57.4 + Math.abs(x) * -.5 + 1.6, 4.4 - Math.abs(x) * .2), v(1, 0, 0), 1.7, 1.3, YARN); }
      box(-5.4, 55, -5, 5.4, 62, 2, YARN); for (int s = -1; s <= 1; s += 2) limb(v(s * 5.4, 58, 1), v(s * 5.6, 50, 2.4), 1.7, YARN);
      disc(v(0, 65, -2.6), v(0, 1, .2), 5, 5, 8, YARN); disc(v(0, 68.4, -3), v(0, 1, .2), 3.6, 2.4, 7, YARN); ring(v(0, 63.2, -2), v(0, 1, .2), 5, 1.2, 1.2, 12, OCHRE, 0);
      limb(v(-9, 71.6, -1), v(8, 60.6, -3), .9, GILD); disc(v(-9.4, 72, -1), v(1, -.6, 0), 1.3, 1.6, 5, ROUGE); limb(v(9, 71.6, -4), v(-8, 60.6, -2), .9, GILD); disc(v(9.4, 72, -4), v(1, .6, 0), 1.3, 1.6, 5, ROUGE);
      // what holds her up
      limb(v(-21, 57, 7), v(-10, 330, -30), 1.5, STRING); limb(v(21, 57, 7), v(10, 330, -30), 1.5, STRING); limb(v(-7, 46, -2), v(-4, 330, -34), 1.5, STRING); limb(v(7, 46, -2), v(4, 330, -34), 1.5, STRING);
   }

   public static void main(String[] args) throws Exception {
      double scale = Double.parseDouble(args[1]);
      int spp = Integer.parseInt(args[2]);
      String only = args.length > 3 ? args[3] : "place";
      GateConceptE5 c = new GateConceptE5();
      if (only.equals("place")) {
         c.place();
         c.at(2.7, 1, 6.6, -22, 1.32);
         c.mother();
         c.hunterAt(-3.1, 1, 9.4, 18);
         c.heaven = d -> { double[] a = grade(d[1], 0x4a7a94, 0x234a78, 0x102448, .75); double q = cloud(d, 1.3, 7); double st = hash((int) Math.floor(Math.atan2(d[0], d[2]) * 230), (int) Math.floor(Math.asin(d[1]) * 230), 9) > .997 ? .3 : 0; return v(a[0] * (.65 + .6 * q) + st, a[1] * (.65 + .6 * q) + st, a[2] * (.65 + .6 * q) + st); };
         c.light(-7, 7, 14, 0xffe6cc, 120, 2);
         c.light(-12, 27, -12, 0xffecc0, 420, 5);
         c.light(0, 60, 30, 0x6f9be0, 3000, 14);
         c.eye = v(-3.2, 2.9, 15); c.look = v(.6, 11.2, -14); c.fov = 86; c.ambient = v(.075, .105, .15); c.fog = v(.045, .09, .14); c.fogDepth = 130; c.exposure = 1.15;
      } else {
         c.land(-12, 12, -12, 12, (x, z) -> 0, (x, z, y) -> MEADOWL);
         c.at(-3.6, 0, 0, 0, 1); c.caper(0); c.at(-1.6, 0, 0, 0, 1); c.major(0); c.at(2.4, 0, 0, 0, 1); c.mother();
         c.light(-5, 7, 9, 0xffeeda, 130, 1.5); c.light(8, 6, 5, 0xa0c0ff, 60, 1.5);
         c.eye = v(-.2, 2.8, 8.4); c.look = v(-.2, 2.3, 0); c.fov = 56; c.ambient = v(.14, .15, .18); c.fogDepth = 200;
      }
      c.render(new File(args[0], only.equals("place") ? "e5-puppet-cart.png" : "e5-figures.png"), (int) (1600 * scale), (int) (1000 * scale), spp);
   }
}
