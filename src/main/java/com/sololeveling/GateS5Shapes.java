package com.sololeveling;

import static com.sololeveling.Sculpt.cross;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.v;

/** What gate s5 is carved of (docs/gates/s5-orrery.md, sections 5 to 7): the brass that carries the worlds, those who tend it, and the Mainspring. */
final class GateS5Shapes {
   private static final Sculpt.Mat BLUED = mat(Sculpt.METAL, .02, 1, 0x2444a4, 0x1c3890, 0x3058c4), BLUEL = mat(Sculpt.METAL, .05, 1, 0x3f74e6, 0x3566d2, 0x5a8cf4), TEMPER = mat(Sculpt.METAL, 0, 1, 0x5a3c8c, 0x4c3078, 0x6c4aa4),
      STRAW = mat(Sculpt.METAL, 0, 1, 0xb88a3c, 0xa67a30, 0xcc9e50), BRASSB = mat(Sculpt.METAL, 0, .9, 0xc79a4a, 0xb68a3e, 0xd8ac5c), BRASSD = mat(Sculpt.METAL, 0, .7, 0x7e5e2c, 0x6e5124, 0x8e6c36),
      VERD = mat(Sculpt.BRICK, 0, .3, 0x4f9e86, 0x468f79, 0x5cae95), VERDD = mat(Sculpt.TILE, 0, .4, 0x2f6b5c, 0x285e50, 0x387a69), INLAY = mat(Sculpt.METAL, 0, .8, 0xc9993c, 0xb98a32, 0xd9aa4a),
      WHITE = mat(Sculpt.GLOW, 6, 0, 0xdfe9ff), WARN = mat(Sculpt.GLOW, 5, 0, 0xff3b5c), MINT = mat(Sculpt.GLOW, 4, 0, 0xa8ffd8), FIRE = mat(Sculpt.GLOW, 5, 0, 0xffb45a), DARK = mat(Sculpt.TILE, 0, .3, 0x15171c, 0x101216, 0x1c1f26),
      SOOT = mat(Sculpt.CLOTH, 0, .05, 0x2b302c, 0x232824, 0x343a35), OIL = mat(Sculpt.TILE, 0, .9, 0x0d1412, 0x0a100e, 0x141c1a), ROCK = mat(Sculpt.ROCK, 0, .1, 0x5a6a74, 0x4c5a64, 0x6a7c88), ICE = mat(Sculpt.CRYSTAL, .5, .8, 0x9cd0ff, 0x7cb8f4, 0xc0e4ff),
      TAIL = mat(Sculpt.GLOW, 3, 0, 0x8fd8ff);
   private static final double[] X = {1, 0, 0}, Y = {0, 1, 0}, Z = {0, 0, 1};
   /** How far under a world's ground its arm goes: the outer ones deeper, so they pass each other. */
   static final double[] ARM = {-25.6, -24, -22.4, -20.8};

   private GateS5Shapes() {
   }

   static void make(String name, SculptProps s) {
      if (name.startsWith("gear")) {
         gear(s, name.charAt(4) - '0', name.charAt(5) - '0');
         return;
      }
      switch (name) {
         case "hall" -> hall(s);
         case "plates" -> plates(s);
         case "mark" -> mark(s);
         case "lane" -> lane(s);
         case "wave" -> wave(s);
         case "third" -> third(s);
         case "pool" -> pool(s);
         case "moon" -> moon(s);
         case "piece" -> piece(s);
         case "disc" -> {
            s.at(0, 0, 0, 0, 1);
            blackDisc(s, 0, 0, 0, Y);
         }
         case "arbor" -> arbor(s);
         case "toy" -> toy(s);
         case "rowel" -> rowel(s);
         case "oiler" -> oiler(s);
         case "detent" -> detent(s);
         case "stray" -> stray(s);
         case "governor" -> governor(s);
         case "occulter" -> occulter(s);
         case "mainspring", "spring" -> mainspring(s);
         default -> throw new IllegalArgumentException("Gate s5 has no " + name);
      }
   }

   // ---------------------------------------------------------------- the machine

