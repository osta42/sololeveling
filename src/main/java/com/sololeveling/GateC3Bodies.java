package com.sololeveling;

import static com.sololeveling.GateC3Shapes.BLUE;
import static com.sololeveling.GateC3Shapes.BLUED;
import static com.sololeveling.GateC3Shapes.CLAY;
import static com.sololeveling.GateC3Shapes.DARK;
import static com.sololeveling.GateC3Shapes.FLAME;
import static com.sololeveling.GateC3Shapes.GILT;
import static com.sololeveling.GateC3Shapes.IRON;
import static com.sololeveling.GateC3Shapes.OIL;
import static com.sololeveling.GateC3Shapes.PALE;
import static com.sololeveling.GateC3Shapes.RED;
import static com.sololeveling.GateC3Shapes.REDD;
import static com.sololeveling.GateC3Shapes.ROPE;
import static com.sololeveling.GateC3Shapes.STEEL;
import static com.sololeveling.GateC3Shapes.WOOD;
import static com.sololeveling.GateC3Shapes.WOODD;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/** The garrison of the Siege of Nowhere, both halves. Sixteenths of a block, feet at 0, faces to the south. */
final class GateC3Bodies {
   private static final Mat MAIL = mat(Sculpt.CLOTH, 0, .5, 0x5a5f69, 0x4f545d, 0x666b76), LEATHER = mat(Sculpt.CLOTH, 0, .15, 0x4b3626, 0x402d20, 0x573f2d), SKIN = mat(Sculpt.CLOTH, 0, .1, 0x8d9096, 0x80838a, 0x9a9da3), VOID = mat(Sculpt.CLOTH, 0, 0, 0x0c0e14, 0x0a0c11),
      EYE = mat(Sculpt.GLOW, 2.4, 0, 0xbfe4ff);

