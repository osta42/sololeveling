package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.sub;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/** What is carved in the Stilled Storm: the wave, the sea beyond the walls, the ships and the things that move over the ice. The creatures are in {@link GateS2Bodies}. Plain Java. */
final class GateS2Shapes {
   static final Mat ICE = mat(Sculpt.CRYSTAL, .1, 0, 0x6fb4dc, 0x5aa0d0, 0x8cc8e8, 0x4a8cc0), PALEICE = mat(Sculpt.CRYSTAL, .16, 0, 0xb4def4, 0xa0d0ec, 0xcdeaf8), SNOW = mat(Sculpt.ROCK, .1, 0, 0xd4dfe9, 0xc6d3e0, 0xe2eaf2),
      DEEPICE = mat(Sculpt.TILE, .03, 0, 0x2e6690, 0x28597f, 0x3674a2), BOLT = mat(Sculpt.GLOW, 6, 0, 0xd0f0ff), BOLTEDGE = mat(Sculpt.GLOW, 4, 0, 0x7cc4f4), LAMPC = mat(Sculpt.GLOW, 5, 0, 0xffd98a),
      HULL = mat(Sculpt.PLANK, 0, 0, 0x4c3a2c, 0x403024, 0x5a4636), HULLDARK = mat(Sculpt.PLANK, 0, 0, 0x2f241d, 0x281e18, 0x392c23), SAIL = mat(Sculpt.CLOTH, 0, 0, 0xa9b4bc, 0x98a4ad, 0xbac4cb), CANVAS = mat(Sculpt.CLOTH, 0, 0, 0xc6ccc8, 0xb7beba, 0xd3d8d4),
      OLDIRON = mat(Sculpt.METAL, 0, 0, 0x5a5250, 0x4c4543, 0x6a615e), RUST = mat(Sculpt.METAL, 0, 0, 0x6e4632, 0x5e3a2a, 0x80543c), INK = mat(Sculpt.CLOTH, 0, 0, 0x18141a, 0x120f14, 0x1f1a22), ROPE = mat(Sculpt.CLOTH, 0, 0, 0x8d7c5c, 0x7e6e50, 0x9b8a69),
      WARN = mat(Sculpt.GLOW, 2, 0, 0xff7a1e), FOAM = mat(Sculpt.ROCK, .3, 0, 0xdcebf4, 0xcbe0ee, 0xeaf4fa), PAPER = mat(Sculpt.CLOTH, .4, 0, 0xefe8d2, 0xe4dcc4, 0xf6f0de), INKLINE = mat(Sculpt.CLOTH, 0, 0, 0x4a6a8c), DAYSEA = mat(Sculpt.ROCK, 0, 0, 0x3c86a0, 0x347a96, 0x4893aa),
      DAYSEAL = mat(Sculpt.ROCK, 0, 0, 0x5ca4b6, 0x4f98ac, 0x6cb0c0);
   /** The wave's water from its foot to the thin of its lip, where the light comes through. */
   private static final Mat[] WATER = {water(.05, 0x20598c), water(.1, 0x2c76b0), water(.2, 0x3c92cc), water(.3, 0x52aede), water(.35, 0x70c6ea), water(.4, 0x92dcee), water(.4, 0xbcf0f4)};
   /** Light that stands inside the wave: stripes from its foot to its crest. */
   private static final Mat[] INNER = {water(.6, 0x3a8abf), water(.6, 0x4c9fd2), water(.6, 0x6cbce4), water(.6, 0x98daf0)};
   private static final Mat[] FARSEA = {mat(Sculpt.ROCK, 0, 0, 0x2a5f86, 0x255678, 0x316a94), mat(Sculpt.ROCK, 0, 0, 0x4583aa, 0x3c779d, 0x5190b6), mat(Sculpt.ROCK, 0, 0, 0xb4c8d6, 0xa6bccc, 0xc4d5e0)};

   private GateS2Shapes() {
   }

   private static Mat water(double glow, int hex) {
      return mat(Sculpt.CRYSTAL, glow, 0, hex, shade(hex, .9), shade(hex, 1.12), shade(hex, .96));
   }

   static int shade(int hex, double by) {
      return (int)Math.min(255, (hex >> 16 & 255) * by) << 16 | (int)Math.min(255, (hex >> 8 & 255) * by) << 8 | (int)Math.min(255, (hex & 255) * by);
   }

   /** So many boxes share few painted sides: eight of each kind are enough, and the picture stays small. */
   private static void few(SculptProps s, int kinds) {
      for (Sculpt.Bone bone : s.bones) {
         for (Sculpt.Box b : bone.boxes) {
            b.id %= kinds;
         }
      }
   }

   /** Lengths in steps, so that a shape's many bars share their paint. */
   private static double step(double d, double by) {
      return Math.max(by, Math.round(d / by) * by);
   }

   static void chain(SculptProps s, double[] a, double[] b, double link, double wd, Mat m) {
      double[] d = sub(b, a);
      int n = Math.max(1, (int)(Math.sqrt(Sculpt.dot(d, d)) / link));
      double[] f = norm(d), u = norm(Sculpt.cross(Math.abs(f[1]) > .9 ? v(1, 0, 0) : v(0, 1, 0), f)), t = Sculpt.cross(f, u);
      for (int i = 0; i < n; i++) {
         double[] p = mix(a, b, i / (double)n), q = mix(a, b, (i + 1.18) / n), w = (i & 1) == 0 ? u : t;
         double o = link * .3;
         for (int k = -1; k <= 1; k += 2) {
            s.limb(v(p[0] + w[0] * o * k, p[1] + w[1] * o * k, p[2] + w[2] * o * k), v(q[0] + w[0] * o * k, q[1] + w[1] * o * k, q[2] + w[2] * o * k), wd, m);
         }
         s.bar(v(p[0] - w[0] * o, p[1] - w[1] * o, p[2] - w[2] * o), v(p[0] + w[0] * o, p[1] + w[1] * o, p[2] + w[2] * o), f, wd, wd, m);
      }
   }

   // ---------------------------------------------------------------- the wave

   /** Staves: this many to each side of the middle, ten blocks wide. Beyond a hundred blocks the wave runs out into the sea. */
   static final int STAVES = 15;
   static final int[] JOINTS = {0, 9, 16, 21};
   static final String[] PARTS = {"foot", "belly", "crest", "lip"};

   /** The line a column of the wave follows, from its foot (0) to its lip (26): z and y in the gate. */
   static double[] line(double x, int k) {
      double t = x / 100, h = 62 * (1 - .42 * t * t) + 2.4 * (GateS2Ground.noise(x, 3, 9, 4) - .5), a = k / 26.0 * Math.PI * 1.3, c = Math.max(0, k - 9) / 17.0;
      double y = -4 + h * (k < 16 ? Math.sin(Math.min(Math.PI / 2, a * .62)) : 1 - .34 * Math.pow((k - 16) / 10.0, 1.7));
      return new double[] {-96 + 26 * t * t - 16 * Math.cos(a * .55) * (1 - c) + 27 * Math.pow(c, 1.25), y};
   }