   /** One world's cup, stem and arm, the arm along +x, the cup's middle at the root: the art puts both where they belong. */
   private static void gear(SculptProps s, int way, int arrangement) {
      s.blocksAt(0, 0, 0, 0);
      if (way == GateS5Orbit.COMET) {
         s.bone("tail", "root", v(0, 0, 0));
         for (int i = 0; i < 90; i++) {
            double t = hash(i, 1, 6), q = 3 + 30 * t, w = 1.6 + 4.5 * t;
            double a = (hash(i, 2, 6) - .5) * w, b = -1.6 + (hash(i, 3, 6) - .5) * w * .8;
            s.bar(v(-q, b, a), v(-q - 2.4 - 3 * t, b, a * 1.1), Y, .5 - .36 * t, .3 - .16 * t, i % 3 == 0 ? TAIL : ICE);
         }
         return;
      }
      double r = GateS5Worlds.of(GateS5Orbit.WORLD[arrangement][way]).r + 1.1, foot = ARM[way];
      s.bone("cup", "root", v(0, 0, 0));
      for (int k = 0; k < 4; k++) {
         double a = Math.PI * (k / 2.0 + .25), c = Math.cos(a), n = Math.sin(a);
         double[] p = null;
         for (int i = 0; i <= 9; i++) {
            double t = Math.PI / 2 * i / 9, q = r * Math.cos(t), h = -1.6 - (r - 1) * Math.sin(t) * .98;
            double[] e = v(c * q, h, n * q);
            if (p != null) {
               s.bar(p, e, v(-n, 0, c), 1.1, .5, BRASSB);
               s.bar(mix(p, e, .1), mix(p, e, .9), v(-n, 0, c), .4, .62, INLAY);
            }
            p = e;
         }
         s.disc(v(c * r, -1.4, n * r), v(c, 0, n), .8, .7, 5, INLAY);
      }
      s.ring(v(0, -2.3, 0), Y, r, .5, .9, 48, BRASSD, 0);
      s.ring(v(0, -2.3 - r * .55, 0), Y, r * .84, .4, .5, 40, BRASSD, 0);
      s.disc(v(0, -r - .4, 0), Y, 2.6, 1.4, 8, BRASSB);
      s.limb(v(0, -r, 0), v(0, foot, 0), 1.3, BRASSD);
      s.disc(v(0, foot, 0), Y, 2.2, 2, 8, BRASSB);
      s.disc(v(0, foot - .1, 0), Y, 1.2, 2.6, 6, INLAY);
      s.bone("arm", "root", v(0, 0, 0));
      double far = GateS5Orbit.RADIUS[way];
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(-far, foot + k * .7, 0), v(0, foot + k * .7, 0), Z, .9, .34, way % 2 == 0 ? BRASSB : BRASSD);
      }
      for (double d = 6; d < far - 2; d += 4) {
         s.bar(v(-d, foot - .7, 0), v(-d - 4 * (((int)d / 4 & 1) == 0 ? 1 : -1) * .5, foot + .7, 0), Z, .5, .22, BRASSD);
      }
      // a weight on the other side of the sun
      s.bar(v(-far, foot, 0), v(-far - 9, foot, 0), Z, 1.2, .9, BRASSD);
      s.disc(v(-far - 9, foot, 0), Y, 2.4, 2.4, 8, BRASSB);
   }

   private static void wheel(SculptProps s, String bone, double x, double y, double z, double r, int teeth, Sculpt.Mat m, Sculpt.Mat rim) {
      s.bone(bone, "root", v(x, y, z));
      s.ring(v(x, y, z), Y, r, 3, 2.2, teeth / 2, m, 0);
      s.ring(v(x, y + .2, z), Y, r - 3, 1, 2.8, teeth / 2, rim, 0);
      for (int i = 0; i < teeth; i++) {
         double a = Math.PI * 2 * i / teeth, c = Math.cos(a), n = Math.sin(a);
         s.bar(v(x + c * r, y, z + n * r), v(x + c * (r + 3.4), y, z + n * (r + 3.4)), Y, 2, r * Math.PI / teeth, m);
      }
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * i / 3, c = Math.cos(a), n = Math.sin(a);
         s.bar(v(x + c * r * .12, y, z + n * r * .12), v(x + c * (r - 1), y, z + n * (r - 1)), Y, 1.4, r * .07, rim);
      }
      s.disc(v(x, y, z), Y, r * .16, 3, 8, rim);
   }

   private static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.limb(v(0, -3, 0), v(0, -40, 0), 5, BRASSD);
      for (int i = 0; i < 6; i++) {
         s.disc(v(0, -5 - i * 5, 0), Y, 4.4 + i % 2 * 2, 1.4, 12, BRASSB);
      }
      for (int k = 0; k < 8; k++) {
         double a = Math.PI * k / 4, c = Math.cos(a), n = Math.sin(a);
         s.bar(v(c * 3, -12, n * 3), v(c * 12.6, -1.8, n * 12.6), v(-n, 0, c), .8, .8, BRASSB);
         s.disc(v(c * 13, -2, n * 13), v(c, 0, n), .8, 1.2, 6, INLAY);
      }
      s.bone("sunA", "root", v(0, GateS5Place.SUN, 0));
      s.ring(v(0, GateS5Place.SUN, 0), v(.3, 1, .1), 10.6, .7, 1.2, 44, BRASSB, 0);
      s.bone("sunB", "root", v(0, GateS5Place.SUN, 0));
      s.ring(v(0, GateS5Place.SUN, 0), v(1, .25, .3), 9.8, .5, .9, 44, BRASSD, 0);
      // the outer ring's brackets, reaching down
      s.bone("rim", "root", v(0, 0, 0));
      for (int k = 0; k < 24; k++) {
         double a = Math.PI * 2 * (k + .5) / 24, c = Math.cos(a), n = Math.sin(a), deg = Math.toDegrees(a);
         if (deg > 286 && deg < 310) {
            continue;
         }
         s.bar(v(c * 104, 6, n * 104), v(c * 109, -30, n * 109), v(-n, 0, c), 1.6, 1.2, BRASSD);
         s.disc(v(c * 106.6, 6.6, n * 106.6), v(c, 0, n), 1.2, .8, 8, INLAY);
      }
      wheel(s, "w0", 0, -36, 0, 74, 96, BRASSD, Sculpt.OLDBRASS);
      wheel(s, "w1", -104, -46, -52, 52, 66, Sculpt.OLDBRASS, BRASSD);
      wheel(s, "w2", 112, -50, -30, 58, 72, BRASSD, Sculpt.OLDBRASS);
      wheel(s, "w3", -60, -54, 96, 44, 54, Sculpt.OLDBRASS, BRASSD);
      wheel(s, "w4", 30, -58, -150, 90, 110, Sculpt.OLDBRASS, BRASSD);
   }

   /** The table's outer plates as they fall: one bone for each eighth, spokes left out. */
   private static void plates(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int k = 0; k < 8; k++) {
         double a = Math.PI * (k + .5) / 4;
         s.bone("p" + k, "root", v(Math.cos(a) * 11, -.5, Math.sin(a) * 11));
         for (int z = -14; z <= 14; z++) {
            int from = 99;
            Sculpt.Mat last = null;
            for (int x = -14; x <= 15; x++) {
               boolean mine = x < 15 && GateS5Place.falls(x, z) && Math.floorMod((int)Math.floor(Math.atan2(z, x) / Math.PI * 4 + 8), 8) == k;
               double d = Math.hypot(x, z);
               Sculpt.Mat m = !mine ? null : Math.abs(d - 13.6) < .55 ? INLAY : hash(x, 0, z) > .3 ? VERD : VERDD;
               if (m != last) {
                  if (last != null) {
                     s.box(from - .5, -1, z - .5, x - .5, 0, z + .5, last);
                  }
                  from = x;
                  last = m;
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- warnings and small things

   private static void mark(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("rim", "root", v(0, 0, 0));
      s.ring(v(0, .03, 0), Y, .97, .07, .07, 28, WARN, 0);
      s.bone("in", "root", v(0, 0, 0));
      s.ring(v(0, .02, 0), Y, .94, .035, .04, 24, WARN, 0);
      s.bone("ticks", "root", v(0, 0, 0));
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * i / 6;
         s.bar(v(Math.cos(a) * .82, .03, Math.sin(a) * .82), v(Math.cos(a) * .93, .03, Math.sin(a) * .93), Y, .04, .03, WARN);
      }
   }

   /** One block long and wide, forward along +z from the root. */
   private static void lane(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("sides", "root", v(0, 0, 0));
      s.box(-.5, 0, 0, -.47, .05, 1, WARN);
      s.box(.47, 0, 0, .5, .05, 1, WARN);
      s.box(-.5, 0, .99, .5, .05, 1, WARN);
      for (int i = 0; i < 5; i++) {
         s.bone("c" + i, "root", v(0, 0, 0));
         s.bar(v(-.36, .03, 0), v(0, .03, .05), Y, .03, .02, WARN);
         s.bar(v(.36, .03, 0), v(0, .03, .05), Y, .03, .02, WARN);
      }
   }

   private static void wave(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("ring", "root", v(0, 0, 0));
      s.ring(v(0, .3, 0), Y, 1, .035, .7, 40, BLUEL, 0);
      s.ring(v(0, .7, 0), Y, 1, .05, .1, 40, WARN, 0);
   }

   /** A third of the table, its middle towards +x. */
   private static void third(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int k = 0; k < 3; k++) {
         s.bone("a" + k, "root", v(0, 0, 0));
         double r = 14 - k * 4;
         for (int i = -8; i < 8; i++) {
            double a = Math.PI / 3 * i / 8, b = Math.PI / 3 * (i + 1) / 8;
            s.bar(v(Math.cos(a) * r, .08, Math.sin(a) * r), v(Math.cos(b) * r, .08, Math.sin(b) * r), Y, .1, .3, WARN);
         }
      }
      s.bone("edge", "root", v(0, 0, 0));
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(1, .08, k * 1.7), v(7, .08, k * 12.1), Y, .1, .2, WARN);
      }
   }

   private static void pool(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("oil", "root", v(0, 0, 0));
      s.disc(v(0, .03, 0), Y, 1.62, .06, 9, OIL);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * hash(i, 4, 2), r = 1.3 + .45 * hash(i, 5, 2);
         s.disc(v(Math.cos(a) * r, .025, Math.sin(a) * r), Y, .3 + .25 * hash(i, 6, 2), .05, 5, OIL);
      }
      s.disc(v(.4, .062, -.3), Y, .5, .01, 6, TEMPER);
      s.disc(v(-.5, .061, .4), Y, .34, .01, 6, BLUED);
      for (int i = 0; i < 14; i++) {
         double a = Math.PI * 2 * hash(i, 7, 2), r = 1.5 * Math.sqrt(hash(i, 8, 2));
         s.bone("f" + i % 5, "root", v(0, 0, 0));
         s.shard(v(Math.cos(a) * r, 0, Math.sin(a) * r), v(Math.cos(a) * r * .9, .7 + .7 * hash(i, 9, 2), Math.sin(a) * r * .9), .3, FIRE);
      }
   }

   private static void moon(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("ball", "root", v(0, 0, 0));
      s.disc(v(0, 0, 0), Y, .7, .7, 6, ROCK);
      s.disc(v(0, 0, 0), Z, .62, .8, 6, ROCK);
      s.disc(v(0, 0, 0), X, .62, .8, 6, ROCK);
      s.ring(v(0, 0, 0), v(.4, 1, .1), .95, .09, .14, 18, BRASSB, 0);
      s.bone("glow", "root", v(0, 0, 0));
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * hash(i, 1, 9), r = .5 * hash(i, 2, 9);
         s.bar(v(Math.cos(a) * r, .4, Math.sin(a) * r), v(Math.cos(a) * r * .5, 1.6 + 1.8 * hash(i, 3, 9), Math.sin(a) * r * .5), X, .16, .1, WARN);
      }
   }

   /** Something that comes off the machine. */
   private static void piece(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("ball", "root", v(0, 0, 0));
      s.ring(v(0, 0, 0), Y, 1, .4, .5, 14, BRASSB, 0);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * i / 6;
         s.bar(v(Math.cos(a) * 1.1, 0, Math.sin(a) * 1.1), v(Math.cos(a) * 1.55, 0, Math.sin(a) * 1.55), Y, .42, .28, BRASSD);
      }
      s.bar(v(-1, 0, 0), v(1, 0, 0), Y, .3, .3, BRASSD);
      s.bar(v(0, 0, -1), v(0, 0, 1), Y, .3, .3, BRASSD);
      s.disc(v(0, 0, 0), Y, .3, .7, 6, INLAY);
   }

   private static void arbor(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.disc(v(0, 1.5, 0), Y, 13, 3, 12, BRASSD);
      s.disc(v(0, 4, 0), Y, 9, 2.4, 12, INLAY);
      s.limb(v(0, 4, 0), v(0, 24, 0), 6, BRASSB);
      s.disc(v(0, 12, 0), Y, 5, 1.6, 8, INLAY);
      s.disc(v(0, 20, 0), Y, 5, 1.6, 8, INLAY);
      for (int k = 0; k < 4; k++) {
         double a = Math.PI * (k / 2.0 + .25), c = Math.cos(a), n = Math.sin(a);
         s.bar(v(c * 4, 22, n * 4), v(c * 8, 30, n * 8), v(-n, 0, c), 2, 1.4, BRASSB);
         s.bar(v(c * 8, 30, n * 8), v(c * 5, 38, n * 5), v(-n, 0, c), 1.6, 1.2, BRASSB);
      }
      s.bone("flame", "root", v(0, 26, 0));
      s.box(-2.2, 26, -2.2, 2.2, 31, 2.2, WHITE);
      s.shard(v(0, 28, 0), v(0, 40, 0), 4, WHITE);
      s.shard(v(1.6, 28, .6), v(2.6, 35, 1), 2.4, MINT);
      s.shard(v(-1.4, 28, -.8), v(-2.4, 36, -1), 2.4, MINT);
   }

   /** The first of them all, made by a child: a candle, four beads, all in line. */
   private static void toy(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.disc(v(0, 1, 0), Y, 7, 2, 8, Sculpt.OAK);
      s.limb(v(0, 1, 0), v(0, 12, 0), 1.2, Sculpt.SPRUCE);
      s.box(-1.4, 12, -1.4, 1.4, 15, 1.4, Sculpt.LINEN);
      s.bone("flame", "root", v(0, 15, 0));
      s.shard(v(0, 15, 0), v(0, 18.4, 0), 1.6, FIRE);
      Sculpt.Mat[] beads = {ICE, FIRE, VERD, mat(Sculpt.CLOTH, 0, .1, 0xcf5a9f)};
      double[] far = {5, 9, 14, 19}, wide = {1.6, 2, 2.4, 2};
      for (int i = 0; i < 4; i++) {
         s.bone("b" + i, "root", v(0, 0, 0));
         s.limb(v(0, 4 + i, 0), v(0, 4 + i, far[i]), .5, BRASSD);
         s.limb(v(0, 4 + i, far[i]), v(0, 9, far[i]), .4, BRASSD);
         s.disc(v(0, 10, far[i]), Y, wide[i], wide[i] * 1.5, 5, i == 1 ? Sculpt.RED : beads[i]);
      }
   }

   // ---------------------------------------------------------------- those who tend the machine

   private static void cog(SculptProps s, double[] c, double r, double thick, double deep, int teeth, Sculpt.Mat m, Sculpt.Mat tooth) {
      s.ring(c, X, r, thick, deep, 18, m, 0);
      for (int i = 0; i < teeth; i++) {
         double a = Math.PI * 2 * i / teeth;
         double[] d = v(0, Math.cos(a), Math.sin(a));
         s.bar(v(c[0], c[1] + d[1] * r, c[2] + d[2] * r), v(c[0], c[1] + d[1] * (r + 2.6), c[2] + d[2] * (r + 2.6)), X, deep * .9, 1.9, tooth);
      }
   }

   /** A cogwheel that opens into a hound. */
   private static void rowel(SculptProps s) {
      s.at(0, 0, 0, 0, .95);
      s.bone("body", "root", v(0, 13, 0));
      s.bar(v(0, 14, -9), v(0, 15, 9), X, 4.6, 4, VERDD);
      s.bar(v(0, 16.6, -8), v(0, 17.6, 8), X, 3, 1.4, BRASSB);
      s.bone("wheel", "body", v(0, 14, -1));
      cog(s, v(0, 14, -1), 7.6, 1.8, 3.4, 14, BRASSB, INLAY);
      s.ring(v(0, 14, -1), X, 5.4, 1, 4.2, 14, BRASSD, 0);
      for (int k = 0; k < 3; k++) {
         double a = Math.PI * k / 3;
         s.bar(v(0, 14 - Math.cos(a) * 7, -1 - Math.sin(a) * 7), v(0, 14 + Math.cos(a) * 7, -1 + Math.sin(a) * 7), X, 2.2, 1.6, BRASSD);
      }
      s.disc(v(0, 14, -1), X, 2.6, 6, 6, INLAY);
      s.bone("neck", "body", v(0, 16, 8));
      s.bar(v(0, 15, 7), v(0, 21, 13), X, 3.4, 3.2, VERD);
      s.bar(v(0, 17, 6.4), v(0, 22.6, 12), X, 4.2, 1, BRASSB);
      s.bone("head", "neck", v(0, 21, 13));
      s.bar(v(0, 22, 11), v(0, 20, 22), X, 4.2, 3.4, VERD);
      s.bar(v(0, 24, 10.6), v(0, 21.6, 21), X, 3, 1, BRASSB);
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * 2.3 - .5, 21.6, 14, k * 2.3 + .5, 22.8, 17, MINT);
         s.shard(v(k * 1.8, 23, 11.6), v(k * 3.2, 28, 7), 1.7, BRASSB);
      }
      s.bone("jaw", "head", v(0, 20, 13));
      s.bar(v(0, 18.8, 12.6), v(0, 17.4, 21), X, 3.2, 1.2, BRASSD);
      for (int k = 0; k < 4; k++) {
         s.shard(v((k % 2 * 2 - 1) * 1.2, 17.8, 16 + k * 1.3), v((k % 2 * 2 - 1) * 1.2, 20, 16.2 + k * 1.3), .7, Sculpt.STEEL);
      }
      for (int k = 0; k < 4; k++) {
         int x = k % 2 * 2 - 1;
         double z = k < 2 ? 7 : -8;
         s.bone("leg" + k, "body", v(x * 3, 14, z));
         s.bar(v(x * 3.2, 15, z), v(x * 4, 8, z + (k < 2 ? -2 : 3)), X, 2, 2.6, VERDD);
         s.disc(v(x * 3.4, 14.4, z), X, 2.2, 2, 5, BRASSB);
         s.bone("shin" + k, "leg" + k, v(x * 4, 8, z + (k < 2 ? -2 : 3)));
         s.bar(v(x * 4, 8.4, z + (k < 2 ? -2 : 3)), v(x * 4, 1, z + (k < 2 ? 1 : -1)), X, 1.4, 1.6, BRASSB);
         s.box(x * 4 - 1.2, 0, z + (k < 2 ? 0 : -2), x * 4 + 1.2, 1.2, z + (k < 2 ? 3.4 : 1.4), BRASSD);
      }
      s.bone("tail", "body", v(0, 15, -9));
      for (int i = 0; i < 6; i++) {
         s.disc(v(0, 16 + i * 1.3, -10.6 - i * 1.9), v(0, 1, i % 2), 1.5 - i * .15, 1, 4, i % 2 == 0 ? BRASSB : BRASSD);
      }
   }

   /** Stooped, a long-spouted can for a head. */
   private static void oiler(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      for (int k = -1; k <= 1; k += 2) {
         String n = k < 0 ? "R" : "L";
         s.bone("leg" + n, "root", v(k * 3, 13, 0));
         s.limb(v(k * 3, 13, 0), v(k * 3.4, 1, -.6), 2, SOOT);
         s.disc(v(k * 3.2, 7, .2), X, 1.6, 2.6, 5, BRASSD);
         s.box(k * 3.4 - 1.8, 0, -2, k * 3.4 + 1.8, 1.8, 4, BRASSD);
      }
      s.bone("body", "root", v(0, 12, 0));
      s.disc(v(0, 13, 0), Y, 5.6, 3, 7, SOOT);
      s.disc(v(0, 17, 1), v(0, 1, .3), 5, 6, 7, VERDD);
      s.disc(v(0, 21.5, 2.6), v(0, 1, .4), 4, 4, 7, VERD);
      s.ring(v(0, 15, .4), v(0, 1, .2), 5.8, .8, 1.2, 12, BRASSB, 0);
      for (int i = 0; i < 7; i++) {
         double x = -4.5 + i * 1.5;
         s.bar(v(x, 14, 4.6), v(x * 1.15, 5 + 2 * hash(i, 3, 5), 5.2 + hash(i, 2, 5)), X, 1.5, .4, SOOT);
      }
      // the tank on its back
      s.disc(v(0, 19, -6), Y, 4.6, 11, 8, BRASSB);
      s.disc(v(0, 25.4, -6), Y, 3, 2, 8, BRASSD);
      s.ring(v(0, 16, -6), Y, 4.8, .6, 1, 12, INLAY, 0);
      s.ring(v(0, 22, -6), Y, 4.8, .6, 1, 12, INLAY, 0);
      s.box(-.7, 15, -11, .7, 23, -10.2, MINT);
      s.bone("head", "body", v(0, 23.5, 3.6));
      s.disc(v(0, 25, 5), v(0, 1, .5), 3.6, 4, 7, BRASSB);
      s.disc(v(0, 27.6, 6), v(0, 1, .5), 2.4, 1.4, 6, INLAY);
      s.bar(v(0, 25.6, 7), v(0, 23.4, 14), X, 2.2, 2, BRASSB);
      s.bar(v(0, 23.6, 13.4), v(0, 17.6, 20), X, 1.5, 1.4, BRASSB);
      s.bar(v(0, 18, 19.6), v(0, 15.6, 21.4), X, .9, .9, BRASSD);
      for (int k = -1; k <= 1; k += 2) {
         s.disc(v(k * 2.4, 25.8, 7.6), v(k, .2, 1), 1, 1, 5, MINT);
      }
      for (int k = -1; k <= 1; k += 2) {
         String n = k < 0 ? "R" : "L";
         s.bone("arm" + n, "body", v(k * 5, 21, 2));
         s.disc(v(k * 5.2, 21, 2), X, 2, 2.4, 5, BRASSD);
         s.limb(v(k * 5.6, 21, 2), v(k * 7, 14, 4), 1.7, SOOT);
         s.bone("hand" + n, "arm" + n, v(k * 7, 14, 4));
         s.limb(v(k * 7, 14.4, 4), v(k * 6, 9, 10), 1.5, SOOT);
         s.box(k * 6 - 1.3, 7.6, 9, k * 6 + 1.3, 10, 11.6, BRASSD);
         if (k < 0) {
            // the flint
            s.bar(v(-6, 9, 10), v(-6, 8, 16), X, 1, 1, Sculpt.STEEL);
            s.box(-6.8, 7, 15, -5.2, 9, 16.6, ROCK);
         } else {
            s.disc(v(6, 8, 11.4), X, 1.8, .8, 6, Sculpt.STEEL);
         }
      }
      s.bone("spark", "root", v(0, 9, 14));
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9;
         s.bar(v(0, 9, 14), v(Math.cos(a) * 4, 9 + Math.sin(a) * 4, 14 + 3 * hash(i, 1, 3)), Z, .4, .4, FIRE);
      }
   }

   /** What lets a wheel go one tooth at a time: tall and thin, its two arms are anchors. */
   private static void detent(SculptProps s) {
      s.at(0, 0, 0, 0, 1.05);
      for (int k = -1; k <= 1; k += 2) {
         String n = k < 0 ? "R" : "L";
         s.bone("leg" + n, "root", v(k * 2.6, 20, -1));
         s.bar(v(k * 2.6, 20, -1), v(k * 4.4, 11, 4), X, 2.4, 2.2, VERDD);
         s.disc(v(k * 4.4, 11, 4), X, 1.7, 2.8, 5, INLAY);
         s.bone("shin" + n, "leg" + n, v(k * 4.4, 11, 4));
         s.bar(v(k * 4.4, 11.6, 4), v(k * 4.6, 1, -2), X, 1.6, 2, BRASSB);
         s.bar(v(k * 4.6, .8, -4), v(k * 4.8, .8, 4), X, 2.6, 1.6, BRASSD);
      }
      s.bone("body", "root", v(0, 20, -1));
      s.disc(v(0, 20, -1), X, 2.8, 5, 6, BRASSD);
      s.bar(v(0, 20, -1), v(0, 34, 1), X, 4, 3, VERDD);
      for (int i = 0; i < 4; i++) {
         s.bar(v(-3.6 + i * .2, 24 + i * 2.6, 2.2), v(3.6 - i * .2, 24 + i * 2.6, 2.2), Z, 2, 1, BRASSB);
      }
      s.bar(v(-6.6, 35, 0), v(6.6, 35, 0), Z, 3, 2.6, VERD);
      s.box(-1, 26, 2.4, 1, 33, 3.2, MINT);
      s.bone("head", "body", v(0, 36, 1));
      s.limb(v(0, 35, 0), v(0, 39, 1.6), 1.7, BRASSD);
      s.bar(v(0, 39, -2), v(0, 41, 7), X, 3.4, 3, VERD);
      s.bar(v(0, 42, -4), v(0, 42.6, 6), X, 1.2, 1.8, INLAY);
      s.box(-1.8, 40, 5.4, 1.8, 41, 7.2, MINT);
      for (int k = -1; k <= 1; k += 2) {
         String n = k < 0 ? "R" : "L";
         s.bone("arm" + n, "body", v(k * 7, 35, 0));
         s.disc(v(k * 7.2, 35, 0), X, 2.4, 2.4, 6, INLAY);
         s.bar(v(k * 7.4, 35, 0), v(k * 9, 24, 3), Z, 2, 1.8, BRASSD);
         s.bone("pal" + n, "arm" + n, v(k * 9, 24, 3));
         s.disc(v(k * 9, 24, 3), X, 1.8, 3, 5, INLAY);
         // the pallet: a shank and a bow like half an anchor
         s.bar(v(k * 9, 25, 3), v(k * 9, 9, 13), X, 2.4, 2.6, BRASSB);
         double[] p = null;
         for (int i = -5; i <= 5; i++) {
            double a = i * .24, f = 11 * Math.cos(a), u = 11 * Math.sin(a);
            double[] e = v(k * 9, 14 - f * .52 + u * .84, 4 + f * .84 + u * .52);
            if (p != null) {
               s.bar(mix(p, e, -.05), mix(p, e, 1.05), X, 3 - Math.abs(i) * .2, 1.8, Math.abs(i) < 4 ? BRASSB : Sculpt.STEEL);
            }
            p = e;
         }
         s.shard(p, v(k * 9, p[1] + 3.4, p[2] - 3.6), 1.8, Sculpt.STEEL);
         s.shard(v(k * 9, 14 - 11 * Math.cos(1.2) * .52 - 11 * Math.sin(1.2) * .84, 4 + 11 * Math.cos(1.2) * .84 - 11 * Math.sin(1.2) * .52), v(k * 9, .6, -1), 1.8, Sculpt.STEEL);
      }
   }

   /** A stone with a burning tail. */
   private static void stray(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("rock", "root", v(0, 7, 0));
      s.disc(v(0, 7, 0), Y, 5, 6, 5, ROCK);
      s.disc(v(0, 7, 0), v(1, .3, 0), 4.6, 6.6, 5, ROCK);
      s.disc(v(.6, 7.6, .4), v(.2, .1, 1), 4.8, 6, 5, ROCK);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * hash(i, 1, 14), h = hash(i, 2, 14) * 2 - 1, r = Math.sqrt(1 - h * h);
         double[] d = v(Math.cos(a) * r, h, Math.sin(a) * r);
         s.shard(v(d[0] * 3, 7 + d[1] * 3, d[2] * 3), v(d[0] * 8.4, 7 + d[1] * 8.4, d[2] * 8.4), 2.6, ICE);
      }
      s.bone("eye", "root", v(0, 7, 0));
      s.disc(v(0, 7.4, 5.2), Z, 1.7, 1.2, 6, WHITE);
      s.ring(v(0, 7.4, 5.4), Z, 2.4, .7, 1.4, 10, ICE, 0);
      s.bone("tail", "root", v(0, 7, 0));
      for (int i = 0; i < 26; i++) {
         double t = hash(i, 3, 14), a = Math.PI * 2 * hash(i, 4, 14), r = 3.6 * (1 - t * .6) * Math.sqrt(hash(i, 5, 14));
         double x = Math.cos(a) * r, y = 7 + Math.sin(a) * r;
         s.bar(v(x, y, -3 - t * 16), v(x * .5, 7 + (y - 7) * .5, -8 - t * 24), Y, 1.6 - t, 1 - .6 * t, i % 3 == 0 ? ICE : TAIL);
      }
   }

   /** Two iron balls on arms, that rise as it turns faster. */
   private static void governor(SculptProps s) {
      s.at(0, 0, 0, 0, 1.25);
      for (int k = 0; k < 3; k++) {
         double a = Math.PI * 2 * k / 3 + Math.PI / 2, c = Math.cos(a), n = Math.sin(a);
         s.bone("leg" + k, "root", v(c * 5, 14, n * 5));
         s.bar(v(c * 5, 14, n * 5), v(c * 12, 12, n * 12), v(-n, 0, c), 3, 2.6, VERDD);
         s.bar(v(c * 11.6, 13, n * 11.6), v(c * 14, 1, n * 14), v(-n, 0, c), 2.4, 2.4, BRASSB);
         s.disc(v(c * 11.8, 12.6, n * 11.8), v(-n, 0, c), 2, 3.4, 5, INLAY);
         s.disc(v(c * 14, .8, n * 14), Y, 2.8, 1.6, 6, BRASSD);
      }
      s.bone("body", "root", v(0, 14, 0));
      s.disc(v(0, 13, 0), Y, 7, 4, 9, VERD);
      s.disc(v(0, 16, 0), Y, 5.6, 3, 9, VERDD);
      s.ring(v(0, 13, 0), Y, 7.4, .9, 1.4, 18, INLAY, 0);
      s.box(-2.6, 12.4, 6.4, 2.6, 14, 7.8, MINT);
      s.bone("spin", "body", v(0, 17, 0));
      s.limb(v(0, 17, 0), v(0, 47, 0), 2.6, Sculpt.STEEL);
      s.disc(v(0, 46, 0), Y, 3.4, 3.4, 8, BRASSB);
      s.shard(v(0, 47, 0), v(0, 54, 0), 2.4, INLAY);
      s.bar(v(-4, 45.4, 0), v(4, 45.4, 0), Y, 2.4, 3, BRASSB);
      s.bone("collar", "spin", v(0, 24, 0));
      s.disc(v(0, 24, 0), Y, 3.8, 3, 8, BRASSB);
      s.ring(v(0, 24, 0), Y, 4.2, .8, 1, 12, INLAY, 0);
      for (int k = -1; k <= 1; k += 2) {
         String n = k < 0 ? "R" : "L";
         s.bone("arm" + n, "spin", v(k * 3.6, 45, 0));
         s.bar(v(k * 3.6, 45, 0), v(k * 3.6, 20, 0), Z, 1.8, 1.5, BRASSB);
         // what lets the ball out further than its arm is long
         s.bone("link" + n, "spin", v(k * 3.6, 45, 0));
         s.bar(v(k * 3.6, 45, 0), v(k * 3.6, 29, 0), Z, 1, 1, Sculpt.STEEL);
         s.bone("arm" + n, "spin", v(k * 3.6, 45, 0));
         s.disc(v(k * 3.6, 17, 0), Y, 5, 5, 8, Sculpt.IRON);
         s.disc(v(k * 3.6, 17, 0), X, 4.6, 5.4, 8, Sculpt.IRON);
         s.disc(v(k * 3.6, 17, 0), Z, 4.6, 5.4, 8, Sculpt.IRON);
         s.ring(v(k * 3.6, 17, 0), Y, 5.2, .7, 1.4, 14, STRAW, 0);
      }
   }

   private static void blackDisc(SculptProps s, double x, double y, double z, double[] n) {
      s.disc(v(x, y, z), n, 17, 2, 14, DARK);
      s.ring(v(x, y, z), n, 17.2, 1.2, 2.8, 36, BRASSB, 0);
      double[] u = norm(cross(Math.abs(n[1]) > .9 ? X : Y, n)), q = cross(n, u);
      // the light that stands round what hides the sun
      for (int i = 0; i < 30; i++) {
         double a = Math.PI * 2 * i / 30, l = 18.4 + 2.6 * hash(i, 1, 77) * (i % 3 == 0 ? 2 : 1);
         double[] d = v(u[0] * Math.cos(a) + q[0] * Math.sin(a), u[1] * Math.cos(a) + q[1] * Math.sin(a), u[2] * Math.cos(a) + q[2] * Math.sin(a));
         s.bar(v(x + d[0] * 17.6, y + d[1] * 17.6, z + d[2] * 17.6), v(x + d[0] * l, y + d[1] * l, z + d[2] * l), n, .8, 1.4, WHITE);
      }
      s.ring(v(x, y, z), n, 10, .6, 2.5, 28, BRASSD, 0);
   }

   /** A giant behind a black disc. */
   private static void occulter(SculptProps s) {
      s.at(0, 0, 0, 0, 1.3);
      for (int k = -1; k <= 1; k += 2) {
         String n = k < 0 ? "R" : "L";
         s.bone("leg" + n, "root", v(k * 5, 19, -1));
         s.bar(v(k * 5, 20, -1), v(k * 6, 10, 1), X, 6, 6, VERDD);
         s.disc(v(k * 6, 10, 1.6), X, 3, 6.4, 6, BRASSB);
         s.bar(v(k * 6, 10, 1), v(k * 6.4, 1, -1), X, 7, 6.4, DARK);
         s.box(k * 6.4 - 4, 0, -5, k * 6.4 + 4, 2.6, 6, BRASSD);
      }
      s.bone("body", "root", v(0, 19, -1));
      s.disc(v(0, 20, -1), Y, 7.4, 5, 8, BRASSD);
      s.disc(v(0, 27, -1.4), Y, 8.6, 10, 8, VERDD);
      s.disc(v(0, 34, -2), Y, 10.6, 7, 8, DARK);
      s.ring(v(0, 31, -1.6), Y, 10, 1, 1.6, 20, BRASSB, 0);
      s.bar(v(0, 22, -9), v(0, 38, -11), X, 7, 3, BRASSB);
      s.disc(v(0, 31, -11.4), Z, 3.4, 2, 8, MINT);
      s.ring(v(0, 31, -11.6), Z, 4.4, 1, 2.2, 14, INLAY, 0);
      s.bone("head", "body", v(0, 38, 0));
      s.disc(v(0, 40, 1), Y, 4.4, 6, 7, BRASSB);
      s.disc(v(0, 44, .6), Y, 3.2, 3, 7, VERDD);
      s.box(-3, 40.4, 4.6, 3, 41.8, 6, MINT);
      for (int k = -1; k <= 1; k += 2) {
         String n = k < 0 ? "R" : "L";
         s.bone("arm" + n, "body", v(k * 12, 35, -1));
         s.disc(v(k * 12, 36, -1), X, 5, 6, 7, BRASSB);
         s.bar(v(k * 13.4, 35, -1), v(k * 14.4, 24, 2), X, 5, 5, VERDD);
         s.bone("hand" + n, "arm" + n, v(k * 14.4, 24, 2));
         s.bar(v(k * 14.4, 24.6, 2), v(k * 12, 19, 12), X, 5.4, 5, DARK);
         s.box(k * 12 - 3, 16, 11, k * 12 + 3, 21, 16, BRASSD);
      }
      s.bone("disc", "root", v(0, 24, 16));
      blackDisc(s, 0, 24, 16, Z);
   }

   // ---------------------------------------------------------------- the Mainspring

   static double[] spiral(double r0, double r1, double turns, double t, double from) {
      double a = from + Math.PI * 2 * turns * t, r = r0 + (r1 - r0) * t;
      return v(Math.cos(a) * r, Math.sin(a) * r, 0);
   }

   /** One ribbon of blued steel, wound. He looks towards +z; about nine and a half blocks to the top of the key. */
   private static void mainspring(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      double cy = 88;
      s.bone("hip", "root", v(0, 62, -2));
      s.disc(v(0, 62, -2), X, 8, 24, 8, BRASSD);
      s.disc(v(0, 62, -2), X, 5, 30, 8, INLAY);
      for (int k = -1; k <= 1; k += 2) {
         String n = k < 0 ? "R" : "L";
         double[][] leg = {v(k * 12, 62, -2), v(k * 21, 42, 9), v(k * 22, 22, -9), v(k * 23, 4, 2)};
         String[] bone = {"thigh" + n, "shin" + n, "foot" + n};
         for (int i = 0; i < 3; i++) {
            s.bone(bone[i], i == 0 ? "root" : bone[i - 1], leg[i]);
            for (int l = 0; l < 4; l++) {
               double o = l * 2 - 3, h = .06 * l;
               double[] a = v(leg[i][0], leg[i][1], leg[i][2] + o), b = v(leg[i + 1][0], leg[i + 1][1], leg[i + 1][2] + o);
               s.bar(mix(a, b, -.04 + h), mix(a, b, 1.04 - h), X, 11 - l * .8, 1.9, l % 2 == 0 ? BLUED : l == 1 ? TEMPER : BLUEL);
            }
            if (i > 0) {
               s.box(leg[i][0] - 5.4, leg[i][1] - 3, leg[i][2] - 5, leg[i][0] + 5.4, leg[i][1] + 3, leg[i][2] + 6, BRASSB);
               s.disc(v(leg[i][0] + k * 5.6, leg[i][1], leg[i][2]), X, 2.4, 1.6, 6, INLAY);
            }
         }
         s.box(k * 23 - 6, 0, -5, k * 23 + 6, 5, 8, BRASSD);
         for (int j = -1; j <= 1; j++) {
            s.shard(v(k * 23 + j * 4, 3, 7), v(k * 23 + j * 5, .6, 15), 3, BRASSB);
         }
      }
      s.bone("body", "hip", v(0, 64, -2));
      s.limb(v(0, 62, -3), v(0, 70, -4), 12, BRASSD);
      s.ring(v(0, cy, -4), Z, 26, 2.6, 15, 32, BRASSB, 0);
      s.ring(v(0, cy, 4.4), Z, 26.6, 3.4, 2.4, 32, INLAY, 0);
      s.ring(v(0, cy, -12), Z, 26.6, 3.4, 2.4, 32, BRASSD, 0);
      s.disc(v(0, cy, -12), Z, 25, 1.4, 12, BRASSD);
      for (int i = 0; i < 24; i++) {
         double a = Math.PI * 2 * i / 24;
         s.bar(v(Math.cos(a) * 27, cy + Math.sin(a) * 27, -4), v(Math.cos(a) * 31, cy + Math.sin(a) * 31, -4), Z, 6, 3.6, BRASSB);
      }
      // the coil: two windings that can be drawn apart
      double[] p = null;
      int n = 150;
      s.bone("coil", "body", v(0, cy, 0));
      for (int i = 0; i <= n; i++) {
         double t = i / (double)n;
         double[] q = spiral(6.5, 24, 5.6, t, .4);
         q[1] += cy;
         q[2] = 1.5 + 5 * (1 - t) * (1 - t);
         if (p != null) {
            s.bone(i < 62 ? "coil" : "coilB", "body", v(0, cy, 0));
            s.bar(p, q, Z, 11, 1.1, i % 9 < 2 ? BLUEL : t < .3 ? TEMPER : BLUED);
         }
         p = q;
      }
      s.bone("core", "body", v(0, cy, 8));
      s.disc(v(0, cy, 4), Z, 5.6, 12, 8, STRAW);
      s.box(-3.2, cy - 3.2, 8, 3.2, cy + 3.2, 13, WHITE);
      s.bone("flare", "body", v(0, cy, 12));
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12;
         s.shard(v(Math.cos(a) * 4, cy + Math.sin(a) * 4, 12), v(Math.cos(a) * (12 + i % 2 * 7), cy + Math.sin(a) * (12 + i % 2 * 7), 13), 1.6, WHITE);
      }
      s.bone("body", "hip", null);
      for (int k = -1; k <= 1; k += 2) {
         s.bone(k < 0 ? "mantleR" : "mantleL", "body", v(k * 22, cy + 16, -4));
         for (int l = 0; l < 4; l++) {
            s.bar(v(k * (17 + l * 2), cy + 27 + l * 1.8 - (l == 3 ? 3 : 0), -13 + l * 2), v(k * (39 + l), cy + 14 - l * 3, -9 + l * 2), Z, 17 - l * 2.6, 2, l % 2 == 0 ? BLUED : TEMPER);
         }
         s.disc(v(k * 27, cy + 19, -3), v(1, .3 * k, 0), 9, 9, 8, BRASSB);
         s.disc(v(k * 31.8, cy + 20.4, -3), v(1, .3 * k, 0), 6, 2, 8, INLAY);
      }
      s.bone("head", "body", v(0, cy + 30, 0));
      for (int i = 0; i < 4; i++) {
         s.disc(v(0, cy + 27 + i * 2.6, -1 + i * 1.6), v(0, 1, .4), 5.6 - i * .4, 1.5, 7, i % 2 == 0 ? BLUED : TEMPER);
      }
      s.bar(v(0, cy + 43, -3), v(0, cy + 35, 17), X, 12, 11, BLUED);
      s.bar(v(0, cy + 47.6, -4), v(0, cy + 38, 20), X, 9, 3, BLUEL);
      s.bar(v(0, cy + 37, 2), v(0, cy + 31, 14), X, 8.6, 4, TEMPER);
      s.bar(v(0, cy + 41, 18.4), v(0, cy + 34.6, 19.4), X, 2.2, 2, WHITE);
      for (int k = -1; k <= 1; k += 2) {
         s.bar(v(k * 6.4, cy + 44, 0), v(k * 6.4, cy + 36.6, 15), X, 1.4, 6, BRASSB);
      }
      s.bone("crest", "head", v(0, cy + 45, -4));
      s.ring(v(0, cy + 45, -4), X, 9.4, 2, 2.4, 16, BRASSB, 0);
      for (int i = 0; i < 14; i++) {
         double a = Math.PI * 2 * i / 14;
         s.shard(v(0, cy + 45 + Math.cos(a) * 10, -4 + Math.sin(a) * 10), v(0, cy + 45 + Math.cos(a + .3) * 15, -4 + Math.sin(a + .3) * 15), 2.6, INLAY);
      }
      key(s, cy);
      arms(s, cy);
   }

   /** Two long leaves of open brass, never level. */
   private static void key(SculptProps s, double cy) {
      s.bone("key", "body", v(0, cy + 6, -26));
      s.limb(v(0, cy + 6, -11), v(0, cy + 6, -26), 5, BRASSD);
      s.disc(v(0, cy + 6, -26), Z, 6, 4, 8, INLAY);
      double tilt = Math.toRadians(56), c = Math.cos(tilt), n = Math.sin(tilt);
      double[][] leaf = {{5, -3}, {15, -13}, {32, -17}, {50, -12}, {66, 0}, {50, 12}, {32, 17}, {15, 13}, {5, 3}};
      for (int k = -1; k <= 1; k += 2) {
         for (int i = 0; i + 1 < leaf.length; i++) {
            double[] e = v(k * (leaf[i][0] * -c - leaf[i][1] * n), cy + 6 + k * (leaf[i][0] * n - leaf[i][1] * c), -26),
               f = v(k * (leaf[i + 1][0] * -c - leaf[i + 1][1] * n), cy + 6 + k * (leaf[i + 1][0] * n - leaf[i + 1][1] * c), -26);
            s.bar(mix(e, f, -.05), mix(e, f, 1.05), Z, 5, 6.4, BRASSB);
            s.bar(mix(e, f, -.02), mix(e, f, 1.02), Z, 6.4, 1.6, INLAY);
         }
         for (int i = 0; i < 3; i++) {
            double u = 20 + i * 13, h = 11 - i * 2.4;
            s.limb(v(k * (u * -c + h * n), cy + 6 + k * (u * n + h * c), -26), v(k * (u * -c - h * n), cy + 6 + k * (u * n - h * c), -26), 2.2, BRASSD);
         }
      }
   }

   private static void arms(SculptProps s, double cy) {
      // his right: the ribbon let out, ending in the hook that once held it to the barrel
      double[][] arm = {v(-31, cy + 19, -2), v(-47, cy + 10, 6), v(-55, cy - 10, 17), v(-52, cy - 30, 28), v(-38, cy - 44, 38), v(-20, cy - 48, 47), v(-4, cy - 41, 54), v(6, cy - 27, 58), v(6, cy - 13, 58), v(-2, cy - 5, 57)};
      for (int i = 0; i + 1 < arm.length; i++) {
         String bone = i < 2 ? "armR" : i < 4 ? "foreR" : "hookR";
         s.bone(bone, i < 2 ? "body" : i < 4 ? "armR" : "foreR", arm[i < 2 ? 0 : i < 4 ? 2 : 4]);
         for (int k = 0; k < 3; k++) {
            double[] f = v(.2, .25, 1), a = mix(arm[i], arm[i + 1], k / 3.0), b = mix(arm[i], arm[i + 1], (k + 1.12) / 3.0);
            s.bar(a, b, f, 10 - i * .35, 1.8, (i * 3 + k) % 5 == 0 ? BLUEL : BLUED);
            s.bar(v(a[0] + .3, a[1] + 1.2, a[2] + 1), v(b[0] + .3, b[1] + 1.2, b[2] + 1), f, 9.4 - i * .35, .5, STRAW);
         }
      }
      s.shard(arm[9], v(-15, cy - 7, 54), 4.4, BLUEL);
      // his left: still coiled, held like a whip
      double[][] l = {v(31, cy + 19, -2), v(46, cy + 6, 3), v(49, cy - 13, 11)};
      for (int i = 0; i < 2; i++) {
         s.bone(i == 0 ? "armL" : "foreL", i == 0 ? "body" : "armL", l[i]);
         for (int k = 0; k < 3; k++) {
            s.bar(v(l[i][0] + k * 1.7, l[i][1], l[i][2] + k), v(l[i + 1][0] + k * 1.7, l[i + 1][1], l[i + 1][2] + k), Z, 8, 1.2, k == 1 ? TEMPER : BLUED);
         }
      }
      s.disc(v(48, cy + 5, 4), X, 4.6, 9, 7, BRASSB);
      s.bone("whip", "foreL", v(50, cy - 13, 13));
      double[] p = null;
      for (int i = 0; i <= 80; i++) {
         double[] q = spiral(3, 16, 3.4, i / 80.0, 1.7);
         q = v(50 + i * .05, cy - 29 + q[1], 13 + q[0]);
         if (p != null) {
            s.bar(p, q, X, 9, 1.1, i % 7 < 2 ? BLUEL : BLUED);
         }
         p = q;
      }
      s.disc(v(50, cy - 29, 13), X, 3.4, 11, 7, BRASSB);
      // let right out: one block long, straight ahead, drawn as long as it is needed
      s.bone("long", "root", v(0, 11, 0));
      for (int i = 0; i < 8; i++) {
         s.box(-.7, 6.4, i * 2, .7, 15.6, i * 2 + 2.04, i % 4 == 1 ? BLUEL : BLUED);
         s.box(-.9, 14.4, i * 2, .9, 15.4, i * 2 + 2.04, STRAW);
      }
      s.bone("tip", "root", v(0, 11, 0));
      s.bar(v(0, 11, -6), v(5, 11, 4), Y, 9, 2, BLUEL);
      s.bar(v(5, 11, 3.6), v(-1, 11, 11), Y, 8, 2, BLUEL);
      s.shard(v(-1, 11, 10), v(-9, 11, 6), 5, WARN);
   }
}
