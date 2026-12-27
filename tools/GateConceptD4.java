import java.io.File;

/**
 * Concept art for gate d4, the Glass Dunes, and its Lord, Vorrum (docs/gates/d4-glass-dunes.md). The bodies are GateD4Bodies' own.
 * Build and run: javac -d <tmp> tools/BossConcept.java tools/GateConcept.java tools/GateConceptD4.java
 * java -cp <tmp> GateConceptD4 docs/shots/gates/worlds <scale> <samples>
 */
public class GateConceptD4 extends GateConcept {
   static final Mat FLOOR = mat(TILE, .03, 1, 0x3f9a72, 0x3a916b, 0x46a37a), FLOORL = mat(GLOW, .3, 0, 0x7fd8b0, 0x74cca6), THICKM = mat(TILE, 0, 1, 0x1c5a40, 0x18503a), CRUST = mat(CRYSTAL, .06, 1, 0x86c8a0, 0x7abc94, 0x94d4ac), WAVE = mat(CRYSTAL, .03, 1, 0x4cb088, 0x3f9e78, 0x62c49c), WAVEL = mat(CRYSTAL, .08, 1, 0xa8f0cc, 0x94e4be),
      DUST = mat(ROCK, 0, .05, 0xd8c48c, 0xccb77f, 0xe2d09c), HAZE = mat(GLOW, .8, 0, 0xc8dcc0);
   static final Mat HIDE = mat(CLOTH, 0, .1, 0x4a4234, 0x40392d, 0x564d3d), SANDY = mat(ROCK, 0, .05, 0xb49a6c, 0xa58b5e, 0xc2a97c), PALEB = mat(CLOTH, 0, .1, 0xcbbd98, 0xbcae8a, 0xd8cba8),
      PLATE = mat(CRYSTAL, .05, 1, 0x2f8a60, 0x24704c, 0x43a878, 0x1d5c3f), PLATEL = mat(CRYSTAL, .12, 1, 0x86dcb0, 0x6cc89a, 0xa4ecc8), CLAW = mat(CRYSTAL, .03, 1, 0xa4dcc0, 0x8ccfae, 0xbcead2),
      FULG = mat(ROCK, 0, .1, 0xb8ad98, 0xa69a84, 0xc8beaa), FULGD = mat(ROCK, 0, .1, 0x7e7462, 0x706654, 0x8c8270), BOLTG = mat(GLOW, 6, 0, 0xd8fbff), SPARK = mat(GLOW, 3, 0, 0x9af0e4, 0xb8f8ee),
      FLESH = mat(CLOTH, .04, .4, 0xb0707a, 0x9e616c, 0xc28089), INKY = mat(CLOTH, 0, .1, 0x1d231f, 0x171c19), FOX = mat(CRYSTAL, .1, 1, 0xa8e0c2, 0x90d0b0, 0xc4f0d8), FOXD = mat(CRYSTAL, .05, 1, 0x4c9c78, 0x3f8868, 0x5cb08a),
      RAY = mat(ROCK, 0, .2, 0xc09c62, 0xb08c54, 0xd0ad74), RAYD = mat(ROCK, 0, .1, 0x7c6440, 0x6e5836, 0x8a724c), ORYX = mat(CRYSTAL, .06, 1, 0xd4e8d4, 0xc2dcc6, 0xe6f4e4), ORYXD = mat(CRYSTAL, .02, .9, 0x24463a, 0x1c3a30, 0x2e5446);


