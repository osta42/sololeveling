package com.sololeveling;

import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/**
 * The bodies of those who live on the Giant's Table: mice and rats, each dressed in something it found there. Made with
 * their feet at 0 and their faces to +z, 16 units to a block; what they hold points to +z too, so that a turn round z spins it.
 */
final class GateC7Bodies {
   static final Mat FUR = mat(Sculpt.CLOTH, 0, .04, 0x6a584a, 0x5c4c40, 0x786454), FURD = mat(Sculpt.CLOTH, 0, .03, 0x463930, 0x3c3029, 0x54453a), BELLY = mat(Sculpt.CLOTH, 0, .04, 0xb09a80, 0xa28c72, 0xbea88e),
      GREY = mat(Sculpt.CLOTH, 0, .04, 0x8a8684, 0x7c7876, 0x989492), GREYD = mat(Sculpt.CLOTH, 0, .03, 0x5e5a5a, 0x524e4e, 0x6c6868), SAND = mat(Sculpt.CLOTH, 0, .04, 0xb08a5c, 0xa07c50, 0xc0986a), SANDD = mat(Sculpt.CLOTH, 0, .03, 0x7c5c3a, 0x6e5032, 0x8a6844),
      BLACK = mat(Sculpt.CLOTH, 0, .06, 0x33303a, 0x2a2730, 0x3e3a46), BLACKD = mat(Sculpt.CLOTH, 0, .05, 0x211e26, 0x1b181f, 0x2a2630), PALEF = mat(Sculpt.CLOTH, 0, .04, 0xc8bcb0, 0xbaaea2, 0xd6cabe), PALED = mat(Sculpt.CLOTH, 0, .03, 0x968a80, 0x887c72),
      PINK = mat(Sculpt.CLOTH, 0, .2, 0xc88478, 0xb8766a, 0xd49488), PINKD = mat(Sculpt.CLOTH, 0, .15, 0x9c5c56, 0x8c504b, 0xac6a62), TOOTH = mat(Sculpt.CLOTH, 0, .3, 0xe0b050, 0xd2a044), BONEW = mat(Sculpt.CLOTH, 0, .2, 0xe6ddc8, 0xdad0ba), INK = mat(Sculpt.CLOTH, 0, .6, 0x14101a, 0x0e0b12),
      GLINT = mat(Sculpt.GLOW, 1, 0, 0xfff0d0), EYER = mat(Sculpt.GLOW, 5, 0, 0xff4a2a), GEMB = mat(Sculpt.CRYSTAL, .8, 1, 0xd8f0ff, 0xb8e0ff, 0xf0faff),
      CHECKW = mat(Sculpt.CLOTH, 0, .04, 0xe0d8cc, 0xd4ccc0), CHECKR = mat(Sculpt.CLOTH, 0, .04, 0xb02c30, 0x9c2428), CHECKP = mat(Sculpt.CLOTH, 0, .04, 0xc87c78, 0xba706c),
      SHELL = mat(Sculpt.CLOTH, .03, .5, 0xf0e2cc, 0xe6d6be, 0xf8ecd8), SHELLD = mat(Sculpt.CLOTH, 0, .4, 0xcab896, 0xbcaa88), POD = mat(Sculpt.CLOTH, 0, .3, 0x5c9c3a, 0x508c32, 0x6cae48), PEA = mat(Sculpt.CLOTH, .05, .4, 0x8cc850, 0x7cb844), STRAWW = mat(Sculpt.CLOTH, 0, .5, 0xf0ece4, 0xe4e0d8), STRAWR = mat(Sculpt.CLOTH, 0, .5, 0xc83038, 0xb42830),
      LINENW = GateC7Shapes.LINENW, LINENS = mat(Sculpt.CLOTH, 0, .04, 0xc8c0b6, 0xbeb6ac, 0xd2cac0), THREAD = GateC7Shapes.REDL, SILVER = GateC7Shapes.SILVER, SILVERD = GateC7Shapes.SILVERD, SILVERL = GateC7Shapes.SILVERL, GOLDM = GateC7Shapes.GOLDM, GOLDD = GateC7Shapes.GOLDD, BUTTON = GateC7Shapes.PORCB, WOOD = GateC7Shapes.WOOD,
      CRUMBM = GateC7Shapes.SPONGEC;

