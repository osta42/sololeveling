package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import java.util.List;

/** What gate s7 is carved of (docs/gates/s7-burning-minute.md): the fire that stands still, what it made, and Cinderane. */
public final class GateS7Shapes {
   private static final Sculpt.Mat DEEP = mat(Sculpt.CRYSTAL, .55, .9, 0xd8481a, 0xc23a12, 0xe85a20), MID = mat(Sculpt.CRYSTAL, .8, .9, 0xff8a26, 0xf27a1c, 0xff9c38), BRIGHT = mat(Sculpt.CRYSTAL, 1, .9, 0xffc654, 0xffb840, 0xffd46e),
      CORE = mat(Sculpt.GLOW, 4, 0, 0xffeeb4), WHITE = mat(Sculpt.GLOW, 6, 0, 0xfff8e4), WARN = mat(Sculpt.GLOW, 5, 0, 0x9a5cff), WARNW = mat(Sculpt.GLOW, 6, 0, 0xe4d2ff), SPARK = mat(Sculpt.GLOW, 5, 0, 0xffb650),
      CHAR = mat(Sculpt.ROCK, 0, .1, 0x211d1e, 0x1a1718, 0x292425), COAL = mat(Sculpt.ROCK, 0, .15, 0x33292a, 0x2a2223, 0x3d3132), CRACK = mat(Sculpt.GLOW, 3, 0, 0xff6a1e), ASH = mat(Sculpt.ROCK, 0, .02, 0x9a9692, 0x8c8885, 0xa8a49f),
      ASHD = mat(Sculpt.ROCK, 0, .02, 0x6c6866, 0x605c5b, 0x787472), IRON = mat(Sculpt.METAL, 0, .7, 0x34343b, 0x2b2b31, 0x404048), IRONL = mat(Sculpt.METAL, 0, .9, 0x5c5c66, 0x505059, 0x6a6a75), BRASS = mat(Sculpt.METAL, 0, 1, 0xc08a3a, 0xaa7830, 0xd49c48),
      COPPER = mat(Sculpt.METAL, 0, 1, 0xa84a28, 0x963f20, 0xbc5932), COPPERD = mat(Sculpt.METAL, 0, .9, 0x74301c, 0x652816, 0x843a22), GOLD = mat(Sculpt.METAL, .1, 1, 0xe0983a, 0xcc8630, 0xf0aa4a), VERD = mat(Sculpt.METAL, 0, .7, 0x4e9a84, 0x438a76, 0x5cab94),
      VERDD = mat(Sculpt.METAL, 0, .6, 0x32685c, 0x2a5a50, 0x3c786a), WOOD = mat(Sculpt.PLANK, 0, .05, 0x6e4e34, 0x62452e, 0x7a583b), WOODD = mat(Sculpt.PLANK, 0, .05, 0x45301f, 0x3b291a, 0x503825), LEATHER = mat(Sculpt.CLOTH, 0, .2, 0x7a4426, 0x6c3b20, 0x884e2d),
      LEATHERD = mat(Sculpt.CLOTH, 0, .2, 0x4e2c1a, 0x432515, 0x5a3420), WATER = mat(Sculpt.CRYSTAL, .4, 1, 0x6cb4dc, 0x5aa2cc, 0x86c8ea), CLAY = mat(Sculpt.TILE, 0, .1, 0xb4623e, 0xa55736, 0xc27049), TILEB = mat(Sculpt.TILE, 0, .6, 0x3f6a94, 0x365d84, 0x4c79a4),
      TILEW = mat(Sculpt.TILE, 0, .6, 0xe2dccb, 0xd4cebd, 0xeee8d8), STONE = mat(Sculpt.BRICK, 0, .1, 0xd8d2c6, 0xcac4b8, 0xe4ded2), STONED = mat(Sculpt.BRICK, 0, .1, 0xa8a298, 0x9a948a, 0xb6b0a5), SLATE = mat(Sculpt.TILE, 0, .3, 0x3d4454, 0x343b49, 0x474f61),
      SMOKE = mat(Sculpt.ROCK, .1, 0, 0x3a2a2c, 0x382829, 0x3c2c2e), SMOKEL = mat(Sculpt.ROCK, .22, 0, 0x6a3a2a, 0x673828, 0x6d3c2c), SMOKEH = mat(Sculpt.ROCK, .3, 0, 0xa8542c, 0xa4522a, 0xac562e),
      LEAF = mat(Sculpt.CLOTH, .15, .05, 0x6ea844, 0x5f983a, 0x80ba52), LEAFL = mat(Sculpt.CLOTH, .2, .05, 0xa0cc60, 0x92c054, 0xaed66e), BARK = mat(Sculpt.PLANK, 0, .05, 0x6a5442, 0x5e4a3a, 0x765e4a),
      CLOTHR = mat(Sculpt.CLOTH, 0, .05, 0xa83244, 0x982a3b, 0xb63c4f), CLOTHB = mat(Sculpt.CLOTH, 0, .05, 0x2f6a9c, 0x285e8c, 0x3a78ac), CLOTHY = mat(Sculpt.CLOTH, 0, .05, 0xd8a83c, 0xc89a34, 0xe4b64a);
   private static final double[] X = {1, 0, 0}, Y = {0, 1, 0}, Z = {0, 0, 1};
   /** Flames on the roofs, columns of smoke. */
   public static final int FLAMES = 78, SMOKES = 9, CHUNKS = 14, CELLS = 26;

   private GateS7Shapes() {
   }

   static List<String> all() {
      return List.of("hall", "bird", "spire", "blaze", "sparks", "mark", "lane", "strip", "quill", "beam", "ashes", "brand", "sapling", "linden", "cinderane", "firedog", "flueswift", "pailman", "firehook", "inglenook", "weathercock");
   }

   static void make(String name, SculptProps s) {
      switch (name) {
         case "hall" -> hall(s);
         case "bird" -> bird(s);
         case "spire" -> spire(s);
         case "blaze" -> blaze(s);
         case "sparks" -> sparks(s);
         case "mark" -> mark(s);
         case "lane" -> lane(s);
         case "strip" -> strip(s);
         case "quill" -> quill(s);
         case "beam" -> beam(s);
         case "ashes" -> ashes(s);
         case "brand" -> brand(s);
         case "sapling" -> sapling(s);
         case "linden" -> linden(s);
         case "cinderane" -> cinderane(s);
         case "firedog" -> firedog(s);
         case "flueswift" -> flueswift(s);
         case "pailman" -> pailman(s);
         case "firehook" -> firehook(s);
         case "inglenook" -> inglenook(s);
         case "weathercock" -> weathercock(s);
         default -> throw new IllegalArgumentException("Gate s7 has no " + name);
      }
   }

   private static double[] plus(double[] a, double x, double y, double z) {
      return v(a[0] + x, a[1] + y, a[2] + z);
   }

   // ---------------------------------------------------------------- fire

   /** One tongue of fire as if blown of glass: from its foot up along a bend, thinner and brighter to the point. */
   private static void tongue(SculptProps s, double[] foot, double tall, double leanX, double leanZ, double wide, double turn, Sculpt.Mat low, Sculpt.Mat high) {
      double[] side = v(Math.cos(turn), 0, Math.sin(turn)), was = foot;
      for (int i = 1; i <= 4; i++) {
         double t = i / 4.0, curl = Math.sin(t * 4.4 + turn) * tall * .07;
         double[] now = v(foot[0] + leanX * t * t + side[0] * curl, foot[1] + tall * t, foot[2] + leanZ * t * t + side[2] * curl);
         double w = wide * (i == 1 ? .8 : i == 2 ? 1 : i == 3 ? .66 : .3);
         s.bar(mix(was, now, -.08), mix(was, now, 1.06), side, w, w * .62, i < 3 ? low : high);
         was = now;
      }
   }

   private static void flame(SculptProps s, double x, double y, double z, double tall, int seed, int many) {
      for (int k = 0; k < many; k++) {
         double a = k * 2.4 + 6.28 * hash(seed, k, 1), r = k == 0 ? 0 : tall * (.12 + .16 * hash(seed, k, 2)), h = tall * (k == 0 ? 1 : .42 + .42 * hash(seed, k, 3)), w = tall * (k == 0 ? .3 : .2);
         tongue(s, v(x + Math.cos(a) * r, y, z + Math.sin(a) * r), h, tall * .24 + Math.cos(a) * r * .5, -tall * .1 + Math.sin(a) * r * .5, w, a, k == 0 ? BRIGHT : k % 3 == 1 ? DEEP : MID, k == 0 ? CORE : k % 3 == 1 ? MID : BRIGHT);
      }
   }

   private static void puff(SculptProps s, double x, double y, double z, double r, int seed, Sculpt.Mat low, Sculpt.Mat high) {
      double a = 6.28 * hash(seed, 1, 7);
      s.bar(v(x - Math.cos(a) * r, y, z - Math.sin(a) * r), v(x + Math.cos(a) * r, y, z + Math.sin(a) * r), v(-Math.sin(a), 0, Math.cos(a)), r * 1.5, r * 1.1, high);
      s.bar(v(x - Math.sin(a) * r, y - r * .1, z + Math.cos(a) * r), v(x + Math.sin(a) * r, y - r * .1, z - Math.cos(a) * r), v(Math.cos(a), 0, Math.sin(a)), r * 1.4, r * 1.2, high);
      s.bar(v(x, y - r * .82, z), v(x, y + r * .8, z), v(Math.cos(a + .7), 0, Math.sin(a + .7)), r * 1.4, r * 1.4, low);
   }

