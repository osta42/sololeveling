package com.sololeveling;

import static com.sololeveling.Sculpt.cross;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/**
 * The people of floor 11: the audience kept in the ice, and what has become of a few of them. In units of 1/16 block,
 * feet at 0, facing south. All who are kept lean 8 degrees and rest their hands at 1.1 blocks, on a rail that is not there.
 */
final class Floor11Figures {
   static final Mat NIGHT = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x1c2338, 0x171d30, 0x232b44), SOOT = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x1e2026, 0x191b20, 0x26282f),
      WINE = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x401c2b, 0x361724, 0x4b2434), MOSS = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x203832, 0x1a2f2a, 0x28443c),
      DOVE = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x545c6c, 0x4a5160, 0x606979), PLUM = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x33244a, 0x2b1e3f, 0x3d2c57),
      GLOVE = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0xdbe3e9, 0xcdd6dd, 0xe8eef2), SHIRT = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0xbfc9d2, 0xb1bcc6, 0xcdd6de),
      FACE = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0xa7b0b8, 0x9ca6af, 0xb2bbc2), LID = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x4b535e, 0x444b55),
      DARKHAIR = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x2a2523, 0x231f1d, 0x332d2a), GREYHAIR = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x858a92, 0x777c84, 0x949aa2),
      ICE = Sculpt.mat(Sculpt.CRYSTAL, .2, 1, 0x9fd3ee, 0x86c1e2, 0xc2e8f9), DEEPICE = Sculpt.mat(Sculpt.CRYSTAL, .12, 1, 0x6f9fba, 0x5d8ba6, 0x88b6cf),
      CLOUD = Sculpt.mat(Sculpt.ROCK, .1, 0, 0x9db9c8, 0x8eabbc, 0xb0c9d6), RIME = Sculpt.mat(Sculpt.ROCK, 0, 0, 0xdde8ef, 0xcfdce5, 0xebf3f7),
      UNDER = Sculpt.mat(Sculpt.CLOTH, .05, 0, 0x56718a, 0x4c667e, 0x617d96), SHADOW = Sculpt.mat(Sculpt.CLOTH, 0, 0, 0x14202c, 0x101a25),
      FROST = Sculpt.mat(Sculpt.CLOTH, .2, 0, 0xd4e6f0, 0xc3d9e6, 0xe4f1f8), LENS = Sculpt.mat(Sculpt.GLOW, 3, 0, 0xd8f2ff), WAKEFUL = Sculpt.mat(Sculpt.GLOW, 2, 0, 0xe8f6ff),
      HOLLOW = Sculpt.mat(Sculpt.GLOW, .7, 0, 0xc4e9fb);
   private static final Mat[] COATS = {NIGHT, SOOT, SOOT, NIGHT, DOVE}, GOWNS = {WINE, MOSS, PLUM, DOVE, NIGHT};

   private Floor11Figures() {
   }

   // ---------------------------------------------------------------- the kept

   /**
    * One of the kept, 1.9 high. {@code lod} 0 is whole, 1 for the upper rows, 2 for far away. Drawn a little back from its
    * place, so that its hands stay in the hollow of its block.
    */
   static void kept(SculptProps s, double x, double y, double z, double turn, int seed, int lod) {
      s.at(x, y, z, turn, 1);
      int body = (int)(hash(seed, 3, 11) * 6), head = (int)(hash(seed, 5, 12) * 4);
      boolean gown = body >= 3;
      Mat cloth = gown ? GOWNS[(int)(hash(seed, 7, 13) * 5)] : COATS[(int)(hash(seed, 7, 13) * 5)], hair = hash(seed, 9, 14) < .5 ? DARKHAIR : GREYHAIR;
      double b = -4;
      if (lod == 2) {
         s.bar(v(0, 0, b + (gown ? .5 : 1)), v(0, 14, b + 1.8), v(1, 0, 0), gown ? 9 : 5, gown ? 7 : 3.4, cloth);
         s.bar(v(0, 13, b + 1.6), v(0, 24, b + 3.4), v(1, 0, 0), 8.4, 4, cloth);
         s.bar(v(0, 24.4, b + 3.6), v(0, 30, b + 5), v(1, 0, 0), 4, 4, head == 0 ? hair : FACE);
         return;
      }
      if (lod == 1) {
         if (gown) {
            s.bar(v(0, 0, b + .4), v(0, 9, b + 1.2), v(1, 0, 0), 10, 8, cloth);
            s.bar(v(0, 6, b + .8), v(0, 15, b + 2), v(1, 0, 0), 7, 5.6, cloth);
         } else {
            s.bar(v(-1.8, 0, b), v(-1.7, 14, b + 1.8), v(1, 0, 0), 2.7, 2.8, cloth);
            s.bar(v(1.8, 0, b), v(1.7, 14, b + 1.8), v(1, 0, 0), 2.7, 2.8, cloth);
         }
         s.bar(v(0, 13, b + 1.6), v(0, 24, b + 3.4), v(1, 0, 0), 7, 4, cloth);
         s.bar(v(0, 24.6, b + 3.6), v(0, 29.8, b + 5), v(1, 0, 0), 3.9, 4.2, FACE);
         s.bar(v(0, 28.2, b + 4.2), v(0, 30.8, b + 4.6), v(1, 0, 0), 4.4, 4.8, hair);
         for (int q = -1; q <= 1; q += 2) {
            s.limb(v(q * 4.3, 22.6, b + 3), v(q * 4, 17.6, b + 8.4), 2, cloth);
         }
         s.bar(v(-4.4, 17.5, b + 8.6), v(4.4, 17.5, b + 8.6), v(0, 0, 1), 1.8, 1, GLOVE);
         return;
      }
      if (gown) {
         for (int i = 0; i < 7; i++) {
            double a = Math.PI * 2 * (i + .5) / 7, c = Math.cos(a), q = Math.sin(a), low = .2 + .9 * hash(i, seed, 2);
            s.bar(v(c * 2.4, 14.6, b + 1.9 + q * 1.8), v(c * 5, low, b + .6 + q * 3.6), v(-q, 0, c), 4.6, 1, cloth);
         }
         s.bar(v(0, .3, b + .5), v(0, 13, b + 1.8), v(1, 0, 0), 5.6, 4.4, cloth);
         s.bar(v(0, 13.6, b - .6), v(0, 7, b - 2.4), v(1, 0, 0), 4.4, 2.2, cloth);
         s.bar(v(0, 14, b + 1.8), v(0, 22.4, b + 3), v(1, 0, 0), 5.4, 3.6, cloth);
         s.bar(v(-3, 14.4, b + 2), v(3, 14.4, b + 2), v(0, 0, 1), 4.4, 1.2, Sculpt.OLDBRASS);
         s.bar(v(-3.8, 21.8, b + 3), v(3.8, 21.8, b + 3), v(0, 0, 1), 3.4, 2.2, body == 5 ? GLOVE : cloth);
      } else {
         for (int q = -1; q <= 1; q += 2) {
            s.bar(v(q * 1.9, .8, b), v(q * 1.7, 13.6, b + 1.8), v(1, 0, 0), 2.7, 3, cloth);
            s.box(q * 1.9 - 1.3, 0, b - 1.2, q * 1.9 + 1.3, 1.5, b + 3.2, SOOT);
            s.bar(v(q * 1.5, 14.8, b - .2), v(q * 2.3, body == 1 ? 3.4 : 6, b - 1.7), v(1, 0, 0), 2.8, .7, cloth);
            s.bar(v(q * 1.1, 14.5, b + 4.2), v(q * 2.4, 22.6, b + 5.1), v(1, 0, 0), 1.5, .5, cloth);
         }
         s.bar(v(0, 12.8, b + 1.7), v(0, 23, b + 3.1), v(1, 0, 0), 6.3, 3.9, cloth);
         s.bar(v(0, 15, b + 3.9), v(0, 22.8, b + 4.9), v(1, 0, 0), 2.2, .6, SHIRT);
         s.bar(v(-4.2, 22.5, b + 3), v(4.2, 22.5, b + 3), v(0, 0, 1), 3.7, 2.1, cloth);
      }
      s.bar(v(0, 23, b + 3.3), v(0, 25.2, b + 3.8), v(1, 0, 0), 2.9, 2.9, gown ? FACE : SHIRT);
      // the head: bowed, the eyes on something below
      s.bar(v(0, 24.6, b + 3.9), v(0, 29.6, b + 4.9), v(1, 0, 0), 3.6, 3.9, FACE);
      s.bar(v(0, 24.5, b + 5), v(0, 26, b + 5.6), v(1, 0, 0), 2.6, 2.4, FACE);
      s.bar(v(0, 26, b + 7), v(0, 27.7, b + 6.9), v(1, 0, 0), .7, .7, FACE);
      s.box(-1.3, 27.2, b + 6.3, -.5, 27.6, b + 6.9, LID);
      s.box(.5, 27.2, b + 6.3, 1.3, 27.6, b + 6.9, LID);
      switch (head) {
         case 0 -> {
            s.bar(v(0, 28.4, b + 3.9), v(0, 30.4, b + 4.4), v(1, 0, 0), 4.1, 4.5, hair);
            s.bar(v(0, 25.6, b + 2.4), v(0, 29.6, b + 3), v(1, 0, 0), 3.9, 1.4, hair);
         }
         case 1 -> {
            s.bar(v(0, 29, b + 4.4), v(0, 30.1, b + 4.7), v(1, 0, 0), 3.2, 3.4, FACE);
            for (int q = -1; q <= 1; q += 2) {
               s.bar(v(q * 1.9, 25, b + 5), v(q * 1.9, 28.4, b + 4.4), v(0, 0, 1), 1.8, .7, hair);
            }
         }
         case 2 -> {
            s.bar(v(0, 27.8, b + 3.6), v(0, 30.3, b + 4.4), v(1, 0, 0), 4.3, 4.5, hair);
            s.disc(v(0, 30.2, b + 2.2), v(0, 1, -.5), 1.7, 2, 3, hair);
            s.bar(v(1, 30, b + 2.6), v(2.4, 32.6, b + 1.4), v(1, 0, 0), .7, .4, Sculpt.OLDBRASS);
         }
         default -> {
            s.disc(v(0, 29.7, b + 4.6), v(0, 1, .14), 3.1, .5, 4, SOOT);
            s.disc(v(0, 31.6, b + 4.8), v(0, 1, .14), 2, 3.6, 4, SOOT);
         }
      }
      // the arms, and the hands on the rail
      for (int q = -1; q <= 1; q += 2) {
         s.limb(v(q * 4.4, 22.2, b + 3), v(q * 5, 17.9, b + 4), gown ? 1.6 : 2, gown && body == 4 ? FACE : cloth);
         s.limb(v(q * 5, 17.9, b + 3.6), v(q * 3.2, 17.7, b + 8), gown ? 1.5 : 1.8, gown ? GLOVE : cloth);
         s.box(q * 3 - 1, 17.1, b + 7.2, q * 3 + 1, 18, b + 9.8, GLOVE);
      }
      if (body == 4) {
         // a muff made for a child, with no child
         s.disc(v(0, 18.6, b + 9), v(1, 0, 0), 1.3, 3, 4, GLOVE);
      }
   }

   /** Someone behind a wiped pane: no more than a dark shape. */
   static void shadow(SculptProps s, double x, double y, double z, double turn) {
      s.at(x, y, z, turn, 1);
      s.bar(v(0, 0, -2.6), v(0, 13, -1.6), v(1, 0, 0), 5.6, 3.6, SHADOW);
      s.bar(v(0, 12, -1.8), v(0, 23, 0), v(1, 0, 0), 7.4, 3.8, SHADOW);
      s.bar(v(0, 23.6, .2), v(0, 29.6, 1.4), v(1, 0, 0), 3.8, 4.2, SHADOW);
      s.limb(v(-4.2, 22, 0), v(-3.4, 17.6, 5.4), 2, SHADOW);
      s.limb(v(4.2, 22, 0), v(3.4, 17.6, 5.4), 2, SHADOW);
      s.bar(v(-4, 17.5, 5.6), v(4, 17.5, 5.6), v(0, 0, 1), 1.8, 1, UNDER);
   }

   // ---------------------------------------------------------------- the figure on the trolley

   /** 35208, as they stand in the block: the one of all these whose head and eyes are bones of their own. */
   static void waiting(SculptProps s, double y) {
      s.at(0, y, 0, 0, 1);
      s.bone("figure", "root", v(0, 0, 0));
      double b = -4;
      for (int i = 0; i < 11; i++) {
         double a = Math.PI * 2 * (i + .5) / 11, c = Math.cos(a), q = Math.sin(a);
         s.bar(v(c * 2.8, 15, b + 1.9 + q * 2), v(c * 4.6, 2.4 + 1.2 * hash(i, 4, 4), b + .8 + q * 3.2), v(-q, 0, c), 3, .9, NIGHT);
      }
      for (int q = -1; q <= 1; q += 2) {
         s.box(q * 1.8 - 1.2, 0, b - 1, q * 1.8 + 1.2, 1.6, b + 3.4, SOOT);
         s.bar(v(q * 1.8, 1, b + .2), v(q * 1.7, 14, b + 1.7), v(1, 0, 0), 2.6, 2.8, SOOT);
         s.bar(v(q * 1.2, 14.6, b + 4.3), v(q * 2.6, 22.8, b + 5.2), v(1, .3 * q, 0), 1.7, .6, NIGHT);
         s.limb(v(q * 4.5, 22.4, b + 3), v(q * 5.1, 18, b + 4), 2.1, NIGHT);
         s.limb(v(q * 5.1, 18, b + 3.6), v(q * 3.2, 17.8, b + 7.8), 1.9, NIGHT);
         s.bar(v(q * 3.6, 17.8, b + 7), v(q * 3.3, 17.8, b + 7.8), v(1, 0, 0), 2.2, 2.2, SHIRT);
         s.box(q * 3 - 1, 17.1, b + 7.6, q * 3 + 1, 18, b + 9.4, GLOVE);
         for (int f = 0; f < 4; f++) {
            s.box(q * 3 - .95 + f * .5, 16.9, b + 9.2, q * 3 - .55 + f * .5, 17.7, b + 10.6 - Math.abs(f - 1.5) * .3, GLOVE);
         }
      }
      s.bar(v(0, 12.8, b + 1.7), v(0, 23, b + 3.1), v(1, 0, 0), 6.5, 4.1, NIGHT);
      s.bar(v(0, 15, b + 3.9), v(0, 23, b + 5), v(1, 0, 0), 2.4, .7, SHIRT);
      s.bar(v(-4.3, 22.6, b + 3), v(4.3, 22.6, b + 3), v(0, 0, 1), 3.9, 2.1, NIGHT);
      // the scarf, once round
      s.disc(v(0, 24, b + 3.5), v(0, 1, .15), 2.7, 1.8, 5, GLOVE);
      s.bar(v(-1.4, 23.6, b + 5.8), v(-1.8, 16.6, b + 5.2), v(1, 0, 0), 1.9, .6, GLOVE);
      s.bone("head", "figure", v(0, 24.4, b + 3.8));
      face(s, 24.4, b + 3.8, false);
      s.bone("eyes", "head", v(0, 27.6, b + 5));
      for (int q = -1; q <= 1; q += 2) {
         s.box(q * .95 - .3, 27.2, b + 5.7, q * .95 + .3, 27.8, b + 5.98, SOOT);
      }
      // what is left when they have gone: the shape of them in the ice
      s.bone("hollow", "root", v(0, 0, 0));
      s.bar(v(0, .2, b + .6), v(0, 14, b + 1.8), v(1, 0, 0), 7.4, 5.2, HOLLOW);
      s.bar(v(0, 13, b + 1.7), v(0, 23.2, b + 3.1), v(1, 0, 0), 7, 4.4, HOLLOW);
      s.bar(v(-4.8, 22.4, b + 3), v(4.8, 22.4, b + 3), v(0, 0, 1), 4, 2.4, HOLLOW);
      s.bar(v(0, 24, b + 3.6), v(0, 29.8, b + 4.6), v(1, 0, 0), 4.2, 4.6, HOLLOW);
      for (int q = -1; q <= 1; q += 2) {
         s.limb(v(q * 4.6, 22.2, b + 3), v(q * 5.1, 18, b + 4), 2.4, HOLLOW);
         s.limb(v(q * 5.1, 18, b + 3.6), v(q * 3.2, 17.7, b + 8.4), 2.1, HOLLOW);
         s.box(q * 3 - 1.2, 17, b + 7.8, q * 3 + 1.2, 18.2, b + 10.4, HOLLOW);
      }
   }

   /** An ordinary, calm face on a neck at this height; the eyes' whites, and no eyes yet. */
   private static void face(SculptProps s, double y, double z, boolean big) {
      double k = big ? 1.12 : 1;
      s.box(-1.3 * k, y - .8, z - 1.2, 1.3 * k, y + 1.2, z + 1.1, FACE);
      s.box(-1.9 * k, y + 1.2, z - 2, 1.9 * k, y + 5.6 * k, z + 1.8, FACE);
      s.box(-1.45 * k, y + .3, z - .8, 1.45 * k, y + 1.6, z + 1.7, FACE);
      s.box(-.4, y + 1.9, z + 1.7, .4, y + 3.5 * k, z + 2.35, FACE);
      s.box(-.8, y + 1.15, z + 1.72, .8, y + 1.4, z + 1.9, LID);
      for (int q = -1; q <= 1; q += 2) {
         s.box(q * .95 * k - .5, y + 2.75 * k, z + 1.72, q * .95 * k + .5, y + 3.45 * k, z + 1.84, WAKEFUL);
         s.box(q * .95 * k - .62, y + 3.6 * k, z + 1.7, q * .95 * k + .62, y + 3.9 * k, z + 2.02, DARKHAIR);
         s.box(q * 2 * k - .25, y + 2.2, z - .6, q * 2 * k + .25, y + 3.8 * k, z + .4, FACE);
         s.box(q * 1.95 * k - .2, y + 2.6 * k, z - 1.6, q * 1.95 * k + .2, y + 5 * k, z + .9, DARKHAIR);
      }
      s.bar(v(0, y + 4.8 * k, z + .9), v(0, y + 6.3 * k, z - .6), v(1, 0, 0), 4.2 * k, 1.8, DARKHAIR);
      s.box(-2.1 * k, y + 5 * k, z - 2.4, 2.1 * k, y + 6.2 * k, z + .6, DARKHAIR);
      s.box(-2 * k, y + 1.8, z - 2.6, 2 * k, y + 5.6 * k, z - 1.6, DARKHAIR);
      // the skin of clear ice over one cheek
      s.bar(v(1.8 * k, y + .8, z + 1.2), v(1.5 * k, y + 4.6 * k, z + 1.9), v(1, 0, -.6), 1.3, .4, ICE);
      s.shard(v(1.9 * k, y + 4.6 * k, z), v(2.6 * k, y + 7 * k, z - .8), .9, ICE);
   }

   // ---------------------------------------------------------------- the Standee

   /** 2.2 high, half glazed, and the ledge of ice it leaned on. */
   static void standee(SculptProps s, boolean gown) {
      s.at(0, 0, 0, 0, 1);
      Mat cloth = gown ? WINE : NIGHT, under = gown ? PLUM : SOOT;
      for (int q = -1; q <= 1; q += 2) {
         s.bone(q < 0 ? "legL" : "legR", "root", v(q * 2.3, 16, 0));
         s.bar(v(q * 2.3, 16.4, 0), v(q * 2.4, 8.6, .5), v(1, 0, 0), 3.4, 3.6, under);
         s.bar(v(q * 2.4, 9, .5), v(q * 2.4, 1.4, 0), v(1, 0, 0), 2.8, 3, under);
         s.box(q * 2.4 - 1.5, 0, -1.6, q * 2.4 + 1.5, 1.8, 3.6, SOOT);
         s.box(q * 2.4 - 1.2, .2, 3.4, q * 2.4 + 1.2, 1.3, 4.6, SOOT);
      }
      s.bone("legL", "", null);
      s.shard(v(-3.4, .4, .4), v(-4.4, 12.5, .8), 3, ICE);
      s.shard(v(-2.4, 0, 2.4), v(-3, 7.4, 3.6), 2.6, DEEPICE);
      s.shard(v(-3.6, 0, -1.8), v(-5.2, 6, -2.8), 2.2, ICE);
      s.bone("body", "root", v(0, 16, 0));
      s.bone("skirt", "body", v(0, 17, 0));
      if (gown) {
         for (int layer = 0; layer < 2; layer++) {
            int n = layer == 0 ? 11 : 9;
            for (int i = 0; i < n; i++) {
               double a = Math.PI * 2 * (i + layer * .5) / n, c = Math.cos(a), q = Math.sin(a), low = layer == 0 ? .6 + 1.6 * hash(i, 2, 21) : 6 + 3 * hash(i, 3, 21);
               s.bar(v(c * 3, 17.6, q * 2.4), v(c * (layer == 0 ? 7.4 : 6.6), low, q * (layer == 0 ? 6 : 5.4) - .6), v(-q, 0, c), layer == 0 ? 4.6 : 4, layer == 0 ? .9 : .7, layer == 0 ? cloth : under);
            }
         }
         s.disc(v(0, 17.4, 0), v(0, 1, 0), 3.7, 1.6, 5, Sculpt.OLDBRASS);
         s.bar(v(0, 17, -2.4), v(0, 9.4, -6), v(1, 0, 0), 5.6, 2.6, cloth);
         s.bar(v(-1.6, 16.6, -3.6), v(-2.8, 5, -7), v(1, .2, 0), 2, .6, under);
      } else {
         for (int q = -1; q <= 1; q += 2) {
            s.bar(v(q * 1.9, 18, -1.8), v(q * 2.9, 4.6, -3.8), v(1, .1 * q, 0), 3.6, .8, cloth);
            s.bar(v(q * 3.4, 18, -.6), v(q * 4.4, 8.4, -2), v(.4, 0, q), 3, .8, cloth);
            s.disc(v(q * 1.6, 17.8, -2.6), v(0, 0, 1), .6, .5, 3, Sculpt.OLDBRASS);
         }
      }
      // ice down one side of it: half the outline is glass
      s.shard(v(-3.4, 18, 0), v(-6.6, 3.4, 1.4), 3.2, ICE);
      s.shard(v(-3, 17, 2), v(-5, 6.4, 4.4), 2.6, DEEPICE);
      s.shard(v(-3, 17.4, -2), v(-6, 7.6, -4.4), 2.4, ICE);
      s.bone("body", "", null);
      s.bar(v(0, 15, 0), v(0, 21, .6), v(1, 0, 0), gown ? 6 : 7, gown ? 4.4 : 4.8, cloth);
      s.bar(v(0, 20, .5), v(0, 27.4, 1.6), v(1, 0, 0), gown ? 7 : 8.2, gown ? 4.6 : 5.2, cloth);
      s.bar(v(-5.2, 26.6, 1.5), v(5.2, 26.6, 1.5), v(0, 0, 1), 4.4, 2.2, cloth);
      if (gown) {
         for (int q = -1; q <= 1; q += 2) {
            s.shard(v(q * 3.4, 26.6, 1.4), v(q * 7, 28.4, .8), 3.4, cloth);
            s.bar(v(q * 4.8, 27.8, 2), v(q * .7, 20.4, 3.7), v(1, 0, 0), 2.2, .6, under);
         }
         s.disc(v(0, 25, 4), v(0, 0, 1), .8, .6, 4, Sculpt.OLDBRASS);
      } else {
         s.bar(v(0, 18.4, 2.9), v(0, 27, 4.2), v(1, 0, 0), 3, .8, SHIRT);
         for (int q = -1; q <= 1; q += 2) {
            s.bar(v(q * 1.1, 17.6, 3.3), v(q * 3.2, 27.2, 4.4), v(1, .2 * q, 0), 2, .7, cloth);
            s.bar(v(q * 1.4, 15.4, 2.8), v(q * 1.5, 19, 3.2), v(1, 0, 0), 2.4, .6, DOVE);
         }
         s.box(-1.5, 26.4, 4, -.2, 27.6, 5, SHIRT);
         s.box(.2, 26.4, 4, 1.5, 27.6, 5, SHIRT);
         for (int i = 0; i < 3; i++) {
            s.box(-.25, 20 + i * 2.1, 3.7 + i * .3, .25, 20.5 + i * 2.1, 4 + i * .3, Sculpt.OLDBRASS);
         }
      }
      // the glaze: plates over the left shoulder and breast, icicle-sharp behind
      s.bar(v(-3.6, 17, 1.4), v(-4.2, 27, 2.6), v(0, 0, 1), 5, 1.4, ICE);
      s.bar(v(-2.6, 18, 3.4), v(-3.4, 26, 4.6), v(1, 0, 0), 3, .8, ICE);
      s.shard(v(-4.4, 26, .4), v(-8, 32.4, -1.4), 3.2, ICE);
      s.shard(v(-3.4, 26.4, -.8), v(-5.4, 33.6, -3.6), 2.6, DEEPICE);
      s.shard(v(-4.6, 24, -1), v(-9, 27, -3.6), 2.4, ICE);
      s.shard(v(-2, 24, -1.8), v(-3, 29, -5), 2.2, ICE);
      s.bone("head", "body", v(0, 27.6, 1.8));
      s.box(-1.6, 27, .4, 1.6, 29.4, 3.4, gown ? FACE : SHIRT);
      s.bar(v(0, 28.8, 2.2), v(0, 34.4, 2.9), v(1, 0, 0), 4.3, 4.6, FACE);
      s.bar(v(0, 28.6, 3.6), v(0, 30.4, 4), v(1, 0, 0), 3.1, 2.6, FACE);
      s.box(-.45, 30.6, 5, .45, 32.4, 5.7, FACE);
      s.box(-1, 29.7, 4.9, 1, 30, 5.3, LID);
      for (int q = -1; q <= 1; q += 2) {
         s.box(q * 1.2 - .6, 31.7, 4.8, q * 1.2 + .6, 32.1, 5.25, LID);
         s.box(q * 1.2 - .4, 31.35, 4.82, q * 1.2 + .4, 31.7, 5.12, WAKEFUL);
         s.box(q * 1.2 - .7, 32.6, 4.7, q * 1.2 + .7, 32.9, 5.4, GREYHAIR);
      }
      if (gown) {
         s.bar(v(0, 33.2, .8), v(0, 35.6, 2.6), v(1, 0, 0), 5, 4.6, GREYHAIR);
         s.disc(v(0, 35.8, .4), v(0, 1, -.5), 2.3, 2.6, 4, GREYHAIR);
         s.bar(v(0, 29.4, .2), v(0, 34, .4), v(1, 0, 0), 4.6, 1.6, GREYHAIR);
         for (int i = 0; i < 5; i++) {
            s.limb(v(-1.6 + i * .8, 36, -.2), v(-3 + i * 1.5, 39.4 - Math.abs(i - 2) * .6, -1.8), .5, i == 2 ? Sculpt.BRASS : Sculpt.OLDBRASS);
         }
         s.disc(v(0, 28, 2), v(0, 1, .1), 2.2, .7, 5, Sculpt.OLDBRASS);
      } else {
         s.bar(v(0, 33, 2), v(0, 35.2, 2.6), v(1, 0, 0), 4.8, 5, DARKHAIR);
         s.bar(v(0, 29.6, .3), v(0, 34.4, .6), v(1, 0, 0), 4.6, 1.5, DARKHAIR);
         s.bar(v(-2, 28.2, 3.8), v(-2.2, 26.6, 4), v(1, 0, 0), 1.6, .7, SHIRT);
         s.bar(v(2, 28.2, 3.8), v(2.2, 26.6, 4), v(1, 0, 0), 1.6, .7, SHIRT);
         for (int q = -1; q <= 1; q += 2) {
            s.bar(v(q * 2.2, 29.2, 3), v(q * 2.25, 33, 2.4), v(0, 0, 1), 1.6, .6, DARKHAIR);
         }
      }
      // half the head under ice
      s.bar(v(-2.3, 28.4, 2.4), v(-2.5, 34.8, 3), v(0, 0, 1), 5, 1.1, ICE);
      s.shard(v(-1.6, 34, 2), v(-3.8, 39, .8), 2.6, ICE);
      s.shard(v(-2.4, 32, 4.4), v(-3.4, 35.6, 5.8), 1.4, DEEPICE);
      // both arms and what they hold turn about the shoulders as one
      s.bone("reach", "body", v(0, 26.2, 1.6));
      for (int q = -1; q <= 1; q += 2) {
         double[] sh = v(q * 5.4, 26, 1.6), el = v(q * 6.8, 20.8, 3.8), wr = v(q * 5.6, 20, 9.2);
         s.bone(q < 0 ? "armL" : "armR", "reach", sh);
         s.limb(sh, el, 2.8, cloth);
         s.limb(mix(sh, el, .8), mix(el, wr, .3), 3.2, cloth);
         s.limb(el, wr, gown ? 2 : 2.4, gown ? GLOVE : cloth);
         s.limb(mix(el, wr, .72), mix(el, wr, .92), 2.9, gown ? Sculpt.OLDBRASS : SHIRT);
         s.box(q * 5.6 - 1.4, 19.2, 9, q * 5.6 + 1.4, 21.8, 11, GLOVE);
         for (int f = 0; f < 4; f++) {
            s.bar(v(q * 5.6 - 1.05 + f * .7, 21.8, 10.4), v(q * 5.6 - 1.05 + f * .7, 21.4, 12.8), v(1, 0, 0), .6, .7, GLOVE);
            s.bar(v(q * 5.6 - 1.05 + f * .7, 21.6, 12.6), v(q * 5.6 - 1.05 + f * .7, 19.6, 12.6), v(1, 0, 0), .6, .7, GLOVE);
         }
      }
      // an icicle out of the rail, in the right hand for the stab alone
      s.bone("spike", "armR", v(5.6, 20.6, 9));
      s.limb(v(5.6, 20.6, 6.4), v(5.6, 20.5, 12), 1.5, DEEPICE);
      s.shard(v(5.6, 20.5, 11), v(5.7, 20, 27), 1.9, ICE);
      s.shard(v(5.2, 20.9, 11.4), v(4.6, 22, 17), .9, FROST);
      s.bone("armL", "", null);
      s.shard(v(-5.6, 26.4, .8), v(-8.6, 20.4, 2.4), 2.8, ICE);
      s.shard(v(-6.8, 21.6, 3), v(-8, 19.6, 9), 1.9, ICE);
      s.bone("bar", "reach", v(0, 20.4, 11.2));
      s.bar(v(-11, 20.4, 11.2), v(11, 20.4, 11.2), v(0, 1, 0), 2.8, 2.5, ICE);
      s.bar(v(-9, 20.5, 11.3), v(8, 20.3, 11.1), v(0, 1, 1), 2.7, 2.7, DEEPICE);
      for (int i = 0; i < 6; i++) {
         double x = -9 + i * 3.6 + hash(i, 1, 23);
         s.shard(v(x, 19.4, 11.2), v(x + hash(i, 2, 23) - .5, 15.4 + 1.8 * hash(i, 3, 23), 11.3), 1.1, ICE);
      }
      for (int q = -1; q <= 1; q += 2) {
         s.bone(q < 0 ? "barL" : "barR", "bar", v(q * 11, 20.4, 11.2));
         s.bar(v(q * 10.6, 20.4, 11.2), v(q * 19, 20.6, 11.2), v(0, 1, 0), 2.7, 2.4, ICE);
         s.shard(v(q * 15, 20.5, 11.2), v(q * 21.4, 20.9 + q * .5, 11), 2.6, DEEPICE);
         s.shard(v(q * 17, 20.2, 11.6), v(q * 20.6, 18.4, 12.4), 1.7, ICE);
         for (int i = 0; i < 2; i++) {
            s.shard(v(q * (13 + i * 3.4), 19.4, 11.2), v(q * (13.3 + i * 3.4), 14.8 + i * 1.6, 11.3), 1.2, ICE);
         }
      }
   }

   // ---------------------------------------------------------------- the Fanwing

   /** Ribs in each of its fans. */
   static final int RIBS = 8;

   /** Opera glasses for a body, two open fans for wings; the ribs are bones, made pointing straight out. */
   static void fanwing(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("body", "root", v(0, 7, 0));
      for (int q = -1; q <= 1; q += 2) {
         s.limb(v(q * 1.9, 7, -4), v(q * 1.9, 7, 1), 2.4, Sculpt.OLDBRASS);
         s.disc(v(q * 1.9, 7, 0), v(0, 0, 1), 1.6, 3.4, 5, Sculpt.BRASS);
         s.disc(v(q * 1.9, 7, 2.6), v(0, 0, 1), 2.1, 3, 6, Sculpt.OLDBRASS);
         s.disc(v(q * 1.9, 7, 4.2), v(0, 0, 1), 2.4, .8, 6, Sculpt.BRASS);
         s.disc(v(q * 1.9, 7, 4.55), v(0, 0, 1), 1.75, .5, 6, SHADOW);
         // dark glass, and one cold light that slides over it
         s.bar(v(q * 1.9 - 1.1, 7.2, 4.84), v(q * 1.9 - .2, 8.1, 4.84), v(1, -1, 0), .55, .12, LENS);
         s.box(q * 1.9 + .5, 5.9, 4.78, q * 1.9 + .95, 6.3, 4.9, LENS);
         s.disc(v(q * 1.9, 7, -4.2), v(0, 0, 1), 1.7, .9, 5, Sculpt.BRASS);
         s.disc(v(q * 1.9, 7, -3), v(0, 0, 1), 1.4, .5, 5, Sculpt.GOLD);
      }
      s.bar(v(-1.4, 7.6, .6), v(1.4, 7.6, .6), v(0, 0, 1), 1.2, .8, Sculpt.BRASS);
      s.bar(v(-1.4, 6.2, 2.8), v(1.4, 6.2, 2.8), v(0, 0, 1), 1.2, .8, Sculpt.OLDBRASS);
      s.bar(v(0, 7, -3.4), v(0, 7, 2.4), v(1, 0, 0), .8, .8, Sculpt.BRASS);
      // a ruff of frost, the collar of a cloak
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9;
         s.shard(v(Math.cos(a) * 1.6, 7 + Math.sin(a) * 1.2, -2.4), v(Math.cos(a) * 4.2, 7 + Math.sin(a) * 3.2, -5.6 - (i & 1)), 1.4, i % 2 == 0 ? FROST : ICE);
      }
      s.bone("screw", "body", v(0, 8.6, -1));
      s.disc(v(0, 8.6, -1), v(0, 0, 1), .9, 1.5, 5, Sculpt.GOLD);
      s.bone("feelL", "body", v(-1, 8.6, 3));
      s.limb(v(-1, 8.6, 3), v(-3.6, 12.6, 6.4), .35, Sculpt.OLDBRASS);
      s.shard(v(-3.4, 12.2, 6), v(-5, 14.2, 8), .8, FROST);
      s.bone("feelR", "body", v(1, 8.6, 3));
      s.limb(v(1, 8.6, 3), v(3.6, 12.6, 6.4), .35, Sculpt.OLDBRASS);
      s.shard(v(3.4, 12.2, 6), v(5, 14.2, 8), .8, FROST);
      // legs: the thin chains they hung from
      for (int i = 0; i < 4; i++) {
         double x = i < 2 ? -1.8 : 1.8, z = i % 2 == 0 ? 1.6 : -2;
         s.bone("leg" + i, "body", v(x, 5.6, z));
         for (int k = 0; k < 6; k++) {
            s.bar(v(x, 5.6 - k * .95, z), v(x, 4.7 - k * .95, z), (k & 1) == 0 ? v(1, 0, 0) : v(0, 0, 1), .8, .25, Sculpt.OLDBRASS);
         }
         s.disc(v(x, -.3, z), v(0, 0, 1), .55, .3, 3, Sculpt.BRASS);
      }
      // the block that grows in its chains, to be dropped
      s.bone("load", "body", v(0, 1, 0));
      s.box(-5.4, -10, -5.4, 5.4, .6, 5.4, ICE);
      s.box(-4.4, -10.7, -4.6, 4.8, 1.1, 4.4, DEEPICE);
      s.box(-5.9, -7.4, -4, 5.9, -3, 4.6, ICE);
      for (int i = 0; i < 4; i++) {
         double x = (i & 1) == 0 ? -3.6 : 3.4, z = i < 2 ? -3.2 : 3.6;
         s.shard(v(x, -9.6, z), v(x * 1.1, -14 - 2 * hash(i, 4, 51), z), 2, i % 2 == 0 ? ICE : FROST);
      }
      s.bar(v(-5.6, .9, 0), v(5.6, .9, 0), v(0, 0, 1), 1.2, .6, RIME);
      s.bar(v(0, 1, -5.6), v(0, 1, 5.6), v(1, 0, 0), 1.2, .6, RIME);
      for (int side = 0; side < 2; side++) {
         double q = side == 0 ? -1 : 1;
         String w = side == 0 ? "wL" : "wR";
         s.bone(w, "body", v(q * 2.6, 8.4, -1.6));
         s.disc(v(q * 2.8, 8.4, -1.6), v(0, 0, 1), 1.1, 2.6, 5, Sculpt.BRASS);
         for (int i = 0; i < RIBS; i++) {
            double z = -1.6 - (i - 3.5) * .26, x0 = q * 2.8, len = 19 - Math.abs(i - 3.5) * .5;
            s.bone(w + i, w, v(x0, 8.4, -1.6));
            s.bar(v(x0, 8.4, z), v(x0 + q * len, 8.4, z), v(0, 1, 0), .7, .3, SOOT);
            // the leaf between this rib and the next: narrow at the pin, wide and scalloped at the rim
            s.bar(v(x0 + q * 5, 9, z - .1), v(x0 + q * (len - 1), 9.7, z - .1), v(0, 1, 0), 2.8, .14, FROST);
            s.bar(v(x0 + q * 10.5, 9.8, z - .16), v(x0 + q * (len + .5), 10.6, z - .16), v(0, 1, 0), 3.6, .14, FROST);
            s.bar(v(x0 + q * (len - 4.6), 10, z - .22), v(x0 + q * (len - 3.6), 10.1, z - .22), v(0, 1, 0), 4.2, .16, ICE);
            s.shard(v(x0 + q * (len - 1), 9.8, z), v(x0 + q * (len + 2.4), 10.4, z), 1.2, i % 2 == 0 ? ICE : FROST);
         }
      }
   }

   // ---------------------------------------------------------------- the Slump

   /** Three who thawed and froze together: 3.4 high, walking on hands. */
   static void slump(SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      s.bone("hill", "root", v(0, 0, 0));
      // slabs that ran and set, ring over ring, each ring leaning a little more to its left
      for (int ring = 0; ring < 5; ring++) {
         int n = 10 - ring;
         double y0 = ring * 8.6 - 1, y1 = y0 + 15 - ring * .6, r0 = 21.5 - ring * 3.4, r1 = 17.5 - ring * 3.5, lean = -ring * 1.6;
         for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * (i + ring * .5) / n, c = Math.cos(a), q = Math.sin(a), h = hash(i, ring, 31);
            double wide = Math.PI * 2 * r0 / n * 1.12;
            s.bar(v(c * r0 + lean, Math.max(0, y0), q * r0 * .82), v(c * r1 + lean - 1.6, y1 + h * 4, q * r1 * .82), v(-q, .12 * (h - .5), c), wide, 5 + 2 * h, (i + ring) % 4 == 0 ? DEEPICE : CLOUD);
         }
      }
      s.box(-14, 1, -11, 13, 26, 11, CLOUD);
      s.box(-14, 24, -7, 6, 44, 7, CLOUD);
      s.shard(v(-8, 38, 0), v(-11, 54, 1), 9, CLOUD);
      s.shard(v(-4, 36, -4), v(-5, 49, -6), 7, DEEPICE);
      // the drape of the last thaw: long tongues down its flanks
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12 + .2, c = Math.cos(a), q = Math.sin(a), top = 26 + 12 * hash(i, 2, 32);
         s.shard(v(c * 12 - 4, top, q * 10), v(c * 21 - 1, 2 + 8 * hash(i, 3, 32), q * 17.6), 3.4, i % 3 == 0 ? RIME : ICE);
      }
      // rime where nothing has run for long
      for (int i = 0; i < 7; i++) {
         s.box(-16 + i * 3.4, 38 - i * 3.6 + 3 * hash(i, 4, 33), -5 + i * .5, -10.6 + i * 3.6, 41.4 - i * 3.7 + 3 * hash(i, 4, 33), 2 + i * .6, RIME);
      }
      // three heads close together under the skin of it, and the shoulders below them
      double[][] heads = {{-7, 33, 9.6}, {0.6, 29.4, 11.8}, {-5.2, 23.4, 14}};
      for (int i = 0; i < 3; i++) {
         double x = heads[i][0], y = heads[i][1], z = heads[i][2], t = i == 0 ? -.3 : i == 1 ? .35 : 0;
         s.bone("face" + i, "hill", v(x, y, z));
         s.bar(v(x - 5 + t, y - 6, z - 1), v(x + 5 + t, y - 6.6, z - 1), v(0, 0, 1), 4, 4, UNDER);
         s.bar(v(x, y - 4, z), v(x + t * 3, y + 3.4, z + .4), v(1, 0, t), 5, 5, UNDER);
         s.bar(v(x + t, y - 4.4, z + 1), v(x + t, y - 2, z + 1.4), v(1, 0, t), 3.6, 3.6, UNDER);
         s.bar(v(x + t * 4, y - 1.8, z + 2.6), v(x + t * 4, y + .8, z + 2.6), v(1, 0, 0), .9, 1.2, UNDER);
         for (int q = -1; q <= 1; q += 2) {
            s.box(x + q * 1.3 + t * 3 - .7, y + .2, z + 2.4, x + q * 1.3 + t * 3 + .7, y + .8, z + 3, SHADOW);
         }
         s.box(x + t * 3 - 1, y - 2.9, z + 2.4, x + t * 3 + 1, y - 2.4, z + 3, SHADOW);
         s.bar(v(x, y + 2.6, z - .6), v(x + t * 3, y + 5, z), v(1, 0, t), 5.6, 5.4, SHADOW);
         // the ice over them, broken by breath
         s.shard(v(x - 3.6, y - 6, z + 2), v(x - 3, y + 5, z + 2.4), 2, ICE);
         s.shard(v(x + 3.8, y - 7, z + 1.6), v(x + 3.4, y + 4, z + 2), 2.2, DEEPICE);
      }
      // five arms at the wrong heights. The first three strike, the last two carry it with the first
      double[][][] arms = {{v(14, 30, 6), v(25, 34, 12), v(25, 20, 22)}, {v(-15, 38, 5), v(-26, 41, 10), v(-27, 27, 20)}, {v(8, 17, 12), v(15, 19, 21), v(11, 6, 27)},
         {v(-16, 16, 8), v(-26, 14, 13), v(-24, 1.6, 18)}, {v(18, 12, -2), v(28, 12, -1), v(27, 1.6, 4)}};
      Mat[] sleeves = {NIGHT, WINE, SOOT, SOOT, MOSS};
      for (int i = 0; i < 5; i++) {
         double[] sh = arms[i][0], el = arms[i][1], wr = arms[i][2];
         s.bone("arm" + i, "root", sh);
         s.limb(sh, el, 5, sleeves[i]);
         s.disc(mix(sh, el, .12), norm(Sculpt.sub(el, sh)), 4.6, 3.4, 6, ICE);
         s.shard(mix(sh, el, .2), v(el[0], el[1] + 5, el[2] - 3), 3, DEEPICE);
         s.disc(el, norm(v(.3, 1, .2)), 2.9, 4.6, 5, sleeves[i]);
         s.bone("fore" + i, "arm" + i, el);
         s.limb(el, wr, 4, sleeves[i]);
         s.limb(mix(el, wr, .74), mix(el, wr, .88), 4.8, SHIRT);
         s.shard(mix(el, wr, .15), mix(el, wr, .8), 2.6, ICE);
         double[] d = norm(Sculpt.sub(wr, el)), side = norm(cross(d, v(0, 0, 1)));
         double[] palm = v(wr[0] + d[0] * 2.6, Math.max(1.3, wr[1] + d[1] * 2.6), wr[2] + d[2] * 2.6 + 1.4);
         s.limb(wr, palm, 4.6, GLOVE);
         for (int f = 0; f < 5; f++) {
            double o = (f - 2) * 1.15;
            boolean ground = i > 2;
            double[] k = v(palm[0] + side[0] * o, Math.max(.7, palm[1] + (ground ? -.4 : -1.6)), palm[2] + 3 - Math.abs(f - 2) * .5);
            double[] e = v(k[0] + side[0] * o * .5, Math.max(.4, k[1] - (ground ? .3 : 3)), k[2] + 2.6);
            s.limb(palm, k, 1.2, GLOVE);
            s.limb(k, e, 1, GLOVE);
         }
      }
      // in a draught: glass on every edge
      s.bone("glass", "hill", v(0, 0, 0));
      for (int i = 0; i < 18; i++) {
         double a = i * 2.39996, up = i / 18.0, r = 21 - up * 14, y = 5 + up * 40;
         s.shard(v(Math.cos(a) * r * .8 - up * 7, y, Math.sin(a) * r * .66), v(Math.cos(a) * (r + 9) - up * 9, y + 9 + 5 * hash(i, 5, 34), Math.sin(a) * (r + 7) * .8), 3.6, ICE);
      }
      // the handful it throws
      s.bone("ball", "fore0", v(25, 18, 24));
      s.box(18.6, 11.8, 17.6, 31.4, 24.4, 30.4, RIME);
      s.box(17.2, 13.6, 19.4, 32.8, 22.6, 28.6, FROST);
      s.box(20.4, 10.4, 19.6, 29.6, 25.8, 28.4, FROST);
      s.box(20.2, 13.8, 16.2, 29.8, 22.4, 31.8, RIME);
      s.shard(v(21, 22, 26), v(17.4, 28, 29), 2.4, ICE);
      s.shard(v(29, 14, 28), v(33.6, 10.6, 32), 2.2, DEEPICE);
      // over a warm grate: it runs
      s.bone("drip", "hill", v(0, 0, 0));
      for (int i = 0; i < 14; i++) {
         double a = Math.PI * 2 * i / 14 + .1, r = 22 + 4 * hash(i, 6, 35);
         s.disc(v(Math.cos(a) * r, .4 + (i & 1) * .3, Math.sin(a) * r * .84), v(0, 1, 0), 4 + 2 * hash(i, 7, 35), .7, 4, DEEPICE);
         s.shard(v(Math.cos(a) * 15 - 2, 20 + 8 * hash(i, 8, 35), Math.sin(a) * 13), v(Math.cos(a) * 21, 2, Math.sin(a) * 18), 2, DEEPICE);
      }
      // who was in it: apart at last
      for (int i = 0; i < 3; i++) {
         s.at(0, 0, 0, 0, 1);
         double x = -13 + i * 13, z = i == 1 ? 6 : -3;
         s.bone("one" + i, "root", v(x, 0, z));
         s.force = FROST;
         kept(s, x / 16.0, 0, z / 16.0 + .25, (i - 1) * 14, 40 + i * 7, 0);
         s.force = null;
      }
      s.at(0, 0, 0, 0, 1);
   }

   // ---------------------------------------------------------------- the Understudy

   /** 2.5 high, upright, empty-handed: every tool of ice is there, and shown only for its blow. */
   static void understudy(SculptProps s, boolean kept) {
      s.at(0, 0, 0, 0, 1);
      for (int q = -1; q <= 1; q += 2) {
         String side = q < 0 ? "L" : "R";
         s.bone("leg" + side, "root", v(q * 2.1, 20, 0));
         s.bar(v(q * 2.1, 20.4, 0), v(q * 2.2, 10.6, .4), v(1, 0, 0), 3.4, 3.7, SOOT);
         s.bone("shin" + side, "leg" + side, v(q * 2.2, 10.8, .4));
         s.bar(v(q * 2.2, 11.2, .4), v(q * 2.2, 1.6, 0), v(1, 0, 0), 2.8, 3, SOOT);
         s.box(q * 2.2 - 1.4, 0, -1.8, q * 2.2 + 1.4, 2, 3.4, SOOT);
         s.box(q * 2.2 - 1.1, .1, 3.2, q * 2.2 + 1.1, 1.4, 5, SOOT);
         s.box(q * 2.2 - 1.45, 1.9, -1.5, q * 2.2 + 1.45, 2.8, 1.6, GLOVE);
      }
      s.bone("body", "root", v(0, 20, 0));
      // the coat: long panels that hang and swing, open in front
      for (int i = 0; i < 4; i++) {
         s.bone("coat" + i, "body", v(i % 2 == 0 ? -3 : 3, 21, i < 2 ? -1.4 : 1.4));
      }
      for (int i = 0; i < 14; i++) {
         double a = Math.PI * 2 * (i + .5) / 14, c = Math.cos(a), q = Math.sin(a);
         if (q > .84) {
            continue;
         }
         s.bone("coat" + ((c < 0 ? 0 : 1) + (q < .1 ? 0 : 2)), "", null);
         double low = 3 + 1.6 * hash(i, 1, 41);
         s.bar(v(c * 3.9, 22, q * 2.8), v(c * 6.2, low, q * 4.8 - .6), v(-q, 0, c), 3.2, .9, NIGHT);
         s.bar(v(c * 5.9, low + 2.6, q * 4.7 - .5), v(c * 6.35, low - .1, q * 5 - .6), v(-q, 0, c), 3.3, 1.1, SOOT);
         s.bar(v(c * 4.4, 20, q * 3.2), v(c * 5.4, 11, q * 4), v(-q, 0, c), 2, 1.4, NIGHT);
      }
      s.bone("body", "", null);
      s.bar(v(0, 19, 0), v(0, 25, .2), v(1, 0, 0), 6.8, 4.6, NIGHT);
      s.bar(v(0, 24, .2), v(0, 32.4, .2), v(1, 0, 0), 8.2, 5, NIGHT);
      s.bar(v(-5.4, 31.8, 0), v(5.4, 31.8, 0), v(0, 0, 1), 4.6, 2.4, NIGHT);
      s.bar(v(0, 22, 2.4), v(0, 32, 2.8), v(1, 0, 0), 2.8, .8, SHIRT);
      s.bar(v(0, 20.4, 2.3), v(0, 25, 2.7), v(1, 0, 0), 4.2, .8, DOVE);
      for (int q = -1; q <= 1; q += 2) {
         s.bar(v(q * 1.3, 20.8, 2.8), v(q * 3.3, 32.2, 2.9), v(1, .24 * q, 0), 2.3, .8, NIGHT);
         s.bar(v(q * 2.6, 27.4, 3.1), v(q * 4.1, 31.8, 3), v(1, .5 * q, 0), 1.7, .5, SOOT);
         for (int i = 0; i < 3; i++) {
            s.disc(v(q * (1.9 + i * .3), 22 + i * 2.4, 3.4), v(0, 0, 1), .45, .4, 3, Sculpt.OLDBRASS);
         }
         // clear ice on the shoulders, like snow that would not melt
         s.shard(v(q * 3.4, 32.4, -.4), v(q * 7, 33.6, -1.4), 1.8, ICE);
         s.shard(v(q * 4.6, 32.2, .8), v(q * 6.4, 34.6, 0), 1.3, DEEPICE);
      }
      s.disc(v(0, 26.4, 3.2), v(0, 0, 1), .3, .4, 3, Sculpt.OLDBRASS);
      s.box(3, 27.6, 2.9, 4, 28.8, 3.4, GLOVE);
      // the scarf, frozen in a wind that is not blowing
      s.disc(v(0, 33.4, .2), v(0, 1, .1), 3.1, 2, 6, GLOVE);
      s.bone("scarf", "body", v(2, 33.2, -1.4));
      double[][] wind = {{2, 33.2, -1.8}, {5.4, 34, -4.4}, {9.2, 33.2, -5.8}, {12.8, 34.6, -7.4}, {16, 36.8, -7.6}, {18.6, 37.2, -9}};
      for (int i = 1; i < wind.length; i++) {
         s.bar(wind[i - 1], wind[i], v(0, 1, .25 * (i % 2 == 0 ? 1 : -1)), 3.1 - i * .12, .6, GLOVE);
         s.shard(wind[i], v(wind[i][0] + .6, wind[i][1] - 3.6, wind[i][2]), .7, ICE);
      }
      for (int i = 0; i < 4; i++) {
         s.limb(v(18.4, 38.2 - i * .7, -8.9), v(20.2, 38.6 - i * .9, -9.6 + i * .2), .3, GLOVE);
      }
      s.bone("head", "body", v(0, 34, .2));
      face(s, 34, .2, true);
      for (int q = -1; q <= 1; q += 2) {
         s.box(q * 1.06 - .32, 37.1, 2.0, q * 1.06 + .32, 37.8, 2.14, SOOT);
      }
      for (int q = -1; q <= 1; q += 2) {
         String side = q < 0 ? "L" : "R";
         double[] sh = v(q * 5.6, 31.4, 0), el = v(q * 7, 24.6, .2), wr = v(q * 7.2, 18.4, 2);
         s.bone("arm" + side, "body", sh);
         s.limb(sh, el, 2.9, NIGHT);
         s.disc(sh, v(1, 0, 0), 1.9, 2.6, 5, NIGHT);
         s.bone("fore" + side, "arm" + side, el);
         s.limb(v(el[0], el[1] + .8, el[2]), wr, 2.6, NIGHT);
         s.limb(mix(el, wr, .76), mix(el, wr, .97), 3.3, SOOT);
         s.limb(mix(el, wr, .9), mix(el, wr, 1.08), 2.7, SHIRT);
         s.bone("hand" + side, "fore" + side, wr);
         s.box(q * 7.2 - 1.1, 15.6, 1.2, q * 7.2 + 1.1, 18, 3.4, GLOVE);
         s.limb(v(q * 6.4, 17, 3), v(q * 5.9, 14.8, 4.2), .75, GLOVE);
         for (int f = 0; f < 4; f++) {
            double z = 1.3 + f * .66;
            s.bone(f == 0 ? "point" + side : "hand" + side, "hand" + side, v(q * 7.2, 15.8, 3.3));
            double zz = f == 0 ? 3.3 : z - .3;
            s.limb(v(q * 7.2, 15.8, zz), v(q * 7, 13.7, zz + .2), .7, GLOVE);
            s.limb(v(q * 7, 13.9, zz + .2), v(q * 6.7, 12, zz + .5), .6, GLOVE);
         }
      }
      if (!kept) {
         tools(s);
      } else {
         // clear ice closing over them from the feet: ring over ring
         for (int ring = 0; ring < 6; ring++) {
            s.bone("shell" + ring, "root", v(0, ring * 7, 0));
            int n = 7 - ring / 2;
            for (int i = 0; i < n; i++) {
               double a = Math.PI * 2 * (i + ring * .5) / n, c = Math.cos(a), q = Math.sin(a), r = 11.4 - ring * .8;
               // open in front, so that they are seen in it
               if (q > .5 && ring > 0) {
                  continue;
               }
               s.shard(v(c * r, ring * 6 - 1, q * r), v(c * (r + 1.4) * .92, ring * 6 + 10 + 4 * hash(i, ring, 43), q * (r + 1) * .92), 4.6 - ring * .3, (i + ring) % 3 == 0 ? DEEPICE : ICE);
            }
         }
      }
   }

   private static void tools(SculptProps s) {
      // the scalpel: a splinter out of the right hand
      s.bone("scalpel", "handR", v(7, 15, 3));
      s.limb(v(7, 16, 1), v(7, 14.2, 6), 1, DEEPICE);
      s.bar(v(7, 14.3, 5.6), v(7, 11.6, 16), v(0, 1, .3), 2.2, .5, ICE);
      s.shard(v(7, 12.6, 12), v(7, 10, 21), 1.5, ICE);
      // the saw: half a disc with teeth, as the great one on the arm
      s.bone("saw", "handR", v(7, 14, 3));
      s.limb(v(7, 16.4, 1), v(7, 12, 6), 1.6, DEEPICE);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * (i + .5) / 9 - .3, c = Math.cos(a), q = Math.sin(a);
         s.bar(v(7, 9 + c * 2, 8 + q * 2), v(7, 9 + c * 13, 8 + q * 13), v(0, -q, c), 5, .7, i % 2 == 0 ? ICE : DEEPICE);
         s.shard(v(7, 9 + c * 12, 8 + q * 12), v(7, 9 + c * 16.4 - q * 1.4, 8 + q * 16.4 + c * 1.4), 2, ICE);
      }
      s.disc(v(7, 9, 8), v(1, 0, 0), 3, 1.6, 6, DEEPICE);
      // the hook: from one crooked finger of the left hand
      s.bone("hook", "handL", v(-7, 13, 4));
      double[] last = v(-7, 14, 3.6);
      double[][] hook = {v(-7, 10, 6), v(-7, 5, 7), v(-7, 1.4, 9), v(-7, .4, 12.6), v(-7, 2.4, 15.4), v(-7, 6.4, 16)};
      for (int i = 0; i < hook.length; i++) {
         s.limb(last, hook[i], 1.7 - i * .2, i % 2 == 0 ? ICE : DEEPICE);
         last = hook[i];
      }
      s.shard(hook[4], v(-7, 9.6, 15.4), 1.1, ICE);
      // what they have only seen here: the rail of the others, in both hands
      s.bone("rail", "body", v(0, 31.4, 0));
      s.bar(v(-20, 31.2, 13.4), v(20, 31.2, 13.4), v(0, 1, 0), 2.6, 2.4, ICE);
      s.bar(v(-15, 31.4, 13.6), v(14, 31, 13.2), v(0, 1, 1), 2.6, 2.6, DEEPICE);
      for (int q = -1; q <= 1; q += 2) {
         s.shard(v(q * 18, 31.2, 13.4), v(q * 26, 31.6, 13.2), 2.6, ICE);
      }
      for (int i = 0; i < 6; i++) {
         double x = -16 + i * 6.2 + hash(i, 1, 52);
         s.shard(v(x, 30.4, 13.4), v(x + .3, 26 + 1.6 * hash(i, 2, 52), 13.5), 1.1, i % 2 == 0 ? ICE : FROST);
      }
      // a long icicle
      s.bone("spike", "handR", v(7, 15, 3));
      s.limb(v(7, 15.4, .6), v(7, 14.4, 7), 1.7, DEEPICE);
      s.disc(v(7, 14.4, 6.6), v(0, -.1, 1), 1.7, .7, 5, FROST);
      s.shard(v(7, 14.4, 6.8), v(7, 12, 30), 2.1, ICE);
      // a handful of snow
      s.bone("ball", "handR", v(7, 14, 4));
      s.box(3.6, 9.6, 1.6, 10.4, 16, 8.4, RIME);
      s.box(2.8, 10.6, 2.6, 11.2, 15, 7.4, FROST);
      s.box(4.6, 8.8, 2.6, 9.4, 16.8, 7.4, FROST);
      s.shard(v(9, 11, 7), v(11.6, 9.4, 9.6), 1.4, ICE);
      // the needle: held like a pen, thumb on its head
      s.bone("needle", "handR", v(7, 15, 3));
      s.limb(v(7, 15.4, 2), v(7, 9, 2.4), 2, DEEPICE);
      s.disc(v(7, 16.4, 2), v(0, 1, 0), 1.6, .7, 5, ICE);
      s.shard(v(7, 9.4, 2.4), v(7, -2, 3), .9, ICE);
   }
}
