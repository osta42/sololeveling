package com.sololeveling;

import static com.sololeveling.Sculpt.CLOTH;
import static com.sololeveling.Sculpt.GLOW;
import static com.sololeveling.Sculpt.METAL;
import static com.sololeveling.Sculpt.ROCK;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.sub;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;
import java.util.List;

/**
 * What is carved in the Fox Wedding: the guests and the Groom, their shadows, lanterns and umbrellas, the straw rope, the
 * far trees and hills, and the rain itself. The figures are also what the concept picture is drawn with (tools/GateConceptE8.java).
 */
public final class GateE8Shapes {
   static final List<String> NAMES = List.of("hall", "linkboy", "rainkeeper", "dowry", "groom", "stone", "litter", "him", "pair", "guest", "hop", "flame", "gust", "leaves", "ring");
   /** Curtains of rain and how high each begins; lanterns in the hall; pieces of leaf; drops of a ring; streaks of a gust. */
   public static final int CURTAINS = 12, COMMON = GateE8Place.LAMPS.length, WAYS = GateE8Place.WAYLAMPS[0].length, LEAVES = 18, DROPS = 18, ROWS = 4;
   public static final float SKY = 18.0F;

   private GateE8Shapes() {
   }

   static void make(String name, SculptProps s) {
      s.at(0, 0, 0, 0, 1);
      switch (name) {
         case "hall" -> hall(s);
         case "linkboy" -> linkboy(s);
         case "rainkeeper" -> rainkeeper(s);
         case "dowry" -> dowry(s);
         case "groom" -> groom(s);
         case "stone" -> stone(s);
         case "litter" -> {
            s.at(0, 0, 0, 0, 1.25);
            litter(s);
         }
         case "him" -> {
            s.bone("him", "root", v(0, 0, 0));
            manShadow(s, 1.62);
         }
         case "pair" -> {
            s.bone("him", "root", v(0, 0, 0));
            manShadow(s, 1.62);
            s.bone("her", "root", v(0, 0, 0));
            foxShadow(s, 1.4);
         }
         case "guest" -> {
            guest(s);
            s.bone("shadow", "root", v(0, 0, 0));
            slab(s, 0, 0, 0, 17, 9, 1, .5);
            slab(s, 6, 14, 9, 21, 5, 1, .55);
            slab(s, -7, 6, -13, 14, 4.4, 1, .6);
         }
         case "hop", "flame" -> {
            s.bone("fire", "root", v(0, 0, 0));
            wisp(s, 0, 0, 0, 2.1);
         }
         case "gust" -> gust(s);
         case "leaves" -> leaves(s);
         case "ring" -> ring(s);
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- the figures

   static final Mat FUR = mat(CLOTH, .03, .1, 0xc8662c, 0xba5a24, 0xd67436), WHITE = mat(CLOTH, .1, .1, 0xf2ead8, 0xe8dfcb, 0xfaf4e6), SOCK = mat(CLOTH, 0, .1, 0x2c1c18, 0x241613), NOSE = mat(METAL, 0, .6, 0x17100f),
      SLIT = mat(GLOW, 1.3, 0, 0xffd870), INDIGO = mat(CLOTH, .02, .05, 0x2a3668, 0x232d5a, 0x334076), IVORY = mat(CLOTH, .06, .05, 0xe9dfc4, 0xddd2b4, 0xf3ebd4), PLUM = mat(CLOTH, .02, .05, 0x5c2a52, 0x4e2246, 0x6a3460), OCHRE = mat(CLOTH, .03, .05, 0xc89a48, 0xb88a3c, 0xd6aa58),
      BLACKC = mat(CLOTH, .01, .1, 0x1c1a24, 0x17151e, 0x24212d), LACQUER = mat(METAL, 0, .9, 0x17141a, 0x120f14, 0x1f1b23), GILDED = mat(METAL, .08, .9, 0xe0ae44, 0xcf9d38, 0xeebe58), STRAW = mat(CLOTH, .03, .1, 0xcdb072, 0xbc9f62, 0xdcc084), CANE = mat(CLOTH, .02, .3, 0x9c7a44, 0x8c6c3a),
      FOXFIRE = mat(GLOW, 1.5, 0, 0x6fd8ff, 0x8ae2ff, 0x58c8f6), FIREHEART = mat(GLOW, 2.2, 0, 0xe4faff), LAMPPAPER = mat(GLOW, .95, 0, 0xcdeef6, 0xbfe6f2), SHADOW = mat(CLOTH, 0, 0, 0x2b3324, 0x2b3324), GREYSTONE = mat(ROCK, .02, .05, 0x8f928a, 0x82857d, 0x9c9f96), LICHEN = mat(ROCK, .02, 0, 0x7c9048, 0x6e823e);

   // ---- what every fox has

   /** A fox's head, its middle at this height and depth. */
   static void face(SculptProps s, double y, double z, double k, Mat fur, boolean shut) {
      s.box(-4 * k, y, z - 4 * k, 4 * k, y + 6.6 * k, z + 3.4 * k, fur);
      s.box(-3.6 * k, y - .5 * k, z - 2 * k, 3.6 * k, y + 2 * k, z + 4 * k, WHITE);
      s.bar(v(0, y + 2.7 * k, z + 3 * k), v(0, y + 2.1 * k, z + 9.4 * k), v(1, 0, 0), 3.5 * k, 2.1 * k, fur);
      s.bar(v(0, y + 1.3 * k, z + 3 * k), v(0, y + 1.1 * k, z + 8.8 * k), v(1, 0, 0), 3 * k, 1.6 * k, WHITE);
      s.box(-.9 * k, y + 2 * k, z + 9 * k, .9 * k, y + 3.4 * k, z + 10.3 * k, NOSE);
      for (int e = -1; e <= 1; e += 2) {
         s.shard(v(e * 3 * k, y + 2.4 * k, z), v(e * 7.6 * k, y - .8 * k, z - 2.4 * k), 3.2 * k, WHITE);
         s.shard(v(e * 2.7 * k, y + 5.4 * k, z - k), v(e * 4.6 * k, y + 13.4 * k, z - 2.4 * k), 3.5 * k, fur);
         s.bar(v(e * 2.8 * k, y + 6.6 * k, z + .8 * k), v(e * 3.9 * k, y + 10.6 * k, z - .5 * k), v(1, 0, 0), 1.5 * k, .5 * k, SOCK);
         s.limb(v(e * 4.1 * k, y + 11.4 * k, z - 2.1 * k), v(e * 4.7 * k, y + 13.8 * k, z - 2.5 * k), 1.4 * k, SOCK);
         if (shut) {
            s.limb(v(e * 1.4 * k, y + 4.6 * k, z + 3.5 * k), v(e * 2.6 * k, y + 4 * k, z + 3.5 * k), .55 * k, SOCK);
            s.limb(v(e * 2.6 * k, y + 4 * k, z + 3.5 * k), v(e * 4 * k, y + 5 * k, z + 3 * k), .55 * k, SOCK);
            s.limb(v(e * 4.05 * k, y + 3.4 * k, z + 1.4 * k), v(e * 4.05 * k, y + 2.6 * k, z - 1.6 * k), .7 * k, GILDED);
         } else {
            s.limb(v(e * 1.5 * k, y + 3.9 * k, z + 3.5 * k), v(e * 3.6 * k, y + 5.1 * k, z + 3.1 * k), 1.05 * k, SOCK);
            s.limb(v(e * 1.7 * k, y + 4.1 * k, z + 3.75 * k), v(e * 3.3 * k, y + 5 * k, z + 3.4 * k), .7 * k, SLIT);
         }
      }
   }

   /** A brush of a tail in two bones, going back and up from here. */
   static void brush(SculptProps s, String name, String on, double y, double z, double k, Mat fur) {
      double[][] at = {{0, 0, 1.3}, {-1.2, -2.6, 2.1}, {-1.4, -5.4, 3}, {-.4, -8.2, 3.5}, {1.6, -10.8, 3.3}, {4.4, -12.6, 2.6}, {7.4, -13, 1.5}};
      s.bone(name, on, v(0, y, z));
      for (int i = 0; i + 1 < at.length; i++) {
         if (i == 3) {
            s.bone(name + "2", name, v(0, y + at[3][0] * k, z + at[3][1] * k));
         }
         double[] a = v(0, y + at[i][0] * k, z + at[i][1] * k), b = v(0, y + at[i + 1][0] * k, z + at[i + 1][1] * k);
         s.disc(mix(a, b, .5), sub(b, a), (at[i][2] + at[i + 1][2]) * .5 * k, 3.5 * k, 4, i >= 4 ? WHITE : fur);
      }
      s.shard(v(0, y + 7 * k, z - 13 * k), v(0, y + 10.6 * k, z - 12 * k), 2 * k, WHITE);
   }

   /** Legs, coat and arms of a fox on its hind feet; {@code robe} down to the ground, or a short coat. */
   static void upright(SculptProps s, String n, double k, Mat coat, Mat trim, boolean robe) {
      for (int e = -1; e <= 1; e += 2) {
         String side = e > 0 ? "L" : "R";
         s.bone(n + "leg" + side, n + "all", v(e * 2.1 * k, 9 * k, 0));
         s.limb(v(e * 2.1 * k, 9.4 * k, 0), v(e * 2.3 * k, 4.6 * k, -1.3 * k), 2.9 * k, FUR);
         s.limb(v(e * 2.3 * k, 5 * k, -1.3 * k), v(e * 2.3 * k, .8 * k, 0), 1.9 * k, SOCK);
         s.box(e * 2.3 * k - 1.3 * k, 0, -1.2 * k, e * 2.3 * k + 1.3 * k, 1.3 * k, 3.2 * k, SOCK);
      }
      s.bone(n + "body", n + "all", v(0, 9 * k, 0));
      double foot = robe ? 1.6 : 7.4;
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * (i + .5) / 8, c = Math.sin(a), d = Math.cos(a), r = robe ? 5.6 : 5;
         s.bar(v(c * r * k, foot * k, d * r * .86 * k), v(c * 3.4 * k, 12.4 * k, d * 2.9 * k), v(d, 0, -c), 4.3 * k, .9 * k, coat);
         s.bar(v(c * (r + .15) * k, foot * k, d * (r + .15) * .86 * k), v(c * (r - .1) * k, (foot + 1.3) * k, d * (r - .1) * .86 * k), v(d, 0, -c), 4.4 * k, 1.1 * k, trim);
      }
      s.box(-3.6 * k, 11.6 * k, -2.8 * k, 3.6 * k, 18 * k, 2.8 * k, coat);
      s.box(-4 * k, 11.4 * k, -3.2 * k, 4 * k, 13.4 * k, 3.2 * k, trim);
      s.box(-2.2 * k, 11 * k, -4.6 * k, 2.2 * k, 14.4 * k, -3 * k, trim);
      for (int e = -1; e <= 1; e += 2) {
         s.bar(v(e * 2.4 * k, 18.3 * k, 2.4 * k), v(-e * .7 * k, 13 * k, 3.1 * k), v(1, 0, 0), 1.3 * k, .7 * k, trim);
      }
      s.box(-1.3 * k, 15.6 * k, 2.2 * k, 1.3 * k, 18.6 * k, 3.4 * k, WHITE);
      for (int e = -1; e <= 1; e += 2) {
         String side = e > 0 ? "L" : "R";
         s.bone(n + "arm" + side, n + "body", v(e * 3.9 * k, 17 * k, 0));
         s.limb(v(e * 3.9 * k, 17 * k, 0), v(e * 5.2 * k, 12.6 * k, 2.6 * k), 2.7 * k, coat);
         s.bar(v(e * 5.2 * k, 13.4 * k, 1.6 * k), v(e * 5.2 * k, 12 * k, 6 * k), v(1, 0, 0), 2.8 * k, 3.6 * k, coat);
         s.bar(v(e * 5.2 * k, 11.9 * k, 5.2 * k), v(e * 5.2 * k, 11.7 * k, 6.4 * k), v(1, 0, 0), 3 * k, 3.9 * k, trim);
         s.disc(v(e * 5.2 * k, 12.6 * k, 7.2 * k), v(0, 0, 1), 1.3 * k, 1.8 * k, 4, SOCK);
      }
      s.bone(n + "head", n + "body", v(0, 18 * k, .4 * k));
      s.limb(v(0, 17.4 * k, 0), v(0, 19.6 * k, .6 * k), 3.6 * k, FUR);
   }

   /** What lies on the ground on the side away from the sun: this always is a fox. Long things point to +z. */
   static void foxShade(SculptProps s, double k) {
      s.bone("shadow", "root", v(0, 0, 0));
      foxShadow(s, k);
   }

   static void slab(SculptProps s, double x0, double z0, double x1, double z1, double wide, double k, double y) {
      s.bar(v(x0 * k, y, z0 * k), v(x1 * k, y, z1 * k), v(1, 0, 0), wide * k, .34, SHADOW);
   }

   /** Standing up, in a coat, with its ears and its brush. */
   static void foxShadow(SculptProps s, double k) {
      slab(s, 0, -2, 0, 8, 11, k, .5);
      slab(s, 0, 7, 0, 22, 9, k, .54);
      slab(s, 0, 20, 0, 31, 7.4, k, .5);
      slab(s, 0, 31, 0, 42, 9.4, k, .56);
      slab(s, -3, 38, -9, 41, 3.6, k, .52);
      for (int e = -1; e <= 1; e += 2) {
         slab(s, e * 2.9, 40, e * 4.6, 51, 3.8, k, .6);
         slab(s, e * 4.4, 49, e * 5.2, 55.4, 1.9, k, .64);
      }
      slab(s, 4, 9, 11, 15, 5, k, .58);
      slab(s, 10, 13, 14, 23, 6.2, k, .62);
      slab(s, 14, 22, 12.6, 31, 4.4, k, .66);
      slab(s, 12.8, 30, 11, 35, 2, k, .7);
   }

   /** A man, bareheaded, his hands at his sides. */
   static void manShadow(SculptProps s, double k) {
      for (int e = -1; e <= 1; e += 2) {
         slab(s, e * 3.4, -3, e * 2.9, 27, 3.6, k, .5 + e * .02);
         slab(s, e * 9.6, 25, e * 7, 46, 2.7, k, .58 + e * .02);
      }
      slab(s, 0, 25, 0, 33, 8.4, k, .55);
      slab(s, 0, 31, 0, 45, 9.8, k, .6);
      slab(s, 0, 42.6, 0, 47.4, 15.4, k, .65);
      slab(s, 0, 46, 0, 53, 2.8, k, .68);
      slab(s, 0, 51.6, 0, 61, 5.6, k, .72);
      slab(s, 0, 53, 0, 59.6, 7.6, k, .76);
   }

   /** Blue fire, about this high. */
   static void wisp(SculptProps s, double x, double y, double z, double k) {
      s.shard(v(x, y, z), v(x + .5 * k, y + 6 * k, z), 3 * k, FOXFIRE);
      s.shard(v(x - .9 * k, y + .2 * k, z + .3 * k), v(x - 1.8 * k, y + 3.6 * k, z), 1.7 * k, FOXFIRE);
      s.shard(v(x + 1.1 * k, y + .2 * k, z - .2 * k), v(x + 2 * k, y + 3 * k, z), 1.6 * k, FOXFIRE);
      s.disc(v(x, y + 1.1 * k, z), v(0, 0, 1), 1.1 * k, 3.3 * k, 4, FIREHEART);
   }

   /** A paper lantern hanging from here, blue fire in it. */
   static void lantern(SculptProps s, double x, double y, double z, double k) {
      s.limb(v(x, y, z), v(x, y - 1.6 * k, z), .4 * k, SOCK);
      double[] r = {1.7, 2.6, 3, 3, 2.6, 1.7};
      for (int i = 0; i < 6; i++) {
         s.disc(v(x, y - (2.3 + i * 1.15) * k, z), v(0, 1, 0), r[i] * k, 1.1 * k, 4, LAMPPAPER);
         if (i < 5) {
            s.disc(v(x, y - (2.88 + i * 1.15) * k, z), v(0, 1, 0), (r[i] + r[i + 1]) * .5 * k + .14 * k, .22 * k, 4, INDIGO);
         }
      }
      s.disc(v(x, y - 1.6 * k, z), v(0, 1, 0), 1.9 * k, .7 * k, 4, LACQUER);
      s.disc(v(x, y - 8.9 * k, z), v(0, 1, 0), 1.9 * k, .7 * k, 4, LACQUER);
      s.limb(v(x, y - 9 * k, z), v(x, y - 12.4 * k, z), .6 * k, GILDED);
   }

   // ---- the procession

   static void linkboy(SculptProps s) {
      s.bone("all", "root", v(0, 0, 0));
      upright(s, "", 1, INDIGO, IVORY, false);
      face(s, 18.6, .6, .92, FUR, false);
      // a cloth tied round its brow
      s.box(-4, 23.1, -3.3, 4, 24.3, 3.9, IVORY);
      s.shard(v(3.6, 23.6, -3), v(6.4, 21.4, -5.6), 1.2, IVORY);
      brush(s, "tail", "body", 10, -3, .95, FUR);
      s.bone("pole", "armR", v(-5.2, 12.6, 7.2));
      s.limb(v(-5.2, 4, 3.2), v(-5.2, 34, 17), .95, CANE);
      s.limb(v(-5.2, 33.6, 16.8), v(-5.2, 34.6, 20.4), .8, CANE);
      s.bone("lamp", "pole", v(-5.2, 34.4, 20));
      lantern(s, -5.2, 34.4, 20, 1.05);
      foxShade(s, .62);
   }

   static void rainkeeper(SculptProps s) {
      s.bone("all", "root", v(0, 0, 0));
      upright(s, "", 1.16, OCHRE, PLUM, true);
      face(s, 21.6, .7, 1.02, FUR, false);
      // a comb with three flowers
      s.disc(v(0, 28.7, -1.6), v(0, .3, 1), 3.2, .7, 6, GILDED);
      for (int i = -1; i <= 1; i++) {
         s.disc(v(i * 2.2, 29.8 - Math.abs(i) * .8, -1), v(0, .5, 1), 1.2, .8, 4, i == 0 ? IVORY : PLUM);
      }
      brush(s, "tail", "body", 10.6, -4.4, 1.05, FUR);
      s.bone("umb", "armR", v(-6, 14.6, 8.4));
      s.limb(v(-6, 3, 8.4), v(-6, 43, 8.4), 1, CANE);
      s.limb(v(-6, 42, 8.4), v(-6, 46, 8.4), 1.6, LACQUER);
      s.bone("open", "umb", v(-6, 34, 8.4));
      canopy(s, -6, 43, 8.4, 1, PLUM, IVORY);
      s.bone("shut", "umb", v(-6, 34, 8.4));
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * i / 3;
         s.limb(v(-6 + 2.4 * Math.cos(a), 24, 8.4 + 2.4 * Math.sin(a)), v(-6 + .7 * Math.cos(a), 43, 8.4 + .7 * Math.sin(a)), 1.9, i % 2 == 0 ? PLUM : IVORY);
      }
      foxShade(s, .74);
   }

