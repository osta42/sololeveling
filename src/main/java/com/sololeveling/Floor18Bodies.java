package com.sololeveling;

import static com.sololeveling.Floor18Shapes.cloth;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.Sculpt.Mat;

/** The four that walk in the Sleeping City, carved: people, weathercocks, houses, the watchman. All that a man sees from a window. In sixteenths of a block, facing south. */
final class Floor18Bodies {
   private static final Mat HOLLOW = mat(Sculpt.CLOTH, 0, 0, 0x0b0a16, 0x0e0c1c, 0x080711), LINING = mat(Sculpt.CLOTH, 0, 0, 0x1d1a30, 0x181529, 0x232038), STARS = Floor18Shapes.STARS, GLOVE = cloth(0xd9d2c2),
      BLACKIRON = mat(Sculpt.METAL, 0, 0, 0x23252d, 0x1c1e25, 0x2d3039), THINGOLD = mat(Sculpt.METAL, 0, 0, 0xc99b3c, 0xb88b32, 0xdcb052), ROSEEYE = mat(Sculpt.GLOW, 5, 0, 0xffb59a), NIGHT = mat(Sculpt.CLOTH, 0, 0, 0x191730, 0x141228, 0x1f1c3a),
      NIGHTDEEP = mat(Sculpt.CLOTH, 0, 0, 0x100e20, 0x0d0b1a, 0x141126), TIMBER = mat(Sculpt.PLANK, 0, 0, 0x4a3422, 0x3e2b1c, 0x563d28), PLASTER = mat(Sculpt.ROCK, 0, 0, 0x9aa6c4, 0x919dbb, 0xa4b0cd), BRICKS = mat(Sculpt.BRICK, 0, 0, 0x8c5f50, 0x7f5446, 0x9a6a5a),
      GREEN = mat(Sculpt.TILE, 0, 0, 0x3f6e66, 0x36615a, 0x497b72), GREENDARK = mat(Sculpt.TILE, 0, 0, 0x2f544e, 0x294a45, 0x365e57), SHUTTER = mat(Sculpt.PLANK, 0, 0, 0x5b4a7a, 0x4f406b, 0x67558a), FOOT = mat(Sculpt.BRICK, 0, 0, 0x6a6b66, 0x5f605b, 0x757670),
      GLOWGLASS = mat(Sculpt.CLOTH, 2, 0, 0xffb59a, 0xffc9ae, 0xf7a789), DARKGLASS = mat(Sculpt.GLOW, .5, 0, 0x2a2440), WARN = Floor18Shapes.WARN;

   private Floor18Bodies() {
   }

   // ---------------------------------------------------------------- the Passer-by

   private static final Mat[] COATS = {cloth(0x4c5f86), cloth(0x7b4a5e), cloth(0x4f6b5c), cloth(0x8a6a48), cloth(0x5d4e82), cloth(0x586273)}, COATS2 = {cloth(0x3c4c6e), cloth(0x643b4c), cloth(0x3f574a), cloth(0x71563a), cloth(0x4b3e6b), cloth(0x464f5d)};
   private static final Mat[] BANDS = {cloth(0xc58a97), cloth(0xd8cdbb), cloth(0xd0b184), cloth(0x8ba3c9), cloth(0xa3b894), cloth(0xa892c4)};

