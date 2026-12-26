package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;
import java.util.List;

/** What is carved in the Salt Saints and does not walk: the people of the streets, the unfinished, water. Those who get up are in {@link GateC2Bodies}. */
final class GateC2Shapes {
   static final Mat SALT = mat(Sculpt.ROCK, .10, .4, 0xf2ded4, 0xe8d2c8, 0xfaeae2), SALTR = mat(Sculpt.ROCK, .06, .4, 0xe8b4a8, 0xdea89c, 0xf0c2b6), SALTD = mat(Sculpt.ROCK, .02, .3, 0xb87870, 0xac6c66, 0xc4867e), RAW = mat(Sculpt.ROCK, 0, .15, 0x7e3e42, 0x70363a, 0x8c4a4c),
      RAWD = mat(Sculpt.ROCK, 0, .1, 0x5e2c32, 0x54262c, 0x68343a), GLOW = mat(Sculpt.GLOW, 1.7, 0, 0xffa088, 0xff927c, 0xffb098), HOT = mat(Sculpt.GLOW, 3, 0, 0xffe0c8), EYES = mat(Sculpt.GLOW, 2, 0, 0xff5c44), LINE = mat(Sculpt.ROCK, 0, 0, 0x5e2c32),
      WET = mat(Sculpt.CRYSTAL, .35, 1, 0xe2f0f2, 0xd2e6ea), WATER = mat(Sculpt.GLOW, .5, .9, 0x9fdcea, 0x8cd0e2, 0xb4e6f0), WATERD = mat(Sculpt.GLOW, .3, .9, 0x6fb8d0, 0x60a8c4), CRYSTAL = mat(Sculpt.CRYSTAL, .25, 1, 0xf0a8a0, 0xe89890, 0xf8bcb2), CRYSTALL = mat(Sculpt.CRYSTAL, .5, 1, 0xffd4c8, 0xffc4b8),
      WOOD = mat(Sculpt.PLANK, 0, .1, 0x8a6238, 0x7a5630, 0x9a7044), WOODD = mat(Sculpt.PLANK, 0, .1, 0x5c3f28, 0x503622, 0x68482e), WOODL = mat(Sculpt.PLANK, 0, .1, 0xb88a54, 0xa87c4a, 0xc89a62);

   private GateC2Shapes() {
   }

