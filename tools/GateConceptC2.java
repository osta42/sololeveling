import java.io.File;

/**
 * Concept art for gate c2, the Salt Saints, and its Lord, the Carver (docs/gates/c2-salt-saints.md).
 * Build and run: javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptC2.java
 * bash tools/preview-turn.sh java -Xmx1500m -cp <tmp> GateConceptC2 docs/shots/gates/worlds/c2-salt-saints.png <scale> <samples>
 */
public class GateConceptC2 extends GateConcept {
   static final Mat
      S1 = mat(ROCK, .02, .25, 0xc98a84, 0xbd7c78, 0xd49a92), S2 = mat(ROCK, .03, .3, 0xdcb0a4, 0xd2a398, 0xe6beb2), S3 = mat(ROCK, .01, .2, 0x9c4f50, 0x8e4648, 0xa85a5a), S4 = mat(ROCK, .05, .35, 0xe8d6cc, 0xdccabf, 0xf2e4da),
      VEIN = mat(GLOW, 1.7, 0, 0xffa088, 0xff927c, 0xffb098), VEINS = mat(GLOW, .8, 0, 0xf08a80, 0xe87e78), PAVE = mat(TILE, .01, .8, 0xc49890, 0xb88a84, 0xcea49c), PAVED = mat(TILE, 0, .8, 0x9a5c5c, 0x8e5254, 0xa66866),
      SALT = mat(ROCK, .12, .4, 0xf2ded4, 0xe8d2c8, 0xfaeae2), SALTR = mat(ROCK, .08, .4, 0xe8b4a8, 0xdea89c, 0xf0c2b6), SALTD = mat(ROCK, .08, .3, 0xb87870, 0xac6c66, 0xc4867e), RAW = mat(ROCK, 0, .15, 0x7e3e42, 0x70363a, 0x8c4a4c),
      COAT = mat(CLOTH, 0, .1, 0x24303a, 0x1e2932, 0x2c3a45), APRON = mat(CLOTH, 0, .2, 0x3e4a3c, 0x354034, 0x4a5747), STRAP = mat(CLOTH, 0, .2, 0x5a3c28, 0x4c3220, 0x6a4832), BOOT = mat(CLOTH, 0, .2, 0x2a2420, 0x221d1a, 0x342c28),
      SKIN = mat(ROCK, .1, .5, 0xe6d8d0, 0xdccdc4, 0xf0e4dc), IRONT = mat(METAL, 0, .9, 0x8a929a, 0x78808a, 0x9ca4ac), HAFT = mat(PLANK, 0, .2, 0x6a4a30, 0x5c3f28, 0x785638), BRASSL = mat(METAL, .02, .9, 0xb0843c, 0x9c7434, 0xc0924a), BROW = mat(GLOW, 5, 0, 0xffe2b0);

   // ---------------------------------------------------------------- the great face in the wall

   private static double g(double x, double y, double a, double b) {
      return Math.exp(-(x * x / a / a + y * y / b / b));
   }

   /** How far the face stands out of the wall, in blocks; x from -1 to 1 over its breadth, y over its height. Its left half was never finished. */
   static double face(double x, double y, int bx, int by) {
      double r = x * x + y * y;
      if (r > 1.9) return 0;
      double shawl = r > .92 ? 3.4 * Math.max(0, 1 - Math.pow((Math.sqrt(r) - 1.12) / .26, 2)) + .5 * Math.sin(Math.atan2(x, y) * 14) : 0;
      double d = r < 1 ? 1 + 5.4 * Math.sqrt(1 - r) : 0;
      if (r < 1) {
         double ax = Math.abs(x);
         d += .9 * g(ax - .42, y - .30, .3, .06) - 2.1 * g(ax - .42, y - .13, .2, .1) + 1.5 * g(ax - .42, y - .08, .2, .055) - 1.2 * g(ax - .42, y + .02, .22, .03);
         if (y < .28 && y > -.27) d += (1.1 + 2.2 * (.28 - y) / .55) * Math.exp(-Math.pow(x / (.09 + .08 * (.28 - y)), 2));
         d += 1.1 * g(x, y + .44, .25, .045) + 1.2 * g(x, y + .55, .22, .05) - 1.3 * g(x, y + .495, .3, .022) + 1.2 * g(x, y + .8, .22, .12) + .5 * g(ax - .55, y + .2, .2, .16);
      }
      d = Math.max(d, shawl);
      // where he stopped: rough steps of stone, as the wedges left it
      if (rough(x, y)) d = r < 1.7 ? 3.2 + 3.4 * hash(bx / 3, by / 4, 9) + 1.4 * hash(bx, by / 2, 4) : 0;
      return d;
   }

