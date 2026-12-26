package com.sololeveling;

import static com.sololeveling.GateC4Bodies.crack;
import static com.sololeveling.GateC4Bodies.lump;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;
import java.util.List;

/** What is carved on the steppe and is nobody: the storm with the herd in it, the herd on a road, its prints, bells, wagons, rods. The bodies are in {@link GateC4Bodies}. */
final class GateC4Shapes {
   static final Mat PRINT = mat(Sculpt.GLOW, 2.4, 0, 0xb45cff, 0xa24cf4), PRINTW = mat(Sculpt.GLOW, 3, 0, 0xf2e4ff), GOLD = mat(Sculpt.GLOW, 2.2, 0, 0xffc860, 0xf4b84c), GOLDW = mat(Sculpt.GLOW, 2.8, 0, 0xfff0c8), RAG = mat(Sculpt.CLOTH, .03, 0, 0x3f6f9c, 0x35608a, 0x4b7dab), RAGR = mat(Sculpt.CLOTH, .03, 0, 0xa8402e, 0x943624, 0xba4e3a), RAGW = mat(Sculpt.CLOTH, .03, 0, 0xd8ccb0, 0xc8bca0),
      WOOD = mat(Sculpt.PLANK, 0, .1, 0x7a5c3a, 0x6c5032, 0x886842), WOODD = mat(Sculpt.PLANK, 0, .1, 0x4e3a28, 0x443222, 0x5a4430), TARP = mat(Sculpt.CLOTH, 0, .05, 0xcabfa4, 0xbab096, 0xd8ceb4), DUSTY = mat(Sculpt.CLOTH, .04, 0, 0x9a8058, 0x8c734e, 0xa88e64), LAMP = mat(Sculpt.GLOW, 3.4, 0, 0xffc060);
   /** Beasts in one lot of the herd, in the ring about the steppe; steps in a row of prints, and how long the row is. */
   static final int LOT = 7, RING = 26, STEPS = 54;
   static final double ROW = 113;
   /** Where the ring runs. */
   static final double OUT = 61;
   /** The first of the herd stands here. */
   static final double NORTH = -136;

   private GateC4Shapes() {
   }

   static final List<String> NAMES = List.of("hall", "herd", "prints", "prints_gold", "bell", "lead", "wagon", "rod", "bolt", "calf", "heeler", "rodbearer", "thunderhead", "drover", "rider");

   static void carve(String name, SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      switch (name) {
         case "hall" -> hall(s);
         case "herd" -> herd(s);
         case "prints" -> prints(s, PRINT, PRINTW);
         case "prints_gold" -> prints(s, GOLD, GOLDW);
         case "bell" -> bell(s);
         case "lead" -> lead(s);
         case "wagon" -> wagon(s, false);
         case "rod" -> rod(s);
         case "bolt" -> bolt(s);
         default -> GateC4Bodies.carve(name, s);
      }
   }

   // ---------------------------------------------------------------- the storm

