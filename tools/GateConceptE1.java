import java.io.File;

/**
 * Concept art for gate e1, The Last Lamp (docs/gates/e1-last-lamp.md): the top of a lighthouse over a sea of fog, and Wick,
 * its keeper. Uses BossConcept's ray tracer through GateConcept.
 * Build and run: javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptE1.java
 * java -cp <tmp> GateConceptE1 docs/shots/gates/worlds/e1-last-lamp.png <scale> <samples>
 */
public class GateConceptE1 extends GateConcept {
   static final Mat WHITE = mat(BRICK, 0, .1, 0xc9ccc8, 0xbabdb9, 0xd6d8d4, 0xa9aeac), SLATE = mat(TILE, 0, .55, 0x4a5058, 0x424850, 0x535a62), DARKS = mat(TILE, 0, .55, 0x2b3038, 0x252a31, 0x323842), CHALK = mat(TILE, 0, .5, 0xaeb4b2, 0xa0a6a4),
      VERD = mat(METAL, 0, .5, 0x4f8a78, 0x457a6a, 0x5c9c88), BANDR = mat(BRICK, 0, .1, 0x7c3a32, 0x6d322b, 0x8a443a), FOGM = mat(CLOTH, .2, 0, 0x5f7c94, 0x55728a, 0x6a88a0), FOGH = mat(CLOTH, .34, 0, 0x86a2b6, 0x7c98ae),
      TALLOW = mat(CLOTH, .1, .35, 0xe6d8b4, 0xd8c8a2, 0xf0e4c6), TALLOWD = mat(CLOTH, .05, .3, 0xb8a47c, 0xa8946c), OILS = mat(CLOTH, 0, .55, 0x25343c, 0x1e2b32, 0x2d3e47), OCHRE = mat(CLOTH, 0, .4, 0xc08a2c, 0xae7b24, 0xd09a38), FELT = mat(CLOTH, 0, .1, 0x1a1c20, 0x15171a, 0x212429),
      LAMPB = mat(METAL, .02, 1, 0xc99a44, 0xb88a38, 0xdaac54), GLASSL = mat(GLOW, 2.6, 0, 0xffe2a0), GLASSD = mat(GLOW, 1.3, 0, 0xf0b860), WHITEF = mat(GLOW, 9, 0, 0xfff2cc), FLAMEO = mat(GLOW, 4.5, 0, 0xff9a2c), FLAMEY = mat(GLOW, 7, 0, 0xffd060), HOLLOW = mat(GLOW, 5, 0, 0xffb040),
      GHOST = mat(CLOTH, .1, .1, 0x3c4c5a, 0x354552, 0x455664), GHOSTE = mat(GLOW, 3, 0, 0xc4e8ff), ROPE = mat(CLOTH, 0, .05, 0x9a8258, 0x8a744c), OARW = mat(PLANK, 0, .1, 0x7a5c3a, 0x6c5032);

   static final Mat MASTM = mat(PLANK, 0, 0, 0x0a0d12), RAGS = mat(STAINED, 0, 0, 0x1a222c, 0x151c25, 0x202a35);

   static final java.util.Set<Mat> SHINES = java.util.Set.of(GLASSL, GLASSD, WHITEF, FLAMEO, FLAMEY, HOLLOW, GHOSTE);
   static final double LX = -8, LZ = -19;

