package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;
import java.util.List;

/** What is carved in the Held Blossom that is not alive: far isles, blossom, petals that hang, roads of petals, the pieces he cuts, and the small things. The gardeners are in {@link GateA2Bodies}. */
final class GateA2Shapes {
   static final Mat PETAL = mat(Sculpt.CLOTH, 0.1, 0, 0xf4b0ca, 0xeba0be, 0xfac8d8, 0xffdce8), PETALD = mat(Sculpt.CLOTH, 0.05, 0, 0xd8829f, 0xcc7296, 0xe696b2), PETALW = mat(Sculpt.CLOTH, 0.1, 0, 0xfff0f4, 0xffe6ee, 0xfff8fa),
      CRIMSON = mat(Sculpt.CLOTH, 0.12, 0, 0xc81c38, 0xb01430, 0xdc3048), CRIMSOND = mat(Sculpt.CLOTH, 0.05, 0, 0x8a1028, 0x7a0c22, 0x9c1a34),
      GLOWPETAL = mat(Sculpt.GLOW, 0.6, 0, 0xffc4dc), GLOWPETALD = mat(Sculpt.GLOW, 0.6, 0, 0xf49cc0),
      BARK = mat(Sculpt.PLANK, 0, 0, 0x4a3328, 0x3e2a21, 0x573d30), BIRCH = mat(Sculpt.PLANK, 0, 0, 0xd8d2c4, 0xc9c2b2, 0xe6e1d5), CHERRY = mat(Sculpt.PLANK, 0, 0, 0x3c2229, 0x321b21, 0x482a32),
      MOSS = mat(Sculpt.CLOTH, 0, 0, 0x5f7f34, 0x527030, 0x6d8f3e), LEAF = mat(Sculpt.CLOTH, 0, 0, 0x4f8038, 0x447030, 0x5c9044), CLIPPED = mat(Sculpt.CLOTH, 0, 0, 0x426b2c, 0x385e25, 0x4d7a34),
      EARTH = mat(Sculpt.ROCK, 0, 0, 0x7a5a40, 0x6b4e37, 0x886649), ROCK = mat(Sculpt.ROCK, 0, 0, 0x8a868a, 0x7a767c, 0x98949a), GRASS = mat(Sculpt.ROCK, 0, 0, 0x7fa848, 0x70983e, 0x8eb654),
      LIME = mat(Sculpt.BRICK, 0, 0, 0xe8e2da, 0xdcd5cc, 0xf2ede6), PAVING = mat(Sculpt.TILE, 0, 0, 0xc4c0be, 0xb8b2ae, 0xd0ccca), WATER = mat(Sculpt.GLOW, 0.55, 0, 0xcfe4f4), WATERD = mat(Sculpt.GLOW, 0.55, 0, 0xb4d2ec), FOAM = mat(Sculpt.GLOW, 0.8, 0, 0xf4faff),
      IRONWORK = mat(Sculpt.METAL, 0, 0, 0x4c4f57, 0x43464d, 0x585b64), WARN = mat(Sculpt.GLOW, 2, 0, 0xff7a1e), ROPE = mat(Sculpt.CLOTH, 0, 0, 0xcfc4ae, 0xbdb29c, 0xddd4c0), LANTERNGOLD = mat(Sculpt.GLOW, 1, 0, 0xffdc90);

   private GateA2Shapes() {
   }

   static void make(String name, SculptProps s) {
      switch (name) {
         case "hall" -> hall(s);
         case "petals" -> petals(s, PETAL, PETALD, PETALW, 1);
         case "petalsred" -> petals(s, CRIMSON, CRIMSOND, CRIMSON, 0.55);
         case "roads0" -> roads(s, 0);
         case "roads1" -> roads(s, 1);
         case "west" -> piece(s, GateA2Garden.WEST);
         case "east" -> piece(s, GateA2Garden.EAST);
         case "south" -> piece(s, GateA2Garden.FRONT);
         case "drift" -> drift(s, PETAL, PETALD, PETALW);
         case "driftred" -> drift(s, CRIMSON, CRIMSOND, CRIMSON);
         case "driftglow" -> drift(s, GLOWPETAL, GLOWPETALD, GLOWPETAL);
         case "pad" -> pad(s);
         case "row" -> row(s);
         case "bough" -> bough(s);
         case "sapling" -> sapling(s);
         case "landed" -> landed(s);
         case "youngtree" -> youngtree(s);
         case "stake" -> stake(s);
         default -> GateA2Bodies.make(name, s);
      }
   }

   /** One petal, lying any way it likes. Blocks. */
   static void petal(SculptProps s, double x, double y, double z, double size, int seed, boolean flat, Mat m) {
      double g = hash(seed, 4, 51) * 6.28, e = flat ? 0 : (hash(seed, 5, 51) - 0.5) * 1.6;
      double[] side = v(-Math.sin(g), flat ? 0 : e, Math.cos(g));
      s.bar(v(x, y, z), v(x + size * Math.cos(g), y + size * 0.6 * e, z + size * Math.sin(g)), side, size * 0.9, size * 0.14, m);
   }

   // ---------------------------------------------------------------- the hall: all that stands still

   /** x, y, z, radius. The first ones hold a hanging fall. */
   static final double[][] FAR = {{-112, 4, -70, 17}, {116, 10, -74, 19}, {-86, 34, -168, 22}, {104, 40, -176, 24}, {-34, 58, -210, 15}, {136, -12, 20, 9}, {-132, -10, 34, 10}, {170, 2, -170, 18}, {-178, 0, -150, 17}, {40, 74, -240, 18}};

