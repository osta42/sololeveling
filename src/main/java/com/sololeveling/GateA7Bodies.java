package com.sololeveling;

import static com.sololeveling.GateA7Shapes.*;
import static com.sololeveling.Sculpt.cross;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.sub;
import static com.sololeveling.Sculpt.v;

/** The crew of the Longreach and Thole, in sixteenths of a block, each looking to +z; -x is its right. Sections 7 and 11 of docs/gates/a7-sky-whalers.md. */
final class GateA7Bodies {
   private static final Sculpt.Mat FLAME = mat(Sculpt.GLOW, 3.4, 0, 0xffd27a), GLOVE = mat(Sculpt.CLOTH, 0, .2, 0x59422e, 0x4c3826), PAINTW = mat(Sculpt.PLANK, .02, .2, 0xb9b5a6, 0xa49f90, 0xc9c5b6), PAINTB = mat(Sculpt.PLANK, .02, .25, 0x34587e, 0x2b4b6d, 0x3f668f),
      OAKC = mat(Sculpt.PLANK, 0, .2, 0x8a6840, 0x7a5a36, 0x9a764c), GILT = mat(Sculpt.METAL, .02, .8, 0x9c7a34, 0x86682a), MOUTH = mat(Sculpt.ROCK, 0, 0, 0x08060a), HOTO = mat(Sculpt.GLOW, 2.8, 0, 0xff7a2a), PANE = mat(Sculpt.CRYSTAL, .5, .8, 0xe6b45c, 0xd8a44c);

