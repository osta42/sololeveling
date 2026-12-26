package com.sololeveling;

import static com.sololeveling.GateS3Shapes.*;
import static com.sololeveling.Sculpt.v;

/** The bodies of the Parted Sea: six creatures and Old Fathom. Sixteenths of a block, feet at 0, looking south. */
final class GateS3Bodies {
   private static final Sculpt.Mat FIN = Sculpt.mat(Sculpt.METAL, 0, .9, 0x2a3a40, 0x223036, 0x36494f), SILVER = Sculpt.mat(Sculpt.METAL, .05, 1, 0x9ab0b4, 0x86a0a6, 0xb8ccd0),
      TAR = Sculpt.mat(Sculpt.PLANK, 0, .2, 0x4a3a26, 0x3c2e1e, 0x5c4a30), ROPE = Sculpt.mat(Sculpt.CLOTH, 0, .05, 0x8a7448, 0x766238, 0x9c8658), GUM = Sculpt.mat(Sculpt.CLOTH, .05, .3, 0xd8b8a0, 0xc8a48c, 0xe6ccb8),
      CLAW = Sculpt.mat(Sculpt.ROCK, 0, .2, 0xc87a5a, 0xb46a4c, 0xd88e6c), CRAB = Sculpt.mat(Sculpt.ROCK, 0, .15, 0x8a5644, 0x7a4a3a, 0x9c6652), OAKD = Sculpt.mat(Sculpt.PLANK, 0, .15, 0x3a2618, 0x302014, 0x46301f),
      PAINT = Sculpt.mat(Sculpt.CLOTH, 0, .15, 0xd8c4ac, 0xcab49c, 0xe4d2bc), PAINTR = Sculpt.mat(Sculpt.CLOTH, 0, .15, 0x9a3a34, 0x8a302c, 0xaa463e), GILTW = Sculpt.mat(Sculpt.METAL, 0, .7, 0xb08a3c, 0x9c7832, 0xc49c4a),
      RAYT = Sculpt.mat(Sculpt.CLOTH, 0, .2, 0x0e2c34, 0x0a242c, 0x14363e), RAYB = Sculpt.mat(Sculpt.CLOTH, .03, .1, 0x9cb8b4, 0x8aa8a4, 0xaec8c4), BELLG = Sculpt.mat(Sculpt.METAL, .12, .7, 0x4e8a72, 0x427a64, 0x5e9a82, 0x8a6a40),
      BELLI = Sculpt.mat(Sculpt.GLOW, 1.6, 0, 0xa8f0d8), FLESH = Sculpt.mat(Sculpt.CLOTH, .1, .3, 0x8fd8c0, 0x7ac8b0, 0xa8e8d2), WATERW = Sculpt.mat(Sculpt.GLOW, 1.2, 0, 0x5cc8b4);

   private GateS3Bodies() {
   }

   static void shape(String name, SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      switch (name) {
         case "stitchfish" -> stitch(s, "root", "");
         case "hawser" -> hawser(s);
         case "bell" -> bell(s);
         case "keelback" -> keelback(s);
         case "figurehead" -> figurehead(s);
         case "mantle" -> mantle(s);
         case "fathom" -> fathom(s);
         default -> {
         }
      }
   }

   /** A turned body: pairs of radius and height. */
   static void lathe(SculptProps s, double[][] p, int parts, double thick, Sculpt.Mat m) {
      for (int i = 0; i + 1 < p.length; i++) {
         for (int k = 0; k < parts; k++) {
            double a = Math.PI * 2 * k / parts, c = Math.cos(a), q = Math.sin(a), r = Math.max(p[i][0], p[i + 1][0]);
            s.bar(v(c * p[i][0], p[i][1], q * p[i][0]), v(c * p[i + 1][0], p[i + 1][1], q * p[i + 1][0]), v(-q, 0, c), 2 * Math.PI * r / parts * 1.05, thick, m);
         }
      }
   }

   // ---------------------------------------------------------------- the Stitchfish

