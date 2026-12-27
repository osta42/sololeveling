package com.sololeveling;

import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.sub;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/** The creatures of the Glass Dunes and their Lord (docs/gates/d4-glass-dunes.md, sections 6 and 8). Sixteenths of a block, feet at 0, looking to +z. */
final class GateD4Bodies {
   static final Mat HIDE = mat(Sculpt.CLOTH, 0, .1, 0x4a4234, 0x40392d, 0x564d3d), SANDY = mat(Sculpt.ROCK, 0, .05, 0xb49a6c, 0xa58b5e, 0xc2a97c), PALEB = mat(Sculpt.CLOTH, 0, .1, 0xcbbd98, 0xbcae8a, 0xd8cba8),
      PLATE = mat(Sculpt.CRYSTAL, .05, 1, 0x2f8a60, 0x24704c, 0x43a878, 0x1d5c3f), PLATEL = mat(Sculpt.CRYSTAL, .12, 1, 0x86dcb0, 0x6cc89a, 0xa4ecc8), CLAW = mat(Sculpt.CRYSTAL, .03, 1, 0xa4dcc0, 0x8ccfae, 0xbcead2),
      FULG = mat(Sculpt.ROCK, 0, .1, 0xb8ad98, 0xa69a84, 0xc8beaa), FULGD = mat(Sculpt.ROCK, 0, .1, 0x7e7462, 0x706654, 0x8c8270), BOLT = mat(Sculpt.GLOW, 6, 0, 0xd8fbff), SPARK = mat(Sculpt.GLOW, 3, 0, 0x9af0e4, 0xb8f8ee),
      FLESH = mat(Sculpt.CLOTH, .04, .4, 0xb0707a, 0x9e616c, 0xc28089), INKY = mat(Sculpt.CLOTH, 0, .1, 0x1d231f, 0x171c19), FOX = mat(Sculpt.CRYSTAL, .1, 1, 0xa8e0c2, 0x90d0b0, 0xc4f0d8), FOXD = mat(Sculpt.CRYSTAL, .05, 1, 0x4c9c78, 0x3f8868, 0x5cb08a),
      RAY = mat(Sculpt.ROCK, 0, .2, 0xc09c62, 0xb08c54, 0xd0ad74), RAYD = mat(Sculpt.ROCK, 0, .1, 0x7c6440, 0x6e5836, 0x8a724c), ORYX = mat(Sculpt.CRYSTAL, .06, 1, 0xd4e8d4, 0xc2dcc6, 0xe6f4e4), ORYXD = mat(Sculpt.CRYSTAL, .02, .9, 0x24463a, 0x1c3a30, 0x2e5446);

   private GateD4Bodies() {
   }

   static String side(int k) {
      return k < 0 ? "L" : "R";
   }

   // ---------------------------------------------------------------- Vorrum

   /** One ring of overlapping plates round the back, at {@code z}: the back edge of each stands off. */
   private static void plates(SculptProps s, double y, double z, double r, double len, double lift, int across, double arc, int seed) {
      for (int i = 0; i < across; i++) {
         double a = Math.toRadians(-arc + 2 * arc * i / (across - 1)), sn = Math.sin(a), cs = Math.cos(a);
         double wide = 2 * Math.toRadians(arc) * r / (across - 1) * .98, more = 1.6 * Sculpt.hash(seed, i, 3);
         double[] from = v(sn * r, y + cs * r, z + len * .5), to = v(sn * (r + lift + more), y + cs * (r + lift + more), z - len * .62);
         s.bar(from, to, v(cs, -sn, 0), wide, 2.6, (i + seed) % 4 == 0 ? PLATEL : PLATE);
         // the thin bright edge that catches the light
         s.bar(mix(from, to, .9), mix(from, to, 1.03), v(cs, -sn, 0), wide * .92, 3, PLATEL);
      }
   }