   private GateA7Bodies() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "slicker" -> slicker(s);
         case "lampwing" -> lampwing(s);
         case "bight" -> bight(s);
         case "cooper" -> cooper(s);
         case "figurehead" -> figurehead(s);
         case "thole" -> thole(s);
         default -> {
         }
      }
   }

   private static String side(int d) {
      return d < 0 ? "R" : "L";
   }

   /** Cloth all round, from a ring above to a wider, torn one below; each strip its own bone, if it has a name. */
   private static void bell(SculptProps s, String bone, String parent, int n, double y0, double rx0, double rz0, double y1, double rx1, double rz1, double z, double thick, double torn, double open, int seed) {
      for (int i = 0; i < n; i++) {
         double a = Math.PI * 2 * i / n, c = Math.cos(a), t = Math.sin(a);
         if (t > open) {
            continue;
         }
         if (bone != null) {
            s.bone(bone + i, parent, v(c * rx0, y0, t * rz0 + z));
         }
         double wide = 2 * Math.PI * (rx1 + rz1) / 2 / n * 1.12;
         s.bar(v(c * rx0, y0, t * rz0 + z), v(c * rx1, y1 + torn * hash(i, seed, 9), t * rz1 + z), v(-t, 0, c), wide, thick, i % 3 == 0 ? OILE : OILC);
      }
   }

   /** A small cask. */
   private static void keg(SculptProps s, double x, double y, double z, double[] axis, double r, double l) {
      axis = norm(axis);
      double[] u = norm(cross(Math.abs(axis[1]) > .9 ? v(1, 0, 0) : v(0, 1, 0), axis)), q = cross(axis, u);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9, c = Math.cos(a), t = Math.sin(a);
         double[] out = v(u[0] * c + q[0] * t, u[1] * c + q[1] * t, u[2] * c + q[2] * t);
         for (int d = -1; d <= 1; d += 2) {
            s.bar(v(x + out[0] * r, y + out[1] * r, z + out[2] * r), v(x + out[0] * r * .8 + axis[0] * d * l / 2, y + out[1] * r * .8 + axis[1] * d * l / 2, z + out[2] * r * .8 + axis[2] * d * l / 2), cross(axis, out), r * .76, r * .16, i % 3 == 0 ? WOODD : WOODC);
         }
      }
      for (int d = -1; d <= 1; d += 2) {
         s.disc(v(x + axis[0] * d * l * .44, y + axis[1] * d * l * .44, z + axis[2] * d * l * .44), axis, r * .8, l * .05, 4, WOODD);
         s.ring(v(x + axis[0] * d * l * .3, y + axis[1] * d * l * .3, z + axis[2] * d * l * .3), axis, r * .98, r * .13, l * .09, 9, IRONW, 0);
      }
   }

   // ---------------------------------------------------------------- Slicker

   /** legL, legR; body with k0 to k11 (its skirts), flame, hat, armL with foreL, armR with foreR and hook. */
   private static void slicker(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "root", v(d * 2.8, 15, 0));
         s.limb(v(d * 2.8, 15, 0), v(d * 3.2, 4, 0), 3.6, OILE);
         s.box(d * 3.2 - 2.1, 0, -2.2, d * 3.2 + 2.1, 3, 4.4, OILC);
         s.ring(v(d * 3.1, 7.4, 0), v(0, 1, 0), 2.4, .7, 1.4, 8, ROPED, 0);
      }
      s.bone("body", "root", v(0, 15, 0));
      s.box(-4, 14, -2.6, 4, 27, 2.6, OILC);
      bell(s, null, null, 12, 27, 4.4, 3, 17, 5.8, 4.6, 0, .8, 0, 2, 1);
      bell(s, "k", "body", 12, 18, 5.6, 4.4, 6, 8, 7, 0, .7, 4, .9, 2);
      s.bone("body", "root", null);
      s.ring(v(0, 17.6, 0), v(0, 1, 0), 5.9, .8, 1.5, 12, ROPE, 0);
      s.bar(v(0, 26.4, 3.8), v(0, 17, 5), v(1, 0, 0), 1.6, .5, OILE);
      for (int i = 0; i < 3; i++) {
         s.disc(v(1.5, 19 + i * 2.8, 5.1 - i * .3), v(0, 0, 1), .55, .5, 4, IRONL);
      }
      // a collar that stands up round nothing
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10, c = Math.cos(a), t = Math.sin(a);
         if (t < .8) {
            s.bar(v(c * 3.2, 26.4, t * 2.6), v(c * 4.2, 30.4 - t, t * 3.6), v(-t, 0, c), 2.7, .6, i % 2 == 0 ? OILC : OILE);
         }
      }
      s.disc(v(0, 27.4, 0), v(0, 1, 0), 3, .3, 6, MOUTH);
      s.bone("flame", "body", v(0, 27.6, .4));
      s.shard(v(0, 27.6, .4), v(0, 32, .4), 1.8, FLAME);
      s.shard(v(.7, 27.6, .7), v(1, 30.6, .8), 1, AMBER);
      s.bone("hat", "body", v(0, 31.6, -1));
      s.disc(v(0, 32.4, 0), norm(v(0, 1, .12)), 7.6, .9, 8, OILC);
      s.disc(v(0, 32.1, -3), norm(v(0, 1, .4)), 7.6, .8, 8, OILE);
      s.disc(v(0, 34.4, -.2), norm(v(0, 1, .1)), 4.2, 3.6, 7, OILC);
      s.disc(v(0, 36.6, -.3), norm(v(0, 1, .1)), 3, 1.4, 6, OILE);
      s.ring(v(0, 33.2, -.1), norm(v(0, 1, .1)), 4.5, .4, .9, 12, ROPED, 0);
      for (int d = -1; d <= 1; d += 2) {
         String w = side(d);
         s.bone("arm" + w, "body", v(d * 5, 25.4, 0));
         s.limb(v(d * 4.4, 25.6, 0), v(d * 7.4, 18.4, 1.2), 3.8, OILC);
         s.bone("fore" + w, "arm" + w, v(d * 7.4, 18.4, 1.2));
         s.limb(v(d * 7.4, 18.6, 1), v(d * 5.6, 15.6, 8), 3.6, OILE);
         s.ring(v(d * 5.8, 15.9, 7.2), norm(v(d * -.2, -.3, .8)), 2.1, .5, 1.2, 8, OILC, 0);
         s.box(d * 5.4 - 1.4, 13.9, 7.6, d * 5.4 + 1.4, 16.7, 10.4, GLOVE);
      }
      s.bone("hook", "foreR", v(-5.4, 15.3, 9));
      s.limb(v(-5.4, 15.3, -15), v(-5.4, 15.3, 30), 1.1, WOODC);
      for (int i = 0; i < 3; i++) {
         s.ring(v(-5.4, 15.3, 24 + i * 1.8), v(0, 0, 1), .9, .5, .9, 6, ROPE, 0);
      }
      s.limb(v(-5.4, 15.3, 29), v(-5.4, 15.3, 34), .9, IRONL);
      s.shard(v(-5.4, 15.3, 33), v(-5.4, 15.3, 38), 1.5, IRONL);
      s.limb(v(-5.4, 15.3, 32), v(-5.4, 12.4, 34), .9, IRONL);
      s.limb(v(-5.4, 12.5, 34), v(-5.4, 11.4, 31), .9, IRONL);
      s.shard(v(-5.4, 11.6, 31.4), v(-5.4, 12.6, 28.4), .9, IRONL);
   }

   // ---------------------------------------------------------------- Lampwing

   /** body with lamp, glass, ring, wL (tL), wR (tR). */
   private static void lampwing(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("body", "root", v(0, 7, 0));
      s.disc(v(0, 1.4, 0), v(0, 1, 0), 3.6, 1.2, 4, IRONW);
      s.disc(v(0, 2.4, 0), v(0, 1, 0), 3, 1, 4, IRONL);
      s.disc(v(0, 10.4, 0), v(0, 1, 0), 3.8, 1, 4, IRONW);
      s.disc(v(0, 11.6, 0), v(0, 1, 0), 2.6, 1.6, 4, IRONW);
      s.disc(v(0, 12.9, 0), v(0, 1, 0), 1.4, 1.2, 4, IRONL);
      for (int i = 0; i < 4; i++) {
         double a = Math.PI / 4 + i * Math.PI / 2;
         s.limb(v(Math.cos(a) * 3.2, 2, Math.sin(a) * 3.2), v(Math.cos(a) * 3.2, 10.4, Math.sin(a) * 3.2), .7, IRONW);
      }
      s.bone("lamp", "body", v(0, 3, 0));
      s.shard(v(0, 2.8, 0), v(0, 9.6, 0), 2.4, FLAME);
      s.shard(v(.6, 2.8, .5), v(1.2, 7, .6), 1.4, AMBER);
      s.bone("glass", "body", v(0, 6, 0));
      for (int i = 0; i < 4; i++) {
         double a = i * Math.PI / 2;
         // thin bars of old glass; the flame shows between them
         s.limb(v(Math.cos(a) * 2.8, 3, Math.sin(a) * 2.8), v(Math.cos(a) * 2.8, 10, Math.sin(a) * 2.8), .5, PANE);
      }
      s.bone("ring", "body", v(0, 13, 0));
      s.ring(v(0, 15.2, .6), v(0, .2, 1), 2.5, .5, .5, 12, IRONL, 0);
      for (int d = -1; d <= 1; d += 2) {
         String w = side(d);
         double[] a = v(d * 2.6, 10.4, 0), b = v(d * 9.4, 13, -1.2), c = v(d * 17, 9.6, -3.4);
         s.bone("w" + w, "body", a);
         s.limb(a, b, .8, WOODD);
         s.bar(v(d * 3, 8.6, -.4), v(d * 9.2, 9.6, -1.4), v(0, 1, .1), 6.4, .4, SAIL);
         s.limb(v(d * 3, 5.6, -.3), v(d * 9.2, 6, -1.5), .4, ROPED);
         s.bone("t" + w, "w" + w, b);
         s.limb(b, c, .7, WOODD);
         s.bar(v(d * 9.2, 9.8, -1.4), v(d * 13.4, 8.6, -2.4), v(0, 1, .1), 6.2, .35, SAIL);
         s.bar(v(d * 13, 8.8, -2.3), v(d * 16.6, 7.8, -3.3), v(0, 1, .1), 3.6, .35, OILE);
         s.limb(b, v(d * 11, 5.4, -2), .4, ROPED);
         s.limb(b, v(d * 14.4, 6.2, -2.8), .4, ROPED);
      }
   }

   // ---------------------------------------------------------------- Bight

   /** c0 to c5 the coil; n0 to n8 the raised end, each hung from the last, with hook; hump: what goes under the planks. */
   private static void bight(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("coil", "root", v(0, 0, 0));
      for (int i = 0; i < 6; i++) {
         s.bone("c" + i, "coil", v(0, 1.4 + i * 2.3, 0));
         double r = 8.6 - .55 * i + .8 * hash(i, 3, 51);
         s.ring(v(.5 * Math.sin(i * 2.1), 1.4 + i * 2.3, .5 * Math.cos(i * 1.7)), norm(v(.1 * Math.sin(i * 1.3), 1, .1 * Math.cos(i * 2.2))), r, 2.7, 2.5, 16, i % 2 == 0 ? ROPE : ROPED, 0);
         s.ring(v(0, 1.4 + i * 2.3, 0), v(0, 1, 0), r - 2.8, 2.4, 2.4, 11, i % 2 == 0 ? ROPED : ROPE, 0);
      }
      double y = 13, z = -2;
      for (int i = 0; i < 9; i++) {
         double th = 3.4 - i * .17;
         s.bone("n" + i, i == 0 ? "coil" : "n" + (i - 1), v(0, y, z));
         s.limb(v(0, y - .4, z), v(0, y + 3.5, z), th, i % 2 == 0 ? ROPE : ROPED);
         s.ring(v(0, y + 1.6, z), norm(v(.3, 1, 0)), th * .56, .6, .9, 7, i % 2 == 0 ? ROPED : ROPE, 0);
         y += 3.1;
      }
      s.bone("hook", "n8", v(0, y, z));
      s.ring(v(0, y + 1.2, z), v(1, 0, 0), 1.6, .8, .9, 9, IRONL, 0);
      s.limb(v(0, y + 2.4, z), v(0, y + 7.6, z), 1.3, IRONL);
      s.limb(v(0, y + 7.4, z), v(0, y + 9.2, z + 3), 1.3, IRONL);
      s.limb(v(0, y + 9, z + 2.8), v(0, y + 7, z + 5.6), 1.2, IRONL);
      s.shard(v(0, y + 7.4, z + 5.4), v(0, y + 3.4, z + 5.2), 1.5, IRONL);
      s.bone("hump", "root", v(0, 0, 0));
      for (int i = 0; i < 4; i++) {
         s.ring(v(0, -3.4 + (i == 1 || i == 2 ? 1.4 : 0), -7 + i * 4.6), norm(v(.35, 0, 1)), 6, 2.6, 2.6, 14, i % 2 == 0 ? ROPE : ROPED, 0);
      }
   }

   // ---------------------------------------------------------------- the Cooper

   /** body (belly) with chest, head, hoop, bung; armL (foreL), armR (foreR, mallet); legL, legR; roll: himself as one barrel. */
   private static void cooper(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "root", v(d * 8, 22, 0));
         keg(s, d * 8.6, 14.6, 0, v(0, 1, 0), 5.4, 14);
         s.box(d * 9 - 4.6, 0, -5, d * 9 + 4.6, 5, 9, OILC);
         s.box(d * 9 - 3.8, 4.6, -4, d * 9 + 3.8, 8, 5, OILE);
      }
      s.bone("body", "root", v(0, 24, 0));
      cask(s, 0, 33, 0, v(0, 1, 0), 15.5, 28);
      s.bone("bung", "body", v(0, 34, 14));
      s.ring(v(0, 34, 16), v(0, 0, 1), 3.4, 1.4, 1.2, 10, IRONL, 0);
      s.disc(v(0, 34, 15.4), v(0, 0, 1), 2.8, .6, 6, MOUTH);
      s.shard(v(0, 32, 16), v(0, 37.4, 16.4), 2, FLAME);
      s.bone("hoop", "body", v(0, 40, 0));
      s.ring(v(0, 40, 0), norm(v(.12, 1, .05)), 16.8, 1, 2.2, 20, IRONL, 0);
      s.bone("chest", "body", v(0, 46, 0));
      keg(s, -7, 53, 0, v(.18, 1, 0), 8.4, 17);
      keg(s, 7, 53, 0, v(-.18, 1, 0), 8.4, 17);
      // the coat that was never cut for him
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12, c = Math.cos(a), t = Math.sin(a);
         if (t < .7) {
            s.bar(v(c * 9, 62, t * 6), v(c * 16.6, 47 + 3 * hash(i, 1, 52), t * 11), v(-t, 0, c), 8.8, 1, i % 3 == 0 ? OILE : OILC);
            s.bar(v(c * 16.4, 48, t * 11), v(c * 17.6, 36 + 7 * hash(i, 2, 52), t * 16.6), v(-t, 0, c), 8, .9, i % 2 == 0 ? OILC : OILE);
         }
      }
      s.ring(v(0, 47, 0), norm(v(.05, 1, -.08)), 17.4, 1.6, 2, 18, ROPE, 0);
      s.bone("head", "chest", v(0, 61, 1));
      keg(s, 0, 65, 1.4, v(0, 1, 0), 4.6, 9);
      s.box(-3.2, 65, 5.4, -1.2, 66.6, 6.4, FLAME);
      s.box(1.2, 65, 5.4, 3.2, 66.6, 6.4, FLAME);
      s.disc(v(0, 70, 1), norm(v(0, 1, .14)), 10, 1.4, 8, OILC);
      s.disc(v(0, 69.6, -2.6), norm(v(0, 1, .4)), 10, 1.2, 8, OILE);
      s.disc(v(0, 73, .8), norm(v(0, 1, .12)), 6, 5, 7, OILC);
      for (int d = -1; d <= 1; d += 2) {
         String w = side(d);
         s.bone("arm" + w, "chest", v(d * 15, 58, 0));
         keg(s, d * 18, 57, 0, v(d * .5, 1, 0), 6.4, 11);
         s.limb(v(d * 18, 54, 0), v(d * 22, 43, 2), 5.6, OILE);
         s.bone("fore" + w, "arm" + w, v(d * 22, 43, 2));
         keg(s, d * 22.4, 38, 5, v(0, -1, .7), 5, 13);
         s.box(d * 22.4 - 4, 28.4, 8, d * 22.4 + 4, 35, 15, GLOVE);
      }
      s.bone("mallet", "foreR", v(-22.4, 32, 12));
      s.limb(v(-22.4, 32, -6), v(-22.4, 32, 42), 2.8, WOODD);
      s.box(-28.4, 25, 36, -16.4, 39, 52, WOODC);
      s.box(-29, 24.4, 37.6, -15.8, 39.6, 40.4, IRONW);
      s.box(-29, 24.4, 47.6, -15.8, 39.6, 50.4, IRONW);
      s.box(-28.8, 24.6, 51.8, -16, 39.4, 52.8, WOODD);
      s.bone("roll", "root", v(0, 21, 0));
      cask(s, 0, 21, 0, v(1, 0, 0), 21, 44);
      s.ring(v(0, 21, 0), v(1, 0, 0), 21.8, 1.4, 3, 20, IRONL, 0);
      s.disc(v(21.6, 21, 0), v(1, 0, 0), 5, 1, 6, FLAME);
      s.bar(v(-18, 40, 9), v(18, 42, 3), v(0, 0, 1), 10, 1.6, OILC);
   }

   // ---------------------------------------------------------------- the Figurehead

   /** t0 to t3: the stem she stands on, from the foot up; body with armL, armR, head (jaw), h0 to h8 her hair, g0 to g9 her gown. */
   private static void figurehead(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      double[][] stem = {{0, 2, 16, 7}, {0, 2.4, 6, 9}, {0, 5, -3, 10}, {0, 13, -7, 10}, {0, 24, -4, 9}};
      s.bone("stem", "root", v(0, 0, 0));
      for (int i = 0; i + 1 < stem.length; i++) {
         s.bone("t" + i, "stem", v(0, stem[i][1], stem[i][2]));
         double[] a = v(0, stem[i][1], stem[i][2]), b = v(0, stem[i + 1][1], stem[i + 1][2]);
         s.bar(a, b, v(1, 0, 0), stem[i][3] * .7, stem[i + 1][3], i % 2 == 0 ? HULL : HULLT);
         for (int d = -1; d <= 1; d += 2) {
            s.bar(v(d * stem[i][3] * .37, a[1] + .6, a[2]), v(d * stem[i + 1][3] * .37, b[1] + .6, b[2]), v(0, 1, 0), 2.2, .9, GILT);
         }
      }
      s.shard(v(0, 2, 15), v(0, 7, 23), 4.6, HULLT);
      s.disc(v(0, 7, 21), v(1, 0, 0), 2.8, 3.4, 6, GILT);
      s.bone("body", "root", v(0, 22, -4));
      s.limb(v(0, 22, -4), v(0, 34, -1), 10, PAINTW);
      s.limb(v(0, 33, -1), v(0, 42, 1), 7.4, PAINTW);
      s.bar(v(0, 41, 1), v(0, 51, 1.6), v(1, 0, 0), 12.6, 7.4, PAINTW);
      s.disc(v(0, 38.6, 0), v(0, 1, 0), 4.6, 2.4, 7, GILT);
      s.box(-5.6, 44, 4, 5.6, 49.6, 6.4, PAINTB);
      s.bar(v(0, 50.6, 5), v(0, 40, 4.6), v(1, 0, 0), 2.2, 1.4, GILT);
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10, c = Math.cos(a), t = Math.sin(a);
         double[] p = v(c * 5, 36, t * 4 - .6), q = v(c * 9, 22 + 2 * hash(i, 1, 53), t * 7 - 5 - 2 * Math.max(0, -t)), e = v(c * 11.5, 9 + 5 * hash(i, 2, 53) - 3 * t, t * 7 - 14 - 9 * Math.max(0, -t));
         s.bone("g" + i, "body", p);
         s.bar(p, q, v(-t, 0, c), 6.4, 1.6, i % 3 == 0 ? PAINTB : i % 3 == 1 ? PAINTW : OAKC);
         if (t < .5) {
            s.bar(q, e, v(-t, 0, c), 7, 1.4, i % 3 == 0 ? PAINTB : i % 3 == 1 ? OAKC : PAINTW);
         }
      }
      s.bone("head", "body", v(0, 51, 2));
      s.limb(v(0, 50, 1.6), v(0, 55.4, 2.6), 4, PAINTW);
      s.box(-3.7, 55, -1, 3.7, 64.6, 6, PAINTW);
      s.box(-3, 53.8, .6, 3, 55.4, 5.8, OAKC);
      s.bar(v(0, 61.6, 6), v(0, 58.6, 7.4), v(1, 0, 0), 1.5, 1.4, OAKC);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 1.9 - 1, 60.2, 5.7, d * 1.9 + 1, 61.6, 6.4, MOUTH);
         s.box(d * 1.9 - .4, 60.6, 6.2, d * 1.9 + .4, 61.2, 6.6, VIOL);
         s.bar(v(d * .8, 62.4, 6.2), v(d * 3.3, 62.8, 5.6), v(0, 1, 0), .7, .7, OAKC);
      }
      s.box(-1.5, 55.8, 5.6, 1.5, 58, 6.5, MOUTH);
      s.bone("jaw", "head", v(0, 56, 3));
      s.box(-2, 54.6, 4.4, 2, 55.8, 6.7, PAINTW);
      s.ring(v(0, 64, 2), norm(v(0, 1, -.1)), 4.4, 1.2, 1.8, 12, GILT, 0);
      for (int i = 0; i < 9; i++) {
         double x = -4 + i;
         double[] a = v(x, 64.6 - Math.abs(x) * .4, 1.4 - Math.abs(x) * .3), b = v(x * 1.6, 58 - Math.abs(x) * .7, -9 - hash(i, 4, 53) * 2), c = v(x * 2.3 + 2 * Math.sin(i * 2), 47 - 4 * hash(i, 5, 53), -17 - 5 * hash(i, 6, 53));
         s.bone("h" + i, "head", a);
         s.limb(a, b, 2.6, i % 2 == 0 ? OAKC : WOODC);
         s.limb(b, c, 2.2, i % 2 == 0 ? OAKC : WOODC);
         s.disc(c, v(1, 0, 0), 1.9, 1.8, 5, WOODC);
      }
      for (int d = -1; d <= 1; d += 2) {
         String w = side(d);
         s.bone("arm" + w, "body", v(d * 6.4, 49, 1.4));
         s.limb(v(d * 6.4, 49.4, 1.4), v(d * 9.4, 41.6, 4), 3.8, PAINTB);
         s.bone("fore" + w, "arm" + w, v(d * 9.4, 41.6, 4));
         s.limb(v(d * 9.4, 41.4, 4), v(d * -1.6, 46 + d * .7, 8 + d * .5), 3.2, PAINTW);
         s.box(d * -2.4 - 1.8, 45 + d * .7, 6.8 + d * .5, d * -2.4 + 1.8, 48.4 + d * .7, 8.8 + d * .5, PAINTW);
      }
   }

   // ---------------------------------------------------------------- Thole

   static final double SCALE = 1.13;

   /**
    * legL, legR (bootL, bootR); body with k0 to k17 (the coat), torso (rope, cape p0 to p13, i0 to i6 on his back), head (hat, b0 to b8), armI
    * with foreI and iron, armL with foreL, ringed belt; and in the open: cast (an iron on its way, with its line), sling, sweep (the
    * chain held short).
    */
   private static void thole(SculptProps s) {
      s.at(0, 0, 0, 0, SCALE);
      for (int d = -1; d <= 1; d += 2) {
         String w = side(d);
         s.bone("leg" + w, "root", v(d * 8, 42, 0));
         s.limb(v(d * 8, 42, 0), v(d * 12.6, 20, 2.6), 9, OILC);
         s.bone("boot" + w, "leg" + w, v(d * 12.6, 21, 2.6));
         s.limb(v(d * 12.6, 21, 2.6), v(d * 14.6, 3, 1), 8.4, OILE);
         s.box(d * 14.6 - 5.4, 0, -5, d * 14.6 + 5.4, 6, 9.6, OILC);
         s.ring(v(d * 13.6, 18, 2.4), v(0, 1, 0), 5.6, 1.4, 2.4, 10, ROPED, 0);
      }
      s.bone("body", "root", v(0, 44, 0));
      for (int i = 0; i < 18; i++) {
         double a = Math.PI * 2 * i / 18, c = Math.cos(a), t = Math.sin(a);
         if (t > .82) {
            continue;
         }
         double[] w = v(-t, 0, c);
         double out = 1 + .22 * hash(i, 1, 9), low = 9 + 11 * hash(i, 2, 9);
         s.bone("body", "root", null);
         s.bar(v(c * 13, 66, t * 9 - 1), v(c * 17, 40, t * 13 - 2), w, 6.6, 1.6, OILC);
         s.bone("k" + i, "body", v(c * 17, 41, t * 13 - 2));
         s.bar(v(c * 17, 41, t * 13 - 2), v(c * 22 * out, low, t * 19 * out - 3), w, 7.6, 1.4, i % 3 == 0 ? OILE : OILC);
      }
      s.bone("body", "root", null);
      // the belt, the great ring the chain goes to, and a lamp
      s.ring(v(0, 47, -1), v(0, 1, 0), 18.6, 2, 5, 20, ROPED, 0);
      s.ring(v(15, 46, 10), norm(v(.8, 0, .6)), 5.4, 2.2, 2.2, 12, IRONL, 0);
      s.bone("lamp", "body", v(-15, 47, 15));
      s.box(-18, 36, 14, -12, 44, 20, AMBER);
      s.box(-19, 44, 13, -11, 46, 21, IRONW);
      s.box(-19, 34, 13, -11, 36, 21, IRONW);
      s.bone("torso", "body", v(0, 54, 0));
      s.box(-13, 52, -9, 13, 84, 8, OILC);
      s.box(-17, 78, -10, 17, 91, 8, OILC);
      s.bar(v(0, 88, 9), v(0, 46, 11), v(1, 0, 0), 4, 1.2, OILE);
      for (int i = 0; i < 5; i++) {
         s.disc(v(-3.4, 50 + i * 7.5, 11.4 - i * .4), v(0, 0, 1), 1.3, 1, 5, IRONL);
      }
      for (int i = 0; i < 5; i++) {
         s.ring(v(0, 62 + i * 4.4, -1), norm(v(-.34, 1, .12)), 16.4 + i * .5, 2, 2.4, 20, i % 2 == 0 ? ROPE : ROPED, 0);
      }
      for (int i = 0; i < 14; i++) {
         double a = Math.PI * 2 * i / 14, c = Math.cos(a), t = Math.sin(a);
         s.bone("p" + i, "torso", v(c * 9, 93, t * 6 - 1));
         s.bar(v(c * 9, 93, t * 6 - 1), v(c * 23, 77 + 3 * hash(i, 4, 4), t * 14 - 1), v(-t, 0, c), 9.4, 1.5, i % 2 == 0 ? OILC : OILE);
      }
      for (int i = 0; i < 7; i++) {
         double a = Math.toRadians(-54 + i * 18), l = 66 + 8 * Math.cos(a * 2) + 6 * hash(i, 5, 5);
         double[] p = v(Math.sin(a) * 6, 62, -12 - i % 2 * 2), q = v(Math.sin(a) * l, 62 + Math.cos(a) * l, -20 - i % 2 * 3), n = norm(sub(q, p)), sd = norm(cross(n, v(0, 0, 1)));
         s.bone("i" + i, "torso", p);
         s.limb(p, q, 1.9, HULLT);
         s.shard(q, v(q[0] + n[0] * 13, q[1] + n[1] * 13, q[2] + n[2] * 13), 4.4, IRONL);
         for (int e = -1; e <= 1; e += 2) {
            s.limb(v(q[0] + n[0] * 5, q[1] + n[1] * 5, q[2] + n[2] * 5), v(q[0] + e * sd[0] * 5 - n[0] * 2, q[1] + e * sd[1] * 5 - n[1] * 2, q[2] + n[2]), 1.3, IRONL);
         }
         s.ring(mix(p, q, .9), n, 1.7, 1, 3, 6, ROPE, 0);
      }
      s.bone("head", "torso", v(0, 92, 0));
      s.box(-6, 91, -5, 6, 105, 6, HANDC);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 2.9 - 1.3, 99.6, 5.8, d * 2.9 + 1.3, 101.6, 6.9, HOTG);
         s.bar(v(d, 102.2, 7), v(d * 6, 103.6, 6.4), v(0, 1, 0), 1.6, 1.6, BEARD);
         for (int i = 0; i < 4; i++) {
            // the grey hair under the hat
            s.tube(v(d * 5.6, 104.6 - i * .6, 3 - i * 3), v(d * (8.6 + i * .5), 88 - i * 1.4, 1 - i * 3.4), -.6, 2.2, BEARD);
         }
      }
      for (int i = 0; i < 5; i++) {
         s.bar(v(-5 + i * 2.5, 106.4, 4.6), v(-5.6 + i * 2.8, 103, -7), v(1, 0, 0), 2.8, 1.8, BEARD);
      }
      s.bar(v(0, 101, 6.4), v(0, 96.4, 8.6), v(1, 0, 0), 2.6, 2.4, HANDC);
      s.box(-3.2, 95.2, 5.4, 3.2, 96, 6.6, MOUTH);
      for (int i = 0; i < 9; i++) {
         double x = -7.2 + i * 1.8, l = 27 - Math.abs(i - 4) * 3.4;
         double[] from = v(x * .9, 97 - .2 * Math.abs(i - 4), 6.6), to = v(x * .62, 97 - l, 12.6 + i % 2);
         s.bone("b" + i, "head", from);
         s.tube(from, to, -.8, 2.3, i % 3 == 1 ? ROPE : BEARD);
         if (i % 2 == 0) {
            s.ring(v(x * .7, 97 - l * .7, 11.4), v(0, 1, 0), 1.7, .7, 1.2, 6, IRONL, 0);
         }
      }
      s.bone("hat", "head", v(0, 106, -1));
      s.disc(v(0, 107, -1), norm(v(0, 1, .10)), 16, 1.8, 9, OILC);
      s.disc(v(0, 106, -6), norm(v(0, 1, .34)), 17, 1.6, 9, OILE);
      double[][] crown = {{10, 0}, {9.4, 5}, {7.6, 9}, {3.4, 11.4}, {0, 12}};
      for (int i = 0; i + 1 < crown.length; i++) {
         for (int k = 0; k < 12; k++) {
            double a = Math.PI * 2 * k / 12, c = Math.cos(a), t = Math.sin(a);
            s.bar(v(c * crown[i][0], 107 + crown[i][1], t * crown[i][0] - 1), v(c * crown[i + 1][0], 107 + crown[i + 1][1], t * crown[i + 1][0] - 1), v(-t, 0, c), Math.PI * 2 * crown[i][0] / 12 * 1.06, 1.6, OILC);
         }
      }
      s.ring(v(0, 109, -1), v(0, 1, 0), 10.4, .8, 2, 14, ROPED, 0);
      // the arm with the iron: made hanging, the iron upright in its hand
      s.bone("armI", "torso", v(-17, 86, -1));
      s.limb(v(-16, 87, -1), v(-26, 70, 0), 9, OILC);
      s.bone("foreI", "armI", v(-26, 70, 0));
      s.limb(v(-26, 71, 0), v(-29, 54, 9), 7.6, OILE);
      s.box(-33, 47, 6, -25, 55, 15, HANDC);
      s.bone("iron", "foreI", v(-29, 51, 11));
      GateA7Shapes.iron(s, v(-29, 2, 11), v(-29, 124, 11), 15);
      s.bone("edge", "iron", v(-29, 51, 11));
      s.limb(v(-30.6, 78, 11), v(-30.6, 118, 11), .7, HOTO);
      // the arm that has not let go
      s.bone("armL", "torso", v(17, 86, -1));
      s.limb(v(16, 87, -1), v(27, 70, 3), 9, OILC);
      s.bone("foreL", "armL", v(27, 71, 3));
      s.limb(v(27, 72, 3), v(29, 57, 13), 7.6, OILE);
      s.bone("fist", "foreL", v(29.4, 54, 14));
      s.box(25, 49, 9, 34, 58, 19, HANDC);
      for (int i = 0; i < 6; i++) {
         s.ring(v(29.4, 50 + i * 1.7, 14), norm(v(.1 * (i % 3 - 1), 1, .2)), 6.8, 1.6, 1.8, 10, i % 2 == 0 ? ROPE : BEARD, 0);
      }
      s.bone("end", "fist", v(30, 49, 15));
      s.tube(v(30, 50, 15), v(33, 30, 13), 1.5, 1.6, ROPE);
      // ---- what flies and swings, in blocks and along z
      s.blocksAt(0, 0, 0, 0);
      s.bone("cast", "root", v(0, 1.5, 0));
      GateA7Shapes.iron(s, v(0, 1.5, -4.4), v(0, 1.5, 4), 1.5);
      s.bone("line", "root", v(0, 1.5, 0));
      s.box(-.06, 1.44, 0, .06, 1.56, 1, ROPE);
      s.bone("hot", "root", v(0, 1.5, 0));
      s.box(-.09, 1.41, 0, .09, 1.59, 1, HOTO);
      s.bone("loop", "root", v(0, 9.6, 0));
      s.ring(v(0, 9.6, 0), v(.1, 1, 0), 2.6, .16, .16, 18, ROPE, 0);
      s.bone("sweep", "root", v(0, 1.0, 0));
      for (int i = 0; i < 12; i++) {
         double z = 1.6 + i * 1.0;
         boolean flat = i % 2 == 0;
         for (int d = -1; d <= 1; d += 2) {
            double x = flat ? d * .3 : 0, y = flat ? 1.0 : 1.0 + d * .3;
            s.box(x - .1, y - .1, z - .1, x + .1, y + .1, z + 1.1, i % 3 == 0 ? IRONW : IRONL);
            double e = d < 0 ? z - .1 : z + 1.1;
            s.box(flat ? -.3 : -.1, flat ? .9 : .7, e - .1, flat ? .3 : .1, flat ? 1.1 : 1.3, e + .1, IRONL);
         }
      }
      s.bone("trail", "sweep", v(0, 1, 0));
      for (int k = 1; k <= 7; k++) {
         double a = Math.toRadians(k * 3.4), b = Math.toRadians(k * 3.4 + 3.4);
         for (double r : new double[]{12.6, 8}) {
            s.limb(v(-Math.sin(a) * r, 1, Math.cos(a) * r), v(-Math.sin(b) * r, 1, Math.cos(b) * r), .24 - k * .03, HOTO);
         }
      }
   }
}
