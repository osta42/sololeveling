package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;
import java.util.List;

/** What is carved in the Sun's Tomb: the sun, the hands that pass it on, and the small things below. Its people are in {@link GateA8Bodies}. */
final class GateA8Shapes {
   static final Mat SUN = mat(Sculpt.GLOW, 5, 0, 0xfff6dc), SUN2 = mat(Sculpt.GLOW, 4, 0, 0xffe29a), SUN3 = mat(Sculpt.GLOW, 3, 0, 0xffb84a), DAY = mat(Sculpt.GLOW, 5, 0, 0xfff0c4), DAY2 = mat(Sculpt.GLOW, 4, 0, 0xffe6a8), RAY = mat(Sculpt.GLOW, 3, 0, 0xffd272), HAND = mat(Sculpt.ROCK, 0, .05, 0x9c6b52, 0x8d5f48, 0xab785d), HANDD = mat(Sculpt.ROCK, 0, .05, 0x7a5040, 0x6c4637, 0x885a48),
      BRONZE = mat(Sculpt.METAL, 0, .9, 0xc07a3e, 0xae6d36, 0xd08a4a), BRONZED = mat(Sculpt.METAL, 0, .5, 0x7c4e2a, 0x6d4424, 0x8b5932), GOLD = mat(Sculpt.METAL, .1, 1, 0xe8b440, 0xd6a236, 0xf6c654), TEAL = mat(Sculpt.TILE, .05, .4, 0x2a7f86, 0x246e76, 0x329098), LAPIS = mat(Sculpt.TILE, .05, .4, 0x2c4aa0, 0x25408c, 0x3656b4),
      SAND = mat(Sculpt.ROCK, 0, .05, 0xd8c48e, 0xc9b581, 0xe5d29c), SANDD = mat(Sculpt.ROCK, 0, .05, 0xb29c6a, 0xa38e5f, 0xc0a976), WOOD = mat(Sculpt.PLANK, 0, .1, 0x6e4a30, 0x5f4029, 0x7d5538), LINEN = mat(Sculpt.CLOTH, 0, .1, 0xe4d8bc, 0xd4c8ac, 0xf0e6cc), LINEND = mat(Sculpt.CLOTH, 0, .1, 0xb0a282, 0xa09274, 0xbeb090),
      CLAY = mat(Sculpt.ROCK, 0, .1, 0xa8603c, 0x985534, 0xb86c46), CLAYD = mat(Sculpt.ROCK, 0, .1, 0x5a3424, 0x4e2d1f, 0x663c2a), DARK = mat(Sculpt.CLOTH, 0, 0, 0x14101c, 0x100c17), NIGHT = mat(Sculpt.GLOW, .35, 0, 0x26327a), STAR = mat(Sculpt.GLOW, 3, 0, 0xdce8ff), EMBER = mat(Sculpt.GLOW, 3, 0, 0xff9a34), FLAME = mat(Sculpt.GLOW, 4, 0, 0xffc860);
   static final List<String> NAMES = List.of("sun", "hand", "fallen", "door", "bier", "dial", "lamp", "jar", "ember", "mourner", "mirrorman", "scarab", "canopist", "undertaker");

