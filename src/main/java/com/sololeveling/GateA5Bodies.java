package com.sololeveling;

import static com.sololeveling.GateA5Shapes.BRZ;
import static com.sololeveling.GateA5Shapes.BRZD;
import static com.sololeveling.GateA5Shapes.COP;
import static com.sololeveling.GateA5Shapes.COPD;
import static com.sololeveling.GateA5Shapes.EYE;
import static com.sololeveling.GateA5Shapes.LAMP;
import static com.sololeveling.GateA5Shapes.MAW;
import static com.sololeveling.GateA5Shapes.MOSS;
import static com.sololeveling.GateA5Shapes.PAPER;
import static com.sololeveling.GateA5Shapes.RED;
import static com.sololeveling.GateA5Shapes.ROPE;
import static com.sololeveling.GateA5Shapes.ST;
import static com.sololeveling.GateA5Shapes.STD;
import static com.sololeveling.GateA5Shapes.STL;
import static com.sololeveling.GateA5Shapes.TOOTH;
import static com.sololeveling.GateA5Shapes.WOOL;
import static com.sololeveling.GateA5Shapes.WOOLB;
import static com.sololeveling.GateA5Shapes.drum;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/** Who still keeps the Serpent Stair. Sixteenths of a block, feet at 0, faces to the south. */
final class GateA5Bodies {
   private static final Mat STRAW = mat(Sculpt.CLOTH, .02, 0, 0xb59a58, 0xa38a4c, 0xc6aa66), STRAWD = mat(Sculpt.CLOTH, 0, 0, 0x7c6838, 0x6d5b30, 0x8b7542), ROBE = mat(Sculpt.CLOTH, 0, .05, 0x3e4c52, 0x364349, 0x48575e), ROBED = mat(Sculpt.CLOTH, 0, .05, 0x262f34, 0x20282c, 0x2e383e),
      SKIN = mat(Sculpt.CLOTH, 0, .1, 0x6b6257, 0x5f574d, 0x786e62), WOOD = mat(Sculpt.PLANK, 0, .1, 0x6a4a2c, 0x5d4026, 0x775433), PALE = mat(Sculpt.STAINED, .12, .3, 0xd8d2bc, 0xc8c2aa, 0xe6e0cc), PALED = mat(Sculpt.CLOTH, .05, .2, 0xa49c84, 0x958d76, 0xb2aa92), CLAY = mat(Sculpt.ROCK, 0, .1, 0xb0745a, 0xa06850, 0xc08468);