   private static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      List<GateS7Ground.Flame> all = GateS7Ground.flames(FLAMES);
      for (int i = 0; i < all.size(); i++) {
         GateS7Ground.Flame f = all.get(i);
         s.bone("f" + i, "root", v(f.x(), f.y(), f.z()));
         flame(s, f.x(), f.y(), f.z(), f.size(), f.seed(), i < 40 ? 8 : 6);
      }
      // fire that had just leapt the street, roof to roof
      double[][] over = {{53, 1, 11}, {8, -1, 13}};
      for (int i = 0; i < over.length; i++) {
         double z = over[i][0], x = GateS7Ground.axis(z), d = over[i][1];
         s.bone("a" + i, "root", v(x - d * 10, over[i][2] - 2, z));
         for (int k = 0; k < 7; k++) {
            double o = (hash(i, k, 61) - .5) * 5, far = 11 + 8 * hash(i, k, 62), up = 2.4 + 2.2 * hash(i, k, 63), w = 1.7 - k * .12;
            double[] was = v(x - d * 10, over[i][2] - 2 + k * .3, z + o);
            for (int j = 1; j <= 6; j++) {
               double t = j / 6.0;
               double[] now = v(x - d * 10 + d * far * t, over[i][2] - 2 + k * .3 + up * Math.sin(t * 2.5) + hash(j, k, i) * .4, z + o * (1 - t * .7));
               s.bar(mix(was, now, -.08), mix(was, now, 1.08), Z, w * (1.15 - t), w * .6 * (1.15 - t), j < 3 ? DEEP : j < 5 ? MID : BRIGHT);
               was = now;
            }
         }
      }
      // smoke that had begun to climb: it leans one way, lit from beneath
      double[][] from = {{-76, 12, 14}, {50, 14, -8}, {-82, 16, -46}, {42, 16, -62}, {-52, 14, 92}, {58, 14, 58}, {-96, 12, -80}, {62, 14, 24}, {30, 14, 104}};
      for (int i = 0; i < SMOKES; i++) {
         s.bone("m" + i, "root", v(from[i][0], from[i][1], from[i][2]));
         double big = i % 3 == 0 ? 1.25 : 1;
         for (int k = 0; k < 13; k++) {
            double t = Math.pow(k / 12.0, 1.35), r = (2.2 + 9.5 * Math.pow(t, .8)) * big, x = from[i][0] + 30 * t * t * big + (hash(i, k, 64) - .5) * r * .9, foot = Math.abs(from[i][0]) > 55 ? -24 : from[i][1] - 3, y = foot + (from[i][1] + 73 * big - foot) * t, z = from[i][2] - 22 * t * t + (hash(i, k, 65) - .5) * r * .9;
            puff(s, x, y, z, r, i * 20 + k, k < 2 ? SMOKEH : k < 5 ? SMOKEL : SMOKE, k < 1 ? SMOKEH : k < 4 ? SMOKEL : SMOKE);
         }
      }
      s.bone("still", "root", v(0, 0, 0));
      // the bucket line: from the well to a house that burns, the last throw a hand from the flame
      for (int i = 0; i < 9; i++) {
         double t = i / 8.0, x = -6 + 25 * t, z = 76 - 3 * t, y = 1.1 + .35 * Math.sin(i * 2.1) + (i == 8 ? .8 : 0);
         pail(s, x, y, z, i == 8 ? 1.2 : .25 * Math.sin(i * 1.7), i < 8);
      }
      for (int i = 0; i < 16; i++) {
         double a = (hash(i, 1, 66) - .5) * 1.1, l = 1.4 + 2 * hash(i, 2, 66);
         double[] at = v(19.4, 2.2, 73), to = v(19.4 + l, 2.2 + a * 1.3 + .5, 73 + (hash(i, 3, 66) - .5) * 2.4);
         s.shard(mix(at, to, .2), to, .28, WATER);
      }
      // sparks, each where it was
      for (int i = 0; i < 420; i++) {
         double z = 100 - 160 * hash(i, 1, 67), x = (hash(i, 2, 67) - .5) * (z > 62 ? 44 : z > 44 || z < 16 && z > -10 ? 16 : z < -10 ? 48 : 100), y = GateS7Ground.level((int)z) + 1.2 + 10 * Math.pow(hash(i, 3, 67), 1.4), r = .02 + .035 * hash(i, 4, 67);
         s.box(x - r, y - r, z - r, x + r, y + r, z + r, i % 5 == 0 ? CORE : SPARK);
      }
      // cloth over the dyers' yard, blown out and gone no further
      Sculpt.Mat[] dyes = {CLOTHR, CLOTHB, CLOTHY, CLOTHB, CLOTHR, CLOTHY};
      for (int i = 0; i < 6; i++) {
         double z = 19.5 + i * 4.2, x0 = 20 + i % 2 * 12;
         s.limb(v(18, 8.3, z), v(50, 8.3, z), .1, IRON);
         for (int k = 0; k < 5; k++) {
            double x = x0 + k * 1.7;
            double[] was = v(x, 8.3, z);
            for (int j = 1; j <= 4; j++) {
               double out = 1.7 * Math.pow(j / 4.0, 1.4) * (1 + .25 * Math.sin(k + i));
               double[] now = v(x + .12 * j, 8.3 - j * .72, z - out);
               s.bar(was, mix(was, now, 1.04), X, 1.74, .1, i == 4 && j == 4 ? COAL : dyes[i]);
               was = now;
            }
            if (i == 4) {
               tongue(s, plus(was, 0, -.1, 0), 1.3, .4, -.5, .34, k, DEEP, BRIGHT);
            }
         }
      }
      for (int i = 0; i < 2; i++) {
         for (int k = 0; k < 4; k++) {
            double z = 18 + k * 7;
            s.limb(v(18 + i * 32, 2, z), v(18 + i * 32, 8.5, z), .34, WOODD);
         }
         s.limb(v(18 + i * 32, 8.3, 17), v(18 + i * 32, 8.3, 41), .26, WOODD);
      }
   }

   private static void pail(SculptProps s, double x, double y, double z, double tip, boolean full) {
      double c = Math.cos(tip), q = Math.sin(tip);
      double[] low = v(x, y, z), high = v(x + q * .55, y + c * .55, z);
      s.limb(low, high, .46, LEATHER);
      s.limb(mix(low, high, .84), mix(low, high, 1.02), .56, BRASS);
      s.limb(mix(low, high, -.02), mix(low, high, .1), .5, LEATHERD);
      if (full) {
         s.limb(mix(low, high, 1), mix(low, high, 1.06), .4, WATER);
      }
      for (int k = -1; k <= 1; k += 2) {
         s.limb(plus(high, 0, 0, k * .26), plus(high, q * .2, .34, k * .12), .05, IRONL);
      }
      s.limb(plus(high, q * .2, .34, -.14), plus(high, q * .2, .34, .14), .06, IRONL);
   }

   /** The fire over the Watch: a bird with its wings out, sixty across, that nobody took for more than fire. Its foot is at 0. */
   private static void bird(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("body", "root", v(0, 0, 0));
      for (int k = 0; k < 13; k++) {
         double a = k * 2.4, r = k == 0 ? 0 : 1.5 + 2.8 * hash(k, 1, 71);
         tongue(s, v(Math.cos(a) * r, -2, Math.sin(a) * r), 13 + 9 * hash(k, 2, 71), 0, 0, 3.8 - k * .1, a, k < 3 ? BRIGHT : k % 2 == 0 ? DEEP : MID, k < 3 ? CORE : BRIGHT);
      }
      s.bone("neck", "body", v(0, 17, 1));
      double[][] n = {{0, 15, 0}, {0, 20, 2}, {0, 24.5, 1.4}, {0, 28, 1.2}, {0, 30, 3}};
      for (int i = 1; i < n.length; i++) {
         double w = 5 - i * .75;
         s.bar(mix(n[i - 1], n[i], -.1), mix(n[i - 1], n[i], 1.1), X, w, w, i < 3 ? MID : BRIGHT);
         s.bar(mix(n[i - 1], n[i], 0), mix(n[i - 1], n[i], 1), X, w * .5, w * 1.12, CORE);
      }
      s.shard(v(0, 30.4, 3), v(0, 28.6, 9), 1.8, CORE);
      for (int i = 0; i < 7; i++) {
         tongue(s, v((i - 3) * .5, 30, 1.6 - Math.abs(i - 3) * .2), 5 + 3 * hash(i, 4, 71), (i - 3) * 1.6, -5, 1, i, MID, BRIGHT);
      }
      for (int k = -1; k <= 1; k += 2) {
         String w = k < 0 ? "R" : "L";
         double[][] arm = {{k * 2, 14, 0}, {k * 11, 22, -1}, {k * 21, 25, -1.5}, {k * 31, 21, -3}};
         for (int j = 0; j < 3; j++) {
            s.bone("w" + w + j, j == 0 ? "body" : "w" + w + (j - 1), arm[j]);
            s.bar(mix(arm[j], arm[j + 1], -.05), mix(arm[j], arm[j + 1], 1.05), Z, 3.6 - j * .9, 2.8 - j * .6, BRIGHT);
            s.bar(arm[j], arm[j + 1], Z, 1.6, 3.4 - j * .7, CORE);
            for (int i = 0; i < 6; i++) {
               double[] at = mix(arm[j], arm[j + 1], (i + .5) / 6);
               double l = 9 + j * 3.4 - i * .3 + 2 * hash(j, i, 72), out = k * (2 + j * 4 + i * .8);
               double[] mid = plus(at, out * .5, -l * .45, -.6), end = plus(at, out * 1.25, -l, -1.4);
               s.bar(at, mix(at, mid, 1.08), Z, 2.3, 1.5, i % 2 == 0 ? MID : DEEP);
               s.shard(mid, end, 2, i % 2 == 0 ? DEEP : MID);
               s.shard(plus(at, 0, .4, 0), plus(at, k * 1.6, 3.4 + 2 * hash(j, i, 73), -.4), 1.3, i % 2 == 0 ? BRIGHT : MID);
            }
         }
      }
      s.bone("tail", "body", v(0, 2, -2));
      for (int i = 0; i < 7; i++) {
         double x = (i - 3) * 1.6;
         double[] a = v(x * .4, 4, -2), b = v(x * 1.8, 0, -7), c = v(x * 3, 5, -13);
         s.bar(a, b, X, 2, .8, MID);
         s.shard(b, c, 2, i % 2 == 0 ? DEEP : BRIGHT);
      }
   }

   /** What was the top of the Watch: its middle is at the origin when it stands whole on the break, 14 wide. Between them its stones. */
   private static void spire(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("top", "root", v(0, 0, 0));
      for (int k = 0; k < 4; k++) {
         double a = Math.PI / 2 * k, c = Math.cos(a), q = Math.sin(a);
         double[] side = v(-q, 0, c);
         for (int i = -1; i <= 1; i++) {
            double[] foot = v(c * 6.4 + side[0] * i * 4.6, 0, q * 6.4 + side[2] * i * 4.6);
            s.bar(plus(foot, 0, -1.4 * hash(k, i + 1, 74), 0), plus(foot, 0, 9, 0), side, 1.8, 1.8, STONE);
         }
         for (int y = 0; y < 3; y++) {
            double[] at = v(c * 6.6, y * 4.4 + .3, q * 6.6);
            s.bar(plus(at, -side[0] * 7.2, 0, -side[2] * 7.2), plus(at, side[0] * 7.2, 0, side[2] * 7.2), Y, 1.1, 1.6, y == 1 ? STONED : STONE);
         }
         s.bar(plus(v(c * 6, 0, q * 6), -side[0] * 6, 4.6, -side[2] * 6), plus(v(c * 6, 0, q * 6), side[0] * 6, 4.6, side[2] * 6), Y, 8, .4, k % 2 == 0 ? MID : DEEP);
         for (int i = 0; i < 8; i++) {
            // the roof, course on course
            double r = 8.2 - i * 1.02, y = 9.6 + i * 1.7;
            s.bar(plus(v(c * r, y, q * r), -side[0] * r, 0, -side[2] * r), plus(v(c * r, y, q * r), side[0] * r, 0, side[2] * r), Y, 1.9, 1.1, i % 3 == 2 && k < 2 ? COAL : SLATE);
         }
         double[] cor = v((c - q) * 7.6, 9, (q + c) * 7.6);
         s.limb(cor, plus(cor, 0, 3.4, 0), 1.3, STONED);
         s.shard(plus(cor, 0, 3.2, 0), plus(cor, 0, 6.4, 0), 1.5, SLATE);
      }
      s.box(-6.2, .2, -6.2, 6.2, .9, 6.2, STONED);
      s.box(-6.4, 9, -6.4, 6.4, 9.8, 6.4, WOODD);
      s.limb(v(0, 22, 0), v(0, 28.6, 0), .5, IRON);
      s.disc(v(0, 25, 0), Y, .8, .7, 6, BRASS);
      // the watchman's horn, still at the gallery
      s.limb(v(0, 6, 6.2), v(0, 7.2, 9.6), .5, BRASS);
      s.disc(v(0, 7.4, 10), v(0, .33, 1), 1, .7, 7, BRASS);
      for (int i = 0; i < CHUNKS; i++) {
         double a = i * 2.4, r = 3 + 5 * hash(i, 1, 75), y = -2 - 7 * hash(i, 2, 75), q = .5 + .8 * hash(i, 3, 75);
         s.bone("k" + i, "root", v(Math.cos(a) * r, y, Math.sin(a) * r));
         double[] at = v(Math.cos(a) * r, y, Math.sin(a) * r), to = plus(at, (hash(i, 4, 75) - .5) * 2.6, 1.2, (hash(i, 5, 75) - .5) * 2.6);
         s.bar(at, to, v(Math.cos(a), 0, Math.sin(a)), q * 2, q * 1.5, i % 3 == 0 ? STONED : i % 5 == 0 ? COAL : STONE);
      }
   }

   private static void blaze(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("f", "root", v(0, 0, 0));
      flame(s, 0, 0, 0, 5, 91, 11);
      for (int i = 0; i < 9; i++) {
         double a = i * .7;
         s.shard(v(Math.cos(a) * .9, 0, Math.sin(a) * .9), v(Math.cos(a) * 2.1, .5 + .6 * hash(i, 1, 76), Math.sin(a) * 2.1), .6, i % 2 == 0 ? DEEP : MID);
      }
   }

   /** Where fire will be a second from now: sparks of a colour that nothing here has yet. */
   private static void sparks(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("up", "root", v(0, 0, 0));
      for (int i = 0; i < 26; i++) {
         double a = i * 2.4, r = 1.9 * Math.sqrt(hash(i, 1, 77)), y = .3 + 3.6 * hash(i, 2, 77), q = .03 + .045 * hash(i, 3, 77);
         s.box(Math.cos(a) * r - q, y - q, Math.sin(a) * r - q, Math.cos(a) * r + q, y + q, Math.sin(a) * r + q, i % 3 == 0 ? WARNW : WARN);
      }
      s.bone("rim", "root", v(0, 0, 0));
      s.ring(v(0, .05, 0), Y, 2, .12, .04, 20, WARN, .3);
   }

   private static void mark(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("rim", "root", v(0, 0, 0));
      s.ring(v(0, .03, 0), Y, .98, .05, .05, 30, WARN, 0);
      s.bone("in", "root", v(0, 0, 0));
      s.ring(v(0, .03, 0), Y, .95, .045, .04, 26, WARNW, 0);
      s.bone("ticks", "root", v(0, 0, 0));
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10;
         s.shard(v(Math.cos(a) * .92, .03, Math.sin(a) * .92), v(Math.cos(a) * .72, .03, Math.sin(a) * .72), .07, WARN);
      }
   }

   /** One block wide and long; the art stretches it. */
   private static void lane(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("sides", "root", v(0, 0, 0));
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * .5 - .03, 0, 0, k * .5 + .03, .06, 1, WARN);
      }
      s.box(-.5, 0, .985, .5, .06, 1, WARN);
      for (int i = 0; i < 5; i++) {
         s.bone("c" + i, "root", v(0, 0, 0));
         for (int k = -1; k <= 1; k += 2) {
            s.bar(v(k * .42, .03, 0), v(0, .03, .12), Y, .05, .05, WARNW);
         }
      }
   }

   /** A strip five wide along z, a cell for every two blocks: sparks first, then the fire of a whole second. */
   private static void strip(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < CELLS; i++) {
         double z = (i - CELLS / 2 + .5) * 2;
         s.bone("s" + i, "root", v(0, 0, z));
         for (int k = -1; k <= 1; k += 2) {
            s.box(k * 2.5 - .07, 0, z - .8, k * 2.5 + .07, .08, z + .8, WARN);
         }
         for (int k = 0; k < 6; k++) {
            double x = (hash(i, k, 78) - .5) * 4.6, y = .25 + 2 * hash(i, k, 79), q = .05 + .05 * hash(i, k, 80);
            s.box(x - q, y - q, z - q + k * .25 - .7, x + q, y + q, z + q + k * .25 - .7, k % 3 == 0 ? WARNW : WARN);
         }
         s.bone("f" + i, "root", v(0, 0, z));
         for (int k = 0; k < 3; k++) {
            double x = (k - 1) * 1.6 + (hash(i, k, 81) - .5) * .8;
            tongue(s, v(x, 0, z + (hash(i, k, 82) - .5)), 3 + 2.4 * hash(i, k, 83), .5, .3, 1.5, i + k * 2, k == 1 ? BRIGHT : i % 2 == 0 ? DEEP : MID, k == 1 ? CORE : BRIGHT);
         }
      }
   }

   private static void feather(SculptProps s, double[] a, double[] b, double[] side, double w, Sculpt.Mat quill, Sculpt.Mat blade, Sculpt.Mat tip) {
      double[] m = mix(a, b, .62);
      s.bar(a, mix(a, m, 1.04), side, w, .16, blade);
      s.bar(m, mix(m, b, .62), side, w * .84, .14, tip);
      s.shard(mix(m, b, .55), mix(m, b, 1.1), w * .7, tip);
      s.bar(a, mix(a, b, .8), side, w * .14, .26, quill);
   }

   /** One of his feathers, standing in the ground by its quill. */
   private static void quill(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("f", "root", v(0, 0, 0));
      feather(s, v(0, -.2, 0), v(.5, 3.6, -.5), X, .8, GOLD, COPPER, MID);
      s.bone("glow", "f", v(0, 0, 0));
      s.ring(v(0, .06, 0), Y, .8, .1, .05, 14, WARN, .2);
   }

   /** What a Firehook pulls down on someone: a burning beam with a piece of roof on it. */
   private static void beam(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("b", "root", v(0, .4, 0));
      s.bar(v(-2.3, .5, 0), v(2.3, .6, 0), Z, .7, .7, CHAR);
      s.bar(v(-.4, .5, -1.7), v(.3, .4, 1.8), X, .6, .5, COAL);
      s.bar(v(.2, .8, -.9), v(1.6, .9, .8), v(1, 0, 1), 1.2, .16, SLATE);
      s.bar(v(-1.6, .9, .7), v(-.4, .9, -.6), v(1, 0, -1), 1.1, .16, SLATE);
      for (int i = 0; i < 6; i++) {
         tongue(s, v(-2 + i * .8, .7, (i % 2 - .5) * .4), .9 + .7 * hash(i, 1, 98), .1, -.3, .42, i, i % 2 == 0 ? DEEP : MID, BRIGHT);
         s.box(-2 + i * .75, .3, .34, -1.6 + i * .75, .6, .4, CRACK);
      }
   }

   private static void ashes(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("heap", "root", v(0, 0, 0));
      for (int i = 0; i < 26; i++) {
         double a = i * 2.4, t = i / 26.0, r = 3.2 * Math.sqrt(t), h = 2.2 * (1 - t) + .3;
         s.bar(v(Math.cos(a) * r, -.2, Math.sin(a) * r), v(Math.cos(a) * r * .8, h, Math.sin(a) * r * .8), v(Math.cos(a + 1), 0, Math.sin(a + 1)), 1.9, 1.5, i % 3 == 0 ? ASHD : ASH);
      }
      s.bone("glow", "root", v(0, 0, 0));
      for (int i = 0; i < 12; i++) {
         double a = i * 2.1, r = .5 + 2 * hash(i, 1, 84);
         s.shard(v(Math.cos(a) * r, 1.9 - r * .62, Math.sin(a) * r), v(Math.cos(a) * r * 1.4, 2.5 - r * .62, Math.sin(a) * r * 1.4), .24, CRACK);
      }
      orb(s, v(0, 2, 0), .6, WHITE, BRIGHT);
   }

   /** Something round that glows, with a darker band. */
   private static void orb(SculptProps s, double[] at, double r, Sculpt.Mat in, Sculpt.Mat band) {
      s.disc(at, Y, r * .62, r * 1.9, 8, in);
      s.disc(at, Y, r * .88, r * 1.3, 8, in);
      s.disc(at, Y, r, r * .6, 8, band);
   }

   /** The spark he hangs over one hunter. */
   private static void brand(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("orb", "root", v(0, 3, 0));
      orb(s, v(0, 3, 0), .22, WARNW, WARNW);
      for (int i = 0; i < 6; i++) {
         double a = i * Math.PI / 3;
         s.shard(v(Math.cos(a) * .24, 3, Math.sin(a) * .24), v(Math.cos(a) * .7, 3 + (i % 2 - .5) * .5, Math.sin(a) * .7), .14, WARN);
      }
   }

   // ---------------------------------------------------------------- what is green

   private static void sapling(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("pot", "root", v(0, 0, 0));
      s.box(-.7, 0, -.35, .7, .12, .35, WOODD);
      s.box(-.62, .12, -.3, .62, .62, .3, CLAY);
      s.box(-.68, .56, -.35, .68, .72, .35, CLAY);
      s.box(-.55, .7, -.24, .55, .76, .24, COAL);
      s.bone("tree", "root", v(0, .7, 0));
      s.limb(v(0, .7, 0), v(.05, 1.35, 0), .09, BARK);
      s.limb(v(.05, 1.3, 0), v(-.02, 1.85, .03), .06, BARK);
      for (int i = 0; i < 9; i++) {
         double a = i * 2.4, y = 1.1 + i * .09;
         double[] at = v(.03, y, 0), to = v(Math.cos(a) * .42, y + .2, Math.sin(a) * .42);
         s.bar(at, to, v(-Math.sin(a), 0, Math.cos(a)), .2, .04, i % 2 == 0 ? LEAF : LEAFL);
      }
      s.bone("spark", "root", v(.1, 2.2, 0));
      s.box(.02, 2.12, -.08, .18, 2.28, .08, CORE);
      for (int i = 0; i < 5; i++) {
         double a = i * 1.26;
         s.shard(v(.1 + Math.cos(a) * .1, 2.2, Math.sin(a) * .1), v(.1 + Math.cos(a) * .3, 2.2 + (i % 2) * .14, Math.sin(a) * .3), .07, SPARK);
      }
   }

   /** The lime tree of the square; in a hold it is what the hunters stand round. */
   private static void linden(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("trunk", "root", v(0, 0, 0));
      s.ring(v(0, .35, 0), Y, 1.8, .4, .7, 16, STONE, 0);
      s.disc(v(0, .4, 0), Y, 1.6, .3, 8, COAL);
      s.limb(v(0, .3, 0), v(.15, 2.6, 0), .62, BARK);
      double[][] b = {{1.6, 4.4, .6}, {-1.4, 4.6, -.7}, {.3, 5.4, -1.4}, {-.3, 5.2, 1.5}, {.2, 6.1, 0}};
      for (double[] e : b) {
         s.limb(v(.15, 2.5, 0), e, .28, BARK);
      }
      s.bone("crown", "trunk", v(0, 3, 0));
      for (int i = 0; i < 170; i++) {
         // small leaves in five round clumps, each leaf lying the way the clump is round there
         double[] at = b[i % 5];
         double a = i * 2.4, up = 1 - 2 * ((i / 5 + .5) / 34), r = Math.sqrt(1 - up * up), q = 1.15 + .3 * hash(i, 1, 85), l = .3 + .16 * hash(i, 2, 85);
         double[] p = plus(at, Math.cos(a) * r * q, up * q * .85 + .3, Math.sin(a) * r * q), way = v(-Math.sin(a), 0, Math.cos(a)), down = v(Math.cos(a) * (.3 + Math.max(0, up)), -r, Math.sin(a) * (.3 + Math.max(0, up)));
         s.bar(plus(p, -down[0] * l, -down[1] * l, -down[2] * l), plus(p, down[0] * l, down[1] * l, down[2] * l), way, .62, .16, up > .35 || i % 4 == 0 ? LEAFL : LEAF);
      }
   }

   // ---------------------------------------------------------------- Cinderane

   /** Bones that take turns: "a" and "b" his feathers, "l" the flames that grow where they were. */
   private static void cinderane(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("body", "root", v(0, 4.9, 0));
      double[] rump = v(0, 4.3, -2), chest = v(0, 6.1, 1.5);
      // what is under the feathers: a spine, ribs, and the coal he lights again from
      s.bar(rump, plus(chest, 0, .5, 0), X, .7, .7, COAL);
      for (int i = 0; i < 5; i++) {
         double[] at = mix(rump, chest, .2 + i * .19);
         for (int k = -1; k <= 1; k += 2) {
            double w = .9 + .28 * Math.sin(i * .8);
            s.limb(plus(at, 0, .35, 0), plus(at, k * w * 1.25, -.2, .1), .3, CHAR);
            s.limb(plus(at, k * w * 1.25, -.2, .1), plus(at, k * w * .7, -1.3, .5), .28, COAL);
         }
      }
      s.bone("heart", "body", v(0, 4.9, .3));
      orb(s, v(0, 4.85, .3), .62, WHITE, CORE);
      for (int i = 0; i < 8; i++) {
         double a = i * Math.PI / 4;
         s.shard(v(Math.cos(a) * .4, 4.9 + Math.sin(a) * .4, .3), v(Math.cos(a) * 1.05, 4.9 + Math.sin(a) * 1.05, .3), .36, BRIGHT);
      }
      s.bone("hull", "body", v(0, 4.9, 0));
      for (int i = 0; i < 6; i++) {
         double[] at = mix(rump, chest, i / 5.0);
         double w = 2.25 + .95 * Math.sin((i + .8) * .55);
         for (int k = -2; k <= 2; k++) {
            double a = k * .62;
            double[] p = plus(at, Math.sin(a) * w, .1 - Math.cos(a) * w * .78, .2), q = plus(at, Math.sin(a) * w * 1.04, -.2 - Math.cos(a) * w * .9, -1.25);
            s.bar(p, q, v(Math.cos(a), Math.sin(a), 0), 1.5, .28, (i + k & 1) == 0 ? COPPER : COPPERD);
            s.bar(mix(p, q, .72), mix(p, q, 1.1), v(Math.cos(a), Math.sin(a), 0), .8, .2, i > 3 ? GOLD : MID);
         }
      }
      s.bone("mantle", "body", v(0, 4.9, 0));
      for (int i = 0; i < 6; i++) {
         double[] at = mix(rump, chest, i / 5.0);
         for (int k = -1; k <= 1; k++) {
            double[] p = plus(at, k * 1.35, 1.05 - Math.abs(k) * .35, .6), q = plus(at, k * 1.55, .9 - Math.abs(k) * .4, -1);
            s.bar(p, q, X, 1.6, .3, (i + k & 1) == 0 ? COPPER : COPPERD);
            s.shard(mix(p, q, .8), plus(q, k * .1, .14, -.6), .8, GOLD);
         }
      }
      // fire where the mantle was
      s.bone("back", "body", v(0, 5.4, 0));
      for (int i = 0; i < 9; i++) {
         double[] at = mix(rump, chest, i / 8.0);
         tongue(s, plus(at, (i % 3 - 1) * .6, .3, 0), 1.6 + 1.2 * hash(i, 1, 86), 0, -1.6, .8, i, i % 2 == 0 ? MID : BRIGHT, CORE);
      }
      legs(s);
      neck(s);
      for (int k = -1; k <= 1; k += 2) {
         wing(s, k);
      }
      tail(s);
   }

   private static void legs(SculptProps s) {
      for (int k = -1; k <= 1; k += 2) {
         String w = k < 0 ? "R" : "L";
         double x = k * 1.15;
         s.bone("leg" + w, "body", v(x, 4.7, -.2));
         s.limb(v(x, 4.8, -.2), v(x * 1.12, 2.7, -.9), .95, COAL);
         for (int i = 0; i < 6; i++) {
            double t = i / 6.0;
            double[] at = v(x * (1 + .1 * t), 4.6 - 1.5 * t, -.2 - .55 * t);
            s.bar(plus(at, 0, .2, .55 - t * .2), plus(at, k * .1, -.75, .3 - t * .2), X, 1.35 - t * .5, .2, i % 2 == 0 ? COPPER : COPPERD);
            s.bar(plus(at, k * .55, .2, 0), plus(at, k * (.6 - t * .1), -.75, -.1), Z, 1.2 - t * .5, .2, i % 2 == 0 ? COPPERD : COPPER);
         }
         s.bone("shin" + w, "leg" + w, v(x * 1.12, 2.7, -.9));
         s.limb(v(x * 1.12, 2.8, -.9), v(x * 1.12, .45, .1), .42, GOLD);
         for (int i = 0; i < 5; i++) {
            double[] at = mix(v(x * 1.12, 2.6, -.8), v(x * 1.12, .5, .1), i / 5.0);
            s.bar(plus(at, 0, .2, .24), plus(at, 0, -.2, .36), X, .5, .14, BRASS);
         }
         s.bone("foot" + w, "shin" + w, v(x * 1.12, .4, .1));
         for (int f = -1; f <= 1; f++) {
            double[] a = v(x * 1.12, .38, .1), b = v(x * 1.12 + f * .75, .34, 1.35 - Math.abs(f) * .25), c = plus(b, f * .22, -.32, .6);
            s.limb(a, b, .36, GOLD);
            s.limb(mix(a, b, .5), mix(a, b, .64), .46, BRASS);
            s.shard(b, c, .34, CHAR);
         }
         s.limb(v(x * 1.12, .38, .1), v(x * 1.12, .32, -.7), .32, GOLD);
         s.shard(v(x * 1.12, .32, -.7), v(x * 1.12, .04, -1.2), .3, CHAR);
      }
   }

   private static void neck(SculptProps s) {
      double[][] n = {{0, 6.2, 1.4}, {0, 7.6, 2.3}, {0, 9, 2.1}, {0, 10.2, 1.7}};
      for (int i = 0; i < 3; i++) {
         s.bone("n" + i, i == 0 ? "body" : "n" + (i - 1), n[i]);
         double w = 1.9 - i * .42;
         s.limb(n[i], n[i + 1], .55, COAL);
         s.bone("m" + i, "n" + i, n[i]);
         for (int k = 0; k < 8; k++) {
            double a = Math.PI * 2 * k / 8 + i * .4;
            double[] top = plus(mix(n[i], n[i + 1], 1.12), Math.cos(a) * w * .3, 0, Math.sin(a) * w * .3), low = plus(mix(n[i], n[i + 1], -.12), Math.cos(a) * w * .62, -.1, Math.sin(a) * w * .62);
            s.bar(top, low, v(-Math.sin(a), 0, Math.cos(a)), w * .56, .2, (k + i & 1) == 0 ? COPPER : COPPERD);
            s.shard(mix(top, low, .85), plus(mix(top, low, 1.2), Math.cos(a) * .2, 0, Math.sin(a) * .2), w * .42, GOLD);
         }
         s.bone("g" + i, "n" + i, n[i]);
         for (int k = 0; k < 5; k++) {
            double a = Math.PI * 2 * k / 5 + i;
            tongue(s, plus(mix(n[i], n[i + 1], .3), Math.cos(a) * w * .3, 0, Math.sin(a) * w * .3), 1.7, Math.cos(a) * .3, -.9, .6, a, MID, CORE);
         }
      }
      s.bone("head", "n2", n[3]);
      double[] h = v(0, 10.7, 2);
      s.bar(plus(h, 0, -.1, -.8), plus(h, 0, 0, .95), X, 1.35, 1.25, COPPER);
      s.bar(plus(h, 0, .42, -.7), plus(h, 0, .3, 1.15), X, 1, .5, GOLD);
      s.bar(plus(h, 0, -.1, .8), plus(h, 0, -.2, 1.9), X, .82, .78, CHAR);
      s.bar(plus(h, 0, -.12, 1.8), plus(h, 0, -.5, 2.6), X, .6, .56, CHAR);
      s.shard(plus(h, 0, -.35, 2.45), plus(h, 0, -1.25, 2.7), .5, CHAR);
      for (int k = -1; k <= 1; k += 2) {
         s.bar(plus(h, k * .64, .16, .15), plus(h, k * .56, .1, .72), Y, .3, .16, WHITE);
         s.bar(plus(h, k * .68, .4, -.1), plus(h, k * .52, .24, 1), Y, .2, .28, CHAR);
         s.bar(plus(h, k * .6, -.3, -.5), plus(h, k * .75, -.6, -1.2), Y, .5, .14, COPPERD);
      }
      s.bone("jaw", "head", plus(h, 0, -.5, .3));
      s.bar(plus(h, 0, -.62, .2), plus(h, 0, -.66, 1.9), X, .62, .26, CHAR);
      s.bar(plus(h, 0, -.5, .5), plus(h, 0, -.5, 1.6), X, .4, .14, CRACK);
      s.bone("crest", "head", plus(h, 0, .4, -.3));
      for (int i = 0; i < 7; i++) {
         double x = (i - 3) * .24, l = 2.6 - Math.abs(i - 3) * .35;
         double[] a = plus(h, x, .45, -.2 - Math.abs(i - 3) * .12), b = plus(a, x * 1.6, l * .8, -l * .72);
         s.bar(a, mix(a, b, .6), X, .28, .16, GOLD);
         s.shard(mix(a, b, .5), b, .42, i % 2 == 0 ? BRIGHT : MID);
      }
   }

   private static void wing(SculptProps s, int k) {
      String w = k < 0 ? "R" : "L";
      double[][] arm = {{k * 1.4, 6.3, .5}, {k * 4.4, 8.1, -.4}, {k * 8, 9.2, .1}, {k * 11, 8.4, -.3}};
      for (int j = 0; j < 3; j++) {
         String up = j == 0 ? "body" : "w" + w + (j - 1);
         s.bone("w" + w + j, up, arm[j]);
         s.limb(arm[j], arm[j + 1], .62 - j * .12, COAL);
         s.limb(mix(arm[j], arm[j + 1], .1), mix(arm[j], arm[j + 1], .9), .3, CRACK);
         int many = j == 2 ? 8 : 6;
         for (int g = 0; g < 3; g++) {
            // a and b: his feathers, every other one; l: fire
            s.bone("abl".charAt(g) + w + j, "w" + w + j, arm[j]);
            for (int i = 0; i < many; i++) {
               if (g < 2 && i % 2 != g) {
                  continue;
               }
               double t = (i + .3) / many, fan = j == 2 ? t * 1.25 : 0, l = j == 0 ? 3.3 + t * .7 : j == 1 ? 4 + t * .8 : 4.9 - t * .9;
               double[] at = mix(arm[j], arm[j + 1], t), to = plus(at, k * (Math.sin(fan) * l + .5 + j * .3), -Math.cos(fan) * l, -1.1 + .1 * i);
               if (g < 2) {
                  feather(s, plus(at, 0, .1, -.12), to, v(Math.cos(fan), k * Math.sin(fan), 0), .86, GOLD, i % 2 == 0 ? COPPER : COPPERD, i % 3 == 0 ? BRIGHT : MID);
               } else {
                  double[] m = plus(mix(at, to, .5), k * .3, 0, -.5);
                  s.bar(at, mix(at, m, 1.06), v(Math.cos(fan), k * Math.sin(fan), 0), .8, .4, i % 2 == 0 ? BRIGHT : MID);
                  s.shard(m, plus(to, k * .4, 0, -.7), .78, i % 2 == 0 ? CORE : BRIGHT);
               }
            }
         }
         s.bone("c" + w + j, "w" + w + j, arm[j]);
         for (int i = 0; i < 5; i++) {
            double[] at = mix(arm[j], arm[j + 1], (i + .5) / 5);
            s.bar(plus(at, 0, .42, .2), plus(at, k * .25, -1.35 + j * .2, .02), X, .95 - j * .12, .26, i % 2 == 0 ? COPPERD : COPPER);
            s.bar(plus(at, 0, .5, .3), plus(at, k * .1, -.35, .24), X, .8 - j * .1, .2, GOLD);
         }
         if (j == 2) {
            s.shard(arm[3], plus(arm[3], k * 1.4, .7, .1), .5, CHAR);
         }
      }
   }

   private static void tail(SculptProps s) {
      s.bone("t", "body", v(0, 4.4, -1.8));
      s.limb(v(0, 4.6, -1.5), v(0, 4.1, -3.2), 1.3, COPPERD);
      for (int i = 0; i < 7; i++) {
         double o = i - 3, x = o * .28, l = 7.4 - Math.abs(o) * .7;
         double[] a = v(x, 4.3, -2.8), b = v(x + o * .75, 3.6 + .12 * Math.abs(o), -2.8 - l * .55), c = v(x + o * 1.5, 1.7 + .3 * Math.abs(o), -2.8 - l);
         s.bone("q" + i, "t", a);
         s.bar(a, mix(a, b, 1.03), X, .55, .16, i % 2 == 0 ? COPPER : COPPERD);
         s.bar(a, b, X, .12, .3, GOLD);
         s.bone("p" + i, "q" + i, b);
         s.bar(b, c, X, .7, .14, i % 2 == 0 ? MID : DEEP);
         s.bar(b, c, X, .12, .28, GOLD);
         // the eye at the end: a pane of three colours
         double[] d = plus(c, o * .1, -.1, -.4);
         s.disc(d, v(0, 1, .28), .85, .1, 6, DEEP);
         s.disc(plus(d, 0, .06, 0), v(0, 1, .28), .56, .12, 5, BRIGHT);
         s.disc(plus(d, 0, .12, 0), v(0, 1, .28), .26, .14, 4, WHITE);
      }
   }

   // ---------------------------------------------------------------- what the fire made

   private static void firedog(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("body", "root", v(0, 9, 0));
      // the bar logs lie on, and the log
      s.bar(v(0, 9, -11), v(0, 9.6, 8), X, 3.4, 3, IRON);
      s.bar(v(0, 9.4, -9), v(0, 9.8, 6), X, 5, 1.2, IRONL);
      s.bar(v(.4, 12.6, -10), v(-.3, 13, 5.4), X, 4.8, 4.6, CHAR);
      s.bar(v(.4, 12.6, -9), v(-.3, 13, 4.6), v(1, 1, 0), 4.7, 4.7, COAL);
      for (int i = 0; i < 6; i++) {
         s.box(-2.7, 11.6 + i % 3, -8.4 + i * 2.2, 2.7, 12.3 + i % 3, -7.6 + i * 2.2, CRACK);
      }
      s.bone("flame", "body", v(0, 14, -2));
      for (int i = 0; i < 9; i++) {
         tongue(s, v((i % 3 - 1) * 1.5, 14, -8.6 + i * 1.6), 5.4 + 4.4 * hash(i, 1, 87), 0, -5, 2.5, i, i % 2 == 0 ? DEEP : MID, BRIGHT);
      }
      s.bone("head", "body", v(0, 11, 8));
      // a post of wrought iron, and a hound's head on it
      s.limb(v(0, 8, 8), v(0, 15, 9), 3.2, IRON);
      s.limb(v(0, 11, 8.4), v(0, 12.2, 8.6), 4.6, BRASS);
      s.bar(v(0, 17, 7.4), v(0, 17, 12.6), X, 5.4, 5, IRON);
      s.bar(v(0, 16.4, 12), v(0, 15.6, 18), X, 3.4, 2.6, IRON);
      s.bar(v(0, 18.4, 9), v(0, 16.9, 17.4), X, 2, 1, IRONL);
      s.bar(v(-1.6, 16.1, 17.8), v(1.6, 16.1, 17.8), Y, 1.6, 1.4, BRASS);
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(k * 2.4, 19, 8.4), v(k * 3.5, 23.6, 6), Z, 2.4, .9, IRON);
         s.box(k * 2.75 - .3, 17, 10.6, k * 2.75 + .3, 18.1, 12.2, CORE);
         s.shard(v(k * 1.3, 14.9, 17), v(k * 1.3, 13.2, 17.2), .7, IRONL);
      }
      s.bone("jaw", "head", v(0, 14.6, 11.4));
      s.bar(v(0, 14.1, 11.4), v(0, 13.6, 17), X, 2.8, 1.1, IRON);
      s.bar(v(0, 14.7, 11.6), v(0, 14.3, 15.4), X, 1.9, .6, CRACK);
      for (int i = 0; i < 4; i++) {
         int k = i % 2 * 2 - 1;
         double z = i < 2 ? 6.4 : -8.6, d = i < 2 ? 1 : -1;
         s.bone("leg" + i, "body", v(k * 1.8, 8.8, z));
         s.limb(v(k * 1.6, 9, z), v(k * 5.2, 6, z + d), 2, IRON);
         s.limb(v(k * 5.2, 6.4, z + d), v(k * 4.8, 2, z + d * .4), 1.7, IRON);
         s.bar(v(k * 4.8, 1, z - 1.2), v(k * 5.2, .7, z + 3), X, 2.8, 1.5, IRONL);
         s.disc(v(k * 5.3, 6.2, z + d), v(k, 0, 0), 1.4, .9, 5, BRASS);
      }
      s.bone("tail", "body", v(0, 10, -11));
      double[] was = v(0, 9.6, -10.6);
      for (int i = 1; i <= 7; i++) {
         double a = i * .75;
         double[] now = v(0, 13 + 3.4 * Math.sin(a - 1.4), -14.4 + 3 * Math.cos(a + 1.7));
         s.limb(was, now, 1.5 - i * .1, IRON);
         was = now;
      }
   }

   private static void flueswift(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("body", "root", v(0, 8, 0));
      s.bar(v(0, 8.6, 5), v(0, 7.6, -7), X, 5, 4.4, CHAR);
      s.bar(v(0, 8.3, 4), v(0, 7.8, -5), v(1, 1, 0), 4.6, 4.6, COAL);
      s.bar(v(0, 6.6, 6), v(0, 6, 0), X, 2.8, 1, CRACK);
      // the rim of the pot it was asleep in
      s.ring(v(0, 8.1, 1.4), v(0, .1, 1), 4, 1.5, 3, 10, CLAY, 0);
      s.ring(v(0, 8.1, 3.1), v(0, .1, 1), 4.5, 1, 1.2, 10, CLAY, 0);
      s.bone("head", "body", v(0, 9, 5));
      s.bar(v(0, 9.6, 4.6), v(0, 9.4, 9.2), X, 4, 3.6, CHAR);
      s.shard(v(0, 9, 8.8), v(0, 8.4, 11.6), 1.8, BRASS);
      s.box(-2.3, 9.8, 6.8, -1.7, 10.7, 8, CORE);
      s.box(1.7, 9.8, 6.8, 2.3, 10.7, 8, CORE);
      for (int k = -1; k <= 1; k += 2) {
         String w = k < 0 ? "R" : "L";
         s.bone("wing" + w, "body", v(k * 2.2, 9, 2));
         s.bar(v(k * 2, 9, 2), v(k * 9, 9.6, 3.4), Z, 3.6, 1, CHAR);
         for (int i = 0; i < 5; i++) {
            s.bar(v(k * (3 + i * 1.5), 9.1, 1.4), v(k * (4.4 + i * 1.8), 8.9, -4 - i * .8), X, 1.7, .5, i % 2 == 0 ? COAL : CHAR);
         }
         s.bone("tip" + w, "wing" + w, v(k * 9, 9.6, 3.4));
         for (int i = 0; i < 6; i++) {
            double[] a = v(k * (9 + i * .4), 9.5, 3.2), b = v(k * (12 + i * 2), 9.4, -6.4 + i * 1.1);
            s.bar(a, mix(a, b, .8), v(.6, 0, .8), 1.7, .5, i % 2 == 0 ? CHAR : COAL);
            s.shard(mix(a, b, .75), b, 1.3, MID);
         }
      }
      s.bone("tail", "body", v(0, 7.8, -6));
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(k * .8, 7.8, -6), v(k * 3, 7.4, -13), X, 1.8, .5, CHAR);
         s.shard(v(k * 2.8, 7.4, -12.4), v(k * 5.4, 7.4, -18), 1.5, DEEP);
      }
   }

   private static void bucket(SculptProps s, double x, double y, double z, double r, double tall, boolean water) {
      s.disc(v(x, y + tall / 2, z), Y, r, tall, 6, LEATHER);
      s.disc(v(x, y + tall * .92, z), Y, r * 1.12, tall * .14, 6, BRASS);
      s.disc(v(x, y + tall * .1, z), Y, r * 1.05, tall * .12, 6, LEATHERD);
      if (water) {
         s.disc(v(x, y + tall, z), Y, r * .86, .6, 6, WATER);
      }
   }

   private static void pailman(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      for (int k = -1; k <= 1; k += 2) {
         String w = k < 0 ? "R" : "L";
         s.bone("leg" + w, "root", v(k * 2.8, 12, 0));
         s.limb(v(k * 2.6, 12.6, 0), v(k * 3, 6, .6), 2.1, WOOD);
         s.limb(v(k * 3, 6.4, .6), v(k * 3, .9, 0), 1.8, WOODD);
         s.box(k * 3 - 2, 0, -1.8, k * 3 + 2, 1.6, 3.8, LEATHERD);
         s.ring(v(k * 3, 6.3, .6), Y, 1.8, .6, .9, 7, IRONL, 0);
      }
      s.bone("body", "root", v(0, 12, 0));
      bucket(s, 0, 11.4, 0, 5, 6.4, false);
      bucket(s, 0, 16.8, 0, 5.6, 6.4, false);
      s.limb(v(0, 23, 0), v(0, 25.6, 0), 2.2, WOODD);
      for (int i = 0; i < 4; i++) {
         s.box(-5.9, 12.6 + i * 2.6, 3.9 + (i > 1 ? .6 : 0), -4.4 + i * .8, 13.1 + i * 2.6, 5 + (i > 1 ? .6 : 0), BRASS);
      }
      // the yoke
      s.bar(v(-13.6, 24.2, -1.4), v(13.6, 24.2, -1.4), Y, 1.9, 2.6, WOOD);
      s.bar(v(-4, 25, -1.4), v(4, 25, -1.4), Y, 1.8, 3.6, WOODD);
      s.bone("head", "body", v(0, 25.4, 0));
      // a fireman's cap, and nobody's face: only what he carried
      s.disc(v(0, 27.8, .4), Y, 3.3, 4, 6, LEATHERD);
      s.bar(v(-2.3, 27.8, 3.3), v(2.3, 27.8, 3.3), Y, 1.4, 1, WATER);
      s.disc(v(0, 30.4, 0), Y, 5.2, 1, 7, LEATHER);
      s.disc(v(0, 32, 0), Y, 3.6, 3, 6, LEATHER);
      s.bar(v(0, 32.8, 3.6), v(0, 30.6, 5.6), X, 3.4, .8, BRASS);
      s.bar(v(0, 34, 3), v(0, 33.4, -4.6), X, 1, 2, BRASS);
      s.bar(v(0, 30.3, -4), v(0, 27.4, -8), X, 6, .9, LEATHER);
      for (int k = -1; k <= 1; k += 2) {
         String w = k < 0 ? "R" : "L";
         s.bone("pail" + w, "body", v(k * 12.6, 24, -1.4));
         for (int i = -1; i <= 1; i += 2) {
            s.limb(v(k * 12.6, 24, -1.4), v(k * 12.6, 15.6, -1.4 + i * 3), .6, IRONL);
         }
         bucket(s, k * 12.6, 9, -1.4, 3.5, 6.6, true);
         s.bone("arm" + w, "body", v(k * 6, 21.4, .6));
         s.limb(v(k * 5.6, 21.6, .4), v(k * 8, 16.4, 1.4), 2, WOOD);
         s.disc(v(k * 6, 21.6, .4), v(k, 0, 0), 2.3, 2, 6, LEATHERD);
         s.bone("fore" + w, "arm" + w, v(k * 8, 16.4, 1.4));
         s.limb(v(k * 8, 16.8, 1.2), v(k * 7, 12.4, 5.4), 1.7, WOODD);
         s.box(k * 7 - 1.4, 11, 4.6, k * 7 + 1.4, 13, 7.4, LEATHER);
      }
      s.bone("throw", "foreR", v(-7, 12, 7));
      bucket(s, -7, 9.6, 9, 2.9, 5, true);
   }

   private static void firehook(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("body", "root", v(0, 17, 0));
      // a roof's crossbeam and its king post, burnt through at both ends
      s.bar(v(0, 15, 0), v(0, 38, -1), X, 5, 5, COAL);
      s.bar(v(0, 16, .4), v(0, 37, -.4), v(1, 0, 1), 4.6, 4.6, CHAR);
      s.bar(v(-11, 34, 0), v(11, 34.6, 0), Y, 4.6, 5, COAL);
      s.bar(v(-9, 30, 0), v(9, 24, .2), Y, 2.8, 3, WOODD);
      s.bar(v(-9, 24, .2), v(9, 30, 0), Y, 2.8, 2.8, CHAR);
      for (int i = 0; i < 9; i++) {
         double y = 17 + i * 2.2, x = (hash(i, 1, 88) - .5) * 2.4;
         s.box(x - .4, y, 2.4, x + .5, y + 1.5, 3.3, CRACK);
      }
      for (int k = -1; k <= 1; k += 2) {
         s.shard(v(k * 10.4, 34.4, 0), v(k * 14, 36.4, -.6), 4, CHAR);
         s.box(k * 10.8 - .3, 33, -1.6, k * 10.8 + .3, 35.8, 1.6, CRACK);
      }
      for (int k = -1; k <= 1; k += 2) {
         String w = k < 0 ? "R" : "L";
         s.bone("leg" + w, "body", v(k * 2, 17, 0));
         s.bar(v(k * 1.6, 18, 0), v(k * 6, 8.6, 1.2), Z, 4, 3.8, CHAR);
         s.bone("shin" + w, "leg" + w, v(k * 6, 8.6, 1.2));
         s.bar(v(k * 5.8, 9.4, 1.2), v(k * 7, .4, -.4), Z, 3.6, 3.4, COAL);
         s.bar(v(k * 7, .8, -2.4), v(k * 7.2, .7, 3.6), X, 4, 1.6, CHAR);
      }
      s.bone("head", "body", v(0, 38, -.5));
      s.bar(v(0, 39.6, -3.4), v(0, 39.2, 5), X, 5, 4.6, CHAR);
      s.bar(v(0, 41.8, -3.8), v(0, 41, 6), X, 6, 1.4, SLATE);
      s.bar(v(-3, 41.4, 1), v(-6.4, 38, .6), Z, 7.6, 1, SLATE);
      s.bar(v(3, 41.4, 1), v(6.4, 38, .6), Z, 7.6, 1, SLATE);
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * 1.4 - .6, 39.4, 4.8, k * 1.4 + .6, 40.4, 5.5, CORE);
      }
      s.bone("flame", "head", v(0, 42, -2));
      for (int i = 0; i < 5; i++) {
         tongue(s, v((i - 2) * 1.3, 42, -2 + i % 2), 4.4 + 3 * hash(i, 2, 88), 0, -3, 1.9, i, i % 2 == 0 ? MID : DEEP, BRIGHT);
      }
      for (int k = -1; k <= 1; k += 2) {
         String w = k < 0 ? "R" : "L";
         s.bone("arm" + w, "body", v(k * 10, 33.4, 0));
         s.bar(v(k * 10, 34, 0), v(k * 11, 24.6, 1), Z, 3, 3, WOODD);
         s.bone("fore" + w, "arm" + w, v(k * 11, 24.6, 1));
         s.bar(v(k * 11, 25.4, 1), v(k * 9, 17.6, 6.4), Z, 2.6, 2.6, CHAR);
         for (int f = -1; f <= 1; f++) {
            s.limb(v(k * 9 + f, 17.6, 6.4), v(k * 8.6 + f * 1.3, 15.6, 9), .9, COAL);
         }
      }
      // the long hook that pulls a burning house away from the next
      s.bone("pole", "foreR", v(-9, 16.6, 8));
      s.limb(v(-9, 4, 4), v(-9, 46, 14.6), 1.5, WOOD);
      s.limb(v(-9, 38, 12.6), v(-9, 51, 15.8), 1.8, IRON);
      s.shard(v(-9, 50, 15.6), v(-9, 57.4, 17.4), 2.2, IRONL);
      s.limb(v(-9, 48, 15.2), v(-9, 50, 20.6), 1.6, IRON);
      s.limb(v(-9, 50, 20.6), v(-9, 46.6, 23.6), 1.5, IRON);
      s.shard(v(-9, 46.9, 23.4), v(-9, 42.6, 22), 1.6, IRONL);
      s.ring(v(-9, 38, 12.6), v(0, 1, .25), 1.4, .6, 1.4, 6, BRASS, 0);
   }

   private static void inglenook(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("body", "root", v(0, 10, 0));
      // a hearth of painted tiles, whole, that has had enough of its house
      s.box(-19, 9, -12, 19, 13, 13, STONED);
      s.box(-18, 13, -12, 18, 40, -6, STONE);
      for (int k = -1; k <= 1; k += 2) {
         s.box(k < 0 ? -18 : 10, 13, -8, k < 0 ? -10 : 18, 34, 11, STONE);
         for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 2; j++) {
               s.box(k * 14 - 3.6 + j * 3.7, 14 + i * 5, 10.8, k * 14 - .1 + j * 3.7, 18.6 + i * 5, 11.6, (i + j) % 2 == 0 ? TILEB : TILEW);
               s.box(k * 17.8 - .4, 14 + i * 5, -5 + j * 7, k * 17.8 + .5, 18.6 + i * 5, 1.4 + j * 7, (i + j) % 2 == 0 ? TILEW : TILEB);
            }
         }
      }
      s.box(-18, 33, -8, 18, 40, 11, STONE);
      for (int i = 0; i < 9; i++) {
         s.box(-17.4 + i * 3.9, 34.2, 10.8, -13.9 + i * 3.9, 38.6, 11.7, i % 2 == 0 ? TILEB : TILEW);
      }
      s.box(-20.5, 40, -13, 20.5, 43, 14, WOOD);
      s.box(-19, 39, 11, 19, 40.2, 13.4, WOODD);
      s.bar(v(-12, 45.4, 8), v(-12, 43, 8), X, 4, 4, CLAY);
      s.limb(v(11, 43, 8), v(11, 47, 8), 1.6, BRASS);
      s.box(9.6, 47, 6.6, 12.4, 50, 9.4, CORE);
      s.bone("flue", "body", v(0, 43, -2));
      s.bar(v(0, 42, -2), v(0, 52, -3), X, 22, 15, STONE);
      s.bar(v(0, 51, -3), v(0, 63, -4), X, 15, 12, STONED);
      s.box(-9, 61, -11, 9, 65, 3, CLAY);
      for (int i = 0; i < 5; i++) {
         puff(s, i * 1.6, 68 + i * 5, -4 - i * 2.6, 4.6 + i * .8, i + 300, i < 2 ? SMOKEL : SMOKE, i < 1 ? SMOKEL : SMOKE);
      }
      s.bone("fire", "body", v(0, 13, 0));
      s.box(-9.6, 13, -6, 9.6, 14.6, 8, CRACK);
      for (int i = 0; i < 11; i++) {
         tongue(s, v(-7.6 + i * 1.5, 14, (i % 3 - 1) * 2.6), 9 + 7 * hash(i, 1, 89), 0, 1.4, 3.6, i, i % 3 == 0 ? BRIGHT : i % 3 == 1 ? DEEP : MID, i % 3 == 0 ? CORE : BRIGHT);
      }
      for (int k = -1; k <= 1; k += 2) {
         String w = k < 0 ? "R" : "L";
         s.bone("door" + w, "body", v(k * 10, 20, 11));
         for (int i = 0; i < 5; i++) {
            s.box(k < 0 ? -9.6 + i * 1.95 : 1 + i * 1.95, 13.4, 10.4, k < 0 ? -8.9 + i * 1.95 : 1.7 + i * 1.95, 32, 11.6, IRON);
         }
         s.box(k < 0 ? -10 : .3, 13, 10.2, k < 0 ? -.3 : 10, 14.6, 11.8, IRON);
         s.box(k < 0 ? -10 : .3, 31, 10.2, k < 0 ? -.3 : 10, 32.8, 11.8, IRON);
         s.box(k < 0 ? -10 : .3, 22, 10.2, k < 0 ? -.3 : 10, 23.4, 11.8, BRASS);
         for (int d = 0; d < 2; d++) {
            double z = d == 0 ? 8 : -8;
            s.bone("leg" + w + d, "body", v(k * 14, 10, z));
            s.limb(v(k * 14, 10, z), v(k * 18, 6, z + (d == 0 ? 2 : -2)), 4.4, IRON);
            s.limb(v(k * 18, 6.6, z + (d == 0 ? 2 : -2)), v(k * 17, 1, z), 3.8, IRON);
            s.disc(v(k * 17, 1.4, z + .6), Y, 3.4, 2.6, 6, IRONL);
         }
         s.bone("arm" + w, "body", v(k * 19, 32, 3));
         s.disc(v(k * 19.6, 32, 3), v(k, 0, 0), 3.8, 3, 7, IRON);
         s.limb(v(k * 21, 32, 3), v(k * 24, 21, 5), 3, IRON);
         s.bone("fore" + w, "arm" + w, v(k * 24, 21, 5));
         s.limb(v(k * 24, 22, 5), v(k * 22, 15, 14), 2.6, IRON);
         s.disc(v(k * 24, 21, 5), v(k, 0, 0), 2.6, 3.4, 6, BRASS);
      }
      // right the poker, left the tongs
      s.bone("poker", "foreR", v(-22, 15, 14));
      s.limb(v(-22, 15, 8), v(-22, 14, 44), 2, IRON);
      s.disc(v(-22, 15, 7), Z, 2, 2, 6, BRASS);
      s.shard(v(-22, 14, 42), v(-22, 13, 52), 2.6, CRACK);
      s.limb(v(-22, 14, 40), v(-17, 14, 44), 1.8, IRON);
      s.shard(v(-17.4, 14, 43.6), v(-15.4, 14, 49), 1.9, CRACK);
      s.bone("tongs", "foreL", v(22, 15, 14));
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(22 + k, 15, 11), v(22 + k * 4, 14, 26), Y, 1.4, 1.6, IRON);
         s.bar(v(22 + k * 4, 14, 25.4), v(22 + k * 1.2, 14, 36), Y, 1.8, 1.4, IRONL);
      }
   }

   private static void weathercock(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("spindle", "root", v(0, 0, 0));
      // it stands on what it was fixed to
      s.shard(v(0, 5, 0), v(0, 0, 0), 2.4, IRONL);
      s.limb(v(0, 3, 0), v(0, 27, 0), 2.4, IRON);
      s.disc(v(0, 10, 0), Y, 2.8, 2.4, 6, BRASS);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI / 2 * i, c = Math.cos(a), q = Math.sin(a);
         s.limb(v(0, 10, 0), v(c * 9, 10, q * 9), 1.1, IRON);
         s.bar(v(c * 9, 10, q * 9), v(c * 12.6, 10, q * 12.6), Y, 3.4, 1, BRASS);
         s.limb(v(c * 9, 10, q * 9), v(c * 6.4, 4.4, q * 6.4), .8, IRON);
      }
      s.bone("vane", "spindle", v(0, 20, 0));
      s.limb(v(0, 20, -22), v(0, 20, 26), 1.7, IRON);
      s.bar(v(0, 20, 25), v(0, 20, 36), Y, 9, 1.4, BRASS);
      s.shard(v(0, 20, 33), v(0, 20, 43), 7, BRASS);
      for (int i = 0; i < 3; i++) {
         s.bar(v(0, 20, -20 + i * 3), v(0, 25, -25 + i * 3), X, 1, 3, VERDD);
         s.bar(v(0, 20, -20 + i * 3), v(0, 15, -25 + i * 3), X, 1, 3, VERDD);
      }
      s.bone("body", "vane", v(0, 26, 0));
      s.bar(v(0, 32, -9), v(0, 35, 8), X, 9, 12, VERD);
      s.bar(v(0, 29, -5), v(0, 31, 9), X, 7, 8, VERDD);
      s.bar(v(0, 36, 4), v(0, 45, 10.6), X, 6.4, 8, VERD);
      for (int i = 0; i < 5; i++) {
         for (int k = -1; k <= 1; k += 2) {
            s.bar(v(k * 3.4, 43 - i * 2.2, 10 - i * .8), v(k * 4.6, 38 - i * 2, 9 - i), Z, 2.6, .8, i % 2 == 0 ? BRASS : VERDD);
         }
      }
      for (int i = 0; i < 4; i++) {
         s.box(-2, 28.4 + i * 1.6, 9.4 + i * .5, 2, 29.4 + i * 1.6, 10.8 + i * .5, CRACK);
      }
      s.limb(v(0, 21, 0), v(0, 29, 0), 3.4, IRON);
      s.bone("head", "body", v(0, 45, 11));
      s.bar(v(0, 47, 8.4), v(0, 47, 15.4), X, 5, 6, VERD);
      s.shard(v(0, 46.6, 14.8), v(0, 44.4, 22.4), 3.2, BRASS);
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * 2.5 - .3, 47, 11.6, k * 2.5 + .3, 48.8, 13.4, CORE);
      }
      for (int i = 0; i < 5; i++) {
         s.shard(v(0, 49.4, 14.6 - i * 2), v(0, 55.4 - Math.abs(i - 1.5) * 1.4, 14 - i * 3), 2.4, i % 2 == 0 ? DEEP : MID);
      }
      s.bone("jaw", "head", v(0, 45, 13));
      s.shard(v(0, 44.8, 14), v(0, 43, 19.8), 2.2, BRASS);
      s.bar(v(0, 44.4, 12.6), v(0, 39.6, 13.4), X, 1.6, 2.6, DEEP);
      for (int k = -1; k <= 1; k += 2) {
         String w = k < 0 ? "R" : "L";
         s.bone("wing" + w, "body", v(k * 4.6, 37, 4));
         for (int i = 0; i < 6; i++) {
            double[] a = v(k * 5, 37.6 - i * .5, 4 - i * 1.4), b = v(k * 7.4, 27.4 - i * .3 + i * i * .16, -2.4 - i * 3.4);
            s.bar(a, mix(a, b, .8), Z, 3.2, 1, i % 2 == 0 ? VERD : VERDD);
            s.shard(mix(a, b, .74), b, 2.6, BRASS);
         }
         s.bar(v(k * 5, 38.6, 5.4), v(k * 6, 33, -3), Z, 5.4, 1.4, VERD);
      }
      s.bone("tail", "body", v(0, 33, -9));
      for (int i = 0; i < 7; i++) {
         double x = (i % 3 - 1) * 2.2, far = 1 - i * .09;
         double[] was = v(x * .4, 33 + i * .5, -8);
         for (int j = 1; j <= 5; j++) {
            double t = j / 5.0;
            double[] now = v(x * (.4 + t), 33 + i * .5 + (25 * Math.sin(t * 2.5) - i * 3 * t) * far, -8 - 21 * Math.pow(t, .8) * far);
            s.bar(was, mix(was, now, 1.06), X, 3.4 - t * 1.6, 1.1, j == 5 ? MID : (i + j) % 2 == 0 ? VERD : VERDD);
            was = now;
         }
      }
   }
}
