package com.sololeveling;

import static com.sololeveling.Sculpt.cross;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.sub;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;
import java.util.List;

/** What is carved in The Chained Falls (docs/gates/d2-chained-falls.md): the river and what it hangs on, the water that comes, the lock. Its people are in {@link GateD2Bodies}. */
public final class GateD2Shapes {
   static final Mat RIVER = mat(Sculpt.CRYSTAL, .3, .9, 0x3f9e8c, 0x4cae9a, 0x358f80), RIVERL = mat(Sculpt.CRYSTAL, .4, .9, 0x74cdb4, 0x84d8c0, 0x66c0a8), RIVERD = mat(Sculpt.CRYSTAL, .25, .9, 0x2a7a72, 0x246c66, 0x32887e), SUNLIT = mat(Sculpt.GLOW, 1.2, 0, 0xc8f4d8),
      FOAM = mat(Sculpt.CLOTH, .4, .2, 0xf2faf6, 0xe4f2ec, 0xffffff), MIST = mat(Sculpt.CLOTH, .4, 0, 0xdcece8, 0xe8f4f0), RUST = mat(Sculpt.METAL, 0, .3, 0x9a5a34, 0x884c2a, 0xac6a40), RUSTD = mat(Sculpt.METAL, 0, .3, 0x5e3826, 0x523020, 0x6c432e), RUSTL = mat(Sculpt.METAL, 0, .4, 0xc07a48, 0xb06c3c, 0xce8a58),
      IRON = mat(Sculpt.METAL, 0, .6, 0x3f4548, 0x363b3e, 0x4a5154), IRONL = mat(Sculpt.METAL, 0, .8, 0x707a7c, 0x646d70, 0x7e888a), BRASS = mat(Sculpt.METAL, 0, .9, 0xb8904a, 0xa88040, 0xc8a058), OAKW = mat(Sculpt.PLANK, 0, .15, 0x6a5238, 0x5c4630, 0x786042), OAKD = mat(Sculpt.PLANK, 0, .1, 0x40301f, 0x36281a, 0x4b3926), OAKG = mat(Sculpt.PLANK, 0, .1, 0x86806c, 0x78725f, 0x948e7a),
      MOSS = mat(Sculpt.CLOTH, 0, .05, 0x5f7a34, 0x526c2c, 0x6e8a40), MOSSL = mat(Sculpt.CLOTH, 0, .05, 0x88a04c, 0x7a9242, 0x98b05a), DARK = mat(Sculpt.CLOTH, 0, 0, 0x14191a, 0x101415), PAPER = mat(Sculpt.CLOTH, .2, .05, 0xf6f0e0, 0xeae2ce), INK = mat(Sculpt.CLOTH, 0, .05, 0x8a9aa8, 0x7a8a98),
      GOLDF = mat(Sculpt.CLOTH, .3, .6, 0xe89a3c, 0xd8862c, 0xf4b058), PALEF = mat(Sculpt.CLOTH, .3, .6, 0xf4ead8, 0xe8dcc6), DARKF = mat(Sculpt.CLOTH, .1, .5, 0x1f4c4a, 0x1a403e), WARN = mat(Sculpt.GLOW, 4, 0, GateD2Falls.WARNS);
   private static final Mat[] BOW = {mat(Sculpt.GLOW, .7, 0, 0xe8a49c), mat(Sculpt.GLOW, .7, 0, 0xf0c8a0), mat(Sculpt.GLOW, .7, 0, 0xf2ecb0), mat(Sculpt.GLOW, .7, 0, 0xb8e4b4), mat(Sculpt.GLOW, .7, 0, 0xa8d4ec), mat(Sculpt.GLOW, .7, 0, 0xc0b4e4)};
   /** Pieces along each belly of the river; fish in each; the light that runs down it; sections of half a chain; rows of the water that has risen, three blocks each; pieces of the great fall and the white streaks in it. */
   public static final int ROWS = 14, FISH = 5, GLINTS = 7, PARTS = 6, FLOOD = 27, FALL = 9, STREAKS = 22;
   static final List<String> NAMES = List.of("hall", "bollard", "ring", "drop", "boat", "bird", "marl", "fetter", "gatehand");