   /** An open umbrella of oiled paper, its top here: nineteen units to the rim. */
   static void canopy(SculptProps s, double x, double y, double z, double k, Mat one, Mat two) {
      int n = 14;
      double[] r = {1, 7.4, 13.6, 19}, h = {0, -2.2, -5, -8.6};
      for (int i = 0; i < n; i++) {
         double a = Math.PI * 2 * i / n, c = Math.cos(a), d = Math.sin(a);
         for (int j = 0; j < 3; j++) {
            s.bar(v(x + c * r[j] * k, y + h[j] * k, z + d * r[j] * k), v(x + c * r[j + 1] * k, y + h[j + 1] * k, z + d * r[j + 1] * k), v(-d, 0, c), 2 * Math.PI * (j == 0 ? 5.4 : r[j + 1] * .97) / n * k, .5 * k, j == 1 ? two : one);
         }
         double b = a + Math.PI / n;
         s.limb(v(x + Math.cos(b) * 1.5 * k, y - .9 * k, z + Math.sin(b) * 1.5 * k), v(x + Math.cos(b) * 18.6 * k, y - 9.1 * k, z + Math.sin(b) * 18.6 * k), .45 * k, CANE);
      }
   }

   static void bearer(SculptProps s, String n, double z) {
      s.at(0, 0, z / 16, 0, 1);
      s.bone(n + "all", "all", v(0, 0, 0));
      upright(s, n, 1.08, BLACKC, OCHRE, false);
      face(s, 20, .6, .96, FUR, false);
      brush(s, n + "tail", n + "body", 10.6, -3.4, .9, FUR);
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10, c = Math.cos(a), d = Math.sin(a);
         s.bar(v(c * 10, 23.6, d * 10), v(c * .6, 29.4, d * .6), v(-d, 0, c), 4.4, .6, STRAW);
      }
      s.at(0, 0, 0, 0, 1);
   }

   /** Two foxes and what they carry between them. */
   static void dowry(SculptProps s) {
      s.bone("all", "root", v(0, 0, 0));
      bearer(s, "f", 19);
      bearer(s, "b", -19);
      s.bone("beam", "all", v(0, 22.4, 0));
      s.limb(v(5, 22.4, -31), v(5, 22.4, 31), 2.4, CANE);
      s.bone("sling", "beam", v(5, 22.4, 0));
      for (int e = -1; e <= 1; e += 2) {
         s.limb(v(5, 22.6, e * 2), v(5, 17.2, e * 9.4), .9, GILDED);
         s.limb(v(5, 22.6, e * 2), v(5, 22.6, e * 3.4), 3.2, GILDED);
      }
      s.box(-3, 4, -11, 13, 14.4, 11, LACQUER);
      s.box(-3.4, 3.4, -11.4, 13.4, 5, 11.4, GILDED);
      for (int e = -1; e <= 1; e += 2) {
         s.box(5 + e * 8.2 - .6, 4, -11.5, 5 + e * 8.2 + .6, 14.4, -9.4, GILDED);
         s.box(5 + e * 8.2 - .6, 4, 9.4, 5 + e * 8.2 + .6, 14.4, 11.5, GILDED);
         s.disc(v(5 + e * 8.1, 9.6, 0), v(1, 0, 0), 3.2, .6, 6, GILDED);
         s.disc(v(5 + e * 8.3, 9.6, 0), v(1, 0, 0), 1.5, .7, 5, LACQUER);
      }
      s.box(-2, 13.6, -10, 12, 14.7, 10, FOXFIRE);
      s.bone("lid", "sling", v(13, 14.6, 0));
      s.box(-3.4, 14.6, -11.4, 13.4, 17.4, 11.4, LACQUER);
      s.box(-3.6, 14.5, -11.6, 13.6, 15.4, 11.6, GILDED);
      s.box(4, 17.2, -11.5, 6, 17.8, 11.5, GILDED);
      s.bone("shadow", "root", v(0, 0, 0));
      slab(s, 0, 0, 0, 30, 20, 1, .5);
   }

   // ---- the Groom: fifty-eight units to the crown of his hat

   static final int SLATS = 9;

   static void groom(SculptProps s) {
      s.bone("all", "root", v(0, 0, 0));
      s.bone("robe", "all", v(0, 24, 0));
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * 2 * (i + .5) / 16, c = Math.sin(a), d = Math.cos(a), r = i % 2 == 0 ? 11.6 : 10.6;
         boolean front = d > .9;
         s.bar(v(c * r, .4, d * r), v(c * 8.4, 11, d * 7.8), v(d, 0, -c), 4.8, 1, front ? IVORY : BLACKC);
         s.bar(v(c * 8.4, 10.6, d * 7.8), v(c * 5.6, 25, d * 5), v(d, 0, -c), 3.5, 1, front ? IVORY : BLACKC);
         s.bar(v(c * (r + .2), .3, d * (r + .2)), v(c * (r - .5), 3, d * (r - .5)), v(d, 0, -c), 4.9, 1.2, front ? GILDED : IVORY);
      }
      s.bone("body", "all", v(0, 24, 0));
      s.box(-5.6, 23, -4.4, 5.6, 34, 4.4, BLACKC);
      s.box(-7, 33, -4.8, 7, 42.6, 4.6, BLACKC);
      s.box(-6.1, 23.6, -5, 6.1, 28.4, 5, GILDED);
      s.box(-6.3, 25.4, -5.2, 6.3, 26.6, 5.2, LACQUER);
      s.disc(v(0, 26, 5.4), v(0, 0, 1), 2.2, .9, 6, IVORY);
      for (int e = -1; e <= 1; e += 2) {
         // shoulders like two wings
         s.bar(v(e * 3, 42.2, -.4), v(e * 17.6, 46.4, -1.4), v(0, 0, 1), 11, 1.3, BLACKC);
         s.bar(v(e * 16.8, 46.2, -1.4), v(e * 18.2, 46.7, -1.4), v(0, 0, 1), 11.6, 1.7, GILDED);
         s.bar(v(e * 3.6, 42.8, 4.6), v(e * 17.4, 46.8, 4), v(0, 0, 1), 1, 1.5, IVORY);
         s.bar(v(e * 6.8, 43, 4.9), v(e * 3, 28.4, 5), v(1, 0, 0), 5.4, 1, BLACKC);
         s.bar(v(e * 3.6, 43.4, 4.9), v(-e * .9, 28.4, 5.5), v(1, 0, 0), 2.2, .9, IVORY);
         s.disc(v(e * 6.2, 37.6, 5.6), v(0, 0, 1), 1.7, .5, 6, GILDED);
      }
      s.bone("head", "body", v(0, 42, .6));
      s.limb(v(0, 41.6, 0), v(0, 45.6, .8), 4.6, WHITE);
      face(s, 44.6, .8, 1.06, WHITE, true);
      s.bone("hat", "head", v(0, 52, 0));
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * 2 * i / 16, c = Math.cos(a), d = Math.sin(a);
         s.bar(v(c * 14.6, 49.8, d * 14.6), v(c * 7, 54, d * 7), v(-d, 0, c), 5.5, .7, LACQUER);
         s.bar(v(c * 7.6, 53.7, d * 7.6), v(c * .6, 58, d * .6), v(-d, 0, c), 2.8, .7, LACQUER);
         s.bar(v(c * 14.9, 49.6, d * 14.9), v(c * 13.9, 50.3, d * 13.9), v(-d, 0, c), 5.9, 1, GILDED);
      }
      s.disc(v(0, 58.2, 0), v(0, 1, 0), 1.5, 1.6, 5, GILDED);
      for (int e = -1; e <= 1; e += 2) {
         s.limb(v(e * 6, 52, 1), v(e * 4.6, 44.4, 1.6), .6, GILDED);
         s.limb(v(e * 4.6, 44.4, 1.6), v(e * 1, 41, 6), .6, GILDED);
         s.limb(v(e * .8, 41, 6), v(e * 1.6, 33.6, 6.4), .8, GILDED);
      }
      for (int e = -1; e <= 1; e += 2) {
         String side = e > 0 ? "L" : "R";
         s.bone("arm" + side, "body", v(e * 8, 41, 0));
         s.limb(v(e * 7, 41.4, 0), v(e * 12, 31.6, 1.6), 5.6, BLACKC);
         s.bone("fore" + side, "arm" + side, v(e * 12, 31.6, 1.6));
         s.bar(v(e * 12, 32.4, .6), v(e * 12, 28.6, 11), v(1, 0, 0), 5.2, 5, BLACKC);
         s.bar(v(e * 12, 31, 5.4), v(e * 12.4, 13, 6.6), v(0, 0, 1), 10, 1.6, BLACKC);
         s.bar(v(e * 12.4, 14.4, 6.5), v(e * 12.4, 12.4, 6.7), v(0, 0, 1), 10.4, 2, IVORY);
         s.bar(v(e * 12.1, 30, 10.8), v(e * 12.4, 13, 11.6), v(1, 0, 0), 2, .9, IVORY);
         s.disc(v(e * 12, 28.4, 12.6), v(0, 0, 1), 1.9, 2.8, 5, WHITE);
         for (int i = -1; i <= 1; i++) {
            s.limb(v(e * 12 + i * 1.1, 28.2, 13.4), v(e * 12 + i * 1.3, 27, 15.4), .75, SOCK);
         }
      }
      // the fan: nine slats on one pin. All shut they lie on one another
      s.bone("fan", "foreR", v(-12, 28.4, 13.4));
      s.disc(v(-12, 28.4, 13.4), v(0, 0, 1), 1.1, 3.4, 5, GILDED);
      for (int i = 0; i < SLATS; i++) {
         double z = 12.2 + i * .28;
         s.bone("s" + i, "fan", v(-12, 28.4, 13.4));
         s.bar(v(-12, 27, z), v(-12, 41, z), v(1, 0, 0), 1.3, .26, i == 0 || i == SLATS - 1 ? GILDED : LACQUER);
         s.bar(v(-12, 38, z), v(-12, 45, z), v(1, 0, 0), 4.6, .22, IVORY);
         s.bar(v(-12, 44.6, z), v(-12, 52, z), v(1, 0, 0), 7, .22, i > 2 && i < 6 ? GILDED : IVORY);
         s.bar(v(-12, 51.6, z), v(-12, 57, z), v(1, 0, 0), 9.3, .22, INDIGO);
         s.bar(v(-12, 56.6, z), v(-12, 58, z), v(1, 0, 0), 9.9, .26, GILDED);
      }
      train(s);
      s.bone("shadow", "root", v(0, 0, 0));
      s.bone("man", "shadow", v(0, 0, 0));
      manShadow(s, 1.62);
      s.bone("fox", "shadow", v(0, 0, 0));
      foxShadow(s, 1.62);
   }

   static final int TAILS = 5;
   /** The same, for how they move. */
   public static final int TAILS_SEEN = TAILS;

   /** His own tail, as long as a bride's train. */
   static void train(SculptProps s) {
      double[][] at = {{0, 21, -4.4, 2.2}, {0, 15.6, -9, 3.6}, {1, 10.4, -14.6, 5}, {2.4, 7.6, -21.4, 6}, {4.2, 8.4, -28.6, 6.6}, {6, 12.8, -35, 6.6}, {7.6, 20, -39.4, 6}, {8.4, 28, -41, 4.8}, {8.2, 35, -40, 3.2}, {7.4, 40.6, -37.6, 1.5}};
      String on = "body";
      for (int i = 0; i + 1 < at.length; i++) {
         if (i % 2 == 0) {
            s.bone("t" + i / 2, on, v(at[i][0], at[i][1], at[i][2]));
            on = "t" + i / 2;
         }
         double[] a = v(at[i][0], at[i][1], at[i][2]), b = v(at[i + 1][0], at[i + 1][1], at[i + 1][2]);
         for (int j = 0; j < 2; j++) {
            double t = .25 + j * .5;
            s.disc(mix(a, b, t), sub(b, a), at[i][3] + (at[i + 1][3] - at[i][3]) * t, 4.6, 5, i >= 7 ? GILDED : WHITE);
         }
         double[] m = mix(a, b, .5), d = norm(sub(b, a));
         for (int q = 0; q < 4; q++) {
            double w = Math.PI * 2 * q / 4 + i * .8, r = at[i][3] * .8;
            double[] o = v(m[0] + Math.cos(w) * r, m[1] + Math.sin(w) * r * Math.abs(d[2]), m[2] + Math.sin(w) * r * Math.abs(d[1]));
            s.shard(o, v(o[0] + d[0] * 6 + Math.cos(w) * 2.4, o[1] + d[1] * 6 + Math.sin(w) * 2 * Math.abs(d[2]), o[2] + d[2] * 6), 2.6, i >= 7 ? GILDED : WHITE);
         }
      }
      wisp(s, 7, 42, -37, 1.3);
   }

   // ---- things

   /** A stone fox on its plinth, twenty-six units high. */
   static void stonefox(SculptProps s) {
      s.box(-6, 0, -6, 6, 5, 6, GREYSTONE);
      s.box(-6.6, 5, -6.6, 6.6, 6.6, 6.6, GREYSTONE);
      s.box(-6.7, 6, -6.7, -1, 7, 3, LICHEN);
      s.limb(v(0, 6, -2.4), v(0, 14, -1), 7, GREYSTONE);
      s.limb(v(0, 12, -1.6), v(0, 19.4, 1), 5.2, GREYSTONE);
      for (int e = -1; e <= 1; e += 2) {
         s.limb(v(e * 1.9, 14, 1), v(e * 1.9, 6.4, 3.6), 2, GREYSTONE);
         s.box(e * 1.9 - 1.1, 6.4, 2.6, e * 1.9 + 1.1, 7.6, 5.6, GREYSTONE);
         s.shard(v(e * 1.9, 24, .6), v(e * 2.8, 29.6, -.2), 2.4, GREYSTONE);
      }
      s.box(-3, 19, -2, 3, 24.4, 3.6, GREYSTONE);
      s.bar(v(0, 20.8, 3), v(0, 20.2, 7.6), v(1, 0, 0), 2.8, 2.6, GREYSTONE);
      s.disc(v(0, 11, -5.4), v(0, .3, 1), 3, 2.6, 5, GREYSTONE);
      s.limb(v(0, 11, -6), v(0, 18.6, -6.6), 3.4, GREYSTONE);
      // a cloth round its neck, faded
      s.box(-3.3, 17.4, -1.8, 3.3, 19.2, 3.8, OCHRE);
      s.bar(v(0, 18.4, 3.6), v(0, 13.8, 4.2), v(1, 0, 0), 4.6, .7, OCHRE);
   }

   /** What the bride is carried in: a small house on a beam, its blind to the south. */
   static void litter(SculptProps s) {
      s.limb(v(0, 40, -44), v(0, 40, 44), 3, LACQUER);
      for (int e = -1; e <= 1; e += 2) {
         s.disc(v(0, 40, e * 44), v(0, 0, 1), 2.1, 2.6, 6, GILDED);
      }
      s.box(-14, 3, -12, 14, 5.6, 12, LACQUER);
      s.box(-14.5, 5, -12.5, 14.5, 6.2, 12.5, GILDED);
      for (int ex = -1; ex <= 1; ex += 2) {
         for (int ez = -1; ez <= 1; ez += 2) {
            s.box(ex * 13 - 1, 0, ez * 11 - 1, ex * 13 + 1, 32, ez * 11 + 1, LACQUER);
         }
      }
      s.box(-13, 6, -11.6, 13, 31, -10.6, BLACKC);
      for (int e = -1; e <= 1; e += 2) {
         s.box(e * 13.4 - .5, 6, -11, e * 13.4 + .5, 18, 11, LACQUER);
         s.disc(v(e * 14, 12, 0), v(1, 0, 0), 4, .6, 8, GILDED);
         for (int i = 0; i < 7; i++) {
            s.box(e * 13.4 - .3, 18, -9.4 + i * 3, e * 13.4 + .3, 31, -8.6 + i * 3, GILDED);
         }
      }
      // the roof: two curved sides on a ridge
      for (int e = -1; e <= 1; e += 2) {
         double[][] r = {{19.4, 32.4}, {13.6, 34}, {7.4, 37}, {0, 41.4}};
         for (int i = 0; i < 3; i++) {
            s.bar(v(e * r[i][0], r[i][1], 0), v(e * r[i + 1][0], r[i + 1][1], 0), v(0, 0, 1), 32 - i * 1.6, 1.3, LACQUER);
         }
         s.bar(v(e * 19.9, 32.2, 0), v(e * 18.6, 32.8, 0), v(0, 0, 1), 32.8, 1.7, GILDED);
      }
      s.limb(v(0, 42, -16.6), v(0, 42, 16.6), 2, GILDED);
      s.box(-12.4, 6.2, -10, 12.4, 7.4, 10, PLUM);
      s.box(-6, 7.4, -6, 6, 9.2, 5, IVORY);
      s.bone("blind", "root", v(0, 31, 11.4));
      for (int i = 0; i < 12; i++) {
         s.box(-12, 7.2 + i * 2, 11.1, 12, 8.9 + i * 2, 11.7, i % 4 == 3 ? OCHRE : STRAW);
      }
      for (int e = -1; e <= 1; e += 2) {
         s.box(e * 7 - .7, 7, 11.6, e * 7 + .7, 31, 12, PLUM);
      }
   }

   /** A fox as foxes are: eleven units to the back. */
   static void guest(SculptProps s) {
      s.bone("all", "root", v(0, 0, 0));
      s.bone("body", "all", v(0, 9, 0));
      s.box(-2.5, 6.6, -7, 2.5, 11.4, 7, FUR);
      s.box(-2, 6, -5, 2, 7.4, 6.6, WHITE);
      s.bone("head", "body", v(0, 10.4, 6.6));
      s.limb(v(0, 9.6, 6), v(0, 12, 8.6), 3.6, FUR);
      face(s, 10.6, 9.6, .74, FUR, false);
      brush(s, "tail", "body", 10, -7, .95, FUR);
      for (int i = 0; i < 4; i++) {
         double x = i % 2 == 0 ? 1.7 : -1.7, z = i < 2 ? 5 : -5;
         s.bone("leg" + i, "all", v(x, 8, z));
         s.limb(v(x, 8.4, z), v(x, 4, z - .6), 1.9, FUR);
         s.limb(v(x, 4.4, z - .6), v(x, 0, z), 1.3, SOCK);
      }
   }

   /** The stone fox whose shadow is wrong. */
   private static void stone(SculptProps s) {
      s.at(0, 0, 0, 0, 1.4);
      stonefox(s);
      s.bone("fire", "root", v(0, 7, 8));
      wisp(s, 0, 7, 8, .9);
      s.bone("shadow", "root", v(0, 0, 0));
      manShadow(s, .72);
   }

   private static void gust(SculptProps s) {
      for (int row = 0; row < ROWS; row++) {
         s.bone("row" + row, "root", v(0, 0, 0));
         for (int i = 0; i < 26; i++) {
            double x = (i - 12.5) * 4 + 3 * hash(i, row, 3), y = 3 + 50 * hash(i, row, 4), l = 13 + 12 * hash(i, row, 5);
            s.limb(v(x, y, 6 * hash(i, row, 6)), v(x * 1.03, y - l * .34, 6 * hash(i, row, 6) + l), 1.0, RAIN);
         }
      }
   }

   private static void leaves(SculptProps s) {
      for (int i = 0; i < LEAVES; i++) {
         double y = 6 + 44 * hash(i, 1, 71);
         s.bone("leaf" + i, "root", v(0, y, 0));
         s.bar(v(-3.4, y, 0), v(3.4, y + .6, 0), v(0, 0, 1), 3.4, .5, i % 3 == 0 ? OCHRE : i % 3 == 1 ? FUR : LICHEN);
         s.bar(v(2.6, y + .4, 0), v(5.6, y + 1, 0), v(0, 0, 1), 1.5, .5, i % 3 == 0 ? OCHRE : i % 3 == 1 ? FUR : LICHEN);
      }
   }

   private static void ring(SculptProps s) {
      for (int i = 0; i < DROPS; i++) {
         double a = Math.PI * 2 * i / DROPS;
         s.bone("drop" + i, "root", v(0, 0, 0));
         s.limb(v(0, 0, -5), v(0, 2, 4), 1.7, RAIN);
         s.limb(v(3, 5, -4), v(3, 6, 2), 1.1, RAIN);
         s.limb(v(-3, 9, -3), v(-3, 9, 2), .9, FOXFIRE);
      }
   }

   // ---------------------------------------------------------------- the wood

   static final Mat RAIN = mat(GLOW, 1.0, 0, 0xfff2d0, 0xffe9b8), BARK = mat(Sculpt.PLANK, .03, .05, 0x6a4632, 0x5c3b2a, 0x785239), FAR1 = mat(ROCK, .08, 0, 0x6d8a48, 0x628040, 0x7a9652), FAR2 = mat(ROCK, .1, 0, 0x86a058, 0x7c9650, 0x92aa62), TURF = mat(ROCK, .05, 0, 0x7c9a44, 0x728f3e, 0x88a54c);
   private static final Mat[] HILLS = {mat(ROCK, .1, 0, 0x98ac68, 0x8ea260, 0xa2b672), mat(ROCK, .16, 0, 0xb4c088, 0xaab67e, 0xbeca92), mat(ROCK, .22, 0, 0xcfd2a4, 0xc6ca9c, 0xd8daae), mat(ROCK, .28, 0, 0xe4dfb8, 0xdcd7b0, 0xebe6c0)};

   /** What follows hangs on a bone of its own, its units are blocks and its place the gate's. */
   private static void on(SculptProps s, String bone, double x, double y, double z) {
      s.blocksAt(0, 0, 0, 0);
      s.bone(bone, "root", v(x, y, z));
   }

   private static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int a = 0; a < 2; a++) {
         on(s, "a" + a, 0, 0, 0);
         rails(s, a);
         stones(s, a);
         rope(s, a);
         for (int i = 0; i < WAYS; i++) {
            double[] at = GateE8Place.WAYLAMPS[a][i];
            post(s, "w" + a + "_" + i, "a" + a, at[0], GateE8Place.feet(at[0], at[1], a), at[1], i);
         }
      }
      for (int i = 0; i < COMMON; i++) {
         double[] at = GateE8Place.LAMPS[i];
         post(s, "c" + i, "root", at[0], GateE8Place.TOP, at[1], i + 7);
      }
      s.blocksAt(0, 0, 0, 0);
      s.bone("root", "", null);
      for (int i = 0; i < GateE8Place.UMBRELLAS.length; i++) {
         double[] u = GateE8Place.UMBRELLAS[i];
         s.at(u[0], GateE8Place.TOP - .3, u[1], i * 40, 1);
         s.limb(v(0, 0, 0), v(2, u[2] * 16, 1), 1.7, CANE);
         s.limb(v(2, u[2] * 16, 1), v(2.2, u[2] * 16 + 4, 1), 2.4, LACQUER);
         canopy(s, 2, u[2] * 16 + 1, 1, u[3], i % 2 == 0 ? INDIGO : PLUM, IVORY);
         flat(s, u[0], u[1], u[3]);
      }
      trays(s);
      country(s);
      rain(s);
   }

   /** The round shadow of an umbrella, away from the sun. */
   private static void flat(SculptProps s, double x, double z, double k) {
      double d = 4.6;
      s.blocksAt(x + GateE8Place.AX * d, GateE8Place.TOP, z + GateE8Place.AZ * d, GateE8Place.AWAY);
      s.disc(v(0, .025, 0), v(0, 1, 0), 1.15 * k, .02, 6, SHADOW);
      s.bar(v(0, .03, -d), v(0, .03, 0), v(1, 0, 0), .12, .02, SHADOW);
      s.blocksAt(0, 0, 0, 0);
   }

   private static void post(SculptProps s, String name, String on, double x, double y, double z, int seed) {
      double turn = seed * 71;
      s.at(x, y - .2, z, turn, 1.5);
      s.bone("p" + name, on, v(0, 0, 0));
      s.limb(v(0, 0, 0), v(0, 40, 0), 1.4, CANE);
      s.limb(v(0, 39, 0), v(6, 41.6, 0), 1.1, CANE);
      s.limb(v(0, 33, 0), v(3.4, 40, 0), .8, CANE);
      s.bone("l" + name, "p" + name, v(6, 41.4, 0));
      lantern(s, 6, 41.4, 0, 1.25);
      s.blocksAt(0, 0, 0, 0);
   }

   private static void rails(SculptProps s, int a) {
      double x = GateE8Place.BRIDGE[a];
      for (int e = -1; e <= 1; e += 2) {
         double[] p = null;
         for (int i = -4; i <= 4; i++) {
            double[] q = v(x + e * 1.62, 2.25 - i * i * .05, 7 + i * 1.12);
            if (i % 2 == 0) {
               s.limb(v(q[0], i * i == 16 ? 0 : .3, q[2]), v(q[0], q[1] + .16, q[2]), .2, LACQUER);
               s.box(q[0] - .15, q[1] + .14, q[2] - .15, q[0] + .15, q[1] + .3, q[2] + .15, GILDED);
            }
            if (p != null) {
               s.limb(p, q, .17, LACQUER);
               s.limb(v(p[0], p[1] - .6, p[2]), v(q[0], q[1] - .6, q[2]), .11, LACQUER);
            }
            p = q;
         }
      }
   }

   private static void stones(SculptProps s, int a) {
      double[][] all = GateE8Place.STONES[a];
      for (int i = 1; i < all.length; i++) {
         double y = GateE8Place.feet(all[i][0], all[i][1], a);
         s.at(all[i][0], y, all[i][1], -all[i][2], 1.4);
         stonefox(s);
         s.at(all[i][0], y, all[i][1], GateE8Place.AWAY, 1.4);
         foxShadow(s, .72);
      }
      s.blocksAt(0, 0, 0, 0);
   }

   /** Twisted straw between two cedars over the road, with folded paper on it. */
   private static void rope(SculptProps s, int a) {
      double[] one = GateE8Place.TREES[a][0], two = GateE8Place.TREES[a][1];
      double[] from = v(one[0] + 1.2, 10.6, one[1]), to = v(two[0] - 1.2, 10.4, two[1]), p = null;
      int n = 34;
      for (int i = 0; i <= n; i++) {
         double t = i / (double)n;
         double[] q = mix(from, to, t);
         q[1] -= 10 * t * (1 - t);
         double wide = .5 + .75 * Math.sin(Math.PI * t);
         if (p != null) {
            s.limb(p, q, wide, i % 2 == 0 ? STRAW : OCHRE);
            double[] side = v(q[0] - p[0], q[1] - p[1] + wide * .5, q[2] - p[2]);
            s.limb(v(p[0], p[1] - wide * .52, p[2] + wide * .4), v(p[0] + side[0] * 1.2, p[1] + side[1] + wide * .1, p[2] + wide * .54), wide * .34, CANE);
         }
         if (i % 5 == 3 && i < n - 1) {
            for (int k = 0; k < 4; k++) {
               double x = q[0] + (k % 2) * .34, y = q[1] - wide * .5 - .62 * k;
               s.box(x - .3, y - .66, q[2] - .04 - k * .01, x + .3, y, q[2] + .04 + k * .01, IVORY);
            }
         }
         if (i % 5 == 0 && i > 1 && i < n - 1) {
            for (int k = 0; k < 6; k++) {
               s.limb(v(q[0] - .25 + k * .1, q[1] - wide * .3, q[2]), v(q[0] - .5 + k * .2, q[1] - wide * .5 - 1.5, q[2] + .1 * (k % 3 - 1)), .1, STRAW);
            }
         }
         p = q;
      }
      for (double[] t : new double[][]{one, two}) {
         double y = 10.5;
         for (int k = 0; k < 10; k++) {
            double b = Math.PI * 2 * k / 10, c = Math.PI * 2 * (k + 1) / 10, r = 2.0;
            s.limb(v(t[0] + Math.cos(b) * r, y + .1 * (k % 2), t[1] + Math.sin(b) * r), v(t[0] + Math.cos(c) * r, y + .1 * ((k + 1) % 2), t[1] + Math.sin(c) * r), .5, k % 2 == 0 ? STRAW : OCHRE);
         }
      }
   }

   /** Trays with cups, set down at the edge of the floor for guests who are not coming. */
   private static void trays(SculptProps s) {
      double[][] at = {{-7.6, -8.4, 40}, {-8.8, -13.6, 90}, {8.4, -10.4, -60}, {8.0, -18.6, -120}};
      for (int i = 0; i < at.length; i++) {
         s.at(at[i][0], GateE8Place.TOP, at[i][1], at[i][2], 1);
         s.box(-9, 4, -5, 9, 5.4, 5, LACQUER);
         s.box(-9.4, 5, -5.4, 9.4, 5.9, -4.4, GILDED);
         s.box(-9.4, 5, 4.4, 9.4, 5.9, 5.4, GILDED);
         for (int e = -1; e <= 1; e += 2) {
            s.box(e * 7 - 1, 0, -4, e * 7 + 1, 4, 4, LACQUER);
            s.disc(v(e * 4.6, 6.2, 1), v(0, 1, 0), 2.2, 1.6, 5, i % 2 == 0 ? IVORY : PLUM);
            s.disc(v(e * 4.6, 7.05, 1), v(0, 1, 0), 1.6, .1, 5, FOXFIRE);
         }
         s.limb(v(0, 5.4, -1.6), v(0, 9.6, -1.6), 3.4, IVORY);
         s.limb(v(0, 9.6, -1.6), v(0, 11.4, -1.6), 1.6, IVORY);
      }
      s.blocksAt(0, 0, 0, 0);
   }

   // ---------------------------------------------------------------- beyond it

   private static void country(SculptProps s) {
      // the ground goes on
      for (int k = 0; k < 9; k++) {
         double z = -64 + k * 16;
         s.bar(v(-31.4, 7.4, z + 8), v(-90, 24, z + 8), v(0, 0, 1), 16.05, .5, TURF);
         s.bar(v(31.4, -8.2, z + 8), v(98, -26, z + 8), v(0, 0, 1), 16.05, .5, TURF);
      }
      s.bar(v(-6, 7, -42.4), v(-6, 22, -96), v(1, 0, 0), 74, .5, TURF);
      s.bar(v(-6, 1.6, 31.4), v(-6, 13, 92), v(1, 0, 0), 74, .5, TURF);
      // rows of far cedars: only what leans back is lit
      for (int i = 0; i < 74; i++) {
         double a = Math.toRadians(62 + 236.0 * (i + .5) / 74), r = 40 + 9 * (i % 3) + 5 * hash(i, 1, 51), x = Math.cos(a) * r, z = -4 + Math.sin(a) * r * 1.12;
         if (x > -33 && x < 32 && z > -44 && z < 33) {
            continue;
         }
         double y = x < -31 ? 7.4 + (-31 - x) * .28 : z < 0 ? 7 + (-42 - z) * .28 : 1.6 + (z - 31) * .19, h = 27 + 12 * hash(i, 2, 51), sun = Math.toDegrees(Math.atan2(-x, z - GateE8Place.MIDDLE));
         if (Math.abs(sun - 120) < 15) {
            h *= .34; // the sun looks in over these
         }
         fir(s, x, y - 1, z, h, i % 3 == 0 ? FAR1 : i % 3 == 1 ? FAR2 : TURF, i);
      }
      // the open side: hills, each row paler than the last
      for (int ring = 0; ring < 4; ring++) {
         int n = 40;
         for (int i = 0; i < n; i++) {
            double a = Math.toRadians(-92 + 178.0 * (i + .5) / n), high = new double[]{-9, -1, 9, 20}[ring] + new double[]{9, 11, 14, 17}[ring] * GateE8Place.noise(i, ring * 9, 5, 61 + ring) + 3 * GateE8Place.noise(i, ring, 1.6, 71 + ring);
            double foot = new double[]{74, 98, 126, 158}[ring], far = foot + (high + 26) * .8, wide = 2 * Math.PI * far * 178 / 360 / n * 1.06;
            s.bar(v(Math.cos(a) * foot, -26, Math.sin(a) * foot), v(Math.cos(a) * far, high, Math.sin(a) * far), v(-Math.sin(a), 0, Math.cos(a)), wide, .5, HILLS[ring]);
            if (ring == 0 && i % 2 == 0) {
               fir(s, Math.cos(a) * (foot + 12), -13, Math.sin(a) * (foot + 12), 9 + 5 * hash(i, 5, 51), FAR2, i);
            }
         }
      }
   }

   private static void fir(SculptProps s, double x, double y, double z, double h, Mat green, int seed) {
      s.limb(v(x, y, z), v(x, y + h * .6, z), h * .05, BARK);
      for (int k = 0; k < 5; k++) {
         double low = y + h * (.26 + k * .145), r = h * (.2 - k * .031), up = h * .26;
         for (int q = 0; q < 6; q++) {
            double a = q * Math.PI / 3 + k * .5 + seed, c = Math.cos(a), d = Math.sin(a), l = r * (.85 + .3 * hash(seed, k, q));
            s.bar(v(x + c * l, low, z + d * l), v(x, low + up, z), v(-d, 0, c), l * 1.16, h * .012, green);
         }
      }
   }

   /** Curtains of drops, each a bone of its own: they fall one after another, and begin again above. */
   private static void rain(SculptProps s) {
      for (int k = 0; k < CURTAINS; k++) {
         on(s, "rain" + k, 0, 0, 0);
         for (int i = 0; i < 112; i++) {
            double x = -24 + 46 * hash(i, k, 81), z = -31 + 60 * hash(i, k, 82), y = 1.5 * hash(i, k, 83), l = .55 + .6 * hash(i, k, 84), w = .026 + .014 * hash(i, k, 85);
            s.limb(v(x, y, z), v(x - .05 * l, y + l, z - .03 * l), w, RAIN);
         }
      }
      s.bone("root", "", null);
   }
}
