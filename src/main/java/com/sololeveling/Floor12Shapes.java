package com.sololeveling;

import static com.sololeveling.Sculpt.v;

/**
 * What lives on floor 12 and the things that come and go in its fight, carved (docs/floors/12-frozen-reservoir.md, 5 and
 * 6). All in blocks, looking south. Limbs are bones of length one along z from the origin: the art lays each from joint to
 * joint, so that feet stay planted and hands stay where they lie.
 */
final class Floor12Shapes {
   static final Sculpt.Mat CLEAR = Sculpt.mat(Sculpt.CRYSTAL, .08, 0, 0x9cc4dc, 0x86b0cc, 0xb6d8ea), DARK = Sculpt.mat(Sculpt.CRYSTAL, .04, 0, 0x2a4252, 0x223746, 0x365364), RIME = Sculpt.mat(Sculpt.ROCK, .05, 0, 0xdfeaf2, 0xd0dfea, 0xeef5fa),
      SNOW = Sculpt.mat(Sculpt.ROCK, 0, 0, 0xe6edf3, 0xd9e3ec, 0xf1f6fa), WHITE = Sculpt.mat(Sculpt.GLOW, .7, 0, 0xdcecf6), THREAD = Sculpt.mat(Sculpt.GLOW, 2, 0, 0xf4fbff), FAINT = Sculpt.mat(Sculpt.GLOW, .6, 0, 0x9fc3da),
      ORANGE = Sculpt.mat(Sculpt.GLOW, 3, 0, 0xff9a3c), GOLD = Sculpt.mat(Sculpt.GLOW, 5, 0, 0xffd98a), NIGHT = Sculpt.mat(Sculpt.GLOW, 1, 0, 0xb87f35), WATER = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x05090d, 0x070c11, 0x04070a),
      RIPPLE = Sculpt.mat(Sculpt.GLOW, .6, 0, 0x4a6e86), CANVAS = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x6d7072, 0x65686a, 0x75787a), ROPE = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x9a8a68, 0x8b7c5c, 0xaa9a77),
      FLESH = Sculpt.mat(Sculpt.CLOTH, .14, 0, 0xc6d4ce, 0xc1d0ca, 0xccd9d3), DEEPER = Sculpt.mat(Sculpt.CLOTH, .1, 0, 0x93aca8, 0x8da6a2, 0x99b1ad), LACE = Sculpt.mat(Sculpt.CLOTH, .2, 0, 0xebf2ef, 0xe5edea, 0xf1f7f4),
      EDGE = Sculpt.mat(Sculpt.GLOW, .6, 0, 0xd9b777), LID = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x56706e, 0x4d6664), SHEET = Sculpt.mat(Sculpt.CLOTH, .1, 0, 0xd8d6d0, 0xcac8c2, 0xe4e2dd),
      ENAMEL = Sculpt.mat(Sculpt.METAL, 0, 0, 0x2c5a48, 0x265040, 0x336652);

   private Floor12Shapes() {
   }

   static void make(String name, SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      switch (name) {
         case "skimmer" -> skimmer(s);
         case "pendant" -> pendant(s, false);
         case "hung" -> pendant(s, true);
         case "burden" -> burden(s);
         case "tender" -> tender(s);
         case "below" -> below(s);
         case "hand" -> {
            s.bone("wrist", "root", v(0, 0, 0));
            hand(s, "", "wrist", 1);
            limb(s, "arm", .34, FLESH, DEEPER);
         }
         case "pane" -> pane(s);
         case "line" -> line(s);
         case "drop" -> {
            s.bone("ice", "root", v(0, 0, 0));
            s.shard(v(0, 1.5, 0), v(0, 0, 0), .3, CLEAR);
            s.shard(v(.1, 1.45, .06), v(.2, .6, .1), .16, RIME);
            for (int i = 0; i < 6; i++) {
               s.bone("b" + i, "root", v(0, .1, 0));
               s.shard(v(0, 0, 0), v(.05, .5 + .3 * Sculpt.hash(i, 4, 1), 0), .14, i % 2 == 0 ? CLEAR : RIME);
            }
         }
         case "print" -> {
            // a wet hand's mark
            s.disc(v(0, .012, 0), v(0, 1, 0), .62, .02, 6, FAINT);
            for (int i = 0; i < 5; i++) {
               double a = Math.toRadians(-50 + i * 25);
               s.bar(v(Math.sin(a) * .6, .014, Math.cos(a) * .6), v(Math.sin(a) * 1.25, .014, Math.cos(a) * 1.25), v(1, 0, 0), .2, .02, FAINT);
            }
         }
         case "lamp" -> lamp(s);
         case "sheet" -> sheet(s);
         case "curtains" -> curtains(s);
         case "afloat" -> afloat(s);
         case "hall" -> Floor12Hall.make(s);
         default -> {
         }
      }
   }

   /** One length of a limb, a block long: two overlapping faces and a knob at its joint. */
   static void limb(SculptProps s, String bone, double wide, Sculpt.Mat m, Sculpt.Mat core) {
      s.bone(bone, "root", v(0, 0, 0));
      s.box(-wide / 2, -wide / 2, 0, wide / 2, wide / 2, .56, m);
      s.box(-wide * .4, -wide * .4, .5, wide * .4, wide * .4, 1, m);
      s.box(-wide * .56, -wide * .3, .06, wide * .56, wide * .3, .42, core);
      s.box(-wide * .3, -wide * .54, .1, wide * .3, wide * .54, .8, core);
   }

   // ---------------------------------------------------------------- Skimmer

   private static void skimmer(SculptProps s) {
      s.bone("body", "root", v(0, .9, 0));
      s.shard(v(0, .9, -.2), v(0, .84, 1.15), .3, CLEAR);
      s.shard(v(0, .92, .2), v(0, 1.06, -1.35), .26, CLEAR);
      s.bar(v(0, .9, -1.1), v(0, .88, .95), v(1, 0, 0), .05, .36, THREAD);
      s.bar(v(0, 1.05, -.5), v(0, 1.03, .5), v(1, 0, 0), .16, .1, RIME);
      s.shard(v(.05, 1.02, -.3), v(.2, 1.42, -.75), .11, CLEAR);
      s.shard(v(-.05, 1.02, -.3), v(-.2, 1.42, -.75), .11, CLEAR);
      s.shard(v(0, 1.02, .05), v(0, 1.36, -.3), .12, DARK);
      s.bone("head", "body", v(0, .88, .8));
      s.box(-.15, .76, .74, .15, 1, 1.02, DARK);
      s.shard(v(.08, .86, 1), v(.13, .7, 1.42), .07, CLEAR);
      s.shard(v(-.08, .86, 1), v(-.13, .7, 1.42), .07, CLEAR);
      s.box(.09, .88, .92, .17, .96, 1.045, THREAD);
      s.box(-.17, .88, .92, -.09, .96, 1.045, THREAD);
      for (int i = 0; i < 4; i++) {
         s.bone("u" + i, "root", v(0, 0, 0));
         s.box(-.07, -.07, 0, .07, .07, .7, CLEAR);
         s.box(-.05, -.05, .6, .05, .05, 1, RIME);
         s.bone("k" + i, "root", v(0, 0, 0));
         s.box(-.09, -.09, -.1, .09, .09, .1, DARK);
         s.shard(v(0, .04, 0), v(0, .3, -.08), .09, CLEAR);
         s.bone("l" + i, "root", v(0, 0, 0));
         s.box(-.055, -.055, 0, .055, .055, .6, CLEAR);
         s.box(-.035, -.035, .5, .035, .035, 1, CLEAR);
         // a long skate, curled up in front
         s.bone("s" + i, "root", v(0, 0, 0));
         s.box(-.03, .0, -.55, .03, .09, .45, RIME);
         s.box(-.045, .07, -.4, .045, .13, .3, DARK);
         s.bar(v(0, .04, .42), v(0, .22, .68), v(1, 0, 0), .05, .06, RIME);
      }
      s.bone("aim", "root", v(0, .03, 1));
      for (int i = 0; i < 12; i++) {
         s.box(-.05, .02, 1 + i * .8, .05, .045, 1.56 + i * .8, WHITE);
      }
      // what its spray will reach: 4.4 out, fifty-five degrees to each side
      s.bone("fan", "root", v(0, 0, 0));
      for (int i = -5; i < 5; i++) {
         double a = Math.toRadians(i * 11), b = Math.toRadians(i * 11 + 11);
         s.bar(v(Math.sin(a) * 4.4, .03, Math.cos(a) * 4.4), v(Math.sin(b) * 4.4, .03, Math.cos(b) * 4.4), v(0, 1, 0), .02, .1, WHITE);
         s.bar(v(Math.sin(a) * 2.6, .03, Math.cos(a) * 2.6), v(Math.sin(b) * 2.6, .03, Math.cos(b) * 2.6), v(0, 1, 0), .02, .05, FAINT);
      }
      for (int e = -1; e <= 1; e += 2) {
         double a = Math.toRadians(55) * e;
         s.bar(v(Math.sin(a) * 1.2, .03, Math.cos(a) * 1.2), v(Math.sin(a) * 4.4, .03, Math.cos(a) * 4.4), v(0, 0, 1), .1, .02, WHITE);
      }
   }

   private static void line(SculptProps s) {
      // a block long from its place to the south, drawn out as far as it was cut
      s.bone("cut", "root", v(0, 0, 0));
      for (int e = -1; e <= 1; e += 2) {
         s.box(e * .62 - .035, .012, 0, e * .62 + .035, .035, 1, WHITE);
         s.box(e * .74 - .015, .008, .02, e * .74 + .015, .025, .97, FAINT);
      }
      for (int i = 0; i < 10; i++) {
         s.bone("c" + i, "root", v(0, 0, 0));
         double e = (i & 1) == 0 ? .62 : -.62, l = .15 + .3 * Sculpt.hash(i, 1, 4);
         s.bar(v(e, .02, 0), v(e + Math.signum(e) * l, .02, .2), v(0, 0, 1), .05, .02, WHITE);
      }
   }

   // ---------------------------------------------------------------- Pendant

   private static void pendant(SculptProps s, boolean hung) {
      s.bone("cone", "root", v(0, 2.7, 0));
      double[] top = v(0, 3.3, 0);
      for (int i = 0; i < 8; i++) {
         // eight lengths, each turned a little on the last: it tapers and twists as ice does
         double a = i * .39, y = 3.3 - i * .4, w = .86 * Math.pow(1 - i / 8.6, 1.15);
         s.bar(v(0, y, 0), v(0, y - .48, 0), v(Math.cos(a), 0, Math.sin(a)), w, w, i % 3 == 2 ? DARK : CLEAR);
      }
      s.shard(v(.24, 3.1, .12), v(.14, 1.2, .06), .34, RIME);
      s.shard(v(-.2, 3.1, -.08), v(-.14, 1.5, -.05), .34, DARK);
      s.shard(v(.02, 3.1, -.24), v(0, 1.6, -.1), .36, RIME);
      s.bar(v(0, 2.7, .34), v(0, 1.2, .2), v(1, 0, 0), .07, .1, THREAD);
      s.disc(v(0, 3.1, 0), v(0, 1, 0), .74, .22, 6, DARK);
      s.ring(v(0, 3.24, 0), v(0, 1, 0), .7, .12, .16, 12, RIME, 0);
      s.disc(v(0, 3.38, 0), v(0, 1, 0), .5, .2, 5, CLEAR);
      s.shard(v(0, 3.4, 0), v(.05, 3.95, .03), .3, RIME);
      s.bone("tip", "cone", v(0, 1, 0));
      s.shard(v(0, .9, 0), v(0, -.02, 0), .2, WHITE);
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10, x = Math.cos(a) * .74, z = Math.sin(a) * .74, l = .5 + .55 * Sculpt.hash(i, 3, 9);
         s.bone("d" + i, "cone", v(x, 3.05, z));
         s.shard(v(x, 3.08, z), v(x * 1.04, 3.05 - l, z * 1.04), .17, (i & 1) == 0 ? CLEAR : RIME);
      }
      for (int i = 0; i < 3; i++) {
         limb(s, "t" + i, .19, CLEAR, RIME);
         s.bone("k" + i, "root", v(0, 0, 0));
         s.box(-.15, -.15, -.15, .15, .15, .15, DARK);
         s.shard(v(0, .1, 0), v(0, .55, -.12), .15, CLEAR);
         s.bone("l" + i, "root", v(0, 0, 0));
         s.box(-.08, -.08, 0, .08, .08, .55, CLEAR);
         s.box(-.055, -.055, .45, .055, .055, .85, RIME);
         s.box(-.03, -.03, .8, .03, .03, 1, THREAD);
      }
      if (hung) {
         s.bone("stem", "root", v(0, 4, 0));
         s.shard(v(0, 8.6, 0), v(0, 3.3, 0), .5, CLEAR);
         s.shard(v(.2, 8.6, .1), v(.3, 5.4, .1), .3, RIME);
      } else {
         // the thread it goes up by, one block of it
         s.bone("thread", "root", v(0, 3.9, 0));
         s.box(-.045, 3.9, -.045, .045, 4.9, .045, CLEAR);
         s.box(-.015, 3.9, -.07, .015, 4.9, .07, THREAD);
         // the two halves it splits into
         for (int e = -1; e <= 1; e += 2) {
            s.bone(e < 0 ? "halfL" : "halfR", "root", v(0, 0, 0));
            s.bar(v(e * .24, 1.3, 0), v(e * .26, 3.3, 0), v(1, 0, 0), .46, .84, CLEAR);
            s.bar(v(e * .1, .02, 0), v(e * .2, 1.4, 0), v(1, 0, 0), .22, .46, CLEAR);
            s.box(e * .02 - .02, .3, -.2, e * .02 + .02, 3.2, .2, WHITE);
            s.bar(v(e * .42, 2.9, 0), v(e * .42, 3.2, 0), v(1, 0, 0), .66, 1.2, DARK);
            s.shard(v(e * .7, 3, .3), v(e * .74, 2.2, .3), .18, RIME);
            s.shard(v(e * .7, 3, -.3), v(e * .74, 2.4, -.3), .18, RIME);
         }
      }
   }

   // ---------------------------------------------------------------- Burden

   /** The block of lake ice: thick clear edges, and through its sides the lamp that was sawn out with it. */
   private static void block(SculptProps s) {
      s.bone("block", "root", v(0, 2.2, 0));
      double y0 = 2.2, y1 = 4.2;
      for (int a = -1; a <= 1; a += 2) {
         for (int b = -1; b <= 1; b += 2) {
            s.box(a * 1.3 - .22, y0 + .02, b * 1.3 - .22, a * 1.3 + .22, y1 - .02, b * 1.3 + .22, DARK);
            s.box(-1.12, (a < 0 ? y0 : y1 - .3), b * 1.31 - .17, 1.12, (a < 0 ? y0 + .3 : y1), b * 1.31 + .17, DARK);
            s.box(b * 1.31 - .17, (a < 0 ? y0 : y1 - .3) + .01, -1.12, b * 1.31 + .17, (a < 0 ? y0 + .3 : y1) - .01, 1.12, DARK);
         }
         // flaws that run through it
         s.bar(v(a * 1.36, 2.5, -.9), v(a * 1.4, 3.9, .1), v(0, 0, 1), .07, .05, RIME);
         s.bar(v(a * 1.38, 3.2, -.3), v(a * 1.4, 2.6, .8), v(0, 0, 1), .05, .05, CLEAR);
         s.bar(v(-.8, 2.6, a * 1.38), v(.1, 3.8, a * 1.4), v(1, 0, 0), .06, .05, RIME);
         s.bar(v(-.2, 3.3, a * 1.4), v(.95, 2.7, a * 1.38), v(1, 0, 0), .05, .05, CLEAR);
      }
      s.box(-1.2, y0 + .05, -1.2, 1.2, y0 + .22, 1.2, DARK);
      // its top, with the saw's marks, in two halves
      for (int e = -1; e <= 1; e += 2) {
         s.bone(e < 0 ? "topL" : "topR", "block", v(e * 1.4, 4.05, 0));
         s.box(Math.min(e * .03, e * 1.2), 3.98, -1.2, Math.max(e * .03, e * 1.2), 4.14, 1.2, DARK);
         s.box(e * .7 - .45, 4.13, -1.36, e * .7 + .45, 4.26, .2 * e + .4, SNOW);
         for (int i = 0; i < 4; i++) {
            s.box(e * .25 + e * i * .25 - .02, 4.12, -1.1, e * .25 + e * i * .25 + .02, 4.16, 1.1, RIME);
         }
      }
      s.bone("lamp", "block", v(0, 3.95, 0));
      s.limb(v(0, 3.6, 0), v(0, 4, 0), .08, Sculpt.OLDBRASS);
      s.disc(v(0, 3.56, 0), v(0, 1, 0), .3, .12, 6, Sculpt.BRASS);
      s.disc(v(0, 3.43, 0), v(0, 1, 0), .62, .14, 7, ENAMEL);
      s.ring(v(0, 3.34, 0), v(0, 1, 0), .66, .06, .08, 14, Sculpt.BRASS, 0);
      s.bone("glow", "lamp", v(0, 3.1, 0));
      s.disc(v(0, 3.16, 0), v(0, 1, 0), .4, .3, 6, Sculpt.LAMP);
      s.disc(v(0, 2.96, 0), v(0, 1, 0), .28, .2, 6, GOLD);
      for (int i = 0; i < 9; i++) {
         double a = i * 2.4, r = .55 + .4 * Sculpt.hash(i, 5, 5);
         double[] c = v(Math.cos(a) * r, 2.55 + 1.2 * Sculpt.hash(i, 5, 6), Math.sin(a) * r);
         s.box(c[0] - .035, c[1] - .035, c[2] - .035, c[0] + .035, c[1] + .035, c[2] + .035, GOLD);
      }
      // light leaking out, once it is split
      s.bone("leak", "block", v(0, 4.1, 0));
      s.box(-.05, 3.4, -1.32, .05, 4.18, 1.32, GOLD);
      s.bar(v(0, 3.9, 1.36), v(.2, 2.6, 1.4), v(1, 0, 0), .07, .06, GOLD);
      s.bar(v(0, 3.9, -1.36), v(-.25, 2.5, -1.4), v(1, 0, 0), .07, .06, GOLD);
   }

   private static void burden(SculptProps s) {
      block(s);
      s.bone("body", "root", v(0, 1.4, 0));
      // bent flat under it: canvas in folds, a hump of shoulders, no head to be seen
      s.box(-1.12, 1.1, -1.05, 1.12, 1.95, .85, CANVAS);
      s.box(-1.24, 1.32, -.7, 1.24, 1.86, .95, CANVAS);
      s.box(-.85, 1.02, .7, .85, 1.7, 1.28, CANVAS);
      s.box(-.55, 1.12, 1.2, .55, 1.5, 1.46, Sculpt.COAT);
      s.box(-.95, .92, -1.2, .95, 1.6, -.6, CANVAS);
      s.box(-1, 1.94, -.9, 1, 2.2, .8, Sculpt.LEATHER);
      for (int i = 0; i < 9; i++) {
         double x = -1.12 + i * .28, l = .45 + .3 * Sculpt.hash(i, 2, 2);
         s.bar(v(x, 1.3, .98 - .1 * (i & 1)), v(x * 1.06, 1.3 - l, 1.08), v(1, 0, 0), .25, .07, i % 3 == 1 ? Sculpt.COAT : CANVAS);
         s.bar(v(x, 1.2, -1.14), v(x * 1.06, 1.2 - l, -1.3), v(1, 0, 0), .25, .07, i % 3 == 0 ? Sculpt.COAT : CANVAS);
      }
      for (int e = -1; e <= 1; e += 2) {
         for (int i = 0; i < 6; i++) {
            double z = -.85 + i * .33;
            s.bar(v(e * 1.2, 1.4, z), v(e * 1.32, .8 - .15 * (i & 1), z), v(0, 0, 1), .3, .07, CANVAS);
         }
         s.limb(v(e * .55, 1.92, -1.12), v(e * .5, 1.9, 1.02), .13, ROPE);
         s.limb(v(e * 1.28, 1.62, -.9), v(e * 1.28, 1.6, .95), .11, ROPE);
         s.disc(v(e * 1.3, 1.62, .1), v(1, 0, 0), .16, .12, 5, Sculpt.IRON);
      }
      s.limb(v(-1.24, 1.55, 1.0), v(1.24, 1.5, 1.0), .12, ROPE);
      // ropes over the block
      s.bone("ropes", "block", v(0, 2.2, 0));
      for (int e = -1; e <= 1; e += 2) {
         s.limb(v(e * .72, 2, 1.58), v(e * .72, 4.28, 1.56), .1, ROPE);
         s.limb(v(e * .72, 2, -1.58), v(e * .72, 4.28, -1.56), .1, ROPE);
         s.limb(v(e * .72, 4.3, -1.6), v(e * .72, 4.3, 1.6), .1, ROPE);
         s.box(e * .72 - .1, 3.1, 1.52, e * .72 + .1, 3.32, 1.68, ROPE);
      }
      for (int i = 0; i < 4; i++) {
         double x = (i & 1) == 0 ? -.72 : .72, z = i < 2 ? .62 : -.66;
         s.bone("g" + i, "root", v(x, 1.2, z));
         s.box(x - .27, .45, z - .28, x + .27, 1.3, z + .28, CANVAS);
         s.box(x - .22, .1, z - .24, x + .22, .55, z + .26, Sculpt.COAT);
         s.box(x - .3, .02, z - .26, x + .3, .2, z + .4, Sculpt.LEATHER);
         s.box(x - .29, .5, z - .3, x + .29, .6, z + .3, ROPE);
      }
      for (int e = -1; e <= 1; e += 2) {
         String q = e < 0 ? "R" : "L";
         limb(s, "u" + q, .5, CANVAS, Sculpt.COAT);
         limb(s, "f" + q, .36, CANVAS, ROPE);
         // ice tongs: a ring, two arms crossed on a pin, two hooked points
         s.bone("t" + q, "root", v(0, 0, 0));
         s.ring(v(0, 0, .1), v(1, 0, 0), .2, .09, .09, 8, Sculpt.IRON, 0);
         s.box(-.14, -.12, -.12, .14, .12, .1, Sculpt.LEATHER);
         s.disc(v(0, 0, .52), v(0, 1, 0), .12, .2, 5, Sculpt.STEEL);
         for (int j = -1; j <= 1; j += 2) {
            s.bone("j" + q + (j < 0 ? 0 : 1), "t" + q, v(0, 0, .52));
            s.bar(v(-j * .1, j * .02, .2), v(j * .1, j * .02, .7), v(0, 1, 0), .1, .1, Sculpt.IRON);
            s.bar(v(j * .08, j * .02, .66), v(j * .46, j * .02, 1.05), v(0, 1, 0), .1, .1, Sculpt.IRON);
            s.bar(v(j * .46, j * .02, 1), v(j * .4, j * .02, 1.42), v(0, 1, 0), .09, .09, Sculpt.IRON);
            s.shard(v(j * .42, j * .02, 1.36), v(j * .1, j * .02, 1.62), .09, Sculpt.STEEL);
         }
      }
      s.bone("lane", "root", v(0, 0, 1.4));
      for (int e = -1; e <= 1; e += 2) {
         s.box(e * 1.5 - .05, .02, 1.5, e * 1.5 + .05, .045, 11, WHITE);
         for (int i = 0; i < 6; i++) {
            s.bar(v(e * 1.1, .025, 2 + i * 1.6), v(0, .025, 2.8 + i * 1.6), v(0, 0, 1), .1, .02, WHITE);
         }
      }
   }

   // ---------------------------------------------------------------- the Tender

   /** A broad soft hand, its wrist at the origin, laid palm down along z: 1.9 across. */
   static void hand(SculptProps s, String id, String wrist, double k) {
      s.box(-.42 * k, -.1 * k, -.12 * k, .42 * k, .12 * k, .5 * k, FLESH);
      s.box(-.62 * k, -.08 * k, .3 * k, .62 * k, .11 * k, 1.05 * k, FLESH);
      s.box(-.5 * k, -.1 * k, .22 * k, .5 * k, .02 * k, .98 * k, DEEPER);
      s.box(-.3 * k, .1 * k, .2 * k, .3 * k, .16 * k, .9 * k, LACE);
      s.bone("c" + id, wrist, v(0, .02 * k, 1 * k));
      for (int i = 0; i < 4; i++) {
         double x = (-.48 + i * .32) * k, l = (i == 0 || i == 3 ? .72 : .95) * k, o = (i - 1.5) * .12 * k;
         s.bar(v(x, .02 * k, .98 * k), v(x + o, .03 * k, 1 * k + l * .62), v(1, 0, 0), .26 * k, .19 * k, FLESH);
         s.bar(v(x + o * .95, .025 * k, .95 * k + l * .6), v(x + o * 1.7, .01 * k, 1 * k + l), v(1, 0, 0), .2 * k, .15 * k, FLESH);
         s.box(x + o * .5 - .06 * k, .1 * k, 1.05 * k, x + o * .5 + .06 * k, .13 * k, 1.35 * k, DEEPER);
      }
      s.bone("h" + id, wrist, v(.5 * k, 0, .35 * k));
      s.bar(v(.5 * k, .0, .35 * k), v(.98 * k, .02 * k, .78 * k), v(0, 0, 1), .27 * k, .18 * k, FLESH);
      s.bar(v(.95 * k, .015 * k, .74 * k), v(1.12 * k, 0, 1.15 * k), v(1, 0, 0), .2 * k, .14 * k, FLESH);
      s.bone(wrist, "", null);
   }

   /** The head at the origin, looking along z: a smooth kind face, eyes shut, in a stiff pleated frill. */
   private static void face(SculptProps s, String bone, double y, double z) {
      s.box(-.44, y - .5, z - .5, .44, y + .52, z + .28, FLESH);
      s.box(-.36, y - .62, z - .4, .36, y + .62, z + .34, FLESH);
      s.box(-.28, y - .7, z - .3, .28, y - .4, z + .3, FLESH);
      s.box(-.5, y - .3, z - .45, .5, y + .36, z + .16, FLESH);
      // brow, nose, and two lids quite closed
      s.box(-.3, y + .22, z + .3, .3, y + .4, z + .38, FLESH);
      s.box(-.055, y - .2, z + .3, .055, y + .16, z + .43, FLESH);
      s.box(-.08, y - .22, z + .3, .08, y - .14, z + .45, FLESH);
      for (int e = -1; e <= 1; e += 2) {
         s.box(e * .2 - .11, y + .0, z + .3, e * .2 + .11, y + .13, z + .385, FLESH);
         s.bar(v(e * .09, y + .03, z + .38), v(e * .2, y - .005, z + .395), v(0, 0, 1), .03, .03, LID);
         s.bar(v(e * .2, y - .005, z + .395), v(e * .31, y + .03, z + .375), v(0, 0, 1), .03, .03, LID);
      }
      s.bar(v(-.12, y - .39, z + .345), v(0, y - .41, z + .355), v(0, 0, 1), .03, .03, LID);
      s.bar(v(0, y - .41, z + .355), v(.12, y - .39, z + .345), v(0, 0, 1), .03, .03, LID);
      // the cap and its band
      s.box(-.4, y + .5, z - .42, .4, y + .8, z + .16, LACE);
      s.box(-.42, y + .5, z + .1, .42, y + .66, z + .24, LACE);
      s.box(-.05, y + .54, z + .235, .05, y + .63, z + .255, EDGE);
      s.bone(bone + "frill", bone, v(0, y, z - .1));
      for (int i = 0; i < 26; i++) {
         double a = Math.PI * 2 * i / 26, c = Math.sin(a), q = Math.cos(a), in = .52, out = (i & 1) == 0 ? 1.18 : 1.04, back = (i & 1) == 0 ? -.05 : .16;
         s.bar(v(c * in, y + q * in * 1.12, z - .12), v(c * out, y + q * out * 1.08, z - .2 + back), v(q, -c, 0), .3, .05, LACE);
         s.bar(v(c * (out - .03), y + q * (out - .03) * 1.08, z - .2 + back), v(c * (out + .05), y + q * (out + .05) * 1.08, z - .2 + back), v(q, -c, 0), .26, .06, EDGE);
      }
      s.bone(bone, "", null);
   }

   private static void arm(SculptProps s, String id, double k) {
      limb(s, "u" + id, .3 * k + .06, FLESH, DEEPER);
      s.box(-.08 * k, -.24 * k, .1, .08 * k, -.1 * k, .95, LACE);
      s.bone("e" + id, "root", v(0, 0, 0));
      s.box(-.17 * k, -.17 * k, -.17 * k, .17 * k, .17 * k, .17 * k, FLESH);
      s.box(-.12 * k, -.2 * k, -.2 * k, .12 * k, .2 * k, .2 * k, DEEPER);
      limb(s, "f" + id, .24 * k + .04, FLESH, DEEPER);
      // a stiff cuff
      s.box(-.24 * k, -.2 * k, .86, .24 * k, .2 * k, .95, LACE);
      s.bone("w" + id, "root", v(0, 0, 0));
      hand(s, id, "w" + id, k);
   }

   private static void tender(SculptProps s) {
      s.bone("t0", "root", v(0, -1, 0));
      s.box(-.95, -2.4, -.62, .95, .5, .5, FLESH);
      s.box(-1.1, -2.4, -.4, 1.1, .3, .3, DEEPER);
      for (int i = 0; i < 16; i++) {
         // the skirt spreads on the water
         double a = Math.PI * 2 * i / 16;
         s.bar(v(Math.sin(a) * .9, .34, Math.cos(a) * .6), v(Math.sin(a) * 1.75, -.28, Math.cos(a) * 1.4), v(Math.cos(a), 0, -Math.sin(a)), .52, .05, (i & 1) == 0 ? LACE : FLESH);
      }
      s.bone("t1", "t0", v(0, .4, 0));
      s.box(-.82, .3, -.52, .82, 1.8, .42, FLESH);
      s.box(-.92, .5, -.34, .92, 1.6, .24, DEEPER);
      s.box(-.5, .2, .38, .5, 1.75, .5, LACE);
      s.box(-.56, 1.6, .36, .56, 1.76, .53, EDGE);
      s.bone("t2", "t1", v(0, 1.7, 0));
      s.box(-.72, 1.6, -.5, .72, 3, .4, FLESH);
      s.box(-.95, 2.3, -.42, .95, 3.05, .3, FLESH);
      s.box(-.42, 1.72, .36, .42, 2.95, .47, LACE);
      for (int i = 0; i < 4; i++) {
         s.box(-.03, 1.85 + i * .3, .46, .03, 1.92 + i * .3, .5, EDGE);
      }
      for (int e = -1; e <= 1; e += 2) {
         for (int i = 0; i < 4; i++) {
            s.bar(v(e * .6, 2.75 - i * .55, -.42), v(e * (1 + .12 * i), 2.45 - i * .55, -.85), v(0, 1, 0), .4, .05, LACE);
         }
         s.box(e * .78 - .24, 2.6, -.3, e * .78 + .24, 3.14, .24, LACE);
      }
      s.bone("neck", "t2", v(0, 2.95, 0));
      s.box(-.24, 2.85, -.26, .24, 3.65, .2, FLESH);
      s.box(-.32, 2.92, -.32, .32, 3.12, .28, LACE);
      s.bone("head", "neck", v(0, 3.6, 0));
      face(s, "head", 4.2, .05);
      for (int i = 0; i < 4; i++) {
         arm(s, "R" + i, i == 0 ? 1 : .55);
         arm(s, "L" + i, i == 0 ? 1 : .55);
      }
      // the slab she breaks from the rim: lake ice, dark within, rimed where it broke
      s.bone("slab", "root", v(0, 0, 0));
      s.box(-1.2, -.24, -.8, 1.2, .24, .8, DARK);
      s.box(-1, -.29, -.95, .9, .2, .95, CLEAR);
      s.box(-.9, .2, -.7, 1.05, .32, .66, SNOW);
      s.bar(v(-1.3, 0, -.5), v(-1.15, .02, .7), v(0, 1, 0), .34, .26, RIME);
      s.bar(v(1.32, 0, -.65), v(1.12, 0, .5), v(0, 1, 0), .3, .3, RIME);
      s.shard(v(.5, 0, .85), v(.8, -.04, 1.35), .3, RIME);
      s.shard(v(-.5, 0, -.85), v(-.75, .05, -1.3), .32, CLEAR);
      s.bar(v(-.8, .33, -.4), v(.6, .33, .5), v(0, 1, 0), .02, .06, WHITE);
      // a pale fan before the sweep: 3 to 9 out, a hundred degrees to each side
      s.bone("fan", "root", v(0, 0, 0));
      for (int i = -10; i < 10; i++) {
         double a = Math.toRadians(i * 10), b = Math.toRadians(i * 10 + 10);
         for (double r = 3; r <= 9; r += 1.5) {
            s.bar(v(Math.sin(a) * r, .03, Math.cos(a) * r), v(Math.sin(b) * r, .03, Math.cos(b) * r), v(0, 1, 0), .02, r == 3 || r == 9 ? .12 : .05, r == 3 || r == 9 ? WHITE : FAINT);
         }
      }
      for (int e = -1; e <= 1; e += 2) {
         double a = Math.toRadians(100) * e;
         s.bar(v(Math.sin(a) * 3, .03, Math.cos(a) * 3), v(Math.sin(a) * 9, .03, Math.cos(a) * 9), v(0, 0, 1), .12, .02, WHITE);
      }
      // the way her hand takes along the ice
      s.bone("path", "root", v(0, 0, 0));
      for (int e = -1; e <= 1; e += 2) {
         s.box(e * .8 - .04, .02, 1.6, e * .8 + .04, .04, 9.4, WHITE);
      }
   }

   /** Her whole length, laid along z with the head at the origin; thirteen lengths behind it, each two long. */
   private static void below(SculptProps s) {
      s.bone("head", "root", v(0, 0, 0));
      face(s, "head", 0, .2);
      s.box(-.3, -.32, -.9, .3, .3, -.2, FLESH);
      for (int i = 0; i < 13; i++) {
         double z = -1 - i * 2, w = i < 4 ? .85 + .08 * i : 1.1 * Math.pow(1 - (i - 4) / 9.6, .8), h = w * (i < 3 ? .62 : .5);
         s.bone("b" + i, "root", v(0, 0, z));
         s.box(-w * .8, -h * .8, z - 1.1, w * .8, h * .8, z + 1.06, FLESH);
         s.box(-w, -h * .45, z - 1.02, w, h * .45, z + 1, DEEPER);
         s.box(-w * .3, h * .7, z - 1.05, w * .3, h * .95, z + 1.02, LACE);
         for (int e = -1; e <= 1; e += 2) {
            // the edge is thin, and the lamps shine in it
            for (int k = 0; k < 3; k++) {
               double at = z - .75 + k * .72;
               s.bar(v(e * w * .9, 0, at), v(e * (w + .5 + .12 * (k & 1)), .1 * (k - 1), at - .25), v(0, 0, 1), .66, .05, (k & 1) == 0 ? LACE : FLESH);
               s.bar(v(e * (w + .46 + .12 * (k & 1)), .1 * (k - 1), at - .24), v(e * (w + .56 + .12 * (k & 1)), .1 * (k - 1), at - .28), v(0, 0, 1), .6, .06, EDGE);
            }
         }
         if (i < 4) {
            for (int e = -1; e <= 1; e += 2) {
               String q = (e < 0 ? "R" : "L") + i;
               s.bone("a" + q, "b" + i, v(e * w * .8, 0, z));
               s.limb(v(e * w * .8, 0, z), v(e * (w * .8 + 1.5), -.1, z), .3, FLESH);
               s.bone("d" + q, "a" + q, v(e * (w * .8 + 1.45), -.1, z));
               s.limb(v(e * (w * .8 + 1.4), -.1, z), v(e * (w * .8 + 2.8), -.2, z), .24, FLESH);
               s.box(e * (w * .8 + 2.6) - .1, -.36, z - .2, e * (w * .8 + 2.6) + .1, -.04, z + .2, LACE);
               s.bone("p" + q, "d" + q, v(e * (w * .8 + 2.8), -.2, z));
               double x = e * (w * .8 + 2.8);
               s.box(Math.min(x, x + e * .75), -.28, z - .42, Math.max(x, x + e * .75), -.12, z + .42, FLESH);
               for (int k = 0; k < 4; k++) {
                  s.bar(v(x + e * .7, -.2, z - .33 + k * .22), v(x + e * 1.35, -.24, z - .42 + k * .28), v(0, 0, 1), .17, .12, FLESH);
               }
               s.bar(v(x + e * .25, -.2, z + .38), v(x + e * .75, -.2, z + .8), v(1, 0, 0), .17, .12, FLESH);
            }
         }
      }
      // the arm that knocks, and the sheet it turned down
      limb(s, "ku", .34, FLESH, DEEPER);
      limb(s, "kf", .28, FLESH, DEEPER);
      s.bone("kw", "root", v(0, 0, 0));
      hand(s, "K", "kw", 1);
   }

   // ---------------------------------------------------------------- a pane

   /** The parts of one: the art lays them along the true edge of the pane it is told. */
   private static void pane(SculptProps s) {
      for (int a = 0; a < 7; a++) {
         // crooked arms of a crack, standing in the depth of the ice
         for (int k = 0; k < 4; k++) {
            s.bone("a" + a + k, "root", v(0, 0, 0));
            double w = .13 - .025 * k;
            s.box(-w / 2, .012, 0, w / 2, .035, 1, WHITE);
            s.box(-w * .2, -.5, .05, w * .2, .01, .95, FAINT);
            double e = ((a + k) & 1) == 0 ? 1 : -1;
            s.bar(v(0, .02, .45), v(e * (.42 - .07 * k), .02, .95), v(0, 1, 0), .02, .05, WHITE);
         }
      }
      s.bone("star", "root", v(0, 0, 0));
      s.disc(v(0, .016, 0), v(0, 1, 0), .24, .03, 5, WHITE);
      for (int i = 0; i < Floor12Ice.MOST_SIDES; i++) {
         s.bone("e" + i, "root", v(0, 0, 0));
         s.box(-.5, .01, -.07, .5, .07, .07, ORANGE);
         s.box(-.5, -.35, -.03, .5, .0, .03, ORANGE);
         s.bone("r" + i, "root", v(0, 0, 0));
         double h = .34 + .16 * Sculpt.hash(i, 8, 1), w = .42 + .1 * Sculpt.hash(i, 8, 2);
         s.box(-w, -.12, -.07, w, h * .7, .07, WHITE);
         s.box(-w * .6, h * .5, -.055, w * .5, h, .055, WHITE);
         s.box(-w * .9, -.5, -.12, w * .95, -.1, .0, CLEAR);
      }
      for (int i = 0; i < Floor12Ice.MOST_CELLS; i++) {
         s.bone("w" + i, "root", v(0, 0, 0));
         s.box(-.5, -.62, -.5, .5, -.56, .5, WATER);
      }
      for (int i = 0; i < 3; i++) {
         s.bone("q" + i, "root", v(0, -.54, 0));
         s.ring(v(0, -.54, 0), v(0, 1, 0), 1, .05, .02, 20, RIPPLE, 0);
      }
   }

   // ---------------------------------------------------------------- the ward's things

   /** Floor 2's ward lamp, its globe at the origin and its chain up to the iron rib. */
   private static void lamp(SculptProps s) {
      s.at(0, -131.5 / 16, 0, 0, 1);
      s.bone("lamp", "root", v(0, 168, 0));
      for (int i = 0; i < 3; i++) {
         s.box(-.5, 152 + i * 8.6, (i & 1) * 2 - 1.4, .5, 161 + i * 8.6, (i & 1) * 2 - .6, Sculpt.OLDBRASS);
      }
      s.disc(v(0, 150, 0), v(0, 1, 0), 3.4, 5, 6, Sculpt.BRASS);
      s.ring(v(0, 147, 0), v(0, 1, 0), 5.4, 1.2, 1.4, 10, Sculpt.BRASS, 0);
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * 2 * i / 16, c = Math.cos(a), q = Math.sin(a);
         double[] across = v(-q, 0, c);
         s.bar(v(c * 5, 146, q * 5), v(c * 13, 141.6, q * 13), across, 5.3, 1, (i & 1) == 0 ? Sculpt.BRASS : Sculpt.OLDBRASS);
         s.bar(v(c * 12.4, 142, q * 12.4), v(c * 20.6, 134.6, q * 20.6), across, 8.3, 1, (i & 1) == 0 ? Sculpt.OLDBRASS : Sculpt.BRASS);
         s.bar(v(c * 11.6, 140.8, q * 11.6), v(c * 19.7, 133.9, q * 19.7), across, 8, .5, ENAMEL);
      }
      s.ring(v(0, 134.4, 0), v(0, 1, 0), 20.8, 1.1, 1.3, 24, Sculpt.BRASS, 0);
      s.disc(v(0, 139.6, 0), v(0, 1, 0), 4.2, 3, 6, Sculpt.OLDBRASS);
      for (int k = 0; k < 2; k++) {
         s.bone(k == 0 ? "bright" : "night", "lamp", v(0, 131.5, 0));
         Sculpt.Mat m = k == 0 ? Sculpt.LAMP : NIGHT;
         s.disc(v(0, 136, 0), v(0, 1, 0), 6.4, 5, 7, m);
         s.disc(v(0, 131.5, 0), v(0, 1, 0), 8.8, 5.6, 8, m);
         s.disc(v(0, 127, 0), v(0, 1, 0), 6, 4, 7, m);
      }
      s.bone("spark", "lamp", v(0, 131.5, 0));
      s.disc(v(0, 131.5, 0), v(0, 1, 0), 8.6, 5.6, 8, LID);
      s.disc(v(0, 127, 0), v(0, 1, 0), 5.8, 4, 7, LID);
      s.box(-1.2, 123.5, -1.2, 1.2, 126, 1.2, GOLD);
      s.bone("lamp", "", null);
      s.disc(v(0, 123, 0), v(0, 1, 0), 1.6, 2.6, 5, Sculpt.BRASS);
      // rays, for the moment one is turned up
      s.bone("flare", "lamp", v(0, 131.5, 0));
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8;
         s.shard(v(Math.cos(a) * 10, 131.5, Math.sin(a) * 10), v(Math.cos(a) * 30, 131.5, Math.sin(a) * 30), 1.4, GOLD);
      }
   }

   /** The bed's sheet, its corner turned back: laid over any bed of the ward, head to the north. */
   private static void sheet(SculptProps s) {
      s.at(0, 0, 0, 0, 1.15);
      s.box(-8.4, 11.2, -5, 8.4, 12.9, 13.9, SHEET);
      s.box(-8.8, 4, -4.4, -8, 12.6, 13.4, SHEET);
      s.box(8, 5, -4.4, 8.8, 12.6, 13.4, SHEET);
      s.box(-6, 12, -13.4, 6, 14.2, -7.6, LACE);
      s.bone("fold", "root", v(0, 12.9, 1));
      s.box(-8.3, 12.8, -6.6, 8.3, 14, 1, LACE);
      s.box(-8.35, 13.2, -6.9, 8.35, 14.2, -5.4, EDGE);
   }

   /** Where the ward's beds stand: 0 to 13 in the west, 14 to 27 in the east. */
   static double[] bed(int i) {
      return new double[] {i < 14 ? -11.5 : 11.5, -39 + 6 * (i % 14)};
   }

   private static void curtains(SculptProps s) {
      for (int i = 0; i < 28; i++) {
         double[] b = bed(i);
         double x = Math.signum(b[0]) * 7.5;
         // they are open, let go of at the rail, and stream up
         for (int k = 0; k < 3; k++) {
            s.blocksAt(0, 0, 0, 0);
            s.bone("c" + i + "_" + k, k == 0 ? "root" : "c" + i + "_" + (k - 1), v(x, 3 + k * 1.15, b[1] + 1.4));
            for (int j = 0; j < 4; j++) {
               double z = b[1] + .5 + j * .5, o = (j & 1) * .14;
               s.bar(v(x + o, 2.98 + k * 1.15, z + .08 * k), v(x + o * .7, 3 + (k + 1) * 1.15, z + .08 * k + .08), v(0, 0, 1), .54 - .07 * k, .07, k == 2 && j % 2 == 0 ? LACE : SHEET);
            }
         }
      }
   }

   /** What hangs in the water close under the ice. */
   static final double[][] FLOATS = {{-3, 30}, {6, 25}, {-7, 20}, {3, 16}, {9, 9}, {-9, 10}, {-4, -4}, {5, -3}, {1, -9}, {-3, -15}, {8, -14}, {5, -20}, {-6, -21}, {11, 29}, {-16, 34}, {19, -3}, {-20, -8}, {27, 3},
      {-24, 21}, {13, 40}, {-2, 46}, {-40, 4}, {44, 3}, {-13, -40}};

   private static void afloat(SculptProps s) {
      for (int i = 0; i < FLOATS.length; i++) {
         double x = FLOATS[i][0], z = FLOATS[i][1], y = -1.5 - Sculpt.hash(i, 6, 6);
         s.blocksAt(x, y, z, 47 * i);
         s.bone("f" + i, "root", v(0, 0, 0));
         switch (i % 8) {
            case 0 -> { // a slipper
               s.box(-.13, 0, -.3, .13, .05, .3, Sculpt.LEATHER);
               s.box(-.14, .04, .0, .14, .17, .28, SHEET);
               s.box(-.1, .05, -.28, .1, .08, 0, LACE);
            }
            case 1 -> { // a cup and its saucer
               s.disc(v(0, 0, 0), v(0, 1, 0), .22, .04, 6, LACE);
               s.disc(v(.12, .2, 0), v(.4, 1, 0), .13, .2, 6, LACE);
               s.ring(v(.26, .2, 0), v(0, 0, 1), .08, .03, .03, 6, LACE, 0);
            }
            case 2 -> { // a crutch
               s.limb(v(0, 0, -.9), v(0, 0, .5), .07, Sculpt.SPRUCE);
               s.limb(v(0, 0, .3), v(.16, 0, .9), .05, Sculpt.SPRUCE);
               s.limb(v(0, 0, .3), v(-.16, 0, .9), .05, Sculpt.SPRUCE);
               s.limb(v(-.22, 0, .92), v(.22, 0, .92), .1, SHEET);
            }
            case 3 -> { // a sheet spread flat
               for (int k = 0; k < 5; k++) {
                  s.bar(v(-.9 + k * .42, .07 * (k & 1), -.8 - .1 * (k & 1)), v(-.85 + k * .42, -.07 * (k & 1), .9), v(1, 0, 0), .46, .04, SHEET);
               }
            }
            case 4 -> { // chessmen
               for (int k = 0; k < 5; k++) {
                  double a = k * 1.3, r = .2 + .14 * k;
                  double[] c = v(Math.cos(a) * r, .1 * (k % 3), Math.sin(a) * r);
                  s.disc(c, v(.4, 1, k * .3), .08, .06, 5, k % 2 == 0 ? LACE : Sculpt.OAK);
                  s.limb(c, v(c[0] + .08, c[1] + .22, c[2] + .05), .07, k % 2 == 0 ? LACE : Sculpt.OAK);
                  s.box(c[0] + .03, c[1] + .2, c[2], c[0] + .13, c[1] + .3, c[2] + .1, k % 2 == 0 ? LACE : Sculpt.OAK);
               }
            }
            case 5 -> { // a hairbrush
               s.box(-.1, 0, -.05, .1, .06, .3, Sculpt.OAK);
               s.box(-.03, 0, -.4, .03, .05, -.02, Sculpt.OAK);
               s.box(-.08, -.07, -.02, .08, .01, .27, LACE);
            }
            case 6 -> { // a book, open
               s.bar(v(0, 0, 0), v(-.32, .1, 0), v(0, 0, 1), .44, .05, LACE);
               s.bar(v(0, 0, 0), v(.32, .1, 0), v(0, 0, 1), .44, .05, LACE);
               s.bar(v(0, -.04, 0), v(-.34, .06, 0), v(0, 0, 1), .48, .03, Sculpt.RED);
               s.bar(v(0, -.04, 0), v(.34, .06, 0), v(0, 0, 1), .48, .03, Sculpt.RED);
            }
            default -> { // a bottle and a spoon
               s.limb(v(0, 0, 0), v(0, .05, .3), .14, ENAMEL);
               s.limb(v(0, .05, .28), v(0, .07, .42), .07, ENAMEL);
               s.box(-.05, -.02, .06, .05, .12, .2, LACE);
               s.limb(v(.3, .05, -.2), v(.34, .06, .2), .03, Sculpt.STEEL);
               s.disc(v(.35, .06, .25), v(0, 1, 0), .06, .03, 5, Sculpt.STEEL);
            }
         }
      }
   }
}