   private static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < FAR.length; i++) {
         s.bone("far" + i, "root", v(FAR[i][0], FAR[i][1], FAR[i][2]));
         farIsle(s, i);
         if (i != 5) {
            s.bone("bloom" + i, "far" + i, null);
            farTree(s, i);
         }
      }
      s.blocksAt(0, 0, 0, 0);
      crown(s);
      falls(s);
      tools(s);
      for (double[] a : GateA2Garden.arches()) {
         s.bone("arch" + (int)a[4], "root", null);
         arch(s, a);
      }
   }

   /** A pointed arch between two pillars, 9.5 up, with a broken crest. */
   private static void arch(SculptProps s, double[] a) {
      double dx = a[2] - a[0], dz = a[3] - a[1], l = Math.hypot(dx, dz);
      double[] last = null, across = v(-dz / l, 0, dx / l);
      for (int i = 0; i <= 12; i++) {
         double t = i / 12.0, up = 21.4 + 2.6 * Math.sin(Math.PI * t) + (i == 6 ? 0.35 : 0);
         double[] p = v(a[0] + dx * t, up, a[1] + dz * t);
         if (last != null) {
            s.bar(last, p, across, 1.5, 0.9, LIME);
            s.bar(v(last[0], last[1] + 0.55, last[2]), v(p[0], p[1] + 0.55, p[2]), across, 1.9, 0.3, PAVING);
            if (i % 3 == 1) {
               s.bar(v(p[0], p[1] - 0.4, p[2]), v(p[0], p[1] - 1 - 0.8 * hash(i, (int)a[0], 3), p[2]), across, 0.5, 0.2, i % 2 == 0 ? MOSS : LEAF);
            }
         }
         last = p;
      }
   }

   private static void farIsle(SculptProps s, int i) {
      double[] f = FAR[i];
      int seed = 40 + i, step = f[3] > 16 ? 4 : 3, q = (int)f[3] + step;
      for (int x = -q; x <= q; x += step) {
         for (int z = -q; z <= q; z += step) {
            double d = GateA2Garden.out(x, z, f[3], seed);
            if (d > f[3]) {
               continue;
            }
            double dep = GateA2Garden.deep(x, z, d, f[3], seed) * (0.85 + 0.3 * hash(x, z, seed)), rise = hash(x, seed, z) < 0.3 ? 0.4 : 0, h = step / 2.0;
            s.box(f[0] + x - h, f[1] - 1, f[2] + z - h, f[0] + x + h, f[1] + rise, f[2] + z + h, hash(x, 2, z + seed) > 0.4 ? GRASS : MOSS);
            double soil = Math.min(dep, 3 + 2 * hash(x, 3, z));
            s.box(f[0] + x - h, f[1] - 1 - soil, f[2] + z - h, f[0] + x + h, f[1] - 1, f[2] + z + h, EARTH);
            if (dep > soil + 1) {
               s.box(f[0] + x - h * 0.94, f[1] - 1 - dep, f[2] + z - h * 0.94, f[0] + x + h * 0.94, f[1] - 1 - soil, f[2] + z + h * 0.94, hash(x, 5, z) > 0.3 ? ROCK : EARTH);
            }
         }
      }
   }

   private static void farTree(SculptProps s, int i) {
      double[] f = FAR[i];
      double h = f[3] * 1.35, wd = h * 0.13;
      s.blocksAt(f[0] + 1, f[1], f[2], 0);
      double[] a = v(0, -1, 0);
      for (int k = 0; k < 4; k++) {
         double[] b = v(h * 0.07 * Math.sin(k * 1.6 + i), h * 0.55 * (k + 1) / 4, h * 0.05 * Math.cos(k * 2 + i));
         s.limb(a, b, wd * (1.2 - k * 0.2), BARK);
         a = b;
      }
      for (int k = 0; k < 5; k++) {
         double q = Math.PI * 2 * k * 0.618 + i, l = h * (0.26 + 0.2 * hash(k, i, 2));
         double[] e = v(a[0] + Math.cos(q) * l, a[1] + l * 0.5, a[2] + Math.sin(q) * l);
         s.limb(v(a[0] * 0.6, a[1] * 0.7, a[2] * 0.6), e, wd * 0.34, BARK);
         clump(s, e[0], e[1], e[2], h * 0.27, h * 0.15, 20, i * 10 + k);
      }
      clump(s, a[0], a[1] + h * 0.22, a[2], h * 0.27, h * 0.17, 16, i * 10 + 7);
      s.blocksAt(0, 0, 0, 0);
   }

   private static void clump(SculptProps s, double x, double y, double z, double wide, double tall, int n, int seed) {
      for (int k = 0; k < n; k++) {
         double u = 1 - 2 * (k + 0.5) / n, g = k * 2.399 + seed, r = Math.sqrt(1 - u * u), c = wide * (0.62 + 0.3 * hash(seed, k, 8));
         double px = x + r * Math.cos(g) * wide * 0.7, py = y + u * tall * 0.8, pz = z + r * Math.sin(g) * wide * 0.7;
         s.box(px - c / 2, py - c * 0.36, pz - c / 2, px + c / 2, py + c * 0.36, pz + c / 2, u < -0.25 ? PETALD : k % 5 == 0 ? PETALW : PETAL);
      }
   }

   /** Blossom carved before the crown's leaves, below and round the sides: from the lawn nobody sees a block. */
   private static void crown(SculptProps s) {
      double[][] clouds = GateA2Garden.CLOUDS;
      for (int i = 0; i < clouds.length; i++) {
         double[] c = clouds[i];
         s.bone("crown" + i, "root", v(c[0], c[1], c[2]));
         double wide = c[3] * 1.3 + 0.5, tall = c[3] * 0.62 + 0.4;
         int n = i >= 15 && i > 15 ? 150 : 118;
         for (int k = 0; k < n; k++) {
            // from its lowest point up to a little over its waist, evenly
            double u = -1 + 1.3 * (k + 0.5) / n, g = k * 2.399963, r = Math.sqrt(Math.max(0, 1 - u * u));
            double x = c[0] + r * Math.cos(g) * wide, y = c[1] + u * tall, z = c[2] + r * Math.sin(g) * wide;
            if (covered(clouds, i, x, y, z)) {
               continue;
            }
            double q = 1.9 + 1.5 * hash(i, k, 8), t = hash(i, k, 9) * 1.2;
            double[] at = v(x, y, z), out = v(Math.cos(t), 0, Math.sin(t));
            Mat m = u < -0.55 ? k % 3 == 0 ? PETAL : PETALD : k % 7 == 0 ? PETALW : k % 3 == 0 ? PETALD : PETAL;
            s.bar(v(at[0], at[1] - q * 0.32, at[2]), v(at[0] + 0.2 * (hash(k, i, 3) - 0.5), at[1] + q * 0.36, at[2]), out, q, q, m);
            if (k % 2 == 0) {
               double o = q * 0.62;
               s.box(x + Math.cos(g + 1.7) * o - 0.55, y - q * 0.5, z + Math.sin(g + 1.7) * o - 0.55, x + Math.cos(g + 1.7) * o + 0.55, y + 0.35, z + Math.sin(g + 1.7) * o + 0.55, k % 4 == 0 ? PETALW : PETAL);
            }
         }
      }
      // strings of blossom that hang from the undersides, a bone for each cloud so that they can sway once it is over
      for (int i = 0; i < clouds.length; i++) {
         double[] c = clouds[i];
         s.bone("strings" + i, "root", v(c[0], (c[1] - c[3] * 0.4), c[2]));
         for (int k = 0; k < 8; k++) {
            double x = c[0] + (hash(i, k, 71) - 0.5) * c[3] * 2, z = c[2] + (hash(i, k, 72) - 0.5) * c[3] * 2, e = Math.hypot(x - c[0], z - c[2]) / (c[3] * 1.3);
            double y = c[1] - c[3] * 0.62 * Math.sqrt(Math.max(0, 1 - e * e)), ln = 2.5 + 6.5 * hash(i, k, 73);
            if (covered(clouds, i, x, y - 1, z)) {
               continue;
            }
            s.box(x - 0.05, y - ln, z - 0.05, x + 0.05, y, z + 0.05, BARK);
            for (double j = 0.6; j < ln; j += 0.85) {
               double w = 0.17 + 0.16 * (1 - j / ln) + 0.07 * hash((int)(j * 3), k, i);
               double o = 0.12 * Math.sin(j * 4 + k);
               s.box(x - w + o, y - j - 0.24, z - w, x + w + o, y - j + 0.24, z + w, (int)(j * 1.2) % 3 == 0 ? PETALD : k % 3 == 0 ? PETALW : PETAL);
            }
         }
      }
   }

   private static boolean covered(double[][] clouds, int own, double x, double y, double z) {
      for (int i = 0; i < clouds.length; i++) {
         double[] c = clouds[i];
         double w = c[3] * 1.3, t = c[3] * 0.62;
         if (i != own && Math.sqrt((x - c[0]) * (x - c[0]) / (w * w) + (y - c[1]) * (y - c[1]) / (t * t) + (z - c[2]) * (z - c[2]) / (w * w)) < 0.94) {
            return true;
         }
      }
      return false;
   }

   /** Water that stands in the air. Each fall is a bone hung at its lip. */
   private static void falls(SculptProps s) {
      for (int i = 0; i < 5; i++) {
         double[] f = i == 4 ? FAR[7] : FAR[i];
         double side = f[0] < 0 ? 1 : -1, x = f[0] + side * f[3] * 0.5, z = f[2] + f[3] * 0.8, y = f[1];
         s.bone("fall" + i, "root", v(x, y, z));
         for (int k = 0; k < 6; k++) {
            double len = 18 + 26 * hash(i, k, 3), o = 0.25 * (k & 1), wx = x - 3 + k * 1.05;
            s.box(wx, y - len, z + o, wx + 1.1, y + 0.1, z + 0.5 + o, k % 3 == 1 ? FOAM : k % 2 == 0 ? WATER : WATERD);
            s.box(wx + 0.2, y - len - 2.5, z + o + 0.1, wx + 0.8, y - len, z + 0.4 + o, WATER);
            for (int j = 0; j < 3; j++) {
               double d = y - len - 3.5 - 2.2 * j - hash(k, j, i);
               s.box(wx + 0.3 + 0.3 * hash(j, k, 5), d - 0.35, z + o, wx + 0.65 + 0.3 * hash(j, k, 5), d, z + o + 0.35, FOAM);
            }
         }
         s.box(x - 3.2, y - 0.3, z - 3, x + 3.4, y + 0.12, z + 0.6, WATER);
      }
      // the still falls: a curtain to walk through
      s.bone("still", "root", v(-69, 21, -11));
      for (int k = 0; k < 14; k++) {
         double z = -14.4 + k * 0.5, low = 9.25 + (k % 3 == 0 ? 0.5 : 0) + 0.7 * hash(k, 2, 9), o = 0.12 * (k % 3), top = 20.4 - Math.abs(k - 7) * 0.12;
         s.box(-69.35 + o, low, z, -69.12 + o, top, z + 0.53, k % 4 == 1 ? FOAM : k % 2 == 0 ? WATER : WATERD);
         for (int j = 0; j < 2; j++) {
            double y = 9.2 + 0.9 * hash(k, j, 14);
            s.box(-68.9 + 1.4 * hash(k, j, 12), y, z + 0.1, -68.76 + 1.4 * hash(k, j, 12), y + 0.14, z + 0.24, FOAM);
         }
      }
      s.box(-71.2, 20.3, -14.4, -69, 20.6, -7.6, WATER);
      // rings on the pool that never widened
      for (int k = 0; k < 3; k++) {
         s.ring(v(-67.4, 9.02, -11), v(0, 1, 0), 0.9 + k * 0.8, 0.05, 0.08, 20, FOAM, 0.2);
      }
   }

   private static void tools(SculptProps s) {
      s.bone("tools", "root", null);
      // Gate Lawn: a rake, and a barrow filled with nothing
      s.blocksAt(5.6, 0, 66, 34);
      s.box(-0.7, 0.55, -0.9, 0.7, 0.62, 0.7, IRONWORK);
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(k * 0.68, 0.55, -0.9), v(k * 0.86, 1.05, -1), v(0, 0, 1), 0.06, 1.7, BIRCH);
         s.limb(v(k * 0.5, 0.6, -0.8), v(k * 0.55, 0.85, -2.2), 0.09, BARK);
         s.limb(v(k * 0.5, 0.6, -0.6), v(k * 0.5, 0, -0.9), 0.09, BARK);
      }
      s.bar(v(0, 0.6, 0.7), v(0, 1.05, 0.9), v(1, 0, 0), 1.6, 0.07, BIRCH);
      s.disc(v(0, 0.36, 1.15), v(1, 0, 0), 0.36, 0.12, 6, BARK);
      s.blocksAt(-4.8, 0, 70, -20);
      s.limb(v(0, 0, 0), v(0.5, 2, 3), 0.08, BIRCH);
      s.limb(v(-0.55, 0.05, 0), v(0.55, 0.05, 0), 0.09, IRONWORK);
      for (int k = -4; k <= 4; k++) {
         s.limb(v(k * 0.13, 0.05, 0), v(k * 0.13, 0.02, -0.25), 0.05, IRONWORK);
      }
      s.blocksAt(0, 0, 0, 0);
      // Sundial: the plate and its hand
      s.disc(v(0, 6.56, 24), v(0, 1, 0), 0.95, 0.12, 8, Sculpt.OLDBRASS);
      s.ring(v(0, 6.64, 24), v(0, 1, 0), 0.8, 0.05, 0.08, 24, Sculpt.BRASS, 0);
      for (int k = 0; k < 12; k++) {
         double a = Math.PI * k / 6;
         s.bar(v(Math.cos(a) * 0.62, 6.64, 24 + Math.sin(a) * 0.62), v(Math.cos(a) * 0.78, 6.64, 24 + Math.sin(a) * 0.78), v(0, 1, 0), 0.05, 0.05, Sculpt.BRASS);
      }
      s.bar(v(0.1, 6.6, 24.55), v(-0.12, 7.75, 23.4), v(1, 0, 0), 0.07, 0.34, Sculpt.BRASS);
      // Orchard: ladders and props
      s.bone("orchard", "root", null);
      for (int i = 0; i < 9; i++) {
         double x = -49 + i % 3 * 7, z = 33 + i / 3 * 7, a = hash(i, 4, 4) * 6.28, c = Math.cos(a), n = Math.sin(a);
         if (i % 2 == 0) {
            ladder(s, x + c * 1.7, 2, z + n * 1.7, x + c * 0.5, 5.4, z + n * 0.5);
         } else {
            double[] foot = v(x + c * 2.6, 2, z + n * 2.6), fork = v(x + c * 2.1, 5.4, z + n * 2.1);
            s.limb(foot, fork, 0.14, BIRCH);
            s.limb(fork, v(fork[0] - n * 0.35, 6, fork[2] + c * 0.35), 0.1, BIRCH);
            s.limb(fork, v(fork[0] + n * 0.35, 6, fork[2] - c * 0.35), 0.1, BIRCH);
         }
      }
      basket(s, -45.6, 2, 43.4);
      basket(s, -38.6, 2, 36.2);
      // Nursery: seedlings all one hand high, a table, frames that stand open
      s.bone("nursery", "root", null);
      for (int i = 0; i < 6; i++) {
         int x = i % 2 == 0 ? 37 : 51, z = 25 + i / 2 * 9;
         for (int a = -3; a <= 3; a++) {
            for (int b = -1; b <= 1; b++) {
               seedling(s, x + a, 3, z + b, i * 40 + a * 5 + b);
            }
         }
      }
      s.blocksAt(44, 2, 47.5, 0);
      s.box(-1.6, 0.9, -0.6, 1.6, 1.02, 0.6, BIRCH);
      for (int k = 0; k < 4; k++) {
         s.limb(v(k % 2 == 0 ? -1.4 : 1.4, 0.9, k < 2 ? -0.45 : 0.45), v(k % 2 == 0 ? -1.5 : 1.5, 0, k < 2 ? -0.5 : 0.5), 0.14, BARK);
      }
      for (int k = 0; k < 5; k++) {
         s.disc(v(-1.2 + k * 0.5, 1.16, 0.2 * (k % 2)), v(0, 1, 0), 0.14 + 0.03 * (k % 2), 0.26, 4, EARTH);
      }
      s.bar(v(1.1, 1.05, 0), v(1.35, 1.05, 0.35), v(0, 1, 0), 0.03, 0.14, IRONWORK);
      s.blocksAt(0, 0, 0, 0);
      for (int k = 0; k < 2; k++) {
         double z = 20.5 + k * 27.2, x = 45.4 - k * 3;
         s.box(x - 1.4, 2, z - 0.7, x + 1.4, 2.5, z + 0.7, BIRCH);
         s.bar(v(x, 2.5, z - 0.7), v(x, 3.7, z - 1.2), v(1, 0, 0), 2.8, 0.06, WATERD);
         s.bar(v(x, 2.5, z - 0.72), v(x, 3.7, z - 1.24), v(1, 0, 0), 0.12, 0.1, BIRCH);
      }
      // Grafting Walk and falls: pears tied flat, as he will have them
      s.bone("wallE", "root", null);
      for (int k = 0; k < 4; k++) {
         espalier(s, 69.55, 9, k == 0 ? -22 : k == 1 ? -18 : k == 2 ? -12.4 : -10, -90, 0.86 - 0.05 * k);
      }
      for (int k = 0; k < 3; k++) {
         espalier(s, 57.5 + k * 4.2, 9, -23.55, 0, 0.84);
      }
      s.bone("wallD", "root", null);
      for (int k = 0; k < 2; k++) {
         espalier(s, -69.4, 9, k == 0 ? 3.6 : -4.4, 90, 0.8);
      }
      s.bone("held", "root", null);
      // The Held Isle: his bench of tools at the great tree's foot, a hammock of rope that holds a bough
      s.blocksAt(8, 12, -52, -30);
      s.box(-1.4, 0.8, -0.4, 1.4, 0.92, 0.4, BARK);
      s.limb(v(-1.2, 0.8, 0), v(-1.3, 0, 0), 0.2, BARK);
      s.limb(v(1.2, 0.8, 0), v(1.3, 0, 0), 0.2, BARK);
      for (int k = 0; k < 4; k++) {
         s.bar(v(-1 + k * 0.6, 0.95, -0.25), v(-0.95 + k * 0.6, 0.95, 0.28), v(0, 1, 0), 0.04, 0.12, k % 2 == 0 ? Sculpt.STEEL : IRONWORK);
         s.limb(v(-0.95 + k * 0.6, 0.95, 0.28), v(-0.92 + k * 0.6, 0.95, 0.6), 0.08, BARK);
      }
      s.blocksAt(0, 0, 0, 0);
      for (int k = 0; k < 6; k++) {
         double x = -14 + k * 5.4;
         s.limb(v(x, 40 + 3 * hash(k, 1, 90), -44 - 4 * hash(k, 2, 90)), v(-5 + (k - 2.5) * 0.9, 30, -52.4), 0.11, ROPE);
      }
      for (int k = 0; k < 3; k++) {
         s.ring(v(-5, 21 + k * 2.4, -56), v(0, 1, 0), 5.0 - k * 0.35, 0.2, 0.34, 16, ROPE, 0);
      }
   }

   private static void basket(SculptProps s, double x, double y, double z) {
      for (int k = 0; k < 8; k++) {
         double a = Math.PI * k / 4;
         s.bar(v(x + Math.cos(a) * 0.3, y, z + Math.sin(a) * 0.3), v(x + Math.cos(a) * 0.42, y + 0.45, z + Math.sin(a) * 0.42), v(-Math.sin(a), 0, Math.cos(a)), 0.33, 0.05, ROPE);
      }
      s.disc(v(x, y + 0.04, z), v(0, 1, 0), 0.32, 0.06, 4, ROPE);
   }

   private static void ladder(SculptProps s, double x0, double y0, double z0, double x1, double y1, double z1) {
      double[] d = Sculpt.norm(v(z1 - z0, 0, x0 - x1)), a = v(x0, y0, z0), b = v(x1, y1, z1);
      for (int k = -1; k <= 1; k += 2) {
         s.limb(v(a[0] + d[0] * 0.3 * k, a[1], a[2] + d[2] * 0.3 * k), v(b[0] + d[0] * 0.22 * k, b[1], b[2] + d[2] * 0.22 * k), 0.1, BIRCH);
      }
      for (int i = 1; i < 8; i++) {
         double[] p = mix(a, b, i / 8.0);
         s.limb(v(p[0] - d[0] * 0.27, p[1], p[2] - d[2] * 0.27), v(p[0] + d[0] * 0.27, p[1], p[2] + d[2] * 0.27), 0.06, BIRCH);
      }
   }

   private static void seedling(SculptProps s, double x, double y, double z, int seed) {
      s.box(x - 0.03, y, z - 0.03, x + 0.03, y + 0.26, z + 0.03, LEAF);
      double g = hash(seed, 1, 2) * 3.14;
      s.bar(v(x - 0.16 * Math.cos(g), y + 0.3, z - 0.16 * Math.sin(g)), v(x + 0.16 * Math.cos(g), y + 0.3, z + 0.16 * Math.sin(g)), v(0, 0, 1), 0.12, 0.04, LEAF);
   }

   /** A pear trained flat on a wall, its back to it. */
   private static void espalier(SculptProps s, double x, double y, double z, double turn, double size) {
      s.blocksAt(x, y, z, turn);
      double h = 4.8 * size;
      s.limb(v(0, 0, 0), v(0, h, 0), 0.22, BARK);
      for (int k = 0; k < 4; k++) {
         double up = h * (0.24 + 0.22 * k), w = 1.75 * size * (1 - 0.05 * k);
         s.limb(v(-w, up, 0), v(w, up, 0), 0.13, BARK);
         s.bar(v(-w - 0.1, up + 0.12, -0.12), v(w + 0.1, up + 0.12, -0.12), v(0, 1, 0), 0.05, 0.05, BIRCH);
         for (int side = -1; side <= 1; side += 2) {
            s.limb(v(side * w, up, 0), v(side * w, up + 0.6 * size, 0), 0.1, BARK);
            for (int j = 0; j < 2; j++) {
               double px = side * w * (0.4 + 0.42 * j);
               s.box(px - 0.2, up + 0.04, -0.08, px + 0.14, up + 0.28, 0.14, hash(k, j, side) > 0.5 ? LEAF : CLIPPED);
            }
         }
      }
      s.blocksAt(0, 0, 0, 0);
   }

   // ---------------------------------------------------------------- petals

   /** How high over the ground each band of petals hangs, at most. */
   static final double[] BANDS = {1.1, 1.9, 2.8, 3.9, 5.2, 6.8, 8.8, 11.2, 14.2, 18, 23, 30};

   private static void petals(SculptProps s, Mat one, Mat two, Mat three, double share) {
      GateA2Garden first = GateA2Garden.get(0), second = GateA2Garden.get(1);
      s.blocksAt(0, 0, 0, 0);
      for (int band = 0; band < BANDS.length; band++) {
         s.bone("p" + band, "root", null);
         double low = band == 0 ? 0.35 : BANDS[band - 1], high = BANDS[band];
         int many = (int)((band < 3 ? 330 : band < 7 ? 250 : 170) * share);
         for (int i = 0, made = 0; made < many && i < many * 6; i++) {
            int seed = band * 5000 + i;
            double r0 = hash(seed, 1, 50), x, z;
            if (r0 < 0.42) {
               // thick round the lawn
               double a = hash(seed, 2, 50) * 6.2832, r = 31 * Math.sqrt(hash(seed, 3, 50));
               x = Math.cos(a) * r;
               z = -30 + Math.sin(a) * r;
            } else {
               double[] isle = GateA2Garden.ISLES[(int)(hash(seed, 4, 50) * 7)];
               double a = hash(seed, 2, 50) * 6.2832, r = (isle[2] + 5) * Math.sqrt(hash(seed, 3, 50));
               x = isle[0] + Math.cos(a) * r;
               z = isle[1] + Math.sin(a) * r;
            }
            int g0 = ground(first, x, z), g1 = ground(second, x, z);
            if (g0 == -99 && g1 == -99) {
               continue;
            }
            double y = Math.max(g0, g1) + 1 + low + (high - low) * hash(seed, 6, 50);
            if (blocked(first, x, y, z) || blocked(second, x, y, z) || Math.hypot(x, z - 68) < 2.4 && y < 2.2) {
               continue;
            }
            petal(s, x, y, z, 0.17 + 0.14 * hash(seed, 7, 50), seed, false, i % 5 == 0 ? two : i % 7 == 0 ? three : one);
            made++;
         }
      }
      // those over nothing: they fall for a long time
      s.bone("void", "root", null);
      for (int i = 0; i < 420 * share; i++) {
         double x = -84 + 170 * hash(i, 1, 60), z = -96 + 180 * hash(i, 2, 60), y = -14 + 62 * hash(i, 3, 60);
         if (ground(first, x, z) == -99 && ground(second, x, z) == -99) {
            petal(s, x, y, z, 0.24 + 0.2 * hash(i, 4, 60), 90000 + i, false, i % 4 == 0 ? two : one);
         }
      }
      // what will lie on the paving
      s.bone("sheet", "root", v(0, 12, -30));
      for (int i = 0; i < 520 * share; i++) {
         double a = hash(i, 1, 61) * 6.2832, r = 19.6 * Math.sqrt(hash(i, 2, 61)), x = Math.cos(a) * r, z = -30 + Math.sin(a) * r;
         if (GateA2Garden.solid(first.kind((int)Math.round(x), 12, (int)Math.round(z)))) {
            continue;
         }
         petal(s, x, 12.03 + 0.03 * hash(i, 3, 61), z, 0.2 + 0.18 * hash(i, 4, 61), 95000 + i, true, i % 4 == 0 ? two : i % 6 == 0 ? three : one);
      }
   }

   private static int ground(GateA2Garden garden, double x, double z) {
      return garden.ground((int)Math.round(x), (int)Math.round(z));
   }

   private static boolean blocked(GateA2Garden garden, double x, double y, double z) {
      return GateA2Garden.solid(garden.kind((int)Math.round(x), (int)Math.floor(y), (int)Math.round(z)));
   }

   private static void drift(SculptProps s, Mat one, Mat two, Mat three) {
      s.bone("drift", "root", v(0, 0, 0));
      for (int i = 0; i < 104; i++) {
         s.bone(i % 3 == 0 ? "inner" : i % 3 == 1 ? "outer" : "low", "drift", v(0, 16, 0));
         double u = 1 - 2 * (i + 0.5) / 104, g = i * 2.399963, r = Math.sqrt(1 - u * u), k = 0.45 + 0.62 * Math.sqrt(hash(i, 1, 80));
         double x = r * Math.cos(g) * 30 * k, y = 16 + u * 18 * k, z = r * Math.sin(g) * 27 * k, e = (hash(i, 2, 80) - 0.5) * 1.5, w = 4.6 + 3.4 * hash(i, 3, 80);
         s.bar(v(x, y, z), v(x + Math.cos(g + 1.3) * w, y + e * w * 0.5, z + Math.sin(g + 1.3) * w), v(-Math.sin(g + 1.3), e, Math.cos(g + 1.3)), w * 0.86, 0.7, i % 4 == 0 ? two : i % 5 == 0 ? three : one);
      }
   }

   /** Petals packed under a foot. */
   private static void pad(SculptProps s) {
      s.bone("pad", "root", null);
      for (int i = 0; i < 46; i++) {
         double a = i * 2.399963, r = 26 * Math.sqrt((i + 0.5) / 46);
         s.bone("pad" + i % 3, "pad", v(0, 0, 0));
         double g = hash(i, 1, 33) * 6.28;
         double[] p = v(Math.cos(a) * r, -1 + 1.4 * hash(i, 2, 33), Math.sin(a) * r);
         s.bar(v(p[0] - Math.cos(g) * 3.4, p[1], p[2] - Math.sin(g) * 3.4), v(p[0] + Math.cos(g) * 3.4, p[1], p[2] + Math.sin(g) * 3.4), v(-Math.sin(g), 0, Math.cos(g)), 6, 1, i % 4 == 0 ? PETALD : i % 5 == 0 ? PETALW : PETAL);
      }
   }

   /** A cut that is coming: 32 blocks of petals in line on a thin orange thread, from its foot away along z. */
   private static void row(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 32; i++) {
         s.bone("row" + i / 4, "root", v(0, 0, 0));
         s.box(-0.07, 0.02, i, 0.07, 0.1, i + 1.02, WARN);
         for (int k = 0; k < 4; k++) {
            double z = i + 0.25 * k + 0.1, y = 0.35 + 1.5 * hash(i, k, 44);
            s.bar(v(0.02, y, z - 0.13), v(0.02, y + 0.03, z + 0.16), v(0, 1, 0), 0.05, 0.26, k == 0 ? PETALD : k == 3 ? PETALW : PETAL);
         }
      }
   }

   /** A bough of the crown on its way down: three blocks of wood and what grows on it, along x. */
   private static void bough(SculptProps s) {
      s.bone("bough", "root", v(0, 8, 0));
      s.limb(v(-24, 8, 0), v(-4, 9, 1), 12, BARK);
      s.limb(v(-5, 9, 1), v(24, 7, -1), 9.5, BARK);
      s.limb(v(6, 9, 0), v(15, 17, 8), 4, BARK);
      s.limb(v(-10, 9, 0), v(-16, 16, -9), 4, BARK);
      for (int k = 0; k < 26; k++) {
         double[] c = k % 3 == 0 ? v(15, 17, 8) : k % 3 == 1 ? v(-16, 16, -9) : v(22, 9, 0);
         double q = 3 + 4 * hash(k, 1, 91), x = c[0] + 16 * (hash(k, 2, 91) - 0.5), y = c[1] + 10 * (hash(k, 3, 91) - 0.4), z = c[2] + 14 * (hash(k, 4, 91) - 0.5);
         s.box(x - q / 2, y - q / 2, z - q / 2, x + q / 2, y + q / 2, z + q / 2, k % 4 == 0 ? PETALD : k % 5 == 0 ? PETALW : PETAL);
      }
   }

   // ---------------------------------------------------------------- roads

   private static void roads(SculptProps s, int arrangement) {
      GateA2Garden garden = GateA2Garden.get(arrangement);
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < garden.roads.size(); i++) {
         GateA2Garden.Road road = garden.roads.get(i);
         s.bone("road" + i, "root", v(0, 0, 0));
         for (int[] c : road.carpet) {
            // the last rows before the Held Isle are not there until the way is open
            s.bone((road.to == GateA2Garden.F && c[4] >= road.rows - GateA2Garden.LAST ? "last" : "road") + i, "root", v(0, 0, 0));
            carpet(s, c[0], c[1], c[2]);
         }
         s.bone("road" + i, "root", v(0, 0, 0));
         // each road has a few that keep it company
         for (int k = 0; k < road.cells.size(); k += 9) {
            int[] c = road.cells.get(k);
            petal(s, c[0] + 3.4 * (hash(k, i, 3) - 0.5), c[1] + 1.4 + 2.4 * hash(k, i, 4), c[2] + 3.4 * (hash(k, i, 5) - 0.5), 0.26, 70000 + i * 300 + k, false, k % 2 == 0 ? PETAL : PETALD);
         }
      }
      for (int piece = 0; piece < 2; piece++) {
         List<int[]> cells = GateA2Garden.bridge(piece);
         for (int[] c : cells) {
            s.bone((piece == 0 ? "westroad" : "eastroad") + Math.min(5, Math.max(0, c[2]) / 4), "root", v(0, 12, 0));
            carpet(s, c[0], 12, c[1]);
         }
      }
   }

   private static void carpet(SculptProps s, int x, int y, int z) {
      for (int k = 0; k < 5; k++) {
         double g = hash(x * 7 + k, y, z) * 6.28, px = x + (k == 4 ? 0 : (k % 2 - 0.5) * 0.5) + 0.2 * (hash(x, k, z) - 0.5), pz = z + (k == 4 ? 0 : (k / 2 - 0.5) * 0.5) + 0.2 * (hash(z, k, x) - 0.5);
         double py = y - 0.03 - 0.05 * k * 0.4, w = 0.33;
         s.bar(v(px - Math.cos(g) * w, py - 0.03, pz - Math.sin(g) * w), v(px + Math.cos(g) * w, py, pz + Math.sin(g) * w), v(-Math.sin(g), 0, Math.cos(g)), 0.62, 0.07, k == 0 ? PETALD : k == 3 ? PETALW : PETAL);
      }
      s.box(x - 0.3, y - 0.42 - 0.3 * hash(x, 8, z), z - 0.3, x + 0.3, y - 0.1, z + 0.3, hash(x, 9, z) > 0.5 ? PETALD : PETAL);
   }

   // ---------------------------------------------------------------- the pieces

   /** One piece of the Held Isle, drawn where it lies: columns three blocks wide, their tops as the blocks were. */
   private static void piece(SculptProps s, int piece) {
      GateA2Garden garden = GateA2Garden.get(0);
      s.blocksAt(0, 0, 0, 0);
      double[] at = middle(piece);
      s.bone("piece", "root", v(at[0], at[1], at[2]));
      int step = 2;
      for (int x = -38; x <= 38; x += step) {
         for (int z = -72; z <= 4; z += step) {
            int lowest = 99, n = 0, turf = 0, wide = 0, x0 = 99, x1 = -99, z0 = 99, z1 = -99;
            for (int a = 0; a < step; a++) {
               for (int b = 0; b < step; b++) {
                  int px = x + a, pz = z + b, kind = garden.kind(px, 11, pz);
                  if (GateA2Garden.piece(px, 11, pz) != piece || kind == GateA2Garden.AIR) {
                     continue;
                  }
                  n++;
                  turf += kind == GateA2Garden.GRASS ? 1 : 0;
                  wide += kind == GateA2Garden.QUARTZ || kind == GateA2Garden.PAVE || kind == GateA2Garden.CLAY ? 1 : 0;
                  x0 = Math.min(x0, px);
                  x1 = Math.max(x1, px);
                  z0 = Math.min(z0, pz);
                  z1 = Math.max(z1, pz);
                  int y = 11;
                  while (y > GateA2Garden.Y0 && deepest(garden, px, y - 1, pz)) {
                     y--;
                  }
                  lowest = Math.min(lowest, y);
               }
            }
            if (n == 0) {
               continue;
            }
            double ax = x0 - 0.5, bx = x1 + 0.5, az = z0 - 0.5, bz = z1 + 0.5;
            s.box(ax, 11, az, bx, 12, bz, wide * 2 > n ? hash(x, 1, z) > 0.4 ? PAVING : LIME : turf * 2 >= n ? GRASS : MOSS);
            double soil = Math.max(lowest, 8);
            if (soil < 11) {
               s.box(ax, soil, az, bx, 11, bz, EARTH);
            }
            if (lowest < soil) {
               s.box(ax, lowest, az, bx, soil, bz, hash(x, 3, z) > 0.25 ? ROCK : EARTH);
            }
         }
      }
      // what stands on it
      for (int x = -36; x <= 36; x++) {
         for (int z = -72; z <= 2; z++) {
            if (GateA2Garden.piece(x, 12, z) != piece) {
               continue;
            }
            int kind = garden.kind(x, 12, z);
            if (kind == GateA2Garden.QUARTZ || kind == GateA2Garden.CALCITE || kind == GateA2Garden.PAVE) {
               int y = 12;
               while (GateA2Garden.solid(garden.kind(x, y, z)) && y < 24) {
                  y++;
               }
               s.box(x - 0.5, 12, z - 0.5, x + 0.5, garden.kind(x, y - 1, z) == GateA2Garden.SLAB ? y - 0.5 : y, z + 0.5, LIME);
            } else if (kind == GateA2Garden.SLAB) {
               s.box(x - 0.5, 12, z - 0.5, x + 0.5, 12.5, z + 0.5, LIME);
            } else if (kind == GateA2Garden.TULIP || kind == GateA2Garden.LILY || kind == GateA2Garden.ALLIUM) {
               s.box(x - 0.04, 12, z - 0.04, x + 0.04, 12.5, z + 0.04, LEAF);
               s.box(x - 0.13, 12.45, z - 0.13, x + 0.13, 12.75, z + 0.13, kind == GateA2Garden.TULIP ? PETALD : kind == GateA2Garden.LILY ? PETALW : PETAL);
            }
         }
      }
      for (double[] a : GateA2Garden.arches()) {
         if ((int)a[4] == piece) {
            arch(s, a);
         }
      }
      // roots that let go
      for (int k = 0; k < 9; k++) {
         double t = (k + 0.5) / 9, y = 9 - 5 * hash(k, piece, 6);
         double[] from = piece == GateA2Garden.FRONT ? v(-15 + 30 * t, y, -13.4) : v((piece == GateA2Garden.WEST ? -17.6 : 17.6), y, -58 + 50 * t);
         double[] to = piece == GateA2Garden.FRONT ? v(from[0] + 1, y - 1.6, -15) : v(from[0] + (piece == GateA2Garden.WEST ? 1.7 : -1.7), y - 1.5, from[2] + 1);
         s.limb(from, to, 0.22, BARK);
      }
   }

   private static boolean deepest(GateA2Garden garden, int x, int y, int z) {
      // hollow within: what lies under the hollow still counts
      for (int k = y; k > GateA2Garden.Y0 && k > y - 40; k--) {
         if (garden.kind(x, k, z) != GateA2Garden.AIR) {
            return true;
         }
      }
      return false;
   }

   /** About what a piece turns as it goes. */
   static double[] middle(int piece) {
      return piece == GateA2Garden.WEST ? v(-26, 6, -34) : piece == GateA2Garden.EAST ? v(26, 6, -34) : v(0, 6, -6);
   }

   // ---------------------------------------------------------------- small things

   /** The one thing here that is growing up. */
   private static void sapling(SculptProps s) {
      for (int k = 0; k < 9; k++) {
         double a = Math.PI * 2 * k / 9;
         s.box(Math.cos(a) * 13 - 2.4, 0, Math.sin(a) * 13 - 2.4, Math.cos(a) * 13 + 2.4, 2.6 + 1.6 * hash(k, 1, 4), Math.sin(a) * 13 + 2.4, k % 3 == 0 ? PAVING : LIME);
      }
      s.disc(v(0, 0.6, 0), v(0, 1, 0), 11.5, 1.4, 8, EARTH);
      s.bone("stem", "root", v(0, 0, 0));
      double[] a = v(0, 0, 0);
      for (int k = 0; k < 4; k++) {
         double[] b = v(1.1 * Math.sin(k * 1.5 + 0.6), 7 * (k + 1), 0.9 * Math.cos(k * 1.7) - 0.9);
         s.limb(a, b, 2 - k * 0.32, k < 2 ? BIRCH : LEAF);
         a = b;
      }
      for (int k = 0; k < 10; k++) {
         double up = 9 + k * 2.3, g = k * 2.399963, l = 8.5 - k * 0.35;
         double[] from = v(0.4, up, 0), to = v(Math.cos(g) * l, up + 3.4, Math.sin(g) * l);
         s.bone("leaf" + k, "stem", from);
         s.limb(from, mix(from, to, 0.6), 0.6, LEAF);
         s.bar(mix(from, to, 0.35), to, v(-Math.sin(g), 0, Math.cos(g)), 4.2, 0.6, k % 2 == 0 ? LEAF : MOSS);
         s.bar(mix(from, to, 0.7), v(to[0] * 1.24, to[1] + 0.6, to[2] * 1.24), v(-Math.sin(g), 0, Math.cos(g)), 2.4, 0.5, LEAF);
      }
      s.bone("top", "stem", v(a[0], a[1], a[2]));
      s.shard(a, v(a[0], a[1] + 5, a[2]), 1.8, LEAF);
   }

   /** The one that has landed. */
   private static void landed(SculptProps s) {
      Mat lit = mat(Sculpt.GLOW, 0.7, 0, 0xffd0e0);
      s.bone("landed", "root", v(0, 0, 0));
      s.bar(v(-3.6, 0.35, 0), v(2.4, 0.35, 0.4), v(0, 0, 1), 5, 0.45, lit);
      s.bar(v(1.6, 0.36, 0.3), v(4.6, 0.62, 0.6), v(0, 0, 1), 3, 0.4, PETAL);
      s.bar(v(-4.8, 0.3, -0.1), v(-3, 0.34, 0), v(0, 0, 1), 2.2, 0.4, PETALD);
      s.bar(v(-3.4, 0.62, 0), v(2.6, 0.64, 0.3), v(0, 0, 1), 0.4, 0.14, PETALW);
   }

   /** What stands where he knelt: two boughs like antlers, in leaf, and the shears with grass through the handles. */
   private static void youngtree(SculptProps s) {
      s.bone("tree", "root", v(0, 0, 0));
      double[] a = v(0, -2, 0);
      for (int k = 0; k < 4; k++) {
         double[] b = v(2.2 * Math.sin(k * 1.3), 9 * (k + 1), 1.6 * Math.cos(k * 1.9) - 1.6);
         s.limb(a, b, 5.4 - k * 0.8, BARK);
         a = b;
      }
      for (int side = -1; side <= 1; side += 2) {
         double[][] p = {a, v(side * 9, 45, -2), v(side * 17, 51, -3), v(side * 21, 60, 0), v(side * 19, 69, 3)};
         for (int i = 0; i < 4; i++) {
            s.limb(p[i], p[i + 1], 2.8 - i * 0.45, BARK);
            double[] t = v(p[i + 1][0] + side * (i % 2 == 0 ? -4 : 7), p[i + 1][1] + 9 - i, p[i + 1][2] + 4);
            s.limb(p[i + 1], t, 1.3, BARK);
            for (int k = 0; k < 17; k++) {
               double[] c = k % 3 == 0 ? p[i + 1] : t;
               double q = 2 + 2.6 * hash(k, i, 5 + side), x = c[0] + (hash(k, i, 1) - 0.5) * 13, y = c[1] + (hash(k, i, 2) - 0.4) * 9, z = c[2] + (hash(k, i, 3) - 0.5) * 12;
               s.box(x, y, z, x + q, y + q, z + q, k % 3 == 0 ? MOSS : k % 4 == 0 ? CLIPPED : LEAF);
            }
         }
      }
      s.bone("steel", "root", v(26, 0, 10));
      GateA2Bodies.shears(s, 26, 1.6, 10, 1.7);
      for (int k = 0; k < 16; k++) {
         double x = 26 + (hash(k, 1, 12) - 0.5) * 26, z = 10 - 14 - 16 * hash(k, 2, 12);
         s.limb(v(x, 0, z), v(x + 2 * (hash(k, 3, 12) - 0.5), 5 + 4 * hash(k, 4, 12), z + 1), 0.6, k % 2 == 0 ? LEAF : MOSS);
      }
   }

   private static void stake(SculptProps s) {
      s.bone("stake", "root", v(0, 0, 0));
      s.limb(v(0, -4, 0), v(0, 40, -1), 3, BIRCH);
      s.shard(v(0, 38, -1), v(0, 44, -1), 3, BIRCH);
      for (int k = 0; k < 3; k++) {
         s.ring(v(0, 14 + k * 9, 4), v(0, 1, 0.1), 7.5, 1.1, 1.6, 10, k == 1 ? ROPE : BARK, 0);
      }
   }
}