   /** A fish like a sail needle, the thread coming out of its mouth and never ending. */
   static void stitch(SculptProps s, String parent, String tag) {
      s.bone("body" + tag, parent, v(0, 8, 0));
      s.box(-1.5, 5.4, -5, 1.5, 10.4, 5, FIN);
      s.box(-1.75, 6.4, -4, 1.75, 9, 6, SILVER);
      s.bar(v(0, 10.2, -5), v(0, 14, -1), v(1, 0, 0), .5, 4.2, FIN);
      s.bar(v(0, 10.4, -1), v(0, 12.4, 3), v(1, 0, 0), .5, 2.4, FIN);
      s.bone("head" + tag, "body" + tag, v(0, 8, 5));
      s.bar(v(0, 8, 4.6), v(0, 7.8, 10), v(1, 0, 0), 2.7, 4, FIN);
      s.bar(v(0, 7.8, 9), v(0, 7.8, 17), v(1, 0, 0), 1.3, 1.5, SILVER);
      s.limb(v(0, 7.8, 16), v(0, 7.9, 25), .7, Sculpt.STEEL);
      for (int side = -1; side <= 1; side += 2) {
         s.disc(v(side * 1.4, 8.8, 7.4), v(1, 0, 0), 1, .5, 5, BIOL);
         s.bar(v(side * 1.4, 6.4, 2), v(side * 4.6, 4.4, -2.6), v(0, 1, .2), 2.2, .35, FIN);
         s.bar(v(side * 1.2, 5.8, 9), v(side * .9, 6.2, 5), v(0, 1, 0), 1.6, .4, SILVER);
      }
      s.bone("aft" + tag, "body" + tag, v(0, 8, -5));
      s.bar(v(0, 8, -4.6), v(0, 8, -11), v(1, 0, 0), 2.1, 3.6, FIN);
      s.bar(v(0, 8.1, -5), v(0, 8.1, -10), v(1, 0, 0), 2.3, 1.4, SILVER);
      s.bone("fluke" + tag, "aft" + tag, v(0, 8, -10.6));
      s.bar(v(0, 8, -10), v(0, 14, -16), v(1, 0, 0), .6, 2.6, FIN);
      s.bar(v(0, 8, -10), v(0, 2.4, -15), v(1, 0, 0), .6, 2.4, FIN);
      s.bar(v(0, 8, -9.6), v(0, 8, -13), v(1, 0, 0), .8, 2.4, SILVER);
      s.bone("trail" + tag, "body" + tag, v(0, 8, 6));
      for (int i = 0; i < 9; i++) {
         double z = 6 - i * 5, x = (i % 2 == 0 ? 1 : -1) * (1.6 + .3 * i), x2 = -(i % 2 == 0 ? 1 : -1) * (1.9 + .3 * i);
         s.limb(v(x, 7 + .5 * i % 3, z), v(x2, 7.4 + .4 * i % 3, z - 5.1), .32, THREAD);
      }
   }

   // ---------------------------------------------------------------- the Hawser

   /** How many joints it has, how long each. */
   static final int JOINTS = 8;
   static final double JOINT = 15;

   private static void hawser(SculptProps s) {
      s.bone("rope", "root", v(0, 14, 0));
      s.bone("j0", "rope", v(0, 14, 0));
      // the head: an eye splice coming apart in three
      for (int k = 0; k < 3; k++) {
         double a = Math.PI * 2 * k / 3 + Math.PI / 2, c = Math.cos(a), q = Math.sin(a);
         s.bone("jaw" + k, "j0", v(c * 3, 14 + q * 3, 0));
         s.bar(v(c * 3.4, 14 + q * 3.4, -2), v(c * 6.4, 14 + q * 6.4, 8), v(-q, c, 0), 7.4, 3, TAR);
         s.bar(v(c * 6.2, 14 + q * 6.2, 7), v(c * 3.4, 14 + q * 3.4, 17), v(-q, c, 0), 5.4, 2.4, TAR);
         s.bar(v(c * 3.4, 14 + q * 3.4, 16), v(c * .8, 14 + q * .8, 22), v(-q, c, 0), 3, 1.8, ROPE);
         s.bar(v(c * 2.2, 14 + q * 2.2, 0), v(c * 4.8, 14 + q * 4.8, 8), v(-q, c, 0), 5, 1, GUM);
         s.bar(v(c * 4.6, 14 + q * 4.6, 7.6), v(c * 2.2, 14 + q * 2.2, 15.6), v(-q, c, 0), 3.4, 1, GUM);
         for (int i = 0; i < 3; i++) {
            for (int e = -1; e <= 1; e += 2) {
               double z = 6 + i * 4, r = 5 - i * .9, w = 2.6 - i * .5;
               s.shard(v(c * r - q * w * e, 14 + q * r + c * w * e, z), v(c * (r - 3) - q * w * .7 * e, 14 + q * (r - 3) + c * w * .7 * e, z + 1.6), .9, Sculpt.BONE);
            }
         }
         s.disc(v(c * 6.9 - q * 2.4, 14 + q * 6.9 + c * 2.4, 3), v(c, q, 0), 1, .6, 5, BIOL);
      }
      s.bone("j0", "rope", null);
      s.disc(v(0, 14, -1), v(0, 0, 1), 5, 3, 6, GUM);
      for (int j = 0; j < JOINTS; j++) {
         if (j > 0) {
            s.bone("j" + j, "j" + (j - 1), v(0, 14, -JOINT * j));
         }
         double z = -JOINT * j, wide = j > 5 ? 1 - (j - 5) * .16 : 1;
         for (int k = 0; k < 3; k++) {
            for (int i = 0; i < 3; i++) {
               double a = (j * 3 + i) * .7 + Math.PI * 2 * k / 3, b = a + .7, r = 4.1 * wide, z0 = z - i * 5, z1 = z0 - 5.3;
               s.limb(v(Math.cos(a) * r, 14 + Math.sin(a) * r, z0 + .2), v(Math.cos(b) * r, 14 + Math.sin(b) * r, z1), 5.6 * wide, k == 0 ? ROPE : TAR);
            }
         }
         if (j % 2 == 0) {
            s.ring(v(0, 14, z - 7), v(0, 0, 1), 7 * wide, 1.3, 2.4, 9, j == 0 ? COPPERG : Sculpt.LEATHER, 0);
         }
         // weed hangs from it
         for (int i = 0; i < 3; i++) {
            double x = -5 + 10 * Sculpt.hash(j, i, 5), l = 5 + 9 * Sculpt.hash(j, i, 6), zz = z - 2 - i * 4.4;
            s.bar(v(x, 9.6, zz), v(x * 1.2, 9.6 - l, zz - 2), v(0, 0, 1), 1.7, .3, KELP);
         }
      }
   }

