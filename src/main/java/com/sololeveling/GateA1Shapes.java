package com.sololeveling;

/**
 * Everything carved in gate a1. The two armies are told apart by outline as well as cloth: red has square shoulders,
 * flat helms and banners cut straight, slate has round shoulders, peaked helms and banners with two tails.
 *
 * <p>Creatures look south, their left is +x. Units of 1/16 block; what stands in the place is in blocks.
 */
final class GateA1Shapes {
   static final Sculpt.Mat BLOOD = Sculpt.mat(Sculpt.CLOTH, 0, .04, 0x8c1a1c, 0x781518, 0xa32325), SLATE = Sculpt.mat(Sculpt.CLOTH, 0, .04, 0x2c4054, 0x243446, 0x385068),
      PALEBONE = Sculpt.mat(Sculpt.CLOTH, 0, .2, 0xcfc3a8, 0xbdb196, 0xddd2b8), OLDIRON = Sculpt.mat(Sculpt.METAL, 0, .5, 0x5a5250, 0x4c4543, 0x6a615e),
      RUST = Sculpt.mat(Sculpt.METAL, 0, .3, 0x6e4632, 0x5e3a2a, 0x80543c), COLDIRON = Sculpt.mat(Sculpt.METAL, 0, .6, 0x4c565f, 0x414a52, 0x5c6771),
      DARKWOOD = Sculpt.mat(Sculpt.PLANK, 0, .2, 0x3b2620, 0x31201b, 0x48302a), INK = Sculpt.mat(Sculpt.CLOTH, 0, .1, 0x1c171c, 0x151116, 0x252026),
      EMBER = Sculpt.mat(Sculpt.GLOW, 7, 0, 0xff5a28), FIRE = Sculpt.mat(Sculpt.GLOW, 5, 0, 0xff7030), FIREIN = Sculpt.mat(Sculpt.GLOW, 6, 0, 0xffc060), COLD = Sculpt.mat(Sculpt.GLOW, 6, 0, 0xe8f2ff),
      CANVAS = Sculpt.mat(Sculpt.STAINED, 0, .03, 0x7a6a54, 0x6c5d49, 0x887660), ROPE = Sculpt.mat(Sculpt.CLOTH, 0, .1, 0x8a7350, 0x776344);
   private static final Sculpt.Mat STEEL = Sculpt.STEEL, GOLD = Sculpt.GOLD, LEATHER = Sculpt.LEATHER, BRASS = Sculpt.BRASS;
   private static final double[] X = {1, 0, 0}, Y = {0, 1, 0}, Z = {0, 0, 1};

   private GateA1Shapes() {
   }

   private static double[] v(double x, double y, double z) {
      return new double[] {x, y, z};
   }

   private static double h(int a, int b, int c) {
      return Sculpt.hash(a, b, c);
   }