   static final List<String> NAMES = List.of("wash", "lines", "table", "dice", "hoop", "cradle", "mender", "raw_baker", "raw_washer", "raw_porter", "crystals", "spring", "portrait", "tears", "crack", "baker", "washer", "porter", "chipling", "hand", "likeness", "carver");
   static final String[] TRADES = {"baker", "washer", "porter"};
   /** Strips of water on the end wall; spikes in a crack; pieces of what closes the way. */
   static final int STRIPS = 26, SPIKES = 14, PIECES = 13;

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "wash" -> wash(s);
         case "lines" -> lines(s);
         case "table" -> table(s);
         case "dice" -> dice(s);
         case "hoop" -> hoop(s);
         case "cradle" -> cradle(s);
         case "mender" -> mender(s);
         case "crystals" -> crystals(s);
         case "spring" -> spring(s);
         case "portrait" -> portrait(s);
         case "tears" -> tears(s);
         case "crack" -> crack(s);
         case "raw_baker", "raw_washer", "raw_porter" -> raw(s, name.substring(4));
         default -> GateC2Bodies.carve(name, s);
      }
   }

   // ---------------------------------------------------------------- people at ordinary things

   /** Somebody of salt, 32 high; hl and hr are where the hands are. Hips at 14, or 8 when sitting. Nobody here has a face. */
   private static void person(SculptProps s, int look, double[] hl, double[] hr, boolean sits, double lean, Mat a, Mat b) {
      double hip = sits ? 8.5 : 14, sh = hip + 9.6;
      if (sits) {
         for (int d = -1; d <= 1; d += 2) {
            s.limb(v(d * 1.9, hip, 0), v(d * 2.2, hip - .3, 6.4), 3.4, b);
            s.limb(v(d * 2.2, hip, 6.2), v(d * 2.2, .6, 6.8), 2.8, b);
            s.box(d * 2.2 - 1.4, 0, 5.4, d * 2.2 + 1.4, 1.5, 9.2, b);
         }
      } else if (look % 2 == 0) {
         for (int i = 0; i < 10; i++) {
            double q = Math.PI * i / 5, c = Math.cos(q), w = Math.sin(q);
            s.bar(v(c * 2.8, hip + 1, w * 2.2), v(c * 5.2, .1, w * 4.8), v(-w, 0, c), 3.4, .8, i % 3 == 0 ? b : a);
         }
      } else {
         for (int d = -1; d <= 1; d += 2) {
            s.limb(v(d * 1.8, hip, 0), v(d * 2.2, 1, d * .7), 3.3, b);
            s.box(d * 2.2 - 1.5, 0, d * .7 - 1.6, d * 2.2 + 1.5, 1.8, d * .7 + 3, a);
         }
      }
      double[] neck = v(0, sh + 1, lean);
      s.bar(v(0, hip - .4, 0), neck, v(1, 0, 0), 6.4, 4.4, a);
      s.bar(v(0, hip + 5, lean * .5), neck, v(1, 0, 0), 7.4, 4.8, a);
      s.bar(v(0, hip - (sits ? 1 : 5), sits ? 5 : 3), v(0, sh - 1.5, lean + 2.6), v(1, 0, 0), 4.6, .7, b);
      double y = sh + 2;
      s.box(-2.5, y, lean - 2.4, 2.5, y + 5.6, lean + 2.4, SALT);
      s.box(-2, y - 1, lean - 1.4, 2, y + .4, lean + 1.8, SALT);
      hair(s, look, y, lean, a, b);
      double[][] hands = {hr, hl};
      for (int i = 0; i < 2; i++) {
         int d = i * 2 - 1;
         double[] o = v(d * 4, sh, lean * .8), h = hands[i], m = mix(o, h, .5);
         m[1] -= 2;
         m[0] += d * 1.2;
         s.limb(o, m, 2.6, a);
         s.limb(m, h, 2.2, a);
         s.box(h[0] - 1.1, h[1] - 1.1, h[2] - 1.1, h[0] + 1.1, h[1] + 1.1, h[2] + 1.1, SALT);
      }
   }

   static void hair(SculptProps s, int look, double y, double lean, Mat a, Mat b) {
      switch (look % 3) {
         case 0 -> {
            // a kerchief
            s.box(-3, y + 2.2, lean - 3, 3, y + 6.4, lean + 1.2, b);
            s.box(-1.6, y, lean - 3.8, 1.6, y + 4, lean - 2.4, b);
         }
         case 1 -> {
            // a cap
            s.box(-3, y + 4.6, lean - 2.9, 3, y + 6.6, lean + 2.9, b);
            s.box(-2.6, y + 4.6, lean + 2.6, 2.6, y + 5.2, lean + 4.6, b);
         }
         default -> {
            // a knot of hair
            s.box(-2.9, y + 3.4, lean - 2.9, 2.9, y + 6.3, lean + 1.4, a);
            s.box(-1.3, y + 5.6, lean - 3.6, 1.3, y + 8, lean - 1, a);
         }
      }
   }

   private static void tub(SculptProps s, double z, double r, double h) {
      for (int i = 0; i < 12; i++) {
         double q = Math.PI * i / 6, c = Math.cos(q), w = Math.sin(q);
         s.bar(v(c * (r - 1), 0, z + w * (r - 1)), v(c * r, h, z + w * r), v(-w, 0, c), r * .56, 1, SALTD);
      }
      s.box(-r * .8, h - 2.4, z - r * .8, r * .8, h - 1.8, z + r * .8, SALT);
   }

   private static void wash(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("all", "root", v(0, 0, 0));
      person(s, 2, v(2.6, 13, 8), v(-2.6, 14.5, 8.6), false, 2.6, SALTR, SALT);
      tub(s, 10.8, 6, 9);
      s.bar(v(0, 7, 13), v(0, 16, 9), v(1, 0, 0), 6, .8, SALTD);
      s.bar(v(-3, 13.4, 9.6), v(3.4, 9, 11), v(0, 0, 1), 3, .8, SALT);
      s.at(12 / 16.0, 0, 4 / 16.0, 60, .62);
      person(s, 5, v(4, 14, 7), v(-3, 14, 7), false, 1, SALT, SALTR);
      s.at(0, 0, 0, 0, 1);
      for (int i = 0; i < 3; i++) {
         s.box(-14 + i, i * 2.2, 2, -7 - i, i * 2.2 + 2, 8, i == 1 ? SALTR : SALT);
      }
   }

   private static void lines(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("all", "root", v(0, 0, 0));
      person(s, 0, v(5, 28, 3), v(-5, 28, 3), false, 0, SALT, SALTR);
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(d * 40, 0, 4), v(d * 38, 40, 4), 2, SALTD);
      }
      for (int i = 0; i < 12; i++) {
         double x0 = -38 + i * 6.34, x1 = x0 + 6.34, y0 = 38 - 9 * (1 - Math.pow(x0 / 38, 2)), y1 = 38 - 9 * (1 - Math.pow(x1 / 38, 2));
         s.limb(v(x0, y0, 4), v(x1, y1, 4), .6, SALTD);
         if (i != 5 && i != 6 && i != 0 && i != 11) {
            // sheets, stopped in a wind that has not blown for a hundred years
            for (int k = 0; k < 3; k++) {
               double x = x0 + .8 + k * 2;
               s.bar(v(x, y0 - .4, 4), v(x, 8 + 3 * hash(i / 2, 1, 2), 4 + 2.6 * Math.sin(i * 1.4 + k * .7) + 2), v(1, 0, 0), 2.2, .5, i / 2 % 2 == 0 ? SALT : SALTR);
            }
         }
      }
   }

   private static void table(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("all", "root", v(0, 0, 0));
      int[][] seats = {{-50, 1, 0}, {-20, 1, 3}, {14, 1, 2}, {-34, -1, 4}, {32, -1, 5}, {4, -1, 1}};
      for (int[] p : seats) {
         s.at(p[0] / 16.0, 0, p[1] * .92, p[1] > 0 ? 180 : 0, 1.05);
         boolean toast = p[2] == 2;
         person(s, p[2], v(4, toast ? 27 : 17, 8), v(-3, 17, 9), true, 1.6, p[2] % 2 == 0 ? SALT : SALTR, p[2] % 2 == 0 ? SALTR : SALT);
         if (toast) {
            s.box(3, 28, 7, 5, 31, 9, CRYSTALL);
         }
      }
      s.at(0, 0, 0, 0, 1);
      // on the cloth: loaves, jugs, a cake nobody has cut
      for (int i = 0; i < 12; i++) {
         double x = -60 + i * 10.6, z = 5 * hash(i, 3, 5) - 2.5;
         if (i == 6) {
            for (int k = 0; k < 3; k++) {
               s.box(x - 5 + k * 1.4, 17 + k * 3, -5 + k * 1.4, x + 5 - k * 1.4, 20 + k * 3, 5 - k * 1.4, k == 1 ? SALTR : SALT);
            }
            s.box(x - .8, 26, -.8, x + .8, 29, .8, CRYSTALL);
         } else if (i % 3 == 0) {
            s.box(x - 1.6, 17, z - 1.6, x + 1.6, 22, z + 1.6, SALTD);
            s.box(x - 1, 22, z - 1, x + 1, 24, z + 1, SALTD);
         } else {
            s.box(x - 2.8, 17, z - 1.6, x + 2.8, 18.8, z + 1.6, i % 3 == 1 ? SALTR : SALT);
         }
      }
   }

   private static void dice(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("all", "root", v(0, 0, 0));
      person(s, 1, v(2, 13, 9), v(-3, 14, 10), true, 1.4, SALTR, SALT);
      s.box(-4, 0, -4, 4, 5.6, 3, SALTD);
      s.box(-6, 0, 11, 6, 9, 21, SALTD);
      s.box(-1, 9, 14, 0, 10, 15, SALT);
      s.box(2, 9, 17, 3, 10, 18, SALT);
      s.at(0, 0, 2, 180, 1);
      person(s, 3, v(3, 14, 9), v(-2, 11, 10), true, 1.8, SALT, SALTR);
      s.box(-4, 0, -4, 4, 5.6, 3, SALTD);
      s.at(-15 / 16.0, 0, 18 / 16.0, 80, 1);
      person(s, 2, v(3, 16, 4), v(-3, 16, 4), false, 1.6, SALT, SALTR);
   }

   private static void hoop(SculptProps s) {
      s.at(0, 0, 0, 0, .74);
      s.bone("all", "root", v(0, 0, 0));
      person(s, 5, v(5, 18, 3), v(-3, 15, 9), false, 2.4, SALT, SALTR);
      s.limb(v(-3, 15, 9), v(-1, 10, 15), .8, SALTD);
      s.ring(v(0, 8, 19), v(1, 0, .2), 8, 1.1, 1, 14, SALTR, 0);
      s.at(-10 / 16.0, 0, -9 / 16.0, 14, .62);
      person(s, 2, v(8, 24, 4), v(-7, 24, 5), false, 3, SALTR, SALT);
   }

   private static void cradle(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("all", "root", v(0, 0, 0));
      person(s, 0, v(3, 11, 9), v(-3, 16, 5), true, 2.2, SALTR, SALT);
      s.box(-4.4, 0, -4.4, 4.4, 5.6, 3, SALTD);
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 3.4, 3, 9), v(d * 4.6, 10, 9), v(0, 0, 1), 12, .8, SALTD);
         s.ring(v(0, 6, 14 + d * 5), v(0, 0, 1), 6, .9, .9, 5, SALTD, 0);
      }
      s.box(-3.4, 3, 8, 3.4, 4, 20, SALTD);
      s.box(-3, 4, 9, 3, 8, 19, SALT);
      s.box(-1.4, 7.6, 16.4, 1.4, 10, 19, SALT);
      s.box(-4, 8, 20, 4, 14, 20.8, SALTD);
   }

   private static void mender(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("all", "root", v(0, 0, 0));
      person(s, 3, v(3, 15, 8), v(-4, 18, 7), true, 1.4, SALT, SALTR);
      s.box(-4, 0, -4, 4, 5.6, 3, SALTD);
      for (int i = 0; i < 6; i++) {
         s.bar(v(-5 + i * 2, 14, 7 + i % 2), v(-7 + i * 2.8, 1.2 + i % 2, 12 + 2 * hash(i, 2, 2)), v(1, 0, 0), 2.6, .6, i % 2 == 0 ? SALTR : SALT);
      }
      s.limb(v(-4, 18, 7), v(-5.6, 21, 9), .5, CRYSTALL);
   }

   // ---------------------------------------------------------------- the unfinished

   /**
    * One of the trades, and the rock it stands in. Bones: the body as in {@link GateC2Bodies#trade}; {@code r0} to {@code r3} the rock at each
    * stage, {@code e1} to {@code e3} the lit line where the work is, {@code k1} to {@code k4} cracks.
    */
   private static void raw(SculptProps s, String trade) {
      GateC2Bodies.trade(s, trade);
      s.at(0, 0, 0, 0, 1);
      double[] high = {35, 24, 14.5, 3.4};
      for (int stage = 0; stage < 4; stage++) {
         double y = high[stage];
         s.bone("r" + stage, "root", v(0, 0, 0));
         s.box(-8, 0, -7, 8, Math.min(3, y), 7.4, RAWD);
         int n = stage == 3 ? 9 : 18;
         for (int i = 0; i < n; i++) {
            double q = i * 2.4, h = stage == 3 ? 0 : y * .72 * hash(i, 1, 4 + stage), r = stage == 3 ? 6.6 : 5.4 + 1.8 * hash(i, 2, 4);
            double top = Math.min(y + 1.6, h + 7 + 9 * hash(i, 3, 4));
            s.shard(v(Math.cos(q) * r, Math.max(0, h - 1), Math.sin(q) * r), v(Math.cos(q) * (r - 1.8), top, Math.sin(q) * (r - 1.8)), 5.2, i % 4 == 0 ? SALTD : i % 3 == 0 ? RAWD : RAW);
         }
         if (stage < 3) {
            for (int i = 0; i < 3; i++) {
               double y0 = 2 + (y - 3) * i / 3, y1 = 2 + (y - 3) * (i + 1) / 3, w = 6.8 - i * .5 + hash(stage, i, 8);
               s.box(-w, y0, -w * .86, w, y1, w * .9, i == 1 ? RAW : RAWD);
            }
         }
      }
      for (int stage = 1; stage < 4; stage++) {
         s.bone("e" + stage, "root", v(0, high[stage], 0));
         for (int i = 0; i < 14; i++) {
            double q = Math.PI * i / 7 + .2, r = stage == 3 ? 7 : 5.6 + .8 * hash(i, 7, stage), y = high[stage] - 1.4 + 1.8 * hash(i, 8, stage);
            s.bar(v(Math.cos(q) * r, y, Math.sin(q) * r), v(Math.cos(q + .4) * r, y + .8, Math.sin(q + .4) * r), v(0, 1, 0), 1, .7, GLOW);
         }
      }
      for (int k = 1; k <= 4; k++) {
         s.bone("k" + k, "root", v(0, 0, 0));
         double q = k * 1.7 + .6;
         double[] at = v(Math.cos(q) * 7.6, 1, Math.sin(q) * 7.6);
         for (int i = 0; i < 4; i++) {
            q += (hash(k, i, 6) - .5) * 1.1;
            double[] to = v(Math.cos(q) * 7.7, at[1] + 2.2 + 1.6 * hash(k, i, 7), Math.sin(q) * 7.7);
            s.limb(at, to, 1, HOT);
            at = to;
         }
      }
   }

   // ---------------------------------------------------------------- things

   /** What closes the way to him: a hedge of crystals, 10 wide and 8 high, across z. */
   private static void crystals(SculptProps s) {
      s.at(0, 0, 0, 0, 16);
      for (int i = 0; i < PIECES; i++) {
         double x = -4.6 + 9.2 * i / (PIECES - 1), l = 4.6 + 3.4 * hash(i, 1, 70), lean = (hash(i, 2, 70) - .5) * 3, z = i % 2 * .6 - .3;
         s.bone("c" + i, "root", v(x, 0, z));
         s.shard(v(x, -.6, z), v(x + lean, l, z + .4), 1.25 + .5 * hash(i, 3, 70), i % 3 == 0 ? CRYSTALL : CRYSTAL);
         s.shard(v(x + .5, -.4, z + .4), v(x + lean + 1.4, l * .5, z + 1.1), .7, CRYSTAL);
         s.shard(v(x - .4, l * .3, z), v(x - 1.6, l * .66, z - .5), .6, CRYSTALL);
      }
   }

   private static void spring(SculptProps s) {
      s.at(0, 0, 0, 0, 16);
      s.bone("bowl", "root", v(0, 0, 0));
      for (int i = 0; i < 12; i++) {
         double q = Math.PI * i / 6, c = Math.cos(q), w = Math.sin(q);
         s.bar(v(c * .9, 0, w * .9), v(c * 1.3, .86, w * 1.3), v(-w, 0, c), .72, .26, i % 3 == 0 ? SALTR : SALT);
      }
      s.bone("water", "root", v(0, .1, 0));
      for (int i = 0; i < 6; i++) {
         double x = -1 + i * .4, h = Math.sqrt(1.1 - x * x);
         s.box(x - .2, .5, -h, x + .2, .68 + .02 * (i % 2), h, i % 2 == 0 ? WATER : WATERD);
      }
      s.bone("jet", "root", v(0, .66, 0));
      s.shard(v(0, .6, 0), v(0, 1.7, 0), .3, WATER);
      for (int i = 0; i < 6; i++) {
         double q = i * 1.047, c = Math.cos(q), w = Math.sin(q);
         s.limb(v(0, 1.5, 0), v(c * .3, 1.6, w * .3), .09, WATER);
         s.limb(v(c * .3, 1.6, w * .3), v(c * .62, .7, w * .62), .08, WATER);
      }
      // salt that grows over it as it is stopped up
      s.bone("crust", "root", v(0, 0, 0));
      for (int i = 0; i < 16; i++) {
         double q = i * 2.4, r = .3 + .8 * hash(i, 1, 30);
         s.shard(v(Math.cos(q) * r, .4, Math.sin(q) * r), v(Math.cos(q) * r * .9, .9 + .6 * hash(i, 2, 30), Math.sin(q) * r * .9), .3, i % 3 == 0 ? CRYSTAL : RAW);
      }
   }

   /** A little man of wood who laughs, two spans high. */
   private static void portrait(SculptProps s) {
      s.at(0, 0, 0, 0, .42);
      s.bone("man", "root", v(0, 0, 0));
      s.box(-6, 0, -5, 6, 2, 5, WOODD);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 2 - 1.6, 2, -1.6, d * 2 + 1.6, 12, 1.8, WOODD);
         s.limb(v(d * 5, 24, 0), v(d * 7, 14, 2), 3, WOOD);
      }
      s.box(-5, 11, -3, 5, 26, 3, WOOD);
      s.box(-3, 10, 2.6, 3, 24, 4, WOODL);
      face(s, 27, 0);
   }

   /** His face as somebody saw it who was fond of him: a broad nose, and he laughs. {@code y} is the chin, {@code z} the middle of the head. */
   static void face(SculptProps s, double y, double z) {
      s.box(-4, y, z - 3.6, 4, y + 9, z + 3.4, WOODL);
      s.box(-4.6, y + 7.4, z - 4, 4.6, y + 10, z + 3.8, WOODD);
      s.box(-1.5, y + 3, z + 3, 1.5, y + 5.6, z + 5.4, WOOD);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 2.4 - .8, y + 5.4, z + 3.2, d * 2.4 + .8, y + 6.2, z + 3.8, WOODD);
         s.box(d * 2.8 - 1.2, y + 6.8, z + 3.2, d * 2.8 + 1.2, y + 7.4, z + 4.2, WOODD);
         s.bar(v(d * 2.8, y + 3, z + 3.6), v(d * .4, y + 1.4, z + 3.6), v(0, 0, 1), .7, .9, WOODD);
         s.box(d * 4.4 - .7, y + 3, z - 1, d * 4.4 + .7, y + 6, z + 1.2, WOODL);
      }
   }

   /** The ending: water down the end wall, and in the two gutters. Middle on the floor before the wall's middle. */
   private static void tears(SculptProps s) {
      s.at(0, 0, 0, 0, 16);
      for (int i = 0; i < STRIPS; i++) {
         double x = -23 + 46.0 * i / (STRIPS - 1) + hash(i, 1, 44) - .5, top = 21 + 8 * hash(i, 2, 44), z = 1.35 + .1 * (i % 3);
         s.bone("w" + i, "root", v(x, top, z));
         for (int n = 0; n < 4; n++) {
            // rivulets that wander, thin as they start and broader below
            double px = x + 1.7 * (hash(i, n, 45) - .5), py = top * (n == 0 ? 1 : .55 + .42 * hash(i, n, 46)), wide = .05 + .09 * hash(i, n, 47);
            Mat a = n == 0 ? WATER : n == 1 ? WATERD : WET;
            int parts = 5;
            for (int k = 0; k < parts; k++) {
               double nx = px + .5 * (hash(i * 5 + n, k, 48) - .5), ny = k == parts - 1 ? 0 : py - py / (parts - k) * (.7 + .6 * hash(i * 5 + n, k, 49));
               s.bar(v(px, py + .05, z + n * .02), v(nx, ny, z + n * .02), v(1, 0, 0), wide * (1 + .25 * k), .05, a);
               px = nx;
               py = ny;
            }
         }
      }
      for (int d = -1; d <= 1; d += 2) {
         s.bone("g" + (d < 0 ? "R" : "L"), "root", v(d * 13.5 - .5, 0, 2));
         for (int k = 0; k < 14; k++) {
            s.box(d * 13 - .5, .01, 2 + k * 2, d * 13 + .5, .07, 4 + k * 2, WATER);
         }
      }
   }

   /** What his chisel drives through the floor: 14 long along z, spikes that stand up one after another. */
   private static void crack(SculptProps s) {
      s.at(0, 0, 0, 0, 16);
      for (int i = 0; i < SPIKES; i++) {
         double z = .8 + i, x = (hash(i, 1, 90) - .5) * .5, l = 1.2 + .9 * hash(i, 2, 90);
         s.bone("s" + i, "root", v(x, -.2, z));
         s.shard(v(x, -.3, z), v(x + (hash(i, 3, 90) - .5) * .7, l, z + .3), .55, i % 3 == 0 ? CRYSTALL : CRYSTAL);
         for (int d = -1; d <= 1; d += 2) {
            s.shard(v(x + d * .4, -.3, z), v(x + d * (.8 + .3 * hash(i, 4, 90)), l * .6, z + .2), .4, d < 0 ? CRYSTAL : SALTR);
         }
         s.box(x - .16, .01, z - .5, x + .16, .05, z + .5, HOT);
      }
   }
}