   // ---------------------------------------------------------------- the Drift Bell

   private static void bell(SculptProps s) {
      s.bone("bell", "root", v(0, 24, 0));
      lathe(s, new double[][]{{13, 15}, {11.6, 18}, {10.6, 25}, {9, 30}, {5.4, 33.4}, {.6, 34.6}}, 12, 1.3, BELLG);
      s.ring(v(0, 15.4, 0), v(0, 1, 0), 12.9, 1.6, 2.2, 16, COPPERG, 0);
      s.ring(v(0, 26, 0), v(0, 1, 0), 10.9, .8, 1.2, 14, Sculpt.OLDBRASS, 0);
      s.ring(v(0, 37, 0), v(1, 0, .2), 2.4, 1.1, 1.3, 8, COPPERG, 0);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * i / 3 + .3;
         s.box(Math.cos(a) * 11.4 - .8, 20.4, Math.sin(a) * 11.4 - .8, Math.cos(a) * 11.4 + .8, 23, Math.sin(a) * 11.4 + .8, BIOL);
      }
      s.bone("light", "bell", v(0, 22, 0));
      s.disc(v(0, 22, 0), v(0, 1, 0), 7.4, 9, 7, BELLI);
      s.bone("clapper", "bell", v(0, 30, 0));
      s.limb(v(0, 30, 0), v(0, 15, 0), 1.8, FLESH);
      s.disc(v(0, 13, 0), v(0, 1, 0), 3, 4, 6, FLESH);
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10, c = Math.cos(a), q = Math.sin(a);
         s.bone("arm" + i, "bell", v(c * 11, 15, q * 11));
         s.bar(v(c * 11, 15.4, q * 11), v(c * 11.6, 6, q * 11.6), v(-q, 0, c), 3.2 - (i & 1), .6, FLESH);
         s.bone("tip" + i, "arm" + i, v(c * 11.6, 6, q * 11.6));
         s.bar(v(c * 11.6, 6.4, q * 11.6), v(c * 10.4, -3 - 5 * Sculpt.hash(i, 1, 7), q * 10.4), v(-q, 0, c), 1.8, .5, FLESH);
         s.box(c * 10.6 - .5, -2, q * 10.6 - .5, c * 10.6 + .5, -1, q * 10.6 + .5, BIOL);
      }
   }

   // ---------------------------------------------------------------- the Keelback

   private static void keelback(SculptProps s) {
      s.bone("body", "root", v(0, 11, 0));
      s.box(-13, 7, -10, 13, 13, 9, CRAB);
      s.box(-10, 5.6, -8, 10, 8, 8, GUM);
      s.box(-9, 9, 8, 9, 13.4, 12, CRAB);
      for (int side = -1; side <= 1; side += 2) {
         s.bone(side < 0 ? "eyeL" : "eyeR", "body", v(side * 4, 13, 11));
         s.limb(v(side * 4, 12.4, 11), v(side * 4.8, 17.4, 12.6), 1.2, CLAW);
         s.disc(v(side * 4.8, 18, 12.8), v(0, 1, 0), 1.3, 1.8, 5, BIOL);
         for (int i = 0; i < 3; i++) {
            String leg = "leg" + (side < 0 ? "L" : "R") + i;
            double z = 5 - i * 6;
            s.bone(leg, "body", v(side * 12, 10, z));
            s.limb(v(side * 11, 10, z), v(side * 20, 14 - i, z - 1), 3, CRAB);
            s.limb(v(side * 20, 14.6 - i, z - 1), v(side * 24, 5, z - 2), 2.4, CLAW);
            s.shard(v(side * 24, 5.6, z - 2), v(side * 25.4, 0, z - 2.4), 1.8, CLAW);
         }
      }
      // what it carries: a piece of a ship
      s.bone("wood", "body", v(0, 13, -8));
      for (int i = -4; i <= 4; i++) {
         double t = i / 4.5, up = 29.5 - 10 * t * t, z0 = -14 - 2 * Sculpt.hash(i, 1, 9), z1 = 11 + 4 * Sculpt.hash(i, 2, 9);
         s.bar(v(i * 3.9, up - 1.6, z0), v(i * 3.8, up + .4 * (i & 1), z1), v(1, -t * 1.5, 0), 4.2, 1.5, i % 3 == 0 ? Sculpt.SPRUCE : HULL);
      }
      for (int side = -1; side <= 1; side += 2) {
         for (int k = 0; k < 3; k++) {
            s.bar(v(side * (17 + k * .6), 20 - k * 4.1, -12 + k), v(side * (17 + k * .6), 20 - k * 4.1, 9 - k * 1.4 + 3 * Sculpt.hash(k, side, 11)), v(0, 1, 0), 4.2, 1.4, k == 1 ? Sculpt.OAK : HULL);
         }
         for (int k = 0; k < 4; k++) {
            s.bar(v(side * 1, 28.4, -11 + k * 6.6), v(side * 17.4, 17, -11 + k * 6.6), v(0, 0, 1), 1.7, 1.6, OAKD);
         }
      }
      s.bar(v(0, 31.6, -17), v(0, 30.6, 13), v(1, 0, 0), 3.2, 4, OAKD);
      s.shard(v(0, 30.8, 12), v(0, 27.4, 19), 3, OAKD);
      s.shard(v(.6, 31.4, -16), v(1, 33, -21), 2.6, OAKD);
      for (int k = 0; k < 4; k++) {
         s.disc(v(-9 + k * 6, 27.6 - Math.abs(-9 + k * 6) * .24, 3 - k * 3), v(.2, 1, 0), 1.6, 1, 5, k % 2 == 0 ? Sculpt.BONE : COPPERG);
      }
      s.bar(v(-6, 28, -6), v(-14, 13, -9), v(0, 0, 1), 3, .4, KELP);
      s.bar(v(8, 27, 2), v(17.8, 12, 3), v(0, 0, 1), 2.4, .4, KELP);
      // the gunport, its lid, and the barrel behind it
      s.box(-6, 15, 8.6, 6, 24, 10.4, HULL);
      s.box(-4, 16.4, 9.6, 4, 22.6, 11, Sculpt.BLACK);
      s.bone("gun", "wood", v(0, 19.4, 8));
      s.disc(v(0, 19.4, 10.6), v(0, 0, 1), 2.3, 3.4, 6, Sculpt.IRON);
      s.disc(v(0, 19.4, 12.4), v(0, 0, 1), 1.4, .3, 5, Sculpt.BLACK);
      s.bone("lid", "wood", v(0, 23, 11));
      s.box(-4.4, 16, 11.2, 4.4, 23, 12.6, Sculpt.OAK);
      s.disc(v(0, 18, 12.8), v(0, 0, 1), 1, .6, 5, Sculpt.OLDBRASS);
      s.bone("bubbles", "body", v(0, 26, 12));
      for (int i = 0; i < 4; i++) {
         s.box(-2 + i * .9, 22 + i * 4.5, 13, -1 + i * .9, 23 + i * 4.5, 14, FOAMS);
      }
      claw(s, 1, 1.0);
      claw(s, -1, .58);
   }

   private static void claw(SculptProps s, int side, double k) {
      String name = side < 0 ? "clawL" : "clawR";
      s.bone(name, "body", v(side * 11, 10, 9));
      double[] elbow = v(side * 18, 11, 15);
      s.limb(v(side * 10, 10, 8), elbow, 5 * k, CRAB);
      s.bone(name + "2", name, elbow);
      double x = side * 15;
      s.bar(v(side * 18, 11, 14), v(x, 11, 14 + 11 * k), v(1, 0, 0), 11 * k, 10 * k, CLAW);
      s.bar(v(x, 9.4, 13 + 10 * k), v(x - side * 1, 7.4, 13 + 23 * k), v(1, 0, 0), 7 * k, 4 * k, CLAW);
      s.shard(v(x - side, 7.6, 12 + 22 * k), v(x - side * 3, 9.6, 14 + 27 * k), 3.6 * k, Sculpt.BONE);
      for (int i = 0; i < 3; i++) {
         s.box(x - 1, 9.2, 13 + (12 + i * 3.4) * k, x + 1, 10.6, 13 + (13.6 + i * 3.4) * k, Sculpt.BONE);
      }
      s.bone(name + "3", name + "2", v(x, 13.4, 13 + 10 * k));
      s.bar(v(x, 14, 12 + 9 * k), v(x - side * 1, 15.4, 13 + 21 * k), v(1, 0, 0), 6 * k, 3.6 * k, CLAW);
      s.shard(v(x - side, 15.4, 12 + 20 * k), v(x - side * 2.4, 11.6, 14 + 26 * k), 3.2 * k, Sculpt.BONE);
   }

   // ---------------------------------------------------------------- the Figurehead

   private static void figurehead(SculptProps s) {
      // the carved wave she glides on
      s.bone("wave", "root", v(0, 0, 0));
      lathe(s, new double[][]{{11.5, 0}, {9.4, 4}, {6.8, 11}, {5.6, 19}}, 9, 2.4, OAKD);
      for (int i = 0; i < 7; i++) {
         double a = Math.PI * 2 * i / 7 + .4, c = Math.cos(a), q = Math.sin(a);
         double[] last = v(c * 8, 1.4, q * 8);
         for (int k = 1; k <= 4; k++) {
            double t = a + k * .3, r = 11 + 2 * Math.sin(k * 1.2) - k * .8;
            double[] next = v(Math.cos(t) * r, 1.4 + k * 2.4 - (k == 4 ? 3 : 0), Math.sin(t) * r);
            s.limb(last, next, 3 - k * .45, k == 4 ? GILTW : i % 2 == 0 ? Sculpt.OAK : OAKD);
            last = next;
         }
      }
      s.bone("hips", "wave", v(0, 19, 0));
      lathe(s, new double[][]{{5.8, 17}, {7.4, 24}, {7, 30}, {5, 37}}, 9, 1.8, OAKD);
      // the dress, carved as if blown back
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * (1.05 + .9 * i / 8), c = Math.cos(a), q = Math.sin(a);
         s.bar(v(c * 5.4, 36, q * 4.6), v(c * 11, 12 + 5 * Sculpt.hash(i, 2, 13), q * 15 - 2), v(-q, 0, c), 4.4, 1.2, i % 3 == 0 ? PAINTR : Sculpt.OAK);
      }
      s.bone("chest", "hips", v(0, 37, 0));
      lathe(s, new double[][]{{5, 36}, {6.4, 42}, {7.2, 48}, {5, 53}, {2.4, 55}}, 9, 1.8, Sculpt.OAK);
      s.bar(v(-6.4, 50, 3.4), v(4.6, 38, 5.6), v(0, 1, 0), 2.2, .8, GILTW);
      for (int i = 0; i < 5; i++) {
         s.disc(v(-3.6 + i * 1.8, 50 - Math.abs(i - 2) * -.5, 6.6 - Math.abs(i - 2) * .5), v(0, 0, 1), .8, .8, 4, GILTW);
      }
      s.limb(v(0, 53, 0), v(0, 59, .6), 3.4, Sculpt.OAK);
      s.bone("head", "chest", v(0, 58, .4));
      s.box(-3.4, 58, -3, 3.4, 67, 3.6, Sculpt.OAK);
      s.bar(v(0, 58.4, 3.2), v(0, 66.6, 3.8), v(1, 0, 0), 5.6, 1.4, Sculpt.OAK);
      // the paint is left on one side of the face
      s.box(.3, 58.6, 4.1, 3, 66.2, 4.7, PAINT);
      s.box(.9, 63, 4.6, 2.5, 63.9, 4.95, Sculpt.BLACK);
      s.box(1, 64.4, 4.6, 2.7, 64.9, 4.9, OAKD);
      s.box(-2.6, 63, 4.2, -1, 63.8, 4.6, OAKD);
      s.box(-.5, 60.6, 4.4, .5, 63.4, 5.5, Sculpt.OAK);
      s.box(.2, 59.5, 4.6, 1.8, 60.1, 4.95, PAINTR);
      s.box(-1.6, 59.5, 4.2, .2, 60, 4.7, OAKD);
      s.ring(v(0, 67.4, 0), v(0, 1, 0), 4, 1.2, 1.8, 9, GILTW, 0);
      for (int i = 0; i < 11; i++) {
         double a = Math.PI * (.98 + 1.04 * i / 10), c = Math.cos(a), q = Math.sin(a);
         double[] p0 = v(c * 3.4, 66.5, q * 3), p1 = v(c * 6, 60 + 2 * Math.sin(i), q * 7.6 - 1), p2 = v(c * 7.4 + 2 * Math.sin(i * 2), 52 + 3 * Math.cos(i), q * 11 - 5), p3 = v(c * 7 - 2, 49 + 4 * Sculpt.hash(i, 3, 13), q * 13 - 10);
         s.limb(p0, p1, 2.4, i % 3 == 0 ? OAKD : Sculpt.OAK);
         s.limb(p1, p2, 2.1, i % 3 == 0 ? OAKD : Sculpt.OAK);
         s.limb(p2, p3, 1.4, Sculpt.SPRUCE);
      }
      // no hands: her arms end in the scroll they were carved into
      for (int side = -1; side <= 1; side += 2) {
         String arm = side < 0 ? "armL" : "armR";
         s.bone(arm, "chest", v(side * 6.6, 50, 0));
         double[] el = side < 0 ? v(-10.6, 40.6, 2) : v(11, 40, -1), end = side < 0 ? v(-7, 35, 9.6) : v(9, 36.4, 8);
         s.disc(v(side * 6.6, 50, 0), v(1, .3, 0), 3.2, 3, 6, Sculpt.OAK);
         s.limb(v(side * 6.6, 49.6, 0), el, 3.4, Sculpt.OAK);
         s.bone(arm + "2", arm, el);
         s.limb(el, end, 3, Sculpt.OAK);
         s.ring(v(end[0], end[1], end[2] + 1), v(1, 0, 0), 2.6, 1.3, 2.4, 9, GILTW, 0);
         s.disc(v(end[0], end[1], end[2] + 1), v(1, 0, 0), 1, 2.8, 5, Sculpt.OAK);
      }
      s.bone("pole", "armR2", v(9.6, 36, 4));
      s.limb(v(9.6, 36, -22), v(9.6, 36, 38), 3.2, HULL);
      s.limb(v(9.6, 36, 36), v(9.6, 36.6, 62), 2.4, HULL);
      s.shard(v(9.6, 36.6, 60), v(9.6, 37, 76), 2.6, Sculpt.BONE);
      for (int i = 0; i < 5; i++) {
         s.ring(v(9.6, 36, -18 + i * 15), v(0, 0, 1), 2.4, .9, 1.6, 7, i % 2 == 0 ? COPPERG : ROPE, 0);
      }
      s.bar(v(9.6, 34.6, 30), v(10.4, 24, 26), v(0, 0, 1), 5, .3, SAIL);
      s.bar(v(9.6, 34.6, 40), v(9, 28, 38), v(0, 0, 1), 4, .3, SAIL);
   }

   // ---------------------------------------------------------------- the Mantle

   private static void mantle(SculptProps s) {
      s.bone("body", "root", v(0, 10, 0));
      for (int i = 0; i < 7; i++) {
         double z = 26 - i * 9, w = new double[]{9, 13, 15, 15, 13, 9, 5}[i], t = new double[]{3.4, 5, 6, 5.6, 4.6, 3.4, 2.6}[i];
         s.box(-w, 10 - t * .4, z - 9.2, w, 10 + t * .6, z, RAYT);
         s.box(-w + .8, 10 - t * .55, z - 8.8, w - .8, 10 - t * .3, z - .4, RAYB);
      }
      for (int side = -1; side <= 1; side += 2) {
         s.bone(side < 0 ? "hornL" : "hornR", "body", v(side * 7, 10, 25));
         s.bar(v(side * 7, 10, 24), v(side * 9.4, 8, 35), v(1, 0, 0), 3, 5, RAYT);
         s.bar(v(side * 9.4, 8, 34), v(side * 6, 6.4, 39), v(1, 0, 0), 2, 3.4, RAYB);
         s.disc(v(side * 10.6, 11.6, 21), v(1, .3, 0), 1.4, 1, 6, BIOL);
         String a = side < 0 ? "wingL" : "wingR";
         s.bone(a, "body", v(side * 13, 10, 0));
         wing(s, side, 13, 34, 4.4, 2.6);
         s.bone(a + "2", a, v(side * 34, 10, 0));
         wing(s, side, 34, 57, 2.6, .9);
      }
      s.bone("t0", "body", v(0, 10, -36));
      for (int i = 0; i < 6; i++) {
         double z = -36 - i * 15.4, w = 3.4 - i * .46;
         if (i > 0) {
            s.bone("t" + i, "t" + (i - 1), v(0, 10, z));
         }
         s.limb(v(0, 10, z + .6), v(0, 10, z - 15.8), w, RAYT);
         s.box(-.5, 10 + w * .5 - .2, z - 9, .5, 10 + w * .5 + .4, z - 7.6, BIOL);
      }
      s.shard(v(0, 10.4, -122), v(0, 14, -138), 2.6, Sculpt.BONE);
      s.shard(v(0, 10.2, -121), v(0, 7, -132), 1.6, Sculpt.BONE);
      // the town of lights in its pale underside: its streets go out one after another
      for (int i = 0; i < 8; i++) {
         s.bone("town" + i, "body", v(0, 6, 0));
         for (int k = 0; k < 8; k++) {
            double x = -12 + k * 3.4 + (i & 1), z = 19 - i * 6.4 - Math.abs(x) * .3;
            if (Sculpt.hash(i, k, 15) < .8) {
               s.box(x, 6.2 - .3 * Sculpt.hash(k, i, 15), z, x + .7, 7.4, z + .7 + 1.4 * Sculpt.hash(k, i, 16), BIOL);
            }
         }
      }
   }

   private static void wing(SculptProps s, int side, double from, double to, double t0, double t1) {
      int parts = 5;
      for (int i = 0; i < parts; i++) {
         double a = from + (to - from) * i / parts, b = from + (to - from) * (i + 1) / parts, u = (a - 13) / 44, w = (b - 13) / 44;
         double front = 17 - 20 * u * u - 6 * u, back = -32 + 20 * Math.sqrt(Math.max(0, u)) - 8 * u, front2 = 17 - 20 * w * w - 6 * w, back2 = -32 + 20 * Math.sqrt(w) - 8 * w, f = (front + front2) / 2, r = (back + back2) / 2, t = t0 + (t1 - t0) * i / parts;
         s.box(side > 0 ? a - .2 : -b, 10 - t * .3, r, side > 0 ? b : -a + .2, 10 + t * .6, f, RAYT);
         s.box(side > 0 ? a - .1 : -b + .3, 10 - t * .5, r + .8, side > 0 ? b - .3 : -a + .1, 10 - t * .2, f - .8, RAYB);
         s.bar(v(side * a, 10 + t * .3, front), v(side * b, 10 + t * .25, front2), v(0, 0, 1), 2, t * .8 + .5, RAYT);
         for (int k = 0; k < 3; k++) {
            if (Sculpt.hash(i + (int)from, k, 17 + side) > .3) {
               double x = side * (a + 2), z = f - 4 - k * (f - r) * .28;
               s.box(x, 10 - t * .5 - .3, z, x + .7, 10 - t * .3, z + 1.6, BIOL);
            }
         }
      }
   }

   // ---------------------------------------------------------------- Old Fathom

   /** Exactly the figure of the scene, cut into parts that move; drawn at twice this size. */
   private static void fathom(SculptProps s) {
      s.bone("body", "root", v(0, 28, 0));
      for (int side = -1; side <= 1; side += 2) {
         String n = side < 0 ? "L" : "R";
         s.bone("leg" + n, "body", v(side * 6, 28, 0));
         s.limb(v(side * 6, 28, 0), v(side * 8, 14, 2 * side), 9, Sculpt.LEATHER);
         s.bone("shin" + n, "leg" + n, v(side * 8, 14.5, 2 * side));
         s.limb(v(side * 8, 15, 2 * side), v(side * 8.6, 3, side), 8.4, Sculpt.LEATHER);
         s.box(side * 8.6 - 5.4, 0, side - 6, side * 8.6 + 5.4, 6, side + 9, COPPERG);
         s.box(side * 8.6 - 4.4, 5.8, side - 5, side * 8.6 + 4.4, 7.4, side + 4, Sculpt.OLDBRASS);
         s.box(side * 8.6 - 4.8, .6, side + 8.4, side * 8.6 + 4.8, 4.8, side + 10.4, Sculpt.OLDBRASS);
         s.ring(v(side * 8.2, 13, side * 2), v(0, 1, 0), 5, 1.4, 2, 8, COPPERG, 0);
      }
      s.bone("body", "root", null);
      s.box(-11, 26, -8, 11, 34, 8, Sculpt.LEATHER);
      s.box(-9, 26, 7.6, 9, 30, 9.6, COPPERG);
      for (int i = 0; i < 5; i++) {
         s.box(-10.4 + i * 4.4, 24, 8.2, -7.2 + i * 4.4, 28.4, 10.4, Sculpt.IRON);
      }
      s.bone("chest", "body", v(0, 33, 0));
      s.box(-13, 32, -9, 13, 52, 9, Sculpt.LEATHER);
      for (int i = 0; i < 4; i++) {
         s.bar(v(-13.4, 35 + i * 4.6, 9.4), v(13.4, 35 + i * 4.6, 9.4), v(0, 1, 0), .8, .8, i % 2 == 0 ? COPPERG : Sculpt.HOOD);
         s.bar(v(-13.4, 35 + i * 4.6, -9.4), v(13.4, 35 + i * 4.6, -9.4), v(0, 1, 0), .8, .8, i % 2 == 0 ? COPPERG : Sculpt.HOOD);
      }
      // the bottle of air on his back, that the hose fills
      s.disc(v(0, 42, -12), v(0, 1, 0), 5, 14, 7, COPPERG);
      s.disc(v(0, 50, -12), v(0, 1, 0), 3, 2, 6, Sculpt.BRASS);
      s.disc(v(0, 53, 0), v(0, 1, 0), 14, 5, 10, COPPERG);
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8 + .2;
         s.disc(v(Math.cos(a) * 11.4, 56, Math.sin(a) * 11.4), v(0, 1, 0), 1.4, 1.2, 4, Sculpt.BRASS);
      }
      s.bone("helm", "chest", v(0, 56, 0));
      lathe(s, new double[][]{{9.4, 55}, {11.4, 60}, {11.8, 66}, {10, 72}, {6, 76}, {.5, 77.6}}, 12, 1.6, COPPERG);
      s.disc(v(0, 66, 11), v(0, 0, 1), 7.4, 3, 10, Sculpt.BRASS);
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * i / 4 + .4;
         s.disc(v(Math.cos(a) * 6.5, 66 + Math.sin(a) * 6.5, 12.6), v(0, 0, 1), .7, .8, 4, Sculpt.GOLD);
      }
      for (int side = -1; side <= 1; side += 2) {
         s.disc(v(side * 11, 66, 1), v(1, 0, 0), 4.2, 3, 8, Sculpt.BRASS);
         s.disc(v(side * 12.6, 66, 1), v(1, 0, 0), 2.8, 1, 6, BIOL);
         s.limb(v(side * 11.6, 62.4, 1), v(side * 11.6, 69.6, 1), .8, Sculpt.OLDBRASS);
      }
      // nobody behind the glass: light, and water standing in it
      s.bone("window", "helm", v(0, 66, 12.6));
      s.disc(v(0, 66, 12.6), v(0, 0, 1), 5.6, 1, 10, LUREL);
      s.bone("water", "helm", v(0, 60.6, 13.2));
      s.box(-4.4, 60.8, 13.02, 4.4, 62.6, 13.3, WATERW);
      s.box(-5.3, 62.6, 13.02, 5.3, 66, 13.3, WATERW);
      s.bone("grille", "helm", v(-6, 66, 13));
      for (int i = -1; i <= 1; i++) {
         s.box(i * 3 - .4, 60.6, 13.3, i * 3 + .4, 71.4, 14.4, Sculpt.OLDBRASS);
      }
      s.box(-5.4, 65.6, 13.3, 5.4, 66.4, 14.4, Sculpt.OLDBRASS);
      s.ring(v(0, 66, 13.8), v(0, 0, 1), 5.7, .8, .9, 12, Sculpt.OLDBRASS, 0);
      // the rod, and the lamp it holds before the window
      double[][] p = {{0, 77, 0}, {0, 90, 3}, {1, 99, 12}, {2, 99, 24}, {2, 92, 31}};
      for (int i = 0; i < 4; i++) {
         s.bone("rod" + (i + 1), i == 0 ? "helm" : "rod" + i, p[i]);
         s.limb(p[i], p[i + 1], 1.9 - i * .3, CORALP);
         if (i < 3) {
            s.limb(Sculpt.mix(p[i], p[i + 1], .5), v(p[i + 1][0] + (i % 2 == 0 ? 3 : -3), p[i + 1][1] - 2, p[i + 1][2] - 3), .9, CORALP);
         }
      }
      s.bone("lamp", "rod4", v(2, 92, 31));
      lampAt(s, 2, 88, 31);
      s.bone("mane", "chest", v(0, 57, -4));
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * (1.05 + .9 * i / 8), g = 14 + 8 * Sculpt.hash(i, 1, 1);
         double[] b = v(Math.cos(a) * 11, 58, Math.sin(a) * 9), e = v(Math.cos(a) * 15, 58 + g, Math.sin(a) * 13);
         s.limb(b, e, 2.4, i % 2 == 0 ? CORALP : CORALO);
         s.limb(Sculpt.mix(b, e, .5), v(e[0] + (i % 2 == 0 ? 6 : -6), 56 + g, e[2]), 1.7, i % 2 == 0 ? CORALP : CORALO);
      }
      // a net for a cloak, in four
      for (int n = 0; n < 4; n++) {
         s.bone("net" + n, "chest", v(Math.cos(Math.PI * (1.1 + .267 * n)) * 13, 54, Math.sin(Math.PI * (1.1 + .267 * n)) * 9));
      }
      for (int i = 0; i < 12; i++) {
         s.bone("net" + i / 3, "chest", null);
         double a = Math.PI * (1.02 + .96 * i / 11), low = 6 + 7 * Sculpt.hash(i, 5, 5);
         double[] t = v(Math.cos(a) * 13, 54, Math.sin(a) * 9), b = v(Math.cos(a) * 23, low, Math.sin(a) * 25);
         s.limb(t, b, .9, KELP);
         s.disc(b, v(0, 1, 0), 1.2, 1.6, 4, Sculpt.IRON);
         if (i < 11) {
            double c = Math.PI * (1.02 + .96 * (i + 1) / 11);
            double[] t2 = v(Math.cos(c) * 13, 54, Math.sin(c) * 9), b2 = v(Math.cos(c) * 23, 9, Math.sin(c) * 25);
            for (int k = 1; k < 7; k++) {
               s.limb(Sculpt.mix(t, b, k / 7.0), Sculpt.mix(t2, b2, (k + (i & 1) * .5) / 7.0), .7, KELP);
            }
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         String n = side < 0 ? "L" : "R";
         double[] el = v(side * 22, 40, 3), wr = side > 0 ? v(25, 39, 17) : v(-24, 25, 11);
         s.bone("arm" + n, "chest", v(side * 15, 49, 0));
         s.disc(v(side * 15.6, 50, 0), v(side, .5, 0), 6.4, 4, 8, COPPERG);
         s.limb(v(side * 15, 49, 0), el, 7.4, Sculpt.LEATHER);
         s.bone("fore" + n, "arm" + n, el);
         s.limb(el, wr, 7, Sculpt.LEATHER);
         s.limb(Sculpt.mix(el, wr, .7), Sculpt.mix(el, wr, .95), 8.6, COPPERG);
         s.limb(wr, v(wr[0], wr[1] - 3, wr[2] + 4), 6, COPPERG);
         for (int k = 0; k < 3; k++) {
            s.limb(v(wr[0] - 2.2 + k * 2.2, wr[1] - 2, wr[2] + 5), v(wr[0] - 2 + k * 2, wr[1] - 5.6, wr[2] + (side > 0 ? 3.4 : 6)), 1.9, COPPERG);
         }
      }
      s.bone("spear", "foreR", v(25.2, 37, 19));
      s.limb(v(25, 2, 12), v(25.6, 96, 26), 2, Sculpt.IRON);
      s.shard(v(25.6, 96, 26), v(26, 116, 29), 3.8, Sculpt.STEEL);
      for (int side = -1; side <= 1; side += 2) {
         s.shard(v(25.7, 106, 27.5), v(25.7 + side * 6, 95, 27), 2.4, Sculpt.STEEL);
      }
      for (int i = 0; i < 4; i++) {
         s.ring(Sculpt.mix(v(25, 2, 12), v(25.6, 96, 26), .2 + i * .22), v(0, 1, .15), 1.7, .7, 2.2, 7, i == 1 ? KELP : Sculpt.OLDBRASS, 0);
      }
      // in the last phase the lamp hangs on the spear's end
      s.bone("lamp2", "spear", v(25.7, 94, 30));
      s.limb(v(25.6, 95, 26), v(25.7, 94.6, 31), .9, Sculpt.OLDBRASS);
      s.disc(v(25.7, 89, 31), v(0, 1, 0), 3.6, 6, 6, LUREL);
      s.disc(v(25.7, 92.6, 31), v(0, 1, 0), 4.2, 1.2, 6, COPPERG);
      s.disc(v(25.7, 85.6, 31), v(0, 1, 0), 3.8, 1, 6, COPPERG);
      // from the spear to his left hand
      s.bone("sling", "chest", v(0, 40, 14));
      s.tube(v(25, 60, 20), v(-24, 24, 15), 12, 1, KELP);
      // from his hand to the Shot: each piece is a block long, stood in its place by the art
      for (int i = 0; i < 20; i++) {
         s.bone("hose" + i, "root", v(0, 0, 0));
         s.box(-.55, -.55, 0, .55, .55, 8.4, i % 5 == 0 ? COPPERG : KELP);
      }
      s.bone("air", "helm", v(0, 77, -4));
      for (int i = 0; i < 6; i++) {
         double x = -4 + 8 * Sculpt.hash(i, 1, 19), y = 80 + i * 5;
         s.box(x, y, -5, x + 1.6, y + 1.6, -3.4, FOAMS);
      }
   }

   private static void lampAt(SculptProps s, double x, double y, double z) {
      s.disc(v(x, y, z), v(0, 1, 0), 3.6, 6, 6, LUREL);
      s.disc(v(x, y + 3.6, z), v(0, 1, 0), 4.2, 1.2, 6, COPPERG);
      s.disc(v(x, y - 3.4, z), v(0, 1, 0), 3.8, 1, 6, COPPERG);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * i / 3;
         s.limb(v(x + Math.cos(a) * 3.8, y - 3, z + Math.sin(a) * 3.8), v(x + Math.cos(a) * 3.8, y + 3.2, z + Math.sin(a) * 3.8), .5, Sculpt.OLDBRASS);
      }
   }
}