   private GateA8Shapes() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "sun" -> sun(s);
         case "hand" -> hand(s, (x, y, z) -> v(x, y, z));
         case "fallen" -> fallen(s);
         case "door" -> door(s);
         case "bier" -> bier(s);
         case "dial" -> dial(s);
         case "lamp" -> lamp(s);
         case "jar" -> jar(s);
         case "ember" -> ember(s);
         default -> GateA8Bodies.carve(name, s);
      }
   }

   /** Bones sun (all of it), core, skin (turns over the core) and rays0, rays1 (turn against each other). Radius 12. */
   private static void sun(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      double r = GateA8Ground.SUN;
      s.bone("sun", "root", v(0, 0, 0));
      s.bone("core", "sun", v(0, 0, 0));
      double[][] p = new double[11][];
      for (int i = 0; i <= 10; i++) {
         double a = Math.PI * i / 10;
         p[i] = new double[] {-Math.cos(a) * r * .93, Math.sin(a) * r * .93 + .02};
      }
      GateC1Shapes.tube(s, v(0, 0, 0), v(0, 1, 0), p, 18, .5, DAY, DAY, DAY2);
      s.bone("skin", "sun", v(0, 0, 0));
      for (int i = 0; i < 90; i++) {
         double y = 1 - 2 * (i + .5) / 90, a = i * 2.39996, q = Math.sqrt(1 - y * y);
         double[] n = v(Math.cos(a) * q, y, Math.sin(a) * q), side = Sculpt.norm(Sculpt.cross(n, Math.abs(y) > .9 ? v(1, 0, 0) : v(0, 1, 0)));
         double w = 1.2 + 1.8 * hash(i, 1, 1), k = r * (.965 + .02 * hash(i, 2, 1));
         double[] up = Sculpt.cross(side, n), c = v(n[0] * k, n[1] * k, n[2] * k);
         s.bar(v(c[0] - up[0] * w, c[1] - up[1] * w, c[2] - up[2] * w), v(c[0] + up[0] * w, c[1] + up[1] * w, c[2] + up[2] * w), side, w * (.7 + .8 * hash(i, 3, 1)), .3, i % 3 == 0 ? DAY2 : DAY);
      }
      for (int ring = 0; ring < 2; ring++) {
         s.bone("rays" + ring, "sun", v(0, 0, 0));
         int many = ring == 0 ? 16 : 24;
         for (int i = 0; i < many; i++) {
            double a = Math.PI * 2 * i / many, c = Math.cos(a), si = Math.sin(a), from = r + 1.2 + ring * .8, to = from + (i % 2 == 0 ? 7.5 : 3.6) * (ring == 0 ? 1 : .6);
            double[] x = ring == 0 ? v(c * from, si * from, 0) : v(c * from, 0, si * from), y = ring == 0 ? v(c * to, si * to, 0) : v(c * to, 0, si * to);
            s.shard(x, y, ring == 0 ? 2 : 1.2, i % 2 == 0 ? RAY : SUN3);
         }
      }
   }

   /** Where a point of the open hand goes. */
   private interface Turn {
      double[] at(double x, double y, double z);
   }

   private static double[] way(Turn t, double x, double y, double z) {
      return Sculpt.sub(t.at(x, y, z), t.at(0, 0, 0));
   }

   /**
    * An open stone hand, as high as a house, its wrist at the shape's middle, palm up; the fingers point away from the court (-z),
    * the thumb to +x. Bones hand, f0 to f3 with g0 to g3 (their ends), thumb with thumbg.
    */
   private static void hand(SculptProps s, Turn t) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("hand", "root", t.at(0, 0, 0));
      // wrist, heel and palm: a dish the sun fits into
      s.bar(t.at(0, -.6, 0), t.at(0, 2.6, 0), way(t, 1, 0, 0), 8.2, 7.6, HAND);
      for (int i = 0; i < 6; i++) {
         double z = 4.6 - i * 2.1, y = 2.5 + .055 * (z + .6) * (z + .6), w = i == 0 ? 8 : i == 5 ? 11.6 : 12.4;
         s.bar(t.at(-w / 2, y + .5, z), t.at(w / 2, y + .5, z), way(t, 0, 0, 1), 2.3, 2.6, i % 2 == 0 ? HAND : HANDD);
      }
      // lines of the palm, laid in gold
      s.limb(t.at(-4.6, 4.3, -2.6), t.at(1.2, 4.0, .6), .35, GOLD);
      s.limb(t.at(1.2, 4.0, .6), t.at(4.4, 4.5, -2.0), .35, GOLD);
      s.limb(t.at(-3.6, 4.4, 3.2), t.at(-1.2, 4.0, -.8), .35, GOLD);
      // a ring of bronze at the wrist
      for (int k = 0; k < 4; k++) {
         double a = Math.PI / 2 * k;
         s.bar(t.at(Math.cos(a) * 4.3 - Math.sin(a) * 4.4, .9, Math.sin(a) * 4.1 + Math.cos(a) * 4.2), t.at(Math.cos(a) * 4.3 + Math.sin(a) * 4.4, .9, Math.sin(a) * 4.1 - Math.cos(a) * 4.2), way(t, 0, 1, 0), 1.7, .7, k % 2 == 0 ? BRONZE : BRONZED);
      }
      double[] length = {4.6, 5.6, 5.9, 5.2};
      for (int i = 0; i < 4; i++) {
         double x = 4.4 - i * 2.95, l = length[3 - i];
         s.bone("f" + i, "hand", t.at(x, 4.0, -6.6));
         s.bar(t.at(x, 4.0, -6.2), t.at(x, 5.2, -6.6 - l), way(t, 1, 0, 0), 2.7, 2.5, HAND);
         s.bar(t.at(x - 1.45, 4.7, -6.6 - l * .55), t.at(x + 1.45, 4.7, -6.6 - l * .55), way(t, 0, 0, 1), .8, 2.8, i == 1 ? GOLD : HANDD);
         s.bone("g" + i, "f" + i, t.at(x, 5.2, -6.6 - l));
         s.bar(t.at(x, 5.2, -6.3 - l), t.at(x, 7.4, -6.6 - l * 1.82), way(t, 1, 0, 0), 2.4, 2.2, HAND);
         s.bar(t.at(x, 6.6, -6.4 - l * 1.4), t.at(x, 7.9, -6.6 - l * 1.86), way(t, 1, 0, 0), 1.6, 2.3, HANDD);
      }
      s.bone("thumb", "hand", t.at(5.8, 3.6, 1.6));
      s.bar(t.at(5.4, 3.6, 1.8), t.at(9.6, 5.4, -.6), way(t, 0, 0, 1), 3.0, 2.8, HAND);
      s.bone("thumbg", "thumb", t.at(9.6, 5.4, -.6));
      s.bar(t.at(9.4, 5.3, -.4), t.at(12, 8.6, -2.6), way(t, 0, 0, 1), 2.6, 2.4, HAND);
   }

   /** The hand that is missing, on its back in the sand, and what is left of its wrist. */
   private static void fallen(SculptProps s) {
      hand(s, (x, y, z) -> {
         // leaning on its little finger, sunk to the back of the palm
         double x1 = x * .94 - y * .34, y1 = x * .34 + y * .94;
         return v(x1, y1 * .985 + z * .17 - 2.2, z * .985 - y1 * .17);
      });
      for (int i = 0; i < 8; i++) {
         double a = i * 2.4, r = 5 + 2.4 * hash(i, 1, 4);
         s.shard(v(Math.cos(a) * r, -.4, Math.sin(a) * r), v(Math.cos(a) * r * 1.1, .8 + hash(i, 2, 4), Math.sin(a) * r * 1.1), 1.4, i % 2 == 0 ? HAND : HANDD);
      }
   }

   /** Slats of bronze across the way into the court, a shut eye in the middle. Bones l0 to l6, one over the other. */
   private static void door(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 7; i++) {
         double y = i * 2;
         s.bone("l" + i, "root", v(0, y, 0));
         s.box(-4.5, y, -.35, 4.5, y + 1.92, .35, i % 2 == 0 ? BRONZE : BRONZED);
         s.box(-4.5, y + .1, .3, 4.5, y + .3, .5, GOLD);
         for (int k = -4; k <= 4; k += 2) {
            s.box(k - .14, y + .85, .3, k + .14, y + 1.13, .55, GOLD);
         }
         if (i == 3 || i == 4) {
            for (int k = -3; k <= 3; k++) {
               double h = 1.5 - .16 * k * k;
               s.box(k * .85 - .43, i == 3 ? 8 - h : 8, .34, k * .85 + .43, i == 3 ? 7.92 : 8 + h * .8, .62, i == 3 ? TEAL : LAPIS);
            }
         }
         if (i == 3) {
            for (int k = -3; k <= 3; k++) {
               s.limb(v(k * .85, 7.7 - 1.3 + .14 * k * k, .5), v(k * 1.05, 6.0 + .14 * k * k, .55), .16, GOLD);
            }
         }
      }
   }

   /** The litter it was carried in on: a ring for something round, poles for forty. */
   private static void bier(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("bier", "root", v(0, 0, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.limb(v(d * 4.6, 1.1, -10), v(d * 4.6, 1.1, 10), .5, WOOD);
         s.limb(v(d * 6.8, 1.1, -9), v(d * 6.8, 1.1, 9), .4, WOOD);
         for (int e = -1; e <= 1; e += 2) {
            s.shard(v(d * 4.6, 1.1, e * 9.8), v(d * 4.6, 1.1, e * 11), .7, GOLD);
            s.box(d * 4.6 - .5, 0, e * 6.4 - .5, d * 4.6 + .5, 1.1, e * 6.4 + .5, BRONZED);
         }
         for (double z = -6; z <= 6; z += 3) {
            s.limb(v(d * 3.6, 1.2, z), v(d * 7.2, 1.2, z), .24, BRONZED);
         }
      }
      // charred where it lay
      GateC1Shapes.tube(s, v(0, .1, 0), v(0, 1, 0), new double[][] {{0, 3.4}, {.9, 5.0}, {1.8, 5.8}, {2.3, 5.9}}, 18, .4, CLAYD, BRONZED, GOLD);
      s.disc(v(0, .3, 0), v(0, 1, 0), 3.6, .3, 9, DARK);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9;
         s.shard(v(Math.cos(a) * 5.9, 2.2, Math.sin(a) * 5.9), v(Math.cos(a) * 7.0, 3.6, Math.sin(a) * 7.0), .7, i % 3 == 0 ? LAPIS : GOLD);
      }
      // cloths let fall from it
      for (int i = 0; i < 5; i++) {
         double z = -6 + i * 3;
         s.bar(v(-6.6, 1.35, z), v(-8.4, .1, z + .6), v(0, 0, 1), 1.9, .08, i % 2 == 0 ? LINEN : LINEND);
         s.bar(v(6.6, 1.35, -z), v(8.2, .1, -z - .4), v(0, 0, 1), 1.9, .08, i % 2 == 0 ? LINEND : LINEN);
      }
   }

   /** The pin of the dial in the court of hours: it cannot tell the time, for it is always noon. */
   private static void dial(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("dial", "root", v(0, 0, 0));
      s.disc(v(0, .06, 0), v(0, 1, 0), 1.4, .16, 8, BRONZED);
      s.bar(v(0, .1, 1.1), v(0, 3.6, -1.2), v(1, 0, 0), .34, .5, BRONZE);
      s.limb(v(0, .1, -1.0), v(0, 3.4, -1.1), .22, GOLD);
      s.ring(v(0, 3.7, -1.25), v(1, 0, 0), .5, .12, .16, 10, GOLD, 0);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12;
         s.box(Math.cos(a) * 6.9 - .3, .01, Math.sin(a) * 6.9 - .3, Math.cos(a) * 6.9 + .3, .1, Math.sin(a) * 6.9 + .3, i == 6 ? LAPIS : GOLD);
      }
   }

   /** A clay lamp on a stool, among folded parasols. Bone flame. */
   private static void lamp(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("stool", "root", v(0, 0, 0));
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * 2 * i / 3 + .5;
         s.limb(v(Math.cos(a) * .42, 0, Math.sin(a) * .42), v(Math.cos(a) * .2, .72, Math.sin(a) * .2), .08, WOOD);
      }
      s.disc(v(0, .74, 0), v(0, 1, 0), .42, .08, 7, WOOD);
      GateC1Shapes.tube(s, v(0, .78, 0), v(0, 1, 0), new double[][] {{0, .12}, {.08, .24}, {.2, .22}, {.26, .1}}, 10, .04, CLAY);
      s.limb(v(.18, .9, 0), v(.42, 1.0, 0), .11, CLAY);
      s.ring(v(-.26, .92, 0), v(0, 0, 1), .09, .03, .04, 7, CLAY, 0);
      s.box(.36, 1.0, -.03, .42, 1.05, .03, LINEND);
      for (int i = 0; i < 3; i++) {
         double x = -1.0 + i * .32, l = 2.7 - .3 * i;
         s.limb(v(x, 0, -.5 - .2 * i), v(x - .3, l, -1.15), .07, WOOD);
         s.bar(v(x - .1, l * .36, -.72 - .1 * i), v(x - .28, l * .95, -1.1), v(1, 0, 0), .3, .26, i == 1 ? LAPIS : i == 0 ? TEAL : LINEN);
      }
      s.bone("flame", "root", v(.4, 1.05, 0));
      s.shard(v(.4, 1.03, 0), v(.4, 1.36, 0), .13, FLAME);
   }

   /** What a hold defends: a jar with the last night in it. Bone night (sinks as it is spent), star0 to star4. */
   private static void jar(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("jar", "root", v(0, 0, 0));
      GateC1Shapes.tube(s, v(0, .1, 0), v(0, 1, 0), new double[][] {{0, .7}, {.5, 1.1}, {1.0, 1.4}}, 14, .16, CLAY, CLAYD);
      for (int i = 0; i < 7; i++) {
         double a = Math.PI * 2 * i / 7;
         s.limb(v(Math.cos(a) * 1.42, 1.0, Math.sin(a) * 1.42), v(Math.cos(a) * 1.3, 2.9, Math.sin(a) * 1.3), .2, i % 2 == 0 ? BRONZE : CLAY);
      }
      GateC1Shapes.tube(s, v(0, 2.8, 0), v(0, 1, 0), new double[][] {{0, 1.36}, {.6, .8}, {1.0, .66}, {1.2, .86}}, 14, .16, CLAY, CLAYD, GOLD);
      s.disc(v(0, 4.0, 0), v(0, 1, 0), .7, .2, 7, LAPIS);
      for (int d = -1; d <= 1; d += 2) {
         s.ring(v(d * 1.25, 3.3, 0), v(0, 0, 1), .42, .14, .16, 9, CLAYD, 0);
      }
      s.disc(v(0, .06, 0), v(0, 1, 0), 1.2, .14, 8, BRONZED);
      s.bone("night", "jar", v(0, .9, 0));
      GateC1Shapes.tube(s, v(0, .9, 0), v(0, 1, 0), new double[][] {{0, 1.16}, {2.0, 1.12}}, 12, .1, NIGHT);
      s.disc(v(0, 2.9, 0), v(0, 1, 0), 1.1, .08, 7, NIGHT);
      for (int i = 0; i < 9; i++) {
         double a = i * 2.4, y = 1.15 + 1.5 * hash(i, 1, 6);
         s.box(Math.cos(a) * 1.2 - .06, y - .06, Math.sin(a) * 1.2 - .06, Math.cos(a) * 1.2 + .06, y + .06, Math.sin(a) * 1.2 + .06, STAR);
      }
   }

   /** A drop of the sun: bone drop falls; bone pool is what it leaves. */
   private static void ember(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("drop", "root", v(0, .8, 0));
      s.shard(v(0, .1, 0), v(0, 3.4, 0), 1.4, SUN3);
      s.shard(v(0, .3, 0), v(0, 2.2, 0), .9, SUN);
      for (int i = 0; i < 5; i++) {
         double a = Math.PI * 2 * i / 5;
         s.shard(v(Math.cos(a) * .7, .9, Math.sin(a) * .7), v(Math.cos(a) * .9, 3, Math.sin(a) * .9), .35, EMBER);
      }
      s.bone("pool", "root", v(0, 0, 0));
      s.disc(v(0, .06, 0), v(0, 1, 0), 2.2, .06, 9, EMBER);
      s.disc(v(0, .1, 0), v(0, 1, 0), 1.2, .06, 7, SUN2);
   }
}