   private GateC3Bodies() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "ladderman" -> ladderman(s);
         case "pavisier" -> pavisier(s);
         case "pitchman" -> pitchman(s);
         case "castellan" -> castellan(s);
         default -> {
         }
      }
   }

   private static String side(int d) {
      return d < 0 ? "R" : "L";
   }

   /**
    * One of the garrison: legs with shins, body with a blue coat whose skirt still shows under the red rag, head in a kettle hat,
    * arms with fore-arms. {@code wide} widens the trunk.
    */
   private static void soldier(SculptProps s, double wide, int hat) {
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "root", v(d * 2.2, 13, 0));
         s.limb(v(d * 2.2, 13.4, 0), v(d * 2.4, 6.6, .4), 3.5, BLUED);
         s.bone("shin" + side(d), "leg" + side(d), v(d * 2.4, 6.8, .4));
         s.limb(v(d * 2.4, 7.2, .4), v(d * 2.5, 1, 0), 3, LEATHER);
         s.box(d * 2.4 - 1.5, 5.6, -.8, d * 2.4 + 1.5, 7.6, 2.2, STEEL);
         s.box(d * 2.5 - 1.6, 0, -1.8, d * 2.5 + 1.6, 1.8, 3.4, LEATHER);
      }
      s.bone("body", "root", v(0, 12.6, 0));
      s.box(-3.6 * wide, 12.4, -2.3, 3.6 * wide, 23.6, 2.3, MAIL);
      // the blue coat, split in front
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * (i + .5) / 10, c = Math.cos(a), si = Math.sin(a);
         s.bar(v(c * 3.5 * wide, 14, si * 2.4), v(c * 5 * wide, 8.2 - 1.2 * hash(i, 1, 2), si * 3.9), v(-si, 0, c), 3.2, .7, i % 4 == 3 ? BLUED : BLUE);
      }
      // the red rag over it, tied on askew
      s.bar(v(.3, 23.8, 2.7), v(-.4, 11.8, 3.1), v(1, 0, 0), 5.2 * wide, .5, RED);
      s.bar(v(-1.6 * wide, 12.2, 3.2), v(-1.9 * wide, 9.2, 3.8), v(1, 0, 0), 2.1, .4, REDD);
      s.bar(v(1.2 * wide, 12.2, 3.2), v(1.0 * wide, 10.4, 3.6), v(1, 0, 0), 2.3, .4, RED);
      s.bar(v(0, 23.8, -2.7), v(.4, 12.6, -3), v(1, 0, 0), 5.4 * wide, .5, REDD);
      s.box(-3.9 * wide, 14.2, -2.8, 3.9 * wide, 15.6, 2.9, LEATHER);
      s.box(-1, 14, 2.8, 1, 15.8, 3.5, IRON);
      s.bone("head", "body", v(0, 24, 0));
      s.box(-2.4, 24.2, -2.4, 2.4, 29.6, 2.2, MAIL);
      s.box(-1.7, 25, 1.8, 1.7, 28.4, 2.6, VOID);
      s.box(-1.2, 24.6, 2.2, 1.2, 25.6, 2.9, SKIN);
      s.box(-.3, 25.6, 2.4, .3, 28.6, 3.1, SKIN);
      s.bone("eyes", "head", v(0, 27.4, 2.6));
      s.box(-1.3, 27.1, 2.5, -.6, 27.6, 2.8, EYE);
      s.box(.6, 27.1, 2.5, 1.3, 27.6, 2.8, EYE);
      s.bone("hat", "head", v(0, 28.8, 0));
      if (hat == 0) {
         // a kettle hat with a dent
         s.disc(v(0, 28.9, 0), v(.05, 1, .04), 4.4, .6, 8, STEEL);
         s.box(-2.7, 29, -2.7, 2.7, 30.8, 2.7, STEEL);
         s.box(-1.8, 30.6, -1.9, 1.7, 31.8, 1.8, IRON);
         s.box(-.3, 29, -2.8, .3, 32.2, 2.8, IRON);
      } else if (hat == 1) {
         s.box(-2.8, 28, -2.8, 2.8, 31, 2.6, IRON);
         s.box(-2, 30.8, -2, 2, 32.2, 2, STEEL);
         s.bar(v(0, 28.6, 2.8), v(0, 25.4, 3.6), v(1, 0, 0), 4.4, .5, STEEL);
         s.box(-1.7, 27.1, 3.1, 1.7, 27.6, 3.6, VOID);
      } else {
         // a hood, wet with pitch
         s.box(-2.9, 25, -3.2, 2.9, 30.8, 1.2, WOODD);
         s.box(-2.9, 29.4, -2, 2.9, 31.2, 2.8, WOODD);
         s.shard(v(0, 30, -1), v(0, 29.6, -6), 3.4, WOODD);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.bone("arm" + side(d), "body", v(d * 4.4 * wide, 22.6, 0));
         s.limb(v(d * 4.4 * wide, 23, 0), v(d * 5.6 * wide, 17, .6), 2.9, BLUE);
         s.disc(v(d * 4.9 * wide, 23, 0), v(d, .5, 0), 2.3, 1, 6, STEEL);
         s.bone("fore" + side(d), "arm" + side(d), v(d * 5.6 * wide, 17.2, .6));
         s.limb(v(d * 5.6 * wide, 17.4, .6), v(d * 5 * wide, 14.6, 5.6), 2.5, MAIL);
         s.box(d * 5 * wide - 1.2, 13.6, 5, d * 5 * wide + 1.2, 15.8, 7.4, LEATHER);
      }
   }

   /** Bone ladder: he holds it upright before him, five blocks of it. */
   private static void ladderman(SculptProps s) {
      soldier(s, 1, 0);
      s.bone("ladder", "body", v(0, 14, 7.4));
      GateC3Shapes.ladder(s, v(0, 3, 7.4), v(0, 84, 7.4), v(1, 0, 0), 5, 1.5, 7, WOOD, WOODD);
      for (int d = -1; d <= 1; d += 2) {
         // iron hooks for a wall's edge
         s.limb(v(d * 4.3, 82, 7.4), v(d * 4.3, 87, 8.6), 1.1, IRON);
         s.limb(v(d * 4.3, 87, 8.6), v(d * 4.3, 85.6, 12), 1, IRON);
         s.shard(v(d * 4.3, 85.8, 11.6), v(d * 4.3, 81.6, 12.6), 1.1, STEEL);
         s.shard(v(d * 5, 5, 7.4), v(d * 5, 0, 7.4), 1.5, IRON);
      }
      s.bar(v(-3, 60, 8.4), v(-3, 50, 9.4), v(1, 0, 0), 2.2, .4, RED);
   }

   /** Bones shield (stands before him, on his left arm), bow with string and bolt in his right. */
   private static void pavisier(SculptProps s) {
      soldier(s, 1.12, 1);
      s.bone("shield", "root", v(2, 14, 10));
      for (int i = 0; i < 7; i++) {
         double x = -6.6 + i * 2.85, bend = -Math.pow((i - 3) / 3.0, 2) * 2.2, top = 27.6 + (i == 3 ? 1.6 : 0) - Math.abs(i - 3) * .5;
         s.box(x - 1.45, 1.2, 10 + bend - .7, x + 1.45, top, 10 + bend + .7, i % 2 == 0 ? WOOD : WOODD);
         s.box(x - 1.45, 5, 10 + bend + .7, x + 1.45, 24, 10 + bend + 1, i == 3 ? PALE : BLUE);
         for (double y : new double[] {2.4, 13.6, 25}) {
            s.box(x - 1.5, y, 10 + bend + .8, x + 1.5, y + 1.3, 10 + bend + 1.5, IRON);
         }
      }
      // red paint over the blue, not quite enough of it
      s.bar(v(-5, 22, 11.6), v(8, 8, 11.9), v(.7, .7, 0), 3.4, .3, RED);
      s.bar(v(8.4, 22.6, 11.5), v(-4.4, 7.4, 11.7), v(-.7, .7, 0), 3.0, .3, REDD);
      s.disc(v(1.95, 14.6, 12), v(0, 0, 1), 2.4, 1.2, 7, STEEL);
      s.limb(v(5.6, 15, 6.6), v(3.6, 15, 9.4), 1.3, LEATHER);
      s.shard(v(-2, 2, 10), v(-2, -.4, 10), 1.6, IRON);
      s.shard(v(6, 2, 10), v(6, -.4, 10), 1.6, IRON);
      s.bone("bow", "foreR", v(-5.6, 15, 6.6));
      s.limb(v(-5.6, 15.4, 1), v(-5.6, 15.4, 14.6), 1.5, WOOD);
      s.box(-6.1, 15.8, 4, -5.1, 16.6, 13.8, IRON);
      s.box(-6, 12.8, 4.4, -5.2, 15, 5.4, IRON);
      s.ring(v(-5.6, 15.6, 15.4), v(1, 0, 0), 1.2, .4, .5, 8, IRON, 0);
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(-5.6, 15.9, 13.4), v(-5.6 + d * 5, 15.9, 12.6), 1.1, STEEL);
         s.limb(v(-5.6 + d * 5, 15.9, 12.6), v(-5.6 + d * 7.6, 15.9, 10.4), .8, STEEL);
      }
      s.bone("string", "bow", v(-5.6, 16.4, 10.4));
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(-5.6 + d * 7.6, 16, 10.4), v(-5.6, 16.6, 6), .3, ROPE);
      }
      s.bone("bolt", "bow", v(-5.6, 17, 10));
      s.limb(v(-5.6, 17, 6), v(-5.6, 17, 15), .5, WOODD);
      s.shard(v(-5.6, 17, 14.4), v(-5.6, 17, 17.4), 1, STEEL);
      s.bone("quiver", "body", v(-3, 16, -3));
      s.limb(v(-2, 12, -4), v(-4.6, 21, -4.4), 2.4, LEATHER);
      for (int i = 0; i < 4; i++) {
         s.limb(v(-4.4 - i * .4, 20, -4.8 + i * .4), v(-5.2 - i * .4, 23.6, -4.8 + i * .4), .4, PALE);
      }
   }

   /** Bones keg on his back with wick; jar in his right hand with its rag alight. */
   private static void pitchman(SculptProps s) {
      soldier(s, 1.15, 2);
      s.bone("keg", "body", v(0, 18, -4));
      GateC1Shapes.tube(s, v(0, 11.6, -7.6), v(0, 1, 0), new double[][] {{0, 4}, {2, 4.7}, {6.5, 5.1}, {11, 4.7}, {13, 4}}, 12, 1, WOODD, WOOD, WOOD, WOODD);
      s.disc(v(0, 12, -7.6), v(0, 1, 0), 3.9, .8, 7, WOODD);
      s.disc(v(0, 24.2, -7.6), v(0, 1, 0), 3.9, .8, 7, WOODD);
      for (double y : new double[] {13.6, 18.2, 22.6}) {
         s.ring(v(0, y, -7.6), v(0, 1, 0), y == 18.2 ? 5.6 : 5.2, .5, 1.1, 14, IRON, 0);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(d * 2.6, 23.8, 2.6), v(d * 2.8, 22.4, -4), 1, LEATHER);
      }
      for (int i = 0; i < 5; i++) {
         double a = i * 1.4;
         s.bar(v(Math.sin(a) * 4.9, 24, -7.6 + Math.cos(a) * 4.9), v(Math.sin(a) * 5.4, 20 - 5 * hash(i, 1, 3), -7.6 + Math.cos(a) * 5.4), v(Math.cos(a), 0, -Math.sin(a)), 1.2, .5, DARK);
      }
      s.limb(v(0, 24.4, -7.6), v(.6, 27.4, -7.2), .5, ROPE);
      s.bone("wick", "keg", v(.6, 27.4, -7.2));
      s.shard(v(.6, 27, -7.2), v(.6, 31, -7.2), 1.5, FLAME);
      s.bone("glow", "keg", v(0, 18, -7.6));
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6 + .3;
         s.box(Math.sin(a) * 4.9 - .3, 13.8, -7.6 + Math.cos(a) * 4.9 - .3, Math.sin(a) * 4.9 + .3, 22.6, -7.6 + Math.cos(a) * 4.9 + .3, OIL);
      }
      s.bone("jar", "foreR", v(-5.7, 15, 7));
      GateC1Shapes.tube(s, v(-5.7, 13.6, 8), v(0, 1, 0), new double[][] {{0, 1.2}, {1.6, 2.1}, {3.2, 1.9}, {4.2, .9}, {5, 1.1}}, 8, .5, CLAY);
      s.shard(v(-5.7, 18.4, 8), v(-5.7, 21.6, 8), 1.1, FLAME);
   }

   /**
    * Five blocks of plate with nobody much inside. Bones hips, skirt, legL/R with shinL/R, chest, head with eyes and crown, cape0 to
    * cape6 with tails, armL with foreL and shield (half a gate), armR with foreR and lance, whose cloth is rag0 to rag4; horn at his belt.
    */
   private static void castellan(SculptProps s) {
      for (int d = -1; d <= 1; d += 2) {
         String n = side(d);
         s.bone("leg" + n, "root", v(d * 5, 33, 0));
         s.limb(v(d * 5, 34, 0), v(d * 5.8, 17, 1.2), 7.6, IRON);
         s.bar(v(d * 5.4, 32, 4.2), v(d * 5.9, 19, 5), v(1, 0, 0), 6.4, 1.4, STEEL);
         s.bone("shin" + n, "leg" + n, v(d * 5.8, 17, 1.2));
         s.limb(v(d * 5.8, 17.6, 1.2), v(d * 6, 2.6, 0), 6.4, IRON);
         s.bar(v(d * 5.8, 16, 4.6), v(d * 6, 3, 3.8), v(1, 0, 0), 5.4, 1.4, STEEL);
         s.disc(v(d * 5.8, 17.4, 5.2), v(0, .2, 1), 3.4, 2, 6, GILT);
         s.box(d * 6 - 3.4, 0, -4, d * 6 + 3.4, 3.4, 6.4, DARK);
         s.shard(v(d * 6, 1.6, 5), v(d * 6, 1, 10.6), 4.4, STEEL);
      }
      s.bone("hips", "root", v(0, 34, 0));
      s.box(-7.6, 31, -5, 7.6, 37, 5, IRON);
      s.bone("skirt", "hips", v(0, 36, 0));
      for (int i = 0; i < 14; i++) {
         double a = Math.PI * 2 * (i + .5) / 14, c = Math.cos(a), si = Math.sin(a);
         boolean front = si > .82;
         if (!front) {
            s.bar(v(c * 7.4, 37, si * 5.6), v(c * 11, 18 - 3 * hash(i, 1, 5), si * 9.4), v(-si, 0, c), 4.8, 1, i % 3 == 0 ? BLUED : BLUE);
         }
         s.bar(v(c * 7.8, 37, si * 6), v(c * 10, 29.6, si * 8.2), v(-si, 0, c), 4.4, 1.3, i % 2 == 0 ? STEEL : IRON);
      }
      s.bar(v(0, 36, 6.2), v(0, 15, 8), v(1, 0, 0), 5.6, .8, BLUE);
      s.bar(v(0, 31, 7.4), v(0, 21, 8.2), v(1, 0, 0), 1.4, .8, PALE);
      s.bone("horn", "hips", v(8, 34, 3));
      double[] p = v(8.6, 35.6, -1);
      for (int i = 0; i < 6; i++) {
         double a = i * .42;
         double[] q = v(9.4 + .3 * i, 35.6 - 4 * Math.sin(a) - .3 * i, -1 + 2.0 * (i + 1));
         s.limb(p, q, 1 + i * .5, i == 0 || i == 4 ? GILT : PALE);
         p = q;
      }
      s.bone("chest", "hips", v(0, 37, 0));
      s.box(-8, 37, -5.6, 8, 44, 5.4, IRON);
      s.box(-9.6, 43, -6.6, 9.6, 57, 6.2, STEEL);
      s.bar(v(0, 57.4, 6), v(0, 42, 9), v(1, 0, 0), 8, 2, STEEL);
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 6.4, 57, 6), v(d * 5.2, 43, 7.6), v(1, 0, 0), 6, 1.6, IRON);
         s.bar(v(d * 1.2, 57.6, 7.8), v(d * 1.2, 41, 10), v(1, 0, 0), .8, .6, GILT);
      }
      s.box(-9, 41.6, -6.4, 9, 43.4, 6.6, GILT);
      // red paint across the blue-steel breast: half of the order
      s.bar(v(-8.4, 55, 7.6), v(8.6, 45, 9), v(.4, .9, 0), 2.6, .7, RED);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12, c = Math.cos(a), si = Math.sin(a);
         s.bar(v(c * 4.4, 56, si * 4), v(c * 5.6, 61, si * 5.2), v(-si, 0, c), 3, 1, i % 2 == 0 ? STEEL : IRON);
      }
      s.bone("head", "chest", v(0, 59, 0));
      s.box(-4.4, 59, -4.6, 4.4, 70, 4.2, STEEL);
      s.box(-3.6, 69.6, -3.8, 3.6, 72, 3.4, IRON);
      s.bar(v(0, 71, 4.4), v(0, 58.4, 6.2), v(1, 0, 0), 5.6, 1.4, STEEL);
      s.box(-4.6, 64.4, 4.4, 4.6, 66, 6.0, VOID);
      s.box(-.6, 60, 5.6, .6, 71.6, 6.8, GILT);
      for (int i = 0; i < 3; i++) {
         for (int d = -1; d <= 1; d += 2) {
            s.box(d * 2.2 - .9, 60 + i * 1.3, 5.6, d * 2.2 + .9, 60.6 + i * 1.3, 6.6, VOID);
         }
      }
      s.bone("eyes", "head", v(0, 65.2, 5));
      s.box(-3.4, 64.8, 5.0, -1.2, 65.7, 6.1, EYE);
      s.box(1.2, 64.8, 5.0, 3.4, 65.7, 6.1, EYE);
      // a crown of merlons: he wears the wall
      s.bone("crown", "head", v(0, 71, 0));
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10, c = Math.cos(a), si = Math.sin(a);
         s.bar(v(c * 5, 69.6, si * 5), v(c * 5.4, i % 2 == 0 ? 76 : 72.4, si * 5.4), v(-si, 0, c), 3.2, 1.2, i % 2 == 0 ? GILT : IRON);
      }
      for (int i = 0; i < 7; i++) {
         double x = -8.4 + i * 2.8;
         s.bone("cape" + i, "chest", v(x, 56, -7));
         s.bar(v(x, 56.6, -7), v(x * 1.15, 34, -10.4 - (i & 1)), v(1, 0, 0), 3.3, .8, i % 2 == 0 ? BLUE : BLUED);
         s.bone("tail" + i, "cape" + i, v(x * 1.15, 34.4, -10.4 - (i & 1)));
         s.bar(v(x * 1.15, 34.6, -10.4 - (i & 1)), v(x * 1.35, 9 + 7 * hash(i, 1, 8), -14 - (i & 1)), v(1, 0, 0), 3.7, .8, i == 1 || i == 4 ? REDD : i % 2 == 0 ? BLUE : BLUED);
      }
      for (int d = -1; d <= 1; d += 2) {
         String n = side(d);
         s.bone("arm" + n, "chest", v(d * 11, 54, 0));
         for (int k = 0; k < 3; k++) {
            s.bar(v(d * (8 + k * .8), 59.4 - k * 2.6, 0), v(d * (14.6 + k * .4), 56 - k * 3.4, 0), v(0, 0, 1), 11 - k * 1.4, 1.8, k == 0 ? STEEL : k == 1 ? GILT : IRON);
         }
         s.limb(v(d * 11, 54, 0), v(d * 14, 42, 1), 6, IRON);
         s.bone("fore" + n, "arm" + n, v(d * 14, 42, 1));
         s.disc(v(d * 14.4, 42, 0), v(d, 0, -.3), 3.2, 2, 6, GILT);
         s.limb(v(d * 14, 42, 1), v(d * 13, 38, 12), 5.6, STEEL);
         s.box(d * 13 - 2.6, 35.4, 11, d * 13 + 2.6, 40.6, 16, DARK);
      }
      // half a gate, hinges and all
      s.bone("shield", "foreL", v(13, 38, 14));
      for (int i = 0; i < 6; i++) {
         double x = 4.6 + i * 3.5, top = 62 + 3.4 * Math.sin((i + .5) / 6 * 1.7) * 2;
         s.box(x - 1.7, 10 + 1.5 * hash(i, 3, 3), 17 - .1 * (i & 1), x + 1.7, top, 19.4 - .3 * (i & 1), i % 2 == 0 ? WOOD : WOODD);
      }
      for (double y : new double[] {16, 36, 56}) {
         s.box(2.6, y, 19, 24.4, y + 3, 20.6, IRON);
         for (int i = 0; i < 5; i++) {
            s.box(4.4 + i * 4.4, y + .8, 20.4, 5.8 + i * 4.4, y + 2.2, 21.5, STEEL);
         }
         s.limb(v(25, y - .8, 19), v(25, y + 3.8, 19), 2.4, DARK);
      }
      s.ring(v(8, 45, 21), v(0, 0, 1), 2.6, .8, .8, 10, GILT, 0);
      s.limb(v(13, 38, 15), v(13, 38, 17.4), 3, LEATHER);
      s.bone("lance", "foreR", v(-13, 38, 13.6));
      s.limb(v(-13, 2, 13.6), v(-13, 104, 13.6), 2.2, WOODD);
      s.limb(v(-13, 30, 13.6), v(-13, 46, 13.6), 2.8, LEATHER);
      s.shard(v(-13, 6, 13.6), v(-13, -.4, 13.6), 2.8, IRON);
      GateC1Shapes.tube(s, v(-13, 100, 13.6), v(0, 1, 0), new double[][] {{0, 1.4}, {2, 2.6}, {4, 1.4}}, 8, .8, GILT);
      s.shard(v(-13, 103, 13.6), v(-13, 122, 13.6), 4.6, STEEL);
      s.limb(v(-13, 97, 13.6), v(-13, 97, -.6), 1.2, GILT);
      for (int i = 0; i < 5; i++) {
         double z = 11 - i * 2.6;
         s.bone("rag" + i, "lance", v(-13, 97, z));
         double len = 27 - 5 * (i & 1) - 6 * hash(i, 2, 2);
         s.box(-13.3, 97 - len, z - 1.4, -12.7, 97, z + 1.4, i < 3 ? BLUE : RED);
         if (i == 1) {
            s.box(-13.6, 80, z - 1, -12.4, 91, z + 1, PALE);
         }
      }
   }
}