   void lighthouse() {
      // the lamp deck, and the gallery four blocks under it
      for (int x = -40; x <= 34; x++) for (int z = -46; z <= 24; z++) {
         double dx = x + .5 - LX, dz = z + .5 - LZ, d = Math.hypot(dx, dz), a = Math.toDegrees(Math.atan2(dx, dz)), e = Math.abs(((a % 45) + 67.5) % 45 - 22.5);
         if (d < 16.4) {
            Mat m = d > 15.2 ? VERD : d > 13.6 ? DARKS : Math.abs(d - 9.6) < .6 ? LAMPB : d > 5 && d < 13.4 && e < (13.4 - d) * 1.9 && e < 14 ? CHALK : SLATE;
            set(x, -1, z, m);
            if (d > 15.4) for (int y = -5; y < -1; y++) set(x, y, z, y == -2 ? VERD : WHITE);
         } else if (d < 26.6) {
            set(x, -5, z, d > 25.4 ? VERD : hash(x, 3, z) > .8 ? DARKS : d > 24 ? DARKS : SLATE);
            if (d > 25.2) for (int y = -9; y < -5; y++) set(x, y, z, WHITE);
         } else if (d < 27.4) set(x, -6, z, VERD);
      }
      blocksAt(LX, 0, LZ, 0);
      rail(15.8, 0, 40);
      rail(26, -4, 60);
      // the great lamp: a drum, the lens in its brass, and a copper dome on eight posts
      lathe0(new double[][] {{4.6, 0}, {4.6, 1}, {3.6, 1.2}, {3.2, 5}, {4.4, 5.6}, {4.4, 6.4}}, 16, .5, WHITE);
      for (int i = 0; i < 16; i++) { double a = Math.PI * 2 * i / 16, c = Math.cos(a), s = Math.sin(a); if (i % 2 == 0) box(c * 3.7 - .3, 1, s * 3.7 - .3, c * 3.7 + .3, 5.4, s * 3.7 + .3, BANDR); limb(v(c * 4.5, 6.6, s * 4.5), v(c * 4.5, 7.6, s * 4.5), .14, LAMPB); }
      ring(v(0, 6.4, 0), v(0, 1, 0), 4.6, .4, .5, 24, VERD, 0); ring(v(0, 7.6, 0), v(0, 1, 0), 4.5, .2, .2, 24, LAMPB, 0);
      for (int k = 0; k < 9; k++) { double y = 7.6 + k * .95, r = 2.9 - .16 * Math.pow(Math.abs(k - 4), 1.7) * .5; ring(v(0, y, 0), v(0, 1, 0), r, .3, .62, 20, k == 4 ? WHITEF : k % 2 == 0 ? GLASSL : GLASSD, 0); ring(v(0, y + .47, 0), v(0, 1, 0), r + .16, .16, .16, 20, LAMPB, 0); }
      for (int i = 0; i < 8; i++) { double a = Math.PI * 2 * (i + .5) / 8, c = Math.cos(a), s = Math.sin(a); limb(v(c * 4.1, 6.4, s * 4.1), v(c * 4.1, 17.4, s * 4.1), .42, VERD); limb(v(c * 4.1, 16, s * 4.1), v(c * 2.6, 17.4, s * 2.6), .3, LAMPB); }
      lathe0(new double[][] {{5.6, 17.2}, {5.4, 17.9}, {4.8, 19.4}, {3.6, 20.8}, {1.9, 21.9}, {.7, 22.5}, {.6, 24}}, 16, .4, VERD);
      ring(v(0, 17.3, 0), v(0, 1, 0), 5.6, .5, .5, 24, LAMPB, 0); disc(v(0, 24.4, 0), v(0, 1, 0), 1, 1.2, 6, LAMPB); limb(v(0, 24, 0), v(0, 29, 0), .22, IRON); bar(v(-1.8, 27, 0), v(1.8, 27, 0), v(0, 1, 0), .7, .12, LAMPB);
      blocksAt(0, 0, 0, 0);
   }

   void rail(double r, double y, int n) {
      for (int i = 0; i < n; i++) {
         double a = Math.PI * 2 * i / n, b = Math.PI * 2 * (i + 1) / n, c = Math.cos(a), s = Math.sin(a);
         if (r < 20 && Math.abs(Math.toDegrees(Math.atan2(c, s)) - 20) < 25) continue;
         limb(v(c * r, y, s * r), v(c * r, y + 1.35, s * r), i % 5 == 0 ? .34 : .14, i % 5 == 0 ? LAMPB : IRON);
         if (i % 5 == 0) disc(v(c * r, y + 1.5, s * r), v(0, 1, 0), .26, .4, 4, LAMPB);
         for (double h : new double[] {.65, 1.25}) limb(v(c * r, y + h, s * r), v(Math.cos(b) * r, y + h, Math.sin(b) * r), .12, h > 1 ? VERD : IRON);
      }
   }