   // ---------------------------------------------------------------- Vorrum
   void plates(double y, double z, double r, double len, double lift, int across, double arc, int seed) {
      for (int i = 0; i < across; i++) {
         double a = Math.toRadians(-arc + 2 * arc * i / (across - 1)), sn = Math.sin(a), cs = Math.cos(a);
         double wide = 2 * Math.toRadians(arc) * r / (across - 1) * .98, more = 1.6 * hash(seed, i, 3);
         double[] from = v(sn * r, y + cs * r, z + len * .5), to = v(sn * (r + lift + more), y + cs * (r + lift + more), z - len * .62);
         bar(from, to, v(cs, -sn, 0), wide, 2.6, (i + seed) % 4 == 0 ? PLATEL : PLATE);
         // the thin bright edge that catches the light
         bar(mix(from, to, .9), mix(from, to, 1.03), v(cs, -sn, 0), wide * .92, 3, PLATEL);
      }
   }
   void tube(double[] a, double[] b, double wide, int parts, double bend, int seed, Mat m, Mat in) {
      double[] last = a;
      for (int i = 1; i <= parts; i++) {
         double t = i / (double)parts, q = i == parts ? 0 : bend;
         double[] p = mix(a, b, t);
         p = v(p[0] + (hash(seed, i, 1) - .5) * q, p[1] + (hash(seed, i, 2) - .5) * q * .5, p[2] + (hash(seed, i, 3) - .5) * q);
         double w = wide * (1.05 - .6 * t);
         limb(last, p, w, (i + seed) % 3 == 0 ? FULGD : m);
         box(p[0] - w * .62, p[1] - w * .55, p[2] - w * .62, p[0] + w * .62, p[1] + w * .55, p[2] + w * .62, m);
         if (in != null && i % 2 == 0) {
            limb(v(last[0], last[1], last[2] + w * .5), v(p[0], p[1], p[2] + w * .5), w * .24, in);
         }
         last = p;
      }
   }
   void vorrum(double open) {
      double[][] trunk = {{-34, 30, 15}, {-26, 32, 18.4}, {-17, 34, 20}, {-8, 35.4, 20.6}, {1, 36.4, 20.4}};
      for (double[] q : trunk) {
         disc(v(0, q[1], q[0]), v(0, .06, 1), q[2], 10, 6, HIDE);
         disc(v(0, q[1] - 5, q[0]), v(0, .02, 1), q[2] * .8, 9.4, 5, PALEB);
      }
      for (int i = 0; i < 5; i++) {
         plates(31 + i * 1.5, -35 + i * 9, 16.6 + (i < 2 ? i * 2 : 4.6), 11, 3.4, 7, 76, i * 3 + 1);
      }
      for (int i = 0; i < 9; i++) {
         double z = -34 + i * 4.4, k = (i & 1) * 2 - 1;
         box(k * 12 - 2, 13.4 + Math.abs(i - 4) * .5, z, k * 12 + 2, 17, z + 3.4, SANDY);
      }
      for (int i = 0; i < 4; i++) {
         ring(v(0, 31.6 + i * 1.5, -30.4 + i * 9), v(0, .05, 1), 18.6 + (i == 0 ? 0 : 2), 1, 1.4, 14, SPARK, .3);
      }
      for (int k = -1; k <= 1; k += 2) {
         limb(v(k * 13, 28, -24), v(k * 20, 15, -16), 13, HIDE);
         bar(v(k * 17, 33, -25), v(k * 24, 19, -17), v(0, 0, 1), 15, 2.4, PLATE);
         limb(v(k * 20, 15, -16), v(k * 20, 4, -22), 9.4, HIDE);
         box(k * 20 - 6, 0, -27, k * 20 + 6, 4.6, -12, SANDY);
         for (int f = -1; f <= 1; f++) {
            shard(v(k * 20 + f * 4, 3, -13), v(k * 20 + f * 5, 0, -5), 3, CLAW);
         }
      }
      // the forequarters: all shoulder
      double[][] fore = {{8, 38, 22.4}, {17, 39, 23}, {26, 37.4, 20.6}, {34, 34.6, 16.6}};
      for (double[] q : fore) {
         disc(v(0, q[1], q[0]), v(0, -.08, 1), q[2], 10.4, 6, HIDE);
         disc(v(0, q[1] - 6, q[0]), v(0, -.08, 1), q[2] * .8, 9.6, 5, PALEB);
      }
      plates(38, 11, 24, 12, 3.8, 7, 72, 20);
      plates(39, 20, 24.4, 12, 4, 7, 70, 24);
      plates(37.4, 29, 21.6, 12, 3.8, 6, 66, 29);
      for (int i = 0; i < 7; i++) {
         double a = Math.toRadians(-52 + i * 17);
         shard(v(Math.sin(a) * 23, 38 + Math.cos(a) * 23, 16), v(Math.sin(a) * 33, 38 + Math.cos(a) * 33, 6 - 3 * hash(i, 4, 4)), 5, i % 2 == 0 ? PLATEL : PLATE);
      }
      ring(v(0, 38.6, 14.6), v(0, -.05, 1), 24.4, 1, 1.4, 16, SPARK, .25);
      ring(v(0, 38.2, 24.4), v(0, -.05, 1), 23.2, 1, 1.4, 16, SPARK, .25);
      for (int k = -1; k <= 1; k += 2) {
         limb(v(k * 7, 21, 30), v(k * 4, 26, 41), 2, SPARK);
         limb(v(k * 11, 24, 26), v(k * 8, 29, 38), 1.4, SPARK);
      }
      // the spades it digs with
      for (int k = -1; k <= 1; k += 2) {
         limb(v(k * 16, 42, 19), v(k * 30, 27, 26), 17, HIDE);
         bar(v(k * 23, 50, 18), v(k * 37, 31, 26), v(0, 0, 1), 20, 3, PLATE);
         bar(v(k * 27, 50, 20), v(k * 38, 35, 26), v(0, 0, 1), 12, 3.4, PLATEL);
         bar(v(k * 34, 33, 28), v(k * 38, 23, 30), v(0, 0, 1), 15, 2.6, PLATE);
         limb(v(k * 30, 27, 27), v(k * 29, 10, 36), 14, HIDE);
         box(k * 29 - 11, 0, 29, k * 29 + 11, 11, 46, SANDY);
         box(k * 29 - 12.4, 7, 31, k * 29 + 12.4, 13, 45, PLATE);
         for (int f = 0; f < 5; f++) {
            double x = k * 29 + (f - 2) * 5, out = 66 - Math.abs(f - 2) * 3.4;
            bar(v(x, 6, 42), v(x + (f - 2) * .9, 5, 54), v(1, 0, 0), 4.4, 5.6, CLAW);
            shard(v(x + (f - 2) * .8, 5.4, 52), v(x + (f - 2) * 1.6, .4, out), 4.4, CLAW);
         }
      }
      // no eyes: a brow of glass, and a snout that opens as a flower does
      double[][] neck = {{40, 34, 14}, {47, 33, 12.6}, {54, 31.6, 10.8}, {60, 30.4, 9.2}};
      for (double[] q : neck) {
         disc(v(0, q[1], q[0]), v(0, -.18, 1), q[2], 8, 5, HIDE);
      }
      plates(34, 43, 14.8, 9, 2.4, 5, 62, 40);
      plates(32.4, 51, 12.8, 9, 2.2, 5, 60, 44);
      bar(v(0, 44.6, 50), v(0, 38.6, 63), v(1, 0, 0), 11, 3, PLATEL);
      for (int k = -1; k <= 1; k += 2) {
         shard(v(k * 9, 41, 46), v(k * 18, 50, 33), 4.4, PLATEL);
         shard(v(k * 11, 35, 47), v(k * 22, 38, 35), 3.6, PLATE);
         for (int i = 0; i < 3; i++) {
            limb(v(k * 8, 30 + i * 2, 58), v(k * (15 + i * 2), 27 + i * 4, 64 + i), .7, PALEB);
         }
      }
      ring(v(0, 31.4, 57.4), v(0, -.18, 1), 10.8, 1, 1.6, 11, SPARK, .2);
      ring(v(0, 33.2, 48), v(0, -.18, 1), 13.8, .9, 1.4, 12, SPARK, .35);
      disc(v(0, 29.6, 62), v(0, -.18, 1), 6.4, 2, 5, BOLTG);
      shard(v(0, 29.6, 62), v(0, 28, 79), 5, BOLTG);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI / 4 + i * Math.PI / 2, x = Math.cos(a), y = Math.sin(a);
         double k0 = 7.6 + 6 * open, t0 = 1.2 + 24 * open;
         double[] foot = v(x * 7, 29.8 + y * 7, 61), knee = v(x * k0, 28.8 + y * k0, 71 - open), tip = v(x * t0, 26.8 + y * t0, 86 - 9 * open);
         double[] across = v(-y, x, 0);
         bar(foot, knee, across, 11.4, 4, HIDE);
         bar(knee, mix(knee, tip, .62), across, 9, 3.6, HIDE);
         bar(mix(knee, tip, .5), tip, across, 5, 3, HIDE);
         double[] o = v(x * 2, y * 2, 0);
         bar(v(foot[0] + o[0], foot[1] + o[1], foot[2]), v(knee[0] + o[0], knee[1] + o[1], knee[2] + 3), across, 7, 1.6, PLATE);
         bar(v(foot[0] - o[0], foot[1] - o[1], foot[2]), v(knee[0] - o[0], knee[1] - o[1], knee[2]), across, 9, 1, FLESH);
         bar(v(knee[0] - o[0], knee[1] - o[1], knee[2]), v(tip[0] - o[0] * .4, tip[1] - o[1] * .4, tip[2] - 4), across, 5.6, 1, FLESH);
         for (int k = 0; k < 4; k++) {
            double[] p = mix(knee, tip, k * .22);
            shard(v(p[0] - o[0], p[1] - o[1], p[2]), v(p[0] - x * 6.4, p[1] - y * 6.4, p[2] + 2), 1.5, CLAW);
         }
      }
      // the tail, and what the lightning left at the end of it
      double[][] tail = {{0, 30, -36, 13}, {0, 25, -54, 10.4}, {0, 18.6, -71, 8}, {0, 13, -87, 6}};
      for (int i = 0; i < 3; i++) {
         double[] a = tail[i], b = tail[i + 1];
         for (int k = 0; k < 3; k++) {
            double t = (k + .4) / 3;
            disc(v(0, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t), v(0, .32, 1), a[3] + (b[3] - a[3]) * t, 7.4, 5, k == 1 ? PALEB : HIDE);
         }
         for (int k = 0; k < 2; k++) {
            double t = (k + .5) / 2;
            plates(a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t, a[3] + (b[3] - a[3]) * t + 1.2, 10, 2.8, 4, 58, 50 + i * 5 + k);
         }
      }
      for (int i = 0; i < 9; i++) {
         double a = i * 2.4, r = 6 + 6 * hash(i, 6, 6);
         tube(v(0, 13, -84), v(Math.cos(a) * r * 1.7, 14 + Math.sin(a) * r * 1.5, -92 - 9 * hash(i, 7, 6)), 4.6, 3, 3, 70 + i, FULG, null);
      }
      disc(v(0, 13, -90), v(0, 0, 1), 4, 5, 4, BOLTG);
      ring(v(0, 20.6, -66), v(0, .3, 1), 10, .9, 1.2, 9, SPARK, .3);
      // where it went in: a tree of fused sand, still standing in its back
      double[][] ends = {{4, 82, -2}, {15, 102, -12}, {-9, 97, -6}, {22, 88, -20}, {-20, 87, -16}, {6, 112, -22}, {-4, 106, -26}};
      tube(v(3, 56, 8), v(ends[0][0], ends[0][1], ends[0][2]), 9.4, 4, 4, 80, FULG, null);
      for (int i = 1; i < ends.length; i++) {
         double[] from = i < 3 ? v(4, 80, -2) : i == 3 || i == 5 ? v(10, 92, -7) : v(-4, 90, -4);
         tube(from, v(ends[i][0], ends[i][1], ends[i][2]), 6, 4, 4.6, 80 + i, FULG, null);
         shard(v(ends[i][0], ends[i][1] - 1, ends[i][2]), v(ends[i][0] * 1.16, ends[i][1] + 8, ends[i][2] - 4), 3, PLATEL);
      }
      tube(v(-8, 57, 2), v(-17, 72, -6), 5.4, 3, 3, 91, FULG, null);
      tube(v(12, 56, 14), v(23, 68, 10), 5, 3, 3, 92, FULG, null);
      double[][] fire = {{4, 60, 13}, {1, 68, 9.6}, {5.4, 76, 5}, {3.6, 83, 2.6}, {9, 91, -2}, {12, 98, -6}};
      for (int i = 0; i + 1 < fire.length; i++) {
         limb(fire[i], fire[i + 1], 1.7, BOLTG);
      }
      limb(fire[3], v(-3, 90, -.4), 1.4, BOLTG);
      limb(v(-3, 90, -.4), v(-7.6, 96, -2.4), 1.2, BOLTG);
   }
   // ---------------------------------------------------------------- the Chimefox
   void fox() {
      bar(v(0, 11.4, -6.4), v(0, 12.2, 1), v(1, 0, 0), 5, 5.4, FOX);
      bar(v(0, 12, -1), v(0, 12.6, 6.6), v(1, 0, 0), 6, 6.8, FOX);
      bar(v(0, 15.2, -6), v(0, 16, 5.6), v(1, 0, 0), 3, 1, FOXD);
      for (int k = -1; k <= 1; k += 2) {
         shard(v(k * 2.4, 13.6, 5), v(k * 4, 14.6, -1), 3, FOXD);
         shard(v(k * 2, 12, -3), v(k * 3.4, 13.4, -8), 3, FOXD);
      }
      for (int i = 0; i < 4; i++) {
         shard(v((i - 1.5) * 1.2, 12, 6.4), v((i - 1.5) * 1.8, 8 - (i & 1), 8), 1.6, CLAW);
      }
      box(-2.8, 11.4, 1, 2.8, 12.4, 4, SPARK);
      limb(v(0, 13, 5), v(0, 17, 9), 4, FOX);
      box(-2.8, 15.4, 7, 2.8, 20, 12, FOX);
      bar(v(0, 17.6, 11), v(0, 16.4, 17), v(1, 0, 0), 2.6, 2.2, FOX);
      bar(v(0, 19.9, 8), v(0, 18.2, 14), v(1, 0, 0), 2, .8, FOXD);
      box(-.7, 16.4, 16.6, .7, 17.6, 17.6, INKY);
      for (int k = -1; k <= 1; k += 2) {
         box(k * 2.2 - .7, 17.6, 11.4, k * 2.2 + .7, 18.8, 12.5, BOLTG);
         shard(v(k * 2.4, 17, 9), v(k * 5, 14, 7), 2, FOXD);
         bar(v(k * 2.4, 19, 8.4), v(k * 5.2, 26, 8), v(1, .4 * k, 0), 5, .9, FOX);
         bar(v(k * 4.6, 25, 8), v(k * 7, 31.4, 7.6), v(1, .4 * k, 0), 3, .8, FOX);
         bar(v(k * 2.6, 20, 8.9), v(k * 5.8, 28, 8.6), v(1, .4 * k, 0), 2, .5, PLATEL);
      }
      bar(v(0, 15.9, 10.6), v(0, 15.4, 16), v(1, 0, 0), 2.2, .9, FOXD);
      for (int f = -1; f <= 1; f += 2) {
         for (int k = -1; k <= 1; k += 2) {
            double z = f * 5;
            limb(v(k * 2, 12, z), v(k * 2.3, 6.4, z - f * 1.6), f < 0 ? 3.2 : 2.4, FOX);
            limb(v(k * 2.3, 6.8, z - f * 1.6), v(k * 2.4, .8, z), 1.5, FOXD);
            box(k * 2.4 - 1.1, 0, z - 1, k * 2.4 + 1.1, 1.3, z + 1.9, FOX);
         }
      }
      limb(v(0, 12.4, -6), v(0, 13.6, -12), 2.6, FOX);
      limb(v(0, 13.6, -11.4), v(0, 15.6, -18), 4.2, FOX);
      shard(v(0, 15, -16), v(0, 18.6, -25), 3.6, CLAW);
   }
   // ---------------------------------------------------------------- the Dune Skate
   void skate() {
      bar(v(0, 5, -13), v(0, 5.4, 9), v(1, 0, 0), 12, 5, RAY);
      bar(v(0, 4.8, 6), v(0, 4.4, 17), v(1, 0, 0), 8, 3.6, RAY);
      shard(v(0, 4.6, 14), v(0, 3.8, 23), 5, PLATE);
      bar(v(0, 2.2, -12), v(0, 2.2, 14), v(1, 0, 0), 10, 1, PALEB);
      for (int i = 0; i < 7; i++) {
         shard(v(0, 7, 8 - i * 3.4), v(0, 11 - i * .4, 4 - i * 3.4), 2.4, i % 2 == 0 ? PLATEL : PLATE);
      }
      for (int k = -1; k <= 1; k += 2) {
         box(k * 4.4 - 1.4, 6.6, 7, k * 4.4 + 1.4, 9, 11, RAYD);
         for (int i = 0; i < 3; i++) {
            box(k * 3.2 - 1.4, 1.4, 3 - i * 3, k * 3.2 + 1.4, 1.8, 4 - i * 3, INKY);
         }
         shard(v(k * 3, 5, 14), v(k * 6.6, 4, 24), 2.6, RAYD);
         for (int i = 0; i < 5; i++) {
            // ribs of the wing, longest in the middle
            double z = 11 - i * 5.4, z2 = 6 - i * 3.6;
            bar(v(k * 5, 5.2, z), v(k * 17, 5, z2), v(0, 0, 1), 6.2, 3 - i * .2, i % 2 == 0 ? RAY : RAYD);
         }
         bar(v(k * 5, 5.8, 13.4), v(k * 17, 5.4, 8), v(0, 0, 1), 2, 3.4, PLATE);
         bar(v(k * 6, 3.4, 0), v(k * 17, 3.6, -1), v(0, 0, 1), 18, .8, PALEB);
         for (int i = 0; i < 4; i++) {
            double z = 5.4 - i * 4;
            bar(v(k * 16, 5, z), v(k * (29 - i * 1.6), 4.8, -4 - i * 1.4), v(0, 0, 1), 5, 2 - i * .2, i % 2 == 0 ? RAYD : RAY);
         }
         bar(v(k * 16, 5.4, 8.4), v(k * 30, 4.8, -3), v(0, 0, 1), 1.8, 2.4, PLATEL);
      }
      for (int k = -1; k <= 1; k += 2) {
         box(k * 4.4 - 1, 7.4, 9.6, k * 4.4 + 1, 8.6, 11.6, BOLTG);
         limb(v(k * 2.6, 7.7, 6), v(k * 5.4, 7.4, -8), .8, SPARK);
      }
      for (int i = 0; i < 3; i++) {
         double z = -12 - i * 12;
         limb(v(0, 5, z + 1), v(0, 5, z - 12), 3.4 - i * .8, i == 1 ? RAYD : RAY);
         shard(v(0, 6, z - 4), v(0, 9.4, z - 9), 1.8, PLATE);
      }
      shard(v(0, 5, -46), v(0, 6, -60), 3, CLAW);
      shard(v(0, 5, -45), v(3.6, 7, -52), 1.6, PLATEL);
      shard(v(0, 5, -45), v(-3.6, 7, -52), 1.6, PLATEL);
   }

   /** Tips everything made since {@code from} about a line across, at this place: its front goes up. */
   void rear(int from, double y, double z, double deg) {
      double c = Math.cos(Math.toRadians(deg)), q = Math.sin(Math.toRadians(deg));
      for (int i = from; i < boxes.size(); i++) {
         Box b = boxes.get(i);
         double dy = b.cy - y, dz = b.cz - z;
         b.cy = y + dy * c + dz * q; b.cz = z - dy * q + dz * c;
         for (int k = 0; k < 3; k++) { double ry = b.r[k * 3 + 1], rz = b.r[k * 3 + 2]; b.r[k * 3 + 1] = ry * c + rz * q; b.r[k * 3 + 2] = -ry * q + rz * c; }
         double[] m = {b.cx, b.cy, b.cz}, h = {b.hx, b.hy, b.hz};
         for (int k = 0; k < 3; k++) { double e = Math.abs(b.r[k]) * h[0] + Math.abs(b.r[3 + k]) * h[1] + Math.abs(b.r[6 + k]) * h[2]; b.lo[k] = m[k] - e; b.hi[k] = m[k] + e; }
      }
   }

   static double dune(int x, int z) {
      double d = Math.max((z > -12 ? Math.abs(x) : Math.hypot(x, (z + 12) * 1.05)) - 25, 0);
      if (d <= 0) return Math.hypot(x - 2, z + 3.5) < 4.2 + 1.4 * hash(x, 2, z) ? Double.NaN : 0;
      double w = n2(x * .6 + z * .8, z * .5 - x * .25, 13, 5), e = n2(x, z, 30, 8);
      return Math.floor(Math.min(d * .62, 5 + 17 * w * e + d * .05));
   }

   /** A wave of sand that was glass before it broke: its foot at x, z, running along the turn, curling over. */
   void wave(double x, double z, double turn, double len, double high, int seed) {
      blocksAt(x, 0, z, turn);
      int parts = (int) (len / 1.1);
      for (int i = 0; i < parts; i++) {
         double u = (i + .5) / parts, h = high * (Math.sin(Math.PI * Math.min(1, u * 1.15)) * .75 + .25) * (.9 + .2 * hash(i / 2, seed, 1)), px = -len / 2 + u * len;
         double[] last = null;
         for (int k = 0; k <= 11; k++) {
            // up the back, over the top, and a lip that hangs
            double a = Math.PI * 1.3 * k / 11;
            double[] p = v(px + (hash(i, k, seed) - .5) * .3, h * .5 * (1 - Math.cos(a)), h * .42 * (-Math.sin(a) * .55 + (a > 1.2 ? (a - 1.2) * .52 : 0)));
            if (last != null) bar(last, p, v(1, 0, 0), 1.25, Math.max(.3, 1.6 - k * .12), k > 8 ? WAVEL : (i + k) % 7 == 0 ? CRUST : WAVE);
            last = p;
         }
         if (hash(i, 9, seed) > .35) shard(last, v(last[0], last[1] - 1 - 2.4 * hash(i, 8, seed), last[2] + .3), .5, WAVEL);
      }
      blocksAt(0, 0, 0, 0);
   }

   void dunes() {
      land(-90, 90, -120, 30, GateConceptD4::dune, (x, z, y) -> {
         double h = dune(x, z);
         if (h == 0) { double v = Math.abs(n2(x + 60, z, 6, 12) - .5); return v < .018 ? FLOORL : Math.hypot(x + 11, z + 11) < 3.2 ? THICKM : FLOOR; }
         return y > 0 ? DUST : n2(x, z, 7, 14) > .42 ? CRUST : DUST;
      });
      wave(-27, -17, 62, 30, 15, 1); wave(29, -20, -66, 30, 17, 2); wave(-44, -52, 20, 40, 22, 3); wave(48, -58, -24, 44, 24, 4);
      // the last bolt of the storm, where it came down: it is still standing
      double[][] p = {{-6, 0}, {-3, 9}, {-8, 17}, {-3, 26}, {-7, 35}, {-1, 45}, {-5, 56}, {2, 70}};
      for (int i = 0; i + 1 < p.length; i++) {
         tube(v(p[i][0], p[i][1], -48), v(p[i + 1][0], p[i + 1][1], -48), 5.4 - i * .5, 4, 2, 200 + i, FULG, null);
         limb(v(p[i][0], p[i][1], -45), v(p[i + 1][0], p[i + 1][1], -45.2), .5, SPARK);
         int s = (i & 1) * 2 - 1;
         tube(v(p[i + 1][0], p[i + 1][1], -48), v(p[i + 1][0] + s * (9 + 5 * hash(i, 3, 3)), p[i + 1][1] - 6 + 8 * hash(i, 4, 3), -47), 2.4, 5, 2.4, 220 + i, FULG, null);
      }
      for (int i = 0; i < 9; i++) { double a = i * .7; tube(v(-6, 1, -48), v(-6 + Math.cos(a) * 11, .4, -48 + Math.sin(a) * 9), 2.6, 4, 2, 240 + i, FULGD, null); }
      // the floor, broken upwards
      for (int i = 0; i < 46; i++) {
         double a = i * 2.4, r = 3.6 + 3.4 * hash(i, 1, 21), x = 2 + Math.cos(a) * r, z = -3.5 + Math.sin(a) * r, y = 5.4 * hash(i, 2, 21) * hash(i, 5, 21), w = .3 + .8 * hash(i, 3, 21);
         double[] c = v(x, y + .3, z), n = norm(v(hash(i, 6, 21) - .5, hash(i, 7, 21) - .3, hash(i, 8, 21) - .5));
         bar(v(c[0] - n[0] * w, c[1] - n[1] * w, c[2] - n[2] * w), v(c[0] + n[0] * w, c[1] + n[1] * w, c[2] + n[2] * w), v(n[2], 0, -n[0] + .01), w * 1.3, .16, i % 3 == 0 ? WAVEL : WAVE);
      }
      for (int i = 0; i < 16; i++) { double a = Math.PI * 2 * i / 16, l = 5 + 5 * hash(i, 1, 31); double[] last = v(2 + Math.cos(a) * 4, .03, -3.5 + Math.sin(a) * 4); for (int k = 1; k <= 3; k++) { double b = a + (hash(i, k, 32) - .5) * .5, r = 4 + l * k / 3; double[] q = v(2 + Math.cos(b) * r, .03, -3.5 + Math.sin(b) * r); limb(last, q, .1, HAZE); last = q; } }
      heaven = d -> {
         double c = cloud(d, 1.2, 33), yaw = Math.atan2(d[0], -d[2]), low = Math.exp(-Math.pow((d[1] - .03) / .16, 2)), sun = Math.exp(-7 * (yaw * yaw + Math.pow(d[1] - .13, 2)));
         double[] a = grade(d[1], 0xc8d890, 0x5c9c86, 0x16363a, .9);
         double k = d[1] > .18 ? .5 + 1.1 * c * c : .95;
         return v(a[0] * k + low * .32 + sun * .5, a[1] * k + low * .34 + sun * .52, a[2] * k + low * .16 + sun * .3);
      };
   }

   public static void main(String[] args) throws Exception {
      File dir = new File(args[0]); dir.mkdirs();
      double scale = Double.parseDouble(args[1]); int spp = Integer.parseInt(args[2]);
      GateConceptD4 c = new GateConceptD4();
      c.dunes();
      int from = c.boxes.size();
      c.at(4.4, -.8, -4.2, -40, 1.85); c.vorrum(1); c.rear(from, 0, -5, 5); c.blocksAt(0, 0, 0, 0);
      c.at(-9.4, 0, .6, 62, 1.7); c.fox(); c.at(-13.6, 0, -5.4, 96, 1.6); c.fox();
      from = c.boxes.size(); c.at(-11.5, 6.4, -13, 52, 1.9); c.skate(); c.rear(from, 6.4, -13, 34); c.blocksAt(0, 0, 0, 0);
      c.hunterAt(-8.6, 0, 8.2, -30);
      c.sun(-20, 66, -230, 0xf8f0b8, .8); c.sun(80, 120, 110, 0xfff0d0, .8); c.light(-8, 9, 13, 0xfff4dc, 190, 3); c.light(-6, 26, -40, 0xc8fff0, 160, 3);
      c.eye = v(-5.6, 3.2, 16.4); c.look = v(0.4, 9.6, -20); c.fov = 78; c.ambient = v(.17, .21, .18); c.fog = v(.56, .66, .44); c.fogDepth = 230; c.exposure = .92;
      c.render(new File(dir, "d4-glass-dunes.png"), (int) (1600 * scale), (int) (1000 * scale), spp);
   }
}