   private static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      double mid = GateC4Place.MID;
      // two walls of cloud that drift against each other
      for (int layer = 0; layer < 2; layer++) {
         s.bone("wall" + layer, "root", v(0, 0, mid));
         int n = layer == 0 ? 74 : 62;
         for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * (i + .4 * hash(i, layer, 31)) / n, r = layer == 0 ? 59 : 66.5, h = hash(i, layer, 32), high = layer == 0 ? 1.6 + 2.4 * h : 4 + 4.4 * h;
            // a heap of small ones: dark at the foot, pale at the crown
            for (int k = 0; k < 5; k++) {
               double t = k / 4.0, q = a + (hash(i, k, 40 + layer) - .5) * .11, w = r + (hash(k, i, 42 + layer) - .5) * 4;
               lump(s, Math.sin(q) * w, -1.4 + t * high, mid + Math.cos(q) * w, (layer == 0 ? 2.1 : 2.9) * (1 - .42 * t) + .5 * h, i * 7 + layer + k * 131, k == 0 ? GateC4Bodies.CLOUDD : t + .5 * h > .95 ? GateC4Bodies.CLOUDL : GateC4Bodies.CLOUD);
            }
         }
      }
      // what runs between them
      s.bone("ring", "root", v(0, 0, mid));
      for (int i = 0; i < RING; i++) {
         double a = Math.PI * 2 * i / RING + .1 * hash(i, 1, 33);
         far(s, i, Math.sin(a) * OUT, 2 + 1.4 * hash(i, 2, 33), mid + Math.cos(a) * OUT, Math.toDegrees(a) + 90, 2.1 + .7 * hash(i, 3, 33));
      }
      GateC4Bodies.leader(s, 6, 3, NORTH);
   }

   /** One of them from afar: an outline, horns, and the rain it drags. */
   private static void far(SculptProps s, int i, double x, double y, double z, double turn, double size) {
      s.at(x, y, z, turn, size);
      s.bone("r" + i, "ring", v(0, 20, 0));
      lump(s, 0, 37, 9, 9.4, i, GateC4Bodies.CLOUD);
      lump(s, 2, 44, 4, 6.4, i + 60, GateC4Bodies.CLOUDL);
      lump(s, -2, 33, -4, 8.4, i + 50, GateC4Bodies.CLOUD);
      lump(s, 0, 31, -16, 7.4, i + 90, GateC4Bodies.CLOUDD);
      lump(s, 0, 26, 2, 6.8, i + 120, GateC4Bodies.LITUP);
      s.limb(v(0, 36, 14), v(0, 26, 29), 9, GateC4Bodies.CLOUD);
      s.limb(v(0, 28, 26), v(0, 18, 35), 7, GateC4Bodies.CLOUDD);
      lump(s, 0, 28, -25, 4.4, i + 150, GateC4Bodies.CLOUD);
      lump(s, 0, 24, -32, 2.8, i + 180, GateC4Bodies.CLOUDL);
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(d * 4, 33, 26), v(d * 14, 42, 25), 2.6, GateC4Bodies.VEIN);
         s.limb(v(d * 14, 42, 25), v(d * 12, 54, 34), 1.8, GateC4Bodies.SPARK);
         s.limb(v(d * 6, 26, 12), v(d * 6.6, 12, 11), 5, GateC4Bodies.CLOUDD);
         s.limb(v(d * 6.6, 13, 11), v(d * 7, 1, 17), 3.2, GateC4Bodies.CLOUDD);
         s.limb(v(d * 6, 26, -16), v(d * 6.6, 12, -20), 5, GateC4Bodies.CLOUDD);
         s.limb(v(d * 6.6, 13, -20), v(d * 7, 1, -17), 3.2, GateC4Bodies.CLOUDD);
         // the rain it drags
         s.limb(v(d * 7, 24, 4), v(d * 8, 6, -4), .9, GateC4Bodies.RAIN);
         s.limb(v(d * 6, 23, -6), v(d * 7, 5, -14), .9, GateC4Bodies.RAIN);
      }
   }

   /** Seven of them, three abreast, the first at the origin, running south. */
   private static void herd(SculptProps s) {
      double[][] at = {{.2, 0}, {-1.75, -3.6}, {1.85, -4.6}, {-.1, -8.2}, {-1.9, -12.4}, {1.75, -13}, {.1, -17}};
      for (int i = 0; i < LOT; i++) {
         s.at(at[i][0], 0, at[i][1], 0, 1.16 + .24 * hash(i, 1, 34));
         GateC4Bodies.beast(s, "" + i, 500 + i * 9);
      }
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 6; i++) {
         s.bone("dust" + i, "root", v((i % 3 - 1) * 1.9, .4, -3 - i * 3.4));
         lump(s, (i % 3 - 1) * 1.9, .5, -3 - i * 3.4, .6 + .4 * hash(i, 2, 34), 60 + i, DUSTY);
      }
      s.at(0, 0, 0, 0, 1);
   }

   /** Prints from the origin southwards, a road wide: {@link #STEPS} steps, each a bone. */
   private static void prints(SculptProps s, Mat a, Mat b) {
      s.blocksAt(0, 0, 0, 0);
      double step = ROW / STEPS;
      for (int i = 0; i < STEPS; i++) {
         double z = (i + .5) * step;
         s.bone("p" + i, "root", v(0, 0, z));
         for (int k = 0; k < 4; k++) {
            double x = -2.1 + k * 1.4 + .7 * (hash(i, k, 35) - .5), q = z + 1.3 * (hash(k, i, 36) - .5);
            // two halves of a hoof, their points ahead
            for (int d = -1; d <= 1; d += 2) {
               s.bar(v(x + d * .17, .05, q - .26), v(x + d * .09, .05, q + .32), v(1, 0, 0), .2, .05, (i + k) % 3 == 0 ? b : a);
            }
         }
         for (int d = -1; d <= 1; d += 2) {
            s.box(d * 3 - .06, .02, z - step * .32, d * 3 + .06, .09, z + step * .32, i % 4 == 0 ? b : a);
         }
      }
      s.at(0, 0, 0, 0, 1);
   }

   // ---------------------------------------------------------------- bells and wagons

   private static void bellAt(SculptProps s, double x, double y, double z, double r) {
      double[][] p = {{.34, 0}, {.62, -.34}, {.72, -.9}, {.84, -1.4}, {1.06, -1.72}};
      for (int i = 0; i + 1 < p.length; i++) {
         for (int k = 0; k < 10; k++) {
            double a = Math.PI * k / 5, c = Math.cos(a), w = Math.sin(a), wide = Math.max(p[i][0], p[i + 1][0]);
            s.bar(v(x + c * r * p[i][0], y + r * p[i][1], z + w * r * p[i][0]), v(x + c * r * p[i + 1][0], y + r * p[i + 1][1] - .1, z + w * r * p[i + 1][0]), v(-w, 0, c), r * wide * .68, r * .14, i == 3 ? GateC4Bodies.COPPER : GateC4Bodies.BRASS);
         }
      }
      s.disc(v(x, y, z), v(0, 1, 0), r * .36, r * .2, 5, GateC4Bodies.BRASS);
      s.ring(v(x, y + r * .3, z), v(0, 0, 1), r * .22, r * .1, r * .1, 7, GateC4Bodies.IRON, 0);
   }

   /** A post on its heap of stones. Its arm points south, over the road it calls to. */
   private static void bell(SculptProps s) {
      s.bone("post", "root", v(0, 0, 0));
      s.limb(v(0, 14, 0), v(.6, 62, -1), 3.4, WOOD);
      s.limb(v(.4, 55, -4), v(.4, 57, 17), 2.4, WOOD);
      s.limb(v(.4, 44, -.6), v(.4, 55, 9), 1.6, WOODD);
      for (int i = 0; i < 4; i++) {
         s.ring(v(.3, 38 + i * 1.4, -.5), v(0, 1, 0), 2.4, .8, 1.2, 8, i % 2 == 0 ? GateC4Bodies.ROPE : RAGR, 0);
      }
      s.shard(v(.6, 61, -1), v(.8, 70, -1.4), 2.6, GateC4Bodies.PALE);
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(0, 63, -1), v(d * 7, 68, -2), 1.3, GateC4Bodies.PALE);
         s.limb(v(d * 6.6, 67.6, -2), v(d * 7.6, 74, -.6), .9, GateC4Bodies.PALE);
      }
      for (int i = 0; i < 9; i++) {
         s.bone("rag" + i % 3, "post", v(0, 54 - i % 3 * 2, 0));
         double q = i * 2.4, c = Math.cos(q), w = Math.sin(q), y = 53 - i * 1.7, l = 13 + 6 * hash(i, 1, 37);
         s.bar(v(c * 1.4, y, w * 1.4), v(c * l * .5, y - 2.6, w * l * .5), v(0, 1, 0), 3.4, .5, i % 3 == 0 ? RAG : i % 3 == 1 ? RAGR : RAGW);
         s.bar(v(c * l * .48, y - 2.4, w * l * .48), v(c * l, y - 7 - 2 * hash(i, 2, 37), w * l), v(0, 1, 0), 3, .5, i % 3 == 0 ? RAG : i % 3 == 1 ? RAGR : RAGW);
      }
      s.bone("bell", "post", v(.4, 55, 13));
      s.limb(v(.4, 56, 13), v(.4, 51, 13), .8, GateC4Bodies.ROPE);
      bellAt(s, .4, 50, 13, 4.6);
      s.bone("tongue", "bell", v(.4, 50, 13));
      s.limb(v(.4, 50, 13), v(.4, 42.6, 13), .9, GateC4Bodies.IRON);
      s.box(-.9, 40.6, 11.7, 1.7, 43, 14.3, GateC4Bodies.IRON);
      s.bone("glow", "bell", v(.4, 44, 13));
      s.ring(v(.4, 42.4, 13), v(0, 1, 0), 5, .5, .7, 12, LAMP, 0);
   }

   private static void wheel(SculptProps s, String name, String on, double x, double y, double z, double r) {
      s.bone(name, on, v(x, y, z));
      s.ring(v(x, y, z), v(1, 0, 0), r, 1.6, 1.8, 14, WOODD, 0);
      s.ring(v(x, y, z), v(1, 0, 0), r + .9, .5, 2, 14, GateC4Bodies.IRON, 0);
      for (int k = 0; k < 4; k++) {
         double a = Math.PI * k / 4 + .2;
         s.limb(v(x, y - Math.sin(a) * r, z - Math.cos(a) * r), v(x, y + Math.sin(a) * r, z + Math.cos(a) * r), 1.2, WOOD);
      }
      s.disc(v(x, y, z), v(1, 0, 0), 2, 3.2, 5, GateC4Bodies.IRON);
   }

   /** 48 long, 26 wide: a bed on four wheels, hoops over it. {@code bare}: without the hoops. */
   private static void wagon(SculptProps s, boolean bare) {
      s.bone("body", "root", v(0, 12, 0));
      for (int i = 0; i < 6; i++) {
         s.box(-9.6 + i * 3.25, 12 + .2 * (i % 2), -24, -6.6 + i * 3.25, 13.6 + .2 * (i % 2), 24, i % 2 == 0 ? WOOD : WOODD);
      }
      for (int d = -1; d <= 1; d += 2) {
         for (int k = 0; k < 2; k++) {
            s.bar(v(d * (10.4 + k), 16 + k * 4.4, -24.6), v(d * (10.4 + k), 16 + k * 4.4 + .5, 24.6), v(0, 1, 0), 3.8, 1.1, k == 0 ? WOODD : WOOD);
         }
         for (int k = 0; k < 4; k++) {
            s.limb(v(d * 10, 11, -21 + k * 14), v(d * 12.6, 23.4, -21 + k * 14), 1.6, WOODD);
         }
         s.box(-11, 13, d * 24.4 - .7, 11, 21, d * 24.4 + .7, WOOD);
         s.limb(v(-12, 9.6, d * 15), v(12, 9.6, d * 15), 2.4, WOODD);
      }
      s.limb(v(-6, 10, 24), v(-3, 6, 50), 1.8, WOOD);
      s.limb(v(6, 10, 24), v(3, 6, 50), 1.8, WOOD);
      s.limb(v(-6, 6, 49), v(6, 6, 49), 1.5, WOODD);
      if (!bare) {
         for (int k = 0; k < 4; k++) {
            double z = -20 + k * 13.4;
            double[] last = null;
            for (int i = 0; i <= 8; i++) {
               double a = Math.PI * i / 8;
               double[] p = v(Math.cos(a) * 11.6, 22 + Math.sin(a) * 15, z);
               if (last != null) {
                  s.limb(last, p, 1.3, WOODD);
                  if (k < 3 && !(k == 2 && i > 3)) {
                     // the cover, torn at one end
                     s.bar(v((last[0] + p[0]) / 2 * 1.05, (last[1] + p[1]) / 2 + .6, z - .4), v((last[0] + p[0]) / 2 * 1.05, (last[1] + p[1]) / 2 + .6 - (k == 1 ? 1 : 0), z + 13.8), v(p[0] - last[0], p[1] - last[1], 0), 5.6, .7, (i + k) % 3 == 0 ? GateC4Bodies.PALE : TARP);
                  }
               }
               last = p;
            }
         }
      }
      for (int i = 0; i < 4; i++) {
         wheel(s, "wheel" + i, "body", (i % 2 * 2 - 1) * 13.6, 9.4, (i / 2 * 2 - 1) * 15, 8.6);
      }
   }

   /** The bell wagon: what a hold is about. The lower the bell hangs, the worse it stands. */
   private static void lead(SculptProps s) {
      wagon(s, true);
      s.bone("frame", "body", v(0, 14, 0));
      for (int d = -1; d <= 1; d += 2) {
         for (int e = -1; e <= 1; e += 2) {
            s.limb(v(e * 9, 13, d * 18), v(e * 2, 60, d * 13), 2.8, WOOD);
         }
         s.limb(v(-6, 32, d * 16), v(6, 32, d * 16), 1.8, WOODD);
         for (int i = 0; i < 5; i++) {
            double h = hash(i, d, 38);
            s.bar(v(d * 1, 59 - i, d * 14), v(d * 1 + (i - 2) * 1.6, 44 - 8 * h, d * (18 + 2 * h)), v(1, 0, 0), 2.6, .5, i % 3 == 0 ? RAG : i % 3 == 1 ? RAGR : RAGW);
         }
      }
      s.limb(v(0, 60, -19), v(0, 60, 19), 4, WOOD);
      s.bone("rope", "frame", v(0, 60, 0));
      s.limb(v(0, 60, 0), v(0, 51, 0), 1.6, GateC4Bodies.ROPE);
      s.bone("bell", "frame", v(0, 56, 0));
      s.limb(v(0, 56, 0), v(0, 50, 0), 1.6, GateC4Bodies.ROPE);
      bellAt(s, 0, 49, 0, 10.4);
      s.ring(v(0, 40, 0), v(0, 1, 0), 7.8, .8, 1.4, 14, LAMP, 0);
      s.bone("tongue", "bell", v(0, 49, 0));
      s.limb(v(0, 48, 0), v(0, 31, 0), 1.6, GateC4Bodies.IRON);
      s.box(-2.2, 27, -2.2, 2.2, 32, 2.2, GateC4Bodies.IRON);
   }

   /** A rod thrown into the ground. */
   private static void rod(SculptProps s) {
      s.bone("rod", "root", v(0, 0, 0));
      s.limb(v(0, -4, 0), v(0, 36, 0), 1.7, GateC4Bodies.IRON);
      s.box(-2.2, 34, -2.2, 2.2, 38.4, 2.2, GateC4Bodies.COPPER);
      s.shard(v(0, 38, 0), v(0, 44, 0), 1.8, GateC4Bodies.COPPER);
      for (int i = 0; i < 3; i++) {
         s.ring(v(0, 14 + i * 7, 0), v(0, 1, 0), 2.2, .8, 1, 8, GateC4Bodies.COPPER, 0);
      }
      s.bone("hum", "rod", v(0, 30, 0));
      for (int i = 0; i < 4; i++) {
         double q = i * 1.571;
         crack(s, v(Math.cos(q) * 1, 42, Math.sin(q)), v(Math.cos(q) * 6, 22, Math.sin(q) * 6), 2, .6, 4, 130 + i, PRINTW);
      }
   }

   /** From the cloud to the ground: 30 blocks. */
   private static void bolt(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("bolt", "root", v(0, 0, 0));
      crack(s, v(0, 0, 0), v(2, 30, -1), 1.3, .34, 11, 140, GateC4Bodies.SPARK);
      crack(s, v(0, 0, 0), v(2, 30, -1), 1.3, .62, 11, 140, GateC4Bodies.VEIN);
      crack(s, v(.6, 11, 0), v(-4.4, 4.6, 1), .8, .2, 5, 141, GateC4Bodies.SPARK);
      crack(s, v(1, 18, 0), v(6, 11, -2), .9, .2, 5, 142, GateC4Bodies.SPARK);
      s.bone("foot", "root", v(0, 0, 0));
      for (int i = 0; i < 8; i++) {
         double q = i * .785;
         crack(s, v(0, .1, 0), v(Math.cos(q) * 2.3, .1, Math.sin(q) * 2.3), .24, .13, 4, 143 + i, i % 2 == 0 ? GateC4Bodies.SPARK : PRINTW);
      }
      s.at(0, 0, 0, 0, 1);
   }
}