   /** Glass made by lightning in sand: a rough tube that forks. */
   static void tube(SculptProps s, double[] a, double[] b, double wide, int parts, double bend, int seed, Mat m, Mat in) {
      double[] last = a;
      for (int i = 1; i <= parts; i++) {
         double t = i / (double)parts, q = i == parts ? 0 : bend;
         double[] p = mix(a, b, t);
         p = v(p[0] + (Sculpt.hash(seed, i, 1) - .5) * q, p[1] + (Sculpt.hash(seed, i, 2) - .5) * q * .5, p[2] + (Sculpt.hash(seed, i, 3) - .5) * q);
         double w = wide * (1.05 - .6 * t);
         s.limb(last, p, w, (i + seed) % 3 == 0 ? FULGD : m);
         s.box(p[0] - w * .62, p[1] - w * .55, p[2] - w * .62, p[0] + w * .62, p[1] + w * .55, p[2] + w * .62, m);
         if (in != null && i % 2 == 0) {
            s.limb(v(last[0], last[1], last[2] + w * .5), v(p[0], p[1], p[2] + w * .5), w * .24, in);
         }
         last = p;
      }
   }

   /**
    * The one who swallowed the lightning. Bones: body, fire, chest, chestfire, head, headfire, petal0..3, core, armL/R, handL/R, legL/R, footL/R,
    * tail0..2, tailfire, tree, treefire. {@code open} is for the concept picture: in the game its art opens the snout.
    */
   static void vorrum(SculptProps s, double open) {
      s.bone("body", "root", v(0, 34, -6));
      double[][] trunk = {{-34, 30, 15}, {-26, 32, 18.4}, {-17, 34, 20}, {-8, 35.4, 20.6}, {1, 36.4, 20.4}};
      for (double[] q : trunk) {
         s.disc(v(0, q[1], q[0]), v(0, .06, 1), q[2], 10, 6, HIDE);
         s.disc(v(0, q[1] - 5, q[0]), v(0, .02, 1), q[2] * .8, 9.4, 5, PALEB);
      }
      for (int i = 0; i < 5; i++) {
         plates(s, 31 + i * 1.5, -35 + i * 9, 16.6 + (i < 2 ? i * 2 : 4.6), 11, 3.4, 7, 76, i * 3 + 1);
      }
      for (int i = 0; i < 9; i++) {
         double z = -34 + i * 4.4, k = (i & 1) * 2 - 1;
         s.box(k * 12 - 2, 13.4 + Math.abs(i - 4) * .5, z, k * 12 + 2, 17, z + 3.4, SANDY);
      }
      s.bone("fire", "body", v(0, 34, -6));
      for (int i = 0; i < 4; i++) {
         s.ring(v(0, 31.6 + i * 1.5, -30.4 + i * 9), v(0, .05, 1), 18.6 + (i == 0 ? 0 : 2), 1, 1.4, 14, SPARK, .3);
      }
      for (int k = -1; k <= 1; k += 2) {
         String l = side(k);
         s.bone("leg" + l, "body", v(k * 14, 27, -24));
         s.limb(v(k * 13, 28, -24), v(k * 20, 15, -16), 13, HIDE);
         s.bar(v(k * 17, 33, -25), v(k * 24, 19, -17), v(0, 0, 1), 15, 2.4, PLATE);
         s.bone("foot" + l, "leg" + l, v(k * 20, 14, -16));
         s.limb(v(k * 20, 15, -16), v(k * 20, 4, -22), 9.4, HIDE);
         s.box(k * 20 - 6, 0, -27, k * 20 + 6, 4.6, -12, SANDY);
         for (int f = -1; f <= 1; f++) {
            s.shard(v(k * 20 + f * 4, 3, -13), v(k * 20 + f * 5, 0, -5), 3, CLAW);
         }
      }
      // the forequarters: all shoulder
      s.bone("chest", "body", v(0, 37, 4));
      double[][] fore = {{8, 38, 22.4}, {17, 39, 23}, {26, 37.4, 20.6}, {34, 34.6, 16.6}};
      for (double[] q : fore) {
         s.disc(v(0, q[1], q[0]), v(0, -.08, 1), q[2], 10.4, 6, HIDE);
         s.disc(v(0, q[1] - 6, q[0]), v(0, -.08, 1), q[2] * .8, 9.6, 5, PALEB);
      }
      plates(s, 38, 11, 24, 12, 3.8, 7, 72, 20);
      plates(s, 39, 20, 24.4, 12, 4, 7, 70, 24);
      plates(s, 37.4, 29, 21.6, 12, 3.8, 6, 66, 29);
      for (int i = 0; i < 7; i++) {
         double a = Math.toRadians(-52 + i * 17);
         s.shard(v(Math.sin(a) * 23, 38 + Math.cos(a) * 23, 16), v(Math.sin(a) * 33, 38 + Math.cos(a) * 33, 6 - 3 * Sculpt.hash(i, 4, 4)), 5, i % 2 == 0 ? PLATEL : PLATE);
      }
      s.bone("chestfire", "chest", v(0, 37, 4));
      s.ring(v(0, 38.6, 14.6), v(0, -.05, 1), 24.4, 1, 1.4, 16, SPARK, .25);
      s.ring(v(0, 38.2, 24.4), v(0, -.05, 1), 23.2, 1, 1.4, 16, SPARK, .25);
      for (int k = -1; k <= 1; k += 2) {
         s.limb(v(k * 7, 21, 30), v(k * 4, 26, 41), 2, SPARK);
         s.limb(v(k * 11, 24, 26), v(k * 8, 29, 38), 1.4, SPARK);
      }
      // the spades it digs with
      for (int k = -1; k <= 1; k += 2) {
         String l = side(k);
         s.bone("arm" + l, "chest", v(k * 19, 40, 20));
         s.limb(v(k * 16, 42, 19), v(k * 30, 27, 26), 17, HIDE);
         s.bar(v(k * 23, 50, 18), v(k * 37, 31, 26), v(0, 0, 1), 20, 3, PLATE);
         s.bar(v(k * 27, 50, 20), v(k * 38, 35, 26), v(0, 0, 1), 12, 3.4, PLATEL);
         s.bar(v(k * 34, 33, 28), v(k * 38, 23, 30), v(0, 0, 1), 15, 2.6, PLATE);
         s.bone("hand" + l, "arm" + l, v(k * 30, 25, 27));
         s.limb(v(k * 30, 27, 27), v(k * 29, 10, 36), 14, HIDE);
         s.box(k * 29 - 11, 0, 29, k * 29 + 11, 11, 46, SANDY);
         s.box(k * 29 - 12.4, 7, 31, k * 29 + 12.4, 13, 45, PLATE);
         for (int f = 0; f < 5; f++) {
            double x = k * 29 + (f - 2) * 5, out = 66 - Math.abs(f - 2) * 3.4;
            s.bar(v(x, 6, 42), v(x + (f - 2) * .9, 5, 54), v(1, 0, 0), 4.4, 5.6, CLAW);
            s.shard(v(x + (f - 2) * .8, 5.4, 52), v(x + (f - 2) * 1.6, .4, out), 4.4, CLAW);
         }
      }
      // no eyes: a brow of glass, and a snout that opens as a flower does
      s.bone("head", "chest", v(0, 34, 38));
      double[][] neck = {{40, 34, 14}, {47, 33, 12.6}, {54, 31.6, 10.8}, {60, 30.4, 9.2}};
      for (double[] q : neck) {
         s.disc(v(0, q[1], q[0]), v(0, -.18, 1), q[2], 8, 5, HIDE);
      }
      plates(s, 34, 43, 14.8, 9, 2.4, 5, 62, 40);
      plates(s, 32.4, 51, 12.8, 9, 2.2, 5, 60, 44);
      s.bar(v(0, 44.6, 50), v(0, 38.6, 63), v(1, 0, 0), 11, 3, PLATEL);
      for (int k = -1; k <= 1; k += 2) {
         s.shard(v(k * 9, 41, 46), v(k * 18, 50, 33), 4.4, PLATEL);
         s.shard(v(k * 11, 35, 47), v(k * 22, 38, 35), 3.6, PLATE);
         for (int i = 0; i < 3; i++) {
            s.limb(v(k * 8, 30 + i * 2, 58), v(k * (15 + i * 2), 27 + i * 4, 64 + i), .7, PALEB);
         }
      }
      s.bone("headfire", "head", v(0, 34, 38));
      s.ring(v(0, 31.4, 57.4), v(0, -.18, 1), 10.8, 1, 1.6, 11, SPARK, .2);
      s.ring(v(0, 33.2, 48), v(0, -.18, 1), 13.8, .9, 1.4, 12, SPARK, .35);
      s.bone("core", "head", v(0, 29.6, 62));
      s.disc(v(0, 29.6, 62), v(0, -.18, 1), 6.4, 2, 5, BOLT);
      s.shard(v(0, 29.6, 62), v(0, 28, 79), 5, BOLT);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI / 4 + i * Math.PI / 2, x = Math.cos(a), y = Math.sin(a);
         s.bone("petal" + i, "head", v(x * 7.6, 29.8 + y * 7.6, 62));
         double k0 = 7.6 + 6 * open, t0 = 1.2 + 24 * open;
         double[] foot = v(x * 7, 29.8 + y * 7, 61), knee = v(x * k0, 28.8 + y * k0, 71 - open), tip = v(x * t0, 26.8 + y * t0, 86 - 9 * open);
         double[] across = v(-y, x, 0);
         s.bar(foot, knee, across, 11.4, 4, HIDE);
         s.bar(knee, mix(knee, tip, .62), across, 9, 3.6, HIDE);
         s.bar(mix(knee, tip, .5), tip, across, 5, 3, HIDE);
         double[] o = v(x * 2, y * 2, 0);
         s.bar(v(foot[0] + o[0], foot[1] + o[1], foot[2]), v(knee[0] + o[0], knee[1] + o[1], knee[2] + 3), across, 7, 1.6, PLATE);
         s.bar(v(foot[0] - o[0], foot[1] - o[1], foot[2]), v(knee[0] - o[0], knee[1] - o[1], knee[2]), across, 9, 1, FLESH);
         s.bar(v(knee[0] - o[0], knee[1] - o[1], knee[2]), v(tip[0] - o[0] * .4, tip[1] - o[1] * .4, tip[2] - 4), across, 5.6, 1, FLESH);
         for (int k = 0; k < 4; k++) {
            double[] p = mix(knee, tip, k * .22);
            s.shard(v(p[0] - o[0], p[1] - o[1], p[2]), v(p[0] - x * 6.4, p[1] - y * 6.4, p[2] + 2), 1.5, CLAW);
         }
      }
      // the tail, and what the lightning left at the end of it
      double[][] tail = {{0, 30, -36, 13}, {0, 25, -54, 10.4}, {0, 18.6, -71, 8}, {0, 13, -87, 6}};
      for (int i = 0; i < 3; i++) {
         double[] a = tail[i], b = tail[i + 1];
         s.bone("tail" + i, i == 0 ? "body" : "tail" + (i - 1), v(a[0], a[1], a[2]));
         for (int k = 0; k < 3; k++) {
            double t = (k + .4) / 3;
            s.disc(v(0, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t), v(0, .32, 1), a[3] + (b[3] - a[3]) * t, 7.4, 5, k == 1 ? PALEB : HIDE);
         }
         for (int k = 0; k < 2; k++) {
            double t = (k + .5) / 2;
            plates(s, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t, a[3] + (b[3] - a[3]) * t + 1.2, 10, 2.8, 4, 58, 50 + i * 5 + k);
         }
      }
      for (int i = 0; i < 9; i++) {
         double a = i * 2.4, r = 6 + 6 * Sculpt.hash(i, 6, 6);
         tube(s, v(0, 13, -84), v(Math.cos(a) * r * 1.7, 14 + Math.sin(a) * r * 1.5, -92 - 9 * Sculpt.hash(i, 7, 6)), 4.6, 3, 3, 70 + i, FULG, null);
      }
      s.bone("tailfire", "tail2", v(0, 18.6, -71));
      s.disc(v(0, 13, -90), v(0, 0, 1), 4, 5, 4, BOLT);
      s.ring(v(0, 20.6, -66), v(0, .3, 1), 10, .9, 1.2, 9, SPARK, .3);
      // where it went in: a tree of fused sand, still standing in its back
      s.bone("tree", "chest", v(3, 60, 6));
      double[][] ends = {{4, 82, -2}, {15, 102, -12}, {-9, 97, -6}, {22, 88, -20}, {-20, 87, -16}, {6, 112, -22}, {-4, 106, -26}};
      tube(s, v(3, 56, 8), v(ends[0][0], ends[0][1], ends[0][2]), 9.4, 4, 4, 80, FULG, null);
      for (int i = 1; i < ends.length; i++) {
         double[] from = i < 3 ? v(4, 80, -2) : i == 3 || i == 5 ? v(10, 92, -7) : v(-4, 90, -4);
         tube(s, from, v(ends[i][0], ends[i][1], ends[i][2]), 6, 4, 4.6, 80 + i, FULG, null);
         s.shard(v(ends[i][0], ends[i][1] - 1, ends[i][2]), v(ends[i][0] * 1.16, ends[i][1] + 8, ends[i][2] - 4), 3, PLATEL);
      }
      tube(s, v(-8, 57, 2), v(-17, 72, -6), 5.4, 3, 3, 91, FULG, null);
      tube(s, v(12, 56, 14), v(23, 68, 10), 5, 3, 3, 92, FULG, null);
      s.bone("treefire", "tree", v(3, 60, 6));
      double[][] fire = {{4, 60, 13}, {1, 68, 9.6}, {5.4, 76, 5}, {3.6, 83, 2.6}, {9, 91, -2}, {12, 98, -6}};
      for (int i = 0; i + 1 < fire.length; i++) {
         s.limb(fire[i], fire[i + 1], 1.7, BOLT);
      }
      s.limb(fire[3], v(-3, 90, -.4), 1.4, BOLT);
      s.limb(v(-3, 90, -.4), v(-7.6, 96, -2.4), 1.2, BOLT);
   }

   // ---------------------------------------------------------------- the Chimefox

   /** A desert fox, all of glass. Bones: body, head, jaw, earL/R, legFL.. with shinFL.., tail0, tail1, glow. */
   static void fox(SculptProps s) {
      s.bone("body", "root", v(0, 11, 0));
      s.bar(v(0, 11.4, -6.4), v(0, 12.2, 1), v(1, 0, 0), 5, 5.4, FOX);
      s.bar(v(0, 12, -1), v(0, 12.6, 6.6), v(1, 0, 0), 6, 6.8, FOX);
      s.bar(v(0, 15.2, -6), v(0, 16, 5.6), v(1, 0, 0), 3, 1, FOXD);
      for (int k = -1; k <= 1; k += 2) {
         s.shard(v(k * 2.4, 13.6, 5), v(k * 4, 14.6, -1), 3, FOXD);
         s.shard(v(k * 2, 12, -3), v(k * 3.4, 13.4, -8), 3, FOXD);
      }
      for (int i = 0; i < 4; i++) {
         s.shard(v((i - 1.5) * 1.2, 12, 6.4), v((i - 1.5) * 1.8, 8 - (i & 1), 8), 1.6, CLAW);
      }
      s.bone("glow", "body", v(0, 12, 0));
      s.box(-2.8, 11.4, 1, 2.8, 12.4, 4, SPARK);
      s.bone("head", "body", v(0, 14, 6.4));
      s.limb(v(0, 13, 5), v(0, 17, 9), 4, FOX);
      s.box(-2.8, 15.4, 7, 2.8, 20, 12, FOX);
      s.bar(v(0, 17.6, 11), v(0, 16.4, 17), v(1, 0, 0), 2.6, 2.2, FOX);
      s.bar(v(0, 19.9, 8), v(0, 18.2, 14), v(1, 0, 0), 2, .8, FOXD);
      s.box(-.7, 16.4, 16.6, .7, 17.6, 17.6, INKY);
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * 2.2 - .7, 17.6, 11.4, k * 2.2 + .7, 18.8, 12.5, BOLT);
         s.shard(v(k * 2.4, 17, 9), v(k * 5, 14, 7), 2, FOXD);
         s.bone("ear" + side(k), "head", v(k * 2.2, 19.4, 8.4));
         s.bar(v(k * 2.4, 19, 8.4), v(k * 5.2, 26, 8), v(1, .4 * k, 0), 5, .9, FOX);
         s.bar(v(k * 4.6, 25, 8), v(k * 7, 31.4, 7.6), v(1, .4 * k, 0), 3, .8, FOX);
         s.bar(v(k * 2.6, 20, 8.9), v(k * 5.8, 28, 8.6), v(1, .4 * k, 0), 2, .5, PLATEL);
      }
      s.bone("jaw", "head", v(0, 16, 11));
      s.bar(v(0, 15.9, 10.6), v(0, 15.4, 16), v(1, 0, 0), 2.2, .9, FOXD);
      for (int f = -1; f <= 1; f += 2) {
         for (int k = -1; k <= 1; k += 2) {
            String l = (f > 0 ? "F" : "B") + side(k);
            double z = f * 5;
            s.bone("leg" + l, "body", v(k * 2, 11.4, z));
            s.limb(v(k * 2, 12, z), v(k * 2.3, 6.4, z - f * 1.6), f < 0 ? 3.2 : 2.4, FOX);
            s.bone("shin" + l, "leg" + l, v(k * 2.3, 6.4, z - f * 1.6));
            s.limb(v(k * 2.3, 6.8, z - f * 1.6), v(k * 2.4, .8, z), 1.5, FOXD);
            s.box(k * 2.4 - 1.1, 0, z - 1, k * 2.4 + 1.1, 1.3, z + 1.9, FOX);
         }
      }
      s.bone("tail0", "body", v(0, 12.4, -6.4));
      s.limb(v(0, 12.4, -6), v(0, 13.6, -12), 2.6, FOX);
      s.bone("tail1", "tail0", v(0, 13.6, -12));
      s.limb(v(0, 13.6, -11.4), v(0, 15.6, -18), 4.2, FOX);
      s.shard(v(0, 15, -16), v(0, 18.6, -25), 3.6, CLAW);
   }

   // ---------------------------------------------------------------- the Dune Skate

   /** A ray that swims in sand. Bones: body, wingL0, wingL1, wingR0, wingR1, tail0..2, glow. */
   static void skate(SculptProps s) {
      s.bone("body", "root", v(0, 5, 0));
      s.bar(v(0, 5, -13), v(0, 5.4, 9), v(1, 0, 0), 12, 5, RAY);
      s.bar(v(0, 4.8, 6), v(0, 4.4, 17), v(1, 0, 0), 8, 3.6, RAY);
      s.shard(v(0, 4.6, 14), v(0, 3.8, 23), 5, PLATE);
      s.bar(v(0, 2.2, -12), v(0, 2.2, 14), v(1, 0, 0), 10, 1, PALEB);
      for (int i = 0; i < 7; i++) {
         s.shard(v(0, 7, 8 - i * 3.4), v(0, 11 - i * .4, 4 - i * 3.4), 2.4, i % 2 == 0 ? PLATEL : PLATE);
      }
      for (int k = -1; k <= 1; k += 2) {
         s.bone("body", "root", null);
         s.box(k * 4.4 - 1.4, 6.6, 7, k * 4.4 + 1.4, 9, 11, RAYD);
         for (int i = 0; i < 3; i++) {
            s.box(k * 3.2 - 1.4, 1.4, 3 - i * 3, k * 3.2 + 1.4, 1.8, 4 - i * 3, INKY);
         }
         s.shard(v(k * 3, 5, 14), v(k * 6.6, 4, 24), 2.6, RAYD);
         String l = side(k);
         s.bone("wing" + l + "0", "body", v(k * 5.4, 5, 0));
         for (int i = 0; i < 5; i++) {
            // ribs of the wing, longest in the middle
            double z = 11 - i * 5.4, z2 = 6 - i * 3.6;
            s.bar(v(k * 5, 5.2, z), v(k * 17, 5, z2), v(0, 0, 1), 6.2, 3 - i * .2, i % 2 == 0 ? RAY : RAYD);
         }
         s.bar(v(k * 5, 5.8, 13.4), v(k * 17, 5.4, 8), v(0, 0, 1), 2, 3.4, PLATE);
         s.bar(v(k * 6, 3.4, 0), v(k * 17, 3.6, -1), v(0, 0, 1), 18, .8, PALEB);
         s.bone("wing" + l + "1", "wing" + l + "0", v(k * 16.4, 5, 0));
         for (int i = 0; i < 4; i++) {
            double z = 5.4 - i * 4;
            s.bar(v(k * 16, 5, z), v(k * (29 - i * 1.6), 4.8, -4 - i * 1.4), v(0, 0, 1), 5, 2 - i * .2, i % 2 == 0 ? RAYD : RAY);
         }
         s.bar(v(k * 16, 5.4, 8.4), v(k * 30, 4.8, -3), v(0, 0, 1), 1.8, 2.4, PLATEL);
      }
      s.bone("glow", "body", v(0, 6, 9));
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * 4.4 - 1, 7.4, 9.6, k * 4.4 + 1, 8.6, 11.6, BOLT);
         s.limb(v(k * 2.6, 7.7, 6), v(k * 5.4, 7.4, -8), .8, SPARK);
      }
      for (int i = 0; i < 3; i++) {
         double z = -12 - i * 12;
         s.bone("tail" + i, i == 0 ? "body" : "tail" + (i - 1), v(0, 5, z));
         s.limb(v(0, 5, z + 1), v(0, 5, z - 12), 3.4 - i * .8, i == 1 ? RAYD : RAY);
         s.shard(v(0, 6, z - 4), v(0, 9.4, z - 9), 1.8, PLATE);
      }
      s.shard(v(0, 5, -46), v(0, 6, -60), 3, CLAW);
      s.shard(v(0, 5, -45), v(3.6, 7, -52), 1.6, PLATEL);
      s.shard(v(0, 5, -45), v(-3.6, 7, -52), 1.6, PLATEL);
   }

   // ---------------------------------------------------------------- the Flashhorn

   /** An oryx that carries two lightning rods. Bones: body, neck, head, spark, legFL.. with shinFL.., tail. */
   static void oryx(SculptProps s) {
      s.bone("body", "root", v(0, 26, 0));
      s.disc(v(0, 27, 9), v(0, .1, 1), 8, 9, 5, ORYX);
      s.disc(v(0, 26.4, 1), v(0, 0, 1), 7.4, 9, 5, ORYX);
      s.disc(v(0, 27, -7), v(0, -.1, 1), 7.6, 9, 5, ORYX);
      s.bar(v(0, 34.6, 12), v(0, 33.8, -11), v(1, 0, 0), 4, 1.6, ORYXD);
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(k * 7.6, 23.6, 10), v(k * 7.4, 22.4, -9), v(0, 1, 0), 3, 1.4, ORYXD);
         s.shard(v(k * 6, 31, 10), v(k * 9.6, 30, 1), 5, PLATEL);
         s.shard(v(k * 6, 31, -5), v(k * 9, 30, -13), 5, PLATEL);
      }
      s.bone("neck", "body", v(0, 30, 11));
      s.limb(v(0, 28, 9), v(0, 38, 17), 8.4, ORYX);
      s.limb(v(0, 36, 15), v(0, 43, 20), 6.4, ORYX);
      s.bar(v(0, 33, 9), v(0, 45, 17.6), v(1, 0, 0), 1.6, 3, ORYXD);
      for (int i = 0; i < 5; i++) {
         s.shard(v(0, 35 + i * 2.4, 11 + i * 1.5), v(0, 39 + i * 2.4, 7 + i * 1.5), 2, i % 2 == 0 ? PLATE : PLATEL);
      }
      s.bone("head", "neck", v(0, 43, 19.6));
      s.box(-3, 40.6, 17, 3, 47, 24, ORYX);
      s.bar(v(0, 44, 22), v(0, 37, 32), v(1, 0, 0), 4.4, 4.4, ORYX);
      s.bar(v(0, 47, 21), v(0, 40, 31), v(1, 0, 0), 3, 1.4, ORYXD);
      s.box(-1.9, 35.4, 30.6, 1.9, 38.4, 33.4, INKY);
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * 3 - .6, 43.4, 21.4, k * 3 + .6, 45, 23.4, BOLT);
         s.bar(v(k * 2.6, 46, 18), v(k * 8, 48, 15), v(0, 0, 1), 2.6, .9, ORYX);
         // the horns: two straight rods of fused sand, ringed
         double[] foot = v(k * 1.9, 46.6, 20), tip = v(k * 5.6, 80, 4);
         tube(s, foot, tip, 2.8, 8, .8, 100 + k, FULG, null);
         s.shard(mix(foot, tip, .95), v(k * 6.4, 88, 0), 2, CLAW);
      }
      s.bone("spark", "head", v(0, 60, 14));
      for (int i = 0; i < 4; i++) {
         double y = 56 + i * 8, z = 15.4 - i * 3.8, w = 3 + i * .9;
         s.limb(v(-w, y, z), v(-.6, y + 2.4, z - .4), .9, BOLT);
         s.limb(v(-.6, y + 2.4, z - .4), v(w, y - .4, z), .9, BOLT);
      }
      for (int f = -1; f <= 1; f += 2) {
         for (int k = -1; k <= 1; k += 2) {
            String l = (f > 0 ? "F" : "B") + side(k);
            double z = f > 0 ? 10 : -9;
            s.bone("leg" + l, "body", v(k * 4.4, 24, z));
            s.limb(v(k * 4.4, 26, z), v(k * 4.8, 13.4, z - f * 1.4), f < 0 ? 5.6 : 4.4, ORYX);
            s.bone("shin" + l, "leg" + l, v(k * 4.8, 13.6, z - f * 1.4));
            s.limb(v(k * 4.8, 14, z - f * 1.4), v(k * 4.8, 3, z - f), 2.6, ORYXD);
            s.box(k * 4.8 - 1.9, 0, z - f - 2, k * 4.8 + 1.9, 3.4, z - f + 2.6, INKY);
         }
      }
      s.bone("tail", "body", v(0, 31, -11));
      s.limb(v(0, 31, -11), v(0, 20, -15), 1.2, ORYX);
      s.shard(v(0, 21, -15), v(0, 9, -16), 3, ORYXD);
   }
}