   static void make(String name, SculptProps s) {
      boolean slate = name.endsWith("_slate");
      switch (name) {
         case "hall" -> hall(s);
         case "colours" -> colours(s);
         case "press" -> press(s);
         case "ranks" -> ranks(s);
         case "square" -> square(s);
         case "shieldwall" -> shieldwall(s);
         case "wave" -> wave(s);
         case "towers" -> towers(s);
         case "engine" -> engine(s);
         case "wagon" -> wagon(s);
         case "bonfire" -> bonfire(s);
         case "hedge" -> hedge(s);
         case "beacon" -> beacon(s);
         case "courier" -> courier(s);
         case "arrow" -> arrow(s);
         case "standard_red", "standard_slate" -> standard(s, slate);
         case "standfast_red", "standfast_slate" -> standfast(s, slate);
         case "unhorser_red", "unhorser_slate" -> unhorser(s, slate);
         case "fletcher_red", "fletcher_slate" -> fletcher(s, slate);
         case "bearer_red", "bearer_slate" -> bearer(s, slate);
         case "lancer" -> lancer(s);
         case "marshal_mounted" -> {
            steed(s, 1.7);
            s.at(0, 0, 0, 0, 1.7);
            s.bone("rider", "horse", v(0, 44, 0));
            marshal(s, true);
         }
         case "marshal_foot" -> {
            s.at(0, 0, 0, 0, 1.7);
            s.bone("rider", "root", v(0, 27, 0));
            marshal(s, false);
         }
         case "horse" -> steed(s, 1.7);
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- a soldier

   /**
    * The dead of both armies: bone and old iron under rags. Bones: body, head, armL/foreL, armR/foreR, legL/shinL, legR/shinR,
    * cloak. A hand is at (∓9, 13, 3) when an arm hangs; what it holds is hung on foreL or foreR.
    */
   private static void soldier(SculptProps s, boolean slate, boolean heavy) {
      soldier(s, slate, heavy, "root");
   }

   private static void soldier(SculptProps s, boolean slate, boolean heavy, String on) {
      Sculpt.Mat cloth = slate ? SLATE : BLOOD, iron = slate ? COLDIRON : OLDIRON;
      double w = heavy ? 1.18 : 1;
      for (int i = -1; i <= 1; i += 2) {
         String l = i > 0 ? "L" : "R";
         s.bone("leg" + l, on, v(i * 2.6 * w, 17.5, 0));
         s.limb(v(i * 2.6 * w, 18, 0), v(i * 3 * w, 9.4, .5), 3.6 * w, INK);
         s.bar(v(i * 2.9 * w, 16.4, 1.6), v(i * 3.2 * w, 10.6, 2), X, 3.1 * w, 1, iron);
         s.disc(v(i * 3 * w, 9.2, 2), Z, 1.8 * w, 1.1, 4, iron);
         s.bone("shin" + l, "leg" + l, v(i * 3 * w, 9.2, .4));
         s.limb(v(i * 2.5 * w, 9.2, .3), v(i * 2.7 * w, 2, -.2), 1.1, PALEBONE);
         s.limb(v(i * 3.6 * w, 9, .1), v(i * 3.5 * w, 2, -.3), .9, PALEBONE);
         s.bar(v(i * 3 * w, 7.8, 1.2), v(i * 3.1 * w, 2.4, .9), X, 2.9 * w, .9, h(i, 4, 1) > .5 || heavy ? iron : RUST);
         s.box(i * 3.1 * w - 1.6, 0, -2, i * 3.1 * w + 1.6, 2.2, 2.4, INK);
         s.box(i * 3.1 * w - 1.35, .05, 2.2, i * 3.1 * w + 1.35, 1.6, 4.4, iron);
      }
      s.bone("body", on, v(0, 17.5, 0));
      s.box(-3.7 * w, 16.6, -2.3, 3.7 * w, 19.6, 2.1, INK);
      s.limb(v(0, 19, -1.2), v(0, 30, -1.2), 1.6, PALEBONE);
      for (int k = 0; k < 4; k++) {
         for (int i = -1; i <= 1; i += 2) {
            double y = 21.2 + k * 1.9, q = 3.2 + k * .35;
            s.limb(v(i * .6, y + .8, -1.6), v(i * q * w, y, -.4), .85, PALEBONE);
            s.limb(v(i * q * w, y, -.4), v(i * 1.8, y - .7, 1.9), .8, PALEBONE);
         }
      }
      s.box(-3.4 * w, 20.4, -1.7, 3.4 * w, 28.9, 1.5, INK);
      // breast and back
      s.bar(v(0, 30, 2.3), v(0, 22.6, 2.75), X, 7.6 * w, 1.1, iron);
      s.bar(v(0, 29.4, 3.1), v(0, 23.4, 3.6), X, 1, .9, iron);
      s.bar(v(0, 29.8, -2.6), v(0, 22.4, -2.4), X, 7.2 * w, 1, h(1, 2, slate ? 4 : 3) > .5 ? RUST : iron);
      for (int k = 0; k < 2; k++) {
         s.bar(v(0, 22.4 - k * 1.7, 2.6 + k * .18), v(0, 20.2 - k * 1.7, 2.9 + k * .22), X, (7 - k * .5) * w, .8, iron);
      }
      s.box(-4.1 * w, 18.7, -2.7, 4.1 * w, 20.1, 2.65, LEATHER);
      s.box(-1, 18.5, 2.5, 1, 20.3, 3.3, BRASS);
      // the coat of its side: torn strips before and behind
      for (int k = 0; k < 4; k++) {
         double x = -2.85 * w + k * 1.9 * w;
         s.bar(v(x, 19, 2.35 + (k & 1) * .3), v(x * 1.12, 8.6 + 3.6 * h(k, 1, slate ? 9 : 8), 3.4 + (k & 1) * .4), X, 1.86 * w, .5, cloth);
         s.bar(v(x, 19, -2.5 - (k & 1) * .3), v(x * 1.15, 7.4 + 4 * h(k, 2, slate ? 9 : 8), -4 - (k & 1) * .4), X, 1.86 * w, .5, cloth);
      }
      s.bar(v(-3 * w, 29.6, 3.35), v(3 * w, 21.6, 3.95), Z, .55, 1.7, cloth);
      s.bone("cloak", "body", v(0, 29.8, -3));
      for (int k = 0; k < 4; k++) {
         double x = -3.6 * w + k * 2.4 * w;
         s.bar(v(x, 30.4, -3.2 - (k & 1) * .35), v(x * 1.25, 13 + 6 * h(k, 3, slate ? 7 : 6), -5.4 - (k & 1) * .5), X, 2.35 * w, .5, cloth);
      }
      for (int i = -1; i <= 1; i += 2) {
         String l = i > 0 ? "L" : "R";
         double x = i * 5.6 * w;
         s.bone("arm" + l, "body", v(x, 28.6, 0));
         s.limb(v(x, 28.8, 0), v(i * 6.9 * w, 21, .2), 2.5 * w, INK);
         s.limb(v(i * 6.6 * w, 26, .1), v(i * 6.95 * w, 21.6, .3), 3 * w, iron);
         if (slate) {
            // round shoulders: three hoops over each other
            for (int k = 0; k < 3; k++) {
               s.disc(v(i * (5.9 + k * .75) * w, 29.5 - k * 1.45, 0), v(i * .55, 1, 0), (3 - k * .22) * w, 1.1, 5, k == 0 ? STEEL : iron);
            }
         } else {
            // square shoulders: plates laid like tiles
            for (int k = 0; k < 3; k++) {
               s.bar(v(i * 4 * w, 31.4 - k * 1.5, 0), v(i * (8.7 + k * .35) * w, 30.1 - k * 1.9, 0), Z, 5.7 - k * .5, 1, k == 0 ? STEEL : iron);
            }
         }
         s.bone("fore" + l, "arm" + l, v(i * 6.9 * w, 21, .2));
         s.limb(v(i * 6.5 * w, 21.2, .2), v(i * 6.8 * w, 14.6, 1.9), .95, PALEBONE);
         s.limb(v(i * 7.5 * w, 21, .1), v(i * 7.6 * w, 14.6, 1.7), .8, PALEBONE);
         s.bar(v(i * 7.35 * w, 19.4, .5), v(i * 7.5 * w, 15, 1.7), Z, 2.9, 2.1, iron);
         s.box(i * 7.3 * w - 1.2, 12.5, .9, i * 7.3 * w + 1.2, 14.9, 3.1, PALEBONE);
         for (int f = 0; f < 3; f++) {
            s.limb(v(i * 7.3 * w - .8 + f * .8, 12.9, 2.9), v(i * 7.3 * w - .8 + f * .8, 11.7, 1.4), .62, PALEBONE);
         }
      }
      helm(s, slate, iron, cloth);
   }

   private static void helm(SculptProps s, boolean slate, Sculpt.Mat iron, Sculpt.Mat cloth) {
      s.bone("head", "body", v(0, 30.4, 0));
      s.limb(v(0, 29.4, -.3), v(0, 31.8, 0), 2, PALEBONE);
      s.disc(v(0, 30.8, .1), Y, 3, .9, 5, iron);
      if (slate) {
         s.disc(v(0, 33.9, 0), Y, 2.95, 4.6, 6, iron);
         s.disc(v(0, 36.6, -.1), Y, 2.4, 1.2, 6, iron);
         s.shard(v(0, 36.6, -.1), v(0, 41.6, -.6), 2.5, iron);
         s.disc(v(0, 36, 0), Y, 3.3, .7, 6, STEEL);
         s.bar(v(0, 36.2, 2.7), v(0, 31.4, 3.5), X, .9, .9, STEEL);
         s.box(-2.1, 33.6, 2.35, 2.1, 34.5, 3.05, INK);
         s.box(-1.5, 33.75, 2.9, 1.5, 34.35, 3.2, EMBER);
         for (int k = 0; k < 3; k++) {
            s.bar(v(-1.8 + k * 1.8, 33, -2.9 - (k & 1) * .2), v(-2.1 + k * 2.1, 28.8, -3.9 - (k & 1) * .3), X, 1.75, .5, cloth);
         }
      } else {
         s.box(-2.8, 31.4, -2.8, 2.8, 36.6, 2.8, iron);
         s.box(-3.2, 36.4, -3.2, 3.2, 37.5, 3.2, STEEL);
         s.bar(v(0, 36.3, 2.95), v(0, 31, 3.75), X, 2, 1.1, iron);
         s.box(-2.45, 33.9, 2.5, 2.45, 34.9, 3.35, INK);
         s.box(-1.8, 34.1, 3.2, 1.8, 34.7, 3.5, EMBER);
         for (int k = 0; k < 3; k++) {
            s.box(-1.7 + k * 1.4, 31.7, 2.6, -1.1 + k * 1.4, 33.1, 3.42 + (k == 1 ? .5 : 0), INK);
         }
         s.bar(v(0, 37.4, 1.4), v(0, 39.2, -3), X, 1.1, 1.5, cloth);
         s.bar(v(0, 38.8, -2.7), v(0, 33.4, -5), X, 1, 1.2, cloth);
      }
   }

   private static void standfast(SculptProps s, boolean slate) {
      soldier(s, slate, true);
      Sculpt.Mat cloth = slate ? SLATE : BLOOD, iron = slate ? COLDIRON : OLDIRON;
      // the shield, on the left arm, before him: boards under iron, taller than his chest
      s.bone("shield", "foreL", v(8.4, 14, 2));
      double x = 8.4, z = 5.4;
      for (int k = 0; k < 5; k++) {
         double q = x - 5.4 + k * 2.7, top = slate ? 27.6 - Math.abs(k - 2) * 1.7 : 27, foot = slate ? 1.6 + Math.abs(k - 2) * 1.6 : 1.6;
         s.box(q - 1.32, foot, z - .5 - Math.abs(k - 2) * .34, q + 1.32, top, z + .5 - Math.abs(k - 2) * .34, k % 2 == 0 ? cloth : DARKWOOD);
      }
      for (int k = 0; k < 3; k++) {
         s.bar(v(x - 6.7, 5.4 + k * 9.2, z + .35), v(x + 6.7, 5.4 + k * 9.2, z + .35), Y, 1.1, .9, iron);
      }
      s.disc(v(x, 14.6, z + .8), Z, 2.8, 1.2, 6, iron);
      s.disc(v(x, 14.6, z + 1.4), Z, 1.3, 1.5, 4, slate ? STEEL : GOLD);
      for (int k = 0; k < 4; k++) {
         // arrows nobody pulled out
         double ax = x - 4 + 8 * h(k, 1, slate ? 3 : 2), ay = 5 + 20 * h(k, 2, slate ? 3 : 2);
         double[] a = v(ax, ay, z + .2), b = v(ax + 1.6 - 3 * h(k, 3, 1), ay + 2.4, z + 7);
         s.limb(a, b, .42, DARKWOOD);
         s.bar(Sculpt.mix(a, b, .78), b, X, 1.3, .2, cloth);
      }
      // a pike of five blocks, in the right hand
      s.bone("pike", "foreR", v(-8.6, 13.6, 2));
      s.limb(v(-8.6, 13.6, -24), v(-8.6, 13.6, 48), 1, DARKWOOD);
      s.limb(v(-8.6, 13.6, 45), v(-8.6, 13.6, 50.4), 1.5, iron);
      s.shard(v(-8.6, 13.6, 50), v(-8.6, 13.6, 60), 2.3, STEEL);
      s.bar(v(-10.6, 13.6, 50.6), v(-6.6, 13.6, 50.6), Y, 1, .7, STEEL);
      s.limb(v(-8.6, 13.6, -27), v(-8.6, 13.6, -23), 1.4, RUST);
      for (int k = 0; k < 3; k++) {
         s.bar(v(-8.6, 13.2, 41 - k * 1.7), v(-8.6 - (k - 1) * 1.2, 8 + 2 * h(k, 5, 5), 40 - k * 2), X, 1.5, .4, cloth);
      }
   }

   private static void unhorser(SculptProps s, boolean slate) {
      soldier(s, slate, false);
      Sculpt.Mat cloth = slate ? SLATE : BLOOD;
      s.bone("pole", "foreR", v(-7.3, 13.4, 2));
      s.limb(v(-7.3, 13.4, -20), v(-7.3, 13.4, 40), 1, DARKWOOD);
      for (int k = 0; k < 4; k++) {
         s.limb(v(-7.3, 13.4, 12 + k * 7), v(-7.3, 13.4, 13.6 + k * 7), 1.35, ROPE);
      }
      s.limb(v(-7.3, 13.4, 38), v(-7.3, 13.4, 47), 1.5, INK);
      // the hook: black iron, bent back on itself
      double[][] bend = {{13.4, 46}, {16.4, 49}, {18.6, 47.4}, {18.8, 43.6}, {16.8, 41}};
      for (int k = 0; k + 1 < bend.length; k++) {
         s.limb(v(-7.3, bend[k][0], bend[k][1]), v(-7.3, bend[k + 1][0], bend[k + 1][1]), 1.5 - k * .15, INK);
      }
      s.shard(v(-7.3, 16.9, 41.2), v(-7.3, 13.9, 38.4), 1.2, STEEL);
      s.shard(v(-7.3, 13.4, 46), v(-7.3, 13, 54), 1.7, STEEL);
      // a coil of rope over his shoulder, more on his belt
      s.bone("coil", "body", v(0, 26, -3));
      s.ring(v(1.4, 25, -4.7), v(.3, .1, 1), 4.6, 1, 1, 12, ROPE, 0);
      s.ring(v(1.1, 24.6, -5.7), v(.2, 0, 1), 4, .9, .9, 11, ROPE, 0);
      s.ring(v(-4.8, 17.4, .2), v(1, .1, 0), 2.6, .8, .8, 9, ROPE, 0);
      s.bar(v(-3.6, 30.2, 2.6), v(4.2, 20.5, 3.95), Z, .6, 1.3, ROPE);
      // a rag before the mouth of the helm
      s.bone("head", "body", null);
      s.bar(v(0, 32.6, slate ? 3.5 : 4.2), v(.5, 28, 3.9), X, 3.9, .5, cloth);
      // the rope of the thrown hook: drawn out by the art
      s.bone("line", "foreR", v(-7.3, 13.4, 4));
      for (int k = 0; k < 12; k++) {
         s.box(-7.65, 13.05, 4 + k * 1.34, -6.95, 13.75, 5.2 + k * 1.34, ROPE);
      }
      s.limb(v(-7.3, 13.4, 20), v(-7.3, 16, 23.4), 1.4, INK);
      s.shard(v(-7.3, 16, 23.4), v(-7.3, 18.6, 19.8), 1.3, STEEL);
   }

   private static void fletcher(SculptProps s, boolean slate) {
      soldier(s, slate, false);
      Sculpt.Mat cloth = slate ? SLATE : BLOOD;
      // a long coat over all of it
      s.bone("coat", "root", v(0, 18, 0));
      for (int k = 0; k < 10; k++) {
         double a = Math.PI * 2 * (k + .5) / 10, x = Math.sin(a), z = Math.cos(a);
         if (z > .8) {
            continue;
         }
         s.bar(v(x * 4.4, 19.4, z * 3.4), v(x * 6.6, 3 + 3 * h(k, 7, slate ? 2 : 1), z * 5.6), v(z, 0, -x), 3.2, .7, k % 3 == 1 ? cloth : LEATHER);
      }
      s.bone("bow", "foreL", v(7.3, 13.4, 2));
      double[][] bow = {{-20, -2}, {-15.4, 3.4}, {-8, 6.2}, {0, 6.9}, {8, 6.2}, {15.4, 3.4}, {20, -2}};
      for (int k = 0; k + 1 < bow.length; k++) {
         s.limb(v(7.3, 13.4 + bow[k][0], -4.4 + bow[k][1]), v(7.3, 13.4 + bow[k + 1][0], -4.4 + bow[k + 1][1]), k == 0 || k == 5 ? 1 : 1.4, DARKWOOD);
      }
      s.limb(v(7.3, 11.6, 2.4), v(7.3, 15.2, 2.4), 1.8, LEATHER);
      s.shard(v(7.3, 33.2, -6), v(7.3, 36, -8.4), 1, PALEBONE);
      s.shard(v(7.3, -6.4, -6), v(7.3, -9.2, -8.4), 1, PALEBONE);
      // the string in two halves, so that it can be drawn, and the arrow on it
      s.bone("stringA", "bow", v(7.3, 33.4, -6.4));
      s.limb(v(7.3, 33.4, -6.4), v(7.3, 13.4, -6.4), .3, PALEBONE);
      s.bone("stringB", "bow", v(7.3, -6.6, -6.4));
      s.limb(v(7.3, -6.6, -6.4), v(7.3, 13.4, -6.4), .3, PALEBONE);
      s.bone("nock", "bow", v(7.3, 13.4, -6.4));
      s.limb(v(7.3, 13.4, -6.4), v(7.3, 13.4, 9), .6, DARKWOOD);
      s.shard(v(7.3, 13.4, 9), v(7.3, 13.4, 13), 1.2, STEEL);
      s.bar(v(7.3, 13.4, -6), v(7.3, 13.4, -2.6), X, 1.7, .25, cloth);
      s.bar(v(7.3, 13.4, -6), v(7.3, 13.4, -2.6), Y, 1.7, .25, cloth);
      // strips he fletches with, on his belt
      s.bone("body", "root", null);
      for (int k = 0; k < 4; k++) {
         s.bar(v(4.4 + k * .2, 19 - k * .2, 1.6 - k * 1.1), v(5.8 + k * .3, 13.4 - k, 1.9 - k * 1.2), Z, .9, .35, k % 2 == 0 ? PALEBONE : cloth);
      }
   }

   private static void bearer(SculptProps s, boolean slate) {
      s.at(0, 0, 0, 0, 1.24);
      soldier(s, slate, true);
      Sculpt.Mat cloth = slate ? SLATE : BLOOD;
      // the poles of three that broke, on his back
      s.bone("body", "root", null);
      for (int k = 0; k < 3; k++) {
         double x = -4 + k * 4;
         s.limb(v(x * .7, 16, -5.4 - (k & 1) * .8), v(x * 2, 41 + 5 * h(k, 4, 4), -8.4 - (k & 1)), 1.1, DARKWOOD);
         s.shard(v(x * 2, 40.6 + 5 * h(k, 4, 4), -8.4 - (k & 1)), v(x * 2.1 + .6, 44 + 5 * h(k, 4, 4), -8.7 - (k & 1)), .9, DARKWOOD);
         for (int q = 0; q < 2; q++) {
            s.bar(v(x * 1.75 + q * 1.3, 38 - q * .6, -8 - (k & 1) - q * .2), v(x * 1.8 + q * 1.8, 29 + 5 * h(k, q, 6), -9.6 - q * .3), X, 1.5, .4, cloth);
         }
      }
      s.bar(v(-5, 27, -3.5), v(5, 27, -3.5), Y, 1.6, 1.2, LEATHER);
      s.bone("standard", "foreR", v(-8.6, 13.6, 2));
      s.limb(v(-8.6, -8, 2), v(-8.6, 68, 2), 1.5, DARKWOOD);
      s.shard(v(-8.6, 67, 2), v(-8.6, 77, 2), 2.6, STEEL);
      s.shard(v(-8.6, -7, 2), v(-8.6, -13, 2), 1.9, RUST);
      s.limb(v(-21.5, 65, 2), v(3.6, 65, 2), 1.2, DARKWOOD);
      s.disc(v(-8.6, 65, 3), Z, 2, 1.2, 5, slate ? STEEL : GOLD);
      s.bone("cloth", "standard", v(-8.6, 65, 2));
      drape(s, -20, 64.4, 2.2, 5, 4.4, slate ? 27 : 24, slate, 11);
   }

   /** Cloth hanging from a bar: strips side by side, straight at the foot or running into two tails. */
   private static void drape(SculptProps s, double x, double y, double z, int strips, double wide, double fall, boolean slate, int seed) {
      Sculpt.Mat cloth = slate ? SLATE : BLOOD;
      for (int k = 0; k < strips; k++) {
         double from = Math.abs(k - (strips - 1) / 2.0) / ((strips - 1) / 2.0), l = slate ? fall * (.62 + .5 * from) : fall - 2.6 * h(k, seed, 5), q = x + (k + .5) * wide * .98;
         double bend = (k & 1) * wide * .12;
         s.bar(v(q, y, z + bend), v(q + .1 * wide, y - l * .52, z + bend + wide * .16), X, wide, wide * .13, cloth);
         s.bar(v(q + .1 * wide, y - l * .5, z + bend + wide * .16), v(q + (slate ? (k - (strips - 1) / 2.0) * wide * .14 : 0), y - l, z + bend - wide * .1), X, wide * (slate ? .82 : .96), wide * .12, cloth);
      }
      s.bar(v(x + wide * .1, y - wide * .3, z + wide * .3), v(x + strips * wide * .96, y - wide * .3, z + wide * .3), Y, wide * .34, wide * .1, slate ? STEEL : GOLD);
   }

   private static void standard(SculptProps s, boolean slate) {
      double u = slate ? 1.24 : 1.7;
      s.at(0, 0, 0, 0, u);
      double top = slate ? 72 : 92;
      s.bone("pole", "root", v(0, 0, 0));
      s.limb(v(0, -8, 0), v(0, top, 0), slate ? 1.5 : 1.7, DARKWOOD);
      s.shard(v(0, top - 1, 0), v(0, top + (slate ? 10 : 15), 0), slate ? 2.6 : 4.2, STEEL);
      for (int k = 0; k < 5; k++) {
         double a = Math.PI * 2 * k / 5;
         s.shard(v(Math.cos(a) * 1.4, 1.2, Math.sin(a) * 1.4), v(Math.cos(a) * 5, .4 + h(k, 1, 1), Math.sin(a) * 5), 1.8, INK);
      }
      s.limb(v(slate ? -9 : -2, top - 3, 0), v(slate ? 15 : 28, top - 3, 0), 1.2, DARKWOOD);
      s.disc(v(0, top - 3, 1), Z, 2, 1.2, 5, GOLD);
      s.bone("cloth", "pole", v(0, top - 3, 0));
      if (slate) {
         drape(s, -8, top - 3.6, .2, 5, 4.4, 27, true, 11);
      } else {
         flag(s, 1.2, top - 3.6, 0);
      }
   }

   /** The Marshal's own colours: five widths of red and a gold one. */
   private static void flag(SculptProps s, double x, double y, double z) {
      for (int k = 0; k < 6; k++) {
         Sculpt.Mat m = k == 2 ? GOLD : BLOOD;
         double q = x + 2.2 + k * 4.5, l = 26 + 9 * h(k, 3, 3), b = (k & 1) * .5;
         s.bar(v(q, y - k * .5, z + b), v(q + .4, y - k * .5 - l * .55, z + b + .9), X, 4.6, .6, m);
         s.bar(v(q + .4, y - k * .5 - l * .53, z + b + .9), v(q - .3, y - k * .5 - l, z + b - .6), X, 4.3 - 1.1 * h(k, 5, 5), .55, m);
      }
   }

   // ---------------------------------------------------------------- horses

   /**
    * A horse of bones under a torn cloth. Bones: horse, neck, skull, foreL/R with knees shinL/R, hindL/R with hockL/R, tail,
    * cloth (its strips), hide (its black flank), fire (between its ribs; hidden but for a red gate).
    */
   private static void steed(SculptProps s, double scale) {
      s.at(0, 0, 0, 0, scale);
      s.bone("horse", "root", v(0, 34, 0));
      s.limb(v(0, 41, -21), v(0, 42.4, 15), 3, PALEBONE);
      for (int i = 0; i < 9; i++) {
         s.shard(v(0, 42, 13 - i * 4), v(0, 46.4 - (i & 1), 11.6 - i * 4), 1.5, PALEBONE);
      }
      for (int i = 0; i < 7; i++) {
         for (int q = -1; q <= 1; q += 2) {
            double z = 10 - i * 4;
            s.limb(v(q * 1.6, 41.6, z), v(q * 7.6, 37, z + .6), 1.4, PALEBONE);
            s.limb(v(q * 7.6, 37.2, z + .6), v(q * 5.4, 28, z + 1.4), 1.3, PALEBONE);
         }
      }
      s.limb(v(0, 27.8, 12), v(0, 28.4, -14), 2, PALEBONE);
      s.box(-6.6, 33, 12, 6.6, 42.4, 16.6, INK);
      s.box(-6.8, 32, -23, 6.8, 42.8, -15.4, INK);
      s.bone("hide", "horse", v(0, 34, 0));
      s.box(-4.8, 30, -16, 4.8, 41, 12.4, INK);
      s.bone("fire", "horse", v(0, 34, 0));
      for (int i = 0; i < 6; i++) {
         s.shard(v((i & 1) * 2 - 1, 30, 9 - i * 4.4), v((i & 1) * 3 - 1.5, 39.6 + (i % 3), 8 - i * 4.4), 3.6, i % 2 == 0 ? FIRE : FIREIN);
      }
      for (int q = -1; q <= 1; q += 2) {
         String l = q > 0 ? "L" : "R";
         s.bone("fore" + l + "g", "horse", v(q * 5, 35, 13));
         s.limb(v(q * 5, 36, 13), v(q * 5.5, 19, 11), 4.6, INK);
         s.limb(v(q * 5.2, 33, 15.4), v(q * 5.6, 21, 13.6), 1.6, PALEBONE);
         s.bone("knee" + l, "fore" + l + "g", v(q * 5.5, 19, 11));
         s.disc(v(q * 5.5, 19, 11.6), Z, 2.3, 2, 5, PALEBONE);
         s.limb(v(q * 5.5, 19, 11), v(q * 5.5, 5, 10.6), 2.5, q < 0 ? OLDIRON : PALEBONE);
         if (q < 0) {
            // the foreleg that was once shot away: iron, with rivets
            s.limb(v(q * 5.5, 16, 10.9), v(q * 5.5, 13.4, 10.8), 3.4, RUST);
            s.limb(v(q * 5.5, 9, 10.7), v(q * 5.5, 7, 10.7), 3.3, GOLD);
         }
         s.box(q * 5.5 - 2.4, 0, 8.4, q * 5.5 + 2.4, 5, 14, OLDIRON);
         s.bone("hind" + l + "g", "horse", v(q * 5, 36, -18));
         s.limb(v(q * 5, 37, -18), v(q * 5.6, 20, -14.6), 5.2, INK);
         s.bone("hock" + l, "hind" + l + "g", v(q * 5.6, 20, -14.6));
         s.limb(v(q * 5.6, 20.6, -14.6), v(q * 5.6, 13, -21), 2.9, PALEBONE);
         s.limb(v(q * 5.6, 13.6, -21), v(q * 5.6, 4.6, -20), 2.4, PALEBONE);
         s.box(q * 5.6 - 2.4, 0, -23.4, q * 5.6 + 2.4, 4.8, -17.6, OLDIRON);
      }
      s.bone("neck", "horse", v(0, 38, 13));
      for (int i = 0; i < 5; i++) {
         s.limb(v(0, 38 + i * 5, 12 + i * 3), v(0, 43 + i * 5, 15 + i * 3), 6.2 - i * .5, i % 2 == 0 ? PALEBONE : INK);
      }
      for (int i = 0; i < 9; i++) {
         s.limb(v(0, 43 + i * 2.6, 8.6 + i * 1.9), v((i & 1) * 3 - 1.5, 36.6 + i * 2.7, 1.4 + i * 1.7), 1.4, INK);
      }
      for (int i = 0; i < 4; i++) {
         // plates down the crest of the neck
         s.bar(v(0, 46 + i * 4.4, 9.6 + i * 2.8), v(0, 50.4 + i * 4.4, 12.2 + i * 2.8), X, 5 - i * .5, 1.2, OLDIRON);
      }
      s.bone("skull", "neck", v(0, 61, 25));
      s.bar(v(0, 66, 24.6), v(0, 55, 42), X, 6, 7, PALEBONE);
      s.bar(v(0, 60, 26), v(0, 50.6, 38), X, 4.4, 2.4, PALEBONE);
      s.box(-3.7, 61, 29, -2.7, 64, 33, EMBER);
      s.box(2.7, 61, 29, 3.7, 64, 33, EMBER);
      s.bar(v(0, 70, 25), v(0, 59, 42.5), X, 4.6, 1.6, OLDIRON);
      s.bar(v(0, 70.6, 25.8), v(0, 62, 39.5), X, 1.4, 1.6, GOLD);
      s.shard(v(0, 65, 34), v(0, 76, 46), 2.4, STEEL);
      for (int q = -1; q <= 1; q += 2) {
         s.shard(v(q * 2.4, 67, 24.4), v(q * 3.4, 73, 22.4), 1.9, INK);
         s.limb(v(q * 3.2, 57.4, 37), v(q * 4.6, 50, 14), .8, LEATHER);
         for (int k = 0; k < 3; k++) {
            s.box(q * 2.2 - .5, 53.4 - k * 1.1, 35.6 + k * 1.5, q * 2.2 + .5, 54.9 - k * 1.1, 36.7 + k * 1.5, INK);
         }
      }
      s.bone("tail", "horse", v(0, 41, -22));
      for (int i = 0; i < 6; i++) {
         s.limb(v((i - 2.5) * .8, 41, -22), v((i - 2.5) * 2, 13 + 5 * h(i, 1, 2), -32 - 3 * h(i, 2, 2)), 1.2, INK);
      }
      s.bone("cloth", "horse", v(0, 43, 0));
      for (int q = -1; q <= 1; q += 2) {
         for (int i = 0; i < 9; i++) {
            double z = 17 - i * 4.6;
            Sculpt.Mat m = i % 3 == 1 ? GOLD : BLOOD;
            s.bar(v(q * 1.6, 43.6 + (i & 1) * .2, z), v(q * 7.2, 41.4, z), Z, 4.5, .8, m);
            s.bar(v(q * 7, 42, z), v(q * (9.4 + (i & 1)), 13 + 9 * h(i, q, 3), z - 1.4), Z, 4.6, .8, m);
         }
      }
      // saddle
      s.box(-5, 43.4, -7, 5, 45.6, 6, LEATHER);
      s.bar(v(0, 44, -7.6), v(0, 51, -9.4), X, 8, 1.4, OLDIRON);
      s.bar(v(0, 44, 6.4), v(0, 48.6, 7.6), X, 6, 1.4, OLDIRON);
   }

   private static void lancer(SculptProps s) {
      double u = .88;
      steed(s, u);
      // grown to the saddle: no legs of his own below the knee
      s.at(0, 27 * u / 16, -1 * u / 16, 0, 1.02);
      s.bone("rider", "horse", v(0, 16, 0));
      soldier(s, false, false, "rider");
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6;
         s.bone("rider", "horse", null);
         s.limb(v(Math.cos(a) * 3, 18, Math.sin(a) * 3), v(Math.cos(a) * 6.4, 13.6, Math.sin(a) * 6), 1.2, PALEBONE);
      }
      s.bone("lance", "foreR", v(-7.3, 13.4, 2));
      s.limb(v(-7.3, 13.4, -22), v(-7.3, 13.4, 62), 1.5, DARKWOOD);
      s.disc(v(-7.3, 13.4, 8), Z, 3.4, 2, 6, OLDIRON);
      s.shard(v(-7.3, 13.4, 60), v(-7.3, 13.4, 75), 2.8, STEEL);
      for (int k = 0; k < 3; k++) {
         s.bar(v(-7.3, 13, 57 - k * 4), v(-7.3, 4 + 3 * h(k, 8, 1), 54 - k * 4.2), Z, 3.9, .4, k == 1 ? GOLD : BLOOD);
      }
      s.bone("sabre", "foreL", v(7.3, 13.4, 2));
      s.limb(v(7.3, 13.4, 0), v(7.3, 13.4, 5), 1, LEATHER);
      s.bar(v(7.3, 13.4, 5), v(7.3, 14.4, 17), Y, 1.9, .5, STEEL);
      s.bar(v(7.3, 14.4, 16.6), v(7.3, 17.4, 27), Y, 1.5, .45, STEEL);
      s.ring(v(7.3, 12.4, 3), X, 2, .5, .6, 7, BRASS, 0);
   }

   // ---------------------------------------------------------------- the Marshal

   /**
    * Oskarn, from the saddle up (mounted) or whole. Bones: rider, chest, helm, plume, cape0..8, armL/foreL, armR/foreR,
    * standard with flag0..5, sword, and on foot legL/shinL, legR/shinR.
    */
   private static void marshal(SculptProps s, boolean mounted) {
      if (mounted) {
         for (int q = -1; q <= 1; q += 2) {
            s.limb(v(q * 4, 46, -2), v(q * 9.6, 37, 8), 5, OLDIRON);
            s.disc(v(q * 10, 37, 8.6), v(q, .2, .4), 3, 1.6, 5, GOLD);
            s.limb(v(q * 9.8, 37, 8), v(q * 10.4, 24, 3), 4, OLDIRON);
            s.box(q * 10.4 - 2, 21, 1, q * 10.4 + 2, 24.5, 9, STEEL);
         }
      } else {
         // the same man on his own feet: hips at 27, all above moved down with him
         for (int q = -1; q <= 1; q += 2) {
            String l = q > 0 ? "L" : "R";
            s.bone("leg" + l, "rider", v(q * 4, 27, -1));
            s.limb(v(q * 4, 28, -1), v(q * 5, 14.6, 0), 5.4, INK);
            s.bar(v(q * 4.4, 26, 1.6), v(q * 5, 16, 2.6), X, 5.4, 1.6, OLDIRON);
            s.disc(v(q * 5, 14.6, 2.6), Z, 3, 1.8, 6, GOLD);
            s.bone("shin" + l, "leg" + l, v(q * 5, 14.6, 0));
            s.limb(v(q * 5, 14.6, 0), v(q * 5.2, 3, -.6), 4.2, INK);
            s.bar(v(q * 5, 13, 1.9), v(q * 5.2, 3.4, 1.5), X, 4.8, 1.5, OLDIRON);
            s.box(q * 5.2 - 2.7, 0, -4, q * 5.2 + 2.7, 3.6, 4, OLDIRON);
            s.shard(v(q * 5.2, 1.6, 3), v(q * 5.2, .9, 9), 4, STEEL);
         }
         s.at(0, -18 * 1.7 / 16, 0, 0, 1.7);
         s.bone("rider", "root", null);
         for (int k = 0; k < 7; k++) {
            // the skirts of his coat
            double a = Math.toRadians(-150 + k * 50 + 0.0), x = Math.sin(a), z = Math.cos(a);
            s.bar(v(x * 6.4, 46, z * 4.6 - 1), v(x * 9.6, 27 + 4 * h(k, 2, 7), z * 7.6 - 1), v(z, 0, -x), 6.4, .9, k % 3 == 1 ? GOLD : BLOOD);
         }
      }
      s.bone("chest", "rider", v(0, 47, -1));
      s.box(-5.4, 43, -5, 5.4, 52, 3, INK);
      s.box(-8, 51, -6, 8, 66, 4, OLDIRON);
      s.bar(v(0, 66, 4.4), v(0, 52, 5.6), X, 13, 1.4, OLDIRON);
      s.bar(v(0, 65, 5.4), v(0, 45, 5.2), X, 5.4, .8, BLOOD);
      s.disc(v(0, 60, 6.3), Z, 2.6, 1.2, 6, GOLD);
      s.disc(v(0, 60, 6.9), Z, 1.2, 1.2, 4, EMBER);
      for (int k = 0; k < 3; k++) {
         s.bar(v(0, 52.4 - k * 2.7, 4.6 + k * .15), v(0, 49.2 - k * 2.7, 5 + k * .2), X, 11.6 - k * .8, 1.1, OLDIRON);
      }
      s.box(-6.4, 45.4, -5.5, 6.4, 47.4, 4.4, LEATHER);
      s.disc(v(0, 46.4, 4.8), Z, 1.7, 1.1, 5, GOLD);
      for (int i = 0; i < 9; i++) {
         s.bone("cape" + i, "chest", v(-8 + i * 2, 66, -6));
         double x = -8 + i * 2, x1 = x * 2.2 + 5 * h(i, 1, 9), y1 = (mounted ? 34 : 24) - 8 * h(i, 2, 9), z1 = (mounted ? -27 : -15) - (mounted ? 8 : 4) * h(i, 3, 9);
         double[] a = v(x, 66.4, -6 - (i & 1) * .5), b = v(x1, y1, z1), m = Sculpt.mix(a, b, .5);
         m[2] -= 2.4;
         s.bar(a, m, X, 3.4, .8, i == 4 ? GOLD : BLOOD);
         s.bar(Sculpt.mix(a, m, .96), b, X, 3.2 - 1.2 * h(i, 4, 9), .75, i == 4 ? GOLD : BLOOD);
      }
      s.bone("helm", "chest", v(0, 67, 0));
      s.disc(v(0, 66.6, -.4), Y, 5.4, 1.6, 6, OLDIRON);
      s.box(-3.8, 67, -4.6, 3.8, 76.6, 3.6, OLDIRON);
      s.bar(v(0, 77, 4), v(0, 67, 6), X, 2.4, 2.4, OLDIRON);
      s.box(-3.4, 71.6, 3.2, 3.4, 73.8, 4.3, INK);
      s.box(-3, 72, 4, 3, 73.4, 4.7, EMBER);
      s.box(-4.4, 76, -5, 4.4, 77.6, 4, GOLD);
      for (int k = 0; k < 3; k++) {
         s.box(-3.3 + k * 2.4, 68, 3.5, -2.3 + k * 2.4, 70.6, 4.4 + (k == 1 ? .8 : 0), INK);
      }
      s.bone("plume", "helm", v(0, 77.6, 1));
      for (int i = 0; i < 6; i++) {
         s.bar(v(0, 77.4, 2.4 - i * 1.4), v(0, 88 - i * 1.6, -.6 - i * 3), X, 1.6, 1.9, i % 3 == 1 ? GOLD : BLOOD);
      }
      for (int q = -1; q <= 1; q += 2) {
         String l = q > 0 ? "L" : "R";
         s.bone("arm" + l, "chest", v(q * 11, 63, -1));
         for (int i = 0; i < 3; i++) {
            s.bar(v(q * 7, 68 - i * 2.4, -1), v(q * (13.6 + i), 63.5 - i * 3, -1), Z, 11 - i, 1.4, i == 0 ? GOLD : OLDIRON);
         }
         s.limb(v(q * 11, 63, -1), v(q * 13, 51, 0), 4.4, OLDIRON);
         s.disc(v(q * 13.2, 51, 0), X, 2.8, 3, 5, OLDIRON);
         s.bone("fore" + l, "arm" + l, v(q * 13, 51, 0));
         s.limb(v(q * 13, 51, 0), v(q * 13, 40.6, 2), 3.6, OLDIRON);
         s.limb(v(q * 13, 48, .6), v(q * 13, 45.6, 1), 4.5, GOLD);
         s.box(q * 13 - 2.1, 37.4, .4, q * 13 + 2.1, 41, 4.2, INK);
         for (int f = 0; f < 4; f++) {
            s.limb(v(q * 13 - 1.5 + f, 38, 4), v(q * 13 - 1.5 + f, 36.6, 1.8), .85, PALEBONE);
         }
      }
      // the standard, in the right hand; upright when the arm hangs
      s.bone("standard", "foreR", v(-13, 39, 2.4));
      s.limb(v(-13, 13, 2.4), v(-13, 105, 2.4), 1.7, DARKWOOD);
      s.shard(v(-13, 104, 2.4), v(-13, 121, 2.4), 4.4, STEEL);
      s.shard(v(-13, 14, 2.4), v(-13, 7, 2.4), 2.4, RUST);
      s.limb(v(-11, 102, 2.4), v(-43, 101, 2.4), 1.3, DARKWOOD);
      s.disc(v(-13, 102, 3.4), Z, 2.6, 1.4, 5, GOLD);
      for (int k = 0; k < 3; k++) {
         s.limb(v(-13, 46 + k * 13, 2.4), v(-13, 48 + k * 13, 2.4), 2.3, k == 1 ? GOLD : OLDIRON);
      }
      for (int k = 0; k < 6; k++) {
         double x = -16.8 - k * 4.4, l = 25 + 9 * h(k, 3, 3), b = (k & 1) * .5, y = 101 - k * .2;
         Sculpt.Mat m = k == 2 ? GOLD : BLOOD;
         s.bone("flag" + k, "standard", v(x, y, 2.4));
         s.bar(v(x, y, 2.6 + b), v(x + .3, y - l * .55, 3.4 + b), X, 4.6, .7, m);
         s.bone("tail" + k, "flag" + k, v(x + .3, y - l * .54, 3.4 + b));
         s.bar(v(x + .3, y - l * .53, 3.4 + b), v(x - .2, y - l, 2 + b), X, 4.4 - 1.2 * h(k, 5, 5), .65, m);
         // an edge that burns and does not burn away
         s.bone("burn" + k, "tail" + k, v(x, y - l, 2 + b));
         s.box(x - 1.8, y - l - .5, 1.7 + b, x + 1.6, y - l + .7, 2.5 + b, k % 2 == 0 ? FIRE : FIREIN);
      }
      s.bone("sword", "foreR", v(-13, 39, 2.4));
      s.limb(v(-13, 39, -3), v(-13, 39, 6), 1.5, LEATHER);
      s.bar(v(-17.6, 39, 6.4), v(-8.4, 39, 6.4), Y, 1.8, 1.4, GOLD);
      s.bar(v(-13, 39, 6.6), v(-13, 39, 42), Y, 3.2, .8, STEEL);
      s.bar(v(-13, 39, 7), v(-13, 39, 38), Y, 1, 1.1, OLDIRON);
      s.shard(v(-13, 39, 41), v(-13, 39, 49), 2.2, STEEL);
      s.disc(v(-13, 39, -3.6), Z, 1.5, 1.3, 5, GOLD);
      // for the ending: the courier's tube, and the light that is all there is in him
      s.bone("order", "foreL", v(13, 38, 3));
      s.limb(v(10, 38.4, 4.4), v(16.6, 38.4, 4.4), 1.7, BRASS);
      s.limb(v(9.6, 38.4, 4.4), v(10.4, 38.4, 4.4), 2.2, BLOOD);
      s.bone("within", "chest", v(0, 67, -.4));
      s.disc(v(0, 67.6, -.4), Y, 3.2, .5, 6, COLD);
      if (mounted) {
         s.at(0, 0, 0, 0, 1.7);
         s.bone("rein", "chest", v(9, 40, 4));
         s.tube(v(13, 38, 4), v(3, 56, 32), 3, .8, LEATHER);
      }
   }

   // ---------------------------------------------------------------- crowds

   /** One of many: a small, still soldier of some 26 boxes, at a place in blocks, turned, on whatever bone is set. */
   private static void one(SculptProps s, double x, double y, double z, double turn, boolean slate, int seed, int arms) {
      s.at(x, y, z, turn, .94 + .12 * h(seed, 1, 1));
      Sculpt.Mat cloth = slate ? SLATE : BLOOD, iron = slate ? COLDIRON : OLDIRON;
      double lean = 1.6 * (h(seed, 2, 1) - .5);
      for (int q = -1; q <= 1; q += 2) {
         s.limb(v(q * 2.4, 18, 0), v(q * 3, 1.6, q * 1.2 + lean), 2.6, q > 0 ? INK : iron);
         s.box(q * 3 - 1.5, 0, q * 1.2 + lean - 1.8, q * 3 + 1.5, 1.9, q * 1.2 + lean + 3, iron);
      }
      s.box(-3.8, 18, -2.4, 3.8, 29.6, 2.2, INK);
      s.bar(v(0, 29.8, 2.5), v(0, 21.6, 3), X, 7.2, 1, iron);
      for (int k = 0; k < 3; k++) {
         s.bar(v(-2.4 + k * 2.4, 20, 2.7 + (k & 1) * .3), v(-2.7 + k * 2.7, 8.4 + 4 * h(seed, k, 3), 3.5 + (k & 1) * .4), X, 2.3, .5, cloth);
         s.bar(v(-2.7 + k * 2.7, 30, -2.7 - (k & 1) * .3), v(-3.3 + k * 3.3, 9 + 5 * h(seed, k, 4), -4.6 - (k & 1) * .4), X, 2.6, .5, cloth);
      }
      if (slate) {
         s.disc(v(0, 33.8, 0), Y, 2.8, 5, 4, iron);
         s.shard(v(0, 36, 0), v(0, 41, -.4), 2.3, iron);
      } else {
         s.box(-2.7, 31, -2.7, 2.7, 36.4, 2.7, iron);
         s.box(-3.1, 36.2, -3.1, 3.1, 37.2, 3.1, STEEL);
      }
      s.box(-1.7, 33.7, 2.5, 1.7, 34.4, 3.1, EMBER);
      for (int q = -1; q <= 1; q += 2) {
         if (slate) {
            s.disc(v(q * 5.8, 29, 0), v(q * .6, 1, 0), 2.8, 1.8, 3, iron);
         } else {
            s.bar(v(q * 3.6, 31, 0), v(q * 8.4, 29.6, 0), Z, 5.4, 1.2, iron);
         }
         if (arms == 0) {
            s.limb(v(q * 5.8, 29, 0), v(q * 6.6, 18, 3), 2, INK);
         } else if (arms == 1) {
            // both arms before him: pushing, or holding a pike level
            s.limb(v(q * 5.6, 28.4, 0), v(q * 4.6, 23, 7), 2.1, INK);
            s.box(q * 4.6 - 1.1, 21.8, 6.4, q * 4.6 + 1.1, 24, 8.8, PALEBONE);
         }
      }
   }

   private static void tallShield(SculptProps s, double x, double z, boolean slate) {
      Sculpt.Mat cloth = slate ? SLATE : BLOOD;
      for (int k = 0; k < 3; k++) {
         s.box(x - 5.9 + k * 4, 1.4, z - .5 - (k & 1) * -.4, x - 2.1 + k * 4, slate ? 25 + (k == 1 ? 2.6 : 0) : 26, z + .5 + (k & 1) * .4, k == 1 ? cloth : DARKWOOD);
      }
      s.bar(v(x - 6.2, 8, z + .9), v(x + 6.2, 8, z + .9), Y, 1, .7, OLDIRON);
      s.bar(v(x - 6.2, 21, z + .9), v(x + 6.2, 21, z + .9), Y, 1, .7, OLDIRON);
      s.disc(v(x, 14.6, z + 1.2), Z, 2.3, 1.2, 4, OLDIRON);
   }

   private static void press(SculptProps s) {
      for (int side = -1; side <= 1; side += 2) {
         boolean slate = side < 0;
         s.at(0, 0, 0, 0, 1);
         for (int i = 0; i < 7; i++) {
            double x = -7.2 + i * 2.4 + side * .15;
            s.blocksAt(0, 0, 0, 0);
            s.bone((slate ? "s" : "r") + i, "root", v(x, 0, side * 1.05));
            one(s, x, 0, side * 1.05, slate ? 0 : 180, slate, 300 + i + side * 20, 1);
            tallShield(s, 0, 9.6, slate);
         }
      }
   }

   /** The dead who look on, in eight bones: four on the hill, four on the crown of the bank. */
   private static void ranks(SculptProps s) {
      for (int g = 0; g < 8; g++) {
         boolean hill = g < 4;
         double mid = hill ? -24 + g * 12 : 0, back = -60 - (g & 1) * 5;
         double bank = Math.toRadians(-54 + (g - 4) * 36);
         double[] at = hill ? v(mid, GateA1Field.height(mid, back), back) : v(Math.sin(bank) * 33, 4, -22 - Math.cos(bank) * 33);
         s.blocksAt(0, 0, 0, 0);
         s.bone("rank" + g, "root", at);
         for (int i = 0; i < 6; i++) {
            double x, z, turn;
            if (hill) {
               x = mid - 5 + i * 2 + h(g, i, 1);
               z = back - 1.5 * (i & 1) + h(g, i, 2);
               turn = 14 * (h(g, i, 3) - .5);
            } else {
               double a = bank + Math.toRadians(-12.5 + i * 5);
               x = Math.sin(a) * 33;
               z = -22 - Math.cos(a) * 33;
               turn = -Math.toDegrees(a);
            }
            double y = GateA1Field.height(x, z);
            one(s, x, y, z, turn, false, g * 10 + i, 0);
            s.limb(v(-7.4, 1, 4), v(-7.6, 62, 4.4), 1, DARKWOOD);
            s.shard(v(-7.6, 61, 4.4), v(-7.7, 70, 4.6), 1.9, STEEL);
         }
      }
   }

   /** One side of the square: seven men with levelled pikes, looking in. The art moves the bone "side" out and in. */
   private static void square(SculptProps s) {
      s.bone("side", "root", v(0, 0, 0));
      for (int i = 0; i < 7; i++) {
         one(s, -9 + i * 3, 0, -.6 * (i & 1), 0, i % 2 == 0, 500 + i, 1);
         s.limb(v(-4.6, 21, -14), v(-4.4, 25, 44), 1, DARKWOOD);
         s.shard(v(-4.4, 25, 43), v(-4.4, 25.6, 52), 2.1, STEEL);
      }
   }

   private static void shieldwall(SculptProps s) {
      for (int i = 0; i < 5; i++) {
         double x = -4 + i * 2;
         s.blocksAt(0, 0, 0, 0);
         s.bone("m" + i, "root", v(x, 0, 0));
         one(s, x, 0, 0, 0, false, 700 + i, 0);
         s.limb(v(-7.6, .6, 3), v(-7.8, 58, 2.4), 1, DARKWOOD);
         s.shard(v(-7.8, 57, 2.4), v(-7.9, 66, 2.3), 1.9, STEEL);
         s.bone("shield" + i, "m" + i, v(0, 1, 8));
         tallShield(s, 0, 8, false);
      }
   }

   private static void wave(SculptProps s) {
      for (int i = 0; i < 12; i++) {
         double x = (i - 5.5) * 5, u = .92 + .08 * h(i, 9, 9);
         s.blocksAt(0, 0, 0, 0);
         s.bone("w" + i, "root", v(x, 0, 0));
         s.at(x, 0, 0, 0, u);
         s.limb(v(0, 38, -17), v(0, 39, 13), 7, INK);
         for (int k = 0; k < 5; k++) {
            for (int q = -1; q <= 1; q += 2) {
               s.limb(v(q * 2, 40, 9 - k * 5), v(q * 6.6, 34, 9.6 - k * 5), 1.4, PALEBONE);
            }
         }
         s.limb(v(0, 38, 11), v(0, 56, 23), 5, PALEBONE);
         s.bar(v(0, 60, 22), v(0, 50, 37), X, 5.4, 6, PALEBONE);
         s.box(-3.4, 55, 27, 3.4, 57, 30, EMBER);
         for (int q = -1; q <= 1; q += 2) {
            for (int k = 0; k < 5; k++) {
               s.bar(v(q * 5.2, 41, 12 - k * 6.4), v(q * (8.6 + (k & 1)), 17 + 8 * h(i, k, q + 2), 8 - k * 6.4), Z, 6, .8, k % 3 == 1 ? OLDIRON : BLOOD);
            }
            s.bar(v(q * 1.6, 34, -14), v(q * 3, 22, -31), X, 2.2, 1, INK);
         }
         // his rider, low over the neck behind a lance
         s.box(-4, 41, -6, 4, 53, 2, OLDIRON);
         s.bar(v(-8.4, 53, -1), v(8.4, 53, -1), Z, 6, 1.6, OLDIRON);
         s.box(-2.8, 53.4, -1.4, 2.8, 60, 4.2, OLDIRON);
         s.box(-1.9, 56.4, 4, 1.9, 57.2, 4.7, EMBER);
         s.limb(v(-7, 46, -12), v(-7, 41, 56), 1.6, DARKWOOD);
         s.shard(v(-7, 41, 55), v(-7, 40, 68), 2.8, STEEL);
         for (int k = 0; k < 3; k++) {
            s.bar(v(-3 + k * 3, 52, -6), v(-4 + k * 4, 40 + 4 * h(i, k, 6), -23), X, 2.9, .7, BLOOD);
         }
         s.blocksAt(0, 0, 0, 0);
         for (int q = -1; q <= 1; q += 2) {
            s.bone("a" + i + (q > 0 ? "L" : "R"), "w" + i, v(x + q * .27, 2 * u, .7 * u));
            s.at(x, 0, 0, 0, u);
            s.limb(v(q * 4.4, 35, 11), v(q * 4.8, 17, 12), 3.6, INK);
            s.limb(v(q * 4.8, 17, 12), v(q * 4.8, 2, 8), 2.3, PALEBONE);
            s.box(q * 4.8 - 2, 0, 6, q * 4.8 + 2, 4, 11, OLDIRON);
            s.blocksAt(0, 0, 0, 0);
            s.bone("b" + i + (q > 0 ? "L" : "R"), "w" + i, v(x + q * .27, 2 * u, -.95 * u));
            s.at(x, 0, 0, 0, u);
            s.limb(v(q * 4.4, 35, -15), v(q * 5, 19, -12), 4.2, INK);
            s.limb(v(q * 5, 19, -12), v(q * 5, 3, -18), 2.3, PALEBONE);
            s.box(q * 5 - 2, 0, -21, q * 5 + 2, 4, -16, OLDIRON);
            s.blocksAt(0, 0, 0, 0);
         }
      }
   }

   // ---------------------------------------------------------------- what stands on the field

   private static final int BANNERS = 108, NEAR = 48;

   static int banners() {
      return BANNERS;
   }

   /** Where a banner stands: x, foot, z, height of its cloth's top, which way its cloth hangs, 1 for slate. Null if there is none with this number. */
   static double[] banner(int i) {
      for (int k = 0; k < 40; k++) {
         int q = i * 53 + k * 7919;
         double x, z;
         if (i < NEAR) {
            x = (h(q, 1, 21) - .5) * 146;
            z = -46 + h(q, 2, 21) * 103;
         } else {
            // thickest up the hill, some along the edges
            double t = h(q, 3, 21);
            x = i % 5 == 0 ? (t < .5 ? -1 : 1) * (73.5 + 5 * h(q, 1, 21)) : -6 + (h(q, 1, 21) + h(q, 4, 21) - 1) * 78;
            z = i % 5 == 0 ? -48 + h(q, 2, 21) * 112 : -58 - 34 * h(q, 2, 21);
         }
         if (free(x, z, 2.4)) {
            return new double[] {x, GateA1Field.height(x, z), z, i < NEAR ? 5 + 2 * h(q, 5, 21) : 6 + 3.5 * h(q, 5, 21), h(q, 6, 21) * 360, h(q, 7, 21) < .5 ? 1 : 0};
         }
      }
      return null;
   }

   /** Nobody walks within so far of it, and no tower stands there. */
   private static boolean free(double x, double z, double wide) {
      if (Math.abs(x) > 79 || z < -95 || z > 79 || Math.hypot(x + 56, z + 66) < 12 || Math.hypot(x - 52, z + 58) < 12) {
         return false;
      }
      for (int a = 0; a < 8; a++) {
         if (GateA1Field.walked(x + Math.cos(a * Math.PI / 4) * wide, z + Math.sin(a * Math.PI / 4) * wide)) {
            return false;
         }
      }
      return !GateA1Field.walked(x, z);
   }

   /** Every banner's cloth is a bone of its own: it sways, and at the end it lets go. */
   private static void colours(SculptProps s) {
      for (int i = 0; i < BANNERS; i++) {
         double[] b = banner(i);
         if (b == null) {
            continue;
         }
         s.blocksAt(0, 0, 0, 0);
         s.bone("c" + i, "root", v(b[0], b[1] + b[3], b[2]));
         s.blocksAt(b[0], b[1], b[2], b[4]);
         drape(s, -1.25, b[3], .08, i < NEAR ? 5 : 4, i < NEAR ? .5 : .62, 2.7 + 1.4 * h(i, 3, 3), b[5] > 0, i);
      }
   }

   /** The bone of the hall that covers this place: its light is looked up at each one's middle. */
   private static void part(SculptProps s, double x, double z) {
      int a = Math.floorDiv((int)Math.floor(x) + 80, 20), b = Math.floorDiv((int)Math.floor(z) + 96, 20);
      s.blocksAt(0, 0, 0, 0);
      s.bone("p" + a + "_" + b, "root", v(0, 0, 0));
   }

   private static void hall(SculptProps s) {
      for (int i = 0; i < BANNERS; i++) {
         double[] b = banner(i);
         if (b == null) {
            continue;
         }
         part(s, b[0], b[2]);
         s.blocksAt(b[0], b[1], b[2], b[4]);
         s.limb(v(0, -.6, 0), v(0, b[3] + .5, 0), .17, DARKWOOD);
         s.limb(v(-1.35, b[3] + .06, 0), v(1.35, b[3] + .06, 0), .12, DARKWOOD);
         s.shard(v(0, b[3] + .4, 0), v(0, b[3] + 1.2, 0), .26, STEEL);
      }
      // the field of spears
      int stood = 0;
      for (int i = 0; i < 9000 && stood < 1150; i++) {
         double x = (h(i, 1, 1) - .5) * 158, z = -95 + h(i, 2, 1) * 172;
         boolean hill = z < -50;
         if (!hill && h(i, 8, 1) > .42 || !free(x, z, 1.3)) {
            continue;
         }
         stood++;
         double y = GateA1Field.height(x, z), l = 2.6 + 2.6 * h(i, 3, 1), tx = (h(i, 4, 1) - .5) * 2, tz = (h(i, 5, 1) - .5) * 2;
         part(s, x, z);
         double[] t = v(x + tx, y + l, z + tz);
         s.limb(v(x, y - .4, z), t, .12, i % 3 == 0 ? OLDIRON : DARKWOOD);
         s.shard(t, v(t[0] + tx * .16, t[1] + .7, t[2] + tz * .16), .22, STEEL);
         if (i % 9 == 0) {
            // a rag still tied to it
            boolean slate = h(i, 9, 1) < .5;
            s.bar(v(t[0], t[1] - .3, t[2]), v(t[0] + .5, t[1] - 1.3 - h(i, 6, 1), t[2] + .3), X, .5, .06, slate ? SLATE : BLOOD);
         }
         if (stood % 9 == 0 && i % 2 == 0 || stood % 8 == 0) {
            fallen(s, x + .8, y, z + .4, i);
         }
      }
      // spears lean out along the crown of every bank
      for (int i = 0; i < 150; i++) {
         double a = Math.PI * 2 * i / 150, x = Math.sin(a) * 34.8, z = -22 - Math.cos(a) * 34.8;
         if (Math.abs(x) < 7 && z > 0 || Math.abs(z + 22) < 6 || h(i, 1, 31) < .3 || GateA1Field.height(x, z) < 3) {
            continue;
         }
         stake(s, x, z, Math.sin(a), -Math.cos(a), i);
      }
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 32; i++) {
            double z = 14 + i * 1.4;
            if (Math.abs(z - 46) > 6.4) {
               stake(s, side * 43.4, z, -side, 0, i + 200 + side * 40);
            }
            double x = side * (45 + i * .95);
            if (Math.abs(Math.abs(x) - 60) > 7) {
               stake(s, x, 13.4, 0, -1, i + 300 + side * 40);
            }
         }
         for (int i = 0; i < 16; i++) {
            double x = side * (7 + i * 1.9);
            stake(s, x, 32, 0, i % 2 == 0 ? 1 : -1, i + 400 + side * 40);
         }
      }
      // the north edge: stakes in a double row, so that nobody wonders why they cannot climb the hill
      for (int i = 0; i < 74; i++) {
         double x = -74 + i * 2.02;
         if (Math.hypot(x, -50 + 22) > 34.6) {
            stake(s, x, -50 - (i & 1) * .7, .3 * (h(i, 1, 32) - .5), 1, i + 500);
         }
      }
      tents(s);
      for (int[] f : GateA1Field.FIRES) {
         fire(s, f[0], f[1], .8);
      }
      cook(s, 4, 47);
      // the road: a milestone, a cart that lost its wheels, the wheels
      part(s, 6, 70);
      s.blocksAt(6.4, 5, 68, 12);
      s.box(-.45, 0, -.3, .45, 1.5, .3, Sculpt.STONE);
      s.disc(v(0, 1.5, 0), Z, .45, .6, 5, Sculpt.STONE);
      s.box(-.28, .7, .28, .28, .82, .34, INK);
      s.box(-.2, 1, .28, .2, 1.12, .34, INK);
      wheel(s, -6.2, 5.9, 69, 25, 74);
      wheel(s, -5.5, 5.15, 66.4, 70, 8);
      s.blocksAt(-6.4, 5, 73, -14);
      s.bar(v(-1, .5, -1.8), v(-1, 1.1, 1.8), X, .2, .24, DARKWOOD);
      s.bar(v(.5, .3, -1.8), v(.5, .9, 1.8), X, .2, .24, DARKWOOD);
      for (int k = 0; k < 6; k++) {
         s.bar(v(-1.2, .72 + k * .1, -1.5 + k * .56), v(.7, .5 + k * .1, -1.5 + k * .56), Z, .5, .08, k % 2 == 0 ? Sculpt.SPRUCE : DARKWOOD);
      }
   }

   private static void stake(SculptProps s, double x, double z, double ox, double oz, int seed) {
      part(s, x, z);
      double y = GateA1Field.height(x, z), l = 1.9 + 1.2 * h(seed, 1, 33), q = .7 + .7 * h(seed, 2, 33), k = .7 * (h(seed, 3, 33) - .5);
      double[] t = v(x + ox * q + oz * k, y + l, z + oz * q + ox * k);
      s.limb(v(x, y - .5, z), t, .16, DARKWOOD);
      s.shard(t, v(t[0] + ox * .3, t[1] + .75, t[2] + oz * .3), .24, seed % 4 == 0 ? STEEL : DARKWOOD);
   }

   private static void fallen(SculptProps s, double x, double y, double z, int seed) {
      boolean slate = h(seed, 11, 1) < .5;
      s.at(x, y, z, h(seed, 7, 1) * 360, 1);
      Sculpt.Mat cloth = slate ? SLATE : BLOOD, iron = slate ? COLDIRON : OLDIRON;
      s.box(-4, 0, -9, 4, 3.6, 3, iron);
      s.box(-4.5, .2, -8, 4.5, 2.6, -3, cloth);
      s.box(-2.8, .1, 4.4, 2.8, 5.2, 10, slate ? COLDIRON : PALEBONE);
      s.limb(v(4, 1.6, 1), v(11, .9, 5), 2.2, iron);
      s.limb(v(-3, 1.6, -9), v(-4.6, 1, -20), 2.9, INK);
      s.limb(v(3, 1.6, -9), v(5.4, 1, -19), 2.9, INK);
      s.disc(v(-10, 2.6, 0), v(.4, 1, .2), 7, 1, 5, cloth);
      s.disc(v(-10, 3.4, 0), v(.4, 1, .2), 2, 1.4, 4, iron);
   }

   private static void tents(SculptProps s) {
      int n = 0;
      for (int[] t : GateA1Field.TENTS) {
         part(s, t[0], t[1]);
         boolean slate = n % 3 == 1;
         s.blocksAt(t[0], 0, t[1], t[2]);
         s.limb(v(0, 0, -2), v(0, 3.7, -2), .16, DARKWOOD);
         s.limb(v(0, 0, 1.9), v(0, 3.7, 1.9), .16, DARKWOOD);
         s.limb(v(0, 3.6, -2.4), v(0, 3.6, 2.4), .14, DARKWOOD);
         for (int q = -1; q <= 1; q += 2) {
            for (int k = 0; k < 6; k++) {
               double z = -1.9 + k * .76, sag = .12 * Math.sin(k * 1.9);
               if (q > 0 && k == n % 5 && n % 2 == 0) {
                  // a breadth of it is gone
                  s.bar(v(0, 3.62, z), v(q * .8, 2.6, z), Z, .7, .07, CANVAS);
                  continue;
               }
               s.bar(v(q * .02, 3.64, z), v(q * 1.45, 1.75 + sag, z), Z, .78, .08, (k + n) % 4 == 0 ? slate ? SLATE : BLOOD : CANVAS);
               s.bar(v(q * 1.42, 1.79 + sag, z), v(q * 2.4, .12, z), Z, .77, .07, CANVAS);
            }
            s.limb(v(q * 1.4, 1.8, 2.2), v(q * 3.2, 0, 2.7), .06, ROPE);
            s.limb(v(q * 1.4, 1.8, -2.2), v(q * 3.2, 0, -2.7), .06, ROPE);
            s.bar(v(q * .1, 3.4, 2.1), v(q * 1.5, .3, 2.5), Z, .1, 1.1, CANVAS);
         }
         // inside, seen past the flap: straw, a helm, a lantern gone out
         s.box(-1.2, 0, -1.4, 1.2, .22, .8, ROPE);
         s.box(-.3, .2, .9, .3, .75, 1.45, slate ? COLDIRON : OLDIRON);
         s.limb(v(1.9, 0, 2.9), v(1.7, 2.4, 2.6), .09, DARKWOOD);
         s.disc(v(1.7, 1.5, 2.95), Z, .55, .1, 5, slate ? SLATE : BLOOD);
         n++;
      }
   }

   private static void fire(SculptProps s, double x, double z, double size) {
      part(s, x, z);
      double y = GateA1Field.height(x, z);
      s.blocksAt(x, y, z, 0);
      for (int k = 0; k < 7; k++) {
         double a = Math.PI * 2 * k / 7;
         s.disc(v(Math.cos(a) * size, .1, Math.sin(a) * size), v(.2 * Math.cos(k), 1, .2 * Math.sin(k)), .26 * size, .24, 3, Sculpt.STONE);
         s.limb(v(Math.cos(a + .3) * size * .78, .08, Math.sin(a + .3) * size * .78), v(0, .5 * size, 0), .15, k % 2 == 0 ? DARKWOOD : INK);
      }
      s.disc(v(0, .07, 0), Y, size * .72, .1, 5, FIRE);
      flames(s, size, 5, (int)(x * 7 + z));
   }

   private static void flames(SculptProps s, double size, int n, int seed) {
      for (int k = 0; k < n; k++) {
         double a = Math.PI * 2 * k / n, r = .26 * size;
         s.shard(v(Math.cos(a) * r, .1, Math.sin(a) * r), v(Math.cos(a) * r * .5, (.7 + .6 * h(k, seed, 1)) * size, Math.sin(a) * r * .5), .32 * size, FIRE);
      }
      s.shard(v(0, .1, 0), v(.05, 1.05 * size, 0), .3 * size, FIREIN);
   }

   /** The pot over the fencers' fire. */
   private static void cook(SculptProps s, double x, double z) {
      part(s, x, z);
      s.blocksAt(x, 0, z, 35);
      s.limb(v(-1.3, 0, 0), v(-1.1, 2, 0), .12, DARKWOOD);
      s.limb(v(1.3, 0, 0), v(1.1, 2, 0), .12, DARKWOOD);
      s.limb(v(-1.5, 1.96, 0), v(1.5, 1.96, 0), .1, OLDIRON);
      s.limb(v(0, 1.95, 0), v(0, 1.5, 0), .06, OLDIRON);
      s.disc(v(0, 1.2, 0), Y, .42, .5, 6, INK);
      s.disc(v(0, 1.46, 0), Y, .47, .08, 6, OLDIRON);
      for (int k = 0; k < 2; k++) {
         s.box(-2.6 + k * 4.4, 0, 1 + k * .3, -1.4 + k * 4.4, .55, 1.6 + k * .3, k == 0 ? Sculpt.SPRUCE : DARKWOOD);
      }
   }

   private static void wheel(SculptProps s, double x, double y, double z, double turn, double tilt) {
      s.blocksAt(x, y, z, turn);
      double a = Math.toRadians(tilt);
      double[] n = v(Math.sin(a), Math.cos(a), 0);
      s.ring(v(0, 0, 0), n, 1, .16, .18, 14, DARKWOOD, .1);
      s.disc(v(0, 0, 0), n, .24, .34, 4, OLDIRON);
      double[] u = v(0, 0, 1), w = Sculpt.cross(n, u);
      for (int k = 0; k < 8; k++) {
         if (k == 3) {
            continue;
         }
         double b = Math.PI * 2 * k / 8;
         s.limb(v(0, 0, 0), v((u[0] * Math.cos(b) + w[0] * Math.sin(b)) * .95, (u[1] * Math.cos(b) + w[1] * Math.sin(b)) * .95, (u[2] * Math.cos(b) + w[2] * Math.sin(b)) * .95), .11, Sculpt.SPRUCE);
      }
   }

   private static void towers(SculptProps s) {
      for (int side = -1; side <= 1; side += 2) {
         boolean slate = side > 0;
         double tx = slate ? 52 : -56, tz = slate ? -58 : -66, foot = GateA1Field.height(tx, tz);
         s.blocksAt(0, 0, 0, 0);
         s.bone("frame" + (slate ? "S" : "R"), "root", v(tx, foot, tz));
         s.blocksAt(tx, foot, tz, 0);
         for (int f = 0; f < 5; f++) {
            double w = 6.75 - f * .35;
            for (int q = -1; q <= 1; q += 2) {
               s.limb(v(-w, 4 + f * 8, q * (w + .7)), v(w, 11 + f * 8, q * (w + .5)), .5, DARKWOOD);
               s.limb(v(w, 4 + f * 8, q * (w + .75)), v(-w, 11 + f * 8, q * (w + .55)), .5, DARKWOOD);
               s.limb(v(q * (w + .7), 4 + f * 8, -w), v(q * (w + .5), 11 + f * 8, w), .5, DARKWOOD);
            }
            s.disc(v(-w - .2, 3.5 + f * 8, w + .6), Z, .5, .3, 4, OLDIRON);
            s.disc(v(w + .2, 3.5 + f * 8, w + .6), Z, .5, .3, 4, OLDIRON);
         }
         s.limb(v(0, 44, 0), v(.4, 60, 0), .6, DARKWOOD);
         s.shard(v(.4, 59.6, 0), v(.4, 62.6, 0), .9, STEEL);
         // cloth down its face, each breadth a bone
         for (int k = 0; k < 7; k++) {
            double x = -6 + k * 2, l = 10 + 8 * h(k, side + 3, 2);
            s.blocksAt(0, 0, 0, 0);
            s.bone("face" + (slate ? "S" : "R") + k, "root", v(tx + x, foot + 43, tz + 6.2));
            s.blocksAt(tx, foot, tz, 0);
            Sculpt.Mat m = slate ? SLATE : k == 3 ? GOLD : BLOOD;
            s.bar(v(x, 43, 6.2), v(x + .2, 43 - l * .5, 7.2 + (k & 1) * .2), X, 2, .24, m);
            s.bar(v(x + .2, 43.2 - l * .5, 7.2 + (k & 1) * .2), v(x, 43 - l, 7 + (k & 1) * .2), X, 1.9 - .7 * h(k, 5, side + 2), .22, m);
         }
         for (int k = 0; k < 6; k++) {
            s.blocksAt(0, 0, 0, 0);
            s.bone("flag" + (slate ? "S" : "R") + k, k == 0 ? "root" : "flag" + (slate ? "S" : "R") + (k - 1), v(tx + 1 + k * 1.8 - .9, foot + 59 - k * .3, tz));
            s.blocksAt(tx, foot, tz, 0);
            s.bar(v(1 + k * 1.8, 59 - k * .3, .2 * (k & 1)), v(1.3 + k * 1.8, 52 - (slate ? Math.abs(k - 2.5) - 1 : 1.6 * h(k, 4, 4)), .3 + .2 * (k & 1)), X, 1.9, .22, slate ? SLATE : k == 2 ? GOLD : BLOOD);
         }
         s.blocksAt(0, 0, 0, 0);
         s.bone("fire" + (slate ? "S" : "R"), "root", v(tx, foot + 29, tz + 3));
         for (int k = 0; k < 7; k++) {
            double x = tx - 2.4 + k * .8;
            s.blocksAt(0, 0, 0, 0);
            s.shard(v(x, foot + 28.8, tz + 3 + (k & 1) * .4), v(x + .3, foot + 31 + 2.4 * h(k, side + 9, 1), tz + 3), 1.1, k % 3 == 1 ? FIREIN : FIRE);
         }
      }
   }

   private static void engine(SculptProps s) {
      // it lies with its foot to the south: the wheels it came on stand in the air
      s.blocksAt(0, 0, 0, 0);
      s.bone("wheels", "root", v(0, 0, 0));
      for (int q = -1; q <= 1; q += 2) {
         for (int y = 0; y < 2; y++) {
            double x = 60 + q * 7.8, h0 = 2.4 + y * 4.6;
            s.ring(v(x, h0, 52.6), X, 2.1, .5, .7, 14, DARKWOOD, 0);
            s.ring(v(x + q * .1, h0, 52.6), X, 2.42, .16, .8, 14, RUST, 0);
            s.disc(v(x, h0, 52.6), X, .6, 1.1, 5, OLDIRON);
            for (int k = 0; k < 6; k++) {
               double a = Math.PI * k / 6 + q * .3;
               s.limb(v(x, h0 - Math.sin(a) * 2, 52.6 - Math.cos(a) * 2), v(x, h0 + Math.sin(a) * 2, 52.6 + Math.cos(a) * 2), .3, Sculpt.SPRUCE);
            }
         }
      }
      s.limb(v(51, 2.4, 52.6), v(69, 2.4, 52.6), .5, OLDIRON);
      // the ram that hung in it, its head broken through the top end
      s.bone("ram", "root", v(60, 8.6, 32));
      for (int k = 0; k < 6; k++) {
         s.limb(v(63.6, 7.4, 22 + k * 3), v(63.6, 7.4, 25.1 + k * 3), k % 2 == 0 ? 1.1 : 1.2, DARKWOOD);
      }
      s.limb(v(63.6, 7.4, 40), v(63.6, 7.4, 42.4), 1.7, OLDIRON);
      s.shard(v(63.6, 7.4, 42), v(63.6, 7.4, 45), 1.7, OLDIRON);
      for (int k = 0; k < 2; k++) {
         for (int i = 0; i < 8; i++) {
            s.box(63.5 + (i & 1) * .06, 7.9 + i * .14, 25.9 + k * 12, 63.7 + (i & 1) * .06, 8.1 + i * .14, 26.1 + k * 12 + (i & 1) * .1, OLDIRON);
         }
      }
      // chains from the roof, each a bone: they swing
      for (int k = 0; k < 6; k++) {
         double x = 57 + 6 * h(k, 1, 41), z = 18 + k * 6.6;
         s.blocksAt(0, 0, 0, 0);
         s.bone("chain" + k, "root", v(x, 9, z));
         for (int i = 0; i < 9; i++) {
            boolean turn = (i & 1) == 0;
            s.box(x - (turn ? .12 : .04), 8.7 - i * .3, z - (turn ? .04 : .12), x + (turn ? .12 : .04), 9 - i * .3, z + (turn ? .04 : .12), OLDIRON);
         }
         s.limb(v(x, 6.3, z), v(x + .3, 5.9, z), .12, RUST);
      }
      // the stair that led up through it lies along its wall
      s.bone("wheels", "root", null);
      for (int k = 0; k < 5; k++) {
         double z = 16 + k * 8;
         s.limb(v(55.3, .5, z), v(55.3, 6, z + 6), .2, Sculpt.SPRUCE);
         s.limb(v(56.4, .5, z), v(56.4, 6, z + 6), .2, Sculpt.SPRUCE);
         for (int i = 0; i < 7; i++) {
            if (h(k, i, 42) > .2) {
               s.limb(v(55.2, 1.1 + i * .75, z + .65 + i * .82), v(56.5, 1.1 + i * .75, z + .65 + i * .82), .14, DARKWOOD);
            }
         }
      }
      // light through the boards: thin and dusty
      for (int k = 0; k < 7; k++) {
         double z = 17 + k * 5.4;
         s.box(54.62, .02, z, 54.7, .1, z + 1.4, FIRE);
      }
   }

   private static void wagon(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("wagon", "root", v(0, 0, 0));
      for (int k = 0; k < 6; k++) {
         s.box(-2.3 + k * .78, 1.05, -1, -1.55 + k * .78, 1.2 + (k & 1) * .02, 1, k % 2 == 0 ? Sculpt.SPRUCE : DARKWOOD);
      }
      for (int q = -1; q <= 1; q += 2) {
         s.box(-2.4, 1.18, q * 1.06 - .07, 2.4, 1.52, q * 1.06 + .07, DARKWOOD);
         s.box(-2.3, 1.55, q * 1.1 - .06, 1.4, 1.86, q * 1.1 + .06, Sculpt.SPRUCE);
         for (int k = 0; k < 4; k++) {
            s.box(-2.2 + k * 1.4, .9, q * 1.2 - .06, -2.05 + k * 1.4, 1.95, q * 1.2 + .06, OLDIRON);
         }
         for (int e = -1; e <= 1; e += 2) {
            s.bone("wheel" + q + e, "wagon", v(e * 1.5, .85, q * 1.36));
            s.ring(v(e * 1.5, .85, q * 1.36), Z, .74, .16, .16, 12, DARKWOOD, 0);
            s.ring(v(e * 1.5, .85, q * 1.36), Z, .84, .06, .2, 12, OLDIRON, 0);
            s.disc(v(e * 1.5, .85, q * 1.38), Z, .2, .3, 4, OLDIRON);
            for (int k = 0; k < 4; k++) {
               double a = Math.PI * k / 4;
               s.limb(v(e * 1.5 - Math.cos(a) * .7, .85 - Math.sin(a) * .7, q * 1.36), v(e * 1.5 + Math.cos(a) * .7, .85 + Math.sin(a) * .7, q * 1.36), .1, Sculpt.SPRUCE);
            }
            s.bone("wagon", "root", null);
         }
      }
      s.limb(v(2.3, 1, .3), v(4.1, .35, .1), .14, DARKWOOD);
      s.box(-2, 1.2, -.7, -.9, 1.85, .3, Sculpt.SPRUCE);
      s.disc(v(.6, 1.55, -.3), Y, .4, .7, 5, DARKWOOD);
      s.disc(v(.6, 1.55, -.3), Y, .43, .12, 5, OLDIRON);
      s.bone("chains", "wagon", v(0, 1, 0));
      for (int i = 0; i < 12; i++) {
         s.box(-2.6 - i * .22, 1 - .05 * i * (11 - i) / 6.0, 1.3, -2.42 - i * .22, 1.1 - .05 * i * (11 - i) / 6.0, 1.36 + (i & 1) * .08, OLDIRON);
      }
   }

   private static void bonfire(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int k = 0; k < 9; k++) {
         double a = Math.PI * 2 * k / 9;
         s.limb(v(Math.cos(a) * 1.5, 0, Math.sin(a) * 1.5), v(Math.cos(a + .5) * .2, 2.1, Math.sin(a + .5) * .2), .22, k % 3 == 0 ? INK : DARKWOOD);
         s.disc(v(Math.cos(a + .35) * 1.8, .12, Math.sin(a + .35) * 1.8), v(.2, 1, .1), .34, .3, 3, Sculpt.STONE);
      }
      s.disc(v(0, .08, 0), Y, 1.35, .12, 6, FIRE);
      s.bone("flame", "root", v(0, .2, 0));
      flames(s, 2, 6, 5);
   }

   private static void hedge(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("beam", "root", v(0, 0, 0));
      s.limb(v(-3, .95, 0), v(3, .95, 0), .34, DARKWOOD);
      for (int k = 0; k < 7; k++) {
         double x = -2.7 + k * .9, q = .16 * (h(k, 1, 51) - .5);
         s.blocksAt(0, 0, 0, 0);
         s.bone("k" + k, "root", v(x, .95, 0));
         for (int i = -1; i <= 1; i += 2) {
            double[] a = v(x + q + i * .1, -.1, i * 1.05), b = v(x - q + i * .1, 2, -i * 1.1);
            s.limb(a, b, .2, DARKWOOD);
            s.shard(b, v(b[0], b[1] + .4, b[2] - i * .42), .26, k % 2 == 0 ? STEEL : PALEBONE);
         }
      }
      s.bone("beam", "root", null);
      for (int i = 0; i < 18; i++) {
         double x = -2.9 + i * .34;
         s.box(x - .1, .7 - .12 * Math.sin(i * .9), .24 + (i & 1) * .05, x + .1, .84 - .12 * Math.sin(i * .9), .34 + (i & 1) * .05, OLDIRON);
      }
      for (int k = 0; k < 3; k++) {
         s.bar(v(-2 + k * 2, 1.06, .3), v(-1.9 + k * 2, .2 + .2 * k, .7), X, .5, .06, k == 1 ? SLATE : BLOOD);
      }
   }

   private static void beacon(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int k = 0; k < 3; k++) {
         double a = Math.PI * 2 * k / 3 + .5;
         double[] f = v(Math.cos(a) * 1.2, -.2, Math.sin(a) * 1.2), t = v(-Math.cos(a) * .75, 4.4, -Math.sin(a) * .75);
         s.limb(f, t, .16, DARKWOOD);
         s.shard(t, v(t[0] * 1.35, 5.2, t[2] * 1.35), .3, STEEL);
      }
      s.limb(v(0, 2, -.2), v(0, 2, .2), .5, ROPE);
      s.disc(v(0, 2.7, 0), Y, .5, .14, 6, OLDIRON);
      s.ring(v(0, 3, 0), Y, .75, .1, .16, 12, OLDIRON, 0);
      s.ring(v(0, 3.4, 0), Y, .95, .12, .2, 14, OLDIRON, 0);
      for (int k = 0; k < 9; k++) {
         double a = Math.PI * 2 * k / 9;
         s.limb(v(Math.cos(a) * .45, 2.7, Math.sin(a) * .45), v(Math.cos(a) * 1.02, 3.62, Math.sin(a) * 1.02), .1, OLDIRON);
      }
      s.disc(v(0, 3, 0), Y, .62, .3, 5, FIRE);
      s.bone("flame", "root", v(0, 3, 0));
      s.blocksAt(0, 3, 0, 0);
      flames(s, 1.7, 6, 9);
      s.shard(v(.1, .3, .1), v(0, 3, 0), .7, FIRE);
   }

   private static void arrow(SculptProps s) {
      // pointing south, its middle at the origin
      s.at(0, 0, 0, 0, 1);
      s.bone("arrow", "root", v(0, 0, 0));
      s.limb(v(0, 0, -9), v(0, 0, 7), .75, DARKWOOD);
      s.shard(v(0, 0, 6.6), v(0, 0, 11.4), 1.5, STEEL);
      s.bar(v(0, 0, -9), v(0, 0, -5), X, 2.4, .3, PALEBONE);
      s.bar(v(0, 0, -9), v(0, 0, -5), Y, 2.4, .3, PALEBONE);
      s.bone("glow", "arrow", v(0, 0, 0));
      s.limb(v(0, 0, -8.4), v(0, 0, 6), 1.2, FIREIN);
   }

   private static void courier(SculptProps s) {
      // the horse first, lying with its legs folded under it, long dead
      s.at(0, 0, -.9, 90, .8);
      s.bone("horse", "root", v(0, 6, 0));
      s.limb(v(0, 11, -19), v(0, 12.4, 14), 2.6, PALEBONE);
      for (int i = 0; i < 8; i++) {
         for (int q = -1; q <= 1; q += 2) {
            double z = 11 - i * 3.6;
            s.limb(v(q * 1.4, 11.6, z), v(q * 6.6, 7.6, z), 1.2, PALEBONE);
            s.limb(v(q * 6.6, 7.8, z), v(q * 5.4, .4, z + .6), 1.1, PALEBONE);
         }
      }
      s.box(-4.4, .1, -15, 4.4, 9.6, 11, INK);
      for (int q = -1; q <= 1; q += 2) {
         s.limb(v(q * 5, 8, 12), v(q * 7, 1.4, 20), 2.6, PALEBONE);
         s.limb(v(q * 7, 1.4, 20), v(q * 6.4, 1.2, 9), 2, PALEBONE);
         s.limb(v(q * 6, 9, -17), v(q * 8.6, 1.6, -6), 3.2, PALEBONE);
         s.limb(v(q * 8.6, 1.6, -6), v(q * 8, 1.4, -18), 2, PALEBONE);
         for (int i = 0; i < 4; i++) {
            s.bar(v(q * 2, 13, 6 - i * 4), v(q * 8.4, 3 + 3 * h(i, q, 61), 5.6 - i * 4), Z, 3.9, .6, CANVAS);
         }
      }
      s.box(-4.4, 12.6, -6, 4.4, 14.4, 4, LEATHER);
      s.bone("neck", "horse", v(0, 10, 14));
      for (int i = 0; i < 4; i++) {
         s.limb(v(0, 10 + i * 2.4, 13 + i * 4), v(0, 12.4 + i * 2.4, 17 + i * 4), 4.8 - i * .4, i % 2 == 0 ? PALEBONE : INK);
      }
      s.bar(v(0, 20, 28), v(0, 11.4, 39), X, 5, 5.6, PALEBONE);
      s.bar(v(0, 16.4, 27.4), v(0, 9, 36), X, 3.6, 2, PALEBONE);
      s.box(-3, 16.6, 30.6, 3, 18.4, 32.8, INK);
      s.limb(v(2.6, 13.4, 35), v(3.4, 13, 14), .7, LEATHER);
      s.bone("bell", "neck", v(0, 9.4, 21));
      s.disc(v(0, 8.4, 21), Y, 1.3, 1.6, 5, BRASS);
      s.disc(v(0, 7.4, 21), Y, 1.7, .5, 5, BRASS);
      // he sits against its flank
      s.at(0, 0, .15, 0, .98);
      s.bone("man", "root", v(0, 4, 0));
      s.box(-3.6, .6, -3, 3.6, 5, 2.4, INK);
      s.bar(v(0, 4, -.6), v(0, 17, -3.4), X, 7.4, 4.2, CANVAS);
      s.bar(v(0, 15.6, -1), v(0, 5, 2), X, 6, .9, LEATHER);
      for (int k = 0; k < 4; k++) {
         s.bar(v(-4.2 + k * 2.8, 16.8, -4.6 - (k & 1) * .4), v(-6 + k * 4, .5, -7 + (k & 1)), X, 3, .6, CANVAS);
      }
      for (int q = -1; q <= 1; q += 2) {
         s.limb(v(q * 2.4, 3, 1), v(q * 4, 7.4, 9), 3, INK);
         s.limb(v(q * 4, 7.4, 9), v(q * 4.4, 1, 16), 2.3, q > 0 ? LEATHER : PALEBONE);
         s.box(q * 4.4 - 1.6, 0, 14.6, q * 4.4 + 1.6, 2.4, 19.6, LEATHER);
         s.limb(v(q * 4.8, 15, -3), v(q * 6, 8.4, 1.4), 2.3, CANVAS);
      }
      s.bone("head", "man", v(0, 17.4, -3));
      s.limb(v(0, 16.6, -3.2), v(0, 19, -2.4), 1.8, PALEBONE);
      s.box(-2.4, 18.6, -4.4, 2.4, 23.4, .9, PALEBONE);
      s.box(-1.8, 20.4, .7, -.5, 21.8, 1.3, INK);
      s.box(.5, 20.4, .7, 1.8, 21.8, 1.3, INK);
      s.disc(v(0, 23.2, -1.8), v(0, 1, .24), 4.4, .8, 6, LEATHER);
      s.disc(v(0, 24.4, -2), v(0, 1, .24), 2.6, 2, 6, LEATHER);
      s.limb(v(2.6, 24, -3), v(5.4, 27, -8), .5, PALEBONE);
      // both hands round what he carried
      s.bone("hands", "man", v(0, 8, 2));
      for (int q = -1; q <= 1; q += 2) {
         s.limb(v(q * 6, 8.4, 1.4), v(q * 2, 7.6, 5.4), 1.6, PALEBONE);
         s.box(q * 2 - 1, 6.6, 4.8, q * 2 + 1, 8.6, 6.8, PALEBONE);
      }
      s.bone("tube", "man", v(0, 7.6, 6));
      s.limb(v(-4.6, 7.8, 7.4), v(4.6, 7.8, 7.4), 2, BRASS);
      s.limb(v(-5.2, 7.8, 7.4), v(-4.4, 7.8, 7.4), 2.6, GOLD);
      s.limb(v(4.4, 7.8, 7.4), v(5.2, 7.8, 7.4), 2.6, GOLD);
      s.bone("seal", "tube", v(1.6, 9, 7.4));
      s.disc(v(1.6, 9, 7.4), Y, 1.2, .7, 5, BLOOD);
      s.bone("lamp", "root", v(9, 0, 7));
      s.box(7.4, 0, 5.4, 10.6, .8, 8.6, OLDIRON);
      s.box(7.4, 5, 5.4, 10.6, 5.8, 8.6, OLDIRON);
      for (int q = -1; q <= 1; q += 2) {
         for (int e = -1; e <= 1; e += 2) {
            s.box(9 + q * 1.3 - .2, .7, 7 + e * 1.3 - .2, 9 + q * 1.3 + .2, 5.1, 7 + e * 1.3 + .2, OLDIRON);
         }
      }
      s.ring(v(9, 6.8, 7), Z, 1.1, .3, .3, 7, OLDIRON, 0);
      s.bone("light", "lamp", v(9, 3, 7));
      s.box(8.1, .9, 6.1, 9.9, 4.4, 7.9, COLD);
   }
}
