package com.sololeveling;

import static com.sololeveling.Floor13Bones.add;
import static com.sololeveling.Floor13Bones.off;

import java.util.ArrayList;
import java.util.List;

/** What the quarry brought to the dragon of floor 13: lamps, cranes, saws, taps, casks, and the shells in the hip. */
public final class Floor13Works {
   static final Sculpt.Mat COPPER = Sculpt.mat(Sculpt.METAL, 0, .5, 0x4f8f7c, 0x468271, 0x5a9c88), CHAIN = Sculpt.mat(Sculpt.METAL, 0, .5, 0x3a3c42, 0x32343a, 0x45484f), CHALK = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0xe9e6dc, 0xdcd9cf),
      CROSSED = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x8c2a22, 0x7a231c), SHELL = Sculpt.mat(Sculpt.CLOTH, 0, .1, 0xb9b3a4, 0xaaa494, 0xc7c1b2), INNER = Sculpt.mat(Sculpt.CLOTH, 0, .1, 0x7d6f86, 0x6f6278),
      FLUID = Sculpt.mat(Sculpt.CRYSTAL, .6, 0, 0x8a48e0, 0x7a3ccc, 0x9a5cf0, 0x6f36bc), FOOT = Sculpt.mat(Sculpt.GLOW, .55, 0, 0x4a2486), SHINE = Sculpt.mat(Sculpt.GLOW, .9, 0, 0xe6d6ff), SLUG = Sculpt.mat(Sculpt.GLOW, .9, 0, 0xc9a2ff);

   private static final double[] UP = {0, 1, 0}, X = {1, 0, 0}, Z = {0, 0, 1};

   private Floor13Works() {
   }

   // ---------------------------------------------------------------- the row of lamps

   /** A lamp of the row: where its flame is, the light it gives, and when it catches, in ticks after the moment begins. */
   public record Light(double x, double y, double z, int level, int when, int kind) {
   }

   static final int NECK = 0, BACK = 1, RIB = 2, FOOTLAMP = 3, STAND = 4;

   /** When this pair of ribs is lit. */
   static int lit(int pair) {
      return 88 + pair * 7;
   }

   public static final List<Light> ROW = row();

   private static List<Light> row() {
      List<Light> all = new ArrayList<>();
      for (int i = 0; i < 7; i++) {
         double[] p = Floor13Bones.NECK.at(Floor13Bones.NECK.length * (i + .5) / 7).p();
         all.add(new Light(p[0] + 3.9, p[1] - 1.2, p[2] + 1.2, 13, 40 + 7 * i, NECK));
      }
      for (int i = 0; i < 7; i++) {
         double z = Floor13Bones.PAIRS[i];
         all.add(new Light(i % 2 == 0 ? 2.6 : -2.6, Floor13Bones.back(z) - 5.2, z, 14, lit(i), BACK));
         for (int side = -1; side <= 1; side += 2) {
            if (Floor13Bones.stands(i, side) || side > 0 && i == Floor13Bones.FALLS) {
               Floor13Bones.Line rib = Floor13Bones.rib(i, side);
               if (Floor13Bones.stands(i, side)) {
                  double[] h = rib.at(Floor13Bones.along(rib, 23)).p();
                  all.add(new Light(h[0] - side * 1.7, h[1], h[2], 13, lit(i) + 4, RIB));
               }
               double[] f = rib.at(Floor13Bones.along(rib, 4.4)).p();
               all.add(new Light(f[0] - side * 1.7, f[1], f[2], 13, lit(i) + 8, FOOTLAMP));
            }
         }
      }
      all.add(new Light(0, 38.6, -60.5, 13, 138, BACK));
      double[][] stands = {{-17, 0, -60}, {17, 0, -60}, {-9, 0, -75}, {10, 0, -75}, {39, 0, -12}, {58, 0, -10}, {57, 0, -29}, {38.5, 0, -48}, {41, 0, -66}, {54.5, 0, -63}, {-24, -4, -16}, {24, -4, -54}};
      for (double[] s : stands) {
         all.add(new Light(s[0], s[1] + 2.75, s[2], 13, Math.min(144, Floor13Ground.when(s[2]) + 6), STAND));
      }
      return List.copyOf(all);
   }

   /** Lamps that always burn: feet of their stands. */
   static final double[][] ALWAYS = {{-9, 0, 57}, {9, 0, 57}, {-24, 0, 68}, {24, 0, 68}, {-48, 0, 26}, {-68, 0, 6}, {-62, 0, -40}, {-48, 0, 53}, {-43, 14, -14}, {-43, 14, -24}, {-43, 14, -34}, {-43, 14, -44}, {-43, 14, -54}, {-32.6, 0, 50.6}};

   // ---------------------------------------------------------------- where things stand

   /** The five loads: x, z, the ground under them, the crane's foot x, z and its ground. */
   public static final double[][] LOADS = {{10, -27, -8, 21, -24, -4}, {-12, -30, -8, -21.5, -33, -4}, {11, -42, -8, 21.5, -45, -4}, {50, -16, 0, 43, -13, 0}, {51, -57, 0, 44, -61, 0}};
   static final double HANG = 9;
   /** The brakes: the load they hold, x, y, z, and the way their handle looks. */
   public static final double[][] BRAKES = {{0, 25, -4, -20, 90}, {1, -24, -4, -35, -90}, {2, 25, -4, -50, 90}, {3, 41, 0, -17, 90}, {4, 54.5, 0, -48, 180}, {0, -40, 14, -22, -90}, {1, -40, 14, -30, -90}, {2, -40, 14, -46, -90}};
   static final double[] TANK = {-10, -8, -43}, SAW = {36.2, 10, -40}, SCALE = {14, 0, 60}, HEART = {0, 21, -33};
   /** Sawn blocks in stacks: x, y, z, width, height, length, turned. */
   private static final double[][] BLOCKS = {{-50, 0, -40, 3, 2.4, 4.4, 8}, {-46.4, 0, -40.6, 3, 2.4, 4.4, -4}, {-48.2, 2.4, -40.2, 3, 2.2, 4.2, 3}, {-52, 0, -46, 3, 2.4, 4, 70}, {-60, 0, 8, 3, 2.6, 4.6, 24}, {-63.6, 0, 9.4, 3, 2.2, 4, 14}, {-61.6, 2.4, 8.6, 2.6, 2, 3.6, 30},
      {-66, 0, -28, 3, 2.6, 4.4, -20}, {-22, 0, 58, 3, 2.4, 4.2, 82}, {-22.4, 0, 61.6, 3, 2.4, 4.4, 92}, {-22, 2.4, 59.8, 3, 2.2, 4, 86}, {56, 0, -24, 3, 2.4, 4.2, 12}, {52.6, 0, -23.4, 2.8, 2.4, 4, 4}, {54.2, 2.4, -23.8, 3, 2.2, 3.8, 10}, {26, 0, 59, 3, 2.6, 4, -70}};
   private static final double[][] SHELLS = {{-8, -64, 1.5, 7}, {-11.5, -67.6, 1.3, 12}, {-7.4, -72, 1.6, 19}, {6.6, -73, 1.4, 23}, {10.6, -69, 1.5, 4}, {8.8, -63.4, 1.2, 31}, {-15, -72.8, 1.3, 40}, {14.6, -73.6, 1.4, 16}, {-3.6, -74.2, 1.3, 9}};

   // ---------------------------------------------------------------- the hall's shape

   static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      int n = 0;
      for (Light l : ROW) {
         s.bone("row" + n, "root", null);
         fitting(s, l);
         s.bone("fire" + n++, "root", new double[] {l.x, l.y, l.z});
         Floor13Bones.flame(s, new double[] {l.x, l.y, l.z}, l.kind == NECK || l.kind == BACK ? 3 : 2);
      }
      for (int i = 0; i < ALWAYS.length; i++) {
         s.bone("stand" + i, "root", null);
         double[] a = ALWAYS[i];
         stand(s, a[0], a[1], a[2]);
         Floor13Bones.flame(s, new double[] {a[0], a[1] + 2.75, a[2]}, 1.2);
      }
      for (int i = 0; i < 5; i++) {
         s.bone("crane" + i, "root", null);
         crane(s, LOADS[i]);
      }
      jacks(s);
      s.bone("scaffold", "root", null);
      scaffold(s);
      for (int i = 0; i < BLOCKS.length; i++) {
         double[] b = BLOCKS[i];
         s.bone("block" + i, "root", null);
         sawn(s, b[0], b[1], b[2], b[3], b[4], b[5], b[6], i % 3 != 1);
      }
      for (int i = 0; i < SHELLS.length; i++) {
         s.bone("shell" + i, "root", null);
         shell(s, SHELLS[i], i);
      }
      pipes(s);
      gallery(s);
      plates(s);
      little(s);
   }

   private static void fitting(SculptProps s, Light l) {
      if (l.kind == STAND) {
         stand(s, l.x, l.y - 2.75, l.z);
         return;
      }
      double big = l.kind == NECK || l.kind == BACK ? 1.8 : 1.3;
      double[] f = {l.x, l.y, l.z};
      s.disc(add(f, UP, -.34 * big, X, 0, X, 0), UP, .24 * big, .36 * big, 5, Sculpt.BRASS);
      s.disc(add(f, UP, -.1 * big, X, 0, X, 0), UP, .15 * big, .14 * big, 4, Sculpt.OLDBRASS);
      if (l.kind == BACK) {
         // hung under the spine on a chain
         chain(s, add(f, UP, .5 * big, X, 0, X, 0), add(f, UP, 2.6, X, 0, X, 0), .16);
         s.ring(add(f, UP, .02, X, 0, X, 0), Z, .5 * big, .07, .07, 8, CHAIN, 0);
      } else {
         // an iron hook hammered into the bone, a dish behind the flame
         double way = l.kind == NECK ? -1 : Math.signum(l.x);
         double[] in = {way, 0, 0};
         s.bar(add(f, in, .1, UP, -.55 * big, X, 0), add(f, in, 1.5, UP, -.3 * big, X, 0), UP, .16, .13, Sculpt.IRON);
         s.bar(add(f, in, .1, UP, -.55 * big, X, 0), add(f, in, .1, UP, -.4 * big, X, 0), Z, .13, .13, Sculpt.IRON);
         s.disc(add(f, in, .42 * big, UP, .05, X, 0), Sculpt.norm(new double[] {-way, .25, 0}), .42 * big, .06, 6, Sculpt.STEEL);
         s.disc(add(f, in, 1.35, UP, -.32 * big, X, 0), in, .3, .12, 5, Sculpt.OLDBRASS);
      }
   }

   private static void stand(SculptProps s, double x, double y, double z) {
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * 2 * i / 3 + x;
         s.limb(new double[] {x + Math.cos(a) * .62, y, z + Math.sin(a) * .62}, new double[] {x + Math.cos(a) * .06, y + 1.5, z + Math.sin(a) * .06}, .1, Sculpt.OAK);
      }
      s.limb(new double[] {x, y + .9, z}, new double[] {x, y + 2.35, z}, .1, Sculpt.IRON);
      s.disc(new double[] {x, y + 1.46, z}, UP, .15, .14, 4, COPPER);
      s.disc(new double[] {x, y + 2.42, z}, UP, .24, .34, 5, Sculpt.BRASS);
      s.disc(new double[] {x, y + 2.64, z}, UP, .13, .14, 4, Sculpt.OLDBRASS);
      double[] back = Sculpt.norm(new double[] {-Math.signum(x + .01), .1, .4});
      s.disc(add(new double[] {x, y + 2.8, z}, back, .3, UP, 0, X, 0), back, .4, .05, 6, Sculpt.STEEL);
   }

   static void chain(Sculpt s, double[] a, double[] b, double wide) {
      double[] l = Sculpt.sub(b, a), d = Sculpt.norm(l);
      double length = Math.sqrt(Sculpt.dot(l, l));
      int n = Math.max(1, (int)(length / (wide * 3.4)));
      double[] u = Math.abs(d[1]) > .9 ? X : Sculpt.norm(Sculpt.cross(d, UP)), v = Sculpt.cross(d, u);
      for (int i = 0; i < n; i++) {
         s.bar(Sculpt.mix(a, b, i / (double)n), Sculpt.mix(a, b, (i + 1.18) / n), i % 2 == 0 ? u : v, wide, wide * .34, CHAIN);
      }
   }

   private static void crane(SculptProps s, double[] l) {
      double x = l[3], g = l[5], z = l[4], tx = l[0], tz = l[1], ty = l[2] + HANG + 10;
      double dx = tx - x, dz = tz - z, far = Math.hypot(dx, dz);
      double[] way = {dx / far, 0, dz / far}, across = {-way[2], 0, way[0]}, foot = {x, g, z}, head = {x, g + (ty - g) * .8, z}, tip = {tx, ty, tz};
      // the foot: crossed sleepers held with copper
      s.bar(add(foot, way, -1.6, UP, .18, X, 0), add(foot, way, 1.6, UP, .18, X, 0), across, .6, .36, Sculpt.OAK);
      s.bar(add(foot, across, -1.6, UP, .2, X, 0), add(foot, across, 1.6, UP, .2, X, 0), way, .6, .34, Sculpt.OAK);
      s.bar(foot, Sculpt.mix(foot, head, .55), across, .62, .62, Sculpt.OAK);
      s.bar(Sculpt.mix(foot, head, .5), head, across, .5, .5, Sculpt.OAK);
      for (int k = 0; k < 4; k++) {
         double[] a = add(foot, k < 2 ? way : across, k % 2 == 0 ? 1.45 : -1.45, UP, .3, X, 0);
         s.limb(a, add(foot, UP, 2.4, X, 0, X, 0), .24, Sculpt.SPRUCE);
      }
      for (double t : new double[] {.02, .34, .55, .97}) {
         double[] p = Sculpt.mix(foot, head, t);
         s.bar(off(p, UP, -.16), off(p, UP, .16), across, .76, .74, COPPER);
      }
      // the arm, a stay over it, the wheel at its end
      double[] knee = Sculpt.mix(foot, head, .5);
      s.bar(knee, Sculpt.mix(knee, tip, .55), across, .46, .4, Sculpt.OAK);
      s.bar(Sculpt.mix(knee, tip, .5), off(tip, way, .3), across, .36, .34, Sculpt.OAK);
      double[] band = Sculpt.mix(knee, tip, .52);
      s.bar(off(band, Sculpt.norm(Sculpt.sub(tip, knee)), -.3), off(band, Sculpt.norm(Sculpt.sub(tip, knee)), .3), across, .56, .5, COPPER);
      s.limb(head, off(tip, UP, .15), .1, CHAIN);
      s.limb(off(head, UP, .1), add(foot, way, -2.6, UP, .1, X, 0), .1, CHAIN);
      s.limb(Sculpt.mix(knee, tip, .55), head, .1, CHAIN);
      s.disc(off(tip, UP, -.1), across, .5, .22, 7, Sculpt.IRON);
      s.disc(off(tip, UP, -.1), across, .2, .5, 5, Sculpt.BRASS);
      // the drum
      double[] drum = add(foot, way, -.62, UP, 1.5, X, 0);
      s.disc(drum, across, .42, 1.1, 7, Sculpt.SPRUCE);
      for (int k = -1; k <= 1; k += 2) {
         s.disc(off(drum, across, k * .6), across, .62, .12, 8, COPPER);
      }
      s.limb(off(drum, across, .7), add(drum, across, .78, UP, .6, X, 0), .1, Sculpt.IRON);
      s.limb(add(drum, across, .7, UP, .56, X, 0), add(drum, across, 1.15, UP, .6, X, 0), .1, Sculpt.OAK);
      s.limb(off(drum, UP, .4), off(head, way, .1), .07, CHAIN);
   }

   /** The four screws that hold the upper jaw off the track. */
   static final double[][] JACKS = {{-6.1, 40.2}, {6.1, 40.2}, {-6.5, 20.6}, {6.5, 20.6}};

   private static void jacks(SculptProps s) {
      for (int i = 0; i < 4; i++) {
         double x = JACKS[i][0], z = JACKS[i][1], top = 11.5;
         s.bone("jackfoot" + i, "root", null);
         s.disc(new double[] {x, .2, z}, UP, 1, .4, 8, Sculpt.IRON);
         s.disc(new double[] {x, .55, z}, UP, .78, .4, 7, COPPER);
         s.disc(new double[] {x, 2.6, z}, UP, .56, 4, 7, Sculpt.IRON);
         for (double y : new double[] {.9, 2.6, 4.4}) {
            s.ring(new double[] {x, y, z}, UP, .6, .16, .26, 9, COPPER, 0);
         }
         for (int k = 0; k < 4; k++) {
            double a = Math.PI * (k + .5) / 2;
            s.bar(new double[] {x + Math.cos(a) * .92, .3, z + Math.sin(a) * .92}, new double[] {x + Math.cos(a) * .5, 2.4, z + Math.sin(a) * .5}, new double[] {-Math.sin(a), 0, Math.cos(a)}, .12, .5, Sculpt.IRON);
         }
         s.bone("jack" + i, "root", new double[] {x, 5, z});
         s.disc(new double[] {x, 7.8, z}, UP, .34, 6.8, 6, Sculpt.STEEL);
         for (int k = 0; k < 15; k++) {
            s.ring(new double[] {x, 4.9 + k * .4, z}, Sculpt.norm(new double[] {.16, 1, .06}), .37, .12, .1, 7, Sculpt.IRON, 0);
         }
         s.disc(new double[] {x, 5.1, z}, UP, .62, .5, 6, Sculpt.OLDBRASS);
         double turn = i * 1.3 + .4;
         s.limb(new double[] {x - Math.cos(turn) * 1.5, 5.1, z - Math.sin(turn) * 1.5}, new double[] {x + Math.cos(turn) * 1.5, 5.1, z + Math.sin(turn) * 1.5}, .14, Sculpt.IRON);
         s.disc(new double[] {x, top - .55, z}, UP, .7, .3, 7, Sculpt.IRON);
         // the planks between iron and bone, crushed
         s.box(x - .95, top - .4, z - .7, x + .9, top - .12, z + .66, Sculpt.OAK);
         s.bar(new double[] {x - .9, top - .1, z + .2}, new double[] {x + .8, top + .12, z - .1}, Z, 1.2, .22, Sculpt.SPRUCE);
         for (int k = 0; k < 5; k++) {
            double a = k * 1.4 + i;
            s.bar(new double[] {x + Math.cos(a) * .7, top - .2, z + Math.sin(a) * .6}, new double[] {x + Math.cos(a) * 1.25, top - .42 + .1 * (k & 1), z + Math.sin(a) * 1.0}, UP, .09, .16, Sculpt.SPRUCE);
         }
      }
   }

   private static void scaffold(SculptProps s) {
      double x0 = 33.6, x1 = 39, z0 = -45.4, z1 = -34.8, y = 8.5;
      for (int k = 0; k < 4; k++) {
         double x = k < 2 ? x1 : x0 + .4, z = k % 2 == 0 ? z0 : z1;
         s.limb(new double[] {x, 0, z}, new double[] {x, 12, z}, .34, Sculpt.OAK);
         s.bar(new double[] {x, y - .5, z}, new double[] {x, y - .1, z}, X, .5, .5, COPPER);
      }
      for (int side = 0; side < 2; side++) {
         double a = side == 0 ? z0 : z1, b = side == 0 ? z0 + 3.4 : z1 - 3.4;
         for (int i = 0; i < 4; i++) {
            double z = a + (b - a) * i / 3.4;
            s.bar(new double[] {x0 - .2 + .1 * (i & 1), y, z}, new double[] {x1 + .4 - .2 * (i % 3), y + .02 * i, z}, Z, .84, .12, i % 2 == 0 ? Sculpt.SPRUCE : Sculpt.OAK);
         }
         s.bar(new double[] {x1, y + 1.1, a}, new double[] {x1, y + 1.1, b}, UP, .16, .12, Sculpt.SPRUCE);
      }
      s.limb(new double[] {x1, .4, z0}, new double[] {x1, 8, z1}, .18, Sculpt.SPRUCE);
      s.limb(new double[] {x1 + .1, 8, z0}, new double[] {x1 + .1, .4, z1}, .18, Sculpt.SPRUCE);
      Floor13Bones.ladder(s, new double[] {39.5, 0, -36.2}, new double[] {39.3, 9.6, -36.2}, Z);
      // two ropes down to those who haul the saw
      s.tube(new double[] {39.2, 10, -43.8}, new double[] {40.6, 1.2, -43.4}, .3, .08, Sculpt.LEATHER);
      s.tube(new double[] {39.2, 10, -36.4}, new double[] {40.6, 1.2, -37}, .3, .08, Sculpt.LEATHER);
   }

   /** A block of bone, sawn on all sides, violet at its end. */
   static void sawn(Sculpt s, double x, double y, double z, double wide, double high, double long_, double turn, boolean open) {
      double a = Math.toRadians(turn);
      double[] d = {Math.sin(a), 0, Math.cos(a)}, side = {Math.cos(a), 0, -Math.sin(a)}, c = {x, y + high / 2, z};
      s.bar(off(c, d, -long_ / 2), off(c, d, long_ / 2), side, wide, high, Floor13Bones.BODY);
      s.bar(add(c, d, -long_ / 2 + .12, UP, .04, side, 0), add(c, d, long_ / 2 - .12, UP, .04, side, 0), side, wide * .86, high + .07, Floor13Bones.TOP);
      s.bar(add(c, d, -long_ / 2 + .14, UP, -.03, side, 0), add(c, d, long_ / 2 - .14, UP, -.03, side, 0), side, wide + .07, high * .8, Floor13Bones.OLD);
      // the arcs a saw leaves
      for (int i = 0; i < 4; i++) {
         double q = -long_ * .36 + i * long_ * .24;
         s.bar(add(c, d, q, side, -wide * .42, UP, high / 2 + .085), add(c, d, q + .3, side, wide * .42, UP, high / 2 + .085), d, .07, .03, Floor13Bones.UNDER);
      }
      Floor13Bones.cut(s, off(c, d, long_ / 2), d, side, wide * 1.04, high * 1.04);
      if (open) {
         Floor13Bones.cut(s, off(c, d, -long_ / 2), new double[] {-d[0], 0, -d[2]}, side, wide * 1.04, high * 1.04);
      }
      // two iron dogs and its number in chalk
      for (int k = -1; k <= 1; k += 2) {
         s.bar(add(c, d, k * long_ * .28, side, -wide * .52, UP, high * .1), add(c, d, k * long_ * .28, side, -wide * .52, UP, high * .52), d, .16, .1, Sculpt.IRON);
      }
      s.bar(add(c, d, -.3, side, wide / 2 + .06, UP, -.25), add(c, d, -.1, side, wide / 2 + .06, UP, .3), d, .07, .03, CHALK);
      s.bar(add(c, d, .1, side, wide / 2 + .06, UP, -.25), add(c, d, .34, side, wide / 2 + .06, UP, .28), d, .07, .03, CHALK);
      s.bar(add(c, d, .05, side, wide / 2 + .06, UP, 0), add(c, d, .4, side, wide / 2 + .06, UP, -.05), UP, .07, .03, CHALK);
   }

   /** Half an egg, hatched long ago from within, with the brass number it was given. */
   private static void shell(SculptProps s, double[] e, int seed) {
      double x = e[0], z = e[1], r = e[2];
      double[] c = {x, r * .9, z};
      for (int row = 0; row < 4; row++) {
         double lo = -1.1 + row * .5, hi = lo + .5;
         int n = 9;
         for (int i = 0; i < n; i++) {
            if (row == 3 && Sculpt.hash(i, seed, 3) < .62 || row == 2 && Sculpt.hash(i, seed, 4) < .3 || row >= 1 && (i + seed) % n < 2) {
               continue;
            }
            double a = Math.PI * 2 * i / n + seed, b = Math.PI * 2 * (i + 1) / n + seed;
            double[] p = ball(c, r, a, lo), q = ball(c, r, a, hi), t = ball(c, r, b, hi), u = ball(c, r, b, lo);
            Floor13Bones.plate(s, p, q, t, u, c, .1, SHELL);
            Floor13Bones.plate(s, ball(c, r * .93, a, lo), ball(c, r * .93, a, hi), ball(c, r * .93, b, hi), ball(c, r * .93, b, lo), c, .06, INNER);
         }
      }
      for (int i = 0; i < 4; i++) {
         double a = i * 1.7 + seed, d = r * (1.3 + .5 * Sculpt.hash(i, seed, 5));
         double[] p = {x + Math.cos(a) * d, .1, z + Math.sin(a) * d};
         s.bar(p, add(p, new double[] {Math.cos(a * 2), .25, Math.sin(a * 2)}, .55, X, 0, X, 0), UP, .1, .5, i % 2 == 0 ? SHELL : INNER);
      }
      double a = seed + .35;
      double[] out = {Math.cos(a), .1, Math.sin(a)}, p = add(c, out, r * 1.03, UP, -.2, X, 0), side = {-Math.sin(a), 0, Math.cos(a)};
      Floor13Bones.flat(s, p, out, side, .5, .34, .06, Sculpt.BRASS);
      for (int i = 0; i < (int)(e[3] % 3) + 2; i++) {
         s.bar(add(p, side, -.15 + i * .1, UP, -.09, out, .04), add(p, side, -.15 + i * .1, UP, .09, out, .04), side, .035, .03, Sculpt.OLDBRASS);
      }
   }

   private static double[] ball(double[] c, double r, double a, double up) {
      return new double[] {c[0] + Math.cos(a) * Math.cos(up) * r, c[1] + Math.sin(up) * r * 1.35, c[2] + Math.sin(a) * Math.cos(up) * r};
   }

   // ---------------------------------------------------------------- the violet

   /** A tube of violet fluid, as floor 6 has it: glass, one hard light, brass bands, a collar at both ends. */
   static void pipe(Sculpt s, double[] from, double[] to, double thick) {
      double[] l = Sculpt.sub(to, from), d = Sculpt.norm(l), side = Sculpt.norm(Sculpt.cross(Math.abs(d[1]) > .9 ? Z : UP, d)), up = Sculpt.cross(d, side);
      if (up[1] < 0) {
         up = new double[] {-up[0], -up[1], -up[2]};
      }
      double length = Math.sqrt(Sculpt.dot(l, l));
      // long glass in lengths, so that each is lit by its own place
      Floor13Bones.round(s, from, to, side, thick * .9, thick * .9, FLUID);
      double[] corner = Sculpt.norm(add(new double[3], up, .8, side, -.6, X, 0));
      s.bar(off(from, corner, thick * .47), off(to, corner, thick * .47), Sculpt.cross(d, corner), thick * .09, thick * .07, SHINE);
      s.bar(off(from, up, -thick * .45), off(to, up, -thick * .45), side, thick * .42, thick * .08, FOOT);
      int n = Math.max(1, (int)Math.round(length / (thick < .5 ? 1.5 : 3)));
      for (int i = 1; i < n; i++) {
         double[] p = Sculpt.mix(from, to, i / (double)n);
         Floor13Bones.round(s, off(p, d, -thick * .13), off(p, d, thick * .13), side, thick * 1.13, thick * 1.13, Sculpt.BRASS);
         if (thick > .5) {
            for (int k = -1; k <= 1; k += 2) {
               s.bar(off(p, side, k * thick * .54), off(p, side, k * thick * .66), d, thick * .12, thick * .12, Sculpt.OLDBRASS);
            }
         }
         if (i % 3 == 0) {
            double[] q = off(p, d, thick * .45);
            Floor13Bones.round(s, off(q, d, -thick * .13), off(q, d, thick * .13), side, thick * 1.12, thick * 1.12, Sculpt.BRASS);
            s.disc(add(p, up, thick * .62, d, thick * .22, X, 0), up, thick * .16, thick * .2, 4, Sculpt.BRASS);
         }
      }
      for (int k = 0; k < 2; k++) {
         double[] e = k == 0 ? from : to;
         double w = k == 0 ? 1 : -1;
         Floor13Bones.round(s, e, off(e, d, w * thick * .38), side, thick * 1.24, thick * 1.24, Sculpt.BRASS);
         Floor13Bones.round(s, off(e, d, w * thick * .1), off(e, d, w * thick * .22), side, thick * 1.4, thick * 1.4, Sculpt.OLDBRASS);
      }
   }

   /** The lengths of tube a slug runs through, each with when it enters, of a beat of 40 ticks: from, to, start, end. */
   public static final double[][] RUNS = {{17.5, -4.6, -22, 17.5, -4.6, -42.4, 0, 3.4}, {-17.5, -4.6, -21.6, -17.5, -4.6, -42.4, 0, 3.5}, {17.4, -9.75, -43, -7.2, -9.75, -43, 0, 4.1}};
   /** The taps: the rib's pair and side. */
   static final int[][] TAPS = {{1, 1}, {2, 1}, {6, 1}, {1, -1}, {3, -1}, {4, -1}};

   static double[] tap(int i) {
      int side = TAPS[i][1];
      double z = Floor13Bones.PAIRS[TAPS[i][0]];
      return new double[] {side * 30.9, 1.35, z + .2};
   }

   private static void pipes(SculptProps s) {
      for (int i = 0; i < TAPS.length; i++) {
         double[] t = tap(i);
         int k = TAPS[i][1];
         s.bone("tap" + i, "root", null);
         // driven into the bone: a spike, a cock with its key, a lip
         s.limb(new double[] {t[0] + k * 1.6, t[1] + .5, t[2]}, new double[] {t[0] + k * .1, t[1] + .38, t[2]}, .26, Sculpt.BRASS);
         s.disc(new double[] {t[0] + k * 1.05, t[1] + .46, t[2]}, X, .34, .2, 6, Sculpt.OLDBRASS);
         s.disc(new double[] {t[0] + k * .35, t[1] + .4, t[2]}, UP, .2, .5, 5, Sculpt.BRASS);
         s.limb(new double[] {t[0] + k * .35, t[1] + .6, t[2] - .32}, new double[] {t[0] + k * .35, t[1] + .74, t[2] + .32}, .1, Sculpt.OLDBRASS);
         s.limb(new double[] {t[0] + k * .1, t[1] + .42, t[2]}, new double[] {t[0], t[1] + .08, t[2]}, .2, Sculpt.BRASS);
         // the funnel under it and the line down to the bench
         s.disc(new double[] {t[0], .62, t[2]}, UP, .42, .16, 7, COPPER);
         s.disc(new double[] {t[0], .72, t[2]}, UP, .32, .05, 6, Floor13Bones.MARROW);
         s.disc(new double[] {t[0], .42, t[2]}, UP, .24, .3, 6, COPPER);
         pipe(s, new double[] {t[0], .24, t[2]}, new double[] {k * 27.25, .2, t[2]}, .3);
         pipe(s, new double[] {k * 27.1, .3, t[2]}, new double[] {k * 27.0, -3.7, t[2]}, .3);
         boolean stairs = t[2] > -23.5;
         double join = i == 2 ? -48.4 : stairs ? -24.4 : t[2];
         pipe(s, new double[] {k * 26.9, -3.78, t[2]}, new double[] {k * 18.4, -3.8, join}, .3);
         pipe(s, new double[] {k * 18.4, -3.8, join}, new double[] {k * 17.6, -4.4, join}, .3);
         s.bone("drop" + i, "root", new double[] {t[0], t[1], t[2]});
         s.bar(new double[] {t[0], t[1] - .1, t[2]}, new double[] {t[0], t[1] + .06, t[2]}, X, .11, .11, Floor13Bones.MARROW);
         s.bar(new double[] {t[0], t[1] - .14, t[2]}, new double[] {t[0], t[1] + .02, t[2]}, new double[] {1, 0, 1}, .12, .12, SLUG);
      }
      for (int k = -1; k <= 1; k += 2) {
         for (int i = 0; i < 2; i++) {
            s.bone("main" + k + i, "root", null);
            pipe(s, new double[] {k * 17.5, -4.6, -21.6 - i * 10.4}, new double[] {k * 17.5, -4.6, -32 - i * 10.4}, .8);
         }
      }
      s.bone("mainN", "root", null);
      pipe(s, new double[] {17.5, -4.6, -49}, new double[] {17.5, -4.6, -43.6}, .8);
      pipe(s, new double[] {17.5, -4.7, -43}, new double[] {17.5, -8.2, -43}, .8);
      s.disc(new double[] {17.5, -4.6, -43}, UP, .66, 1.3, 7, Sculpt.BRASS);
      s.bone("mainW", "root", null);
      s.disc(new double[] {-17.5, -4.6, -42.9}, UP, .66, 1.3, 7, Sculpt.BRASS);
      pipe(s, new double[] {-17, -4.75, -43}, new double[] {-12.4, -5.4, -43}, .8);
      for (int i = 0; i < 2; i++) {
         s.bone("under" + i, "root", null);
         pipe(s, new double[] {17.4 - i * 12.3, -9.75, -43}, new double[] {5.1 - i * 12.3, -9.75, -43}, .8);
      }
      for (int i = 0; i < RUNS.length; i++) {
         double[] r = RUNS[i], a = {r[0], r[1], r[2]}, d = Sculpt.norm(new double[] {r[3] - r[0], r[4] - r[1], r[5] - r[2]});
         s.bone("slug" + i, "root", a);
         double[] side = Math.abs(d[0]) > .5 ? Z : X;
         Floor13Bones.round(s, off(a, d, -.75), off(a, d, .75), side, .8, .8, SLUG);
         Floor13Bones.round(s, off(a, d, -1.25), off(a, d, 1.25), side, .76, .76, Sculpt.VIAL);
      }
   }

   // ---------------------------------------------------------------- the gallery, numbers, small things

   private static void gallery(SculptProps s) {
      int y = Floor13Ground.GALLERY;
      for (int i = 0; i < 6; i++) {
         double z = -16 - i * 8;
         s.bone("brace" + i, "root", null);
         for (double x : new double[] {-44, -39}) {
            double in = x < -41 ? .8 : -.8;
            s.limb(new double[] {x, y - 4.2, z}, new double[] {x, y - 1.1, z + 2.6}, .26, Sculpt.OAK);
            s.limb(new double[] {x, y - 4.2, z}, new double[] {x, y - 1.1, z - 2.6}, .26, Sculpt.OAK);
            s.limb(new double[] {x + in * .3, y - 3.4, z}, new double[] {x + in * 2.4, y - 1.1, z}, .22, Sculpt.SPRUCE);
            s.bar(new double[] {x, y - 4.5, z}, new double[] {x, y - 4, z}, X, 1.12, 1.12, COPPER);
         }
         // a chain up to the rib it hangs from
         if (i < 5) {
            chain(s, new double[] {-39, y, z}, new double[] {-36.6, y + 12, z + 1}, .2);
         }
      }
      // the gate in the yard's west side: two leaning posts and a claw for a lintel
      s.bone("gate", "root", null);
      for (int k = -1; k <= 1; k += 2) {
         double z = 50.4 + k * 3.4;
         s.limb(new double[] {-35.6, 0, z}, new double[] {-35.4, 6.2, z - k * .5}, .5, Sculpt.OAK);
         s.bar(new double[] {-35.6, .4, z}, new double[] {-35.6, 1, z}, X, .7, .7, COPPER);
         s.bar(new double[] {-35.42, 5.4, z - k * .45}, new double[] {-35.4, 5.9, z - k * .48}, X, .7, .7, COPPER);
      }
      double[] last = {-35.4, 6.1, 55.4};
      for (int i = 1; i <= 6; i++) {
         double[] p = {-35.4, 6.1 + Math.sin(i * .5) * 1.1, 55.4 - i * 1.75};
         double w = 1.15 - i * .15;
         Floor13Bones.round(s, last, p, UP, w, w * .85, Floor13Bones.HORN);
         last = p;
      }
   }

   private static void plates(SculptProps s) {
      s.bone("plates", "root", null);
      for (int i = 0; i < 7; i++) {
         for (int side = -1; side <= 1; side += 2) {
            Floor13Bones.Line rib = Floor13Bones.rib(i, side);
            Floor13Bones.At a = rib.at(3.4);
            double[] in = {-side, 0, 0}, p = add(a.p(), in, a.deep() * .56, UP, 0, X, 0);
            Floor13Bones.flat(s, p, in, Z, .8, .5, .08, Sculpt.BRASS);
            int n = 2 + (i * 2 + (side > 0 ? 1 : 0)) % 4;
            for (int j = 0; j < n; j++) {
               s.bar(add(p, Z, -.24 + j * .15, UP, -.14, in, .05), add(p, Z, -.24 + j * .15 + .04 * (j & 1), UP, .14, in, .05), Z, .05, .04, Sculpt.OLDBRASS);
            }
            boolean gone = side > 0 && i == Floor13Bones.GONE_EAST || side < 0 && i == Floor13Bones.GONE_WEST;
            if (gone) {
               s.bar(add(p, Z, -.4, UP, -.24, in, .08), add(p, Z, .4, UP, .24, in, .08), UP, .09, .04, CROSSED);
               s.bar(add(p, Z, -.4, UP, .24, in, .1), add(p, Z, .4, UP, -.24, in, .1), UP, .09, .04, CROSSED);
            }
         }
      }
   }

   private static void little(SculptProps s) {
      s.bone("ladder", "root", null);
      Floor13Bones.Line rib = Floor13Bones.rib(2, 1);
      double[] a = rib.at(1.6).p(), b = rib.at(Floor13Bones.along(rib, 14)).p();
      Floor13Bones.ladder(s, new double[] {a[0] - 1.9, 0, a[2]}, new double[] {b[0] - 1.5, 14.2, b[2]}, Z);
      Floor13Bones.Line west = Floor13Bones.rib(4, -1);
      a = west.at(1.6).p();
      b = west.at(Floor13Bones.along(west, 18)).p();
      s.bone("ladder2", "root", null);
      Floor13Bones.ladder(s, new double[] {a[0] + 1.9, 0, a[2] + .2}, new double[] {b[0] + 1.5, 18.2, b[2]}, Z);
      // a cart on its rails at the end of the track, half full
      s.bone("cart", "root", null);
      cart(s, 0, -7.4);
      // the collar that was cut from the Glut, in its nest
      s.bone("collar", "root", null);
      double[] c = {4.4, .2, -63.2};
      s.ring(c, Sculpt.norm(new double[] {.12, 1, .1}), 1.3, .12, .46, 14, Sculpt.LEATHER, .12);
      s.ring(c, Sculpt.norm(new double[] {.12, 1, .1}), 1.38, .06, .12, 14, Sculpt.BRASS, .12);
      s.disc(new double[] {5.8, .2, -63.2}, X, .26, .4, 5, Sculpt.BRASS);
      // grooves the sleds have worn in the breastbone
      s.bone("groove", "root", null);
      for (int k = -1; k <= 1; k += 2) {
         for (int i = 0; i < 4; i++) {
            double z = -10 - i * 4;
            s.bar(new double[] {k * 1.2, -.0 - i * 2 + .02, z}, new double[] {k * 1.2 + .06 * (i & 1), -(i + 1) * 2 + .02, z - 4}, X, .3, .05, Floor13Bones.UNDER);
         }
      }
      // tools left leaning
      s.bone("tools", "root", null);
      double[][] at = {{31.2, 0, -17.4}, {-30.8, 0, -30}, {40, 0, -46.8}, {-20.6, 0, 64.6}};
      for (double[] t : at) {
         s.limb(t, new double[] {t[0] + .5 * Math.signum(t[0]), 1.7, t[2] + .15}, .09, Sculpt.SPRUCE);
         double[] h = {t[0] + .5 * Math.signum(t[0]), 1.68, t[2] + .15};
         s.shard(h, add(h, Z, .75, UP, -.12, X, 0), .14, Sculpt.IRON);
         s.shard(h, add(h, Z, -.75, UP, -.12, X, 0), .14, Sculpt.IRON);
      }
   }

   private static void cart(SculptProps s, double x, double z) {
      for (int k = -1; k <= 1; k += 2) {
         s.bar(new double[] {x + k * .72, .72, z - 1.1}, new double[] {x + k * .86, .72, z + 1.1}, UP, .16, .14, Sculpt.IRON);
         for (int j = -1; j <= 1; j += 2) {
            s.disc(new double[] {x + k * .62, .36, z + j * .66}, X, .36, .14, 7, Sculpt.IRON);
            s.disc(new double[] {x + k * .7, .36, z + j * .66}, X, .12, .14, 4, Sculpt.BRASS);
         }
         Floor13Bones.plate(s, new double[] {x + k * .6, .6, z - 1}, new double[] {x + k * .6, .6, z + 1}, new double[] {x + k * .92, 1.6, z + 1.2}, new double[] {x + k * .92, 1.6, z - 1.2}, new double[] {x, 1.2, z}, .12, Sculpt.OAK);
         Floor13Bones.plate(s, new double[] {x - .6, .6, z + k}, new double[] {x + .6, .6, z + k}, new double[] {x + .92, 1.6, z + k * 1.2}, new double[] {x - .92, 1.6, z + k * 1.2}, new double[] {x, 1.2, z}, .12, Sculpt.OAK);
         s.bar(new double[] {x + k * .95, 1.58, z - 1.26}, new double[] {x + k * .95, 1.58, z + 1.26}, UP, .16, .1, COPPER);
         s.bar(new double[] {x - .95, 1.6, z + k * 1.24}, new double[] {x + .95, 1.6, z + k * 1.24}, UP, .16, .1, COPPER);
      }
      s.box(x - .62, .58, z - 1, x + .62, .7, z + 1, Sculpt.OAK);
      for (int i = 0; i < 8; i++) {
         double a = Sculpt.hash(i, 3, 9) * 6.3, r = .2 + .5 * Sculpt.hash(i, 4, 9);
         double[] p = {x + Math.cos(a) * r, 1.35 + .28 * Sculpt.hash(i, 5, 9), z + Math.sin(a) * r * 1.2};
         s.bar(p, add(p, Sculpt.norm(new double[] {Math.cos(a * 3), .5, Math.sin(a * 3)}), .55, X, 0, X, 0), UP, .4, .34, i % 3 == 0 ? Floor13Bones.TOP : i % 3 == 1 ? Floor13Bones.BODY : Floor13Bones.COMB);
      }
   }

   // ---------------------------------------------------------------- things that move

   /** Where the heart was: twelve flames in a ring on a chain from the spine. Its place is the ring's middle. */
   static void heart(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("swing", "root", new double[] {0, 27, 0});
      s.ring(new double[] {0, 0, 0}, UP, 3, .3, .36, 24, COPPER, 0);
      s.ring(new double[] {0, -.02, 0}, UP, 3.18, .09, .16, 24, Sculpt.BRASS, 0);
      s.ring(new double[] {0, .9, 0}, UP, 1.5, .16, .2, 14, Sculpt.OLDBRASS, 0);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6;
         double[] p = {Math.cos(a) * 3, 0, Math.sin(a) * 3}, q = {Math.cos(a) * 1.5, .9, Math.sin(a) * 1.5};
         s.limb(p, q, .14, Sculpt.IRON);
         chain(s, p, new double[] {Math.cos(a) * .3, 5.4, Math.sin(a) * .3}, .15);
      }
      s.disc(new double[] {0, 5.6, 0}, UP, .7, .4, 7, COPPER);
      chain(s, new double[] {0, 5.8, 0}, new double[] {0, 27, 0}, .3);
      // the tank for the water, in the middle
      s.disc(new double[] {0, .6, 0}, UP, .8, 1.3, 8, Sculpt.BRASS);
      s.disc(new double[] {0, 1.4, 0}, UP, .5, .4, 6, Sculpt.OLDBRASS);
      s.disc(new double[] {0, -.2, 0}, UP, .5, .4, 6, COPPER);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * (i + .5) / 12, c = Math.cos(a), q = Math.sin(a);
         s.disc(new double[] {c * 3, .3, q * 3}, UP, .2, .3, 5, Sculpt.BRASS);
         s.disc(new double[] {c * 2.62, .75, q * 2.62}, Sculpt.norm(new double[] {c, -.3, q}), .5, .06, 6, Sculpt.STEEL);
      }
      s.bone("fire", "swing", new double[] {0, 0, 0});
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * (i + .5) / 12;
         Floor13Bones.flame(s, new double[] {Math.cos(a) * 3, .85, Math.sin(a) * 3}, 2);
      }
   }

   /** The chain of casks, going up out of the floor. Its place is the pit's floor beside the tank. */
   static void casks(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("frame", "root", null);
      for (int k = -1; k <= 1; k += 2) {
         s.limb(new double[] {k * 1.5, 0, 0}, new double[] {k * .9, 4.4, 0}, .3, Sculpt.OAK);
         s.bar(new double[] {k * 1.46, .4, 0}, new double[] {k * 1.4, .9, 0}, Z, .46, .46, COPPER);
      }
      s.bar(new double[] {-1.2, 4.4, 0}, new double[] {1.2, 4.4, 0}, UP, .34, .4, Sculpt.OAK);
      s.disc(new double[] {0, 3.9, 0}, X, .8, .26, 8, Sculpt.IRON);
      s.disc(new double[] {0, 3.9, 0}, X, .26, 1.9, 5, Sculpt.BRASS);
      s.bone("run", "root", new double[] {0, 0, 0});
      for (int i = 0; i < 10; i++) {
         double y = i * 7;
         chain(s, new double[] {0, y, 0}, new double[] {0, y + 7, 0}, .24);
         for (int k = 0; k < 4; k++) {
            double r = k == 0 || k == 3 ? .4 : .5;
            s.disc(new double[] {.62, y + .17 + k * .3, 0}, UP, r, .32, 6, k % 2 == 0 ? Sculpt.OAK : Sculpt.SPRUCE);
         }
         s.ring(new double[] {.62, y + .36, 0}, UP, .5, .06, .12, 9, Sculpt.BRASS, 0);
         s.ring(new double[] {.62, y + .92, 0}, UP, .5, .06, .12, 9, Sculpt.BRASS, 0);
         s.box(.5, y + .5, .47, .74, y + .76, .54, Floor13Bones.MARROW);
         s.limb(new double[] {.62, y + 1.3, 0}, new double[] {0, y + 1.7, 0}, .1, Sculpt.IRON);
      }
   }

   static void tank(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.disc(new double[] {0, .2, 0}, UP, 2.6, .4, 12, COPPER);
      s.disc(new double[] {0, 1.6, 0}, UP, 2.25, 2.5, 12, FLUID);
      for (double y : new double[] {.5, 1.6, 2.8}) {
         s.ring(new double[] {0, y, 0}, UP, 2.36, .16, .26, 20, Sculpt.BRASS, 0);
      }
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10;
         s.bar(new double[] {Math.cos(a) * 2.36, .3, Math.sin(a) * 2.36}, new double[] {Math.cos(a) * 2.36, 2.95, Math.sin(a) * 2.36}, new double[] {-Math.sin(a), 0, Math.cos(a)}, .16, .12, i % 2 == 0 ? Sculpt.OLDBRASS : Sculpt.BRASS);
      }
      s.disc(new double[] {0, 3, 0}, UP, 2.5, .24, 12, COPPER);
      s.disc(new double[] {0, 3.2, 0}, UP, 1.6, .3, 10, Sculpt.OLDBRASS);
      s.ring(new double[] {0, 3.5, 0}, Sculpt.norm(new double[] {.2, 1, 0}), .7, .1, .1, 12, Sculpt.IRON, 0);
      s.limb(new double[] {0, 3.2, 0}, new double[] {.1, 3.6, 0}, .16, Sculpt.IRON);
      // where the casks are filled
      s.limb(new double[] {2, 2.4, 1.2}, new double[] {3.4, 2.3, 1.7}, .3, Sculpt.BRASS);
      s.limb(new double[] {3.35, 2.4, 1.7}, new double[] {3.4, 1.8, 1.7}, .24, Sculpt.OLDBRASS);
      s.limb(new double[] {3, 2.35, 1.3}, new double[] {3, 2.85, 1.6}, .12, Sculpt.IRON);
      for (int k = 0; k < 3; k++) {
         double x = 3.4 + (k == 2 ? .5 : k * 1.1), y = k == 2 ? 1.1 : 0, z = 1.7 + (k == 2 ? .1 : k * .3);
         s.disc(new double[] {x, y + .5, z}, UP, .46, 1, 7, Sculpt.SPRUCE);
         s.ring(new double[] {x, y + .25, z}, UP, .47, .06, .12, 9, Sculpt.BRASS, 0);
         s.ring(new double[] {x, y + .8, z}, UP, .47, .06, .12, 9, Sculpt.BRASS, 0);
      }
      s.bone("bubble", "root", new double[] {0, .6, 0});
      for (int i = 0; i < 6; i++) {
         double a = i * 1.1;
         s.bar(new double[] {Math.cos(a) * 2.05, .5 + .3 * i, Math.sin(a) * 2.05}, new double[] {Math.cos(a) * 2.27, .62 + .3 * i, Math.sin(a) * 2.27}, UP, .16, .16, SLUG);
      }
   }

   /** The frame saw in the fifth rib. Its place is the cut. */
   static void saw(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("saw", "root", new double[] {0, 0, 0});
      s.bar(new double[] {-1.0, 0, -3.6}, new double[] {-1.0, 0, 3.6}, X, .6, .06, Sculpt.STEEL);
      for (int i = 0; i < 18; i++) {
         double z = -3.4 + i * .4;
         s.bar(new double[] {-1.28, 0, z}, new double[] {-1.5, 0, z + .12}, Z, .2, .05, Sculpt.STEEL);
      }
      for (int k = -1; k <= 1; k += 2) {
         s.limb(new double[] {-1.4, 0, k * 3.7}, new double[] {2.6, 0, k * 3.5}, .26, COPPER);
         s.disc(new double[] {-1, 0, k * 3.7}, X, .24, .5, 5, Sculpt.BRASS);
         s.limb(new double[] {2.3, 0, k * 3.5}, new double[] {2.3, 0, k * 4.9}, .2, Sculpt.OAK);
         s.limb(new double[] {2.3, -.5, k * 4.6}, new double[] {2.3, .5, k * 4.6}, .16, Sculpt.LEATHER);
      }
      s.limb(new double[] {1.6, 0, -3.5}, new double[] {1.6, 0, 3.5}, .22, COPPER);
      s.limb(new double[] {2.5, .02, -3.5}, new double[] {2.5, .02, 3.5}, .12, CHAIN);
      s.bar(new double[] {2, .1, -.3}, new double[] {2.7, .1, .4}, UP, .2, .14, Sculpt.OAK);
   }

   /** A sawn block on its hook, its foot at the origin, the crane's wheel ten above. */
   static void load(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("rope", "root", new double[] {0, 10, 0});
      chain(s, new double[] {0, 5.3, 0}, new double[] {0, 9.9, 0}, .26);
      s.bone("block", "rope", new double[] {0, 10, 0});
      s.disc(new double[] {0, 5.2, 0}, Z, .34, .2, 6, Sculpt.IRON);
      s.ring(new double[] {0, 4.7, 0}, Z, .3, .13, .16, 8, Sculpt.STEEL, .1);
      for (int k = 0; k < 4; k++) {
         double x = k < 2 ? -1.45 : 1.45, z = k % 2 == 0 ? -.9 : .9;
         chain(s, new double[] {x, 3.0, z}, new double[] {0, 4.6, 0}, .16);
         s.bar(new double[] {x, -.05, z}, new double[] {x, 3.05, z}, Z, .24, .12, CHAIN);
      }
      sawn(s, 0, 0, 0, 2.9, 3, 3, 0, true);
      for (int i = 0; i < 9; i++) {
         double a = i * 2.4, r = .5 + .12 * i;
         s.bone("bit" + i, "root", new double[] {Math.cos(a) * r, .8, Math.sin(a) * r});
         double[] p = {Math.cos(a) * r, .3, Math.sin(a) * r};
         Floor13Bones.round(s, p, add(p, Sculpt.norm(new double[] {Math.cos(a * 2), .8, Math.sin(a * 3)}), .9 + .1 * (i % 4), X, 0, X, 0), X, .7 + .1 * (i % 3), .6, i % 3 == 0 ? Floor13Bones.TOP : i % 3 == 1 ? Floor13Bones.BODY : Floor13Bones.COMB);
         if (i % 3 == 2) {
            s.bar(p, add(p, UP, .7, X, .1, Z, 0), X, .72, .2, Floor13Bones.MARROW);
         }
      }
      s.bone("root", "", null);
   }

   static void brake(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.disc(new double[] {0, .08, 0}, UP, .5, .16, 7, Sculpt.IRON);
      s.limb(new double[] {0, .1, 0}, new double[] {0, 1.0, 0}, .3, Sculpt.OAK);
      s.bar(new double[] {0, .2, 0}, new double[] {0, .42, 0}, X, .4, .4, COPPER);
      s.bar(new double[] {0, .86, 0}, new double[] {0, 1.16, 0}, X, .46, .4, COPPER);
      s.disc(new double[] {.28, 1, 0}, X, .4, .1, 9, Sculpt.OLDBRASS);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9;
         s.bar(new double[] {.28, 1 + Math.sin(a) * .38, Math.cos(a) * .38}, new double[] {.28, 1 + Math.sin(a + .16) * .5, Math.cos(a + .16) * .5}, X, .1, .08, Sculpt.OLDBRASS);
      }
      s.bone("lever", "root", new double[] {0, 1, 0});
      s.limb(new double[] {-.02, 1, 0}, new double[] {-.02, 2.1, .34}, .11, Sculpt.IRON);
      s.limb(new double[] {-.02, 2.0, .31}, new double[] {-.02, 2.42, .44}, .17, Sculpt.LEATHER);
      s.disc(new double[] {-.02, 2.44, .45}, Sculpt.norm(new double[] {0, 1, .3}), .12, .1, 5, Sculpt.BRASS);
      s.disc(new double[] {-.26, 1, 0}, X, .2, .14, 6, Sculpt.BRASS);
      s.bone("pawl", "root", new double[] {.28, 1.62, .2});
      s.limb(new double[] {.28, 1.66, .24}, new double[] {.28, 1.4, -.08}, .1, Sculpt.STEEL);
   }

   /** The yard's scale with one block on it, as high as a hunter and a half. */
   static void scale(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.box(-2.6, 0, -2.4, 2.6, .22, 2.4, Sculpt.IRON);
      s.box(-2.4, .2, -2.2, 2.4, .42, 2.2, Sculpt.OAK);
      for (int i = 0; i < 6; i++) {
         s.box(-2.36, .4, -2.16 + i * .73, 2.36, .5 + .02 * (i & 1), -1.5 + i * .73, i % 2 == 0 ? Sculpt.SPRUCE : Sculpt.OAK);
      }
      for (int k = -1; k <= 1; k += 2) {
         s.box(k * 2.5 - .14, .1, -2.5, k * 2.5 + .14, .6, 2.5, COPPER);
      }
      sawn(s, .1, .52, -.1, 2.7, 2.7, 3, 6, true);
      // the column and its dial, looking to the lift
      double x = -3.2;
      s.disc(new double[] {x, .3, 0}, UP, .7, .6, 8, Sculpt.IRON);
      s.limb(new double[] {x, .4, 0}, new double[] {x, 4.6, 0}, .4, Sculpt.OLDBRASS);
      for (double y : new double[] {.9, 2.6, 4.3}) {
         s.disc(new double[] {x, y, 0}, UP, .32, .2, 6, Sculpt.BRASS);
      }
      s.limb(new double[] {x, .3, 0}, new double[] {-2.4, .3, 0}, .3, Sculpt.IRON);
      s.disc(new double[] {x, 5.6, 0}, Z, 1.25, .5, 10, Sculpt.OLDBRASS);
      s.ring(new double[] {x, 5.6, .2}, Z, 1.25, .16, .3, 20, Sculpt.BRASS, 0);
      s.disc(new double[] {x, 5.6, .14}, Z, 1.1, .4, 10, CHALK);
      for (int i = 0; i < 13; i++) {
         double a = Math.toRadians(-130 + i * 21.6);
         s.bar(new double[] {x + Math.sin(a) * .82, 5.6 + Math.cos(a) * .82, .37}, new double[] {x + Math.sin(a) * 1.0, 5.6 + Math.cos(a) * 1.0, .37}, new double[] {Math.cos(a), -Math.sin(a), 0}, i % 4 == 0 ? .1 : .05, .04, Sculpt.IRON);
      }
      s.shard(new double[] {x, 6.9, 0}, new double[] {x, 7.8, 0}, .3, Sculpt.BRASS);
      s.bone("pointer", "root", new double[] {x, 5.6, .42});
      s.bar(new double[] {x, 5.4, .42}, new double[] {x, 6.42, .42}, X, .09, .05, CROSSED);
      s.disc(new double[] {x, 5.6, .44}, Z, .14, .1, 5, Sculpt.BRASS);
   }

   // ---------------------------------------------------------------- the room's share

   /** Unseen walls where feet would go through something drawn, the grate over the tube, and the lamps' light. */
   static void build(FloorCanvas c, List<Floor13Ground.Lamp> row) {
      for (int x = -6; x <= 17; x++) {
         if (Floor13Ground.walk(x, -43) == -8) {
            c.set(x, -9, -43, net.minecraft.world.level.block.Blocks.WAXED_OXIDIZED_COPPER_GRATE);
            c.set(x, -11, -43, Sculpt.BLACK);
            if (Math.floorMod(x, 4) == 0) {
               c.set(x, -10, -43, Floor13Ground.light(9));
            }
            for (int k = -1; k <= 1; k += 2) {
               c.set(x, -10, -43 + k, Sculpt.OLDBRASS);
            }
         }
      }
      for (double[] b : BLOCKS) {
         double a = Math.toRadians(b[6]), cs = Math.cos(a), sn = Math.sin(a);
         for (int x = (int)b[0] - 4; x <= b[0] + 4; x++) {
            for (int z = (int)b[2] - 4; z <= b[2] + 4; z++) {
               double dx = x - b[0], dz = z - b[2], u = dx * cs - dz * sn, v = dx * sn + dz * cs;
               if (Math.abs(u) <= b[3] / 2 && Math.abs(v) <= b[5] / 2) {
                  for (int y = (int)b[1]; y < Math.round(b[1] + b[4]); y++) {
                     wall(c, x, y, z);
                  }
               }
            }
         }
      }
      for (double[] l : LOADS) {
         column(c, l[3], l[5], l[4], 4);
      }
      for (double[] j : JACKS) {
         column(c, j[0], 0, j[1], 6);
      }
      for (int x : new int[] {34, 39}) {
         column(c, x, 0, -45, 3);
         column(c, x, 0, -35, 3);
      }
      for (int x = -13; x <= -8; x++) {
         for (int z = -46; z <= -41; z++) {
            if (Math.hypot(x - TANK[0], z - TANK[2]) < 2.6) {
               for (int y = -8; y < -5; y++) {
                  wall(c, x, y, z);
               }
            }
         }
      }
      column(c, TANK[0] + 3.4, -8, TANK[2] + 1.7, 2);
      column(c, TANK[0], -8, CASKS_Z, 3);
      for (int x = -2; x <= 2; x++) {
         for (int z = -2; z <= 2; z++) {
            for (int y = 0; y < 3; y++) {
               if (y == 0 || Math.max(Math.abs(x), Math.abs(z)) < 2) {
                  wall(c, (int)SCALE[0] + x, y, (int)SCALE[2] + z);
               }
            }
         }
      }
      column(c, SCALE[0] - 3, 0, SCALE[2], 6);
      for (int z = -8; z <= -7; z++) {
         wall(c, 0, 0, z);
         wall(c, 0, 1, z);
      }
      for (double[] e : SHELLS) {
         column(c, e[0], 0, e[1], 1);
      }
      for (Light l : ROW) {
         lamp(c, row, l.x, l.y, l.z, l.level, l.when);
         if (l.kind == STAND) {
            column(c, l.x, l.y - 2.75, l.z, 2);
         }
      }
      for (double[] a : ALWAYS) {
         lamp(c, null, a[0], a[1] + 2.75, a[2], 13, 0);
         column(c, a[0], a[1], a[2], 2);
      }
      // the heart lamp's light, and the violet in tank and stumps
      for (int k = 0; k < 4; k++) {
         lamp(c, row, HEART[0] + (k < 2 ? k * 4 - 2 : 0), HEART[1] - 1, HEART[2] + (k < 2 ? 0 : k * 4 - 10), 15, 144);
      }
      lamp(c, null, 33, 4, -33, 8, 0);
      lamp(c, null, -33, 4, -47, 8, 0);
      lamp(c, null, TANK[0], -4, TANK[2], 8, 0);
   }

   public static final double CASKS_Z = -47.4;

   private static void wall(FloorCanvas c, int x, int y, int z) {
      if (c.empty(x, y, z)) {
         c.set(x, y, z, Sculpt.WALL);
      }
   }

   private static void column(FloorCanvas c, double x, double y, double z, int high) {
      for (int k = 0; k < high; k++) {
         wall(c, (int)Math.round(x), (int)Math.round(y) + k, (int)Math.round(z));
      }
   }

   private static void lamp(FloorCanvas c, List<Floor13Ground.Lamp> row, double x, double y, double z, int level, int when) {
      int bx = (int)Math.round(x), by = (int)Math.floor(y), bz = (int)Math.round(z);
      for (int k = 0; k < 7; k++) {
         int px = bx + (k == 1 ? 1 : k == 2 ? -1 : 0), py = by + (k == 5 ? 1 : k == 6 ? -1 : 0), pz = bz + (k == 3 ? 1 : k == 4 ? -1 : 0);
         if (c.empty(px, py, pz)) {
            c.set(px, py, pz, Floor13Ground.light(row == null ? level : Floor13Ground.DARK));
            if (row != null) {
               row.add(new Floor13Ground.Lamp(px, py, pz, level, when));
            }
            return;
         }
      }
   }
}