   /** The fog as a sea: long swells of soft slabs, as far as one sees. */
   void fogSea() {
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 5200; i++) {
         double r = 22 + 200 * Math.pow(hash(i, 1, 5), 1.5), a = hash(i, 2, 5) * Math.PI * 2, x = LX + Math.cos(a) * r, z = LZ + Math.sin(a) * r;
         if (z > 40) continue;
         double q = 3 + r * .055, y = -13.5 + 2.2 * n2(x, z, 17, 6) + 2.4 * n2(x, z, 41, 7), t = (hash(i, 3, 5) - .5) * .5;
         bar(v(x - q * 1.7, y, z + t * q), v(x + q * 1.7, y + t, z - t * q), v(0, 0, 1), q * 1.5, 1.2, hash(i, 4, 5) > .72 ? FOGH : FOGM);
      }
      // masts of ships that never came in
      double[][] ships = {{30, -62, .95, 14}, {-44, -70, 1.1, -20}, {8, -128, 1.4, 6}, {78, -120, 1.5, 30}, {-108, -70, 1.3, -34}};
      for (double[] h : ships) {
         blocksAt(h[0], -14, h[1], h[3]);
         double k = h[2];
         for (int m = -1; m <= 1; m++) {
            double x = m * 8 * k, top = (m == 0 ? 26 : 20) * k, lean = 1.4 * m;
            limb(v(x, -2, 0), v(x + lean, top, 0), .7 * k, MASTM);
            for (int s = 0; s < 3; s++) { double y = (6 + s * 6) * k * (m == 0 ? 1.15 : .95), w = (6 - s * 1.2) * k; limb(v(x - w * .3, y, -w), v(x + w * .3, y, w), .4 * k, MASTM); limb(v(x - w, y, .6), v(x + w, y + .3, .6), .4 * k, MASTM);
               for (int j = -2; j <= 2; j++) if (hash(j + 9, s, (int) h[0] + m) > .32) bar(v(x + j * w * .4, y, .8), v(x + j * w * .4 + .3, y - (3 + 2 * hash(j, s, m + 3)) * k, 1.5), v(1, 0, 0), w * .42, .2, RAGS); }
         }
         disc(v(0, 27 * k, 0), v(0, 1, 0), .6, 1, 4, GLASSD);
      }
      blocksAt(0, 0, 0, 0);
   }

   /** One of the fog's hands on the rail. */
   void deckhand(double x, double y, double z, double turn, double s, boolean lit) {
      at(x, y, z, turn, s);
      Mat skin = lit ? TALLOWD : GHOST, coat = lit ? OILS : GHOST;
      box(-4, 16, -3, 4, 28, 3, coat);
      for (int i = 0; i < 9; i++) { double a = Math.PI * 2 * i / 9; bar(v(Math.cos(a) * 3.6, 18, Math.sin(a) * 3), v(Math.cos(a) * 6, 2 + 5 * hash(i, 2, 3), Math.sin(a) * 5), v(-Math.sin(a), 0, Math.cos(a)), 3.6, .7, coat); }
      box(-3, 28, -3, 3, 34, 3, skin); disc(v(0, 34, 0), v(0, 1, .2), 6.6, 1, 7, lit ? OCHRE : GHOST); disc(v(0, 35.4, 0), v(0, 1, .1), 3.6, 2.6, 5, lit ? OCHRE : GHOST);
      for (int q = -1; q <= 1; q += 2) { box(q * 1.6 - .6, 30.6, 2.8, q * 1.6 + .6, 31.8, 3.4, GHOSTE); limb(v(q * 5, 27, 0), v(q * 9, 18, 4), 2.6, coat); limb(v(q * 9, 18, 4), v(q * 7, 10, 12), 2, skin); for (int f = -1; f <= 1; f++) limb(v(q * 7 + f, 10, 12), v(q * 7 + f * 1.8, 7.4, 15), .7, skin); }
      blocksAt(0, 0, 0, 0);
   }

   /** Wick: a keeper of tallow in an oilskin coat, his own flame burnt through his hat. Sixteenths of a block; 60 to the brow. */
   void wick() {
      // the pool he stands in, and the wax that runs down to it
      disc(v(0, .5, 0), v(0, 1, 0), 9, 1, 8, TALLOWD); disc(v(2, .9, 2), v(0, 1, 0), 6, 1.2, 7, TALLOW);
      for (int i = 0; i < 14; i++) { double a = Math.PI * 2 * i / 14, r = 4 + 3 * hash(i, 1, 4); limb(v(Math.cos(a) * 3, 16, Math.sin(a) * 3), v(Math.cos(a) * r, .6, Math.sin(a) * r), 2 + 1.4 * hash(i, 2, 4), i % 3 == 0 ? TALLOWD : TALLOW); }
      box(-3.6, 12, -3.2, 3.6, 47, 3.2, TALLOW);
      for (int i = 0; i < 9; i++) { double x = -3.2 + .8 * i, l = 6 + 12 * hash(i, 3, 4); limb(v(x, 44, 3.4), v(x + .3, 44 - l, 3.8 + .3 * (i & 1)), 1 + .5 * hash(i, 5, 4), i % 2 == 0 ? TALLOW : TALLOWD); disc(v(x + .3, 44 - l, 3.9), v(0, 1, 0), .8, 1.3, 4, TALLOW); }
      // the coat, open before
      for (int i = 0; i < 18; i++) {
         double a = Math.PI * (.5 + .16) + Math.PI * 2 * (1 - .16) * i / 17, c = Math.cos(a), s = Math.sin(a), low = 3 + 4 * hash(i, 7, 4), r = 11.4 + 2 * hash(i, 8, 4);
         bar(v(c * 5, 33, s * 4.4), v(c * r, low, s * r), v(-s, 0, c), 4.2, 1, OILS); bar(v(c * (r - .9), low + 3.4, s * (r - .9)), v(c * (r + .1), low - .1, s * (r + .1)), v(-s, 0, c), 4.3, 1.3, OCHRE);
         bar(v(c * 5.2, 47, s * 4.4), v(c * 5.1, 32, s * 4.5), v(-s, 0, c), 2.2, 1.2, OILS);
      }
      for (int s = -1; s <= 1; s += 2) { bar(v(s * 5.4, 47, 3.6), v(s * 4.6, 31, 5), v(1, 0, 0), 2.6, .8, OCHRE); for (int i = 0; i < 4; i++) disc(v(s * 5.2, 44 - i * 3.6, 5), v(0, 0, 1), .8, .8, 5, LAMPB); }
      box(-6, 31, -5.4, 6, 33.4, 5.6, LEATHER); box(-1.6, 30.6, 5.4, 1.6, 33.8, 6.6, LAMPB);
      // three capes on the shoulders
      for (int t = 0; t < 3; t++) for (int i = 0; i < 14; i++) { double a = Math.PI * (.5 + .1) + Math.PI * 2 * .9 * i / 13, c = Math.cos(a), s = Math.sin(a), r = 7.6 + t * 1.6 + .5 * hash(i, t, 9); bar(v(c * 3.6, 50.4 - t * .5, s * 3), v(c * r * 1.18, 46 - t * 3.6 - 1.4 * hash(i, t, 4), s * r * .8), v(-s, 0, c), 4, .9, t == 1 ? OCHRE : OILS); }
      // shears for wicks, keys, an oil can on his back
      for (int s = -1; s <= 1; s += 2) { limb(v(-7.4 + s * .7, 31, 6), v(-8.4 - s * 1.2, 17, 8), 1, STEEL); ring(v(-7 + s * 1.7, 33, 6), v(0, 0, 1), 1.7, .7, .7, 8, LAMPB, 0); }
      ring(v(7.4, 28.6, 5.6), v(.3, 0, 1), 2.4, .4, .4, 10, LAMPB, 0); for (int i = 0; i < 4; i++) limb(v(5.8 + i * 1.1, 26.6, 5.8), v(5.6 + i * 1.3, 22.6 - (i & 1), 6.2), .5, i % 2 == 0 ? LAMPB : IRON);
      limb(v(3, 28, -8), v(3, 40, -8.6), 6, LAMPB); limb(v(3, 40, -8.6), v(9, 50, -9), 1, LAMPB);
      // the head: a candle burnt low, two hollows, a beard of wax
      disc(v(0, 50, 0), v(0, 1, 0), 3.4, 5, 6, TALLOW); disc(v(0, 56, 0), v(0, 1, 0), 4.7, 10, 8, TALLOW); disc(v(0, 60.6, 0), v(0, 1, 0), 5.1, 1.6, 8, TALLOW);
      for (int s = -1; s <= 1; s += 2) { disc(v(s * 2, 56.6, 4.2), v(s * .2, 0, 1), 1.2, 1.2, 5, HOLLOW); bar(v(s * .7, 58.4, 5), v(s * 4, 57.6, 4), v(0, 1, 0), 1.3, 1.4, TALLOWD); limb(v(s * 2.2, 55.6, 4.7), v(s * 2.4, 51 - s, 5), .8, TALLOW); }
      bar(v(0, 57.6, 4.8), v(0, 53.4, 6.6), v(1, 0, 0), 1.5, 1.5, TALLOW);
      for (int i = 0; i < 13; i++) { double x = -4.2 + i * .7, l = 7 + (6 - Math.abs(i - 6)) * 1.7 + 3 * hash(i, 6, 6), z = 4.7 - Math.abs(i - 6) * .22; limb(v(x, 53.6, z), v(x * .8, 53 - l, z + 1.6), 1.1 + .4 * hash(i, 9, 6), i % 3 == 1 ? TALLOWD : TALLOW); }
      // the hat, burnt through
      ring(v(0, 60.4, 0), v(-.08, 1, .1), 7.6, 5.4, .9, 16, FELT, 0); ring(v(0, 60, 0), v(-.08, 1, .1), 10.4, .7, 1.1, 18, OILS, 0);
      for (int i = 0; i < 11; i++) { double a = Math.PI * 2 * i / 11; bar(v(Math.cos(a) * 5.2, 60, Math.sin(a) * 5.2), v(Math.cos(a) * 4.7, 62.6 + 4 * hash(i, 1, 13), Math.sin(a) * 4.7), v(-Math.sin(a), 0, Math.cos(a)), 2.8, .8, FELT); disc(v(Math.cos(a) * 4.7, 62.6 + 4 * hash(i, 1, 13), Math.sin(a) * 4.7), v(0, 1, 0), .5, .6, 3, FLAMEO); }
      limb(v(0, 60, 0), v(.6, 65, 0), 1.1, FELT);
      shard(v(0, 62, 0), v(.5, 82, -1), 5.2, FLAMEO); shard(v(.2, 62.6, .4), v(1, 77, .4), 3.6, FLAMEY); shard(v(0, 63, .6), v(.4, 71, .8), 2.2, WHITEF); shard(v(-1.6, 63, 0), v(-3.6, 72, 1), 1.8, FLAMEO); shard(v(1.8, 63, 0), v(3.8, 74, -1), 1.8, FLAMEO);
      // arms, and the long pole with the snuffer
      double[] hr = v(17, 35, 12), hl = v(-15, 42, 13);
      for (int s = -1; s <= 1; s += 2) {
         double[] sh = v(s * 7, 47, 0), el = s > 0 ? v(15, 38, 2) : v(-14, 36, 4), h = s > 0 ? hr : hl;
         limb(sh, el, 5, OILS); limb(el, mix(el, h, .75), 4.4, OILS); limb(mix(el, h, .62), mix(el, h, .84), 5.8, OCHRE); limb(mix(el, h, .8), h, 2.6, TALLOW);
         for (int f = 0; f < 4; f++) { double[] k = v(h[0] + (f - 1.5) * 1.1, h[1] + (s < 0 ? 3 : -.6), h[2] + 1.8); limb(h, k, 1, TALLOW); limb(k, v(k[0] + (f - 1.5) * .4, k[1] + (s < 0 ? 2.4 : -2.4), k[2] + (s < 0 ? 1.8 : -1)), .8, TALLOWD); }
      }
      double[] low = v(19, 0, 14), top = v(13.4, 92, 9);
      limb(low, top, 1.5, LAMPB); for (double t : new double[] {.1, .37, .41, .7, .95}) disc(mix(low, top, t), sub(top, low), 1.4, 1.4, 5, BRONZE);
      double[] last = top; for (int i = 1; i <= 7; i++) { double a = Math.PI * i / 7; double[] p = v(top[0] - 6 + 6 * Math.cos(a), top[1] + 6 * Math.sin(a), top[2]); limb(last, p, 1.4, LAMPB); last = p; }
      for (int i = 0; i < 12; i++) { double a = Math.PI * 2 * i / 12, c = Math.cos(a), s = Math.sin(a); bar(v(last[0] + c * .8, last[1] - 1, last[2] + s * .8), v(last[0] + c * 5, last[1] - 13, last[2] + s * 5), v(-s, 0, c), 2.8, .8, i % 2 == 0 ? BRONZE : LAMPB); }
      ring(v(last[0], last[1] - 13, last[2]), v(0, 1, 0), 5, .9, 1.2, 14, LAMPB, 0); limb(last, v(last[0], last[1] - 2, last[2]), 1.8, LAMPB);
      double[] l = w(v(0, 74, 3)); light(l[0], l[1], l[2], 0xffa040, 26, .5);
   }

   /** The two arms of the light as they are in the game: a wedge from the lamp outward, from the ground up. */
   static final double[] ARMS = {52, 232};
   static final double HALF = 21;

   static double off(double x, double z) {
      double a = Math.toDegrees(Math.atan2(x - LX, z - LZ)), best = 180;
      for (double b : ARMS) best = Math.min(best, Math.abs(((a - b) % 360 + 540) % 360 - 180));
      return best;
   }

   @Override
   void shade(double px, double py, double pz, double dx, double dy, double dz, java.util.SplittableRandom rnd, Hit h, Hit sh, double[] out, int depth) {
      super.shade(px, py, pz, dx, dy, dz, rnd, h, sh, out, depth);
      if (depth != 0) return;
      boolean hit = trace(px, py, pz, dx, dy, dz, 400, false, h);
      double end = Math.min(hit ? h.t : 140, 140), step = end / 40, sum = 0;
      for (int i = 0; i < 40; i++) {
         double t = (i + rnd.nextDouble()) * step, x = px + dx * t, y = py + dy * t, z = pz + dz * t, d = Math.hypot(x - LX, z - LZ);
         if (d < 4.4 || y > 11.8 + 1.8 + d * .03) continue;
         double o = off(x, z);
         if (o > HALF) continue;
         double edge = Math.exp(-(HALF - o) * d * .0175 / .32), high = 1 - Math.max(0, Math.min(1, (y - 1) / 14)) * .35 + 1.3 * Math.exp(-Math.pow((y - 11.4) / 2.6, 2)), far = Math.exp(-d / 60);
         sum += step * (.0035 + .05 * edge) * high * far * (5 / (4 + d * .35));
      }
      out[0] += sum * 1.7; out[1] += sum * 1.0; out[2] += sum * .36;
      if (hit && !SHINES.contains(h.b.m)) {
         double x = px + dx * h.t, y = py + dy * h.t, z = pz + dz * h.t, d = Math.hypot(x - LX, z - LZ);
         if (d > 4.7 && y < 13 && off(x, z) < HALF && y > -5.2) {
            Surf s = new Surf();
            paint(h, s);
            double tx = LX - x, ty = 12 - y, tz = LZ - z, l = Math.sqrt(tx * tx + ty * ty + tz * tz), k = 3.4 * (.35 + .65 * Math.max(0, (tx * h.nx + ty * h.ny + tz * h.nz) / l)) * Math.exp(-d / 40) + (h.ny > .9 ? 5 * Math.exp(-(HALF - off(x, z)) * d * .0175 / .12) : 0);
            out[0] += s.r * 1.25 * k; out[1] += s.g * .86 * k; out[2] += s.b * .42 * k;
         }
      }
   }

   /** A light with sharp edges: what stands in the wedge is lit from the lamp. */
   void arm(double deg) {
      double a = Math.toRadians(deg);
      for (int k = -1; k <= 1; k++) { double b = a + Math.toRadians(k * 13); spot(LX + Math.sin(b) * 5.8, 12, LZ + Math.cos(b) * 5.8, LX + Math.sin(b) * 24, 0, LZ + Math.cos(b) * 24, 30, 0xffcb7c, 60, .7, false); }
   }

   public static void main(String[] args) throws Exception {
      double scale = Double.parseDouble(args[1]);
      GateConceptE1 c = new GateConceptE1();
      c.lighthouse(); c.fogSea();
      // the stair up from the gallery
      for (int i = 0; i < 4; i++) for (int x = -8; x <= 8; x++) if (Math.hypot(x + .5 - LX, -4.5 + i - LZ) > 14.8) { c.set(x, -2 - i, -3 + i, DARKS); c.set(x, -3 - i, -3 + i, WHITE); }
      c.at(2.6, 0, -9.4, -22, 2.3); c.wick();
      c.deckhand(-22, -.4, -9.4, 120, 1.7, false); c.deckhand(-19.4, -.6, -6.6, 140, 1.7, false); c.deckhand(-15.6, 0, -10.4, 95, 1.5, false); c.deckhand(9.6, -.4, -17, -110, 1.6, true);
      c.hunterAt(-3.2, 0, -5.6, 8);
      c.arm(ARMS[0]);
      c.light(LX, 14, LZ + 5.6, 0xffc070, 26, 1);
      c.light(-8, 13, 8, 0xa8c4e8, 90, 4); c.light(9, 9, 2, 0xffe0b0, 60, 2);
      c.heaven = d -> { double[] a = grade(d[1], 0x5f7a90, 0x23405c, 0x081226, .42); double q = cloud(d, 1.3, 23); double st = d[1] > .06 && hash((int) Math.floor(Math.atan2(d[0], d[2]) * 190), (int) Math.floor(Math.asin(d[1]) * 190), 9) > .9965 ? .5 : 0; return v(a[0] * (.7 + .7 * q) + st, a[1] * (.7 + .7 * q) + st, a[2] * (.7 + .7 * q) + st); };
      c.eye = v(-5.8, 4.3, 3.6); c.look = v(-1.9, 5.7, -14); c.fov = 82; c.ambient = v(.085, .115, .16); c.fog = v(.13, .19, .25); c.fogDepth = 190; c.exposure = 1.1; c.gloss = .2;
      c.render(new File(args[0]), (int) (1600 * scale), (int) (1000 * scale), Integer.parseInt(args[2]));
   }
}