   private GateD2Shapes() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "hall" -> hall(s);
         case "bollard" -> bollard(s);
         case "ring" -> ring(s);
         case "drop" -> drop(s);
         case "boat" -> boat(s);
         case "bird" -> {
            s.blocksAt(0, 0, 0, 0);
            GateD2Bodies.kingfisher(s, "root", 0, 0, 0, 1.3);
         }
         default -> GateD2Bodies.carve(name, s);
      }
   }

   // ---------------------------------------------------------------- pieces that come back

   /** Turned on a lathe about a line upwards through c: radius and height of each step. */
   static void lathe(Sculpt s, double[] c, double[][] p, int parts, double thick, Mat... m) {
      for (int i = 0; i + 1 < p.length; i++) {
         for (int k = 0; k < parts; k++) {
            double a = Math.PI * 2 * k / parts, x = Math.cos(a), z = Math.sin(a);
            s.bar(v(c[0] + x * p[i][0], c[1] + p[i][1], c[2] + z * p[i][0]), v(c[0] + x * p[i + 1][0], c[1] + p[i + 1][1], c[2] + z * p[i + 1][0]), v(-z, 0, x), 2 * Math.PI * Math.max(p[i][0], p[i + 1][0]) / parts * 1.06, thick, m[(int)(hash(i, k, m.length) * m.length)]);
         }
      }
   }

   /** One link of a chain, long along d: two sides, two rounded ends. */
   static void link(Sculpt s, double[] c, double[] d, double[] side, double length, double wide, double thick, Mat m) {
      d = norm(d);
      side = norm(side);
      double l = length / 2, w = wide / 2, k = Math.min(l, w) * .75;
      double[][] at = {{-l, w - k}, {-l + k, w}, {l - k, w}, {l, w - k}, {l, -w + k}, {l - k, -w}, {-l + k, -w}, {-l, -w + k}};
      double[] n = cross(d, side);
      for (int i = 0; i < 8; i++) {
         double[] a = at[i], b = at[(i + 1) % 8];
         s.bar(v(c[0] + d[0] * a[0] + side[0] * a[1], c[1] + d[1] * a[0] + side[1] * a[1], c[2] + d[2] * a[0] + side[2] * a[1]), v(c[0] + d[0] * b[0] + side[0] * b[1], c[1] + d[1] * b[0] + side[1] * b[1], c[2] + d[2] * b[0] + side[2] * b[1]), n, thick, thick, m);
      }
   }

   /** A gear about a line from east to west. */
   static void cog(Sculpt s, double[] c, double[] n, double r, double thick, int teeth, Mat rim, Mat spoke) {
      s.ring(c, n, r * .84, r * .2, thick, teeth, rim, 0);
      double[] u = norm(cross(Math.abs(n[1]) > .9 ? v(1, 0, 0) : v(0, 1, 0), n)), q = cross(n, u);
      for (int i = 0; i < teeth; i++) {
         double a = Math.PI * 2 * i / teeth, x = Math.cos(a), y = Math.sin(a);
         double[] d = v(u[0] * x + q[0] * y, u[1] * x + q[1] * y, u[2] * x + q[2] * y);
         s.bar(v(c[0] + d[0] * r * .84, c[1] + d[1] * r * .84, c[2] + d[2] * r * .84), v(c[0] + d[0] * r * 1.1, c[1] + d[1] * r * 1.1, c[2] + d[2] * r * 1.1), n, thick * .8, r * .24, rim);
      }
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * i / 3, x = Math.cos(a) * r * .8, y = Math.sin(a) * r * .8;
         s.limb(v(c[0] - u[0] * x - q[0] * y, c[1] - u[1] * x - q[1] * y, c[2] - u[2] * x - q[2] * y), v(c[0] + u[0] * x + q[0] * y, c[1] + u[1] * x + q[1] * y, c[2] + u[2] * x + q[2] * y), r * .16, spoke);
      }
      s.disc(c, n, r * .3, thick * 1.5, 6, spoke);
   }

   /** The outline of a lane one block long to +z, drawn out by the art, and arrows that run along it by themselves. In blocks. */
   static void lane(Sculpt s, String bone, double half, int arrows) {
      s.bone(bone, "root", v(0, .06, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * half - .05, .05, 0, d * half + .05, .1, 1, WARN);
      }
      s.box(-half, .05, .992, half, .1, 1, WARN);
      for (int i = 0; i < arrows; i++) {
         s.bone(bone + i, "root", v(0, .06, 0));
         for (int d = -1; d <= 1; d += 2) {
            s.bar(v(0, .08, .34), v(d * half * .72, .08, -.2), v(0, 1, 0), .05, .16, WARN);
         }
      }
   }

   /** The outline of a part of a round that opens to +z: from one reach to another, so many degrees wide; {@code bone + "g"} grows over it. In blocks. */
   static void sector(Sculpt s, String bone, double from, double to, double degrees) {
      for (int k = 0; k < 2; k++) {
         s.bone(k == 0 ? bone : bone + "g", "root", v(0, .06, 0));
         int parts = Math.max(to <= 1 ? 20 : 5, (int)Math.ceil(degrees * to / 95));
         double half = Math.toRadians(degrees / 2);
         for (int e = 0; e < (from > 0 && k == 0 ? 2 : 1); e++) {
            double r = e == 0 ? to : from;
            for (int i = 0; i < parts; i++) {
               double a = -half + 2 * half * (i + (k == 0 ? 0 : .22)) / parts, b = -half + 2 * half * (i + (k == 0 ? 1 : .78)) / parts;
               s.bar(v(Math.sin(a) * r, .08, Math.cos(a) * r), v(Math.sin(b) * r, .08, Math.cos(b) * r), v(0, 1, 0), .05, to <= 1 ? .05 : k == 0 ? .1 : .16, WARN);
            }
         }
         if (k == 0 && degrees < 359) {
            for (int d = -1; d <= 1; d += 2) {
               s.bar(v(Math.sin(d * half) * from, .08, Math.cos(half) * from), v(Math.sin(d * half) * to, .08, Math.cos(half) * to), v(0, 1, 0), .05, .1, WARN);
            }
         }
      }
   }

   private static void fish(Sculpt s, double k, Mat a, Mat b) {
      s.box(-.16 * k, -.26 * k, -.6 * k, .16 * k, .24 * k, .55 * k, a);
      s.shard(v(0, 0, .4 * k), v(0, -.03 * k, 1.05 * k), .42 * k, b);
      s.bar(v(0, 0, -.55 * k), v(0, .34 * k, -1.15 * k), v(0, 1, 0), .34 * k, .08 * k, b);
      s.bar(v(0, 0, -.55 * k), v(0, -.34 * k, -1.15 * k), v(0, 1, 0), .34 * k, .08 * k, b);
      s.bar(v(0, .2 * k, .25 * k), v(0, .5 * k, -.2 * k), v(0, 0, 1), .4 * k, .07 * k, b);
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * .15 * k, -.08 * k, .25 * k), v(d * .55 * k, -.2 * k, -.1 * k), v(0, 0, 1), .3 * k, .06 * k, b);
      }
   }

   /** Where the winch stands. */
   static final double[] WINCH = {0, 6, 4};

   /** All that hangs, stands or runs in the gorge and is not a block. Bones by their makers. */
   private static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      river(s);
      flood(s);
      falls(s);
      s.blocksAt(0, 0, GateD2Falls.GATES, 0);
      gates(s);
      s.blocksAt(-GateD2Place.WHEEL[0], GateD2Place.WHEEL[1], GateD2Place.WHEEL[2], 0);
      wheel(s);
      s.blocksAt(WINCH[0], WINCH[1], WINCH[2], 0);
      winch(s);
   }

   // ---------------------------------------------------------------- the river

   /** Where the river hangs, x from its middle, over the gate's own middle. */
   public static double[] hung(int part, double t, double x) {
      double[] at = GateD2Falls.hangs(part, t);
      double sags = Math.sin(Math.PI * t);
      return v(x * (1 - .1 * sags), at[1] + GateD2Falls.lifts(x) * (part == 2 ? t : 1) - .8 * sags * (1 - Math.pow(x / GateD2Falls.HALF, 2)), at[0]);
   }

   /** From the lip over three chains. Bones: b0r0.. pieces of a belly, b0f0.. its fish, b0g0.. light on it, c0 to c2 with c0L0.. its halves. */
   private static void river(SculptProps s) {
      int across = 10;
      double w = GateD2Falls.HALF * 2 / across;
      for (int p = 0; p < 3; p++) {
         for (int i = 0; i < ROWS; i++) {
            double t0 = i / (double)ROWS, t1 = (i + 1.0) / ROWS;
            double[] mid = hung(p, (t0 + t1) / 2, 0);
            s.bone("b" + p + "r" + i, "root", mid);
            for (int k = 0; k < across; k++) {
               double x = -GateD2Falls.HALF + (k + .5) * w, h = hash(k, i, 60 + p), swell = .28 * Math.sin(k * 1.9 + i * .8 + p);
               double[] a = hung(p, t0, x), b = hung(p, t1, x);
               a[1] += swell;
               b[1] += .28 * Math.sin(k * 1.9 + (i + 1) * .8 + p);
               boolean edge = k == 0 || k == across - 1;
               s.bar(a, b, v(1, 0, 0), w * (edge ? .8 : 1.04), .62 + .3 * Math.sin(Math.PI * (t0 + t1) / 2), h > .72 ? RIVERL : h < .24 || edge ? RIVERD : RIVER);
               // the white of it, where it bends over the chain, and long streaks down the middle
               if (i == 0 || i == ROWS - 1 || h > .86) {
                  double[] c = mix(a, b, .1), d = mix(a, b, .9);
                  double off = (hash(k, i, 61) - .5) * w * .5;
                  for (int side = -1; side <= 1; side += 2) {
                     s.bar(v(c[0] + off, c[1] + side * .5, c[2]), v(d[0] + off, d[1] + side * .5, d[2]), v(1, 0, 0), w * (i == 0 || i == ROWS - 1 ? .7 : .22), .14, FOAM);
                  }
               }
            }
         }
         for (int i = 0; i < FISH; i++) {
            s.bone("b" + p + "f" + i, "root", v(0, 0, 0));
            fish(s, 1.0 + .5 * hash(i, p, 62), i % 3 == 0 ? PALEF : i % 3 == 1 ? GOLDF : DARKF, i % 3 == 1 ? PALEF : GOLDF);
         }
         for (int i = 0; i < GLINTS; i++) {
            s.bone("b" + p + "g" + i, "root", v(0, 0, 0));
            double x = 0, l = 1.4 + 2.2 * hash(i, p, 63);
            for (int k = 0; k < 3; k++) {
               s.box(x - .11, -.06, -l * (.5 - .14 * k), x + .11, .06, l * (.5 - .14 * k), SUNLIT);
               x += .42;
            }
         }
      }
      // the river before it falls
      s.bone("source", "root", v(0, GateD2Falls.LIP, -46));
      for (int i = 0; i < 7; i++) {
         for (int k = 0; k < across; k++) {
            double x = -GateD2Falls.HALF + (k + .5) * w, z = GateD2Falls.CLIFF - 1 - i * 2.7, h = hash(k, i, 64);
            s.box(x - w * .52, GateD2Falls.LIP - .7, z - 1.4, x + w * .52, GateD2Falls.LIP - .12 + .1 * h, z + 1.4, h > .7 ? RIVERL : h < .25 ? RIVERD : RIVER);
         }
      }
      // the last fold: it hangs over the lowest chain and drips
      s.bone("hem", "root", v(0, GateD2Falls.CHAINS[0][1], GateD2Falls.CHAINS[0][0]));
      for (int k = 0; k < 30; k++) {
         double x = -GateD2Falls.HALF + k + .5, l = 1.2 + 3.6 * hash(k, 1, 65) + 1.6 * Math.sin(k * .55);
         double[] top = v(x, GateD2Falls.CHAINS[0][1] + GateD2Falls.lifts(x) + .3, GateD2Falls.CHAINS[0][0] + .5), low = v(x + .1, top[1] - Math.max(.8, l), top[2] + .55);
         s.bar(top, low, v(1, 0, 0), 1.04, .5, hash(k, 2, 65) > .6 ? RIVERL : RIVER);
         s.shard(v(low[0], low[1] + .2, low[2]), v(low[0], low[1] - .6 - 1.4 * hash(k, 3, 65), low[2] + .1), .5, k % 3 == 0 ? FOAM : RIVERL);
      }
      for (int c = 0; c < 3; c++) {
         chain(s, c);
      }
   }

   /** One of the three great chains, in halves that can swing down: each of six sections hangs on the one before. */
   private static void chain(SculptProps s, int c) {
      double z = GateD2Falls.CHAINS[c][0], y = GateD2Falls.CHAINS[c][1], far = GateD2Falls.wide(z) + y * .085 + 1.5;
      for (int d = -1; d <= 1; d += 2) {
         String side = d < 0 ? "L" : "R", on = "root";
         int links = 18;
         for (int i = 0; i < links; i++) {
            double x0 = far * (1 - i / (double)links), x1 = far * (1 - (i + 1.0) / links);
            double[] a = v(d * x0, y - .9 + GateD2Falls.lifts(x0), z), b = v(d * x1, y - .9 + GateD2Falls.lifts(x1), z);
            if (i % (links / PARTS) == 0) {
               String name = "c" + c + side + i / (links / PARTS);
               s.bone(name, on, a);
               on = name;
            }
            link(s, mix(a, b, .5), sub(b, a), i % 2 == 0 ? v(0, 1, 0) : v(0, 0, 1), far / links * 1.42, 1.5, .42, i % 5 == 2 ? RUSTL : i % 3 == 0 ? RUSTD : RUST);
         }
         // the plate it goes into the rock by
         s.bone("wall" + c + side, "root", v(d * far, y, z));
         double yy = y - .9 + GateD2Falls.lifts(far);
         s.disc(v(d * (far - .4), yy, z), v(1, 0, 0), 2.2, .7, 8, RUSTD);
         s.ring(v(d * (far - .9), yy, z), v(1, 0, 0), 1.5, .4, .5, 12, RUST, 0);
         for (int i = 0; i < 8; i++) {
            double a = Math.PI * i / 4;
            s.disc(v(d * (far - .85), yy + Math.sin(a) * 1.85, z + Math.cos(a) * 1.85), v(1, 0, 0), .2, .3, 4, RUSTL);
         }
      }
   }

   /** The middle of a row of the flood. */
   public static double row(int i) {
      return 39.5 - i * 3.0;
   }

   private static double low(double x, double z) {
      return .06 * Math.sin(x * .42 + z * .3) + .03 * Math.sin(x * 1.1 - z * .7);
   }

   /** Its colour lies in long strands, not in tiles. */
   private static Mat water(double across, double along, double odd) {
      double f = Math.sin(across + .8 * Math.sin(along)) + .6 * Math.sin(across * 2.3 - along * 1.7 + 2) + (odd - .5) * .9;
      return f > .75 ? RIVERL : f < -.85 ? RIVERD : RIVER;
   }

   /** The water that has risen: rows from south to north, each in a middle (m) and its sides (s). Its top is at y 0. */
   private static void flood(SculptProps s) {
      for (int i = 0; i < FLOOD; i++) {
         double z = row(i), wide = Math.max(GateD2Falls.wide(z), Math.max(GateD2Falls.wide(z - 1.5), GateD2Falls.wide(z + 1.5))) + 2.4;
         int n = (int)Math.ceil(wide * 2 / 1.55);
         double w = wide * 2 / n;
         for (int part = 0; part < 2; part++) {
            s.bone("w" + i + (part == 0 ? "m" : "s"), "root", v(0, 0, z));
            for (int k = 0; k < n; k++) {
               double x = -wide + (k + .5) * w, h = hash(k, i, 70);
               if (Math.abs(x) < 13 != (part == 0)) {
                  continue;
               }
               for (int q = -1; q <= 1; q += 2) {
                  double cz = z + q * .75, low = low(x, cz);
                  s.box(x - w * .505, -.5 + low, cz - .76, x + w * .505, low, cz + .76, water(x * .42, cz * .16, hash(k, i, 70 + q)));
               }
               double low = low(x, z);
               // foam lies in long torn lines, across the way it goes
               int lines = Math.abs(x) > wide - w * 1.5 ? 2 : h > .62 ? 1 : 0;
               for (int j = 0; j < lines; j++) {
                  double fx = x + (hash(k, j, 71 + i) - .5) * w * .8, fz = z + (hash(j, k, 72 + i) - .5) * 2.4, l = .3 + 1.1 * hash(k, j, 73 + i);
                  s.bar(v(fx - l, low + .02, fz), v(fx + l, low + .02, fz + .5 * (hash(k, j, 74) - .5)), v(0, 0, 1), .07 + .1 * hash(j, k, 75), .1, h > .96 && j == 0 ? SUNLIT : FOAM);
               }
            }
         }
      }
      // white water from step to step
      for (int step = 0; step < 2; step++) {
         double edge = step == 0 ? GateD2Falls.EDGE1 + .8 : GateD2Falls.EDGE2 + .8, half = GateD2Falls.wide(edge) - 1;
         s.bone("step" + step, "root", v(0, GateD2Falls.TIER[step + 1], edge));
         for (int k = 0; k < 24; k++) {
            double x = -half + (k + .5) * half / 12, h = hash(k, step, 75), y = GateD2Falls.TIER[step + 1];
            double[] a = v(x, y + .3, edge - 1.4), b = v(x, y + .12, edge + .6 + .3 * h), c = v(x, y - 5.7, edge + 1.7 + .5 * h);
            s.bar(a, b, v(1, 0, 0), half / 12 * 1.03, .2, h > .5 ? RIVERL : RIVER);
            s.bar(b, c, v(1, 0, 0), half / 12 * (.6 + .42 * h), .22, h > .62 ? FOAM : h > .25 ? RIVERL : RIVER);
            for (int j = 0; j < 2; j++) {
               s.shard(v(c[0] + (hash(k, j, 76) - .5) * 1.6, y - 5.9, c[2]), v(c[0] + (hash(k, j, 77) - .5) * 2, y - 4.9 + hash(k, j, 78), c[2] + .9), .7, FOAM);
            }
         }
      }
   }

   /** The river, falling again. Bones f0.. from the top down, s0.. white streaks that run down it, p0.. the spray at its foot, bow. */
   private static void falls(SculptProps s) {
      double z = GateD2Falls.CLIFF + 1.2, top = GateD2Falls.LIP, foot = 10.6;
      int across = 34;
      for (int i = 0; i < FALL; i++) {
         double y0 = top - (top - foot) * i / FALL, y1 = top - (top - foot) * (i + 1) / FALL;
         s.bone("f" + i, "root", v(0, y0, z));
         for (int k = 0; k < across; k++) {
            double x = -GateD2Falls.HALF + (k + .5) * GateD2Falls.HALF * 2 / across, h = hash(k, i, 80), out = 1.7 * Math.sqrt((i + .5) / FALL) + .5 * Math.sin(k * .58), next = 1.7 * Math.sqrt((i + 1.5) / FALL) + .5 * Math.sin(k * .58), low = i / (double)FALL;
            s.bar(v(x, y0 + .2, z + out), v(x * 1.02, y1 - .2, z + next), v(1, 0, 0), GateD2Falls.HALF * 2 / across * 1.06, .5, water(k * .9, i * .5, hash(k, 3, 80)));
            // white in it: thin and torn at the top, and nearly all of it at the foot
            for (int j = 0; j < 2; j++) {
               double q = hash(k, i, 83 + j), fx = x + (hash(k, i, 85 + j) - .5) * .7, t = hash(i, k, 87 + j) * .5, e = Math.min(1, t + .35 + .5 * q);
               if (q < .3 + .62 * low * low) {
                  s.bar(v(fx, y0 + (y1 - y0) * t, z + out + (next - out) * t + .3), v(fx * 1.01, y0 + (y1 - y0) * e, z + out + (next - out) * e + .34), v(1, 0, 0), .16 + .5 * low * hash(k, i, 89), .16, FOAM);
               }
            }
         }
      }
      for (int i = 0; i < STREAKS; i++) {
         s.bone("s" + i, "root", v(0, 0, 0));
         double l = 1.6 + 3.2 * hash(i, 1, 81);
         s.shard(v(0, l, 0), v(0, -l, .12), .34 + .4 * hash(i, 2, 81), i % 4 == 0 ? SUNLIT : FOAM);
      }
      for (int i = 0; i < 12; i++) {
         s.bone("p" + i, "root", v(0, 0, 0));
         for (int k = 0; k < 7; k++) {
            double a = k * 2.4 + i, r = .7 * Math.sqrt(k), q = .5 + .5 * hash(i, k, 82);
            s.shard(v(Math.cos(a) * r, -.4, Math.sin(a) * r), v(Math.cos(a) * r * 1.6, 1.1 + 1.6 * q, Math.sin(a) * r * 1.6), .9 * q + .3, k % 3 == 0 ? MIST : FOAM);
         }
      }
      s.bone("bow", "root", v(-4, 10, -27));
      for (int b = 0; b < BOW.length; b++) {
         double r = 13 - b * .3;
         for (int i = 0; i < 30; i++) {
            double a = Math.PI * i / 30, q = Math.PI * (i + 1) / 30;
            s.bar(v(-4 + Math.cos(a) * r, 10 + Math.sin(a) * r, -27), v(-4 + Math.cos(q) * r, 10 + Math.sin(q) * r, -27), v(0, 0, 1), .06, .3, BOW[b]);
         }
      }
   }

   // ---------------------------------------------------------------- what men made

   /** The two leaves of the lock, thirteen high, shut to a point; they open to the south. */
   private static void gates(SculptProps s) {
      for (int d = -1; d <= 1; d += 2) {
         String leaf = d < 0 ? "leafL" : "leafR";
         s.bone(leaf, "root", v(d * 9.6, 0, 0));
         double[] hinge = v(d * 9.6, 0, 0), meet = v(d * .12, 0, -1.5);
         double[] way = norm(sub(meet, hinge)), n = v(-way[2], 0, way[0]);
         double long_ = Math.hypot(meet[0] - hinge[0], meet[2]);
         int planks = 12;
         for (int i = 0; i < planks; i++) {
            double t = (i + .5) / planks, h = hash(i, d, 85), top = 12.4 + .5 * h;
            double[] a = mix(hinge, meet, t);
            s.bar(v(a[0], .1, a[2]), v(a[0], top, a[2]), way, long_ / planks * .97, .34 + .1 * h, h > .7 ? OAKG : h > .3 ? OAKW : OAKD);
            // it has stood in water to here
            if (h > .25) {
               s.bar(v(a[0] - n[0] * .22 * -d, .1, a[2] - .24), v(a[0], 1.2 + 3.2 * h, a[2] - .24), way, long_ / planks * .8, .1, h > .6 ? MOSSL : MOSS);
            }
         }
         for (double y : new double[] {1, 4.4, 7.8, 11.2}) {
            for (int f = -1; f <= 1; f += 2) {
               double[] a = v(hinge[0], y, hinge[2] + f * .34), b = v(meet[0], y, meet[2] + f * .34);
               s.bar(a, b, v(0, 1, 0), .62, .3, OAKD);
               s.bar(v(a[0], y, a[2] + f * .14), v(mix(a, b, .94)[0], y, mix(a, b, .94)[2] + f * .14), v(0, 1, 0), .26, .14, RUST);
               for (int i = 0; i < 6; i++) {
                  double[] c = mix(a, b, .08 + i * .165);
                  s.disc(v(c[0], y, c[2] + f * .22), v(0, 0, 1), .15, .12, 4, RUSTL);
               }
            }
         }
         for (int f = 0; f < 3; f++) {
            s.bar(v(mix(hinge, meet, .05)[0], 1.2 + f * 3.4, mix(hinge, meet, .05)[2] - .42), v(mix(hinge, meet, .95)[0], 4.2 + f * 3.4, mix(hinge, meet, .95)[2] - .42), v(0, 1, 0), .4, .14, RUSTD);
         }
         // a hatch with its rack, and the beam the leaf was pushed by
         double[] h = mix(hinge, meet, .5);
         s.bar(v(h[0], .8, h[2] - .5), v(h[0], 3.6, h[2] - .5), way, 2.2, .2, IRON);
         s.bar(v(h[0], 3.6, h[2] - .52), v(h[0], 13.6, h[2] - .52), way, .3, .24, RUSTD);
         for (int i = 0; i < 16; i++) {
            s.bar(v(h[0], 5 + i * .5, h[2] - .7), v(h[0], 5.2 + i * .5, h[2] - .7), way, .3, .16, RUST);
         }
         cog(s, v(h[0] - d * .5, 13.2, h[2] - .7), n, .62, .2, 9, RUST, IRON);
         double[] tail = v(d * 13, 13.1, .5);
         s.bar(v(meet[0], 13.05, meet[2]), tail, v(0, 1, 0), .8, .8, OAKW);
         s.bar(v(d * 11.6, 13.1, .3), tail, v(0, 1, 0), .95, .95, OAKG);
      }
   }

   /** The mill wheel, nine across, its axle from east to west through the origin. */
   private static void wheel(SculptProps s) {
      s.bone("wheel", "root", v(0, 0, 0));
      s.limb(v(-1.7, 0, 0), v(1.7, 0, 0), .6, OAKD);
      for (int d = -1; d <= 1; d += 2) {
         s.disc(v(d * 1.05, 0, 0), v(1, 0, 0), .8, .3, 7, RUST);
         s.ring(v(d * 1.0, 0, 0), v(1, 0, 0), 4.0, .5, .24, 20, OAKW, .06);
         s.ring(v(d * 1.02, 0, 0), v(1, 0, 0), 4.3, .12, .3, 20, RUSTD, 0);
         for (int i = 0; i < 5; i++) {
            double a = Math.PI * i / 5 + .1;
            s.limb(v(d * .98, Math.cos(a) * 4, Math.sin(a) * 4), v(d * .98, -Math.cos(a) * 4, -Math.sin(a) * 4), .26, i % 2 == 0 ? OAKW : OAKG);
         }
      }
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * i / 8, b = a + .34;
         if (i == 5) {
            continue;
         }
         s.bar(v(0, Math.cos(a) * 3.6, Math.sin(a) * 3.6), v(0, Math.cos(b) * 4.5, Math.sin(b) * 4.5), v(1, 0, 0), 1.9, .14, i % 3 == 0 ? OAKG : i % 3 == 1 ? OAKW : MOSS);
      }
   }

   /** The winch he was told to stand at: a frame of iron, a drum of chain, a crank each side. */
   private static void winch(SculptProps s) {
      s.bone("winch", "root", v(0, 0, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(d * 1.25, 0, -.7), v(d * 1.25, 1.7, 0), .26, IRON);
         s.limb(v(d * 1.25, 0, .7), v(d * 1.25, 1.7, 0), .26, IRON);
         s.box(d * 1.25 - .24, 0, -1, d * 1.25 + .24, .16, 1, RUSTD);
         s.disc(v(d * 1.25, 1.55, 0), v(1, 0, 0), .34, .42, 6, RUST);
      }
      s.limb(v(-1.2, .5, -.5), v(1.2, .5, -.5), .16, RUST);
      s.bone("drum", "root", v(0, 1.55, 0));
      s.disc(v(0, 1.55, 0), v(1, 0, 0), .62, 2.0, 8, OAKD);
      for (int d = -1; d <= 1; d += 2) {
         cog(s, v(d * 1.02, 1.55, 0), v(1, 0, 0), 1.0, .16, 14, RUST, IRON);
         s.limb(v(d * 1.55, 1.55, 0), v(d * 1.55, 2.5, 0), .16, IRONL);
         s.limb(v(d * 1.55, 2.5, 0), v(d * 2.1, 2.5, 0), .18, OAKG);
      }
      for (int i = 0; i < 9; i++) {
         s.ring(v(-.82 + i * .205, 1.55, 0), v(1, 0, 0), .72, .16, .15, 9, i % 2 == 0 ? RUST : RUSTL, 0);
      }
      s.bone("winch", "root", null);
      // from the drum over the edge
      for (int i = 0; i < 7; i++) {
         double t = i / 6.0;
         link(s, v(.1, 1.4 - t * 1.3, .75 + t * 1.6), v(0, -1.3, 1.6), i % 2 == 0 ? v(1, 0, 0) : v(0, 1.6, 1.3), .5, .32, .09, RUST);
      }
   }

   /** What the river is made fast to. Bones post (it can lean), wraps, tether: the chain up to the great one, t0.. its links. */
   private static void bollard(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.disc(v(0, .07, 0), v(0, 1, 0), 1.0, .14, 8, RUSTD);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * i / 3 + .3;
         s.disc(v(Math.cos(a) * .82, .18, Math.sin(a) * .82), v(0, 1, 0), .12, .12, 4, RUSTL);
      }
      s.bone("post", "root", v(0, .1, 0));
      lathe(s, v(0, 0, 0), new double[][] {{.66, .1}, {.5, .3}, {.42, .8}, {.46, 1.35}, {.72, 1.6}, {.74, 1.85}, {.5, 2.05}}, 12, .16, IRON, RUSTD, IRON);
      s.disc(v(0, 2.02, 0), v(0, 1, 0), .56, .16, 7, RUST);
      s.disc(v(0, 1.0, 0), v(0, 1, 0), .36, 1.8, 5, IRON);
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(0, 1.15, 0), v(d * 1.05, 1.22, 0), .24, RUST);
         s.disc(v(d * 1.05, 1.22, 0), v(1, 0, 0), .22, .16, 6, RUSTL);
      }
      s.bone("wraps", "post", v(0, .8, 0));
      for (int i = 0; i < 3; i++) {
         for (int k = 0; k < 9; k++) {
            double a = Math.PI * 2 * (k + i * .5) / 9;
            link(s, v(Math.cos(a) * .6, .45 + i * .25, Math.sin(a) * .6), v(-Math.sin(a), 0, Math.cos(a)), k % 2 == 0 ? v(0, 1, 0) : v(Math.cos(a), 0, Math.sin(a)), .5, .24, .08, i == 1 ? RUSTL : RUST);
         }
      }
      s.bone("tether", "root", v(0, 1, 0));
      for (int i = 0; i < 26; i++) {
         link(s, v(.5, 1.4 + i, 0), v(0, 1, 0), i % 2 == 0 ? v(1, 0, 0) : v(0, 0, 1), 1.3, .5, .15, i % 4 == 0 ? RUSTD : RUST);
      }
   }

   // ---------------------------------------------------------------- small things

   /** A ring one block round, and one that grows to it. */
   private static void ring(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      sector(s, "ring", 0, 1, 360);
      s.bone("ring", "root", v(0, .06, 0));
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * i / 4;
         s.bar(v(Math.cos(a) * .82, .08, Math.sin(a) * .82), v(Math.cos(a), .08, Math.sin(a)), v(0, 1, 0), .05, .05, WARN);
      }
   }

   private static void drop(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("drop", "root", v(0, 0, 0));
      s.disc(v(0, 1.0, 0), v(0, 1, 0), 1.15, 1.5, 8, RIVER);
      s.disc(v(0, .55, 0), v(0, 1, 0), .85, 1.5, 7, RIVERL);
      s.disc(v(0, 1.8, 0), v(0, 1, 0), .8, .9, 7, RIVERL);
      for (int i = 0; i < 9; i++) {
         double a = i * 2.4, r = .3 + .25 * hash(i, 1, 90);
         s.shard(v(Math.cos(a) * r, 1.8, Math.sin(a) * r), v(Math.cos(a) * r * 1.7, 3.2 + 1.8 * hash(i, 2, 90), Math.sin(a) * r * 1.7), .5, i % 2 == 0 ? FOAM : RIVERL);
      }
   }

   /** A paper boat, folded from a page of a lock's book. It looks to +z. */
   private static void boat(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("boat", "root", v(0, 2, 0));
      for (int j = 0; j < 6; j++) {
         double y = .3 + j * .95, l = 4.6 + j * .95, w = .9 + j * .52;
         for (int d = -1; d <= 1; d += 2) {
            s.bar(v(d * w, y, -l * .42), v(d * w, y, l * .42), v(1, 0, 0), .4, 1.05, PAPER);
            for (int e = -1; e <= 1; e += 2) {
               s.bar(v(d * w, y, e * l * .4), v(0, y + j * .16, e * l), v(0, 1, 0), 1.05, .4, PAPER);
            }
            if (j == 2 || j == 4) {
               s.box(d * (w + .1) - .16, y - .12, -l * .36, d * (w + .1) + .16, y + .12, l * (.36 - .05 * j), INK);
            }
         }
      }
      s.box(-.9, .1, -3.6, .9, .5, 3.6, PAPER);
      // the fold that stands up in the middle
      for (int i = 0; i < 8; i++) {
         double half = 4.6 * (1 - i / 8.0);
         s.box(-.4 + i * .02, .6 + i * 1.2, -half, .4 - i * .02, 1.85 + i * 1.2, half, PAPER);
      }
   }
}
