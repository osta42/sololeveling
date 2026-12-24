package com.sololeveling;

import static com.sololeveling.Floor04Ground.*;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.v;

/** What is carved on floor 4: the bars and all they hold, the wheel, and the three beasts. Creatures in sixteenths of a block, facing south. */
final class Floor04Shapes {
   private static final Sculpt.Mat BAR = mat(Sculpt.METAL, 0, .5, 0x3a3c43, 0x33353b, 0x44474f), BARLIT = mat(Sculpt.METAL, 0, .8, 0x5f636b, 0x54585f, 0x6b6f78),
      RUST = mat(Sculpt.METAL, 0, .2, 0x5a3b2c, 0x4b3226, 0x6b4632), HIDE = mat(Sculpt.CLOTH, 0, .1, 0x8b7674, 0x7e6a69, 0x988281), PALEHIDE = mat(Sculpt.CLOTH, 0, .1, 0xa58e89, 0x99827e, 0xb29a94),
      DARKHIDE = mat(Sculpt.CLOTH, 0, .1, 0x54454a, 0x4a3d42, 0x5f4f54), HAIR = mat(Sculpt.CLOTH, 0, .1, 0x1d1a1e, 0x17151a, 0x272328), STITCH = mat(Sculpt.CLOTH, 0, 0, 0x120f12),
      CLAW = mat(Sculpt.CLOTH, 0, .5, 0xcfc4a8, 0xbdb193, 0xddd3ba), MAW = mat(Sculpt.CLOTH, 0, .2, 0x4a1b22, 0x3e151c), EYES = mat(Sculpt.GLOW, 6, 0, 0xf2f6ff),
      EAR = mat(Sculpt.CLOTH, 0, .1, 0x80605f, 0x745655, 0x8b6a67), EARLIT = mat(Sculpt.GLOW, .3, 0, 0x8f5450), HULK = mat(Sculpt.CLOTH, 0, .1, 0x4d4341, 0x443b39, 0x584d4a),
      HULKLOW = mat(Sculpt.CLOTH, 0, .1, 0x6a5a55, 0x5f504c, 0x766660), PLATE = mat(Sculpt.ROCK, 0, .2, 0x7d7263, 0x6f6557, 0x8c8171), STRAW = mat(Sculpt.PLANK, 0, 0, 0xa88a3c, 0x957933, 0xba9c4a),
      STRAWRED = mat(Sculpt.PLANK, 0, 0, 0xa1503a, 0x8f4434, 0xb25f44), HEAT = mat(Sculpt.GLOW, 5, 0, 0xff4058), HEATLOW = mat(Sculpt.GLOW, .3, 0, 0x43201c), COLD = mat(Sculpt.GLOW, 5, 0, 0xdce9f6),
      SACK = mat(Sculpt.STAINED, 0, 0, 0x8d7a5e, 0x7e6c52, 0x9b886b), MEAT = mat(Sculpt.CLOTH, 0, .3, 0x6b2a2c, 0x5a2125, 0x7c3635), GROOVE = mat(Sculpt.CLOTH, 0, 0, 0x0b0a0d), CHIP = mat(Sculpt.ROCK, 0, 0, 0x74747c, 0x67676f),
      WARM = mat(Sculpt.GLOW, 1.2, 0, 0xc0382c), VIOLET = mat(Sculpt.GLOW, .35, 0, 0x5c3a8c);

   private Floor04Shapes() {
   }

   static void make(String name, SculptProps s) {
      switch (name) {
         case "hall" -> hall(s);
         case "wheel" -> wheel(s);
         case "load" -> load(s);
         case "shutter" -> shutter(s);
         case "gate" -> gate(s);
         case "lever" -> lever(s);
         case "yoke" -> {
            s.blocksAt(0, 0, 0, 0);
            s.at(0, -.5, 0, 0, 1);
            s.bone("yoke", "root", v(0, 0, 0));
            yoke(s, 0);
         }
         case "shorn" -> shorn(s);
         case "hark" -> hark(s);
         case "yoked" -> yoked(s);
         default -> {
         }
      }
   }

   private static double h(int a, int b) {
      return Sculpt.hash(a, b, 404);
   }

   private static double j(int a, int b, double by) {
      return (h(a, b) - .5) * 2 * by;
   }

   // ---------------------------------------------------------------- the beasts

   /** A limb that narrows: two boxes, one turned over the other, so its edge is broken. */
   private static void taper(SculptProps s, double[] a, double[] b, double from, double to, Sculpt.Mat m) {
      double[] mid = Sculpt.mix(a, b, .5);
      s.limb(a, Sculpt.mix(a, b, .58), from, m);
      s.limb(Sculpt.mix(a, b, .42), b, to, m);
      s.limb(Sculpt.mix(a, b, .12), Sculpt.mix(mid, b, .5), (from + to) / 2 * 1.1, m);
   }