   private GateA5Bodies() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "broom" -> broom(s);
         case "toller" -> toller(s);
         case "scaleling" -> scaleling(s);
         case "porter" -> porter(s);
         case "castskin" -> castskin(s);
         case "ormoro" -> ormoro(s);
         default -> {
         }
      }
   }

   private static String side(int d) {
      return d < 0 ? "R" : "L";
   }

   /**
    * One of the keepers: legs with shins, a robe whose skirt is its own bone, a dark face with two jade eyes, arms with fore-arms. Where the
    * hands are: 5 to each side, 14 high, 6 before.
    */
   private static void keeper(SculptProps s, double wide, Mat robe, Mat under) {
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "root", v(d * 2.2 * wide, 12, 0));
         s.limb(v(d * 2.2 * wide, 12.4, 0), v(d * 2.3 * wide, 6.4, .3), 3.2, under);
         s.bone("shin" + side(d), "leg" + side(d), v(d * 2.3 * wide, 6.6, .3));
         s.limb(v(d * 2.3 * wide, 6.8, .3), v(d * 2.4 * wide, 1, 0), 2.6, SKIN);
         s.limb(v(d * 2.35 * wide, 5.4, .2), v(d * 2.4 * wide, 2.2, .1), 3.1, PAPER);
         s.box(d * 2.4 * wide - 1.5, 0, -1.9, d * 2.4 * wide + 1.5, 1, 3, ROPE);
      }
      s.bone("body", "root", v(0, 11.6, 0));
      s.box(-3.4 * wide, 11.6, -2.3, 3.4 * wide, 22.6, 2.3, robe);
      s.bar(v(-2.6 * wide, 23, 2.4), v(1.6 * wide, 13, 2.8), v(1, .3, 0), 3, .6, under);
      s.bar(v(2.6 * wide, 23, 2.6), v(-1.6 * wide, 13, 3), v(1, -.3, 0), 3, .6, robe);
      s.box(-3.8 * wide, 13, -2.8, 3.8 * wide, 14.8, 3.1, RED);
      s.bone("skirt", "body", v(0, 13, 0));
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * (i + .5) / 12, c = Math.cos(a), si = Math.sin(a);
         s.bar(v(c * 3.4 * wide, 13.8, si * 2.4), v(c * 5.4 * wide, 5 - 1.6 * hash(i, 1, 2), si * 4.4), v(-si, 0, c), 3 * wide, .7, i % 3 == 1 ? under : robe);
      }
      s.bone("head", "body", v(0, 23, 0));
      s.box(-2.3, 23, -2.3, 2.3, 28.6, 2, ROBED);
      s.box(-1.8, 23.8, 1.6, 1.8, 28, 2.4, MAW);
      s.bone("eyes", "head", v(0, 26.4, 2.4));
      s.box(-1.4, 26, 2.2, -.5, 26.6, 2.7, EYE);
      s.box(.5, 26, 2.2, 1.4, 26.6, 2.7, EYE);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("arm" + side(d), "body", v(d * 4.2 * wide, 21.6, 0));
         s.limb(v(d * 4 * wide, 22.2, 0), v(d * 5.6 * wide, 16.6, .8), 3.2, robe);
         s.bone("fore" + side(d), "arm" + side(d), v(d * 5.6 * wide, 16.8, .8));
         s.limb(v(d * 5.7 * wide, 17.2, .4), v(d * 5.1 * wide, 14.4, 5), 3.6, robe);
         s.bar(v(d * 5.6 * wide, 15.6, 1.6), v(d * 5.4 * wide, 11.4, 3.6), v(0, 0, 1), 3.4, .6, under);
         s.box(d * 5 * wide - 1.1, 13.4, 4.8, d * 5 * wide + 1.1, 15.4, 7, SKIN);
      }
   }

   /** A wide straw hat, and a cape of straw in three layers: bones hat, cape0 to cape2. */
   private static void straw(SculptProps s, double wide) {
      s.bone("hat", "head", v(0, 28, 0));
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12, c = Math.cos(a), si = Math.sin(a);
         s.bar(v(c * .4, 32.6, si * .4), v(c * 7.8, 27.4 + .5 * (i % 2), si * 7.8), v(-si, 0, c), 4.2, .5, i % 2 == 0 ? STRAW : STRAWD);
      }
      s.shard(v(0, 32, 0), v(0, 34.6, 0), 1.3, STRAWD);
      s.ring(v(0, 29.4, 0), v(0, 1, 0), 5.2, .5, .5, 14, RED, 0);
      for (int k = 0; k < 3; k++) {
         s.bone("cape" + k, "body", v(0, 23 - k * 3, 0));
         for (int i = 0; i < 13; i++) {
            double a = Math.PI * (1.02 + .96 * (i / 12.0)) , c = Math.cos(a), si = Math.sin(a);
            s.bar(v(c * (3 + k * .7) * wide, 23.4 - k * 3, si * (2 + k * .6)), v(c * (6 + k * .8) * wide, 16.6 - k * 3.4 - 1.6 * hash(i, k, 6), si * (4.6 + k * .8)), v(-si, 0, c), 2.1, .5, (i + k) % 2 == 0 ? STRAW : STRAWD);
         }
      }
   }

   /** Bone broom in the right fore-arm: a pole of six feet and a head of twigs. */
   private static void broom(SculptProps s) {
      keeper(s, 1, ROBE, ROBED);
      straw(s, 1);
      s.bone("broom", "foreR", v(-5, 14.4, 6));
      s.limb(v(-5, 36, 5), v(-5, 6, 6.6), 1.1, WOOD);
      s.ring(v(-5, 7, 6.5), v(0, 1, 0), 1.3, .6, 1.4, 8, RED, 0);
      for (int i = 0; i < 16; i++) {
         double a = i * 2.4, r = .5 + 1.1 * Math.sqrt(i / 16.0);
         s.bar(v(-5 + Math.cos(a) * r * .5, 7, 6.5 + Math.sin(a) * r * .5), v(-5 + Math.cos(a) * r * 2.4, -.4 + hash(i, 1, 8), 6.8 + Math.sin(a) * r * 2), v(1, 0, 0), .8, .6, i % 2 == 0 ? STRAWD : STRAW);
      }
      s.shard(v(-5, 35.6, 5), v(-5, 38.8, 4.8), 1.6, BRZ);
   }

   /** Bone bell before him on a yoke over his shoulders; clapper inside. */
   private static void toller(SculptProps s) {
      keeper(s, 1.35, ROBED, ROBE);
      s.bone("hat", "head", v(0, 28, 0));
      s.box(-3, 24, -3.4, 3, 30, 1.4, ROBE);
      s.box(-3, 28.4, -2, 3, 30.4, 2.8, ROBE);
      s.shard(v(0, 29.6, -1.6), v(0, 28.4, -7), 3.6, ROBE);
      s.ring(v(0, 30.6, .3), v(0, 1, 0), 2.6, .5, .9, 10, BRZ, 0);
      s.bone("yoke", "body", v(0, 22.6, 0));
      s.limb(v(0, 24, -6), v(0, 25.4, 11.6), 1.9, WOOD);
      s.limb(v(-6, 23.4, 0), v(6, 23.4, 0), 2, WOOD);
      s.box(-2.6, 18, -8.6, 2.6, 24, -4.4, STD);
      s.ring(v(0, 21, -6.5), v(0, 1, 0), 3.4, .6, 1, 10, ROPE, 0);
      s.bone("bell", "yoke", v(0, 25, 10.6));
      s.ring(v(0, 23.6, 10.6), v(0, 0, 1), 1.1, .5, .6, 8, BRZD, 0);
      GateC1Shapes.tube(s, v(0, 3.4, 10.6), v(0, 1, 0), new double[][] {{0, 6.6}, {2, 5.9}, {8, 5.2}, {15.4, 4.5}, {18, 2.8}, {19.4, 1.2}}, 14, 1, BRZD, COPD, COP, COPD, BRZ);
      for (double y : new double[] {6, 10.4, 17.6}) {
         s.ring(v(0, y, 10.6), v(0, 1, 0), 6 - (y - 5) * .1, .5, .7, 16, BRZ, 0);
      }
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9;
         s.disc(v(Math.cos(a) * 5, 19.4, 10.6 + Math.sin(a) * 5), v(Math.cos(a), 0, Math.sin(a)), .7, .9, 5, BRZ);
      }
      s.disc(v(0, 13.8, 16.2), v(0, 0, 1), 2, .8, 8, BRZ);
      s.disc(v(0, 13.8, 16.6), v(0, 0, 1), 1, .8, 6, BRZD);
      s.bone("clapper", "bell", v(0, 20, 10.6));
      s.limb(v(0, 20, 10.6), v(0, 4, 10.6), .9, BRZD);
      s.disc(v(0, 3.4, 10.6), v(0, 1, 0), 1.6, 2, 6, BRZ);
   }

   /** A great scale on four short legs. Bones body, plate0 to plate3, head, jaw, legFL to legBR, tail0 to tail2. */
   private static void scaleling(SculptProps s) {
      for (int f = -1; f <= 1; f += 2) {
         for (int d = -1; d <= 1; d += 2) {
            String n = "leg" + (f > 0 ? "F" : "B") + side(d);
            s.bone(n, "root", v(d * 4.4, 7, f * 5));
            s.limb(v(d * 4, 7.4, f * 5), v(d * 7.4, 5.4, f * 6), 2.6, ST);
            s.limb(v(d * 7.2, 5.8, f * 6), v(d * 7.8, .8, f * 6.8), 2.1, STD);
            for (int k = -1; k <= 1; k++) {
               s.shard(v(d * 7.8 + k, .9, f * 6.8 + .6), v(d * 8 + k * 1.6, .2, f * 6.8 + 3), .9, TOOTH);
            }
         }
      }
      s.bone("body", "root", v(0, 7, 0));
      drum(s, v(0, 7.4, -7.6), v(0, 7.6, 7), 8.6, v(0, -1, 0), ST, STL);
      for (int i = 0; i < 4; i++) {
         double z = 5.4 - i * 4.2, w = 6 + 1.6 * Math.sin((i + .7) / 4 * Math.PI);
         s.bone("plate" + i, "body", v(0, 11, z));
         for (int d = -1; d <= 1; d += 2) {
            s.bar(v(0, 13.4, z + 1.6), v(d * w, 7.6, z - 1.4), v(0, 0, 1), 6.2, .9, i % 2 == 0 ? COP : COPD);
            s.bar(v(d * .4, 13.9, z + 1.4), v(d * w * .8, 9.6, z - 1), v(0, 0, 1), 1, .8, BRZD);
         }
         s.shard(v(0, 13, z + 1), v(0, 18 - Math.abs(i - 1), z - 3.6), 2.2, i % 2 == 0 ? COPD : COP);
      }
      s.bone("head", "body", v(0, 8.4, 7));
      s.bar(v(0, 9, 6), v(0, 8.8, 12.4), v(1, 0, 0), 6, 4.6, ST);
      s.bar(v(0, 8.8, 11.8), v(0, 8.2, 16.4), v(1, 0, 0), 4.4, 3.2, STD);
      s.bar(v(0, 11.6, 7), v(0, 10.4, 14), v(1, 0, 0), 3.4, 1, COP);
      for (int d = -1; d <= 1; d += 2) {
         s.shard(v(d * 2.6, 11, 8), v(d * 5, 14.6, 3.4), 1.5, COPD);
         s.shard(v(d * 1.6, 7.4, 15.6), v(d * 1.6, 4.8, 16), .9, TOOTH);
      }
      s.bone("eyes", "head", v(0, 10, 11));
      s.box(-3.3, 9.4, 10.4, -2.6, 10.6, 11.8, EYE);
      s.box(2.6, 9.4, 10.4, 3.3, 10.6, 11.8, EYE);
      s.bone("jaw", "head", v(0, 7, 8.6));
      s.bar(v(0, 6.4, 8), v(0, 6.2, 15.4), v(1, 0, 0), 4, 1.3, STL);
      for (int i = 0; i < 3; i++) {
         s.bone("tail" + i, i == 0 ? "body" : "tail" + (i - 1), v(0, 7 - i, -7 - i * 5));
         drum(s, v(0, 7 - i, -6.4 - i * 5), v(0, 6 - i, -12.4 - i * 5), 5.4 - i * 1.5, v(0, -1, 0), i % 2 == 0 ? STD : ST, null);
         s.shard(v(0, 9 - i * 1.6, -9 - i * 5), v(0, 12 - i * 2, -12.6 - i * 5), 1.4, COP);
      }
   }

   /** Twice a man, bent under a tower of other people's gifts. Bones pack0 to pack3, staff. Carved at 1.72. */
   private static void porter(SculptProps s) {
      s.at(0, 0, 0, 0, 1.62);
      keeper(s, 1.45, mat(Sculpt.CLOTH, 0, .05, 0x7a4632, 0x6c3d2b, 0x885039), ROBED);
      s.bone("hat", "head", v(0, 28, 0));
      s.box(-2.8, 27.2, -2.8, 2.8, 29.2, 2.6, WOOLB);
      s.bar(v(2.4, 28.4, -2.8), v(4, 22, -4.6), v(1, 0, 0), 1.6, .4, WOOLB);
      for (int i = 0; i < 9; i++) {
         // a beard of rope
         s.limb(v(-1.7 + i * .42, 24.4, 2.2), v(-2 + i * .5, 17.6 - 1.5 * hash(i, 2, 3), 3.6), .7, i % 2 == 0 ? PAPER : ROPE);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(d * 3.2, 23.4, 2.4), v(d * 3.4, 14, 3), 1.3, ROPE);
      }
      s.bone("pack0", "body", v(0, 17, -4));
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(d * 4.6, 10, -4), v(d * 5, 42, -5), 1.1, WOOD);
         s.limb(v(d * 4.8, 11, -4), v(d * 4.8, 11, -11), 1, WOOD);
      }
      for (double y : new double[] {12, 22, 32, 41}) {
         s.limb(v(-5, y, -4.4), v(5, y, -4.4), .9, WOOD);
      }
      s.box(-6, 11.6, -13, 6, 20, -5, WOOD);
      s.box(-6.3, 14.6, -13.4, 6.3, 15.8, -4.7, BRZD);
      s.box(-1.2, 14, -13.9, 1.2, 16.6, -13, BRZ);
      s.bone("pack1", "pack0", v(0, 20, -8));
      for (int i = 0; i < 3; i++) {
         GateC1Shapes.tube(s, v(-3.8 + i * 3.8, 20, -8.6 + (i % 2)), v(0, 1, 0), new double[][] {{0, 1.1}, {1.6, 2}, {3.8, 1.8}, {5, .9}, {5.8, 1.2}}, 8, .5, i == 1 ? COP : CLAY, CLAY);
      }
      s.limb(v(-6.4, 22, -11.6), v(6.4, 22.6, -11.6), 2.6, WOOL);
      s.bone("pack2", "pack1", v(0, 27, -8));
      s.box(-5, 27, -12, 5, 32, -5, PAPER);
      s.box(-5.2, 28.8, -12.2, 5.2, 29.8, -4.8, RED);
      s.box(-.7, 26.8, -12.3, .7, 32.2, -4.7, RED);
      s.limb(v(-6.8, 33.4, -8.4), v(6.8, 33.4, -8.4), 3.2, WOOLB);
      s.limb(v(-6.2, 36, -9), v(6.2, 36, -8), 2.8, STRAWD);
      s.bone("pack3", "pack2", v(0, 37, -8));
      GateC1Shapes.tube(s, v(-2.4, 37.2, -8), v(0, 1, 0), new double[][] {{0, 1.4}, {2, 2.6}, {4.4, 2.2}, {6, 1.2}}, 8, .5, COPD, COP);
      s.box(1, 37, -10, 4.8, 40.4, -6.4, WOOD);
      s.shard(v(3, 40, -8), v(3, 44, -8), 1.8, BRZ);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("light" + side(d), "pack3", v(d * 6.4, 41, -4));
         s.limb(v(d * 4.8, 41, -4.6), v(d * 7, 41.4, -3), .7, WOOD);
         s.limb(v(d * 6.8, 41.2, -3.2), v(d * 6.8, 38.8, -3.2), .3, ROPE);
         s.box(d * 6.8 - 1.2, 35.6, -4.4, d * 6.8 + 1.2, 38.6, -2, LAMP);
         s.box(d * 6.8 - 1.4, 38.4, -4.6, d * 6.8 + 1.4, 39, -1.8, RED);
         s.box(d * 6.8 - 1.4, 35.2, -4.6, d * 6.8 + 1.4, 35.8, -1.8, RED);
      }
      s.bone("staff", "foreR", v(-7.3, 14.4, 6));
      s.limb(v(-7.3, 0, 6), v(-7.3, 33, 6), 1.3, WOOD);
      s.ring(v(-7.3, 35, 6), v(0, 0, 1), 2.2, .7, .8, 12, BRZ, 0);
      s.shard(v(-7.3, 36.6, 6), v(-7.3, 40.4, 6), 1.4, BRZ);
      for (int k = -1; k <= 1; k++) {
         s.ring(v(-7.3 + k * 1.8, 33.2 - Math.abs(k), 6), v(1, 0, .4), .9, .3, .3, 8, BRZD, 0);
      }
      s.shard(v(-7.3, 3, 6), v(-7.3, -.4, 6), 1.9, STD);
   }

   /** Its cast skin, reared up: hoops and torn strips with nobody inside. Bones c0 to c5, head, jaw, strip0 to strip9, t0 to t3 behind. */
   private static void castskin(SculptProps s) {
      double[][] p = {v(0, 3, -9), v(0, 9, -13), v(0, 18, -13), v(0, 27, -9), v(0, 36, -4), v(0, 43, 0), v(0, 47, 4)};
      for (int i = 0; i < 6; i++) {
         s.bone("c" + i, i == 0 ? "root" : "c" + (i - 1), p[i]);
         hoops(s, p[i], p[i + 1], 6.2 - i * .42, i);
      }
      for (int i = 0; i < 10; i++) {
         int c = i / 2 + 1;
         double a = i * 2.2, r = 6;
         double[] q = v(p[c][0] + Math.cos(a) * r, p[c][1], p[c][2] + Math.sin(a) * r * .8);
         s.bone("strip" + i, "c" + c, q);
         s.bar(q, v(q[0] * 1.3, q[1] - 8 - 5 * hash(i, 1, 9), q[2] + Math.sin(a) * 2), v(-Math.sin(a), 0, Math.cos(a)), 2.4, .3, i % 2 == 0 ? PALE : PALED);
      }
      s.bone("head", "c5", v(0, 47, 4));
      // a face like a glove turned inside out: brow, cheeks, snout, and holes where eyes looked through
      s.bar(v(0, 53.4, 0), v(0, 51.6, 15), v(1, 0, 0), 7, 1, PALE);
      s.bar(v(0, 51.6, 14), v(0, 48.4, 20.4), v(1, 0, 0), 5.4, 1, PALED);
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 4.6, 51.4, -.6), v(d * 4.2, 50.6, 7), v(0, 1, .1), 3.6, .7, PALED);
         s.bar(v(d * 4.8, 46.8, .4), v(d * 3.6, 46.6, 17), v(0, 1, 0), 2.6, .8, PALE);
         s.bar(v(d * 4.4, 50.4, 11.4), v(d * 3.2, 49.4, 17.6), v(0, 1, 0), 3.4, .7, PALE);
         s.shard(v(d * 3.4, 46, 12), v(d * 3.2, 42.6, 12.6), 1, TOOTH);
         s.shard(v(d * 2.6, 46.4, 16.6), v(d * 2.4, 42, 17.4), 1.2, TOOTH);
         s.shard(v(d * 4, 53, 1), v(d * 9.4, 58.6, -8), 2.2, PALED);
         s.shard(v(d * 4.6, 50, 0), v(d * 11, 51, -7), 2, PALE);
      }
      s.bone("eyes", "head", v(0, 49.4, 5));
      s.disc(v(0, 49.2, 4), v(0, 0, 1), 1.3, 2.4, 6, EYE);
      s.bone("jaw", "head", v(0, 45.6, 2));
      s.bar(v(0, 44.8, 1), v(0, 43.8, 16.4), v(1, 0, 0), 5.6, .8, PALED);
      for (int i = 0; i < 4; i++) {
         double z = -9 - i * 7;
         double[] a = v(Math.sin(i * .9) * 5, 3.6 - i * .5, z + 1), b = v(Math.sin((i + 1) * .9) * 5, 3.1 - i * .5, z - 7);
         s.bone("t" + i, i == 0 ? "root" : "t" + (i - 1), a);
         hoops(s, a, b, 5.2 - i * 1.1, i + 7);
      }
   }

   private static void hoops(SculptProps s, double[] a, double[] b, double r, int seed) {
      double[] d = Sculpt.norm(Sculpt.sub(b, a));
      for (int k = 0; k < 3; k++) {
         double[] c = mix(a, b, (k + .4) / 3);
         s.ring(c, d, r * (k % 2 == 0 ? 1 : .94), k % 2 == 0 ? .6 : .4, k % 2 == 0 ? 1.5 : 3.1, 12, k % 2 == 0 ? PALE : PALED, seed % 3 == k ? .32 : .14);
      }
      for (int k = 0; k < 4; k++) {
         // seams along it hold the hoops together
         double t = seed + k * 1.57, x = Math.cos(t) * r * .96;
         double[] u = Sculpt.norm(Sculpt.cross(d, v(1, 0, 0)));
         double q = Math.sin(t) * r * .96;
         s.bar(v(a[0] + x, a[1] + u[1] * q, a[2] + u[2] * q), v(b[0] + x, b[1] + u[1] * q, b[2] + u[2] * q), v(-Math.sin(t), Math.cos(t), 0), 1.1, .4, PALED);
      }
   }

   /**
    * Seven blocks of stone and bronze, reared up out of its own coil. Bones coil, end0 to end2 (its tail's end), b0 to b4, head with
    * jaw, eyes, mane0 to mane8, beardL and R.
    */
   private static void ormoro(SculptProps s) {
      s.bone("coil", "root", v(0, 0, 0));
      double[] last = null;
      int n = 26;
      for (int i = 0; i <= n; i++) {
         double a = -Math.PI * .5 - i * .315, r = 17 + 4.6 * i / n;
         double[] p = v(Math.cos(a) * r, 8 - 1.6 * i / n + (i < 8 ? (8 - i) * 1.5 : 0), Math.sin(a) * r * .92);
         if (last != null) {
            double w = 15.5 - 5.5 * i / n;
            double[] q = Sculpt.sub(p, last), e = v(p[0] + q[0] * .3, p[1] + q[1] * .3, p[2] + q[2] * .3);
            drum(s, last, e, w * (i % 2 == 0 ? 1 : .95), v(0, -1, 0), i % 2 == 0 ? ST : STD, null);
            double[] out = Sculpt.norm(v(p[0], 0, p[2]));
            s.shard(v(last[0] + out[0] * w * .2, last[1] + w * .4, last[2] + out[2] * w * .2), v(last[0] + out[0] * w * .75 - q[0] * .8, last[1] + w * .95, last[2] + out[2] * w * .75 - q[2] * .8), 3.4, i % 2 == 0 ? COP : COPD);
         }
         last = p;
      }
      for (int i = 0; i < 3; i++) {
         double[] a = v(last[0] - i * 9, 6 - i * 1.3, last[2] - 2 - i * 7), b = v(last[0] - (i + 1) * 9, 4.7 - i * 1.3, last[2] - 2 - (i + 1) * 7);
         s.bone("end" + i, i == 0 ? "coil" : "end" + (i - 1), a);
         drum(s, a, b, 9.6 - i * 2.6, v(0, -1, 0), i % 2 == 0 ? STD : ST, null);
         s.shard(v(a[0], a[1] + 3, a[2]), v(a[0] + 4, a[1] + 9 - i, a[2] + 4), 2.6, COP);
      }
      double[][] p = {v(0, 12, -16), v(0, 28, -23), v(0, 45, -22), v(0, 62, -15), v(0, 77, -6), v(0, 86, 2)};
      for (int i = 0; i < 5; i++) {
         s.bone("b" + i, i == 0 ? "root" : "b" + (i - 1), p[i]);
         double w = 16.5 - i * .9;
         for (int k = 0; k < 3; k++) {
            double[] a = mix(p[i], p[i + 1], k / 3.0), b = mix(p[i], p[i + 1], (k + 1.3) / 3);
            drum(s, a, b, (w + (i > 2 ? 2 : 0)) * (k % 2 == 0 ? 1 : .95), v(0, .2, 1), k % 2 == 0 ? ST : STD, STL);
            s.shard(v(0, a[1], a[2] - w * .42), v(0, a[1] - 3, a[2] - w * .42 - 8 - (k + i) % 3), 4.2, (k + i) % 2 == 0 ? COP : COPD);
         }
         if (i > 0 && i < 4) {
            // small bronze arms' worth of plates down each side, like a collar undone
            for (int d = -1; d <= 1; d += 2) {
               s.bar(v(d * w * .44, p[i][1] + 4, p[i][2]), v(d * (w * .44 + 6), p[i][1] - 6, p[i][2] - 4), v(0, 0, 1), 8, 1.4, COPD);
            }
         }
      }
      for (int i = 0; i < 9; i++) {
         // moss down its back, each tuft on the part of the neck it grows on
         double y = 30 + i * 5;
         int k = y < 45 ? 1 : y < 62 ? 2 : 3;
         double[] at = mix(p[k], p[k + 1], (y - p[k][1]) / (p[k + 1][1] - p[k][1]));
         s.bone("b" + k, "", null);
         s.disc(v((hash(i, 1, 4) - .5) * 11, y, at[2] - 6.6), v(0, .3, -1), 2.6, 1.8, 6, MOSS);
      }
      s.bone("head", "b4", v(0, 86, 0));
      s.bar(v(0, 90, -8), v(0, 90, 12), v(1, 0, 0), 20, 13, ST);
      s.bar(v(0, 97, -6), v(0, 95.6, 11), v(1, 0, 0), 14, 3.4, STD);
      s.bar(v(0, 89, 11), v(0, 87.4, 27), v(1, 0, 0), 15, 10, ST);
      s.bar(v(0, 94, 10), v(0, 91.4, 26), v(1, 0, 0), 6, 2.4, COP);
      s.bar(v(0, 87, 26), v(0, 86, 31), v(1, 0, 0), 11, 7, STD);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("head", "", null);
         s.bar(v(d * 8.6, 95.4, 2), v(d * 6.6, 93.4, 14), v(d * .4, 1, 0), 4.4, 4, STD);
         s.disc(v(d * 9, 91, 8), Sculpt.norm(v(d, .1, .5)), 3, 2, 8, MAW);
         s.disc(v(d * 2.8, 90.4, 30.4), Sculpt.norm(v(d * .4, .5, 1)), 1.3, 1.6, 6, MAW);
         for (int i = 0; i < 6; i++) {
            s.shard(v(d * (7.4 - i * .4), 84, 11 + i * 3), v(d * (7.2 - i * .4), 80.6 - (i % 3 == 0 ? 3 : 0), 11.6 + i * 3), 1.8, TOOTH);
         }
         s.bone("beard" + side(d), "head", v(d * 5, 86, 28));
         s.tube(v(d * 5, 86, 28), v(d * 15, 74, 26), -4, 1.1, COPD);
         s.tube(v(d * 15, 74, 26), v(d * 18, 62, 20), 2, .8, COPD);
      }
      s.bone("eyes", "head", v(0, 91, 8));
      for (int d = -1; d <= 1; d += 2) {
         s.disc(v(d * 9.8, 91, 8.5), Sculpt.norm(v(d, .1, .5)), 1.9, 1.6, 7, EYE);
      }
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * (i / 8.0), c = Math.cos(a), si = Math.sin(a);
         s.bone("mane" + i, "head", v(c * 8, 89 + si * 6, -6));
         s.bar(v(c * 8, 89 + si * 6, -5), v(c * (22 + 4 * (i % 2)), 90 + si * (21 + 4 * (i % 2)), -17), v(-si, c, 0), 6.2, .9, i % 2 == 0 ? COP : COPD);
         s.limb(v(c * 8, 89 + si * 6, -4), v(c * (25 + 4 * (i % 2)), 90 + si * (24 + 4 * (i % 2)), -20), 1.2, BRZD);
      }
      s.bone("jaw", "head", v(0, 84, 2));
      s.bar(v(0, 82.6, 0), v(0, 82, 18), v(1, 0, 0), 15, 3.6, STL);
      s.bar(v(0, 82, 17), v(0, 82.4, 29), v(1, 0, 0), 11, 3, STL);
      s.bar(v(0, 84.8, 4), v(0, 84.4, 25), v(1, 0, 0), 7, .8, RED);
      for (int i = 0; i < 4; i++) {
         for (int d = -1; d <= 1; d += 2) {
            s.shard(v(d * 5.4, 83.6, 14 + i * 4), v(d * 5.2, 87, 14.4 + i * 4), 1.3, TOOTH);
         }
      }
      for (int i = 0; i < 7; i++) {
         s.limb(v(-5 + i * 1.7, 81, 8 + 2 * (i % 3)), v(-5.4 + i * 1.8, 72 - 4 * hash(i, 3, 3), 6 + 2 * (i % 3)), 1.4, MOSS);
      }
   }
}