   private static double[] on(double x, int k) {
      double[] l = line(x, k);
      return v(x, l[1], l[0] + 60);
   }

   static void wave(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int stave = 0; stave < STAVES * 2; stave++) {
         double mid = (stave - STAVES) * 10 + 5;
         boolean far = Math.abs(mid) > 100;
         int columns = far ? 3 : 5;
         double wide = 10.0 / columns;
         for (int j = 0; j < 4; j++) {
            s.bone(PARTS[j] + stave, j == 0 ? "root" : PARTS[j - 1] + stave, on(mid, JOINTS[j]));
            int from = JOINTS[j], to = j == 3 ? 26 : JOINTS[j + 1];
            for (int c = 0; c < columns; c++) {
               double x = mid - 5 + (c + .5) * wide;
               int col = stave * columns + c;
               for (int k = from; k < to; k++) {
                  double[] a = on(x, k), b = on(x, k + 1), d = sub(b, a), n = norm(d);
                  double len = Math.ceil(Math.sqrt(Sculpt.dot(d, d)) + .3);
                  double[] m = mix(a, b, .5);
                  // light stands in the thin of it: deep blue below, sea green where it curls
                  double tier = k < 16 ? 1 + k * .27 : 5.4 - (k - 16) * .34;
                  tier += (GateS2Ground.noise(col * 1.0, k, 3.2, 9) - .5) * 1.5;
                  // round the ship's lamp the water is lit
                  double near = Math.hypot(x + 50, m[1] - 24);
                  tier += near < 22 ? (1 - near / 22) * 1.6 : 0;
                  boolean stripe = k < 18 && (col % 5 == 2 || GateS2Ground.noise(col * 1.0, 7, 1.7, 12) > .83);
                  boolean foam = k > 23 && hash(col, k, 4) > .3 || k > 17 && GateS2Ground.noise(col * 2 + k * .5, k, 4, 6) > .86;
                  Mat paint = foam ? hash(col, k, 5) > .5 ? FOAM : PALEICE : stripe ? INNER[(int)Math.clamp(k * .24 + (GateS2Ground.noise(col, k, 2.6, 13) - .5) * 1.6, 0, 3)] : WATER[(int)Math.clamp(Math.round(tier), 0, 6)];
                  s.bar(v(m[0] - n[0] * len / 2, m[1] - n[1] * len / 2, m[2] - n[2] * len / 2), v(m[0] + n[0] * len / 2, m[1] + n[1] * len / 2, m[2] + n[2] * len / 2), v(1, 0, 0), wide + .25,
                     k > 20 ? 1.4 : 2.2, paint);
               }
            }
            // foam lies over the joint above and hides it
            if (j < 3) {
               for (int q = 0; q < (far ? 3 : 7); q++) {
                  double x = mid - 4.6 + 9.2 * hash(stave, q, 60 + j);
                  double[] p = on(x, to);
                  double w = 1 + Math.floor(hash(stave, q, 70 + j) * 3) * .5;
                  s.limb(v(p[0] - w, p[1] - .4 + hash(stave, q, 80 + j), p[2] + .5), v(p[0] + w, p[1] - .4 + hash(stave, q, 90 + j) * 1.4, p[2] + .5), w, q % 3 == 0 ? PALEICE : FOAM);
               }
            }
         }
         // the lip hangs in points, and spray stands over the crest
         for (int c = 0; c < columns; c++) {
            double x = mid - 5 + (c + .5) * wide;
            int col = stave * columns + c;
            double[] p = on(x, 26);
            for (int q = 0; q < (far ? 1 : 3); q++) {
               double l = step(3 + 9 * hash(col, q, 11), 1);
               if (x > -60 && x < -6) {
                  l = Math.min(l, 5);
               }
               s.shard(p, v(p[0] + (hash(col, q, 12) - .5) * 4, p[1] - l * (q == 2 ? -.3 : 1), p[2] + 1.5 + 5 * hash(col, q, 13)), 1 + Math.floor(hash(col, q, 14) * 3) * .4, q == 1 ? SNOW : PALEICE);
            }
         }
         s.bone("crest" + stave, "belly" + stave, null);
         for (int q = 0; q < (far ? 2 : 6); q++) {
            double x = mid - 5 + 10 * hash(stave, q, 21), l = step(2 + 7 * hash(stave, q, 22), 1);
            double[] p = on(x, 14 + q % 4);
            s.shard(v(p[0], p[1] + .4, p[2]), v(p[0] + 3 * (hash(stave, q, 23) - .5), p[1] + l, p[2] - l * .7), 1.4, q % 2 == 0 ? FOAM : PALEICE);
         }
      }
      few(s, 8);
   }

   // ---------------------------------------------------------------- the hall: all that stands still

   /** Hanging drops are in this many bones, the far sea in this many strips of forty blocks. */
   static final int DROPS = 12, FAR = 8;

   static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int band = 0; band < FAR; band++) {
         s.bone("far" + band, "root", v(0, 0, 0));
         for (int x = -230; x < 230; x += 10) {
            for (int z = -80 + band * 40; z < -40 + band * 40; z += 10) {
               double mx = x + 5, mz = z + 5;
               if (Math.abs(mx) < 100 && mz < 100 || mz < GateS2Ground.foot(Math.min(150, Math.abs(mx))) + 14) {
                  continue;
               }
               double a = GateS2Ground.swell(x, mz) - .4, b = GateS2Ground.swell(x + 10, mz) - .4, h = (a + b) / 2, q = GateS2Ground.noise(mx, mz, 14, 5);
               s.bar(v(x - .2, a - 4, mz), v(x + 10.2, b - 4, mz), v(0, 0, 1), 10.4, 8, h > 6.5 || q > .76 ? FARSEA[2] : q > .45 ? FARSEA[1] : FARSEA[0]);
            }
         }
      }
      // crests that were breaking, where nobody walks
      for (int band = 0; band < 5; band++) {
         s.bone("curl" + band, "root", v(0, 0, 0));
         int made = 0;
         for (int i = 0; i < 260 && made < 13; i++) {
            int x = (int)(-94 + 188 * hash(i, band, 31)), z = (int)(-76 + band * 34 + 34 * hash(i, band, 32));
            if (z > 94 || GateS2Ground.off(x, z, 0) < 8 || GateS2Ground.off(x, z, 1) < 8 || z < GateS2Ground.foot(x) + 16) {
               continue;
            }
            int y = GateS2Ground.height(x, z, 0);
            if (y < 6 || y != GateS2Ground.height(x, z, 1)) {
               continue;
            }
            made++;
            for (int k = -3; k <= 3; k++) {
               double h = 1.9 - Math.abs(k) * .35 + .5 * hash(i, k, 33);
               int g = GateS2Ground.height(x + k, z + 1, 0);
               s.bar(v(x + k, g - .8, z - .3), v(x + k, g + h, z + .5), v(1, 0, 0), 1.1, .8, k % 2 == 0 ? ICE : WATER[4]);
               s.shard(v(x + k, g + h - .2, z + .4), v(x + k + hash(i, k, 34) - .5, g + h - .5, z + 2.1), .5, SNOW);
            }
         }
      }
      drops(s);
      spout(s);
      wreckage(s);
   }

   private static void drops(SculptProps s) {
      for (int i = 0; i < 620; i++) {
         double x, z, y;
         if (i < 90) {
            // near the way in, as big as fists
            double a = hash(i, 1, 41) * Math.PI * 2, r = 3 + 11 * Math.sqrt(hash(i, 2, 41));
            x = Math.cos(a) * r;
            z = 86 + Math.sin(a) * r;
            y = 8.4 + 7 * hash(i, 3, 41);
         } else if (i < 230) {
            double a = hash(i, 1, 42) * Math.PI * 2, r = 5 + 15 * Math.sqrt(hash(i, 2, 42));
            x = GateS2Ground.RAIN_X + Math.cos(a) * r;
            z = GateS2Ground.RAIN_Z + Math.sin(a) * r;
            y = 3.4 + 18 * hash(i, 3, 42);
         } else {
            x = -92 + 184 * hash(i, 1, 43);
            z = -62 + 155 * hash(i, 2, 43);
            y = Math.max(GateS2Ground.height((int)x, (int)z, 0), GateS2Ground.height((int)x, (int)z, 1)) + 3 + 24 * hash(i, 3, 43);
         }
         int cell = (int)Math.clamp((x + 100) / 50, 0, 3) + 4 * (int)Math.clamp((z + 62) / 54, 0, 2);
         s.bone("drop" + cell, "root", v(0, 0, 0));
         double w = .12 + .06 * Math.floor(hash(i, 4, 41) * 3);
         // cubes, each turned its own way
         double lean = (hash(i, 6, 41) - .5) * w, turn = hash(i, 7, 41) * 3;
         s.bar(v(x - lean, y, z), v(x + lean, y + w * 1.25, z + lean), v(Math.cos(turn), 0, Math.sin(turn)), w * 1.25, w * 1.25, PALEICE);
      }
   }

   /** The waterspout over the Hanging Rain, in six rings that turn a little with every heartbeat. */
   private static void spout(SculptProps s) {
      for (int ring = 0; ring < 6; ring++) {
         double y0 = ring * 7.6, y1 = y0 + 8;
         s.bone("spout" + ring, "root", v(GateS2Ground.RAIN_X, 0, GateS2Ground.RAIN_Z));
         for (int i = 0; i < 18; i++) {
            double a = Math.PI * 2 * i / 18 + ring * .7, b = a + .55, r0 = girth(y0), r1 = girth(y1);
            s.bar(v(GateS2Ground.RAIN_X + Math.cos(a) * r0, y0, GateS2Ground.RAIN_Z + Math.sin(a) * r0), v(GateS2Ground.RAIN_X + Math.cos(b) * r1, y1, GateS2Ground.RAIN_Z + Math.sin(b) * r1),
               v(-Math.sin(a), 0, Math.cos(a)), 2 * Math.PI * Math.max(r0, r1) / 18 + .25, .6, i % 5 == 0 ? PALEICE : WATER[2 + (i + ring) % 3]);
            if (i % 2 == 0) {
               double h = 1 + 5 * hash(i, ring, 51), r = girth(y0 + h) + .3;
               double[] p = v(GateS2Ground.RAIN_X + Math.cos(a + .2) * r, y0 + h, GateS2Ground.RAIN_Z + Math.sin(a + .2) * r);
               s.shard(p, v(p[0] - Math.sin(a) * 1.6 + Math.cos(a) * .7, p[1] + 1.5, p[2] + Math.cos(a) * 1.6 + Math.sin(a) * .7), .5, FOAM);
            }
         }
      }
      s.bone("spout5", "root", null);
      for (int i = 0; i < 26; i++) {
         double a = Math.PI * 2 * i / 26, r = 10 + 5 * hash(i, 1, 52);
         s.shard(v(GateS2Ground.RAIN_X + Math.cos(a) * 7, 44, GateS2Ground.RAIN_Z + Math.sin(a) * 7), v(GateS2Ground.RAIN_X + Math.cos(a + .5) * r, 46 + 4 * hash(i, 2, 52), GateS2Ground.RAIN_Z + Math.sin(a + .5) * r), 1.6, i % 3 == 0 ? FOAM : ICE);
      }
   }

   private static double girth(double y) {
      return y < 27 ? 3.35 - .7 * Math.sin(y / 27 * Math.PI) : 3.35 + Math.pow((y - 27) / 19, 2) * 5.5;
   }

   private static void wreckage(SculptProps s) {
      s.bone("wreck", "root", v(0, 0, 0));
      int[][] at = {{-27, 73}, {-9, 70}, {28, 63}, {32, 28}, {-32, 22}, {8, 30}, {-16, 28}, {30, 50}, {-10, 90}, {12, 92}};
      for (int i = 0; i < at.length; i++) {
         int x = at[i][0], z = at[i][1], y = Math.max(GateS2Ground.height(x, z, 0), GateS2Ground.height(x, z, 1));
         if (GateS2Ground.height(x, z, 0) != GateS2Ground.height(x, z, 1)) {
            continue;
         }
         s.blocksAt(x, y, z, hash(i, 1, 61) * 360);
         if (i % 3 == 0) {
            // a barrel, half sunk
            for (int k = 0; k < 9; k++) {
               double a = Math.PI * 2 * k / 9;
               s.bar(v(Math.cos(a) * .42, -.2, Math.sin(a) * .42), v(Math.cos(a) * .42, 1, Math.sin(a) * .42), v(-Math.sin(a), 0, Math.cos(a)), .31, .1, k % 2 == 0 ? HULL : HULLDARK);
            }
            s.ring(v(0, .2, 0), v(0, 1, 0), .48, .06, .12, 9, OLDIRON, 0);
            s.ring(v(0, .8, 0), v(0, 1, 0), .48, .06, .12, 9, OLDIRON, 0);
            s.disc(v(0, .92, 0), v(0, 1, 0), .4, .08, 5, HULLDARK);
         } else {
            // a yard with a rag of sail, frozen in
            s.limb(v(-2.2, -.3, 0), v(2.4, 2.4, .3), .28, HULL);
            for (int k = 0; k < 5; k++) {
               s.bar(v(-.6 + k * .5, .6 + k * .3, .1), v(-.7 + k * .5, -.5 + k * .3 + hash(i, k, 62), .7), v(1, 0, 0), .52, .06, SAIL);
               s.shard(v(-1.6 + k * .8, k * .48, .1), v(-1.6 + k * .8, k * .48 - .9, .1), .16, PALEICE);
            }
         }
      }
      s.blocksAt(0, 0, 0, 0);
   }

   // ---------------------------------------------------------------- the ships

   /** The Constancy, bow along +z. Bones: hull, sail0 and sail1 (torn, stiff), full0 and full1 (for the morning), lamp, helm with his hat. */
   static void constancy(SculptProps s) {
      s.at(0, 0, 0, 0, 16 * .9);
      s.bone("ship", "root", v(0, 0, 0));
      for (int i = -14; i <= 14; i++) {
         double t = i / 14.0, w = 6.6 * Math.sqrt(Math.max(.02, 1 - Math.pow(Math.max(0, t), 2.6))) * (t < -.8 ? .92 : 1), sheer = 2.4 * t * t, z = i * 1.5, up = t < -.5 ? 4 : 0;
         for (int k = -1; k <= 1; k += 2) {
            double[] a = v(0, -7 + 1.6 * t * t, z), b = v(k * w * .8, -4 + sheer * .6, z), c = v(k * w, 2 + sheer, z), e = v(k * w * .94, 4.6 + sheer + up, z);
            s.bar(a, b, v(0, 0, 1), 1.56, .6, HULLDARK);
            s.bar(b, c, v(0, 0, 1), 1.56, .6, HULL);
            s.bar(c, e, v(0, 0, 1), 1.56, .5, i % 4 == 0 ? Sculpt.OLDBRASS : HULL);
            // a wale, a rail, and ice along it
            s.box(k * w - .2, 1.7 + sheer, z - .78, k * w + .2, 2.2 + sheer, z + .78, HULLDARK);
            s.box(k * w * .94 - .3, 4.5 + sheer + up, z - .78, k * w * .94 + .3, 4.9 + sheer + up, z + .78, i % 3 == 0 ? SNOW : HULLDARK);
            if (i % 2 == 0) {
               s.shard(v(k * w * .97, 4.5 + sheer + up, z), v(k * w * 1.02, 2.4 + sheer + up - 1.4 * hash(i, k + 1, 3), z), .4, PALEICE);
            }
            if (i % 4 == 2 && t < .7) {
               s.box(k * w - .35, 2.6 + sheer, z - .5, k * w + .35, 3.7 + sheer, z + .5, INK);
            }
         }
         s.box(-w, 1.6 + sheer + up, z - .78, w, 2 + sheer + up, z + .78, i % 5 == 0 ? SNOW : HULL);
      }
      // the stern: its windows lit
      s.box(-6, -1, -21.8, 6, 8.6, -21.1, HULLDARK);
      s.box(-6.2, 8.4, -22.2, 6.2, 9, -21, Sculpt.OLDBRASS);
      s.box(-6.2, 3.2, -22.2, 6.2, 3.7, -21, Sculpt.OLDBRASS);
      s.bone("lamp", "ship", v(0, 11, -21.4));
      for (int i = -2; i <= 2; i++) {
         s.box(i * 2.2 - .75, 4.3, -22, i * 2.2 + .75, 7.6, -21.7, LAMPC);
      }
      s.box(-1.1, 11.2, -22.5, 1.1, 13.8, -20.5, LAMPC);
      s.bone("ship", "", null);
      for (int i = -2; i <= 2; i++) {
         s.box(i * 2.2 - .08, 4.3, -22.12, i * 2.2 + .08, 7.6, -21.9, HULLDARK);
         s.box(i * 2.2 - .8, 5.8, -22.12, i * 2.2 + .8, 6, -21.9, HULLDARK);
      }
      s.limb(v(0, 8.6, -21.5), v(0, 11.2, -21.5), .3, Sculpt.OLDBRASS);
      s.disc(v(0, 14, -21.5), v(0, 1, 0), 1.5, .4, 4, Sculpt.OLDBRASS);
      s.disc(v(0, 11, -21.5), v(0, 1, 0), 1.5, .3, 4, Sculpt.OLDBRASS);
      for (int k = 0; k < 4; k++) {
         double a = Math.PI / 4 + Math.PI / 2 * k;
         s.limb(v(Math.cos(a) * 1.7, 11, -21.5 + Math.sin(a) * 1.7), v(Math.cos(a) * 1.7, 14, -21.5 + Math.sin(a) * 1.7), .22, Sculpt.OLDBRASS);
      }
      s.limb(v(0, 5, 20), v(0, 12, 32), .9, HULL);
      s.shard(v(0, 6, 21), v(0, 1, 24), 1.4, Sculpt.GOLD);
      for (int m = 0; m < 2; m++) {
         double mz = m == 0 ? 7 : -7, h = m == 0 ? 33 : 28;
         s.bone("ship", "", null);
         s.limb(v(0, 0, mz), v(0, h, mz), 1.1, HULL);
         s.disc(v(0, h - 7, mz), v(0, 1, 0), 1.5, .5, 4, HULLDARK);
         for (int k = 0; k < 3; k++) {
            double yy = 12 + k * 8, w = 10 - k * 2.2;
            if (yy > h) {
               break;
            }
            s.bone("ship", "", null);
            s.limb(v(-w, yy, mz + .7), v(w, yy, mz + .7), .6, HULL);
            if (k > 0) {
               for (int q = 0; q < 8; q++) {
                  double u = -w + (q + .5) * w / 4, bow = 2.4 * Math.sin((q + .5) / 8 * Math.PI);
                  if (hash(q, k, m + 3) >= .16) {
                     s.bone("sail" + m, "ship", v(0, 12, mz));
                     s.bar(v(u, yy - .3, mz + 1), v(u * 1.05, yy - 4, mz + 1.4 + bow), v(1, 0, 0), w / 4 + .06, .2, SAIL);
                     s.bar(v(u * 1.05, yy - 4, mz + 1.4 + bow), v(u * 1.1, yy - 7.4 + 3 * hash(q, k, 5), mz + 1), v(1, 0, 0), w / 4 + .06, .2, SAIL);
                  }
                  s.bone("full" + m, "ship", v(0, 12, mz));
                  for (int e = 0; e < 3; e++) {
                     double f0 = Math.sin(e / 3.0 * Math.PI), f1 = Math.sin((e + 1) / 3.0 * Math.PI);
                     s.bar(v(u * (1 + e * .04), yy - .3 - e * 2.5, mz + 1 + (bow + 1.6) * f0), v(u * (1.04 + e * .04), yy - .3 - (e + 1) * 2.5, mz + 1 + (bow + 1.6) * f1), v(1, 0, 0), w / 4 + .1, .22, CANVAS);
                  }
               }
            }
            s.bone("ship", "", null);
            for (int q = 0; q < 9; q++) {
               s.shard(v(-w + q * w / 4, yy - .2, mz + .7), v(-w + q * w / 4, yy - 1.5 - 2.4 * hash(q, k, 7), mz + .7), .4, PALEICE);
            }
         }
         for (int k = -1; k <= 1; k += 2) {
            for (int q = 0; q < 4; q++) {
               s.limb(v(k * 6.4, 4, mz - 3 + q * 2), v(0, h - 5, mz), .16, INK);
            }
            for (int q = 1; q < 6; q++) {
               double t = q / 7.0;
               s.limb(v(k * 6.4 * (1 - t), 4 + (h - 9) * t, mz - 3 * (1 - t)), v(k * 6.4 * (1 - t), 4 + (h - 9) * t, mz + 3 * (1 - t)), .12, INK);
            }
         }
      }
      // the helm, and at the end a hat on it
      s.bone("helm", "ship", v(0, 10.4, -15));
      s.ring(v(0, 10.4, -15), v(0, 0, 1), 1.5, .22, .22, 12, HULLDARK, 0);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI * i / 4;
         s.limb(v(Math.cos(a) * 2.1, 10.4 + Math.sin(a) * 2.1, -15), v(-Math.cos(a) * 2.1, 10.4 - Math.sin(a) * 2.1, -15), .18, HULL);
      }
      s.disc(v(0, 10.4, -15), v(0, 0, 1), .4, .4, 4, Sculpt.OLDBRASS);
      s.bone("ship", "", null);
      s.limb(v(0, 7.4, -14.6), v(0, 10.4, -14.6), .5, HULLDARK);
      s.bone("hat", "ship", v(1.4, 12, -15));
      s.bar(v(.2, 12.1, -15.2), v(2.8, 12.1, -15.2), v(0, 0, 1), 1.4, .22, INK);
      s.box(.9, 12.1, -15.8, 2.1, 12.9, -14.6, INK);
      s.box(1.3, 12.3, -14.6, 1.7, 12.7, -14.4, Sculpt.GOLD);
   }

   /** The Patience: a hull broken off at both ends, seen from inside and out. Its floor is y 0, its deck overhead y 9, its long axis z. */
   static void patience(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("hulk", "root", v(0, 0, 0));
      for (int i = -19; i <= 19; i++) {
         double z = i, end = Math.abs(i) / 19.0;
         for (int k = -1; k <= 1; k += 2) {
            for (int row = 0; row < 6; row++) {
               // planks are gone at the ends, and here and there the sky looks in
               if (end > .82 && hash(i, row + k, 5) < (end - .74) * 3.4 || hash(i, row * 3 + k, 6) < .05) {
                  continue;
               }
               double y0 = -1.4 + row * 1.9, y1 = y0 + 1.86, x0 = side(y0), x1 = side(y1);
               s.bar(v(k * x0, y0, z), v(k * x1, y1, z), v(0, 0, 1), 1.02, .3, (row + (i + 19) / 5) % 3 == 0 ? HULLDARK : HULL);
            }
            if (i % 3 == 0) {
               for (int row = 0; row < 4; row++) {
                  double y0 = -1 + row * 2.8, y1 = y0 + 2.9;
                  s.bar(v(k * (side(y0) - .35), y0, z), v(k * (side(y1) - .35), y1, z), v(0, 0, 1), .5, .5, HULLDARK);
               }
               s.limb(v(k * 5.2, 7.6, z), v(k * 3.4, 9.1, z), .36, HULLDARK);
            }
            if (i % 2 == 0) {
               s.shard(v(k * (side(5) + .2), 5.4 + 2 * hash(i, k + 1, 8), z), v(k * (side(3) + .25), 2.6 + 2 * hash(i, k + 1, 8), z), .34, PALEICE);
               s.shard(v(k * 4.9, 9.1, z + .4), v(k * 4.9, 7.6 + hash(i, k + 1, 9), z + .4), .22, PALEICE);
            }
         }
         if (end < .9 || hash(i, 1, 10) > .5) {
            for (int k = 0; k < 4; k++) {
               if (hash(i, k, 11) > .07) {
                  s.box(-5.9 + k * 2.95, 9.1, z - .51, -5.9 + (k + 1) * 2.95, 9.4, z + .51, (k + i / 4) % 3 == 0 ? HULLDARK : HULL);
               }
            }
         }
         if (i % 3 == 0) {
            s.box(-5.6, 8.6, z - .25, 5.6, 9.1, z + .25, HULLDARK);
         }
      }
      // on deck: rails, stumps of two masts, snow
      for (int k = -1; k <= 1; k += 2) {
         for (int i = -17; i <= 17; i += 2) {
            if (hash(i, k + 1, 12) > .25) {
               s.limb(v(k * 5.9, 9.4, i), v(k * 5.9, 10.7, i), .22, HULL);
               s.box(k * 5.9 - .2, 10.6, i - 1.02, k * 5.9 + .2, 10.9, i + 1.02, hash(i, k + 1, 13) > .5 ? SNOW : HULL);
            }
         }
      }
      for (int m = -1; m <= 1; m += 2) {
         s.limb(v(0, 9.2, m * 8), v(.5 * m, 13.4 + m, m * 8 + .7), 1.1, HULL);
         s.shard(v(.5 * m, 13.2 + m, m * 8 + .7), v(.9 * m, 15.6 + m, m * 8 + 1), .8, HULLDARK);
         s.limb(v(0, 0, m * 8), v(0, 9.2, m * 8), .9, HULLDARK);
         s.ring(v(0, 2, m * 8), v(0, 1, 0), .62, .12, .24, 8, OLDIRON, 0);
      }
      // what she carried: guns at their ports, hammocks, a table laid
      for (int k = -1; k <= 1; k += 2) {
         for (int i = -1; i <= 1; i++) {
            double z = i * 6 + 3;
            s.limb(v(k * 3.7, .85, z), v(k * 5.7, 1.05, z), .56, OLDIRON);
            s.limb(v(k * 3.5, .85, z), v(k * 4, .88, z), .7, OLDIRON);
            s.box(k * 4.6 - .8, .2, z - .45, k * 4.6 + .8, .62, z + .45, HULL);
            for (int w = -1; w <= 1; w += 2) {
               s.disc(v(k * 4.6 + .5 * w, .24, z + .5), v(0, 0, 1), .26, .12, 4, HULLDARK);
               s.disc(v(k * 4.6 + .5 * w, .24, z - .5), v(0, 0, 1), .26, .12, 4, HULLDARK);
            }
         }
         for (int i = 0; i < 4; i++) {
            double z = -13.5 + i * 8;
            for (int q = 0; q < 6; q++) {
               double t = q / 6.0, t1 = (q + 1) / 6.0;
               s.bar(v(k * 3.7, 6.6 - 4.4 * t * (1 - t), z - 1.6 + 3.2 * t), v(k * 3.7, 6.6 - 4.4 * t1 * (1 - t1), z - 1.6 + 3.2 * t1), v(1, 0, 0), q == 0 || q == 5 ? .2 : .85, .1, SAIL);
            }
         }
      }
      // aurora light comes through her broken deck
      for (int i = 0; i < 5; i++) {
         double z = -12 + i * 6;
         s.shard(v(1.5 - i % 3, 9.1, z), v(1.6 - i % 3, 6.4 + hash(i, 4, 4), z), .5, WATER[5]);
      }
   }

   private static double side(double y) {
      return y < 2 ? 5.1 + .35 * Math.max(0, y) : 5.8 + .3 * Math.sin((y - 2) / 7 * Math.PI);
   }

   /** Seven masts of a fleet under the ice; each on three bones, so that it can fall any way. */
   static void masts(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < GateS2Ground.MASTS.length; i++) {
         double x = GateS2Ground.MASTS[i][0] - 56, z = GateS2Ground.MASTS[i][1] + 12, h = 13 + i % 3, turn = i * 47;
         s.blocksAt(x, 0, z, 0);
         double[] foot = v(0, .4, 0);
         s.bone("way" + i, "root", foot);
         s.bone("tip" + i, "way" + i, foot);
         s.bone("mast" + i, "tip" + i, foot);
         s.blocksAt(x, 0, z, turn);
         s.limb(v(0, 0, 0), v(0, h * .6, 0), 1.06, HULL);
         s.limb(v(0, h * .55, 0), v(0, h, 0), .7, HULL);
         for (int k = 0; k < 3; k++) {
            s.disc(v(0, 1.4 + k * h * .28, 0), v(0, 1, 0), .66, .24, 4, OLDIRON);
         }
         double w = 3.6 - i % 2 * .6, y = h * .72;
         s.limb(v(-w, y - .4 + i % 3 * .3, .5), v(w, y + .3 - i % 2 * .5, .5), .42, HULL);
         for (int q = 0; q < 7; q++) {
            double u = -w + (q + .5) * w / 3.5;
            if (hash(i, q, 15) > .3) {
               double l = 1.4 + 3.2 * hash(i, q, 16);
               s.bar(v(u, y - .2, .75), v(u + .1, y - .2 - l * .55, 1.5), v(1, 0, 0), w / 3.5 + .05, .1, SAIL);
               s.bar(v(u + .1, y - .2 - l * .55, 1.5), v(u + .1, y - .2 - l, 1.2), v(1, 0, 0), w / 3.5 + .05, .1, SAIL);
            }
            s.shard(v(u, y - .2, .45), v(u, y - 1 - hash(i, q, 17), .45), .2, PALEICE);
         }
         for (int k = -1; k <= 1; k += 2) {
            s.limb(v(k * 1.5, .1, .4), v(0, h * .7, 0), .1, INK);
            s.limb(v(k * 1.5, .1, -.8), v(0, h * .7, 0), .1, INK);
         }
         s.shard(v(0, h - .2, 0), v(.2, h + 1.2, .1), .5, SNOW);
         // the ice it stands in stays when it falls
         s.bone("root", "", null);
         for (int k = 0; k < 6; k++) {
            double a = Math.PI * 2 * k / 6;
            s.shard(v(Math.cos(a) * .4, 0, Math.sin(a) * .4), v(Math.cos(a) * 1.3, .5 + .6 * hash(i, k, 18), Math.sin(a) * 1.3), .4, k % 2 == 0 ? ICE : SNOW);
         }
      }
   }

   // ---------------------------------------------------------------- the lightning

   /** Joints of the bolt from the top: seen at first 9, one more with each heartbeat, all at the end. */
   static final int BOLTS = 28;

   private static double[] joint(int k) {
      double t = k / (double)BOLTS, q = k == BOLTS ? 0 : 1;
      return v(46 - 44 * t + q * (hash(k, 1, 41) - .5) * 9, 122 * (1 - t), -28 + 54 * t + q * (hash(k, 2, 41) - .5) * 7);
   }

   static void bolt(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int k = 0; k < BOLTS; k++) {
         s.bone("b" + k, "root", v(0, 0, 0));
         double[] a = joint(k), b = joint(k + 1);
         double w = 1.5 - k * .025;
         s.limb(a, b, w, BOLT);
         s.limb(v(a[0] + .3, a[1], a[2] - .5), v(b[0] + .3, b[1], b[2] - .5), w * 1.35, BOLTEDGE);
         if (k % 3 == 1) {
            double[] p = a;
            for (int j = 0; j < 4; j++) {
               double[] e = v(p[0] + (hash(k, j, 42) - .3) * 9, p[1] - 4.5, p[2] + (hash(k, j, 43) - .5) * 6);
               s.limb(p, e, .7 - j * .13, BOLTEDGE);
               p = e;
            }
         }
      }
   }

   /** Where it comes down at last, on the anchor. */
   static void strike(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      double[] p = v(6, 60, -8);
      for (int k = 0; k < 11; k++) {
         double t = (k + 1) / 11.0;
         double[] q = k == 10 ? v(0, 4.6, 0) : v(6 * (1 - t) + (hash(k, 1, 44) - .5) * 4, 60 - 55 * t, -8 * (1 - t) + (hash(k, 2, 44) - .5) * 4);
         s.limb(p, q, 1.3, BOLT);
         s.limb(v(p[0], p[1], p[2] - .4), v(q[0], q[1], q[2] - .4), 1.9, BOLTEDGE);
         p = q;
      }
      for (int k = 0; k < 9; k++) {
         double a = Math.PI * 2 * k / 9;
         double[] q = v(Math.cos(a) * 2.4, .15, Math.sin(a) * 2.4);
         s.limb(v(0, .5, 0), q, .3, BOLT);
         s.limb(q, v(Math.cos(a + .3) * (4 + 3 * hash(k, 1, 45)), .1, Math.sin(a + .3) * (4 + 3 * hash(k, 1, 45))), .16, BOLTEDGE);
      }
   }

   // ---------------------------------------------------------------- what crosses the ice

   private static void tumble(SculptProps s, double x, double wide, double high, double deep, int seed, int parts) {
      for (int i = 0; i < parts; i++) {
         double t = hash(i, seed, 71), u = x + (hash(i, seed, 72) - .5) * wide, z = (hash(i, seed, 73) - .5) * deep, h = high * Math.max(.2, 1 - Math.pow(Math.abs(z) / deep * 1.7, 2));
         double w = 1 + Math.floor(hash(i, seed, 74) * 3) * .8;
         s.shard(v(u, h * t * .7 - .8, z - .5), v(u + (hash(i, seed, 75) - .5) * 3, h * (.35 + .65 * t) + .6, z + 1.5 + 2 * hash(i, seed, 76)), w, i % 4 == 0 ? WATER[5] : i % 3 == 0 ? PALEICE : FOAM);
      }
   }

   static final int SURGE = 24;

   /** The water when it comes: pieces ten wide, their front at z 0. */
   static void surge(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < SURGE; i++) {
         double x = (i - SURGE / 2) * 10 + 5;
         s.bone("s" + i, "root", v(x, 0, 0));
         for (int k = 0; k < 3; k++) {
            s.bar(v(x - 5.4, .6 + k * 1.2, -4 - k * 2.6), v(x + 5.4, .8 + k * 1.2, -4 - k * 2.6), v(0, 0, 1), 7, 3, WATER[3 + k]);
         }
         tumble(s, x, 11, 7, 12, 100 + i, 9);
      }
   }

   static final int CALM = 46;

   /** The open sea of the morning, in strips ten deep from z -230; a round hole for the floe. */
   static void calm(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < CALM; i++) {
         double z = -230 + i * 10 + 60;
         s.bone("c" + i, "root", v(0, 0, z + 5));
         for (int x = -230; x < 230; x += 10) {
            double wz = -230 + i * 10 + 5, near = Math.max(0, Math.hypot(Math.max(0, Math.abs(x + 5) - 5), Math.max(0, Math.abs(wz - GateS2Ground.LEE_Z) - 5)));
            if (near >= 29.6) {
               sea(s, x, z, 10, i * 50 + x);
               continue;
            }
            for (int q = 0; q < 25; q++) {
               double sx = x + q % 5 * 2, sz = z + q / 5 * 2;
               if (Math.hypot(sx + 1, sz + 1 - 60 - GateS2Ground.LEE_Z) > 29.8) {
                  sea(s, sx, sz, 2, q + x);
               }
            }
         }
      }
   }

   private static void sea(SculptProps s, double x, double z, double wide, int seed) {
      double y = -.95 - .12 * hash(seed, (int)z, 81);
      s.box(x - .05, y - 1.2, z - .05, x + wide + .05, y, z + wide + .05, hash(seed, (int)z, 82) > .72 ? DAYSEAL : DAYSEA);
   }

   /** A swell under the ice of the Lee: ten pieces six wide, across the middle. */
   static void roll(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 10; i++) {
         double x = -30 + i * 6;
         s.bone("r" + i, "root", v(x + 3, -1.8, 0));
         for (int k = 0; k < 4; k++) {
            double a = x + k * 1.5;
            s.bar(v(a + .75, -.3, -2), v(a + .75, 1.3, -.7), v(1, 0, 0), 1.52, .5, k % 2 == 0 ? ICE : DEEPICE);
            s.bar(v(a + .75, 1.25, -.9), v(a + .75, 1.55, .6), v(1, 0, 0), 1.52, .5, k == 2 ? SNOW : ICE);
            s.bar(v(a + .75, 1.5, .4), v(a + .75, -.3, 2), v(1, 0, 0), 1.52, .5, k % 2 == 0 ? DEEPICE : ICE);
            s.shard(v(a + .7, 1.4, .3), v(a + .4 + hash(i, k, 91), 1.7, 1.9), .34, FOAM);
         }
         s.limb(v(x + .3, 1.72, 0), v(x + 5.7, 1.72, .1), .14, WARN);
      }
   }

   static void spar(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("spar", "root", v(0, .45, 0));
      s.limb(v(0, .45, -1.5), v(0, .45, 1.5), .78, HULL);
      s.limb(v(0, .45, -1.75), v(0, .45, 1.75), .56, HULLDARK);
      for (int k = -1; k <= 1; k++) {
         s.disc(v(0, .45, k), v(0, 0, 1), .47, .22, 4, OLDIRON);
      }
      s.shard(v(.2, .7, .5), v(.7, .9, .7), .24, PALEICE);
      s.shard(v(-.2, .2, -.6), v(-.7, 0, -.7), .24, PALEICE);
   }

   static void ball(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      double[][] at = {{0, .42, 0, .42}, {-.55, .26, -1.1, .26}, {.5, .26, -.8, .26}};
      for (int i = 0; i < 3; i++) {
         s.bone("ball" + i, "root", v(at[i][0], at[i][1], at[i][2]));
         for (int k = 0; k < 3; k++) {
            s.disc(v(at[i][0], at[i][1], at[i][2]), k == 0 ? v(1, 0, 0) : k == 1 ? v(0, 1, 0) : v(0, 0, 1), at[i][3], at[i][3] * .9, 4, k == 0 ? OLDIRON : RUST);
         }
      }
   }

   /** A breaker that stands over the wall in the mouth, curling outward (+z). */
   static void breaker(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("breaker", "root", v(0, 0, 0));
      for (int i = -8; i <= 8; i++) {
         double x = i * .95, h = 8.4 - Math.abs(i) * .25 + 1.2 * hash(i, 1, 95);
         double[] last = v(x, -.5, .9);
         for (int k = 1; k <= 7; k++) {
            double t = k / 7.0;
            double[] p = v(x, h * Math.sin(t * Math.PI * .62), 1 - .8 * Math.sin(t * 3) + 3.4 * Math.pow(t, 3));
            s.bar(last, p, v(1, 0, 0), 1, .7, k == 7 ? SNOW : WATER[Math.min(6, 1 + k - (i % 4 == 0 ? 0 : 1))]);
            last = p;
         }
         s.shard(last, v(x + hash(i, 2, 95) - .5, last[1] - 1.6 - hash(i, 3, 95), last[2] + 1), .6, i % 2 == 0 ? SNOW : PALEICE);
         s.shard(v(x, 0, 1.6), v(x, .9 + hash(i, 4, 95), 2.3), .7, FOAM);
      }
   }

   /** The Constancy's own light, on a broken stand: what a hold is about. */
   static void lamp(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 7; i++) {
         double a = Math.PI * 2 * i / 7;
         s.shard(v(Math.cos(a) * .3, -.1, Math.sin(a) * .3), v(Math.cos(a) * 1, .3 + .4 * hash(i, 1, 96), Math.sin(a) * 1), .34, i % 2 == 0 ? ICE : SNOW);
      }
      s.limb(v(0, 0, 0), v(.08, 1.15, 0), .5, HULL);
      s.shard(v(.3, .1, .1), v(.7, .9, .2), .24, HULLDARK);
      s.disc(v(.08, 1.2, 0), v(0, 1, 0), .52, .16, 5, Sculpt.OLDBRASS);
      s.disc(v(.08, 1.34, 0), v(0, 1, 0), .4, .14, 5, Sculpt.BRASS);
      s.bone("light", "root", v(.08, 1.7, 0));
      s.disc(v(.08, 1.72, 0), v(0, 1, 0), .24, .6, 4, LAMPC);
      s.bone("root", "", null);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6;
         s.limb(v(.08 + Math.cos(a) * .36, 1.36, Math.sin(a) * .36), v(.08 + Math.cos(a) * .36, 2.1, Math.sin(a) * .36), .06, Sculpt.BRASS);
      }
      s.ring(v(.08, 1.72, 0), v(0, 1, 0), .38, .05, .05, 8, Sculpt.BRASS, 0);
      s.disc(v(.08, 2.14, 0), v(0, 1, 0), .46, .1, 5, Sculpt.OLDBRASS);
      s.disc(v(.08, 2.28, 0), v(0, 1, 0), .28, .2, 4, Sculpt.BRASS);
      s.ring(v(.08, 2.5, 0), v(0, 0, 1), .16, .05, .05, 7, Sculpt.BRASS, 0);
   }

   /** A boat folded from a chart, on the crest of one small wave. Bow along +z. */
   static void boat(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("wave", "root", v(0, 0, 0));
      for (int i = -4; i <= 4; i++) {
         double x = i * .13, h = .5 * Math.cos(i / 4.0 * 1.2);
         s.bar(v(x, -.05, -.5), v(x, h, -.06), v(1, 0, 0), .135, .1, WATER[3 + (i & 1)]);
         s.bar(v(x, h, -.08), v(x, h * .8, .22), v(1, 0, 0), .135, .09, WATER[5]);
         s.shard(v(x, h * .85, .2), v(x, h * .55, .36), .07, SNOW);
      }
      s.bone("boat", "root", v(0, .5, -.05));
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(0, .5, -.28), v(k * .1, .68, 0), v(0, 0, 1), .2, .02, PAPER);
         s.bar(v(k * .02, .52, -.26), v(k * .1, .7, -.02), v(0, 1, 0), .14, .02, PAPER);
         s.bar(v(k * .1, .7, -.02), v(k * .02, .6, .24), v(0, 1, 0), .14, .02, PAPER);
         s.limb(v(k * .115, .66, -.12), v(k * .115, .69, .1), .012, INKLINE);
      }
      s.box(-.09, .53, -.2, .09, .55, .16, PAPER);
      s.bar(v(0, .55, -.14), v(0, .86, -.02), v(0, 0, 1), .14, .02, PAPER);
      s.bar(v(0, .55, .1), v(0, .86, -.02), v(0, 0, 1), .14, .02, PAPER);
      s.bone("pool", "root", v(0, 0, 0));
      s.disc(v(0, .02, 0), v(0, 1, 0), .62, .04, 6, WATER[4]);
   }

   /** The star a lead cracks into the ice. */
   static void star(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9 + .3 * hash(i, 1, 97), r = .7 + .9 * hash(i, 2, 97);
         double[] p = v(Math.cos(a) * r * .5, .03, Math.sin(a) * r * .5);
         s.limb(v(0, .03, 0), p, .09, FOAM);
         s.limb(p, v(Math.cos(a + .3) * r * 1.3, .03, Math.sin(a + .3) * r * 1.3), .05, FOAM);
      }
      s.disc(v(0, .02, 0), v(0, 1, 0), .4, .03, 5, WATER[1]);
   }

   /** The rope between two Stillhands: ten pieces that are pulled out to the length needed. */
   static void rope(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 10; i++) {
         double x = i / 10.0 - .5;
         s.bone("rope" + i, "root", v(x + .05, .7, 0));
         s.limb(v(x - .005, .7, 0), v(x + .105, .7, 0), .1, ROPE);
         s.limb(v(x, .78, 0), v(x + .1, .78, 0), .035, WARN);
      }
   }

   /** Foam that runs out over the north strip when he pulls the lip down. */
   static void spill(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 9; i++) {
         double x = -24 + i * 6;
         s.bone("p" + i, "root", v(x, 0, 0));
         tumble(s, x, 7, 1.6, 6, 300 + i, 7);
         s.bar(v(x - 3.2, .1, -1), v(x + 3.2, .2, -1), v(0, 0, 1), 8, .8, WATER[4]);
      }
   }

   /** What is left of him: his coat, and the hat on the last of the water. */
   static void coat(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("water", "root", v(0, 0, 0));
      s.disc(v(0, .04, 0), v(0, 1, 0), 2.6, .06, 8, WATER[4]);
      s.disc(v(.8, .05, .6), v(0, 1, 0), 1.6, .06, 7, WATER[5]);
      s.bone("root", "", null);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9;
         s.bar(v(Math.cos(a) * .3, .28, Math.sin(a) * .3), v(Math.cos(a) * (1.6 + .6 * hash(i, 1, 98)), .12, Math.sin(a) * (1.4 + .6 * hash(i, 2, 98))), v(-Math.sin(a), 0, Math.cos(a)), 1.1, .14, GateS2Bodies.COAT);
      }
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(k * .6, .3, -.8), v(k * 2.3, .16, -1.5), v(0, 0, 1), .8, .2, GateS2Bodies.COAT);
         for (int i = 0; i < 3; i++) {
            s.box(k * .3 - .06, .36, -.3 + i * .4, k * .3 + .06, .42, -.18 + i * .4, Sculpt.GOLD);
         }
      }
      s.bone("hat", "root", v(1.5, .3, 1.4));
      s.bar(v(.3, .22, 1.4), v(2.7, .22, 1.4), v(0, 0, 1), 1.3, .2, INK);
      s.box(.9, .24, .8, 2.1, .95, 1.9, INK);
      s.bar(v(.3, .3, 1.9), v(1.5, 1, 2.1), v(0, 1, 0), .6, .14, INK);
      s.bar(v(2.7, .3, 1.9), v(1.5, 1, 2.1), v(0, 1, 0), .6, .14, INK);
      s.box(1.38, .55, 2.08, 1.62, .9, 2.2, Sculpt.GOLD);
   }

   /** The dark ring under the ice where he comes up in a hunt. */
   static void depth(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("dark", "root", v(0, 0, 0));
      s.disc(v(0, .03, 0), v(0, 1, 0), 2.7, .04, 9, WATER[0]);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12, r = 2.5 + 1.5 * hash(i, 1, 99);
         s.limb(v(Math.cos(a) * 1.2, .07, Math.sin(a) * 1.2), v(Math.cos(a + .2) * r, .07, Math.sin(a + .2) * r), .1, FOAM);
      }
      s.ring(v(0, .1, 0), v(0, 1, 0), 3, .1, .16, 24, WARN, 0);
   }
}