   private static void shorn(SculptProps s) {
      s.bone("body", "root", v(0, 17, 0));
      // chest, waist, hips: the back falls away behind
      s.bar(v(0, 18.2, 11), v(0, 17.6, -1), v(1, 0, 0), 8.6, 10.6, HIDE);
      s.bar(v(0, 17.4, 12), v(0, 16.6, 1), v(1, 0, 0), 6.6, 12.2, DARKHIDE);
      s.bar(v(0, 19.6, 9.5), v(0, 18.4, 0), v(1, 0, 0), 9.8, 5.6, HIDE);
      s.bone("waist", "body", v(0, 17.4, -1));
      s.bar(v(0, 17.6, 0), v(0, 14.4, -11), v(1, 0, 0), 6.2, 6.6, HIDE);
      s.bar(v(0, 16.4, -1), v(0, 13.8, -9), v(1, 0, 0), 5, 6.8, DARKHIDE);
      s.bar(v(0, 15, -9), v(0, 12.6, -16.5), v(1, 0, 0), 7.4, 6.8, HIDE);
      s.bar(v(0, 14.6, -10), v(0, 13.4, -15), v(1, 0, 0), 8.6, 4.4, DARKHIDE);
      s.bone("body", "", null);
      for (int side = -1; side <= 1; side += 2) {
         // ribs under the skin, and the seams that were cut across them
         for (int i = 0; i < 5; i++) {
            double z = 8.6 - i * 2.3;
            s.bar(v(side * 4.5, 21 - i * .25, z), v(side * 4.9, 13.4 + i * .5, z - 1.8), v(0, 0, 1), .9, .7, i == 2 ? PALEHIDE : DARKHIDE);
         }
         s.bar(v(side * 5.05, 19.6, 8.4), v(side * 5.1, 15, -.6), v(0, 0, 1), .35, .3, STITCH);
         for (int i = 0; i < 6; i++) {
            double t = (i + .5) / 6, y = 19.6 - 4.6 * t, z = 8.4 - 9 * t;
            s.bar(v(side * 5.1, y + 1, z + .5), v(side * 5.15, y - 1, z - .5), v(0, 0, 1), .28, .35, STITCH);
         }
         // shoulder blades that stand up as it walks
         s.bone(side < 0 ? "bladeL" : "bladeR", "body", v(side * 3.6, 18, 8));
         s.bar(v(side * 4, 16.5, 9.2), v(side * 2.9, 25.2, 6.2), v(0, 0, 1), 4.4, 1.8, HIDE);
         s.bar(v(side * 4.3, 17, 8.8), v(side * 3.3, 23.4, 6.6), v(0, 0, 1), 3, 2.2, PALEHIDE);
         s.bone("body", "", null);
      }
      // the strip of hair the razor left, standing like a saw
      for (int i = 0; i < 15; i++) {
         double z = 11.6 - i * 1.9, y = z > -1 ? 22.6 - (11 - z) * .06 : 21.4 + (z + 1) * .32;
         s.bone(z > -1 ? "mane" : "mane2", z > -1 ? "body" : "waist", v(0, z > -1 ? 21 : 18, z > -1 ? 5 : -7));
         double tall = 5.4 - Math.abs(i - 4) * .28 + 1.4 * h(i, 1);
         s.shard(v(j(i, 2, .7), y - 1.6, z + .8), v(j(i, 3, 1.4), y + tall, z - 2.8), 1.9, HAIR);
         if (i % 2 == 0) {
            s.shard(v(1.4, y - 1.6, z), v(2.6, y + tall * .5, z - 3), 1.2, HAIR);
            s.shard(v(-1.4, y - 1.6, z - .6), v(-2.5, y + tall * .55, z - 3.4), 1.2, HAIR);
         }
      }
      // a square left unshaven on one flank
      s.bone("waist", "", null);
      for (int i = 0; i < 9; i++) {
         s.shard(v(3.6, 14.4 - i % 3 * 1.6, -11 - i / 3 * 1.8), v(4.9, 12.2 - i % 3 * 1.6, -13.2 - i / 3 * 1.8), .9, HAIR);
      }
      s.bone("tail", "waist", v(0, 13.6, -16));
      taper(s, v(0, 13.8, -15.6), v(0, 11.6, -20.6), 2.4, 1.6, HIDE);
      s.bone("tail2", "tail", v(0, 11.6, -20.4));
      taper(s, v(0, 11.8, -20.2), v(0, 8.6, -25), 1.5, .9, DARKHIDE);
      s.shard(v(0, 9.4, -24), v(0, 5.4, -28), 1.2, HAIR);

      s.bone("neck", "body", v(0, 20, 10.6));
      s.bar(v(0, 19.6, 9.4), v(0, 23, 17.4), v(1, 0, 0), 5.6, 6.6, HIDE);
      s.bar(v(0, 17.8, 10.4), v(0, 21.6, 17.6), v(1, 0, 0), 3.8, 5.2, DARKHIDE);
      s.bar(v(2.4, 18.4, 11), v(1.4, 22.4, 17), v(0, 1, 0), 2, 1.4, PALEHIDE);
      s.bar(v(-2.4, 18.4, 11), v(-1.4, 22.4, 17), v(0, 1, 0), 2, 1.4, PALEHIDE);
      for (int i = 0; i < 5; i++) {
         s.shard(v(j(i, 7, .5), 21 + i * .8, 11 + i * 1.5), v(j(i, 8, 1.4), 26.2 + i * .6, 8 + i * 1.6), 1.8, HAIR);
      }
      s.bone("head", "neck", v(0, 23, 17));
      s.bar(v(0, 23.4, 15.8), v(0, 22.8, 21.6), v(1, 0, 0), 5.6, 5.4, HIDE);
      s.bar(v(0, 23.8, 20), v(0, 21.6, 30.6), v(1, 0, 0), 3.4, 2.6, HIDE);
      s.bar(v(0, 24.6, 17), v(0, 22.8, 28.6), v(1, 0, 0), 1.7, 1.6, PALEHIDE);
      s.bar(v(0, 22.2, 28.8), v(0, 21.6, 31.4), v(1, 0, 0), 2.6, 2.2, HAIR);
      for (int side = -1; side <= 1; side += 2) {
         s.bar(v(side * 2.5, 22.6, 17), v(side * 1.7, 21.6, 26), v(0, 1, 0), 2.2, 1.3, DARKHIDE);
         // the brow hides the eye until it is near
         s.bar(v(side * 2.3, 25.4, 18.4), v(side * 1.9, 23.8, 23), v(1, 0, 0), 1.5, 1.2, HIDE);
         s.box(side * 2.35 - .4, 23.1, 21, side * 2.35 + .4, 23.8, 21.9, EYES);
         for (int i = 0; i < 5; i++) {
            s.shard(v(side * (1.5 - i * .06), 21.3 - i * .02, 23 + i * 1.7), v(side * (1.6 - i * .06), 19.6 + h(i, side + 4) * .6, 23.3 + i * 1.7), .65, CLAW);
         }
         s.bone(side < 0 ? "earL" : "earR", "head", v(side * 2.2, 25.4, 16.6));
         s.bar(v(side * 2, 24.8, 17), v(side * 4.4, 31.4, 13.4), v(0, 0, 1), 2.5, .9, HIDE);
         s.bar(v(side * 2.3, 25.6, 17.2), v(side * 4, 30, 14.4), v(0, 0, 1), 1.4, .8, EAR);
         s.shard(v(side * 4, 29.6, 14.2), v(side * 5.2, 33.4, 12), 1.1, DARKHIDE);
         if (side > 0) {
            s.ring(v(4.2, 28.6, 15), v(.3, .2, 1), 1.3, .4, .4, 8, Sculpt.BRASS, 0);
         }
         s.bone("head", "", null);
      }
      s.bone("jaw", "head", v(0, 21.4, 18.4));
      s.bar(v(0, 20.8, 17.6), v(0, 19.4, 29), v(1, 0, 0), 2.7, 1.3, DARKHIDE);
      s.bar(v(0, 21.3, 19), v(0, 20.2, 28.4), v(1, 0, 0), 1.7, .5, MAW);
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 4; i++) {
            s.shard(v(side * 1.15, 20 - i * .2, 22 + i * 1.9), v(side * 1.25, 22 - i * .2, 22.3 + i * 1.9), .55, CLAW);
         }
      }
      // the cut muzzle: a strap still round the snout, its end swinging
      s.bone("head", "", null);
      s.ring(v(0, 21.9, 25), v(0, .15, 1), 2.6, .5, 1.2, 8, Sculpt.LEATHER, .3);
      s.bone("strap", "head", v(1.9, 20.4, 25));
      s.bar(v(1.9, 20.6, 25), v(2.6, 15.6, 24.4), v(0, 0, 1), 1.3, .45, Sculpt.LEATHER);
      s.box(2.1, 15.2, 23.6, 3.1, 16.4, 25.2, Sculpt.BRASS);

      for (int side = -1; side <= 1; side += 2) {
         String k = side < 0 ? "L" : "R";
         s.bone("fore" + k, "body", v(side * 4.2, 17.6, 8.4));
         taper(s, v(side * 4.2, 18.6, 8.6), v(side * 5, 9.6, 6.2), 4, 2.4, HIDE);
         s.bar(v(side * 5.2, 17.4, 8), v(side * 5.8, 11, 6.4), v(0, 0, 1), 2.2, 1.4, PALEHIDE);
         s.shard(v(side * 5, 10.6, 6), v(side * 5.4, 8.8, 2.8), 1.4, HAIR);
         s.bone("shin" + k, "fore" + k, v(side * 5, 9.6, 6.4));
         taper(s, v(side * 5, 10.4, 6.2), v(side * 5.1, 1.6, 8.8), 2.5, 1.7, HIDE);
         s.bar(v(side * 5, 8.8, 5.4), v(side * 5.1, 3, 7.4), v(1, 0, 0), 1, .8, DARKHIDE);
         s.box(side * 5.1 - 1.7, .2, 7.6, side * 5.1 + 1.7, 1.9, 11, DARKHIDE);
         for (int i = -1; i <= 1; i++) {
            s.shard(v(side * 5.1 + i * 1.15, 1.3, 10.4), v(side * 5.1 + i * 1.5, .1, 13.8 - Math.abs(i) * .7), .95, CLAW);
         }
         s.bone("hind" + k, "waist", v(side * 3.4, 14, -13));
         taper(s, v(side * 3.4, 14.6, -12.6), v(side * 4.4, 8, -9), 4.6, 2.8, HIDE);
         s.bar(v(side * 4.8, 13.8, -13.4), v(side * 5.2, 9, -10.4), v(0, 0, 1), 3, 1.4, DARKHIDE);
         s.bone("hock" + k, "hind" + k, v(side * 4.4, 8, -9.2));
         taper(s, v(side * 4.4, 8.6, -8.6), v(side * 4.6, 4.6, -14.6), 2.4, 1.5, HIDE);
         s.bone("foot" + k, "hock" + k, v(side * 4.6, 4.6, -14.4));
         taper(s, v(side * 4.6, 5.4, -14.8), v(side * 4.6, .9, -12.4), 1.7, 1.5, DARKHIDE);
         s.box(side * 4.6 - 1.4, .15, -13.4, side * 4.6 + 1.4, 1.6, -10.2, DARKHIDE);
         for (int i = -1; i <= 1; i++) {
            s.shard(v(side * 4.6 + i, 1.1, -10.6), v(side * 4.6 + i * 1.2, .1, -8), .8, CLAW);
         }
      }
   }

   /** Made as it goes on the ground; its art hangs it by its hands. */
   private static void hark(SculptProps s) {
      s.bone("body", "root", v(0, 11, 0));
      s.bar(v(0, 11.4, 5), v(0, 10.6, -4), v(1, 0, 0), 6.6, 6, PALEHIDE);
      s.bar(v(0, 12.6, 4.4), v(0, 11.8, -5), v(1, 0, 0), 4.6, 5.4, HIDE);
      for (int i = 0; i < 6; i++) {
         s.shard(v(0, 13.4, 4 - i * 2.1), v(j(i, 11, .5), 16.4 - i * .3, 2.6 - i * 2.2), 1.3, DARKHIDE);
      }
      s.bone("hips", "body", v(0, 11, -4));
      s.bar(v(0, 11.2, -3.4), v(0, 9.8, -9.6), v(1, 0, 0), 4.8, 4.4, HIDE);
      s.bar(v(0, 10.2, -8), v(0, 8.6, -12), v(1, 0, 0), 2.6, 2.4, DARKHIDE);
      // the drum: skin drawn over a hoop of ribs
      s.bone("drum", "body", v(0, 9, 1));
      s.disc(v(0, 8.8, 1), v(0, 1, 0), 4.2, 3.4, 6, PALEHIDE);
      s.disc(v(0, 7.2, 1), v(0, 1, 0), 3.3, 1.4, 6, EAR);
      s.ring(v(0, 8.3, 1), v(0, 1, 0), 4.1, .5, .7, 10, DARKHIDE, 0);
      s.bone("body", "", null);
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 4; i++) {
            s.bar(v(side * 3.2, 13.4, 3.6 - i * 2.2), v(side * 4, 8.6, 3 - i * 2.2), v(0, 0, 1), .8, .6, DARKHIDE);
         }
      }
      s.bone("neck", "body", v(0, 11.6, 5));
      taper(s, v(0, 11.4, 4), v(0, 12, 10), 3.4, 2.8, HIDE);
      s.bone("head", "neck", v(0, 12, 9.6));
      s.bar(v(0, 12.4, 8.6), v(0, 12, 14.6), v(1, 0, 0), 5, 4.8, PALEHIDE);
      s.bar(v(0, 12, 13), v(0, 10.8, 18), v(1, 0, 0), 3.2, 2.8, PALEHIDE);
      s.bar(v(0, 14, 9), v(0, 13, 14), v(1, 0, 0), 3.4, 2.6, HIDE);
      // bandage where eyes would be, wound a little crooked
      for (int i = 0; i < 3; i++) {
         double y = 11.4 + i * 1.05;
         s.box(-2.75 - i * .03, y, 9.6 + i * .3, 2.75 + i * .03, y + .9, 14.95 + i * .1 - i * .5, Sculpt.BANDAGE);
      }
      s.bone("wrap", "head", v(-2.4, 12.6, 9.8));
      s.bar(v(-2.4, 12.8, 9.8), v(-3.6, 8.4, 7.6), v(0, 0, 1), 1.1, .35, Sculpt.BANDAGE);
      s.bone("jaw", "head", v(0, 10.6, 11));
      s.bar(v(0, 10, 10.6), v(0, 9.2, 17.4), v(1, 0, 0), 2.6, 1.2, DARKHIDE);
      s.box(-1, 10.05, 12, 1, 10.3, 16.8, MAW);
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 4; i++) {
            s.shard(v(side * 1.1, 9.8, 13 + i * 1.2), v(side * 1.15, 11.3, 13.2 + i * 1.2), .45, CLAW);
         }
         // the ears: funnels of thin skin on ribs of gristle, light shining through them
         String k = side < 0 ? "earL" : "earR";
         s.bone(k, "head", v(side * 2.4, 13.6, 10.4));
         double[] from = v(side * 2.4, 13.6, 10.4), n = Sculpt.norm(v(side * .95, .62, .12));
         double[] u = Sculpt.norm(Sculpt.cross(v(0, 1, 0), n)), q = Sculpt.cross(n, u);
         for (int i = 0; i < 12; i++) {
            double a = Math.PI * 2 * i / 12, c = Math.cos(a), d = Math.sin(a), wide = 6.6 + (d > .5 ? 3.2 : 0) + j(i, side + 20, .8), deep = 6.6 + (i % 2 == 0 ? .9 : 0);
            double[] rim = new double[3], mid = new double[3], in = new double[3], tan = new double[3];
            for (int e = 0; e < 3; e++) {
               double out = u[e] * c + q[e] * d;
               rim[e] = from[e] + n[e] * deep + out * wide;
               mid[e] = from[e] + n[e] * 4.6 + out * 3.8;
               in[e] = from[e] + n[e] * .6 + out * 1.2;
               tan[e] = -u[e] * d + q[e] * c;
            }
            s.bar(in, mid, tan, 2.5, .6, EAR);
            s.bar(Sculpt.mix(in, mid, .85), rim, tan, 3.4, .4, i % 3 == 1 ? EARLIT : EAR);
            if (i % 2 == 0) {
               s.bar(in, Sculpt.mix(mid, rim, 1.12), tan, .55, .8, DARKHIDE);
            }
         }
         s.bone("head", "", null);
      }
      for (int side = -1; side <= 1; side += 2) {
         String k = side < 0 ? "L" : "R";
         // long arms, elbows higher than the back, hands that are four hooks
         s.bone("arm" + k, "body", v(side * 3, 12, 3.6));
         taper(s, v(side * 3, 12, 3.6), v(side * 9.4, 15.4, 6), 2.6, 1.7, HIDE);
         s.shard(v(side * 8.6, 15, 5.8), v(side * 11.2, 18, 5), 1.2, DARKHIDE);
         s.bone("fore" + k, "arm" + k, v(side * 9.4, 15.4, 6));
         taper(s, v(side * 9.4, 15.8, 6), v(side * 8.4, 2, 9.6), 2, 1.2, PALEHIDE);
         s.bone("hand" + k, "fore" + k, v(side * 8.4, 2, 9.6));
         hooks(s, side * 8.4, 2, 9.6, side);
         s.bone("leg" + k, "hips", v(side * 2.4, 10, -8));
         taper(s, v(side * 2.2, 10, -8), v(side * 7.4, 12.6, -7.4), 2.6, 1.8, HIDE);
         s.bone("shin" + k, "leg" + k, v(side * 7.4, 12.6, -7.4));
         taper(s, v(side * 7.4, 13, -7.4), v(side * 6.8, 2, -10.4), 1.9, 1.2, PALEHIDE);
         s.bone("paw" + k, "shin" + k, v(side * 6.8, 2, -10.4));
         hooks(s, side * 6.8, 2, -10.4, side);
      }
      // its own leash, which it hangs by: one bone for each block of it, away from its feet
      s.bone("collar", "neck", v(0, 11.6, 6.6));
      s.ring(v(0, 11.7, 6.6), v(0, .1, 1), 2.5, .6, 1.3, 9, Sculpt.LEATHER, 0);
      s.disc(v(0, 9.1, 6.6), v(0, 0, 1), .8, .5, 5, Sculpt.BRASS);
      for (int i = 0; i < 6; i++) {
         s.bone("leash" + i, "root", v(0, 5 - i * 16, 0));
         chain(s, v(0, 5 - i * 16, 0), v(0, -11 - i * 16, 0), 2.7, 1.7, i % 2 == 0 ? BAR : BARLIT);
      }
   }

   private static void hooks(SculptProps s, double x, double y, double z, int side) {
      s.box(x - 1.3, y - 1, z - 1.1, x + 1.3, y + .7, z + 1.3, DARKHIDE);
      for (int i = 0; i < 4; i++) {
         double px = x + (i - 1.5) * .85;
         double[] a = v(px, y - .2, z + .8), b = v(px + (i - 1.5) * .4, y + .5, z + 3.6), c = v(px + (i - 1.5) * .5, y - 2, z + 4.6);
         s.limb(a, b, .75, CLAW);
         s.shard(b, c, .75, CLAW);
      }
   }

   /** The door it took with it: a square of black iron about y {@code up}+26, in the plane of z 0, with five broken bars. */
   private static void yoke(SculptProps s, double z) {
      double w = 21, low = 9, high = 47;
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * w - 2.2, low, z - 2.2, side * w + 2.2, high, z + 2.2, BAR);
         s.box(side * w - 2.8, low - .6, z - 2.7, side * w + 2.8, low + 3.6, z + 2.7, RUST);
         s.box(side * w - 2.8, high - 3.4, z - 2.7, side * w + 2.8, high + .8, z + 2.7, RUST);
         for (int i = 0; i < 4; i++) {
            double y = low + 7 + i * 8;
            s.disc(v(side * (w + 2.3), y, z), v(1, 0, 0), .9, .9, 4, BARLIT);
         }
      }
      s.bar(v(-w, high - 1.4, z), v(w, high - .8, z), v(0, 0, 1), 4, 3.4, BAR);
      s.bar(v(-w, low + 1.6, z), v(w, low + 1.2, z), v(0, 0, 1), 3.8, 3, BAR);
      // hinges on one side, half a lock on the other
      for (int i = 0; i < 2; i++) {
         double y = 17 + i * 18;
         s.box(-w - 4.6, y - 2.6, z - 1.4, -w - 1.8, y + 2.6, z + 1.4, RUST);
         s.limb(v(-w - 4.2, y - 4, z), v(-w - 4.2, y + 4, z), 1.5, BARLIT);
      }
      s.box(w - 3.4, 25, z + 1.6, w + 3.4, 33, z + 3.6, RUST);
      s.disc(v(w, 29.4, z + 3.8), v(0, 0, 1), 1.5, .8, 5, GROOVE);
      s.bar(v(w + 2, 31, z + 2), v(w + 7, 28.6, z + 4.6), v(0, 1, 0), 1.4, 1.2, RUST);
      double[][] bars = {{-15.6, 41, 17, -3}, {-9, 44.6, 25, 4}, {-1, 45.4, 15, 7}, {8, 44.6, 28, 2}, {15.4, 41.4, 19, -4}};
      for (double[] b : bars) {
         double[] a = v(b[0], b[1], z), m = v(b[0] * 1.02, b[1] + b[3] * .5 - 2, z + b[2] * .6), e = v(b[0] * .94, b[1] + b[3] - 5, z + b[2]);
         s.limb(a, m, 2.7, BAR);
         s.limb(m, e, 2.3, BAR);
         s.shard(Sculpt.mix(m, e, .9), v(e[0], e[1] - 1.4, e[2] + 4), 2.1, BARLIT);
         s.box(b[0] - 1.9, b[1] - 1.9, z - 2.9, b[0] + 1.9, b[1] + 1.9, z + 2.9, RUST);
      }
      // stumps along the foot of the frame
      for (int i = 0; i < 4; i++) {
         double x = -13 + i * 8.6;
         s.shard(v(x, low + 2, z), v(x + j(i, 41, 1.4), low + 7 + 3 * h(i, 42), z + 1.6), 2.4, BAR);
      }
   }

   private static void yoked(SculptProps s) {
      s.bone("body", "root", v(0, 26, -6));
      // all of it is in front: a wall of shoulder, then a spine that falls to small hips
      s.bar(v(0, 30, 12), v(0, 29, -8), v(1, 0, 0), 25, 22, HULK);
      s.bar(v(0, 35, 10), v(0, 33.6, -9), v(1, 0, 0), 19, 17, HULK);
      s.bar(v(0, 40.4, 6), v(0, 36.6, -9), v(1, 0, 0), 11, 9, HULK);
      s.bar(v(0, 24, 13), v(0, 22, -8), v(1, 0, 0), 20, 15, HULKLOW);
      for (int side = -1; side <= 1; side += 2) {
         s.bar(v(side * 11.4, 34, 8), v(side * 12.4, 22, 5), v(0, 0, 1), 14, 6, HULK);
         s.bar(v(side * 9.8, 37.4, 3), v(side * 12, 29, -3), v(0, 0, 1), 11, 6, HULKLOW);
         for (int i = 0; i < 4; i++) {
            s.bar(v(side * 11.4, 32 - i, -3 - i * 3), v(side * 10.4, 20 + i * .6, -5 - i * 3.2), v(0, 0, 1), 1.6, 1.4, HULKLOW);
         }
      }
      s.bone("rump", "body", v(0, 27, -9));
      s.bar(v(0, 29.6, -6), v(0, 24.6, -22), v(1, 0, 0), 17, 16, HULK);
      s.bar(v(0, 24, -8), v(0, 21, -21), v(1, 0, 0), 14, 12, HULKLOW);
      s.bar(v(0, 25.6, -20), v(0, 21, -30), v(1, 0, 0), 14.4, 13, HULK);
      // plates down the spine, split where the back bends; behind them it is bare
      for (int i = 0; i < 9; i++) {
         double z = 6 - i * 3.9, y = i < 4 ? 44 - i * 1.5 : 38.6 - (i - 4) * 2.4;
         s.bone(i < 4 ? "body" : "rump", "", null);
         s.bar(v(j(i, 50, .8), y, z + 2.4), v(j(i, 51, .8), y - 1.4, z - 3), v(1, 0, 0), 8.6 - i * .55, 2.2, PLATE);
         s.shard(v(0, y - .4, z), v(j(i, 52, 1.6), y + 5.4 - i * .35, z - 4), 2.6, PLATE);
      }
      s.bone("tail", "rump", v(0, 23, -29.4));
      taper(s, v(0, 24, -29), v(0, 13, -33.6), 3, 1.6, HULKLOW);
      s.shard(v(0, 14, -33), v(0, 5.6, -34.6), 3, HAIR);
      s.bone("yoke", "body", v(0, 29, 13));
      yoke(s, 14.6);
      // skin grown over the iron's edges
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 5; i++) {
            double y = 15 + i * 6;
            s.bar(v(side * 12, y - 2, 10), v(side * (19.6 + h(i, 60) * 2.4), y + j(i, 61, 2), 16.9), v(0, 1, 0), 4 + h(i, 62) * 2, 1.7, i % 2 == 0 ? HULKLOW : HULK);
         }
      }
      for (int i = 0; i < 5; i++) {
         s.bar(v(-10 + i * 5, 40, 9), v(-11 + i * 5.5, 45.4 + h(i, 63) * 2, 16.9), v(1, 0, 0), 4.4, 1.8, i % 2 == 0 ? HULK : HULKLOW);
      }
      s.bone("neck", "body", v(0, 27, 12));
      s.bar(v(0, 27, 9), v(0, 24, 21), v(1, 0, 0), 15, 15, HULK);
      s.bar(v(0, 21.4, 11), v(0, 18.4, 21), v(1, 0, 0), 9, 8, HULKLOW);
      s.bone("head", "neck", v(0, 24, 20));
      s.bar(v(0, 24.6, 18), v(0, 21.4, 29), v(1, 0, 0), 12.6, 12, HULK);
      s.bar(v(0, 20.8, 26), v(0, 16.8, 36), v(1, 0, 0), 9, 8.4, HULKLOW);
      s.bar(v(0, 17.6, 34), v(0, 16, 38), v(1, 0, 0), 9.8, 6.4, DARKHIDE);
      // the brow: three plates, one over another, chipped
      s.bar(v(0, 31.4, 21), v(0, 25.4, 31), v(1, 0, 0), 13.6, 2.6, PLATE);
      s.bar(v(.4, 29.6, 25), v(-.2, 22.4, 34), v(1, 0, 0), 10.4, 2.4, PLATE);
      s.bar(v(-3.4, 32.2, 20), v(-2, 28.4, 28), v(1, 0, 0), 5, 2.4, PLATE);
      s.shard(v(3.6, 30, 24), v(5.4, 34, 26), 2.4, PLATE);
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 5.7 - .7, 23.2, 28.4, side * 5.7 + .7, 24.6, 30, EYES);
         s.bar(v(side * 5.4, 26.6, 26), v(side * 5.6, 24.6, 32), v(1, 0, 0), 2.4, 1.8, PLATE);
         s.box(side * 2.8 - 1.1, 16.4, 37.6, side * 2.8 + 1.1, 18.4, 38.8, GROOVE);
         taper(s, v(side * 6, 28, 21), v(side * 12, 25.4, 18), 3.4, 1.8, HULKLOW);
         s.shard(v(side * 4, 15.4, 32), v(side * 7.4, 20.4, 37), 2.2, CLAW);
      }
      s.bone("jaw", "head", v(0, 17, 26));
      s.bar(v(0, 15.8, 25), v(0, 13.2, 35.4), v(1, 0, 0), 7.4, 3.6, DARKHIDE);
      for (int i = 0; i < 6; i++) {
         s.box(-2.9 + i * 1, 14.6, 34 - Math.abs(i - 2.5) * .5, -2.1 + i * 1, 16.6, 35 - Math.abs(i - 2.5) * .5, CLAW);
      }
      for (int i = 0; i < 6; i++) {
         s.shard(v(-3 + i * 1.2, 14, 28 + i % 2 * 2), v(-3.4 + i * 1.3, 8.6 - h(i, 66) * 2, 27 + i % 2 * 2), 1.7, HAIR);
      }
      s.bone("ring", "head", v(0, 15.6, 38.4));
      s.ring(v(0, 13.6, 38.8), v(0, .1, 1), 2.3, .7, .7, 10, Sculpt.OLDBRASS, 0);
      for (int side = -1; side <= 1; side += 2) {
         String k = side < 0 ? "L" : "R";
         s.bone("fore" + k, "body", v(side * 9.4, 25, 6));
         taper(s, v(side * 9.4, 26, 6), v(side * 10.6, 12, 7.4), 9.6, 7.4, HULK);
         s.bar(v(side * 12.6, 24, 6), v(side * 13, 14, 7), v(0, 0, 1), 6, 2.4, HULKLOW);
         s.bone("shin" + k, "fore" + k, v(side * 10.6, 12.4, 7.2));
         taper(s, v(side * 10.6, 13.4, 7), v(side * 10.6, 3.6, 8), 7, 5.8, HULKLOW);
         for (int i = 0; i < 6; i++) {
            double a = Math.PI * 2 * i / 6;
            s.shard(v(side * 10.6 + Math.cos(a) * 2.7, 7, 7.8 + Math.sin(a) * 2.7), v(side * 10.6 + Math.cos(a) * 4.3, 1.6, 7.8 + Math.sin(a) * 4.3), 1.9, HAIR);
         }
         hoof(s, side * 10.6, 8.6, 1.15);
         s.bone("hind" + k, "rump", v(side * 6, 22, -24));
         taper(s, v(side * 6, 23.4, -23.4), v(side * 7.4, 11, -20.6), 9, 5.6, HULK);
         s.bone("hock" + k, "hind" + k, v(side * 7.4, 11.4, -21));
         taper(s, v(side * 7.4, 12.4, -21), v(side * 7.6, 3.4, -25), 5, 4, HULKLOW);
         hoof(s, side * 7.6, -24.6, .85);
      }
   }

   private static void hoof(SculptProps s, double x, double z, double k) {
      for (int side = -1; side <= 1; side += 2) {
         s.bar(v(x + side * 1.9 * k, 3.6, z - .4), v(x + side * 2.4 * k, .1, z + 1.6 * k), v(1, 0, 0), 3.3 * k, 5 * k, GROOVE);
         s.bar(v(x + side * 1.9 * k, 2.8, z + 2 * k), v(x + side * 2.7 * k, .2, z + 4.6 * k), v(1, 0, 0), 2.5 * k, 2.2 * k, PLATE);
      }
   }

   // ---------------------------------------------------------------- what stands alone

   /** Meat in sackcloth on a hook, 5 long, no animal's shape. Its hook is at the top; bones: chain, meat. */
   private static void meat(SculptProps s, double x, double y, double z, double k, int seed) {
      double[][] cut = {{0, .45}, {-.7, .85}, {-1.7, 1.25}, {-2.7, 1.35}, {-3.6, 1.05}, {-4.4, .6}, {-4.9, .3}};
      for (int i = 0; i + 1 < cut.length; i++) {
         double a = cut[i][0], b = cut[i + 1][0], w = (cut[i][1] + cut[i + 1][1]) / 2;
         double ox = j(seed, i, .12) * k, oz = j(seed, i + 9, .12) * k;
         Sculpt.Mat m = i == 0 || i == 5 ? MEAT : SACK;
         s.bar(v(x + ox, y + a * k + .08, z + oz), v(x - ox, y + b * k, z - oz), v(1, 0, 0), w * k, w * .8 * k, m);
         s.bar(v(x + oz, y + a * k, z), v(x, y + b * k + .1, z + ox), v(1, 0, 1), w * .92 * k, w * .86 * k, m);
      }
      for (int i = 0; i < 3; i++) {
         double yy = y - (1.2 + i * 1.05) * k, w = (i == 1 ? .74 : .66) * k;
         s.ring(v(x, yy, z), v(.12, 1, j(seed, i, .2)), w, .07 * k, .1 * k, 8, Sculpt.LEATHER, 0);
      }
      for (int i = 0; i < 4; i++) {
         s.bar(v(x - .2 * k + i * .13 * k, y - .35 * k, z + .3 * k), v(x - .28 * k + i * .18 * k, y - 1.1 * k, z + .5 * k), v(1, 0, 0), .07 * k, .07 * k, Sculpt.BONE);
      }
   }

   private static void hook(SculptProps s, double x, double y, double z) {
      s.limb(v(x, y + .75, z), v(x, y + .3, z), .1, BARLIT);
      s.limb(v(x, y + .3, z), v(x + .25, y - .05, z), .1, BARLIT);
      s.limb(v(x + .25, y - .05, z), v(x + .02, y - .3, z), .1, BARLIT);
      s.shard(v(x + .02, y - .3, z), v(x - .3, y - .05, z), .1, BARLIT);
   }

   private static void chain(SculptProps s, double[] a, double[] b, double link, double wide, Sculpt.Mat m) {
      double[] d = Sculpt.sub(b, a);
      int n = Math.max(1, (int)Math.round(Math.sqrt(Sculpt.dot(d, d)) / link));
      for (int i = 0; i < n; i++) {
         s.bar(Sculpt.mix(a, b, (i - .12) / n), Sculpt.mix(a, b, (i + 1.12) / n), (i & 1) == 0 ? v(1, 0, .2) : v(-.2, .1, 1), wide, wide * .35, m);
      }
   }

   /** The feeding wheel, its hub at 0: it turns about it. Loads hang from its rim at 0, 45, ... degrees. */
   private static void wheel(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      chain(s, v(0, 1.5, 0), v(0, 17, 0), 1.1, .7, BAR);
      s.bone("wheel", "root", v(0, 0, 0));
      s.ring(v(0, 0, 0), v(0, 1, 0), 10.6, .5, 1, 32, Sculpt.OLDBRASS, 0);
      s.ring(v(0, .45, 0), v(0, 1, 0), 11, .35, .3, 32, Sculpt.BRASS, 0);
      s.ring(v(0, -.45, 0), v(0, 1, 0), 11, .35, .3, 32, Sculpt.BRASS, 0);
      s.ring(v(0, .1, 0), v(0, 1, 0), 5.2, .3, .6, 20, Sculpt.OLDBRASS, 0);
      for (int i = 0; i < 48; i++) {
         double a = Math.PI * 2 * i / 48;
         s.bar(v(Math.cos(a) * 10.9, 0, Math.sin(a) * 10.9), v(Math.cos(a) * 11.6, 0, Math.sin(a) * 11.6), v(0, 1, 0), .55, .5, i % 6 == 0 ? BAR : Sculpt.OLDBRASS);
      }
      s.disc(v(0, 0, 0), v(0, 1, 0), 1.9, 1.2, 8, Sculpt.OLDBRASS);
      s.disc(v(0, .8, 0), v(0, 1, 0), 1.3, .8, 7, Sculpt.BRASS);
      s.disc(v(0, -.9, 0), v(0, 1, 0), 1.1, .9, 6, BAR);
      s.disc(v(0, 1.5, 0), v(0, 1, 0), .8, 1, 5, BAR);
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8, c = Math.cos(a), d = Math.sin(a);
         s.bar(v(c * 1.4, .15, d * 1.4), v(c * 10.4, .1, d * 10.4), v(0, 1, 0), .7, .3, Sculpt.OLDBRASS);
         s.bar(v(c * 1.4, -.45, d * 1.4), v(c * 9, -.1, d * 9), v(0, 1, 0), .3, .24, BAR);
         s.disc(v(c * 5.2, .1, d * 5.2), v(c, 0, d), .5, .5, 5, Sculpt.BRASS);
         if (i % 2 == 0) {
            chain(s, v(c * 9.8, .4, d * 9.8), v(0, 12, 0), .9, .32, BAR);
         }
      }
      for (int i = 0; i < 8; i++) {
         double a = Math.toRadians(45 * i), x = Math.sin(a) * 10, z = -Math.cos(a) * 10;
         s.bone("load" + i, "wheel", v(x, -.3, z));
         chain(s, v(x, -.3, z), v(x, -2, z), .4, .2, BAR);
         hook(s, x, -2.7, z);
         meat(s, x, -2.7, z, 1, i);
      }
   }

   /** What falls: the same meat with its foot at 0, and the chain above it. */
   private static void load(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("chain", "root", v(0, 5, 0));
      chain(s, v(0, 5.6, 0), v(0, 24, 0), .5, .2, BAR);
      s.bone("meat", "root", v(0, 2.5, 0));
      hook(s, 0, 5, 0);
      meat(s, 0, 4.95, 0, 1, 3);
   }

   /** 5 wide, 4 high, seven slats in runners; its face to the south. */
   private static void shutter(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int side = -1; side <= 1; side += 2) {
         s.box(side * 2.72 - .2, 0, -.28, side * 2.72 + .2, 6.9, .28, Sculpt.OLDBRASS);
         s.box(side * 2.72 - .27, 3.9, -.34, side * 2.72 + .27, 4.4, .34, Sculpt.BRASS);
         s.disc(v(side * 2.72, 6.5, .1), v(0, 0, 1), .42, .7, 6, Sculpt.BRASS);
         s.bone(side < 0 ? "weightL" : "weightR", "root", v(side * 3.2, 6.4, .3));
         chain(s, v(side * 3.12, 6.4, .3), v(side * 3.12, 5.4, .3), .25, .11, BAR);
         s.box(side * 3.12 - .2, 4.5, .1, side * 3.12 + .2, 5.4, .5, RUST);
         s.box(side * 3.12 - .24, 4.8, .06, side * 3.12 + .24, 4.95, .54, BARLIT);
         s.bone("root", "", null);
      }
      for (int i = 0; i < 7; i++) {
         double y = i * .57;
         s.bone("slat" + i, "root", v(0, y, 0));
         s.bar(v(-2.55, y + .29, .02 * (i % 2)), v(2.55, y + .29, .02 * (i % 2)), v(0, 1, .12), .55, .14, i == 3 ? RUST : BAR);
         s.bar(v(-2.5, y + .08, .1), v(2.5, y + .08, .1), v(0, 1, 0), .1, .1, BARLIT);
         for (int k = 0; k < 4; k++) {
            s.box(-2 + k * 1.33 - .07, y + .3, .06, -2 + k * 1.33 + .07, y + .44, .15, Sculpt.OLDBRASS);
         }
         // claws have been at the lowest three, from inside
         if (i < 3) {
            for (int k = 0; k < 4; k++) {
               double x = j(i, 70, 1.4) + k * .16;
               s.bar(v(x, y + .5, .11), v(x + .12, y + .12, .11), v(1, 0, 0), .05, .06, BARLIT);
            }
         }
      }
   }

   /** The south gate: two leaves, hinged at the posts. Shut across the line of z 0. */
   private static void gate(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int side = -1; side <= 1; side += 2) {
         s.bone(side < 0 ? "leafL" : "leafR", "root", v(side * 6.5, 0, 0));
         for (int i = 0; i < 7; i++) {
            double x = side * (.35 + i * .95), top = 7.2 - Math.pow(i / 6.0, 2) * 1.2 + .5;
            s.limb(v(x, .15, 0), v(x, top, 0), .24, BAR);
            s.shard(v(x, top - .1, 0), v(x, top + .8, 0), .3, BARLIT);
         }
         s.limb(v(side * 6.3, 0, 0), v(side * 6.3, 7, 0), .4, BAR);
         for (double y : new double[] {.5, 3.4, 6.1}) {
            s.bar(v(side * .15, y, 0), v(side * 6.4, y, 0), v(0, 1, 0), .34, .3, y == 3.4 ? Sculpt.OLDBRASS : BAR);
         }
         s.bar(v(side * .4, .7, .02), v(side * 6.1, 3.2, .02), v(0, 1, 0), .2, .2, RUST);
         s.disc(v(side * 3.2, 4.75, 0), v(0, 0, 1), .85, .22, 8, Sculpt.OLDBRASS);
         s.disc(v(side * 3.2, 4.75, 0), v(0, 0, 1), .5, .32, 6, BAR);
      }
      s.bone("leafR", "", null);
      s.box(-.1, 2.8, -.3, .9, 4, .3, RUST);
      s.disc(v(.4, 3.5, .32), v(0, 0, 1), .16, .1, 5, GROOVE);
   }

   private static void lever(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.disc(v(0, .1, 0), v(0, 1, 0), .5, .2, 6, Sculpt.OLDBRASS);
      s.box(-.22, .15, -.22, .22, 1.15, .22, BAR);
      s.box(-.3, .95, -.34, .3, 1.35, .34, Sculpt.OLDBRASS);
      s.disc(v(0, 1.15, 0), v(1, 0, 0), .3, .72, 6, Sculpt.BRASS);
      s.disc(v(.42, 1.15, 0), v(1, 0, 0), .14, .14, 5, BARLIT);
      s.bone("handle", "root", v(0, 1.15, 0));
      s.limb(v(0, 1.2, 0), v(0, 2, -.3), .13, Sculpt.BRASS);
      s.limb(v(0, 1.95, -.28), v(0, 2.35, -.43), .2, Sculpt.BONE);
      s.disc(v(-.1, 2.42, -.45), v(0, 1, 0), .15, .2, 5, Sculpt.BONE);
      s.disc(v(.1, 2.44, -.47), v(0, 1, 0), .15, .2, 5, Sculpt.BONE);
   }

   // ---------------------------------------------------------------- the hall

   private static double[] at(double r, double b, double y) {
      return v(x(r, b), y, z(r, b));
   }

   private static double deg(double r, double blocks) {
      return Math.toDegrees(blocks / r);
   }

   /**
    * The bars of one cage along the ring at r, from one bearing to another. {@code out} is 1 where outside is away from
    * the middle, -1 toward it. With {@code torn} the middle ones are bent, pushed from within.
    */
   private static void bars(SculptProps s, double r, double lo, double hi, double y0, double y1, int out, boolean torn, int seed) {
      double mid = (lo + hi) / 2, half = Math.toRadians(hi - lo) / 2 * r - .75;
      int n = (int)Math.floor(half / .95);
      double rail = y0 + 4.25;
      for (int i = -n; i <= n; i++) {
         double off = i * half / n, b = mid + deg(r, off);
         double[] side = v(Math.cos(Math.toRadians(b)), 0, Math.sin(Math.toRadians(b)));
         if (torn && Math.abs(off) < 2) {
            // torn at the foot, curled out and aside
            int to = off == 0 ? h(seed, 1) < .5 ? -1 : 1 : off < 0 ? -1 : 1;
            double low = 1.1 + h(seed, i + 30) * 1.4 + Math.abs(off) * -.25, wide = 1.95 + h(seed, i + 31) * .8 - Math.abs(off) * .1;
            double[] a = at(r, b, y1), c = at(r + out * .1, b, y0 + 4.5), d = at(r + out * .75, mid + deg(r, off + to * wide * .45), y0 + 3.7), e = at(r + out * (1.25 + h(seed, i + 32) * .5), mid + deg(r, off + to * wide), y0 + low + .9),
               f = at(r + out * (1.1 + h(seed, i + 33) * .5), mid + deg(r, off + to * (wide + .35)), y0 + low);
            s.bar(a, c, side, .28, .28, BAR);
            s.bar(c, d, side, .28, .28, BAR);
            s.bar(d, e, side, .27, .27, BAR);
            s.shard(Sculpt.mix(d, e, .92), f, .26, BARLIT);
            if (h(seed, i + 34) < .7) {
               s.shard(at(r, b, y0), at(r + out * .25, b + deg(r, j(seed, i + 35, .3)), y0 + .25 + .3 * h(seed, i + 36)), .28, RUST);
            }
            continue;
         }
         double lean = torn && Math.abs(off) < 3.4 ? .16 : 0;
         s.bar(at(r, b, y0), at(r + out * lean, b + (off > 0 ? 1 : -1) * deg(r, lean), (y0 + y1) / 2 - .6), side, .3, .3, h(seed, i + 40) < .14 ? RUST : BAR);
         s.bar(at(r + out * lean, b + (off > 0 ? 1 : -1) * deg(r, lean), (y0 + y1) / 2 - .7), at(r, b, y1), side, .27, .27, BAR);
      }
      rail(s, r, mid, half, y0 + .35, torn ? 2.1 : 0, seed);
      if (y1 - y0 > 5) {
         rail(s, r, mid, half, rail, 0, seed);
      }
      rail(s, r, mid, half, y1 - .3, 0, seed);
   }

   private static void rail(SculptProps s, double r, double mid, double half, double y, double gap, int seed) {
      int n = Math.max(2, (int)Math.round(half * 2 / 2.6));
      for (int i = 0; i < n; i++) {
         double a = -half + half * 2 * i / n, b = -half + half * 2 * (i + 1) / n;
         if (gap > 0) {
            if (a < 0 && b > -gap) {
               b = -gap;
            }
            if (b > 0 && a < gap && a > -gap) {
               a = gap;
            }
            if (a < -gap + .01 && b > gap || b - a < .1) {
               continue;
            }
         }
         s.bar(at(r, mid + deg(r, a), y), at(r, mid + deg(r, b), y), v(0, 1, 0), .32, .42, i % 3 == 1 && h(seed, i + 60) < .4 ? RUST : BAR);
      }
   }

   private static void heatLamp(SculptProps s, double x, double y, double z, double up) {
      s.limb(v(x, y + .5, z), v(x, up, z), .1, BAR);
      s.disc(v(x, y + .45, z), v(0, 1, 0), .3, .5, 6, Sculpt.OLDBRASS);
      s.disc(v(x, y + .2, z), v(0, 1, 0), .5, .24, 7, Sculpt.BRASS);
      s.disc(v(x, y, z), v(0, 1, 0), .74, .2, 8, Sculpt.OLDBRASS);
      s.ring(v(x, y - .12, z), v(0, 1, 0), .74, .08, .16, 12, Sculpt.BRASS, 0);
      s.disc(v(x, y - .14, z), v(0, 1, 0), .5, .16, 6, HEAT);
      s.limb(v(x - .74, y - .24, z), v(x + .74, y - .24, z), .05, BAR);
      s.limb(v(x, y - .25, z - .74), v(x, y - .25, z + .74), .05, BAR);
   }

   /** Loose straw, red under a lamp and pale elsewhere, and a low warmth on the floor. */
   private static void litter(SculptProps s, double x, double z, double wide, int n, boolean lit, int seed) {
      if (lit) {
         s.disc(v(x, .012, z), v(0, 1, 0), wide * .55, .02, 7, HEATLOW);
      }
      for (int i = 0; i < n; i++) {
         double a = h(seed, i) * Math.PI * 2, d = Math.sqrt(h(seed, i + 100)) * wide, t = h(seed, i + 200) * Math.PI, l = .25 + .45 * h(seed, i + 300);
         double px = x + Math.cos(a) * d, pz = z + Math.sin(a) * d, y = .04 + .1 * h(seed, i + 400);
         s.bar(v(px - Math.cos(t) * l, y, pz - Math.sin(t) * l), v(px + Math.cos(t) * l, y + j(seed, i + 500, .06), pz + Math.sin(t) * l), v(0, 1, 0), .05, .07, lit && d < wide * .7 ? STRAWRED : STRAW);
      }
   }

   private static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 7; i++) {
            double[] c = outer(side, i);
            double b = (c[0] + c[1]) / 2;
            int seed = 100 + i + (side > 0 ? 10 : 0);
            s.bone("outer" + seed, "root", null);
            if (Floor04Ground.keeper(side, i)) {
               s.bone("keeper", "root", null);
               keeper(s, b);
            } else {
               bars(s, OUTER, c[0], c[1], 0, 7, -1, true, seed);
               if (i % 2 == 0) {
                  double[] p = at(51.5, b + deg(51.5, 1.4), 0);
                  heatLamp(s, p[0], 4, p[2], 7);
                  litter(s, p[0], p[2], 2.6, 26, true, seed);
               } else {
                  double[] p = at(52.5, b - deg(52, 2), 0);
                  litter(s, p[0], p[2], 3, 16, false, seed);
               }
            }
            s.bone("upper" + seed, "root", null);
            bars(s, OUTER, c[0], c[1], 8, 14, -1, h(seed, 9) < .4, seed + 30);
         }
      }
      for (int k = 1; k < 16; k++) {
         if (k == 8) {
            continue;
         }
         double b = k * 22.5;
         s.bone("middle" + k, "root", null);
         bars(s, MIDDLE_OUT, b - 11.25, b + 11.25, 0, 7, 1, true, 200 + k);
         s.bone("within" + k, "root", null);
         if (through(b)) {
            // beside the shutter, and above it
            for (int side = -1; side <= 1; side += 2) {
               for (int i = 0; i < 3; i++) {
                  double at = b + side * deg(MIDDLE_IN, 3.2 + i * .85);
                  s.limb(at(MIDDLE_IN, at, 0), at(MIDDLE_IN, at, 7), .28, BAR);
               }
            }
            for (int i = -2; i <= 2; i++) {
               s.limb(at(MIDDLE_IN - .1, b + deg(MIDDLE_IN, i), 4.5), at(MIDDLE_IN - .1, b + deg(MIDDLE_IN, i), 7), .24, BAR);
            }
            rail(s, MIDDLE_IN - .1, b, 5.4, 4.45, 0, k);
         } else {
            bars(s, MIDDLE_IN, b - 11.25, b + 11.25, 0, 7, -1, false, 240 + k);
         }
         double[] p = at(35.5, b, 0);
         litter(s, p[0], p[2], 3, 18, false, 260 + k);
      }
      for (int i = 0; i < 5; i++) {
         double b = (INNER[i][0] + INNER[i][1]) / 2;
         s.bone("inner" + i, "root", null);
         bars(s, INNER_OUT, INNER[i][0], INNER[i][1], 0, 4, 1, true, 300 + i);
         s.bone("rim" + i, "root", null);
         bars(s, INNER_IN, INNER[i][0], INNER[i][1], 0, 4, -1, true, 310 + i);
         double[] p = at(22, b + deg(22, 3.6), 0);
         heatLamp(s, p[0], 3.1, p[2], 4);
         litter(s, p[0], p[2], 2.2, 30, true, 320 + i);
      }
      seen(s);
      great(s);
      above(s);
   }

   /** Lamps on their chains, rails with empty hooks, the vent's collar. */
   private static void above(SculptProps s) {
      for (int k = 0; k < 24; k++) {
         boolean outer = k < 16;
         double b = outer ? 11.25 + k * 22.5 : (k - 16) * 45 + 22.5, r = outer ? OUTER_WALK : MIDDLE_WALK, y = outer ? 12 : 10;
         double[] p = at(r, b, y);
         s.bone("lamp" + k, "root", null);
         double top = vault(r) - 1;
         chain(s, v(p[0], y + 1.2, p[2]), v(p[0], top, p[2]), 1.6, .2, BAR);
         s.disc(v(p[0], y + .95, p[2]), v(0, 1, 0), .5, .3, 6, Sculpt.OLDBRASS);
         s.disc(v(p[0], y + .7, p[2]), v(0, 1, 0), .8, .16, 8, Sculpt.OLDBRASS);
         s.box(p[0] - .34, y - .45, p[2] - .34, p[0] + .34, y + .55, p[2] + .34, COLD);
         s.bar(v(p[0], y - .4, p[2]), v(p[0], y + .5, p[2]), v(1, 0, 1), .62, .62, COLD);
         for (int i = 0; i < 6; i++) {
            double a = Math.PI * 2 * i / 6, c = Math.cos(a), d = Math.sin(a);
            s.limb(v(p[0] + c * .7, y + .7, p[2] + d * .7), v(p[0] + c * .5, y - .7, p[2] + d * .5), .09, BAR);
         }
         s.ring(v(p[0], y, p[2]), v(0, 1, 0), .64, .07, .12, 8, BAR, 0);
         s.disc(v(p[0], y - .72, p[2]), v(0, 1, 0), .5, .14, 6, Sculpt.OLDBRASS);
      }
      for (int k = 0; k < 2; k++) {
         double r = k == 0 ? 20 : 37, y = k == 0 ? 27 : 22;
         int parts = k == 0 ? 24 : 40;
         for (int i = 0; i < parts; i++) {
            if (i % 5 == 0) {
               s.bone("track" + k + "_" + i / 5, "root", null);
            }
            double b = 360.0 * i / parts, e = 360.0 * (i + 1) / parts;
            s.bar(at(r, b, y), at(r, e, y), v(0, 1, 0), .4, .16, Sculpt.OLDBRASS);
            s.bar(at(r, b, y - .24), at(r, e, y - .24), v(0, 1, 0), .1, .4, Sculpt.BRASS);
            if (i % 2 == 0) {
               chain(s, at(r, b, y + .2), at(r, b, vault(r) - .6), 1.3, .16, BAR);
               if (h(k, i) < .75) {
                  double[] p = at(r, b + 2, y - .3);
                  double long_ = 1 + 3 * h(k, i + 50);
                  chain(s, p, v(p[0], p[1] - long_, p[2]), .45, .14, BAR);
                  hook(s, p[0], p[1] - long_ - .7, p[2]);
               }
            }
         }
      }
      s.bone("vent", "root", null);
      s.ring(v(0, 36.6, 0), v(0, 1, 0), 7.6, .5, .9, 28, Sculpt.OLDBRASS, 0);
      s.ring(v(0, 36.2, 0), v(0, 1, 0), 7, .3, .3, 28, Sculpt.BRASS, 0);
      s.disc(v(0, 37, 0), v(0, 1, 0), 1.4, 1.2, 7, BAR);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6;
         s.bar(v(Math.cos(a), 37, Math.sin(a)), v(Math.cos(a) * 7.4, 36.7, Math.sin(a) * 7.4), v(0, 1, 0), .5, .35, BAR);
      }
      leashes(s, "outerleash", OUTER - 1.4, OUTER, 6.75, 30, 330, 50, false);
      leashes(s, "northleash", MIDDLE_OUT + 1.6, MIDDLE_OUT, 6.75, 7, 37, 8, false);
      leashes(s, "innerleash", INNER_IN - 1.1, INNER_IN, 3.78, 0, 360, 40, true);
      s.bone("root", "", null);
   }

   /** The iron track the leashes ran along, on brackets from the cages: the Harks still hang from it. */
   private static void leashes(SculptProps s, String name, double r, double bars, double y, double from, double to, int parts, boolean caged) {
      for (int i = 0; i < parts; i++) {
         if (i % 5 == 0) {
            s.bone(name + i / 5, "root", null);
         }
         double b = from + (to - from) * i / parts, e = from + (to - from) * (i + 1) / parts;
         if (!caged && Math.abs(turn(b - 180)) < 10) {
            continue;
         }
         s.bar(at(r, b, y), at(r, e, y), v(0, 1, 0), .22, .1, Sculpt.OLDBRASS);
         s.bar(at(r, b, y - .1), at(r, e, y - .1), v(0, 1, 0), .06, .3, BAR);
         if (!caged || Floor04.inner(b) != null) {
            s.bar(at(r, b, y + .06), at(bars, b, y + .3), v(0, 1, 0), .14, .16, i % 4 == 1 ? RUST : BAR);
            s.bar(at(r + (bars - r) * .3, b, y), at(bars, b, y - .55), v(0, 1, 0), .1, .1, BAR);
         }
      }
   }

   /** Where a line across a cage lies: along the ring from its middle, and inward from its face. */
   private static void set(SculptProps s, double r, double b, double off) {
      double at = b + deg(r, off);
      s.blocksAt(x(r, at), 0, z(r, at), -at);
   }

   /** The eight things to be seen in the cages that do not go through. */
   private static void seen(SculptProps s) {
      int n = 0;
      for (int k = 1; k < 16; k++) {
         double b = k * 22.5;
         if (k == 8 || through(b)) {
            continue;
         }
         s.bone("seen" + n, "root", null);
         set(s, 34.6, b, n % 2 == 0 ? 2 : -2);
         switch (n) {
            case 0 -> { // a bucket, chewed
               for (int i = 0; i < 10; i++) {
                  double a = Math.PI * 2 * i / 10, c = Math.cos(a), d = Math.sin(a);
                  s.bar(v(c * .34, .05, d * .34), v(c * .46, .55 + .35 * h(i, 80), d * .46), v(-d, 0, c), .3, .06, i % 4 == 1 ? RUST : BARLIT);
               }
               s.disc(v(0, .06, 0), v(0, 1, 0), .36, .08, 6, RUST);
               s.tube(v(.5, .2, .1), v(1.1, .1, .5), .1, .05, BAR);
            }
            case 1 -> { // a drip stand, its tube bitten through
               s.disc(v(0, .08, 0), v(0, 1, 0), .45, .1, 5, Sculpt.OLDBRASS);
               s.limb(v(0, .1, 0), v(.12, 3, 0), .08, Sculpt.BRASS);
               s.limb(v(-.35, 2.9, 0), v(.55, 3, 0), .07, Sculpt.BRASS);
               s.box(.35, 2.2, -.12, .65, 2.8, .12, Sculpt.STEEL);
               s.box(.32, 2.1, -.15, .68, 2.25, .15, Sculpt.BRASS);
               s.tube(v(.5, 2.1, 0), v(.75, .9, .3), .1, .06, Sculpt.TUBE);
               s.shard(v(.75, .95, .3), v(.72, .6, .34), .07, Sculpt.TUBE);
            }
            case 2 -> { // collars, cut, laid in a row
               for (int i = 0; i < 6; i++) {
                  double x = -1.6 + i * .65;
                  s.ring(v(x, .1, j(i, 82, .15)), v(j(i, 83, .2), 1, .1), .24, .06, .16, 10, Sculpt.LEATHER, .15);
                  s.box(x - .06, .04, .2, x + .06, .16, .3, Sculpt.BRASS);
               }
            }
            case 3 -> { // a nest of surgeon's gloves
               for (int i = 0; i < 16; i++) {
                  double a = i * 2.4, d = .25 + .05 * i, x = Math.cos(a) * d, z = Math.sin(a) * d, y = .08 + .2 * h(i, 84);
                  s.bar(v(x, y, z), v(x + Math.cos(a + 1) * .3, y + .06, z + Math.sin(a + 1) * .3), v(0, 1, 0), .07, .2, Sculpt.LINEN);
                  for (int f = 0; f < 3; f++) {
                     s.limb(v(x + Math.cos(a + 1) * .28, y + .05, z + Math.sin(a + 1) * .28), v(x + Math.cos(a + .6 + f * .4) * .5, y + .02, z + Math.sin(a + .6 + f * .4) * .5), .05, Sculpt.LINEN);
                  }
               }
            }
            case 4 -> { // the trough, licked to the metal
               s.bar(v(-1.3, .5, -.32), v(1.3, .5, -.32), v(0, 1, -.4), .6, .07, RUST);
               s.bar(v(-1.3, .5, .32), v(1.3, .5, .32), v(0, 1, .4), .6, .07, RUST);
               s.box(-1.3, .2, -.22, 1.3, .27, .22, BARLIT);
               for (int e = -1; e <= 1; e += 2) {
                  s.box(e * 1.3 - .05, .15, -.4, e * 1.3 + .05, .78, .4, BAR);
                  s.box(e * 1 - .08, 0, -.45, e * 1 + .08, .2, .45, BAR);
               }
            }
            case 5 -> { // days, scored by claw on a slate against the bars
               s.bar(v(0, 0, -.9), v(0, 2.8, -1.4), v(1, 0, 0), 3.2, .16, CHIP);
               for (int i = 0; i < 30; i++) {
                  double x = -1.35 + i % 10 * .28, y = 2.4 - i / 10 * .75, z = -1.235 - (y - 1.4) * .178;
                  if (i % 5 == 4) {
                     s.bar(v(x - 1.05, y + .05, z + .02), v(x - .1, y + .45, z - .05), v(0, 1, 0), .05, .05, GROOVE);
                  } else {
                     s.bar(v(x, y, z), v(x + .04, y + .5, z - .085), v(1, 0, 0), .05, .05, GROOVE);
                  }
               }
            }
            case 6 -> { // a stretcher on its side
               for (int e = 0; e < 2; e++) {
                  s.limb(v(-1.5, .1 + e * .75, e * .25), v(1.5, .12 + e * .75, e * .25), .1, Sculpt.OAK);
               }
               s.bar(v(-1.15, .5, .13), v(1.15, .48, .13), v(0, 1, .33), .74, .05, Sculpt.APRON);
               s.bar(v(.4, .3, .2), v(1.15, .12, .5), v(0, 1, .4), .4, .04, Sculpt.APRON);
               s.bar(v(-.5, .5, .18), v(-.45, .1, .6), v(1, 0, 0), .16, .05, Sculpt.LEATHER);
            }
            default -> { // a small bed, made
               s.box(-.45, .3, -.9, .45, .42, .9, Sculpt.OAK);
               s.box(-.42, .42, -.86, .42, .56, .86, Sculpt.LINEN);
               s.bar(v(0, .6, -.2), v(0, .58, .88), v(1, 0, 0), .94, .07, Sculpt.RED);
               s.bar(v(.46, .5, -.2), v(.48, .3, .86), v(0, 1, 0), .3, .05, Sculpt.RED);
               s.bar(v(-.3, .64, -.62), v(.3, .64, -.62), v(0, 0, 1), .34, .14, Sculpt.LINEN);
               for (int e = -1; e <= 1; e += 2) {
                  for (int q = -1; q <= 1; q += 2) {
                     s.limb(v(e * .43, 0, q * .88), v(e * .43, q < 0 ? 1 : .75, q * .88), .07, BAR);
                  }
               }
               s.limb(v(-.43, .96, -.88), v(.43, .96, -.88), .07, BAR);
               s.limb(v(-.43, .7, .88), v(.43, .7, .88), .06, BAR);
            }
         }
         n++;
      }
      s.blocksAt(0, 0, 0, 0);
   }

   /** A desk, a stool, a coat, and a board of hooks for leashes: 33, the last as thick as an arm. */
   private static void keeper(SculptProps s, double b) {
      set(s, 54, b, 2.5);
      s.box(-1.5, .95, -.6, 1.5, 1.08, .6, Sculpt.OAK);
      s.box(-1.4, .1, -.5, -.6, .95, .5, Sculpt.SPRUCE);
      s.box(.6, .1, -.5, 1.4, .95, .5, Sculpt.SPRUCE);
      for (int i = 0; i < 3; i++) {
         s.box(-1.3, .2 + i * .25, .5, -.7, .4 + i * .25, .54, Sculpt.OAK);
         s.box(-1.06, .28 + i * .25, .54, -.94, .33 + i * .25, .6, Sculpt.BRASS);
      }
      s.bar(v(-.3, 1.11, 0), v(.4, 1.11, .1), v(0, 0, 1), .5, .04, Sculpt.LINEN);
      s.disc(v(1.1, 1.16, -.2), v(0, 1, 0), .13, .16, 5, Sculpt.OLDBRASS);
      s.disc(v(-1.1, 1.3, -.2), v(0, 1, 0), .16, .1, 6, Sculpt.OLDBRASS);
      s.box(-1.2, 1.1, -.3, -1, 1.5, -.1, Sculpt.LAMP);
      s.disc(v(-1.1, 1.55, -.2), v(0, 1, 0), .18, .1, 6, Sculpt.BRASS);
      s.disc(v(.1, .62, 1.3), v(0, 1, 0), .32, .1, 6, Sculpt.OAK);
      for (int i = 0; i < 3; i++) {
         double a = i * 2.1;
         s.limb(v(.1, .6, 1.3), v(.1 + Math.cos(a) * .35, 0, 1.3 + Math.sin(a) * .35), .07, Sculpt.OAK);
      }
      set(s, 56.4, b, -2);
      s.box(-2.9, 1.1, -.1, 2.9, 3.9, 0, Sculpt.SPRUCE);
      s.box(-3, 3.85, -.12, 3, 4, .08, Sculpt.OLDBRASS);
      s.box(-3, 1, -.12, 3, 1.15, .08, Sculpt.OLDBRASS);
      for (int i = 0; i < 33; i++) {
         boolean last = i == 32;
         double x = last ? 2.3 : -2.6 + i % 8 * .56, y = last ? 2.7 : 3.55 - i / 8 * .65, k = last ? 3.2 : 1;
         s.limb(v(x, y, 0), v(x, y, .16 * k), .05 * k, Sculpt.BRASS);
         s.limb(v(x, y, .15 * k), v(x, y + .13 * k, .2 * k), .05 * k, Sculpt.BRASS);
         if (!last) {
            s.box(x - .1, y - .2, .005, x + .1, y - .1, .02, Sculpt.OLDBRASS);
         }
      }
      set(s, 55.8, b, -6.3);
      s.limb(v(0, 0, 0), v(0, 2.9, 0), .1, Sculpt.OAK);
      s.disc(v(0, .06, 0), v(0, 1, 0), .4, .1, 5, Sculpt.OAK);
      for (int i = 0; i < 7; i++) {
         double a = Math.PI * 2 * i / 7;
         s.bar(v(Math.cos(a) * .16, 2.75, Math.sin(a) * .12), v(Math.cos(a) * .42, .9 + .2 * h(i, 90), Math.sin(a) * .3), v(-Math.sin(a), 0, Math.cos(a)), .34, .07, Sculpt.COAT);
      }
      s.bar(v(-.4, 2.5, 0), v(-.55, 1.4, .1), v(0, 0, 1), .24, .22, Sculpt.COAT);
      s.bar(v(.4, 2.5, 0), v(.55, 1.4, .1), v(0, 0, 1), .24, .22, Sculpt.COAT);
      s.bar(v(-.45, 2.6, 0), v(.45, 2.6, 0), v(0, 0, 1), .3, .2, Sculpt.COAT);
      s.disc(v(0, 3, 0), v(0, 1, .2), .35, .08, 6, Sculpt.HOOD);
      s.disc(v(0, 3.12, 0), v(0, 1, .2), .2, .24, 5, Sculpt.HOOD);
      s.blocksAt(0, 0, 0, 0);
   }

   /** The bars of the great cage bend as one: where the bar that belongs at {@code home} stands at a height, and how far out. */
   private static double[] bent(double home, double foot, double wide, double y) {
      double x = y < 5 ? foot + (wide - foot) * smooth(y / 5) : wide + (home - wide) * smooth((y - 5) / 8);
      double out = y < 5 ? 1.2 + 1.8 * smooth(y / 5) : 3 * (1 - smooth((y - 5) / 8));
      return v(x, y, GREAT_FACE + out);
   }

   private static void great(SculptProps s) {
      double[][] pushed = {{-3.6, -5, -5.9}, {-1.2, -2.9, -3.4 - .4}, {1.2, 2.9, 5.4 + .4}, {3.6, 4.7, 7.2}, {6, 6.7, 8.8}};
      s.bone("great", "root", null);
      for (int i = 0; i < 14; i++) {
         double home = -15.6 + 2.4 * i;
         double[] p = null;
         for (double[] q : pushed) {
            if (Math.abs(q[0] - home) < .1) {
               p = q;
            }
         }
         if (p == null) {
            double lean = home == 8.4 || Math.abs(home + 6) < .1 ? .2 * Math.signum(home) : 0;
            for (int k = 0; k < 3; k++) {
               double a = k * 7.8, b = Math.min(23.2, a + 7.9), bulge = k == 0 ? lean : 0;
               s.limb(v(home + (k == 0 ? 0 : bulge), a, GREAT_FACE), v(home, b, GREAT_FACE), .72, BAR);
               s.bar(v(home, a, GREAT_FACE), v(home, b, GREAT_FACE), v(1, 0, 1), .74, .74, BAR);
            }
            s.disc(v(home, .2, GREAT_FACE), v(0, 1, 0), .65, .4, 5, RUST);
            continue;
         }
         double[] last = bent(p[0], p[1], p[2], 0);
         for (int k = 1; k <= 13; k++) {
            double[] to = bent(p[0], p[1], p[2], k);
            s.bar(last, to, v(1, 0, 0), .74, .74, k == 1 ? BARLIT : BAR);
            s.bar(last, to, v(1, 0, 1), .76, .76, k == 1 ? BARLIT : BAR);
            last = to;
         }
         s.limb(last, v(p[0], 23.2, GREAT_FACE), .74, BAR);
         s.bar(last, v(p[0], 23.2, GREAT_FACE), v(1, 0, 1), .76, .76, BAR);
      }
      for (double y : new double[] {14.2, 18.6, 22.8}) {
         for (int k = 0; k < 8; k++) {
            s.bar(v(-16.4 + k * 4.1, y, GREAT_FACE + .1), v(-12.3 + k * 4.1, y, GREAT_FACE + .1), v(0, 1, 0), .7, 1.1, k % 3 == 2 ? RUST : BAR);
         }
      }
      // what is left of the two lower rails, torn at the ends
      for (double y : new double[] {5.4, 10}) {
         double l = hole(y)[0] - 2.7, r = hole(y)[1] + 3.6;
         s.bar(v(-16.4, y, GREAT_FACE + .1), v(l, y, GREAT_FACE + .1), v(0, 1, 0), .7, 1, BAR);
         s.shard(v(l - .4, y, GREAT_FACE + .1), v(l + 1.4, y + .3, GREAT_FACE + 1.8), .8, BARLIT);
         s.bar(v(r, y, GREAT_FACE + .1), v(16.4, y, GREAT_FACE + .1), v(0, 1, 0), .7, 1, BAR);
         s.shard(v(r + .4, y, GREAT_FACE + .1), v(r - 1.2, y - .3, GREAT_FACE + 2), .8, BARLIT);
      }
      // two bars bitten through half their thickness: an arc of dents, in two rows
      for (int row = 0; row < 2; row++) {
         for (int i = 0; i < 5; i++) {
            double t = (i - 2) / 2.0, y = 6.5 + row * .5 + t * t * .28;
            double[] q = bent(1.2, 2.9, 5.8, y);
            s.disc(v(q[0] - .38, y + t * .5, q[2] + t * .3), v(1, 0, 0), .11, .1, 4, GROOVE);
            double[] e = bent(3.6, 4.7, 7.2, y);
            s.disc(v(e[0] + t * .3, y + t * .5, e[2] + .42), v(0, 0, 1), .11, .1, 4, GROOVE);
         }
      }
      double[] smear = bent(1.2, 2.9, 5.8, 3.6), to = bent(1.2, 2.9, 5.8, 4.5);
      s.bar(v(smear[0] - .4, smear[1], smear[2] + .05), v(to[0] - .4, to[1], to[2]), v(0, 0, 1), .3, .06, VIOLET);
      s.bar(v(smear[0] - .4, smear[1] - .5, smear[2]), v(smear[0] - .4, smear[1], smear[2]), v(0, 0, 1), .1, .06, VIOLET);
      s.bone("glow", "root", null);
      double[] ga = bent(-1.2, -2.9, -3.8, 4.6), gb = bent(-1.2, -2.9, -3.8, 5.6);
      s.bar(v(ga[0] + .4, ga[1], ga[2]), v(gb[0] + .4, gb[1], gb[2]), v(0, 0, 1), .35, .06, WARM);
      sill(s);
      // the same left foot, twice, high on the west wall; under it older, smaller ones on the back
      s.bone("marks", "root", null);
      for (int set = 0; set < 2; set++) {
         for (int i = 0; i < 4; i++) {
            double z = -52.5 + set * 3.4 + i * .7, top = 10.6 - set * 1.1, low = top - (i == 2 ? 2.1 : 4.2);
            wallGroove(s, v(-17.45, top, z), v(-17.45, low, z + .5), true, .16);
         }
      }
      for (int set = 0; set < 3; set++) {
         for (int i = 0; i < 4; i++) {
            double x = -11 + set * 4.6 + i * .4, top = 4.4 + h(set, 95) * 1.6;
            wallGroove(s, v(x, top, -57.45), v(x + .3, top - (i == 2 ? .9 : 1.8), -57.45), false, .1);
         }
      }
      s.bone("nest", "root", null);
      for (int i = 0; i < 150; i++) {
         double a = i * 2.39996, d = 3 + 2.1 * Math.sqrt(h(i, 96)), l = .5 + .5 * h(i, 97), t = a + Math.PI / 2 + j(i, 98, .35), y = .06 + .5 * h(i, 99) * smooth((d - 2.8) / 1.6);
         double x = Math.cos(a) * d, z = -51.5 + Math.sin(a) * d;
         s.bar(v(x - Math.cos(t) * l, y, z - Math.sin(t) * l), v(x + Math.cos(t) * l, y + j(i, 101, .12), z + Math.sin(t) * l), v(0, 1, 0), .08, .12, i % 4 == 0 ? STRAWRED : STRAW);
      }
      for (int i = 0; i < 40; i++) {
         double a = -.9 + 1.5 * i / 40, x = 4.5 + Math.cos(a) * (6.4 + j(i, 102, .7)), z = -49 + Math.sin(a) * (6.4 + j(i, 102, .7)), t = a + Math.PI / 2;
         if (z > -56.6 && z < -46.8) {
            s.bar(v(x - Math.cos(t) * .6, .06 + .12 * h(i, 103), z - Math.sin(t) * .6), v(x + Math.cos(t) * .6, .08, z + Math.sin(t) * .6), v(0, 1, 0), .07, .1, STRAW);
         }
      }
      // straw that settles, as if a weight had just gone from it
      s.bone("settle", "root", v(0, 0, -51.5));
      s.disc(v(0, .012, -51.5), v(0, 1, 0), 2.3, .02, 9, HEATLOW);
      for (int i = 0; i < 60; i++) {
         double a = i * 2.39996, d = 3 * Math.sqrt(h(i, 105)), t = a + j(i, 106, .8) + 1.57, l = .5 + .3 * h(i, 107);
         s.bar(v(Math.cos(a) * d - Math.cos(t) * l, .05, -51.5 + Math.sin(a) * d - Math.sin(t) * l), v(Math.cos(a) * d + Math.cos(t) * l, .07, -51.5 + Math.sin(a) * d + Math.sin(t) * l), v(0, 1, 0), .07, .11, i % 3 == 0 ? STRAW : STRAWRED);
      }
      for (int i = -1; i <= 1; i++) {
         s.bone("greatlamp" + (i + 1), "root", null);
         heatLamp(s, i * 11, i == 0 ? 8.5 : 5, i == 0 ? -53.5 : -51, 24);
      }
      s.bone("root", "", null);
   }

   private static void wallGroove(SculptProps s, double[] a, double[] b, boolean west, double wide) {
      double[] side = west ? v(0, 0, 1) : v(1, 0, 0);
      double e = wide * .75;
      s.bar(a, b, side, wide, .06, GROOVE);
      s.bar(Sculpt.v(a[0] + (west ? 0 : e), a[1] - .1, a[2] + (west ? e : 0)), Sculpt.v(b[0] + (west ? 0 : e * .7), b[1] + .3, b[2] + (west ? e * .7 : 0)), side, wide * .5, .1, CHIP);
   }

   /** The stone before the hole, drawn, so that the grooves go down into it: 9 wide, z -45.5 to -40.5. */
   private static void sill(SculptProps s) {
      s.bone("sill", "root", null);
      double z0 = -45.5, z1 = -40.5, w = 4.5;
      s.box(-w, -.95, z0, w, -.32, z1, GROOVE);
      // each foot: its inmost groove, and which way the others follow
      double at = -w;
      double[] x = new double[8], end = new double[8];
      for (int i = 0; i < 4; i++) {
         x[3 - i] = -.9 - i * .7;
         end[3 - i] = z0 + .2 + 4.6 - Math.abs(i - 1) * .2;
         x[4 + i] = .9 + i * .7;
         end[4 + i] = z0 + .2 + (i == 2 ? 2.3 : 4.6 - Math.abs(i - 1) * .2);
      }
      for (int i = 0; i < 8; i++) {
         double half = .1;
         slab(s, at, x[i] - half, z0, z1, i);
         // the groove closes toward its end
         slab(s, x[i] - half, x[i] + half, end[i], z1, i + 20);
         s.box(x[i] - half, -.34, end[i] - .5, x[i] + half, -.14, end[i], CHIP);
         s.bar(v(x[i] + .14, .01, z0 + .6), v(x[i] + .13, .015, end[i] - .2), v(1, 0, 0), .06, .04, CHIP);
         at = x[i] + half;
      }
      slab(s, at, w, z0, z1, 9);
      // the short one behind, on each foot's inner side
      for (int side = -1; side <= 1; side += 2) {
         s.bar(v(side * 1.2, .008, -46.4), v(side * 1.15, .008, -45.6), v(1, 0, 0), .16, .03, GROOVE);
      }
   }

   private static void slab(SculptProps s, double x0, double x1, double z0, double z1, int seed) {
      if (z1 - z0 < .02) {
         return;
      }
      int n = x1 - x0 > .3 ? 2 : 1;
      for (int i = 0; i < n; i++) {
         double a = z0 + (z1 - z0) * i / n, b = z0 + (z1 - z0) * (i + 1) / n;
         s.box(x0, -.33, a, x1, -.002 * ((seed + i) % 3), b, Sculpt.DTILE);
      }
   }
}