   private GateC7Bodies() {
   }

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "nibbler" -> nibbler(s);
         case "thimble" -> thimble(s);
         case "straw" -> straw(s);
         case "underling" -> underling(s);
         case "corkscrew" -> corkscrew(s);
         case "crumb" -> crumb(s);
         default -> {
         }
      }
   }

   private static String side(int d) {
      return d > 0 ? "L" : "R";
   }

   /**
    * A mouse's or a rat's head on the bone {@code to}: its middle here, {@code k} its size. Bones: earL, earR, jaw, eye (as
    * they are by light) and eyer (as they are in the dark).
    */
   private static void face(Sculpt s, String to, double x, double y, double z, double k, double nose, Mat fur, Mat dark, double ear) {
      s.bone(to, to, null);
      s.box(x - 3 * k, y - 2.6 * k, z - 3 * k, x + 3 * k, y + 2.8 * k, z + 2.6 * k, fur);
      s.box(x - 3.4 * k, y - 2 * k, z - 1.4 * k, x + 3.4 * k, y + 1 * k, z + 2 * k, fur);
      s.bar(v(x, y + .2 * k, z + 2 * k), v(x, y - .9 * k, z + (2.4 + nose * .62) * k), v(1, 0, 0), 4.3 * k, 3.8 * k, fur);
      s.bar(v(x, y - .5 * k, z + (2 + nose * .5) * k), v(x, y - 1.3 * k, z + (2.2 + nose) * k), v(1, 0, 0), 2.8 * k, 2.5 * k, fur);
      s.bar(v(x, y + 2 * k, z + 1.6 * k), v(x, y + .2 * k, z + (2.2 + nose * .8) * k), v(1, 0, 0), 2.2 * k, 1 * k, dark);
      s.box(x - .8 * k, y - 1.5 * k, z + (2 + nose) * k, x + .8 * k, y - .1 * k, z + (3 + nose) * k, PINK);
      for (int d = -1; d <= 1; d += 2) {
         for (int i = 0; i < 3; i++) {
            s.limb(v(x + d * 1.2 * k, y - 1.2 * k + i * .3 * k, z + (1.4 + nose * .8) * k), v(x + d * (5.4 + i * .5) * k, y + (-2.6 + i * 1.7) * k, z + (1 + nose * .6 - i * .5) * k), .16 * k, BONEW);
         }
         s.bone("ear" + side(d), to, v(x + d * 2.4 * k, y + 2.4 * k, z - .6 * k));
         s.disc(v(x + d * 3.6 * k, y + (2.6 + ear * .6) * k, z - .8 * k), v(d * .3, .1, 1), ear * k, .6 * k, 6, dark);
         s.disc(v(x + d * 3.6 * k, y + (2.5 + ear * .6) * k, z - .45 * k), v(d * .3, .1, 1), ear * .72 * k, .5 * k, 6, PINKD);
      }
      s.bone("jaw", to, v(x, y - 1.8 * k, z + 1 * k));
      s.bar(v(x, y - 2.3 * k, z + 1.2 * k), v(x, y - 2.7 * k, z + (1.4 + nose * .8) * k), v(1, 0, 0), 2.3 * k, 1 * k, BELLY);
      s.bone(to, to, null);
      for (int d = -1; d <= 1; d += 2) {
         s.box(x + d * .45 * k - .38 * k, y - 3.3 * k, z + (1.2 + nose * .8) * k, x + d * .45 * k + .38 * k, y - 1.4 * k, z + (1.6 + nose * .85) * k, TOOTH);
      }
      s.bone("eye", to, v(x, y + .8 * k, z + 2 * k));
      for (int d = -1; d <= 1; d += 2) {
         s.box(x + d * 2.4 * k - .65 * k, y + .3 * k, z + 1.8 * k, x + d * 2.4 * k + .65 * k, y + 1.7 * k, z + 3 * k, INK);
         s.box(x + d * 2.3 * k - .2 * k, y + 1.1 * k, z + 2.95 * k, x + d * 2.3 * k + .15 * k, y + 1.45 * k, z + 3.1 * k, GLINT);
      }
      s.bone("eyer", to, v(x, y + .8 * k, z + 2 * k));
      for (int d = -1; d <= 1; d += 2) {
         s.box(x + d * 2.4 * k - .7 * k, y + .3 * k, z + 1.8 * k, x + d * 2.4 * k + .7 * k, y + 1.7 * k, z + 3.06 * k, EYER);
      }
      s.bone(to, to, null);
   }

   /** A bare tail behind, in three parts: tail0 on {@code to}, tail1, tail2. */
   private static void tail(Sculpt s, String to, double[] from, double length, double wide) {
      double[] at = from;
      String last = to;
      for (int i = 0; i < 3; i++) {
         double[] next = v(at[0], Math.max(.7, at[1] - length * .14 * (2 - i)), at[2] - length / 3);
         s.bone("tail" + i, last, at);
         s.limb(at, next, wide * (1 - i * .24), i == 1 ? PINKD : PINK);
         at = next;
         last = "tail" + i;
      }
      s.shard(at, v(at[0], at[1], at[2] - length * .16), wide * .4, PINK);
   }

   private static void paw(Sculpt s, double x, double y, double z, double k, Mat m) {
      s.box(x - .8 * k, y, z - .9 * k, x + .8 * k, y + 1 * k, z + 1.6 * k, m);
      for (int i = -1; i <= 1; i++) {
         s.box(x + i * .62 * k - .22 * k, y, z + 1.4 * k, x + i * .62 * k + .22 * k, y + .5 * k, z + 2.5 * k, m);
      }
   }

   // ---------------------------------------------------------------- the Nibbler: a mouse, a crumb in its cheek

   private static void nibbler(SculptProps s) {
      s.at(0, 0, 0, 0, 1.3);
      s.bone("body", "root", v(0, 4, -2));
      s.box(-2.8, 1.8, -6, 2.8, 7.2, 1.6, FUR);
      s.box(-3.3, 2.4, -5, 3.3, 6.2, -.4, FUR);
      s.box(-2.2, 6.4, -4.6, 2.2, 8, -.6, FURD);
      s.box(-2.2, 1.3, -5, 2.2, 2.4, 1.4, BELLY);
      for (int i = 0; i < 4; i++) {
         s.bar(v(-1.8 + i * 1.2, 7.2, -2.4 - (i & 1)), v(-2.1 + i * 1.4, 5.6, -6.8), v(1, 0, 0), 1.4, .5, i % 2 == 0 ? FURD : FUR);
      }
      s.box(-2.3, 2.6, 1, 2.3, 6.6, 3.2, FUR);
      s.bone("head", "body", v(0, 5.4, 2.4));
      face(s, "head", 0, 5.8, 4.6, .8, 3.4, FUR, FURD, 2.7);
      // what it found
      s.bone("crumb", "head", v(1.6, 3.6, 7));
      s.box(.8, 2.8, 5.8, 2.8, 4.6, 7.8, CRUMBM);
      s.box(1, 4.4, 6, 2.6, 5, 7.6, GateC7Shapes.ICING);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("fore" + side(d), "body", v(d * 1.8, 3, .6));
         s.limb(v(d * 1.8, 3.2, .6), v(d * 2.1, .8, 1.2), 1.1, FURD);
         paw(s, d * 2.1, 0, 1.2, .7, PINK);
         s.bone("hind" + side(d), "body", v(d * 2.4, 3.4, -3.8));
         s.limb(v(d * 2.5, 3.8, -3.6), v(d * 3.1, 1.2, -2.8), 2.4, FURD);
         paw(s, d * 3, 0, -3, .95, PINK);
      }
      tail(s, "body", v(0, 3.2, -5.8), 10, .9);
   }

   // ---------------------------------------------------------------- the Thimble: helm, button and pin

   private static void thimble(SculptProps s) {
      s.at(0, 0, 0, 0, 1.12);
      s.bone("hips", "root", v(0, 7, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "hips", v(d * 3, 6.6, 0));
         s.limb(v(d * 3, 6.8, -.6), v(d * 3.6, 2, .4), 3.8, FURD);
         paw(s, d * 3.7, 0, .6, 1.4, PINK);
      }
      s.bone("torso", "hips", v(0, 7, 0));
      s.box(-5.2, 5, -4.4, 5.2, 13.6, 4, FUR);
      s.box(-4.2, 5.6, 3.4, 4.2, 13, 5.4, BELLY);
      s.box(-4.6, 13, -4, 4.6, 18, 3.4, FUR);
      s.box(-3.2, 4, -3.4, 3.2, 5.4, 3.6, FURD);
      for (int r = 0; r < 3; r++) {
         for (int i = 0; i < 4; i++) {
            s.bar(v(-3.6 + i * 2.4, 17 - r * 3.6, -4), v(-3.9 + i * 2.6, 13.4 - r * 3.6, -5.4 - hash(i, r, 2)), v(1, 0, 0), 2.6, .8, (i + r) % 2 == 0 ? FURD : FUR);
         }
      }
      // a ribbon for a belt, and a strap
      s.box(-5.5, 8, -4.7, 5.5, 9.4, 4.3, THREAD);
      s.box(-4.4, 8, 4.2, 4.4, 9.4, 5.7, THREAD);
      s.bar(v(-4.4, 17.6, 3.8), v(4.2, 9.4, 5.8), v(1, 0, 0), 1.5, .6, THREAD);
      tail(s, "torso", v(0, 5.6, -4.2), 13, 1.5);
      s.bone("head", "torso", v(0, 18, 1));
      face(s, "head", 0, 19.6, 2, 1.15, 3.2, FUR, FURD, 2.2);
      // the thimble, dented, down to the eyes
      s.bone("helm", "head", v(0, 21.4, 1.6));
      s.disc(v(0, 23.6, 1.2), v(0, 1, 0), 4.7, 3.6, 7, SILVER);
      s.disc(v(0, 26.8, 1.2), v(0, 1, 0), 4, 3, 7, SILVER);
      s.disc(v(0, 28.5, 1.2), v(0, 1, 0), 2.9, .8, 6, SILVERL);
      s.ring(v(0, 21.6, 1.2), v(0, 1, 0), 4.9, .8, 1, 16, SILVERL, 0);
      s.ring(v(0, 25, 1.2), v(0, 1, 0), 4.7, .4, .4, 16, SILVERD, 0);
      for (int r = 0; r < 2; r++) {
         for (int i = 0; i < 9; i++) {
            double a = Math.PI * 2 * (i + r * .5) / 9;
            s.box(Math.cos(a) * 4.15 - .35, 26 + r * 1.3, 1.2 + Math.sin(a) * 4.15 - .35, Math.cos(a) * 4.15 + .35, 26.7 + r * 1.3, 1.2 + Math.sin(a) * 4.15 + .35, SILVERD);
         }
      }
      s.box(1.6, 23.4, 5, 3.4, 25, 6.1, SILVERD);
      s.shard(v(-1, 29, 1), v(-3.4, 34, -2.4), 1.2, STRAWR);
      // the button, as large as its chest
      s.bone("armL", "torso", v(5.2, 16, 1));
      s.limb(v(5.2, 16, 1), v(7, 11.4, 2.4), 3, FUR);
      s.bone("foreL", "armL", v(7, 11.4, 2.4));
      s.limb(v(7, 11.4, 2.4), v(5, 11, 7.4), 2.4, FURD);
      s.bone("shield", "foreL", v(4.4, 11, 8));
      double[] n = v(.12, 0, 1);
      s.disc(v(3.6, 11, 9), n, 6.6, 1.2, 9, BUTTON);
      s.ring(v(3.7, 11, 9.7), n, 6.1, 1, 1, 22, mat(Sculpt.CLOTH, 0, .8, 0x5a7cc0, 0x5070b4, 0x6688cc), 0);
      s.ring(v(3.7, 11, 9.7), n, 3.3, .5, .4, 14, GateC7Shapes.PORCW, 0);
      for (int i = 0; i < 4; i++) {
         s.box(2.3 + (i & 1) * 1.9, 9.6 + (i >> 1) * 1.9, 9.5, 3.4 + (i & 1) * 1.9, 10.7 + (i >> 1) * 1.9, 10, INK);
      }
      s.limb(v(2.9, 10.2, 10), v(4.8, 12, 10), .5, THREAD);
      s.limb(v(4.8, 10.2, 10), v(2.9, 12, 10), .5, THREAD);
      // a pin for a pike
      s.bone("armR", "torso", v(-5.2, 16, 1));
      s.limb(v(-5.2, 16, 1), v(-7.6, 11.6, .6), 3, FUR);
      s.bone("foreR", "armR", v(-7.6, 11.6, .6));
      s.limb(v(-7.6, 11.6, .6), v(-7.4, 10.6, 5.4), 2.4, FURD);
      paw(s, -7.4, 9.9, 5.4, 1, PINK);
      s.bone("pike", "foreR", v(-7.4, 10.6, 6));
      s.limb(v(-7.4, 10.6, -15), v(-7.4, 10.6, 25), .8, SILVERL);
      s.shard(v(-7.4, 10.6, 24), v(-7.4, 10.6, 32), .8, SILVERL);
      s.disc(v(-7.4, 10.6, -16), v(0, 0, 1), 1.9, 3, 5, GateC7Shapes.BERRY);
      s.box(-7.9, 11.2, -17.7, -7.2, 12.2, -17.2, GLINT);
   }

   // ---------------------------------------------------------------- the Straw: a vole with a pipe

   private static void straw(SculptProps s) {
      s.at(0, 0, 0, 0, 1.1);
      s.bone("hips", "root", v(0, 7.4, 0));
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "hips", v(d * 1.8, 7.4, 0));
         s.limb(v(d * 1.8, 7.6, -.8), v(d * 2.4, 4.4, 1), 2.6, SANDD);
         s.limb(v(d * 2.4, 4.4, 1), v(d * 2.4, 1, -.4), 1.4, SANDD);
         paw(s, d * 2.4, 0, 0, 1.15, PINK);
      }
      s.bone("torso", "hips", v(0, 7.4, 0));
      s.box(-2.9, 6, -2.8, 2.9, 12, 2.4, SAND);
      s.box(-2.3, 6.4, 2, 2.3, 15, 3, BELLY);
      s.box(-2.6, 11.4, -2.6, 2.6, 16.6, 2.2, SAND);
      s.box(-3.1, 9, -3, 3.1, 9.9, 2.7, THREAD);
      for (int i = 0; i < 3; i++) {
         s.bar(v(-1.6 + i * 1.6, 15, -2.4), v(-1.8 + i * 1.8, 8, -3.6), v(1, 0, 0), 1.8, .6, i == 1 ? SAND : SANDD);
      }
      // a pod on its back: what it shoots
      s.bone("pod", "torso", v(0, 15, -3.4));
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 1.2, 19, -4.2), v(d * 1.5, 7, -5.2), v(1, 0, .4 * d), 2.4, .7, POD);
         s.bar(v(d * 2, 17.6, -5.2), v(d * 2.2, 8, -6), v(.4, 0, 1), 1.6, .6, POD);
      }
      for (int i = 0; i < 4; i++) {
         s.disc(v(0, 9 + i * 2.5, -5.4), v(0, 0, 1), 1.25, 2.2, 4, PEA);
      }
      s.shard(v(0, 19, -4.4), v(.6, 22, -5), .9, POD);
      s.bar(v(-2.6, 16.6, 2.4), v(2.4, 9.6, 3.2), v(1, 0, 0), .9, .4, THREAD);
      tail(s, "torso", v(0, 6.6, -2.6), 9, .9);
      s.bone("head", "torso", v(0, 16.4, .4));
      face(s, "head", 0, 18.6, 1.4, .95, 2.4, SAND, SANDD, 1.9);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("cheek" + side(d), "head", v(d * 2, 17.4, 3));
         s.disc(v(d * 2.6, 17.4, 3), v(d, 0, .4), 1.5, 1.2, 5, BELLY);
      }
      s.bone("head", "head", null);
      // a scrap of napkin round its brow
      s.box(-3.2, 20.2, -1.6, 3.2, 21.4, 4, CHECKR);
      s.box(-3.3, 20.5, .4, 3.3, 21.1, 2, CHECKW);
      s.bar(v(1.4, 20.8, -1.6), v(3, 18, -4.6), v(1, 0, 0), 1.2, .4, CHECKR);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("arm" + side(d), "torso", v(d * 2.8, 15, .4));
         s.limb(v(d * 2.8, 15, .4), v(d * 4.2, 11.4, 1.4), 1.7, SAND);
         s.bone("fore" + side(d), "arm" + side(d), v(d * 4.2, 11.4, 1.4));
         s.limb(v(d * 4.2, 11.4, 1.4), v(d * 2.4, 11, 5.4), 1.3, SANDD);
         paw(s, d * 2.2, 10.5, 5.6, .7, PINK);
      }
      // the straw: its near end at its mouth when it is raised
      s.bone("pipe", "torso", v(0, 11.4, 6));
      for (int i = 0; i < 11; i++) {
         double z = -6 + i * 4;
         s.box(-1, 10.6, z, 1, 12.6, z + 4, STRAWW);
         s.bar(v(-1.06, 11.6, z + .6), v(1.06, 11.6, z + 2.4), v(0, 1, 0), 2.2, .9, STRAWR);
      }
      s.box(-.7, 10.9, 37.8, .7, 12.3, 38.2, INK);
   }

   // ---------------------------------------------------------------- the Underling: something under the cloth

   private static void underling(SculptProps s) {
      s.at(0, 0, 0, 0, 1.1);
      // the lump, and the crease behind it
      s.bone("lump", "root", v(0, 0, 0));
      for (int r = 0; r < 3; r++) {
         double q = 11 - r * 3.4, h = 2.6 + r * 2.4;
         for (int i = 0; i < 10; i++) {
            double a = Math.PI * 2 * i / 10 + r * .3, b = 1 - .25 * Math.max(0, -Math.sin(a));
            s.bar(v(Math.cos(a) * q * b, r == 0 ? -.4 : h - 2.4, Math.sin(a) * q * 1.2), v(Math.cos(a) * (q - 4) * b, h + .4, Math.sin(a) * (q - 4) * 1.2), v(-Math.sin(a), 0, Math.cos(a)), q * .72, .8, i % 3 == 0 ? LINENS : LINENW);
         }
      }
      s.box(-3, 5, -3.4, 3, 7.9, 3.4, LINENW);
      s.bar(v(-9, .6, 4), v(9, .6, 4), v(0, 0, 1), .8, .8, THREAD);
      s.bone("crease", "lump", v(0, 0, -11));
      for (int i = 0; i < 4; i++) {
         s.bar(v((i & 1) * 1.6 - .8, -.2, -9 - i * 6), v(.8 - (i & 1) * 1.6, -.2, -15.6 - i * 6), v(1, 0, 0), 5 - i, 1.9 - i * .35, i % 2 == 0 ? LINENS : LINENW);
      }
      // a hole when it is up, and the cloth thrown open round it
      s.bone("hole", "root", v(0, 0, 0));
      s.disc(v(0, .12, 0), v(0, 1, 0), 8, .3, 6, INK);
      for (int i = 0; i < 11; i++) {
         double a = Math.PI * 2 * i / 11, l = 4 + 3 * hash(i, 2, 6);
         s.bar(v(Math.cos(a) * 7, .2, Math.sin(a) * 7), v(Math.cos(a) * (7 + l), 1.6 + 2 * hash(i, 3, 6), Math.sin(a) * (7 + l)), v(-Math.sin(a), 0, Math.cos(a)), 4.6, .5, i % 2 == 0 ? LINENS : LINENW);
      }
      // the rat: long, thin, pale
      s.bone("up", "root", v(0, 0, 0));
      s.bone("low", "up", v(0, 2, -1));
      s.limb(v(0, -5, -2), v(0, 7, -1), 6, PALEF);
      s.bone("mid", "low", v(0, 7, -1));
      s.limb(v(0, 6, -1), v(0, 14.4, 1), 5.4, PALEF);
      s.box(-1.9, 6.4, 1.4, 1.9, 14, 3.4, BELLY);
      for (int i = 0; i < 4; i++) {
         s.box(-2.5, 7 + i * 1.8, 1.5, 2.5, 7.5 + i * 1.8, 3.5, PALED);
      }
      s.bone("top", "mid", v(0, 14, 1));
      s.limb(v(0, 13.4, .6), v(0, 19.4, 2.4), 4.8, PALEF);
      s.bone("head", "top", v(0, 19.4, 2.4));
      face(s, "head", 0, 21.4, 3.6, .95, 4.6, PALEF, PALED, 1.8);
      for (int d = -1; d <= 1; d += 2) {
         s.shard(v(d * .7, 18.4, 8.6), v(d * .8, 15.2, 9), .8, TOOTH);
      }
      // linen over its head like a hood, and down its back
      s.box(-3.8, 23.6, -1.6, 3.8, 25.2, 4.4, LINENW);
      s.box(-3.6, 25, -.8, 3.6, 26, 2.8, LINENS);
      s.box(-4.2, 18.4, -2.4, -3.2, 24.6, 3.2, LINENW);
      s.box(3.2, 18.4, -2.4, 4.2, 24.6, 3.2, LINENW);
      s.box(-3.9, 24.2, 3.6, 3.9, 25.1, 4.9, THREAD);
      s.bone("veil", "top", v(0, 22, -2));
      for (int i = 0; i < 5; i++) {
         s.bar(v(-3.4 + i * 1.7, 25, -1.6), v(-5 + i * 2.5, 3 + 2 * hash(i, 4, 6), -5.6 - (i & 1)), v(1, 0, 0), 2.7, .6, i % 2 == 0 ? LINENW : LINENS);
      }
      for (int d = -1; d <= 1; d += 2) {
         s.bone("arm" + side(d), "top", v(d * 2.6, 16.6, 1.4));
         s.limb(v(d * 2.6, 16.6, 1.4), v(d * 5.4, 12, 3), 1.9, PALEF);
         s.bone("fore" + side(d), "arm" + side(d), v(d * 5.4, 12, 3));
         s.limb(v(d * 5.4, 12, 3), v(d * 4.8, 10.4, 8), 1.5, PALED);
         for (int i = -1; i <= 1; i++) {
            s.shard(v(d * 4.8 + i * .8, 10.4, 7.6), v(d * 4.6 + i * 1.3, 9.2, 11), .7, i == 0 ? BONEW : PINK);
         }
      }
      // legs, for when it has to walk
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "low", v(d * 2.4, 3.4, -1));
         s.limb(v(d * 2.4, 4, -1), v(d * 3, .8, .4), 2, PALED);
         paw(s, d * 3, 0, .6, 1, PINK);
      }
      tail(s, "low", v(0, 2.4, -4), 14, 1.4);
   }

   // ---------------------------------------------------------------- the Corkscrew: a knight in an eggshell

   private static void corkscrew(SculptProps s) {
      s.at(0, 0, 0, 0, 1.12);
      s.bone("hips", "root", v(0, 14, 0));
      s.box(-4.2, 12, -3.6, 4.2, 18, 3.4, BLACK);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("leg" + side(d), "hips", v(d * 3.2, 14, 0));
         s.limb(v(d * 3.2, 14.6, -.6), v(d * 4.2, 8.4, 2.4), 4.6, BLACK);
         s.bone("shin" + side(d), "leg" + side(d), v(d * 4.2, 8.4, 2.4));
         s.limb(v(d * 4.2, 8.8, 2.4), v(d * 4.4, 3, -1.4), 2.6, BLACKD);
         s.limb(v(d * 4.4, 3, -1.4), v(d * 4.4, 1, 1), 2, PINKD);
         paw(s, d * 4.4, 0, 1.4, 1.7, PINKD);
         // half a nutshell on the knee
         s.disc(v(d * 4.3, 8.8, 4.2), v(0, .3, 1), 2.2, 1.2, 5, GateC7Shapes.WALNUT);
      }
      s.bone("torso", "hips", v(0, 17, 0));
      s.box(-4.4, 16, -3.6, 4.4, 24, 3.6, BLACK);
      // the lower half of the egg, its edge broken
      s.disc(v(0, 21, 0), v(0, 1, 0), 6, 3, 8, SHELL);
      s.disc(v(0, 24.6, 0), v(0, 1, 0), 7, 4.6, 8, SHELL);
      s.disc(v(0, 28.4, 0), v(0, 1, 0), 7.1, 3.4, 8, SHELL);
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * 2 * i / 16, h = 1 + 3 * hash(i, 5, 5);
         s.bar(v(Math.cos(a) * 6.8, 29.6, Math.sin(a) * 6.8), v(Math.cos(a) * 6.6, 30.4 + h, Math.sin(a) * 6.6), v(-Math.sin(a), 0, Math.cos(a)), 2.4, .7, i % 4 == 0 ? SHELLD : SHELL);
      }
      for (int i = 0; i < 4; i++) {
         s.limb(v(-3 + i * 1.7, 29 - (i & 1) * 2, 6.9), v(-1.6 + i * 1.7, 27 + (i & 1) * 2.4 - i, 7.1), .4, SHELLD);
      }
      s.ring(v(0, 21.4, 0), v(0, 1, 0), 6.4, .8, 1.4, 18, THREAD, 0);
      // a rag of the cloth behind
      s.bone("cape", "torso", v(0, 29, -7));
      for (int i = 0; i < 5; i++) {
         s.bar(v(-4.4 + i * 2.2, 30, -6.6), v(-6 + i * 3, 9 + 4 * hash(i, 6, 6), -9.4 - (i & 1)), v(1, 0, 0), 3.2, .7, i == 2 ? THREAD : i % 2 == 0 ? LINENW : LINENS);
      }
      tail(s, "hips", v(0, 14, -3.4), 22, 1.8);
      s.bone("head", "torso", v(0, 31, .6));
      s.limb(v(0, 29, 0), v(0, 34, 1.4), 5, BLACK);
      face(s, "head", 0, 36, 2.4, 1.25, 4.4, BLACK, BLACKD, 1.7);
      // the upper half for a helm, teeth of shell upward
      s.bone("helm", "head", v(0, 38, 1));
      s.disc(v(0, 39.4, .8), v(0, 1, 0), 5.4, 2.6, 8, SHELL);
      s.disc(v(0, 41.6, .8), v(0, 1, 0), 5.9, 2.6, 8, SHELL);
      for (int i = 0; i < 14; i++) {
         double a = Math.PI * 2 * i / 14, h = 1.6 + 5 * hash(i, 8, 5);
         s.shard(v(Math.cos(a) * 5.4, 42.4, .8 + Math.sin(a) * 5.4), v(Math.cos(a) * 5.7, 43.6 + h, .8 + Math.sin(a) * 5.7), 2.1, SHELL);
      }
      s.ring(v(0, 38.4, .8), v(0, 1, 0), 5.5, .7, .8, 16, GOLDD, 0);
      s.shard(v(0, 42, -3), v(0, 52, -9), 2, THREAD);
      s.shard(v(0, 42, -4), v(0, 48, -13), 1.8, THREAD);
      for (int d = -1; d <= 1; d += 2) {
         s.bone("arm" + side(d), "torso", v(d * 7, 28, 0));
         s.disc(v(d * 7.4, 28.8, 0), v(d, .6, 0), 3, 1.6, 6, SHELL);
         s.limb(v(d * 7, 28, 0), v(d * 9.2, 21.4, .4), 3, BLACK);
         s.bone("fore" + side(d), "arm" + side(d), v(d * 9.2, 21.4, .4));
         s.limb(v(d * 9.2, 21.4, .4), v(d * 7.4, 19, 6.6), 2.4, BLACKD);
         paw(s, d * 7.2, 18.2, 6.8, 1.2, PINKD);
      }
      // the corkscrew: a wooden grip under the arm, then steel that turns
      s.bone("lance", "foreR", v(-7.2, 19, 7.6));
      s.limb(v(-7.2, 19, -8), v(-7.2, 19, 12), 1.5, SILVER);
      s.limb(v(-7.2, 25, -9.4), v(-7.2, 13, -9.4), 3.4, WOOD);
      s.disc(v(-7.2, 25.4, -9.4), v(0, 1, 0), 2, 1.2, 5, GOLDD);
      s.disc(v(-7.2, 12.6, -9.4), v(0, 1, 0), 2, 1.2, 5, GOLDD);
      s.disc(v(-7.2, 19, 11), v(0, 0, 1), 2.6, 1.4, 6, GOLDM);
      s.bone("screw", "lance", v(-7.2, 19, 12));
      double[] last = null;
      for (int i = 0; i <= 34; i++) {
         double a = i * .74, r = i > 30 ? 2.3 * (34 - i) / 4.0 : 2.3;
         double[] p = v(-7.2 + Math.cos(a) * r, 19 + Math.sin(a) * r, 12 + i * .86);
         if (last != null) {
            s.limb(last, p, i > 30 ? .8 : 1.15, i % 3 == 0 ? SILVERL : SILVER);
         }
         last = p;
      }
      s.shard(last, v(-7.2, 19, 46), .9, SILVERL);
   }

   // ---------------------------------------------------------------- the Lord

   /** His fork, standing: its butt at the ground at (x, z), or its prongs in the ground when {@code down}. */
   static void fork(Sculpt s, double x, double z, boolean down) {
      double t = down ? -1 : 1, b = down ? 66 : 0;
      s.limb(v(x, b + t * 2, z), v(x, b + t * 44, z), 1.9, SILVER);
      s.limb(v(x, b + t * 1, z), v(x, b + t * 9, z), 3, SILVERD);
      s.disc(v(x, b + t * 1, z), v(0, 1, 0), 2, 1.4, 5, SILVERL);
      s.bar(v(x, b + t * 43, z), v(x, b + t * 53, z + 1), v(1, 0, 0), 7, 1.4, SILVER);
      s.bar(v(x, b + t * 40, z), v(x, b + t * 46, z + .3), v(1, 0, 0), 4, 1.6, SILVERL);
      s.box(x - 4, Math.min(b + t * 51, b + t * 54), z + .4, x + 4, Math.max(b + t * 51, b + t * 54), z + 2, SILVERD);
      for (int i = 0; i < 4; i++) {
         double q = x - 3.5 + i * 2.33;
         s.bar(v(q, b + t * 53, z + 1.2), v(q, b + t * 67, z + 3), v(1, 0, 0), 1.25, 1.2, SILVERL);
         s.shard(v(q, b + t * 66.6, z + 2.9), v(q, b + t * 71, z + 2.8), 1.3, SILVERL);
      }
   }

   private static void crumb(SculptProps s) {
      s.at(0, 0, 0, 0, 1.45);
      s.bone("hips", "root", v(0, 15, -4));
      for (int d = -1; d <= 1; d += 2) {
         String n = side(d);
         s.bone("leg" + n, "hips", v(d * 8, 15, -4));
         s.limb(v(d * 7, 17, -4), v(d * 10.5, 9, 3), 10, FUR);
         s.limb(v(d * 7.4, 18, -6), v(d * 10, 12, -2), 11.4, FURD);
         s.bone("shin" + n, "leg" + n, v(d * 10.5, 9, 3));
         s.limb(v(d * 10.5, 9, 3), v(d * 10, 2.6, -3.6), 5, FURD);
         s.bone("foot" + n, "shin" + n, v(d * 10, 2.6, -3.6));
         s.box(d * 10 - 2.6, 0, -5, d * 10 + 2.6, 2.6, 9, PINKD);
         for (int i = -1; i <= 1; i++) {
            s.limb(v(d * 10 + i * 1.8, 1.4, 8), v(d * 10 + i * 2.6, .9, 13), 1.4, PINK);
            s.shard(v(d * 10 + i * 2.6, .9, 12.6), v(d * 10 + i * 2.9, .4, 15.4), .8, BONEW);
         }
      }
      // pear-shaped and hunched
      s.bone("hips", "root", null);
      s.box(-10.5, 10, -9.5, 10.5, 24, 7.5, FUR);
      s.box(-7, 8, -8, 7, 11, 6, FURD);
      s.bone("belly", "hips", v(0, 18, 4));
      s.box(-8.6, 13, 6, 8.6, 24, 9.4, BELLY);
      s.box(-7, 14.6, 9, 7, 22.6, 10.8, BELLY);
      s.box(-6.4, 11.4, 6, 6.4, 13.4, 8.8, BELLY);
      s.box(-.5, 17.4, 10.6, .5, 18.4, 11, PINKD);
      for (int i = 0; i < 6; i++) {
         s.bar(v(-6 + i * 2.4, 26, 8.2), v(-6.6 + i * 2.6, 21.6 - hash(i, 7, 7), 10.8), v(1, 0, 0), 2, .8, i % 2 == 0 ? BELLY : FUR);
      }
      s.bone("torso", "hips", v(0, 23, -2));
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(d * 9.6, 26, 5), v(d * 9.8, 12, 6.6), v(1, 0, 0), 2.6, 4, FUR);
      }
      s.box(-9.4, 23, -10.5, 9.4, 34, 6.4, FUR);
      s.box(-7, 24, 5.4, 7, 34, 8.6, BELLY);
      s.box(-8.4, 33, -10, 8.4, 42, 5, FURD);
      s.box(-5, 33, 4, 5, 41, 7, BELLY);
      for (int r = 0; r < 6; r++) {
         s.bone(r < 3 ? "torso" : "hips", "root", null);
         for (int i = 0; i < 7; i++) {
            double x = -9 + i * 3 + (r & 1) * 1.4, y = 38 - r * 5;
            s.bar(v(x, y + 3, -9.6 - Math.min(r, 3) * .5), v(x * 1.08, y - 3.4 - 2 * hash(i, r, 1), -12 - 1.6 * hash(i, r, 2)), v(1, 0, 0), 3.2, 1.2, (i + r) % 3 == 0 ? FUR : FURD);
         }
      }
      for (int d = -1; d <= 1; d += 2) {
         for (int r = 0; r < 4; r++) {
            s.bone(r < 2 ? "torso" : "hips", "root", null);
            for (int i = 0; i < 4; i++) {
               s.bar(v(d * 10.2, 31 - r * 5, -7 + i * 4), v(d * (11.8 + hash(i, r, 5)), 25 - r * 5 - 2 * hash(i, r, 4), -7.6 + i * 4), v(0, 0, 1), 3.4, 1, (i + r) % 2 == 0 ? FURD : FUR);
            }
         }
      }
      s.bone("torso", "hips", null);
      s.disc(v(-5.6, 30.6, 9), v(0, 0, 1), 2.6, .8, 6, BUTTON);
      for (int i = 0; i < 4; i++) {
         s.box(-6.2 + (i & 1) * 1.1, 30 + (i >> 1) * 1.1, 9.2, -5.9 + (i & 1) * 1.1, 30.4 + (i >> 1) * 1.1, 9.6, INK);
      }
      // a napkin for a mantle, knotted at the throat
      for (int k = 0; k < 7; k++) {
         double x = (k - 3) * 3.7;
         for (int half = 0; half < 2; half++) {
            int j0 = half * 4;
            double hang = 43 - j0 * 4.8 - (k == 3 ? 0 : .6 * Math.abs(k - 3));
            s.bone("m" + k + (half == 0 ? "" : "b"), half == 0 ? "torso" : "m" + k, v(x * (1 + j0 * .11), hang, -10.4 - j0 * 1.5));
            for (int j = j0; j < j0 + 4; j++) {
               if (j == 7 && hash(k, 3, 3) > .5) {
                  continue;
               }
               double w = 1 + j * .11, y = 43 - j * 4.8 - (k == 3 ? 0 : .6 * Math.abs(k - 3)), z = -10.4 - j * 1.5 - (k & 1) * .8;
               Mat m = (k & 1) == 0 && (j & 1) == 0 ? CHECKR : (k & 1) == 1 && (j & 1) == 1 ? CHECKW : CHECKP;
               s.bar(v(x * w, y, z), v(x * (w + .11), y - 5, z - 1.6), v(1, 0, 0), 4.1, .8, m);
            }
         }
      }
      s.bone("torso", "hips", null);
      for (int d = -1; d <= 1; d += 2) {
         for (int j = 0; j < 5; j++) {
            double t0 = j / 5.0, t1 = (j + 1.1) / 5.0;
            double[] a = v(d * 11.4, 44, -8), b = v(d * 1.6, 37, 8);
            for (int q = 0; q < 2; q++) {
               s.bar(v(a[0] + (b[0] - a[0]) * t0, a[1] - 7 * t0 - q * 3, a[2] + 16 * t0 + 2.4 * Math.sin(t0 * 3)),
                  v(a[0] + (b[0] - a[0]) * t1, a[1] - 7 * t1 - q * 3, a[2] + 16 * t1 + 2.4 * Math.sin(Math.min(1, t1) * 3)), v(0, 1, 0), 3.4, 1.2, (j + q & 1) == 0 ? CHECKR : CHECKW);
            }
         }
      }
      s.box(-2.2, 33, 8, 2.2, 37.4, 11.4, CHECKR);
      s.bar(v(-1, 34, 10.6), v(-4.4, 25.6, 11.6), v(1, 0, 0), 3.4, .8, CHECKW);
      s.bar(v(1, 34, 10.8), v(3.4, 27, 12), v(1, 0, 0), 3.2, .8, CHECKP);
      // the head: long, low, all nose
      s.bone("head", "torso", v(0, 42, 0));
      s.box(-6, 40, -4, 6, 52, 8, FUR);
      s.box(-6.8, 41, 0, 6.8, 48, 7, FURD);
      s.bar(v(0, 47.4, 7), v(0, 43.6, 17), v(1, 0, 0), 8.4, 7.4, FUR);
      s.bar(v(0, 46, 16), v(0, 43.4, 21), v(1, 0, 0), 5.6, 5, FUR);
      s.bar(v(0, 49.4, 6), v(0, 46.6, 18), v(1, 0, 0), 4.4, 2, FURD);
      s.box(-1.7, 42.6, 20.4, 1.7, 45.4, 22.6, PINK);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * .85 - .75, 37.4, 18.6, d * .85 + .75, 42.4, 19.8, TOOTH);
         s.box(d * 4.6 - 1.1, 47.6, 8.4, d * 4.6 + 1.1, 49.8, 10, FURD);
         for (int i = 0; i < 4; i++) {
            s.limb(v(d * 2.4, 43.6 + i * .5, 18.4), v(d * (12 + i), 40.6 + i * 3.2, 17 - i), .3, BONEW);
         }
         for (int i = 0; i < 3; i++) {
            s.bar(v(d * 5.6, 46 - i * 2, 4 - i * 2), v(d * 8.4, 42 - i * 2.4, 2 - i * 2), v(0, 0, 1), 3, 1, FUR);
         }
         s.bone("ear" + side(d), "head", v(d * 6, 51, 1));
         s.disc(v(d * 9, 54.4, .6), v(d * .25, .1, 1), 5.8, 1.2, 7, FURD);
         s.disc(v(d * 9, 54.2, 1.3), v(d * .25, .1, 1), 4.3, 1, 7, PINKD);
         s.limb(v(d * 5, 50, 1), v(d * 7, 52.4, .8), 3.4, FUR);
         s.bone("head", "torso", null);
      }
      s.bone("jaw", "head", v(0, 42, 7));
      s.bar(v(0, 41.4, 8), v(0, 39.4, 17), v(1, 0, 0), 5, 2.2, BELLY);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * .7 - .6, 39.8, 16, d * .7 + .6, 42.2, 17, TOOTH);
      }
      s.bone("eye", "head", v(0, 48.6, 10));
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 4.7 - .7, 48, 9.6, d * 4.7 + .7, 49.4, 10.6, INK);
         s.box(d * 4.6 - .2, 48.8, 10.5, d * 4.6 + .25, 49.2, 10.75, GLINT);
      }
      s.bone("eyer", "head", v(0, 48.6, 10));
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 4.7 - .75, 47.95, 9.6, d * 4.7 + .75, 49.45, 10.7, EYER);
      }
      // what is seen of him when he is not there
      s.bone("stare", "root", v(0, 22, 20));
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 4.7 - 1, 21, 19, d * 4.7 + 1, 23.2, 20.2, EYER);
      }
      // the crown: somebody's ring
      s.bone("crown", "head", v(0, 52.4, 2));
      double[] c = v(0, 53.4, 2), n = norm(v(.12, 1, .16));
      s.ring(c, n, 5.6, 1.1, 2.6, 16, GOLDM, 0);
      s.ring(v(c[0], c[1] + 1.4, c[2] + .2), n, 5.8, .8, .7, 16, GOLDD, 0);
      s.ring(v(c[0], c[1] - 1.2, c[2] - .2), n, 5.8, .8, .7, 16, GOLDD, 0);
      s.box(-2.4, 52.4, 7.4, 2.4, 56.6, 9, GOLDD);
      for (int i = 0; i < 4; i++) {
         s.limb(v(i < 2 ? -2.3 : 2.3, i % 2 == 0 ? 52.6 : 57, 8.6), v(i < 2 ? -1.9 : 1.9, i % 2 == 0 ? 53 : 56.6, 10.6), .8, GOLDM);
      }
      s.bar(v(0, 52.6, 10), v(0, 57, 10), v(1, 0, 0), 4.2, 2, GEMB);
      s.bar(v(0, 53.3, 11), v(0, 56.3, 11), v(1, 0, 0), 2.8, 1.4, GEMB);
      // arms; the fork stands in the right hand, its butt behind him when he levels it
      for (int d = -1; d <= 1; d += 2) {
         String w = side(d);
         double[] sh = v(d * 9.4, 38, 0), el = v(d * 14.4, 28.4, 1), wr = v(d * 13, 25, 11.4);
         s.bone("arm" + w, "torso", sh);
         s.limb(sh, el, 6.4, FUR);
         s.bone("fore" + w, "arm" + w, el);
         s.limb(el, wr, 4.4, FURD);
         s.limb(mix(el, wr, .8), wr, 3.2, PINKD);
         s.bone("hand" + w, "fore" + w, wr);
         for (int i = 0; i < 4; i++) {
            double[] a = v(wr[0] + (i - 1.5) * .9, wr[1] - .8, wr[2] + 1), b = v(wr[0] + (i - 1.5) * 1.6, wr[1] - 2.8, wr[2] + 3.2);
            s.limb(wr, a, 1.6, PINK);
            s.limb(a, b, 1.2, PINK);
            s.shard(b, v(b[0], b[1] - 2.2, b[2] + 1), .7, BONEW);
         }
      }
      // levelled: its prongs to +z, held a third of the way along
      s.bone("fork", "handR", v(-13, 24, 14));
      forkAhead(s, -13, 23.6, 14);
      // his tail, and the knot of his court
      double[][] t = {v(0, 11, -9), v(2, 7, -16), v(5, 3.6, -23), v(8, 2.2, -29), v(10, 2, -34)};
      String on = "hips";
      for (int i = 0; i + 1 < t.length; i++) {
         s.bone("tail" + i, on, t[i]);
         s.limb(t[i], t[i + 1], 3.8 - i * .5, i % 2 == 0 ? PINK : PINKD);
         on = "tail" + i;
      }
      knot(s, 10, 2.6, -36);
   }

   private static void forkAhead(Sculpt s, double x, double y, double z) {
      double b = z - 24;
      s.limb(v(x, y, b), v(x, y, b + 44), 1.9, SILVER);
      s.limb(v(x, y, b - 1), v(x, y, b + 8), 3, SILVERD);
      s.bar(v(x, y, b + 43), v(x, y + 1, b + 53), v(1, 0, 0), 7, 1.4, SILVER);
      s.bar(v(x, y, b + 40), v(x, y + .3, b + 46), v(1, 0, 0), 4, 1.6, SILVERL);
      s.box(x - 4, y + .2, b + 51, x + 4, y + 1.8, b + 54, SILVERD);
      for (int i = 0; i < 4; i++) {
         double q = x - 3.5 + i * 2.33;
         s.bar(v(q, y + 1, b + 53), v(q, y + 2.6, b + 67), v(1, 0, 0), 1.25, 1.2, SILVERL);
         s.shard(v(q, y + 2.5, b + 66.6), v(q, y + 2.4, b + 71), 1.3, SILVERL);
      }
   }

   /** The knot, on the end of the tail, and on it the five of his court: c0 to c4, each with its string. */
   private static void knot(Sculpt s, double x, double y, double z) {
      s.bone("knot", "tail3", v(x, y, z));
      for (int i = 0; i < 9; i++) {
         double a = i * 2.4, b = a + 1.9;
         s.limb(v(x + Math.cos(a) * 2.4, y + (i % 3 - 1) * 1.2, z + Math.sin(a) * 2.4), v(x + Math.cos(b) * 2.4, y + ((i + 1) % 3 - 1) * 1.2, z + Math.sin(b) * 2.4), 1.3, i % 2 == 0 ? PINK : PINKD);
      }
      for (int i = 0; i < 5; i++) {
         double a = Math.toRadians(-90 + (i - 2) * 58), r = 11 + 2 * hash(i, 1, 7), c = Math.cos(a), q = Math.sin(a);
         s.bone("c" + i, "knot", v(x + c * 2.4, y, z + q * 2.4));
         s.limb(v(x + c * 2.4, y, z + q * 2.4), v(x + c * (r - 4), 1.6, z + q * (r - 4)), .9, PINK);
         double k = 1.45;
         s.at((x + c * r) * k / 16, 0, (z + q * r) * k / 16, 90 - Math.toDegrees(a), k);
         Mat f = i % 2 == 0 ? FURD : FUR;
         s.box(-2.4, .8, -4, 2.4, 5.4, 3, f);
         s.box(-1.9, 1, 2.6, 1.9, 4.6, 5.6, FUR);
         s.bar(v(0, 2.8, 5), v(0, 2.2, 8), v(1, 0, 0), 2, 1.8, FUR);
         s.box(-.4, 2, 7.8, .4, 2.8, 8.5, PINK);
         for (int d = -1; d <= 1; d += 2) {
            s.box(d * 1.4 - .4, 3.4, 5.4, d * 1.4 + .4, 4.1, 5.9, EYER);
            s.disc(v(d * 2, 5.4, 3), v(0, .2, 1), 1.4, .5, 4, PINKD);
            s.limb(v(d * 2, 1.4, 1), v(d * 3, 0, 2.6), .9, PINK);
            s.limb(v(d * 2, 1.4, -3), v(d * 3.2, 0, -2), 1.1, PINK);
         }
         s.at(0, 0, 0, 0, k);
      }
   }
}