   /** Hat {@code n}, on its own: what is left in the air. Its brim lies at y 33. */
   static void hat(SculptProps s, int n) {
      Mat felt = COATS2[(n + 1) % 6], dark = COATS2[n % 6], band = BANDS[n];
      double brim = 8.4 + n % 3 * 1.1, high = new double[] {6.5, 9.5, 5, 7.5, 10.5, 6}[n];
      s.disc(v(0, 33, 0), v(0, 1, 0), brim, .9, 8, felt);
      // the brim turns up at its sides
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * 2 * i / 16, up = 1.6 * Math.abs(Math.cos(a)) + .2;
         s.bar(v(Math.cos(a) * (brim - .6), 33, Math.sin(a) * (brim - .6)), v(Math.cos(a) * (brim + .7), 33 + up, Math.sin(a) * (brim + .7)), v(-Math.sin(a), 0, Math.cos(a)), 3.7, .7, felt);
      }
      s.disc(v(0, 33 + high * .25, 0), v(0, 1, 0), 4.7, high * .5, 6, felt);
      s.disc(v(0, 33 + high * .7, -.2), v(0, 1, .06), n % 2 == 0 ? 4.2 : 5, high * .55, 6, dark);
      s.disc(v(0, 33 + high, -.3), v(0, 1, .1), n % 2 == 0 ? 3.2 : 4.4, .8, 6, felt);
      s.disc(v(0, 34.5, 0), v(0, 1, 0), 5, 1.6, 6, band);
      s.box(3.2, 33.7, 2.6, 5.4, 35.6, 4, Sculpt.BRASS);
      // a feather, or a flower
      if (n % 2 == 0) {
         double[] q = v(4.6, 34.6, 1.6), last = q;
         for (int i = 1; i <= 5; i++) {
            double[] p = v(4.6 + i * .7, 34.6 + i * 2.1 - i * i * .12, 1.6 - i * 1.5);
            s.bar(last, p, v(1, 0, .4), 2.4 - i * .3, .5, i % 2 == 0 ? BANDS[(n + 2) % 6] : BANDS[(n + 3) % 6]);
            last = p;
         }
      } else {
         for (int i = 0; i < 5; i++) {
            double a = Math.PI * 2 * i / 5;
            s.bar(v(4.4, 35, 2.8), v(4.8 + Math.cos(a) * 1.7, 35 + Math.sin(a) * 1.7, 3.8), v(0, 0, 1), 1.1, .5, BANDS[(n + 2) % 6]);
         }
         s.box(4.4, 34.5, 3.4, 5.4, 35.5, 4.4, Sculpt.GOLD);
      }
   }

   static void passer(SculptProps s, int n) {
      Mat coat = COATS[n], dark = COATS2[n], band = BANDS[n];
      s.bone("body", "root", v(0, 22, 0));
      // the lining, and the coat over it, open in front, a hand above the ground
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * (i + .5) / 10;
         s.bar(v(Math.cos(a) * 3, 22, Math.sin(a) * 2.4), v(Math.cos(a) * 5.4, 5.4, Math.sin(a) * 4.6), v(-Math.sin(a), 0, Math.cos(a)), 3.4, .6, HOLLOW);
      }
      for (int i = 0; i < 14; i++) {
         double a = Math.PI * 2 * i / 14 + .22, low = 2.6 + 1.6 * hash(i, n, 21), f = i % 2 == 0 ? 0 : .8;
         if (Math.sin(a) > .93) {
            continue;
         }
         String bone = "hem" + i % 4;
         s.bone(bone, "body", v(0, 17, 0));
         double[] t = v(Math.cos(a) * 4.4, 18, Math.sin(a) * 3.2), m = v(Math.cos(a) * (6 + f), 10, Math.sin(a) * (5 + f)), b = v(Math.cos(a) * (8.2 + f), low, Math.sin(a) * (7 + f));
         s.bar(t, m, v(-Math.sin(a), 0, Math.cos(a)), 3, .9, i % 3 == 1 ? dark : coat);
         s.bar(mix(t, m, .94), b, v(-Math.sin(a), 0, Math.cos(a)), 3.9, .8, i % 3 == 1 ? dark : coat);
         s.bar(mix(m, b, .9), mix(m, b, 1.02), v(-Math.sin(a), 0, Math.cos(a)), 4, 1.1, band);
      }
      s.bone("body", "", null);
      s.box(-4.4, 16.4, -3, 4.4, 25, 3, coat);
      s.box(-5.6, 22.6, -3.2, 5.6, 26.4, 3.1, coat);
      s.box(-4.8, 16.2, -3.4, 4.8, 18, 3.4, Sculpt.LEATHER);
      s.box(-1.2, 16, 3.2, 1.2, 18.2, 3.9, Sculpt.BRASS);
      for (int q = -1; q <= 1; q += 2) {
         s.bar(v(q * 1, 18, 3.4), v(q * 3.6, 26.4, 3.2), v(1, 0, 0), 2.6, .7, dark);
         for (int i = 0; i < 3; i++) {
            s.box(q * 1.6 - .4, 18.8 + i * 2, 3.7, q * 1.6 + .4, 19.6 + i * 2, 4.2, Sculpt.BRASS);
         }
      }
      s.box(-1.3, 19, 2.9, 1.3, 26, 3.5, band);
      // the cape on its shoulders, in two layers
      for (int i = 0; i < 11; i++) {
         double a = Math.PI * (.86 + 1.28 * i / 10);
         s.bar(v(Math.cos(a) * 3.4, 26.8, Math.sin(a) * 2.8), v(Math.cos(a) * 7.8, 19 + (i % 2) * .7, Math.sin(a) * 6), v(-Math.sin(a), 0, Math.cos(a)), 3, .7, i % 2 == 0 ? coat : dark);
         s.bar(v(Math.cos(a) * 3, 27.3, Math.sin(a) * 2.5), v(Math.cos(a) * 6.6, 22.8, Math.sin(a) * 5), v(-Math.sin(a), 0, Math.cos(a)), 2.7, .7, band);
      }
      // a high collar round nothing: a hollow with a few stars in it
      s.bone("head", "body", v(0, 27, 0));
      for (int i = 0; i < 11; i++) {
         double a = Math.PI * (.76 + 1.48 * i / 10);
         s.bar(v(Math.cos(a) * 2.9, 26, Math.sin(a) * 2.7), v(Math.cos(a) * 4.3, 32 - Math.abs(i - 5) * .18, Math.sin(a) * 4), v(-Math.sin(a), 0, Math.cos(a)), 2.2, .7, i % 2 == 0 ? coat : dark);
      }
      s.box(-2.6, 25.8, -2.5, 2.6, 32.6, 1.4, HOLLOW);
      double[][] stars = {{-1.4, 30.6}, {.9, 31.4}, {1.7, 28.7}, {-.4, 28.9}, {-1.9, 27.6}, {.5, 27.2}};
      for (int i = 0; i < stars.length; i++) {
         double k = i % 3 == 0 ? .34 : .2;
         s.box(stars[i][0] - k, stars[i][1] - k, 1.3, stars[i][0] + k, stars[i][1] + k, 1.62, STARS);
      }
      s.bone("hat", "head", v(0, 32, 0));
      hat(s, n);
      for (int q = -1; q <= 1; q += 2) {
         String side = q < 0 ? "L" : "R";
         double[] sh = v(q * 5.6, 25, 0), el = v(q * 7.6, 19.4, .6), wr = v(q * 7.8, 14.4, 2.2);
         s.bone("arm" + side, "body", sh);
         s.limb(sh, el, 3.6, coat);
         s.bone("fore" + side, "arm" + side, el);
         s.limb(mix(sh, el, .8), wr, 3.1, coat);
         s.limb(mix(el, wr, .7), mix(el, wr, 1.04), 4.1, band);
         s.box(wr[0] - 1.2, wr[1] - 2.2, wr[2] - 1.1, wr[0] + 1.2, wr[1], wr[2] + 1.3, GLOVE);
         s.limb(v(wr[0] - q * 1.1, wr[1] - .8, wr[2] + .8), v(wr[0] - q * .7, wr[1] - 2.6, wr[2] + 2), .8, GLOVE);
      }
      // the umbrella: rolled, a cane; its cloth has a part of its own for when it opens
      s.bone("umbrella", "foreR", v(7.8, 13, 2.6));
      s.limb(v(7.8, 15.6, 2.8), v(7.8, .6, 2.8), .7, TIMBER);
      s.limb(v(7.8, 15.4, 2.8), v(7.8, 16.8, 3.8), .9, Sculpt.BRASS);
      s.limb(v(7.8, 16.8, 3.8), v(7.8, 16.2, 5.2), .9, Sculpt.BRASS);
      s.limb(v(7.8, 16.2, 5.2), v(7.8, 15, 5.4), .8, Sculpt.BRASS);
      s.bone("tip", "umbrella", v(7.8, 1, 2.8));
      s.shard(v(7.8, 2, 2.8), v(7.8, -1.6, 2.8), .8, WARN);
      s.bone("rolled", "umbrella", v(7.8, 7, 2.8));
      s.bar(v(7.8, 11.4, 2.8), v(7.8, 2, 2.8), v(1, 0, 0), 2.2, 2.2, band);
      s.bar(v(7.8, 10.6, 2.8), v(7.8, 2.6, 2.8), v(1, 0, 1), 2.4, 1.8, dark);
      s.bar(v(7.8, 6.6, 2.8), v(7.8, 5.8, 2.8), v(1, 0, 0), 2.9, 2.9, Sculpt.BRASS);
      s.bone("canopy", "umbrella", v(7.8, 1.4, 2.8));
      for (int i = 0; i < 10; i++) {
         double a = Math.PI * 2 * i / 10, c = Math.cos(a), q = Math.sin(a);
         double[] top = v(7.8 + c * .4, 1.4, 2.8 + q * .4), mid = v(7.8 + c * 6.6, 2.9, 2.8 + q * 6.6), end = v(7.8 + c * 11.4, 6.4, 2.8 + q * 11.4);
         s.bar(top, mid, v(-q, 0, c), 4, .4, i % 2 == 0 ? band : coat);
         s.bar(mid, end, v(-q, 0, c), 6.8, .4, i % 2 == 0 ? band : coat);
         s.limb(v(end[0], end[1] - .2, end[2]), v(7.8 + c * 12.2, 7.6, 2.8 + q * 12.2), .5, Sculpt.BRASS);
         if (i % 2 == 0) {
            s.limb(v(7.8 + c * 6, 3.6, 2.8 + q * 6), v(7.8, 7.4, 2.8), .4, Sculpt.STEEL);
         }
      }
   }

   // ---------------------------------------------------------------- the Vane

   /** Flat as a plate, in the plane it looks along: from the front only a line. */
   static void vane(SculptProps s) {
      s.bone("spin", "root", v(0, 14, 0));
      s.bone("bird", "spin", v(0, 14, 0));
      // the body, slice by slice, with a gold line round it
      for (int i = -6; i <= 6; i++) {
         double z = i * 1.55, h = 4.8 * Math.sqrt(Math.max(.03, 1 - i * i / 44.0)), y = 15.4 - .03 * i * i + (i < 0 ? -i * .35 : 0);
         s.box(-.85 - .02 * (i & 1), y - h, z - .8, .85 + .02 * (i & 1), y + h * .8, z + .8, BLACKIRON);
         s.box(-1.1, y - h - .35, z - .82, 1.1, y - h + .35, z + .82, THINGOLD);
         if (i > -5 && i < 5) {
            s.bar(v(0, y + h * .3, z), v(0, y - h * .62, z - 1.6), v(1, 0, 0), 2.1, .4, THINGOLD);
         }
      }
      s.bone("neck", "bird", v(0, 17, 8));
      double[][] neck = {{16.4, 7}, {20.4, 10.6}, {24.6, 11.6}, {28, 13.4}};
      for (int i = 1; i < 4; i++) {
         s.bar(v(0, neck[i - 1][0], neck[i - 1][1]), v(0, neck[i][0], neck[i][1]), v(1, 0, 0), 1.7, 5.4 - i * 1.1, BLACKIRON);
         s.bar(v(0, neck[i - 1][0], neck[i - 1][1] + 2.6 - i * .4), v(0, neck[i][0], neck[i][1] + 2.1 - i * .4), v(1, 0, 0), 2.2, .6, THINGOLD);
      }
      s.bone("head", "neck", v(0, 28, 13));
      s.disc(v(0, 28.6, 13.8), v(1, 0, 0), 2.7, 1.8, 6, BLACKIRON);
      s.shard(v(0, 28.6, 15.6), v(0, 27.6, 21.4), 1.7, THINGOLD);
      s.bar(v(0, 27, 15.4), v(0, 24.6, 15.8), v(1, 0, 0), 1.6, 1.5, cloth(0x8a3f4a));
      for (int i = 0; i < 4; i++) {
         s.shard(v(0, 30.4, 11.4 + i * 1.6), v(0, 34.4 - Math.abs(i - 1.4) * .8, 9.6 + i * 1.9), 1.5, THINGOLD);
      }
      s.disc(v(0, 29.2, 14.4), v(1, 0, 0), .75, 2.5, 4, ROSEEYE);
      s.bone("tail", "bird", v(0, 17, -8));
      for (int i = 0; i < 6; i++) {
         double k = i / 5.0;
         double[] p0 = v(0, 15 + i * .9, -7.4 + i * .3), p1 = v(0, 19 + i * 3, -15 + i * .9), p2 = v(0, 18.4 + i * 4.2, -21 + i * 1.2), p3 = v(0, 13.6 + i * 4.4 + 1.5 * k, -24.4 + i * 1.6);
         Mat m = i % 2 == 0 ? BLACKIRON : THINGOLD;
         double w = 1.5 + .1 * i;
         s.bar(p0, p1, v(1, 0, 0), w, 1.9, m);
         s.bar(p1, p2, v(1, 0, 0), w, 1.7, m);
         s.bar(p2, p3, v(1, 0, 0), w, 1.2, m);
      }
      for (int q = -1; q <= 1; q += 2) {
         s.bone(q < 0 ? "wingL" : "wingR", "bird", v(q * .9, 18, 3));
         for (int i = 0; i < 6; i++) {
            s.bar(v(q * 1.2, 18.6 - i * .5, 4 - i * .7), v(q * (1.4 + .05 * i), 17.6 - i * 1.35, -6.6 - i * .2 + (i == 5 ? 3 : 0)), v(1, 0, 0), .5, 1.25, i % 2 == 0 ? THINGOLD : BLACKIRON);
         }
         s.disc(v(q * 1.35, 18, 4), v(1, 0, 0), 1.7, .5, 5, THINGOLD);
      }
      // what is left of its rod, and two points of the compass
      s.bone("rod", "spin", v(0, 11, 0));
      s.limb(v(0, 11.6, 0), v(0, 0, 0), 1, BLACKIRON);
      s.disc(v(0, 7.8, 0), v(0, 1, 0), 1.7, 2.8, 4, THINGOLD);
      s.limb(v(0, 4, 0), v(0, 4, 9), .8, BLACKIRON);
      s.limb(v(0, 4, 0), v(7.6, 4, 0), .8, BLACKIRON);
      s.shard(v(0, 4, 8), v(0, 4, 12.6), 2, THINGOLD);
      // S and E, by the shape alone
      s.bar(v(8, 2.4, 0), v(8, 6.2, 0), v(1, 0, 0), .8, .8, THINGOLD);
      for (int i = 0; i < 3; i++) {
         s.box(8, 2 + i * 1.8, -.4, 10.4, 2.7 + i * 1.8, .4, THINGOLD);
      }
      s.shard(v(0, 1, 0), v(0, -4, 0), 1.1, WARNSTEEL);
   }

   private static final Mat WARNSTEEL = mat(Sculpt.METAL, 0, 0, 0x8d8f99, 0x7f818b, 0x9c9ea8);

   // ---------------------------------------------------------------- the Gable

   /** A narrow house on its head: four chimneys for legs, the roof for a belly, the door at the top. Nothing in it. */
   static void gable(SculptProps s) {
      s.bone("house", "root", v(0, 26, 0));
      double[][] legs = {{-13, 9}, {13, 9}, {-13, -9}, {13, -9}};
      for (int i = 0; i < 4; i++) {
         double x = legs[i][0], z = legs[i][1];
         s.bone("leg" + i, "root", v(x, 24, z));
         s.box(x - 3.4, 6, z - 3.4, x + 3.4, 27, z + 3.4, BRICKS);
         s.box(x - 4.4, 3.6, z - 4.4, x + 4.4, 7, z + 4.4, FOOT);
         s.box(x - 3.9, 14, z - 3.9, x + 3.9, 15.4, z + 3.9, FOOT);
         s.disc(v(x, 1.9, z), v(0, 1, 0), 2.9, 3.8, 5, Floor18Shapes.POT);
         s.disc(v(x, .5, z), v(0, 1, 0), 3.4, 1, 5, Floor18Shapes.POT);
      }
      // the roof: two slopes that meet below, course on course, with verge boards
      s.bone("roof", "house", v(0, 30, 0));
      for (int q = -1; q <= 1; q += 2) {
         for (int i = 0; i < 6; i++) {
            double x = q * (2.2 + i * 4.2), y = 15.6 + i * 2.7;
            s.bar(v(x - q * 2.6, y - 1.6, 0), v(x + q * 2.4, y + 1.6, 0), v(0, 0, 1), 43 + (i % 2) * .6, 1.8, i % 2 == 0 ? GREEN : GREENDARK);
         }
         for (int z = -1; z <= 1; z += 2) {
            s.bar(v(0, 13, z * 22), v(q * 27, 30.6, z * 22), v(0, 0, 1), 1.6, 3, TIMBER);
         }
      }
      s.box(-1.6, 11.8, -21.4, 1.6, 14, 21.4, FOOT);
      s.bone("inside", "house", v(0, 40, 0));
      s.box(-20, 30, -16, 20, 74, 16, HOLLOWWALL);
      // its four walls, each a part that can fall
      for (int side = 0; side < 4; side++) {
         String name = new String[] {"front", "back", "left", "right"}[side];
         double wide = side < 2 ? 23 : 18, out = side < 2 ? 18 : 23;
         s.at(0, 0, 0, new double[] {0, 180, -90, 90}[side], 1);
         s.bone(name, "house", v(0, 31, out));
         // foot course at the top, timbers, plaster
         s.box(-wide, 30, out - 1.4, wide, 76, out, PLASTER);
         s.box(-wide - 1, 73.4, out - 2, wide + 1, 79.6, out + 1.4, FOOT);
         s.box(-wide - .6, 29, out - 1.8, wide + .6, 31.6, out + 1, TIMBER);
         s.box(-wide - .6, 51.4, out - 1.8, wide + .6, 54, out + 1.1, TIMBER);
         for (int q = -1; q <= 1; q += 2) {
            s.box(q * wide - 1.6, 30, out - 1.9, q * wide + 1.6, 74, out + .9, TIMBER);
         }
         // the gable's own triangle, hanging point down
         if (side < 2) {
            for (int i = 0; i < 4; i++) {
               double w = 20 - i * 5.4;
               s.box(-w, 25.4 - i * 3.6, out - 1.5, w, 29.4 - i * 3.6, out - .1, PLASTER);
            }
            s.disc(v(0, 24, out), v(0, 0, 1), 3.4, 1, 6, TIMBER);
            s.disc(v(0, 24, out + .4), v(0, 0, 1), 2.3, 1, 6, DARKGLASS);
         } else {
            s.bar(v(-wide, 54, out + .2), v(0, 73, out + .2), v(0, 0, 1), 1.4, 2.2, TIMBER);
            s.bar(v(wide, 54, out + .2), v(0, 73, out + .2), v(0, 0, 1), 1.4, 2.2, TIMBER);
            s.box(-4, 38, out, 4, 48, out + .8, DARKGLASS);
            s.box(-5, 36.8, out, 5, 38.4, out + 1.5, TIMBER);
            s.box(-5, 47.6, out, 5, 49.2, out + 1.5, TIMBER);
         }
      }
      s.at(0, 0, 0, 0, 1);
      // the face: two lit windows with a sill for a brow
      for (int q = -1; q <= 1; q += 2) {
         String n = q < 0 ? "L" : "R";
         s.bone("eye" + n, "front", v(q * 11, 42, 18.4));
         s.box(q * 11 - 5, 34.6, 17.6, q * 11 + 5, 49.6, 18.5, GLOWGLASS);
         s.bone("front", "", null);
         s.box(q * 11 - 6.2, 33, 17.8, q * 11 + 6.2, 34.8, 20, TIMBER);
         s.box(q * 11 - 7, 49.4, 17.8, q * 11 + 7, 51.4, 21.4, FOOT);
         s.box(q * 11 - 6.2, 34, 17.8, q * 11 - 4.8, 50, 19.3, TIMBER);
         s.box(q * 11 + 4.8, 34, 17.8, q * 11 + 6.2, 50, 19.3, TIMBER);
         s.box(q * 11 - .5, 34.6, 18.2, q * 11 + .5, 49.6, 19, TIMBER);
         s.box(q * 11 - 5, 41.6, 18.2, q * 11 + 5, 42.6, 18.9, TIMBER);
         for (int o = -1; o <= 1; o += 2) {
            double hinge = q * 11 + o * 5.8;
            s.bone("shut" + n + (o < 0 ? "a" : "b"), "front", v(hinge, 42, 19.4));
            double x0 = Math.min(hinge, hinge - o * 5.6), x1 = Math.max(hinge, hinge - o * 5.6);
            s.box(x0, 34.4, 19.3, x1, 49.4, 20.3, SHUTTER);
            s.box(x0 + .7, 36, 20.1, x1 - .7, 38, 20.9, TIMBER);
            s.box(x0 + .7, 45.6, 20.1, x1 - .7, 47.6, 20.9, TIMBER);
            for (int i = 0; i < 4; i++) {
               s.box(x0 + 1, 39 + i * 1.6, 20.1, x1 - 1, 39.8 + i * 1.6, 20.7, SHUTTER);
            }
         }
      }
      // the door, upside down, under the foot course
      s.bone("front", "", null);
      s.box(-7, 55, 17.8, -5, 74, 20, FOOT);
      s.box(5, 55, 17.8, 7, 74, 20, FOOT);
      s.bar(v(-7.4, 55.4, 19), v(0, 51.6, 19), v(0, 0, 1), 2.2, 2, FOOT);
      s.bar(v(7.4, 55.4, 19), v(0, 51.6, 19), v(0, 0, 1), 2.1, 2, FOOT);
      s.box(-5, 55, 17.7, 5, 74, 18.1, HOLLOW);
      s.bone("door", "front", v(-5, 64, 18.6));
      s.box(-4.9, 55.2, 18, 4.9, 73.6, 19.2, cloth(0x7b4e5c));
      for (int i = 0; i < 2; i++) {
         for (int q = -1; q <= 1; q += 2) {
            s.box(q * 2.3 - 1.6, 56.6 + i * 8.6, 19, q * 2.3 + 1.6, 63.4 + i * 8.6, 19.7, TIMBER);
         }
      }
      // the street it was built on, still on its feet: a slab of paving, a step, flower pots
      s.bone("top", "house", v(0, 79, 0));
      for (int i = 0; i < 4; i++) {
         for (int k = 0; k < 3; k++) {
            s.box(-25 + i * 12.6, 79, -20 + k * 13.6, -13 + i * 12.6, 81.4 + hash(i, k, 41), -7 + k * 13.6, Sculpt.STONE);
         }
      }
      s.box(-6, 79.6, 18, 6, 83, 23, FOOT);
      for (int i = 0; i < 3; i++) {
         double x = new double[] {-17, 14, 19}[i], z = new double[] {12, 14, 4}[i];
         s.bone("pot" + i, "top", v(x, 82, z));
         s.disc(v(x, 84.4, z), v(0, 1, 0), 2.7, 4.8, 4, Floor18Shapes.POT);
         s.disc(v(x, 86.8, z), v(0, 1, 0), 3.3, 1.2, 4, Floor18Shapes.POT);
         for (int k = 0; k < 4; k++) {
            double a = Math.PI / 2 * k + i;
            s.bar(v(x, 87, z), v(x + Math.cos(a) * 2.8, 91 + k % 2 * 1.5, z + Math.sin(a) * 2.8), v(-Math.sin(a), 0, Math.cos(a)), 1.4, .5, Floor18Shapes.IVY);
         }
         s.box(x - 1, 90, z - 1, x + 1, 92, z + 1, Floor18Shapes.QUILTS[i]);
      }
      // a sign that swings as it walks
      s.bone("front", "", null);
      s.limb(v(23, 60, 18), v(23, 60, 30), 1, BLACKIRON);
      s.bone("sign", "front", v(23, 60, 25));
      s.box(22.4, 49.6, 20.6, 23.6, 58.4, 29, TIMBER);
      s.box(22, 52, 23, 24, 56, 26.6, THINGOLD);
      s.limb(v(23, 58, 22), v(23, 60, 22), .4, BLACKIRON);
      s.limb(v(23, 58, 28), v(23, 60, 28), .4, BLACKIRON);
   }

   private static final Mat HOLLOWWALL = mat(Sculpt.PLANK, 0, 0, 0x17141f, 0x13101a, 0x1c1826);

   // ---------------------------------------------------------------- the Night Watch

   /** Tall, thin, faceless; a coat cut from the night with a skyline for a hem; seven sleepers hold him up. */
   static void watch(SculptProps s) {
      s.bone("body", "root", v(0, 46, 0));
      // legs like two dark brushstrokes, seen only when the hem swings
      for (int q = -1; q <= 1; q += 2) {
         String n = q < 0 ? "L" : "R";
         s.bone("leg" + n, "body", v(q * 2.4, 44, 0));
         s.limb(v(q * 2.4, 44, 0), v(q * 2.8, 24, 1), 3, NIGHTDEEP);
         s.bone("shin" + n, "leg" + n, v(q * 2.8, 24, 1));
         s.limb(v(q * 2.8, 24.6, 1), v(q * 2.8, 5, -.6), 2.3, NIGHTDEEP);
         s.box(q * 2.8 - 1.3, 2, -2, q * 2.8 + 1.3, 5.4, 2, NIGHTDEEP);
         s.shard(v(q * 2.8, 4, 1), v(q * 2.8, .4, 6.6), 2.2, NIGHTDEEP);
         s.disc(v(q * 2.8, 4.6, 2), v(0, 0, 1), 1, .8, 4, Sculpt.OLDBRASS);
      }
      // the coat: long panels, and along each hem the outline of roofs, gable and chimney, with a few lights
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * 2 * i / 16 + .2, c = Math.cos(a), q = Math.sin(a), f = i % 2 == 0 ? 0 : 1;
         if (q > .9) {
            continue;
         }
         s.bone("skirt" + i % 4, "body", v(0, 46, 0));
         double[] side = v(-q, 0, c), t = v(c * 4.6, 47, q * 3.6), m = v(c * (8 + f), 30, q * (6.6 + f)), b = v(c * (12.6 + f), 17 + 2 * hash(i, 1, 51), q * (11 + f));
         s.bar(t, m, side, 3.6, 1, i % 3 == 0 ? NIGHTDEEP : NIGHT);
         s.bar(mix(t, m, .96), b, side, 5.4, .9, i % 3 == 0 ? NIGHTDEEP : NIGHT);
         double[] d = Sculpt.norm(Sculpt.sub(b, m));
         double w = 1.5 + 1.1 * hash(i, 2, 51), len = 1.4 + 3 * hash(i, 3, 51);
         double[] e = v(b[0] + d[0] * len, b[1] + d[1] * len, b[2] + d[2] * len), tip = v(e[0] + d[0] * 2.2, e[1] + d[1] * 2.2, e[2] + d[2] * 2.2);
         s.bar(b, e, side, w * 2, .85, NIGHTDEEP);
         for (int o = -1; o <= 1; o += 2) {
            s.bar(v(e[0] + side[0] * o * w * 1.1, e[1], e[2] + side[2] * o * w * 1.1), tip, v(c, 0, q), .8, 1.3, NIGHTDEEP);
         }
         double[] ch = v(b[0] - side[0] * w * 1.6, b[1], b[2] - side[2] * w * 1.6);
         s.bar(ch, v(ch[0] + d[0] * (len + 1.4), ch[1] + d[1] * (len + 1.4), ch[2] + d[2] * (len + 1.4)), side, .9, .8, NIGHTDEEP);
         if (i % 2 == 0) {
            double[] l = mix(b, e, .5);
            s.box(l[0] + c * .5 - .35, l[1] - .5, l[2] + q * .5 - .35, l[0] + c * .5 + .35, l[1] + .5, l[2] + q * .5 + .35, Floor18Shapes.NIGHTLIGHT);
         }
         // stars in the cloth
         for (int k = 0; k < 3; k++) {
            double[] p = mix(m, b, hash(i, k, 52));
            double r = .22 + .2 * hash(i, k, 53), z = (hash(i, k, 54) - .5) * 3.6;
            s.box(p[0] + c * .5 + side[0] * z - r, p[1] - r, p[2] + q * .5 + side[2] * z - r, p[0] + c * .5 + side[0] * z + r, p[1] + r, p[2] + q * .5 + side[2] * z + r, STARS);
         }
      }
      s.bone("body", "", null);
      s.box(-4.4, 44, -3.2, 4.4, 58, 3.2, NIGHT);
      s.box(-5.8, 56, -3.6, 5.8, 67, 3.6, NIGHT);
      s.box(-7.4, 64.6, -3.8, 7.4, 68.6, 3.4, NIGHTDEEP);
      s.box(-4.8, 44.6, -3.7, 4.8, 47, 3.8, Sculpt.LEATHER);
      s.disc(v(0, 45.8, 4), v(0, 0, 1), 1.6, .8, 5, Sculpt.OLDBRASS);
      for (int q = -1; q <= 1; q += 2) {
         s.bar(v(q * 1.2, 47, 3.9), v(q * 4.4, 68, 3.7), v(1, 0, 0), 3.2, .9, NIGHTDEEP);
         for (int i = 0; i < 6; i++) {
            s.disc(v(q * (1.6 + i * .42), 49 + i * 2.9, 4.5), v(0, 0, 1), .6, .5, 3, Sculpt.OLDBRASS);
         }
         s.bar(v(q * 6.8, 69.4, -2), v(q * 9.6, 65.6, -1.4), v(0, 0, 1), 6, 1, NIGHTDEEP);
         for (int i = 0; i < 4; i++) {
            s.limb(v(q * 9.4, 65.8, -3.6 + i * 1.7), v(q * 9.8, 62.8, -3.6 + i * 1.7), .7, Sculpt.OLDBRASS);
         }
      }
      // the short cape, its own stars
      s.bone("cape", "body", v(0, 68, -2));
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * (1.02 + .96 * i / 8), c = Math.cos(a), q = Math.sin(a);
         double[] t = v(c * 5, 68.6, q * 3.4), b = v(c * 11, 47 - 3 * hash(i, 4, 51) - (i % 2), q * 9);
         s.bar(t, b, v(-q, 0, c), 4.7, .8, i % 2 == 0 ? NIGHT : NIGHTDEEP);
         double[] p = mix(t, b, .3 + .6 * hash(i, 5, 51));
         s.box(p[0] + c * .5 - .3, p[1] - .3, p[2] + q * .5 - .3, p[0] + c * .5 + .3, p[1] + .3, p[2] + q * .5 + .3, STARS);
      }
      // the rattle at his belt
      s.bone("rattle", "body", v(-5.4, 45, 1));
      s.limb(v(-5.6, 45, 1.4), v(-6.6, 38, 2), 1, TIMBER);
      s.box(-8.8, 36.4, .4, -5, 39.6, 3.4, TIMBER);
      s.ring(v(-6.9, 38, 1.9), v(0, 0, 1), 2.2, .7, 1.2, 8, Sculpt.OLDBRASS, 0);
      // no face: a collar, a hollow, a three-cornered hat
      s.bone("head", "body", v(0, 69, 0));
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * (.84 + 1.32 * i / 8);
         s.bar(v(Math.cos(a) * 3, 67.6, Math.sin(a) * 2.8), v(Math.cos(a) * 4.6, 75, Math.sin(a) * 4.2), v(-Math.sin(a), 0, Math.cos(a)), 2.9, .8, NIGHTDEEP);
      }
      s.box(-2.6, 67.6, -2.6, 2.6, 76, 1.8, HOLLOW);
      for (int i = 0; i < 6; i++) {
         double r = i == 0 ? .4 : .2, x = -1.9 + 3.8 * hash(i, 6, 51), y = 70 + 5 * hash(i, 7, 51);
         s.box(x - r, y - r, 1.7, x + r, y + r, 2.02, STARS);
      }
      s.bone("hat", "head", v(0, 76, 0));
      s.disc(v(0, 78.4, -.4), v(0, 1, 0), 4.4, 5, 6, NIGHTDEEP);
      s.disc(v(0, 77, 0), v(0, 1, 0), 7, .9, 6, NIGHTDEEP);
      for (int i = 0; i < 3; i++) {
         double a0 = Math.PI / 2 + Math.PI * 2 * i / 3, a1 = a0 + Math.PI * 2 / 3;
         double[] p = v(Math.cos(a0) * 11, 78, Math.sin(a0) * 11), q = v(Math.cos(a1) * 11, 78, Math.sin(a1) * 11), m = v((p[0] + q[0]) / 2 * .82, 81.4, (p[2] + q[2]) / 2 * .82);
         s.bar(p, m, v(0, 1, 0), 4.6, .9, NIGHT);
         s.bar(m, q, v(0, 1, 0), 4.6, .9, NIGHT);
         s.bar(v(p[0], p[1] + 2, p[2]), v(m[0], m[1] + 2.3, m[2]), v(0, 1, 0), .7, 1.3, Sculpt.OLDBRASS);
         s.bar(v(m[0], m[1] + 2.3, m[2]), v(q[0], q[1] + 2, q[2]), v(0, 1, 0), .7, 1.3, Sculpt.OLDBRASS);
      }
      // the right arm and the crook with its lamp
      double[] sh = v(7.6, 66, 0), el = v(12, 55, 2), wr = v(12.6, 46, 8);
      s.bone("armR", "body", sh);
      s.limb(sh, el, 3.6, NIGHT);
      s.bone("foreR", "armR", el);
      s.limb(mix(sh, el, .86), wr, 3, NIGHT);
      s.limb(mix(el, wr, .68), mix(el, wr, 1), 4.4, NIGHTDEEP);
      hand(s, wr, 1);
      s.bone("pole", "foreR", v(12.8, 44, 9.4));
      double[][] pole = {{12.8, 1, 11}, {12.6, 24, 9.6}, {13, 46, 9.4}, {12.4, 68, 9}, {13.6, 84, 9.4}, {15, 91, 12}, {15.4, 94, 17}, {15.4, 92, 21.4}};
      for (int i = 1; i < pole.length; i++) {
         s.limb(pole[i - 1], pole[i], i < 5 ? 1.5 : 1.1, i < 5 ? TIMBER : Sculpt.OLDBRASS);
         s.limb(mix(pole[i - 1], pole[i], .97), mix(pole[i - 1], pole[i], 1.02), 2, Sculpt.OLDBRASS);
      }
      s.bone("lamp", "pole", v(15.4, 92, 21.4));
      s.limb(v(15.4, 92, 21.4), v(15.4, 88.6, 21.4), .5, Sculpt.OLDBRASS);
      s.disc(v(15.4, 88, 21.4), v(0, 1, 0), 1.6, 1.2, 4, Sculpt.OLDBRASS);
      s.disc(v(15.4, 86.8, 21.4), v(0, 1, 0), 3.4, 1.2, 6, Sculpt.OLDBRASS);
      s.disc(v(15.4, 82.8, 21.4), v(0, 1, 0), 2.3, 6.8, 5, mat(Sculpt.GLOW, 5, 0, 0xffc3aa));
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * 2 * i / 6;
         s.limb(v(15.4 + Math.cos(a) * 2.7, 86.6, 21.4 + Math.sin(a) * 2.7), v(15.4 + Math.cos(a) * 2.5, 79, 21.4 + Math.sin(a) * 2.5), .5, Sculpt.OLDBRASS);
      }
      s.disc(v(15.4, 78.8, 21.4), v(0, 1, 0), 3, 1.2, 6, Sculpt.OLDBRASS);
      s.shard(v(15.4, 78.6, 21.4), v(15.4, 75.6, 21.4), 1, Sculpt.OLDBRASS);
      s.bone("flare", "lamp", v(15.4, 82.8, 21.4));
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * i / 8;
         s.shard(v(15.4 + Math.cos(a) * 3, 82.8, 21.4 + Math.sin(a) * 3), v(15.4 + Math.cos(a) * 9, 82.8 + (i % 2) * 3 - 1.5, 21.4 + Math.sin(a) * 9), 1.1, WARN);
      }
      // the left arm, up, and seven ribbons in its fist
      sh = v(-7.6, 66, 0);
      el = v(-14, 62, 2);
      wr = v(-14.6, 72, 5);
      s.bone("armL", "body", sh);
      s.limb(sh, el, 3.6, NIGHT);
      s.bone("foreL", "armL", el);
      s.limb(mix(sh, el, .88), wr, 3, NIGHT);
      s.limb(mix(el, wr, .66), mix(el, wr, 1), 4.4, NIGHTDEEP);
      hand(s, wr, -1);
      double[] fist = v(-14.6, 74, 5.4);
      double[][] up = {{-30, 124, 8}, {-6, 130, 20}, {-20, 136, -14}, {10, 122, -4}, {-38, 108, -8}, {2, 142, 4}, {-22, 116, 22}};
      for (int i = 0; i < 7; i++) {
         s.at(0, 0, 0, 0, 1);
         s.bone("ribbon" + i, "foreL", fist);
         double[] last = fist;
         for (int k = 1; k <= 5; k++) {
            double t = k / 5.0;
            double[] p = mix(fist, up[i], t);
            p[0] += Math.sin(t * 6 + i) * 1.5 * (1 - t);
            p[1] -= 3 * t * (1 - t);
            s.bar(last, p, v(k % 2, 0, 1), .9, .3, Floor18Shapes.QUILTS[(i + 1) % 5]);
            last = p;
         }
         double[] at = s.w(up[i]);
         s.at(at[0], at[1], at[2], 50 * i + 20, .86);
         Floor18Shapes.sleeper(s, i + 1);
      }
      s.at(0, 0, 0, 0, 1);
   }

   private static void hand(SculptProps s, double[] w, int side) {
      s.box(w[0] - 1.5, w[1] - 1.4, w[2] - .8, w[0] + 1.5, w[1] + 1.6, w[2] + 2.6, GLOVE);
      for (int i = 0; i < 4; i++) {
         double y = w[1] - 1.2 + i * .85;
         s.limb(v(w[0] + side * 1.4, y, w[2] + 2.2), v(w[0] - side * .6, y - .2, w[2] + 3.6), .7, GLOVE);
      }
      s.limb(v(w[0] - side * 1.4, w[1], w[2] + .8), v(w[0] - side * 1.7, w[1] + 1.8, w[2] + 2.8), .8, GLOVE);
   }
}
