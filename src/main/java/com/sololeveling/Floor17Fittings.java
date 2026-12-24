package com.sololeveling;

import static com.sololeveling.Floor17Statues.FOLD;
import static com.sololeveling.Floor17Statues.HOLLOW;
import static com.sololeveling.Floor17Statues.MARBLE;
import static com.sololeveling.Floor17Statues.SHADE;
import static com.sololeveling.Floor17Statues.band;
import static com.sololeveling.Floor17Statues.v;

/** What stands and hangs in the Hall of Heirs beside its statues: thrones, ribs, candles, the curtain, nine robes, ten frames. */
final class Floor17Fittings {
   static final Sculpt.Mat VELVET = Sculpt.mat(Sculpt.CLOTH, 0, .05, 0x7c3a50, 0x6f3347, 0x88435a), VELVETD = Sculpt.mat(Sculpt.CLOTH, 0, .05, 0x4d2333, 0x431e2c, 0x57293b),
      CREPE = Sculpt.mat(Sculpt.CLOTH, 0, .03, 0x6d6a74, 0x625f69, 0x777480), CREPED = Sculpt.mat(Sculpt.CLOTH, 0, .03, 0x4b4852, 0x44414b, 0x53505a), WAX = Sculpt.mat(Sculpt.ROCK, .1, 0, 0xd8cdb8, 0xcbbfa8),
      CANVAS = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0xa79d8b, 0x9b917f, 0xb1a795), STAIN = Sculpt.mat(Sculpt.ROCK, 0, 0, 0x3d2450, 0x342044), DUSK = Sculpt.mat(Sculpt.GLOW, 1.2, 0, 0xe79ab0),
      FLAME = Sculpt.mat(Sculpt.GLOW, 5, 0, 0xffd9a0), FLAMEB = Sculpt.mat(Sculpt.GLOW, 4, 0, 0xff9c48);
   private static final String[] NUMERALS = {"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX"};
   private static final double PI = Math.PI;
   private final SculptProps s;

   Floor17Fittings(SculptProps s) {
      this.s = s;
   }

   /** Everything of the hall that does not move alone. */
   void hall() {
      Floor17Statues marble = new Floor17Statues(s);
      for (int i = 0; i < 8; i++) {
         marble.heir(i);
         this.rim(i);
         this.corona(i);
         this.throne(i);
      }
      marble.ninth();
      this.vaults();
      this.steps();
      for (int z : Floor17.CANDLES) {
         this.candles(-9, z);
         this.candles(9, z);
      }
      this.court();
      this.curtain();
      this.robes();
      this.frames();
      this.chair();
   }

   private void part(String name) {
      s.bone(name, "root", null);
      s.blocksAt(0, 0, 0, 0);
   }

   // ---------------------------------------------------------------- the building's own carving

   private void rib(double[][] p, double wide, double deep, double[] side) {
      for (int i = 0; i + 1 < p.length; i++) {
         s.bar(p[i], Sculpt.mix(p[i], p[i + 1], 1.03), side == null ? Sculpt.cross(Sculpt.sub(p[i + 1], p[i]), v(0, 1, 0)) : side, wide, deep, MARBLE);
      }
   }

   private void vaults() {
      for (int b = 0; b < 4; b++) {
         int[] bay = Floor17Room.BAYS[b];
         double mid = (bay[0] + bay[1]) / 2.0, far = (bay[0] - bay[1]) / 2.0;
         for (int q = -1; q <= 1; q += 2) {
            this.part("vault" + b + q);
            for (int w = -1; w <= 1; w += 2) {
               double[][] out = new double[10][], in = new double[10][];
               for (int i = 0; i < 10; i++) {
                  double u = i / 9.0, x = q * 34.6 * u, y = Floor17Room.arch(x, bay[3]) - .15;
                  out[i] = v(x, y, mid + w * far * u);
                  in[i] = v(x, y, mid + w * far * (1 - u));
               }
               this.rib(out, .9, .9, null);
               this.rib(in, .7, .75, null);
               s.disc(v(q * 17.3, Floor17Room.arch(17.3, bay[3]) - .5, mid + w * far * .5), v(q * .3, 1, 0), 1.1, .5, 6, Sculpt.OLDBRASS);
               s.disc(v(q * 17.3, Floor17Room.arch(17.3, bay[3]) - .8, mid + w * far * .5), v(q * .3, 1, 0), .6, .5, 5, Sculpt.GOLD);
            }
            double[][] over = new double[10][];
            for (int i = 0; i < 10; i++) {
               double x = q * 34.6 * i / 9;
               over[i] = v(x, Floor17Room.arch(x, bay[3]) - .1, mid);
            }
            this.rib(over, 1.1, 1, v(0, 0, 1));
         }
         // the boss: a crown's eight points round nothing
         this.part("boss" + b);
         double y = bay[3] - .8;
         s.disc(v(0, y, mid), v(0, 1, 0), 2.2, .7, 8, MARBLE);
         s.ring(v(0, y - .4, mid), v(0, 1, 0), 1.6, .3, .5, 8, Sculpt.GOLD, 0);
         for (int i = 0; i < 8; i++) {
            double a = PI * 2 * i / 8, r = (i & 1) == 0 ? 3.4 : 2.7;
            s.limb(v(Math.cos(a) * 1.6, y - .4, mid + Math.sin(a) * 1.6), v(Math.cos(a) * r, y - .15, mid + Math.sin(a) * r), .34, Sculpt.GOLD);
         }
      }
      // mouldings round the arches, at both of their faces
      for (int b = 0; b < 4; b++) {
         int crown = Floor17Room.BAYS[b][3];
         double north = Floor17Room.BAYS[b][1] - (b == 3 ? 3.6 : 4.6), south = Floor17Room.BAYS[b][1] - .3;
         for (int f = 0; f < 2; f++) {
            this.part("arch" + b + f);
            double z = f == 0 ? north : south;
            double[][] p = new double[21][];
            for (int i = 0; i < 21; i++) {
               double x = -35 + 3.5 * i;
               p[i] = v(x, Floor17Room.arch(x, crown) - .75, z);
            }
            this.rib(p, .9, 1.3, v(0, 0, 1));
            if (f == 0) {
               for (int i = 0; i < 21; i++) {
                  p[i][1] += 1.25;
                  p[i][2] -= .25;
               }
               for (int i = 0; i < 20; i++) {
                  s.bar(p[i], Sculpt.mix(p[i], p[i + 1], 1.03), v(0, 0, 1), .5, .34, Sculpt.OLDBRASS);
               }
            }
         }
      }
      // the apse: ribs that would meet over the middle, had the chain not needed the place
      for (int k = 0; k < 9; k++) {
         this.part("apse" + k);
         double a = Math.toRadians(-90 + 22.5 * k);
         double[][] p = new double[9][];
         for (int i = 0; i < 9; i++) {
            double r = 1 + 34 * i / 8.0;
            p[i] = v(Math.sin(a) * r, Floor17Room.dome(r) - .1, -62 - Math.cos(a) * r);
         }
         if (k == 4) {
            p = java.util.Arrays.copyOfRange(p, 0, 5);
         }
         this.rib(p, .9, 1, null);
      }
      this.part("shaft");
      s.ring(v(0, 57.2, -84), v(0, 1, 0), 3.3, .5, .9, 16, Sculpt.OLDBRASS, 0);
      s.ring(v(0, 56.8, -84), v(0, 1, 0), 2.8, .3, .4, 16, Sculpt.GOLD, 0);
   }

   /** Marble noses on every step, and the runner laid over them. */
   private void steps() {
      int n = 0;
      for (int z = 42; z >= -50; z--) {
         int h = Floor17Room.half(z), was = Floor17Room.half(z + 1);
         if (h == was) {
            continue;
         }
         if (n++ % 4 == 0) {
            this.part("steps" + z);
         }
         double y = h / 2.0, e = z + .5;
         for (int q = -1; q <= 1; q += 2) {
            for (int i = 0; i < 2; i++) {
               s.box(q * (3.5 + i * 12), y - .09, e - .16, q * (15.4 + i * 12), y + .03, e + .06, MARBLE);
            }
            s.box(q * 2.62, y - .02, e - 1, q * 3.45, y + .05, e + .08, Sculpt.BRASS);
         }
         s.box(-2.6, y - .02, e - 1.02, 2.6, y + .06, e + .1, Sculpt.RED);
         s.box(-2.6, y - .52, e + .02, 2.6, y - .01, e + .09, Sculpt.RED);
         s.bar(v(-2.9, y - .44, e + .13), v(2.9, y - .44, e + .13), v(0, 1, 0), .09, .09, Sculpt.GOLD);
      }
   }

   // ---------------------------------------------------------------- for each heir

   /** A brass rim with one notch filed out of it, and a plate with a numeral. */
   private void rim(int i) {
      int[] h = Floor17Room.HEIRS[i];
      double r = h[2] + .5, y = Floor17Room.half(h[1]) / 2.0 + h[3];
      s.bone("rim" + i, "root", null);
      s.blocksAt(h[0], y, h[1], h[0] < 0 ? 90 : -90);
      this.rims(r, true);
      this.plate(r, h[3], NUMERALS[i]);
   }

   private void rims(double r, boolean notch) {
      for (int q = -1; q <= 1; q += 2) {
         s.box(-r - .14, -.34, q * (r + .02) - .1, r + .14, -.06, q * (r + .02) + .1, q > 0 && notch ? HOLLOW : Sculpt.BRASS);
         s.box(q * (r + .02) - .1, -.35, -r, q * (r + .02) + .1, -.07, r, Sculpt.BRASS);
         s.box(-r - .06, -.62, q * r - .06, r + .06, -.5, q * r + .06, MARBLE);
      }
      if (notch) {
         s.box(-r - .16, -.36, r - .06, -.14, -.05, r + .18, Sculpt.BRASS);
         s.box(.14, -.36, r - .06, r + .16, -.05, r + .18, Sculpt.BRASS);
      }
   }

   private void plate(double r, double high, String numeral) {
      double k = .5 + high * .1, y = -high * .5 - .1;
      s.box(-k * 1.5, y - k * .7, r, k * 1.5, y + k * .7, r + .07, Sculpt.OLDBRASS);
      if (numeral == null) {
         s.box(-k * 1.4, y - k * .6, r + .04, k * 1.4, y + k * .6, r + .1, Sculpt.GOLD);
         return;
      }
      double step = k * .42, x = -(numeral.length() - 1) * step / 2;
      for (char c : numeral.toCharArray()) {
         double z = r + .11, a = y - k * .42, b = y + k * .42;
         if (c == 'I') {
            s.bar(v(x, a, z), v(x, b, z), v(1, 0, 0), k * .13, .06, Sculpt.GOLD);
         } else if (c == 'V') {
            s.bar(v(x - k * .2, b, z), v(x, a, z), v(1, 0, 0), k * .13, .06, Sculpt.GOLD);
            s.bar(v(x + k * .2, b, z), v(x, a, z), v(1, 0, 0), k * .1, .05, Sculpt.GOLD);
         } else {
            s.bar(v(x - k * .2, b, z), v(x + k * .2, a, z), v(1, 0, 0), k * .13, .06, Sculpt.GOLD);
            s.bar(v(x + k * .2, b, z), v(x - k * .2, a, z), v(1, 0, 0), k * .1, .05, Sculpt.GOLD);
         }
         x += step;
      }
   }

   /** Where the grey cloth hangs over a figure: how high, and how wide the hoop is. */
   static double hoop(int i) {
      int[] h = Floor17Room.HEIRS[i];
      return Floor17Room.half(h[1]) / 2.0 + h[3] + h[4] + .06 * (88 - h[1]);
   }

   private void corona(int i) {
      int[] h = Floor17Room.HEIRS[i];
      double r = h[4] * .17, y = hoop(i), top = Floor17Room.arch(25, Floor17Room.BAYS[i / 2][3]);
      this.part("hoop" + i);
      s.blocksAt(h[0], y, h[1], 0);
      s.ring(v(0, 0, 0), v(0, 1, 0), r, .12, .3, 16, Sculpt.OLDBRASS, 0);
      s.ring(v(0, .2, 0), v(0, 1, 0), r + .06, .1, .08, 16, Sculpt.GOLD, 0);
      for (int k = 0; k < 8; k++) {
         double a = PI * 2 * k / 8;
         s.limb(v(Math.cos(a) * r, .1, Math.sin(a) * r), v(Math.cos(a) * r * 1.1, .4 + h[4] * .025 * (1 + (k & 1)), Math.sin(a) * r * 1.1), .1, Sculpt.GOLD);
      }
      for (int k = 0; k < 4; k++) {
         double a = PI * 2 * (k + .5) / 4;
         double[] from = v(Math.cos(a) * r, .1, Math.sin(a) * r), to = v(Math.cos(a) * r * .3, top - y, Math.sin(a) * r * .3);
         int n = 7;
         for (int j = 0; j < n; j++) {
            s.bar(Sculpt.mix(from, to, j / (double)n), Sculpt.mix(from, to, (j + 1.05) / n), (j & 1) == 0 ? v(1, 0, 0) : v(0, 0, 1), .12, .05, Sculpt.IRON);
         }
      }
   }

   /** High back, straight arms, a canopy on two posts. The velvet is in strips, and on the seat it has been made into a nest. */
   private void throne(int i) {
      int[] h = Floor17Room.HEIRS[i];
      int pair = i / 2, q = h[0] < 0 ? -1 : 1;
      double g = Floor17Room.half(h[1]) / 2.0;
      s.bone("throne" + i, "root", null);
      s.blocksAt(q * 17, g + 2, h[1], q < 0 ? 90 : -90);
      this.seat(pair, i);
      // the cup it was given in: a thimble for the first, a bowl for the last
      double r = new double[] {.13, .22, .36, .6}[pair];
      this.cup(v(1.5 + r + pair * .35, -1, 2.2 - pair * .2), r);
      double w = wide(pair);
      s.bone("flame" + i, "root", s.w(v(w, 1.55, 1)) == null ? null : v(w, 1.62, 1));
      s.shard(v(w, 1.6, 1), v(w, 1.92, 1), .1, FLAME);
      s.shard(v(w, 1.58, 1), v(w + .01, 1.78, 1), .14, FLAMEB);
   }

   private static double wide(int pair) {
      return new double[] {1.35, 1.5, 1.7, 2.1}[pair];
   }

   private void cup(double[] c, double r) {
      double x = c[0], y = c[1], z = c[2];
      s.disc(v(x, y + r * .15, z), v(0, 1, 0), r * .75, r * .3, 5, Sculpt.OLDBRASS);
      s.limb(v(x, y + r * .2, z), v(x, y + r * 1.2, z), r * .3, Sculpt.BRASS);
      for (int i = 0; i < 8; i++) {
         double a = PI * 2 * i / 8;
         s.bar(v(x + Math.cos(a) * r * .35, y + r * 1.1, z + Math.sin(a) * r * .35), v(x + Math.cos(a) * r, y + r * 2.1, z + Math.sin(a) * r), v(-Math.sin(a), 0, Math.cos(a)), r * .8, r * .14, Sculpt.GOLD);
      }
      s.disc(v(x, y + r * 1.35, z), v(0, 1, 0), r * .55, r * .16, 5, STAIN);
      s.bar(v(x + r * .7, y + r * 1.9, z + r * .5), v(x + r * .35, y + r * 1.2, z + r * .42), v(1, 0, 0), r * .3, r * .12, STAIN);
   }

   private void seat(int pair, int seed) {
      double w = wide(pair), b = Floor17Room.BACKS[pair];
      // the frame
      s.box(-w - .1, -.98, -1.7, w + .1, -.1, 1.55, Sculpt.OAK);
      s.box(-w - .16, -.24, -1.72, w + .16, -.06, 1.62, Sculpt.OLDBRASS);
      s.box(-w + .12, -.8, 1.5, w - .12, -.34, 1.6, VELVETD);
      for (int q = -1; q <= 1; q += 2) {
         s.limb(v(q * w, -1, 1.45), v(q * w, 1.12, 1.35), .3, Sculpt.OAK);
         s.bar(v(q * w, 1.16, -1.7), v(q * w, 1.2, 1.5), v(1, 0, 0), .42, .22, Sculpt.OAK);
         s.bar(v(q * w, 1.3, -1.5), v(q * w, 1.34, 1.3), v(1, 0, 0), .3, .08, VELVET);
         s.disc(v(q * w, 1.12, 1.55), v(1, 0, 0), .27, .46, 6, Sculpt.OLDBRASS);
         s.disc(v(q * w, 1.12, 1.55), v(1, 0, 0), .12, .52, 4, Sculpt.GOLD);
         for (int j = 0; j < 3; j++) {
            s.shard(v(q * w + (j - 1) * .12, -.86, 1.5), v(q * w + (j - 1) * .2, -1, 1.86), .12, Sculpt.GOLD);
            s.limb(v(q * w, -.1, -1 + j * .8), v(q * w, 1.1, -.8 + j * .8), .1, Sculpt.OLDBRASS);
         }
         // the posts of the back
         s.limb(v(q * w, -1, -1.75), v(q * w, b, -1.95), .34, Sculpt.OAK);
         for (int j = 0; j < 3; j++) {
            double y = b * (.3 + j * .3);
            s.box(q * w - .22, y, -2.14, q * w + .22, y + .14, -1.62, Sculpt.GOLD);
         }
         s.shard(v(q * w, b - .1, -1.95), v(q * w * 1.06, b + .9 + pair * .15, -2), .3, Sculpt.GOLD);
         // the canopy's own posts, in front
         s.limb(v(q * (w + .12), -.95, 1.0), v(q * (w + .02), b - .5, .95), .15, Sculpt.OLDBRASS);
         s.disc(v(q * (w + .06), b * .45, .97), v(0, 1, 0), .16, .16, 4, Sculpt.GOLD);
         s.disc(v(q * w, 1.34, 1), v(0, 1, 0), .16, .1, 5, Sculpt.BRASS);
      }
      s.limb(v(w, 1.38, 1), v(w, 1.6, 1), .11, WAX);
      s.bar(v(0, -.1, -1.75), v(0, b * .86, -1.93), v(1, 0, 0), w * 1.9, .16, Sculpt.OAK);
      // velvet, clawed to ribbons from the seat upward
      int n = 7 + pair;
      for (int j = 0; j < n; j++) {
         double x = -w * .84 + w * 1.68 * (j + .5) / n, k = Sculpt.hash(j, seed, 21), y0 = b * (k < .35 ? .52 : .16 + .2 * k), z = -1.76 - .012 * j % 3;
         s.bar(v(x + (k - .5) * .1, y0, z + .1 + k * .08), v(x, b * .83, z - .06), v(1, 0, 0), w * 1.6 / n, .06 + k * .03, k > .6 ? VELVETD : VELVET);
         if (k < .6) {
            s.bar(v(x, y0 + .1, z + .14), v(x + (k - .3) * .5, y0 - .5 - k, z + .5), v(1, 0, 0), w * .9 / n, .05, VELVET);
         }
      }
      // over the back a half round, with a ring cut in it the size of one crown
      s.bar(v(-w, b * .86, -1.93), v(w, b * .86, -1.93), v(0, 1, 0), .2, .3, Sculpt.GOLD);
      for (int j = 0; j < 6; j++) {
         double a = PI * j / 6, c = PI * (j + 1) / 6, r = Math.min(w * .92, b * .16 + .5);
         s.bar(v(Math.cos(a) * w * .95, b * .87 + Math.sin(a) * r, -1.94), v(Math.cos(c) * w * .95, b * .87 + Math.sin(c) * r, -1.94), v(0, 0, 1), .3, .2, Sculpt.OAK);
      }
      s.ring(v(0, b * .87 + .42, -1.86), v(0, 0, 1), .475, .1, .14, 8, Sculpt.GOLD, 0);
      // the canopy leans forward, and hangs in rags
      s.bar(v(0, b - .1, -1.9), v(0, b - .42, 1.05), v(1, 0, 0), w * 2.2, .16, Sculpt.OAK);
      s.bar(v(-w * 1.12, b - .42, 1.08), v(w * 1.12, b - .42, 1.08), v(0, 1, 0), .24, .14, Sculpt.GOLD);
      for (int j = 0; j < n; j++) {
         double x = -w + 2 * w * (j + .5) / n, k = Sculpt.hash(j, seed, 22);
         s.bar(v(x, b - .5, 1.02), v(x + (k - .5) * .16, b - .95 - k * (.5 + pair * .14), 1.06), v(1, 0, 0), 1.9 * w / n, .05, k > .5 ? VELVETD : VELVET);
      }
      // the nest: velvet trodden into a ring, and scales shed like coins
      for (int j = 0; j < 12; j++) {
         double a = PI * 2 * j / 12, c = a + .62, r = w * .8, k = Sculpt.hash(j, seed, 23);
         s.bar(v(Math.cos(a) * r, .02 + k * .1, Math.sin(a) * 1.15), v(Math.cos(c) * r, .1 + k * .16, Math.sin(c) * 1.15), v(0, 1, 0), .3 + k * .16, .34, (j & 1) == 0 ? VELVET : VELVETD);
      }
      s.box(-w * .8, -.08, -1.2, w * .8, .05, 1.2, VELVETD);
      for (int j = 0; j < 9; j++) {
         double x = (Sculpt.hash(j, seed, 24) - .5) * w * 1.9, z = 1.7 + Sculpt.hash(j, seed, 25) * 1.1;
         s.disc(v(x, z < 1.75 ? .1 : z < 2.55 ? -.44 : -.94, z), v(Sculpt.hash(j, seed, 26) - .5, 1, .1), .1, .03, 3, Sculpt.GOLD);
      }
   }

   /** Tall, gold, seven flames. */
   private void candles(int x, int z) {
      double g = Floor17Room.half(z) / 2.0;
      s.bone("stand" + x + "_" + z, "root", null);
      s.blocksAt(x, g, z, 90);
      for (int j = 0; j < 3; j++) {
         double a = PI * 2 * j / 3;
         s.bar(v(Math.cos(a) * .1, .42, Math.sin(a) * .1), v(Math.cos(a) * .55, .08, Math.sin(a) * .55), v(0, 1, 0), .16, .16, Sculpt.OLDBRASS);
         s.disc(v(Math.cos(a) * .56, .07, Math.sin(a) * .56), v(0, 1, 0), .13, .14, 4, Sculpt.GOLD);
      }
      s.limb(v(0, .2, 0), v(0, 3.5, 0), .15, Sculpt.BRASS);
      for (double y : new double[] {.5, 1.5, 2.5, 3.3}) {
         s.disc(v(0, y, 0), v(0, 1, 0), .2, .14, 5, Sculpt.GOLD);
      }
      for (int j = 1; j <= 3; j++) {
         for (int q = -1; q <= 1; q += 2) {
            double r = j * .42, y = 3.62 + .06 * j;
            s.limb(v(0, 2.6 - j * .1 + .4, 0), v(q * r * .72, 2.86 - j * .12 + .3, 0), .09, Sculpt.BRASS);
            s.limb(v(q * r * .7, 2.84 - j * .12 + .3, 0), v(q * r, y, 0), .09, Sculpt.BRASS);
            this.candle(q * r, y, Sculpt.hash(j, x + q, z));
         }
      }
      this.candle(0, 3.62, .9);
      s.bone("lights" + x + "_" + z, "root", v(0, 4, 0));
      for (int j = -3; j <= 3; j++) {
         double y = 3.62 + .06 * Math.abs(j) + .22 + .3 * (j == 0 ? .9 : Sculpt.hash(Math.abs(j), x + (j < 0 ? -1 : 1), z));
         s.shard(v(j * .42, y, 0), v(j * .42, y + .27, 0), .1, FLAME);
      }
   }

   private void candle(double x, double y, double tall) {
      s.disc(v(x, y, 0), v(0, 1, 0), .13, .06, 4, Sculpt.GOLD);
      s.limb(v(x, y, 0), v(x, y + .22 + .3 * tall, 0), .1, WAX);
      s.bar(v(x + .05, y + .1, .03), v(x + .06, y - .12 - tall * .1, .04), v(1, 0, 0), .05, .05, WAX);
   }

   // ---------------------------------------------------------------- the court

   private void court() {
      for (int q = -1; q <= 1; q += 2) {
         s.bone("rimN" + q, "root", null);
         s.blocksAt(q * 25, 14, -64, 0);
         this.rims(5.5, q < 0);
         if (q < 0) {
            this.plate(5.5, 6, "IX");
         }
      }
      // the last plinth: a rim without a notch, and a plate without a name
      this.part("last");
      s.ring(v(0, 14.72, -84), v(0, 1, 0), 6.55, .16, .34, 32, Sculpt.GOLD, 0);
      s.ring(v(0, 13.4, -84), v(0, 1, 0), 6.5, .14, .2, 32, MARBLE, 0);
      s.ring(v(0, 9.6, -84), v(0, 1, 0), 6.55, .3, .5, 32, MARBLE, 0);
      for (int k = 0; k < 40; k++) {
         // a band of carved leaves round its foot
         double a = PI * 2 * k / 40, c = Math.cos(a), n = Math.sin(a);
         if (n > .86) {
            continue;
         }
         s.bar(v(c * 6.55, 10, -84 + n * 6.55), v(c * 6.75, 11 + (k & 1) * .35, -84 + n * 6.75), v(-n, .2, c), .7, .14, FOLD);
      }
      for (int q = -1; q <= 1; q += 2) {
         double a = PI / 2 - q * .72;
         s.at(Math.cos(a) * 1.05, 15, -84 + Math.sin(a) * 1.05, Math.toDegrees(Math.atan2(Math.cos(a), Math.sin(a))), 16);
         this.plate(5.6, 5.4, null);
         s.blocksAt(0, 0, 0, 0);
      }
      for (int k = 1; k <= 14; k++) {
         double y = 8 + k / 2.0, z = -63.5 - k;
         s.box(-2.62, y - .1, z - .18, 2.62, y + .03, z + .06, FOLD);
         if (k % 2 == 0) {
            s.box(-2.6, y - .28, z + .01, 2.6, y - .22, z + .05, Sculpt.GOLD);
         }
      }
      for (int q = -1; q <= 1; q += 2) {
         // a low marble string beside the flight, that nobody need step over
         s.bar(v(q * 2.66, 7.9, -64.2), v(q * 2.66, 14.9, -78.2), v(1, 0, 0), .3, .5, MARBLE);
         s.disc(v(q * 2.66, 8.3, -64.2), v(1, 0, 0), .5, .36, 7, FOLD);
         s.disc(v(q * 2.66, 8.3, -64.2), v(1, 0, 0), .22, .44, 5, Sculpt.GOLD);
      }
      // his throne: he outgrew it. It lies on its side, broken, and his cup is a basin
      s.bone("crushed", "root", null);
      double[][] beams = {{-28.6, 8.3, -75, -22.6, 8.7, -78}, {-28.8, 8.2, -71.6, -23, 8.3, -71}, {-26.6, 8.4, -76.6, -25.4, 10.6, -73.6}, {-24, 8.3, -74, -21.6, 9.8, -71.4}, {-28.4, 8.8, -73.4, -24.4, 9.4, -76}};
      s.blocksAt(0, 0, 0, 0);
      for (double[] b : beams) {
         s.limb(v(b[0], b[1], b[2]), v(b[3], b[4], b[5]), .4, Sculpt.OAK);
         double[] m = Sculpt.mix(v(b[0], b[1], b[2]), v(b[3], b[4], b[5]), .55);
         s.limb(m, Sculpt.mix(m, v(b[3], b[4], b[5]), .16), .52, Sculpt.GOLD);
      }
      s.bar(v(-28, 8.25, -74.4), v(-23, 8.5, -73), v(0, 0, 1), 3.6, .2, Sculpt.OAK);
      for (int j = 0; j < 14; j++) {
         double x = -28.4 + Sculpt.hash(j, 1, 41) * 7, z = -77 + Sculpt.hash(j, 2, 41) * 6.6, t = Sculpt.hash(j, 3, 41) * 6;
         s.bar(v(x, 8.2 + Sculpt.hash(j, 4, 41) * .5, z), v(x + Math.cos(t) * 1.5, 8.12, z + Math.sin(t) * 1.5), v(0, 0, 1), .5, .08, (j & 1) == 0 ? VELVET : VELVETD);
         s.shard(v(x + 1, 8, z), v(x + 1.2, 8.7, z + .3), .16, Sculpt.OAK);
      }
      s.ring(v(-24.4, 8.5, -76.8), v(.5, 1, .2), .475, .1, .14, 8, Sculpt.GOLD, 0);
      this.cup(v(-19.4, 8, -75.6), 1.15);
   }

   /** Sixty wide, forty high, and always shut. */
   private void curtain() {
      int n = 48;
      for (int i = 0; i < n; i++) {
         if (i % 6 == 0) {
            this.part("curtain" + i);
         }
         double a = Math.toRadians(-66 + 132 * (i + .5) / n), k = Sculpt.hash(i, 5, 51), r = 33.3 - (i % 2) * .9 - (i % 3 == 1 ? .4 : 0), sway = (k - .5) * .02;
         double[] side = v(Math.cos(a), 0, Math.sin(a));
         double[] top = v(Math.sin(a) * r, 45.4 - k * .6, -62 - Math.cos(a) * r), mid = v(Math.sin(a + sway) * (r - .2), 26, -62 - Math.cos(a + sway) * (r - .2)), low = v(Math.sin(a - sway) * (r - .8 - k * .5), 8.05, -62 - Math.cos(a - sway) * (r - .8 - k * .5));
         Sculpt.Mat m = i % 2 == 0 ? VELVETD : VELVET;
         s.bar(top, Sculpt.mix(top, mid, 1.02), side, 1.95, .5, m);
         s.bar(mid, low, side, 2.05, .6, m);
         if (i % 2 == 1) {
            s.bar(Sculpt.mix(top, low, .03), Sculpt.mix(top, low, .97), side, .6, 1.3, VELVET);
         }
         s.bar(v(low[0], 8.75, low[2]), v(low[0], 8.05, low[2]), side, 2.1, .76, Sculpt.OLDBRASS);
      }
      for (int i = 0; i < 12; i++) {
         if (i % 4 == 0) {
            this.part("pelmet" + i);
         }
         double a = Math.toRadians(-66 + 132.0 * i / 12), b = Math.toRadians(-66 + 132.0 * (i + 1) / 12), r = 31.8;
         double[] p = v(Math.sin(a) * r, 46, -62 - Math.cos(a) * r), q = v(Math.sin(b) * r, 46, -62 - Math.cos(b) * r);
         s.bar(p, q, v(0, 1, 0), 1, .7, Sculpt.OLDBRASS);
         for (int j = 0; j < 4; j++) {
            // bows of cloth, one inside the other
            double drop = 2.4 + j * 1.6;
            double[] l = Sculpt.mix(p, q, .25), m = Sculpt.mix(p, q, .5), e = Sculpt.mix(p, q, .75);
            l[1] -= drop * .8 + 1;
            m[1] -= drop + 1.2;
            e[1] -= drop * .8 + 1;
            Sculpt.Mat c = (j & 1) == 0 ? VELVET : VELVETD;
            double[] p0 = v(p[0], 45.4 - j * .3, p[2]), q0 = v(q[0], 45.4 - j * .3, q[2]);
            s.bar(p0, l, v(0, 1, 0), 1.7, .5 + j * .06, c);
            s.bar(l, m, v(0, 1, 0), 1.7, .52 + j * .06, c);
            s.bar(m, e, v(0, 1, 0), 1.7, .5 + j * .06, c);
            s.bar(e, q0, v(0, 1, 0), 1.7, .52 + j * .06, c);
            if (j == 3) {
               s.bar(v(l[0], l[1] - .9, l[2]), v(m[0], m[1] - .9, m[2]), v(0, 1, 0), .3, .8, Sculpt.GOLD);
               s.bar(v(m[0], m[1] - .9, m[2]), v(e[0], e[1] - .9, e[2]), v(0, 1, 0), .3, .82, Sculpt.GOLD);
            }
         }
         s.limb(v(p[0], 46, p[2]), v(p[0], 40.5, p[2]), .3, Sculpt.OLDBRASS);
         s.disc(v(p[0], 40.2, p[2]), v(0, 1, 0), .5, 1.1, 5, Sculpt.GOLD);
      }
   }

   // ---------------------------------------------------------------- the two walks

   private static final int[] ROBES = {64, 52, 35, 24, 5, -8, -24, -38, -54};

   /** Nine robes on wooden stands, from a boy's coat to a tent with two small cuffs. */
   private void robes() {
      for (int i = 0; i < 9; i++) {
         double tall = new double[] {1.05, 1.5, 1.95, 2.3, 2.9, 3.5, 4.2, 5, 5.8}[i], wide = new double[] {.34, .42, .5, .52, .7, .9, 1.25, 1.6, 2.5}[i], sleeve = new double[] {.5, .7, 1, 2.1, 2.3, 2.7, 3.3, 3.8, 1.1}[i];
         double y = Floor17Room.half(ROBES[i]) / 2.0;
         s.bone("robe" + i, "root", null);
         s.blocksAt(i == 8 ? -44.6 : -45.6, y, ROBES[i], 90);
         s.box(-.4 - wide * .3, 0, -.12, .4 + wide * .3, .12, .12, Sculpt.OAK);
         s.box(-.12, 0, -.4 - wide * .3, .12, .11, .4 + wide * .3, Sculpt.OAK);
         s.limb(v(0, .1, 0), v(0, tall + .3, 0), .12, Sculpt.OAK);
         s.disc(v(0, tall + .34, 0), v(0, 1, 0), .14, .16, 5, Sculpt.OLDBRASS);
         s.bar(v(-wide, tall - .12, 0), v(wide, tall - .12, 0), v(0, 1, 0), .1, .1, Sculpt.OAK);
         Sculpt.Mat a = i % 3 == 0 ? VELVET : i % 3 == 1 ? CANVAS : CREPE, b = i % 3 == 0 ? VELVETD : i % 3 == 1 ? Sculpt.LINEN : CREPED;
         double low = i < 2 ? tall * .4 : .1;
         Floor17Statues.folds(s, tall, wide * .72, wide * .42, low, wide * 1.12, wide * .8, 0, .02, 12, 0, PI * 2, wide * .11, a, b, 60 + i);
         for (int q = -1; q <= 1; q += 2) {
            double[] sh = v(q * wide * .9, tall - .08, 0), el = v(q * (wide * 1.24), tall - .08 - sleeve * .55, .08), cu = v(q * (wide * 1.2), Math.max(.1, tall - .08 - sleeve), .18);
            double t = i == 8 ? .26 : wide * .42;
            s.limb(v(0, tall, 0), sh, wide * .36, a);
            s.limb(sh, el, t, a);
            s.limb(el, cu, t * 1.12, b);
            s.limb(Sculpt.mix(el, cu, .86), Sculpt.mix(el, cu, 1.02), t * 1.25, Sculpt.OLDBRASS);
            if (i == 3) {
               // to the floor, and a little along it
               s.bar(cu, v(cu[0] + q * .5, .06, .7), v(1, 0, 0), .3, .1, a);
            }
         }
         band(s, 0, tall + .02, 0, wide * .3, wide * .26, .16, .06, 8, b);
         s.disc(v(wide * .42, tall - .2, wide * .42), v(0, 0, 1), .06 + wide * .05, .05, 5, Sculpt.GOLD);
         // a brush, laid ready
         if (i == 0) {
            s.box(.7, .02, .2, 1.05, .1, .32, Sculpt.OAK);
            s.box(.72, .02, .21, 1.03, .06, .31, WAX);
         }
         this.lamp(-47.2, y + 6, ROBES[i] + 5, 90);
      }
   }

   private void lamp(double x, double y, double z, double turn) {
      s.blocksAt(x, y, z, turn);
      s.box(-.14, -.3, -.3, .14, .3, -.2, Sculpt.OLDBRASS);
      s.limb(v(0, -.1, -.2), v(0, -.18, .4), .07, Sculpt.BRASS);
      s.disc(v(0, -.1, .42), v(0, 1, 0), .16, .16, 6, Sculpt.BRASS);
      s.limb(v(0, 0, .42), v(0, .34, .42), .15, FLAMEB);
      s.disc(v(0, .42, .42), v(0, 1, 0), .14, .06, 5, Sculpt.OLDBRASS);
   }

   /** Nine portraits with their faces to the wall. The tenth hangs the right way round, and there is only canvas in it. */
   private void frames() {
      for (int i = 0; i < 10; i++) {
         int z = 66 - i * 13 + (i > 4 ? 2 : 0);
         double y = Floor17Room.half(z) / 2.0 + 3.6, w = .8 + i * .07, h = 1.15 + i * .1;
         s.bone("frame" + i, "root", null);
         s.blocksAt(47.3, y, z, -90);
         boolean seen = i == 9;
         s.box(-w, -h, -.02, w, h, .05, seen ? CANVAS : Sculpt.SPRUCE);
         for (int q = -1; q <= 1; q += 2) {
            s.box(q * w - .1, -h - .1, -.04, q * w + .1, h + .1, .14, seen ? Sculpt.GOLD : Sculpt.OAK);
            s.box(-w - .1, q * h - .1, -.05, w + .1, q * h + .1, .13, seen ? Sculpt.GOLD : Sculpt.OAK);
            if (seen) {
               s.box(q * (w - .16) - .03, -h + .1, .04, q * (w - .16) + .03, h - .1, .1, Sculpt.OLDBRASS);
               s.disc(v(q * w, h, .1), v(0, 0, 1), .2, .12, 5, Sculpt.GOLD);
               s.disc(v(q * w, -h, .1), v(0, 0, 1), .2, .12, 5, Sculpt.GOLD);
            } else {
               // wedges in the corners of the stretcher
               s.bar(v(q * (w - .1), h - .34, .08), v(q * (w - .34), h - .1, .08), v(0, 0, 1), .05, .12, Sculpt.SPRUCE);
            }
         }
         if (!seen) {
            s.bar(v(-w, 0, .08), v(w, 0, .08), v(0, 1, 0), .12, .06, Sculpt.OAK);
            s.box(-.3, h * .4, .05, .24, h * .62, .07, CANVAS);
         }
         s.bar(v(-w * .7, h, .06), v(0, h + .7, .02), v(0, 0, 1), .02, .03, Sculpt.IRON);
         s.bar(v(w * .7, h, .06), v(0, h + .7, .02), v(0, 0, 1), .02, .03, Sculpt.IRON);
         this.lamp(47.2, y + 2.6, z - 6.5, -90);
      }
   }

   /** By the lift: a person's chair. */
   private void chair() {
      s.bone("chair", "root", null);
      s.at(5, 0, 78, -20, 16);
      s.box(-.42, .5, -.4, .42, .6, .42, Sculpt.OAK);
      s.box(-.38, .59, -.36, .38, .66, .38, VELVET);
      for (int q = -1; q <= 1; q += 2) {
         s.limb(v(q * .36, .52, .34), v(q * .38, 0, .4), .08, Sculpt.OAK);
         s.limb(v(q * .36, .55, -.36), v(q * .38, 0, -.44), .08, Sculpt.OAK);
         s.limb(v(q * .36, .55, -.36), v(q * .34, 1.55, -.5), .08, Sculpt.OAK);
         s.disc(v(q * .34, 1.6, -.5), v(0, 1, 0), .07, .12, 4, Sculpt.OLDBRASS);
      }
      s.bar(v(0, .85, -.42), v(0, 1.45, -.49), v(1, 0, 0), .6, .05, VELVET);
      s.bar(v(-.36, 1.48, -.49), v(.36, 1.48, -.49), v(0, 1, 0), .14, .07, Sculpt.OAK);
      s.bar(v(-.36, .82, -.42), v(.36, .82, -.42), v(0, 1, 0), .08, .06, Sculpt.OAK);
   }

   /** The robe on it: brushed clean, in the size of a person, laid out as one lays out clothes for the morning. */
   void robe() {
      s.blocksAt(0, 0, 0, 0);
      s.bar(v(0, 1.58, -.5), v(0, .72, -.34), v(1, 0, 0), .74, .1, Sculpt.LINEN);
      s.bar(v(0, 1.6, -.56), v(0, .5, -.62), v(1, 0, 0), .7, .06, VELVET);
      s.bar(v(0, .72, -.36), v(0, .74, .42), v(1, 0, 0), .78, .1, Sculpt.LINEN);
      for (int i = 0; i < 7; i++) {
         double x = -.36 + i * .12;
         s.bar(v(x, .74, .42), v(x * 1.12, .06 + .05 * (i & 1), .56 + .03 * (i & 1)), v(1, 0, 0), .13, .07 + .03 * (i & 1), (i & 1) == 0 ? Sculpt.LINEN : CANVAS);
         s.box(x * 1.12 - .065, .05, .52, x * 1.12 + .065, .12, .63, VELVET);
      }
      for (int q = -1; q <= 1; q += 2) {
         s.limb(v(q * .36, 1.5, -.44), v(q * .5, 1.02, -.12), .19, Sculpt.LINEN);
         s.limb(v(q * .5, 1.02, -.12), v(q * .22, .84, .24), .18, CANVAS);
         s.limb(v(q * .3, .87, .16), v(q * .2, .83, .27), .22, VELVET);
         s.bar(v(q * .06, 1.56, -.42), v(q * .1, .8, -.26), v(1, 0, 0), .09, .05, VELVET);
      }
      s.bar(v(-.3, .84, -.1), v(.34, .82, -.04), v(0, 0, 1), .08, .05, Sculpt.OLDBRASS);
      s.disc(v(.16, 1.34, -.36), v(0, .2, 1), .07, .05, 5, Sculpt.GOLD);
      s.ring(v(.16, 1.34, -.33), v(0, .2, 1), .06, .02, .03, 8, Sculpt.GOLD, 0);
   }
}
