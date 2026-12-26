package com.sololeveling;

import static com.sololeveling.GateD5Shapes.*;
import static com.sololeveling.Sculpt.cross;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.sub;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/**
 * The bodies of the court: the Tipstaff, the Pleader, the Jury and the Crow Judge. Feet at 0, faces to +z, 16 units to a
 * block; L is the side of +x.
 */
final class GateD5Bodies {
   private static final Mat INK = mat(Sculpt.CLOTH, 0, .6, 0x14101a, 0x0e0b12), SHANK = mat(Sculpt.CLOTH, 0, .2, 0x504b46, 0x45413c, 0x5c5650), ROBE = mat(Sculpt.CLOTH, 0, .16, 0x191a21, 0x131419, 0x21232c), ROBED = mat(Sculpt.CLOTH, 0, .1, 0x2a2b33, 0x23242b, 0x33353e);

   private GateD5Bodies() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "tipstaff" -> tipstaff(s);
         case "pleader" -> pleader(s);
         case "jury" -> jury(s);
         case "judge" -> judge(s);
         default -> {
         }
      }
   }

   private static String side(int d) {
      return d > 0 ? "L" : "R";
   }

   private static void foot(Sculpt s, double x, double y, double z, double k, Mat m) {
      for (int i = -1; i <= 1; i++) {
         s.limb(v(x, y + 1 * k, z), v(x + i * 2.2 * k, y + .5 * k, z + 4.4 * k), 1.1 * k, m);
         s.shard(v(x + i * 2.2 * k, y + .7 * k, z + 4 * k), v(x + i * 2.6 * k, y, z + 6.4 * k), .8 * k, BEAKG);
      }
      s.limb(v(x, y + 1 * k, z), v(x, y + .5 * k, z - 3.2 * k), 1 * k, m);
   }

   // ---------------------------------------------------------------- the Tipstaff

   private static void tipstaff(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("body", "root", v(0, 15, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "root", v(d * 2.6, 16, -1));
         s.limb(v(d * 2.6, 17, -1), v(d * 2.9, 9, 1), 2.2, CROWB);
         s.bone("shin" + side(d), "leg" + side(d), v(d * 2.9, 9, 1));
         s.limb(v(d * 2.9, 9.6, 1), v(d * 3, 1, -1), 1.2, SHANK);
         foot(s, d * 3, 0, -1, .95, SHANK);
      }
      s.bone("body", "root", null);
      s.box(-4.4, 14, -4.6, 4.4, 30, 3.6, ROBE);
      s.box(-5, 13, -5, 5, 21, 3.4, ROBE);
      s.box(-5.2, 25, -4.4, 5.2, 30.6, 3.2, CROWB);
      // a coat of worn feathers, down to the knee
      s.bone("coat", "body", v(0, 22, 0));
      for (int r = 0; r < 4; r++) {
         for (int i = 0; i < 12; i++) {
            double a = Math.PI * 2 * (i + (r & 1) * .5) / 12, x = Math.sin(a), z = Math.cos(a), y = 27 - r * 4.4, w = 4.8 + r * .6, q = 4.2 + r * .55;
            if (z > .8 && r < 3) {
               continue;
            }
            s.bar(v(x * w, y, z * q - .6), v(x * (w + 1.3), y - 7 - 2 * hash(i, r, 5), z * (q + 1.5) - .6), v(z, 0, -x), 3, .7, hash(i, r, 6) > .5 ? ROBE : hash(i, r, 7) > .5 ? ROBED : CROWS);
         }
      }
      // buttons down the front, a belt of cord, a bunch of small bells
      s.bone("body", "root", null);
      for (int i = 0; i < 4; i++) {
         s.box(-.6, 16 + i * 2.8, 3.6, .6, 17.1 + i * 2.8, 4.4, i == 2 ? BRASSD : SHINY);
      }
      s.box(-5.4, 20.4, -5.2, 5.4, 21.4, 4, HURDLED);
      s.bone("bells", "body", v(4.8, 20.6, 2));
      for (int i = 0; i < 3; i++) {
         s.limb(v(4.8, 20.6, 2), v(5.4 + i * .5, 17.4 - i * .8, 2.6 - i * 1.2), .35, HURDLED);
         s.box(4.8 + i * .5, 16 - i * .8, 2 - i * 1.2, 6.2 + i * .5, 17.4 - i * .8, 3.4 - i * 1.2, SHINY);
      }
      // the neck, a collar of white paper, the head of a rook
      s.bone("neck", "body", v(0, 30, 0));
      s.limb(v(0, 29.4, -.4), v(0, 34.6, 1.6), 4.6, CROWB);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12;
         s.bar(v(Math.sin(a) * 2.4, 31, Math.cos(a) * 2.4 + .3), v(Math.sin(a) * 5.4, 30.2 + (i & 1) * .9, Math.cos(a) * 5.2 + .5), v(Math.cos(a), 0, -Math.sin(a)), 2.7, .4, PAPER);
      }
      s.bone("head", "neck", v(0, 34.4, 1.6));
      s.box(-2.9, 33.6, -1.4, 2.9, 39, 4.8, CROWB);
      s.box(-2.4, 38.4, -.8, 2.4, 40, 3.6, CROWS);
      s.bar(v(0, 36.2, 4), v(0, 35, 9.4), v(1, 0, 0), 3, 3, BEAKP);
      s.bar(v(0, 35.4, 8.8), v(0, 32.8, 14.6), v(1, 0, 0), 2, 1.9, BEAKG);
      s.bone("jaw", "head", v(0, 34.4, 4));
      s.bar(v(0, 34.4, 4), v(0, 32.4, 12.6), v(1, 0, 0), 2, 1, BEAKG);
      s.bone("head", "neck", null);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 2.9 - .4, 36.4, 1.8, d * 2.9 + .4, 38, 3.6, INK);
         s.box(d * 3.1 - .4, 36.8, 2.2, d * 3.1 + .4, 37.7, 3.2, EYE);
         s.bar(v(d * 2.6, 39, -.6), v(d * 3.4, 36, -4.6), v(1, 0, 0), 1.8, .6, WOOLD);
         s.bar(v(d * 1.2, 39.4, -.8), v(d * 1.8, 36.6, -5), v(1, 0, 0), 1.8, .6, WOOLD);
      }
      // a flat hat with a seal on it
      s.box(-4, 39.6, -2.6, 4, 40.4, 5, ROBED);
      s.box(-2.5, 40.2, -1.4, 2.5, 42.4, 3.4, ROBED);
      s.box(-.9, 40.6, 3.2, .9, 42.2, 3.9, WAX);
      for (int d = -1; d <= 1; d += 2) {
         String q = side(d);
         double[] sh = v(d * 4.8, 28.6, -.4), el = v(d * 8.4, 22.6, 1.4), ha = v(d * 7, 21.4, 8.4);
         s.bone("arm" + q, "body", sh);
         s.limb(sh, el, 3, CROWB);
         for (int i = 0; i < 4; i++) {
            double[] p = mix(sh, el, i / 3.5);
            s.bar(p, v(p[0] + d * 1.4, p[1] - 7.4, p[2] - 1.6), v(0, 0, 1), 2.6, .6, i % 2 == 0 ? CROWS : CROWB);
         }
         s.bone("fore" + q, "arm" + q, el);
         s.limb(el, ha, 2.2, CROWB);
         for (int i = 0; i < 4; i++) {
            double[] p = mix(el, ha, i / 3.6);
            s.bar(p, v(p[0] + d * .8, p[1] - 6.4 + i * .9, p[2] - 1.4), v(0, 0, 1), 2.2, .6, i % 2 == 0 ? CROWB : CROWS);
         }
         for (int i = 0; i < 3; i++) {
            s.shard(ha, v(ha[0] - d * 1.3, ha[1] - 1 + i, ha[2] + 1.8), .8, BEAKG);
         }
      }
      // the crook, upright in the right hand; made along y so that the art can lay it forward
      s.bone("crook", "foreR", v(-7, 21.4, 9));
      s.bone("staff", "crook", v(-7, 21.4, 9));
      s.limb(v(-7, 1.4, 9), v(-7, 44, 9), 1.1, HURDLE);
      s.box(-7.9, 0, 8.1, -6.1, 3.4, 9.9, SHINY);
      s.shard(v(-7, 1, 9), v(-7, -2.4, 9), 1.4, SHINY);
      double[] last = v(-7, 43.6, 9);
      for (int i = 1; i <= 9; i++) {
         double a = Math.PI * 1.42 * i / 9;
         double[] n = v(-7, 43.6 + Math.sin(a) * 4.6, 9 + 4.6 - Math.cos(a) * 4.6);
         s.limb(last, n, 1.3 - i * .04, i > 7 ? SHINY : HURDLED);
         last = n;
      }
   }

   // ---------------------------------------------------------------- the Pleader

   private static void pleader(SculptProps s) {
      s.at(0, 0, 0, 0, 1.25);
      s.bone("body", "root", v(0, 7.4, 0));
      s.bar(v(0, 6, -5), v(0, 9.6, 5), v(1, 0, 0), 6.6, 6.4, CROWB);
      s.bar(v(0, 8, -4), v(0, 10.6, 3.6), v(1, 0, 0), 5, 5, CROWS);
      s.bone("tail", "body", v(0, 6.4, -5));
      for (int i = -2; i <= 2; i++) {
         s.bar(v(i * .8, 6.4 - Math.abs(i) * .2, -4.4), v(i * 1.7, 4 - Math.abs(i) * .2, -13 + Math.abs(i)), v(1, 0, 0), 1.9, .5, i % 2 == 0 ? CROWB : CROWS);
      }
      for (int d = -1; d <= 1; d += 2) {
         String q = side(d);
         s.bone("leg" + q, "body", v(d * 1.9, 5, .6));
         s.limb(v(d * 1.9, 6, .4), v(d * 2.1, 1, 1), .9, SHANK);
         foot(s, d * 2.1, 0, .8, .66, SHANK);
         // folded
         s.bone("fold" + q, "body", v(d * 3, 9, 2));
         s.bar(v(d * 3.5, 10, 4), v(d * 3.1, 4, -9), v(0, 1, 0), 5.2, 1.2, CROWS);
         s.bar(v(d * 3.7, 8.6, 1), v(d * 3, 4.4, -12), v(0, 1, 0), 3, .9, CROWB);
         // open: an arm, and a hand of long feathers
         s.bone("wing" + q, "body", v(d * 2.8, 9.6, 2));
         s.bar(v(d * 2.4, 9.8, 2.4), v(d * 11.6, 9.8, 3.4), v(0, 0, 1), 2.4, 1.4, CROWB);
         for (int i = 0; i < 5; i++) {
            s.bar(v(d * (3 + i * 1.9), 9.6, 2.6), v(d * (3.4 + i * 2.2), 9.2, -7.6 + i * .3), v(1, 0, 0), 2.5, .5, i % 2 == 0 ? CROWS : CROWB);
         }
         s.bone("tip" + q, "wing" + q, v(d * 11.4, 9.8, 3));
         s.bar(v(d * 11.2, 9.8, 3), v(d * 18, 9.8, 2), v(0, 0, 1), 1.9, 1.1, CROWB);
         for (int i = 0; i < 5; i++) {
            s.bar(v(d * (12 + i * 1.5), 9.6, 2.6), v(d * (13.4 + i * 2.7), 9.3, -7 + i * 1.7), v(1, 0, 0), 2.1, .45, i % 2 == 0 ? CROWB : CROWS);
         }
      }
      s.bone("head", "body", v(0, 10.6, 4));
      s.box(-2.7, 10, 3, 2.7, 15, 8, CROWB);
      s.box(-2.1, 14.4, 3.4, 2.1, 15.8, 7, CROWS);
      s.bar(v(0, 13, 7.4), v(0, 12.2, 11.6), v(1, 0, 0), 2.3, 2, BEAKG);
      s.bar(v(0, 12.6, 11.2), v(0, 11, 15.2), v(1, 0, 0), 1.6, 1.4, BEAKG);
      s.bone("jaw", "head", v(0, 11.8, 7.4));
      s.bar(v(0, 11.7, 7.4), v(0, 10.5, 13.8), v(1, 0, 0), 1.7, .8, BEAKG);
      s.bone("head", "body", null);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 2.7 - .35, 12.6, 5.8, d * 2.7 + .35, 14, 7.2, INK);
         s.box(d * 2.9 - .35, 12.9, 6.1, d * 2.9 + .35, 13.7, 6.9, EYE);
         s.ring(v(d * 3.3, 13.3, 6.6), v(1, 0, d * .3), 1.2, .28, .28, 7, SHINY, 0);
         // white bands at the throat
         s.bone("band" + side(d), "head", v(d * .8, 10.4, 7));
         s.bar(v(d * .8, 10.6, 7.2), v(d * 1.7, 5.4, 8.4), v(1, 0, 0), 1.9, .4, PAPER);
         s.bone("head", "body", null);
      }
      s.box(-2.4, 9.8, 4, 2.4, 10.8, 8.2, PAPER);
   }

   // ---------------------------------------------------------------- the Jury: twelve, and those who fly with them

   private static void jury(SculptProps s) {
      for (int i = 0; i < 12; i++) {
         s.at(0, 1.1, 0, 0, 1.15);
         String b = "c" + i;
         s.bone(b, "root", v(0, 0, 0));
         s.bar(v(0, -.6, -5), v(0, .8, 5), v(1, 0, 0), 4.4, 4, CROWB);
         s.bar(v(0, 0, -4), v(0, -.8, -11), v(1, 0, 0), 5, .8, CROWS);
         s.bar(v(0, 1.4, 4), v(0, 1.4, 7.6), v(1, 0, 0), 3.4, 3.2, CROWB);
         s.bar(v(0, 1.2, 7), v(0, .4, 11), v(1, 0, 0), 1.4, 1.4, BEAKG);
         s.box(-1.9, 1.7, 5.6, 1.9, 2.5, 6.6, EYE);
         for (int d = -1; d <= 1; d += 2) {
            s.bone(b + side(d), b, v(d * 1.6, .8, 1));
            s.bar(v(d * 1.2, .8, .6), v(d * 9, 1.2, .8), v(0, 0, 1), 7, .7, CROWS);
            s.bar(v(d * 8.4, 1.2, .6), v(d * 16, .8, -2.6), v(0, 0, 1), 5.4, .6, CROWB);
         }
      }
      for (int g = 0; g < 5; g++) {
         double y = .3 + g * .5;
         s.blocksAt(0, 0, 0, 0);
         s.bone("v" + g, "root", v(0, y, 0));
         s.bone("v" + g + "u", "v" + g, v(0, y, 0));
         s.bone("v" + g + "d", "v" + g, v(0, y, 0));
         for (int i = 0; i < 9; i++) {
            double a = 360.0 * (i + .8 * hash(g, i, 44)) / 9, r = .6 + 1.5 * hash(g, i, 45), q = Math.toRadians(a);
            s.at(Math.sin(q) * r, y, Math.cos(q) * r, a + 90, 9 + 5 * hash(g, i, 46));
            s.bone("v" + g, "root", null);
            s.bar(v(0, -.01, -.42), v(0, .03, .4), v(1, 0, 0), .19, .17, CROWF);
            for (int e = 0; e < 2; e++) {
               s.bone("v" + g + (e == 0 ? "u" : "d"), "v" + g, null);
               for (int d = -1; d <= 1; d += 2) {
                  s.bar(v(d * .05, 0, .06), v(d * .72, e == 0 ? .46 : -.46, -.12), v(0, 0, 1), .36, .05, CROWF);
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Crow Judge

   /** Sheep's wool off the walls, in rolls, and a small black square on top; the head is at 53. */
   static void wig(Sculpt s) {
      for (int r = 0; r < 3; r++) {
         for (int i = 0; i < 5; i++) {
            double x = -5 + i * 2.5, z = 9 - r * 4.4, y = 58.2 - Math.abs(x) * .22 - (r == 0 ? .6 : 0);
            s.limb(v(x - 1.3, y, z), v(x + 1.3, y, z), 4.2, (i + r) % 3 == 0 ? WOOLD : WOOLW);
         }
      }
      for (int d = -1; d <= 1; d += 2) {
         for (int c = 0; c < 3; c++) {
            for (int j = 0; j < 7 - c; j++) {
               double y = 56 - j * 3.3, x = d * (6.6 + .5 * Math.sin(j * 1.3) + j * .32), z = 7.4 - c * 3.9;
               s.limb(v(x, y, z - 1.7), v(x, y, z + 1.7), 3.6 - j * .1, (j + c) % 2 == 0 ? WOOLW : WOOLD);
            }
         }
      }
      for (int i = 0; i < 4; i++) {
         for (int j = 0; j < 5; j++) {
            s.limb(v(-6.9 + i * 3.6, 55 - j * 3.4, -3.8 - j * .5), v(-3.9 + i * 3.6, 55 - j * 3.4, -3.8 - j * .5), 3.7, (i + j) % 2 == 0 ? WOOLW : WOOLD);
         }
      }
      s.bar(v(-3, 61, 3), v(3, 61, 3), v(0, 0, 1), 6, 1, CROWB);
   }

   private static void judge(SculptProps s) {
      s.at(0, 0, 0, 0, 1.1);
      s.bone("body", "root", v(0, 22, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "root", v(d * 5, 14, 0));
         s.limb(v(d * 5, 14, 0), v(d * 5.4, 2, -1), 2.6, CLAW);
         foot(s, d * 5.4, 0, -.6, 1.55, CLAW);
      }
      s.bone("body", "root", null);
      s.box(-8, 20, -7, 8, 44, 6, ROBE);
      s.box(-9, 11, -8, 9, 24, 6, ROBE);
      s.box(-7, 40, -8, 7, 50, 4, CROWB);
      // eight rows of feathers, each a bone, so that the robe can lift, sway and open
      for (int r = 0; r < 8; r++) {
         double y = 46 - r * 5.2;
         s.bone("row" + r, "body", v(0, y, -1));
         for (int i = 0; i < 16; i++) {
            double a = Math.PI * 2 * (i + (r & 1) * .5) / 16, w = 8.2 + r * .95, q = 7.4 + r * .95, x = Math.sin(a), z = Math.cos(a), l = 8.4 + 2.6 * hash(i, r, 5) + (r > 6 ? 2.5 : 0);
            if (z > .55 && r < 7) {
               continue;
            }
            s.bar(v(x * w, y, z * q - 1), v(x * (w + 2), Math.max(.4, y - l), z * (q + 2.2) - 1), v(z, 0, -x), 4.4, 1, hash(i, r, 6) > .45 ? CROWB : hash(i, r, 7) > .3 ? CROWS : ROBED);
         }
      }
      s.bone("front", "body", v(0, 44, 6));
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 4.6, 45, 6), v(d * 4.2, 12, 9.6), v(1, 0, 0), 3.4, 1.4, LAPEL);
         s.bar(v(d * 1.7, 42.4, 7.6), v(d * 2.6, 32.6, 9.6), v(1, 0, 0), 3, .7, PAPER);
      }
      s.box(-3.2, 40.6, 5.8, 3.2, 44, 8, PAPER);
      // the chain of office: whatever shone
      s.bone("chain", "body", v(0, 41, 7));
      for (int i = 0; i <= 12; i++) {
         double t = i / 12.0, u = (i + 1) / 12.0, x = -9 + 18 * t, y = 41.5 - 15.5 * Math.sin(Math.PI * t), z = 8.4 + 1.6 * Math.sin(Math.PI * t);
         if (i < 12) {
            s.limb(v(x, y, z), v(-9 + 18 * u, 41.5 - 15.5 * Math.sin(Math.PI * u), 8.4 + 1.6 * Math.sin(Math.PI * u)), .7, BRASSD);
         }
         if (i % 2 == 0 && i > 0 && i < 12) {
            if (i % 4 == 0) {
               s.disc(v(x, y - 1.8, z + .4), v(0, 0, 1), 1.7, .6, 4, SHINY);
            } else {
               s.limb(v(x, y, z + .3), v(x, y - 3.8, z + .6), .7, STEEL);
               s.box(x - .1, y - 4, z + .3, x + 1.4, y - 2.8, z + .9, STEEL);
            }
         }
      }
      s.disc(v(0, 23.6, 10.6), v(0, .1, 1), 2.9, .8, 6, SHINY);
      s.disc(v(0, 23.6, 11.2), v(0, .1, 1), 1.7, .5, 5, WAX);
      // the neck comes forward, and the head hangs from it
      s.bone("neck", "body", v(0, 46, 0));
      s.limb(v(0, 45, 0), v(0, 51, 5), 9, CROWB);
      for (int i = 0; i < 9; i++) {
         double a = -1.3 + i * .325;
         s.bar(v(Math.sin(a) * 5, 48, 3 + Math.cos(a) * 4), v(Math.sin(a) * 7, 40, 4 + Math.cos(a) * 5.4), v(Math.cos(a), 0, -Math.sin(a)), 2.4, .8, CROWS);
      }
      s.bone("head", "neck", v(0, 51, 5));
      s.box(-4.6, 48, 3, 4.6, 57, 12.4, CROWB);
      s.box(-3.8, 47.4, 9, 3.8, 53, 14, CROWS);
      s.bar(v(0, 53, 12), v(0, 50.6, 21), v(1, 0, 0), 5, 4.6, BEAKP);
      s.bar(v(0, 51.2, 20), v(0, 46.4, 28.6), v(1, 0, 0), 3.4, 3, BEAKG);
      s.shard(v(0, 47.4, 27), v(0, 43, 31.6), 2, BEAKG);
      s.bone("jaw", "head", v(0, 49, 12));
      s.bar(v(0, 49.6, 12), v(0, 46, 23), v(1, 0, 0), 3.6, 1.6, BEAKG);
      s.bone("specs", "head", v(0, 54.2, 11));
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 4.3 - .7, 53, 8.6, d * 4.3 + .7, 55.6, 11.2, INK);
         s.box(d * 4.6 - .7, 53.5, 9.2, d * 4.6 + .7, 55, 10.6, EYE);
         s.ring(v(d * 5.4, 54.2, 10), v(1, 0, .25), 2.3, .5, .5, 8, SHINY, 0);
      }
      s.limb(v(-5.4, 54.8, 12), v(5.4, 54.8, 12), .5, SHINY);
      s.bone("wig", "head", v(0, 56, 4));
      wig(s);
      // the right arm: a maul made of a gatepost, upright along y
      double[] sh = v(-9, 42, 0), el = v(-17, 33, 4), ha = v(-17, 34, 15);
      arm(s, -1, sh, el, ha);
      s.bone("maul", "foreR", ha);
      s.limb(v(-17, 12, 15), v(-17, 62, 15), 2, HURDLE);
      s.box(-18.3, 29.4, 13.7, -15.7, 36.6, 16.3, HURDLED);
      s.limb(v(-17, 62, 6), v(-17, 62, 24), 8, HURDLE);
      for (double z : new double[] {7, 11, 19, 23}) {
         s.limb(v(-17, 62, z - .7), v(-17, 62, z + .7), 9, IRON);
      }
      s.box(-17.8, 65.8, 14, -16.2, 67.4, 16, IRON);
      // the left: the charge, a page that has no end
      sh = v(9, 42, 0);
      el = v(16, 32, 5);
      ha = v(13, 37, 17);
      arm(s, 1, sh, el, ha);
      s.bone("page", "foreL", v(12.5, 38.6, 19.4));
      s.limb(v(7.6, 38.6, 20), v(17.4, 38.6, 18.6), 2.4, PAPER);
      double[][] pg = {{12.5, 38, 20.4}, {12.6, 30, 21.6}, {12.9, 21, 21}, {13.3, 12, 21.6}, {13.8, 4, 23.4}, {14.6, .8, 29}, {17, 1.6, 36}, {21, .8, 42}};
      String last = "page";
      for (int i = 0; i + 1 < pg.length; i++) {
         s.bone("page" + i, last, pg[i]);
         s.bar(pg[i], pg[i + 1], v(1, 0, -.12), 8, .5, PAPER);
         if (i < 5) {
            for (int q = 0; q < 3; q++) {
               double[] p = mix(pg[i], pg[i + 1], .2 + q * .3);
               s.box(p[0] - 2.8, p[1] - .3, p[2] + .1, p[0] + 1 + 2 * hash(i, q, 3), p[1] + .3, p[2] + .55, INKL);
            }
         }
         if (i == 3) {
            s.disc(v(15.4, 7, 23.6), v(0, .2, 1), 1.7, .8, 6, WAX);
         }
         last = "page" + i;
      }
   }

   private static void arm(Sculpt s, int d, double[] sh, double[] el, double[] ha) {
      s.bone("arm" + side(d), "body", sh);
      s.limb(sh, el, 6, CROWB);
      for (int i = 0; i < 7; i++) {
         double[] q = mix(sh, el, i / 6.0);
         s.bar(q, v(q[0] + d * 1.6, q[1] - 12, q[2] - 2), v(0, 0, 1), 3.4, .8, i % 2 == 0 ? CROWS : CROWB);
      }
      s.bone("fore" + side(d), "arm" + side(d), el);
      s.limb(el, ha, 4.4, CROWS);
      for (int i = 0; i < 7; i++) {
         double t = i / 6.0;
         double[] p = mix(el, ha, t);
         s.bar(p, v(p[0] + d * 2.6, p[1] - 12 + t * 3, p[2] - 3), v(0, 0, 1), 3.4, .8, i % 2 == 0 ? CROWB : CROWS);
      }
      for (int i = 0; i < 3; i++) {
         s.shard(ha, v(ha[0] - d * 1.6, ha[1] + 2.4 - i * 1.8, ha[2] + 4), 1.3, BEAKG);
      }
   }
}