   private static boolean rough(double x, double y) {
      return x > .52 + .26 * y + .09 * Math.sin(y * 9);
   }

   /** What the face is made of here: lids and lips are drawn in darker salt, or nobody would see them from the way in. */
   static Mat skin(double x, double y) {
      double ax = Math.abs(x), r = Math.hypot(x, y);
      if (rough(x, y)) return S1;
      if (r > .97) return Math.sin(Math.atan2(x, y) * 14) > .3 ? S1 : SALTR;
      if (Math.abs(ax - .42) < .25 && y < .035 + .5 * Math.pow(ax - .42, 2) && y > -.045 + .5 * Math.pow(ax - .42, 2)) return RAW;
      if (Math.abs(ax - .42) < .27 && Math.abs(y - .33 + .5 * Math.pow(ax - .40, 2)) < .04) return SALTD;
      if (Math.abs(x) < .30 - .8 * Math.abs(y + .5) && Math.abs(y + .5) < .1) return Math.abs(y + .5) < .022 ? RAW : SALTD;
      if (Math.abs(ax - .1) < .05 && Math.abs(y + .26) < .035) return SALTD;
      return SALT;
   }

   void cave() {
      for (int x = -42; x <= 42; x++) for (int z = -34; z <= 30; z++) {
         double n = n2(x + 200, z + 200, 9, 3), wall = 27 + 5 * n2(z * 2 + 90, x + 90, 11, 6);
         boolean channel = Math.abs(Math.abs(x + .5) - 9) < 1 && z < 14;
         set(x, -1, z, channel ? VEINS : (Math.floorDiv(x, 3) + Math.floorDiv(z, 2) & 1) == 0 ? PAVE : n > .6 ? PAVED : PAVE);
         int top = (int) (30 + 6 * n2(x + 50, z + 90, 7, 12) - Math.pow(Math.abs(x) / 9.0, 2));
         if (Math.abs(x) >= wall) { for (int y = 0; y < 36; y++) if (Math.abs(x) - wall < 2) set(x, y, z, band(x, y, z)); }
         else for (int y = Math.max(3, top); y < top + 3; y++) set(x, y, z, band(x, y, z));
      }
      // the end wall, and her in it
      for (int x = -34; x <= 34; x++) for (int y = 0; y < 38; y++) {
         double d = face((x + 2.5) / 12, (y - 16.5) / 14.5, x + 60, y);
         int out = (int) Math.round(d);
         for (int k = Math.max(0, out - 2); k <= out; k++) set(x, y, -31 + k, d > 0 ? skin((x + 2.5) / 12, (y - 16.5) / 14.5) : band(x, y, -31));
      }
      // pillars left standing by the miners, lit through
      for (int i = 0; i < 6; i++) { int s = i % 2 * 2 - 1; double px = s * (20 + 2 * hash(i, 1, 1)), pz = -20 + i / 2 * 17; for (int y = 0; y < 34; y++) { double r = 2.2 + 2.6 * Math.pow(Math.abs(y - 13) / 17.0, 2); for (int x = (int) (px - r - 1); x <= px + r + 1; x++) for (int z = (int) (pz - r - 1); z <= pz + r + 1; z++) { double q = Math.hypot(x + .5 - px, z + .5 - pz); if (q < r && q > r - 1.6) set(x, y, z, band(x, y, z)); } } }
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 150; i++) { if (hash(i, 2, 60) < .3 && Math.abs(hash(i, 1, 60) - .46) < .3) continue; double x = -26 + 52 * hash(i, 1, 60), z = -28 + 50 * hash(i, 2, 60), y = 29 - Math.pow(Math.abs(x) / 9, 2), l = 2 + 6 * Math.pow(hash(i, 3, 60), 2); shard(v(x, y + 3, z), v(x + hash(i, 4, 60) - .5, y - l, z), .5 + .7 * hash(i, 5, 60), hash(i, 6, 60) > .72 ? VEINS : S2); }
   }

   static Mat band(int x, int y, int z) {
      double t = y * .55 + 5 * n2(x + 80, z + 80, 13, 21) + 1.6 * n2(x + 80, y * 3 + z + 80, 4, 22), f = t - Math.floor(t / 7) * 7;
      if (n2(x + z + 90, y * 2 + 40, 5, 71) > .80 && f > 2 && f < 5) return VEIN;
      return f < 1.4 ? S3 : f < 3.4 ? S1 : f < 5.2 ? S2 : f < 5.9 ? S4 : S1;
   }

   // ---------------------------------------------------------------- people, 32 high

   /** An ordinary person in salt. hl and hr are where the hands are. Hips at 14, or 8 when sitting. */
   void person(int look, double[] hl, double[] hr, boolean sits, boolean face, double lean, Mat a, Mat b) {
      double hip = sits ? 8.5 : 14, sh = hip + 9.6;
      boolean skirt = look % 2 == 0;
      if (sits) for (int s = -1; s <= 1; s += 2) { limb(v(s * 1.9, hip, 0), v(s * 2.2, hip - .3, 6.4), 3.4, b); limb(v(s * 2.2, hip, 6.2), v(s * 2.2, .6, 6.8), 2.8, b); box(s * 2.2 - 1.4, 0, 5.4, s * 2.2 + 1.4, 1.5, 9.2, b); }
      else if (skirt) for (int i = 0; i < 12; i++) { double q = Math.PI * i / 6, c = Math.cos(q), w = Math.sin(q); bar(v(c * 2.8, hip + 1, w * 2.2), v(c * 5.2, .3, w * 4.8), v(-w, 0, c), 2.9, .8, i % 3 == 0 ? b : a); }
      else for (int s = -1; s <= 1; s += 2) { limb(v(s * 1.8, hip, 0), v(s * 2.2, 1, s * .7), 3.3, b); box(s * 2.2 - 1.5, 0, s * .7 - 1.6, s * 2.2 + 1.5, 1.8, s * .7 + 3, a); }
      double[] neck = v(0, sh + 1, lean);
      bar(v(0, hip - .4, 0), neck, v(1, 0, 0), 6.4, 4.4, a); bar(v(0, hip + 5, lean * .5), neck, v(1, 0, 0), 7.4, 4.8, a);
      bar(v(0, hip - 5 + (sits ? 4 : 0), 3 + (sits ? 2 : 0)), v(0, sh - 1.5, lean + 2.6), v(1, 0, 0), 4.6, .7, b);
      double y = sh + 2;
      box(-2.5, y, lean - 2.4, 2.5, y + 5.6, lean + 2.4, SALT); box(-2, y - 1, lean - 1.4, 2, y + .4, lean + 1.8, SALT);
      if (face) { box(-.45, y + 1.8, lean + 2.3, .45, y + 3.4, lean + 3.2, SALT); for (int s = -1; s <= 1; s += 2) box(s * 1.3 - .5, y + 3, lean + 2.35, s * 1.3 + .5, y + 3.6, lean + 2.55, VEIN); box(-1, y + .8, lean + 2.35, 1, y + 1.15, lean + 2.5, SALTD); }
      if (look % 3 == 0) { box(-3, y + 2.2, lean - 3, 3, y + 6.4, lean + 1.2, b); box(-1.6, y, lean - 3.8, 1.6, y + 4, lean - 2.4, b); }
      else if (look % 3 == 1) { box(-3, y + 4.6, lean - 2.9, 3, y + 6.6, lean + 2.9, b); box(-2.6, y + 4.6, lean + 2.6, 2.6, y + 5.2, lean + 4.6, b); }
      else { box(-2.9, y + 3.4, lean - 2.9, 2.9, y + 6.3, lean + 1.4, a); box(-1.3, y + 5.6, lean - 3.6, 1.3, y + 8, lean - 1, a); }
      double[][] hands = {hr, hl};
      for (int i = 0; i < 2; i++) { int s = i * 2 - 1; double[] o = v(s * 4, sh, lean * .8), h = hands[i], m = mix(o, h, .5); m[1] -= 2; m[0] += s * 1.2; limb(o, m, 2.6, a); limb(m, h, 2.2, a); box(h[0] - 1.1, h[1] - 1.1, h[2] - 1.1, h[0] + 1.1, h[1] + 1.1, h[2] + 1.1, SALT); }
   }

   /** A rough block with somebody half out of it: carved down to {@code y}. */
   void uncut(double y) {
      box(-7, 0, -6, 7, 3, 6.5, RAW);
      for (int i = 0; i < 22; i++) { double q = i * 2.4, h = y * hash(i, 1, 4) * .9, r = 4.6 + 1.6 * hash(i, 2, 4); shard(v(Math.cos(q) * r, h - 2, Math.sin(q) * r), v(Math.cos(q) * (r - 1.6), Math.min(y + 2.5, h + 8 + 4 * hash(i, 3, 4)), Math.sin(q) * (r - 1.6)), 4.6, i % 4 == 0 ? S3 : RAW); }
      box(-5.4, 2, -4.6, 5.4, y - 1, 4.8, RAW);
   }

   // ---------------------------------------------------------------- the Carver: 80 high

   void carver() {
      for (int s = -1; s <= 1; s += 2) {
         limb(v(s * 5, 32, 0), v(s * 7.4, 17, 4 - s * 2), 8, COAT); limb(v(s * 7.4, 18, 4 - s * 2), v(s * 8, 3, -s * 3), 6.6, COAT); box(s * 8 - 4, 0, -s * 3 - 4, s * 8 + 4, 5, -s * 3 + 8, BOOT); box(s * 8 - 4.2, 4.4, -s * 3 - 4.2, s * 8 + 4.2, 6, -s * 3 + 4.4, STRAP);
      }
      bar(v(0, 30, -1), v(0, 50, 1), v(1, 0, 0), 17, 11, COAT); bar(v(0, 46, 0), v(0, 60, 4), v(1, 0, 0), 22, 13, COAT);
      for (int i = 0; i < 11; i++) { double x = -9 + i * 1.8; bar(v(x, 33, -5.4), v(x * 1.35, 12 + 4 * hash(i, 1, 9), -8.6), v(1, 0, 0), 2.4, .8, COAT); }
      // the apron, white with work
      bar(v(0, 57, 11.2), v(0, 34, 7.4), v(1, 0, 0), 13, 1, APRON); for (int i = 0; i < 7; i++) { double x = -7.2 + i * 2.4; bar(v(x, 35, 7.4), v(x * 1.25, 9 + 2 * hash(i, 4, 9), 10.4), v(1, 0, 0), 2.7, .9, i % 3 == 1 ? STRAP : APRON); }
      for (int i = 0; i < 40; i++) { double x = -7 + 14 * hash(i, 1, 31), y = 11 + 40 * hash(i, 2, 31); box(x, y, 8 + (y > 35 ? (y - 35) * .16 : 2.4 - y * .07), x + 1, y + 1, 9.6 + (y > 35 ? (y - 35) * .16 : 2.4 - y * .07), SKIN); }
      box(-10, 31, -7, 10, 35, 8.6, STRAP); disc(v(0, 33, 9), v(0, 0, 1), 2.4, 1, 8, BRASSL);
      for (int i = 0; i < 5; i++) { double x = -8.4 + i * 1.5; limb(v(x, 35, 9), v(x - .4, 25 - i % 2 * 2, 10), .9, i % 2 == 0 ? IRONT : HAFT); }
      bar(v(-9, 60, 8), v(8, 35, 9.4), v(0, 0, 1), 1.2, 2.2, STRAP);
      // salt has grown over his shoulders
      for (int i = 0; i < 46; i++) { double x = -14 + 28 * hash(i, 1, 40), z = -8 + 13 * hash(i, 2, 40), b = 59 - Math.abs(x) * .28; shard(v(x, b - 2, z), v(x * 1.15, b + 3 + 9 * Math.pow(hash(i, 3, 40), 2) * (1 - Math.abs(x) / 20), z - 3), 2.2 + hash(i, 4, 40), hash(i, 5, 40) > .7 ? SALTR : SKIN); }
      // the head: he has given his face away
      box(-5, 60, 2, 5, 73, 12, SKIN); box(-4, 58, 4, 4, 61, 12.6, SKIN); bar(v(0, 73.4, 11.6), v(0, 60, 13), v(1, 0, 0), 7, 1.2, SKIN);
      box(-5.8, 70, 1, 5.8, 75.4, 11.6, STRAP); box(-6.6, 69.4, 1, 6.6, 71, 15, STRAP); box(-4.6, 75, 2, 4.6, 77, 10, STRAP);
      box(-2.2, 71, 12.6, 2.2, 76, 14.8, BRASSL); disc(v(0, 73.6, 15.2), v(0, 0, 1), 1.9, 1, 8, BROW);
      for (int i = 0; i < 17; i++) { double x = -4.6 + 9.2 * i / 16, l = 6 + 10 * Math.exp(-x * x / 9) * (.7 + .5 * hash(i, 1, 50)); shard(v(x, 62.6, 11 + hash(i, 2, 50) * 2), v(x * .7, 62 - l, 14 + hash(i, 2, 50) * 2), 1.7, i % 3 == 0 ? SALTR : SKIN); }
      // two spare hands of salt on a frame at his back
      for (int s = -1; s <= 1; s += 2) {
         limb(v(s * 5, 44, -7), v(s * 11, 70, -12), 1.6, HAFT); limb(v(s * 11, 70, -12), v(s * 22, 79, -7), 1.4, HAFT); disc(v(s * 11, 70, -12), v(0, 0, 1), 1.9, 2.4, 7, BRASSL);
         double[] h = v(s * 24, 80, -5); box(h[0] - 2.6, h[1] - 3, h[2] - 1.4, h[0] + 2.6, h[1] + 3, h[2] + 1.4, SALT); for (int f = 0; f < 4; f++) { double[] k = v(h[0] - 2.2 + f * 1.45, h[1] + 6 - Math.abs(f - 1.5) * .6, h[2] + 1.6); limb(v(h[0] - 2.2 + f * 1.45, h[1] + 2.6, h[2]), k, 1.2, SALT); limb(k, v(k[0], k[1] + .4, k[2] + 3.2), 1.1, SALT); }
         limb(v(h[0] - s * 2.4, h[1] - 1, h[2]), v(h[0] - s * 4.6, h[1] + 1.4, h[2] + 2.6), 1.3, SALT);
      }
      // the right hand lifts the mallet, the left sets the chisel
      limb(v(-11, 57, 3), v(-21, 60, -1), 7.6, COAT); limb(v(-21, 60, -1), v(-22, 74, 7), 6, COAT); box(-24.6, 72, 4.6, -19.4, 77, 9.8, SKIN);
      limb(v(-22.6, 69, 8), v(-19, 93, 4), 2, HAFT); bar(v(-29, 91, 5.6), v(-9, 94, 2.8), v(0, 0, 1), 9.4, 9.4, HAFT); for (int s = 0; s < 2; s++) { double q = s == 0 ? .1 : .84; bar(mix(v(-29, 91, 5.6), v(-9, 94, 2.8), q), mix(v(-29, 91, 5.6), v(-9, 94, 2.8), q + .08), v(0, 0, 1), 10.4, 10.4, IRONT); }
      limb(v(11, 57, 4), v(19, 46, 10), 7.6, COAT); limb(v(19, 46, 10), v(22, 45, 20), 6, COAT); box(19.4, 42.6, 18, 24.6, 47.6, 23.4, SKIN);
      limb(v(16, 53, 15), v(29, 36, 30), 2.4, IRONT); bar(v(28, 37.4, 28.8), v(32.4, 31.6, 34), v(0, 1, 0), .9, 4.2, IRONT); limb(v(15.4, 53.8, 14.3), v(17.4, 51.2, 16.6), 3.2, HAFT);
   }

   void scene() {
      cave();
      at(4.4, 0, -4, 6, 1.62); carver();
      // the one he works on: carved to the waist, no face yet
      at(10, 0, -.4, -36, 2.1); person(0, v(6, 17, 5), v(-6, 18, 6), false, false, .4, SALT, SALTR); uncut(12);
      // the street of the ordinary: at a tub, with a hoop, at dice, mending
      at(-10.6, 0, 7.4, 58, 1.9); person(3, v(2.4, 15, 8), v(-2.4, 16, 8), false, true, 2.4, SALTR, SALT); for (int i = 0; i < 12; i++) { double q = Math.PI * i / 6; bar(v(Math.cos(q) * 4.6, 0, 10.6 + Math.sin(q) * 4.6), v(Math.cos(q) * 5.6, 9, 10.6 + Math.sin(q) * 5.6), v(-Math.sin(q), 0, Math.cos(q)), 3, 1, SALTD); } box(-4, 7, 7, 4, 8, 14, SALT);
      at(-13.5, 0, 1, 70, 1.9); person(5, v(5, 26, 3), v(-5, 26, 3), false, true, 0, SALT, SALTR); bar(v(-13, 27, 4), v(13, 27, 4), v(0, 0, 1), .6, .6, SALTD); for (int i = 0; i < 9; i++) bar(v(-11 + i * 2.6, 27, 4), v(-11 + i * 2.6, 12 + 2 * hash(i, 1, 2), 4 + Math.sin(i) * .8), v(1, 0, 0), 2.7, .4, SALT);
      at(15.6, 0, 7.6, -64, 1.9); person(1, v(2, 13, 9), v(-3, 14, 9), true, true, 1, SALTR, SALT); box(-4, 0, -4, 4, 5.4, 3, S3); box(-6, 0, 11, 6, 9, 20, SALTD); box(-1, 9, 14, 0, 10, 15, SALT); box(2, 9, 16, 3, 10, 17, SALT);
      at(18.6, 0, 5.4, 118, 1.9); person(4, v(3, 14, 9), v(-2, 12, 9), true, true, 1.4, SALT, SALTR); box(-4, 0, -4, 4, 5.4, 3, S3);
      at(13.6, 0, -5, -30, 1.9); person(2, v(8, 12, 3), v(-5, 16, 6), false, false, .2, SALTR, SALT); at(16.4, 0, -4.2, -30, 1.25); person(5, v(3, 20, 5), v(-7, 19, 2), false, false, 0, SALT, SALTR);
      at(-15.8, 0, -7, 40, 2); uncut(24); at(-11.6, 0, -13, 20, 2); person(3, v(5, 18, 5), v(-5, 18, 5), false, false, 0, SALT, SALTR); uncut(17); at(10.6, 0, -15, -20, 2); uncut(26);
      for (int i = 0; i < 16; i++) { int s = i % 2 * 2 - 1; double z = -24 + i / 2 * 3.1; at(s * (23.4 + hash(i, 1, 8)), 0, z, -s * 80, 1.8); person(i, v(4, 14 + 8 * hash(i, 2, 8), 6), v(-4, 14 + 8 * hash(i, 3, 8), 6), i % 5 == 2, false, 1, i % 3 == 0 ? SALTR : SALT, SALTR); }
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 170; i++) { double q = hash(i, 1, 33) * 6.28, r = 1 + 5 * Math.pow(hash(i, 2, 33), 1.5); double x = 9.2 + Math.cos(q) * r, z = .4 + Math.sin(q) * r, s = .08 + .2 * hash(i, 3, 33); box(x, 0, z, x + s * 1.6, s, z + s, i % 3 == 0 ? S3 : SALT); }
      for (int i = 0; i < 26; i++) { double x = 9.5 + (hash(i, 1, 34) - .5) * 3, y = 3.4 + (hash(i, 2, 34) - .3) * 2.6, z = .2 + (hash(i, 3, 34) - .5) * 3; box(x, y, z, x + .12, y + .12, z + .12, VEIN); }
      hunterAt(-1.6, 0, 11, -24);
      light(-21, 27, -20, 0xffd0c0, 380, 2); light(20, 5, -22, 0xff8a78, 70, 4);
      light(-17, 8, 7, 0xff9a84, 70, 4); light(18, 7, 4, 0xffa890, 60, 4); light(9, 5.2, 3.6, 0xffe0b0, 16, .7); light(0, 20, 14, 0xffb8a8, 90, 8); light(-7, 5, 15, 0x9fd0e0, 22, 2);
   }

   public static void main(String[] a) throws Exception {
      double k = Double.parseDouble(a[1]);
      GateConceptC2 c = new GateConceptC2();
      c.scene();
      c.heaven = d -> v(.06, .02, .025);
      c.eye = v(-1.2, 2.1, 20.5); c.look = v(.2, 9.4, -6); c.fov = 62;
      c.ambient = rgb(0xb06a64); for (int i = 0; i < 3; i++) c.ambient[i] *= .36;
      c.fog = v(.20, .08, .08); c.fogDepth = 130; c.exposure = 1.0; c.gloss = .2;
      c.render(new File(a[0]), (int) (1600 * k), (int) (1000 * k), Integer.parseInt(a[2]));
   }
}
